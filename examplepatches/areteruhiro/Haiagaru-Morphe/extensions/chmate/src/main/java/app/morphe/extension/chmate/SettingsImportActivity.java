package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.net.Uri;
import android.widget.Toast;

/** External files are parsed as data only and require explicit confirmation. */
public final class SettingsImportActivity extends HaiagaruComposeActivity {
    private static final String RELOAD_SOUND = "app.morphe.extension.chmate.SELECT_RELOAD_SOUND";
    private static final int OPEN_SOUND = 0x4831;

    static void chooseFile(Activity activity) {
        activity.startActivity(new Intent(activity, SettingsImportActivity.class));
    }

    static void chooseReloadSound(Activity activity) {
        activity.startActivity(new Intent(activity, SettingsImportActivity.class).setAction(RELOAD_SOUND));
    }

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        if (RELOAD_SOUND.equals(getIntent().getAction())) {
            if (state == null) {
                Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                        .setType("audio/*").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
                try {
                    startActivityForResult(pick, OPEN_SOUND);
                } catch (android.content.ActivityNotFoundException missingPicker) {
                    Toast.makeText(this, "ファイル選択画面を開けませんでした", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
            return;
        }
        if (getIntent().getData() != null) {
            if (state == null) SettingsProfiles.load(this, getIntent().getData());
            else finish();
        } else if (state == null) {
            SettingsProfiles.open(this);
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == OPEN_SOUND && RELOAD_SOUND.equals(getIntent().getAction())) {
            if (resultCode == RESULT_OK && data != null) {
                Uri uri = data.getData();
                try {
                    if (uri == null || !"content".equals(uri.getScheme()) || uri.toString().length() > 1024)
                        throw new IllegalArgumentException("Invalid audio file URI");
                    String mime = getContentResolver().getType(uri);
                    if (mime != null && !mime.startsWith("audio/") && !mime.equals("application/octet-stream"))
                        throw new IllegalArgumentException("Invalid audio file type");
                    getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    SettingsProfiles.prefs(this).edit().putString(LegacyAutoReload.SOUND_URI, uri.toString()).apply();
                    Toast.makeText(this, "自動リロードの通知音を変更しました", Toast.LENGTH_SHORT).show();
                } catch (RuntimeException error) {
                    Toast.makeText(this, "この音声ファイルを通知音に設定できませんでした", Toast.LENGTH_SHORT).show();
                }
            }
            finish();
            return;
        }
        if (requestCode != SettingsProfiles.OPEN) return;
        if (resultCode == RESULT_OK && data != null && data.getData() != null)
            SettingsProfiles.load(this, data.getData());
        else finish();
    }
}
