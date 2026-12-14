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

    private static List<SettingGroup> build15Categories(
            final Context ctx, final Dialog hostDialog, final Runnable refresh
    ) {
        List<SettingGroup> groups = new ArrayList<SettingGroup>();

        // 1. Apariencia y navegación
        groups.add(new SettingGroup(PatchLabPrefs.tr("Apariencia y navegación"), "palette")
                .action(null, "palette", "Tema de PatchLab",
                        "Actual: " + themeModeLabel(PatchLabPrefs.getThemeMode()),
                        new Runnable() { @Override public void run() { showThemeDialog(ctx, hostDialog); } })
                .toggle(null, "palette", "Modo AMOLED negro puro",
                        "Fondo #000000 para pantallas OLED y menor consumo",
                        "theme_amoled", false, new CompoundButton.OnCheckedChangeListener() {
                            @Override public void onCheckedChanged(CompoundButton b, boolean checked) {
                                PatchLabPrefs.setString("theme_mode", checked ? "amoled" : "dark");
                                hostDialog.dismiss();
                                show(ctx);
                            }
                        })
                .action(null, "palette", "Color de acento",
                        "Personaliza el tono principal de encabezados e interruptores",
                        new Runnable() { @Override public void run() { showAccentDialog(ctx, hostDialog); } })
                .toggle("premium_header_logo", "video", "Logo YouTube Premium",
                        "Muestra el logo de YouTube Premium en la barra superior",
                        "premium_header_logo", true)
                .toggle("bottom_bar", "shorts", "Ocultar botón Crear (+)",
                        "Oculta el botón central Crear en la barra inferior",
                        "hide_create_button", true)
                .toggle("hide_cinematic", "palette", "Ocultar fondo cinemático",
                        "Oculta el desenfoque ambiental detrás del reproductor",
                        "hide_cinematic", true)
                .toggle("hide_cast", "network", "Ocultar botón Cast",
                        "Oculta el botón de transmisión en la barra superior y el reproductor",
                        "hide_cast", true)
                .toggle("hide_promos", "filter", "Ocultar promociones y encuestas",
                        "Bloquea banners Mealbar, encuestas HATS y avisos de YouTube Premium",
                        "hide_promos", true)
                .toggle("hide_live_chat", "video", "Ocultar chat en directo",
                        "Oculta mensajes y banners en transmisiones en vivo",
                        "hide_live_chat", true)
        );

        // 2. Reproductor
        groups.add(new SettingGroup(PatchLabPrefs.tr("Reproductor"), "play")
                .toggle("advanced_player", "play", "Motor de Reproductor Avanzado",
                        "Interruptor maestro; desactivado conserva intacto el reproductor original",
                        "player_adv_master", true)
                .toggle(null, "repeat", "Repetir video en bucle",
                        "Reinicia automáticamente el video al llegar al final",
                        "loop_video", false)
                .toggle("player_enhancements", "video", "Ocultar tarjetas finales",
                        "Oculta videos sugeridos y canales al terminar",
                        "hide_endscreen", true)
                .toggle("player_enhancements", "play", "Ocultar marca de agua",
                        "Oculta el logo flotante del canal en el reproductor",
                        "hide_watermark", true)
                .toggle("player_enhancements", "play", "Desactivar reproducción automática",
                        "Evita la cuenta regresiva hacia el siguiente video",
                        "disable_autoplay", false)
                .action("advanced_player", "play", "Velocidad personalizada",
                        String.format(Locale.US, "Actual: %.2fx (0.25x - 4.0x)",
                                AdvancedPlayerController.getPreferredPlaybackSpeed()),
                        new Runnable() { @Override public void run() { showSpeedDialog(ctx, refresh); } })
                .action("advanced_player", "repeat", "Repetición de segmentos A-B",
                        "Estado: " + AdvancedPlayerController.getLoopAbStatus(),
                        new Runnable() { @Override public void run() { showLoopAbDialog(ctx, refresh); } })
                .action("advanced_player", "privacy", "Bloqueo táctil",
                        AdvancedPlayerController.isTouchLocked() ? "Bloqueado" : "Desbloqueado (toca para activar)",
                        new Runnable() { @Override public void run() {
                            AdvancedPlayerController.setTouchLocked(!AdvancedPlayerController.isTouchLocked());
                            hostDialog.dismiss();
                        } })
                .action("advanced_player", "info", "Marcadores por minuto exacto",
                        "Guarda y salta a marcas de tiempo del video actual",
                        new Runnable() { @Override public void run() { showBookmarksDialog(ctx); } })
                .toggle("advanced_player", "play", "Recordar posición de reproducción",
                        "Reanuda automáticamente videos largos donde los dejaste",
                        "player_remember_position", true)
                .action("advanced_player", "perf", "Temporizador de apagado",
                        "Estado: " + AdvancedPlayerController.getSleepTimerStatus(),
                        new Runnable() { @Override public void run() { showSleepTimerDialog(ctx, refresh); } })
                .toggle("advanced_player", "info", "Estadísticas técnicas en pantalla",
                        "Muestra ID, tiempo, velocidad, RAM, red y valoraciones RYD",
                        "player_tech_stats", false, new CompoundButton.OnCheckedChangeListener() {
                            @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                                AdvancedPlayerController.refreshStatsHudVisibility();
                            }
                        })
        );

        // 3. Transmisión y video
        groups.add(new SettingGroup(PatchLabPrefs.tr("Transmisión y video"), "quality")
                .toggle("spoof_streams", "layers", "Spoof de transmisión",
                        "Usa clientes alternativos para evitar cortes y errores de stream",
                        "spoof_streams", true, new CompoundButton.OnCheckedChangeListener() {
                            @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                                clearSpoofStreamsCache();
                            }
                        })
                .action("spoof_streams", "layers", "Cliente preferido",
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
                .toggle("audio_engine", "audio", "Motor de Audio Avanzado",
                        "Procesamiento nativo Android AudioEffect (desactivado = bypass sin sobrecarga)",
                        "audio_engine_enabled", false, new CompoundButton.OnCheckedChangeListener() {
                            @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                                AudioEngine.applyCurrentSettings();
                            }
                        })
                .action("audio_engine", "audio", "Perfiles de audio",
                        "Actual: " + PatchLabPrefs.getAudioProfile() + " · " + AudioEngine.getAudioRouteSummary(ctx),
                        new Runnable() { @Override public void run() { showAudioProfileDialog(ctx, refresh); } })
                .action("audio_engine", "audio", "Ecualizador (5-10 bandas)",
                        "Ajusta ganancia por banda con prevención de clipping",
                        new Runnable() { @Override public void run() { showEqualizerDialog(ctx); } })
                .toggle("audio_engine", "audio", "Normalización de volumen",
                        "Activa LoudnessEnhancer con límite seguro anti-distorsión (+6 dB máx.)",
                        "audio_normalize", false, new CompoundButton.OnCheckedChangeListener() {
                            @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                                AudioEngine.applyCurrentSettings();
                            }
                        })
                .action("audio_engine", "audio", "Refuerzo de graves y balance estéreo",
                        "Graves: " + (PatchLabPrefs.getAudioBassBoost() / 10) + "% · Balance: "
                                + Math.round(PatchLabPrefs.getAudioStereoBalance() * 100) + "%",
                        new Runnable() { @Override public void run() { showBassBalanceDialog(ctx, refresh); } })
                .action("audio_engine", "repeat", "Restaurar audio predeterminado",
                        "Desactiva efectos y reinicia todas las bandas a 0 dB",
                        new Runnable() { @Override public void run() {
                            AudioEngine.resetDefaults();
                            Toast.makeText(ctx, "Audio restaurado a valores predeterminados", Toast.LENGTH_SHORT).show();
                            refresh.run();
                        } })
        );

        // 5. Rendimiento
        groups.add(new SettingGroup(PatchLabPrefs.tr("Rendimiento"), "perf")
                .action("perf_engine", "perf", "Perfil de rendimiento",
                        "Actual: " + perfProfileLabel(PatchLabPrefs.getPerfProfile())
                                + " · " + PerformanceEngine.getLiveStatusSummary(),
                        new Runnable() { @Override public void run() { showPerfProfileDialog(ctx, refresh); } })
                .toggle("perf_engine", "perf", "Optimización de memoria (RAM y caché)",
                        "Escala la caché de Glide y pool de bitmaps según perfil y RAM del equipo",
                        "perf_memory_opt", true)
                .action("perf_engine", "repeat", PatchLabPrefs.tr("Optimizar memoria ahora"),
                        PatchLabPrefs.tr("Libera cachés de imágenes, RYD, Smart Feed y archivos temporales"),
                        new Runnable() { @Override public void run() {
                            String res = PerformanceEngine.optimizeMemoryNow(ctx);
                            Toast.makeText(ctx, res, Toast.LENGTH_LONG).show();
                            refresh.run();
                        } })
                .toggle("perf_engine", "perf", "Optimización de CPU y batería",
                        "Ajusta hilos Cronet y omite telemetría de red por petición",
                        "perf_cpu_battery_opt", true)
                .toggle("remove_ads", "sponsor", "Bloqueo de anuncios",
                        "Elimina anuncios de video, feed, banners y WebViews publicitarios",
                        "block_ads", true)
        );

        // 6. Red y conectividad
        groups.add(new SettingGroup(PatchLabPrefs.tr("Red y conectividad"), "network")
                .toggle("perf_engine", "network", "Optimización de red",
                        "Filtra hints publicitarios/telemetría en Cronet y acelera recuperación de red",
                        "perf_network_opt", true)
                .toggle("perf_engine", "network", PatchLabPrefs.tr("Caché HTTP en disco (Cronet)"),
                        PatchLabPrefs.tr("Acelera carga de miniaturas y feeds reduciendo tráfico repetido"),
                        "perf_http_cache", true)
                .toggle("perf_engine", "network", "Habilitar QUIC / HTTP3",
                        "Configuración opcional de QUIC en CronetEngine",
                        "perf_quic_enabled", true)
                .toggle("perf_engine", "network", "Smart Buffer adaptativo",
                        "Búfer independiente Wi-Fi vs datos móviles con control de memoria",
                        "perf_smart_buffer", true)
                .action("perf_engine", "network", "Configurar tamaños de búfer",
                        "Wi-Fi: " + (PatchLabPrefs.getInt("buf_wifi_min_ms", 18000) / 1000) + "-"
                                + (PatchLabPrefs.getInt("buf_wifi_max_ms", 50000) / 1000) + "s | Móvil: "
                                + (PatchLabPrefs.getInt("buf_mobile_min_ms", 12000) / 1000) + "-"
                                + (PatchLabPrefs.getInt("buf_mobile_max_ms", 30000) / 1000) + "s",
                        new Runnable() { @Override public void run() { showBufferDialog(ctx, refresh); } })
        );

        // 7. Personalización del feed
        groups.add(new SettingGroup(PatchLabPrefs.tr("Personalización del feed"), "filter")
                .toggle("smart_feed", "filter", "Activar Smart Feed",
                        "Filtra el feed sin afectar navegación ni controles del reproductor",
                        "smart_feed_enabled", false, new CompoundButton.OnCheckedChangeListener() {
                            @Override public void onCheckedChanged(CompoundButton b, boolean c) {
                                SmartFeedEngine.invalidateCache();
                            }
                        })
                .action("smart_feed", "layers", "Perfiles de feed",
                        "Actual: " + PatchLabPrefs.getString("smart_feed_profile", "default"),
                        new Runnable() { @Override public void run() { showFeedProfileDialog(ctx, refresh); } })
                .action("smart_feed", "filter", "Bloqueo de palabras clave",
                        "Oculta tarjetas del feed que coincidan con tus palabras clave",
                        new Runnable() { @Override public void run() {
                            showMultilinePrefDialog(ctx, "Palabras clave bloqueadas",
                                    "Una palabra clave por línea.", "smart_feed_keywords",
                                    new Runnable() { @Override public void run() { SmartFeedEngine.invalidateCache(); } });
                        } })
                .action("smart_feed", "filter", "Bloqueo local de canales",
                        "Lista local de canales a ocultar en el feed",
                        new Runnable() { @Override public void run() {
                            showMultilinePrefDialog(ctx, "Canales bloqueados (local)",
                                    "Un nombre o identificador de canal por línea.", "smart_feed_channels",
                                    new Runnable() { @Override public void run() { SmartFeedEngine.invalidateCache(); } });
                        } })
                .toggle("smart_feed", "video", "Ocultar videos vistos",
                        "Oculta tarjetas con barra de progreso de video ya visto",
                        "smart_feed_hide_watched", false)
                .toggle("smart_feed", "repeat", "Ocultar contenido repetido",
                        "Evita tarjetas duplicadas durante la misma sesión",
                        "smart_feed_hide_repeats", false)
                .toggle("smart_feed", "filter", "Ocultar Mixes y publicaciones de comunidad",
                        "Reduce ruido en la pantalla de inicio",
                        "smart_feed_hide_mixes", false)
                .action("custom_filter", "filter", "Filtros personalizados Litho",
                        "Oculta componentes cuya ruta contiene el texto que elijas",
                        new Runnable() { @Override public void run() { CustomFilterDialog.show(ctx); } })
        );

        // 8. Shorts
        groups.add(new SettingGroup(PatchLabPrefs.tr("Shorts"), "shorts")
                .toggle("bottom_bar", "shorts", "Ocultar pestaña Shorts",
                        "Oculta el acceso a Shorts en la barra inferior",
                        "hide_shorts_tab", true)
                .toggle("hide_shorts", "shorts", "Ocultar Shorts en el feed",
                        "Oculta estantes de Shorts y botones en listas",
                        "hide_shorts", true)
                .toggle("smart_feed", "shorts", "Bloqueo avanzado de estantes Shorts",
                        "Filtra estantes y tarjetas Shorts adicionales mediante Smart Feed",
                        "smart_feed_hide_shorts_shelves", false)
        );

        // 9. Valoraciones y Return YouTube Dislike
        groups.add(new SettingGroup(PatchLabPrefs.tr("Valoraciones y Return YouTube Dislike"), "thumbs")
                .toggle("ryd", "thumbs", "Activar Return YouTube Dislike",
                        "Muestra estimaciones de dislikes vía API pública de RYD (sin datos personales)",
                        "ryd_enabled", true)
                .toggle("ryd", "thumbs", "Mostrar contador de likes",
                        "Muestra likes oficiales cuando existen o respaldo de RYD",
                        "ryd_show_likes", true)
                .toggle("ryd", "thumbs", "Mostrar contador de dislikes (estimado)",
                        "Identifica claramente los dislikes como estimaciones de RYD",
                        "ryd_show_dislikes", true)
                .toggle("ryd", "thumbs", "Mostrar números completos",
                        "Activado: 125.482 · Desactivado: formato abreviado 125,5 K",
                        "ryd_full_numbers", true)
                .toggle("ryd", "thumbs", "Mostrar porcentaje de aprobación",
                        "Añade el porcentaje estimado junto al contador de No me gusta",
                        "ryd_show_percent", false)
                .toggle("ryd", "thumbs", "Mostrar barra de valoraciones",
                        "Línea sutil de proporción en el borde inferior del botón",
                        "ryd_show_ratio_bar", false)
                .action("ryd", "backup", "Configurar TTL de caché RYD",
                        "TTL actual: " + PatchLabPrefs.getRydCacheTtlMin() + " min · En memoria: "
                                + RydEngine.getCacheSize() + " videos",
                        new Runnable() { @Override public void run() { showRydTtlDialog(ctx, refresh); } })
                .action("ryd", "repeat", "Limpiar caché de valoraciones",
                        "Borra la caché local de RYD por ID de video",
                        new Runnable() { @Override public void run() {
                            RydEngine.clearCache();
                            Toast.makeText(ctx, "Caché de Return YouTube Dislike limpiada", Toast.LENGTH_SHORT).show();
                            refresh.run();
                        } })
        );

        // 10. SponsorBlock
        groups.add(new SettingGroup(PatchLabPrefs.tr("SponsorBlock"), "sponsor")
                .toggle("sponsorblock", "sponsor", "Activar SponsorBlock",
                        "Omite segmentos patrocinados reportados por la comunidad",
                        "sb_enabled", true)
                .toggle("sponsorblock", "sponsor", "Omitir patrocinadores",
                        "Salta menciones pagadas y segmentos promocionales",
                        "sb_sponsor", true)
                .toggle("sponsorblock", "sponsor", "Omitir autopromoción",
                        "Salta anuncios de mercancía o proyectos propios",
                        "sb_selfpromo", true)
                .toggle("sponsorblock", "sponsor", "Omitir intros / intermedios",
                        "Salta pausas o animaciones introductorias",
                        "sb_intro", false)
                .toggle("sponsorblock", "sponsor", "Omitir outros y créditos",
                        "Salta pantallas finales de cierre",
                        "sb_outro", false)
                .toggle("sponsorblock", "sponsor", "Omitir recordatorios de suscripción",
                        "Salta llamados a dar like y suscribirse",
                        "sb_interaction", false)
                .toggle("sponsorblock", "audio", PatchLabPrefs.tr("Omitir secciones no musicales"),
                        PatchLabPrefs.tr("Salta intros, pausas y partes no musicales en videos de música"),
                        "sb_music_offtopic", false)
                .toggle("sponsorblock", "info", "Mostrar aviso al omitir",
                        "Muestra notificación breve cuando se salta un segmento",
                        "sb_toast", true)
        );

        // 11. Privacidad
        groups.add(new SettingGroup(PatchLabPrefs.tr("Privacidad"), "privacy")
                .toggle("privacy", "privacy", "Limpiar enlaces al compartir",
                        "Elimina parámetros de rastreo (?si=...) de URLs compartidas",
                        "clean_share_links", true)
                .toggle("privacy", "privacy", "Evitar redirecciones de YouTube",
                        "Abre enlaces externos directamente sin pasar por youtube.com/redirect",
                        "bypass_redirect", true)
        );

        // 13. Copias de seguridad
        groups.add(new SettingGroup(PatchLabPrefs.tr("Copias de seguridad"), "backup")
                .action(null, "backup", "Exportar configuraciones (JSON)",
                        "Copia tus preferencias al portapapeles (excluye API keys y credenciales)",
                        new Runnable() { @Override public void run() {
                            String json = PatchLabPrefs.exportSettingsJson();
                            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
                            if (cm != null) {
                                cm.setPrimaryClip(ClipData.newPlainText("PatchLab Backup", json));
                                Toast.makeText(ctx, "Copia JSON exportada al portapapeles (sin credenciales)", Toast.LENGTH_LONG).show();
                            }
                        } })
                .action(null, "backup", "Importar configuraciones (JSON)",
                        "Restaura preferencias desde una copia JSON previa",
                        new Runnable() { @Override public void run() { showImportDialog(ctx, refresh); } })
                .action(null, "repeat", "Restaurar valores predeterminados",
                        "Reinicia todas las opciones de PatchLab (las API keys se gestionan por separado)",
                        new Runnable() { @Override public void run() {
                            new AlertDialog.Builder(ctx)
                                    .setTitle("Restaurar predeterminados")
                                    .setMessage("¿Restablecer todas las preferencias de PatchLab a sus valores iniciales?")
                                    .setPositiveButton("Restaurar", new DialogInterface.OnClickListener() {
                                        @Override public void onClick(DialogInterface d, int w) {
                                            PatchLabPrefs.resetAllToDefaults();
                                            Toast.makeText(ctx, "Preferencias restauradas", Toast.LENGTH_SHORT).show();
                                            refresh.run();
                                        }
                                    })
                                    .setNegativeButton("Cancelar", null)
                                    .show();
                        } })
        );

        // 14. Configuración avanzada
        groups.add(new SettingGroup(PatchLabPrefs.tr("Configuración avanzada"), "advanced")
                .toggle(null, "advanced", "Activar funciones experimentales",
                        "Desactivado por defecto para máxima estabilidad",
                        "experimental_features", false)
                .toggle(null, "advanced", "Registro de depuración PatchLab",
                        "Emite métricas adicionales en Logcat sin datos sensibles",
                        "debug_logging", false)
        );

        // 15. Diagnóstico e información
        groups.add(new SettingGroup(PatchLabPrefs.tr("Diagnóstico e información"), "info")
                .action(null, "info", "Acerca de PatchLab",
                        "Versión v" + PatchLabPrefs.BUNDLE_VERSION + " · YouTube "
                                + PatchLabPrefs.getHostAppVersion(ctx),
                        new Runnable() { @Override public void run() { showAboutDialog(ctx); } })
                .action(null, "advanced", "Diagnóstico y registro de errores",
                        "RAM, estado de motores, parches instalados y trazas sanitizadas",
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

    private static void showThemeDialog(final Context ctx, final Dialog host) {
        final String[] labels = new String[]{"Oscuro (YouTube)", "AMOLED (#000000)", "Claro", "Seguir sistema"};
        final String[] values = new String[]{"dark", "amoled", "light", "system"};
        new AlertDialog.Builder(ctx)
                .setTitle("Tema de PatchLab")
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
        final String[] names = new String[]{"Azul PatchLab (#A8C7FA)", "Rojo YouTube (#FF4E45)", "Verde Menta (#6DD58C)", "Ámbar (#F5B971)", "Gris Neutro (#D0D5DD)"};
        final int[] colors = new int[]{0xFFA8C7FA, 0xFFFF4E45, 0xFF6DD58C, 0xFFF5B971, 0xFFD0D5DD};
        new AlertDialog.Builder(ctx)
                .setTitle("Color de acento")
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
                .setTitle("Cliente preferido")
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
        final String[] labels = new String[]{"Ahorro de batería", "Equilibrado (predeterminado)", "Máximo rendimiento", "Personalizado"};
        final String[] vals = new String[]{"battery", "balanced", "performance", "custom"};
        new AlertDialog.Builder(ctx)
                .setTitle("Perfil de rendimiento")
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int which) {
                        PerformanceEngine.applyProfile(vals[which]);
                        Toast.makeText(ctx, "Perfil aplicado: " + labels[which], Toast.LENGTH_SHORT).show();
                        refresh.run();
                    }
                }).show();
    }

    private static void showBufferDialog(final Context ctx, final Runnable refresh) {
        final String[] presets = new String[]{
                "Ahorro de datos (Wi-Fi 12-35s · Móvil 8-20s)",
                "Equilibrado (Wi-Fi 18-50s · Móvil 12-30s)",
                "Conexión inestable (Wi-Fi 25-65s · Móvil 18-45s)",
        };
        final int[][] vals = new int[][]{
                {12000, 35000, 8000, 20000},
                {18000, 50000, 12000, 30000},
                {25000, 65000, 18000, 45000},
        };
        new AlertDialog.Builder(ctx)
                .setTitle("Smart Buffer (Wi-Fi / Móvil)")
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
                .setTitle("Velocidad personalizada")
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        AdvancedPlayerController.setPreferredPlaybackSpeed(vals[w]);
                        refresh.run();
                    }
                }).show();
    }

    private static void showLoopAbDialog(final Context ctx, final Runnable refresh) {
        String[] opts = new String[]{"Marcar punto A (tiempo actual)", "Marcar punto B (activar bucle)", "Desactivar bucle A-B"};
        new AlertDialog.Builder(ctx)
                .setTitle("Repetición A-B (" + AdvancedPlayerController.getLoopAbStatus() + ")")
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
        items.add("+ Guardar marcador en " + AdvancedPlayerController.formatTime(AdvancedPlayerController.getCurrentPosMs()));
        for (AdvancedPlayerController.Bookmark bm : list) {
            items.add(AdvancedPlayerController.formatTime(bm.timeMs) + " · " + bm.label);
        }
        if (!list.isEmpty()) items.add("Eliminar marcadores de este video");
        new AlertDialog.Builder(ctx)
                .setTitle("Marcadores (" + (vid != null ? vid : "sin video") + ")")
                .setItems(items.toArray(new String[0]), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        if (w == 0) {
                            boolean ok = AdvancedPlayerController.addBookmarkForCurrentVideo("");
                            Toast.makeText(ctx, ok ? "Marcador guardado" : "Abre un video primero", Toast.LENGTH_SHORT).show();
                        } else if (w <= list.size()) {
                            AdvancedPlayerController.requestSeekToMs(list.get(w - 1).timeMs);
                        } else {
                            AdvancedPlayerController.clearBookmarks(vid);
                            Toast.makeText(ctx, "Marcadores eliminados", Toast.LENGTH_SHORT).show();
                        }
                    }
                }).show();
    }

    private static void showSleepTimerDialog(final Context ctx, final Runnable refresh) {
        final String[] labels = new String[]{"Desactivar", "15 minutos", "30 minutos", "45 minutos", "60 minutos", "Al terminar el video"};
        final int[] mins = new int[]{0, 15, 30, 45, 60, -1};
        new AlertDialog.Builder(ctx)
                .setTitle("Temporizador de apagado")
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        if (mins[w] < 0) AdvancedPlayerController.setSleepTimerEndOfVideo();
                        else AdvancedPlayerController.setSleepTimerMinutes(mins[w]);
                        refresh.run();
                    }
                }).show();
    }

    private static void showAudioProfileDialog(final Context ctx, final Runnable refresh) {
        final String[] labels = new String[]{"Plano (Flat)", "Refuerzo de graves", "Voz / Podcast", "Cine", "Modo noche"};
        final String[] vals = new String[]{"flat", "bass", "vocal", "cinema", "night"};
        new AlertDialog.Builder(ctx)
                .setTitle("Perfiles de audio")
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
        String[] labels = new String[]{"60 Hz", "230 Hz", "910 Hz", "3.6 kHz", "14 kHz", "16 kHz", "18 kHz", "20 kHz", "Banda 9", "Banda 10"};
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
                .setTitle("Ecualizador (" + bands + " bandas)")
                .setView(sv)
                .setPositiveButton("Listo", null)
                .show();
    }

    private static void showBassBalanceDialog(final Context ctx, final Runnable refresh) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(ctx, 18), dp(ctx, 12), dp(ctx, 18), dp(ctx, 12));

        final TextView bLbl = new TextView(ctx);
        bLbl.setText("Refuerzo de graves: " + (PatchLabPrefs.getAudioBassBoost() / 10) + "%");
        box.addView(bLbl);
        SeekBar bSb = new SeekBar(ctx);
        bSb.setMax(800);
        bSb.setProgress(Math.min(800, PatchLabPrefs.getAudioBassBoost()));
        bSb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) {
                bLbl.setText("Refuerzo de graves: " + (p / 10) + "%");
                if (u) { PatchLabPrefs.setInt("audio_bass_boost", p); AudioEngine.applyCurrentSettings(); }
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        box.addView(bSb);

        final TextView balLbl = new TextView(ctx);
        balLbl.setText("Balance estéreo (I/D): " + Math.round(PatchLabPrefs.getAudioStereoBalance() * 100) + "%");
        box.addView(balLbl);
        SeekBar balSb = new SeekBar(ctx);
        balSb.setMax(200);
        balSb.setProgress(Math.round((PatchLabPrefs.getAudioStereoBalance() + 1f) * 100f));
        balSb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) {
                float val = (p - 100) / 100f;
                balLbl.setText("Balance estéreo (I/D): " + Math.round(val * 100) + "%");
                if (u) AudioEngine.setStereoBalance(val);
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        box.addView(balSb);

        new AlertDialog.Builder(ctx)
                .setTitle("Graves y balance estéreo")
                .setView(box)
                .setPositiveButton("Listo", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) { refresh.run(); }
                }).show();
    }

    private static void showFeedProfileDialog(final Context ctx, final Runnable refresh) {
        final String[] labels = new String[]{"Estándar (desactivado)", "Enfoque (sin vistos, repetidos ni Shorts)", "Estudio (limpio sin comunidad ni Shorts)"};
        final String[] vals = new String[]{"default", "focus", "study"};
        new AlertDialog.Builder(ctx)
                .setTitle("Perfiles de Smart Feed")
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        SmartFeedEngine.applyFeedProfile(vals[w]);
                        refresh.run();
                    }
                }).show();
    }

    private static void showRydTtlDialog(final Context ctx, final Runnable refresh) {
        final String[] labels = new String[]{"5 minutos", "10 minutos (recomendado)", "30 minutos", "60 minutos"};
        final int[] mins = new int[]{5, 10, 30, 60};
        new AlertDialog.Builder(ctx)
                .setTitle("TTL de caché Return YouTube Dislike")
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
                .setPositiveButton("Guardar", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        PatchLabPrefs.setString(prefKey, ed.getText().toString());
                        if (onSaved != null) onSaved.run();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private static void showImportDialog(final Context ctx, final Runnable refresh) {
        final EditText ed = new EditText(ctx);
        ed.setHint("Pega aquí el JSON exportado de PatchLab...");
        ed.setMinLines(5);
        new AlertDialog.Builder(ctx)
                .setTitle("Importar configuraciones")
                .setView(ed)
                .setPositiveButton("Importar", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        int n = PatchLabPrefs.importSettingsJson(ed.getText().toString());
                        Toast.makeText(ctx, n >= 0 ? ("Importadas " + n + " preferencias") : "JSON inválido", Toast.LENGTH_LONG).show();
                        refresh.run();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private static void showAboutDialog(final Context ctx) {
        String msg = "PatchLab para YouTube\n\n"
                + "Versión del bundle: v" + PatchLabPrefs.BUNDLE_VERSION + "\n"
                + "Versión de YouTube: " + PatchLabPrefs.getHostAppVersion(ctx) + "\n"
                + "Repositorio: " + PatchLabPrefs.REPO_URL + "\n"
                + "Compatibilidad: Morphe Patcher 2.4.0+ / Android 12L+ (API 32+)\n"
                + "Parches activos: " + PatchLabPrefs.getInstalledPatches().size() + "\n\n"
                + "Créditos y licencias:\n"
                + "• PatchLab (GPLv3 + Sección 7)\n"
                + "• Morphe (GPLv3)\n"
                + "• Return YouTube Dislike (API pública, cifras estimadas, GPLv3)\n"
                + "• SponsorBlock (API pública comunitaria)";
        new AlertDialog.Builder(ctx)
                .setTitle("Acerca de PatchLab")
                .setMessage(msg)
                .setPositiveButton("Cerrar", null)
                .show();
    }

    private static void showDiagnosticsDialog(final Context ctx) {
        final String report = PatchLabDiagnostics.buildDiagnosticReport(ctx)
                + "\n--- Último error registrado ---\n"
                + PatchLabDiagnostics.getLastCrashTrace(ctx);
        new AlertDialog.Builder(ctx)
                .setTitle("Diagnóstico de PatchLab")
                .setMessage(report)
                .setPositiveButton("Copiar informe", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(ClipData.newPlainText("PatchLab Diagnostics", report));
                            Toast.makeText(ctx, "Informe de diagnóstico copiado", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNeutralButton("Limpiar logs", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        PatchLabDiagnostics.clearCrashLogs(ctx);
                        Toast.makeText(ctx, "Registro de errores limpiado", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cerrar", null)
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
        if ("light".equals(mode)) return "Claro";
        if ("system".equals(mode)) return "Sistema";
        return "Oscuro (YouTube)";
    }

    private static String perfProfileLabel(String p) {
        if ("battery".equals(p)) return "Ahorro de batería";
        if ("performance".equals(p)) return "Máximo rendimiento";
        if ("custom".equals(p)) return "Personalizado";
        return "Equilibrado";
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