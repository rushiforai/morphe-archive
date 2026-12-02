const assert = require("node:assert/strict");
const { createHash } = require("node:crypto");
const { readFileSync } = require("node:fs");
const path = require("node:path");
const { test } = require("node:test");

const root = path.join(__dirname, "..", "..", "..");
const output = path.join(root, "build", "libs");
const configuration = JSON.parse(readFileSync(path.join(root, "bundle.json"), "utf8"));
const readJson = (name) => JSON.parse(readFileSync(path.join(output, name), "utf8"));

test("Manager release metadata names the built bundle and describes its public patches", () => {
    const release = readJson("patches-bundle.json");
    const listing = readJson("patches-list.json");
    assert.equal(release.version, configuration.version);
    assert.equal(listing.version, release.version);
    assert.equal(
        release.download_url,
        `https://github.com/${configuration.repository}/releases/download/v${release.version}/patches-${release.version}.mpp`,
    );
    assert.deepEqual(listing.patches.map((patch) => patch.name).sort(), [
        "64-bit compatibility",
        "Block WebView tracking",
        "Dark live reporting",
        "Disable advertising SDK initialization",
        "Disable usage analytics",
        "Disable video autoplay",
        "Fix icon search",
        "Folder icon colour",
        "Hide subscription prompts",
        "Local backup and restore",
        "Menu themes",
        "Minimal launcher",
        "Offline mode",
        "Optimize resources",
        "Optional permissions",
        "Per-app icon size",
        "Remove ads",
        "Transparent system bars",
    ]);
    for (const patch of listing.patches) {
        assert.ok(release.description.includes(patch.name));
        assert.equal(patch.default, false);
        assert.equal(patch.compatiblePackages.length, 1);
        const app = patch.compatiblePackages[0];
        assert.ok(["bbc.mobile.news.ww", "is.shortcut"].includes(app.packageName));
        const isBbc = app.packageName === "bbc.mobile.news.ww";
        assert.equal(app.apkFileType, isBbc ? "APKM" : "APK");
        assert.match(app.signatures[0], /^[a-f0-9]{64}$/);
        assert.equal(app.targets.length, 1);
        assert.equal(app.targets[0].version, isBbc ? "2026.10.0" : "2.14.8");
        if (!isBbc) {
            const requiresBackup = ["Local backup and restore", "Offline mode", "Minimal launcher"].includes(patch.name);
            assert.equal(app.targets[0].minSdk, requiresBackup ? 30 : 26);
        }
        assert.ok(Object.values(app.targets[0].versionCodes).includes(isBbc ? 10007113 : 21408000));
    }
    const dependencies = Object.fromEntries(listing.patches.map((patch) => [patch.name, patch.dependencies]));
    assert.deepEqual(dependencies["Minimal launcher"], ["Offline mode"]);
    assert.deepEqual(dependencies["Offline mode"], ["Local backup and restore", "Optional permissions"]);
});

test("Manager release timestamp is UTC without an offset for LocalDateTime.parse", () => {
    const { created_at } = readJson("patches-bundle.json");
    assert.match(created_at, /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}$/);
    assert.equal(new Date(`${created_at}Z`).toISOString(), `${created_at}.000Z`);
});

test("release checksums cover exactly the published bundle and metadata files", () => {
    const entries = readFileSync(path.join(output, "SHA256SUMS"), "utf8").trim().split(/\r?\n/);
    const names = [];
    for (const entry of entries) {
        const match = /^([a-f0-9]{64})  ([A-Za-z0-9.-]+)$/.exec(entry);
        assert.ok(match, entry);
        const [, expectedHash, name] = match;
        names.push(name);
        const bytes = readFileSync(path.join(output, name));
        assert.equal(createHash("sha256").update(bytes).digest("hex"), expectedHash);
        if (name.endsWith(".mpp")) {
            assert.equal(bytes.subarray(0, 4).toString("hex"), "504b0304");
        }
    }
    assert.deepEqual(names.sort(), [
        "patches-bundle.json",
        "patches-list.json",
        `patches-${configuration.version}.mpp`,
    ].sort());
});
