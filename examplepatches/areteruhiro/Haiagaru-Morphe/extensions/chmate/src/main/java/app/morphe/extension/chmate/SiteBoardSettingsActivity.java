package app.morphe.extension.chmate;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.*;
import android.widget.*;
import java.io.IOException;
import java.net.URI;
import java.util.*;

/** Entry is placed in ChMate's existing board settings, not in a parallel settings menu. */
public final class SiteBoardSettingsActivity extends Activity {
    private SiteBoardGateway gateway;private LinearLayout rows;
    @Override protected void onCreate(Bundle state){super.onCreate(state);gateway=SiteBoardGateway.get(this);setTitle("板の追加");render();
        if(state==null&&getIntent().getBooleanExtra("authenticateAnimanch",false))for(SiteBoardProtocol.Board board:gateway.boards.values())if(board.kind.equals("animanch")){authenticate(board);break;}
    }
    private void render(){
        ScrollView scroll=new ScrollView(this);rows=new LinearLayout(this);rows.setOrientation(LinearLayout.VERTICAL);int gap=(int)(16*getResources().getDisplayMetrics().density);rows.setPadding(gap,gap,gap,gap);scroll.addView(rows);setContentView(scroll);
        Button back=new Button(this);back.setText("掲示板設定へ戻る");back.setOnClickListener(v->finish());rows.addView(back);
        TextView help=new TextView(this);help.setText("標準の「掲示板設定」にある「エッヂ」「オルグ板」「爆サイ」「ふたば」「あにまん」「たぬき（2ch2）」で「使用する」をオンにし、「板一覧を取得/更新」を押してください。板一覧に追加されます。これらのサイト設定は初期ONです。\nここでは認証や個別の板・スレURLの手動登録を行えます。たぬき（2ch2）はテキストの新規スレ作成と返信に対応しています。");rows.addView(help);
        Button add=new Button(this);add.setText("板・スレのURLを登録");add.setOnClickListener(v->add());rows.addView(add);
        Button ranking=new Button(this);ranking.setText("ふたばの勢いランキング（ふたぽ）");ranking.setOnClickListener(v->FutabaRanking.show(this));rows.addView(ranking);
        Button listLimit=new Button(this);listLimit.setText("スレ一覧の表示件数（ふたば・爆サイ／板別）");listLimit.setOnClickListener(v->selectListLimitBoard());rows.addView(listLimit);
        addBakusaiControls(this, rows);
        Button menu=new Button(this);menu.setText("板一覧から追加");menu.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("掲示板を選択").setItems(new String[]{"爆サイ","ふたば","あにまん","たぬき（2ch2）"},(d,n)->{
            String kind=new String[]{"bakusai","futaba","animanch","2ch2"}[n];if(n==0)new AlertDialog.Builder(this).setTitle("爆サイの地域").setItems(SiteBoardMenuProtocol.REGION_NAMES,(r,index)->loadMenu(kind,index)).setNegativeButton("キャンセル",null).show();else loadMenu(kind,0);
        }).setNegativeButton("キャンセル",null).show());rows.addView(menu);
        Set<String> hosts=new HashSet<>();hosts.add("bakusai.com");List<String> futaba=new ArrayList<>();
        for(String key:new TreeSet<>(gateway.boards.keySet())){
            SiteBoardProtocol.Board selected=gateway.boards.get(key);if(selected.kind.equals("futaba"))futaba.add(key);
            if(!hosts.add(selected.host))continue;Button auth=new Button(this);auth.setText("認証："+selected.host);auth.setOnClickListener(v->authenticate(selected));rows.addView(auth);
        }
        if(!futaba.isEmpty()){Button password=new Button(this);password.setText("ふたばの削除キーを設定");password.setOnClickListener(v->{String[] labels=new String[futaba.size()];for(int n=0;n<labels.length;n++)labels[n]=gateway.names.get(futaba.get(n));new AlertDialog.Builder(this).setTitle("板を選択").setItems(labels,(d,index)->password(gateway.boards.get(futaba.get(index)))).setNegativeButton("キャンセル",null).show();});rows.addView(password);}
    }
    static void addBakusaiControls(Activity activity, LinearLayout rows) {
        SiteBoardGateway gateway = SiteBoardGateway.get(activity);
        Button login = new Button(activity);
        login.setText("爆サイにログイン（Zauth）");
        login.setOnClickListener(view ->
                authenticate(activity, gateway, "bakusai.com", SiteAuthenticationPolicy.BAKUSAI_LOGIN));
        rows.addView(login);

        Switch blockCookies = new Switch(activity);
        blockCookies.setText("爆サイのCookieをブロックする");
        blockCookies.setChecked(gateway.prefs.getBoolean(SiteBoardGateway.BLOCK_BAKUSAI_COOKIES, false));
        blockCookies.setOnCheckedChangeListener((button, checked) ->
                gateway.prefs.edit().putBoolean(SiteBoardGateway.BLOCK_BAKUSAI_COOKIES, checked).apply());
        rows.addView(blockCookies);

        addBakusaiHelp(activity, rows,
                "オンにすると、Haiagaruは爆サイにCookieを送らず、受信したCookieも保存しません。"
                + "閲覧や返信でログイン状態を使う場合はオフにします。初期設定はオフです。");

        LiveSettings live = new LiveSettings(gateway.prefs, () -> {});
        addBakusaiToggle(activity, rows, gateway, live, SiteBoardGateway.EXTEND_BAKUSAI_LIST_TIMEOUT,
                "爆サイのスレ一覧のタイムアウトを延長", false);
        addBakusaiHelp(activity, rows,
                "オンにすると、スレ一覧の取得でChMateが応答を待つ上限を120秒に延長します。"
                + "オフでは通常の上限を使います。初期設定はオフです。");

        LiveSettings.Toggle threadTimeout = new LiveSettings.Toggle(activity);
        threadTimeout.setText("爆サイのスレ本文のタイムアウトを延長");
        threadTimeout.setChecked(gateway.prefs.getBoolean(SiteBoardGateway.EXTEND_BAKUSAI_THREAD_TIMEOUT, true));
        rows.addView(threadTimeout);
        addBakusaiHelp(activity, rows,
                "オンにすると、スレ本文の取得処理の上限を下の欄で指定できます。"
                + "1〜600秒で設定でき、初期値は120秒です。タイムアウト結果を返す時間もChMate側に確保します。"
                + "オフでは通常の上限を使います。初期設定はオンです。");

        EditText timeout = new EditText(activity);
        timeout.setId(View.generateViewId());
        timeout.setSingleLine(true);
        timeout.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        timeout.setText(Integer.toString(gateway.configuredBakusaiThreadTimeoutSeconds()));
        timeout.setEnabled(threadTimeout.isChecked());
        TextView timeoutLabel = new TextView(activity);
        timeoutLabel.setText("爆サイのスレ本文のタイムアウト（秒）");
        timeoutLabel.setLabelFor(timeout.getId());
        rows.addView(timeoutLabel);
        rows.addView(timeout);
        live.toggle(threadTimeout, SiteBoardGateway.EXTEND_BAKUSAI_THREAD_TIMEOUT,
                () -> timeout.setEnabled(threadTimeout.isChecked()));
        live.number(timeout, SiteBoardGateway.BAKUSAI_THREAD_TIMEOUT_SECONDS,
                1, SiteBoardGateway.MAX_BAKUSAI_THREAD_TIMEOUT_SECONDS);

        addBakusaiToggle(activity, rows, gateway, live, SiteBoardGateway.BAKUSAI_PARTIAL_PREVIEW,
                "爆サイで取得できたレスを読み込み中にプレビュー", false);
        addBakusaiHelp(activity, rows,
                "オンにすると、全ページの取得を待たず、取得できたレスを元の番号順に表示します。"
                + "プレビューにはNG判定前のレスが表示されます。取得が終わると通常のスレ表示に切り替わります。初期設定はオフです。");

        addBakusaiToggle(activity, rows, gateway, live, SiteBoardGateway.CACHE_BAKUSAI_THREAD_PAGES,
                "爆サイの取得済みページを一時保存", true);
        addBakusaiHelp(activity, rows,
                "取得できた複数ページ目をすぐ保存し、失敗後の再取得で5分間再利用します。"
                + "スレの最初のページは毎回取得し直します。保存容量は最大24MBです。初期設定はオンです。");

        LiveSettings.Toggle notifyFetch = new LiveSettings.Toggle(activity);
        notifyFetch.setText("爆サイのスレ本文取得を通知");
        notifyFetch.setChecked(gateway.prefs.getBoolean(SiteBoardGateway.NOTIFY_BAKUSAI_THREAD_FETCH, true));
        rows.addView(notifyFetch);
        notifyFetch.setOnCheckedChangeListener((button, checked) -> {
            if (checked && Build.VERSION.SDK_INT >= 33
                    && activity.checkSelfPermission("android.permission.POST_NOTIFICATIONS") != android.content.pm.PackageManager.PERMISSION_GRANTED)
                activity.requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 0x4847);
        });
        live.toggle(notifyFetch, SiteBoardGateway.NOTIFY_BAKUSAI_THREAD_FETCH);
        addBakusaiHelp(activity, rows,
                "オンにすると、取得中と取得完了または失敗を通知します。Androidの通知権限が必要です。初期設定はオンです。");

        addBakusaiToggle(activity, rows, gateway, live, SiteBoardGateway.BACKGROUND_BAKUSAI_THREAD_FETCH,
                "爆サイのスレ本文取得をバックグラウンドで継続", false);
        addBakusaiHelp(activity, rows,
                "オンにすると、画面を離れても複数ページの取得をフォアグラウンドサービスで継続します。"
                + "Androidが実行中の通知を表示します。取得期限は上のタイムアウト設定に従います。初期設定はオフです。");

        LiveSettings.Toggle pace = new LiveSettings.Toggle(activity);
        pace.setText("爆サイのスレ一覧の取得間隔を空ける");
        pace.setChecked(gateway.prefs.getBoolean(SiteBoardGateway.PACE_BAKUSAI_LIST, SiteBoardGateway.BAKUSAI_LIST_PACING_DEFAULT));
        rows.addView(pace);
        addBakusaiHelp(activity, rows,
                "オンにすると、一覧ページの連続取得に間隔を空けます。初期値は2500ミリ秒（2.5秒）です。"
                + "オフでは一覧の間隔待ちを省きます。初期設定はオフです。"
                + "\n本文を複数ページ取得するときは2.5秒間隔です。サイトからアクセス制限の応答があったときは、追加取得を一時停止します。");

        TextView delayLabel = new TextView(activity);
        delayLabel.setText("爆サイのスレ一覧の取得間隔（1〜10000ミリ秒）");
        EditText delay = new EditText(activity);
        delay.setId(View.generateViewId());
        delayLabel.setLabelFor(delay.getId());
        rows.addView(delayLabel);
        delay.setSingleLine(true);
        delay.setHint("2500");
        delay.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        delay.setText(Integer.toString(gateway.configuredBakusaiListInterval()));
        delay.setEnabled(pace.isChecked());
        rows.addView(delay);
        live.toggle(pace, SiteBoardGateway.PACE_BAKUSAI_LIST, () -> delay.setEnabled(pace.isChecked()));
        live.number(delay, SiteBoardGateway.BAKUSAI_LIST_INTERVAL, 1,
                SiteBoardGateway.MAX_BAKUSAI_LIST_INTERVAL);

        addBakusaiHelp(activity, rows,
                "読み込み中に間隔待ちがあると、次の通信までの秒数が表示されます。"
                + "本文の残りページ数が分かった場合は、通信時間を除いた待機の目安も表示します。");
    }

    private static void addBakusaiHelp(Activity activity, LinearLayout rows, String text) {
        TextView help = new TextView(activity);
        help.setText(text);
        rows.addView(help);
    }

    private static void addBakusaiToggle(Activity activity, LinearLayout rows, SiteBoardGateway gateway,
            LiveSettings live, String key, String title, boolean initial) {
        LiveSettings.Toggle toggle = new LiveSettings.Toggle(activity);
        toggle.setText(title);
        toggle.setChecked(gateway.prefs.getBoolean(key, initial));
        rows.addView(toggle);
        live.toggle(toggle, key);
    }

    private void selectListLimitBoard(){
        List<String> keys=new ArrayList<>();List<String> labels=new ArrayList<>();
        for(String key:gateway.boards.keySet()){
            SiteBoardProtocol.Board board=gateway.boards.get(key);
            if(board==null||!(board.kind.equals("futaba")||board.kind.equals("bakusai")))continue;
            keys.add(key);labels.add(gateway.names.getOrDefault(key,board.url)+"（"+gateway.listLimit(key)+"件）\n"+board.url);
        }
        if(keys.isEmpty()){message("ふたば・爆サイの板を追加してください");return;}
        LinearLayout content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);
        EditText query=new EditText(this);query.setSingleLine(true);query.setHint("板名・URLで検索");content.addView(query);
        ListView list=new ListView(this);ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_list_item_1,new ArrayList<>(labels));list.setAdapter(adapter);
        content.addView(list,new LinearLayout.LayoutParams(-1,(int)(360*getResources().getDisplayMetrics().density)));
        query.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){}public void onTextChanged(CharSequence s,int start,int before,int count){adapter.getFilter().filter(s);}public void afterTextChanged(android.text.Editable e){}});
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("表示件数を設定する板").setView(content).setNegativeButton("閉じる",null).create();
        list.setOnItemClickListener((parent,view,position,id)->{
            String label=adapter.getItem(position);int selected=labels.indexOf(label);if(selected<0)return;
            dialog.dismiss();editListLimit(keys.get(selected));
        });dialog.show();
    }
    private void editListLimit(String key){
        SiteBoardProtocol.Board board=gateway.boards.get(key);if(board==null)return;
        EditText count=new EditText(this);count.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);count.setSingleLine(true);
        count.setText(String.valueOf(gateway.listLimit(key)));count.setSelectAllOnFocus(true);
        LinearLayout content=new LinearLayout(this);content.setPadding(24,16,24,8);content.setOrientation(LinearLayout.VERTICAL);
        TextView help=new TextView(this);help.setText("スレ一覧に表示する最大件数（1〜500件）。実際の取得数は掲示板の公開ページ数によります。");content.addView(help);content.addView(count);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(gateway.names.getOrDefault(key,board.url)).setView(content).setNegativeButton("キャンセル",null).setPositiveButton("保存",null).create();
        dialog.setOnShowListener(ignored->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(button->{
            try{gateway.listLimit(key,Integer.parseInt(count.getText().toString().trim()));dialog.dismiss();}
            catch(Exception error){count.setError("1〜500の数値を入力してください");}
        }));dialog.show();
    }
    private void loadMenu(String kind,int region){
        ProgressDialog loading=ProgressDialog.show(this,"板一覧","取得しています…",true,true);
        new Thread(()->{try{List<SiteBoardMenuProtocol.Choice> choices=gateway.menu(kind,region);runOnUiThread(()->{boolean show=loading.isShowing();loading.dismiss();if(show&&!isFinishing()&&!isDestroyed())showMenu(choices);});}
            catch(Exception failure){runOnUiThread(()->{boolean show=loading.isShowing();loading.dismiss();if(show&&!isFinishing()&&!isDestroyed())message("板一覧を取得できませんでした。"+failure.getMessage());});}},"Haiagaru-board-menu").start();
    }
    private void showMenu(List<SiteBoardMenuProtocol.Choice> choices){
        LinearLayout content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);EditText query=new EditText(this);query.setHint("板名で検索");query.setSingleLine(true);content.addView(query);
        ListView list=new ListView(this);ArrayAdapter<SiteBoardMenuProtocol.Choice> adapter=new ArrayAdapter<>(this,android.R.layout.simple_list_item_1,new ArrayList<>(choices));list.setAdapter(adapter);content.addView(list,new LinearLayout.LayoutParams(-1,(int)(360*getResources().getDisplayMetrics().density)));
        query.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){}public void onTextChanged(CharSequence s,int start,int before,int count){adapter.getFilter().filter(s);}public void afterTextChanged(android.text.Editable s){}});
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("追加する板を選択（"+choices.size()+"板）").setView(content).setNegativeButton("キャンセル",null).create();
        list.setOnItemClickListener((parent,view,position,id)->{SiteBoardMenuProtocol.Choice choice=adapter.getItem(position);if(choice==null)return;try{gateway.register(choice.url,choice.name);dialog.dismiss();finish();}catch(IOException failure){message(failure.getMessage());}});dialog.show();
    }
    private AlertDialog boardSettings(String key,String thread){
        SiteBoardProtocol.Board board=gateway.boards.get(key);if(board==null)return null;
        LinearLayout content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);int gap=(int)(24*getResources().getDisplayMetrics().density);content.setPadding(gap,0,gap,0);
        TextView address=new TextView(this);address.setText("掲示板のURL\n"+board.url);address.setTextIsSelectable(true);content.addView(address);
        TextView count=new TextView(this);count.setText("板の数\n1");count.setPadding(0,gap,0,gap);content.addView(count);
        Switch use=new Switch(this);use.setText("使用する");use.setChecked(gateway.boardEnabled(key));content.addView(use);
        Button open=new Button(this);open.setText(thread==null?"板を開く":"スレを開く");open.setEnabled(gateway.boardEnabled(key));content.addView(open);
        Button auth=new Button(this);auth.setText("認証");auth.setOnClickListener(v->authenticate(board));content.addView(auth);
        if(board.kind.equals("futaba")){Button password=new Button(this);password.setText("削除キー");password.setOnClickListener(v->password(board));content.addView(password);}
        ScrollView scroll=new ScrollView(this);scroll.addView(content);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(gateway.names.get(key)).setView(scroll).setPositiveButton("閉じる",null).create();
        use.setOnCheckedChangeListener((button,on)->{try{gateway.boardEnabled(key,on);open.setEnabled(gateway.boardEnabled(key));render();}catch(IOException error){use.setOnCheckedChangeListener(null);use.setChecked(gateway.boardEnabled(key));dialog.dismiss();render();message(error.getMessage());}});
        open.setOnClickListener(v->{dialog.dismiss();open(key,thread);});dialog.show();return dialog;
    }
    private void add(){
        LinearLayout form=new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);EditText name=new EditText(this);name.setHint("板の表示名");form.addView(name);
        EditText url=new EditText(this);url.setHint("https://… の板またはスレURL");url.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_URI);form.addView(url);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("追加掲示板を登録").setView(form).setNegativeButton("キャンセル",null).setPositiveButton("登録",null).create();
        dialog.setOnShowListener(v->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(button->{
            try{gateway.register(url.getText().toString(),name.getText().toString());dialog.dismiss();finish();}
            catch(IOException error){url.setError(error.getMessage());}
        }));dialog.show();
    }
    private void open(String key,String thread){try{
        String address=gateway.nativeUrl(key,thread);startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(address)).setClassName(this,thread==null?"jp.syoboi.a2chMate.activity.ThreadListActivity":"jp.syoboi.a2chMate.activity.ResListActivity"));
    }catch(Exception error){message("開けませんでした。"+error.getMessage());}}
    private void password(SiteBoardProtocol.Board board){
        EditText key=new EditText(this);key.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);key.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(12)});
        key.setText(gateway.prefs.getString("password:"+board.url,""));
        new AlertDialog.Builder(this).setTitle("ふたばの削除キー").setMessage("今後この板へ返信するときに送信します。12文字以内で指定してください。").setView(key).setNegativeButton("キャンセル",null)
                .setPositiveButton("保存",(d,w)->gateway.prefs.edit().putString("password:"+board.url,key.getText().toString()).apply()).show();
    }
    private void authenticate(SiteBoardProtocol.Board board){
        authenticate(this,gateway,board.host,board.url);
    }
    private static void authenticate(Activity activity,SiteBoardGateway gateway,String host,String url){
        boolean bakusai="bakusai.com".equals(host);
        WebView web=new WebView(activity);web.getSettings().setJavaScriptEnabled(true);web.getSettings().setDomStorageEnabled(true);web.getSettings().setAllowFileAccess(false);web.getSettings().setAllowContentAccess(false);web.getSettings().setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);CookieManager.getInstance().setAcceptThirdPartyCookies(web,false);
        web.setFocusableInTouchMode(true);
        web.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest request){
            Uri uri=request.getUrl();if(SiteAuthenticationPolicy.allow(host,uri.toString(),request.isForMainFrame()))return false;
            if(!bakusai&&request.isForMainFrame()&&"https".equals(uri.getScheme()))try{activity.startActivity(new Intent(Intent.ACTION_VIEW,uri));}catch(RuntimeException ignored){}return true;
        }});
        LinearLayout content=new LinearLayout(activity);content.setOrientation(LinearLayout.VERTICAL);TextView info=new TextView(activity);info.setText(bakusai
                ?"Zauthの公式ページでメールアドレス・LINE・X（旧Twitter）からログイン方法を選べます。爆サイへ戻ったら「認証情報を利用」を押してください。爆サイのCookieをブロックしている間は、閲覧・返信にログイン状態は反映されません。"
                :"この掲示板の認証を行ってください。「認証情報を利用」を押すと、このサイトのCookieだけを閲覧・返信に利用します。");content.addView(info);
        int webHeight = Math.round(420 * activity.getResources().getDisplayMetrics().density);
        content.addView(web, new LinearLayout.LayoutParams(-1, webHeight, 1f));
        AlertDialog dialog=new AlertDialog.Builder(activity).setTitle(host+"の認証").setView(content).setNegativeButton("閉じる",null).setPositiveButton("認証情報を利用",null).create();
        dialog.setOnDismissListener(d->new Handler(Looper.getMainLooper()).post(web::destroy));dialog.show();
        Window window = dialog.getWindow();
        if (window != null) {
            // AlertDialog cannot see the editable HTML fields inside the WebView.
            window.clearFlags(WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                    | WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        }
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            if(bakusai&&!SiteAuthenticationPolicy.bakusaiReturn(web.getUrl())){
                Toast.makeText(activity,"ログイン後、爆サイへ戻ってから押してください",Toast.LENGTH_SHORT).show();return;
            }
            gateway.prefs.edit().putBoolean("cookies:"+host,true).putString("browserUa",web.getSettings().getUserAgentString()).apply();
            CookieManager.getInstance().flush();dialog.dismiss();
        });
        web.loadUrl(url);
    }
    private void message(String text){new AlertDialog.Builder(this).setMessage(text).setPositiveButton("閉じる",null).show();}
}
