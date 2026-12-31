package e.e.a;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.text.*;
import android.text.style.BackgroundColorSpan;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import com.sauzask.nicoid.NicoidCommentListFragment;
import java.lang.ref.WeakReference;
import java.util.*;

/** Local-only view projection. Never touches CommentUi.publish or playback comment batches. */
public final class CommentSearchUi268 {
    private static final Map<Object,WeakReference<State>> STATES=new WeakHashMap<>();
    private static final Map<Object,String> QUERIES=new WeakHashMap<>();
    private static State state(Object f){WeakReference<State> ref=STATES.get(f);return ref==null?null:ref.get();}
    static boolean active(Object f){State s=state(f);return s!=null&&s.open;}
    static boolean activeFollow(CommentListExtras.Follow f){return active(f.fragment);}
    @SuppressWarnings({"rawtypes","unchecked"})
    public static void apply(NicoidCommentListFragment f){
        State s=state(f);if(s==null||!s.open)return;
        if(!s.replaying)s.raw=new ArrayList(f.e0);
        f.e0=CommentSearch268.filter(s.raw,s.query,LocalNgStore268::body);
        s.result.setText(f.e0.size()+" / "+s.raw.size());
        if(f.g0!=null)QUERIES.put(f.g0,s.query);
    }
    public static void bind(NicoidCommentListFragment f){LocalNgUi268.bindCommentList(f);State s=state(f);if(s!=null&&f.g0!=null){if(s.open)QUERIES.put(f.g0,s.query);else QUERIES.remove(f.g0);}}
    static void mount(CommentListExtras.Follow follow,LinearLayout controls){
        if(!(follow.fragment instanceof NicoidCommentListFragment))return;
        NicoidCommentListFragment f=(NicoidCommentListFragment)follow.fragment;if(!(f.Y instanceof LinearLayout))return;
        State old=state(f);if(old!=null){old.dispose();}
        State s=new State(f,follow,controls,(LinearLayout)f.Y);STATES.put(f,new WeakReference<>(s));
    }
    static void highlight(Object adapter,View row){
        String q=QUERIES.get(adapter);if(q==null||q.isEmpty())return;
        View v=row.findViewById(0x7f0801b4);if(!(v instanceof TextView))return;TextView t=(TextView)v;
        CharSequence text=t.getText();List<Integer> ranges=CommentSearch268.ranges(text.toString(),q);if(ranges.isEmpty())return;
        SpannableString span=new SpannableString(text);int accent=UiDialogs.accent(t.getContext());int bg=Color.argb(70,Color.red(accent),Color.green(accent),Color.blue(accent));
        for(int i=0;i<ranges.size();i+=2)span.setSpan(new BackgroundColorSpan(bg),ranges.get(i),ranges.get(i+1),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        t.setText(span);
    }
    private static final class Glyph extends Drawable{
        final Paint p=new Paint(3);final int color;boolean close;
        Glyph(int color){this.color=color;}
        public void draw(Canvas c){Rect b=getBounds();float x=b.exactCenterX(),y=b.exactCenterY(),r=Math.min(b.width(),b.height())/3.8f;p.setColor(color);p.setStrokeWidth(Math.max(1,r/5f));p.setStrokeCap(Paint.Cap.ROUND);p.setStyle(Paint.Style.STROKE);if(close){c.drawLine(x-r,y-r,x+r,y+r,p);c.drawLine(x+r,y-r,x-r,y+r,p);}else{c.drawCircle(x-r/3,y-r/3,r,p);c.drawLine(x+r*.4f,y+r*.4f,x+r*1.4f,y+r*1.4f,p);}}
        public void setAlpha(int a){p.setAlpha(a);}public void setColorFilter(ColorFilter f){p.setColorFilter(f);}public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
    private static final class State implements View.OnAttachStateChangeListener{
        final WeakReference<NicoidCommentListFragment> fragment;final WeakReference<CommentListExtras.Follow> follow;final ListView list;final LinearLayout panel,controls,header;final ImageButton icon;final Glyph glyph;final EditText input;final TextView result;final View hint;
        boolean open,replaying;final Runnable pending=()->replay();String query="";List<Object> raw=Collections.emptyList();int anchorPosition,anchorTop,hintVisibility;Object anchor;
        State(NicoidCommentListFragment f,CommentListExtras.Follow ft,LinearLayout controls,LinearLayout header){
            fragment=new WeakReference<>(f);follow=new WeakReference<>(ft);list=ft.list;this.controls=controls;this.header=header;Context c=list.getContext();
            // Keep the native checkbox, its sort listener and the saved follow state.
            ft.toggle.setMinHeight(LocalNgUi268.dp(c,48));
            ft.toggle.setMinimumHeight(LocalNgUi268.dp(c,48));
            ft.toggle.setPadding(ft.toggle.getPaddingLeft(),0,ft.toggle.getPaddingRight(),0);
            controls.setPadding(controls.getPaddingLeft(),0,controls.getPaddingRight(),0);
            controls.setMinimumHeight(0);controls.setGravity(Gravity.CENTER_VERTICAL);
            for(int i=0;i<controls.getChildCount();i++){View child=controls.getChildAt(i);if(child instanceof Button){child.setMinimumHeight(LocalNgUi268.dp(c,48));child.setPadding(child.getPaddingLeft(),0,child.getPaddingRight(),0);}}
            glyph=new Glyph(PanelUi.ink(c));icon=new ImageButton(c);icon.setImageDrawable(IconMotion265.wrap(icon,glyph,IconMotion265.TAG));icon.setPadding(LocalNgUi268.dp(c,12),LocalNgUi268.dp(c,12),LocalNgUi268.dp(c,12),LocalNgUi268.dp(c,12));icon.setScaleType(ImageView.ScaleType.FIT_CENTER);icon.setBackground(ControlChrome270.circle(c));icon.setContentDescription(LocalNgUi268.tr(c,"コメント検索","Search comments","搜尋留言"));LinearLayout.LayoutParams iconParams=new LinearLayout.LayoutParams(LocalNgUi268.dp(c,48),LocalNgUi268.dp(c,48));iconParams.setMarginStart(LocalNgUi268.dp(c,8));controls.addView(icon,iconParams);icon.setOnClickListener(v->{if(open)close();else open();});
            panel=new LinearLayout(c);panel.setGravity(Gravity.CENTER_VERTICAL);input=new EditText(c);input.setSingleLine(true);input.setTextSize(15);input.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);input.setHint(LocalNgUi268.tr(c,"コメント検索","Search comments","搜尋留言"));input.setTextColor(PanelUi.ink(c));input.setBackgroundTintList(ColorStateList.valueOf(UiDialogs.accent(c)));input.setTag("nicoid-managed-input");LinearLayout fieldHolder=PanelUi.column(c);NgWidgets269.searchField(fieldHolder,input);panel.addView(fieldHolder,new LinearLayout.LayoutParams(0,-2,1));result=LocalNgUi268.label(c,"",12);LinearLayout.LayoutParams countParams=new LinearLayout.LayoutParams(-2,-2);countParams.setMarginStart(LocalNgUi268.dp(c,8));panel.addView(result,countParams);
            View candidate=null;for(int i=0;i<header.getChildCount();i++){View child=header.getChildAt(i);if(child instanceof TextView&&!(child instanceof Button)){candidate=child;break;}}hint=candidate;int index=0;header.addView(panel,index,new LinearLayout.LayoutParams(-1,-2));NgWidgets269.reveal(panel,false);
            input.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int af){}public void onTextChanged(CharSequence s,int st,int before,int c){if(open){query=s.toString();input.removeCallbacks(pending);input.postDelayed(pending,100); }}public void afterTextChanged(Editable e){}});
            NgWidgets269.playerInsets(header,list);list.addOnAttachStateChangeListener(this);
        }
        void open(){NicoidCommentListFragment f=fragment.get();CommentListExtras.Follow ft=follow.get();if(f==null||f.e0==null||ft==null)return;open=true;raw=new ArrayList<>(f.e0);anchorPosition=list.getFirstVisiblePosition();int row=anchorPosition-list.getHeaderViewsCount();anchor=row>=0&&row<f.e0.size()?f.e0.get(row):null;View child=list.getChildAt(0);anchorTop=child==null?0:child.getTop()-list.getPaddingTop();list.removeCallbacks(ft);ft.cancelTap();ft.toggle.setEnabled(false);glyph.close=true;icon.invalidate();icon.setContentDescription(LocalNgUi268.tr(list.getContext(),"検索を閉じる","Close search","關閉搜尋"));if(hint!=null){hintVisibility=hint.getVisibility();hint.setVisibility(View.GONE);}NgWidgets269.reveal(panel,true);result.setText(raw.size()+" / "+raw.size());input.requestFocus();InputMethodManager ime=(InputMethodManager)input.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);if(ime!=null)ime.showSoftInput(input,InputMethodManager.SHOW_IMPLICIT);}
        void replay(){NicoidCommentListFragment f=fragment.get();if(f==null||!open)return;replaying=true;try{f.bNative(new ArrayList<>(raw));}finally{replaying=false;}}
        void close(){NicoidCommentListFragment f=fragment.get();CommentListExtras.Follow ft=follow.get();if(!open)return;input.removeCallbacks(pending);open=false;query="";input.setText("");panel.animate().cancel();NgWidgets269.reveal(panel,false);if(hint!=null)hint.setVisibility(hintVisibility);glyph.close=false;icon.invalidate();icon.setContentDescription(LocalNgUi268.tr(list.getContext(),"コメント検索","Search comments","搜尋留言"));InputMethodManager ime=(InputMethodManager)input.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);if(ime!=null)ime.hideSoftInputFromWindow(input.getWindowToken(),0);if(f!=null){if(f.g0!=null)QUERIES.remove(f.g0);f.bNative(new ArrayList<>(raw));int index=anchor==null?-1:f.e0.indexOf(anchor);list.setSelectionFromTop(index<0?anchorPosition:index+list.getHeaderViewsCount(),anchorTop);}raw=Collections.emptyList();anchor=null;if(ft!=null){ft.toggle.setEnabled(true);CommentPlayback264.changed(ft,ft.toggle.isChecked());}}
        void dispose(){if(open)close();controls.removeView(icon);header.removeView(panel);list.removeOnAttachStateChangeListener(this);}
        public void onViewAttachedToWindow(View v){}public void onViewDetachedFromWindow(View v){input.removeCallbacks(pending);NicoidCommentListFragment f=fragment.get();if(f!=null&&f.g0!=null)QUERIES.remove(f.g0);if(open){open=false;query="";input.setText("");if(f!=null){f.e0=new ArrayList<>(raw);if(f.g0!=null){f.g0.b=f.e0;f.g0.notifyDataSetChanged();}}raw=Collections.emptyList();anchor=null;NgWidgets269.reveal(panel,false);if(hint!=null)hint.setVisibility(hintVisibility);glyph.close=false;icon.invalidate();icon.setContentDescription(LocalNgUi268.tr(list.getContext(),"コメント検索","Search comments","搜尋留言"));CommentListExtras.Follow ft=follow.get();if(ft!=null)ft.toggle.setEnabled(true);}}
    }
}
