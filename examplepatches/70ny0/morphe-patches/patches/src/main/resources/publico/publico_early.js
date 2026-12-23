(function () {
    if (window.__pubmodEarly) return;
    window.__pubmodEarly = true;
    try { window.__pubmodEarlyAt = performance.now(); window.__pubmodEarlyReady = document.readyState; } catch (err) {}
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

    function injectCss() {
        try {
            if (document.getElementById('pub-mod-css')) return true;
            var host = document.head || document.documentElement;
            if (!host) return false;
            var cssEl = document.createElement('style');
            cssEl.id = 'pub-mod-css';
            cssEl.textContent = CSS;
            host.appendChild(cssEl);
            try {
                document.documentElement.classList.remove('user--anonymous');
                document.documentElement.classList.add('user--subscriber');
            } catch (err) {}
            try {
                if (document.body) document.body.classList.remove('is-paywalled', 'is-paywalled--single', 'is-truncated');
            } catch (err) {}
            return true;
        } catch (err) {
            return false;
        }
    }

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
        } catch (err) {}
    }

    function hideAds() {
        try {
            var ads = document.querySelectorAll('ad-placement,[class^="pub"],[class*=" pub"],#banner-and-header > .pubHorz');
            for (var i = 0; i < ads.length; i++) {
                ads[i].style.setProperty('display', 'none', 'important');
                ads[i].style.setProperty('height', '0', 'important');
                ads[i].style.setProperty('min-height', '0', 'important');
                if (!window.__pubmodAdAt) {
                    try { window.__pubmodAdAt = performance.now(); } catch (err) {}
                }
            }
            var header = document.getElementById('banner-and-header');
            if (header) {
                var first = header.firstElementChild;
                if (first && (first.tagName === 'AD-PLACEMENT' || String(first.className).indexOf('pub') === 0)) {
                    first.style.setProperty('display', 'none', 'important');
                }
            }
        } catch (err) {}
    }

    function hideBlockingFast() {
        try {
            var fixed = document.querySelectorAll('div[style*="fixed"]');
            for (var i = 0; i < fixed.length; i++) {
                var f = fixed[i];
                var t = f.textContent || '';
                if (t.indexOf('ad or script blocking software') >= 0 || t.indexOf('Disable any ad or script blocking') >= 0) {
                    f.style.setProperty('display', 'none', 'important');
                    f.style.setProperty('visibility', 'hidden', 'important');
                    f.style.setProperty('pointer-events', 'none', 'important');
                }
            }
        } catch (err) {}
    }

    injectCss();
    hideAds();
    hideBlockingFast();
    hideBlocking();

    var scheduled = false;
    function schedule() {
        if (scheduled) return;
        scheduled = true;
        setTimeout(function () {
            scheduled = false;
            injectCss();
            hideAds();
            hideBlockingFast();
            hideBlocking();
        }, 20);
    }

    try {
        var mo = new MutationObserver(function () {
            injectCss();
            hideAds();
            hideBlockingFast();
            schedule();
        });
        mo.observe(document, { childList: true, subtree: true });
    } catch (err) {}

    var tries = 0;
    var iv = setInterval(function () {
        injectCss();
        hideAds();
        hideBlockingFast();
        hideBlocking();
        if (window.__pubmodFull || ++tries > 80) clearInterval(iv);
    }, 30);

    document.addEventListener('DOMContentLoaded', function () {
        injectCss();
        hideAds();
        hideBlocking();
    }, false);
    window.addEventListener('load', function () {
        injectCss();
        hideAds();
        hideBlocking();
    }, false);
})();
