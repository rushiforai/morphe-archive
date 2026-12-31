package e.e.a;
import android.app.*;
import android.animation.*;
import android.graphics.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.*;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.function.IntConsumer;

/** Shared native NG controls. Layout is sized in dp, never fixed text heights. */
final class NgWidgets269 {
 static int dp(Context c,int n){return PanelUi.dp(c,n);}
 static String tr(Context c,String j,String e,String z){return PanelUi.tr(c,j,e,z);}
 static boolean compact(Context c){return c.getResources().getConfiguration().screenWidthDp<400||c.getResources().getConfiguration().fontScale>1.15f;}
 static void space(LinearLayout parent,int n){View v=new View(parent.getContext());parent.addView(v,new LinearLayout.LayoutParams(1,dp(parent.getContext(),n)));}
 static void group(LinearLayout row,View... views){Context c=row.getContext();row.setOrientation(LinearLayout.HORIZONTAL);for(int i=0;i<views.length;i++){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);if(i>0)p.setMarginStart(dp(c,8));row.addView(views[i],p);}}
 static boolean glass(Context c){return UiDialogs.glassPref27(c,"nicoid_glass_choice_dialogs");}
 static int blend(int a,int b,float t){return Color.rgb(Math.round(Color.red(a)*(1-t)+Color.red(b)*t),Math.round(Color.green(a)*(1-t)+Color.green(b)*t),Math.round(Color.blue(a)*(1-t)+Color.blue(b)*t));}
 static int translucent(Context c,int color,int alpha){return glass(c)?(color&0xffffff)|(alpha<<24):color;}
 static void segmentFace(TextView v,boolean selected,int position,int count,boolean chip,boolean animate){
    Context c=v.getContext();int ink=PanelUi.ink(c),surface=UiDialogs.surface(c);
    GradientDrawable bg=new GradientDrawable();bg.setColor(selected?0x33ffffff:Color.TRANSPARENT);bg.setStroke(dp(c,1),blend(surface,ink,.27f));
    float outside=dp(c,chip?18:20),inside=dp(c,selected?14:5);
    boolean rtl=v.getLayoutDirection()==View.LAYOUT_DIRECTION_RTL;
    float left=chip||position==(rtl?count-1:0)?outside:inside,right=chip||position==(rtl?0:count-1)?outside:inside;
    float[] target={left,left,right,right,right,right,left,left};
    Object previous=v.getTag();if(previous instanceof ValueAnimator)((ValueAnimator)previous).cancel();
    bg.setCornerRadii(target);
    if(animate&&!chip&&ExpressiveMotion264.startEnabled(v)){float old=dp(c,selected?5:14);float l0=left==outside?outside:old,r0=right==outside?outside:old;ValueAnimator anim=ValueAnimator.ofFloat(0,1);anim.setDuration(280);anim.setInterpolator(ExpressiveMotion264.fastSpatial());anim.addUpdateListener(a->{float f=Math.max(0,Math.min(1,(Float)a.getAnimatedValue()));float l=l0+(left-l0)*f,r=r0+(right-r0)*f;bg.setCornerRadii(new float[]{l,l,r,r,r,r,l,l});});v.setTag(anim);anim.start();}
    InsetDrawable visual=new InsetDrawable(bg,0,dp(c,chip?7:3),0,dp(c,chip?7:3));
    v.setBackground(new RippleDrawable(ColorStateList.valueOf(PressFeedback.neutral(c)),visual,null));v.setTextColor(selected?UiDialogs.accent(c):ink);v.setGravity(Gravity.CENTER);v.setMinHeight(dp(c,48));v.setPadding(dp(c,10),0,dp(c,10),0);v.setSelected(selected);
 }
 static void motion(View v){v.animate().cancel();v.setAlpha(1);v.setScaleX(1);v.setScaleY(1);if(ExpressiveMotion264.startEnabled(v)){v.setAlpha(.65f);v.animate().alpha(1).setDuration(180).setInterpolator(ExpressiveMotion264.fastEffects()).start();}}
 static void reveal(View v,boolean visible){v.animate().cancel();v.setAlpha(1);v.setTranslationY(0);v.setVisibility(visible?View.VISIBLE:View.GONE);if(visible&&ExpressiveMotion264.startEnabled(v)){v.setTranslationY(-dp(v.getContext(),8));v.animate().translationY(0).setDuration(240).setInterpolator(ExpressiveMotion264.fastSpatial()).start();}}
 static final class Strip extends LinearLayout {
    final String[] labels;final int style;final TextView[] cells;IntConsumer listener;int current;float x,w;ValueAnimator indicator;
    final Paint paint=new Paint(3);
    Strip(Context c,String[] values,int type,int selected,IntConsumer action){super(c);labels=values;style=type;current=selected;listener=action;cells=new TextView[values.length];setOrientation(HORIZONTAL);setWillNotDraw(false);for(int i=0;i<values.length;i++){final int n=i;TextView t=new TextView(c);t.setText(values[i]);t.setTextSize(type==2?12:14);t.setMaxLines(1);t.setHorizontallyScrolling(false);t.setGravity(Gravity.CENTER);t.setMinHeight(dp(c,48));t.setMinWidth(dp(c,48));t.setPadding(dp(c,10),dp(c,3),dp(c,10),dp(c,3));t.setClickable(true);t.setFocusable(true);cells[i]=t;LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(type==2?-2:0,-2,type==2?0:1);if(i>0)p.setMarginStart(dp(c,type==1?2:type==2?4:0));addView(t,p);t.setOnClickListener(v->listener.accept(n));}update(selected,false);}
    void update(int n,boolean animate){int old=current;current=n;for(int i=0;i<cells.length;i++){TextView t=cells[i];if(style==0){t.setSelected(i==n);t.setTextColor(i==n?UiDialogs.accent(getContext()):PanelUi.ink(getContext()));PressFeedback.apply(t);}else if(old!=n||!animate)segmentFace(t,i==n,i,cells.length,style==2,animate&&(i==old||i==n));if(animate&&old!=n&&(i==old||i==n)&&style!=0&&ExpressiveMotion264.startEnabled(t)){t.setScaleX(.95f);t.setScaleY(.95f);t.animate().scaleX(1).scaleY(1).setDuration(300).setInterpolator(ExpressiveMotion264.fastSpatial()).start();}}if(style==0){if(indicator!=null)indicator.cancel();float target=cells[n].getLeft(),width=cells[n].getWidth();if(animate&&old!=n&&width>0&&ExpressiveMotion264.startEnabled(this)){final float sx=x,sw=w;indicator=ValueAnimator.ofFloat(0,1);indicator.setInterpolator(ExpressiveMotion264.indicator());indicator.setDuration(300);indicator.addUpdateListener(a->{float f=(Float)a.getAnimatedValue();x=sx+(target-sx)*f;w=sw+(width-sw)*f;invalidate();});indicator.start();}else{x=target;w=width;invalidate();}}}
    protected void onLayout(boolean changed,int l,int t,int r,int b){super.onLayout(changed,l,t,r,b);if(changed){if(indicator!=null)indicator.cancel();x=cells[current].getLeft();w=cells[current].getWidth();invalidate();}}
    protected void dispatchDraw(Canvas c){super.dispatchDraw(c);if(style==0){paint.setColor(UiDialogs.accent(getContext()));float h=dp(getContext(),3);c.drawRoundRect(x,getHeight()-h,x+w,getHeight(),h/2,h/2,paint);}}
    protected void onDetachedFromWindow(){if(indicator!=null)indicator.cancel();for(View v:cells){if(v.getTag() instanceof ValueAnimator){((ValueAnimator)v.getTag()).end();v.setTag(null);}v.animate().cancel();v.setScaleX(1);v.setScaleY(1);}super.onDetachedFromWindow();}
 }
 static void strip(LinearLayout row,String[] labels,int selected,IntConsumer listener,int style){Context c=row.getContext();Object tag=row.getTag();if(tag instanceof Strip){Strip existing=(Strip)tag;if(existing.style==style&&java.util.Arrays.equals(existing.labels,labels)){existing.listener=listener;existing.update(selected,true);return;}}row.removeAllViews();Strip strip=new Strip(c,labels,style,selected,listener);row.setTag(strip);{HorizontalScrollView scroll=new HorizontalScrollView(c);scroll.setHorizontalScrollBarEnabled(false);scroll.setFillViewport(true);for(View cell:strip.cells){LinearLayout.LayoutParams p=(LinearLayout.LayoutParams)cell.getLayoutParams();p.width=-2;p.weight=style==2?0:1;}scroll.addView(strip,new FrameLayout.LayoutParams(-2,-2));row.addView(scroll,new LinearLayout.LayoutParams(-1,-2));}}
 static void segments(LinearLayout row,String[] labels,int selected,IntConsumer listener){strip(row,labels,selected,listener,1);}
 static void tabs(LinearLayout row,String[] labels,int selected,IntConsumer listener){strip(row,labels,selected,listener,0);}
 static void chips(LinearLayout row,String[] labels,int selected,IntConsumer listener){strip(row,labels,selected,listener,2);}
 static Button icon(Context c,String glyph,String description){Button b=PanelUi.button(c,glyph);b.setText(glyph);b.setTextSize(20);b.setAllCaps(false);b.setPadding(0,0,0,0);b.setMinWidth(dp(c,48));b.setMinHeight(dp(c,48));b.setContentDescription(description);b.setBackgroundColor(Color.TRANSPARENT);b.setTextColor(PanelUi.ink(c));PressFeedback.apply(b);return b;}
 static void menu(View anchor,String[] labels,IntConsumer action){menu(anchor,labels,null,action);}
 static void menu(View anchor,String[] labels,int[] icons,IntConsumer action){
    Context c=anchor.getContext();LinearLayout body=PanelUi.column(UiTheme191.context(c));body.setPadding(dp(c,8),dp(c,8),dp(c,8),dp(c,8));body.setBackgroundColor(Color.TRANSPARENT);
    PopupWindow popup=new PopupWindow(body,-2,-2,true);popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));popup.setOutsideTouchable(true);popup.setElevation(dp(c,8));
    for(int i=0;i<labels.length;i++){final int n=i;TextView t=PanelUi.text(c,labels[i],14);if(icons!=null&&i<icons.length&&icons[i]!=0){
        Drawable icon=c.getDrawable(icons[i]).mutate();icon.setTint(PanelUi.ink(c));icon.setBounds(0,0,dp(c,20),dp(c,20));t.setCompoundDrawablesRelative(icon,null,null,null);t.setCompoundDrawablePadding(dp(c,12));}
        t.setGravity(Gravity.CENTER_VERTICAL);t.setPadding(dp(c,12),dp(c,4),dp(c,12),dp(c,4));t.setMinHeight(dp(c,48));PressFeedback.apply(t);body.addView(t,new LinearLayout.LayoutParams(-1,-2));t.setOnClickListener(v->{popup.dismiss();action.accept(n);});}
    ScrollView scroll=new ScrollView(c);scroll.setBackground(PanelUi.round(c,UiDialogs.surface(c),18));scroll.addView(body,new FrameLayout.LayoutParams(-1,-2));popup.setContentView(scroll);
    int maxWidth=Math.max(dp(c,48),anchor.getRootView().getWidth()-dp(c,24));
    int desired=dp(c,48);for(int i=0;i<body.getChildCount();i++){TextView row=(TextView)body.getChildAt(i);desired=Math.max(desired,body.getPaddingLeft()+body.getPaddingRight()+row.getCompoundPaddingLeft()+row.getCompoundPaddingRight()+(int)Math.ceil(android.text.Layout.getDesiredWidth(row.getText(),row.getPaint())));}
    int width=Math.min(maxWidth,desired);
    body.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),0);
    popup.setWidth(width);popup.setHeight(Math.min(body.getMeasuredHeight(),popup.getMaxAvailableHeight(anchor)));popup.showAsDropDown(anchor,0,0,Gravity.END);UiDialogs.glassPopup24(popup,anchor);motion(body);
 }
 static final class RuleIcon extends Drawable{
    final Paint p=new Paint(3);final int kind;RuleIcon(int color,int kind){p.setColor(color);this.kind=kind;}
    public void draw(Canvas c){Rect b=getBounds();c.save();c.translate(b.left,b.top);c.scale(b.width()/24f,b.height()/24f);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.8f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
    if(kind==0){c.drawLine(4,20,10,4,p);c.drawLine(10,4,16,20,p);c.drawLine(7,13,13,13,p);c.drawRoundRect(16,10,21,20,2,2,p);}
    else if(kind==1||kind==4){c.drawCircle(12,8,4,p);c.drawArc(4,12,20,26,200,140,false,p);}
    else if(kind==2){c.drawLine(8,5,2,12,p);c.drawLine(2,12,8,19,p);c.drawLine(16,5,22,12,p);c.drawLine(22,12,16,19,p);}
    else if(kind==3){c.drawRoundRect(3,5,21,19,3,3,p);c.drawLine(8,9,16,9,p);c.drawLine(8,14,16,14,p);}
    else{c.drawRoundRect(4,4,20,20,3,3,p);if(kind==6){c.drawLine(7,12,11,16,p);c.drawLine(11,16,18,8,p);}}c.restore();}
    public void setAlpha(int a){p.setAlpha(a);}public void setColorFilter(ColorFilter f){p.setColorFilter(f);}public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 }
 static final class RuleRow extends LinearLayout{
 final ImageView icon;final LinearLayout words;final TextView title,sub;final Button more;View accessory;
 RuleRow(Context c){super(c);setGravity(Gravity.CENTER_VERTICAL);setMinimumHeight(dp(c,56));setPadding(dp(c,2),0,dp(c,2),0);setBackgroundColor(Color.TRANSPARENT);
 icon=new ImageView(c);icon.setScaleType(ImageView.ScaleType.FIT_CENTER);icon.setPadding(dp(c,7),dp(c,14),dp(c,7),dp(c,14));icon.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);addView(icon,new LinearLayout.LayoutParams(dp(c,32),dp(c,48)));
 words=PanelUi.column(c);words.setPadding(dp(c,4),dp(c,3),dp(c,4),dp(c,3));words.setMinimumHeight(dp(c,48));words.setGravity(Gravity.CENTER_VERTICAL);title=compactLabel(c,"",15);title.setMaxLines(2);title.setEllipsize(TextUtils.TruncateAt.END);words.addView(title,new LinearLayout.LayoutParams(-1,-2));sub=compactLabel(c,"",11);sub.setPadding(0,dp(c,3),0,0);sub.setAlpha(.78f);sub.setMaxLines(2);sub.setEllipsize(TextUtils.TruncateAt.END);words.addView(sub,new LinearLayout.LayoutParams(-1,-2));addView(words,new LinearLayout.LayoutParams(0,-2,1));PressFeedback.apply(words);
 more=NgWidgets269.icon(c,"⋮",tr(c,"その他","More","更多"));LinearLayout.LayoutParams mp=new LinearLayout.LayoutParams(dp(c,48),dp(c,48));mp.setMarginStart(dp(c,8));addView(more,mp);}
 void bind(int kind,String name,String summary,boolean selecting,boolean selected,OnClickListener action,OnLongClickListener hold,View next,String[] menu,IntConsumer choice){Context c=getContext();icon.setImageDrawable(new RuleIcon(PanelUi.ink(c),selecting?(selected?6:5):kind));title.setText(name);sub.setText(summary);sub.setVisibility(summary.isEmpty()?GONE:VISIBLE);words.setOnClickListener(action);words.setOnLongClickListener(hold);setOnClickListener(action);setOnLongClickListener(hold);setSelected(selected);if(accessory!=null){removeView(accessory);accessory=null;}icon.setVisibility(next!=null&&!selecting?GONE:VISIBLE);
    if(next!=null&&!selecting){accessory=next;LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(c,48),dp(c,48));lp.setMarginEnd(dp(c,8));addView(next,0,lp);}more.setVisibility(!selecting&&menu!=null?VISIBLE:GONE);more.setOnClickListener(v->menu(v,menu,new int[]{android.R.drawable.ic_menu_edit,android.R.drawable.ic_menu_delete},choice));}
 }
 static LinearLayout ruleRow(Context c,View recycled,int kind,String name,String summary,boolean selecting,boolean selected,View.OnClickListener action,View.OnLongClickListener hold,View accessory,String[] menu,IntConsumer choice){RuleRow row=recycled instanceof RuleRow?(RuleRow)recycled:new RuleRow(c);row.bind(kind,name,summary,selecting,selected,action,hold,accessory,menu,choice);return row;}
 static View findTag(View v,String tag){if(tag.equals(v.getTag()))return v;if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){View found=findTag(g.getChildAt(i),tag);if(found!=null)return found;}}return null;}
 // Positions are translated after measure; use visible screen bounds only when the *actual* bar editor has focus.
 static int searchFrameHeight(View chrome,int frameHeight,int tabHeight){
     View focus=chrome.findFocus();if(!(focus instanceof EditText)||!focus.isShown())return frameHeight;
     Rect rect=new Rect();chrome.getWindowVisibleDisplayFrame(rect);int[] pos=new int[2];chrome.getLocationOnScreen(pos);
     int top=Math.round(pos[1]-chrome.getTranslationY());
     int available=rect.bottom-top-chrome.getHeight();if(available<=Math.max(chrome.getHeight(),tabHeight))return frameHeight;
     return Math.min(frameHeight,available);
 }
 static void playerInsets(View root,View scroll){
 final int base=scroll.getPaddingBottom(),top=scroll.getPaddingTop();final int[] a=new int[2],b=new int[2],cover=new int[2];
 ViewTreeObserver.OnGlobalLayoutListener listener=()->{if(!root.isShown())return;scroll.getLocationOnScreen(a);cover[0]=cover[1]=0;
 View v=findTag(root.getRootView(),"nicoid-video-tabs");coverage(scroll,a,v,b,cover);
 Object owner=UiDialogs.owner(root.getContext());if(owner instanceof Activity){Object host=MultiTabs227.HOSTS.get(owner);Object candidate=null;try{if(host!=null)candidate=MultiTabs227.get(host,"bar");}catch(Exception ignored){}if(candidate instanceof View&&candidate!=v)coverage(scroll,a,(View)candidate,b,cover);}
 int bottom=base+cover[1],padTop=top+cover[0];if(scroll.getPaddingBottom()!=bottom||scroll.getPaddingTop()!=padTop){scroll.setPadding(scroll.getPaddingLeft(),padTop,scroll.getPaddingRight(),bottom);if(scroll instanceof ViewGroup)((ViewGroup)scroll).setClipToPadding(true);}};
 if(root.isAttachedToWindow())root.getViewTreeObserver().addOnGlobalLayoutListener(listener);root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){public void onViewAttachedToWindow(View v){v.getViewTreeObserver().addOnGlobalLayoutListener(listener);}public void onViewDetachedFromWindow(View v){if(v.getViewTreeObserver().isAlive())v.getViewTreeObserver().removeOnGlobalLayoutListener(listener);}});
 }
 static void coverage(View scroll,int[] a,View bar,int[] b,int[] cover){if(bar==null||!bar.isShown()||bar.getHeight()<=0)return;bar.getLocationOnScreen(b);int top=a[1],bottom=top+scroll.getHeight(),t=b[1],end=t+bar.getHeight();
     if(b[0]>=a[0]+scroll.getWidth()||b[0]+bar.getWidth()<=a[0]||end<=top||t>=bottom)return;
     if(t<=top)cover[0]=Math.max(cover[0],Math.min(end,bottom)-top);else if(end>=bottom||t-top>bottom-end)cover[1]=Math.max(cover[1],bottom-t);else cover[0]=Math.max(cover[0],end-top);}
 static class Choice extends LinearLayout {final String[] labels;int index;IntConsumer listener;Choice(Context c,String[] labels,int selection){super(c);this.labels=labels;index=selection;draw();}void draw(){segments(this,labels,index,n->{if(!isEnabled())return;index=n;draw();if(listener!=null)listener.accept(n);});enableChildren(this,isEnabled());}int getSelectedItemPosition(){return index;}public void setEnabled(boolean enabled){super.setEnabled(enabled);enableChildren(this,enabled);}void onChange(IntConsumer l){listener=l;}void onChangeAfter(Runnable r){IntConsumer first=listener;listener=n->{if(first!=null)first.accept(n);r.run();};}}
 static void enableChildren(ViewGroup group,boolean enabled){for(int i=0;i<group.getChildCount();i++){View v=group.getChildAt(i);v.setEnabled(enabled);if(v instanceof ViewGroup)enableChildren((ViewGroup)v,enabled);}}
 static TextView empty(Context c){TextView t=PanelUi.text(c,tr(c,"登録された項目はありません","No registered items","尚無已登錄項目"),14);t.setGravity(Gravity.CENTER);t.setPadding(dp(c,8),dp(c,16),dp(c,8),dp(c,16));t.setAlpha(.72f);return t;}
 static Choice choice(LinearLayout parent,String heading,String[] labels,int selected){Context c=parent.getContext();space(parent,8);parent.addView(PanelUi.text(c,heading,13));space(parent,2);Choice v=new Choice(c,labels,selected);parent.addView(v,new LinearLayout.LayoutParams(-1,-2));return v;}
 static LinearLayout field(LinearLayout parent,EditText edit){Context c=edit.getContext();LinearLayout row=new LinearLayout(c);row.setGravity(Gravity.CENTER_VERTICAL);GradientDrawable bg=PanelUi.round(c,0x0cffffff,12);bg.setStroke(dp(c,1),blend(UiDialogs.surface(c),PanelUi.ink(c),.48f));row.setBackground(new InsetDrawable(bg,0,dp(c,4),0,dp(c,4)));edit.setTag("nicoid-managed-input");edit.setTextColor(PanelUi.ink(c));edit.setBackground(null);edit.setPadding(dp(c,10),0,dp(c,4),0);edit.setMinHeight(dp(c,48));row.addView(edit,new LinearLayout.LayoutParams(0,-2,1));Button clear=icon(c,"×",tr(c,"入力を消去","Clear input","清除輸入"));clear.setContentDescription(tr(c,"入力を消去","Clear input","清除輸入"));row.addView(clear,new LinearLayout.LayoutParams(dp(c,48),dp(c,48)));clear.setOnClickListener(v->edit.setText(""));clear.setVisibility(edit.length()>0?View.VISIBLE:View.INVISIBLE);edit.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int count,int after){}public void onTextChanged(CharSequence s,int st,int before,int count){clear.setVisibility(s.length()>0?View.VISIBLE:View.INVISIBLE);}public void afterTextChanged(Editable e){}});parent.addView(row,new LinearLayout.LayoutParams(-1,-2));return row;}
 static CheckBox check(Context c,String text,boolean checked){
    CheckBox v=ExpressiveControl264.check(UiTheme191.context(c));v.setText(text);v.setTextColor(PanelUi.ink(c));
    v.setMinHeight(dp(c,48));v.setMinWidth(dp(c,48));v.setGravity(Gravity.CENTER_VERTICAL);
    PanelUi.tint(v);v.setChecked(checked);return v;
 }
 static void registerButton(Button b){
    UiDialogs.actionButton(b,true);
    Context c=b.getContext();int accent=UiDialogs.primaryAccent(c);
    StateListDrawable states=new StateListDrawable();states.addState(new int[]{-android.R.attr.state_enabled},PanelUi.round(c,blend(UiDialogs.surface(c),PanelUi.ink(c),.14f),22));states.addState(new int[0],ExpressiveControl264.action(c,accent,22));b.setBackground(new InsetDrawable(states,0,dp(c,2),0,dp(c,2)));

 }
 static TextView compactLabel(Context c,String text,int size){TextView t=PanelUi.text(c,text,size);t.setPadding(0,0,0,0);t.setIncludeFontPadding(false);return t;}
 static void searchToggle(View button,EditText input,View panel){boolean open=panel.getVisibility()!=View.VISIBLE;reveal(panel,open);android.view.inputmethod.InputMethodManager ime=(android.view.inputmethod.InputMethodManager)input.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);if(open){input.requestFocus();if(ime!=null)ime.showSoftInput(input,android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);}else{input.setText("");input.clearFocus();if(ime!=null)ime.hideSoftInputFromWindow(input.getWindowToken(),0);}}
 static TextView errorLabel(LinearLayout parent){TextView error=compactLabel(parent.getContext(),"",12);error.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);error.setPadding(dp(parent.getContext(),10),dp(parent.getContext(),2),0,0);error.setVisibility(View.GONE);parent.addView(error);return error;}
 static void error(TextView label,String reason){label.setText(reason);label.setVisibility(TextUtils.isEmpty(reason)?View.GONE:View.VISIBLE);}
 static Runnable validation(AlertDialog dialog,EditText input,TextView label,java.util.function.Supplier<String> error,EditText... other){registerButton(dialog.getButton(-1));Runnable update=()->{String reason=error.get();error(label,reason);dialog.getButton(-1).setEnabled(input.length()>0&&!input.getText().toString().trim().isEmpty()&&reason==null);};TextWatcher watcher=new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int count,int after){}public void onTextChanged(CharSequence s,int st,int before,int count){update.run();}public void afterTextChanged(Editable e){}};input.addTextChangedListener(watcher);for(EditText v:other)v.addTextChangedListener(watcher);update.run();return update;}
 static void frame(Dialog d,Activity owner,int maxWidth){Window win=d.getWindow();if(win==null)return;
     win.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
     final View host=owner.getWindow().getDecorView(),decor=win.getDecorView();final Rect visible=new Rect();final int[] prior={-1,-1};
     ViewTreeObserver.OnGlobalLayoutListener size=()->{decor.getWindowVisibleDisplayFrame(visible);int h=visible.height(),w=Math.min(host.getWidth(),visible.width());if(h<=0||w<=0)return;
         int width=Math.max(1,Math.min(dp(owner,maxWidth),w-dp(owner,24))),height=Math.max(1,Math.min((int)(h*.88f),dp(owner,720)));
         if(width!=prior[0]||height!=prior[1]){prior[0]=width;prior[1]=height;win.setLayout(width,height);}};
     decor.getViewTreeObserver().addOnGlobalLayoutListener(size);decor.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){public void onViewAttachedToWindow(View v){}public void onViewDetachedFromWindow(View v){if(v.getViewTreeObserver().isAlive())v.getViewTreeObserver().removeOnGlobalLayoutListener(size);}});size.onGlobalLayout();}
 static void tonal(Button b){Context c=b.getContext();int accent=UiDialogs.accent(c);b.setBackgroundTintList(null);b.setSingleLine(true);b.setAllCaps(false);b.setGravity(Gravity.CENTER);b.setMinHeight(dp(c,48));b.setMinimumHeight(dp(c,48));b.setTextColor(PanelUi.ink(c));b.setBackground(new InsetDrawable(ExpressiveControl264.action(c,blend(UiDialogs.surface(c),accent,.24f),26),0,dp(c,3),0,dp(c,3)));}
 static LinearLayout form(Context c){LinearLayout root=PanelUi.column(c);root.setPadding(dp(c,24),dp(c,4),dp(c,24),dp(c,8));return root;}
 static void showForm(AlertDialog d){PlaybackSession.showForm(d);Window w=d.getWindow();if(w!=null){w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);View decor=w.getDecorView();motion(decor);}}
 static void glass(Dialog d,View root){UiTheme191.window(d);UiDialogs.glassCustom257(d,root);Window w=d.getWindow();if(w!=null){w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);}}
 static void footer(LinearLayout parent,Button... buttons){space(parent,8);LinearLayout row=new LinearLayout(parent.getContext());parent.addView(row);group(row,buttons);for(int i=0;i<buttons.length;i++)UiDialogs.actionButton(buttons[i],i==0);}
}
