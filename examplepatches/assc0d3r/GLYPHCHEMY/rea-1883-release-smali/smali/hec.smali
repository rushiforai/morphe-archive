.class public abstract Lhec;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lokn;
.implements Lheg;
.implements Loko;


# static fields
.field public static final b:Lxhg;


# instance fields
.field private a:Lpho;

.field public c:Landroid/content/Context;

.field protected d:Lqkv;

.field public e:Lpnp;

.field protected f:Lqge;

.field public g:Ljava/util/Map;

.field private gk:Lqif;

.field public h:Lqge;

.field public i:Ljava/util/Map;

.field public j:Lqhw;

.field public k:Z

.field private m:J

.field private n:J

.field private o:I

.field private p:Lycb;

.field private q:Lycb;

.field private r:Loki;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/extension/AbstractOpenableExtension"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhec;->b:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lqhr;->a:Lqhr;

    .line 5
    .line 6
    iput-object v0, p0, Lhec;->gk:Lqif;

    .line 7
    .line 8
    return-void
.end method

.method public static F(Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;)Lcom/google/android/libraries/inputmethod/metadata/ImeDef;
    .locals 3

    .line 1
    sget-object v0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->a:Lxhg;

    .line 2
    .line 3
    new-instance v0, Lqer;

    .line 4
    .line 5
    invoke-direct {v0}, Lqer;-><init>()V

    .line 6
    .line 7
    .line 8
    const-class v1, Lhec;

    .line 9
    .line 10
    invoke-virtual {v1}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    const-string v2, "_dummy"

    .line 19
    .line 20
    invoke-virtual {v1, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    invoke-virtual {v0, v1}, Lqer;->l(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    const-class v1, Lcom/google/android/libraries/inputmethod/ime/DummyIme;

    .line 28
    .line 29
    invoke-virtual {v1}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    invoke-virtual {v0, v1}, Lqer;->i(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    const-class v2, Lphf;

    .line 41
    .line 42
    invoke-virtual {v1, v2}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    check-cast v1, Lphf;

    .line 47
    .line 48
    const/4 v2, 0x0

    .line 49
    if-eqz v1, :cond_0

    .line 50
    .line 51
    iget-object v1, v1, Lphf;->a:Lpho;

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_0
    move-object v1, v2

    .line 55
    :goto_0
    if-eqz v1, :cond_1

    .line 56
    .line 57
    invoke-interface {v1}, Lpho;->i()Lskw;

    .line 58
    .line 59
    .line 60
    move-result-object v1

    .line 61
    goto :goto_1

    .line 62
    :cond_1
    move-object v1, v2

    .line 63
    :goto_1
    if-eqz v1, :cond_2

    .line 64
    .line 65
    iget-object v1, v1, Lskw;->g:Ljava/lang/String;

    .line 66
    .line 67
    invoke-virtual {v0, v1}, Lqer;->k(Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    goto :goto_2

    .line 71
    :cond_2
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    .line 72
    .line 73
    .line 74
    move-result-object v1

    .line 75
    invoke-virtual {v1}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    move-result-object v1

    .line 79
    invoke-virtual {v0, v1}, Lqer;->k(Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    :goto_2
    invoke-virtual {v0, p0}, Lqer;->j(Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {v0, v2}, Lqer;->b(Ljava/lang/String;)Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    return-object p0
.end method

.method protected static final ad(Ljava/util/Map;Lojw;)Lwze;
    .locals 2

    .line 1
    new-instance v0, Lwza;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    .line 5
    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-virtual {v0, p0}, Lwza;->j(Ljava/util/Map;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    const-string p0, "activation_source"

    .line 13
    .line 14
    invoke-virtual {v0, p0, p1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    const/4 p0, 0x0

    .line 18
    invoke-virtual {v0, p0}, Lwza;->f(Z)Lwze;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    return-object p0
.end method

.method private final c()V
    .locals 5

    .line 1
    iget-object v0, p0, Lhec;->p:Lycb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Lhec;->b:Lxhg;

    .line 6
    .line 7
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lxhd;

    .line 12
    .line 13
    const/16 v1, 0x22f

    .line 14
    .line 15
    const-string v2, "AbstractOpenableExtension.java"

    .line 16
    .line 17
    const-string v3, "com/google/android/apps/inputmethod/libs/extension/AbstractOpenableExtension"

    .line 18
    .line 19
    const-string v4, "maybeDestroyExistingKeyboardGroupManager"

    .line 20
    .line 21
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    check-cast v0, Lxhd;

    .line 26
    .line 27
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    const-string v2, "Destroy existing keyboard group manager in %s"

    .line 32
    .line 33
    invoke-virtual {v1}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    :cond_0
    iget-object v0, p0, Lhec;->p:Lycb;

    .line 41
    .line 42
    const/4 v1, 0x0

    .line 43
    iput-object v1, p0, Lhec;->p:Lycb;

    .line 44
    .line 45
    if-eqz v0, :cond_1

    .line 46
    .line 47
    new-instance v1, Lfzc;

    .line 48
    .line 49
    const/4 v2, 0x7

    .line 50
    invoke-direct {v1, p0, v2}, Lfzc;-><init>(Lhec;I)V

    .line 51
    .line 52
    .line 53
    sget-object p0, Lnqi;->a:Lnqi;

    .line 54
    .line 55
    new-instance v2, Lybp;

    .line 56
    .line 57
    invoke-direct {v2, v0, v1}, Lybp;-><init>(Lycb;Lybn;)V

    .line 58
    .line 59
    .line 60
    invoke-interface {v0, v2, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 61
    .line 62
    .line 63
    const/4 p0, 0x0

    .line 64
    invoke-interface {v0, p0}, Lycb;->cancel(Z)Z

    .line 65
    .line 66
    .line 67
    :cond_1
    return-void
.end method

.method private final t(Lqge;Ljava/util/Map;Lojw;)V
    .locals 8

    .line 1
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 2
    .line 3
    .line 4
    move-result-wide v5

    .line 5
    iget-object v0, p0, Lhec;->p:Lycb;

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    sget-object p1, Lhec;->b:Lxhg;

    .line 10
    .line 11
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    check-cast p1, Lxhd;

    .line 16
    .line 17
    const/16 p2, 0xef

    .line 18
    .line 19
    const-string p3, "AbstractOpenableExtension.java"

    .line 20
    .line 21
    const-string v0, "com/google/android/apps/inputmethod/libs/extension/AbstractOpenableExtension"

    .line 22
    .line 23
    const-string v1, "switchToKeyboard"

    .line 24
    .line 25
    invoke-interface {p1, v0, v1, p2, p3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    check-cast p1, Lxhd;

    .line 30
    .line 31
    const-string p2, "Keyboard group manager future is null when requesting new keyboard."

    .line 32
    .line 33
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    invoke-virtual {p0}, Loki;->L()V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_0
    iput-object p1, p0, Lhec;->h:Lqge;

    .line 45
    .line 46
    iput-object p2, p0, Lhec;->i:Ljava/util/Map;

    .line 47
    .line 48
    invoke-static {v0}, Lxku;->aj(Lycb;)Lycb;

    .line 49
    .line 50
    .line 51
    move-result-object v7

    .line 52
    new-instance v0, Lhdz;

    .line 53
    .line 54
    move-object v1, p0

    .line 55
    move-object v2, p1

    .line 56
    move-object v3, p2

    .line 57
    move-object v4, p3

    .line 58
    invoke-direct/range {v0 .. v6}, Lhdz;-><init>(Lhec;Lqge;Ljava/util/Map;Lojw;J)V

    .line 59
    .line 60
    .line 61
    sget-object p0, Lyav;->a:Lyav;

    .line 62
    .line 63
    invoke-static {v7, v0, p0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    iget-object p1, v1, Lhec;->q:Lycb;

    .line 68
    .line 69
    if-eqz p1, :cond_1

    .line 70
    .line 71
    const/4 p2, 0x0

    .line 72
    invoke-interface {p1, p2}, Lycb;->cancel(Z)Z

    .line 73
    .line 74
    .line 75
    :cond_1
    iput-object p0, v1, Lhec;->q:Lycb;

    .line 76
    .line 77
    :goto_0
    return-void
.end method


# virtual methods
.method public declared-synchronized B()Landroid/content/Context;
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lhec;->a:Lpho;

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-interface {v0}, Lpho;->a()Landroid/content/Context;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    iget-object v0, p0, Lhec;->c:Landroid/content/Context;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 12
    .line 13
    :goto_0
    monitor-exit p0

    .line 14
    return-object v0

    .line 15
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 16
    throw v0

    .line 17
    :catchall_0
    move-exception v0

    .line 18
    goto :goto_1
.end method

.method protected final declared-synchronized C()Lpho;
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lhec;->a:Lpho;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    monitor-exit p0

    .line 5
    return-object v0

    .line 6
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 7
    throw v0

    .line 8
    :catchall_0
    move-exception v0

    .line 9
    goto :goto_0
.end method

.method public final D()Lpnp;
    .locals 0

    .line 1
    iget-object p0, p0, Lhec;->e:Lpnp;

    .line 2
    .line 3
    return-object p0
.end method

.method public E()Lpnq;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const-string v0, "Expected in UI thread, but not."

    .line 6
    .line 7
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    return-object p0
.end method

.method protected I()Lqif;
    .locals 0

    .line 1
    iget-object p0, p0, Lhec;->gk:Lqif;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final declared-synchronized L()Lskw;
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lhec;->a:Lpho;

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-interface {v0}, Lpho;->i()Lskw;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-static {v0}, Lskw;->e(Ljava/util/Locale;)Lskw;

    .line 16
    .line 17
    .line 18
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 19
    :goto_0
    monitor-exit p0

    .line 20
    return-object v0

    .line 21
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 22
    throw v0

    .line 23
    :catchall_0
    move-exception v0

    .line 24
    goto :goto_1
.end method

.method protected M()Lycb;
    .locals 5

    .line 1
    sget-object v0, Lhec;->b:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x7a

    .line 10
    .line 11
    const-string v2, "AbstractOpenableExtension.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/extension/AbstractOpenableExtension"

    .line 14
    .line 15
    const-string v4, "createKeyboardGroupManagerListenableFuture"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    const-string v2, "Create keyboard group manager listenable future in %s"

    .line 28
    .line 29
    invoke-virtual {v1}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {p0}, Lhec;->b()I

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    if-nez v0, :cond_0

    .line 41
    .line 42
    const/4 p0, 0x0

    .line 43
    goto :goto_0

    .line 44
    :cond_0
    new-instance v1, Lpob;

    .line 45
    .line 46
    iget-object v2, p0, Lhec;->c:Landroid/content/Context;

    .line 47
    .line 48
    invoke-direct {v1, v2, v0}, Lpob;-><init>(Landroid/content/Context;I)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v1}, Lpob;->b()Lycb;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    new-instance v2, Lhea;

    .line 56
    .line 57
    invoke-direct {v2, p0, v0}, Lhea;-><init>(Lhec;I)V

    .line 58
    .line 59
    .line 60
    sget-object v0, Lyav;->a:Lyav;

    .line 61
    .line 62
    new-instance v3, Lybp;

    .line 63
    .line 64
    invoke-direct {v3, v1, v2}, Lybp;-><init>(Lycb;Lybn;)V

    .line 65
    .line 66
    .line 67
    invoke-interface {v1, v3, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 68
    .line 69
    .line 70
    new-instance v0, Lgeg;

    .line 71
    .line 72
    const/4 v2, 0x7

    .line 73
    invoke-direct {v0, p0, v2}, Lgeg;-><init>(Ljava/lang/Object;I)V

    .line 74
    .line 75
    .line 76
    sget-object p0, Lnqi;->b:Lnqi;

    .line 77
    .line 78
    sget v2, Lyab;->c:I

    .line 79
    .line 80
    new-instance v2, Lyaa;

    .line 81
    .line 82
    invoke-direct {v2, v1, v0}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 83
    .line 84
    .line 85
    invoke-static {p0, v2}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    invoke-interface {v1, v2, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 90
    .line 91
    .line 92
    move-object p0, v2

    .line 93
    :goto_0
    return-object p0
.end method

.method public final N(Ljava/util/Map;Lojw;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lhec;->e:Lpnp;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0}, Loki;->L()V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    invoke-virtual {p0, p1, p2}, Lhec;->u(Ljava/util/Map;Lojw;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    invoke-virtual {p1}, Loki;->dB()Lmrd;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    iget-object p2, p0, Lhec;->e:Lpnp;

    .line 25
    .line 26
    if-eqz p2, :cond_1

    .line 27
    .line 28
    invoke-interface {p1}, Lmrd;->u()Z

    .line 29
    .line 30
    .line 31
    move-result p1

    .line 32
    if-eqz p1, :cond_1

    .line 33
    .line 34
    invoke-interface {p2}, Lpnp;->eB()Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    const-string p2, "Expected in UI thread, but not."

    .line 43
    .line 44
    invoke-static {p2}, Lpjh;->aC(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    iget-object p0, p0, Loki;->e:Lokd;

    .line 48
    .line 49
    invoke-interface {p0, p1}, Lokd;->dZ(Ljava/lang/CharSequence;)V

    .line 50
    .line 51
    .line 52
    :cond_1
    :goto_0
    return-void
.end method

.method protected O(Lpnp;Z)V
    .locals 1

    .line 1
    sget-object v0, Lqgi;->a:Lqgi;

    .line 2
    .line 3
    invoke-interface {p1, v0}, Lpnp;->eW(Lqgi;)Landroid/view/View;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {v0, p1, p2}, Loki;->ae(Landroid/view/View;Z)V

    .line 12
    .line 13
    .line 14
    const/4 p1, 0x1

    .line 15
    iput-boolean p1, p0, Lhec;->k:Z

    .line 16
    .line 17
    return-void
.end method

.method public declared-synchronized P()V
    .locals 9

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Lhec;->k:Z

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {p0}, Lhec;->S()V

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Lhec;->gk:Lqif;

    .line 10
    .line 11
    sget-object v1, Lqhr;->a:Lqhr;

    .line 12
    .line 13
    if-eq v0, v1, :cond_0

    .line 14
    .line 15
    iget-wide v2, p0, Lhec;->m:J

    .line 16
    .line 17
    const-wide/16 v4, 0x0

    .line 18
    .line 19
    cmp-long v0, v2, v4

    .line 20
    .line 21
    if-lez v0, :cond_0

    .line 22
    .line 23
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 24
    .line 25
    .line 26
    move-result-wide v2

    .line 27
    iget-object v0, p0, Lhec;->j:Lqhw;

    .line 28
    .line 29
    iget-object v6, p0, Lhec;->gk:Lqif;

    .line 30
    .line 31
    iget-wide v7, p0, Lhec;->m:J

    .line 32
    .line 33
    sub-long/2addr v2, v7

    .line 34
    invoke-interface {v0, v6, v2, v3}, Lqhw;->p(Lqif;J)V

    .line 35
    .line 36
    .line 37
    iput-object v1, p0, Lhec;->gk:Lqif;

    .line 38
    .line 39
    iput-wide v4, p0, Lhec;->m:J
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 40
    .line 41
    :cond_0
    monitor-exit p0

    .line 42
    return-void

    .line 43
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 44
    throw v0

    .line 45
    :catchall_0
    move-exception v0

    .line 46
    goto :goto_0
.end method

.method public Q()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lhec;->P()V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lhec;->c()V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0}, Lhec;->M()Lycb;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    iput-object v0, p0, Lhec;->p:Lycb;

    .line 12
    .line 13
    return-void
.end method

.method public final R()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lhec;->Q()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final S()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lhec;->k:Z

    .line 3
    .line 4
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    const/4 v1, 0x0

    .line 9
    const/4 v2, 0x1

    .line 10
    invoke-virtual {v0, v1, v2}, Loki;->ae(Landroid/view/View;Z)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0}, Lhec;->y()V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0}, Lhec;->T()V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method protected T()V
    .locals 0

    .line 1
    return-void
.end method

.method protected U()V
    .locals 8

    .line 1
    iget v0, p0, Lhec;->o:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-ne v0, v1, :cond_0

    .line 5
    .line 6
    const/4 v0, 0x4

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 v0, 0x5

    .line 9
    :goto_0
    invoke-virtual {p0, v0}, Lhec;->aa(I)Lqif;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    sget-object v1, Lqhr;->a:Lqhr;

    .line 14
    .line 15
    const-wide/16 v2, 0x0

    .line 16
    .line 17
    if-eq v0, v1, :cond_1

    .line 18
    .line 19
    iget-wide v4, p0, Lhec;->n:J

    .line 20
    .line 21
    cmp-long v1, v4, v2

    .line 22
    .line 23
    if-lez v1, :cond_1

    .line 24
    .line 25
    iget-object v1, p0, Lhec;->j:Lqhw;

    .line 26
    .line 27
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 28
    .line 29
    .line 30
    move-result-wide v4

    .line 31
    iget-wide v6, p0, Lhec;->n:J

    .line 32
    .line 33
    sub-long/2addr v4, v6

    .line 34
    invoke-interface {v1, v0, v4, v5}, Lqhw;->p(Lqif;J)V

    .line 35
    .line 36
    .line 37
    :cond_1
    iput-wide v2, p0, Lhec;->n:J

    .line 38
    .line 39
    return-void
.end method

.method public final V(Ljava/util/Map;Lojw;)V
    .locals 7

    .line 1
    iget-object v0, p0, Lhec;->d:Lqkv;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v0, v0, Lqkv;->b:Ljava/lang/Class;

    .line 6
    .line 7
    invoke-virtual {v0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    new-instance v1, Lqju;

    .line 16
    .line 17
    const-string v2, "KeyboardLatency.OpenExtension."

    .line 18
    .line 19
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    sget-object v3, Lqjv;->g:Lqjv;

    .line 24
    .line 25
    const/4 v5, 0x0

    .line 26
    const/4 v6, 0x0

    .line 27
    const/4 v4, 0x1

    .line 28
    invoke-direct/range {v1 .. v6}, Lqju;-><init>(Ljava/lang/String;Lqif;ZLqge;Lqge;)V

    .line 29
    .line 30
    .line 31
    const-class v2, Lqju;

    .line 32
    .line 33
    monitor-enter v2

    .line 34
    :try_start_0
    sget-object v0, Lqju;->l:Lqju;

    .line 35
    .line 36
    if-eqz v0, :cond_0

    .line 37
    .line 38
    iget-boolean v0, v1, Lqju;->r:Z

    .line 39
    .line 40
    if-nez v0, :cond_0

    .line 41
    .line 42
    monitor-exit v2

    .line 43
    goto :goto_1

    .line 44
    :cond_0
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 45
    .line 46
    .line 47
    move-result-wide v3

    .line 48
    sput-wide v3, Lqju;->m:J

    .line 49
    .line 50
    sput-object v1, Lqju;->l:Lqju;

    .line 51
    .line 52
    monitor-exit v2

    .line 53
    goto :goto_1

    .line 54
    :goto_0
    monitor-exit v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 55
    throw p0

    .line 56
    :catchall_0
    move-exception v0

    .line 57
    move-object p0, v0

    .line 58
    goto :goto_0

    .line 59
    :cond_1
    :goto_1
    invoke-virtual {p0, p1, p2}, Lhec;->z(Ljava/util/Map;Lojw;)V

    .line 60
    .line 61
    .line 62
    return-void
.end method

.method public final W()V
    .locals 3

    .line 1
    iget-object v0, p0, Lhec;->f:Lqge;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lhec;->g:Ljava/util/Map;

    .line 6
    .line 7
    sget-object v2, Lojw;->c:Lojw;

    .line 8
    .line 9
    invoke-direct {p0, v0, v1, v2}, Lhec;->t(Lqge;Ljava/util/Map;Lojw;)V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    iget-object v0, p0, Lhec;->h:Lqge;

    .line 14
    .line 15
    if-eqz v0, :cond_1

    .line 16
    .line 17
    iget-object v1, p0, Lhec;->i:Ljava/util/Map;

    .line 18
    .line 19
    sget-object v2, Lojw;->c:Lojw;

    .line 20
    .line 21
    invoke-direct {p0, v0, v1, v2}, Lhec;->t(Lqge;Ljava/util/Map;Lojw;)V

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_1
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    invoke-virtual {p0}, Loki;->L()V

    .line 30
    .line 31
    .line 32
    :goto_0
    return-void
.end method

.method public final declared-synchronized X()Z
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lhec;->a:Lpho;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    monitor-exit p0

    .line 5
    if-eqz v0, :cond_0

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

    .line 11
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 12
    throw v0

    .line 13
    :catchall_0
    move-exception v0

    .line 14
    goto :goto_1
.end method

.method public synthetic Y()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public Z(Z)Z
    .locals 0

    .line 1
    return p1
.end method

.method public aa(I)Lqif;
    .locals 0

    .line 1
    sget-object p0, Lqhr;->a:Lqhr;

    .line 2
    .line 3
    return-object p0
.end method

.method public final ab()Loki;
    .locals 1

    .line 1
    iget-object p0, p0, Lhec;->r:Loki;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    return-object p0

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 7
    .line 8
    const-string v0, "Delegate is null! Openable extensions must not be interacted with unless they have a non-null delegate."

    .line 9
    .line 10
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final ac(Loki;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lhec;->r:Loki;

    .line 2
    .line 3
    return-void
.end method

.method public ae(IIII)V
    .locals 0

    .line 1
    return-void
.end method

.method public final af()Lysr;
    .locals 2

    .line 1
    iget-object p0, p0, Lhec;->r:Loki;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const-string v0, "Expected in UI thread, but not."

    .line 6
    .line 7
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0}, Loki;->y()Lpho;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    iget-object p0, p0, Loki;->e:Lokd;

    .line 17
    .line 18
    invoke-interface {v0}, Lpho;->g()Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    invoke-interface {p0}, Lokd;->b()I

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    invoke-interface {v0, v1, p0}, Lpho;->c(Lcom/google/android/libraries/inputmethod/metadata/ImeDef;I)Lysr;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    const/4 p0, 0x0

    .line 32
    :goto_0
    return-object p0
.end method

.method protected abstract b()I
.end method

.method public synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 6
    return-void
.end method

.method public synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    const/4 p1, 0x0

    .line 2
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public declared-synchronized fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 5

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object p2, Lhec;->b:Lxhg;

    .line 3
    .line 4
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 5
    .line 6
    .line 7
    move-result-object p3

    .line 8
    check-cast p3, Lxhd;

    .line 9
    .line 10
    const-string v0, "com/google/android/apps/inputmethod/libs/extension/AbstractOpenableExtension"

    .line 11
    .line 12
    const-string v1, "onActivate"

    .line 13
    .line 14
    const-string v2, "AbstractOpenableExtension.java"

    .line 15
    .line 16
    const/16 v3, 0xc0

    .line 17
    .line 18
    invoke-interface {p3, v0, v1, v3, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object p3

    .line 22
    check-cast p3, Lxhd;

    .line 23
    .line 24
    const-string v0, "onActivate(): %s"

    .line 25
    .line 26
    invoke-interface {p3, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 30
    .line 31
    .line 32
    move-result-object p3

    .line 33
    const-string v0, "Expected in UI thread, but not."

    .line 34
    .line 35
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    invoke-interface {p3}, Lpnq;->D()Lqhw;

    .line 39
    .line 40
    .line 41
    move-result-object p3

    .line 42
    iput-object p3, p0, Lhec;->j:Lqhw;

    .line 43
    .line 44
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 45
    .line 46
    .line 47
    move-result-wide v0

    .line 48
    iput-wide v0, p0, Lhec;->n:J

    .line 49
    .line 50
    iget p3, p0, Lhec;->o:I

    .line 51
    .line 52
    const/4 v0, 0x1

    .line 53
    add-int/2addr p3, v0

    .line 54
    iput p3, p0, Lhec;->o:I

    .line 55
    .line 56
    invoke-virtual {p0}, Lhec;->X()Z

    .line 57
    .line 58
    .line 59
    move-result p3

    .line 60
    if-eqz p3, :cond_1

    .line 61
    .line 62
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 63
    .line 64
    .line 65
    move-result-object p3

    .line 66
    check-cast p3, Lxhd;

    .line 67
    .line 68
    const-string v1, "com/google/android/apps/inputmethod/libs/extension/AbstractOpenableExtension"

    .line 69
    .line 70
    const-string v3, "onActivate"

    .line 71
    .line 72
    const/16 v4, 0xc7

    .line 73
    .line 74
    invoke-interface {p3, v1, v3, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 75
    .line 76
    .line 77
    move-result-object p3

    .line 78
    check-cast p3, Lxhd;

    .line 79
    .line 80
    iget-object v1, p0, Lhec;->a:Lpho;

    .line 81
    .line 82
    const-string v3, "Extension is already activated: %s"

    .line 83
    .line 84
    invoke-interface {p3, v3, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 85
    .line 86
    .line 87
    iget-object p3, p0, Lhec;->a:Lpho;

    .line 88
    .line 89
    invoke-virtual {p1, p3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 90
    .line 91
    .line 92
    move-result p3

    .line 93
    if-eqz p3, :cond_0

    .line 94
    .line 95
    invoke-virtual {p0, p4, p5}, Lhec;->V(Ljava/util/Map;Lojw;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 96
    .line 97
    .line 98
    monitor-exit p0

    .line 99
    goto :goto_0

    .line 100
    :cond_0
    :try_start_1
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 101
    .line 102
    .line 103
    move-result-object p3

    .line 104
    check-cast p3, Lxhd;

    .line 105
    .line 106
    const-string v1, "com/google/android/apps/inputmethod/libs/extension/AbstractOpenableExtension"

    .line 107
    .line 108
    const-string v3, "onActivate"

    .line 109
    .line 110
    const/16 v4, 0xcc

    .line 111
    .line 112
    invoke-interface {p3, v1, v3, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 113
    .line 114
    .line 115
    move-result-object p3

    .line 116
    check-cast p3, Lxhd;

    .line 117
    .line 118
    const-string v1, "Deactivating previous extension due to change of input method entry."

    .line 119
    .line 120
    invoke-interface {p3, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 121
    .line 122
    .line 123
    invoke-virtual {p0}, Lhec;->hp()V

    .line 124
    .line 125
    .line 126
    :cond_1
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 127
    .line 128
    .line 129
    move-result-object p2

    .line 130
    check-cast p2, Lxhd;

    .line 131
    .line 132
    const-string p3, "com/google/android/apps/inputmethod/libs/extension/AbstractOpenableExtension"

    .line 133
    .line 134
    const-string v1, "onActivate"

    .line 135
    .line 136
    const/16 v3, 0xd0

    .line 137
    .line 138
    invoke-interface {p2, p3, v1, v3, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 139
    .line 140
    .line 141
    move-result-object p2

    .line 142
    check-cast p2, Lxhd;

    .line 143
    .line 144
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 145
    .line 146
    .line 147
    move-result-object p3

    .line 148
    const-string v1, "Activating extension %s."

    .line 149
    .line 150
    invoke-virtual {p3}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 151
    .line 152
    .line 153
    move-result-object p3

    .line 154
    invoke-interface {p2, v1, p3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 155
    .line 156
    .line 157
    iput-object p1, p0, Lhec;->a:Lpho;

    .line 158
    .line 159
    invoke-virtual {p0, p4, p5}, Lhec;->V(Ljava/util/Map;Lojw;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 160
    .line 161
    .line 162
    monitor-exit p0

    .line 163
    :goto_0
    return v0

    .line 164
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 165
    throw p1

    .line 166
    :catchall_0
    move-exception p1

    .line 167
    goto :goto_1
.end method

.method public synthetic ga()V
    .locals 0

    .line 1
    return-void
.end method

.method public gb(Landroid/content/Context;Lqkv;)V
    .locals 1

    .line 1
    const-string v0, "AbstractOpenableExtension.onCreate"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iput-object p1, p0, Lhec;->c:Landroid/content/Context;

    .line 7
    .line 8
    iput-object p2, p0, Lhec;->d:Lqkv;

    .line 9
    .line 10
    invoke-virtual {p0}, Lhec;->Q()V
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

.method public gc()V
    .locals 1

    .line 1
    const-string v0, "AbstractOpenableExtension.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-virtual {p0}, Lhec;->hp()V

    .line 7
    .line 8
    .line 9
    invoke-direct {p0}, Lhec;->c()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 10
    .line 11
    .line 12
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 13
    .line 14
    .line 15
    return-void

    .line 16
    :catchall_0
    move-exception p0

    .line 17
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 18
    .line 19
    .line 20
    throw p0
.end method

.method public final synthetic gd(JJ)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic ge()V
    .locals 0

    .line 1
    return-void
.end method

.method public synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic gk(Lpho;Landroid/view/inputmethod/EditorInfo;)J
    .locals 0

    .line 1
    const-wide/16 p0, 0x0

    .line 2
    .line 3
    return-wide p0
.end method

.method public synthetic gy(Lqge;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic hD(Lpho;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic hE()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public synthetic hF()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public synthetic hG(Loki;)V
    .locals 0

    .line 1
    return-void
.end method

.method public synthetic hH()V
    .locals 0

    .line 1
    return-void
.end method

.method public ho()Lqge;
    .locals 0

    .line 1
    sget-object p0, Lqge;->b:Lqge;

    .line 2
    .line 3
    return-object p0
.end method

.method public final declared-synchronized hp()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-virtual {p0}, Lhec;->X()Z

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0}, Lhec;->v()V

    .line 9
    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput-object v0, p0, Lhec;->a:Lpho;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 13
    .line 14
    :cond_0
    monitor-exit p0

    .line 15
    return-void

    .line 16
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 17
    throw v0

    .line 18
    :catchall_0
    move-exception v0

    .line 19
    goto :goto_0
.end method

.method public synthetic k(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public m(Lojj;)Z
    .locals 1

    .line 1
    iget-object p0, p0, Lhec;->e:Lpnp;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Lpnp;->eJ()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-interface {p0, p1}, Lpnp;->m(Lojj;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    const/4 p0, 0x1

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x0

    .line 20
    :goto_0
    return p0
.end method

.method public synthetic n()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method protected u(Ljava/util/Map;Lojw;)V
    .locals 2

    .line 1
    const-string v0, "AbstractOpenableExtension.onActivateCurrentKeyboard"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lhec;->e:Lpnp;

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0}, Lhec;->w()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    invoke-virtual {p0, v0, v1}, Lhec;->O(Lpnp;Z)V

    .line 15
    .line 16
    .line 17
    iget-object v0, p0, Lhec;->e:Lpnp;

    .line 18
    .line 19
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    invoke-virtual {v1}, Loki;->o()Landroid/view/inputmethod/EditorInfo;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    invoke-static {p1, p2}, Lhec;->ad(Ljava/util/Map;Lojw;)Lwze;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    invoke-interface {v0, v1, p1}, Lpnp;->e(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {p0}, Lhec;->U()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 35
    .line 36
    .line 37
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 38
    .line 39
    .line 40
    return-void

    .line 41
    :catchall_0
    move-exception p0

    .line 42
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 43
    .line 44
    .line 45
    throw p0
.end method

.method protected v()V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lhec;->P()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lhec;->e:Lpnp;

    .line 6
    .line 7
    iput-object v0, p0, Lhec;->h:Lqge;

    .line 8
    .line 9
    iput-object v0, p0, Lhec;->i:Ljava/util/Map;

    .line 10
    .line 11
    iput-object v0, p0, Lhec;->f:Lqge;

    .line 12
    .line 13
    iput-object v0, p0, Lhec;->g:Ljava/util/Map;

    .line 14
    .line 15
    iget-object v1, p0, Lhec;->q:Lycb;

    .line 16
    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    const/4 v2, 0x0

    .line 20
    invoke-interface {v1, v2}, Lycb;->cancel(Z)Z

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lhec;->q:Lycb;

    .line 24
    .line 25
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    invoke-virtual {p0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    :cond_0
    return-void
.end method

.method protected w()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method protected x(Lpnp;)V
    .locals 0

    .line 1
    return-void
.end method

.method public y()V
    .locals 0

    .line 1
    iget-object p0, p0, Lhec;->e:Lpnp;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Lpnp;->f()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method protected declared-synchronized z(Ljava/util/Map;Lojw;)V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-virtual {p0}, Lhec;->X()Z

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    if-eqz v0, :cond_1

    .line 7
    .line 8
    invoke-virtual {p0}, Lhec;->ho()Lqge;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    if-eqz v0, :cond_1

    .line 13
    .line 14
    invoke-virtual {p0}, Lhec;->I()Lqif;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    iput-object v1, p0, Lhec;->gk:Lqif;

    .line 19
    .line 20
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 21
    .line 22
    .line 23
    move-result-wide v1

    .line 24
    iput-wide v1, p0, Lhec;->m:J

    .line 25
    .line 26
    iget-object v1, p0, Lhec;->f:Lqge;

    .line 27
    .line 28
    if-ne v1, v0, :cond_0

    .line 29
    .line 30
    iget-boolean v0, p0, Lhec;->k:Z

    .line 31
    .line 32
    if-nez v0, :cond_1

    .line 33
    .line 34
    invoke-virtual {p0, p1, p2}, Lhec;->N(Ljava/util/Map;Lojw;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 35
    .line 36
    .line 37
    monitor-exit p0

    .line 38
    goto :goto_0

    .line 39
    :cond_0
    :try_start_1
    invoke-direct {p0, v0, p1, p2}, Lhec;->t(Lqge;Ljava/util/Map;Lojw;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 40
    .line 41
    .line 42
    monitor-exit p0

    .line 43
    goto :goto_0

    .line 44
    :cond_1
    monitor-exit p0

    .line 45
    :goto_0
    return-void

    .line 46
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 47
    throw p1

    .line 48
    :catchall_0
    move-exception p1

    .line 49
    goto :goto_1
.end method
