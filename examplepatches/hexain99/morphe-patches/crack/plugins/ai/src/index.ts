// The Palace plugin: the credentials of the model providers, which the user enters in this plugin's
// own settings, and the requester that calls a provider with the one a call names. Plugins reach it
// with getAi() (api.ts); the patches that embed such a plugin embed this one too.
import { keepRunning } from '../../lib/background.ts';
import { nativeBinary } from '../../lib/binary.ts';
import { pluginDocuments } from '../../lib/documents.ts';
import { nativeUserFiles } from '../../lib/user-files.ts';
import { migrations } from './migrations.ts';
import { createAi } from './ai.ts';
import type { Ai } from './api.ts';
import { connectionGroups } from './connections.ts';
import { isProvider } from './credentials.ts';
import { decisionModels, decisionProviderOf, defaultDecisionModel } from './decide.ts';
import { defaultModel, providerModelIds, providerModels } from './models.ts';
import { createPicker } from './picker.tsx';
import { effectiveReasoning } from './reasoning.ts';
import { installSettingsUi } from './ui.tsx';

palace.plugin({
  id: 'ai',
  name: 'AI connections',

  init({ db, expose, logger, onCleanup }) {
    const ai = createAi({
      documents: pluginDocuments(db, migrations),
      fetch,
      crypto: {
        randomBytes: async (count) =>
          palace.native.base64Encode(await palace.native.randomBytes(count)),
        sha256: async (text) =>
          palace.native.base64Encode(
            await palace.native.sha256(await palace.native.utf8Encode(text)),
          ),
      },
      warn: (message) => logger.warn(message),
      files: { userFiles: nativeUserFiles(), binary: nativeBinary() },
    });
    const settings = installSettingsUi(ai);
    /** A model call keeps the app running, so leaving the app does not cut off the answer. However the call ends, it lets go. */
    const held =
      <Args extends Array<unknown>, Result>(call: (...args: Args) => Promise<Result>) =>
      async (...args: Args): Promise<Result> => {
        const hold = keepRunning('AI 응답을 기다리는 중');
        try {
          return await call(...args);
        } finally {
          hold.release();
        }
      };
    // Other plugins get the connections, the requester, and the helpers: not the credentials, and not
    // the means to change them.
    const api: Ai = {
      ready: ai.ready,
      connections: ai.connections,
      resolve: ai.resolve,
      models: ai.models,
      describeModel: ai.describeModel,
      offeredModel: ai.offeredModel,
      ...createPicker(ai, settings.openConnections),
      onChange: ai.onChange,
      registerFeatures: ai.registerFeatures,
      generate: held(ai.generate),
      agent: held(async (prompt, opts) => {
        await ai.ready;
        return ai.agent(prompt, opts);
      }),
      transcripts: ai.transcripts,
      decide: ai.decide,
      embed: ai.embed,
      providerModels: (provider) => providerModels(provider, undefined, ai.customModels()),
      providerModelIds: (provider) => providerModelIds(provider, ai.customModels()),
      defaultModel,
      reasoningOf: effectiveReasoning,
      isProvider,
      connectionGroups,
      decisionProviderOf,
      defaultDecisionModel,
      decisionModels,
    };
    expose(api);
    onCleanup(settings.remove);
  },
});
