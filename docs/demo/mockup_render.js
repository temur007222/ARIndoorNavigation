
// -----------------------------------------------------------------------------
// Canvas port of WaypointOverlayView.kt — same drawing primitives, same state
// machine visuals. Inputs are synthetic but geometry is computed the same way.
// -----------------------------------------------------------------------------

const PATH_CORE  = '#FF1493';
const PATH_EDGE  = '#FF69B4';
const PATH_GLOW  = 'rgba(255,20,147,0.55)';
const PIN_FILL   = '#E91E63';
const CHEVRON    = 'rgba(255,255,255,0.95)';
const WARN       = '#FF5252';
const TURN_ACCENT= '#FFC400';
const HUD_BG     = 'rgba(0,0,0,0.62)';

function lerp(a,b,t){return a+(b-a)*Math.max(0,Math.min(1,t));}
function rad(d){return d*Math.PI/180;}

/**
 * Pinhole projection: building-frame points -> screen pixels.
 *
 * This mirrors what ARNavigationActivity does in Kotlin with ARCore's
 * real view+projection matrices. Inputs:
 *   - waypoints[i].{x, z} = building frame position (camera at 0,0 looking +Z)
 *   - camera at origin with forward = +Z (user already rotated to align)
 *   - eye height 1.55m above building floor y=0
 *
 * Each waypoint is projected through a classic 60° horizontal FOV pinhole,
 * and its LEFT and RIGHT edge points (perpendicular on the floor plane
 * offset by 0.45 m) are projected too. The left/right pair drives the
 * polygon rendering in drawFloorPath() with correct perspective
 * foreshortening.
 */
function project(ctx, W, H, waypoints, options={}) {
  const halfHFov = rad(30); // ~60° horizontal FOV (typical phone camera)
  const halfVFov = rad(38);
  const eye = 1.55;
  const pathHalfMeters = 0.45;

  // Project one 3D building point into 2D screen space.
  // Building frame: +X right, +Y up, +Z forward. Camera at origin
  // looking down +Z with eye height 1.55 m. So a point on the floor
  // at (x, 0, z) is SEEN from (0, eye, 0) with viewing direction +Z.
  // Relative to the camera (in camera space):
  //   cam.x = x - 0
  //   cam.y = 0 - eye = -eye    (below the camera)
  //   cam.z = z - 0 = z
  // Classic perspective divide with forward (z):
  //   ndcX = (cam.x / cam.z) / tan(halfHFov)
  //   ndcY = (cam.y / cam.z) / tan(halfVFov)
  // Then map to pixels (Y flipped for top-left screen origin).
  function proj(bx, by, bz) {
    const cx = bx;
    const cy = (by - eye);
    const cz = bz;
    if (cz < 0.2) return null; // behind the camera
    const ndcX = (cx / cz) / Math.tan(halfHFov);
    const ndcY = (cy / cz) / Math.tan(halfVFov);
    // Clip to a reasonable NDC window (don't explode off-screen)
    const sx = (ndcX * 0.5 + 0.5) * W;
    const sy = (-ndcY * 0.5 + 0.5) * H;
    return {x: sx, y: sy};
  }

  const out = [];
  for (let i = 0; i < waypoints.length; i++) {
    const wp = waypoints[i];
    const prev = waypoints[i - 1] || wp;
    const next = waypoints[i + 1] || wp;

    // Tangent in XZ averaged between incoming + outgoing
    const tx = next.x - prev.x;
    const tz = next.z - prev.z;
    const tlen = Math.max(0.0001, Math.hypot(tx, tz));
    const ntx = tx / tlen;
    const ntz = tz / tlen;

    // Perpendicular on the floor plane (rotate 90°)
    const perpX = -ntz;
    const perpZ = ntx;

    const leftBX = wp.x + perpX * pathHalfMeters;
    const leftBZ = wp.z + perpZ * pathHalfMeters;
    const rightBX = wp.x - perpX * pathHalfMeters;
    const rightBZ = wp.z - perpZ * pathHalfMeters;

    const cp = proj(wp.x, 0, wp.z);
    const lp = proj(leftBX, 0, leftBZ);
    const rp = proj(rightBX, 0, rightBZ);
    if (!cp || !lp || !rp) continue;

    out.push({
      cx: cp.x, cy: cp.y,
      lx: lp.x, ly: lp.y,
      rx: rp.x, ry: rp.y,
      distance: Math.hypot(wp.x, wp.z),
    });
  }
  return out;
}

function drawFloorPath(ctx, W, H, pts, alpha=1) {
  if (pts.length < 2) return;
  ctx.save();
  ctx.globalAlpha = alpha;
  // Glow
  ctx.fillStyle = PATH_GLOW;
  ctx.shadowColor = 'rgba(255,20,147,0.9)';
  ctx.shadowBlur = 55;
  ctx.beginPath();
  ctx.moveTo(pts[0].lx, pts[0].ly);
  for (let i=1; i<pts.length; i++) ctx.lineTo(pts[i].lx, pts[i].ly);
  for (let i=pts.length-1; i>=0; i--) ctx.lineTo(pts[i].rx, pts[i].ry);
  ctx.closePath();
  ctx.fill();
  ctx.shadowBlur = 0;
  // Core fill
  ctx.fillStyle = PATH_CORE;
  ctx.fill();
  // Edge highlight
  ctx.strokeStyle = PATH_EDGE;
  ctx.lineWidth = 4;
  ctx.stroke();
  ctx.restore();
}

function drawChevrons(ctx, pts, alpha=1) {
  if (pts.length < 2) return;
  const segLens = [];
  let total = 0;
  for (let i=0; i<pts.length-1; i++) {
    const d = Math.hypot(pts[i+1].cx - pts[i].cx, pts[i+1].cy - pts[i].cy);
    segLens.push(d);
    total += d;
  }
  if (total < 10) return;

  const halfWs = pts.map(p => 0.5 * Math.hypot(p.rx - p.lx, p.ry - p.ly));
  const count = 6;
  const phase = 0.25; // static for a screenshot
  for (let k=0; k<count; k++) {
    let t = (k/count - phase) % 1; if (t<0) t+=1;
    if (t < 0.04 || t > 0.94) continue;
    const target = t * total;
    let acc = 0, si = 0, st = 0;
    for (let j=0; j<segLens.length; j++) {
      if (acc + segLens[j] >= target) { si = j; st = (target-acc)/Math.max(0.001, segLens[j]); break; }
      acc += segLens[j];
    }
    const p0 = pts[si], p1 = pts[si+1];
    const cx = lerp(p0.cx, p1.cx, st);
    const cy = lerp(p0.cy, p1.cy, st);
    const dx = p1.cx - p0.cx;
    const dy = p1.cy - p0.cy;
    const angle = Math.atan2(dy, dx) + Math.PI/2;
    const hw = lerp(halfWs[si], halfWs[si+1], st);
    const cw = hw * 0.7, ch = hw * 0.55;
    const a = Math.max(0.25, Math.pow(1-t, 0.55)) * alpha;
    ctx.save();
    ctx.globalAlpha = a;
    ctx.translate(cx, cy);
    ctx.rotate(angle);
    ctx.fillStyle = CHEVRON;
    ctx.beginPath();
    ctx.moveTo(-cw, ch*0.5);
    ctx.lineTo(0,   -ch*0.5);
    ctx.lineTo(cw,  ch*0.5);
    ctx.lineTo(cw*0.6, ch*0.5);
    ctx.lineTo(0,   -ch*0.1);
    ctx.lineTo(-cw*0.6, ch*0.5);
    ctx.closePath();
    ctx.fill();
    ctx.restore();
  }
}

function drawTurnMarkers(ctx, pts) {
  if (pts.length < 3) return;
  for (let i=1; i<pts.length-1; i++) {
    const prev = pts[i-1], cur = pts[i], next = pts[i+1];
    const d1x = cur.cx - prev.cx, d1y = cur.cy - prev.cy;
    const d2x = next.cx - cur.cx, d2y = next.cy - cur.cy;
    const l1 = Math.hypot(d1x, d1y), l2 = Math.hypot(d2x, d2y);
    const dot = (d1x*d2x + d1y*d2y) / (l1*l2);
    if (dot > 0.95) continue;
    const hw = 0.5 * Math.hypot(cur.rx - cur.lx, cur.ry - cur.ly);
    const r = hw * 0.45;
    ctx.fillStyle = TURN_ACCENT;
    ctx.beginPath(); ctx.arc(cur.cx, cur.cy, r, 0, Math.PI*2); ctx.fill();
    ctx.strokeStyle = '#fff'; ctx.lineWidth = 3;
    ctx.beginPath(); ctx.arc(cur.cx, cur.cy, r, 0, Math.PI*2); ctx.stroke();
  }
}

function drawDestinationPin(ctx, W, H, x, y) {
  const pinR = W * 0.06;
  const cy = y - H * 0.07;
  // Pulsing ring
  ctx.save();
  ctx.strokeStyle = 'rgba(255,105,180,0.8)';
  ctx.lineWidth = 4;
  ctx.beginPath(); ctx.arc(x, cy, pinR*1.5, 0, Math.PI*2); ctx.stroke();
  // Shadow glow
  ctx.shadowColor = 'rgba(255,20,147,0.8)';
  ctx.shadowBlur = 40;
  ctx.fillStyle = PIN_FILL;
  ctx.beginPath(); ctx.arc(x, cy, pinR, 0, Math.PI*2); ctx.fill();
  ctx.shadowBlur = 0;
  // White border
  ctx.strokeStyle = '#fff'; ctx.lineWidth = 6;
  ctx.beginPath(); ctx.arc(x, cy, pinR, 0, Math.PI*2); ctx.stroke();
  // Teardrop icon
  const ih = pinR * 1.05, iw = pinR * 0.7;
  ctx.fillStyle = '#fff';
  ctx.beginPath();
  ctx.moveTo(x, cy - ih*0.5);
  ctx.bezierCurveTo(x+iw, cy-ih*0.5, x+iw*0.85, cy+ih*0.15, x, cy+ih*0.45);
  ctx.bezierCurveTo(x-iw*0.85, cy+ih*0.15, x-iw, cy-ih*0.5, x, cy-ih*0.5);
  ctx.closePath(); ctx.fill();
  // Hollow center
  ctx.fillStyle = PIN_FILL;
  ctx.beginPath(); ctx.arc(x, cy-ih*0.08, iw*0.28, 0, Math.PI*2); ctx.fill();
  // Ground shadow
  ctx.fillStyle = 'rgba(0,0,0,0.35)';
  ctx.beginPath();
  ctx.ellipse(x, y, pinR*0.9, pinR*0.15, 0, 0, Math.PI*2); ctx.fill();
  ctx.restore();
}

function drawInstructionCard(ctx, W, H, opts) {
  const {icon='⬆', label='Go straight', distStr='', totalStr='', destName='', accent='#4CAF50', state='ON_TRACK'} = opts;
  const cardW = W * 0.80;
  const cardH = H * 0.10;
  const cx = (W - cardW) / 2;
  const cy = H * 0.08;
  const r = cardH * 0.35;
  ctx.save();
  // Background
  ctx.fillStyle = HUD_BG;
  roundRect(ctx, cx, cy, cardW, cardH, r); ctx.fill();
  // Accent strip
  ctx.fillStyle = accent;
  roundRect(ctx, cx, cy, cardW * 0.06, cardH, r); ctx.fill();
  // Icon
  ctx.fillStyle = accent;
  ctx.font = `bold ${cardH*0.55}px system-ui`;
  ctx.textAlign = 'left';
  ctx.fillText(icon, cx + cardW * 0.10, cy + cardH * 0.67);
  // Label
  ctx.fillStyle = '#fff';
  ctx.font = `bold ${cardH*0.36}px system-ui`;
  ctx.fillText(label, cx + cardW * 0.22, cy + cardH * 0.50);
  // Distance
  ctx.fillStyle = PATH_EDGE;
  ctx.font = `bold ${cardH*0.30}px system-ui`;
  ctx.fillText(distStr, cx + cardW * 0.22, cy + cardH * 0.82);
  // Total right
  ctx.fillStyle = 'rgba(200,200,200,0.8)';
  ctx.font = `${cardH*0.24}px system-ui`;
  ctx.textAlign = 'right';
  ctx.fillText(`Total: ${totalStr}`, cx + cardW - cardW*0.04, cy + cardH * 0.65);
  ctx.fillText(`→ ${destName}`, cx + cardW - cardW*0.04, cy + cardH * 0.40);
  ctx.restore();
}

function drawBottomHud(ctx, W, H, {instruction='Go straight — Main Lobby', distance='6.0 m', eta='4s', floor='0', wp='2 / 8'}) {
  const hudH = H * 0.17;
  const hudY = H - hudH;
  ctx.save();
  ctx.fillStyle = 'rgba(24,24,28,0.85)';
  ctx.fillRect(0, hudY, W, hudH);
  ctx.strokeStyle = 'rgba(255,255,255,0.08)';
  ctx.beginPath(); ctx.moveTo(0, hudY); ctx.lineTo(W, hudY); ctx.stroke();
  // Row: Distance / ETA / Floor
  ctx.textAlign = 'center';
  const cols = [
    {label: 'Distance', value: distance},
    {label: 'Est. Time', value: eta},
    {label: 'Floor', value: floor},
  ];
  const colW = W / 3;
  cols.forEach((c, i) => {
    ctx.fillStyle = 'rgba(255,255,255,0.6)';
    ctx.font = '11px system-ui';
    ctx.fillText(c.label, (i+0.5)*colW, hudY + hudH*0.25);
    ctx.fillStyle = '#fff';
    ctx.font = 'bold 18px system-ui';
    ctx.fillText(c.value, (i+0.5)*colW, hudY + hudH*0.50);
    if (i < 2) {
      ctx.strokeStyle = 'rgba(255,255,255,0.15)';
      ctx.beginPath();
      ctx.moveTo((i+1)*colW, hudY + hudH*0.15);
      ctx.lineTo((i+1)*colW, hudY + hudH*0.55);
      ctx.stroke();
    }
  });
  ctx.fillStyle = '#fff';
  ctx.font = 'bold 16px system-ui';
  ctx.fillText(instruction, W/2, hudY + hudH*0.85);
  ctx.restore();
}

function drawTopHud(ctx, W, H) {
  const hudH = H * 0.07;
  ctx.save();
  ctx.fillStyle = 'rgba(20,20,24,0.85)';
  ctx.fillRect(0, 0, W, hudH);
  ctx.fillStyle = '#fff';
  ctx.font = 'bold 13px system-ui';
  ctx.textAlign = 'left';
  ctx.fillText('✕ Back', 20, hudH * 0.55);
  ctx.textAlign = 'center';
  ctx.fillText('AR Navigation', W/2, hudH * 0.55);
  ctx.textAlign = 'right';
  // Algorithm badge
  ctx.fillStyle = '#6200EE';
  roundRect(ctx, W - 140, hudH*0.22, 34, hudH*0.55, 6); ctx.fill();
  ctx.fillStyle = '#fff';
  ctx.font = 'bold 12px system-ui';
  ctx.textAlign = 'center';
  ctx.fillText('A*', W - 140 + 17, hudH * 0.62);
  // Stats button
  ctx.fillStyle = '#1DE9B6';
  ctx.font = 'bold 13px system-ui';
  ctx.textAlign = 'right';
  ctx.fillText('ⓘ Stats', W - 20, hudH * 0.60);
  // Waypoint counter
  ctx.fillStyle = 'rgba(255,255,255,0.7)';
  ctx.font = '12px system-ui';
  ctx.textAlign = 'center';
  ctx.fillStyle = 'rgba(20,20,28,0.8)';
  roundRect(ctx, W/2 - 55, H - H*0.19 - 34, 110, 30, 15); ctx.fill();
  ctx.fillStyle = '#fff';
  ctx.font = '13px system-ui';
  ctx.fillText('Waypoint 2 / 8', W/2, H - H*0.19 - 14);
  ctx.restore();
}

function drawMinimap(ctx, W, H, floor='F0', yaw=0) {
  const r = W * 0.10;
  const cx = W * 0.13, cy = H * 0.74;
  ctx.save();
  ctx.fillStyle = 'rgba(10,20,30,0.85)';
  ctx.beginPath(); ctx.arc(cx, cy, r, 0, Math.PI*2); ctx.fill();
  ctx.strokeStyle = PATH_EDGE; ctx.lineWidth = 3;
  ctx.beginPath(); ctx.arc(cx, cy, r, 0, Math.PI*2); ctx.stroke();
  ctx.fillStyle = PATH_EDGE;
  ctx.textAlign = 'center';
  ctx.font = `bold ${r*0.38}px system-ui`;
  ctx.fillText(floor, cx, cy - r*0.10);
  ctx.fillStyle = 'rgba(255,255,255,0.7)';
  ctx.font = `${r*0.28}px system-ui`;
  ctx.fillText('Floor', cx, cy + r*0.45);
  // Heading triangle
  ctx.save();
  ctx.translate(cx, cy);
  ctx.rotate(-yaw * Math.PI / 180);
  ctx.fillStyle = '#FF6B35';
  const arrowR = r * 0.55;
  ctx.beginPath();
  ctx.moveTo(0, -arrowR);
  ctx.lineTo(-arrowR*0.3, arrowR*0.3);
  ctx.lineTo( arrowR*0.3, arrowR*0.3);
  ctx.closePath(); ctx.fill();
  ctx.restore();
  ctx.restore();
}

function drawEdgeChevron(ctx, W, H, bearingDeg) {
  const cx = W/2, cy = H/2;
  const inset = 48;
  const left = inset, right = W - inset, top = inset*2, bottom = H - inset*4;
  const ang = bearingDeg * Math.PI/180;
  const dx = Math.sin(ang), dy = -Math.cos(ang);
  const tr = (dx > 0) ? (right - cx)/dx : Infinity;
  const tl = (dx < 0) ? (left  - cx)/dx : Infinity;
  const tb = (dy > 0) ? (bottom - cy)/dy : Infinity;
  const tt = (dy < 0) ? (top    - cy)/dy : Infinity;
  const t = Math.min(tr, tl, tb, tt);
  const ex = cx + dx*t, ey = cy + dy*t;
  const angleDeg = Math.atan2(dy, dx) + Math.PI/2;
  const size = 52;
  ctx.save();
  ctx.translate(ex, ey); ctx.rotate(angleDeg);
  // Glow
  ctx.shadowColor = 'rgba(255,20,147,0.9)';
  ctx.shadowBlur = 28;
  ctx.fillStyle = 'rgba(255,20,147,0.95)';
  ctx.beginPath();
  ctx.moveTo(-size, size*0.4);
  ctx.lineTo(0, -size*0.6);
  ctx.lineTo(size, size*0.4);
  ctx.lineTo(size*0.55, size*0.4);
  ctx.lineTo(0, -size*0.1);
  ctx.lineTo(-size*0.55, size*0.4);
  ctx.closePath();
  ctx.fill();
  ctx.shadowBlur = 0;
  ctx.strokeStyle = '#fff';
  ctx.lineWidth = 5;
  ctx.stroke();
  ctx.restore();
}

function drawTurnArrow(ctx, W, H, bearingDeg) {
  const cx = W/2, cy = H*0.52;
  const rr = Math.min(W, H) * 0.20;
  ctx.save();
  ctx.translate(cx, cy);
  ctx.rotate(bearingDeg * Math.PI/180);
  ctx.shadowColor = 'rgba(255,20,147,0.9)';
  ctx.shadowBlur = 60;
  ctx.fillStyle = PATH_CORE;
  ctx.beginPath();
  ctx.moveTo(0, -rr);
  ctx.lineTo(rr*0.75, rr*0.3);
  ctx.lineTo(rr*0.3, rr*0.3);
  ctx.lineTo(rr*0.3, rr*0.95);
  ctx.lineTo(-rr*0.3, rr*0.95);
  ctx.lineTo(-rr*0.3, rr*0.3);
  ctx.lineTo(-rr*0.75, rr*0.3);
  ctx.closePath();
  ctx.fill();
  ctx.shadowBlur = 0;
  ctx.strokeStyle = '#fff';
  ctx.lineWidth = 8;
  ctx.stroke();
  ctx.restore();
}

function drawTurnAroundOverlay(ctx, W, H) {
  ctx.save();
  ctx.fillStyle = 'rgba(0,0,0,0.65)';
  ctx.fillRect(0, 0, W, H);
  const cx = W/2, cy = H*0.48;
  const r = Math.min(W, H) * 0.24;
  ctx.strokeStyle = WARN;
  ctx.lineWidth = 18;
  ctx.lineCap = 'round';
  ctx.beginPath();
  ctx.arc(cx, cy, r, Math.PI, 2*Math.PI);
  ctx.stroke();
  // Arrow head
  ctx.fillStyle = WARN;
  ctx.beginPath();
  ctx.moveTo(cx + r - r*0.18, cy - r*0.10);
  ctx.lineTo(cx + r,          cy - r*0.55);
  ctx.lineTo(cx + r + r*0.22, cy - r*0.05);
  ctx.closePath(); ctx.fill();
  // Text
  ctx.fillStyle = '#fff';
  ctx.font = 'bold 34px system-ui';
  ctx.textAlign = 'center';
  ctx.fillText('Turn around', cx, cy + r + 70);
  ctx.fillStyle = 'rgba(255,255,255,0.8)';
  ctx.font = '15px system-ui';
  ctx.fillText('Destination is behind you — rotate until the path returns', cx, cy + r + 98);
  ctx.restore();
}

function drawWrongWayToast(ctx, W, H) {
  const tw = W * 0.84, th = 48;
  const left = (W - tw)/2, top = H * 0.21;
  ctx.save();
  ctx.fillStyle = 'rgba(255,82,82,0.95)';
  roundRect(ctx, left, top, tw, th, th/2); ctx.fill();
  ctx.fillStyle = '#fff';
  ctx.textAlign = 'center';
  ctx.font = 'bold 14px system-ui';
  ctx.fillText("You're heading away from your destination", left + tw/2, top + th*0.65);
  ctx.restore();
}

function drawCalibrationOverlay(ctx, W, H) {
  ctx.save();
  ctx.fillStyle = 'rgba(20,20,28,0.92)';
  ctx.fillRect(0, 0, W, H);
  ctx.fillStyle = '#fff';
  ctx.textAlign = 'center';
  ctx.font = '72px system-ui';
  ctx.fillText('📱', W/2, H*0.28);
  ctx.fillStyle = '#1DE9B6';
  ctx.font = 'bold 28px system-ui';
  ctx.fillText('Calibrate AR', W/2, H*0.40);
  ctx.fillStyle = '#fff';
  ctx.font = '15px system-ui';
  const lines = [
    'Stand at Main Entrance (South Plaza).',
    '',
    'Point the phone straight ahead in the',
    'direction you would normally walk toward',
    'HPC Laboratory.',
    '',
    'Hold the phone vertically, chest-high,',
    'then tap Start.',
  ];
  lines.forEach((l, i) => ctx.fillText(l, W/2, H*0.48 + i*22));
  // Button
  const bw = W*0.82, bh = 56;
  const bx = (W-bw)/2, by = H*0.74;
  ctx.fillStyle = '#00BFA5';
  roundRect(ctx, bx, by, bw, bh, 14); ctx.fill();
  ctx.fillStyle = '#fff';
  ctx.font = 'bold 16px system-ui';
  ctx.fillText('Start Navigation', W/2, by + bh*0.62);
  // Tip
  ctx.fillStyle = 'rgba(255,255,255,0.55)';
  ctx.font = '12px system-ui';
  ctx.fillText('Tip: move the phone slowly around the floor for a few', W/2, H*0.86);
  ctx.fillText('seconds first to let ARCore tracking stabilize.', W/2, H*0.89);
  ctx.restore();
}

function drawArrivalScreen(ctx, W, H) {
  ctx.save();
  ctx.fillStyle = 'rgba(27,27,31,0.93)';
  ctx.fillRect(0, 0, W, H);
  ctx.fillStyle = '#1DE9B6';
  ctx.textAlign = 'center';
  ctx.font = 'bold 30px system-ui';
  ctx.fillText('You have arrived!', W/2, H*0.12);
  ctx.fillStyle = 'rgba(255,255,255,0.7)';
  ctx.font = '16px system-ui';
  ctx.fillText('HPC Laboratory (Augstas veiktspējas datošana)', W/2, H*0.155);

  // Comparison card
  const cw = W * 0.86, ch = 310;
  const cx0 = (W - cw)/2, cy0 = H*0.20;
  ctx.fillStyle = '#2A2A30';
  roundRect(ctx, cx0, cy0, cw, ch, 16); ctx.fill();
  ctx.fillStyle = '#1DE9B6';
  ctx.font = 'bold 17px system-ui';
  ctx.textAlign = 'left';
  ctx.fillText('Algorithm Comparison', cx0 + 20, cy0 + 30);
  // Headers
  const col1 = cx0 + 20, col2 = cx0 + cw*0.55, col3 = cx0 + cw*0.80;
  ctx.fillStyle = 'rgba(255,255,255,0.6)';
  ctx.font = 'bold 12px system-ui';
  ctx.fillText('Metric', col1, cy0 + 65);
  ctx.fillStyle = '#1DE9B6'; ctx.textAlign = 'center';
  ctx.fillText('A*', col2, cy0 + 65);
  ctx.fillStyle = '#FFB74D';
  ctx.fillText('Dijkstra', col3, cy0 + 65);
  ctx.strokeStyle = 'rgba(255,255,255,0.15)';
  ctx.beginPath(); ctx.moveTo(cx0+16, cy0+76); ctx.lineTo(cx0+cw-16, cy0+76); ctx.stroke();
  const rows = [
    ['Time (ms)', '0.14', '0.47'],
    ['Nodes explored', '9', '27'],
    ['Path distance (m)', '81.6', '81.6'],
    ['Waypoints', '9', '9'],
  ];
  rows.forEach((r, i) => {
    const y = cy0 + 105 + i*30;
    ctx.fillStyle = 'rgba(255,255,255,0.8)';
    ctx.font = '13px system-ui';
    ctx.textAlign = 'left';
    ctx.fillText(r[0], col1, y);
    ctx.fillStyle = '#fff';
    ctx.font = 'bold 13px system-ui';
    ctx.textAlign = 'center';
    ctx.fillText(r[1], col2, y);
    ctx.fillText(r[2], col3, y);
  });
  ctx.strokeStyle = 'rgba(255,255,255,0.15)';
  ctx.beginPath(); ctx.moveTo(cx0+16, cy0+235); ctx.lineTo(cx0+cw-16, cy0+235); ctx.stroke();
  ctx.fillStyle = '#1DE9B6';
  ctx.font = '13px system-ui';
  ctx.textAlign = 'center';
  ctx.fillText('A* was 70.2% faster and explored', W/2, cy0 + 263);
  ctx.fillText('66.7% fewer nodes than Dijkstra', W/2, cy0 + 283);

  // Buttons
  const by = cy0 + ch + 24;
  ctx.strokeStyle = '#1DE9B6'; ctx.lineWidth = 2;
  roundRect(ctx, cx0, by, cw, 48, 12); ctx.stroke();
  ctx.fillStyle = '#1DE9B6'; ctx.font = 'bold 14px system-ui';
  ctx.fillText('↓ Export Results to CSV', W/2, by + 30);
  ctx.fillStyle = '#1DE9B6';
  roundRect(ctx, cx0, by + 60, cw, 52, 12); ctx.fill();
  ctx.fillStyle = '#000'; ctx.font = 'bold 15px system-ui';
  ctx.fillText('Done', W/2, by + 92);
  ctx.restore();
}

function drawStatsPanel(ctx, W, H) {
  ctx.save();
  const hudH = H * 0.07;
  const panH = 280;
  const panY = hudH;
  ctx.fillStyle = 'rgba(27,27,31,0.95)';
  ctx.fillRect(0, panY, W, panH);
  ctx.fillStyle = '#1DE9B6';
  ctx.font = 'bold 15px system-ui';
  ctx.textAlign = 'left';
  ctx.fillText('Algorithm Comparison', 20, panY + 28);
  const cw = W, col1 = 20, col2 = W*0.55, col3 = W*0.80;
  ctx.fillStyle = 'rgba(255,255,255,0.6)';
  ctx.font = 'bold 11px system-ui';
  ctx.fillText('Metric', col1, panY + 56);
  ctx.fillStyle = '#1DE9B6'; ctx.textAlign = 'center';
  ctx.fillText('A*', col2, panY + 56);
  ctx.fillStyle = '#FFB74D';
  ctx.fillText('Dijkstra', col3, panY + 56);
  ctx.strokeStyle = 'rgba(255,255,255,0.15)';
  ctx.beginPath(); ctx.moveTo(14, panY + 66); ctx.lineTo(W-14, panY + 66); ctx.stroke();
  const rows = [['Time (ms)', '0.14', '0.47'], ['Nodes explored', '9', '27'], ['Path distance (m)', '81.6', '81.6']];
  rows.forEach((r, i) => {
    const y = panY + 90 + i*26;
    ctx.fillStyle = 'rgba(255,255,255,0.75)';
    ctx.font = '12px system-ui';
    ctx.textAlign = 'left';
    ctx.fillText(r[0], col1, y);
    ctx.fillStyle = '#fff'; ctx.font = 'bold 12px system-ui'; ctx.textAlign = 'center';
    ctx.fillText(r[1], col2, y); ctx.fillText(r[2], col3, y);
  });
  ctx.fillStyle = '#1DE9B6';
  ctx.font = '12px system-ui';
  ctx.textAlign = 'center';
  ctx.fillText('A* was 70.2% faster, 66.7% fewer nodes explored', W/2, panY + 192);
  // Download button
  ctx.strokeStyle = '#1DE9B6'; ctx.lineWidth = 2;
  roundRect(ctx, 20, panY + 210, W-40, 44, 10); ctx.stroke();
  ctx.fillStyle = '#1DE9B6';
  ctx.font = 'bold 13px system-ui';
  ctx.fillText('↓ Download Results (CSV)', W/2, panY + 237);
  ctx.restore();
}

function roundRect(ctx, x, y, w, h, r) {
  ctx.beginPath();
  ctx.moveTo(x+r, y);
  ctx.arcTo(x+w, y,   x+w, y+h, r);
  ctx.arcTo(x+w, y+h, x,   y+h, r);
  ctx.arcTo(x,   y+h, x,   y,   r);
  ctx.arcTo(x,   y,   x+w, y,   r);
  ctx.closePath();
}

// -----------------------------------------------------------------------------
// Scene definitions — one per state.
// -----------------------------------------------------------------------------
const SCENES = {
  // 01 — ON_TRACK full straight corridor
  on_track(ctx, W, H) {
    const wps = [];
    // Anchor 0.8 m ahead
    wps.push({bearing: 0, distance: 0.9, x: 0, z: 0.9});
    // Straight corridor: 2, 4, 7, 12, 20 meters
    [2, 4, 7, 12, 20].forEach(d => wps.push({bearing: 0, distance: d, x: 0, z: d}));
    const pts = project(ctx, W, H, wps, {camX: 0, camZ: 0, camYaw: 0});
    drawFloorPath(ctx, W, H, pts, 1);
    drawChevrons(ctx, pts, 1);
    if (pts.length) drawDestinationPin(ctx, W, H, pts[pts.length-1].cx, pts[pts.length-1].cy);
    drawInstructionCard(ctx, W, H, {icon:'⬆', label:'Go straight', distStr:'2.0m', totalStr:'81m', destName:'HPC Laboratory', accent:'#4CAF50'});
    drawMinimap(ctx, W, H, 'F3', 0);
    drawTopHud(ctx, W, H);
    drawBottomHud(ctx, W, H, {instruction:'Go straight — Floor 3 Corridor — East', distance:'2.0 m', eta:'2s', floor:'3', wp:'3 / 9'});
  },

  // 02 — DRIFTING (bearing ~40° right, path dimmed + edge chevron)
  drifting(ctx, W, H) {
    const wps = [];
    wps.push({bearing: 0, distance: 0.9, x: 0, z: 0.9});
    // Target is 40° to the right, distance 8 m
    const tbR = 40;
    [2, 4, 6, 8].forEach(d => wps.push({bearing: tbR, distance: d, x: d*Math.sin(rad(tbR)), z: d*Math.cos(rad(tbR))}));
    const pts = project(ctx, W, H, wps, {camX:0, camZ:0, camYaw:0});
    drawFloorPath(ctx, W, H, pts, 0.4);
    drawChevrons(ctx, pts, 0.4);
    if (pts.length) drawDestinationPin(ctx, W, H, pts[pts.length-1].cx, pts[pts.length-1].cy);
    drawEdgeChevron(ctx, W, H, 40);
    drawInstructionCard(ctx, W, H, {icon:'→', label:'Bear right', distStr:'4.0m', totalStr:'42m', destName:'Computer Lab 101', accent:'#FFB74D'});
    drawMinimap(ctx, W, H, 'F1', -40);
    drawTopHud(ctx, W, H);
    drawBottomHud(ctx, W, H, {instruction:'Bear right — Floor 1 Corridor — West', distance:'4.0 m', eta:'3s', floor:'1', wp:'4 / 7'});
  },

  // 03 — OFF_AXIS (big magenta arrow)
  off_axis(ctx, W, H) {
    drawTurnArrow(ctx, W, H, 85);
    drawInstructionCard(ctx, W, H, {icon:'↱', label:'Turn right', distStr:'6.2m', totalStr:'38m', destName:"Dean's Office", accent:'#FF1493'});
    drawMinimap(ctx, W, H, 'F2', -85);
    drawTopHud(ctx, W, H);
    drawBottomHud(ctx, W, H, {instruction:'Turn right — Floor 2 Corridor — Centre', distance:'6.2 m', eta:'4s', floor:'2', wp:'5 / 8'});
  },

  // 04 — WRONG_WAY (U-turn overlay)
  wrong_way(ctx, W, H) {
    drawTurnAroundOverlay(ctx, W, H);
    drawMinimap(ctx, W, H, 'F0', 170);
    drawTopHud(ctx, W, H);
    drawBottomHud(ctx, W, H, {instruction:'Turn around — Main Lobby (Vestibils)', distance:'8.5 m', eta:'—', floor:'0', wp:'2 / 8'});
  },

  // 05 — CALIBRATION
  calibration(ctx, W, H) {
    drawCalibrationOverlay(ctx, W, H);
  },

  // 06 — ARRIVAL
  arrival(ctx, W, H) {
    drawArrivalScreen(ctx, W, H);
  },

  // 07 — WRONG_WAY toast (not full overlay, just the red toast)
  wrong_way_toast(ctx, W, H) {
    const wps = [];
    wps.push({bearing: 0, distance: 0.9, x: 0, z: 0.9});
    [2, 4, 7, 12].forEach(d => wps.push({bearing: 0, distance: d, x: 0, z: d}));
    const pts = project(ctx, W, H, wps, {camX: 0, camZ: 0, camYaw: 0});
    drawFloorPath(ctx, W, H, pts, 1);
    drawChevrons(ctx, pts, 1);
    if (pts.length) drawDestinationPin(ctx, W, H, pts[pts.length-1].cx, pts[pts.length-1].cy);
    drawInstructionCard(ctx, W, H, {icon:'⬆', label:'Go straight', distStr:'4.0m', totalStr:'62m', destName:'Faculty Library', accent:'#4CAF50'});
    drawWrongWayToast(ctx, W, H);
    drawMinimap(ctx, W, H, 'F2', 0);
    drawTopHud(ctx, W, H);
    drawBottomHud(ctx, W, H, {instruction:'Go straight — Floor 2 Corridor — Centre', distance:'4.0 m', eta:'3s', floor:'2', wp:'3 / 6'});
  },

  // 08 — LIVE STATS
  stats(ctx, W, H) {
    const wps = [];
    wps.push({bearing: 0, distance: 0.9, x: 0, z: 0.9});
    [2, 4, 7, 12].forEach(d => wps.push({bearing: 0, distance: d, x: 0, z: d}));
    const pts = project(ctx, W, H, wps, {camX: 0, camZ: 0, camYaw: 0});
    drawFloorPath(ctx, W, H, pts, 0.6);
    drawChevrons(ctx, pts, 0.6);
    if (pts.length) drawDestinationPin(ctx, W, H, pts[pts.length-1].cx, pts[pts.length-1].cy);
    drawTopHud(ctx, W, H);
    drawStatsPanel(ctx, W, H);
    drawBottomHud(ctx, W, H, {instruction:'Go straight — Floor 1 Corridor — West', distance:'4.0 m', eta:'3s', floor:'1', wp:'3 / 7'});
  },

  // 09 — Multi-turn path (corner markers visible)
  multi_turn(ctx, W, H) {
    // Path bends 40° right at 6 m, then continues
    const wps = [];
    wps.push({bearing: 0, distance: 0.9, x: 0, z: 0.9});
    wps.push({bearing: 0, distance: 2, x: 0, z: 2});
    wps.push({bearing: 0, distance: 4, x: 0, z: 4});
    wps.push({bearing: 0, distance: 6, x: 0, z: 6});
    // After the bend
    wps.push({bearing: 18, distance: 9, x: 9*Math.sin(rad(18)), z: 9*Math.cos(rad(18))});
    wps.push({bearing: 24, distance: 13, x: 13*Math.sin(rad(24)), z: 13*Math.cos(rad(24))});
    const pts = project(ctx, W, H, wps, {camX: 0, camZ: 0, camYaw: 0});
    drawFloorPath(ctx, W, H, pts, 1);
    drawChevrons(ctx, pts, 1);
    drawTurnMarkers(ctx, pts);
    if (pts.length) drawDestinationPin(ctx, W, H, pts[pts.length-1].cx, pts[pts.length-1].cy);
    drawInstructionCard(ctx, W, H, {icon:'↱', label:'Bear right at next corner', distStr:'6.0m', totalStr:'64m', destName:'AI Research Lab 301', accent:'#FFB74D'});
    drawMinimap(ctx, W, H, 'F3', 0);
    drawTopHud(ctx, W, H);
    drawBottomHud(ctx, W, H, {instruction:'Go straight — Floor 3 Corridor — West', distance:'6.0 m', eta:'4s', floor:'3', wp:'2 / 9'});
  },
};

window.SCENES = SCENES;

// Export helpers used by walkthrough.html
window.SCENES.renderPath = function(ctx, W, H, waypoints, alpha) {
  const pts = project(ctx, W, H, waypoints);
  drawFloorPath(ctx, W, H, pts, alpha);
  drawChevrons(ctx, pts, alpha);
  drawTurnMarkers(ctx, pts);
  if (pts.length) drawDestinationPin(ctx, W, H, pts[pts.length-1].cx, pts[pts.length-1].cy);
  return pts;
};
window.SCENES.renderHud = function(ctx, W, H, opts) {
  drawInstructionCard(ctx, W, H, {
    icon: opts.icon, label: opts.label,
    distStr: opts.dist, totalStr: opts.total,
    destName: opts.destName, accent: opts.accent,
    state: 'ON_TRACK',
  });
  drawMinimap(ctx, W, H, opts.minimapFloor || 'F0', opts.minimapYaw || 0);
  drawTopHud(ctx, W, H);
  drawBottomHud(ctx, W, H, {
    instruction: opts.bottomLabel,
    distance: opts.bottomDist,
    eta: opts.eta,
    floor: opts.floor,
    wp: opts.wp,
  });
};
window.SCENES.drawEdgeChevron = drawEdgeChevron;
window.SCENES.drawTurnArrow = drawTurnArrow;
window.SCENES.drawTurnAroundOverlay = drawTurnAroundOverlay;
window.SCENES.drawMinimap = drawMinimap;
window.SCENES.drawTopHud = drawTopHud;
window.SCENES.drawBottomHud = drawBottomHud;
