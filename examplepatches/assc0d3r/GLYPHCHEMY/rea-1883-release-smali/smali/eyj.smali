.class public Leyj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpnk;
.implements Lpvv;
.implements Lfal;


# static fields
.field public static final a:Lomh;

.field private static final l:Lxhg;


# instance fields
.field private A:Z

.field private B:Z

.field private C:Z

.field private D:Z

.field private E:Ljava/util/function/Consumer;

.field private F:Lqbq;

.field protected final b:Lpnj;

.field public c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

.field d:Landroid/view/View;

.field final e:Lfam;

.field f:Z

.field g:I

.field public h:Z

.field public i:Ljava/util/List;

.field public j:Lozm;

.field public k:Z

.field private m:Lnlk;

.field private final n:Z

.field private o:Z

.field private final p:Landroid/content/Context;

.field private final q:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

.field private r:Landroid/view/View;

.field private s:Landroid/view/View;

.field private t:Lqgi;

.field private u:Lqib;

.field private v:Z

.field private w:Z

.field private x:Ljava/lang/Boolean;

.field private y:Z

.field private z:Z


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/latin/keyboard/LatinCandidatesViewController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Leyj;->l:Lxhg;

    .line 8
    .line 9
    const-string v0, "use_scrollable_candidate_for_voice"

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Leyj;->a:Lomh;

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>(Lpnj;Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Leyj;->b:Lpnj;

    .line 5
    .line 6
    iput-object p2, p0, Leyj;->p:Landroid/content/Context;

    .line 7
    .line 8
    iput-object p3, p0, Leyj;->q:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 9
    .line 10
    new-instance p1, Lfam;

    .line 11
    .line 12
    invoke-direct {p1, p0}, Lfam;-><init>(Lfal;)V

    .line 13
    .line 14
    .line 15
    iput-object p1, p0, Leyj;->e:Lfam;

    .line 16
    .line 17
    iput-boolean p4, p0, Leyj;->n:Z

    .line 18
    .line 19
    return-void
.end method

.method private final A(Z)V
    .locals 6

    .line 1
    iget-object v0, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->getVisibility()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const/16 v1, 0x8

    .line 10
    .line 11
    if-eq v0, v1, :cond_0

    .line 12
    .line 13
    iget-object v0, p0, Leyj;->b:Lpnj;

    .line 14
    .line 15
    invoke-interface {v0}, Lpnj;->eO()Lpvz;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    iget-object v1, p0, Leyj;->t:Lqgi;

    .line 20
    .line 21
    const/4 v3, 0x0

    .line 22
    const/4 v4, 0x0

    .line 23
    const v2, 0x7f0b14cf

    .line 24
    .line 25
    .line 26
    move v5, p1

    .line 27
    invoke-interface/range {v0 .. v5}, Lpvz;->g(Lqgi;IZZZ)Z

    .line 28
    .line 29
    .line 30
    :cond_0
    return-void
.end method

.method private final B(Landroid/view/View;Lqgi;)V
    .locals 5

    .line 1
    iput-object p2, p0, Leyj;->t:Lqgi;

    .line 2
    .line 3
    const v0, 0x7f0b14cf

    .line 4
    .line 5
    .line 6
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iput-object v0, p0, Leyj;->d:Landroid/view/View;

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    iput-object v1, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 16
    .line 17
    return-void

    .line 18
    :cond_0
    instance-of v2, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 19
    .line 20
    const/4 v3, 0x0

    .line 21
    if-eqz v2, :cond_1

    .line 22
    .line 23
    check-cast v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 24
    .line 25
    iput-object v0, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 26
    .line 27
    goto :goto_1

    .line 28
    :cond_1
    instance-of v2, v0, Landroid/view/ViewGroup;

    .line 29
    .line 30
    if-eqz v2, :cond_4

    .line 31
    .line 32
    check-cast v0, Landroid/view/ViewGroup;

    .line 33
    .line 34
    move v1, v3

    .line 35
    :goto_0
    invoke-virtual {v0}, Landroid/view/ViewGroup;->getChildCount()I

    .line 36
    .line 37
    .line 38
    move-result v2

    .line 39
    if-ge v1, v2, :cond_3

    .line 40
    .line 41
    invoke-virtual {v0, v1}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    instance-of v2, v2, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 46
    .line 47
    if-eqz v2, :cond_2

    .line 48
    .line 49
    invoke-virtual {v0, v1}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    check-cast v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 54
    .line 55
    iput-object v0, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 56
    .line 57
    goto :goto_1

    .line 58
    :cond_2
    add-int/lit8 v1, v1, 0x1

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_3
    :goto_1
    iget-object v0, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 62
    .line 63
    iget-object v1, p0, Leyj;->b:Lpnj;

    .line 64
    .line 65
    invoke-interface {v1}, Lpnj;->eX()Lqhw;

    .line 66
    .line 67
    .line 68
    move-result-object v2

    .line 69
    iput-object v2, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->h:Lqhw;

    .line 70
    .line 71
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->c:Lfay;

    .line 72
    .line 73
    iput-object v2, v0, Lfay;->f:Lqhw;

    .line 74
    .line 75
    iget-object v0, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 76
    .line 77
    iget-object v2, p0, Leyj;->q:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 78
    .line 79
    iget v4, v2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->h:F

    .line 80
    .line 81
    invoke-virtual {v0, v4}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->gM(F)V

    .line 82
    .line 83
    .line 84
    iget-object v0, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 85
    .line 86
    iget-object v4, v2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->q:[I

    .line 87
    .line 88
    invoke-virtual {v0, v4}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->gL([I)V

    .line 89
    .line 90
    .line 91
    iget-object v0, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 92
    .line 93
    invoke-virtual {v0, v3}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->J(Z)V

    .line 94
    .line 95
    .line 96
    iget-object v0, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 97
    .line 98
    new-instance v3, Leyi;

    .line 99
    .line 100
    invoke-direct {v3, p0}, Leyi;-><init>(Leyj;)V

    .line 101
    .line 102
    .line 103
    iput-object v3, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->e:Ltoc;

    .line 104
    .line 105
    iget-object v0, p0, Leyj;->e:Lfam;

    .line 106
    .line 107
    invoke-interface {v1}, Lpnj;->gl()I

    .line 108
    .line 109
    .line 110
    move-result v3

    .line 111
    invoke-virtual {v0, p1, v2, v3}, Lfam;->b(Landroid/view/View;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;I)V

    .line 112
    .line 113
    .line 114
    iget-object p0, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 115
    .line 116
    invoke-virtual {p0, v3}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->setLayoutDirection(I)V

    .line 117
    .line 118
    .line 119
    invoke-interface {v1, p2}, Lpnj;->gm(Lqgi;)V

    .line 120
    .line 121
    .line 122
    goto :goto_2

    .line 123
    :cond_4
    sget-object p1, Leyj;->l:Lxhg;

    .line 124
    .line 125
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 126
    .line 127
    .line 128
    move-result-object p1

    .line 129
    check-cast p1, Lxhd;

    .line 130
    .line 131
    const/16 p2, 0x124

    .line 132
    .line 133
    const-string v0, "LatinCandidatesViewController.java"

    .line 134
    .line 135
    const-string v2, "com/google/android/apps/inputmethod/latin/keyboard/LatinCandidatesViewController"

    .line 136
    .line 137
    const-string v3, "initTopCandidatesArea"

    .line 138
    .line 139
    invoke-interface {p1, v2, v3, p2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 140
    .line 141
    .line 142
    move-result-object p1

    .line 143
    check-cast p1, Lxhd;

    .line 144
    .line 145
    const-string p2, "LatinFixedCountCandidatesHolderView is not found"

    .line 146
    .line 147
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    iput-object v1, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 151
    .line 152
    :goto_2
    return-void
.end method

.method private final C(Z)V
    .locals 5

    .line 1
    iget-object v0, p0, Leyj;->m:Lnlk;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v1, v0, Lnlk;->f:Ljava/util/List;

    .line 6
    .line 7
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    const/4 v2, 0x0

    .line 12
    if-nez v1, :cond_0

    .line 13
    .line 14
    sget-object v1, Lnoc;->a:Lnoc;

    .line 15
    .line 16
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 17
    .line 18
    .line 19
    move-result-object v3

    .line 20
    new-instance v4, Lnnx;

    .line 21
    .line 22
    invoke-direct {v4, v1}, Lnnx;-><init>(Lnoc;)V

    .line 23
    .line 24
    .line 25
    const-string v1, "DismissWidgetTooltipNotification.notify->NotificationCenter.notify"

    .line 26
    .line 27
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    :try_start_0
    invoke-virtual {v3, v4}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 31
    .line 32
    .line 33
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 34
    .line 35
    .line 36
    iget-object v1, v0, Lnlk;->f:Ljava/util/List;

    .line 37
    .line 38
    invoke-interface {v1}, Ljava/util/List;->clear()V

    .line 39
    .line 40
    .line 41
    iput-object v2, v0, Lnlk;->d:Lnod;

    .line 42
    .line 43
    iput-object v2, v0, Lnlk;->e:Lnod;

    .line 44
    .line 45
    iget-object v0, v0, Lnlk;->c:Ljava/lang/Runnable;

    .line 46
    .line 47
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :catchall_0
    move-exception p0

    .line 52
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 53
    .line 54
    .line 55
    throw p0

    .line 56
    :cond_0
    :goto_0
    iput-object v2, p0, Leyj;->m:Lnlk;

    .line 57
    .line 58
    :cond_1
    if-eqz p1, :cond_2

    .line 59
    .line 60
    iget-object p1, p0, Leyj;->p:Landroid/content/Context;

    .line 61
    .line 62
    iget-object p0, p0, Leyj;->b:Lpnj;

    .line 63
    .line 64
    invoke-interface {p0}, Lpnj;->eX()Lqhw;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 69
    .line 70
    .line 71
    move-result-object p1

    .line 72
    const-string v0, "toolbar_select_candidate_shortcut_tooltip_shown_times"

    .line 73
    .line 74
    const/4 v1, 0x0

    .line 75
    invoke-virtual {p1, v0, v1}, Lcgm;->b(Ljava/lang/String;I)I

    .line 76
    .line 77
    .line 78
    move-result v2

    .line 79
    const v3, 0x7fffffff

    .line 80
    .line 81
    .line 82
    if-eq v2, v3, :cond_2

    .line 83
    .line 84
    invoke-virtual {p1, v0, v3}, Lcgm;->g(Ljava/lang/String;I)V

    .line 85
    .line 86
    .line 87
    sget-object p1, Lnns;->f:Lnns;

    .line 88
    .line 89
    const/4 v0, 0x3

    .line 90
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 91
    .line 92
    .line 93
    move-result-object v0

    .line 94
    const/4 v3, 0x2

    .line 95
    new-array v3, v3, [Ljava/lang/Object;

    .line 96
    .line 97
    aput-object v0, v3, v1

    .line 98
    .line 99
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    const/4 v1, 0x1

    .line 104
    aput-object v0, v3, v1

    .line 105
    .line 106
    invoke-interface {p0, p1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 107
    .line 108
    .line 109
    :cond_2
    return-void
.end method

.method private final D(Ljava/util/List;Lozm;Z)V
    .locals 0

    .line 1
    iput-object p1, p0, Leyj;->i:Ljava/util/List;

    .line 2
    .line 3
    iput-object p2, p0, Leyj;->j:Lozm;

    .line 4
    .line 5
    iput-boolean p3, p0, Leyj;->k:Z

    .line 6
    .line 7
    return-void
.end method

.method private final E()Z
    .locals 5

    .line 1
    iget-object v0, p0, Leyj;->q:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 2
    .line 3
    iget-object v1, p0, Leyj;->b:Lpnj;

    .line 4
    .line 5
    invoke-interface {v1}, Lpnj;->ex()J

    .line 6
    .line 7
    .line 8
    move-result-wide v1

    .line 9
    iget-object v3, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->q:[I

    .line 10
    .line 11
    if-eqz v3, :cond_1

    .line 12
    .line 13
    iget-object p0, p0, Leyj;->t:Lqgi;

    .line 14
    .line 15
    sget-object v3, Lqgi;->d:Lqgi;

    .line 16
    .line 17
    if-ne p0, v3, :cond_0

    .line 18
    .line 19
    iget-wide v3, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->s:J

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    iget-wide v3, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->r:J

    .line 23
    .line 24
    :goto_0
    and-long/2addr v1, v3

    .line 25
    cmp-long p0, v1, v3

    .line 26
    .line 27
    if-nez p0, :cond_1

    .line 28
    .line 29
    const/4 p0, 0x1

    .line 30
    goto :goto_1

    .line 31
    :cond_1
    const/4 p0, 0x0

    .line 32
    :goto_1
    return p0
.end method

.method private final F()V
    .locals 11

    .line 1
    iget-boolean v0, p0, Leyj;->v:Z

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-static {}, Lmtq;->B()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    iget-boolean v0, p0, Leyj;->C:Z

    .line 14
    .line 15
    if-nez v0, :cond_0

    .line 16
    .line 17
    move v0, v1

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    move v0, v2

    .line 20
    :goto_0
    iget-object v3, p0, Leyj;->b:Lpnj;

    .line 21
    .line 22
    invoke-interface {v3}, Lpnj;->eO()Lpvz;

    .line 23
    .line 24
    .line 25
    move-result-object v4

    .line 26
    iget-object v5, p0, Leyj;->t:Lqgi;

    .line 27
    .line 28
    iget-boolean v6, p0, Leyj;->w:Z

    .line 29
    .line 30
    if-nez v6, :cond_2

    .line 31
    .line 32
    if-nez v0, :cond_1

    .line 33
    .line 34
    invoke-virtual {p0}, Leyj;->u()Z

    .line 35
    .line 36
    .line 37
    move-result v0

    .line 38
    if-eqz v0, :cond_2

    .line 39
    .line 40
    :cond_1
    sget-object v0, Lpvy;->a:Lpvy;

    .line 41
    .line 42
    goto :goto_1

    .line 43
    :cond_2
    sget-object v0, Lpvy;->b:Lpvy;

    .line 44
    .line 45
    :goto_1
    move-object v8, v0

    .line 46
    const/4 v9, 0x1

    .line 47
    const/4 v10, 0x0

    .line 48
    const v6, 0x7f0b14cf

    .line 49
    .line 50
    .line 51
    const/4 v7, 0x0

    .line 52
    invoke-interface/range {v4 .. v10}, Lpvz;->p(Lqgi;IZLpvy;ZZ)Z

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    if-eqz v0, :cond_3

    .line 57
    .line 58
    invoke-interface {v3}, Lpnj;->eX()Lqhw;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    sget-object v3, Lpee;->l:Lpee;

    .line 63
    .line 64
    iget-object v4, p0, Leyj;->t:Lqgi;

    .line 65
    .line 66
    invoke-static {v4}, Lpea;->d(Lqgi;)Lpdz;

    .line 67
    .line 68
    .line 69
    move-result-object v4

    .line 70
    const/4 v5, 0x2

    .line 71
    new-array v5, v5, [Ljava/lang/Object;

    .line 72
    .line 73
    sget-object v6, Ltqk;->d:Ltqk;

    .line 74
    .line 75
    aput-object v6, v5, v2

    .line 76
    .line 77
    aput-object v4, v5, v1

    .line 78
    .line 79
    invoke-interface {v0, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    iget-object p0, p0, Leyj;->s:Landroid/view/View;

    .line 83
    .line 84
    if-eqz p0, :cond_3

    .line 85
    .line 86
    invoke-virtual {p0, v2}, Landroid/view/View;->setVisibility(I)V

    .line 87
    .line 88
    .line 89
    :cond_3
    return-void
.end method

.method private final v()I
    .locals 1

    .line 1
    invoke-virtual {p0}, Leyj;->u()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const p0, 0x3fffffff    # 1.9999999f

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    iget-object p0, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 12
    .line 13
    if-nez p0, :cond_1

    .line 14
    .line 15
    const/4 p0, 0x0

    .line 16
    goto :goto_0

    .line 17
    :cond_1
    iget p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->d:I

    .line 18
    .line 19
    :goto_0
    return p0
.end method

.method private final w()V
    .locals 4

    .line 1
    iget-boolean v0, p0, Leyj;->D:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    iget-object v0, p0, Leyj;->b:Lpnj;

    .line 10
    .line 11
    invoke-interface {v0}, Lpnj;->eO()Lpvz;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iget-object v1, p0, Leyj;->t:Lqgi;

    .line 16
    .line 17
    const v2, 0x7f0b14cf

    .line 18
    .line 19
    .line 20
    invoke-interface {v0, v1, v2, p0}, Lpvz;->i(Lqgi;ILpvv;)Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    iput-boolean v0, p0, Leyj;->y:Z

    .line 25
    .line 26
    iget-object v0, p0, Leyj;->e:Lfam;

    .line 27
    .line 28
    invoke-virtual {v0}, Lfam;->d()V

    .line 29
    .line 30
    .line 31
    const/4 v0, 0x0

    .line 32
    iput-boolean v0, p0, Leyj;->v:Z

    .line 33
    .line 34
    iget-object v0, p0, Leyj;->F:Lqbq;

    .line 35
    .line 36
    if-nez v0, :cond_0

    .line 37
    .line 38
    new-instance v0, Lqbq;

    .line 39
    .line 40
    const/4 v1, 0x1

    .line 41
    invoke-direct {v0, p0, v1}, Lqbq;-><init>(Leyj;I)V

    .line 42
    .line 43
    .line 44
    iput-object v0, p0, Leyj;->F:Lqbq;

    .line 45
    .line 46
    const-class v1, Lhvs;

    .line 47
    .line 48
    sget-object v2, Lnqi;->a:Lnqi;

    .line 49
    .line 50
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 51
    .line 52
    .line 53
    move-result-object v3

    .line 54
    invoke-virtual {v3, v0, v1, v2}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 55
    .line 56
    .line 57
    :cond_0
    invoke-direct {p0}, Leyj;->E()Z

    .line 58
    .line 59
    .line 60
    move-result v0

    .line 61
    iput-boolean v0, p0, Leyj;->A:Z

    .line 62
    .line 63
    iget-object p0, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 64
    .line 65
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->m(Z)V

    .line 66
    .line 67
    .line 68
    :cond_1
    return-void
.end method

.method private final x()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput v0, p0, Leyj;->g:I

    .line 3
    .line 4
    iget-object v0, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->l()V

    .line 9
    .line 10
    .line 11
    :cond_0
    iget-object v0, p0, Leyj;->e:Lfam;

    .line 12
    .line 13
    invoke-virtual {v0}, Lfam;->a()V

    .line 14
    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    iput-object v0, p0, Leyj;->x:Ljava/lang/Boolean;

    .line 18
    .line 19
    return-void
.end method

.method private final y()V
    .locals 2

    .line 1
    invoke-direct {p0}, Leyj;->x()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    invoke-direct {p0, v0}, Leyj;->A(Z)V

    .line 6
    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    invoke-direct {p0, v1}, Leyj;->C(Z)V

    .line 10
    .line 11
    .line 12
    iget-object v1, p0, Leyj;->e:Lfam;

    .line 13
    .line 14
    if-eqz v1, :cond_0

    .line 15
    .line 16
    iget-object p0, p0, Leyj;->t:Lqgi;

    .line 17
    .line 18
    invoke-virtual {v1, p0, v0}, Lfam;->g(Lqgi;Z)Z

    .line 19
    .line 20
    .line 21
    :cond_0
    return-void
.end method

.method private final z()V
    .locals 4

    .line 1
    iget-object v0, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    iget-boolean v0, p0, Leyj;->y:Z

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    iput-boolean v1, p0, Leyj;->y:Z

    .line 11
    .line 12
    iget-object v0, p0, Leyj;->b:Lpnj;

    .line 13
    .line 14
    invoke-interface {v0}, Lpnj;->eO()Lpvz;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    iget-object v2, p0, Leyj;->t:Lqgi;

    .line 19
    .line 20
    const v3, 0x7f0b14cf

    .line 21
    .line 22
    .line 23
    invoke-interface {v0, v2, v3}, Lpvz;->k(Lqgi;I)V

    .line 24
    .line 25
    .line 26
    :cond_0
    iput-boolean v1, p0, Leyj;->h:Z

    .line 27
    .line 28
    invoke-direct {p0, v1}, Leyj;->A(Z)V

    .line 29
    .line 30
    .line 31
    iget-object v0, p0, Leyj;->e:Lfam;

    .line 32
    .line 33
    iget-object v2, p0, Leyj;->t:Lqgi;

    .line 34
    .line 35
    invoke-virtual {v0, v2}, Lfam;->e(Lqgi;)V

    .line 36
    .line 37
    .line 38
    iput-boolean v1, p0, Leyj;->C:Z

    .line 39
    .line 40
    iget-object v0, p0, Leyj;->F:Lqbq;

    .line 41
    .line 42
    const/4 v1, 0x0

    .line 43
    if-eqz v0, :cond_2

    .line 44
    .line 45
    iget-object v0, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 46
    .line 47
    if-eqz v0, :cond_1

    .line 48
    .line 49
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->E()V

    .line 50
    .line 51
    .line 52
    :cond_1
    iget-object v0, p0, Leyj;->F:Lqbq;

    .line 53
    .line 54
    const-class v2, Lhvs;

    .line 55
    .line 56
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 57
    .line 58
    .line 59
    move-result-object v3

    .line 60
    invoke-virtual {v3, v0, v2}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 61
    .line 62
    .line 63
    iput-object v1, p0, Leyj;->F:Lqbq;

    .line 64
    .line 65
    :cond_2
    iput-object v1, p0, Leyj;->E:Ljava/util/function/Consumer;

    .line 66
    .line 67
    :cond_3
    return-void
.end method


# virtual methods
.method public final a(Z)I
    .locals 2

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object v0, p0, Leyj;->b:Lpnj;

    .line 4
    .line 5
    invoke-interface {v0}, Lpnj;->eX()Lqhw;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sget-object v1, Lqik;->m:Lqik;

    .line 10
    .line 11
    invoke-interface {v0, v1}, Lqhw;->e(Lqif;)Lqib;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iput-object v0, p0, Leyj;->u:Lqib;

    .line 16
    .line 17
    :cond_0
    iput-boolean p1, p0, Leyj;->f:Z

    .line 18
    .line 19
    const/4 v0, 0x0

    .line 20
    iput v0, p0, Leyj;->g:I

    .line 21
    .line 22
    if-eqz p1, :cond_1

    .line 23
    .line 24
    const/4 p1, 0x1

    .line 25
    iput-boolean p1, p0, Leyj;->o:Z

    .line 26
    .line 27
    invoke-virtual {p0, p1}, Leyj;->c(Z)I

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    invoke-virtual {p0}, Leyj;->k()V

    .line 33
    .line 34
    .line 35
    invoke-direct {p0}, Leyj;->y()V

    .line 36
    .line 37
    .line 38
    :goto_0
    return v0
.end method

.method public final b(Ljava/util/List;Lozm;Z)V
    .locals 9

    .line 1
    iget-boolean v0, p0, Leyj;->h:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0, p1, p2, p3}, Leyj;->D(Ljava/util/List;Lozm;Z)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-boolean v0, p0, Leyj;->n:Z

    .line 9
    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    invoke-static {p1}, Lppj;->d(Ljava/util/List;)Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_2

    .line 17
    .line 18
    :cond_1
    invoke-static {}, Lmtq;->B()Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-eqz v0, :cond_3

    .line 23
    .line 24
    invoke-static {p1}, Lppj;->d(Ljava/util/List;)Z

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-eqz v0, :cond_3

    .line 29
    .line 30
    :cond_2
    invoke-direct {p0}, Leyj;->y()V

    .line 31
    .line 32
    .line 33
    return-void

    .line 34
    :cond_3
    iput-boolean p3, p0, Leyj;->f:Z

    .line 35
    .line 36
    const/4 v0, 0x0

    .line 37
    if-eqz p1, :cond_21

    .line 38
    .line 39
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 40
    .line 41
    .line 42
    move-result v1

    .line 43
    if-nez v1, :cond_21

    .line 44
    .line 45
    iget-boolean v1, p0, Leyj;->o:Z

    .line 46
    .line 47
    const/4 v2, 0x0

    .line 48
    if-eqz v1, :cond_5

    .line 49
    .line 50
    iput v0, p0, Leyj;->g:I

    .line 51
    .line 52
    iget-object v1, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 53
    .line 54
    if-eqz v1, :cond_4

    .line 55
    .line 56
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->G()V

    .line 57
    .line 58
    .line 59
    :cond_4
    iget-object v1, p0, Leyj;->e:Lfam;

    .line 60
    .line 61
    invoke-virtual {v1}, Lfam;->a()V

    .line 62
    .line 63
    .line 64
    iput-object v2, p0, Leyj;->x:Ljava/lang/Boolean;

    .line 65
    .line 66
    iput-boolean v0, p0, Leyj;->o:Z

    .line 67
    .line 68
    :cond_5
    iget-object v1, p0, Leyj;->x:Ljava/lang/Boolean;

    .line 69
    .line 70
    const/16 v3, 0x9

    .line 71
    .line 72
    const/4 v4, 0x1

    .line 73
    if-nez v1, :cond_9

    .line 74
    .line 75
    invoke-interface {p1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object v1

    .line 79
    check-cast v1, Lozm;

    .line 80
    .line 81
    iget v5, v1, Lozm;->w:I

    .line 82
    .line 83
    if-ne v5, v3, :cond_6

    .line 84
    .line 85
    iget-object v6, v1, Lozm;->e:Lozl;

    .line 86
    .line 87
    sget-object v7, Lozl;->d:Lozl;

    .line 88
    .line 89
    if-eq v6, v7, :cond_6

    .line 90
    .line 91
    sget-object v6, Leyj;->a:Lomh;

    .line 92
    .line 93
    invoke-interface {v6}, Lomh;->g()Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object v6

    .line 97
    check-cast v6, Ljava/lang/Boolean;

    .line 98
    .line 99
    invoke-virtual {v6}, Ljava/lang/Boolean;->booleanValue()Z

    .line 100
    .line 101
    .line 102
    move-result v6

    .line 103
    if-nez v6, :cond_7

    .line 104
    .line 105
    :cond_6
    if-ne v5, v3, :cond_8

    .line 106
    .line 107
    iget-object v1, v1, Lozm;->e:Lozl;

    .line 108
    .line 109
    sget-object v5, Lozl;->d:Lozl;

    .line 110
    .line 111
    if-ne v1, v5, :cond_8

    .line 112
    .line 113
    :cond_7
    move v1, v4

    .line 114
    goto :goto_0

    .line 115
    :cond_8
    move v1, v0

    .line 116
    :goto_0
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 117
    .line 118
    .line 119
    move-result-object v1

    .line 120
    iput-object v1, p0, Leyj;->x:Ljava/lang/Boolean;

    .line 121
    .line 122
    :cond_9
    iget-object v1, p0, Leyj;->t:Lqgi;

    .line 123
    .line 124
    sget-object v5, Lqgi;->d:Lqgi;

    .line 125
    .line 126
    const/16 v6, 0x8

    .line 127
    .line 128
    if-ne v1, v5, :cond_a

    .line 129
    .line 130
    iget-object v1, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 131
    .line 132
    if-eqz v1, :cond_a

    .line 133
    .line 134
    iget-object v1, p0, Leyj;->r:Landroid/view/View;

    .line 135
    .line 136
    invoke-virtual {v1}, Landroid/view/View;->isShown()Z

    .line 137
    .line 138
    .line 139
    move-result v1

    .line 140
    if-eqz v1, :cond_a

    .line 141
    .line 142
    iget-object v1, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 143
    .line 144
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->getVisibility()I

    .line 145
    .line 146
    .line 147
    move-result v1

    .line 148
    if-ne v1, v6, :cond_a

    .line 149
    .line 150
    iget-object v1, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 151
    .line 152
    const/4 v7, 0x4

    .line 153
    invoke-virtual {v1, v7}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->setVisibility(I)V

    .line 154
    .line 155
    .line 156
    :cond_a
    invoke-virtual {p0}, Leyj;->u()Z

    .line 157
    .line 158
    .line 159
    move-result v1

    .line 160
    if-nez v1, :cond_c

    .line 161
    .line 162
    iget-object v1, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 163
    .line 164
    if-eqz v1, :cond_b

    .line 165
    .line 166
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->w()Z

    .line 167
    .line 168
    .line 169
    move-result v1

    .line 170
    if-nez v1, :cond_c

    .line 171
    .line 172
    :cond_b
    iput-boolean v4, p0, Leyj;->h:Z

    .line 173
    .line 174
    invoke-direct {p0, p1, p2, p3}, Leyj;->D(Ljava/util/List;Lozm;Z)V

    .line 175
    .line 176
    .line 177
    iget-object p1, p0, Leyj;->t:Lqgi;

    .line 178
    .line 179
    if-eqz p1, :cond_22

    .line 180
    .line 181
    invoke-direct {p0}, Leyj;->F()V

    .line 182
    .line 183
    .line 184
    return-void

    .line 185
    :cond_c
    invoke-virtual {p0}, Leyj;->u()Z

    .line 186
    .line 187
    .line 188
    move-result p3

    .line 189
    if-eqz p3, :cond_d

    .line 190
    .line 191
    iget-object p3, p0, Leyj;->e:Lfam;

    .line 192
    .line 193
    invoke-virtual {p3}, Lfam;->c()V

    .line 194
    .line 195
    .line 196
    :cond_d
    invoke-virtual {p0}, Leyj;->u()Z

    .line 197
    .line 198
    .line 199
    move-result p3

    .line 200
    if-eqz p3, :cond_e

    .line 201
    .line 202
    iget-object p3, p0, Leyj;->e:Lfam;

    .line 203
    .line 204
    iget-object p3, p3, Lfam;->b:Lcom/google/android/libraries/inputmethod/keyboard/widget/ScrollableCandidatesHolderView;

    .line 205
    .line 206
    goto :goto_1

    .line 207
    :cond_e
    iget-object p3, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 208
    .line 209
    :goto_1
    if-eqz p3, :cond_16

    .line 210
    .line 211
    invoke-interface {p3}, Ltod;->v()Z

    .line 212
    .line 213
    .line 214
    move-result v1

    .line 215
    if-nez v1, :cond_13

    .line 216
    .line 217
    invoke-interface {p3, p1}, Ltod;->k(Ljava/util/List;)V

    .line 218
    .line 219
    .line 220
    invoke-virtual {p0}, Leyj;->u()Z

    .line 221
    .line 222
    .line 223
    move-result v1

    .line 224
    if-nez v1, :cond_11

    .line 225
    .line 226
    iget-object v1, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 227
    .line 228
    if-eqz v1, :cond_11

    .line 229
    .line 230
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 231
    .line 232
    .line 233
    move-result-object v1

    .line 234
    const-class v7, Lhvs;

    .line 235
    .line 236
    invoke-virtual {v1, v7}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 237
    .line 238
    .line 239
    move-result-object v1

    .line 240
    check-cast v1, Lhvs;

    .line 241
    .line 242
    if-nez v1, :cond_f

    .line 243
    .line 244
    move-object v1, v2

    .line 245
    goto :goto_2

    .line 246
    :cond_f
    iget-object v1, v1, Lhvs;->a:Lhvr;

    .line 247
    .line 248
    :goto_2
    iget-object v7, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 249
    .line 250
    if-nez v1, :cond_10

    .line 251
    .line 252
    invoke-virtual {v7}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->E()V

    .line 253
    .line 254
    .line 255
    goto :goto_3

    .line 256
    :cond_10
    invoke-virtual {v7, v1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->L(Lhvr;)V

    .line 257
    .line 258
    .line 259
    :cond_11
    :goto_3
    iget-object v1, p0, Leyj;->u:Lqib;

    .line 260
    .line 261
    if-eqz v1, :cond_12

    .line 262
    .line 263
    invoke-interface {p3}, Ltod;->i()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 264
    .line 265
    .line 266
    move-result-object v7

    .line 267
    if-eqz v7, :cond_12

    .line 268
    .line 269
    new-instance v8, Lpoh;

    .line 270
    .line 271
    invoke-direct {v8, p0, v1, v4}, Lpoh;-><init>(Ljava/lang/Object;Lqib;I)V

    .line 272
    .line 273
    .line 274
    iput-object v8, v7, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->b:Ltqi;

    .line 275
    .line 276
    :cond_12
    invoke-interface {p3}, Ltod;->v()Z

    .line 277
    .line 278
    .line 279
    move-result v1

    .line 280
    if-nez v1, :cond_13

    .line 281
    .line 282
    invoke-virtual {p0, v0}, Leyj;->c(Z)I

    .line 283
    .line 284
    .line 285
    :cond_13
    if-eqz p2, :cond_15

    .line 286
    .line 287
    invoke-interface {p3, p2}, Ltod;->x(Lozm;)Z

    .line 288
    .line 289
    .line 290
    move-result v1

    .line 291
    if-nez v1, :cond_14

    .line 292
    .line 293
    invoke-interface {p3}, Ltod;->g()Lozm;

    .line 294
    .line 295
    .line 296
    move-result-object p2

    .line 297
    if-eqz p2, :cond_15

    .line 298
    .line 299
    :cond_14
    iget-object p3, p0, Leyj;->b:Lpnj;

    .line 300
    .line 301
    invoke-interface {p3, p2, v0}, Lpnj;->j(Lozm;Z)V

    .line 302
    .line 303
    .line 304
    :cond_15
    iget p2, p0, Leyj;->g:I

    .line 305
    .line 306
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 307
    .line 308
    .line 309
    move-result p1

    .line 310
    add-int/2addr p2, p1

    .line 311
    iput p2, p0, Leyj;->g:I

    .line 312
    .line 313
    :cond_16
    iget-object p1, p0, Leyj;->E:Ljava/util/function/Consumer;

    .line 314
    .line 315
    if-eqz p1, :cond_18

    .line 316
    .line 317
    iget-object p1, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 318
    .line 319
    if-eqz p1, :cond_18

    .line 320
    .line 321
    invoke-virtual {p1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->getVisibility()I

    .line 322
    .line 323
    .line 324
    move-result p1

    .line 325
    if-nez p1, :cond_18

    .line 326
    .line 327
    move p1, v0

    .line 328
    :goto_4
    iget-object p2, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 329
    .line 330
    invoke-virtual {p2, p1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->C(I)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 331
    .line 332
    .line 333
    move-result-object p2

    .line 334
    if-nez p2, :cond_17

    .line 335
    .line 336
    iput-object v2, p0, Leyj;->E:Ljava/util/function/Consumer;

    .line 337
    .line 338
    goto :goto_5

    .line 339
    :cond_17
    iget-object p3, p0, Leyj;->E:Ljava/util/function/Consumer;

    .line 340
    .line 341
    invoke-static {p3, p2}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 342
    .line 343
    .line 344
    add-int/lit8 p1, p1, 0x1

    .line 345
    .line 346
    goto :goto_4

    .line 347
    :cond_18
    :goto_5
    iget p1, p0, Leyj;->g:I

    .line 348
    .line 349
    if-lez p1, :cond_1a

    .line 350
    .line 351
    invoke-virtual {p0}, Leyj;->u()Z

    .line 352
    .line 353
    .line 354
    move-result p1

    .line 355
    if-nez p1, :cond_19

    .line 356
    .line 357
    iget-object p1, p0, Leyj;->e:Lfam;

    .line 358
    .line 359
    iget-object p2, p0, Leyj;->t:Lqgi;

    .line 360
    .line 361
    invoke-virtual {p1, p2, v0}, Lfam;->g(Lqgi;Z)Z

    .line 362
    .line 363
    .line 364
    :cond_19
    invoke-direct {p0}, Leyj;->F()V

    .line 365
    .line 366
    .line 367
    invoke-virtual {p0}, Leyj;->u()Z

    .line 368
    .line 369
    .line 370
    move-result p1

    .line 371
    if-eqz p1, :cond_1a

    .line 372
    .line 373
    iget-object p1, p0, Leyj;->e:Lfam;

    .line 374
    .line 375
    iget-object p2, p0, Leyj;->t:Lqgi;

    .line 376
    .line 377
    sget-object p3, Lpvy;->b:Lpvy;

    .line 378
    .line 379
    invoke-virtual {p1, p2, p3}, Lfam;->i(Lqgi;Lpvy;)Z

    .line 380
    .line 381
    .line 382
    :cond_1a
    iget-object p1, p0, Leyj;->u:Lqib;

    .line 383
    .line 384
    if-eqz p1, :cond_1b

    .line 385
    .line 386
    sget-object p2, Lqik;->l:Lqik;

    .line 387
    .line 388
    invoke-interface {p1, p2}, Lqib;->c(Lqif;)V

    .line 389
    .line 390
    .line 391
    :cond_1b
    iget-object p1, p0, Leyj;->t:Lqgi;

    .line 392
    .line 393
    if-ne p1, v5, :cond_22

    .line 394
    .line 395
    iget-boolean p2, p0, Leyj;->z:Z

    .line 396
    .line 397
    if-eqz p2, :cond_22

    .line 398
    .line 399
    iput-boolean v0, p0, Leyj;->z:Z

    .line 400
    .line 401
    if-ne p1, v5, :cond_22

    .line 402
    .line 403
    iget-object p1, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 404
    .line 405
    if-eqz p1, :cond_22

    .line 406
    .line 407
    iget-object p1, p0, Leyj;->p:Landroid/content/Context;

    .line 408
    .line 409
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 410
    .line 411
    .line 412
    move-result-object p2

    .line 413
    const-string p3, "toolbar_select_candidate_shortcut_tooltip_shown_times"

    .line 414
    .line 415
    invoke-virtual {p2, p3, v0}, Lcgm;->b(Ljava/lang/String;I)I

    .line 416
    .line 417
    .line 418
    move-result p2

    .line 419
    int-to-long v1, p2

    .line 420
    const-wide/16 v7, 0x2

    .line 421
    .line 422
    cmp-long p3, v1, v7

    .line 423
    .line 424
    if-gez p3, :cond_22

    .line 425
    .line 426
    if-lez p2, :cond_1c

    .line 427
    .line 428
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 429
    .line 430
    .line 431
    move-result-object p2

    .line 432
    const-string p3, "toolbar_select_candidate_shortcut_tooltip_shown_timestamp"

    .line 433
    .line 434
    const-wide/16 v1, 0x0

    .line 435
    .line 436
    invoke-virtual {p2, p3, v1, v2}, Lcgm;->c(Ljava/lang/String;J)J

    .line 437
    .line 438
    .line 439
    move-result-wide p2

    .line 440
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 441
    .line 442
    .line 443
    move-result-object v1

    .line 444
    invoke-virtual {v1}, Lj$/time/Instant;->toEpochMilli()J

    .line 445
    .line 446
    .line 447
    move-result-wide v1

    .line 448
    invoke-static {v1, v2}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 449
    .line 450
    .line 451
    move-result-object v1

    .line 452
    invoke-virtual {v1}, Lj$/time/Duration;->toMinutes()J

    .line 453
    .line 454
    .line 455
    move-result-wide v1

    .line 456
    sub-long/2addr v1, p2

    .line 457
    const-wide/16 p2, 0xb40

    .line 458
    .line 459
    cmp-long p2, v1, p2

    .line 460
    .line 461
    if-ltz p2, :cond_22

    .line 462
    .line 463
    :cond_1c
    iget-object p2, p0, Leyj;->m:Lnlk;

    .line 464
    .line 465
    if-nez p2, :cond_1d

    .line 466
    .line 467
    iget-object p2, p0, Leyj;->b:Lpnj;

    .line 468
    .line 469
    new-instance p3, Lnlk;

    .line 470
    .line 471
    invoke-interface {p2}, Lpnj;->eX()Lqhw;

    .line 472
    .line 473
    .line 474
    move-result-object p2

    .line 475
    new-instance v1, Ldsw;

    .line 476
    .line 477
    invoke-direct {v1, p0, v6}, Ldsw;-><init>(Ljava/lang/Object;I)V

    .line 478
    .line 479
    .line 480
    new-instance v2, Ldsw;

    .line 481
    .line 482
    invoke-direct {v2, p0, v3}, Ldsw;-><init>(Ljava/lang/Object;I)V

    .line 483
    .line 484
    .line 485
    invoke-direct {p3, p1, p2, v1, v2}, Lnlk;-><init>(Landroid/content/Context;Lqhw;Ljava/lang/Runnable;Ljava/lang/Runnable;)V

    .line 486
    .line 487
    .line 488
    iput-object p3, p0, Leyj;->m:Lnlk;

    .line 489
    .line 490
    :cond_1d
    iget-object p1, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 491
    .line 492
    invoke-virtual {p1, v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->C(I)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 493
    .line 494
    .line 495
    move-result-object p1

    .line 496
    if-eqz p1, :cond_22

    .line 497
    .line 498
    iget-object p0, p0, Leyj;->m:Lnlk;

    .line 499
    .line 500
    iget-object p2, p0, Lnlk;->f:Ljava/util/List;

    .line 501
    .line 502
    invoke-interface {p2}, Ljava/util/List;->isEmpty()Z

    .line 503
    .line 504
    .line 505
    move-result p3

    .line 506
    if-nez p3, :cond_1e

    .line 507
    .line 508
    invoke-interface {p2}, Ljava/util/List;->clear()V

    .line 509
    .line 510
    .line 511
    :cond_1e
    invoke-static {}, Lnod;->a()Lnob;

    .line 512
    .line 513
    .line 514
    move-result-object p3

    .line 515
    const-string v0, "select_candidate_shortcut_toolbar_tooltip_press_alt"

    .line 516
    .line 517
    iput-object v0, p3, Lnob;->a:Ljava/lang/String;

    .line 518
    .line 519
    invoke-virtual {p3, v4}, Lnob;->f(Z)V

    .line 520
    .line 521
    .line 522
    sget-object v0, Lnoc;->a:Lnoc;

    .line 523
    .line 524
    iput-object v0, p3, Lnob;->g:Lnoc;

    .line 525
    .line 526
    invoke-virtual {p3, p1}, Lnob;->b(Landroid/view/View;)V

    .line 527
    .line 528
    .line 529
    const v1, 0x7f0e083c

    .line 530
    .line 531
    .line 532
    invoke-virtual {p3, v1}, Lnob;->m(I)V

    .line 533
    .line 534
    .line 535
    const v1, 0x7f140b1c

    .line 536
    .line 537
    .line 538
    invoke-virtual {p3, v1}, Lnob;->l(I)V

    .line 539
    .line 540
    .line 541
    new-instance v1, Lnbe;

    .line 542
    .line 543
    const/16 v2, 0xd

    .line 544
    .line 545
    invoke-direct {v1, p0, v2}, Lnbe;-><init>(Ljava/lang/Object;I)V

    .line 546
    .line 547
    .line 548
    iput-object v1, p3, Lnob;->f:Ljava/lang/Runnable;

    .line 549
    .line 550
    invoke-virtual {p3}, Lnob;->a()Lnod;

    .line 551
    .line 552
    .line 553
    move-result-object p3

    .line 554
    iput-object p3, p0, Lnlk;->d:Lnod;

    .line 555
    .line 556
    invoke-static {}, Lnod;->a()Lnob;

    .line 557
    .line 558
    .line 559
    move-result-object p3

    .line 560
    const-string v1, "select_candidate_shortcut_toolbar_tooltip_press_number"

    .line 561
    .line 562
    iput-object v1, p3, Lnob;->a:Ljava/lang/String;

    .line 563
    .line 564
    invoke-virtual {p3, v4}, Lnob;->f(Z)V

    .line 565
    .line 566
    .line 567
    iput-object v0, p3, Lnob;->g:Lnoc;

    .line 568
    .line 569
    invoke-virtual {p3, p1}, Lnob;->b(Landroid/view/View;)V

    .line 570
    .line 571
    .line 572
    const p1, 0x7f0e083d

    .line 573
    .line 574
    .line 575
    invoke-virtual {p3, p1}, Lnob;->m(I)V

    .line 576
    .line 577
    .line 578
    const p1, 0x7f140b1d

    .line 579
    .line 580
    .line 581
    invoke-virtual {p3, p1}, Lnob;->l(I)V

    .line 582
    .line 583
    .line 584
    new-instance p1, Lnbe;

    .line 585
    .line 586
    const/16 v0, 0xb

    .line 587
    .line 588
    invoke-direct {p1, p0, v0}, Lnbe;-><init>(Ljava/lang/Object;I)V

    .line 589
    .line 590
    .line 591
    iput-object p1, p3, Lnob;->e:Ljava/lang/Runnable;

    .line 592
    .line 593
    new-instance p1, Lnbe;

    .line 594
    .line 595
    const/16 v0, 0xc

    .line 596
    .line 597
    invoke-direct {p1, p0, v0}, Lnbe;-><init>(Ljava/lang/Object;I)V

    .line 598
    .line 599
    .line 600
    iput-object p1, p3, Lnob;->f:Ljava/lang/Runnable;

    .line 601
    .line 602
    invoke-virtual {p3}, Lnob;->a()Lnod;

    .line 603
    .line 604
    .line 605
    move-result-object p1

    .line 606
    iput-object p1, p0, Lnlk;->e:Lnod;

    .line 607
    .line 608
    iget-object p1, p0, Lnlk;->d:Lnod;

    .line 609
    .line 610
    if-eqz p1, :cond_1f

    .line 611
    .line 612
    invoke-interface {p2, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 613
    .line 614
    .line 615
    :cond_1f
    iget-object p0, p0, Lnlk;->e:Lnod;

    .line 616
    .line 617
    if-eqz p0, :cond_20

    .line 618
    .line 619
    invoke-interface {p2, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 620
    .line 621
    .line 622
    :cond_20
    new-instance p0, Ljava/util/ArrayList;

    .line 623
    .line 624
    invoke-direct {p0, p2}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 625
    .line 626
    .line 627
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 628
    .line 629
    .line 630
    move-result-object p1

    .line 631
    new-instance p2, Lnny;

    .line 632
    .line 633
    invoke-direct {p2, p0}, Lnny;-><init>(Ljava/util/List;)V

    .line 634
    .line 635
    .line 636
    const-string p0, "DisplayWidgetTooltipNotification.notify->NotificationCenter.notify"

    .line 637
    .line 638
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 639
    .line 640
    .line 641
    :try_start_0
    invoke-virtual {p1, p2}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 642
    .line 643
    .line 644
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 645
    .line 646
    .line 647
    goto :goto_6

    .line 648
    :catchall_0
    move-exception p0

    .line 649
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 650
    .line 651
    .line 652
    throw p0

    .line 653
    :cond_21
    iget-boolean p1, p0, Leyj;->o:Z

    .line 654
    .line 655
    if-eqz p1, :cond_22

    .line 656
    .line 657
    invoke-direct {p0}, Leyj;->x()V

    .line 658
    .line 659
    .line 660
    iput-boolean v0, p0, Leyj;->o:Z

    .line 661
    .line 662
    :cond_22
    :goto_6
    return-void
.end method

.method final c(Z)I
    .locals 3

    .line 1
    invoke-direct {p0}, Leyj;->v()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget-boolean v1, p0, Leyj;->f:Z

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    iget v1, p0, Leyj;->g:I

    .line 11
    .line 12
    if-ge v1, v0, :cond_0

    .line 13
    .line 14
    if-eqz p1, :cond_1

    .line 15
    .line 16
    add-int/lit8 v0, v0, 0x1

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    move v0, v2

    .line 20
    :cond_1
    :goto_0
    if-lez v0, :cond_2

    .line 21
    .line 22
    iget-object p0, p0, Leyj;->b:Lpnj;

    .line 23
    .line 24
    invoke-interface {p0, v0, v2}, Lpnj;->i(IZ)V

    .line 25
    .line 26
    .line 27
    :cond_2
    return v0
.end method

.method public final synthetic close()V
    .locals 0

    .line 1
    return-void
.end method

.method public final e(JJ)V
    .locals 0

    .line 1
    return-void
.end method

.method public final eO()Lpvz;
    .locals 0

    .line 1
    iget-object p0, p0, Leyj;->b:Lpnj;

    .line 2
    .line 3
    invoke-interface {p0}, Lpnj;->eO()Lpvz;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final eP()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Leyj;->D:Z

    .line 3
    .line 4
    invoke-direct {p0}, Leyj;->z()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final eT(Lqgi;)V
    .locals 1

    .line 1
    sget-object v0, Lqgi;->d:Lqgi;

    .line 2
    .line 3
    if-ne p1, v0, :cond_0

    .line 4
    .line 5
    iget-object p1, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    const/4 p1, 0x1

    .line 10
    iput-boolean p1, p0, Leyj;->o:Z

    .line 11
    .line 12
    iget-object v0, p0, Leyj;->b:Lpnj;

    .line 13
    .line 14
    invoke-direct {p0}, Leyj;->v()I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    add-int/2addr p0, p1

    .line 19
    invoke-interface {v0, p0, p1}, Lpnj;->i(IZ)V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void
.end method

.method public final f(Landroid/view/View;Lqgi;)V
    .locals 1

    .line 1
    sget-object v0, Lqgi;->d:Lqgi;

    .line 2
    .line 3
    if-ne p2, v0, :cond_1

    .line 4
    .line 5
    const v0, 0x7f0b2a6e

    .line 6
    .line 7
    .line 8
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    iput-object v0, p0, Leyj;->r:Landroid/view/View;

    .line 13
    .line 14
    invoke-direct {p0, p1, p2}, Leyj;->B(Landroid/view/View;Lqgi;)V

    .line 15
    .line 16
    .line 17
    iget-object p1, p0, Leyj;->r:Landroid/view/View;

    .line 18
    .line 19
    if-eqz p1, :cond_0

    .line 20
    .line 21
    const p2, 0x7f0b2916

    .line 22
    .line 23
    .line 24
    invoke-virtual {p1, p2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    iput-object p1, p0, Leyj;->s:Landroid/view/View;

    .line 29
    .line 30
    :cond_0
    invoke-direct {p0}, Leyj;->w()V

    .line 31
    .line 32
    .line 33
    :cond_1
    return-void
.end method

.method public final fa(Lojj;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final fb(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)V
    .locals 1

    .line 1
    iget-object p2, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->b:Lqgi;

    .line 2
    .line 3
    sget-object v0, Lqgi;->a:Lqgi;

    .line 4
    .line 5
    if-ne p2, v0, :cond_0

    .line 6
    .line 7
    const v0, 0x7f0b2918

    .line 8
    .line 9
    .line 10
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    iput-object v0, p0, Leyj;->r:Landroid/view/View;

    .line 15
    .line 16
    invoke-direct {p0, p1, p2}, Leyj;->B(Landroid/view/View;Lqgi;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method public final fc(Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)V
    .locals 0

    .line 1
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->b:Lqgi;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Leyj;->t(Lqgi;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic i(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public j(Lojj;)Z
    .locals 9

    .line 1
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_12

    .line 7
    .line 8
    iget v2, v0, Lqey;->c:I

    .line 9
    .line 10
    const/16 v3, -0x2800

    .line 11
    .line 12
    if-ne v2, v3, :cond_1

    .line 13
    .line 14
    iget-object v2, v0, Lqey;->e:Ljava/lang/Object;

    .line 15
    .line 16
    instance-of v4, v2, Ljava/lang/Boolean;

    .line 17
    .line 18
    if-eqz v4, :cond_0

    .line 19
    .line 20
    check-cast v2, Ljava/lang/Boolean;

    .line 21
    .line 22
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    iput-boolean v2, p0, Leyj;->C:Z

    .line 27
    .line 28
    :cond_0
    move v2, v3

    .line 29
    :cond_1
    iget-object v3, p0, Leyj;->t:Lqgi;

    .line 30
    .line 31
    sget-object v4, Lqgi;->d:Lqgi;

    .line 32
    .line 33
    const/4 v5, 0x1

    .line 34
    if-ne v3, v4, :cond_6

    .line 35
    .line 36
    const/16 v3, 0x39

    .line 37
    .line 38
    const/16 v6, 0x3a

    .line 39
    .line 40
    if-eq v2, v3, :cond_2

    .line 41
    .line 42
    if-ne v2, v6, :cond_6

    .line 43
    .line 44
    :cond_2
    iput-boolean v1, p0, Leyj;->B:Z

    .line 45
    .line 46
    iget-object v3, p1, Lojj;->a:Lqdz;

    .line 47
    .line 48
    sget-object v7, Lqdz;->a:Lqdz;

    .line 49
    .line 50
    if-ne v3, v7, :cond_4

    .line 51
    .line 52
    if-ne v2, v6, :cond_4

    .line 53
    .line 54
    iget-object v3, p1, Lojj;->u:Landroid/view/KeyEvent;

    .line 55
    .line 56
    if-eqz v3, :cond_4

    .line 57
    .line 58
    const/16 v6, 0x8

    .line 59
    .line 60
    :goto_0
    const/16 v7, 0x10

    .line 61
    .line 62
    if-gt v6, v7, :cond_4

    .line 63
    .line 64
    invoke-virtual {v3}, Landroid/view/KeyEvent;->getKeyCharacterMap()Landroid/view/KeyCharacterMap;

    .line 65
    .line 66
    .line 67
    move-result-object v7

    .line 68
    invoke-virtual {v3}, Landroid/view/KeyEvent;->getMetaState()I

    .line 69
    .line 70
    .line 71
    move-result v8

    .line 72
    invoke-virtual {v7, v6, v8}, Landroid/view/KeyCharacterMap;->get(II)I

    .line 73
    .line 74
    .line 75
    move-result v7

    .line 76
    if-eqz v7, :cond_3

    .line 77
    .line 78
    iput-boolean v5, p0, Leyj;->B:Z

    .line 79
    .line 80
    goto :goto_1

    .line 81
    :cond_3
    add-int/lit8 v6, v6, 0x1

    .line 82
    .line 83
    goto :goto_0

    .line 84
    :cond_4
    :goto_1
    iget-object v3, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 85
    .line 86
    if-eqz v3, :cond_6

    .line 87
    .line 88
    invoke-direct {p0}, Leyj;->E()Z

    .line 89
    .line 90
    .line 91
    move-result v3

    .line 92
    if-eqz v3, :cond_5

    .line 93
    .line 94
    iget-boolean v3, p0, Leyj;->B:Z

    .line 95
    .line 96
    if-nez v3, :cond_5

    .line 97
    .line 98
    move v3, v5

    .line 99
    goto :goto_2

    .line 100
    :cond_5
    move v3, v1

    .line 101
    :goto_2
    iget-boolean v6, p0, Leyj;->A:Z

    .line 102
    .line 103
    if-eq v6, v3, :cond_6

    .line 104
    .line 105
    iput-boolean v3, p0, Leyj;->A:Z

    .line 106
    .line 107
    iget-object v6, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 108
    .line 109
    invoke-virtual {v6, v3}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->m(Z)V

    .line 110
    .line 111
    .line 112
    if-eqz v3, :cond_6

    .line 113
    .line 114
    iget-object v3, p0, Leyj;->m:Lnlk;

    .line 115
    .line 116
    if-eqz v3, :cond_6

    .line 117
    .line 118
    invoke-virtual {v3}, Lnlk;->a()V

    .line 119
    .line 120
    .line 121
    :cond_6
    iget-object v3, p1, Lojj;->a:Lqdz;

    .line 122
    .line 123
    sget-object v6, Lqdz;->i:Lqdz;

    .line 124
    .line 125
    const/16 v7, -0x2712

    .line 126
    .line 127
    if-ne v3, v6, :cond_8

    .line 128
    .line 129
    invoke-static {v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->O(Lqey;)Z

    .line 130
    .line 131
    .line 132
    move-result p1

    .line 133
    if-eqz p1, :cond_12

    .line 134
    .line 135
    iget-object p1, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 136
    .line 137
    if-eqz p1, :cond_12

    .line 138
    .line 139
    iget-object p1, p0, Leyj;->d:Landroid/view/View;

    .line 140
    .line 141
    if-eqz p1, :cond_12

    .line 142
    .line 143
    invoke-virtual {p1}, Landroid/view/View;->getVisibility()I

    .line 144
    .line 145
    .line 146
    move-result p1

    .line 147
    if-nez p1, :cond_12

    .line 148
    .line 149
    invoke-direct {p0}, Leyj;->E()Z

    .line 150
    .line 151
    .line 152
    move-result p1

    .line 153
    if-eqz p1, :cond_12

    .line 154
    .line 155
    iget-object p1, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 156
    .line 157
    iget v2, p1, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->f:I

    .line 158
    .line 159
    const/4 v3, 0x0

    .line 160
    if-eqz v2, :cond_7

    .line 161
    .line 162
    invoke-static {v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->O(Lqey;)Z

    .line 163
    .line 164
    .line 165
    move-result v2

    .line 166
    if-eqz v2, :cond_7

    .line 167
    .line 168
    invoke-virtual {p1, v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->y(Lqey;)I

    .line 169
    .line 170
    .line 171
    move-result v0

    .line 172
    if-ltz v0, :cond_7

    .line 173
    .line 174
    iget v2, p1, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->g:I

    .line 175
    .line 176
    if-ne v0, v2, :cond_7

    .line 177
    .line 178
    invoke-virtual {p1, v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->C(I)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 179
    .line 180
    .line 181
    move-result-object p1

    .line 182
    goto :goto_3

    .line 183
    :cond_7
    move-object p1, v3

    .line 184
    :goto_3
    if-eqz p1, :cond_12

    .line 185
    .line 186
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->e:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 187
    .line 188
    invoke-static {p1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->z(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)Lozm;

    .line 189
    .line 190
    .line 191
    move-result-object p1

    .line 192
    if-eqz p1, :cond_12

    .line 193
    .line 194
    if-eqz v0, :cond_12

    .line 195
    .line 196
    iget-object v1, p0, Leyj;->b:Lpnj;

    .line 197
    .line 198
    new-instance v2, Lqey;

    .line 199
    .line 200
    invoke-static {}, Ltoi;->a()Lwcx;

    .line 201
    .line 202
    .line 203
    move-result-object v4

    .line 204
    invoke-virtual {v4, p1}, Lwcx;->c(Lozm;)V

    .line 205
    .line 206
    .line 207
    sget-object p1, Ltoh;->e:Ltoh;

    .line 208
    .line 209
    iput-object p1, v4, Lwcx;->a:Ljava/lang/Object;

    .line 210
    .line 211
    invoke-virtual {v4}, Lwcx;->b()Ltoi;

    .line 212
    .line 213
    .line 214
    move-result-object p1

    .line 215
    const v4, 0x7fffffff

    .line 216
    .line 217
    .line 218
    invoke-direct {v2, v7, v3, p1, v4}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 219
    .line 220
    .line 221
    invoke-static {v2}, Lojj;->d(Lqey;)Lojj;

    .line 222
    .line 223
    .line 224
    move-result-object p1

    .line 225
    iput-object v0, p1, Lojj;->c:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 226
    .line 227
    iput-object p0, p1, Lojj;->l:Ljava/lang/Object;

    .line 228
    .line 229
    iget-object v0, p0, Leyj;->t:Lqgi;

    .line 230
    .line 231
    iput-object v0, p1, Lojj;->s:Lqgi;

    .line 232
    .line 233
    invoke-interface {v1, p1}, Lpnj;->fa(Lojj;)V

    .line 234
    .line 235
    .line 236
    invoke-direct {p0, v5}, Leyj;->C(Z)V

    .line 237
    .line 238
    .line 239
    goto/16 :goto_4

    .line 240
    .line 241
    :cond_8
    iget-boolean v3, p0, Leyj;->v:Z

    .line 242
    .line 243
    if-nez v3, :cond_9

    .line 244
    .line 245
    iget-object v3, v0, Lqey;->d:Lqex;

    .line 246
    .line 247
    sget-object v6, Lqex;->b:Lqex;

    .line 248
    .line 249
    if-eq v3, v6, :cond_a

    .line 250
    .line 251
    :cond_9
    const/16 v3, 0x43

    .line 252
    .line 253
    if-ne v2, v3, :cond_b

    .line 254
    .line 255
    :cond_a
    iput-boolean v5, p0, Leyj;->v:Z

    .line 256
    .line 257
    :cond_b
    const/16 v3, -0x272c

    .line 258
    .line 259
    if-ne v2, v3, :cond_c

    .line 260
    .line 261
    iput-boolean v5, p0, Leyj;->w:Z

    .line 262
    .line 263
    goto :goto_5

    .line 264
    :cond_c
    const/16 v3, -0x272d

    .line 265
    .line 266
    if-ne v2, v3, :cond_d

    .line 267
    .line 268
    iput-boolean v1, p0, Leyj;->w:Z

    .line 269
    .line 270
    goto :goto_5

    .line 271
    :cond_d
    if-ne v2, v7, :cond_e

    .line 272
    .line 273
    iget-object v0, v0, Lqey;->e:Ljava/lang/Object;

    .line 274
    .line 275
    instance-of v2, v0, Ltoi;

    .line 276
    .line 277
    if-eqz v2, :cond_12

    .line 278
    .line 279
    check-cast v0, Ltoi;

    .line 280
    .line 281
    invoke-static {}, Lmtq;->t()Z

    .line 282
    .line 283
    .line 284
    move-result v2

    .line 285
    if-eqz v2, :cond_12

    .line 286
    .line 287
    iget-object v0, v0, Ltoi;->b:Ltoh;

    .line 288
    .line 289
    sget-object v2, Ltoh;->a:Ltoh;

    .line 290
    .line 291
    if-ne v0, v2, :cond_12

    .line 292
    .line 293
    iget-object v0, p0, Leyj;->t:Lqgi;

    .line 294
    .line 295
    if-ne v0, v4, :cond_12

    .line 296
    .line 297
    iget-object p1, p1, Lojj;->s:Lqgi;

    .line 298
    .line 299
    if-ne p1, v4, :cond_12

    .line 300
    .line 301
    iput-boolean v5, p0, Leyj;->z:Z

    .line 302
    .line 303
    goto :goto_5

    .line 304
    :cond_e
    invoke-direct {p0}, Leyj;->E()Z

    .line 305
    .line 306
    .line 307
    move-result p1

    .line 308
    if-eqz p1, :cond_10

    .line 309
    .line 310
    invoke-static {v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->O(Lqey;)Z

    .line 311
    .line 312
    .line 313
    move-result p1

    .line 314
    if-eqz p1, :cond_10

    .line 315
    .line 316
    iget-object p0, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 317
    .line 318
    if-eqz p0, :cond_12

    .line 319
    .line 320
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->y(Lqey;)I

    .line 321
    .line 322
    .line 323
    move-result p1

    .line 324
    if-ltz p1, :cond_12

    .line 325
    .line 326
    iget v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->g:I

    .line 327
    .line 328
    if-eq p1, v0, :cond_12

    .line 329
    .line 330
    if-ltz v0, :cond_f

    .line 331
    .line 332
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->C(I)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 333
    .line 334
    .line 335
    move-result-object v0

    .line 336
    if-eqz v0, :cond_f

    .line 337
    .line 338
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setPressed(Z)V

    .line 339
    .line 340
    .line 341
    :cond_f
    iput p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->g:I

    .line 342
    .line 343
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->C(I)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 344
    .line 345
    .line 346
    move-result-object p0

    .line 347
    if-eqz p0, :cond_12

    .line 348
    .line 349
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getVisibility()I

    .line 350
    .line 351
    .line 352
    move-result p1

    .line 353
    if-nez p1, :cond_12

    .line 354
    .line 355
    invoke-virtual {p0, v5}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setPressed(Z)V

    .line 356
    .line 357
    .line 358
    goto :goto_4

    .line 359
    :cond_10
    const/16 p1, -0x27fd

    .line 360
    .line 361
    if-ne v2, p1, :cond_12

    .line 362
    .line 363
    iget-object p1, v0, Lqey;->e:Ljava/lang/Object;

    .line 364
    .line 365
    invoke-static {p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Z

    .line 366
    .line 367
    .line 368
    move-result v0

    .line 369
    if-eqz v0, :cond_11

    .line 370
    .line 371
    invoke-static {p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Ljava/util/function/Consumer;

    .line 372
    .line 373
    .line 374
    move-result-object p1

    .line 375
    iput-object p1, p0, Leyj;->E:Ljava/util/function/Consumer;

    .line 376
    .line 377
    :cond_11
    :goto_4
    move v1, v5

    .line 378
    :cond_12
    :goto_5
    return v1
.end method

.method public final k()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Leyj;->i:Ljava/util/List;

    .line 3
    .line 4
    iput-object v0, p0, Leyj;->j:Lozm;

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-boolean v0, p0, Leyj;->k:Z

    .line 8
    .line 9
    return-void
.end method

.method public final l()V
    .locals 3

    .line 1
    iget-object v0, p0, Leyj;->r:Landroid/view/View;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/view/View;->getMeasuredHeight()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/high16 v1, 0x40000000    # 2.0f

    .line 8
    .line 9
    invoke-static {v0, v1}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    iget-object v2, p0, Leyj;->r:Landroid/view/View;

    .line 14
    .line 15
    invoke-virtual {v2}, Landroid/view/View;->getMeasuredWidth()I

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    invoke-static {v2, v1}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    iget-object p0, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 24
    .line 25
    invoke-virtual {p0, v1, v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->measure(II)V

    .line 26
    .line 27
    .line 28
    return-void
.end method

.method public final m(Lqgi;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Leyj;->t:Lqgi;

    .line 2
    .line 3
    if-ne p1, p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final o()Landroid/animation/Animator;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final synthetic p()Landroid/animation/Animator;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final q()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Leyj;->D:Z

    .line 3
    .line 4
    invoke-direct {p0}, Leyj;->w()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final s()V
    .locals 2

    .line 1
    iget-object v0, p0, Leyj;->e:Lfam;

    .line 2
    .line 3
    iget-object v1, v0, Lfam;->b:Lcom/google/android/libraries/inputmethod/keyboard/widget/ScrollableCandidatesHolderView;

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    invoke-interface {v1}, Ltod;->a()I

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-lez v1, :cond_0

    .line 12
    .line 13
    iget-object p0, p0, Leyj;->t:Lqgi;

    .line 14
    .line 15
    invoke-virtual {v0, p0}, Lfam;->h(Lqgi;)Z

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    iget-object v0, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 20
    .line 21
    if-eqz v0, :cond_1

    .line 22
    .line 23
    iget v0, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->f:I

    .line 24
    .line 25
    if-lez v0, :cond_1

    .line 26
    .line 27
    invoke-direct {p0}, Leyj;->F()V

    .line 28
    .line 29
    .line 30
    :cond_1
    :goto_0
    return-void
.end method

.method public final t(Lqgi;)V
    .locals 2

    .line 1
    iget-object v0, p0, Leyj;->t:Lqgi;

    .line 2
    .line 3
    if-ne p1, v0, :cond_2

    .line 4
    .line 5
    iget-boolean p1, p0, Leyj;->D:Z

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    invoke-direct {p0}, Leyj;->z()V

    .line 10
    .line 11
    .line 12
    :cond_0
    iget-object p1, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    if-eqz p1, :cond_1

    .line 16
    .line 17
    iput-object v0, p1, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->e:Ltoc;

    .line 18
    .line 19
    const/4 v1, 0x0

    .line 20
    invoke-virtual {p1, v1}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->m(Z)V

    .line 21
    .line 22
    .line 23
    :cond_1
    iput-object v0, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 24
    .line 25
    iput-object v0, p0, Leyj;->r:Landroid/view/View;

    .line 26
    .line 27
    iput-object v0, p0, Leyj;->s:Landroid/view/View;

    .line 28
    .line 29
    iput-object v0, p0, Leyj;->d:Landroid/view/View;

    .line 30
    .line 31
    iget-object p0, p0, Leyj;->e:Lfam;

    .line 32
    .line 33
    invoke-virtual {p0}, Lfam;->f()V

    .line 34
    .line 35
    .line 36
    :cond_2
    return-void
.end method

.method public final u()Z
    .locals 1

    .line 1
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 2
    .line 3
    iget-object p0, p0, Leyj;->x:Ljava/lang/Boolean;

    .line 4
    .line 5
    invoke-virtual {v0, p0}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method
