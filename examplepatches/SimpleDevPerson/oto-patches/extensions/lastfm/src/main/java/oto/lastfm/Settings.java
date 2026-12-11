package oto.lastfm;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public final class Settings {
    private static final String CARD_TAG = "oto.lastfm.settings";
    private static final String PAGE = "oto_lastfm_page";
    private static final int SETTINGS_CARD = 0x7f0d00ad;
    private static final int PAGE_HEADER = 0x7f0d00aa;
    private static final int PAGE_TITLE = 0x7f0a0227;
    private static final int PAGE_TAGLINE = 0x7f0a0226;
    private static final int PREFERENCE_TAG = 0x7f0a065b;
    private static final int ICON = 0x7f0a03b5;
    private static final int ICON_TILE = 0x7f0a03b6;
    private static final int TITLE = 0x7f0a03c5;
    private static final int SUMMARY = 0x7f0a03c1;
    // Last.fm brand mark from Simple Icons (lastdotfm.svg), with its original 24 × 24 viewBox.
    private static final String LAST_FM_MARK = "M10.584 17.21l-.88-2.392s-1.43 1.594-3.573 1.594c-1.897 0-3.244-1.649-3.244-4.288 0-3.382 1.704-4.591 3.381-4.591 2.42 0 3.189 1.567 3.849 3.574l.88 2.749c.88 2.666 2.529 4.81 7.285 4.81 3.409 0 5.718-1.044 5.718-3.793 0-2.227-1.265-3.381-3.63-3.931l-1.758-.385c-1.21-.275-1.567-.77-1.567-1.595 0-.934.742-1.484 1.952-1.484 1.32 0 2.034.495 2.144 1.677l2.749-.33c-.22-2.474-1.924-3.492-4.729-3.492-2.474 0-4.893.935-4.893 3.932 0 1.87.907 3.051 3.189 3.601l1.87.44c1.402.33 1.869.907 1.869 1.704 0 1.017-.99 1.43-2.86 1.43-2.776 0-3.93-1.457-4.59-3.464l-.907-2.75c-1.155-3.573-2.997-4.893-6.653-4.893C2.144 5.333 0 7.89 0 12.233c0 4.18 2.144 6.434 5.993 6.434 3.106 0 4.591-1.457 4.591-1.457z";
    private static final int TILE_SURFACE = 0x7f040179;
    private static final int ON_SURFACE = 0x7f04015e;
    private static final int BODY_TEXT = 0x7f150405;
    private static final int SETTINGS_HEADING = 0x7f0d00ab;
    private static final int SETTINGS_TOGGLE = 0x7f0d00b2;
    private static final int SETTINGS_ACTION = 0x7f0d00b3;
    private static final int SETTINGS_NOTICE = 0x7f0d00b0;
    private static final int SETTINGS_MARGIN = 0x7f070047;
    private static final int SUPPORTING = 0x7f0a03c2;
    private static final int TOGGLE = 0x7f0a03c3;
    private static final int VALUE = 0x7f0a03c7;
    private static final int NOTICE = 0x7f0a03ba;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private Settings() {}

    public static void addLastFmSection(LinearLayout categories, Object fragment) {
        if (categories.findViewWithTag(CARD_TAG) != null) return;
        for (int i = 0; i < categories.getChildCount(); i++) {
            if ("eyebrow_replay_gain".equals(categories.getChildAt(i).getTag(PREFERENCE_TAG))) {
                addLastFmCard(section(categories, "LAST.FM", i), fragment);
                return;
            }
        }
    }

    private static void addLastFmCard(LinearLayout parent, Object fragment) {
        Context context = parent.getContext();
        View card = LayoutInflater.from(context).inflate(SETTINGS_CARD, parent, false);
        card.setTag(CARD_TAG);
        TextView title = card.findViewById(TITLE);
        title.setText("Last.fm");
        ((TextView) card.findViewById(SUMMARY)).setText("Account e scrobbling");
        ImageView icon = card.findViewById(ICON);
        card.findViewById(ICON_TILE).setBackground(surface(themeColor(context, TILE_SURFACE), dp(context, 14)));
        drawLastFmMark(icon);
        card.setOnClickListener(view -> openPage(context, fragment));
        card.setFocusable(true);

        parent.addView(card, 0);
    }

    private static void drawLastFmMark(ImageView icon) {
        try {
            Class<?> parser = Class.forName("р͞", false, Settings.class.getClassLoader());
            Path mark = (Path) parser.getMethod("a\u0311", String.class).invoke(null, LAST_FM_MARK);
            int pixels = dp(icon.getContext(), 22);
            Bitmap bitmap = Bitmap.createBitmap(pixels, pixels, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            canvas.scale(pixels / 24f, pixels / 24f);
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setColor(Color.WHITE);
            canvas.drawPath(mark, paint);
            icon.setImageBitmap(bitmap);
        } catch (ReflectiveOperationException error) {
            android.util.Log.w("OtoLastFm", "Impossibile disegnare il marchio Last.fm", error);
        }
    }

    private static void openPage(Context context, Object fragment) {
        try {
            Class<?> type = fragment.getClass();
            ClassLoader loader = type.getClassLoader();
            Object parent = type.getMethod("requireParentFragment").invoke(fragment);
            Bundle parentArgs = (Bundle) parent.getClass().getMethod("getArguments").invoke(parent);
            Object feature = parentArgs.getSerializable("subSetting");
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
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            message(context, "Impossibile aprire le impostazioni Last.fm.");
        }
    }

    private static GradientDrawable surface(int color, float radius) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(radius);
        return background;
    }

    public static boolean showPage(LinearLayout content, Bundle arguments) {
        if (arguments == null || !PAGE.equals(arguments.getString("highlightKey"))) return false;
        Context context = content.getContext();
        View header = LayoutInflater.from(context).inflate(PAGE_HEADER, content, false);
        TextView title = header.findViewById(PAGE_TITLE);
        title.setText("Last.fm");
        title.setAccessibilityHeading(true);
        header.findViewById(PAGE_TAGLINE).setVisibility(View.GONE);
        content.addView(header);

        LastFm manager = LastFm.get(context);
        LinearLayout accountControls = new LinearLayout(context);
        accountControls.setOrientation(LinearLayout.VERTICAL);
        content.addView(accountControls);
        showAccount(accountControls, manager);
        options(content, manager);
        manager.database.execute(() -> MAIN.post(() -> {
            if (accountControls.isAttachedToWindow()) showAccount(accountControls, manager);
        }));
        return true;
    }

    private static void showAccount(LinearLayout controls, LastFm manager) {
        controls.removeAllViews();
        Context context = controls.getContext();
        LastFm.Account active = manager.account;
        Runnable refresh = () -> {
            if (controls.isAttachedToWindow()) showAccount(controls, manager);
        };
        LinearLayout account = section(controls, "Account");
        View link = action(account, active.linked() ? "Cambia account" : "Collega account", "",
                active.linked() ? active.user : "Nessun account collegato");
        link.setOnClickListener(view -> {
            if (validKeys(active.apiKey, active.secret)) connect(context, manager, refresh);
            else configureApi(context, manager, () -> {
                refresh.run();
                connect(context, manager, refresh);
            });
        });
        if (!active.linked()) {
            View api = action(account, "Configura API Last.fm", "",
                    validKeys(active.apiKey, active.secret) ? "Credenziali salvate" : "Configurazione iniziale");
            api.setOnClickListener(view -> configureApi(context, manager, refresh));
        }
        toggle(account, "Scrobbling", active.enabled, active.linked(), (button, checked) -> manager.database.execute(() -> {
            LastFm.Account current = manager.account;
            if (!current.linked() || !current.id().equals(active.id())) return;
            try {
                manager.save(new LastFm.Account(current.apiKey, current.secret, current.user, current.session, checked));
            } catch (Exception ignored) {
                MAIN.post(() -> {
                    refresh.run();
                    message(context, "Impossibile salvare l’impostazione Last.fm.");
                });
            }
        }));
        if (active.linked()) {
            View unlink = action(account, "Scollega account", "", "");
            unlink.setOnClickListener(view -> manager.database.execute(() -> {
                LastFm.Account current = manager.account;
                if (!current.id().equals(active.id())) return;
                try {
                    manager.save(new LastFm.Account(current.apiKey, current.secret, "", "", false));
                    MAIN.post(refresh);
                } catch (Exception ignored) {
                    MAIN.post(() -> message(context, "Impossibile scollegare l’account Last.fm."));
                }
            }));
        }
    }

    private static void options(LinearLayout form, LastFm manager) {
        ScrobbleOptions options = manager.options;
        LinearLayout playback = section(form, "Riproduzione e preferiti");
        switchOption(playback, manager, "nowPlaying", "Invia il brano in riproduzione", options.nowPlaying);
        switchOption(playback, manager, "syncFavorites", "Sincronizza i preferiti con Last.fm", options.syncFavorites);
        LinearLayout thresholds = section(form, "Quando inviare uno scrobble");
        textOption(thresholds, manager, "minimumSeconds", "Durata minima del brano", Integer.toString(options.minimumSeconds), " s", 30, 3600);
        textOption(thresholds, manager, "delayPercent", "Percentuale ascoltata", Integer.toString(options.delayPercent), "%", 1, 100);
        textOption(thresholds, manager, "delaySeconds", "Secondi ascoltati", Integer.toString(options.delaySeconds), " s", 1, 3600);
        View notice = preference(thresholds, SETTINGS_NOTICE);
        ((TextView) notice.findViewById(NOTICE)).setText("Vale la prima soglia raggiunta, nel rispetto dei tempi minimi di Last.fm.");
        LinearLayout metadata = section(form, "Metadati");
        switchOption(metadata, manager, "cleanup", "Pulisci titoli, artisti e album", options.cleanup);
        textOption(metadata, manager, "regex", "Espressione regolare personalizzata", options.regex, "", 0, 0);
        switchOption(metadata, manager, "parseTitle", "Separa artista e brano dal titolo", options.parseTitle);
        switchOption(metadata, manager, "fillAlbum", "Cerca l’album mancante su Last.fm", options.fillAlbum);
    }

    private static LinearLayout section(LinearLayout page, String label) {
        return section(page, label, page.getChildCount());
    }

    private static LinearLayout section(LinearLayout page, String label, int index) {
        Context context = page.getContext();
        TextView title = (TextView) LayoutInflater.from(context).inflate(SETTINGS_HEADING, page, false);
        title.setText(label);
        title.setAccessibilityHeading(true);
        page.addView(title, index);
        LinearLayout group = new LinearLayout(context);
        group.setSaveFromParentEnabled(false);
        group.setOrientation(LinearLayout.VERTICAL);
        group.setBackground(surface(themeColor(context, 0x7f04017a), dp(context, 24)));
        group.setClipToOutline(true);
        int margin = context.getResources().getDimensionPixelSize(SETTINGS_MARGIN);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMarginStart(margin);
        params.setMarginEnd(margin);
        page.addView(group, index + 1, params);
        return group;
    }

    private static View preference(LinearLayout group, int layout) {
        Context context = group.getContext();
        if (group.getChildCount() > 0) {
            View divider = new View(context);
            divider.setBackgroundColor(themeColor(context, ON_SURFACE));
            divider.setAlpha(.12f);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, 1);
            params.setMarginStart(dp(context, 16));
            group.addView(divider, params);
        }
        View row = LayoutInflater.from(context).inflate(layout, group, false);
        group.addView(row);
        return row;
    }

    private static View action(LinearLayout group, String label, String value, String supporting) {
        View row = preference(group, SETTINGS_ACTION);
        ((TextView) row.findViewById(TITLE)).setText(label);
        ((TextView) row.findViewById(VALUE)).setText(value);
        TextView subtitle = row.findViewById(SUPPORTING);
        subtitle.setText(supporting);
        subtitle.setVisibility(supporting.isEmpty() ? View.GONE : View.VISIBLE);
        return row;
    }

    private static void toggle(LinearLayout group, String label, boolean checked, boolean enabled,
                               CompoundButton.OnCheckedChangeListener listener) {
        View row = preference(group, SETTINGS_TOGGLE);
        ((TextView) row.findViewById(TITLE)).setText(label);
        row.findViewById(SUPPORTING).setVisibility(View.GONE);
        CompoundButton control = row.findViewById(TOGGLE);
        control.setChecked(checked);
        control.setEnabled(enabled);
        control.setOnCheckedChangeListener(listener);
        control.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.setContentDescription(label);
        row.setEnabled(enabled);
        row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName("android.widget.Switch");
                info.setCheckable(true);
                info.setChecked(control.isChecked());
            }
        });
        if (enabled) row.setOnClickListener(view -> control.toggle());
        else row.setAlpha(.55f);
    }

    private static void switchOption(LinearLayout form, LastFm manager, String key, String label, boolean checked) {
        toggle(form, label, checked, true, (view, enabled) -> manager.setOption(key, enabled));
    }

    private static void textOption(LinearLayout form, LastFm manager, String key, String label, String value, String unit,
                                   int min, int max) {
        Context context = form.getContext();
        View row = action(form, label, optionValue(value, unit), "");
        TextView summary = row.findViewById(VALUE);
        String[] displayed = {value};
        row.setOnClickListener(clicked -> {
            LinearLayout input = form(context);
            boolean numeric = max > 0;
            EditText field = inputField(input, numeric ? InputType.TYPE_CLASS_NUMBER
                    : InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            field.setHint(numeric ? label : "Motivo da rimuovere");
            field.setSingleLine(true);
            field.setText(displayed[0]);
            AlertDialog editor = new AlertDialog.Builder(context).setTitle(label).setView(input)
                    .setNegativeButton("Annulla", null).setPositiveButton("Salva", null).show();
            editor.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(button -> {
                String text = field.getText().toString();
                if (numeric) {
                    try {
                        int number = Integer.parseInt(text.trim());
                        if (number < min || number > max) throw new NumberFormatException();
                        manager.setOption(key, number);
                        text = Integer.toString(number);
                    } catch (NumberFormatException ignored) {
                        field.setError("Inserisci un valore fra " + min + " e " + max);
                        return;
                    }
                } else {
                    try {
                        if (text.length() > 250) {
                            field.setError("Usa al massimo 250 caratteri");
                            return;
                        }
                        Pattern.compile(text);
                        manager.setOption(key, text);
                    } catch (PatternSyntaxException ignored) {
                        field.setError("L’espressione regolare contiene un errore");
                        return;
                    }
                }
                displayed[0] = text;
                summary.setText(optionValue(text, unit));
                editor.dismiss();
            });
        });
    }

    private static String optionValue(String value, String unit) {
        if (value.isEmpty()) return "";
        return unit.isEmpty() ? "Configurata" : value + unit;
    }

    private static void configureApi(Context context, LastFm manager, Runnable onSaved) {
        LinearLayout form = form(context);
        LastFm.Account before = manager.account;
        if (before.linked()) return;
        addText(form, "Last.fm richiede una chiave API e un segreto per autorizzare Oto Music. "
                + "Questa configurazione resta salvata sul dispositivo.", BODY_TEXT);
        EditText key = credential(form, "Chiave API", InputType.TYPE_TEXT_VARIATION_PASSWORD);
        EditText secret = credential(form, "Segreto condiviso", InputType.TYPE_TEXT_VARIATION_PASSWORD);
        key.setText(before.apiKey);
        secret.setText(before.secret);
        AlertDialog dialog = new AlertDialog.Builder(context).setTitle("Configura API Last.fm").setView(scroll(form))
                .setNegativeButton("Annulla", null).setNeutralButton("Crea chiave", null)
                .setPositiveButton("Salva", null).show();
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(view -> {
            try {
                context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.last.fm/api/account/create")));
            } catch (RuntimeException ignored) {
                message(context, "Impossibile aprire il browser.");
            }
        });
        Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        save.setOnClickListener(view -> {
            String apiKey = key.getText().toString().trim();
            String sharedSecret = secret.getText().toString().trim();
            if (!validKeys(apiKey, sharedSecret)) {
                EditText invalid = apiKey.matches("[a-fA-F0-9]{32}") ? secret : key;
                invalid.setError("Inserisci 32 caratteri esadecimali.");
                invalid.requestFocus();
                return;
            }
            save.setEnabled(false);
            manager.database.execute(() -> {
                try {
                    if (manager.account != before) throw new IllegalStateException("Account changed");
                    manager.save(new LastFm.Account(apiKey, sharedSecret, "", "", false));
                    MAIN.post(() -> {
                        if (!dialog.isShowing()) return;
                        dialog.dismiss();
                        onSaved.run();
                    });
                } catch (Exception ignored) {
                    MAIN.post(() -> {
                        if (!dialog.isShowing()) return;
                        save.setEnabled(true);
                        message(context, "Impossibile salvare la configurazione API Last.fm.");
                    });
                }
            });
        });
    }

    private static void connect(Context context, LastFm manager, Runnable onLinked) {
        LinearLayout form = form(context);
        LastFm.Account before = manager.account;
        addText(form, "Accedi con l’e-mail o il nome utente di Last.fm.", BODY_TEXT);
        EditText login = credential(form, "E-mail o nome utente", InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText password = credential(form, "Password", InputType.TYPE_TEXT_VARIATION_PASSWORD);

        TextView notice = addText(form, "", BODY_TEXT);
        notice.setVisibility(View.GONE);
        notice.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);

        AlertDialog dialog = new AlertDialog.Builder(context).setTitle("Accedi a Last.fm").setView(scroll(form))
                .setNegativeButton("Annulla", null).setNeutralButton("Browser", null)
                .setPositiveButton("Accedi", null).show();
        AtomicBoolean dismissed = new AtomicBoolean();
        dialog.setOnDismissListener(ignored -> {
            dismissed.set(true);
            password.setText("");
        });
        Button signIn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        Button browser = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
        View.OnClickListener authorize = view -> {
            boolean direct = view == signIn;
            String username = login.getText().toString().trim();
            String pass = direct ? password.getText().toString() : "";
            if (direct && (username.isEmpty() || pass.isEmpty())) {
                EditText missing = username.isEmpty() ? login : password;
                missing.setError(username.isEmpty() ? "Inserisci l’e-mail o il nome utente" : "Inserisci la password");
                missing.requestFocus();
                return;
            }
            signIn.setEnabled(false);
            browser.setEnabled(false);
            notice.setText(direct ? "Accesso in corso…" : "Apertura di Last.fm…");
            notice.setVisibility(View.VISIBLE);
            manager.network.execute(() -> {
                try {
                    if (direct) {
                        LastFmClient.Session session = before.client().mobileSession(username, pass);
                        saveSession(context, manager, before, session, dialog, dismissed, onLinked);
                        return;
                    }
                    String token = before.client().token();
                    MAIN.post(() -> {
                        if (!dialog.isShowing()) return;
                        Uri url = Uri.parse("https://www.last.fm/api/auth/").buildUpon()
                                .appendQueryParameter("api_key", before.apiKey).appendQueryParameter("token", token).build();
                        try {
                            context.startActivity(new Intent(Intent.ACTION_VIEW, url));
                            dialog.dismiss();
                            finish(context, manager, before, token, onLinked);
                        } catch (RuntimeException ignored) {
                            signIn.setEnabled(true);
                            browser.setEnabled(true);
                            notice.setText("Impossibile aprire il browser.");
                        }
                    });
                } catch (Exception error) {
                    MAIN.post(() -> {
                        if (!dialog.isShowing()) return;
                        signIn.setEnabled(true);
                        browser.setEnabled(true);
                        notice.setText(loginError(error));
                    });
                }
            });
        };
        signIn.setOnClickListener(authorize);
        browser.setOnClickListener(authorize);
    }

    private static boolean validKeys(String key, String secret) {
        return key.matches("[a-fA-F0-9]{32}") && secret.matches("[a-fA-F0-9]{32}");
    }

    private static String loginError(Exception error) {
        if (error instanceof LastFmClient.ApiError) {
            int code = ((LastFmClient.ApiError) error).code;
            if (code == 4) return "Accesso rifiutato. Controlla le credenziali dell’account oppure usa Browser.";
            if (code == 10 || code == 13 || code == 26) return "Controlla la chiave e il segreto API Last.fm.";
        }
        return "Impossibile collegarsi a Last.fm. Controlla la connessione e riprova.";
    }

    private static void finish(Context context, LastFm manager, LastFm.Account before,
                               String token, Runnable onLinked) {
        AlertDialog dialog = new AlertDialog.Builder(context).setTitle("Completa il collegamento")
                .setMessage("Autorizza l’app nel browser, poi torna in Oto Music e conferma.")
                .setNegativeButton("Annulla", null).setPositiveButton("Conferma collegamento", null).show();
        AtomicBoolean dismissed = new AtomicBoolean();
        dialog.setOnDismissListener(ignored -> dismissed.set(true));
        Button confirm = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        confirm.setOnClickListener(view -> {
            confirm.setEnabled(false);
            manager.network.execute(() -> {
                try {
                    LastFmClient.Session session = before.client().session(token);
                    saveSession(context, manager, before, session, dialog, dismissed, onLinked);
                } catch (Exception ignored) {
                    confirm.post(() -> {
                        confirm.setEnabled(true);
                        if (dialog.isShowing()) message(context, "Sessione non ottenuta. Completa l’autorizzazione nel browser e riprova.");
                    });
                }
            });
        });
    }

    private static void saveSession(Context context, LastFm manager, LastFm.Account before,
                                    LastFmClient.Session session, AlertDialog dialog, AtomicBoolean dismissed, Runnable onLinked) {
        manager.database.execute(() -> {
            if (dismissed.get()) return;
            try {
                if (manager.account != before) throw new IllegalStateException("Account changed");
                boolean keepEnabled = before.enabled && session.name.equalsIgnoreCase(before.user);
                manager.save(new LastFm.Account(before.apiKey, before.secret, session.name, session.key, keepEnabled));
                MAIN.post(() -> {
                    if (!dialog.isShowing()) return;
                    dialog.dismiss();
                    onLinked.run();
                });
            } catch (Exception ignored) {
                MAIN.post(() -> {
                    if (!dialog.isShowing()) return;
                    dialog.dismiss();
                    message(context, "Impossibile salvare l’account. Avvia un nuovo collegamento.");
                });
            }
        });
    }

    private static LinearLayout form(Context context) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(context, 24);
        layout.setPadding(padding, padding / 2, padding, padding / 2);
        return layout;
    }

    private static ScrollView scroll(View content) {
        ScrollView view = new ScrollView(content.getContext());
        view.addView(content);
        return view;
    }

    private static TextView addText(LinearLayout form, String text, int appearance) {
        TextView view = new TextView(form.getContext());
        view.setTextAppearance(appearance);
        view.setText(text);
        form.addView(view);
        return view;
    }

    private static EditText credential(LinearLayout form, String label, int variation) {
        TextView fieldLabel = addText(form, label, BODY_TEXT);
        Context context = form.getContext();
        fieldLabel.setPaddingRelative(0, dp(context, 10), 0, dp(context, 4));
        EditText value = inputField(form, InputType.TYPE_CLASS_TEXT | variation);
        fieldLabel.setLabelFor(value.getId());
        value.setHint(label);
        return value;
    }

    private static EditText inputField(LinearLayout form, int inputType) {
        Context context = form.getContext();
        EditText value = new EditText(context);
        value.setId(View.generateViewId());
        value.setSingleLine(true);
        value.setSaveEnabled(false);
        value.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        value.setInputType(inputType);
        value.setTextAppearance(BODY_TEXT);
        int inset = dp(context, 12);
        value.setPaddingRelative(inset, inset, inset, inset);
        value.setBackground(surface(themeColor(context, TILE_SURFACE), dp(context, 14)));
        form.addView(value);
        return value;
    }

    private static int themeColor(Context context, int attribute) {
        TypedArray array = context.obtainStyledAttributes(new int[]{attribute});
        int color = array.getColor(0, Color.TRANSPARENT);
        array.recycle();
        return color;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static void message(Context context, String text) {
        Toast.makeText(context, text, Toast.LENGTH_LONG).show();
    }
}
