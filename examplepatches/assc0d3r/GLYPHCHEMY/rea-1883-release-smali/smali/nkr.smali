.class public final Lnkr;
.super Lmtx;
.source "PG"

# interfaces
.implements Lnkm;


# static fields
.field private static final d:Lxhg;

.field private static final e:Lwyx;

.field private static final f:Lwyx;

.field private static final g:Lwyx;

.field private static final h:Lwyx;

.field private static final i:Lwyx;

.field private static final j:Lwyx;

.field private static final k:Lwyx;

.field private static final l:Lwyx;

.field private static final m:Lwyx;

.field private static final n:[I


# instance fields
.field private A:Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;

.field public final c:Lnli;

.field private final o:Landroid/content/Context;

.field private final p:Lqzm;

.field private q:Lmsa;

.field private r:Z

.field private final s:Lazo;

.field private final t:Ljava/util/List;

.field private final u:Ljava/util/List;

.field private final v:Lqzl;

.field private final w:Loao;

.field private final x:Lwqz;

.field private y:Landroid/view/View;

.field private z:Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanelHolderController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lnkr;->d:Lxhg;

    .line 8
    .line 9
    const v0, 0x7f1404b9

    .line 10
    .line 11
    .line 12
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    const v1, 0x7f1404c4

    .line 17
    .line 18
    .line 19
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    const v2, 0x7f1404da

    .line 24
    .line 25
    .line 26
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    invoke-static {v0, v1, v2}, Lwyx;->s(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    sput-object v3, Lnkr;->e:Lwyx;

    .line 35
    .line 36
    const v3, 0x7f1404d7

    .line 37
    .line 38
    .line 39
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 40
    .line 41
    .line 42
    move-result-object v3

    .line 43
    const v4, 0x7f1404db

    .line 44
    .line 45
    .line 46
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 47
    .line 48
    .line 49
    move-result-object v4

    .line 50
    invoke-static {v3, v4}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 51
    .line 52
    .line 53
    move-result-object v5

    .line 54
    sput-object v5, Lnkr;->f:Lwyx;

    .line 55
    .line 56
    invoke-static {v4, v1}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    sput-object v1, Lnkr;->g:Lwyx;

    .line 61
    .line 62
    const v1, 0x7f1404a2

    .line 63
    .line 64
    .line 65
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    invoke-static {v4, v1}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 70
    .line 71
    .line 72
    move-result-object v1

    .line 73
    sput-object v1, Lnkr;->h:Lwyx;

    .line 74
    .line 75
    invoke-static {v2, v3}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 76
    .line 77
    .line 78
    move-result-object v1

    .line 79
    sput-object v1, Lnkr;->i:Lwyx;

    .line 80
    .line 81
    invoke-static {v0, v3}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    sput-object v0, Lnkr;->j:Lwyx;

    .line 86
    .line 87
    invoke-static {v4}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    sput-object v0, Lnkr;->k:Lwyx;

    .line 92
    .line 93
    invoke-static {v3}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    sput-object v0, Lnkr;->l:Lwyx;

    .line 98
    .line 99
    invoke-static {v2, v3}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    sput-object v0, Lnkr;->m:Lwyx;

    .line 104
    .line 105
    const v0, 0x7f140a7e

    .line 106
    .line 107
    .line 108
    filled-new-array {v0}, [I

    .line 109
    .line 110
    .line 111
    move-result-object v0

    .line 112
    sput-object v0, Lnkr;->n:[I

    .line 113
    .line 114
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Lmtx;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lazo;

    .line 5
    .line 6
    invoke-direct {v0}, Lazo;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lnkr;->s:Lazo;

    .line 10
    .line 11
    new-instance v0, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lnkr;->t:Ljava/util/List;

    .line 17
    .line 18
    new-instance v0, Ljava/util/ArrayList;

    .line 19
    .line 20
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lnkr;->u:Ljava/util/List;

    .line 24
    .line 25
    iput-object p1, p0, Lnkr;->o:Landroid/content/Context;

    .line 26
    .line 27
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    iput-object v0, p0, Lnkr;->p:Lqzm;

    .line 32
    .line 33
    new-instance v1, Lgeg;

    .line 34
    .line 35
    const/16 v2, 0xa

    .line 36
    .line 37
    invoke-direct {v1, p0, v2}, Lgeg;-><init>(Ljava/lang/Object;I)V

    .line 38
    .line 39
    .line 40
    iput-object v1, p0, Lnkr;->x:Lwqz;

    .line 41
    .line 42
    new-instance v2, Lnli;

    .line 43
    .line 44
    invoke-direct {v2, p1, p2, v1}, Lnli;-><init>(Landroid/content/Context;Lqhw;Lwqz;)V

    .line 45
    .line 46
    .line 47
    iput-object v2, p0, Lnkr;->c:Lnli;

    .line 48
    .line 49
    new-instance p1, Lfhm;

    .line 50
    .line 51
    const/16 p2, 0x8

    .line 52
    .line 53
    invoke-direct {p1, p0, p2}, Lfhm;-><init>(Ljava/lang/Object;I)V

    .line 54
    .line 55
    .line 56
    iput-object p1, p0, Lnkr;->v:Lqzl;

    .line 57
    .line 58
    sget-object p2, Lnkr;->n:[I

    .line 59
    .line 60
    invoke-virtual {v0, p1, p2}, Lqzm;->ab(Lqzl;[I)V

    .line 61
    .line 62
    .line 63
    new-instance p1, Lnkq;

    .line 64
    .line 65
    invoke-direct {p1, p0}, Lnkq;-><init>(Lnkr;)V

    .line 66
    .line 67
    .line 68
    iput-object p1, p0, Lnkr;->w:Loao;

    .line 69
    .line 70
    sget-object p0, Lnqi;->a:Lnqi;

    .line 71
    .line 72
    invoke-virtual {p1, p0}, Loao;->d(Ljava/util/concurrent/Executor;)V

    .line 73
    .line 74
    .line 75
    return-void
.end method

.method private static A(Lmsa;)Z
    .locals 1

    .line 1
    sget-object v0, Lmsa;->c:Lmsa;

    .line 2
    .line 3
    if-eq p0, v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Lmsa;->e:Lmsa;

    .line 6
    .line 7
    if-ne p0, v0, :cond_1

    .line 8
    .line 9
    :cond_0
    invoke-static {}, Loaq;->f()Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-eqz p0, :cond_1

    .line 14
    .line 15
    const/4 p0, 0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_1
    const/4 p0, 0x0

    .line 18
    :goto_0
    return p0
.end method

.method private final v(Lmsa;Ljava/lang/String;)Lmvd;
    .locals 0

    .line 1
    iget-object p0, p0, Lnkr;->s:Lazo;

    .line 2
    .line 3
    invoke-virtual {p0, p2}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lmvd;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-static {p0, p1}, Lpjh;->an(Lmvd;Lmsa;)Z

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    if-nez p1, :cond_1

    .line 16
    .line 17
    :cond_0
    const/4 p0, 0x0

    .line 18
    :cond_1
    return-object p0
.end method

.method private final w(Lwyx;Ljava/util/List;Ljava/util/Set;Lmsa;)V
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    :goto_0
    move-object v2, p1

    .line 4
    check-cast v2, Lxed;

    .line 5
    .line 6
    iget v2, v2, Lxed;->d:I

    .line 7
    .line 8
    if-ge v1, v2, :cond_6

    .line 9
    .line 10
    invoke-interface {p1, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    check-cast v2, Ljava/lang/Integer;

    .line 15
    .line 16
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    const v3, 0x7f1404b9

    .line 21
    .line 22
    .line 23
    if-ne v2, v3, :cond_1

    .line 24
    .line 25
    invoke-static {p4}, Lnkr;->z(Lmsa;)Z

    .line 26
    .line 27
    .line 28
    move-result v3

    .line 29
    if-nez v3, :cond_0

    .line 30
    .line 31
    iget-object v3, p0, Lnkr;->p:Lqzm;

    .line 32
    .line 33
    const v4, 0x7f140a7e

    .line 34
    .line 35
    .line 36
    invoke-virtual {v3, v4, v0}, Lcgm;->x(IZ)Z

    .line 37
    .line 38
    .line 39
    move-result v3

    .line 40
    if-nez v3, :cond_3

    .line 41
    .line 42
    :cond_0
    sget-object v3, Lmsa;->e:Lmsa;

    .line 43
    .line 44
    if-ne p4, v3, :cond_5

    .line 45
    .line 46
    goto :goto_1

    .line 47
    :cond_1
    const v3, 0x7f1404db

    .line 48
    .line 49
    .line 50
    if-ne v2, v3, :cond_2

    .line 51
    .line 52
    invoke-static {p4}, Lnkr;->z(Lmsa;)Z

    .line 53
    .line 54
    .line 55
    move-result v3

    .line 56
    if-nez v3, :cond_5

    .line 57
    .line 58
    sget-object v3, Lmsa;->c:Lmsa;

    .line 59
    .line 60
    if-eq p4, v3, :cond_3

    .line 61
    .line 62
    sget-object v3, Lmsa;->b:Lmsa;

    .line 63
    .line 64
    if-eq p4, v3, :cond_3

    .line 65
    .line 66
    sget-object v3, Lmsa;->e:Lmsa;

    .line 67
    .line 68
    if-ne p4, v3, :cond_5

    .line 69
    .line 70
    goto :goto_1

    .line 71
    :cond_2
    const v3, 0x7f1404c4

    .line 72
    .line 73
    .line 74
    if-ne v2, v3, :cond_3

    .line 75
    .line 76
    invoke-static {p4}, Lnkr;->A(Lmsa;)Z

    .line 77
    .line 78
    .line 79
    move-result v2

    .line 80
    if-nez v2, :cond_5

    .line 81
    .line 82
    move v2, v3

    .line 83
    :cond_3
    :goto_1
    iget-object v3, p0, Lnkr;->o:Landroid/content/Context;

    .line 84
    .line 85
    invoke-virtual {v3, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object v2

    .line 89
    invoke-direct {p0, p4, v2}, Lnkr;->v(Lmsa;Ljava/lang/String;)Lmvd;

    .line 90
    .line 91
    .line 92
    move-result-object v3

    .line 93
    if-eqz v3, :cond_4

    .line 94
    .line 95
    invoke-interface {p2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 96
    .line 97
    .line 98
    :cond_4
    invoke-interface {p3, v2}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 99
    .line 100
    .line 101
    :cond_5
    add-int/lit8 v1, v1, 0x1

    .line 102
    .line 103
    goto :goto_0

    .line 104
    :cond_6
    return-void
.end method

.method private final x(Landroid/view/View;)V
    .locals 3

    .line 1
    iput-object p1, p0, Lnkr;->y:Landroid/view/View;

    .line 2
    .line 3
    iget-object v0, p0, Lnkr;->z:Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;

    .line 4
    .line 5
    iget-object v1, p0, Lnkr;->A:Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    const v2, 0x7f0b2a6c

    .line 10
    .line 11
    .line 12
    invoke-virtual {p1, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    check-cast v2, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;

    .line 17
    .line 18
    iput-object v2, p0, Lnkr;->z:Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;

    .line 19
    .line 20
    const v2, 0x7f0b2a6a

    .line 21
    .line 22
    .line 23
    invoke-virtual {p1, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    check-cast p1, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;

    .line 28
    .line 29
    iput-object p1, p0, Lnkr;->A:Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    const/4 p1, 0x0

    .line 33
    iput-object p1, p0, Lnkr;->z:Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;

    .line 34
    .line 35
    iput-object p1, p0, Lnkr;->A:Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;

    .line 36
    .line 37
    :goto_0
    iget-object p1, p0, Lnkr;->z:Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;

    .line 38
    .line 39
    if-ne p1, v0, :cond_1

    .line 40
    .line 41
    iget-object v0, p0, Lnkr;->A:Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;

    .line 42
    .line 43
    if-eq v0, v1, :cond_4

    .line 44
    .line 45
    :cond_1
    if-eqz p1, :cond_2

    .line 46
    .line 47
    iget-object v0, p0, Lnkr;->x:Lwqz;

    .line 48
    .line 49
    iput-object v0, p1, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;->a:Lwqz;

    .line 50
    .line 51
    :cond_2
    iget-object p1, p0, Lnkr;->A:Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;

    .line 52
    .line 53
    if-eqz p1, :cond_3

    .line 54
    .line 55
    iget-object v0, p0, Lnkr;->x:Lwqz;

    .line 56
    .line 57
    iput-object v0, p1, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;->a:Lwqz;

    .line 58
    .line 59
    :cond_3
    iget-object p1, p0, Lnkr;->q:Lmsa;

    .line 60
    .line 61
    invoke-direct {p0, p1}, Lnkr;->y(Lmsa;)V

    .line 62
    .line 63
    .line 64
    iget-object p0, p0, Lnkr;->c:Lnli;

    .line 65
    .line 66
    invoke-virtual {p0}, Lnli;->c()V

    .line 67
    .line 68
    .line 69
    :cond_4
    return-void
.end method

.method private final y(Lmsa;)V
    .locals 1

    .line 1
    if-eqz p1, :cond_1

    .line 2
    .line 3
    iget-object p1, p0, Lnkr;->z:Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;

    .line 4
    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lnkr;->t:Ljava/util/List;

    .line 8
    .line 9
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;->l(Ljava/util/List;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    iget-object p1, p0, Lnkr;->A:Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;

    .line 13
    .line 14
    if-eqz p1, :cond_1

    .line 15
    .line 16
    iget-object p0, p0, Lnkr;->u:Ljava/util/List;

    .line 17
    .line 18
    invoke-virtual {p1, p0}, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;->l(Ljava/util/List;)V

    .line 19
    .line 20
    .line 21
    :cond_1
    return-void
.end method

.method private static z(Lmsa;)Z
    .locals 1

    .line 1
    sget-object v0, Lmsa;->b:Lmsa;

    .line 2
    .line 3
    if-ne p0, v0, :cond_0

    .line 4
    .line 5
    invoke-static {}, Loaq;->f()Z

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
.method public final a(Lmsa;Z)V
    .locals 1

    .line 1
    iget-object v0, p0, Lnkr;->q:Lmsa;

    .line 2
    .line 3
    if-ne v0, p1, :cond_0

    .line 4
    .line 5
    iget-boolean v0, p0, Lnkr;->r:Z

    .line 6
    .line 7
    if-eq v0, p2, :cond_3

    .line 8
    .line 9
    :cond_0
    iput-object p1, p0, Lnkr;->q:Lmsa;

    .line 10
    .line 11
    iput-boolean p2, p0, Lnkr;->r:Z

    .line 12
    .line 13
    iget-object p2, p0, Lnkr;->c:Lnli;

    .line 14
    .line 15
    invoke-virtual {p2}, Lnli;->b()V

    .line 16
    .line 17
    .line 18
    iget-object v0, p2, Lnli;->i:Lmsa;

    .line 19
    .line 20
    if-eq v0, p1, :cond_2

    .line 21
    .line 22
    iput-object p1, p2, Lnli;->i:Lmsa;

    .line 23
    .line 24
    if-eqz p1, :cond_2

    .line 25
    .line 26
    sget-object v0, Lmsa;->d:Lmsa;

    .line 27
    .line 28
    if-ne p1, v0, :cond_1

    .line 29
    .line 30
    sget-object p1, Lmsb;->n:Lomh;

    .line 31
    .line 32
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    check-cast p1, Ljava/lang/Boolean;

    .line 37
    .line 38
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 39
    .line 40
    .line 41
    move-result p1

    .line 42
    if-eqz p1, :cond_2

    .line 43
    .line 44
    invoke-virtual {p2}, Lnli;->i()V

    .line 45
    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_1
    iget v0, p2, Lnli;->j:I

    .line 49
    .line 50
    invoke-static {p1}, Lnli;->a(Lmsa;)I

    .line 51
    .line 52
    .line 53
    move-result p1

    .line 54
    iput p1, p2, Lnli;->j:I

    .line 55
    .line 56
    if-eq v0, p1, :cond_2

    .line 57
    .line 58
    const/4 p1, 0x0

    .line 59
    iput-object p1, p2, Lnli;->c:Lmvh;

    .line 60
    .line 61
    iput-object p1, p2, Lnli;->d:Lmvh;

    .line 62
    .line 63
    invoke-virtual {p2}, Lnli;->i()V

    .line 64
    .line 65
    .line 66
    :cond_2
    :goto_0
    invoke-virtual {p0}, Lnkr;->u()V

    .line 67
    .line 68
    .line 69
    :cond_3
    return-void
.end method

.method public final c(Ljava/lang/String;)Lmvd;
    .locals 4

    .line 1
    iget-object v0, p0, Lnkr;->s:Lazo;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lmvd;

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    sget-object p0, Lnkr;->d:Lxhg;

    .line 12
    .line 13
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    check-cast p0, Lxhd;

    .line 18
    .line 19
    const/16 v0, 0xdc

    .line 20
    .line 21
    const-string v1, "WidgetAccessPointsPanelHolderController.java"

    .line 22
    .line 23
    const-string v2, "com/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanelHolderController"

    .line 24
    .line 25
    const-string v3, "removeAccessPoint"

    .line 26
    .line 27
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    check-cast p0, Lxhd;

    .line 32
    .line 33
    const-string v0, "The access point %s does not exist"

    .line 34
    .line 35
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    const/4 v0, 0x0

    .line 39
    goto :goto_0

    .line 40
    :cond_0
    invoke-virtual {p0, v0}, Lmtx;->hA(Lmvd;)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {p0}, Lnkr;->u()V

    .line 44
    .line 45
    .line 46
    :goto_0
    return-object v0
.end method

.method public final d()Lwyx;
    .locals 0

    .line 1
    iget-object p0, p0, Lnkr;->s:Lazo;

    .line 2
    .line 3
    invoke-virtual {p0}, Lazo;->values()Ljava/util/Collection;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {p0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 4

    .line 1
    new-instance p2, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    invoke-direct {p2}, Ljava/lang/StringBuilder;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lnkr;->s:Lazo;

    .line 7
    .line 8
    iget v1, v0, Lbar;->d:I

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    :goto_0
    if-ge v2, v1, :cond_1

    .line 12
    .line 13
    if-nez v2, :cond_0

    .line 14
    .line 15
    const-string v3, ""

    .line 16
    .line 17
    goto :goto_1

    .line 18
    :cond_0
    const-string v3, ", "

    .line 19
    .line 20
    :goto_1
    invoke-virtual {p2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0, v2}, Lbar;->d(I)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v3

    .line 27
    check-cast v3, Ljava/lang/String;

    .line 28
    .line 29
    invoke-virtual {p2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 30
    .line 31
    .line 32
    add-int/lit8 v2, v2, 0x1

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_1
    invoke-virtual {p2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object p2

    .line 39
    new-instance v0, Ljava/lang/StringBuilder;

    .line 40
    .line 41
    const-string v1, "["

    .line 42
    .line 43
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 47
    .line 48
    .line 49
    const/16 p2, 0x5d

    .line 50
    .line 51
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 52
    .line 53
    .line 54
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object p2

    .line 58
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    iget-object p2, p0, Lnkr;->t:Ljava/util/List;

    .line 62
    .line 63
    const-string v0, "AccessPointsOnStartPanel = "

    .line 64
    .line 65
    invoke-virtual {p2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object p2

    .line 69
    invoke-virtual {v0, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object p2

    .line 73
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    iget-object p0, p0, Lnkr;->u:Ljava/util/List;

    .line 77
    .line 78
    const-string p2, "AccessPointsOnEndPanel = "

    .line 79
    .line 80
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    return-void
.end method

.method public final e(Lmvg;)Lwyx;
    .locals 4

    .line 1
    sget-object v0, Lmvg;->g:Lmvg;

    .line 2
    .line 3
    const/16 v1, 0xd

    .line 4
    .line 5
    if-ne p1, v0, :cond_0

    .line 6
    .line 7
    new-instance p1, Lwys;

    .line 8
    .line 9
    const/4 v0, 0x4

    .line 10
    invoke-direct {p1, v0}, Lwym;-><init>(I)V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lnkr;->t:Ljava/util/List;

    .line 14
    .line 15
    new-instance v2, Lkka;

    .line 16
    .line 17
    invoke-direct {v2, v1}, Lkka;-><init>(I)V

    .line 18
    .line 19
    .line 20
    new-instance v3, Lwwi;

    .line 21
    .line 22
    invoke-direct {v3, v0, v2}, Lwwi;-><init>(Ljava/util/Collection;Lwqz;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {p1, v3}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 26
    .line 27
    .line 28
    iget-object p0, p0, Lnkr;->u:Ljava/util/List;

    .line 29
    .line 30
    new-instance v0, Lkka;

    .line 31
    .line 32
    invoke-direct {v0, v1}, Lkka;-><init>(I)V

    .line 33
    .line 34
    .line 35
    new-instance v1, Lwwi;

    .line 36
    .line 37
    invoke-direct {v1, p0, v0}, Lwwi;-><init>(Ljava/util/Collection;Lwqz;)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {p1, v1}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {p1}, Lwys;->g()Lwyx;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    goto :goto_0

    .line 48
    :cond_0
    sget-object v0, Lmvg;->h:Lmvg;

    .line 49
    .line 50
    if-ne p1, v0, :cond_1

    .line 51
    .line 52
    iget-object p0, p0, Lnkr;->c:Lnli;

    .line 53
    .line 54
    iget-object p0, p0, Lnli;->f:Lwyx;

    .line 55
    .line 56
    new-instance p1, Lkka;

    .line 57
    .line 58
    invoke-direct {p1, v1}, Lkka;-><init>(I)V

    .line 59
    .line 60
    .line 61
    new-instance v0, Lwwi;

    .line 62
    .line 63
    invoke-direct {v0, p0, p1}, Lwwi;-><init>(Ljava/util/Collection;Lwqz;)V

    .line 64
    .line 65
    .line 66
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    goto :goto_0

    .line 71
    :cond_1
    const/4 p0, 0x0

    .line 72
    :goto_0
    return-object p0
.end method

.method public final g(Lmvd;Z)V
    .locals 1

    .line 1
    iget-object p2, p0, Lnkr;->s:Lazo;

    .line 2
    .line 3
    iget-object v0, p1, Lmvd;->b:Ljava/lang/String;

    .line 4
    .line 5
    invoke-virtual {p2, v0, p1}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p2

    .line 9
    check-cast p2, Lmvd;

    .line 10
    .line 11
    invoke-virtual {p1, p2}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-nez v0, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0, p2}, Lmtx;->hA(Lmvd;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0, p1}, Lmtx;->hz(Lmvd;)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {p0}, Lnkr;->u()V

    .line 24
    .line 25
    .line 26
    :cond_0
    return-void
.end method

.method public final h()V
    .locals 3

    .line 1
    invoke-super {p0}, Lmtx;->h()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lnkr;->c:Lnli;

    .line 5
    .line 6
    iget-object v1, v0, Lnli;->e:Lmvh;

    .line 7
    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    const/4 v2, 0x1

    .line 11
    invoke-virtual {v1, v2}, Lmvh;->a(Z)V

    .line 12
    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    iput-object v1, v0, Lnli;->e:Lmvh;

    .line 16
    .line 17
    :cond_0
    iget-object v1, v0, Lnli;->n:Lphm;

    .line 18
    .line 19
    invoke-virtual {v1}, Lphm;->f()V

    .line 20
    .line 21
    .line 22
    iget-object v1, v0, Lnli;->m:Lphe;

    .line 23
    .line 24
    invoke-virtual {v1}, Lphe;->h()V

    .line 25
    .line 26
    .line 27
    iget-object v1, v0, Lnli;->o:Lqpd;

    .line 28
    .line 29
    invoke-virtual {v1}, Lqpd;->g()V

    .line 30
    .line 31
    .line 32
    const/4 v1, 0x0

    .line 33
    iput-boolean v1, v0, Lnli;->k:Z

    .line 34
    .line 35
    iget-object v0, p0, Lnkr;->p:Lqzm;

    .line 36
    .line 37
    iget-object v1, p0, Lnkr;->v:Lqzl;

    .line 38
    .line 39
    const v2, 0x7f140a7e

    .line 40
    .line 41
    .line 42
    filled-new-array {v2}, [I

    .line 43
    .line 44
    .line 45
    move-result-object v2

    .line 46
    invoke-virtual {v0, v1, v2}, Lqzm;->aj(Lqzl;[I)V

    .line 47
    .line 48
    .line 49
    iget-object p0, p0, Lnkr;->w:Loao;

    .line 50
    .line 51
    invoke-virtual {p0}, Loao;->f()V

    .line 52
    .line 53
    .line 54
    return-void
.end method

.method public final i(Lqgi;Landroid/view/View;)V
    .locals 1

    .line 1
    sget-object v0, Lqgi;->d:Lqgi;

    .line 2
    .line 3
    if-ne p1, v0, :cond_4

    .line 4
    .line 5
    iget-object p1, p0, Lnkr;->y:Landroid/view/View;

    .line 6
    .line 7
    if-ne p2, p1, :cond_2

    .line 8
    .line 9
    iget-object p1, p0, Lnkr;->z:Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;

    .line 10
    .line 11
    if-eqz p1, :cond_0

    .line 12
    .line 13
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;->k()V

    .line 14
    .line 15
    .line 16
    :cond_0
    iget-object p1, p0, Lnkr;->A:Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;

    .line 17
    .line 18
    if-eqz p1, :cond_1

    .line 19
    .line 20
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;->k()V

    .line 21
    .line 22
    .line 23
    :cond_1
    const/4 p1, 0x0

    .line 24
    invoke-direct {p0, p1}, Lnkr;->x(Landroid/view/View;)V

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_2
    const p0, 0x7f0b2a6c

    .line 29
    .line 30
    .line 31
    invoke-virtual {p2, p0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    check-cast p0, Lmup;

    .line 36
    .line 37
    const p1, 0x7f0b2a6a

    .line 38
    .line 39
    .line 40
    invoke-virtual {p2, p1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    check-cast p1, Lmup;

    .line 45
    .line 46
    if-eqz p0, :cond_3

    .line 47
    .line 48
    invoke-interface {p0}, Lmup;->k()V

    .line 49
    .line 50
    .line 51
    :cond_3
    if-eqz p1, :cond_4

    .line 52
    .line 53
    invoke-interface {p1}, Lmup;->k()V

    .line 54
    .line 55
    .line 56
    :cond_4
    :goto_0
    return-void
.end method

.method public final m(Landroid/content/Context;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lnkr;->c:Lnli;

    .line 2
    .line 3
    iput-object p1, p0, Lnli;->a:Landroid/content/Context;

    .line 4
    .line 5
    return-void
.end method

.method public final n(Lqgi;Landroid/view/View;)V
    .locals 1

    .line 1
    sget-object v0, Lqgi;->d:Lqgi;

    .line 2
    .line 3
    if-ne p1, v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0, p2}, Lnkr;->x(Landroid/view/View;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final s(Lmvd;)Z
    .locals 0

    .line 1
    invoke-static {}, Lmtq;->a()Lmsa;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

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
.end method

.method public final t()V
    .locals 0

    .line 1
    iget-object p0, p0, Lnkr;->c:Lnli;

    .line 2
    .line 3
    invoke-virtual {p0}, Lnli;->c()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final u()V
    .locals 6

    .line 1
    iget-object v0, p0, Lnkr;->q:Lmsa;

    .line 2
    .line 3
    iget-object v1, p0, Lnkr;->t:Ljava/util/List;

    .line 4
    .line 5
    invoke-interface {v1}, Ljava/util/List;->clear()V

    .line 6
    .line 7
    .line 8
    iget-object v2, p0, Lnkr;->u:Ljava/util/List;

    .line 9
    .line 10
    invoke-interface {v2}, Ljava/util/List;->clear()V

    .line 11
    .line 12
    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    iget-object v0, p0, Lnkr;->c:Lnli;

    .line 16
    .line 17
    sget-object v1, Lxed;->a:Lwyx;

    .line 18
    .line 19
    invoke-virtual {v0, v1}, Lnli;->g(Ljava/util/List;)V

    .line 20
    .line 21
    .line 22
    goto/16 :goto_3

    .line 23
    .line 24
    :cond_0
    iget-object v3, p0, Lnkr;->s:Lazo;

    .line 25
    .line 26
    new-instance v4, Lazq;

    .line 27
    .line 28
    invoke-virtual {v3}, Lazo;->keySet()Ljava/util/Set;

    .line 29
    .line 30
    .line 31
    move-result-object v3

    .line 32
    invoke-direct {v4, v3}, Lazq;-><init>(Ljava/util/Collection;)V

    .line 33
    .line 34
    .line 35
    invoke-static {v0}, Lnkr;->A(Lmsa;)Z

    .line 36
    .line 37
    .line 38
    move-result v3

    .line 39
    if-eqz v3, :cond_2

    .line 40
    .line 41
    sget-object v3, Lnkr;->k:Lwyx;

    .line 42
    .line 43
    iget-boolean v5, p0, Lnkr;->r:Z

    .line 44
    .line 45
    if-eqz v5, :cond_1

    .line 46
    .line 47
    sget-object v5, Lsms;->c:Lomh;

    .line 48
    .line 49
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v5

    .line 53
    check-cast v5, Ljava/lang/Boolean;

    .line 54
    .line 55
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 56
    .line 57
    .line 58
    move-result v5

    .line 59
    if-eqz v5, :cond_1

    .line 60
    .line 61
    sget-object v5, Lnkr;->m:Lwyx;

    .line 62
    .line 63
    goto :goto_1

    .line 64
    :cond_1
    sget-object v5, Lnkr;->l:Lwyx;

    .line 65
    .line 66
    goto :goto_1

    .line 67
    :cond_2
    sget-object v3, Lmsa;->c:Lmsa;

    .line 68
    .line 69
    if-eq v0, v3, :cond_3

    .line 70
    .line 71
    sget-object v3, Lmsa;->e:Lmsa;

    .line 72
    .line 73
    if-eq v0, v3, :cond_3

    .line 74
    .line 75
    sget-object v3, Lnkr;->e:Lwyx;

    .line 76
    .line 77
    sget-object v5, Lnkr;->f:Lwyx;

    .line 78
    .line 79
    goto :goto_1

    .line 80
    :cond_3
    sget-object v3, Lmsa;->e:Lmsa;

    .line 81
    .line 82
    if-ne v0, v3, :cond_4

    .line 83
    .line 84
    sget-object v3, Lnkr;->h:Lwyx;

    .line 85
    .line 86
    goto :goto_0

    .line 87
    :cond_4
    sget-object v3, Lnkr;->g:Lwyx;

    .line 88
    .line 89
    :goto_0
    iget-object v5, p0, Lnkr;->o:Landroid/content/Context;

    .line 90
    .line 91
    invoke-static {v5}, Lskm;->g(Landroid/content/Context;)Z

    .line 92
    .line 93
    .line 94
    move-result v5

    .line 95
    if-nez v5, :cond_6

    .line 96
    .line 97
    iget-boolean v5, p0, Lnkr;->r:Z

    .line 98
    .line 99
    if-eqz v5, :cond_5

    .line 100
    .line 101
    sget-object v5, Lsms;->c:Lomh;

    .line 102
    .line 103
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    move-result-object v5

    .line 107
    check-cast v5, Ljava/lang/Boolean;

    .line 108
    .line 109
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 110
    .line 111
    .line 112
    move-result v5

    .line 113
    if-nez v5, :cond_6

    .line 114
    .line 115
    :cond_5
    sget-object v5, Lnkr;->j:Lwyx;

    .line 116
    .line 117
    goto :goto_1

    .line 118
    :cond_6
    sget-object v5, Lnkr;->i:Lwyx;

    .line 119
    .line 120
    :goto_1
    invoke-direct {p0, v3, v1, v4, v0}, Lnkr;->w(Lwyx;Ljava/util/List;Ljava/util/Set;Lmsa;)V

    .line 121
    .line 122
    .line 123
    invoke-direct {p0, v5, v2, v4, v0}, Lnkr;->w(Lwyx;Ljava/util/List;Ljava/util/Set;Lmsa;)V

    .line 124
    .line 125
    .line 126
    new-instance v1, Ljava/util/ArrayList;

    .line 127
    .line 128
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 129
    .line 130
    .line 131
    new-instance v2, Lazp;

    .line 132
    .line 133
    invoke-direct {v2, v4}, Lazp;-><init>(Lazq;)V

    .line 134
    .line 135
    .line 136
    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 137
    .line 138
    .line 139
    move-result v3

    .line 140
    if-eqz v3, :cond_8

    .line 141
    .line 142
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 143
    .line 144
    .line 145
    move-result-object v3

    .line 146
    check-cast v3, Ljava/lang/String;

    .line 147
    .line 148
    invoke-direct {p0, v0, v3}, Lnkr;->v(Lmsa;Ljava/lang/String;)Lmvd;

    .line 149
    .line 150
    .line 151
    move-result-object v3

    .line 152
    if-eqz v3, :cond_7

    .line 153
    .line 154
    invoke-interface {v1, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 155
    .line 156
    .line 157
    :cond_7
    goto :goto_2

    .line 158
    :cond_8
    iget-object v0, p0, Lnkr;->c:Lnli;

    .line 159
    .line 160
    invoke-virtual {v0, v1}, Lnli;->g(Ljava/util/List;)V

    .line 161
    .line 162
    .line 163
    :goto_3
    iget-object v0, p0, Lnkr;->q:Lmsa;

    .line 164
    .line 165
    invoke-direct {p0, v0}, Lnkr;->y(Lmsa;)V

    .line 166
    .line 167
    .line 168
    return-void
.end method
