.class public final Luqn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lurb;


# static fields
.field public static final a:I

.field public static final b:I

.field public static final c:Lucg;


# instance fields
.field private final d:Luqk;

.field private final e:Landroid/app/job/JobScheduler;

.field private final f:Landroid/content/Context;

.field private final g:Ljava/lang/Class;

.field private final h:I

.field private final i:I


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    sget-object v0, Ljava/util/concurrent/TimeUnit;->HOURS:Ljava/util/concurrent/TimeUnit;

    .line 2
    .line 3
    const v0, 0xdbba00

    .line 4
    .line 5
    .line 6
    sput v0, Luqn;->a:I

    .line 7
    .line 8
    sget-object v0, Ljava/util/concurrent/TimeUnit;->HOURS:Ljava/util/concurrent/TimeUnit;

    .line 9
    .line 10
    const v0, 0x36ee80

    .line 11
    .line 12
    .line 13
    sput v0, Luqn;->b:I

    .line 14
    .line 15
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MINUTES:Ljava/util/concurrent/TimeUnit;

    .line 16
    .line 17
    new-instance v0, Luql;

    .line 18
    .line 19
    const/4 v1, 0x0

    .line 20
    invoke-direct {v0, v1}, Luql;-><init>(I)V

    .line 21
    .line 22
    .line 23
    new-instance v1, Lucg;

    .line 24
    .line 25
    const-wide/32 v2, 0x493e0

    .line 26
    .line 27
    .line 28
    invoke-direct {v1, v2, v3, v0}, Lucg;-><init>(JLuen;)V

    .line 29
    .line 30
    .line 31
    sput-object v1, Luqn;->c:Lucg;

    .line 32
    .line 33
    return-void
.end method

.method public constructor <init>(Luqm;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Luqk;

    .line 5
    .line 6
    iget v1, p1, Luqm;->f:I

    .line 7
    .line 8
    iget v2, p1, Luqm;->g:I

    .line 9
    .line 10
    invoke-direct {v0, v1, v2}, Luqk;-><init>(II)V

    .line 11
    .line 12
    .line 13
    iput-object v0, p0, Luqn;->d:Luqk;

    .line 14
    .line 15
    iget-object v0, p1, Luqm;->a:Landroid/app/job/JobScheduler;

    .line 16
    .line 17
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 18
    .line 19
    .line 20
    iput-object v0, p0, Luqn;->e:Landroid/app/job/JobScheduler;

    .line 21
    .line 22
    iget-object v0, p1, Luqm;->b:Landroid/content/Context;

    .line 23
    .line 24
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 25
    .line 26
    .line 27
    iput-object v0, p0, Luqn;->f:Landroid/content/Context;

    .line 28
    .line 29
    iget-object v0, p1, Luqm;->c:Ljava/lang/Class;

    .line 30
    .line 31
    iput-object v0, p0, Luqn;->g:Ljava/lang/Class;

    .line 32
    .line 33
    iget v0, p1, Luqm;->d:I

    .line 34
    .line 35
    iput v0, p0, Luqn;->h:I

    .line 36
    .line 37
    iget p1, p1, Luqm;->e:I

    .line 38
    .line 39
    iput p1, p0, Luqn;->i:I

    .line 40
    .line 41
    return-void
.end method


# virtual methods
.method public final a(Lukl;)V
    .locals 3

    .line 1
    invoke-virtual {p1}, Lukl;->b()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Luqn;->c:Lucg;

    .line 8
    .line 9
    invoke-virtual {p1}, Lukl;->a()Lukj;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-virtual {v0, v1}, Lucg;->v(Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    iget-object v0, p0, Luqn;->e:Landroid/app/job/JobScheduler;

    .line 17
    .line 18
    iget-object p0, p0, Luqn;->d:Luqk;

    .line 19
    .line 20
    invoke-virtual {p1}, Lukl;->a()Lukj;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    const/4 v2, 0x0

    .line 25
    invoke-virtual {p0, v1, v2}, Luqk;->a(Lukj;I)I

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    invoke-virtual {v0, v1}, Landroid/app/job/JobScheduler;->cancel(I)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {p1}, Lukl;->a()Lukj;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    const/4 v2, 0x1

    .line 37
    invoke-virtual {p0, v1, v2}, Luqk;->a(Lukj;I)I

    .line 38
    .line 39
    .line 40
    move-result v1

    .line 41
    invoke-virtual {v0, v1}, Landroid/app/job/JobScheduler;->cancel(I)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {p1}, Lukl;->a()Lukj;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    const/4 v1, 0x2

    .line 49
    invoke-virtual {p0, p1, v1}, Luqk;->a(Lukj;I)I

    .line 50
    .line 51
    .line 52
    move-result p0

    .line 53
    invoke-virtual {v0, p0}, Landroid/app/job/JobScheduler;->cancel(I)V

    .line 54
    .line 55
    .line 56
    :cond_0
    return-void
.end method

.method public final b()V
    .locals 1

    .line 1
    sget-object v0, Luqn;->c:Lucg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lucg;->w()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Luqn;->e:Landroid/app/job/JobScheduler;

    .line 7
    .line 8
    invoke-virtual {p0}, Landroid/app/job/JobScheduler;->cancelAll()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final synthetic c(Lukl;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final d(Lukl;I)V
    .locals 5

    .line 1
    invoke-virtual {p1}, Lukl;->b()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_4

    .line 6
    .line 7
    invoke-virtual {p1}, Lukl;->a()Lukj;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    if-nez p2, :cond_0

    .line 12
    .line 13
    sget-object p2, Luqn;->c:Lucg;

    .line 14
    .line 15
    new-instance v0, Lacjp;

    .line 16
    .line 17
    invoke-direct {v0, p0, p1}, Lacjp;-><init>(Luqn;Lukj;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p2, p1, v0}, Lucg;->z(Ljava/lang/Object;Lacjp;)Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-nez v0, :cond_1

    .line 25
    .line 26
    sget-object v0, Lujt;->a:Lxin;

    .line 27
    .line 28
    invoke-virtual {p2, p1}, Lucg;->u(Ljava/lang/Object;)I

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    invoke-virtual {p0, p1, p2}, Luqn;->f(Lukj;I)V

    .line 33
    .line 34
    .line 35
    :cond_1
    :goto_0
    iget-object p2, p0, Luqn;->d:Luqk;

    .line 36
    .line 37
    new-instance v0, Landroid/app/job/JobInfo$Builder;

    .line 38
    .line 39
    const/4 v1, 0x2

    .line 40
    invoke-virtual {p2, p1, v1}, Luqk;->a(Lukj;I)I

    .line 41
    .line 42
    .line 43
    move-result p2

    .line 44
    iget-object v2, p0, Luqn;->f:Landroid/content/Context;

    .line 45
    .line 46
    iget-object v3, p0, Luqn;->g:Ljava/lang/Class;

    .line 47
    .line 48
    new-instance v4, Landroid/content/ComponentName;

    .line 49
    .line 50
    invoke-direct {v4, v2, v3}, Landroid/content/ComponentName;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 51
    .line 52
    .line 53
    invoke-direct {v0, p2, v4}, Landroid/app/job/JobInfo$Builder;-><init>(ILandroid/content/ComponentName;)V

    .line 54
    .line 55
    .line 56
    check-cast p1, Luja;

    .line 57
    .line 58
    iget-boolean p2, p1, Luja;->b:Z

    .line 59
    .line 60
    invoke-virtual {v0, p2}, Landroid/app/job/JobInfo$Builder;->setRequiresCharging(Z)Landroid/app/job/JobInfo$Builder;

    .line 61
    .line 62
    .line 63
    move-result-object p2

    .line 64
    iget-boolean v0, p1, Luja;->a:Z

    .line 65
    .line 66
    const/4 v2, 0x1

    .line 67
    if-eq v2, v0, :cond_2

    .line 68
    .line 69
    move v1, v2

    .line 70
    :cond_2
    invoke-virtual {p2, v1}, Landroid/app/job/JobInfo$Builder;->setRequiredNetworkType(I)Landroid/app/job/JobInfo$Builder;

    .line 71
    .line 72
    .line 73
    move-result-object p2

    .line 74
    iget-boolean v0, p1, Luja;->c:Z

    .line 75
    .line 76
    invoke-virtual {p2, v0}, Landroid/app/job/JobInfo$Builder;->setRequiresDeviceIdle(Z)Landroid/app/job/JobInfo$Builder;

    .line 77
    .line 78
    .line 79
    move-result-object p2

    .line 80
    invoke-virtual {p2, v2}, Landroid/app/job/JobInfo$Builder;->setPersisted(Z)Landroid/app/job/JobInfo$Builder;

    .line 81
    .line 82
    .line 83
    move-result-object p2

    .line 84
    iget v0, p0, Luqn;->h:I

    .line 85
    .line 86
    iget v1, p0, Luqn;->i:I

    .line 87
    .line 88
    int-to-long v3, v0

    .line 89
    int-to-long v0, v1

    .line 90
    invoke-static {p2, v3, v4, v0, v1}, Lk$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/job/JobInfo$Builder;JJ)Landroid/app/job/JobInfo$Builder;

    .line 91
    .line 92
    .line 93
    iget-boolean p1, p1, Luja;->d:Z

    .line 94
    .line 95
    invoke-static {p2, p1}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/app/job/JobInfo$Builder;Z)Landroid/app/job/JobInfo$Builder;

    .line 96
    .line 97
    .line 98
    iget-object p0, p0, Luqn;->e:Landroid/app/job/JobScheduler;

    .line 99
    .line 100
    invoke-virtual {p2}, Landroid/app/job/JobInfo$Builder;->build()Landroid/app/job/JobInfo;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    invoke-virtual {p0, p1}, Landroid/app/job/JobScheduler;->schedule(Landroid/app/job/JobInfo;)I

    .line 105
    .line 106
    .line 107
    move-result p0

    .line 108
    if-ne p0, v2, :cond_3

    .line 109
    .line 110
    return-void

    .line 111
    :cond_3
    new-instance p0, Luqo;

    .line 112
    .line 113
    invoke-direct {p0}, Luqo;-><init>()V

    .line 114
    .line 115
    .line 116
    throw p0

    .line 117
    :cond_4
    new-instance p0, Ljava/lang/UnsupportedOperationException;

    .line 118
    .line 119
    const-string p1, "This scheduler does not support running in foreground"

    .line 120
    .line 121
    invoke-direct {p0, p1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 122
    .line 123
    .line 124
    throw p0
.end method

.method public final e(Lukl;)Z
    .locals 0

    .line 1
    invoke-virtual {p1}, Lukl;->b()Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method

.method public final f(Lukj;I)V
    .locals 7

    .line 1
    sget-object v0, Lujt;->a:Lxin;

    .line 2
    .line 3
    new-instance v0, Landroid/app/job/JobInfo$Builder;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    const/4 v2, 0x1

    .line 7
    if-nez p2, :cond_0

    .line 8
    .line 9
    move v3, v1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    move v3, v2

    .line 12
    :goto_0
    iget-object v4, p0, Luqn;->d:Luqk;

    .line 13
    .line 14
    invoke-virtual {v4, p1, v3}, Luqk;->a(Lukj;I)I

    .line 15
    .line 16
    .line 17
    move-result v3

    .line 18
    new-instance v4, Landroid/content/ComponentName;

    .line 19
    .line 20
    iget-object v5, p0, Luqn;->f:Landroid/content/Context;

    .line 21
    .line 22
    iget-object v6, p0, Luqn;->g:Ljava/lang/Class;

    .line 23
    .line 24
    invoke-direct {v4, v5, v6}, Landroid/content/ComponentName;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 25
    .line 26
    .line 27
    invoke-direct {v0, v3, v4}, Landroid/app/job/JobInfo$Builder;-><init>(ILandroid/content/ComponentName;)V

    .line 28
    .line 29
    .line 30
    int-to-long v3, p2

    .line 31
    const-wide/16 v5, 0x3e8

    .line 32
    .line 33
    mul-long/2addr v3, v5

    .line 34
    invoke-virtual {v0, v3, v4}, Landroid/app/job/JobInfo$Builder;->setMinimumLatency(J)Landroid/app/job/JobInfo$Builder;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    move-object v3, p1

    .line 39
    check-cast v3, Luja;

    .line 40
    .line 41
    iget-boolean v4, v3, Luja;->b:Z

    .line 42
    .line 43
    invoke-virtual {v0, v4}, Landroid/app/job/JobInfo$Builder;->setRequiresCharging(Z)Landroid/app/job/JobInfo$Builder;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    iget-boolean v4, v3, Luja;->c:Z

    .line 48
    .line 49
    invoke-virtual {v0, v4}, Landroid/app/job/JobInfo$Builder;->setRequiresDeviceIdle(Z)Landroid/app/job/JobInfo$Builder;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    iget-boolean v4, v3, Luja;->a:Z

    .line 54
    .line 55
    if-eq v2, v4, :cond_1

    .line 56
    .line 57
    move v4, v2

    .line 58
    goto :goto_1

    .line 59
    :cond_1
    const/4 v4, 0x2

    .line 60
    :goto_1
    invoke-virtual {v0, v4}, Landroid/app/job/JobInfo$Builder;->setRequiredNetworkType(I)Landroid/app/job/JobInfo$Builder;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    invoke-virtual {v0, v2}, Landroid/app/job/JobInfo$Builder;->setPersisted(Z)Landroid/app/job/JobInfo$Builder;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    iget-boolean v3, v3, Luja;->d:Z

    .line 69
    .line 70
    invoke-static {v0, v3}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/app/job/JobInfo$Builder;Z)Landroid/app/job/JobInfo$Builder;

    .line 71
    .line 72
    .line 73
    invoke-virtual {v0}, Landroid/app/job/JobInfo$Builder;->build()Landroid/app/job/JobInfo;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    iget-object p0, p0, Luqn;->e:Landroid/app/job/JobScheduler;

    .line 78
    .line 79
    invoke-virtual {p0, v0}, Landroid/app/job/JobScheduler;->schedule(Landroid/app/job/JobInfo;)I

    .line 80
    .line 81
    .line 82
    move-result p0

    .line 83
    if-ne p0, v2, :cond_2

    .line 84
    .line 85
    sget-object p0, Lujr;->a:Lujr;

    .line 86
    .line 87
    const-string v0, "scheduling"

    .line 88
    .line 89
    invoke-virtual {p0, v0}, Lujr;->b(Ljava/lang/String;)Lujm;

    .line 90
    .line 91
    .line 92
    move-result-object p0

    .line 93
    new-instance v0, Lukk;

    .line 94
    .line 95
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 96
    .line 97
    .line 98
    invoke-virtual {v0, v1}, Lukk;->b(Z)V

    .line 99
    .line 100
    .line 101
    iput-object p1, v0, Lukk;->a:Ljava/lang/Object;

    .line 102
    .line 103
    invoke-virtual {v0, v1}, Lukk;->b(Z)V

    .line 104
    .line 105
    .line 106
    invoke-virtual {v0}, Lukk;->a()Lukl;

    .line 107
    .line 108
    .line 109
    move-result-object p1

    .line 110
    invoke-virtual {p1}, Lukl;->toString()Ljava/lang/String;

    .line 111
    .line 112
    .line 113
    move-result-object p1

    .line 114
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 115
    .line 116
    .line 117
    move-result-object p2

    .line 118
    new-array v0, v2, [Ljava/lang/Object;

    .line 119
    .line 120
    aput-object p2, v0, v1

    .line 121
    .line 122
    const-string p2, "scheduled"

    .line 123
    .line 124
    invoke-interface {p0, p1, p2, v0}, Lujm;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 125
    .line 126
    .line 127
    return-void

    .line 128
    :cond_2
    new-instance p0, Luqo;

    .line 129
    .line 130
    invoke-direct {p0}, Luqo;-><init>()V

    .line 131
    .line 132
    .line 133
    throw p0
.end method
