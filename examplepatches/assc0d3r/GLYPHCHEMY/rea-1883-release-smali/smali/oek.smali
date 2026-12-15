.class public final Loek;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loeo;


# static fields
.field public static final a:Lxhg;

.field private static volatile f:Loek;


# instance fields
.field public final b:Ljava/util/concurrent/atomic/AtomicReference;

.field public final c:Ljava/util/Map;

.field public final d:Loee;

.field public e:Lycb;

.field private final g:Loep;

.field private final h:Ljava/util/concurrent/Executor;

.field private i:Lycb;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/emoji/data/GlobalVariantsPreferences"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Loek;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method private constructor <init>(Landroid/content/Context;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 5
    .line 6
    sget-object v1, Loer;->a:Loer;

    .line 7
    .line 8
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Loek;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 12
    .line 13
    new-instance v0, Lj$/util/concurrent/ConcurrentHashMap;

    .line 14
    .line 15
    invoke-direct {v0}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Loek;->c:Ljava/util/Map;

    .line 19
    .line 20
    invoke-static {p1}, Loee;->b(Landroid/content/Context;)Loee;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    iput-object v0, p0, Loek;->d:Loee;

    .line 25
    .line 26
    invoke-static {p1}, Lnql;->a(Landroid/content/Context;)Llut;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    invoke-virtual {v0}, Llut;->q()Lycf;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    iput-object v0, p0, Loek;->h:Ljava/util/concurrent/Executor;

    .line 35
    .line 36
    new-instance v0, Lodv;

    .line 37
    .line 38
    invoke-direct {v0, p1}, Lodv;-><init>(Landroid/content/Context;)V

    .line 39
    .line 40
    .line 41
    iput-object v0, p0, Loek;->g:Loep;

    .line 42
    .line 43
    return-void
.end method

.method public static a(Landroid/content/Context;)Loek;
    .locals 2

    .line 1
    sget-object v0, Loek;->f:Loek;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    const-class v1, Loek;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    sget-object v0, Loek;->f:Loek;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    new-instance v0, Loek;

    .line 13
    .line 14
    invoke-direct {v0, p0}, Loek;-><init>(Landroid/content/Context;)V

    .line 15
    .line 16
    .line 17
    invoke-direct {v0}, Loek;->n()V

    .line 18
    .line 19
    .line 20
    sput-object v0, Loek;->f:Loek;

    .line 21
    .line 22
    :cond_0
    monitor-exit v1

    .line 23
    goto :goto_1

    .line 24
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    throw p0

    .line 26
    :catchall_0
    move-exception p0

    .line 27
    goto :goto_0

    .line 28
    :cond_1
    :goto_1
    return-object v0
.end method

.method public static c(Loer;)Loeq;
    .locals 2

    .line 1
    iget-object p0, p0, Loer;->b:Laaxu;

    .line 2
    .line 3
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    new-instance v0, Lnuz;

    .line 8
    .line 9
    const/4 v1, 0x7

    .line 10
    invoke-direct {v0, v1}, Lnuz;-><init>(I)V

    .line 11
    .line 12
    .line 13
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-interface {p0}, Lj$/util/stream/Stream;->findFirst()Lj$/util/Optional;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    invoke-virtual {p0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Loeq;

    .line 26
    .line 27
    return-object p0
.end method

.method public static k(Loer;)Loeq;
    .locals 2

    .line 1
    iget-object p0, p0, Loer;->b:Laaxu;

    .line 2
    .line 3
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    new-instance v0, Lnuz;

    .line 8
    .line 9
    const/16 v1, 0x8

    .line 10
    .line 11
    invoke-direct {v0, v1}, Lnuz;-><init>(I)V

    .line 12
    .line 13
    .line 14
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    invoke-interface {p0}, Lj$/util/stream/Stream;->findFirst()Lj$/util/Optional;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    invoke-virtual {p0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Loeq;

    .line 27
    .line 28
    return-object p0
.end method

.method public static l(Loeq;Loeq;Loeq;)Loer;
    .locals 1

    .line 1
    sget-object v0, Loer;->a:Loer;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-virtual {v0, p0}, Laawz;->ax(Loeq;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    if-eqz p1, :cond_1

    .line 13
    .line 14
    invoke-virtual {v0, p1}, Laawz;->ax(Loeq;)V

    .line 15
    .line 16
    .line 17
    :cond_1
    if-eqz p2, :cond_2

    .line 18
    .line 19
    invoke-virtual {v0, p2}, Laawz;->ax(Loeq;)V

    .line 20
    .line 21
    .line 22
    :cond_2
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Loer;

    .line 27
    .line 28
    return-object p0
.end method

.method private final n()V
    .locals 6

    .line 1
    iget-object v0, p0, Loek;->e:Lycb;

    .line 2
    .line 3
    const/4 v1, 0x0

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
    iget-object v0, p0, Loek;->e:Lycb;

    .line 13
    .line 14
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 15
    .line 16
    .line 17
    :cond_0
    iget-object v0, p0, Loek;->g:Loep;

    .line 18
    .line 19
    move-object v2, v0

    .line 20
    check-cast v2, Lodv;

    .line 21
    .line 22
    iget-object v3, v2, Lodv;->d:Lluk;

    .line 23
    .line 24
    invoke-virtual {v3}, Lluk;->h()Lycb;

    .line 25
    .line 26
    .line 27
    move-result-object v3

    .line 28
    new-instance v4, Lgeg;

    .line 29
    .line 30
    const/16 v5, 0x10

    .line 31
    .line 32
    invoke-direct {v4, v0, v5}, Lgeg;-><init>(Ljava/lang/Object;I)V

    .line 33
    .line 34
    .line 35
    iget-object v0, v2, Lodv;->b:Ljava/util/concurrent/Executor;

    .line 36
    .line 37
    sget v2, Lyab;->c:I

    .line 38
    .line 39
    new-instance v2, Lyaa;

    .line 40
    .line 41
    invoke-direct {v2, v3, v4}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 42
    .line 43
    .line 44
    invoke-static {v0, v2}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    invoke-interface {v3, v2, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 49
    .line 50
    .line 51
    iput-object v2, p0, Loek;->e:Lycb;

    .line 52
    .line 53
    const/4 v0, 0x2

    .line 54
    new-array v0, v0, [Lycb;

    .line 55
    .line 56
    aput-object v2, v0, v1

    .line 57
    .line 58
    iget-object v1, p0, Loek;->d:Loee;

    .line 59
    .line 60
    invoke-virtual {v1}, Loee;->i()Lycb;

    .line 61
    .line 62
    .line 63
    move-result-object v1

    .line 64
    const/4 v2, 0x1

    .line 65
    aput-object v1, v0, v2

    .line 66
    .line 67
    new-instance v1, Laccp;

    .line 68
    .line 69
    invoke-static {v0}, Lwyx;->p([Ljava/lang/Object;)Lwyx;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    invoke-direct {v1, v2, v0}, Laccp;-><init>(ZLwyx;)V

    .line 74
    .line 75
    .line 76
    new-instance v0, Liuo;

    .line 77
    .line 78
    const/16 v2, 0xc

    .line 79
    .line 80
    invoke-direct {v0, p0, v2}, Liuo;-><init>(Ljava/lang/Object;I)V

    .line 81
    .line 82
    .line 83
    iget-object v2, p0, Loek;->h:Ljava/util/concurrent/Executor;

    .line 84
    .line 85
    invoke-virtual {v1, v0, v2}, Laccp;->b(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    iput-object v0, p0, Loek;->i:Lycb;

    .line 90
    .line 91
    new-instance v1, Lgcr;

    .line 92
    .line 93
    const/4 v3, 0x3

    .line 94
    invoke-direct {v1, p0, v3}, Lgcr;-><init>(Loek;I)V

    .line 95
    .line 96
    .line 97
    new-instance p0, Lybp;

    .line 98
    .line 99
    invoke-direct {p0, v0, v1}, Lybp;-><init>(Lycb;Lybn;)V

    .line 100
    .line 101
    .line 102
    invoke-interface {v0, p0, v2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 103
    .line 104
    .line 105
    return-void
.end method


# virtual methods
.method public final b(Ljava/lang/String;)Loeq;
    .locals 2

    .line 1
    iget-object p0, p0, Loek;->d:Loee;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Loee;->c(Ljava/lang/String;)Loel;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sget-object v1, Loel;->d:Loel;

    .line 8
    .line 9
    if-ne v0, v1, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Loee;->j(Ljava/lang/String;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {p0, v0}, Loee;->h(Ljava/lang/String;)Lwyx;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-virtual {p0, p1}, Lwyx;->indexOf(Ljava/lang/Object;)I

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    div-int/lit8 p0, p0, 0x6

    .line 24
    .line 25
    rem-int/lit8 p0, p0, 0x2

    .line 26
    .line 27
    add-int/lit8 p0, p0, 0x1

    .line 28
    .line 29
    invoke-static {p0}, La;->at(I)I

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    if-eqz p0, :cond_0

    .line 34
    .line 35
    sget-object p1, Loeq;->a:Loeq;

    .line 36
    .line 37
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    invoke-virtual {p1}, Laawz;->O()V

    .line 42
    .line 43
    .line 44
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 45
    .line 46
    check-cast v0, Loeq;

    .line 47
    .line 48
    add-int/lit8 p0, p0, -0x1

    .line 49
    .line 50
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    iput-object p0, v0, Loeq;->c:Ljava/lang/Object;

    .line 55
    .line 56
    const/4 p0, 0x3

    .line 57
    iput p0, v0, Loeq;->b:I

    .line 58
    .line 59
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    check-cast p0, Loeq;

    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_0
    const/4 p0, 0x0

    .line 67
    :goto_0
    return-object p0
.end method

.method final d()Loeq;
    .locals 2

    .line 1
    iget-object p0, p0, Loek;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Loer;

    .line 8
    .line 9
    iget-object p0, p0, Loer;->b:Laaxu;

    .line 10
    .line 11
    new-instance v0, Loej;

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-direct {v0, v1}, Loej;-><init>(I)V

    .line 15
    .line 16
    .line 17
    invoke-static {p0, v0}, Lwcs;->ar(Ljava/lang/Iterable;Lwrm;)I

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-gez v0, :cond_0

    .line 22
    .line 23
    const/4 p0, 0x0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    invoke-interface {p0, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Loeq;

    .line 30
    .line 31
    :goto_0
    return-object p0
.end method

.method public final e()Lycb;
    .locals 0

    .line 1
    iget-object p0, p0, Loek;->i:Lycb;

    .line 2
    .line 3
    invoke-static {p0}, Lxku;->aj(Lycb;)Lycb;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final f(Ljava/lang/String;)Ljava/lang/String;
    .locals 7

    .line 1
    iget-object v0, p0, Loek;->d:Loee;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Loee;->c(Ljava/lang/String;)Loel;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {v0, p1}, Loee;->j(Ljava/lang/String;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    const/4 v3, 0x0

    .line 12
    if-eqz v1, :cond_5

    .line 13
    .line 14
    iget-object v4, p0, Loek;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 15
    .line 16
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v4

    .line 20
    check-cast v4, Loer;

    .line 21
    .line 22
    sget-object v5, Loee;->b:Loer;

    .line 23
    .line 24
    invoke-virtual {v4, v5}, Laaxe;->equals(Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    move-result v4

    .line 28
    if-nez v4, :cond_5

    .line 29
    .line 30
    invoke-virtual {p0}, Loek;->g()Loeq;

    .line 31
    .line 32
    .line 33
    move-result-object v4

    .line 34
    invoke-virtual {p0}, Loek;->d()Loeq;

    .line 35
    .line 36
    .line 37
    move-result-object v5

    .line 38
    invoke-virtual {v1}, Loel;->ordinal()I

    .line 39
    .line 40
    .line 41
    move-result v1

    .line 42
    if-eqz v1, :cond_4

    .line 43
    .line 44
    const/4 v6, 0x1

    .line 45
    if-eq v1, v6, :cond_3

    .line 46
    .line 47
    const/4 v6, 0x2

    .line 48
    if-eq v1, v6, :cond_2

    .line 49
    .line 50
    const/4 v6, 0x3

    .line 51
    if-eq v1, v6, :cond_1

    .line 52
    .line 53
    const/4 v2, 0x4

    .line 54
    if-ne v1, v2, :cond_0

    .line 55
    .line 56
    iget-object p0, p0, Loek;->c:Ljava/util/Map;

    .line 57
    .line 58
    invoke-virtual {v0, p1}, Loee;->j(Ljava/lang/String;)Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    move-object v3, p0

    .line 67
    check-cast v3, Ljava/lang/String;

    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_0
    new-instance p0, Ljava/lang/RuntimeException;

    .line 71
    .line 72
    invoke-direct {p0, v3, v3}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 73
    .line 74
    .line 75
    throw p0

    .line 76
    :cond_1
    if-eqz v5, :cond_5

    .line 77
    .line 78
    if-eqz v4, :cond_5

    .line 79
    .line 80
    invoke-virtual {p0, p1}, Loek;->b(Ljava/lang/String;)Loeq;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    invoke-static {v4, v5, p1}, Loek;->l(Loeq;Loeq;Loeq;)Loer;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    invoke-virtual {p0, v2, p1}, Loek;->m(Ljava/lang/String;Loer;)Ljava/lang/String;

    .line 89
    .line 90
    .line 91
    move-result-object v3

    .line 92
    goto :goto_0

    .line 93
    :cond_2
    if-eqz v5, :cond_5

    .line 94
    .line 95
    if-eqz v4, :cond_5

    .line 96
    .line 97
    sget-object p1, Loer;->a:Loer;

    .line 98
    .line 99
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 100
    .line 101
    .line 102
    move-result-object p1

    .line 103
    invoke-virtual {p1, v4}, Laawz;->ax(Loeq;)V

    .line 104
    .line 105
    .line 106
    invoke-virtual {p1, v5}, Laawz;->ax(Loeq;)V

    .line 107
    .line 108
    .line 109
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 110
    .line 111
    .line 112
    move-result-object p1

    .line 113
    check-cast p1, Loer;

    .line 114
    .line 115
    invoke-virtual {p0, v2, p1}, Loek;->m(Ljava/lang/String;Loer;)Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    move-result-object v3

    .line 119
    goto :goto_0

    .line 120
    :cond_3
    if-eqz v5, :cond_5

    .line 121
    .line 122
    sget-object p1, Loer;->a:Loer;

    .line 123
    .line 124
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 125
    .line 126
    .line 127
    move-result-object p1

    .line 128
    invoke-virtual {p1, v5}, Laawz;->ax(Loeq;)V

    .line 129
    .line 130
    .line 131
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 132
    .line 133
    .line 134
    move-result-object p1

    .line 135
    check-cast p1, Loer;

    .line 136
    .line 137
    invoke-virtual {p0, v2, p1}, Loek;->m(Ljava/lang/String;Loer;)Ljava/lang/String;

    .line 138
    .line 139
    .line 140
    move-result-object v3

    .line 141
    goto :goto_0

    .line 142
    :cond_4
    if-eqz v4, :cond_5

    .line 143
    .line 144
    sget-object p1, Loer;->a:Loer;

    .line 145
    .line 146
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 147
    .line 148
    .line 149
    move-result-object p1

    .line 150
    invoke-virtual {p1, v4}, Laawz;->ax(Loeq;)V

    .line 151
    .line 152
    .line 153
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 154
    .line 155
    .line 156
    move-result-object p1

    .line 157
    check-cast p1, Loer;

    .line 158
    .line 159
    invoke-virtual {p0, v2, p1}, Loek;->m(Ljava/lang/String;Loer;)Ljava/lang/String;

    .line 160
    .line 161
    .line 162
    move-result-object v3

    .line 163
    :cond_5
    :goto_0
    return-object v3
.end method

.method final g()Loeq;
    .locals 2

    .line 1
    iget-object p0, p0, Loek;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Loer;

    .line 8
    .line 9
    iget-object p0, p0, Loer;->b:Laaxu;

    .line 10
    .line 11
    new-instance v0, Lfzb;

    .line 12
    .line 13
    const/16 v1, 0x9

    .line 14
    .line 15
    invoke-direct {v0, v1}, Lfzb;-><init>(I)V

    .line 16
    .line 17
    .line 18
    invoke-static {p0, v0}, Lwcs;->ar(Ljava/lang/Iterable;Lwrm;)I

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-gez v0, :cond_0

    .line 23
    .line 24
    const/4 p0, 0x0

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    invoke-interface {p0, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    check-cast p0, Loeq;

    .line 31
    .line 32
    :goto_0
    return-object p0
.end method

.method public final h()V
    .locals 0

    .line 1
    invoke-direct {p0}, Loek;->n()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final i(Ljava/lang/String;)Z
    .locals 8

    .line 1
    invoke-virtual {p0, p1}, Loek;->f(Ljava/lang/String;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const/4 v1, 0x0

    .line 10
    if-nez v0, :cond_5

    .line 11
    .line 12
    iget-object v0, p0, Loek;->d:Loee;

    .line 13
    .line 14
    invoke-virtual {v0, p1}, Loee;->c(Ljava/lang/String;)Loel;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    if-eqz v2, :cond_5

    .line 19
    .line 20
    invoke-virtual {v0, p1}, Loee;->d(Ljava/lang/String;)Loer;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    if-eqz v3, :cond_5

    .line 25
    .line 26
    invoke-virtual {v2}, Loel;->ordinal()I

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    const/4 v4, 0x0

    .line 31
    const/16 v5, 0x9

    .line 32
    .line 33
    const/4 v6, 0x1

    .line 34
    if-eqz v2, :cond_3

    .line 35
    .line 36
    if-eq v2, v6, :cond_2

    .line 37
    .line 38
    const/4 v7, 0x2

    .line 39
    if-eq v2, v7, :cond_1

    .line 40
    .line 41
    const/4 v7, 0x3

    .line 42
    if-eq v2, v7, :cond_0

    .line 43
    .line 44
    const/4 v1, 0x4

    .line 45
    if-ne v2, v1, :cond_4

    .line 46
    .line 47
    iget-object v1, p0, Loek;->c:Ljava/util/Map;

    .line 48
    .line 49
    invoke-virtual {v0, p1}, Loee;->j(Ljava/lang/String;)Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    invoke-interface {v1, v0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    goto/16 :goto_0

    .line 57
    .line 58
    :cond_0
    iget-object p1, v3, Loer;->b:Laaxu;

    .line 59
    .line 60
    invoke-interface {p1}, Laaxu;->size()I

    .line 61
    .line 62
    .line 63
    move-result p1

    .line 64
    if-ne p1, v7, :cond_4

    .line 65
    .line 66
    iget-object p1, v3, Loer;->b:Laaxu;

    .line 67
    .line 68
    new-instance v0, Loej;

    .line 69
    .line 70
    invoke-direct {v0, v1}, Loej;-><init>(I)V

    .line 71
    .line 72
    .line 73
    invoke-static {p1, v0}, Lwcs;->aF(Ljava/lang/Iterable;Lwrm;)Z

    .line 74
    .line 75
    .line 76
    move-result p1

    .line 77
    if-eqz p1, :cond_4

    .line 78
    .line 79
    iget-object p1, v3, Loer;->b:Laaxu;

    .line 80
    .line 81
    new-instance v0, Lfzb;

    .line 82
    .line 83
    invoke-direct {v0, v5}, Lfzb;-><init>(I)V

    .line 84
    .line 85
    .line 86
    invoke-static {p1, v0}, Lwcs;->aF(Ljava/lang/Iterable;Lwrm;)Z

    .line 87
    .line 88
    .line 89
    move-result p1

    .line 90
    if-eqz p1, :cond_4

    .line 91
    .line 92
    iget-object p1, p0, Loek;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 93
    .line 94
    invoke-static {v3}, Loek;->k(Loer;)Loeq;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    invoke-static {v3}, Loek;->c(Loer;)Loeq;

    .line 99
    .line 100
    .line 101
    move-result-object v1

    .line 102
    invoke-static {v0, v1, v4}, Loek;->l(Loeq;Loeq;Loeq;)Loer;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    invoke-virtual {p1, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 107
    .line 108
    .line 109
    goto/16 :goto_0

    .line 110
    .line 111
    :cond_1
    iget-object p1, v3, Loer;->b:Laaxu;

    .line 112
    .line 113
    invoke-interface {p1}, Laaxu;->size()I

    .line 114
    .line 115
    .line 116
    move-result p1

    .line 117
    if-ne p1, v7, :cond_4

    .line 118
    .line 119
    iget-object p1, v3, Loer;->b:Laaxu;

    .line 120
    .line 121
    new-instance v0, Loej;

    .line 122
    .line 123
    invoke-direct {v0, v1}, Loej;-><init>(I)V

    .line 124
    .line 125
    .line 126
    invoke-static {p1, v0}, Lwcs;->aF(Ljava/lang/Iterable;Lwrm;)Z

    .line 127
    .line 128
    .line 129
    move-result p1

    .line 130
    if-eqz p1, :cond_4

    .line 131
    .line 132
    iget-object p1, v3, Loer;->b:Laaxu;

    .line 133
    .line 134
    new-instance v0, Lfzb;

    .line 135
    .line 136
    invoke-direct {v0, v5}, Lfzb;-><init>(I)V

    .line 137
    .line 138
    .line 139
    invoke-static {p1, v0}, Lwcs;->aF(Ljava/lang/Iterable;Lwrm;)Z

    .line 140
    .line 141
    .line 142
    move-result p1

    .line 143
    if-eqz p1, :cond_4

    .line 144
    .line 145
    iget-object p1, p0, Loek;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 146
    .line 147
    invoke-virtual {p1, v3}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 148
    .line 149
    .line 150
    goto :goto_0

    .line 151
    :cond_2
    iget-object p1, v3, Loer;->b:Laaxu;

    .line 152
    .line 153
    invoke-interface {p1}, Laaxu;->size()I

    .line 154
    .line 155
    .line 156
    move-result p1

    .line 157
    if-ne p1, v6, :cond_4

    .line 158
    .line 159
    iget-object p1, v3, Loer;->b:Laaxu;

    .line 160
    .line 161
    new-instance v0, Loej;

    .line 162
    .line 163
    invoke-direct {v0, v1}, Loej;-><init>(I)V

    .line 164
    .line 165
    .line 166
    invoke-static {p1, v0}, Lwcs;->aF(Ljava/lang/Iterable;Lwrm;)Z

    .line 167
    .line 168
    .line 169
    move-result p1

    .line 170
    if-eqz p1, :cond_4

    .line 171
    .line 172
    iget-object p1, p0, Loek;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 173
    .line 174
    invoke-virtual {p0}, Loek;->g()Loeq;

    .line 175
    .line 176
    .line 177
    move-result-object v0

    .line 178
    invoke-static {v3}, Loek;->c(Loer;)Loeq;

    .line 179
    .line 180
    .line 181
    move-result-object v1

    .line 182
    invoke-static {v0, v1, v4}, Loek;->l(Loeq;Loeq;Loeq;)Loer;

    .line 183
    .line 184
    .line 185
    move-result-object v0

    .line 186
    invoke-virtual {p1, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 187
    .line 188
    .line 189
    goto :goto_0

    .line 190
    :cond_3
    iget-object p1, v3, Loer;->b:Laaxu;

    .line 191
    .line 192
    invoke-interface {p1}, Laaxu;->size()I

    .line 193
    .line 194
    .line 195
    move-result p1

    .line 196
    if-ne p1, v6, :cond_4

    .line 197
    .line 198
    iget-object p1, v3, Loer;->b:Laaxu;

    .line 199
    .line 200
    new-instance v0, Lfzb;

    .line 201
    .line 202
    invoke-direct {v0, v5}, Lfzb;-><init>(I)V

    .line 203
    .line 204
    .line 205
    invoke-static {p1, v0}, Lwcs;->aF(Ljava/lang/Iterable;Lwrm;)Z

    .line 206
    .line 207
    .line 208
    move-result p1

    .line 209
    if-eqz p1, :cond_4

    .line 210
    .line 211
    iget-object p1, p0, Loek;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 212
    .line 213
    invoke-static {v3}, Loek;->k(Loer;)Loeq;

    .line 214
    .line 215
    .line 216
    move-result-object v0

    .line 217
    invoke-virtual {p0}, Loek;->d()Loeq;

    .line 218
    .line 219
    .line 220
    move-result-object v1

    .line 221
    invoke-static {v0, v1, v4}, Loek;->l(Loeq;Loeq;Loeq;)Loer;

    .line 222
    .line 223
    .line 224
    move-result-object v0

    .line 225
    invoke-virtual {p1, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 226
    .line 227
    .line 228
    :cond_4
    :goto_0
    iget-object p1, p0, Loek;->g:Loep;

    .line 229
    .line 230
    sget-object v0, Loei;->a:Loei;

    .line 231
    .line 232
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 233
    .line 234
    .line 235
    move-result-object v0

    .line 236
    iget-object v1, p0, Loek;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 237
    .line 238
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 239
    .line 240
    .line 241
    move-result-object v1

    .line 242
    check-cast v1, Loer;

    .line 243
    .line 244
    invoke-virtual {v0}, Laawz;->O()V

    .line 245
    .line 246
    .line 247
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 248
    .line 249
    check-cast v2, Loei;

    .line 250
    .line 251
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 252
    .line 253
    .line 254
    iput-object v1, v2, Loei;->c:Loer;

    .line 255
    .line 256
    iget v1, v2, Loei;->b:I

    .line 257
    .line 258
    or-int/2addr v1, v6

    .line 259
    iput v1, v2, Loei;->b:I

    .line 260
    .line 261
    iget-object p0, p0, Loek;->c:Ljava/util/Map;

    .line 262
    .line 263
    invoke-virtual {v0, p0}, Laawz;->aw(Ljava/util/Map;)V

    .line 264
    .line 265
    .line 266
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 267
    .line 268
    .line 269
    move-result-object p0

    .line 270
    check-cast p0, Loei;

    .line 271
    .line 272
    check-cast p1, Lodv;

    .line 273
    .line 274
    invoke-virtual {p1, p0}, Lodv;->a(Loei;)V

    .line 275
    .line 276
    .line 277
    move v1, v6

    .line 278
    :cond_5
    return v1
.end method

.method public final j()I
    .locals 0

    .line 1
    const/4 p0, 0x3

    .line 2
    return p0
.end method

.method public final m(Ljava/lang/String;Loer;)Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Loek;->d:Loee;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Loee;->a(Ljava/lang/String;)Loeb;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Loeb;->a:Lwze;

    .line 10
    .line 11
    invoke-virtual {p0, p2, p1}, Lwze;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    move-object p1, p0

    .line 16
    check-cast p1, Ljava/lang/String;

    .line 17
    .line 18
    :cond_0
    return-object p1
.end method
