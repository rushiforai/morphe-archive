.class public final Lkia;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkk;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public b:Lycb;

.field private final c:Landroid/content/Context;

.field private final d:Lqzm;

.field private e:Lnhp;

.field private f:Lkhw;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/theme/restore/DownloadableThemeRestoreModule"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkia;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkia;->c:Landroid/content/Context;

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    invoke-static {p1, v0}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    iput-object p1, p0, Lkia;->d:Lqzm;

    .line 12
    .line 13
    return-void
.end method

.method private final d()V
    .locals 2

    .line 1
    iget-object v0, p0, Lkia;->b:Lycb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lkia;->b:Lycb;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method private final e()V
    .locals 3

    .line 1
    iget-object v0, p0, Lkia;->f:Lkhw;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    iput-boolean v1, v0, Lkhw;->d:Z

    .line 7
    .line 8
    new-instance v1, Ljuo;

    .line 9
    .line 10
    const/4 v2, 0x6

    .line 11
    invoke-direct {v1, v2}, Ljuo;-><init>(I)V

    .line 12
    .line 13
    .line 14
    iput-object v1, v0, Lkhw;->c:Ljava/lang/Runnable;

    .line 15
    .line 16
    iget-object v1, v0, Lkhw;->b:Lkgi;

    .line 17
    .line 18
    invoke-interface {v1, v0}, Lkgi;->b(Lkgh;)V

    .line 19
    .line 20
    .line 21
    const/4 v0, 0x0

    .line 22
    iput-object v0, p0, Lkia;->f:Lkhw;

    .line 23
    .line 24
    :cond_0
    return-void
.end method

.method private final g()V
    .locals 6

    .line 1
    invoke-direct {p0}, Lkia;->e()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lkia;->d:Lqzm;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    const-string v2, "retry_restore_download_theme_times"

    .line 8
    .line 9
    invoke-virtual {v0, v2, v1}, Lcgm;->b(Ljava/lang/String;I)I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    add-int/lit8 v1, v1, 0x1

    .line 14
    .line 15
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 16
    .line 17
    .line 18
    move-result-object v3

    .line 19
    invoke-virtual {v0, v2, v3}, Lqzm;->U(Ljava/lang/String;Ljava/lang/Object;)V

    .line 20
    .line 21
    .line 22
    sget-object v0, Lkia;->a:Lxhg;

    .line 23
    .line 24
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    check-cast v0, Lxhd;

    .line 29
    .line 30
    const/16 v2, 0x58

    .line 31
    .line 32
    const-string v3, "DownloadableThemeRestoreModule.java"

    .line 33
    .line 34
    const-string v4, "com/google/android/apps/inputmethod/libs/theme/restore/DownloadableThemeRestoreModule"

    .line 35
    .line 36
    const-string v5, "tryToDownloadTheme"

    .line 37
    .line 38
    invoke-interface {v0, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    check-cast v0, Lxhd;

    .line 43
    .line 44
    const-string v2, "Try to download themes times: %d"

    .line 45
    .line 46
    invoke-interface {v0, v2, v1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 47
    .line 48
    .line 49
    new-instance v0, Lkhw;

    .line 50
    .line 51
    iget-object v1, p0, Lkia;->c:Landroid/content/Context;

    .line 52
    .line 53
    invoke-direct {v0, v1}, Lkhw;-><init>(Landroid/content/Context;)V

    .line 54
    .line 55
    .line 56
    iput-object v0, p0, Lkia;->f:Lkhw;

    .line 57
    .line 58
    new-instance v1, Lkhx;

    .line 59
    .line 60
    invoke-direct {v1, p0, v0}, Lkhx;-><init>(Lkia;Lkhw;)V

    .line 61
    .line 62
    .line 63
    invoke-virtual {v0, v1}, Lkhw;->b(Ljava/lang/Runnable;)V

    .line 64
    .line 65
    .line 66
    return-void
.end method


# virtual methods
.method public final declared-synchronized a(Lkhw;)V
    .locals 4

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lkia;->f:Lkhw;

    .line 3
    .line 4
    if-ne v0, p1, :cond_0

    .line 5
    .line 6
    sget-object p1, Lkia;->a:Lxhg;

    .line 7
    .line 8
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    check-cast p1, Lxhd;

    .line 13
    .line 14
    const-string v0, "com/google/android/apps/inputmethod/libs/theme/restore/DownloadableThemeRestoreModule"

    .line 15
    .line 16
    const-string v1, "onFinishRestoreDownloadableTheme"

    .line 17
    .line 18
    const-string v2, "DownloadableThemeRestoreModule.java"

    .line 19
    .line 20
    const/16 v3, 0x61

    .line 21
    .line 22
    invoke-interface {p1, v0, v1, v3, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    check-cast p1, Lxhd;

    .line 27
    .line 28
    const-string v0, "Finish restore downloadable themes"

    .line 29
    .line 30
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    const/4 p1, 0x0

    .line 34
    iput-object p1, p0, Lkia;->f:Lkhw;

    .line 35
    .line 36
    iget-object p1, p0, Lkia;->d:Lqzm;

    .line 37
    .line 38
    const-string v0, "retry_restore_download_theme_times"

    .line 39
    .line 40
    const/4 v1, 0x5

    .line 41
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    invoke-virtual {p1, v0, v1}, Lqzm;->U(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 46
    .line 47
    .line 48
    :cond_0
    monitor-exit p0

    .line 49
    return-void

    .line 50
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 51
    throw p1

    .line 52
    :catchall_0
    move-exception p1

    .line 53
    goto :goto_0
.end method

.method public final declared-synchronized b()V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-direct {p0}, Lkia;->d()V

    .line 3
    .line 4
    .line 5
    iget-object v0, p0, Lkia;->d:Lqzm;

    .line 6
    .line 7
    const-string v1, "retry_restore_download_theme_times"

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Lqzm;->w(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    invoke-direct {p0}, Lkia;->g()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 13
    .line 14
    .line 15
    monitor-exit p0

    .line 16
    return-void

    .line 17
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 18
    throw v0

    .line 19
    :catchall_0
    move-exception v0

    .line 20
    goto :goto_0
.end method

.method public final declared-synchronized c()V
    .locals 5

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lkia;->f:Lkhw;

    .line 3
    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Lkia;->d:Lqzm;

    .line 7
    .line 8
    const-string v1, "retry_restore_download_theme_times"

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    invoke-virtual {v0, v1, v2}, Lcgm;->b(Ljava/lang/String;I)I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    const/4 v1, 0x5

    .line 16
    if-ge v0, v1, :cond_0

    .line 17
    .line 18
    invoke-direct {p0}, Lkia;->g()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 19
    .line 20
    .line 21
    monitor-exit p0

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    :try_start_1
    sget-object v0, Lkia;->a:Lxhg;

    .line 24
    .line 25
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    check-cast v0, Lxhd;

    .line 30
    .line 31
    const-string v1, "com/google/android/apps/inputmethod/libs/theme/restore/DownloadableThemeRestoreModule"

    .line 32
    .line 33
    const-string v2, "retryToDownloadRestoredTheme"

    .line 34
    .line 35
    const-string v3, "DownloadableThemeRestoreModule.java"

    .line 36
    .line 37
    const/16 v4, 0x4f

    .line 38
    .line 39
    invoke-interface {v0, v1, v2, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    check-cast v0, Lxhd;

    .line 44
    .line 45
    const-string v1, "The restore helper is running"

    .line 46
    .line 47
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 48
    .line 49
    .line 50
    monitor-exit p0

    .line 51
    :goto_0
    return-void

    .line 52
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 53
    throw v0

    .line 54
    :catchall_0
    move-exception v0

    .line 55
    goto :goto_1
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 2
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 3

    .line 1
    const-string p1, "DownloadableThemeRestoreModule.onCreate"

    .line 2
    .line 3
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    new-instance p1, Lkhz;

    .line 7
    .line 8
    invoke-direct {p1, p0}, Lkhz;-><init>(Lkia;)V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Lkia;->e:Lnhp;

    .line 12
    .line 13
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    iget-object p2, p2, Lnqa;->c:Lycf;

    .line 18
    .line 19
    invoke-virtual {p1, p2}, Lnhp;->d(Ljava/util/concurrent/Executor;)V

    .line 20
    .line 21
    .line 22
    iget-object p1, p0, Lkia;->d:Lqzm;

    .line 23
    .line 24
    const-string p2, "retry_restore_download_theme_times"

    .line 25
    .line 26
    const/4 v0, 0x0

    .line 27
    invoke-virtual {p1, p2, v0}, Lcgm;->b(Ljava/lang/String;I)I

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    const/4 p2, 0x5

    .line 32
    if-ge p1, p2, :cond_0

    .line 33
    .line 34
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    iget-object p1, p1, Lnqa;->c:Lycf;

    .line 39
    .line 40
    new-instance p2, Lkhy;

    .line 41
    .line 42
    invoke-direct {p2, p0}, Lkhy;-><init>(Lkia;)V

    .line 43
    .line 44
    .line 45
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 46
    .line 47
    const-wide/16 v1, 0x1f4

    .line 48
    .line 49
    invoke-interface {p1, p2, v1, v2, v0}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    iput-object p1, p0, Lkia;->b:Lycb;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 54
    .line 55
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 56
    .line 57
    .line 58
    return-void

    .line 59
    :catchall_0
    move-exception p0

    .line 60
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 61
    .line 62
    .line 63
    throw p0
.end method

.method public final declared-synchronized gc()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    const-string v0, "DownloadableThemeRestoreModule.onDestroy"

    .line 3
    .line 4
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 5
    .line 6
    .line 7
    :try_start_1
    iget-object v0, p0, Lkia;->e:Lnhp;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {v0}, Lnhp;->e()V

    .line 12
    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    iput-object v0, p0, Lkia;->e:Lnhp;

    .line 16
    .line 17
    :cond_0
    invoke-direct {p0}, Lkia;->d()V

    .line 18
    .line 19
    .line 20
    invoke-direct {p0}, Lkia;->e()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 21
    .line 22
    .line 23
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 24
    .line 25
    .line 26
    monitor-exit p0

    .line 27
    return-void

    .line 28
    :catchall_0
    move-exception v0

    .line 29
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 30
    .line 31
    .line 32
    throw v0

    .line 33
    :goto_0
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 34
    throw v0

    .line 35
    :catchall_1
    move-exception v0

    .line 36
    goto :goto_0
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
