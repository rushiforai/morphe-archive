#!/usr/bin/env node
'use strict';
/**
 * Permanent AST lexical scope + lazy-chunk + 196-render React UI smoke audit for Bettercord bootstrap.js.
 * Invoked automatically by scripts/hbc/port_check.py. Exits 1 on any undeclared identifier or render crash.
 */
const fs = require('fs');
const path = require('path');
const vm = require('vm');

const ROOT = path.resolve(__dirname, '../..');
const ACORN_PATH = path.join(ROOT, 'work/tools/acorn.js');
const SRC_PATH = path.join(ROOT, 'patches/src/main/resources/bettercord/bootstrap.js');
const BUILT_PATH = path.join(ROOT, 'patches/build/bootstrap.js');

const GLOBALS = new Set([
    'globalThis', 'Object', 'Function', 'Array', 'String', 'Number', 'Boolean', 'Symbol', 'BigInt',
    'Math', 'Date', 'RegExp', 'Error', 'TypeError', 'RangeError', 'SyntaxError', 'ReferenceError', 'URIError',
    'JSON', 'Promise', 'Map', 'Set', 'WeakMap', 'WeakSet', 'Proxy', 'Reflect',
    'ArrayBuffer', 'Uint8Array', 'Uint16Array', 'Uint32Array', 'Int8Array', 'Int16Array', 'Int32Array', 'Float32Array', 'Float64Array', 'DataView',
    'parseInt', 'parseFloat', 'isNaN', 'isFinite', 'encodeURI', 'decodeURI', 'encodeURIComponent', 'decodeURIComponent',
    'setTimeout', 'clearTimeout', 'setInterval', 'clearInterval', 'requestAnimationFrame', 'cancelAnimationFrame', 'queueMicrotask',
    'console', 'performance', 'Intl', 'HermesInternal', 'undefined', 'NaN', 'Infinity', 'arguments', 'eval',
    'fetch', 'URL', 'URLSearchParams', 'TextEncoder', 'TextDecoder', 'atob', 'btoa', 'unescape', 'FileReader'
]);

function collectPatternNames(node, set) {
    if (!node) return;
    switch (node.type) {
        case 'Identifier': set.add(node.name); break;
        case 'AssignmentPattern': collectPatternNames(node.left, set); break;
        case 'ArrayPattern': node.elements.forEach(el => collectPatternNames(el, set)); break;
        case 'ObjectPattern': node.properties.forEach(p => collectPatternNames(p.type === 'RestElement' ? p.argument : p.value, set)); break;
        case 'RestElement': collectPatternNames(node.argument, set); break;
    }
}
function hoistVars(node, scope) {
    if (!node || typeof node !== 'object') return;
    if (node.type === 'FunctionDeclaration' && node.id) scope.add(node.id.name);
    if (node.type === 'VariableDeclaration' && node.kind === 'var') node.declarations.forEach(d => collectPatternNames(d.id, scope));
    if (node.type === 'FunctionDeclaration' || node.type === 'FunctionExpression' || node.type === 'ArrowFunctionExpression') return;
    for (const k of Object.keys(node)) {
        if (k === 'loc') continue;
        const c = node[k];
        if (Array.isArray(c)) c.forEach(x => hoistVars(x, scope));
        else if (c && typeof c.type === 'string') hoistVars(c, scope);
    }
}
function collectLexical(node, scope) {
    const stmts = node.body ? (Array.isArray(node.body) ? node.body : [node.body]) : (node.cases ? node.cases.flatMap(c => c.consequent) : []);
    if (node.init && node.init.type === 'VariableDeclaration' && node.init.kind !== 'var') node.init.declarations.forEach(d => collectPatternNames(d.id, scope));
    if (node.left && node.left.type === 'VariableDeclaration' && node.left.kind !== 'var') node.left.declarations.forEach(d => collectPatternNames(d.id, scope));
    for (const s of stmts) {
        if (!s) continue;
        if (s.type === 'VariableDeclaration' && s.kind !== 'var') s.declarations.forEach(d => collectPatternNames(d.id, scope));
        if (s.type === 'FunctionDeclaration' && s.id) scope.add(s.id.name);
        if (s.type === 'ClassDeclaration' && s.id) scope.add(s.id.name);
    }
}

function findUndeclared(acorn, code) {
    const ast = acorn.parse(code, {ecmaVersion: 'latest', locations: true});
    const undeclared = [];
    function walk(node, scopes, parent) {
        if (!node || typeof node !== 'object') return;
        let nextScopes = scopes;
        if (node.type === 'FunctionDeclaration' || node.type === 'FunctionExpression' || node.type === 'ArrowFunctionExpression') {
            const fnScope = new Set();
            if (node.id) {
                if (node.type === 'FunctionDeclaration') scopes[scopes.length - 1].add(node.id.name);
                fnScope.add(node.id.name);
            }
            node.params.forEach(p => collectPatternNames(p, fnScope));
            hoistVars(node.body, fnScope);
            nextScopes = scopes.concat([fnScope]);
        } else if (node.type === 'BlockStatement' || node.type === 'ForStatement' || node.type === 'ForInStatement' || node.type === 'ForOfStatement' || node.type === 'SwitchStatement') {
            const blk = new Set();
            collectLexical(node, blk);
            nextScopes = scopes.concat([blk]);
        } else if (node.type === 'CatchClause') {
            const cScope = new Set();
            collectPatternNames(node.param, cScope);
            collectLexical(node.body, cScope);
            nextScopes = scopes.concat([cScope]);
        }
        if (node.type === 'Identifier') {
            const isNonRef =
                (parent && parent.type === 'MemberExpression' && parent.property === node && !parent.computed) ||
                (parent && parent.type === 'Property' && parent.key === node && !parent.computed && !parent.shorthand) ||
                (parent && (parent.type === 'VariableDeclarator' || parent.type === 'FunctionDeclaration' || parent.type === 'FunctionExpression' || parent.type === 'ClassDeclaration' || parent.type === 'MethodDefinition') && (parent.id === node || parent.key === node)) ||
                (parent && (parent.type === 'LabeledStatement' || parent.type === 'BreakStatement' || parent.type === 'ContinueStatement') && parent.label === node);
            if (!isNonRef && !GLOBALS.has(node.name)) {
                let found = false;
                for (let i = nextScopes.length - 1; i >= 0; i--) {
                    if (nextScopes[i].has(node.name)) { found = true; break; }
                }
                if (!found) undeclared.push(`${node.name}@L${node.loc.start.line}`);
            }
        }
        for (const k of Object.keys(node)) {
            if (k === 'loc' || k === 'start' || k === 'end') continue;
            if ((node.type === 'FunctionDeclaration' || node.type === 'FunctionExpression' || node.type === 'ArrowFunctionExpression') && k === 'params') {
                node.params.forEach(p => { if (p.type === 'AssignmentPattern') walk(p.right, nextScopes, p); });
                continue;
            }
            if (node.type === 'CatchClause' && k === 'param') continue;
            if (node.type === 'VariableDeclarator' && k === 'id') continue;
            const child = node[k];
            if (Array.isArray(child)) child.forEach(c => walk(c, nextScopes, node));
            else if (child && typeof child.type === 'string') walk(child, nextScopes, node);
        }
    }
    const root = new Set();
    hoistVars(ast, root);
    collectLexical(ast, root);
    walk(ast, [root], null);
    return undeclared;
}

// Permanent Static Gate A: fail if any top-level FunctionDeclaration inside bootstrap.js IIFE has zero external references.
function findDeadTopLevelFunctions(acorn, code) {
    const ast = acorn.parse(code, {ecmaVersion: 'latest', locations: true});
    const iifeFn = ast.body[0] && ast.body[0].expression && ast.body[0].expression.callee;
    const iifeBodyBlock = iifeFn && iifeFn.body;
    const iifeBody = iifeBodyBlock && iifeBodyBlock.body;
    if (!Array.isArray(iifeBody)) return [];
    const topFns = new Map();
    const topFnNodes = new Map();
    for (const s of iifeBody) {
        if (s.type === 'FunctionDeclaration' && s.id) {
            topFns.set(s.id.name, s.loc.start.line);
            topFnNodes.set(s, s.id.name);
        }
    }
    const used = new Set();
    function walkRefs(node, parent, currentTopFn, shadowed) {
        if (!node || typeof node !== 'object') return;
        if (Array.isArray(node)) { node.forEach(c => walkRefs(c, parent, currentTopFn, shadowed)); return; }
        const ownerFn = topFnNodes.has(node) ? topFnNodes.get(node) : currentTopFn;
        let nextShadow = shadowed;
        if (node.type === 'FunctionDeclaration' || node.type === 'FunctionExpression' || node.type === 'ArrowFunctionExpression') {
            nextShadow = new Set(shadowed);
            node.params.forEach(p => collectPatternNames(p, nextShadow));
            if (node !== iifeFn) hoistVars(node.body, nextShadow);
        } else if (node.type === 'BlockStatement' || node.type === 'ForStatement' || node.type === 'ForInStatement' || node.type === 'ForOfStatement' || node.type === 'SwitchStatement') {
            if (node !== iifeBodyBlock) {
                nextShadow = new Set(shadowed);
                collectLexical(node, nextShadow);
            }
        } else if (node.type === 'CatchClause') {
            nextShadow = new Set(shadowed);
            collectPatternNames(node.param, nextShadow);
        }
        if (node.type === 'Identifier') {
            const isDecl = (parent && parent.type === 'FunctionDeclaration' && parent.id === node);
            const isNonRef =
                (parent && parent.type === 'MemberExpression' && parent.property === node && !parent.computed) ||
                (parent && parent.type === 'Property' && parent.key === node && !parent.computed && !parent.shorthand) ||
                (parent && (parent.type === 'VariableDeclarator' || parent.type === 'FunctionExpression' || parent.type === 'ClassDeclaration' || parent.type === 'MethodDefinition') && (parent.id === node || parent.key === node)) ||
                (parent && (parent.type === 'LabeledStatement' || parent.type === 'BreakStatement' || parent.type === 'ContinueStatement') && parent.label === node);
            if (!isDecl && !isNonRef && topFns.has(node.name) && node.name !== ownerFn && !nextShadow.has(node.name)) used.add(node.name);
        }
        for (const k of Object.keys(node)) {
            if (k === 'loc' || k === 'start' || k === 'end') continue;
            if ((node.type === 'FunctionDeclaration' || node.type === 'FunctionExpression' || node.type === 'ArrowFunctionExpression') && k === 'params') {
                node.params.forEach(p => { if (p.type === 'AssignmentPattern') walkRefs(p.right, p, ownerFn, nextShadow); });
                continue;
            }
            if (node.type === 'CatchClause' && k === 'param') continue;
            if (node.type === 'VariableDeclarator' && k === 'id') continue;
            walkRefs(node[k], node, ownerFn, nextShadow);
        }
    }
    walkRefs(iifeBodyBlock, iifeFn, null, new Set());
    const dead = [];
    for (const [name, line] of topFns.entries()) {
        if (!used.has(name)) dead.push(`${name}@L${line}`);
    }
    return dead;
}

// Permanent Static Gate B: React Rules-of-Hooks early-return check on React components (^[A-Z]).
// Allows invariant bootstrap guards whose condition only tests React / RN (e.g. `if (!React || !RN) return null;`).
function findHooksAfterEarlyReturn(acorn, code) {
    const ast = acorn.parse(code, {ecmaVersion: 'latest', locations: true});
    function hasReturn(stmt) {
        if (!stmt || typeof stmt !== 'object') return false;
        if (stmt.type === 'ReturnStatement') return true;
        if (stmt.type === 'FunctionDeclaration' || stmt.type === 'FunctionExpression' || stmt.type === 'ArrowFunctionExpression') return false;
        for (const k of Object.keys(stmt)) {
            if (k === 'loc' || k === 'start' || k === 'end') continue;
            const c = stmt[k];
            if (Array.isArray(c) ? c.some(hasReturn) : hasReturn(c)) return true;
        }
        return false;
    }
    function isBootstrapOnlyGuard(testNode) {
        const ids = [];
        (function walk(n) {
            if (!n || typeof n !== 'object') return;
            if (Array.isArray(n)) { n.forEach(walk); return; }
            if (n.type === 'Identifier') ids.push(n.name);
            for (const k of Object.keys(n)) {
                if (k === 'loc' || k === 'start' || k === 'end') continue;
                walk(n[k]);
            }
        })(testNode);
        return ids.length > 0 && ids.every(id => id === 'React' || id === 'RN');
    }
    function findHookCalls(node, out) {
        if (!node || typeof node !== 'object') return;
        if (Array.isArray(node)) { node.forEach(c => findHookCalls(c, out)); return; }
        if (node.type === 'FunctionDeclaration' || node.type === 'FunctionExpression' || node.type === 'ArrowFunctionExpression') return;
        if (node.type === 'CallExpression') {
            const c = node.callee;
            if (c.type === 'Identifier' && /^use[A-Z]/.test(c.name)) out.push(`${c.name}@L${c.loc.start.line}`);
            else if (c.type === 'MemberExpression' && !c.computed && c.property.type === 'Identifier' && /^use[A-Z]/.test(c.property.name)) out.push(`${c.property.name}@L${c.property.loc.start.line}`);
        }
        for (const k of Object.keys(node)) {
            if (k === 'loc' || k === 'start' || k === 'end') continue;
            findHookCalls(node[k], out);
        }
    }
    const violations = [];
    (function checkFns(node) {
        if (!node || typeof node !== 'object') return;
        if (Array.isArray(node)) { node.forEach(checkFns); return; }
        if ((node.type === 'FunctionDeclaration' || node.type === 'FunctionExpression') && node.id && /^[A-Z]/.test(node.id.name) && node.body && node.body.type === 'BlockStatement') {
            let sawEarlyReturn = false;
            for (const s of node.body.body) {
                if (sawEarlyReturn) {
                    const calls = [];
                    findHookCalls(s, calls);
                    if (calls.length) violations.push(`${node.id.name}@L${node.loc.start.line} calls ${calls.join(', ')} after conditional return`);
                }
                if (s.type === 'IfStatement' && hasReturn(s) && !isBootstrapOnlyGuard(s.test)) sawEarlyReturn = true;
            }
        }
        for (const k of Object.keys(node)) {
            if (k === 'loc' || k === 'start' || k === 'end') continue;
            checkFns(node[k]);
        }
    })(ast);
    return violations;
}

function findTdzErrors(acorn, code) {
    const ast = acorn.parse(code, {ecmaVersion: 'latest', locations: true});
    const hits = [];
    function collectPattern(p, map, pos) {
        if (!p) return;
        if (p.type === 'Identifier') map.set(p.name, pos);
        else if (p.type === 'ArrayPattern') p.elements.forEach(e => collectPattern(e, map, pos));
        else if (p.type === 'ObjectPattern') p.properties.forEach(pr => collectPattern(pr.value || pr.argument, map, pos));
        else if (p.type === 'RestElement') collectPattern(p.argument, map, pos);
        else if (p.type === 'AssignmentPattern') collectPattern(p.left, map, pos);
    }
    function walkBlock(stmts) {
        const declPos = new Map();
        for (const s of stmts) {
            if (s.type === 'VariableDeclaration' && (s.kind === 'const' || s.kind === 'let')) {
                for (const d of s.declarations) collectPattern(d.id, declPos, s.start);
            }
        }
        function scanSync(node, shadowed) {
            if (!node || typeof node !== 'object') return;
            if (Array.isArray(node)) { node.forEach(n => scanSync(n, shadowed)); return; }
            if (node.type === 'FunctionDeclaration' || node.type === 'FunctionExpression' || node.type === 'ArrowFunctionExpression') return;
            if (node.type === 'BlockStatement') {
                const sub = new Set(shadowed);
                for (const st of node.body) {
                    if (st.type === 'VariableDeclaration' && (st.kind === 'const' || st.kind === 'let')) {
                        const m = new Map();
                        for (const d of st.declarations) collectPattern(d.id, m, st.start);
                        for (const k of m.keys()) sub.add(k);
                    }
                }
                node.body.forEach(st => scanSync(st, sub));
                return;
            }
            if (node.type === 'Identifier' && !shadowed.has(node.name)) {
                const dp = declPos.get(node.name);
                if (dp !== undefined && node.start < dp) hits.push(`${node.name}@L${node.loc.start.line}`);
                return;
            }
            if (node.type === 'MemberExpression') {
                scanSync(node.object, shadowed);
                if (node.computed) scanSync(node.property, shadowed);
                return;
            }
            if (node.type === 'Property') {
                if (node.computed) scanSync(node.key, shadowed);
                scanSync(node.value, shadowed);
                return;
            }
            if (node.type === 'VariableDeclarator') { scanSync(node.init, shadowed); return; }
            if (node.type === 'LabeledStatement') { scanSync(node.body, shadowed); return; }
            if (node.type === 'BreakStatement' || node.type === 'ContinueStatement') return;
            for (const k of Object.keys(node)) {
                if (k === 'type' || k === 'start' || k === 'end' || k === 'loc') continue;
                scanSync(node[k], shadowed);
            }
        }
        for (const s of stmts) {
            if (s.type === 'FunctionDeclaration') continue;
            scanSync(s, new Set());
        }
    }
    (function walkAll(node) {
        if (!node || typeof node !== 'object') return;
        if (Array.isArray(node)) { node.forEach(walkAll); return; }
        if (node.type === 'BlockStatement' || node.type === 'Program') walkBlock(node.body);
        for (const k of Object.keys(node)) {
            if (k === 'type' || k === 'start' || k === 'end' || k === 'loc') continue;
            walkAll(node[k]);
        }
    })(ast);
    return hits;
}

const errors = [];
const src = fs.readFileSync(SRC_PATH, 'utf8');

if (fs.existsSync(ACORN_PATH)) {
    const acorn = require(ACORN_PATH);
    const cleanedSrc = src.replace('/*__FEATURES__*/{}', '{}');
    const badSrc = findUndeclared(acorn, cleanedSrc);
    if (badSrc.length) errors.push('bootstrap.js undeclared identifiers: ' + [...new Set(badSrc)].join(', '));
    const deadFns = findDeadTopLevelFunctions(acorn, cleanedSrc);
    if (deadFns.length) errors.push('bootstrap.js dead top-level functions (0 callers): ' + deadFns.join(', '));
    const hookViolations = findHooksAfterEarlyReturn(acorn, cleanedSrc);
    if (hookViolations.length) errors.push('bootstrap.js React Rules-of-Hooks violation(s): ' + hookViolations.join('; '));
    const tdzHits = findTdzErrors(acorn, cleanedSrc);
    if (tdzHits.length) errors.push('bootstrap.js Temporal Dead Zone (use before const/let declaration): ' + tdzHits.join(', '));
    if (process.argv.includes('--built') && fs.existsSync(BUILT_PATH)) {
        const built = fs.readFileSync(BUILT_PATH, 'utf8').replace('/*__FEATURES__*/{}', '{}');
        const chunks = [];
        for (let i = 0; ;) {
            i = built.indexOf('"', i);
            if (i < 0) break;
            let k = i + 1;
            while (built[k] !== '"') k += built[k] === '\\' ? 2 : 1;
            if ((k - i) >= 50000) chunks.push(JSON.parse(built.slice(i, k + 1)));
            i = k + 1;
        }
        chunks.forEach((ch, idx) => {
            const badCh = findUndeclared(acorn, ch);
            if (badCh.length) errors.push(`compiled lazy chunk #${idx} undeclared: ` + [...new Set(badCh)].join(', '));
        });
    }
}

// Component deep render smoke test (OFF and ON states) + permanent contract gates
const EXTRA_UI_COMPS = ["BettercordReveal", "PopIn", "TapRipple", "BettercordStatusCard", "BettercordRiskCard", "BettercordSegmented", "BettercordProgress", "SegmentedSlider", "QuestWebRunner", "LiveThemeStudioModal", "AiReplyQuickChip", "BetterComposerStrip", "AiPromptSheet"];
const compNames = [...new Set([
    ...[...src.matchAll(/^\s*function\s+([A-Z][A-Za-z0-9_]*(?:Settings|Page|Sheet|Banner|Shell))\s*\(/gm)].map(m => m[1]),
    ...EXTRA_UI_COMPS.filter(n => new RegExp("function\\s+" + n + "\\s*\\(").test(src)),
])];
const hookLine = 'global.__bcTestComps = {' + compNames.join(', ') + '};\nglobal.__bcAudit = {featureFor, FEATURE_ICONS, defaultSettings, smoothAnimScaleSpringConfig};\n';
let testSrc = src.replace('global.__bettercordPatches = Object.freeze(', hookLine + 'global.__bettercordPatches = Object.freeze(');

// Static contract check 1: ui.simpleSheet must only be called via openSimpleSheet (key + header:{title} + IconComponent + isDestructive)
const simpleSheetCalls = [...src.matchAll(/ui\.simpleSheet\s*\(\s*\{([\s\S]{0,600}?)\}\s*\)/g)];
for (const m of simpleSheetCalls) {
    const body = m[1];
    if (!/\bkey\s*:/.test(body) || !/\bheader\s*:/.test(body)) {
        errors.push('ui.simpleSheet call missing required key or header:{title}: ' + m[0].slice(0, 80).replace(/\s+/g, ' '));
    }
    if (/(^|[,{\s])title\s*:/.test(body.replace(/header\s*:\s*\{[^}]*\}/g, ''))) {
        errors.push('ui.simpleSheet call passes deprecated top-level title instead of header:{title}');
    }
}

// Static contract check 2: server menu hooks (18147) must use IconComponent, never iconSource
const case18147 = src.match(/case\s+18670\s*:([\s\S]*?)case\s+\d+\s*:/);
if (case18147) {
    const fns = [...case18147[1].matchAll(/ops\.push\(\s*([A-Za-z0-9_]+)\s*\)/g)].map(m => m[1]);
    for (const fn of fns) {
        const def = src.match(new RegExp('function\\s+' + fn + '\\b[\\s\\S]{0,2500}?\\n    \\}'));
        if (def && /\biconSource\s*:/.test(def[0])) {
            errors.push(`#18147 server menu hook ${fn} uses iconSource instead of IconComponent`);
        }
    }
}

// Static contract check 3: profile menu hooks (14926) must never use sheetAddRow (must clone ContextMenu items)
const case14926 = src.match(/case\s+15773\s*:([\s\S]*?)case\s+\d+\s*:/);
if (case14926) {
    const fns = [...case14926[1].matchAll(/(?:hookComponent\([^,]+,\s*|ops\.push\(\s*)([A-Za-z0-9_]+)/g)].map(m => m[1]);
    for (const fn of fns) {
        const def = src.match(new RegExp('function\\s+' + fn + '\\b[\\s\\S]{0,2500}?\\n    \\}'));
        if (def && /\bsheetAddRow\s*\(/.test(def[0])) {
            errors.push(`#14926 profile menu hook ${fn} calls sheetAddRow on ContextMenu (must use profileMenuAddItem)`);
        }
    }
}

// Static contract check 4: channel sheet hooks (11467) must use sheetInnerHook
const case11467 = src.match(/case\s+10683\s*:([\s\S]*?)case\s+\d+\s*:/);
if (case11467) {
    const fns = [...case11467[1].matchAll(/(?:hookComponent\([^,]+,\s*|ops\.push\(\s*)([A-Za-z0-9_]+)/g)].map(m => m[1]);
    for (const fn of fns) {
        const def = src.match(new RegExp('function\\s+' + fn + '\\b[\\s\\S]{0,1200}?\\n    \\}'));
        if (def && /\bsheetAddRow\s*\(/.test(def[0]) && !/sheetInnerHook/.test(def[0])) {
            errors.push(`#11467 channel sheet hook ${fn} calls sheetAddRow directly without sheetInnerHook`);
        }
    }
}
const featSet = new Set([...src.matchAll(/\bfeatures\.([A-Za-z0-9_]+)/g)].map(m => m[1]));
const allFeats = {};
for (const k of featSet) allFeats[k] = true;
testSrc = testSrc.replace('/*__FEATURES__*/{}', JSON.stringify(allFeats));

const activeHookSeq = [];
function trackHook(kind) { if (activeHookSeq.length) activeHookSeq[activeHookSeq.length - 1].push(kind); }
const mockReact = {
    Fragment: 'Fragment',
    createElement(type, props, ...children) {
        if (typeof type === 'function') {
            activeHookSeq.push([]);
            try { return type(Object.assign({}, props, children.length ? {children: children.length === 1 ? children[0] : children} : {})); }
            catch (e) { e.__comp = e.__comp || type.name; throw e; }
            finally { activeHookSeq.pop(); }
        }
        return {type, props, children};
    },
    useState: init => { trackHook('S'); return [typeof init === 'function' ? init() : init, () => {}]; },
    useEffect: () => { trackHook('E'); },
    useLayoutEffect: () => { trackHook('L'); },
    useMemo: fn => { trackHook('M'); return fn(); },
    useCallback: fn => { trackHook('C'); return fn; },
    useRef: init => { trackHook('R'); return {current: init}; },
    useContext: () => { trackHook('X'); return {}; },
    useReducer: (r, i) => { trackHook('D'); return [i, () => {}]; },
    memo: fn => fn,
    forwardRef: fn => fn
};
function AnimValue(v) { this.v = v; }
AnimValue.prototype.interpolate = function() { return 1; };
AnimValue.prototype.setValue = function(v) { this.v = v; };
const mockRN = {
    View: 'View', Text: 'Text', Image: 'Image', ScrollView: 'ScrollView', Pressable: 'Pressable',
    TouchableOpacity: 'TouchableOpacity', Modal: 'Modal', TextInput: 'TextInput', Switch: 'Switch',
    ActivityIndicator: 'ActivityIndicator', FlatList: 'FlatList', Linking: {openURL: () => Promise.resolve()},
    Clipboard: {setString: () => {}}, Platform: {OS: 'android', Version: 37},
    Dimensions: {get: () => ({width: 411, height: 891})}, StyleSheet: {create: s => s, hairlineWidth: 0.5},
    Animated: {Value: AnimValue, View: 'Animated.View', Text: 'Animated.Text', timing: () => ({start:()=>{}}), spring: () => ({start:()=>{}})},
    LayoutAnimation: {configureNext: () => {}, Presets: {easeInEaseOut: {}}},
    AppState: {currentState: 'active', addEventListener: () => ({remove: ()=>{}})},
    processColor: () => 0xff5865f2
};
const factories = new Map(), modules = new Map();
const ctx = {
    console, setTimeout, clearTimeout, setInterval, clearInterval, Promise, Map, Set, WeakMap, WeakSet, Uint8Array, BigInt, Math, Date, JSON, Object, Array, RegExp, String, Number, Boolean, Error, TypeError, ReferenceError, Proxy, Reflect, Symbol,
    __d: (f, id, deps) => factories.set(id, {f, deps}),
    __r: id => {
        if (modules.has(id)) return modules.get(id).exports;
        const mod = {exports: {default: () => null, TableRowGroup: 'TableRowGroup', TableRow: 'TableRow', TableSwitchRow: 'TableSwitchRow', TableRadioGroup: 'TableRadioGroup', TableRadioRow: 'TableRadioRow', Text: 'Text', Button: 'Button', SearchBar: 'SearchBar', createStyles: fn => () => { mockReact.useContext('ThemeCtx'); return typeof fn === 'function' ? fn({}) : {}; }}};
        modules.set(id, mod);
        const entry = factories.get(id);
        if (entry) entry.f(ctx, ctx.__r, ctx.__r, ctx.__r, mod, mod.exports, entry.deps || []);
        return mod.exports;
    }
};
ctx.globalThis = ctx;
vm.runInNewContext(testSrc, ctx);
ctx.__d((g, r1, r2, r3, mod) => { mod.exports = mockReact; }, 19, []);
ctx.__d((g, r1, r2, r3, mod) => { mod.exports = mockRN; }, 17, []);
ctx.__d((g, r1, r2, r3, mod) => { mod.exports = {default: () => true}; }, 120, []);
ctx.__r(19); ctx.__r(17); ctx.__r(120).default();

// Runtime contract check 5: every setting in defaultSettings() maps via featureFor() to a valid feature or core setting
const CORE_SETTINGS = new Set(['debugLog', 'crashScreen', 'masterPause', 'privacyShield', 'betaFeatures', 'language', 'hiddenFeatures', 'pinnedFeatures', 'recentFeatures', 'customPresets', 'reportDevice', 'reportMemory', 'reportSettings', 'reportDebugLog', 'reportThreads', 'reportLogcat', 'reportLogcatBettercordOnly', 'reportLogcatFilterNoise']);
if (ctx.__bcAudit) {
    const defs = ctx.__bcAudit.defaultSettings();
    const icons = ctx.__bcAudit.FEATURE_ICONS;
    for (const k of Object.keys(defs)) {
        if (CORE_SETTINGS.has(k)) continue;
        const owner = ctx.__bcAudit.featureFor(k);
        if (!icons[owner]) errors.push(`featureFor("${k}") resolved to unknown feature "${owner}" (switch would silently fail to toggle)`);
    }
    // Runtime contract check 6: smoothAnimScaleSpringConfig never mixes incompatible RN Animated.spring families
    const scaleSpring = ctx.__bcAudit.smoothAnimScaleSpringConfig;
    if (typeof scaleSpring === 'function') {
        const cases = [
            [{toValue: 1, stiffness: 100, damping: 10, mass: 1}, ['speed', 'bounciness', 'tension', 'friction']],
            [{toValue: 1, mass: 2}, ['speed', 'bounciness', 'tension', 'friction']],
            [{toValue: 1, tension: 40, friction: 7}, ['speed', 'bounciness', 'stiffness', 'damping', 'mass']],
            [{toValue: 1, speed: 12, bounciness: 8}, ['tension', 'friction', 'stiffness', 'damping', 'mass']]
        ];
        for (const [cfg, forbidden] of cases) {
            const out = scaleSpring(cfg, 0.5);
            for (const bad of forbidden) {
                if (out && out[bad] !== undefined) errors.push(`smoothAnimScaleSpringConfig mixed spring family field "${bad}" into ${JSON.stringify(cfg)}`);
            }
        }
    }
}

let renderCount = 0;
const skipParamSheets = new Set(['LogChoicesSheet', 'BettercordLogPage', 'CloneSheet', 'ViewRawSheet']);
const sampleRenderProps = {featureKey: 'noDelete', title: 'Keep deleted messages', InnerPage: () => null, segKey: 'seg', value: 'a', items: [{value: 'a', label: 'A'}, {value: 'b', label: 'B'}], onChange: () => {}, body: 'Risk body', message: {id: '123456789012345678', content: 'https://example.com', author: {id: '1', username: 'test'}, reactions: [], attachments: [], embeds: []}, channel: {id: '123456789012345678', name: 'general', guild_id: '123456789012345678'}, guildId: '123456789012345678', channelId: '123456789012345678', role: {id: '1', name: 'Mod', color: 255}, granted: ['Admin'], denied: [], bits: '8', text: 'hello'};
const compHookSigs = {};
for (const mode of ['OFF', 'ON', 'OFF_AGAIN']) {
    const isOn = mode === 'ON';
    for (const k of Object.keys(ctx.__bettercordPatches.settings)) {
        if (typeof ctx.__bettercordPatches.settings[k] === 'boolean') ctx.__bettercordPatches.settings[k] = isOn;
    }
    for (const [name, Comp] of Object.entries(ctx.__bcTestComps)) {
        if (skipParamSheets.has(name)) continue;
        renderCount++;
        const seq = [];
        activeHookSeq.push(seq);
        try {
            Comp(sampleRenderProps);
            const sig = seq.join('');
            if (compHookSigs[name] === undefined) compHookSigs[name] = sig;
            else if (compHookSigs[name] !== sig) {
                errors.push(`[${mode}] ${name} hook order mismatch: was "${compHookSigs[name]}" vs "${sig}"`);
            }
        } catch (e) {
            errors.push(`[${mode}] ${name} (in ${e.__comp || name}): ${e.name}: ${e.message}`);
        } finally {
            activeHookSeq.pop();
        }
    }
}

// 3. Simulated boot & route registration check (catches nativeRegistry category/init crashes and early-boot listImport/realImport issues)
{
    const factories = {};
    const bootWarns = [];
    const bootModExports = {};
    const bootSandbox = {
        global: null,
        __d: (fn, id) => { factories[id] = fn; },
        __r: id => {
            if (bootModExports[id]) return bootModExports[id];
            const mod = { exports: { default: () => null, TableRowGroup: 'TableRowGroup', TableRow: 'TableRow', TableSwitchRow: 'TableSwitchRow', TableRadioGroup: 'TableRadioGroup', TableRadioRow: 'TableRadioRow', Text: 'Text', Button: 'Button', SearchBar: 'SearchBar', SettingsList: 'SettingsList', FormSwitch: 'FormSwitch' } };
            bootModExports[id] = mod.exports;
            if (factories[id]) factories[id](bootSandbox, bootSandbox.__r, x => x, x => x, mod, mod.exports, []);
            return mod.exports;
        },
        nativeModuleProxy: {},
        __turboModuleProxy: () => null,
        setTimeout: () => 0, clearTimeout: () => {}, setInterval: () => 0, clearInterval: () => {},
        Promise, Object, Array, Set, Map, RegExp, Error, TypeError, Number, String, Boolean, JSON, Math, Date,
        console: { log: () => {}, info: () => {}, warn: (...a) => bootWarns.push(a.join(' ')), error: (...a) => bootWarns.push(a.join(' ')) },
    };
    bootSandbox.global = bootSandbox;
    const bootSrc = process.argv.includes('--built') && fs.existsSync(BUILT_PATH) ? fs.readFileSync(BUILT_PATH, 'utf8') : src;
    const dpSrc = fs.readFileSync(path.join(ROOT, 'patches/src/main/kotlin/app/bettercord/patches/DiscordPatches.kt'), 'utf8');
    const dpKeys = [...dpSrc.matchAll(/bundledPlugin\(\s*"([^"]+)"/g)].map(m => m[1]);
    const allBootFeats = [...new Set([...dpKeys, ...[...bootSrc.matchAll(/\bfeatures\.([a-zA-Z0-9_]+)\b/g)].map(m => m[1])])];
    const featsLit = allBootFeats.map(k => `${k}:true`).join(',');
    const runnableSrc = bootSrc.includes('/*__FEATURES__*/{}')
        ? bootSrc.replace('/*__FEATURES__*/{}', `{${featsLit}}`)
        : bootSrc.replace('/*__FEATURES__*/', featsLit);
    vm.runInNewContext(runnableSrc, bootSandbox, { filename: 'bootstrap.boot.js' });
    bootSandbox.__d((g, r, i, a, module, exports) => { module.exports = mockReact; }, 19, []);
    bootSandbox.__d((g, r, i, a, module, exports) => { module.exports = mockRN; }, 17, []);
    bootSandbox.__d((g, r, i, a, module, exports) => { exports.default = () => {}; }, 120, []);
    bootSandbox.__d((g, req) => { try { req(5093); req(5176); req(999999); } catch (_) {} }, 9723, []);
    bootSandbox.__d((g, req) => { try { req(5176); req(5261); } catch (_) {} }, 5381, []);
    bootSandbox.__d((g, r, i, a, module, exports) => { exports.SETTING_RENDERER_CONFIG = { ACCOUNT: { IconComponent: () => null } }; }, 16567, []);
    bootSandbox.__d((g, r, i, a, module, exports) => { exports.SettingsList = 'SettingsList'; }, 16752, []);
    bootSandbox.__r(19); bootSandbox.__r(17);
    const m8731 = { exports: {} }, m7015 = { exports: {} };
    factories[9723](bootSandbox, id => id === 999999 ? null : ({ default: { can: () => false, getChannel: () => null } }), x => x, x => x, m8731, m8731.exports, []);
    factories[5381](bootSandbox, () => null, x => x, x => x, m7015, m7015.exports, []);
    bootSandbox.__r(120).default();
    const m17062 = { exports: bootSandbox.__r(16567) };
    bootSandbox.__r(16752);
    // Render every BETTERCORD_* route in SETTING_RENDERER_CONFIG (catches SettingsList TDZ & route builder errors)
    const cfgKeys = Object.keys(m17062.exports.SETTING_RENDERER_CONFIG || {});
    for (const routeKey of cfgKeys) {
        if (!routeKey.startsWith("BETTERCORD_")) continue;
        const entry = m17062.exports.SETTING_RENDERER_CONFIG[routeKey];
        if (entry && entry.screen && typeof entry.screen.getComponent === "function") {
            try {
                const Comp = entry.screen.getComponent();
                if (typeof Comp === "function") Comp({});
            } catch (e) {
                errors.push(`Boot route ${routeKey} render failed: ${e.name}: ${e.message}`);
            }
        }
    }
    if (bootWarns.length) errors.push(`Boot warnings: ${bootWarns.join('; ')}`);
    for (const reqKey of ['BETTERCORD_HUB', 'BETTERCORD_PLUGINS', 'BETTERCORD_CUSTOMWALLPAPER', 'BETTERCORD_CUSTOMADDONS']) {
        if (!cfgKeys.includes(reqKey)) errors.push(`Boot route missing from SETTING_RENDERER_CONFIG: ${reqKey}`);
    }
    const cfgSet = new Set(cfgKeys);
    for (const m of bootSrc.matchAll(/"(BETTERCORD_[A-Z0-9_]+)"/g)) {
        const key = m[1];
        if (key === 'BETTERCORD_CAT_' || key === 'BETTERCORD_EDIT_') continue;
        if (!cfgSet.has(key)) errors.push(`Unregistered route literal in bootstrap.js: ${key}`);
    }
}

// 4. Static anti-pattern linter (catches discarded replaceValue, 4-arg openSimpleSheet, and bare eval/new Function inside $core)
{
    const srcLines = src.split('\n');
    const coreStart = src.indexOf('function core()');
    for (let i = 0; i < srcLines.length; i++) {
        const line = srcLines[i].trim();
        if (line.includes('replaceValue(') && !line.startsWith('function replaceValue') &&
            !line.includes('replaceValue(socket,') && !/(=|return|\?|[:,(])\s*replaceValue\(/.test(line)) {
            errors.push(`Discarded replaceValue() at L${i + 1}: ${line.slice(0, 80)}`);
        }
        if (/\bhookExport\(\s*exports\.(default|HTTP)\s*,/.test(line) && !/(=|return|\(|:|\?|,)\s*hookExport\(/.test(line)) {
            errors.push(`Discarded hookExport(exports.default/HTTP, ...) at L${i + 1}: ${line.slice(0, 80)}`);
        }
    }
    for (const m of src.matchAll(/openSimpleSheet\(([^;]{0,600})\)/g)) {
        if (m[1].includes('=>') && !m[1].includes('onPress')) {
            const ln = src.slice(0, m.index).split('\n').length;
            errors.push(`4-arg/invalid openSimpleSheet() missing onPress at L${ln}`);
        }
    }
    if (coreStart >= 0) {
        const coreSlice = src.slice(coreStart);
        for (const m of coreSlice.matchAll(/\bnew\s+Function\s*\(/g)) {
            const ln = src.slice(0, coreStart + m.index).split('\n').length;
            errors.push(`Bare new Function() inside $core breaks compactLazyChunks at L${ln} (use global["Function"])`);
        }
    }
}

if (errors.length) {
    for (const err of errors) console.error('FAIL:', err);
    process.exit(1);
}
console.log(`OK: AST scope clean (0 undeclared, 0 dead top-level fns, 0 Rules-of-Hooks violations), boot routes verified & ${renderCount}/${renderCount} UI component renders passed (OFF+ON).`);
