/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/4891
 *
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.music.patches.casting;

import static app.morphe.extension.shared.utils.StringRef.str;

import androidx.annotation.Nullable;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import rvx.http.okhttp3.MediaType;
import rvx.http.okhttp3.Request;
import rvx.http.okhttp3.RequestBody;
import rvx.http.okhttp3.Response;

/** UPnP transport and rendering control for a LAN speaker. */
final class SonosSoapClient {
    private static final String AV_TRANSPORT = "urn:schemas-upnp-org:service:AVTransport:1";
    private static final String RENDERING_CONTROL = "urn:schemas-upnp-org:service:RenderingControl:1";
    private static final String SOAP = "http://schemas.xmlsoap.org/soap/envelope/";
    private static final String MASTER = "<Channel>Master</Channel>";
    private static final MediaType SOAP_XML = MediaType.parse("text/xml; charset=utf-8");
    private static final int CONNECT_TIMEOUT_MILLIS = 3000;
    private static final int READ_TIMEOUT_MILLIS = 4000;
    private static final long PLAY_DELAY_MILLIS = 150;
    private static final int MAX_VOLUME = 100;

    private static final ExecutorService commands = Executors.newSingleThreadExecutor();
    /** Only the newest load or stop for a device may start playback or publish a failure. */
    private static final Map<String, Object> transportCommands = new ConcurrentHashMap<>();

    private SonosSoapClient() {
    }

    static void playStream(SonosDevice device, String streamUrl, @Nullable TrackInfo track) {
        Object command = new Object();
        transportCommands.put(device.id(), command);
        commands.execute(() -> playStream(device, streamUrl, track, command));
    }

    private static void playStream(SonosDevice device, String streamUrl, @Nullable TrackInfo track, Object command) {
        if (!isCurrent(device, command)) {
            return;
        }
        String metadata = track == null ? "" : escapeXml(didl(streamUrl, track));
        String uri = "<CurrentURI>" + escapeXml(streamUrl) + "</CurrentURI>"
                + "<CurrentURIMetaData>" + metadata + "</CurrentURIMetaData>";
        if (transport(device, "SetAVTransportURI", uri) == null) {
            onPlayFailed(device, command);
            return;
        }
        try {
            Thread.sleep(PLAY_DELAY_MILLIS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            transportCommands.remove(device.id(), command);
            return;
        }
        if (!isCurrent(device, command)) {
            return;
        }
        if (transport(device, "Play", "<Speed>1</Speed>") == null) {
            onPlayFailed(device, command);
            return;
        }
        transportCommands.remove(device.id(), command);
    }

    private static boolean isCurrent(SonosDevice device, Object command) {
        return transportCommands.get(device.id()) == command;
    }

    private static void onPlayFailed(SonosDevice device, Object command) {
        Utils.runOnMainThread(() -> {
            if (transportCommands.remove(device.id(), command)) {
                Utils.showToastLong(str("rvx_music_casting_connection_failed", device.name()));
                SpeakerManager.onSpeakerLost(device, false);
            }
        });
    }

    static void stop(SonosDevice device) {
        Object command = new Object();
        transportCommands.put(device.id(), command);
        commands.execute(() -> {
            if (isCurrent(device, command)) {
                transport(device, "Stop", "");
                transportCommands.remove(device.id(), command);
            }
        });
    }

    static void setVolume(SonosDevice device, int volume) {
        int clamped = Math.max(0, Math.min(MAX_VOLUME, volume));
        commands.execute(() -> rendering(device, "SetVolume", MASTER + "<DesiredVolume>" + clamped
                + "</DesiredVolume>"));
    }

    @Nullable
    static Integer getVolume(SonosDevice device) {
        Future<Integer> result = commands.submit(() -> readVolume(device));
        try {
            return result.get();
        } catch (ExecutionException ex) {
            Logger.printException(() -> "Could not read speaker volume", ex);
            return null;
        } catch (InterruptedException ex) {
            result.cancel(false);
            Thread.currentThread().interrupt();
            return null;
        }
    }

    @Nullable
    private static Integer readVolume(SonosDevice device) {
        String volume = readResponse(rendering(device, "GetVolume", MASTER), "GetVolume", "CurrentVolume");
        if (volume == null) {
            return null;
        }
        try {
            int percent = Integer.parseInt(volume);
            return percent >= 0 && percent <= MAX_VOLUME ? percent : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    @Nullable
    static String getTransportState(SonosDevice device) {
        return readResponse(transport(device, "GetTransportInfo", ""), "GetTransportInfo", "CurrentTransportState");
    }

    @Nullable
    static String getSourceUri(SonosDevice device) {
        return readResponse(transport(device, "GetMediaInfo", ""), "GetMediaInfo", "CurrentURI");
    }

    @Nullable
    static Double getPlayedSeconds(SonosDevice device) {
        String position = readResponse(transport(device, "GetPositionInfo", ""), "GetPositionInfo", "RelTime");
        return position == null ? null : parsePosition(position);
    }

    @Nullable
    static Double parsePosition(String position) {
        if (!position.matches("[0-9]+:[0-5][0-9]:[0-5][0-9](?:\\.[0-9]+)?")) {
            return null;
        }
        String[] parts = position.split(":");
        double seconds = Double.parseDouble(parts[0]) * 3600 + Integer.parseInt(parts[1]) * 60
                + Double.parseDouble(parts[2]);
        return Double.isFinite(seconds) ? seconds : null;
    }

    private static String didl(String streamUrl, TrackInfo track) {
        String albumArt = track.albumArtUrl() == null ? ""
                : "<upnp:albumArtURI>" + escapeXml(track.albumArtUrl()) + "</upnp:albumArtURI>";
        return "<DIDL-Lite xmlns:dc=\"http://purl.org/dc/elements/1.1/\""
                + " xmlns:upnp=\"urn:schemas-upnp-org:metadata-1-0/upnp/\""
                + " xmlns=\"urn:schemas-upnp-org:metadata-1-0/DIDL-Lite/\">"
                + "<item id=\"-1\" parentID=\"-1\" restricted=\"1\">"
                + "<dc:title>" + escapeXml(track.title()) + "</dc:title>"
                + "<dc:creator>" + escapeXml(track.artist()) + "</dc:creator>" + albumArt
                + "<upnp:class>object.item.audioItem.audioBroadcast</upnp:class>"
                + "<res protocolInfo=\"http-get:*:audio/wav:*\">" + escapeXml(streamUrl) + "</res>"
                + "</item></DIDL-Lite>";
    }

    @Nullable
    private static String transport(SonosDevice device, String action, String parameters) {
        return send(device, device.avTransportControlUrl(), AV_TRANSPORT, action, parameters);
    }

    @Nullable
    private static String rendering(SonosDevice device, String action, String parameters) {
        return send(device, device.renderingControlUrl(), RENDERING_CONTROL, action, parameters);
    }

    @Nullable
    private static String send(SonosDevice device, String controlUrl, String service,
                               String action, String parameters) {
        String envelope = "<?xml version=\"1.0\" encoding=\"utf-8\"?>"
                + "<s:Envelope xmlns:s=\"" + SOAP + "\" s:encodingStyle=\"http://schemas.xmlsoap.org/soap/encoding/\">"
                + "<s:Body><u:" + action + " xmlns:u=\"" + service + "\"><InstanceID>0</InstanceID>"
                + parameters + "</u:" + action + "></s:Body></s:Envelope>";
        Request request = new Request.Builder().url(controlUrl)
                .post(RequestBody.create(SOAP_XML, envelope))
                .header("SOAPAction", "\"" + service + "#" + action + "\"")
                .header("Connection", "close")
                .build();
        try (Response response = SonosDiscovery.control(request, device.ip(), CONNECT_TIMEOUT_MILLIS,
                READ_TIMEOUT_MILLIS).execute()) {
            if (!response.isSuccessful()) {
                Logger.printDebug(() -> action + " failed with response code: " + response.code());
                return null;
            }
            return SonosDiscovery.readXml(response);
        } catch (IOException ex) {
            Logger.printDebug(() -> action + " failed", ex);
            return null;
        }
    }

    @Nullable
    static String readResponse(@Nullable String xml, String action, String field) {
        if (xml == null) {
            return null;
        }
        try {
            XmlPullParser parser = SonosDiscovery.parser(xml);
            if (parser.nextTag() != XmlPullParser.START_TAG || !"Envelope".equals(parser.getName())
                    || !SOAP.equals(parser.getNamespace())) {
                return null;
            }
            boolean body = false;
            boolean response = false;
            String result = null;
            for (int event; (event = parser.next()) != XmlPullParser.END_DOCUMENT; ) {
                int depth = parser.getDepth();
                if (event == XmlPullParser.START_TAG) {
                    if (depth == 2) {
                        body = "Body".equals(parser.getName()) && SOAP.equals(parser.getNamespace());
                    } else if (body && depth == 3) {
                        response = (action + "Response").equals(parser.getName());
                    } else if (response && depth == 4 && field.equals(parser.getName())) {
                        if (result != null) {
                            return null;
                        }
                        result = parser.nextText().trim();
                    }
                } else if (event == XmlPullParser.END_TAG && depth == 3) {
                    response = false;
                }
            }
            return result;
        } catch (IOException | XmlPullParserException ex) {
            Logger.printDebug(() -> "Invalid " + action + " response", ex);
            return null;
        }
    }

    static String escapeXml(String text) {
        StringBuilder escaped = new StringBuilder(text.length());
        for (int index = 0; index < text.length(); ) {
            int codePoint = text.codePointAt(index);
            index += Character.charCount(codePoint);
            switch (codePoint) {
                case '&' -> escaped.append("&amp;");
                case '<' -> escaped.append("&lt;");
                case '>' -> escaped.append("&gt;");
                case '"' -> escaped.append("&quot;");
                case '\'' -> escaped.append("&apos;");
                default -> {
                    if (codePoint == '\t' || codePoint == '\r' || codePoint == '\n'
                            || (codePoint >= 0x20 && codePoint <= 0xd7ff)
                            || (codePoint >= 0xe000 && codePoint <= 0xfffd) || codePoint >= 0x10000) {
                        escaped.appendCodePoint(codePoint);
                    }
                }
            }
        }
        return escaped.toString();
    }
}
