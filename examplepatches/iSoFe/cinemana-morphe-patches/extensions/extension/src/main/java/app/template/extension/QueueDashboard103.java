package app.template.extension;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;
import java.util.*;

/** Tablet landscape presentation only; existing Queue65 owns every transfer action. */
final class QueueDashboard103 {
    final LinearLayout view, columns;
    private final View base;
    private final TextView title,summary,stale,all;
    private final ListView primary,secondary;
    private final Rows first,second;
    private final QueueMetrics103 metrics=new QueueMetrics103();
    private final Map<String,SeasonDownload.Queue65> current=new LinkedHashMap<>();
    private final Map<String,Long> commands=new HashMap<>();
    private boolean fresh,split;
    private final boolean ar;
    private int ink,muted,panel,line,accent;
    QueueDashboard103(View base){
        this.base=base;
        int res=base.getResources().getIdentifier("items_txt","string",base.getContext().getPackageName());
        ar=res!=0&&base.getResources().getString(res).matches(".*[\\u0600-\\u06ff].*");
        colors();
        view=column();view.setLayoutDirection(ar?View.LAYOUT_DIRECTION_RTL:View.LAYOUT_DIRECTION_LTR);
        view.setPadding(dp(12),dp(12),dp(12),0);
        Downloads65.queueClearance103(view);
        LinearLayout header=new LinearLayout(base.getContext());header.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout headings=column();
        title=txt(tr("طابور التنزيلات","Download queue"),21,ink,true);
        summary=txt("",13,muted,false);headings.addView(title);headings.addView(summary);
        header.addView(headings,new LinearLayout.LayoutParams(0,-2,1));
        all=txt("",14,ink,true);all.setGravity(Gravity.CENTER);all.setPadding(dp(14),dp(10),dp(14),dp(10));all.setMinHeight(dp(44));
        all.setTextColor(accent);all.setBackground(shape(panel,true,22));all.setOnClickListener(v->toggleAll());header.addView(all,new LinearLayout.LayoutParams(-2,-2));
        view.addView(header);
        stale=txt("",13,muted,false);stale.setPadding(0,dp(6),0,dp(6));view.addView(stale);
        columns=new LinearLayout(base.getContext());columns.setOrientation(LinearLayout.HORIZONTAL);
        primary=list();secondary=list();first=new Rows(primary);second=new Rows(secondary);
        primary.setAdapter(first);secondary.setAdapter(second);
        columns.addView(primary,new LinearLayout.LayoutParams(0,-1,1.45f));
        LinearLayout.LayoutParams side=new LinearLayout.LayoutParams(0,-1,1f);side.setMarginStart(dp(12));columns.addView(secondary,side);
        view.addView(columns,new LinearLayout.LayoutParams(-1,0,1));
        view.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,orr,ob)->{
            if(r-l!=orr-ol&&r>l)view.post(this::refresh);
        });
    }
    private void colors(){
        ink=Appearance85.color(0xffedf4f8,Appearance85.INK);muted=Appearance85.color(0xffa0b3be,Appearance85.MUTED);
        panel=Appearance85.color(0xff172b36,Appearance85.PANEL);line=Appearance85.color(0xff344a57,Appearance85.LINE);
        accent=Theme87.readable(Appearance85.accent(0xff82c8f2),panel);
    }
    private String tr(String arabic,String english){return ar?arabic:english;}
    private int dp(float n){return Math.round(base.getResources().getDisplayMetrics().density*n);}
    private LinearLayout column(){LinearLayout v=new LinearLayout(base.getContext());v.setOrientation(LinearLayout.VERTICAL);return v;}
    private TextView txt(String value,int sp,int color,boolean bold){TextView t=new TextView(base.getContext());t.setText(value);t.setTextSize(sp);t.setTextColor(color);t.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
    private void set(TextView t,String s){if(!TextUtils.equals(t.getText(),s))t.setText(s);}
    private GradientDrawable shape(int color,boolean border,float radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(Appearance85.radius(radius)));if(border)d.setStroke(Math.max(1,dp(1)),line);return d;}
    private ListView list(){ListView l=new ListView(base.getContext());l.setItemsCanFocus(true);l.setDivider(null);l.setBackgroundColor(Color.TRANSPARENT);l.setClipToPadding(false);l.setPadding(0,0,0,dp(174));Downloads65.queueClearance103(l);return l;}
    void refresh(){
        if(view.getVisibility()!=View.VISIBLE||!view.isShown())return;
        Downloads65.requestNative101(base.getContext());fresh=Downloads65.freshDisplay103();
        Map<String,SeasonDownload.Queue65> nativeRows=new HashMap<>();
        List<SeasonDownload.Queue65> nativeList=Downloads65.nativeQueue101();
        for(SeasonDownload.Queue65 n:nativeList)nativeRows.put(n.id,n);
        current.clear();for(SeasonDownload.Queue65 q:SeasonDownload.queue65())current.put(q.id,q);
        for(SeasonDownload.Queue65 q:nativeList)if(!current.containsKey(q.id))current.put(q.id,q);
        metrics.retain(current.keySet());commands.keySet().retainAll(current.keySet());
        List<Line> active=new ArrayList<>(),waiting=new ArrayList<>(),paused=new ArrayList<>(),checking=new ArrayList<>();
        int running=0,preparing=0;double aggregate=0;boolean totalKnown=true;
        for(SeasonDownload.Queue65 q:current.values()){
            SeasonDownload.Queue65 n=nativeRows.get(q.id);
            boolean matching=n!=null&&q.metricTask103()!=0&&q.metricTask103()==n.metricTask103();
            boolean progress=matching&&"PROGRESS".equals(q.nativeState)&&"PROGRESS".equals(n.nativeState)&&!q.paused&&!q.pending103()&&!q.cancelling&&!Downloads65.cancelling67(q.id);
            QueueMetrics103.Reading m=metrics.read(q.id,q.metricTask103(),matching?n.measuredAt103:-1,matching?n.bytes:q.bytes,matching?n.total:q.total,progress,fresh);
            Line item=new Line(q,progress?n:q,m);
            if(progress){running++;if(m.bytesPerSecond<0)totalKnown=false;else aggregate+=m.bytesPerSecond;}
            switch(q.phase101()){
                case ACTIVE:active.add(item);break;
                case PREPARING:preparing++;active.add(item);break;
                case WAITING:waiting.add(item);break;
                case PAUSED:paused.add(item);break;
                default:checking.add(item);break;
            }
        }
        String status=(active.size()-preparing)+tr(" جارية"," active")+"  ·  "+waiting.size()+tr(" انتظار"," waiting")+"  ·  "+paused.size()+tr(" متوقفة"," paused");
        if(preparing>0)status+="  ·  "+preparing+tr(" تجهيز"," preparing");
        if(!checking.isEmpty())status+="  ·  "+checking.size()+tr(" تحقق"," checking");
        if(running>0&&totalKnown&&fresh&&running==active.size())status+="  ·  "+speed(aggregate);
        set(summary,!fresh&&!Downloads65.nativeKnown103()&&current.isEmpty()?"—":status);
        stale.setVisibility(fresh?View.GONE:View.VISIBLE);
        set(stale,Downloads65.nativeKnown103()?tr("آخر حالة متاحة · جارٍ تحديث البيانات","Last available state · refreshing"):tr("جارٍ قراءة طابور التنزيلات…","Reading download queue…"));
        boolean pause=wantsPause();set(all,pause?tr("إيقاف الكل","Pause all"):tr("استئناف الكل","Resume all"));
        boolean actionable=false;for(SeasonDownload.Queue65 q:current.values())if(canControl(q)&&bulkTarget104(q.paused,pause)){actionable=true;break;}
        all.setEnabled(actionable);all.setAlpha(actionable?1f:.45f);
        boolean wide=(view.getWidth()>0?view.getWidth()/base.getResources().getDisplayMetrics().density:base.getResources().getConfiguration().screenWidthDp)>=720;
        if(wide!=split||secondary.getVisibility()!=(wide?View.VISIBLE:View.GONE)){
            split=wide;secondary.setVisibility(wide?View.VISIBLE:View.GONE);
        }
        List<Line> left=new ArrayList<>(),right=new ArrayList<>();
        group(left,"active",tr("التنزيلات الجارية","Active downloads"),active,true);
        group(right,"waiting",tr("قائمة الانتظار","Waiting queue"),waiting,true);
        group(right,"paused",tr("المتوقفة","Paused"),paused,false);
        group(right,"checking",tr("جارٍ التحقق","Checking"),checking,false);
        if(!wide){left.addAll(right);right.clear();}
        first.update(left);second.update(right);
    }
    private void group(List<Line> target,String key,String header,List<Line> items,boolean always){
        if(!always&&items.isEmpty())return;
        target.add(new Line("#"+key,header+"  ·  "+items.size(),false));
        target.addAll(items);
        if(items.isEmpty())target.add(new Line("#"+key+"empty",fresh?tr("لا توجد عناصر","No items"):tr("بانتظار التحديث","Awaiting update"),true));
    }
    private boolean recent(SeasonDownload.Queue65 q){Long at=commands.get(q.id);return at!=null&&android.os.SystemClock.elapsedRealtime()-at<2000;}
    private boolean canControl(SeasonDownload.Queue65 q){return fresh&&Downloads65.freshDisplay103()&&q.toggleable103()&&!Downloads65.cancelling67(q.id)&&!recent(q);}
    private boolean canCancel(SeasonDownload.Queue65 q){return fresh&&Downloads65.freshDisplay103()&&q.cancelable&&!q.cancelling&&!Downloads65.cancelling67(q.id)&&!recent(q);}
    // Pause targets running/waiting items; resume targets held items.
    static boolean bulkTarget104(boolean paused,boolean pause){return paused!=pause;}
    private boolean wantsPause(){for(SeasonDownload.Queue65 q:current.values())if(!q.paused&&!q.cancelling&&!Downloads65.cancelling67(q.id))return true;return false;}
    private void toggle(SeasonDownload.Queue65 q){if(q!=null&&canControl(q)){commands.put(q.id,android.os.SystemClock.elapsedRealtime());q.toggle();}}
    private void toggleAll(){boolean pause=wantsPause();for(SeasonDownload.Queue65 q:current.values())if(bulkTarget104(q.paused,pause))toggle(q);refresh();}
    private void cancel(SeasonDownload.Queue65 q){
        if(q==null||!canCancel(q))return;
        new SettingsDialog88.Builder(base.getContext()).setTitle(tr("إلغاء التنزيل؟","Cancel download?"))
            .setMessage(q.title+"\n"+tr("سيُحذف الجزء المحمّل من هذا العنصر.","The downloaded portion of this item will be deleted."))
            .setNegativeButton(tr("رجوع","Back"),null)
            .setPositiveButton(tr("إلغاء التنزيل","Cancel download"),(dialog,which)->{
                SeasonDownload.Queue65 latest=current.get(q.id);
                if(view.isShown()&&q.sameControl103(latest)&&canCancel(latest)){
                    commands.put(q.id,android.os.SystemClock.elapsedRealtime());latest.cancel(base.getContext(),this::refresh);refresh();
                }
            }).show();
    }
    private String speed(double bytes){return bytes<0?"—":bytes>=1048576?String.format(Locale.US,"%.1f MB/s",bytes/1048576):String.format(Locale.US,"%.0f KB/s",bytes/1024);}
    private String eta(long seconds){
        if(seconds<0)return "—";
        if(seconds<60)return tr("أقل من دقيقة","< 1 min");
        if(seconds<3600)return "≈ "+(seconds+59)/60+tr(" د"," min");
        return "≈ "+(seconds/3600)+tr(" س "," h ")+(seconds%3600)/60+tr(" د"," min");
    }
    private String mb(long bytes){return String.format(Locale.US,"%.1f MB",Math.max(0,bytes)/1048576.0);}
    private static final class Line {
        final String key,label;final boolean empty;final SeasonDownload.Queue65 q,data;final QueueMetrics103.Reading m;
        Line(String key,String label,boolean empty){this.key=key;this.label=label;this.empty=empty;q=null;data=null;m=QueueMetrics103.UNKNOWN;}
        Line(SeasonDownload.Queue65 q,SeasonDownload.Queue65 data,QueueMetrics103.Reading m){this.q=q;this.data=data;this.m=m;key="item:"+q.id;label="";empty=false;}
    }
    private final class Rows extends BaseAdapter {
        final ListView list;List<Line> entries=Collections.emptyList();
        Rows(ListView list){this.list=list;}
        void update(List<Line> next){
            boolean same=entries.size()==next.size();
            if(same)for(int i=0;i<next.size();i++)if(!entries.get(i).key.equals(next.get(i).key)){same=false;break;}
            entries=next;
            if(!same){notifyDataSetChanged();return;}
            int start=list.getFirstVisiblePosition();
            for(int i=0;i<list.getChildCount()&&start+i<entries.size();i++){
                View child=list.getChildAt(i);Line item=entries.get(start+i);
                if(item.q==null&&child instanceof TextView)bindHeader((TextView)child,item);
                else if(child instanceof CardRow&&item.q!=null)((CardRow)child).bind(item);
            }
        }
        public int getCount(){return entries.size();}
        public Object getItem(int pos){return entries.get(pos);}
        public long getItemId(int pos){return pos;}
        public int getViewTypeCount(){return 2;}
        public int getItemViewType(int pos){return entries.get(pos).q==null?0:1;}
        private void bindHeader(TextView t,Line item){
            set(t,item.label);t.setTextColor(item.empty?muted:ink);t.setTypeface(null,item.empty?Typeface.NORMAL:Typeface.BOLD);
            t.setPadding(dp(6),dp(10),dp(6),dp(8));
        }
        public View getView(int pos,View convert,ViewGroup parent){
            Line item=entries.get(pos);
            if(item.q==null){TextView t=convert instanceof TextView?(TextView)convert:txt("",15,ink,true);bindHeader(t,item);return t;}
            CardRow row=convert instanceof CardRow?(CardRow)convert:new CardRow();row.bind(item);return row;
        }
    }
    private final class CardRow extends LinearLayout {
        final TextView name,state,amount,details;final ProgressBar bar;final Control toggle,cancel;
        String id="";
        CardRow(){
            super(base.getContext());setOrientation(VERTICAL);setPadding(0,0,0,dp(8));
            LinearLayout box=column();box.setBackground(shape(panel,true,14));box.setPadding(dp(12),dp(9),dp(12),dp(9));addView(box,new LinearLayout.LayoutParams(-1,-2));
            LinearLayout header=new LinearLayout(getContext());header.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout desc=column();name=txt("",16,ink,true);name.setMaxLines(1);name.setEllipsize(TextUtils.TruncateAt.END);
            state=txt("",12,muted,false);desc.addView(name);desc.addView(state);header.addView(desc,new LinearLayout.LayoutParams(0,-2,1));
            toggle=new Control(0);cancel=new Control(2);
            header.addView(toggle,new LinearLayout.LayoutParams(dp(44),dp(44)));header.addView(cancel,new LinearLayout.LayoutParams(dp(44),dp(44)));
            toggle.setOnClickListener(v->{QueueDashboard103.this.toggle(current.get(id));refresh();});
            cancel.setOnClickListener(v->QueueDashboard103.this.cancel(current.get(id)));box.addView(header);
            amount=txt("",12,muted,false);amount.setTextDirection(View.TEXT_DIRECTION_LTR);
            bar=new ProgressBar(getContext(),null,android.R.attr.progressBarStyleHorizontal);bar.setMax(100);bar.setProgressTintList(ColorStateList.valueOf(accent));bar.setProgressBackgroundTintList(ColorStateList.valueOf(line));
            box.addView(bar,new LinearLayout.LayoutParams(-1,dp(7)));box.addView(amount);
            details=txt("",13,ink,false);details.setPadding(0,dp(5),0,0);box.addView(details);
        }
        void bind(Line item){
            SeasonDownload.Queue65 q=item.q;id=q.id;
            set(name,q.title+(q.episode.isEmpty()||"0".equals(q.episode)?"":"  ·  S"+q.season+" E"+q.episode));
            set(state,q.status103(ar));state.setTextColor(item.m.bytesPerSecond>=0&&fresh?accent:muted);
            SeasonDownload.Queue65 data=item.data;boolean sized=data.total>0;boolean hasProgress=data.bytes>0||sized;
            bar.setVisibility(hasProgress?VISIBLE:GONE);if(bar.getProgress()!=data.percent)bar.setProgress(data.percent);
            amount.setVisibility(hasProgress?VISIBLE:GONE);set(amount,sized?data.percent+"%  ·  "+mb(data.bytes)+" / "+mb(data.total):mb(data.bytes));
            boolean active=q.phase101()==DownloadPolicy101.Phase.ACTIVE&&!q.cancelling;
            details.setVisibility(active?VISIBLE:GONE);
            set(details,tr("السرعة: ","Speed: ")+speed(item.m.bytesPerSecond)+"  ·  "+tr("المتبقي: ","Remaining: ")+eta(item.m.etaSeconds));
            toggle.kind=q.paused?1:0;toggle.setContentDescription(q.paused?tr("استئناف","Resume"):tr("إيقاف مؤقت","Pause"));
            toggle.setEnabled(canControl(q));toggle.setAlpha(toggle.isEnabled()?1f:.35f);toggle.invalidate();
            cancel.setContentDescription(tr("إلغاء التنزيل","Cancel download"));cancel.setEnabled(canCancel(q));cancel.setAlpha(cancel.isEnabled()?1f:.35f);
        }
    }
    private final class Control extends View {
        int kind;final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        Control(int kind){super(base.getContext());this.kind=kind;setFocusable(true);}
        @Override protected void onDraw(Canvas c){
            super.onDraw(c);float x=getWidth()/2f,y=getHeight()/2f,r=dp(7);
            paint.setColor(muted);paint.setStyle(Paint.Style.STROKE);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);paint.setStrokeWidth(dp(1.8f));
            if(kind==0){c.drawLine(x-r*.45f,y-r,x-r*.45f,y+r,paint);c.drawLine(x+r*.45f,y-r,x+r*.45f,y+r,paint);}
            else if(kind==1){Path p=new Path();p.moveTo(x-r*.65f,y-r);p.lineTo(x+r,y);p.lineTo(x-r*.65f,y+r);p.close();c.drawPath(p,paint);}
            else{c.drawLine(x-r*.7f,y-r*.7f,x+r*.7f,y+r*.7f,paint);c.drawLine(x+r*.7f,y-r*.7f,x-r*.7f,y+r*.7f,paint);}
        }
    }
}
