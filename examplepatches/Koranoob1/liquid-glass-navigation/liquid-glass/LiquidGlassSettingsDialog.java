package app.morphe.extension.youtube.settings.preference;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

import app.morphe.extension.shared.settings.IntegerSetting;
import app.morphe.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.morphe.extension.shared.theme.ThemeUtils;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.youtube.settings.Settings;

/** Runtime-only settings panel. No additional APK resource IDs or XML. */
@SuppressWarnings("deprecation")
final class LiquidGlassSettingsDialog {
    private static final int[][] PRESETS = {{28,65,25,50},{16,85,10,64},{90,45,65,40}};
    private static final IntegerSetting[] SETTINGS = {
        Settings.LIQUID_GLASS_BLUR, Settings.LIQUID_GLASS_REFRACTION,
        Settings.LIQUID_GLASS_OPACITY, Settings.LIQUID_GLASS_HIGHLIGHT
    };
    private final Context context;
    private final boolean ko;
    private final int ink = ThemeUtils.getDialogTextColor();
    private final int surface = ThemeUtils.getEditTextBackground();
    private final int accent = ThemeUtils.getOkButtonBackgroundColor();
    private final int accentInk = ThemeUtils.getOkButtonTextColor();
    private final int secondary = blend(ThemeUtils.getDialogBackgroundColor(), ink, 0.68f);
    private final int stroke = blend(surface, ink, 0.19f);
    private final int[] custom = new int[4];
    private final TextView[] choices = new TextView[4];
    private final SeekBar[] bars = new SeekBar[4];
    private final TextView[] numbers = new TextView[4];
    private Switch enabled, power, touch, haptic, minimize, shortsVideo, playerVideo;
    private LinearLayout controls;
    private TextView presetSummary, valuesSummary;
    private LiquidGlassBarPreview preview;
    private TextView previewNote;
    private int selected;
    private int quality;
    private final TextView[] qualityChoices=new TextView[3];

    static void show(Context context, boolean ko) {
        if (context instanceof Activity activity) {
            View focus = activity.getCurrentFocus();
            if (focus != null) {
                InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
            }
        }
        new LiquidGlassSettingsDialog(context, ko).open();
    }

    private LiquidGlassSettingsDialog(Context context, boolean ko) {
        this.context = context;
        this.ko = ko;
        selected = Settings.LIQUID_GLASS_PRESET.get().ordinal();
        quality=Settings.LIQUID_GLASS_QUALITY.get().ordinal();
        for (int i=0; i<4; i++) custom[i] = Math.max(0,Math.min(100,SETTINGS[i].get()));
    }

    private String tr(String kr,String en) { return ko ? kr : en; }
    private int dp(float n) { return Math.round(n*context.getResources().getDisplayMetrics().density); }
    private static int blend(int a,int b,float f) {
        return Color.rgb(Math.round(Color.red(a)*(1-f)+Color.red(b)*f),
                Math.round(Color.green(a)*(1-f)+Color.green(b)*f),
                Math.round(Color.blue(a)*(1-f)+Color.blue(b)*f));
    }
    private GradientDrawable rounded(int fill,int edge,int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill); d.setCornerRadius(dp(radius));
        if (edge != 0) d.setStroke(dp(1),edge);
        return d;
    }
    private LinearLayout column() {
        LinearLayout v=new LinearLayout(context); v.setOrientation(LinearLayout.VERTICAL); return v;
    }
    private LinearLayout horizontal() {
        LinearLayout v=new LinearLayout(context); v.setGravity(Gravity.CENTER_VERTICAL); return v;
    }
    private TextView text(String value,int size,int color,boolean strong) {
        TextView t=new TextView(context); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if(strong) t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        t.setIncludeFontPadding(false);
        return t;
    }
    private void add(LinearLayout parent,View child,int height,int top) {
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,height < 0 ? height : dp(height));
        p.topMargin=dp(top); parent.addView(child,p);
    }
    private LinearLayout panel(LinearLayout parent,int top) {
        LinearLayout c=column(); c.setBackground(rounded(surface,0,18));
        c.setPadding(dp(14),dp(12),dp(14),dp(12)); add(parent,c,-2,top); return c;
    }
    private void heading(LinearLayout parent,String label) {
        add(parent,text(label,12,secondary,true),-2,14);
    }
    private Switch toggle(LinearLayout parent,String title,String detail,boolean checked) {
        LinearLayout row=horizontal();
        LinearLayout labels=column();
        labels.addView(text(title,15,ink,true));
        if(!detail.isEmpty()) add(labels,text(detail,12,secondary,false),-2,5);
        row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
        Switch s=new Switch(context);
        s.setContentDescription(title);
        s.setChecked(checked);
        s.setMinHeight(dp(48));
        int[][] states={{android.R.attr.state_checked},{-android.R.attr.state_checked}};
        s.setThumbTintList(new ColorStateList(states,new int[]{accentInk,secondary}));
        s.setTrackTintList(new ColorStateList(states,new int[]{accent,stroke}));
        row.addView(s,new LinearLayout.LayoutParams(-2,-2));
        row.setOnClickListener(v->s.toggle());
        add(parent,row,-2,0); return s;
    }
    private void open() {
        LinearLayout root=column();
        root.setPadding(0,0,0,dp(8));
        // V12.44: the real glass, above the scrolling part, so it stays in view while a slider is dragged.
        LinearLayout top=column();
        preview=new LiquidGlassBarPreview(context,ko);
        add(top,preview,LiquidGlassBarPreview.HEIGHT_DP,0);
        previewNote=text("",11,secondary,false);
        add(top,previewNote,-2,6);
        final int screen=context.getResources().getDisplayMetrics().heightPixels;
        // A low screen, such as in landscape, has no room for both. The preview then scrolls too.
        final boolean pinned=screen>=dp(560);
        final int maximum=Math.round(screen*0.63f)-(pinned?dp(LiquidGlassBarPreview.HEIGHT_DP+36):0);
        if(!pinned) add(root,top,-2,0);
        if (!Settings.NAVIGATION_BAR_GLASS.get()) {
            add(root,text(tr("기본 글래스 하단바를 먼저 켜세요.","Enable the standard glass navigation bar first."),13,secondary,false),-2,0);
        }
        LinearLayout master=panel(root,0);
        enabled=toggle(master,tr("리퀴드 글래스","Liquid Glass"),tr("커스텀 유리 효과 사용","Use custom glass optics"),Settings.LIQUID_GLASS_ENABLED.get());

        heading(root,tr("유리 스타일","GLASS STYLE"));
        String[] names=ko?new String[]{"균형","투명","틴트","사용자 지정"}:new String[]{"Balanced","Clear","Tinted","Custom"};
        for(int r=0;r<2;r++) {
            LinearLayout row=horizontal();
            for(int c=0;c<2;c++) {
                int i=r*2+c;
                TextView button=text(names[i],14,ink,true);
                button.setGravity(Gravity.CENTER);
                button.setMinHeight(dp(46));
                button.setPadding(dp(6),0,dp(6),0);
                button.setFocusable(true); button.setClickable(true);
                button.setOnClickListener(v->{selected=i;refresh();});
                LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(48),1);
                if(c==1)p.leftMargin=dp(8);
                row.addView(button,p); choices[i]=button;
            }
            add(root,row,-2,8);
        }
        presetSummary=text("",13,secondary,false);
        add(root,presetSummary,-2,8);
        valuesSummary=text("",12,secondary,false);
        add(root,valuesSummary,-2,5);

        controls=panel(root,12);
        String[] labels=ko?new String[]{"배경 흐림","굴절 강도","유리 불투명도","반사광"}:new String[]{"Blur","Refraction","Tint opacity","Reflection"};
        for(int i=0;i<4;i++) {
            final int index=i;
            LinearLayout row=horizontal();
            row.addView(text(labels[i],14,ink,true),new LinearLayout.LayoutParams(0,-2,1));
            numbers[i]=text("",13,secondary,true); row.addView(numbers[i]);
            add(controls,row,-2,i==0?0:8);
            SeekBar bar=new SeekBar(context); bars[i]=bar; bar.setMax(100);
            bar.setContentDescription(labels[i]);
            bar.setProgressTintList(ColorStateList.valueOf(accent));
            bar.setThumbTintList(ColorStateList.valueOf(accent));
            bar.setProgressBackgroundTintList(ColorStateList.valueOf(stroke));
            bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
                public void onProgressChanged(SeekBar v,int n,boolean fromUser){
                    numbers[index].setText(n+"%");
                    if(fromUser){custom[index]=n;updatePreview();}
                }
                public void onStartTrackingTouch(SeekBar v){}
                public void onStopTrackingTouch(SeekBar v){}
            });
            add(controls,bar,40,2);
        }

        heading(root,tr("렌더링 품질","RENDER QUALITY"));
        LinearLayout qualityRow=horizontal();
        String[] qualityNames=ko?new String[]{"절전","균형","고품질"}:new String[]{"Eco","Balanced","High"};
        for(int i=0;i<3;i++){
            final int index=i;
            TextView button=text(qualityNames[i],13,ink,true);
            button.setGravity(Gravity.CENTER);button.setFocusable(true);button.setClickable(true);
            button.setOnClickListener(v->{quality=index;refresh();});
            LinearLayout.LayoutParams qp=new LinearLayout.LayoutParams(0,dp(46),1);
            if(i>0)qp.leftMargin=dp(6);
            qualityRow.addView(button,qp);qualityChoices[i]=button;
        }
        add(root,qualityRow,-2,8);
        add(root,text(tr("고품질은 배경을 더 자주 갱신하고 가장자리에 옅은 색 분산을 더합니다. 절전은 기본 배경을 우선하고 플레이어 버튼 유리의 영상을 절반만 갱신합니다.","High updates the backdrop more often and adds a faint colour split at the edge. Eco prefers the native backdrop and updates the video in the player button glass half as often."),12,secondary,false),-2,8);
        heading(root,tr("성능 및 움직임","PERFORMANCE & MOTION"));
        LinearLayout performance=panel(root,8);
        power=toggle(performance,tr("자동 절전","Automatic battery saver"),tr("절전 또는 심한 발열 시 굴절 효과 줄이기","Reduce lens effects during battery saver or severe thermal stress"),Settings.LIQUID_GLASS_POWER_SAVER.get());
        View divider=new View(context); divider.setBackgroundColor(stroke); add(performance,divider,1,8);
        touch=toggle(performance,tr("터치 애니메이션","Touch animation"),tr("탄성 렌즈 및 선택 탭 드래그","Spring lens and drag to select"),Settings.LIQUID_GLASS_TOUCH.get());
        View hapticDivider=new View(context); hapticDivider.setBackgroundColor(stroke); add(performance,hapticDivider,1,8);
        haptic=toggle(performance,tr("드래그 햅틱","Drag haptics"),tr("다른 탭에 닿을 때 가볍게 진동","Light tick when crossing a tab"),Settings.LIQUID_GLASS_HAPTIC.get());
        View minimizeDivider=new View(context); minimizeDivider.setBackgroundColor(stroke); add(performance,minimizeDivider,1,8);
        minimize=toggle(performance,tr("작아지며 사라지기","Shrink away on scroll"),tr("스크롤로 하단바가 숨을 때 미끄러지는 대신 작아지며 사라짐","When scrolling hides the bar, shrink and fade it instead of sliding it out"),Settings.LIQUID_GLASS_MINIMIZE.get());
        View videoDivider=new View(context); videoDivider.setBackgroundColor(stroke); add(performance,videoDivider,1,8);
        // V12.14.1: independent of the bar's Liquid Glass switch; used by the Liquid Glass buttons patch.
        shortsVideo=toggle(performance,tr("Shorts 영상 유리","Shorts video glass"),tr("Shorts 버튼 원에 영상 굴절 (초당 10회 영상 복사, 배터리 사용 증가)","Refract the video in Shorts button circles (copies the video 10 times a second, uses more battery)"),Settings.LIQUID_GLASS_SHORTS_VIDEO.get());
        View playerDivider=new View(context); playerDivider.setBackgroundColor(stroke); add(performance,playerDivider,1,8);
        playerVideo=toggle(performance,tr("플레이어 버튼 유리","Player button glass"),tr("영상과 함께 움직이는 유리 (버튼이 보일 때만 영상 프레임마다 복사)","Glass that moves with the video (copies each frame of the video, only while the buttons show)"),Settings.LIQUID_GLASS_PLAYER_VIDEO.get());
        add(root,text(tr("저장 후 앱을 재시작하면 적용됩니다.","Changes apply after restarting YouTube."),12,secondary,false),-2,12);
        enabled.setOnCheckedChangeListener((b,on)->refresh());
        refresh();

        ScrollView scroll=new ScrollView(context){
            @Override protected void onMeasure(int w,int h){
                int supplied=MeasureSpec.getMode(h)==MeasureSpec.UNSPECIFIED?maximum:Math.min(maximum,MeasureSpec.getSize(h));
                super.onMeasure(w,MeasureSpec.makeMeasureSpec(supplied,MeasureSpec.AT_MOST));
            }
        };
        scroll.setFillViewport(false); scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(root,new ScrollView.LayoutParams(-1,-2));
        CustomDialog.Builder builder=new CustomDialog.Builder(context).setTitle(tr("리퀴드 글래스","Liquid Glass"));
        if(pinned){
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
            p.bottomMargin=dp(12); builder.addContent(top,p);
        }
        CustomDialog dialog=builder.addContent(scroll,new LinearLayout.LayoutParams(-1,-2))
                .setNeutralButton(tr("초기화","Reset"),()->{
                    System.arraycopy(PRESETS[0],0,custom,0,4); selected=0; quality=1;
                    enabled.setChecked(true); power.setChecked(true); touch.setChecked(true); haptic.setChecked(false); minimize.setChecked(true); shortsVideo.setChecked(true); playerVideo.setChecked(true); refresh();
                }).keepOpenOnNeutralClick()
                .setCancelButton()
                .setOkButton(tr("저장","Save"),this::save)
                .build();
        Window window=dialog.getDialog().getWindow();
        if(window!=null) window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN|WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        dialog.show();
    }
    private int[] values(){return selected==3?custom:PRESETS[selected];}
    private void updatePreview(){
        int[] v=values();
        valuesSummary.setText(tr("흐림 ","Blur ")+v[0]+"%  ·  "+tr("굴절 ","Lens ")+v[1]+"%  ·  "+tr("틴트 ","Tint ")+v[2]+"%");
        preview.show(enabled.isChecked(),v,quality);
        previewNote.setText(quality==0&&enabled.isChecked()
                ?tr("실제 하단바와 같은 유리 · 절전은 앱이 주는 배경에 따라 조금 다를 수 있음","Same glass as the bar · with Eco the app's own backdrop can look slightly different")
                :tr("실제 하단바와 같은 유리 · 위아래로 끌어 보기","Same glass as the bar · drag it up or down"));
    }
    private void refresh(){
        boolean active=enabled.isChecked();
        for(int i=0;i<3;i++){
            boolean chosen=i==quality;
            qualityChoices[i].setBackground(rounded(chosen?accent:surface,chosen?0:stroke,14));
            qualityChoices[i].setTextColor(chosen?accentInk:ink);
            qualityChoices[i].setSelected(chosen);qualityChoices[i].setEnabled(active);
            qualityChoices[i].setAlpha(active?1f:0.5f);
        }
        for(int i=0;i<4;i++){
            boolean chosen=i==selected;
            choices[i].setBackground(rounded(chosen?accent:surface,chosen?0:stroke,14));
            choices[i].setTextColor(chosen?accentInk:ink);
            choices[i].setSelected(chosen);
            choices[i].setEnabled(active);
            choices[i].setAlpha(active?1f:0.5f);
        }
        String[] descriptions=ko?new String[]{"맑으면서 아이콘도 잘 보이는 기본 유리","뒤 화면이 선명하게 비치고 가장자리가 크게 휘는 유리","뒤 글자를 흐리게 지워 아이콘이 가장 잘 보이는 유리","네 가지 광학 효과를 직접 조절"}:
            new String[]{"The default: clear, with readable icons","The page shows through, with strongly bent edges","Blurs the text behind, for the most readable icons","Tune all four optical controls"};
        presetSummary.setText(descriptions[selected]);
        controls.setVisibility(active&&selected==3?View.VISIBLE:View.GONE);
        power.setEnabled(active); touch.setEnabled(active);
        for(int i=0;i<4;i++){
            bars[i].setProgress(custom[i]); numbers[i].setText(custom[i]+"%");
        }
        updatePreview();
    }
    private void save(){
        Settings.LiquidGlassPreset preset=Settings.LiquidGlassPreset.values()[selected];
        boolean changed=Settings.LIQUID_GLASS_ENABLED.get()!=enabled.isChecked()
                || Settings.LIQUID_GLASS_PRESET.get()!=preset
                || Settings.LIQUID_GLASS_QUALITY.get().ordinal()!=quality
                || Settings.LIQUID_GLASS_POWER_SAVER.get()!=power.isChecked()
                || Settings.LIQUID_GLASS_TOUCH.get()!=touch.isChecked()
                || Settings.LIQUID_GLASS_HAPTIC.get()!=haptic.isChecked()
                || Settings.LIQUID_GLASS_MINIMIZE.get()!=minimize.isChecked()
                || Settings.LIQUID_GLASS_SHORTS_VIDEO.get()!=shortsVideo.isChecked()
                || Settings.LIQUID_GLASS_PLAYER_VIDEO.get()!=playerVideo.isChecked();
        for(int i=0;i<4;i++) changed|=SETTINGS[i].get()!=custom[i];
        if(!changed)return;
        Settings.LIQUID_GLASS_ENABLED.save(enabled.isChecked());
        Settings.LIQUID_GLASS_PRESET.save(preset);
        Settings.LIQUID_GLASS_QUALITY.save(Settings.LiquidGlassQuality.values()[quality]);
        for(int i=0;i<4;i++) SETTINGS[i].save(custom[i]);
        Settings.LIQUID_GLASS_POWER_SAVER.save(power.isChecked());
        Settings.LIQUID_GLASS_TOUCH.save(touch.isChecked());
        Settings.LIQUID_GLASS_HAPTIC.save(haptic.isChecked());
        Settings.LIQUID_GLASS_MINIMIZE.save(minimize.isChecked());
        Settings.LIQUID_GLASS_SHORTS_VIDEO.save(shortsVideo.isChecked());
        Settings.LIQUID_GLASS_PLAYER_VIDEO.save(playerVideo.isChecked());
        AbstractPreferenceFragment.setRestartNeeded();
    }
}
