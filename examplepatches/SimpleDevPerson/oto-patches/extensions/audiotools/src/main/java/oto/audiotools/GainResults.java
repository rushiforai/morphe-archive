package oto.audiotools;

import android.content.Context;
import android.net.Uri;
import android.util.AtomicFile;
import android.util.JsonReader;
import android.util.JsonToken;
import android.util.JsonWriter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

final class GainResults {
    private GainResults() {}

    static AtomicFile file(Context context) {
        return new AtomicFile(new File(context.getFilesDir(), "oto-replaygain-results.json"));
    }

    static List<ReplayGainPage.Track> load(Context context) throws IOException {
        List<ReplayGainPage.Track> tracks = new ArrayList<>();
        try (JsonReader reader = new JsonReader(new InputStreamReader(file(context).openRead(), StandardCharsets.UTF_8))) {
            reader.beginArray();
            while (reader.hasNext()) {
                reader.beginArray();
                Uri uri = Uri.parse(reader.nextString());
                String name = reader.nextString();
                ReplayGainPage.Track track = new ReplayGainPage.Track(uri, name, optional(reader));
                track.message = optional(reader);
                if (reader.peek() == JsonToken.NULL) {
                    reader.nextNull();
                } else {
                    track.tags = new GainFiles.Tags();
                    reader.beginArray();
                    for (int i = 0; i < track.tags.values.length; i++) track.tags.values[i] = optional(reader);
                    reader.endArray();
                }
                reader.endArray();
                tracks.add(track);
            }
            reader.endArray();
        }
        return tracks;
    }

    static void save(Context context, List<ReplayGainPage.Track> tracks) throws IOException {
        AtomicFile file = file(context);
        FileOutputStream stream = file.startWrite();
        try {
            JsonWriter writer = new JsonWriter(new OutputStreamWriter(stream, StandardCharsets.UTF_8));
            writer.beginArray();
            for (ReplayGainPage.Track track : tracks) {
                writer.beginArray();
                writer.value(track.file.toString()).value(track.name).value(track.path).value(track.message);
                if (track.tags == null) {
                    writer.nullValue();
                } else {
                    writer.beginArray();
                    for (String value : track.tags.values) writer.value(value);
                    writer.endArray();
                }
                writer.endArray();
            }
            writer.endArray();
            writer.flush();
            file.finishWrite(stream);
        } catch (IOException | RuntimeException error) {
            file.failWrite(stream);
            throw error;
        }
    }

    private static String optional(JsonReader reader) throws IOException {
        if (reader.peek() != JsonToken.NULL) return reader.nextString();
        reader.nextNull();
        return null;
    }
}
