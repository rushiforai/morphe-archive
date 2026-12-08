import type {
  Implementation,
  ImplementationRegistry,
  Provider,
  ProviderRegistry,
} from './types';
import { validateDocument } from './validate';

const normalize = (query: string): string => query.trim().toLowerCase();

type Candidate =
  | { type: 'provider'; value: Provider }
  | { type: 'implementation'; value: Implementation };

/** Validate and index the two independent registry namespaces. */
export function createRegistry(
  providers: ProviderRegistry,
  implementations: ImplementationRegistry,
) {
  validateDocument(providers);
  validateDocument(implementations);

  const providerIndex = new Map<string, Provider>();
  const implementationIndex = new Map<string, Implementation>();
  const providerIds = new Set(
    providers.providers.map((provider) => provider.id),
  );

  function index<T extends { id: string }>(
    map: Map<string, T>,
    namespace: string,
    entry: T,
    names: string[],
  ): void {
    for (const name of names) {
      const key = normalize(name);
      const previous = map.get(key);
      if (previous && previous.id !== entry.id)
        throw new Error(`${namespace}: collision for ${JSON.stringify(key)}`);
      map.set(key, entry);
    }
  }

  for (const provider of providers.providers) {
    index(providerIndex, 'provider', provider, [
      provider.id,
      provider.name,
      ...provider.aliases.map((alias) => alias.value),
    ]);
  }
  for (const implementation of implementations.implementations) {
    if (
      implementation.providerId !== null &&
      !providerIds.has(implementation.providerId)
    ) {
      throw new Error(
        `implementation ${implementation.id}: unknown provider ${implementation.providerId}`,
      );
    }
    index(implementationIndex, 'implementation', implementation, [
      implementation.id,
      ...implementation.aliases.map((alias) => alias.value),
    ]);
  }

  function findProvider(query: string): Provider {
    const found = providerIndex.get(normalize(query));
    if (!found) throw new Error(`unknown provider: ${JSON.stringify(query)}`);
    return found;
  }

  function findImplementation(query: string): Implementation {
    const found = implementationIndex.get(normalize(query));
    if (!found)
      throw new Error(`unknown implementation: ${JSON.stringify(query)}`);
    return found;
  }

  function lookup(query: string): Candidate[] {
    const key = normalize(query);
    const candidates: Candidate[] = [];
    const provider = providerIndex.get(key);
    const implementation = implementationIndex.get(key);
    if (provider) candidates.push({ type: 'provider', value: provider });
    if (implementation)
      candidates.push({ type: 'implementation', value: implementation });
    if (!candidates.length)
      throw new Error(`unknown registry entry: ${JSON.stringify(query)}`);
    return candidates;
  }

  return { findProvider, findImplementation, lookup };
}
