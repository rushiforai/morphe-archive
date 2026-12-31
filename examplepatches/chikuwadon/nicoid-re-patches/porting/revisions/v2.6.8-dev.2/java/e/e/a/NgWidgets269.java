package e.e.a;
import android.app.*;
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
 static void capsule(TextView v,boolean selected){Context c=v.getContext();int ink=PanelUi.ink(c),surface=UiDialogs.surface(c);GradientDrawable bg=PanelUi.round(c,selected?blend(surface,ink,.14f):surface,24);bg.setStroke(dp(c,1),blend(surface,ink,.28f));v.setBackground(new RippleDrawable(ColorStateList.valueOf(PressFeedback.neutral(c)),bg,null));v.setTextColor(ink);v.setGravity(Gravity.CENTER);v.setMinHeight(dp(c,48));v.setMinimumHeight(dp(c,48));v.setPadding(dp(c,10),dp(c,6),dp(c,10),dp(c,6));v.setSelected(selected);}
 static int blend(int a,int b,float t){return Color.rgb(Math.round(Color.red(a)*(1-t)+Color.red(b)*t),Math.round(Color.green(a)*(1-t)+Color.green(b)*t),Math.round(Color.blue(a)*(1-t)+Color.blue(b)*t));}
 static void segments(LinearLayout row,String[] labels,int selected,IntConsumer listener){row.removeAllViews();View[] buttons=new View[labels.length];for(int i=0;i<labels.length;i++){final int n=i;TextView t=ExpressiveControl264.choice(row.getContext(),labels[i],14);t.setText(labels[i]);capsule(t,i==selected);t.setOnClickListener(v->listener.accept(n));buttons[i]=t;}if(compact(row.getContext())&&labels.length>2){Context c=row.getContext();HorizontalScrollView scroll=new HorizontalScrollView(c);scroll.setFillViewport(true);scroll.setHorizontalScrollBarEnabled(false);LinearLayout strip=new LinearLayout(c);for(int n=0;n<buttons.length;n++){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2,1);if(n>0)p.setMarginStart(dp(c,8));strip.addView(buttons[n],p);}scroll.addView(strip,new FrameLayout.LayoutParams(-2,-2));row.addView(scroll,new LinearLayout.LayoutParams(-1,-2));}else group(row,buttons);}
 static class Choice extends LinearLayout {final String[] labels;int index;IntConsumer listener;Choice(Context c,String[] labels,int selection){super(c);this.labels=labels;index=selection;draw();}void draw(){segments(this,labels,index,n->{if(!isEnabled())return;index=n;draw();if(listener!=null)listener.accept(n);});enableChildren(this,isEnabled());}int getSelectedItemPosition(){return index;}public void setEnabled(boolean enabled){super.setEnabled(enabled);enableChildren(this,enabled);}void onChange(IntConsumer l){listener=l;}}
 static void enableChildren(ViewGroup group,boolean enabled){for(int i=0;i<group.getChildCount();i++){View v=group.getChildAt(i);v.setEnabled(enabled);if(v instanceof ViewGroup)enableChildren((ViewGroup)v,enabled);}}
 static TextView empty(Context c){TextView t=PanelUi.text(c,tr(c,"登録された項目はありません","No registered items","尚無已登錄項目"),14);t.setGravity(Gravity.CENTER);t.setPadding(dp(c,8),dp(c,16),dp(c,8),dp(c,16));t.setAlpha(.72f);return t;}
 static Choice choice(LinearLayout parent,String heading,String[] labels,int selected){Context c=parent.getContext();space(parent,16);parent.addView(PanelUi.text(c,heading,13));space(parent,8);Choice v=new Choice(c,labels,selected);parent.addView(v,new LinearLayout.LayoutParams(-1,-2));return v;}
 static LinearLayout field(LinearLayout parent,EditText edit){Context c=edit.getContext();LinearLayout row=new LinearLayout(c);row.setGravity(Gravity.CENTER_VERTICAL);GradientDrawable bg=PanelUi.round(c,UiDialogs.surface(c),16);bg.setStroke(dp(c,1),blend(UiDialogs.surface(c),PanelUi.ink(c),.4f));row.setBackground(bg);edit.setTag("nicoid-managed-input");edit.setTextColor(PanelUi.ink(c));edit.setBackground(null);edit.setPadding(dp(c,12),dp(c,8),dp(c,4),dp(c,8));edit.setMinHeight(dp(c,48));row.addView(edit,new LinearLayout.LayoutParams(0,-2,1));Button clear=PanelUi.button(c,"×");Ui110.flat(clear);clear.setContentDescription(tr(c,"入力を消去","Clear input","清除輸入"));row.addView(clear,new LinearLayout.LayoutParams(dp(c,48),dp(c,48)));clear.setOnClickListener(v->edit.setText(""));clear.setVisibility(edit.length()>0?View.VISIBLE:View.INVISIBLE);edit.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int count,int after){}public void onTextChanged(CharSequence s,int st,int before,int count){clear.setVisibility(s.length()>0?View.VISIBLE:View.INVISIBLE);}public void afterTextChanged(Editable e){}});parent.addView(row,new LinearLayout.LayoutParams(-1,-2));return row;}
 static LinearLayout form(Context c){LinearLayout root=PanelUi.column(c);root.setPadding(dp(c,24),dp(c,8),dp(c,24),dp(c,16));return root;}
 static void showForm(AlertDialog d){PlaybackSession.showForm(d);Window w=d.getWindow();if(w!=null){w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);w.setDimAmount(.68f);} }
 static void glass(Dialog d,View root){UiTheme191.window(d);UiDialogs.glassCustom257(d,root);Window w=d.getWindow();if(w!=null){w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);w.setDimAmount(.62f);}}
 static void footer(LinearLayout parent,Button... buttons){space(parent,8);LinearLayout row=new LinearLayout(parent.getContext());parent.addView(row);group(row,buttons);for(int i=0;i<buttons.length;i++)UiDialogs.actionButton(buttons[i],i==0);}
}
