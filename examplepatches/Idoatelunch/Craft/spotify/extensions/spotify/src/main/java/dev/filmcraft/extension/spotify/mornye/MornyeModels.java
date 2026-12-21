package dev.filmcraft.extension.spotify.mornye;

import java.util.UUID;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Plain track & download-job models persisted in the queue JSON file.
 */
public final class MornyeModels {
    private MornyeModels() {}

    public enum Status {
        QUEUED,
        PREPARING,
        DOWNLOADING,
        FINALIZING,
        COMPLETED,
        FAILED,
        CANCELLED,
        SKIPPED
    }

    public static final class TrackSpec {
        public String spotifyUri = "";
        public String spotifyId = "";
        public String title = "";
        public String artist = "";
        public String album = "";
        public String albumArtist = "";
        public String albumUri = "";
        public String coverUrl = "";
        public String isrc = "";
        public String releaseDate = "";
        public long durationMs;
        public int trackNumber;
        public int totalTracks;
        public int discNumber;
        public int totalDiscs;
        public boolean explicit;
        public String playlistName = "";

        public String bestId() {
            if (spotifyId != null && !spotifyId.isEmpty()) return spotifyId;
            if (spotifyUri != null && spotifyUri.startsWith("spotify:track:")) {
                return spotifyUri.substring("spotify:track:".length());
            }
            return "";
        }

        public String displayTitle() {
            return (title != null && !title.isEmpty()) ? title : bestId();
        }

        public JSONObject toJson() throws JSONException {
            return new JSONObject()
                    .put("spotify_uri", spotifyUri)
                    .put("spotify_id", bestId())
                    .put("title", title)
                    .put("artist", artist)
                    .put("album", album)
                    .put("album_artist", albumArtist)
                    .put("album_uri", albumUri)
                    .put("cover_url", coverUrl)
                    .put("isrc", isrc)
                    .put("release_date", releaseDate)
                    .put("duration_ms", durationMs)
                    .put("track_number", trackNumber)
                    .put("total_tracks", totalTracks)
                    .put("disc_number", discNumber)
                    .put("total_discs", totalDiscs)
                    .put("explicit", explicit)
                    .put("playlist_name", playlistName);
        }

        public static TrackSpec fromJson(JSONObject o) {
            TrackSpec t = new TrackSpec();
            t.spotifyUri = o.optString("spotify_uri", "");
            t.spotifyId = o.optString("spotify_id", "");
            t.title = o.optString("title", "");
            t.artist = o.optString("artist", "");
            t.album = o.optString("album", "");
            t.albumArtist = o.optString("album_artist", "");
            t.albumUri = o.optString("album_uri", "");
            t.coverUrl = o.optString("cover_url", "");
            t.isrc = o.optString("isrc", "");
            t.releaseDate = o.optString("release_date", "");
            t.durationMs = o.optLong("duration_ms", 0);
            t.trackNumber = o.optInt("track_number", 0);
            t.totalTracks = o.optInt("total_tracks", 0);
            t.discNumber = o.optInt("disc_number", 0);
            t.totalDiscs = o.optInt("total_discs", 0);
            t.explicit = o.optBoolean("explicit", false);
            t.playlistName = o.optString("playlist_name", "");
            return t;
        }
    }

    public static final class DownloadJob {
        public final String id;
        public final TrackSpec track;
        public volatile Status status = Status.QUEUED;
        public volatile double progress;
        public volatile long bytesReceived;
        public volatile long bytesTotal;
        public volatile double speedMbps;
        public volatile String stage = "";
        public volatile String service = "";
        public volatile String outputPath = "";
        public volatile String error = "";
        public volatile String errorType = "";
        public volatile int retries;
        public final long createdAt;
        public volatile long updatedAt;

        public DownloadJob(TrackSpec track) {
            this(UUID.randomUUID().toString(), track, System.currentTimeMillis());
        }

        public DownloadJob(String id, TrackSpec track, long createdAt) {
            this.id = id;
            this.track = track;
            this.createdAt = createdAt;
            this.updatedAt = createdAt;
        }

        public boolean isActive() {
            return status == Status.QUEUED
                    || status == Status.PREPARING
                    || status == Status.DOWNLOADING
                    || status == Status.FINALIZING;
        }

        public JSONObject toJson() throws JSONException {
            return new JSONObject()
                    .put("id", id)
                    .put("track", track.toJson())
                    .put("status", status.name())
                    .put("progress", progress)
                    .put("bytes_received", bytesReceived)
                    .put("bytes_total", bytesTotal)
                    .put("speed_mbps", speedMbps)
                    .put("stage", stage)
                    .put("service", service)
                    .put("output_path", outputPath)
                    .put("error", error)
                    .put("error_type", errorType)
                    .put("retries", retries)
                    .put("created_at", createdAt)
                    .put("updated_at", updatedAt);
        }

        public static DownloadJob fromJson(JSONObject o) {
            JSONObject trackObj = o.optJSONObject("track");
            TrackSpec track = trackObj != null ? TrackSpec.fromJson(trackObj) : new TrackSpec();
            DownloadJob job = new DownloadJob(
                    o.optString("id", UUID.randomUUID().toString()),
                    track,
                    o.optLong("created_at", System.currentTimeMillis())
            );
            String st = o.optString("status", Status.QUEUED.name());
            try {
                job.status = Status.valueOf(st);
            } catch (IllegalArgumentException e) {
                job.status = Status.FAILED;
            }
            job.progress = o.optDouble("progress", 0.0);
            job.bytesReceived = o.optLong("bytes_received", 0);
            job.bytesTotal = o.optLong("bytes_total", 0);
            job.speedMbps = o.optDouble("speed_mbps", 0.0);
            job.stage = o.optString("stage", "");
            job.service = o.optString("service", "");
            job.outputPath = o.optString("output_path", "");
            job.error = o.optString("error", "");
            job.errorType = o.optString("error_type", "");
            job.retries = o.optInt("retries", 0);
            job.updatedAt = o.optLong("updated_at", job.createdAt);
            return job;
        }
    }
}
