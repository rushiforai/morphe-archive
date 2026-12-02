const assert = require("node:assert/strict");
const { readFileSync } = require("node:fs");
const path = require("node:path");
const { test } = require("node:test");

const source = readFileSync(
    path.join(__dirname, "..", "..", "main", "resources", "bbc-live-webview.js"),
    "utf8",
);
const apply = new Function("location", "document", "ads", "dark", "prompts", "MutationObserver", source);

test("live styling never touches other origins, BBC accounts, or ordinary articles", () => {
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
        "https://www.bbc.com/news/articles/example",
        "https://www.bbc.com/sport/snooker/articles/example",
        "https://www.bbc.com/sport/snooker/live",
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
    return { document, observers, overlay, run, location, styles };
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
