#!/usr/bin/env python3
"""Build a standard JVM+DEX Morphe bundle from pinned public release toolchains."""
import hashlib
import json
import re
import shutil
import sys
from datetime import datetime, timezone
import os
from pathlib import Path
import subprocess
import time
import urllib.error
import urllib.request
import zipfile
import tarfile

ROOT = Path(__file__).resolve().parents[1]
TOOLS = ROOT / "work" / "tools"
BUILD = ROOT / "patches" / "build"
IS_WINDOWS = os.name == "nt"
HERMESC_BIN = TOOLS / ("hermesc.exe" if IS_WINDOWS else "hermesc")
KOTLINC_JAR = TOOLS / "kotlinc/lib/kotlin-compiler.jar"


def cp(*paths):
    return os.pathsep.join(str(p) for p in paths)


def kotlinc(*args):
    run("java", "-Xmx384m", "-jar", KOTLINC_JAR, *args)


PROPERTIES = dict(line.split("=", 1) for line in (ROOT / "gradle.properties").read_text(encoding="utf-8").splitlines() if "=" in line)
PROPERTIES = {key.strip(): value.strip() for key, value in PROPERTIES.items()}
VERSION = PROPERTIES["version"]
RELEASE_TAG = PROPERTIES.get("releaseTag", f"v{VERSION}")
ASSET_NAME = PROPERTIES.get("releaseAsset", f"patches-{VERSION}.mpp")
DEPENDENCIES = {
    "terser.tgz": (
        "https://registry.npmjs.org/terser/-/terser-5.44.0.tgz",
        "86b954e059e70d536a7918fdf7f2f74292e81e03f30a9ab4bd281484e7c9edfc"),
    "android-platform.zip": (
        "https://dl.google.com/android/repository/platform-35_r02.zip",
        "0988cacad01b38a18a47bac14a0695f246bc76c1b06c0eeb8eb0dc825ab0c8e0"),
    "gson.jar": (
        "https://repo.maven.apache.org/maven2/com/google/code/gson/gson/2.14.0/gson-2.14.0.jar",
        "2cbd119bf1961c28788310963dc80ba65f58cdeec1dd139c8bdb1240faa2c36f"),
    "morphe.jar": (
        "https://github.com/MorpheApp/morphe-desktop/releases/download/v1.18.0/morphe-desktop-1.18.0-all.jar",
        "36e20d7a18f655fb5829ae50aadd61217e2208536c0741df5f7799300f758f56"),
    "kotlin24.zip": (
        "https://github.com/JetBrains/kotlin/releases/download/v2.4.0/kotlin-compiler-2.4.0.zip",
        "ba1b9e6eb6ddc3275079224f2e9ea4a2b02eef7d59ce2d38404f04b22613c20a"),
    "r8.jar": (
        "https://storage.googleapis.com/r8-releases/raw/8.12.22/r8.jar",
        "f18a6d1d7b37b7c9c8fbbcb5fd65b62f18bf7ce8f5be8e623b72648e282d964e"),
    "acorn.tgz": (
        "https://registry.npmjs.org/acorn/-/acorn-8.15.0.tgz",
        "e46eae89bd9761f16d1d25563b837b55b4b78f3ece06ee0b9789cb2644f523b3"),
    "hermes-compiler.tgz": (
        "https://registry.npmjs.org/hermes-compiler/-/hermes-compiler-250829098.0.19.tgz",
        "839af099f0926b5ebbd738ba54764a3f40e35dfc3aac91babf56f8eb7c69280e"),
}


def run(*args, cwd=ROOT, env=None):
    subprocess.run([str(a) for a in args], cwd=cwd, check=True,
                   env={**os.environ, "JAVA_OPTS": "-Xmx384m", **(env or {})})


def digest(path):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def tools():
    TOOLS.mkdir(parents=True, exist_ok=True)
    for name, (url, sha) in DEPENDENCIES.items():
        path = TOOLS / name
        if not path.exists():
            print(f"Downloading {name}", flush=True)
            temporary = path.with_suffix(".download")
            try:
                # registries answer 500 to urllib's default user agent; say who we are. Maven Central also
                # answers 429 when two runs start together (a branch push and its tag, which is one workflow
                # each), so a busy registry is waited out instead of failing the release on it.
                request = urllib.request.Request(url, headers={"User-Agent": f"fifix-build/{VERSION}"})
                for attempt in range(1, 6):
                    try:
                        with urllib.request.urlopen(request, timeout=120) as response, temporary.open("wb") as out:
                            shutil.copyfileobj(response, out)
                        break
                    except urllib.error.HTTPError as error:
                        if error.code not in (429, 500, 502, 503, 504) or attempt == 5:
                            raise
                        wait = 15 * attempt
                        print(f"  {name}: {error.code} from the registry, retrying in {wait}s ({attempt}/5)", flush=True)
                        time.sleep(wait)
                if digest(temporary) != sha:
                    raise SystemExit(f"Checksum mismatch for downloaded {name}")
                temporary.replace(path)
            finally:
                temporary.unlink(missing_ok=True)
        if digest(path) != sha:
            raise SystemExit(f"Checksum mismatch: {path}; remove it and retry")
    # Read one known tool file; never extract arbitrary npm archive paths.
    with tarfile.open(TOOLS / "terser.tgz") as archive:
        (TOOLS / "terser.js").write_bytes(archive.extractfile("package/dist/bundle.min.js").read())
    with tarfile.open(TOOLS / "acorn.tgz") as archive:
        (TOOLS / "acorn.js").write_bytes(archive.extractfile("package/dist/acorn.js").read())
    with tarfile.open(TOOLS / "hermes-compiler.tgz") as archive:
        member = "package/hermesc/win64-bin/hermesc.exe" if IS_WINDOWS else "package/hermesc/linux64-bin/hermesc"
        HERMESC_BIN.write_bytes(archive.extractfile(member).read())
    if not IS_WINDOWS:
        HERMESC_BIN.chmod(0o755)
    # Always extract the pinned compiler, not an arbitrary previously installed version.
    with zipfile.ZipFile(TOOLS / "kotlin24.zip") as compiler:
        for entry in compiler.infolist():
            target = (TOOLS / entry.filename).resolve()
            if not target.is_relative_to(TOOLS.resolve()):
                raise SystemExit("Unsafe compiler archive path")
        compiler.extractall(TOOLS)
    if not IS_WINDOWS:
        (TOOLS / "kotlinc/bin/kotlinc").chmod(0o755)
    with zipfile.ZipFile(TOOLS / "android-platform.zip") as platform:
        (TOOLS / "android.jar").write_bytes(platform.read("android-35/android.jar"))


def compact_runtime():
    # Parser/printer only for the eager header; the two lazily eval'd chunks are re-printed by compactLazyChunks.
    script = r"""
const fs = require('node:fs'), vm = require('node:vm'), context = {};
vm.runInNewContext(fs.readFileSync(process.argv[1], 'utf8'), context);
vm.runInNewContext(fs.readFileSync(process.argv[3], 'utf8'), context);
const acorn = context.acorn;
const source = fs.readFileSync(process.argv[2], 'utf8').replace('/*__FEATURES__*/{}', '__FIFIX_FEATURES__');
context.Terser.minify(source, {compress:false, mangle:false,
    format:{comments:/__FEATURES__|__ICON_MAP__/, ascii_only:true}}).then(result => compactLazyChunks(lazyCoreRuntime(lazySettingsUi(jsonLiterals(result.code))))).then(code => {
    process.stdout.write(code.replace('__FIFIX_FEATURES__', '/*__FEATURES__*/{}'));
});
// Every Discord launch pays for the injected runtime's text before any of it runs: the prelude rebuilds it from
// ~300k reused bundle strings (HbcPrelude), and eval scans it. Almost all of it is the two lazily evaluated chunks
// ($core and the settings UI), each one (0,eval)'d function expression that receives everything it needs as
// parameters. So inside them: rename parameters and locals to short names (no chunk reads a function's .name or
// uses eval/with), and print strings with single quotes so the JSON-escaped literal carries ~3x fewer
// backslashes. Property names, the eager header and behavior stay the same. 690 -> 501 KB, and on the HBC98 VM
// the core compiles 1.08x and the settings UI 1.10x faster.
async function compactLazyChunks(code) {
    const found = [];
    for (let i = 0; ;) {
        i = code.indexOf('"', i);
        if (i < 0) break;
        let k = i + 1;
        while (code[k] !== '"') k += code[k] === '\\' ? 2 : 1;
        if (k - i > 50000) found.push([i, k + 1]);
        i = k + 1;
    }
    if (found.length !== 2) throw new Error('expected the core and settings UI chunks, found ' + found.length);
    for (const [start, end] of found.reverse()) {
        const chunk = lazyGroups(JSON.parse(code.slice(start, end)), 400, 60000);
        const result = await context.Terser.minify(chunk, {compress:false, mangle:{toplevel:false},
            format:{comments:false, ascii_only:true, quote_style:1}});
        if (usesDynamicScope(chunk)) throw new Error('lazy chunk uses eval/with: renaming is unsafe');
        const literal = JSON.stringify(result.code).replace(/[\u007f-\uffff]/g, c => '\\u' + c.charCodeAt(0).toString(16).padStart(4, '0'));
        code = code.slice(0, start) + literal + code.slice(end);
    }
    return code;
}
// A real eval(...)/Function(...) call or with (...) statement, read from JavaScript tokens. A text search also matched
// words inside strings: the Silent edit hint "...edited the normal way, with (edited)." stopped every build.
function usesDynamicScope(chunk) {
    let prev = null, prev2 = null;
    for (const token of acorn.tokenizer(chunk, {ecmaVersion: 'latest'})) {
        if (token.type.label === '(' && prev && (prev.type.label === 'with' ||
            prev.type.label === 'name' && (prev.value === 'eval' || prev.value === 'Function') && !(prev2 && prev2.type.label === '.')))
            return true;
        prev2 = prev; prev = token;
    }
    return false;
}
// Hermes compiles a function body on its first call, and the first call of $core (when the first hooked Discord module
// loads) builds a closure for every one of its ~570 top-level functions. Most of them are only ever reached from one
// feature: a function and the helpers that nothing else calls form a group. Each group moves into one builder function,
// and the group's entry point becomes a small stub with the same name and the same .length that builds the group on
// its first call and forwards to it. Every feature is still in the chunk and works the same; the cost of a group is
// paid only when its feature first runs. Groups are 400-60k characters; an entry point that's constructed with new is
// left alone. HBC98 VM, real 352.17 bundle: boot plus loading every hooked module 1.04x faster (136 -> 131 ms p10, 80
// interleaved runs); the plain cold boot is unchanged (within noise).
function lazyGroups(code, min, max) {
    if (code.includes('$lz')) throw new Error('lazy chunk already uses the $lz prefix');
    const body = acorn.parse(code, {ecmaVersion: 'latest'}).body[0].expression.body.body;
    const refs = node => {
        const r = new Set();
        (function walk(n, parent, key) {
            if (!n || typeof n !== 'object') return;
            if (Array.isArray(n)) { for (const x of n) walk(x, parent, key); return; }
            if (n.type === 'Identifier') {
                if (parent && parent.type === 'MemberExpression' && key === 'property' && !parent.computed) return;
                if (parent && /^(Property|MethodDefinition|PropertyDefinition)$/.test(parent.type) && key === 'key' && !parent.computed && !parent.shorthand) return;
                r.add(n.name);
                return;
            }
            for (const k in n) if (k !== 'type' && k !== 'start' && k !== 'end') walk(n[k], n, k);
        })(node);
        return r;
    };
    const items = body.map((s, i) => {
        const names = [];
        if (s.type === 'FunctionDeclaration' || s.type === 'ClassDeclaration') names.push(s.id.name);
        else if (s.type === 'VariableDeclaration') for (const d of s.declarations) for (const n of refs(d.id)) names.push(n);
        return {i, s, names, refs: refs(s), len: s.end - s.start, fn: s.type === 'FunctionDeclaration'};
    });
    const owner = new Map();
    for (const it of items) for (const n of it.names) owner.set(n, it.i);
    const users = items.map(() => new Set());
    for (const it of items) for (const r of it.refs) { const j = owner.get(r); if (j !== undefined && j !== it.i) users[j].add(it.i); }
    // A function joins a group when every top-level user of it is already in the group (names are matched
    // conservatively: a shadowed name still counts as a use, which only keeps a function out).
    const group = root => {
        const set = new Set([root]);
        for (let grew = true; grew;) {
            grew = false;
            for (const it of items) if (it.fn && !set.has(it.i) && users[it.i].size && [...users[it.i]].every(u => set.has(u))) { set.add(it.i); grew = true; }
        }
        return set;
    };
    const usesThisOrArguments = fnNode => {
        let hit = false;
        (function walk(n) {
            if (!n || typeof n !== 'object' || hit) return;
            if (Array.isArray(n)) { for (const x of n) walk(x); return; }
            if (n !== fnNode && (n.type === 'FunctionDeclaration' || n.type === 'FunctionExpression')) return;
            if (n.type === 'ThisExpression' || n.type === 'MetaProperty' || (n.type === 'Identifier' && n.name === 'arguments')) { hit = true; return; }
            for (const k in n) if (k !== 'type' && k !== 'start' && k !== 'end') walk(n[k]);
        })(fnNode);
        return hit;
    };
    const candidates = items.filter(it => it.fn).map(it => {
        const set = group(it.i);
        let len = 0;
        for (const i of set) len += items[i].len;
        return {root: it.s, set, len};
    }).filter(c => c.set.size > 1 && c.len >= min && c.len <= max).sort((a, b) => b.len - a.len);
    const taken = new Set(), edits = [];
    let n = 0;
    for (const c of candidates) {
        if ([...c.set].some(i => taken.has(i))) continue;
        const name = c.root.id.name;
        if (new RegExp('\\bnew\\s+' + name.replace(/\$/g, '\\$') + '\\b').test(code)) continue;
        for (const i of c.set) taken.add(i);
        const build = '$lzG' + n, cache = '$lzg' + n++;
        const simple = c.root.params.every(p => p.type === 'Identifier') && !usesThisOrArguments(c.root);
        // Same .length as the original: parameters before the first default or rest.
        let length = 0;
        while (length < c.root.params.length && c.root.params[length].type === 'Identifier') length++;
        const params = simple ? c.root.params.map(p => p.name) : Array.from({length}, (_, i) => '$lzp' + i);
        const call = simple ? '(' + params.join(',') + ')' : '.apply(this,arguments)';
        const members = [...c.set].filter(i => items[i].s !== c.root).sort((a, b) => a - b).map(i => code.slice(items[i].s.start, items[i].s.end));
        // Anonymous, so the entry point's own name inside its body still means the stub, the same function as before.
        const impl = (c.root.async ? 'async ' : '') + 'function' + (c.root.generator ? '*' : '') + code.slice(c.root.id.end, c.root.end);
        edits.push([c.root.start, c.root.end, 'function ' + name + '(' + params.join(',') + '){return(' + cache + '||(' + cache + '=' + build + '()))' + call + '}' +
            'var ' + cache + ';function ' + build + '(){' + members.join('\n') + '\nreturn ' + impl + '}']);
        for (const i of c.set) if (items[i].s !== c.root) edits.push([items[i].s.start, items[i].s.end, '']);
    }
    edits.sort((a, b) => b[0] - a[0]);
    for (const [s, e, r] of edits) code = code.slice(0, s) + r + code.slice(e);
    acorn.parse(code, {ecmaVersion: 'latest'});
    return code;
}
// At startup (load_calls.cjs), only 5 functions run: the outer IIFE, selectModules, decorateDefine,
// defineValue, and the __d wrapper for each of the ~17.7k Metro modules. No target module factory executes
// until React Native's initializer (Module 120) runs. Wrap all feature hooks, stores, and helpers into an
// ASCII string literal ($core) evaluated once on the first target module activation (or __fifixPatches call),
// leaving only the ~6 KB module-selection and __d-decoration header to compile during startup eval.
function lazyCoreRuntime(code) {
    const ast = acorn.parse(code, {ecmaVersion: 'latest'});
    const iife = ast.body[0].expression.callee.body.body;

    function stmtDecls(stmt) {
        const out = [];
        if (stmt.type === 'FunctionDeclaration' && stmt.id) out.push(stmt.id.name);
        else if (stmt.type === 'VariableDeclaration') {
            for (const d of stmt.declarations) if (d.id.type === 'Identifier') out.push(d.id.name);
        }
        return out;
    }

    const items = iife.map((stmt, idx) => ({
        idx,
        stmt,
        decls: stmtDecls(stmt),
        src: code.slice(stmt.start, stmt.end),
    }));
    const declToIdx = new Map();
    for (const it of items) for (const d of it.decls) declToIdx.set(d, it.idx);

    const setIdx = declToIdx.get('settings');
    const stIdx = declToIdx.get('status');
    const ddIdx = declToIdx.get('decorateDefine');
    const hdIdx = declToIdx.get('holdDefine');
    const dvIdx = declToIdx.get('defineValue');
    const exIdx = declToIdx.get('existing');

    const eagerSet = new Set();
    for (let i = 0; i <= setIdx; i++) eagerSet.add(i);
    eagerSet.add(stIdx);
    for (let i = ddIdx; i <= exIdx + 2; i++) eagerSet.add(i);

    const stage2Items = items.filter(it => !eagerSet.has(it.idx));
    let stage2Code = stage2Items.map(it => it.src).join('\n') +
        '\nreturn{rehookNow:rehookNow,listImport:listImport,splitRealImport:splitRealImport,lengthConstants:lengthConstants,multiAccountConstants:multiAccountConstants,activateModule:activateModule,setSetting:setSetting,formatSize:formatSize,getSize:getSize,patchHits:patchHits,pendingReload:pendingReload,runPatchSelfTest:runPatchSelfTest,reopenDiscord:reopenDiscord};';
    let nrStr = null;
    const nrAst = acorn.parse('(function(){' + stage2Code + '})', {ecmaVersion: 'latest'});
    const nrBody = nrAst.body[0].expression.body.body;
    const nrAssign = nrBody[nrBody.length - 2];
    let nrLit = null;
    (function findLit(n) {
        if (!n || typeof n !== 'object') return;
        if (n.type === 'Literal' && typeof n.value === 'string' && n.value.length > 10000) { nrLit = n; return; }
        for (const k of Object.keys(n)) if (k !== 'type' && k !== 'start' && k !== 'end') {
            const v = n[k];
            if (Array.isArray(v)) v.forEach(findLit);
            else findLit(v);
        }
    })(nrAssign);
    if (nrLit) {
        const off = '(function(){'.length;
        nrStr = stage2Code.slice(nrLit.start - off, nrLit.end - off);
        stage2Code = stage2Code.slice(0, nrLit.start - off) + '$nrStr' + stage2Code.slice(nrLit.end - off);
    }
    // Every eager-header name the core reads has to be passed in: the core is eval'd as its own function, so a name it
    // isn't given is a missing global. targetModules was left out, and the debug log's "what's loaded" summary threw
    // "Property 'targetModules' doesn't exist" on every export.
    const stage2Fn = '(function(global,features,revision,DISCORD_VERSION,settings,status,targetModules' + (nrStr ? ',$nrStr' : '') + '){' + stage2Code + '})';
    const stage2Str = JSON.stringify(stage2Fn).replace(/[\u007f-\uffff]/g, c => '\\u' + c.charCodeAt(0).toString(16).padStart(4, '0'));

    let eagerHeader = '';
    for (let i = 0; i <= setIdx; i++) eagerHeader += items[i].src;
    eagerHeader += items[stIdx].src;
    eagerHeader += 'let pastelHash,$c;function $core(){return $c||($c=(0,eval)(' + stage2Str + ')(global,features,revision,DISCORD_VERSION,settings,status,targetModules' + (nrStr ? ',' + nrStr : '') + '));}';

    const ddSrc = items[ddIdx].src
        .replace(/listImport\(/g, '$core().listImport(')
        .replace(/splitRealImport\(/g, '$core().splitRealImport(')
        .replace(/lengthConstants\(/g, '$core().lengthConstants(')
        .replace(/multiAccountConstants\(/g, '$core().multiAccountConstants(')
        .replace(/activateModule\(/g, '$core().activateModule(');

    let eagerFooter = ddSrc + items[hdIdx].src + items[dvIdx].src + items[exIdx].src + items[exIdx + 1].src;
    eagerFooter += 'global.__fifixPatches=Object.freeze({revision:revision,settings:settings,features:features,status:status,setSetting:function(k,v){return $core().setSetting(k,v)},formatSize:function(b){return $core().formatSize(b)},getSize:function(u){return $core().getSize(u)},get patchHits(){return $core().patchHits},get pendingReload(){return $core().pendingReload},runPatchSelfTest:function(){return $core().runPatchSelfTest()},reopenDiscord:function(){return $core().reopenDiscord()},rehookNow:function(){return $core().rehookNow()}});';

    const out = '(function(global){' + eagerHeader + eagerFooter + '})(globalThis);';
    checkEagerScope(acorn, out, stage2Items);
    return out;
}
// The eager code can only see its own names: anything declared in the core is out of reach unless it goes through
// $core(). Splitting decorateDefine off from the core once let it call splitRealImport and read
// SPLIT_REAL_LIMIT_MODULES directly, which threw "Property 'SPLIT_REAL_LIMIT_MODULES' doesn't exist" in Discord's first
// hooked module and crashed every launch with Send long messages on. Fail the build instead.
function checkEagerScope(acorn, code, coreItems) {
    const coreNames = new Set();
    for (const it of coreItems) for (const d of it.decls) coreNames.add(d);
    const declared = new Set(), used = new Set();
    function pattern(p) {
        if (!p) return;
        if (p.type === 'Identifier') declared.add(p.name);
        else if (p.type === 'ObjectPattern') p.properties.forEach(q => pattern(q.type === 'RestElement' ? q.argument : q.value));
        else if (p.type === 'ArrayPattern') p.elements.forEach(pattern);
        else if (p.type === 'RestElement') pattern(p.argument);
        else if (p.type === 'AssignmentPattern') pattern(p.left);
    }
    (function walk(n, parent, key) {
        if (!n || typeof n !== 'object') return;
        if (Array.isArray(n)) { n.forEach(c => walk(c, parent, key)); return; }
        if (n.type === 'Identifier') {
            const property = parent && ((parent.type === 'MemberExpression' && key === 'property' && !parent.computed) ||
                (parent.type === 'Property' && key === 'key' && !parent.computed));
            if (!property) used.add(n.name);
            return;
        }
        if (n.type === 'VariableDeclarator') pattern(n.id);
        if (/Function/.test(n.type)) { if (n.id) declared.add(n.id.name); n.params.forEach(pattern); }
        if (n.type === 'CatchClause') pattern(n.param);
        for (const k of Object.keys(n)) if (k !== 'type' && k !== 'start' && k !== 'end') walk(n[k], n, k);
    })(acorn.parse(code, {ecmaVersion: 'latest'}), null, null);
    const missing = [...used].filter(name => coreNames.has(name) && !declared.has(name)).sort();
    if (missing.length) throw new Error('eager runtime reads names that only exist inside $core (call them through ' +
        '$core() in lazyCoreRuntime): ' + missing.join(', '));
}
// Hermes's (0, eval) eagerly compiles every FunctionDeclaration and closure inside the runtime at startup,
// even though load_calls.cjs shows only 5 functions run at startup. The Fifix Settings pages, live previews,
// and preview style/sample tables (~160 KB, 155 top-level statements) are only reachable after nativeRegistry
// (Module 14409) runs. Wrap them in an ASCII string literal and evaluate once on first nativeRegistry call,
// avoiding parsing, bytecode compilation, and closure allocation for all settings UI components during cold boot.
function lazySettingsUi(code) {
    const ast = acorn.parse(code, {ecmaVersion: 'latest'});
    const iife = ast.body[0].expression.callee.body.body;

    function stmtDecls(stmt) {
        const out = [];
        if (stmt.type === 'FunctionDeclaration' && stmt.id) out.push(stmt.id.name);
        else if (stmt.type === 'VariableDeclaration') {
            for (const d of stmt.declarations) if (d.id.type === 'Identifier') out.push(d.id.name);
        }
        return out;
    }

    function stmtRefs(node) {
        const refs = new Set();
        function walk(n, parent, prop) {
            if (!n || typeof n !== 'object') return;
            if (Array.isArray(n)) { for (const x of n) walk(x, parent, prop); return; }
            if (n.type === 'Identifier') {
                if (parent && parent.type === 'MemberExpression' && prop === 'property' && !parent.computed) return;
                if (parent && parent.type === 'Property' && prop === 'key' && !parent.computed) return;
                refs.add(n.name);
                return;
            }
            for (const k of Object.keys(n)) {
                if (k === 'type' || k === 'start' || k === 'end') continue;
                walk(n[k], n, k);
            }
        }
        walk(node, null, null);
        return refs;
    }

    const items = iife.map((stmt, idx) => ({
        idx,
        stmt,
        decls: stmtDecls(stmt),
        refs: stmtRefs(stmt),
        src: code.slice(stmt.start, stmt.end),
    }));

    const declToIdx = new Map();
    for (const it of items) for (const d of it.decls) declToIdx.set(d, it.idx);

    const nrIdx = declToIdx.get('nativeRegistry');
    const nrStmt = items[nrIdx].stmt;
    const keepMain = new Set(['section', 'PopIn', 'popIn', 'DISCORD_VERSION', 'DEFAULT_SETTINGS']);
    const pageRoots = new Set();
    for (const r of stmtRefs(nrStmt.body)) {
        if (declToIdx.has(r)) {
            const idx = declToIdx.get(r);
            if (idx === nrIdx || items[idx].decls.some(d => keepMain.has(d))) continue;
            let usedOutside = false;
            for (let j = 0; j < items.length; j++) {
                if (j === idx || j === nrIdx) continue;
                for (const d of items[idx].decls) {
                    if (items[j].refs.has(d)) usedOutside = true;
                }
            }
            if (!usedOutside) pageRoots.add(idx);
        }
    }

    const pageSet = new Set(pageRoots);
    let changed = true;
    while (changed) {
        changed = false;
        for (let i = 0; i < items.length; i++) {
            if (pageSet.has(i) || i === nrIdx || items[i].decls.length === 0) continue;
            if (items[i].decls.some(d => keepMain.has(d))) continue;
            let usedOutside = false, usedInside = false;
            for (let j = 0; j < items.length; j++) {
                if (j === i) continue;
                for (const d of items[i].decls) {
                    if (items[j].refs.has(d)) {
                        if (pageSet.has(j)) usedInside = true;
                        else usedOutside = true;
                    }
                }
            }
            if (usedInside && !usedOutside) {
                pageSet.add(i);
                changed = true;
            }
        }
    }

    const pageDecls = new Set();
    for (const idx of pageSet) for (const d of items[idx].decls) pageDecls.add(d);

    const mainVars = new Map();
    for (const it of items) {
        if (pageSet.has(it.idx)) continue;
        const s = it.stmt;
        if (s.type === 'FunctionDeclaration' && s.id) mainVars.set(s.id.name, 'function');
        else if (s.type === 'VariableDeclaration') {
            for (const d of s.declarations) if (d.id.type === 'Identifier') mainVars.set(d.id.name, s.kind);
        }
    }
    mainVars.set('global', 'param');
    // Metro's eager define sentinel lives only in the header, not in the lazy core.
    // UI locals named `existing` must never make it an argument to the UI factory.
    mainVars.delete('existing');

    const neededMain = new Set();
    for (const idx of pageSet) {
        for (const r of items[idx].refs) {
            if (!pageDecls.has(r) && mainVars.has(r)) neededMain.add(r);
        }
    }
    for (const r of items[nrIdx].refs) {
        if (!pageDecls.has(r) && mainVars.has(r) && r !== 'nativeRegistry') neededMain.add(r);
    }

    const letVars = [...neededMain].filter(v => mainVars.get(v) === 'let');
    const constVars = [...neededMain].filter(v => mainVars.get(v) !== 'let');
    const letSet = new Set(letVars);

    function rewriteSubSource(subSrc) {
        const subAst = acorn.parse(subSrc, {ecmaVersion: 'latest'});
        const edits = [];
        function walk(n, scope, parent, prop) {
            if (!n || typeof n !== 'object') return;
            if (Array.isArray(n)) { for (const x of n) walk(x, scope, parent, prop); return; }
            let nextScope = scope;
            if (n.type === 'FunctionDeclaration' || n.type === 'FunctionExpression' || n.type === 'ArrowFunctionExpression') {
                nextScope = new Set(scope);
                if (n.id && n.id.type === 'Identifier') nextScope.add(n.id.name);
                for (const p of n.params || []) {
                    if (p.type === 'Identifier') nextScope.add(p.name);
                    else for (const r of stmtRefs(p)) nextScope.add(r);
                }
                if (n.body && n.body.type === 'BlockStatement') {
                    for (const st of n.body.body) for (const d of stmtDecls(st)) nextScope.add(d);
                }
            } else if (n.type === 'BlockStatement') {
                nextScope = new Set(scope);
                for (const st of n.body) for (const d of stmtDecls(st)) nextScope.add(d);
            } else if (n.type === 'CatchClause' && n.param && n.param.type === 'Identifier') {
                nextScope = new Set(scope);
                nextScope.add(n.param.name);
            }
            if (n.type === 'Identifier') {
                if (parent && parent.type === 'MemberExpression' && prop === 'property' && !parent.computed) return;
                if (parent && parent.type === 'Property' && prop === 'key' && !parent.computed) {
                    if (parent.shorthand && letSet.has(n.name) && !scope.has(n.name)) {
                        edits.push([n.start, n.end, n.name + ':$live.' + n.name]);
                    }
                    return;
                }
                if (parent && (parent.type === 'FunctionDeclaration' || parent.type === 'FunctionExpression') && prop === 'id') return;
                if (parent && parent.type === 'VariableDeclarator' && prop === 'id') return;
                if (letSet.has(n.name) && !scope.has(n.name)) {
                    edits.push([n.start, n.end, '$live.' + n.name]);
                }
                return;
            }
            for (const k of Object.keys(n)) {
                if (k === 'type' || k === 'start' || k === 'end') continue;
                walk(n[k], nextScope, n, k);
            }
        }
        walk(subAst, new Set(), null, null);
        edits.sort((a, b) => b[0] - a[0]);
        let res = subSrc;
        for (const [s, e, rep] of edits) res = res.slice(0, s) + rep + res.slice(e);
        return res;
    }

    const rawPageCode = items.filter(it => pageSet.has(it.idx)).map(it => it.src).join('\n');
    const nrBodySrc = code.slice(nrStmt.body.start + 1, nrStmt.body.end - 1);
    const lazyFnExpr = rewriteSubSource('(function($live,' + constVars.join(',') + '){' + rawPageCode + '\nreturn function(registry){' + nrBodySrc + '};})');
    const lazyFnString = JSON.stringify(lazyFnExpr).replace(/[\u007f-\uffff]/g, c => '\\u' + c.charCodeAt(0).toString(16).padStart(4, '0'));
    const liveObjCode = '{' + letVars.map(v => 'get ' + v + '(){return ' + v + ';},set ' + v + '(_v){' + v + '=_v;}').join(',') + '}';
    const newNrCode = 'let $nr;function nativeRegistry(registry){if(!$nr)$nr=(0,eval)(' + lazyFnString + ')(' + liveObjCode + ',' + constVars.join(',') + ');return $nr(registry);}';

    const repList = [];
    for (const idx of pageSet) repList.push([items[idx].stmt.start, items[idx].stmt.end, '']);
    repList.push([nrStmt.start, nrStmt.end, 'let $nr;function nativeRegistry(registry){return $nr(registry);}']);
    repList.push([items[items.length - 1].stmt.end, items[items.length - 1].stmt.end, ';$nr=function(registry){if($nr.$)return $nr.$(registry);return($nr.$=(0,eval)(' + lazyFnString + ')(' + liveObjCode + ',' + constVars.join(',') + '))(registry);};']);
    repList.sort((a, b) => b[0] - a[0]);
    let out = code;
    for (const [s, e, r] of repList) out = out.slice(0, s) + r + out.slice(e);
    return out;
}
// Hermes compiles an object/array literal into bytecode that builds it one property at a time, and
// JSON.parse of a string builds the same value natively, much faster. Rewrite the runtime's large constant
// tables (theme aliases, styles, icons, languages) to JSON.parse, only where the literal is pure JSON data,
// so the value is identical: same keys, order, types, a fresh mutable object. Measured on the HBC98 VM.
function jsonLiterals(code) {
    const ast = acorn.parse(code, {ecmaVersion: 'latest'});
    const value = node => {
        switch (node.type) {
        case 'Literal':
            return node.regex || typeof node.value === 'bigint' || (typeof node.value === 'number' && !isFinite(node.value)) ? undefined : node.value;
        case 'UnaryExpression':
            // -0 has no JSON form.
            return node.operator === '-' && node.argument.type === 'Literal' && typeof node.argument.value === 'number' &&
                node.argument.value !== 0 ? -node.argument.value : undefined;
        case 'ArrayExpression': {
            const out = [];
            for (const element of node.elements) {
                const v = element && element.type !== 'SpreadElement' ? value(element) : undefined;
                if (v === undefined) return undefined;
                out.push(v);
            }
            return out;
        }
        case 'ObjectExpression': {
            const out = {}, seen = new Set();
            for (const p of node.properties) {
                if (p.type !== 'Property' || p.computed || p.kind !== 'init' || p.method || p.shorthand) return undefined;
                const key = p.key.type === 'Identifier' ? p.key.name : p.key.value;
                // Plain string keys only (integer-like keys reorder), no duplicates.
                if (typeof key !== 'string' || key === '__proto__' || /^\d/.test(key) || seen.has(key)) return undefined;
                seen.add(key);
                const v = value(p.value);
                if (v === undefined) return undefined;
                out[key] = v;
            }
            return out;
        }
        }
        return undefined;
    };
    // Only the runtime's top-level tables, which are built once at startup. A literal inside a function is built on
    // every call, where re-parsing a string could cost more than it saves.
    const edits = [];
    const iife = ast.body[0].expression.callee.body.body;
    for (const statement of iife) {
        if (statement.type !== 'VariableDeclaration') continue;
        for (const node of statement.declarations) {
            if (!node.init || !/^(Object|Array)Expression$/.test(node.init.type) || node.init.end - node.init.start < 40) continue;
            const v = value(node.init);
            if (v !== undefined) edits.push([node.init.start, node.init.end, v]);
        }
    }
    edits.sort((a, b) => b[0] - a[0]);
    let out = code;
    for (const [start, end, v] of edits) {
        const text = JSON.stringify(JSON.stringify(v)).replace(/[\u007f-\uffff]/g, c => '\\u' + c.charCodeAt(0).toString(16).padStart(4, '0'));
        out = out.slice(0, start) + 'JSON.parse(' + text + ')' + out.slice(end);
    }
    return out;
}
"""
    source = ROOT / "patches/src/main/resources/fifix/bootstrap.js"
    result = subprocess.run(["node", "-e", script, str(TOOLS / "terser.js"), str(source), str(TOOLS / "acorn.js")],
                            cwd=ROOT, check=True, capture_output=True, text=True)
    content = result.stdout
    # Icon module ids: the runtime asks for a 352.17 icon module by number and gets a blank slot when 355.10 moved it.
    # The map ships as assets/fifix/icons.json and inside build.json, so there is one source of truth per build.
    # The minifier unquotes the marker key and renames the const, so match either spelling and count the hits.
    icon_marker = re.compile(r'\{\s*"?__ICON_MAP__"?\s*:\s*0\s*\}')
    if len(icon_marker.findall(content)) != 1:
        raise SystemExit("icon map marker missing from the compacted runtime; the icon table would not ship")
    table = icon_map_json()
    # The runtime sits inside a double-quoted JS string literal at this point (the lazy chunk is JSON-encoded), so the
    # table's own quotes have to be escaped or the literal ends early and Hermes refuses the file.
    escaped = table.replace('"', '\\"')
    content = icon_marker.sub(lambda _: "{" + escaped + "}", content, count=1)
    # Ship-or-fail: the whole table has to be readable in the built runtime. It once shipped as an empty object because
    # the placeholder sat in a chunk the minifier rewrote, and the only symptom was blank icons on a phone.
    if escaped and escaped not in content:
        raise SystemExit("icon table did not survive the build; every named icon would render blank")
    # The About page reads this, so it must match the release. 1.5.1 still said 1.5.0.
    source_text = source.read_text(encoding="utf-8")
    revision = re.search(r'const revision\s*=\s*"([^"]+)"', source_text)
    if not revision or revision.group(1) != VERSION:
        raise SystemExit(f"bootstrap.js revision {revision and revision.group(1)} != gradle.properties version {VERSION}")
    # No size budget: the injector stores the runtime as bytecode, not in a size-limited slot.
    if content.count("/*__FEATURES__*/{}") != 1:
        raise SystemExit("Invalid compact runtime")
    BUILD.mkdir(parents=True, exist_ok=True)
    output = BUILD / "bootstrap.js"
    output.write_text(content, encoding="utf-8")
    # Precompile/verify the compacted Fifix runtime against Hermes HBC98 (250829098.0.19).
    precompile = BUILD / "bootstrap.precompile.js"
    precompile.write_text(content.replace("/*__FEATURES__*/{}", "globalThis.__fifixFeatures"), encoding="utf-8")
    hbc_output = BUILD / "bootstrap.hbc"
    run(HERMESC_BIN, "-emit-binary", "-O", "-g0", "-w", f"-out={hbc_output}", precompile)
    print(f"Prelude characters: {len(source_text)} -> {len(content)} (HBC98: {hbc_output.stat().st_size} bytes)", flush=True)
    return output


BENCH_TOOLS = {"hermes_bench.cjs", "cold_boot.sh", "load_profile.cjs", "load_calls.cjs", "runtime_eval.cjs"}


def check_benches():
    """tests/bench/ keeps only the general tools. A bench for one optimization lives in tests/bench/scratch/ on its pull
    request and is deleted before the merge: on main or a release tag, any scratch file fails the build."""
    folder = ROOT / "tests/bench"
    stray = sorted(p.name for p in folder.iterdir() if p.is_file() and p.name not in BENCH_TOOLS)
    if stray:
        raise SystemExit(f"tests/bench: {stray} aren't general tools; one optimization's bench goes in tests/bench/scratch/")
    scratch = sorted(str(p.relative_to(ROOT)) for p in (folder / "scratch").rglob("*") if p.is_file()) if (folder / "scratch").is_dir() else []
    if not scratch:
        return
    ref = os.environ.get("GITHUB_REF", "")
    if ref == "refs/heads/main" or ref.startswith("refs/tags/") or os.environ.get("FIFIX_RELEASE"):
        raise SystemExit(f"{scratch}: per-optimization benches never reach main or a release; delete tests/bench/scratch/")
    print(f"::warning::Delete tests/bench/scratch/ before merging: {', '.join(scratch)}", flush=True)


def ensure_compat_relocator():
    relocator = TOOLS / "compat-relocator.jar"
    src = ROOT / "scripts/compat_relocate.kt"
    if not relocator.exists() or src.stat().st_mtime > relocator.stat().st_mtime:
        kotlinc("-cp", TOOLS / "kotlinc/lib/kotlin-compiler.jar", src, "-include-runtime", "-d", relocator)
    return relocator


def build_extension(name: str, stubs: Path, extra_cp=()):
    raw_classes = BUILD / f"{name}-raw.jar"
    classes = BUILD / f"{name}-classes.jar"
    sources = sorted((ROOT / f"extensions/{name}/src/main/kotlin").rglob("*.kt"))
    cp_args = cp(TOOLS / 'android.jar', TOOLS / 'morphe.jar', *extra_cp, stubs)
    kotlinc("-no-stdlib", "-no-reflect", "-language-version", "2.1", "-api-version", "2.1", "-Xsuppress-version-warnings",
        "-Xno-param-assertions", "-Xno-call-assertions", "-Xno-receiver-assertions",
        "-jvm-target", "11", "-Xlambdas=class", "-cp", cp_args, *sources, "-d", raw_classes)
    # Compile tiny per-extension compat classes and remap kotlin/jvm/internal/{Intrinsics,DefaultConstructorMarker}
    # so extensions never link against Discord's R8-minified Kotlin stdlib helpers.
    compat_dir = BUILD / f"{name}-compat"
    compat_pkg = compat_dir / "app" / "fifix" / "compat" / name
    compat_pkg.mkdir(parents=True, exist_ok=True)
    intrinsics_java = compat_pkg / "Intrinsics.java"
    intrinsics_java.write_text(f"""package app.fifix.compat.{name};
import java.util.Objects;
public final class Intrinsics {{
    private Intrinsics() {{}}
    public static boolean areEqual(Object a, Object b) {{ return Objects.equals(a, b); }}
    public static void checkNotNull(Object o) {{ if (o == null) throw new NullPointerException(); }}
    public static void checkNotNull(Object o, String msg) {{ if (o == null) throw new NullPointerException(msg); }}
    public static void checkNotNullExpressionValue(Object v, String expr) {{
        if (v == null) throw new NullPointerException(expr + " must not be null");
    }}
    public static void checkNotNullParameter(Object v, String param) {{
        if (v == null) throw new NullPointerException("Parameter " + param + " must not be null");
    }}
    public static String stringPlus(String s, Object o) {{ return String.valueOf(s) + String.valueOf(o); }}
    public static void throwNpe() {{ throw new NullPointerException(); }}
    public static void throwNpe(String msg) {{ throw new NullPointerException(msg); }}
    public static void throwUninitializedPropertyAccessException(String prop) {{
        throw new IllegalStateException("lateinit property " + prop + " has not been initialized");
    }}
}}
""", encoding="utf-8")
    marker_java = compat_pkg / "DefaultConstructorMarker.java"
    marker_java.write_text(f"""package app.fifix.compat.{name};
public final class DefaultConstructorMarker {{
    private DefaultConstructorMarker() {{}}
}}
""", encoding="utf-8")
    run("javac", "--release", "11", "-d", compat_dir, intrinsics_java, marker_java)
    relocator = ensure_compat_relocator()
    run("java", "-Xmx256m", "-cp", cp(relocator, TOOLS / "kotlinc/lib/kotlin-compiler.jar"),
        "Compat_relocateKt", name, raw_classes, compat_dir, classes)
    dex_dir = BUILD / f"{name}-dex"
    dex_dir.mkdir(exist_ok=True)
    for stale in dex_dir.glob("classes*.dex"):
        stale.unlink()
    d8_args = ["java", "-Xmx384m", "-cp", TOOLS / "r8.jar", "com.android.tools.r8.D8",
               "--release", "--min-api", "26", "--lib", TOOLS / "android.jar"]
    for extra in extra_cp:
        d8_args += ["--classpath", extra]
    d8_args += ["--classpath", stubs, "--output", dex_dir, classes]
    run(*d8_args)
    return dex_dir


def count_source_patches(sources):
    """Count public named Morphe patches declared across Kotlin patch sources."""
    import re
    pattern = re.compile(r"^\s*val\s+\w+\s*=\s*(?:bundledPlugin|bytecodePatch|rawResourcePatch|resourcePatch)\s*\(", re.M)
    return sum(len(pattern.findall(s.read_text(encoding="utf-8"))) for s in sources)


def stamp_build_identity(sources, override_count=None):
    """Replace the build-identity constants in DiscordPatches.kt with this build's commit and time.

    The patcher writes the values into assets/fifix/build.json, so a patched APK can name the exact commit that made
    it: that is the first thing a bug report needs and the one thing a version number can't say. The working copy is
    never edited; a stamped copy is compiled instead.
    """
    stamp_dir = BUILD / "stamped"
    if stamp_dir.exists():
        shutil.rmtree(stamp_dir)
    stamp_dir.mkdir(parents=True)
    commit = os.environ.get("GITHUB_SHA") or subprocess.run(
        ["git", "-C", str(ROOT), "rev-parse", "--short=8", "HEAD"], capture_output=True, text=True
    ).stdout.strip() or "unknown"
    dirty = subprocess.run(["git", "-C", str(ROOT), "status", "--porcelain", "patches/src"],
                           capture_output=True, text=True).stdout.strip()
    commit += "+dirty" if dirty and not os.environ.get("GITHUB_SHA") else ""
    built = time.strftime("%Y-%m-%dT%H:%M:%SZ", time.gmtime())
    count = override_count if override_count is not None else count_source_patches(sources)
    stamped = []
    for source in sources:
        text = source.read_text(encoding="utf-8")
        if 'internal const val buildCommit = "local"' in text:
            text = text.replace('internal const val buildCommit = "local"', f'internal const val buildCommit = "{commit}"')
            text = text.replace('internal const val buildTimestamp = "unknown"', f'internal const val buildTimestamp = "{built}"')
            text = text.replace("internal const val patchCount = 0", f"internal const val patchCount = {count}")
            target = stamp_dir / source.name
            target.write_text(text, encoding="utf-8")
            stamped.append(target)
        else:
            stamped.append(source)
    print(f"Build identity: {commit} at {built}, {count} patches", flush=True)
    return stamped


def build():
    # Morphe Manager draws CHANGELOG.md as sections; a malformed entry shows as one grey block.
    run(sys.executable, ROOT / "scripts/release_notes.py", "--check")
    check_benches()
    tools()
    runtime = compact_runtime()
    libs = BUILD / "libs"
    libs.mkdir(parents=True, exist_ok=True)
    # Compile-only bridge ABI stubs are on the classpath, never in the extension DEX.
    stubs = BUILD / "bridge-stubs.jar"
    kotlinc("-no-stdlib", "-no-reflect", "-cp", TOOLS / "morphe.jar",
        *sorted((ROOT / "extensions/voice/stubs").rglob("*.kt")), "-d", stubs)
    voice_dex = build_extension("voice", stubs, extra_cp=(TOOLS / "morphe.jar",))
    font_dex = build_extension("font", stubs)
    emoji_dex = build_extension("emoji", stubs)
    i18n_dex = build_extension("i18n", stubs)
    monet_dex = build_extension("monet", stubs)
    chat_dex = build_extension("chat", stubs)
    audio_dex = build_extension("audio", stubs)
    media_dex = build_extension("media", stubs)
    diag_dex = build_extension("diag", stubs)
    compress_dex = build_extension("compress", stubs)
    check_languages()
    check_module_map()
    check_runtime_registration()
    check_runtime_ids()
    check_contracts()
    check_switch_labels()
    check_keep_deleted()
    check_hook_audit()
    check_features_behaviour()
    check_new_features_behaviour()
    check_issue_regressions()
    check_early_modules_behaviour()
    check_typing_indicator_unlock()
    check_premium_gates()
    check_risk_tiers()
    classes = BUILD / "classes.jar"
    raw_sources = sorted((ROOT / "patches/src/main/kotlin/app").rglob("*.kt"))
    stamped_count = count_source_patches(raw_sources)
    app_sources = stamp_build_identity(raw_sources, override_count=stamped_count)
    kotlinc("-no-stdlib", "-no-reflect",
        "-jvm-target", "11", "-Xlambdas=class", "-cp", TOOLS / 'morphe.jar',
        *app_sources, "-d", classes)
    # Build-only patch list generator (uses Gson on desktop JVM, never packaged into .mpp / classes.dex).
    patch_list_gen = BUILD / "patch-list-gen.jar"
    kotlinc("-no-stdlib", "-no-reflect",
        "-jvm-target", "11", "-Xlambdas=class", "-cp", cp(classes, TOOLS / 'morphe.jar', TOOLS / 'gson.jar'),
        ROOT / "patches/src/main/kotlin/util/PatchListGenerator.kt", "-d", patch_list_gen)
    # Static privacy ABI checks and detached assembler fixtures, never the APK patching engine.
    privacy_tests = BUILD / "privacy-tests.jar"
    kotlinc("-no-stdlib", "-no-reflect", "-Xfriend-paths=" + str(classes),
        "-cp", cp(classes, TOOLS / 'morphe.jar'), ROOT / "tests/native/PrivacyTest.kt", "-d", privacy_tests)
    original_apk = os.environ.get("FIFIX_ORIGINAL_APK")
    run("java", "-Xmx384m", "-cp", cp(privacy_tests, classes, TOOLS / 'morphe.jar'),
        "app.fifix.patches.PrivacyTestKt", *([original_apk, str(BUILD / "privacy-fixtures")] if original_apk else []))
    dex = BUILD / "dex"
    dex.mkdir(exist_ok=True)
    for stale in dex.glob("classes*.dex"):
        stale.unlink()
    run("java", "-Xmx384m", "-cp", TOOLS / "r8.jar", "com.android.tools.r8.D8",
        "--release", "--min-api", "26", "--classpath", TOOLS / "morphe.jar",
        "--output", dex, classes)
    # Same JVM classes + classes.dex layout and manifest keys as the official plugin.
    manifest = "\r\n".join([
        "Manifest-Version: 1.0", "Name: Fifix",
        "Description: Extra features and privacy options for Discord on Android.",
        f"Version: {VERSION}", "Patcher-Version: 1.15.0",
        "Source: https://github.com/fyfixCOM/fifix",
        "Website: https://github.com/fyfixCOM/fifix",
        "Author: fyfixCOM", "License: GPL-3.0", "", "",
    ])
    bundle = libs / ASSET_NAME
    # Normalize ZIP timestamps, order and modes so identical inputs produce identical bundles.
    with zipfile.ZipFile(bundle, "w", zipfile.ZIP_DEFLATED) as out:
        def add(name, content):
            entry_name = name.as_posix() if isinstance(name, Path) else str(name).replace("\\", "/")
            entry = zipfile.ZipInfo(entry_name, date_time=(1980, 1, 1, 0, 0, 0))
            entry.compress_type = zipfile.ZIP_DEFLATED
            entry.create_system = 3
            entry.external_attr = 0o100644 << 16
            out.writestr(entry, content)

        add("META-INF/MANIFEST.MF", manifest)
        with zipfile.ZipFile(classes) as compiled:
            for name in sorted(compiled.namelist()):
                if name != "META-INF/MANIFEST.MF":
                    add(name, compiled.read(name))
        for path in sorted((ROOT / "patches/src/main/resources").rglob("*")):
            if path.is_file():
                content = runtime.read_bytes() if path.name == "bootstrap.js" else path.read_bytes()
                add(path.relative_to(ROOT / "patches/src/main/resources"), content)
        add("extensions/voice.mpe", (voice_dex / "classes.dex").read_bytes())
        add("extensions/font.mpe", (font_dex / "classes.dex").read_bytes())
        add("extensions/emoji.mpe", (emoji_dex / "classes.dex").read_bytes())
        add("extensions/i18n.mpe", (i18n_dex / "classes.dex").read_bytes())
        add("extensions/monet.mpe", (monet_dex / "classes.dex").read_bytes())
        add("extensions/chat.mpe", (chat_dex / "classes.dex").read_bytes())
        add("extensions/audio.mpe", (audio_dex / "classes.dex").read_bytes())
        add("extensions/media.mpe", (media_dex / "classes.dex").read_bytes())
        add("extensions/diag.mpe", (diag_dex / "classes.dex").read_bytes())
        add("extensions/compress.mpe", (compress_dex / "classes.dex").read_bytes())
        for path in sorted(dex.glob("classes*.dex")):
            add(path.name, path.read_bytes())
    check_mpp_dex_linkage(bundle)
    run("java", "-Xmx256m", "-cp", cp(patch_list_gen, bundle, TOOLS / 'morphe.jar', TOOLS / 'gson.jar'),
        "util.PatchListGeneratorKt", bundle, cwd=ROOT / "patches")
    generated_count = len(json.loads((ROOT / "patches-list.json").read_text(encoding="utf-8"))["patches"])
    if generated_count != stamped_count:
        raise SystemExit(f"Build identity patch count mismatch: stamped {stamped_count}, generated {generated_count}")
    generate_patches_markdown()
    run("node", ROOT / "tests/badge_engine.cjs", cwd=ROOT)
    sign_bundle_artifact(bundle)
    release_metadata()
    check_branding()
    check_removed_features()
    checksum = libs / "SHA256SUMS"
    checksum.write_text(f"{digest(bundle)}  {bundle.name}\n", encoding="utf-8")
    print(f"Bundle: {bundle.relative_to(ROOT)}", flush=True)


def sign_bundle_artifact(bundle: Path):
    """Sign the built .mpp with MorpheSig1 and refuse to hand out a bundle Morphe Manager will reject.

    Morphe Manager trusts the first public key it sees for a bundle id and then only updates to a build whose
    signature matches that key: an unsigned build shows "Rilis terbaru tidak ditandatangani" and the update is
    refused. The key lived in ~/.fifix-signing, outside the repository, so a sandbox reset lost it and shipped a
    release that nobody could install. Two things keep that from happening again: the key is also kept in
    signing/ (gitignored, see signing/README.md), and a missing key fails the build unless someone explicitly
    asks for an unsigned bundle with FIFIX_ALLOW_UNSIGNED=1.
    """
    sys.path.insert(0, str(ROOT / "scripts"))
    import sign_bundle

    pub_file = ROOT / "morphe-signing.pub"
    expected_pub = pub_file.read_text(encoding="utf-8").strip() if pub_file.is_file() else None
    priv_key = sign_bundle.resolve_private_key()
    require_sig = os.environ.get("FIFIX_REQUIRE_SIGNATURE") == "1"
    allow_unsigned = os.environ.get("FIFIX_ALLOW_UNSIGNED") == "1"
    if priv_key:
        # A key that does not match the published public key signs a bundle Morphe rejects as "a new key" on every
        # phone that already trusted the old one: sign_mpp raises before anything is published.
        _, fp = sign_bundle.sign_mpp(bundle, priv_key, expected_pub_b64=expected_pub)
        print(f"Signature: MorpheSig1 verified (fingerprint: {fp})", flush=True)
        return
    reason = ("no MORPHE_SIGNING_KEY, no signing/fifix-signing.key and no ~/.fifix-signing/fifix-signing.key"
              if expected_pub else "morphe-signing.pub is missing, so there is no key to sign with")
    if require_sig or not allow_unsigned:
        raise SystemExit(
            f"Bundle is unsigned: {reason}.\n"
            f"Morphe Manager refuses an unsigned update once it trusted a key (morphe-signing.pub: "
            f"{expected_pub or 'absent'}).\n"
            f"Restore the key (see signing/README.md) or set FIFIX_ALLOW_UNSIGNED=1 for a local test build that "
            f"will not be published.")
    print(f"Signature: UNSIGNED on purpose (FIFIX_ALLOW_UNSIGNED=1): {reason}", flush=True)


def generate_patches_markdown():
    """Generate PATCHES.md from patches-list.json for GitHub browsing and community directory review."""
    plist = json.loads((ROOT / "patches-list.json").read_text(encoding="utf-8"))
    patches = plist.get("patches", [])
    version = plist.get("version", VERSION)
    lines = [
        f"# Fifix Patches (`v{version}`)",
        "",
        f"Total patches: **{len(patches)}** — target app: `com.discord` (Discord Android `355.10`).",
        "",
        "> Risk legend: **Safe** (local UI/QoL/privacy), **Client-Only** (visible only on your device or local unlock), **Account Risk** (spoofs client state or touches sensitive API actions; pre-ticked in Morphe, and gated by an in-app confirmation).",
        "",
        "> Default column: every patch is pre-ticked in Morphe. Inside Discord, **Settings → Fifix** still starts with every feature switched off.",
        "",
        "| Patch | Risk | Default | Description |",
        "| --- | --- | --- | --- |",
    ]
    for p in patches:
        name = str(p.get("name", "")).replace("|", "\\|")
        desc = str(p.get("description", "") or "").replace("|", "\\|").replace("\n", " ")
        default = "On" if p.get("use", True) else "Off"
        if desc.startswith("Account risk:"):
            risk = "Account Risk"
        elif desc.startswith("Client-only:"):
            risk = "Client-Only"
        else:
            risk = "Safe"
        lines.append(f"| `{name}` | {risk} | {default} | {desc} |")
    lines.append("")
    (ROOT / "PATCHES.md").write_text("\n".join(lines), encoding="utf-8")
    print(f"Generated PATCHES.md ({len(patches)} patches)", flush=True)


def check_mpp_dex_linkage(bundle: Path):
    """Fail the build if classes.dex inside .mpp references any class absent from Morphe + Android."""
    import struct

    def jar_classes(jar_path: Path):
        out = set()
        with zipfile.ZipFile(jar_path) as z:
            for name in z.namelist():
                if name.endswith(".class"):
                    out.add("L" + name[:-6] + ";")
        return out

    available = jar_classes(TOOLS / "morphe.jar") | jar_classes(TOOLS / "android.jar")
    with zipfile.ZipFile(bundle) as z:
        dex_bytes = z.read("classes.dex")

    def uleb(pos):
        res, shift = 0, 0
        while True:
            b = dex_bytes[pos]
            pos += 1
            res |= (b & 0x7F) << shift
            if not (b & 0x80):
                return res, pos
            shift += 7

    str_sz, str_off = struct.unpack_from("<II", dex_bytes, 56)
    typ_sz, typ_off = struct.unpack_from("<II", dex_bytes, 64)
    cls_sz, cls_off = struct.unpack_from("<II", dex_bytes, 96)
    strings = []
    for i in range(str_sz):
        off = struct.unpack_from("<I", dex_bytes, str_off + i * 4)[0]
        _, p = uleb(off)
        end = dex_bytes.find(0, p)
        strings.append(dex_bytes[p:end].decode("utf-8", errors="replace"))
    types = [strings[struct.unpack_from("<I", dex_bytes, typ_off + i * 4)[0]] for i in range(typ_sz)]
    defined = {types[struct.unpack_from("<I", dex_bytes, cls_off + i * 32)[0]] for i in range(cls_sz)}
    missing = []
    for t in sorted(set(types)):
        base = t.lstrip("[")
        if not base.startswith("L") or base.startswith("Ldalvik/annotation/"):
            continue
        if base not in defined and base not in available:
            missing.append(base)
    if missing:
        raise SystemExit("MPP classes.dex linkage check failed (unresolved Android/Morphe types):\n  " + "\n  ".join(missing))
    print(f"MPP DEX linkage: clean ({len(defined)} classes, 0 unresolved types)", flush=True)


# Text face shortcuts was its own feature until 0.1.2: a switch, a settings row, a search entry, an icon, a label in
# every language, and its own table of faces. It was removed because Text macros already expands the same commands, and
# /shrug itself still works through that table. A removal that half happens is the trap - a leftover row promises a
# switch that no longer exists, a leftover table entry never runs again - so every file that could hold one is read
# here, and a hit fails the build with its line number. The one place /shrug belongs, Text macros' built-in table, is
# named, not guessed.
REMOVED_FEATURES = {
    "slashFaces": "Text face shortcuts",
}
REMOVED_FEATURE_ALLOWED = {"/shrug"}  # Text macros expands it too; the string is allowed to survive there


def check_removed_features():
    problems = []
    for path in sorted(ROOT.rglob("*")):
        rel = path.relative_to(ROOT)
        if not path.is_file() or rel.parts[0] in {".git", "work", "build"} or "patches/build" in str(rel):
            continue
        if path.suffix not in {".js", ".cjs", ".kt", ".json", ".md", ".py", ".yml"}:
            continue
        if rel.name in {"build.py", "CHANGELOG.md"}:
            continue
        text = path.read_text(encoding="utf-8", errors="ignore")
        for key in REMOVED_FEATURES:
            if key in text:
                line = text[:text.index(key)].count("\n") + 1
                problems.append(f"{rel}:{line}: still mentions the removed feature {key}")
    if problems:
        raise SystemExit("removed features are still referenced:\n  " + "\n  ".join(problems))
    print("Removed features: " + ", ".join(f"{k} ({v})" for k, v in REMOVED_FEATURES.items()) + " go unreferenced", flush=True)


def check_branding():
    """Fail the build if any legacy upstream branding or URL slips into Fifix files."""
    import re
    legacy_names = [
        bytes.fromhex("4a617061746368").decode("ascii"),  # former product name
        bytes.fromhex("426574746572636f7264").decode("ascii"),  # earlier project name
        bytes.fromhex("4a41506f6663").decode("ascii"),  # former GitHub owner
    ]
    pattern = re.compile("|".join(re.escape(name) for name in legacy_names), re.I)
    roots = [
        ROOT / "patches/src",
        ROOT / "extensions",
        ROOT / "scripts",
        ROOT / "tests",
        ROOT / ".github",
        ROOT / "docs",
        ROOT / "README.md",
        ROOT / "CHANGELOG.md",
        ROOT / "patches-bundle.json",
        ROOT / "patches-list.json",
    ]
    hits = []
    for target in roots:
        files = [target] if target.is_file() else sorted(p for p in target.rglob("*") if p.is_file())
        for path in files:
            try:
                text = path.read_text(encoding="utf-8")
            except Exception:
                continue
            for lineno, line in enumerate(text.splitlines(), 1):
                if pattern.search(line):
                    hits.append(f"{path.relative_to(ROOT)}:{lineno}: {line.strip()[:100]}")
                    if len(hits) >= 15:
                        break
    if hits:
        raise SystemExit("Legacy branding check failed:\n  " + "\n  ".join(hits))
    print("Branding: clean (legacy names absent from product files; NOTICE retains provenance)", flush=True)


def icon_map_json():
    """352.17 icon module id -> the id this Discord build uses, for every stale icon the runtime names."""
    import gzip, re
    table = json.loads((ROOT / "data/modmap.json").read_text(encoding="utf-8"))
    exact = {int(k): int(v["to"]) for k, v in table.items()
             if v.get("confidence") == "exact" and v.get("what", "").endswith("Icon") and int(v["to"]) != int(k)}
    index_exports = {}
    indexes = sorted((ROOT / "data").glob("module_index_*.json.gz"))
    if indexes:
        with gzip.open(indexes[-1], "rt", encoding="utf-8") as fh:
            index_exports = json.load(fh).get("exports", {})
    source = (ROOT / "patches/src/main/resources/fifix/bootstrap.js").read_text(encoding="utf-8")
    used = set()
    stale = set()
    for mid_s, name in re.findall(r'\b(\d{2,5})\s*,\s*["\']([A-Z][A-Za-z0-9_]*Icon)["\']', source):
        mid = int(mid_s)
        used.add(mid)
        if not index_exports or name not in index_exports.get(mid_s, ()):
            stale.add(mid)
    for pattern in (r'\[(\d{2,5}), "', r'bcIcon\((\d{2,5}),', r'rowIcon\((\d{2,5}),', r'iconModule\((\d{2,5}),'):
        for mid_s in re.findall(pattern, source):
            mid = int(mid_s)
            if mid not in used:
                used.add(mid)
                stale.add(mid)
    # Also scan multiline / ternary bcIcon(...), rowIcon(...), and iconModule(...) calls so renumbered IDs cannot slip past.
    for m in re.finditer(r'\b(?:bcIcon|rowIcon|iconModule)\s*\(', source):
        start = m.end()
        depth, j = 1, start
        while j < len(source) and j - start < 400 and depth > 0:
            if source[j] == '(':
                depth += 1
            elif source[j] == ')':
                depth -= 1
            j += 1
        if depth != 0:
            continue
        body = source[start:j - 1]
        icon_names = re.findall(r'["\']([A-Z][A-Za-z0-9_]*Icon)["\']', body)
        if not icon_names:
            continue
        for mid_s in re.findall(r'\b(\d{3,5})\b', body):
            mid = int(mid_s)
            used.add(mid)
            ex = index_exports.get(mid_s, ())
            if not index_exports or not any(n in ex for n in icon_names):
                stale.add(mid)
    mapping = {old: new for old, new in sorted(exact.items()) if old in stale}
    print(f"Icon map: {len(mapping)} of {len(used)} named icon modules renumbered for this build", flush=True)
    return ",".join(f'"{old}":{new}' for old, new in mapping.items())


def check_module_map():
    """Report which module hooks still address a Discord id this port resolved as moved.

    Discord renumbers its Metro modules between releases (355.10 moved SettingRendererConfig 15865 -> 17062,
    createSettingsList 11240 -> 12408, SettingsList 16013 -> 17216, UserProfileBio 11192 -> 15481). A hook on a
    number that no longer exists still compiles, still patches, still passes VerifyApk and still boots: it just
    never runs. 0.1.2 shipped exactly that, and Settings had no Fifix entry at all.

    Those four are now correct. The rest of the moved ids are listed here, per hook, so how much of the runtime is
    addressed at stale numbers is measured instead of assumed. data/modmap.json is the port's own resolution table
    (352.17 id -> this build's id, and how sure it is); tests/module_map.cjs fails if it disagrees with the runtime.
    """
    import gzip, re
    runtime = ROOT / "patches/src/main/resources/fifix/bootstrap.js"
    source = runtime.read_text(encoding="utf-8")
    start = source.index("function activatePlugins(id, exports) {")
    end = source.index("const INSTRUMENT_HOOK_KEYS")
    block = source[start:end]
    dispatched = sorted({int(m) for m in re.findall(r"case (\d+):", block)})

    # The settings chain decides whether Fifix appears in Discord's settings at all: never allow it to go stale.
    REQUIRED = {17062: "SettingRendererConfig", 12408: "createSettingsList", 17216: "SettingsList"}
    for mid, name in REQUIRED.items():
        if mid not in dispatched:
            raise SystemExit(f"bootstrap.js must hook {name} at module {mid} for this Discord build")

    table = {}
    path = ROOT / "data/modmap.json"
    if path.is_file():
        table = {int(k): v for k, v in json.loads(path.read_text(encoding="utf-8")).items()}
    idx355_paths = {}
    idx355_file = ROOT / "data/module_index_355.10.json.gz"
    if idx355_file.is_file():
        idx355_paths = json.loads(gzip.open(idx355_file, "rt", encoding="utf-8").read()).get("paths", {})
    boot_paths = {int(m.group(1)): m.group(2)
                  for m in re.finditer(r"\(\s*(\d+),\s*'([^']+)'",
                                       (ROOT / "scripts/hbc/port_check.py").read_text(encoding="utf-8"))}

    def is_verified_355_collision(mid):
        row = table.get(mid)
        p355 = idx355_paths.get(str(mid))
        return bool(row and p355 and p355 != row.get("path") and boot_paths.get(mid) == p355)

    stale = [mid for mid in dispatched if mid in table and int(table[mid]["to"]) != mid
             and not is_verified_355_collision(mid)]
    fixed = [mid for mid in (15865, 11240, 16013, 11192) if mid not in dispatched]
    print(f"Module hooks: {len(dispatched)} dispatched, settings chain pinned, "
          f"{len(fixed)} renumbered ids updated, {len(stale)} still on a 352.17 number", flush=True)
    if stale:
        sure = sum(1 for mid in stale if table[mid].get("confidence") == "exact")
        print(f"  of those, {sure} have an exact path+export match in the port's resolution table "
              f"(data/modmap.json); porting them is the next release's work", flush=True)


def check_runtime_registration():
    """Run the runtime against a fake Metro: does any hook actually register anything?

    The whole release cycle before this could pass 65 tests, VerifyApk and the dalvik sweep while every single hook
    was silently deferred, because module 120 (RN's initializer) - the one that flips `environmentReady` - was not in
    the hooked-module list. This is the one test that asks "did anything happen?".
    """
    import subprocess
    for label, runtime in (("source", ROOT / "patches/src/main/resources/fifix/bootstrap.js"),
                           ("compacted", BUILD / "bootstrap.js")):
        env = dict(os.environ, FIFIX_BOOTSTRAP=str(runtime))
        result = subprocess.run(["node", str(ROOT / "tests/runtime_registration.cjs")], cwd=ROOT,
                                env=env, text=True, capture_output=True)
        if result.returncode != 0:
            raise SystemExit(label + " runtime: " + result.stdout + result.stderr)
        print(label + ": " + result.stdout.strip(), flush=True)


def check_runtime_ids():
    """Every module the runtime hooks must exist in this Discord build, and must not be an empty require shim.

    This is the failure that made every switch a no-op: `case 584:` (Flux), `case 589:` (colours), `case 10107:` (the
    message menu) and 39 more pointed at modules that 355.10 reduced to `module.exports = require(...)`. The patch
    applied, verification passed, the switch flipped, and nothing happened anywhere.
    """
    import subprocess
    result = subprocess.run([sys.executable, str(ROOT / "scripts/verify_runtime_ids.py")], cwd=ROOT,
                            text=True, capture_output=True)
    if result.returncode != 0:
        raise SystemExit(result.stdout + result.stderr)
    print(result.stdout.strip().splitlines()[-1], flush=True)


def check_contracts():
    """Patch Health's own contract table must be answerable on this build.

    0.1.0 shipped 411 pairs, 79 of them naming a module that only exists as a shim or a name the module does not
    export, so the phone showed "45 issue(s) found" for working features while a hook on an empty require shim counted
    as healthy. The table is what a user reads to decide whether a switch works; a pair that cannot pass is a lie.
    """
    import subprocess
    result = subprocess.run([sys.executable, str(ROOT / "scripts/audit_contracts.py")], cwd=ROOT,
                            text=True, capture_output=True)
    if result.returncode != 0:
        raise SystemExit(result.stdout + result.stderr)
    print(result.stdout.strip().splitlines()[0], flush=True)


def check_switch_labels():
    """No switch may declare the same `case N:` twice: the later block is dead code that looks alive.

    0.1.0's dispatcher had `case 5060`/`case 10081` twice, and the first block returned early, so every Nitro gate in
    the second one (Free Nitro, client themes, stream quality, soundboard) never ran with no error to show for it.
    """
    import subprocess
    result = subprocess.run([sys.executable, str(ROOT / "scripts/audit_switches.py")], cwd=ROOT,
                            text=True, capture_output=True)
    if result.returncode != 0:
        raise SystemExit(result.stdout + result.stderr)
    print(result.stdout.strip(), flush=True)


def check_keep_deleted():
    """Keep deleted messages, end to end: a deleted message must still be served by the store the chat reads from.

    The registration test proves a hook ran; this one proves a feature works. It plays Discord: Flux (504), the message
    store (6362), the file module (1149), a MESSAGE_DELETE, and then asks the store for the message.
    """
    import subprocess
    result = subprocess.run(["node", str(ROOT / "tests/keep_deleted.cjs")], cwd=ROOT,
                            text=True, capture_output=True)
    if result.returncode != 0:
        raise SystemExit(result.stdout + result.stderr)
    print(result.stdout.strip(), flush=True)


def check_hook_audit():
    """Every hook must name a module that exists in this build and an export that module really has.

    `hookExport(exports, "getMessages", ...)` on a module without getMessages is a no-op. 33 hooks were in that state
    (Permissions, shouldAnimateSticker, useFavoriteGIFsMobile, the entire removal-mode block), each one a switch that
    did nothing. scripts/audit_hooks.py asks the pristine bundle, one hook at a time.
    """
    import subprocess
    for script in ("scripts/audit_hooks.py", "scripts/audit_coverage.py"):
        result = subprocess.run([sys.executable, str(ROOT / script)], cwd=ROOT, text=True, capture_output=True)
        if result.returncode != 0:
            raise SystemExit(result.stdout + result.stderr)
        print(result.stdout.strip().splitlines()[0], flush=True)


def check_features_behaviour():
    """Call Discord's own code and check the switches changed what it does (six features, see the file)."""
    import subprocess
    result = subprocess.run(["node", str(ROOT / "tests/features_behaviour.cjs")], cwd=ROOT,
                            text=True, capture_output=True)
    if result.returncode != 0:
        raise SystemExit(result.stdout + result.stderr)
    print(result.stdout.strip(), flush=True)


def check_typing_indicator_unlock():
    """Custom typing indicator, checked by behaviour: the Nitro gate is relaxed and nothing changes while it is off."""
    import subprocess
    result = subprocess.run(["node", str(ROOT / "tests/typing_indicator_unlock.cjs")], cwd=ROOT,
                            text=True, capture_output=True)
    if result.returncode != 0:
        raise SystemExit(result.stdout + result.stderr)
    print(result.stdout.strip(), flush=True)


def check_premium_gates():
    """Every relaxed Nitro gate must answer yes for the signed-in user and no for anyone else.

    The gates here are Discord's own capability checks. A gate that says no for the viewer with the switch on is a
    feature that silently does nothing; a gate that says yes for another account is a capability Fifix must never
    claim. Both shapes of the first fault have shipped.
    """
    import subprocess
    result = subprocess.run(["node", str(ROOT / "tests/premium_gates.cjs")], cwd=ROOT,
                            text=True, capture_output=True)
    if result.returncode != 0:
        raise SystemExit(result.stdout + result.stderr)
    print(result.stdout.strip(), flush=True)


def check_early_modules_behaviour():
    """A selected module Discord imported before React Native was ready, checked by behaviour: it is hooked anyway."""
    import subprocess
    result = subprocess.run(["node", str(ROOT / "tests/early_modules_behaviour.cjs")], cwd=ROOT,
                            text=True, capture_output=True)
    if result.returncode != 0:
        raise SystemExit(result.stdout + result.stderr)
    print(result.stdout.strip(), flush=True)


def check_new_features_behaviour():
    """The round-13 features, checked by behaviour: redaction, hidden message, send guard, Save row, reminder, pronouns."""
    import subprocess
    result = subprocess.run(["node", str(ROOT / "tests/new_features_behaviour.cjs")], cwd=ROOT,
                            text=True, capture_output=True)
    if result.returncode != 0:
        raise SystemExit(result.stdout + result.stderr)
    print(result.stdout.strip(), flush=True)


def check_issue_regressions():
    """Regression suite for #5/#6/#7 and audit fixes (Flux isolation, Quests/Badges auth stop, defaults/backup, API 35+ FGS cap)."""
    import subprocess
    result = subprocess.run(["node", str(ROOT / "tests/issue_regressions.cjs")], cwd=ROOT,
                            text=True, capture_output=True)
    if result.returncode != 0:
        raise SystemExit(result.stdout + result.stderr)
    print(result.stdout.strip(), flush=True)


def check_risk_tiers():
    """Safe / Client-only / Account risk must mean the same in the runtime, the patch and patches-list.json."""
    import subprocess
    result = subprocess.run([sys.executable, str(ROOT / "scripts/audit_risk_tiers.py")], cwd=ROOT,
                            text=True, capture_output=True)
    if result.returncode != 0:
        raise SystemExit(result.stdout + result.stderr)
    print(result.stdout.splitlines()[0], flush=True)


def check_languages():
    """Every language file is valid JSON, non-empty, keeps {placeholders}, and meets CLDR plural categories."""
    import re
    sys.path.insert(0, str(ROOT / "scripts"))
    from i18n_review import FORMS
    folder = ROOT / "patches/src/main/resources/fifix/i18n"
    codes = [line.strip() for line in (folder / "index.txt").read_text().splitlines() if line.strip()]
    found = json.loads(subprocess.check_output(["node", ROOT / "scripts/i18n_strings.cjs"], cwd=ROOT, text=True, encoding="utf-8"))
    plurals = json.loads(subprocess.check_output(["node", ROOT / "scripts/i18n_plurals.cjs"], cwd=ROOT, text=True, encoding="utf-8"))
    same_counts = {}
    for code in codes:
        pack = json.loads((folder / f"{code}.json").read_text(encoding="utf-8"))
        strings = pack.get("strings")
        if pack.get("code") != code or not isinstance(strings, dict) or not strings:
            raise SystemExit(f"i18n/{code}.json: bad header")
        req_forms = set(FORMS.get(code, ("other",)))
        same = 0
        for english, value in strings.items():
            needed = set(re.findall(r"\{\w+\}", english))
            if isinstance(value, dict):
                missing_forms = sorted(req_forms - set(value.keys()))
                if missing_forms:
                    raise SystemExit(f"i18n/{code}.json: {english!r} missing CLDR plural forms {missing_forms}")
                texts = list(value.values())
            elif isinstance(value, str):
                if value == english:
                    same += 1
                    if english in plurals and english not in {"{n} dp", "{n} s", "{n} min", "{n}%"} and not (code == "fr" and english == "{n} minutes"):
                        raise SystemExit(f"i18n/{code}.json: plural key {english!r} is still untranslated English")
                texts = [value]
            else:
                raise SystemExit(f"i18n/{code}.json: {english!r} must be string or plural object")
            for text in texts:
                if not isinstance(text, str) or not text.strip():
                    raise SystemExit(f"i18n/{code}.json: {english!r} must not be empty")
                if " || " in text:
                    raise SystemExit(f"i18n/{code}.json: {english!r} leaked plural separator ' || '")
                if set(re.findall(r"\{\w+\}", text)) != needed:
                    raise SystemExit(f"i18n/{code}.json: {english!r} must keep {sorted(needed)}")
        # Every text Fifix passes through tr()/pl() ships translated, so a new row can't appear in English only.
        missing = [english for english in found if english not in strings]
        if missing:
            raise SystemExit(f"i18n/{code}.json: {len(missing)} untranslated, first: {missing[:5]}")
        same_counts[code] = same
    lo = min(same_counts.values())
    hi = max(same_counts.values())
    print(f"Languages: {len(codes)} (English-identical per locale: {lo}–{hi}, total {sum(same_counts.values())})", flush=True)
    high = [(c, n) for c, n in sorted(same_counts.items()) if n > 120]
    if high:
        print("  i18n note (>120 English-identical): " + ", ".join(f"{c}={n}" for c, n in high), flush=True)


def release_summary():
    """This version's CHANGELOG.md entry, without its heading, in Morphe's section format.

    Morphe Manager shows it when the CHANGELOG.md it fetched doesn't list the installed version yet,
    which happens to every new release while GitHub's raw file cache (5 minutes) and Manager's own
    (10 minutes) still hold the old file. A plain sentence there shows as one grey block.
    """
    sys.path.insert(0, str(ROOT / "scripts"))
    from release_notes import notes
    body = notes(VERSION).split("\n", 1)[1].strip()
    return body + "\n"


def check_metadata(metadata):
    """Reject a manifest Morphe Manager cannot read before it is ever published."""
    import re
    # 0.1.6 shipped as a v0.1.6 tag with a fifix-0.1.0.mpp asset, because gradle.properties had gone back to
    # 0.1.0 during the reset and nothing compared the three. One version, said the same way everywhere.
    props = dict(line.split("=", 1) for line in (ROOT / "gradle.properties").read_text(encoding="utf-8").splitlines()
                 if "=" in line and not line.strip().startswith("#"))
    props = {key.strip(): value.strip() for key, value in props.items()}
    revision = re.search(r'const revision = "([^"]*)"', (ROOT / "patches/src/main/resources/fifix/bootstrap.js")
                         .read_text(encoding="utf-8"))
    if not revision:
        raise SystemExit("bootstrap.js: the runtime revision line is gone")
    # The asset name carries the version: fifix-<version>.mpp.
    expected_asset = f"fifix-{VERSION}.mpp"
    said = {"gradle.properties version": props.get("version"), "bootstrap.js revision": revision.group(1),
            "manifest Version": VERSION, "download_url asset": metadata["download_url"].rsplit("/", 1)[-1],
            "releaseAsset": props.get("releaseAsset")}
    said = {where: value for where, value in said.items() if value != (expected_asset if where in ("download_url asset", "releaseAsset") else VERSION)}
    wrong = said
    if wrong:
        raise SystemExit("version disagrees with itself: " + ", ".join(f"{where} says {value!r}" for where, value in wrong.items())
                         + f"; every one of them has to be {VERSION!r}")
    if props.get("releaseTag") != f"v{VERSION}":
        raise SystemExit(f"gradle.properties: releaseTag is {props.get('releaseTag')!r}, expected 'v{VERSION}'")
    for key in ("created_at", "description", "download_url", "version"):
        if not isinstance(metadata.get(key), str) or not metadata[key]:
            raise SystemExit(f"patches-bundle.json: missing {key}")
    # Morphe Manager parses created_at as a kotlinx LocalDateTime: no UTC offset or "Z".
    if not re.fullmatch(r"\d{4}-\d{2}-\d{2}T\d{2}:\d{2}(:\d{2}(\.\d{1,9})?)?", metadata["created_at"]):
        raise SystemExit("patches-bundle.json: created_at must be a LocalDateTime without a UTC offset")
    if not metadata["download_url"].startswith("https://github.com/fyfixCOM/fifix/releases/download/"):
        raise SystemExit("patches-bundle.json: unexpected download_url")
    # The fallback release notes must split into Morphe's sections, like CHANGELOG.md does.
    if not re.search(r"^### \S", metadata["description"], re.M) or not re.search(r"^\* \*\*Discord", metadata["description"], re.M):
        raise SystemExit("patches-bundle.json: description must be the release's CHANGELOG.md sections")
    pub_file = ROOT / "morphe-signing.pub"
    if pub_file.is_file():
        expected_pub = pub_file.read_text(encoding="utf-8").strip()
        if metadata.get("public_key") != expected_pub:
            raise SystemExit("patches-bundle.json: public_key does not match morphe-signing.pub")
    check_readme_counts()


def check_readme_counts():
    """Fail if hardcoded patch or risk-tier counts in README.md drift from patches-list.json."""
    import re
    plist_file = ROOT / "patches-list.json"
    readme_file = ROOT / "README.md"
    if not plist_file.is_file() or not readme_file.is_file():
        return
    patches = json.loads(plist_file.read_text(encoding="utf-8")).get("patches", [])
    total = len(patches)
    safe = sum(
        1
        for p in patches
        if not str(p.get("description", "") or "").startswith(("Account risk:", "Client-only:"))
    )
    readme = readme_file.read_text(encoding="utf-8")
    checks = [
        (rf"{total} opt-in patches", f"headline count ({total} opt-in patches)"),
        (rf"all \*\*{total} patches\*\*", f"manifest count (all **{total} patches**)"),
        (rf"Safe \({safe}\)", f"risk summary (Safe ({safe}))"),
        (r"patches-list\.json", "patches-list.json link"),
    ]
    missing = [label for pattern, label in checks if not re.search(pattern, readme)]
    if missing:
        raise SystemExit(
            f"README.md patch/tier counts out of sync with patches-list.json ({total} total, {safe} safe): "
            + ", ".join(missing)
        )


def release_metadata():
    # An offset such as "+00:00" makes Morphe reject the whole remote source.
    created_at = datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%S")
    # Keep the published time for an already released version: Manager treats a new created_at as an update.
    existing = ROOT / "patches-bundle.json"
    if existing.exists():
        previous = json.loads(existing.read_text(encoding="utf-8"))
        if previous.get("version") == VERSION and previous.get("created_at"):
            created_at = previous["created_at"]
    pub_file = ROOT / "morphe-signing.pub"
    pub_key = pub_file.read_text(encoding="utf-8").strip() if pub_file.is_file() else ""
    metadata = {
        "created_at": created_at,
        "description": release_summary(),
        "download_url": f"https://github.com/fyfixCOM/fifix/releases/download/{RELEASE_TAG}/{ASSET_NAME}",
        "page_url": f"https://github.com/fyfixCOM/fifix/releases/tag/{RELEASE_TAG}",
        "public_key": pub_key,
        "signature_download_url": "",
        "version": VERSION,
    }
    check_metadata(metadata)
    (ROOT / "patches-bundle.json").write_text(json.dumps(metadata, indent=2) + "\n", encoding="utf-8")


if __name__ == "__main__":
    if "--metadata-only" in sys.argv:
        release_metadata()
    elif "--check-metadata" in sys.argv:
        check_metadata(json.loads((ROOT / "patches-bundle.json").read_text(encoding="utf-8")))
        print("patches-bundle.json is readable by Morphe Manager")
    else:
        build()
