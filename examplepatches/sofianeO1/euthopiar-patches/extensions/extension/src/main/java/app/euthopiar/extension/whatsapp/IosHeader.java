package app.euthopiar.extension.whatsapp;

import android.app.Activity;
import android.content.res.Resources;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;

/**
 * Barra in alto della schermata Chat di WhatsApp in stile iPhone.
 *
 * - Il titolo grande ("Chats") sta su una riga tutta sua, sotto le icone.
 * - Il pulsante "Nuova chat" (il tasto in basso a destra) diventa un'icona "+" nella barra in alto.
 *
 * WhatsApp mostra il suo titolo ("WhatsApp") in modi diversi a seconda della versione e delle
 * impostazioni del server: come testo a parte o come titolo della barra. Qui non lo si sposta:
 * viene reso invisibile e sotto le icone viene aggiunto un titolo nuovo.
 */
@SuppressWarnings("unused")
public final class IosHeader {

    private static final String TAG = "WhatsAppSF";

    /** Altezza della riga del titolo, in dp. Usata anche per spostare giù la lista delle chat. */
    public static final int TITLE_ROW_DP = 52;

    private static final String NEW_CHAT_ICON = "sf_ic_plus_circle";
    private static final String TITLE_TEXT = "sf_title_text";
    private static final String DEFAULT_TITLE = "Chats";
    private static final float DEFAULT_TITLE_SP = 32f;

    // Id fisso per il nostro titolo, così lo ritroviamo nella barra.
    private static final int SF_TITLE_ID = 0x5f0f1001;

    private static WeakReference<MenuItem> newChatItem = new WeakReference<>(null);
    private static WeakReference<TextView> hiddenTitle = new WeakReference<>(null);
    private static boolean fabHidden;
    private static ViewOutlineProvider fabOutline;
    private static int plusColor;

    private IosHeader() {
    }

    private static int dp(float value) {
        return Math.round(value * Resources.getSystem().getDisplayMetrics().density);
    }

    private static int id(Activity activity, String name, String type) {
        try {
            return activity.getResources().getIdentifier(name, type, activity.getPackageName());
        } catch (Throwable t) {
            return 0;
        }
    }

    /**
     * Come {@link #id}, ma se il nome non si trova usa l'id di WhatsApp 2.26.47.82,
     * perché WhatsApp può togliere i nomi delle risorse.
     */
    private static int id(Activity activity, String name, int knownId) {
        int found = id(activity, name, "id");
        return found != 0 ? found : knownId;
    }

    /**
     * Chiamato da ConversationsFragment: spazio in alto della lista delle chat.
     * Aggiunge l'altezza della riga del titolo, che sta sotto le icone.
     */
    public static int listTop(int original) {
        return original + dp(TITLE_ROW_DP);
    }

    /** Chiamato alla fine di HomeActivity.onCreate. */
    public static void onHomeCreated(final Activity activity) {
        try {
            final Ids ids = new Ids(activity);
            View decor = activity.getWindow().getDecorView();
            decor.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                @Override
                public boolean onPreDraw() {
                    try {
                        update(activity, ids);
                    } catch (Throwable t) {
                        Log.e(TAG, "Aggiornamento barra in alto non riuscito", t);
                    }
                    return true;
                }
            });
        } catch (Throwable t) {
            Log.e(TAG, "Barra in alto in stile iPhone non attivata", t);
        }
    }

    /** Chiamato alla fine di HomeActivity.onCreateOptionsMenu: aggiunge il "+" accanto alla fotocamera. */
    public static void onCreateOptionsMenu(final Activity activity, Menu menu) {
        try {
            if (menu == null) return;
            int iconId = id(activity, NEW_CHAT_ICON, "drawable");

            MenuItem item = menu.add(Menu.NONE, View.generateViewId(), 0, "Nuova chat");
            Drawable icon = null;
            if (iconId != 0) {
                try {
                    icon = activity.getDrawable(iconId);
                } catch (Throwable ignored) {
                }
            }
            item.setIcon(icon != null ? icon.mutate() : new PlusCircle(dp(28)));
            item.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
            item.setVisible(chatsTitle(activity, new Ids(activity)) != null);
            item.setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
                @Override
                public boolean onMenuItemClick(MenuItem menuItem) {
                    openNewChat(activity);
                    return true;
                }
            });
            newChatItem = new WeakReference<>(item);
            plusColor = 0;
        } catch (Throwable t) {
            Log.e(TAG, "Pulsante + non aggiunto", t);
        }
    }

    private static void openNewChat(Activity activity) {
        Ids ids = new Ids(activity);
        View fab = ids.fab == 0 ? null : activity.findViewById(ids.fab);
        if (fab == null && ids.extendedFab != 0) fab = activity.findViewById(ids.extendedFab);
        if (fab != null) fab.performClick();
    }

    private static final class Ids {
        final int logoText;
        final int header;
        final int toolbarContainer;
        final int toolbar;
        final int fab;
        final int extendedFab;
        final int titleText;

        Ids(Activity activity) {
            logoText = id(activity, "toolbar_logo_text", 0x7f0b42c2);
            header = id(activity, "header", 0x7f0b1ed8);
            toolbarContainer = id(activity, "toolbar_container", 0x7f0b42bb);
            toolbar = id(activity, "toolbar", 0x7f0b42b5);
            fab = id(activity, "fab", 0x7f0b175c);
            extendedFab = id(activity, "extended_fab", 0x7f0b174e);
            titleText = id(activity, TITLE_TEXT, "string");
        }
    }

    /** Il "+" in un cerchio disegnato a mano, se l'icona delle risorse non si trova. */
    private static final class PlusCircle extends Drawable {
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final int size;

        PlusCircle(int size) {
            this.size = size;
            paint.setStyle(android.graphics.Paint.Style.STROKE);
            paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
            paint.setColor(0xFFFFFFFF);
        }

        @Override
        public void draw(android.graphics.Canvas canvas) {
            Rect b = getBounds();
            float unit = Math.min(b.width(), b.height()) / 24f;
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            paint.setStrokeWidth(1.6f * unit);
            canvas.drawCircle(cx, cy, 9.2f * unit, paint);
            canvas.drawLine(cx, cy - 4.4f * unit, cx, cy + 4.4f * unit, paint);
            canvas.drawLine(cx - 4.4f * unit, cy, cx + 4.4f * unit, cy, paint);
        }

        @Override
        public void setTint(int tintColor) {
            paint.setColor(tintColor);
            invalidateSelf();
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }

        @Override
        public int getIntrinsicWidth() {
            return size;
        }

        @Override
        public int getIntrinsicHeight() {
            return size;
        }
    }

    private static boolean isShown(View view) {
        return view != null && view.getVisibility() == View.VISIBLE && view.isAttachedToWindow();
    }

    /**
     * Il titolo "WhatsApp" della schermata Chat, se è quella mostrata adesso, altrimenti null.
     * Nelle altre schede (Aggiornamenti, Chiamate...) la barra mostra un altro titolo.
     */
    private static TextView chatsTitle(Activity activity, Ids ids) {
        // 1. Il testo "WhatsApp" a parte, se WhatsApp usa quello.
        View logo = ids.logoText == 0 ? null : activity.findViewById(ids.logoText);
        if (logo instanceof TextView && isShown(logo) && !TextUtils.isEmpty(((TextView) logo).getText())) {
            return (TextView) logo;
        }

        // 2. Il titolo della barra, se dice "WhatsApp" (il nome dell'app).
        View toolbar = ids.toolbar == 0 ? null : activity.findViewById(ids.toolbar);
        if (!(toolbar instanceof ViewGroup)) return null;
        CharSequence label = activity.getApplicationInfo().loadLabel(activity.getPackageManager());
        return findTitle((ViewGroup) toolbar, label);
    }

    private static boolean isAppName(CharSequence text, CharSequence label) {
        if (TextUtils.isEmpty(text)) return false;
        String value = text.toString().trim();
        return value.equals("WhatsApp") || value.equals("WhatsApp Business")
                || (label != null && value.equals(label.toString().trim()));
    }

    private static TextView findTitle(ViewGroup group, CharSequence label) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE) continue;
            if (child instanceof TextView) {
                if (child.getId() != SF_TITLE_ID && isAppName(((TextView) child).getText(), label)) {
                    return (TextView) child;
                }
            } else if (child instanceof ViewGroup && !child.getClass().getName().endsWith("ActionMenuView")) {
                TextView found = findTitle((ViewGroup) child, label);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void update(Activity activity, Ids ids) {
        View headerView = ids.header == 0 ? null : activity.findViewById(ids.header);
        View container = ids.toolbarContainer == 0 ? null : activity.findViewById(ids.toolbarContainer);
        if (!(headerView instanceof LinearLayout) || container == null) return;
        LinearLayout header = (LinearLayout) headerView;

        TextView ours = header.findViewById(SF_TITLE_ID);
        TextView original = chatsTitle(activity, ids);
        boolean chats = original != null;

        // Il titolo originale torna visibile appena non è più quello della schermata Chat.
        TextView previous = hiddenTitle.get();
        if (previous != null && previous != original && previous.getAlpha() == 0f) {
            previous.setAlpha(1f);
            hiddenTitle = new WeakReference<>(null);
        }

        if (chats) {
            if (ours == null) ours = createTitle(activity, ids, header, container);
            if (original.getAlpha() != 0f) original.setAlpha(0f);
            hiddenTitle = new WeakReference<>(original);
            if (ours.getVisibility() != View.VISIBLE) ours.setVisibility(View.VISIBLE);

            int color = original.getCurrentTextColor();
            if (ours.getCurrentTextColor() != color) ours.setTextColor(color);
            syncBackground(ours, container);
        } else if (ours != null && ours.getVisibility() != View.GONE) {
            ours.setVisibility(View.GONE);
        }

        MenuItem item = newChatItem.get();
        if (item != null && item.isVisible() != chats) item.setVisible(chats);

        // Il "+" prende lo stesso colore del titolo, come le altre icone.
        if (item != null && original != null && item.getIcon() != null) {
            int color = original.getCurrentTextColor();
            if (color != plusColor) {
                Drawable icon = item.getIcon().mutate();
                icon.setTint(color);
                item.setIcon(icon);
                plusColor = color;
            }
        }

        // Nella schermata Chat il tasto in basso a destra sparisce: ora c'è il "+" in alto.
        View fab = ids.fab == 0 ? null : activity.findViewById(ids.fab);
        if (fab != null) {
            if (chats && item != null) {
                if (!fabHidden || fab.isClickable()) {
                    fab.setClipBounds(new Rect());
                    if (fab.getOutlineProvider() != null) fabOutline = fab.getOutlineProvider();
                    fab.setOutlineProvider(null);
                    fab.setClickable(false);
                    fab.setLongClickable(false);
                    fab.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
                    fabHidden = true;
                }
            } else if (fabHidden) {
                fab.setClipBounds(null);
                fab.setOutlineProvider(fabOutline != null ? fabOutline : ViewOutlineProvider.BACKGROUND);
                fab.setClickable(true);
                fab.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
                fabHidden = false;
            }
        }
    }

    private static TextView createTitle(Activity activity, Ids ids, LinearLayout header, View container) {
        TextView title = new TextView(activity);
        title.setId(SF_TITLE_ID);
        CharSequence text = ids.titleText != 0 ? activity.getText(ids.titleText) : null;
        title.setText(TextUtils.isEmpty(text) ? DEFAULT_TITLE : text);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, DEFAULT_TITLE_SP);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.BOTTOM | Gravity.START);
        title.setIncludeFontPadding(false);
        title.setSingleLine(true);
        title.setPaddingRelative(dp(16), 0, dp(16), dp(6));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(TITLE_ROW_DP));
        header.addView(title, header.indexOfChild(container) + 1, params);
        return title;
    }

    // Stesso colore di sfondo della barra, così la lista scorre sotto il titolo senza vedersi.
    private static void syncBackground(TextView title, View container) {
        Drawable background = container.getBackground();
        if (background instanceof ColorDrawable) {
            int color = ((ColorDrawable) background).getColor();
            Drawable current = title.getBackground();
            if (!(current instanceof ColorDrawable) || ((ColorDrawable) current).getColor() != color) {
                title.setBackgroundColor(color);
            }
        } else if (background != null && title.getBackground() == null) {
            Drawable.ConstantState state = background.getConstantState();
            if (state != null) title.setBackground(state.newDrawable().mutate());
        }
    }
}
