.class public final Lpdb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;
.implements Lojl;


# static fields
.field private static final E:Lxhg;

.field private static final F:Landroid/graphics/Typeface;


# instance fields
.field public A:I

.field public B:I

.field public C:Z

.field public D:Landroid/view/inputmethod/TextAppearanceInfo;

.field private G:Lwze;

.field private H:Lwze;

.field private I:Lwze;

.field private final J:Landroid/view/View$OnTouchListener;

.field private final K:Ljava/lang/Runnable;

.field private final L:Landroid/graphics/Rect;

.field private final M:Lpnq;

.field private N:Z

.field private O:Z

.field private P:Z

.field private Q:Z

.field private R:Lozm;

.field private S:Landroid/view/View;

.field private T:I

.field private U:Lpdn;

.field private V:Landroid/view/View;

.field private W:J

.field private X:I

.field private Y:Lnzf;

.field private Z:Z

.field public final a:Ljava/lang/Runnable;

.field private aa:Ljava/lang/CharSequence;

.field private final ab:Lomf;

.field private final ac:Lomf;

.field private ad:Landroid/widget/FrameLayout;

.field private ae:Lqgi;

.field public final b:Landroid/os/Handler;

.field public final c:[I

.field public d:Landroid/content/Context;

.field public e:Lqzm;

.field public f:Z

.field public g:Lozm;

.field public h:Landroid/view/View;

.field public i:I

.field public j:Landroid/widget/TextView;

.field public k:Landroid/graphics/Rect;

.field public l:Landroid/graphics/Matrix;

.field public m:Z

.field public n:Ljava/lang/CharSequence;

.field public o:I

.field public p:I

.field public q:Z

.field public r:Z

.field public s:F

.field public t:Landroid/graphics/Typeface;

.field public u:Z

.field public v:Lpdn;

.field public w:Landroid/view/View;

.field public x:Landroid/view/View;

.field public final y:Lqxf;

.field public z:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/inlinesuggestion/InlineSuggestionCandidateViewController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lpdb;->E:Lxhg;

    .line 8
    .line 9
    sget-object v0, Landroid/graphics/Typeface;->DEFAULT:Landroid/graphics/Typeface;

    .line 10
    .line 11
    sput-object v0, Lpdb;->F:Landroid/graphics/Typeface;

    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Lpnq;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lxei;->b:Lwze;

    .line 5
    .line 6
    iput-object v0, p0, Lpdb;->G:Lwze;

    .line 7
    .line 8
    iput-object v0, p0, Lpdb;->H:Lwze;

    .line 9
    .line 10
    iput-object v0, p0, Lpdb;->I:Lwze;

    .line 11
    .line 12
    new-instance v0, Lpcz;

    .line 13
    .line 14
    invoke-direct {v0, p0}, Lpcz;-><init>(Lpdb;)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lpdb;->J:Landroid/view/View$OnTouchListener;

    .line 18
    .line 19
    new-instance v0, Lnuc;

    .line 20
    .line 21
    const/4 v1, 0x6

    .line 22
    invoke-direct {v0, p0, v1}, Lnuc;-><init>(Lpdb;I)V

    .line 23
    .line 24
    .line 25
    iput-object v0, p0, Lpdb;->K:Ljava/lang/Runnable;

    .line 26
    .line 27
    new-instance v0, Lnuc;

    .line 28
    .line 29
    const/4 v1, 0x7

    .line 30
    const/4 v2, 0x0

    .line 31
    invoke-direct {v0, p0, v1, v2}, Lnuc;-><init>(Lpdb;I[B)V

    .line 32
    .line 33
    .line 34
    iput-object v0, p0, Lpdb;->a:Ljava/lang/Runnable;

    .line 35
    .line 36
    new-instance v0, Landroid/os/Handler;

    .line 37
    .line 38
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    invoke-direct {v0, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 43
    .line 44
    .line 45
    iput-object v0, p0, Lpdb;->b:Landroid/os/Handler;

    .line 46
    .line 47
    new-instance v0, Landroid/graphics/Rect;

    .line 48
    .line 49
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 50
    .line 51
    .line 52
    iput-object v0, p0, Lpdb;->L:Landroid/graphics/Rect;

    .line 53
    .line 54
    const/4 v0, 0x2

    .line 55
    new-array v0, v0, [I

    .line 56
    .line 57
    iput-object v0, p0, Lpdb;->c:[I

    .line 58
    .line 59
    const/16 v0, 0x10

    .line 60
    .line 61
    iput v0, p0, Lpdb;->T:I

    .line 62
    .line 63
    const/high16 v0, -0x40800000    # -1.0f

    .line 64
    .line 65
    iput v0, p0, Lpdb;->s:F

    .line 66
    .line 67
    sget-object v0, Lpdb;->F:Landroid/graphics/Typeface;

    .line 68
    .line 69
    iput-object v0, p0, Lpdb;->t:Landroid/graphics/Typeface;

    .line 70
    .line 71
    new-instance v0, Lfhl;

    .line 72
    .line 73
    const/16 v1, 0x11

    .line 74
    .line 75
    invoke-direct {v0, p0, v1}, Lfhl;-><init>(Ljava/lang/Object;I)V

    .line 76
    .line 77
    .line 78
    iput-object v0, p0, Lpdb;->ab:Lomf;

    .line 79
    .line 80
    new-instance v0, Lfhl;

    .line 81
    .line 82
    const/16 v1, 0x12

    .line 83
    .line 84
    invoke-direct {v0, p0, v1}, Lfhl;-><init>(Ljava/lang/Object;I)V

    .line 85
    .line 86
    .line 87
    iput-object v0, p0, Lpdb;->ac:Lomf;

    .line 88
    .line 89
    iput-object p1, p0, Lpdb;->M:Lpnq;

    .line 90
    .line 91
    invoke-interface {p1}, Lpnq;->E()Lqxf;

    .line 92
    .line 93
    .line 94
    move-result-object p1

    .line 95
    iput-object p1, p0, Lpdb;->y:Lqxf;

    .line 96
    .line 97
    return-void
.end method

.method private final t(Z)V
    .locals 3

    .line 1
    iget-boolean v0, p0, Lpdb;->r:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object p1, p0, Lpdb;->w:Landroid/view/View;

    .line 6
    .line 7
    if-eqz p1, :cond_2

    .line 8
    .line 9
    invoke-virtual {p0}, Lpdb;->a()V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    if-eqz p1, :cond_1

    .line 14
    .line 15
    iget-object p1, p0, Lpdb;->b:Landroid/os/Handler;

    .line 16
    .line 17
    iget-object p0, p0, Lpdb;->a:Ljava/lang/Runnable;

    .line 18
    .line 19
    sget-object v0, Lpdc;->h:Lomh;

    .line 20
    .line 21
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    check-cast v1, Ljava/lang/Long;

    .line 26
    .line 27
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 28
    .line 29
    .line 30
    move-result-wide v1

    .line 31
    invoke-virtual {p1, p0, v1, v2}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 32
    .line 33
    .line 34
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_1
    const/4 p1, 0x0

    .line 39
    const/4 v0, 0x1

    .line 40
    const-string v1, "inline_suggestion_tooltip"

    .line 41
    .line 42
    invoke-static {v1, p1, v0}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {p0}, Lpdb;->a()V

    .line 46
    .line 47
    .line 48
    :cond_2
    :goto_0
    return-void
.end method

.method private final u()V
    .locals 6

    .line 1
    iget-object v0, p0, Lpdb;->y:Lqxf;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-direct {p0}, Lpdb;->y()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    iget-object v2, p0, Lpdb;->x:Landroid/view/View;

    .line 12
    .line 13
    if-eqz v2, :cond_0

    .line 14
    .line 15
    iget-object v1, p0, Lpdb;->k:Landroid/graphics/Rect;

    .line 16
    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    move-object v3, v1

    .line 20
    iget-object v1, p0, Lpdb;->h:Landroid/view/View;

    .line 21
    .line 22
    if-eqz v1, :cond_0

    .line 23
    .line 24
    iget v4, v3, Landroid/graphics/Rect;->left:I

    .line 25
    .line 26
    iget v5, p0, Lpdb;->i:I

    .line 27
    .line 28
    const/16 v3, 0x400

    .line 29
    .line 30
    invoke-interface/range {v0 .. v5}, Lqxf;->E(Landroid/view/View;Landroid/view/View;III)V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    iget-object v1, p0, Lpdb;->h:Landroid/view/View;

    .line 35
    .line 36
    invoke-interface {v0, v1}, Lqxf;->A(Landroid/view/View;)Z

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    if-eqz v1, :cond_1

    .line 41
    .line 42
    iget-object p0, p0, Lpdb;->h:Landroid/view/View;

    .line 43
    .line 44
    const/4 v1, 0x0

    .line 45
    const/4 v2, 0x1

    .line 46
    invoke-interface {v0, p0, v1, v2}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 47
    .line 48
    .line 49
    :cond_1
    :goto_0
    return-void
.end method

.method private final v(Lozm;)V
    .locals 3

    .line 1
    iput-object p1, p0, Lpdb;->R:Lozm;

    .line 2
    .line 3
    invoke-direct {p0}, Lpdb;->u()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lpdb;->j:Landroid/widget/TextView;

    .line 7
    .line 8
    if-eqz v0, :cond_4

    .line 9
    .line 10
    if-eqz p1, :cond_0

    .line 11
    .line 12
    iget-object p1, p1, Lozm;->a:Ljava/lang/CharSequence;

    .line 13
    .line 14
    if-nez p1, :cond_1

    .line 15
    .line 16
    :cond_0
    const-string p1, ""

    .line 17
    .line 18
    :cond_1
    invoke-virtual {v0}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    iget-object v1, p0, Lpdb;->aa:Ljava/lang/CharSequence;

    .line 23
    .line 24
    invoke-static {v0, v1}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    if-nez v1, :cond_2

    .line 29
    .line 30
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    if-nez v0, :cond_2

    .line 35
    .line 36
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    if-eqz v0, :cond_2

    .line 41
    .line 42
    iget-object v0, p0, Lpdb;->e:Lqzm;

    .line 43
    .line 44
    const/4 v1, 0x0

    .line 45
    const-string v2, "pref_key_inline_suggestion_rejected_count"

    .line 46
    .line 47
    invoke-virtual {v0, v2, v1}, Lcgm;->b(Ljava/lang/String;I)I

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    add-int/lit8 v0, v0, 0x1

    .line 52
    .line 53
    iget-object v1, p0, Lpdb;->e:Lqzm;

    .line 54
    .line 55
    invoke-virtual {v1, v2, v0}, Lcgm;->g(Ljava/lang/String;I)V

    .line 56
    .line 57
    .line 58
    :cond_2
    iget-boolean v0, p0, Lpdb;->m:Z

    .line 59
    .line 60
    if-eqz v0, :cond_3

    .line 61
    .line 62
    invoke-virtual {p0, p1}, Lpdb;->k(Ljava/lang/CharSequence;)V

    .line 63
    .line 64
    .line 65
    invoke-virtual {p0}, Lpdb;->p()V

    .line 66
    .line 67
    .line 68
    invoke-virtual {p0}, Lpdb;->o()V

    .line 69
    .line 70
    .line 71
    goto :goto_0

    .line 72
    :cond_3
    iput-object p1, p0, Lpdb;->n:Ljava/lang/CharSequence;

    .line 73
    .line 74
    :cond_4
    :goto_0
    invoke-virtual {p0}, Lpdb;->e()V

    .line 75
    .line 76
    .line 77
    return-void
.end method

.method private final w(Lozm;)Z
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_0

    .line 3
    .line 4
    iget-object p1, p1, Lozm;->a:Ljava/lang/CharSequence;

    .line 5
    .line 6
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 7
    .line 8
    .line 9
    move-result p1

    .line 10
    if-nez p1, :cond_0

    .line 11
    .line 12
    iget-object p1, p0, Lpdb;->k:Landroid/graphics/Rect;

    .line 13
    .line 14
    if-eqz p1, :cond_0

    .line 15
    .line 16
    iget-object v1, p0, Lpdb;->L:Landroid/graphics/Rect;

    .line 17
    .line 18
    iget p1, p1, Landroid/graphics/Rect;->left:I

    .line 19
    .line 20
    invoke-virtual {v1}, Landroid/graphics/Rect;->width()I

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    add-int/2addr p1, v1

    .line 25
    iget p0, p0, Lpdb;->o:I

    .line 26
    .line 27
    if-ge p1, p0, :cond_0

    .line 28
    .line 29
    const/4 v0, 0x1

    .line 30
    :cond_0
    return v0
.end method

.method private final x()Z
    .locals 2

    .line 1
    iget-boolean v0, p0, Lpdb;->O:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    iget-boolean v0, p0, Lpdb;->P:Z

    .line 7
    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    iget-boolean v0, p0, Lpdb;->Q:Z

    .line 11
    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    sget-object v0, Lpdc;->b:Lomh;

    .line 15
    .line 16
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    check-cast v0, Ljava/lang/Boolean;

    .line 21
    .line 22
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-eqz v0, :cond_0

    .line 27
    .line 28
    iget-boolean v0, p0, Lpdb;->f:Z

    .line 29
    .line 30
    if-eqz v0, :cond_0

    .line 31
    .line 32
    iget-boolean v0, p0, Lpdb;->N:Z

    .line 33
    .line 34
    if-eqz v0, :cond_0

    .line 35
    .line 36
    iget-object p0, p0, Lpdb;->M:Lpnq;

    .line 37
    .line 38
    invoke-interface {p0}, Lpnq;->y()Lpho;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    if-eqz v0, :cond_0

    .line 43
    .line 44
    invoke-interface {v0}, Lpho;->z()Z

    .line 45
    .line 46
    .line 47
    move-result v0

    .line 48
    if-eqz v0, :cond_0

    .line 49
    .line 50
    invoke-interface {p0}, Lpnq;->dB()Lmrd;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    invoke-interface {p0}, Lmrd;->t()Z

    .line 55
    .line 56
    .line 57
    move-result p0

    .line 58
    if-nez p0, :cond_0

    .line 59
    .line 60
    const/4 v1, 0x1

    .line 61
    :cond_0
    return v1
.end method

.method private final y()Z
    .locals 1

    .line 1
    invoke-direct {p0}, Lpdb;->x()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-boolean v0, p0, Lpdb;->q:Z

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Lpdb;->R:Lozm;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    iget-object p0, p0, Lpdb;->k:Landroid/graphics/Rect;

    .line 16
    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    const/4 p0, 0x1

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 p0, 0x0

    .line 22
    :goto_0
    return p0
.end method


# virtual methods
.method public final a()V
    .locals 4

    .line 1
    iget-object v0, p0, Lpdb;->y:Lqxf;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lpdb;->w:Landroid/view/View;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    const/4 v2, 0x1

    .line 10
    const/4 v3, 0x0

    .line 11
    invoke-interface {v0, v1, v3, v2}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 12
    .line 13
    .line 14
    iput-object v3, p0, Lpdb;->w:Landroid/view/View;

    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final b(Landroid/content/Context;)V
    .locals 3

    .line 1
    iput-object p1, p0, Lpdb;->d:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    iput-object p1, p0, Lpdb;->e:Lqzm;

    .line 8
    .line 9
    sget-object p1, Lpdc;->f:Lomh;

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Lpdb;->d(Lomh;)V

    .line 12
    .line 13
    .line 14
    iget-object v0, p0, Lpdb;->e:Lqzm;

    .line 15
    .line 16
    const-string v1, "pref_key_inline_suggestion_tooltip_shown_count"

    .line 17
    .line 18
    const/4 v2, 0x0

    .line 19
    invoke-virtual {v0, v1, v2}, Lcgm;->b(Ljava/lang/String;I)I

    .line 20
    .line 21
    .line 22
    iget-object v0, p0, Lpdb;->e:Lqzm;

    .line 23
    .line 24
    const-string v1, "pref_key_inline_suggestion_swipe_on_space_promo_tooltip_shown_count"

    .line 25
    .line 26
    invoke-virtual {v0, v1, v2}, Lcgm;->b(Ljava/lang/String;I)I

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    iput v0, p0, Lpdb;->A:I

    .line 31
    .line 32
    iget-object v0, p0, Lpdb;->e:Lqzm;

    .line 33
    .line 34
    const-string v1, "pref_key_inline_suggestion_swipe_on_space_animation_only_shown_count"

    .line 35
    .line 36
    invoke-virtual {v0, v1, v2}, Lcgm;->b(Ljava/lang/String;I)I

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    iput v0, p0, Lpdb;->B:I

    .line 41
    .line 42
    invoke-virtual {p0}, Lpdb;->c()V

    .line 43
    .line 44
    .line 45
    sget-object v0, Lpdc;->j:Lona;

    .line 46
    .line 47
    iget-object v1, p0, Lpdb;->ab:Lomf;

    .line 48
    .line 49
    invoke-virtual {v0, v1}, Lona;->i(Lomf;)V

    .line 50
    .line 51
    .line 52
    iget-object p0, p0, Lpdb;->ac:Lomf;

    .line 53
    .line 54
    invoke-interface {p1, p0}, Lomh;->i(Lomf;)V

    .line 55
    .line 56
    .line 57
    return-void
.end method

.method public final c()V
    .locals 9

    .line 1
    sget-object v0, Lpdc;->j:Lona;

    .line 2
    .line 3
    invoke-virtual {v0}, Lona;->l()Laayi;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lpcx;

    .line 8
    .line 9
    if-eqz v0, :cond_3

    .line 10
    .line 11
    iget-object v1, v0, Lpcx;->b:Laaxu;

    .line 12
    .line 13
    invoke-interface {v1}, Laaxu;->size()I

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-lez v1, :cond_3

    .line 18
    .line 19
    new-instance v1, Lwza;

    .line 20
    .line 21
    const/4 v2, 0x4

    .line 22
    invoke-direct {v1, v2}, Lwza;-><init>(I)V

    .line 23
    .line 24
    .line 25
    new-instance v3, Lwza;

    .line 26
    .line 27
    invoke-direct {v3, v2}, Lwza;-><init>(I)V

    .line 28
    .line 29
    .line 30
    new-instance v4, Lwza;

    .line 31
    .line 32
    invoke-direct {v4, v2}, Lwza;-><init>(I)V

    .line 33
    .line 34
    .line 35
    iget-object v0, v0, Lpcx;->b:Laaxu;

    .line 36
    .line 37
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 42
    .line 43
    .line 44
    move-result v2

    .line 45
    if-eqz v2, :cond_2

    .line 46
    .line 47
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v2

    .line 51
    check-cast v2, Lpcw;

    .line 52
    .line 53
    iget-object v5, v2, Lpcw;->c:Ljava/lang/String;

    .line 54
    .line 55
    iget v6, v2, Lpcw;->d:F

    .line 56
    .line 57
    iget v7, v2, Lpcw;->e:F

    .line 58
    .line 59
    iget v7, v2, Lpcw;->f:I

    .line 60
    .line 61
    iget-object v7, v2, Lpcw;->g:Ljava/lang/String;

    .line 62
    .line 63
    new-instance v7, Lbmt;

    .line 64
    .line 65
    invoke-static {v6}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 66
    .line 67
    .line 68
    move-result-object v6

    .line 69
    iget v8, v2, Lpcw;->e:F

    .line 70
    .line 71
    invoke-static {v8}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 72
    .line 73
    .line 74
    move-result-object v8

    .line 75
    invoke-direct {v7, v6, v8}, Lbmt;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {v1, v5, v7}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    iget v5, v2, Lpcw;->b:I

    .line 82
    .line 83
    and-int/lit8 v5, v5, 0x8

    .line 84
    .line 85
    if-eqz v5, :cond_0

    .line 86
    .line 87
    iget-object v5, v2, Lpcw;->c:Ljava/lang/String;

    .line 88
    .line 89
    iget v6, v2, Lpcw;->f:I

    .line 90
    .line 91
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 92
    .line 93
    .line 94
    move-result-object v6

    .line 95
    invoke-virtual {v3, v5, v6}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 96
    .line 97
    .line 98
    :cond_0
    iget v5, v2, Lpcw;->b:I

    .line 99
    .line 100
    and-int/lit8 v5, v5, 0x10

    .line 101
    .line 102
    if-eqz v5, :cond_1

    .line 103
    .line 104
    iget-object v5, v2, Lpcw;->c:Ljava/lang/String;

    .line 105
    .line 106
    iget-object v2, v2, Lpcw;->g:Ljava/lang/String;

    .line 107
    .line 108
    invoke-virtual {v4, v5, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 109
    .line 110
    .line 111
    :cond_1
    goto :goto_0

    .line 112
    :cond_2
    const/4 v0, 0x1

    .line 113
    invoke-virtual {v1, v0}, Lwza;->f(Z)Lwze;

    .line 114
    .line 115
    .line 116
    move-result-object v1

    .line 117
    iput-object v1, p0, Lpdb;->G:Lwze;

    .line 118
    .line 119
    invoke-virtual {v3, v0}, Lwza;->f(Z)Lwze;

    .line 120
    .line 121
    .line 122
    move-result-object v1

    .line 123
    iput-object v1, p0, Lpdb;->H:Lwze;

    .line 124
    .line 125
    invoke-virtual {v4, v0}, Lwza;->f(Z)Lwze;

    .line 126
    .line 127
    .line 128
    move-result-object v0

    .line 129
    iput-object v0, p0, Lpdb;->I:Lwze;

    .line 130
    .line 131
    :cond_3
    return-void
.end method

.method public final close()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lpdb;->h()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lpdb;->x:Landroid/view/View;

    .line 6
    .line 7
    iput-object v0, p0, Lpdb;->V:Landroid/view/View;

    .line 8
    .line 9
    iput-object v0, p0, Lpdb;->ae:Lqgi;

    .line 10
    .line 11
    return-void
.end method

.method public final d(Lomh;)V
    .locals 6

    .line 1
    iget-object v0, p0, Lpdb;->e:Lqzm;

    .line 2
    .line 3
    const-wide/16 v1, 0x0

    .line 4
    .line 5
    const-string v3, "pref_key_inline_suggestion_experiment_version"

    .line 6
    .line 7
    invoke-virtual {v0, v3, v1, v2}, Lcgm;->c(Ljava/lang/String;J)J

    .line 8
    .line 9
    .line 10
    move-result-wide v0

    .line 11
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    check-cast v2, Ljava/lang/Long;

    .line 16
    .line 17
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 18
    .line 19
    .line 20
    move-result-wide v4

    .line 21
    cmp-long v0, v0, v4

    .line 22
    .line 23
    if-eqz v0, :cond_0

    .line 24
    .line 25
    iget-object v0, p0, Lpdb;->e:Lqzm;

    .line 26
    .line 27
    const-string v1, "pref_key_inline_suggestion_tooltip_shown_count"

    .line 28
    .line 29
    invoke-virtual {v0, v1}, Lqzm;->w(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    iget-object v0, p0, Lpdb;->e:Lqzm;

    .line 33
    .line 34
    const-string v1, "pref_key_inline_suggestion_swipe_on_space_promo_tooltip_shown_count"

    .line 35
    .line 36
    invoke-virtual {v0, v1}, Lqzm;->w(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    iget-object v0, p0, Lpdb;->e:Lqzm;

    .line 40
    .line 41
    const-string v1, "pref_key_inline_suggestion_swipe_on_space_animation_only_shown_count"

    .line 42
    .line 43
    invoke-virtual {v0, v1}, Lqzm;->w(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    iget-object v0, p0, Lpdb;->e:Lqzm;

    .line 47
    .line 48
    const-string v1, "pref_key_inline_suggestion_rejected_count"

    .line 49
    .line 50
    invoke-virtual {v0, v1}, Lqzm;->w(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    iget-object p0, p0, Lpdb;->e:Lqzm;

    .line 54
    .line 55
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    check-cast p1, Ljava/lang/Long;

    .line 60
    .line 61
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 62
    .line 63
    .line 64
    move-result-wide v0

    .line 65
    invoke-virtual {p0, v3, v0, v1}, Lcgm;->h(Ljava/lang/String;J)V

    .line 66
    .line 67
    .line 68
    :cond_0
    return-void
.end method

.method public final e()V
    .locals 12

    .line 1
    iget-object v0, p0, Lpdb;->y:Lqxf;

    .line 2
    .line 3
    if-eqz v0, :cond_5

    .line 4
    .line 5
    iget-object v1, p0, Lpdb;->S:Landroid/view/View;

    .line 6
    .line 7
    if-eqz v1, :cond_5

    .line 8
    .line 9
    iget-object v1, p0, Lpdb;->j:Landroid/widget/TextView;

    .line 10
    .line 11
    if-eqz v1, :cond_5

    .line 12
    .line 13
    iget-object v2, p0, Lpdb;->k:Landroid/graphics/Rect;

    .line 14
    .line 15
    if-eqz v2, :cond_5

    .line 16
    .line 17
    invoke-virtual {v1}, Landroid/widget/TextView;->getVisibility()I

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    const/4 v6, 0x1

    .line 22
    if-nez v1, :cond_3

    .line 23
    .line 24
    invoke-direct {p0}, Lpdb;->y()Z

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    if-eqz v1, :cond_3

    .line 29
    .line 30
    iget-object v1, p0, Lpdb;->S:Landroid/view/View;

    .line 31
    .line 32
    iget-object v2, p0, Lpdb;->j:Landroid/widget/TextView;

    .line 33
    .line 34
    iget-object v7, p0, Lpdb;->c:[I

    .line 35
    .line 36
    const/4 v8, 0x0

    .line 37
    aget v3, v7, v8

    .line 38
    .line 39
    iget v4, p0, Lpdb;->X:I

    .line 40
    .line 41
    sub-int v4, v3, v4

    .line 42
    .line 43
    aget v5, v7, v6

    .line 44
    .line 45
    const/16 v3, 0x2000

    .line 46
    .line 47
    invoke-interface/range {v0 .. v5}, Lqxf;->E(Landroid/view/View;Landroid/view/View;III)V

    .line 48
    .line 49
    .line 50
    iget-object v0, p0, Lpdb;->v:Lpdn;

    .line 51
    .line 52
    if-eqz v0, :cond_5

    .line 53
    .line 54
    iget-object v1, p0, Lpdb;->l:Landroid/graphics/Matrix;

    .line 55
    .line 56
    if-eqz v1, :cond_2

    .line 57
    .line 58
    iget-object v2, v0, Lpdn;->b:Landroid/view/View;

    .line 59
    .line 60
    if-eqz v2, :cond_2

    .line 61
    .line 62
    iget-object v3, v0, Lpdn;->e:Landroid/graphics/Matrix;

    .line 63
    .line 64
    if-eqz v3, :cond_2

    .line 65
    .line 66
    iget-object v4, v0, Lpdn;->f:Lqxf;

    .line 67
    .line 68
    if-eqz v4, :cond_2

    .line 69
    .line 70
    const/4 v5, 0x2

    .line 71
    invoke-static {v1, v5}, Lpdn;->a(Landroid/graphics/Matrix;I)F

    .line 72
    .line 73
    .line 74
    move-result v9

    .line 75
    invoke-static {v3, v5}, Lpdn;->a(Landroid/graphics/Matrix;I)F

    .line 76
    .line 77
    .line 78
    move-result v10

    .line 79
    sub-float/2addr v9, v10

    .line 80
    const/4 v10, 0x5

    .line 81
    invoke-static {v1, v10}, Lpdn;->a(Landroid/graphics/Matrix;I)F

    .line 82
    .line 83
    .line 84
    move-result v11

    .line 85
    invoke-static {v3, v10}, Lpdn;->a(Landroid/graphics/Matrix;I)F

    .line 86
    .line 87
    .line 88
    move-result v3

    .line 89
    sub-float/2addr v11, v3

    .line 90
    const/4 v3, 0x0

    .line 91
    invoke-static {v9, v3}, Ljava/lang/Float;->compare(FF)I

    .line 92
    .line 93
    .line 94
    move-result v10

    .line 95
    if-nez v10, :cond_0

    .line 96
    .line 97
    invoke-static {v11, v3}, Ljava/lang/Float;->compare(FF)I

    .line 98
    .line 99
    .line 100
    move-result v3

    .line 101
    if-eqz v3, :cond_1

    .line 102
    .line 103
    :cond_0
    new-array v3, v5, [I

    .line 104
    .line 105
    invoke-virtual {v2, v3}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 106
    .line 107
    .line 108
    aget v5, v3, v8

    .line 109
    .line 110
    float-to-int v8, v9

    .line 111
    add-int/2addr v5, v8

    .line 112
    aget v3, v3, v6

    .line 113
    .line 114
    float-to-int v6, v11

    .line 115
    add-int/2addr v3, v6

    .line 116
    const/16 v6, 0x2000

    .line 117
    .line 118
    invoke-interface {v4, v2, v6, v5, v3}, Lqxf;->m(Landroid/view/View;III)V

    .line 119
    .line 120
    .line 121
    :cond_1
    iput-object v1, v0, Lpdn;->e:Landroid/graphics/Matrix;

    .line 122
    .line 123
    :cond_2
    iget-object p0, p0, Lpdb;->v:Lpdn;

    .line 124
    .line 125
    invoke-virtual {p0, v7}, Lpdn;->b([I)V

    .line 126
    .line 127
    .line 128
    goto :goto_0

    .line 129
    :cond_3
    iget-object v1, p0, Lpdb;->S:Landroid/view/View;

    .line 130
    .line 131
    invoke-interface {v0, v1}, Lqxf;->A(Landroid/view/View;)Z

    .line 132
    .line 133
    .line 134
    move-result v1

    .line 135
    if-eqz v1, :cond_4

    .line 136
    .line 137
    iget-object v1, p0, Lpdb;->S:Landroid/view/View;

    .line 138
    .line 139
    const/4 v2, 0x0

    .line 140
    invoke-interface {v0, v1, v2, v6}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 141
    .line 142
    .line 143
    :cond_4
    invoke-direct {p0, v6}, Lpdb;->t(Z)V

    .line 144
    .line 145
    .line 146
    :cond_5
    :goto_0
    return-void
.end method

.method public final f()V
    .locals 3

    .line 1
    iget-object v0, p0, Lpdb;->j:Landroid/widget/TextView;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/widget/TextView;->getPaint()Landroid/text/TextPaint;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-virtual {v0}, Landroid/text/TextPaint;->getFontMetrics()Landroid/graphics/Paint$FontMetrics;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iget v1, v0, Landroid/graphics/Paint$FontMetrics;->bottom:F

    .line 14
    .line 15
    iget v0, v0, Landroid/graphics/Paint$FontMetrics;->top:F

    .line 16
    .line 17
    sub-float/2addr v1, v0

    .line 18
    float-to-double v0, v1

    .line 19
    invoke-static {v0, v1}, Ljava/lang/Math;->ceil(D)D

    .line 20
    .line 21
    .line 22
    move-result-wide v0

    .line 23
    double-to-int v0, v0

    .line 24
    iget-object v1, p0, Lpdb;->ad:Landroid/widget/FrameLayout;

    .line 25
    .line 26
    if-eqz v1, :cond_0

    .line 27
    .line 28
    invoke-virtual {v1}, Landroid/widget/FrameLayout;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    if-eqz v1, :cond_0

    .line 33
    .line 34
    iget v2, v1, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 35
    .line 36
    if-eq v2, v0, :cond_0

    .line 37
    .line 38
    iput v0, v1, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 39
    .line 40
    iget-object p0, p0, Lpdb;->ad:Landroid/widget/FrameLayout;

    .line 41
    .line 42
    invoke-virtual {p0, v1}, Landroid/widget/FrameLayout;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 43
    .line 44
    .line 45
    :cond_0
    return-void
.end method

.method public final g(Landroid/view/inputmethod/EditorInfo;)V
    .locals 6

    .line 1
    const/4 v0, 0x0

    .line 2
    if-nez p1, :cond_0

    .line 3
    .line 4
    iput-boolean v0, p0, Lpdb;->f:Z

    .line 5
    .line 6
    return-void

    .line 7
    :cond_0
    const/4 v1, 0x1

    .line 8
    iput-boolean v1, p0, Lpdb;->u:Z

    .line 9
    .line 10
    invoke-static {p1}, Lodi;->n(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    iget-object v3, p0, Lpdb;->G:Lwze;

    .line 15
    .line 16
    invoke-virtual {v3, v2}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v3

    .line 20
    check-cast v3, Lbmt;

    .line 21
    .line 22
    iget-object v4, p0, Lpdb;->e:Lqzm;

    .line 23
    .line 24
    const v5, 0x7f140954

    .line 25
    .line 26
    .line 27
    invoke-virtual {v4, v5, v0}, Lcgm;->x(IZ)Z

    .line 28
    .line 29
    .line 30
    move-result v4

    .line 31
    iput-boolean v4, p0, Lpdb;->N:Z

    .line 32
    .line 33
    invoke-static {p1}, Lpjh;->v(Landroid/view/inputmethod/EditorInfo;)Z

    .line 34
    .line 35
    .line 36
    move-result v4

    .line 37
    iput-boolean v4, p0, Lpdb;->C:Z

    .line 38
    .line 39
    if-eqz v3, :cond_2

    .line 40
    .line 41
    invoke-static {}, Lriw;->f()Z

    .line 42
    .line 43
    .line 44
    move-result v4

    .line 45
    if-eqz v4, :cond_1

    .line 46
    .line 47
    iget-object v3, v3, Lbmt;->a:Ljava/lang/Object;

    .line 48
    .line 49
    check-cast v3, Ljava/lang/Float;

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_1
    iget-object v3, v3, Lbmt;->b:Ljava/lang/Object;

    .line 53
    .line 54
    check-cast v3, Ljava/lang/Float;

    .line 55
    .line 56
    :goto_0
    if-nez v3, :cond_3

    .line 57
    .line 58
    :cond_2
    move v3, v0

    .line 59
    goto :goto_1

    .line 60
    :cond_3
    invoke-static {}, Ltsh;->w()I

    .line 61
    .line 62
    .line 63
    move-result v4

    .line 64
    int-to-float v4, v4

    .line 65
    invoke-virtual {v3}, Ljava/lang/Float;->floatValue()F

    .line 66
    .line 67
    .line 68
    move-result v3

    .line 69
    mul-float/2addr v4, v3

    .line 70
    float-to-int v3, v4

    .line 71
    :goto_1
    iput v3, p0, Lpdb;->p:I

    .line 72
    .line 73
    iput v3, p0, Lpdb;->o:I

    .line 74
    .line 75
    invoke-virtual {p0}, Lpdb;->q()Z

    .line 76
    .line 77
    .line 78
    move-result v3

    .line 79
    if-eqz v3, :cond_5

    .line 80
    .line 81
    iget v3, p0, Lpdb;->p:I

    .line 82
    .line 83
    if-nez v3, :cond_4

    .line 84
    .line 85
    iget-boolean v3, p0, Lpdb;->C:Z

    .line 86
    .line 87
    if-eqz v3, :cond_5

    .line 88
    .line 89
    :cond_4
    move v3, v1

    .line 90
    goto :goto_2

    .line 91
    :cond_5
    move v3, v0

    .line 92
    :goto_2
    iput-boolean v3, p0, Lpdb;->f:Z

    .line 93
    .line 94
    iget-object v3, p0, Lpdb;->d:Landroid/content/Context;

    .line 95
    .line 96
    invoke-static {v3, p1}, Lodi;->t(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 97
    .line 98
    .line 99
    move-result v3

    .line 100
    iput-boolean v3, p0, Lpdb;->O:Z

    .line 101
    .line 102
    iget-object v3, p0, Lpdb;->d:Landroid/content/Context;

    .line 103
    .line 104
    invoke-virtual {v3}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 105
    .line 106
    .line 107
    move-result-object v3

    .line 108
    const-string v4, "disableSmartCompose"

    .line 109
    .line 110
    invoke-static {v3, v4, p1}, Lodi;->x(Ljava/lang/String;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;)Z

    .line 111
    .line 112
    .line 113
    move-result p1

    .line 114
    iput-boolean p1, p0, Lpdb;->P:Z

    .line 115
    .line 116
    iget-object p1, p0, Lpdb;->d:Landroid/content/Context;

    .line 117
    .line 118
    invoke-static {p1}, Lpjh;->w(Landroid/content/Context;)Z

    .line 119
    .line 120
    .line 121
    move-result p1

    .line 122
    iput-boolean p1, p0, Lpdb;->Q:Z

    .line 123
    .line 124
    iget-object p1, p0, Lpdb;->H:Lwze;

    .line 125
    .line 126
    invoke-virtual {p1, v2}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    move-result-object p1

    .line 130
    check-cast p1, Ljava/lang/Integer;

    .line 131
    .line 132
    if-eqz p1, :cond_6

    .line 133
    .line 134
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 135
    .line 136
    .line 137
    move-result p1

    .line 138
    goto :goto_3

    .line 139
    :cond_6
    const/16 p1, 0x10

    .line 140
    .line 141
    :goto_3
    iput p1, p0, Lpdb;->T:I

    .line 142
    .line 143
    iget-object p1, p0, Lpdb;->I:Lwze;

    .line 144
    .line 145
    invoke-virtual {p1, v2}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 146
    .line 147
    .line 148
    move-result-object p1

    .line 149
    check-cast p1, Ljava/lang/String;

    .line 150
    .line 151
    if-eqz p1, :cond_7

    .line 152
    .line 153
    invoke-static {p1, v0}, Landroid/graphics/Typeface;->create(Ljava/lang/String;I)Landroid/graphics/Typeface;

    .line 154
    .line 155
    .line 156
    move-result-object p1

    .line 157
    goto :goto_4

    .line 158
    :cond_7
    sget-object p1, Lpdb;->F:Landroid/graphics/Typeface;

    .line 159
    .line 160
    :goto_4
    if-nez p1, :cond_8

    .line 161
    .line 162
    sget-object p1, Lpdb;->F:Landroid/graphics/Typeface;

    .line 163
    .line 164
    :cond_8
    iput-object p1, p0, Lpdb;->t:Landroid/graphics/Typeface;

    .line 165
    .line 166
    iget-object p1, p0, Lpdb;->e:Lqzm;

    .line 167
    .line 168
    const-string v0, "pref_key_inline_suggestion_last_shown_ms"

    .line 169
    .line 170
    const-wide/16 v2, 0x0

    .line 171
    .line 172
    invoke-virtual {p1, v0, v2, v3}, Lcgm;->c(Ljava/lang/String;J)J

    .line 173
    .line 174
    .line 175
    move-result-wide v2

    .line 176
    iput-wide v2, p0, Lpdb;->W:J

    .line 177
    .line 178
    iget-object p1, p0, Lpdb;->d:Landroid/content/Context;

    .line 179
    .line 180
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 181
    .line 182
    .line 183
    move-result-object p1

    .line 184
    invoke-virtual {p1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 185
    .line 186
    .line 187
    move-result-object p1

    .line 188
    const/high16 v0, 0x41400000    # 12.0f

    .line 189
    .line 190
    invoke-static {v1, v0, p1}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 191
    .line 192
    .line 193
    move-result p1

    .line 194
    float-to-int p1, p1

    .line 195
    iput p1, p0, Lpdb;->X:I

    .line 196
    .line 197
    return-void
.end method

.method public final h()V
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lpdb;->u:Z

    .line 3
    .line 4
    iget-object v1, p0, Lpdb;->b:Landroid/os/Handler;

    .line 5
    .line 6
    iget-object v2, p0, Lpdb;->K:Ljava/lang/Runnable;

    .line 7
    .line 8
    invoke-virtual {v1, v2}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 9
    .line 10
    .line 11
    iget-object v2, p0, Lpdb;->a:Ljava/lang/Runnable;

    .line 12
    .line 13
    invoke-virtual {v1, v2}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {p0, v0}, Lpdb;->t(Z)V

    .line 17
    .line 18
    .line 19
    iput-boolean v0, p0, Lpdb;->z:Z

    .line 20
    .line 21
    const/4 v1, 0x0

    .line 22
    invoke-direct {p0, v1}, Lpdb;->v(Lozm;)V

    .line 23
    .line 24
    .line 25
    iput-boolean v0, p0, Lpdb;->f:Z

    .line 26
    .line 27
    iput-boolean v0, p0, Lpdb;->q:Z

    .line 28
    .line 29
    iput-boolean v0, p0, Lpdb;->m:Z

    .line 30
    .line 31
    iput-object v1, p0, Lpdb;->k:Landroid/graphics/Rect;

    .line 32
    .line 33
    iput-object v1, p0, Lpdb;->l:Landroid/graphics/Matrix;

    .line 34
    .line 35
    iput-boolean v0, p0, Lpdb;->C:Z

    .line 36
    .line 37
    sget-object v0, Lpdb;->F:Landroid/graphics/Typeface;

    .line 38
    .line 39
    iput-object v0, p0, Lpdb;->t:Landroid/graphics/Typeface;

    .line 40
    .line 41
    const/16 v0, 0x10

    .line 42
    .line 43
    iput v0, p0, Lpdb;->T:I

    .line 44
    .line 45
    const/high16 v0, -0x40800000    # -1.0f

    .line 46
    .line 47
    iput v0, p0, Lpdb;->s:F

    .line 48
    .line 49
    iput-object v1, p0, Lpdb;->D:Landroid/view/inputmethod/TextAppearanceInfo;

    .line 50
    .line 51
    iput-object v1, p0, Lpdb;->g:Lozm;

    .line 52
    .line 53
    iget-object v0, p0, Lpdb;->e:Lqzm;

    .line 54
    .line 55
    const-string v2, "pref_key_inline_suggestion_last_shown_ms"

    .line 56
    .line 57
    iget-wide v3, p0, Lpdb;->W:J

    .line 58
    .line 59
    invoke-virtual {v0, v2, v3, v4}, Lcgm;->h(Ljava/lang/String;J)V

    .line 60
    .line 61
    .line 62
    iput-object v1, p0, Lpdb;->h:Landroid/view/View;

    .line 63
    .line 64
    iput-object v1, p0, Lpdb;->j:Landroid/widget/TextView;

    .line 65
    .line 66
    iput-object v1, p0, Lpdb;->ad:Landroid/widget/FrameLayout;

    .line 67
    .line 68
    iput-object v1, p0, Lpdb;->S:Landroid/view/View;

    .line 69
    .line 70
    iget-object v0, p0, Lpdb;->Y:Lnzf;

    .line 71
    .line 72
    if-eqz v0, :cond_0

    .line 73
    .line 74
    iget-object v2, p0, Lpdb;->M:Lpnq;

    .line 75
    .line 76
    invoke-interface {v2, v0}, Lpnq;->d(Lnzf;)V

    .line 77
    .line 78
    .line 79
    iput-object v1, p0, Lpdb;->Y:Lnzf;

    .line 80
    .line 81
    :cond_0
    return-void
.end method

.method public final i(Landroid/view/View;Lqgi;)V
    .locals 1

    .line 1
    sget-object v0, Lqgi;->d:Lqgi;

    .line 2
    .line 3
    if-eq p2, v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Lqgi;->b:Lqgi;

    .line 6
    .line 7
    if-ne p2, v0, :cond_1

    .line 8
    .line 9
    :cond_0
    iput-object p1, p0, Lpdb;->x:Landroid/view/View;

    .line 10
    .line 11
    const v0, 0x7f0b05ab

    .line 12
    .line 13
    .line 14
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    iput-object p1, p0, Lpdb;->V:Landroid/view/View;

    .line 19
    .line 20
    iput-object p2, p0, Lpdb;->ae:Lqgi;

    .line 21
    .line 22
    :cond_1
    return-void
.end method

.method public final j(Lqgi;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lpdb;->ae:Lqgi;

    .line 2
    .line 3
    if-ne p1, v0, :cond_0

    .line 4
    .line 5
    const/4 p1, 0x0

    .line 6
    iput-boolean p1, p0, Lpdb;->q:Z

    .line 7
    .line 8
    invoke-direct {p0, p1}, Lpdb;->t(Z)V

    .line 9
    .line 10
    .line 11
    const/4 p1, 0x0

    .line 12
    iput-object p1, p0, Lpdb;->V:Landroid/view/View;

    .line 13
    .line 14
    iput-object p1, p0, Lpdb;->x:Landroid/view/View;

    .line 15
    .line 16
    iput-object p1, p0, Lpdb;->ae:Lqgi;

    .line 17
    .line 18
    :cond_0
    return-void
.end method

.method public final k(Ljava/lang/CharSequence;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lpdb;->j:Landroid/widget/TextView;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lpdb;->j:Landroid/widget/TextView;

    .line 9
    .line 10
    invoke-virtual {v0}, Landroid/widget/TextView;->getPaint()Landroid/text/TextPaint;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    iget-object p0, p0, Lpdb;->L:Landroid/graphics/Rect;

    .line 19
    .line 20
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    const/4 v2, 0x0

    .line 25
    invoke-virtual {v0, p1, v2, v1, p0}, Landroid/text/TextPaint;->getTextBounds(Ljava/lang/String;IILandroid/graphics/Rect;)V

    .line 26
    .line 27
    .line 28
    :cond_0
    return-void
.end method

.method public final l()V
    .locals 6

    .line 1
    iget-object v0, p0, Lpdb;->V:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lpdb;->y:Lqxf;

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    iget-object v1, p0, Lpdb;->w:Landroid/view/View;

    .line 10
    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    const v1, 0x7f0e0181

    .line 14
    .line 15
    .line 16
    invoke-interface {v0, v1}, Lqxf;->c(I)Landroid/view/View;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    iput-object v1, p0, Lpdb;->w:Landroid/view/View;

    .line 21
    .line 22
    :cond_0
    const v2, 0x7f0b03f3

    .line 23
    .line 24
    .line 25
    invoke-virtual {v1, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    check-cast v1, Lcom/airbnb/lottie/LottieAnimationView;

    .line 30
    .line 31
    const/4 v2, 0x0

    .line 32
    const/4 v3, 0x1

    .line 33
    invoke-virtual {v1, v2, v3}, Lcom/airbnb/lottie/LottieAnimationView;->m(FZ)V

    .line 34
    .line 35
    .line 36
    iget-object v1, p0, Lpdb;->w:Landroid/view/View;

    .line 37
    .line 38
    iget-object v2, p0, Lpdb;->V:Landroid/view/View;

    .line 39
    .line 40
    const/4 v4, 0x0

    .line 41
    const/4 v5, 0x0

    .line 42
    const/16 v3, 0x266

    .line 43
    .line 44
    invoke-interface/range {v0 .. v5}, Lqxf;->E(Landroid/view/View;Landroid/view/View;III)V

    .line 45
    .line 46
    .line 47
    :cond_1
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 4

    .line 1
    invoke-direct {p0}, Lpdb;->x()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    iget-object v0, p0, Lpdb;->R:Lozm;

    .line 8
    .line 9
    if-eqz v0, :cond_3

    .line 10
    .line 11
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    if-eqz v0, :cond_3

    .line 16
    .line 17
    iget v1, v0, Lqey;->c:I

    .line 18
    .line 19
    const v2, -0xc354

    .line 20
    .line 21
    .line 22
    const/4 v3, 0x1

    .line 23
    if-ne v1, v2, :cond_0

    .line 24
    .line 25
    sget-object p1, Lpda;->c:Lpda;

    .line 26
    .line 27
    invoke-virtual {p0, p1}, Lpdb;->n(Lpda;)V

    .line 28
    .line 29
    .line 30
    goto :goto_1

    .line 31
    :cond_0
    const/16 v2, 0x3d

    .line 32
    .line 33
    if-ne v1, v2, :cond_2

    .line 34
    .line 35
    invoke-virtual {p1}, Lojj;->k()Z

    .line 36
    .line 37
    .line 38
    move-result p1

    .line 39
    if-eqz p1, :cond_1

    .line 40
    .line 41
    sget-object p1, Lpda;->e:Lpda;

    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_1
    sget-object p1, Lpda;->d:Lpda;

    .line 45
    .line 46
    :goto_0
    invoke-virtual {p0, p1}, Lpdb;->n(Lpda;)V

    .line 47
    .line 48
    .line 49
    goto :goto_1

    .line 50
    :cond_2
    const/16 p1, -0x2719

    .line 51
    .line 52
    if-ne v1, p1, :cond_3

    .line 53
    .line 54
    iget-object p1, v0, Lqey;->e:Ljava/lang/Object;

    .line 55
    .line 56
    if-eqz p1, :cond_3

    .line 57
    .line 58
    const-string v0, "\t"

    .line 59
    .line 60
    invoke-virtual {p1, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 61
    .line 62
    .line 63
    move-result p1

    .line 64
    if-eqz p1, :cond_3

    .line 65
    .line 66
    sget-object p1, Lpda;->d:Lpda;

    .line 67
    .line 68
    invoke-virtual {p0, p1}, Lpdb;->n(Lpda;)V

    .line 69
    .line 70
    .line 71
    goto :goto_1

    .line 72
    :cond_3
    const/4 v3, 0x0

    .line 73
    :goto_1
    return v3
.end method

.method public final n(Lpda;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lpdb;->R:Lozm;

    .line 2
    .line 3
    if-eqz v0, :cond_6

    .line 4
    .line 5
    iget-object v0, v0, Lozm;->a:Ljava/lang/CharSequence;

    .line 6
    .line 7
    iput-object v0, p0, Lpdb;->aa:Ljava/lang/CharSequence;

    .line 8
    .line 9
    iget-object v0, p0, Lpdb;->e:Lqzm;

    .line 10
    .line 11
    const-string v1, "pref_key_inline_suggestion_rejected_count"

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Lqzm;->w(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const/4 v0, 0x1

    .line 17
    invoke-direct {p0, v0}, Lpdb;->t(Z)V

    .line 18
    .line 19
    .line 20
    sget-object v1, Lpda;->c:Lpda;

    .line 21
    .line 22
    if-eq p1, v1, :cond_0

    .line 23
    .line 24
    iget-object v1, p0, Lpdb;->j:Landroid/widget/TextView;

    .line 25
    .line 26
    if-eqz v1, :cond_0

    .line 27
    .line 28
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    iget-object v2, p0, Lpdb;->j:Landroid/widget/TextView;

    .line 33
    .line 34
    const/4 v3, 0x0

    .line 35
    invoke-interface {v1, v2, v3}, Lpxm;->d(Landroid/view/View;I)V

    .line 36
    .line 37
    .line 38
    :cond_0
    invoke-virtual {p1}, Lpda;->ordinal()I

    .line 39
    .line 40
    .line 41
    move-result v1

    .line 42
    if-eqz v1, :cond_5

    .line 43
    .line 44
    if-eq v1, v0, :cond_4

    .line 45
    .line 46
    const/4 v2, 0x2

    .line 47
    if-eq v1, v2, :cond_3

    .line 48
    .line 49
    const/4 v0, 0x3

    .line 50
    if-eq v1, v0, :cond_2

    .line 51
    .line 52
    const/4 v0, 0x4

    .line 53
    if-eq v1, v0, :cond_1

    .line 54
    .line 55
    sget-object p0, Lpdb;->E:Lxhg;

    .line 56
    .line 57
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    check-cast p0, Lxhd;

    .line 62
    .line 63
    const/16 v0, 0x3ba

    .line 64
    .line 65
    const-string v1, "InlineSuggestionCandidateViewController.java"

    .line 66
    .line 67
    const-string v2, "com/google/android/libraries/inputmethod/inlinesuggestion/InlineSuggestionCandidateViewController"

    .line 68
    .line 69
    const-string v3, "submitInlineSuggestion"

    .line 70
    .line 71
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    check-cast p0, Lxhd;

    .line 76
    .line 77
    const-string v0, "submit way %s is incorrect"

    .line 78
    .line 79
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    goto :goto_1

    .line 83
    :cond_1
    const/16 p1, -0x27a9

    .line 84
    .line 85
    goto :goto_0

    .line 86
    :cond_2
    const/16 p1, -0x27a8

    .line 87
    .line 88
    goto :goto_0

    .line 89
    :cond_3
    iget-object p1, p0, Lpdb;->e:Lqzm;

    .line 90
    .line 91
    const-string v1, "pref_key_inline_suggestion_selected_by_space"

    .line 92
    .line 93
    invoke-virtual {p1, v1, v0}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 94
    .line 95
    .line 96
    const/16 p1, -0x2794

    .line 97
    .line 98
    goto :goto_0

    .line 99
    :cond_4
    const/16 p1, -0x2793

    .line 100
    .line 101
    goto :goto_0

    .line 102
    :cond_5
    const/16 p1, -0x2792

    .line 103
    .line 104
    :goto_0
    iget-object v0, p0, Lpdb;->M:Lpnq;

    .line 105
    .line 106
    new-instance v1, Lqey;

    .line 107
    .line 108
    iget-object p0, p0, Lpdb;->R:Lozm;

    .line 109
    .line 110
    const v2, 0x7fffffff

    .line 111
    .line 112
    .line 113
    const/4 v3, 0x0

    .line 114
    invoke-direct {v1, p1, v3, p0, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 115
    .line 116
    .line 117
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    invoke-interface {v0, p0}, Lpnq;->O(Lojj;)V

    .line 122
    .line 123
    .line 124
    :cond_6
    :goto_1
    return-void
.end method

.method public final o()V
    .locals 4

    .line 1
    iget-object v0, p0, Lpdb;->S:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iget-object v1, p0, Lpdb;->k:Landroid/graphics/Rect;

    .line 10
    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    iget-object v1, p0, Lpdb;->L:Landroid/graphics/Rect;

    .line 14
    .line 15
    :cond_0
    invoke-virtual {v1}, Landroid/graphics/Rect;->height()I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    iget-object v2, p0, Lpdb;->L:Landroid/graphics/Rect;

    .line 20
    .line 21
    invoke-virtual {v2}, Landroid/graphics/Rect;->width()I

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    iget v3, p0, Lpdb;->X:I

    .line 26
    .line 27
    add-int/2addr v2, v3

    .line 28
    iput v2, v0, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 29
    .line 30
    shl-int/lit8 v2, v1, 0x1

    .line 31
    .line 32
    iput v2, v0, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 33
    .line 34
    iget-object v2, p0, Lpdb;->S:Landroid/view/View;

    .line 35
    .line 36
    invoke-virtual {v2, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 37
    .line 38
    .line 39
    iget-object v0, p0, Lpdb;->c:[I

    .line 40
    .line 41
    iget-object v2, p0, Lpdb;->k:Landroid/graphics/Rect;

    .line 42
    .line 43
    const/4 v3, 0x0

    .line 44
    if-nez v2, :cond_1

    .line 45
    .line 46
    move v2, v3

    .line 47
    goto :goto_0

    .line 48
    :cond_1
    iget v2, v2, Landroid/graphics/Rect;->left:I

    .line 49
    .line 50
    :goto_0
    aput v2, v0, v3

    .line 51
    .line 52
    iget-object p0, p0, Lpdb;->k:Landroid/graphics/Rect;

    .line 53
    .line 54
    if-eqz p0, :cond_2

    .line 55
    .line 56
    div-int/lit8 v1, v1, 0x2

    .line 57
    .line 58
    iget p0, p0, Landroid/graphics/Rect;->top:I

    .line 59
    .line 60
    sub-int v3, p0, v1

    .line 61
    .line 62
    :cond_2
    const/4 p0, 0x1

    .line 63
    aput v3, v0, p0

    .line 64
    .line 65
    :cond_3
    return-void
.end method

.method public final p()V
    .locals 10

    .line 1
    iget-object v0, p0, Lpdb;->j:Landroid/widget/TextView;

    .line 2
    .line 3
    if-eqz v0, :cond_6

    .line 4
    .line 5
    iget-object v0, p0, Lpdb;->R:Lozm;

    .line 6
    .line 7
    invoke-direct {p0, v0}, Lpdb;->w(Lozm;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/4 v1, 0x1

    .line 12
    const/4 v2, 0x0

    .line 13
    if-eq v1, v0, :cond_0

    .line 14
    .line 15
    const/4 v1, 0x4

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    move v1, v2

    .line 18
    :goto_0
    iget-object v3, p0, Lpdb;->j:Landroid/widget/TextView;

    .line 19
    .line 20
    invoke-virtual {v3, v1}, Landroid/widget/TextView;->setVisibility(I)V

    .line 21
    .line 22
    .line 23
    iget-boolean v3, p0, Lpdb;->Z:Z

    .line 24
    .line 25
    if-eq v3, v0, :cond_1

    .line 26
    .line 27
    iput-boolean v0, p0, Lpdb;->Z:Z

    .line 28
    .line 29
    invoke-static {v0}, Lpjh;->u(Z)V

    .line 30
    .line 31
    .line 32
    :cond_1
    iget-boolean v3, p0, Lpdb;->Z:Z

    .line 33
    .line 34
    if-eqz v3, :cond_3

    .line 35
    .line 36
    iget-boolean v2, p0, Lpdb;->r:Z

    .line 37
    .line 38
    if-nez v2, :cond_4

    .line 39
    .line 40
    sget-object v2, Lnqi;->b:Lnqi;

    .line 41
    .line 42
    iget-boolean v3, p0, Lpdb;->z:Z

    .line 43
    .line 44
    const-wide/16 v4, 0x0

    .line 45
    .line 46
    if-nez v3, :cond_2

    .line 47
    .line 48
    iget-object v3, p0, Lpdb;->k:Landroid/graphics/Rect;

    .line 49
    .line 50
    if-eqz v3, :cond_2

    .line 51
    .line 52
    sget-object v3, Lpdc;->c:Lomh;

    .line 53
    .line 54
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object v3

    .line 58
    check-cast v3, Ljava/lang/Boolean;

    .line 59
    .line 60
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 61
    .line 62
    .line 63
    move-result v3

    .line 64
    if-eqz v3, :cond_2

    .line 65
    .line 66
    invoke-static {}, Lmtq;->y()Z

    .line 67
    .line 68
    .line 69
    move-result v3

    .line 70
    if-eqz v3, :cond_2

    .line 71
    .line 72
    iget v3, p0, Lpdb;->A:I

    .line 73
    .line 74
    int-to-long v6, v3

    .line 75
    sget-object v3, Lpdc;->d:Lomh;

    .line 76
    .line 77
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object v3

    .line 81
    check-cast v3, Ljava/lang/Long;

    .line 82
    .line 83
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    .line 84
    .line 85
    .line 86
    move-result-wide v8

    .line 87
    cmp-long v3, v6, v8

    .line 88
    .line 89
    if-gez v3, :cond_2

    .line 90
    .line 91
    iget-object v3, p0, Lpdb;->e:Lqzm;

    .line 92
    .line 93
    const-string v6, "pref_key_inline_suggestion_swipe_on_space_promo_tooltip_last_shown_ms"

    .line 94
    .line 95
    invoke-virtual {v3, v6, v4, v5}, Lcgm;->c(Ljava/lang/String;J)J

    .line 96
    .line 97
    .line 98
    move-result-wide v6

    .line 99
    const-wide/32 v8, 0x5265c00

    .line 100
    .line 101
    .line 102
    add-long/2addr v6, v8

    .line 103
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 104
    .line 105
    .line 106
    move-result-object v3

    .line 107
    invoke-virtual {v3}, Lj$/time/Instant;->toEpochMilli()J

    .line 108
    .line 109
    .line 110
    move-result-wide v8

    .line 111
    cmp-long v3, v6, v8

    .line 112
    .line 113
    if-gtz v3, :cond_2

    .line 114
    .line 115
    new-instance v3, Lpai;

    .line 116
    .line 117
    const/4 v4, 0x7

    .line 118
    invoke-direct {v3, p0, v4}, Lpai;-><init>(Ljava/lang/Object;I)V

    .line 119
    .line 120
    .line 121
    invoke-interface {v2, v3}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 122
    .line 123
    .line 124
    goto :goto_1

    .line 125
    :cond_2
    iget-object v3, p0, Lpdb;->k:Landroid/graphics/Rect;

    .line 126
    .line 127
    if-eqz v3, :cond_4

    .line 128
    .line 129
    sget-object v3, Lpdc;->e:Lomh;

    .line 130
    .line 131
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object v3

    .line 135
    check-cast v3, Ljava/lang/Boolean;

    .line 136
    .line 137
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 138
    .line 139
    .line 140
    move-result v3

    .line 141
    if-eqz v3, :cond_4

    .line 142
    .line 143
    invoke-static {}, Lmtq;->y()Z

    .line 144
    .line 145
    .line 146
    move-result v3

    .line 147
    if-eqz v3, :cond_4

    .line 148
    .line 149
    iget v3, p0, Lpdb;->A:I

    .line 150
    .line 151
    int-to-long v6, v3

    .line 152
    sget-object v3, Lpdc;->d:Lomh;

    .line 153
    .line 154
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    move-result-object v3

    .line 158
    check-cast v3, Ljava/lang/Long;

    .line 159
    .line 160
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    .line 161
    .line 162
    .line 163
    move-result-wide v8

    .line 164
    cmp-long v3, v6, v8

    .line 165
    .line 166
    if-ltz v3, :cond_4

    .line 167
    .line 168
    iget v3, p0, Lpdb;->B:I

    .line 169
    .line 170
    const/4 v6, 0x5

    .line 171
    if-ge v3, v6, :cond_4

    .line 172
    .line 173
    iget-object v3, p0, Lpdb;->e:Lqzm;

    .line 174
    .line 175
    const-string v6, "pref_key_inline_suggestion_swipe_on_space_animation_only_last_shown_ms"

    .line 176
    .line 177
    invoke-virtual {v3, v6, v4, v5}, Lcgm;->c(Ljava/lang/String;J)J

    .line 178
    .line 179
    .line 180
    move-result-wide v3

    .line 181
    sget-object v5, Lpdc;->g:Lomh;

    .line 182
    .line 183
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 184
    .line 185
    .line 186
    move-result-object v5

    .line 187
    check-cast v5, Ljava/lang/Long;

    .line 188
    .line 189
    invoke-virtual {v5}, Ljava/lang/Long;->longValue()J

    .line 190
    .line 191
    .line 192
    move-result-wide v5

    .line 193
    add-long/2addr v3, v5

    .line 194
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 195
    .line 196
    .line 197
    move-result-object v5

    .line 198
    invoke-virtual {v5}, Lj$/time/Instant;->toEpochMilli()J

    .line 199
    .line 200
    .line 201
    move-result-wide v5

    .line 202
    cmp-long v3, v3, v5

    .line 203
    .line 204
    if-gtz v3, :cond_4

    .line 205
    .line 206
    new-instance v3, Lpai;

    .line 207
    .line 208
    const/16 v4, 0x8

    .line 209
    .line 210
    invoke-direct {v3, p0, v4}, Lpai;-><init>(Ljava/lang/Object;I)V

    .line 211
    .line 212
    .line 213
    invoke-interface {v2, v3}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 214
    .line 215
    .line 216
    goto :goto_1

    .line 217
    :cond_3
    invoke-direct {p0, v2}, Lpdb;->t(Z)V

    .line 218
    .line 219
    .line 220
    :cond_4
    :goto_1
    iget-object v2, p0, Lpdb;->S:Landroid/view/View;

    .line 221
    .line 222
    if-eqz v2, :cond_5

    .line 223
    .line 224
    invoke-virtual {v2, v1}, Landroid/view/View;->setVisibility(I)V

    .line 225
    .line 226
    .line 227
    :cond_5
    if-eqz v0, :cond_6

    .line 228
    .line 229
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 230
    .line 231
    .line 232
    move-result-object v0

    .line 233
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 234
    .line 235
    .line 236
    move-result-wide v0

    .line 237
    iput-wide v0, p0, Lpdb;->W:J

    .line 238
    .line 239
    :cond_6
    return-void
.end method

.method public final q()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lpdb;->M:Lpnq;

    .line 2
    .line 3
    invoke-interface {p0}, Lpnq;->as()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method public final r(Lozm;Z)Z
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p2, :cond_0

    .line 3
    .line 4
    iput-boolean v0, p0, Lpdb;->m:Z

    .line 5
    .line 6
    :cond_0
    invoke-direct {p0}, Lpdb;->x()Z

    .line 7
    .line 8
    .line 9
    move-result p2

    .line 10
    if-eqz p2, :cond_2

    .line 11
    .line 12
    iget-boolean p2, p0, Lpdb;->q:Z

    .line 13
    .line 14
    if-eqz p2, :cond_1

    .line 15
    .line 16
    invoke-direct {p0, p1}, Lpdb;->v(Lozm;)V

    .line 17
    .line 18
    .line 19
    const/4 p2, 0x0

    .line 20
    iput-object p2, p0, Lpdb;->g:Lozm;

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_1
    iput-object p1, p0, Lpdb;->g:Lozm;

    .line 24
    .line 25
    :goto_0
    iget-object p2, p0, Lpdb;->j:Landroid/widget/TextView;

    .line 26
    .line 27
    if-eqz p2, :cond_3

    .line 28
    .line 29
    iget-object p2, p0, Lpdb;->g:Lozm;

    .line 30
    .line 31
    if-nez p2, :cond_3

    .line 32
    .line 33
    invoke-direct {p0, p1}, Lpdb;->w(Lozm;)Z

    .line 34
    .line 35
    .line 36
    move-result p0

    .line 37
    if-eqz p0, :cond_3

    .line 38
    .line 39
    const/4 v0, 0x1

    .line 40
    goto :goto_1

    .line 41
    :cond_2
    invoke-direct {p0}, Lpdb;->u()V

    .line 42
    .line 43
    .line 44
    invoke-virtual {p0}, Lpdb;->e()V

    .line 45
    .line 46
    .line 47
    :cond_3
    :goto_1
    return v0
.end method

.method public final s(Lqgi;)V
    .locals 4

    .line 1
    sget-object v0, Lqgi;->b:Lqgi;

    .line 2
    .line 3
    if-ne p1, v0, :cond_6

    .line 4
    .line 5
    invoke-direct {p0}, Lpdb;->x()Z

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    if-eqz p1, :cond_5

    .line 10
    .line 11
    iget-object p1, p0, Lpdb;->h:Landroid/view/View;

    .line 12
    .line 13
    if-nez p1, :cond_4

    .line 14
    .line 15
    iget-object p1, p0, Lpdb;->y:Lqxf;

    .line 16
    .line 17
    if-eqz p1, :cond_1

    .line 18
    .line 19
    iget-object v0, p0, Lpdb;->d:Landroid/content/Context;

    .line 20
    .line 21
    const v1, 0x7f0e017f

    .line 22
    .line 23
    .line 24
    invoke-interface {p1, v0, v1}, Lqxf;->d(Landroid/content/Context;I)Landroid/view/View;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    if-eqz p1, :cond_0

    .line 29
    .line 30
    const v0, 0x7f0b03f2

    .line 31
    .line 32
    .line 33
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    check-cast v0, Landroid/widget/TextView;

    .line 38
    .line 39
    iput-object v0, p0, Lpdb;->j:Landroid/widget/TextView;

    .line 40
    .line 41
    const v0, 0x7f0b03f1

    .line 42
    .line 43
    .line 44
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    check-cast v0, Landroid/widget/FrameLayout;

    .line 49
    .line 50
    iput-object v0, p0, Lpdb;->ad:Landroid/widget/FrameLayout;

    .line 51
    .line 52
    :cond_0
    iput-object p1, p0, Lpdb;->h:Landroid/view/View;

    .line 53
    .line 54
    :cond_1
    iget-object p1, p0, Lpdb;->j:Landroid/widget/TextView;

    .line 55
    .line 56
    if-eqz p1, :cond_2

    .line 57
    .line 58
    iget v0, p0, Lpdb;->T:I

    .line 59
    .line 60
    int-to-float v0, v0

    .line 61
    const/4 v1, 0x2

    .line 62
    invoke-virtual {p1, v1, v0}, Landroid/widget/TextView;->setTextSize(IF)V

    .line 63
    .line 64
    .line 65
    iget-object p1, p0, Lpdb;->j:Landroid/widget/TextView;

    .line 66
    .line 67
    invoke-virtual {p1}, Landroid/widget/TextView;->getTextSize()F

    .line 68
    .line 69
    .line 70
    move-result p1

    .line 71
    iput p1, p0, Lpdb;->s:F

    .line 72
    .line 73
    iget-object p1, p0, Lpdb;->j:Landroid/widget/TextView;

    .line 74
    .line 75
    iget-object v0, p0, Lpdb;->t:Landroid/graphics/Typeface;

    .line 76
    .line 77
    invoke-virtual {p1, v0}, Landroid/widget/TextView;->setTypeface(Landroid/graphics/Typeface;)V

    .line 78
    .line 79
    .line 80
    const/4 p1, 0x0

    .line 81
    iput-object p1, p0, Lpdb;->D:Landroid/view/inputmethod/TextAppearanceInfo;

    .line 82
    .line 83
    invoke-virtual {p0}, Lpdb;->f()V

    .line 84
    .line 85
    .line 86
    :cond_2
    new-instance p1, Landroid/view/View;

    .line 87
    .line 88
    iget-object v0, p0, Lpdb;->d:Landroid/content/Context;

    .line 89
    .line 90
    invoke-direct {p1, v0}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    .line 91
    .line 92
    .line 93
    iput-object p1, p0, Lpdb;->S:Landroid/view/View;

    .line 94
    .line 95
    const/4 v0, 0x1

    .line 96
    invoke-virtual {p1, v0}, Landroid/view/View;->setEnabled(Z)V

    .line 97
    .line 98
    .line 99
    iget-object p1, p0, Lpdb;->S:Landroid/view/View;

    .line 100
    .line 101
    invoke-virtual {p1, v0}, Landroid/view/View;->setClickable(Z)V

    .line 102
    .line 103
    .line 104
    iget-object p1, p0, Lpdb;->S:Landroid/view/View;

    .line 105
    .line 106
    new-instance v0, Landroid/view/ViewGroup$LayoutParams;

    .line 107
    .line 108
    const/4 v1, -0x2

    .line 109
    invoke-direct {v0, v1, v1}, Landroid/view/ViewGroup$LayoutParams;-><init>(II)V

    .line 110
    .line 111
    .line 112
    invoke-virtual {p1, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 113
    .line 114
    .line 115
    iget-object p1, p0, Lpdb;->S:Landroid/view/View;

    .line 116
    .line 117
    iget-object v0, p0, Lpdb;->J:Landroid/view/View$OnTouchListener;

    .line 118
    .line 119
    invoke-virtual {p1, v0}, Landroid/view/View;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 120
    .line 121
    .line 122
    iget-object p1, p0, Lpdb;->S:Landroid/view/View;

    .line 123
    .line 124
    new-instance v0, Lnwq;

    .line 125
    .line 126
    const/16 v1, 0x12

    .line 127
    .line 128
    invoke-direct {v0, p0, v1}, Lnwq;-><init>(Ljava/lang/Object;I)V

    .line 129
    .line 130
    .line 131
    invoke-virtual {p1, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 132
    .line 133
    .line 134
    iget-object p1, p0, Lpdb;->h:Landroid/view/View;

    .line 135
    .line 136
    if-eqz p1, :cond_3

    .line 137
    .line 138
    iget-object p1, p0, Lpdb;->j:Landroid/widget/TextView;

    .line 139
    .line 140
    if-nez p1, :cond_4

    .line 141
    .line 142
    :cond_3
    sget-object p1, Lpdb;->E:Lxhg;

    .line 143
    .line 144
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 145
    .line 146
    .line 147
    move-result-object p1

    .line 148
    check-cast p1, Lxhd;

    .line 149
    .line 150
    const/16 v0, 0x39b

    .line 151
    .line 152
    const-string v1, "InlineSuggestionCandidateViewController.java"

    .line 153
    .line 154
    const-string v2, "com/google/android/libraries/inputmethod/inlinesuggestion/InlineSuggestionCandidateViewController"

    .line 155
    .line 156
    const-string v3, "initializeInlineSuggestionViews"

    .line 157
    .line 158
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 159
    .line 160
    .line 161
    move-result-object p1

    .line 162
    check-cast p1, Lxhd;

    .line 163
    .line 164
    const-string v0, "inline suggestion views are not defined."

    .line 165
    .line 166
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 167
    .line 168
    .line 169
    :cond_4
    iget-object p1, p0, Lpdb;->Y:Lnzf;

    .line 170
    .line 171
    if-nez p1, :cond_5

    .line 172
    .line 173
    new-instance p1, Lpcy;

    .line 174
    .line 175
    invoke-direct {p1, p0}, Lpcy;-><init>(Lpdb;)V

    .line 176
    .line 177
    .line 178
    iput-object p1, p0, Lpdb;->Y:Lnzf;

    .line 179
    .line 180
    iget-object v0, p0, Lpdb;->M:Lpnq;

    .line 181
    .line 182
    invoke-interface {v0, p1}, Lpnq;->b(Lnzf;)V

    .line 183
    .line 184
    .line 185
    :cond_5
    iget-object p1, p0, Lpdb;->b:Landroid/os/Handler;

    .line 186
    .line 187
    iget-object p0, p0, Lpdb;->K:Ljava/lang/Runnable;

    .line 188
    .line 189
    sget-object v0, Lpdc;->a:Lomh;

    .line 190
    .line 191
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 192
    .line 193
    .line 194
    move-result-object v0

    .line 195
    check-cast v0, Ljava/lang/Long;

    .line 196
    .line 197
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 198
    .line 199
    .line 200
    move-result-wide v0

    .line 201
    invoke-virtual {p1, p0, v0, v1}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 202
    .line 203
    .line 204
    goto :goto_0

    .line 205
    :cond_6
    sget-object v0, Lqgi;->d:Lqgi;

    .line 206
    .line 207
    if-ne p1, v0, :cond_7

    .line 208
    .line 209
    iget-object p0, p0, Lpdb;->K:Ljava/lang/Runnable;

    .line 210
    .line 211
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 212
    .line 213
    .line 214
    :cond_7
    :goto_0
    return-void
.end method
