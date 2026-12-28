package e.e.a;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.Color;
import android.graphics.drawable.StateListDrawable;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.DragEvent;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import java.lang.ref.WeakReference;
import java.util.HashMap;

/** One virtualized queue for all modes. Opened only through the existing overflow command. */
final class QueueDialog265 extends BaseAdapter {
    static WeakReference<QueueDialog265> opened=new WeakReference<QueueDialog265>(null);
    final Activity a; final Context c; final ListView list; final LinearLayout panel; final TextView empty,summary;
    final QueueSession265.State state;
    final boolean glass;
    final QueueMetadata265.Resolver metadata;
    final HashMap<String,Integer> missingDuration=new HashMap<>();
    private Button locateButton;
    /** Keep generic restyling from painting a second opaque surface over the existing dialog. */
    private static final class QueueList extends ListView {
        final boolean glass; Runnable visible;
        QueueList(Context c,boolean glass){super(c);this.glass=glass;}
        @Override public void setBackgroundColor(int color){super.setBackgroundColor(glass?Color.TRANSPARENT:color);}
        @Override protected void onLayout(boolean changed,int l,int t,int r,int b){super.onLayout(changed,l,t,r,b);if(visible!=null)visible.run();}
        @Override protected void onScrollChanged(int l,int t,int oldL,int oldT){super.onScrollChanged(l,t,oldL,oldT);if(visible!=null)visible.run();}
    }
    private static final int SCAN_STEP=128;
    private long durationVersion=-1, total, edgeScroll;
    private int scanned,known;
    private boolean scanPosted,closed;
    private final Runnable scanStep=this::scan;
    private static final class Drag {
        final QueueSession265.State state;final long id,version;
        Drag(QueueSession265.State s,long key){state=s;id=key;version=s.order.orderVersion();}
    }
    static String tr(Context c,String ja,String en,String zh){return LocalPlaylists.tr(c,ja,en,zh);}
    int d(int n){return Math.round(c.getResources().getDisplayMetrics().density*n);}
    // PanelUi.text supplies 8dp on every side; the whole queue is already inset.
    TextView text(int sp){TextView v=PanelUi.text(c,"",sp);v.setPadding(0,0,0,0);return v;}
    QueueDialog265(Activity a,Context c,QueueSession265.State state){
        this.a=a;this.c=c;this.state=state;
        glass=UiDialogs.glassPref27(c,"nicoid_glass_choice_dialogs");
        list=new QueueList(c,glass);panel=new LinearLayout(c);metadata=new QueueMetadata265.Resolver(this);((QueueList)list).visible=metadata::schedule;panel.setOrientation(LinearLayout.VERTICAL);UiDialogs.insetContent(panel);
        summary=text(13);summary.setPaddingRelative(0,0,d(4),d(8));panel.addView(summary,new LinearLayout.LayoutParams(-1,-2));
        empty=text(14);empty.setPadding(0,d(12),0,d(12));empty.setGravity(Gravity.CENTER);
        empty.setText(tr(c,"再生予定はありません","Nothing queued","沒有待播影片"));panel.addView(empty,new LinearLayout.LayoutParams(-1,-2));
        panel.addView(list,new LinearLayout.LayoutParams(-1,-2,1));
        if(glass){list.setBackgroundTintList(null);list.setBackgroundColor(Color.TRANSPARENT);list.setCacheColorHint(Color.TRANSPARENT);}
        list.setEmptyView(empty);list.setAdapter(this);list.setDivider(null);
        list.setOnItemClickListener((parent,view,pos,key)->actions(key));
        ReorderMotion98.installVideo(list,this::drag);
        refreshSummary();
    }
    private boolean drag(View v, DragEvent e){
        Object local=e.getLocalState();if(!(local instanceof Drag))return false;
        Drag move=(Drag)local;if(move.state!=state)return false;
        int event=e.getAction();if(event==DragEvent.ACTION_DRAG_ENDED){edgeScroll=0;return true;}
        if(closed||move.version!=state.order.orderVersion()||!QueueSession265.editable(state))return false;
        if(event==DragEvent.ACTION_DRAG_LOCATION){
            long now=SystemClock.uptimeMillis();
            if(now-edgeScroll>=100){
                int direction=e.getY()<d(36)?-1:e.getY()>list.getHeight()-d(36)?1:0;
                if(direction!=0&&list.canScrollVertically(direction)){list.smoothScrollBy(direction*d(24),100);edgeScroll=now;}
            }
        }else if(event==DragEvent.ACTION_DROP){
            int at=ReorderMotion98.videoDropPosition(list,(int)e.getX(),(int)e.getY());
            if(at>=0&&at<getCount())QueueSession265.reorder(state,move.id,getItemId(at));
        }
        return true;
    }
    static boolean show(Activity a){
        QueueSession265.State s=QueueSession265.displayed();if(s==null)return false;
        AlertDialog.Builder builder=UiDialogs.builder(a);QueueDialog265 u=new QueueDialog265(a,builder.getContext(),s);
        AlertDialog dlg=builder.setTitle(MenuOptions119.queueTitleD11(a)).setView(u.panel)
                .setPositiveButton(tr(a,"閉じる","Close","關閉"),null).setNeutralButton(tr(a,"現在位置","Current","目前位置"),null).create();
        dlg.setOnDismissListener(d->{u.closed=true;u.metadata.close();u.panel.removeCallbacks(u.scanStep);u.scanPosted=false;if(opened.get()==u)opened.clear();});
        UiDialogs.show(dlg);opened=new WeakReference<QueueDialog265>(u);
        u.locateButton=dlg.getButton(-3);u.locateButton.setOnClickListener(v->u.locate());
        u.refreshSummary();u.locate();return true;
    }
    void locate(){if(state!=QueueSession265.displayed())return;int p=state.order.currentPosition();if(p>=0&&p<getCount())list.setSelection(p);}
    static void changed(){
        QueueDialog265 u=opened.get();if(u==null||u.closed)return;
        if(u.state!=QueueSession265.displayed()){u.metadata.close();u.notifyDataSetInvalidated();}else u.notifyDataSetChanged();
        u.refreshSummary();
    }
    public int getCount(){return state==QueueSession265.displayed()?state.order.size():0;}
    public SessionOrder265.Item getItem(int i){return state.order.item(i);}
    public long getItemId(int i){return getItem(i).occurrence;}
    public boolean hasStableIds(){return true;}

    static final String[] THUMB_KEYS={"thumbnailurl","thumbnailUrl","thumbnail"};
    // Base row is authoritative; the scoped resolver supplies only missing metadata.
    static long seconds(Object row){
        return QueueMetadata265.seconds(row);
    }
    long secondsFor(SessionOrder265.Item i){long s=seconds(i.row);return s>0?s:metadata.meta(i.video).seconds;}
    String thumbFor(SessionOrder265.Item i){
        String source=QueueMetadata265.thumb(i.row);
        if(source!=null&&source.startsWith("http://"))source="https://"+source.substring(7);
        return source!=null&&source.startsWith("https://")?source:metadata.meta(i.video).thumb;
    }
    void learned(String id,long secs){
        if(secs<=0||state.order.orderVersion()!=durationVersion)return;
        Integer count=missingDuration.remove(id);
        if(count!=null){known+=count;total+=secs*count;}
    }
    void refreshSummary(){
        if(closed)return;
        int count=getCount();
        if(locateButton!=null)locateButton.setEnabled(state==QueueSession265.displayed()&&state.order.currentPosition()>=0);
        long revision=state==QueueSession265.displayed()?state.order.orderVersion():Long.MIN_VALUE;
        if(durationVersion!=revision){durationVersion=revision;scanned=known=0;total=0;missingDuration.clear();}
        // One pending batch per attached dialog. The callback sees the newest version.
        if(!scanPosted&&scanned<count)scan();else{displaySummary();if(scanned==count)metadata.afterScan();}
    }
    private void scan(){
        scanPosted=false;if(closed)return;
        int n=getCount();long revision=state==QueueSession265.displayed()?state.order.orderVersion():Long.MIN_VALUE;
        if(durationVersion!=revision){durationVersion=revision;scanned=known=0;total=0;missingDuration.clear();}
        int end=scanned+Math.min(n-scanned,SCAN_STEP);
        while(scanned<end){
            SessionOrder265.Item i=getItem(scanned++);long len=secondsFor(i);
            if(len>0){total+=len;known++;}else{
                Integer count=missingDuration.get(i.video);missingDuration.put(i.video,count==null?1:count+1);
            }
            if(len<=0||thumbFor(i).isEmpty())metadata.need(i.video);
        }
        displaySummary();
        if(scanned<n){scanPosted=true;panel.postOnAnimation(scanStep);}else{metadata.afterScan();metadata.schedule();}
    }
    void displaySummary(){
        int count=getCount(),p=count>0?state.order.currentPosition():-1;
        String countText=(p<0?"–":Integer.toString(p+1))+" / "+count+tr(c,"本"," videos","部");
        String totalText;
        if(scanned<count)totalText=tr(c,"合計確認中","Checking duration","計算總時間中");
        else if(known==count)totalText=tr(c,"合計 ","Total ","總計 ")+PlaylistSummary262.time(total);
        else if(known==0)totalText=tr(c,"合計 不明","Total unknown","總時間不明");
        else totalText=tr(c,"確認済み ","Known ","已知 ")+PlaylistSummary262.time(total)+" · "+(count-known)+tr(c,"本の時間不明"," with unknown duration","部時間不明");
        CharSequence value=countText+" · "+totalText;
        if(!TextUtils.equals(summary.getText(),value))summary.setText(value);
    }

    static final class Holder {
        final LinearLayout line;final TextView title,handle,owner,duration,number;final ImageView image;
        long id;int digits;Object model;String thumb;
        Holder(LinearLayout l,TextView t,TextView h,TextView owner,TextView duration,ImageView image,TextView number){
            line=l;title=t;handle=h;this.owner=owner;this.duration=duration;this.image=image;this.number=number;
        }
    }
    void showMeta(Holder h,SessionOrder265.Item item){
        Object r=item.row;
        long len=secondsFor(item);
        String duration=len>0?PlaylistSummary262.time(len):"";
        if(!TextUtils.equals(h.duration.getText(),duration))h.duration.setText(duration);
        h.duration.setVisibility(len>0?View.VISIBLE:View.GONE);
        String src=thumbFor(item);
        if(!src.equals(h.thumb)){h.thumb=src;h.image.setImageDrawable(null);ShortImages.load(src,h.image,null);}
        String who=VideoRows191.owner(r);if(TextUtils.isEmpty(who))who=metadata.meta(item.video).owner;
        if(!TextUtils.equals(h.owner.getText(),who))h.owner.setText(who);
        h.owner.setVisibility(TextUtils.isEmpty(who)?View.GONE:View.VISIBLE);h.model=r;
    }
    public View getView(int i,View recycled,ViewGroup parent){
        Holder h;
        if(recycled==null){
            LinearLayout l=new LinearLayout(c);l.setGravity(Gravity.CENTER_VERTICAL);
            // Preserve the proven queue thumbnail and minimum row height. Remove only duplicate text insets.
            l.setMinimumHeight(d(72));l.setPaddingRelative(d(8),d(4),d(4),d(4));
            StateListDrawable bg=new StateListDrawable();
            int accent=UiDialogs.actionTextAccent(c);
            int currentFill=glass?UiDialogs.glassTabSelection36(c,accent):PlaylistVisualD2.mix(PlaylistVisualD2.surface(c),accent,12);
            bg.addState(new int[]{android.R.attr.state_activated},ExpressiveControl264.action(c,currentFill,8));
            bg.addState(new int[]{},ExpressiveControl264.action(c,Color.TRANSPARENT,8));l.setBackground(bg);
            TextView number=text(12);number.setSingleLine(true);number.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);
            number.setPaddingRelative(0,0,d(4),0);number.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            l.addView(number,new LinearLayout.LayoutParams(-2,-2));
            FrameLayout thumb=new FrameLayout(c);ThumbnailCorners.apply(thumb);
            ImageView image=new ImageView(c);image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            thumb.addView(image,new FrameLayout.LayoutParams(-1,-1));
            TextView duration=text(11);duration.setTag("nicoid_duration");duration.setSingleLine(true);duration.setTextColor(0xffeeeeee);
            duration.setBackgroundColor(0xbb000000);duration.setPadding(d(3),0,d(3),0);
            FrameLayout.LayoutParams badge=new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.END);badge.setMarginEnd(d(3));badge.bottomMargin=d(3);thumb.addView(duration,badge);
            l.addView(thumb,new LinearLayout.LayoutParams(d(100),d(56)));
            LinearLayout labels=new LinearLayout(c);labels.setOrientation(LinearLayout.VERTICAL);labels.setPaddingRelative(d(8),0,d(4),0);
            TextView owner=text(12);owner.setSingleLine(true);owner.setEllipsize(TextUtils.TruncateAt.END);
            TextView title=text(14);title.setGravity(Gravity.CENTER_VERTICAL);title.setMaxLines(3);title.setEllipsize(TextUtils.TruncateAt.END);
            TextView grip=new TextView(c);ReorderMotion98.grip(grip);grip.setFocusable(true);
            grip.setBackground(ExpressiveControl264.action(c,0,20));
            labels.addView(title);labels.addView(owner);l.addView(labels,new LinearLayout.LayoutParams(0,-2,1));l.addView(grip,new LinearLayout.LayoutParams(d(48),d(56)));
            h=new Holder(l,title,grip,owner,duration,image,number);l.setTag(h);
            grip.setOnLongClickListener(v->{
                if(closed||!QueueSession265.editable(state)||state.order.find(h.id)<0)return false;
                return v.startDragAndDrop(ClipData.newPlainText("",""),ReorderMotion98.shadow(h.line),new Drag(state,h.id),0);
            });
            grip.setOnClickListener(v->actions(h.id));title.setOnClickListener(v->actions(h.id));l.setOnClickListener(v->actions(h.id));
        } else h=(Holder)recycled.getTag();
        SessionOrder265.Item item=getItem(i);
        if(h.id!=item.occurrence){h.line.clearAnimation();h.id=item.occurrence;}
        boolean current=item.occurrence==state.order.current();
        String status=current?tr(c,"現在位置","Current position","目前位置"):
                (i<state.order.cursorBoundary()?tr(c,"現在位置より前","Earlier in queue","目前位置之前"):tr(c,"再生予定","Up next","待播"));
        h.line.setActivated(current);int digits=Integer.toString(getCount()).length();
        if(h.digits!=digits){h.digits=digits;h.number.setMinWidth((int)Math.ceil(h.number.getPaint().measureText("8")*digits)+d(4));}
        h.number.setText(Integer.toString(i+1));
        h.number.setTextColor(current?UiDialogs.actionTextAccent(c):PanelUi.ink(c));
        showMeta(h,item);String name=QueueSession265.title(item);
        h.title.setText(name);h.title.setTypeface(null,current?Typeface.BOLD:Typeface.NORMAL);
        h.title.setContentDescription((i+1)+"、"+status+"、"+name);
        h.handle.setContentDescription(tr(c,"並べ替え・操作","Reorder or edit","排序與操作")+"、"+name);
        PlayingRows265.bind(h.line,h.image,h.title,current ? item.video : null);
        return h.line;
    }
    void actions(long key){
        int ix=state.order.find(key);if(closed||!QueueSession265.editable(state)||ix<0)return;
        String[] opts={tr(c,"ここから再生","Play from here","從此播放"),tr(c,"上へ移動","Move up","向上移動"),tr(c,"下へ移動","Move down","向下移動"),tr(c,"再生リストから削除","Remove from queue","從佇列移除")};
        AlertDialog dlg=UiDialogs.builder(a).setTitle(QueueSession265.title(state.order.item(ix))).setItems(opts,(d,j)->{
            if(closed||!QueueSession265.editable(state))return;
            int here=state.order.find(key);if(here<0)return;
            if(j==0)QueueSession265.play(state,key);else if(j==1&&here>0)QueueSession265.reorder(state,key,getItemId(here-1));
            else if(j==2&&here+1<getCount())QueueSession265.reorder(state,key,getItemId(here+1));else if(j==3)QueueSession265.remove(state,key);
        }).setNegativeButton(android.R.string.cancel,null).create();UiDialogs.show(dlg);
    }
}
