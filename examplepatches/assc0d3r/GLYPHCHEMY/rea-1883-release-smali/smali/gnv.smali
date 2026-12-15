.class public Lgnv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lgng;
.implements Lojl;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lqhw;

.field public c:Z

.field public d:Lgoi;

.field public e:Lorm;

.field public f:Ljava/lang/String;

.field public g:Ljava/lang/String;

.field public h:I

.field public i:Lgnj;

.field public j:Lwyx;

.field public k:I

.field public l:I

.field public m:I

.field public n:Lgoa;

.field public o:Loki;

.field private final p:Lrfj;

.field private final q:Lrfe;

.field private final r:Lqzm;

.field private final s:Ljava/util/concurrent/atomic/AtomicBoolean;

.field private final t:Ljava/util/concurrent/atomic/AtomicBoolean;

.field private u:Lojx;

.field private final v:Lmvl;

.field private w:Lqpd;

.field private final x:Lgjx;

.field private final y:Lpgl;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/emojify/impl/EmojifyExtensionImpl"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgnv;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)V
    .locals 5

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lgnw;->a:Lomh;

    .line 5
    .line 6
    new-instance v1, Lrfj;

    .line 7
    .line 8
    const/4 v2, 0x1

    .line 9
    invoke-direct {v1, v0, v2}, Lrfj;-><init>(Lomh;I)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v1}, Lrfh;->j()V

    .line 13
    .line 14
    .line 15
    iput-object v1, p0, Lgnv;->p:Lrfj;

    .line 16
    .line 17
    sget-object v0, Lgnw;->b:Lomh;

    .line 18
    .line 19
    sget-object v1, Lrfk;->a:Lrfk;

    .line 20
    .line 21
    new-instance v3, Lrfe;

    .line 22
    .line 23
    new-instance v4, Lwrt;

    .line 24
    .line 25
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 26
    .line 27
    .line 28
    invoke-direct {v4, v0}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    invoke-direct {v3, v4, v1, v2}, Lrfh;-><init>(Lwrk;Lrfk;I)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {v3}, Lrfh;->j()V

    .line 35
    .line 36
    .line 37
    iput-object v3, p0, Lgnv;->q:Lrfe;

    .line 38
    .line 39
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 40
    .line 41
    const/4 v1, 0x0

    .line 42
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 43
    .line 44
    .line 45
    iput-object v0, p0, Lgnv;->s:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 46
    .line 47
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 48
    .line 49
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 50
    .line 51
    .line 52
    iput-object v0, p0, Lgnv;->t:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 53
    .line 54
    iput v2, p0, Lgnv;->m:I

    .line 55
    .line 56
    const-string v0, ""

    .line 57
    .line 58
    iput-object v0, p0, Lgnv;->f:Ljava/lang/String;

    .line 59
    .line 60
    iput-object v0, p0, Lgnv;->g:Ljava/lang/String;

    .line 61
    .line 62
    iput v1, p0, Lgnv;->h:I

    .line 63
    .line 64
    new-instance v0, Lgns;

    .line 65
    .line 66
    invoke-direct {v0, p0}, Lgns;-><init>(Lgnv;)V

    .line 67
    .line 68
    .line 69
    iput-object v0, p0, Lgnv;->v:Lmvl;

    .line 70
    .line 71
    new-instance v0, Lgnt;

    .line 72
    .line 73
    invoke-direct {v0, p0}, Lgnt;-><init>(Lgnv;)V

    .line 74
    .line 75
    .line 76
    iput-object v0, p0, Lgnv;->x:Lgjx;

    .line 77
    .line 78
    new-instance v0, Lgnu;

    .line 79
    .line 80
    invoke-direct {v0, p0}, Lgnu;-><init>(Lgnv;)V

    .line 81
    .line 82
    .line 83
    iput-object v0, p0, Lgnv;->y:Lpgl;

    .line 84
    .line 85
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    iput-object v0, p0, Lgnv;->r:Lqzm;

    .line 94
    .line 95
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    iput-object p1, p0, Lgnv;->b:Lqhw;

    .line 100
    .line 101
    return-void
.end method

.method private final x(Lpho;Landroid/view/inputmethod/EditorInfo;)Z
    .locals 4

    .line 1
    iget-object v0, p0, Lgnv;->p:Lrfj;

    .line 2
    .line 3
    invoke-virtual {v0}, Lrfj;->m()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    if-eqz v0, :cond_6

    .line 9
    .line 10
    iget-object v0, p0, Lgnv;->o:Loki;

    .line 11
    .line 12
    if-eqz v0, :cond_6

    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    if-eqz p1, :cond_0

    .line 16
    .line 17
    invoke-interface {p1}, Lpho;->q()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    move-object v2, v0

    .line 23
    :goto_0
    if-eqz v2, :cond_1

    .line 24
    .line 25
    const-string v3, "morse"

    .line 26
    .line 27
    invoke-virtual {v2, v3}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 28
    .line 29
    .line 30
    move-result v3

    .line 31
    if-nez v3, :cond_6

    .line 32
    .line 33
    const-string v3, "handwriting"

    .line 34
    .line 35
    invoke-virtual {v2, v3}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 36
    .line 37
    .line 38
    move-result v2

    .line 39
    if-nez v2, :cond_6

    .line 40
    .line 41
    :cond_1
    if-eqz p1, :cond_2

    .line 42
    .line 43
    invoke-interface {p1}, Lpho;->a()Landroid/content/Context;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    :cond_2
    if-eqz v0, :cond_6

    .line 48
    .line 49
    invoke-static {v0, p2}, Lodi;->I(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 50
    .line 51
    .line 52
    move-result p1

    .line 53
    if-nez p1, :cond_6

    .line 54
    .line 55
    iget-object p1, p0, Lgnv;->q:Lrfe;

    .line 56
    .line 57
    invoke-static {p1, p2}, Lodi;->y(Lrfe;Landroid/view/inputmethod/EditorInfo;)Z

    .line 58
    .line 59
    .line 60
    move-result p1

    .line 61
    if-nez p1, :cond_3

    .line 62
    .line 63
    if-eqz p2, :cond_6

    .line 64
    .line 65
    iget-object p0, p2, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 66
    .line 67
    goto :goto_2

    .line 68
    :cond_3
    invoke-static {p2}, Lodi;->ab(Landroid/view/inputmethod/EditorInfo;)Z

    .line 69
    .line 70
    .line 71
    move-result p1

    .line 72
    if-nez p1, :cond_6

    .line 73
    .line 74
    sget-object p1, Lhaa;->a:Lhaa;

    .line 75
    .line 76
    invoke-virtual {p1, v0, p2}, Lhaa;->a(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 77
    .line 78
    .line 79
    move-result p1

    .line 80
    if-eqz p1, :cond_6

    .line 81
    .line 82
    invoke-virtual {p0}, Lgnv;->b()Lmrd;

    .line 83
    .line 84
    .line 85
    move-result-object p1

    .line 86
    invoke-interface {p1}, Lmrd;->v()Z

    .line 87
    .line 88
    .line 89
    move-result p1

    .line 90
    if-eqz p1, :cond_4

    .line 91
    .line 92
    sget-object p1, Lgnw;->n:Lomh;

    .line 93
    .line 94
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object p1

    .line 98
    check-cast p1, Ljava/lang/Boolean;

    .line 99
    .line 100
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 101
    .line 102
    .line 103
    move-result p1

    .line 104
    if-eqz p1, :cond_6

    .line 105
    .line 106
    :cond_4
    iget-object p0, p0, Lgnv;->r:Lqzm;

    .line 107
    .line 108
    const p1, 0x7f14093b

    .line 109
    .line 110
    .line 111
    invoke-virtual {p0, p1}, Lqzm;->ak(I)Z

    .line 112
    .line 113
    .line 114
    move-result p2

    .line 115
    if-eqz p2, :cond_5

    .line 116
    .line 117
    invoke-virtual {p0, p1, v1}, Lcgm;->x(IZ)Z

    .line 118
    .line 119
    .line 120
    move-result p0

    .line 121
    goto :goto_1

    .line 122
    :cond_5
    sget-object p0, Lgnw;->p:Lomh;

    .line 123
    .line 124
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    move-result-object p0

    .line 128
    check-cast p0, Ljava/lang/Boolean;

    .line 129
    .line 130
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 131
    .line 132
    .line 133
    move-result p0

    .line 134
    :goto_1
    if-eqz p0, :cond_6

    .line 135
    .line 136
    const/4 v1, 0x1

    .line 137
    :cond_6
    :goto_2
    return v1
.end method


# virtual methods
.method public final b()Lmrd;
    .locals 0

    .line 1
    iget-object p0, p0, Lgnv;->o:Loki;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Loki;->dB()Lmrd;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    sget-object p0, Lmrd;->c:Lmrd;

    .line 11
    .line 12
    :goto_0
    return-object p0
.end method

.method public final c(Lxqi;)V
    .locals 6

    .line 1
    invoke-virtual {p0}, Lgnv;->t()V

    .line 2
    .line 3
    .line 4
    const/4 v3, 0x1

    .line 5
    const/4 v4, 0x1

    .line 6
    const/4 v1, 0x0

    .line 7
    const/4 v2, 0x1

    .line 8
    move-object v0, p0

    .line 9
    move-object v5, p1

    .line 10
    invoke-virtual/range {v0 .. v5}, Lgnv;->v(ZZZZLxqi;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 6
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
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

.method public final e(Lxqi;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lgnv;->n:Lgoa;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, v0, Lgoa;->c:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 6
    .line 7
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    if-eqz v2, :cond_0

    .line 12
    .line 13
    const v2, 0x7f0b04ff

    .line 14
    .line 15
    .line 16
    const-string v3, "emojify_icon"

    .line 17
    .line 18
    invoke-static {v2, v3}, Lmvr;->a(ILjava/lang/String;)V

    .line 19
    .line 20
    .line 21
    const/4 v2, 0x0

    .line 22
    invoke-virtual {v1, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 23
    .line 24
    .line 25
    const/4 v1, 0x0

    .line 26
    iput-object v1, v0, Lgoa;->e:Lmvd;

    .line 27
    .line 28
    iget-object v0, v0, Lgoa;->b:Lgoc;

    .line 29
    .line 30
    invoke-virtual {v0}, Lgoc;->a()V

    .line 31
    .line 32
    .line 33
    iget-object p0, p0, Lgnv;->b:Lqhw;

    .line 34
    .line 35
    sget-object v0, Lgyk;->b:Lgyk;

    .line 36
    .line 37
    const/4 v1, 0x1

    .line 38
    new-array v1, v1, [Ljava/lang/Object;

    .line 39
    .line 40
    aput-object p1, v1, v2

    .line 41
    .line 42
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    :cond_0
    return-void
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 3

    .line 1
    iget-object p3, p0, Lgnv;->t:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {p3}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result p3

    .line 7
    const-string p4, "onActivate"

    .line 8
    .line 9
    const-string p5, "com/google/android/apps/inputmethod/libs/expression/emojify/impl/EmojifyExtensionImpl"

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    const-string v1, "EmojifyExtensionImpl.java"

    .line 13
    .line 14
    if-eqz p3, :cond_0

    .line 15
    .line 16
    sget-object p1, Lgnv;->a:Lxhg;

    .line 17
    .line 18
    sget-object p2, Lood;->a:Lood;

    .line 19
    .line 20
    invoke-virtual {p1, p2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    const/16 p2, 0x1bf

    .line 25
    .line 26
    invoke-interface {p1, p5, p4, p2, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    check-cast p1, Lxhd;

    .line 31
    .line 32
    const-string p2, "Trying to activate Emojify extension %s while it has already been destroyed."

    .line 33
    .line 34
    invoke-interface {p1, p2, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    invoke-direct {p0, p1, p2}, Lgnv;->x(Lpho;Landroid/view/inputmethod/EditorInfo;)Z

    .line 39
    .line 40
    .line 41
    move-result p2

    .line 42
    if-eqz p2, :cond_3

    .line 43
    .line 44
    iget-object p2, p0, Lgnv;->s:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 45
    .line 46
    const/4 p3, 0x1

    .line 47
    invoke-virtual {p2, p3}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 48
    .line 49
    .line 50
    move-result p2

    .line 51
    if-nez p2, :cond_2

    .line 52
    .line 53
    sget-object p2, Lgnv;->a:Lxhg;

    .line 54
    .line 55
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 56
    .line 57
    .line 58
    move-result-object p2

    .line 59
    check-cast p2, Lxhd;

    .line 60
    .line 61
    const/16 v2, 0x1c9

    .line 62
    .line 63
    invoke-interface {p2, p5, p4, v2, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 64
    .line 65
    .line 66
    move-result-object p2

    .line 67
    check-cast p2, Lxhd;

    .line 68
    .line 69
    const-string p4, "Activating Emojify extension %s."

    .line 70
    .line 71
    invoke-interface {p2, p4, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 72
    .line 73
    .line 74
    new-instance p2, Lgoi;

    .line 75
    .line 76
    invoke-interface {p1}, Lpho;->a()Landroid/content/Context;

    .line 77
    .line 78
    .line 79
    move-result-object p1

    .line 80
    iget-object p4, p0, Lgnv;->b:Lqhw;

    .line 81
    .line 82
    invoke-direct {p2, p1, p4}, Lgoi;-><init>(Landroid/content/Context;Lqhw;)V

    .line 83
    .line 84
    .line 85
    iput-object p2, p0, Lgnv;->d:Lgoi;

    .line 86
    .line 87
    new-instance p1, Lgoa;

    .line 88
    .line 89
    new-instance p2, Lghc;

    .line 90
    .line 91
    const/4 p4, 0x4

    .line 92
    invoke-direct {p2, p0, p4}, Lghc;-><init>(Ljava/lang/Object;I)V

    .line 93
    .line 94
    .line 95
    invoke-direct {p1, p2}, Lgoa;-><init>(Ljava/lang/Runnable;)V

    .line 96
    .line 97
    .line 98
    iput-object p1, p0, Lgnv;->n:Lgoa;

    .line 99
    .line 100
    iget-object p1, p0, Lgnv;->y:Lpgl;

    .line 101
    .line 102
    sget-object p2, Lyav;->a:Lyav;

    .line 103
    .line 104
    invoke-virtual {p1, p2}, Lpgl;->h(Ljava/util/concurrent/Executor;)V

    .line 105
    .line 106
    .line 107
    iget-object p1, p0, Lgnv;->w:Lqpd;

    .line 108
    .line 109
    if-nez p1, :cond_1

    .line 110
    .line 111
    new-instance p1, Lghc;

    .line 112
    .line 113
    const/4 p2, 0x5

    .line 114
    invoke-direct {p1, p0, p2}, Lghc;-><init>(Ljava/lang/Object;I)V

    .line 115
    .line 116
    .line 117
    new-instance p2, Lghc;

    .line 118
    .line 119
    const/4 p4, 0x6

    .line 120
    invoke-direct {p2, p0, p4}, Lghc;-><init>(Ljava/lang/Object;I)V

    .line 121
    .line 122
    .line 123
    sget-object p4, Lsmx;->b:Lqpc;

    .line 124
    .line 125
    invoke-virtual {p4}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 126
    .line 127
    .line 128
    move-result-object p4

    .line 129
    sget-object p5, Lqpg;->a:Ljava/util/Map;

    .line 130
    .line 131
    new-instance p5, Lqpf;

    .line 132
    .line 133
    invoke-direct {p5, v0, p1, p2, p4}, Lqpf;-><init>(ZLjava/lang/Runnable;Ljava/lang/Runnable;Ljava/lang/Class;)V

    .line 134
    .line 135
    .line 136
    iput-object p5, p0, Lgnv;->w:Lqpd;

    .line 137
    .line 138
    sget-object p1, Lnqi;->b:Lnqi;

    .line 139
    .line 140
    invoke-virtual {p5, p1}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 141
    .line 142
    .line 143
    :cond_1
    iget-object p1, p0, Lgnv;->x:Lgjx;

    .line 144
    .line 145
    sget-object p2, Lnqi;->b:Lnqi;

    .line 146
    .line 147
    invoke-virtual {p1, p2}, Lgjx;->d(Ljava/util/concurrent/Executor;)V

    .line 148
    .line 149
    .line 150
    iget-object p0, p0, Lgnv;->v:Lmvl;

    .line 151
    .line 152
    invoke-virtual {p0, p2}, Lmvl;->g(Ljava/util/concurrent/Executor;)V

    .line 153
    .line 154
    .line 155
    :cond_2
    move v0, p3

    .line 156
    :cond_3
    :goto_0
    return v0
.end method

.method public final synthetic ga()V
    .locals 0

    .line 1
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 3

    .line 1
    const-string p1, "EmojifyExtensionImpl.onCreate"

    .line 2
    .line 3
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p1, "EmojifyExtensionImpl.java"

    .line 7
    .line 8
    const-string p2, "Must be created on the UI thread"

    .line 9
    .line 10
    :try_start_0
    invoke-static {p2}, Lpjh;->aC(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    sget-object p2, Lgnv;->a:Lxhg;

    .line 14
    .line 15
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object p2

    .line 19
    check-cast p2, Lxhd;

    .line 20
    .line 21
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/emojify/impl/EmojifyExtensionImpl"

    .line 22
    .line 23
    const-string v1, "onCreate"

    .line 24
    .line 25
    const/16 v2, 0x25a

    .line 26
    .line 27
    invoke-interface {p2, v0, v1, v2, p1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    check-cast p1, Lxhd;

    .line 32
    .line 33
    const-string p2, "Creating Emojify extension %s."

    .line 34
    .line 35
    invoke-interface {p1, p2, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 36
    .line 37
    .line 38
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 39
    .line 40
    .line 41
    return-void

    .line 42
    :catchall_0
    move-exception p0

    .line 43
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 44
    .line 45
    .line 46
    throw p0
.end method

.method public final gc()V
    .locals 5

    .line 1
    const-string v0, "EmojifyExtensionImpl.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "Must be created on the UI thread"

    .line 7
    .line 8
    :try_start_0
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lgnv;->t:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    const/4 v2, 0x1

    .line 15
    invoke-virtual {v0, v1, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    sget-object v1, Lgnv;->a:Lxhg;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 20
    .line 21
    const-string v2, "onDestroy"

    .line 22
    .line 23
    const-string v3, "com/google/android/apps/inputmethod/libs/expression/emojify/impl/EmojifyExtensionImpl"

    .line 24
    .line 25
    const-string v4, "EmojifyExtensionImpl.java"

    .line 26
    .line 27
    if-eqz v0, :cond_0

    .line 28
    .line 29
    :try_start_1
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    check-cast v0, Lxhd;

    .line 34
    .line 35
    const/16 v1, 0x261

    .line 36
    .line 37
    invoke-interface {v0, v3, v2, v1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    check-cast v0, Lxhd;

    .line 42
    .line 43
    const-string v1, "Destroying Emojify extension %s."

    .line 44
    .line 45
    invoke-interface {v0, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 46
    .line 47
    .line 48
    iget-object v0, p0, Lgnv;->s:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 49
    .line 50
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    if-eqz v0, :cond_1

    .line 55
    .line 56
    invoke-virtual {p0}, Lgnv;->hp()V

    .line 57
    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_0
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    check-cast v0, Lxhd;

    .line 65
    .line 66
    const/16 v1, 0x268

    .line 67
    .line 68
    invoke-interface {v0, v3, v2, v1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    check-cast v0, Lxhd;

    .line 73
    .line 74
    const-string v1, "Emojify extension %s is already destroyed."

    .line 75
    .line 76
    invoke-interface {v0, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 77
    .line 78
    .line 79
    :cond_1
    :goto_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 80
    .line 81
    .line 82
    return-void

    .line 83
    :catchall_0
    move-exception p0

    .line 84
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 85
    .line 86
    .line 87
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

.method public final synthetic getDumpableTag()Ljava/lang/String;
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

.method public final gy(Lqge;)V
    .locals 1

    .line 1
    iget p1, p0, Lgnv;->m:I

    .line 2
    .line 3
    const/4 v0, 0x2

    .line 4
    if-ne p1, v0, :cond_0

    .line 5
    .line 6
    sget-object p1, Lxqi;->q:Lxqi;

    .line 7
    .line 8
    invoke-virtual {p0, p1}, Lgnv;->c(Lxqi;)V

    .line 9
    .line 10
    .line 11
    :cond_0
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

.method public final synthetic hF()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final hG(Loki;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lgnv;->o:Loki;

    .line 2
    .line 3
    return-void
.end method

.method public final hH()V
    .locals 2

    .line 1
    iget v0, p0, Lgnv;->m:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    if-ne v0, v1, :cond_0

    .line 5
    .line 6
    sget-object v0, Lxqi;->k:Lxqi;

    .line 7
    .line 8
    invoke-virtual {p0, v0}, Lgnv;->c(Lxqi;)V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final hp()V
    .locals 9

    .line 1
    iget-object v0, p0, Lgnv;->s:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-eqz v0, :cond_7

    .line 9
    .line 10
    sget-object v0, Lgnv;->a:Lxhg;

    .line 11
    .line 12
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Lxhd;

    .line 17
    .line 18
    const/16 v2, 0x22a

    .line 19
    .line 20
    const-string v3, "EmojifyExtensionImpl.java"

    .line 21
    .line 22
    const-string v4, "com/google/android/apps/inputmethod/libs/expression/emojify/impl/EmojifyExtensionImpl"

    .line 23
    .line 24
    const-string v5, "onDeactivate"

    .line 25
    .line 26
    invoke-interface {v0, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Lxhd;

    .line 31
    .line 32
    const-string v2, "Deactivating Emojify extension %s."

    .line 33
    .line 34
    invoke-interface {v0, v2, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    iget-object v0, p0, Lgnv;->d:Lgoi;

    .line 38
    .line 39
    const/4 v2, 0x0

    .line 40
    if-eqz v0, :cond_1

    .line 41
    .line 42
    iget-object v3, v0, Lgoi;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 43
    .line 44
    invoke-virtual {v3, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 45
    .line 46
    .line 47
    move-result v3

    .line 48
    if-eqz v3, :cond_0

    .line 49
    .line 50
    invoke-static {v0}, Lomk;->l(Lomj;)V

    .line 51
    .line 52
    .line 53
    :cond_0
    iget-object v0, p0, Lgnv;->d:Lgoi;

    .line 54
    .line 55
    invoke-virtual {v0}, Lgoi;->f()V

    .line 56
    .line 57
    .line 58
    iput-object v2, p0, Lgnv;->d:Lgoi;

    .line 59
    .line 60
    :cond_1
    iget-object v0, p0, Lgnv;->y:Lpgl;

    .line 61
    .line 62
    invoke-virtual {v0}, Lpgl;->j()V

    .line 63
    .line 64
    .line 65
    iget-object v0, p0, Lgnv;->w:Lqpd;

    .line 66
    .line 67
    if-eqz v0, :cond_2

    .line 68
    .line 69
    invoke-virtual {v0}, Lqpd;->g()V

    .line 70
    .line 71
    .line 72
    iput-object v2, p0, Lgnv;->w:Lqpd;

    .line 73
    .line 74
    :cond_2
    iget-object v0, p0, Lgnv;->x:Lgjx;

    .line 75
    .line 76
    invoke-virtual {v0}, Lgjx;->e()V

    .line 77
    .line 78
    .line 79
    iget-object v0, p0, Lgnv;->v:Lmvl;

    .line 80
    .line 81
    invoke-virtual {v0}, Lmvl;->i()V

    .line 82
    .line 83
    .line 84
    iget v0, p0, Lgnv;->m:I

    .line 85
    .line 86
    const/4 v3, 0x2

    .line 87
    if-ne v0, v3, :cond_3

    .line 88
    .line 89
    invoke-virtual {p0}, Lgnv;->t()V

    .line 90
    .line 91
    .line 92
    :cond_3
    iget v0, p0, Lgnv;->m:I

    .line 93
    .line 94
    if-ne v0, v3, :cond_4

    .line 95
    .line 96
    sget-object v0, Lxqi;->r:Lxqi;

    .line 97
    .line 98
    goto :goto_0

    .line 99
    :cond_4
    sget-object v0, Lxqi;->h:Lxqi;

    .line 100
    .line 101
    :goto_0
    move-object v8, v0

    .line 102
    const/4 v6, 0x1

    .line 103
    const/4 v7, 0x1

    .line 104
    const/4 v4, 0x1

    .line 105
    const/4 v5, 0x1

    .line 106
    move-object v3, p0

    .line 107
    invoke-virtual/range {v3 .. v8}, Lgnv;->v(ZZZZLxqi;)V

    .line 108
    .line 109
    .line 110
    iput-boolean v1, v3, Lgnv;->c:Z

    .line 111
    .line 112
    iget-object p0, v3, Lgnv;->e:Lorm;

    .line 113
    .line 114
    if-eqz p0, :cond_6

    .line 115
    .line 116
    invoke-virtual {p0}, Lybk;->isDone()Z

    .line 117
    .line 118
    .line 119
    move-result p0

    .line 120
    if-nez p0, :cond_5

    .line 121
    .line 122
    iget-object p0, v3, Lgnv;->e:Lorm;

    .line 123
    .line 124
    invoke-virtual {p0, v1}, Lybk;->cancel(Z)Z

    .line 125
    .line 126
    .line 127
    :cond_5
    iput-object v2, v3, Lgnv;->e:Lorm;

    .line 128
    .line 129
    :cond_6
    iget-object p0, v3, Lgnv;->n:Lgoa;

    .line 130
    .line 131
    if-eqz p0, :cond_7

    .line 132
    .line 133
    iget-object p0, p0, Lgoa;->b:Lgoc;

    .line 134
    .line 135
    invoke-virtual {p0}, Lgoc;->b()V

    .line 136
    .line 137
    .line 138
    iput-object v2, v3, Lgnv;->n:Lgoa;

    .line 139
    .line 140
    :cond_7
    return-void
.end method

.method public final k(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 0

    .line 1
    invoke-static {}, Laakf;->l()Lpho;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    invoke-direct {p0, p2, p1}, Lgnv;->x(Lpho;Landroid/view/inputmethod/EditorInfo;)Z

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    iget-object p2, p0, Lgnv;->s:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 10
    .line 11
    if-eqz p1, :cond_0

    .line 12
    .line 13
    invoke-virtual {p2}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    if-nez p1, :cond_1

    .line 18
    .line 19
    iget-object p0, p0, Lgnv;->o:Loki;

    .line 20
    .line 21
    if-eqz p0, :cond_1

    .line 22
    .line 23
    invoke-virtual {p0}, Loki;->aA()V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    invoke-virtual {p2}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    if-eqz p1, :cond_1

    .line 32
    .line 33
    iget-object p0, p0, Lgnv;->o:Loki;

    .line 34
    .line 35
    if-eqz p0, :cond_1

    .line 36
    .line 37
    invoke-virtual {p0}, Loki;->M()V

    .line 38
    .line 39
    .line 40
    :cond_1
    :goto_0
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 6

    .line 1
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    iget v0, p1, Lqey;->c:I

    .line 12
    .line 13
    const/16 v1, -0x279a

    .line 14
    .line 15
    if-ne v0, v1, :cond_3

    .line 16
    .line 17
    iget-object p1, p1, Lqey;->e:Ljava/lang/Object;

    .line 18
    .line 19
    instance-of v0, p1, Ljava/lang/Boolean;

    .line 20
    .line 21
    if-eqz v0, :cond_2

    .line 22
    .line 23
    check-cast p1, Ljava/lang/Boolean;

    .line 24
    .line 25
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 26
    .line 27
    .line 28
    move-result p1

    .line 29
    if-eqz p1, :cond_3

    .line 30
    .line 31
    iget p1, p0, Lgnv;->m:I

    .line 32
    .line 33
    const/4 v0, 0x2

    .line 34
    if-ne p1, v0, :cond_0

    .line 35
    .line 36
    invoke-virtual {p0}, Lgnv;->t()V

    .line 37
    .line 38
    .line 39
    :cond_0
    iget p1, p0, Lgnv;->m:I

    .line 40
    .line 41
    if-ne p1, v0, :cond_1

    .line 42
    .line 43
    sget-object p1, Lxqi;->x:Lxqi;

    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_1
    sget-object p1, Lxqi;->w:Lxqi;

    .line 47
    .line 48
    :goto_0
    move-object v5, p1

    .line 49
    const/4 v3, 0x1

    .line 50
    const/4 v4, 0x1

    .line 51
    const/4 v1, 0x1

    .line 52
    const/4 v2, 0x1

    .line 53
    move-object v0, p0

    .line 54
    invoke-virtual/range {v0 .. v5}, Lgnv;->v(ZZZZLxqi;)V

    .line 55
    .line 56
    .line 57
    goto :goto_1

    .line 58
    :cond_2
    sget-object p0, Lgnv;->a:Lxhg;

    .line 59
    .line 60
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    check-cast p0, Lxhd;

    .line 65
    .line 66
    const/16 p1, 0x180

    .line 67
    .line 68
    const-string v0, "EmojifyExtensionImpl.java"

    .line 69
    .line 70
    const-string v1, "com/google/android/apps/inputmethod/libs/expression/emojify/impl/EmojifyExtensionImpl"

    .line 71
    .line 72
    const-string v2, "consumeEvent"

    .line 73
    .line 74
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    check-cast p0, Lxhd;

    .line 79
    .line 80
    const-string p1, "Bad keyData with ACCEPTS_UNDO"

    .line 81
    .line 82
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    :cond_3
    :goto_1
    const/4 p0, 0x0

    .line 86
    return p0
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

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

.method public final t()V
    .locals 10

    .line 1
    iget-object v0, p0, Lgnv;->i:Lgnj;

    .line 2
    .line 3
    iget-object v1, p0, Lgnv;->b:Lqhw;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    if-eqz v0, :cond_2

    .line 8
    .line 9
    sget-object v4, Lgyk;->e:Lgyk;

    .line 10
    .line 11
    sget-object v5, Lxqj;->a:Lxqj;

    .line 12
    .line 13
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 14
    .line 15
    .line 16
    move-result-object v5

    .line 17
    iget v6, v0, Lgnj;->b:I

    .line 18
    .line 19
    invoke-static {v6}, Lgni;->b(I)Lgni;

    .line 20
    .line 21
    .line 22
    move-result-object v6

    .line 23
    if-nez v6, :cond_0

    .line 24
    .line 25
    sget-object v6, Lgni;->g:Lgni;

    .line 26
    .line 27
    :cond_0
    invoke-static {v6}, Lgyo;->b(Lgni;)I

    .line 28
    .line 29
    .line 30
    move-result v6

    .line 31
    invoke-virtual {v5}, Laawz;->O()V

    .line 32
    .line 33
    .line 34
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 35
    .line 36
    check-cast v7, Lxqj;

    .line 37
    .line 38
    add-int/lit8 v6, v6, -0x1

    .line 39
    .line 40
    iput v6, v7, Lxqj;->e:I

    .line 41
    .line 42
    iget v6, v7, Lxqj;->b:I

    .line 43
    .line 44
    or-int/lit8 v6, v6, 0x4

    .line 45
    .line 46
    iput v6, v7, Lxqj;->b:I

    .line 47
    .line 48
    iget v6, v0, Lgnj;->d:I

    .line 49
    .line 50
    int-to-long v6, v6

    .line 51
    invoke-virtual {v5}, Laawz;->O()V

    .line 52
    .line 53
    .line 54
    iget-object v8, v5, Laawz;->b:Laaxe;

    .line 55
    .line 56
    check-cast v8, Lxqj;

    .line 57
    .line 58
    iget v9, v8, Lxqj;->b:I

    .line 59
    .line 60
    or-int/lit8 v9, v9, 0x8

    .line 61
    .line 62
    iput v9, v8, Lxqj;->b:I

    .line 63
    .line 64
    iput-wide v6, v8, Lxqj;->f:J

    .line 65
    .line 66
    iget v6, p0, Lgnv;->k:I

    .line 67
    .line 68
    add-int/lit8 v6, v6, -0x1

    .line 69
    .line 70
    invoke-virtual {v5}, Laawz;->O()V

    .line 71
    .line 72
    .line 73
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 74
    .line 75
    check-cast v7, Lxqj;

    .line 76
    .line 77
    iget v8, v7, Lxqj;->b:I

    .line 78
    .line 79
    or-int/2addr v8, v3

    .line 80
    iput v8, v7, Lxqj;->b:I

    .line 81
    .line 82
    int-to-long v8, v6

    .line 83
    iput-wide v8, v7, Lxqj;->c:J

    .line 84
    .line 85
    iget p0, p0, Lgnv;->l:I

    .line 86
    .line 87
    int-to-long v6, p0

    .line 88
    invoke-virtual {v5}, Laawz;->O()V

    .line 89
    .line 90
    .line 91
    iget-object p0, v5, Laawz;->b:Laaxe;

    .line 92
    .line 93
    check-cast p0, Lxqj;

    .line 94
    .line 95
    iget v8, p0, Lxqj;->b:I

    .line 96
    .line 97
    or-int/lit8 v8, v8, 0x10

    .line 98
    .line 99
    iput v8, p0, Lxqj;->b:I

    .line 100
    .line 101
    iput-wide v6, p0, Lxqj;->g:J

    .line 102
    .line 103
    invoke-virtual {v5}, Laawz;->O()V

    .line 104
    .line 105
    .line 106
    iget-object p0, v5, Laawz;->b:Laaxe;

    .line 107
    .line 108
    check-cast p0, Lxqj;

    .line 109
    .line 110
    iget v6, p0, Lxqj;->b:I

    .line 111
    .line 112
    or-int/lit8 v6, v6, 0x40

    .line 113
    .line 114
    iput v6, p0, Lxqj;->b:I

    .line 115
    .line 116
    iput-boolean v3, p0, Lxqj;->i:Z

    .line 117
    .line 118
    iget-object p0, v0, Lgnj;->e:Ljava/lang/String;

    .line 119
    .line 120
    invoke-virtual {v5}, Laawz;->O()V

    .line 121
    .line 122
    .line 123
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 124
    .line 125
    check-cast v6, Lxqj;

    .line 126
    .line 127
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    iget v7, v6, Lxqj;->b:I

    .line 131
    .line 132
    or-int/lit16 v7, v7, 0x80

    .line 133
    .line 134
    iput v7, v6, Lxqj;->b:I

    .line 135
    .line 136
    iput-object p0, v6, Lxqj;->j:Ljava/lang/String;

    .line 137
    .line 138
    iget p0, v0, Lgnj;->f:I

    .line 139
    .line 140
    invoke-static {p0}, La;->au(I)I

    .line 141
    .line 142
    .line 143
    move-result p0

    .line 144
    if-nez p0, :cond_1

    .line 145
    .line 146
    move p0, v3

    .line 147
    :cond_1
    invoke-static {p0}, Lgqi;->h(I)I

    .line 148
    .line 149
    .line 150
    move-result p0

    .line 151
    invoke-virtual {v5}, Laawz;->O()V

    .line 152
    .line 153
    .line 154
    iget-object v0, v5, Laawz;->b:Laaxe;

    .line 155
    .line 156
    check-cast v0, Lxqj;

    .line 157
    .line 158
    add-int/lit8 p0, p0, -0x1

    .line 159
    .line 160
    iput p0, v0, Lxqj;->l:I

    .line 161
    .line 162
    iget p0, v0, Lxqj;->b:I

    .line 163
    .line 164
    or-int/lit16 p0, p0, 0x200

    .line 165
    .line 166
    iput p0, v0, Lxqj;->b:I

    .line 167
    .line 168
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 169
    .line 170
    .line 171
    move-result-object p0

    .line 172
    new-array v0, v3, [Ljava/lang/Object;

    .line 173
    .line 174
    aput-object p0, v0, v2

    .line 175
    .line 176
    invoke-interface {v1, v4, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 177
    .line 178
    .line 179
    goto :goto_0

    .line 180
    :cond_2
    sget-object v0, Lgyk;->f:Lgyk;

    .line 181
    .line 182
    sget-object v4, Lxqj;->a:Lxqj;

    .line 183
    .line 184
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 185
    .line 186
    .line 187
    move-result-object v4

    .line 188
    iget v5, p0, Lgnv;->k:I

    .line 189
    .line 190
    add-int/lit8 v5, v5, -0x1

    .line 191
    .line 192
    invoke-virtual {v4}, Laawz;->O()V

    .line 193
    .line 194
    .line 195
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 196
    .line 197
    check-cast v6, Lxqj;

    .line 198
    .line 199
    iget v7, v6, Lxqj;->b:I

    .line 200
    .line 201
    or-int/2addr v7, v3

    .line 202
    iput v7, v6, Lxqj;->b:I

    .line 203
    .line 204
    int-to-long v7, v5

    .line 205
    iput-wide v7, v6, Lxqj;->c:J

    .line 206
    .line 207
    iget p0, p0, Lgnv;->l:I

    .line 208
    .line 209
    int-to-long v5, p0

    .line 210
    invoke-virtual {v4}, Laawz;->O()V

    .line 211
    .line 212
    .line 213
    iget-object p0, v4, Laawz;->b:Laaxe;

    .line 214
    .line 215
    check-cast p0, Lxqj;

    .line 216
    .line 217
    iget v7, p0, Lxqj;->b:I

    .line 218
    .line 219
    or-int/lit8 v7, v7, 0x10

    .line 220
    .line 221
    iput v7, p0, Lxqj;->b:I

    .line 222
    .line 223
    iput-wide v5, p0, Lxqj;->g:J

    .line 224
    .line 225
    invoke-virtual {v4}, Laawz;->O()V

    .line 226
    .line 227
    .line 228
    iget-object p0, v4, Laawz;->b:Laaxe;

    .line 229
    .line 230
    check-cast p0, Lxqj;

    .line 231
    .line 232
    iget v5, p0, Lxqj;->b:I

    .line 233
    .line 234
    or-int/lit8 v5, v5, 0x40

    .line 235
    .line 236
    iput v5, p0, Lxqj;->b:I

    .line 237
    .line 238
    iput-boolean v3, p0, Lxqj;->i:Z

    .line 239
    .line 240
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 241
    .line 242
    .line 243
    move-result-object p0

    .line 244
    new-array v3, v3, [Ljava/lang/Object;

    .line 245
    .line 246
    aput-object p0, v3, v2

    .line 247
    .line 248
    invoke-interface {v1, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 249
    .line 250
    .line 251
    :goto_0
    return-void
.end method

.method public final u(Lpfx;)V
    .locals 9

    .line 1
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-virtual {v0}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    const/4 v2, 0x2

    .line 18
    if-eqz v1, :cond_2

    .line 19
    .line 20
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 21
    .line 22
    .line 23
    iget p1, p0, Lgnv;->m:I

    .line 24
    .line 25
    if-ne p1, v2, :cond_0

    .line 26
    .line 27
    invoke-virtual {p0}, Lgnv;->t()V

    .line 28
    .line 29
    .line 30
    :cond_0
    iget p1, p0, Lgnv;->m:I

    .line 31
    .line 32
    if-ne p1, v2, :cond_1

    .line 33
    .line 34
    sget-object p1, Lxqi;->j:Lxqi;

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_1
    sget-object p1, Lxqi;->g:Lxqi;

    .line 38
    .line 39
    :goto_0
    move-object v5, p1

    .line 40
    const/4 v3, 0x1

    .line 41
    const/4 v4, 0x1

    .line 42
    const/4 v1, 0x1

    .line 43
    const/4 v2, 0x1

    .line 44
    move-object v0, p0

    .line 45
    invoke-virtual/range {v0 .. v5}, Lgnv;->v(ZZZZLxqi;)V

    .line 46
    .line 47
    .line 48
    goto :goto_1

    .line 49
    :cond_2
    move-object v3, p0

    .line 50
    iget p0, v3, Lgnv;->m:I

    .line 51
    .line 52
    if-ne p0, v2, :cond_5

    .line 53
    .line 54
    iget-object p0, v3, Lgnv;->g:Ljava/lang/String;

    .line 55
    .line 56
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 57
    .line 58
    .line 59
    move-result p0

    .line 60
    if-nez p0, :cond_3

    .line 61
    .line 62
    iget-object p0, v3, Lgnv;->g:Ljava/lang/String;

    .line 63
    .line 64
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    invoke-virtual {p0, v0}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z

    .line 69
    .line 70
    .line 71
    move-result p0

    .line 72
    if-nez p0, :cond_3

    .line 73
    .line 74
    sget-object p0, Lxqi;->l:Lxqi;

    .line 75
    .line 76
    invoke-virtual {v3, p0}, Lgnv;->c(Lxqi;)V

    .line 77
    .line 78
    .line 79
    goto :goto_1

    .line 80
    :cond_3
    invoke-virtual {p1}, Lpfx;->e()I

    .line 81
    .line 82
    .line 83
    move-result p0

    .line 84
    invoke-virtual {p1}, Lpfx;->f()I

    .line 85
    .line 86
    .line 87
    move-result v0

    .line 88
    if-eq p0, v0, :cond_6

    .line 89
    .line 90
    invoke-virtual {p1}, Lpfx;->m()Z

    .line 91
    .line 92
    .line 93
    move-result p0

    .line 94
    if-eqz p0, :cond_4

    .line 95
    .line 96
    sget-object p0, Lxqi;->t:Lxqi;

    .line 97
    .line 98
    invoke-virtual {v3, p0}, Lgnv;->c(Lxqi;)V

    .line 99
    .line 100
    .line 101
    goto :goto_1

    .line 102
    :cond_4
    sget-object p0, Lxqi;->u:Lxqi;

    .line 103
    .line 104
    invoke-virtual {v3, p0}, Lgnv;->c(Lxqi;)V

    .line 105
    .line 106
    .line 107
    goto :goto_1

    .line 108
    :cond_5
    invoke-static {v0}, Lhdx;->a(Ljava/lang/String;)Lwyx;

    .line 109
    .line 110
    .line 111
    move-result-object p0

    .line 112
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 113
    .line 114
    .line 115
    move-result p1

    .line 116
    if-nez p1, :cond_6

    .line 117
    .line 118
    sget-object p1, Lgnw;->q:Lomh;

    .line 119
    .line 120
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object p1

    .line 124
    check-cast p1, Ljava/lang/String;

    .line 125
    .line 126
    invoke-static {p0}, Lwcs;->az(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    move-result-object p0

    .line 130
    check-cast p0, Lfxc;

    .line 131
    .line 132
    iget-object p0, p0, Lfxc;->a:Ljava/lang/String;

    .line 133
    .line 134
    invoke-virtual {p1, p0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 135
    .line 136
    .line 137
    move-result p0

    .line 138
    if-eqz p0, :cond_6

    .line 139
    .line 140
    const/4 v7, 0x1

    .line 141
    sget-object v8, Lxqi;->e:Lxqi;

    .line 142
    .line 143
    const/4 v4, 0x1

    .line 144
    const/4 v5, 0x1

    .line 145
    const/4 v6, 0x1

    .line 146
    invoke-virtual/range {v3 .. v8}, Lgnv;->v(ZZZZLxqi;)V

    .line 147
    .line 148
    .line 149
    :cond_6
    :goto_1
    return-void
.end method

.method public final v(ZZZZLxqi;)V
    .locals 3

    .line 1
    const-string v0, ""

    .line 2
    .line 3
    iput-object v0, p0, Lgnv;->f:Ljava/lang/String;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    iput-object v1, p0, Lgnv;->i:Lgnj;

    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    iput v2, p0, Lgnv;->h:I

    .line 10
    .line 11
    iput-object v1, p0, Lgnv;->j:Lwyx;

    .line 12
    .line 13
    const/4 v1, 0x1

    .line 14
    iput v1, p0, Lgnv;->m:I

    .line 15
    .line 16
    iget-object v1, p0, Lgnv;->n:Lgoa;

    .line 17
    .line 18
    if-eqz v1, :cond_0

    .line 19
    .line 20
    if-eqz p4, :cond_0

    .line 21
    .line 22
    iget-object p4, v1, Lgoa;->b:Lgoc;

    .line 23
    .line 24
    invoke-virtual {p4}, Lgoc;->a()V

    .line 25
    .line 26
    .line 27
    :cond_0
    if-eqz p1, :cond_1

    .line 28
    .line 29
    iput-object v0, p0, Lgnv;->g:Ljava/lang/String;

    .line 30
    .line 31
    :cond_1
    if-eqz p2, :cond_3

    .line 32
    .line 33
    if-nez p5, :cond_2

    .line 34
    .line 35
    sget-object p5, Lxqi;->a:Lxqi;

    .line 36
    .line 37
    :cond_2
    invoke-virtual {p0, p5}, Lgnv;->e(Lxqi;)V

    .line 38
    .line 39
    .line 40
    :cond_3
    if-eqz p3, :cond_4

    .line 41
    .line 42
    iput v2, p0, Lgnv;->l:I

    .line 43
    .line 44
    :cond_4
    return-void
.end method

.method public final w(Ljava/util/List;Lgoa;)V
    .locals 9

    .line 1
    iget v0, p0, Lgnv;->h:I

    .line 2
    .line 3
    invoke-interface {p1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lgnj;

    .line 8
    .line 9
    iput-object v0, p0, Lgnv;->i:Lgnj;

    .line 10
    .line 11
    iget-object v1, v0, Lgnj;->c:Ljava/lang/String;

    .line 12
    .line 13
    iput-object v1, p0, Lgnv;->g:Ljava/lang/String;

    .line 14
    .line 15
    sget-object v1, Lgyk;->d:Lgyk;

    .line 16
    .line 17
    sget-object v2, Lxqj;->a:Lxqj;

    .line 18
    .line 19
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    iget v3, v0, Lgnj;->b:I

    .line 24
    .line 25
    invoke-static {v3}, Lgni;->b(I)Lgni;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    if-nez v3, :cond_0

    .line 30
    .line 31
    sget-object v3, Lgni;->g:Lgni;

    .line 32
    .line 33
    :cond_0
    invoke-static {v3}, Lgyo;->b(Lgni;)I

    .line 34
    .line 35
    .line 36
    move-result v3

    .line 37
    invoke-virtual {v2}, Laawz;->O()V

    .line 38
    .line 39
    .line 40
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 41
    .line 42
    check-cast v4, Lxqj;

    .line 43
    .line 44
    add-int/lit8 v3, v3, -0x1

    .line 45
    .line 46
    iput v3, v4, Lxqj;->e:I

    .line 47
    .line 48
    iget v3, v4, Lxqj;->b:I

    .line 49
    .line 50
    or-int/lit8 v3, v3, 0x4

    .line 51
    .line 52
    iput v3, v4, Lxqj;->b:I

    .line 53
    .line 54
    iget v3, v0, Lgnj;->d:I

    .line 55
    .line 56
    int-to-long v3, v3

    .line 57
    invoke-virtual {v2}, Laawz;->O()V

    .line 58
    .line 59
    .line 60
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 61
    .line 62
    check-cast v5, Lxqj;

    .line 63
    .line 64
    iget v6, v5, Lxqj;->b:I

    .line 65
    .line 66
    or-int/lit8 v6, v6, 0x8

    .line 67
    .line 68
    iput v6, v5, Lxqj;->b:I

    .line 69
    .line 70
    iput-wide v3, v5, Lxqj;->f:J

    .line 71
    .line 72
    iget v3, p0, Lgnv;->k:I

    .line 73
    .line 74
    add-int/lit8 v3, v3, -0x1

    .line 75
    .line 76
    invoke-virtual {v2}, Laawz;->O()V

    .line 77
    .line 78
    .line 79
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 80
    .line 81
    check-cast v4, Lxqj;

    .line 82
    .line 83
    iget v5, v4, Lxqj;->b:I

    .line 84
    .line 85
    const/4 v6, 0x1

    .line 86
    or-int/2addr v5, v6

    .line 87
    iput v5, v4, Lxqj;->b:I

    .line 88
    .line 89
    int-to-long v7, v3

    .line 90
    iput-wide v7, v4, Lxqj;->c:J

    .line 91
    .line 92
    iget v3, p0, Lgnv;->l:I

    .line 93
    .line 94
    int-to-long v3, v3

    .line 95
    invoke-virtual {v2}, Laawz;->O()V

    .line 96
    .line 97
    .line 98
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 99
    .line 100
    check-cast v5, Lxqj;

    .line 101
    .line 102
    iget v7, v5, Lxqj;->b:I

    .line 103
    .line 104
    or-int/lit8 v7, v7, 0x10

    .line 105
    .line 106
    iput v7, v5, Lxqj;->b:I

    .line 107
    .line 108
    iput-wide v3, v5, Lxqj;->g:J

    .line 109
    .line 110
    invoke-virtual {v2}, Laawz;->O()V

    .line 111
    .line 112
    .line 113
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 114
    .line 115
    check-cast v3, Lxqj;

    .line 116
    .line 117
    iget v4, v3, Lxqj;->b:I

    .line 118
    .line 119
    or-int/lit8 v4, v4, 0x40

    .line 120
    .line 121
    iput v4, v3, Lxqj;->b:I

    .line 122
    .line 123
    const/4 v4, 0x0

    .line 124
    iput-boolean v4, v3, Lxqj;->i:Z

    .line 125
    .line 126
    iget v3, v0, Lgnj;->f:I

    .line 127
    .line 128
    invoke-static {v3}, La;->au(I)I

    .line 129
    .line 130
    .line 131
    move-result v3

    .line 132
    if-nez v3, :cond_1

    .line 133
    .line 134
    move v3, v6

    .line 135
    :cond_1
    iget-object v5, p0, Lgnv;->b:Lqhw;

    .line 136
    .line 137
    invoke-static {v3}, Lgqi;->h(I)I

    .line 138
    .line 139
    .line 140
    move-result v3

    .line 141
    invoke-virtual {v2}, Laawz;->O()V

    .line 142
    .line 143
    .line 144
    iget-object v7, v2, Laawz;->b:Laaxe;

    .line 145
    .line 146
    check-cast v7, Lxqj;

    .line 147
    .line 148
    add-int/lit8 v3, v3, -0x1

    .line 149
    .line 150
    iput v3, v7, Lxqj;->l:I

    .line 151
    .line 152
    iget v3, v7, Lxqj;->b:I

    .line 153
    .line 154
    or-int/lit16 v3, v3, 0x200

    .line 155
    .line 156
    iput v3, v7, Lxqj;->b:I

    .line 157
    .line 158
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 159
    .line 160
    .line 161
    move-result-object v2

    .line 162
    new-array v3, v6, [Ljava/lang/Object;

    .line 163
    .line 164
    aput-object v2, v3, v4

    .line 165
    .line 166
    invoke-interface {v5, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 167
    .line 168
    .line 169
    iget-object v1, v0, Lgnj;->c:Ljava/lang/String;

    .line 170
    .line 171
    new-instance v2, Lfts;

    .line 172
    .line 173
    const/4 v3, 0x6

    .line 174
    invoke-direct {v2, p0, v3}, Lfts;-><init>(Ljava/lang/Object;I)V

    .line 175
    .line 176
    .line 177
    invoke-static {v1, v2}, Lhdx;->c(Ljava/lang/String;Ljava/util/function/Consumer;)V

    .line 178
    .line 179
    .line 180
    invoke-virtual {p0}, Lgnv;->b()Lmrd;

    .line 181
    .line 182
    .line 183
    move-result-object v1

    .line 184
    iget-object v2, v0, Lgnj;->c:Ljava/lang/String;

    .line 185
    .line 186
    invoke-interface {v1, v2}, Lmrd;->g(Ljava/lang/CharSequence;)V

    .line 187
    .line 188
    .line 189
    sget-boolean v1, Lmqs;->a:Z

    .line 190
    .line 191
    if-eqz v1, :cond_3

    .line 192
    .line 193
    iget v1, p0, Lgnv;->h:I

    .line 194
    .line 195
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 196
    .line 197
    .line 198
    move-result p1

    .line 199
    add-int/lit8 p1, p1, -0x1

    .line 200
    .line 201
    if-ne v1, p1, :cond_2

    .line 202
    .line 203
    const p1, 0x7f140aee

    .line 204
    .line 205
    .line 206
    goto :goto_0

    .line 207
    :cond_2
    const p1, 0x7f140812

    .line 208
    .line 209
    .line 210
    :goto_0
    invoke-virtual {p2, p1}, Lgoa;->a(I)V

    .line 211
    .line 212
    .line 213
    goto :goto_2

    .line 214
    :cond_3
    invoke-virtual {p0}, Lgnv;->b()Lmrd;

    .line 215
    .line 216
    .line 217
    move-result-object v1

    .line 218
    iget v2, p0, Lgnv;->h:I

    .line 219
    .line 220
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 221
    .line 222
    .line 223
    move-result p1

    .line 224
    add-int/lit8 p1, p1, -0x1

    .line 225
    .line 226
    if-ne v2, p1, :cond_4

    .line 227
    .line 228
    const p1, 0x7f140326

    .line 229
    .line 230
    .line 231
    goto :goto_1

    .line 232
    :cond_4
    const p1, 0x7f140325

    .line 233
    .line 234
    .line 235
    :goto_1
    invoke-interface {v1, p1}, Lmrd;->a(I)Lycb;

    .line 236
    .line 237
    .line 238
    :goto_2
    iget p1, v0, Lgnj;->b:I

    .line 239
    .line 240
    iget-object p1, v0, Lgnj;->c:Ljava/lang/String;

    .line 241
    .line 242
    const/4 p1, 0x2

    .line 243
    iput p1, p0, Lgnv;->m:I

    .line 244
    .line 245
    iget-object p1, p2, Lgoa;->b:Lgoc;

    .line 246
    .line 247
    iget p2, p0, Lgnv;->h:I

    .line 248
    .line 249
    iget v0, p0, Lgnv;->k:I

    .line 250
    .line 251
    invoke-virtual {p1, p2, v0}, Lgoc;->c(II)V

    .line 252
    .line 253
    .line 254
    iget p1, p0, Lgnv;->h:I

    .line 255
    .line 256
    add-int/2addr p1, v6

    .line 257
    iput p1, p0, Lgnv;->h:I

    .line 258
    .line 259
    return-void
.end method
