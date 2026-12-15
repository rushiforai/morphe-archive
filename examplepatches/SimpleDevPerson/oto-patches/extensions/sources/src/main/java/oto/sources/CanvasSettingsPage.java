package oto.sources;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public final class CanvasSettingsPage {
    private static final String PAGE = "oto_canvas_settings";
    private static final String TITLE = "Configura Canvas";
    private static final Set<Page> VISIBLE = new HashSet<>();

    private CanvasSettingsPage() {}

    static void open(Context context, Object fragment) {
        try {
            Class<?> type = fragment.getClass();
            ClassLoader loader = type.getClassLoader();
            Object parent = type.getMethod("requireParentFragment").invoke(fragment);
            Bundle args = (Bundle) parent.getClass().getMethod("requireArguments").invoke(parent);
            Object feature = args.getSerializable("subSetting");
            Class<?> directionType = Class.forName("і⃪", false, loader);
            Object direction = directionType.getConstructor(feature.getClass()).newInstance(feature);
            directionType.getMethod("a\u0304", String.class).invoke(direction, PAGE);
            Object activity = type.getMethod("requireActivity").invoke(fragment);
            Object navigator = activity.getClass().getMethod("a\u0328").invoke(activity);
            Object controller = navigator.getClass().getField("a\u0302").get(navigator);
            Method animations = Class.forName("iͣ", false, loader).getMethod("a\u0319");
            Class<?> directionInterface = Class.forName("jⷾ", false, loader);
            controller.getClass().getMethod("a\u030c", directionInterface, animations.getReturnType())
                    .invoke(controller, direction, animations.invoke(null));
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w("OtoSources", "Impossibile aprire Configura Canvas", error);
            Toast.makeText(context, "Impossibile aprire Configura Canvas", Toast.LENGTH_SHORT).show();
        }
    }

    public static boolean show(LinearLayout content, Bundle args) {
        if (args == null || !PAGE.equals(args.getString("highlightKey"))) return false;
        Context context = content.getContext();
        View header = LayoutInflater.from(context).inflate(0x7f0d00aa, content, false);
        TextView title = header.findViewById(0x7f0a0227);
        title.setText(TITLE);
        title.setAccessibilityHeading(true);
        header.findViewById(0x7f0a0226).setVisibility(View.GONE);
        content.addView(header);

        LinearLayout controls = new LinearLayout(context);
        controls.setOrientation(LinearLayout.VERTICAL);
        controls.setSaveFromParentEnabled(false);
        Page page = new Page(controls);
        controls.addOnAttachStateChangeListener(page);
        content.addView(controls, new LinearLayout.LayoutParams(-1, -2));
        if (!controls.isAttachedToWindow()) page.render();
        return true;
    }

    static void trackChanged() {
        for (Page page : new ArrayList<>(VISIBLE)) page.render();
    }

    private static final class Page implements View.OnAttachStateChangeListener, SharedPreferences.OnSharedPreferenceChangeListener {
        private final LinearLayout controls;
        private final Context context;
        private final LayoutInflater inflater;
        private final SharedPreferences prefs;

        Page(LinearLayout controls) {
            this.controls = controls;
            context = controls.getContext();
            inflater = LayoutInflater.from(context);
            prefs = TrackSources.preferences(context);
        }

        @Override public void onViewAttachedToWindow(View view) {
            VISIBLE.add(this);
            prefs.registerOnSharedPreferenceChangeListener(this);
            render();
        }

        @Override public void onViewDetachedFromWindow(View view) {
            prefs.unregisterOnSharedPreferenceChangeListener(this);
            VISIBLE.remove(this);
        }

        @Override public void onSharedPreferenceChanged(SharedPreferences preferences, String key) {
            render();
        }

        void render() {
            controls.removeAllViews();
            LinearLayout providers = TrackSources.settingsSection(controls, "Fonte dei Canvas");
            int current = TrackSources.provider(prefs);
            provider(providers, "Aura Music", "Cerca online usando titolo, artista, album e durata.",
                    current, TrackSources.AURA);
            provider(providers, "Spotify", "Cerca direttamente su Spotify. Richiede i token del Web Player.",
                    current, TrackSources.SPOTIFY);
            provider(providers, "Solo clip locali", "Usa i video associati ai brani o salvati accanto ai file audio.",
                    current, TrackSources.LOCAL);
            provider(providers, "Provider HTTPS personalizzato", "Usa un server Canvas a tua scelta.", current, TrackSources.CUSTOM);
            if (current == TrackSources.SPOTIFY) {
                TrackSources.settingsAction(inflater, providers, "Configura token Spotify",
                        TrackSources.spotifyTokenStatus(context), view -> TrackSources.editSpotifyTokens(context));
            } else if (current == TrackSources.CUSTOM) {
                String endpoint = prefs.getString(TrackSources.ENDPOINT, "");
                TrackSources.settingsAction(inflater, providers, "Indirizzo del provider",
                        endpoint.isEmpty() ? "Aggiungi un indirizzo HTTPS per usare questa fonte." : endpoint,
                        view -> TrackSources.editProvider(context));
            }

            LinearLayout clips = TrackSources.settingsSection(controls, "Clip del brano");
            SourceCatalog.Track track = TrackSources.activeTrack();
            if (track == null) {
                TrackSources.settingsAction(inflater, clips, "Nessun brano in riproduzione",
                        "Avvia un brano per associargli una clip.", null).setFocusable(false);
                return;
            }
            boolean imported = TrackSources.hasClip(context, track);
            String detail = track.artist.isEmpty() ? track.title : track.title + " · " + track.artist;
            TrackSources.settingsAction(inflater, clips, imported ? "Sostituisci clip" : "Scegli clip",
                    detail, view -> TrackSources.importVideo(context, track));
            if (imported) {
                TrackSources.settingsAction(inflater, clips, "Rimuovi clip associata",
                        "Oto tornerà a cercare il Canvas nella fonte selezionata.", view -> TrackSources.removeClip(context, track));
            }
            String link = TrackSources.spotifyOverride(context, track);
            TrackSources.settingsAction(inflater, clips, "Link Spotify del brano",
                    link.isEmpty() ? "Usa una versione precisa del brano per cercare il Canvas." : link,
                    view -> TrackSources.editSpotify(context, track));
        }

        private void provider(LinearLayout group, String title, String detail, int current, int choice) {
            LinearLayout row = (LinearLayout) inflater.inflate(0x7f0d00b2, group, false);
            ((TextView) row.findViewById(0x7f0a03c5)).setText(title);
            TextView summary = row.findViewById(0x7f0a03c2);
            summary.setText(detail);
            summary.setVisibility(View.VISIBLE);
            row.removeView(row.findViewById(0x7f0a03c3));

            boolean checked = choice == current;
            RadioButton radio = new RadioButton(context);
            radio.setBackground(null);
            radio.setClickable(false);
            radio.setFocusable(false);
            radio.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            TypedArray colors = context.obtainStyledAttributes(new int[]{android.R.attr.colorAccent});
            try {
                int normal = summary.getCurrentTextColor();
                radio.setButtonTintList(new ColorStateList(new int[][]{{android.R.attr.state_checked}, {}},
                        new int[]{colors.getColor(0, normal), normal}));
            } finally {
                colors.recycle();
            }
            radio.setChecked(checked);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
            params.setMarginEnd(Math.round(12 * context.getResources().getDisplayMetrics().density));
            row.addView(radio, 0, params);

            row.setFocusable(true);
            row.setContentDescription(title + ". " + detail);
            row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
                @Override public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    info.setClassName(RadioButton.class.getName());
                    info.setCheckable(true);
                    info.setChecked(checked);
                }
            });
            row.setOnClickListener(view -> {
                if (choice == TrackSources.SPOTIFY && !SpotifyCredentials.configured(context)) {
                    TrackSources.editSpotifyTokens(context);
                } else if (!checked) TrackSources.setProvider(prefs.edit(), choice);
            });
            group.addView(row);
        }
    }
}
