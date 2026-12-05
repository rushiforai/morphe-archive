.class public Lapp/plus/extension/PlusSettingsInstaller;
.super Ljava/lang/Object;
.source "PlusSettingsInstaller.kt"

# Внедряет личные настройки Plus (PlusSettings) в shared_prefs приложения.
# Вызывается из org.telegram.messenger.a.v() (инициализация конфига) в начале работы.
# Если маркер plussettings_done ещё не существует — это чистая установка: копирует
# ассайды assets/plussettings/* в shared_prefs/ и создаёт маркер. На обновлении
# маркер уже есть — ничего не делает, настройки не перезаписываются.
# Все операции в try/catch — сбой не повалит приложение.

.method public static install()V
    .registers 9

    # Context ctx = org.telegram.messenger.a.b;
    sget-object v0, Lorg/telegram/messenger/a;->b:Landroid/content/Context;
    if-eqz v0, :cond_done

    :try_start_0
    # File dir = new File(ctx.getFilesDir(), "shared_prefs");
    invoke-virtual {v0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;
    move-result-object v1
    const-string v2, "shared_prefs"
    new-instance v3, Ljava/io/File;
    invoke-direct {v3, v1, v2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    # if (new File(dir, "plussettings_done").exists()) return;
    new-instance v4, Ljava/io/File;
    const-string v5, "plussettings_done"
    invoke-direct {v4, v3, v5}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V
    invoke-virtual {v4}, Ljava/io/File;->exists()Z
    move-result v8
    if-nez v8, :cond_done

    invoke-virtual {v3}, Ljava/io/File;->mkdirs()Z

    # AssetManager am = ctx.getAssets();
    invoke-virtual {v0}, Landroid/content/Context;->getAssets()Landroid/content/res/AssetManager;
    move-result-object v6

    # Копируем каждый файл из assets/plussettings/ в shared_prefs/.
    const-string v7, "theme"
    invoke-static {v6, v3, v7}, Lapp/plus/extension/PlusSettingsInstaller;->copyAsset(Landroid/content/res/AssetManager;Ljava/io/File;Ljava/lang/String;)V
    const-string v7, "plusconfig"
    invoke-static {v6, v3, v7}, Lapp/plus/extension/PlusSettingsInstaller;->copyAsset(Landroid/content/res/AssetManager;Ljava/io/File;Ljava/lang/String;)V
    const-string v7, "plus2"
    invoke-static {v6, v3, v7}, Lapp/plus/extension/PlusSettingsInstaller;->copyAsset(Landroid/content/res/AssetManager;Ljava/io/File;Ljava/lang/String;)V
    const-string v7, "plus1"
    invoke-static {v6, v3, v7}, Lapp/plus/extension/PlusSettingsInstaller;->copyAsset(Landroid/content/res/AssetManager;Ljava/io/File;Ljava/lang/String;)V
    const-string v7, "categories"
    invoke-static {v6, v3, v7}, Lapp/plus/extension/PlusSettingsInstaller;->copyAsset(Landroid/content/res/AssetManager;Ljava/io/File;Ljava/lang/String;)V
    const-string v7, "mark"
    invoke-static {v6, v3, v7}, Lapp/plus/extension/PlusSettingsInstaller;->copyAsset(Landroid/content/res/AssetManager;Ljava/io/File;Ljava/lang/String;)V
    const-string v7, "plusconfig.xml"
    invoke-static {v6, v3, v7}, Lapp/plus/extension/PlusSettingsInstaller;->copyAsset(Landroid/content/res/AssetManager;Ljava/io/File;Ljava/lang/String;)V
    const-string v7, "plus"
    invoke-static {v6, v3, v7}, Lapp/plus/extension/PlusSettingsInstaller;->copyAsset(Landroid/content/res/AssetManager;Ljava/io/File;Ljava/lang/String;)V

    # Маркер: новая пустая запись = настройки внедрёны.
    new-instance v8, Ljava/io/FileOutputStream;
    invoke-direct {v8, v4}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    invoke-virtual {v8}, Ljava/io/FileOutputStream;->close()V
    :try_end_0
    .catch Ljava/lang/Throwable; {:try_start_0 .. :try_end_0} :cond_done

    :cond_done
    return-void
.end method

# Копирует assets/plussettings/<name> в <dir>/<name> потоковым способом.
# Ошибки (в том числе отсутствующий ассайд) поглощаются — ничего не бросает.
.method private static copyAsset(Landroid/content/res/AssetManager;Ljava/io/File;Ljava/lang/String;)V
    .registers 8

    :try_start_0
    new-instance v3, Ljava/io/File;
    invoke-direct {v3, p1, p2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V
    invoke-virtual {p0, p2}, Landroid/content/res/AssetManager;->open(Ljava/lang/String;)Ljava/io/InputStream;
    move-result-object v4
    new-instance v5, Ljava/io/FileOutputStream;
    invoke-direct {v5, v3}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V

    const/16 v6, 0x2000
    new-array v7, v6, [B

    :loop
    invoke-virtual {v4, v7}, Ljava/io/InputStream;->read([B)I
    move-result v0
    if-ltz v0, :close
    const/4 v1, 0x0
    invoke-virtual {v5, v7, v1, v0}, Ljava/io/OutputStream;->write([BII)V
    goto :loop

    :close
    invoke-virtual {v4}, Ljava/io/InputStream;->close()V
    invoke-virtual {v5}, Ljava/io/FileOutputStream;->close()V
    :try_end_0
    .catch Ljava/lang/Throwable; {:try_start_0 .. :try_end_0} :cond_done

    :cond_done
    return-void
.end method
