.class public final Leya;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpnk;
.implements Lpvv;
.implements Lpqa;


# static fields
.field public static final a:Lqgi;

.field public static final b:I

.field static final c:Lomh;

.field static final d:Lomh;

.field private static final m:Lxhg;


# instance fields
.field public final e:Lpnj;

.field public final f:Lpop;

.field public g:Lfas;

.field public h:Z

.field public i:Z

.field public j:Z

.field public k:Z

.field l:Lycd;

.field private n:Lpqb;

.field private o:I


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/latin/keyboard/AccessoryCandidatesViewController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Leya;->m:Lxhg;

    .line 8
    .line 9
    sget-object v0, Lqgi;->c:Lqgi;

    .line 10
    .line 11
    sput-object v0, Leya;->a:Lqgi;

    .line 12
    .line 13
    const v0, 0x7f0b00bb

    .line 14
    .line 15
    .line 16
    sput v0, Leya;->b:I

    .line 17
    .line 18
    const-string v0, "show_auto_correction_floating_candidates_delay_ms"

    .line 19
    .line 20
    const-wide/16 v1, 0x1f4

    .line 21
    .line 22
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    sput-object v0, Leya;->c:Lomh;

    .line 27
    .line 28
    const-string v0, "show_revert_auto_correction_floating_candidates_delay_ms"

    .line 29
    .line 30
    const-wide/16 v1, 0xc8

    .line 31
    .line 32
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    sput-object v0, Leya;->d:Lomh;

    .line 37
    .line 38
    return-void
.end method

.method public constructor <init>(Lpnj;Lpop;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Leya;->e:Lpnj;

    .line 5
    .line 6
    iput-object p2, p0, Leya;->f:Lpop;

    .line 7
    .line 8
    invoke-virtual {p2}, Lpop;->a()Landroid/view/View;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-direct {p0, p1}, Leya;->v(Landroid/view/View;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method private final u()V
    .locals 2

    .line 1
    iget-object v0, p0, Leya;->l:Lycd;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Lycd;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Leya;->l:Lycd;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method private final v(Landroid/view/View;)V
    .locals 5

    .line 1
    const v0, 0x7f0b00bb

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    const-string v1, "initCandidatesArea"

    .line 9
    .line 10
    const-string v2, "com/google/android/apps/inputmethod/latin/keyboard/AccessoryCandidatesViewController"

    .line 11
    .line 12
    const-string v3, "AccessoryCandidatesViewController.java"

    .line 13
    .line 14
    if-nez p1, :cond_0

    .line 15
    .line 16
    sget-object p0, Leya;->m:Lxhg;

    .line 17
    .line 18
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    check-cast p0, Lxhd;

    .line 23
    .line 24
    const/16 p1, 0x73

    .line 25
    .line 26
    invoke-interface {p0, v2, v1, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    check-cast p0, Lxhd;

    .line 31
    .line 32
    const-string p1, "No candidates holder in the view."

    .line 33
    .line 34
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    goto :goto_1

    .line 38
    :cond_0
    move-object v4, p1

    .line 39
    check-cast v4, Lfas;

    .line 40
    .line 41
    iput-object v4, p0, Leya;->g:Lfas;

    .line 42
    .line 43
    if-nez v4, :cond_1

    .line 44
    .line 45
    sget-object p0, Leya;->m:Lxhg;

    .line 46
    .line 47
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    check-cast p0, Lxhd;

    .line 52
    .line 53
    const/16 p1, 0x79

    .line 54
    .line 55
    invoke-interface {p0, v2, v1, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    check-cast p0, Lxhd;

    .line 60
    .line 61
    const-string p1, "No FixedCountCandidatesHolder in the view."

    .line 62
    .line 63
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    goto :goto_1

    .line 67
    :cond_1
    invoke-direct {p0, v4}, Leya;->w(Lfas;)V

    .line 68
    .line 69
    .line 70
    iget-object v1, p0, Leya;->g:Lfas;

    .line 71
    .line 72
    invoke-interface {v1}, Lfas;->b()I

    .line 73
    .line 74
    .line 75
    move-result v1

    .line 76
    iput v1, p0, Leya;->o:I

    .line 77
    .line 78
    invoke-virtual {p1}, Landroid/view/View;->getVisibility()I

    .line 79
    .line 80
    .line 81
    move-result v1

    .line 82
    const/4 v2, 0x1

    .line 83
    if-nez v1, :cond_2

    .line 84
    .line 85
    move v1, v2

    .line 86
    goto :goto_0

    .line 87
    :cond_2
    const/4 v1, 0x0

    .line 88
    :goto_0
    iput-boolean v1, p0, Leya;->h:Z

    .line 89
    .line 90
    invoke-virtual {p1, v2}, Landroid/view/View;->setClipToOutline(Z)V

    .line 91
    .line 92
    .line 93
    iget-object p1, p0, Leya;->e:Lpnj;

    .line 94
    .line 95
    invoke-interface {p1}, Lpnj;->eO()Lpvz;

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    sget-object v1, Leya;->a:Lqgi;

    .line 100
    .line 101
    new-instance v3, Lkoc;

    .line 102
    .line 103
    invoke-direct {v3, p0, v2}, Lkoc;-><init>(Leya;I)V

    .line 104
    .line 105
    .line 106
    invoke-interface {p1, v1, v0, v3}, Lpvz;->i(Lqgi;ILpvv;)Z

    .line 107
    .line 108
    .line 109
    :goto_1
    return-void
.end method

.method private final w(Lfas;)V
    .locals 1

    .line 1
    iget-object v0, p0, Leya;->n:Lpqb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, v0, Lpqb;->c:Lton;

    .line 6
    .line 7
    invoke-virtual {v0, p1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_1

    .line 12
    .line 13
    :cond_0
    new-instance v0, Lpqb;

    .line 14
    .line 15
    invoke-direct {v0, p1}, Lpqb;-><init>(Lton;)V

    .line 16
    .line 17
    .line 18
    iput-object p0, v0, Lpqb;->b:Lpqa;

    .line 19
    .line 20
    invoke-virtual {v0}, Lpqb;->b()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Leya;->n:Lpqb;

    .line 24
    .line 25
    :cond_1
    return-void
.end method

.method private final x()Z
    .locals 3

    .line 1
    iget-boolean v0, p0, Leya;->h:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    const/4 v0, 0x1

    .line 7
    invoke-direct {p0, v0}, Leya;->y(Z)Z

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    if-eqz v2, :cond_0

    .line 12
    .line 13
    iput-boolean v1, p0, Leya;->h:Z

    .line 14
    .line 15
    :cond_0
    move v1, v0

    .line 16
    :cond_1
    return v1
.end method

.method private final y(Z)Z
    .locals 6

    .line 1
    iget-object v0, p0, Leya;->e:Lpnj;

    .line 2
    .line 3
    invoke-interface {v0}, Lpnj;->eO()Lpvz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sget-object v1, Leya;->a:Lqgi;

    .line 8
    .line 9
    const/4 v3, 0x0

    .line 10
    const/4 v4, 0x1

    .line 11
    const v2, 0x7f0b00bb

    .line 12
    .line 13
    .line 14
    move v5, p1

    .line 15
    invoke-interface/range {v0 .. v5}, Lpvz;->g(Lqgi;IZZZ)Z

    .line 16
    .line 17
    .line 18
    move-result p1

    .line 19
    if-eqz p1, :cond_0

    .line 20
    .line 21
    iget-object v0, p0, Leya;->g:Lfas;

    .line 22
    .line 23
    instance-of v1, v0, Landroid/view/View;

    .line 24
    .line 25
    if-eqz v1, :cond_0

    .line 26
    .line 27
    check-cast v0, Landroid/view/View;

    .line 28
    .line 29
    invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    instance-of v1, v0, Lcom/google/android/libraries/inputmethod/widgets/ManagedFrameLayout;

    .line 34
    .line 35
    if-eqz v1, :cond_0

    .line 36
    .line 37
    check-cast v0, Lcom/google/android/libraries/inputmethod/widgets/ManagedFrameLayout;

    .line 38
    .line 39
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/ManagedFrameLayout;->f()Z

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    if-eqz v0, :cond_0

    .line 44
    .line 45
    iget-object p0, p0, Leya;->f:Lpop;

    .line 46
    .line 47
    invoke-virtual {p0}, Lpop;->c()V

    .line 48
    .line 49
    .line 50
    const/4 p1, 0x1

    .line 51
    :cond_0
    return p1
.end method


# virtual methods
.method public final a(Z)I
    .locals 2

    .line 1
    invoke-direct {p0}, Leya;->u()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    if-nez p1, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Leya;->c()V

    .line 8
    .line 9
    .line 10
    invoke-direct {p0}, Leya;->x()Z

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iget p1, p0, Leya;->o:I

    .line 15
    .line 16
    add-int/lit8 p1, p1, 0x1

    .line 17
    .line 18
    iget-object v1, p0, Leya;->e:Lpnj;

    .line 19
    .line 20
    invoke-interface {v1, p1, v0}, Lpnj;->i(IZ)V

    .line 21
    .line 22
    .line 23
    iget p0, p0, Leya;->o:I

    .line 24
    .line 25
    add-int/lit8 v0, p0, 0x1

    .line 26
    .line 27
    :goto_0
    return v0
.end method

.method public final b(Ljava/util/List;Lozm;Z)V
    .locals 2

    .line 1
    if-eqz p1, :cond_5

    .line 2
    .line 3
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result p2

    .line 7
    if-nez p2, :cond_5

    .line 8
    .line 9
    new-instance p2, Ljava/util/ArrayList;

    .line 10
    .line 11
    invoke-direct {p2}, Ljava/util/ArrayList;-><init>()V

    .line 12
    .line 13
    .line 14
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    :goto_0
    iget p3, p0, Leya;->o:I

    .line 19
    .line 20
    if-lez p3, :cond_2

    .line 21
    .line 22
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 23
    .line 24
    .line 25
    move-result p3

    .line 26
    if-eqz p3, :cond_2

    .line 27
    .line 28
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object p3

    .line 32
    check-cast p3, Lozm;

    .line 33
    .line 34
    iget-boolean v0, p0, Leya;->i:Z

    .line 35
    .line 36
    if-eqz v0, :cond_0

    .line 37
    .line 38
    iget-boolean v0, p3, Lozm;->g:Z

    .line 39
    .line 40
    if-eqz v0, :cond_1

    .line 41
    .line 42
    invoke-interface {p2, p3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    goto :goto_1

    .line 46
    :cond_0
    iget-boolean v0, p3, Lozm;->h:Z

    .line 47
    .line 48
    if-eqz v0, :cond_1

    .line 49
    .line 50
    invoke-interface {p2, p3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 51
    .line 52
    .line 53
    goto :goto_1

    .line 54
    :cond_1
    goto :goto_0

    .line 55
    :cond_2
    :goto_1
    sget-object p1, Lnqi;->b:Lnqi;

    .line 56
    .line 57
    new-instance p3, Leqe;

    .line 58
    .line 59
    const/4 v0, 0x2

    .line 60
    invoke-direct {p3, p0, p2, v0}, Leqe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 61
    .line 62
    .line 63
    iget-boolean p2, p0, Leya;->i:Z

    .line 64
    .line 65
    if-eqz p2, :cond_3

    .line 66
    .line 67
    sget-object p2, Leya;->c:Lomh;

    .line 68
    .line 69
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object p2

    .line 73
    check-cast p2, Ljava/lang/Long;

    .line 74
    .line 75
    invoke-virtual {p2}, Ljava/lang/Long;->longValue()J

    .line 76
    .line 77
    .line 78
    move-result-wide v0

    .line 79
    goto :goto_2

    .line 80
    :cond_3
    iget-boolean p2, p0, Leya;->j:Z

    .line 81
    .line 82
    if-eqz p2, :cond_4

    .line 83
    .line 84
    sget-object p2, Leya;->d:Lomh;

    .line 85
    .line 86
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object p2

    .line 90
    check-cast p2, Ljava/lang/Long;

    .line 91
    .line 92
    invoke-virtual {p2}, Ljava/lang/Long;->longValue()J

    .line 93
    .line 94
    .line 95
    move-result-wide v0

    .line 96
    goto :goto_2

    .line 97
    :cond_4
    const-wide/16 v0, 0x0

    .line 98
    .line 99
    :goto_2
    sget-object p2, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 100
    .line 101
    invoke-interface {p1, p3, v0, v1, p2}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 102
    .line 103
    .line 104
    move-result-object p1

    .line 105
    iput-object p1, p0, Leya;->l:Lycd;

    .line 106
    .line 107
    :cond_5
    return-void
.end method

.method public final c()V
    .locals 0

    .line 1
    iget-object p0, p0, Leya;->g:Lfas;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Lfas;->l()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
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

.method public final eP()V
    .locals 2

    .line 1
    invoke-direct {p0}, Leya;->u()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Leya;->c()V

    .line 5
    .line 6
    .line 7
    iget-boolean v0, p0, Leya;->h:Z

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    invoke-direct {p0, v0}, Leya;->y(Z)Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    iput-boolean v0, p0, Leya;->h:Z

    .line 19
    .line 20
    :cond_0
    iget-object p0, p0, Leya;->f:Lpop;

    .line 21
    .line 22
    if-eqz p0, :cond_1

    .line 23
    .line 24
    invoke-virtual {p0}, Lpop;->e()V

    .line 25
    .line 26
    .line 27
    :cond_1
    return-void
.end method

.method public final synthetic eT(Lqgi;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic f(Landroid/view/View;Lqgi;)V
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
    sget-object v0, Leya;->a:Lqgi;

    .line 4
    .line 5
    if-ne p2, v0, :cond_0

    .line 6
    .line 7
    invoke-direct {p0, p1}, Leya;->v(Landroid/view/View;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final fc(Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)V
    .locals 1

    .line 1
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->b:Lqgi;

    .line 2
    .line 3
    sget-object v0, Leya;->a:Lqgi;

    .line 4
    .line 5
    if-ne p1, v0, :cond_0

    .line 6
    .line 7
    const/4 p1, 0x0

    .line 8
    iput-object p1, p0, Leya;->g:Lfas;

    .line 9
    .line 10
    iput-object p1, p0, Leya;->n:Lpqb;

    .line 11
    .line 12
    iget-object p0, p0, Leya;->e:Lpnj;

    .line 13
    .line 14
    invoke-interface {p0}, Lpnj;->eO()Lpvz;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    const p1, 0x7f0b00bb

    .line 19
    .line 20
    .line 21
    invoke-interface {p0, v0, p1}, Lpvz;->k(Lqgi;I)V

    .line 22
    .line 23
    .line 24
    :cond_0
    return-void
.end method

.method public final synthetic i(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public final j(Lojj;)Z
    .locals 2

    .line 1
    iget-object v0, p0, Leya;->g:Lfas;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-boolean v0, p0, Leya;->h:Z

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Leya;->f:Lpop;

    .line 10
    .line 11
    iget v0, v0, Lpop;->e:I

    .line 12
    .line 13
    const/4 v1, 0x2

    .line 14
    if-ne v0, v1, :cond_0

    .line 15
    .line 16
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    if-eqz v0, :cond_0

    .line 21
    .line 22
    iget-object v1, p0, Leya;->g:Lfas;

    .line 23
    .line 24
    invoke-direct {p0, v1}, Leya;->w(Lfas;)V

    .line 25
    .line 26
    .line 27
    iget-object p0, p0, Leya;->n:Lpqb;

    .line 28
    .line 29
    iget p1, p1, Lojj;->h:I

    .line 30
    .line 31
    invoke-virtual {p0, v0, p1}, Lpqb;->a(Lqey;I)Z

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    goto :goto_0

    .line 36
    :cond_0
    const/4 p0, 0x0

    .line 37
    :goto_0
    return p0
.end method

.method public final k()Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Leya;->c()V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Leya;->x()Z

    .line 5
    .line 6
    .line 7
    move-result p0

    .line 8
    return p0
.end method

.method public final l()Z
    .locals 0

    .line 1
    iget-object p0, p0, Leya;->f:Lpop;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpop;->h()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final m(Lqgi;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final n(Lozm;I)V
    .locals 3

    .line 1
    invoke-virtual {p0}, Leya;->k()Z

    .line 2
    .line 3
    .line 4
    new-instance p2, Lqey;

    .line 5
    .line 6
    invoke-static {}, Ltoi;->a()Lwcx;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    invoke-virtual {v0, p1}, Lwcx;->c(Lozm;)V

    .line 11
    .line 12
    .line 13
    sget-object p1, Ltoh;->b:Ltoh;

    .line 14
    .line 15
    iput-object p1, v0, Lwcx;->a:Ljava/lang/Object;

    .line 16
    .line 17
    invoke-virtual {v0}, Lwcx;->b()Ltoi;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    const v0, 0x7fffffff

    .line 22
    .line 23
    .line 24
    const/16 v1, -0x2712

    .line 25
    .line 26
    const/4 v2, 0x0

    .line 27
    invoke-direct {p2, v1, v2, p1, v0}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 28
    .line 29
    .line 30
    invoke-static {p2}, Lojj;->d(Lqey;)Lojj;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    iput-object p0, p1, Lojj;->l:Ljava/lang/Object;

    .line 35
    .line 36
    sget-object p2, Leya;->a:Lqgi;

    .line 37
    .line 38
    iput-object p2, p1, Lojj;->s:Lqgi;

    .line 39
    .line 40
    iget-object p0, p0, Leya;->e:Lpnj;

    .line 41
    .line 42
    invoke-interface {p0, p1}, Lpnj;->fa(Lojj;)V

    .line 43
    .line 44
    .line 45
    return-void
.end method

.method public final synthetic o()Landroid/animation/Animator;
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
    .locals 0

    .line 1
    iget-object p0, p0, Leya;->f:Lpop;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lpop;->d()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final synthetic s()V
    .locals 0

    .line 1
    return-void
.end method

.method public final t()V
    .locals 0

    .line 1
    return-void
.end method
