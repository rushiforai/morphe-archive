// Mistral Vibe Code request-authorization preflight (plan 17).
//
// The operator authorized Mistral requests only against the Vibe Code balance.
// Before any Mistral request, the effective OMP configuration must carry both
// exact controls the operator supplied:
//
//   providers.mistral.compat.extraBody.metadata.call_source: vibe_code
//   providers.mistral.headers["User-Agent"]: mistral-client-python/Mistral-Vibe/3.1.5
//
// This module only inspects configuration text and already-resolved values. It
// performs no provider request, no network call, and no model inference. A
// failure is a refusal string the worker turns into a failed result before a
// session is prompted; an absent or ambiguous value never counts as a match.
//
// The raw-file check runs before the SDK session is created, so a session
// cannot even load an unverified Mistral configuration. The effective-value
// check runs after model resolution and before the first prompt, using the
// same registry and model the session will dispatch through.

import { readFileSync } from 'node:fs';
import { join } from 'node:path';
import { YAML } from 'bun';

export const MISTRAL_PROVIDER_ID = 'mistral';
export const MISTRAL_CALL_SOURCE = 'vibe_code';
export const MISTRAL_VIBE_USER_AGENT =
  'mistral-client-python/Mistral-Vibe/3.1.5';
/** The only transport the SDK applies `compat.extraBody` for on every request. */
export const MISTRAL_REQUIRED_API = 'openai-completions';
/** The only destination we can prove receives the compat body and headers. */
export const MISTRAL_REQUIRED_BASE_URL = 'https://api.mistral.ai/v1';

const KNOWN_AUTH_SOURCES: Record<string, true> = {
  runtime: true,
  config: true,
  oauth: true,
  api_key: true,
  env: true,
};

const REFUSAL_PREFIX = 'Mistral dispatch refused: ';

function refuse(reason: string): string {
  return `${REFUSAL_PREFIX}${reason}`;
}

function isPlainRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null && !Array.isArray(value);
}

/** Rejects credentials, queries, fragments, plain HTTP, and non-URL text. */
function parseHttpsUrl(value: unknown): URL | null {
  if (typeof value !== 'string' || value.length === 0) return null;
  let url: URL;
  try {
    url = new URL(value);
  } catch {
    return null;
  }
  if (url.protocol !== 'https:') return null;
  if (url.username !== '' || url.password !== '') return null;
  if (url.search !== '' || url.hash !== '') return null;
  return url;
}

/** Any host under the Mistral domain, not just the official API host. */
function isMistralHostname(hostname: string): boolean {
  const host = hostname.toLowerCase().replace(/\.$/, '');
  return host === 'mistral.ai' || host.endsWith('.mistral.ai');
}

function isMistralDestination(value: unknown): boolean {
  const url = parseHttpsUrl(value);
  return url !== null && isMistralHostname(url.hostname);
}

/**
 * Exactly the public Mistral inference root. A custom base URL, proxy, path,
 * port, or non-HTTPS scheme is refused rather than treated as equivalent.
 */
function isOfficialMistralBaseUrl(value: unknown): boolean {
  const url = parseHttpsUrl(value);
  if (url === null) return false;
  if (url.hostname.toLowerCase() !== 'api.mistral.ai') return false;
  if (url.port !== '' && url.port !== '443') return false;
  const path = url.pathname.replace(/\/+$/, '');
  return path === '/v1';
}

/**
 * Matches a selector whose explicit provider is Mistral. Only the
 * `provider/model` prefix counts; a bare model id never claims a provider here
 * because the resolved session model is checked separately before dispatch.
 */
export function selectorTargetsMistral(selector: unknown): boolean {
  if (typeof selector !== 'string') return false;
  const trimmed = selector.trim();
  const slash = trimmed.indexOf('/');
  if (slash <= 0) return false;
  return trimmed.slice(0, slash).toLowerCase() === MISTRAL_PROVIDER_ID;
}

/** Whether any configured selector (primary or fallback) names Mistral. */
export function selectorsTargetMistral(selectors: readonly unknown[]): boolean {
  return selectors.some(selectorTargetsMistral);
}

/** Explicit provider from `provider/model[:effort]`, normalized, or null. */
function selectorProviderName(selector: unknown): string | null {
  if (typeof selector !== 'string') return null;
  const trimmed = selector.trim();
  const slash = trimmed.indexOf('/');
  if (slash <= 0) return null;
  return trimmed.slice(0, slash).toLowerCase();
}

type HeaderLookup =
  | { readonly value: string; readonly refusal: null }
  | { readonly value: null; readonly refusal: null }
  | { readonly value: null; readonly refusal: string };

/**
 * Reads one header by case-insensitive name. Multiple spellings of the same
 * HTTP header are one field, so distinct values are ambiguous and refused
 * rather than resolved by insertion order.
 */
function lookupHeader(headers: unknown, name: string): HeaderLookup {
  if (headers === undefined || headers === null) {
    return { value: null, refusal: null };
  }
  if (!isPlainRecord(headers)) {
    return {
      value: null,
      refusal: refuse(`${name} headers are not a mapping`),
    };
  }
  const matches = Object.keys(headers).filter(
    (key) => key.toLowerCase() === name.toLowerCase(),
  );
  if (matches.length === 0) return { value: null, refusal: null };
  const values = new Set<unknown>();
  for (const key of matches) values.add(headers[key]);
  if (values.size !== 1) {
    return {
      value: null,
      refusal: refuse(`${name} is configured with conflicting values`),
    };
  }
  const value = [...values][0];
  if (typeof value !== 'string') {
    return { value: null, refusal: refuse(`${name} is not a string header`) };
  }
  return { value, refusal: null };
}

function requireMistralUserAgent(headers: unknown): string | null {
  const lookup = lookupHeader(headers, 'User-Agent');
  if (lookup.refusal !== null) return lookup.refusal;
  if (lookup.value === null) {
    return refuse('User-Agent is missing from the effective Mistral headers');
  }
  if (lookup.value !== MISTRAL_VIBE_USER_AGENT) {
    return refuse(
      `User-Agent must be exactly "${MISTRAL_VIBE_USER_AGENT}" for Mistral dispatch`,
    );
  }
  return null;
}

/**
 * Validates a header layer only when it specifies a User-Agent. The SDK may
 * apply provider and model header chains at different points; an inexact value
 * in either layer must refuse even if the other layer is exact, so the final
 * merged check below can never hide a wrong layer.
 */
function userAgentLayerRefusal(headers: unknown): {
  present: boolean;
  refusal: string | null;
} {
  const lookup = lookupHeader(headers, 'User-Agent');
  if (lookup.refusal !== null)
    return { present: true, refusal: lookup.refusal };
  if (lookup.value === null) return { present: false, refusal: null };
  if (lookup.value !== MISTRAL_VIBE_USER_AGENT) {
    return {
      present: true,
      refusal: refuse(
        `User-Agent must be exactly "${MISTRAL_VIBE_USER_AGENT}" for Mistral dispatch`,
      ),
    };
  }
  return { present: true, refusal: null };
}

const FORBIDDEN_AUTH_HEADERS: Record<string, true> = {
  authorization: true,
  'x-api-key': true,
  'api-key': true,
  'x-goog-api-key': true,
  'x-mistral-api-key': true,
};

/**
 * A configured Authorization or API-key header overrides the injected
 * credential, so exact Vibe markers would still bill another key. Refuse any
 * credential-bearing header layer instead of trying to authenticate it.
 */
function forbiddenAuthHeaderRefusal(headers: unknown): string | null {
  if (!isPlainRecord(headers)) return null;
  for (const name of Object.keys(headers))
    if (Object.hasOwn(FORBIDDEN_AUTH_HEADERS, name.toLowerCase()))
      return refuse(
        `header "${name}" overrides the authorized Mistral credential and is not permitted`,
      );
  return null;
}

/** Validate a model or modelOverrides entry that can alter Mistral controls. */
function modelMistralEntryRefusal(
  entry: unknown,
  label: string,
): string | null {
  if (!isPlainRecord(entry)) return null;
  if (entry.apiKey !== undefined || entry.authHeader !== undefined)
    return refuse(
      `${label} may not set apiKey or authHeader: the authorized credential must come from operator auth storage`,
    );
  if (entry.compat !== undefined) {
    if (!isPlainRecord(entry.compat))
      return refuse(`${label}.compat is not a mapping`);
    if (entry.compat.whenThinking !== undefined)
      return refuse(
        `${label}.compat.whenThinking is not permitted: request-time Mistral controls must not vary by thinking state`,
      );
    if (entry.compat.extraBody !== undefined) {
      const callSourceRefusal = requireVibeCodeCallSource(
        entry.compat.extraBody,
      );
      if (callSourceRefusal !== null) return callSourceRefusal;
    }
  }
  const authHeaderRefusal = forbiddenAuthHeaderRefusal(entry.headers);
  if (authHeaderRefusal !== null) return authHeaderRefusal;
  const userAgent = userAgentLayerRefusal(entry.headers);
  if (userAgent.refusal !== null) return userAgent.refusal;
  return null;
}

function requireVibeCodeCallSource(extraBody: unknown): string | null {
  if (!isPlainRecord(extraBody)) {
    return refuse('extraBody is missing from the effective Mistral compat');
  }
  const metadata = extraBody.metadata;
  if (!isPlainRecord(metadata)) {
    return refuse('extraBody.metadata is missing from the Mistral compat');
  }
  if (metadata.call_source !== MISTRAL_CALL_SOURCE) {
    return refuse(
      `metadata.call_source must be exactly "${MISTRAL_CALL_SOURCE}" for Mistral dispatch`,
    );
  }
  return null;
}

/**
 * Validates the parsed OMP models configuration (the value of
 * `<agentDir>/models.yml`). Only provider-level Mistral controls are relevant:
 * that is where the operator configuration is expressed and where OMP merges
 * compat and headers into every model under the provider.
 */
export function mistralModelsConfigValueRefusal(
  config: unknown,
): string | null {
  if (!isPlainRecord(config)) {
    return refuse('OMP models configuration is not a mapping');
  }
  const providers = config.providers;
  if (!isPlainRecord(providers)) {
    return refuse('OMP models configuration has no providers mapping');
  }
  for (const name of Object.keys(providers))
    if (
      name.toLowerCase() === MISTRAL_PROVIDER_ID &&
      name !== MISTRAL_PROVIDER_ID
    )
      return refuse(
        `provider id "${name}" is a case variant of mistral; use only the exact "mistral" id`,
      );
  const mistral = providers[MISTRAL_PROVIDER_ID];
  if (!isPlainRecord(mistral)) {
    return refuse('OMP models configuration has no providers.mistral entry');
  }
  if (mistral.apiKey !== undefined || mistral.authHeader !== undefined) {
    return refuse(
      'providers.mistral may not set apiKey or authHeader: the authorized credential must come from operator auth storage',
    );
  }
  const providerHeaderRefusal = forbiddenAuthHeaderRefusal(mistral.headers);
  if (providerHeaderRefusal !== null) return providerHeaderRefusal;
  if (mistral.auth === 'none') {
    return refuse(
      'providers.mistral.auth "none" cannot carry the authorized credential',
    );
  }
  if (mistral.transport !== undefined) {
    return refuse(
      'providers.mistral.transport is not permitted: only direct openai-completions transport is authorized',
    );
  }
  if (mistral.discovery !== undefined) {
    return refuse(
      'providers.mistral.discovery is not permitted: discovery requests cannot carry compat.extraBody',
    );
  }
  if (mistral.remoteCompaction !== undefined) {
    return refuse(
      'providers.mistral.remoteCompaction is not permitted: it is an unverified side request',
    );
  }
  if (mistral.api !== undefined && mistral.api !== MISTRAL_REQUIRED_API) {
    return refuse(
      `providers.mistral.api must be "${MISTRAL_REQUIRED_API}" so compat.extraBody reaches every request`,
    );
  }
  if (
    mistral.baseUrl !== undefined &&
    !isOfficialMistralBaseUrl(mistral.baseUrl)
  ) {
    return refuse(
      `providers.mistral.baseUrl must be exactly "${MISTRAL_REQUIRED_BASE_URL}"`,
    );
  }
  if (Array.isArray(mistral.models)) {
    for (const model of mistral.models) {
      if (!isPlainRecord(model)) continue;
      if (model.api !== undefined && model.api !== MISTRAL_REQUIRED_API) {
        return refuse(
          `providers.mistral.models api must be "${MISTRAL_REQUIRED_API}" so compat.extraBody reaches every request`,
        );
      }
      if (
        model.baseUrl !== undefined &&
        !isOfficialMistralBaseUrl(model.baseUrl)
      ) {
        return refuse(
          `providers.mistral.models baseUrl must be exactly "${MISTRAL_REQUIRED_BASE_URL}"`,
        );
      }
      const modelRefusal = modelMistralEntryRefusal(
        model,
        'providers.mistral.models entry',
      );
      if (modelRefusal !== null) return modelRefusal;
    }
  }
  if (isPlainRecord(mistral.modelOverrides)) {
    for (const override of Object.values(mistral.modelOverrides)) {
      if (!isPlainRecord(override)) continue;
      if (override.api !== undefined && override.api !== MISTRAL_REQUIRED_API) {
        return refuse(
          `providers.mistral.modelOverrides api must be "${MISTRAL_REQUIRED_API}" so compat.extraBody reaches every request`,
        );
      }
      if (
        override.baseUrl !== undefined &&
        !isOfficialMistralBaseUrl(override.baseUrl)
      ) {
        return refuse(
          `providers.mistral.modelOverrides baseUrl must be exactly "${MISTRAL_REQUIRED_BASE_URL}"`,
        );
      }
      const overrideRefusal = modelMistralEntryRefusal(
        override,
        'providers.mistral.modelOverrides entry',
      );
      if (overrideRefusal !== null) return overrideRefusal;
    }
  }
  const headerRefusal = requireMistralUserAgent(mistral.headers);
  if (headerRefusal !== null) return headerRefusal;
  if (!isPlainRecord(mistral.compat)) {
    return refuse('providers.mistral.compat is missing');
  }
  if (mistral.compat.whenThinking !== undefined) {
    return refuse(
      'providers.mistral.compat.whenThinking is not permitted: request-time Mistral controls must not vary by thinking state',
    );
  }
  return requireVibeCodeCallSource(mistral.compat.extraBody);
}

/** Parses and validates the OMP models configuration text. */
export function mistralModelsConfigTextRefusal(text: string): string | null {
  let parsed: unknown;
  try {
    parsed = YAML.parse(text);
  } catch {
    return refuse('OMP models configuration is not valid YAML');
  }
  return mistralModelsConfigValueRefusal(parsed);
}

/**
 * The SDK refreshes every configured discovery provider when a session starts,
 * not just the selected provider. Discovery requests cannot carry the required
 * body metadata, and other provider requests are not authorized either.
 * Selected custom inference routes are also checked before session creation.
 */
export function mistralDestinationConfigValueRefusal(
  config: unknown,
  selectors: readonly unknown[],
): string | null {
  if (!isPlainRecord(config))
    return refuse('OMP models configuration is not a mapping');
  const providers = config.providers;
  if (providers === undefined) return null;
  if (!isPlainRecord(providers))
    return refuse('OMP providers is not a mapping');
  const selected = new Set(
    selectors
      .map(selectorProviderName)
      .filter((name): name is string => name !== null),
  );
  for (const [name, provider] of Object.entries(providers)) {
    if (!isPlainRecord(provider))
      return refuse(`provider "${name}" is not a mapping`);
    if (provider.discovery !== undefined)
      return refuse(
        `provider "${name}" discovery is not permitted: background discovery requests are not authorized`,
      );
    if (!selected.has(name.toLowerCase()) || name === MISTRAL_PROVIDER_ID)
      continue;
    if (name.toLowerCase() === MISTRAL_PROVIDER_ID)
      return refuse(`provider id "${name}" is a case variant of mistral`);
    const checkDestination = (value: unknown, label: string): string | null => {
      if (value === undefined) return null;
      const url = parseHttpsUrl(value);
      if (url === null)
        return refuse(`${label} has an ambiguous or invalid destination`);
      if (isMistralHostname(url.hostname))
        return refuse(
          `${label} points at a Mistral endpoint; custom Mistral routing is not authorized`,
        );
      return null;
    };
    const providerRefusal = checkDestination(
      provider.baseUrl,
      `provider "${name}"`,
    );
    if (providerRefusal !== null) return providerRefusal;
    if (provider.models !== undefined && !Array.isArray(provider.models))
      return refuse(`provider "${name}" models is not a list`);
    for (const model of (provider.models ?? []) as unknown[]) {
      if (!isPlainRecord(model))
        return refuse(`provider "${name}" model is not a mapping`);
      const modelRefusal = checkDestination(
        model.baseUrl,
        `provider "${name}" model`,
      );
      if (modelRefusal !== null) return modelRefusal;
    }
    if (
      provider.modelOverrides !== undefined &&
      !isPlainRecord(provider.modelOverrides)
    )
      return refuse(`provider "${name}" modelOverrides is not a mapping`);
    if (isPlainRecord(provider.modelOverrides)) {
      for (const override of Object.values(provider.modelOverrides)) {
        if (!isPlainRecord(override))
          return refuse(`provider "${name}" model override is not a mapping`);
        const overrideRefusal = checkDestination(
          override.baseUrl,
          `provider "${name}" model override`,
        );
        if (overrideRefusal !== null) return overrideRefusal;
      }
    }
  }
  return null;
}

/** Reads the configuration before the SDK can start any discovery. */
function readModelsConfigText(agentDir: string): {
  text: string | null;
  error: string | null;
} {
  for (const path of modelsConfigCandidatePaths(agentDir)) {
    try {
      return { text: readFileSync(path, 'utf8'), error: null };
    } catch (error) {
      if (
        typeof error === 'object' &&
        error !== null &&
        'code' in error &&
        error.code === 'ENOENT'
      )
        continue;
      return {
        text: null,
        error: refuse(`OMP models configuration could not be read at ${path}`),
      };
    }
  }
  return { text: null, error: null };
}

/** File-level pre-session check for every configured discovery provider. */
export function mistralDestinationConfigFileRefusal(
  agentDir: string,
  selectors: readonly unknown[],
): string | null {
  const { text, error } = readModelsConfigText(agentDir);
  if (error !== null) return error;
  if (text === null) return null;
  let parsed: unknown;
  try {
    parsed = YAML.parse(text);
  } catch {
    return refuse('OMP models configuration is not valid YAML');
  }
  return mistralDestinationConfigValueRefusal(parsed, selectors);
}

/** Candidate models configuration paths, in OMP's `.yml` then `.yaml` order. */
export function modelsConfigCandidatePaths(
  agentDir: string,
): readonly string[] {
  return [join(agentDir, 'models.yml'), join(agentDir, 'models.yaml')];
}

/**
 * Reads the operator's models configuration and validates the Mistral
 * controls. Missing or unreadable configuration is a refusal, not a default:
 * without the exact controls no Mistral request is authorized.
 */
export function mistralModelsConfigFileRefusal(
  agentDir: string,
): string | null {
  const candidates = modelsConfigCandidatePaths(agentDir);
  for (const path of candidates) {
    let text: string;
    try {
      text = readFileSync(path, 'utf8');
    } catch (error) {
      const missing =
        typeof error === 'object' &&
        error !== null &&
        'code' in error &&
        error.code === 'ENOENT';
      if (missing) continue;
      return refuse(`OMP models configuration could not be read at ${path}`);
    }
    return mistralModelsConfigTextRefusal(text);
  }
  return refuse(
    `OMP models configuration was not found at ${candidates.join(' or ')}`,
  );
}

/** Async sources for the effective, already-resolved model configuration. */
export interface MistralEffectiveConfigSource {
  /** Resolved provider id; a non-Mistral provider is out of scope unless its base URL is Mistral. */
  readonly provider: string | undefined;
  /** Effective resolved model base URL; must be the public Mistral root for Mistral dispatch. */
  readonly baseUrl: string | undefined;
  /** Effective resolved model API; only `openai-completions` applies `compat.extraBody`. */
  readonly api: string | undefined;
  /** Effective transport override; a gateway route cannot prove the compat body. */
  readonly transport: string | undefined;
  /** Effective remote-compaction config; its side requests are not authorized. */
  readonly remoteCompaction: unknown;
  /** Effective resolved `compat.extraBody` the transport will merge. */
  readonly extraBody: unknown;
  /**
   * Effective `compat.whenThinking`. Its presence would swap the request-time
   * compat when reasoning is enabled, so the exact controls could stop
   * applying; a Mistral config may not carry it.
   */
  readonly whenThinking: unknown;
  /**
   * Effective credential provenance. Presence and concreteness are required,
   * but they do NOT prove the credential is billed to Vibe Code; that remains
   * an operator-attested fact, not a claim made here.
   */
  readonly authSource:
    { readonly kind: string; readonly concrete: boolean } | undefined;
  readonly providerHeaders: () => Promise<Record<string, string> | undefined>;
  readonly modelHeaders: () => Promise<Record<string, string> | undefined>;
}

function mergeHeaderLayers(...layers: readonly unknown[]): {
  merged: Record<string, string>;
  refusal: string | null;
} {
  const merged: Record<string, string> = {};
  for (const layer of layers) {
    if (layer === undefined || layer === null) continue;
    if (!isPlainRecord(layer)) {
      return {
        merged: {},
        refusal: refuse('effective Mistral headers are not a mapping'),
      };
    }
    for (const [key, value] of Object.entries(layer)) {
      if (typeof value !== 'string') {
        return {
          merged: {},
          refusal: refuse('effective Mistral header value is not a string'),
        };
      }
      merged[key] = value;
    }
  }
  return { merged, refusal: null };
}

/**
 * Validates the effective registry/model values the session will dispatch
 * through. Out-of-scope providers return null without invoking the header
 * sources, so non-Mistral dispatch is unaffected.
 */
export async function mistralEffectiveConfigRefusal(
  source: MistralEffectiveConfigSource,
): Promise<string | null> {
  const provider =
    typeof source.provider === 'string' ? source.provider : undefined;
  const destinationIsMistral =
    typeof source.baseUrl === 'string' && isMistralDestination(source.baseUrl);
  if (provider !== MISTRAL_PROVIDER_ID && !destinationIsMistral) {
    // Not a Mistral provider and not a Mistral host: out of scope.
    return null;
  }
  if (provider !== MISTRAL_PROVIDER_ID) {
    return refuse(
      'a non-mistral provider resolves to a Mistral endpoint; custom Mistral routing is not authorized',
    );
  }
  if (!isOfficialMistralBaseUrl(source.baseUrl)) {
    return refuse(
      `Mistral base URL must be exactly "${MISTRAL_REQUIRED_BASE_URL}"`,
    );
  }
  if (source.api !== MISTRAL_REQUIRED_API) {
    return refuse(
      `Mistral API must be "${MISTRAL_REQUIRED_API}" so compat.extraBody reaches the request`,
    );
  }
  if (source.transport !== undefined) {
    return refuse(
      'Mistral transport override is not permitted: only direct openai-completions transport is authorized',
    );
  }
  if (source.remoteCompaction !== undefined) {
    return refuse(
      'Mistral remoteCompaction is not permitted: it is an unverified side request',
    );
  }
  if (source.authSource === undefined || source.authSource.concrete !== true) {
    return refuse('Mistral dispatch requires a concrete credential source');
  }
  if (
    typeof source.authSource.kind !== 'string' ||
    !Object.hasOwn(KNOWN_AUTH_SOURCES, source.authSource.kind)
  ) {
    return refuse('Mistral credential provenance is unknown');
  }

  if (source.whenThinking !== undefined) {
    return refuse(
      'effective Mistral compat.whenThinking is not permitted: request-time controls must not vary by thinking state',
    );
  }

  let providerHeaders: Record<string, string> | undefined;
  try {
    providerHeaders = await source.providerHeaders();
  } catch {
    return refuse('effective Mistral provider headers could not be resolved');
  }
  let modelHeaders: Record<string, string> | undefined;
  try {
    modelHeaders = await source.modelHeaders();
  } catch {
    return refuse('effective Mistral model headers could not be resolved');
  }

  const providerLayer = userAgentLayerRefusal(providerHeaders);
  if (providerLayer.refusal !== null) return providerLayer.refusal;
  const modelLayer = userAgentLayerRefusal(modelHeaders);
  if (modelLayer.refusal !== null) return modelLayer.refusal;
  if (!providerLayer.present && !modelLayer.present) {
    return refuse('User-Agent is missing from the effective Mistral headers');
  }

  const merged = mergeHeaderLayers(providerHeaders, modelHeaders);
  if (merged.refusal !== null) return merged.refusal;
  const authHeaderRefusal = forbiddenAuthHeaderRefusal(merged.merged);
  if (authHeaderRefusal !== null) return authHeaderRefusal;
  const headerRefusal = requireMistralUserAgent(merged.merged);
  if (headerRefusal !== null) return headerRefusal;
  return requireVibeCodeCallSource(source.extraBody);
}
