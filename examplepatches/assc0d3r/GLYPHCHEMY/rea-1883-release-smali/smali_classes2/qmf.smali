.class public final Lqmf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;
.implements Lqlv;
.implements Ltqh;


# static fields
.field public static final a:Lomh;


# instance fields
.field public A:Lycb;

.field public final B:Ljava/lang/Runnable;

.field public C:Lycb;

.field public D:Lycb;

.field public final E:Ljava/lang/Runnable;

.field public final F:Lqlp;

.field public G:Lqlw;

.field private final H:Landroid/graphics/Rect;

.field private I:I

.field private J:Lycb;

.field private final K:Ljava/lang/Runnable;

.field private L:I

.field private final M:Ljava/lang/Runnable;

.field private N:Lycb;

.field private final O:Ljava/lang/Runnable;

.field private P:Z

.field private Q:Z

.field private R:Z

.field public b:I

.field public c:F

.field public d:F

.field public e:F

.field public f:F

.field public g:F

.field public h:F

.field public i:F

.field public j:Lqdz;

.field public k:I

.field public l:Z

.field public m:Z

.field public n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

.field public o:Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

.field public p:Z

.field public q:Z

.field public r:Lqwg;

.field public final s:Lqmg;

.field public final t:Lycf;

.field public u:Z

.field public v:J

.field public w:Ljava/util/ArrayList;

.field public x:J

.field public y:J

.field public z:J


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "softKeyDebugMgr"

    .line 2
    .line 3
    invoke-static {v0}, Lxin;->i(Ljava/lang/String;)Lxin;

    .line 4
    .line 5
    .line 6
    const-string v0, "revert_premature_long_press"

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    sput-object v0, Lqmf;->a:Lomh;

    .line 14
    .line 15
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqmg;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, -0x1

    .line 5
    iput v0, p0, Lqmf;->b:I

    .line 6
    .line 7
    const/high16 v0, -0x800000    # Float.NEGATIVE_INFINITY

    .line 8
    .line 9
    iput v0, p0, Lqmf;->c:F

    .line 10
    .line 11
    iput v0, p0, Lqmf;->d:F

    .line 12
    .line 13
    iput v0, p0, Lqmf;->e:F

    .line 14
    .line 15
    iput v0, p0, Lqmf;->f:F

    .line 16
    .line 17
    iput v0, p0, Lqmf;->g:F

    .line 18
    .line 19
    new-instance v0, Landroid/graphics/Rect;

    .line 20
    .line 21
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Lqmf;->H:Landroid/graphics/Rect;

    .line 25
    .line 26
    const/4 v0, 0x0

    .line 27
    iput-object v0, p0, Lqmf;->o:Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 28
    .line 29
    const/4 v1, 0x0

    .line 30
    iput-boolean v1, p0, Lqmf;->p:Z

    .line 31
    .line 32
    iput-boolean v1, p0, Lqmf;->q:Z

    .line 33
    .line 34
    sget-object v1, Lnqi;->b:Lnqi;

    .line 35
    .line 36
    iput-object v1, p0, Lqmf;->t:Lycf;

    .line 37
    .line 38
    const-wide/16 v1, -0x1

    .line 39
    .line 40
    iput-wide v1, p0, Lqmf;->y:J

    .line 41
    .line 42
    sget-object v1, Lybx;->a:Lycb;

    .line 43
    .line 44
    iput-object v1, p0, Lqmf;->J:Lycb;

    .line 45
    .line 46
    new-instance v2, Lpyg;

    .line 47
    .line 48
    const/16 v3, 0xc

    .line 49
    .line 50
    invoke-direct {v2, p0, v3}, Lpyg;-><init>(Ljava/lang/Object;I)V

    .line 51
    .line 52
    .line 53
    iput-object v2, p0, Lqmf;->K:Ljava/lang/Runnable;

    .line 54
    .line 55
    iput-object v1, p0, Lqmf;->A:Lycb;

    .line 56
    .line 57
    new-instance v2, Lpyg;

    .line 58
    .line 59
    const/16 v3, 0xd

    .line 60
    .line 61
    invoke-direct {v2, p0, v3}, Lpyg;-><init>(Ljava/lang/Object;I)V

    .line 62
    .line 63
    .line 64
    iput-object v2, p0, Lqmf;->B:Ljava/lang/Runnable;

    .line 65
    .line 66
    iput-object v1, p0, Lqmf;->C:Lycb;

    .line 67
    .line 68
    new-instance v2, Lpyg;

    .line 69
    .line 70
    const/16 v3, 0xe

    .line 71
    .line 72
    invoke-direct {v2, p0, v3}, Lpyg;-><init>(Ljava/lang/Object;I)V

    .line 73
    .line 74
    .line 75
    iput-object v2, p0, Lqmf;->M:Ljava/lang/Runnable;

    .line 76
    .line 77
    iput-object v1, p0, Lqmf;->D:Lycb;

    .line 78
    .line 79
    new-instance v2, Lpyg;

    .line 80
    .line 81
    const/16 v3, 0x10

    .line 82
    .line 83
    invoke-direct {v2, p0, v3, v0}, Lpyg;-><init>(Lqmf;I[S)V

    .line 84
    .line 85
    .line 86
    iput-object v2, p0, Lqmf;->E:Ljava/lang/Runnable;

    .line 87
    .line 88
    iput-object v1, p0, Lqmf;->N:Lycb;

    .line 89
    .line 90
    new-instance v1, Lpyg;

    .line 91
    .line 92
    const/16 v2, 0x11

    .line 93
    .line 94
    invoke-direct {v1, p0, v2, v0}, Lpyg;-><init>(Lqmf;I[I)V

    .line 95
    .line 96
    .line 97
    iput-object v1, p0, Lqmf;->O:Ljava/lang/Runnable;

    .line 98
    .line 99
    iput-object p2, p0, Lqmf;->s:Lqmg;

    .line 100
    .line 101
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 102
    .line 103
    .line 104
    move-result-object p1

    .line 105
    new-instance p2, Lqlp;

    .line 106
    .line 107
    const v0, 0x7f070136

    .line 108
    .line 109
    .line 110
    invoke-virtual {p1, v0}, Landroid/content/res/Resources;->getDimension(I)F

    .line 111
    .line 112
    .line 113
    move-result v0

    .line 114
    const v1, 0x7f0c001c

    .line 115
    .line 116
    .line 117
    invoke-virtual {p1, v1}, Landroid/content/res/Resources;->getInteger(I)I

    .line 118
    .line 119
    .line 120
    move-result p1

    .line 121
    int-to-long v1, p1

    .line 122
    invoke-direct {p2, v0, v1, v2}, Lqlp;-><init>(FJ)V

    .line 123
    .line 124
    .line 125
    iput-object p2, p0, Lqmf;->F:Lqlp;

    .line 126
    .line 127
    return-void
.end method

.method public static M(Lqdz;)Z
    .locals 1

    .line 1
    sget-object v0, Lqdz;->c:Lqdz;

    .line 2
    .line 3
    if-eq p0, v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Lqdz;->d:Lqdz;

    .line 6
    .line 7
    if-eq p0, v0, :cond_0

    .line 8
    .line 9
    sget-object v0, Lqdz;->e:Lqdz;

    .line 10
    .line 11
    if-eq p0, v0, :cond_0

    .line 12
    .line 13
    sget-object v0, Lqdz;->f:Lqdz;

    .line 14
    .line 15
    if-eq p0, v0, :cond_0

    .line 16
    .line 17
    const/4 p0, 0x0

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x1

    .line 20
    :goto_0
    return p0
.end method

.method public static N(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)Z
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 4
    .line 5
    invoke-static {p0}, Lqmf;->M(Lqdz;)Z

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

.method public static P(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)Z
    .locals 4

    .line 1
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->i:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 7
    .line 8
    sget-object v2, Lqdz;->a:Lqdz;

    .line 9
    .line 10
    const/4 v3, 0x1

    .line 11
    if-eq v0, v2, :cond_0

    .line 12
    .line 13
    sget-object v2, Lqdz;->g:Lqdz;

    .line 14
    .line 15
    if-eq v0, v2, :cond_0

    .line 16
    .line 17
    sget-object v2, Lqdz;->b:Lqdz;

    .line 18
    .line 19
    if-ne v0, v2, :cond_1

    .line 20
    .line 21
    iget-boolean p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->e:Z

    .line 22
    .line 23
    if-eqz p0, :cond_1

    .line 24
    .line 25
    :cond_0
    move v1, v3

    .line 26
    :cond_1
    return v1
.end method

.method static final R(Landroid/view/MotionEvent;)F
    .locals 1

    .line 1
    invoke-virtual {p0}, Landroid/view/MotionEvent;->getRawX()F

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0}, Landroid/view/MotionEvent;->getX()F

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    sub-float/2addr v0, p0

    .line 10
    return v0
.end method

.method static final S(Landroid/view/MotionEvent;)F
    .locals 1

    .line 1
    invoke-virtual {p0}, Landroid/view/MotionEvent;->getRawY()F

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0}, Landroid/view/MotionEvent;->getY()F

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    sub-float/2addr v0, p0

    .line 10
    return v0
.end method

.method private final T(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)J
    .locals 2

    .line 1
    invoke-virtual {p0, p1}, Lqmf;->f(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)J

    .line 2
    .line 3
    .line 4
    move-result-wide p0

    .line 5
    const-wide/16 v0, -0x64

    .line 6
    .line 7
    add-long/2addr p0, v0

    .line 8
    const-wide/16 v0, 0xfa

    .line 9
    .line 10
    invoke-static {v0, v1, p0, p1}, Ljava/lang/Math;->min(JJ)J

    .line 11
    .line 12
    .line 13
    move-result-wide p0

    .line 14
    const-wide/16 v0, 0x0

    .line 15
    .line 16
    invoke-static {p0, p1, v0, v1}, Ljava/lang/Math;->max(JJ)J

    .line 17
    .line 18
    .line 19
    move-result-wide p0

    .line 20
    return-wide p0
.end method

.method private static U(Lqdz;)Lqdz;
    .locals 2

    .line 1
    sget-object v0, Lqdz;->a:Lqdz;

    .line 2
    .line 3
    if-eq p0, v0, :cond_0

    .line 4
    .line 5
    sget-object v1, Lqdz;->g:Lqdz;

    .line 6
    .line 7
    if-ne p0, v1, :cond_1

    .line 8
    .line 9
    :cond_0
    move-object p0, v0

    .line 10
    :cond_1
    return-object p0
.end method

.method private final V()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lqmf;->r()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lqmf;->q()V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0}, Lqmf;->p()V

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Lqmf;->D:Lycb;

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 14
    .line 15
    .line 16
    invoke-direct {p0}, Lqmf;->W()V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method private final W()V
    .locals 1

    .line 1
    iget-object p0, p0, Lqmf;->N:Lycb;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-interface {p0, v0}, Lycb;->cancel(Z)Z

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method private final X(F)V
    .locals 1

    .line 1
    iget-object v0, p0, Lqmf;->s:Lqmg;

    .line 2
    .line 3
    check-cast v0, Lqmd;

    .line 4
    .line 5
    iget v0, v0, Lqmd;->j:I

    .line 6
    .line 7
    int-to-float v0, v0

    .line 8
    cmpl-float p1, p1, v0

    .line 9
    .line 10
    if-lez p1, :cond_0

    .line 11
    .line 12
    invoke-direct {p0}, Lqmf;->ac()V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method private final Y(Landroid/view/View;Landroid/graphics/Rect;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lqmf;->s:Lqmg;

    .line 2
    .line 3
    check-cast p0, Lqmd;

    .line 4
    .line 5
    iget-object p0, p0, Lqmd;->p:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 6
    .line 7
    invoke-static {p1, p0, p2}, Ltrw;->G(Landroid/view/View;Landroid/view/View;Landroid/graphics/Rect;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method private final Z()V
    .locals 4

    .line 1
    iget-boolean v0, p0, Lqmf;->Q:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    iput-boolean v0, p0, Lqmf;->Q:Z

    .line 7
    .line 8
    iget-object p0, p0, Lqmf;->s:Lqmg;

    .line 9
    .line 10
    check-cast p0, Lqmd;

    .line 11
    .line 12
    invoke-virtual {p0}, Lqmd;->a()Lmrd;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-interface {v1}, Lmrd;->v()Z

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    if-eqz v1, :cond_1

    .line 21
    .line 22
    iget-object v1, p0, Lqmd;->a:Lcom/google/android/libraries/inputmethod/widgets/AccessibilityFullScreenPopupView;

    .line 23
    .line 24
    if-eqz v1, :cond_0

    .line 25
    .line 26
    invoke-virtual {p0}, Lqmd;->d()Lqxf;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    iget-object v2, p0, Lqmd;->a:Lcom/google/android/libraries/inputmethod/widgets/AccessibilityFullScreenPopupView;

    .line 31
    .line 32
    const/4 v3, 0x0

    .line 33
    invoke-interface {v1, v2, v3, v0}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 34
    .line 35
    .line 36
    :cond_0
    iget-object p0, p0, Lqmd;->n:Lqmb;

    .line 37
    .line 38
    invoke-interface {p0, v0}, Lqmb;->l(Z)V

    .line 39
    .line 40
    .line 41
    :cond_1
    return-void
.end method

.method private final aa(I)V
    .locals 1

    .line 1
    iget-object p0, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const v0, 0x7f0b03c7

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->d(I)Landroid/view/View;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    if-eqz p0, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    if-eqz p0, :cond_0

    .line 19
    .line 20
    invoke-virtual {p0, p1}, Landroid/graphics/drawable/Drawable;->setLevel(I)Z

    .line 21
    .line 22
    .line 23
    move-result p1

    .line 24
    if-eqz p1, :cond_0

    .line 25
    .line 26
    invoke-virtual {p0}, Landroid/graphics/drawable/Drawable;->invalidateSelf()V

    .line 27
    .line 28
    .line 29
    :cond_0
    return-void
.end method

.method private final ab(J)V
    .locals 5

    .line 1
    iget-object v0, p0, Lqmf;->J:Lycb;

    .line 2
    .line 3
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_5

    .line 8
    .line 9
    iput-wide p1, p0, Lqmf;->z:J

    .line 10
    .line 11
    iget-object p1, p0, Lqmf;->r:Lqwg;

    .line 12
    .line 13
    if-eqz p1, :cond_0

    .line 14
    .line 15
    iget-boolean p2, p0, Lqmf;->R:Z

    .line 16
    .line 17
    if-eqz p2, :cond_0

    .line 18
    .line 19
    new-instance p2, Lpyg;

    .line 20
    .line 21
    const/16 v0, 0xc

    .line 22
    .line 23
    invoke-direct {p2, p0, v0}, Lpyg;-><init>(Ljava/lang/Object;I)V

    .line 24
    .line 25
    .line 26
    iput-object p2, p1, Lqwg;->t:Ljava/lang/Runnable;

    .line 27
    .line 28
    iget-object p1, p0, Lqmf;->t:Lycf;

    .line 29
    .line 30
    iget-object p2, p0, Lqmf;->K:Ljava/lang/Runnable;

    .line 31
    .line 32
    const-wide/16 v0, 0x3e8

    .line 33
    .line 34
    sget-object v2, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 35
    .line 36
    invoke-interface {p1, p2, v0, v1, v2}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    iput-object p1, p0, Lqmf;->J:Lycb;

    .line 41
    .line 42
    goto :goto_3

    .line 43
    :cond_0
    iget-wide v0, p0, Lqmf;->v:J

    .line 44
    .line 45
    const-wide/16 v2, 0x0

    .line 46
    .line 47
    cmp-long p2, v0, v2

    .line 48
    .line 49
    if-gtz p2, :cond_1

    .line 50
    .line 51
    move-wide v0, v2

    .line 52
    goto :goto_1

    .line 53
    :cond_1
    if-eqz p1, :cond_2

    .line 54
    .line 55
    iget-wide p1, p1, Lqwg;->o:J

    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_2
    move-wide p1, v2

    .line 59
    :goto_0
    cmp-long v4, p1, v2

    .line 60
    .line 61
    if-lez v4, :cond_3

    .line 62
    .line 63
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 64
    .line 65
    .line 66
    move-result-wide v0

    .line 67
    sub-long/2addr v0, p1

    .line 68
    invoke-static {v2, v3, v0, v1}, Ljava/lang/Math;->max(JJ)J

    .line 69
    .line 70
    .line 71
    move-result-wide p1

    .line 72
    iget-wide v0, p0, Lqmf;->v:J

    .line 73
    .line 74
    sub-long/2addr v0, p1

    .line 75
    invoke-static {v2, v3, v0, v1}, Ljava/lang/Math;->max(JJ)J

    .line 76
    .line 77
    .line 78
    move-result-wide v0

    .line 79
    :cond_3
    :goto_1
    cmp-long p1, v0, v2

    .line 80
    .line 81
    iget-object p2, p0, Lqmf;->t:Lycf;

    .line 82
    .line 83
    if-lez p1, :cond_4

    .line 84
    .line 85
    iget-object p1, p0, Lqmf;->K:Ljava/lang/Runnable;

    .line 86
    .line 87
    sget-object v2, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 88
    .line 89
    invoke-interface {p2, p1, v0, v1, v2}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 90
    .line 91
    .line 92
    move-result-object p1

    .line 93
    goto :goto_2

    .line 94
    :cond_4
    iget-object p1, p0, Lqmf;->K:Ljava/lang/Runnable;

    .line 95
    .line 96
    invoke-interface {p2, p1}, Lycf;->hV(Ljava/lang/Runnable;)Lycb;

    .line 97
    .line 98
    .line 99
    move-result-object p1

    .line 100
    :goto_2
    iput-object p1, p0, Lqmf;->J:Lycb;

    .line 101
    .line 102
    :cond_5
    :goto_3
    return-void
.end method

.method private final ac()V
    .locals 7

    .line 1
    iget v2, p0, Lqmf;->c:F

    .line 2
    .line 3
    iget v3, p0, Lqmf;->d:F

    .line 4
    .line 5
    const-wide/16 v4, 0x0

    .line 6
    .line 7
    const/high16 v6, -0x80000000

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    move-object v0, p0

    .line 11
    invoke-virtual/range {v0 .. v6}, Lqmf;->D(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;FFJI)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method private final ad()V
    .locals 7

    .line 1
    iget-object v0, p0, Lqmf;->N:Lycb;

    .line 2
    .line 3
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-object v1, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 8
    .line 9
    invoke-direct {p0}, Lqmf;->V()V

    .line 10
    .line 11
    .line 12
    invoke-direct {p0}, Lqmf;->Z()V

    .line 13
    .line 14
    .line 15
    iget-object v2, p0, Lqmf;->G:Lqlw;

    .line 16
    .line 17
    const/4 v3, 0x0

    .line 18
    if-eqz v2, :cond_0

    .line 19
    .line 20
    invoke-virtual {v2}, Lqlw;->a()V

    .line 21
    .line 22
    .line 23
    iput-object v3, p0, Lqmf;->G:Lqlw;

    .line 24
    .line 25
    :cond_0
    iget-object v2, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 26
    .line 27
    const/4 v4, 0x0

    .line 28
    if-eqz v2, :cond_2

    .line 29
    .line 30
    invoke-virtual {v2, p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->j(Ltqh;)V

    .line 31
    .line 32
    .line 33
    iget-object v2, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 34
    .line 35
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->isPressed()Z

    .line 36
    .line 37
    .line 38
    move-result v2

    .line 39
    if-eqz v2, :cond_1

    .line 40
    .line 41
    iget-object v2, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 42
    .line 43
    invoke-virtual {v2, v4}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setPressed(Z)V

    .line 44
    .line 45
    .line 46
    :cond_1
    invoke-direct {p0, v4}, Lqmf;->aa(I)V

    .line 47
    .line 48
    .line 49
    invoke-virtual {p0}, Lqmf;->h()Lmrd;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    iget-object v5, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 54
    .line 55
    invoke-interface {v2, v5}, Lmrd;->m(Landroid/view/View;)V

    .line 56
    .line 57
    .line 58
    iput-object v3, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 59
    .line 60
    :cond_2
    if-eqz v1, :cond_3

    .line 61
    .line 62
    if-nez v0, :cond_3

    .line 63
    .line 64
    const/4 v0, 0x1

    .line 65
    invoke-virtual {v1, v0}, Landroid/view/View;->setPressed(Z)V

    .line 66
    .line 67
    .line 68
    new-instance v0, Ljava/lang/ref/WeakReference;

    .line 69
    .line 70
    invoke-direct {v0, v1}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    .line 71
    .line 72
    .line 73
    sget-object v1, Lnqi;->b:Lnqi;

    .line 74
    .line 75
    new-instance v2, Lpyg;

    .line 76
    .line 77
    const/16 v5, 0xf

    .line 78
    .line 79
    invoke-direct {v2, v0, v5}, Lpyg;-><init>(Ljava/lang/Object;I)V

    .line 80
    .line 81
    .line 82
    const-wide/16 v5, 0x64

    .line 83
    .line 84
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 85
    .line 86
    invoke-interface {v1, v2, v5, v6, v0}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 87
    .line 88
    .line 89
    :cond_3
    const/4 v0, -0x1

    .line 90
    iput v0, p0, Lqmf;->b:I

    .line 91
    .line 92
    iput-object v3, p0, Lqmf;->o:Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 93
    .line 94
    iput-boolean v4, p0, Lqmf;->p:Z

    .line 95
    .line 96
    iput-boolean v4, p0, Lqmf;->q:Z

    .line 97
    .line 98
    iput-object v3, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 99
    .line 100
    const/high16 v0, -0x800000    # Float.NEGATIVE_INFINITY

    .line 101
    .line 102
    iput v0, p0, Lqmf;->c:F

    .line 103
    .line 104
    iput v0, p0, Lqmf;->d:F

    .line 105
    .line 106
    const-wide/16 v1, -0x1

    .line 107
    .line 108
    iput-wide v1, p0, Lqmf;->y:J

    .line 109
    .line 110
    iput v0, p0, Lqmf;->e:F

    .line 111
    .line 112
    iput v0, p0, Lqmf;->f:F

    .line 113
    .line 114
    iput v0, p0, Lqmf;->g:F

    .line 115
    .line 116
    iput-object v3, p0, Lqmf;->j:Lqdz;

    .line 117
    .line 118
    iput v4, p0, Lqmf;->k:I

    .line 119
    .line 120
    iput-boolean v4, p0, Lqmf;->l:Z

    .line 121
    .line 122
    iput-boolean v4, p0, Lqmf;->m:Z

    .line 123
    .line 124
    iput v4, p0, Lqmf;->I:I

    .line 125
    .line 126
    iget-object p0, p0, Lqmf;->F:Lqlp;

    .line 127
    .line 128
    invoke-virtual {p0}, Lqlp;->b()V

    .line 129
    .line 130
    .line 131
    return-void
.end method

.method private final ae(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)Z
    .locals 3

    .line 1
    sget-object v0, Lqdz;->b:Lqdz;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lqmf;->l(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p1, 0x0

    .line 13
    :goto_0
    const/4 v1, 0x0

    .line 14
    if-eqz p1, :cond_1

    .line 15
    .line 16
    sget-object v2, Lqdz;->a:Lqdz;

    .line 17
    .line 18
    if-eq p1, v2, :cond_1

    .line 19
    .line 20
    sget-object v2, Lqdz;->g:Lqdz;

    .line 21
    .line 22
    if-ne p1, v2, :cond_3

    .line 23
    .line 24
    :cond_1
    iget-boolean p1, p0, Lqmf;->q:Z

    .line 25
    .line 26
    if-nez p1, :cond_3

    .line 27
    .line 28
    if-eqz v0, :cond_3

    .line 29
    .line 30
    iget-boolean p1, v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->e:Z

    .line 31
    .line 32
    const/4 v0, 0x1

    .line 33
    if-eqz p1, :cond_2

    .line 34
    .line 35
    iget-object p0, p0, Lqmf;->s:Lqmg;

    .line 36
    .line 37
    invoke-interface {p0}, Lqmg;->q()Z

    .line 38
    .line 39
    .line 40
    move-result p0

    .line 41
    if-nez p0, :cond_3

    .line 42
    .line 43
    :cond_2
    move v1, v0

    .line 44
    :cond_3
    return v1
.end method

.method private final af(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;Lqdz;F)Z
    .locals 4

    .line 1
    iget-object v0, p0, Lqmf;->s:Lqmg;

    .line 2
    .line 3
    invoke-interface {v0}, Lqmg;->q()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x1

    .line 8
    if-nez v0, :cond_1

    .line 9
    .line 10
    invoke-virtual {p1, p2}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->d(Lqdz;)Z

    .line 11
    .line 12
    .line 13
    move-result p2

    .line 14
    if-eqz p2, :cond_1

    .line 15
    .line 16
    iget-boolean p0, p0, Lqmf;->u:Z

    .line 17
    .line 18
    const/4 p2, 0x0

    .line 19
    if-eqz p0, :cond_0

    .line 20
    .line 21
    iget-boolean p0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->s:Z

    .line 22
    .line 23
    if-eqz p0, :cond_1

    .line 24
    .line 25
    float-to-double p0, p3

    .line 26
    const-wide/high16 v2, 0x3fd0000000000000L    # 0.25

    .line 27
    .line 28
    cmpl-double p0, p0, v2

    .line 29
    .line 30
    if-gtz p0, :cond_1

    .line 31
    .line 32
    :cond_0
    move v1, p2

    .line 33
    :cond_1
    return v1
.end method

.method private static ag(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)Z
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p0, :cond_0

    .line 3
    .line 4
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->f:Z

    .line 5
    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 9
    .line 10
    sget-object v1, Lqdz;->g:Lqdz;

    .line 11
    .line 12
    if-eq p0, v1, :cond_0

    .line 13
    .line 14
    sget-object v1, Lqdz;->b:Lqdz;

    .line 15
    .line 16
    if-eq p0, v1, :cond_0

    .line 17
    .line 18
    const/4 v0, 0x1

    .line 19
    :cond_0
    return v0
.end method

.method private final ah()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lqmf;->r:Lqwg;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lqwg;->f:Landroid/view/View;

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    check-cast p0, Ltpo;

    .line 10
    .line 11
    invoke-interface {p0}, Ltpo;->i()Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    const/4 p0, 0x0

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x1

    .line 20
    :goto_0
    return p0
.end method


# virtual methods
.method public final A()V
    .locals 5

    .line 1
    iget-object v0, p0, Lqmf;->C:Lycb;

    .line 2
    .line 3
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lqmf;->n()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    sget-object v1, Lqdz;->b:Lqdz;

    .line 16
    .line 17
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->d(Lqdz;)Z

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    if-eqz v1, :cond_0

    .line 22
    .line 23
    iget-object v1, p0, Lqmf;->t:Lycf;

    .line 24
    .line 25
    iget-object v2, p0, Lqmf;->M:Ljava/lang/Runnable;

    .line 26
    .line 27
    invoke-virtual {p0, v0}, Lqmf;->f(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)J

    .line 28
    .line 29
    .line 30
    move-result-wide v3

    .line 31
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 32
    .line 33
    invoke-interface {v1, v2, v3, v4, v0}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    iput-object v0, p0, Lqmf;->C:Lycb;

    .line 38
    .line 39
    :cond_0
    return-void
.end method

.method public final B()V
    .locals 5

    .line 1
    iget-object v0, p0, Lqmf;->A:Lycb;

    .line 2
    .line 3
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_2

    .line 8
    .line 9
    iget-boolean v0, p0, Lqmf;->u:Z

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    iget-object v0, p0, Lqmf;->s:Lqmg;

    .line 14
    .line 15
    invoke-interface {v0}, Lqmg;->e()Lj$/time/Duration;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    invoke-virtual {v0}, Lj$/time/Duration;->toMillis()J

    .line 20
    .line 21
    .line 22
    move-result-wide v0

    .line 23
    long-to-int v0, v0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    invoke-virtual {p0}, Lqmf;->n()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    if-eqz v0, :cond_1

    .line 30
    .line 31
    iget v0, v0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->o:I

    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_1
    const/4 v0, -0x1

    .line 35
    :goto_0
    if-ltz v0, :cond_2

    .line 36
    .line 37
    iget-object v1, p0, Lqmf;->t:Lycf;

    .line 38
    .line 39
    iget-object v2, p0, Lqmf;->B:Ljava/lang/Runnable;

    .line 40
    .line 41
    int-to-long v3, v0

    .line 42
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 43
    .line 44
    invoke-interface {v1, v2, v3, v4, v0}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    iput-object v0, p0, Lqmf;->A:Lycb;

    .line 49
    .line 50
    :cond_2
    return-void
.end method

.method public final C(JI)V
    .locals 1

    .line 1
    iget-object v0, p0, Lqmf;->s:Lqmg;

    .line 2
    .line 3
    invoke-interface {v0, p0}, Lqmg;->o(Lqmf;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, p1, p2, p3}, Lqmf;->t(JI)V

    .line 7
    .line 8
    .line 9
    invoke-direct {p0}, Lqmf;->ad()V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p0}, Lqmf;->L()Z

    .line 13
    .line 14
    .line 15
    move-result p3

    .line 16
    if-eqz p3, :cond_0

    .line 17
    .line 18
    const/4 p3, 0x1

    .line 19
    iput-boolean p3, p0, Lqmf;->m:Z

    .line 20
    .line 21
    invoke-direct {p0, p1, p2}, Lqmf;->ab(J)V

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    invoke-interface {v0, p0}, Lqmg;->j(Lqmf;)V

    .line 26
    .line 27
    .line 28
    :goto_0
    return-void
.end method

.method final D(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;FFJI)V
    .locals 14

    .line 1
    move/from16 v0, p2

    .line 2
    .line 3
    move/from16 v1, p3

    .line 4
    .line 5
    move-wide/from16 v11, p4

    .line 6
    .line 7
    iget v2, p0, Lqmf;->b:I

    .line 8
    .line 9
    iget-object v3, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 10
    .line 11
    move/from16 v13, p6

    .line 12
    .line 13
    invoke-virtual {p0, v11, v12, v13}, Lqmf;->t(JI)V

    .line 14
    .line 15
    .line 16
    invoke-direct {p0}, Lqmf;->ad()V

    .line 17
    .line 18
    .line 19
    if-eqz p1, :cond_0

    .line 20
    .line 21
    iget-object v4, p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->e:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 22
    .line 23
    if-eqz v4, :cond_0

    .line 24
    .line 25
    iput-object p1, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 26
    .line 27
    invoke-virtual {p1, p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->i(Ltqh;)V

    .line 28
    .line 29
    .line 30
    iget-object p1, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 31
    .line 32
    iget-object v4, p0, Lqmf;->H:Landroid/graphics/Rect;

    .line 33
    .line 34
    invoke-direct {p0, p1, v4}, Lqmf;->Y(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 35
    .line 36
    .line 37
    iput-wide v11, p0, Lqmf;->y:J

    .line 38
    .line 39
    iget-boolean p1, p0, Lqmf;->P:Z

    .line 40
    .line 41
    if-eqz p1, :cond_1

    .line 42
    .line 43
    invoke-virtual {p0, v11, v12}, Lqmf;->u(J)V

    .line 44
    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_0
    invoke-virtual {p0, v11, v12}, Lqmf;->u(J)V

    .line 48
    .line 49
    .line 50
    :cond_1
    :goto_0
    iput v2, p0, Lqmf;->b:I

    .line 51
    .line 52
    iput v0, p0, Lqmf;->c:F

    .line 53
    .line 54
    iput v1, p0, Lqmf;->d:F

    .line 55
    .line 56
    iput v0, p0, Lqmf;->e:F

    .line 57
    .line 58
    iput v1, p0, Lqmf;->f:F

    .line 59
    .line 60
    if-eqz v3, :cond_2

    .line 61
    .line 62
    iget-object p1, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 63
    .line 64
    if-eq v3, p1, :cond_2

    .line 65
    .line 66
    const/4 p1, 0x1

    .line 67
    iput-boolean p1, p0, Lqmf;->l:Z

    .line 68
    .line 69
    :cond_2
    sget-object v2, Lqdz;->h:Lqdz;

    .line 70
    .line 71
    invoke-virtual {p0, v2}, Lqmf;->l(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 72
    .line 73
    .line 74
    move-result-object p1

    .line 75
    if-eqz p1, :cond_3

    .line 76
    .line 77
    iget-object v0, p0, Lqmf;->s:Lqmg;

    .line 78
    .line 79
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 80
    .line 81
    .line 82
    move-result-object v3

    .line 83
    invoke-virtual {p0}, Lqmf;->n()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 84
    .line 85
    .line 86
    move-result-object v4

    .line 87
    invoke-virtual {p0}, Lqmf;->g()J

    .line 88
    .line 89
    .line 90
    move-result-wide v5

    .line 91
    const/4 v9, 0x0

    .line 92
    const/4 v10, 0x1

    .line 93
    const/4 v7, 0x1

    .line 94
    const/4 v8, 0x0

    .line 95
    move-object v1, p0

    .line 96
    invoke-interface/range {v0 .. v13}, Lqmg;->f(Lqmf;Lqdz;Lqey;Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;JZZIZJI)V

    .line 97
    .line 98
    .line 99
    :cond_3
    return-void
.end method

.method public final E()V
    .locals 2

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    invoke-virtual {p0, v0, v1}, Lqmf;->u(J)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Lqmf;->ad()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final F(J)V
    .locals 25

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-wide/from16 v1, p1

    .line 4
    .line 5
    const-string v3, "TouchActionBundle.showPopup"

    .line 6
    .line 7
    invoke-static {v3}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    :try_start_0
    invoke-virtual {v0}, Lqmf;->r()V

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0}, Lqmf;->K()Z

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    if-eqz v3, :cond_13

    .line 18
    .line 19
    iget-object v3, v0, Lqmf;->o:Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 20
    .line 21
    invoke-virtual {v3}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->d()Z

    .line 22
    .line 23
    .line 24
    move-result v3

    .line 25
    if-eqz v3, :cond_13

    .line 26
    .line 27
    invoke-virtual {v0}, Lqmf;->O()Z

    .line 28
    .line 29
    .line 30
    move-result v3

    .line 31
    if-eqz v3, :cond_13

    .line 32
    .line 33
    invoke-virtual {v0}, Lqmf;->n()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    iget-object v4, v0, Lqmf;->o:Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 38
    .line 39
    iget-object v4, v4, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 40
    .line 41
    if-eqz v3, :cond_13

    .line 42
    .line 43
    iget-object v3, v3, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->n:Lqgu;

    .line 44
    .line 45
    sget-object v5, Lqgu;->a:Lqgu;

    .line 46
    .line 47
    if-eq v3, v5, :cond_13

    .line 48
    .line 49
    sget-object v5, Lqdz;->a:Lqdz;

    .line 50
    .line 51
    if-ne v4, v5, :cond_0

    .line 52
    .line 53
    sget-object v4, Lqgu;->b:Lqgu;

    .line 54
    .line 55
    if-ne v3, v4, :cond_13

    .line 56
    .line 57
    :cond_0
    iget-object v3, v0, Lqmf;->s:Lqmg;

    .line 58
    .line 59
    move-object v4, v3

    .line 60
    check-cast v4, Lqmd;

    .line 61
    .line 62
    iget-object v7, v4, Lqmd;->p:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 63
    .line 64
    if-eqz v7, :cond_14

    .line 65
    .line 66
    invoke-virtual {v7}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getWindowToken()Landroid/os/IBinder;

    .line 67
    .line 68
    .line 69
    move-result-object v4

    .line 70
    if-eqz v4, :cond_14

    .line 71
    .line 72
    iget-object v4, v0, Lqmf;->r:Lqwg;

    .line 73
    .line 74
    if-nez v4, :cond_1

    .line 75
    .line 76
    move-object v4, v3

    .line 77
    check-cast v4, Lqmd;

    .line 78
    .line 79
    iget-object v4, v4, Lqmd;->n:Lqmb;

    .line 80
    .line 81
    invoke-interface {v4}, Lqmb;->c()Lqwg;

    .line 82
    .line 83
    .line 84
    move-result-object v4

    .line 85
    iput-object v4, v0, Lqmf;->r:Lqwg;

    .line 86
    .line 87
    :cond_1
    iget-object v11, v0, Lqmf;->o:Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 88
    .line 89
    iget-object v4, v0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 90
    .line 91
    iget-object v14, v11, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 92
    .line 93
    sget-object v15, Lqdz;->b:Lqdz;

    .line 94
    .line 95
    const/4 v6, 0x0

    .line 96
    const/4 v8, 0x1

    .line 97
    const/4 v9, 0x0

    .line 98
    if-ne v14, v15, :cond_4

    .line 99
    .line 100
    iput-boolean v8, v0, Lqmf;->Q:Z

    .line 101
    .line 102
    move-object v10, v3

    .line 103
    check-cast v10, Lqmd;

    .line 104
    .line 105
    invoke-virtual {v10}, Lqmd;->a()Lmrd;

    .line 106
    .line 107
    .line 108
    move-result-object v10

    .line 109
    invoke-interface {v10}, Lmrd;->v()Z

    .line 110
    .line 111
    .line 112
    move-result v10

    .line 113
    if-eqz v10, :cond_3

    .line 114
    .line 115
    move-object v10, v3

    .line 116
    check-cast v10, Lqmd;

    .line 117
    .line 118
    iget-object v10, v10, Lqmd;->a:Lcom/google/android/libraries/inputmethod/widgets/AccessibilityFullScreenPopupView;

    .line 119
    .line 120
    if-nez v10, :cond_2

    .line 121
    .line 122
    move-object v10, v3

    .line 123
    check-cast v10, Lqmd;

    .line 124
    .line 125
    iget-object v10, v10, Lqmd;->b:Landroid/content/Context;

    .line 126
    .line 127
    const v12, 0x7f0e002b

    .line 128
    .line 129
    .line 130
    invoke-static {v10, v12, v6}, Landroid/view/View;->inflate(Landroid/content/Context;ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 131
    .line 132
    .line 133
    move-result-object v10

    .line 134
    check-cast v10, Lcom/google/android/libraries/inputmethod/widgets/AccessibilityFullScreenPopupView;

    .line 135
    .line 136
    move-object v12, v3

    .line 137
    check-cast v12, Lqmd;

    .line 138
    .line 139
    iput-object v10, v12, Lqmd;->a:Lcom/google/android/libraries/inputmethod/widgets/AccessibilityFullScreenPopupView;

    .line 140
    .line 141
    move-object v10, v3

    .line 142
    check-cast v10, Lqmd;

    .line 143
    .line 144
    iget-object v10, v10, Lqmd;->a:Lcom/google/android/libraries/inputmethod/widgets/AccessibilityFullScreenPopupView;

    .line 145
    .line 146
    move-object v12, v3

    .line 147
    check-cast v12, Lqmd;

    .line 148
    .line 149
    iget-object v12, v12, Lqmd;->p:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 150
    .line 151
    invoke-virtual {v10, v12}, Lcom/google/android/libraries/inputmethod/widgets/AccessibilityFullScreenPopupView;->a(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V

    .line 152
    .line 153
    .line 154
    :cond_2
    move-object v10, v3

    .line 155
    check-cast v10, Lqmd;

    .line 156
    .line 157
    invoke-virtual {v10}, Lqmd;->d()Lqxf;

    .line 158
    .line 159
    .line 160
    move-result-object v16

    .line 161
    move-object v10, v3

    .line 162
    check-cast v10, Lqmd;

    .line 163
    .line 164
    iget-object v10, v10, Lqmd;->a:Lcom/google/android/libraries/inputmethod/widgets/AccessibilityFullScreenPopupView;

    .line 165
    .line 166
    move-object v12, v3

    .line 167
    check-cast v12, Lqmd;

    .line 168
    .line 169
    iget-object v12, v12, Lqmd;->p:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 170
    .line 171
    const/16 v20, 0x0

    .line 172
    .line 173
    const/16 v21, 0x0

    .line 174
    .line 175
    const/16 v19, 0x0

    .line 176
    .line 177
    move-object/from16 v17, v10

    .line 178
    .line 179
    move-object/from16 v18, v12

    .line 180
    .line 181
    invoke-interface/range {v16 .. v21}, Lqxf;->E(Landroid/view/View;Landroid/view/View;III)V

    .line 182
    .line 183
    .line 184
    move-object v10, v3

    .line 185
    check-cast v10, Lqmd;

    .line 186
    .line 187
    iget-object v10, v10, Lqmd;->a:Lcom/google/android/libraries/inputmethod/widgets/AccessibilityFullScreenPopupView;

    .line 188
    .line 189
    invoke-virtual {v10}, Lcom/google/android/libraries/inputmethod/widgets/AccessibilityFullScreenPopupView;->b()V

    .line 190
    .line 191
    .line 192
    check-cast v3, Lqmd;

    .line 193
    .line 194
    iget-object v3, v3, Lqmd;->n:Lqmb;

    .line 195
    .line 196
    invoke-interface {v3, v8}, Lqmb;->l(Z)V

    .line 197
    .line 198
    .line 199
    :cond_3
    iput-boolean v8, v0, Lqmf;->P:Z

    .line 200
    .line 201
    invoke-virtual {v0}, Lqmf;->h()Lmrd;

    .line 202
    .line 203
    .line 204
    move-result-object v3

    .line 205
    invoke-interface {v3}, Lmrd;->w()Z

    .line 206
    .line 207
    .line 208
    move-result v3

    .line 209
    iput-boolean v3, v0, Lqmf;->R:Z

    .line 210
    .line 211
    goto :goto_0

    .line 212
    :cond_4
    invoke-direct {v0}, Lqmf;->Z()V

    .line 213
    .line 214
    .line 215
    iput-boolean v9, v0, Lqmf;->P:Z

    .line 216
    .line 217
    iput-boolean v9, v0, Lqmf;->R:Z

    .line 218
    .line 219
    :goto_0
    iget-object v3, v0, Lqmf;->r:Lqwg;

    .line 220
    .line 221
    if-eqz v3, :cond_11

    .line 222
    .line 223
    iget v10, v0, Lqmf;->e:F

    .line 224
    .line 225
    move v12, v10

    .line 226
    iget v10, v0, Lqmf;->f:F

    .line 227
    .line 228
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->e()Landroid/view/ViewGroup;

    .line 229
    .line 230
    .line 231
    move-result-object v13

    .line 232
    iget-object v9, v4, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->e:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 233
    .line 234
    if-eqz v9, :cond_5

    .line 235
    .line 236
    invoke-virtual {v9, v15}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->d(Lqdz;)Z

    .line 237
    .line 238
    .line 239
    move-result v9

    .line 240
    if-eqz v9, :cond_5

    .line 241
    .line 242
    move/from16 v17, v8

    .line 243
    .line 244
    goto :goto_1

    .line 245
    :cond_5
    const/16 v17, 0x0

    .line 246
    .line 247
    :goto_1
    iput-object v7, v3, Lqwg;->s:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 248
    .line 249
    iget-wide v8, v3, Lqwg;->m:J

    .line 250
    .line 251
    move-object/from16 v19, v7

    .line 252
    .line 253
    const-wide/16 v6, 0x0

    .line 254
    .line 255
    cmp-long v8, v8, v6

    .line 256
    .line 257
    if-nez v8, :cond_6

    .line 258
    .line 259
    iput-wide v1, v3, Lqwg;->m:J

    .line 260
    .line 261
    iput-wide v6, v3, Lqwg;->n:J

    .line 262
    .line 263
    :cond_6
    iget v6, v11, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->g:I

    .line 264
    .line 265
    if-eqz v6, :cond_7

    .line 266
    .line 267
    iget-object v7, v3, Lqwg;->a:Landroid/content/Context;

    .line 268
    .line 269
    invoke-static {v7, v6}, Lslw;->k(Landroid/content/Context;I)I

    .line 270
    .line 271
    .line 272
    move-result v6

    .line 273
    goto :goto_2

    .line 274
    :cond_7
    iget v6, v3, Lqwg;->i:I

    .line 275
    .line 276
    :goto_2
    if-nez v6, :cond_8

    .line 277
    .line 278
    invoke-virtual {v3, v1, v2}, Lqwg;->a(J)V

    .line 279
    .line 280
    .line 281
    const/4 v5, 0x0

    .line 282
    goto/16 :goto_5

    .line 283
    .line 284
    :cond_8
    iget v1, v3, Lqwg;->h:I

    .line 285
    .line 286
    if-eq v6, v1, :cond_a

    .line 287
    .line 288
    iput v6, v3, Lqwg;->h:I

    .line 289
    .line 290
    iget-object v1, v3, Lqwg;->j:Landroid/util/SparseArray;

    .line 291
    .line 292
    invoke-virtual {v1, v6}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 293
    .line 294
    .line 295
    move-result-object v2

    .line 296
    check-cast v2, Landroid/view/View;

    .line 297
    .line 298
    iput-object v2, v3, Lqwg;->f:Landroid/view/View;

    .line 299
    .line 300
    iget-object v2, v3, Lqwg;->f:Landroid/view/View;

    .line 301
    .line 302
    if-nez v2, :cond_9

    .line 303
    .line 304
    iget-object v2, v3, Lqwg;->a:Landroid/content/Context;

    .line 305
    .line 306
    iget v6, v3, Lqwg;->h:I

    .line 307
    .line 308
    const/4 v7, 0x0

    .line 309
    invoke-static {v2, v6, v7}, Landroid/view/View;->inflate(Landroid/content/Context;ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 310
    .line 311
    .line 312
    move-result-object v2

    .line 313
    iput-object v2, v3, Lqwg;->f:Landroid/view/View;

    .line 314
    .line 315
    iget v2, v3, Lqwg;->h:I

    .line 316
    .line 317
    iget-object v6, v3, Lqwg;->f:Landroid/view/View;

    .line 318
    .line 319
    invoke-virtual {v1, v2, v6}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 320
    .line 321
    .line 322
    :cond_9
    iget-object v1, v3, Lqwg;->d:Ltpn;

    .line 323
    .line 324
    invoke-virtual {v1}, Ltpn;->removeAllViews()V

    .line 325
    .line 326
    .line 327
    iget-object v2, v3, Lqwg;->f:Landroid/view/View;

    .line 328
    .line 329
    invoke-virtual {v1, v2}, Ltpn;->addView(Landroid/view/View;)V

    .line 330
    .line 331
    .line 332
    iget-object v2, v3, Lqwg;->e:Landroid/view/View;

    .line 333
    .line 334
    invoke-virtual {v1, v2}, Ltpn;->addView(Landroid/view/View;)V

    .line 335
    .line 336
    .line 337
    :cond_a
    const/4 v1, 0x3

    .line 338
    new-array v1, v1, [I

    .line 339
    .line 340
    const/16 v2, 0x1022

    .line 341
    .line 342
    const/4 v6, 0x2

    .line 343
    aput v2, v1, v6

    .line 344
    .line 345
    sget-boolean v2, Lmqs;->a:Z

    .line 346
    .line 347
    const v8, 0x7f140859

    .line 348
    .line 349
    .line 350
    if-eqz v2, :cond_b

    .line 351
    .line 352
    iget-object v9, v3, Lqwg;->e:Landroid/view/View;

    .line 353
    .line 354
    const/4 v6, 0x1

    .line 355
    invoke-virtual {v9, v6}, Landroid/view/View;->setAccessibilityLiveRegion(I)V

    .line 356
    .line 357
    .line 358
    iget-object v6, v3, Lqwg;->l:Lmrd;

    .line 359
    .line 360
    const/4 v7, 0x0

    .line 361
    new-array v0, v7, [Ljava/lang/Object;

    .line 362
    .line 363
    invoke-interface {v6, v8, v0}, Lmrd;->B(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 364
    .line 365
    .line 366
    move-result-object v0

    .line 367
    invoke-interface {v6, v0}, Lmrd;->b(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 368
    .line 369
    .line 370
    move-result-object v0

    .line 371
    invoke-virtual {v9, v0}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 372
    .line 373
    .line 374
    const/4 v7, 0x0

    .line 375
    goto :goto_3

    .line 376
    :cond_b
    iget-object v0, v3, Lqwg;->l:Lmrd;

    .line 377
    .line 378
    const/4 v7, 0x0

    .line 379
    new-array v6, v7, [Ljava/lang/Object;

    .line 380
    .line 381
    invoke-interface {v0, v8, v6}, Lmrd;->e(I[Ljava/lang/Object;)V

    .line 382
    .line 383
    .line 384
    :goto_3
    iget-object v0, v3, Lqwg;->f:Landroid/view/View;

    .line 385
    .line 386
    move-object v6, v0

    .line 387
    check-cast v6, Ltpo;

    .line 388
    .line 389
    iget-object v0, v3, Lqwg;->u:Landroid/view/View$OnClickListener;

    .line 390
    .line 391
    invoke-interface {v6, v0}, Ltpo;->f(Landroid/view/View$OnClickListener;)V

    .line 392
    .line 393
    .line 394
    invoke-interface {v6}, Ltpo;->m()V

    .line 395
    .line 396
    .line 397
    if-eqz v17, :cond_c

    .line 398
    .line 399
    if-ne v14, v5, :cond_c

    .line 400
    .line 401
    move v5, v7

    .line 402
    move v9, v12

    .line 403
    move-object v8, v13

    .line 404
    move-object/from16 v7, v19

    .line 405
    .line 406
    const/4 v0, 0x2

    .line 407
    const/4 v13, 0x1

    .line 408
    const/16 v18, 0x1

    .line 409
    .line 410
    move-object v12, v1

    .line 411
    goto :goto_4

    .line 412
    :cond_c
    move v5, v7

    .line 413
    move v9, v12

    .line 414
    move-object v8, v13

    .line 415
    const/4 v0, 0x2

    .line 416
    const/16 v18, 0x1

    .line 417
    .line 418
    move-object v12, v1

    .line 419
    move v13, v5

    .line 420
    move-object/from16 v7, v19

    .line 421
    .line 422
    :goto_4
    const/4 v1, 0x0

    .line 423
    invoke-interface/range {v6 .. v13}, Ltpo;->b(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Landroid/view/View;FFLcom/google/android/libraries/inputmethod/metadata/ActionDef;[IZ)Lqey;

    .line 424
    .line 425
    .line 426
    move-result-object v7

    .line 427
    iput-object v7, v3, Lqwg;->g:Lqey;

    .line 428
    .line 429
    invoke-interface {v6}, Ltpo;->k()Z

    .line 430
    .line 431
    .line 432
    move-result v7

    .line 433
    if-eqz v7, :cond_e

    .line 434
    .line 435
    iget-object v7, v3, Lqwg;->p:Landroid/view/View;

    .line 436
    .line 437
    if-eqz v7, :cond_e

    .line 438
    .line 439
    iget-object v9, v3, Lqwg;->r:Landroid/view/View;

    .line 440
    .line 441
    if-nez v9, :cond_d

    .line 442
    .line 443
    iget-object v9, v3, Lqwg;->a:Landroid/content/Context;

    .line 444
    .line 445
    const v10, 0x7f0e064a

    .line 446
    .line 447
    .line 448
    invoke-static {v9, v10, v1}, Landroid/view/View;->inflate(Landroid/content/Context;ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 449
    .line 450
    .line 451
    move-result-object v1

    .line 452
    iput-object v1, v3, Lqwg;->r:Landroid/view/View;

    .line 453
    .line 454
    :cond_d
    iget-object v1, v3, Lqwg;->r:Landroid/view/View;

    .line 455
    .line 456
    invoke-virtual {v7}, Landroid/view/View;->getOutlineProvider()Landroid/view/ViewOutlineProvider;

    .line 457
    .line 458
    .line 459
    move-result-object v9

    .line 460
    invoke-virtual {v1, v9}, Landroid/view/View;->setOutlineProvider(Landroid/view/ViewOutlineProvider;)V

    .line 461
    .line 462
    .line 463
    iget-object v1, v3, Lqwg;->r:Landroid/view/View;

    .line 464
    .line 465
    invoke-virtual {v7}, Landroid/view/View;->getClipToOutline()Z

    .line 466
    .line 467
    .line 468
    move-result v9

    .line 469
    invoke-virtual {v1, v9}, Landroid/view/View;->setClipToOutline(Z)V

    .line 470
    .line 471
    .line 472
    iget-object v1, v3, Lqwg;->k:Lqxf;

    .line 473
    .line 474
    iget-object v9, v3, Lqwg;->r:Landroid/view/View;

    .line 475
    .line 476
    const/16 v23, 0x0

    .line 477
    .line 478
    const/16 v24, 0x0

    .line 479
    .line 480
    const v22, 0xa366

    .line 481
    .line 482
    .line 483
    move-object/from16 v19, v1

    .line 484
    .line 485
    move-object/from16 v21, v7

    .line 486
    .line 487
    move-object/from16 v20, v9

    .line 488
    .line 489
    invoke-interface/range {v19 .. v24}, Lqxf;->E(Landroid/view/View;Landroid/view/View;III)V

    .line 490
    .line 491
    .line 492
    :cond_e
    invoke-interface {v6}, Ltpo;->n()V

    .line 493
    .line 494
    .line 495
    iget-object v1, v3, Lqwg;->f:Landroid/view/View;

    .line 496
    .line 497
    check-cast v1, Ltpo;

    .line 498
    .line 499
    iget-object v6, v3, Lqwg;->k:Lqxf;

    .line 500
    .line 501
    iget-object v7, v3, Lqwg;->d:Ltpn;

    .line 502
    .line 503
    invoke-interface {v6, v7}, Lqxf;->A(Landroid/view/View;)Z

    .line 504
    .line 505
    .line 506
    move-result v9

    .line 507
    iget-object v10, v3, Lqwg;->v:Lucg;

    .line 508
    .line 509
    invoke-interface {v1, v10, v9}, Ltpo;->p(Lucg;Z)Landroid/animation/Animator;

    .line 510
    .line 511
    .line 512
    move-result-object v9

    .line 513
    invoke-static {}, Lqyi;->v()Lqye;

    .line 514
    .line 515
    .line 516
    move-result-object v10

    .line 517
    invoke-virtual {v10, v8}, Lqye;->e(Landroid/view/View;)V

    .line 518
    .line 519
    .line 520
    invoke-virtual {v10, v7}, Lqye;->F(Landroid/view/View;)V

    .line 521
    .line 522
    .line 523
    aget v7, v12, v0

    .line 524
    .line 525
    invoke-virtual {v10, v7}, Lqye;->w(I)V

    .line 526
    .line 527
    .line 528
    aget v7, v12, v5

    .line 529
    .line 530
    invoke-virtual {v10, v7}, Lqye;->K(I)V

    .line 531
    .line 532
    .line 533
    aget v7, v12, v18

    .line 534
    .line 535
    invoke-virtual {v10, v7}, Lqye;->L(I)V

    .line 536
    .line 537
    .line 538
    iget-object v7, v3, Lqwg;->q:Lqxg;

    .line 539
    .line 540
    iput-object v7, v10, Lqye;->h:Lqxg;

    .line 541
    .line 542
    iput-object v9, v10, Lqye;->c:Landroid/animation/Animator;

    .line 543
    .line 544
    invoke-interface {v1}, Ltpo;->j()Z

    .line 545
    .line 546
    .line 547
    move-result v1

    .line 548
    invoke-virtual {v10, v1}, Lqye;->g(Z)V

    .line 549
    .line 550
    .line 551
    invoke-virtual {v10}, Lqye;->c()Lqyi;

    .line 552
    .line 553
    .line 554
    move-result-object v1

    .line 555
    invoke-interface {v6, v1}, Lqxf;->v(Lqyi;)V

    .line 556
    .line 557
    .line 558
    if-eqz v2, :cond_f

    .line 559
    .line 560
    iget-object v1, v3, Lqwg;->e:Landroid/view/View;

    .line 561
    .line 562
    invoke-virtual {v1, v5}, Landroid/view/View;->setVisibility(I)V

    .line 563
    .line 564
    .line 565
    :cond_f
    if-eqz v17, :cond_12

    .line 566
    .line 567
    if-ne v14, v15, :cond_12

    .line 568
    .line 569
    iget-object v1, v3, Lqwg;->c:Lpxm;

    .line 570
    .line 571
    invoke-interface {v1}, Lpxm;->h()Z

    .line 572
    .line 573
    .line 574
    move-result v2

    .line 575
    if-eqz v2, :cond_12

    .line 576
    .line 577
    if-eqz v9, :cond_10

    .line 578
    .line 579
    new-instance v0, Lhrm;

    .line 580
    .line 581
    const/4 v1, 0x4

    .line 582
    invoke-direct {v0, v3, v8, v1}, Lhrm;-><init>(Lqwg;Landroid/view/View;I)V

    .line 583
    .line 584
    .line 585
    invoke-virtual {v9, v0}, Landroid/animation/Animator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 586
    .line 587
    .line 588
    goto :goto_5

    .line 589
    :cond_10
    invoke-interface {v1, v8, v0}, Lpxm;->d(Landroid/view/View;I)V

    .line 590
    .line 591
    .line 592
    goto :goto_5

    .line 593
    :cond_11
    move v5, v9

    .line 594
    :cond_12
    :goto_5
    invoke-direct/range {p0 .. p0}, Lqmf;->ah()Z

    .line 595
    .line 596
    .line 597
    move-result v0

    .line 598
    if-nez v0, :cond_14

    .line 599
    .line 600
    invoke-direct/range {p0 .. p0}, Lqmf;->W()V

    .line 601
    .line 602
    .line 603
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->isPressed()Z

    .line 604
    .line 605
    .line 606
    move-result v0

    .line 607
    if-eqz v0, :cond_14

    .line 608
    .line 609
    invoke-virtual {v4, v5}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setPressed(Z)V

    .line 610
    .line 611
    .line 612
    invoke-virtual/range {p0 .. p0}, Lqmf;->h()Lmrd;

    .line 613
    .line 614
    .line 615
    move-result-object v0

    .line 616
    invoke-interface {v0, v4}, Lmrd;->m(Landroid/view/View;)V

    .line 617
    .line 618
    .line 619
    goto :goto_6

    .line 620
    :cond_13
    invoke-virtual/range {p0 .. p0}, Lqmf;->L()Z

    .line 621
    .line 622
    .line 623
    move-result v0

    .line 624
    if-eqz v0, :cond_14

    .line 625
    .line 626
    invoke-direct/range {p0 .. p2}, Lqmf;->ab(J)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 627
    .line 628
    .line 629
    :cond_14
    :goto_6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 630
    .line 631
    .line 632
    return-void

    .line 633
    :catchall_0
    move-exception v0

    .line 634
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 635
    .line 636
    .line 637
    throw v0
.end method

.method public final G()V
    .locals 2

    .line 1
    iget-object v0, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lqmf;->H:Landroid/graphics/Rect;

    .line 6
    .line 7
    invoke-direct {p0, v0, v1}, Lqmf;->Y(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final H(Landroid/view/MotionEvent;I)V
    .locals 8

    .line 1
    const-string v0, "TouchActionBundle.updateTargetView"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lqmf;->s:Lqmg;

    .line 7
    .line 8
    move-object v1, v0

    .line 9
    check-cast v1, Lqmd;

    .line 10
    .line 11
    iget-object v1, v1, Lqmd;->n:Lqmb;

    .line 12
    .line 13
    invoke-interface {v1, p1, p2}, Lqmb;->a(Landroid/view/MotionEvent;I)Landroid/view/View;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    instance-of v2, v1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 18
    .line 19
    if-eqz v2, :cond_1

    .line 20
    .line 21
    move-object v2, v1

    .line 22
    check-cast v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 23
    .line 24
    check-cast v0, Lqmd;

    .line 25
    .line 26
    iget-object v0, v0, Lqmd;->o:Lqmh;

    .line 27
    .line 28
    iget-object v0, v0, Lqmh;->a:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 29
    .line 30
    invoke-virtual {v0}, Ljava/util/concurrent/CopyOnWriteArrayList;->iterator()Ljava/util/Iterator;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 35
    .line 36
    .line 37
    move-result v1

    .line 38
    if-eqz v1, :cond_0

    .line 39
    .line 40
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    check-cast v1, Lqmf;

    .line 45
    .line 46
    iget-object v1, v1, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 47
    .line 48
    if-eq v1, v2, :cond_1

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_0
    invoke-virtual {p1, p2}, Landroid/view/MotionEvent;->getX(I)F

    .line 52
    .line 53
    .line 54
    move-result v3

    .line 55
    invoke-virtual {p1, p2}, Landroid/view/MotionEvent;->getY(I)F

    .line 56
    .line 57
    .line 58
    move-result v4

    .line 59
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 60
    .line 61
    .line 62
    move-result-wide v5

    .line 63
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getDeviceId()I

    .line 64
    .line 65
    .line 66
    move-result v7

    .line 67
    move-object v1, p0

    .line 68
    invoke-virtual/range {v1 .. v7}, Lqmf;->D(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;FFJI)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 69
    .line 70
    .line 71
    :cond_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 72
    .line 73
    .line 74
    return-void

    .line 75
    :catchall_0
    move-exception v0

    .line 76
    move-object p0, v0

    .line 77
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 78
    .line 79
    .line 80
    throw p0
.end method

.method public final I(Landroid/view/MotionEvent;Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;II)Z
    .locals 15

    .line 1
    iget-object v0, p0, Lqmf;->r:Lqwg;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-virtual {v0}, Lqwg;->b()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    const/4 v0, 0x1

    .line 12
    move/from16 v1, p3

    .line 13
    .line 14
    move/from16 v2, p4

    .line 15
    .line 16
    if-ne v1, v2, :cond_0

    .line 17
    .line 18
    iget-object v1, p0, Lqmf;->r:Lqwg;

    .line 19
    .line 20
    iget v2, p0, Lqmf;->e:F

    .line 21
    .line 22
    iget v3, p0, Lqmf;->f:F

    .line 23
    .line 24
    invoke-virtual {v1, v2, v3, v0}, Lqwg;->c(FFZ)Z

    .line 25
    .line 26
    .line 27
    :cond_0
    iget-object v1, p0, Lqmf;->r:Lqwg;

    .line 28
    .line 29
    iget-object v4, v1, Lqwg;->g:Lqey;

    .line 30
    .line 31
    if-eqz v4, :cond_2

    .line 32
    .line 33
    invoke-virtual {p0}, Lqmf;->j()Lqdz;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    iput-object v1, p0, Lqmf;->j:Lqdz;

    .line 38
    .line 39
    iget v1, v4, Lqey;->c:I

    .line 40
    .line 41
    iput v1, p0, Lqmf;->k:I

    .line 42
    .line 43
    iget-object v3, p0, Lqmf;->j:Lqdz;

    .line 44
    .line 45
    if-eqz v3, :cond_2

    .line 46
    .line 47
    iget-object v1, p0, Lqmf;->s:Lqmg;

    .line 48
    .line 49
    invoke-virtual {p0}, Lqmf;->n()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 50
    .line 51
    .line 52
    move-result-object v5

    .line 53
    invoke-virtual {p0}, Lqmf;->g()J

    .line 54
    .line 55
    .line 56
    move-result-wide v6

    .line 57
    invoke-virtual/range {p1 .. p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 58
    .line 59
    .line 60
    move-result-wide v12

    .line 61
    invoke-virtual/range {p1 .. p1}, Landroid/view/MotionEvent;->getDeviceId()I

    .line 62
    .line 63
    .line 64
    move-result v14

    .line 65
    const/4 v8, 0x0

    .line 66
    const/4 v9, 0x0

    .line 67
    const/4 v10, 0x0

    .line 68
    const/4 v11, 0x1

    .line 69
    move-object v2, p0

    .line 70
    invoke-interface/range {v1 .. v14}, Lqmg;->f(Lqmf;Lqdz;Lqey;Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;JZZIZJI)V

    .line 71
    .line 72
    .line 73
    iget-object v1, p0, Lqmf;->j:Lqdz;

    .line 74
    .line 75
    move-object/from16 v3, p2

    .line 76
    .line 77
    invoke-virtual {p0, v3, v1}, Lqmf;->y(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;Lqdz;)V

    .line 78
    .line 79
    .line 80
    goto :goto_0

    .line 81
    :cond_1
    const/4 v0, 0x0

    .line 82
    :cond_2
    :goto_0
    return v0
.end method

.method public final J()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->isEnabled()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 12
    .line 13
    iget-boolean p0, p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->i:Z

    .line 14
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

.method public final K()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lqmf;->o:Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 2
    .line 3
    if-eqz p0, :cond_0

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

.method public final L()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lqmf;->r:Lqwg;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lqwg;->d()Z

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

.method public final O()Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Lqmf;->n()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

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

.method public final Q(Landroid/view/MotionEvent;I)Z
    .locals 1

    .line 1
    invoke-virtual {p0, p1}, Lqmf;->x(Landroid/view/MotionEvent;)V

    .line 2
    .line 3
    .line 4
    iget v0, p0, Lqmf;->b:I

    .line 5
    .line 6
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->findPointerIndex(I)I

    .line 7
    .line 8
    .line 9
    move-result p1

    .line 10
    if-eq p1, p2, :cond_0

    .line 11
    .line 12
    const/4 p0, 0x0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    invoke-virtual {p0}, Lqmf;->O()Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    :goto_0
    return p0
.end method

.method public final a(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    if-ne v0, p1, :cond_0

    .line 4
    .line 5
    invoke-direct {p0}, Lqmf;->ac()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final b(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    if-ne v0, p1, :cond_4

    .line 4
    .line 5
    iget-boolean v0, p0, Lqmf;->p:Z

    .line 6
    .line 7
    if-eqz v0, :cond_4

    .line 8
    .line 9
    iget-object v0, p0, Lqmf;->o:Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 14
    .line 15
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->g(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    iput-object v0, p0, Lqmf;->o:Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 20
    .line 21
    :cond_0
    invoke-static {v0}, Lqmf;->ag(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)Z

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    iget-object v0, p0, Lqmf;->A:Lycb;

    .line 26
    .line 27
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    if-nez v0, :cond_1

    .line 32
    .line 33
    if-nez p1, :cond_1

    .line 34
    .line 35
    invoke-virtual {p0}, Lqmf;->q()V

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_1
    iget-object v0, p0, Lqmf;->A:Lycb;

    .line 40
    .line 41
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 42
    .line 43
    .line 44
    move-result v0

    .line 45
    if-eqz v0, :cond_2

    .line 46
    .line 47
    if-eqz p1, :cond_2

    .line 48
    .line 49
    invoke-virtual {p0}, Lqmf;->B()V

    .line 50
    .line 51
    .line 52
    :cond_2
    :goto_0
    iget-object p1, p0, Lqmf;->o:Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 53
    .line 54
    invoke-direct {p0, p1}, Lqmf;->ae(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)Z

    .line 55
    .line 56
    .line 57
    move-result p1

    .line 58
    iget-object v0, p0, Lqmf;->C:Lycb;

    .line 59
    .line 60
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 61
    .line 62
    .line 63
    move-result v0

    .line 64
    if-nez v0, :cond_3

    .line 65
    .line 66
    if-nez p1, :cond_3

    .line 67
    .line 68
    invoke-virtual {p0}, Lqmf;->p()V

    .line 69
    .line 70
    .line 71
    goto :goto_1

    .line 72
    :cond_3
    iget-object v0, p0, Lqmf;->C:Lycb;

    .line 73
    .line 74
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 75
    .line 76
    .line 77
    move-result v0

    .line 78
    if-eqz v0, :cond_4

    .line 79
    .line 80
    if-eqz p1, :cond_4

    .line 81
    .line 82
    invoke-virtual {p0}, Lqmf;->A()V

    .line 83
    .line 84
    .line 85
    :cond_4
    :goto_1
    return-void
.end method

.method public final c(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    if-ne v0, p1, :cond_0

    .line 4
    .line 5
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->isShown()Z

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    if-nez p1, :cond_0

    .line 10
    .line 11
    invoke-direct {p0}, Lqmf;->ac()V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final close()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lqmf;->E()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lqmf;->r:Lqwg;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iget-object v1, p0, Lqmf;->s:Lqmg;

    .line 9
    .line 10
    check-cast v1, Lqmd;

    .line 11
    .line 12
    iget-object v1, v1, Lqmd;->n:Lqmb;

    .line 13
    .line 14
    invoke-interface {v1, v0}, Lqmb;->i(Lqwg;)V

    .line 15
    .line 16
    .line 17
    const/4 v0, 0x0

    .line 18
    iput-object v0, p0, Lqmf;->r:Lqwg;

    .line 19
    .line 20
    :cond_0
    return-void
.end method

.method public final d()I
    .locals 1

    .line 1
    iget-object v0, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->isEnabled()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 12
    .line 13
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getId()I

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 p0, 0x0

    .line 19
    :goto_0
    return p0
.end method

.method public final e()I
    .locals 1

    .line 1
    sget-object v0, Lqdz;->a:Lqdz;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lqmf;->l(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    iget p0, p0, Lqey;->c:I

    .line 16
    .line 17
    :goto_0
    return p0
.end method

.method public final f(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)J
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    iget-boolean v1, p0, Lqmf;->l:Z

    .line 3
    .line 4
    if-eq v0, v1, :cond_0

    .line 5
    .line 6
    const/high16 v0, 0x3f800000    # 1.0f

    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const v0, 0x3fcccccd    # 1.6f

    .line 10
    .line 11
    .line 12
    :goto_0
    iget-object p0, p0, Lqmf;->s:Lqmg;

    .line 13
    .line 14
    invoke-interface {p0}, Lqmg;->e()Lj$/time/Duration;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    invoke-virtual {p0}, Lj$/time/Duration;->toMillis()J

    .line 19
    .line 20
    .line 21
    move-result-wide v1

    .line 22
    iget p0, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->q:I

    .line 23
    .line 24
    int-to-long p0, p0

    .line 25
    invoke-static {p0, p1, v1, v2}, Ljava/lang/Math;->max(JJ)J

    .line 26
    .line 27
    .line 28
    move-result-wide p0

    .line 29
    long-to-float p0, p0

    .line 30
    mul-float/2addr p0, v0

    .line 31
    float-to-long p0, p0

    .line 32
    return-wide p0
.end method

.method public final g()J
    .locals 2

    .line 1
    iget-object v0, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->isEnabled()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 12
    .line 13
    iget-wide v0, p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->f:J

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const-wide/16 v0, 0x0

    .line 17
    .line 18
    :goto_0
    return-wide v0
.end method

.method public final h()Lmrd;
    .locals 0

    .line 1
    iget-object p0, p0, Lqmf;->s:Lqmg;

    .line 2
    .line 3
    invoke-interface {p0}, Lqmg;->a()Lmrd;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final i(FFLqdz;)Lqdz;
    .locals 4

    .line 1
    invoke-virtual {p0}, Lqmf;->O()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_c

    .line 7
    .line 8
    sget-object v0, Lqdz;->b:Lqdz;

    .line 9
    .line 10
    if-eq p3, v0, :cond_f

    .line 11
    .line 12
    iget v0, p0, Lqmf;->c:F

    .line 13
    .line 14
    const/high16 v2, -0x800000    # Float.NEGATIVE_INFINITY

    .line 15
    .line 16
    cmpl-float v0, v0, v2

    .line 17
    .line 18
    if-eqz v0, :cond_d

    .line 19
    .line 20
    iget v0, p0, Lqmf;->d:F

    .line 21
    .line 22
    cmpl-float v0, v0, v2

    .line 23
    .line 24
    if-eqz v0, :cond_d

    .line 25
    .line 26
    iget-object v0, p0, Lqmf;->s:Lqmg;

    .line 27
    .line 28
    invoke-interface {v0}, Lqmg;->q()Z

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    if-nez v2, :cond_e

    .line 33
    .line 34
    invoke-virtual {p0}, Lqmf;->n()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 35
    .line 36
    .line 37
    move-result-object v2

    .line 38
    iget-boolean v3, p0, Lqmf;->u:Z

    .line 39
    .line 40
    if-eqz v3, :cond_0

    .line 41
    .line 42
    if-eqz v2, :cond_b

    .line 43
    .line 44
    iget-boolean v2, v2, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->s:Z

    .line 45
    .line 46
    if-eqz v2, :cond_b

    .line 47
    .line 48
    :cond_0
    iget v2, p0, Lqmf;->c:F

    .line 49
    .line 50
    sub-float/2addr p1, v2

    .line 51
    iget v2, p0, Lqmf;->d:F

    .line 52
    .line 53
    sub-float/2addr p2, v2

    .line 54
    iget-object v2, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 55
    .line 56
    iget-object v2, v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->e:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 57
    .line 58
    if-eqz v2, :cond_1

    .line 59
    .line 60
    iget-object v2, v2, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->m:Lqgv;

    .line 61
    .line 62
    if-nez v2, :cond_2

    .line 63
    .line 64
    :cond_1
    sget-object v2, Lqgv;->c:Lqgv;

    .line 65
    .line 66
    :cond_2
    if-nez v2, :cond_3

    .line 67
    .line 68
    sget-object v2, Lqgv;->c:Lqgv;

    .line 69
    .line 70
    :cond_3
    invoke-virtual {v2}, Lqgv;->ordinal()I

    .line 71
    .line 72
    .line 73
    move-result v2

    .line 74
    if-eqz v2, :cond_7

    .line 75
    .line 76
    const/4 v3, 0x1

    .line 77
    if-eq v2, v3, :cond_6

    .line 78
    .line 79
    const/4 v3, 0x3

    .line 80
    if-eq v2, v3, :cond_5

    .line 81
    .line 82
    const/4 v3, 0x4

    .line 83
    if-eq v2, v3, :cond_4

    .line 84
    .line 85
    check-cast v0, Lqmd;

    .line 86
    .line 87
    iget v0, v0, Lqmd;->g:I

    .line 88
    .line 89
    goto :goto_0

    .line 90
    :cond_4
    check-cast v0, Lqmd;

    .line 91
    .line 92
    iget v0, v0, Lqmd;->i:I

    .line 93
    .line 94
    goto :goto_0

    .line 95
    :cond_5
    check-cast v0, Lqmd;

    .line 96
    .line 97
    iget v0, v0, Lqmd;->h:I

    .line 98
    .line 99
    goto :goto_0

    .line 100
    :cond_6
    check-cast v0, Lqmd;

    .line 101
    .line 102
    iget v0, v0, Lqmd;->f:I

    .line 103
    .line 104
    goto :goto_0

    .line 105
    :cond_7
    check-cast v0, Lqmd;

    .line 106
    .line 107
    iget v0, v0, Lqmd;->e:I

    .line 108
    .line 109
    :goto_0
    invoke-static {p2}, Ljava/lang/Math;->abs(F)F

    .line 110
    .line 111
    .line 112
    move-result v2

    .line 113
    invoke-static {p1}, Ljava/lang/Math;->abs(F)F

    .line 114
    .line 115
    .line 116
    move-result v3

    .line 117
    cmpl-float v2, v2, v3

    .line 118
    .line 119
    int-to-float v3, v0

    .line 120
    if-lez v2, :cond_9

    .line 121
    .line 122
    cmpl-float p1, p2, v3

    .line 123
    .line 124
    if-lez p1, :cond_8

    .line 125
    .line 126
    sget-object p3, Lqdz;->d:Lqdz;

    .line 127
    .line 128
    goto :goto_1

    .line 129
    :cond_8
    neg-int p1, v0

    .line 130
    int-to-float p1, p1

    .line 131
    cmpg-float p1, p2, p1

    .line 132
    .line 133
    if-gez p1, :cond_b

    .line 134
    .line 135
    sget-object p3, Lqdz;->c:Lqdz;

    .line 136
    .line 137
    goto :goto_1

    .line 138
    :cond_9
    cmpl-float p2, p1, v3

    .line 139
    .line 140
    if-lez p2, :cond_a

    .line 141
    .line 142
    sget-object p3, Lqdz;->f:Lqdz;

    .line 143
    .line 144
    goto :goto_1

    .line 145
    :cond_a
    neg-int p2, v0

    .line 146
    int-to-float p2, p2

    .line 147
    cmpg-float p1, p1, p2

    .line 148
    .line 149
    if-gez p1, :cond_b

    .line 150
    .line 151
    sget-object p3, Lqdz;->e:Lqdz;

    .line 152
    .line 153
    goto :goto_1

    .line 154
    :cond_b
    iget-boolean p0, p0, Lqmf;->q:Z

    .line 155
    .line 156
    if-eqz p0, :cond_d

    .line 157
    .line 158
    :cond_c
    move-object p3, v1

    .line 159
    goto :goto_1

    .line 160
    :cond_d
    sget-object p0, Lqdz;->g:Lqdz;

    .line 161
    .line 162
    if-eq p3, p0, :cond_f

    .line 163
    .line 164
    :cond_e
    sget-object p3, Lqdz;->a:Lqdz;

    .line 165
    .line 166
    :cond_f
    :goto_1
    return-object p3
.end method

.method public final j()Lqdz;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lqmf;->K()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lqmf;->o:Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 8
    .line 9
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    return-object p0
.end method

.method public final k(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;
    .locals 0

    .line 1
    iget-object p0, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->g(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    return-object p0
.end method

.method public final l(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lqmf;->n()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->a(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    return-object p0
.end method

.method public final m()Lcom/google/android/libraries/inputmethod/metadata/ActionDef;
    .locals 5

    .line 1
    sget-object v0, Lqdz;->a:Lqdz;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lqmf;->l(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object v1, p0, Lqmf;->j:Lqdz;

    .line 10
    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    iget-object v1, p0, Lqmf;->s:Lqmg;

    .line 14
    .line 15
    iget-object v2, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 16
    .line 17
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 18
    .line 19
    .line 20
    move-result-object v3

    .line 21
    iget v3, v3, Lqey;->c:I

    .line 22
    .line 23
    if-eqz v2, :cond_0

    .line 24
    .line 25
    check-cast v1, Lqmd;

    .line 26
    .line 27
    iget-object v4, v1, Lqmd;->q:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 28
    .line 29
    if-ne v4, v2, :cond_0

    .line 30
    .line 31
    iget v1, v1, Lqmd;->r:I

    .line 32
    .line 33
    if-ne v1, v3, :cond_0

    .line 34
    .line 35
    sget-object v1, Lqdz;->g:Lqdz;

    .line 36
    .line 37
    invoke-virtual {p0, v1}, Lqmf;->l(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    if-eqz p0, :cond_0

    .line 42
    .line 43
    move-object v0, p0

    .line 44
    :cond_0
    return-object v0
.end method

.method public final n()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;
    .locals 1

    .line 1
    iget-object v0, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->isEnabled()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 12
    .line 13
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->e:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 p0, 0x0

    .line 17
    :goto_0
    return-object p0
.end method

.method public final o(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;ZZZJI)V
    .locals 17

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    .line 1
    iget-boolean v2, v0, Lqmf;->p:Z

    const/4 v10, 0x0

    if-eqz v2, :cond_1

    iget-object v2, v0, Lqmf;->o:Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    if-ne v2, v1, :cond_1

    iget-object v1, v0, Lqmf;->G:Lqlw;

    if-eqz v1, :cond_12

    invoke-virtual {v1}, Lqlw;->c()Z

    move-result v1

    if-eqz v1, :cond_12

    iget-object v1, v0, Lqmf;->G:Lqlw;

    iget v0, v0, Lqmf;->f:F

    iget v2, v1, Lqlw;->d:F

    sub-float/2addr v0, v2

    iget-object v2, v1, Lqlw;->c:Landroid/animation/AnimatorSet;

    if-eqz v2, :cond_12

    .line 2
    invoke-virtual {v2}, Landroid/animation/AnimatorSet;->isRunning()Z

    move-result v2

    if-eqz v2, :cond_12

    iget-object v2, v1, Lqlw;->c:Landroid/animation/AnimatorSet;

    .line 3
    invoke-virtual {v2}, Landroid/animation/AnimatorSet;->isPaused()Z

    move-result v2

    if-nez v2, :cond_0

    iget-object v2, v1, Lqlw;->c:Landroid/animation/AnimatorSet;

    .line 4
    invoke-virtual {v2}, Landroid/animation/AnimatorSet;->pause()V

    :cond_0
    iget v2, v1, Lqlw;->e:F

    div-float/2addr v0, v2

    const/high16 v2, 0x3f800000    # 1.0f

    .line 5
    invoke-static {v2, v0}, Ljava/lang/Math;->min(FF)F

    move-result v0

    invoke-static {v10, v0}, Ljava/lang/Math;->max(FF)F

    move-result v0

    iput v0, v1, Lqlw;->p:F

    iget-object v2, v1, Lqlw;->c:Landroid/animation/AnimatorSet;

    .line 6
    invoke-static {v2}, Lk$$ExternalSyntheticApiModelOutline0;->m(Landroid/animation/AnimatorSet;)J

    move-result-wide v2

    long-to-float v2, v2

    mul-float/2addr v0, v2

    iget-object v1, v1, Lqlw;->c:Landroid/animation/AnimatorSet;

    float-to-long v2, v0

    .line 7
    invoke-static {v1, v2, v3}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/animation/AnimatorSet;J)V

    return-void

    .line 8
    :cond_1
    invoke-direct {v0}, Lqmf;->V()V

    const/4 v11, 0x0

    iput v11, v0, Lqmf;->L:I

    iget-object v12, v0, Lqmf;->o:Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    iput-object v1, v0, Lqmf;->o:Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    const/4 v13, 0x1

    iput-boolean v13, v0, Lqmf;->p:Z

    if-eqz v1, :cond_6

    if-eqz p4, :cond_3

    invoke-static {v1}, Lqmf;->P(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)Z

    move-result v2

    if-eqz v2, :cond_3

    iget-object v2, v0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    if-eqz v2, :cond_3

    iget-boolean v2, v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->h:Z

    if-eqz v2, :cond_2

    iget-object v2, v0, Lqmf;->D:Lycb;

    .line 9
    invoke-interface {v2}, Lycb;->isDone()Z

    move-result v2

    if-eqz v2, :cond_3

    .line 10
    invoke-virtual {v0}, Lqmf;->n()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    move-result-object v2

    if-eqz v2, :cond_3

    iget-object v3, v0, Lqmf;->t:Lycf;

    iget-object v4, v0, Lqmf;->E:Ljava/lang/Runnable;

    .line 11
    invoke-direct {v0, v2}, Lqmf;->T(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)J

    move-result-wide v5

    sget-object v2, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 12
    invoke-interface {v3, v4, v5, v6, v2}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    move-result-object v2

    iput-object v2, v0, Lqmf;->D:Lycb;

    goto :goto_0

    :cond_2
    move v14, v13

    goto :goto_1

    :cond_3
    :goto_0
    move v14, v11

    :goto_1
    if-nez p2, :cond_4

    iget-boolean v2, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->h:Z

    if-nez v2, :cond_4

    iget-object v2, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->d:Lwyx;

    .line 13
    invoke-virtual {v2}, Lwyx;->size()I

    move-result v2

    if-le v2, v13, :cond_5

    :cond_4
    iget-object v2, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    sget-object v3, Lqdz;->b:Lqdz;

    if-eq v2, v3, :cond_5

    move-wide/from16 v7, p5

    .line 14
    invoke-virtual {v0, v7, v8}, Lqmf;->F(J)V

    goto :goto_2

    :cond_5
    move-wide/from16 v7, p5

    .line 15
    :goto_2
    invoke-virtual {v0}, Lqmf;->n()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    move-result-object v2

    .line 16
    invoke-virtual {v0}, Lqmf;->g()J

    move-result-wide v3

    const/4 v5, 0x1

    move/from16 v6, p3

    move/from16 v9, p7

    .line 17
    invoke-virtual/range {v0 .. v9}, Lqmf;->w(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;JZZJI)V

    iget v2, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->k:I

    .line 18
    invoke-direct {v0, v2}, Lqmf;->aa(I)V

    invoke-static {v1}, Lqmf;->ag(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)Z

    move-result v2

    if-eqz v2, :cond_7

    .line 19
    invoke-virtual {v0}, Lqmf;->B()V

    iget-object v2, v0, Lqmf;->F:Lqlp;

    .line 20
    invoke-virtual {v2}, Lqlp;->a()V

    goto :goto_3

    :cond_6
    move v14, v11

    .line 21
    :cond_7
    :goto_3
    invoke-direct/range {p0 .. p1}, Lqmf;->ae(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)Z

    move-result v2

    if-eqz v2, :cond_8

    .line 22
    invoke-virtual {v0}, Lqmf;->A()V

    iget-object v2, v0, Lqmf;->F:Lqlp;

    .line 23
    invoke-virtual {v2}, Lqlp;->a()V

    :cond_8
    iget-object v2, v0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    if-eqz v2, :cond_d

    if-eqz v1, :cond_d

    iget-object v2, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    sget-object v3, Lqdz;->d:Lqdz;

    if-ne v2, v3, :cond_d

    iget-object v2, v0, Lqmf;->s:Lqmg;

    move-object v3, v2

    check-cast v3, Lqmd;

    iget-boolean v3, v3, Lqmd;->m:Z

    if-eqz v3, :cond_d

    .line 24
    invoke-interface {v2}, Lqmg;->r()Z

    move-result v2

    if-nez v2, :cond_d

    .line 25
    invoke-virtual {v0}, Lqmf;->n()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    move-result-object v2

    if-eqz v2, :cond_d

    sget-object v3, Lqdz;->c:Lqdz;

    .line 26
    invoke-virtual {v2, v3}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->d(Lqdz;)Z

    move-result v2

    if-nez v2, :cond_d

    iget-object v2, v0, Lqmf;->G:Lqlw;

    if-nez v2, :cond_9

    .line 27
    new-instance v2, Lqlw;

    invoke-direct {v2, v0}, Lqlw;-><init>(Lqlv;)V

    iput-object v2, v0, Lqmf;->G:Lqlw;

    .line 28
    :cond_9
    invoke-virtual {v2}, Lqlw;->c()Z

    move-result v2

    if-nez v2, :cond_c

    iget-object v2, v0, Lqmf;->G:Lqlw;

    iget v3, v0, Lqmf;->f:F

    iput v3, v2, Lqlw;->d:F

    iget-object v3, v2, Lqlw;->b:Lqlv;

    check-cast v3, Lqmf;

    iget-object v3, v3, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    if-eqz v3, :cond_c

    .line 29
    invoke-virtual {v3}, Landroid/view/View;->getHeight()I

    move-result v4

    int-to-float v4, v4

    const v5, 0x3e4ccccd    # 0.2f

    mul-float/2addr v4, v5

    iput v4, v2, Lqlw;->e:F

    cmpl-float v4, v4, v10

    if-eqz v4, :cond_c

    .line 30
    invoke-virtual {v3}, Landroid/view/View;->getContext()Landroid/content/Context;

    move-result-object v4

    const v5, 0x7f0b05e9

    .line 31
    invoke-virtual {v3, v5}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v5

    check-cast v5, Landroid/widget/TextView;

    const v6, 0x7f0b05f0

    .line 32
    invoke-virtual {v3, v6}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v6

    check-cast v6, Landroid/widget/TextView;

    const/4 v7, 0x0

    if-eqz v5, :cond_b

    if-eqz v6, :cond_b

    .line 33
    invoke-static {v6}, Lqlw;->b(Landroid/widget/TextView;)Z

    move-result v8

    const/4 v9, 0x3

    const v12, 0x7f020050

    const/4 v15, 0x2

    if-eqz v8, :cond_a

    .line 34
    invoke-static {v4, v12}, Landroid/animation/AnimatorInflater;->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;

    move-result-object v3

    .line 35
    invoke-virtual {v3, v5}, Landroid/animation/Animator;->setTarget(Ljava/lang/Object;)V

    .line 36
    invoke-virtual {v5}, Landroid/widget/TextView;->getTextColors()Landroid/content/res/ColorStateList;

    move-result-object v4

    invoke-virtual {v4}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    move-result v4

    iput v4, v2, Lqlw;->f:I

    .line 37
    invoke-virtual {v6}, Landroid/widget/TextView;->getTextColors()Landroid/content/res/ColorStateList;

    move-result-object v4

    invoke-virtual {v4}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    move-result v4

    iput v4, v2, Lqlw;->g:I

    .line 38
    invoke-virtual {v5}, Landroid/widget/TextView;->getTypeface()Landroid/graphics/Typeface;

    move-result-object v4

    iput-object v4, v2, Lqlw;->h:Landroid/graphics/Typeface;

    .line 39
    invoke-virtual {v6}, Landroid/widget/TextView;->getTypeface()Landroid/graphics/Typeface;

    move-result-object v4

    iput-object v4, v2, Lqlw;->i:Landroid/graphics/Typeface;

    .line 40
    invoke-virtual {v5}, Landroid/widget/TextView;->getTextSize()F

    move-result v4

    .line 41
    invoke-virtual {v5}, Landroid/widget/TextView;->getScaleX()F

    move-result v7

    .line 42
    invoke-virtual {v5}, Landroid/widget/TextView;->getScaleY()F

    move-result v8

    .line 43
    invoke-virtual {v6}, Landroid/widget/TextView;->getTextSize()F

    move-result v12

    move/from16 v16, v10

    .line 44
    invoke-virtual {v6}, Landroid/widget/TextView;->getScaleX()F

    move-result v10

    iput v10, v2, Lqlw;->j:F

    .line 45
    invoke-virtual {v6}, Landroid/widget/TextView;->getScaleY()F

    move-result v10

    iput v10, v2, Lqlw;->k:F

    mul-float/2addr v7, v4

    div-float/2addr v7, v12

    iput v7, v2, Lqlw;->l:F

    mul-float/2addr v8, v4

    div-float/2addr v8, v12

    iput v8, v2, Lqlw;->m:F

    .line 46
    invoke-virtual {v5}, Landroid/widget/TextView;->getX()F

    move-result v4

    .line 47
    invoke-virtual {v5}, Landroid/widget/TextView;->getPivotX()F

    move-result v7

    add-float/2addr v4, v7

    .line 48
    invoke-virtual {v6}, Landroid/widget/TextView;->getX()F

    move-result v7

    sub-float/2addr v4, v7

    .line 49
    invoke-virtual {v6}, Landroid/widget/TextView;->getPivotX()F

    move-result v7

    sub-float/2addr v4, v7

    iput v4, v2, Lqlw;->n:F

    .line 50
    invoke-virtual {v5}, Landroid/widget/TextView;->getY()F

    move-result v4

    .line 51
    invoke-virtual {v5}, Landroid/widget/TextView;->getPivotY()F

    move-result v5

    add-float/2addr v4, v5

    .line 52
    invoke-virtual {v6}, Landroid/widget/TextView;->getY()F

    move-result v5

    sub-float/2addr v4, v5

    .line 53
    invoke-virtual {v6}, Landroid/widget/TextView;->getPivotY()F

    move-result v5

    sub-float/2addr v4, v5

    iput v4, v2, Lqlw;->o:F

    .line 54
    new-instance v7, Landroid/animation/AnimatorSet;

    invoke-direct {v7}, Landroid/animation/AnimatorSet;-><init>()V

    const/4 v4, 0x6

    new-array v4, v4, [Landroid/animation/Animator;

    aput-object v3, v4, v11

    iget v3, v2, Lqlw;->g:I

    iget v5, v2, Lqlw;->f:I

    filled-new-array {v3, v5}, [I

    move-result-object v3

    const-string v5, "textColor"

    .line 55
    invoke-static {v6, v5, v3}, Landroid/animation/ObjectAnimator;->ofArgb(Ljava/lang/Object;Ljava/lang/String;[I)Landroid/animation/ObjectAnimator;

    move-result-object v3

    aput-object v3, v4, v13

    iget v3, v2, Lqlw;->j:F

    iget v5, v2, Lqlw;->l:F

    new-array v8, v15, [F

    aput v3, v8, v11

    aput v5, v8, v13

    const-string v3, "scaleX"

    .line 56
    invoke-static {v6, v3, v8}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    move-result-object v3

    aput-object v3, v4, v15

    iget v3, v2, Lqlw;->k:F

    iget v5, v2, Lqlw;->m:F

    new-array v8, v15, [F

    aput v3, v8, v11

    aput v5, v8, v13

    const-string v3, "scaleY"

    .line 57
    invoke-static {v6, v3, v8}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    move-result-object v3

    aput-object v3, v4, v9

    iget v3, v2, Lqlw;->n:F

    new-array v5, v15, [F

    aput v16, v5, v11

    aput v3, v5, v13

    const-string v3, "translationX"

    .line 58
    invoke-static {v6, v3, v5}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    move-result-object v3

    const/4 v5, 0x4

    aput-object v3, v4, v5

    iget v3, v2, Lqlw;->o:F

    new-array v5, v15, [F

    aput v16, v5, v11

    aput v3, v5, v13

    const-string v3, "translationY"

    .line 59
    invoke-static {v6, v3, v5}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    move-result-object v3

    const/4 v5, 0x5

    aput-object v3, v4, v5

    .line 60
    invoke-virtual {v7, v4}, Landroid/animation/AnimatorSet;->playTogether([Landroid/animation/Animator;)V

    sget-object v3, Lqlw;->a:Lj$/time/Duration;

    .line 61
    invoke-virtual {v3}, Lj$/time/Duration;->toMillis()J

    move-result-wide v3

    invoke-virtual {v7, v3, v4}, Landroid/animation/AnimatorSet;->setDuration(J)Landroid/animation/AnimatorSet;

    move-result-object v3

    .line 62
    invoke-static {}, La;->af()Landroid/animation/TimeInterpolator;

    move-result-object v4

    .line 63
    invoke-virtual {v3, v4}, Landroid/animation/AnimatorSet;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    new-instance v3, Lqlt;

    .line 64
    invoke-direct {v3, v2, v6}, Lqlt;-><init>(Lqlw;Landroid/widget/TextView;)V

    invoke-virtual {v7, v3}, Landroid/animation/AnimatorSet;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    goto :goto_4

    :cond_a
    const v8, 0x7f0b05f7

    .line 65
    invoke-virtual {v3, v8}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v3

    check-cast v3, Landroid/widget/TextView;

    if-eqz v3, :cond_b

    .line 66
    invoke-static {v4, v12}, Landroid/animation/AnimatorInflater;->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;

    move-result-object v7

    .line 67
    invoke-virtual {v7, v5}, Landroid/animation/Animator;->setTarget(Ljava/lang/Object;)V

    .line 68
    new-array v5, v9, [Landroid/animation/Animator;

    .line 69
    aput-object v7, v5, v11

    const v7, 0x7f020014

    .line 70
    invoke-static {v4, v7}, Landroid/animation/AnimatorInflater;->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;

    move-result-object v7

    .line 71
    invoke-virtual {v7, v6}, Landroid/animation/Animator;->setTarget(Ljava/lang/Object;)V

    .line 72
    aput-object v7, v5, v13

    .line 73
    invoke-virtual {v6}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;

    move-result-object v6

    invoke-virtual {v3, v6}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 74
    invoke-virtual {v3, v11}, Landroid/widget/TextView;->setVisibility(I)V

    const v6, 0x7f02005b

    .line 75
    invoke-static {v4, v6}, Landroid/animation/AnimatorInflater;->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;

    move-result-object v4

    .line 76
    invoke-virtual {v4, v3}, Landroid/animation/Animator;->setTarget(Ljava/lang/Object;)V

    .line 77
    aput-object v4, v5, v15

    .line 78
    new-instance v7, Landroid/animation/AnimatorSet;

    invoke-direct {v7}, Landroid/animation/AnimatorSet;-><init>()V

    .line 79
    invoke-virtual {v7, v5}, Landroid/animation/AnimatorSet;->playTogether([Landroid/animation/Animator;)V

    sget-object v3, Lqlw;->a:Lj$/time/Duration;

    .line 80
    invoke-virtual {v3}, Lj$/time/Duration;->toMillis()J

    move-result-wide v3

    invoke-virtual {v7, v3, v4}, Landroid/animation/AnimatorSet;->setDuration(J)Landroid/animation/AnimatorSet;

    .line 81
    :cond_b
    :goto_4
    iput-object v7, v2, Lqlw;->c:Landroid/animation/AnimatorSet;

    iget-object v2, v2, Lqlw;->c:Landroid/animation/AnimatorSet;

    if-eqz v2, :cond_c

    .line 82
    invoke-virtual {v2}, Landroid/animation/AnimatorSet;->start()V

    .line 83
    :cond_c
    iput-boolean v13, v0, Lqmf;->q:Z

    goto :goto_5

    .line 84
    :cond_d
    iget-object v2, v0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    if-eqz v2, :cond_11

    .line 85
    invoke-direct {v0}, Lqmf;->ah()Z

    move-result v2

    if-eqz v2, :cond_11

    iget-object v2, v0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    iget-boolean v2, v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->h:Z

    if-eqz v2, :cond_e

    iget-object v2, v0, Lqmf;->N:Lycb;

    .line 86
    invoke-interface {v2}, Lycb;->isDone()Z

    move-result v2

    if-eqz v2, :cond_11

    .line 87
    invoke-virtual {v0}, Lqmf;->n()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    move-result-object v2

    if-eqz v2, :cond_11

    iget-object v3, v0, Lqmf;->t:Lycf;

    iget-object v4, v0, Lqmf;->O:Ljava/lang/Runnable;

    .line 88
    invoke-direct {v0, v2}, Lqmf;->T(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)J

    move-result-wide v5

    sget-object v2, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    invoke-interface {v3, v4, v5, v6, v2}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    move-result-object v2

    iput-object v2, v0, Lqmf;->N:Lycb;

    goto :goto_5

    .line 89
    :cond_e
    invoke-virtual {v0}, Lqmf;->z()V

    .line 90
    invoke-virtual {v0}, Lqmf;->h()Lmrd;

    move-result-object v2

    if-eqz v1, :cond_10

    invoke-static {v1}, Lqmf;->N(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)Z

    move-result v3

    if-nez v3, :cond_f

    invoke-static {v12}, Lqmf;->N(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)Z

    move-result v3

    if-eqz v3, :cond_10

    .line 91
    :cond_f
    invoke-virtual {v1, v11}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c(I)Ljava/lang/String;

    move-result-object v3

    iget-object v4, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->m:Ljava/lang/String;

    .line 92
    invoke-interface {v2, v3, v4}, Lmrd;->c(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    move-result-object v3

    .line 93
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v4

    if-nez v4, :cond_11

    .line 94
    invoke-interface {v2, v3}, Lmrd;->b(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    move-result-object v3

    invoke-interface {v2, v3}, Lmrd;->g(Ljava/lang/CharSequence;)V

    goto :goto_5

    .line 95
    :cond_10
    invoke-interface {v2}, Lmrd;->w()Z

    move-result v3

    if-nez v3, :cond_11

    iget-object v3, v0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 96
    invoke-interface {v2, v3}, Lmrd;->l(Landroid/view/View;)V

    :cond_11
    :goto_5
    if-eqz v14, :cond_12

    .line 97
    iget-object v0, v0, Lqmf;->s:Lqmg;

    .line 98
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    move-result-object v1

    invoke-interface {v0, v1}, Lqmg;->k(Lqey;)V

    :cond_12
    return-void
.end method

.method public final p()V
    .locals 1

    .line 1
    iget-object p0, p0, Lqmf;->C:Lycb;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-interface {p0, v0}, Lycb;->cancel(Z)Z

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final q()V
    .locals 1

    .line 1
    iget-object p0, p0, Lqmf;->A:Lycb;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-interface {p0, v0}, Lycb;->cancel(Z)Z

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final r()V
    .locals 2

    .line 1
    iget-object v0, p0, Lqmf;->J:Lycb;

    .line 2
    .line 3
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_1

    .line 8
    .line 9
    const-wide/16 v0, 0x0

    .line 10
    .line 11
    iput-wide v0, p0, Lqmf;->z:J

    .line 12
    .line 13
    iget-object v0, p0, Lqmf;->r:Lqwg;

    .line 14
    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    const/4 v1, 0x0

    .line 18
    iput-object v1, v0, Lqwg;->t:Ljava/lang/Runnable;

    .line 19
    .line 20
    :cond_0
    iget-object p0, p0, Lqmf;->J:Lycb;

    .line 21
    .line 22
    const/4 v0, 0x0

    .line 23
    invoke-interface {p0, v0}, Lycb;->cancel(Z)Z

    .line 24
    .line 25
    .line 26
    :cond_1
    return-void
.end method

.method public final s(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;JZJI)V
    .locals 14

    .line 1
    iget-object v2, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 2
    .line 3
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 4
    .line 5
    .line 6
    move-result-object v3

    .line 7
    iput-object v2, p0, Lqmf;->j:Lqdz;

    .line 8
    .line 9
    iget v0, v3, Lqey;->c:I

    .line 10
    .line 11
    iput v0, p0, Lqmf;->k:I

    .line 12
    .line 13
    iget v9, p0, Lqmf;->L:I

    .line 14
    .line 15
    add-int/lit8 v0, v9, 0x1

    .line 16
    .line 17
    iput v0, p0, Lqmf;->L:I

    .line 18
    .line 19
    iget-object v0, p0, Lqmf;->s:Lqmg;

    .line 20
    .line 21
    iget-boolean v7, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->e:Z

    .line 22
    .line 23
    iget-boolean v8, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->f:Z

    .line 24
    .line 25
    move-object v1, p0

    .line 26
    move-object/from16 v4, p2

    .line 27
    .line 28
    move-wide/from16 v5, p3

    .line 29
    .line 30
    move/from16 v10, p5

    .line 31
    .line 32
    move-wide/from16 v11, p6

    .line 33
    .line 34
    move/from16 v13, p8

    .line 35
    .line 36
    invoke-interface/range {v0 .. v13}, Lqmg;->f(Lqmf;Lqdz;Lqey;Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;JZZIZJI)V

    .line 37
    .line 38
    .line 39
    return-void
.end method

.method public final t(JI)V
    .locals 14

    .line 1
    sget-object v2, Lqdz;->i:Lqdz;

    .line 2
    .line 3
    invoke-virtual {p0, v2}, Lqmf;->l(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    move-object v1, v0

    .line 10
    iget-object v0, p0, Lqmf;->s:Lqmg;

    .line 11
    .line 12
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 13
    .line 14
    .line 15
    move-result-object v3

    .line 16
    invoke-virtual {p0}, Lqmf;->n()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 17
    .line 18
    .line 19
    move-result-object v4

    .line 20
    invoke-virtual {p0}, Lqmf;->g()J

    .line 21
    .line 22
    .line 23
    move-result-wide v5

    .line 24
    const/4 v9, 0x0

    .line 25
    const/4 v10, 0x1

    .line 26
    const/4 v7, 0x0

    .line 27
    const/4 v8, 0x0

    .line 28
    move-object v1, p0

    .line 29
    move-wide v11, p1

    .line 30
    move/from16 v13, p3

    .line 31
    .line 32
    invoke-interface/range {v0 .. v13}, Lqmg;->f(Lqmf;Lqdz;Lqey;Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;JZZIZJI)V

    .line 33
    .line 34
    .line 35
    :cond_0
    return-void
.end method

.method public final u(J)V
    .locals 1

    .line 1
    iget-object v0, p0, Lqmf;->r:Lqwg;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0, p1, p2}, Lqwg;->a(J)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-direct {p0}, Lqmf;->Z()V

    .line 9
    .line 10
    .line 11
    const/4 p1, 0x0

    .line 12
    iput-boolean p1, p0, Lqmf;->P:Z

    .line 13
    .line 14
    iput-boolean p1, p0, Lqmf;->R:Z

    .line 15
    .line 16
    return-void
.end method

.method public final v(Landroid/view/MotionEvent;I)V
    .locals 10

    .line 1
    invoke-virtual {p0}, Lqmf;->O()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_9

    .line 6
    .line 7
    iget-object v0, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 8
    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    iget-boolean v1, p0, Lqmf;->u:Z

    .line 12
    .line 13
    if-nez v1, :cond_0

    .line 14
    .line 15
    iget-boolean v0, v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->g:Z

    .line 16
    .line 17
    if-nez v0, :cond_a

    .line 18
    .line 19
    :cond_0
    iget-object v0, p0, Lqmf;->r:Lqwg;

    .line 20
    .line 21
    if-eqz v0, :cond_1

    .line 22
    .line 23
    iget-object v1, v0, Lqwg;->f:Landroid/view/View;

    .line 24
    .line 25
    check-cast v1, Ltpo;

    .line 26
    .line 27
    invoke-virtual {v0}, Lqwg;->d()Z

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    if-eqz v0, :cond_1

    .line 32
    .line 33
    invoke-interface {v1}, Ltpo;->h()Z

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    if-eqz v0, :cond_a

    .line 38
    .line 39
    :cond_1
    invoke-virtual {p1, p2}, Landroid/view/MotionEvent;->getX(I)F

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    invoke-virtual {p1, p2}, Landroid/view/MotionEvent;->getY(I)F

    .line 44
    .line 45
    .line 46
    move-result v1

    .line 47
    invoke-virtual {p0}, Lqmf;->n()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 48
    .line 49
    .line 50
    move-result-object v2

    .line 51
    iget-object v3, p0, Lqmf;->H:Landroid/graphics/Rect;

    .line 52
    .line 53
    invoke-virtual {v3}, Landroid/graphics/Rect;->width()I

    .line 54
    .line 55
    .line 56
    move-result v4

    .line 57
    const/4 v5, 0x1

    .line 58
    invoke-static {v5, v4}, Ljava/lang/Math;->max(II)I

    .line 59
    .line 60
    .line 61
    move-result v4

    .line 62
    invoke-virtual {v3}, Landroid/graphics/Rect;->height()I

    .line 63
    .line 64
    .line 65
    move-result v6

    .line 66
    invoke-static {v5, v6}, Ljava/lang/Math;->max(II)I

    .line 67
    .line 68
    .line 69
    move-result v6

    .line 70
    iget v7, p0, Lqmf;->c:F

    .line 71
    .line 72
    sub-float v7, v0, v7

    .line 73
    .line 74
    int-to-float v4, v4

    .line 75
    invoke-static {v7}, Ljava/lang/Math;->abs(F)F

    .line 76
    .line 77
    .line 78
    move-result v7

    .line 79
    div-float/2addr v7, v4

    .line 80
    iget v4, p0, Lqmf;->d:F

    .line 81
    .line 82
    sub-float v4, v1, v4

    .line 83
    .line 84
    int-to-float v6, v6

    .line 85
    invoke-static {v4}, Ljava/lang/Math;->abs(F)F

    .line 86
    .line 87
    .line 88
    move-result v4

    .line 89
    div-float/2addr v4, v6

    .line 90
    iget-object v6, p0, Lqmf;->s:Lqmg;

    .line 91
    .line 92
    invoke-interface {v6}, Lqmg;->q()Z

    .line 93
    .line 94
    .line 95
    move-result v6

    .line 96
    const/4 v8, 0x0

    .line 97
    if-nez v6, :cond_2

    .line 98
    .line 99
    iget-boolean v6, p0, Lqmf;->u:Z

    .line 100
    .line 101
    const v9, 0x3f4ccccd    # 0.8f

    .line 102
    .line 103
    .line 104
    if-eqz v6, :cond_3

    .line 105
    .line 106
    iget-boolean v6, v2, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->s:Z

    .line 107
    .line 108
    if-nez v6, :cond_3

    .line 109
    .line 110
    :cond_2
    move v9, v8

    .line 111
    :cond_3
    cmpg-float v6, v7, v9

    .line 112
    .line 113
    if-gez v6, :cond_4

    .line 114
    .line 115
    cmpg-float v6, v4, v9

    .line 116
    .line 117
    if-ltz v6, :cond_8

    .line 118
    .line 119
    :cond_4
    iget v6, v3, Landroid/graphics/Rect;->left:I

    .line 120
    .line 121
    int-to-float v6, v6

    .line 122
    sub-float/2addr v6, v0

    .line 123
    sget-object v9, Lqdz;->e:Lqdz;

    .line 124
    .line 125
    invoke-direct {p0, v2, v9, v7}, Lqmf;->af(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;Lqdz;F)Z

    .line 126
    .line 127
    .line 128
    move-result v9

    .line 129
    if-eqz v9, :cond_5

    .line 130
    .line 131
    cmpl-float v9, v7, v4

    .line 132
    .line 133
    if-lez v9, :cond_5

    .line 134
    .line 135
    cmpl-float v9, v6, v8

    .line 136
    .line 137
    if-lez v9, :cond_5

    .line 138
    .line 139
    invoke-direct {p0, v6}, Lqmf;->X(F)V

    .line 140
    .line 141
    .line 142
    iput v5, p0, Lqmf;->I:I

    .line 143
    .line 144
    goto :goto_0

    .line 145
    :cond_5
    iget v5, v3, Landroid/graphics/Rect;->right:I

    .line 146
    .line 147
    int-to-float v5, v5

    .line 148
    sub-float/2addr v0, v5

    .line 149
    sget-object v5, Lqdz;->f:Lqdz;

    .line 150
    .line 151
    invoke-direct {p0, v2, v5, v7}, Lqmf;->af(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;Lqdz;F)Z

    .line 152
    .line 153
    .line 154
    move-result v5

    .line 155
    if-eqz v5, :cond_6

    .line 156
    .line 157
    cmpl-float v5, v7, v4

    .line 158
    .line 159
    if-lez v5, :cond_6

    .line 160
    .line 161
    cmpl-float v5, v0, v8

    .line 162
    .line 163
    if-lez v5, :cond_6

    .line 164
    .line 165
    invoke-direct {p0, v0}, Lqmf;->X(F)V

    .line 166
    .line 167
    .line 168
    const/4 v0, 0x3

    .line 169
    iput v0, p0, Lqmf;->I:I

    .line 170
    .line 171
    goto :goto_0

    .line 172
    :cond_6
    iget v0, v3, Landroid/graphics/Rect;->top:I

    .line 173
    .line 174
    int-to-float v0, v0

    .line 175
    sub-float/2addr v0, v1

    .line 176
    sget-object v5, Lqdz;->c:Lqdz;

    .line 177
    .line 178
    invoke-direct {p0, v2, v5, v4}, Lqmf;->af(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;Lqdz;F)Z

    .line 179
    .line 180
    .line 181
    move-result v5

    .line 182
    if-eqz v5, :cond_7

    .line 183
    .line 184
    cmpg-float v5, v7, v4

    .line 185
    .line 186
    if-gez v5, :cond_7

    .line 187
    .line 188
    cmpl-float v5, v0, v8

    .line 189
    .line 190
    if-lez v5, :cond_7

    .line 191
    .line 192
    invoke-direct {p0, v0}, Lqmf;->X(F)V

    .line 193
    .line 194
    .line 195
    const/4 v0, 0x2

    .line 196
    iput v0, p0, Lqmf;->I:I

    .line 197
    .line 198
    goto :goto_0

    .line 199
    :cond_7
    iget v0, v3, Landroid/graphics/Rect;->bottom:I

    .line 200
    .line 201
    int-to-float v0, v0

    .line 202
    sub-float/2addr v1, v0

    .line 203
    sget-object v0, Lqdz;->d:Lqdz;

    .line 204
    .line 205
    invoke-direct {p0, v2, v0, v4}, Lqmf;->af(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;Lqdz;F)Z

    .line 206
    .line 207
    .line 208
    move-result v0

    .line 209
    if-eqz v0, :cond_8

    .line 210
    .line 211
    cmpg-float v0, v7, v4

    .line 212
    .line 213
    if-gez v0, :cond_8

    .line 214
    .line 215
    cmpl-float v0, v1, v8

    .line 216
    .line 217
    if-lez v0, :cond_8

    .line 218
    .line 219
    invoke-direct {p0, v1}, Lqmf;->X(F)V

    .line 220
    .line 221
    .line 222
    const/4 v0, 0x4

    .line 223
    iput v0, p0, Lqmf;->I:I

    .line 224
    .line 225
    :cond_8
    :goto_0
    iget v0, p0, Lqmf;->I:I

    .line 226
    .line 227
    if-eqz v0, :cond_a

    .line 228
    .line 229
    :cond_9
    invoke-virtual {p0, p1, p2}, Lqmf;->H(Landroid/view/MotionEvent;I)V

    .line 230
    .line 231
    .line 232
    :cond_a
    return-void
.end method

.method public final w(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;JZZJI)V
    .locals 3

    .line 1
    if-eqz p1, :cond_3

    .line 2
    .line 3
    iget-boolean v0, p0, Lqmf;->u:Z

    .line 4
    .line 5
    iget-object v1, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    sget-object v0, Lqdz;->b:Lqdz;

    .line 11
    .line 12
    if-ne v1, v0, :cond_1

    .line 13
    .line 14
    :cond_0
    iget-boolean v0, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->e:Z

    .line 15
    .line 16
    if-eqz v0, :cond_1

    .line 17
    .line 18
    const/4 v2, 0x1

    .line 19
    :cond_1
    sget-object v0, Lqdz;->b:Lqdz;

    .line 20
    .line 21
    if-ne v1, v0, :cond_2

    .line 22
    .line 23
    if-eqz v2, :cond_3

    .line 24
    .line 25
    if-eqz p5, :cond_3

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_2
    if-eqz v1, :cond_3

    .line 29
    .line 30
    if-ne v2, p5, :cond_3

    .line 31
    .line 32
    invoke-static {v1}, Lqmf;->U(Lqdz;)Lqdz;

    .line 33
    .line 34
    .line 35
    move-result-object p5

    .line 36
    iget-object v0, p0, Lqmf;->j:Lqdz;

    .line 37
    .line 38
    invoke-static {v0}, Lqmf;->U(Lqdz;)Lqdz;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    if-eq p5, v0, :cond_3

    .line 43
    .line 44
    :goto_0
    move p5, p6

    .line 45
    move-wide p6, p7

    .line 46
    move p8, p9

    .line 47
    invoke-virtual/range {p0 .. p8}, Lqmf;->s(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;JZJI)V

    .line 48
    .line 49
    .line 50
    :cond_3
    return-void
.end method

.method public final x(Landroid/view/MotionEvent;)V
    .locals 4

    .line 1
    invoke-static {p1}, Lqmf;->R(Landroid/view/MotionEvent;)F

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-static {p1}, Lqmf;->S(Landroid/view/MotionEvent;)F

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    iget v1, p0, Lqmf;->h:F

    .line 10
    .line 11
    cmpl-float v2, v0, v1

    .line 12
    .line 13
    if-nez v2, :cond_0

    .line 14
    .line 15
    iget v2, p0, Lqmf;->i:F

    .line 16
    .line 17
    cmpl-float v2, p1, v2

    .line 18
    .line 19
    if-eqz v2, :cond_1

    .line 20
    .line 21
    :cond_0
    sub-float v1, v0, v1

    .line 22
    .line 23
    iget v2, p0, Lqmf;->i:F

    .line 24
    .line 25
    sub-float v2, p1, v2

    .line 26
    .line 27
    iget v3, p0, Lqmf;->e:F

    .line 28
    .line 29
    sub-float/2addr v3, v1

    .line 30
    iput v3, p0, Lqmf;->e:F

    .line 31
    .line 32
    iget v3, p0, Lqmf;->f:F

    .line 33
    .line 34
    sub-float/2addr v3, v2

    .line 35
    iput v3, p0, Lqmf;->f:F

    .line 36
    .line 37
    iget v3, p0, Lqmf;->c:F

    .line 38
    .line 39
    sub-float/2addr v3, v1

    .line 40
    iput v3, p0, Lqmf;->c:F

    .line 41
    .line 42
    iget v1, p0, Lqmf;->d:F

    .line 43
    .line 44
    sub-float/2addr v1, v2

    .line 45
    iput v1, p0, Lqmf;->d:F

    .line 46
    .line 47
    invoke-virtual {p0}, Lqmf;->G()V

    .line 48
    .line 49
    .line 50
    iput v0, p0, Lqmf;->h:F

    .line 51
    .line 52
    iput p1, p0, Lqmf;->i:F

    .line 53
    .line 54
    :cond_1
    return-void
.end method

.method public final y(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;Lqdz;)V
    .locals 0

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    invoke-virtual {p1, p2}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->a(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p1, 0x0

    .line 9
    :goto_0
    if-eqz p1, :cond_2

    .line 10
    .line 11
    iget-boolean p2, p1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->j:Z

    .line 12
    .line 13
    if-eqz p2, :cond_2

    .line 14
    .line 15
    invoke-static {p1}, Lqmf;->P(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)Z

    .line 16
    .line 17
    .line 18
    move-result p1

    .line 19
    if-eqz p1, :cond_2

    .line 20
    .line 21
    iget-object p1, p0, Lqmf;->s:Lqmg;

    .line 22
    .line 23
    iget-object p0, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 24
    .line 25
    if-nez p0, :cond_1

    .line 26
    .line 27
    check-cast p1, Lqmd;

    .line 28
    .line 29
    iget-object p0, p1, Lqmd;->p:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 30
    .line 31
    :cond_1
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    const/4 p2, 0x1

    .line 36
    invoke-interface {p1, p0, p2}, Lpxm;->d(Landroid/view/View;I)V

    .line 37
    .line 38
    .line 39
    :cond_2
    return-void
.end method

.method public final z()V
    .locals 1

    .line 1
    iget-object v0, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->r()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 12
    .line 13
    const/4 v0, 0x1

    .line 14
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setPressed(Z)V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method
