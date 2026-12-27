"""Patch the exact dev.5 backup implementation, preserving the v1 file schema."""
import hashlib
from pathlib import Path
import re
import sys

PINS = {
    "BackupExport262$5": "8c0ed1cb26b2c7725ce9cfe9a9b62b528a113d740513e11dda2efd31ac5e427c",
    "BackupExport262": "a5042014a71464403dee4c489199e3b051f041225198c0faad0e7256ee8e5926",
    "PlaylistBackup213": "0eb925d847466b77a14b6f7f318ffcbe1c28c02ff79ea90fa799fd186f7221ec",
    "SettingsBackup$Picker": "a9afbcd4dde22cb119a8e04e1b74f8610e5c06d331b0c71911e01b05f4e6dbd4",
}

class Source:
    def __init__(self,root,name):
        self.path=Path(root)/"e/e/a"/(name+".smali")
        self.text=self.path.read_text(encoding="utf8")
        if hashlib.sha256(self.text.encode()).hexdigest()!=PINS[name]:
            raise ValueError("unreviewed input "+name)
    def one(self,old,new,n=1):
        if self.text.count(old)!=n:raise ValueError("nonunique "+old)
        self.text=self.text.replace(old,new)
    def method(self,sig,body):
        m=re.search(r"(?m)^\.method "+re.escape(sig)+r"\n.*?^\.end method\n",self.text,re.S|re.M)
        if not m:raise ValueError("missing method "+sig)
        self.one(m.group(),body)
    def between(self,start,end,replacement):
        a=self.text.index(start);b=self.text.index(end,a)
        self.one(self.text[a:b],replacement)
    def save(self):self.path.write_text(self.text,encoding="utf8")

def quotes(text):
    # Smali literal encoding; retain all translations as UTF-8/ASCII escapes.
    return '"'+text.encode("unicode_escape").decode("ascii").replace('"','\\"')+'"'

def apply(root):
    p=Source(root,"PlaylistBackup213")
    # LocalPlaylists$Page.load uses exactly 0..14; old export checked 0..3.
    p.one('    const/4 v3, 0x3\n\n    if-gt v2, v3, :cond_b7',
          '    const/16 v3, 0xe\n\n    if-gt v2, v3, :cond_b7')
    # Empty suffix is the first-party unfiled playlist key. Do not broaden other names.
    p.one('nicoid_local_playlist_sort_[0-9a-fA-F-]{36}', 'nicoid_local_playlist_sort_(?:[0-9a-fA-F-]{36})?')
    # Failed Android commit() can still update the in-memory map. Restore only
    # touched keys which still equal the attempted value, never clear unrelated prefs.
    p.one('invoke-static {p1, v0}, Le/e/a/PlaylistBackup213;->apply(Landroid/content/SharedPreferences;Ljava/util/Map;)Z',
          'invoke-static {p1, v0}, Le/e/a/PlaylistBackup213;->applyWithRollback(Landroid/content/SharedPreferences;Ljava/util/Map;)Z',2)
    p.text += r'''
.method private static applyWithRollback(Landroid/content/SharedPreferences;Ljava/util/Map;)Z
    .registers 6
    new-instance v0, Ljava/util/LinkedHashMap;
    invoke-interface {p0}, Landroid/content/SharedPreferences;->getAll()Ljava/util/Map;
    move-result-object v1
    invoke-direct {v0, v1}, Ljava/util/LinkedHashMap;-><init>(Ljava/util/Map;)V
    :try_start_apply
    invoke-static {p0, p1}, Le/e/a/PlaylistBackup213;->apply(Landroid/content/SharedPreferences;Ljava/util/Map;)Z
    move-result v1
    if-eqz v1, :rollback
    :try_end_apply
    .catch Ljava/lang/Exception; {:try_start_apply .. :try_end_apply} :apply_error
    return v1
    :apply_error
    move-exception v1
    const-string v2, "restore-default"
    invoke-static {v2, v1}, Le/e/a/BackupExport262;->report(Ljava/lang/String;Ljava/lang/Throwable;)V
    :rollback
    :try_start_rollback
    # SettingsBackup.apply also removes the prior inertia duration when
    # restoring the old inertia toggle without its new duration. This is an
    # exact attempted removal, not an unrelated-key restoration.
    invoke-static {}, Le/e/a/PlayerSettings;->inertiaKey()Ljava/lang/String;
    move-result-object v1
    invoke-interface {p1, v1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z
    move-result v1
    if-eqz v1, :touch_plan_ready
    const-string v1, "floating_player_inertia_duration_ms"
    invoke-interface {p1, v1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z
    move-result v2
    if-nez v2, :touch_plan_ready
    new-instance v3, Ljava/util/LinkedHashMap;
    invoke-direct {v3, p1}, Ljava/util/LinkedHashMap;-><init>(Ljava/util/Map;)V
    move-object p1, v3
    const/4 v2, 0x0
    invoke-interface {p1, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :touch_plan_ready
    invoke-static {p0, p1, v0}, Le/e/a/PlaylistBackup213;->rollbackTouched(Landroid/content/SharedPreferences;Ljava/util/Map;Ljava/util/Map;)Z
    move-result v1
    :try_end_rollback
    .catch Ljava/lang/RuntimeException; {:try_start_rollback .. :try_end_rollback} :rollback_error
    if-nez v1, :failed
    goto :rollback_log
    :rollback_error
    move-exception v1
    :rollback_log
    const-string v1, "nicoid-backup"
    const-string v2, "Default settings rollback failed"
    invoke-static {v1, v2}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I
    :failed
    const/4 v0, 0x0
    return v0
.end method

.method private static rollbackTouched(Landroid/content/SharedPreferences;Ljava/util/Map;Ljava/util/Map;)Z
    .registers 12
    invoke-interface {p0}, Landroid/content/SharedPreferences;->getAll()Ljava/util/Map;
    move-result-object v0
    invoke-interface {p0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;
    move-result-object v1
    invoke-interface {p1}, Ljava/util/Map;->entrySet()Ljava/util/Set;
    move-result-object v2
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;
    move-result-object v2
    :loop
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z
    move-result v3
    if-eqz v3, :done
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;
    move-result-object v3
    check-cast v3, Ljava/util/Map$Entry;
    invoke-interface {v3}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;
    move-result-object v4
    check-cast v4, Ljava/lang/String;
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;
    move-result-object v3
    invoke-interface {v0, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v5
    if-ne v3, v5, :check_attempt
    goto :recover
    :check_attempt
    if-eqz v3, :loop
    invoke-virtual {v3, v5}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z
    move-result v6
    if-eqz v6, :loop
    :recover
    invoke-interface {p2, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v3
    if-nez v3, :old_value
    invoke-interface {v1, v4}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;
    goto :loop
    :old_value
    instance-of v5, v3, Ljava/lang/String;
    if-eqz v5, :not_string
    check-cast v3, Ljava/lang/String;
    invoke-interface {v1, v4, v3}, Landroid/content/SharedPreferences$Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;
    goto :loop
    :not_string
    instance-of v5, v3, Ljava/lang/Boolean;
    if-eqz v5, :not_bool
    check-cast v3, Ljava/lang/Boolean;
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z
    move-result v3
    invoke-interface {v1, v4, v3}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;
    goto :loop
    :not_bool
    instance-of v5, v3, Ljava/lang/Integer;
    if-eqz v5, :not_int
    check-cast v3, Ljava/lang/Integer;
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I
    move-result v3
    invoke-interface {v1, v4, v3}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;
    goto :loop
    :not_int
    instance-of v5, v3, Ljava/lang/Long;
    if-eqz v5, :not_long
    check-cast v3, Ljava/lang/Long;
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J
    move-result-wide v5
    invoke-interface {v1, v4, v5, v6}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;
    goto :loop
    :not_long
    instance-of v5, v3, Ljava/lang/Float;
    if-eqz v5, :not_float
    check-cast v3, Ljava/lang/Float;
    invoke-virtual {v3}, Ljava/lang/Float;->floatValue()F
    move-result v3
    invoke-interface {v1, v4, v3}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;
    goto :loop
    :not_float
    instance-of v5, v3, Ljava/util/Set;
    if-eqz v5, :bad
    check-cast v3, Ljava/util/Set;
    invoke-interface {v1, v4, v3}, Landroid/content/SharedPreferences$Editor;->putStringSet(Ljava/lang/String;Ljava/util/Set;)Landroid/content/SharedPreferences$Editor;
    goto :loop
    :bad
    const/4 v0, 0x0
    return v0
    :done
    invoke-interface {v1}, Landroid/content/SharedPreferences$Editor;->commit()Z
    move-result v0
    return v0
.end method
'''
    p.save()

    b=Source(root,"BackupExport262")
    b.method('static fire()Z','')
    b.one('''    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    invoke-virtual {p0}, Landroid/app/Activity;->isDestroyed()Z

    move-result p0

    if-nez p0, :cond_12

    const/4 p0, 0x1''','''    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I
    const/16 v1, 0x11
    if-lt v0, v1, :ready_legacy
    invoke-virtual {p0}, Landroid/app/Activity;->isDestroyed()Z
    move-result p0
    if-nez p0, :cond_12
    :ready_legacy
    const/4 p0, 0x1''')
    b.one('.method static ready(Landroid/app/Activity;)Z\n    .registers 2',
          '.method static ready(Landroid/app/Activity;)Z\n    .registers 3')

    # Standard SAF output mode first. Only retry providers which reject the
    # opening mode before any output stream is obtained. Read back exact bytes.
    b.one('''    const-string v1, "wt"

    invoke-virtual {v0, p1, v1}, Landroid/content/ContentResolver;->openOutputStream(Landroid/net/Uri;Ljava/lang/String;)Ljava/io/OutputStream;

    move-result-object p1

    invoke-static {p1, p2}, Le/e/a/BackupExport262;->writeClose(Ljava/io/OutputStream;[B)V''',
        '''    invoke-static {v0, p1}, Le/e/a/BackupExport262;->openDocument(Landroid/content/ContentResolver;Landroid/net/Uri;)Ljava/io/OutputStream;
    move-result-object v1
    invoke-static {v1, p2}, Le/e/a/BackupExport262;->writeClose(Ljava/io/OutputStream;[B)V
    invoke-virtual {v0, p1}, Landroid/content/ContentResolver;->openInputStream(Landroid/net/Uri;)Ljava/io/InputStream;
    move-result-object v1
    invoke-static {v1, p2}, Le/e/a/BackupExport262;->verify(Ljava/io/InputStream;[B)V''')
    b.one('''    :catch_28
    move-exception p1

    .line 72''','''    :catch_28
    move-exception p1
    const-string v0, "document-output"
    invoke-static {v0, p1}, Le/e/a/BackupExport262;->report(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 72''')
    # A provider can leave an empty or partial file. Do not delete or overwrite
    # any URI we did not create ourselves; offer the already built bytes.
    b.one('The selected file could not be saved. Do not use it as a backup.',
          'The selected file could not be saved or verified. It may remain incomplete; do not use it as a backup.')
    for old,new in (
        ("選択したファイルに保存できませんでした。そのファイルはバックアップとして使用しないでください。",
         "選択したファイルへの保存または照合に失敗しました。不完全な可能性があるためバックアップとして使用しないでください。"),
        ("無法儲存選取的檔案。請勿將其用作備份。",
         "無法儲存或驗證選取的檔案。可能不完整，請勿用作備份。")):
        b.one(quotes(old),quotes(new))
    b.text += r'''
.method static createBytes(Landroid/content/Context;Landroid/content/SharedPreferences;)[B
    .registers 3
    invoke-static {p0, p1}, Le/e/a/PlaylistBackup213;->snapshot(Landroid/content/Context;Landroid/content/SharedPreferences;)Ljava/util/Map;
    move-result-object v0
    invoke-static {v0}, Le/e/a/SettingsBackup;->encode(Ljava/util/Map;)Lorg/json/JSONObject;
    move-result-object v0
    invoke-virtual {v0}, Lorg/json/JSONObject;->toString()Ljava/lang/String;
    move-result-object v0
    const-string p1, "UTF-8"
    invoke-virtual {v0, p1}, Ljava/lang/String;->getBytes(Ljava/lang/String;)[B
    move-result-object v0
    invoke-static {v0}, Le/e/a/BackupExport262;->check([B)V
    return-object v0
.end method

.method static openDocument(Landroid/content/ContentResolver;Landroid/net/Uri;)Ljava/io/OutputStream;
    .registers 4
    :try_start_open
    const-string v0, "wt"
    invoke-virtual {p0, p1, v0}, Landroid/content/ContentResolver;->openOutputStream(Landroid/net/Uri;Ljava/lang/String;)Ljava/io/OutputStream;
    move-result-object v0
    :try_end_open
    .catch Ljava/io/FileNotFoundException; {:try_start_open .. :try_end_open} :fallback
    .catch Ljava/lang/IllegalArgumentException; {:try_start_open .. :try_end_open} :fallback
    if-nez v0, :done
    goto :legacy
    :fallback
    move-exception v0
    :legacy
    const-string v0, "w"
    invoke-virtual {p0, p1, v0}, Landroid/content/ContentResolver;->openOutputStream(Landroid/net/Uri;Ljava/lang/String;)Ljava/io/OutputStream;
    move-result-object v0
    :done
    return-object v0
.end method

.method static report(Ljava/lang/String;Ljava/lang/Throwable;)V
    .registers 4
    # Log only our fixed stage and exception type, never preference values,
    # provider URI, throwable message/stack, playlist name or account data.
    new-instance v0, Ljava/lang/StringBuilder;
    const-string v1, "Backup stage: "
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    const-string v1, " ("
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
    move-result-object v1
    invoke-virtual {v1}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;
    move-result-object v1
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    const-string v1, ")"
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v0
    const-string v1, "nicoid-backup"
    invoke-static {v1, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
    return-void
.end method

.method static preparationFailure(Landroid/app/Activity;)Ljava/lang/String;
    .registers 4
    const-string v0, JAPANESE
    const-string v1, "Could not prepare the backup. Check the data format or backup size. Your settings and playlists were not changed."
    const-string v2, CHINESE
    invoke-static {p0, v0, v1, v2}, Le/e/a/BackupExport262;->tr(Landroid/app/Activity;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    move-result-object v0
    return-object v0
.end method
'''.replace("JAPANESE",quotes("バックアップを作成できませんでした。設定やプレイリストのデータ形式、バックアップ容量を確認してください。元のデータは変更していません。")).replace("CHINESE",quotes("無法準備備份。請確認資料格式或備份大小。原有設定及播放清單未變更。"))
    b.save()

    x=Source(root,"SettingsBackup$Picker")
    x.one('.method private static hostReady252(Landroid/app/Activity;)Z\n    .registers 2',
          '.method private static hostReady252(Landroid/app/Activity;)Z\n    .registers 3')
    x.one('''    invoke-virtual {p0}, Landroid/app/Activity;->isDestroyed()Z

    move-result v0

    if-nez v0, :cond_10

    const/4 v0, 0x1''','''    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I
    const/16 v1, 0x11
    if-lt v0, v1, :ready_legacy
    invoke-virtual {p0}, Landroid/app/Activity;->isDestroyed()Z
    move-result v0
    if-nez v0, :cond_10
    :ready_legacy
    const/4 v0, 0x1''')

    # Unified export choice across devices; SDK capability instead of manufacturer.
    x.method('pick(Z)V',r'''.method pick(Z)V
    .registers 4
    iget-boolean v0, p0, Le/e/a/SettingsBackup$Picker;->busy:Z
    if-nez v0, :end
    if-eqz p1, :import
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I
    const/16 v1, 0x13
    if-lt v0, v1, :local
    invoke-static {p0}, Le/e/a/BackupExport262;->choose(Le/e/a/SettingsBackup$Picker;)V
    return-void
    :local
    invoke-virtual {p0}, Le/e/a/SettingsBackup$Picker;->getActivity()Landroid/app/Activity;
    move-result-object v0
    const/4 v1, 0x0
    invoke-static {v0, v1}, Le/e/a/BackupExport262;->offer(Landroid/app/Activity;[B)V
    return-void
    :import
    invoke-virtual {p0, p1}, Le/e/a/SettingsBackup$Picker;->pickStandard262(Z)V
    :end
    return-void
.end method
''')
    # API <19 or a provider with no OPEN_DOCUMENT can still offer a system
    # GET_CONTENT picker. Never seek filesystem permission or silently import.
    x.one('''    :cond_c
    const-string v1, "android.intent.action.OPEN_DOCUMENT"

    :goto_e''','''    :cond_c
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I
    const/16 v3, 0x13
    if-ge v2, v3, :open
    const-string v1, "android.intent.action.GET_CONTENT"
    goto :goto_e
    :open
    const-string v1, "android.intent.action.OPEN_DOCUMENT"

    :goto_e''')
    x.one('''    const/16 v0, 0x3d

    if-ne p1, v0, :cond_78

    instance-of v0, v1, Landroid/content/ActivityNotFoundException;''','''    const/16 v0, 0x3d

    if-eq p1, v0, :export_fallback
    const/16 v0, 0x3e
    if-ne p1, v0, :cond_78
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I
    const/16 v2, 0x13
    if-lt v0, v2, :cond_78
    instance-of v0, v1, Landroid/content/ActivityNotFoundException;
    if-nez v0, :import_fallback
    instance-of v0, v1, Ljava/lang/SecurityException;
    if-eqz v0, :cond_78
    :import_fallback
    invoke-direct {p0}, Le/e/a/SettingsBackup$Picker;->pickLegacyImport()V
    return-void
    :export_fallback
    instance-of v0, v1, Landroid/content/ActivityNotFoundException;''')
    x.text += r'''
.method private pickLegacyImport()V
    .registers 4
    new-instance v0, Landroid/content/Intent;
    const-string v1, "android.intent.action.GET_CONTENT"
    invoke-direct {v0, v1}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V
    const-string v1, "android.intent.category.OPENABLE"
    invoke-virtual {v0, v1}, Landroid/content/Intent;->addCategory(Ljava/lang/String;)Landroid/content/Intent;
    const-string v1, "*/*"
    invoke-virtual {v0, v1}, Landroid/content/Intent;->setType(Ljava/lang/String;)Landroid/content/Intent;
    const/4 v1, 0x1
    iput-boolean v1, p0, Le/e/a/SettingsBackup$Picker;->busy:Z
    :try_start_pick
    const/16 v1, 0x3e
    invoke-virtual {p0, v0, v1}, Le/e/a/SettingsBackup$Picker;->startActivityForResult(Landroid/content/Intent;I)V
    :try_end_pick
    .catch Ljava/lang/RuntimeException; {:try_start_pick .. :try_end_pick} :pick_error
    return-void
    :pick_error
    move-exception v0
    const/4 v1, 0x0
    iput-boolean v1, p0, Le/e/a/SettingsBackup$Picker;->busy:Z
    throw v0
.end method
'''
    x.between('    invoke-static {p2, p1}, Le/e/a/PlaylistBackup213;->snapshot',
              '    :try_end_23',
              '''    invoke-static {p2, p1}, Le/e/a/BackupExport262;->createBytes(Landroid/content/Context;Landroid/content/SharedPreferences;)[B
    move-result-object p1

''')
    x.one('''    :catch_a7
    move-exception p1

    sget-object p1,''','''    :catch_a7
    move-exception p1
    const/16 v0, 0x3d
    if-ne p0, v0, :import_error
    const-string v0, "prepare-export"
    goto :report
    :import_error
    const-string v0, "read-import"
    :report
    invoke-static {v0, p1}, Le/e/a/BackupExport262;->report(Ljava/lang/String;Ljava/lang/Throwable;)V

    sget-object p1,''')
    # Main-thread failure feedback distinguishes preparation from storage.
    # Remove unreachable old export-message branch from lambda$6, preserve
    # import localization with no broader logging/behaviour.
    x.method('static synthetic lambda$6(Landroid/app/Activity;I)V',r'''.method static synthetic lambda$6(Landroid/app/Activity;I)V
    .registers 5
    const/16 v0, 0x3d
    if-ne p1, v0, :import
    invoke-static {p0}, Le/e/a/BackupExport262;->preparationFailure(Landroid/app/Activity;)Ljava/lang/String;
    move-result-object p1
    goto :show
    :import
    const-string v0, JAPANESE
    const-string v1, "Unable to read settings file"
    const-string v2, CHINESE
    invoke-static {p0, v0, v1, v2}, Le/e/a/SettingsBackup;->tr(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    move-result-object p1
    :show
    const/4 v0, 0x1
    invoke-static {p0, p1, v0}, Le/e/a/FeedbackHud219;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;
    move-result-object p0
    invoke-virtual {p0}, Landroid/widget/Toast;->show()V
    return-void
.end method
'''.replace("JAPANESE",quotes("設定ファイルを読み込めませんでした")).replace("CHINESE",quotes("無法讀取設定檔")))
    x.save()

    w=Source(root,"BackupExport262$5")
    w.one('.method public run()V\n    .registers 10','.method public run()V\n    .registers 11')
    w.one('''    const/4 v1, 0x0

    :try_start_3''','''    const/4 v1, 0x0
    const/4 v9, 0x0

    :try_start_3''')
    w.between('    invoke-static {v2, v4}, Le/e/a/PlaylistBackup213;->snapshot',
              '    goto :goto_21',
              '''    invoke-static {v2, v4}, Le/e/a/BackupExport262;->createBytes(Landroid/content/Context;Landroid/content/SharedPreferences;)[B
    move-result-object v2

''')
    w.one('''    invoke-static {v2}, Le/e/a/BackupExport262;->check([B)V''',
          '''    invoke-static {v2}, Le/e/a/BackupExport262;->check([B)V
    const/4 v9, 0x1''')
    w.one('''    :try_start_ac
    iget-object v0, p0, Le/e/a/BackupExport262$5;->val$a:Landroid/app/Activity;

    invoke-static {v0}, Le/e/a/BackupExport262;->failure(Landroid/app/Activity;)Ljava/lang/String;

    move-result-object v0''','''    :try_start_ac
    if-nez v9, :output_error
    const-string v2, "prepare-export"
    invoke-static {v2, v0}, Le/e/a/BackupExport262;->report(Ljava/lang/String;Ljava/lang/Throwable;)V
    iget-object v0, p0, Le/e/a/BackupExport262$5;->val$a:Landroid/app/Activity;
    invoke-static {v0}, Le/e/a/BackupExport262;->preparationFailure(Landroid/app/Activity;)Ljava/lang/String;
    move-result-object v0
    goto :error_done
    :output_error
    const-string v2, "device-output"
    invoke-static {v2, v0}, Le/e/a/BackupExport262;->report(Ljava/lang/String;Ljava/lang/Throwable;)V
    iget-object v0, p0, Le/e/a/BackupExport262$5;->val$a:Landroid/app/Activity;
    invoke-static {v0}, Le/e/a/BackupExport262;->failure(Landroid/app/Activity;)Ljava/lang/String;
    move-result-object v0
    :error_done''')
    w.save()

if __name__ == "__main__":
    apply(sys.argv[1])
