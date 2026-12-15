.class public final Lizp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lntb;


# static fields
.field public static final synthetic b:I

.field private static final c:Lwsg;


# instance fields
.field public final a:Ljava/util/concurrent/Executor;

.field private final d:Landroid/content/Context;

.field private final e:Lgks;

.field private final f:Lntb;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "_"

    .line 2
    .line 3
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {v0}, Lwsg;->e(Ljava/util/regex/Pattern;)Lwsg;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {v0}, Lwsg;->a()Lwsg;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lizp;->c:Lwsg;

    .line 16
    .line 17
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lgks;Lntb;Ljava/util/concurrent/Executor;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lizp;->d:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lizp;->e:Lgks;

    .line 7
    .line 8
    iput-object p3, p0, Lizp;->f:Lntb;

    .line 9
    .line 10
    iput-object p4, p0, Lizp;->a:Ljava/util/concurrent/Executor;

    .line 11
    .line 12
    return-void
.end method

.method public static a(Landroid/content/Context;Lqhw;)Lizp;
    .locals 10

    .line 1
    new-instance v0, Lizp;

    .line 2
    .line 3
    new-instance v1, Lgku;

    .line 4
    .line 5
    invoke-direct {v1, p0}, Lgku;-><init>(Landroid/content/Context;)V

    .line 6
    .line 7
    .line 8
    new-instance v2, Lntg;

    .line 9
    .line 10
    invoke-static {p0}, Lrpv;->f(Landroid/content/Context;)Lrpv;

    .line 11
    .line 12
    .line 13
    move-result-object v4

    .line 14
    invoke-static {}, Lhbp;->a()Lccz;

    .line 15
    .line 16
    .line 17
    move-result-object v5

    .line 18
    new-instance v3, Lntj;

    .line 19
    .line 20
    sget-object v6, Lqnt;->e:Lqnt;

    .line 21
    .line 22
    sget-object v7, Lntj;->b:Lj$/time/Duration;

    .line 23
    .line 24
    invoke-static {v7}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 25
    .line 26
    .line 27
    move-result-object v7

    .line 28
    const/4 v8, 0x1

    .line 29
    move-object v9, p1

    .line 30
    invoke-direct/range {v3 .. v9}, Lntj;-><init>(Lrpv;Lccz;Lqnt;Lwrk;ZLqhw;)V

    .line 31
    .line 32
    .line 33
    invoke-direct {v2, p0, v3}, Lntg;-><init>(Landroid/content/Context;Lntb;)V

    .line 34
    .line 35
    .line 36
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    iget-object p1, p1, Lnqa;->b:Lycf;

    .line 41
    .line 42
    invoke-direct {v0, p0, v1, v2, p1}, Lizp;-><init>(Landroid/content/Context;Lgks;Lntb;Ljava/util/concurrent/Executor;)V

    .line 43
    .line 44
    .line 45
    return-object v0
.end method

.method public static n(Lwyx;)Lwyx;
    .locals 2

    .line 1
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Liqs;

    .line 6
    .line 7
    const/16 v1, 0x11

    .line 8
    .line 9
    invoke-direct {v0, v1}, Liqs;-><init>(I)V

    .line 10
    .line 11
    .line 12
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 17
    .line 18
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    check-cast p0, Lwyx;

    .line 23
    .line 24
    return-object p0
.end method

.method public static o(Lwyx;Ljava/lang/String;Lwze;)Lwyx;
    .locals 2

    .line 1
    invoke-virtual {p2, p1, p1}, Lwze;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    check-cast p2, Ljava/lang/String;

    .line 6
    .line 7
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    new-instance v0, Ljam;

    .line 12
    .line 13
    const/4 v1, 0x1

    .line 14
    invoke-direct {v0, p1, p2, v1}, Ljam;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 15
    .line 16
    .line 17
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 22
    .line 23
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lwyx;

    .line 28
    .line 29
    return-object p0
.end method


# virtual methods
.method public final b(Ljava/lang/String;)Lorm;
    .locals 0

    .line 1
    iget-object p0, p0, Lizp;->f:Lntb;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lntb;->b(Ljava/lang/String;)Lorm;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final c(Ljava/lang/String;)Lorm;
    .locals 0

    .line 1
    iget-object p0, p0, Lizp;->f:Lntb;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lntb;->c(Ljava/lang/String;)Lorm;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final close()V
    .locals 0

    .line 1
    return-void
.end method

.method public final d(Ljava/lang/String;)Lorm;
    .locals 4

    .line 1
    invoke-virtual {p0, p1}, Lizp;->m(Ljava/lang/String;)Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const/16 v2, 0xf

    .line 10
    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0, v0, p1}, Lizp;->l(Lwyx;Ljava/lang/String;)Lorm;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    new-instance v0, Limw;

    .line 18
    .line 19
    invoke-direct {v0, v2}, Limw;-><init>(I)V

    .line 20
    .line 21
    .line 22
    iget-object p0, p0, Lizp;->a:Ljava/util/concurrent/Executor;

    .line 23
    .line 24
    invoke-virtual {p1, v0, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    iget-object v0, p0, Lizp;->f:Lntb;

    .line 30
    .line 31
    invoke-interface {v0, p1}, Lntb;->d(Ljava/lang/String;)Lorm;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    new-instance v1, Livy;

    .line 36
    .line 37
    const/4 v3, 0x6

    .line 38
    invoke-direct {v1, p0, p1, v3}, Livy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 39
    .line 40
    .line 41
    iget-object p0, p0, Lizp;->a:Ljava/util/concurrent/Executor;

    .line 42
    .line 43
    invoke-virtual {v0, v1, p0}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    new-instance v0, Limw;

    .line 48
    .line 49
    invoke-direct {v0, v2}, Limw;-><init>(I)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {p1, v0, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    :goto_0
    return-object p0
.end method

.method public final e(Lwyx;Ljava/lang/String;I)Lorm;
    .locals 1

    .line 1
    iget-object v0, p0, Lizp;->f:Lntb;

    .line 2
    .line 3
    invoke-interface {v0, p1, p2, p3}, Lntb;->e(Lwyx;Ljava/lang/String;I)Lorm;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    new-instance p3, Livy;

    .line 8
    .line 9
    const/4 v0, 0x5

    .line 10
    invoke-direct {p3, p0, p2, v0}, Livy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Lizp;->a:Ljava/util/concurrent/Executor;

    .line 14
    .line 15
    invoke-virtual {p1, p3, p0}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    new-instance p2, Limw;

    .line 20
    .line 21
    const/16 p3, 0xf

    .line 22
    .line 23
    invoke-direct {p2, p3}, Limw;-><init>(I)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {p1, p2, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    return-object p0
.end method

.method public final f()Lorm;
    .locals 0

    .line 1
    iget-object p0, p0, Lizp;->f:Lntb;

    .line 2
    .line 3
    invoke-interface {p0}, Lntb;->f()Lorm;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final g(I)Lorm;
    .locals 2

    .line 1
    iget-object v0, p0, Lizp;->f:Lntb;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Lntb;->g(I)Lorm;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    new-instance v0, Limw;

    .line 8
    .line 9
    const/16 v1, 0xf

    .line 10
    .line 11
    invoke-direct {v0, v1}, Limw;-><init>(I)V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lizp;->a:Ljava/util/concurrent/Executor;

    .line 15
    .line 16
    invoke-virtual {p1, v0, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    return-object p0
.end method

.method public final h()Lorm;
    .locals 0

    .line 1
    iget-object p0, p0, Lizp;->f:Lntb;

    .line 2
    .line 3
    invoke-interface {p0}, Lntb;->h()Lorm;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final i()Lorm;
    .locals 0

    .line 1
    iget-object p0, p0, Lizp;->f:Lntb;

    .line 2
    .line 3
    invoke-interface {p0}, Lntb;->i()Lorm;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final j()Lorm;
    .locals 0

    .line 1
    iget-object p0, p0, Lizp;->f:Lntb;

    .line 2
    .line 3
    invoke-interface {p0}, Lntb;->j()Lorm;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final k()Lorm;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final l(Lwyx;Ljava/lang/String;)Lorm;
    .locals 3

    .line 1
    const-string v0, "cek:"

    .line 2
    .line 3
    invoke-virtual {p2, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_2

    .line 8
    .line 9
    const-string v0, "curated_ek"

    .line 10
    .line 11
    invoke-virtual {p2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-nez v0, :cond_2

    .line 16
    .line 17
    const-string v0, "_"

    .line 18
    .line 19
    invoke-virtual {p2, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-eqz v0, :cond_0

    .line 24
    .line 25
    sget-object v0, Lizp;->c:Lwsg;

    .line 26
    .line 27
    invoke-virtual {v0, p2}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 28
    .line 29
    .line 30
    move-result-object p2

    .line 31
    invoke-static {p2}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 32
    .line 33
    .line 34
    move-result-object p2

    .line 35
    iget-object v0, p0, Lizp;->d:Landroid/content/Context;

    .line 36
    .line 37
    invoke-static {v0}, Lodz;->a(Landroid/content/Context;)Lodz;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    invoke-virtual {v0}, Lodz;->b()Lorm;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    new-instance v1, Lizo;

    .line 46
    .line 47
    const/4 v2, 0x2

    .line 48
    invoke-direct {v1, p2, p1, v2}, Lizo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 49
    .line 50
    .line 51
    iget-object p0, p0, Lizp;->a:Ljava/util/concurrent/Executor;

    .line 52
    .line 53
    invoke-virtual {v0, v1, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    goto :goto_1

    .line 58
    :cond_0
    const-string v0, "all:"

    .line 59
    .line 60
    invoke-virtual {p2, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 61
    .line 62
    .line 63
    move-result v0

    .line 64
    if-eqz v0, :cond_1

    .line 65
    .line 66
    const/4 v0, 0x4

    .line 67
    invoke-virtual {p2, v0}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    move-result-object p2

    .line 71
    invoke-static {p2}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 72
    .line 73
    .line 74
    move-result-object p2

    .line 75
    goto :goto_0

    .line 76
    :cond_1
    iget-object v0, p0, Lizp;->d:Landroid/content/Context;

    .line 77
    .line 78
    invoke-static {v0}, Lodz;->a(Landroid/content/Context;)Lodz;

    .line 79
    .line 80
    .line 81
    move-result-object v0

    .line 82
    invoke-virtual {v0}, Lodz;->b()Lorm;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    new-instance v1, Lisx;

    .line 87
    .line 88
    const/16 v2, 0x13

    .line 89
    .line 90
    invoke-direct {v1, p2, v2}, Lisx;-><init>(Ljava/lang/Object;I)V

    .line 91
    .line 92
    .line 93
    iget-object p2, p0, Lizp;->a:Ljava/util/concurrent/Executor;

    .line 94
    .line 95
    invoke-virtual {v0, v1, p2}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 96
    .line 97
    .line 98
    move-result-object p2

    .line 99
    :goto_0
    new-instance v0, Livy;

    .line 100
    .line 101
    const/4 v1, 0x7

    .line 102
    invoke-direct {v0, p0, p1, v1}, Livy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 103
    .line 104
    .line 105
    iget-object p0, p0, Lizp;->a:Ljava/util/concurrent/Executor;

    .line 106
    .line 107
    invoke-virtual {p2, v0, p0}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 108
    .line 109
    .line 110
    move-result-object p0

    .line 111
    goto :goto_1

    .line 112
    :cond_2
    invoke-static {p1}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    :goto_1
    return-object p0
.end method

.method final m(Ljava/lang/String;)Lwyx;
    .locals 0

    .line 1
    iget-object p0, p0, Lizp;->e:Lgks;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lgks;->a(Ljava/lang/String;)Lwyx;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    move-object p1, p0

    .line 8
    check-cast p1, Lxed;

    .line 9
    .line 10
    iget p1, p1, Lxed;->d:I

    .line 11
    .line 12
    return-object p0
.end method
