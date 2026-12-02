function isLivePage() {
    return location.protocol === "https:" &&
        /^(www\.)?bbc\.(com|co\.uk)$/.test(location.hostname) &&
        (location.pathname.startsWith("/news/live/") ||
         /^\/sport\/(?:[a-z0-9-]+\/)*live\/.+/.test(location.pathname));
}
if (!isLivePage()) return "bbc-patches:skip";
if (!document.documentElement || !document.head) return "bbc-patches:pending";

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

if (document.bbcPatchesPromptObserver) {
    document.bbcPatchesPromptObserver.disconnect();
    delete document.bbcPatchesPromptObserver;
}
if (prompts) {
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
    .dotcom-ad, .dotcom-ad-inner, .dotcom-slot,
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
    [class*="-SecondaryNavBarContainer"],
    [class*="-PrimaryNavBarContainer"],
    [class*="-MoreMenuWrapper"],
    [class*="-TabListContainer"],
    [class*="-EditorialTextWrapper"],
    [class*="-UploaderWrapper"],
    [class*="-MediaContainer"],
    [class*="-ContentPost"],
    [class*="-PostActions"],
    [class*="-ImageWrapper"],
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
    ${location.pathname.startsWith("/sport/") ? `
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
    [class*="-PostActions"] svg path {
        fill: currentColor !important;
    }
    [aria-current="page"] {
        outline: 1px solid #8ab4f8 !important;
    }
` : null);

return "bbc-patches:ok";
