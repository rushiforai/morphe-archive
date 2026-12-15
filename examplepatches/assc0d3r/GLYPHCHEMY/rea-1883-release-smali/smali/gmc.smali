.class public final Lgmc;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/contentcache/KeywordsRequiringContentDownload"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgmc;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public static a(Ljava/io/File;Lqhw;)Lxaf;
    .locals 9

    .line 1
    const/4 v1, 0x0

    .line 2
    :try_start_0
    new-instance v2, Ljava/io/FileInputStream;

    .line 3
    .line 4
    invoke-direct {v2, p0}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V
    :try_end_0
    .catch Ljava/io/FileNotFoundException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 5
    .line 6
    .line 7
    :try_start_1
    invoke-static {}, Laawt;->a()Laawt;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    sget-object v3, Lglm;->a:Lglm;

    .line 12
    .line 13
    sget v4, Laawj;->l:I

    .line 14
    .line 15
    new-instance v4, Laawi;

    .line 16
    .line 17
    const/16 v5, 0x1000

    .line 18
    .line 19
    invoke-direct {v4, v2, v5}, Laawi;-><init>(Ljava/io/InputStream;I)V

    .line 20
    .line 21
    .line 22
    invoke-static {v3, v4, v0}, Laaxe;->z(Laaxe;Laawj;Laawt;)Laaxe;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    invoke-static {v0}, Laaxe;->S(Laaxe;)V

    .line 27
    .line 28
    .line 29
    check-cast v0, Lglm;

    .line 30
    .line 31
    iget-object v0, v0, Lglm;->b:Laaxu;

    .line 32
    .line 33
    invoke-static {v0}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 34
    .line 35
    .line 36
    move-result-object v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 37
    :try_start_2
    invoke-virtual {v2}, Ljava/io/FileInputStream;->close()V
    :try_end_2
    .catch Ljava/io/FileNotFoundException; {:try_start_2 .. :try_end_2} :catch_1
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0

    .line 38
    .line 39
    .line 40
    goto :goto_1

    .line 41
    :catchall_0
    move-exception v0

    .line 42
    move-object v3, v0

    .line 43
    :try_start_3
    invoke-virtual {v2}, Ljava/io/FileInputStream;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 44
    .line 45
    .line 46
    goto :goto_0

    .line 47
    :catchall_1
    move-exception v0

    .line 48
    :try_start_4
    invoke-virtual {v3, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 49
    .line 50
    .line 51
    :goto_0
    throw v3
    :try_end_4
    .catch Ljava/io/FileNotFoundException; {:try_start_4 .. :try_end_4} :catch_1
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0

    .line 52
    :catch_0
    move-exception v0

    .line 53
    move-object v8, v0

    .line 54
    sget-object v0, Lgmc;->a:Lxhg;

    .line 55
    .line 56
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    const/16 v6, 0x32

    .line 61
    .line 62
    const-string v7, "KeywordsRequiringContentDownload.java"

    .line 63
    .line 64
    const-string v3, "Failed to load set of keywords requiring update from disk, deleting save file"

    .line 65
    .line 66
    const-string v4, "com/google/android/apps/inputmethod/libs/expression/contentcache/KeywordsRequiringContentDownload"

    .line 67
    .line 68
    const-string v5, "parse"

    .line 69
    .line 70
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 71
    .line 72
    .line 73
    sget-object v0, Lgya;->t:Lgya;

    .line 74
    .line 75
    new-array v1, v1, [Ljava/lang/Object;

    .line 76
    .line 77
    invoke-interface {p1, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 78
    .line 79
    .line 80
    sget-object p1, Lskp;->b:Lskp;

    .line 81
    .line 82
    const/4 v0, 0x0

    .line 83
    invoke-virtual {p1, p0, v0}, Lskp;->e(Ljava/io/File;Ljava/io/FileFilter;)Z

    .line 84
    .line 85
    .line 86
    sget-object v0, Lxej;->a:Lxej;

    .line 87
    .line 88
    goto :goto_1

    .line 89
    :catch_1
    sget-object p0, Lgya;->s:Lgya;

    .line 90
    .line 91
    new-array v0, v1, [Ljava/lang/Object;

    .line 92
    .line 93
    invoke-interface {p1, p0, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 94
    .line 95
    .line 96
    sget-object v0, Lxej;->a:Lxej;

    .line 97
    .line 98
    :goto_1
    return-object v0
.end method

.method public static b(Landroid/content/Context;Lqhw;Lxaf;)V
    .locals 4

    .line 1
    new-instance v0, Ljava/io/File;

    .line 2
    .line 3
    new-instance v1, Ljava/io/File;

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    const-string v3, "contentsuggestion"

    .line 10
    .line 11
    invoke-direct {v1, v2, v3}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    const-string v2, "keywords_requiring_update"

    .line 15
    .line 16
    invoke-direct {v0, v1, v2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    invoke-static {v0, p1}, Lgmc;->a(Ljava/io/File;Lqhw;)Lxaf;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    invoke-virtual {p1, p2}, Lxaf;->containsAll(Ljava/util/Collection;)Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-nez v0, :cond_0

    .line 28
    .line 29
    invoke-virtual {p2}, Lxaf;->size()I

    .line 30
    .line 31
    .line 32
    invoke-static {p1, p2}, Lxku;->n(Ljava/util/Set;Ljava/util/Set;)Lxeu;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    invoke-static {p0, p1}, Lgmc;->d(Landroid/content/Context;Ljava/util/Collection;)V

    .line 37
    .line 38
    .line 39
    :cond_0
    return-void
.end method

.method static c(Landroid/content/Context;Lqhw;Lxaf;)V
    .locals 0

    .line 1
    invoke-static {p0, p1, p2}, Lgmc;->b(Landroid/content/Context;Lqhw;Lxaf;)V

    .line 2
    .line 3
    .line 4
    invoke-static {p0, p1}, Lcom/google/android/apps/inputmethod/libs/expression/contentcache/ContentDownloadWorker;->m(Landroid/content/Context;Lqhw;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public static d(Landroid/content/Context;Ljava/util/Collection;)V
    .locals 5

    .line 1
    sget-object v0, Lglm;->a:Lglm;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lglm;

    .line 13
    .line 14
    iget-object v2, v1, Lglm;->b:Laaxu;

    .line 15
    .line 16
    invoke-interface {v2}, Laaxu;->c()Z

    .line 17
    .line 18
    .line 19
    move-result v3

    .line 20
    if-nez v3, :cond_0

    .line 21
    .line 22
    invoke-interface {v2}, Laaxu;->size()I

    .line 23
    .line 24
    .line 25
    move-result v3

    .line 26
    shl-int/lit8 v3, v3, 0x1

    .line 27
    .line 28
    invoke-interface {v2, v3}, Laaxu;->e(I)Laaxu;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    iput-object v2, v1, Lglm;->b:Laaxu;

    .line 33
    .line 34
    :cond_0
    iget-object v1, v1, Lglm;->b:Laaxu;

    .line 35
    .line 36
    invoke-static {p1, v1}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 37
    .line 38
    .line 39
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    check-cast v0, Lglm;

    .line 44
    .line 45
    sget-object v1, Lskp;->b:Lskp;

    .line 46
    .line 47
    new-instance v2, Ljava/io/File;

    .line 48
    .line 49
    new-instance v3, Ljava/io/File;

    .line 50
    .line 51
    invoke-virtual {p0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    const-string v4, "contentsuggestion"

    .line 56
    .line 57
    invoke-direct {v3, p0, v4}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    const-string p0, "keywords_requiring_update"

    .line 61
    .line 62
    invoke-direct {v2, v3, p0}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    invoke-virtual {v1, v2, v0}, Lskp;->k(Ljava/io/File;Laayi;)Z

    .line 66
    .line 67
    .line 68
    move-result p0

    .line 69
    sget-object v0, Lgmc;->a:Lxhg;

    .line 70
    .line 71
    const-string v1, "writeToDisk"

    .line 72
    .line 73
    const-string v2, "com/google/android/apps/inputmethod/libs/expression/contentcache/KeywordsRequiringContentDownload"

    .line 74
    .line 75
    const-string v3, "KeywordsRequiringContentDownload.java"

    .line 76
    .line 77
    if-nez p0, :cond_1

    .line 78
    .line 79
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    check-cast p0, Lxhd;

    .line 84
    .line 85
    const/16 p1, 0x62

    .line 86
    .line 87
    invoke-interface {p0, v2, v1, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    check-cast p0, Lxhd;

    .line 92
    .line 93
    const-string p1, "Failed to write set of keywords requiring update to disk"

    .line 94
    .line 95
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    goto :goto_0

    .line 99
    :cond_1
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    check-cast p0, Lxhd;

    .line 104
    .line 105
    const/16 v0, 0x65

    .line 106
    .line 107
    invoke-interface {p0, v2, v1, v0, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 108
    .line 109
    .line 110
    move-result-object p0

    .line 111
    check-cast p0, Lxhd;

    .line 112
    .line 113
    invoke-interface {p1}, Ljava/util/Collection;->size()I

    .line 114
    .line 115
    .line 116
    move-result p1

    .line 117
    const-string v0, "Successfully wrote set of %d keywords requiring update to disk"

    .line 118
    .line 119
    invoke-interface {p0, v0, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 120
    .line 121
    .line 122
    :goto_0
    return-void
.end method
