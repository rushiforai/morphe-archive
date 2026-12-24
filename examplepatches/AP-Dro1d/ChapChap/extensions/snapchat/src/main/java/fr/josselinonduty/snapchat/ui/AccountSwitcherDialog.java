package fr.josselinonduty.snapchat.ui;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.InputStream;
import java.net.URI;
import java.util.List;
import java.util.Locale;

import fr.josselinonduty.snapchat.tools.AccountSwitcher;
import fr.josselinonduty.snapchat.tools.LocalCredentialVault;

/**
 * ChapChap account switcher: yellow Snapchat-style landing screen with ghost logo, carousel of
 * locally saved account cards, blue Log In action, bottom Sign Up / Switch Account links and an
 * in-app WebView signup flow at accounts.snapchat.com/v2/signup. Credentials typed on the signup
 * page are saved locally while typing (username in prefs, password AES-GCM encrypted via Keystore).
 */
public final class AccountSwitcherDialog {
    private static final int YELLOW = 0xFFFFFC00;
    private static final int INK = 0xFF111111;
    private static final int SUB = 0xFF4A4500;
    private static final int BLUE = 0xFF0A84FF;
    private static final int CARD_SUB = 0xFF6B6B6B;
    private static final int WHITE = 0xFFFFFFFF;
    private static final String SIGNUP_URL_STR = "https://accounts.snapchat.com/v2/signup";
    private static final String SIGNUP_JS =
            "(function(){" +
            "if(window.__chapchapSignupInit){return;}" +
            "window.__chapchapSignupInit=true;" +
            "var lastU=null,lastP=null;" +
            "function meta(el){var p=[el.name||'',el.id||'',el.getAttribute('autocomplete')||'',el.placeholder||'',el.getAttribute('aria-label')||''];try{if(el.labels){for(var i=0;i<el.labels.length;i++){p.push(el.labels[i].innerText||'');}}}catch(e){}try{var par=el.parentElement;if(par&&par.innerText&&par.innerText.length<140){p.push(par.innerText);}}catch(e){}return p.join(' ').toLowerCase();}" +
            "function readFields(){var ins=document.querySelectorAll('input');var bestU='',bestScore=0,bestP='';for(var i=0;i<ins.length;i++){var el=ins[i];if(!el||el.disabled||el.readOnly){continue;}var type=(el.type||'').toLowerCase();if(type==='hidden'||type==='checkbox'||type==='radio'||type==='submit'||type==='button'){continue;}try{var st=window.getComputedStyle?window.getComputedStyle(el):null;if(st&&(st.display==='none'||st.visibility==='hidden')){continue;}}catch(e){}var m=meta(el);var val=el.value||'';if(type==='password'){bestP=val;continue;}var score=0;if(m.indexOf('username')>=0||m.indexOf('user name')>=0||m.indexOf('user-name')>=0){score=6;}else if((el.getAttribute('autocomplete')||'').toLowerCase().indexOf('username')>=0){score=5;}else if(m.indexOf('user')>=0&&m.indexOf('email')<0&&m.indexOf('phone')<0){score=3;}if(score>bestScore){bestScore=score;bestU=val;}}return {u:bestU,p:bestP};}" +
            "function hideGoogle(){var ns=document.querySelectorAll('button,a,[role=\"button\"],div,span,p,label,strong,b');for(var i=0;i<ns.length;i++){var el=ns[i];if(!el||el.getAttribute('data-chapchap-hidden')==='1'){continue;}if(el.tagName==='HTML'||el.tagName==='BODY'){continue;}if(el.children&&el.children.length>2){continue;}var own=((el.innerText||el.value||'')+' '+(el.getAttribute('aria-label')||'')+' '+(el.getAttribute('title')||'')).replace(/\\s+/g,' ').trim().toLowerCase();if(own.length>90){continue;}var g=own.indexOf('google')>=0;var phrase=(own.indexOf('continue with google')>=0||own.indexOf('log in with google')>=0||own.indexOf('login with google')>=0||own.indexOf('sign up with google')>=0||own.indexOf('signup with google')>=0);if(!(g&&phrase)){continue;}var target=el;for(var k=0;k<4;k++){var pe=target.parentElement;if(!pe||pe.tagName==='BODY'||pe.tagName==='HTML'){break;}var pt=(pe.innerText||'').replace(/\\s+/g,' ').trim().toLowerCase();if(pt.indexOf('google')>=0&&pt.length<70){target=pe;}else{break;}}target.style.setProperty('display','none','important');target.setAttribute('data-chapchap-hidden','1');}}" +
            "function send(){var v=readFields();if(v.u!==lastU){lastU=v.u;try{if(window.ChapChapVault){window.ChapChapVault.onField('username',v.u);}}catch(e){}}if(v.p!==lastP){lastP=v.p;try{if(window.ChapChapVault){window.ChapChapVault.onField('password',v.p);}}catch(e){}}}" +
            "function onInput(e){if(e&&e.target&&(e.target.tagName||'').toLowerCase()==='input'){hideGoogle();send();}}" +
            "document.addEventListener('input',onInput,true);" +
            "document.addEventListener('change',onInput,true);" +
            "document.addEventListener('keyup',onInput,true);" +
            "document.addEventListener('blur',onInput,true);" +
            "try{new MutationObserver(function(){hideGoogle();}).observe(document.documentElement,{childList:true,subtree:true});}catch(e){}" +
            "setInterval(function(){hideGoogle();send();},600);" +
            "hideGoogle();send();" +
            "})();";

    private static DialogHolder holder = new DialogHolder();

    private AccountSwitcherDialog() {}

    private static final class DialogHolder {
        android.app.Dialog switcher;
        android.app.Dialog signup;
    }

    private static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics()));
    }

    private static LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    private static LinearLayout.LayoutParams lp(int w, int h, float weight) {
        return new LinearLayout.LayoutParams(w, h, weight);
    }

    private static LinearLayout.LayoutParams margins(LinearLayout.LayoutParams p, int l, int t, int r, int b) {
        p.setMargins(l, t, r, b);
        return p;
    }

    private static GradientDrawable round(int fill, float radiusPx) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(fill);
        g.setCornerRadius(radiusPx);
        return g;
    }

    private static GradientDrawable roundStroke(int fill, float radiusPx, int strokeColor, float strokePx) {
        GradientDrawable g = round(fill, radiusPx);
        if (strokePx > 0f && strokeColor != 0) g.setStroke(Math.max(1, Math.round(strokePx)), strokeColor);
        return g;
    }

    private static TextView label(Context c, CharSequence text, float sp, int color, boolean bold, int gravity) {
        TextView tv = new TextView(c);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(color);
        tv.setIncludeFontPadding(false);
        tv.setTypeface(BC.typeface(c, bold));
        tv.setGravity(gravity);
        return tv;
    }

    // ------------------------------------------------------------------ main switcher

    public static void show(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            AccountSwitcher.registerCurrent(activity);
            AccountSwitcher.flushSignupDraft(activity);
            if (holder.switcher != null) {
                try { holder.switcher.dismiss(); } catch (Throwable ignored) {}
                holder.switcher = null;
            }
            final android.app.Dialog dialog = new android.app.Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar);
            final String[] selected = new String[]{""};
            dialog.setContentView(buildRoot(activity, dialog, selected));
            dialog.setOnShowListener(d -> applyYellowWindow(dialog));
            dialog.show();
            applyYellowWindow(dialog);
            holder.switcher = dialog;
            dialog.setOnDismissListener(d -> {
                if (holder.switcher == dialog) holder.switcher = null;
            });
        } catch (Throwable t) {
            Toast.makeText(activity, Loc.t("Account switcher could not open: ") + t.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private static void applyYellowWindow(android.app.Dialog dialog) {
        try {
            Window win = dialog.getWindow();
            if (win == null) return;
            if (Build.VERSION.SDK_INT >= 30) win.setDecorFitsSystemWindows(false);
            win.setBackgroundDrawable(new ColorDrawable(YELLOW));
            win.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
            win.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            win.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            win.setStatusBarColor(YELLOW);
            win.setNavigationBarColor(YELLOW);
            int flags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= 26) flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            win.getDecorView().setSystemUiVisibility(flags);
        } catch (Throwable ignored) {
        }
    }

    private static void rebuild(final Activity activity, final android.app.Dialog dialog, final String[] selected) {
        try {
            dialog.setContentView(buildRoot(activity, dialog, selected));
            applyYellowWindow(dialog);
        } catch (Throwable ignored) {
        }
    }

    private static View buildRoot(final Activity activity, final android.app.Dialog dialog, final String[] selected) {
        final Context c = activity;
        FrameLayout outer = new FrameLayout(c);
        outer.setBackgroundColor(YELLOW);
        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(c, 20), BC.statusBar(c) + dp(c, 12), dp(c, 20), BC.navBar(c) + dp(c, 12));

        // Header: ghost logo centred, Add link top-right.
        FrameLayout header = new FrameLayout(c);
        ImageView logo = new ImageView(c);
        Bitmap bmp = loadAsset(c, "chapchap_login_logo.png");
        if (bmp != null) {
            logo.setImageBitmap(bmp);
            logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        } else {
            logo.setImageResource(android.R.drawable.sym_def_app_icon);
        }
        FrameLayout.LayoutParams logoLp = new FrameLayout.LayoutParams(dp(c, 88), dp(c, 88), Gravity.CENTER_HORIZONTAL | Gravity.TOP);
        header.addView(logo, logoLp);
        TextView addTop = label(c, "+ Add", 14f, INK, true, Gravity.CENTER_VERTICAL | Gravity.END);
        addTop.setPadding(dp(c, 10), dp(c, 8), dp(c, 2), dp(c, 8));
        addTop.setContentDescription(Loc.t("Add account"));
        addTop.setOnClickListener(v -> promptAdd(activity, () -> rebuild(activity, dialog, selected)));
        FrameLayout.LayoutParams addLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(c, 44), Gravity.END | Gravity.TOP);
        header.addView(addTop, addLp);
        root.addView(header, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(c, 92)));

        TextView title = label(c, "Choose an account", 24f, INK, true, Gravity.CENTER);
        root.addView(title, margins(lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, dp(c, 8), 0, 0));
        TextView subtitle = label(c, "Saved locally on this device", 13.5f, SUB, false, Gravity.CENTER);
        root.addView(subtitle, margins(lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, dp(c, 5), 0, dp(c, 10)));

        final List<AccountSwitcher.Account> accounts = AccountSwitcher.accounts();
        final String current = AccountSwitcher.currentUsername(activity);
        String sel = selected[0] == null ? "" : selected[0];
        boolean selExists = false;
        for (AccountSwitcher.Account a : accounts) if (a.username.equalsIgnoreCase(sel)) { selExists = true; break; }
        if (!selExists) {
            sel = "";
            if (!current.isEmpty()) {
                for (AccountSwitcher.Account a : accounts) if (a.username.equalsIgnoreCase(current)) { sel = a.username; break; }
            }
            if (sel.isEmpty() && !accounts.isEmpty()) sel = accounts.get(0).username;
            selected[0] = sel;
        }
        final String selectedUser = sel;

        // Horizontal swipeable card carousel: neighbours peek in from both sides, cards scale and
        // fade with distance from centre, taps/flings and slow drags snap smoothly to the centre.
        final CarouselScrollView carousel = new CarouselScrollView(c);
        carousel.setContentDescription(Loc.t("Account carousel"));
        LinearLayout cards = new LinearLayout(c);
        cards.setOrientation(LinearLayout.HORIZONTAL);
        int screenW = c.getResources().getDisplayMetrics().widthPixels;
        int viewportW = Math.max(dp(c, 200), screenW - dp(c, 40));
        int gap = dp(c, 8);
        int cardWidth = Math.min(dp(c, 264), Math.round(viewportW * 0.64f));
        int sidePad = Math.max(0, viewportW / 2 - cardWidth / 2 - gap);
        cards.setPadding(sidePad, dp(c, 8), sidePad, dp(c, 8));
        int initialIndex = 0;
        if (accounts.isEmpty()) {
            cards.addView(buildEmptyCard(c, selectedUser, current), margins(lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(c, 150), 1f), dp(c, 8), 0, dp(c, 8), 0));
        } else {
            for (int ai = 0; ai < accounts.size(); ai++) {
                final int cardIndex = ai;
                final AccountSwitcher.Account acct = accounts.get(ai);
                boolean isCurrent = acct.username.equalsIgnoreCase(current);
                boolean isSelected = acct.username.equalsIgnoreCase(selectedUser);
                if (isSelected) initialIndex = ai;
                View card = buildAccountCard(c, acct, current, isCurrent, isSelected, v -> carousel.snapToIndex(cardIndex, true));
                LinearLayout.LayoutParams clp = lp(cardWidth, dp(c, 154));
                clp.setMargins(gap, 0, gap, 0);
                cards.addView(card, clp);
            }
        }
        carousel.addView(cards, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(carousel, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(c, 188)));

        // Selected account management row (updates in place as the carousel snaps).
        final LinearLayout manage = new LinearLayout(c);
        manage.setOrientation(LinearLayout.HORIZONTAL);
        manage.setGravity(Gravity.CENTER);
        manage.setMinimumHeight(dp(c, 40));
        HorizontalScrollView manageScroll = new HorizontalScrollView(c);
        manageScroll.setHorizontalScrollBarEnabled(false);
        manageScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        manageScroll.setFillViewport(true);
        manageScroll.addView(manage, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(manageScroll, margins(lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(c, 46)), 0, dp(c, 2), 0, dp(c, 8)));
        final Runnable refreshManage = () -> {
            manage.removeAllViews();
            final AccountSwitcher.Account selAcct = findAccount(accounts, selected[0]);
            if (selAcct == null) return;
            boolean hasPw = LocalCredentialVault.has(c, selAcct.username);
            boolean isCur = selAcct.username.equalsIgnoreCase(current);
            if (!isCur) {
                TextView sw = pill(c, "Switch", INK, WHITE);
                sw.setOnClickListener(v -> confirmSwitch(activity, selAcct, dialog, selected));
                manage.addView(sw, margins(lp(ViewGroup.LayoutParams.WRAP_CONTENT, dp(c, 38)), dp(c, 4), 0, dp(c, 4), 0));
            }
            TextView pw = pill(c, hasPw ? "Update password" : "Save password", INK, WHITE);
            pw.setOnClickListener(v -> promptPassword(activity, selAcct, () -> rebuild(activity, dialog, selected)));
            manage.addView(pw, margins(lp(ViewGroup.LayoutParams.WRAP_CONTENT, dp(c, 38)), dp(c, 4), 0, dp(c, 4), 0));
            TextView edit = pill(c, "Rename", INK, WHITE);
            edit.setOnClickListener(v -> promptEdit(activity, selAcct, () -> rebuild(activity, dialog, selected)));
            manage.addView(edit, margins(lp(ViewGroup.LayoutParams.WRAP_CONTENT, dp(c, 38)), dp(c, 4), 0, dp(c, 4), 0));
            if (!isCur) {
                TextView rm = pill(c, "Remove", 0xFF8A1F1F, 0xFFFFE5E5);
                rm.setOnClickListener(v -> confirmRemove(activity, selAcct, () -> rebuild(activity, dialog, selected)));
                manage.addView(rm, margins(lp(ViewGroup.LayoutParams.WRAP_CONTENT, dp(c, 38)), dp(c, 4), 0, dp(c, 4), 0));
            }
        };
        refreshManage.run();
        if (!accounts.isEmpty()) {
            carousel.bind(cards, initialIndex, cardWidth + gap * 2, index -> {
                if (index < 0 || index >= accounts.size()) return;
                String username = accounts.get(index).username;
                selected[0] = username;
                for (int ci = 0; ci < cards.getChildCount(); ci++) {
                    View cv = cards.getChildAt(ci);
                    boolean isSel = ci == index;
                    cv.setBackground(roundStroke(WHITE, dp(c, 24), isSel ? BLUE : 0x14000000, isSel ? dp(c, 3) : dp(c, 1)));
                    cv.setElevation(isSel ? dp(c, 7) : dp(c, 3));
                }
                refreshManage.run();
            });
        }

        // Spacer pushes actions to bottom on tall screens.
        root.addView(new View(c), lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Same pill as the first landing page: outlined yellow Log in with the ghost lipstick
        // mark faintly behind the label (no blue fill).
        TextView login = label(c, "Log in", 18f, INK, true, Gravity.CENTER);
        login.setIncludeFontPadding(false);
        login.setBackground(buildLoginButtonBackground(c, loadAsset(c, "chapchap_login_mark.png")));
        login.setMinHeight(dp(c, 56));
        login.setPadding(dp(c, 16), 0, dp(c, 16), 0);
        login.setClickable(true);
        login.setFocusable(true);
        login.setContentDescription(Loc.t("Log in"));
        login.setOnClickListener(v -> {
            String target = selected[0];
            if (target == null || target.isEmpty()) {
                Toast.makeText(activity, Loc.t("Add or sign up for an account first"), Toast.LENGTH_SHORT).show();
                return;
            }
            String cur = AccountSwitcher.currentUsername(activity);
            if (target.equalsIgnoreCase(cur)) {
                Toast.makeText(activity, Loc.t("Already signed in as @") + target, Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                return;
            }
            AccountSwitcher.Account acct = null;
            for (AccountSwitcher.Account a : AccountSwitcher.accounts()) {
                if (a.username.equalsIgnoreCase(target)) { acct = a; break; }
            }
            if (acct != null) confirmSwitch(activity, acct, dialog, selected);
        });
        root.addView(login, margins(lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(c, 56)), 0, dp(c, 6), 0, dp(c, 12)));

        // Bottom Sign Up / Switch Account links.
        LinearLayout bottom = new LinearLayout(c);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setGravity(Gravity.CENTER);
        TextView signUp = label(c, "Sign Up", 15.5f, INK, true, Gravity.CENTER);
        signUp.setPadding(dp(c, 12), dp(c, 14), dp(c, 12), dp(c, 14));
        signUp.setClickable(true);
        signUp.setFocusable(true);
        signUp.setContentDescription(Loc.t("Sign Up"));
        signUp.setOnClickListener(v -> {
            dialog.dismiss();
            showSignup(activity, () -> {
                try { if (!activity.isFinishing() && !activity.isDestroyed()) show(activity); } catch (Throwable ignored) {}
            });
        });
        bottom.addView(signUp, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView switchAccount = label(c, "Switch Account", 15.5f, INK, true, Gravity.CENTER);
        switchAccount.setPadding(dp(c, 12), dp(c, 14), dp(c, 12), dp(c, 14));
        switchAccount.setClickable(true);
        switchAccount.setFocusable(true);
        switchAccount.setContentDescription(Loc.t("Switch Account"));
        switchAccount.setOnClickListener(v -> {
            if (accounts.size() > 1) {
                int next = (carousel.getSelectedIndex() + 1) % accounts.size();
                carousel.snapToIndex(next, true);
            } else {
                promptAdd(activity, () -> rebuild(activity, dialog, selected));
            }
        });
        bottom.addView(switchAccount, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(bottom, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        outer.addView(root, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return outer;
    }

    private static AccountSwitcher.Account findAccount(List<AccountSwitcher.Account> accounts, String username) {
        if (accounts == null || username == null) return null;
        for (AccountSwitcher.Account a : accounts) {
            if (a.username.equalsIgnoreCase(username)) return a;
        }
        return null;
    }

    /**
     * Horizontal carousel with continuous scale/fade animation and smooth snap-to-card. Cards enter
     * from both edges with a peek of the adjacent account, and drags/flings always settle centred.
     */
    private static final class CarouselScrollView extends HorizontalScrollView {
        interface OnIndexChanged {
            void onIndexChanged(int index);
        }

        private LinearLayout row;
        private OnIndexChanged listener;
        private int selectedIndex;
        private float centerSpanPx = 1f;
        private boolean initialCentered;
        private boolean notifiedInitial;
        private float downX;
        private float downY;
        private boolean userDragging;
        private final int touchSlop;
        private final float flingThreshold;
        private VelocityTracker velocityTracker;

        CarouselScrollView(Context context) {
            super(context);
            setHorizontalScrollBarEnabled(false);
            setClipToPadding(false);
            setFillViewport(false);
            setOverScrollMode(OVER_SCROLL_NEVER);
            setSmoothScrollingEnabled(true);
            setFocusable(true);
            ViewConfiguration vc = ViewConfiguration.get(context);
            touchSlop = vc.getScaledTouchSlop();
            flingThreshold = Math.max(700f, vc.getScaledMinimumFlingVelocity() * 3.5f);
        }

        void bind(LinearLayout row, int initialIndex, float centerSpanPx, OnIndexChanged listener) {
            this.row = row;
            this.selectedIndex = Math.max(0, initialIndex);
            this.centerSpanPx = Math.max(1f, centerSpanPx);
            this.listener = listener;
            this.initialCentered = false;
            this.notifiedInitial = false;
            requestLayout();
            updateTransforms();
        }

        int getSelectedIndex() {
            return selectedIndex;
        }

        void snapToIndex(int index, boolean smooth) {
            if (row == null || row.getChildCount() == 0) return;
            centerOn(index, smooth, true);
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            super.onLayout(changed, l, t, r, b);
            if (row == null || row.getChildCount() == 0) return;
            if (!initialCentered) {
                initialCentered = true;
                final int startIndex = selectedIndex;
                post(() -> centerOn(startIndex, false, true));
            } else {
                updateTransforms();
            }
        }

        private void centerOn(int index, boolean smooth, boolean notify) {
            if (row == null || row.getChildCount() == 0) return;
            final int count = row.getChildCount();
            if (index < 0) index = 0;
            if (index >= count) index = count - 1;
            View child = row.getChildAt(index);
            if (child == null) return;
            int vw = getWidth();
            if (vw <= 0) {
                selectedIndex = index;
                final int retryIndex = index;
                final boolean retryNotify = notify;
                post(() -> centerOn(retryIndex, false, retryNotify));
                return;
            }
            int target = child.getLeft() + child.getWidth() / 2 - vw / 2;
            int maxScroll = Math.max(0, row.getWidth() - vw);
            if (target < 0) target = 0;
            else if (target > maxScroll) target = maxScroll;
            boolean changed = selectedIndex != index;
            selectedIndex = index;
            if (smooth) smoothScrollTo(target, 0);
            else scrollTo(target, 0);
            updateTransforms();
            if (notify && (changed || !notifiedInitial)) {
                notifiedInitial = true;
                if (listener != null) listener.onIndexChanged(index);
            }
            postDelayed(() -> {
                try {
                    updateTransforms();
                } catch (Throwable ignored) {
                }
            }, 340L);
        }

        private int nearestIndex() {
            if (row == null || row.getChildCount() == 0) return selectedIndex;
            float center = getScrollX() + getWidth() / 2f;
            int best = 0;
            float bestDist = Float.MAX_VALUE;
            for (int i = 0; i < row.getChildCount(); i++) {
                View ch = row.getChildAt(i);
                float d = Math.abs((ch.getLeft() + ch.getWidth() / 2f) - center);
                if (d < bestDist) {
                    bestDist = d;
                    best = i;
                }
            }
            return best;
        }

        private void snapAfterTouch(float velocityX) {
            if (row == null || row.getChildCount() == 0) return;
            int current = nearestIndex();
            int target = current;
            int count = row.getChildCount();
            if (velocityX < -flingThreshold) target = Math.min(count - 1, current + 1);
            else if (velocityX > flingThreshold) target = Math.max(0, current - 1);
            centerOn(target, true, true);
        }

        private void updateTransforms() {
            if (row == null || row.getChildCount() == 0) return;
            float viewportCenter = getScrollX() + getWidth() / 2f;
            float span = Math.max(1f, centerSpanPx);
            for (int i = 0; i < row.getChildCount(); i++) {
                View ch = row.getChildAt(i);
                float d = Math.abs((ch.getLeft() + ch.getWidth() / 2f) - viewportCenter);
                float norm = Math.min(1f, d / span);
                float scale = 1f - 0.18f * norm;
                float alpha = 1f - 0.42f * Math.min(1f, d / (span * 1.25f));
                ch.setScaleX(scale);
                ch.setScaleY(scale);
                ch.setAlpha(alpha);
            }
        }

        @Override
        protected void onScrollChanged(int l, int t, int oldl, int oldt) {
            super.onScrollChanged(l, t, oldl, oldt);
            updateTransforms();
        }

        @Override
        public void fling(int velocityX) {
            // Suppress free fling; onTouchEvent snaps smoothly to one card instead.
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            int action = ev.getActionMasked();
            if (velocityTracker == null) {
                // HorizontalScrollView may intercept after ACTION_DOWN, so its onTouchEvent can
                // start at ACTION_MOVE; initialise tracking on the first event we see.
                velocityTracker = VelocityTracker.obtain();
                velocityTracker.clear();
                downX = ev.getX();
                downY = ev.getY();
                userDragging = false;
            }
            if (action == MotionEvent.ACTION_DOWN) {
                velocityTracker.clear();
                downX = ev.getX();
                downY = ev.getY();
                userDragging = false;
            }
            velocityTracker.addMovement(ev);
            if (action == MotionEvent.ACTION_MOVE) {
                float dx = ev.getX() - downX;
                float dy = ev.getY() - downY;
                if (Math.abs(dx) > touchSlop && Math.abs(dx) > Math.abs(dy)) {
                    userDragging = true;
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                }
            }
            boolean handled = super.onTouchEvent(ev);
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                float vx = 0f;
                if (velocityTracker != null) {
                    velocityTracker.computeCurrentVelocity(1000);
                    vx = velocityTracker.getXVelocity();
                    velocityTracker.recycle();
                    velocityTracker = null;
                }
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                if (row != null && row.getChildCount() > 0) snapAfterTouch(vx);
                userDragging = false;
            }
            return handled;
        }
    }

    private static View buildEmptyCard(Context c, String selectedUser, String current) {
        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setBackground(roundStroke(WHITE, dp(c, 24), 0x22000000, dp(c, 1)));
        card.setPadding(dp(c, 18), dp(c, 16), dp(c, 18), dp(c, 16));
        card.setElevation(dp(c, 3));
        card.addView(label(c, "No accounts saved yet", 18f, INK, true, Gravity.CENTER));
        TextView hint = label(c, current.isEmpty() ? "Tap + Add or Sign Up to save a Snapchat account on this device." : "Signed in as @" + current, 13.5f, CARD_SUB, false, Gravity.CENTER);
        hint.setPadding(0, dp(c, 8), 0, 0);
        card.addView(hint);
        return card;
    }

    private static View buildAccountCard(Context c, final AccountSwitcher.Account acct, String current,
                                         boolean isCurrent, boolean isSelected, View.OnClickListener onClick) {
        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundStroke(WHITE, dp(c, 24), isSelected ? BLUE : 0x14000000, isSelected ? dp(c, 3) : dp(c, 1)));
        card.setPadding(dp(c, 16), dp(c, 14), dp(c, 16), dp(c, 12));
        card.setElevation(isSelected ? dp(c, 7) : dp(c, 3));
        card.setClickable(true);
        card.setFocusable(true);
        card.setContentDescription(Loc.t("Account ") + acct.displayLabel() + Loc.t(" @") + acct.username + (isCurrent ? " signed in" : "") + (isSelected ? " selected" : ""));
        card.setOnClickListener(onClick);

        LinearLayout top = new LinearLayout(c);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        String labelText = acct.displayLabel();
        String initial = labelText == null || labelText.trim().isEmpty() ? "?" : labelText.trim().substring(0, 1).toUpperCase(Locale.US);
        TextView avatar = label(c, initial, 20f, YELLOW, true, Gravity.CENTER);
        avatar.setBackground(round(INK, dp(c, 24)));
        top.addView(avatar, lp(dp(c, 48), dp(c, 48)));
        View spacer = new View(c);
        top.addView(spacer, lp(0, 1, 1f));
        boolean hasPw = LocalCredentialVault.has(c, acct.username);
        String badgeText = isCurrent ? "SIGNED IN" : (hasPw ? "PASSWORD SAVED" : "PASSWORD NEEDED");
        int badgeFg = isCurrent ? BLUE : (hasPw ? 0xFF2B5B00 : 0xFF7A4B00);
        int badgeBg = isCurrent ? 0xFFE3F1FF : (hasPw ? 0xFFEFF8D8 : 0xFFFFF0D6);
        TextView badge = label(c, badgeText, 9.5f, badgeFg, true, Gravity.CENTER);
        badge.setPadding(dp(c, 8), dp(c, 4), dp(c, 8), dp(c, 4));
        badge.setBackground(round(badgeBg, dp(c, 10)));
        top.addView(badge);
        card.addView(top);

        TextView name = label(c, labelText, 18f, INK, true, Gravity.START);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(name, margins(lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, dp(c, 10), 0, 0));
        TextView user = label(c, "@" + acct.username, 14f, CARD_SUB, false, Gravity.START);
        user.setSingleLine(true);
        user.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(user, margins(lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, dp(c, 3), 0, 0));
        TextView status = label(c, hasPw ? "Local password saved" : "No local password", 12f, CARD_SUB, false, Gravity.START);
        status.setSingleLine(true);
        status.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(status, margins(lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, dp(c, 6), 0, 0));
        return card;
    }

    private static TextView pill(Context c, String text, int fg, int bg) {
        TextView tv = label(c, text, 12f, fg, true, Gravity.CENTER);
        tv.setSingleLine(true);
        tv.setPadding(dp(c, 10), 0, dp(c, 10), 0);
        tv.setBackground(round(bg, dp(c, 19)));
        tv.setClickable(true);
        tv.setFocusable(true);
        return tv;
    }

    private static Bitmap loadAsset(Context c, String name) {
        try {
            if (c == null) return null;
            try (InputStream in = c.getAssets().open(name)) {
                return BitmapFactory.decodeStream(in);
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Mirrors Hooks.buildLoginButtonBackground: yellow pill, black outline, faint mark behind text. */
    private static android.graphics.drawable.Drawable buildLoginButtonBackground(Context c, Bitmap mark) {
        float d = c.getResources().getDisplayMetrics().density;
        GradientDrawable base = new GradientDrawable();
        base.setShape(GradientDrawable.RECTANGLE);
        base.setCornerRadius(28f * d);
        base.setColor(YELLOW);
        base.setStroke(Math.max(2, Math.round(2f * d)), INK);
        if (mark == null) return base;
        android.graphics.drawable.BitmapDrawable icon = new android.graphics.drawable.BitmapDrawable(c.getResources(), mark);
        icon.setAlpha(55);
        android.graphics.drawable.LayerDrawable layer = new android.graphics.drawable.LayerDrawable(
                new android.graphics.drawable.Drawable[]{base, icon});
        layer.setLayerGravity(1, Gravity.CENTER);
        layer.setLayerWidth(1, Math.round(52f * d));
        layer.setLayerHeight(1, Math.round(52f * d));
        return layer;
    }

    private static void confirmSwitch(final Activity activity, final AccountSwitcher.Account acct,
                                      final android.app.Dialog dialog, final String[] selected) {
        boolean hasPw = LocalCredentialVault.has(activity, acct.username);
        String msg = "ChapChap will log out the current account, clear Snapchat's official saved-login tiles, and sign in as @" + acct.username
                + (hasPw ? " using the locally saved encrypted password." : ". No local password is saved yet, so enter it once on Snapchat's login screen (it will be saved locally when you tap Log in).");
        new AlertDialog.Builder(activity, android.R.style.Theme_Material_Light_Dialog_Alert)
                .setTitle(Loc.t("Switch to @") + acct.username + Loc.t("?"))
                .setMessage(Loc.t(msg))
                .setPositiveButton(Loc.t("Log out & continue"), (d, w) -> {
                    try {
                        if (AccountSwitcher.requestSwitch(activity, acct.username)) dialog.dismiss();
                    } catch (Throwable t) {
                        Toast.makeText(activity, Loc.t("Switch failed: ") + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private static EditText field(Context c, String hint, String value, int inputType) {
        EditText e = new EditText(c);
        e.setHint(Loc.t(hint));
        e.setSingleLine(true);
        e.setInputType(inputType);
        e.setTextColor(INK);
        e.setHintTextColor(0xFF8A8A8A);
        e.setText(value == null ? Loc.t("") : value);
        return e;
    }

    private static View lightDialogBox(Context c, String message, View... children) {
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(c, 20), dp(c, 10), dp(c, 20), dp(c, 6));
        if (message != null && !message.isEmpty()) {
            TextView m = label(c, message, 12.5f, CARD_SUB, false, Gravity.START);
            m.setPadding(0, 0, 0, dp(c, 10));
            box.addView(m);
        }
        for (View v : children) {
            if (v == null) continue;
            LinearLayout.LayoutParams p = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(c, 48));
            p.setMargins(0, dp(c, 4), 0, dp(c, 4));
            box.addView(v, p);
        }
        return box;
    }

    private static void promptAdd(final Activity activity, final Runnable onDone) {
        final Context c = activity;
        final EditText user = field(c, "Snapchat username", "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        final EditText label = field(c, "Label (optional)", "", InputType.TYPE_CLASS_TEXT);
        final EditText password = field(c, "Password (saved locally, optional)", "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        new AlertDialog.Builder(activity, android.R.style.Theme_Material_Light_Dialog_Alert)
                .setTitle(Loc.t("Add account to vault"))
                .setView(lightDialogBox(c, "Password is optional here and stored only on this device (AES-256-GCM via Android Keystore).", user, label, password))
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    String u = AccountSwitcher.cleanUsername(user.getText().toString());
                    if (u.isEmpty()) {
                        Toast.makeText(activity, Loc.t("Enter a valid Snapchat username (letters, digits, . _ -)"), Toast.LENGTH_LONG).show();
                        return;
                    }
                    AccountSwitcher.addOrUpdate(u, label.getText().toString(), false);
                    String pw = password.getText().toString();
                    if (!pw.isEmpty()) AccountSwitcher.saveLocalCredential(activity, u, pw);
                    if (onDone != null) onDone.run();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private static void promptPassword(final Activity activity, final AccountSwitcher.Account acct, final Runnable onDone) {
        final Context c = activity;
        final EditText password = field(c, "Password for @" + acct.username, "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        final boolean has = LocalCredentialVault.has(c, acct.username);
        AlertDialog.Builder b = new AlertDialog.Builder(activity, android.R.style.Theme_Material_Light_Dialog_Alert)
                .setTitle(Loc.t("Local password for @") + acct.username)
                .setView(lightDialogBox(c, "Stored only on this device, encrypted with Android Keystore (AES-256-GCM). Never uploaded.", password))
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    String pw = password.getText().toString();
                    if (pw.isEmpty()) {
                        Toast.makeText(activity, Loc.t("Enter a password to save locally"), Toast.LENGTH_LONG).show();
                        return;
                    }
                    AccountSwitcher.saveLocalCredential(activity, acct.username, pw);
                    if (onDone != null) onDone.run();
                })
                .setNegativeButton(Loc.t("Cancel"), null);
        if (has) {
            b.setNeutralButton(Loc.t("Remove"), (d, w) -> {
                LocalCredentialVault.remove(activity, acct.username);
                if (onDone != null) onDone.run();
            });
        }
        b.show();
    }

    private static void promptEdit(final Activity activity, final AccountSwitcher.Account acct, final Runnable onDone) {
        final Context c = activity;
        final EditText labelField = field(c, "Label", acct.label != null ? acct.label : acct.username, InputType.TYPE_CLASS_TEXT);
        new AlertDialog.Builder(activity, android.R.style.Theme_Material_Light_Dialog_Alert)
                .setTitle(Loc.t("Rename account label"))
                .setView(lightDialogBox(c, "Username: @" + acct.username, labelField))
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    AccountSwitcher.addOrUpdate(acct.username, labelField.getText().toString(), false);
                    if (onDone != null) onDone.run();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    private static void confirmRemove(final Activity activity, final AccountSwitcher.Account acct, final Runnable onDone) {
        new AlertDialog.Builder(activity, android.R.style.Theme_Material_Light_Dialog_Alert)
                .setTitle(Loc.t("Remove @") + acct.username + Loc.t(" from vault?"))
                .setMessage(Loc.t("This removes the saved username label, its local encrypted password and its vault entry. It does not delete the Snapchat account."))
                .setPositiveButton(Loc.t("Remove"), (d, w) -> {
                    AccountSwitcher.removeAccount(acct.username);
                    if (onDone != null) onDone.run();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    // ------------------------------------------------------------------ signup WebView

    public static final class VaultBridge {
        private final Context ctx;

        VaultBridge(Context c) {
            Context app = c.getApplicationContext();
            this.ctx = app != null ? app : c;
        }

        @JavascriptInterface
        public void onField(String field, String value) {
            android.util.Log.i("ChapChapSignupWeb", "bridge field=" + field + " len=" + (value == null ? 0 : value.length()));
            AccountSwitcher.onSignupField(ctx, field, value);
        }

        @JavascriptInterface
        public void log(String message) {
            android.util.Log.i("ChapChapSignupWeb", String.valueOf(message));
        }
    }

    private static boolean isSnapchatHost(String host) {
        if (host == null) return false;
        String h = host.toLowerCase(Locale.US);
        return h.equals("snapchat.com") || h.endsWith(".snapchat.com");
    }

    private static void showSignup(final Activity activity, final Runnable onClosed) {
        if (activity == null || activity.isFinishing()) return;
        try {
            if (holder.signup != null) {
                try { holder.signup.dismiss(); } catch (Throwable ignored) {}
                holder.signup = null;
            }
            final Context c = activity;
            final WebView[] webRef = new WebView[1];
            final android.app.Dialog dialog = new android.app.Dialog(c, android.R.style.Theme_DeviceDefault_NoActionBar) {
                @Override
                public void onBackPressed() {
                    try {
                        WebView wv = webRef[0];
                        if (wv != null && wv.canGoBack()) {
                            wv.goBack();
                            return;
                        }
                    } catch (Throwable ignored) {
                    }
                    dismiss();
                }
            };
            final boolean[] committed = new boolean[]{false};

            LinearLayout root = new LinearLayout(c);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(WHITE);

            // Header (white, dark status icons).
            LinearLayout bar = new LinearLayout(c);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setGravity(Gravity.CENTER_VERTICAL);
            bar.setBackgroundColor(WHITE);
            bar.setPadding(dp(c, 8), BC.statusBar(c) + dp(c, 4), dp(c, 8), dp(c, 4));
            TextView back = label(c, "\u2039", 30f, INK, false, Gravity.CENTER);
            back.setContentDescription(Loc.t("Back"));
            back.setPadding(dp(c, 10), 0, dp(c, 10), dp(c, 4));
            back.setClickable(true);
            back.setFocusable(true);
            bar.addView(back, lp(dp(c, 48), dp(c, 48)));
            TextView title = label(c, "Sign up", 19f, INK, true, Gravity.CENTER);
            bar.addView(title, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView close = label(c, "\u00d7", 26f, INK, false, Gravity.CENTER);
            close.setContentDescription(Loc.t("Close sign up"));
            close.setPadding(dp(c, 10), 0, dp(c, 10), 0);
            close.setClickable(true);
            close.setFocusable(true);
            bar.addView(close, lp(dp(c, 48), dp(c, 48)));
            root.addView(bar, lp(ViewGroup.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT));

            View divider = new View(c);
            divider.setBackgroundColor(0x14000000);
            root.addView(divider, lp(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(c, 1))));

            final WebView web = new WebView(c);
            webRef[0] = web;
            web.setBackgroundColor(WHITE);
            WebSettings ws = web.getSettings();
            ws.setJavaScriptEnabled(true);
            ws.setDomStorageEnabled(true);
            ws.setDatabaseEnabled(true);
            ws.setJavaScriptCanOpenWindowsAutomatically(true);
            ws.setSupportMultipleWindows(false);
            ws.setLoadsImagesAutomatically(true);
            ws.setAllowFileAccess(false);
            ws.setAllowContentAccess(false);
            ws.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
            ws.setMediaPlaybackRequiresUserGesture(true);
            try {
                CookieManager cm = CookieManager.getInstance();
                cm.setAcceptCookie(true);
                cm.setAcceptThirdPartyCookies(web, true);
            } catch (Throwable ignored) {}
            web.addJavascriptInterface(new VaultBridge(c), "ChapChapVault");
            web.setWebChromeClient(new WebChromeClient() {
                @Override
                public boolean onConsoleMessage(android.webkit.ConsoleMessage cm) {
                    try {
                        if (cm != null) android.util.Log.i("ChapChapSignupWeb", "console " + cm.messageLevel() + " " + cm.message());
                    } catch (Throwable ignored) {
                    }
                    return true;
                }
            });
            web.setWebViewClient(new WebViewClient() {
                @Override
                public void onPageFinished(WebView view, String url) {
                    super.onPageFinished(view, url);
                    try {
                        view.evaluateJavascript(SIGNUP_JS, result -> android.util.Log.i("ChapChapSignupWeb", "js result=" + result));
                    } catch (Throwable ignored) {
                    }
                    try {
                        view.evaluateJavascript("window.scrollTo(0, 0);", null);
                    } catch (Throwable ignored) {
                    }
                }

                @Override
                public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                    if (request == null || request.getUrl() == null) return false;
                    return handleUrl(view, request.getUrl().toString());
                }

                @Override
                public boolean shouldOverrideUrlLoading(WebView view, String url) {
                    return handleUrl(view, url);
                }
            });
            root.addView(web, lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

            back.setOnClickListener(v -> {
                try {
                    if (web.canGoBack()) web.goBack();
                    else dialog.dismiss();
                } catch (Throwable ignored) {
                    dialog.dismiss();
                }
            });
            close.setOnClickListener(v -> dialog.dismiss());

            final Runnable finish = () -> {
                if (committed[0]) return;
                committed[0] = true;
                try { AccountSwitcher.commitSignupDraft(c); } catch (Throwable ignored) {}
                try { AccountSwitcher.clearSignupDraft(c); } catch (Throwable ignored) {}
                try { web.removeJavascriptInterface("ChapChapVault"); } catch (Throwable ignored) {}
                try { web.stopLoading(); } catch (Throwable ignored) {}
                try { web.destroy(); } catch (Throwable ignored) {}
                if (onClosed != null) {
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        try { onClosed.run(); } catch (Throwable ignored) {}
                    }, 120L);
                }
            };

            dialog.setOnDismissListener(d -> finish.run());
            dialog.setContentView(root);
            dialog.setOnShowListener(d -> applyWhiteWindow(dialog));
            dialog.show();
            applyWhiteWindow(dialog);
            holder.signup = dialog;

            web.loadUrl(SIGNUP_URL_STR);
        } catch (Throwable t) {
            Toast.makeText(activity, Loc.t("Sign up page could not open: ") + t.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private static boolean handleUrl(WebView view, String url) {
        if (url == null) return false;
        try {
            String lower = url.toLowerCase(Locale.US);
            if (lower.startsWith("about:") || lower.startsWith("javascript:") || lower.startsWith("data:")) return false;
            URI uri = URI.create(url);
            String scheme = uri.getScheme();
            String host = uri.getHost();
            if (("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) && isSnapchatHost(host)) {
                return false;
            }
            // Block external/Google OAuth redirects so "Continue with Google" cannot take over signup.
            return true;
        } catch (Throwable t) {
            return true;
        }
    }

    private static void applyWhiteWindow(android.app.Dialog dialog) {
        try {
            Window win = dialog.getWindow();
            if (win == null) return;
            if (Build.VERSION.SDK_INT >= 30) win.setDecorFitsSystemWindows(false);
            win.setBackgroundDrawable(new ColorDrawable(WHITE));
            win.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
            win.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            win.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            win.setStatusBarColor(WHITE);
            win.setNavigationBarColor(WHITE);
            int flags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= 26) flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            win.getDecorView().setSystemUiVisibility(flags);
        } catch (Throwable ignored) {
        }
    }
}
