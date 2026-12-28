// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.extension.pixelcamera.SfSettingsActivity.java
package app.morphe.extension.pixelcamera;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

/**
 * Schermata "SF patches": interruttori e regolazioni delle patch Euthopiar della Pixel Camera.
 *
 * Si apre dall'icona "SF patches" nel cassetto delle app, oppure da shell:
 *   am start -n com.google.android.GoogleCameraEng/app.morphe.extension.pixelcamera.SfSettingsActivity
 * Per i test automatici accetta anche extra che cambiano un valore e chiudono la schermata, per esempio:
 *   ... --ez ai_enabled false --ei ai_strength 75 --ei ai_accelerator 1 --ez quit true
 * (chiavi: ai_enabled, ai_strength, ai_accelerator, zoom_ai, zoom_ai_threshold_x10, wb_force, wb_neutral,
 * viewer, tele_crop, zoom_ratio, physical_colors, tele_cfa (-1 auto, 0 RGGB, 1 GRBG, 2 GBRG, 3 BGGR); --ez reset true riporta tutto ai valori scelti in Morphe).
 * I valori interi fuori intervallo vengono limitati (ai_strength e wb_neutral 0-100, ai_accelerator 0-2,
 * zoom_ai_threshold_x10 15-100); chiavi sconosciute o di tipo sbagliato vengono ignorate con un avviso.
 * --ez dump true scrive in logcat (tag EuthopiarSF, righe "dump:") tutti i valori correnti.
 * Nei test aprire la fotocamera con am start -n .../com.android.camera.CameraLauncher, non con monkey:
 * questa schermata ha una sua icona nel cassetto, quindi monkey può aprire l'una o l'altra a caso.
 */
public class SfSettingsActivity extends Activity {
    private static final String TAG = "EuthopiarSF";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (applyExtras(getIntent())) {
            finish();
            return;
        }
        build();
    }

    /** Applica gli extra dell'intent; true se bisogna chiudere subito (extra "quit"). */
    private boolean applyExtras(Intent intent) {
        Bundle ex = intent == null ? null : intent.getExtras();
        if (ex == null) return false;
        if (ex.getBoolean("reset", false)) {
            SfSettings.resetAll();
            Log.i(TAG, "impostazioni riportate ai valori predefiniti");
        }
        for (String key : ex.keySet()) {
            Object v = ex.get(key);
            if (key.equals("quit") || key.equals("reset") || key.equals("dump")) continue;
            if (key.equals("offline_probe")) {
                final String dir = getExternalFilesDir(null) + "/offline_probe";
                new Thread(() -> Log.i(TAG, "prova servizio offline (dall'app):\n" + SfOfflineProbe.run(dir))).start();
                continue;
            }
            if (SfSettings.isString(key)) {
                if (!(v instanceof String)) {
                    Log.w(TAG, key + " ignorata: serve un testo (--es)");
                    continue;
                }
                SfSettings.put(key, v);
                Log.i(TAG, key + " = \"" + v + "\"");
            } else if (SfSettings.isBool(key)) {
                if (!(v instanceof Boolean)) {
                    Log.w(TAG, key + " ignorata: serve un booleano (--ez)");
                    continue;
                }
                SfSettings.put(key, v);
                Log.i(TAG, key + " = " + v);
            } else if (SfSettings.range(key) != null) {
                if (!(v instanceof Integer)) {
                    Log.w(TAG, key + " ignorata: serve un intero (--ei)");
                    continue;
                }
                int[] r = SfSettings.range(key);
                int value = (Integer) v;
                int clamped = Math.max(r[0], Math.min(r[1], value));
                SfSettings.put(key, clamped);
                if (clamped != value) {
                    Log.w(TAG, key + " = " + clamped + " (richiesto " + value + ", limitato a " + r[0] + "-" + r[1] + ")");
                } else {
                    Log.i(TAG, key + " = " + value);
                }
            } else {
                Log.w(TAG, "chiave sconosciuta ignorata: " + key);
            }
        }
        if (ex.getBoolean("dump", false)) {
            // apply() aggiorna subito la copia in memoria: il dump mostra anche le modifiche appena fatte.
            for (String key : SfSettings.ALL_KEYS) Log.i(TAG, "dump: " + SfSettings.describe(key));
        }
        return ex.getBoolean("quit", false);
    }

    private void build() {
        int pad = dp(20);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF121212);
        scroll.setFitsSystemWindows(true);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(pad, pad, pad, pad);
        scroll.addView(list);

        TextView title = text("SF patches", 26, true);
        list.addView(title);
        list.addView(text("Le modifiche valgono subito per i nuovi scatti. Riapri la fotocamera se una non si applica.", 13, false));

        section(list, "Miglioramento AI");
        toggle(list, "AI attiva", "Rete neurale dopo HDR+ (rumore e bordi).", SfSettings.AI_ENABLED, true);
        slider(list, "Forza AI", SfSettings.AI_STRENGTH, AiEnhance.defaultStrength(), 0, 100, "%");
        accelerator(list);
        toggle(list, "Zoom AI", "Ricostruzione più forte con lo zoom digitale.", SfSettings.ZOOM_AI, true);
        slider(list, "Zoom AI da (x10)", SfSettings.ZOOM_AI_THRESHOLD, 30, 15, 100, "");

        section(list, "Colori");
        toggle(list, "Colori dall'obiettivo che scatta", "HDR+ usa la calibrazione colore vera dell'obiettivo (principale, grandangolo o tele) invece dei dati generici della camera 0.", SfSettings.PHYSICAL_COLORS, true);
        teleCfa(list);
        toggle(list, "Calibrazione colore OnePlus", "Usa matrici di conversione colore calcolate dalla calibrazione OnePlus di ogni obiettivo (il driver ne dichiara una generica uguale per tutti).", SfSettings.OP_CALIBRATION, true);
        cfaChoice(list, "Ordine colori della principale", SfSettings.CFA_CAM2);
        cfaChoice(list, "Ordine colori del grandangolo", SfSettings.CFA_CAM3);
        toggle(list, "Scambia rosso e blu nel bianco", "Prova: inverte i guadagni rosso e blu del bilanciamento del driver.", SfSettings.WB_SWAP_RB, false);
        toggle(list, "Bianco del telefono", "Usa il bilanciamento del bianco del driver OnePlus.", SfSettings.WB_FORCE, true);
        slider(list, "Correzione verso il neutro", SfSettings.WB_NEUTRAL, WhiteBalance.defaultStrength(), 0, 100, "%");

        section(list, "Zoom");
        toggle(list, "Ritaglio corretto per il tele", "Evita lo zoom applicato due volte sul teleobiettivo.", SfSettings.TELE_CROP, true);
        toggle(list, "Zoom come OnePlus (sperimentale)", "Chiede lo zoom al driver come l'app OnePlus: sceglie lui l'obiettivo e ritaglia la tele nel modo giusto. Riapri la fotocamera dopo il cambio.", SfSettings.ZOOM_RATIO, false);

        section(list, "Snapdragon (sperimentale)");
        toggle(list, "Sviluppo sul chip d'immagine (ISP)", "Il RAW fuso da HDR+ viene sviluppato dallo Spectra ISP con la taratura OnePlus (solo 1x a piena risoluzione). Usa i permessi di root: concedili alla Pixel Camera la prima volta. Attiva da sola la sessione come OnePlus.", SfSettings.ISP_ENABLED, false);
        toggle(list, "Sviluppo veloce", "A 1x il RAW del sensore viene preso nell'istante dello scatto e sviluppato subito dall'ISP, senza aspettare il RAW fuso di HDR+.", SfSettings.ISP_FAST, true);
        toggle(list, "Foto subito", "Con lo sviluppo veloce la foto va in galleria appena pronta (circa 2 s), senza aspettare HDR+. Quando HDR+ finisce, la sua foto prende la stessa immagine e la copia veloce viene tolta.", SfSettings.ISP_SAVE_NOW, false);
        toggle(list, "Tieni il DNG", "Non cancella il RAW fuso salvato per l'ISP.", SfSettings.ISP_KEEP_DNG, false);
        slider(list, "ISP fino a ISO (0 = sempre)", SfSettings.ISP_MAX_ISO, SfIsp.DEFAULT_MAX_ISO, 0, 20000, "");
        toggle(list, "Sessione come OnePlus", "Apre la fotocamera nella modalità del driver usata dall'app OnePlus (0x8001, modalità foto). Riapri la fotocamera dopo il cambio. Se non si apre più, spegnilo.", SfSettings.SNAPDRAGON_MODE, false);
        slider(list, "Modalità driver (avanzato, 0 = app)", SfSettings.SESSION_OP_MODE, 0, 0, 65535, "");

        section(list, "Prove (chiavi extra per il driver)");
        android.widget.EditText extra = new android.widget.EditText(this);
        extra.setText(SfSettings.string(SfSettings.EXTRA_KEYS, ""));
        extra.setHint("nome=i:valore;nome2=f:valore");
        extra.setTextColor(Color.WHITE);
        extra.setHintTextColor(0xFF757575);
        extra.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        extra.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(android.text.Editable s) {
                SfSettings.put(SfSettings.EXTRA_KEYS, s.toString().trim());
            }
        });
        list.addView(extra, new LinearLayout.LayoutParams(-1, -2));
        TextView eh = text("Aggiunte a ogni richiesta allo scatto. Tipi: i intero, f decimale, b byte, l long. Riapri la fotocamera dopo il cambio.", 12, false);
        eh.setTextColor(0xFF9E9E9E);
        list.addView(eh);

        // "Processing animation" (Osservatore foto TomtePhotoViewer) rimosso nel port: richiede l'APK già patchato
        // con le patch Pixel Camera di Akshayykadam, assente nell'APK alvo di questo repo.

        Button reset = new Button(this);
        reset.setText("Ripristina valori predefiniti");
        reset.setOnClickListener(v -> {
            SfSettings.resetAll();
            recreate();
        });
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
        rp.topMargin = dp(24);
        list.addView(reset, rp);

        setContentView(scroll);
    }

    private void section(LinearLayout list, String name) {
        TextView t = text(name, 15, true);
        t.setTextColor(0xFFA8C7FA);
        t.setPadding(0, dp(24), 0, dp(6));
        list.addView(t);
    }

    private void toggle(LinearLayout list, String name, String hint, String key, boolean def) {
        Switch s = new Switch(this);
        s.setText(name);
        s.setTextColor(Color.WHITE);
        s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        s.setChecked(SfSettings.bool(key, def));
        s.setOnCheckedChangeListener((b, checked) -> SfSettings.put(key, checked));
        s.setPadding(0, dp(8), 0, 0);
        list.addView(s, new LinearLayout.LayoutParams(-1, -2));
        TextView h = text(hint, 12, false);
        h.setTextColor(0xFF9E9E9E);
        list.addView(h);
    }

    private void slider(LinearLayout list, String name, String key, int def, int min, int max, String unit) {
        int value = SfSettings.integer(key, def);
        TextView label = text(name + ": " + value + unit, 15, false);
        label.setPadding(0, dp(12), 0, 0);
        list.addView(label);
        SeekBar bar = new SeekBar(this);
        bar.setMax(max - min);
        bar.setProgress(Math.max(0, Math.min(max - min, value - min)));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int v = progress + min;
                label.setText(name + ": " + v + unit);
                if (fromUser) SfSettings.put(key, v);
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        list.addView(bar, new LinearLayout.LayoutParams(-1, -2));
    }

    private void accelerator(LinearLayout list) {
        TextView label = text("Acceleratore AI", 15, false);
        label.setPadding(0, dp(12), 0, 0);
        list.addView(label);
        RadioGroup g = new RadioGroup(this);
        g.setOrientation(RadioGroup.HORIZONTAL);
        String[] names = {"NPU", "GPU", "CPU"};
        int current = SfSettings.integer(SfSettings.AI_ACCELERATOR, AiRunner.defaultPreferred());
        for (int i = 0; i < names.length; i++) {
            RadioButton r = new RadioButton(this);
            r.setText(names[i]);
            r.setTextColor(Color.WHITE);
            r.setId(View.generateViewId());
            final int value = i;
            r.setOnCheckedChangeListener((b, checked) -> { if (checked) SfSettings.put(SfSettings.AI_ACCELERATOR, value); });
            g.addView(r);
            if (i == current) r.setChecked(true);
        }
        list.addView(g);
        TextView h = text("Se non funziona si passa da solo al successivo. Riapri la fotocamera dopo il cambio.", 12, false);
        h.setTextColor(0xFF9E9E9E);
        list.addView(h);
    }

    private void cfaChoice(LinearLayout list, String title, String key) {
        TextView label = text(title, 15, false);
        label.setPadding(0, dp(12), 0, 0);
        list.addView(label);
        RadioGroup g = new RadioGroup(this);
        g.setOrientation(RadioGroup.HORIZONTAL);
        String[] names = {"Auto", "RGGB", "GRBG", "GBRG", "BGGR"};
        int current = SfSettings.integer(key, -1);
        for (int i = 0; i < names.length; i++) {
            RadioButton r = new RadioButton(this);
            r.setText(names[i]);
            r.setTextColor(Color.WHITE);
            r.setId(View.generateViewId());
            final int value = i - 1;
            r.setOnCheckedChangeListener((b, checked) -> { if (checked) SfSettings.put(key, value); });
            g.addView(r);
            if (value == current) r.setChecked(true);
        }
        list.addView(g);
    }

    private void teleCfa(LinearLayout list) {
        TextView label = text("Ordine colori della tele", 15, false);
        label.setPadding(0, dp(12), 0, 0);
        list.addView(label);
        RadioGroup g = new RadioGroup(this);
        g.setOrientation(RadioGroup.HORIZONTAL);
        String[] names = {"Auto", "RGGB", "GRBG", "GBRG", "BGGR"};
        int current = SfSettings.integer(SfSettings.TELE_CFA, -1);
        for (int i = 0; i < names.length; i++) {
            RadioButton r = new RadioButton(this);
            r.setText(names[i]);
            r.setTextColor(Color.WHITE);
            r.setId(View.generateViewId());
            final int value = i - 1;
            r.setOnCheckedChangeListener((b, checked) -> { if (checked) SfSettings.put(SfSettings.TELE_CFA, value); });
            g.addView(r);
            if (value == current) r.setChecked(true);
        }
        list.addView(g);
        TextView h = text("Se le foto della tele escono blu, prova un altro ordine. Auto usa quello dichiarato dal driver.", 12, false);
        h.setTextColor(0xFF9E9E9E);
        list.addView(h);
    }

    private TextView text(String s, int sp, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(Color.WHITE);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setGravity(Gravity.START);
        return t;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
