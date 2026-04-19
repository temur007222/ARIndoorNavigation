package com.temurx.arindoornavigation.utils

import android.util.Log

object Logger {
    private const val APP_TAG = "ARNavigation"
    private var isDebugEnabled = true

    fun d(tag: String, message: String) {
        if (isDebugEnabled) {
            Log.d("$APP_TAG:$tag", message)
        }
    }

    fun i(tag: String, message: String) {
        Log.i("$APP_TAG:$tag", message)
    }

    fun w(tag: String, message: String) {
        Log.w("$APP_TAG:$tag", message)
    }

    fun e(tag: String, message: String, throwable: Throwable? = null) {
        if (throwable != null) {
            Log.e("$APP_TAG:$tag", message, throwable)
        } else {
            Log.e("$APP_TAG:$tag", message)
        }
    }

    fun setDebugEnabled(enabled: Boolean) {
        isDebugEnabled = enabled
    }
}