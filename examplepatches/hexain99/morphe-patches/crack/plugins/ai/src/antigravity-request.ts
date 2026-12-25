// A Gemini request as an Antigravity sign-in sends it, on the antigravity-auth library's modules that
// can be bundled, and the stream that answers as the one answer it adds up to.
import {
  buildAgyAgentRequestMetadata,
  createAgyRequestSessionContext,
  orderAgyRequestPayloadInPlace,
} from '../../node_modules/@cortexkit/antigravity-auth-core/dist/agy-request-metadata.js';
import {
  ANTIGRAVITY_DEFAULT_PROJECT_ID as DEFAULT_PROJECT,
  SKIP_THOUGHT_SIGNATURE,
} from '../../node_modules/@cortexkit/antigravity-auth-core/dist/constants.js';
import { applyAgyNativeGenerationConfig } from '../../node_modules/@cortexkit/antigravity-auth-core/dist/transform/agy-generation.js';
import { normalizeClaudeTools } from '../../node_modules/@cortexkit/antigravity-auth-core/dist/transform/claude.js';
import {
  normalizeGeminiTools,
  toGeminiSchema,
} from '../../node_modules/@cortexkit/antigravity-auth-core/dist/transform/gemini.js';
import { isRecord } from '../../lib/util.ts';
import { sseData } from './util.ts';

function parse(body: string): Record<string, unknown> {
  try {
    const parsed: unknown = JSON.parse(body);
    return isRecord(parsed) ? parsed : {};
  } catch {
    return {};
  }
}

/** A conversation's IDs, which every request of one call names. */
export type AntigravitySession = ReturnType<typeof createAgyRequestSessionContext>;
export const antigravitySession = (): AntigravitySession => createAgyRequestSessionContext();

/** Shorter than this, a thought signature is not one a model gave (the library's request engine). */
const MIN_SIGNATURE_LENGTH = 50;

/**
 * Where tool results go, as the library's request engine places them (normalizeNativeFunctionResponseRoles
 * there, which the package does not export). Claude takes them in a user turn and no signature on
 * a call. Gemini takes the results of calls that carry the model's own signature in a model turn.
 */
function placeToolResults(contents: unknown, claude: boolean): void {
  const turns = (Array.isArray(contents) ? (contents as Array<unknown>) : []).filter(isRecord);
  const partsOf = (turn: Record<string, unknown>) =>
    Array.isArray(turn.parts) ? (turn.parts as Array<unknown>).filter(isRecord) : [];
  const signed = new Set<string>();
  for (const turn of turns) {
    let signedTurn = false;
    let calls = 0;
    for (const part of partsOf(turn)) {
      const call = part.functionCall;
      if (!isRecord(call)) {
        continue;
      }
      if (claude) {
        delete part.thoughtSignature;
        continue;
      }
      // Only the first call of a turn carries the turn's signature. One without any tells the validator to skip it.
      if (!calls++ && typeof part.thoughtSignature !== 'string') {
        part.thoughtSignature = SKIP_THOUGHT_SIGNATURE;
      }
      const signature = part.thoughtSignature;
      if (typeof signature === 'string') {
        signedTurn =
          signature.length >= MIN_SIGNATURE_LENGTH && signature !== SKIP_THOUGHT_SIGNATURE;
      }
      if (signedTurn) {
        signed.add(String(call.id ?? call.name));
      }
    }
  }
  for (const turn of turns) {
    const parts = partsOf(turn);
    if (turn.role !== 'user' || !parts.length) {
      continue;
    }
    if (
      parts.every(
        (part) =>
          isRecord(part.functionResponse) &&
          signed.has(String(part.functionResponse.id ?? part.functionResponse.name)),
      )
    ) {
      turn.role = 'model';
    }
  }
}

/**
 * The request body of a one-turn call or one step of a tool loop, from a Gemini generateContent body
 * with the conversation so far: the tools' schemas in the form Antigravity takes, and tool results
 * where the route's model takes them. The library gives the route's generation config and the CLI's
 * labels, IDs, and key order; the envelope around them is the one its request engine builds, which
 * the package does not export.
 */
export function antigravityBody(
  generateContent: Record<string, unknown>,
  /** `model` is the route, from wireModel. */
  call: { model: string; projectId: string },
  session: AntigravitySession,
  now = Date.now(),
): string {
  const claude = call.model.startsWith('claude-');
  const generationConfig: Record<string, unknown> = isRecord(generateContent.generationConfig)
    ? { ...generateContent.generationConfig }
    : {};
  if (claude) {
    delete generationConfig.temperature;
    delete generationConfig.responseMimeType;
  }
  applyAgyNativeGenerationConfig(call.model, generationConfig);
  const request: Record<string, unknown> = { ...generateContent, generationConfig };
  delete request.toolConfig;
  if (isRecord(request.systemInstruction)) {
    request.systemInstruction = { role: 'user', ...request.systemInstruction };
  }
  // Claude's validation refuses a tool without parameters and schema keywords Gemini's takes.
  if (claude) {
    normalizeClaudeTools(request, (schema) => {
      const converted: unknown = toGeminiSchema(schema, { claudeValidated: true });
      return isRecord(converted) ? converted : {};
    });
  }
  normalizeGeminiTools(request);
  placeToolResults(request.contents, claude);
  const metadata = buildAgyAgentRequestMetadata(session, request, call.model, now);
  request.labels = metadata.labels;
  request.sessionId = metadata.sessionId;
  orderAgyRequestPayloadInPlace(request);
  return JSON.stringify({
    project: call.projectId || DEFAULT_PROJECT,
    requestId: metadata.requestId,
    request,
    model: call.model,
    userAgent: 'antigravity',
    requestType: 'agent',
  });
}

/**
 * An Antigravity stream as the one generateContent answer it adds up to: the parts of every chunk
 * in order, tool calls and their signatures included, with the last finish reason and token counts.
 * Throws when an error ends the stream, or when it breaks off: every whole answer has a finish
 * reason, one of tool calls too, and only a blocked prompt has a block reason in its place.
 */
export function joinAntigravityStream(body: string): Record<string, unknown> {
  // Antigravity wraps each Gemini chunk in "response".
  const unwrap = (event: unknown): Record<string, unknown> | null =>
    isRecord(event) && isRecord(event.response) ? event.response : isRecord(event) ? event : null;
  const events = sseData(body);
  if (!events.length && body.trim().startsWith('{')) {
    return unwrap(parse(body)) ?? {};
  }
  const answer: Record<string, unknown> = {};
  let candidate: Record<string, unknown> | null = null;
  const parts: Array<unknown> = [];
  for (const data of events) {
    const event = parse(data);
    const chunk = unwrap(event);
    if (!chunk) {
      continue;
    }
    const error = event.error ?? chunk.error;
    // After the finish reason the answer is whole, whatever follows.
    if (error != null && !candidate?.finishReason) {
      throw new Error(`Antigravity response failed: ${JSON.stringify(error)}`);
    }
    Object.assign(answer, chunk);
    const first: unknown = Array.isArray(chunk.candidates) ? chunk.candidates[0] : undefined;
    if (!isRecord(first)) {
      continue;
    }
    candidate = Object.assign(candidate ?? {}, first);
    if (isRecord(first.content) && Array.isArray(first.content.parts)) {
      parts.push(...(first.content.parts as Array<unknown>));
    }
  }
  const blocked = isRecord(answer.promptFeedback) && answer.promptFeedback.blockReason;
  if (!candidate?.finishReason && !blocked) {
    throw new Error('Antigravity stream ended without a finish reason');
  }
  return candidate
    ? { ...answer, candidates: [{ ...candidate, content: { role: 'model', parts } }] }
    : answer;
}
