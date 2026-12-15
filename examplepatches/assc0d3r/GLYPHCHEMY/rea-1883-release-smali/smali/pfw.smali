.class public final Lpfw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/io/Closeable;
.implements Lpfr;


# static fields
.field public static final a:Lomh;

.field static final b:Lomh;

.field static final c:Lomh;

.field static final d:Lomh;

.field public static final e:Lomh;

.field public static final f:Lomh;

.field private static final m:Lxhg;


# instance fields
.field public g:Z

.field final h:Lpgj;

.field public i:Lpfs;

.field public final j:Lpfe;

.field public final k:Lqhw;

.field public l:J

.field private final n:Lyce;

.field private final o:Ljava/util/function/Consumer;

.field private final p:[I


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/inputconnection/InputConnectionWrapper"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lpfw;->m:Lxhg;

    .line 8
    .line 9
    const-string v0, "support_send_meta_key_events_to_app"

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Lpfw;->a:Lomh;

    .line 17
    .line 18
    const-string v0, "wait_ic_call_timeout"

    .line 19
    .line 20
    const-wide/16 v1, 0xc8

    .line 21
    .line 22
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    sput-object v0, Lpfw;->b:Lomh;

    .line 27
    .line 28
    const-string v0, "wait_get_text_ic_call_timeout"

    .line 29
    .line 30
    const-wide/16 v1, 0x1f4

    .line 31
    .line 32
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    sput-object v0, Lpfw;->c:Lomh;

    .line 37
    .line 38
    const-string v0, "wait_long_ic_call_timeout"

    .line 39
    .line 40
    const-wide/16 v1, 0x3e8

    .line 41
    .line 42
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    sput-object v0, Lpfw;->d:Lomh;

    .line 47
    .line 48
    const-string v0, "get_text_ic_timeout_tolerant_times"

    .line 49
    .line 50
    const-wide/16 v1, -0x1

    .line 51
    .line 52
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    sput-object v0, Lpfw;->e:Lomh;

    .line 57
    .line 58
    const-string v0, "hide_text_view_selection_range_handles"

    .line 59
    .line 60
    const/4 v1, 0x1

    .line 61
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    sput-object v0, Lpfw;->f:Lomh;

    .line 66
    .line 67
    return-void
.end method

.method public constructor <init>(Lvvk;Lpkf;Ljava/util/function/Consumer;Lsqe;Lqhw;Lyce;Z)V
    .locals 6

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const-wide/16 v0, -0x1

    .line 5
    .line 6
    iput-wide v0, p0, Lpfw;->l:J

    .line 7
    .line 8
    const/4 v0, 0x1

    .line 9
    new-array v0, v0, [I

    .line 10
    .line 11
    iput-object v0, p0, Lpfw;->p:[I

    .line 12
    .line 13
    iput-object p6, p0, Lpfw;->n:Lyce;

    .line 14
    .line 15
    iput-object p5, p0, Lpfw;->k:Lqhw;

    .line 16
    .line 17
    new-instance v0, Lpgj;

    .line 18
    .line 19
    new-instance v3, Lpfv;

    .line 20
    .line 21
    invoke-direct {v3, p0}, Lpfv;-><init>(Lpfw;)V

    .line 22
    .line 23
    .line 24
    move-object v1, p1

    .line 25
    move-object v2, p2

    .line 26
    move-object v4, p5

    .line 27
    move v5, p7

    .line 28
    invoke-direct/range {v0 .. v5}, Lpgj;-><init>(Lvvk;Lpkf;Lpgf;Lqhw;Z)V

    .line 29
    .line 30
    .line 31
    iput-object v0, p0, Lpfw;->h:Lpgj;

    .line 32
    .line 33
    move-object v3, v0

    .line 34
    new-instance v0, Lpfp;

    .line 35
    .line 36
    iget-object v1, p0, Lpfw;->i:Lpfs;

    .line 37
    .line 38
    move-object v2, p4

    .line 39
    move-object v5, p6

    .line 40
    invoke-direct/range {v0 .. v5}, Lpfp;-><init>(Lpfs;Lsqe;Lpgj;Lqhw;Lyce;)V

    .line 41
    .line 42
    .line 43
    iput-object v0, p0, Lpfw;->j:Lpfe;

    .line 44
    .line 45
    iput-object p3, p0, Lpfw;->o:Ljava/util/function/Consumer;

    .line 46
    .line 47
    return-void
.end method

.method public static e(Lycb;Ljava/lang/Object;ZLqhw;I)Ljava/lang/Object;
    .locals 9

    .line 1
    sget-object v0, Lpfw;->b:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Long;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 10
    .line 11
    .line 12
    move-result-wide v5

    .line 13
    const/4 v7, 0x0

    .line 14
    const/4 v8, 0x0

    .line 15
    move-object v0, p0

    .line 16
    move-object v1, p1

    .line 17
    move v2, p2

    .line 18
    move-object v3, p3

    .line 19
    move v4, p4

    .line 20
    invoke-static/range {v0 .. v8}, Lpfw;->f(Lycb;Ljava/lang/Object;ZLqhw;IJLjava/lang/Runnable;Ljava/lang/Runnable;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    return-object p0
.end method

.method public static f(Lycb;Ljava/lang/Object;ZLqhw;IJLjava/lang/Runnable;Ljava/lang/Runnable;)Ljava/lang/Object;
    .locals 7

    .line 1
    :try_start_0
    const-string v0, "ICW.waitForInputConnectionFutureInternal"

    .line 2
    .line 3
    new-instance v1, Lrxm;

    .line 4
    .line 5
    invoke-direct {v1, v0}, Lrxm;-><init>(Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_0 .. :try_end_0} :catch_0

    .line 6
    .line 7
    .line 8
    :try_start_1
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 9
    .line 10
    invoke-interface {p0, p5, p6, v0}, Lycb;->get(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p5
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 14
    :try_start_2
    invoke-virtual {v1}, Lrxm;->close()V

    .line 15
    .line 16
    .line 17
    if-eqz p7, :cond_0

    .line 18
    .line 19
    invoke-interface {p7}, Ljava/lang/Runnable;->run()V
    :try_end_2
    .catch Ljava/lang/InterruptedException; {:try_start_2 .. :try_end_2} :catch_2
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_2 .. :try_end_2} :catch_1
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_2 .. :try_end_2} :catch_0

    .line 20
    .line 21
    .line 22
    :cond_0
    move-object p1, p5

    .line 23
    goto :goto_2

    .line 24
    :catchall_0
    move-exception v0

    .line 25
    move-object p5, v0

    .line 26
    :try_start_3
    invoke-virtual {v1}, Lrxm;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :catchall_1
    move-exception v0

    .line 31
    move-object p6, v0

    .line 32
    :try_start_4
    invoke-virtual {p5, p6}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 33
    .line 34
    .line 35
    :goto_0
    throw p5
    :try_end_4
    .catch Ljava/lang/InterruptedException; {:try_start_4 .. :try_end_4} :catch_2
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_4 .. :try_end_4} :catch_1
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_4 .. :try_end_4} :catch_0

    .line 36
    :catch_0
    move-exception v0

    .line 37
    goto :goto_1

    .line 38
    :catch_1
    move-exception v0

    .line 39
    goto :goto_1

    .line 40
    :catch_2
    move-exception v0

    .line 41
    :goto_1
    move-object p5, v0

    .line 42
    move-object v6, p5

    .line 43
    const/4 p5, 0x0

    .line 44
    if-eqz p2, :cond_1

    .line 45
    .line 46
    invoke-interface {p0, p5}, Lycb;->cancel(Z)Z

    .line 47
    .line 48
    .line 49
    :cond_1
    if-eqz p3, :cond_2

    .line 50
    .line 51
    sget-object p0, Lpfq;->b:Lpfq;

    .line 52
    .line 53
    invoke-static {p4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 54
    .line 55
    .line 56
    move-result-object p2

    .line 57
    const/4 p4, 0x1

    .line 58
    new-array p4, p4, [Ljava/lang/Object;

    .line 59
    .line 60
    aput-object p2, p4, p5

    .line 61
    .line 62
    invoke-interface {p3, p0, p4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    :cond_2
    sget-object p0, Lpfw;->m:Lxhg;

    .line 66
    .line 67
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    const/16 v4, 0x70c

    .line 72
    .line 73
    const-string v5, "InputConnectionWrapper.java"

    .line 74
    .line 75
    const-string v1, "Failed to get the input connection call\'s result."

    .line 76
    .line 77
    const-string v2, "com/google/android/libraries/inputmethod/inputconnection/InputConnectionWrapper"

    .line 78
    .line 79
    const-string v3, "waitForInputConnectionFutureInternal"

    .line 80
    .line 81
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 82
    .line 83
    .line 84
    if-eqz p8, :cond_3

    .line 85
    .line 86
    invoke-interface {p8}, Ljava/lang/Runnable;->run()V

    .line 87
    .line 88
    .line 89
    :cond_3
    :goto_2
    return-object p1
.end method

.method public static k(Lqhw;Lqif;J)V
    .locals 4

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-interface {p0, p1, p2, p3}, Lqhw;->p(Lqif;J)V

    .line 4
    .line 5
    .line 6
    :cond_0
    const-wide/16 v0, 0x64

    .line 7
    .line 8
    cmp-long p0, p2, v0

    .line 9
    .line 10
    if-lez p0, :cond_1

    .line 11
    .line 12
    sget-object p0, Lpfw;->m:Lxhg;

    .line 13
    .line 14
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    check-cast p0, Lxhd;

    .line 19
    .line 20
    const/16 v0, 0x6bc

    .line 21
    .line 22
    const-string v1, "InputConnectionWrapper.java"

    .line 23
    .line 24
    const-string v2, "com/google/android/libraries/inputmethod/inputconnection/InputConnectionWrapper"

    .line 25
    .line 26
    const-string v3, "recordDuration"

    .line 27
    .line 28
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Lxhd;

    .line 33
    .line 34
    const-string v0, "IPC %s took %d ms"

    .line 35
    .line 36
    invoke-interface {p0, v0, p1, p2, p3}, Lxhd;->H(Ljava/lang/String;Ljava/lang/Object;J)V

    .line 37
    .line 38
    .line 39
    :cond_1
    return-void
.end method

.method private static v(ILjava/lang/CharSequence;)Z
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    const/4 v1, 0x0

    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    if-ne v2, v0, :cond_0

    .line 10
    .line 11
    invoke-interface {p1, v1}, Ljava/lang/CharSequence;->charAt(I)C

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    move p1, v1

    .line 17
    :goto_0
    const/4 v2, 0x7

    .line 18
    if-lt p0, v2, :cond_1

    .line 19
    .line 20
    const/16 v2, 0x10

    .line 21
    .line 22
    if-gt p0, v2, :cond_1

    .line 23
    .line 24
    add-int/lit8 p1, p1, -0x30

    .line 25
    .line 26
    add-int/lit8 p0, p0, -0x7

    .line 27
    .line 28
    if-eq p1, p0, :cond_2

    .line 29
    .line 30
    :cond_1
    move v0, v1

    .line 31
    :cond_2
    return v0
.end method


# virtual methods
.method public final a(IIIIII)V
    .locals 9

    .line 1
    const-string v0, "InputConnectionWrapper.onUpdateSelection"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lpfw;->h:Lpgj;

    .line 7
    .line 8
    const-string p0, "InputContextChangeTracker.onUpdateSelection"

    .line 9
    .line 10
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 11
    .line 12
    .line 13
    :try_start_1
    invoke-static {p1, p2}, Ljava/lang/Math;->min(II)I

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    invoke-static {p1, p2}, Ljava/lang/Math;->max(II)I

    .line 18
    .line 19
    .line 20
    move-result v4

    .line 21
    invoke-static {p3, p4}, Ljava/lang/Math;->min(II)I

    .line 22
    .line 23
    .line 24
    move-result v5

    .line 25
    invoke-static {p3, p4}, Ljava/lang/Math;->max(II)I

    .line 26
    .line 27
    .line 28
    move-result v6

    .line 29
    invoke-static {p5, p6}, Ljava/lang/Math;->min(II)I

    .line 30
    .line 31
    .line 32
    move-result v7

    .line 33
    invoke-static {p5, p6}, Ljava/lang/Math;->max(II)I

    .line 34
    .line 35
    .line 36
    move-result v8

    .line 37
    const-string p0, "InputContextChangeTracker.java"

    .line 38
    .line 39
    iget-object p1, v0, Lpgj;->p:Lpgi;

    .line 40
    .line 41
    iget-object p2, v0, Lpgj;->q:Lpgi;

    .line 42
    .line 43
    new-instance p3, Lpgi;

    .line 44
    .line 45
    invoke-direct {p3, v5, v6}, Lpgi;-><init>(II)V

    .line 46
    .line 47
    .line 48
    iput-object p3, v0, Lpgj;->p:Lpgi;

    .line 49
    .line 50
    new-instance p3, Lpgi;

    .line 51
    .line 52
    invoke-direct {p3, v7, v8}, Lpgi;-><init>(II)V

    .line 53
    .line 54
    .line 55
    iput-object p3, v0, Lpgj;->q:Lpgi;

    .line 56
    .line 57
    iget-object p3, v0, Lpgj;->p:Lpgi;

    .line 58
    .line 59
    invoke-static {p3, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 60
    .line 61
    .line 62
    move-result p1

    .line 63
    if-eqz p1, :cond_0

    .line 64
    .line 65
    iget-object p1, v0, Lpgj;->q:Lpgi;

    .line 66
    .line 67
    invoke-static {p1, p2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 68
    .line 69
    .line 70
    move-result p1

    .line 71
    if-eqz p1, :cond_0

    .line 72
    .line 73
    sget-object p1, Lpgj;->a:Lxhg;

    .line 74
    .line 75
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 76
    .line 77
    .line 78
    move-result-object p1

    .line 79
    check-cast p1, Lxhd;

    .line 80
    .line 81
    const-string p2, "com/google/android/libraries/inputmethod/inputcontext/InputContextChangeTracker"

    .line 82
    .line 83
    const-string p3, "onUpdateSelectionInternal"

    .line 84
    .line 85
    const/16 p4, 0x22c

    .line 86
    .line 87
    invoke-interface {p1, p2, p3, p4, p0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    check-cast p0, Lxhd;

    .line 92
    .line 93
    const-string p1, "The selection has been notified, ignore the change"

    .line 94
    .line 95
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    goto/16 :goto_6

    .line 99
    .line 100
    :cond_0
    sub-int p0, v6, v5

    .line 101
    .line 102
    const/4 p1, 0x0

    .line 103
    if-ltz v7, :cond_1

    .line 104
    .line 105
    if-ltz v8, :cond_1

    .line 106
    .line 107
    sub-int p2, v8, v7

    .line 108
    .line 109
    goto :goto_0

    .line 110
    :cond_1
    move p2, p1

    .line 111
    :goto_0
    if-ltz v7, :cond_2

    .line 112
    .line 113
    if-ltz v8, :cond_2

    .line 114
    .line 115
    sub-int p3, v5, v7

    .line 116
    .line 117
    goto :goto_1

    .line 118
    :cond_2
    move p3, p1

    .line 119
    :goto_1
    if-ne v7, v8, :cond_3

    .line 120
    .line 121
    if-lez v8, :cond_3

    .line 122
    .line 123
    iget-object p1, v0, Lpgj;->j:Ljava/util/LinkedList;

    .line 124
    .line 125
    invoke-virtual {p1}, Ljava/util/LinkedList;->clear()V

    .line 126
    .line 127
    .line 128
    iput v5, v0, Lpgj;->m:I

    .line 129
    .line 130
    iput v6, v0, Lpgj;->n:I

    .line 131
    .line 132
    iput p2, v0, Lpgj;->k:I

    .line 133
    .line 134
    iput p3, v0, Lpgj;->l:I

    .line 135
    .line 136
    iput p0, v0, Lpgj;->o:I

    .line 137
    .line 138
    sget-object p0, Lpgb;->b:Lpgb;

    .line 139
    .line 140
    invoke-static {p0}, Lpgc;->a(Lpgb;)Lpgc;

    .line 141
    .line 142
    .line 143
    move-result-object v1

    .line 144
    const/4 v2, 0x0

    .line 145
    invoke-virtual/range {v0 .. v8}, Lpgj;->l(Lpgc;ZIIIIII)V

    .line 146
    .line 147
    .line 148
    goto/16 :goto_6

    .line 149
    .line 150
    :cond_3
    sget-object p4, Lpgb;->d:Lpgb;

    .line 151
    .line 152
    invoke-static {p4}, Lpgc;->a(Lpgb;)Lpgc;

    .line 153
    .line 154
    .line 155
    move-result-object p4

    .line 156
    const/4 p5, 0x1

    .line 157
    const/4 p6, -0x1

    .line 158
    if-ne v3, p6, :cond_4

    .line 159
    .line 160
    if-ne v4, p6, :cond_4

    .line 161
    .line 162
    iget-object p4, v0, Lpgj;->j:Ljava/util/LinkedList;

    .line 163
    .line 164
    invoke-virtual {p4}, Ljava/util/LinkedList;->clear()V

    .line 165
    .line 166
    .line 167
    sget-object p4, Lpgb;->b:Lpgb;

    .line 168
    .line 169
    invoke-static {p4}, Lpgc;->a(Lpgb;)Lpgc;

    .line 170
    .line 171
    .line 172
    move-result-object p4

    .line 173
    move-object v1, p4

    .line 174
    move v3, p6

    .line 175
    move v4, v3

    .line 176
    goto :goto_4

    .line 177
    :cond_4
    :goto_2
    iget-object p6, v0, Lpgj;->j:Ljava/util/LinkedList;

    .line 178
    .line 179
    invoke-virtual {p6}, Ljava/util/LinkedList;->isEmpty()Z

    .line 180
    .line 181
    .line 182
    move-result v1

    .line 183
    if-nez v1, :cond_8

    .line 184
    .line 185
    iget v1, v0, Lpgj;->r:I

    .line 186
    .line 187
    if-eqz v1, :cond_5

    .line 188
    .line 189
    invoke-virtual {p6}, Ljava/util/LinkedList;->size()I

    .line 190
    .line 191
    .line 192
    move-result v1

    .line 193
    if-eq v1, p5, :cond_8

    .line 194
    .line 195
    :cond_5
    invoke-virtual {p6}, Ljava/util/LinkedList;->poll()Ljava/lang/Object;

    .line 196
    .line 197
    .line 198
    move-result-object p6

    .line 199
    check-cast p6, Lpgh;

    .line 200
    .line 201
    if-eqz p6, :cond_7

    .line 202
    .line 203
    iget v1, p6, Lpgh;->c:I

    .line 204
    .line 205
    if-ne v1, v6, :cond_6

    .line 206
    .line 207
    iget v1, p6, Lpgh;->d:I

    .line 208
    .line 209
    if-ne v1, p0, :cond_6

    .line 210
    .line 211
    iget v1, p6, Lpgh;->f:I

    .line 212
    .line 213
    if-ne v1, p3, :cond_6

    .line 214
    .line 215
    iget v1, p6, Lpgh;->e:I

    .line 216
    .line 217
    if-ne v1, p2, :cond_6

    .line 218
    .line 219
    iget-object p4, p6, Lpgh;->b:Lpgc;

    .line 220
    .line 221
    invoke-virtual {p6}, Lpgh;->e()V

    .line 222
    .line 223
    .line 224
    goto :goto_3

    .line 225
    :cond_6
    invoke-virtual {p6}, Lpgh;->e()V

    .line 226
    .line 227
    .line 228
    :cond_7
    goto :goto_2

    .line 229
    :cond_8
    :goto_3
    move-object v1, p4

    .line 230
    :goto_4
    iput v5, v0, Lpgj;->m:I

    .line 231
    .line 232
    iput v6, v0, Lpgj;->n:I

    .line 233
    .line 234
    iput p2, v0, Lpgj;->k:I

    .line 235
    .line 236
    iput p3, v0, Lpgj;->l:I

    .line 237
    .line 238
    iput p0, v0, Lpgj;->o:I

    .line 239
    .line 240
    if-nez v5, :cond_a

    .line 241
    .line 242
    if-nez v6, :cond_9

    .line 243
    .line 244
    if-gtz v7, :cond_9

    .line 245
    .line 246
    if-gtz v8, :cond_9

    .line 247
    .line 248
    move v5, p1

    .line 249
    move v2, p5

    .line 250
    goto :goto_5

    .line 251
    :cond_9
    move v2, p1

    .line 252
    move v5, v2

    .line 253
    goto :goto_5

    .line 254
    :cond_a
    move v2, p1

    .line 255
    :goto_5
    invoke-virtual/range {v0 .. v8}, Lpgj;->l(Lpgc;ZIIIIII)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 256
    .line 257
    .line 258
    :goto_6
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 259
    .line 260
    .line 261
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 262
    .line 263
    .line 264
    return-void

    .line 265
    :catchall_0
    move-exception v0

    .line 266
    move-object p0, v0

    .line 267
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 268
    .line 269
    .line 270
    throw p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 271
    :catchall_1
    move-exception v0

    .line 272
    move-object p0, v0

    .line 273
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 274
    .line 275
    .line 276
    throw p0
.end method

.method final b(Lpgc;Lqey;I)I
    .locals 20

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    move-object/from16 v0, p2

    .line 6
    .line 7
    move/from16 v3, p3

    .line 8
    .line 9
    const-string v4, "InputConnectionWrapper.sendKeyData"

    .line 10
    .line 11
    invoke-static {v4}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    :try_start_0
    invoke-virtual {v1}, Lpfw;->c()Landroid/view/inputmethod/EditorInfo;

    .line 15
    .line 16
    .line 17
    move-result-object v4

    .line 18
    iget-object v5, v0, Lqey;->e:Ljava/lang/Object;

    .line 19
    .line 20
    instance-of v6, v5, Ljava/lang/CharSequence;

    .line 21
    .line 22
    if-eqz v6, :cond_0

    .line 23
    .line 24
    check-cast v5, Ljava/lang/CharSequence;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    const/4 v5, 0x0

    .line 28
    :goto_0
    iget v0, v0, Lqey;->c:I

    .line 29
    .line 30
    sget-object v6, Lqfa;->a:Lqez;

    .line 31
    .line 32
    invoke-static {v0}, Lqez;->e(I)Z

    .line 33
    .line 34
    .line 35
    move-result v6

    .line 36
    const/4 v8, 0x0

    .line 37
    if-eqz v6, :cond_1

    .line 38
    .line 39
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 40
    .line 41
    .line 42
    move-result v6

    .line 43
    if-nez v6, :cond_1e

    .line 44
    .line 45
    goto :goto_1

    .line 46
    :cond_1
    if-lez v0, :cond_1e

    .line 47
    .line 48
    :goto_1
    invoke-static {v4}, Lodi;->Y(Landroid/view/inputmethod/EditorInfo;)Z

    .line 49
    .line 50
    .line 51
    move-result v4

    .line 52
    const v6, -0x1000c2

    .line 53
    .line 54
    .line 55
    const/16 v9, 0x42

    .line 56
    .line 57
    const/16 v10, 0x3d

    .line 58
    .line 59
    const/4 v11, 0x1

    .line 60
    if-eqz v4, :cond_18

    .line 61
    .line 62
    const-string v4, "InputConnectionWrapper.sendKeyDataToTypeNullBox"

    .line 63
    .line 64
    invoke-static {v4}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_4

    .line 65
    .line 66
    .line 67
    :try_start_1
    iget-object v4, v1, Lpfw;->j:Lpfe;

    .line 68
    .line 69
    invoke-static {v0}, Lqez;->d(I)Z

    .line 70
    .line 71
    .line 72
    move-result v12

    .line 73
    if-eqz v12, :cond_2

    .line 74
    .line 75
    sget-object v1, Lpfw;->a:Lomh;

    .line 76
    .line 77
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    check-cast v1, Ljava/lang/Boolean;

    .line 82
    .line 83
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 84
    .line 85
    .line 86
    move-result v1

    .line 87
    if-nez v1, :cond_16

    .line 88
    .line 89
    sget-object v1, Lqfa;->e:Landroid/util/SparseIntArray;

    .line 90
    .line 91
    invoke-virtual {v1, v0}, Landroid/util/SparseIntArray;->get(I)I

    .line 92
    .line 93
    .line 94
    move-result v1

    .line 95
    or-int v5, v3, v1

    .line 96
    .line 97
    not-int v1, v1

    .line 98
    and-int/2addr v1, v3

    .line 99
    invoke-interface {v4, v2, v0, v5, v1}, Lpfe;->f(Lpgc;III)V

    .line 100
    .line 101
    .line 102
    goto/16 :goto_d

    .line 103
    .line 104
    :cond_2
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 105
    .line 106
    .line 107
    move-result v12

    .line 108
    if-nez v12, :cond_17

    .line 109
    .line 110
    if-eq v0, v10, :cond_17

    .line 111
    .line 112
    if-eq v0, v9, :cond_17

    .line 113
    .line 114
    and-int/2addr v3, v6

    .line 115
    invoke-static {v0, v5}, Lpfw;->v(ILjava/lang/CharSequence;)Z

    .line 116
    .line 117
    .line 118
    move-result v6

    .line 119
    if-eqz v6, :cond_3

    .line 120
    .line 121
    invoke-interface {v4, v2, v0, v3, v3}, Lpfe;->f(Lpgc;III)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 122
    .line 123
    .line 124
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_4

    .line 125
    .line 126
    .line 127
    move v8, v11

    .line 128
    goto/16 :goto_10

    .line 129
    .line 130
    :cond_3
    :try_start_3
    const-string v0, "InputConnectionWrapper.sendTextAsDownUpKeyEvents"

    .line 131
    .line 132
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 133
    .line 134
    .line 135
    :try_start_4
    invoke-interface {v5}, Ljava/lang/CharSequence;->length()I

    .line 136
    .line 137
    .line 138
    move-result v6

    .line 139
    move v9, v8

    .line 140
    move v10, v9

    .line 141
    :goto_2
    if-ge v9, v6, :cond_14

    .line 142
    .line 143
    invoke-interface {v5, v9}, Ljava/lang/CharSequence;->charAt(I)C

    .line 144
    .line 145
    .line 146
    move-result v12

    .line 147
    iget-object v13, v1, Lpfw;->p:[I

    .line 148
    .line 149
    aput v8, v13, v8

    .line 150
    .line 151
    const/16 v0, 0x61

    .line 152
    .line 153
    if-lt v12, v0, :cond_4

    .line 154
    .line 155
    const/16 v0, 0x7b

    .line 156
    .line 157
    if-ge v12, v0, :cond_4

    .line 158
    .line 159
    add-int/lit8 v12, v12, -0x44

    .line 160
    .line 161
    goto :goto_3

    .line 162
    :cond_4
    const/16 v0, 0x41

    .line 163
    .line 164
    if-lt v12, v0, :cond_5

    .line 165
    .line 166
    const/16 v0, 0x5b

    .line 167
    .line 168
    if-ge v12, v0, :cond_5

    .line 169
    .line 170
    aput v11, v13, v8

    .line 171
    .line 172
    add-int/lit8 v12, v12, -0x24

    .line 173
    .line 174
    goto :goto_3

    .line 175
    :cond_5
    const/16 v0, 0x30

    .line 176
    .line 177
    if-lt v12, v0, :cond_6

    .line 178
    .line 179
    const/16 v0, 0x3a

    .line 180
    .line 181
    if-ge v12, v0, :cond_6

    .line 182
    .line 183
    add-int/lit8 v12, v12, -0x29

    .line 184
    .line 185
    :goto_3
    move/from16 p3, v3

    .line 186
    .line 187
    move/from16 v18, v6

    .line 188
    .line 189
    goto/16 :goto_b

    .line 190
    .line 191
    :cond_6
    const-string v14, "KeyEventUtil.kt"

    .line 192
    .line 193
    sget-object v0, Lqfa;->d:Landroid/util/SparseIntArray;

    .line 194
    .line 195
    if-nez v0, :cond_10

    .line 196
    .line 197
    const-class v15, Lqfa;

    .line 198
    .line 199
    monitor-enter v15
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 200
    :try_start_5
    sget-object v16, Lqfa;->d:Landroid/util/SparseIntArray;
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 201
    .line 202
    if-nez v16, :cond_f

    .line 203
    .line 204
    :try_start_6
    invoke-static {}, Lqez;->b()Landroid/view/KeyCharacterMap;

    .line 205
    .line 206
    .line 207
    move-result-object v0

    .line 208
    if-nez v0, :cond_7

    .line 209
    .line 210
    const/16 v16, 0x0

    .line 211
    .line 212
    goto :goto_7

    .line 213
    :cond_7
    new-instance v7, Landroid/util/SparseIntArray;

    .line 214
    .line 215
    invoke-direct {v7}, Landroid/util/SparseIntArray;-><init>()V

    .line 216
    .line 217
    .line 218
    invoke-static {}, Landroid/view/KeyEvent;->getMaxKeyCode()I

    .line 219
    .line 220
    .line 221
    move-result v8
    :try_end_6
    .catch Ljava/lang/RuntimeException; {:try_start_6 .. :try_end_6} :catch_1
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 222
    :goto_4
    if-ge v11, v8, :cond_e

    .line 223
    .line 224
    move/from16 p3, v3

    .line 225
    .line 226
    const/16 v3, 0x1d

    .line 227
    .line 228
    if-lt v11, v3, :cond_8

    .line 229
    .line 230
    const/16 v3, 0x37

    .line 231
    .line 232
    if-lt v11, v3, :cond_9

    .line 233
    .line 234
    :cond_8
    const/16 v3, 0x90

    .line 235
    .line 236
    if-lt v11, v3, :cond_a

    .line 237
    .line 238
    const/16 v3, 0xa4

    .line 239
    .line 240
    if-ge v11, v3, :cond_a

    .line 241
    .line 242
    :cond_9
    move/from16 v18, v6

    .line 243
    .line 244
    goto :goto_6

    .line 245
    :cond_a
    move/from16 v18, v6

    .line 246
    .line 247
    const/4 v3, 0x1

    .line 248
    :try_start_7
    invoke-virtual {v0, v11, v3}, Landroid/view/KeyCharacterMap;->get(II)I

    .line 249
    .line 250
    .line 251
    move-result v6

    .line 252
    if-eqz v6, :cond_d

    .line 253
    .line 254
    const/high16 v3, -0x80000000

    .line 255
    .line 256
    and-int v19, v6, v3

    .line 257
    .line 258
    if-nez v19, :cond_d

    .line 259
    .line 260
    invoke-virtual {v7, v6}, Landroid/util/SparseIntArray;->get(I)I

    .line 261
    .line 262
    .line 263
    move-result v19

    .line 264
    if-gtz v19, :cond_b

    .line 265
    .line 266
    move/from16 v19, v3

    .line 267
    .line 268
    neg-int v3, v11

    .line 269
    invoke-virtual {v7, v6, v3}, Landroid/util/SparseIntArray;->put(II)V

    .line 270
    .line 271
    .line 272
    goto :goto_5

    .line 273
    :cond_b
    move/from16 v19, v3

    .line 274
    .line 275
    :goto_5
    const/4 v3, 0x7

    .line 276
    if-lt v11, v3, :cond_c

    .line 277
    .line 278
    const/16 v3, 0x11

    .line 279
    .line 280
    if-lt v11, v3, :cond_d

    .line 281
    .line 282
    :cond_c
    const/4 v3, 0x0

    .line 283
    invoke-virtual {v0, v11, v3}, Landroid/view/KeyCharacterMap;->get(II)I

    .line 284
    .line 285
    .line 286
    move-result v6

    .line 287
    if-eqz v6, :cond_d

    .line 288
    .line 289
    and-int v3, v6, v19

    .line 290
    .line 291
    if-nez v3, :cond_d

    .line 292
    .line 293
    invoke-virtual {v7, v6, v11}, Landroid/util/SparseIntArray;->put(II)V

    .line 294
    .line 295
    .line 296
    :cond_d
    :goto_6
    add-int/lit8 v11, v11, 0x1

    .line 297
    .line 298
    move/from16 v3, p3

    .line 299
    .line 300
    move/from16 v6, v18

    .line 301
    .line 302
    goto :goto_4

    .line 303
    :cond_e
    move-object/from16 v16, v7

    .line 304
    .line 305
    :goto_7
    move/from16 p3, v3

    .line 306
    .line 307
    move/from16 v18, v6

    .line 308
    .line 309
    sput-object v16, Lqfa;->d:Landroid/util/SparseIntArray;
    :try_end_7
    .catch Ljava/lang/RuntimeException; {:try_start_7 .. :try_end_7} :catch_0
    .catchall {:try_start_7 .. :try_end_7} :catchall_0

    .line 310
    .line 311
    goto :goto_9

    .line 312
    :catch_0
    move-exception v0

    .line 313
    goto :goto_8

    .line 314
    :catch_1
    move-exception v0

    .line 315
    move/from16 p3, v3

    .line 316
    .line 317
    move/from16 v18, v6

    .line 318
    .line 319
    :goto_8
    :try_start_8
    sget-object v3, Lqfa;->b:Lxhg;

    .line 320
    .line 321
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 322
    .line 323
    .line 324
    move-result-object v3

    .line 325
    check-cast v3, Lxhd;

    .line 326
    .line 327
    invoke-interface {v3, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 328
    .line 329
    .line 330
    move-result-object v0

    .line 331
    const-string v3, "com/google/android/libraries/inputmethod/metadata/KeyEventUtil$Companion"

    .line 332
    .line 333
    const-string v6, "getCharToKeyCodeMap$<anonymous>"

    .line 334
    .line 335
    const/16 v7, 0x159

    .line 336
    .line 337
    invoke-interface {v0, v3, v6, v7, v14}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 338
    .line 339
    .line 340
    move-result-object v0

    .line 341
    check-cast v0, Lxhd;

    .line 342
    .line 343
    const-string v3, "Error loading charToKeyCodeMap"

    .line 344
    .line 345
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_0

    .line 346
    .line 347
    .line 348
    goto :goto_9

    .line 349
    :cond_f
    move/from16 p3, v3

    .line 350
    .line 351
    move/from16 v18, v6

    .line 352
    .line 353
    :goto_9
    move-object/from16 v0, v16

    .line 354
    .line 355
    :try_start_9
    monitor-exit v15

    .line 356
    goto :goto_a

    .line 357
    :catchall_0
    move-exception v0

    .line 358
    monitor-exit v15

    .line 359
    throw v0

    .line 360
    :cond_10
    move/from16 p3, v3

    .line 361
    .line 362
    move/from16 v18, v6

    .line 363
    .line 364
    :goto_a
    if-eqz v0, :cond_11

    .line 365
    .line 366
    invoke-virtual {v0, v12}, Landroid/util/SparseIntArray;->get(I)I

    .line 367
    .line 368
    .line 369
    move-result v12

    .line 370
    if-gez v12, :cond_12

    .line 371
    .line 372
    const/4 v3, 0x0

    .line 373
    const/16 v17, 0x1

    .line 374
    .line 375
    aput v17, v13, v3

    .line 376
    .line 377
    neg-int v12, v12

    .line 378
    goto :goto_b

    .line 379
    :cond_11
    const/4 v12, 0x0

    .line 380
    :cond_12
    :goto_b
    if-eqz v12, :cond_13

    .line 381
    .line 382
    iget-object v0, v1, Lpfw;->p:[I

    .line 383
    .line 384
    const/4 v7, 0x0

    .line 385
    aget v0, v0, v7

    .line 386
    .line 387
    or-int v3, p3, v0

    .line 388
    .line 389
    invoke-interface {v4, v2, v12, v3, v3}, Lpfe;->f(Lpgc;III)V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_1

    .line 390
    .line 391
    .line 392
    add-int/lit8 v10, v10, 0x1

    .line 393
    .line 394
    goto :goto_c

    .line 395
    :cond_13
    const/4 v7, 0x0

    .line 396
    :goto_c
    add-int/lit8 v9, v9, 0x1

    .line 397
    .line 398
    move/from16 v3, p3

    .line 399
    .line 400
    move v8, v7

    .line 401
    move/from16 v6, v18

    .line 402
    .line 403
    const/4 v11, 0x1

    .line 404
    goto/16 :goto_2

    .line 405
    .line 406
    :cond_14
    move v7, v8

    .line 407
    :try_start_a
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 408
    .line 409
    .line 410
    if-nez v10, :cond_15

    .line 411
    .line 412
    invoke-virtual/range {p0 .. p1}, Lpfw;->r(Lpgc;)Z

    .line 413
    .line 414
    .line 415
    const/4 v3, 0x1

    .line 416
    invoke-interface {v4, v2, v5, v3}, Lpfe;->b(Lpgc;Ljava/lang/CharSequence;I)V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_2

    .line 417
    .line 418
    .line 419
    move v8, v7

    .line 420
    goto :goto_d

    .line 421
    :cond_15
    move v8, v10

    .line 422
    :cond_16
    :goto_d
    :try_start_b
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_4

    .line 423
    .line 424
    .line 425
    goto/16 :goto_10

    .line 426
    .line 427
    :catchall_1
    move-exception v0

    .line 428
    :try_start_c
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 429
    .line 430
    .line 431
    throw v0

    .line 432
    :cond_17
    move v7, v8

    .line 433
    invoke-interface {v4, v2, v0, v3, v3}, Lpfe;->f(Lpgc;III)V
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_2

    .line 434
    .line 435
    .line 436
    :try_start_d
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 437
    .line 438
    .line 439
    goto :goto_f

    .line 440
    :catchall_2
    move-exception v0

    .line 441
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 442
    .line 443
    .line 444
    throw v0

    .line 445
    :cond_18
    move v7, v8

    .line 446
    const-string v4, "InputConnectionWrapper.sendKeyDataToNormalBox"

    .line 447
    .line 448
    invoke-static {v4}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_4

    .line 449
    .line 450
    .line 451
    :try_start_e
    iget-object v4, v1, Lpfw;->j:Lpfe;

    .line 452
    .line 453
    invoke-static {v0}, Lqez;->d(I)Z

    .line 454
    .line 455
    .line 456
    move-result v8

    .line 457
    if-nez v8, :cond_1d

    .line 458
    .line 459
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 460
    .line 461
    .line 462
    move-result v8

    .line 463
    if-nez v8, :cond_1c

    .line 464
    .line 465
    if-eq v0, v10, :cond_1c

    .line 466
    .line 467
    if-eq v0, v9, :cond_1c

    .line 468
    .line 469
    and-int/2addr v3, v6

    .line 470
    invoke-virtual {v1}, Lpfw;->c()Landroid/view/inputmethod/EditorInfo;

    .line 471
    .line 472
    .line 473
    move-result-object v6

    .line 474
    if-eqz v6, :cond_19

    .line 475
    .line 476
    const-string v7, "com.samsung.android.snote"

    .line 477
    .line 478
    iget-object v6, v6, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 479
    .line 480
    invoke-static {v7, v6}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 481
    .line 482
    .line 483
    move-result v6

    .line 484
    if-nez v6, :cond_1a

    .line 485
    .line 486
    :cond_19
    invoke-static {v0, v5}, Lpfw;->v(ILjava/lang/CharSequence;)Z

    .line 487
    .line 488
    .line 489
    move-result v6

    .line 490
    if-eqz v6, :cond_1a

    .line 491
    .line 492
    invoke-interface {v4, v2, v0, v3, v3}, Lpfe;->f(Lpgc;III)V

    .line 493
    .line 494
    .line 495
    goto :goto_e

    .line 496
    :cond_1a
    const-string v3, " "

    .line 497
    .line 498
    invoke-virtual {v3, v5}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z

    .line 499
    .line 500
    .line 501
    move-result v3

    .line 502
    if-eqz v3, :cond_1b

    .line 503
    .line 504
    const/16 v3, 0x3e

    .line 505
    .line 506
    if-ne v0, v3, :cond_1b

    .line 507
    .line 508
    invoke-virtual/range {p0 .. p1}, Lpfw;->r(Lpgc;)Z

    .line 509
    .line 510
    .line 511
    const/4 v3, 0x1

    .line 512
    invoke-interface {v4, v2, v5, v3}, Lpfe;->b(Lpgc;Ljava/lang/CharSequence;I)V
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_3

    .line 513
    .line 514
    .line 515
    :goto_e
    :try_start_f
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_4

    .line 516
    .line 517
    .line 518
    const/4 v8, 0x1

    .line 519
    goto :goto_10

    .line 520
    :cond_1b
    :try_start_10
    invoke-virtual/range {p0 .. p1}, Lpfw;->r(Lpgc;)Z

    .line 521
    .line 522
    .line 523
    const/4 v3, 0x1

    .line 524
    invoke-interface {v4, v2, v5, v3}, Lpfe;->b(Lpgc;Ljava/lang/CharSequence;I)V

    .line 525
    .line 526
    .line 527
    invoke-interface {v5}, Ljava/lang/CharSequence;->length()I

    .line 528
    .line 529
    .line 530
    move-result v8
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_3

    .line 531
    :try_start_11
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_4

    .line 532
    .line 533
    .line 534
    goto :goto_10

    .line 535
    :cond_1c
    :try_start_12
    invoke-interface {v4, v2, v0, v3, v3}, Lpfe;->f(Lpgc;III)V
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_3

    .line 536
    .line 537
    .line 538
    :cond_1d
    :try_start_13
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_4

    .line 539
    .line 540
    .line 541
    :goto_f
    move v8, v7

    .line 542
    :cond_1e
    :goto_10
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 543
    .line 544
    .line 545
    return v8

    .line 546
    :catchall_3
    move-exception v0

    .line 547
    :try_start_14
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 548
    .line 549
    .line 550
    throw v0
    :try_end_14
    .catchall {:try_start_14 .. :try_end_14} :catchall_4

    .line 551
    :catchall_4
    move-exception v0

    .line 552
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 553
    .line 554
    .line 555
    throw v0
.end method

.method public final c()Landroid/view/inputmethod/EditorInfo;
    .locals 1

    .line 1
    const-string v0, "InputConnectionWrapper.getCurrentInputEditorInfo"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object p0, p0, Lpfw;->i:Lpfs;

    .line 7
    .line 8
    if-eqz p0, :cond_0

    .line 9
    .line 10
    invoke-interface {p0}, Lpfs;->getCurrentInputEditorInfo()Landroid/view/inputmethod/EditorInfo;

    .line 11
    .line 12
    .line 13
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x0

    .line 16
    :goto_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 17
    .line 18
    .line 19
    return-object p0

    .line 20
    :catchall_0
    move-exception p0

    .line 21
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 22
    .line 23
    .line 24
    throw p0
.end method

.method public final close()V
    .locals 0

    .line 1
    iget-object p0, p0, Lpfw;->n:Lyce;

    .line 2
    .line 3
    invoke-interface {p0}, Lyce;->shutdownNow()Ljava/util/List;

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final d()Landroid/view/inputmethod/InputConnection;
    .locals 0

    .line 1
    iget-object p0, p0, Lpfw;->i:Lpfs;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Lpfs;->getCurrentInputConnection()Landroid/view/inputmethod/InputConnection;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return-object p0
.end method

.method final g(Lpgc;)V
    .locals 1

    .line 1
    const-string v0, "InputConnectionWrapper.beginBatchEdit"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object p0, p0, Lpfw;->j:Lpfe;

    .line 7
    .line 8
    if-eqz p0, :cond_0

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    invoke-interface {p0, p1, v0}, Lpfe;->a(Lpgc;Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 12
    .line 13
    .line 14
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 15
    .line 16
    .line 17
    return-void

    .line 18
    :catchall_0
    move-exception p0

    .line 19
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 20
    .line 21
    .line 22
    throw p0
.end method

.method final h(Lpgc;)V
    .locals 1

    .line 1
    const-string v0, "InputConnectionWrapper.endBatchEdit"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object p0, p0, Lpfw;->j:Lpfe;

    .line 7
    .line 8
    if-eqz p0, :cond_0

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    invoke-interface {p0, p1, v0, v0, v0}, Lpfe;->m(Lpgc;Lqib;Lqif;Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 12
    .line 13
    .line 14
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 15
    .line 16
    .line 17
    return-void

    .line 18
    :catchall_0
    move-exception p0

    .line 19
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 20
    .line 21
    .line 22
    throw p0
.end method

.method public final i()V
    .locals 3

    .line 1
    sget-object v0, Lpgb;->b:Lpgb;

    .line 2
    .line 3
    new-instance v1, Lwza;

    .line 4
    .line 5
    const/4 v2, 0x4

    .line 6
    invoke-direct {v1, v2}, Lwza;-><init>(I)V

    .line 7
    .line 8
    .line 9
    invoke-static {v0, v1}, Lpjh;->k(Lpgb;Lwza;)Lpgc;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-virtual {p0, v0}, Lpfw;->r(Lpgc;)Z

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final j(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 12

    .line 1
    const-string v0, "InputConnectionWrapper.onStartInput"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    sget-object v0, Lpfw;->e:Lomh;

    .line 7
    .line 8
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    check-cast v0, Ljava/lang/Long;

    .line 13
    .line 14
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 15
    .line 16
    .line 17
    move-result-wide v0

    .line 18
    iput-wide v0, p0, Lpfw;->l:J

    .line 19
    .line 20
    iget-object v1, p0, Lpfw;->h:Lpgj;

    .line 21
    .line 22
    const-string v7, "InputContextChangeTracker.java"

    .line 23
    .line 24
    const-string v0, "InputContextChangeTracker.onStartInput"

    .line 25
    .line 26
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 27
    .line 28
    .line 29
    :try_start_1
    iget-object v0, v1, Lpgj;->j:Ljava/util/LinkedList;

    .line 30
    .line 31
    invoke-virtual {v0}, Ljava/util/LinkedList;->clear()V

    .line 32
    .line 33
    .line 34
    const/4 v9, 0x0

    .line 35
    iput-object v9, v1, Lpgj;->p:Lpgi;

    .line 36
    .line 37
    iput-object v9, v1, Lpgj;->q:Lpgi;

    .line 38
    .line 39
    const/4 v10, 0x0

    .line 40
    iput v10, v1, Lpgj;->k:I

    .line 41
    .line 42
    iput v10, v1, Lpgj;->l:I

    .line 43
    .line 44
    if-eqz p2, :cond_0

    .line 45
    .line 46
    iget v0, p2, Landroid/view/inputmethod/EditorInfo;->initialSelStart:I

    .line 47
    .line 48
    move-object v2, p2

    .line 49
    goto :goto_0

    .line 50
    :cond_0
    move-object v2, v9

    .line 51
    move v0, v10

    .line 52
    :goto_0
    iput v0, v1, Lpgj;->m:I

    .line 53
    .line 54
    if-eqz v2, :cond_1

    .line 55
    .line 56
    iget v0, v2, Landroid/view/inputmethod/EditorInfo;->initialSelEnd:I

    .line 57
    .line 58
    goto :goto_1

    .line 59
    :cond_1
    move v0, v10

    .line 60
    :goto_1
    iput v0, v1, Lpgj;->n:I

    .line 61
    .line 62
    iget v3, v1, Lpgj;->m:I

    .line 63
    .line 64
    sub-int/2addr v0, v3

    .line 65
    iput v0, v1, Lpgj;->o:I

    .line 66
    .line 67
    iput v10, v1, Lpgj;->r:I

    .line 68
    .line 69
    sget-object v0, Lpgj;->b:Lomh;

    .line 70
    .line 71
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    check-cast v0, Ljava/lang/Long;

    .line 76
    .line 77
    invoke-virtual {v0}, Ljava/lang/Long;->intValue()I

    .line 78
    .line 79
    .line 80
    move-result v0

    .line 81
    iput v0, v1, Lpgj;->d:I

    .line 82
    .line 83
    invoke-static {v2}, Lodi;->Q(Landroid/view/inputmethod/EditorInfo;)Z

    .line 84
    .line 85
    .line 86
    move-result v0

    .line 87
    iput-boolean v0, v1, Lpgj;->v:Z

    .line 88
    .line 89
    iget-object v3, v1, Lpgj;->f:Lpge;

    .line 90
    .line 91
    iput-boolean v0, v3, Lpge;->g:Z

    .line 92
    .line 93
    const/4 v11, 0x1

    .line 94
    if-eqz v2, :cond_6

    .line 95
    .line 96
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 97
    .line 98
    const/16 v3, 0x1e

    .line 99
    .line 100
    if-lt v0, v3, :cond_6

    .line 101
    .line 102
    if-eqz p3, :cond_2

    .line 103
    .line 104
    sget p3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 105
    .line 106
    const/16 v0, 0x1f

    .line 107
    .line 108
    if-lt p3, v0, :cond_6

    .line 109
    .line 110
    sget-object p3, Lpgj;->c:Lomh;

    .line 111
    .line 112
    invoke-interface {p3}, Lomh;->g()Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object p3

    .line 116
    check-cast p3, Ljava/lang/Boolean;

    .line 117
    .line 118
    invoke-virtual {p3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 119
    .line 120
    .line 121
    move-result p3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 122
    if-eqz p3, :cond_6

    .line 123
    .line 124
    :cond_2
    :try_start_2
    iget p3, v1, Lpgj;->d:I

    .line 125
    .line 126
    invoke-static {v2, p3, v11}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/EditorInfo;II)Ljava/lang/CharSequence;

    .line 127
    .line 128
    .line 129
    move-result-object p3

    .line 130
    invoke-static {v2, v11}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/EditorInfo;I)Ljava/lang/CharSequence;

    .line 131
    .line 132
    .line 133
    move-result-object v0

    .line 134
    iget v3, v1, Lpgj;->d:I

    .line 135
    .line 136
    invoke-static {v2, v3, v11}, Lqy$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/EditorInfo;II)Ljava/lang/CharSequence;

    .line 137
    .line 138
    .line 139
    move-result-object v3

    .line 140
    if-eqz p3, :cond_5

    .line 141
    .line 142
    if-eqz v3, :cond_5

    .line 143
    .line 144
    if-nez v0, :cond_3

    .line 145
    .line 146
    const-string v0, ""

    .line 147
    .line 148
    :cond_3
    iget v2, v2, Landroid/view/inputmethod/EditorInfo;->initialSelStart:I

    .line 149
    .line 150
    invoke-interface {p3}, Ljava/lang/CharSequence;->length()I

    .line 151
    .line 152
    .line 153
    move-result v4

    .line 154
    sub-int/2addr v2, v4

    .line 155
    const/4 v4, -0x1

    .line 156
    invoke-static {v2, v4}, Ljava/lang/Math;->max(II)I

    .line 157
    .line 158
    .line 159
    move-result v2

    .line 160
    invoke-interface {v3}, Ljava/lang/CharSequence;->length()I

    .line 161
    .line 162
    .line 163
    move-result v4

    .line 164
    iget v5, v1, Lpgj;->d:I

    .line 165
    .line 166
    if-lt v4, v5, :cond_4

    .line 167
    .line 168
    move v4, v11

    .line 169
    goto :goto_2

    .line 170
    :cond_4
    move v4, v10

    .line 171
    :goto_2
    invoke-static {p3, v3, v0, v2, v4}, Lpgo;->g(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;IZ)Lpgo;

    .line 172
    .line 173
    .line 174
    move-result-object p3

    .line 175
    iput-object p3, v1, Lpgj;->t:Lpgo;

    .line 176
    .line 177
    goto :goto_3

    .line 178
    :cond_5
    invoke-virtual {v1}, Lpgj;->s()V
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 179
    .line 180
    .line 181
    goto :goto_3

    .line 182
    :catch_0
    move-exception v0

    .line 183
    move-object p3, v0

    .line 184
    move-object v8, p3

    .line 185
    :try_start_3
    invoke-virtual {v1}, Lpgj;->s()V

    .line 186
    .line 187
    .line 188
    sget-object p3, Lpgj;->a:Lxhg;

    .line 189
    .line 190
    invoke-virtual {p3}, Lxgw;->c()Lxhu;

    .line 191
    .line 192
    .line 193
    move-result-object v2

    .line 194
    const-string v4, "com/google/android/libraries/inputmethod/inputcontext/InputContextChangeTracker"

    .line 195
    .line 196
    const-string v5, "onStartInput"

    .line 197
    .line 198
    const-string v3, "Failed to get initial text info."

    .line 199
    .line 200
    const/16 v6, 0x193

    .line 201
    .line 202
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 203
    .line 204
    .line 205
    goto :goto_3

    .line 206
    :cond_6
    invoke-virtual {v1}, Lpgj;->s()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 207
    .line 208
    .line 209
    :goto_3
    :try_start_4
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 210
    .line 211
    .line 212
    iget-object p3, p0, Lpfw;->j:Lpfe;

    .line 213
    .line 214
    move-object v0, p3

    .line 215
    check-cast v0, Lpfp;

    .line 216
    .line 217
    iput v10, v0, Lpfp;->q:I

    .line 218
    .line 219
    if-eqz p2, :cond_8

    .line 220
    .line 221
    move-object v0, p3

    .line 222
    check-cast v0, Lpfp;

    .line 223
    .line 224
    iget-object v0, v0, Lpfp;->p:Lyce;

    .line 225
    .line 226
    instance-of v1, v0, Lpfb;

    .line 227
    .line 228
    if-eqz v1, :cond_9

    .line 229
    .line 230
    check-cast v0, Lpfb;

    .line 231
    .line 232
    iget-object v1, p2, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 233
    .line 234
    invoke-virtual {p1}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 235
    .line 236
    .line 237
    move-result-object v2

    .line 238
    invoke-static {v1, v2}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 239
    .line 240
    .line 241
    move-result v1

    .line 242
    if-eqz v1, :cond_7

    .line 243
    .line 244
    invoke-virtual {v0, v11}, Lpfb;->a(Z)V

    .line 245
    .line 246
    .line 247
    goto :goto_4

    .line 248
    :cond_7
    invoke-virtual {v0, v10}, Lpfb;->a(Z)V

    .line 249
    .line 250
    .line 251
    goto :goto_4

    .line 252
    :cond_8
    move-object p2, v9

    .line 253
    :cond_9
    :goto_4
    if-eqz p2, :cond_c

    .line 254
    .line 255
    invoke-static {p2}, Lodi;->n(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 256
    .line 257
    .line 258
    move-result-object v0

    .line 259
    move-object v1, p3

    .line 260
    check-cast v1, Lpfp;

    .line 261
    .line 262
    iget-object v1, v1, Lpfp;->l:Lrfe;

    .line 263
    .line 264
    invoke-virtual {v1, v0}, Lrfh;->k(Ljava/lang/Object;)Z

    .line 265
    .line 266
    .line 267
    move-result v1

    .line 268
    invoke-static {p2}, Lodi;->ab(Landroid/view/inputmethod/EditorInfo;)Z

    .line 269
    .line 270
    .line 271
    move-result v2

    .line 272
    if-nez v2, :cond_a

    .line 273
    .line 274
    invoke-static {p2}, Lodi;->ac(Landroid/view/inputmethod/EditorInfo;)Z

    .line 275
    .line 276
    .line 277
    move-result v2

    .line 278
    if-nez v2, :cond_a

    .line 279
    .line 280
    invoke-static {p2}, Lodi;->ae(Landroid/view/inputmethod/EditorInfo;)Z

    .line 281
    .line 282
    .line 283
    move-result p2

    .line 284
    if-eqz p2, :cond_b

    .line 285
    .line 286
    :cond_a
    move v10, v11

    .line 287
    :cond_b
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 288
    .line 289
    .line 290
    move-result-object p1

    .line 291
    move-object p2, p3

    .line 292
    check-cast p2, Lpfp;

    .line 293
    .line 294
    iput-boolean v1, p2, Lpfp;->n:Z

    .line 295
    .line 296
    move-object p2, p3

    .line 297
    check-cast p2, Lpfp;

    .line 298
    .line 299
    iput-boolean v10, p2, Lpfp;->o:Z

    .line 300
    .line 301
    new-instance p2, Lpfl;

    .line 302
    .line 303
    move-object v1, p3

    .line 304
    check-cast v1, Lpfp;

    .line 305
    .line 306
    invoke-direct {p2, v1, v0, p1, v10}, Lpfl;-><init>(Lpfp;Ljava/lang/String;Landroid/content/Context;Z)V

    .line 307
    .line 308
    .line 309
    invoke-static {p2}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 310
    .line 311
    .line 312
    move-result-object p1

    .line 313
    check-cast p3, Lpfp;

    .line 314
    .line 315
    iput-object p1, p3, Lpfp;->m:Lwsj;

    .line 316
    .line 317
    goto :goto_5

    .line 318
    :cond_c
    move-object p1, p3

    .line 319
    check-cast p1, Lpfp;

    .line 320
    .line 321
    iput-object v9, p1, Lpfp;->m:Lwsj;

    .line 322
    .line 323
    move-object p1, p3

    .line 324
    check-cast p1, Lpfp;

    .line 325
    .line 326
    iput-boolean v11, p1, Lpfp;->n:Z

    .line 327
    .line 328
    check-cast p3, Lpfp;

    .line 329
    .line 330
    iput-boolean v10, p3, Lpfp;->o:Z

    .line 331
    .line 332
    :goto_5
    sget-object p1, Lpgb;->b:Lpgb;

    .line 333
    .line 334
    new-instance p2, Lwza;

    .line 335
    .line 336
    const/4 p3, 0x4

    .line 337
    invoke-direct {p2, p3}, Lwza;-><init>(I)V

    .line 338
    .line 339
    .line 340
    invoke-static {p1, p2}, Lpjh;->k(Lpgb;Lwza;)Lpgc;

    .line 341
    .line 342
    .line 343
    move-result-object p1

    .line 344
    invoke-virtual {p0, p1}, Lpfw;->r(Lpgc;)Z
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 345
    .line 346
    .line 347
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 348
    .line 349
    .line 350
    return-void

    .line 351
    :catchall_0
    move-exception v0

    .line 352
    move-object p0, v0

    .line 353
    :try_start_5
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 354
    .line 355
    .line 356
    throw p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 357
    :catchall_1
    move-exception v0

    .line 358
    move-object p0, v0

    .line 359
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 360
    .line 361
    .line 362
    throw p0
.end method

.method public final l(Lpgc;Ljava/lang/CharSequence;ILjava/lang/Object;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lpfw;->j:Lpfe;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez p3, :cond_0

    .line 5
    .line 6
    invoke-interface {v0, p1, p2, v1, p4}, Lpfe;->i(Lpgc;Ljava/lang/CharSequence;ILjava/lang/Object;)V

    .line 7
    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    :try_start_0
    invoke-interface {v0, p1, p2, p3, p4}, Lpfe;->i(Lpgc;Ljava/lang/CharSequence;ILjava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :catch_0
    invoke-interface {p2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object p2

    .line 18
    invoke-interface {v0, p1, p2, v1, p4}, Lpfe;->i(Lpgc;Ljava/lang/CharSequence;ILjava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    iget-object p0, p0, Lpfw;->k:Lqhw;

    .line 22
    .line 23
    sget-object p1, Lpfq;->a:Lpfq;

    .line 24
    .line 25
    invoke-static {p3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 26
    .line 27
    .line 28
    move-result-object p2

    .line 29
    const/4 p3, 0x1

    .line 30
    new-array p3, p3, [Ljava/lang/Object;

    .line 31
    .line 32
    aput-object p2, p3, v1

    .line 33
    .line 34
    invoke-interface {p0, p1, p3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    :goto_0
    return-void
.end method

.method public final m(Z)V
    .locals 3

    .line 1
    const-string v0, "InputConnectionWrapper.setImeConsumesInput"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object p0, p0, Lpfw;->j:Lpfe;

    .line 7
    .line 8
    move-object v0, p0

    .line 9
    check-cast v0, Lpfp;

    .line 10
    .line 11
    invoke-virtual {v0}, Lpfp;->n()Landroid/view/inputmethod/InputConnection;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 18
    .line 19
    const/16 v2, 0x1f

    .line 20
    .line 21
    if-lt v1, v2, :cond_0

    .line 22
    .line 23
    new-instance v1, Lefj;

    .line 24
    .line 25
    const/16 v2, 0xb

    .line 26
    .line 27
    invoke-direct {v1, v0, p1, v2}, Lefj;-><init>(Ljava/lang/Object;ZI)V

    .line 28
    .line 29
    .line 30
    check-cast p0, Lpfp;

    .line 31
    .line 32
    invoke-virtual {p0, v1}, Lpfp;->p(Ljava/lang/Runnable;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 33
    .line 34
    .line 35
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 36
    .line 37
    .line 38
    return-void

    .line 39
    :catchall_0
    move-exception p0

    .line 40
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 41
    .line 42
    .line 43
    throw p0
.end method

.method public final n(Lpfs;)V
    .locals 2

    .line 1
    const-string v0, "InputConnectionWrapper.setInputConnectionProvider"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lpfw;->i:Lpfs;

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-interface {v0}, Lpfs;->dU()V

    .line 11
    .line 12
    .line 13
    :cond_0
    iput-object p1, p0, Lpfw;->i:Lpfs;

    .line 14
    .line 15
    iget-object v0, p0, Lpfw;->j:Lpfe;

    .line 16
    .line 17
    move-object v1, v0

    .line 18
    check-cast v1, Lpfp;

    .line 19
    .line 20
    iput-object p1, v1, Lpfp;->g:Lpfs;

    .line 21
    .line 22
    check-cast v0, Lpfp;

    .line 23
    .line 24
    const/4 v1, 0x0

    .line 25
    iput v1, v0, Lpfp;->q:I

    .line 26
    .line 27
    if-eqz p1, :cond_1

    .line 28
    .line 29
    iget-object v0, p0, Lpfw;->o:Ljava/util/function/Consumer;

    .line 30
    .line 31
    invoke-interface {p1, p0, v0}, Lpfs;->dS(Lpfr;Ljava/util/function/Consumer;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 32
    .line 33
    .line 34
    :cond_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 35
    .line 36
    .line 37
    return-void

    .line 38
    :catchall_0
    move-exception p0

    .line 39
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 40
    .line 41
    .line 42
    throw p0
.end method

.method final o(Lpgc;II)V
    .locals 2

    .line 1
    const-string v0, "InputConnectionWrapper.setSelection"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object p0, p0, Lpfw;->j:Lpfe;

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    if-gez p3, :cond_0

    .line 10
    .line 11
    move p3, v0

    .line 12
    :cond_0
    if-gez p2, :cond_1

    .line 13
    .line 14
    move p2, v0

    .line 15
    :cond_1
    if-le p2, p3, :cond_2

    .line 16
    .line 17
    move v1, p3

    .line 18
    move p3, p2

    .line 19
    move p2, v1

    .line 20
    :cond_2
    invoke-interface {p0, p1, p2, p3}, Lpfe;->k(Lpgc;II)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 21
    .line 22
    .line 23
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 24
    .line 25
    .line 26
    return-void

    .line 27
    :catchall_0
    move-exception p0

    .line 28
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 29
    .line 30
    .line 31
    throw p0
.end method

.method public final p()V
    .locals 9

    .line 1
    const-string v0, "InputConnectionWrapper.startToTrackInputContext"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lpfw;->h:Lpgj;

    .line 7
    .line 8
    const-string p0, "InputContextChangeTracker.startToTrackInputContext"

    .line 9
    .line 10
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 11
    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    :try_start_1
    iput-boolean p0, v0, Lpgj;->s:Z

    .line 15
    .line 16
    iput-boolean p0, v0, Lpgj;->u:Z

    .line 17
    .line 18
    iget-object v1, v0, Lpgj;->e:Lpgg;

    .line 19
    .line 20
    iget-boolean v6, v0, Lpgj;->h:Z

    .line 21
    .line 22
    const/4 v7, 0x0

    .line 23
    if-eqz v6, :cond_0

    .line 24
    .line 25
    sget-object v2, Lpdp;->a:Lqpc;

    .line 26
    .line 27
    invoke-static {v2}, Lqpg;->f(Lqpc;)Z

    .line 28
    .line 29
    .line 30
    move-result v2

    .line 31
    if-nez v2, :cond_1

    .line 32
    .line 33
    :cond_0
    move p0, v7

    .line 34
    :cond_1
    iput-boolean p0, v1, Lpgg;->b:Z

    .line 35
    .line 36
    invoke-virtual {v0}, Lpgj;->x()V

    .line 37
    .line 38
    .line 39
    invoke-virtual {v0}, Lpgj;->s()V

    .line 40
    .line 41
    .line 42
    iget-object p0, v0, Lpgj;->j:Ljava/util/LinkedList;

    .line 43
    .line 44
    invoke-virtual {p0}, Ljava/util/LinkedList;->clear()V

    .line 45
    .line 46
    .line 47
    sget-object p0, Lpgb;->d:Lpgb;

    .line 48
    .line 49
    new-instance v1, Lwza;

    .line 50
    .line 51
    const/4 v8, 0x4

    .line 52
    invoke-direct {v1, v8}, Lwza;-><init>(I)V

    .line 53
    .line 54
    .line 55
    invoke-static {p0, v1}, Lpjh;->k(Lpgb;Lwza;)Lpgc;

    .line 56
    .line 57
    .line 58
    move-result-object v1

    .line 59
    iget v2, v0, Lpgj;->n:I

    .line 60
    .line 61
    iget v3, v0, Lpgj;->o:I

    .line 62
    .line 63
    iget v4, v0, Lpgj;->k:I

    .line 64
    .line 65
    iget v5, v0, Lpgj;->l:I

    .line 66
    .line 67
    invoke-virtual/range {v0 .. v5}, Lpgj;->t(Lpgc;IIII)V

    .line 68
    .line 69
    .line 70
    sget-object p0, Lpgb;->f:Lpgb;

    .line 71
    .line 72
    new-instance v1, Lwza;

    .line 73
    .line 74
    invoke-direct {v1, v8}, Lwza;-><init>(I)V

    .line 75
    .line 76
    .line 77
    const-string v2, "reload_sub_reason"

    .line 78
    .line 79
    sget-object v3, Lpfy;->a:Lpfy;

    .line 80
    .line 81
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 82
    .line 83
    .line 84
    invoke-static {p0, v1}, Lpjh;->k(Lpgb;Lwza;)Lpgc;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    invoke-virtual {v0, p0}, Lpgj;->k(Lpgc;)V

    .line 89
    .line 90
    .line 91
    if-eqz v6, :cond_2

    .line 92
    .line 93
    iget-object p0, v0, Lpgj;->w:Lqpd;

    .line 94
    .line 95
    if-nez p0, :cond_2

    .line 96
    .line 97
    new-instance p0, Lnuc;

    .line 98
    .line 99
    const/16 v1, 0xa

    .line 100
    .line 101
    invoke-direct {p0, v0, v1}, Lnuc;-><init>(Ljava/lang/Object;I)V

    .line 102
    .line 103
    .line 104
    new-instance v1, Lnuc;

    .line 105
    .line 106
    const/16 v2, 0xb

    .line 107
    .line 108
    invoke-direct {v1, v0, v2}, Lnuc;-><init>(Ljava/lang/Object;I)V

    .line 109
    .line 110
    .line 111
    sget-object v2, Lpdp;->a:Lqpc;

    .line 112
    .line 113
    sget-object v3, Lqpg;->a:Ljava/util/Map;

    .line 114
    .line 115
    new-instance v3, Lqpf;

    .line 116
    .line 117
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 118
    .line 119
    .line 120
    move-result-object v2

    .line 121
    invoke-direct {v3, v7, p0, v1, v2}, Lqpf;-><init>(ZLjava/lang/Runnable;Ljava/lang/Runnable;Ljava/lang/Class;)V

    .line 122
    .line 123
    .line 124
    iput-object v3, v0, Lpgj;->w:Lqpd;

    .line 125
    .line 126
    iget-object p0, v0, Lpgj;->w:Lqpd;

    .line 127
    .line 128
    sget-object v0, Lnqi;->a:Lnqi;

    .line 129
    .line 130
    invoke-virtual {p0, v0}, Lqpd;->e(Ljava/util/concurrent/Executor;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 131
    .line 132
    .line 133
    :cond_2
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 134
    .line 135
    .line 136
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 137
    .line 138
    .line 139
    return-void

    .line 140
    :catchall_0
    move-exception v0

    .line 141
    move-object p0, v0

    .line 142
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 143
    .line 144
    .line 145
    throw p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 146
    :catchall_1
    move-exception v0

    .line 147
    move-object p0, v0

    .line 148
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 149
    .line 150
    .line 151
    throw p0
.end method

.method public final q()V
    .locals 4

    .line 1
    const-string v0, "InputContextChangeTracker.stopTrackingInputContext"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lpfw;->h:Lpgj;

    .line 7
    .line 8
    :try_start_0
    iget-boolean v0, p0, Lpgj;->s:Z

    .line 9
    .line 10
    if-eqz v0, :cond_3

    .line 11
    .line 12
    iget-object v0, p0, Lpgj;->w:Lqpd;

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    invoke-virtual {v0}, Lqpd;->g()V

    .line 17
    .line 18
    .line 19
    const/4 v0, 0x0

    .line 20
    iput-object v0, p0, Lpgj;->w:Lqpd;

    .line 21
    .line 22
    :cond_0
    iget-object v0, p0, Lpgj;->e:Lpgg;

    .line 23
    .line 24
    const/4 v1, 0x0

    .line 25
    iput-boolean v1, v0, Lpgg;->b:Z

    .line 26
    .line 27
    iput-boolean v1, p0, Lpgj;->s:Z

    .line 28
    .line 29
    iput v1, p0, Lpgj;->i:I

    .line 30
    .line 31
    iget-object v0, p0, Lpgj;->f:Lpge;

    .line 32
    .line 33
    iget-object v2, v0, Lpge;->a:Landroid/text/Editable;

    .line 34
    .line 35
    invoke-interface {v2}, Landroid/text/Editable;->length()I

    .line 36
    .line 37
    .line 38
    move-result v3

    .line 39
    if-lez v3, :cond_1

    .line 40
    .line 41
    invoke-interface {v2}, Landroid/text/Editable;->clear()V

    .line 42
    .line 43
    .line 44
    invoke-virtual {v0}, Lpge;->d()V

    .line 45
    .line 46
    .line 47
    iput-boolean v1, v0, Lpge;->e:Z

    .line 48
    .line 49
    :cond_1
    iput-boolean v1, v0, Lpge;->f:Z

    .line 50
    .line 51
    invoke-virtual {v0}, Lpge;->f()Z

    .line 52
    .line 53
    .line 54
    iget-object p0, p0, Lpgj;->x:Lpkf;

    .line 55
    .line 56
    iget-boolean p0, p0, Lpkf;->a:Z

    .line 57
    .line 58
    if-eqz p0, :cond_2

    .line 59
    .line 60
    const-string p0, "InputContextNotification.notifyAppInputContextInvalid->NotificationCenter.notify"

    .line 61
    .line 62
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    new-instance v1, Lpgm;

    .line 67
    .line 68
    sget-object v2, Lpfx;->a:Lpfx;

    .line 69
    .line 70
    invoke-static {}, Lpgm;->c()Lpfx;

    .line 71
    .line 72
    .line 73
    move-result-object v3

    .line 74
    invoke-direct {v1, v2, v3}, Lpgm;-><init>(Lpfx;Lpfx;)V

    .line 75
    .line 76
    .line 77
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 78
    .line 79
    .line 80
    :try_start_1
    invoke-virtual {v0, v1}, Lqpm;->k(Lqph;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 81
    .line 82
    .line 83
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 84
    .line 85
    .line 86
    goto :goto_0

    .line 87
    :catchall_0
    move-exception p0

    .line 88
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 89
    .line 90
    .line 91
    throw p0

    .line 92
    :cond_2
    const-string p0, "InputContextNotification.notifyImeInputContextInvalid->NotificationCenter.notify"

    .line 93
    .line 94
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    new-instance v1, Lpgm;

    .line 99
    .line 100
    invoke-static {}, Lpgm;->a()Lpfx;

    .line 101
    .line 102
    .line 103
    move-result-object v2

    .line 104
    sget-object v3, Lpfx;->a:Lpfx;

    .line 105
    .line 106
    invoke-direct {v1, v2, v3}, Lpgm;-><init>(Lpfx;Lpfx;)V

    .line 107
    .line 108
    .line 109
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 110
    .line 111
    .line 112
    :try_start_3
    invoke-virtual {v0, v1}, Lqpm;->k(Lqph;)Z
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 113
    .line 114
    .line 115
    :try_start_4
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 116
    .line 117
    .line 118
    :cond_3
    :goto_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 119
    .line 120
    .line 121
    return-void

    .line 122
    :catchall_1
    move-exception p0

    .line 123
    :try_start_5
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 124
    .line 125
    .line 126
    throw p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 127
    :catchall_2
    move-exception p0

    .line 128
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 129
    .line 130
    .line 131
    throw p0
.end method

.method final r(Lpgc;)Z
    .locals 2

    .line 1
    iget-boolean v0, p0, Lpfw;->g:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Lpfw;->j:Lpfe;

    .line 7
    .line 8
    invoke-interface {v0, p1}, Lpfe;->e(Lpgc;)V

    .line 9
    .line 10
    .line 11
    iput-boolean v1, p0, Lpfw;->g:Z

    .line 12
    .line 13
    const/4 v1, 0x1

    .line 14
    :cond_0
    return v1
.end method

.method public final s(Lpgc;IILjava/lang/CharSequence;ZZ)Z
    .locals 28

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v0, Lpfw;->h:Lpgj;

    .line 6
    .line 7
    invoke-virtual {v2}, Lpgj;->h()Lpgi;

    .line 8
    .line 9
    .line 10
    move-result-object v3

    .line 11
    invoke-virtual {v2}, Lpgj;->g()Lpgi;

    .line 12
    .line 13
    .line 14
    move-result-object v4

    .line 15
    const/4 v5, 0x1

    .line 16
    const/4 v6, 0x0

    .line 17
    if-nez p2, :cond_2

    .line 18
    .line 19
    if-nez p3, :cond_1

    .line 20
    .line 21
    invoke-virtual {v3}, Lpgi;->b()Z

    .line 22
    .line 23
    .line 24
    move-result v7

    .line 25
    if-eqz v7, :cond_0

    .line 26
    .line 27
    invoke-virtual {v4}, Lpgi;->b()Z

    .line 28
    .line 29
    .line 30
    move-result v7

    .line 31
    if-eqz v7, :cond_0

    .line 32
    .line 33
    iget-object v0, v0, Lpfw;->j:Lpfe;

    .line 34
    .line 35
    invoke-static/range {p4 .. p4}, Lpjh;->bL(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    invoke-interface {v0, v1, v2, v5}, Lpfe;->b(Lpgc;Ljava/lang/CharSequence;I)V

    .line 40
    .line 41
    .line 42
    goto/16 :goto_6

    .line 43
    .line 44
    :cond_0
    move v7, v6

    .line 45
    move v8, v7

    .line 46
    goto :goto_0

    .line 47
    :cond_1
    move/from16 v8, p3

    .line 48
    .line 49
    move v7, v6

    .line 50
    goto :goto_0

    .line 51
    :cond_2
    move/from16 v7, p2

    .line 52
    .line 53
    move/from16 v8, p3

    .line 54
    .line 55
    :goto_0
    iget v9, v3, Lpgi;->a:I

    .line 56
    .line 57
    neg-int v10, v7

    .line 58
    int-to-long v10, v10

    .line 59
    int-to-long v12, v9

    .line 60
    add-long/2addr v10, v12

    .line 61
    const-wide/32 v12, 0x7fffffff

    .line 62
    .line 63
    .line 64
    cmp-long v10, v10, v12

    .line 65
    .line 66
    const v11, 0x7fffffff

    .line 67
    .line 68
    .line 69
    if-lez v10, :cond_3

    .line 70
    .line 71
    sub-int v7, v11, v9

    .line 72
    .line 73
    neg-int v7, v7

    .line 74
    :cond_3
    int-to-long v14, v8

    .line 75
    iget v3, v3, Lpgi;->b:I

    .line 76
    .line 77
    move v10, v11

    .line 78
    move-wide/from16 p2, v12

    .line 79
    .line 80
    int-to-long v11, v3

    .line 81
    add-long/2addr v14, v11

    .line 82
    cmp-long v11, v14, p2

    .line 83
    .line 84
    if-lez v11, :cond_4

    .line 85
    .line 86
    sub-int v8, v10, v3

    .line 87
    .line 88
    :cond_4
    sub-int/2addr v9, v7

    .line 89
    add-int/2addr v3, v8

    .line 90
    invoke-virtual {v2}, Lpgj;->d()I

    .line 91
    .line 92
    .line 93
    move-result v7

    .line 94
    invoke-static {v6, v7}, Ljava/lang/Math;->max(II)I

    .line 95
    .line 96
    .line 97
    move-result v7

    .line 98
    int-to-long v10, v8

    .line 99
    const-wide/16 v12, 0x0

    .line 100
    .line 101
    invoke-static {v10, v11, v12, v13}, Ljava/lang/Math;->max(JJ)J

    .line 102
    .line 103
    .line 104
    move-result-wide v10

    .line 105
    const-wide/32 v12, 0x1fffffff

    .line 106
    .line 107
    .line 108
    invoke-static {v12, v13, v10, v11}, Ljava/lang/Math;->min(JJ)J

    .line 109
    .line 110
    .line 111
    move-result-wide v10

    .line 112
    long-to-int v8, v10

    .line 113
    iget-boolean v10, v2, Lpgj;->s:Z

    .line 114
    .line 115
    if-eqz v10, :cond_6

    .line 116
    .line 117
    iget v10, v2, Lpgj;->i:I

    .line 118
    .line 119
    iget-object v11, v2, Lpgj;->f:Lpge;

    .line 120
    .line 121
    invoke-virtual {v11}, Lpge;->a()I

    .line 122
    .line 123
    .line 124
    move-result v12

    .line 125
    add-int/2addr v10, v12

    .line 126
    if-lez v8, :cond_5

    .line 127
    .line 128
    int-to-long v12, v7

    .line 129
    int-to-long v14, v10

    .line 130
    int-to-long v5, v8

    .line 131
    add-long/2addr v5, v12

    .line 132
    cmp-long v5, v5, v14

    .line 133
    .line 134
    if-lez v5, :cond_5

    .line 135
    .line 136
    iget-boolean v5, v11, Lpge;->f:Z

    .line 137
    .line 138
    if-nez v5, :cond_5

    .line 139
    .line 140
    iget-object v5, v2, Lpgj;->e:Lpgg;

    .line 141
    .line 142
    iget-boolean v6, v5, Lpgg;->b:Z

    .line 143
    .line 144
    if-nez v6, :cond_5

    .line 145
    .line 146
    const/4 v6, 0x0

    .line 147
    invoke-virtual {v5, v8, v6}, Lpgg;->b(II)Ljava/lang/CharSequence;

    .line 148
    .line 149
    .line 150
    move-result-object v5

    .line 151
    if-eqz v5, :cond_5

    .line 152
    .line 153
    invoke-interface {v5}, Ljava/lang/CharSequence;->length()I

    .line 154
    .line 155
    .line 156
    move-result v5

    .line 157
    int-to-long v5, v5

    .line 158
    add-long/2addr v12, v5

    .line 159
    move-wide/from16 v5, p2

    .line 160
    .line 161
    invoke-static {v12, v13, v5, v6}, Ljava/lang/Math;->min(JJ)J

    .line 162
    .line 163
    .line 164
    move-result-wide v5

    .line 165
    long-to-int v5, v5

    .line 166
    invoke-static {v10, v5}, Ljava/lang/Math;->max(II)I

    .line 167
    .line 168
    .line 169
    move-result v7

    .line 170
    goto :goto_1

    .line 171
    :cond_5
    move v7, v10

    .line 172
    goto :goto_1

    .line 173
    :cond_6
    iget v5, v2, Lpgj;->d:I

    .line 174
    .line 175
    invoke-static {v8, v5}, Ljava/lang/Math;->max(II)I

    .line 176
    .line 177
    .line 178
    move-result v5

    .line 179
    iget-object v6, v2, Lpgj;->e:Lpgg;

    .line 180
    .line 181
    const/4 v8, 0x0

    .line 182
    invoke-virtual {v6, v5, v8}, Lpgg;->b(II)Ljava/lang/CharSequence;

    .line 183
    .line 184
    .line 185
    move-result-object v5

    .line 186
    if-eqz v5, :cond_7

    .line 187
    .line 188
    int-to-long v6, v7

    .line 189
    invoke-interface {v5}, Ljava/lang/CharSequence;->length()I

    .line 190
    .line 191
    .line 192
    move-result v5

    .line 193
    int-to-long v10, v5

    .line 194
    add-long/2addr v6, v10

    .line 195
    const-wide/32 v10, 0x7fffffff

    .line 196
    .line 197
    .line 198
    invoke-static {v6, v7, v10, v11}, Ljava/lang/Math;->min(JJ)J

    .line 199
    .line 200
    .line 201
    move-result-wide v5

    .line 202
    long-to-int v7, v5

    .line 203
    :cond_7
    :goto_1
    if-lt v3, v9, :cond_8

    .line 204
    .line 205
    move v6, v9

    .line 206
    move v9, v3

    .line 207
    move v3, v6

    .line 208
    :cond_8
    const/4 v6, 0x0

    .line 209
    invoke-static {v3, v6, v7}, Lslw;->e(III)I

    .line 210
    .line 211
    .line 212
    move-result v3

    .line 213
    invoke-static {v9, v6, v7}, Lslw;->e(III)I

    .line 214
    .line 215
    .line 216
    move-result v5

    .line 217
    invoke-static/range {p4 .. p4}, Lpjh;->bL(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 218
    .line 219
    .line 220
    move-result-object v7

    .line 221
    invoke-virtual {v4}, Lpgi;->b()Z

    .line 222
    .line 223
    .line 224
    move-result v8

    .line 225
    const/4 v9, -0x1

    .line 226
    if-nez v8, :cond_b

    .line 227
    .line 228
    iget v8, v4, Lpgi;->a:I

    .line 229
    .line 230
    if-lt v8, v5, :cond_9

    .line 231
    .line 232
    sub-int/2addr v8, v5

    .line 233
    goto :goto_2

    .line 234
    :cond_9
    move v8, v9

    .line 235
    :goto_2
    iget v10, v4, Lpgi;->b:I

    .line 236
    .line 237
    if-gt v10, v3, :cond_a

    .line 238
    .line 239
    sub-int v9, v3, v10

    .line 240
    .line 241
    :cond_a
    move/from16 v27, v9

    .line 242
    .line 243
    move v9, v8

    .line 244
    move/from16 v8, v27

    .line 245
    .line 246
    goto :goto_3

    .line 247
    :cond_b
    move v8, v9

    .line 248
    :goto_3
    iget-object v10, v0, Lpfw;->j:Lpfe;

    .line 249
    .line 250
    iget-object v0, v0, Lpfw;->k:Lqhw;

    .line 251
    .line 252
    sget-object v11, Lpft;->k:Lpft;

    .line 253
    .line 254
    invoke-interface {v0, v11}, Lqhw;->e(Lqif;)Lqib;

    .line 255
    .line 256
    .line 257
    move-result-object v11

    .line 258
    const-string v12, "ICW.replaceText"

    .line 259
    .line 260
    invoke-interface {v10, v1, v12}, Lpfe;->a(Lpgc;Ljava/lang/String;)V

    .line 261
    .line 262
    .line 263
    :try_start_0
    move-object v0, v10

    .line 264
    check-cast v0, Lpfp;

    .line 265
    .line 266
    invoke-virtual {v0}, Lpfp;->n()Landroid/view/inputmethod/InputConnection;

    .line 267
    .line 268
    .line 269
    move-result-object v18

    .line 270
    if-nez v18, :cond_c

    .line 271
    .line 272
    move-object/from16 v21, v7

    .line 273
    .line 274
    const/4 v13, 0x1

    .line 275
    goto :goto_4

    .line 276
    :cond_c
    move-object v0, v10

    .line 277
    check-cast v0, Lpfp;

    .line 278
    .line 279
    iget-object v0, v0, Lpfp;->h:Lpgj;

    .line 280
    .line 281
    invoke-virtual {v0}, Lpgj;->f()I

    .line 282
    .line 283
    .line 284
    move-result v24

    .line 285
    invoke-virtual {v0}, Lpgj;->d()I

    .line 286
    .line 287
    .line 288
    move-result v25

    .line 289
    const-string v13, "InputContextChangeTracker.onReplaceText"

    .line 290
    .line 291
    invoke-static {v13}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 292
    .line 293
    .line 294
    :try_start_1
    invoke-virtual {v0, v1}, Lpgj;->v(Lpgc;)Z

    .line 295
    .line 296
    .line 297
    invoke-virtual {v0, v1, v3, v5}, Lpgj;->w(Lpgc;II)Z

    .line 298
    .line 299
    .line 300
    const/4 v13, 0x1

    .line 301
    invoke-virtual {v0, v1, v7, v13}, Lpgj;->y(Lpgc;Ljava/lang/CharSequence;I)V

    .line 302
    .line 303
    .line 304
    iget-boolean v14, v0, Lpgj;->s:Z

    .line 305
    .line 306
    if-eqz v14, :cond_d

    .line 307
    .line 308
    invoke-virtual {v0, v1}, Lpgj;->k(Lpgc;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 309
    .line 310
    .line 311
    :cond_d
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 312
    .line 313
    .line 314
    move-object v0, v10

    .line 315
    check-cast v0, Lpfp;

    .line 316
    .line 317
    iget-object v0, v0, Lpfp;->m:Lwsj;

    .line 318
    .line 319
    move-object v14, v10

    .line 320
    check-cast v14, Lpfp;

    .line 321
    .line 322
    iget-boolean v14, v14, Lpfp;->n:Z

    .line 323
    .line 324
    move-object v15, v10

    .line 325
    check-cast v15, Lpfp;

    .line 326
    .line 327
    iget-boolean v15, v15, Lpfp;->o:Z

    .line 328
    .line 329
    new-instance v16, Lpfk;

    .line 330
    .line 331
    move/from16 v26, p6

    .line 332
    .line 333
    move-object/from16 v17, v0

    .line 334
    .line 335
    move/from16 v19, v3

    .line 336
    .line 337
    move/from16 v20, v5

    .line 338
    .line 339
    move-object/from16 v21, v7

    .line 340
    .line 341
    move/from16 v22, v14

    .line 342
    .line 343
    move/from16 v23, v15

    .line 344
    .line 345
    invoke-direct/range {v16 .. v26}, Lpfk;-><init>(Lwsj;Landroid/view/inputmethod/InputConnection;IILjava/lang/CharSequence;ZZIIZ)V

    .line 346
    .line 347
    .line 348
    move-object/from16 v0, v16

    .line 349
    .line 350
    move-object v3, v10

    .line 351
    check-cast v3, Lpfp;

    .line 352
    .line 353
    invoke-virtual {v3, v0}, Lpfp;->p(Ljava/lang/Runnable;)V

    .line 354
    .line 355
    .line 356
    :goto_4
    if-eqz p5, :cond_11

    .line 357
    .line 358
    invoke-virtual {v2}, Lpgj;->h()Lpgi;

    .line 359
    .line 360
    .line 361
    move-result-object v0

    .line 362
    invoke-interface/range {v21 .. v21}, Ljava/lang/CharSequence;->length()I

    .line 363
    .line 364
    .line 365
    move-result v2

    .line 366
    if-ltz v9, :cond_e

    .line 367
    .line 368
    iget v0, v0, Lpgi;->b:I

    .line 369
    .line 370
    add-int/2addr v0, v9

    .line 371
    invoke-virtual {v4}, Lpgi;->a()I

    .line 372
    .line 373
    .line 374
    move-result v2

    .line 375
    add-int/2addr v2, v0

    .line 376
    invoke-interface {v10, v1, v0, v2}, Lpfe;->h(Lpgc;II)V

    .line 377
    .line 378
    .line 379
    goto :goto_5

    .line 380
    :cond_e
    if-ltz v8, :cond_f

    .line 381
    .line 382
    add-int/2addr v2, v8

    .line 383
    iget v0, v0, Lpgi;->b:I

    .line 384
    .line 385
    sub-int/2addr v0, v2

    .line 386
    invoke-virtual {v4}, Lpgi;->a()I

    .line 387
    .line 388
    .line 389
    move-result v2

    .line 390
    sub-int v2, v0, v2

    .line 391
    .line 392
    invoke-interface {v10, v1, v2, v0}, Lpfe;->h(Lpgc;II)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 393
    .line 394
    .line 395
    :cond_f
    :goto_5
    sget-object v0, Lpft;->l:Lpft;

    .line 396
    .line 397
    invoke-interface {v10, v1, v11, v0, v12}, Lpfe;->m(Lpgc;Lqib;Lqif;Ljava/lang/String;)V

    .line 398
    .line 399
    .line 400
    if-gez v9, :cond_10

    .line 401
    .line 402
    if-ltz v8, :cond_12

    .line 403
    .line 404
    :cond_10
    move v5, v13

    .line 405
    goto :goto_7

    .line 406
    :cond_11
    sget-object v0, Lpft;->l:Lpft;

    .line 407
    .line 408
    invoke-interface {v10, v1, v11, v0, v12}, Lpfe;->m(Lpgc;Lqib;Lqif;Ljava/lang/String;)V

    .line 409
    .line 410
    .line 411
    :cond_12
    :goto_6
    move v5, v6

    .line 412
    :goto_7
    return v5

    .line 413
    :catchall_0
    move-exception v0

    .line 414
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 415
    .line 416
    .line 417
    throw v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 418
    :catchall_1
    move-exception v0

    .line 419
    sget-object v2, Lpft;->l:Lpft;

    .line 420
    .line 421
    invoke-interface {v10, v1, v11, v2, v12}, Lpfe;->m(Lpgc;Lqib;Lqif;Ljava/lang/String;)V

    .line 422
    .line 423
    .line 424
    throw v0
.end method

.method public final t(ZZ)V
    .locals 6

    .line 1
    const-string v0, "InputConnectionWrapper.requestCursorUpdates"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lpfw;->j:Lpfe;

    .line 7
    .line 8
    sget-object v1, Lnhz;->a:Lmph;

    .line 9
    .line 10
    invoke-interface {v1}, Lmph;->d()Lj$/time/Duration;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    invoke-virtual {v2}, Lj$/time/Duration;->toMillis()J

    .line 15
    .line 16
    .line 17
    move-result-wide v2

    .line 18
    const/4 v4, 0x1

    .line 19
    if-eq v4, p1, :cond_0

    .line 20
    .line 21
    const/4 p1, 0x0

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p1, 0x2

    .line 24
    :goto_0
    or-int/2addr p1, p2

    .line 25
    move-object p2, v0

    .line 26
    check-cast p2, Lpfp;

    .line 27
    .line 28
    invoke-virtual {p2}, Lpfp;->n()Landroid/view/inputmethod/InputConnection;

    .line 29
    .line 30
    .line 31
    move-result-object p2

    .line 32
    if-nez p2, :cond_1

    .line 33
    .line 34
    sget-object p1, Lybx;->a:Lycb;

    .line 35
    .line 36
    goto :goto_2

    .line 37
    :cond_1
    move-object v4, v0

    .line 38
    check-cast v4, Lpfp;

    .line 39
    .line 40
    invoke-virtual {v4}, Lpfp;->q()Z

    .line 41
    .line 42
    .line 43
    move-result v4

    .line 44
    if-eqz v4, :cond_2

    .line 45
    .line 46
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    iget-object v0, v0, Lnqa;->c:Lycf;

    .line 51
    .line 52
    goto :goto_1

    .line 53
    :cond_2
    check-cast v0, Lpfp;

    .line 54
    .line 55
    iget-object v0, v0, Lpfp;->p:Lyce;

    .line 56
    .line 57
    :goto_1
    new-instance v4, Lhok;

    .line 58
    .line 59
    const/4 v5, 0x3

    .line 60
    invoke-direct {v4, p2, p1, v5}, Lhok;-><init>(Ljava/lang/Object;II)V

    .line 61
    .line 62
    .line 63
    invoke-static {v0, v4}, Lpfp;->r(Lyce;Ljava/util/concurrent/Callable;)V

    .line 64
    .line 65
    .line 66
    :goto_2
    iget-object p0, p0, Lpfw;->k:Lqhw;

    .line 67
    .line 68
    sget-object p1, Lpft;->m:Lpft;

    .line 69
    .line 70
    invoke-interface {v1}, Lmph;->d()Lj$/time/Duration;

    .line 71
    .line 72
    .line 73
    move-result-object p2

    .line 74
    invoke-virtual {p2}, Lj$/time/Duration;->toMillis()J

    .line 75
    .line 76
    .line 77
    move-result-wide v0

    .line 78
    sub-long/2addr v0, v2

    .line 79
    invoke-static {p0, p1, v0, v1}, Lpfw;->k(Lqhw;Lqif;J)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 80
    .line 81
    .line 82
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 83
    .line 84
    .line 85
    return-void

    .line 86
    :catchall_0
    move-exception p0

    .line 87
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 88
    .line 89
    .line 90
    throw p0
.end method

.method public final u(Lycb;Lqhw;I)Ljava/lang/Object;
    .locals 9

    .line 1
    iget-wide v0, p0, Lpfw;->l:J

    .line 2
    .line 3
    const-wide/16 v2, 0x0

    .line 4
    .line 5
    cmp-long v0, v0, v2

    .line 6
    .line 7
    if-nez v0, :cond_1

    .line 8
    .line 9
    sget-object p0, Lpfw;->m:Lxhg;

    .line 10
    .line 11
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Lxhd;

    .line 16
    .line 17
    const/16 p1, 0x6da

    .line 18
    .line 19
    const-string v0, "InputConnectionWrapper.java"

    .line 20
    .line 21
    const-string v1, "com/google/android/libraries/inputmethod/inputconnection/InputConnectionWrapper"

    .line 22
    .line 23
    const-string v2, "waitForGetTextInputConnectionFuture"

    .line 24
    .line 25
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lxhd;

    .line 30
    .line 31
    const-string p1, "Timeout happens continuously, don\'t call get text APIs in this session"

    .line 32
    .line 33
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    if-eqz p2, :cond_0

    .line 37
    .line 38
    sget-object p0, Lpfq;->c:Lpfq;

    .line 39
    .line 40
    invoke-static {p3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    const/4 p3, 0x1

    .line 45
    new-array p3, p3, [Ljava/lang/Object;

    .line 46
    .line 47
    const/4 v0, 0x0

    .line 48
    aput-object p1, p3, v0

    .line 49
    .line 50
    invoke-interface {p2, p0, p3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    :cond_0
    const/4 p0, 0x0

    .line 54
    goto :goto_0

    .line 55
    :cond_1
    sget-object v0, Lpfw;->c:Lomh;

    .line 56
    .line 57
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    check-cast v0, Ljava/lang/Long;

    .line 62
    .line 63
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 64
    .line 65
    .line 66
    move-result-wide v5

    .line 67
    new-instance v7, Lnuc;

    .line 68
    .line 69
    const/16 v0, 0x8

    .line 70
    .line 71
    invoke-direct {v7, p0, v0}, Lnuc;-><init>(Ljava/lang/Object;I)V

    .line 72
    .line 73
    .line 74
    new-instance v8, Lnuc;

    .line 75
    .line 76
    const/16 v0, 0x9

    .line 77
    .line 78
    invoke-direct {v8, p0, v0}, Lnuc;-><init>(Ljava/lang/Object;I)V

    .line 79
    .line 80
    .line 81
    const/4 v1, 0x0

    .line 82
    const/4 v2, 0x1

    .line 83
    move-object v0, p1

    .line 84
    move-object v3, p2

    .line 85
    move v4, p3

    .line 86
    invoke-static/range {v0 .. v8}, Lpfw;->f(Lycb;Ljava/lang/Object;ZLqhw;IJLjava/lang/Runnable;Ljava/lang/Runnable;)Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    :goto_0
    return-object p0
.end method
