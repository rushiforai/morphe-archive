.class public final Lhax;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lrpv;

.field public final c:Lqhw;

.field private final d:Lwsj;

.field private final e:Lycf;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/sticker/ExpressiveStickerFetcher"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhax;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lwsj;Lycf;Lrpv;Lqhw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhax;->d:Lwsj;

    .line 5
    .line 6
    iput-object p2, p0, Lhax;->e:Lycf;

    .line 7
    .line 8
    iput-object p3, p0, Lhax;->b:Lrpv;

    .line 9
    .line 10
    iput-object p4, p0, Lhax;->c:Lqhw;

    .line 11
    .line 12
    return-void
.end method

.method public static a(Landroid/content/Context;Lqhw;)Lhax;
    .locals 3

    .line 1
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Lhax;

    .line 6
    .line 7
    invoke-static {p0}, Lhat;->b(Landroid/content/Context;)Lhat;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    iget-object v2, v2, Lnqa;->d:Lycf;

    .line 16
    .line 17
    invoke-static {p0}, Lrpv;->f(Landroid/content/Context;)Lrpv;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    invoke-direct {v0, v1, v2, p0, p1}, Lhax;-><init>(Lwsj;Lycf;Lrpv;Lqhw;)V

    .line 22
    .line 23
    .line 24
    return-object v0
.end method


# virtual methods
.method public final b(Ljava/lang/String;)Lorn;
    .locals 2

    .line 1
    invoke-static {}, Lhbp;->a()Lccz;

    .line 2
    .line 3
    .line 4
    sget v0, Lrqc;->j:I

    .line 5
    .line 6
    new-instance v0, Lrot;

    .line 7
    .line 8
    invoke-direct {v0}, Lrot;-><init>()V

    .line 9
    .line 10
    .line 11
    invoke-static {}, Lccz;->N()Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    if-eqz v1, :cond_3

    .line 16
    .line 17
    iput-object v1, v0, Lrot;->a:Ljava/lang/String;

    .line 18
    .line 19
    const-string v1, "gboard"

    .line 20
    .line 21
    iput-object v1, v0, Lrot;->b:Ljava/lang/String;

    .line 22
    .line 23
    sget-object v1, Lrpd;->d:Lomh;

    .line 24
    .line 25
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    check-cast v1, Ljava/lang/String;

    .line 30
    .line 31
    if-eqz v1, :cond_2

    .line 32
    .line 33
    iput-object v1, v0, Lrot;->c:Ljava/lang/String;

    .line 34
    .line 35
    sget-object v1, Lrpd;->a:Lomh;

    .line 36
    .line 37
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    check-cast v1, Ljava/lang/String;

    .line 42
    .line 43
    if-eqz v1, :cond_1

    .line 44
    .line 45
    iput-object v1, v0, Lrot;->e:Ljava/lang/String;

    .line 46
    .line 47
    sget-object v1, Lqnt;->d:Lqnt;

    .line 48
    .line 49
    iput-object v1, v0, Lrot;->f:Lqnt;

    .line 50
    .line 51
    if-eqz p1, :cond_0

    .line 52
    .line 53
    iget-object v1, p0, Lhax;->b:Lrpv;

    .line 54
    .line 55
    iput-object p1, v0, Lrot;->d:Ljava/lang/String;

    .line 56
    .line 57
    invoke-virtual {v0}, Lrqb;->a()Lrqc;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    invoke-virtual {v1, p1}, Lrpv;->e(Lrpm;)Lorn;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    new-instance v0, Lgsh;

    .line 66
    .line 67
    const/16 v1, 0xa

    .line 68
    .line 69
    invoke-direct {v0, v1}, Lgsh;-><init>(I)V

    .line 70
    .line 71
    .line 72
    iget-object p0, p0, Lhax;->e:Lycf;

    .line 73
    .line 74
    invoke-static {p1, v0, p0}, Lpjh;->C(Lorn;Lwqz;Ljava/util/concurrent/Executor;)Lorn;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    return-object p0

    .line 79
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 80
    .line 81
    const-string p1, "Null query"

    .line 82
    .line 83
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    throw p0

    .line 87
    :cond_1
    new-instance p0, Ljava/lang/NullPointerException;

    .line 88
    .line 89
    const-string p1, "Null contentFilterLevel"

    .line 90
    .line 91
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    throw p0

    .line 95
    :cond_2
    new-instance p0, Ljava/lang/NullPointerException;

    .line 96
    .line 97
    const-string p1, "Null baseUrl"

    .line 98
    .line 99
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    throw p0

    .line 103
    :cond_3
    new-instance p0, Ljava/lang/NullPointerException;

    .line 104
    .line 105
    const-string p1, "Null apiKey"

    .line 106
    .line 107
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 108
    .line 109
    .line 110
    throw p0
.end method

.method public final c(I)Lycb;
    .locals 4

    .line 1
    iget-object v0, p0, Lhax;->c:Lqhw;

    .line 2
    .line 3
    sget-object v1, Lgyr;->p:Lgyr;

    .line 4
    .line 5
    invoke-interface {v0, v1}, Lqhw;->e(Lqif;)Lqib;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iget-object v1, p0, Lhax;->d:Lwsj;

    .line 10
    .line 11
    check-cast v1, Lhat;

    .line 12
    .line 13
    invoke-virtual {v1}, Lhat;->a()Lhar;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    iget-object v1, v1, Lhar;->e:Lvlt;

    .line 18
    .line 19
    const/4 v2, 0x1

    .line 20
    if-ne p1, v2, :cond_0

    .line 21
    .line 22
    invoke-virtual {v1}, Lvlt;->b()Lycb;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    new-instance v1, Lunm;

    .line 27
    .line 28
    const/16 v2, 0xc

    .line 29
    .line 30
    invoke-direct {v1, v2}, Lunm;-><init>(I)V

    .line 31
    .line 32
    .line 33
    sget-object v2, Lyav;->a:Lyav;

    .line 34
    .line 35
    invoke-static {p1, v1, v2}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    goto :goto_0

    .line 40
    :cond_0
    invoke-virtual {v1}, Lvlt;->b()Lycb;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    new-instance v2, Lubq;

    .line 45
    .line 46
    const/16 v3, 0xf

    .line 47
    .line 48
    invoke-direct {v2, v1, v3}, Lubq;-><init>(Ljava/lang/Object;I)V

    .line 49
    .line 50
    .line 51
    iget-object v1, v1, Lvlt;->a:Lyce;

    .line 52
    .line 53
    invoke-static {p1, v2, v1}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    :goto_0
    new-instance v1, Lhaw;

    .line 58
    .line 59
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 60
    .line 61
    .line 62
    iget-object p0, p0, Lhax;->e:Lycf;

    .line 63
    .line 64
    invoke-static {p1, v1, p0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 65
    .line 66
    .line 67
    move-result-object p1

    .line 68
    const-wide/16 v1, 0x1e

    .line 69
    .line 70
    sget-object v3, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 71
    .line 72
    invoke-static {p1, v1, v2, v3, p0}, Lxku;->ar(Lycb;JLjava/util/concurrent/TimeUnit;Ljava/util/concurrent/ScheduledExecutorService;)Lycb;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    invoke-static {p0}, Lxku;->aj(Lycb;)Lycb;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    new-instance p1, Lghc;

    .line 84
    .line 85
    const/16 v1, 0x13

    .line 86
    .line 87
    invoke-direct {p1, v0, v1}, Lghc;-><init>(Ljava/lang/Object;I)V

    .line 88
    .line 89
    .line 90
    sget-object v0, Lyav;->a:Lyav;

    .line 91
    .line 92
    invoke-interface {p0, p1, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 93
    .line 94
    .line 95
    return-object p0
.end method
