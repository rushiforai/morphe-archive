.class public final Lols;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lolq;


# static fields
.field private static final b:Lxhg;

.field private static final c:Lomh;


# instance fields
.field private final d:Lwid;

.field private e:Lmgt;

.field private final f:Landroid/content/Context;

.field private final g:Lazq;

.field private final h:Lazo;

.field private final i:Lazo;

.field private final j:Lazo;

.field private final k:Lwio;

.field private final l:Lazq;

.field private m:Z

.field private n:Lwim;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/featuresplit/ondemanddownload/OnDemandFeatureSplitDownloadModule"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lols;->b:Lxhg;

    .line 8
    .line 9
    const-string v0, "cache_installed_feature_split"

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Lols;->c:Lomh;

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lwid;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lazq;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1}, Lazq;-><init>(I)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lols;->g:Lazq;

    .line 11
    .line 12
    new-instance v0, Lazo;

    .line 13
    .line 14
    invoke-direct {v0}, Lazo;-><init>()V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lols;->h:Lazo;

    .line 18
    .line 19
    new-instance v0, Lazo;

    .line 20
    .line 21
    invoke-direct {v0}, Lazo;-><init>()V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Lols;->i:Lazo;

    .line 25
    .line 26
    new-instance v0, Lazo;

    .line 27
    .line 28
    invoke-direct {v0}, Lazo;-><init>()V

    .line 29
    .line 30
    .line 31
    iput-object v0, p0, Lols;->j:Lazo;

    .line 32
    .line 33
    new-instance v0, Lolr;

    .line 34
    .line 35
    invoke-direct {v0, p0, v1}, Lolr;-><init>(Ljava/lang/Object;I)V

    .line 36
    .line 37
    .line 38
    iput-object v0, p0, Lols;->k:Lwio;

    .line 39
    .line 40
    new-instance v0, Lazq;

    .line 41
    .line 42
    invoke-direct {v0, v1}, Lazq;-><init>(I)V

    .line 43
    .line 44
    .line 45
    iput-object v0, p0, Lols;->l:Lazq;

    .line 46
    .line 47
    iput-object p2, p0, Lols;->d:Lwid;

    .line 48
    .line 49
    iput-object p1, p0, Lols;->f:Landroid/content/Context;

    .line 50
    .line 51
    return-void
.end method

.method private final declared-synchronized h()V
    .locals 6

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lols;->g:Lazq;

    .line 3
    .line 4
    invoke-virtual {v0}, Lazq;->isEmpty()Z

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    sget-object v1, Lols;->b:Lxhg;

    .line 11
    .line 12
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    check-cast v1, Lxhd;

    .line 17
    .line 18
    const-string v2, "com/google/android/libraries/inputmethod/featuresplit/ondemanddownload/OnDemandFeatureSplitDownloadModule"

    .line 19
    .line 20
    const-string v3, "startInstall"

    .line 21
    .line 22
    const-string v4, "OnDemandFeatureSplitDownloadModule.java"

    .line 23
    .line 24
    const/16 v5, 0x78

    .line 25
    .line 26
    invoke-interface {v1, v2, v3, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    check-cast v1, Lxhd;

    .line 31
    .line 32
    const-string v2, "start requesting install %s"

    .line 33
    .line 34
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    new-instance v1, Lylb;

    .line 38
    .line 39
    const/4 v2, 0x0

    .line 40
    invoke-direct {v1, v2}, Lylb;-><init>([B)V

    .line 41
    .line 42
    .line 43
    new-instance v2, Lazq;

    .line 44
    .line 45
    invoke-direct {v2, v0}, Lazq;-><init>(Lazq;)V

    .line 46
    .line 47
    .line 48
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    new-instance v0, Lmap;

    .line 52
    .line 53
    const/16 v3, 0x12

    .line 54
    .line 55
    invoke-direct {v0, v1, v3}, Lmap;-><init>(Ljava/lang/Object;I)V

    .line 56
    .line 57
    .line 58
    invoke-static {v2, v0}, Lj$/lang/Iterable$-EL;->forEach(Ljava/lang/Iterable;Ljava/util/function/Consumer;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 59
    .line 60
    .line 61
    :try_start_1
    iget-object v0, p0, Lols;->d:Lwid;

    .line 62
    .line 63
    new-instance v3, Lwig;

    .line 64
    .line 65
    invoke-direct {v3, v1}, Lwig;-><init>(Lylb;)V

    .line 66
    .line 67
    .line 68
    invoke-interface {v0, v3}, Lwid;->b(Lwig;)Lmgt;

    .line 69
    .line 70
    .line 71
    move-result-object v1

    .line 72
    iput-object v1, p0, Lols;->e:Lmgt;

    .line 73
    .line 74
    new-instance v3, Llre;

    .line 75
    .line 76
    const/4 v4, 0x2

    .line 77
    invoke-direct {v3, p0, v2, v4}, Llre;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 78
    .line 79
    .line 80
    invoke-virtual {v1, v3}, Lmgt;->m(Lmgo;)V

    .line 81
    .line 82
    .line 83
    iget-boolean v1, p0, Lols;->m:Z

    .line 84
    .line 85
    if-nez v1, :cond_0

    .line 86
    .line 87
    iget-object v1, p0, Lols;->k:Lwio;

    .line 88
    .line 89
    invoke-interface {v0, v1}, Lwid;->e(Lwio;)V

    .line 90
    .line 91
    .line 92
    const/4 v0, 0x1

    .line 93
    iput-boolean v0, p0, Lols;->m:Z
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 94
    .line 95
    monitor-exit p0

    .line 96
    goto :goto_0

    .line 97
    :cond_0
    monitor-exit p0

    .line 98
    goto :goto_0

    .line 99
    :catch_0
    move-exception v0

    .line 100
    :try_start_2
    invoke-virtual {p0, v0, v2}, Lols;->e(Ljava/lang/Exception;Ljava/util/Set;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 101
    .line 102
    .line 103
    monitor-exit p0

    .line 104
    :goto_0
    return-void

    .line 105
    :goto_1
    :try_start_3
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 106
    throw v0

    .line 107
    :catchall_0
    move-exception v0

    .line 108
    goto :goto_1
.end method


# virtual methods
.method public final declared-synchronized a()Lwim;
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lols;->n:Lwim;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    monitor-exit p0

    .line 5
    return-object v0

    .line 6
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 7
    throw v0

    .line 8
    :catchall_0
    move-exception v0

    .line 9
    goto :goto_0
.end method

.method public final declared-synchronized b(Ljava/lang/String;Ljava/util/function/Consumer;Ljava/lang/Runnable;Ljava/lang/Runnable;)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-virtual {p0, p1}, Lols;->d(Ljava/lang/String;)Z

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-interface {p3}, Ljava/lang/Runnable;->run()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    .line 10
    .line 11
    monitor-exit p0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    :try_start_1
    iget-object v0, p0, Lols;->g:Lazq;

    .line 14
    .line 15
    invoke-virtual {v0, p1}, Lazq;->add(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    iget-object v0, p0, Lols;->h:Lazo;

    .line 19
    .line 20
    invoke-virtual {v0, p1, p3}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    iget-object p3, p0, Lols;->i:Lazo;

    .line 24
    .line 25
    invoke-virtual {p3, p1, p4}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    iget-object p3, p0, Lols;->j:Lazo;

    .line 29
    .line 30
    invoke-virtual {p3, p1, p2}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    iget-object p1, p0, Lols;->e:Lmgt;

    .line 34
    .line 35
    if-nez p1, :cond_1

    .line 36
    .line 37
    invoke-direct {p0}, Lols;->h()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 38
    .line 39
    .line 40
    :cond_1
    monitor-exit p0

    .line 41
    :goto_0
    return-void

    .line 42
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 43
    throw p1

    .line 44
    :catchall_0
    move-exception p1

    .line 45
    goto :goto_1
.end method

.method public final declared-synchronized c(Z)V
    .locals 4

    .line 1
    monitor-enter p0

    .line 2
    if-nez p1, :cond_0

    .line 3
    .line 4
    :try_start_0
    sget-object p1, Lols;->b:Lxhg;

    .line 5
    .line 6
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    check-cast p1, Lxhd;

    .line 11
    .line 12
    const-string v0, "com/google/android/libraries/inputmethod/featuresplit/ondemanddownload/OnDemandFeatureSplitDownloadModule"

    .line 13
    .line 14
    const-string v1, "onConfirmResult"

    .line 15
    .line 16
    const-string v2, "OnDemandFeatureSplitDownloadModule.java"

    .line 17
    .line 18
    const/16 v3, 0xe0

    .line 19
    .line 20
    invoke-interface {p1, v0, v1, v3, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    check-cast p1, Lxhd;

    .line 25
    .line 26
    const-string v0, "user cancelled the download"

    .line 27
    .line 28
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    :cond_0
    const/4 p1, 0x0

    .line 32
    iput-object p1, p0, Lols;->n:Lwim;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 33
    .line 34
    monitor-exit p0

    .line 35
    return-void

    .line 36
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 37
    throw p1

    .line 38
    :catchall_0
    move-exception p1

    .line 39
    goto :goto_0
.end method

.method public final d(Ljava/lang/String;)Z
    .locals 6

    .line 1
    iget-object v0, p0, Lols;->d:Lwid;

    .line 2
    .line 3
    invoke-interface {v0}, Lwid;->d()Ljava/util/Set;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sget-object v1, Lols;->b:Lxhg;

    .line 8
    .line 9
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    check-cast v1, Lxhd;

    .line 14
    .line 15
    const-string v2, "com/google/android/libraries/inputmethod/featuresplit/ondemanddownload/OnDemandFeatureSplitDownloadModule"

    .line 16
    .line 17
    const-string v3, "isModuleInstalled"

    .line 18
    .line 19
    const/16 v4, 0x4c

    .line 20
    .line 21
    const-string v5, "OnDemandFeatureSplitDownloadModule.java"

    .line 22
    .line 23
    invoke-interface {v1, v2, v3, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    check-cast v1, Lxhd;

    .line 28
    .line 29
    const-string v2, "checking if %s is  in installed modules: %s"

    .line 30
    .line 31
    invoke-interface {v1, v2, p1, v0}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    sget-object v1, Lols;->c:Lomh;

    .line 35
    .line 36
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    check-cast v1, Ljava/lang/Boolean;

    .line 41
    .line 42
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 43
    .line 44
    .line 45
    move-result v1

    .line 46
    if-nez v1, :cond_0

    .line 47
    .line 48
    invoke-interface {v0, p1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 49
    .line 50
    .line 51
    move-result p0

    .line 52
    goto :goto_0

    .line 53
    :cond_0
    monitor-enter p0

    .line 54
    :try_start_0
    iget-object v1, p0, Lols;->l:Lazq;

    .line 55
    .line 56
    invoke-virtual {v1, p1}, Lazq;->contains(Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    move-result v2

    .line 60
    if-eqz v2, :cond_1

    .line 61
    .line 62
    monitor-exit p0

    .line 63
    const/4 p0, 0x1

    .line 64
    goto :goto_0

    .line 65
    :cond_1
    invoke-virtual {v1}, Lazq;->clear()V

    .line 66
    .line 67
    .line 68
    invoke-virtual {v1, v0}, Lazq;->addAll(Ljava/util/Collection;)Z

    .line 69
    .line 70
    .line 71
    invoke-virtual {v1, p1}, Lazq;->contains(Ljava/lang/Object;)Z

    .line 72
    .line 73
    .line 74
    move-result p1

    .line 75
    monitor-exit p0

    .line 76
    move p0, p1

    .line 77
    :goto_0
    return p0

    .line 78
    :goto_1
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 79
    throw p1

    .line 80
    :catchall_0
    move-exception p1

    .line 81
    goto :goto_1
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 61
    return-void
.end method

.method public final declared-synchronized dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    const-string p1, "modules to download: "

    .line 3
    .line 4
    iget-object p3, p0, Lols;->g:Lazq;

    .line 5
    .line 6
    invoke-virtual {p3}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object p3

    .line 10
    invoke-virtual {p1, p3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    invoke-interface {p2, p1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    iget-object p1, p0, Lols;->d:Lwid;

    .line 18
    .line 19
    invoke-interface {p1}, Lwid;->d()Ljava/util/Set;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    const-string p3, "installed modules: "

    .line 28
    .line 29
    invoke-virtual {p3, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    invoke-interface {p2, p1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    iget-object p1, p0, Lols;->l:Lazq;

    .line 37
    .line 38
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    const-string p3, "cached installed modules: "

    .line 47
    .line 48
    invoke-virtual {p3, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    invoke-interface {p2, p1}, Landroid/util/Printer;->println(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 53
    .line 54
    .line 55
    monitor-exit p0

    .line 56
    return-void

    .line 57
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 58
    throw p1

    .line 59
    :catchall_0
    move-exception p1

    .line 60
    goto :goto_0
.end method

.method public final declared-synchronized e(Ljava/lang/Exception;Ljava/util/Set;)V
    .locals 8

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    instance-of v0, p1, Lwhz;

    .line 3
    .line 4
    const-string v6, "OnDemandFeatureSplitDownloadModule.java"

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    move-object v0, p1

    .line 9
    check-cast v0, Lwhz;

    .line 10
    .line 11
    sget-object v1, Lols;->b:Lxhg;

    .line 12
    .line 13
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    check-cast v1, Lxhd;

    .line 18
    .line 19
    invoke-interface {v1, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    check-cast p1, Lxhd;

    .line 24
    .line 25
    const-string v1, "com/google/android/libraries/inputmethod/featuresplit/ondemanddownload/OnDemandFeatureSplitDownloadModule"

    .line 26
    .line 27
    const-string v2, "onInstallRequestFailed"

    .line 28
    .line 29
    const/16 v3, 0x8c

    .line 30
    .line 31
    invoke-interface {p1, v1, v2, v3, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    check-cast p1, Lxhd;

    .line 36
    .line 37
    invoke-virtual {v0}, Lwhz;->a()I

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    const-string v1, "startInstall failed error code: %d"

    .line 42
    .line 43
    invoke-interface {p1, v1, v0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 44
    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_0
    sget-object v0, Lols;->b:Lxhg;

    .line 48
    .line 49
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object v1

    .line 53
    const-string v2, "startInstall failed"

    .line 54
    .line 55
    const-string v3, "com/google/android/libraries/inputmethod/featuresplit/ondemanddownload/OnDemandFeatureSplitDownloadModule"

    .line 56
    .line 57
    const-string v4, "onInstallRequestFailed"

    .line 58
    .line 59
    const/16 v5, 0x8f

    .line 60
    .line 61
    move-object v7, p1

    .line 62
    invoke-static/range {v1 .. v7}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 63
    .line 64
    .line 65
    :goto_0
    new-instance p1, Lazp;

    .line 66
    .line 67
    check-cast p2, Lazq;

    .line 68
    .line 69
    invoke-direct {p1, p2}, Lazp;-><init>(Lazq;)V

    .line 70
    .line 71
    .line 72
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 73
    .line 74
    .line 75
    move-result p2

    .line 76
    if-eqz p2, :cond_2

    .line 77
    .line 78
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object p2

    .line 82
    check-cast p2, Ljava/lang/String;

    .line 83
    .line 84
    iget-object v0, p0, Lols;->i:Lazo;

    .line 85
    .line 86
    invoke-virtual {v0, p2}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object v1

    .line 90
    check-cast v1, Ljava/lang/Runnable;

    .line 91
    .line 92
    if-eqz v1, :cond_1

    .line 93
    .line 94
    sget-object v2, Lnqi;->b:Lnqi;

    .line 95
    .line 96
    invoke-interface {v2, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 97
    .line 98
    .line 99
    :cond_1
    iget-object v1, p0, Lols;->g:Lazq;

    .line 100
    .line 101
    invoke-virtual {v1, p2}, Lazq;->remove(Ljava/lang/Object;)Z

    .line 102
    .line 103
    .line 104
    iget-object v1, p0, Lols;->h:Lazo;

    .line 105
    .line 106
    invoke-virtual {v1, p2}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    invoke-virtual {v0, p2}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    iget-object v0, p0, Lols;->j:Lazo;

    .line 113
    .line 114
    invoke-virtual {v0, p2}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    goto :goto_1

    .line 118
    :cond_2
    const/4 p1, 0x0

    .line 119
    iput-object p1, p0, Lols;->e:Lmgt;

    .line 120
    .line 121
    invoke-direct {p0}, Lols;->h()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 122
    .line 123
    .line 124
    monitor-exit p0

    .line 125
    return-void

    .line 126
    :goto_2
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 127
    throw p1

    .line 128
    :catchall_0
    move-exception v0

    .line 129
    move-object p1, v0

    .line 130
    goto :goto_2
.end method

.method public final declared-synchronized g(Lwim;)V
    .locals 13

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object v0, Lols;->b:Lxhg;

    .line 3
    .line 4
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    check-cast v1, Lxhd;

    .line 9
    .line 10
    const-string v2, "com/google/android/libraries/inputmethod/featuresplit/ondemanddownload/OnDemandFeatureSplitDownloadModule"

    .line 11
    .line 12
    const-string v3, "onStateUpdate"

    .line 13
    .line 14
    const-string v4, "OnDemandFeatureSplitDownloadModule.java"

    .line 15
    .line 16
    const/16 v5, 0xa1

    .line 17
    .line 18
    invoke-interface {v1, v2, v3, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    move-object v5, v1

    .line 23
    check-cast v5, Lxhd;

    .line 24
    .line 25
    const-string v6, "onStateUpdate session=%d modules=%s status=%d download=%d/%d"

    .line 26
    .line 27
    iget-wide v1, p1, Lwim;->e:J

    .line 28
    .line 29
    iget-wide v7, p1, Lwim;->d:J

    .line 30
    .line 31
    iget v3, p1, Lwim;->a:I

    .line 32
    .line 33
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    move-wide v9, v7

    .line 38
    invoke-virtual {p1}, Lwim;->c()Ljava/util/List;

    .line 39
    .line 40
    .line 41
    move-result-object v8

    .line 42
    iget v12, p1, Lwim;->b:I

    .line 43
    .line 44
    move-wide v10, v9

    .line 45
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 46
    .line 47
    .line 48
    move-result-object v9

    .line 49
    invoke-static {v10, v11}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 50
    .line 51
    .line 52
    move-result-object v10

    .line 53
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 54
    .line 55
    .line 56
    move-result-object v11

    .line 57
    move-object v7, v3

    .line 58
    invoke-interface/range {v5 .. v11}, Lxhd;->Q(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 59
    .line 60
    .line 61
    const/16 v1, 0x8

    .line 62
    .line 63
    if-ne v12, v1, :cond_0

    .line 64
    .line 65
    iput-object p1, p0, Lols;->n:Lwim;

    .line 66
    .line 67
    iget-object v2, p0, Lols;->f:Landroid/content/Context;

    .line 68
    .line 69
    const-class v3, Lcom/google/android/libraries/inputmethod/featuresplit/ondemanddownload/ConfirmationActivity;

    .line 70
    .line 71
    new-instance v5, Landroid/content/Intent;

    .line 72
    .line 73
    invoke-direct {v5, v2, v3}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 74
    .line 75
    .line 76
    const/high16 v3, 0x10000000

    .line 77
    .line 78
    invoke-virtual {v5, v3}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 79
    .line 80
    .line 81
    invoke-virtual {v2, v5}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V

    .line 82
    .line 83
    .line 84
    move v12, v1

    .line 85
    :cond_0
    invoke-virtual {p1}, Lwim;->c()Ljava/util/List;

    .line 86
    .line 87
    .line 88
    move-result-object v1

    .line 89
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 90
    .line 91
    .line 92
    move-result-object v1

    .line 93
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 94
    .line 95
    .line 96
    move-result v2

    .line 97
    const/4 v3, 0x7

    .line 98
    const/4 v5, 0x6

    .line 99
    const/4 v6, 0x5

    .line 100
    if-eqz v2, :cond_8

    .line 101
    .line 102
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object v2

    .line 106
    check-cast v2, Ljava/lang/String;

    .line 107
    .line 108
    iget-object v7, p0, Lols;->j:Lazo;

    .line 109
    .line 110
    invoke-virtual {v7, v2}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object v7

    .line 114
    invoke-static {v7}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Ljava/util/function/Consumer;

    .line 115
    .line 116
    .line 117
    move-result-object v7

    .line 118
    if-eqz v7, :cond_1

    .line 119
    .line 120
    invoke-static {v7, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 121
    .line 122
    .line 123
    :cond_1
    if-ne v12, v6, :cond_3

    .line 124
    .line 125
    iget-object v7, p0, Lols;->h:Lazo;

    .line 126
    .line 127
    invoke-virtual {v7, v2}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object v8

    .line 131
    check-cast v8, Ljava/lang/Runnable;

    .line 132
    .line 133
    if-eqz v8, :cond_2

    .line 134
    .line 135
    sget-object v9, Lnqi;->b:Lnqi;

    .line 136
    .line 137
    invoke-interface {v9, v8}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 138
    .line 139
    .line 140
    :cond_2
    iget-object v8, p0, Lols;->l:Lazq;

    .line 141
    .line 142
    invoke-virtual {v8, v2}, Lazq;->add(Ljava/lang/Object;)Z

    .line 143
    .line 144
    .line 145
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 146
    .line 147
    .line 148
    move-result-object v8

    .line 149
    check-cast v8, Lxhd;

    .line 150
    .line 151
    const-string v9, "com/google/android/libraries/inputmethod/featuresplit/ondemanddownload/OnDemandFeatureSplitDownloadModule"

    .line 152
    .line 153
    const-string v10, "onStateUpdate"

    .line 154
    .line 155
    const/16 v11, 0xb7

    .line 156
    .line 157
    invoke-interface {v8, v9, v10, v11, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 158
    .line 159
    .line 160
    move-result-object v8

    .line 161
    check-cast v8, Lxhd;

    .line 162
    .line 163
    iget-object v9, p0, Lols;->d:Lwid;

    .line 164
    .line 165
    const-string v10, "%s installed. Installed modules = %s"

    .line 166
    .line 167
    invoke-interface {v9}, Lwid;->d()Ljava/util/Set;

    .line 168
    .line 169
    .line 170
    move-result-object v9

    .line 171
    invoke-interface {v8, v10, v2, v9}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 172
    .line 173
    .line 174
    iget-object v8, p0, Lols;->g:Lazq;

    .line 175
    .line 176
    invoke-virtual {v8, v2}, Lazq;->remove(Ljava/lang/Object;)Z

    .line 177
    .line 178
    .line 179
    invoke-virtual {v7, v2}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 180
    .line 181
    .line 182
    iget-object v7, p0, Lols;->i:Lazo;

    .line 183
    .line 184
    invoke-virtual {v7, v2}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 185
    .line 186
    .line 187
    goto :goto_1

    .line 188
    :cond_3
    move v6, v12

    .line 189
    :goto_1
    if-eq v6, v5, :cond_4

    .line 190
    .line 191
    if-ne v6, v3, :cond_7

    .line 192
    .line 193
    :cond_4
    iget-object v3, p0, Lols;->i:Lazo;

    .line 194
    .line 195
    invoke-virtual {v3, v2}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 196
    .line 197
    .line 198
    move-result-object v7

    .line 199
    check-cast v7, Ljava/lang/Runnable;

    .line 200
    .line 201
    if-eqz v7, :cond_5

    .line 202
    .line 203
    sget-object v8, Lnqi;->b:Lnqi;

    .line 204
    .line 205
    invoke-interface {v8, v7}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 206
    .line 207
    .line 208
    :cond_5
    iget-object v7, p0, Lols;->g:Lazq;

    .line 209
    .line 210
    invoke-virtual {v7, v2}, Lazq;->remove(Ljava/lang/Object;)Z

    .line 211
    .line 212
    .line 213
    iget-object v7, p0, Lols;->h:Lazo;

    .line 214
    .line 215
    invoke-virtual {v7, v2}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 216
    .line 217
    .line 218
    invoke-virtual {v3, v2}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 219
    .line 220
    .line 221
    if-ne v6, v5, :cond_6

    .line 222
    .line 223
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 224
    .line 225
    .line 226
    move-result-object v3

    .line 227
    check-cast v3, Lxhd;

    .line 228
    .line 229
    const-string v5, "com/google/android/libraries/inputmethod/featuresplit/ondemanddownload/OnDemandFeatureSplitDownloadModule"

    .line 230
    .line 231
    const-string v6, "onStateUpdate"

    .line 232
    .line 233
    const/16 v7, 0xc7

    .line 234
    .line 235
    invoke-interface {v3, v5, v6, v7, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 236
    .line 237
    .line 238
    move-result-object v3

    .line 239
    check-cast v3, Lxhd;

    .line 240
    .line 241
    iget v5, p1, Lwim;->c:I

    .line 242
    .line 243
    const-string v6, "%s download failed error code: %d"

    .line 244
    .line 245
    invoke-interface {v3, v6, v2, v5}, Lxhd;->G(Ljava/lang/String;Ljava/lang/Object;I)V

    .line 246
    .line 247
    .line 248
    goto :goto_2

    .line 249
    :cond_6
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 250
    .line 251
    .line 252
    move-result-object v3

    .line 253
    check-cast v3, Lxhd;

    .line 254
    .line 255
    const-string v5, "com/google/android/libraries/inputmethod/featuresplit/ondemanddownload/OnDemandFeatureSplitDownloadModule"

    .line 256
    .line 257
    const-string v6, "onStateUpdate"

    .line 258
    .line 259
    const/16 v7, 0xcb

    .line 260
    .line 261
    invoke-interface {v3, v5, v6, v7, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 262
    .line 263
    .line 264
    move-result-object v3

    .line 265
    check-cast v3, Lxhd;

    .line 266
    .line 267
    const-string v5, "%s download canceled"

    .line 268
    .line 269
    invoke-interface {v3, v5, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 270
    .line 271
    .line 272
    :cond_7
    :goto_2
    goto/16 :goto_0

    .line 273
    .line 274
    :cond_8
    if-eq v12, v6, :cond_9

    .line 275
    .line 276
    if-eq v12, v5, :cond_9

    .line 277
    .line 278
    if-ne v12, v3, :cond_a

    .line 279
    .line 280
    :cond_9
    iget-object v0, p0, Lols;->j:Lazo;

    .line 281
    .line 282
    invoke-virtual {p1}, Lwim;->c()Ljava/util/List;

    .line 283
    .line 284
    .line 285
    move-result-object p1

    .line 286
    invoke-virtual {v0, p1}, Lazo;->a(Ljava/util/Collection;)Z

    .line 287
    .line 288
    .line 289
    const/4 p1, 0x0

    .line 290
    iput-object p1, p0, Lols;->e:Lmgt;

    .line 291
    .line 292
    invoke-direct {p0}, Lols;->h()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 293
    .line 294
    .line 295
    :cond_a
    monitor-exit p0

    .line 296
    return-void

    .line 297
    :goto_3
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 298
    throw p1

    .line 299
    :catchall_0
    move-exception v0

    .line 300
    move-object p1, v0

    .line 301
    goto :goto_3
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 0

    .line 1
    const-string p0, "OnDemandFeatureSplitDownloadModule.onCreate"

    .line 2
    .line 3
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 p0, 0x0

    .line 7
    :try_start_0
    invoke-static {p1, p0}, Lwhh;->b(Landroid/content/Context;Z)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 8
    .line 9
    .line 10
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 11
    .line 12
    .line 13
    return-void

    .line 14
    :catchall_0
    move-exception p0

    .line 15
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 16
    .line 17
    .line 18
    throw p0
.end method

.method public final declared-synchronized gc()V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    const-string v0, "OnDemandFeatureSplitDownloadModule.onDestroy"

    .line 3
    .line 4
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 5
    .line 6
    .line 7
    :try_start_1
    iget-boolean v0, p0, Lols;->m:Z

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Lols;->d:Lwid;

    .line 12
    .line 13
    iget-object v1, p0, Lols;->k:Lwio;

    .line 14
    .line 15
    invoke-interface {v0, v1}, Lwid;->f(Lwio;)V

    .line 16
    .line 17
    .line 18
    const/4 v0, 0x0

    .line 19
    iput-boolean v0, p0, Lols;->m:Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 20
    .line 21
    :cond_0
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 22
    .line 23
    .line 24
    monitor-exit p0

    .line 25
    return-void

    .line 26
    :catchall_0
    move-exception v0

    .line 27
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 28
    .line 29
    .line 30
    throw v0

    .line 31
    :goto_0
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 32
    throw v0

    .line 33
    :catchall_1
    move-exception v0

    .line 34
    goto :goto_0
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "OnDemandFeatureSplitDownloadModule"

    .line 2
    .line 3
    return-object p0
.end method

.method public final supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
