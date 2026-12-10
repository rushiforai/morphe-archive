package oto.sources;

import android.app.AlertDialog;
import android.app.Service;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.json.JSONException;

public final class TrackSources {
    private static final int ART_PAGER = 0x7f0a008b;
    private static final String ENABLED = "canvas_enabled";
    private static final String ENDPOINT = "canvas_endpoint";
    private static final String PROVIDER = "canvas_provider";
    private static final int LOCAL = 0;
    private static final int AURA = 1;
    private static final int CUSTOM = 2;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService LOOKUP = Executors.newSingleThreadExecutor();
    private static final Set<Panel> PANELS = new HashSet<>();
    private static SourceCatalog.Track active;
    private static boolean playing;

    private TrackSources() {}

    public static void onEvent(Service service, String reason) {
        if (!"com.piyush.music.metachanged".equals(reason) && !"com.piyush.music.playstatechanged".equals(reason)) return;
        try {
            Object song = call(service, "a\u030b");
            SourceCatalog.Track track = song == null ? null : new SourceCatalog.Track(
                    string(song, "getTitle"), string(song, "getArtistName"), string(song, "getAlbumName"),
                    string(song, "getPath"), (long) call(song, "getDuration"));
            boolean isPlaying = (boolean) call(service, "a\u0314");
            MAIN.post(() -> update(track, isPlaying));
        } catch (ReflectiveOperationException error) {
            android.util.Log.w("OtoSources", "Impossibile leggere il brano attivo", error);
        }
    }

    public static void onStop() { MAIN.post(() -> update(null, false)); }

    public static void addSettings(LinearLayout page, Object fragment) {
        if (!"\u0585\u061a".equals(fragment.getClass().getName())) return;
        Context context = page.getContext();
        LayoutInflater inflater = LayoutInflater.from(context);
        TextView heading = (TextView) inflater.inflate(0x7f0d00ab, page, false);
        heading.setText("Canvas");
        heading.setAccessibilityHeading(true);
        page.addView(heading);
        View row = inflater.inflate(0x7f0d00b3, page, false);
        ((TextView) row.findViewById(0x7f0a03c5)).setText("Fonti del brano e Canvas");
        row.findViewById(0x7f0a03c7).setVisibility(View.GONE);
        android.graphics.drawable.GradientDrawable surface = new android.graphics.drawable.GradientDrawable();
        surface.setCornerRadius(24 * context.getResources().getDisplayMetrics().density);
        android.content.res.TypedArray attributes = context.obtainStyledAttributes(new int[]{0x7f04017a});
        try {
            surface.setColor(attributes.getColor(0, 0));
        } finally {
            attributes.recycle();
        }
        row.setBackground(surface);
        row.setClipToOutline(true);
        int margin = context.getResources().getDimensionPixelSize(0x7f070047);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMarginStart(margin);
        params.setMarginEnd(margin);
        row.setFocusable(true);
        row.setOnClickListener(view -> {
            SourceCatalog.Track track = active;
            if (track == null) canvasSettings(context, null);
            else openSources(context, track);
        });
        page.addView(row, params);
    }

    public static void install(ViewGroup pager) {
        if (pager.getId() != ART_PAGER || pager.getTag(ART_PAGER) instanceof Panel) return;
        Panel panel = new Panel(pager);
        pager.setTag(ART_PAGER, panel);
        pager.addOnAttachStateChangeListener(panel);
        if (pager.isAttachedToWindow()) panel.onViewAttachedToWindow(pager);
    }

    private static void update(SourceCatalog.Track track, boolean isPlaying) {
        active = track;
        playing = isPlaying;
        for (Panel panel : PANELS) panel.refresh();
    }

    private static final class Panel implements View.OnAttachStateChangeListener, ViewTreeObserver.OnPreDrawListener {
        private final ViewGroup pager;
        private final Rect visibleBounds = new Rect();
        private ViewTreeObserver tree;
        private boolean visible;
        private CanvasVideo video;
        private SourceCatalog.Track requested;
        private String endpoint;
        private int provider;
        private String source = "";
        private int requestId;
        private Future<?> lookup;

        Panel(ViewGroup pager) {
            this.pager = pager;
        }

        @Override public void onViewAttachedToWindow(View view) {
            if (!PANELS.add(this)) return;
            tree = pager.getViewTreeObserver();
            tree.addOnPreDrawListener(this);
        }

        @Override public void onViewDetachedFromWindow(View view) {
            if (tree != null && tree.isAlive()) tree.removeOnPreDrawListener(this);
            tree = null;
            PANELS.remove(this);
            visible = false;
            refresh();
        }

        @Override public boolean onPreDraw() {
            boolean shown = pager.isShown() && pager.getWindowVisibility() == View.VISIBLE
                    && pager.getGlobalVisibleRect(visibleBounds);
            if (shown != visible) {
                visible = shown;
                refresh();
            }
            if (video != null) layoutVideo();
            return true;
        }

        void refresh() {
            SharedPreferences prefs = preferences(pager.getContext());
            SourceCatalog.Track track = visible && prefs.getBoolean(ENABLED, false) ? active : null;
            int mode = provider(prefs);
            String address = mode == AURA ? SourceCatalog.AURA_CANVAS : mode == CUSTOM ? prefs.getString(ENDPOINT, "") : "";
            if (!java.util.Objects.equals(track, requested) || mode != provider || !address.equals(endpoint)) {
                if (lookup != null) lookup.cancel(true);
                requested = track;
                provider = mode;
                endpoint = address;
                source = "";
                int id = ++requestId;
                if (track != null) {
                    Context context = pager.getContext().getApplicationContext();
                    lookup = LOOKUP.submit(() -> {
                        String clip = resolveVideo(context, track, address, mode == AURA);
                        MAIN.post(() -> {
                            if (id != requestId) return;
                            source = clip;
                            refresh();
                        });
                    });
                }
            }
            showVideo(visible ? source : "");
        }

        private void showVideo(String clip) {
            if (video != null && !video.source().equals(clip)) {
                video.release();
                pager.getOverlay().remove(video);
                video = null;
            }
            if (video == null && !clip.isEmpty()) {
                video = new CanvasVideo(pager.getContext(), clip);
                layoutVideo();
                pager.getOverlay().add(video);
            }
            if (video != null) video.setPlaying(playing);
        }

        private void layoutVideo() {
            int width = pager.getWidth();
            int height = pager.getHeight();
            if (video.getWidth() == width && video.getHeight() == height) return;
            video.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
            video.layout(0, 0, width, height);
        }

        void reload() {
            endpoint = null;
            refresh();
        }
    }

    private static String resolveVideo(Context context, SourceCatalog.Track track, String endpoint, boolean automatic) {
        String importedUri = preferences(context).getString("video_" + key(track), "");
        if (!importedUri.isEmpty()) return importedUri;
        if (!track.path.isEmpty()) {
            File audio = new File(track.path);
            String name = audio.getName();
            int extension = name.lastIndexOf('.');
            if (extension > 0) name = name.substring(0, extension);
            String filename = name + ".canvas.mp4";
            File besideAudio = new File(audio.getParentFile(), filename);
            if (besideAudio.isFile() && besideAudio.canRead()) return besideAudio.getPath();
            File directory = context.getExternalFilesDir("canvas");
            if (directory != null) {
                File imported = new File(directory, filename);
                if (imported.isFile() && imported.canRead()) return imported.getPath();
            }
        }
        if (endpoint.isEmpty()) return "";
        try {
            String spotify = spotifyOverride(context, track);
            if (spotify.isEmpty() && automatic) {
                String video = SourceCatalog.searchAuraCanvas(track);
                if (!video.isEmpty()) return CanvasFiles.download(context, video);
            }
            if (spotify.isEmpty()) spotify = SourceCatalog.resolve(track).spotify;
            return CanvasFiles.download(context, SourceCatalog.canvas(endpoint, spotify));
        } catch (IOException | JSONException error) {
            if (!Thread.currentThread().isInterrupted()) {
                android.util.Log.w("OtoSources", "Canvas non disponibile: " + error.getClass().getSimpleName());
            }
            return "";
        }
    }

    private static void openSources(Context context, SourceCatalog.Track track) {
        SourceCatalog.Links[] links = {new SourceCatalog.Links(spotifyOverride(context, track), "")};
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle("Fonti del brano")
                .setItems(links[0].labels(), (d, index) -> {
                    if (index == 2) editSpotify(context, track);
                    else open(context, links[0].link(index, track));
                })
                .setNeutralButton("Canvas", (d, which) -> canvasSettings(context, track))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
        LOOKUP.execute(() -> {
            try {
                SourceCatalog.Links result = sources(context, track);
                MAIN.post(() -> {
                    if (!dialog.isShowing()) return;
                    links[0] = result;
                    dialog.getListView().setAdapter(new android.widget.ArrayAdapter<>(
                            context, android.R.layout.select_dialog_item, result.labels()));
                });
            } catch (IOException | JSONException error) {
                // The two search links are already available.
            }
        });
    }

    private static void canvasSettings(Context context, SourceCatalog.Track track) {
        SharedPreferences prefs = preferences(context);
        AlertDialog.Builder dialog = new AlertDialog.Builder(context).setTitle("Canvas")
                .setMultiChoiceItems(new String[]{"Mostra il Canvas durante la riproduzione"},
                        new boolean[]{prefs.getBoolean(ENABLED, false)}, (window, which, enabled) -> {
                            prefs.edit().putBoolean(ENABLED, enabled).apply();
                            for (Panel panel : PANELS) panel.refresh();
                        })
                .setNeutralButton("Fonte online", (window, which) -> chooseProvider(context))
                .setPositiveButton("Fine", null);
        if (track != null) dialog.setNegativeButton("Scegli clip", (window, which) -> importVideo(context, track));
        dialog.show();
    }

    private static void importVideo(Context context, SourceCatalog.Track track) {
        String trackKey = key(track);
        Runnable choose = () -> context.startActivity(new Intent(context, CanvasPicker.class)
                .putExtra(CanvasPicker.TRACK, trackKey));
        if (preferences(context).contains("video_" + trackKey)) {
            new AlertDialog.Builder(context).setTitle("Clip Canvas")
                    .setItems(new String[]{"Sostituisci clip", "Rimuovi clip"}, (dialog, index) -> {
                        if (index == 0) choose.run();
                        else saveVideo(context, trackKey, null);
                    }).show();
        } else {
            choose.run();
        }
    }

    static void saveVideo(Context context, String trackKey, Uri uri) {
        SharedPreferences prefs = preferences(context);
        String pref = "video_" + trackKey;
        String previous = prefs.getString(pref, "");
        prefs.edit().putString(pref, uri == null ? null : uri.toString()).apply();
        if (!previous.isEmpty() && !prefs.getAll().containsValue(previous)) {
            try {
                context.getContentResolver().releasePersistableUriPermission(Uri.parse(previous), Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (SecurityException ignored) {
                // The system can revoke a document grant before the association is removed.
            }
        }
        for (Panel panel : PANELS) panel.reload();
    }

    private static void editSpotify(Context context, SourceCatalog.Track track) {
        EditText input = urlInput(context, "Link o URI Spotify", spotifyOverride(context, track));
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle("Link del brano su Spotify")
                .setView(input)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton("Salva", null).show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            String address = input.getText().toString().trim();
            String link = CatalogLinks.spotifyTrack(address);
            if (!address.isEmpty() && link.isEmpty()) {
                input.setError("Inserisci un link o URI Spotify a un singolo brano");
                return;
            }
            preferences(context).edit().putString("spotify_" + key(track), link).apply();
            for (Panel panel : PANELS) panel.reload();
            dialog.dismiss();
        });
    }

    private static int provider(SharedPreferences prefs) {
        int previous = prefs.getString(ENDPOINT, "").isEmpty() ? LOCAL : CUSTOM;
        return prefs.getInt(PROVIDER, previous);
    }

    private static void chooseProvider(Context context) {
        SharedPreferences prefs = preferences(context);
        new AlertDialog.Builder(context).setTitle("Fonte dei Canvas")
                .setSingleChoiceItems(new String[]{"Solo clip locali", "Aura Music", "Provider HTTPS personalizzato"},
                        provider(prefs), (dialog, selected) -> {
                            dialog.dismiss();
                            if (selected == LOCAL) setProvider(prefs.edit(), LOCAL);
                            else if (selected == CUSTOM) editProvider(context);
                            else if (provider(prefs) != AURA) {
                                new AlertDialog.Builder(context).setTitle("Usare Aura Music?")
                                        .setMessage("Aura Music riceve l’ID Spotify se hai associato un link. "
                                                + "Per la ricerca automatica riceve titolo, artista, album e durata.")
                                        .setNegativeButton(android.R.string.cancel, null)
                                        .setPositiveButton("Usa Aura Music", (confirmation, which) ->
                                                setProvider(prefs.edit(), AURA))
                                        .show();
                            }
                        })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static void editProvider(Context context) {
        SharedPreferences prefs = preferences(context);
        EditText input = urlInput(context, "https://…/api/canvas", prefs.getString(ENDPOINT, ""));
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle("Provider Canvas")
                .setMessage("Al provider viene inviato l’ID Spotify del brano. Lascia vuoto per usare i Canvas locali.")
                .setView(input)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton("Salva", null).show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            String endpoint = input.getText().toString().trim();
            URI uri = CatalogLinks.https(endpoint);
            if (!endpoint.isEmpty() && (uri == null || uri.getRawQuery() != null || uri.getRawFragment() != null)) {
                input.setError("Inserisci un indirizzo HTTPS senza query o frammento");
                return;
            }
            setProvider(prefs.edit().putString(ENDPOINT, endpoint), endpoint.isEmpty() ? LOCAL : CUSTOM);
            dialog.dismiss();
        });
    }

    private static void setProvider(SharedPreferences.Editor editor, int provider) {
        editor.putInt(PROVIDER, provider).apply();
        for (Panel panel : PANELS) panel.refresh();
    }

    private static EditText urlInput(Context context, String hint, String value) {
        EditText input = new EditText(context);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        input.setHint(hint);
        input.setText(value);
        return input;
    }

    private static SourceCatalog.Links sources(Context context, SourceCatalog.Track track) throws IOException, JSONException {
        SourceCatalog.Links result = SourceCatalog.resolve(track);
        String override = spotifyOverride(context, track);
        return override.isEmpty() ? result : new SourceCatalog.Links(override, result.youtubeMusic);
    }

    private static String spotifyOverride(Context context, SourceCatalog.Track track) {
        return preferences(context).getString("spotify_" + key(track), "");
    }

    private static String key(SourceCatalog.Track track) {
        String identity = track.path.isEmpty() ? track.query() + "\n" + track.length : track.path;
        return UUID.nameUUIDFromBytes(identity.getBytes(StandardCharsets.UTF_8)).toString();
    }

    private static void open(Context context, String address) {
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(address)));
        } catch (ActivityNotFoundException error) {
            Toast.makeText(context, "Nessuna app disponibile per aprire il collegamento", Toast.LENGTH_SHORT).show();
        }
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("oto_track_sources", Context.MODE_PRIVATE);
    }

    private static String string(Object target, String method) throws ReflectiveOperationException {
        String value = (String) call(target, method);
        return value == null ? "" : value;
    }

    private static Object call(Object target, String name) throws ReflectiveOperationException {
        Method method = target.getClass().getMethod(name);
        return method.invoke(target);
    }
}
