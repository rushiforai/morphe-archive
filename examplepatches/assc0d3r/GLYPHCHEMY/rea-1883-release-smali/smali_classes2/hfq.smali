.class public final Lhfq;
.super Lpgl;
.source "PG"

# interfaces
.implements Lhfy;


# static fields
.field public static final a:Lxhg;

.field public static final b:Ljava/util/regex/Pattern;

.field public static final c:Ljava/util/regex/Pattern;

.field public static final d:Ljava/util/regex/Pattern;

.field public static final e:Ljava/util/regex/Pattern;

.field public static final f:Ljava/util/concurrent/atomic/AtomicReference;

.field public static final g:Ljava/util/concurrent/atomic/AtomicBoolean;

.field private static final v:Ljava/util/regex/Pattern;

.field private static final w:Ljava/util/regex/Pattern;

.field private static final x:Ljava/util/regex/Pattern;


# instance fields
.field private A:Ljava/util/concurrent/ScheduledFuture;

.field public final h:Landroid/content/Context;

.field public final i:Ljava/util/concurrent/Executor;

.field public final j:Ljava/util/Locale;

.field public final k:I

.field public l:Lhem;

.field public m:Z

.field public n:Z

.field public o:I

.field public p:I

.field public q:Ljava/lang/String;

.field public r:Ljava/lang/String;

.field public s:Lacjv;

.field private final y:Ljava/util/concurrent/ScheduledExecutorService;

.field private final z:Lqhw;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/ManualEditDetector"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhfq;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "(?<=\\b|[\\P{L}])"

    .line 10
    .line 11
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lhfq;->b:Ljava/util/regex/Pattern;

    .line 16
    .line 17
    const-string v0, "\\p{Punct}"

    .line 18
    .line 19
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lhfq;->v:Ljava/util/regex/Pattern;

    .line 24
    .line 25
    const-string v0, "-?\\d+(\\.\\d+)?"

    .line 26
    .line 27
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    sput-object v0, Lhfq;->w:Ljava/util/regex/Pattern;

    .line 32
    .line 33
    const-string v0, "\\b"

    .line 34
    .line 35
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    sput-object v0, Lhfq;->c:Ljava/util/regex/Pattern;

    .line 40
    .line 41
    const-string v0, ","

    .line 42
    .line 43
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    sput-object v0, Lhfq;->d:Ljava/util/regex/Pattern;

    .line 48
    .line 49
    const-string v0, "^[A-Za-z\\p{Punct}\\s]*$"

    .line 50
    .line 51
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    sput-object v0, Lhfq;->x:Ljava/util/regex/Pattern;

    .line 56
    .line 57
    const-string v0, "\\s+"

    .line 58
    .line 59
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    sput-object v0, Lhfq;->e:Ljava/util/regex/Pattern;

    .line 64
    .line 65
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 66
    .line 67
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    .line 68
    .line 69
    .line 70
    sput-object v0, Lhfq;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 71
    .line 72
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 73
    .line 74
    const/4 v1, 0x0

    .line 75
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 76
    .line 77
    .line 78
    sput-object v0, Lhfq;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 79
    .line 80
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ljava/util/concurrent/Executor;Lqhw;)V
    .locals 2

    .line 1
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v0, v0, Lnqa;->b:Lycf;

    .line 6
    .line 7
    invoke-direct {p0}, Lpgl;-><init>()V

    .line 8
    .line 9
    .line 10
    const-string v1, ""

    .line 11
    .line 12
    iput-object v1, p0, Lhfq;->r:Ljava/lang/String;

    .line 13
    .line 14
    iput-object p1, p0, Lhfq;->h:Landroid/content/Context;

    .line 15
    .line 16
    iput-object p2, p0, Lhfq;->i:Ljava/util/concurrent/Executor;

    .line 17
    .line 18
    iput-object p3, p0, Lhfq;->z:Lqhw;

    .line 19
    .line 20
    iput-object v0, p0, Lhfq;->y:Ljava/util/concurrent/ScheduledExecutorService;

    .line 21
    .line 22
    sget-object p1, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 23
    .line 24
    iput-object p1, p0, Lhfq;->j:Ljava/util/Locale;

    .line 25
    .line 26
    sget-object p1, Lovx;->G:Lomh;

    .line 27
    .line 28
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    check-cast p1, Ljava/lang/Long;

    .line 33
    .line 34
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 35
    .line 36
    .line 37
    move-result-wide p1

    .line 38
    long-to-int p1, p1

    .line 39
    iput p1, p0, Lhfq;->k:I

    .line 40
    .line 41
    return-void
.end method

.method public static f(Ljava/lang/String;)Z
    .locals 1

    .line 1
    sget-object v0, Lhfq;->x:Ljava/util/regex/Pattern;

    .line 2
    .line 3
    invoke-virtual {v0, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-virtual {p0}, Ljava/util/regex/Matcher;->matches()Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method private final k()V
    .locals 2

    .line 1
    iget-object v0, p0, Lhfq;->A:Ljava/util/concurrent/ScheduledFuture;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lhfq;->A:Ljava/util/concurrent/ScheduledFuture;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method private final l(Lpfx;)V
    .locals 4

    .line 1
    iget-boolean v0, p0, Lhfq;->m:Z

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    sget-object v0, Lhfq;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 6
    .line 7
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    if-eqz v0, :cond_3

    .line 12
    .line 13
    iget-object v0, p1, Lpfx;->b:Lpgc;

    .line 14
    .line 15
    iget-object v0, v0, Lpgc;->i:Lpgb;

    .line 16
    .line 17
    sget-object v1, Lpgb;->d:Lpgb;

    .line 18
    .line 19
    if-eq v0, v1, :cond_0

    .line 20
    .line 21
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    invoke-interface {v2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    iget-object v3, p0, Lhfq;->r:Ljava/lang/String;

    .line 30
    .line 31
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    if-nez v2, :cond_3

    .line 36
    .line 37
    :cond_0
    invoke-direct {p0}, Lhfq;->k()V

    .line 38
    .line 39
    .line 40
    invoke-virtual {p1}, Lpfx;->b()I

    .line 41
    .line 42
    .line 43
    move-result v2

    .line 44
    invoke-virtual {p1}, Lpfx;->a()I

    .line 45
    .line 46
    .line 47
    move-result v3

    .line 48
    if-ne v0, v1, :cond_1

    .line 49
    .line 50
    iget-object p1, p0, Lhfq;->r:Ljava/lang/String;

    .line 51
    .line 52
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 53
    .line 54
    .line 55
    move-result p1

    .line 56
    if-ge v2, p1, :cond_2

    .line 57
    .line 58
    const/4 p1, 0x1

    .line 59
    iput-boolean p1, p0, Lhfq;->n:Z

    .line 60
    .line 61
    iget-object p1, p0, Lhfq;->r:Ljava/lang/String;

    .line 62
    .line 63
    iput-object p1, p0, Lhfq;->q:Ljava/lang/String;

    .line 64
    .line 65
    iput v2, p0, Lhfq;->o:I

    .line 66
    .line 67
    iput v3, p0, Lhfq;->p:I

    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_1
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    iput-object p1, p0, Lhfq;->r:Ljava/lang/String;

    .line 79
    .line 80
    iget-boolean p1, p0, Lhfq;->n:Z

    .line 81
    .line 82
    if-eqz p1, :cond_2

    .line 83
    .line 84
    iget p1, p0, Lhfq;->o:I

    .line 85
    .line 86
    if-ge v2, p1, :cond_2

    .line 87
    .line 88
    iput v2, p0, Lhfq;->o:I

    .line 89
    .line 90
    :cond_2
    :goto_0
    iget-boolean p1, p0, Lhfq;->n:Z

    .line 91
    .line 92
    if-eqz p1, :cond_3

    .line 93
    .line 94
    invoke-direct {p0}, Lhfq;->k()V

    .line 95
    .line 96
    .line 97
    iget-object p1, p0, Lhfq;->y:Ljava/util/concurrent/ScheduledExecutorService;

    .line 98
    .line 99
    new-instance v0, Lhfn;

    .line 100
    .line 101
    invoke-direct {v0, p0}, Lhfn;-><init>(Lhfq;)V

    .line 102
    .line 103
    .line 104
    sget-object v1, Lovx;->H:Lomh;

    .line 105
    .line 106
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object v1

    .line 110
    check-cast v1, Ljava/lang/Long;

    .line 111
    .line 112
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 113
    .line 114
    .line 115
    move-result-wide v1

    .line 116
    sget-object v3, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 117
    .line 118
    check-cast p1, Lnpy;

    .line 119
    .line 120
    invoke-virtual {p1, v0, v1, v2, v3}, Lnpy;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 121
    .line 122
    .line 123
    move-result-object p1

    .line 124
    iput-object p1, p0, Lhfq;->A:Ljava/util/concurrent/ScheduledFuture;

    .line 125
    .line 126
    :cond_3
    return-void
.end method

.method private final m()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lhfq;->m:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lhfq;->e()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method


# virtual methods
.method public final a(Lpfx;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lhfq;->l(Lpfx;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final b(Lpfx;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lhfq;->l(Lpfx;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final d()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lhfq;->m()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final e()V
    .locals 2

    .line 1
    invoke-direct {p0}, Lhfq;->k()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lhfq;->n:Z

    .line 6
    .line 7
    const-string v1, ""

    .line 8
    .line 9
    iput-object v1, p0, Lhfq;->r:Ljava/lang/String;

    .line 10
    .line 11
    iput-object v1, p0, Lhfq;->q:Ljava/lang/String;

    .line 12
    .line 13
    iput v0, p0, Lhfq;->o:I

    .line 14
    .line 15
    iput v0, p0, Lhfq;->p:I

    .line 16
    .line 17
    return-void
.end method

.method public final g(Ljava/lang/String;Ljava/lang/String;ZLhfz;Z)Z
    .locals 7

    .line 1
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x1

    .line 6
    if-nez v0, :cond_5

    .line 7
    .line 8
    if-eqz p3, :cond_0

    .line 9
    .line 10
    sget-object v0, Lxvk;->b:Lxvk;

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    sget-object v0, Lxvk;->c:Lxvk;

    .line 14
    .line 15
    :goto_0
    const/4 v2, 0x2

    .line 16
    const/4 v3, 0x3

    .line 17
    const/4 v4, 0x0

    .line 18
    if-eqz p3, :cond_1

    .line 19
    .line 20
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 21
    .line 22
    .line 23
    move-result p3

    .line 24
    if-nez p3, :cond_1

    .line 25
    .line 26
    invoke-virtual {p2}, Ljava/lang/String;->isEmpty()Z

    .line 27
    .line 28
    .line 29
    move-result p3

    .line 30
    if-nez p3, :cond_1

    .line 31
    .line 32
    iget-object p3, p0, Lhfq;->j:Ljava/util/Locale;

    .line 33
    .line 34
    sget-object v5, Lhfq;->b:Ljava/util/regex/Pattern;

    .line 35
    .line 36
    invoke-virtual {p2, p3}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object p2

    .line 40
    invoke-virtual {v5, p2}, Ljava/util/regex/Pattern;->split(Ljava/lang/CharSequence;)[Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object p2

    .line 44
    invoke-static {p2}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 45
    .line 46
    .line 47
    move-result-object p2

    .line 48
    invoke-virtual {p1, p3}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object p3

    .line 52
    invoke-static {p2, p3}, Ljava/util/Collections;->frequency(Ljava/util/Collection;Ljava/lang/Object;)I

    .line 53
    .line 54
    .line 55
    move-result p2

    .line 56
    if-le p2, v1, :cond_1

    .line 57
    .line 58
    if-eqz p5, :cond_4

    .line 59
    .line 60
    iget-object p0, p0, Lhfq;->z:Lqhw;

    .line 61
    .line 62
    sget-object p1, Lisg;->n:Lisg;

    .line 63
    .line 64
    new-array p2, v3, [Ljava/lang/Object;

    .line 65
    .line 66
    aput-object p4, p2, v4

    .line 67
    .line 68
    sget-object p3, Lxvj;->e:Lxvj;

    .line 69
    .line 70
    aput-object p3, p2, v1

    .line 71
    .line 72
    aput-object v0, p2, v2

    .line 73
    .line 74
    invoke-interface {p0, p1, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    goto/16 :goto_2

    .line 78
    .line 79
    :cond_1
    sget-object p2, Lhfq;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 80
    .line 81
    invoke-virtual {p2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object p2

    .line 85
    check-cast p2, Lxaf;

    .line 86
    .line 87
    if-eqz p2, :cond_4

    .line 88
    .line 89
    sget-object p3, Lhfq;->b:Ljava/util/regex/Pattern;

    .line 90
    .line 91
    invoke-static {p3}, Lwsg;->e(Ljava/util/regex/Pattern;)Lwsg;

    .line 92
    .line 93
    .line 94
    move-result-object p3

    .line 95
    invoke-virtual {p3, p1}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 96
    .line 97
    .line 98
    move-result-object p3

    .line 99
    invoke-interface {p3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 100
    .line 101
    .line 102
    move-result-object p3

    .line 103
    :goto_1
    invoke-interface {p3}, Ljava/util/Iterator;->hasNext()Z

    .line 104
    .line 105
    .line 106
    move-result v5

    .line 107
    if-eqz v5, :cond_3

    .line 108
    .line 109
    invoke-interface {p3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    move-result-object v5

    .line 113
    check-cast v5, Ljava/lang/String;

    .line 114
    .line 115
    invoke-virtual {v5}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    move-result-object v5

    .line 119
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    .line 120
    .line 121
    .line 122
    move-result v6

    .line 123
    if-nez v6, :cond_2

    .line 124
    .line 125
    sget-object v6, Lhfq;->v:Ljava/util/regex/Pattern;

    .line 126
    .line 127
    invoke-virtual {v6, v5}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 128
    .line 129
    .line 130
    move-result-object v6

    .line 131
    invoke-virtual {v6}, Ljava/util/regex/Matcher;->matches()Z

    .line 132
    .line 133
    .line 134
    move-result v6

    .line 135
    if-nez v6, :cond_2

    .line 136
    .line 137
    sget-object v6, Lhfq;->w:Ljava/util/regex/Pattern;

    .line 138
    .line 139
    invoke-virtual {v6, v5}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 140
    .line 141
    .line 142
    move-result-object v6

    .line 143
    invoke-virtual {v6}, Ljava/util/regex/Matcher;->matches()Z

    .line 144
    .line 145
    .line 146
    move-result v6

    .line 147
    if-nez v6, :cond_2

    .line 148
    .line 149
    iget-object v6, p0, Lhfq;->j:Ljava/util/Locale;

    .line 150
    .line 151
    invoke-virtual {v5, v6}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 152
    .line 153
    .line 154
    move-result-object v5

    .line 155
    invoke-virtual {p2, v5}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 156
    .line 157
    .line 158
    move-result v5

    .line 159
    if-nez v5, :cond_2

    .line 160
    .line 161
    if-eqz p5, :cond_4

    .line 162
    .line 163
    iget-object p0, p0, Lhfq;->z:Lqhw;

    .line 164
    .line 165
    sget-object p1, Lisg;->n:Lisg;

    .line 166
    .line 167
    new-array p2, v3, [Ljava/lang/Object;

    .line 168
    .line 169
    aput-object p4, p2, v4

    .line 170
    .line 171
    sget-object p3, Lxvj;->c:Lxvj;

    .line 172
    .line 173
    aput-object p3, p2, v1

    .line 174
    .line 175
    aput-object v0, p2, v2

    .line 176
    .line 177
    invoke-interface {p0, p1, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 178
    .line 179
    .line 180
    goto :goto_2

    .line 181
    :cond_2
    goto :goto_1

    .line 182
    :cond_3
    iget-object p2, p0, Lhfq;->l:Lhem;

    .line 183
    .line 184
    if-eqz p2, :cond_5

    .line 185
    .line 186
    invoke-interface {p2, p1}, Lhem;->y(Ljava/lang/CharSequence;)Z

    .line 187
    .line 188
    .line 189
    move-result p1

    .line 190
    if-eqz p1, :cond_5

    .line 191
    .line 192
    sget-object p1, Lhfq;->a:Lxhg;

    .line 193
    .line 194
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 195
    .line 196
    .line 197
    move-result-object p1

    .line 198
    check-cast p1, Lxhd;

    .line 199
    .line 200
    const/16 p2, 0x1ee

    .line 201
    .line 202
    const-string p3, "ManualEditDetector.java"

    .line 203
    .line 204
    const-string v5, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/ManualEditDetector"

    .line 205
    .line 206
    const-string v6, "validateText"

    .line 207
    .line 208
    invoke-interface {p1, v5, v6, p2, p3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 209
    .line 210
    .line 211
    move-result-object p1

    .line 212
    check-cast p1, Lxhd;

    .line 213
    .line 214
    const-string p2, "Text contains bad words"

    .line 215
    .line 216
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 217
    .line 218
    .line 219
    if-eqz p5, :cond_4

    .line 220
    .line 221
    iget-object p0, p0, Lhfq;->z:Lqhw;

    .line 222
    .line 223
    sget-object p1, Lisg;->n:Lisg;

    .line 224
    .line 225
    new-array p2, v3, [Ljava/lang/Object;

    .line 226
    .line 227
    aput-object p4, p2, v4

    .line 228
    .line 229
    sget-object p3, Lxvj;->d:Lxvj;

    .line 230
    .line 231
    aput-object p3, p2, v1

    .line 232
    .line 233
    aput-object v0, p2, v2

    .line 234
    .line 235
    invoke-interface {p0, p1, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 236
    .line 237
    .line 238
    :cond_4
    :goto_2
    move v1, v4

    .line 239
    :cond_5
    return v1
.end method

.method public final gh()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lhfq;->m()V

    .line 2
    .line 3
    .line 4
    return-void
.end method
