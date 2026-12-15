.class public final synthetic Lsqe;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;)V
    .locals 0

    .line 12
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lsqe;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;)V
    .locals 0

    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lsqe;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lmyl;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lsqe;->a:Ljava/lang/Object;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lnls;)V
    .locals 0

    .line 13
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lsqe;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lnlz;Lsqe;)V
    .locals 0

    .line 14
    iput-object p2, p0, Lsqe;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lohu;)V
    .locals 0

    .line 16
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lsqe;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Loya;)V
    .locals 0

    .line 18
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lsqe;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lpea;)V
    .locals 0

    .line 19
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lsqe;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lpki;)V
    .locals 0

    .line 11
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lsqe;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lqbo;Lqbn;)V
    .locals 0

    .line 15
    iput-object p2, p0, Lsqe;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lqjf;)V
    .locals 0

    .line 17
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lsqe;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static final synthetic b(Ljava/lang/Throwable;)V
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    new-array v0, v0, [Ljava/lang/Object;

    .line 3
    .line 4
    const-string v1, "DownloadListener"

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    aput-object v1, v0, v2

    .line 8
    .line 9
    const-string v1, "%s: onFailure"

    .line 10
    .line 11
    invoke-static {p0, v1, v0}, Lucy;->f(Ljava/lang/Throwable;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Lsqw;)V
    .locals 5

    .line 1
    sget-object v0, Lsqf;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0xf5

    .line 10
    .line 11
    const-string v2, "Dictation.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/Dictation"

    .line 14
    .line 15
    const-string v4, "onSuddenAudioStop"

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
    new-instance v1, Luuk;

    .line 24
    .line 25
    invoke-direct {v1, p1}, Luuk;-><init>(Ljava/lang/Enum;)V

    .line 26
    .line 27
    .line 28
    iget-object p0, p0, Lsqe;->a:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast p0, Lsqf;

    .line 31
    .line 32
    iget-object v2, p0, Lsqf;->b:Lspy;

    .line 33
    .line 34
    const-string v3, "Audio stopped unexpectedly in %s with %s. Stopping dictation. [SD]"

    .line 35
    .line 36
    iget-object v2, v2, Lspy;->o:Ljava/lang/String;

    .line 37
    .line 38
    invoke-interface {v0, v3, v2, v1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {p1}, Lsqw;->ordinal()I

    .line 42
    .line 43
    .line 44
    move-result p1

    .line 45
    if-eqz p1, :cond_2

    .line 46
    .line 47
    const/4 v0, 0x1

    .line 48
    if-eq p1, v0, :cond_1

    .line 49
    .line 50
    const/4 v0, 0x2

    .line 51
    if-eq p1, v0, :cond_0

    .line 52
    .line 53
    const/4 v0, 0x3

    .line 54
    if-ne p1, v0, :cond_3

    .line 55
    .line 56
    iget-object p1, p0, Lsqf;->d:Ltad;

    .line 57
    .line 58
    invoke-interface {p1}, Ltad;->p()V

    .line 59
    .line 60
    .line 61
    sget-object p1, Labat;->u:Labat;

    .line 62
    .line 63
    invoke-virtual {p0, p1}, Lsqf;->g(Labat;)V

    .line 64
    .line 65
    .line 66
    goto :goto_0

    .line 67
    :cond_0
    iget-object p1, p0, Lsqf;->d:Ltad;

    .line 68
    .line 69
    invoke-interface {p1}, Ltad;->p()V

    .line 70
    .line 71
    .line 72
    sget-object p1, Labat;->w:Labat;

    .line 73
    .line 74
    invoke-virtual {p0, p1}, Lsqf;->g(Labat;)V

    .line 75
    .line 76
    .line 77
    goto :goto_0

    .line 78
    :cond_1
    iget-object p1, p0, Lsqf;->d:Ltad;

    .line 79
    .line 80
    invoke-interface {p1}, Ltad;->q()V

    .line 81
    .line 82
    .line 83
    sget-object p1, Labat;->v:Labat;

    .line 84
    .line 85
    invoke-virtual {p0, p1}, Lsqf;->g(Labat;)V

    .line 86
    .line 87
    .line 88
    goto :goto_0

    .line 89
    :cond_2
    sget-object p1, Labat;->t:Labat;

    .line 90
    .line 91
    invoke-virtual {p0, p1}, Lsqf;->g(Labat;)V

    .line 92
    .line 93
    .line 94
    :cond_3
    :goto_0
    return-void
.end method

.method public final c(Landroid/view/KeyEvent;)Z
    .locals 6

    .line 1
    iget-object p0, p0, Lsqe;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lpki;

    .line 4
    .line 5
    invoke-virtual {p0}, Lpki;->ah()Lpea;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-virtual {p0}, Lpki;->aB()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    const/4 v2, 0x0

    .line 14
    if-eqz v1, :cond_3

    .line 15
    .line 16
    if-eqz v0, :cond_3

    .line 17
    .line 18
    iget-object v1, v0, Lpea;->j:Lpwp;

    .line 19
    .line 20
    if-nez v1, :cond_2

    .line 21
    .line 22
    iget-object v1, v0, Lpea;->h:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 23
    .line 24
    iget-object v1, v1, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->i:Ljava/lang/String;

    .line 25
    .line 26
    if-eqz v1, :cond_0

    .line 27
    .line 28
    iget-object v3, v0, Lpea;->f:Landroid/content/Context;

    .line 29
    .line 30
    invoke-virtual {v3}, Landroid/content/Context;->getClassLoader()Ljava/lang/ClassLoader;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    new-array v4, v2, [Ljava/lang/Object;

    .line 35
    .line 36
    const-class v5, Lpwp;

    .line 37
    .line 38
    invoke-static {v3, v5, v1, v4}, Lslw;->t(Ljava/lang/ClassLoader;Ljava/lang/Class;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v3

    .line 42
    check-cast v3, Lpwp;

    .line 43
    .line 44
    iput-object v3, v0, Lpea;->j:Lpwp;

    .line 45
    .line 46
    iget-object v3, v0, Lpea;->j:Lpwp;

    .line 47
    .line 48
    if-nez v3, :cond_1

    .line 49
    .line 50
    const-string p0, "Failed to create a KeyEventInterpreter: "

    .line 51
    .line 52
    invoke-virtual {p0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    new-instance p1, Lwsr;

    .line 57
    .line 58
    invoke-direct {p1, p0}, Lwsr;-><init>(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    throw p1

    .line 62
    :cond_0
    new-instance v1, Lpwu;

    .line 63
    .line 64
    invoke-direct {v1}, Lpwu;-><init>()V

    .line 65
    .line 66
    .line 67
    iput-object v1, v0, Lpea;->j:Lpwp;

    .line 68
    .line 69
    :cond_1
    iget-object v1, v0, Lpea;->j:Lpwp;

    .line 70
    .line 71
    invoke-virtual {v0}, Lpea;->g()Lpho;

    .line 72
    .line 73
    .line 74
    move-result-object v3

    .line 75
    invoke-interface {v1, v3}, Lpwp;->b(Lpho;)V

    .line 76
    .line 77
    .line 78
    :cond_2
    iget-object v0, v0, Lpea;->j:Lpwp;

    .line 79
    .line 80
    invoke-interface {v0, p1}, Lpwp;->a(Landroid/view/KeyEvent;)Lojj;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    invoke-virtual {p0, p1}, Lpki;->ay(Lojj;)Z

    .line 85
    .line 86
    .line 87
    move-result p0

    .line 88
    if-eqz p0, :cond_3

    .line 89
    .line 90
    const/4 v2, 0x1

    .line 91
    :cond_3
    return v2
.end method

.method public final d(Landroid/view/KeyEvent;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lsqe;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lpki;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lpki;->az(Landroid/view/KeyEvent;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final e(Landroid/view/KeyEvent;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lsqe;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lpki;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lpki;->aA(Landroid/view/KeyEvent;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final f()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lsqe;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lpki;

    .line 4
    .line 5
    iget-boolean p0, p0, Lpki;->o:Z

    .line 6
    .line 7
    return p0
.end method

.method public final g(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Lsqe;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lfzc;

    .line 4
    .line 5
    iget-object p0, p0, Lfzc;->a:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast p0, Lpiq;

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Lpiq;->B(I)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final h(JJ)V
    .locals 2

    .line 1
    iget-object p0, p0, Lsqe;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lpea;

    .line 4
    .line 5
    invoke-virtual {p0}, Lpea;->h()Lpnp;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    if-eqz p0, :cond_1

    .line 10
    .line 11
    invoke-interface {p0}, Lpnp;->ex()J

    .line 12
    .line 13
    .line 14
    move-result-wide v0

    .line 15
    and-long/2addr v0, p1

    .line 16
    cmp-long v0, v0, p3

    .line 17
    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    invoke-interface {p0}, Lpnp;->eD()V

    .line 21
    .line 22
    .line 23
    const/4 v0, 0x0

    .line 24
    invoke-interface {p0, p1, p2, v0}, Lpnp;->eE(JZ)V

    .line 25
    .line 26
    .line 27
    const-wide/16 p1, 0x0

    .line 28
    .line 29
    cmp-long p1, p3, p1

    .line 30
    .line 31
    if-eqz p1, :cond_0

    .line 32
    .line 33
    const/4 p1, 0x1

    .line 34
    invoke-interface {p0, p3, p4, p1}, Lpnp;->eE(JZ)V

    .line 35
    .line 36
    .line 37
    :cond_0
    invoke-interface {p0}, Lpnp;->eG()V

    .line 38
    .line 39
    .line 40
    :cond_1
    return-void
.end method

.method public final i(Ljava/lang/Throwable;)V
    .locals 7

    .line 1
    sget-object v0, Lohu;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const-string v1, "EmojiCompat failed its initialization"

    .line 8
    .line 9
    const-string v2, "com/google/android/libraries/inputmethod/emoji/renderer/EmojiCompatManager$1"

    .line 10
    .line 11
    const-string v3, "onFailed"

    .line 12
    .line 13
    const/16 v4, 0x10e

    .line 14
    .line 15
    const-string v5, "EmojiCompatManager.java"

    .line 16
    .line 17
    move-object v6, p1

    .line 18
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 19
    .line 20
    .line 21
    iget-object p1, p0, Lsqe;->a:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast p1, Lohu;

    .line 24
    .line 25
    iget-object v0, p1, Lohu;->f:Lqhw;

    .line 26
    .line 27
    sget-object v1, Lohv;->a:Lohv;

    .line 28
    .line 29
    const/4 v2, 0x1

    .line 30
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    new-array v2, v2, [Ljava/lang/Object;

    .line 35
    .line 36
    const/4 v4, 0x0

    .line 37
    aput-object v3, v2, v4

    .line 38
    .line 39
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    iget-object p1, p1, Lohu;->g:Ljava/util/Set;

    .line 43
    .line 44
    monitor-enter p1

    .line 45
    :try_start_0
    invoke-static {p1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    monitor-exit p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 50
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 51
    .line 52
    .line 53
    move-result p1

    .line 54
    :goto_0
    if-ge v4, p1, :cond_0

    .line 55
    .line 56
    invoke-interface {v0, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    check-cast v1, Loht;

    .line 61
    .line 62
    invoke-interface {v1, v6}, Loht;->e(Ljava/lang/Throwable;)V

    .line 63
    .line 64
    .line 65
    add-int/lit8 v4, v4, 0x1

    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_0
    iget-object p0, p0, Lsqe;->a:Ljava/lang/Object;

    .line 69
    .line 70
    check-cast p0, Lohu;

    .line 71
    .line 72
    const-wide/16 v0, 0x0

    .line 73
    .line 74
    iput-wide v0, p0, Lohu;->h:J

    .line 75
    .line 76
    return-void

    .line 77
    :goto_1
    :try_start_1
    monitor-exit p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 78
    throw p0

    .line 79
    :catchall_0
    move-exception v0

    .line 80
    move-object p0, v0

    .line 81
    goto :goto_1
.end method

.method public final j()V
    .locals 8

    .line 1
    sget-object v0, Lohu;->a:Lxhg;

    .line 2
    .line 3
    iget-object v0, p0, Lsqe;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v0, Lohu;

    .line 6
    .line 7
    iget-object v1, v0, Lohu;->f:Lqhw;

    .line 8
    .line 9
    sget-object v2, Lohv;->a:Lohv;

    .line 10
    .line 11
    const/4 v3, 0x0

    .line 12
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 13
    .line 14
    .line 15
    move-result-object v4

    .line 16
    const/4 v5, 0x1

    .line 17
    new-array v5, v5, [Ljava/lang/Object;

    .line 18
    .line 19
    aput-object v4, v5, v3

    .line 20
    .line 21
    invoke-interface {v1, v2, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    iget-object v0, v0, Lohu;->g:Ljava/util/Set;

    .line 25
    .line 26
    monitor-enter v0

    .line 27
    :try_start_0
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 32
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    :goto_0
    if-ge v3, v0, :cond_0

    .line 37
    .line 38
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    check-cast v2, Loht;

    .line 43
    .line 44
    invoke-interface {v2}, Loht;->f()V

    .line 45
    .line 46
    .line 47
    add-int/lit8 v3, v3, 0x1

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    iget-object p0, p0, Lsqe;->a:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast p0, Lohu;

    .line 53
    .line 54
    iget-wide v0, p0, Lohu;->h:J

    .line 55
    .line 56
    const-wide/16 v2, 0x0

    .line 57
    .line 58
    cmp-long v0, v0, v2

    .line 59
    .line 60
    if-lez v0, :cond_1

    .line 61
    .line 62
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 63
    .line 64
    .line 65
    move-result-wide v0

    .line 66
    iget-object v4, p0, Lohu;->f:Lqhw;

    .line 67
    .line 68
    sget-object v5, Lohw;->a:Lohw;

    .line 69
    .line 70
    iget-wide v6, p0, Lohu;->h:J

    .line 71
    .line 72
    sub-long/2addr v0, v6

    .line 73
    invoke-interface {v4, v5, v0, v1}, Lqhw;->p(Lqif;J)V

    .line 74
    .line 75
    .line 76
    iput-wide v2, p0, Lohu;->h:J

    .line 77
    .line 78
    :cond_1
    iget-object v0, p0, Lohu;->l:Landroid/view/inputmethod/EditorInfo;

    .line 79
    .line 80
    if-eqz v0, :cond_2

    .line 81
    .line 82
    invoke-virtual {p0, v0}, Lohu;->g(Landroid/view/inputmethod/EditorInfo;)V

    .line 83
    .line 84
    .line 85
    :cond_2
    return-void

    .line 86
    :goto_1
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 87
    throw p0

    .line 88
    :catchall_0
    move-exception p0

    .line 89
    goto :goto_1
.end method

.method public final k(Ljava/lang/String;Landroid/os/Bundle;Z)V
    .locals 3

    .line 1
    iget-object p0, p0, Lsqe;->a:Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz p3, :cond_0

    .line 4
    .line 5
    new-instance p3, Lqey;

    .line 6
    .line 7
    const/16 v0, -0x274c

    .line 8
    .line 9
    const v1, 0x7fffffff

    .line 10
    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    invoke-direct {p3, v0, v2, v2, v1}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 14
    .line 15
    .line 16
    invoke-static {p3}, Lojj;->d(Lqey;)Lojj;

    .line 17
    .line 18
    .line 19
    move-result-object p3

    .line 20
    move-object v0, p0

    .line 21
    check-cast v0, Lsqe;

    .line 22
    .line 23
    invoke-virtual {v0, p3}, Lsqe;->o(Lojj;)V

    .line 24
    .line 25
    .line 26
    :cond_0
    check-cast p0, Lsqe;

    .line 27
    .line 28
    iget-object p0, p0, Lsqe;->a:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast p0, Lnls;

    .line 31
    .line 32
    iget-object p0, p0, Lnls;->s:Loki;

    .line 33
    .line 34
    if-eqz p0, :cond_1

    .line 35
    .line 36
    invoke-static {p0}, Lpjh;->G(Loki;)Lpfg;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    invoke-interface {p0, p1, p2}, Lpfg;->A(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 41
    .line 42
    .line 43
    :cond_1
    return-void
.end method

.method public final l()Landroid/view/View;
    .locals 0

    .line 1
    iget-object p0, p0, Lsqe;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lnls;

    .line 4
    .line 5
    iget-object p0, p0, Lnls;->s:Loki;

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Loki;->k()Landroid/view/View;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 p0, 0x0

    .line 15
    :goto_0
    return-object p0
.end method

.method public final m()Landroid/view/View;
    .locals 0

    .line 1
    iget-object p0, p0, Lsqe;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lnls;

    .line 4
    .line 5
    iget-object p0, p0, Lnls;->s:Loki;

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Loki;->E()Lqxf;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-interface {p0}, Lqxf;->a()Landroid/view/View;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 p0, 0x0

    .line 19
    :goto_0
    return-object p0
.end method

.method public final n()Lqxf;
    .locals 0

    .line 1
    iget-object p0, p0, Lsqe;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lnls;

    .line 4
    .line 5
    iget-object p0, p0, Lnls;->s:Loki;

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Loki;->E()Lqxf;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 p0, 0x0

    .line 15
    :goto_0
    return-object p0
.end method

.method public final o(Lojj;)V
    .locals 2

    .line 1
    invoke-virtual {p1}, Lojj;->a()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const v1, -0x9c42

    .line 6
    .line 7
    .line 8
    if-eq v0, v1, :cond_0

    .line 9
    .line 10
    const/16 v1, -0x2712

    .line 11
    .line 12
    if-ne v0, v1, :cond_1

    .line 13
    .line 14
    :cond_0
    iget-object v0, p0, Lsqe;->a:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast v0, Lnls;

    .line 17
    .line 18
    iget-object v0, v0, Lnls;->f:Lnkr;

    .line 19
    .line 20
    invoke-virtual {v0}, Lnkr;->t()V

    .line 21
    .line 22
    .line 23
    :cond_1
    iget-object p0, p0, Lsqe;->a:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast p0, Lnls;

    .line 26
    .line 27
    iget-object p0, p0, Lnls;->s:Loki;

    .line 28
    .line 29
    if-eqz p0, :cond_2

    .line 30
    .line 31
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 32
    .line 33
    .line 34
    :cond_2
    return-void
.end method

.method public final p(Landroid/view/View;)V
    .locals 7

    .line 1
    iget-object v0, p0, Lsqe;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Lnls;

    .line 4
    .line 5
    iget-object v1, v0, Lnls;->c:Lnlz;

    .line 6
    .line 7
    invoke-virtual {v1}, Lnlz;->k()Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    const/4 v2, 0x0

    .line 12
    const/4 v3, 0x1

    .line 13
    if-nez v1, :cond_0

    .line 14
    .line 15
    iget-object v1, v0, Lnls;->d:Lqzm;

    .line 16
    .line 17
    invoke-static {v1}, Lqqs;->c(Lqzm;)Z

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    if-eqz v1, :cond_0

    .line 22
    .line 23
    new-instance v1, Lqqs;

    .line 24
    .line 25
    new-instance v4, Lmap;

    .line 26
    .line 27
    const/4 v5, 0x7

    .line 28
    invoke-direct {v4, p0, v5}, Lmap;-><init>(Ljava/lang/Object;I)V

    .line 29
    .line 30
    .line 31
    invoke-direct {v1, v4}, Lqqs;-><init>(Ljava/util/function/Consumer;)V

    .line 32
    .line 33
    .line 34
    iput-object v1, v0, Lnls;->q:Lqqs;

    .line 35
    .line 36
    iget-object p0, v0, Lnls;->q:Lqqs;

    .line 37
    .line 38
    iget-boolean v1, v0, Lnls;->k:Z

    .line 39
    .line 40
    const-string v4, "anchorView"

    .line 41
    .line 42
    invoke-static {p1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    invoke-static {}, Loyz;->a()Loyq;

    .line 46
    .line 47
    .line 48
    move-result-object v4

    .line 49
    const-string v5, "voice_toolbar_onboarding"

    .line 50
    .line 51
    invoke-virtual {v4, v5}, Loyq;->s(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    iput-object p1, v4, Loyq;->d:Landroid/view/View;

    .line 55
    .line 56
    invoke-virtual {v4, v3}, Loyq;->n(Z)V

    .line 57
    .line 58
    .line 59
    sget-object v5, Loyx;->d:Loyx;

    .line 60
    .line 61
    iput-object v5, v4, Loyq;->h:Loyx;

    .line 62
    .line 63
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 64
    .line 65
    .line 66
    move-result-object v5

    .line 67
    const v6, 0x7f1416cd

    .line 68
    .line 69
    .line 70
    invoke-virtual {v5, v6}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object v5

    .line 74
    invoke-virtual {v4, v5}, Loyq;->h(Ljava/lang/CharSequence;)V

    .line 75
    .line 76
    .line 77
    sget-object v5, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 78
    .line 79
    invoke-virtual {v4, v5}, Loyq;->p(Lj$/time/Duration;)V

    .line 80
    .line 81
    .line 82
    new-instance v5, Lqqo;

    .line 83
    .line 84
    invoke-direct {v5, p1, p0, v2}, Lqqo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 85
    .line 86
    .line 87
    iput-object v5, v4, Loyq;->k:Ljava/lang/Runnable;

    .line 88
    .line 89
    invoke-virtual {v4, v3}, Loyq;->r(Z)V

    .line 90
    .line 91
    .line 92
    sget-object v5, Loyw;->a:Loyw;

    .line 93
    .line 94
    iput-object v5, v4, Loyq;->a:Loyw;

    .line 95
    .line 96
    const v5, 0x7f0e0820

    .line 97
    .line 98
    .line 99
    invoke-virtual {v4, v5}, Loyq;->A(I)V

    .line 100
    .line 101
    .line 102
    new-instance v5, Lqqp;

    .line 103
    .line 104
    invoke-direct {v5, p0, p1, v1, v2}, Lqqp;-><init>(Ljava/lang/Object;Ljava/lang/Object;ZI)V

    .line 105
    .line 106
    .line 107
    iput-object v5, v4, Loyq;->b:Loyy;

    .line 108
    .line 109
    invoke-virtual {v4, v3}, Loyq;->f(Z)V

    .line 110
    .line 111
    .line 112
    new-instance v1, Lggy;

    .line 113
    .line 114
    const/16 v5, 0xe

    .line 115
    .line 116
    invoke-direct {v1, v5}, Lggy;-><init>(I)V

    .line 117
    .line 118
    .line 119
    iput-object v1, v4, Loyq;->e:Loyv;

    .line 120
    .line 121
    new-instance v1, Lnwe;

    .line 122
    .line 123
    invoke-direct {v1, p0, p1, v5}, Lnwe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 124
    .line 125
    .line 126
    iput-object v1, v4, Loyq;->j:Ljava/util/function/Consumer;

    .line 127
    .line 128
    invoke-virtual {v4, v3}, Loyq;->j(Z)V

    .line 129
    .line 130
    .line 131
    invoke-virtual {v4}, Loyq;->a()Loyz;

    .line 132
    .line 133
    .line 134
    move-result-object v1

    .line 135
    invoke-static {v1}, Loyi;->a(Loyz;)V

    .line 136
    .line 137
    .line 138
    iput-boolean v3, p0, Lqqs;->e:Z

    .line 139
    .line 140
    iget-object p0, v0, Lnls;->f:Lnkr;

    .line 141
    .line 142
    invoke-virtual {p0}, Lnkr;->t()V

    .line 143
    .line 144
    .line 145
    :cond_0
    if-eqz p1, :cond_3

    .line 146
    .line 147
    sget-object p0, Lsms;->z:Lomh;

    .line 148
    .line 149
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object p0

    .line 153
    check-cast p0, Ljava/lang/Boolean;

    .line 154
    .line 155
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 156
    .line 157
    .line 158
    move-result p0

    .line 159
    if-eqz p0, :cond_1

    .line 160
    .line 161
    invoke-static {}, Lmtq;->C()Z

    .line 162
    .line 163
    .line 164
    move-result p0

    .line 165
    if-eqz p0, :cond_3

    .line 166
    .line 167
    :cond_1
    const p0, 0x7f0b021d

    .line 168
    .line 169
    .line 170
    invoke-static {p1, p0}, Ltrw;->h(Landroid/view/View;I)Landroid/view/View;

    .line 171
    .line 172
    .line 173
    move-result-object p0

    .line 174
    if-nez p0, :cond_2

    .line 175
    .line 176
    const p0, 0x7f0b2a81

    .line 177
    .line 178
    .line 179
    invoke-virtual {p1, p0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 180
    .line 181
    .line 182
    move-result-object p0

    .line 183
    :cond_2
    if-eqz p0, :cond_3

    .line 184
    .line 185
    const/16 p1, 0x40

    .line 186
    .line 187
    const/4 v1, 0x0

    .line 188
    invoke-virtual {p0, p1, v1}, Landroid/view/View;->performAccessibilityAction(ILandroid/os/Bundle;)Z

    .line 189
    .line 190
    .line 191
    :cond_3
    iget-object p0, v0, Lnls;->d:Lqzm;

    .line 192
    .line 193
    const p1, 0x7f1409a0

    .line 194
    .line 195
    .line 196
    invoke-virtual {p0, p1, v2}, Lcgm;->x(IZ)Z

    .line 197
    .line 198
    .line 199
    move-result v0

    .line 200
    if-nez v0, :cond_4

    .line 201
    .line 202
    invoke-virtual {p0, p1, v3}, Lcgm;->q(IZ)V

    .line 203
    .line 204
    .line 205
    :cond_4
    const p1, 0x7f140aaf

    .line 206
    .line 207
    .line 208
    invoke-virtual {p0, p1, v2}, Lcgm;->l(II)I

    .line 209
    .line 210
    .line 211
    move-result v0

    .line 212
    if-gtz v0, :cond_5

    .line 213
    .line 214
    add-int/2addr v0, v3

    .line 215
    invoke-virtual {p0, p1, v0}, Lcgm;->r(II)V

    .line 216
    .line 217
    .line 218
    :cond_5
    return-void
.end method

.method public final q(Z)V
    .locals 4

    .line 1
    iget-object p0, p0, Lsqe;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lnls;

    .line 4
    .line 5
    iget-object p0, p0, Lnls;->s:Loki;

    .line 6
    .line 7
    if-eqz p0, :cond_1

    .line 8
    .line 9
    const-string v0, "Expected in UI thread, but not."

    .line 10
    .line 11
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0}, Loki;->aq()Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    iget-object p0, p0, Loki;->e:Lokd;

    .line 21
    .line 22
    invoke-interface {p0, p1}, Lokd;->B(Z)V

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    sget-object p1, Loki;->a:Lxhg;

    .line 27
    .line 28
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    check-cast p1, Lxhd;

    .line 33
    .line 34
    const/16 v0, 0x3d4

    .line 35
    .line 36
    const-string v1, "ExtensionWrapper.java"

    .line 37
    .line 38
    const-string v2, "com/google/android/libraries/inputmethod/extension/ExtensionWrapper"

    .line 39
    .line 40
    const-string v3, "setAllowUpdateNavigationBarStyle"

    .line 41
    .line 42
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    check-cast p1, Lxhd;

    .line 47
    .line 48
    iget-object p0, p0, Loki;->f:Ljava/lang/Class;

    .line 49
    .line 50
    const-string v0, "%s is not activate"

    .line 51
    .line 52
    invoke-interface {p1, v0, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    :cond_1
    :goto_0
    return-void
.end method

.method public final r(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lsqe;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lnls;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lnls;->b(Z)V

    .line 6
    .line 7
    .line 8
    return-void
.end method
