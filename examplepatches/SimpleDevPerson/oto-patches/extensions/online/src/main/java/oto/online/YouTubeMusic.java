package oto.online;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import com.grack.nanojson.JsonArray;
import com.grack.nanojson.JsonObject;
import org.schabi.newpipe.extractor.Image;
import org.schabi.newpipe.extractor.MediaFormat;
import org.schabi.newpipe.extractor.NewPipe;
import org.schabi.newpipe.extractor.ServiceList;
import org.schabi.newpipe.extractor.downloader.Downloader;
import org.schabi.newpipe.extractor.downloader.Request;
import org.schabi.newpipe.extractor.downloader.Response;
import org.schabi.newpipe.extractor.exceptions.ExtractionException;
import org.schabi.newpipe.extractor.services.youtube.linkHandler.YoutubeSearchQueryHandlerFactory;
import org.schabi.newpipe.extractor.stream.AudioStream;
import org.schabi.newpipe.extractor.stream.AudioTrackType;
import org.schabi.newpipe.extractor.stream.DeliveryMethod;
import org.schabi.newpipe.extractor.stream.StreamInfoItem;

final class YouTubeMusic {
    private static final String AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";

    static {
        NewPipe.init(new Downloader() {
            @Override public Response execute(Request request) throws IOException {
                return fetch(request);
            }
        });
    }

    private YouTubeMusic() {}

    static List<OnlineTrack> search(String query) throws IOException, ExtractionException {
        var search = ServiceList.YouTube.getSearchExtractor(query,
                Collections.singletonList(YoutubeSearchQueryHandlerFactory.MUSIC_SONGS), "");
        search.fetchPage();
        Set<String> audioTracks = new HashSet<>();
        try {
            // NewPipe exposes the result as StreamInfoItem, without YouTube Music's video classification.
            java.lang.reflect.Field data = search.getClass().getDeclaredField("initialData");
            data.setAccessible(true);
            collectAudioTracks(data.get(search), audioTracks);
        } catch (ReflectiveOperationException error) {
            throw new IOException("Classificazione dei brani YouTube Music non disponibile", error);
        }
        Map<String, OnlineTrack> tracks = new LinkedHashMap<>();
        for (var item : search.getInitialPage().getItems()) {
            if (!(item instanceof StreamInfoItem)) continue;
            StreamInfoItem track = (StreamInfoItem) item;
            if (track.getDuration() <= 0 || track.getName() == null || track.getUploaderName() == null) continue;
            String id = ServiceList.YouTube.getStreamLHFactory().getId(track.getUrl());
            if (!audioTracks.contains(id)) continue;
            String artwork = track.getThumbnails().stream().filter(image -> image.getWidth() == image.getHeight()
                            && image.getWidth() > 0)
                    .max(Comparator.comparingInt(Image::getWidth)).map(Image::getUrl).orElse("");
            if (artwork.isEmpty()) artwork = track.getThumbnails().stream().max(Comparator.comparingInt(Image::getWidth))
                    .map(Image::getUrl).orElse("");
            tracks.putIfAbsent(track.getUrl(), new OnlineTrack(track.getName(), track.getUploaderName(),
                    track.getDuration(), track.getUrl(), artwork));
            if (tracks.size() == 12) break;
        }
        return new ArrayList<>(tracks.values());
    }

    static void collectAudioTracks(Object item, Set<String> collected) {
        if (item instanceof JsonObject) {
            JsonObject object = (JsonObject) item;
            JsonObject watch = object.getObject("watchEndpoint");
            String type = watch.getObject("watchEndpointMusicSupportedConfigs")
                    .getObject("watchEndpointMusicConfig").getString("musicVideoType", "");
            if ("MUSIC_VIDEO_TYPE_ATV".equals(type)) {
                String video = watch.getString("videoId", "");
                if (!video.isEmpty()) collected.add(video);
            }
            for (Object child : object.values()) collectAudioTracks(child, collected);
        } else if (item instanceof JsonArray) {
            for (Object child : (JsonArray) item) collectAudioTracks(child, collected);
        }
    }

    static List<AudioStreamInfo> streams(String youtubeUrl) throws IOException, ExtractionException {
        var extractor = ServiceList.YouTube.getStreamExtractor(youtubeUrl);
        extractor.fetchPage();
        List<AudioStream> candidates = new ArrayList<>();
        for (AudioStream stream : extractor.getAudioStreams()) {
            if (stream.isUrl() && stream.getFormat() == MediaFormat.M4A
                    && stream.getDeliveryMethod() == DeliveryMethod.PROGRESSIVE_HTTP
                    && (stream.getAudioTrackType() == null || stream.getAudioTrackType() == AudioTrackType.ORIGINAL)
                    && googleAudio(stream.getContent())) candidates.add(stream);
        }
        candidates.sort(Comparator.comparingInt(AudioStream::getAverageBitrate).reversed());
        Map<String, AudioStreamInfo> result = new LinkedHashMap<>();
        for (AudioStream stream : candidates) {
            var itag = stream.getItagItem();
            result.putIfAbsent(stream.getContent(), new AudioStreamInfo(stream.getContent(), stream.getBitrate(),
                    stream.getAverageBitrate(), itag == null ? 0 : itag.getSampleRate()));
        }
        return new ArrayList<>(result.values());
    }

    private static boolean googleAudio(String address) {
        URI uri = URI.create(address);
        if (!"https".equals(uri.getScheme()) || uri.getHost() == null || uri.getUserInfo() != null) return false;
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        return host.equals("googlevideo.com") || host.endsWith(".googlevideo.com");
    }

    private static Response fetch(Request request) throws IOException {
        if (Thread.currentThread().isInterrupted()) throw new IOException("Ricerca annullata");
        HttpURLConnection connection = connect(request.url());
        try {
            connection.setRequestMethod(request.httpMethod());
            for (var entry : request.headers().entrySet()) {
                for (String value : entry.getValue()) connection.addRequestProperty(entry.getKey(), value);
            }
            if (connection.getRequestProperty("User-Agent") == null) connection.setRequestProperty("User-Agent", AGENT);
            byte[] data = request.dataToSend();
            if (data != null) {
                connection.setDoOutput(true);
                try (OutputStream output = connection.getOutputStream()) { output.write(data); }
            }
            int status = connection.getResponseCode();
            return new Response(status, connection.getResponseMessage(), connection.getHeaderFields(),
                    read(status < 400 ? connection.getInputStream() : connection.getErrorStream()),
                    connection.getURL().toExternalForm());
        } finally {
            connection.disconnect();
        }
    }

    static HttpURLConnection connect(String address) throws IOException {
        URI uri = URI.create(address);
        if (!"https".equals(uri.getScheme())) throw new IOException("Connessione HTTPS richiesta");
        HttpURLConnection connection = (HttpURLConnection) uri.toURL().openConnection();
        connection.setConnectTimeout(8000);
        connection.setReadTimeout(8000);
        return connection;
    }

    static String read(InputStream input) throws IOException {
        if (input == null) return "";
        try (InputStream stream = input; ByteArrayOutputStream text = new ByteArrayOutputStream()) {
            byte[] bytes = new byte[8192];
            for (int count; (count = stream.read(bytes)) != -1;) {
                if (Thread.currentThread().isInterrupted() || text.size() + count > 12 * 1024 * 1024) {
                    throw new IOException("Risposta troppo grande o richiesta annullata");
                }
                text.write(bytes, 0, count);
            }
            return new String(text.toByteArray(), StandardCharsets.UTF_8);
        }
    }
}
