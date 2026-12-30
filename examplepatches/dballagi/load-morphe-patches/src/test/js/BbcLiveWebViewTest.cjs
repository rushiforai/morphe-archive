const assert = require("node:assert/strict");
const { readFileSync } = require("node:fs");
const path = require("node:path");
const { test } = require("node:test");

const source = readFileSync(
    path.join(__dirname, "..", "..", "main", "resources", "bbc-live-webview.js"),
    "utf8",
);
const apply = new Function("location", "document", "ads", "dark", "prompts", "MutationObserver",
    "window", "ResizeObserver", source);

test("content styling never touches other origins, BBC accounts, or unrelated sections", () => {
    const untouched = new Proxy({}, {
        get() {
            throw new Error("Unrelated page DOM was accessed");
        },
    });
    for (const url of [
        "http://www.bbc.com/news/live/example",
        "https://bbc.com.example.org/news/live/example",
        "https://example.org/news/live/example",
        "https://account.bbc.com/news/live/example",
        "https://www.bbc.com/signin",
        "https://www.bbc.com/account",
        "https://www.bbc.com/newsletter",
        "https://www.bbc.com/sporting",
        "https://www.bbc.com:8443/sport",
        "https://www.bbc.com/culture",
        "https://www.bbc.com/pages/privacy-policy-extra",
        "https://www.bbc.com/pages/privacy-policy/account",
        "https://account.bbc.com/pages/privacy-policy",
        "https://www.bbc.com:8443/pages/privacy-policy",
        "http://www.bbc.com/pages/privacy-policy",
        "https://bbc.com.example.org/pages/privacy-policy",
        "https://example.org/sport/snooker/live/example",
    ]) {
        assert.equal(apply(new URL(url), untouched, true, true, true), "bbc-patches:skip", url);
    }
});

function fixture() {
    const observers = [];
    const frames = [];
    const styles = new Map();
    const classes = (...initial) => {
        const values = new Set(initial);
        return {
            contains: (name) => values.has(name),
            remove: (...names) => names.forEach((name) => values.delete(name)),
        };
    };
    const document = {
        head: { appendChild(style) { styles.set(style.id, style); } },
        getElementById(id) { return styles.get(id) || null; },
        createElement(tag) {
            assert.equal(tag, "style");
            return { remove() { styles.delete(this.id); } };
        },
        body: { classList: classes("tp-modal-open", "tp-body-scroll-prevented", "unrelated") },
        documentElement: { classList: classes("tp-scroll-prevented", "unrelated") },
        querySelectorAll(selector) {
            assert.equal(selector, ".tp-modal iframe[src]");
            return frames.filter((frame) => !frame.modal.removed);
        },
    };
    function overlay(src) {
        const backdrop = { classList: classes("tp-backdrop"), remove() { this.removed = true; } };
        const other = { classList: classes("unrelated-dialog"), remove() { this.removed = true; } };
        const modal = {
            removed: false,
            parentElement: { children: [backdrop, other] },
            remove() { this.removed = true; },
        };
        frames.push({ src, modal, closest: () => modal });
        return { modal, backdrop, other };
    }
    class Observer {
        constructor(callback) { this.callback = callback; observers.push(this); }
        observe(target, options) {
            assert.equal(target, document.documentElement);
            assert.equal(options.subtree, true);
            assert.deepEqual(options.attributeFilter, ["src", "class"]);
        }
        disconnect() { this.disconnected = true; }
    }
    const location = new URL("https://www.bbc.com/news/live/example");
    const run = (prompts = true) => apply(location, document, false, null, prompts, Observer);
    return { document, observers, overlay, run, location, styles, Observer };
}

test("news and sport live pages are styled before loading finishes and return to site styles in light mode", () => {
    for (const url of [
        "https://www.bbc.com/news/live/example",
        "https://www.bbc.co.uk/sport/snooker/live/example",
        "https://bbc.com/sport/football/live/example",
        "https://www.bbc.com/sport/live/example",
    ]) {
        const { document, styles } = fixture();
        document.readyState = "loading";
        assert.equal(apply(new URL(url), document, true, true, false), "bbc-patches:ok", url);
        assert.ok(styles.has("bbc-patches-live-theme"), url);
        assert.ok(styles.has("bbc-patches-live-ads"), url);
        assert.equal(apply(new URL(url), document, false, false, false), "bbc-patches:ok", url);
        assert.equal(styles.size, 0, url);
    }
});

test("homepages sections and articles support independent ads and theme without dismissing purchase dialogs", () => {
    for (const url of [
        "https://www.bbc.com/news",
        "https://www.bbc.com/sport",
        "https://www.bbc.co.uk/news/world",
        "https://bbc.com./sport/football",
        "https://www.bbc.com/news/articles/example",
        "https://www.bbc.com/sport/snooker/articles/example",
    ]) {
        const { document, styles, overlay, observers, Observer } = fixture();
        const purchase = overlay("https://buy-eu.piano.io/checkout/offer/show?offerType=purchase");
        const location = new URL(url);
        assert.equal(apply(location, document, true, null, true, Observer), "bbc-patches:ok", url);
        assert.ok(styles.has("bbc-patches-live-ads"), url);
        assert.ok(!styles.has("bbc-patches-live-theme"), url);
        assert.equal(apply(location, document, false, true, true, Observer), "bbc-patches:ok", url);
        assert.ok(!styles.has("bbc-patches-live-ads"), url);
        assert.ok(styles.has("bbc-patches-live-theme"), url);
        assert.equal(purchase.modal.removed, false, url);
        assert.equal(observers.length, 0, url);
        assert.equal(apply(location, document, false, false, true, Observer), "bbc-patches:ok", url);
        assert.equal(styles.size, 0, url);
    }
});

test("early callbacks defer safely until the new document has a root and head", () => {
    const { document, location, styles } = fixture();
    const head = document.head;
    document.head = null;
    assert.equal(apply(location, document, true, true, true), "bbc-patches:pending");
    assert.equal(styles.size, 0);
    document.head = head;
    document.documentElement = null;
    assert.equal(apply(location, document, true, true, true), "bbc-patches:pending");
    assert.equal(styles.size, 0);
});

test("privacy policy follows the app theme without enabling ads or purchase-dialog changes", () => {
    for (const url of [
        "https://www.bbc.com/pages/privacy-policy",
        "https://bbc.com./pages/privacy-policy/#rights",
        "https://www.bbc.co.uk:443/pages/privacy-policy",
    ]) {
        const { document, styles, observers, Observer, overlay } = fixture();
        const purchase = overlay("https://buy-eu.piano.io/checkout/offer/show?offerType=purchase");
        const location = new URL(url);
        const head = document.head;
        document.head = null;
        assert.equal(apply(location, document, true, true, true, Observer), "bbc-patches:pending");
        document.head = head;
        assert.equal(apply(location, document, true, true, true, Observer), "bbc-patches:ok");
        assert.ok(styles.has("bbc-patches-policy-theme"));
        assert.ok(!styles.has("bbc-patches-live-ads"));
        assert.equal(observers.length, 0);
        assert.equal(purchase.modal.removed, false);
        for (const dark of [false, null]) {
            assert.equal(apply(location, document, true, dark, true, Observer), "bbc-patches:ok");
            assert.equal(styles.size, 0);
        }
    }
});

test("interactive cards wait for the document and follow only trusted parent theme messages", () => {
    const { document, styles } = fixture();
    document.referrer = "https://%2A/";
    const listeners = new Map();
    const ready = [];
    document.addEventListener = (event, callback) => {
        assert.equal(event, "DOMContentLoaded");
        ready.push(callback);
    };
    const window = {
        parent: {},
        addEventListener(event, callback) { listeners.set(event, callback); },
        removeEventListener(event, callback) {
            assert.equal(listeners.get(event), callback);
            listeners.delete(event);
        },
    };
    const head = document.head;
    document.head = null;
    class ResizeObserver {
        observe() {}
        disconnect() { this.disconnected = true; }
    }
    const run = () => apply(new URL("https://flo.uri.sh/visualisation/123/embed"),
        document, false, null, false, undefined, window, ResizeObserver);
    assert.equal(run(), "bbc-patches:ok");
    const message = (origin, dark, sender = window.parent) =>
        listeners.get("message")({ source: sender, origin, data: { type: "bbc-patches:theme", dark } });
    message("https://%2A", true);
    assert.equal(styles.size, 0);
    document.head = head;
    ready[0]();
    assert.ok(styles.has("bbc-patches-interactive-theme"));
    message("https://example.org", false);
    message("https://www.bbc.com", false, {});
    message("https://%2A", "false");
    assert.ok(styles.has("bbc-patches-interactive-theme"));
    message("https://%2A", false);
    assert.ok(!styles.has("bbc-patches-interactive-theme"));
    assert.ok(styles.has("bbc-patches-interactive-layout"));
    message("https://www.bbc.com", true);
    assert.ok(styles.has("bbc-patches-interactive-theme"));
    const firstObserver = document.bbcPatchesInteractiveResize;
    run();
    assert.equal(listeners.size, 1);
    assert.ok(!styles.has("bbc-patches-interactive-theme"));
    assert.equal(firstObserver.disconnected, true);
});

test("interactive theming excludes standalone graphics and unrelated publishers or parents", () => {
    const untouched = new Proxy({}, {
        get() { throw new Error("Unrelated interactive DOM was accessed"); },
    });
    for (const url of [
        "https://flo.uri.sh/visualisation/123/embed",
        "https://flo.uri.sh.example.org/visualisation/123/embed",
        "https://flo.uri.sh:8443/visualisation/123/embed",
        "https://flo.uri.sh/visualisation/123/edit",
    ]) {
        const window = {};
        window.parent = window;
        assert.equal(apply(new URL(url), untouched, false, true, false, undefined, window),
            "bbc-patches:skip", url);
    }
    const { document, styles } = fixture();
    for (const referrer of ["https://example.org/", "https://www.bbc.com.example.org/", ""]) {
        document.referrer = referrer;
        assert.equal(apply(new URL("https://flo.uri.sh/visualisation/123/embed"),
            document, false, true, false, undefined, { parent: {} }), "bbc-patches:skip");
        assert.equal(styles.size, 0);
    }
});

test("native inline wrappers forward the app theme only to approved interactive frames", () => {
    const { document, styles } = fixture();
    const sent = [];
    document.getElementById = (id) => id === "rnahw-wrapper" ? {} : null;
    const frames = [
            "https://flo.uri.sh/visualisation/123/embed",
            "https://flo.uri.sh.example.org/visualisation/123/embed",
            "https://flo.uri.sh:8443/visualisation/123/embed",
            "https://example.org/signin",
        ].map((src) => ({
            src,
            style: { height: "" },
            contentWindow: { postMessage(data, origin) { sent.push({ src, data, origin }); } },
        }));
    document.querySelectorAll = (selector) => {
        assert.equal(selector, "#rnahw-wrapper iframe[src]");
        return frames;
    };
    const listeners = new Map();
    const window = {
        addEventListener(event, callback) { listeners.set(event, callback); },
        removeEventListener(event, callback) {
            assert.equal(listeners.get(event), callback);
            listeners.delete(event);
        },
    };
    for (const dark of [true, false]) {
        assert.equal(apply(new URL("https://%2A/"), document, false, dark, false, undefined, window),
            "bbc-patches:ok");
    }
    assert.deepEqual(sent, [true, false].map((dark) => ({
        src: "https://flo.uri.sh/visualisation/123/embed",
        data: { type: "bbc-patches:theme", dark },
        origin: "https://flo.uri.sh",
    })));
    const resize = (height, origin = "https://flo.uri.sh", sender = frames[0].contentWindow) =>
        listeners.get("message")({
            origin, source: sender, data: { type: "bbc-patches:interactive-size", height },
        });
    for (const height of [0, -1, NaN, Infinity, "452"]) resize(height);
    resize(452, "https://example.org");
    resize(452, "https://flo.uri.sh", frames[1].contentWindow);
    assert.ok(frames.every((frame) => frame.style.height === ""));
    resize(452.2);
    assert.equal(frames[0].style.height, "453px");
    assert.ok(frames.slice(1).every((frame) => frame.style.height === ""));
    assert.equal(listeners.size, 1);
    assert.equal(styles.size, 0);
    document.getElementById = () => null;
    assert.equal(apply(new URL("about:blank"), document, false, true, false), "bbc-patches:skip");
    assert.equal(sent.length, 2);
});

test("purchase overlay removal unlocks scrolling without removing other dialogs", () => {
    for (const host of ["buy-eu.piano.io", "buy.piano.io"]) {
        const { document, overlay, run } = fixture();
        const { modal, backdrop, other } = overlay(`https://${host}/checkout/offer/show?offerType=purchase`);
        assert.equal(run(), "bbc-patches:ok");
        assert.equal(modal.removed, true);
        assert.equal(backdrop.removed, true);
        assert.equal(other.removed, undefined);
        assert.equal(document.body.classList.contains("tp-modal-open"), false);
        assert.equal(document.body.classList.contains("tp-body-scroll-prevented"), false);
        assert.equal(document.documentElement.classList.contains("tp-scroll-prevented"), false);
        assert.equal(document.body.classList.contains("unrelated"), true);
        assert.equal(document.documentElement.classList.contains("unrelated"), true);
    }
});

test("late purchase overlays are handled and reinjection replaces rather than duplicates observers", () => {
    const { observers, overlay, run, document, location } = fixture();
    run();
    const first = overlay("https://buy-eu.piano.io/checkout/offer/show?offerType=purchase");
    observers[0].callback();
    assert.equal(first.modal.removed, true);
    run();
    assert.equal(observers[0].disconnected, true);
    assert.equal(document.bbcPatchesPromptObserver, observers[1]);
    location.pathname = "/account";
    const account = overlay("https://buy-eu.piano.io/checkout/offer/show?offerType=purchase");
    observers[1].callback();
    assert.equal(account.modal.removed, false);
    location.pathname = "/news/live/example";
    run(false);
    assert.equal(observers[1].disconnected, true);
    assert.equal(document.bbcPatchesPromptObserver, undefined);
    assert.equal(account.modal.removed, false);
});

test("disabled feature and unrelated payment or login frames retain their dialogs and scroll state", () => {
    for (const [url, enabled] of [
        ["https://buy-eu.piano.io/checkout/offer/show?offerType=purchase", false],
        ["https://buy-eu.piano.io/checkout/offer/show?offerType=login", true],
        ["https://buy-eu.piano.io/account?offerType=purchase", true],
        ["https://buy-eu.piano.io.example.org/checkout/offer/show?offerType=purchase", true],
        ["http://buy-eu.piano.io/checkout/offer/show?offerType=purchase", true],
        ["https://id.tinypass.com/id/", true],
        ["about:blank", true],
    ]) {
        const { document, overlay, run, observers } = fixture();
        const { modal, backdrop } = overlay(url);
        run(enabled);
        assert.equal(modal.removed, false, url);
        assert.equal(backdrop.removed, undefined, url);
        assert.equal(document.body.classList.contains("tp-modal-open"), true);
        assert.equal(document.documentElement.classList.contains("tp-scroll-prevented"), true);
        assert.equal(observers.length, enabled ? 1 : 0);
    }
});
