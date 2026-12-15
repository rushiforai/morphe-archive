.class public final Lrig;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static volatile a:Lrig;


# instance fields
.field public final b:Ljava/lang/Object;

.field public final c:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 107
    new-instance v0, Lmod;

    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v1, Lxad;

    invoke-direct {v1}, Lxad;-><init>()V

    iput-object v1, p0, Lrig;->b:Ljava/lang/Object;

    iput-object v0, p0, Lrig;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/Class;Ljava/lang/Object;)V
    .locals 0

    .line 120
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lrig;->c:Ljava/lang/Object;

    iput-object p2, p0, Lrig;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 0

    .line 105
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lrig;->c:Ljava/lang/Object;

    iput-object p2, p0, Lrig;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/String;Lktq;Lktq;)V
    .locals 0

    .line 108
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    if-eqz p2, :cond_1

    if-eqz p3, :cond_0

    .line 109
    iput-object p1, p0, Lrig;->b:Ljava/lang/Object;

    iput-object p2, p0, Lrig;->c:Ljava/lang/Object;

    return-void

    .line 110
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    const-string p1, "Cannot construct an Api with a null ClientKey"

    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    throw p0

    :cond_1
    new-instance p0, Ljava/lang/NullPointerException;

    const-string p1, "Cannot construct an Api with a null ClientBuilder"

    .line 111
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    throw p0
.end method

.method public constructor <init>(Ljava/util/concurrent/Executor;)V
    .locals 1

    const/4 v0, 0x0

    .line 124
    invoke-static {p1, v0}, Lqpr;->d(Ljava/util/concurrent/Executor;Z)Lqpr;

    move-result-object p1

    invoke-direct {p0, p1}, Lrig;-><init>(Lqpr;)V

    return-void
.end method

.method public constructor <init>(Lpeb;)V
    .locals 1

    .line 114
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    sget-object v0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->a:Lxhg;

    new-instance v0, Lqer;

    .line 115
    invoke-direct {v0}, Lqer;-><init>()V

    iput-object v0, p0, Lrig;->c:Ljava/lang/Object;

    iput-object p1, p0, Lrig;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lqgg;)V
    .locals 0

    .line 121
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lrig;->b:Ljava/lang/Object;

    new-instance p1, Ljava/util/ArrayList;

    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    iput-object p1, p0, Lrig;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lqpr;)V
    .locals 2

    .line 123
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    const/4 v1, 0x1

    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    iput-object v0, p0, Lrig;->c:Ljava/lang/Object;

    iput-object p1, p0, Lrig;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lrig;)V
    .locals 1

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iget-object v0, p1, Lrig;->c:Ljava/lang/Object;

    iput-object v0, p0, Lrig;->c:Ljava/lang/Object;

    iget-object p1, p1, Lrig;->b:Ljava/lang/Object;

    check-cast p1, Lxad;

    .line 113
    invoke-virtual {p1}, Lxad;->g()Lxaf;

    move-result-object p1

    iput-object p1, p0, Lrig;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lrig;Lwyx;)V
    .locals 8

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p2, p0, Lrig;->c:Ljava/lang/Object;

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    if-eqz p1, :cond_1

    .line 8
    .line 9
    iget-object v1, p1, Lrig;->c:Ljava/lang/Object;

    .line 10
    .line 11
    move-object v2, p2

    .line 12
    check-cast v2, Lwyx;

    .line 13
    .line 14
    invoke-virtual {p2}, Lwyx;->size()I

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    check-cast v1, Lwyx;

    .line 19
    .line 20
    invoke-virtual {v1}, Lwyx;->size()I

    .line 21
    .line 22
    .line 23
    move-result v3

    .line 24
    if-ne v2, v3, :cond_1

    .line 25
    .line 26
    move v3, v0

    .line 27
    :goto_0
    if-ge v3, v2, :cond_0

    .line 28
    .line 29
    invoke-virtual {p2, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v4

    .line 33
    check-cast v4, Lpho;

    .line 34
    .line 35
    invoke-virtual {v1, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v5

    .line 39
    check-cast v5, Lpho;

    .line 40
    .line 41
    invoke-interface {v4}, Lpho;->i()Lskw;

    .line 42
    .line 43
    .line 44
    move-result-object v6

    .line 45
    invoke-interface {v5}, Lpho;->i()Lskw;

    .line 46
    .line 47
    .line 48
    move-result-object v7

    .line 49
    invoke-static {v6, v7}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 50
    .line 51
    .line 52
    move-result v6

    .line 53
    if-eqz v6, :cond_1

    .line 54
    .line 55
    invoke-interface {v4}, Lpho;->q()Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object v4

    .line 59
    invoke-interface {v5}, Lpho;->q()Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object v5

    .line 63
    invoke-static {v4, v5}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 64
    .line 65
    .line 66
    move-result v4

    .line 67
    if-eqz v4, :cond_1

    .line 68
    .line 69
    add-int/lit8 v3, v3, 0x1

    .line 70
    .line 71
    goto :goto_0

    .line 72
    :cond_0
    iget-object p1, p1, Lrig;->b:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast p1, [I

    .line 75
    .line 76
    array-length p2, p1

    .line 77
    invoke-static {p1, p2}, Ljava/util/Arrays;->copyOf([II)[I

    .line 78
    .line 79
    .line 80
    move-result-object p1

    .line 81
    iput-object p1, p0, Lrig;->b:Ljava/lang/Object;

    .line 82
    .line 83
    goto :goto_2

    .line 84
    :cond_1
    invoke-virtual {p2}, Lwyx;->size()I

    .line 85
    .line 86
    .line 87
    move-result p1

    .line 88
    new-array p1, p1, [I

    .line 89
    .line 90
    iput-object p1, p0, Lrig;->b:Ljava/lang/Object;

    .line 91
    .line 92
    :goto_1
    iget-object p1, p0, Lrig;->b:Ljava/lang/Object;

    .line 93
    .line 94
    check-cast p1, [I

    .line 95
    .line 96
    array-length p2, p1

    .line 97
    if-ge v0, p2, :cond_2

    .line 98
    .line 99
    aput v0, p1, v0

    .line 100
    .line 101
    add-int/lit8 v0, v0, 0x1

    .line 102
    .line 103
    goto :goto_1

    .line 104
    :cond_2
    :goto_2
    return-void
.end method

.method public constructor <init>(Lsci;Lscg;)V
    .locals 0

    .line 106
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lrig;->b:Ljava/lang/Object;

    iput-object p2, p0, Lrig;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lvet;)V
    .locals 1

    .line 112
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Lazo;

    invoke-direct {v0}, Lazo;-><init>()V

    iput-object v0, p0, Lrig;->b:Ljava/lang/Object;

    iput-object p1, p0, Lrig;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lxaf;)V
    .locals 0

    .line 122
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lrig;->c:Ljava/lang/Object;

    new-instance p1, Lxad;

    invoke-direct {p1}, Lxad;-><init>()V

    iput-object p1, p0, Lrig;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([B)V
    .locals 0

    .line 116
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance p1, Ljava/util/WeakHashMap;

    invoke-direct {p1}, Ljava/util/WeakHashMap;-><init>()V

    .line 117
    invoke-static {p1}, Lj$/util/DesugarCollections;->synchronizedMap(Ljava/util/Map;)Ljava/util/Map;

    move-result-object p1

    iput-object p1, p0, Lrig;->c:Ljava/lang/Object;

    new-instance p1, Ljava/util/WeakHashMap;

    .line 118
    invoke-direct {p1}, Ljava/util/WeakHashMap;-><init>()V

    .line 119
    invoke-static {p1}, Lj$/util/DesugarCollections;->synchronizedMap(Ljava/util/Map;)Ljava/util/Map;

    move-result-object p1

    iput-object p1, p0, Lrig;->b:Ljava/lang/Object;

    return-void
.end method

.method public static f(Ljava/lang/Class;)Lwrk;
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    :try_start_0
    invoke-virtual {p0, v0}, Ljava/lang/Class;->getDeclaredConstructor([Ljava/lang/Class;)Ljava/lang/reflect/Constructor;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    invoke-virtual {p0, v0}, Ljava/lang/reflect/Constructor;->newInstance([Ljava/lang/Object;)Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    check-cast p0, Lmnv;

    .line 11
    .line 12
    invoke-static {p0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 13
    .line 14
    .line 15
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/ReflectiveOperationException; {:try_start_0 .. :try_end_0} :catch_0

    .line 16
    goto :goto_0

    .line 17
    :catch_0
    sget-object p0, Lwpr;->a:Lwpr;

    .line 18
    .line 19
    :goto_0
    return-object p0
.end method

.method public static synthetic g()Lwze;
    .locals 4

    .line 1
    const/16 v0, 0x10

    .line 2
    .line 3
    new-array v0, v0, [Ljava/lang/Object;

    .line 4
    .line 5
    sget-object v1, Lldk;->b:Lldk;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    aput-object v1, v0, v2

    .line 9
    .line 10
    const-class v1, Lmoi;

    .line 11
    .line 12
    const/4 v2, 0x1

    .line 13
    aput-object v1, v0, v2

    .line 14
    .line 15
    sget-object v1, Lldk;->d:Lldk;

    .line 16
    .line 17
    const/4 v2, 0x2

    .line 18
    aput-object v1, v0, v2

    .line 19
    .line 20
    const-class v1, Lmok;

    .line 21
    .line 22
    const/4 v2, 0x3

    .line 23
    aput-object v1, v0, v2

    .line 24
    .line 25
    sget-object v1, Lldk;->p:Lldk;

    .line 26
    .line 27
    const/4 v2, 0x4

    .line 28
    aput-object v1, v0, v2

    .line 29
    .line 30
    const-class v1, Lmoh;

    .line 31
    .line 32
    const/4 v2, 0x5

    .line 33
    aput-object v1, v0, v2

    .line 34
    .line 35
    sget-object v1, Lldk;->f:Lldk;

    .line 36
    .line 37
    const/4 v2, 0x6

    .line 38
    aput-object v1, v0, v2

    .line 39
    .line 40
    const-class v1, Lmom;

    .line 41
    .line 42
    const/4 v2, 0x7

    .line 43
    aput-object v1, v0, v2

    .line 44
    .line 45
    sget-object v1, Lldk;->i:Lldk;

    .line 46
    .line 47
    const/16 v2, 0x8

    .line 48
    .line 49
    aput-object v1, v0, v2

    .line 50
    .line 51
    const-class v1, Lmol;

    .line 52
    .line 53
    const/16 v3, 0x9

    .line 54
    .line 55
    aput-object v1, v0, v3

    .line 56
    .line 57
    sget-object v1, Lldk;->j:Lldk;

    .line 58
    .line 59
    const/16 v3, 0xa

    .line 60
    .line 61
    aput-object v1, v0, v3

    .line 62
    .line 63
    const-class v1, Lmoo;

    .line 64
    .line 65
    const/16 v3, 0xb

    .line 66
    .line 67
    aput-object v1, v0, v3

    .line 68
    .line 69
    sget-object v1, Lldk;->l:Lldk;

    .line 70
    .line 71
    const/16 v3, 0xc

    .line 72
    .line 73
    aput-object v1, v0, v3

    .line 74
    .line 75
    const-class v1, Lmog;

    .line 76
    .line 77
    const/16 v3, 0xd

    .line 78
    .line 79
    aput-object v1, v0, v3

    .line 80
    .line 81
    sget-object v1, Lldk;->n:Lldk;

    .line 82
    .line 83
    const/16 v3, 0xe

    .line 84
    .line 85
    aput-object v1, v0, v3

    .line 86
    .line 87
    const-class v1, Lmop;

    .line 88
    .line 89
    const/16 v3, 0xf

    .line 90
    .line 91
    aput-object v1, v0, v3

    .line 92
    .line 93
    const/4 v1, 0x0

    .line 94
    invoke-static {v2, v0, v1}, Lxei;->a(I[Ljava/lang/Object;Lwza;)Lxei;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    return-object v0
.end method

.method public static m(J)Lrig;
    .locals 2

    .line 1
    new-instance v0, Lrig;

    .line 2
    .line 3
    sget-object v1, Ljava/lang/Long;->TYPE:Ljava/lang/Class;

    .line 4
    .line 5
    invoke-static {p0, p1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-direct {v0, v1, p0}, Lrig;-><init>(Ljava/lang/Class;Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method


# virtual methods
.method public final declared-synchronized a(Lvpu;)Lrif;
    .locals 8

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lrig;->b:Ljava/lang/Object;

    .line 3
    .line 4
    const-string v1, "expression-history.db"

    .line 5
    .line 6
    invoke-interface {v0, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object v2

    .line 10
    check-cast v2, Lrif;

    .line 11
    .line 12
    if-nez v2, :cond_1

    .line 13
    .line 14
    iget-object v2, p0, Lrig;->c:Ljava/lang/Object;

    .line 15
    .line 16
    move-object v3, v2

    .line 17
    check-cast v3, Lvet;

    .line 18
    .line 19
    iget-object v3, v3, Lvet;->a:Ljava/lang/Object;

    .line 20
    .line 21
    move-object v4, v3

    .line 22
    check-cast v4, Lrig;

    .line 23
    .line 24
    iget-object v4, v4, Lrig;->c:Ljava/lang/Object;

    .line 25
    .line 26
    new-instance v5, Lrif;

    .line 27
    .line 28
    if-eqz v4, :cond_0

    .line 29
    .line 30
    move-object v4, v2

    .line 31
    check-cast v4, Lvet;

    .line 32
    .line 33
    iget-object v4, v4, Lvet;->b:Ljava/lang/Object;

    .line 34
    .line 35
    move-object v6, v2

    .line 36
    check-cast v6, Lvet;

    .line 37
    .line 38
    iget-object v6, v6, Lvet;->d:Ljava/lang/Object;

    .line 39
    .line 40
    check-cast v2, Lvet;

    .line 41
    .line 42
    iget-object v2, v2, Lvet;->c:Ljava/lang/Object;

    .line 43
    .line 44
    new-instance v7, Lysr;

    .line 45
    .line 46
    invoke-direct {v7, v4, v6, v2}, Lysr;-><init>(Lactd;Lactd;Lactd;)V

    .line 47
    .line 48
    .line 49
    check-cast v3, Lrig;

    .line 50
    .line 51
    iget-object v2, v3, Lrig;->b:Ljava/lang/Object;

    .line 52
    .line 53
    invoke-direct {v5, v7, v2, p1}, Lrif;-><init>(Lysr;Lycf;Lvpu;)V

    .line 54
    .line 55
    .line 56
    invoke-interface {v0, v1, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-object v2, v5

    .line 60
    goto :goto_0

    .line 61
    :cond_0
    new-instance p1, Ljava/lang/NullPointerException;

    .line 62
    .line 63
    const-string v0, "Cannot return null from a non-@Nullable @Provides method"

    .line 64
    .line 65
    invoke-direct {p1, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    throw p1

    .line 69
    :cond_1
    iget-object v0, v2, Lrif;->a:Lvpu;

    .line 70
    .line 71
    invoke-virtual {p1, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 72
    .line 73
    .line 74
    move-result p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 75
    if-eqz p1, :cond_2

    .line 76
    .line 77
    :goto_0
    monitor-exit p0

    .line 78
    return-object v2

    .line 79
    :cond_2
    :try_start_1
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 80
    .line 81
    const-string v0, "Attempted to change SQL schema for expression-history.db"

    .line 82
    .line 83
    invoke-direct {p1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    throw p1

    .line 87
    :goto_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 88
    throw p1

    .line 89
    :catchall_0
    move-exception p1

    .line 90
    goto :goto_1
.end method

.method public final b(Ljava/lang/Class;Lqph;Lqpl;)V
    .locals 1

    .line 1
    const-string v0, "NotificationQueue.enqueue"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lrig;->b:Ljava/lang/Object;

    .line 7
    .line 8
    :try_start_0
    check-cast v0, Lqpr;

    .line 9
    .line 10
    invoke-virtual {v0, p1, p2, p3, p0}, Lqpr;->b(Ljava/lang/Class;Lqph;Lqpl;Lrig;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    .line 12
    .line 13
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 14
    .line 15
    .line 16
    return-void

    .line 17
    :catchall_0
    move-exception p0

    .line 18
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 19
    .line 20
    .line 21
    throw p0
.end method

.method public final c()V
    .locals 0

    .line 1
    iget-object p0, p0, Lrig;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lqpr;

    .line 4
    .line 5
    invoke-virtual {p0}, Lqpr;->f()V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final d(Lpho;)I
    .locals 6

    .line 1
    iget-object v0, p0, Lrig;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, [I

    .line 4
    .line 5
    array-length v1, v0

    .line 6
    const/4 v2, 0x0

    .line 7
    :goto_0
    if-ge v2, v1, :cond_1

    .line 8
    .line 9
    aget v3, v0, v2

    .line 10
    .line 11
    iget-object v4, p0, Lrig;->c:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast v4, Lwyx;

    .line 14
    .line 15
    invoke-virtual {v4, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v3

    .line 19
    check-cast v3, Lpho;

    .line 20
    .line 21
    if-eqz v3, :cond_0

    .line 22
    .line 23
    invoke-interface {p1}, Lpho;->i()Lskw;

    .line 24
    .line 25
    .line 26
    move-result-object v4

    .line 27
    invoke-interface {v3}, Lpho;->i()Lskw;

    .line 28
    .line 29
    .line 30
    move-result-object v5

    .line 31
    invoke-virtual {v4, v5}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    move-result v4

    .line 35
    if-eqz v4, :cond_0

    .line 36
    .line 37
    invoke-interface {p1}, Lpho;->q()Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v4

    .line 41
    invoke-interface {v3}, Lpho;->q()Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    invoke-static {v4, v3}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 46
    .line 47
    .line 48
    move-result v3

    .line 49
    if-nez v3, :cond_2

    .line 50
    .line 51
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_1
    const/4 v2, -0x1

    .line 55
    :cond_2
    return v2
.end method

.method public final e(Lpho;Z)Lpho;
    .locals 5

    .line 1
    invoke-virtual {p0, p1}, Lrig;->d(Lpho;)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-gez v0, :cond_0

    .line 7
    .line 8
    sget-object p2, Lpiq;->a:Lxhg;

    .line 9
    .line 10
    invoke-virtual {p2}, Lxgw;->c()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object p2

    .line 14
    check-cast p2, Lxhd;

    .line 15
    .line 16
    const/16 v0, 0xe54

    .line 17
    .line 18
    const-string v2, "InputMethodEntryManager.java"

    .line 19
    .line 20
    const-string v3, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager$DynamicRotationList"

    .line 21
    .line 22
    const-string v4, "getNextInputMethodEntry"

    .line 23
    .line 24
    invoke-interface {p2, v3, v4, v0, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object p2

    .line 28
    check-cast p2, Lxhd;

    .line 29
    .line 30
    iget-object p0, p0, Lrig;->c:Ljava/lang/Object;

    .line 31
    .line 32
    const-string v0, "Entry is not found: entry(%s), entryList(%s)"

    .line 33
    .line 34
    invoke-interface {p2, v0, p1, p0}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    add-int/lit8 v0, v0, 0x1

    .line 39
    .line 40
    iget-object p1, p0, Lrig;->b:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast p1, [I

    .line 43
    .line 44
    array-length v2, p1

    .line 45
    if-ne v0, v2, :cond_1

    .line 46
    .line 47
    if-eqz p2, :cond_2

    .line 48
    .line 49
    const/4 v0, 0x0

    .line 50
    :cond_1
    iget-object p0, p0, Lrig;->c:Ljava/lang/Object;

    .line 51
    .line 52
    aget p1, p1, v0

    .line 53
    .line 54
    check-cast p0, Lwyx;

    .line 55
    .line 56
    invoke-virtual {p0, p1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    move-object v1, p0

    .line 61
    check-cast v1, Lpho;

    .line 62
    .line 63
    :cond_2
    :goto_0
    return-object v1
.end method

.method public final h(Landroid/content/Context;Lldk;Lldi;)V
    .locals 3

    .line 1
    invoke-virtual {p2}, Lldk;->a()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    new-instance v1, Ljava/lang/StringBuilder;

    .line 6
    .line 7
    const-string v2, "Failed on fix: "

    .line 8
    .line 9
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 13
    .line 14
    .line 15
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    const-string v1, "AppDoctor"

    .line 20
    .line 21
    invoke-static {v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 22
    .line 23
    .line 24
    sget-object v0, Lldj;->a:Lldj;

    .line 25
    .line 26
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    invoke-virtual {p1}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    invoke-virtual {v0}, Laawz;->O()V

    .line 35
    .line 36
    .line 37
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 38
    .line 39
    check-cast v1, Lldj;

    .line 40
    .line 41
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    iget v2, v1, Lldj;->b:I

    .line 45
    .line 46
    or-int/lit8 v2, v2, 0x1

    .line 47
    .line 48
    iput v2, v1, Lldj;->b:I

    .line 49
    .line 50
    iput-object p1, v1, Lldj;->c:Ljava/lang/String;

    .line 51
    .line 52
    invoke-virtual {v0}, Laawz;->O()V

    .line 53
    .line 54
    .line 55
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 56
    .line 57
    check-cast p1, Lldj;

    .line 58
    .line 59
    invoke-virtual {p3}, Lldi;->a()I

    .line 60
    .line 61
    .line 62
    move-result p3

    .line 63
    iput p3, p1, Lldj;->g:I

    .line 64
    .line 65
    iget p3, p1, Lldj;->b:I

    .line 66
    .line 67
    or-int/lit8 p3, p3, 0x10

    .line 68
    .line 69
    iput p3, p1, Lldj;->b:I

    .line 70
    .line 71
    invoke-virtual {v0}, Laawz;->O()V

    .line 72
    .line 73
    .line 74
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 75
    .line 76
    check-cast p1, Lldj;

    .line 77
    .line 78
    const/4 p3, 0x6

    .line 79
    invoke-static {p3}, La;->an(I)I

    .line 80
    .line 81
    .line 82
    move-result p3

    .line 83
    iput p3, p1, Lldj;->f:I

    .line 84
    .line 85
    iget p3, p1, Lldj;->b:I

    .line 86
    .line 87
    or-int/lit8 p3, p3, 0x8

    .line 88
    .line 89
    iput p3, p1, Lldj;->b:I

    .line 90
    .line 91
    invoke-virtual {v0}, Laawz;->O()V

    .line 92
    .line 93
    .line 94
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 95
    .line 96
    check-cast p1, Lldj;

    .line 97
    .line 98
    invoke-virtual {p2}, Lldk;->a()I

    .line 99
    .line 100
    .line 101
    move-result p2

    .line 102
    iput p2, p1, Lldj;->e:I

    .line 103
    .line 104
    iget p2, p1, Lldj;->b:I

    .line 105
    .line 106
    or-int/lit8 p2, p2, 0x4

    .line 107
    .line 108
    iput p2, p1, Lldj;->b:I

    .line 109
    .line 110
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 111
    .line 112
    .line 113
    move-result-object p1

    .line 114
    check-cast p1, Lldj;

    .line 115
    .line 116
    iget-object p0, p0, Lrig;->c:Ljava/lang/Object;

    .line 117
    .line 118
    invoke-interface {p0, p1}, Lmnu;->a(Lldj;)V

    .line 119
    .line 120
    .line 121
    return-void
.end method

.method public final i(Landroid/content/Context;Llec;Lldi;)V
    .locals 0

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    iget p2, p2, Llec;->b:I

    .line 4
    .line 5
    invoke-static {p2}, Lldk;->b(I)Lldk;

    .line 6
    .line 7
    .line 8
    move-result-object p2

    .line 9
    if-nez p2, :cond_1

    .line 10
    .line 11
    sget-object p2, Lldk;->q:Lldk;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    sget-object p2, Lldk;->a:Lldk;

    .line 15
    .line 16
    :cond_1
    :goto_0
    invoke-virtual {p0, p1, p2, p3}, Lrig;->h(Landroid/content/Context;Lldk;Lldi;)V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method public final j(Landroid/content/Context;Lldk;Lldi;)V
    .locals 3

    .line 1
    sget-object v0, Lldj;->a:Lldj;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {p1}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    invoke-virtual {v0}, Laawz;->O()V

    .line 12
    .line 13
    .line 14
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 15
    .line 16
    check-cast v1, Lldj;

    .line 17
    .line 18
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    iget v2, v1, Lldj;->b:I

    .line 22
    .line 23
    or-int/lit8 v2, v2, 0x1

    .line 24
    .line 25
    iput v2, v1, Lldj;->b:I

    .line 26
    .line 27
    iput-object p1, v1, Lldj;->c:Ljava/lang/String;

    .line 28
    .line 29
    invoke-virtual {v0}, Laawz;->O()V

    .line 30
    .line 31
    .line 32
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 33
    .line 34
    check-cast p1, Lldj;

    .line 35
    .line 36
    invoke-virtual {p3}, Lldi;->a()I

    .line 37
    .line 38
    .line 39
    move-result p3

    .line 40
    iput p3, p1, Lldj;->g:I

    .line 41
    .line 42
    iget p3, p1, Lldj;->b:I

    .line 43
    .line 44
    or-int/lit8 p3, p3, 0x10

    .line 45
    .line 46
    iput p3, p1, Lldj;->b:I

    .line 47
    .line 48
    invoke-virtual {v0}, Laawz;->O()V

    .line 49
    .line 50
    .line 51
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 52
    .line 53
    check-cast p1, Lldj;

    .line 54
    .line 55
    const/4 p3, 0x5

    .line 56
    invoke-static {p3}, La;->an(I)I

    .line 57
    .line 58
    .line 59
    move-result p3

    .line 60
    iput p3, p1, Lldj;->f:I

    .line 61
    .line 62
    iget p3, p1, Lldj;->b:I

    .line 63
    .line 64
    or-int/lit8 p3, p3, 0x8

    .line 65
    .line 66
    iput p3, p1, Lldj;->b:I

    .line 67
    .line 68
    invoke-virtual {v0}, Laawz;->O()V

    .line 69
    .line 70
    .line 71
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 72
    .line 73
    check-cast p1, Lldj;

    .line 74
    .line 75
    invoke-virtual {p2}, Lldk;->a()I

    .line 76
    .line 77
    .line 78
    move-result p2

    .line 79
    iput p2, p1, Lldj;->e:I

    .line 80
    .line 81
    iget p2, p1, Lldj;->b:I

    .line 82
    .line 83
    or-int/lit8 p2, p2, 0x4

    .line 84
    .line 85
    iput p2, p1, Lldj;->b:I

    .line 86
    .line 87
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 88
    .line 89
    .line 90
    move-result-object p1

    .line 91
    check-cast p1, Lldj;

    .line 92
    .line 93
    iget-object p0, p0, Lrig;->c:Ljava/lang/Object;

    .line 94
    .line 95
    invoke-interface {p0, p1}, Lmnu;->a(Lldj;)V

    .line 96
    .line 97
    .line 98
    return-void
.end method

.method public final k(Landroid/content/Context;Lldi;)Z
    .locals 17

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    move-object/from16 v3, p2

    .line 6
    .line 7
    invoke-static {v2}, Lmpr;->e(Landroid/content/Context;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/4 v4, 0x0

    .line 12
    if-eqz v0, :cond_b

    .line 13
    .line 14
    invoke-static {v2}, Lpjh;->bp(Landroid/content/Context;)Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-eqz v0, :cond_b

    .line 19
    .line 20
    new-instance v0, Lmnz;

    .line 21
    .line 22
    invoke-direct {v0}, Lmnz;-><init>()V

    .line 23
    .line 24
    .line 25
    iput-object v2, v0, Lmnz;->b:Landroid/content/Context;

    .line 26
    .line 27
    iput-object v3, v0, Lmnz;->a:Lldi;

    .line 28
    .line 29
    iget-object v5, v1, Lrig;->c:Ljava/lang/Object;

    .line 30
    .line 31
    iput-object v5, v0, Lmnz;->c:Lmnu;

    .line 32
    .line 33
    invoke-virtual {v0}, Lmnz;->a()Lmoa;

    .line 34
    .line 35
    .line 36
    move-result-object v5

    .line 37
    :try_start_0
    new-instance v6, Lmns;

    .line 38
    .line 39
    invoke-direct {v6, v2}, Lmns;-><init>(Landroid/content/Context;)V
    :try_end_0
    .catch Landroid/os/RemoteException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_2

    .line 40
    .line 41
    .line 42
    :try_start_1
    new-instance v7, Lnyp;

    .line 43
    .line 44
    new-instance v0, Lvqp;

    .line 45
    .line 46
    invoke-direct {v0, v1, v6, v5}, Lvqp;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    invoke-direct {v7, v0}, Lnyp;-><init>(Lvqp;)V

    .line 50
    .line 51
    .line 52
    invoke-static {}, Lrig;->g()Lwze;

    .line 53
    .line 54
    .line 55
    move-result-object v8

    .line 56
    const-string v0, "get_fixes"

    .line 57
    .line 58
    invoke-virtual {v6}, Lmns;->a()Landroid/os/Bundle;

    .line 59
    .line 60
    .line 61
    move-result-object v9

    .line 62
    iget-object v10, v6, Lmns;->b:Landroid/content/ContentProviderClient;

    .line 63
    .line 64
    const/4 v11, 0x0

    .line 65
    invoke-virtual {v10, v0, v11, v9}, Landroid/content/ContentProviderClient;->call(Ljava/lang/String;Ljava/lang/String;Landroid/os/Bundle;)Landroid/os/Bundle;

    .line 66
    .line 67
    .line 68
    move-result-object v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 69
    const-string v9, "AppDoctorProviderClient"

    .line 70
    .line 71
    if-nez v0, :cond_0

    .line 72
    .line 73
    :try_start_2
    const-string v0, "Failed to get config from AppDoctorProvider."

    .line 74
    .line 75
    invoke-static {v9, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 76
    .line 77
    .line 78
    sget-object v0, Lxed;->a:Lwyx;

    .line 79
    .line 80
    goto :goto_0

    .line 81
    :cond_0
    const-string v10, "com.google.android.gms.common.appdoctor.teledoctorconfig"

    .line 82
    .line 83
    invoke-virtual {v0, v10}, Landroid/os/Bundle;->getByteArray(Ljava/lang/String;)[B

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    if-nez v0, :cond_1

    .line 88
    .line 89
    const-string v0, "TeleDoctor Config empty"

    .line 90
    .line 91
    invoke-static {v9, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 92
    .line 93
    .line 94
    sget-object v0, Lxed;->a:Lwyx;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 95
    .line 96
    goto :goto_0

    .line 97
    :cond_1
    :try_start_3
    sget-object v10, Laawt;->a:Laawt;

    .line 98
    .line 99
    sget-object v11, Lled;->a:Lled;

    .line 100
    .line 101
    array-length v12, v0

    .line 102
    invoke-static {v11, v0, v4, v12, v10}, Laaxe;->A(Laaxe;[BIILaawt;)Laaxe;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    invoke-static {v0}, Laaxe;->S(Laaxe;)V

    .line 107
    .line 108
    .line 109
    check-cast v0, Lled;

    .line 110
    .line 111
    iget-object v0, v0, Lled;->b:Laaxu;
    :try_end_3
    .catch Laaya; {:try_start_3 .. :try_end_3} :catch_0
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 112
    .line 113
    goto :goto_0

    .line 114
    :catch_0
    move-exception v0

    .line 115
    :try_start_4
    const-string v10, "Failed to parse TeleDoctorConfig."

    .line 116
    .line 117
    invoke-static {v9, v10, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 118
    .line 119
    .line 120
    sget-object v0, Lxed;->a:Lwyx;

    .line 121
    .line 122
    :goto_0
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 123
    .line 124
    .line 125
    move-result-object v0

    .line 126
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 127
    .line 128
    .line 129
    move-result v9

    .line 130
    if-eqz v9, :cond_a

    .line 131
    .line 132
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object v9

    .line 136
    check-cast v9, Llec;

    .line 137
    .line 138
    iget v10, v9, Llec;->b:I

    .line 139
    .line 140
    invoke-static {v10}, Lldk;->b(I)Lldk;

    .line 141
    .line 142
    .line 143
    move-result-object v10

    .line 144
    if-nez v10, :cond_2

    .line 145
    .line 146
    sget-object v10, Lldk;->q:Lldk;

    .line 147
    .line 148
    :cond_2
    invoke-virtual {v8, v10}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 149
    .line 150
    .line 151
    move-result v10

    .line 152
    if-nez v10, :cond_5

    .line 153
    .line 154
    iget-object v10, v5, Lmoa;->b:Landroid/content/Context;

    .line 155
    .line 156
    iget-object v11, v5, Lmoa;->a:Lldi;

    .line 157
    .line 158
    if-eqz v9, :cond_3

    .line 159
    .line 160
    iget v9, v9, Llec;->b:I

    .line 161
    .line 162
    invoke-static {v9}, Lldk;->b(I)Lldk;

    .line 163
    .line 164
    .line 165
    move-result-object v9

    .line 166
    if-nez v9, :cond_4

    .line 167
    .line 168
    sget-object v9, Lldk;->q:Lldk;

    .line 169
    .line 170
    goto :goto_2

    .line 171
    :cond_3
    sget-object v9, Lldk;->a:Lldk;

    .line 172
    .line 173
    :cond_4
    :goto_2
    invoke-virtual {v1, v10, v9, v11}, Lrig;->j(Landroid/content/Context;Lldk;Lldi;)V

    .line 174
    .line 175
    .line 176
    goto :goto_3

    .line 177
    :cond_5
    iget v10, v9, Llec;->b:I

    .line 178
    .line 179
    invoke-static {v10}, Lldk;->b(I)Lldk;

    .line 180
    .line 181
    .line 182
    move-result-object v10

    .line 183
    if-nez v10, :cond_6

    .line 184
    .line 185
    sget-object v10, Lldk;->q:Lldk;

    .line 186
    .line 187
    :cond_6
    invoke-virtual {v8, v10}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 188
    .line 189
    .line 190
    move-result-object v10

    .line 191
    check-cast v10, Ljava/lang/Class;

    .line 192
    .line 193
    invoke-static {v10}, Lrig;->f(Ljava/lang/Class;)Lwrk;

    .line 194
    .line 195
    .line 196
    move-result-object v10

    .line 197
    invoke-virtual {v10}, Lwrk;->f()Z

    .line 198
    .line 199
    .line 200
    move-result v11

    .line 201
    if-nez v11, :cond_7

    .line 202
    .line 203
    iget-object v10, v5, Lmoa;->b:Landroid/content/Context;

    .line 204
    .line 205
    iget-object v11, v5, Lmoa;->a:Lldi;

    .line 206
    .line 207
    invoke-virtual {v1, v10, v9, v11}, Lrig;->i(Landroid/content/Context;Llec;Lldi;)V

    .line 208
    .line 209
    .line 210
    goto :goto_3

    .line 211
    :cond_7
    new-instance v11, Lmny;

    .line 212
    .line 213
    iget-object v12, v9, Llec;->d:Ljava/lang/String;

    .line 214
    .line 215
    iget v13, v9, Llec;->b:I

    .line 216
    .line 217
    invoke-static {v13}, Lldk;->b(I)Lldk;

    .line 218
    .line 219
    .line 220
    move-result-object v13

    .line 221
    if-nez v13, :cond_8

    .line 222
    .line 223
    sget-object v13, Lldk;->q:Lldk;

    .line 224
    .line 225
    :cond_8
    iget-object v9, v9, Llec;->c:Lleb;

    .line 226
    .line 227
    if-nez v9, :cond_9

    .line 228
    .line 229
    sget-object v9, Lleb;->a:Lleb;

    .line 230
    .line 231
    :cond_9
    move-object v14, v9

    .line 232
    invoke-virtual {v10}, Lwrk;->b()Ljava/lang/Object;

    .line 233
    .line 234
    .line 235
    move-result-object v9

    .line 236
    sget-object v16, Lmny;->a:Lxaf;

    .line 237
    .line 238
    move-object v15, v9

    .line 239
    check-cast v15, Lmnv;

    .line 240
    .line 241
    invoke-direct/range {v11 .. v16}, Lmny;-><init>(Ljava/lang/String;Lldk;Lleb;Lmnv;Lxaf;)V

    .line 242
    .line 243
    .line 244
    invoke-virtual {v7, v11}, Lnyp;->h(Lmny;)V

    .line 245
    .line 246
    .line 247
    :goto_3
    goto :goto_1

    .line 248
    :cond_a
    invoke-virtual {v7, v5}, Lnyp;->g(Lmoa;)Lmoc;

    .line 249
    .line 250
    .line 251
    move-result-object v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 252
    :try_start_5
    iget-object v5, v0, Lmoc;->b:Ljava/lang/Object;

    .line 253
    .line 254
    invoke-interface {v5}, Lycb;->get()Ljava/lang/Object;

    .line 255
    .line 256
    .line 257
    iget-boolean v0, v0, Lmoc;->a:Z
    :try_end_5
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_5 .. :try_end_5} :catch_1
    .catch Ljava/lang/InterruptedException; {:try_start_5 .. :try_end_5} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_5 .. :try_end_5} :catch_1
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 258
    .line 259
    :try_start_6
    invoke-interface {v6}, Lmnt;->close()V
    :try_end_6
    .catch Landroid/os/RemoteException; {:try_start_6 .. :try_end_6} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_6 .. :try_end_6} :catch_2

    .line 260
    .line 261
    .line 262
    move v4, v0

    .line 263
    goto :goto_5

    .line 264
    :catch_1
    :try_start_7
    sget-object v0, Llec;->a:Llec;

    .line 265
    .line 266
    invoke-virtual {v1, v2, v0, v3}, Lrig;->i(Landroid/content/Context;Llec;Lldi;)V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_0

    .line 267
    .line 268
    .line 269
    :try_start_8
    invoke-interface {v6}, Lmnt;->close()V
    :try_end_8
    .catch Landroid/os/RemoteException; {:try_start_8 .. :try_end_8} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_8 .. :try_end_8} :catch_2

    .line 270
    .line 271
    .line 272
    goto :goto_5

    .line 273
    :catchall_0
    move-exception v0

    .line 274
    move-object v5, v0

    .line 275
    :try_start_9
    invoke-interface {v6}, Lmnt;->close()V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_1

    .line 276
    .line 277
    .line 278
    goto :goto_4

    .line 279
    :catchall_1
    move-exception v0

    .line 280
    :try_start_a
    invoke-virtual {v5, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 281
    .line 282
    .line 283
    :goto_4
    throw v5
    :try_end_a
    .catch Landroid/os/RemoteException; {:try_start_a .. :try_end_a} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_a .. :try_end_a} :catch_2

    .line 284
    :catch_2
    sget-object v0, Llec;->a:Llec;

    .line 285
    .line 286
    invoke-virtual {v1, v2, v0, v3}, Lrig;->i(Landroid/content/Context;Llec;Lldi;)V

    .line 287
    .line 288
    .line 289
    :cond_b
    :goto_5
    return v4
.end method

.method public final l(ZLcom/google/android/gms/common/api/Status;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lrig;->c:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    new-instance v1, Ljava/util/HashMap;

    .line 5
    .line 6
    invoke-direct {v1, v0}, Ljava/util/HashMap;-><init>(Ljava/util/Map;)V

    .line 7
    .line 8
    .line 9
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 10
    iget-object p0, p0, Lrig;->b:Ljava/lang/Object;

    .line 11
    .line 12
    monitor-enter p0

    .line 13
    :try_start_1
    new-instance v0, Ljava/util/HashMap;

    .line 14
    .line 15
    invoke-direct {v0, p0}, Ljava/util/HashMap;-><init>(Ljava/util/Map;)V

    .line 16
    .line 17
    .line 18
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 19
    invoke-interface {v1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 28
    .line 29
    .line 30
    move-result v1

    .line 31
    if-eqz v1, :cond_2

    .line 32
    .line 33
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    check-cast v1, Ljava/util/Map$Entry;

    .line 38
    .line 39
    if-nez p1, :cond_0

    .line 40
    .line 41
    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    check-cast v2, Ljava/lang/Boolean;

    .line 46
    .line 47
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 48
    .line 49
    .line 50
    move-result v2

    .line 51
    if-eqz v2, :cond_1

    .line 52
    .line 53
    :cond_0
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    check-cast v1, Lcom/google/android/gms/common/api/internal/BasePendingResult;

    .line 58
    .line 59
    invoke-virtual {v1, p2}, Lcom/google/android/gms/common/api/internal/BasePendingResult;->h(Lcom/google/android/gms/common/api/Status;)V

    .line 60
    .line 61
    .line 62
    :cond_1
    goto :goto_0

    .line 63
    :cond_2
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 72
    .line 73
    .line 74
    move-result v0

    .line 75
    if-eqz v0, :cond_5

    .line 76
    .line 77
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    check-cast v0, Ljava/util/Map$Entry;

    .line 82
    .line 83
    if-nez p1, :cond_3

    .line 84
    .line 85
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object v1

    .line 89
    check-cast v1, Ljava/lang/Boolean;

    .line 90
    .line 91
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 92
    .line 93
    .line 94
    move-result v1

    .line 95
    if-eqz v1, :cond_4

    .line 96
    .line 97
    :cond_3
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    check-cast v0, Llhc;

    .line 102
    .line 103
    new-instance v1, Lljf;

    .line 104
    .line 105
    invoke-direct {v1, p2}, Lljf;-><init>(Lcom/google/android/gms/common/api/Status;)V

    .line 106
    .line 107
    .line 108
    invoke-virtual {v0, v1}, Llhc;->k(Ljava/lang/Exception;)V

    .line 109
    .line 110
    .line 111
    :cond_4
    goto :goto_1

    .line 112
    :cond_5
    return-void

    .line 113
    :goto_2
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 114
    throw p1

    .line 115
    :catchall_0
    move-exception p1

    .line 116
    goto :goto_2

    .line 117
    :goto_3
    :try_start_3
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 118
    throw p0

    .line 119
    :catchall_1
    move-exception p0

    .line 120
    goto :goto_3
.end method
