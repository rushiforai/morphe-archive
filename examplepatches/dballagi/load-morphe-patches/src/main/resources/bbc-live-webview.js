function isBbcPage() {
    return location.protocol === "https:" &&
        /^(www\.)?bbc\.(com|co\.uk)\.?$/.test(location.hostname) &&
        (!location.port || location.port === "443");
}
function isContentPage() {
    return isBbcPage() && /^\/(news|sport)(\/|$)/.test(location.pathname);
}
function isPrivacyPolicyPage() {
    return isBbcPage() && /^\/pages\/privacy-policy\/?$/.test(location.pathname);
}
function isLivePage() {
    return isContentPage() &&
        (location.pathname.startsWith("/news/live/") ||
         /^\/sport\/(?:[a-z0-9-]+\/)*live\/.+/.test(location.pathname));
}
function stylesheet(id, css) {
    let style = document.getElementById(id);
    if (css === null) {
        if (style) style.remove();
        return;
    }
    if (!style) {
        style = document.createElement("style");
        style.id = id;
        document.head.appendChild(style);
    }
    style.textContent = css;
}

function isInteractivePage(url) {
    return url.protocol === "https:" && url.hostname === "flo.uri.sh" &&
        (!url.port || url.port === "443") &&
        /^\/visualisation\/\d+\/embed\/?$/.test(url.pathname);
}
function isInteractiveParent(origin) {
    return /^https:\/\/(?:%2a|\*)\/?$/i.test(origin) ||
        /^https:\/\/(?:www\.)?bbc\.(?:com|co\.uk)\/?$/.test(origin);
}
if (isPrivacyPolicyPage()) {
    if (!document.documentElement || !document.head) return "bbc-patches:pending";
    stylesheet("bbc-patches-policy-theme", dark === true ? `
        :root { color-scheme: dark !important; }
        html, body {
            background-color: #121212 !important;
            color: #e6e6e6 !important;
        }
        h1, h2, h3, h4, h5, h6, p, li, dt, dd, blockquote, td, th,
        [class*="TextFragment-styles__"] {
            color: #e6e6e6 !important;
        }
        a, a * { color: #8ab4f8 !important; }
    ` : null);
    return "bbc-patches:ok";
}
if (isInteractivePage(location)) {
    if (window.parent === window || !isInteractiveParent(document.referrer)) {
        return "bbc-patches:skip";
    }
    const reportInteractiveSize = () => {
        const layout = document.getElementById("fl-layout-wrapper-outer");
        if (!layout || !document.querySelector(".card-wrapper") ||
            !document.querySelector(".navigation-button")) return;
        const height = Math.ceil(layout.getBoundingClientRect().height);
        if (height > 0) {
            window.parent.postMessage({ type: "bbc-patches:interactive-size", height },
                new URL(document.referrer).origin);
        }
    };
    if (document.bbcPatchesInteractiveResize) {
        document.bbcPatchesInteractiveResize.disconnect();
        delete document.bbcPatchesInteractiveResize;
    }
    const updateInteractiveTheme = () => {
        if (!document.documentElement || !document.head) return;
        stylesheet("bbc-patches-interactive-layout", `
            html:has(.card-wrapper):has(.navigation-button),
            body:has(.card-wrapper):has(.navigation-button) {
                height: auto !important;
                min-height: 0 !important;
            }
            #fl-layout-wrapper:has(.card-wrapper):has(.navigation-button) {
                height: auto !important;
            }
            #fl-layout-primary-container:has(.card-wrapper):has(.navigation-button) {
                flex: 0 0 auto !important;
            }
        `);
        stylesheet("bbc-patches-interactive-theme", dark === true ? `
            html, body {
                background-color: #121212 !important;
                color: #e6e6e6 !important;
            }
            .card-wrapper, .card-wrapper .main-content,
            .card-wrapper #top-text-container {
                background-color: #181818 !important;
                color: #e6e6e6 !important;
                border-color: #444 !important;
                box-shadow: none !important;
            }
            .card-wrapper #top-text-container,
            .card-wrapper #top-text-container * {
                color: #e6e6e6 !important;
            }
            .card-wrapper #top-text-container a,
            .card-wrapper #top-text-container a * {
                color: #8ab4f8 !important;
            }
        ` : null);
        if (!document.bbcPatchesInteractiveResize) {
            const observer = new ResizeObserver(reportInteractiveSize);
            observer.observe(document.documentElement);
            document.bbcPatchesInteractiveResize = observer;
        }
        reportInteractiveSize();
    };
    if (document.bbcPatchesInteractiveTheme) {
        window.removeEventListener("message", document.bbcPatchesInteractiveTheme);
    }
    const onThemeMessage = (event) => {
        if (event.source !== window.parent || !isInteractiveParent(event.origin) ||
            !event.data || event.data.type !== "bbc-patches:theme" ||
            typeof event.data.dark !== "boolean") return;
        dark = event.data.dark;
        updateInteractiveTheme();
    };
    window.addEventListener("message", onThemeMessage);
    document.bbcPatchesInteractiveTheme = onThemeMessage;
    document.addEventListener("DOMContentLoaded", updateInteractiveTheme, { once: true });
    updateInteractiveTheme();
    return "bbc-patches:ok";
}
if (!isContentPage()) {
    if (!/^(?:about:blank|https:\/\/(?:%2a|\*)\/?)$/i.test(location.href) ||
        !document.getElementById("rnahw-wrapper")) return "bbc-patches:skip";
    if (document.bbcPatchesInteractiveSize) {
        window.removeEventListener("message", document.bbcPatchesInteractiveSize);
    }
    const onSizeMessage = (event) => {
        if (event.origin !== "https://flo.uri.sh" || !event.data ||
            event.data.type !== "bbc-patches:interactive-size" ||
            typeof event.data.height !== "number" || !Number.isFinite(event.data.height) ||
            event.data.height <= 0) return;
        for (const frame of document.querySelectorAll("#rnahw-wrapper iframe[src]")) {
            if (event.source !== frame.contentWindow || !isInteractivePage(new URL(frame.src))) continue;
            const height = `${Math.ceil(event.data.height)}px`;
            if (frame.style.height !== height) frame.style.height = height;
        }
    };
    window.addEventListener("message", onSizeMessage);
    document.bbcPatchesInteractiveSize = onSizeMessage;
    for (const frame of document.querySelectorAll("#rnahw-wrapper iframe[src]")) {
        if (isInteractivePage(new URL(frame.src))) {
            frame.contentWindow.postMessage({ type: "bbc-patches:theme", dark }, "https://flo.uri.sh");
        }
    }
    return "bbc-patches:ok";
}
if (!document.documentElement || !document.head) return "bbc-patches:pending";

if (document.bbcPatchesPromptObserver) {
    document.bbcPatchesPromptObserver.disconnect();
    delete document.bbcPatchesPromptObserver;
}
if (prompts && isLivePage()) {
    const dismissPurchaseOverlay = () => {
        if (!isLivePage()) return;
        for (const frame of document.querySelectorAll(".tp-modal iframe[src]")) {
            const url = new URL(frame.src, location.href);
            if (url.protocol !== "https:" ||
                !/^(buy|buy-eu)\.piano\.io$/.test(url.hostname) ||
                url.pathname !== "/checkout/offer/show" ||
                url.searchParams.get("offerType") !== "purchase") continue;
            const modal = frame.closest(".tp-modal");
            const parent = modal.parentElement;
            modal.remove();
            for (const sibling of [...parent.children]) {
                if (sibling.classList.contains("tp-backdrop")) sibling.remove();
            }
            document.body.classList.remove("tp-modal-open", "tp-body-scroll-prevented");
            document.documentElement.classList.remove("tp-scroll-prevented");
        }
    };
    dismissPurchaseOverlay();
    const observer = new MutationObserver(dismissPurchaseOverlay);
    observer.observe(document.documentElement, {
        childList: true, subtree: true, attributes: true, attributeFilter: ["src", "class"],
    });
    document.bbcPatchesPromptObserver = observer;
}

stylesheet("bbc-patches-live-ads", ads ? `
    #advertisement-aside-content,
    #sticky-leaderboard, #sticky-mpu,
    [class*="-ExtraContentWrapper"]:has(> .dotcom-ad),
    [class*="-ExtraContentWrapper"]:has(> #sticky-mpu),
    [class*="-ListItem"]:has(> [class*="-ExtraContentWrapper"] > .dotcom-ad),
    [class*="-ListItem"]:has(> [class*="-ExtraContentWrapper"] > #sticky-mpu),
    .dotcom-ad, .dotcom-ad-inner, .dotcom-slot,
    .ut_container, .sprkflw_main,
    [id^="google_ads_iframe_"] {
        display: none !important;
    }
` : null);

stylesheet("bbc-patches-live-theme", dark === true ? `
    :root { color-scheme: dark !important; }
    html, body {
        background-color: #121212 !important;
        color: #e6e6e6 !important;
    }
    [class*="-GlobalNavigation"],
    main,
    [class*="-StandardZone"],
    main [class*="-Container "]:has(> [class*="-Wrap "]),
    main [class*="-ColouredContainer "]:has(> [class*="-Wrap "]),
    main [class*="-StaticLinks"],
    [class*="-ExtraContentWrapper"],
    [class*="-PageTypeIndicator"],
    [class*="-SecondaryNavBarContainer"],
    [class*="-PrimaryNavBarContainer"],
    [class*="-MoreMenuWrapper"],
    [class*="-TabListContainer"],
    [class*="-TabListItem"],
    [class*="-IndividualButtonWrapper"],
    [class*="-EditorialTextWrapper"],
    [class*="-UploaderWrapper"],
    [class*="-MediaContainer"],
    [class*="-ContentPost"],
    [class*="-PostActions"],
    [class*="-ImageWrapper"],
    [class*="-PromoCarouselContainer"],
    [class*="-Placeholder"],
    [class*="-PageButtonContainer"],
    [class*="-PageButtonContainer"] a,
    [class*="-EllipsisContainer"] {
        background-color: #181818 !important;
        color: #e6e6e6 !important;
        border-color: #444 !important;
    }
    p, h1, h2, h3, h4, h5, h6, li, dt, dd, blockquote, figcaption, time,
    [role="tab"], [class*="-Text"], [class*="-Heading"],
    [class*="-Title"], [class*="-Timestamp"], [class*="-Metadata"] {
        color: #e6e6e6 !important;
    }
    a, a * { color: #8ab4f8 !important; }
    [class*="-IndividualButtonWrapper"] button {
        color: #e6e6e6 !important;
    }
    [class*="-GlobalNavigation"] a,
    [class*="-GlobalNavigation"] a *,
    [class*="-GlobalNavigation"] button,
    [class*="-GlobalNavigation"] button * {
        color: #e6e6e6 !important;
    }
    [class*="-GlobalNavigation"] svg,
    [class*="-GlobalNavigation"] svg path {
        fill: currentColor !important;
    }
    ${/^\/sport(\/|$)/.test(location.pathname) ? `
        [class*="-Masthead"] a, [class*="-Masthead"] a *,
        [class*="-Masthead"] button, [class*="-Masthead"] button *,
        [class*="-ProductNavigationContainer"] [class*="-ToggleContainer"],
        [class*="-ProductNavigationContainer"] [class*="-ToggleContainer"] * {
            color: #181818 !important;
        }
    ` : ""}
    [class*="-PostActions"] button,
    [class*="-PostActions"] button span,
    [class*="-PostActions"] svg,
    [class*="-PageButtonContainer"] button,
    [class*="-PageButtonContainer"] span {
        color: #fff !important;
    }
    [class*="-PostActions"] svg,
    [class*="-PostActions"] svg path,
    [class*="-PageTypeIndicator"] svg,
    [class*="-PageTypeIndicator"] svg path {
        fill: currentColor !important;
    }
    [aria-current="page"] {
        outline: 1px solid #8ab4f8 !important;
    }
` : null);

return "bbc-patches:ok";
