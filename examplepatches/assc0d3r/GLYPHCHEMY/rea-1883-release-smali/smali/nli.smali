.class public final Lnli;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final r:Lxhg;

.field private static final s:Lwyx;


# instance fields
.field public a:Landroid/content/Context;

.field public b:Lnoy;

.field public c:Lmvh;

.field public d:Lmvh;

.field public e:Lmvh;

.field public f:Lwyx;

.field public g:Lwyx;

.field public h:Lpho;

.field public i:Lmsa;

.field public j:I

.field public k:Z

.field public l:Z

.field public final m:Lphe;

.field public final n:Lphm;

.field public final o:Lqpd;

.field public final p:Lngt;

.field public q:Loki;

.field private final t:Landroid/content/Context;

.field private final u:Ljava/lang/String;

.field private final v:Lwqz;

.field private w:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

.field private x:Lnmf;

.field private final y:Lqhw;


# direct methods
.method static constructor <clinit>()V
    .locals 15

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/companionwidget/WidgetEntryPointsProvider"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lnli;->r:Lxhg;

    .line 8
    .line 9
    const v0, 0x7f1404dc

    .line 10
    .line 11
    .line 12
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    const v1, 0x7f1404dd

    .line 17
    .line 18
    .line 19
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    const v2, 0x7f1404c5

    .line 24
    .line 25
    .line 26
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    const v3, 0x7f1404bc

    .line 31
    .line 32
    .line 33
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    const v4, 0x7f1404c4

    .line 38
    .line 39
    .line 40
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 41
    .line 42
    .line 43
    move-result-object v4

    .line 44
    const v5, 0x7f14049b

    .line 45
    .line 46
    .line 47
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 48
    .line 49
    .line 50
    move-result-object v5

    .line 51
    const v6, 0x7f1404bf

    .line 52
    .line 53
    .line 54
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 55
    .line 56
    .line 57
    move-result-object v6

    .line 58
    const v7, 0x7f1404b9

    .line 59
    .line 60
    .line 61
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 62
    .line 63
    .line 64
    move-result-object v7

    .line 65
    const v8, 0x7f1404db

    .line 66
    .line 67
    .line 68
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 69
    .line 70
    .line 71
    move-result-object v8

    .line 72
    const v9, 0x7f1404d9

    .line 73
    .line 74
    .line 75
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 76
    .line 77
    .line 78
    move-result-object v9

    .line 79
    const v10, 0x7f1404a7

    .line 80
    .line 81
    .line 82
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 83
    .line 84
    .line 85
    move-result-object v10

    .line 86
    const v11, 0x7f1404c2

    .line 87
    .line 88
    .line 89
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 90
    .line 91
    .line 92
    move-result-object v11

    .line 93
    const v12, 0x7f1404b3

    .line 94
    .line 95
    .line 96
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 97
    .line 98
    .line 99
    move-result-object v12

    .line 100
    const/4 v13, 0x2

    .line 101
    new-array v13, v13, [Ljava/lang/Integer;

    .line 102
    .line 103
    const/4 v14, 0x0

    .line 104
    aput-object v12, v13, v14

    .line 105
    .line 106
    const v12, 0x7f1404af

    .line 107
    .line 108
    .line 109
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 110
    .line 111
    .line 112
    move-result-object v12

    .line 113
    const/4 v14, 0x1

    .line 114
    aput-object v12, v13, v14

    .line 115
    .line 116
    move-object v12, v13

    .line 117
    invoke-static/range {v0 .. v12}, Lwyx;->B(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)Lwyx;

    .line 118
    .line 119
    .line 120
    move-result-object v0

    .line 121
    sput-object v0, Lnli;->s:Lwyx;

    .line 122
    .line 123
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Lwqz;)V
    .locals 7

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lxed;->a:Lwyx;

    .line 5
    .line 6
    iput-object v0, p0, Lnli;->f:Lwyx;

    .line 7
    .line 8
    iput-object v0, p0, Lnli;->g:Lwyx;

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    iput v0, p0, Lnli;->j:I

    .line 12
    .line 13
    new-instance v1, Lnlf;

    .line 14
    .line 15
    invoke-direct {v1, p0}, Lnlf;-><init>(Lnli;)V

    .line 16
    .line 17
    .line 18
    iput-object v1, p0, Lnli;->m:Lphe;

    .line 19
    .line 20
    new-instance v2, Lnlg;

    .line 21
    .line 22
    invoke-direct {v2, p0}, Lnlg;-><init>(Lnli;)V

    .line 23
    .line 24
    .line 25
    iput-object v2, p0, Lnli;->n:Lphm;

    .line 26
    .line 27
    new-instance v3, Lnbe;

    .line 28
    .line 29
    const/16 v4, 0xa

    .line 30
    .line 31
    invoke-direct {v3, p0, v4}, Lnbe;-><init>(Ljava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    new-instance v4, Lnbe;

    .line 35
    .line 36
    const/16 v5, 0x9

    .line 37
    .line 38
    invoke-direct {v4, p0, v5}, Lnbe;-><init>(Ljava/lang/Object;I)V

    .line 39
    .line 40
    .line 41
    sget-object v5, Lmvj;->a:Lqpc;

    .line 42
    .line 43
    invoke-virtual {v5}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 44
    .line 45
    .line 46
    move-result-object v5

    .line 47
    sget-object v6, Lqpg;->a:Ljava/util/Map;

    .line 48
    .line 49
    new-instance v6, Lqpf;

    .line 50
    .line 51
    invoke-direct {v6, v0, v3, v4, v5}, Lqpf;-><init>(ZLjava/lang/Runnable;Ljava/lang/Runnable;Ljava/lang/Class;)V

    .line 52
    .line 53
    .line 54
    iput-object v6, p0, Lnli;->o:Lqpd;

    .line 55
    .line 56
    new-instance v3, Lnld;

    .line 57
    .line 58
    invoke-direct {v3, p0, v0}, Lnld;-><init>(Ljava/lang/Object;I)V

    .line 59
    .line 60
    .line 61
    iput-object v3, p0, Lnli;->p:Lngt;

    .line 62
    .line 63
    iput-object p1, p0, Lnli;->t:Landroid/content/Context;

    .line 64
    .line 65
    iput-object p2, p0, Lnli;->y:Lqhw;

    .line 66
    .line 67
    iput-object p3, p0, Lnli;->v:Lwqz;

    .line 68
    .line 69
    const p2, 0x7f1404df

    .line 70
    .line 71
    .line 72
    invoke-virtual {p1, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 73
    .line 74
    .line 75
    move-result-object p1

    .line 76
    iput-object p1, p0, Lnli;->u:Ljava/lang/String;

    .line 77
    .line 78
    sget-object p0, Lyav;->a:Lyav;

    .line 79
    .line 80
    invoke-virtual {v6, p0}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 81
    .line 82
    .line 83
    invoke-virtual {v1, p0}, Lphe;->g(Ljava/util/concurrent/Executor;)V

    .line 84
    .line 85
    .line 86
    invoke-virtual {v2, p0}, Lphm;->e(Ljava/util/concurrent/Executor;)V

    .line 87
    .line 88
    .line 89
    return-void
.end method

.method public static a(Lmsa;)I
    .locals 1

    .line 1
    invoke-virtual {p0}, Lmsa;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-eqz p0, :cond_1

    .line 6
    .line 7
    const/4 v0, 0x2

    .line 8
    if-eq p0, v0, :cond_0

    .line 9
    .line 10
    const/4 v0, 0x5

    .line 11
    if-eq p0, v0, :cond_1

    .line 12
    .line 13
    const p0, 0x7f140896

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const p0, 0x7f1416d2

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_1
    const p0, 0x7f140dd5

    .line 22
    .line 23
    .line 24
    :goto_0
    return p0
.end method

.method private static j(Lmsa;Z)I
    .locals 2

    .line 1
    sget-boolean v0, Lmqs;->a:Z

    .line 2
    .line 3
    if-eqz v0, :cond_5

    .line 4
    .line 5
    const/4 v0, 0x5

    .line 6
    const/4 v1, 0x2

    .line 7
    if-eqz p1, :cond_2

    .line 8
    .line 9
    invoke-virtual {p0}, Lmsa;->ordinal()I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-eqz p0, :cond_1

    .line 14
    .line 15
    if-eq p0, v1, :cond_0

    .line 16
    .line 17
    if-eq p0, v0, :cond_1

    .line 18
    .line 19
    const p0, 0x7f14085d

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const p0, 0x7f14085f

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_1
    const p0, 0x7f14085e

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_2
    invoke-virtual {p0}, Lmsa;->ordinal()I

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    if-eqz p0, :cond_4

    .line 36
    .line 37
    if-eq p0, v1, :cond_3

    .line 38
    .line 39
    if-eq p0, v0, :cond_4

    .line 40
    .line 41
    const p0, 0x7f1401b5

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_3
    const p0, 0x7f1401b7

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_4
    const p0, 0x7f1401b6

    .line 50
    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_5
    invoke-static {p0}, Lnli;->a(Lmsa;)I

    .line 54
    .line 55
    .line 56
    move-result p0

    .line 57
    :goto_0
    return p0
.end method

.method private final k(Ljava/lang/String;Lmsa;Z)Lmuy;
    .locals 1

    .line 1
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0, p1}, Lmuy;->l(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const p1, 0x7f080499

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0, p1}, Lmuy;->i(I)V

    .line 12
    .line 13
    .line 14
    invoke-static {p2, p3}, Lnli;->j(Lmsa;Z)I

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    invoke-virtual {v0, p1}, Lmuy;->h(I)V

    .line 19
    .line 20
    .line 21
    const-string p1, "default"

    .line 22
    .line 23
    sget-object p2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 24
    .line 25
    invoke-virtual {v0, p1, p2}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    new-instance p1, Lhuq;

    .line 29
    .line 30
    const/4 p2, 0x5

    .line 31
    invoke-direct {p1, p0, p2}, Lhuq;-><init>(Ljava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    iput-object p1, v0, Lmuy;->i:Lmvc;

    .line 35
    .line 36
    new-instance p1, Lhur;

    .line 37
    .line 38
    const/4 p2, 0x3

    .line 39
    invoke-direct {p1, p0, p2}, Lhur;-><init>(Ljava/lang/Object;I)V

    .line 40
    .line 41
    .line 42
    iput-object p1, v0, Lmuy;->j:Lmuz;

    .line 43
    .line 44
    return-object v0
.end method

.method private final l(Ljava/lang/String;Lpho;Lmsa;Z)Lmuy;
    .locals 1

    .line 1
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0, p1}, Lmuy;->l(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const/4 p1, 0x0

    .line 9
    invoke-virtual {v0, p1}, Lmuy;->i(I)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v0, p1}, Lmuy;->j(I)V

    .line 13
    .line 14
    .line 15
    invoke-interface {p2}, Lpho;->p()Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    iput-object p1, v0, Lmuy;->d:Ljava/lang/String;

    .line 20
    .line 21
    invoke-static {p3, p4}, Lnli;->j(Lmsa;Z)I

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    invoke-virtual {v0, p1}, Lmuy;->h(I)V

    .line 26
    .line 27
    .line 28
    const p1, 0x7f0e06f7

    .line 29
    .line 30
    .line 31
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    const-string p2, "layout"

    .line 36
    .line 37
    invoke-virtual {v0, p2, p1}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    const-string p1, "default"

    .line 41
    .line 42
    sget-object p2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 43
    .line 44
    invoke-virtual {v0, p1, p2}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    new-instance p1, Lhuq;

    .line 48
    .line 49
    const/4 p2, 0x4

    .line 50
    invoke-direct {p1, p0, p2}, Lhuq;-><init>(Ljava/lang/Object;I)V

    .line 51
    .line 52
    .line 53
    iput-object p1, v0, Lmuy;->i:Lmvc;

    .line 54
    .line 55
    new-instance p1, Lhur;

    .line 56
    .line 57
    const/4 p2, 0x2

    .line 58
    invoke-direct {p1, p0, p2}, Lhur;-><init>(Ljava/lang/Object;I)V

    .line 59
    .line 60
    .line 61
    iput-object p1, v0, Lmuy;->j:Lmuz;

    .line 62
    .line 63
    return-object v0
.end method

.method private final m()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lnli;->b:Lnoy;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lnoy;->e()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method


# virtual methods
.method public final b()V
    .locals 0

    .line 1
    iget-object p0, p0, Lnli;->b:Lnoy;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lnoy;->b()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final c()V
    .locals 3

    .line 1
    iget-object p0, p0, Lnli;->b:Lnoy;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lnoy;->c:Landroid/view/View;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lnoy;->a:Lqxf;

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    const/4 v2, 0x1

    .line 13
    invoke-interface {p0, v0, v1, v2}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final d()V
    .locals 1

    .line 1
    iget-object v0, p0, Lnli;->x:Lnmf;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lnmf;->a()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lnli;->x:Lnmf;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final e()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lnli;->w:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 3
    .line 4
    invoke-virtual {p0}, Lnli;->d()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final f(Landroid/view/View;)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object v2, v1

    .line 6
    check-cast v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 7
    .line 8
    iput-object v2, v0, Lnli;->w:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 9
    .line 10
    iget-boolean v2, v0, Lnli;->l:Z

    .line 11
    .line 12
    if-eqz v2, :cond_9

    .line 13
    .line 14
    iget-object v2, v0, Lnli;->i:Lmsa;

    .line 15
    .line 16
    sget-object v3, Lmsa;->b:Lmsa;

    .line 17
    .line 18
    if-ne v2, v3, :cond_9

    .line 19
    .line 20
    iget-object v2, v0, Lnli;->t:Landroid/content/Context;

    .line 21
    .line 22
    const v4, 0x7f1404de

    .line 23
    .line 24
    .line 25
    invoke-virtual {v2, v4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v4

    .line 29
    iget-object v5, v0, Lnli;->f:Lwyx;

    .line 30
    .line 31
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 32
    .line 33
    .line 34
    move-result v6

    .line 35
    const/4 v7, 0x0

    .line 36
    const/4 v8, 0x0

    .line 37
    move v9, v7

    .line 38
    :goto_0
    const/4 v10, 0x1

    .line 39
    if-ge v9, v6, :cond_1

    .line 40
    .line 41
    invoke-interface {v5, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v11

    .line 45
    check-cast v11, Lmvd;

    .line 46
    .line 47
    iget-object v12, v11, Lmvd;->b:Ljava/lang/String;

    .line 48
    .line 49
    invoke-virtual {v12, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 50
    .line 51
    .line 52
    move-result v12

    .line 53
    if-ne v10, v12, :cond_0

    .line 54
    .line 55
    move-object v8, v11

    .line 56
    :cond_0
    add-int/lit8 v9, v9, 0x1

    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_1
    if-eqz v8, :cond_9

    .line 60
    .line 61
    sget-object v4, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 62
    .line 63
    const-string v5, "is_switch_to_vertical"

    .line 64
    .line 65
    invoke-virtual {v8, v5}, Lmvd;->g(Ljava/lang/String;)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v5

    .line 69
    invoke-virtual {v4, v5}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z

    .line 70
    .line 71
    .line 72
    move-result v4

    .line 73
    sget-object v5, Lnmf;->a:Lj$/time/Duration;

    .line 74
    .line 75
    invoke-static {}, Lmtq;->t()Z

    .line 76
    .line 77
    .line 78
    move-result v5

    .line 79
    if-eqz v5, :cond_9

    .line 80
    .line 81
    invoke-static {v2}, Lnoe;->e(Landroid/content/Context;)Z

    .line 82
    .line 83
    .line 84
    move-result v5

    .line 85
    if-eqz v5, :cond_9

    .line 86
    .line 87
    const-wide/16 v5, 0x2

    .line 88
    .line 89
    const v8, 0x7f1408f1

    .line 90
    .line 91
    .line 92
    const-wide/16 v11, 0x0

    .line 93
    .line 94
    if-eqz v4, :cond_5

    .line 95
    .line 96
    invoke-static {}, Lpjh;->bh()Z

    .line 97
    .line 98
    .line 99
    move-result v9

    .line 100
    if-nez v9, :cond_9

    .line 101
    .line 102
    invoke-static {v2}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 103
    .line 104
    .line 105
    move-result-object v9

    .line 106
    invoke-virtual {v9, v8, v7}, Lcgm;->x(IZ)Z

    .line 107
    .line 108
    .line 109
    move-result v8

    .line 110
    if-nez v8, :cond_7

    .line 111
    .line 112
    invoke-static {v3}, Lpjh;->af(Lmsa;)Ljava/lang/String;

    .line 113
    .line 114
    .line 115
    move-result-object v3

    .line 116
    invoke-virtual {v9, v3}, Lqzm;->al(Ljava/lang/String;)Z

    .line 117
    .line 118
    .line 119
    move-result v3

    .line 120
    if-nez v3, :cond_9

    .line 121
    .line 122
    const-string v3, "vertical_tooltip_shown_times"

    .line 123
    .line 124
    invoke-virtual {v9, v3, v7}, Lcgm;->b(Ljava/lang/String;I)I

    .line 125
    .line 126
    .line 127
    move-result v3

    .line 128
    int-to-long v8, v3

    .line 129
    cmp-long v5, v8, v5

    .line 130
    .line 131
    if-gez v5, :cond_9

    .line 132
    .line 133
    invoke-static {v2}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 134
    .line 135
    .line 136
    move-result-object v5

    .line 137
    const-string v6, "widget_view_showing_duration_since_candidate_selected"

    .line 138
    .line 139
    invoke-virtual {v5, v6, v11, v12}, Lcgm;->c(Ljava/lang/String;J)J

    .line 140
    .line 141
    .line 142
    move-result-wide v5

    .line 143
    invoke-static {v5, v6}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 144
    .line 145
    .line 146
    move-result-object v5

    .line 147
    const-wide/16 v13, 0x5

    .line 148
    .line 149
    if-nez v3, :cond_2

    .line 150
    .line 151
    invoke-static {v2}, Lnok;->a(Landroid/content/Context;)Lj$/time/Duration;

    .line 152
    .line 153
    .line 154
    move-result-object v3

    .line 155
    invoke-virtual {v3, v5}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 156
    .line 157
    .line 158
    move-result v3

    .line 159
    if-gtz v3, :cond_4

    .line 160
    .line 161
    invoke-static {v13, v14}, Lj$/time/Duration;->ofMinutes(J)Lj$/time/Duration;

    .line 162
    .line 163
    .line 164
    move-result-object v3

    .line 165
    invoke-virtual {v5, v3}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 166
    .line 167
    .line 168
    move-result v3

    .line 169
    if-ltz v3, :cond_9

    .line 170
    .line 171
    goto/16 :goto_1

    .line 172
    .line 173
    :cond_2
    if-lez v3, :cond_4

    .line 174
    .line 175
    invoke-static {v2}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 176
    .line 177
    .line 178
    move-result-object v3

    .line 179
    const-string v6, "vertical_tooltip_shown_timestamp"

    .line 180
    .line 181
    invoke-virtual {v3, v6, v11, v12}, Lcgm;->c(Ljava/lang/String;J)J

    .line 182
    .line 183
    .line 184
    move-result-wide v15

    .line 185
    invoke-static/range {v15 .. v16}, Lj$/time/Instant;->ofEpochSecond(J)Lj$/time/Instant;

    .line 186
    .line 187
    .line 188
    move-result-object v3

    .line 189
    invoke-static {v2}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 190
    .line 191
    .line 192
    move-result-object v6

    .line 193
    const-string v15, "widget_candidate_selected_timestamp"

    .line 194
    .line 195
    invoke-virtual {v6, v15, v11, v12}, Lcgm;->c(Ljava/lang/String;J)J

    .line 196
    .line 197
    .line 198
    move-result-wide v11

    .line 199
    invoke-static {v11, v12}, Lj$/time/Instant;->ofEpochSecond(J)Lj$/time/Instant;

    .line 200
    .line 201
    .line 202
    move-result-object v6

    .line 203
    invoke-virtual {v3, v6}, Lj$/time/Instant;->isBefore(Lj$/time/Instant;)Z

    .line 204
    .line 205
    .line 206
    move-result v3

    .line 207
    if-eqz v3, :cond_3

    .line 208
    .line 209
    sget-object v3, Lmsb;->b:Lomh;

    .line 210
    .line 211
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 212
    .line 213
    .line 214
    move-result-object v3

    .line 215
    check-cast v3, Ljava/lang/Long;

    .line 216
    .line 217
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    .line 218
    .line 219
    .line 220
    move-result-wide v8

    .line 221
    invoke-static {v8, v9}, Lj$/time/Duration;->ofMinutes(J)Lj$/time/Duration;

    .line 222
    .line 223
    .line 224
    move-result-object v3

    .line 225
    invoke-virtual {v5, v3}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 226
    .line 227
    .line 228
    move-result v3

    .line 229
    if-ltz v3, :cond_9

    .line 230
    .line 231
    goto/16 :goto_1

    .line 232
    .line 233
    :cond_3
    sget-object v3, Lmsb;->b:Lomh;

    .line 234
    .line 235
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 236
    .line 237
    .line 238
    move-result-object v3

    .line 239
    check-cast v3, Ljava/lang/Long;

    .line 240
    .line 241
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    .line 242
    .line 243
    .line 244
    move-result-wide v11

    .line 245
    mul-long/2addr v11, v8

    .line 246
    add-long/2addr v11, v13

    .line 247
    invoke-static {v11, v12}, Lj$/time/Duration;->ofMinutes(J)Lj$/time/Duration;

    .line 248
    .line 249
    .line 250
    move-result-object v3

    .line 251
    invoke-virtual {v5, v3}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 252
    .line 253
    .line 254
    move-result v3

    .line 255
    if-ltz v3, :cond_9

    .line 256
    .line 257
    goto :goto_1

    .line 258
    :cond_4
    sget-object v3, Lmsb;->b:Lomh;

    .line 259
    .line 260
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 261
    .line 262
    .line 263
    move-result-object v3

    .line 264
    check-cast v3, Ljava/lang/Long;

    .line 265
    .line 266
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    .line 267
    .line 268
    .line 269
    move-result-wide v8

    .line 270
    invoke-static {v8, v9}, Lj$/time/Duration;->ofMinutes(J)Lj$/time/Duration;

    .line 271
    .line 272
    .line 273
    move-result-object v3

    .line 274
    invoke-virtual {v5, v3}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 275
    .line 276
    .line 277
    move-result v3

    .line 278
    if-ltz v3, :cond_9

    .line 279
    .line 280
    goto :goto_1

    .line 281
    :cond_5
    invoke-static {}, Lpjh;->bh()Z

    .line 282
    .line 283
    .line 284
    move-result v9

    .line 285
    if-eqz v9, :cond_9

    .line 286
    .line 287
    invoke-static {}, Lpmj;->a()Landroid/view/inputmethod/EditorInfo;

    .line 288
    .line 289
    .line 290
    move-result-object v9

    .line 291
    invoke-static {v9}, Lodi;->J(Landroid/view/inputmethod/EditorInfo;)Z

    .line 292
    .line 293
    .line 294
    move-result v9

    .line 295
    if-eqz v9, :cond_9

    .line 296
    .line 297
    invoke-static {v2}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 298
    .line 299
    .line 300
    move-result-object v9

    .line 301
    invoke-virtual {v9, v8, v7}, Lcgm;->x(IZ)Z

    .line 302
    .line 303
    .line 304
    move-result v8

    .line 305
    if-nez v8, :cond_7

    .line 306
    .line 307
    invoke-static {v3}, Lpjh;->af(Lmsa;)Ljava/lang/String;

    .line 308
    .line 309
    .line 310
    move-result-object v3

    .line 311
    invoke-virtual {v9, v3}, Lqzm;->al(Ljava/lang/String;)Z

    .line 312
    .line 313
    .line 314
    move-result v3

    .line 315
    if-nez v3, :cond_9

    .line 316
    .line 317
    const-string v3, "horizontal_tooltip_shown_times"

    .line 318
    .line 319
    invoke-virtual {v9, v3, v7}, Lcgm;->b(Ljava/lang/String;I)I

    .line 320
    .line 321
    .line 322
    move-result v3

    .line 323
    int-to-long v8, v3

    .line 324
    cmp-long v5, v8, v5

    .line 325
    .line 326
    if-gez v5, :cond_9

    .line 327
    .line 328
    invoke-static {v2}, Lnok;->a(Landroid/content/Context;)Lj$/time/Duration;

    .line 329
    .line 330
    .line 331
    move-result-object v5

    .line 332
    if-nez v3, :cond_6

    .line 333
    .line 334
    sget-object v3, Lnmf;->a:Lj$/time/Duration;

    .line 335
    .line 336
    invoke-virtual {v5, v3}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 337
    .line 338
    .line 339
    move-result v3

    .line 340
    if-ltz v3, :cond_9

    .line 341
    .line 342
    goto :goto_1

    .line 343
    :cond_6
    invoke-static {v2}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 344
    .line 345
    .line 346
    move-result-object v3

    .line 347
    const-string v6, "toolbar_shown_duration_on_horizontal_tooltip_shown"

    .line 348
    .line 349
    invoke-virtual {v3, v6, v11, v12}, Lcgm;->c(Ljava/lang/String;J)J

    .line 350
    .line 351
    .line 352
    move-result-wide v8

    .line 353
    sget-wide v11, Lnmf;->b:J

    .line 354
    .line 355
    add-long/2addr v8, v11

    .line 356
    invoke-static {v8, v9}, Lj$/time/Duration;->ofMinutes(J)Lj$/time/Duration;

    .line 357
    .line 358
    .line 359
    move-result-object v3

    .line 360
    invoke-virtual {v5, v3}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 361
    .line 362
    .line 363
    move-result v3

    .line 364
    if-ltz v3, :cond_9

    .line 365
    .line 366
    :cond_7
    :goto_1
    iget-object v3, v0, Lnli;->y:Lqhw;

    .line 367
    .line 368
    new-instance v5, Lnmf;

    .line 369
    .line 370
    new-instance v6, Ljng;

    .line 371
    .line 372
    const/16 v8, 0xd

    .line 373
    .line 374
    invoke-direct {v6, v0, v8}, Ljng;-><init>(Ljava/lang/Object;I)V

    .line 375
    .line 376
    .line 377
    invoke-direct {v5, v2, v3, v6, v4}, Lnmf;-><init>(Landroid/content/Context;Lqhw;Ljava/util/function/Supplier;Z)V

    .line 378
    .line 379
    .line 380
    iput-object v5, v0, Lnli;->x:Lnmf;

    .line 381
    .line 382
    iput-boolean v10, v5, Lnmf;->g:Z

    .line 383
    .line 384
    iput-boolean v7, v5, Lnmf;->h:Z

    .line 385
    .line 386
    invoke-static {}, Lnod;->a()Lnob;

    .line 387
    .line 388
    .line 389
    move-result-object v0

    .line 390
    const-string v2, "orientation_change_tooltip"

    .line 391
    .line 392
    iput-object v2, v0, Lnob;->a:Ljava/lang/String;

    .line 393
    .line 394
    invoke-virtual {v0, v10}, Lnob;->f(Z)V

    .line 395
    .line 396
    .line 397
    invoke-virtual {v0, v1}, Lnob;->b(Landroid/view/View;)V

    .line 398
    .line 399
    .line 400
    const v2, 0x7f0804f5

    .line 401
    .line 402
    .line 403
    invoke-virtual {v0, v2}, Lnob;->k(I)V

    .line 404
    .line 405
    .line 406
    iget-boolean v2, v5, Lnmf;->d:Z

    .line 407
    .line 408
    if-eq v10, v2, :cond_8

    .line 409
    .line 410
    const v2, 0x7f140889

    .line 411
    .line 412
    .line 413
    goto :goto_2

    .line 414
    :cond_8
    const v2, 0x7f140895

    .line 415
    .line 416
    .line 417
    :goto_2
    invoke-virtual {v0, v2}, Lnob;->l(I)V

    .line 418
    .line 419
    .line 420
    sget-object v2, Lnoe;->a:Lj$/time/Duration;

    .line 421
    .line 422
    invoke-virtual {v0, v2}, Lnob;->d(Lj$/time/Duration;)V

    .line 423
    .line 424
    .line 425
    new-instance v2, Lnle;

    .line 426
    .line 427
    const/4 v3, 0x5

    .line 428
    invoke-direct {v2, v5, v1, v3}, Lnle;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 429
    .line 430
    .line 431
    iput-object v2, v0, Lnob;->e:Ljava/lang/Runnable;

    .line 432
    .line 433
    new-instance v1, Lnme;

    .line 434
    .line 435
    invoke-direct {v1, v5, v7}, Lnme;-><init>(Ljava/lang/Object;I)V

    .line 436
    .line 437
    .line 438
    iput-object v1, v0, Lnob;->f:Ljava/lang/Runnable;

    .line 439
    .line 440
    sget-object v1, Lnoe;->b:Lj$/time/Duration;

    .line 441
    .line 442
    iput-object v1, v0, Lnob;->d:Lj$/time/Duration;

    .line 443
    .line 444
    invoke-virtual {v0, v10}, Lnob;->c(Z)V

    .line 445
    .line 446
    .line 447
    invoke-virtual {v0}, Lnob;->a()Lnod;

    .line 448
    .line 449
    .line 450
    move-result-object v0

    .line 451
    iput-object v0, v5, Lnmf;->f:Lnod;

    .line 452
    .line 453
    iget-object v0, v5, Lnmf;->f:Lnod;

    .line 454
    .line 455
    invoke-static {v0}, Lnny;->a(Lnod;)V

    .line 456
    .line 457
    .line 458
    :cond_9
    return-void
.end method

.method public final g(Ljava/util/List;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lnli;->f:Lwyx;

    .line 2
    .line 3
    invoke-interface {p1, v0}, Ljava/util/List;->equals(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lnli;->c()V

    .line 10
    .line 11
    .line 12
    invoke-static {p1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    iput-object p1, p0, Lnli;->f:Lwyx;

    .line 17
    .line 18
    invoke-virtual {p0}, Lnli;->i()V

    .line 19
    .line 20
    .line 21
    :cond_0
    return-void
.end method

.method public final h(Lmsa;)V
    .locals 19

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    invoke-virtual {v1}, Lnli;->c()V

    .line 4
    .line 5
    .line 6
    iget-object v2, v1, Lnli;->w:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 7
    .line 8
    const/4 v7, 0x0

    .line 9
    const/4 v8, 0x1

    .line 10
    if-eqz v2, :cond_17

    .line 11
    .line 12
    iget-object v0, v1, Lnli;->f:Lwyx;

    .line 13
    .line 14
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    iget-object v0, v1, Lnli;->g:Lwyx;

    .line 21
    .line 22
    invoke-virtual {v0}, Lwyx;->size()I

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-le v0, v8, :cond_17

    .line 27
    .line 28
    :cond_0
    new-instance v3, Lnlh;

    .line 29
    .line 30
    invoke-direct {v3, v1}, Lnlh;-><init>(Lnli;)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {v2, v3}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->i(Ltqh;)V

    .line 34
    .line 35
    .line 36
    iget-object v4, v1, Lnli;->q:Loki;

    .line 37
    .line 38
    if-eqz v4, :cond_19

    .line 39
    .line 40
    invoke-static {}, Lskm;->h()Z

    .line 41
    .line 42
    .line 43
    move-result v9

    .line 44
    new-instance v10, Lnoy;

    .line 45
    .line 46
    invoke-virtual {v4}, Loki;->E()Lqxf;

    .line 47
    .line 48
    .line 49
    move-result-object v11

    .line 50
    new-instance v0, Llwd;

    .line 51
    .line 52
    const/4 v6, 0x4

    .line 53
    move-object/from16 v5, p1

    .line 54
    .line 55
    invoke-direct/range {v0 .. v6}, Llwd;-><init>(Lnli;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Ltqh;Loki;Lmsa;I)V

    .line 56
    .line 57
    .line 58
    if-eqz v9, :cond_1

    .line 59
    .line 60
    iget-object v3, v1, Lnli;->t:Landroid/content/Context;

    .line 61
    .line 62
    const v5, 0x7f020060

    .line 63
    .line 64
    .line 65
    invoke-static {v3, v5}, Landroid/animation/AnimatorInflater;->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;

    .line 66
    .line 67
    .line 68
    move-result-object v3

    .line 69
    iget-object v5, v1, Lnli;->t:Landroid/content/Context;

    .line 70
    .line 71
    const v6, 0x7f02005f

    .line 72
    .line 73
    .line 74
    invoke-static {v5, v6}, Landroid/animation/AnimatorInflater;->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;

    .line 75
    .line 76
    .line 77
    move-result-object v5

    .line 78
    move-object v14, v3

    .line 79
    move-object v15, v5

    .line 80
    goto :goto_0

    .line 81
    :cond_1
    const/4 v3, 0x0

    .line 82
    move-object v14, v3

    .line 83
    move-object v15, v14

    .line 84
    :goto_0
    const/4 v12, 0x1

    .line 85
    move-object v13, v0

    .line 86
    invoke-direct/range {v10 .. v15}, Lnoy;-><init>(Lqxf;ZLjava/lang/Runnable;Landroid/animation/Animator;Landroid/animation/Animator;)V

    .line 87
    .line 88
    .line 89
    move-object v0, v10

    .line 90
    iget-object v3, v1, Lnli;->p:Lngt;

    .line 91
    .line 92
    invoke-virtual {v4, v3}, Loki;->eh(Lngt;)V

    .line 93
    .line 94
    .line 95
    iput-object v0, v1, Lnli;->b:Lnoy;

    .line 96
    .line 97
    invoke-static {}, Lrjk;->a()Z

    .line 98
    .line 99
    .line 100
    move-result v3

    .line 101
    if-nez v3, :cond_2

    .line 102
    .line 103
    sget-object v3, Lxej;->a:Lxej;

    .line 104
    .line 105
    goto :goto_2

    .line 106
    :cond_2
    new-instance v3, Lxad;

    .line 107
    .line 108
    invoke-direct {v3}, Lxad;-><init>()V

    .line 109
    .line 110
    .line 111
    iget-object v5, v1, Lnli;->f:Lwyx;

    .line 112
    .line 113
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 114
    .line 115
    .line 116
    move-result v6

    .line 117
    move v9, v7

    .line 118
    :goto_1
    if-ge v9, v6, :cond_4

    .line 119
    .line 120
    invoke-interface {v5, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object v10

    .line 124
    check-cast v10, Lmvd;

    .line 125
    .line 126
    iget-object v11, v1, Lnli;->v:Lwqz;

    .line 127
    .line 128
    sget-object v12, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 129
    .line 130
    invoke-interface {v11, v10}, Lwqz;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object v11

    .line 134
    invoke-virtual {v12, v11}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z

    .line 135
    .line 136
    .line 137
    move-result v11

    .line 138
    if-eqz v11, :cond_3

    .line 139
    .line 140
    iget-object v10, v10, Lmvd;->b:Ljava/lang/String;

    .line 141
    .line 142
    invoke-virtual {v3, v10}, Lxad;->h(Ljava/lang/Object;)V

    .line 143
    .line 144
    .line 145
    :cond_3
    add-int/lit8 v9, v9, 0x1

    .line 146
    .line 147
    goto :goto_1

    .line 148
    :cond_4
    invoke-virtual {v3}, Lxad;->g()Lxaf;

    .line 149
    .line 150
    .line 151
    move-result-object v3

    .line 152
    :goto_2
    move-object v13, v3

    .line 153
    invoke-virtual {v0}, Lnoy;->a()Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetPopupMenuContentWrapper;

    .line 154
    .line 155
    .line 156
    move-result-object v3

    .line 157
    invoke-virtual {v13}, Lxaf;->isEmpty()Z

    .line 158
    .line 159
    .line 160
    move-result v5

    .line 161
    iget-object v6, v1, Lnli;->a:Landroid/content/Context;

    .line 162
    .line 163
    if-nez v6, :cond_5

    .line 164
    .line 165
    iget-object v6, v1, Lnli;->t:Landroid/content/Context;

    .line 166
    .line 167
    :cond_5
    if-eq v8, v5, :cond_6

    .line 168
    .line 169
    const v5, 0x7f0e0828

    .line 170
    .line 171
    .line 172
    goto :goto_3

    .line 173
    :cond_6
    const v5, 0x7f0e0827

    .line 174
    .line 175
    .line 176
    :goto_3
    invoke-static {v6}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 177
    .line 178
    .line 179
    move-result-object v6

    .line 180
    invoke-virtual {v6, v5, v3, v7}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 181
    .line 182
    .line 183
    move-result-object v3

    .line 184
    check-cast v3, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetPopupMenuRecyclerView;

    .line 185
    .line 186
    new-instance v5, Landroid/support/v7/widget/LinearLayoutManager;

    .line 187
    .line 188
    invoke-direct {v5, v8}, Landroid/support/v7/widget/LinearLayoutManager;-><init>(I)V

    .line 189
    .line 190
    .line 191
    invoke-virtual {v3, v5}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 192
    .line 193
    .line 194
    iget-object v10, v1, Lnli;->y:Lqhw;

    .line 195
    .line 196
    new-instance v9, Lnlc;

    .line 197
    .line 198
    new-instance v5, Lxad;

    .line 199
    .line 200
    invoke-direct {v5}, Lxad;-><init>()V

    .line 201
    .line 202
    .line 203
    sget-object v6, Lnli;->s:Lwyx;

    .line 204
    .line 205
    move-object v11, v6

    .line 206
    check-cast v11, Lxed;

    .line 207
    .line 208
    iget v11, v11, Lxed;->d:I

    .line 209
    .line 210
    move v12, v7

    .line 211
    :goto_4
    if-ge v12, v11, :cond_9

    .line 212
    .line 213
    invoke-interface {v6, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 214
    .line 215
    .line 216
    move-result-object v14

    .line 217
    check-cast v14, Ljava/lang/Integer;

    .line 218
    .line 219
    invoke-virtual {v14}, Ljava/lang/Integer;->intValue()I

    .line 220
    .line 221
    .line 222
    move-result v14

    .line 223
    iget-object v15, v1, Lnli;->t:Landroid/content/Context;

    .line 224
    .line 225
    invoke-virtual {v15, v14}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 226
    .line 227
    .line 228
    move-result-object v14

    .line 229
    iget-object v15, v1, Lnli;->f:Lwyx;

    .line 230
    .line 231
    invoke-interface {v15}, Ljava/util/List;->size()I

    .line 232
    .line 233
    .line 234
    move-result v7

    .line 235
    const/4 v8, 0x0

    .line 236
    :goto_5
    if-ge v8, v7, :cond_8

    .line 237
    .line 238
    invoke-interface {v15, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 239
    .line 240
    .line 241
    move-result-object v16

    .line 242
    move-object/from16 v18, v4

    .line 243
    .line 244
    move-object/from16 v4, v16

    .line 245
    .line 246
    check-cast v4, Lmvd;

    .line 247
    .line 248
    move-object/from16 v16, v6

    .line 249
    .line 250
    iget-object v6, v4, Lmvd;->b:Ljava/lang/String;

    .line 251
    .line 252
    invoke-virtual {v6, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 253
    .line 254
    .line 255
    move-result v6

    .line 256
    add-int/lit8 v8, v8, 0x1

    .line 257
    .line 258
    if-eqz v6, :cond_7

    .line 259
    .line 260
    invoke-virtual {v5, v4}, Lxad;->h(Ljava/lang/Object;)V

    .line 261
    .line 262
    .line 263
    goto :goto_6

    .line 264
    :cond_7
    move-object/from16 v6, v16

    .line 265
    .line 266
    move-object/from16 v4, v18

    .line 267
    .line 268
    goto :goto_5

    .line 269
    :cond_8
    move-object/from16 v18, v4

    .line 270
    .line 271
    move-object/from16 v16, v6

    .line 272
    .line 273
    :goto_6
    add-int/lit8 v12, v12, 0x1

    .line 274
    .line 275
    move-object/from16 v6, v16

    .line 276
    .line 277
    move-object/from16 v4, v18

    .line 278
    .line 279
    goto :goto_4

    .line 280
    :cond_9
    move-object/from16 v18, v4

    .line 281
    .line 282
    iget-object v4, v1, Lnli;->f:Lwyx;

    .line 283
    .line 284
    invoke-virtual {v5, v4}, Lxad;->j(Ljava/lang/Iterable;)V

    .line 285
    .line 286
    .line 287
    invoke-virtual {v5}, Lxad;->g()Lxaf;

    .line 288
    .line 289
    .line 290
    move-result-object v4

    .line 291
    invoke-virtual {v4}, Lwyn;->g()Lwyx;

    .line 292
    .line 293
    .line 294
    move-result-object v12

    .line 295
    iget-object v4, v1, Lnli;->g:Lwyx;

    .line 296
    .line 297
    invoke-virtual {v4}, Lwyx;->size()I

    .line 298
    .line 299
    .line 300
    move-result v4

    .line 301
    const/4 v5, 0x1

    .line 302
    if-le v4, v5, :cond_a

    .line 303
    .line 304
    iget-object v4, v1, Lnli;->g:Lwyx;

    .line 305
    .line 306
    goto :goto_7

    .line 307
    :cond_a
    sget-object v4, Lxed;->a:Lwyx;

    .line 308
    .line 309
    :goto_7
    move-object v14, v4

    .line 310
    iget-object v15, v1, Lnli;->h:Lpho;

    .line 311
    .line 312
    new-instance v4, Lmvu;

    .line 313
    .line 314
    const/16 v5, 0x9

    .line 315
    .line 316
    invoke-direct {v4, v1, v5}, Lmvu;-><init>(Ljava/lang/Object;I)V

    .line 317
    .line 318
    .line 319
    move-object/from16 v16, v4

    .line 320
    .line 321
    move-object/from16 v11, v18

    .line 322
    .line 323
    invoke-direct/range {v9 .. v16}, Lnlc;-><init>(Lqhw;Loki;Lwyx;Lxaf;Lwyx;Lpho;Ljava/lang/Runnable;)V

    .line 324
    .line 325
    .line 326
    move-object v4, v11

    .line 327
    invoke-virtual {v3, v9}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 328
    .line 329
    .line 330
    iget-object v5, v1, Lnli;->x:Lnmf;

    .line 331
    .line 332
    if-eqz v5, :cond_b

    .line 333
    .line 334
    iget-boolean v5, v5, Lnmf;->h:Z

    .line 335
    .line 336
    if-eqz v5, :cond_b

    .line 337
    .line 338
    const/4 v5, 0x1

    .line 339
    goto :goto_8

    .line 340
    :cond_b
    const/4 v5, 0x0

    .line 341
    :goto_8
    const/4 v6, 0x0

    .line 342
    const/4 v7, 0x1

    .line 343
    invoke-virtual {v0, v2, v3, v7, v6}, Lnoy;->d(Landroid/view/View;Landroid/view/View;ZZ)V

    .line 344
    .line 345
    .line 346
    iget-object v0, v0, Lnoy;->d:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetPopupMenuContentWrapper;

    .line 347
    .line 348
    const/4 v2, 0x2

    .line 349
    if-eqz v0, :cond_d

    .line 350
    .line 351
    iget v0, v0, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetPopupMenuContentWrapper;->e:I

    .line 352
    .line 353
    if-ne v0, v2, :cond_d

    .line 354
    .line 355
    iget-boolean v0, v9, Lnlc;->e:Z

    .line 356
    .line 357
    if-eq v0, v7, :cond_c

    .line 358
    .line 359
    iput-boolean v7, v9, Lnlc;->e:Z

    .line 360
    .line 361
    invoke-virtual {v9}, Lnlc;->gJ()I

    .line 362
    .line 363
    .line 364
    move-result v0

    .line 365
    invoke-virtual {v9, v6, v0}, Ljx;->gT(II)V

    .line 366
    .line 367
    .line 368
    :cond_c
    invoke-virtual {v3, v9}, Landroid/support/v7/widget/RecyclerView;->aB(Ljx;)V

    .line 369
    .line 370
    .line 371
    :cond_d
    invoke-direct {v1}, Lnli;->m()Z

    .line 372
    .line 373
    .line 374
    move-result v0

    .line 375
    iget-object v6, v1, Lnli;->e:Lmvh;

    .line 376
    .line 377
    const/4 v7, 0x3

    .line 378
    if-eqz v6, :cond_f

    .line 379
    .line 380
    if-eqz v0, :cond_e

    .line 381
    .line 382
    move v8, v7

    .line 383
    goto :goto_9

    .line 384
    :cond_e
    move v8, v2

    .line 385
    :goto_9
    invoke-virtual {v6, v8}, Lmvh;->b(I)V

    .line 386
    .line 387
    .line 388
    :cond_f
    if-eqz v0, :cond_19

    .line 389
    .line 390
    if-eqz v5, :cond_14

    .line 391
    .line 392
    iget-object v0, v1, Lnli;->t:Landroid/content/Context;

    .line 393
    .line 394
    const v1, 0x7f1404de

    .line 395
    .line 396
    .line 397
    invoke-virtual {v0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 398
    .line 399
    .line 400
    move-result-object v0

    .line 401
    const/4 v6, 0x0

    .line 402
    :goto_a
    iget-object v1, v9, Lnlc;->a:Lwyx;

    .line 403
    .line 404
    invoke-virtual {v1}, Lwyx;->size()I

    .line 405
    .line 406
    .line 407
    move-result v5

    .line 408
    const/4 v8, -0x1

    .line 409
    if-ge v6, v5, :cond_10

    .line 410
    .line 411
    invoke-virtual {v1, v6}, Lwyx;->get(I)Ljava/lang/Object;

    .line 412
    .line 413
    .line 414
    move-result-object v1

    .line 415
    check-cast v1, Lmvd;

    .line 416
    .line 417
    iget-object v1, v1, Lmvd;->b:Ljava/lang/String;

    .line 418
    .line 419
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 420
    .line 421
    .line 422
    move-result v1

    .line 423
    if-nez v1, :cond_11

    .line 424
    .line 425
    add-int/lit8 v6, v6, 0x1

    .line 426
    .line 427
    goto :goto_a

    .line 428
    :cond_10
    move v6, v8

    .line 429
    :cond_11
    if-ne v6, v8, :cond_12

    .line 430
    .line 431
    move v6, v8

    .line 432
    goto :goto_b

    .line 433
    :cond_12
    iget-boolean v0, v9, Lnlc;->e:Z

    .line 434
    .line 435
    if-eqz v0, :cond_13

    .line 436
    .line 437
    iget-object v0, v9, Lnlc;->d:Lwyx;

    .line 438
    .line 439
    invoke-virtual {v0}, Lwyx;->size()I

    .line 440
    .line 441
    .line 442
    move-result v0

    .line 443
    const/16 v17, 0x1

    .line 444
    .line 445
    add-int/lit8 v0, v0, 0x1

    .line 446
    .line 447
    add-int/2addr v6, v0

    .line 448
    :cond_13
    :goto_b
    if-eq v6, v8, :cond_14

    .line 449
    .line 450
    iget-object v0, v3, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetPopupMenuRecyclerView;->ac:Ljava/lang/Runnable;

    .line 451
    .line 452
    if-nez v0, :cond_14

    .line 453
    .line 454
    iget-object v0, v3, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetPopupMenuRecyclerView;->ab:Ltpw;

    .line 455
    .line 456
    if-nez v0, :cond_14

    .line 457
    .line 458
    new-instance v0, Lncs;

    .line 459
    .line 460
    invoke-direct {v0, v3, v6, v7}, Lncs;-><init>(Ljava/lang/Object;II)V

    .line 461
    .line 462
    .line 463
    iput-object v0, v3, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetPopupMenuRecyclerView;->ac:Ljava/lang/Runnable;

    .line 464
    .line 465
    iget-object v0, v3, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetPopupMenuRecyclerView;->ac:Ljava/lang/Runnable;

    .line 466
    .line 467
    invoke-virtual {v3, v0}, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetPopupMenuRecyclerView;->post(Ljava/lang/Runnable;)Z

    .line 468
    .line 469
    .line 470
    :cond_14
    sget-boolean v0, Lmqs;->a:Z

    .line 471
    .line 472
    if-nez v0, :cond_19

    .line 473
    .line 474
    invoke-virtual {v4}, Loki;->dB()Lmrd;

    .line 475
    .line 476
    .line 477
    move-result-object v0

    .line 478
    invoke-virtual/range {p1 .. p1}, Lmsa;->ordinal()I

    .line 479
    .line 480
    .line 481
    move-result v1

    .line 482
    if-eqz v1, :cond_16

    .line 483
    .line 484
    if-eq v1, v2, :cond_15

    .line 485
    .line 486
    const/4 v2, 0x5

    .line 487
    if-eq v1, v2, :cond_16

    .line 488
    .line 489
    const v1, 0x7f140858

    .line 490
    .line 491
    .line 492
    goto :goto_c

    .line 493
    :cond_15
    const v1, 0x7f14085c

    .line 494
    .line 495
    .line 496
    goto :goto_c

    .line 497
    :cond_16
    const v1, 0x7f14085b

    .line 498
    .line 499
    .line 500
    :goto_c
    const/4 v6, 0x0

    .line 501
    new-array v2, v6, [Ljava/lang/Object;

    .line 502
    .line 503
    invoke-interface {v0, v1, v2}, Lmrd;->e(I[Ljava/lang/Object;)V

    .line 504
    .line 505
    .line 506
    goto :goto_e

    .line 507
    :cond_17
    move v6, v7

    .line 508
    move/from16 v17, v8

    .line 509
    .line 510
    sget-object v0, Lnli;->r:Lxhg;

    .line 511
    .line 512
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 513
    .line 514
    .line 515
    move-result-object v0

    .line 516
    check-cast v0, Lxhd;

    .line 517
    .line 518
    const/16 v3, 0x16f

    .line 519
    .line 520
    const-string v4, "WidgetEntryPointsProvider.java"

    .line 521
    .line 522
    const-string v5, "com/google/android/libraries/inputmethod/companionwidget/WidgetEntryPointsProvider"

    .line 523
    .line 524
    const-string v7, "showEntryPointsFeaturesMenu"

    .line 525
    .line 526
    invoke-interface {v0, v5, v7, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 527
    .line 528
    .line 529
    move-result-object v0

    .line 530
    check-cast v0, Lxhd;

    .line 531
    .line 532
    if-nez v2, :cond_18

    .line 533
    .line 534
    move/from16 v7, v17

    .line 535
    .line 536
    goto :goto_d

    .line 537
    :cond_18
    move v7, v6

    .line 538
    :goto_d
    invoke-static {v7}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 539
    .line 540
    .line 541
    move-result-object v2

    .line 542
    iget-object v3, v1, Lnli;->f:Lwyx;

    .line 543
    .line 544
    invoke-virtual {v3}, Lwyx;->size()I

    .line 545
    .line 546
    .line 547
    move-result v3

    .line 548
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 549
    .line 550
    .line 551
    move-result-object v3

    .line 552
    iget-object v1, v1, Lnli;->g:Lwyx;

    .line 553
    .line 554
    invoke-virtual {v1}, Lwyx;->size()I

    .line 555
    .line 556
    .line 557
    move-result v1

    .line 558
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 559
    .line 560
    .line 561
    move-result-object v1

    .line 562
    const-string v4, "Failed to show popup menu: The accessPointView is null: %b, accessPoints.size %d, enabledEntries.size %d"

    .line 563
    .line 564
    invoke-interface {v0, v4, v2, v3, v1}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 565
    .line 566
    .line 567
    :cond_19
    :goto_e
    return-void
.end method

.method public final i()V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lnli;->i:Lmsa;

    .line 4
    .line 5
    iget-boolean v2, v0, Lnli;->k:Z

    .line 6
    .line 7
    if-eqz v2, :cond_8

    .line 8
    .line 9
    if-eqz v1, :cond_8

    .line 10
    .line 11
    iget-object v2, v0, Lnli;->e:Lmvh;

    .line 12
    .line 13
    sget-object v3, Lmsa;->d:Lmsa;

    .line 14
    .line 15
    const/4 v4, 0x3

    .line 16
    const/4 v5, 0x2

    .line 17
    const/4 v6, 0x0

    .line 18
    const/4 v7, 0x0

    .line 19
    const/4 v8, 0x1

    .line 20
    if-ne v1, v3, :cond_0

    .line 21
    .line 22
    iput-object v7, v0, Lnli;->e:Lmvh;

    .line 23
    .line 24
    move v12, v6

    .line 25
    goto/16 :goto_1

    .line 26
    .line 27
    :cond_0
    iget-object v3, v0, Lnli;->g:Lwyx;

    .line 28
    .line 29
    invoke-virtual {v3}, Lwyx;->size()I

    .line 30
    .line 31
    .line 32
    move-result v3

    .line 33
    const-string v10, "highlighted"

    .line 34
    .line 35
    const/16 v11, 0x9

    .line 36
    .line 37
    if-le v3, v8, :cond_2

    .line 38
    .line 39
    iget-object v3, v0, Lnli;->h:Lpho;

    .line 40
    .line 41
    if-eqz v3, :cond_2

    .line 42
    .line 43
    iget-object v12, v0, Lnli;->d:Lmvh;

    .line 44
    .line 45
    if-nez v12, :cond_1

    .line 46
    .line 47
    iget-object v12, v0, Lnli;->u:Ljava/lang/String;

    .line 48
    .line 49
    new-instance v13, Lmvh;

    .line 50
    .line 51
    new-instance v14, Llhc;

    .line 52
    .line 53
    invoke-direct {v14, v7}, Llhc;-><init>([B)V

    .line 54
    .line 55
    .line 56
    invoke-direct {v0, v12, v3, v1, v6}, Lnli;->l(Ljava/lang/String;Lpho;Lmsa;Z)Lmuy;

    .line 57
    .line 58
    .line 59
    move-result-object v15

    .line 60
    new-instance v6, Lmgh;

    .line 61
    .line 62
    const/4 v9, 0x6

    .line 63
    invoke-direct {v6, v0, v1, v9, v7}, Lmgh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 64
    .line 65
    .line 66
    invoke-virtual {v15, v6}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 67
    .line 68
    .line 69
    invoke-virtual {v15}, Lmuy;->a()Lmvd;

    .line 70
    .line 71
    .line 72
    move-result-object v6

    .line 73
    invoke-virtual {v14, v5, v6}, Llhc;->i(ILmvd;)V

    .line 74
    .line 75
    .line 76
    invoke-direct {v0, v12, v3, v1, v8}, Lnli;->l(Ljava/lang/String;Lpho;Lmsa;Z)Lmuy;

    .line 77
    .line 78
    .line 79
    move-result-object v1

    .line 80
    new-instance v3, Lmvu;

    .line 81
    .line 82
    invoke-direct {v3, v0, v11}, Lmvu;-><init>(Ljava/lang/Object;I)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {v1, v3}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 86
    .line 87
    .line 88
    sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 89
    .line 90
    invoke-virtual {v1, v10, v3}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 91
    .line 92
    .line 93
    invoke-virtual {v1}, Lmuy;->a()Lmvd;

    .line 94
    .line 95
    .line 96
    move-result-object v1

    .line 97
    invoke-virtual {v14, v4, v1}, Llhc;->i(ILmvd;)V

    .line 98
    .line 99
    .line 100
    const v1, 0x7f0b2a71

    .line 101
    .line 102
    .line 103
    invoke-direct {v13, v1, v12, v14}, Lmvh;-><init>(ILjava/lang/String;Llhc;)V

    .line 104
    .line 105
    .line 106
    iput-object v13, v0, Lnli;->d:Lmvh;

    .line 107
    .line 108
    move-object v12, v13

    .line 109
    :cond_1
    iput-object v12, v0, Lnli;->e:Lmvh;

    .line 110
    .line 111
    const/4 v12, 0x0

    .line 112
    goto :goto_1

    .line 113
    :cond_2
    iget-object v3, v0, Lnli;->f:Lwyx;

    .line 114
    .line 115
    invoke-virtual {v3}, Lwyx;->isEmpty()Z

    .line 116
    .line 117
    .line 118
    move-result v3

    .line 119
    if-nez v3, :cond_4

    .line 120
    .line 121
    iget-object v3, v0, Lnli;->c:Lmvh;

    .line 122
    .line 123
    if-nez v3, :cond_3

    .line 124
    .line 125
    iget-object v3, v0, Lnli;->u:Ljava/lang/String;

    .line 126
    .line 127
    new-instance v6, Lmvh;

    .line 128
    .line 129
    new-instance v9, Llhc;

    .line 130
    .line 131
    invoke-direct {v9, v7}, Llhc;-><init>([B)V

    .line 132
    .line 133
    .line 134
    const/4 v12, 0x0

    .line 135
    invoke-direct {v0, v3, v1, v12}, Lnli;->k(Ljava/lang/String;Lmsa;Z)Lmuy;

    .line 136
    .line 137
    .line 138
    move-result-object v7

    .line 139
    new-instance v13, Lnle;

    .line 140
    .line 141
    invoke-direct {v13, v0, v1, v12}, Lnle;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 142
    .line 143
    .line 144
    invoke-virtual {v7, v13}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 145
    .line 146
    .line 147
    invoke-virtual {v7}, Lmuy;->a()Lmvd;

    .line 148
    .line 149
    .line 150
    move-result-object v7

    .line 151
    invoke-virtual {v9, v5, v7}, Llhc;->i(ILmvd;)V

    .line 152
    .line 153
    .line 154
    invoke-direct {v0, v3, v1, v8}, Lnli;->k(Ljava/lang/String;Lmsa;Z)Lmuy;

    .line 155
    .line 156
    .line 157
    move-result-object v1

    .line 158
    new-instance v7, Lmvu;

    .line 159
    .line 160
    invoke-direct {v7, v0, v11}, Lmvu;-><init>(Ljava/lang/Object;I)V

    .line 161
    .line 162
    .line 163
    invoke-virtual {v1, v7}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 164
    .line 165
    .line 166
    sget-object v7, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 167
    .line 168
    invoke-virtual {v1, v10, v7}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 169
    .line 170
    .line 171
    invoke-virtual {v1}, Lmuy;->a()Lmvd;

    .line 172
    .line 173
    .line 174
    move-result-object v1

    .line 175
    invoke-virtual {v9, v4, v1}, Llhc;->i(ILmvd;)V

    .line 176
    .line 177
    .line 178
    const v1, 0x7f0b2a71

    .line 179
    .line 180
    .line 181
    invoke-direct {v6, v1, v3, v9}, Lmvh;-><init>(ILjava/lang/String;Llhc;)V

    .line 182
    .line 183
    .line 184
    iput-object v6, v0, Lnli;->c:Lmvh;

    .line 185
    .line 186
    move-object v3, v6

    .line 187
    goto :goto_0

    .line 188
    :cond_3
    const/4 v12, 0x0

    .line 189
    :goto_0
    iput-object v3, v0, Lnli;->e:Lmvh;

    .line 190
    .line 191
    goto :goto_1

    .line 192
    :cond_4
    const/4 v12, 0x0

    .line 193
    iput-object v7, v0, Lnli;->e:Lmvh;

    .line 194
    .line 195
    :goto_1
    iget-object v1, v0, Lnli;->e:Lmvh;

    .line 196
    .line 197
    if-eq v1, v2, :cond_6

    .line 198
    .line 199
    if-eqz v2, :cond_6

    .line 200
    .line 201
    if-nez v1, :cond_5

    .line 202
    .line 203
    move v6, v8

    .line 204
    goto :goto_2

    .line 205
    :cond_5
    move v6, v12

    .line 206
    :goto_2
    invoke-virtual {v2, v6}, Lmvh;->a(Z)V

    .line 207
    .line 208
    .line 209
    :cond_6
    iget-object v1, v0, Lnli;->e:Lmvh;

    .line 210
    .line 211
    if-eqz v1, :cond_8

    .line 212
    .line 213
    invoke-direct {v0}, Lnli;->m()Z

    .line 214
    .line 215
    .line 216
    move-result v0

    .line 217
    if-eq v8, v0, :cond_7

    .line 218
    .line 219
    move v4, v5

    .line 220
    :cond_7
    invoke-virtual {v1, v4}, Lmvh;->b(I)V

    .line 221
    .line 222
    .line 223
    :cond_8
    return-void
.end method
