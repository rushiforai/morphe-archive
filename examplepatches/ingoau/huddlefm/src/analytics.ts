import { mkdir, readFile, writeFile } from "node:fs/promises";
import { dirname } from "node:path";
import { PostHog } from "posthog-node";
import { redactSecrets, safeError } from "./error-message.ts";
import { LlmTracing } from "./llm-tracing.ts";
import { timeoutContext } from "./timeouts.ts";

type Properties = Record<string, unknown>;
type Client = Pick<
  PostHog,
  | "capture"
  | "captureException"
  | "setPersonProperties"
  | "shutdown"
  | "withContext"
>;
type Context = {
  distinctId?: string;
  sessionId?: string;
  timestamp?: Date;
  properties?: Properties;
};

const secret =
  /authorization|cookie|password|secret|token|api[_-]?key|session[_-]?key|xox[acpbrs]/i;
const userName =
  /(?:^|_)(?:user_?name|display_?name|real_?name|actor_?name)$|^name$/i;

// `ancestors` holds only the objects above this one, so a value that appears
// twice side by side, like the same permissions array before and after a
// change, is copied twice; only a value inside itself is circular.
function sanitize(value: unknown, ancestors = new WeakSet<object>()): unknown {
  if (typeof value === "string") return redactSecrets(value);
  if (!value || typeof value !== "object") return value;
  if (ancestors.has(value)) return "[circular]";
  ancestors.add(value);
  try {
    if (Array.isArray(value))
      return value.map((item) => sanitize(item, ancestors));
    return Object.fromEntries(
      Object.entries(value).flatMap(([key, item]) =>
        userName.test(key)
          ? []
          : [
              [
                key,
                secret.test(key) ? "[redacted]" : sanitize(item, ancestors),
              ],
            ],
      ),
    );
  } finally {
    ancestors.delete(value);
  }
}

async function installationId(path: string) {
  const existing = await readFile(path, "utf8").catch(() => "");
  if (existing.trim()) return existing.trim();
  const id = crypto.randomUUID();
  await mkdir(dirname(path), { recursive: true });
  await writeFile(path, id);
  return id;
}

/**
 * What an exception interrupted: the deadline it came from, or else, for a
 * timeout from anywhere, the event it was logged under.
 */
function operationOf(error: unknown, context: Context) {
  const timeout = timeoutContext(error);
  if (timeout) return timeout;
  const event = context.properties?.event;
  if (
    !context.properties?.operation &&
    error instanceof Error &&
    error.name === "TimeoutError" &&
    typeof event === "string"
  )
    return { operation: event };
  return {};
}

export class Analytics {
  private captured = new WeakSet<object>();

  constructor(
    private client?: Client,
    readonly systemId = "",
    private onError: (error: unknown) => void = () => {},
    private tracing?: Pick<LlmTracing, "telemetryOptions" | "shutdown">,
  ) {}

  static async create(
    apiKey?: string,
    host?: string,
    onError?: (error: unknown) => void,
    idPath = "data/posthog-installation-id",
    { llmContent = false }: { llmContent?: boolean } = {},
  ) {
    if (!apiKey) return new Analytics(undefined, "", onError);
    const client = new PostHog(apiKey, {
      host,
      disableGeoip: true,
      personProfiles: "always",
      beforeSend: (event) =>
        event
          ? {
              ...event,
              properties: sanitize(event.properties) as Properties,
            }
          : null,
    });
    if (onError) client.on("error", onError);
    return new Analytics(
      client,
      await installationId(idPath),
      onError,
      LlmTracing.create(apiKey, host, client, onError, llmContent),
    );
  }

  // Client errors are reported, never thrown at the caller.
  private send(operation: (client: Client) => void) {
    if (!this.client) return;
    try {
      operation(this.client);
    } catch (error) {
      this.onError(error);
    }
  }

  private contextProperties(context: Context) {
    return sanitize({
      ...context.properties,
      ...(context.sessionId ? { $session_id: context.sessionId } : {}),
    }) as Properties;
  }

  capture(event: string, context: Context = {}) {
    this.send((client) =>
      client.capture({
        distinctId: context.distinctId ?? this.systemId,
        event,
        ...(context.timestamp ? { timestamp: context.timestamp } : {}),
        properties: this.contextProperties(context),
      }),
    );
  }

  audit(event: string, actorId: string | undefined, details: Properties) {
    const properties = { ...details };
    const sessionId =
      typeof properties.sessionId === "string"
        ? String(properties.sessionId)
        : undefined;
    const timestamp =
      typeof properties.time === "string" &&
      !Number.isNaN(Date.parse(properties.time))
        ? new Date(properties.time)
        : undefined;
    // A song whose adder took their name off it has an empty requester.
    const requesterId =
      properties.origin !== "autoplay" &&
      typeof properties.requesterId === "string" &&
      properties.requesterId
        ? properties.requesterId
        : undefined;
    delete properties.sessionId;
    delete properties.time;
    if (!actorId || actorId === properties.requesterId || !requesterId)
      delete properties.requesterId;
    this.capture(event, {
      distinctId: actorId ?? requesterId,
      sessionId,
      timestamp,
      properties,
    });
  }

  setPersonProperties(distinctId: string, properties: Properties) {
    this.send((client) =>
      client.setPersonProperties({
        distinctId,
        properties: sanitize(properties) as Properties,
      }),
    );
  }

  exception(error: unknown, context: Context = {}) {
    if (!this.client) return;
    if (error && typeof error === "object") {
      if (this.captured.has(error)) return;
      this.captured.add(error);
    }
    const sanitized = new Error(safeError(error));
    if (error instanceof Error) {
      sanitized.name = error.name;
      if (error.stack) sanitized.stack = redactSecrets(error.stack);
    }
    this.send((client) =>
      client.captureException(sanitized, {
        distinctId: context.distinctId ?? this.systemId,
        properties: this.contextProperties({
          ...context,
          // An operation the caller named wins over the one a timeout says.
          properties: { ...operationOf(error, context), ...context.properties },
        }),
      }),
    );
  }

  /** The AI SDK telemetry that traces the agent, when PostHog is set up. */
  aiTelemetry() {
    return this.tracing?.telemetryOptions();
  }

  /**
   * Runs `fn` as `distinctId`, in `sessionId`, so the AI traces it starts are
   * theirs and sit with the session's other events.
   */
  withContext<T>(context: Omit<Context, "properties">, fn: () => T): T {
    if (!this.client) return fn();
    return this.client.withContext(
      { distinctId: context.distinctId, sessionId: context.sessionId },
      fn,
    );
  }

  // Both flush at once, and the traces for at most 5 s: their exporter would
  // wait 10 s on an unresponsive PostHog, and shutdown has a deadline.
  async shutdown() {
    const results = await Promise.allSettled([
      this.tracing && Promise.race([this.tracing.shutdown(), Bun.sleep(5_000)]),
      this.client?.shutdown(5_000),
    ]);
    for (const result of results)
      if (result.status === "rejected") this.onError(result.reason);
  }
}

let current = new Analytics();

export async function startAnalytics(
  apiKey?: string,
  host?: string,
  onError?: (error: unknown) => void,
  options?: { llmContent?: boolean },
) {
  try {
    current = await Analytics.create(apiKey, host, onError, undefined, options);
  } catch (error) {
    current = new Analytics();
    onError?.(error);
  }
}

export function capture(...args: Parameters<Analytics["capture"]>) {
  current.capture(...args);
}

export function captureAudit(...args: Parameters<Analytics["audit"]>) {
  current.audit(...args);
}

export function setPersonProperties(
  ...args: Parameters<Analytics["setPersonProperties"]>
) {
  current.setPersonProperties(...args);
}

export function captureException(...args: Parameters<Analytics["exception"]>) {
  current.exception(...args);
}

export function aiTelemetry() {
  return current.aiTelemetry();
}

export function withAnalyticsContext<T>(
  context: Omit<Context, "properties">,
  fn: () => T,
) {
  return current.withContext(context, fn);
}

export function shutdownAnalytics() {
  return current.shutdown();
}
