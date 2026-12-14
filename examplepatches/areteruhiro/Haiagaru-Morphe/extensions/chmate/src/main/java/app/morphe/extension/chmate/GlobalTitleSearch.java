package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.*;
import android.text.Html;
import android.widget.*;
import java.io.*;
import java.net.*;
import java.nio.*;
import java.nio.charset.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/** Supplements the native HOME all-board title search, only after an explicit query. */
public final class GlobalTitleSearch {
    static final String KEY="globalTitleSearchExternalBoards",BOARDS="globalTitleSearchBoards",MODE="globalTitleSearchMode";
    private static final String PREFS="io.github.areteruhiro.chmate.haiagaru.ui-config";
    private static final Map<Object,Job> QUERIES=Collections.synchronizedMap(new WeakHashMap<>());
    private static final AtomicReference<Job> ACTIVE=new AtomicReference<>();
    private static final LinkedHashMap<String,Cached> CACHE=new LinkedHashMap<>(16,.75f,true);
    private static int cachedCharacters;
    private static final class Cached{final String text;final long until;Cached(String t){text=t;until=SystemClock.elapsedRealtime()+180000;}}
    static final class Board{final String url,title;Board(String u,String t){url=u;title=t==null||t.isBlank()?u:t;}}
    static final class Job{
        final String query;final AtomicBoolean canceled=new AtomicBoolean();
        final Set<HttpURLConnection> connections=ConcurrentHashMap.newKeySet();
        ExecutorService executor;
        boolean silent,incomplete; Progress progress;
        final boolean fast;
        final GlobalTitleSearchRules.Query matcher;
        Job(String q){this(q,false);}
        Job(String q,boolean fast){query=q;this.fast=fast;matcher=new GlobalTitleSearchRules.Query(q);}
        void cancel(){
            canceled.set(true);ExecutorService e=executor;if(e!=null)e.shutdownNow();
            Runnable close=()->{for(HttpURLConnection c:connections)c.disconnect();};
            if(Looper.myLooper()==Looper.getMainLooper()&&!connections.isEmpty()){Thread t=new Thread(close,"Haiagaru-search-cancel");t.setDaemon(true);t.start();}else close.run();
        }
        boolean stopped(){return canceled.get()||Thread.currentThread().isInterrupted();}
    }
    public static void addSettings(LinearLayout root,Activity activity){
        GlobalSearchHome.settings(root,activity);
        SharedPreferences prefs=activity.getSharedPreferences(PREFS,0);
        LiveSettings.Toggle toggle=new LiveSettings.Toggle(activity);toggle.setText("全板検索に登録済みの外部板・bbspinkも含める");toggle.setChecked(prefs.getBoolean(KEY,false));root.addView(toggle);
        TextView help=new TextView(activity);help.setText("HOMEの「全板から検索」に、有効な外部板とbbspinkを含めます。\n\n高速：取得済みの一覧を端末内で検索します。検索中の追加通信はありません。\n最新：未取得の板や新しいスレを含めるため、対象板の一覧を取得して検索します（2並列・最大30秒）。取得できた結果だけを表示します。\n\n本文はスレを開いたときに取得します。");help.setTextSize(13);help.setSingleLine(false);help.setMaxLines(Integer.MAX_VALUE);help.setHorizontallyScrolling(false);help.setEllipsize(null);help.setIncludeFontPadding(true);help.setPadding(0,8,0,8);root.addView(help,new LinearLayout.LayoutParams(-1,-2));
        Spinner mode=new Spinner(activity);mode.setAdapter(new ArrayAdapter<>(activity,android.R.layout.simple_spinner_dropdown_item,new String[]{"高速：保存済みのスレ一覧から検索","最新：対象板のスレ一覧を取得して検索"}));
        mode.setSelection(prefs.getInt(MODE,1)==1?1:0);root.addView(mode);
        mode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> parent){}public void onItemSelected(AdapterView<?> parent,android.view.View view,int position,long id){if(prefs.getInt(MODE,1)!=position){prefs.edit().putInt(MODE,position).apply();Job job=ACTIVE.getAndSet(null);if(job!=null)job.cancel();}}});
        Button choose=new Button(activity);choose.setText("検索対象の外部板を選ぶ");choose.setOnClickListener(v->GlobalTitleSearchBoards.show(activity));root.addView(choose);
        toggle.setOnCheckedChangeListener((button,on)->{SharedPreferences.Editor edit=prefs.edit().putBoolean(KEY,on);if(on&&!prefs.contains(MODE))edit.putInt(MODE,1);edit.apply();if(!on){Job job=ACTIVE.getAndSet(null);if(job!=null)job.cancel();}});
    }
    private static boolean enabled(Context c){return c!=null&&c.getSharedPreferences(PREFS,0).getBoolean(KEY,false);}
    public static void capture(Object provider,String query){
        Context context=Haiagaru.applicationContextForExtension();
        if(!enabled(context)||query==null||query.trim().isEmpty()||query.length()>512)return;
        Job job=new Job(query,context.getSharedPreferences(PREFS,0).getInt(MODE,1)!=1);Job old=ACTIVE.getAndSet(job);if(old!=null)old.cancel();QUERIES.put(provider,job);
    }
    /** Called on the native network worker, before its original TSV parser. */
    public static String extend(Object provider,String original){
        Job job=QUERIES.remove(provider);if(GlobalSearchHome.viewing(provider)){if(job!=null)job.cancel();return original;}Context context=Haiagaru.applicationContextForExtension();
        if(job==null)return original;
        if(job.stopped()||!enabled(context)||Looper.myLooper()==Looper.getMainLooper()){job.cancel();ACTIVE.compareAndSet(job,null);return original;}
        try{return extend(context,job,original);}
        catch(Exception error){android.util.Log.w("HaiagaruSearch","External board search unavailable",error);return original;}
        finally{job.cancel();ACTIVE.compareAndSet(job,null);}
    }
    static ArrayList<Board> candidates(Context context)throws Exception{
        LinkedHashMap<String,Board> result=new LinkedHashMap<>();
        SiteBoardGateway gateway=SiteBoardGateway.get(context);
        try(SQLiteDatabase db=SQLiteDatabase.openDatabase(context.getDatabasePath("roidon.sqlite").getPath(),null,SQLiteDatabase.OPEN_READONLY);
            Cursor rows=db.rawQuery("SELECT name,server,is_external,title FROM boards ORDER BY title",null)){
            while(rows.moveToNext()){
                try{
                    String server=rows.getString(1);
                    if(server==null)continue;String kind=SiteBoardVisibility.kind(server);
                    if(TanukiProtocol.boardForHost(server)!=null)kind=TanukiProtocol.KIND;
                    if(kind!=null&&(!gateway.enabled()||!gateway.siteEnabled(kind)))continue;
                    String name=URLDecoder.decode(rows.getString(0),"UTF-8"),path=name.contains("/")?name.substring(name.indexOf('/')+1):name;
                    BoardAddress board=BoardAddress.parse(server.startsWith("127.0.0.1:")&&path.matches(SiteBoardGateway.KEY_PATTERN)?gateway.registrationUrl(path):"https://"+server+"/"+path+"/");
                    if(!SiteBoardVisibility.visible(gateway,board.server,board.path))continue;
                    if(BoardAddress.externalRegistration(rows.getInt(2),board.url)||GlobalTitleSearchRules.pink(board.url))result.put(board.key(),new Board(board.url,rows.getString(3)));
                }catch(IllegalArgumentException ignored){}
            }
        }
        ArrayList<String> managed = new ArrayList<>(gateway.boards.keySet());
        Collections.sort(managed);
        for (String alias : managed) {
            SiteBoardProtocol.Board source = gateway.boards.get(alias);
            if (source == null) continue;
            // A native database row can still have the public URL. For managed
            // boards use the gateway's current settings and subject.txt adapter.
            result.remove(BoardAddress.parse(source.url).key());
            if (!gateway.boardEnabled(alias)) continue;
            BoardAddress local = BoardAddress.parse(gateway.registrationUrl(alias));
            result.putIfAbsent(local.key(), new Board(local.url, gateway.names.get(alias)));
        }
        return new ArrayList<>(result.values());
    }
    static Set<String> selected(SharedPreferences prefs){
        String value=prefs.getString(BOARDS,"");if(value.isEmpty())return null;
        Set<String> result=new LinkedHashSet<>();try{org.json.JSONArray list=new org.json.JSONArray(value);for(int i=0;i<list.length();i++)result.add(BoardAddress.parse(list.getString(i)).url);}catch(Exception invalid){result.clear();}
        return result;
    }
    static boolean validSelection(String value){
        if(value.isEmpty())return true;if(value.length()>128*1024)return false;
        try{org.json.JSONArray list=new org.json.JSONArray(value);if(list.length()>2000)return false;for(int i=0;i<list.length();i++)BoardAddress.parse(list.getString(i));return true;}catch(Exception invalid){return false;}
    }
    private static ArrayList<Board> boards(Context context)throws Exception{
        if(!enabled(context))return new ArrayList<>();
        ArrayList<Board> result=candidates(context);Set<String> selected=selected(context.getSharedPreferences(PREFS,0));
        if(selected!=null){Set<String> identities=new HashSet<>();for(String url:selected)identities.add(identity(context,url));result.removeIf(board->!identities.contains(identity(context,board.url)));}return result;
    }
    private static String extend(Context context,Job job,String original)throws Exception{
        ArrayList<Board> boards=boards(context);if(boards.isEmpty())return original;
        if(job.fast)return cached(context,job,original,boards);
        job.executor=Executors.newFixedThreadPool(2,r->{Thread t=new Thread(r,"Haiagaru-title-search");t.setDaemon(true);return t;});
        CompletionService<String> finished=new ExecutorCompletionService<>(job.executor);
        int submitted=0;while(submitted<Math.min(2,boards.size()))submit(finished,context,job,boards.get(submitted++));
        String base=original==null?"":original;StringBuilder output=new StringBuilder(base);
        if(output.length()>0&&output.charAt(output.length()-1)!='\n')output.append('\n');
        Set<String> urls=new HashSet<>();GlobalTitleSearchRules.existing(base,urls);
        long deadline=SystemClock.elapsedRealtime()+30000;int complete=0,failed=0;
        while(complete<boards.size()&&!job.stopped()){
            long left=deadline-SystemClock.elapsedRealtime();if(left<=0)break;
            Future<String> future=finished.poll(Math.min(left,250),TimeUnit.MILLISECONDS);if(future==null)continue;complete++;
            try{
                String extra=future.get();for(String line:extra.split("\n")){
                    String[] parts=line.split("\t",-1);if(parts.length==3&&urls.add(GlobalTitleSearchRules.key(parts[2])))output.append(line).append('\n');
                    if(urls.size()>=5000||output.length()>=2*1024*1024)break;
                }
            }catch(ExecutionException|CancellationException error){failed++;}
            if(urls.size()>=5000||output.length()>=2*1024*1024)break;
            if(job.progress!=null&&!job.stopped())job.progress.update(output.toString(),"取得中 "+complete+"/"+boards.size()+"板");
            if(submitted<boards.size())submit(finished,context,job,boards.get(submitted++));
        }
        if(failed>0||complete<boards.size())job.incomplete=true;
        if(!job.silent&&!job.stopped()&&(failed>0||complete<boards.size())){
            String message="外部板検索："+(complete-failed)+"/"+boards.size()+"板を取得。取得できた結果を表示します";
            new Handler(Looper.getMainLooper()).post(()->{if(ACTIVE.get()==null||ACTIVE.get()==job)Toast.makeText(context,message,Toast.LENGTH_LONG).show();});
        }
        return job.stopped()?original:output.toString();
    }
    private static void submit(CompletionService<String> finished,Context context,Job job,Board board){
        finished.submit(()->{if(job.stopped())throw new CancellationException();String subject=fetch(context,job,board.url);StringBuilder extra=new StringBuilder();
            GlobalTitleSearchRules.append(extra,subject,board.url,job.matcher,new HashSet<>(),text->Html.fromHtml(text).toString());return extra.toString();});
    }
    static String identity(Context context,String board){
        try{URI uri=URI.create(board);String path=uri.getPath().replaceAll("^/|/$","");if("127.0.0.1".equals(uri.getHost())){SiteBoardProtocol.Board source=SiteBoardGateway.get(context).boards.get(path);if(source!=null)return source.url;}}catch(Exception ignored){}
        return board;
    }
    static void rememberSubject(Context context,String board,String text){
        String id=identity(context,board);
        synchronized(CACHE){Cached previous=CACHE.remove(id);if(previous!=null)cachedCharacters-=previous.text.length();CACHE.put(id,new Cached(text));cachedCharacters+=text.length();
            while(cachedCharacters>4*1024*1024||CACHE.size()>128){Iterator<Cached> values=CACHE.values().iterator();Cached first=values.next();cachedCharacters-=first.text.length();values.remove();}}
        GlobalTitleSearchCache.remember(context,id,text);
    }
    private static String cached(Context context,Job job,String original,List<Board> boards)throws Exception{
        String base=original==null?"":original;StringBuilder out=new StringBuilder(base);if(out.length()>0&&out.charAt(out.length()-1)!='\n')out.append('\n');
        Set<String> urls=new HashSet<>(),seen=new HashSet<>();GlobalTitleSearchRules.existing(base,urls);
        Map<String,Board> wanted=new LinkedHashMap<>();for(Board board:boards)wanted.put(identity(context,board.url),board);
        long deadline=SystemClock.elapsedRealtime()+8000;Map<String,Cached> memory;synchronized(CACHE){memory=new LinkedHashMap<>(CACHE);}
        for(Map.Entry<String,Cached> entry:memory.entrySet()){
            Board board=wanted.get(entry.getKey());if(board==null)continue;if(job.stopped()||SystemClock.elapsedRealtime()>=deadline||urls.size()>=5000||out.length()>=2*1024*1024)break;
            GlobalTitleSearchRules.append(out,entry.getValue().text,board.url,job.matcher,urls,t->Html.fromHtml(t).toString());seen.add(entry.getKey());
        }
        Set<String> diskWanted=new HashSet<>(wanted.keySet());diskWanted.removeAll(seen);
        GlobalTitleSearchCache.read(context,diskWanted,(id,text,updated)->{
            if(job.stopped()||SystemClock.elapsedRealtime()>=deadline||urls.size()>=5000||out.length()>=2*1024*1024)return false;
            if(seen.add(id))GlobalTitleSearchRules.append(out,text,wanted.get(id).url,job.matcher,urls,t->Html.fromHtml(t).toString());return true;
        });
        if(!job.silent&&!job.stopped()){String message="外部板（高速）：保存済み "+seen.size()+"/"+boards.size()+"板を検索。最新情報は最新モードで取得できます";
            new Handler(Looper.getMainLooper()).post(()->{if(ACTIVE.get()==null||ACTIVE.get()==job)Toast.makeText(context,message,Toast.LENGTH_LONG).show();});}
        return job.stopped()?original:out.toString();
    }
    private static String fetch(Context context,Job job,String board)throws Exception{
        HttpURLConnection connection=(HttpURLConnection)new URL(board+"subject.txt").openConnection();
        connection.setConnectTimeout(5000);connection.setReadTimeout(5000);connection.setInstanceFollowRedirects(true);
        job.connections.add(connection);
        try{
            if(job.stopped())throw new CancellationException();int status=connection.getResponseCode();if(status!=200)throw new IOException("HTTP "+status);
            ByteArrayOutputStream bytes=new ByteArrayOutputStream();
            try(InputStream input=connection.getInputStream()){
                byte[] buffer=new byte[8192];int count;while((count=input.read(buffer))!=-1){if(job.stopped())throw new CancellationException();if(bytes.size()+count>2*1024*1024)throw new IOException("Subject too large");bytes.write(buffer,0,count);}
            }
            byte[] raw=bytes.toByteArray();String type=connection.getContentType(),text;
            java.util.regex.Matcher charset=java.util.regex.Pattern.compile("charset\\s*=\\s*[\"']?([^;\\s\"']+)",java.util.regex.Pattern.CASE_INSENSITIVE).matcher(type==null?"":type);
            if(charset.find())text=new String(raw,Charset.forName(charset.group(1)));
            else try{text=StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(raw)).toString();}
            catch(CharacterCodingException legacy){text=new String(raw,Charset.forName("MS932"));}
            if(!text.isBlank()&&!text.matches("(?s).*\\d{9,12}\\.(?:dat<>|cgi,).*"))throw new IOException("Invalid subject response");
            rememberSubject(context,board,text);
            return text;
        }finally{job.connections.remove(connection);connection.disconnect();}
    }
    interface Progress {void update(String text,String status);}
    static void background(Context context,GlobalTitleSearchService.Job state,Progress progress)throws Exception{
        Job request=state.request;request.silent=true;request.progress=progress;
        Thread primary=new Thread(()->{
            HttpURLConnection connection=null;
            try{
                connection=(HttpURLConnection)new URL("https://ff5ch.syoboi.jp/?alt=tsv&q="+URLEncoder.encode(state.query,"UTF-8")).openConnection();
                request.connections.add(connection);connection.setConnectTimeout(5000);connection.setReadTimeout(5000);
                if(request.stopped())return;
                if(connection.getResponseCode()!=200)throw new IOException("HTTP "+connection.getResponseCode());
                ByteArrayOutputStream out=new ByteArrayOutputStream();
                try(InputStream in=connection.getInputStream()){
                    byte[] bytes=new byte[8192];int n;
                    long deadline=SystemClock.elapsedRealtime()+12000;
                    while((n=in.read(bytes))!=-1){
                        if(request.stopped())return;
                        if(out.size()+n>GlobalSearchResults.MAX_BYTES||SystemClock.elapsedRealtime()>deadline)throw new IOException("検索応答の上限");
                        out.write(bytes,0,n);
                    }
                }
                String response=out.toString("UTF-8");
                if(!response.startsWith("ff2ch"+Character.toString(9))&&GlobalSearchResults.count(GlobalSearchResults.merge("",response))==0)throw new IOException("検索応答の形式が不正です");
                if(!request.stopped())progress.update(response,"標準の全板検索を取得");
            }catch(Exception error){if(!request.stopped())state.failed=true;}
            finally{if(connection!=null){request.connections.remove(connection);connection.disconnect();}}
        },"Haiagaru-global-provider");
        primary.setDaemon(true);primary.start();
        try{
            if(enabled(context)){
                ArrayList<Board> boards=boards(context);
                Job fast=new Job(state.query,true);fast.silent=true;
                try{String initial=cached(context,fast,"",boards);if(!request.stopped())progress.update(initial,"取得済みの外部板を検索・最新を取得中");}finally{fast.cancel();}
                if(!request.stopped()&&context.getSharedPreferences(PREFS,0).getInt(MODE,0)==1){
                    String result=extend(context,request,"");if(request.incomplete)state.failed=true;
                    if(!request.stopped())progress.update(result,"外部板の検索を取得");
                }
            }
        }catch(Exception unavailable){state.failed=true;}
        finally{
            primary.join(14000);
            if(primary.isAlive()){request.cancel();state.failed=true;throw new IOException("標準検索が時間内に完了しませんでした");}
        }
    }
    private GlobalTitleSearch(){}
}
