package app.patchlab.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import app.patchlab.youtube.audio.AudioEngine;
import app.patchlab.youtube.downloads.DownloadManagerPanel;
import app.patchlab.youtube.downloads.DownloadsEngine;
import app.patchlab.youtube.diag.PatchLabDiagnostics;
import app.patchlab.youtube.dubbing.AiDubbingEngine;
import app.patchlab.youtube.dubbing.DeepgramVoiceCatalog;
import app.patchlab.youtube.dubbing.DubbingSecurity;
import app.patchlab.youtube.dubbing.GeminiDubDirector;
import app.patchlab.youtube.feed.SmartFeedEngine;
import app.patchlab.youtube.perf.PerformanceEngine;
import app.patchlab.youtube.player.AdvancedPlayerController;
import app.patchlab.youtube.ryd.RydEngine;

/**
 * Redesigned Native Android PatchLab Settings UI (Phase 4).
 *
 * Visual & functional fidelity to PatchLab_menu_21.49.124.html using 100% native Android views
 * (no WebView, no emojis as icons, no neon/glassmorphism):
 * - Roboto typography, #1D1D1D dark / #000000 AMOLED / #FFFFFF light surface
 * - Rounded #252930 section headers with #A8C7FA (or custom) accent
 * - Consistent vector iconography via PatchLabIcons
 * - Live accent-insensitive search bar across all 16 categories
 * - Shows only options belonging to installed patches
 * - Complete subdialogs + About PatchLab & Diagnostics screen
 */
public final class PatchLabMenu {

    private static final class Palette {
        final int bg;
        final int surface;
        final int sectionBg;
        final int searchBg;
        final int text;
        final int muted;
        final int accent;
        final int switchOn;
        final int switchOff;
        final int line;
        final int border;

        Palette(boolean light, boolean amoled, int customAccent) {
            if (light) {
                bg = 0xFFF2F2F2;
                surface = 0xFFFFFFFF;
                sectionBg = 0xFFE8F0FE;
                searchBg = 0xFFEEEEEE;
                text = 0xFF1F1F1F;
                muted = 0xFF5F6368;
                accent = (customAccent != 0xFFA8C7FA && customAccent != 0) ? customAccent : 0xFF1A73E8;
                switchOn = accent;
                switchOff = 0xFFBDBDBD;
                line = 0xFFE0E0E0;
                border = 0xFFDADCE0;
            } else if (amoled) {
                bg = 0xFF000000;
                surface = 0xFF000000;
                sectionBg = 0xFF14181F;
                searchBg = 0xFF141414;
                text = 0xFFF1F1F1;
                muted = 0xFFA8A8A8;
                accent = customAccent != 0 ? customAccent : 0xFFA8C7FA;
                switchOn = 0xFF3D7EE8;
                switchOff = 0xFF444444;
                line = 0xFF1E1E1E;
                border = 0xFF262626;
            } else {
                // Exact PatchLab_menu_21.49.124.html dark palette
                bg = 0xFF101010;
                surface = 0xFF1D1D1D;
                sectionBg = 0xFF252930;
                searchBg = 0xFF282828;
                text = 0xFFF1F1F1;
                muted = 0xFFB3B3B3;
                accent = customAccent != 0 ? customAccent : 0xFFA8C7FA;
                switchOn = 0xFF3D7EE8;
                switchOff = 0xFF555555;
                line = 0xFF343434;
                border = 0xFF333333;
            }
        }
    }

    private static final class SettingItem {
        final String patchId; // null = always visible; otherwise checked via PatchLabPrefs.isPatchInstalled
        final String icon;
        final String title;
        final String desc;
        final String prefKey;
        final boolean defaultVal;
        final boolean isAction;
        final Runnable onAction;
        final CompoundButton.OnCheckedChangeListener onToggleExtra;

        SettingItem(String patchId, String icon, String title, String desc,
                    String prefKey, boolean defaultVal,
                    CompoundButton.OnCheckedChangeListener onToggleExtra) {
            this.patchId = patchId;
            this.icon = icon;
            this.title = title;
            this.desc = desc;
            this.prefKey = prefKey;
            this.defaultVal = defaultVal;
            this.isAction = false;
            this.onAction = null;
            this.onToggleExtra = onToggleExtra;
        }

        SettingItem(String patchId, String icon, String title, String desc, Runnable onAction) {
            this.patchId = patchId;
            this.icon = icon;
            this.title = title;
            this.desc = desc;
            this.prefKey = null;
            this.defaultVal = false;
            this.isAction = true;
            this.onAction = onAction;
            this.onToggleExtra = null;
        }
    }

    private static final class SettingGroup {
        final String title;
        final String icon;
        final List<SettingItem> items = new ArrayList<SettingItem>();

        SettingGroup(String title, String icon) {
            this.title = title;
            this.icon = icon;
        }

        SettingGroup toggle(String patchId, String icon, String title, String desc, String key, boolean def) {
            items.add(new SettingItem(patchId, icon, title, desc, key, def, null));
            return this;
        }

        SettingGroup toggle(String patchId, String icon, String title, String desc, String key, boolean def,
                            CompoundButton.OnCheckedChangeListener extra) {
            items.add(new SettingItem(patchId, icon, title, desc, key, def, extra));
            return this;
        }

        SettingGroup action(String patchId, String icon, String title, String desc, Runnable act) {
            items.add(new SettingItem(patchId, icon, title, desc, act));
            return this;
        }
    }

    private PatchLabMenu() {}

    public static void show(final Context ctx) {
        if (ctx == null) return;
        PatchLabPrefs.init(ctx);
        PatchLabDiagnostics.install(ctx);

        final Palette pal = resolvePalette(ctx);
        final Dialog dialog = new Dialog(ctx);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout container = new LinearLayout(ctx);
        container.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(pal.surface);
        cardBg.setCornerRadius(dp(ctx, 20));
        cardBg.setStroke(dp(ctx, 1), pal.border);
        container.setBackground(cardBg);

        // ---- Header (matches PatchLab_menu_21.49.124.html) ----
        LinearLayout header = new LinearLayout(ctx);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(ctx, 22), dp(ctx, 20), dp(ctx, 22), dp(ctx, 12));

        TextView titleTv = new TextView(ctx);
        titleTv.setText("PatchLab");
        titleTv.setTextColor(pal.text);
        titleTv.setTextSize(24f);
        titleTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        titleTv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(titleTv);

        TextView verTv = new TextView(ctx);
        verTv.setText(PatchLabPrefs.getHostAppShortVersion(ctx) + " · v" + PatchLabPrefs.BUNDLE_VERSION);
        verTv.setTextColor(pal.muted);
        verTv.setTextSize(12f);
        header.addView(verTv);
        container.addView(header);

        // ---- Live Search Bar ----
        LinearLayout searchRow = new LinearLayout(ctx);
        searchRow.setOrientation(LinearLayout.HORIZONTAL);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);
        searchRow.setPadding(dp(ctx, 12), dp(ctx, 6), dp(ctx, 12), dp(ctx, 6));
        GradientDrawable searchBg = new GradientDrawable();
        searchBg.setColor(pal.searchBg);
        searchBg.setCornerRadius(dp(ctx, 10));
        searchRow.setBackground(searchBg);
        LinearLayout.LayoutParams srLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        srLp.setMargins(dp(ctx, 16), 0, dp(ctx, 16), dp(ctx, 6));
        searchRow.setLayoutParams(srLp);

        ImageView searchIc = new ImageView(ctx);
        searchIc.setImageDrawable(PatchLabIcons.create(ctx, "search", pal.muted, 19));
        LinearLayout.LayoutParams sicLp = new LinearLayout.LayoutParams(dp(ctx, 19), dp(ctx, 19));
        sicLp.rightMargin = dp(ctx, 9);
        searchRow.addView(searchIc, sicLp);

        final EditText searchBox = new EditText(ctx);
        searchBox.setHint(PatchLabPrefs.tr("Buscar en los ajustes"));
        searchBox.setHintTextColor(pal.muted);
        searchBox.setTextColor(pal.text);
        searchBox.setTextSize(14f);
        searchBox.setSingleLine(true);
        searchBox.setBackground(null);
        searchBox.setPadding(0, dp(ctx, 4), 0, dp(ctx, 4));
        searchBox.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        searchRow.addView(searchBox);
        container.addView(searchRow);

        // ---- Scrollable 16-Category List ----
        ScrollView scroll = new ScrollView(ctx);
        scroll.setVerticalScrollBarEnabled(true);
        final LinearLayout listHost = new LinearLayout(ctx);
        listHost.setOrientation(LinearLayout.VERTICAL);
        listHost.setPadding(dp(ctx, 14), 0, dp(ctx, 14), dp(ctx, 10));
        scroll.addView(listHost);
        LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        container.addView(scroll, scLp);

        // ---- Footer ----
        View divider = new View(ctx);
        divider.setBackgroundColor(pal.line);
        container.addView(divider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 1)));

        LinearLayout footer = new LinearLayout(ctx);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        footer.setPadding(dp(ctx, 18), dp(ctx, 10), dp(ctx, 18), dp(ctx, 12));

        TextView noteTv = new TextView(ctx);
        noteTv.setText(PatchLabPrefs.tr("Los cambios visuales pueden requerir reiniciar"));
        noteTv.setTextColor(pal.muted);
        noteTv.setTextSize(11.5f);
        noteTv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        footer.addView(noteTv);

        TextView closeBtn = new TextView(ctx);
        closeBtn.setText(PatchLabPrefs.tr("CERRAR"));
        closeBtn.setTextColor(pal.accent);
        closeBtn.setTextSize(14f);
        closeBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        closeBtn.setPadding(dp(ctx, 12), dp(ctx, 8), dp(ctx, 12), dp(ctx, 8));
        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        footer.addView(closeBtn);
        container.addView(footer);

        final Runnable[] refreshHolder = new Runnable[1];
        refreshHolder[0] = new Runnable() {
            @Override
            public void run() {
                List<SettingGroup> groups = build15Categories(ctx, dialog, refreshHolder[0]);
                renderGroups(ctx, listHost, groups, searchBox.getText().toString(), pal);
            }
        };

        searchBox.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                refreshHolder[0].run();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        refreshHolder[0].run();

        dialog.setContentView(container);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int screenW = ctx.getResources().getDisplayMetrics().widthPixels;
            int screenH = ctx.getResources().getDisplayMetrics().heightPixels;
            int dlgW = Math.min(screenW - dp(ctx, 24), dp(ctx, 520));
            int dlgH = (int) (screenH * 0.86f);
            dialog.getWindow().setLayout(dlgW, dlgH);
        }
        dialog.show();
    }

    private static String tr(String es, String en) {
        return PatchLabPrefs.tr(es, en);
    }

    private static List<SettingGroup> build15Categories(
            final Context ctx, final Dialog hostDialog, final Runnable refresh
    ) {
        List<SettingGroup> groups = new ArrayList<SettingGroup>();

        // 1. Apariencia y navegación
        groups.add(new SettingGroup(PatchLabPrefs.tr("Apariencia y navegación"), "palette")
                .action(null, "info", tr("Idioma / Language", "Language / Idioma"),
                        tr("Actual: ", "Current: ") + PatchLabPrefs.uiLanguageLabel(PatchLabPrefs.getUiLanguage()),
                        new Runnable() { @Override public void run() { showLanguageDialog(ctx, hostDialog); } })
                .action(null, "palette", tr("Tema de PatchLab", "PatchLab theme"),
                        tr("Actual: ", "Current: ") + themeModeLabel(PatchLabPrefs.getThemeMode()),
                        new Runnable() { @Override public void run() { showThemeDialog(ctx, hostDialog); } })
                .toggle(null, "palette", tr("Modo AMOLED negro puro", "Pure black AMOLED mode"),
                        tr("Fondo #000000 para pantallas OLED y menor consumo",
                                "#000000 background for OLED displays and lower power use"),
                        "theme_amoled", false, new CompoundButton.OnCheckedChangeListener() {
                            @Override public void onCheckedChanged(CompoundButton b, boolean checked) {
                                PatchLabPrefs.setString("theme_mode", checked ? "amoled" : "dark");
                                hostDialog.dismiss();
                                show(ctx);
                            }
                        })
                .action(null, "palette", tr("Color de acento", "Accent color"),
                        tr("Personaliza el tono principal de encabezados e interruptores",
                                "Customize the highlight color of headers and switches"),
                        new Runnable() { @Override public void run() { showAccentDialog(ctx, hostDialog); } })
                .toggle("premium_header_logo", "video", tr("Logo YouTube Premium", "YouTube Premium logo"),
                        tr("Muestra el logo de YouTube Premium en la barra superior",
                                "Shows the YouTube Premium logo in the top bar"),
                        "premium_header_logo", true)
                .toggle("bottom_bar", "shorts", tr("Ocultar botón Crear (+)", "Hide Create (+) button"),
                        tr("Oculta el botón central Crear en la barra inferior",
                                "Hides the center Create button in the bottom bar"),
                        "hide_create_button", true)
                .toggle("hide_cinematic", "palette", tr("Ocultar fondo cinemático", "Hide ambient mode"),
                        tr("Oculta el desenfoque ambiental detrás del reproductor",
                                "Hides the ambient blur glow behind the player"),
                        "hide_cinematic", true)
                .toggle("hide_cast", "network", tr("Ocultar botón Cast", "Hide Cast button"),
                        tr("Oculta el botón de transmisión en la barra superior y el reproductor",
                                "Hides the Cast button in the top bar and player"),
                        "hide_cast", true)
                .toggle("hide_promos", "filter", tr("Ocultar promociones y encuestas", "Hide promos & surveys"),
                        tr("Bloquea banners Mealbar, encuestas HATS y avisos de YouTube Premium",
                                "Blocks Mealbar banners, HATS surveys, and YouTube Premium upsells"),
                        "hide_promos", true)
                .toggle("hide_live_chat", "video", tr("Ocultar chat en directo", "Hide live chat"),
                        tr("Oculta mensajes y banners en transmisiones en vivo",
                                "Hides messages and banners on live streams"),
                        "hide_live_chat", true)
                .toggle("hide_playables", "layers", tr("Ocultar Playables y minijuegos", "Hide Playables & games"),
                        tr("Oculta estantes, tarjetas y paneles de YouTube Playables",
                                "Hides YouTube Playables shelves, cards, and panels"),
                        "hide_playables", true)
        );

        // 2. Reproductor
        groups.add(new SettingGroup(PatchLabPrefs.tr("Reproductor"), "play")
                .toggle("advanced_player", "play", tr("Motor de Reproductor Avanzado", "Advanced Player Engine"),
                        tr("Interruptor maestro; desactivado conserva intacto el reproductor original",
                                "Master switch; when off, keeps the original YouTube player untouched"),
                        "player_adv_master", true)
                .toggle(null, "repeat", tr("Repetir video en bucle", "Loop video"),
                        tr("Reinicia automáticamente el video al llegar al final",
                                "Automatically restarts the video when it ends"),
                        "loop_video", false)
                .toggle("player_enhancements", "video", tr("Ocultar tarjetas finales", "Hide endscreen cards"),
                        tr("Oculta videos sugeridos y canales al terminar",
                                "Hides suggested videos and channel cards at the end"),
                        "hide_endscreen", true)
                .toggle("player_enhancements", "play", tr("Ocultar marca de agua", "Hide channel watermark"),
                        tr("Oculta el logo flotante del canal en el reproductor",
                                "Hides the floating channel logo in the player"),
                        "hide_watermark", true)
                .toggle("player_enhancements", "play", tr("Desactivar reproducción automática", "Disable autoplay"),
                        tr("Evita la cuenta regresiva hacia el siguiente video",
                                "Prevents the countdown to the next video"),
                        "disable_autoplay", false)
                .toggle("player_enhancements", "layers", tr("Ocultar acciones sugeridas", "Hide suggested actions"),
                        tr("Oculta chips de acciones flotantes sobre el reproductor",
                                "Hides floating suggested action chips over the player"),
                        "hide_suggested_actions", false)
                .toggle("player_enhancements", "info", tr("Ocultar tarjetas de información (i)", "Hide info cards (i)"),
                        tr("Oculta avisos y panel de tarjetas informativas durante la reproducción",
                                "Hides info card teasers and drawer during playback"),
                        "hide_info_cards", false)
                .toggle("player_enhancements", "ai", tr("Ocultar reacciones flotantes", "Hide timed reactions"),
                        tr("Oculta animaciones de reacciones en videos y directos",
                                "Hides floating reaction animations on videos and live streams"),
                        "hide_timed_reactions", false)
                .toggle("player_enhancements", "info", tr("Ocultar ayudas de búsqueda y velocidad", "Hide seek & speed tooltips"),
                        tr("Oculta carteles educativos de búsqueda y pulsación larga (2x)",
                                "Hides seek and speedmaster education overlays"),
                        "hide_player_edu", false)
                .toggle("player_enhancements", "sponsor", tr("Ocultar avisos de contenido pagado", "Hide paid promo overlay"),
                        tr("Oculta la etiqueta de promoción pagada en el reproductor y PiP",
                                "Hides paid promotion overlays inside the player and PiP"),
                        "hide_paid_promo_overlay", false)
                .toggle("player_enhancements", "filter", tr("Ocultar vista previa de comentarios", "Hide comment teaser"),
                        tr("Oculta el adelanto flotante de comentarios sobre el video",
                                "Hides the floating comment teaser overlay on the player"),
                        "hide_comment_teaser", false)
                .action("advanced_player", "play", tr("Velocidad personalizada", "Custom playback speed"),
                        String.format(Locale.US, tr("Actual: %.2fx (0.25x - 4.0x)", "Current: %.2fx (0.25x - 4.0x)"),
                                AdvancedPlayerController.getPreferredPlaybackSpeed()),
                        new Runnable() { @Override public void run() { showSpeedDialog(ctx, refresh); } })
                .action("advanced_player", "repeat", tr("Repetición de segmentos A-B", "A-B segment loop"),
                        tr("Estado: ", "Status: ") + AdvancedPlayerController.getLoopAbStatus(),
                        new Runnable() { @Override public void run() { showLoopAbDialog(ctx, refresh); } })
                .action("advanced_player", "privacy", tr("Bloqueo táctil", "Touch lock"),
                        AdvancedPlayerController.isTouchLocked()
                                ? tr("Bloqueado", "Locked")
                                : tr("Desbloqueado (toca para activar)", "Unlocked (tap to enable)"),
                        new Runnable() { @Override public void run() {
                            AdvancedPlayerController.setTouchLocked(!AdvancedPlayerController.isTouchLocked());
                            hostDialog.dismiss();
                        } })
                .action("advanced_player", "info", tr("Marcadores por minuto exacto", "Exact timestamp bookmarks"),
                        tr("Guarda y salta a marcas de tiempo del video actual",
                                "Save and jump to timestamps in the current video"),
                        new Runnable() { @Override public void run() { showBookmarksDialog(ctx); } })
                .toggle("advanced_player", "play", tr("Recordar posición de reproducción", "Remember playback position"),
                        tr("Reanuda automáticamente videos largos donde los dejaste",
                                "Automatically resumes long videos where you left off"),
                        "player_remember_position", true)
                .action("advanced_player", "perf", tr("Temporizador de apagado", "Sleep timer"),
                        tr("Estado: ", "Status: ") + AdvancedPlayerController.getSleepTimerStatus(),
                        new Runnable() { @Override public void run() { showSleepTimerDialog(ctx, refresh); } })
                .toggle("advanced_player", "info", tr("Estadísticas técnicas en pantalla", "On-screen technical stats"),
                        tr("Muestra ID, tiempo, velocidad, RAM, red y valoraciones RYD",
                                "Shows ID, time, speed, RAM, network, and RYD ratings"),
                        "player_tech_stats", false, new CompoundButton.OnCheckedChangeListener() {
                            @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                                AdvancedPlayerController.refreshStatsHudVisibility();
                            }
                        })
        );

        // 3. Transmisión y video
        groups.add(new SettingGroup(PatchLabPrefs.tr("Transmisión y video"), "quality")
                .toggle("spoof_streams", "layers", tr("Spoof de transmisión", "Spoof video streams"),
                        tr("Usa clientes alternativos para evitar cortes y errores de stream",
                                "Uses alternative clients to prevent playback stalls and stream errors"),
                        "spoof_streams", true, new CompoundButton.OnCheckedChangeListener() {
                            @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                                clearSpoofStreamsCache();
                            }
                        })
                .action("spoof_streams", "layers", tr("Cliente preferido", "Preferred client"),
                        PatchLabPrefs.spoofClientLabel(PatchLabPrefs.getSpoofClient()),
                        new Runnable() { @Override public void run() { showSpoofClientDialog(ctx, refresh); } })
        );

        // 3b. Descargas
        groups.add(new SettingGroup(PatchLabPrefs.tr("Descargas"), "download")
                .action("downloads", "download", PatchLabPrefs.tr("Administrador de descargas"),
                        DownloadsEngine.getManagerSummaryText(),
                        new Runnable() { @Override public void run() {
                            hostDialog.dismiss();
                            DownloadManagerPanel.show(ctx);
                        } })
                .toggle("downloads", "download", PatchLabPrefs.tr("Descargas en la app"),
                        PatchLabPrefs.tr("El botón Descargar abre un menú de calidades (video, música y más)"),
                        "downloads_enabled", true, new CompoundButton.OnCheckedChangeListener() {
                            @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                                DownloadManagerPanel.refreshFloatingPill();
                            }
                        })
                .action("downloads", "perf", PatchLabPrefs.tr("Velocidad de descarga (conexiones)"),
                        PatchLabPrefs.downloadsSpeedModeLabel(PatchLabPrefs.getDownloadsParallelThreads()),
                        new Runnable() { @Override public void run() {
                            DownloadManagerPanel.showSpeedModePicker(ctx, refresh);
                        } })
                .toggle("downloads", "layers", PatchLabPrefs.tr("Panel flotante durante descargas"),
                        PatchLabPrefs.tr("Muestra una píldora flotante con velocidad y progreso para abrir el panel al instante"),
                        "downloads_floating_panel", true, new CompoundButton.OnCheckedChangeListener() {
                            @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                                DownloadManagerPanel.refreshFloatingPill();
                            }
                        })
                .toggle("downloads", "layers", PatchLabPrefs.tr("Fijar acceso flotante de descargas"),
                        PatchLabPrefs.tr("Mantiene el botón flotante de descargas visible incluso sin descargas activas"),
                        "downloads_panel_pinned", false, new CompoundButton.OnCheckedChangeListener() {
                            @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                                DownloadManagerPanel.refreshFloatingPill();
                            }
                        })
                .toggle("downloads", "download", PatchLabPrefs.tr("Solo Wi-Fi"),
                        PatchLabPrefs.tr("Pide confirmación para descargar con datos móviles"),
                        "downloads_wifi_only", false)
                .action("downloads", "download", PatchLabPrefs.tr("Calidad predeterminada"),
                        PatchLabPrefs.downloadsQualityLabel(PatchLabPrefs.getDownloadsDefaultQuality()),
                        new Runnable() { @Override public void run() { showDownloadsQualityDialog(ctx, refresh); } })
                .action("downloads", "download", PatchLabPrefs.tr("Descargar video actual"),
                        PatchLabPrefs.tr("Descarga el video que estés viendo con el menú de calidades"),
                        new Runnable() { @Override public void run() {
                            Activity act = (ctx instanceof Activity)
                                    ? (Activity) ctx : AdvancedPlayerController.getActiveActivity();
                            DownloadsEngine.showForCurrentVideo(act);
                        } })
        );

        // 4. Audio y ecualizador
        groups.add(new SettingGroup(PatchLabPrefs.tr("Audio y ecualizador"), "audio")
                .toggle("audio_engine", "audio", tr("Motor de Audio Avanzado", "Advanced Audio Engine"),
                        tr("Procesamiento nativo Android AudioEffect (desactivado = bypass sin sobrecarga)",
                                "Native Android AudioEffect processing (off = zero-overhead bypass)"),
                        "audio_engine_enabled", false, new CompoundButton.OnCheckedChangeListener() {
                            @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                                AudioEngine.applyCurrentSettings();
                            }
                        })
                .action("audio_engine", "audio", tr("Perfiles de audio", "Audio profiles"),
                        tr("Actual: ", "Current: ") + audioProfileLabel(PatchLabPrefs.getAudioProfile())
                                + " · " + AudioEngine.getAudioRouteSummary(ctx),
                        new Runnable() { @Override public void run() { showAudioProfileDialog(ctx, refresh); } })
                .action("audio_engine", "audio", tr("Ecualizador (5-10 bandas)", "Equalizer (5–10 bands)"),
                        tr("Ajusta ganancia por banda con prevención de clipping",
                                "Adjust gain per band with clipping prevention"),
                        new Runnable() { @Override public void run() { showEqualizerDialog(ctx); } })
                .toggle("audio_engine", "audio", tr("Normalización de volumen", "Volume normalization"),
                        tr("Activa LoudnessEnhancer con límite seguro anti-distorsión (+6 dB máx.)",
                                "Enables LoudnessEnhancer with safe anti-clipping limit (+6 dB max)"),
                        "audio_normalize", false, new CompoundButton.OnCheckedChangeListener() {
                            @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                                AudioEngine.applyCurrentSettings();
                            }
                        })
                .action("audio_engine", "audio", tr("Refuerzo de graves y balance estéreo", "Bass boost & stereo balance"),
                        tr("Graves: ", "Bass: ") + (PatchLabPrefs.getAudioBassBoost() / 10) + "% · "
                                + tr("Balance: ", "Balance: ")
                                + Math.round(PatchLabPrefs.getAudioStereoBalance() * 100) + "%",
                        new Runnable() { @Override public void run() { showBassBalanceDialog(ctx, refresh); } })
                .action("audio_engine", "repeat", tr("Restaurar audio predeterminado", "Reset audio defaults"),
                        tr("Desactiva efectos y reinicia todas las bandas a 0 dB",
                                "Disables effects and resets all bands to 0 dB"),
                        new Runnable() { @Override public void run() {
                            AudioEngine.resetDefaults();
                            Toast.makeText(ctx, tr("Audio restaurado a valores predeterminados",
                                    "Audio reset to defaults"), Toast.LENGTH_SHORT).show();
                            refresh.run();
                        } })
        );

        // 4b. Doblaje de voz IA (Gemini Casting opcional + Deepgram Aura-2)
        groups.add(new SettingGroup(tr("Doblaje de voz IA (Español)", "AI Voice Dubbing (Spanish)"), "audio")
                .toggle("ai_dubbing", "audio", tr("Activar doblaje IA", "Enable AI dubbing"),
                        AiDubbingEngine.getStatusLine()
                                + (AiDubbingEngine.getLastCastSummary().isEmpty() ? "" : "\n" + AiDubbingEngine.getLastCastSummary()),
                        AiDubbingEngine.PREF_ENABLED, false, new CompoundButton.OnCheckedChangeListener() {
                            @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                                if (!c) {
                                    AiDubbingEngine.stopAndRestore();
                                } else {
                                    String dg = DubbingSecurity.getSecret(ctx, DubbingSecurity.SLOT_DEEPGRAM_KEY);
                                    String vid = AdvancedPlayerController.getActiveVideoId();
                                    if (dg == null || dg.trim().isEmpty()) {
                                        Toast.makeText(ctx, tr(
                                                "Configura primero la API key de Deepgram",
                                                "Set your Deepgram API key first"), Toast.LENGTH_SHORT).show();
                                    } else if (vid != null && !vid.isEmpty()) {
                                        AiDubbingEngine.startForCurrentVideo(ctx, vid);
                                    } else {
                                        Toast.makeText(ctx, tr(
                                                "Doblaje activado — abre un video",
                                                "Dubbing enabled — open a video"), Toast.LENGTH_SHORT).show();
                                    }
                                }
                                b.post(refresh);
                            }
                        })
                .action("ai_dubbing", "play", tr("Doblar video actual ahora", "Dub current video now"),
                        tr("Extrae subtítulos, elige la mejor voz y arranca el doblaje",
                                "Extracts captions, casts the best voice, and starts dubbing"),
                        new Runnable() { @Override public void run() {
                            String vid = AdvancedPlayerController.getActiveVideoId();
                            AiDubbingEngine.startForCurrentVideo(ctx, vid);
                            refresh.run();
                        } })
                .toggle("ai_dubbing", "audio", tr("Casting automático de voz", "Auto voice casting"),
                        tr("Usa Gemini si hay clave; si no, casting heurístico EN/ES + traductor gratuito",
                                "Uses Gemini when set; otherwise EN/ES heuristic casting + free translator"),
                        AiDubbingEngine.PREF_AUTO_CAST, true, new CompoundButton.OnCheckedChangeListener() {
                            @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                                AiDubbingEngine.onVoicePrefChanged();
                                b.post(refresh);
                            }
                        })
                .action("ai_dubbing", "audio", tr("Claves API (Gemini y Deepgram)", "API keys (Gemini & Deepgram)"),
                        tr("Deepgram: ", "Deepgram: ") + (DubbingSecurity.hasSecret(ctx, DubbingSecurity.SLOT_DEEPGRAM_KEY) ? "OK" : tr("requerida", "required"))
                                + " · Gemini: " + (DubbingSecurity.hasSecret(ctx, DubbingSecurity.SLOT_GEMINI_KEY) ? "OK" : tr("opcional", "optional"))
                                + tr(" (Keystore)", " (Keystore)"),
                        new Runnable() { @Override public void run() { showDubbingKeysDialog(ctx, refresh); } })
                .action("ai_dubbing", "audio", tr("Acento y voz Deepgram", "Accent & Deepgram voice"),
                        tr("Acento: ", "Accent: ") + dubbingAccentLabel(PatchLabPrefs.getString(AiDubbingEngine.PREF_ACCENT, "auto"))
                                + " · " + DeepgramVoiceCatalog.resolveOrDefault(AiDubbingEngine.currentVoiceId()).displayName,
                        new Runnable() { @Override public void run() { showDubbingVoiceDialog(ctx, refresh); } })
                .action("ai_dubbing", "audio", tr("Mezcla, velocidad y modelo", "Mix, speed & model"),
                        tr("Audio original: ", "Original audio: ") + PatchLabPrefs.getInt(AiDubbingEngine.PREF_DUCK_PCT, 12) + "% · "
                                + tr("Ajuste máx: ", "Max fit: ") + (PatchLabPrefs.getInt(AiDubbingEngine.PREF_MAX_FIT_SPEED_PCT, 125) / 100f) + "x",
                        new Runnable() { @Override public void run() { showDubbingTuningDialog(ctx, refresh); } })
                .toggle("ai_dubbing", "audio", tr("Transcripción STT si no hay subtítulos", "STT fallback if no captions"),
                        tr("Usa Deepgram Nova-3 si el video no tiene subtítulos (consume créditos STT, máx. 8 MB)",
                                "Uses Deepgram Nova-3 when a video has no captions (uses STT credits, max 8 MB)"),
                        AiDubbingEngine.PREF_STT_FALLBACK, false)
                .action("ai_dubbing", "play", tr("Probar voz actual", "Preview current voice"),
                        tr("Reproduce una muestra en español con Deepgram Aura-2",
                                "Plays a Spanish sample clip with Deepgram Aura-2"),
                        new Runnable() { @Override public void run() {
                            AiDubbingEngine.previewVoiceAsync(ctx, refresh);
                        } })
                .action("ai_dubbing", "refresh", tr("Limpiar caché de doblaje", "Clear dubbing cache"),
                        tr("Borra audios WAV y selecciones de voz guardadas en caché",
                                "Deletes cached WAV clips and voice cast results"),
                        new Runnable() { @Override public void run() {
                            AiDubbingEngine.clearCache(ctx);
                            Toast.makeText(ctx, tr("Caché de doblaje limpiada", "Dubbing cache cleared"),
                                    Toast.LENGTH_SHORT).show();
                            refresh.run();
                        } })
        );

        // 5. Rendimiento
        groups.add(new SettingGroup(PatchLabPrefs.tr("Rendimiento"), "perf")
                .action("perf_engine", "perf", tr("Perfil de rendimiento", "Performance profile"),
                        tr("Actual: ", "Current: ") + perfProfileLabel(PatchLabPrefs.getPerfProfile())
                                + " · " + PerformanceEngine.getLiveStatusSummary(),
                        new Runnable() { @Override public void run() { showPerfProfileDialog(ctx, refresh); } })
                .toggle("perf_engine", "perf", tr("Optimización de memoria (RAM y caché)", "Memory optimization (RAM & cache)"),
                        tr("Escala la caché de Glide y pool de bitmaps según perfil y RAM del equipo",
                                "Scales Glide cache and bitmap pool according to profile and device RAM"),
                        "perf_memory_opt", true)
                .action("perf_engine", "repeat", PatchLabPrefs.tr("Optimizar memoria ahora"),
                        PatchLabPrefs.tr("Libera cachés de imágenes, RYD, Smart Feed y archivos temporales"),
                        new Runnable() { @Override public void run() {
                            String res = PerformanceEngine.optimizeMemoryNow(ctx);
                            Toast.makeText(ctx, res, Toast.LENGTH_LONG).show();
                            refresh.run();
                        } })
                .toggle("perf_engine", "perf", tr("Optimización de CPU y batería", "CPU & battery optimization"),
                        tr("Ajusta hilos Cronet y omite telemetría de red por petición",
                                "Tunes Cronet threads and skips per-request network telemetry"),
                        "perf_cpu_battery_opt", true)
                .toggle("remove_ads", "sponsor", tr("Bloqueo de anuncios", "Ad blocking"),
                        tr("Elimina anuncios de video, feed, banners y WebViews publicitarios",
                                "Removes video, feed, banner, and WebView ads"),
                        "block_ads", true)
        );

        // 6. Red y conectividad
        groups.add(new SettingGroup(PatchLabPrefs.tr("Red y conectividad"), "network")
                .toggle("perf_engine", "network", tr("Optimización de red", "Network optimization"),
                        tr("Filtra hints publicitarios/telemetría en Cronet y acelera recuperación de red",
                                "Filters ad/telemetry hints in Cronet and speeds up network recovery"),
                        "perf_network_opt", true)
                .toggle("perf_engine", "network", PatchLabPrefs.tr("Caché HTTP en disco (Cronet)"),
                        PatchLabPrefs.tr("Acelera carga de miniaturas y feeds reduciendo tráfico repetido"),
                        "perf_http_cache", true)
                .toggle("perf_engine", "network", tr("Habilitar QUIC / HTTP3", "Enable QUIC / HTTP3"),
                        tr("Configuración opcional de QUIC en CronetEngine",
                                "Optional QUIC configuration in CronetEngine"),
                        "perf_quic_enabled", true)
                .toggle("perf_engine", "network", tr("Smart Buffer adaptativo", "Adaptive Smart Buffer"),
                        tr("Búfer independiente Wi-Fi vs datos móviles con control de memoria",
                                "Separate Wi-Fi vs mobile data buffer with memory control"),
                        "perf_smart_buffer", true)
                .action("perf_engine", "network", tr("Configurar tamaños de búfer", "Configure buffer sizes"),
                        "Wi-Fi: " + (PatchLabPrefs.getInt("buf_wifi_min_ms", 18000) / 1000) + "-"
                                + (PatchLabPrefs.getInt("buf_wifi_max_ms", 50000) / 1000) + "s | "
                                + tr("Móvil: ", "Mobile: ")
                                + (PatchLabPrefs.getInt("buf_mobile_min_ms", 12000) / 1000) + "-"
                                + (PatchLabPrefs.getInt("buf_mobile_max_ms", 30000) / 1000) + "s",
                        new Runnable() { @Override public void run() { showBufferDialog(ctx, refresh); } })
        );

        // 7. Personalización del feed
        groups.add(new SettingGroup(PatchLabPrefs.tr("Personalización del feed"), "filter")
                .toggle("smart_feed", "filter", tr("Activar Smart Feed", "Enable Smart Feed"),
                        tr("Filtra el feed sin afectar navegación ni controles del reproductor",
                                "Filters the feed without affecting navigation or player controls"),
                        "smart_feed_enabled", false, new CompoundButton.OnCheckedChangeListener() {
                            @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                                SmartFeedEngine.invalidateCache();
                            }
                        })
                .action("smart_feed", "layers", tr("Perfiles de feed", "Feed profiles"),
                        tr("Actual: ", "Current: ") + feedProfileLabel(PatchLabPrefs.getString("smart_feed_profile", "default")),
                        new Runnable() { @Override public void run() { showFeedProfileDialog(ctx, refresh); } })
                .action("smart_feed", "filter", tr("Bloqueo de palabras clave", "Keyword blocking"),
                        tr("Oculta tarjetas del feed que coincidan con tus palabras clave",
                                "Hides feed cards matching your keywords"),
                        new Runnable() { @Override public void run() {
                            showMultilinePrefDialog(ctx,
                                    tr("Palabras clave bloqueadas", "Blocked keywords"),
                                    tr("Una palabra clave por línea.", "One keyword per line."),
                                    "smart_feed_keywords",
                                    new Runnable() { @Override public void run() { SmartFeedEngine.invalidateCache(); } });
                        } })
                .action("smart_feed", "filter", tr("Bloqueo local de canales", "Local channel blocking"),
                        tr("Lista local de canales a ocultar en el feed",
                                "Local list of channels to hide from the feed"),
                        new Runnable() { @Override public void run() {
                            showMultilinePrefDialog(ctx,
                                    tr("Canales bloqueados (local)", "Blocked channels (local)"),
                                    tr("Un nombre o identificador de canal por línea.", "One channel name or handle per line."),
                                    "smart_feed_channels",
                                    new Runnable() { @Override public void run() { SmartFeedEngine.invalidateCache(); } });
                        } })
                .toggle("smart_feed", "video", tr("Ocultar videos vistos", "Hide watched videos"),
                        tr("Oculta tarjetas con barra de progreso de video ya visto",
                                "Hides cards with a watched-video progress bar"),
                        "smart_feed_hide_watched", false)
                .toggle("smart_feed", "repeat", tr("Ocultar contenido repetido", "Hide duplicate content"),
                        tr("Evita tarjetas duplicadas durante la misma sesión",
                                "Prevents duplicate cards during the same session"),
                        "smart_feed_hide_repeats", false)
                .toggle("smart_feed", "filter", tr("Ocultar Mixes y publicaciones de comunidad", "Hide Mixes & community posts"),
                        tr("Reduce ruido en la pantalla de inicio",
                                "Reduces clutter on the home screen"),
                        "smart_feed_hide_mixes", false)
                .toggle("smart_feed", "layers", tr("Ocultar Playables en Smart Feed", "Hide Playables in Smart Feed"),
                        tr("Oculta tarjetas y estantes de minijuegos en el feed",
                                "Hides Playables mini-game shelves and cards in the feed"),
                        "smart_feed_hide_playables", false)
                .toggle("smart_feed", "info", tr("Ocultar estantes de noticias", "Hide news shelves"),
                        tr("Oculta bloques de noticias y última hora en el feed",
                                "Hides news and breaking-news shelves from the feed"),
                        "smart_feed_hide_news", false)
                .toggle("smart_feed", "sponsor", tr("Ocultar videos solo para miembros", "Hide members-only cards"),
                        tr("Oculta tarjetas exclusivas para miembros del canal",
                                "Hides channel members-only video cards from the feed"),
                        "smart_feed_hide_members_only", false)
                .action("custom_filter", "filter", tr("Filtros personalizados Litho", "Custom Litho filters"),
                        tr("Oculta componentes cuya ruta contiene el texto que elijas",
                                "Hides components whose path contains the text you enter"),
                        new Runnable() { @Override public void run() { CustomFilterDialog.show(ctx); } })
        );

        // 8. Shorts
        groups.add(new SettingGroup(PatchLabPrefs.tr("Shorts"), "shorts")
                .toggle("bottom_bar", "shorts", tr("Ocultar pestaña Shorts", "Hide Shorts tab"),
                        tr("Oculta el acceso a Shorts en la barra inferior",
                                "Hides the Shorts tab from the bottom bar"),
                        "hide_shorts_tab", true)
                .toggle("hide_shorts", "shorts", tr("Ocultar Shorts en el feed", "Hide Shorts in feed"),
                        tr("Oculta estantes de Shorts y botones en listas",
                                "Hides Shorts shelves and buttons in feeds"),
                        "hide_shorts", true)
                .toggle("smart_feed", "shorts", tr("Bloqueo avanzado de estantes Shorts", "Advanced Shorts shelf blocking"),
                        tr("Filtra estantes y tarjetas Shorts adicionales mediante Smart Feed",
                                "Filters additional Shorts shelves and cards via Smart Feed"),
                        "smart_feed_hide_shorts_shelves", false)
        );

        // 9. Valoraciones y Return YouTube Dislike
        groups.add(new SettingGroup(PatchLabPrefs.tr("Valoraciones y Return YouTube Dislike"), "thumbs")
                .toggle("ryd", "thumbs", tr("Activar Return YouTube Dislike", "Enable Return YouTube Dislike"),
                        tr("Muestra estimaciones de dislikes vía API pública de RYD (sin datos personales)",
                                "Shows estimated dislikes via public RYD API (no personal data)"),
                        "ryd_enabled", true)
                .toggle("ryd", "thumbs", tr("Mostrar contador de likes", "Show like count"),
                        tr("Muestra likes oficiales cuando existen o respaldo de RYD",
                                "Shows official likes when available or RYD fallback"),
                        "ryd_show_likes", true)
                .toggle("ryd", "thumbs", tr("Mostrar contador de dislikes (estimado)", "Show dislike count (estimated)"),
                        tr("Identifica claramente los dislikes como estimaciones de RYD",
                                "Displays estimated dislikes from RYD"),
                        "ryd_show_dislikes", true)
                .toggle("ryd", "thumbs", tr("Mostrar números completos", "Show full numbers"),
                        tr("Activado: 125.482 · Desactivado: formato abreviado 125,5 K",
                                "On: 125,482 · Off: compact format 125.5K"),
                        "ryd_full_numbers", true)
                .toggle("ryd", "thumbs", tr("Mostrar porcentaje de aprobación", "Show approval percentage"),
                        tr("Añade el porcentaje estimado junto al contador de No me gusta",
                                "Adds the estimated approval percentage next to the dislike count"),
                        "ryd_show_percent", false)
                .toggle("ryd", "thumbs", tr("Mostrar barra de valoraciones", "Show rating bar"),
                        tr("Línea sutil de proporción en el borde inferior del botón",
                                "Subtle ratio bar along the bottom edge of the button"),
                        "ryd_show_ratio_bar", false)
                .action("ryd", "backup", tr("Configurar TTL de caché RYD", "Configure RYD cache TTL"),
                        tr("TTL actual: ", "Current TTL: ") + PatchLabPrefs.getRydCacheTtlMin()
                                + tr(" min · En memoria: ", " min · In memory: ")
                                + RydEngine.getCacheSize() + " videos",
                        new Runnable() { @Override public void run() { showRydTtlDialog(ctx, refresh); } })
                .action("ryd", "repeat", tr("Limpiar caché de valoraciones", "Clear ratings cache"),
                        tr("Borra la caché local de RYD por ID de video",
                                "Clears the local RYD cache by video ID"),
                        new Runnable() { @Override public void run() {
                            RydEngine.clearCache();
                            Toast.makeText(ctx, tr("Caché de Return YouTube Dislike limpiada",
                                    "Return YouTube Dislike cache cleared"), Toast.LENGTH_SHORT).show();
                            refresh.run();
                        } })
        );

        // 10. SponsorBlock
        groups.add(new SettingGroup(PatchLabPrefs.tr("SponsorBlock"), "sponsor")
                .toggle("sponsorblock", "sponsor", tr("Activar SponsorBlock", "Enable SponsorBlock"),
                        tr("Omite segmentos patrocinados reportados por la comunidad",
                                "Skips community-reported sponsored segments"),
                        "sb_enabled", true)
                .toggle("sponsorblock", "sponsor", tr("Omitir patrocinadores", "Skip sponsors"),
                        tr("Salta menciones pagadas y segmentos promocionales",
                                "Skips paid sponsorships and promotional segments"),
                        "sb_sponsor", true)
                .toggle("sponsorblock", "sponsor", tr("Omitir autopromoción", "Skip self-promotion"),
                        tr("Salta anuncios de mercancía o proyectos propios",
                                "Skips merch or unpaid self-promotions"),
                        "sb_selfpromo", true)
                .toggle("sponsorblock", "sponsor", tr("Omitir intros / intermedios", "Skip intros / intermissions"),
                        tr("Salta pausas o animaciones introductorias",
                                "Skips intro animations and intermissions"),
                        "sb_intro", false)
                .toggle("sponsorblock", "sponsor", tr("Omitir outros y créditos", "Skip outros & credits"),
                        tr("Salta pantallas finales de cierre",
                                "Skips endcards and closing credits"),
                        "sb_outro", false)
                .toggle("sponsorblock", "sponsor", tr("Omitir recordatorios de suscripción", "Skip interaction reminders"),
                        tr("Salta llamados a dar like y suscribirse",
                                "Skips like, subscribe, and bell reminders"),
                        "sb_interaction", false)
                .toggle("sponsorblock", "audio", PatchLabPrefs.tr("Omitir secciones no musicales"),
                        PatchLabPrefs.tr("Salta intros, pausas y partes no musicales en videos de música"),
                        "sb_music_offtopic", false)
                .toggle("sponsorblock", "info", tr("Mostrar aviso al omitir", "Show toast on skip"),
                        tr("Muestra notificación breve cuando se salta un segmento",
                                "Shows a brief toast notification when a segment is skipped"),
                        "sb_toast", true)
        );

        // 11. Privacidad
        groups.add(new SettingGroup(PatchLabPrefs.tr("Privacidad"), "privacy")
                .toggle("privacy", "privacy", tr("Limpiar enlaces al compartir", "Clean share links"),
                        tr("Elimina parámetros de rastreo (?si=...) de URLs compartidas",
                                "Removes tracking parameters (?si=...) from shared URLs"),
                        "clean_share_links", true)
                .toggle("privacy", "privacy", tr("Evitar redirecciones de YouTube", "Bypass YouTube redirects"),
                        tr("Abre enlaces externos directamente sin pasar por youtube.com/redirect",
                                "Opens external links directly without passing through youtube.com/redirect"),
                        "bypass_redirect", true)
        );

        // 13. Copias de seguridad
        groups.add(new SettingGroup(PatchLabPrefs.tr("Copias de seguridad"), "backup")
                .action(null, "backup", tr("Exportar configuraciones (JSON)", "Export settings (JSON)"),
                        tr("Copia tus preferencias al portapapeles (excluye API keys y credenciales)",
                                "Copies your preferences to clipboard (excludes API keys & credentials)"),
                        new Runnable() { @Override public void run() {
                            String json = PatchLabPrefs.exportSettingsJson();
                            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
                            if (cm != null) {
                                cm.setPrimaryClip(ClipData.newPlainText("PatchLab Backup", json));
                                Toast.makeText(ctx, tr("Copia JSON exportada al portapapeles (sin credenciales)",
                                        "JSON backup copied to clipboard (no credentials)"), Toast.LENGTH_LONG).show();
                            }
                        } })
                .action(null, "backup", tr("Importar configuraciones (JSON)", "Import settings (JSON)"),
                        tr("Restaura preferencias desde una copia JSON previa",
                                "Restores preferences from a previous JSON backup"),
                        new Runnable() { @Override public void run() { showImportDialog(ctx, refresh); } })
                .action(null, "repeat", tr("Restaurar valores predeterminados", "Reset to defaults"),
                        tr("Reinicia todas las opciones de PatchLab (las API keys se gestionan por separado)",
                                "Resets all PatchLab options (API keys are managed separately)"),
                        new Runnable() { @Override public void run() {
                            new AlertDialog.Builder(ctx)
                                    .setTitle(tr("Restaurar predeterminados", "Reset defaults"))
                                    .setMessage(tr("¿Restablecer todas las preferencias de PatchLab a sus valores iniciales?",
                                            "Reset all PatchLab preferences to their default values?"))
                                    .setPositiveButton(tr("Restaurar", "Reset"), new DialogInterface.OnClickListener() {
                                        @Override public void onClick(DialogInterface d, int w) {
                                            PatchLabPrefs.resetAllToDefaults();
                                            Toast.makeText(ctx, tr("Preferencias restauradas", "Preferences reset"), Toast.LENGTH_SHORT).show();
                                            hostDialog.dismiss();
                                            PatchLabBootstrap.scheduleLocalizeSettingsEntry(ctx);
                                            show(ctx);
                                        }
                                    })
                                    .setNegativeButton(tr("Cancelar", "Cancel"), null)
                                    .show();
                        } })
        );

        // 14. Configuración avanzada
        groups.add(new SettingGroup(PatchLabPrefs.tr("Configuración avanzada"), "advanced")
                .toggle(null, "advanced", tr("Activar funciones experimentales", "Enable experimental features"),
                        tr("Desactivado por defecto para máxima estabilidad",
                                "Disabled by default for maximum stability"),
                        "experimental_features", false)
                .toggle(null, "advanced", tr("Registro de depuración PatchLab", "PatchLab debug logging"),
                        tr("Emite métricas adicionales en Logcat sin datos sensibles",
                                "Emits additional Logcat metrics without sensitive data"),
                        "debug_logging", false)
        );

        // 15. Diagnóstico e información
        groups.add(new SettingGroup(PatchLabPrefs.tr("Diagnóstico e información"), "info")
                .action(null, "info", tr("Acerca de PatchLab", "About PatchLab"),
                        tr("Versión v", "Version v") + PatchLabPrefs.BUNDLE_VERSION + " · YouTube "
                                + PatchLabPrefs.getHostAppVersion(ctx),
                        new Runnable() { @Override public void run() { showAboutDialog(ctx); } })
                .action(null, "advanced", tr("Diagnóstico y registro de errores", "Diagnostics & crash log"),
                        tr("RAM, estado de motores, parches instalados y trazas sanitizadas",
                                "RAM, engine status, installed patches, and sanitized crash traces"),
                        new Runnable() { @Override public void run() { showDiagnosticsDialog(ctx); } })
        );

        return groups;
    }

    private static void renderGroups(
            final Context ctx, LinearLayout host, List<SettingGroup> groups, String query, Palette pal
    ) {
        host.removeAllViews();
        String q = normalize(query);
        int shown = 0;

        for (SettingGroup g : groups) {
            List<SettingItem> matched = new ArrayList<SettingItem>();
            for (SettingItem item : g.items) {
                if (item.patchId != null && !PatchLabPrefs.isPatchInstalled(item.patchId)) {
                    continue;
                }
                if (q.isEmpty() || normalize(g.title + " " + item.title + " " + item.desc).contains(q)) {
                    matched.add(item);
                }
            }
            if (matched.isEmpty()) continue;

            // Section header pill (exact HTML #252930 rounded 12dp + #A8C7FA accent)
            LinearLayout secHdr = new LinearLayout(ctx);
            secHdr.setOrientation(LinearLayout.HORIZONTAL);
            secHdr.setGravity(Gravity.CENTER_VERTICAL);
            secHdr.setPadding(dp(ctx, 14), dp(ctx, 10), dp(ctx, 14), dp(ctx, 10));
            GradientDrawable hbg = new GradientDrawable();
            hbg.setColor(pal.sectionBg);
            hbg.setCornerRadius(dp(ctx, 12));
            secHdr.setBackground(hbg);
            LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hlp.topMargin = dp(ctx, 12);
            hlp.bottomMargin = dp(ctx, 2);
            secHdr.setLayoutParams(hlp);

            ImageView hic = new ImageView(ctx);
            hic.setImageDrawable(PatchLabIcons.create(ctx, g.icon, pal.accent, 21));
            LinearLayout.LayoutParams hilp = new LinearLayout.LayoutParams(dp(ctx, 21), dp(ctx, 21));
            hilp.rightMargin = dp(ctx, 12);
            secHdr.addView(hic, hilp);

            TextView htv = new TextView(ctx);
            htv.setText(g.title);
            htv.setTextColor(pal.accent);
            htv.setTextSize(15.5f);
            htv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            secHdr.addView(htv);
            host.addView(secHdr);

            for (int i = 0; i < matched.size(); i++) {
                final SettingItem item = matched.get(i);
                shown++;
                LinearLayout row = new LinearLayout(ctx);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(ctx, 10), dp(ctx, 12), dp(ctx, 10), dp(ctx, 12));
                row.setMinimumHeight(dp(ctx, 68));

                ImageView iv = new ImageView(ctx);
                iv.setImageDrawable(PatchLabIcons.create(ctx, item.icon, pal.text, 22));
                LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(ctx, 26), dp(ctx, 22));
                ilp.rightMargin = dp(ctx, 14);
                row.addView(iv, ilp);

                LinearLayout copy = new LinearLayout(ctx);
                copy.setOrientation(LinearLayout.VERTICAL);
                copy.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                TextView nameTv = new TextView(ctx);
                nameTv.setText(item.title);
                nameTv.setTextColor(pal.text);
                nameTv.setTextSize(15.5f);
                nameTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                copy.addView(nameTv);

                if (item.desc != null && !item.desc.isEmpty()) {
                    TextView descTv = new TextView(ctx);
                    descTv.setText(item.desc);
                    descTv.setTextColor(pal.muted);
                    descTv.setTextSize(12.5f);
                    descTv.setPadding(0, dp(ctx, 3), dp(ctx, 8), 0);
                    copy.addView(descTv);
                }
                row.addView(copy);

                if (item.isAction) {
                    ImageView chev = new ImageView(ctx);
                    chev.setImageDrawable(PatchLabIcons.create(ctx, "chevron", pal.muted, 20));
                    row.addView(chev, new LinearLayout.LayoutParams(dp(ctx, 20), dp(ctx, 20)));
                    row.setClickable(true);
                    row.setOnClickListener(new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            if (item.onAction != null) item.onAction.run();
                        }
                    });
                } else {
                    final Switch sw = new Switch(ctx);
                    sw.setChecked(PatchLabPrefs.isEnabled(item.prefKey, item.defaultVal));
                    try {
                        int[][] states = new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}};
                        sw.setTrackTintList(new ColorStateList(states, new int[]{pal.switchOn, pal.switchOff}));
                        sw.setThumbTintList(new ColorStateList(states, new int[]{0xFFFFFFFF, 0xFFD6D6D6}));
                    } catch (Throwable ignored) {}
                    sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                        @Override
                        public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                            PatchLabPrefs.setEnabled(item.prefKey, isChecked);
                            if (item.onToggleExtra != null) {
                                item.onToggleExtra.onCheckedChanged(buttonView, isChecked);
                            }
                        }
                    });
                    row.addView(sw);
                    row.setOnClickListener(new View.OnClickListener() {
                        @Override public void onClick(View v) { sw.toggle(); }
                    });
                }

                host.addView(row);

                if (i < matched.size() - 1) {
                    View line = new View(ctx);
                    line.setBackgroundColor(pal.line);
                    host.addView(line, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, 1)));
                }
            }
        }

        if (shown == 0) {
            TextView empty = new TextView(ctx);
            empty.setText(PatchLabPrefs.tr("No se encontraron ajustes."));
            empty.setTextColor(pal.muted);
            empty.setTextSize(14f);
            empty.setPadding(dp(ctx, 12), dp(ctx, 20), dp(ctx, 12), dp(ctx, 20));
            host.addView(empty);
        }
    }

    // ---- Subdialogs ----

    private static void showLanguageDialog(final Context ctx, final Dialog host) {
        final String[] labels = new String[]{
                tr("Automático (según dispositivo)", "Automatic (device language)"),
                "English",
                "Español"
        };
        final String[] values = new String[]{"auto", "en", "es"};
        String cur = PatchLabPrefs.getUiLanguage();
        int checked = "en".equals(cur) ? 1 : ("es".equals(cur) ? 2 : 0);
        new AlertDialog.Builder(ctx)
                .setTitle(tr("Idioma / Language", "Language / Idioma"))
                .setSingleChoiceItems(labels, checked, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) {
                        PatchLabPrefs.setUiLanguage(values[which]);
                        PatchLabBootstrap.scheduleLocalizeSettingsEntry(ctx);
                        d.dismiss();
                        host.dismiss();
                        show(ctx);
                    }
                })
                .setNegativeButton(tr("Cancelar", "Cancel"), null)
                .show();
    }

    private static void showThemeDialog(final Context ctx, final Dialog host) {
        final String[] labels = new String[]{
                tr("Oscuro (YouTube)", "Dark (YouTube)"),
                "AMOLED (#000000)",
                tr("Claro", "Light"),
                tr("Seguir sistema", "Follow system")
        };
        final String[] values = new String[]{"dark", "amoled", "light", "system"};
        new AlertDialog.Builder(ctx)
                .setTitle(tr("Tema de PatchLab", "PatchLab theme"))
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) {
                        PatchLabPrefs.setString("theme_mode", values[which]);
                        PatchLabPrefs.setEnabled("theme_amoled", "amoled".equals(values[which]));
                        host.dismiss();
                        show(ctx);
                    }
                }).show();
    }

    private static void showAccentDialog(final Context ctx, final Dialog host) {
        final String[] names = new String[]{
                tr("Azul PatchLab (#A8C7FA)", "PatchLab Blue (#A8C7FA)"),
                tr("Rojo YouTube (#FF4E45)", "YouTube Red (#FF4E45)"),
                tr("Verde Menta (#6DD58C)", "Mint Green (#6DD58C)"),
                tr("Ámbar (#F5B971)", "Amber (#F5B971)"),
                tr("Gris Neutro (#D0D5DD)", "Neutral Gray (#D0D5DD)")
        };
        final int[] colors = new int[]{0xFFA8C7FA, 0xFFFF4E45, 0xFF6DD58C, 0xFFF5B971, 0xFFD0D5DD};
        new AlertDialog.Builder(ctx)
                .setTitle(tr("Color de acento", "Accent color"))
                .setItems(names, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) {
                        PatchLabPrefs.setInt("theme_accent_color", colors[which]);
                        host.dismiss();
                        show(ctx);
                    }
                }).show();
    }

    private static void clearSpoofStreamsCache() {
        try {
            Class<?> cls = Class.forName("app.patchlab.video.SpoofVideoStreamsHelper");
            cls.getMethod("clearCache").invoke(null);
        } catch (Throwable ignored) {
        }
    }

    private static void showSpoofClientDialog(final Context ctx, final Runnable refresh) {
        final String[] labels = new String[]{
                PatchLabPrefs.tr("Automático"), "VisionOS", "Android Creator", "Android VR", "iOS"};
        int cur = PatchLabPrefs.getSpoofClient();
        if (cur < 0 || cur >= labels.length) cur = 0;
        new AlertDialog.Builder(ctx)
                .setTitle(tr("Cliente preferido", "Preferred client"))
                .setSingleChoiceItems(labels, cur, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) {
                        PatchLabPrefs.setInt("spoof_client", which);
                        clearSpoofStreamsCache();
                        d.dismiss();
                        refresh.run();
                    }
                }).show();
    }

    private static void showPerfProfileDialog(final Context ctx, final Runnable refresh) {
        final String[] labels = new String[]{
                tr("Ahorro de batería", "Battery saver"),
                tr("Equilibrado (predeterminado)", "Balanced (default)"),
                tr("Máximo rendimiento", "Maximum performance"),
                tr("Personalizado", "Custom")
        };
        final String[] vals = new String[]{"battery", "balanced", "performance", "custom"};
        new AlertDialog.Builder(ctx)
                .setTitle(tr("Perfil de rendimiento", "Performance profile"))
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) {
                        PerformanceEngine.applyProfile(vals[which]);
                        Toast.makeText(ctx, tr("Perfil aplicado: ", "Profile applied: ") + labels[which], Toast.LENGTH_SHORT).show();
                        refresh.run();
                    }
                }).show();
    }

    private static void showBufferDialog(final Context ctx, final Runnable refresh) {
        final String[] presets = new String[]{
                tr("Ahorro de datos (Wi-Fi 12-35s · Móvil 8-20s)", "Data saver (Wi-Fi 12-35s · Mobile 8-20s)"),
                tr("Equilibrado (Wi-Fi 18-50s · Móvil 12-30s)", "Balanced (Wi-Fi 18-50s · Mobile 12-30s)"),
                tr("Conexión inestable (Wi-Fi 25-65s · Móvil 18-45s)", "Unstable network (Wi-Fi 25-65s · Mobile 18-45s)"),
        };
        final int[][] vals = new int[][]{
                {12000, 35000, 8000, 20000},
                {18000, 50000, 12000, 30000},
                {25000, 65000, 18000, 45000},
        };
        new AlertDialog.Builder(ctx)
                .setTitle(tr("Smart Buffer (Wi-Fi / Móvil)", "Smart Buffer (Wi-Fi / Mobile)"))
                .setItems(presets, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        PatchLabPrefs.setInt("buf_wifi_min_ms", vals[w][0]);
                        PatchLabPrefs.setInt("buf_wifi_max_ms", vals[w][1]);
                        PatchLabPrefs.setInt("buf_mobile_min_ms", vals[w][2]);
                        PatchLabPrefs.setInt("buf_mobile_max_ms", vals[w][3]);
                        refresh.run();
                    }
                }).show();
    }

    private static void showDownloadsQualityDialog(final Context ctx, final Runnable refresh) {
        final String[] labels = new String[]{
                PatchLabPrefs.tr("Mejor disponible"), "2160p (4K)", "1440p", "1080p", "720p", "480p", "360p"};
        final int[] heights = new int[]{0, 2160, 1440, 1080, 720, 480, 360};
        new AlertDialog.Builder(ctx)
                .setTitle(PatchLabPrefs.tr("Calidad predeterminada"))
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        PatchLabPrefs.setDownloadsDefaultQuality(heights[w]);
                        refresh.run();
                    }
                }).show();
    }

    private static void showSpeedDialog(final Context ctx, final Runnable refresh) {
        final String[] labels = new String[]{"0.5x", "0.75x", "1.0x (Normal)", "1.25x", "1.5x", "1.75x", "2.0x", "2.5x", "3.0x"};
        final float[] vals = new float[]{0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f, 2.5f, 3.0f};
        new AlertDialog.Builder(ctx)
                .setTitle(tr("Velocidad personalizada", "Custom playback speed"))
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        AdvancedPlayerController.setPreferredPlaybackSpeed(vals[w]);
                        refresh.run();
                    }
                }).show();
    }

    private static void showLoopAbDialog(final Context ctx, final Runnable refresh) {
        String[] opts = new String[]{
                tr("Marcar punto A (tiempo actual)", "Mark point A (current time)"),
                tr("Marcar punto B (activar bucle)", "Mark point B (start loop)"),
                tr("Desactivar bucle A-B", "Disable A-B loop")
        };
        new AlertDialog.Builder(ctx)
                .setTitle(tr("Repetición A-B", "A-B loop") + " (" + AdvancedPlayerController.getLoopAbStatus() + ")")
                .setItems(opts, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        if (w == 0) AdvancedPlayerController.markLoopA();
                        else if (w == 1) AdvancedPlayerController.markLoopB();
                        else AdvancedPlayerController.clearLoopAB();
                        refresh.run();
                    }
                }).show();
    }

    private static void showBookmarksDialog(final Context ctx) {
        final String vid = AdvancedPlayerController.getActiveVideoId();
        final List<AdvancedPlayerController.Bookmark> list = AdvancedPlayerController.getBookmarks(vid);
        List<String> items = new ArrayList<String>();
        items.add(tr("+ Guardar marcador en ", "+ Save bookmark at ")
                + AdvancedPlayerController.formatTime(AdvancedPlayerController.getCurrentPosMs()));
        for (AdvancedPlayerController.Bookmark bm : list) {
            items.add(AdvancedPlayerController.formatTime(bm.timeMs) + " · " + bm.label);
        }
        if (!list.isEmpty()) items.add(tr("Eliminar marcadores de este video", "Delete bookmarks for this video"));
        new AlertDialog.Builder(ctx)
                .setTitle(tr("Marcadores", "Bookmarks") + " (" + (vid != null ? vid : tr("sin video", "no video")) + ")")
                .setItems(items.toArray(new String[0]), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        if (w == 0) {
                            boolean ok = AdvancedPlayerController.addBookmarkForCurrentVideo("");
                            Toast.makeText(ctx, ok
                                    ? tr("Marcador guardado", "Bookmark saved")
                                    : tr("Abre un video primero", "Open a video first"), Toast.LENGTH_SHORT).show();
                        } else if (w <= list.size()) {
                            AdvancedPlayerController.requestSeekToMs(list.get(w - 1).timeMs);
                        } else {
                            AdvancedPlayerController.clearBookmarks(vid);
                            Toast.makeText(ctx, tr("Marcadores eliminados", "Bookmarks deleted"), Toast.LENGTH_SHORT).show();
                        }
                    }
                }).show();
    }

    private static void showSleepTimerDialog(final Context ctx, final Runnable refresh) {
        final String[] labels = new String[]{
                tr("Desactivar", "Turn off"),
                tr("15 minutos", "15 minutes"),
                tr("30 minutos", "30 minutes"),
                tr("45 minutos", "45 minutes"),
                tr("60 minutos", "60 minutes"),
                tr("Al terminar el video", "End of video")
        };
        final int[] mins = new int[]{0, 15, 30, 45, 60, -1};
        new AlertDialog.Builder(ctx)
                .setTitle(tr("Temporizador de apagado", "Sleep timer"))
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        if (mins[w] < 0) AdvancedPlayerController.setSleepTimerEndOfVideo();
                        else AdvancedPlayerController.setSleepTimerMinutes(mins[w]);
                        refresh.run();
                    }
                }).show();
    }

    private static void showAudioProfileDialog(final Context ctx, final Runnable refresh) {
        final String[] labels = new String[]{
                tr("Plano (Flat)", "Flat"),
                tr("Refuerzo de graves", "Bass boost"),
                tr("Voz / Podcast", "Voice / Podcast"),
                tr("Cine", "Cinema"),
                tr("Modo noche", "Night mode")
        };
        final String[] vals = new String[]{"flat", "bass", "vocal", "cinema", "night"};
        new AlertDialog.Builder(ctx)
                .setTitle(tr("Perfiles de audio", "Audio profiles"))
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        PatchLabPrefs.setEnabled("audio_engine_enabled", true);
                        AudioEngine.applyProfile(vals[w]);
                        refresh.run();
                    }
                }).show();
    }

    private static void showEqualizerDialog(final Context ctx) {
        int bands = Math.max(5, Math.min(10, AudioEngine.getBandCount()));
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(ctx, 18), dp(ctx, 12), dp(ctx, 18), dp(ctx, 12));
        String[] labels = new String[]{
                "60 Hz", "230 Hz", "910 Hz", "3.6 kHz", "14 kHz", "16 kHz", "18 kHz", "20 kHz",
                tr("Banda 9", "Band 9"), tr("Banda 10", "Band 10")
        };
        for (int i = 0; i < bands; i++) {
            final int bandIdx = i;
            final TextView lbl = new TextView(ctx);
            int curMb = AudioEngine.getBandGainMb(bandIdx);
            lbl.setText(labels[i] + ": " + String.format(Locale.US, "%+.1f dB", curMb / 100.0));
            box.addView(lbl);
            SeekBar sb = new SeekBar(ctx);
            sb.setMax(2100); // -1200 .. +900 mB
            sb.setProgress(Math.max(0, Math.min(2100, curMb + 1200)));
            sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(SeekBar s, int progress, boolean fromUser) {
                    int mb = progress - 1200;
                    lbl.setText(labels[bandIdx] + ": " + String.format(Locale.US, "%+.1f dB", mb / 100.0));
                    if (fromUser) AudioEngine.setBandGainMb(bandIdx, mb);
                }
                @Override public void onStartTrackingTouch(SeekBar s) {}
                @Override public void onStopTrackingTouch(SeekBar s) {}
            });
            box.addView(sb);
        }
        ScrollView sv = new ScrollView(ctx);
        sv.addView(box);
        new AlertDialog.Builder(ctx)
                .setTitle(tr("Ecualizador", "Equalizer") + " (" + bands + " " + tr("bandas", "bands") + ")")
                .setView(sv)
                .setPositiveButton(tr("Listo", "Done"), null)
                .show();
    }

    private static void showBassBalanceDialog(final Context ctx, final Runnable refresh) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(ctx, 18), dp(ctx, 12), dp(ctx, 18), dp(ctx, 12));

        final TextView bLbl = new TextView(ctx);
        final String bassPrefix = tr("Refuerzo de graves: ", "Bass boost: ");
        final String balPrefix = tr("Balance estéreo (I/D): ", "Stereo balance (L/R): ");
        bLbl.setText(bassPrefix + (PatchLabPrefs.getAudioBassBoost() / 10) + "%");
        box.addView(bLbl);
        SeekBar bSb = new SeekBar(ctx);
        bSb.setMax(800);
        bSb.setProgress(Math.min(800, PatchLabPrefs.getAudioBassBoost()));
        bSb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) {
                bLbl.setText(bassPrefix + (p / 10) + "%");
                if (u) { PatchLabPrefs.setInt("audio_bass_boost", p); AudioEngine.applyCurrentSettings(); }
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        box.addView(bSb);

        final TextView balLbl = new TextView(ctx);
        balLbl.setText(balPrefix + Math.round(PatchLabPrefs.getAudioStereoBalance() * 100) + "%");
        box.addView(balLbl);
        SeekBar balSb = new SeekBar(ctx);
        balSb.setMax(200);
        balSb.setProgress(Math.round((PatchLabPrefs.getAudioStereoBalance() + 1f) * 100f));
        balSb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) {
                float val = (p - 100) / 100f;
                balLbl.setText(balPrefix + Math.round(val * 100) + "%");
                if (u) AudioEngine.setStereoBalance(val);
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        box.addView(balSb);

        new AlertDialog.Builder(ctx)
                .setTitle(tr("Graves y balance estéreo", "Bass & stereo balance"))
                .setView(box)
                .setPositiveButton(tr("Listo", "Done"), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) { refresh.run(); }
                }).show();
    }

    private static String dubbingAccentLabel(String code) {
        if ("latam".equals(code)) return "LatAm";
        if ("mx".equals(code)) return tr("México", "Mexico");
        if ("es".equals(code)) return tr("España", "Spain");
        return tr("Automático", "Automatic");
    }

    private static void showDubbingKeysDialog(final Context ctx, final Runnable refresh) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(ctx, 20), dp(ctx, 12), dp(ctx, 20), dp(ctx, 8));

        TextView note = new TextView(ctx);
        note.setText(tr(
                "Las claves se cifran con Android Keystore (AES-256-GCM) y nunca se respaldan. Gemini es opcional: sin Gemini se usa casting heurístico + traductor gratuito.",
                "Keys are encrypted with Android Keystore (AES-256-GCM) and excluded from backups. Gemini is optional: without it, heuristic casting + free translation are used."));
        note.setTextSize(12f);
        note.setPadding(0, 0, 0, dp(ctx, 10));
        box.addView(note);

        TextView gLbl = new TextView(ctx);
        String gMask = DubbingSecurity.getMasked(ctx, DubbingSecurity.SLOT_GEMINI_KEY);
        gLbl.setText(tr("Gemini API Key (opcional)", "Gemini API Key (optional)")
                + (gMask.isEmpty() ? "" : " (" + gMask + ")"));
        box.addView(gLbl);
        final EditText gInput = new EditText(ctx);
        gInput.setHint(tr("Dejar vacío para conservar / pegar nueva", "Leave blank to keep / paste new"));
        gInput.setSingleLine(true);
        gInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        box.addView(gInput);

        TextView dLbl = new TextView(ctx);
        String dMask = DubbingSecurity.getMasked(ctx, DubbingSecurity.SLOT_DEEPGRAM_KEY);
        dLbl.setText(tr("Deepgram API Key (requerida)", "Deepgram API Key (required)")
                + (dMask.isEmpty() ? "" : " (" + dMask + ")"));
        dLbl.setPadding(0, dp(ctx, 10), 0, 0);
        box.addView(dLbl);
        final EditText dInput = new EditText(ctx);
        dInput.setHint(tr("Dejar vacío para conservar / pegar nueva", "Leave blank to keep / paste new"));
        dInput.setSingleLine(true);
        dInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        box.addView(dInput);

        new AlertDialog.Builder(ctx)
                .setTitle(tr("Claves API de Doblaje IA", "AI Dubbing API Keys"))
                .setView(box)
                .setPositiveButton(tr("Guardar", "Save"), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        String g = gInput.getText().toString().trim();
                        String dg = dInput.getText().toString().trim();
                        if (!g.isEmpty()) DubbingSecurity.saveSecret(ctx, DubbingSecurity.SLOT_GEMINI_KEY, g);
                        if (!dg.isEmpty()) DubbingSecurity.saveSecret(ctx, DubbingSecurity.SLOT_DEEPGRAM_KEY, dg);
                        AiDubbingEngine.onKeysUpdated(ctx);
                        Toast.makeText(ctx, tr("Claves guardadas de forma segura", "Keys saved securely"),
                                Toast.LENGTH_SHORT).show();
                        refresh.run();
                    }
                })
                .setNeutralButton(tr("Borrar claves", "Clear keys"), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        DubbingSecurity.deleteSecret(ctx, DubbingSecurity.SLOT_GEMINI_KEY);
                        DubbingSecurity.deleteSecret(ctx, DubbingSecurity.SLOT_DEEPGRAM_KEY);
                        AiDubbingEngine.onKeysUpdated(ctx);
                        Toast.makeText(ctx, tr("Claves eliminadas", "Keys removed"), Toast.LENGTH_SHORT).show();
                        refresh.run();
                    }
                })
                .setNegativeButton(tr("Cancelar", "Cancel"), null)
                .show();
    }

    private static void showDubbingVoiceDialog(final Context ctx, final Runnable refresh) {
        final String[] accentLabels = new String[]{
                tr("Acento: Automático (todas las voces)", "Accent: Auto (all voices)"),
                tr("Acento: Latinoamérica / México", "Accent: Latin America / Mexico"),
                tr("Acento: Solo México", "Accent: Mexico only"),
                tr("Acento: Solo España", "Accent: Spain only"),
                tr("Elegir voz manual (13 voces Aura-2)", "Pick manual voice (13 Aura-2 voices)")
        };
        final String[] accentVals = new String[]{"auto", "latam", "mx", "es"};
        new AlertDialog.Builder(ctx)
                .setTitle(tr("Acento y voz Deepgram", "Accent & Deepgram voice"))
                .setItems(accentLabels, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        if (w < accentVals.length) {
                            PatchLabPrefs.setString(AiDubbingEngine.PREF_ACCENT, accentVals[w]);
                            AiDubbingEngine.onVoicePrefChanged();
                            refresh.run();
                        } else {
                            List<DeepgramVoiceCatalog.VoiceProfile> all = DeepgramVoiceCatalog.all();
                            String[] labels = new String[all.size()];
                            for (int i = 0; i < all.size(); i++) labels[i] = all.get(i).uiLabel();
                            new AlertDialog.Builder(ctx)
                                    .setTitle(tr("Voz manual Deepgram Aura-2", "Manual Deepgram Aura-2 voice"))
                                    .setItems(labels, new DialogInterface.OnClickListener() {
                                        @Override public void onClick(DialogInterface d2, int idx) {
                                            PatchLabPrefs.setString(AiDubbingEngine.PREF_MANUAL_VOICE, all.get(idx).modelId);
                                            PatchLabPrefs.setEnabled(AiDubbingEngine.PREF_AUTO_CAST, false);
                                            AiDubbingEngine.onVoicePrefChanged();
                                            refresh.run();
                                        }
                                    }).show();
                        }
                    }
                }).show();
    }

    private static void showDubbingTuningDialog(final Context ctx, final Runnable refresh) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(ctx, 20), dp(ctx, 12), dp(ctx, 20), dp(ctx, 8));

        final TextView duckLbl = new TextView(ctx);
        final String duckPrefix = tr("Volumen del audio original durante voz ES: ", "Original audio volume while ES speaks: ");
        duckLbl.setText(duckPrefix + PatchLabPrefs.getInt(AiDubbingEngine.PREF_DUCK_PCT, 12) + "%");
        box.addView(duckLbl);
        SeekBar duckSb = new SeekBar(ctx);
        duckSb.setMax(40);
        duckSb.setProgress(PatchLabPrefs.getInt(AiDubbingEngine.PREF_DUCK_PCT, 12));
        duckSb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) {
                duckLbl.setText(duckPrefix + p + "%");
                if (u) PatchLabPrefs.setInt(AiDubbingEngine.PREF_DUCK_PCT, p);
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        box.addView(duckSb);

        final TextView spdLbl = new TextView(ctx);
        final String spdPrefix = tr("Velocidad máxima de ajuste automático: ", "Max auto-fit speech speed: ");
        int curSpd = PatchLabPrefs.getInt(AiDubbingEngine.PREF_MAX_FIT_SPEED_PCT, 125);
        spdLbl.setText(spdPrefix + (curSpd / 100f) + "x");
        spdLbl.setPadding(0, dp(ctx, 10), 0, 0);
        box.addView(spdLbl);
        SeekBar spdSb = new SeekBar(ctx);
        spdSb.setMax(35);
        spdSb.setProgress(Math.max(0, Math.min(35, curSpd - 100)));
        spdSb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) {
                int pct = 100 + p;
                spdLbl.setText(spdPrefix + (pct / 100f) + "x");
                if (u) PatchLabPrefs.setInt(AiDubbingEngine.PREF_MAX_FIT_SPEED_PCT, pct);
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        box.addView(spdSb);

        TextView mLbl = new TextView(ctx);
        mLbl.setText(tr("Modelo Gemini (casting y traducción)", "Gemini model (casting & translation)"));
        mLbl.setPadding(0, dp(ctx, 10), 0, 0);
        box.addView(mLbl);
        final EditText mInput = new EditText(ctx);
        mInput.setSingleLine(true);
        mInput.setText(PatchLabPrefs.getString(AiDubbingEngine.PREF_GEMINI_MODEL, GeminiDubDirector.DEFAULT_MODEL));
        box.addView(mInput);

        new AlertDialog.Builder(ctx)
                .setTitle(tr("Mezcla, velocidad y modelo", "Mix, speed & model"))
                .setView(box)
                .setPositiveButton(tr("Guardar", "Save"), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        String mdl = mInput.getText().toString().trim();
                        if (!mdl.isEmpty()) PatchLabPrefs.setString(AiDubbingEngine.PREF_GEMINI_MODEL, mdl);
                        refresh.run();
                    }
                }).show();
    }

    private static void showFeedProfileDialog(final Context ctx, final Runnable refresh) {
        final String[] labels = new String[]{
                tr("Estándar (desactivado)", "Standard (off)"),
                tr("Enfoque (sin vistos, repetidos ni Shorts)", "Focus (no watched, repeats, or Shorts)"),
                tr("Estudio (limpio sin comunidad ni Shorts)", "Study (clean without community or Shorts)")
        };
        final String[] vals = new String[]{"default", "focus", "study"};
        new AlertDialog.Builder(ctx)
                .setTitle(tr("Perfiles de Smart Feed", "Smart Feed profiles"))
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        SmartFeedEngine.applyFeedProfile(vals[w]);
                        refresh.run();
                    }
                }).show();
    }

    private static void showRydTtlDialog(final Context ctx, final Runnable refresh) {
        final String[] labels = new String[]{
                tr("5 minutos", "5 minutes"),
                tr("10 minutos (recomendado)", "10 minutes (recommended)"),
                tr("30 minutos", "30 minutes"),
                tr("60 minutos", "60 minutes")
        };
        final int[] mins = new int[]{5, 10, 30, 60};
        new AlertDialog.Builder(ctx)
                .setTitle(tr("TTL de caché Return YouTube Dislike", "Return YouTube Dislike cache TTL"))
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        PatchLabPrefs.setInt("ryd_cache_ttl_min", mins[w]);
                        refresh.run();
                    }
                }).show();
    }

    private static void showMultilinePrefDialog(
            final Context ctx, String title, String hint, final String prefKey, final Runnable onSaved
    ) {
        final EditText ed = new EditText(ctx);
        ed.setHint(hint);
        ed.setMinLines(4);
        ed.setText(PatchLabPrefs.getString(prefKey, ""));
        new AlertDialog.Builder(ctx)
                .setTitle(title)
                .setView(ed)
                .setPositiveButton(tr("Guardar", "Save"), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        PatchLabPrefs.setString(prefKey, ed.getText().toString());
                        if (onSaved != null) onSaved.run();
                    }
                })
                .setNegativeButton(tr("Cancelar", "Cancel"), null)
                .show();
    }

    private static void showImportDialog(final Context ctx, final Runnable refresh) {
        final EditText ed = new EditText(ctx);
        ed.setHint(tr("Pega aquí el JSON exportado de PatchLab...", "Paste your exported PatchLab JSON here..."));
        ed.setMinLines(5);
        new AlertDialog.Builder(ctx)
                .setTitle(tr("Importar configuraciones", "Import settings"))
                .setView(ed)
                .setPositiveButton(tr("Importar", "Import"), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        int n = PatchLabPrefs.importSettingsJson(ed.getText().toString());
                        Toast.makeText(ctx, n >= 0
                                ? tr("Importadas " + n + " preferencias", "Imported " + n + " preferences")
                                : tr("JSON inválido", "Invalid JSON"), Toast.LENGTH_LONG).show();
                        refresh.run();
                    }
                })
                .setNegativeButton(tr("Cancelar", "Cancel"), null)
                .show();
    }

    private static void showAboutDialog(final Context ctx) {
        String msg = tr("PatchLab para YouTube", "PatchLab for YouTube") + "\n\n"
                + tr("Versión del bundle: v", "Bundle version: v") + PatchLabPrefs.BUNDLE_VERSION + "\n"
                + tr("Versión de YouTube: ", "YouTube version: ") + PatchLabPrefs.getHostAppVersion(ctx) + "\n"
                + tr("Repositorio: ", "Repository: ") + PatchLabPrefs.REPO_URL + "\n"
                + tr("Compatibilidad: Morphe Patcher 2.4.0+ / Android 12L+ (API 32+)",
                        "Compatibility: Morphe Patcher 2.4.0+ / Android 12L+ (API 32+)") + "\n"
                + tr("Parches activos: ", "Active patches: ") + PatchLabPrefs.getInstalledPatches().size() + "\n\n"
                + tr("Créditos y licencias:", "Credits & licenses:") + "\n"
                + tr("• PatchLab (GPLv3 + Sección 7)", "• PatchLab (GPLv3 + Section 7)") + "\n"
                + "• Morphe (GPLv3)\n"
                + tr("• Return YouTube Dislike (API pública, cifras estimadas, GPLv3)",
                        "• Return YouTube Dislike (public API, estimated counts, GPLv3)") + "\n"
                + tr("• SponsorBlock (API pública comunitaria)", "• SponsorBlock (public community API)");
        new AlertDialog.Builder(ctx)
                .setTitle(tr("Acerca de PatchLab", "About PatchLab"))
                .setMessage(msg)
                .setPositiveButton(tr("Cerrar", "Close"), null)
                .show();
    }

    private static void showDiagnosticsDialog(final Context ctx) {
        final String report = PatchLabDiagnostics.buildDiagnosticReport(ctx)
                + tr("\n--- Último error registrado ---\n", "\n--- Last recorded crash ---\n")
                + PatchLabDiagnostics.getLastCrashTrace(ctx);
        new AlertDialog.Builder(ctx)
                .setTitle(tr("Diagnóstico de PatchLab", "PatchLab Diagnostics"))
                .setMessage(report)
                .setPositiveButton(tr("Copiar informe", "Copy report"), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(ClipData.newPlainText("PatchLab Diagnostics", report));
                            Toast.makeText(ctx, tr("Informe de diagnóstico copiado", "Diagnostic report copied"), Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNeutralButton(tr("Limpiar logs", "Clear logs"), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        PatchLabDiagnostics.clearCrashLogs(ctx);
                        Toast.makeText(ctx, tr("Registro de errores limpiado", "Crash logs cleared"), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(tr("Cerrar", "Close"), null)
                .show();
    }

    // ---- Utilities ----

    private static Palette resolvePalette(Context ctx) {
        String mode = PatchLabPrefs.getThemeMode();
        boolean light;
        boolean amoled = "amoled".equals(mode) || PatchLabPrefs.isAmoledTheme();
        if ("light".equals(mode)) {
            light = true;
            amoled = false;
        } else if ("system".equals(mode)) {
            int ui = ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            light = (ui != Configuration.UI_MODE_NIGHT_YES);
            if (light) amoled = false;
        } else {
            light = false;
        }
        return new Palette(light, amoled, PatchLabPrefs.getAccentColor());
    }

    private static String themeModeLabel(String mode) {
        if ("amoled".equals(mode)) return "AMOLED (#000000)";
        if ("light".equals(mode)) return tr("Claro", "Light");
        if ("system".equals(mode)) return tr("Sistema", "System");
        return tr("Oscuro (YouTube)", "Dark (YouTube)");
    }

    private static String perfProfileLabel(String p) {
        if ("battery".equals(p)) return tr("Ahorro de batería", "Battery saver");
        if ("performance".equals(p)) return tr("Máximo rendimiento", "Maximum performance");
        if ("custom".equals(p)) return tr("Personalizado", "Custom");
        return tr("Equilibrado", "Balanced");
    }

    private static String audioProfileLabel(String p) {
        if ("bass".equals(p)) return tr("Refuerzo de graves", "Bass boost");
        if ("vocal".equals(p)) return tr("Voz / Podcast", "Voice / Podcast");
        if ("cinema".equals(p)) return tr("Cine", "Cinema");
        if ("night".equals(p)) return tr("Modo noche", "Night mode");
        if ("custom".equals(p)) return tr("Personalizado", "Custom");
        return tr("Plano (Flat)", "Flat");
    }

    private static String feedProfileLabel(String p) {
        if ("focus".equals(p)) return tr("Enfoque", "Focus");
        if ("study".equals(p)) return tr("Estudio", "Study");
        return tr("Estándar", "Standard");
    }

    private static String normalize(String s) {
        if (s == null) return "";
        String n = Normalizer.normalize(s.toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        return n.replaceAll("[\\p{InCombiningDiacriticalMarks}]", "").trim();
    }

    private static int dp(Context ctx, int value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }
}
