#!/usr/bin/env node
// Compacts the Venus runtime (patches/src/main/resources/venus/bootstrap.js) into what ships in the bundle, on stdout:
//   node scripts/compact_runtime.cjs <terser.js> <acorn.js> <bootstrap.js>
// Terser prints it without comments or mangling and ASCII only; the large constant tables become JSON.parse, and the
// settings UI and the core are split off into lazily evaluated chunks so a cold start only compiles a small header.
// The Gradle build (:patches:compactRuntime) and tests/bench/hermes_bench.cjs both run it.
'use strict';
const fs = require('node:fs'), path = require('node:path'), vm = require('node:vm');
const [terserPath, acornPath, sourcePath] = process.argv.slice(2).map(p => path.resolve(p));
const acorn = require(acornPath);
const context = {};
vm.runInNewContext(fs.readFileSync(terserPath, 'utf8'), context);
const source = resolveModuleNames(fs.readFileSync(sourcePath, 'utf8').replace('/*__FEATURES__*/', '__VENUS_FEATURES__'));
context.Terser.minify(source, {compress:false, mangle:false,
    format:{comments:false, ascii_only:true}}).then(result => compactLazyChunks(lazyCoreRuntime(lazySettingsUi(jsonLiterals(result.code))))).then(code => {
    process.stdout.write(code.replace('__VENUS_FEATURES__', '/*__FEATURES__*/'));
});
// bootstrap.js names Metro modules M.<name>, from the table scripts/hbc/pin_build.py writes for the pinned build. Each
// becomes its number and the table goes, so what ships has plain IDs: switch cases stay constant and nothing is looked up.
function resolveModuleNames(source) {
    const table = /^( *)\/\/ Metro modules by name[^\n]*\n(?:\1\/\/[^\n]*\n)*\1const M = \{\n([\s\S]*?)\n\1\};\n/m.exec(source);
    if (!table) return source; // a bootstrap.js from before the table, compacted to compare against
    const ids = new Map([...table[2].matchAll(/^\s*([\w$]+): (\d+),$/gm)].map(m => [m[1], m[2]]));
    source = source.slice(0, table.index) + source.slice(table.index + table[0].length);
    const edits = [];
    const id = name => {
        if (!ids.has(name)) throw new Error('M.' + name + ' is not in the Metro module table');
        return ids.get(name);
    };
    const named = n => n && n.type === 'MemberExpression' && !n.computed && n.object.type === 'Identifier' && n.object.name === 'M';
    (function walk(node, parent, key) {
        if (!node || typeof node.type !== 'string') return;
        if (parent && parent.type === 'Property' && key === 'key' && parent.computed && named(node)) {
            edits.push([parent.start, source.indexOf(']', node.end) + 1, id(node.property.name)]);
            return;
        }
        if (named(node)) { edits.push([node.start, node.end, id(node.property.name)]); return; }
        if (node.type === 'Identifier' && node.name === 'M' && !(key === 'property' && !parent.computed) && !(key === 'key' && !parent.computed))
            throw new Error('M is used as something other than M.<name> at ' + node.start);
        for (const k of Object.keys(node)) {
            const v = node[k];
            if (Array.isArray(v)) v.forEach(c => walk(c, node, k));
            else if (v && typeof v.type === 'string') walk(v, node, k);
        }
    })(acorn.parse(source, {ecmaVersion: 'latest'}), null, null);
    for (const [start, end, text] of edits.sort((a, b) => b[0] - a[0])) source = source.slice(0, start) + text + source.slice(end);
    return source;
}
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
// left alone. HBC98 VM, real 350.8 bundle: boot plus loading every hooked module 1.04x faster (136 -> 131 ms p10, 80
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
// ASCII string literal ($core) evaluated once on the first target module activation (or __venusPatches call),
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
        '\nreturn{listImport:listImport,splitRealImport:splitRealImport,lengthConstants:lengthConstants,multiAccountConstants:multiAccountConstants,activateModule:activateModule,setSetting:setSetting,formatSize:formatSize,getSize:getSize};';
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
    eagerFooter += 'global.__venusPatches=Object.freeze({revision:revision,settings:settings,features:features,status:status,setSetting:function(k,v){return $core().setSetting(k,v)},formatSize:function(b){return $core().formatSize(b)},getSize:function(u){return $core().getSize(u)}});';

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
// even though load_calls.cjs shows only 5 functions run at startup. The Venus Settings pages, live previews,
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
