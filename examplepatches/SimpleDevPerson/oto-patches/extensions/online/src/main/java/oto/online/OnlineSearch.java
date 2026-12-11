package oto.online;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Toast;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class OnlineSearch {
    private static final String PROVIDER = "oto.online.YouTubeAudioProvider";
    private static final String SUFFIX = ".oto.online.audio";
    private static final int ALL = 0x7f0a0172;
    private static final int SONGS = 0x7f0a017a;
    private static final int EMPTY_TITLE = 0x7f0a023d;
    private static final int INPUT = 0x7f0a04a0;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService SEARCH = Executors.newSingleThreadExecutor();
    private static final WeakHashMap<Object, Search> SESSIONS = new WeakHashMap<>();
    private static volatile Context context;

    private OnlineSearch() {}

    public static void install(Object fragment, View root) {
        try {
            Object adapter = fragment.getClass().getField("a\u030e").get(fragment);
            Object delegate = adapter.getClass().getField("a\u030f").get(adapter);
            Object differ = delegate.getClass().getMethod("getValue").invoke(delegate);
            String authority = authority(root.getContext());
            if (authority == null) return;
            context = root.getContext().getApplicationContext();
            Search session = new Search(root, differ, authority);
            root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View view) {
                    SESSIONS.put(differ, session);
                    view.post(session::listen);
                }

                @Override public void onViewDetachedFromWindow(View view) {
                    SESSIONS.remove(differ);
                    session.close();
                }
            });
            if (root.isAttachedToWindow()) {
                SESSIONS.put(differ, session);
                root.post(session::listen);
            }
        } catch (ReflectiveOperationException error) {
            android.util.Log.w("OtoOnline", "Impossibile collegare i risultati YouTube Music", error);
        }
    }

    public static List<?> decorate(Object differ, List<?> local) {
        Search search = SESSIONS.get(differ);
        if (search == null) return local;
        search.local = local;
        if (search.online.isEmpty() || !search.showsSongs()) return local;
        ArrayList<Object> merged = new ArrayList<>();
        if (local != null) merged.addAll(local);
        merged.addAll(search.online);
        MAIN.post(search::hideEmptyState);
        return merged;
    }

    public static String header(Resources resources, int id) {
        return id == 0 ? "YouTube Music" : resources.getString(id);
    }

    public static Uri streamUri(String path) {
        if (path == null || !path.startsWith("content://")) return null;
        Uri uri = Uri.parse(path);
        String authority = uri.getAuthority();
        return authority != null && authority.endsWith(SUFFIX) && videoId(uri) != null ? uri : null;
    }

    public static void play(List<?> songs, int index, boolean start, int flags) {
        try {
            if (index < 0 || index >= songs.size()) return;
            Class<?> type = songs.get(index).getClass();
            java.lang.reflect.Method path = type.getMethod("getPath");
            Uri selected = streamUri((String) path.invoke(songs.get(index)));
            List<Object> section = new ArrayList<>();
            int position = 0;
            for (int i = 0; i < songs.size(); i++) {
                Object song = songs.get(i);
                Uri uri = streamUri((String) path.invoke(song));
                if ((selected == null) != (uri == null)) continue;
                if (i == index) position = section.size();
                section.add(song);
                if (uri != null) YouTubeAudioProvider.allow(videoId(uri));
            }
            if (selected != null && position + 1 < section.size()) {
                Uri next = streamUri((String) path.invoke(section.get(position + 1)));
                if (next != null) YouTubeAudioProvider.warm(next);
            }
            Class.forName("jި").getMethod("a\u030e", List.class, int.class, boolean.class, int.class)
                    .invoke(null, section, position, start, flags);
        } catch (ReflectiveOperationException error) {
            Context app = context;
            if (app != null) Toast.makeText(app, "Impossibile avviare il brano", Toast.LENGTH_SHORT).show();
        }
    }

    static String videoId(Uri uri) {
        List<String> parts = uri.getPathSegments();
        if (parts.size() != 1) return null;
        String path = parts.get(0);
        if (path.endsWith(".m4a")) path = path.substring(0, path.length() - 4);
        return path.matches("[A-Za-z0-9_-]{11}") ? path : null;
    }

    private static String authority(Context context) {
        try {
            ProviderInfo[] providers = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), PackageManager.GET_PROVIDERS).providers;
            if (providers != null) for (ProviderInfo provider : providers) {
                if (PROVIDER.equals(provider.name)) return provider.authority;
            }
        } catch (PackageManager.NameNotFoundException ignored) {
            return null;
        }
        return null;
    }

    private static final class Search implements TextWatcher {
        final View root;
        final Object differ;
        final String authority;
        List<?> local;
        List<Object> online = Collections.emptyList();
        String query = "";
        Future<?> pending;
        Runnable debounce;
        EditText input;
        int generation;

        Search(View root, Object differ, String authority) {
            this.root = root;
            this.differ = differ;
            this.authority = authority;
        }

        @Override public void beforeTextChanged(CharSequence value, int a, int b, int c) {}
        @Override public void onTextChanged(CharSequence value, int a, int b, int c) {}

        void listen() {
            if (!root.isAttachedToWindow() || input != null) return;
            input = root.getRootView().findViewById(INPUT);
            if (input == null) return;
            input.addTextChangedListener(this);
            afterTextChanged(input.getText());
        }

        @Override public void afterTextChanged(Editable value) {
            String next = value.toString().trim();
            if (next.equals(query)) return;
            query = next;
            cancel();
            if (!online.isEmpty()) {
                online = Collections.emptyList();
                submit();
            }
            if (next.length() < 2 || next.length() > 180) return;
            int revision = generation;
            debounce = () -> pending = SEARCH.submit(() -> {
                try {
                    List<OnlineTrack> tracks = YouTubeMusic.search(next);
                    MAIN.post(() -> {
                        if (revision != generation || !root.isAttachedToWindow()) return;
                        online = modelRows(tracks, authority);
                        submit();
                    });
                } catch (Exception | LinkageError error) {
                    if (!Thread.currentThread().isInterrupted()) {
                        android.util.Log.d("OtoOnline", "Ricerca YouTube Music non disponibile: " + error.getClass().getSimpleName());
                    }
                }
            });
            MAIN.postDelayed(debounce, 500);
        }

        void close() {
            cancel();
            if (input != null) {
                input.removeTextChangedListener(this);
                input = null;
            }
            local = null;
            online = Collections.emptyList();
            query = "";
        }

        private void cancel() {
            generation++;
            if (debounce != null) MAIN.removeCallbacks(debounce);
            if (pending != null) pending.cancel(true);
        }

        boolean showsSongs() {
            CompoundButton all = root.findViewById(ALL);
            CompoundButton songs = root.findViewById(SONGS);
            return (all != null && all.isChecked()) || (songs != null && songs.isChecked());
        }

        void hideEmptyState() {
            View empty = root.findViewById(EMPTY_TITLE);
            if (empty == null || online.isEmpty() || !showsSongs()) return;
            while (empty.getParent() instanceof View && empty.getParent() != root) {
                empty = (View) empty.getParent();
            }
            if (empty.getParent() == root) empty.setVisibility(View.GONE);
        }

        private void submit() {
            try {
                differ.getClass().getMethod("a\u0302", List.class, Runnable.class).invoke(differ, local, null);
            } catch (ReflectiveOperationException error) {
                android.util.Log.w("OtoOnline", "Impossibile aggiornare la ricerca", error);
            }
        }
    }

    private static List<Object> modelRows(List<OnlineTrack> tracks, String authority) {
        if (tracks.isEmpty()) return Collections.emptyList();
        try {
            Class<?> audioType = Class.forName("com.piyush.music.models.AudioProperties");
            Constructor<?> audio = audioType.getConstructor(String.class, String.class, long.class,
                    String.class, String.class, String.class, String.class);
            Constructor<?> song = Class.forName("com.piyush.music.models.Song").getConstructor(
                    long.class, String.class, int.class, int.class, int.class, int.class, int.class, String.class,
                    long.class, long.class, String.class, String.class, long.class, String.class, String.class,
                    String.class, audioType, List.class, List.class, List.class, boolean.class, float.class,
                    float.class, boolean.class, String.class);
            List<Object> results = new ArrayList<>();
            for (OnlineTrack track : tracks) {
                String video = Uri.parse(track.youtubeUrl).getQueryParameter("v");
                if (video == null || !video.matches("[A-Za-z0-9_-]{11}")) continue;
                long id = OnlineTrack.stableId(video);
                String uri = new Uri.Builder().scheme("content").authority(authority).appendPath(video + ".m4a").build().toString();
                OnlineMetadata.remember(video, track);
                String duration = String.format(Locale.ROOT, "%d:%02d", track.seconds / 60, track.seconds % 60);
                Object properties = audio.newInstance("", "", track.seconds * 1000, duration, "", "M4A", "");
                results.add(song.newInstance(id, track.title, 0, 0, 0, 0, 0, uri, 0L, id,
                        "YouTube Music", track.artist, 0L, "", track.artist, "", properties,
                        Collections.singletonList(track.artist), Collections.singletonList(track.artist), Collections.emptyList(), false, 0f, 0f,
                        !track.artwork.isEmpty(), ""));
            }
            if (results.isEmpty()) return results;
            Constructor<?> header = Class.forName("com.piyush.music.models.SearchHeader")
                    .getConstructor(int.class, int.class, int.class, boolean.class);
            results.add(0, header.newInstance(0, 0, results.size(), true));
            return results;
        } catch (ReflectiveOperationException error) {
            android.util.Log.w("OtoOnline", "Impossibile creare i risultati della ricerca", error);
            return Collections.emptyList();
        }
    }

}
