.class public final Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lgdx;


# static fields
.field static final LOAD_RETRY_BACKOFF:Lj$/time/Duration;

.field private static final logger:Lxhg;

.field private static volatile sharedInstance:Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;


# instance fields
.field private activeLoadFuture:Lycb;

.field private final clock:Lmph;

.field private final delegate:Lgdx;

.field private lastFailedLoadTime:Lj$/time/Duration;

.field private manifestVersionObserver:Lomf;

.field private final sequentialExecutor:Lycf;

.field private trimMemoryListener:Lqco;


# direct methods
.method public static synthetic $r8$lambda$ADzz1gZjrWPxkkqpaV93Mc0f7Vc(Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;Ljava/lang/Integer;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->lambda$initialize$0(Ljava/lang/Integer;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static synthetic $r8$lambda$VBaolPoNk2Nv0K53vfD_c8y85q0(Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;Z)Ljava/lang/Boolean;
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->lambda$loadLanguageIdentifierAsync$0(Z)Ljava/lang/Boolean;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public static synthetic $r8$lambda$x4PkWQPe2rtEAWEzdurlC3Hq86U(Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;Lomh;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->onManifestVersionUpdated(Lomh;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/keyboard/client/delight5/SharedLanguageIdentifier"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->logger:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0x1e

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->LOAD_RETRY_BACKOFF:Lj$/time/Duration;

    .line 16
    .line 17
    return-void
.end method

.method public constructor <init>(Lgdx;Lycf;)V
    .locals 1

    .line 11
    sget-object v0, Lnhz;->a:Lmph;

    invoke-direct {p0, p1, p2, v0}, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;-><init>(Lgdx;Lycf;Lmph;)V

    return-void
.end method

.method public constructor <init>(Lgdx;Lycf;Lmph;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->delegate:Lgdx;

    .line 5
    .line 6
    iput-object p2, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->sequentialExecutor:Lycf;

    .line 7
    .line 8
    iput-object p3, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->clock:Lmph;

    .line 9
    .line 10
    return-void
.end method

.method public static getInstance(Landroid/content/Context;)Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;
    .locals 6

    .line 1
    const-string v0, "SharedLanguageIdentifier.java"

    .line 2
    .line 3
    sget-object v1, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->sharedInstance:Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;

    .line 4
    .line 5
    if-nez v1, :cond_1

    .line 6
    .line 7
    const-class v2, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;

    .line 8
    .line 9
    monitor-enter v2

    .line 10
    :try_start_0
    sget-object v1, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->sharedInstance:Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;

    .line 11
    .line 12
    if-nez v1, :cond_0

    .line 13
    .line 14
    new-instance v1, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;

    .line 15
    .line 16
    new-instance v3, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;

    .line 17
    .line 18
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    const/4 v4, 0x0

    .line 23
    invoke-direct {v3, p0, v4}, Lcom/google/android/keyboard/client/delight5/LanguageIdentifier;-><init>(Landroid/content/Context;Z)V

    .line 24
    .line 25
    .line 26
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    invoke-virtual {p0}, Lnqa;->c()Lycf;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    sget-object v4, Lnhz;->a:Lmph;

    .line 35
    .line 36
    invoke-direct {v1, v3, p0, v4}, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;-><init>(Lgdx;Lycf;Lmph;)V

    .line 37
    .line 38
    .line 39
    invoke-virtual {v1}, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->initialize()V

    .line 40
    .line 41
    .line 42
    sput-object v1, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->sharedInstance:Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;

    .line 43
    .line 44
    sget-object p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->logger:Lxhg;

    .line 45
    .line 46
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    check-cast p0, Lxhd;

    .line 51
    .line 52
    const-string v3, "com/google/android/keyboard/client/delight5/SharedLanguageIdentifier"

    .line 53
    .line 54
    const-string v4, "getInstance"

    .line 55
    .line 56
    const/16 v5, 0x4c

    .line 57
    .line 58
    invoke-interface {p0, v3, v4, v5, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    check-cast p0, Lxhd;

    .line 63
    .line 64
    const-string v0, "SharedLanguageIdentifier %s is created"

    .line 65
    .line 66
    invoke-interface {p0, v0, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 67
    .line 68
    .line 69
    :cond_0
    monitor-exit v2

    .line 70
    goto :goto_1

    .line 71
    :goto_0
    monitor-exit v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 72
    throw p0

    .line 73
    :catchall_0
    move-exception p0

    .line 74
    goto :goto_0

    .line 75
    :cond_1
    :goto_1
    return-object v1
.end method

.method private isUpToDateModelLoaded()Z
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->delegate:Lgdx;

    .line 2
    .line 3
    invoke-interface {v0}, Lgdx;->isLanguageIdentifierLoaded()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    if-eqz v0, :cond_1

    .line 9
    .line 10
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->delegate:Lgdx;

    .line 11
    .line 12
    invoke-interface {p0}, Lgdx;->getCurrentModelVersion()I

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    if-lez p0, :cond_0

    .line 17
    .line 18
    invoke-static {}, Lgdz;->c()I

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-lt p0, v0, :cond_1

    .line 23
    .line 24
    :cond_0
    const/4 v1, 0x1

    .line 25
    :cond_1
    return v1
.end method

.method private synthetic lambda$initialize$0(Ljava/lang/Integer;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->maybeUnloadLangIdModel()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method private synthetic lambda$loadLanguageIdentifierAsync$0(Z)Ljava/lang/Boolean;
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->delegate:Lgdx;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Lgdx;->loadLanguageIdentifier(Z)Z

    .line 4
    .line 5
    .line 6
    move-result p1

    .line 7
    monitor-enter p0

    .line 8
    if-eqz p1, :cond_0

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    :try_start_0
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->clock:Lmph;

    .line 13
    .line 14
    invoke-interface {v0}, Lmph;->a()J

    .line 15
    .line 16
    .line 17
    move-result-wide v0

    .line 18
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    :goto_0
    iput-object v0, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->lastFailedLoadTime:Lj$/time/Duration;

    .line 23
    .line 24
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    return-object p0

    .line 30
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 31
    throw p1

    .line 32
    :catchall_0
    move-exception p1

    .line 33
    goto :goto_1
.end method

.method private onManifestVersionUpdated(Lomh;)V
    .locals 0

    .line 1
    monitor-enter p0

    .line 2
    const/4 p1, 0x0

    .line 3
    :try_start_0
    iput-object p1, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->lastFailedLoadTime:Lj$/time/Duration;

    .line 4
    .line 5
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 6
    iget-object p1, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->delegate:Lgdx;

    .line 7
    .line 8
    invoke-interface {p1}, Lgdx;->isLanguageIdentifierLoaded()Z

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    if-eqz p1, :cond_0

    .line 13
    .line 14
    const/4 p1, 0x1

    .line 15
    invoke-virtual {p0, p1}, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->loadLanguageIdentifierAsync(Z)Lycb;

    .line 16
    .line 17
    .line 18
    :cond_0
    return-void

    .line 19
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 20
    throw p1

    .line 21
    :catchall_0
    move-exception p1

    .line 22
    goto :goto_0
.end method

.method public static resetForTesting()V
    .locals 3

    .line 1
    const-class v0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-object v1, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->sharedInstance:Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    sput-object v2, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->sharedInstance:Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;

    .line 8
    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    invoke-virtual {v1}, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->shutdownForTesting()V

    .line 12
    .line 13
    .line 14
    :cond_0
    monitor-exit v0

    .line 15
    return-void

    .line 16
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 17
    throw v1

    .line 18
    :catchall_0
    move-exception v1

    .line 19
    goto :goto_0
.end method

.method public static setInstanceForTesting(Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;)V
    .locals 2

    .line 1
    const-class v0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-object v1, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->sharedInstance:Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;

    .line 5
    .line 6
    sput-object p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->sharedInstance:Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;

    .line 7
    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    if-eq v1, p0, :cond_0

    .line 11
    .line 12
    invoke-virtual {v1}, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->shutdownForTesting()V

    .line 13
    .line 14
    .line 15
    :cond_0
    monitor-exit v0

    .line 16
    return-void

    .line 17
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    throw p0

    .line 19
    :catchall_0
    move-exception p0

    .line 20
    goto :goto_0
.end method


# virtual methods
.method public close()V
    .locals 0

    .line 1
    return-void
.end method

.method public getCurrentModelVersion()I
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->delegate:Lgdx;

    .line 2
    .line 3
    invoke-interface {p0}, Lgdx;->getCurrentModelVersion()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public identifyLanguagesAndGetMap(Ljava/lang/String;)Ljava/util/Map;
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->delegate:Lgdx;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lgdx;->identifyLanguagesAndGetMap(Ljava/lang/String;)Ljava/util/Map;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public declared-synchronized initialize()V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->trimMemoryListener:Lqco;

    .line 3
    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    new-instance v0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier$$ExternalSyntheticLambda0;

    .line 7
    .line 8
    invoke-direct {v0, p0}, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier$$ExternalSyntheticLambda0;-><init>(Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;)V

    .line 9
    .line 10
    .line 11
    iget-object v1, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->sequentialExecutor:Lycf;

    .line 12
    .line 13
    invoke-static {v0, v1}, Lpjh;->n(Ljava/util/function/Consumer;Ljava/util/concurrent/Executor;)Lqco;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    iput-object v0, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->trimMemoryListener:Lqco;

    .line 18
    .line 19
    :cond_0
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->manifestVersionObserver:Lomf;

    .line 20
    .line 21
    if-nez v0, :cond_1

    .line 22
    .line 23
    new-instance v0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier$$ExternalSyntheticLambda1;

    .line 24
    .line 25
    invoke-direct {v0, p0}, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier$$ExternalSyntheticLambda1;-><init>(Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;)V

    .line 26
    .line 27
    .line 28
    iput-object v0, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->manifestVersionObserver:Lomf;

    .line 29
    .line 30
    sget-object v0, Lgbn;->d:Lomh;

    .line 31
    .line 32
    iget-object v1, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->manifestVersionObserver:Lomf;

    .line 33
    .line 34
    iget-object v2, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->sequentialExecutor:Lycf;

    .line 35
    .line 36
    invoke-interface {v0, v1, v2}, Lomh;->j(Lomf;Ljava/util/concurrent/Executor;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 37
    .line 38
    .line 39
    :cond_1
    monitor-exit p0

    .line 40
    return-void

    .line 41
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 42
    throw v0

    .line 43
    :catchall_0
    move-exception v0

    .line 44
    goto :goto_0
.end method

.method public isLanguageIdentifierLoaded()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->delegate:Lgdx;

    .line 2
    .line 3
    invoke-interface {p0}, Lgdx;->isLanguageIdentifierLoaded()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public loadLanguageIdentifier()Z
    .locals 1

    const/4 v0, 0x0

    .line 28
    invoke-virtual {p0, v0}, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->loadLanguageIdentifier(Z)Z

    move-result p0

    return p0
.end method

.method public loadLanguageIdentifier(Z)Z
    .locals 1

    .line 1
    invoke-direct {p0}, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->isUpToDateModelLoaded()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->delegate:Lgdx;

    .line 10
    .line 11
    invoke-interface {v0, p1}, Lgdx;->loadLanguageIdentifier(Z)Z

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    monitor-enter p0

    .line 16
    if-eqz p1, :cond_1

    .line 17
    .line 18
    const/4 v0, 0x0

    .line 19
    :try_start_0
    iput-object v0, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->lastFailedLoadTime:Lj$/time/Duration;

    .line 20
    .line 21
    :cond_1
    monitor-exit p0

    .line 22
    move p0, p1

    .line 23
    :goto_0
    return p0

    .line 24
    :goto_1
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    throw p1

    .line 26
    :catchall_0
    move-exception p1

    .line 27
    goto :goto_1
.end method

.method public declared-synchronized loadLanguageIdentifierAsync(Z)Lycb;
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-direct {p0}, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->isUpToDateModelLoaded()Z

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    sget-object p1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 9
    .line 10
    invoke-static {p1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 11
    .line 12
    .line 13
    move-result-object p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 14
    monitor-exit p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    :try_start_1
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->activeLoadFuture:Lycb;

    .line 17
    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-nez v0, :cond_1

    .line 25
    .line 26
    iget-object p1, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->activeLoadFuture:Lycb;

    .line 27
    .line 28
    invoke-static {p1}, Lxku;->aj(Lycb;)Lycb;

    .line 29
    .line 30
    .line 31
    move-result-object p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 32
    monitor-exit p0

    .line 33
    goto :goto_0

    .line 34
    :cond_1
    :try_start_2
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->clock:Lmph;

    .line 35
    .line 36
    invoke-interface {v0}, Lmph;->a()J

    .line 37
    .line 38
    .line 39
    move-result-wide v0

    .line 40
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    iget-object v1, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->lastFailedLoadTime:Lj$/time/Duration;

    .line 45
    .line 46
    if-eqz v1, :cond_2

    .line 47
    .line 48
    invoke-virtual {v0, v1}, Lj$/time/Duration;->minus(Lj$/time/Duration;)Lj$/time/Duration;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    sget-object v1, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->LOAD_RETRY_BACKOFF:Lj$/time/Duration;

    .line 53
    .line 54
    invoke-virtual {v0, v1}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 55
    .line 56
    .line 57
    move-result v0

    .line 58
    if-gez v0, :cond_2

    .line 59
    .line 60
    sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 61
    .line 62
    invoke-static {p1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 63
    .line 64
    .line 65
    move-result-object p1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 66
    monitor-exit p0

    .line 67
    goto :goto_0

    .line 68
    :cond_2
    :try_start_3
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->sequentialExecutor:Lycf;

    .line 69
    .line 70
    new-instance v1, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier$$ExternalSyntheticLambda2;

    .line 71
    .line 72
    invoke-direct {v1, p0, p1}, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier$$ExternalSyntheticLambda2;-><init>(Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;Z)V

    .line 73
    .line 74
    .line 75
    invoke-interface {v0, v1}, Lycf;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 76
    .line 77
    .line 78
    move-result-object p1

    .line 79
    iput-object p1, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->activeLoadFuture:Lycb;

    .line 80
    .line 81
    invoke-static {p1}, Lxku;->aj(Lycb;)Lycb;

    .line 82
    .line 83
    .line 84
    move-result-object p1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 85
    monitor-exit p0

    .line 86
    :goto_0
    return-object p1

    .line 87
    :goto_1
    :try_start_4
    monitor-exit p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 88
    throw p1

    .line 89
    :catchall_0
    move-exception p1

    .line 90
    goto :goto_1
.end method

.method public maybeUnloadLangIdModel()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    const/4 v0, 0x0

    .line 3
    :try_start_0
    iput-object v0, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->lastFailedLoadTime:Lj$/time/Duration;

    .line 4
    .line 5
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 6
    iget-object p0, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->delegate:Lgdx;

    .line 7
    .line 8
    invoke-interface {p0}, Lgdx;->maybeUnloadLangIdModel()V

    .line 9
    .line 10
    .line 11
    return-void

    .line 12
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 13
    throw v0

    .line 14
    :catchall_0
    move-exception v0

    .line 15
    goto :goto_0
.end method

.method public declared-synchronized shutdownForTesting()V
    .locals 7

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->activeLoadFuture:Lycb;

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->activeLoadFuture:Lycb;

    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 16
    .line 17
    .line 18
    :cond_0
    const/4 v0, 0x0

    .line 19
    iput-object v0, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->activeLoadFuture:Lycb;

    .line 20
    .line 21
    iput-object v0, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->lastFailedLoadTime:Lj$/time/Duration;

    .line 22
    .line 23
    iget-object v1, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->manifestVersionObserver:Lomf;

    .line 24
    .line 25
    if-eqz v1, :cond_1

    .line 26
    .line 27
    sget-object v1, Lgbn;->d:Lomh;

    .line 28
    .line 29
    iget-object v2, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->manifestVersionObserver:Lomf;

    .line 30
    .line 31
    invoke-interface {v1, v2}, Lomh;->k(Lomf;)V

    .line 32
    .line 33
    .line 34
    iput-object v0, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->manifestVersionObserver:Lomf;

    .line 35
    .line 36
    :cond_1
    iget-object v1, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->trimMemoryListener:Lqco;

    .line 37
    .line 38
    if-eqz v1, :cond_2

    .line 39
    .line 40
    invoke-virtual {v1}, Lqco;->e()V

    .line 41
    .line 42
    .line 43
    iput-object v0, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->trimMemoryListener:Lqco;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 44
    .line 45
    :cond_2
    :try_start_1
    iget-object v0, p0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->delegate:Lgdx;

    .line 46
    .line 47
    invoke-interface {v0}, Lgdx;->close()V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 48
    .line 49
    .line 50
    monitor-exit p0

    .line 51
    goto :goto_0

    .line 52
    :catch_0
    move-exception v0

    .line 53
    move-object v6, v0

    .line 54
    :try_start_2
    sget-object v0, Lcom/google/android/keyboard/client/delight5/SharedLanguageIdentifier;->logger:Lxhg;

    .line 55
    .line 56
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    const-string v1, "Failed to close delegate in shutdownForTesting"

    .line 61
    .line 62
    const-string v2, "com/google/android/keyboard/client/delight5/SharedLanguageIdentifier"

    .line 63
    .line 64
    const-string v3, "shutdownForTesting"

    .line 65
    .line 66
    const-string v5, "SharedLanguageIdentifier.java"

    .line 67
    .line 68
    const/16 v4, 0x114

    .line 69
    .line 70
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 71
    .line 72
    .line 73
    monitor-exit p0

    .line 74
    :goto_0
    return-void

    .line 75
    :goto_1
    :try_start_3
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 76
    throw v0

    .line 77
    :catchall_0
    move-exception v0

    .line 78
    goto :goto_1
.end method
