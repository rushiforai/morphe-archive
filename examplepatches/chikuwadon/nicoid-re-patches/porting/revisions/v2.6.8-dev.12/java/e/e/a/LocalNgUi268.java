package e.e.a;

import android.app.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.*;
import android.view.*;
import android.widget.*;
import com.sauzask.nicoid.NicoidNGListFragment;
import com.sauzask.nicoid.NicoidCommentListFragment;
import com.sauzask.nicoid.NicoidVideoFragment;
import org.json.*;
import java.util.*;
import java.util.concurrent.*;

/** Shared NG manager and editor, used by both settings and playback. */
public final class LocalNgUi268 {
    private static final String ACCOUNT="saveNGList", LAST="nicoid_ng_last_scope_268";
    private static final String URL="https://nvapi.nicovideo.jp/v1/users/me/ng-comments/client";
    private static final ExecutorService WORK=Executors.newSingleThreadExecutor();
    private static final String[] KIND={"word","id","command"};
    static String tr(Context c,String j,String e,String z){return PanelUi.tr(c,j,e,z);}
    static int dp(Context c,int x){return PanelUi.dp(c,x);}
    static TextView label(Context c,String value,int size){TextView t=PanelUi.text(c,"",size);t.setText(value);return t;}
    static Button button(Context c,String value){Button b=PanelUi.button(c,value);b.setMinHeight(dp(c,48));b.setMinimumHeight(dp(c,48));return b;}
    static void message(Context c,String j,String e,String z){Toast.makeText(c,tr(c,j,e,z),Toast.LENGTH_SHORT).show();}
    static void applyAccount(Activity a){try{Class<?> k=Class.forName("e.e.a.g0");Object instance=k.getConstructor(Context.class,Boolean.class).newInstance(a,Boolean.FALSE);k.getMethod("a").invoke(instance);}catch(Exception ignored){}}
    static boolean online(Activity a){return !LocalNgStore268.prefs(a).getBoolean("nologin",false)&&VideoDetails.cookie().contains("user_session=");}
    static String video(Object owner){if(owner!=null&&"e.e.a.k3".equals(owner.getClass().getName()))owner=QueueSession265.field(owner,"k");return owner instanceof NicoidVideoFragment?((NicoidVideoFragment)owner).b0:null;}
    static String type(Context c,int i){return i==0?tr(c,"NGワード","Blocked word","封鎖文字"):i==1?tr(c,"NGユーザー","Blocked user","封鎖使用者"):tr(c,"NGコマンド","Blocked command","封鎖指令");}
    static String mode(Context c,LocalNgRules268.Mode m){return m==LocalNgRules268.Mode.CONTAINS?tr(c,"部分一致","Contains","部分符合"):m==LocalNgRules268.Mode.EXACT?tr(c,"完全一致","Exact","完全符合"):tr(c,"正規表現","Regular expression","正規表示式");}
    static void settings(Activity a){show(a,null);}
    static void show(Activity a,String video){
        if(a==null||a.isFinishing())return;Manager m=new Manager(a,video);UiDialogs.insetContent(m.root);
        AlertDialog d=UiDialogs.builder(a).setTitle(tr(a,"NG設定","NG settings","NG 設定")).setView(m.root).create();
        m.settingsChrome(d);d.setOnDismissListener(x->m.detach());UiDialogs.show(d);NgWidgets269.frame(d,a,620);NgWidgets269.fillDialog(d,m.root);m.loadAccount();
    }
    private static final Map<NicoidNGListFragment,String> PLAYER_VIDEO=new WeakHashMap<>();
    public static void bindPlayerOwner(NicoidNGListFragment f,Object owner){PLAYER_VIDEO.put(f,video(owner));}
    public static View playerPanel(NicoidNGListFragment f){
        if(f.a0==null)return f.Z;Manager m=new Manager(f.a0,PLAYER_VIDEO.get(f));m.playerSearch();m.root.setPadding(0,dp(f.a0,4),0,0);for(View header:new View[]{m.segments,m.filters,m.footer,m.searchRow})header.setPadding(dp(f.a0,12),0,dp(f.a0,12),0);m.loadAccount();NgWidgets269.playerInsets(m.root,m.list);return m.root;
    }
    static void bindCommentList(NicoidCommentListFragment f){
        if(f.a0==null||f.f0==null)return;
        String video=video(f.b0);
        if(f.Y!=null){View v=f.Y.findViewById(0x7f080055);if(v instanceof Button){Button b=(Button)v;
            if(!"nicoid-ng-capsule".equals(b.getTag()))NgWidgets269.ngCapsule(b);
            b.setVisibility(View.VISIBLE);
            // Preserve the stock listener that selects the NG settings tab.
        }}
        AdapterView.OnItemLongClickListener old=f.f0.getOnItemLongClickListener();
        if(!(old instanceof LongNg))f.f0.setOnItemLongClickListener(new LongNg(f,old));
    }
    private static final class LongNg implements AdapterView.OnItemLongClickListener{
        final NicoidCommentListFragment fragment;final AdapterView.OnItemLongClickListener old;
        LongNg(NicoidCommentListFragment f,AdapterView.OnItemLongClickListener old){fragment=f;this.old=old;}
        public boolean onItemLongClick(AdapterView<?> parent,View v,int pos,long id){
            // The stock adapter binds from its b list. Headers are not data and getItem() is not a row contract.
            int index=pos-fragment.f0.getHeaderViewsCount();
            Object row=fragment.g0!=null&&fragment.g0.b!=null&&index>=0&&index<fragment.g0.b.size()?fragment.g0.b.get(index):null;
            if(row==null)return false;
            String[] fields=LocalNgStore268.fields(row);
            if(fields==null||fragment.a0==null||fragment.a0.isFinishing())return old!=null&&old.onItemLongClick(parent,v,pos,id);
            Manager m=new Manager(fragment.a0,video(fragment.b0));m.edit(null,null,fields);return true;
        }
    }
    private static final class Row {
        final LocalNgRules268.Rule local;final JSONObject account;final String id,source;final int kind;
        Row(LocalNgRules268.Rule r){local=r;account=null;id=r.id;source=r.source;kind=r.kind==LocalNgRules268.Kind.WORD?0:r.kind==LocalNgRules268.Kind.USER?1:2;}
        Row(JSONObject r){local=null;account=r;id=NgCommentData.key(r);source=r.optString("source");String t=r.optString("type");kind="word".equals(t)?0:"id".equals(t)?1:2;}
    }
    private static final class Manager {
        final Activity a;final String video;int activeFilter=0;final SharedPreferences prefs;final LinearLayout root,segments,filters,footer;final EditText search;final TextView status;final TextView empty;final ListView list;final Button add,remove,toggle,more,find,done;boolean settingsLayout,playbackLayout;final LinearLayout searchRow;final Rows adapter;
        final Set<String> selected=new HashSet<>();boolean selecting,local,busy,closed,accountFailed;int filter=-1;JSONArray account=new JSONArray();NetworkTask task;
        Manager(Activity a,String video){
            this.a=a;this.video=video;this.prefs=LocalNgStore268.prefs(a);VideoDetails.initializeCookies(a);local=!online(a)||prefs.getBoolean(LAST,false);
            root=PanelUi.column(a);segments=new LinearLayout(a);root.addView(segments);filters=new LinearLayout(a);root.addView(filters);
            search=new EditText(a);search.setSingleLine(true);search.setHint(tr(a,"NGコンテンツを検索","Search NG content","搜尋 NG 內容"));searchRow=NgWidgets269.searchField(root,search);searchRow.setVisibility(View.GONE);
            status=NgWidgets269.compactLabel(a,"",12);footer=new LinearLayout(a);footer.setGravity(Gravity.CENTER_VERTICAL);root.addView(footer,1);footer.setPadding(0,0,0,0);footer.addView(status,new LinearLayout.LayoutParams(0,-2,1));list=new NgWidgets269.RuleList(a);adapter=new Rows();list.setAdapter(adapter);list.setDivider(new android.graphics.drawable.ColorDrawable(ListDividers191.color(a)));list.setDividerHeight(Math.max(1,dp(a,1)));list.setBackgroundColor(Color.TRANSPARENT);list.setCacheColorHint(Color.TRANSPARENT);PressFeedback.list(list);
            android.widget.FrameLayout listFrame=new android.widget.FrameLayout(a);listFrame.addView(list,new android.widget.FrameLayout.LayoutParams(-1,-1));empty=NgWidgets269.empty(a);listFrame.addView(empty,new android.widget.FrameLayout.LayoutParams(-1,-2,Gravity.CENTER));list.setEmptyView(empty);root.addView(listFrame,new LinearLayout.LayoutParams(-1,0,1));
            add=button(a,tr(a,"登録","Add","登錄"));add.setMinWidth(dp(a,48));add.setPadding(dp(a,8),0,dp(a,8),0);remove=NgWidgets269.icon(a,"trash",tr(a,"削除","Delete","刪除"));toggle=NgWidgets269.icon(a,"✓",tr(a,"有効/無効","Enable/disable","啟用/停用"));more=NgWidgets269.icon(a,"⋮",tr(a,"その他","More","更多"));find=NgWidgets269.icon(a,"⌕",tr(a,"NGコンテンツを検索","Search NG content","搜尋 NG 內容"));
            done=button(a,tr(a,"完了","Done","完成"));NgWidgets269.dialogAction(done,false);done.setMinWidth(dp(a,48));done.setPadding(dp(a,8),0,dp(a,8),0);done.setOnClickListener(v->{selecting=false;selected.clear();render();});
            for(Button b:new Button[]{add,remove,toggle,find,more,done}){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(b==add||b==done?-2:dp(a,48),b==add||b==done?-2:dp(a,48));p.setMarginStart(dp(a,b==more?0:b==find?2:8));footer.addView(b,p);}NgWidgets269.registerButton(add,true);
            find.setOnClickListener(v->NgWidgets269.searchToggle(v,search,searchRow));
            add.setOnClickListener(v->edit(null,null,null));remove.setOnClickListener(v->delete());toggle.setOnClickListener(v->bulkToggle());more.setOnClickListener(v->more());
            search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int af){}public void onTextChanged(CharSequence s,int st,int before,int c){render();}public void afterTextChanged(Editable e){}});
            root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){public void onViewAttachedToWindow(View v){closed=false;render();loadAccount();}public void onViewDetachedFromWindow(View v){detach();}});
            render();
        }
        void settingsChrome(AlertDialog dialog){
            settingsLayout=true;footer.removeView(add);NgWidgets269.dialogAction(add,true);
            LinearLayout actions=new LinearLayout(a);actions.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);
            actions.addView(add,new LinearLayout.LayoutParams(-2,-2));
            Button close=button(a,tr(a,"閉じる","Close","關閉"));NgWidgets269.dialogAction(close,false);
            close.setTextColor(PanelUi.ink(a));close.setOnClickListener(v->{if(selecting){selecting=false;selected.clear();render();}else dialog.dismiss();});
            LinearLayout.LayoutParams slot=new LinearLayout.LayoutParams(-2,-2);slot.setMarginStart(dp(a,8));actions.addView(close,slot);
            NgWidgets269.space(root,4);root.addView(actions,new LinearLayout.LayoutParams(-1,-2));
            render();
        }
        // Fixed headers plus a playing video can consume the entire resized pane.
        // While input is open, put it first; restore the ordinary hierarchy without reparenting the focused editor.
        void playerSearch(){playbackLayout=true;root.removeView(searchRow);root.addView(searchRow,0);
            searchRow.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->playerChrome());
            root.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->playerChrome());
            find.setOnClickListener(v->{NgWidgets269.searchToggle(v,search,searchRow);playerChrome();});
        }
        void playerChrome(){boolean tight=searchRow.getVisibility()==View.VISIBLE&&root.getHeight()>0&&root.getHeight()<dp(a,280);
            int show=tight?View.GONE:View.VISIBLE;segments.setVisibility(show);filters.setVisibility(show);}
        void detach(){closed=true;if(task!=null)task.cancel();busy=false;task=null;}
        void failed(){message(a,"保存できませんでした","Could not save","無法儲存");}
        void saved(){message(a,"NG設定を保存しました","NG rules saved","已儲存 NG 規則");}
        void segmented(LinearLayout parent,String[] labels,int current,java.util.function.IntConsumer select){NgWidgets269.segments(parent,labels,current,select);}
        void render(){
            NgWidgets269.tabs(segments,new String[]{tr(a,"アカウントNG","Account NG","帳號 NG"),tr(a,"ローカルNG","Local NG","本機 NG")},local?1:0,n->{if(busy)return;local=n==1;selecting=false;selected.clear();filter=-1;prefs.edit().putBoolean(LAST,local).apply();render();if(!local)loadAccount();},playbackLayout);
            NgWidgets269.chips(filters,new String[]{tr(a,"すべて","All","全部"),tr(a,"ワード","Word","文字"),tr(a,"ユーザー","User","使用者"),tr(a,"コマンド","Command","指令")},filter+1,n->{filter=n-1;selected.clear();render();});
            LocalNgStore268.Snapshot s=LocalNgStore268.current(prefs);
            ArrayList<Row> rows=new ArrayList<>();if(local){for(LocalNgRules268.Rule r:s.plan.rules())rows.add(new Row(r));}else for(int i=0;i<account.length();i++){JSONObject row=account.optJSONObject(i);if(row!=null)rows.add(new Row(row));}
            String query=search.getText().toString();ArrayList<Row> shown=new ArrayList<>();for(Row r:rows)if((filter<0||r.kind==filter)&&(r.local==null||activeFilter==0||r.local.active(System.currentTimeMillis())==(activeFilter==1))&&(query.isEmpty()||!CommentSearch268.ranges(r.source,query).isEmpty()))shown.add(r);
            adapter.rows=shown;adapter.notifyDataSetChanged();String n=shown.size()+" / "+rows.size();if(selecting)n+=" · "+selected.size()+" "+tr(a,"選択中","selected","已選取");
            if(busy)n=tr(a,"処理中…","Working…","處理中…");else if(!local&&!online(a))n=tr(a,"アカウントNGはログインが必要","Sign in for account NG","帳號 NG 需要登入");else if(!local&&accountFailed)n=tr(a,"取得失敗","Load failed","讀取失敗");else if(local&&!s.valid)n=tr(a,"保存データを読み込めませんでした","Unable to read stored rules","無法讀取已儲存規則");if(local&&s.valid&&!s.enabled)n+=" · "+tr(a,"停止中","Paused","已暫停");status.setText(n);empty.setText(query.isEmpty()?tr(a,"登録された項目はありません","No registered items","尚無已登錄項目"):tr(a,"一致する項目はありません","No matching items","沒有符合項目"));if(busy||(!local&&(!online(a)||accountFailed))||local&&!s.valid)empty.setVisibility(View.GONE);
            done.setVisibility(selecting?View.VISIBLE:View.GONE);find.setVisibility(selecting?View.GONE:View.VISIBLE);add.setVisibility(selecting?View.GONE:View.VISIBLE);add.setEnabled(!busy&&(local?s.valid:online(a)));remove.setVisibility(selecting?View.VISIBLE:View.GONE);toggle.setVisibility(local&&selecting?View.VISIBLE:View.GONE);more.setEnabled(!busy);remove.setEnabled(!busy&&!selected.isEmpty());toggle.setEnabled(!busy&&!selected.isEmpty());if(root.getChildAt(0)==searchRow)playerChrome();
        }
        final class Rows extends BaseAdapter{
            List<Row> rows=Collections.emptyList();public int getCount(){return rows.size();}public Object getItem(int i){return rows.get(i);}public long getItemId(int i){return i;}
            public View getView(int i,View convert,ViewGroup parent){Row r=rows.get(i);String desc=type(a,r.kind);if(r.local!=null){desc=type(a,r.kind)+" · "+mode(a,r.local.mode);if(!r.local.video.isEmpty())desc+=" · "+r.local.video;if(!r.local.active(System.currentTimeMillis()))desc+=" · "+tr(a,"無効/期限切れ","Inactive/expired","停用/過期");long count=LocalNgStore268.count(r.id,video);if(count>0)desc+=" · "+count+" "+tr(a,"一致","matched","符合");}
                View.OnClickListener click=v->{if(selecting){if(!selected.add(r.id))selected.remove(r.id);render();}else edit(r.local,r.account,null);};View.OnLongClickListener hold=v->{selecting=true;selected.add(r.id);render();return true;};
                String[] actions={tr(a,"編集","Edit","編輯"),tr(a,"削除","Delete","刪除")};
                CheckBox box=null;
                if(r.local!=null&&!selecting){
                    box=NgWidgets269.check(a,"",r.local.enabled);
                    box.setContentDescription(tr(a,"有効","Enabled","啟用")+" "+r.source);
                    box.setOnCheckedChangeListener((v,on)->{
                        LocalNgStore268.Snapshot snap=LocalNgStore268.current(prefs);
                        List<LocalNgRules268.Rule> next=new ArrayList<>();
                        for(LocalNgRules268.Rule x:snap.plan.rules())next.add(x.id.equals(r.id)?new LocalNgRules268.Rule(x.id,x.kind,x.mode,x.source,x.video,on,x.expiresAt):x);
                        if(!LocalNgStore268.replace(prefs,snap,snap.enabled,next)){v.setOnCheckedChangeListener(null);v.setChecked(r.local.enabled);failed();}
                        render();
                    });
                }
                return NgWidgets269.ruleRow(a,convert,r.kind,r.source,desc,selecting,selected.contains(r.id),click,hold,box,actions,n->{if(n==0)edit(r.local,r.account,null);else{selected.clear();selected.add(r.id);delete();}});}
        }
        void loadAccount(){
            if(local||busy||!online(a)||closed)return;
            busy=true;accountFailed=false;render();String cookie=VideoDetails.cookie();NetworkTask n=new NetworkTask();task=n;
            n.start(WORK,()->{JSONArray data=null;try{if(cookie.equals(VideoDetails.cookie())){JSONObject response=VideoDetails.request(URL,"GET",true,n);data=response.getJSONObject("data").getJSONArray("items");}}catch(Exception ignored){}final JSONArray result=data;a.runOnUiThread(()->{if(n.cancelled()||closed)return;busy=false;if(result!=null&&cookie.equals(VideoDetails.cookie())){account=result;try{if(prefs.edit().putString(ACCOUNT,NgCommentData.stored(result)).commit())applyAccount(a);}catch(Exception ignored){}}else{accountFailed=true;message(a,"アカウントNGを取得できませんでした","Could not load account NG","無法取得帳號 NG");}render();});});
        }
        void edit(LocalNgRules268.Rule old,JSONObject oldAccount,String[] prefill){
            if(a.isFinishing())return;LinearLayout form=NgWidgets269.form(a);
            boolean canAccount=online(a);boolean editing=old!=null||oldAccount!=null;
            NgWidgets269.Choice scope=NgWidgets269.choice(form,tr(a,"登録先","Destination","登錄位置"),new String[]{tr(a,"アカウントNG","Account NG","帳號 NG"),tr(a,"ローカルNG","Local NG","本機 NG")},old!=null||(!canAccount||oldAccount==null&&local)?1:0);scope.setEnabled(canAccount&&!editing&&prefill!=null);if(prefill==null){scope.setVisibility(View.GONE);((View)form.getChildAt(1)).setVisibility(View.GONE);((View)form.getChildAt(0)).setVisibility(View.GONE);((View)form.getChildAt(2)).setVisibility(View.GONE);}
            NgWidgets269.Choice kind=NgWidgets269.choice(form,tr(a,"対象の種類","Target","對象種類"),new String[]{type(a,0),type(a,1),type(a,2)},old!=null?(old.kind==LocalNgRules268.Kind.WORD?0:old.kind==LocalNgRules268.Kind.USER?1:2):oldAccount!=null?("word".equals(oldAccount.optString("type"))?0:"id".equals(oldAccount.optString("type"))?1:2):0);
            if(prefill!=null&&!canAccount)form.addView(NgWidgets269.compactLabel(a,tr(a,"未ログインのためローカルNGに登録します","Signed out: the rule will be saved locally","未登入，將儲存為本機 NG"),13));
            final String[] targetNames={type(a,0),tr(a,"NGユーザーID","Blocked user ID","封鎖使用者 ID"),type(a,2)};
            EditText value=new EditText(a);value.setTextColor(PanelUi.ink(a));value.setTag("nicoid-managed-input");value.setBackgroundTintList(ColorStateList.valueOf(UiDialogs.accent(a)));value.setText(old!=null?old.source:oldAccount!=null?oldAccount.optString("source"):prefill!=null?prefill[0]:"");NgWidgets269.space(form,8);TextView targetLabel=NgWidgets269.compactLabel(a,targetNames[kind.getSelectedItemPosition()],13);targetLabel.setLabelFor(View.generateViewId());value.setId(targetLabel.getLabelFor());form.addView(targetLabel);NgWidgets269.field(form,value);TextView error=NgWidgets269.errorLabel(form);
            String rawCommands=prefill!=null&&prefill[2]!=null?prefill[2].trim():"";
            final String[] commands=rawCommands.isEmpty()?new String[0]:rawCommands.split("\\s+");Button choose=button(a,tr(a,"コメントのコマンドを選択","Choose a comment command","選擇留言指令"));choose.setBackgroundColor(Color.TRANSPARENT);PressFeedback.apply(choose);form.addView(choose);choose.setOnClickListener(v->NgWidgets269.menu(v,commands,i->value.setText(commands[i])));
            Button details=button(a,tr(a,"詳細設定","Advanced","進階設定"));details.setBackgroundColor(Color.TRANSPARENT);PressFeedback.apply(details);form.addView(details);LinearLayout advanced=PanelUi.column(a);form.addView(advanced);final boolean[] expanded={old!=null};String detailText=details.getText().toString();details.setText(detailText+(expanded[0]?"  ▴":"  ▾"));details.setOnClickListener(v->{expanded[0]=!expanded[0];details.setText(detailText+(expanded[0]?"  ▴":"  ▾"));NgWidgets269.reveal(advanced,expanded[0]);});NgWidgets269.Choice match=NgWidgets269.choice(advanced,tr(a,"マッチ方法","Match method","比對方式"),new String[]{mode(a,LocalNgRules268.Mode.CONTAINS),mode(a,LocalNgRules268.Mode.EXACT),mode(a,LocalNgRules268.Mode.REGEX)},old==null?0:old.mode.ordinal());
            CompoundButton specific=NgWidgets269.check(a,"",false);specific.setText(tr(a,"この動画のみ","This video only","僅限此影片"));specific.setEnabled(video!=null||old!=null&&!old.video.isEmpty());specific.setChecked(old!=null&&!old.video.isEmpty());advanced.addView(specific);
            NgWidgets269.Choice expiry=NgWidgets269.choice(advanced,tr(a,"有効期限","Expiry","有效期限"),new String[]{tr(a,"無期限","No expiry","永久"),tr(a,"24時間","24 hours","24 小時"),tr(a,"7日間","7 days","7 天"),tr(a,"日時指定","Custom date","指定日期")},old!=null&&old.expiresAt>0?3:0);final long[] date={old==null?0:old.expiresAt};Button pick=button(a,tr(a,"期限を選択","Choose expiry","選擇期限"));pick.setBackgroundColor(Color.TRANSPARENT);PressFeedback.apply(pick);advanced.addView(pick);final Runnable[] dateChanged={()->{}};pick.setOnClickListener(v->{
                long seed=date[0]>0?date[0]:System.currentTimeMillis();Calendar initial=Calendar.getInstance();initial.setTimeInMillis(seed);
                Calendar jst=Calendar.getInstance(TimeZone.getTimeZone("Asia/Tokyo"));jst.clear();jst.set(initial.get(Calendar.YEAR),initial.get(Calendar.MONTH),initial.get(Calendar.DAY_OF_MONTH),12,0);
                SearchRange.picker(a,jst.getTimeInMillis(),ms->{Calendar picked=Calendar.getInstance(TimeZone.getTimeZone("Asia/Tokyo"));picked.setTimeInMillis(ms);
                    TimePickerDialog clock=new TimePickerDialog(UiTheme191.context(a),(view,h,m)->{Calendar localDay=Calendar.getInstance();localDay.clear();localDay.set(picked.get(Calendar.YEAR),picked.get(Calendar.MONTH),picked.get(Calendar.DAY_OF_MONTH),h,m);date[0]=localDay.getTimeInMillis();pick.setText(java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.SHORT,java.text.DateFormat.SHORT).format(new Date(date[0])));dateChanged[0].run();},initial.get(Calendar.HOUR_OF_DAY),initial.get(Calendar.MINUTE),android.text.format.DateFormat.is24HourFormat(a));UiDialogs.show(clock);
                });});if(date[0]>0)pick.setText(java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.SHORT,java.text.DateFormat.SHORT).format(new Date(date[0])));

            CompoundButton enabled=NgWidgets269.check(a,tr(a,"有効","Enabled","啟用"),old==null||old.enabled);advanced.addView(enabled,0);
            Runnable visibility=()->{choose.setVisibility(commands.length>1&&kind.getSelectedItemPosition()==2?View.VISIBLE:View.GONE);details.setVisibility(scope.getSelectedItemPosition()==1?View.VISIBLE:View.GONE);advanced.setVisibility(scope.getSelectedItemPosition()==1&&expanded[0]?View.VISIBLE:View.GONE);match.setEnabled(kind.getSelectedItemPosition()==0);pick.setVisibility(expiry.getSelectedItemPosition()==3?View.VISIBLE:View.GONE);};
            final String[] drafts=prefill==null?new String[]{"","",""}:prefill.clone();if(commands.length>0)drafts[2]=commands[0];drafts[kind.getSelectedItemPosition()]=value.getText().toString();final int[] previous={kind.getSelectedItemPosition()};scope.onChange(n->visibility.run());kind.onChange(n->{targetLabel.setText(targetNames[n]);if(drafts!=null){drafts[previous[0]]=value.getText().toString();String x=drafts[n];value.setText(x==null?"":x);previous[0]=n;}visibility.run();});expiry.onChange(n->visibility.run());visibility.run();
            ScrollView scroll=new ScrollView(a);scroll.addView(form);AlertDialog dialog=UiDialogs.builder(a).setTitle(tr(a,editing?"NG設定を編集":"NG設定を登録",editing?"Edit NG rule":"Add NG rule",editing?"編輯 NG 規則":"新增 NG 規則")).setView(scroll).setNegativeButton(tr(a,"キャンセル","Cancel","取消"),null).setPositiveButton(tr(a,editing?"保存":"登録",editing?"Save":"Add",editing?"儲存":"登錄"),null).create();NgWidgets269.showForm(dialog);
            Runnable validate=NgWidgets269.validation(dialog,value,error,()->{
                String x=value.getText().toString();if(x.trim().isEmpty())return null;
                if(scope.getSelectedItemPosition()==1&&expiry.getSelectedItemPosition()==3&&date[0]<=System.currentTimeMillis())return tr(a,"未来の日時を選択してください","Choose a future date and time","請選擇未來的日期和時間");
                if(scope.getSelectedItemPosition()==1&&kind.getSelectedItemPosition()==2&&java.util.regex.Pattern.compile("\\s").matcher(x).find())return tr(a,"コマンドは1つずつ登録してください","Enter one command at a time","請一次輸入一個指令");
                if(scope.getSelectedItemPosition()==1&&kind.getSelectedItemPosition()==0&&match.getSelectedItemPosition()==2)
                    try{com.google.re2j.Pattern.compile(x);}catch(RuntimeException e){return tr(a,"正規表現が不正です","Invalid regular expression","正規表示式無效");}
                return null;});
            dateChanged[0]=validate;expiry.onChangeAfter(validate);match.onChange(n->validate.run());scope.onChange(n->{visibility.run();validate.run();});kind.onChangeAfter(validate);
            dialog.getButton(-1).setOnClickListener(v->{String text=value.getText().toString();int k=kind.getSelectedItemPosition();boolean isLocal=scope.getSelectedItemPosition()==1;validate.run();if(busy||!dialog.getButton(-1).isEnabled())return;
                try{if(isLocal){LocalNgStore268.Snapshot s=LocalNgStore268.current(prefs);List<LocalNgRules268.Rule> next=new ArrayList<>(s.plan.rules());String id=old==null?UUID.randomUUID().toString():old.id;String target=specific.isChecked()?(old!=null&&!old.video.isEmpty()?old.video:video):"";int ex=expiry.getSelectedItemPosition();long now=System.currentTimeMillis(),until=ex==0?0:ex==1?now+86400000L:ex==2?now+604800000L:date[0];if(ex!=0&&until<=now)throw new IllegalArgumentException();LocalNgRules268.Rule r=new LocalNgRules268.Rule(id,LocalNgRules268.Kind.values()[k],k==0?LocalNgRules268.Mode.values()[match.getSelectedItemPosition()]:LocalNgRules268.Mode.EXACT,text,target,enabled.isChecked(),until);if(old!=null)next.removeIf(x->x.id.equals(old.id));next.add(r);new LocalNgRules268(s.enabled,next);if(!LocalNgStore268.replace(prefs,s,s.enabled,next)){failed();return;}saved();dialog.dismiss();local=true;prefs.edit().putBoolean(LAST,true).apply();render();}
                else{if(!online(a)){failed();return;}JSONObject item=new JSONObject().put("type",KIND[k]).put("source",text);dialog.getButton(-1).setEnabled(false);mutate(item,oldAccount==null?Collections.emptyList():Collections.singletonList(oldAccount),ok->{if(!dialog.isShowing())return;if(ok)dialog.dismiss();else validate.run();});local=false;prefs.edit().putBoolean(LAST,false).apply();render();}}
                catch(IllegalArgumentException|JSONException err){NgWidgets269.error(error,tr(a,"重複または無効な設定","Duplicate or invalid rule","重複或無效規則"));}});
        }
        void mutate(JSONObject addition,List<JSONObject> deletion){mutate(addition,deletion,null);}
        void mutate(JSONObject addition,List<JSONObject> deletion,java.util.function.Consumer<Boolean> done){
            if(busy||!online(a)){failed();if(done!=null)done.accept(false);return;}busy=true;render();String cookie=VideoDetails.cookie();NetworkTask n=new NetworkTask();task=n;
            n.start(WORK,()->{boolean success=false;JSONArray data=null;try{if(!cookie.equals(VideoDetails.cookie()))throw new IllegalStateException();if(addition!=null){boolean same=deletion.size()==1&&NgCommentData.key(deletion.get(0)).equals(NgCommentData.key(addition));if(!same)VideoDetails.request(URL,"POST",true,n,NgCommentData.form(addition.getString("type"),addition.getString("source")));}for(JSONObject r:deletion){if(n.cancelled()||!cookie.equals(VideoDetails.cookie()))throw new IllegalStateException();if(addition==null||!NgCommentData.key(r).equals(NgCommentData.key(addition)))VideoDetails.request(URL,"DELETE",true,n,NgCommentData.form(r.getString("type"),r.getString("source")));}success=true;}catch(Exception ignored){}try{if(!n.cancelled()&&cookie.equals(VideoDetails.cookie()))data=VideoDetails.request(URL,"GET",true,n).getJSONObject("data").getJSONArray("items");}catch(Exception ignored){}final JSONArray result=data;final boolean ok=success;a.runOnUiThread(()->{if(n.cancelled()||closed)return;busy=false;if(result!=null&&cookie.equals(VideoDetails.cookie())){account=result;try{if(prefs.edit().putString(ACCOUNT,NgCommentData.stored(result)).commit())applyAccount(a);}catch(Exception ignored){}}boolean confirmed=ok&&result!=null&&cookie.equals(VideoDetails.cookie());if(done!=null)done.accept(confirmed);selected.clear();if(confirmed)saved();else message(a,"変更結果を確認できませんでした。リストを更新してください","Could not confirm changes. Refresh the list","無法確認變更，請重新整理清單");render();});});
        }
        void delete(){if(selected.isEmpty())return;UiDialogs.showBuilder(UiDialogs.builder(a).setTitle(tr(a,"選択したNG設定を削除しますか？","Delete selected NG rules?","刪除所選 NG 規則？")).setNegativeButton(tr(a,"キャンセル","Cancel","取消"),null).setPositiveButton(tr(a,"削除","Delete","刪除"),(d,w)->{if(local){LocalNgStore268.Snapshot s=LocalNgStore268.current(prefs);List<LocalNgRules268.Rule> next=new ArrayList<>(s.plan.rules());next.removeIf(r->selected.contains(r.id));if(LocalNgStore268.replace(prefs,s,s.enabled,next))saved();else failed();selected.clear();render();}else{List<JSONObject> targets=new ArrayList<>();for(int i=0;i<account.length();i++){JSONObject r=account.optJSONObject(i);if(r!=null&&selected.contains(NgCommentData.key(r)))targets.add(r);}mutate(null,targets);}}));}
        void bulkToggle(){if(!local||selected.isEmpty())return;String[] labels={tr(a,"有効にする","Enable","啟用"),tr(a,"無効にする","Disable","停用")};UiDialogs.showBuilder(UiDialogs.builder(a).setItems(labels,(d,i)->{LocalNgStore268.Snapshot s=LocalNgStore268.current(prefs);List<LocalNgRules268.Rule> next=new ArrayList<>();for(LocalNgRules268.Rule r:s.plan.rules())next.add(selected.contains(r.id)?new LocalNgRules268.Rule(r.id,r.kind,r.mode,r.source,r.video,i==0,r.expiresAt):r);if(LocalNgStore268.replace(prefs,s,s.enabled,next))saved();else failed();selected.clear();render();}));}
        // The displayed entries own their callbacks; no index remapping when optional actions disappear.
        final class Entry {
            final String text;final int icon;final boolean checked;final Runnable run;
            Entry(String text,int icon,boolean checked,Runnable run){this.text=text;this.icon=icon;this.checked=checked;this.run=run;}
        }
        void statusFilter(int state){activeFilter=activeFilter==state?0:state;selected.clear();render();}
        void more(){
            ArrayList<Entry> entries=new ArrayList<>();
            if(local){
                String hiddenLabel=tr(a,"NGしたコメントを表示","Show blocked comments","顯示已封鎖留言");
                entries.add(new Entry(hiddenLabel,android.R.drawable.ic_menu_view,false,()->{
                    List<String> hidden=LocalNgStore268.hidden(video);
                    String text=hidden.isEmpty()?tr(a,"該当するコメントはありません","No matching comments","沒有符合的留言"):TextUtils.join("\n\n",hidden);
                    UiDialogs.showBuilder(UiDialogs.builder(a).setTitle(hiddenLabel).setMessage(text).setPositiveButton(tr(a,"閉じる","Close","關閉"),null));
                }));
                entries.add(new Entry(tr(a,"エクスポート","Export","匯出"),android.R.drawable.ic_menu_share,false,this::export));
                entries.add(new Entry(tr(a,"インポート","Import","匯入"),android.R.drawable.ic_menu_upload,false,this::importRules));
            }else entries.add(new Entry(tr(a,"更新","Refresh","重新整理"),android.R.drawable.ic_popup_sync,false,this::loadAccount));
            if(selecting){
                entries.add(new Entry(tr(a,"NGコンテンツを検索","Search NG content","搜尋 NG 內容"),0,false,()->NgWidgets269.searchToggle(more,search,searchRow)));
                entries.add(new Entry(tr(a,"すべて選択","Select all","全選"),android.R.drawable.checkbox_on_background,false,()->{for(Row row:adapter.rows)selected.add(row.id);render();}));
                entries.add(new Entry(tr(a,"選択解除","Clear selection","取消選取"),android.R.drawable.ic_menu_close_clear_cancel,false,()->{selected.clear();render();}));
                entries.add(new Entry(tr(a,"選択を終了","Exit selection","結束選取"),android.R.drawable.ic_menu_close_clear_cancel,false,()->{selecting=false;selected.clear();render();}));
            }
            if(local){
                LocalNgStore268.Snapshot state=LocalNgStore268.current(prefs);
                if(state.valid)entries.add(new Entry(state.enabled?tr(a,"ローカルNGを一時停止","Pause local NG","暫停本機 NG"):tr(a,"ローカルNGを再開","Resume local NG","恢復本機 NG"),android.R.drawable.ic_menu_manage,false,()->{LocalNgStore268.Snapshot fresh=LocalNgStore268.current(prefs);if(!fresh.valid||!LocalNgStore268.replace(prefs,fresh,!fresh.enabled,fresh.plan.rules()))failed();render();}));
                if(activeFilter!=0)entries.add(new Entry(tr(a,"すべて表示","Show all","顯示全部"),android.R.drawable.ic_menu_view,false,()->statusFilter(0)));
                entries.add(new Entry(tr(a,"有効のみ表示","Show enabled only","僅顯示啟用項目"),android.R.drawable.ic_menu_sort_by_size,activeFilter==1,()->statusFilter(1)));
                entries.add(new Entry(tr(a,"無効のみ表示","Show disabled only","僅顯示停用項目"),android.R.drawable.ic_menu_sort_by_size,activeFilter==2,()->statusFilter(2)));
            }
            String[] labels=new String[entries.size()];int[] icons=new int[entries.size()];int checked=-1;
            for(int i=0;i<entries.size();i++){Entry e=entries.get(i);labels[i]=e.text;icons[i]=e.checked?android.R.drawable.checkbox_on_background:e.icon;if(e.checked)checked=i;}
            NgWidgets269.menu(more,labels,icons,checked,i->entries.get(i).run.run());
        }
        void export(){try{LocalNgStore268.Snapshot s=LocalNgStore268.current(prefs);String data=LocalNgStore268.encode(s.enabled,s.plan.rules());Intent intent=new Intent(Intent.ACTION_SEND).setType("application/json").putExtra(Intent.EXTRA_TEXT,data);a.startActivity(Intent.createChooser(intent,tr(a,"ローカルNGをエクスポート","Export local NG","匯出本機 NG")));}catch(Exception e){failed();}}
        void importRules(){EditText input=new EditText(a);input.setHint(tr(a,"エクスポートしたJSONを貼り付け","Paste exported JSON","貼上匯出的 JSON"));input.setMinLines(4);input.setTextColor(PanelUi.ink(a));input.setTag("nicoid-managed-input");AlertDialog d=UiDialogs.builder(a).setTitle(tr(a,"ローカルNGをインポート（置換）","Import local NG (replace)","匯入本機 NG（取代）")).setView(input).setNegativeButton(tr(a,"キャンセル","Cancel","取消"),null).setPositiveButton(tr(a,"置換","Replace","取代"),null).create();PlaybackSession.showForm(d);d.getButton(-1).setOnClickListener(v->{if(LocalNgStore268.restore(prefs,input.getText().toString())){saved();d.dismiss();render();}else input.setError(tr(a,"無効なデータ","Invalid data","無效資料"));});}
    }
}
