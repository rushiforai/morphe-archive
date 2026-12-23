import cloudflare from '@cloudflare/oxlint-config';
import { defineConfig } from 'oxlint';

export default defineConfig({
  extends: [cloudflare],
  env: cloudflare.env,
  // migrations.mjs writes these from drizzle/.
  ignorePatterns: [...cloudflare.ignorePatterns, '*/src/migrations.ts'],
  options: {
    typeAware: true,
    // tsc checks the sources and the tests against their own tsconfigs in `npm run typecheck`.
    typeCheck: false,
  },
  categories: {
    correctness: 'error',
  },
  rules: {
    // `== null` matches null and undefined, which this code relies on.
    eqeqeq: ['error', 'always', { null: 'ignore' }],
    'no-empty': ['error', { allowEmptyCatch: true }],
    'vitest/expect-expect': [
      'error',
      { assertFunctionNames: ['expect', 'assert', 'assert.*', '*.until'] },
    ],
    'typescript/no-explicit-any': 'error',
    'typescript/no-unnecessary-condition': ['error', { allowConstantLoopConditions: true }],
    'typescript/no-unnecessary-boolean-literal-compare': 'error',
    'typescript/no-unnecessary-type-assertion': 'error',
    'typescript/no-unnecessary-type-conversion': 'error',
    'typescript/no-unsafe-argument': 'error',
    'typescript/no-unsafe-assignment': 'error',
    'typescript/no-unsafe-call': 'error',
    'typescript/no-unsafe-member-access': 'error',
    'typescript/no-unsafe-return': 'error',
    // Checks of built-in types, such as Uint8Array, need instanceof.
    '@nkzw/no-instanceof': 'off',
    // TypeScript checks namespace members, including the computed ones this rule cannot.
    'import/namespace': 'off',
    // valibot reads as v.*, and a module of prompts as prompts.*.
    'import/no-namespace': 'off',
    // React Native screens focus the input a screen opens for.
    'jsx-a11y/no-autofocus': 'off',
    // Hermes plugins compile against ES2020, which has no Object.hasOwn.
    'prefer-object-has-own': 'off',
    // Hermes plugins compile against ES2020, which has no Error cause.
    'preserve-caught-error': 'off',
    // Calls the rule takes for callbacks, such as done and next, are ordinary functions here.
    'promise/no-callback-in-promise': 'off',
    // Hermes has no iterator helpers, and filter then map reads plainly.
    'quality/no-array-filter-map': 'off',
    // Readers of JSON, such as a provider's answer or a backup, return unknown, and their callers check it.
    'quality/no-unknown-returns': 'off',
    // A record of unknown is what isRecord proves of JSON: each field is still checked where it is read.
    'quality/no-unsafe-dictionary-type': 'off',
    // Effects that run once for a screen's props leave them out on purpose.
    'react/exhaustive-deps': 'off',
    // Plugins keep the Crack hooks and routes they look up in module variables.
    'react/globals': 'off',
    // The findings were ref writes in event handlers, which the rule takes for writes during render.
    'react/immutability': 'off',
    // Screens that show elapsed time read the clock while a timer redraws them.
    'react/purity': 'off',
    // Components looked up from Crack during render are the same each time.
    'react/static-components': 'off',
    // A catch names what it holds, such as thrown or failure.
    'unicorn/catch-error-name': 'off',
    // Helpers stay beside the one test or component that uses them.
    'unicorn/consistent-function-scoping': 'off',
    // Hermes plugins compile against ES2020, which has no Array#at.
    'unicorn/prefer-at': 'off',
    // Hermes plugins compile against ES2020, which has no String#replaceAll.
    'unicorn/prefer-string-replace-all': 'off',
    // Hermes has no structuredClone.
    'unicorn/prefer-structured-clone': 'off',
    // TextDecoder and the native text calls name the encoding utf-8, its WHATWG label.
    'unicorn/text-encoding-identifier-case': 'off',
    'no-restricted-imports': [
      'error',
      {
        patterns: [
          {
            group: ['@master/icons', '@master/icons/**', '!@master/icons/data/native/*/sharp/*'],
            allowTypeImports: true,
            message:
              "Import one sharp drawing, as `import { master } from '@master/icons/data/native/24/sharp/<name>'`, and draw it with masterIcon from lib/crack.ts.",
          },
        ],
      },
    ],
  },
  overrides: [
    {
      // A global declaration file stops declaring globals once it has a top-level import, and a
      // global interface takes over an imported one only by extending it.
      files: ['**/*.d.ts'],
      rules: {
        'typescript/consistent-type-imports': ['error', { disallowTypeAnnotations: false }],
        'typescript/no-empty-object-type': ['error', { allowInterfaces: 'with-single-extends' }],
      },
    },
    {
      // React Native calls an async onPress and drops its promise, as it would for any handler.
      files: ['**/*.tsx'],
      rules: {
        'typescript/no-misused-promises': ['error', { checksVoidReturn: { attributes: false } }],
      },
    },
    {
      files: ['test/**', '*/test/**'],
      rules: {
        // Tests hand the plugins fakes of only what they use, and read what those recorded.
        'quality/no-chained-type-assertions': 'off',
        'react/display-name': 'off',
        'typescript/no-explicit-any': 'off',
        'typescript/no-non-null-assertion': 'off',
        'typescript/no-unsafe-argument': 'off',
        'typescript/no-unsafe-assignment': 'off',
        'typescript/no-unsafe-call': 'off',
        'typescript/no-unsafe-member-access': 'off',
        'typescript/no-unsafe-return': 'off',
        'typescript/no-unsafe-type-assertion': 'off',
      },
    },
  ],
});
