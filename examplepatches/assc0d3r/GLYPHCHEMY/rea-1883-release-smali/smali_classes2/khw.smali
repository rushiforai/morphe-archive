.class public final Lkhw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lkgh;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lkgi;

.field public c:Ljava/lang/Runnable;

.field public volatile d:Z

.field public final e:Lkgj;

.field private final f:Landroid/content/Context;

.field private final g:Ljava/util/concurrent/Executor;

.field private final h:Ljava/util/List;

.field private final i:Ljava/util/Set;

.field private final j:Lkgj;

.field private final k:Lkgk;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/theme/restore/DownloadableThemeRestoreHelper"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkhw;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 11

    .line 1
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, v0, Lnqa;->d:Lycf;

    .line 6
    .line 7
    invoke-static {p1}, Lkgo;->c(Landroid/content/Context;)Lkgo;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    invoke-static {p1}, Lkgk;->a(Landroid/content/Context;)Lkgk;

    .line 12
    .line 13
    .line 14
    move-result-object v3

    .line 15
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    const-string v4, "recent_theme_spec_json_array"

    .line 20
    .line 21
    const-string v5, ""

    .line 22
    .line 23
    invoke-virtual {v0, v4, v5}, Lcgm;->d(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    :try_start_0
    invoke-static {p1, v0}, Lkvl;->F(Landroid/content/Context;Ljava/lang/String;)Ljava/util/List;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    new-instance v4, Ljhj;

    .line 36
    .line 37
    const/16 v5, 0xc

    .line 38
    .line 39
    invoke-direct {v4, p1, v5}, Ljhj;-><init>(Ljava/lang/Object;I)V

    .line 40
    .line 41
    .line 42
    invoke-interface {v0, v4}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    sget-object v4, Lwwd;->a:Lj$/util/stream/Collector;

    .line 47
    .line 48
    invoke-interface {v0, v4}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    check-cast v0, Ljava/util/List;
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 53
    .line 54
    goto :goto_0

    .line 55
    :catch_0
    move-exception v0

    .line 56
    move-object v10, v0

    .line 57
    sget-object v0, Lkib;->a:Lxhg;

    .line 58
    .line 59
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 60
    .line 61
    .line 62
    move-result-object v4

    .line 63
    const/16 v8, 0x33

    .line 64
    .line 65
    const-string v9, "RecentThemeUtil.java"

    .line 66
    .line 67
    const-string v5, "Failed to decode recent theme data"

    .line 68
    .line 69
    const-string v6, "com/google/android/apps/inputmethod/libs/theme/themeitem/RecentThemeUtil"

    .line 70
    .line 71
    const-string v7, "getRecentThemesForRestore"

    .line 72
    .line 73
    invoke-static/range {v4 .. v10}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 74
    .line 75
    .line 76
    sget-object v0, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 77
    .line 78
    :goto_0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 79
    .line 80
    .line 81
    new-instance v4, Ljuo;

    .line 82
    .line 83
    const/4 v5, 0x5

    .line 84
    invoke-direct {v4, v5}, Ljuo;-><init>(I)V

    .line 85
    .line 86
    .line 87
    iput-object v4, p0, Lkhw;->c:Ljava/lang/Runnable;

    .line 88
    .line 89
    new-instance v4, Ljava/util/HashSet;

    .line 90
    .line 91
    invoke-direct {v4}, Ljava/util/HashSet;-><init>()V

    .line 92
    .line 93
    .line 94
    iput-object v4, p0, Lkhw;->i:Ljava/util/Set;

    .line 95
    .line 96
    new-instance v4, Lkhu;

    .line 97
    .line 98
    const/4 v5, 0x1

    .line 99
    const/4 v6, 0x0

    .line 100
    invoke-direct {v4, p0, v5, v6}, Lkhu;-><init>(Lkhw;I[B)V

    .line 101
    .line 102
    .line 103
    iput-object v4, p0, Lkhw;->e:Lkgj;

    .line 104
    .line 105
    new-instance v4, Lkhu;

    .line 106
    .line 107
    const/4 v5, 0x0

    .line 108
    invoke-direct {v4, p0, v5}, Lkhu;-><init>(Lkhw;I)V

    .line 109
    .line 110
    .line 111
    iput-object v4, p0, Lkhw;->j:Lkgj;

    .line 112
    .line 113
    iput-object p1, p0, Lkhw;->f:Landroid/content/Context;

    .line 114
    .line 115
    iput-object v1, p0, Lkhw;->g:Ljava/util/concurrent/Executor;

    .line 116
    .line 117
    iput-object v2, p0, Lkhw;->b:Lkgi;

    .line 118
    .line 119
    iput-object v3, p0, Lkhw;->k:Lkgk;

    .line 120
    .line 121
    iput-object v0, p0, Lkhw;->h:Ljava/util/List;

    .line 122
    .line 123
    return-void
.end method


# virtual methods
.method public final a(Lrwy;)V
    .locals 5

    .line 1
    iget-boolean v0, p0, Lkhw;->d:Z

    .line 2
    .line 3
    sget-object v1, Lkhw;->a:Lxhg;

    .line 4
    .line 5
    const-string v2, "onThemeIndexReady"

    .line 6
    .line 7
    const-string v3, "com/google/android/apps/inputmethod/libs/theme/restore/DownloadableThemeRestoreHelper"

    .line 8
    .line 9
    const-string v4, "DownloadableThemeRestoreHelper.java"

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    check-cast p0, Lxhd;

    .line 18
    .line 19
    const/16 p1, 0x88

    .line 20
    .line 21
    invoke-interface {p0, v3, v2, p1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const-string p1, "The helper is destroyed, stop downloading themes"

    .line 28
    .line 29
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    check-cast v0, Lxhd;

    .line 38
    .line 39
    const/16 v1, 0x8b

    .line 40
    .line 41
    invoke-interface {v0, v3, v2, v1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    check-cast v0, Lxhd;

    .line 46
    .line 47
    const-string v1, "Theme index is ready"

    .line 48
    .line 49
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    iget-object v0, p0, Lkhw;->b:Lkgi;

    .line 53
    .line 54
    invoke-interface {v0, p0}, Lkgi;->b(Lkgh;)V

    .line 55
    .line 56
    .line 57
    iget-object v0, p0, Lkhw;->g:Ljava/util/concurrent/Executor;

    .line 58
    .line 59
    new-instance v1, Ljxh;

    .line 60
    .line 61
    const/16 v2, 0x9

    .line 62
    .line 63
    invoke-direct {v1, p0, p1, v2}, Ljxh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 64
    .line 65
    .line 66
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 67
    .line 68
    .line 69
    :goto_0
    return-void
.end method

.method public final declared-synchronized b(Ljava/lang/Runnable;)V
    .locals 5

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iput-object p1, p0, Lkhw;->c:Ljava/lang/Runnable;

    .line 3
    .line 4
    iget-object v0, p0, Lkhw;->i:Ljava/util/Set;

    .line 5
    .line 6
    invoke-interface {v0}, Ljava/util/Set;->clear()V

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Lkhw;->h:Ljava/util/List;

    .line 10
    .line 11
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    sget-object v0, Lkhw;->a:Lxhg;

    .line 18
    .line 19
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    check-cast v0, Lxhd;

    .line 24
    .line 25
    const-string v1, "com/google/android/apps/inputmethod/libs/theme/restore/DownloadableThemeRestoreHelper"

    .line 26
    .line 27
    const-string v2, "checkAndRestore"

    .line 28
    .line 29
    const-string v3, "DownloadableThemeRestoreHelper.java"

    .line 30
    .line 31
    const/16 v4, 0x7d

    .line 32
    .line 33
    invoke-interface {v0, v1, v2, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    check-cast v0, Lxhd;

    .line 38
    .line 39
    const-string v1, "The downloadable themes to restore is empty"

    .line 40
    .line 41
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 45
    .line 46
    .line 47
    monitor-exit p0

    .line 48
    goto :goto_0

    .line 49
    :cond_0
    :try_start_1
    sget-object p1, Lnqi;->b:Lnqi;

    .line 50
    .line 51
    new-instance v0, Lkfa;

    .line 52
    .line 53
    const/4 v1, 0x7

    .line 54
    invoke-direct {v0, p0, v1}, Lkfa;-><init>(Ljava/lang/Object;I)V

    .line 55
    .line 56
    .line 57
    invoke-interface {p1, v0}, Lycf;->execute(Ljava/lang/Runnable;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 58
    .line 59
    .line 60
    monitor-exit p0

    .line 61
    :goto_0
    return-void

    .line 62
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 63
    throw p1

    .line 64
    :catchall_0
    move-exception p1

    .line 65
    goto :goto_1
.end method

.method public final declared-synchronized c(Ljava/lang/String;)V
    .locals 4

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    const-string v0, "DownloadableThemeRestoreHelper.java"

    .line 3
    .line 4
    iget-boolean v1, p0, Lkhw;->d:Z

    .line 5
    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    sget-object p1, Lkhw;->a:Lxhg;

    .line 9
    .line 10
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    check-cast p1, Lxhd;

    .line 15
    .line 16
    const-string v1, "com/google/android/apps/inputmethod/libs/theme/restore/DownloadableThemeRestoreHelper"

    .line 17
    .line 18
    const-string v2, "onThemeDownloadedFinish"

    .line 19
    .line 20
    const/16 v3, 0xca

    .line 21
    .line 22
    invoke-interface {p1, v1, v2, v3, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    check-cast p1, Lxhd;

    .line 27
    .line 28
    const-string v0, "The helper is destroyed during theme downloading"

    .line 29
    .line 30
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 31
    .line 32
    .line 33
    monitor-exit p0

    .line 34
    goto :goto_0

    .line 35
    :cond_0
    :try_start_1
    iget-object v1, p0, Lkhw;->i:Ljava/util/Set;

    .line 36
    .line 37
    invoke-interface {v1, p1}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 38
    .line 39
    .line 40
    invoke-interface {v1}, Ljava/util/Set;->isEmpty()Z

    .line 41
    .line 42
    .line 43
    move-result p1

    .line 44
    if-eqz p1, :cond_1

    .line 45
    .line 46
    sget-object p1, Lkhw;->a:Lxhg;

    .line 47
    .line 48
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    check-cast p1, Lxhd;

    .line 53
    .line 54
    const-string v1, "com/google/android/apps/inputmethod/libs/theme/restore/DownloadableThemeRestoreHelper"

    .line 55
    .line 56
    const-string v2, "onThemeDownloadedFinish"

    .line 57
    .line 58
    const/16 v3, 0xcf

    .line 59
    .line 60
    invoke-interface {p1, v1, v2, v3, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    check-cast p1, Lxhd;

    .line 65
    .line 66
    const-string v0, "All requested urls are downloaded"

    .line 67
    .line 68
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    iget-object p1, p0, Lkhw;->c:Ljava/lang/Runnable;

    .line 72
    .line 73
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 74
    .line 75
    .line 76
    :cond_1
    monitor-exit p0

    .line 77
    :goto_0
    return-void

    .line 78
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 79
    throw p1

    .line 80
    :catchall_0
    move-exception p1

    .line 81
    goto :goto_1
.end method

.method public final declared-synchronized d(Lrwy;)V
    .locals 9

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    const-string v0, "DownloadableThemeRestoreHelper.java"

    .line 3
    .line 4
    iget-boolean v1, p0, Lkhw;->d:Z

    .line 5
    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    sget-object p1, Lkhw;->a:Lxhg;

    .line 9
    .line 10
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    check-cast p1, Lxhd;

    .line 15
    .line 16
    const-string v1, "com/google/android/apps/inputmethod/libs/theme/restore/DownloadableThemeRestoreHelper"

    .line 17
    .line 18
    const-string v2, "reDownloadThemes"

    .line 19
    .line 20
    const/16 v3, 0x92

    .line 21
    .line 22
    invoke-interface {p1, v1, v2, v3, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    check-cast p1, Lxhd;

    .line 27
    .line 28
    const-string v0, "The helper is destroyed, stop downloading themes"

    .line 29
    .line 30
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 31
    .line 32
    .line 33
    monitor-exit p0

    .line 34
    return-void

    .line 35
    :cond_0
    :try_start_1
    new-instance v1, Ljava/util/HashMap;

    .line 36
    .line 37
    invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

    .line 38
    .line 39
    .line 40
    iget-object p1, p1, Lrwy;->b:Laaxu;

    .line 41
    .line 42
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 47
    .line 48
    .line 49
    move-result v2

    .line 50
    if-eqz v2, :cond_2

    .line 51
    .line 52
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object v2

    .line 56
    check-cast v2, Lrww;

    .line 57
    .line 58
    iget-object v2, v2, Lrww;->d:Laaxu;

    .line 59
    .line 60
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 61
    .line 62
    .line 63
    move-result-object v2

    .line 64
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 65
    .line 66
    .line 67
    move-result v3

    .line 68
    if-eqz v3, :cond_1

    .line 69
    .line 70
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object v3

    .line 74
    check-cast v3, Lrwx;

    .line 75
    .line 76
    iget-object v4, v3, Lrwx;->d:Ljava/lang/String;

    .line 77
    .line 78
    iget-object v5, p0, Lkhw;->f:Landroid/content/Context;

    .line 79
    .line 80
    invoke-static {v4}, Lkgk;->d(Ljava/lang/String;)Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object v4

    .line 84
    invoke-static {v5, v4}, Lkih;->d(Landroid/content/Context;Ljava/lang/String;)Lkih;

    .line 85
    .line 86
    .line 87
    move-result-object v4

    .line 88
    new-instance v5, Lkhv;

    .line 89
    .line 90
    iget-object v6, v3, Lrwx;->d:Ljava/lang/String;

    .line 91
    .line 92
    iget-object v3, v3, Lrwx;->b:Ljava/lang/String;

    .line 93
    .line 94
    invoke-direct {v5, v6, v3}, Lkhv;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 95
    .line 96
    .line 97
    invoke-interface {v1, v4, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    goto :goto_1

    .line 101
    :cond_1
    goto :goto_0

    .line 102
    :cond_2
    iget-object p1, p0, Lkhw;->f:Landroid/content/Context;

    .line 103
    .line 104
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 105
    .line 106
    .line 107
    move-result-object v2

    .line 108
    const-string v3, ""

    .line 109
    .line 110
    const v4, 0x7f1409ff

    .line 111
    .line 112
    .line 113
    invoke-virtual {v2, v4, v3}, Lcgm;->o(ILjava/lang/String;)Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object v2

    .line 117
    iget-object v3, p0, Lkhw;->h:Ljava/util/List;

    .line 118
    .line 119
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 120
    .line 121
    .line 122
    move-result-object v3

    .line 123
    :goto_2
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 124
    .line 125
    .line 126
    move-result v4

    .line 127
    if-eqz v4, :cond_7

    .line 128
    .line 129
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 130
    .line 131
    .line 132
    move-result-object v4

    .line 133
    check-cast v4, Lkih;

    .line 134
    .line 135
    iget-boolean v5, p0, Lkhw;->d:Z

    .line 136
    .line 137
    if-eqz v5, :cond_3

    .line 138
    .line 139
    sget-object p1, Lkhw;->a:Lxhg;

    .line 140
    .line 141
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 142
    .line 143
    .line 144
    move-result-object p1

    .line 145
    check-cast p1, Lxhd;

    .line 146
    .line 147
    const-string v1, "com/google/android/apps/inputmethod/libs/theme/restore/DownloadableThemeRestoreHelper"

    .line 148
    .line 149
    const-string v2, "reDownloadThemes"

    .line 150
    .line 151
    const/16 v3, 0xa2

    .line 152
    .line 153
    invoke-interface {p1, v1, v2, v3, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 154
    .line 155
    .line 156
    move-result-object p1

    .line 157
    check-cast p1, Lxhd;

    .line 158
    .line 159
    const-string v0, "The helper is destroyed, stop downloading themes"

    .line 160
    .line 161
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 162
    .line 163
    .line 164
    monitor-exit p0

    .line 165
    goto :goto_5

    .line 166
    :cond_3
    :try_start_2
    invoke-interface {v1, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    move-result-object v5

    .line 170
    check-cast v5, Lkhv;

    .line 171
    .line 172
    if-eqz v5, :cond_6

    .line 173
    .line 174
    iget-object v6, v5, Lkhv;->a:Ljava/lang/String;

    .line 175
    .line 176
    if-eqz v6, :cond_6

    .line 177
    .line 178
    iget-object v7, p0, Lkhw;->k:Lkgk;

    .line 179
    .line 180
    invoke-virtual {v7, p1, v6}, Lkgk;->c(Landroid/content/Context;Ljava/lang/String;)Ljava/io/File;

    .line 181
    .line 182
    .line 183
    move-result-object v8

    .line 184
    if-eqz v8, :cond_4

    .line 185
    .line 186
    invoke-virtual {v8}, Ljava/io/File;->exists()Z

    .line 187
    .line 188
    .line 189
    move-result v8

    .line 190
    if-eqz v8, :cond_4

    .line 191
    .line 192
    invoke-virtual {v4}, Lkih;->l()Ljava/lang/String;

    .line 193
    .line 194
    .line 195
    move-result-object v4

    .line 196
    invoke-virtual {v2, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 197
    .line 198
    .line 199
    move-result v4

    .line 200
    if-eqz v4, :cond_6

    .line 201
    .line 202
    invoke-static {}, Lply;->a()V

    .line 203
    .line 204
    .line 205
    goto :goto_4

    .line 206
    :cond_4
    iget-object v8, p0, Lkhw;->i:Ljava/util/Set;

    .line 207
    .line 208
    invoke-interface {v8, v6}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 209
    .line 210
    .line 211
    invoke-virtual {v4}, Lkih;->l()Ljava/lang/String;

    .line 212
    .line 213
    .line 214
    move-result-object v4

    .line 215
    invoke-static {v2, v4}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 216
    .line 217
    .line 218
    move-result v4

    .line 219
    if-eqz v4, :cond_5

    .line 220
    .line 221
    iget-object v4, p0, Lkhw;->j:Lkgj;

    .line 222
    .line 223
    goto :goto_3

    .line 224
    :cond_5
    iget-object v4, p0, Lkhw;->e:Lkgj;

    .line 225
    .line 226
    :goto_3
    iget-object v5, v5, Lkhv;->b:Ljava/lang/String;

    .line 227
    .line 228
    const/4 v8, 0x1

    .line 229
    invoke-virtual {v7, v6, v8, v4, v5}, Lkgk;->f(Ljava/lang/String;ZLkgj;Ljava/lang/String;)V

    .line 230
    .line 231
    .line 232
    :cond_6
    :goto_4
    goto :goto_2

    .line 233
    :cond_7
    sget-object p1, Lkhw;->a:Lxhg;

    .line 234
    .line 235
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 236
    .line 237
    .line 238
    move-result-object p1

    .line 239
    check-cast p1, Lxhd;

    .line 240
    .line 241
    const-string v1, "com/google/android/apps/inputmethod/libs/theme/restore/DownloadableThemeRestoreHelper"

    .line 242
    .line 243
    const-string v2, "reDownloadThemes"

    .line 244
    .line 245
    const/16 v3, 0xbb

    .line 246
    .line 247
    invoke-interface {p1, v1, v2, v3, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 248
    .line 249
    .line 250
    move-result-object p1

    .line 251
    check-cast p1, Lxhd;

    .line 252
    .line 253
    iget-object v0, p0, Lkhw;->i:Ljava/util/Set;

    .line 254
    .line 255
    const-string v1, "There are %d requested url"

    .line 256
    .line 257
    invoke-interface {v0}, Ljava/util/Set;->size()I

    .line 258
    .line 259
    .line 260
    move-result v2

    .line 261
    invoke-interface {p1, v1, v2}, Lxhd;->u(Ljava/lang/String;I)V

    .line 262
    .line 263
    .line 264
    invoke-interface {v0}, Ljava/util/Set;->isEmpty()Z

    .line 265
    .line 266
    .line 267
    move-result p1

    .line 268
    if-eqz p1, :cond_8

    .line 269
    .line 270
    iget-boolean p1, p0, Lkhw;->d:Z

    .line 271
    .line 272
    if-nez p1, :cond_8

    .line 273
    .line 274
    iget-object p1, p0, Lkhw;->c:Ljava/lang/Runnable;

    .line 275
    .line 276
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 277
    .line 278
    .line 279
    :cond_8
    monitor-exit p0

    .line 280
    :goto_5
    return-void

    .line 281
    :goto_6
    :try_start_3
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 282
    throw p1

    .line 283
    :catchall_0
    move-exception p1

    .line 284
    goto :goto_6
.end method
