const assert = require("node:assert/strict");
const { readFileSync } = require("node:fs");
const path = require("node:path");
const { test } = require("node:test");

const source = readFileSync(
    path.join(__dirname, "..", "..", "main", "resources", "bbc-live-webview.js"),
    "utf8",
);
const apply = new Function("location", "document", "ads", "dark", source);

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
    ]) {
        assert.equal(apply(new URL(url), untouched, true, true), "bbc-patches:skip", url);
    }
});
