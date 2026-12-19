/*
 * Larptok — the same video, twice.
 *
 * A phone shows one short video. Every few seconds it turns and swaps its
 * screen between what everyone else sees (a few hundred likes, no badge) and
 * what you see in Larptok (millions, a verified check, confetti). Hearts and
 * banknotes — the logo is made of them — drift up around it. Click or tap to
 * flip it yourself.
 */
export default function scene(stage) {
  const { THREE, frame } = stage;
  stage.lights({ ambient: 0.85, key: 2.2, rim: 24 });
  stage.environment(0.7);

  const root = new THREE.Group();
  frame.add(root);
  root.add(stage.halo(stage.accent, 8, 0.22));

  const random = (seed) => {
    const x = Math.sin(seed * 127.1) * 43758.5453;
    return x - Math.floor(x);
  };

  /* ------------------------------------------------------ floating things */

  const sprite = (draw, w, h) => {
    const c = document.createElement('canvas');
    c.width = w;
    c.height = h;
    draw(c.getContext('2d'), w, h);
    const texture = new THREE.CanvasTexture(c);
    texture.colorSpace = THREE.SRGBColorSpace;
    texture.anisotropy = 4;
    return texture;
  };

  const heartPath = (g, cx, cy, s) => {
    g.beginPath();
    g.moveTo(cx, cy + s * 0.35);
    g.bezierCurveTo(cx - s * 0.9, cy - s * 0.25, cx - s * 0.45, cy - s * 0.95, cx, cy - s * 0.45);
    g.bezierCurveTo(cx + s * 0.45, cy - s * 0.95, cx + s * 0.9, cy - s * 0.25, cx, cy + s * 0.35);
    g.closePath();
  };

  const heartTexture = sprite((g, w, h) => {
    const grad = g.createLinearGradient(0, 0, w, h);
    grad.addColorStop(0, '#ff86a8');
    grad.addColorStop(1, '#ff2d55');
    g.fillStyle = grad;
    heartPath(g, w / 2, h / 2 + h * 0.08, w * 0.62);
    g.fill();
  }, 128, 128);

  const billTexture = sprite((b) => {
    b.fillStyle = '#cfd8b8';
    b.strokeStyle = '#1d3d2a';
    b.lineWidth = 4;
    b.beginPath();
    if (b.roundRect) b.roundRect(2, 2, 236, 100, 8);
    else b.rect(2, 2, 236, 100);
    b.fill();
    b.stroke();
    b.setLineDash([6, 4]);
    b.lineWidth = 2;
    b.strokeStyle = '#2b5a3d';
    b.strokeRect(12, 12, 216, 80);
    b.setLineDash([]);
    b.fillStyle = '#8fae7c';
    b.beginPath();
    b.ellipse(120, 52, 28, 32, 0, 0, Math.PI * 2);
    b.fill();
    b.fillStyle = '#1d3d2a';
    b.font = '700 30px Georgia, serif';
    b.textAlign = 'center';
    b.fillText('♪', 120, 63);
    b.font = '700 22px Georgia, serif';
    b.fillText('100', 36, 40);
    b.fillText('100', 204, 88);
  }, 240, 104);

  const makeSwarm = (count, geometry, texture) => {
    const mesh = new THREE.InstancedMesh(
      geometry,
      new THREE.MeshStandardMaterial({ map: texture, side: THREE.DoubleSide, roughness: 0.7, transparent: true, alphaTest: 0.2 }),
      count,
    );
    mesh.instanceMatrix.setUsage(THREE.DynamicDrawUsage);
    root.add(mesh);
    return mesh;
  };

  const HEARTS = Math.round(22 * (stage.quality > 0.8 ? 1 : 0.7));
  const BILLS = Math.round(16 * (stage.quality > 0.8 ? 1 : 0.7));
  const hearts = makeSwarm(HEARTS, new THREE.PlaneGeometry(0.32, 0.32), heartTexture);
  const bills = makeSwarm(BILLS, new THREE.PlaneGeometry(0.56, 0.24), billTexture);
  const seed = (i, k) => ({
    x: (random(i * 7 + k) - 0.5) * 6.2,
    y: (random(i * 7 + k + 1) - 0.5) * 5.6,
    z: -0.5 - random(i * 7 + k + 2) * 2.4 + (i % 3 === 0 ? 2 : 0),
    rise: 0.22 + random(i * 7 + k + 3) * 0.3,
    sway: random(i * 7 + k + 4) * Math.PI * 2,
    spin: (random(i * 7 + k + 5) - 0.5) * 2,
    burst: 0,
  });
  const heartState = Array.from({ length: HEARTS }, (_, i) => seed(i, 11));
  const billState = Array.from({ length: BILLS }, (_, i) => seed(i, 53));
  const dummy = new THREE.Object3D();

  /* --------------------------------------------------------------- phone */

  let larp = true;

  const phone = new THREE.Group();
  root.add(phone);
  const body = new THREE.Mesh(stage.slab(1.9, 3.8, 0.16, 0.3), stage.mat.solid(0x141418, { roughness: 0.35, metalness: 0.5 }));
  body.position.z = -0.09;
  phone.add(body);
  phone.add(stage.edges(stage.slab(1.9, 3.8, 0.16, 0.3), stage.accentHi, 0.18));

  const fmt = (n) => (n >= 1e6 ? `${(n / 1e6).toFixed(1).replace('.0', '')}M` : n >= 1e3 ? `${(n / 1e3).toFixed(1).replace('.0', '')}K` : String(n));

  const screen = stage.plate(1.76, 3.66, (g, w, h) => {
    const s = w / 1.76;
    const r = s * 0.2;
    g.save();
    g.beginPath();
    if (g.roundRect) g.roundRect(0, 0, w, h, r);
    else g.rect(0, 0, w, h);
    g.clip();

    // The video: the same abstract clip as the "Try it" phone.
    const bg = g.createLinearGradient(0, 0, w * 0.3, h);
    bg.addColorStop(0, '#3b0a35');
    bg.addColorStop(0.7, '#08121f');
    g.fillStyle = bg;
    g.fillRect(0, 0, w, h);
    const blob = (x, y, rad, color) => {
      const gr = g.createRadialGradient(x, y, 0, x, y, rad);
      gr.addColorStop(0, color);
      gr.addColorStop(1, 'rgba(0,0,0,0)');
      g.fillStyle = gr;
      g.fillRect(0, 0, w, h);
    };
    blob(w * 0.25, h * 0.2, w * 0.9, 'rgba(255,106,160,0.75)');
    blob(w * 0.85, h * 0.7, w * 0.8, 'rgba(36,217,232,0.6)');
    const ball = g.createRadialGradient(w * 0.44, h * 0.38, 0, w * 0.5, h * 0.43, w * 0.24);
    ball.addColorStop(0, '#ffffff');
    ball.addColorStop(0.3, '#ffd2e0');
    ball.addColorStop(1, '#ff2d6f');
    g.fillStyle = ball;
    g.beginPath();
    g.arc(w * 0.5, h * 0.43, w * 0.23, 0, Math.PI * 2);
    g.fill();

    // Top tabs.
    g.textAlign = 'center';
    g.textBaseline = 'middle';
    g.font = stage.font.body(Math.round(s * 0.085), 600);
    g.fillStyle = 'rgba(255,255,255,0.6)';
    g.fillText('Following', w * 0.36, h * 0.085);
    g.fillStyle = '#fff';
    g.fillText('For You', w * 0.64, h * 0.085);
    g.fillRect(w * 0.6, h * 0.1, w * 0.08, s * 0.012);

    // Right rail: avatar, like, comment, save, share.
    const rx = w * 0.86;
    g.fillStyle = '#111';
    g.strokeStyle = '#fff';
    g.lineWidth = s * 0.012;
    g.beginPath();
    g.arc(rx, h * 0.47, s * 0.1, 0, Math.PI * 2);
    g.fill();
    g.stroke();
    if (larp) {
      g.strokeStyle = '#25f4ee';
      g.lineWidth = s * 0.02;
      g.beginPath();
      g.arc(rx, h * 0.47, s * 0.13, 0, Math.PI * 2);
      g.stroke();
    }
    const counts = larp ? [2400000, 48300, 310000, 95200] : [412, 23, 9, 4];
    const icons = ['♥', '…', '★', '➦'];
    counts.forEach((n, i) => {
      const y = h * (0.57 + i * 0.085);
      g.fillStyle = i === 0 ? '#ff2d55' : '#fff';
      g.font = stage.font.body(Math.round(s * 0.13), 700);
      g.fillText(icons[i], rx, y);
      g.fillStyle = '#fff';
      g.font = stage.font.body(Math.round(s * 0.06), 700);
      g.fillText(fmt(n), rx, y + s * 0.09);
    });

    // Name, badge, caption.
    g.textAlign = 'left';
    g.textBaseline = 'alphabetic';
    g.fillStyle = '#fff';
    g.font = stage.font.body(Math.round(s * 0.085), 700);
    const name = larp ? 'larp.king' : 'larp.king';
    g.fillText(name, s * 0.08, h * 0.83);
    if (larp) {
      const bx = s * 0.08 + g.measureText(name).width + s * 0.06;
      const by = h * 0.83 - s * 0.03;
      g.fillStyle = '#20d5ec';
      g.beginPath();
      g.arc(bx, by, s * 0.035, 0, Math.PI * 2);
      g.fill();
      g.strokeStyle = '#fff';
      g.lineWidth = s * 0.011;
      g.beginPath();
      g.moveTo(bx - s * 0.017, by);
      g.lineTo(bx - s * 0.003, by + s * 0.014);
      g.lineTo(bx + s * 0.019, by - s * 0.013);
      g.stroke();
    }
    g.font = stage.font.body(Math.round(s * 0.062), 500);
    g.fillStyle = 'rgba(255,255,255,0.9)';
    g.fillText(larp ? 'Just hit 2.4M likes 🎉 #larp' : 'first try at this lol', s * 0.08, h * 0.875);

    // Tab bar.
    g.fillStyle = '#000';
    g.fillRect(0, h * 0.92, w, h * 0.08);
    g.fillStyle = '#fff';
    g.beginPath();
    if (g.roundRect) g.roundRect(w * 0.43, h * 0.935, w * 0.14, h * 0.035, s * 0.02);
    else g.rect(w * 0.43, h * 0.935, w * 0.14, h * 0.035);
    g.fill();

    if (larp) {
      g.textAlign = 'center';
      g.fillStyle = 'rgba(255,134,168,0.95)';
      g.font = stage.font.mono(Math.round(s * 0.048), 500);
      g.fillText('ONLY VISIBLE ON YOUR PHONE', w / 2, h * 0.15);
    }
    g.restore();
  }, { resolution: 360 });
  screen.position.z = 0.0;
  phone.add(screen);

  // A badge that pops out of the screen in the larped view.
  const check = new THREE.Group();
  const disc = new THREE.Mesh(new THREE.CylinderGeometry(0.22, 0.22, 0.06, 40), stage.mat.metal(new THREE.Color('#20d5ec'), { roughness: 0.3 }));
  disc.rotation.x = Math.PI / 2;
  check.add(disc);
  const tick = new THREE.Mesh(
    new THREE.TubeGeometry(
      new THREE.CatmullRomCurve3([new THREE.Vector3(-0.1, 0, 0), new THREE.Vector3(-0.025, -0.075, 0), new THREE.Vector3(0.11, 0.08, 0)], false, 'centripetal'),
      20,
      0.025,
      8,
    ),
    stage.mat.solid(0xffffff, { roughness: 0.3 }),
  );
  tick.position.z = 0.045;
  check.add(tick);
  check.position.set(0.75, 1.55, 0.35);
  phone.add(check);

  let label = '';
  const plate = stage.plate(4, 0.36, (g, w, h) => {
    g.fillStyle = '#f2f5f2';
    g.font = stage.font.mono(Math.round(h * 0.42));
    g.textBaseline = 'middle';
    g.textAlign = 'center';
    g.fillText(label, w / 2, h / 2);
  });
  plate.position.set(0, -2.3, 1.2);
  frame.add(plate);
  const fit = (view) => {
    plate.visible = stage.mode === 'hero' && view.wide;
  };
  stage.onResize(fit);
  fit(stage.view);
  const say = (text) => {
    if (text === label) return;
    label = text;
    plate.userData.redraw();
  };
  say('In Larptok — only you see it');

  /* ----------------------------------------------------------- behaviour */

  let shown = 1;
  let flipped = 0;
  let turned = true;
  const flip = () => {
    larp = !larp;
    flipped = 0;
    turned = false;
    if (larp) {
      for (const f of heartState) f.burst = 1;
      for (const f of billState) f.burst = 1;
    }
    say(larp ? 'In Larptok — only you see it' : 'What everyone else sees');
  };
  stage.onClick(flip);

  const drift = (mesh, state, time, delta, scale) => {
    for (let i = 0; i < state.length; i += 1) {
      const f = state[i];
      f.burst = Math.max(0, f.burst - delta * 0.8);
      f.y += (f.rise + f.burst * 1.6) * delta;
      if (f.y > 3) {
        f.y = -3;
        f.x = (random(i + time) - 0.5) * 6.2;
      }
      dummy.position.set(f.x + Math.sin(time * 0.7 + f.sway) * 0.3, f.y, f.z);
      dummy.rotation.set(Math.sin(time * 0.9 + f.sway) * 0.5, Math.sin(time * 0.6 + f.sway) * f.spin, Math.cos(time * 0.8 + f.sway) * 0.4);
      dummy.scale.setScalar(scale);
      dummy.updateMatrix();
      mesh.setMatrixAt(i, dummy.matrix);
    }
    mesh.instanceMatrix.needsUpdate = true;
  };

  stage.onFrame((time, delta) => {
    root.rotation.y = stage.yaw * 0.5;
    root.rotation.x = stage.pitch * 0.6;
    flipped += delta;
    if (flipped > 4.5) flip();

    // Turn half way round, swap the screen out of sight, turn back.
    shown += ((larp ? 1 : 0) - shown) * Math.min(1, delta * 3.2);
    const t = Math.min(1, flipped / 0.7);
    const angle = Math.sin(t * Math.PI) * Math.PI * 0.5;
    if (t >= 0.5 && !turned) {
      screen.userData.redraw();
      turned = true;
    }
    phone.rotation.y = -0.3 + angle + Math.sin(time * 0.6) * 0.06;
    phone.rotation.z = 0.04 + Math.sin(time * 0.5) * 0.02;
    phone.position.y = 0.1 + Math.sin(time * 0.8) * 0.06;
    check.scale.setScalar(Math.max(0.001, shown));
    check.rotation.y = Math.sin(time * 1.6) * 0.5;
    check.position.z = 0.35 + Math.sin(time * 1.2) * 0.05;

    drift(hearts, heartState, time, delta, 0.6 + shown * 0.5);
    drift(bills, billState, time, delta, 0.5 + shown * 0.5);
  });
}
