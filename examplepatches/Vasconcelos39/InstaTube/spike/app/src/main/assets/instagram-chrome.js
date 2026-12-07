// InstaTube: esconde a barra inferior e o cabeçalho do próprio Instagram,
// para o conteúdo encaixar sob a barra do YouTube.
//
// As classes CSS do Instagram são geradas e mudam toda hora, então este script
// NÃO usa nomes de classe. Ele procura por estrutura:
// - barra inferior = elemento fixo (position fixed/sticky) perto do rodapé
//   que contém pelo menos 2 links de navegação (/explore/, /reels/, /direct/inbox/ ...);
// - cabeçalho = elemento fixo no topo que contém o logo (svg aria-label="Instagram").
// Os elementos achados ganham o atributo data-instatube-hide e o CSS esconde.
//
// Pode ser injetado várias vezes (a cada página carregada): só instala uma vez.
(function () {
  if (window.__instatube) {
    window.__instatube.scan();
    return;
  }

  var NAV_SELECTOR =
    'a[href="/"], a[href="/explore/"], a[href="/reels/"], a[href="/direct/inbox/"], a[href^="/accounts/activity"]';
  var STYLE_ID = '__instatube_style';
  var state = { hide: true, timer: 0 };

  function log(msg) {
    console.log('[InstaTube] ' + msg);
  }

  function ensureStyle() {
    var style = document.getElementById(STYLE_ID);
    if (!style) {
      style = document.createElement('style');
      style.id = STYLE_ID;
      (document.head || document.documentElement).appendChild(style);
    }
    // Nas páginas de Reels a barra de baixo NÃO é removida, só fica invisível e sem
    // receber toques: o layout do Reels fica exatamente como o Instagram espera.
    // Nas outras páginas ela é removida (sobra mais espaço para o conteúdo).
    var css = state.hide
      ? '[data-instatube-hide="top-header"]{display:none !important;}' +
        'html:not([data-instatube-page="reels"]) [data-instatube-hide="bottom-nav"]{display:none !important;}' +
        'html[data-instatube-page="reels"] [data-instatube-hide="bottom-nav"]{' +
        'visibility:hidden !important;pointer-events:none !important;}'
      : '';
    // Só reescreve se mudou: trocar o CSS força o navegador a recalcular a página toda.
    if (style.textContent !== css) style.textContent = css;
  }

  var pagePath = '';
  var pageSince = 0;

  // Marca o tipo de página no <html> (o Instagram troca de página sem recarregar).
  function markPage() {
    var p = location.pathname;
    if (p !== pagePath) {
      pagePath = p;
      pageSince = Date.now();
    }
    var page = p.indexOf('/reels') === 0 || p.indexOf('/reel/') === 0 ? 'reels' : 'other';
    if (document.documentElement.getAttribute('data-instatube-page') !== page) {
      document.documentElement.setAttribute('data-instatube-page', page);
    }
  }

  function fixedAncestor(el) {
    while (el && el !== document.body && el !== document.documentElement) {
      var pos = getComputedStyle(el).position;
      if (pos === 'fixed' || pos === 'sticky') return el;
      el = el.parentElement;
    }
    return null;
  }

  function mark(el, kind) {
    if (el && !el.hasAttribute('data-instatube-hide')) {
      el.setAttribute('data-instatube-hide', kind);
      log('escondido: ' + kind + ' <' + el.tagName.toLowerCase() + '>');
      if (kind === 'bottom-nav') setTimeout(reportNavHeight, 0);
    }
  }

  // Barras já escondidas e ainda na página: não precisa varrer de novo.
  function alreadyDone() {
    var kinds = {};
    var hidden = document.querySelectorAll("[data-instatube-hide]");
    for (var i = 0; i < hidden.length; i++) {
      if (hidden[i].isConnected) kinds[hidden[i].getAttribute("data-instatube-hide")] = true;
    }
    // Só o feed tem o cabeçalho com o logo. Nas outras páginas (Reels, Conversas,
    // perfil) basta a barra de baixo. Se o cabeçalho não aparecer em 15 s, desiste:
    // varrer a página para sempre deixa o scroll travado.
    var needsHeader = location.pathname === '/' && Date.now() - pageSince < 15000;
    return kinds["bottom-nav"] && (!needsHeader || kinds["top-header"]);
  }

  // No Reels, avisa o app da altura da barra invisível do Instagram: o app estica o
  // WebView esse tanto para a faixa vazia ficar fora da tela. Fora do Reels, avisa 0.
  var lastNavHeight = -1;
  function reportNavHeight() {
    var h = 0;
    // Com uma janela aberta (compartilhar, comentários...), não estica: os botões dela
    // ficam colados no rodapé e seriam cortados (ex.: o "Enviar" do compartilhamento).
    var dialogOpen = !!document.querySelector('[role="dialog"]');
    if (!dialogOpen && document.documentElement.getAttribute('data-instatube-page') === 'reels') {
      var nav = document.querySelector('[data-instatube-hide="bottom-nav"]');
      if (nav && nav.isConnected) h = Math.round(nav.getBoundingClientRect().height);
    }
    if (h !== lastNavHeight) {
      lastNavHeight = h;
      log('navh=' + h);
    }
  }

  function scan() {
    ensureStyle();
    markPage();
    reportNavHeight();
    if (alreadyDone()) return;
    var vh = window.innerHeight;

    // Barra inferior de navegação.
    document.querySelectorAll(NAV_SELECTOR).forEach(function (a) {
      var bar = fixedAncestor(a);
      if (!bar || bar.hasAttribute('data-instatube-hide')) return;
      var r = bar.getBoundingClientRect();
      var links = bar.querySelectorAll(NAV_SELECTOR).length;
      if (links >= 2 && r.height > 0 && r.height < 120 && r.top > vh / 2) {
        mark(bar, 'bottom-nav');
      }
    });

    // Cabeçalho com o logo do Instagram.
    document.querySelectorAll('svg[aria-label="Instagram"]').forEach(function (svg) {
      var header = fixedAncestor(svg);
      if (!header) return;
      var r = header.getBoundingClientRect();
      if (r.height > 0 && r.height < 120 && r.top < vh / 3) {
        mark(header, 'top-header');
      }
    });
  }

  // Lista no log todos os elementos fixos visíveis (para achar seletores à mão).
  function report() {
    var all = document.querySelectorAll('body *');
    var found = 0;
    for (var i = 0; i < all.length; i++) {
      var el = all[i];
      var pos = getComputedStyle(el).position;
      if (pos !== 'fixed' && pos !== 'sticky') continue;
      var r = el.getBoundingClientRect();
      if (r.width === 0 || r.height === 0) continue;
      found++;
      var text = (el.innerText || '').replace(/\s+/g, ' ').slice(0, 60);
      var labels = Array.prototype.map
        .call(el.querySelectorAll('[aria-label]'), function (n) {
          return n.getAttribute('aria-label');
        })
        .slice(0, 6)
        .join('|');
      var links = Array.prototype.map
        .call(el.querySelectorAll('a[href]'), function (n) {
          return n.getAttribute('href');
        })
        .slice(0, 6)
        .join(' ');
      log(
        'fixo #' + found + ' <' + el.tagName.toLowerCase() + '> ' + pos +
        ' top=' + Math.round(r.top) + ' h=' + Math.round(r.height) +
        ' hide=' + (el.getAttribute('data-instatube-hide') || '-') +
        ' aria=[' + labels + '] links=[' + links + '] texto="' + text + '"'
      );
    }
    log('report: ' + found + ' elementos fixos em ' + location.pathname);
  }

  // O Instagram é uma SPA: a página muda sem recarregar. Reescaneia quando o DOM muda,
  // no máximo a cada 800 ms (o Reels muda o DOM o tempo todo durante o scroll).
  var touching = false;
  var lastTouchEnd = 0;
  document.addEventListener('touchstart', function () { touching = true; }, { capture: true, passive: true });
  document.addEventListener('touchend', function () { touching = false; lastTouchEnd = Date.now(); }, { capture: true, passive: true });
  document.addEventListener('touchcancel', function () { touching = false; lastTouchEnd = Date.now(); }, { capture: true, passive: true });

  function scheduleScan(delay) {
    if (state.timer) return;
    state.timer = setTimeout(function () {
      state.timer = 0;
      if (touching || Date.now() - lastTouchEnd < 700) {
        scheduleScan(700); // o usuário está rolando: deixa para depois
        return;
      }
      scan();
    }, delay);
  }

  // Janela (compartilhar, comentários) abriu ou fechou: avisa o app na hora, sem esperar
  // o scan (que espera o dedo sair da tela), para o "Enviar" aparecer logo.
  var lastDialogOpen = false;
  var observer = new MutationObserver(function () {
    var dialogOpen = !!document.querySelector('[role="dialog"]');
    if (dialogOpen !== lastDialogOpen) {
      lastDialogOpen = dialogOpen;
      reportNavHeight();
    }
    scheduleScan(800);
  });
  observer.observe(document.documentElement, { childList: true, subtree: true });

  // Duplo toque no Reel = curtir (o site mobile não faz isso sozinho).
  // Acha o botão "Curtir" do Reel que está no meio da tela e clica nele.
  // Se o Reel já estiver curtido ("Descurtir"), não faz nada.
  var LIKE_LABELS = ['Curtir', 'Like'];
  var UNLIKE_LABELS = ['Descurtir', 'Unlike'];
  var lastTap = { t: 0, x: 0, y: 0 };
  var touchStart = { t: 0, x: 0, y: 0 };
  document.addEventListener('touchstart', function (e) {
    var t = e.touches && e.touches[0];
    if (t) touchStart = { t: Date.now(), x: t.clientX, y: t.clientY };
  }, { capture: true, passive: true });

  function likeButtonNear(y) {
    var best = null;
    var bestDist = Infinity;
    document.querySelectorAll('svg[aria-label]').forEach(function (svg) {
      var label = svg.getAttribute('aria-label');
      if (LIKE_LABELS.indexOf(label) < 0 && UNLIKE_LABELS.indexOf(label) < 0) return;
      var r = svg.getBoundingClientRect();
      if (r.width === 0 || r.bottom < 0 || r.top > window.innerHeight) return;
      if (r.left < window.innerWidth * 0.7) return; // curtir de comentário fica mais à esquerda
      var d = Math.abs(r.top - y);
      if (d < bestDist) {
        bestDist = d;
        best = svg;
      }
    });
    return best;
  }

  function showHeart(x, y) {
    var h = document.createElement('div');
    h.textContent = '❤';
    h.style.cssText = 'position:fixed;left:' + (x - 40) + 'px;top:' + (y - 40) +
      'px;font-size:80px;color:#ff3040;pointer-events:none;z-index:99999;' +
      'transition:transform .4s,opacity .4s;transform:scale(.6);opacity:1';
    document.body.appendChild(h);
    requestAnimationFrame(function () { h.style.transform = 'scale(1.2)'; });
    setTimeout(function () { h.style.opacity = '0'; }, 400);
    setTimeout(function () { h.remove(); }, 900);
  }

  document.addEventListener('touchend', function (e) {
    if (location.pathname.indexOf('/reels') !== 0 && location.pathname.indexOf('/reel/') !== 0) return;
    var touch = e.changedTouches && e.changedTouches[0];
    if (!touch) return;
    // Ignora toques em links/botões reais e nos ícones (curtir, comentar...), mas não no vídeo,
    // que no site do Instagram também é marcado como "botão" (tocar = pausar).
    if (e.target.closest && e.target.closest('a, button, input, textarea, svg[aria-label]')) return;
    var now = Date.now();
    // Arrasto (passar de Reel) ou toque longo não contam como toque.
    if (Math.abs(touch.clientX - touchStart.x) > 12 || Math.abs(touch.clientY - touchStart.y) > 12 ||
        now - touchStart.t > 300) {
      lastTap.t = 0;
      return;
    }
    var isDouble = now - lastTap.t < 350 &&
      Math.abs(touch.clientX - lastTap.x) < 40 && Math.abs(touch.clientY - lastTap.y) < 40;
    lastTap = { t: isDouble ? 0 : now, x: touch.clientX, y: touch.clientY };
    if (!isDouble) return;

    showHeart(touch.clientX, touch.clientY);
    var svg = likeButtonNear(touch.clientY);
    if (!svg) { log('curtir: botão não encontrado'); return; }
    if (UNLIKE_LABELS.indexOf(svg.getAttribute('aria-label')) >= 0) return;
    var btn = svg.closest('[role="button"], button') || svg.parentElement;
    btn.click();
    log('curtido por duplo toque');
  }, { capture: true, passive: true });

  // No Reels, um toque no vídeo liga/desliga o som (o Instagram faz isso no "click").
  // Num duplo toque isso vira "muta e desmuta". Então seguramos o click do 1º toque por
  // um instante, como o app do Instagram faz: se vier o 2º toque, os dois clicks são
  // engolidos (o duplo toque vira só curtida); se não vier, devolvemos o click ao Instagram.
  var DOUBLE_TAP_MS = 300;
  var heldClick = null;
  var replayingClick = false;

  function isReelsPage() {
    var p = location.pathname;
    return p.indexOf('/reels') === 0 || p.indexOf('/reel/') === 0;
  }

  function replayClick(h) {
    if (!h || !h.target.isConnected) return;
    replayingClick = true;
    try {
      h.target.dispatchEvent(new MouseEvent('click', {
        bubbles: true, cancelable: true, view: window, clientX: h.x, clientY: h.y
      }));
    } finally {
      replayingClick = false;
    }
  }

  // Na janela (window), em captura: roda antes de qualquer ouvinte do Instagram.
  window.addEventListener('click', function (e) {
    if (replayingClick || !isReelsPage()) return;
    // Links, botões e ícones (curtir, comentar...) seguem normais, sem atraso.
    if (e.target.closest && e.target.closest('a, button, input, textarea, svg[aria-label], [role="link"]')) return;
    e.stopImmediatePropagation();
    e.preventDefault();

    var now = Date.now();
    if (heldClick && now - heldClick.t < DOUBLE_TAP_MS &&
        Math.abs(e.clientX - heldClick.x) < 40 && Math.abs(e.clientY - heldClick.y) < 40) {
      clearTimeout(heldClick.timer); // 2º toque: é curtida, o som não muda
      heldClick = null;
      return;
    }
    if (heldClick) { // um click anterior em outro lugar: entrega já
      clearTimeout(heldClick.timer);
      replayClick(heldClick);
    }
    var held = { t: now, x: e.clientX, y: e.clientY, target: e.target };
    held.timer = setTimeout(function () {
      if (heldClick === held) heldClick = null;
      replayClick(held);
    }, DOUBLE_TAP_MS);
    heldClick = held;
  }, true);

  // Reencaixe do Reel. Quando o WebView muda de altura (o app estica para esconder a
  // barra, o teclado abre...), o Instagram não reajusta a posição: cada Reel fica um pouco
  // mais alto e a tela acaba parando no meio de dois vídeos. Aqui guardamos qual elemento
  // rola o Reels e, depois de mudar de tamanho ou de uma rolagem que parou torta,
  // alinhamos o Reel que está no meio da tela.
  var reelScroller = null;

  document.addEventListener('scroll', function (e) {
    if (!isReelsPage()) return;
    var t = e.target === document ? document.scrollingElement : e.target;
    if (t && t.clientHeight > window.innerHeight * 0.5) reelScroller = t;
  }, { capture: true, passive: true });

  function resnapReel(smooth) {
    if (!isReelsPage() || touching || !reelScroller || !reelScroller.isConnected) return;
    var sr = reelScroller.getBoundingClientRect();
    var el = document.elementFromPoint(sr.left + sr.width / 2, sr.top + sr.height / 2);
    var item = null;
    // O Reel é o maior bloco com a mesma altura da área que rola.
    while (el && el !== reelScroller) {
      if (Math.abs(el.getBoundingClientRect().height - sr.height) <= 3) item = el;
      el = el.parentElement;
    }
    if (!item) return;
    var delta = Math.round(item.getBoundingClientRect().top - sr.top);
    if (Math.abs(delta) > 2 && Math.abs(delta) < sr.height) {
      reelScroller.scrollBy({ top: delta, behavior: smooth ? 'smooth' : 'auto' });
      log('reel reencaixado (' + delta + 'px)');
    }
  }

  window.addEventListener('resize', function () {
    requestAnimationFrame(function () { resnapReel(false); });
    setTimeout(function () { resnapReel(false); }, 300);
  });


  window.__instatube = {
    scan: scan,
    report: report,
    setHide: function (hide) {
      state.hide = !!hide;
      ensureStyle();
      log('esconder interface do Instagram: ' + state.hide);
    },
  };

  scan();
  log('script instalado em ' + location.pathname);
})();
