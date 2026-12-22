// The input of a tool a model may call (AgentTool in ai/src/api.ts), written as a Valibot schema.
import { toJsonSchema } from '@valibot/to-json-schema';

/** The JSON Schema a tool tells the model for its input, from the Valibot schema of that input. */
export function parametersOf(schema: Parameters<typeof toJsonSchema>[0]): Record<string, unknown> {
  const { $schema: _, ...parameters } = toJsonSchema(schema);
  return parameters;
}
