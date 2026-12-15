.class public abstract Lcom/google/android/libraries/inputmethod/work/ImeCoroutineWorker;
.super Landroidx/work/CoroutineWorker;
.source "PG"


# instance fields
.field private final d:Lqhw;

.field private final e:Ljava/lang/String;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lqhw;Landroidx/work/WorkerParameters;Ljava/lang/String;)V
    .locals 1

    .line 1
    const-string v0, "appContext"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "metrics"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "params"

    .line 12
    .line 13
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string v0, "uniqueWorkName"

    .line 17
    .line 18
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    invoke-direct {p0, p1, p3}, Landroidx/work/CoroutineWorker;-><init>(Landroid/content/Context;Landroidx/work/WorkerParameters;)V

    .line 22
    .line 23
    .line 24
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/work/ImeCoroutineWorker;->d:Lqhw;

    .line 25
    .line 26
    iput-object p4, p0, Lcom/google/android/libraries/inputmethod/work/ImeCoroutineWorker;->e:Ljava/lang/String;

    .line 27
    .line 28
    return-void
.end method


# virtual methods
.method public final c(Lacvx;)Ljava/lang/Object;
    .locals 6

    .line 1
    instance-of v0, p1, Ltsj;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Ltsj;

    .line 7
    .line 8
    iget v1, v0, Ltsj;->d:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Ltsj;->d:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ltsj;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Ltsj;-><init>(Lcom/google/android/libraries/inputmethod/work/ImeCoroutineWorker;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Ltsj;->b:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Ltsj;->d:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    iget-wide v0, v0, Ltsj;->a:J

    .line 37
    .line 38
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 39
    .line 40
    .line 41
    goto :goto_1

    .line 42
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 43
    .line 44
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 45
    .line 46
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    throw p0

    .line 50
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/work/ImeCoroutineWorker;->e:Ljava/lang/String;

    .line 54
    .line 55
    invoke-static {p1}, Ltsp;->j(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 59
    .line 60
    .line 61
    move-result-wide v4

    .line 62
    :try_start_1
    iput-wide v4, v0, Ltsj;->a:J

    .line 63
    .line 64
    iput v3, v0, Ltsj;->d:I

    .line 65
    .line 66
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/work/ImeCoroutineWorker;->k(Lacvx;)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object p1
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    .line 70
    if-eq p1, v1, :cond_3

    .line 71
    .line 72
    move-wide v0, v4

    .line 73
    :goto_1
    :try_start_2
    check-cast p1, Lbou;

    .line 74
    .line 75
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/work/ImeCoroutineWorker;->e:Ljava/lang/String;

    .line 76
    .line 77
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 78
    .line 79
    .line 80
    move-result-wide v3

    .line 81
    sub-long/2addr v3, v0

    .line 82
    invoke-static {v3, v4}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 83
    .line 84
    .line 85
    move-result-object v3

    .line 86
    iget-object v4, p0, Lcom/google/android/libraries/inputmethod/work/ImeCoroutineWorker;->d:Lqhw;

    .line 87
    .line 88
    invoke-static {p0, v2, v3, p1, v4}, Ltsp;->k(Lcvx;Ljava/lang/String;Lj$/time/Duration;Lbou;Lqhw;)V
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0

    .line 89
    .line 90
    .line 91
    move-object v1, p1

    .line 92
    goto :goto_2

    .line 93
    :catch_0
    move-exception p1

    .line 94
    goto :goto_3

    .line 95
    :cond_3
    :goto_2
    return-object v1

    .line 96
    :catch_1
    move-exception p1

    .line 97
    move-wide v0, v4

    .line 98
    :goto_3
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/work/ImeCoroutineWorker;->e:Ljava/lang/String;

    .line 99
    .line 100
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 101
    .line 102
    .line 103
    move-result-wide v3

    .line 104
    sub-long/2addr v3, v0

    .line 105
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/work/ImeCoroutineWorker;->d:Lqhw;

    .line 106
    .line 107
    invoke-static {v3, v4}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 108
    .line 109
    .line 110
    move-result-object v1

    .line 111
    const/4 v3, 0x0

    .line 112
    invoke-static {p0, v2, v1, v3, v0}, Ltsp;->k(Lcvx;Ljava/lang/String;Lj$/time/Duration;Lbou;Lqhw;)V

    .line 113
    .line 114
    .line 115
    throw p1
.end method

.method public abstract k(Lacvx;)Ljava/lang/Object;
.end method
