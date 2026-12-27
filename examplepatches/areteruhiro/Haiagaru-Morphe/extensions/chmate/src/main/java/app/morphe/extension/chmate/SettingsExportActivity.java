package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import java.io.IOException;
import java.io.OutputStream;

/** Save the same settings snapshot through the Android document picker. */
public final class SettingsExportActivity extends Activity {
    private static final int CREATE_DOCUMENT=1;
    private byte[] snapshot;
    private boolean writing;

    static void chooseFile(Activity activity) {
        activity.startActivity(new Intent(activity,SettingsExportActivity.class));
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if(state!=null&&state.getBoolean("writing")){finish();return;}
        try {
            snapshot=SettingsProfiles.exportBytes(this);
            if(state==null) {
                Intent picker=new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                        .setType(SettingsProfiles.MIME_TYPE).putExtra(Intent.EXTRA_TITLE,SettingsProfiles.FILE_NAME);
                startActivityForResult(picker,CREATE_DOCUMENT);
            }
        } catch(Exception error) {
            Toast.makeText(getApplicationContext(),"設定ファイルを作成できませんでした",Toast.LENGTH_LONG).show();
            finish();
        }
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putBoolean("writing",writing);
        super.onSaveInstanceState(state);
    }

    @Override protected void onActivityResult(int request,int result,Intent data) {
        super.onActivityResult(request,result,data);
        if(request!=CREATE_DOCUMENT)return;
        Uri uri=data==null?null:data.getData();
        if(result!=RESULT_OK||uri==null){finish();return;}
        writing=true;
        Context app=getApplicationContext();
        byte[] bytes=snapshot;
        new Thread(()->{
            boolean saved=false;
            try { writeDocument(app,uri,bytes);saved=true; }
            catch(Exception error) { android.util.Log.w("Haiagaru","Settings document export failed",error); }
            final boolean success=saved;
            runOnUiThread(()->{
                Toast.makeText(app,success?"設定ファイルを保存しました":"設定ファイルを保存できませんでした",Toast.LENGTH_LONG).show();
                if(!isDestroyed())finish();
            });
        },"Haiagaru-settings-export").start();
    }

    static void writeDocument(Context context,Uri uri,byte[] bytes)throws IOException {
        if(uri==null||!"content".equals(uri.getScheme())||bytes==null)throw new IOException("保存先が無効です");
        try(OutputStream out=context.getContentResolver().openOutputStream(uri,"w")) {
            if(out==null)throw new IOException("保存先を開けません");
            out.write(bytes);
            out.flush();
        }
    }
}
