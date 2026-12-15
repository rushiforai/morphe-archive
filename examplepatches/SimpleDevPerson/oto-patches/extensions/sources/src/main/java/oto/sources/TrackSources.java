package oto.sources;

import android.app.Dialog;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Rect;
import android.graphics.Outline;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.widget.EditText;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.json.JSONException;
import oto.settings.OtoDialogs;

public final class TrackSources {
    private static final int ART_PAGER = 0x7f0a008b;
    private static final int ART_IMAGE = 0x7f0a0339;
    private static final int PLAYER_BACKDROP = 0x7f0a00d7;
    private static final int EDITORIAL_BACKDROP = 0x7f0a00eb;
    private static final int PLAYER_CONTENT = 0x7f0a02c0;
    static final String ENDPOINT = "canvas_endpoint";
    private static final String PROVIDER = "canvas_provider";
    private static final String BACKGROUND = "canvas_player_background";
    private static final String CONTRAST = "canvas_controls_gradient";
    private static final long TRACK_TRANSITION_MS = 260;
    static final int LOCAL = 0;
    static final int AURA = 1;
    static final int CUSTOM = 2;
    static final int SPOTIFY = 3;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService LOOKUP = Executors.newSingleThreadExecutor();
    private static final Set<Panel> PANELS = new HashSet<>();
    private static volatile boolean spotifyTokenRejected;
    private static SourceCatalog.Track active;
    private static boolean canvasEnabled;
    private static long activeId = -1;
    private static boolean playing;

    private TrackSources() {}

    public static void onEvent(Service service, String reason) {
        if (!"com.piyush.music.metachanged".equals(reason) && !"com.piyush.music.playstatechanged".equals(reason)) return;
        try {
            Object song = call(service, "a\u030b");
            SourceCatalog.Track track = readTrack(song);
            boolean isPlaying = (boolean) call(service, "a\u0314");
            long id = song == null ? -1 : (long) call(song, "getId");
            MAIN.post(() -> update(track, id, isPlaying));
        } catch (ReflectiveOperationException error) {
            android.util.Log.w("OtoSources", "Impossibile leggere il brano attivo", error);
        }
    }

    public static void onStop() { MAIN.post(() -> update(null, -1, false)); }

    public static void addSettings(LinearLayout page, Object fragment) {
        if (!"\u0585\u061a".equals(fragment.getClass().getName())) return;
        LayoutInflater inflater = LayoutInflater.from(page.getContext());
        LinearLayout group = settingsSection(page, "Canvas");
        settingsAction(inflater, group, "Configura Canvas", "Fonte video e clip del brano",
                view -> CanvasSettingsPage.open(view.getContext(), fragment));
        settingsToggle(inflater, group, "Canvas come sfondo", "Estende il video all’intera schermata In riproduzione",
                BACKGROUND, true);
        settingsToggle(inflater, group, "Gradiente scuro sotto i comandi",
                "Aumenta il contrasto della barra di avanzamento e dei pulsanti quando il Canvas è visibile", CONTRAST, false);
    }

    static LinearLayout settingsSection(LinearLayout page, String title) {
        Context context = page.getContext();
        LayoutInflater inflater = LayoutInflater.from(context);
        TextView heading = (TextView) inflater.inflate(0x7f0d00ab, page, false);
        heading.setText(title);
        heading.setAccessibilityHeading(true);
        page.addView(heading);
        LinearLayout group = new LinearLayout(context);
        group.setOrientation(LinearLayout.VERTICAL);
        group.setSaveFromParentEnabled(false);
        android.graphics.drawable.GradientDrawable surface = new android.graphics.drawable.GradientDrawable();
        surface.setCornerRadius(24 * context.getResources().getDisplayMetrics().density);
        android.content.res.TypedArray attributes = context.obtainStyledAttributes(new int[]{0x7f04017a});
        try {
            surface.setColor(attributes.getColor(0, 0));
        } finally {
            attributes.recycle();
        }
        group.setBackground(surface);
        group.setClipToOutline(true);
        int margin = context.getResources().getDimensionPixelSize(0x7f070047);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMarginStart(margin);
        params.setMarginEnd(margin);
        page.addView(group, params);
        return group;
    }

    private static void settingsToggle(LayoutInflater inflater, LinearLayout group, String title, String detail,
                                       String key, boolean defaultValue) {
        View row = inflater.inflate(0x7f0d00b2, group, false);
        ((TextView) row.findViewById(0x7f0a03c5)).setText(title);
        TextView summary = row.findViewById(0x7f0a03c2);
        summary.setText(detail);
        summary.setVisibility(View.VISIBLE);
        CompoundButton toggle = row.findViewById(0x7f0a03c3);
        SharedPreferences prefs = preferences(group.getContext());
        toggle.setContentDescription(title);
        toggle.setChecked(prefs.getBoolean(key, defaultValue));
        toggle.setOnCheckedChangeListener((button, checked) -> {
            prefs.edit().putBoolean(key, checked).apply();
            refreshPanels();
        });
        row.setOnClickListener(view -> toggle.toggle());
        group.addView(row);
    }

    static View settingsAction(LayoutInflater inflater, LinearLayout group, String title, String detail,
                                       View.OnClickListener click) {
        View row = inflater.inflate(0x7f0d00b3, group, false);
        ((TextView) row.findViewById(0x7f0a03c5)).setText(title);
        TextView summary = row.findViewById(0x7f0a03c2);
        summary.setText(detail);
        summary.setVisibility(View.VISIBLE);
        row.findViewById(0x7f0a03c7).setVisibility(View.GONE);
        if (click != null) {
            row.setFocusable(true);
            row.setOnClickListener(click);
        } else {
            row.findViewById(0x7f0a03c8).setVisibility(View.GONE);
        }
        group.addView(row);
        return row;
    }

    public static void installFromRoot(View root) {
        View pager = root.findViewById(ART_PAGER);
        if (pager instanceof ViewGroup && root instanceof ViewGroup) {
            install((ViewGroup) pager, (ViewGroup) root);
        }
    }

    public static void install(ViewGroup pager) {
        install(pager, null);
    }

    private static void install(ViewGroup pager, ViewGroup root) {
        if (pager.getId() != ART_PAGER || pager.getTag(ART_PAGER) instanceof Panel) return;
        Panel panel = new Panel(pager, root);
        pager.setTag(ART_PAGER, panel);
        pager.addOnAttachStateChangeListener(panel);
        if (pager.isAttachedToWindow()) panel.onViewAttachedToWindow(pager);
    }

    public static void bindCover(View cover, long songId) {
        cover.setTag(ART_PAGER, songId);
    }

    private static void update(SourceCatalog.Track track, long songId, boolean isPlaying) {
        boolean changed = !Objects.equals(active, track);
        active = track;
        activeId = songId;
        playing = isPlaying;
        refreshPanels();
        if (changed) CanvasSettingsPage.trackChanged();
    }

    static SourceCatalog.Track activeTrack() {
        if (active != null) return active;
        try {
            return readTrack(Class.forName("jި").getMethod("a\u0303").invoke(null));
        } catch (ReflectiveOperationException error) {
            android.util.Log.w("OtoSources", "Impossibile leggere il brano in coda", error);
            return null;
        }
    }

    private static SourceCatalog.Track readTrack(Object song) throws ReflectiveOperationException {
        return song == null ? null : new SourceCatalog.Track(
                string(song, "getTitle"), string(song, "getArtistName"), string(song, "getAlbumName"),
                string(song, "getPath"), (long) call(song, "getDuration"));
    }

    private static void refreshPanels() {
        for (Panel panel : PANELS) panel.refresh();
    }

    private static final class Panel implements View.OnAttachStateChangeListener, ViewTreeObserver.OnPreDrawListener {
        private final ViewGroup pager;
        private final ViewGroup playerRoot;
        private final Rect visibleBounds = new Rect();
        private final Rect coverBounds = new Rect();
        private final Outline coverOutline = new Outline();
        private ViewTreeObserver tree;
        private boolean visible;
        private CanvasVideo video;
        private View poster;
        private FrameLayout canvasLayer;
        private FrameLayout backgroundLayer;
        private CanvasVideo outgoingVideo;
        private FrameLayout outgoingBackground;
        private View contrastLayer;
        private ImageButton canvasButton;
        private SourceCatalog.Track requested;
        private String endpoint;
        private int provider;
        private String source = "";
        private String playable = "";
        private boolean downloading;
        private boolean backgroundMode;
        private boolean contrastEnabled;
        private int requestId;
        private Future<?> lookup;

        Panel(ViewGroup pager, ViewGroup root) {
            this.pager = pager;
            this.playerRoot = root == null ? findPlayerRoot(pager) : root;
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
            View viewport = backgroundMode ? playerRoot : pager;
            boolean shown = viewport.isShown() && viewport.getAlpha() > 0f && viewport.getWindowVisibility() == View.VISIBLE
                    && viewport.getGlobalVisibleRect(visibleBounds);
            if (shown != visible) {
                visible = shown;
                refresh();
            }
            if (visible) renderCover();
            return true;
        }

        void refresh() {
            SharedPreferences prefs = preferences(pager.getContext());
            backgroundMode = playerRoot != null && prefs.getBoolean(BACKGROUND, true);
            contrastEnabled = playerRoot != null && prefs.getBoolean(CONTRAST, false);
            SourceCatalog.Track track = visible ? active : null;
            int mode = provider(prefs);
            String address = mode == AURA ? SourceCatalog.AURA_CANVAS : mode == CUSTOM ? prefs.getString(ENDPOINT, "") : "";
            boolean changedTrack = !Objects.equals(track, requested);
            if (!visible || !backgroundMode) removeOutgoingBackground();
            if (changedTrack || mode != provider || !address.equals(endpoint)) {
                if (changedTrack && track != null && canvasEnabled && backgroundMode && backgroundLayer != null) {
                    fadeBackgroundForNextTrack();
                }
                if (lookup != null) lookup.cancel(true);
                requested = track;
                provider = mode;
                endpoint = address;
                source = "";
                playable = "";
                downloading = false;
                int id = ++requestId;
                if (track != null) {
                    Context context = pager.getContext().getApplicationContext();
                    lookup = LOOKUP.submit(() -> {
                        String clip = resolveVideo(context, track, address, mode);
                        MAIN.post(() -> {
                            if (id != requestId) return;
                            source = clip;
                            if (!clip.startsWith("https://")) playable = clip;
                            refresh();
                        });
                    });
                }
            }
            if (canvasEnabled && !source.isEmpty() && playable.isEmpty() && !downloading) download();
            renderCover();
        }

        private void download() {
            downloading = true;
            int id = requestId;
            String url = source;
            Context context = pager.getContext().getApplicationContext();
            lookup = LOOKUP.submit(() -> {
                String result = "";
                try {
                    result = CanvasFiles.download(context, url);
                } catch (IOException ignored) {
                    // This track keeps its cover when the clip cannot be opened.
                }
                String path = result;
                MAIN.post(() -> {
                    if (id != requestId) return;
                    downloading = false;
                    playable = path;
                    if (path.isEmpty()) source = "";
                    renderCover();
                });
            });
        }

        private void removeVideo() {
            if (video != null) {
                video.release();
                if (video.getParent() instanceof ViewGroup) ((ViewGroup) video.getParent()).removeView(video);
                video = null;
            }
            if (backgroundLayer != null) {
                playerRoot.removeView(backgroundLayer);
                backgroundLayer = null;
            }
        }

        private void fadeBackgroundForNextTrack() {
            removeOutgoingBackground();
            CanvasVideo previous = video;
            outgoingVideo = previous;
            outgoingBackground = backgroundLayer;
            video = null;
            backgroundLayer = null;
            previous.fadeOut(TRACK_TRANSITION_MS, () -> {
                if (outgoingVideo == previous) removeOutgoingBackground();
            });
        }

        private void removeOutgoingBackground() {
            if (outgoingBackground == null) return;
            outgoingVideo.release();
            playerRoot.removeView(outgoingBackground);
            outgoingVideo = null;
            outgoingBackground = null;
        }

        private void renderCover() {
            final View cover = visible && !source.isEmpty() ? findCover() : null;
            boolean show = cover != null && getCoverBounds(cover);
            if (!show || poster != cover) {
                if (backgroundLayer == null) removeVideo();
                if (canvasLayer != null) {
                    ((FrameLayout) canvasLayer.getParent()).removeView(canvasLayer);
                    canvasLayer = null;
                }
                canvasButton = null;
                poster = null;
            }
            if (show) renderButton(cover);
            if (!visible || playable.isEmpty()
                    || (video != null && (!video.source().equals(playable) || (backgroundLayer != null) != backgroundMode))) {
                removeVideo();
            }
            if (visible && canvasEnabled && !playable.isEmpty() && (backgroundMode || show)) showVideo();
            else if (video != null) {
                CanvasVideo previous = video;
                previous.fadeOut(() -> {
                    if (video == previous && !canvasEnabled) removeVideo();
                });
            }
            updateContrast();
        }

        private void renderButton(View cover) {
            if (canvasLayer == null) {
                poster = cover;
                canvasLayer = new FrameLayout(cover.getContext());
                canvasLayer.setElevation(cover.getElevation());
                canvasLayer.setOutlineAmbientShadowColor(0);
                canvasLayer.setOutlineSpotShadowColor(0);
                canvasLayer.setOutlineProvider(new ViewOutlineProvider() {
                    @Override public void getOutline(View view, Outline outline) {
                        ViewOutlineProvider original = cover.getOutlineProvider();
                        if (original != null) original.getOutline(cover, outline);
                        if (outline.canClip() && !outline.isEmpty()) outline.offset(-coverBounds.left, -coverBounds.top);
                        else outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(),
                                16 * view.getResources().getDisplayMetrics().density);
                    }
                });
                canvasLayer.setClipToOutline(true);
                FrameLayout page = (FrameLayout) cover.getParent();
                page.addView(canvasLayer, page.indexOfChild(cover) + 1, canvasLayout(cover));
                addButton();
            } else {
                FrameLayout.LayoutParams layout = (FrameLayout.LayoutParams) canvasLayer.getLayoutParams();
                if (layout.width != coverBounds.width() || layout.height != coverBounds.height()
                        || layout.leftMargin != cover.getLeft() + coverBounds.left
                        || layout.topMargin != cover.getTop() + coverBounds.top) {
                    canvasLayer.setLayoutParams(canvasLayout(cover));
                    canvasLayer.invalidateOutline();
                }
            }
            canvasLayer.setAlpha(cover.getAlpha());
            int endPadding = Math.max(dp(13), (int) Math.ceil(coverOutline.getRadius() * .75f));
            if (canvasButton.getPaddingRight() != endPadding) {
                canvasButton.setPadding(dp(10), dp(16), endPadding, dp(2));
            }
            if (canvasButton.getContentDescription() == null || canvasButton.isSelected() != canvasEnabled) {
                canvasButton.setSelected(canvasEnabled);
                canvasButton.setContentDescription(canvasEnabled ? "Disattiva Canvas" : "Attiva Canvas");
            }
        }

        private void showVideo() {
            if (video == null) {
                int id = requestId;
                video = new CanvasVideo(pager.getContext(), playable, () -> MAIN.post(() -> {
                    if (id != requestId) return;
                    playable = "";
                    source = "";
                    renderCover();
                }));
                if (backgroundMode) showAsBackground();
                else canvasLayer.addView(video, 0, new FrameLayout.LayoutParams(-1, -1));
            }
            video.show();
            video.setPlaying(playing);
        }

        private void showAsBackground() {
            Context context = playerRoot.getContext();
            backgroundLayer = new FrameLayout(context);
            video.fadeTogether(backgroundLayer);
            backgroundLayer.addView(video, new FrameLayout.LayoutParams(-1, -1));
            View scrim = new View(context);
            scrim.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{0x24000000, 0x50000000, 0xB0000000}));
            backgroundLayer.addView(scrim, new FrameLayout.LayoutParams(-1, -1));
            playerRoot.addView(backgroundLayer, backgroundIndex(), new ViewGroup.LayoutParams(-1, -1));
        }

        private int backgroundIndex() {
            View backdrop = playerRoot.findViewById(PLAYER_BACKDROP);
            if (backdrop == null) backdrop = playerRoot.findViewById(EDITORIAL_BACKDROP);
            return playerRoot.indexOfChild(backdrop) + 1;
        }

        private void updateContrast() {
            if (!visible || !contrastEnabled || (video == null && outgoingBackground == null)) {
                if (contrastLayer != null) {
                    playerRoot.removeView(contrastLayer);
                    contrastLayer = null;
                }
                return;
            }
            if (contrastLayer == null) {
                contrastLayer = new View(playerRoot.getContext());
                contrastLayer.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                GradientDrawable gradient = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                        new int[]{Color.TRANSPARENT, 0x90000000, 0xD0000000});
                contrastLayer.setBackground(new InsetDrawable(gradient, 0f, .50f, 0f, 0f));
                int index = backgroundLayer == null ? backgroundIndex() : playerRoot.indexOfChild(backgroundLayer) + 1;
                if (outgoingBackground != null) index = Math.max(index, playerRoot.indexOfChild(outgoingBackground) + 1);
                playerRoot.addView(contrastLayer, index, new ViewGroup.LayoutParams(-1, -1));
            }
            View current = backgroundLayer == null ? video : backgroundLayer;
            float opacity = current == null ? 0f : current.getAlpha();
            if (outgoingBackground != null) opacity = Math.max(opacity, outgoingBackground.getAlpha());
            contrastLayer.setAlpha(opacity);
        }

        private void addButton() {
            int[][] states = {{android.R.attr.state_selected}, {}};
            GradientDrawable shape = new GradientDrawable();
            float radius = dp(10);
            shape.setCornerRadii(new float[]{radius, radius, 0, 0, 0, 0, 0, 0});
            shape.setColor(new ColorStateList(states, new int[]{0xBCEEF0F4, 0xB017191E}));
            Context context = pager.getContext();
            canvasButton = new ImageButton(context);
            String resourcesPackage = context.getResources().getResourcePackageName(ART_PAGER);
            int film = context.getResources().getIdentifier("oto_canvas_film", "drawable", resourcesPackage);
            if (film != 0) canvasButton.setImageResource(film);
            canvasButton.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            canvasButton.setImageTintList(new ColorStateList(states, new int[]{0xFF17191E, Color.WHITE}));
            canvasButton.setMinimumWidth(dp(42));
            canvasButton.setFocusable(true);
            RippleDrawable ripple = new RippleDrawable(ColorStateList.valueOf(0x44888888), shape, null);
            canvasButton.setBackground(new InsetDrawable(ripple, 0, dp(16), 0, 0));
            canvasButton.setOnClickListener(view -> {
                if (poster == null || !Long.valueOf(activeId).equals(poster.getTag(ART_PAGER))) return;
                canvasEnabled = !canvasEnabled;
                refreshPanels();
            });
            canvasLayer.addView(canvasButton, new FrameLayout.LayoutParams(-2, dp(44), Gravity.BOTTOM | Gravity.RIGHT));
        }

        private int dp(int value) {
            return Math.round(value * pager.getResources().getDisplayMetrics().density);
        }

        private static ViewGroup findPlayerRoot(ViewGroup pager) {
            ViewGroup content = null;
            for (android.view.ViewParent parent = pager.getParent(); parent instanceof ViewGroup; parent = parent.getParent()) {
                ViewGroup group = (ViewGroup) parent;
                View backdrop = group.findViewById(PLAYER_BACKDROP);
                if (backdrop != null && backdrop.getParent() == group) return group;
                if (group.getId() == PLAYER_CONTENT) content = group;
                else if (content != null) break;
            }
            return content;
        }

        private View findCover() {
            if (!(pager.getChildAt(0) instanceof ViewGroup)) return null;
            ViewGroup pages = (ViewGroup) pager.getChildAt(0);
            View selected = null;
            float distance = Float.MAX_VALUE;
            for (int i = 0; i < pages.getChildCount(); i++) {
                View page = pages.getChildAt(i);
                View cover = page.findViewById(ART_IMAGE);
                if (cover == null || !(cover.getParent() instanceof FrameLayout)
                        || !Long.valueOf(activeId).equals(cover.getTag(ART_PAGER))
                        || !cover.isShown() || cover.getAlpha() == 0f) continue;
                float delta = Math.abs(page.getX() + (page.getWidth() - pages.getWidth()) / 2f);
                if (delta < distance) {
                    distance = delta;
                    selected = cover;
                }
            }
            return selected;
        }

        private boolean getCoverBounds(View cover) {
            coverOutline.setEmpty();
            ViewOutlineProvider outlineProvider = cover.getOutlineProvider();
            if (outlineProvider != null) outlineProvider.getOutline(cover, coverOutline);
            if (!coverOutline.getRect(coverBounds)) {
                coverBounds.set(cover.getPaddingLeft(), cover.getPaddingTop(),
                        cover.getWidth() - cover.getPaddingRight(), cover.getHeight() - cover.getPaddingBottom());
            }
            return !coverBounds.isEmpty();
        }

        private FrameLayout.LayoutParams canvasLayout(View cover) {
            FrameLayout.LayoutParams layout = new FrameLayout.LayoutParams(coverBounds.width(), coverBounds.height(),
                    Gravity.TOP | Gravity.LEFT);
            layout.leftMargin = cover.getLeft() + coverBounds.left;
            layout.topMargin = cover.getTop() + coverBounds.top;
            return layout;
        }

        void reload() {
            endpoint = null;
            refresh();
        }
    }

    private static String resolveVideo(Context context, SourceCatalog.Track track, String endpoint, int mode) {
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
        if (mode == SPOTIFY) return resolveSpotifyVideo(context, track);
        if (endpoint.isEmpty()) return "";
        try {
            String spotify = spotifyOverride(context, track);
            if (spotify.isEmpty() && mode == AURA) {
                String video = SourceCatalog.searchAuraCanvas(track);
                if (!video.isEmpty()) return video;
            }
            if (spotify.isEmpty()) spotify = SourceCatalog.resolveSpotify(track);
            return SourceCatalog.canvas(endpoint, spotify);
        } catch (IOException | JSONException error) {
            if (!Thread.currentThread().isInterrupted()) {
                android.util.Log.w("OtoSources", "Canvas non disponibile: " + error.getClass().getSimpleName());
            }
            return "";
        }
    }

    private static String resolveSpotifyVideo(Context context, SourceCatalog.Track track) {
        if (spotifyTokenRejected) return "";
        try {
            SpotifyCredentials credentials = SpotifyCredentials.load(context);
            return credentials == null ? "" : SpotifyCanvas.find(credentials, track, spotifyOverride(context, track));
        } catch (SpotifyCanvas.TokenRejected error) {
            MAIN.post(() -> {
                spotifyTokenRejected = true;
                CanvasSettingsPage.trackChanged();
            });
        } catch (Exception error) {
            if (!Thread.currentThread().isInterrupted()) {
                android.util.Log.w("OtoSources", "Canvas Spotify non disponibile: " + error.getClass().getSimpleName());
            }
        }
        return "";
    }

    static String spotifyTokenStatus(Context context) {
        if (spotifyTokenRejected) return "Spotify ha rifiutato i token. Inseriscili di nuovo.";
        return SpotifyCredentials.configured(context) ? "Token salvati sul dispositivo." : "Aggiungi i token del Web Player.";
    }

    static void editSpotifyTokens(Context context) {
        LinearLayout form = OtoDialogs.form(context);
        int password = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        EditText access = OtoDialogs.inputField(form, password);
        access.setHint("Access token Spotify");
        access.setSaveEnabled(false);
        EditText client = OtoDialogs.inputField(form, password);
        client.setHint("Client token Spotify");
        client.setSaveEnabled(false);
        Dialog dialog = OtoDialogs.show(context, "Token Spotify",
                "Inserisci i token del Web Player Spotify. Quando scadono, puoi sostituirli qui.",
                form, context.getString(android.R.string.cancel),
                SpotifyCredentials.configured(context) ? "Rimuovi" : null, "Salva");
        View remove = dialog.findViewById(android.R.id.button3);
        if (remove != null) remove.setOnClickListener(view -> {
            SpotifyCredentials.clear(context);
            spotifyTokenRejected = false;
            for (Panel panel : PANELS) panel.reload();
            dialog.dismiss();
        });
        View save = dialog.findViewById(android.R.id.button1);
        save.setOnClickListener(view -> {
            String bearer = access.getText().toString().trim();
            if (bearer.regionMatches(true, 0, "Bearer ", 0, 7)) bearer = bearer.substring(7).trim();
            String clientToken = client.getText().toString().trim();
            if (!bearer.matches("[A-Za-z0-9._~+/-]+=*")) {
                access.setError("Inserisci un access token valido.");
                return;
            }
            if (!clientToken.matches("[A-Za-z0-9._~+/-]+=*")) {
                client.setError("Inserisci un client token valido.");
                return;
            }
            SpotifyCredentials credentials = new SpotifyCredentials(bearer, clientToken);
            save.setEnabled(false);
            Context application = context.getApplicationContext();
            LOOKUP.execute(() -> {
                try {
                    credentials.save(application);
                    MAIN.post(() -> {
                        spotifyTokenRejected = false;
                        preferences(application).edit().putInt(PROVIDER, SPOTIFY).apply();
                        for (Panel panel : PANELS) panel.reload();
                        CanvasSettingsPage.trackChanged();
                        dialog.dismiss();
                    });
                } catch (Exception error) {
                    MAIN.post(() -> {
                        if (!dialog.isShowing()) return;
                        save.setEnabled(true);
                        client.setError("Impossibile salvare i token Spotify.");
                    });
                }
            });
        });
    }

    static void importVideo(Context context, SourceCatalog.Track track) {
        context.startActivity(new Intent(context, CanvasPicker.class).putExtra(CanvasPicker.TRACK, key(track)));
    }

    static boolean hasClip(Context context, SourceCatalog.Track track) {
        return preferences(context).contains("video_" + key(track));
    }

    static void removeClip(Context context, SourceCatalog.Track track) {
        saveVideo(context, key(track), null);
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

    static void editSpotify(Context context, SourceCatalog.Track track) {
        LinearLayout form = OtoDialogs.form(context);
        EditText input = urlInput(form, "Link o URI Spotify", spotifyOverride(context, track));
        Dialog dialog = OtoDialogs.show(context, "Link del brano su Spotify", null, form,
                context.getString(android.R.string.cancel), null, "Salva");
        dialog.findViewById(android.R.id.button1).setOnClickListener(view -> {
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

    static int provider(SharedPreferences prefs) {
        int previous = prefs.getString(ENDPOINT, "").isEmpty() ? AURA : CUSTOM;
        return prefs.getInt(PROVIDER, previous);
    }

    static void editProvider(Context context) {
        SharedPreferences prefs = preferences(context);
        LinearLayout form = OtoDialogs.form(context);
        EditText input = urlInput(form, "https://…/api/canvas", prefs.getString(ENDPOINT, ""));
        Dialog dialog = OtoDialogs.show(context, "Indirizzo del provider", "Al provider viene inviato l’ID Spotify del brano.",
                form, context.getString(android.R.string.cancel), null, "Salva");
        dialog.findViewById(android.R.id.button1).setOnClickListener(view -> {
            String endpoint = input.getText().toString().trim();
            URI uri = CatalogLinks.https(endpoint);
            if (!endpoint.isEmpty() && (uri == null || uri.getRawQuery() != null || uri.getRawFragment() != null)) {
                input.setError("Inserisci un indirizzo HTTPS senza query o frammento");
                return;
            }
            setProvider(prefs.edit().putString(ENDPOINT, endpoint), CUSTOM);
            dialog.dismiss();
        });
    }

    static void setProvider(SharedPreferences.Editor editor, int provider) {
        editor.putInt(PROVIDER, provider).apply();
        refreshPanels();
    }

    private static EditText urlInput(LinearLayout form, String hint, String value) {
        EditText input = OtoDialogs.inputField(form, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        input.setHint(hint);
        input.setText(value);
        return input;
    }

    static String spotifyOverride(Context context, SourceCatalog.Track track) {
        return preferences(context).getString("spotify_" + key(track), "");
    }

    private static String key(SourceCatalog.Track track) {
        String identity = track.path.isEmpty() ? track.query() + "\n" + track.length : track.path;
        return UUID.nameUUIDFromBytes(identity.getBytes(StandardCharsets.UTF_8)).toString();
    }

    static SharedPreferences preferences(Context context) {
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
