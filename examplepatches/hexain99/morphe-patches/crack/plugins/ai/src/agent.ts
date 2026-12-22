// A model that calls tools until it is done: the AI SDK's generateText (ai-sdk.dev) on the model of
// a connection (sdk.ts).
import { AbortError, type AbortSignalLike } from '@azure/abort-controller';
import { generateText, isLoopFinished, jsonSchema, tool, type ToolSet } from 'ai';
import { errorMessage } from '../../lib/util.ts';
import { cancelled, isError, logged, missingConnection, unreadable } from './call.ts';
import { CODEX_INSTRUCTIONS } from './codex.ts';
import { type Credential, normalizeOpenAIFormat } from './credentials.ts';
import type { AiFeatureRef } from './features.ts';
import { reasoningFor, reasoningShapes, type Usage } from './generate.ts';
import { type CustomModel, defaultModel } from './models.ts';
import type { Renew } from './renew.ts';
import type { AiError, AiResult } from './result.ts';
import { nothingSent, reportedUsage, sdkModel } from './sdk.ts';

/** A tool the model may call. */
export interface AgentTool {
  /** What it does and when to call it, for the model. */
  description: string;
  /** The JSON Schema of its input, an object. The model is told it; the input is not checked against it. */
  parameters: Record<string, unknown>;
  /**
   * Runs the tool. What it resolves to goes back to the model as JSON. A rejection goes back as an
   * error the model can act on, so reject with a message that says what to do differently.
   */
  execute(input: unknown): unknown;
}

export interface AgentOptions {
  /** The ID of the stored credential to call with. Its provider is the one called. */
  credential: string;
  /** Default: the provider's fast model. An OpenAI-compatible server has no default. */
  model?: string;
  /** How hard the model is to think, and the thinking tokens for "budget", as `generate` takes them. */
  reasoning?: string;
  reasoningBudget?: number;
  /** The system prompt. */
  instructions?: string;
  tools: Record<string, AgentTool>;
  /** How often a request that failed and may succeed later is sent again. Default 1. */
  maxRetries?: number;
  temperature?: number;
  maxOutputTokens?: number;
  signal?: AbortSignalLike | null;
  /** Per request. Default 90 seconds. */
  timeoutMs?: number;
  /** The registered feature the run is made for, which the session's usage counts its answers under. */
  feature?: AiFeatureRef;
}

/** What a run that finished came to. */
export interface AgentRun {
  /** What the model said last. */
  text: string;
  /** How many requests the model answered. */
  steps: number;
  /** How many tool calls ran, failed ones included. */
  toolCalls: number;
  /** Why the last request ended: "stop", "length", and so on. */
  finishReason?: string;
}

/**
 * Runs the tool loop. Like the plugin's other calls it resolves to an `AiResult` and never rejects,
 * and `usage` has the tokens of every answered request either way. Tools that ran before a failure
 * have run, so a caller that must not keep half a run has its tools change a draft, and keeps the
 * draft only when the run succeeded.
 */
export type Agent = (prompt: string, opts: AgentOptions) => Promise<AiResult<AgentRun>>;

/** One thing the model wrote, whole however many parts it came in, or a tool gave back. `id` pairs a call with its result or error. */
export type TranscriptEntry =
  | { type: 'text' | 'reasoning'; text: string }
  | { type: 'tool-call'; id: string; tool: string; input: unknown }
  | { type: 'tool-result'; id: string; tool: string; output: unknown }
  | { type: 'tool-error'; id: string; tool: string; error: string };

/** What was said in one run. It grows while the run goes on, and holds no key or token. */
export interface AgentTranscript {
  /** Unique among the runs since the app started. */
  readonly id: number;
  /** The ID of the connection, and the feature the run was made for. */
  readonly credential: string;
  readonly feature?: AiFeatureRef;
  /** The model as the run's usage names it, once the connection gave one. */
  readonly model?: string;
  readonly instructions?: string;
  readonly prompt: string;
  /** In the order they came, so the results of calls made together may come in another order than the calls. */
  readonly entries: readonly TranscriptEntry[];
  /** When the run started and ended, in milliseconds since the epoch. */
  readonly startedAt: number;
  readonly endedAt?: number;
  /** Why the run failed, when it did. */
  readonly error?: AiError;
}

/** The caller's signal as the SDK reads one: with a `reason` and `throwIfAborted()`, which Crack's lacks. */
function sdkSignal(signal: AbortSignalLike) {
  const reason = new AbortError('aborted');
  return {
    get aborted() {
      return signal.aborted;
    },
    reason,
    throwIfAborted() {
      if (signal.aborted) throw reason;
    },
    addEventListener: (type: 'abort', listener: (event: unknown) => void) =>
      signal.addEventListener(type, listener),
    removeEventListener: (type: 'abort', listener: (event: unknown) => void) =>
      signal.removeEventListener(type, listener),
  };
}

/** The caller's tools as the SDK's, each call counted with `called`. */
function sdkTools(tools: AgentOptions['tools'], called: () => void): ToolSet {
  return Object.fromEntries(
    Object.entries(tools).map(([name, each]) => [
      name,
      tool({
        description: each.description,
        inputSchema: jsonSchema(each.parameters),
        execute: async (input: unknown) => {
          called();
          return (await each.execute(input)) ?? null;
        },
      }),
    ]),
  );
}

/**
 * `stored` gives the credential with an ID as it is when a call starts, and `renew` a ChatGPT or
 * Antigravity sign-in a new access token. `warn` is told what a provider said when it refused a
 * request, which the result leaves out. `record` gets each run's transcript as the run starts.
 */
export function createAgent(
  fetch: typeof globalThis.fetch,
  stored: (id: string) => Credential | undefined,
  renew: Renew,
  options: {
    customModels?: () => readonly CustomModel[];
    warn?: (message: string) => void;
    record?: (transcript: AgentTranscript) => void;
  } = {},
): Agent {
  const { warn = () => {}, record = () => {} } = options;
  let runs = 0;
  return async (prompt, opts) => {
    const entries: TranscriptEntry[] = [];
    const transcript: { -readonly [K in keyof AgentTranscript]: AgentTranscript[K] } = {
      id: ++runs,
      credential: opts.credential,
      feature: opts.feature,
      instructions: opts.instructions,
      prompt,
      entries,
      startedAt: Date.now(),
    };
    record(transcript);
    const usage: Usage[] = [];
    const sent = nothingSent();
    // A request that failed was sent again, unless the run ended with it.
    const retries = () => sent.resent + sent.failures - (sent.failure ? 1 : 0);
    const failed = (error: AiError): AiResult<AgentRun> => {
      transcript.error = error;
      transcript.endedAt = Date.now();
      return { ok: false, error, usage, retries: retries() };
    };

    const credential = stored(opts.credential);
    if (!credential) return failed(missingConnection());
    const { signal } = opts;
    if (signal?.aborted) return failed(cancelled());
    if (credential.provider === 'openai' && normalizeOpenAIFormat(credential.format) === 'custom')
      return failed({
        code: 'unsupported-operation',
        message: '이 OpenAI 호환 형식은 도구 호출을 지원하지 않음. Chat Completions 형식을 쓸 것',
        retryable: false,
      });
    const reasoning = reasoningFor(opts, credential, options.customModels?.() ?? []);
    const made = sdkModel(
      {
        fetch,
        timeoutMs: opts.timeoutMs ?? 90000,
        signal,
        credential,
        model: opts.model,
        effort: reasoning.effort,
        renew,
        warn,
      },
      sent,
    );
    if (isError(made)) return failed(made);
    transcript.model = made.id;

    // A run that asks for no reasoning states none, so the model thinks as it does by itself.
    const shapes: ReturnType<typeof reasoningShapes> =
      (opts.reasoning ?? (opts.reasoningBudget == null ? 'default' : 'budget')) === 'default'
        ? [{ optional: false }]
        : reasoningShapes(credential, opts.model || defaultModel(credential.provider), reasoning);
    let toolCalls = 0;
    const run = async ({
      providerOptions,
    }: (typeof shapes)[number]): Promise<AiResult<AgentRun>> => {
      const { text, steps, finishReason } = await generateText({
        model: made.model,
        // Codex's backend stores nothing, so the model's reasoning goes back to it with each step, and it takes instructions only as a field.
        ...(credential.provider === 'codex'
          ? {
              providerOptions: {
                openai: {
                  ...providerOptions?.openai,
                  store: false,
                  include: ['reasoning.encrypted_content'],
                  instructions: opts.instructions || CODEX_INSTRUCTIONS,
                },
              },
            }
          : { instructions: opts.instructions, providerOptions }),
        tools: sdkTools(opts.tools, () => toolCalls++),
        stopWhen: isLoopFinished(),
        maxRetries: Math.max(0, Math.floor(opts.maxRetries ?? 1)),
        temperature: opts.temperature,
        maxOutputTokens: opts.maxOutputTokens,
        // Not the step's own content: a step that is aborted while its tools run never finishes.
        onLanguageModelCallEnd({ content }) {
          // A provider gives one text in several parts: each chunk of an Antigravity stream is one.
          let said: { type: 'text' | 'reasoning'; text: string } | undefined;
          for (const part of content) {
            if (part.type === 'text' || part.type === 'reasoning') {
              if (!part.text) continue;
              if (said?.type === part.type) {
                // The parts of an OpenAI Responses answer are paragraphs, other providers' pieces of one text.
                said.text += (part.providerMetadata?.openai ? '\n\n' : '') + part.text;
              } else {
                said = { type: part.type, text: part.text };
                entries.push(said);
              }
            } else if (part.type === 'tool-call') {
              said = undefined;
              const call = { id: part.toolCallId, tool: part.toolName };
              entries.push({ type: 'tool-call', ...call, input: part.input });
              // A call of no known tool, or with input that is no JSON, runs nothing.
              if (part.invalid)
                entries.push({ type: 'tool-error', ...call, error: errorMessage(part.error) });
            }
          }
        },
        onToolExecutionEnd({ toolCall, toolOutput }) {
          const call = { id: toolCall.toolCallId, tool: toolCall.toolName };
          entries.push(
            toolOutput.type === 'tool-error'
              ? { type: 'tool-error', ...call, error: errorMessage(toolOutput.error) }
              : { type: 'tool-result', ...call, output: toolOutput.output },
          );
        },
        onStepFinish({ usage: step }) {
          usage.push(reportedUsage(made.id, step));
        },
        prompt,
        // oxlint-disable-next-line typescript/no-unnecessary-type-assertion -- Node.js's AbortSignal, which the tests are checked against, has more
        ...(signal ? { abortSignal: sdkSignal(signal) as never } : {}),
      });
      transcript.endedAt = Date.now();
      return {
        ok: true,
        value: { text, steps: steps.length, toolCalls, finishReason },
        usage,
        retries: retries(),
      };
    };
    for (let index = 0; ; index++) {
      const shape = shapes[index];
      try {
        return await run(shape);
      } catch (error) {
        if (signal?.aborted) return failed(cancelled());
        // Only the first request may be refused for how it states the reasoning: no tool has run yet.
        if (
          sent.failure?.status === 400 &&
          shape.optional &&
          !usage.length &&
          index < shapes.length - 1
        ) {
          sent.failure = undefined;
          sent.failures--;
          continue;
        }
        if (sent.failure) return failed(sent.failure);
        warn(`The tool loop failed: ${logged(errorMessage(error))}`);
        return failed(unreadable());
      }
    }
  };
}
