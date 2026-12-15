.class public final Lnsh;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Landroid/content/Context;

.field public final b:Lnvt;

.field public final c:Z

.field public final d:Ljava/util/concurrent/Executor;

.field public final e:Ljhr;

.field private final f:Lntb;

.field private final g:Ljava/util/concurrent/Executor;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lntb;Ljhr;Lnvt;Z)V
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
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    iget-object v1, v1, Lnqa;->c:Lycf;

    .line 12
    .line 13
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object p1, p0, Lnsh;->a:Landroid/content/Context;

    .line 17
    .line 18
    iput-object p2, p0, Lnsh;->f:Lntb;

    .line 19
    .line 20
    iput-object p3, p0, Lnsh;->e:Ljhr;

    .line 21
    .line 22
    iput-object p4, p0, Lnsh;->b:Lnvt;

    .line 23
    .line 24
    iput-boolean p5, p0, Lnsh;->c:Z

    .line 25
    .line 26
    iput-object v0, p0, Lnsh;->d:Ljava/util/concurrent/Executor;

    .line 27
    .line 28
    iput-object v1, p0, Lnsh;->g:Ljava/util/concurrent/Executor;

    .line 29
    .line 30
    return-void
.end method

.method public static f(Lwyx;Ljava/util/function/Function;I)Lwyx;
    .locals 2

    .line 1
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Lmrx;

    .line 6
    .line 7
    const/16 v1, 0xf

    .line 8
    .line 9
    invoke-direct {v0, v1}, Lmrx;-><init>(I)V

    .line 10
    .line 11
    .line 12
    invoke-static {v0}, Lswa;->n(Ljava/util/function/Function;)Ljava/util/function/Predicate;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    new-instance v0, Lnse;

    .line 21
    .line 22
    invoke-direct {v0, p1}, Lnse;-><init>(Ljava/util/function/Function;)V

    .line 23
    .line 24
    .line 25
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    int-to-long p1, p2

    .line 30
    invoke-interface {p0, p1, p2}, Lj$/util/stream/Stream;->limit(J)Lj$/util/stream/Stream;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 35
    .line 36
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    check-cast p0, Lwyx;

    .line 41
    .line 42
    return-object p0
.end method


# virtual methods
.method public final a()Lorm;
    .locals 1

    .line 1
    iget-object p0, p0, Lnsh;->e:Ljhr;

    .line 2
    .line 3
    iget-object v0, p0, Ljhr;->b:Ljava/util/function/Supplier;

    .line 4
    .line 5
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Ljqw;

    .line 10
    .line 11
    invoke-static {v0}, Ljhs;->d(Ljqw;)Lwyx;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iget-object p0, p0, Ljhr;->a:Ljhl;

    .line 16
    .line 17
    invoke-virtual {p0, v0}, Ljhl;->g(Lwyx;)Lorm;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    return-object p0
.end method

.method public final b()Lorm;
    .locals 0

    .line 1
    iget-object p0, p0, Lnsh;->e:Ljhr;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljhr;->a()Lorm;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final c(Ljava/lang/String;Ljava/lang/String;I)Lorm;
    .locals 7

    .line 1
    if-lez p3, :cond_0

    .line 2
    .line 3
    iget-object v0, p0, Lnsh;->e:Ljhr;

    .line 4
    .line 5
    iget-object v1, v0, Ljhr;->e:Ljhy;

    .line 6
    .line 7
    invoke-virtual {v1}, Ljhy;->a()Lorm;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    iget-object v2, v0, Ljhr;->f:Loee;

    .line 12
    .line 13
    iget-object v0, v0, Ljhr;->d:Lycf;

    .line 14
    .line 15
    invoke-static {v1, v2, v0}, Lqua;->p(Lycb;Loee;Ljava/util/concurrent/Executor;)Lorm;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    new-instance v1, Lgac;

    .line 20
    .line 21
    const/4 v6, 0x4

    .line 22
    move-object v2, p0

    .line 23
    move-object v4, p1

    .line 24
    move-object v3, p2

    .line 25
    move v5, p3

    .line 26
    invoke-direct/range {v1 .. v6}, Lgac;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 27
    .line 28
    .line 29
    move-object p0, v1

    .line 30
    move-object v1, v2

    .line 31
    iget-object p1, v1, Lnsh;->g:Ljava/util/concurrent/Executor;

    .line 32
    .line 33
    invoke-virtual {v0, p0, p1}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    goto :goto_0

    .line 38
    :cond_0
    move-object v1, p0

    .line 39
    move-object v2, p1

    .line 40
    move-object v3, p2

    .line 41
    sget-object p0, Lxed;->a:Lwyx;

    .line 42
    .line 43
    const/4 v5, 0x0

    .line 44
    const/4 v6, 0x0

    .line 45
    move-object v4, v3

    .line 46
    move-object v3, p0

    .line 47
    invoke-virtual/range {v1 .. v6}, Lnsh;->d(Ljava/lang/String;Lwyx;Ljava/lang/String;ZI)Lorm;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    :goto_0
    return-object p0
.end method

.method public final d(Ljava/lang/String;Lwyx;Ljava/lang/String;ZI)Lorm;
    .locals 9

    .line 1
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lxed;->a:Lwyx;

    .line 8
    .line 9
    invoke-static {v0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iget-object v0, p0, Lnsh;->f:Lntb;

    .line 15
    .line 16
    invoke-interface {v0, p1}, Lntb;->d(Ljava/lang/String;)Lorm;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    :goto_0
    move-object v2, v0

    .line 21
    invoke-static {p3}, Lkwf;->C(Ljava/lang/String;)Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v8

    .line 25
    iget-object v0, p0, Lnsh;->f:Lntb;

    .line 26
    .line 27
    invoke-interface {v0, v8}, Lntb;->d(Ljava/lang/String;)Lorm;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    new-instance v3, Lkpu;

    .line 32
    .line 33
    const/4 v4, 0x6

    .line 34
    invoke-direct {v3, p0, v4}, Lkpu;-><init>(Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    iget-object v4, p0, Lnsh;->d:Ljava/util/concurrent/Executor;

    .line 38
    .line 39
    invoke-virtual {v1, v3, v4}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 40
    .line 41
    .line 42
    move-result-object v4

    .line 43
    invoke-virtual {p2}, Lwyx;->isEmpty()Z

    .line 44
    .line 45
    .line 46
    move-result v1

    .line 47
    if-nez v1, :cond_1

    .line 48
    .line 49
    if-lez p5, :cond_1

    .line 50
    .line 51
    invoke-interface {v0, p2, p3, p5}, Lntb;->e(Lwyx;Ljava/lang/String;I)Lorm;

    .line 52
    .line 53
    .line 54
    move-result-object p2

    .line 55
    goto :goto_1

    .line 56
    :cond_1
    sget-object p2, Lxed;->a:Lwyx;

    .line 57
    .line 58
    invoke-static {p2}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 59
    .line 60
    .line 61
    move-result-object p2

    .line 62
    :goto_1
    move-object v3, p2

    .line 63
    const/4 p2, 0x3

    .line 64
    new-array p2, p2, [Lycb;

    .line 65
    .line 66
    const/4 p3, 0x0

    .line 67
    aput-object v2, p2, p3

    .line 68
    .line 69
    const/4 p3, 0x1

    .line 70
    aput-object v3, p2, p3

    .line 71
    .line 72
    const/4 p3, 0x2

    .line 73
    aput-object v4, p2, p3

    .line 74
    .line 75
    invoke-static {p2}, Lorm;->L([Lycb;)Llut;

    .line 76
    .line 77
    .line 78
    move-result-object p2

    .line 79
    new-instance v0, Lnsg;

    .line 80
    .line 81
    move-object v1, p0

    .line 82
    move-object v5, p1

    .line 83
    move v7, p4

    .line 84
    move v6, p5

    .line 85
    invoke-direct/range {v0 .. v8}, Lnsg;-><init>(Lnsh;Lorm;Lorm;Lorm;Ljava/lang/String;IZLjava/lang/String;)V

    .line 86
    .line 87
    .line 88
    sget-object p0, Lnqi;->b:Lnqi;

    .line 89
    .line 90
    invoke-virtual {p2, v0, p0}, Llut;->l(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 91
    .line 92
    .line 93
    move-result-object p0

    .line 94
    return-object p0
.end method

.method public final e(Ljava/util/function/Supplier;Ljava/lang/String;)Lwyx;
    .locals 5

    .line 1
    new-instance v0, Lwys;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 5
    .line 6
    .line 7
    iget-object v1, p0, Lnsh;->a:Landroid/content/Context;

    .line 8
    .line 9
    invoke-static {}, Lnsb;->a()Lnrz;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    const v4, 0x7f1402f6

    .line 18
    .line 19
    .line 20
    invoke-virtual {v3, v4}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    invoke-virtual {v2, v3}, Lnrz;->b(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    sget-object v3, Lnsa;->b:Lnsa;

    .line 28
    .line 29
    iput-object v3, v2, Lnrz;->a:Lnsa;

    .line 30
    .line 31
    iput-object p1, v2, Lnrz;->b:Ljava/util/function/Supplier;

    .line 32
    .line 33
    iput-object p2, v2, Lnrz;->c:Ljava/lang/String;

    .line 34
    .line 35
    invoke-virtual {v2}, Lnrz;->a()Lnsb;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    invoke-virtual {v0, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    invoke-static {}, Lnsb;->a()Lnrz;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 47
    .line 48
    .line 49
    move-result-object p2

    .line 50
    const v2, 0x7f1402f7

    .line 51
    .line 52
    .line 53
    invoke-virtual {p2, v2}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object p2

    .line 57
    invoke-virtual {p1, p2}, Lnrz;->b(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    sget-object p2, Lnsa;->c:Lnsa;

    .line 61
    .line 62
    iput-object p2, p1, Lnrz;->a:Lnsa;

    .line 63
    .line 64
    iget-object p0, p0, Lnsh;->e:Ljhr;

    .line 65
    .line 66
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    new-instance p2, Lnsf;

    .line 70
    .line 71
    const/4 v2, 0x1

    .line 72
    invoke-direct {p2, p0, v2}, Lnsf;-><init>(Ljava/lang/Object;I)V

    .line 73
    .line 74
    .line 75
    iput-object p2, p1, Lnrz;->b:Ljava/util/function/Supplier;

    .line 76
    .line 77
    invoke-virtual {p1}, Lnrz;->a()Lnsb;

    .line 78
    .line 79
    .line 80
    move-result-object p1

    .line 81
    invoke-virtual {v0, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 82
    .line 83
    .line 84
    invoke-static {}, Lnsb;->a()Lnrz;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 89
    .line 90
    .line 91
    move-result-object p2

    .line 92
    const v1, 0x7f1402f5

    .line 93
    .line 94
    .line 95
    invoke-virtual {p2, v1}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 96
    .line 97
    .line 98
    move-result-object p2

    .line 99
    invoke-virtual {p1, p2}, Lnrz;->b(Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    sget-object p2, Lnsa;->d:Lnsa;

    .line 103
    .line 104
    iput-object p2, p1, Lnrz;->a:Lnsa;

    .line 105
    .line 106
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    new-instance p2, Lnsf;

    .line 110
    .line 111
    const/4 v1, 0x0

    .line 112
    invoke-direct {p2, p0, v1}, Lnsf;-><init>(Ljava/lang/Object;I)V

    .line 113
    .line 114
    .line 115
    iput-object p2, p1, Lnrz;->b:Ljava/util/function/Supplier;

    .line 116
    .line 117
    invoke-virtual {p1}, Lnrz;->a()Lnsb;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    invoke-virtual {v0, p0}, Lwys;->h(Ljava/lang/Object;)V

    .line 122
    .line 123
    .line 124
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 125
    .line 126
    .line 127
    move-result-object p0

    .line 128
    return-object p0
.end method
