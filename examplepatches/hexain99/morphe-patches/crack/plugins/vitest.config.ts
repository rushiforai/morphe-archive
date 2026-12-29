import { join } from 'node:path';
import { vite as tempura } from 'tempura/plugins';
import { defineConfig, type Plugin } from 'vitest/config';
import type { Vitest } from 'vitest/node';
import { buildPlugins } from './build.mjs';

const BUILT = '\0virtual:built-plugins';

/**
 * Every plugin, built together as the Gradle build builds them, as the module
 * `virtual:built-plugins`: built when a test first imports it, once for all the test files of a
 * run. In watch mode a change to a file it was built from builds it again, and the tests that
 * import it run again.
 */
function builtPlugins(): Plugin {
  let vitest: Vitest | undefined;
  let build: ReturnType<typeof buildPlugins> | undefined;
  let sources = new Set<string>();
  return {
    name: 'built-plugins',
    configureVitest(context) {
      vitest = context.vitest;
    },
    resolveId: (id) => (id === BUILT.slice(1) ? BUILT : undefined),
    async load(id) {
      if (id !== BUILT) return undefined;
      const built = await (build ??= buildPlugins());
      const files = Object.values(built.modules)
        .flat()
        .filter((file) => file.startsWith('/') && !file.includes('/node_modules/'));
      sources = new Set([join(import.meta.dirname, 'build.mjs'), ...files]);
      sources.forEach((file) => this.addWatchFile(file));
      return `export default ${JSON.stringify(built)};`;
    },
    watchChange(file) {
      if (!sources.has(file)) return;
      build = undefined;
      vitest?.invalidateFile(BUILT);
    },
  };
}

/**
 * PALACE_TEST_REPORT, which the CI job sets, also measures coverage and writes the results as JSON
 * and JUnit XML into .vitest/, for the report on the build page (scripts/test-report.mjs).
 */
const report = Boolean(process.env.PALACE_TEST_REPORT);

export default defineConfig({
  plugins: [tempura.transform(), builtPlugins()],
  test: {
    setupFiles: ['test/setup.ts'],
    unstubGlobals: true,
    // Coverage slows the tests that compute much, such as the encryption of a backup, several times over.
    testTimeout: report ? 120_000 : 30_000,
    reporters: report ? ['default', 'json', 'junit'] : ['default'],
    // The sources call each other through the getters of Vite's modules, which Vitest warns of in
    // every benchmark. They cost each run the same, so the numbers still compare from run to run.
    benchmark: { suppressExportGetterWarnings: true },
    coverage: {
      enabled: report,
      provider: 'v8',
      include: ['lib/**', '*/src/**'],
      reporter: ['text-summary', 'html', 'json-summary'],
    },
  },
});
