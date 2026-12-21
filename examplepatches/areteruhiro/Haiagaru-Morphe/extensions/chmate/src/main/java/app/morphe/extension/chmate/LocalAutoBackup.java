package app.morphe.extension.chmate;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.widget.*;
import java.io.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.Objects;
import org.json.JSONArray;

/** Foreground-only checks. No alarms, background service or MEGA dependency. */
final class LocalAutoBackup {
    static final String PREFS="haiagaru.local-auto-backup";
    /** Configuration is portable; ownership records and success times are not. */
    static boolean backupSetting(String key){
        return "hours".equals(key)||"keep".equals(key)||"categories".equals(key)
                ||"enabled".equals(key)||"tree".equals(key);
    }
    private static final AtomicBoolean REGISTERED=new AtomicBoolean(), RUNNING=new AtomicBoolean();
    private static long lastAttempt;
    private static SharedPreferences prefs(Context c){return c.getSharedPreferences(PREFS,0);}
    static void initialize(Context c){
        if(!(c instanceof Application)||!REGISTERED.compareAndSet(false,true))return;
        android.os.Handler handler=new android.os.Handler(android.os.Looper.getMainLooper());
        ForegroundBackupChecks checks=new ForegroundBackupChecks(new ForegroundBackupChecks.Queue(){
            public void post(Runnable task,long delay){handler.postDelayed(task,delay);}
            public void remove(Runnable task){handler.removeCallbacks(task);}
        },()->maybeRun(c));
        ((Application)c).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks(){
            public void onActivityStarted(Activity a){checks.started();}
            public void onActivityStopped(Activity a){checks.stopped();}
            public void onActivityCreated(Activity a,Bundle b){}
            public void onActivityResumed(Activity a){}
            public void onActivityPaused(Activity a){}
            public void onActivitySaveInstanceState(Activity a,Bundle b){}
            public void onActivityDestroyed(Activity a){}
        });
    }
    static boolean due(long now,long last,int hours){
        return last<=0||now<last||now-last>=Math.max(1,hours)*3600000L;
    }
    private static void maybeRun(Context c){
        SharedPreferences p=prefs(c);long now=System.currentTimeMillis();
        if(!p.getBoolean("enabled",false)||!folderGranted(c,p.getString("tree",""))
                ||!due(now,p.getLong("last",0),p.getInt("hours",24)))return;
        // Avoid repeated failures while opening settings/pickers or returning from another app.
        long uptime=android.os.SystemClock.elapsedRealtime();
        synchronized(LocalAutoBackup.class){if(lastAttempt!=0&&uptime-lastAttempt<300000)return;lastAttempt=uptime;}
        run(c);
    }
    static void addButton(LinearLayout parent,Activity a){
        Button button=new Button(a);button.setText("ローカル自動バックアップ");
        SettingsSection.searchForm(button, () -> form(a).body, label -> show(a,label));
        button.setOnClickListener(v->show(a));parent.addView(button);
    }
    private static final class Form {
        final LinearLayout body;
        final Switch enabled;
        final TextView destination, status;
        final boolean[] savingToggle;
        Form(LinearLayout body, Switch enabled, TextView destination, TextView status, boolean[] savingToggle) {
            this.body=body;this.enabled=enabled;this.destination=destination;this.status=status;this.savingToggle=savingToggle;
        }
    }
    private static Form form(Activity a){
        SharedPreferences p=prefs(a);
        LinearLayout body=new LinearLayout(a);body.setOrientation(1);
        int pad=(int)(16*a.getResources().getDisplayMetrics().density);body.setPadding(pad,pad,pad,pad);
        TextView note=new TextView(a);note.setText("アプリを開いている間に、指定間隔で選択フォルダへ保存します。Cookie・認証情報を含める場合は保存先の管理に注意してください。");body.addView(note);
        Button help=new Button(a);help.setText("詳しい使い方（GitHub）");help.setOnClickListener(v->a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/areteruhiro/Haiagaru-Morphe/blob/dev/docs/local-auto-backup.md"))));body.addView(help);
        Switch enabled=new Switch(a);enabled.setText("ローカル自動バックアップを有効にする");enabled.setChecked(p.getBoolean("enabled",false));body.addView(enabled);
        TextView destination=new TextView(a);destination.setText(destinationLabel(a));body.addView(destination);
        Button folder=new Button(a);folder.setText("保存先フォルダを選ぶ・変更する");folder.setOnClickListener(v->{
            a.startActivity(new Intent(a,HaiagaruLocalBackupActivity.class).putExtra(HaiagaruLocalBackupActivity.EXTRA_MODE,HaiagaruLocalBackupActivity.MODE_FOLDER));
        });body.addView(folder);
        Button otherLocation=new Button(a);otherLocation.setText("別の保存場所から選ぶ（前の保存先を指定しない）");
        otherLocation.setOnClickListener(v->a.startActivity(new Intent(a,HaiagaruLocalBackupActivity.class)
                .putExtra(HaiagaruLocalBackupActivity.EXTRA_MODE,HaiagaruLocalBackupActivity.MODE_FOLDER)
                .putExtra(HaiagaruLocalBackupActivity.EXTRA_CHOOSE_OTHER_LOCATION,true)));body.addView(otherLocation);
        TextView folderHelp=new TextView(a);folderHelp.setText("保存先は固定ではありません。フォルダ選択画面で任意の場所へ移動し「このフォルダを使用」で確定してください。内部ストレージの直下はprimary:という識別子です。直下やDownload自体を選べない場合は、その中に任意の専用フォルダを作成して選んでください。キャンセルした場合は現在の保存先を維持します。");body.addView(folderHelp);
        final boolean[] savingToggle={false};
        enabled.setOnCheckedChangeListener((v,on)->{
            if(savingToggle[0])return;
            if(on&&!folderGranted(a,p.getString("tree",""))){enabled.setChecked(false);Toast.makeText(a,"先に保存先フォルダを選び直してアクセスを許可してください",Toast.LENGTH_LONG).show();return;}
            // The app may be replaced immediately after leaving this screen.
            // Do not show a saved toggle before its durable write has completed.
            if(!p.edit().putBoolean("enabled",on).commit()){
                savingToggle[0]=true;
                p.edit().putBoolean("enabled",!on).commit();
                enabled.setChecked(!on);
                savingToggle[0]=false;
                Toast.makeText(a,"自動バックアップの設定を保存できませんでした",Toast.LENGTH_LONG).show();
            }
        });
        EditText hours=number(body,a,"実行間隔（時間、1〜8760）",p.getInt("hours",24));
        EditText keep=number(body,a,"保持件数（1〜100）",p.getInt("keep",3));
        LiveSettings live=new LiveSettings(p,()->{});live.number(hours,"hours",1,8760);live.number(keep,"keep",1,100);
        TextView retention=new TextView(a);retention.setText("保持件数は、新しいバックアップの保存成功後に適用します。このアプリが同じ保存先へ作成して管理しているZIPだけが対象です。手動保存・別アプリ・管理記録のないZIPは数に含めず削除しません。古いZIPを削除できなかった場合は、結果欄に警告を表示します。");body.addView(retention);
        int flags=p.getInt("categories",HaiagaruSyncSnapshot.DEFAULT);
        for(int i=0;i<HaiagaruMegaSync.CATEGORY_BITS.length;i++){
            int bit=HaiagaruMegaSync.CATEGORY_BITS[i];CheckBox check=new CheckBox(a);
            check.setText(HaiagaruMegaSync.CATEGORY_NAMES[i]);check.setChecked((flags&bit)!=0);body.addView(check);
            check.setOnCheckedChangeListener((v,on)->{int old=p.getInt("categories",HaiagaruSyncSnapshot.DEFAULT);p.edit().putInt("categories",on?old|bit:old&~bit).apply();});
        }
        TextView status=new TextView(a);long last=p.getLong("last",0);
        status.setText("前回成功："+(last==0?"未実行":BackupTime.display(last))+"\n"+p.getString("status",""));body.addView(status);
        Button now=new Button(a);now.setText("今すぐバックアップ");now.setOnClickListener(v->run(a.getApplicationContext()));body.addView(now);
        return new Form(body,enabled,destination,status,savingToggle);
    }
    static void show(Activity a){show(a,"");}
    static void show(Activity a,String highlight){
        SharedPreferences p=prefs(a);
        Form form=form(a);
        ScrollView scroll=new ScrollView(a);scroll.addView(form.body);
        HaiagaruDialog dialog=new HaiagaruDialog.Builder(a).setTitle("ローカル自動バックアップ")
                .setSettingHighlight(highlight).setView(scroll).setNegativeButton("戻る",null).create();
        Runnable refresh=()->{
            if(a.isFinishing()||a.isDestroyed())return;
            form.destination.setText(destinationLabel(a));
            form.savingToggle[0]=true;form.enabled.setChecked(p.getBoolean("enabled",false));form.savingToggle[0]=false;
            long latest=p.getLong("last",0);
            form.status.setText("前回成功："+(latest==0?"未実行":BackupTime.display(latest))+"\n"+p.getString("status",""));
            dialog.refresh();
        };
        SharedPreferences.OnSharedPreferenceChangeListener listener=(changed,key)->{
            if(key==null||key.equals("enabled")||key.equals("tree")||key.equals("last")||key.equals("status"))a.runOnUiThread(refresh);
        };
        dialog.setOnShowListener(d->{p.registerOnSharedPreferenceChangeListener(listener);refresh.run();});
        dialog.setOnDismissListener(d->p.unregisterOnSharedPreferenceChangeListener(listener));
        dialog.show();
    }
    private static EditText number(LinearLayout body,Activity a,String label,int value){
        TextView text=new TextView(a);text.setText(label);body.addView(text);
        EditText input=new EditText(a);input.setInputType(2);input.setText(Integer.toString(value));body.addView(input);return input;
    }
    static String folderLabel(String value){
        if(value==null||value.isEmpty())return "未選択";
        try{
            Uri tree=Uri.parse(value);
            // getTreeDocumentId already decodes UTF-8 once; do not URL-decode it a second time.
            String id=DocumentsContract.getTreeDocumentId(tree);
            if("com.android.externalstorage.documents".equals(tree.getAuthority())){
                if(id.equals("primary:"))return "内部ストレージ（直下）";
                if(id.startsWith("primary:"))return "内部ストレージ/"+id.substring("primary:".length());
                return id.replaceFirst(":","/");
            }
            return id;
        }catch(Exception ignored){return Uri.decode(value);}
    }
    static boolean folderGranted(Context context,String value){
        if(value==null||value.isEmpty())return false;
        try{
            Uri target=Uri.parse(value);
            for(android.content.UriPermission grant:context.getContentResolver().getPersistedUriPermissions()){
                Uri uri=grant.getUri();
                if(grant.isReadPermission()&&grant.isWritePermission()
                        &&Objects.equals(target.getAuthority(),uri.getAuthority())
                        &&DocumentsContract.getTreeDocumentId(target).equals(DocumentsContract.getTreeDocumentId(uri)))return true;
            }
        }catch(RuntimeException ignored){}
        return false;
    }
    static String destinationLabel(Context context){
        String tree=prefs(context).getString("tree","");
        return "保存先："+folderLabel(tree)+(tree.isEmpty()||folderGranted(context,tree)?"":"\n保存先フォルダを選び直してください（アクセス許可待ち）");
    }
    static Uri folderHint(Context context){
        try{
            Uri tree=Uri.parse(prefs(context).getString("tree",""));
            if(!DocumentsContract.isTreeUri(tree)||!folderGranted(context,tree.toString()))return null;
            return DocumentsContract.buildDocumentUriUsingTree(tree,DocumentsContract.getTreeDocumentId(tree));
        }catch(RuntimeException ignored){return null;}
    }
    static synchronized void setFolder(Context c,Uri tree)throws IOException{
        if(tree==null)throw new IOException("保存先フォルダが選択されていません");
        SharedPreferences p=prefs(c);String selected=tree.toString();
        String previous=p.getString("tree","");
        if(selected.equals(previous))return;
        // Providers can return a differently encoded URI for the same tree.
        // Reselecting it must not orphan the tracked backups and restart retention.
        if(!previous.isEmpty())try{
            Uri old=Uri.parse(previous);
            if(tree.getAuthority()!=null&&tree.getAuthority().equals(old.getAuthority())
                    &&DocumentsContract.getTreeDocumentId(tree).equals(DocumentsContract.getTreeDocumentId(old))){
                if(!p.edit().putString("tree",selected).commit())throw new IOException("保存先の設定を保存できませんでした");
                return;
            }
        }catch(IllegalArgumentException invalidPrevious){ /* Different/invalid old destination; keep its files untouched. */ }
        // Keep the old folder's tracked files untouched; never prune across a folder change.
        if(!p.edit().putString("tree",selected).remove("files").remove("last").remove("status").commit())
            throw new IOException("保存先の設定を保存できませんでした");
    }
    private static void run(Context c){
        if(!RUNNING.compareAndSet(false,true))return;
        new Thread(()->{
            File snapshot=null;Uri created=null;boolean complete=false;
            SharedPreferences p=prefs(c);
            BackupProgress notification=new BackupProgress(c,"ローカル自動バックアップ");
            p.edit().putString("status","バックアップを作成しています…").apply();
            try{
                String destination=p.getString("tree","");if(!folderGranted(c,destination))throw new IOException("保存先フォルダを選び直してアクセスを許可してください");
                int flags=p.getInt("categories",HaiagaruSyncSnapshot.DEFAULT)&HaiagaruSyncSnapshot.ALL;
                if(flags==0)throw new IOException("バックアップする項目を選んでください");
                Uri tree=Uri.parse(destination);
                snapshot=HaiagaruBackupArchive.capture(c,flags);
                Uri parent=DocumentsContract.buildDocumentUriUsingTree(tree,DocumentsContract.getTreeDocumentId(tree));
                created=DocumentsContract.createDocument(c.getContentResolver(),parent,"application/zip",
                        "haiagaru-auto-"+android.os.Build.MODEL.replaceAll("[^A-Za-z0-9_-]","_")+"-"+BackupTime.filename(System.currentTimeMillis())+".zip");
                if(created==null)throw new IOException("保存ファイルを作成できません");
                p.edit().putString("status","バックアップを保存しています…").apply();
                notification.update("バックアップを保存しています…",false);
                BackupDocuments.save(c,snapshot,created,()->{
                    notification.update("保存したバックアップを確認しています…",false);
                    p.edit().putString("status","保存したバックアップを確認しています…").apply();
                });
                complete=true;
                synchronized(LocalAutoBackup.class){
                    if(!destination.equals(p.getString("tree",""))){notification.update("変更前の保存先へバックアップしました",true);return;}
                    JSONArray files=new JSONArray(p.getString("files","[]"));files.put(created.toString());
                    // Persist ownership before pruning so a failed deletion can be retried safely.
                    if(!p.edit().putString("files",files.toString()).putLong("last",System.currentTimeMillis()).putString("status","バックアップ成功").commit())
                        throw new IOException("バックアップは保存されましたが管理記録を保存できません（古いファイルは削除しません）");
                    java.util.List<String> tracked=new java.util.ArrayList<>();
                    LocalBackupDocuments documents=new LocalBackupDocuments(c,tree);
                    // Equivalent plain/tree URIs must count as one file, or pruning an
                    // old alias could delete the newest protected alias of the same ZIP.
                    for(int i=0;i<files.length();i++)tracked.add(documents.canonical(files.getString(i)));
                    LocalBackupRetention.Result result=LocalBackupRetention.prune(tracked,p.getInt("keep",3),documents);
                    String status="バックアップ成功（管理中 "+result.retained.size()+"件）";
                    if(result.unresolved>0)status+="\n注意：古いバックアップの確認・削除に失敗しました（"+result.unresolved+"件）。保持件数を超える場合があります。保存先のアクセス権を確認してください。";
                    if(!p.edit().putString("files",new JSONArray(result.retained).toString()).putString("status",status).commit())
                        throw new IOException("バックアップは保存されましたが整理結果を記録できませんでした");
                    notification.update(result.unresolved>0?"保存完了。古いバックアップの整理に注意があります":"バックアップが完了しました",true);
                }
            }catch(Exception error){notification.update("バックアップに失敗しました。アプリで詳細を確認してください",true);p.edit().putString("status","バックアップ失敗："+error.getMessage()).apply();android.util.Log.w("Haiagaru","Local auto backup failed",error);}
            finally{
                if(snapshot!=null)snapshot.delete();
                if(!complete&&created!=null)try{DocumentsContract.deleteDocument(c.getContentResolver(),created);}catch(Exception ignored){}
                RUNNING.set(false);
            }
        },"Haiagaru-local-auto-backup").start();
    }
}
