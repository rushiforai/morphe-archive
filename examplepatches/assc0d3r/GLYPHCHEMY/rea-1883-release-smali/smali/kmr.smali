.class public final Lkmr;
.super Lojv;
.source "PG"


# static fields
.field public static final a:Lomh;

.field public static final b:Ljava/util/Set;

.field public static final n:Lktq;


# instance fields
.field public volatile c:Z

.field public volatile d:I

.field public volatile e:Ljava/lang/Integer;

.field public f:Lsea;

.field public volatile g:Z

.field public volatile h:J

.field public volatile i:Lxwj;

.field public volatile j:Z

.field public volatile k:Z

.field public volatile l:Lsei;

.field public volatile m:I

.field private final o:Ljava/util/concurrent/Executor;

.field private final p:Lycf;

.field private final q:Lsev;

.field private final r:Lpgl;

.field private final s:Lojl;

.field private final t:Lsej;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Lktq;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lkmr;->n:Lktq;

    .line 7
    .line 8
    const-string v0, "undo_trigger_key_repeat_threshold_ms"

    .line 9
    .line 10
    const-wide/16 v1, 0x1f4

    .line 11
    .line 12
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Lkmr;->a:Lomh;

    .line 17
    .line 18
    const/16 v0, -0x2798

    .line 19
    .line 20
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    const/4 v1, 0x4

    .line 25
    new-array v1, v1, [Ljava/lang/Integer;

    .line 26
    .line 27
    const/4 v2, 0x0

    .line 28
    aput-object v0, v1, v2

    .line 29
    .line 30
    const/16 v0, -0x2797

    .line 31
    .line 32
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    const/4 v2, 0x1

    .line 37
    aput-object v0, v1, v2

    .line 38
    .line 39
    const/16 v0, -0x2795

    .line 40
    .line 41
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    const/4 v2, 0x2

    .line 46
    aput-object v0, v1, v2

    .line 47
    .line 48
    const/16 v0, -0x2796

    .line 49
    .line 50
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    const/4 v2, 0x3

    .line 55
    aput-object v0, v1, v2

    .line 56
    .line 57
    invoke-static {v1}, Lzws;->T([Ljava/lang/Object;)Ljava/util/Set;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    sput-object v0, Lkmr;->b:Ljava/util/Set;

    .line 62
    .line 63
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ljava/util/concurrent/Executor;Lycf;)V
    .locals 0

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string p1, "context"

    .line 4
    .line 5
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    if-nez p3, :cond_1

    .line 9
    .line 10
    const-string p1, "deferredUiExecutor"

    .line 11
    .line 12
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :cond_1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 16
    .line 17
    .line 18
    iput-object p2, p0, Lkmr;->o:Ljava/util/concurrent/Executor;

    .line 19
    .line 20
    iput-object p3, p0, Lkmr;->p:Lycf;

    .line 21
    .line 22
    const/high16 p1, -0x80000000

    .line 23
    .line 24
    iput p1, p0, Lkmr;->d:I

    .line 25
    .line 26
    const/4 p1, 0x1

    .line 27
    iput p1, p0, Lkmr;->m:I

    .line 28
    .line 29
    const-wide p1, 0x7fffffffffffffffL

    .line 30
    .line 31
    .line 32
    .line 33
    .line 34
    iput-wide p1, p0, Lkmr;->h:J

    .line 35
    .line 36
    sget-object p1, Lxwj;->a:Lxwj;

    .line 37
    .line 38
    iput-object p1, p0, Lkmr;->i:Lxwj;

    .line 39
    .line 40
    new-instance p1, Lsev;

    .line 41
    .line 42
    new-instance p2, Lkmn;

    .line 43
    .line 44
    const/4 p3, 0x0

    .line 45
    invoke-direct {p2, p0, p3}, Lkmn;-><init>(Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    invoke-direct {p1, p2}, Lsev;-><init>(Lacxw;)V

    .line 49
    .line 50
    .line 51
    iput-object p1, p0, Lkmr;->q:Lsev;

    .line 52
    .line 53
    new-instance p1, Lkmp;

    .line 54
    .line 55
    invoke-direct {p1, p0}, Lkmp;-><init>(Lkmr;)V

    .line 56
    .line 57
    .line 58
    iput-object p1, p0, Lkmr;->r:Lpgl;

    .line 59
    .line 60
    sget-object p1, Lsei;->a:Lsei;

    .line 61
    .line 62
    iput-object p1, p0, Lkmr;->l:Lsei;

    .line 63
    .line 64
    new-instance p1, Lkmo;

    .line 65
    .line 66
    invoke-direct {p1, p0}, Lkmo;-><init>(Lkmr;)V

    .line 67
    .line 68
    .line 69
    iput-object p1, p0, Lkmr;->s:Lojl;

    .line 70
    .line 71
    new-instance p1, Lkmq;

    .line 72
    .line 73
    invoke-direct {p1, p0}, Lkmq;-><init>(Lkmr;)V

    .line 74
    .line 75
    .line 76
    iput-object p1, p0, Lkmr;->t:Lsej;

    .line 77
    .line 78
    return-void
.end method


# virtual methods
.method protected final c()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lojv;->ai()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lojv;->hp()V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final e()V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lkmr;->c:Z

    .line 3
    .line 4
    const/4 v1, 0x1

    .line 5
    iput v1, p0, Lkmr;->m:I

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    iput-object v1, p0, Lkmr;->e:Ljava/lang/Integer;

    .line 9
    .line 10
    iput-boolean v0, p0, Lkmr;->g:Z

    .line 11
    .line 12
    const-wide v2, 0x7fffffffffffffffL

    .line 13
    .line 14
    .line 15
    .line 16
    .line 17
    iput-wide v2, p0, Lkmr;->h:J

    .line 18
    .line 19
    sget-object v0, Lxwj;->a:Lxwj;

    .line 20
    .line 21
    iput-object v0, p0, Lkmr;->i:Lxwj;

    .line 22
    .line 23
    iput-object v1, p0, Lkmr;->f:Lsea;

    .line 24
    .line 25
    return-void
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 1

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string v0, "editorInfo"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-super/range {p0 .. p5}, Lojv;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z

    .line 9
    .line 10
    .line 11
    invoke-static {p2, p3}, Lsff;->a(Landroid/view/inputmethod/EditorInfo;Z)Z

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    if-nez p1, :cond_1

    .line 16
    .line 17
    const/4 p0, 0x0

    .line 18
    goto :goto_0

    .line 19
    :cond_1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    if-eqz p1, :cond_2

    .line 24
    .line 25
    iget-object p2, p0, Lkmr;->s:Lojl;

    .line 26
    .line 27
    const/16 p3, 0x64

    .line 28
    .line 29
    invoke-virtual {p1, p2, p3}, Loki;->Y(Lojl;I)V

    .line 30
    .line 31
    .line 32
    :cond_2
    iget-object p1, p0, Lkmr;->r:Lpgl;

    .line 33
    .line 34
    iget-object p2, p0, Lkmr;->o:Ljava/util/concurrent/Executor;

    .line 35
    .line 36
    invoke-virtual {p1, p2}, Lpgl;->i(Ljava/util/concurrent/Executor;)V

    .line 37
    .line 38
    .line 39
    iget-object p1, p0, Lkmr;->t:Lsej;

    .line 40
    .line 41
    sget-object p3, Lseh;->g:Lomh;

    .line 42
    .line 43
    invoke-interface {p3}, Lomh;->g()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object p3

    .line 47
    check-cast p3, Ljava/lang/Boolean;

    .line 48
    .line 49
    invoke-virtual {p3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 50
    .line 51
    .line 52
    move-result p3

    .line 53
    if-nez p3, :cond_3

    .line 54
    .line 55
    iget-object p2, p0, Lkmr;->p:Lycf;

    .line 56
    .line 57
    :cond_3
    invoke-virtual {p1, p2}, Lsej;->c(Ljava/util/concurrent/Executor;)V

    .line 58
    .line 59
    .line 60
    iget-object p1, p0, Lkmr;->q:Lsev;

    .line 61
    .line 62
    sget-object p2, Lyav;->a:Lyav;

    .line 63
    .line 64
    invoke-virtual {p1, p2}, Lsev;->c(Ljava/util/concurrent/Executor;)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {p0}, Lkmr;->e()V

    .line 68
    .line 69
    .line 70
    const/4 p0, 0x1

    .line 71
    :goto_0
    return p0
.end method

.method public final hp()V
    .locals 2

    .line 1
    iget-object v0, p0, Lkmr;->q:Lsev;

    .line 2
    .line 3
    invoke-virtual {v0}, Lsev;->d()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lkmr;->t:Lsej;

    .line 7
    .line 8
    invoke-virtual {v0}, Lsej;->d()V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lkmr;->r:Lpgl;

    .line 12
    .line 13
    invoke-virtual {v0}, Lpgl;->j()V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    if-eqz v0, :cond_0

    .line 21
    .line 22
    iget-object v1, p0, Lkmr;->s:Lojl;

    .line 23
    .line 24
    invoke-virtual {v0, v1}, Loki;->ak(Lojl;)V

    .line 25
    .line 26
    .line 27
    :cond_0
    invoke-virtual {p0}, Lkmr;->e()V

    .line 28
    .line 29
    .line 30
    invoke-super {p0}, Lojv;->hp()V

    .line 31
    .line 32
    .line 33
    return-void
.end method

.method public final k(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 1

    .line 1
    const-string v0, "editorInfo"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lojv;->P:Landroid/view/inputmethod/EditorInfo;

    .line 7
    .line 8
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    const-string v0, "getDelegate(...)"

    .line 13
    .line 14
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    invoke-static {p1, p2}, Lsff;->a(Landroid/view/inputmethod/EditorInfo;Z)Z

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    invoke-static {p0, p1}, Lsff;->b(Loki;Z)V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
