.class public final Lfyr;
.super Luqu;
.source "PG"

# interfaces
.implements Lfyq;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Ljava/util/Set;

.field public final c:Ljava/util/List;

.field public final d:Ljava/util/List;

.field public final e:Landroid/app/Application;

.field private final f:Lqhw;

.field private final g:Ljava/util/concurrent/Executor;

.field private volatile h:I


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/ForegroundDownloadTrackerImpl"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfyr;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 3

    .line 1
    sget v0, Lqht;->a:I

    .line 2
    .line 3
    sget-object v0, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 4
    .line 5
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Lqhw;

    .line 10
    .line 11
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    const/16 v2, 0xa

    .line 16
    .line 17
    invoke-virtual {v1, v2}, Lnqa;->b(I)Lycf;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-direct {p0}, Luqu;-><init>()V

    .line 22
    .line 23
    .line 24
    new-instance v2, Ljava/util/HashSet;

    .line 25
    .line 26
    invoke-direct {v2}, Ljava/util/HashSet;-><init>()V

    .line 27
    .line 28
    .line 29
    invoke-static {v2}, Lj$/util/DesugarCollections;->synchronizedSet(Ljava/util/Set;)Ljava/util/Set;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    iput-object v2, p0, Lfyr;->b:Ljava/util/Set;

    .line 34
    .line 35
    new-instance v2, Ljava/util/ArrayList;

    .line 36
    .line 37
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 38
    .line 39
    .line 40
    invoke-static {v2}, Lj$/util/DesugarCollections;->synchronizedList(Ljava/util/List;)Ljava/util/List;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    iput-object v2, p0, Lfyr;->c:Ljava/util/List;

    .line 45
    .line 46
    new-instance v2, Ljava/util/ArrayList;

    .line 47
    .line 48
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 49
    .line 50
    .line 51
    invoke-static {v2}, Lj$/util/DesugarCollections;->synchronizedList(Ljava/util/List;)Ljava/util/List;

    .line 52
    .line 53
    .line 54
    move-result-object v2

    .line 55
    iput-object v2, p0, Lfyr;->d:Ljava/util/List;

    .line 56
    .line 57
    const/4 v2, -0x1

    .line 58
    iput v2, p0, Lfyr;->h:I

    .line 59
    .line 60
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    check-cast p1, Landroid/app/Application;

    .line 65
    .line 66
    iput-object p1, p0, Lfyr;->e:Landroid/app/Application;

    .line 67
    .line 68
    iput-object v0, p0, Lfyr;->f:Lqhw;

    .line 69
    .line 70
    iput-object v1, p0, Lfyr;->g:Ljava/util/concurrent/Executor;

    .line 71
    .line 72
    return-void
.end method

.method private final j(Luld;Z)V
    .locals 3

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string p1, "Unknown"

    .line 4
    .line 5
    goto :goto_0

    .line 6
    :cond_0
    invoke-virtual {p1}, Luld;->b()Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    :goto_0
    iget-object p0, p0, Lfyr;->f:Lqhw;

    .line 11
    .line 12
    sget-object v0, Lfzr;->b:Lfzr;

    .line 13
    .line 14
    invoke-static {p2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 15
    .line 16
    .line 17
    move-result-object p2

    .line 18
    const/4 v1, 0x2

    .line 19
    new-array v1, v1, [Ljava/lang/Object;

    .line 20
    .line 21
    const/4 v2, 0x0

    .line 22
    aput-object p1, v1, v2

    .line 23
    .line 24
    const/4 p1, 0x1

    .line 25
    aput-object p2, v1, p1

    .line 26
    .line 27
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    return-void
.end method

.method private final k(Luld;IZ)V
    .locals 3

    .line 1
    iget-object p0, p0, Lfyr;->e:Landroid/app/Application;

    .line 2
    .line 3
    const-string v0, "notification"

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Landroid/app/Application;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Landroid/app/NotificationManager;

    .line 10
    .line 11
    if-eqz v0, :cond_3

    .line 12
    .line 13
    if-nez p1, :cond_0

    .line 14
    .line 15
    const/4 p1, 0x0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    invoke-static {p0}, Lfyz;->a(Landroid/content/Context;)Lfza;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-virtual {p1}, Luld;->b()Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    invoke-interface {v1, p1}, Lfza;->q(Ljava/lang/String;)Lkso;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    :goto_0
    if-nez p3, :cond_1

    .line 30
    .line 31
    if-eqz p1, :cond_3

    .line 32
    .line 33
    :cond_1
    invoke-static {p0}, Lcom/google/android/apps/inputmethod/libs/dataservice/superpacks/SuperpacksForegroundTaskService;->b(Landroid/content/Context;)Lbjz;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    const/4 p3, 0x1

    .line 38
    if-eqz p1, :cond_2

    .line 39
    .line 40
    const/16 v1, 0x64

    .line 41
    .line 42
    const/4 v2, 0x0

    .line 43
    invoke-virtual {p0, v1, p2, v2}, Lbjz;->h(IIZ)V

    .line 44
    .line 45
    .line 46
    iget-object p1, p1, Lkso;->a:Landroid/content/Context;

    .line 47
    .line 48
    const v1, 0x7f1416c1

    .line 49
    .line 50
    .line 51
    invoke-virtual {p1, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    invoke-virtual {p0, p1}, Lbjz;->f(Ljava/lang/CharSequence;)V

    .line 56
    .line 57
    .line 58
    sget-object p1, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 59
    .line 60
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 61
    .line 62
    .line 63
    move-result-object p2

    .line 64
    new-array v1, p3, [Ljava/lang/Object;

    .line 65
    .line 66
    aput-object p2, v1, v2

    .line 67
    .line 68
    const-string p2, "%d%%"

    .line 69
    .line 70
    invoke-static {p1, p2, v1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    invoke-virtual {p0, p1}, Lbjz;->e(Ljava/lang/CharSequence;)V

    .line 75
    .line 76
    .line 77
    :cond_2
    invoke-virtual {p0}, Lbjz;->a()Landroid/app/Notification;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    invoke-virtual {v0, p3, p0}, Landroid/app/NotificationManager;->notify(ILandroid/app/Notification;)V

    .line 82
    .line 83
    .line 84
    :cond_3
    return-void
.end method

.method private final l(Lukd;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lfyr;->b:Ljava/util/Set;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method


# virtual methods
.method public final a()Z
    .locals 9

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x23

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-ge v0, v1, :cond_3

    .line 7
    .line 8
    sget-object v0, Lskm;->a:Lxhg;

    .line 9
    .line 10
    sget-boolean v0, Lnio;->b:Z

    .line 11
    .line 12
    if-nez v0, :cond_3

    .line 13
    .line 14
    invoke-static {}, Lrji;->c()Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-nez v0, :cond_0

    .line 19
    .line 20
    sget-object p0, Lfyr;->a:Lxhg;

    .line 21
    .line 22
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Lxhd;

    .line 27
    .line 28
    const/16 v0, 0x108

    .line 29
    .line 30
    const-string v1, "ForegroundDownloadTrackerImpl.java"

    .line 31
    .line 32
    const-string v3, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/ForegroundDownloadTrackerImpl"

    .line 33
    .line 34
    const-string v4, "canUseForegroundDownload"

    .line 35
    .line 36
    invoke-interface {p0, v3, v4, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    check-cast p0, Lxhd;

    .line 41
    .line 42
    const-string v0, "Foreground download is disabled since network is not available."

    .line 43
    .line 44
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_0
    iget-object p0, p0, Lfyr;->e:Landroid/app/Application;

    .line 49
    .line 50
    const/4 v0, 0x0

    .line 51
    invoke-static {p0, v0}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    const-string v0, "fg_failure_interval_start"

    .line 56
    .line 57
    invoke-virtual {p0, v0}, Lqzm;->al(Ljava/lang/String;)Z

    .line 58
    .line 59
    .line 60
    move-result v1

    .line 61
    const-wide/16 v3, 0x0

    .line 62
    .line 63
    if-eqz v1, :cond_1

    .line 64
    .line 65
    invoke-virtual {p0, v0, v3, v4}, Lcgm;->c(Ljava/lang/String;J)J

    .line 66
    .line 67
    .line 68
    move-result-wide v3

    .line 69
    :cond_1
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 70
    .line 71
    .line 72
    move-result-object v1

    .line 73
    invoke-virtual {v1}, Lj$/time/Instant;->toEpochMilli()J

    .line 74
    .line 75
    .line 76
    move-result-wide v5

    .line 77
    sub-long v3, v5, v3

    .line 78
    .line 79
    sget-object v1, Ljava/util/concurrent/TimeUnit;->HOURS:Ljava/util/concurrent/TimeUnit;

    .line 80
    .line 81
    const-wide/32 v7, 0x36ee80

    .line 82
    .line 83
    .line 84
    cmp-long v1, v3, v7

    .line 85
    .line 86
    const-string v3, "fg_download_failures"

    .line 87
    .line 88
    if-ltz v1, :cond_2

    .line 89
    .line 90
    invoke-virtual {p0, v0, v5, v6}, Lcgm;->h(Ljava/lang/String;J)V

    .line 91
    .line 92
    .line 93
    invoke-virtual {p0, v3, v2}, Lcgm;->g(Ljava/lang/String;I)V

    .line 94
    .line 95
    .line 96
    :cond_2
    invoke-virtual {p0, v3, v2}, Lcgm;->b(Ljava/lang/String;I)I

    .line 97
    .line 98
    .line 99
    move-result p0

    .line 100
    const/4 v0, 0x2

    .line 101
    if-ge p0, v0, :cond_3

    .line 102
    .line 103
    const/4 v2, 0x1

    .line 104
    :cond_3
    :goto_0
    return v2
.end method

.method public final c(Lukd;Ljava/lang/String;Luld;Ljava/lang/Throwable;)V
    .locals 2

    .line 1
    invoke-direct {p0, p1}, Lfyr;->l(Lukd;)Z

    .line 2
    .line 3
    .line 4
    move-result p2

    .line 5
    if-eqz p2, :cond_0

    .line 6
    .line 7
    iget-object p2, p0, Lfyr;->e:Landroid/app/Application;

    .line 8
    .line 9
    const/4 p4, 0x0

    .line 10
    invoke-static {p2, p4}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 11
    .line 12
    .line 13
    move-result-object p2

    .line 14
    const-string p4, "fg_download_failures"

    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    invoke-virtual {p2, p4, v0}, Lcgm;->b(Ljava/lang/String;I)I

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    add-int/lit8 v1, v1, 0x1

    .line 22
    .line 23
    invoke-virtual {p2, p4, v1}, Lcgm;->g(Ljava/lang/String;I)V

    .line 24
    .line 25
    .line 26
    iget-object p2, p0, Lfyr;->b:Ljava/util/Set;

    .line 27
    .line 28
    invoke-interface {p2, p1}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 29
    .line 30
    .line 31
    iget-object p2, p0, Lfyr;->c:Ljava/util/List;

    .line 32
    .line 33
    invoke-interface {p2, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    const/4 p1, -0x1

    .line 37
    iput p1, p0, Lfyr;->h:I

    .line 38
    .line 39
    invoke-direct {p0, p3, v0}, Lfyr;->j(Luld;Z)V

    .line 40
    .line 41
    .line 42
    :cond_0
    return-void
.end method

.method public final d(Lukd;Ljava/lang/String;Luld;JJ)V
    .locals 2

    .line 1
    invoke-direct {p0, p1}, Lfyr;->l(Lukd;)Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    const-wide/16 p1, 0x0

    .line 8
    .line 9
    cmp-long v0, p6, p1

    .line 10
    .line 11
    if-lez v0, :cond_0

    .line 12
    .line 13
    const-wide/16 v0, 0x64

    .line 14
    .line 15
    mul-long/2addr p4, v0

    .line 16
    div-long/2addr p4, p6

    .line 17
    invoke-static {v0, v1, p4, p5}, Ljava/lang/Math;->min(JJ)J

    .line 18
    .line 19
    .line 20
    move-result-wide p4

    .line 21
    invoke-static {p1, p2, p4, p5}, Ljava/lang/Math;->max(JJ)J

    .line 22
    .line 23
    .line 24
    move-result-wide p1

    .line 25
    long-to-int p1, p1

    .line 26
    iget p2, p0, Lfyr;->h:I

    .line 27
    .line 28
    if-eq p1, p2, :cond_0

    .line 29
    .line 30
    iput p1, p0, Lfyr;->h:I

    .line 31
    .line 32
    const/4 p2, 0x0

    .line 33
    invoke-direct {p0, p3, p1, p2}, Lfyr;->k(Luld;IZ)V

    .line 34
    .line 35
    .line 36
    :cond_0
    return-void
.end method

.method public final e(Lukd;Ljava/lang/String;Luld;JLukj;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lfyr;->l(Lukd;)Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    const/4 p1, -0x1

    .line 8
    iput p1, p0, Lfyr;->h:I

    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final f(Lukd;Ljava/lang/String;Luld;J)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lfyr;->l(Lukd;)Z

    .line 2
    .line 3
    .line 4
    move-result p2

    .line 5
    if-eqz p2, :cond_0

    .line 6
    .line 7
    iget-object p2, p0, Lfyr;->b:Ljava/util/Set;

    .line 8
    .line 9
    invoke-interface {p2, p1}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    iget-object p2, p0, Lfyr;->d:Ljava/util/List;

    .line 13
    .line 14
    invoke-interface {p2, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    const/4 p1, -0x1

    .line 18
    iput p1, p0, Lfyr;->h:I

    .line 19
    .line 20
    const/4 p1, 0x1

    .line 21
    invoke-direct {p0, p3, p1}, Lfyr;->j(Luld;Z)V

    .line 22
    .line 23
    .line 24
    :cond_0
    return-void
.end method

.method public final g(Lukd;Z)V
    .locals 7

    .line 1
    invoke-direct {p0, p1}, Lfyr;->l(Lukd;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    if-eqz p2, :cond_2

    .line 8
    .line 9
    invoke-static {}, Lrji;->c()Z

    .line 10
    .line 11
    .line 12
    move-result p2

    .line 13
    if-eqz p2, :cond_2

    .line 14
    .line 15
    check-cast p1, Luix;

    .line 16
    .line 17
    iget-object v4, p1, Luix;->a:Ljava/lang/String;

    .line 18
    .line 19
    iget-object p1, p1, Luix;->b:Ljava/lang/String;

    .line 20
    .line 21
    iget-object p2, p0, Lfyr;->e:Landroid/app/Application;

    .line 22
    .line 23
    const-string v0, "notification"

    .line 24
    .line 25
    invoke-virtual {p2, v0}, Landroid/app/Application;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    move-object v2, v0

    .line 30
    check-cast v2, Landroid/app/NotificationManager;

    .line 31
    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    invoke-static {p2}, Lfyz;->a(Landroid/content/Context;)Lfza;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-interface {v0, v4}, Lfza;->q(Ljava/lang/String;)Lkso;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    const-string v1, "updateNotificationWaitForWifi"

    .line 43
    .line 44
    if-nez v0, :cond_0

    .line 45
    .line 46
    sget-object p0, Lfyr;->a:Lxhg;

    .line 47
    .line 48
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    check-cast p0, Lxhd;

    .line 53
    .line 54
    const/16 p1, 0x16f

    .line 55
    .line 56
    const-string p2, "ForegroundDownloadTrackerImpl.java"

    .line 57
    .line 58
    const-string v0, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/ForegroundDownloadTrackerImpl"

    .line 59
    .line 60
    invoke-interface {p0, v0, v1, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    check-cast p0, Lxhd;

    .line 65
    .line 66
    const-string p1, "updateNotificationWaitForWifi() cannot find notification updater for superpack %s"

    .line 67
    .line 68
    invoke-interface {p0, p1, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 69
    .line 70
    .line 71
    goto :goto_1

    .line 72
    :cond_0
    invoke-static {p2}, Lcom/google/android/apps/inputmethod/libs/dataservice/superpacks/SuperpacksForegroundTaskService;->b(Landroid/content/Context;)Lbjz;

    .line 73
    .line 74
    .line 75
    move-result-object v3

    .line 76
    const-string p2, "speech-packs"

    .line 77
    .line 78
    invoke-virtual {v4, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 79
    .line 80
    .line 81
    move-result p2

    .line 82
    if-eqz p2, :cond_1

    .line 83
    .line 84
    iget-object p2, v0, Lkso;->a:Landroid/content/Context;

    .line 85
    .line 86
    const v1, 0x7f1416c1

    .line 87
    .line 88
    .line 89
    invoke-virtual {p2, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 90
    .line 91
    .line 92
    move-result-object v1

    .line 93
    const v5, 0x7f1416c2

    .line 94
    .line 95
    .line 96
    invoke-virtual {p2, v5}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 97
    .line 98
    .line 99
    move-result-object p2

    .line 100
    invoke-virtual {v3, v1}, Lbjz;->f(Ljava/lang/CharSequence;)V

    .line 101
    .line 102
    .line 103
    invoke-virtual {v3, p2}, Lbjz;->e(Ljava/lang/CharSequence;)V

    .line 104
    .line 105
    .line 106
    iget-object p2, v0, Lkso;->b:Lksp;

    .line 107
    .line 108
    iget-object v1, p2, Lksp;->c:Lfza;

    .line 109
    .line 110
    iget-object v5, p2, Lksp;->e:Ljava/lang/String;

    .line 111
    .line 112
    invoke-interface {v1, v5}, Lfza;->g(Ljava/lang/String;)Lycb;

    .line 113
    .line 114
    .line 115
    move-result-object v1

    .line 116
    new-instance v5, Livy;

    .line 117
    .line 118
    const/16 v6, 0x11

    .line 119
    .line 120
    invoke-direct {v5, p2, p1, v6}, Livy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 121
    .line 122
    .line 123
    iget-object p2, p2, Lksp;->d:Ljava/util/concurrent/Executor;

    .line 124
    .line 125
    invoke-static {v1, v5, p2}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 126
    .line 127
    .line 128
    move-result-object v1

    .line 129
    new-instance v5, Lfnx;

    .line 130
    .line 131
    const/16 v6, 0x14

    .line 132
    .line 133
    invoke-direct {v5, v0, p1, v3, v6}, Lfnx;-><init>(Lkso;Ljava/lang/String;Lbjz;I)V

    .line 134
    .line 135
    .line 136
    invoke-static {v1, v5, p2}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 137
    .line 138
    .line 139
    move-result-object p1

    .line 140
    goto :goto_0

    .line 141
    :cond_1
    sget-object p1, Lksp;->a:Lxhg;

    .line 142
    .line 143
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 144
    .line 145
    .line 146
    move-result-object p1

    .line 147
    check-cast p1, Lxhd;

    .line 148
    .line 149
    const/16 p2, 0x276

    .line 150
    .line 151
    const-string v0, "SpeechPackManager.java"

    .line 152
    .line 153
    const-string v5, "com/google/android/apps/inputmethod/libs/voiceime/backend/SpeechPackManager$SpeechpackNotificationUpdater"

    .line 154
    .line 155
    invoke-interface {p1, v5, v1, p2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 156
    .line 157
    .line 158
    move-result-object p1

    .line 159
    check-cast p1, Lxhd;

    .line 160
    .line 161
    const-string p2, "Provided superpack name %s does not match on-device superpack name"

    .line 162
    .line 163
    invoke-interface {p1, p2, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 164
    .line 165
    .line 166
    sget-object p1, Lybx;->a:Lycb;

    .line 167
    .line 168
    :goto_0
    new-instance v0, Lfir;

    .line 169
    .line 170
    const/4 v5, 0x2

    .line 171
    move-object v1, p0

    .line 172
    invoke-direct/range {v0 .. v5}, Lfir;-><init>(Lfyr;Landroid/app/NotificationManager;Lbjz;Ljava/lang/String;I)V

    .line 173
    .line 174
    .line 175
    iget-object p0, v1, Lfyr;->g:Ljava/util/concurrent/Executor;

    .line 176
    .line 177
    invoke-static {p1, v0, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 178
    .line 179
    .line 180
    :cond_2
    :goto_1
    return-void
.end method

.method public final h(Lukd;Z)V
    .locals 0

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Lfyr;->b:Ljava/util/Set;

    .line 4
    .line 5
    invoke-interface {p0, p1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final i(Ljava/lang/String;Luld;Lupm;J)V
    .locals 0

    .line 1
    const/4 p1, -0x1

    .line 2
    iput p1, p0, Lfyr;->h:I

    .line 3
    .line 4
    return-void
.end method

.method public final x(Lukd;Ljava/lang/String;Luld;J)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lfyr;->l(Lukd;)Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    const/4 p1, 0x0

    .line 8
    iput p1, p0, Lfyr;->h:I

    .line 9
    .line 10
    const/4 p2, 0x1

    .line 11
    invoke-direct {p0, p3, p1, p2}, Lfyr;->k(Luld;IZ)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method
