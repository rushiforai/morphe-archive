// @ts-check
import assert from 'node:assert/strict';
import { test } from 'node:test';
import { reviewSource } from '../../scripts/review-boundaries.mjs';

test('Java review distinguishes owning work from using helpers', () => {
  const file = 'Example.java';
  const focused = [
    'import android.database.sqlite.SQLiteDatabase;',
    'class ListView extends FrameLayout {',
    '  // Executors.newSingleThreadExecutor()',
    '  /* class Fake extends View {} */',
    '  String example = "new Thread().start()";',
    '  String data = """\n client.newCall() \n""";',
    '  void refresh() { repository.load(); }',
    '  static class RowData {}',
    '}',
  ].join('\n');
  assert.deepEqual(reviewSource(file, focused + '\n'.repeat(3000)), []);
  assert.match(reviewSource(file, 'class Panel extends View { Object worker = Executors.newFixedThreadPool(2); }')[0], /UI \+ worker lifecycle/);
  assert.match(reviewSource(file, 'class Store { void sync() { db.rawQuery(); client.newCall(); } }')[0], /storage \+ network/);
  assert.match(reviewSource(file, 'class Picker extends FrameLayout {}\nclass Preview extends ImageView {}')[0], /:2 defines Picker, Preview/);
});

test('Kotlin detects multiple views and patch wiring mixed with runtime work', () => {
  const file = 'Feature.kt';
  const ui = 'class A(ctx: Context) : View(ctx)\nclass B : FrameLayout(ctx)';
  assert.match(reviewSource(file, ui)[0], /:2 defines A, B/);
  assert.match(reviewSource(file, 'patch { extendWith("x"); db.rawQuery(sql, null) }')[0], /storage \+ patch wiring/);
  assert.deepEqual(reviewSource(file, 'patch { addInstructions("""fetch(url); db.rawQuery()""") }'), []);
});

test('tooling prompts skip example strings and normal test setup', () => {
  const fixture = 'fs.writeFileSync(file, body); spawnSync(command, args);';
  assert.deepEqual(reviewSource('tests/demo.test.mjs', fixture), []);
  assert.match(reviewSource('release.mjs', fixture)[0], /file writes \+ child processes/);
  assert.deepEqual(reviewSource('sample.mjs', 'fetch(url); // fs.writeFileSync(file, body)'), []);
  assert.deepEqual(reviewSource('example.sh', '# wget url\n echo "curl url"\n adb install app.apk'), []);
  assert.match(reviewSource('tools.cjs', 'fetch(url); document.querySelector(el);')[0], /network \+ browser UI/);
});
