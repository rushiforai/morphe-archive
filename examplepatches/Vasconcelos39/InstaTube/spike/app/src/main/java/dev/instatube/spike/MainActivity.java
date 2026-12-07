package dev.instatube.spike;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import dev.instatube.spike.bar.TabSwapAnimator;
import dev.instatube.spike.bar.TripleTapDetector;
import dev.instatube.spike.web.InstagramPane;

/**
 * Spike da Fase 0: imita a barra inferior do YouTube com 3 abas
 * (Início, Shorts, Inscrições) e o comportamento planejado para o patch:
 *
 * - 3 toques em "Shorts" alternam o modo (Shorts <-> Instagram), com animação e vibração;
 * - no modo Instagram, "Shorts" vira "Reels" (WebView de instagram.com/reels)
 *   e "Inscrições" vira "Conversas" (WebView de instagram.com/direct/inbox);
 * - o modo fica salvo entre aberturas;
 * - segurar "Início" liga/desliga o esconder da interface do Instagram
 *   e escreve no logcat os elementos fixos da página (tag InstaTube).
 *
 * As telas do YouTube aqui são só textos de exemplo.
 */
public class MainActivity extends Activity {

    private static final int SLOT_HOME = 0;
    private static final int SLOT_SHORTS = 1;
    private static final int SLOT_SUBS = 2;

    private static final int COLOR_BG = Color.parseColor("#0F0F0F");
    private static final int COLOR_DIVIDER = Color.parseColor("#272727");
    private static final int COLOR_SELECTED = Color.WHITE;
    private static final int COLOR_UNSELECTED = Color.parseColor("#AAAAAA");

    private SharedPreferences prefs;
    private boolean instagramMode;
    private boolean hideInstagramChrome = true;
    private int currentSlot = SLOT_HOME;

    private TripleTapDetector tripleTap = new TripleTapDetector();

    private FrameLayout content;
    private LinearLayout bottomBar;
    private final ImageView[] tabIcons = new ImageView[3];
    private final TextView[] tabLabels = new TextView[3];

    private View homePlaceholder;
    private View shortsPlaceholder;
    private View subsPlaceholder;
    private InstagramPane reelsPane;
    private InstagramPane inboxPane;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("instatube", MODE_PRIVATE);
        instagramMode = prefs.getBoolean("instagram_mode", false);
        currentSlot = prefs.getInt("last_slot", SLOT_HOME);

        // Só para teste no emulador: "adb shell input tap" leva ~650 ms por toque,
        // então o teste automático abre o app com uma janela maior.
        // No uso normal fica 600 ms.
        long tapWindow = getIntent().getLongExtra("tap_window_ms", 600);
        tripleTap = new TripleTapDetector(3, tapWindow);

        setContentView(buildLayout());
        show(currentSlot);
    }

    // ---------- layout ----------

    private View buildLayout() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(COLOR_BG);

        content = new FrameLayout(this);
        root.addView(content, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        homePlaceholder = placeholder("Início do YouTube\n\n(segure \"Início\" para ligar/desligar a interface do Instagram)");
        shortsPlaceholder = placeholder("Shorts do YouTube\n\n(toque 3 vezes em \"Shorts\" para trocar pelo Reels)");
        subsPlaceholder = placeholder("Inscrições do YouTube");
        content.addView(homePlaceholder, matchParent());
        content.addView(shortsPlaceholder, matchParent());
        content.addView(subsPlaceholder, matchParent());

        View divider = new View(this);
        divider.setBackgroundColor(COLOR_DIVIDER);
        root.addView(divider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));

        bottomBar = new LinearLayout(this);
        bottomBar.setOrientation(LinearLayout.HORIZONTAL);
        bottomBar.setBackgroundColor(COLOR_BG);
        root.addView(bottomBar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));

        addTab(SLOT_HOME, R.drawable.ic_home_placeholder, "Início");
        addTab(SLOT_SHORTS, shortsIcon(), shortsLabel());
        addTab(SLOT_SUBS, subsIcon(), subsLabel());

        bottomBar.getChildAt(SLOT_HOME).setOnLongClickListener(v -> {
            toggleInstagramChrome();
            return true;
        });

        // Edge-to-edge (alvo SDK 35): respeitar barras do sistema e o teclado.
        // Com o teclado aberto, a barra inferior some (como no app do YouTube) e
        // o campo de mensagem das Conversas fica logo acima do teclado.
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsets.Type.ime());
            boolean imeVisible = insets.isVisible(WindowInsets.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, Math.max(bars.bottom, ime.bottom));
            int barVisibility = imeVisible ? View.GONE : View.VISIBLE;
            bottomBar.setVisibility(barVisibility);
            divider.setVisibility(barVisibility);
            return WindowInsets.CONSUMED;
        });
        return root;
    }

    private void addTab(int slot, int iconRes, String label) {
        LinearLayout tab = new LinearLayout(this);
        tab.setOrientation(LinearLayout.VERTICAL);
        tab.setGravity(Gravity.CENTER);
        TypedValue ripple = new TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, ripple, true);
        tab.setBackgroundResource(ripple.resourceId);

        ImageView icon = new ImageView(this);
        icon.setImageResource(iconRes);
        tab.addView(icon, new LinearLayout.LayoutParams(dp(24), dp(24)));

        TextView text = new TextView(this);
        text.setText(label);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        text.setPadding(0, dp(2), 0, 0);
        tab.addView(text, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        tabIcons[slot] = icon;
        tabLabels[slot] = text;
        tab.setOnClickListener(v -> onTabClicked(slot));
        bottomBar.addView(tab, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
    }

    private TextView placeholder(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(COLOR_UNSELECTED);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(dp(24), 0, dp(24), 0);
        return tv;
    }

    // ---------- comportamento ----------

    private void onTabClicked(int slot) {
        // A ação normal acontece na hora (sem esperar para ver se vêm mais toques).
        show(slot);

        if (slot == SLOT_SHORTS) {
            if (tripleTap.onTap(SystemClock.uptimeMillis())) {
                toggleMode();
            }
        } else {
            tripleTap.reset();
        }
    }

    private void toggleMode() {
        instagramMode = !instagramMode;
        prefs.edit().putBoolean("instagram_mode", instagramMode).apply();

        TabSwapAnimator.swap(tabIcons[SLOT_SHORTS], tabLabels[SLOT_SHORTS], drawable(shortsIcon()), shortsLabel());
        TabSwapAnimator.swap(tabIcons[SLOT_SUBS], tabLabels[SLOT_SUBS], drawable(subsIcon()), subsLabel());
        TabSwapAnimator.confirmHaptic(bottomBar);

        show(currentSlot); // troca o conteúdo da aba atual
    }

    private void show(int slot) {
        currentSlot = slot;
        prefs.edit().putInt("last_slot", slot).apply();

        View target;
        InstagramPane activePane = null;
        if (slot == SLOT_SHORTS) {
            if (instagramMode) {
                activePane = reels();
                target = activePane.getView();
            } else {
                target = shortsPlaceholder;
            }
        } else if (slot == SLOT_SUBS) {
            if (instagramMode) {
                activePane = inbox();
                target = activePane.getView();
            } else {
                target = subsPlaceholder;
            }
        } else {
            target = homePlaceholder;
        }

        for (int i = 0; i < content.getChildCount(); i++) {
            View child = content.getChildAt(i);
            child.setVisibility(child == target ? View.VISIBLE : View.GONE);
        }

        // Só a tela visível roda; a outra fica pausada (sem som por trás).
        if (reelsPane != null && reelsPane != activePane) reelsPane.pause();
        if (inboxPane != null && inboxPane != activePane) inboxPane.pause();
        if (activePane != null) {
            activePane.resume();
            activePane.showIfNeeded();
        }

        for (int i = 0; i < 3; i++) {
            int color = i == slot ? COLOR_SELECTED : COLOR_UNSELECTED;
            tabIcons[i].setImageTintList(ColorStateList.valueOf(color));
            tabLabels[i].setTextColor(color);
        }
    }

    private void toggleInstagramChrome() {
        hideInstagramChrome = !hideInstagramChrome;
        for (InstagramPane pane : new InstagramPane[]{reelsPane, inboxPane}) {
            if (pane == null) continue;
            pane.setHideInstagramChrome(hideInstagramChrome);
            pane.dumpFixedElements();
        }
        Toast.makeText(this, hideInstagramChrome
                ? "Interface do Instagram escondida"
                : "Interface do Instagram visível (log no logcat: InstaTube)", Toast.LENGTH_SHORT).show();
    }

    private InstagramPane reels() {
        if (reelsPane == null) {
            reelsPane = new InstagramPane(this, InstagramPane.URL_REELS);
            content.addView(reelsPane.getView(), matchParent());
        }
        return reelsPane;
    }

    private InstagramPane inbox() {
        if (inboxPane == null) {
            inboxPane = new InstagramPane(this, InstagramPane.URL_INBOX);
            content.addView(inboxPane.getView(), matchParent());
        }
        return inboxPane;
    }

    // ---------- ciclo de vida ----------

    @Override
    protected void onPause() {
        super.onPause();
        if (reelsPane != null) reelsPane.pause();
        if (inboxPane != null) inboxPane.pause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (content != null) show(currentSlot);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        InstagramPane pane = currentSlot == SLOT_SHORTS ? reelsPane
                : currentSlot == SLOT_SUBS ? inboxPane : null;
        if (pane != null && instagramMode && pane.goBack()) return;
        if (currentSlot != SLOT_HOME) {
            show(SLOT_HOME);
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        if (reelsPane != null) reelsPane.destroy();
        if (inboxPane != null) inboxPane.destroy();
        super.onDestroy();
    }

    // ---------- ajudantes ----------

    private int shortsIcon() {
        return instagramMode ? R.drawable.ic_reels : R.drawable.ic_shorts_placeholder;
    }

    private String shortsLabel() {
        return instagramMode ? "Reels" : "Shorts";
    }

    private int subsIcon() {
        return instagramMode ? R.drawable.ic_conversas : R.drawable.ic_subs_placeholder;
    }

    private String subsLabel() {
        return instagramMode ? "Conversas" : "Inscrições";
    }

    private Drawable drawable(int res) {
        return getDrawable(res);
    }

    private static FrameLayout.LayoutParams matchParent() {
        return new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
