// What the AI SDK imports from `@ai-sdk/gateway`, Vercel's AI Gateway, which is its provider for a
// model named by a string (build.mjs puts this file in the package's place). Plugins give the SDK a
// model of a provider, so the gateway is never called, and its package would bundle Vercel's sign-in
// with the code that starts processes for it.

function unavailable(): never {
  throw new Error('The AI Gateway is not available: give the AI SDK a model of a provider');
}

const noError = { isInstance: (_error: unknown): boolean => false };

export const GatewayError = noError;
export const GatewayAuthenticationError = noError;
export const gateway = unavailable;
export const createGateway = unavailable;
