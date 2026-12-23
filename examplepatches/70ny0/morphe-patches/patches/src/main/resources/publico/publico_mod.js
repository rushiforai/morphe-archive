(function () {
    var HOME = 'https://www.publico.pt/';
    var CSS = "html #banner-and-header > .pubHorz,html #banner-and-header > ad-placement{display:none!important;height:0!important;min-height:0!important;overflow:hidden!important;}" +
        "ad-placement,[class^='pub'],[class*=' pub'],.ad-slot,.ad-slot__wrapper,.pub-ad-layout,.billboard,.mrec,.ad-container,.ad-wrapper,.ad-banner," +
        "[class*='publicidade'],[class*='advert'],[class*='ad-slot'],[id*='google_ads'],[class*='google_ads']," +
        "ins.adsbygoogle,.adsbygoogle,.comunique,.ads,.ad," +
        "iframe[src*='doubleclick'],iframe[src*='googlesyndication'],iframe[src*='comunique'],iframe[src*='creativecdn']," +
        ".side-panel__menu--social,.social-tools,.social-share,.share-buttons,.share-tools,.article__share,.story__share," +
        ".footer-social,.social-links,.social-media," +
        ".newsletter-promo,.newsletter-box,.article__newsletter,.newsletter-signup," +
        ".paywall-block,.paywall-block__content,.datawall,.premium-blocker,.subscriber-only,#paywall-disclaimer,.pw-container,.pw-wrapper,.pw-section-pw-container,#piano--content-gate,#piano--content-gate-2,.cta-final-article-container," +
        ".cookie-banner,#cookie-banner,.cookie-wall,.cookie-consent,.qc-cmp2-container,#didomi-host,[class*='cookie-consent'],[class*='consent-banner']," +
        ".btn--subscribe--header,.btn--offer--header,.button--subscriptions,.aside--cta__button,.aside__btn," +
        ".login-form,.masthead__login,.masthead__user,.user-menu,.btn--login,.btn--login--header,.btn--offer,.aside--login,.advertisement,.ad-label,.ads-label,a[href*='/assinaturas'],a[href*='/login'],a[href*='/publicidade'],a[href*='comunique.publico.pt/publicidade'],[class*='advertising'],[id*='advert'],[class*='sponsored']" +
        "{display:none!important}";

    var cssEl = document.getElementById('pub-mod-css');
    if (!cssEl) {
        cssEl = document.createElement('style');
        cssEl.id = 'pub-mod-css';
        cssEl.textContent = CSS;
        (document.head || document.documentElement).appendChild(cssEl);
    }

    document.documentElement.classList.remove('user--anonymous');
    document.documentElement.classList.add('user--subscriber');
    try { if (document.body) document.body.classList.remove('is-paywalled', 'is-paywalled--single', 'is-truncated'); } catch (err) {}

    function hideBlocking() {
        try {
            var nodes = document.querySelectorAll('div,section,aside,p,span');
            for (var i = 0; i < nodes.length; i++) {
                var e = nodes[i];
                var t = e.textContent || '';
                if (t.indexOf('ad or script blocking software') < 0 && t.indexOf('Disable any ad or script blocking') < 0) continue;
                var child = false;
                for (var c = 0; c < e.children.length; c++) {
                    var ct = e.children[c].textContent || '';
                    if (ct.indexOf('ad or script blocking software') >= 0 || ct.indexOf('Disable any ad or script blocking') >= 0) {
                        child = true;
                        break;
                    }
                }
                if (child) continue;
                var n = e;
                for (var k = 0; k < 8 && n && n !== document.body && n !== document.documentElement; k++) {
                    var cs = getComputedStyle(n);
                    if (cs.position === 'fixed' || parseInt(cs.zIndex || '0', 10) > 1000) {
                        n.style.setProperty('display', 'none', 'important');
                        n.style.setProperty('visibility', 'hidden', 'important');
                        n.style.setProperty('pointer-events', 'none', 'important');
                        break;
                    }
                    n.style.setProperty('display', 'none', 'important');
                    n = n.parentElement;
                }
            }
            var ads = document.querySelectorAll('ad-placement,[class^="pub"],[class*=" pub"]');
            for (var j = 0; j < ads.length; j++) {
                ads[j].style.setProperty('display', 'none', 'important');
                ads[j].style.setProperty('height', '0', 'important');
            }
        } catch (err) {}
    }

    window.__pubmodFull = true;
    try { window.__pubmodFullAt = performance.now(); } catch (err) {}
    window.__pubmodHide = hideBlocking;
    hideBlocking();
    try {
        new MutationObserver(function () { setTimeout(hideBlocking, 50); }).observe(document.documentElement, { childList: true, subtree: true });
    } catch (err) {}
    setInterval(hideBlocking, 800);

    function post(key, value, extra) {
        try {
            if (!window.ReactNativeWebView || typeof window.ReactNativeWebView.postMessage !== 'function') return;
            var msg = { key: key, value: value };
            if (extra) {
                for (var k in extra) msg[k] = extra[k];
            }
            window.ReactNativeWebView.postMessage(JSON.stringify(msg));
        } catch (err) {}
    }

    function normPath(u) {
        try {
            var url = new URL(u, location.origin);
            var p = url.pathname.replace(/\/+/g, '/');
            if (p.length > 1) p = p.replace(/\/$/, '');
            return p || '/';
        } catch (err) {
            return '/';
        }
    }

    function keyFor(u) {
        try {
            var url = new URL(u, location.href);
            var p = url.pathname.replace(/\/+/g, '/');
            if (p.length > 1) p = p.replace(/\/$/, '');
            var params = new URLSearchParams(url.search);
            ['access_token', 'rnd', 'rnd1', 'cx', 'ref'].forEach(function (k) { params.delete(k); });
            var q = params.toString();
            return (p || '/') + (q ? '?' + q : '');
        } catch (err) {
            return normPath(location.href);
        }
    }

    function isHomePath(p) {
        p = normPath(p || location.pathname);
        return p === '/' || p === '/home';
    }

    var GAME_PATHS = ['/jogos', '/sudoku', '/palavras-cruzadas', '/mini-palavras-cruzadas', '/xadrez', '/bridge', '/antes-depois', '/letra-a-mais', '/bee'];
    function isGamesPath(p) {
        p = normPath(p || location.pathname);
        for (var i = 0; i < GAME_PATHS.length; i++) {
            if (p === GAME_PATHS[i] || p.indexOf(GAME_PATHS[i] + '/') === 0) return true;
        }
        return false;
    }

    function homeUrl() {
        var token = null;
        try { token = new URL(location.href).searchParams.get('access_token'); } catch (err) {}
        return HOME + (token ? '?access_token=' + encodeURIComponent(token) : '');
    }

    var HIST_KEY = '__pubmod_hist_v1';
    var FLAG_HOME = '__pubmod_home_nav';

    function readStack() {
        try {
            var v = JSON.parse(sessionStorage.getItem(HIST_KEY) || '[]');
            return Array.isArray(v) ? v : [];
        } catch (err) {
            return [];
        }
    }

    function writeStack(s) {
        try { sessionStorage.setItem(HIST_KEY, JSON.stringify(s)); } catch (err) {}
    }

    var stack = readStack();
    var cur = keyFor(location.href);
    var navType = 'navigate';
    try {
        var nav = performance.getEntriesByType && performance.getEntriesByType('navigation')[0];
        if (nav && nav.type) navType = nav.type;
    } catch (err) {}

    var resetHome = false;
    try {
        resetHome = sessionStorage.getItem(FLAG_HOME) === '1';
        sessionStorage.removeItem(FLAG_HOME);
    } catch (err) {}

    if (resetHome) {
        stack = [cur];
    } else if (navType === 'back_forward') {
        if (stack.length >= 2 && stack[stack.length - 2] === cur) {
            stack.pop();
        } else if (stack.length && stack[stack.length - 1] === cur) {
            // forward navigation, keep stack
        } else {
            var idx = stack.lastIndexOf(cur);
            if (idx >= 0) stack = stack.slice(0, idx + 1);
            else stack.push(cur);
        }
    } else if (navType !== 'reload') {
        if (!stack.length || stack[stack.length - 1] !== cur) stack.push(cur);
        if (stack.length > 60) stack = stack.slice(-60);
    }
    writeStack(stack);

    function sendFocus() {
        var games = isGamesPath(location.pathname);
        post('BOTTOM_BAR_FOCUS', games ? 'Jogos' : 'HomeTab', { isNative: !games });
    }

    function sendHistory() {
        post('HISTORY', { type: 'EXISTS', value: stack.length > 1 });
    }

    function updateNavUi() {
        sendFocus();
        sendHistory();
    }

    function goHome() {
        try { sessionStorage.setItem(FLAG_HOME, '1'); } catch (err) {}
        if (isHomePath(location.pathname)) {
            stack = [keyFor(location.href)];
            writeStack(stack);
            if (window.pageYOffset > 20) {
                window.scrollTo(0, 0);
                updateNavUi();
            } else {
                location.href = homeUrl();
            }
            return;
        }
        location.href = homeUrl();
    }

    function handleNative(message) {
        if (!message) return;
        if (message.__pubmodHandled) return;
        try { message.__pubmodHandled = true; } catch (err) {}
        var raw = message && message.data;
        if (typeof raw !== 'string') {
            try { raw = JSON.stringify(raw); } catch (err) { return; }
        }
        var data;
        try { data = JSON.parse(raw); } catch (err) { return; }
        if (!data || typeof data !== 'object') return;
        if (data.type === 'NAVIGATE_HOME') {
            goHome();
            return;
        }
        if (data.type === 'CHECK_WEBVIEW_URL') {
            if (!isHomePath(location.pathname)) {
                goHome();
            } else {
                updateNavUi();
            }
            return;
        }
        if (data.type === 'GO_BACK') {
            if (stack.length > 1 || window.history.length > 1) {
                try { window.history.back(); } catch (err) {}
            }
            return;
        }
        if (data.type === 'OVERLAY_CLOSE') {
            if (isGamesPath(location.pathname)) goHome();
            else window.scrollTo(0, 0);
            return;
        }
        if (data.key === 'RELOAD') {
            location.reload();
            return;
        }
    }

    window.addEventListener('message', handleNative, false);
    document.addEventListener('message', handleNative, false);

    var origPush = history.pushState;
    var origReplace = history.replaceState;
    try {
        history.pushState = function (state, title, url) {
            var r = origPush.apply(this, arguments);
            try {
                stack.push(keyFor(url ? new URL(url, location.href).href : location.href));
                if (stack.length > 60) stack = stack.slice(-60);
                writeStack(stack);
                updateNavUi();
            } catch (err) {}
            return r;
        };
        history.replaceState = function (state, title, url) {
            var r = origReplace.apply(this, arguments);
            try {
                if (stack.length) stack[stack.length - 1] = keyFor(url ? new URL(url, location.href).href : location.href);
                else stack = [keyFor(location.href)];
                writeStack(stack);
                updateNavUi();
            } catch (err) {}
            return r;
        };
    } catch (err) {}

    function syncStack() {
        try {
            var k = keyFor(location.href);
            var i = stack.lastIndexOf(k);
            if (i >= 0) stack = stack.slice(0, i + 1);
            else if (!stack.length || stack[stack.length - 1] !== k) stack.push(k);
            writeStack(stack);
        } catch (err) {}
    }

    window.addEventListener('popstate', function () { syncStack(); updateNavUi(); }, false);
    window.addEventListener('hashchange', function () { syncStack(); updateNavUi(); }, false);
    window.addEventListener('pageshow', function (ev) {
        if (ev && ev.persisted) {
            stack = readStack();
            syncStack();
            updateNavUi();
        }
    }, false);

    setTimeout(updateNavUi, 100);
})();
