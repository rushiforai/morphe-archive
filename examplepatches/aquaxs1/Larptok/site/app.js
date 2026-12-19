/*
 * Larptok — the "Try it" preview.
 *
 * Everything happens in this page: nothing you type leaves the browser and
 * nothing is stored. The phone is a drawing; the real app changes TikTok
 * itself, on your phone only.
 */
(() => {
  const $ = (id) => document.getElementById(id);
  const phone = $('phone');
  if (!phone) return;

  const reduced = window.matchMedia('(prefers-reduced-motion: reduce)').matches;

  /* The values everyone else sees. */
  const REAL = { likes: 412, comments: 23, saves: 9, shares: 4, caption: 'first try at this lol', user: 'larp.king' };

  const state = {
    view: 'larp',
    effect: 'confetti',
    order: ['profile', 'like', 'comment', 'save', 'share'],
  };

  /* ------------------------------------------------------------- numbers */

  // Same rules as the app: 1.2M, 48,3K, 15000 – empty keeps the real value.
  const parse = (text, fallback) => {
    const raw = String(text || '').trim().replace(/\s+/g, '');
    if (!raw) return fallback;
    const m = raw.match(/^(\d+(?:[.,]\d+)*)([kKmMbB]?)$/);
    if (!m) return fallback;
    const mult = { k: 1e3, m: 1e6, b: 1e9 }[m[2].toLowerCase()] || 1;
    let n;
    if (mult > 1) {
      n = parseFloat(m[1].replace(/[.,](?=\d{3}(?:\D|$))/g, '').replace(',', '.'));
    } else {
      n = Number(m[1].replace(/[.,]/g, ''));
    }
    return Number.isFinite(n) ? Math.round(n * mult) : fallback;
  };

  const short = (n) => {
    if (n >= 1e9) return `${(n / 1e9).toFixed(1).replace(/\.0$/, '')}B`;
    if (n >= 1e6) return `${(n / 1e6).toFixed(1).replace(/\.0$/, '')}M`;
    if (n >= 1e4) return `${(n / 1e3).toFixed(1).replace(/\.0$/, '')}K`;
    return n.toLocaleString('en-US');
  };

  /* --------------------------------------------------------------- tabs */

  const tabs = [...document.querySelectorAll('#try .ctabs [role="tab"]')];
  const panels = [...document.querySelectorAll('#try .cpanel')];
  const showTab = (name, focus) => {
    tabs.forEach((t) => {
      const on = t.dataset.tab === name;
      t.setAttribute('aria-selected', String(on));
      t.tabIndex = on ? 0 : -1;
      if (on && focus) t.focus();
    });
    panels.forEach((p) => {
      p.hidden = p.dataset.panel !== name;
    });
  };
  tabs.forEach((t, i) => {
    t.addEventListener('click', () => showTab(t.dataset.tab));
    t.addEventListener('keydown', (e) => {
      const next = { ArrowRight: i + 1, ArrowLeft: i - 1, Home: 0, End: tabs.length - 1 }[e.key];
      if (next === undefined) return;
      e.preventDefault();
      showTab(tabs[(next + tabs.length) % tabs.length].dataset.tab, true);
    });
  });
  showTab('video');

  // "Try it" buttons on the feature cards jump here and open their tab.
  for (const btn of document.querySelectorAll('[data-try]')) {
    btn.addEventListener('click', () => {
      const name = btn.dataset.try;
      showTab(name);
      setView('larp');
      document.getElementById('try').scrollIntoView({ behavior: reduced ? 'auto' : 'smooth', block: 'start' });
      const panel = panels.find((p) => p.dataset.panel === name);
      if (panel) {
        panel.classList.remove('flash');
        void panel.offsetWidth;
        panel.classList.add('flash');
      }
    });
  }

  /* ---------------------------------------------------------- compare */

  const compareButtons = [...document.querySelectorAll('#try .compare button')];
  const setView = (view) => {
    state.view = view;
    compareButtons.forEach((b) => b.setAttribute('aria-pressed', String(b.dataset.view === view)));
    render();
  };
  compareButtons.forEach((b) => b.addEventListener('click', () => setView(b.dataset.view)));

  /* ----------------------------------------------------- effect chips */

  const EFFECTS = [
    ['none', 'Off'],
    ['snow', '❄️ Snow'],
    ['rain', '🌧️ Rain'],
    ['confetti', '🎉 Confetti'],
    ['hearts', '💗 Hearts'],
    ['sparkles', '✨ Sparkles'],
    ['stars', '🌠 Shooting stars'],
    ['leaves', '🍂 Leaves'],
    ['bubbles', '🫧 Bubbles'],
  ];
  const chips = $('fxChips');
  for (const [key, label] of EFFECTS) {
    const b = document.createElement('button');
    b.type = 'button';
    b.textContent = label;
    b.dataset.fx = key;
    b.setAttribute('aria-pressed', String(key === state.effect));
    b.addEventListener('click', () => {
      state.effect = key;
      for (const c of chips.children) c.setAttribute('aria-pressed', String(c.dataset.fx === key));
      resetParticles();
      render();
    });
    chips.appendChild(b);
  }

  /* ----------------------------------------------------- button order */

  const NAMES = { profile: 'Profile / follow', like: 'Like', comment: 'Comments', save: 'Save', share: 'Share' };
  const orderList = $('order');
  const drawOrder = () => {
    orderList.textContent = '';
    state.order.forEach((key, i) => {
      const li = document.createElement('li');
      const name = document.createElement('span');
      name.textContent = NAMES[key];
      const up = document.createElement('button');
      up.type = 'button';
      up.textContent = '↑';
      up.setAttribute('aria-label', `Move ${NAMES[key]} up`);
      up.disabled = i === 0;
      const down = document.createElement('button');
      down.type = 'button';
      down.textContent = '↓';
      down.setAttribute('aria-label', `Move ${NAMES[key]} down`);
      down.disabled = i === state.order.length - 1;
      const move = (d) => {
        const j = i + d;
        [state.order[i], state.order[j]] = [state.order[j], state.order[i]];
        drawOrder();
        render();
        const again = orderList.children[j]?.querySelectorAll('button')[d < 0 ? 0 : 1];
        if (again && !again.disabled) again.focus();
        else orderList.children[j]?.querySelector('button:not(:disabled)')?.focus();
      };
      up.addEventListener('click', () => move(-1));
      down.addEventListener('click', () => move(1));
      li.append(name, up, down);
      orderList.appendChild(li);
    });
  };
  drawOrder();

  /* ------------------------------------------------------- background */

  const hexA = (hex, a) => {
    const v = parseInt(hex.slice(1), 16);
    return `rgba(${(v >> 16) & 255}, ${(v >> 8) & 255}, ${v & 255}, ${a})`;
  };

  const pattern = (kind, c1, c2) => {
    switch (kind) {
      case 'dots':
        return [`radial-gradient(${c2} 22%, transparent 24%) 0 0 / 22px 22px`, c1];
      case 'stripes':
        return [`repeating-linear-gradient(90deg, ${c1} 0 12px, ${c2} 12px 24px)`];
      case 'checker':
        return [`conic-gradient(${c2} 25%, ${c1} 0 50%, ${c2} 0 75%, ${c1} 0) 0 0 / 32px 32px`];
      case 'grid':
        return [`linear-gradient(${c2} 2px, transparent 2px) 0 0 / 26px 26px`, `linear-gradient(90deg, ${c2} 2px, transparent 2px) 0 0 / 26px 26px`, c1];
      case 'waves':
        return [`radial-gradient(circle at 50% 100%, transparent 14px, ${c2} 15px 19px, transparent 20px) 0 0 / 40px 22px`, c1];
      case 'diagonal':
      default:
        return [`repeating-linear-gradient(45deg, ${c1} 0 14px, ${c2} 14px 28px)`];
    }
  };

  /* ------------------------------------------------------------ render */

  const val = (id) => $(id).value;

  function render() {
    const larp = state.view === 'larp';
    phone.dataset.view = state.view;

    const exact = larp && $('inExact').checked;
    const fmt = (n) => (exact ? n.toLocaleString('en-US') : short(n));
    const pick = (id, real) => (larp ? parse(val(id), real) : real);
    $('cLikes').textContent = fmt(pick('inLikes', REAL.likes));
    $('cComments').textContent = fmt(pick('inComments', REAL.comments));
    $('cSaves').textContent = fmt(pick('inSaves', REAL.saves));
    $('cShares').textContent = fmt(pick('inShares', REAL.shares));
    const caption = val('inCaption').trim();
    $('pCaption').textContent = larp && caption ? caption : REAL.caption;
    const user = val('inUser').trim().replace(/^@/, '') || REAL.user;
    $('pUser').textContent = `@${user}`;

    phone.dataset.verified = String(larp && $('inVerified').checked);
    phone.dataset.font = larp ? val('inFont') : 'tiktok';
    phone.dataset.deco = larp ? val('inDeco') : 'none';

    const bg = larp ? val('inBg') : 'none';
    phone.dataset.bg = bg;
    // Backgrounds replace TikTok's own surfaces – here the status and tab bar.
    const alpha = Number(val('inOpacity')) / 100;
    let fill = '';
    if (bg === 'color') {
      fill = `linear-gradient(160deg, ${hexA(val('inBg1'), alpha)}, ${hexA(val('inBg2'), alpha)})`;
    } else if (bg === 'pattern') {
      fill = pattern(val('inPattern'), hexA(val('inBg1'), alpha), hexA(val('inBg2'), alpha)).join(', ');
    }
    for (const layer of [$('bgTop'), $('bgTab')]) layer.style.background = fill;

    // Feed buttons in the chosen order (others see TikTok's).
    const order = larp ? state.order : ['profile', 'like', 'comment', 'save', 'share'];
    const rail = $('rail');
    for (const key of order) rail.appendChild(rail.querySelector(`[data-k="${key}"]`));

    $('watermark').textContent = larp ? '🎭 Only visible on your phone' : '👀 What everyone else sees';
    running = larp && state.effect !== 'none';
    if (running) start();
    else ctx.clearRect(0, 0, W(), H());
  }

  for (const el of document.querySelectorAll('#try .controls input, #try .controls select, #try .controls textarea')) {
    el.addEventListener('input', render);
    el.addEventListener('change', render);
  }

  /* ----------------------------------------------------------- effects */

  const canvas = $('fx');
  const ctx = canvas.getContext('2d');
  let particles = [];
  let running = false;
  let visible = true;
  let frame = 0;
  let last = 0;

  const size = () => {
    const ratio = Math.min(window.devicePixelRatio || 1, 2);
    canvas.width = Math.round(canvas.clientWidth * ratio);
    canvas.height = Math.round(canvas.clientHeight * ratio);
    ctx.setTransform(ratio, 0, 0, ratio, 0, 0);
  };
  window.addEventListener('resize', size);
  size();

  const W = () => canvas.clientWidth;
  const H = () => canvas.clientHeight;
  const CONFETTI = ['#ff2d6f', '#25f4ee', '#ffd34d', '#7cff6b', '#a970ff', '#ffffff'];
  const LEAVES = ['#d9591c', '#f0a12b', '#b5321e', '#e3c04a'];

  const spawn = (fresh) => {
    const e = state.effect;
    const p = {
      x: Math.random() * W(),
      y: fresh ? Math.random() * H() : -20,
      r: 0,
      vx: 0,
      vy: 0,
      a: Math.random() * Math.PI * 2,
      va: (Math.random() - 0.5) * 4,
      life: 1,
      color: '#fff',
    };
    switch (e) {
      case 'snow':
        p.r = 1.2 + Math.random() * 2.6;
        p.vy = 22 + Math.random() * 30;
        p.vx = (Math.random() - 0.5) * 12;
        break;
      case 'rain':
        p.r = 10 + Math.random() * 10;
        p.vy = 360 + Math.random() * 200;
        p.vx = -40;
        break;
      case 'confetti':
        p.r = 3 + Math.random() * 3;
        p.vy = 60 + Math.random() * 70;
        p.vx = (Math.random() - 0.5) * 40;
        p.color = CONFETTI[(Math.random() * CONFETTI.length) | 0];
        break;
      case 'hearts':
      case 'bubbles':
        p.y = fresh ? Math.random() * H() : H() + 20;
        p.r = e === 'hearts' ? 6 + Math.random() * 6 : 4 + Math.random() * 9;
        p.vy = -(30 + Math.random() * 40);
        p.vx = (Math.random() - 0.5) * 10;
        p.color = e === 'hearts' ? CONFETTI[(Math.random() * 2) | 0] : '#fff';
        break;
      case 'sparkles':
        p.y = Math.random() * H();
        p.r = 1.5 + Math.random() * 3;
        p.life = fresh ? Math.random() : 1;
        p.color = Math.random() < 0.5 ? '#fff6c2' : '#ffd1e0';
        break;
      case 'stars':
        p.x = Math.random() * W() * 1.4;
        p.y = fresh ? Math.random() * H() * 0.6 : -20 - Math.random() * H() * 0.3;
        p.r = 30 + Math.random() * 40;
        p.vx = -(160 + Math.random() * 120);
        p.vy = 110 + Math.random() * 80;
        break;
      case 'leaves':
        p.r = 5 + Math.random() * 4;
        p.vy = 35 + Math.random() * 35;
        p.vx = (Math.random() - 0.5) * 30;
        p.color = LEAVES[(Math.random() * LEAVES.length) | 0];
        break;
      default:
        break;
    }
    return p;
  };

  function resetParticles() {
    particles = [];
  }

  const heart = (x, y, s) => {
    ctx.beginPath();
    ctx.moveTo(x, y + s * 0.35);
    ctx.bezierCurveTo(x - s * 0.9, y - s * 0.25, x - s * 0.45, y - s * 0.95, x, y - s * 0.45);
    ctx.bezierCurveTo(x + s * 0.45, y - s * 0.95, x + s * 0.9, y - s * 0.25, x, y + s * 0.35);
    ctx.fill();
  };

  const draw = (p) => {
    const e = state.effect;
    ctx.save();
    switch (e) {
      case 'snow':
        ctx.fillStyle = 'rgba(255,255,255,0.9)';
        ctx.beginPath();
        ctx.arc(p.x, p.y, p.r, 0, Math.PI * 2);
        ctx.fill();
        break;
      case 'rain':
        ctx.strokeStyle = 'rgba(180,220,255,0.55)';
        ctx.lineWidth = 1.2;
        ctx.beginPath();
        ctx.moveTo(p.x, p.y);
        ctx.lineTo(p.x + p.vx * 0.03, p.y - p.r);
        ctx.stroke();
        break;
      case 'confetti':
        ctx.translate(p.x, p.y);
        ctx.rotate(p.a);
        ctx.fillStyle = p.color;
        ctx.fillRect(-p.r, -p.r * 0.45, p.r * 2, p.r * 0.9);
        break;
      case 'hearts':
        ctx.fillStyle = p.color;
        ctx.globalAlpha = 0.85;
        heart(p.x, p.y, p.r * 1.4);
        break;
      case 'bubbles':
        ctx.strokeStyle = 'rgba(255,255,255,0.7)';
        ctx.fillStyle = 'rgba(160,230,255,0.12)';
        ctx.lineWidth = 1;
        ctx.beginPath();
        ctx.arc(p.x, p.y, p.r, 0, Math.PI * 2);
        ctx.fill();
        ctx.stroke();
        break;
      case 'sparkles': {
        const s = p.r * Math.sin(p.life * Math.PI) * 2;
        ctx.fillStyle = p.color;
        ctx.globalAlpha = Math.sin(p.life * Math.PI);
        ctx.translate(p.x, p.y);
        ctx.beginPath();
        ctx.moveTo(0, -s);
        ctx.quadraticCurveTo(0, 0, s, 0);
        ctx.quadraticCurveTo(0, 0, 0, s);
        ctx.quadraticCurveTo(0, 0, -s, 0);
        ctx.quadraticCurveTo(0, 0, 0, -s);
        ctx.fill();
        break;
      }
      case 'stars': {
        const len = p.r;
        const n = Math.hypot(p.vx, p.vy);
        const g = ctx.createLinearGradient(p.x, p.y, p.x - (p.vx / n) * len, p.y - (p.vy / n) * len);
        g.addColorStop(0, 'rgba(255,255,255,0.95)');
        g.addColorStop(1, 'rgba(255,255,255,0)');
        ctx.strokeStyle = g;
        ctx.lineWidth = 1.6;
        ctx.beginPath();
        ctx.moveTo(p.x, p.y);
        ctx.lineTo(p.x - (p.vx / n) * len, p.y - (p.vy / n) * len);
        ctx.stroke();
        break;
      }
      case 'leaves':
        ctx.translate(p.x, p.y);
        ctx.rotate(p.a);
        ctx.fillStyle = p.color;
        ctx.beginPath();
        ctx.ellipse(0, 0, p.r, p.r * 0.5, 0, 0, Math.PI * 2);
        ctx.fill();
        break;
      default:
        break;
    }
    ctx.restore();
  };

  const tick = (now) => {
    frame = 0;
    if (!running || !visible) {
      ctx.clearRect(0, 0, W(), H());
      return;
    }
    const speed = Number(val('inSpeed')) / 100;
    const dt = Math.min(0.05, (now - (last || now)) / 1000) * speed;
    last = now;
    const target = Math.round(10 + Number(val('inAmount')) * (state.effect === 'stars' ? 0.06 : state.effect === 'rain' ? 1.2 : 0.7));
    const filling = particles.length === 0;
    while (particles.length < target) particles.push(spawn(filling));
    if (particles.length > target) particles.length = target;

    ctx.clearRect(0, 0, W(), H());
    const t = now / 1000;
    for (let i = 0; i < particles.length; i += 1) {
      const p = particles[i];
      if (state.effect === 'sparkles') {
        p.life -= dt * 0.7;
      } else {
        const sway = state.effect === 'snow' || state.effect === 'leaves' || state.effect === 'hearts' || state.effect === 'bubbles' ? Math.sin(t * 1.5 + i) * 14 : 0;
        p.x += (p.vx + sway) * dt;
        p.y += p.vy * dt;
        p.a += p.va * dt;
      }
      const gone = p.life <= 0 || p.y > H() + 30 || p.y < -40 || p.x < -80 || p.x > W() * 1.5;
      if (gone) particles[i] = spawn(false);
      else draw(p);
    }
    if (!reduced) frame = requestAnimationFrame(tick);
  };

  function start() {
    if (frame) return;
    last = 0;
    if (reduced) {
      // One still frame instead of motion.
      particles = [];
      const n = 40;
      for (let i = 0; i < n; i += 1) particles.push(spawn(true));
      ctx.clearRect(0, 0, W(), H());
      particles.forEach(draw);
      return;
    }
    frame = requestAnimationFrame(tick);
  }

  if ('IntersectionObserver' in window) {
    new IntersectionObserver((entries) => {
      visible = entries[0].isIntersecting;
      if (visible && running) start();
    }).observe(phone);
  }

  render();
})();
