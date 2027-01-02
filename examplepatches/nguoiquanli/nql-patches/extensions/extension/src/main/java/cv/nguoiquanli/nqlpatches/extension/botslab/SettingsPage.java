// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.nqlpatches.extension.botslab;

import android.app.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;

final class SettingsPage {
    private static final int TEAL=0xff00cac4;
    private final Activity activity;
    private final boolean vi, dark;
    private final Set<String> original, pending;
    private final int ink, muted, surface, background;
    private final Dialog dialog;
    private TextView save, title;
    private ScrollView scroll;
    private LinearLayout content;
    private int current=-1, indexY;
    private boolean busy;
    private int style=Settings.theme();

    SettingsPage(Activity a, Set<String> off, boolean darkSurface) {
        activity=a;
        vi=Settings.vi(a);
        dark=style!=0 || darkSurface && (a.getWindow().getDecorView().getSystemUiVisibility()
                & View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR)==0;
        ink=dark?0xfff4f4f5:0xff303134;
        muted=dark?0xffadb3b8:0xff686d72;
        surface=dark?(style==1?0xff161616:0xff212121):Color.WHITE;
        background=dark?(style==1?Color.BLACK:0xff161616):0xfff4f4f4;
        original=off;
        pending=new HashSet<>(off);
        dialog=new Dialog(a,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        dialog.setOwnerActivity(a);
    }
    private int dp(int n) { return Math.round(n*activity.getResources().getDisplayMetrics().density); }
    private String tr(String vn,String en) { return vi?vn:en; }
    private LinearLayout column() {
        LinearLayout l=new LinearLayout(dialog.getContext());
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }
    private TextView label(String text,int size,int color,boolean bold) {
        TextView v=new TextView(dialog.getContext());
        v.setText(text); v.setTextColor(color); v.setTextSize(size);
        v.setGravity(Gravity.CENTER_VERTICAL);
        if (bold) v.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        return v;
    }
    private void ripple(View v) {
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(0x2200b9b0),null,new ColorDrawable(Color.WHITE)));
    }
    private void update() {
        boolean dirty=!original.equals(pending) || style!=Settings.theme();
        save.setEnabled(dirty && !busy);
        save.setAlpha(dirty?1f:0.48f);
        save.setText(busy?tr("Đang lưu…","Saving…"):tr("Lưu","Save"));
    }
    // Keep the accessible switch and its touch target separate from the 51 x 31 dp track.
    private final class Toggle extends CompoundButton {
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        private float position;
        Toggle() {
            super(SettingsPage.this.dialog.getContext());
            setBackground(null);
            setButtonDrawable((Drawable)null);
            setWillNotDraw(false);
        }
        @Override public CharSequence getAccessibilityClassName() { return Switch.class.getName(); }
        @Override protected void onMeasure(int w,int h) { setMeasuredDimension(dp(51),dp(48)); }
        @Override public void setChecked(boolean checked) {
            boolean animate=isLaidOut() && checked!=isChecked();
            super.setChecked(checked);
            float end=checked?1:0;
            if (animator!=null) animator.cancel();
            if (animate) {
                animator=android.animation.ValueAnimator.ofFloat(position,end);
                animator.setDuration(150);
                animator.addUpdateListener(a -> { position=(Float)a.getAnimatedValue(); invalidate(); });
                animator.start();
            } else position=end;
            invalidate();
        }
        private android.animation.ValueAnimator animator;
        @Override protected void onDraw(Canvas canvas) {
            float cy=getHeight()/2f, radius=dp(31)/2f;
            paint.setColor(isChecked()?TEAL:dark?0xff54565a:0xffc9cacc);
            canvas.drawRoundRect(0,cy-radius,getWidth(),cy+radius,radius,radius,paint);
            float fraction=getLayoutDirection()==View.LAYOUT_DIRECTION_RTL?1-position:position;
            paint.setColor(Color.WHITE);
            canvas.drawCircle(radius+(getWidth()-2*radius)*fraction,cy,dp(27)/2f,paint);
        }
    }

    private void themes(LinearLayout card) {
        RadioGroup group=new RadioGroup(dialog.getContext());
        String[] names={tr("Mặc định","Original"),tr("Đen tuyền","Pure black"),tr("Xám tối","Dark gray")};
        for (int i=0;i<names.length;i++) {
            RadioButton option=new RadioButton(dialog.getContext());
            option.setId(View.generateViewId());
            option.setText(names[i]); option.setTextColor(ink); option.setTextSize(16);
            option.setTypeface(Typeface.DEFAULT);
            option.setButtonTintList(new ColorStateList(new int[][]{{android.R.attr.state_checked},{}},new int[]{TEAL,muted}));
            option.setMinHeight(dp(56));
            option.setPadding(dp(10),0,dp(10),0);
            group.addView(option,-1,-2);
            if (style==i) group.check(option.getId());
        }
        group.setPadding(dp(10),0,dp(10),0);
        group.setOnCheckedChangeListener((g,id) -> {
            int selected=g.indexOfChild(g.findViewById(id));
            if (selected>=0) { style=selected; update(); }
        });
        card.addView(group,-1,-2);
    }
    private void item(LinearLayout list,Choices c) {
        LinearLayout row=new LinearLayout(dialog.getContext());
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(58));
        row.setPadding(dp(16),dp(5),dp(16),dp(5));
        TextView text=label(vi?c.vi:c.en,16,ink,false);
        text.setPadding(0,0,dp(12),0);
        row.addView(text,new LinearLayout.LayoutParams(0,-2,1));
        CompoundButton control=new Toggle();
        control.setChecked(!pending.contains(c.id));
        control.setContentDescription(text.getText());
        control.setOnCheckedChangeListener((button,on) -> {
            c.toggle(pending,on);
            update();
        });
        row.addView(control);
        ripple(row);
        row.setOnClickListener(v -> { if (!busy) control.toggle(); });
        list.addView(row,-1,-2);
    }

    Dialog show() {
        Window w=dialog.getWindow();
        w.setBackgroundDrawable(new ColorDrawable(background));
        w.setStatusBarColor(surface);
        w.setNavigationBarColor(background);
        if (!dark) w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        LinearLayout root=column();
        root.setBackgroundColor(background);
        if (Build.VERSION.SDK_INT>=29) w.getDecorView().setForceDarkAllowed(false);
        root.setFitsSystemWindows(true);
        LinearLayout top=new LinearLayout(dialog.getContext());
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setBackgroundColor(surface);
        top.setMinimumHeight(dp(56));
        View back=new View(dialog.getContext()) {
            private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
            protected void onDraw(Canvas c) {
                p.setColor(ink); p.setStrokeWidth(dp(2)); p.setStrokeCap(Paint.Cap.ROUND);
                int x=getWidth()/2, y=getHeight()/2;
                c.drawLine(x+dp(3),y-dp(8),x-dp(5),y,p);
                c.drawLine(x-dp(5),y,x+dp(3),y+dp(8),p);
            }
        };
        ripple(back);
        back.setContentDescription(tr("Quay lại","Back"));
        back.setFocusable(true);
        back.setOnClickListener(v -> leave());
        top.addView(back,dp(54),dp(54));
        title=label("",19,ink,true);
        title.setGravity(Gravity.CENTER);
        top.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        save=label("",16,dark?0xff30dbce:0xff007f78,true);
        save.setPadding(dp(12),0,dp(12),0);
        save.setGravity(Gravity.CENTER);
        save.setMinWidth(dp(60));
        ripple(save);
        save.setOnClickListener(v -> confirm(false));
        top.addView(save,-2,dp(54));
        root.addView(top,-1,-2);
        scroll=new ScrollView(dialog.getContext());
        content=column();
        scroll.addView(content,-1,-2);
        open(-1);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        dialog.setContentView(root);
        dialog.setCancelable(false);
        dialog.setOnKeyListener((d,key,event) -> {
            if (key!=KeyEvent.KEYCODE_BACK) return false;
            if (event.getAction()==KeyEvent.ACTION_UP) leave();
            return true;
        });
        update();
        dialog.show();
        w.setLayout(-1,-1);
        if (Build.VERSION.SDK_INT>=33) Api33.back(dialog,this::leave);
        return dialog;
    }
    // Pages share one pending selection. Navigating never commits preferences
    // or starts the restart flow. Only the index owns the Save action.
    private void open(int group) {
        if (busy) return;
        if (current<0 && group>=0) indexY=scroll.getScrollY();
        current=group;
        boolean index=group<0;
        title.setText(index?tr("Tùy chỉnh bản vá","Patch settings"):Choices.GROUPS[group][vi?0:1]);
        save.setVisibility(index?View.VISIBLE:View.INVISIBLE);
        content.removeAllViews();
        LinearLayout card=column();
        GradientDrawable shape=new GradientDrawable();
        shape.setColor(surface);
        shape.setCornerRadius(dp(16));
        card.setBackground(shape);
        card.setClipToOutline(true);
        content.setPadding(dp(16),dp(16),dp(16),dp(32));
        for (int i=0;i<Choices.GROUPS.length;i++) {
            if (!index && i!=group) continue;
            boolean available=i==7 && Settings.hasThemes();
            for (Choices c:Choices.ALL) if (c.group==i && Settings.available(c)) {
                available=true;
                if (!index) item(card,c);
            }
            if (!available) continue;
            if (index) category(card,i);
            else if (i==7) themes(card);
        }
        if (card.getChildCount()==0) content.addView(label(tr("Chưa có bản vá có thể tùy chỉnh.",
                "No configurable patches installed."),14,muted,false));
        else content.addView(card,-1,-2);
        scroll.post(() -> { if (current==group) scroll.scrollTo(0,index?indexY:0); });
        if (dialog.isShowing()) title.announceForAccessibility(title.getText());
        update();
    }

    private void category(LinearLayout card,int group) {
        LinearLayout row=new LinearLayout(dialog.getContext());
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(58));
        row.setPadding(dp(16),dp(8),dp(16),dp(8));
        row.addView(label(Choices.GROUPS[group][vi?0:1],16,ink,false),new LinearLayout.LayoutParams(0,-2,1));
        if (group==7) {
            String[] names={tr("Mặc định","Original"),tr("Đen tuyền","Pure black"),tr("Xám tối","Dark gray")};
            row.addView(label(names[style],14,muted,false));
        }
        TextView arrow=label("›",25,muted,false);
        arrow.setPadding(dp(12),0,0,0);
        arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(arrow);
        row.setFocusable(true);
        row.setOnClickListener(v -> open(group));
        ripple(row);
        card.addView(row,-1,-2);
    }

    private static class Api33 {
        static void back(Dialog d,Runnable close) {
            d.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(0,close::run);
        }
    }
    private void leave() {
        if (busy) return;
        if (current>=0) { open(-1); return; }
        if (pending.equals(original) && style==Settings.theme()) dialog.dismiss(); else confirm(true);
    }
    private TextView action(String title,int color) {
        TextView button=label(title,16,color,true);
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(dp(52));
        button.setPadding(dp(10),dp(10),dp(10),dp(10));
        button.setFocusable(true);
        ripple(button);
        return button;
    }
    private void confirm(boolean leaving) {
        if (busy || current>=0) return;
        Dialog prompt=new Dialog(dialog.getContext(),dark?android.R.style.Theme_Material_Dialog_NoActionBar:
                android.R.style.Theme_Material_Light_Dialog_NoActionBar);
        prompt.setOwnerActivity(activity);
        Window window=prompt.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.setDimAmount(0.42f);
        if (Build.VERSION.SDK_INT>=29) window.getDecorView().setForceDarkAllowed(false);
        LinearLayout card=column();
        GradientDrawable shape=new GradientDrawable();
        shape.setColor(surface);
        shape.setCornerRadius(dp(20));
        card.setBackground(shape);
        card.setClipToOutline(true);
        TextView heading=label(tr("Lưu và khởi động lại?","Save and restart?"),18,ink,true);
        heading.setGravity(Gravity.CENTER);
        heading.setPadding(dp(20),dp(24),dp(20),dp(10));
        card.addView(heading,-1,-2);
        TextView message=label(tr("Botslab sẽ dừng phiên xem camera và mở lại để áp dụng thay đổi.",
                "Camera viewing will stop and Botslab will reopen to apply your changes."),15,muted,false);
        message.setGravity(Gravity.CENTER);
        message.setPadding(dp(22),0,dp(22),dp(22));
        card.addView(message,-1,-2);
        int line=dark?0xff393b3e:0xffe9ebed;
        View rule=new View(dialog.getContext());
        rule.setBackgroundColor(line);
        card.addView(rule,-1,1);
        LinearLayout buttons=new LinearLayout(dialog.getContext());
        TextView cancel=action(leaving?tr("Bỏ thay đổi","Discard"):tr("Hủy","Cancel"),muted);
        TextView accept=action(tr("Lưu và mở lại","Save and restart"),dark?0xff30dbce:0xff007f78);
        cancel.setOnClickListener(v -> { prompt.dismiss(); if (leaving) dialog.dismiss(); });
        accept.setOnClickListener(v -> { prompt.dismiss(); commit(); });
        buttons.addView(cancel,new LinearLayout.LayoutParams(0,-1,1));
        View divider=new View(dialog.getContext());
        divider.setBackgroundColor(line);
        buttons.addView(divider,1,-1);
        buttons.addView(accept,new LinearLayout.LayoutParams(0,-1,1));
        card.addView(buttons,-1,-2);
        ScrollView container=new ScrollView(dialog.getContext());
        container.addView(card,-1,-2);
        prompt.setContentView(container);
        prompt.setCanceledOnTouchOutside(true);
        prompt.show();
        window.setLayout(Math.min(dp(352),Math.round(dialog.getWindow().getDecorView().getWidth()*0.87f)),-2);
    }
    private void commit() {
        busy=true;
        update();
        Set<String> next=new HashSet<>(pending);
        new Thread(() -> {
            try {
                Settings.save(next,style);
                activity.runOnUiThread(() -> {
                    if (!dialog.isShowing()) return;
                    dialog.dismiss();
                    RestartActivity.restart(activity);
                });
            } catch (Exception e) {
                activity.runOnUiThread(() -> {
                    if (!dialog.isShowing()) return;
                    busy=false;
                    update();
                    Toast.makeText(activity,tr("Không lưu được. Hãy kiểm tra dung lượng trống.",
                            "Could not save. Check available storage."),Toast.LENGTH_LONG).show();
                });
            }
        },"BotslabSettings").start();
    }
}
