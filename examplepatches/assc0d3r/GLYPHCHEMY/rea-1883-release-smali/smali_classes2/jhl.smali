.class public final Ljhl;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Lxaf;


# instance fields
.field public final c:Lntb;

.field public final d:Lizz;

.field public final e:Loee;

.field public final f:Landroid/content/Context;

.field public final g:Ljava/util/concurrent/Executor;

.field public final h:I

.field public final i:Ldis;

.field private final j:Lqhw;

.field private final k:Loev;

.field private l:Ljao;

.field private m:Lnvt;

.field private n:Lorm;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/data/EmojiKitchenBrowseZeroStateResultsFetcher"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljhl;->a:Lxhg;

    .line 8
    .line 9
    sget-object v0, Lnxb;->a:Lnxb;

    .line 10
    .line 11
    sget-object v1, Lnxb;->c:Lnxb;

    .line 12
    .line 13
    sget-object v2, Lnxb;->d:Lnxb;

    .line 14
    .line 15
    invoke-static {v0, v1, v2}, Lxaf;->r(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    sput-object v0, Ljhl;->b:Lxaf;

    .line 20
    .line 21
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Lntb;Lizz;)V
    .locals 5

    .line 1
    new-instance v0, Ldis;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, p1, v1}, Ldis;-><init>(Ljava/lang/Object;[B)V

    .line 5
    .line 6
    .line 7
    invoke-static {p1}, Loee;->b(Landroid/content/Context;)Loee;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    new-instance v3, Ljhy;

    .line 12
    .line 13
    const/4 v4, 0x1

    .line 14
    invoke-direct {v3, p1, v4, v1}, Ljhy;-><init>(Landroid/content/Context;I[B)V

    .line 15
    .line 16
    .line 17
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    iget-object v1, v1, Lnqa;->b:Lycf;

    .line 22
    .line 23
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 24
    .line 25
    .line 26
    iput-object p1, p0, Ljhl;->f:Landroid/content/Context;

    .line 27
    .line 28
    iput-object p2, p0, Ljhl;->j:Lqhw;

    .line 29
    .line 30
    iput-object p3, p0, Ljhl;->c:Lntb;

    .line 31
    .line 32
    iput-object p4, p0, Ljhl;->d:Lizz;

    .line 33
    .line 34
    iput-object v0, p0, Ljhl;->i:Ldis;

    .line 35
    .line 36
    iput-object v2, p0, Ljhl;->e:Loee;

    .line 37
    .line 38
    iput-object v3, p0, Ljhl;->k:Loev;

    .line 39
    .line 40
    invoke-static {p1}, Lnrp;->b(Landroid/content/Context;)I

    .line 41
    .line 42
    .line 43
    move-result p1

    .line 44
    iput p1, p0, Ljhl;->h:I

    .line 45
    .line 46
    iput-object v1, p0, Ljhl;->g:Ljava/util/concurrent/Executor;

    .line 47
    .line 48
    invoke-interface {p3}, Lntb;->f()Lorm;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    iput-object p1, p0, Ljhl;->n:Lorm;

    .line 53
    .line 54
    return-void
.end method

.method public static j(Lj$/util/stream/Stream;)Lj$/util/stream/Stream;
    .locals 2

    .line 1
    new-instance v0, Lipi;

    .line 2
    .line 3
    const/16 v1, 0xe

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lipi;-><init>(I)V

    .line 6
    .line 7
    .line 8
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    new-instance v0, Ljhb;

    .line 13
    .line 14
    const/4 v1, 0x7

    .line 15
    invoke-direct {v0, v1}, Ljhb;-><init>(I)V

    .line 16
    .line 17
    .line 18
    invoke-static {v0}, Lswa;->n(Ljava/util/function/Function;)Ljava/util/function/Predicate;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    return-object p0
.end method

.method private final m(Lwyx;)Lorm;
    .locals 3

    .line 1
    invoke-static {p1}, Lorm;->K(Ljava/lang/Iterable;)Llut;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Liuo;

    .line 6
    .line 7
    const/4 v2, 0x3

    .line 8
    invoke-direct {v1, p1, v2}, Liuo;-><init>(Ljava/lang/Object;I)V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Ljhl;->g:Ljava/util/concurrent/Executor;

    .line 12
    .line 13
    invoke-virtual {v0, v1, p0}, Llut;->l(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method


# virtual methods
.method public final a(Lnsu;Ljava/lang/String;)Ljhk;
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    sget-object v0, Lnsu;->a:Lnsu;

    .line 4
    .line 5
    if-eq p1, v0, :cond_0

    .line 6
    .line 7
    iget-object p1, p1, Lnsu;->b:Ljava/lang/String;

    .line 8
    .line 9
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 10
    .line 11
    .line 12
    move-result p1

    .line 13
    if-nez p1, :cond_0

    .line 14
    .line 15
    sget-object p0, Ljhk;->b:Ljhk;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    invoke-static {p2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 19
    .line 20
    .line 21
    move-result p1

    .line 22
    if-nez p1, :cond_1

    .line 23
    .line 24
    sget-object p0, Ljhk;->c:Ljhk;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_1
    iget-object p0, p0, Ljhl;->i:Ldis;

    .line 28
    .line 29
    invoke-virtual {p0}, Ldis;->o()Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 34
    .line 35
    .line 36
    move-result p0

    .line 37
    if-nez p0, :cond_2

    .line 38
    .line 39
    sget-object p0, Ljhk;->d:Ljhk;

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_2
    sget-object p0, Ljhk;->e:Ljhk;

    .line 43
    .line 44
    :goto_0
    return-object p0
.end method

.method public final b(Lwyx;)Lorm;
    .locals 2

    .line 1
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    iget-object p0, p0, Ljhl;->c:Lntb;

    .line 6
    .line 7
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    new-instance v0, Livj;

    .line 11
    .line 12
    const/16 v1, 0xe

    .line 13
    .line 14
    invoke-direct {v0, p0, v1}, Livj;-><init>(Ljava/lang/Object;I)V

    .line 15
    .line 16
    .line 17
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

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
    invoke-static {p0}, Lorm;->K(Ljava/lang/Iterable;)Llut;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    new-instance v0, Liuo;

    .line 34
    .line 35
    const/4 v1, 0x4

    .line 36
    invoke-direct {v0, p0, v1}, Liuo;-><init>(Ljava/lang/Object;I)V

    .line 37
    .line 38
    .line 39
    sget-object p0, Lnqi;->b:Lnqi;

    .line 40
    .line 41
    invoke-virtual {p1, v0, p0}, Llut;->l(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    return-object p0
.end method

.method public final c()Lorm;
    .locals 6

    .line 1
    iget-object v0, p0, Ljhl;->n:Lorm;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Ljhl;->c:Lntb;

    .line 6
    .line 7
    invoke-interface {v0}, Lntb;->f()Lorm;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iput-object v0, p0, Ljhl;->n:Lorm;

    .line 16
    .line 17
    :cond_0
    iget-object v1, p0, Ljhl;->k:Loev;

    .line 18
    .line 19
    iget-object v2, p0, Ljhl;->e:Loee;

    .line 20
    .line 21
    iget-object p0, p0, Ljhl;->g:Ljava/util/concurrent/Executor;

    .line 22
    .line 23
    check-cast v1, Ljhy;

    .line 24
    .line 25
    invoke-virtual {v1}, Ljhy;->a()Lorm;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    invoke-static {v1, v2, p0}, Lqua;->p(Lycb;Loee;Ljava/util/concurrent/Executor;)Lorm;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    const/4 v2, 0x2

    .line 34
    new-array v2, v2, [Lycb;

    .line 35
    .line 36
    const/4 v3, 0x0

    .line 37
    aput-object v0, v2, v3

    .line 38
    .line 39
    const/4 v3, 0x1

    .line 40
    aput-object v1, v2, v3

    .line 41
    .line 42
    invoke-static {v2}, Lorm;->L([Lycb;)Llut;

    .line 43
    .line 44
    .line 45
    move-result-object v2

    .line 46
    new-instance v3, Lffi;

    .line 47
    .line 48
    const/16 v4, 0x14

    .line 49
    .line 50
    const/4 v5, 0x0

    .line 51
    invoke-direct {v3, v0, v1, v4, v5}, Lffi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {v2, v3, p0}, Llut;->l(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    return-object p0
.end method

.method public final d(I)Lorm;
    .locals 2

    .line 1
    iget-object v0, p0, Ljhl;->c:Lntb;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Lntb;->g(I)Lorm;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    new-instance v0, Ljhi;

    .line 8
    .line 9
    const/4 v1, 0x3

    .line 10
    invoke-direct {v0, v1}, Ljhi;-><init>(I)V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Ljhl;->g:Ljava/util/concurrent/Executor;

    .line 14
    .line 15
    invoke-virtual {p1, v0, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method

.method public final e(Lwyx;Lwyx;Lwyx;ZI)Lorm;
    .locals 8

    .line 1
    invoke-direct {p0, p1}, Ljhl;->m(Lwyx;)Lorm;

    .line 2
    .line 3
    .line 4
    move-result-object v2

    .line 5
    invoke-direct {p0, p2}, Ljhl;->m(Lwyx;)Lorm;

    .line 6
    .line 7
    .line 8
    move-result-object v3

    .line 9
    invoke-direct {p0, p3}, Ljhl;->m(Lwyx;)Lorm;

    .line 10
    .line 11
    .line 12
    move-result-object v4

    .line 13
    const/4 p1, 0x3

    .line 14
    new-array p1, p1, [Lycb;

    .line 15
    .line 16
    const/4 p2, 0x0

    .line 17
    aput-object v2, p1, p2

    .line 18
    .line 19
    const/4 p2, 0x1

    .line 20
    aput-object v3, p1, p2

    .line 21
    .line 22
    const/4 p2, 0x2

    .line 23
    aput-object v4, p1, p2

    .line 24
    .line 25
    invoke-static {p1}, Lorm;->L([Lycb;)Llut;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    new-instance v0, Lohi;

    .line 30
    .line 31
    const/4 v7, 0x1

    .line 32
    move-object v1, p0

    .line 33
    move v5, p4

    .line 34
    move v6, p5

    .line 35
    invoke-direct/range {v0 .. v7}, Lohi;-><init>(Ljhl;Lorm;Lorm;Lorm;ZII)V

    .line 36
    .line 37
    .line 38
    iget-object p0, v1, Ljhl;->g:Ljava/util/concurrent/Executor;

    .line 39
    .line 40
    invoke-virtual {p1, v0, p0}, Llut;->l(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    return-object p0
.end method

.method public final f(Lwyx;Ljava/lang/String;)Lorm;
    .locals 10

    .line 1
    invoke-virtual {p0}, Ljhl;->c()Lorm;

    .line 2
    .line 3
    .line 4
    move-result-object v3

    .line 5
    invoke-static {p2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Ljhl;->l:Ljao;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    iget v7, p0, Ljhl;->h:I

    .line 16
    .line 17
    shl-int/lit8 v6, v7, 0x1

    .line 18
    .line 19
    new-instance v4, Ljal;

    .line 20
    .line 21
    const v8, 0x7fffffff

    .line 22
    .line 23
    .line 24
    const/4 v9, 0x0

    .line 25
    const/4 v5, 0x0

    .line 26
    invoke-direct/range {v4 .. v9}, Ljal;-><init>(IIIIZ)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v0, p2, v4}, Ljao;->a(Ljava/lang/String;Ljal;)Lorm;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    goto :goto_0

    .line 34
    :cond_0
    sget-object v0, Lxed;->a:Lwyx;

    .line 35
    .line 36
    invoke-static {v0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    :goto_0
    move-object v2, v0

    .line 41
    const/4 v0, 0x2

    .line 42
    new-array v0, v0, [Lycb;

    .line 43
    .line 44
    const/4 v1, 0x0

    .line 45
    aput-object v2, v0, v1

    .line 46
    .line 47
    const/4 v1, 0x1

    .line 48
    aput-object v3, v0, v1

    .line 49
    .line 50
    invoke-static {v0}, Lorm;->L([Lycb;)Llut;

    .line 51
    .line 52
    .line 53
    move-result-object v7

    .line 54
    new-instance v0, Lude;

    .line 55
    .line 56
    const/4 v6, 0x1

    .line 57
    move-object v1, p0

    .line 58
    move-object v4, p1

    .line 59
    move-object v5, p2

    .line 60
    invoke-direct/range {v0 .. v6}, Lude;-><init>(Ljhl;Lorm;Lorm;Lwyx;Ljava/lang/String;I)V

    .line 61
    .line 62
    .line 63
    iget-object p0, v1, Ljhl;->g:Ljava/util/concurrent/Executor;

    .line 64
    .line 65
    invoke-virtual {v7, v0, p0}, Llut;->m(Lyag;Ljava/util/concurrent/Executor;)Lorm;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    return-object p0
.end method

.method public final g(Lwyx;)Lorm;
    .locals 1

    .line 1
    invoke-virtual {p0}, Ljhl;->c()Lorm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0, v0, p1}, Ljhl;->h(Lorm;Lwyx;)Lorm;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final h(Lorm;Lwyx;)Lorm;
    .locals 2

    .line 1
    new-instance v0, Livy;

    .line 2
    .line 3
    const/16 v1, 0xb

    .line 4
    .line 5
    invoke-direct {v0, p0, p2, v1}, Livy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Ljhl;->g:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    invoke-virtual {p1, v0, p0}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    return-object p0
.end method

.method public final i(ZLjhk;Lorm;Lwyx;)Lorm;
    .locals 3

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    sget-object p1, Ljhl;->a:Lxhg;

    .line 4
    .line 5
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    check-cast p1, Lxhd;

    .line 10
    .line 11
    const/16 p3, 0xea

    .line 12
    .line 13
    const-string v0, "EmojiKitchenBrowseZeroStateResultsFetcher.java"

    .line 14
    .line 15
    const-string v1, "com/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/data/EmojiKitchenBrowseZeroStateResultsFetcher"

    .line 16
    .line 17
    const-string v2, "getZeroStateResultsWithPreOrderRelevantContentInternal"

    .line 18
    .line 19
    invoke-interface {p1, v1, v2, p3, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    check-cast p1, Lxhd;

    .line 24
    .line 25
    const-string p3, "The condition is not satisfied for result type :%s"

    .line 26
    .line 27
    invoke-interface {p1, p3, p2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {p0, p4}, Ljhl;->g(Lwyx;)Lorm;

    .line 31
    .line 32
    .line 33
    move-result-object p3

    .line 34
    :cond_0
    return-object p3
.end method

.method public final k()V
    .locals 5

    .line 1
    new-instance v0, Ljao;

    .line 2
    .line 3
    iget-object v1, p0, Ljhl;->f:Landroid/content/Context;

    .line 4
    .line 5
    iget-object v2, p0, Ljhl;->j:Lqhw;

    .line 6
    .line 7
    iget-object v3, p0, Ljhl;->c:Lntb;

    .line 8
    .line 9
    invoke-direct {v0, v1, v2, v3}, Ljao;-><init>(Landroid/content/Context;Lqhw;Lntb;)V

    .line 10
    .line 11
    .line 12
    invoke-static {}, Ljaj;->a()Ljag;

    .line 13
    .line 14
    .line 15
    move-result-object v4

    .line 16
    invoke-static {v1, v2, v4, v0, v3}, Ljai;->c(Landroid/content/Context;Lqhw;Ljag;Ljao;Lntb;)Lnvt;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    invoke-virtual {v0}, Ljao;->d()V

    .line 21
    .line 22
    .line 23
    invoke-interface {v1}, Lnvt;->d()V

    .line 24
    .line 25
    .line 26
    iput-object v0, p0, Ljhl;->l:Ljao;

    .line 27
    .line 28
    iput-object v1, p0, Ljhl;->m:Lnvt;

    .line 29
    .line 30
    iget-object p0, p0, Ljhl;->d:Lizz;

    .line 31
    .line 32
    invoke-virtual {p0}, Lizz;->d()V

    .line 33
    .line 34
    .line 35
    return-void
.end method

.method public final l()V
    .locals 1

    .line 1
    iget-object v0, p0, Ljhl;->l:Ljao;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Ljao;->e()V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object v0, p0, Ljhl;->m:Lnvt;

    .line 9
    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    invoke-interface {v0}, Lnvt;->e()V

    .line 13
    .line 14
    .line 15
    :cond_1
    const/4 v0, 0x0

    .line 16
    iput-object v0, p0, Ljhl;->l:Ljao;

    .line 17
    .line 18
    iput-object v0, p0, Ljhl;->m:Lnvt;

    .line 19
    .line 20
    iget-object p0, p0, Ljhl;->d:Lizz;

    .line 21
    .line 22
    invoke-virtual {p0}, Lizz;->e()V

    .line 23
    .line 24
    .line 25
    return-void
.end method
