// patches/src/test/kotlin/me/toidicakhia/patches/w3schools/QuizStudyHelperVmTest.kt
package me.toidicakhia.patches.w3schools

import kotlin.test.Test
import me.toidicakhia.patches.w3schools.W3SchoolsRuntimeVmHarness.quoteJs
import me.toidicakhia.patches.w3schools.W3SchoolsRuntimeVmHarness.runNodeVmTest
import me.toidicakhia.patches.w3schools.learning.quizStudyHelperBootstrapSnippet
import me.toidicakhia.patches.w3schools.shared.AkiraRuntime
import me.toidicakhia.patches.w3schools.shared.Constants.CHUNKS_PREFIX

class QuizStudyHelperVmTest {
    @Test
    fun `QuizStudyHelper runtime resolves activity answers and manages bounded duel cache safely`() {
        val fullBoot = JsChunkEngineTest.fullBootstrapScript(startEnabled = true)
        val helperBoot = AkiraRuntime.bootstrapScript(
            snippets = listOf(quizStudyHelperBootstrapSnippet()),
        )

        runNodeVmTest(
            """
            // 1. Lazy duel cache init: fullBootstrapScript() must not eagerly read duel cache key
            reads = 0; store = {};
            const { box: bFull } = mkBox();
            vm.runInNewContext(${quoteJs(fullBoot)}, bFull);
            assert.strictEqual(reads, 1, 'Expected reads === 1 immediately after fullBootstrapScript()');
            assert.strictEqual(typeof bFull.__w3sAkira.actAns, 'function');
            assert.strictEqual(typeof bFull.__w3sAkira.duel?.get, 'function');

            // 2. Isolated bootstrap with quizStudyHelperBootstrapSnippet() does zero localStorage reads eagerly
            reads = 0; store = {};
            const { box, listeners } = mkBox();
            vm.runInNewContext(${quoteJs(helperBoot)}, box);
            assert.strictEqual(reads, 0, 'Expected zero eager localStorage reads from quizStudyHelperBootstrapSnippet');

            const rt = box.__w3sAkira;

            // --- actAns: multiple_choice ---
            assert.strictEqual(
              rt.actAns({ taskType: 'multiple_choice', allowMultiple: false, correctOptionIndexes: [2], options: ['a', 'b', 'c'] }),
              2,
            );
            const mcMulti = rt.actAns({ taskType: 'multiple_choice', allowMultiple: true, correctOptionIndexes: [0, 2], options: ['a', 'b', 'c'] });
            assert.strictEqual(Array.isArray(mcMulti), true);
            assert.deepStrictEqual(Array.from(mcMulti), [0, 2]);
            assert.strictEqual(
              rt.actAns({ taskType: 'multiple_choice', allowMultiple: false, correctOptionIndexes: [9], options: ['a', 'b', 'c'] }),
              null,
            );
            assert.strictEqual(
              rt.actAns({ taskType: 'multiple_choice', allowMultiple: false, options: ['a', 'b', 'c'] }),
              null,
            );
            assert.strictEqual(
              rt.actAns({ taskType: 'multiple_choice', allowMultiple: true, correctOptionIndexes: [0, 9], options: ['a', 'b', 'c'] }),
              null,
            );

            // --- actAns: guess_the_output & spot_the_error (single and allowMultiple) ---
            assert.strictEqual(
              rt.actAns({ taskType: 'guess_the_output', correctOptionIndexes: [1], options: ['x', 'y'] }),
              1,
            );
            const gtoMulti = rt.actAns({ taskType: 'guess_the_output', allowMultiple: true, correctOptionIndexes: [0, 2], options: ['a', 'b', 'c'] });
            assert.strictEqual(Array.isArray(gtoMulti), true, 'guess_the_output must honor allowMultiple');
            assert.deepStrictEqual(Array.from(gtoMulti), [0, 2]);
            assert.strictEqual(
              rt.actAns({ taskType: 'spot_the_error', correctOptionIndexes: [1], options: ['x', 'y'] }),
              1,
            );
            const steMulti = rt.actAns({ taskType: 'spot_the_error', allowMultiple: true, correctOptionIndexes: [0, 2], options: ['a', 'b', 'c'] });
            assert.strictEqual(Array.isArray(steMulti), true, 'spot_the_error must honor allowMultiple');
            assert.deepStrictEqual(Array.from(steMulti), [0, 2]);

            // --- actAns: locate_error_line ---
            assert.deepStrictEqual(
              { ...rt.actAns({ taskType: 'locate_error_line', lineNumberWithError: 3, codeWithError: 'a\nb\nc' }) },
              { lineNumber: 3 },
            );
            assert.deepStrictEqual(
              { ...rt.actAns({ taskType: 'locate_error_line', lineNumberWithError: 2 }) },
              { lineNumber: 2 },
            );
            assert.strictEqual(
              rt.actAns({ taskType: 'locate_error_line', lineNumberWithError: 0, codeWithError: 'a\nb\nc' }),
              null,
            );
            assert.strictEqual(
              rt.actAns({ taskType: 'locate_error_line', lineNumberWithError: 9, codeWithError: 'a\nb\nc' }),
              null,
            );

            // --- actAns: fill_in_the_blank ---
            const fitbExplicit = rt.actAns({
              taskType: 'fill_in_the_blank',
              blanks: [{ correctOptionIndex: 1 }, { acceptedAnswers: ['let'] }],
              options: ['var', 'const'],
            });
            assert.strictEqual(Array.isArray(fitbExplicit), true);
            assert.deepStrictEqual(Array.from(fitbExplicit), ['const', 'let']);
            const fitbImplicit = rt.actAns({
              taskType: 'fill_in_the_blank',
              blanks: [{}, {}],
              options: ['a', 'b'],
            });
            assert.strictEqual(Array.isArray(fitbImplicit), true);
            assert.deepStrictEqual(Array.from(fitbImplicit), ['a', 'b']);
            assert.strictEqual(
              rt.actAns({
                taskType: 'fill_in_the_blank',
                blanks: [{}],
                options: ['a', 'b'],
              }),
              null,
            );
            assert.strictEqual(
              rt.actAns({
                taskType: 'fill_in_the_blank',
                blanks: [{ acceptedAnswers: ['   '] }],
                options: ['a', 'b'],
              }),
              null,
            );
            // Invalid explicit keys must NOT fall through to positional options[idx] even when options.length === blanks.length
            assert.strictEqual(
              rt.actAns({
                taskType: 'fill_in_the_blank',
                blanks: [{ correctOptionIndex: 99 }],
                options: ['a'],
              }),
              null,
              'OOB explicit correctOptionIndex must return null instead of positional fallback',
            );
            assert.strictEqual(
              rt.actAns({
                taskType: 'fill_in_the_blank',
                blanks: [{ correctOptionIndex: -1 }],
                options: ['a'],
              }),
              null,
              'Negative explicit correctOptionIndex must return null instead of positional fallback',
            );
            assert.strictEqual(
              rt.actAns({
                taskType: 'fill_in_the_blank',
                blanks: [{ acceptedAnswers: ['   '] }],
                options: ['a'],
              }),
              null,
              'Whitespace-only explicit acceptedAnswers must return null instead of positional fallback',
            );
            assert.strictEqual(
              rt.actAns({
                taskType: 'fill_in_the_blank',
                blanks: [{ correctAnswer: '   ' }],
                options: ['a'],
              }),
              null,
              'Whitespace-only explicit correctAnswer must return null instead of positional fallback',
            );
            assert.strictEqual(
              rt.actAns({
                taskType: 'fill_in_the_blank',
                blanks: [{ correctOptionIndex: 0 }],
                options: 'abc',
              }),
              null,
              'Non-array options must be rejected for correctOptionIndex lookup',
            );

            // --- actAns: refactor_code ---
            assert.deepStrictEqual(
              {
                ...rt.actAns({
                  taskType: 'refactor_code',
                  correctRefactoredCodeOptionIndex: 1,
                  suggestedRefactoredCodeOptions: ['a', 'b'],
                }),
              },
              { optionIndex: 1 },
            );
            assert.strictEqual(
              rt.actAns({
                taskType: 'refactor_code',
                suggestedRefactoredCodeOptions: ['a', 'b'],
              }),
              null,
            );
            assert.strictEqual(
              rt.actAns({
                taskType: 'refactor_code',
                correctRefactoredCodeOptionIndex: -1,
                suggestedRefactoredCodeOptions: ['a', 'b'],
              }),
              null,
            );
            assert.strictEqual(
              rt.actAns({
                taskType: 'refactor_code',
                correctRefactoredCodeOptionIndex: 2,
                suggestedRefactoredCodeOptions: ['a', 'b'],
              }),
              null,
              'refactor_code index >= suggestedRefactoredCodeOptions.length must return null',
            );
            assert.deepStrictEqual(
              {
                ...rt.actAns({
                  taskType: 'refactor_code',
                  correctRefactoredCodeOptionIndex: 1,
                  options: ['a', 'b'],
                }),
              },
              { optionIndex: 1 },
            );
            assert.strictEqual(
              rt.actAns({
                taskType: 'refactor_code',
                correctRefactoredCodeOptionIndex: 2,
                options: ['a', 'b'],
              }),
              null,
              'refactor_code index >= options.length fallback must return null',
            );

            // --- actAns: coding_challenge & free_text ---
            assert.strictEqual(
              rt.actAns({ taskType: 'coding_challenge', suggestedSolution: 'return 1;' }),
              'return 1;',
            );
            assert.strictEqual(
              rt.actAns({ taskType: 'free_text', suggestedSolution: 'return 1;' }),
              'return 1;',
            );
            assert.strictEqual(
              rt.actAns({ taskType: 'coding_challenge', suggestedSolution: '   ' }),
              null,
            );
            assert.strictEqual(
              rt.actAns({ taskType: 'free_text', suggestedSolution: '   ' }),
              null,
            );

            // --- actAns: unknown / null ---
            assert.strictEqual(rt.actAns({ taskType: 'unknown_type' }), null);
            assert.strictEqual(rt.actAns(null), null);
            assert.strictEqual(rt.actAns(undefined), null);

            // --- duel: set / get by qId and secondary normalized content hash ---
            const q1 = { qId: 'd1', type: 'mcq', prompt: 'P', code: 'C', options: ['a', 'b'] };
            assert.strictEqual(rt.duel.set(q1, 1), true);
            assert.strictEqual(rt.duel.get(q1), 1);
            assert.strictEqual(
              rt.duel.get({ qId: 'd2', type: 'mcq', prompt: 'P', code: 'C', options: ['a', 'b'] }),
              1,
            );

            // --- duel: bounds check (qId and secondary content hash) ---
            assert.strictEqual(
              rt.duel.get({ qId: 'd1', type: 'mcq', options: ['only-one'] }),
              null,
            );
            const rawAfterQ1 = JSON.parse(store['w3s-akira-duel-cache']);
            const hashKey = Object.keys(rawAfterQ1).find(k => k.startsWith('h:'));
            assert.ok(hashKey, 'Expected secondary content-hash key in persisted cache');
            rawAfterQ1[hashKey] = 9;
            store['w3s-akira-duel-cache'] = JSON.stringify(rawAfterQ1);
            listeners.storage({ key: 'w3s-akira-duel-cache' });
            assert.strictEqual(
              rt.duel.get({ qId: 'unseen-id', type: 'mcq', prompt: 'P', code: 'C', options: ['a', 'b'] }),
              null,
              'Out-of-bounds value on secondary content hash must return null',
            );

            const loc2 = { qId: 'loc1', type: 'locate-error-line', prompt: 'Find err', code: 'a\nb' };
            assert.strictEqual(rt.duel.set(loc2, 1), true);
            assert.strictEqual(rt.duel.get(loc2), 1);
            assert.strictEqual(rt.duel.set(loc2, 2), false);
            const loc3 = { qId: 'loc2', type: 'locate-error-line', prompt: 'Find err 3', code: 'a\nb\nc' };
            assert.strictEqual(rt.duel.set(loc3, 2), true);
            assert.strictEqual(rt.duel.get({ qId: 'loc2', type: 'locate-error-line', prompt: 'Find err 3', code: 'a\nb' }), null);

            // --- duel: corrupt JSON + storage event recovery + prototype safety ---
            store['w3s-akira-duel-cache'] = '{corrupt-json';
            listeners.storage({ key: 'w3s-akira-duel-cache' });
            assert.strictEqual(rt.duel.get(q1), null);
            assert.strictEqual(rt.duel.set(q1, 0), true);
            assert.strictEqual(rt.duel.get(q1), 0);

            store['w3s-akira-duel-cache'] = '{"__proto__":{"polluted":true},"constructor":0,"prototype":0,"q:safe":1}';
            listeners.storage({ key: 'w3s-akira-duel-cache' });
            assert.strictEqual(rt.duel.get({ qId: 'safe', type: 'mcq', options: ['a', 'b'] }), 1);
            assert.strictEqual(({}).polluted, undefined);
            assert.strictEqual(rt.duel.get({ qId: '__proto__', type: 'mcq', options: ['a', 'b'] }), null);
            assert.strictEqual(rt.duel.get({ qId: 'constructor', type: 'mcq', options: ['a', 'b'] }), null);

            // --- duel: QuotaExceededError does not throw ---
            const origSetItem = box.localStorage.setItem;
            box.localStorage.setItem = () => {
              const err = new Error('QuotaExceededError');
              err.name = 'QuotaExceededError';
              throw err;
            };
            assert.doesNotThrow(() => {
              rt.duel.set({ qId: 'quota-q', type: 'mcq', prompt: 'Q', options: ['a', 'b'] }, 1);
            });
            box.localStorage.setItem = origSetItem;

            // --- duel: clear() removes key via removeItem + 2000-entry bounded FIFO eviction ---
            rt.duel.clear();
            assert.strictEqual('w3s-akira-duel-cache' in store, false, 'duel.clear() must remove key via localStorage.removeItem');
            assert.strictEqual(rt.duel.get(q1), null);
            for (let i = 0; i < 2005; i++) {
              rt.duel.set(
                { qId: 'id-' + i, type: 'mcq', prompt: 'Prompt ' + i, code: 'Code ' + i, options: ['a', 'b'] },
                i % 2,
              );
            }
            const persisted = JSON.parse(store['w3s-akira-duel-cache']);
            assert.ok(Object.keys(persisted).length <= 2000, 'Expected duel cache persisted keys <= 2000, got ' + Object.keys(persisted).length);
            assert.strictEqual(
              rt.duel.get({ qId: 'id-0', type: 'mcq', prompt: 'Prompt 0', code: 'Code 0', options: ['a', 'b'] }),
              null,
              'Oldest entry must be evicted',
            );
            assert.strictEqual(
              rt.duel.get({ qId: 'id-2004', type: 'mcq', prompt: 'Prompt 2004', code: 'Code 2004', options: ['a', 'b'] }),
              0,
              'Newest entry must be retained',
            );
            """.trimIndent(),
        )
    }

    @Test
    fun `QuizStudyHelper Lesson Player handles all types, empty correctAnswers, blank fallback, slot focus clear, and wrong-state fill`() {
        val report = JsChunkEngineTest.applyAllProductionRules()
        val bootOn = JsChunkEngineTest.fullBootstrapScript(startEnabled = true)
        val quizChunk = report.modifiedChunks.getValue("${CHUNKS_PREFIX}quiz.js")

        runNodeVmTest(
            """
            reads = 0; store = {};
            const { box } = mkBox();
            vm.runInNewContext(${quoteJs(bootOn)}, box);
            const rt = box.__w3sAkira;

            const calls = [];
            box.f = { jsx: (t, p) => ({ t, p }), jsxs: (t, p) => ({ t, p }) };
            box.g = v => calls.push(['g', v]);
            box.P = v => calls.push(['P', Array.from(v)]);
            box.w = v => calls.push(['w', Array.from(v)]);
            box._ = v => calls.push(['_', Array.from(v)]);
            box.W = v => calls.push(['W', v]);
            box.U = v => calls.push(['U', v]);
            box.E = v => calls.push(['E', v]);
            box.B = v => calls.push(['B', v]);
            box.e0 = () => { calls.push(['e0']); box.g(null); };
            box.e7 = () => calls.push(['e7']);
            box.F = null;
            box.e9 = 'Because...';
            box.N = { current: [] };
            box.Z = ['draft'];
            box.tO = 'disabled';
            box.j = false;
            box.eJ = false;
            box.A = false;
            box.ef = { type: 'multiple-choice', correctAnswers: [], correctAnswer: 2, options: ['a', 'b', 'c'] };
            box.iI = () => [];

            vm.runInNewContext(${quoteJs(quizChunk)}, box);

            const renderPlayer = () => {
              const el = box.Player();
              const footerTree = box.eT(el.p);
              return { props: el.p, footerTree };
            };

            // 1. multiple-choice with empty correctAnswers: [] and correctAnswer: 2 calls g(2), NOT P([])
            calls.length = 0;
            box.tO = 'disabled';
            box.j = false;
            box.A = false;
            box.ef = { type: 'multiple-choice', correctAnswers: [], correctAnswer: 2, options: ['a', 'b', 'c'] };
            let r = renderPlayer();
            assert.strictEqual(typeof r.props.onShowAnswer, 'function');
            assert.strictEqual(findNodes(r.footerTree, n => n.t === 'span' && n.p?.children === 'Fill answer').length, 1);
            r.props.onShowAnswer();
            assert.deepStrictEqual(calls, [['g', 2]]);

            // 2. multiple-choice with non-empty correctAnswers: [0, 2] calls P([0, 2])
            calls.length = 0;
            box.ef = { type: 'multiple-choice', correctAnswers: [0, 2], options: ['a', 'b', 'c'] };
            renderPlayer().props.onShowAnswer();
            assert.deepStrictEqual(calls, [['P', [0, 2]]]);

            // 3. locate-error-line, spot-the-error, put-in-order
            calls.length = 0;
            box.ef = { type: 'locate-error-line', correctAnswer: 3 };
            renderPlayer().props.onShowAnswer();
            assert.deepStrictEqual(calls, [['g', 3]]);

            calls.length = 0;
            box.ef = { type: 'spot-the-error', correctTokenIndex: 4 };
            renderPlayer().props.onShowAnswer();
            assert.deepStrictEqual(calls, [['g', 4]]);

            calls.length = 0;
            box.ef = { type: 'put-in-order', correctOrder: ['a', 'b'] };
            renderPlayer().props.onShowAnswer();
            assert.deepStrictEqual(calls, [['w', ['a', 'b']]]);

            // 3b. Missing answer keys suppress onShowAnswer & Fill answer button completely
            calls.length = 0;
            box.ef = { type: 'multiple-choice', correctAnswers: [], options: ['a', 'b'] };
            r = renderPlayer();
            assert.strictEqual(r.props.onShowAnswer, undefined, 'Missing correctAnswer on multiple-choice must hide onShowAnswer');
            assert.strictEqual(findNodes(r.footerTree, n => n.t === 'span' && n.p?.children === 'Fill answer').length, 0);

            box.ef = { type: 'locate-error-line' };
            assert.strictEqual(renderPlayer().props.onShowAnswer, undefined, 'Missing correctAnswer on locate-error-line must hide onShowAnswer');

            box.ef = { type: 'spot-the-error' };
            assert.strictEqual(renderPlayer().props.onShowAnswer, undefined, 'Missing correctTokenIndex on spot-the-error must hide onShowAnswer');

            box.ef = { type: 'put-in-order', correctOrder: [] };
            assert.strictEqual(renderPlayer().props.onShowAnswer, undefined, 'Empty correctOrder on put-in-order must hide onShowAnswer');

            // 4. fill-in-blank with short iI result, empty slot, whitespace acceptedAnswers, correctAnswer fallback, and string options guard
            calls.length = 0;
            box.ef = {
              type: 'fill-in-blank',
              options: ['let', 'const'],
              blanks: [{ correctOptionIndex: 0 }, { correctOptionIndex: 1 }],
            };
            box.iI = () => ['let'];
            renderPlayer().props.onShowAnswer();
            assert.deepStrictEqual(calls, [['_', ['let', 'const']], ['W', null]]);

            calls.length = 0;
            box.iI = () => ['', 'const'];
            renderPlayer().props.onShowAnswer();
            assert.deepStrictEqual(calls, [['_', ['let', 'const']], ['W', null]]);

            calls.length = 0;
            box.ef = {
              type: 'fill-in-blank',
              options: [],
              blanks: [
                { acceptedAnswers: ['   ', 'var'] },
                { acceptedAnswers: ['  '], correctAnswer: 'let' },
              ],
            };
            box.iI = () => [];
            renderPlayer().props.onShowAnswer();
            assert.deepStrictEqual(calls, [['_', ['var', 'let']], ['W', null]]);

            box.ef = {
              type: 'fill-in-blank',
              options: [],
              blanks: [{ acceptedAnswers: ['   '] }],
            };
            assert.strictEqual(renderPlayer().props.onShowAnswer, undefined, 'Whitespace-only acceptedAnswers must hide onShowAnswer');

            box.ef = {
              type: 'fill-in-blank',
              options: 'abc',
              blanks: [{ correctOptionIndex: 0 }],
            };
            assert.strictEqual(renderPlayer().props.onShowAnswer, undefined, 'String options must not be indexed by correctOptionIndex');

            // 5. Post-submit wrong state (j = true): clears hasChecked U(false) + E(false) and fills answer without Try again wipe
            calls.length = 0;
            box.tO = 'wrong';
            box.j = true;
            box.A = false;
            box.ef = { type: 'multiple-choice', correctAnswers: [], correctAnswer: 1, options: ['a', 'b'] };
            const validWrongHandler = renderPlayer().props.onShowAnswer;
            validWrongHandler();
            assert.deepStrictEqual(calls, [['U', false], ['E', false], ['g', 1]]);

            // Post-submit wrong state with missing answer keys must hide onShowAnswer AND stale handler must not wipe wrong feedback
            calls.length = 0;
            box.ef = { type: 'multiple-choice', correctAnswers: [], options: ['a', 'b'] };
            r = renderPlayer();
            assert.strictEqual(r.props.onShowAnswer, undefined, 'Post-submit wrong state without answer keys must hide Show answer');
            assert.strictEqual(findNodes(r.footerTree, n => n.t === 'button' && n.p?.children === 'Show answer').length, 0);
            validWrongHandler();
            assert.deepStrictEqual(calls, [], 'Stale wrong-state handler must not clear U/E when answer keys are absent');

            calls.length = 0;
            box.ef = { type: 'fill-in-blank', options: 'abc', blanks: [{ correctOptionIndex: 0 }] };
            box.iI = () => [];
            assert.strictEqual(renderPlayer().props.onShowAnswer, undefined, 'Post-submit wrong fill-in-blank with string options must hide Show answer');
            validWrongHandler();
            assert.deepStrictEqual(calls, [], 'Stale wrong-state handler must not clear U/E for unfillable fill-in-blank');

            calls.length = 0;
            box.ef = {
              type: 'fill-in-blank',
              options: ['let', 'const'],
              blanks: [{ correctOptionIndex: 0 }, { correctOptionIndex: 1 }],
            };
            box.iI = () => ['let'];
            renderPlayer().props.onShowAnswer();
            assert.deepStrictEqual(calls, [['U', false], ['E', false], ['_', ['let', 'const']], ['W', null]]);

            // 6. Toggle quizStudyHelper OFF: pre-submit bar hidden and onShowAnswer falls back to stock fill-in-blank && options.length === 0 only
            rt.s({ quizStudyHelper: false });
            box.tO = 'disabled';
            box.j = false;
            box.ef = { type: 'multiple-choice', correctAnswers: [], correctAnswer: 1, options: ['a', 'b'] };
            r = renderPlayer();
            assert.strictEqual(r.props.onShowAnswer, undefined);
            assert.strictEqual(findNodes(r.footerTree, n => n.t === 'span' && n.p?.children === 'Fill answer').length, 0);

            box.ef = { type: 'fill-in-blank', options: ['let', 'const'], blanks: [{ correctOptionIndex: 0 }] };
            assert.strictEqual(renderPlayer().props.onShowAnswer, undefined);

            box.ef = { type: 'fill-in-blank', options: [], blanks: [{ acceptedAnswers: ['let'] }] };
            r = renderPlayer();
            assert.strictEqual(typeof r.props.onShowAnswer, 'function');
            assert.strictEqual(findNodes(r.footerTree, n => n.t === 'span' && n.p?.children === 'Fill answer').length, 0);
            """.trimIndent(),
        )
    }

    @Test
    fun `QuizStudyHelper Activity Player fills all task types, resets FAILED state, guards missing keys, and fixes showLearnWhy`() {
        val report = JsChunkEngineTest.applyAllProductionRules()
        val bootOn = JsChunkEngineTest.fullBootstrapScript(startEnabled = true)
        val quizChunk = report.modifiedChunks.getValue("${CHUNKS_PREFIX}quiz.js")

        runNodeVmTest(
            """
            reads = 0; store = {};
            const { box } = mkBox();
            vm.runInNewContext(${quoteJs(bootOn)}, box);
            const rt = box.__w3sAkira;

            box.f = { jsx: (t, p) => ({ t, p }), jsxs: (t, p) => ({ t, p }), Fragment: 'Fragment' };
            box.Qe = 'Qe';
            box.eY = { FixedFooter: 'FixedFooter' };
            box.e_ = { ExplanationDrawer: 'ExplanationDrawer' };
            vm.runInNewContext(${quoteJs(quizChunk)}, box);

            const normalizeVal = v => {
              if (Array.isArray(v)) return Array.from(v);
              if (v && typeof v === 'object') return { ...v };
              return v;
            };

            const calls = [];
            const renderQi = overrides => {
              calls.length = 0;
              const props = {
                h: { taskType: 'multiple_choice', allowMultiple: false, correctOptionIndexes: [1], options: ['a', 'b'] },
                r: { selector: 'sel' },
                d: null,
                b: v => calls.push(['b', normalizeVal(v)]),
                u: undefined,
                p: false,
                s: false,
                g: false,
                A: v => calls.push(['A', v]),
                X: () => calls.push(['X']),
                J: false,
                q: false,
                U: () => {},
                I: 'disabled',
                L: () => calls.push(['L']),
                k: () => calls.push(['k']),
                Z: () => calls.push(['Z']),
                ${'$'}: false,
                G: false,
                N: undefined,
                H: 'js',
                D: 10,
                e: { mode: 'quest' },
                ...overrides,
              };
              const tree = box.Qi(props);
              const footerCall = findNodes(tree, n => n.t === box.eT)[0];
              assert.ok(footerCall, 'Qi must render eT footer');
              const footerTree = box.eT(footerCall.p);
              return { footerProps: footerCall.p, footerTree };
            };

            // 1. Pre-submit multiple_choice renders Fill answer and calls b(1) (not X())
            let r = renderQi({});
            assert.strictEqual(typeof r.footerProps.onShowAnswer, 'function');
            const fillBtn1 = findNodes(r.footerTree, n => n.t === 'button' && findNodes(n, c => c.t === 'span' && c.p?.children === 'Fill answer').length === 1);
            assert.strictEqual(fillBtn1.length, 1);
            fillBtn1[0].p.onClick();
            assert.deepStrictEqual(calls, [['b', 1]]);

            // 2. locate_error_line
            r = renderQi({ h: { taskType: 'locate_error_line', lineNumberWithError: 2, codeWithError: 'x\ny' } });
            r.footerProps.onShowAnswer();
            assert.deepStrictEqual(calls, [['b', { lineNumber: 2 }]]);

            // 3. fill_in_the_blank
            r = renderQi({ h: { taskType: 'fill_in_the_blank', blanks: [{ correctOptionIndex: 0 }], options: ['def'] } });
            r.footerProps.onShowAnswer();
            assert.deepStrictEqual(calls, [['b', ['def']]]);

            // 4. refactor_code
            r = renderQi({ h: { taskType: 'refactor_code', correctRefactoredCodeOptionIndex: 0, suggestedRefactoredCodeOptions: ['ok'] } });
            r.footerProps.onShowAnswer();
            assert.deepStrictEqual(calls, [['b', { optionIndex: 0 }]]);

            // 5. Post-submit FAILED: eT renders Show answer; clicking calls A(false), X(), b(ans) in exact order
            r = renderQi({ u: 'FAILED', I: 'wrong' });
            const showBtn = findNodes(r.footerTree, n => n.t === 'button' && n.p?.children === 'Show answer');
            assert.strictEqual(showBtn.length, 1);
            showBtn[0].p.onClick();
            assert.deepStrictEqual(calls, [['A', false], ['X'], ['b', 1]]);

            // 6. Missing answer keys: onShowAnswer is undefined and Fill answer is NOT rendered
            r = renderQi({ h: { taskType: 'multiple_choice', allowMultiple: false, correctOptionIndexes: undefined, options: ['a', 'b'] } });
            assert.strictEqual(r.footerProps.onShowAnswer, undefined);
            assert.strictEqual(findNodes(r.footerTree, n => n.t === 'span' && n.p?.children === 'Fill answer').length, 0);

            // 7. Review / succeeded / skipped / submitting states: onShowAnswer is undefined
            assert.strictEqual(renderQi({ s: true }).footerProps.onShowAnswer, undefined);
            assert.strictEqual(renderQi({ u: 'SUCCEEDED', I: 'correct' }).footerProps.onShowAnswer, undefined);
            assert.strictEqual(renderQi({ u: 'SKIPPED', I: 'correct' }).footerProps.onShowAnswer, undefined);
            assert.strictEqual(renderQi({ g: true }).footerProps.onShowAnswer, undefined);

            // 8. showLearnWhy: false when N is undefined, true when non-empty; reverts to true + no onShowAnswer when toggled OFF
            assert.strictEqual(renderQi({ N: undefined }).footerProps.showLearnWhy, false);
            assert.strictEqual(renderQi({ N: 'Explanation text' }).footerProps.showLearnWhy, true);

            rt.s({ quizStudyHelper: false });
            r = renderQi({ N: undefined });
            assert.strictEqual(r.footerProps.showLearnWhy, true);
            assert.strictEqual(r.footerProps.onShowAnswer, undefined);
            assert.strictEqual(findNodes(r.footerTree, n => n.t === 'span' && n.p?.children === 'Fill answer').length, 0);
            """.trimIndent(),
        )
    }

    @Test
    fun `QuizStudyHelper Battle Area records server correctIndex, highlights known answers, previews drag-drop, and supports 1-tap fill`() {
        val report = JsChunkEngineTest.applyAllProductionRules()
        val bootOn = JsChunkEngineTest.fullBootstrapScript(startEnabled = true)
        val duelChunk = report.modifiedChunks.getValue("${CHUNKS_PREFIX}duel.js")

        runNodeVmTest(
            """
            reads = 0; store = {};
            const { box } = mkBox();
            vm.createContext(box);
            vm.runInContext(${quoteJs(bootOn)}, box);
            const rt = box.__w3sAkira;

            let nextSubmitResult = { correct: false, correctIndex: 2, xp: 0, explanation: 'why' };
            box.l = { memo: fn => fn };
            box.a = { jsx: (t, p) => ({ t, p }), jsxs: (t, p) => ({ t, p }), Fragment: 'Fragment' };
            box.x = { cn: (...cls) => cls.filter(Boolean).join(' ') };
            box.eL = 'LocateErrorLine';
            box.eI = { QuestionCodeBlock: 'QuestionCodeBlock' };
            box.ek = { OptionCard: 'OptionCard' };
            box.eN = { ExplanationDrawer: 'ExplanationDrawer' };
            box.W = { successHaptic: () => {}, errorHaptic: () => {} };
            box.C = { matchId: 'match-1' };
            box.z = 0;
            box.A = null;
            box.B = () => {};
            box.es = () => {};
            box.${'$'} = fn => fn([]);
            box.e = { submitAnswer: async () => nextSubmitResult };

            vm.runInContext(${quoteJs(duelChunk)}, box);
            const { eD, e${'$'}, ei } = vm.runInContext('({ eD, e${'$'}, ei })', box);

            const renderDuel = ({ question, picked = null, answered = null, busy = false, onPick = () => {} }) => {
              const shellTree = e${'$'}({ t: question, n: picked, o: answered, d: busy, p: onPick, w: false, I: false, E: () => {}, v: () => {}, j: false, A: false });
              const cardTree = question ? eD({ question, picked, answered, busy, onPick }) : null;
              return { shellTree, cardTree };
            };

            const qMcq = { qId: 'dq1', type: 'mcq', prompt: 'Pick 3rd', code: 'let x = 1;', language: 'js', options: ['opt0', 'opt1', 'opt2'] };

            // 1. Unseen question: all options default, no Fill known answer bar
            let r = renderDuel({ question: qMcq });
            let cards = findNodes(r.cardTree, n => n.t === 'OptionCard');
            assert.deepStrictEqual(cards.map(c => c.p.state), ['default', 'default', 'default']);
            assert.strictEqual(findNodes(r.shellTree, n => n.t === 'span' && n.p?.children === 'Fill known answer').length, 0);

            // 2. Submitting answer records server correctIndex in rt.duel
            box.A = qMcq;
            nextSubmitResult = { correct: false, correctIndex: 2, xp: 0, explanation: 'why' };
            await ei(0);
            assert.strictEqual(rt.duel.get(qMcq), 2);

            // 3. Re-encountering dq1 (and content-hash repeat dq1-repeat): highlights option 2, previews drag-drop, 1-tap fills
            const pickedCalls = [];
            r = renderDuel({ question: { ...qMcq, qId: 'dq1-repeat' }, onPick: idx => pickedCalls.push(idx) });
            cards = findNodes(r.cardTree, n => n.t === 'OptionCard');
            assert.deepStrictEqual(cards.map(c => c.p.state), ['default', 'default', 'correct']);
            assert.strictEqual(findNodes(r.shellTree, n => n.t === 'span' && n.p?.children === 'Known: Option 3').length, 1);
            const fillBtn = findNodes(r.shellTree, n => n.t === 'button' && findNodes(n, c => c.t === 'span' && c.p?.children === 'Fill known answer').length === 1);
            assert.strictEqual(fillBtn.length, 1);
            fillBtn[0].p.onClick();
            assert.deepStrictEqual(pickedCalls, [2]);

            // User-picked choice overrides known highlight state & drag-drop preview
            r = renderDuel({ question: qMcq, picked: 0 });
            cards = findNodes(r.cardTree, n => n.t === 'OptionCard');
            assert.deepStrictEqual(cards.map(c => c.p.state), ['selected', 'default', 'correct']);

            // Drag-drop preview substitutes known option into code.replace('___', ...), and respects picked override
            const qDrag = { qId: 'dd1', type: 'drag-drop', prompt: 'Fill blank', code: 'const x = ___;', language: 'js', options: ['10', '20', '30'] };
            rt.duel.set(qDrag, 2);
            r = renderDuel({ question: qDrag });
            let codeBlock = findNodes(r.cardTree, n => n.t === 'QuestionCodeBlock')[0];
            assert.strictEqual(codeBlock.p.code, 'const x = 30;');

            r = renderDuel({ question: qDrag, picked: 0 });
            codeBlock = findNodes(r.cardTree, n => n.t === 'QuestionCodeBlock')[0];
            assert.strictEqual(codeBlock.p.code, 'const x = 10;', 'Picked option 0 must override known drag-drop preview');

            // 4. locate-error-line: Known: Line 2, 1-tap calls onPick(1), and eL stateOf(1) === 'correct'
            const qLoc = { qId: 'loc-duel', type: 'locate-error-line', prompt: 'Find bug', code: 'a\nb\nc', language: 'js' };
            rt.duel.set(qLoc, 1);
            pickedCalls.length = 0;
            r = renderDuel({ question: qLoc, onPick: idx => pickedCalls.push(idx) });
            assert.strictEqual(findNodes(r.shellTree, n => n.t === 'span' && n.p?.children === 'Known: Line 2').length, 1);
            const locFillBtn = findNodes(r.shellTree, n => n.t === 'button' && findNodes(n, c => c.t === 'span' && c.p?.children === 'Fill known answer').length === 1);
            assert.strictEqual(locFillBtn.length, 1);
            locFillBtn[0].p.onClick();
            assert.deepStrictEqual(pickedCalls, [1]);
            const locComp = findNodes(r.cardTree, n => n.t === 'LocateErrorLine')[0];
            assert.strictEqual(locComp.p.stateOf(1), 'correct');
            assert.strictEqual(locComp.p.stateOf(0), 'default');

            // 5. Hidden when answered is truthy or busy is true
            r = renderDuel({ question: qMcq, answered: { correct: true, correctIndex: 2, picked: 2, xp: 10 } });
            assert.strictEqual(findNodes(r.shellTree, n => n.t === 'span' && n.p?.children === 'Fill known answer').length, 0);
            r = renderDuel({ question: qMcq, busy: true });
            assert.strictEqual(findNodes(r.shellTree, n => n.t === 'span' && n.p?.children === 'Fill known answer').length, 0);

            // 6. Toggle quizStudyHelper OFF: ei does not record, eD renders default, e$ hides Fill known answer bar
            rt.s({ quizStudyHelper: false });
            const qUnseenOff = { qId: 'dq-off', type: 'mcq', prompt: 'Off test', options: ['a', 'b'] };
            box.A = qUnseenOff;
            nextSubmitResult = { correct: true, correctIndex: 1, xp: 10, explanation: '' };
            await ei(1);
            assert.strictEqual(rt.duel.get(qUnseenOff), null, 'Toggling OFF must stop recording new duel answers');

            r = renderDuel({ question: qMcq });
            cards = findNodes(r.cardTree, n => n.t === 'OptionCard');
            assert.deepStrictEqual(cards.map(c => c.p.state), ['default', 'default', 'default']);
            assert.strictEqual(findNodes(r.shellTree, n => n.t === 'span' && n.p?.children === 'Fill known answer').length, 0);
            """.trimIndent(),
        )
    }
}
