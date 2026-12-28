package e.e.a;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.Context;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.view.DragEvent;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import java.lang.ref.WeakReference;

/** One virtualized queue for all modes. Opened only through the existing overflow command. */
final class QueueDialog265 extends BaseAdapter {
    static WeakReference<QueueDialog265> opened=new WeakReference<QueueDialog265>(null);
    final Activity a; final Context c; final ListView list; final LinearLayout panel; final TextView empty;
    final QueueSession265.State state;
    private static final class Drag {final QueueSession265.State state;final long id; Drag(QueueSession265.State s,long key){state=s;id=key;}}
    static String tr(Context c,String ja,String en,String zh){return LocalPlaylists.tr(c,ja,en,zh);}
    int d(int n){return Math.round(c.getResources().getDisplayMetrics().density*n);}
    QueueDialog265(Activity a,Context c,QueueSession265.State state){
        this.a=a;this.c=c;this.state=state; list=new ListView(c); panel=new LinearLayout(c); panel.setOrientation(1);
        empty=new TextView(c);empty.setPadding(d(16),d(16),d(16),d(16));empty.setText(tr(c,"再生予定はありません","Nothing queued","沒有待播影片"));panel.addView(empty);panel.addView(list);list.setEmptyView(empty);list.setAdapter(this);list.setDivider(null);
        UiDialogs.insetContent(panel);
        list.setOnItemClickListener((parent,view,pos,key)->actions(key));
        list.setOnDragListener((v,e)->{
            Object local=e.getLocalState();if(!(local instanceof Drag)||((Drag)local).state!=state)return false;
            if(e.getAction()==DragEvent.ACTION_DRAG_LOCATION){
                if(e.getY()<d(36)&&list.canScrollVertically(-1))list.smoothScrollBy(-d(24),100);
                else if(e.getY()>list.getHeight()-d(36)&&list.canScrollVertically(1))list.smoothScrollBy(d(24),100);
            } else if(e.getAction()==DragEvent.ACTION_DROP){int at=list.pointToPosition((int)e.getX(),(int)e.getY());if(at>=0&&at<getCount())QueueSession265.reorder(state,((Drag)local).id,getItemId(at));}
            return true;
        });
    }
    static boolean show(Activity a){
        QueueSession265.State s=QueueSession265.displayed();if(s==null)return false;
        AlertDialog.Builder builder=UiDialogs.builder(a);QueueDialog265 u=new QueueDialog265(a,builder.getContext(),s);
        AlertDialog dlg=builder.setTitle(MenuOptions119.queueTitleD11(a)).setView(u.panel)
                .setPositiveButton(android.R.string.ok,null).setNeutralButton(tr(a,"現在位置","Current","目前位置"),null).create();
        dlg.setOnDismissListener(d->{if(opened.get()==u)opened.clear();});
        UiDialogs.show(dlg);opened=new WeakReference<QueueDialog265>(u);
        dlg.getButton(-3).setOnClickListener(v->u.locate());
        u.locate();return true;
    }
    void locate(){int p=state.order.currentPosition();if(p>=0)list.setSelection(p);}
    static void changed(){QueueDialog265 u=opened.get();if(u!=null){if(u.state!=QueueSession265.displayed()){u.notifyDataSetInvalidated();}else u.notifyDataSetChanged();}}
    public int getCount(){return state==QueueSession265.displayed()?state.order.size():0;}
    public SessionOrder265.Item getItem(int i){return state.order.item(i);}
    public long getItemId(int i){return getItem(i).occurrence;}
    public boolean hasStableIds(){return true;}
    static final String[] THUMB_KEYS={"thumbnailurl","thumbnailUrl","thumbnail"};
    static final class Holder {final LinearLayout line;final TextView title,handle,owner,duration;final ImageView image;long id;Object model;String thumb;
        Holder(LinearLayout l,TextView t,TextView h,TextView owner,TextView duration,ImageView image){line=l;title=t;handle=h;this.owner=owner;this.duration=duration;this.image=image;}}
    void showMeta(Holder h,SessionOrder265.Item item){
        if(h.model==item.row)return;
        h.model=item.row; Object r=item.row;
        String src=QueueUi120.first(r,THUMB_KEYS);
        if(TextUtils.isEmpty(src)){Object v=QueueSession265.field(r,"c");src=v==null?"":v.toString();}
        if(src.startsWith("http://"))src="https://"+src.substring(7);
        if(!src.equals(h.thumb)){h.thumb=src;h.image.setImageDrawable(null);ShortImages.load(src,h.image,null);}
        String duration=ListActions.value(r,"length");if(TextUtils.isEmpty(duration)){Object v=QueueSession265.field(r,"d");duration=v==null?"":v.toString();}
        h.duration.setText(duration);h.duration.setVisibility(TextUtils.isEmpty(duration)?View.GONE:View.VISIBLE);
        String who=VideoRows191.owner(r);h.owner.setText(who);h.owner.setVisibility(TextUtils.isEmpty(who)?View.GONE:View.VISIBLE);
    }
    public View getView(int i,View recycled,ViewGroup parent){
        Holder h;
        if(recycled==null){
            LinearLayout l=new LinearLayout(c);l.setGravity(Gravity.CENTER_VERTICAL);l.setPadding(0,d(8),0,d(8));
            FrameLayout thumb=new FrameLayout(c);ThumbnailCorners.apply(thumb);ImageView image=new ImageView(c);image.setScaleType(ImageView.ScaleType.CENTER_CROP);thumb.addView(image,new FrameLayout.LayoutParams(-1,-1));
            TextView duration=PanelUi.text(c,"",11);duration.setTag("nicoid_duration");duration.setSingleLine(true);duration.setTextColor(0xffeeeeee);duration.setBackgroundColor(0xbb000000);duration.setPadding(d(3),0,d(3),0);
            FrameLayout.LayoutParams badge=new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.END);badge.setMargins(0,0,d(3),d(3));thumb.addView(duration,badge);
            l.addView(thumb,new LinearLayout.LayoutParams(d(100),d(56)));
            LinearLayout labels=new LinearLayout(c);labels.setOrientation(1);labels.setPadding(d(8),0,0,0);
            TextView owner=PanelUi.text(c,"",12);owner.setSingleLine(true);owner.setEllipsize(TextUtils.TruncateAt.END);
            TextView title=PanelUi.text(c,"",14);title.setGravity(Gravity.CENTER_VERTICAL);title.setMaxLines(3);title.setEllipsize(TextUtils.TruncateAt.END);
            TextView grip=new TextView(c);grip.setText("≡");grip.setTextSize(21);grip.setGravity(Gravity.CENTER);grip.setFocusable(true);
            grip.setBackground(ExpressiveControl264.action(c,0,20));
            labels.addView(title);labels.addView(owner);l.addView(labels,new LinearLayout.LayoutParams(0,-2,1));l.addView(grip,new LinearLayout.LayoutParams(d(48),d(56)));h=new Holder(l,title,grip,owner,duration,image);l.setTag(h);
            grip.setOnLongClickListener(v-> { if(!QueueSession265.editable(state))return false;return v.startDragAndDrop(ClipData.newPlainText("",""),new View.DragShadowBuilder(v),new Drag(state,h.id),0); });
            grip.setOnClickListener(v->actions(h.id));title.setOnClickListener(v->actions(h.id));
        } else h=(Holder)recycled.getTag();
        SessionOrder265.Item item=getItem(i);h.id=item.occurrence;boolean current=item.occurrence==state.order.current();
        String status=current?(state.playing?tr(c,"再生中","Playing","播放中"):tr(c,"一時停止","Paused","暫停")):
                (i<state.order.cursorBoundary()?tr(c,"現在位置より前","Earlier in queue","目前位置之前"):tr(c,"再生予定","Up next","待播"));
        showMeta(h,item);String name=QueueSession265.title(item);
        h.title.setText(name);h.title.setTypeface(null,current?Typeface.BOLD:Typeface.NORMAL);
        h.title.setContentDescription(status+"、"+name);h.handle.setContentDescription(tr(c,"並べ替え・操作","Reorder or edit","排序與操作")+"、"+name);
        PlayingRows265.bind(h.line,h.image,h.title,current ? item.video : null);
        return h.line;
    }
    void actions(long key){
        int ix=state.order.find(key);if(!QueueSession265.editable(state)||ix<0)return;
        String[] opts={tr(c,"ここから再生","Play from here","從此播放"),tr(c,"上へ移動","Move up","向上移動"),tr(c,"下へ移動","Move down","向下移動"),tr(c,"再生リストから削除","Remove from queue","從佇列移除")};
        AlertDialog dlg=UiDialogs.builder(a).setTitle(QueueSession265.title(state.order.item(ix))).setItems(opts,(d,j)->{
            int here=state.order.find(key);if(here<0)return;
            if(j==0)QueueSession265.play(state,key);else if(j==1 && here>0)QueueSession265.reorder(state,key,getItemId(here-1));
            else if(j==2&&here+1<getCount())QueueSession265.reorder(state,key,getItemId(here+1));else if(j==3)QueueSession265.remove(state,key);
        }).setNegativeButton(android.R.string.cancel,null).create();UiDialogs.show(dlg);
    }
}
