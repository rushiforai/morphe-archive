// The four request and answer formats the providers speak: Gemini's generateContent, Anthropic's
// Messages, OpenAI's Chat Completions, and OpenAI's Responses. Each writes the body of a request
// from a conversation and reads an answer into what the model said, the tools it called, and the
// tokens it took. A conversation is kept in its format's own terms, so what a model sent goes back
// to it as it came: thinking with its signature, and encrypted reasoning. What a request asks is
// said once, in `Ask`, and each format puts it in its own fields: no caller names a provider's field.
//
// Nothing here sends anything (provider.ts). Each format has a schema of the fields of an answer
// that are read, and reading an answer that does not match it throws what is wrong and where: a
// field of another type than the format gives it, or a missing one that every answer has. Fields
// a server may leave out are optional, and those no schema names are not looked at.
import { uid } from 'uid/single';
import * as v from 'valibot';
import type { Usage } from './generate.ts';
import type { ThinkingConfig } from './reasoning.ts';
import { record } from './util.ts';

export type Format = 'gemini' | 'messages' | 'chat' | 'responses';

/** A tool as a model is told of it. `parameters` is the JSON Schema of its input. */
export interface ToolSpec {
  name: string;
  description: string;
  parameters: Record<string, unknown>;
}

/** How a request states its reasoning. A format writes what it has a field for, and nothing for the rest. */
export interface AskReasoning {
  /** Gemini: the thinking level or token budget. */
  thinkingConfig?: ThinkingConfig;
  /** The effort level, for the other formats. */
  effort?: string;
  /** Chat Completions: the effort goes in `reasoning.effort`, as OpenRouter documents it, in place of `reasoning_effort`. */
  nested?: boolean;
  /** Chat Completions: DeepSeek's switch that turns thinking on or off. */
  thinking?: boolean;
}

/** What one request asks, whichever format it is written in. A format leaves out what it has no field for. */
export interface Ask {
  model: string;
  /** The system prompts, in order. */
  system: Array<string>;
  temperature?: number;
  maxOutputTokens?: number;
  /** Asks for a JSON answer, in the format's own way. The Messages format has none. */
  json?: boolean;
  tools?: Array<ToolSpec>;
  reasoning?: AskReasoning;
  /** Gemini: asks it to block no answer for its content. */
  unfiltered?: boolean;
  /** Chat Completions: the name the token limit goes under. Default `max_tokens`. */
  tokenField?: 'max_tokens' | 'max_completion_tokens';
  /** Chat Completions: states that the answer is not to stream, for servers that stream unless told. */
  unstreamed?: boolean;
}

/** One thing a model said. A call whose input is no JSON is `invalid`, with the input as it came. */
export type Said =
  | { type: 'text' | 'reasoning'; text: string }
  | { type: 'call'; id: string; name: string; input: unknown; invalid?: true };

/** Why an answer ended, the same for every format. */
export type Ended = 'stop' | 'length' | 'content-filter' | 'tool-calls' | 'error' | 'other';

export interface Answer {
  /** In the order the answer has them. A text may come in several parts. */
  said: Array<Said>;
  /** What the model wrote in place of an answer when it declined, or ''. */
  refusal: string;
  /** Why the answer ended as the provider names it, or ''. */
  finishReason: string;
  ended: Ended;
  usage: Omit<Usage, 'model'>;
  /** The answer as the conversation's next turns. */
  turns: Array<unknown>;
}

/** The text of an answer, its parts joined as they came. */
export const textOf = (answer: Answer): string =>
  answer.said.map((said) => (said.type === 'text' ? said.text : '')).join('');

/** What a tool call came to: `error` is set when it failed. */
export interface ToolOutcome {
  id: string;
  name: string;
  output?: unknown;
  error?: string;
}

export interface Protocol {
  /** What joins the parts of one text: the parts of a Responses answer are paragraphs, other formats' pieces of one text. */
  joiner: string;
  /** A conversation that starts with the user's prompt. */
  start(prompt: string): Array<unknown>;
  body(ask: Ask, turns: ReadonlyArray<unknown>): Record<string, unknown>;
  read(body: Record<string, unknown>): Answer;
  /** The outcomes of an answer's calls, in the order of the calls, as the conversation's next turns. */
  results(outcomes: ReadonlyArray<ToolOutcome>): Array<unknown>;
}

/** A field a server may leave out or give as null. */
const optionalText = v.nullish(v.string());
const optionalCount = v.nullish(v.number());

const count = (value: number | null | undefined): number => value ?? 0;

/** An answer as its format's schema reads it. Throws what does not match the schema, and where. */
function checked<const TSchema extends v.GenericSchema>(
  schema: TSchema,
  body: unknown,
): v.InferOutput<TSchema> {
  const result = v.safeParse(schema, body);
  if (!result.success) {
    throw new Error(v.summarize(result.issues));
  }
  return result.output;
}

function counted(
  inTok: number | null | undefined,
  outTok: number | null | undefined,
  more: Partial<Omit<Usage, 'model'>> = {},
): Omit<Usage, 'model'> {
  return {
    inTok: count(inTok),
    outTok: count(outTok),
    tokens: inTok == null && outTok == null ? 'unknown' : 'reported',
    cacheHitTok: 0,
    cacheMissTok: 0,
    ...more,
  };
}

/** A call's input from the JSON text a format gives it as. */
function inputOf(json: unknown): { input: unknown; invalid?: true } {
  if (typeof json !== 'string') {
    return { input: json ?? {} };
  }
  if (!json.trim()) {
    return { input: {} };
  }
  try {
    return { input: JSON.parse(json) as unknown };
  } catch {
    return { input: json, invalid: true };
  }
}

/** A tool's outcome as the text a format takes. */
const outcomeText = ({ output, error }: ToolOutcome): string =>
  error ?? (typeof output === 'string' ? output : JSON.stringify(output ?? null));

/** Asks Gemini to block no answer for its content. */
const SAFETY = [
  { category: 'HARM_CATEGORY_HARASSMENT', threshold: 'BLOCK_NONE' },
  { category: 'HARM_CATEGORY_HATE_SPEECH', threshold: 'BLOCK_NONE' },
  { category: 'HARM_CATEGORY_SEXUALLY_EXPLICIT', threshold: 'BLOCK_NONE' },
  { category: 'HARM_CATEGORY_DANGEROUS_CONTENT', threshold: 'BLOCK_NONE' },
  { category: 'HARM_CATEGORY_CIVIC_INTEGRITY', threshold: 'BLOCK_NONE' },
];

const GEMINI_ENDED: Partial<Record<string, Ended>> = {
  MAX_TOKENS: 'length',
  SAFETY: 'content-filter',
  RECITATION: 'content-filter',
  BLOCKLIST: 'content-filter',
  PROHIBITED_CONTENT: 'content-filter',
  SPII: 'content-filter',
  IMAGE_SAFETY: 'content-filter',
  LANGUAGE: 'content-filter',
  MODEL_ARMOR: 'content-filter',
  ESCALATION: 'content-filter',
  PUP_LIMITED_DISABLED: 'content-filter',
  MALFORMED_FUNCTION_CALL: 'error',
  MALFORMED_RESPONSE: 'error',
};

const GeminiAnswer = v.object({
  // An answer to a prompt Gemini blocked has no candidates.
  candidates: v.nullish(
    v.array(
      v.object({
        content: v.nullish(
          v.object({
            parts: v.nullish(
              v.array(
                // A part goes back to the model whole, with what is not read here.
                v.looseObject({
                  text: optionalText,
                  thought: v.nullish(v.boolean()),
                  thoughtSignature: optionalText,
                  functionCall: v.nullish(
                    v.looseObject({
                      id: optionalText,
                      name: v.string(),
                      args: v.optional(v.unknown()),
                    }),
                  ),
                }),
              ),
            ),
          }),
        ),
        finishReason: optionalText,
      }),
    ),
  ),
  promptFeedback: v.nullish(v.object({ blockReason: optionalText })),
  usageMetadata: v.nullish(
    v.object({
      promptTokenCount: optionalCount,
      candidatesTokenCount: optionalCount,
      toolUsePromptTokenCount: optionalCount,
      thoughtsTokenCount: optionalCount,
      cachedContentTokenCount: optionalCount,
    }),
  ),
});

const gemini: Protocol = {
  joiner: '',
  start: (prompt) => [{ role: 'user', parts: [{ text: prompt }] }],
  body({ system, temperature, maxOutputTokens, json, tools, reasoning, unfiltered }, turns) {
    const thinkingConfig = reasoning?.thinkingConfig ?? {};
    return {
      generationConfig: {
        ...(maxOutputTokens == null ? null : { maxOutputTokens }),
        ...(temperature == null ? null : { temperature }),
        ...(json ? { responseMimeType: 'application/json' } : null),
        ...(Object.keys(thinkingConfig).length ? { thinkingConfig } : null),
      },
      contents: turns,
      ...(system.length
        ? { systemInstruction: { parts: system.map((each) => ({ text: each })) } }
        : null),
      ...(unfiltered ? { safetySettings: SAFETY } : null),
      ...(tools?.length
        ? {
            tools: [
              {
                functionDeclarations: tools.map(({ name, description, parameters }) => ({
                  name,
                  description,
                  parametersJsonSchema: parameters,
                })),
              },
            ],
            toolConfig: { functionCallingConfig: { mode: 'AUTO' } },
          }
        : null),
    };
  },
  read(body) {
    const { candidates, promptFeedback, usageMetadata } = checked(GeminiAnswer, body);
    const candidate = candidates?.[0];
    const said: Array<Said> = [];
    const parts: Array<Record<string, unknown>> = [];
    for (const part of candidate?.content?.parts ?? []) {
      const { functionCall } = part;
      if (functionCall) {
        // Gemini 2.5 names no call, and a result is paired with its call by ID.
        const call = { ...functionCall, id: functionCall.id || uid(16) };
        said.push({
          type: 'call',
          id: call.id,
          name: functionCall.name,
          input: functionCall.args ?? {},
        });
        parts.push({ ...part, functionCall: call });
      } else if (typeof part.text === 'string') {
        if (!part.text && part.thoughtSignature == null) {
          continue;
        }
        said.push({ type: part.thought === true ? 'reasoning' : 'text', text: part.text });
        parts.push(part);
      } else {
        parts.push(part);
      }
    }
    const blocked = promptFeedback?.blockReason;
    const finishReason = blocked || (candidate?.finishReason ?? '');
    const usage = usageMetadata;
    return {
      said,
      refusal: '',
      finishReason,
      ended: blocked
        ? 'content-filter'
        : (GEMINI_ENDED[finishReason] ??
          (finishReason !== 'STOP'
            ? 'other'
            : said.some((each) => each.type === 'call')
              ? 'tool-calls'
              : 'stop')),
      usage:
        usage?.promptTokenCount == null && usage?.candidatesTokenCount == null
          ? counted(undefined, undefined)
          : counted(
              count(usage.promptTokenCount) + count(usage.toolUsePromptTokenCount),
              // Thinking counts as output.
              count(usage.candidatesTokenCount) + count(usage.thoughtsTokenCount),
              { cacheHitTok: count(usage.cachedContentTokenCount) },
            ),
      turns: parts.length ? [{ role: 'model', parts }] : [],
    };
  },
  results: (outcomes) => [
    {
      role: 'user',
      parts: outcomes.map(({ id, name, output, error }) => ({
        functionResponse: {
          id,
          name,
          response: error == null ? { name, content: output ?? null } : { name, error },
        },
      })),
    },
  ],
};

/** The most tokens a Claude model writes, for a request that sets no limit: the format requires one. */
function claudeMaxTokens(model: string): number {
  if (/claude-(?:fable|opus|sonnet|haiku)-5|claude-opus-4-[678]|claude-sonnet-4-6/.test(model)) {
    return 128_000;
  }
  if (/claude-opus-4-[01]/.test(model)) {
    return 32_000;
  }
  if (/claude-(?:opus|sonnet|haiku)-4/.test(model)) {
    return 64_000;
  }
  return 4096;
}

/** The Claude models that refuse a request with a temperature. */
const CLAUDE_WITHOUT_SAMPLING = /claude-(?:fable|opus|sonnet|haiku)-5|claude-opus-4-[78]/;

const MESSAGES_ENDED: Partial<Record<string, Ended>> = {
  end_turn: 'stop',
  stop_sequence: 'stop',
  pause_turn: 'stop',
  refusal: 'content-filter',
  tool_use: 'tool-calls',
  max_tokens: 'length',
  model_context_window_exceeded: 'length',
};

// A block goes back to the model whole, with what is not read here: a thinking block's signature.
const TextBlock = v.looseObject({ type: v.literal('text'), text: v.string() });
const ThinkingBlock = v.looseObject({ type: v.literal('thinking'), thinking: v.string() });
const ToolUseBlock = v.looseObject({
  type: v.literal('tool_use'),
  id: v.string(),
  name: v.string(),
  input: v.optional(v.unknown()),
});
const MessagesAnswer = v.object({
  content: v.array(
    v.variant('type', [
      TextBlock,
      ThinkingBlock,
      ToolUseBlock,
      // What is not read: redacted thinking, and the blocks of later versions of the format.
      v.looseObject({
        type: v.pipe(v.string(), v.notValues(['text', 'thinking', 'tool_use'])),
      }),
    ]),
  ),
  stop_reason: optionalText,
  usage: v.nullish(
    v.object({
      input_tokens: optionalCount,
      output_tokens: optionalCount,
      cache_creation_input_tokens: optionalCount,
      cache_read_input_tokens: optionalCount,
    }),
  ),
});

const messages: Protocol = {
  joiner: '',
  start: (prompt) => [{ role: 'user', content: [{ type: 'text', text: prompt }] }],
  body({ model, system, temperature, maxOutputTokens, tools, reasoning }, turns) {
    return {
      model,
      max_tokens: maxOutputTokens ?? claudeMaxTokens(model),
      ...(temperature == null || CLAUDE_WITHOUT_SAMPLING.test(model) ? null : { temperature }),
      ...(reasoning?.effort ? { output_config: { effort: reasoning.effort } } : null),
      ...(system.length ? { system: system.map((each) => ({ type: 'text', text: each })) } : null),
      messages: turns,
      ...(tools?.length
        ? {
            tools: tools.map(({ name, description, parameters }) => ({
              name,
              description,
              input_schema: parameters,
            })),
            tool_choice: { type: 'auto' },
          }
        : null),
    };
  },
  read(body) {
    const { content, stop_reason, usage } = checked(MessagesAnswer, body);
    const said: Array<Said> = [];
    for (const block of content) {
      if (v.is(TextBlock, block)) {
        said.push({ type: 'text', text: block.text });
      } else if (v.is(ThinkingBlock, block)) {
        said.push({ type: 'reasoning', text: block.thinking });
      } else if (v.is(ToolUseBlock, block)) {
        said.push({ type: 'call', id: block.id, name: block.name, ...inputOf(block.input) });
      }
    }
    const finishReason = stop_reason ?? '';
    return {
      said,
      refusal: '',
      finishReason,
      ended: MESSAGES_ENDED[finishReason] ?? 'other',
      usage: counted(
        usage?.input_tokens == null
          ? undefined
          : count(usage.input_tokens) +
              count(usage.cache_creation_input_tokens) +
              count(usage.cache_read_input_tokens),
        usage?.output_tokens,
        { cacheHitTok: count(usage?.cache_read_input_tokens) },
      ),
      turns: content.length ? [{ role: 'assistant', content }] : [],
    };
  },
  results: (outcomes) => [
    {
      role: 'user',
      content: outcomes.map((outcome) => ({
        type: 'tool_result',
        tool_use_id: outcome.id,
        content: outcomeText(outcome),
        ...(outcome.error == null ? null : { is_error: true }),
      })),
    },
  ],
};

const CHAT_ENDED: Partial<Record<string, Ended>> = {
  stop: 'stop',
  length: 'length',
  content_filter: 'content-filter',
  function_call: 'tool-calls',
  tool_calls: 'tool-calls',
  // OpenRouter's, then DeepSeek's.
  error: 'error',
  insufficient_system_resource: 'error',
  aborted: 'error',
};

const ChatAnswer = v.object({
  choices: v.array(
    v.object({
      message: v.object({
        content: v.nullish(
          v.union([
            v.string(),
            v.array(v.union([v.string(), v.object({ text: optionalText, content: optionalText })])),
          ]),
        ),
        // Some servers give a value that is no text, such as false, when the model did not decline.
        refusal: v.optional(v.unknown()),
        reasoning_content: optionalText,
        reasoning: optionalText,
        tool_calls: v.nullish(
          v.array(
            v.object({
              id: optionalText,
              function: v.object({
                name: v.string(),
                // The input as JSON text, or as the object itself.
                arguments: v.nullish(v.union([v.string(), record])),
              }),
            }),
          ),
        ),
      }),
      finish_reason: optionalText,
    }),
  ),
  usage: v.nullish(
    v.object({
      prompt_tokens: optionalCount,
      completion_tokens: optionalCount,
      prompt_cache_hit_tokens: optionalCount,
      prompt_cache_hit_token_count: optionalCount,
      prompt_cache_miss_tokens: optionalCount,
      prompt_cache_miss_token_count: optionalCount,
      prompt_tokens_details: v.nullish(v.object({ cached_tokens: optionalCount })),
      cost: optionalCount,
    }),
  ),
});

const chat: Protocol = {
  joiner: '',
  start: (prompt) => [{ role: 'user', content: prompt }],
  body(
    {
      model,
      system,
      temperature,
      maxOutputTokens,
      json,
      tools,
      reasoning: { effort, nested, thinking } = {},
      tokenField = 'max_tokens',
      unstreamed,
    },
    turns,
  ) {
    return {
      model,
      ...(maxOutputTokens == null ? null : { [tokenField]: maxOutputTokens }),
      ...(temperature == null ? null : { temperature }),
      ...(json ? { response_format: { type: 'json_object' } } : null),
      ...(unstreamed ? { stream: false } : null),
      ...(thinking == null ? null : { thinking: { type: thinking ? 'enabled' : 'disabled' } }),
      ...(!effort ? null : nested ? { reasoning: { effort } } : { reasoning_effort: effort }),
      messages: [...system.map((content) => ({ role: 'system', content })), ...turns],
      ...(tools?.length
        ? {
            tools: tools.map((each) => ({ type: 'function', function: each })),
            tool_choice: 'auto',
          }
        : null),
    };
  },
  read(body) {
    const { choices, usage } = checked(ChatAnswer, body);
    // A server may answer with no choice.
    const choice = choices.length ? choices[0] : undefined;
    const message = choice?.message;
    const answer =
      typeof message?.content === 'string'
        ? message.content
        : (message?.content ?? [])
            .map((part) => (typeof part === 'string' ? part : part.text || part.content || ''))
            .join('');
    const thought = message?.reasoning_content ?? message?.reasoning;
    const calls = (message?.tool_calls ?? []).map((call) => ({
      id: call.id || uid(16),
      name: call.function.name,
      json: call.function.arguments,
    }));
    const said: Array<Said> = [];
    if (thought) {
      said.push({ type: 'reasoning', text: thought });
    }
    if (answer) {
      said.push({ type: 'text', text: answer });
    }
    for (const { id, name, json } of calls) {
      said.push({ type: 'call', id, name, ...inputOf(json) });
    }
    const finishReason = choice?.finish_reason ?? '';
    return {
      said,
      refusal: typeof message?.refusal === 'string' ? message.refusal : '',
      finishReason,
      ended: CHAT_ENDED[finishReason] ?? 'other',
      usage: counted(usage?.prompt_tokens, usage?.completion_tokens, {
        cacheHitTok:
          count(usage?.prompt_cache_hit_tokens) ||
          count(usage?.prompt_cache_hit_token_count) ||
          count(usage?.prompt_tokens_details?.cached_tokens),
        cacheMissTok:
          count(usage?.prompt_cache_miss_tokens) || count(usage?.prompt_cache_miss_token_count),
        ...(usage?.cost != null && usage.cost >= 0 ? { cost: usage.cost } : null),
      }),
      turns:
        said.length || thought != null
          ? [
              {
                role: 'assistant',
                content: answer,
                // DeepSeek refuses a turn with calls that lacks the thinking it came with.
                ...(thought == null ? null : { reasoning_content: thought }),
                ...(calls.length
                  ? {
                      tool_calls: calls.map(({ id, name, json }) => ({
                        id,
                        type: 'function',
                        function: {
                          name,
                          arguments: inputOf(json).invalid
                            ? '{}'
                            : typeof json === 'string' && json.trim()
                              ? json
                              : JSON.stringify(json ?? {}),
                        },
                      })),
                    }
                  : null),
              },
            ]
          : [],
    };
  },
  results: (outcomes) =>
    outcomes.map((outcome) => ({
      role: 'tool',
      tool_call_id: outcome.id,
      content: outcomeText(outcome),
    })),
};

/** The models that reason whatever a request states, by their names: OpenAI's o-series and GPT-5 and later. */
const REASONING_MODEL = /^(?:o\d|gpt-[5-9]|codex)/i;

const ReasoningItem = v.looseObject({
  type: v.literal('reasoning'),
  id: optionalText,
  encrypted_content: optionalText,
  summary: v.nullish(v.array(v.looseObject({ text: optionalText }))),
});
const MessageItem = v.looseObject({
  type: v.literal('message'),
  content: v.nullish(
    v.array(
      v.union([
        v.string(),
        v.object({ type: optionalText, text: optionalText, refusal: optionalText }),
      ]),
    ),
  ),
});
const FunctionCallItem = v.looseObject({
  type: v.literal('function_call'),
  call_id: v.string(),
  name: v.string(),
  arguments: optionalText,
});
const ResponsesAnswer = v.object({
  // A server may give the whole text apart from the items.
  output: v.nullish(
    v.array(
      v.variant('type', [
        ReasoningItem,
        MessageItem,
        FunctionCallItem,
        // What is not read: the calls of a server's own tools, and the items of later versions of the format.
        v.looseObject({
          type: v.pipe(v.string(), v.notValues(['reasoning', 'message', 'function_call'])),
        }),
      ]),
    ),
  ),
  output_text: optionalText,
  status: optionalText,
  incomplete_details: v.nullish(v.object({ reason: optionalText })),
  usage: v.nullish(
    v.object({
      input_tokens: optionalCount,
      output_tokens: optionalCount,
      input_tokens_details: v.nullish(v.object({ cached_tokens: optionalCount })),
    }),
  ),
});

const responses: Protocol = {
  joiner: '\n\n',
  start: (prompt) => [{ role: 'user', content: [{ type: 'input_text', text: prompt }] }],
  body({ model, system, temperature, maxOutputTokens, json, tools, reasoning }, turns) {
    const effort = reasoning?.effort;
    // A reasoning model takes no temperature.
    const reasons = !!effort || REASONING_MODEL.test(model);
    return {
      model,
      input: turns,
      ...(temperature == null || reasons ? null : { temperature }),
      ...(maxOutputTokens == null ? null : { max_output_tokens: maxOutputTokens }),
      ...(json ? { text: { format: { type: 'json_object' } } } : null),
      // Nothing is stored on the server: a request has its whole conversation, and a model that
      // reasons gives its reasoning in the form that goes back with the next one.
      store: false,
      ...(system.length ? { instructions: system.join('\n\n') } : null),
      ...(reasons ? { include: ['reasoning.encrypted_content'] } : null),
      ...(effort ? { reasoning: { effort } } : null),
      ...(tools?.length
        ? {
            tools: tools.map((each) => ({ type: 'function', ...each, strict: false })),
            tool_choice: 'auto',
          }
        : null),
    };
  },
  read(body) {
    const answer = checked(ResponsesAnswer, body);
    const said: Array<Said> = [];
    const turns: Array<unknown> = [];
    let refusal = '';
    for (const item of answer.output ?? []) {
      if (v.is(ReasoningItem, item)) {
        const summary = item.summary ?? [];
        for (const part of summary) {
          said.push({ type: 'reasoning', text: part.text ?? '' });
        }
        // Without its encrypted content a server that stores nothing cannot take it back.
        if (typeof item.encrypted_content === 'string') {
          turns.push({
            type: 'reasoning',
            id: item.id,
            encrypted_content: item.encrypted_content,
            summary,
          });
        }
      } else if (v.is(MessageItem, item)) {
        let written = '';
        for (const part of item.content ?? []) {
          const piece =
            typeof part === 'string'
              ? part
              : part.type === 'output_text' || part.type === 'text'
                ? (part.text ?? '')
                : '';
          if (typeof part !== 'string' && part.type === 'refusal') {
            refusal ||= part.refusal ?? '';
          }
          if (!piece) {
            continue;
          }
          said.push({ type: 'text', text: piece });
          written += piece;
        }
        if (written) {
          turns.push({ role: 'assistant', content: written });
        }
      } else if (v.is(FunctionCallItem, item)) {
        const call = inputOf(item.arguments);
        said.push({ type: 'call', id: item.call_id, name: item.name, ...call });
        turns.push({
          type: 'function_call',
          call_id: item.call_id,
          name: item.name,
          arguments: call.invalid ? '{}' : item.arguments || '{}',
        });
      }
    }
    if (!said.some((each) => each.type === 'text') && answer.output_text) {
      said.push({ type: 'text', text: answer.output_text });
    }
    const incomplete = answer.incomplete_details?.reason ?? '';
    const called = said.some((each) => each.type === 'call');
    const { usage } = answer;
    return {
      said,
      refusal,
      // The format says how an answer that is whole ended only as its status.
      finishReason: incomplete || (answer.status ?? ''),
      ended:
        incomplete === 'max_output_tokens'
          ? 'length'
          : incomplete === 'content_filter'
            ? 'content-filter'
            : answer.status === 'failed' || answer.status === 'cancelled'
              ? 'error'
              : called
                ? 'tool-calls'
                : incomplete
                  ? 'other'
                  : 'stop',
      usage: counted(usage?.input_tokens, usage?.output_tokens, {
        cacheHitTok: count(usage?.input_tokens_details?.cached_tokens),
      }),
      turns,
    };
  },
  results: (outcomes) =>
    outcomes.map((outcome) => ({
      type: 'function_call_output',
      call_id: outcome.id,
      output:
        outcome.error == null ? outcomeText(outcome) : JSON.stringify({ error: outcome.error }),
    })),
};

export const PROTOCOLS: Record<Format, Protocol> = { gemini, messages, chat, responses };
