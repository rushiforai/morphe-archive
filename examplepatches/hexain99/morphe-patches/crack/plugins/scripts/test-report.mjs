// Writes what a run of the plugin tests found as Markdown on stdout, for the build page:
//
//   node scripts/test-report.mjs
//
// It reads what Vitest writes when PALACE_TEST_REPORT is set (vitest.config.ts): the tests'
// results (.vitest/json/output.json), the coverage of the sources (coverage/coverage-summary.json),
// and the benchmarks' results (.vitest/json/bench.json, from `npm run bench -- --reporter=json
// --outputFile=.vitest/json/bench.json`). A file that is missing leaves its part out.
import { existsSync, readFileSync } from 'node:fs';
import { dirname, join, relative } from 'node:path';
import { fileURLToPath } from 'node:url';

const root = join(dirname(fileURLToPath(import.meta.url)), '..');
const read = (path) =>
  existsSync(join(root, path)) ? JSON.parse(readFileSync(join(root, path), 'utf8')) : undefined;
const file = (path) => relative(root, path);
const percent = (covered, total) => (total ? `${((100 * covered) / total).toFixed(1)}%` : '–');
const table = (head, rows) =>
  [
    `| ${head.join(' | ')} |`,
    `| ${head.map((_, at) => (at ? '--:' : '---')).join(' | ')} |`,
    ...rows.map((row) => `| ${row.join(' | ')} |`),
  ].join('\n');
/** One line of a failure, safe inside a list item. */
const firstLine = (message) =>
  (message.split('\n').find((line) => line.trim()) || '').trim().slice(0, 300).replaceAll('`', "'");

const SLOWEST = 5;
const parts = [];

const tests = read('.vitest/json/output.json');
if (tests) {
  const seconds =
    (tests.testResults.reduce((end, each) => Math.max(end, each.endTime), 0) - tests.startTime) /
    1000;
  const failed = tests.testResults.flatMap((each) =>
    each.assertionResults
      .filter((test) => test.status === 'failed')
      .map((test) => ({ ...test, file: file(each.name) })),
  );
  // A file that fails before its tests run, such as on an import, has no failed test of its own.
  const broken = tests.testResults.filter(
    (each) =>
      each.status === 'failed' && !each.assertionResults.some((test) => test.status === 'failed'),
  );
  const lines = [
    `### Palace plugin tests`,
    '',
    `${tests.numPassedTests} of ${tests.numTotalTests} tests passed in ${tests.numTotalTestSuites} files, in ${seconds.toFixed(1)} s.`,
  ];
  if (failed.length || broken.length) {
    lines.push('', '**Failed**', '');
    failed.forEach((test) =>
      lines.push(
        `- \`${test.file}\`: ${test.fullName}\n  \`${firstLine(test.failureMessages?.[0] || '')}\``,
      ),
    );
    broken.forEach((each) =>
      lines.push(`- \`${file(each.name)}\` did not run\n  \`${firstLine(each.message || '')}\``),
    );
  }
  const slowest = tests.testResults
    .map((each) => [file(each.name), each.endTime - each.startTime])
    .sort((a, b) => b[1] - a[1])
    .slice(0, SLOWEST);
  lines.push(
    '',
    `<details><summary>The ${SLOWEST} slowest files</summary>`,
    '',
    table(
      ['File', 'Time'],
      slowest.map(([name, ms]) => [`\`${name}\``, `${(ms / 1000).toFixed(2)} s`]),
    ),
    '',
    '</details>',
  );
  parts.push(lines.join('\n'));
}

const coverage = read('coverage/coverage-summary.json');
if (coverage) {
  // By the directory at the top: `lib`, or a plugin's ID.
  const groups = new Map();
  for (const [path, { lines }] of Object.entries(coverage)) {
    if (path === 'total') continue;
    const group = file(path).split('/')[0];
    const sum = groups.get(group) || { covered: 0, total: 0 };
    groups.set(group, { covered: sum.covered + lines.covered, total: sum.total + lines.total });
  }
  const rows = [...groups]
    .sort(([a], [b]) => a.localeCompare(b))
    .map(([group, { covered, total }]) => [
      `\`${group}\``,
      `${covered} / ${total}`,
      percent(covered, total),
    ]);
  const { lines, branches, functions } = coverage.total;
  parts.push(
    [
      `### Coverage of the plugins' sources`,
      '',
      `${percent(lines.covered, lines.total)} of lines, ${percent(branches.covered, branches.total)} of branches, and ${percent(functions.covered, functions.total)} of functions ran in tests that import the sources. A test that runs a built plugin covers none here, since the build is not mapped back to its sources.`,
      '',
      '<details><summary>Lines by plugin</summary>',
      '',
      table(['Sources', 'Lines covered', ''], rows),
      '',
      '</details>',
    ].join('\n'),
  );
}

const benchmarks = read('.vitest/json/bench.json');
if (benchmarks) {
  const rows = benchmarks.testResults.flatMap((each) =>
    each.assertionResults.flatMap((test) =>
      (test.benchmarks || []).flatMap((benchmark) =>
        benchmark.tasks.map((task) => [
          task.name,
          `${task.latency.mean.toFixed(4)} ms`,
          `${task.latency.p99.toFixed(4)} ms`,
          Math.round(task.throughput.mean).toLocaleString('en-US'),
          `±${task.latency.rme.toFixed(1)}%`,
        ]),
      ),
    ),
  );
  if (rows.length)
    parts.push(
      [
        `### Benchmarks`,
        '',
        `On this build's agent, so compare them with care across builds.`,
        '',
        table(['Benchmark', 'Mean', 'p99', 'Runs per second', 'Error'], rows),
      ].join('\n'),
    );
}

console.log(parts.join('\n\n'));
