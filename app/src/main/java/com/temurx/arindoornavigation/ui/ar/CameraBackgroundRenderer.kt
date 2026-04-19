package com.temurx.arindoornavigation.ui.ar

import android.opengl.GLES11Ext
import android.opengl.GLES20
import com.google.ar.core.Coordinates2d
import com.google.ar.core.Frame
import com.temurx.arindoornavigation.utils.Logger
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer

/**
 * Renders the ARCore camera feed as a full-screen background quad using OpenGL ES 2.0.
 * Uses GL_TEXTURE_EXTERNAL_OES to sample the camera image provided by ARCore.
 */
class CameraBackgroundRenderer {

    companion object {
        private const val TAG = "CameraBgRenderer"
        private const val COORDS_PER_VERTEX = 2
        private const val FLOAT_SIZE = 4
        private const val NUM_VERTICES = 4

        // Full-screen quad in NDC (triangle strip)
        private val QUAD_COORDS = floatArrayOf(
            -1.0f, -1.0f,  // bottom-left
            +1.0f, -1.0f,  // bottom-right
            -1.0f, +1.0f,  // top-left
            +1.0f, +1.0f   // top-right
        )

        private const val VERTEX_SHADER =
            "attribute vec4 a_Position;\n" +
            "attribute vec2 a_TexCoord;\n" +
            "varying vec2 v_TexCoord;\n" +
            "void main() {\n" +
            "    gl_Position = a_Position;\n" +
            "    v_TexCoord = a_TexCoord;\n" +
            "}\n"

        private const val FRAGMENT_SHADER =
            "#extension GL_OES_EGL_image_external : require\n" +
            "precision mediump float;\n" +
            "varying vec2 v_TexCoord;\n" +
            "uniform samplerExternalOES u_Texture;\n" +
            "void main() {\n" +
            "    gl_FragColor = texture2D(u_Texture, v_TexCoord);\n" +
            "}\n"
    }

    private var textureId = -1
    private var program = 0
    private var positionAttrib = -1
    private var texCoordAttrib = -1
    private var textureUniform = -1

    private lateinit var quadVertices: FloatBuffer
    private lateinit var quadTexCoordTransformed: FloatBuffer

    fun createOnGlThread() {
        // Generate OES external texture
        val textures = IntArray(1)
        GLES20.glGenTextures(1, textures, 0)
        textureId = textures[0]

        GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, textureId)
        GLES20.glTexParameteri(
            GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE
        )
        GLES20.glTexParameteri(
            GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE
        )
        GLES20.glTexParameteri(
            GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR
        )
        GLES20.glTexParameteri(
            GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR
        )

        // Compile shaders and link program
        val vertexShader = loadShader(GLES20.GL_VERTEX_SHADER, VERTEX_SHADER)
        val fragmentShader = loadShader(GLES20.GL_FRAGMENT_SHADER, FRAGMENT_SHADER)

        if (vertexShader == 0 || fragmentShader == 0) {
            Logger.e(TAG, "Shader compilation failed, vertexShader=$vertexShader fragmentShader=$fragmentShader")
            return
        }

        program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vertexShader)
        GLES20.glAttachShader(program, fragmentShader)
        GLES20.glLinkProgram(program)

        val linkStatus = IntArray(1)
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, linkStatus, 0)
        if (linkStatus[0] != GLES20.GL_TRUE) {
            val log = GLES20.glGetProgramInfoLog(program)
            Logger.e(TAG, "Program link failed: $log")
            GLES20.glDeleteProgram(program)
            program = 0
            return
        }

        positionAttrib = GLES20.glGetAttribLocation(program, "a_Position")
        texCoordAttrib = GLES20.glGetAttribLocation(program, "a_TexCoord")
        textureUniform = GLES20.glGetUniformLocation(program, "u_Texture")

        // Allocate vertex buffer (native byte order required for OpenGL)
        quadVertices = ByteBuffer.allocateDirect(QUAD_COORDS.size * FLOAT_SIZE)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
        quadVertices.put(QUAD_COORDS)
        quadVertices.position(0)

        // Allocate tex coord buffer (native byte order required for OpenGL)
        // Will be filled per-frame by ARCore's transformCoordinates2d
        quadTexCoordTransformed = ByteBuffer.allocateDirect(NUM_VERTICES * COORDS_PER_VERTEX * FLOAT_SIZE)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()

        Logger.d(TAG, "Camera background renderer initialized, textureId=$textureId, program=$program")
        Logger.d(TAG, "Attribs: position=$positionAttrib texCoord=$texCoordAttrib uniform=$textureUniform")

        checkGlError("createOnGlThread")
    }

    fun getTextureId(): Int = textureId

    fun draw(frame: Frame) {
        if (program == 0) {
            Logger.w(TAG, "draw() called but program is 0, skipping")
            return
        }

        // Always transform coordinates - ARCore needs this every frame for correct UV mapping.
        // transformCoordinates2d accounts for display rotation and camera sensor orientation.
        frame.transformCoordinates2d(
            Coordinates2d.OPENGL_NORMALIZED_DEVICE_COORDINATES,
            quadVertices,
            Coordinates2d.TEXTURE_NORMALIZED,
            quadTexCoordTransformed
        )
        quadTexCoordTransformed.position(0)

        // Disable depth test so the camera background is always behind everything
        GLES20.glDisable(GLES20.GL_DEPTH_TEST)
        GLES20.glDepthMask(false)

        GLES20.glUseProgram(program)

        // Bind camera texture to unit 0
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, textureId)
        GLES20.glUniform1i(textureUniform, 0)

        // Set vertex positions
        quadVertices.position(0)
        GLES20.glEnableVertexAttribArray(positionAttrib)
        GLES20.glVertexAttribPointer(
            positionAttrib, COORDS_PER_VERTEX, GLES20.GL_FLOAT, false, 0, quadVertices
        )

        // Set texture coordinates (transformed by ARCore for correct rotation)
        quadTexCoordTransformed.position(0)
        GLES20.glEnableVertexAttribArray(texCoordAttrib)
        GLES20.glVertexAttribPointer(
            texCoordAttrib, COORDS_PER_VERTEX, GLES20.GL_FLOAT, false, 0, quadTexCoordTransformed
        )

        // Draw full-screen quad
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, NUM_VERTICES)

        // Cleanup
        GLES20.glDisableVertexAttribArray(positionAttrib)
        GLES20.glDisableVertexAttribArray(texCoordAttrib)

        // Re-enable depth for subsequent 3D rendering
        GLES20.glDepthMask(true)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
    }

    private fun loadShader(type: Int, source: String): Int {
        val shader = GLES20.glCreateShader(type)
        if (shader == 0) {
            Logger.e(TAG, "glCreateShader failed for type $type")
            return 0
        }
        GLES20.glShaderSource(shader, source)
        GLES20.glCompileShader(shader)

        val compileStatus = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, compileStatus, 0)
        if (compileStatus[0] != GLES20.GL_TRUE) {
            val log = GLES20.glGetShaderInfoLog(shader)
            Logger.e(TAG, "Shader compile failed (type=$type): $log")
            GLES20.glDeleteShader(shader)
            return 0
        }

        return shader
    }

    private fun checkGlError(label: String) {
        val error = GLES20.glGetError()
        if (error != GLES20.GL_NO_ERROR) {
            Logger.e(TAG, "GL error at $label: $error")
        }
    }
}
