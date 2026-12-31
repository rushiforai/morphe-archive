package e.e.a;

import android.app.*;
import android.content.*;
import android.graphics.drawable.Drawable;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import static e.e.a.SeriesProgressUi268.*;

/** Mounted by the registeredseries native tab. The adapter requests only attached visible shelves. */
final class SeriesLibraryUi268 extends LinearLayout implements SharedPreferences.OnSharedPreferenceChangeListener {
    final Activity a;final EditText search;final ListView list;final TextView empty,count;final Items adapter;boolean byName;
    List<SeriesProgress268.Saved> saved=Collections.emptyList();long shelfRevision,epoch;volatile long filterRevision;
    SeriesLibraryUi268(Activity a){
        super(a);this.a=a;setOrientation(VERTICAL);int gap=dp(a,8);setPadding(gap,0,gap,0);
        LinearLayout tools=line(a);addView(tools);count=label(a,"",13);tight(tools,count);LinearLayout field=stack(a);
        search=new EditText(a);search.setSingleLine(true);search.setHint(action(a,19));search.setTextSize(14);NgWidgets269.searchField(field,search);
        Button find=NgWidgets269.icon(a,"⌕",action(a,19));icon(tools,find);find.setOnClickListener(v->NgWidgets269.searchToggle(find,search,field));Button sort=NgWidgets269.icon(a,"",action(a,20));NgWidgets269.glyph(sort,true);icon(tools,sort);sort.setOnClickListener(v->NgWidgets269.menu(v,new String[]{action(a,21),action(a,22)},null,byName?1:0,i->{byName=i==1;filter();}));
        addView(field);field.setVisibility(GONE);empty=label(a,"",14);empty.setGravity(Gravity.CENTER);empty.setPadding(gap,2*gap,gap,2*gap);addView(empty);
        list=new ListView(a);list.setDivider(null);list.setClipToPadding(false);list.setPadding(0,0,0,gap);addView(list,new LinearLayout.LayoutParams(MATCH,0,1));adapter=new Items();list.setAdapter(adapter);
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int n,int after){}public void onTextChanged(CharSequence s,int start,int before,int n){filter();}public void afterTextChanged(Editable e){}});
        setFocusableInTouchMode(true);setDescendantFocusability(FOCUS_BEFORE_DESCENDANTS);reload();
    }
    @Override protected void onAttachedToWindow(){super.onAttachedToWindow();android.preference.PreferenceManager.getDefaultSharedPreferences(a).registerOnSharedPreferenceChangeListener(this);reload();}
    @Override protected void onDetachedFromWindow(){android.preference.PreferenceManager.getDefaultSharedPreferences(a).unregisterOnSharedPreferenceChangeListener(this);shelfRevision++;filterRevision++;super.onDetachedFromWindow();}
    @Override public void onSharedPreferenceChanged(SharedPreferences p,String k){if(k==null||SeriesProgress268.SAVED.equals(k)){reload();return;}
        if(SeriesProgress268.MARKS.equals(k)){for(int i=0;i<list.getChildCount();i++){View v=list.getChildAt(i);if(v instanceof Cell)((Cell)v).refreshLocal();}}}
    void reload(){final long token=++shelfRevision;LOCAL.execute(()->{List<SeriesProgress268.Saved> snapshot=SeriesProgress268.saved(a);
        MAIN.post(()->{if(token!=shelfRevision||!isAttachedToWindow())return;saved=snapshot;epoch++;filter();});});}
    void filter(){
        final String q=FeedLocalSearch259.fold(search.getText().toString());final long token=++filterRevision;final boolean sortName=byName;final List<SeriesProgress268.Saved> input=saved;
        LOCAL.execute(()->{if(token!=filterRevision)return;ArrayList<SeriesProgress268.Saved> shown=new ArrayList<>();
        for(SeriesProgress268.Saved s:input)if(q.isEmpty()||FeedLocalSearch259.fold(s.title).contains(q)||s.id.contains(q))shown.add(s);
        if(sortName)Collections.sort(shown,(l,r)->FeedLocalSearch259.fold(l.title).compareTo(FeedLocalSearch259.fold(r.title)));
        else Collections.sort(shown,(l,r)->Long.compare(r.added,l.added));
        MAIN.post(()->{if(token!=filterRevision||!isAttachedToWindow())return;adapter.shown.clear();adapter.shown.addAll(shown);
        count.setText(tr(a,shown.size()+"シリーズ",shown.size()+" series",shown.size()+" 個系列"));empty.setText(action(a,q.isEmpty()?23:24));empty.setVisibility(adapter.shown.isEmpty()?VISIBLE:GONE);adapter.notifyDataSetChanged();});});
    }
    void open(SeriesProgress268.Saved s){
        ScrollView scroll=new ScrollView(a);LinearLayout parent=stack(a);int g=dp(a,4);parent.setPadding(g,g,g,g);scroll.addView(parent);
        HEADERS.put(parent,new Meta(s.id,s.title,s.thumb,true));VideoDetails.seriesVideos(parent,s.id);
        AlertDialog dialog=UiDialogs.builder(a).setTitle(title(a,s.title,18)).setView(scroll).setNegativeButton(action(a,33),null).create();
        dialog.setOnDismissListener(d->reload());UiDialogs.show(dialog);
        Window w=dialog.getWindow();if(w!=null){int width=a.getResources().getDisplayMetrics().widthPixels;w.setLayout(Math.min(width-dp(a,16),dp(a,680)),WindowManager.LayoutParams.WRAP_CONTENT);}
    }
    final class Items extends BaseAdapter{
        final ArrayList<SeriesProgress268.Saved> shown=new ArrayList<>();
        @Override public int getCount(){return shown.size();}
        @Override public SeriesProgress268.Saved getItem(int i){return shown.get(i);}
        @Override public long getItemId(int i){return i;}
        @Override public View getView(int pos,View convert,ViewGroup parent){Cell cell=convert instanceof Cell?(Cell)convert:new Cell();cell.bind(getItem(pos));return cell;}
    }
    final class Cell extends LinearLayout {
        final TextView name,metric,next,alt,author;final ImageView image;final FrameLayout frame;final ProgressBar p;final Button play,overflow;SeriesProgress268.Saved s;SeriesProgress268.Catalog cat;SeriesProgress268.ViewState state;NetworkTask task;long serial,boundEpoch;
        String loadedThumb="";
        Cell(){super(a);setOrientation(VERTICAL);setPadding(dp(a,4),dp(a,10),dp(a,4),dp(a,10));LinearLayout top=line(a);addView(top);frame=new FrameLayout(a);
            frame.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);image=new ImageView(a);image.setScaleType(ImageView.ScaleType.CENTER_CROP);alt=label(a,"",11);
            frame.addView(image,new FrameLayout.LayoutParams(MATCH,MATCH));frame.addView(alt,new FrameLayout.LayoutParams(MATCH,MATCH));LinearLayout.LayoutParams th=new LinearLayout.LayoutParams(dp(a,112),dp(a,63));th.setMarginEnd(dp(a,8));top.addView(frame,th);
            LinearLayout details=stack(a);tight(top,details);name=label(a,"",15);name.setMaxLines(2);name.setTypeface(name.getTypeface(),android.graphics.Typeface.BOLD);name.setEllipsize(TextUtils.TruncateAt.END);details.addView(name);author=label(a,"",12);author.setMaxLines(2);author.setTextColor(DialogColors.muted(ThemeChoice.isNight(a)));details.addView(author);
            metric=label(a,"",12);addView(metric);p=progress(a);track(this,p);next=label(a,"",12);next.setTextColor(DialogColors.muted(ThemeChoice.isNight(a)));next.setMaxLines(2);next.setEllipsize(TextUtils.TruncateAt.END);addView(next);
            play=NgWidgets269.icon(a,"▶",action(a,1));ControlChrome270.tonalIcon(play,"▶");icon(top,play);overflow=NgWidgets269.icon(a,"⋮",action(a,14));icon(top,overflow);View divider=new View(a);divider.setBackgroundColor(ControlChrome270.neutral(a,0x20));LinearLayout.LayoutParams sep=new LinearLayout.LayoutParams(MATCH,dp(a,1));sep.topMargin=dp(a,8);addView(divider,sep);NgWidgets269.feedback(this,0);
            setOnClickListener(v->{if(s!=null)open(s);});
            play.setOnClickListener(v->{if(state!=null&&state.first>=0)watch(a,cat,state);else if(s!=null)open(s);});
            overflow.setOnClickListener(v->{final SeriesProgress268.Saved current=s;if(current==null)return;NgWidgets269.menu(v,new String[]{action(a,0),action(a,13),action(a,9)},new int[]{android.R.drawable.ic_menu_view,android.R.drawable.ic_menu_rotate,android.R.drawable.ic_menu_delete},i->{
                if(s!=current)return;if(i==0)open(current);else if(i==1){stop();fetch(true);}else LOCAL.execute(()->{boolean ok=SeriesProgress268.unregister(a,current.id);MAIN.post(()->{if(!SeriesLibraryUi268.this.isAttachedToWindow())return;if(!ok)say(a,action(a,29));});});});});
        }
        void bind(SeriesProgress268.Saved row){
            if(s!=null&&s.id.equals(row.id)&&s.title.equals(row.title)&&s.thumb.equals(row.thumb)&&boundEpoch==epoch&&state!=null&&SeriesProgress268.fresh(cat)){s=row;render();return;}
            stop();s=row;boundEpoch=epoch;state=null;cat=null;render();if(isAttachedToWindow())fetch(false);
        }
        void refreshLocal(){final SeriesProgress268.Catalog cc=cat;if(cc==null||!isAttachedToWindow())return;if(!SeriesProgress268.fresh(cc)){stop();cat=null;state=null;render();fetch(false);return;}
            LOCAL.execute(()->{SeriesProgress268.ViewState st=SeriesProgress268.view(a,cc);MAIN.post(()->{if(cc==cat&&isAttachedToWindow()&&SeriesProgress268.fresh(cc)){state=st;render();}});});}
        void stop(){serial++;if(task!=null)task.cancel();task=null;}
        void fetch(boolean refresh){
            if(task!=null||s==null)return;
            NetworkTask n=new NetworkTask();task=n;long token=++serial,scope=SeriesProgress268.generation();String id=s.id;
            n.start(IO,()->{try{
                SeriesProgress268.Catalog cc=SeriesProgress268.load(a,id,refresh,n);
                if(cc==null)throw new IllegalStateException();SeriesProgress268.ViewState st=SeriesProgress268.view(a,cc);
                MAIN.post(()->{if(!accept(n,token,scope,id))return;task=null;if(!SeriesProgress268.fresh(cc)){fetch(false);return;}cat=cc;state=st;render();});
            }catch(Exception e){MAIN.post(()->{if(!accept(n,token,scope,id))return;task=null;if(state==null)metric.setText(action(a,12));});}});
        }
        boolean accept(NetworkTask n,long token,long scope,String id){if(n!=task||token!=serial||n.cancelled()||!isAttachedToWindow()||s==null||!s.id.equals(id))return false;
            if(scope==SeriesProgress268.generation())return true;task=null;cat=null;state=null;render();fetch(false);return false;}
        void render(){
            if(s==null)return;name.setText(title(a,!s.title.isEmpty()?s.title:cat==null?"":cat.title,18));String url=safe(s.thumb);if(url.isEmpty()&&cat!=null)url=safe(cat.thumb);
            // Only use known thumbnail URLs through the existing loader and bind image targets by identity.
            if(!loadedThumb.equals(url)){loadedThumb=url;frame.removeAllViews();ImageView current=new ImageView(a);current.setScaleType(ImageView.ScaleType.CENTER_CROP);TextView placeholder=label(a,"",11);
                frame.addView(current,new FrameLayout.LayoutParams(MATCH,MATCH));frame.addView(placeholder,new FrameLayout.LayoutParams(MATCH,MATCH));if(!url.isEmpty())ThumbnailCorners.load(url,current,placeholder);}
            frame.setVisibility(VISIBLE);author.setText(cat==null?"":(cat.owner.isEmpty()?"":cat.owner+(cat.total>=0?" · ":""))+(cat.total>=0?cat.total+tr(a,"本"," videos"," 部"):""));author.setVisibility(author.length()==0?GONE:VISIBLE);metrics(metric,p,state);next.setText(state==null?"":fetchCount(a,state));next.setVisibility(state!=null?VISIBLE:GONE);
            play.setEnabled(state==null||state.first>=0||!state.completeList);
            play.setContentDescription(action(a,state==null||state.first<0?0:1));
        }
        @Override protected void onAttachedToWindow(){super.onAttachedToWindow();fetch(false);}
        @Override protected void onDetachedFromWindow(){stop();cat=null;state=null;super.onDetachedFromWindow();}
    }
}
