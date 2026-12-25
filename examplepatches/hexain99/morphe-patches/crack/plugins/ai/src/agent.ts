// A model that calls tools until it is done. PocketFlow (github.com/The-Pocket/PocketFlow-Typescript)
// runs the loop as a flow of three nodes: the model is asked, its tool calls run, and it is asked
// again with their results, until it calls none. The requests are those of a connection's model
// (provider.ts), sent again when they fail by call.ts, so a tool never runs twice for one call.
import type { AbortSignalLike } from '@azure/abort-controller';
import { Flow, Node } from 'pocketflow';
import { errorMessage } from '../../lib/util.ts';
import {
  cancelled,
  isError,
  logged,
  missingConnection,
  retrying,
  unreadable,
  unusable,
} from './call.ts';
import type { Credential } from './credentials.ts';
import type { AiFeatureRef } from './features.ts';
import type { Usage } from './generate.ts';
import type { CustomModel } from './models.ts';
import { textOf } from './protocol.ts';
import type { Answer, Said, ToolOutcome } from './protocol.ts';
import { providerModel } from './provider.ts';
import type { Renew } from './renew.ts';
import type { Shape } from './request.ts';
import type { AiError, AiResult } from './result.ts';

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
  /**
   * The calls of one answer run one after another, in the order the model made them, so a tool sees
   * what the calls before it did.
   */
  tools: Record<string, AgentTool>;
  /**
   * How often a request that failed and may succeed later is sent again. Default 1. That includes a
   * ChatGPT or Antigravity sign-in's stream that fails or breaks off before its end. Any other
   * answer that was refused, filtered, or broken off by a provider's error ends the run instead.
   */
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
  /** In the order they came: the calls of one answer, then their results. */
  readonly entries: ReadonlyArray<TranscriptEntry>;
  /** When the run started and ended, in milliseconds since the epoch. */
  readonly startedAt: number;
  readonly endedAt?: number;
  /** Why the run failed, when it did. */
  readonly error?: AiError;
}

/** A call of one answer, with why it runs nothing when it cannot. */
type Call = Extract<Said, { type: 'call' }> & { problem?: string };

/** Gives a node's action as what its `exec` resolved to. */
const acted = async (_shared: unknown, _prepared: unknown, action: string) => action;

/**
 * `stored` gives the credential with an ID as it is when a call starts, and `renew` a ChatGPT or
 * Antigravity sign-in a new access token. `backoffMs` is the wait before a request is first sent
 * again, which doubles with each time after it. `warn` is told what a provider said when it refused
 * a request, which the result leaves out. `record` gets each run's transcript as the run starts,
 * and `changed` is called each time one has grown or its run has ended.
 */
export function createAgent(
  fetch: typeof globalThis.fetch,
  stored: (id: string) => Credential | undefined,
  renew: Renew,
  options: {
    backoffMs?: number;
    customModels?: () => ReadonlyArray<CustomModel>;
    warn?: (message: string) => void;
    record?: (transcript: AgentTranscript) => void;
    changed?: () => void;
  } = {},
): Agent {
  const { backoffMs = 2000, warn = () => {}, record = () => {}, changed = () => {} } = options;
  let runs = 0;
  return async (prompt, opts) => {
    const entries: Array<TranscriptEntry> = [];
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
    const usage: Array<Usage> = [];
    let retries = 0;
    const failed = (error: AiError): AiResult<AgentRun> => {
      transcript.error = error;
      transcript.endedAt = Date.now();
      changed();
      return { ok: false, error, usage, retries };
    };

    const credential = stored(opts.credential);
    if (!credential) {
      return failed(missingConnection());
    }
    const { signal } = opts;
    if (signal?.aborted) {
      return failed(cancelled());
    }
    const made = providerModel({
      credential,
      customModels: options.customModels?.() ?? [],
      fetch,
      timeoutMs: opts.timeoutMs ?? 90_000,
      signal,
      model: opts.model,
      reasoning: opts.reasoning,
      reasoningBudget: opts.reasoningBudget,
      renew,
      warn,
      resent: () => {
        retries++;
      },
    });
    if (isError(made)) {
      return failed(made);
    }
    if (made.toolless) {
      return failed({ code: 'unsupported-operation', message: made.toolless, retryable: false });
    }
    transcript.model = made.id;
    changed();

    // A run that asks for no reasoning states none, so the model thinks as it does by itself.
    const shapes: Array<Pick<Shape, 'optional' | 'reasoning'>> =
      (opts.reasoning ?? (opts.reasoningBudget == null ? 'default' : 'budget')) === 'default'
        ? [{ optional: false }]
        : made.request({ json: false }).shapes;
    const instructions = opts.instructions || made.instructions;
    const system = instructions ? [instructions] : [];
    const tools = Object.entries(opts.tools).map(([name, { description, parameters }]) => ({
      name,
      description,
      parameters,
    }));
    const limit = Math.max(0, Math.floor(opts.maxRetries ?? 1));

    const turns = made.protocol.start(prompt);
    let shape = 0;
    let steps = 0;
    let toolCalls = 0;
    let calls: Array<Call> = [];
    let last: Answer | undefined;
    let error: AiError | undefined;

    /** Asks the model with the conversation so far, and notes what it said. */
    const model = new Node();
    model.exec = async () => {
      for (;;) {
        const { reasoning: stated } = shapes[shape];
        const asked = await retrying(
          async () => {
            const answered = await made.ask(
              {
                system,
                temperature: opts.temperature,
                maxOutputTokens: opts.maxOutputTokens,
                tools,
                reasoning: stated,
              },
              turns,
            );
            return isError(answered) ? answered : { value: answered };
          },
          { limit, backoffMs, maxBackoffMs: 10 * backoffMs, signal, usage },
        );
        retries += asked.retries;
        if (!asked.ok) {
          // Only the first request may be refused for how it states the reasoning: no tool has run yet.
          if (
            asked.error.status === 400 &&
            shapes[shape].optional &&
            !steps &&
            shape < shapes.length - 1
          ) {
            shape++;
            continue;
          }
          error = asked.error;
          return 'done';
        }
        last = asked.value.answer;
        steps++;
        usage.push({ model: made.id, ...last.usage });
        calls = [];
        // A provider gives one text in several parts: each chunk of an Antigravity stream is one.
        let said: { type: 'text' | 'reasoning'; text: string } | undefined;
        for (const part of last.said) {
          if (part.type !== 'call') {
            if (!part.text) {
              continue;
            }
            if (said?.type === part.type) {
              said.text += made.protocol.joiner + part.text;
            } else {
              said = { type: part.type, text: part.text };
              entries.push(said);
            }
            continue;
          }
          said = undefined;
          const call = { id: part.id, tool: part.name };
          entries.push({ type: 'tool-call', ...call, input: part.input });
          // A call of no known tool, or with input that is no JSON, runs nothing.
          const problem = part.invalid
            ? `Invalid input for tool ${part.name}: the input is not JSON.`
            : Object.prototype.hasOwnProperty.call(opts.tools, part.name)
              ? undefined
              : `Model tried to call unavailable tool '${part.name}'. Available tools: ${Object.keys(opts.tools).join(', ')}.`;
          if (problem) {
            entries.push({ type: 'tool-error', ...call, error: problem });
          }
          calls.push({ ...part, problem });
        }
        // Before any of its calls runs: those of a refused answer are not to be run.
        error = unusable(last, asked.value.status);
        if (error) {
          if (last.refusal) {
            warn(`The model refused: ${logged(last.refusal)}`);
          }
          return 'done';
        }
        turns.push(...last.turns);
        changed();
        return calls.length ? 'tools' : 'done';
      }
    };
    model.post = acted;

    /** Runs the calls of the model's answer one after another, and gives it their outcomes. */
    const tool = new Node();
    tool.exec = async () => {
      const outcomes: Array<ToolOutcome> = [];
      for (const { id, name, input, problem } of calls) {
        if (problem) {
          outcomes.push({ id, name, error: problem });
          continue;
        }
        toolCalls++;
        try {
          const output = (await opts.tools[name].execute(input)) ?? null;
          entries.push({ type: 'tool-result', id, tool: name, output });
          outcomes.push({ id, name, output });
        } catch (thrown) {
          entries.push({ type: 'tool-error', id, tool: name, error: errorMessage(thrown) });
          outcomes.push({ id, name, error: String(thrown) });
        }
        changed();
        if (signal?.aborted) {
          error = cancelled();
          return 'done';
        }
      }
      turns.push(...made.protocol.results(outcomes));
      return 'model';
    };
    tool.post = acted;

    const finish = new Node();
    model.on('tools', tool).on('done', finish);
    tool.on('model', model).on('done', finish);

    try {
      await new Flow(model).run(undefined);
    } catch (thrown) {
      if (signal?.aborted) {
        return failed(cancelled());
      }
      warn(`The tool loop failed: ${logged(errorMessage(thrown))}`);
      return failed(unreadable());
    }
    if (error) {
      return failed(signal?.aborted ? cancelled() : error);
    }
    transcript.endedAt = Date.now();
    changed();
    return {
      ok: true,
      value: { text: last ? textOf(last) : '', steps, toolCalls, finishReason: last?.ended },
      usage,
      retries,
    };
  };
}
