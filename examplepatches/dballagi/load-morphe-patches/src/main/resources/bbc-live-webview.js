if (location.protocol !== "https:" ||
    !/^(www\.)?bbc\.(com|co\.uk)$/.test(location.hostname) ||
    !location.pathname.startsWith("/news/live/")) {
    return "bbc-patches:skip";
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
