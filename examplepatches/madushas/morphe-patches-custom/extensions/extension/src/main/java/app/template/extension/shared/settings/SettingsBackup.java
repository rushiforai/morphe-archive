package app.template.extension.shared.settings;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Strict, schema-versioned JSON containing only registered Morphe settings. */
final class SettingsBackup {
    private SettingsBackup() {
    }

    static String export(Map<String, Setting<?>> definitions, Map<String, Object> snapshot, int schema) {
        StringWriter output = new StringWriter();
        try (JsonWriter writer = new JsonWriter(output)) {
            writer.beginObject();
            writer.name("schema").value(schema);
            writer.name("values");
            writer.beginObject();
            List<String> keys = new ArrayList<>(definitions.keySet());
            Collections.sort(keys);
            for (String key : keys) {
                Setting<?> definition = definitions.get(key);
                Object saved = definition.savedOrDefault(snapshot.get(key));
                writer.name(key);
                writeValue(writer, definition, saved);
            }
            writer.endObject();
            writer.endObject();
            return output.toString();
        } catch (IOException failure) {
            throw new IllegalStateException("Could not export Morphe settings", failure);
        }
    }

    static Map<String, Object> parse(
            Map<String, Setting<?>> definitions, String json, int expectedSchema) {
        Map<String, Object> values = new LinkedHashMap<>();
        boolean schemaSeen = false;
        boolean valuesSeen = false;

        try (JsonReader reader = new JsonReader(new StringReader(json))) {
            reader.setLenient(false);
            reader.beginObject();
            while (reader.hasNext()) {
                String name = reader.nextName();
                switch (name) {
                    case "schema":
                        if (schemaSeen) throw new IllegalArgumentException("Duplicate schema key");
                        schemaSeen = true;
                        int schema = reader.nextInt();
                        if (schema != expectedSchema) {
                            throw new IllegalArgumentException(
                                    "Unsupported settings schema " + schema + "; expected " + expectedSchema);
                        }
                        break;
                    case "values":
                        if (valuesSeen) throw new IllegalArgumentException("Duplicate values key");
                        valuesSeen = true;
                        values.putAll(readValues(reader, definitions));
                        break;
                    default:
                        throw new IllegalArgumentException("Unknown backup field: " + name);
                }
            }
            reader.endObject();
            if (!schemaSeen || !valuesSeen) {
                throw new IllegalArgumentException("Backup requires schema and values");
            }
            if (reader.peek() != JsonToken.END_DOCUMENT) {
                throw new IllegalArgumentException("Trailing content after settings backup");
            }
            return values;
        } catch (IOException | IllegalStateException | NumberFormatException failure) {
            throw new IllegalArgumentException("Invalid settings backup: " + failure.getMessage(), failure);
        }
    }

    private static Map<String, Object> readValues(
            JsonReader reader, Map<String, Setting<?>> definitions) throws IOException {
        Map<String, Object> values = new LinkedHashMap<>();
        reader.beginObject();
        while (reader.hasNext()) {
            String key = reader.nextName();
            if (values.containsKey(key)) {
                throw new IllegalArgumentException("Duplicate setting key: " + key);
            }
            Setting<?> definition = definitions.get(key);
            if (definition == null) {
                throw new IllegalArgumentException("Unknown Morphe setting: " + key);
            }
            values.put(key, readValue(reader, definition));
        }
        reader.endObject();
        return values;
    }

    private static Object readValue(JsonReader reader, Setting<?> definition) throws IOException {
        Class<?> type = definition.type();
        JsonToken token = reader.peek();
        if (type == Boolean.class) {
            requireToken(token, JsonToken.BOOLEAN, definition);
            return reader.nextBoolean();
        }
        if (type == String.class) {
            requireToken(token, JsonToken.STRING, definition);
            return reader.nextString();
        }
        if (type == Integer.class || type == Long.class || type == Float.class || type == Double.class) {
            requireToken(token, JsonToken.NUMBER, definition);
            if (type == Integer.class) return reader.nextInt();
            if (type == Long.class) return reader.nextLong();
            if (type == Float.class) return (float) reader.nextDouble();
            return reader.nextDouble();
        }
        throw new IllegalArgumentException("Unsupported setting type for " + definition.key() + ": " + type);
    }

    private static void requireToken(JsonToken actual, JsonToken expected, Setting<?> definition) {
        if (actual != expected) {
            throw new IllegalArgumentException(
                    definition.key() + " expects " + expected + " but got " + actual);
        }
    }

    private static void writeValue(JsonWriter writer, Setting<?> definition, Object value) throws IOException {
        Class<?> type = definition.type();
        if (type == Boolean.class) writer.value((Boolean) value);
        else if (type == String.class) writer.value((String) value);
        else if (type == Integer.class) writer.value((Integer) value);
        else if (type == Long.class) writer.value((Long) value);
        else if (type == Float.class) writer.value((Float) value);
        else if (type == Double.class) writer.value((Double) value);
        else throw new IllegalArgumentException("Unsupported setting type for " + definition.key() + ": " + type);
    }
}
