.class public final Lfnm;
.super Lfmo;
.source "PG"


# static fields
.field public static final j:Lxhg;

.field public static final k:Lj$/time/Duration;

.field public static final l:Lfmn;

.field public static final m:Landroid/view/View$OnLayoutChangeListener;

.field public static final n:Landroid/view/View$AccessibilityDelegate;


# instance fields
.field public final o:Lkab;

.field public p:Landroid/view/ViewGroup;

.field public q:Landroid/view/View;

.field public r:Ljava/util/concurrent/ScheduledFuture;

.field public s:Ljava/lang/Runnable;

.field public t:Z

.field private final u:Ljava/util/Set;

.field private v:Ljava/util/concurrent/ScheduledFuture;

.field private w:Z

.field private final x:Z

.field private y:I


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/RamblerUiVkController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfnm;->j:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0x96

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lfnm;->k:Lj$/time/Duration;

    .line 16
    .line 17
    new-instance v0, Lfmn;

    .line 18
    .line 19
    const/16 v4, 0x10

    .line 20
    .line 21
    const/16 v5, 0x18

    .line 22
    .line 23
    const/16 v1, 0x8

    .line 24
    .line 25
    const/4 v2, 0x4

    .line 26
    const/4 v3, 0x4

    .line 27
    invoke-direct/range {v0 .. v5}, Lfmn;-><init>(IIIII)V

    .line 28
    .line 29
    .line 30
    sput-object v0, Lfnm;->l:Lfmn;

    .line 31
    .line 32
    new-instance v0, Lfnk;

    .line 33
    .line 34
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 35
    .line 36
    .line 37
    sput-object v0, Lfnm;->m:Landroid/view/View$OnLayoutChangeListener;

    .line 38
    .line 39
    new-instance v0, Lfnl;

    .line 40
    .line 41
    invoke-direct {v0}, Landroid/view/View$AccessibilityDelegate;-><init>()V

    .line 42
    .line 43
    .line 44
    sput-object v0, Lfnm;->n:Landroid/view/View$AccessibilityDelegate;

    .line 45
    .line 46
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lpvz;Ljava/lang/Runnable;Ljava/util/function/Consumer;Z)V
    .locals 6

    .line 1
    sget-object v3, Lqgi;->a:Lqgi;

    .line 2
    .line 3
    move-object v0, p0

    .line 4
    move-object v1, p1

    .line 5
    move-object v2, p2

    .line 6
    move-object v4, p3

    .line 7
    move-object v5, p4

    .line 8
    invoke-direct/range {v0 .. v5}, Lfmo;-><init>(Landroid/content/Context;Lpvz;Lqgi;Ljava/lang/Runnable;Ljava/util/function/Consumer;)V

    .line 9
    .line 10
    .line 11
    new-instance p0, Ljava/util/WeakHashMap;

    .line 12
    .line 13
    invoke-direct {p0}, Ljava/util/WeakHashMap;-><init>()V

    .line 14
    .line 15
    .line 16
    invoke-static {p0}, Ljava/util/Collections;->newSetFromMap(Ljava/util/Map;)Ljava/util/Set;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    iput-object p0, v0, Lfnm;->u:Ljava/util/Set;

    .line 21
    .line 22
    const/4 p0, 0x1

    .line 23
    iput p0, v0, Lfnm;->y:I

    .line 24
    .line 25
    const/4 p0, 0x0

    .line 26
    iput-boolean p0, v0, Lfnm;->t:Z

    .line 27
    .line 28
    iput-boolean p0, v0, Lfnm;->w:Z

    .line 29
    .line 30
    new-instance p0, Lkab;

    .line 31
    .line 32
    invoke-direct {p0, v2, v3}, Lkab;-><init>(Lpvz;Lqgi;)V

    .line 33
    .line 34
    .line 35
    iput-object p0, v0, Lfnm;->o:Lkab;

    .line 36
    .line 37
    iput-boolean p5, v0, Lfnm;->x:Z

    .line 38
    .line 39
    return-void
.end method

.method public static ai(Landroid/view/View;I)V
    .locals 3

    .line 1
    invoke-virtual {p0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    instance-of v1, v0, Ltpt;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast v0, Ltpt;

    .line 10
    .line 11
    if-lez p1, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0}, Landroid/view/View;->getResources()Landroid/content/res/Resources;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    const v2, 0x7f070072

    .line 18
    .line 19
    .line 20
    invoke-virtual {v1, v2}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    invoke-virtual {p0}, Landroid/view/View;->getResources()Landroid/content/res/Resources;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    const v2, 0x7f070071

    .line 29
    .line 30
    .line 31
    invoke-virtual {p0, v2}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    int-to-float v1, v1

    .line 36
    int-to-float p0, p0

    .line 37
    int-to-float p1, p1

    .line 38
    const/high16 v2, 0x40000000    # 2.0f

    .line 39
    .line 40
    div-float/2addr p0, v2

    .line 41
    add-float/2addr v1, p0

    .line 42
    sub-float/2addr p1, v1

    .line 43
    cmpl-float p0, p1, v1

    .line 44
    .line 45
    if-ltz p0, :cond_0

    .line 46
    .line 47
    invoke-virtual {v0}, Ltpt;->a()F

    .line 48
    .line 49
    .line 50
    move-result p0

    .line 51
    invoke-static {p0, v1, p1}, Lfhf;->n(FFF)F

    .line 52
    .line 53
    .line 54
    move-result p0

    .line 55
    invoke-virtual {v0, p0}, Ltpt;->e(F)V

    .line 56
    .line 57
    .line 58
    :cond_0
    return-void
.end method

.method private static am(Landroid/view/View;)Landroid/view/View;
    .locals 1

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    const v0, 0x7f0b03b1

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    if-nez v0, :cond_1

    .line 13
    .line 14
    const v0, 0x7f0b03b5

    .line 15
    .line 16
    .line 17
    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    goto :goto_0

    .line 22
    :cond_1
    move-object p0, v0

    .line 23
    :goto_0
    return-object p0
.end method

.method private static an(Landroid/view/View;)Landroid/view/ViewGroup;
    .locals 1

    .line 1
    const v0, 0x7f0b03af

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    instance-of v0, p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    instance-of v0, p0, Landroid/view/ViewGroup;

    .line 16
    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    check-cast p0, Landroid/view/ViewGroup;

    .line 20
    .line 21
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getChildCount()I

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    if-lez v0, :cond_1

    .line 26
    .line 27
    const/4 v0, 0x0

    .line 28
    invoke-virtual {p0, v0}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    instance-of v0, p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;

    .line 33
    .line 34
    if-eqz v0, :cond_1

    .line 35
    .line 36
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_1
    const/4 p0, 0x0

    .line 40
    :goto_0
    return-object p0
.end method

.method private static ao(Landroid/view/View;)V
    .locals 1

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    instance-of v0, v0, Lflw;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    invoke-virtual {p0, v0}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method private final ap()V
    .locals 1

    .line 1
    iget-object v0, p0, Lfnm;->q:Landroid/view/View;

    .line 2
    .line 3
    invoke-direct {p0, v0}, Lfnm;->ar(Landroid/view/View;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lfnm;->p:Landroid/view/ViewGroup;

    .line 7
    .line 8
    invoke-direct {p0, v0}, Lfnm;->at(Landroid/view/ViewGroup;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method private final aq()V
    .locals 2

    .line 1
    const-string v0, "agentic_dictation_edits_tooltip"

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-static {v0, v1, v1}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 5
    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    iput-boolean v0, p0, Lfnm;->t:Z

    .line 9
    .line 10
    iget-object v0, p0, Lfnm;->o:Lkab;

    .line 11
    .line 12
    iget-object p0, p0, Lfmo;->c:Landroid/view/ViewGroup;

    .line 13
    .line 14
    invoke-static {v0, p0}, Lfnm;->P(Lkab;Landroid/view/View;)V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method private final ar(Landroid/view/View;)V
    .locals 1

    .line 1
    if-eqz p1, :cond_1

    .line 2
    .line 3
    invoke-virtual {p1}, Landroid/view/View;->animate()Landroid/view/ViewPropertyAnimator;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Landroid/view/ViewPropertyAnimator;->cancel()V

    .line 8
    .line 9
    .line 10
    const/4 v0, 0x4

    .line 11
    invoke-virtual {p1, v0}, Landroid/view/View;->setVisibility(I)V

    .line 12
    .line 13
    .line 14
    iget-boolean v0, p0, Lfnm;->x:Z

    .line 15
    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    const/4 v0, 0x0

    .line 19
    invoke-virtual {p1, v0}, Landroid/view/View;->setAlpha(F)V

    .line 20
    .line 21
    .line 22
    invoke-direct {p0}, Lfnm;->au()V

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    const/high16 p0, 0x3f800000    # 1.0f

    .line 27
    .line 28
    invoke-virtual {p1, p0}, Landroid/view/View;->setAlpha(F)V

    .line 29
    .line 30
    .line 31
    :cond_1
    :goto_0
    return-void
.end method

.method private final as(Landroid/view/ViewGroup;)V
    .locals 4

    .line 1
    iget-boolean v0, p0, Lfnm;->x:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-static {p1}, Lfnm;->ao(Landroid/view/View;)V

    .line 7
    .line 8
    .line 9
    :cond_0
    move v0, v1

    .line 10
    :goto_0
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getChildCount()I

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    if-ge v0, v2, :cond_2

    .line 15
    .line 16
    invoke-virtual {p1, v0}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    invoke-virtual {v2}, Landroid/view/View;->animate()Landroid/view/ViewPropertyAnimator;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    invoke-virtual {v3}, Landroid/view/ViewPropertyAnimator;->cancel()V

    .line 25
    .line 26
    .line 27
    const/high16 v3, 0x3f800000    # 1.0f

    .line 28
    .line 29
    invoke-virtual {v2, v3}, Landroid/view/View;->setAlpha(F)V

    .line 30
    .line 31
    .line 32
    instance-of v3, v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 33
    .line 34
    if-eqz v3, :cond_1

    .line 35
    .line 36
    check-cast v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 37
    .line 38
    invoke-static {v2}, Lfnm;->T(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)V

    .line 39
    .line 40
    .line 41
    goto :goto_1

    .line 42
    :cond_1
    invoke-virtual {v2, v1}, Landroid/view/View;->setVisibility(I)V

    .line 43
    .line 44
    .line 45
    :goto_1
    add-int/lit8 v0, v0, 0x1

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_2
    invoke-static {p1}, Lfnm;->am(Landroid/view/View;)Landroid/view/View;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    invoke-virtual {p0, v0}, Lfnm;->al(Landroid/view/View;)V

    .line 53
    .line 54
    .line 55
    invoke-direct {p0, p1}, Lfnm;->at(Landroid/view/ViewGroup;)V

    .line 56
    .line 57
    .line 58
    return-void
.end method

.method private final at(Landroid/view/ViewGroup;)V
    .locals 5

    .line 1
    const/high16 v0, 0x3f800000    # 1.0f

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    const-class v1, Landroid/view/SurfaceView;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    invoke-static {p1, v1, v2}, Ltrw;->o(Landroid/view/View;Ljava/lang/Class;Ljava/util/function/Predicate;)Lwyx;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    move-object v1, p1

    .line 13
    check-cast v1, Lxed;

    .line 14
    .line 15
    iget v1, v1, Lxed;->d:I

    .line 16
    .line 17
    const/4 v2, 0x0

    .line 18
    :goto_0
    if-ge v2, v1, :cond_0

    .line 19
    .line 20
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    check-cast v3, Landroid/view/SurfaceView;

    .line 25
    .line 26
    invoke-virtual {v3}, Landroid/view/SurfaceView;->animate()Landroid/view/ViewPropertyAnimator;

    .line 27
    .line 28
    .line 29
    move-result-object v4

    .line 30
    invoke-virtual {v4}, Landroid/view/ViewPropertyAnimator;->cancel()V

    .line 31
    .line 32
    .line 33
    invoke-virtual {v3, v0}, Landroid/view/SurfaceView;->setAlpha(F)V

    .line 34
    .line 35
    .line 36
    add-int/lit8 v2, v2, 0x1

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    iget-object p0, p0, Lfnm;->u:Ljava/util/Set;

    .line 40
    .line 41
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    if-eqz v1, :cond_1

    .line 50
    .line 51
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    check-cast v1, Landroid/view/SurfaceView;

    .line 56
    .line 57
    invoke-virtual {v1}, Landroid/view/SurfaceView;->animate()Landroid/view/ViewPropertyAnimator;

    .line 58
    .line 59
    .line 60
    move-result-object v2

    .line 61
    invoke-virtual {v2}, Landroid/view/ViewPropertyAnimator;->cancel()V

    .line 62
    .line 63
    .line 64
    invoke-virtual {v1, v0}, Landroid/view/SurfaceView;->setAlpha(F)V

    .line 65
    .line 66
    .line 67
    goto :goto_1

    .line 68
    :cond_1
    invoke-interface {p0}, Ljava/util/Set;->clear()V

    .line 69
    .line 70
    .line 71
    return-void
.end method

.method private final au()V
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lfnm;->w:Z

    .line 3
    .line 4
    iget-object v0, p0, Lfmo;->c:Landroid/view/ViewGroup;

    .line 5
    .line 6
    instance-of v1, v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 7
    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    check-cast v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 11
    .line 12
    iget-object v1, p0, Lfnm;->o:Lkab;

    .line 13
    .line 14
    invoke-virtual {v1, v0}, Lkab;->g(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V

    .line 15
    .line 16
    .line 17
    :cond_0
    iget-object v0, p0, Lfmo;->a:Lpvz;

    .line 18
    .line 19
    sget-object v1, Lqgi;->a:Lqgi;

    .line 20
    .line 21
    invoke-interface {v0, v1}, Lpvz;->a(Lqgi;)Landroid/view/View;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    if-eqz v0, :cond_1

    .line 26
    .line 27
    iget-object p0, p0, Lfnm;->o:Lkab;

    .line 28
    .line 29
    const-string v0, ""

    .line 30
    .line 31
    sget-object v1, Lpvy;->d:Lpvy;

    .line 32
    .line 33
    invoke-virtual {p0, v0, v1}, Lkab;->e(Ljava/lang/CharSequence;Lpvy;)V

    .line 34
    .line 35
    .line 36
    :cond_1
    return-void
.end method


# virtual methods
.method protected final A()I
    .locals 0

    .line 1
    const p0, 0x7f0b04f8

    .line 2
    .line 3
    .line 4
    return p0
.end method

.method protected final C(Landroid/view/ViewGroup;)Landroid/view/View;
    .locals 0

    .line 1
    invoke-static {p1}, Lfnm;->an(Landroid/view/View;)Landroid/view/ViewGroup;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method protected final E()Landroid/view/View;
    .locals 0

    .line 1
    iget-object p0, p0, Lfnm;->o:Lkab;

    .line 2
    .line 3
    iget-object p0, p0, Lkab;->b:Landroid/widget/TextView;

    .line 4
    .line 5
    return-object p0
.end method

.method protected final I()Lmvd;
    .locals 2

    .line 1
    invoke-static {}, Lndi;->c()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lmsb;->n:Lomh;

    .line 8
    .line 9
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Ljava/lang/Boolean;

    .line 14
    .line 15
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-nez v0, :cond_0

    .line 20
    .line 21
    new-instance v0, Laww;

    .line 22
    .line 23
    const/4 v1, 0x6

    .line 24
    invoke-direct {v0, v1}, Laww;-><init>(I)V

    .line 25
    .line 26
    .line 27
    const v1, 0x7f080481

    .line 28
    .line 29
    .line 30
    invoke-virtual {p0, v1, v0}, Lfmo;->K(ILjava/lang/Runnable;)Lmvd;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    goto :goto_0

    .line 35
    :cond_0
    invoke-virtual {p0}, Lfmo;->w()I

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    invoke-virtual {p0, v0}, Lfmo;->J(I)Lmvd;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    :goto_0
    return-object p0
.end method

.method public final Q()V
    .locals 3

    .line 1
    invoke-super {p0}, Lfmo;->Q()V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lfnm;->aq()V

    .line 5
    .line 6
    .line 7
    iget-boolean v0, p0, Lfnm;->x:Z

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Lfnm;->q:Landroid/view/View;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {v0}, Landroid/view/View;->getAlpha()F

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    const v1, 0x3c23d70a    # 0.01f

    .line 20
    .line 21
    .line 22
    cmpg-float v0, v0, v1

    .line 23
    .line 24
    if-gez v0, :cond_0

    .line 25
    .line 26
    invoke-direct {p0}, Lfnm;->au()V

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    const/4 v0, 0x0

    .line 31
    iput-boolean v0, p0, Lfnm;->w:Z

    .line 32
    .line 33
    iget-object v0, p0, Lfmo;->a:Lpvz;

    .line 34
    .line 35
    sget-object v1, Lqgi;->a:Lqgi;

    .line 36
    .line 37
    invoke-interface {v0, v1}, Lpvz;->a(Lqgi;)Landroid/view/View;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    if-eqz v0, :cond_1

    .line 42
    .line 43
    iget-object v0, p0, Lfnm;->o:Lkab;

    .line 44
    .line 45
    const-string v1, ""

    .line 46
    .line 47
    sget-object v2, Lpvy;->a:Lpvy;

    .line 48
    .line 49
    invoke-virtual {v0, v1, v2}, Lkab;->e(Ljava/lang/CharSequence;Lpvy;)V

    .line 50
    .line 51
    .line 52
    :cond_1
    iget-object p0, p0, Lfnm;->o:Lkab;

    .line 53
    .line 54
    const/4 v0, 0x1

    .line 55
    invoke-virtual {p0, v0}, Lkab;->b(Z)V

    .line 56
    .line 57
    .line 58
    const/4 v0, 0x0

    .line 59
    invoke-virtual {p0, v0}, Lkab;->g(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V

    .line 60
    .line 61
    .line 62
    :goto_0
    return-void
.end method

.method protected final S(Landroid/view/ViewGroup;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_0

    .line 3
    .line 4
    invoke-static {p1}, Lfnm;->an(Landroid/view/View;)Landroid/view/ViewGroup;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    move-object p1, v0

    .line 10
    :goto_0
    if-eqz p1, :cond_1

    .line 11
    .line 12
    invoke-direct {p0, p1}, Lfnm;->as(Landroid/view/ViewGroup;)V

    .line 13
    .line 14
    .line 15
    goto :goto_1

    .line 16
    :cond_1
    invoke-direct {p0, v0}, Lfnm;->at(Landroid/view/ViewGroup;)V

    .line 17
    .line 18
    .line 19
    :goto_1
    return-void
.end method

.method protected final V(Landroid/view/ViewGroup;)V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lfnm;->x:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    iget-object v0, p0, Lfmo;->c:Landroid/view/ViewGroup;

    .line 7
    .line 8
    invoke-static {p1, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-nez v0, :cond_1

    .line 13
    .line 14
    iget-object v0, p0, Lfnm;->p:Landroid/view/ViewGroup;

    .line 15
    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    invoke-direct {p0, v0}, Lfnm;->as(Landroid/view/ViewGroup;)V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    invoke-direct {p0, v1}, Lfnm;->at(Landroid/view/ViewGroup;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object v0, p0, Lfnm;->d:Landroid/view/View;

    .line 26
    .line 27
    invoke-static {v0}, Lfnm;->ao(Landroid/view/View;)V

    .line 28
    .line 29
    .line 30
    :cond_1
    invoke-super {p0, p1}, Lfmo;->V(Landroid/view/ViewGroup;)V

    .line 31
    .line 32
    .line 33
    if-eqz p1, :cond_2

    .line 34
    .line 35
    invoke-static {p1}, Lfnm;->an(Landroid/view/View;)Landroid/view/ViewGroup;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    :cond_2
    iput-object v1, p0, Lfnm;->p:Landroid/view/ViewGroup;

    .line 40
    .line 41
    invoke-static {p1}, Lfnm;->am(Landroid/view/View;)Landroid/view/View;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    iput-object p1, p0, Lfnm;->q:Landroid/view/View;

    .line 46
    .line 47
    return-void
.end method

.method protected final Z(Landroid/content/Context;)V
    .locals 2

    .line 1
    invoke-super {p0, p1}, Lfmo;->Z(Landroid/content/Context;)V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lfnm;->q:Landroid/view/View;

    .line 5
    .line 6
    invoke-virtual {p0, v0}, Lfnm;->al(Landroid/view/View;)V

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-boolean v0, p0, Lfnm;->w:Z

    .line 11
    .line 12
    invoke-direct {p0}, Lfnm;->aq()V

    .line 13
    .line 14
    .line 15
    iget-object v1, p0, Lfnm;->r:Ljava/util/concurrent/ScheduledFuture;

    .line 16
    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    invoke-interface {v1, v0}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 20
    .line 21
    .line 22
    const/4 v0, 0x0

    .line 23
    iput-object v0, p0, Lfnm;->r:Ljava/util/concurrent/ScheduledFuture;

    .line 24
    .line 25
    :cond_0
    iget-object v0, p0, Lfmo;->c:Landroid/view/ViewGroup;

    .line 26
    .line 27
    instance-of v1, v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 28
    .line 29
    if-eqz v1, :cond_1

    .line 30
    .line 31
    check-cast v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 32
    .line 33
    iget-object v1, p0, Lfnm;->o:Lkab;

    .line 34
    .line 35
    invoke-virtual {v1, v0}, Lkab;->g(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V

    .line 36
    .line 37
    .line 38
    :cond_1
    iget-object v0, p0, Lfmo;->a:Lpvz;

    .line 39
    .line 40
    sget-object v1, Lqgi;->a:Lqgi;

    .line 41
    .line 42
    invoke-interface {v0, v1}, Lpvz;->a(Lqgi;)Landroid/view/View;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    if-eqz v0, :cond_2

    .line 47
    .line 48
    iget-object v0, p0, Lfnm;->o:Lkab;

    .line 49
    .line 50
    sget-object v1, Lpvy;->d:Lpvy;

    .line 51
    .line 52
    invoke-virtual {v0, v1}, Lkab;->f(Lpvy;)V

    .line 53
    .line 54
    .line 55
    :cond_2
    iget-object v0, p0, Lfnm;->o:Lkab;

    .line 56
    .line 57
    invoke-virtual {p0, p1, v0}, Lfmo;->aa(Landroid/content/Context;Lkab;)V

    .line 58
    .line 59
    .line 60
    return-void
.end method

.method protected final ac(Ljava/lang/CharSequence;Z)V
    .locals 4

    .line 1
    iget-object v0, p0, Lfnm;->q:Landroid/view/View;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lfnm;->al(Landroid/view/View;)V

    .line 4
    .line 5
    .line 6
    iget-boolean v0, p0, Lfnm;->x:Z

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-lez v0, :cond_6

    .line 15
    .line 16
    :cond_0
    const/4 v0, 0x0

    .line 17
    iput-boolean v0, p0, Lfnm;->w:Z

    .line 18
    .line 19
    iget-object v1, p0, Lfmo;->c:Landroid/view/ViewGroup;

    .line 20
    .line 21
    instance-of v2, v1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 22
    .line 23
    if-eqz v2, :cond_1

    .line 24
    .line 25
    check-cast v1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 26
    .line 27
    iget-object v2, p0, Lfnm;->o:Lkab;

    .line 28
    .line 29
    invoke-virtual {v2, v1}, Lkab;->g(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V

    .line 30
    .line 31
    .line 32
    :cond_1
    iget-object v1, p0, Lfmo;->a:Lpvz;

    .line 33
    .line 34
    sget-object v2, Lqgi;->a:Lqgi;

    .line 35
    .line 36
    invoke-interface {v1, v2}, Lpvz;->a(Lqgi;)Landroid/view/View;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    if-eqz v1, :cond_5

    .line 41
    .line 42
    iget-object v1, p0, Lfnm;->o:Lkab;

    .line 43
    .line 44
    iget-object v2, v1, Lkab;->b:Landroid/widget/TextView;

    .line 45
    .line 46
    if-eqz v2, :cond_2

    .line 47
    .line 48
    invoke-virtual {p0}, Lfmo;->ah()Z

    .line 49
    .line 50
    .line 51
    move-result v3

    .line 52
    invoke-virtual {v2, v3}, Landroid/widget/TextView;->setAccessibilityLiveRegion(I)V

    .line 53
    .line 54
    .line 55
    :cond_2
    sget-object v3, Lpvy;->d:Lpvy;

    .line 56
    .line 57
    invoke-virtual {v1, v3}, Lkab;->f(Lpvy;)V

    .line 58
    .line 59
    .line 60
    if-eqz v2, :cond_4

    .line 61
    .line 62
    invoke-virtual {v2}, Landroid/widget/TextView;->animate()Landroid/view/ViewPropertyAnimator;

    .line 63
    .line 64
    .line 65
    move-result-object v3

    .line 66
    invoke-virtual {v3}, Landroid/view/ViewPropertyAnimator;->cancel()V

    .line 67
    .line 68
    .line 69
    const/high16 v3, 0x3f800000    # 1.0f

    .line 70
    .line 71
    if-eqz p2, :cond_3

    .line 72
    .line 73
    const/4 p2, 0x0

    .line 74
    invoke-virtual {v2, p2}, Landroid/widget/TextView;->setAlpha(F)V

    .line 75
    .line 76
    .line 77
    invoke-virtual {v2}, Landroid/widget/TextView;->animate()Landroid/view/ViewPropertyAnimator;

    .line 78
    .line 79
    .line 80
    move-result-object p2

    .line 81
    invoke-virtual {p2, v3}, Landroid/view/ViewPropertyAnimator;->alpha(F)Landroid/view/ViewPropertyAnimator;

    .line 82
    .line 83
    .line 84
    move-result-object p2

    .line 85
    const-wide/16 v2, 0x1f4

    .line 86
    .line 87
    invoke-virtual {p2, v2, v3}, Landroid/view/ViewPropertyAnimator;->setDuration(J)Landroid/view/ViewPropertyAnimator;

    .line 88
    .line 89
    .line 90
    move-result-object p2

    .line 91
    invoke-virtual {p2}, Landroid/view/ViewPropertyAnimator;->start()V

    .line 92
    .line 93
    .line 94
    goto :goto_0

    .line 95
    :cond_3
    invoke-virtual {v2, v3}, Landroid/widget/TextView;->setAlpha(F)V

    .line 96
    .line 97
    .line 98
    :cond_4
    :goto_0
    invoke-virtual {v1, p1}, Lkab;->h(Ljava/lang/CharSequence;)V

    .line 99
    .line 100
    .line 101
    :cond_5
    invoke-direct {p0}, Lfnm;->aq()V

    .line 102
    .line 103
    .line 104
    iget-object p1, p0, Lfnm;->r:Ljava/util/concurrent/ScheduledFuture;

    .line 105
    .line 106
    if-eqz p1, :cond_6

    .line 107
    .line 108
    invoke-interface {p1, v0}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 109
    .line 110
    .line 111
    const/4 p1, 0x0

    .line 112
    iput-object p1, p0, Lfnm;->r:Ljava/util/concurrent/ScheduledFuture;

    .line 113
    .line 114
    :cond_6
    return-void
.end method

.method protected final ae()V
    .locals 1

    .line 1
    iget-object v0, p0, Lfnm;->q:Landroid/view/View;

    .line 2
    .line 3
    invoke-direct {p0, v0}, Lfnm;->ar(Landroid/view/View;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final aj(Landroid/view/ViewGroup;Z)V
    .locals 10

    .line 1
    if-eqz p1, :cond_3

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    move v1, v0

    .line 5
    :goto_0
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getChildCount()I

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    if-ge v1, v2, :cond_3

    .line 10
    .line 11
    invoke-virtual {p1, v1}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    invoke-virtual {v2}, Landroid/view/View;->getId()I

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    const v4, 0x7f0b04f8

    .line 20
    .line 21
    .line 22
    if-eq v3, v4, :cond_2

    .line 23
    .line 24
    invoke-virtual {v2}, Landroid/view/View;->getId()I

    .line 25
    .line 26
    .line 27
    move-result v3

    .line 28
    const v5, 0x7f0b04ff

    .line 29
    .line 30
    .line 31
    if-eq v3, v5, :cond_2

    .line 32
    .line 33
    invoke-virtual {v2, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    if-nez v3, :cond_2

    .line 38
    .line 39
    invoke-virtual {v2, v5}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 40
    .line 41
    .line 42
    move-result-object v3

    .line 43
    if-nez v3, :cond_2

    .line 44
    .line 45
    invoke-virtual {v2}, Landroid/view/View;->getVisibility()I

    .line 46
    .line 47
    .line 48
    move-result v3

    .line 49
    const/16 v4, 0x8

    .line 50
    .line 51
    if-eq v3, v4, :cond_2

    .line 52
    .line 53
    invoke-virtual {v2}, Landroid/view/View;->animate()Landroid/view/ViewPropertyAnimator;

    .line 54
    .line 55
    .line 56
    move-result-object v3

    .line 57
    invoke-virtual {v3}, Landroid/view/ViewPropertyAnimator;->cancel()V

    .line 58
    .line 59
    .line 60
    const/4 v3, 0x0

    .line 61
    const-wide/16 v4, 0xa

    .line 62
    .line 63
    const/4 v6, 0x0

    .line 64
    if-eqz p2, :cond_0

    .line 65
    .line 66
    invoke-virtual {v2, v6}, Landroid/view/View;->setAlpha(F)V

    .line 67
    .line 68
    .line 69
    invoke-virtual {p0, v2}, Lfnm;->ak(Landroid/view/View;)V

    .line 70
    .line 71
    .line 72
    goto :goto_1

    .line 73
    :cond_0
    invoke-virtual {v2}, Landroid/view/View;->animate()Landroid/view/ViewPropertyAnimator;

    .line 74
    .line 75
    .line 76
    move-result-object v7

    .line 77
    invoke-virtual {v7, v6}, Landroid/view/ViewPropertyAnimator;->alpha(F)Landroid/view/ViewPropertyAnimator;

    .line 78
    .line 79
    .line 80
    move-result-object v7

    .line 81
    invoke-virtual {v7, v4, v5}, Landroid/view/ViewPropertyAnimator;->setDuration(J)Landroid/view/ViewPropertyAnimator;

    .line 82
    .line 83
    .line 84
    move-result-object v7

    .line 85
    new-instance v8, Lfmk;

    .line 86
    .line 87
    const/4 v9, 0x7

    .line 88
    invoke-direct {v8, p0, v2, v9, v3}, Lfmk;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {v7, v8}, Landroid/view/ViewPropertyAnimator;->withEndAction(Ljava/lang/Runnable;)Landroid/view/ViewPropertyAnimator;

    .line 92
    .line 93
    .line 94
    move-result-object v7

    .line 95
    invoke-virtual {v7}, Landroid/view/ViewPropertyAnimator;->start()V

    .line 96
    .line 97
    .line 98
    :goto_1
    const-class v7, Landroid/view/SurfaceView;

    .line 99
    .line 100
    invoke-static {v2, v7, v3}, Ltrw;->o(Landroid/view/View;Ljava/lang/Class;Ljava/util/function/Predicate;)Lwyx;

    .line 101
    .line 102
    .line 103
    move-result-object v2

    .line 104
    move-object v3, v2

    .line 105
    check-cast v3, Lxed;

    .line 106
    .line 107
    iget v3, v3, Lxed;->d:I

    .line 108
    .line 109
    move v7, v0

    .line 110
    :goto_2
    if-ge v7, v3, :cond_2

    .line 111
    .line 112
    invoke-interface {v2, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object v8

    .line 116
    check-cast v8, Landroid/view/SurfaceView;

    .line 117
    .line 118
    iget-object v9, p0, Lfnm;->u:Ljava/util/Set;

    .line 119
    .line 120
    invoke-interface {v9, v8}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 121
    .line 122
    .line 123
    invoke-virtual {v8}, Landroid/view/SurfaceView;->animate()Landroid/view/ViewPropertyAnimator;

    .line 124
    .line 125
    .line 126
    move-result-object v9

    .line 127
    invoke-virtual {v9}, Landroid/view/ViewPropertyAnimator;->cancel()V

    .line 128
    .line 129
    .line 130
    if-eqz p2, :cond_1

    .line 131
    .line 132
    invoke-virtual {v8, v6}, Landroid/view/SurfaceView;->setAlpha(F)V

    .line 133
    .line 134
    .line 135
    goto :goto_3

    .line 136
    :cond_1
    invoke-virtual {v8}, Landroid/view/SurfaceView;->animate()Landroid/view/ViewPropertyAnimator;

    .line 137
    .line 138
    .line 139
    move-result-object v8

    .line 140
    invoke-virtual {v8, v6}, Landroid/view/ViewPropertyAnimator;->alpha(F)Landroid/view/ViewPropertyAnimator;

    .line 141
    .line 142
    .line 143
    move-result-object v8

    .line 144
    invoke-virtual {v8, v4, v5}, Landroid/view/ViewPropertyAnimator;->setDuration(J)Landroid/view/ViewPropertyAnimator;

    .line 145
    .line 146
    .line 147
    move-result-object v8

    .line 148
    invoke-virtual {v8}, Landroid/view/ViewPropertyAnimator;->start()V

    .line 149
    .line 150
    .line 151
    :goto_3
    add-int/lit8 v7, v7, 0x1

    .line 152
    .line 153
    goto :goto_2

    .line 154
    :cond_2
    add-int/lit8 v1, v1, 0x1

    .line 155
    .line 156
    goto/16 :goto_0

    .line 157
    .line 158
    :cond_3
    return-void
.end method

.method public final ak(Landroid/view/View;)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lfnm;->x:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lfnm;->q:Landroid/view/View;

    .line 6
    .line 7
    invoke-virtual {p1, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-direct {p0}, Lfnm;->au()V

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x4

    .line 18
    invoke-virtual {p1, p0}, Landroid/view/View;->setVisibility(I)V

    .line 19
    .line 20
    .line 21
    :goto_0
    return-void
.end method

.method public final al(Landroid/view/View;)V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_0

    .line 3
    .line 4
    invoke-virtual {p1}, Landroid/view/View;->animate()Landroid/view/ViewPropertyAnimator;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    invoke-virtual {v1}, Landroid/view/ViewPropertyAnimator;->cancel()V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p1, v0}, Landroid/view/View;->setVisibility(I)V

    .line 12
    .line 13
    .line 14
    const/high16 v1, 0x3f800000    # 1.0f

    .line 15
    .line 16
    invoke-virtual {p1, v1}, Landroid/view/View;->setAlpha(F)V

    .line 17
    .line 18
    .line 19
    :cond_0
    iget-boolean p1, p0, Lfnm;->w:Z

    .line 20
    .line 21
    if-eqz p1, :cond_1

    .line 22
    .line 23
    iput-boolean v0, p0, Lfnm;->w:Z

    .line 24
    .line 25
    iget-object p0, p0, Lfnm;->o:Lkab;

    .line 26
    .line 27
    const/4 p1, 0x1

    .line 28
    invoke-virtual {p0, p1}, Lkab;->b(Z)V

    .line 29
    .line 30
    .line 31
    const/4 p1, 0x0

    .line 32
    invoke-virtual {p0, p1}, Lkab;->g(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V

    .line 33
    .line 34
    .line 35
    :cond_1
    return-void
.end method

.method public final d()V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lfnm;->q:Landroid/view/View;

    .line 3
    .line 4
    const/4 v1, 0x1

    .line 5
    iput v1, p0, Lfnm;->y:I

    .line 6
    .line 7
    iput-object v0, p0, Lfnm;->s:Ljava/lang/Runnable;

    .line 8
    .line 9
    const-string v0, "agentic_dictation_edits_tooltip"

    .line 10
    .line 11
    invoke-static {v0, v1, v1}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 12
    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    iput-boolean v0, p0, Lfnm;->t:Z

    .line 16
    .line 17
    invoke-super {p0}, Lfmo;->d()V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final f()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lfnm;->ap()V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lfnm;->aq()V

    .line 5
    .line 6
    .line 7
    invoke-super {p0}, Lfmo;->f()V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final g()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lfnm;->ap()V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lfnm;->aq()V

    .line 5
    .line 6
    .line 7
    invoke-super {p0}, Lfmo;->g()V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final h()V
    .locals 6

    .line 1
    iget v0, p0, Lfnm;->y:I

    .line 2
    .line 3
    add-int/lit8 v1, v0, -0x1

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-eqz v0, :cond_5

    .line 7
    .line 8
    const/4 v0, 0x1

    .line 9
    if-eqz v1, :cond_2

    .line 10
    .line 11
    if-eq v1, v0, :cond_1

    .line 12
    .line 13
    const/4 v3, 0x2

    .line 14
    if-ne v1, v3, :cond_0

    .line 15
    .line 16
    new-instance v2, Lfll;

    .line 17
    .line 18
    const/16 v1, 0xd

    .line 19
    .line 20
    invoke-direct {v2, p0, v1}, Lfll;-><init>(Ljava/lang/Object;I)V

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    new-instance p0, Ljava/lang/RuntimeException;

    .line 25
    .line 26
    invoke-direct {p0, v2, v2}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 27
    .line 28
    .line 29
    throw p0

    .line 30
    :cond_1
    new-instance v2, Lfll;

    .line 31
    .line 32
    const/16 v1, 0xc

    .line 33
    .line 34
    invoke-direct {v2, p0, v1}, Lfll;-><init>(Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    :cond_2
    :goto_0
    if-eqz v2, :cond_4

    .line 38
    .line 39
    iget-object v1, p0, Lfnm;->v:Ljava/util/concurrent/ScheduledFuture;

    .line 40
    .line 41
    if-eqz v1, :cond_3

    .line 42
    .line 43
    const/4 v3, 0x0

    .line 44
    invoke-interface {v1, v3}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 45
    .line 46
    .line 47
    :cond_3
    sget-object v1, Lnqi;->a:Lnqi;

    .line 48
    .line 49
    const-wide/16 v3, 0x1b1

    .line 50
    .line 51
    sget-object v5, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 52
    .line 53
    invoke-interface {v1, v2, v3, v4, v5}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    iput-object v1, p0, Lfnm;->v:Ljava/util/concurrent/ScheduledFuture;

    .line 58
    .line 59
    iput v0, p0, Lfnm;->y:I

    .line 60
    .line 61
    :cond_4
    invoke-super {p0}, Lfmo;->h()V

    .line 62
    .line 63
    .line 64
    return-void

    .line 65
    :cond_5
    throw v2
.end method

.method public final j(ZZ)V
    .locals 0

    .line 1
    sget-object p2, Lndf;->au:Lomh;

    .line 2
    .line 3
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    check-cast p2, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result p2

    .line 13
    if-eqz p2, :cond_0

    .line 14
    .line 15
    if-nez p1, :cond_0

    .line 16
    .line 17
    iget-object p1, p0, Lfnm;->f:Lfmg;

    .line 18
    .line 19
    sget-object p2, Lfmg;->a:Lfmg;

    .line 20
    .line 21
    if-eq p1, p2, :cond_0

    .line 22
    .line 23
    invoke-virtual {p0}, Lfmo;->M()V

    .line 24
    .line 25
    .line 26
    :cond_0
    return-void
.end method

.method public final k(Z)V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lfnm;->w:Z

    .line 3
    .line 4
    iget-object v1, p0, Lfnm;->r:Ljava/util/concurrent/ScheduledFuture;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    invoke-interface {v1, v0}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 10
    .line 11
    .line 12
    iput-object v2, p0, Lfnm;->r:Ljava/util/concurrent/ScheduledFuture;

    .line 13
    .line 14
    :cond_0
    iget-object v1, p0, Lfnm;->v:Ljava/util/concurrent/ScheduledFuture;

    .line 15
    .line 16
    if-eqz v1, :cond_1

    .line 17
    .line 18
    invoke-interface {v1, v0}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 19
    .line 20
    .line 21
    iput-object v2, p0, Lfnm;->v:Ljava/util/concurrent/ScheduledFuture;

    .line 22
    .line 23
    :cond_1
    invoke-direct {p0}, Lfnm;->aq()V

    .line 24
    .line 25
    .line 26
    iput-object v2, p0, Lfnm;->q:Landroid/view/View;

    .line 27
    .line 28
    invoke-super {p0, p1}, Lfmo;->k(Z)V

    .line 29
    .line 30
    .line 31
    if-nez p1, :cond_2

    .line 32
    .line 33
    iget-object p1, p0, Lfmo;->a:Lpvz;

    .line 34
    .line 35
    sget-object v0, Lqgi;->a:Lqgi;

    .line 36
    .line 37
    invoke-interface {p1, v0}, Lpvz;->a(Lqgi;)Landroid/view/View;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    check-cast p1, Landroid/view/ViewGroup;

    .line 42
    .line 43
    if-eqz p1, :cond_2

    .line 44
    .line 45
    invoke-static {p1}, Lfnm;->an(Landroid/view/View;)Landroid/view/ViewGroup;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    invoke-static {p1}, Lfnm;->ao(Landroid/view/View;)V

    .line 50
    .line 51
    .line 52
    :cond_2
    iput-object v2, p0, Lfnm;->p:Landroid/view/ViewGroup;

    .line 53
    .line 54
    return-void
.end method

.method public final l(Lfmg;)V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lfnm;->x:Z

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    sget-object v0, Lfmg;->a:Lfmg;

    .line 6
    .line 7
    if-eq p1, v0, :cond_2

    .line 8
    .line 9
    iget-object v0, p0, Lfmo;->a:Lpvz;

    .line 10
    .line 11
    sget-object v1, Lqgi;->a:Lqgi;

    .line 12
    .line 13
    invoke-interface {v0, v1}, Lpvz;->a(Lqgi;)Landroid/view/View;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Landroid/view/ViewGroup;

    .line 18
    .line 19
    invoke-virtual {p0, v0}, Lfmo;->V(Landroid/view/ViewGroup;)V

    .line 20
    .line 21
    .line 22
    sget-object v0, Lfmg;->g:Lfmg;

    .line 23
    .line 24
    if-eq p1, v0, :cond_1

    .line 25
    .line 26
    sget-object v0, Lfmg;->f:Lfmg;

    .line 27
    .line 28
    if-eq p1, v0, :cond_1

    .line 29
    .line 30
    iget-object v0, p0, Lfnm;->d:Landroid/view/View;

    .line 31
    .line 32
    if-eqz v0, :cond_1

    .line 33
    .line 34
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 35
    .line 36
    const/16 v1, 0x21

    .line 37
    .line 38
    if-lt v0, v1, :cond_1

    .line 39
    .line 40
    iget-object v0, p0, Lfmo;->e:Lflw;

    .line 41
    .line 42
    if-nez v0, :cond_0

    .line 43
    .line 44
    iget-object v0, p0, Lfnm;->d:Landroid/view/View;

    .line 45
    .line 46
    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    invoke-virtual {p0, v1}, Lfmo;->v(Landroid/content/Context;)F

    .line 51
    .line 52
    .line 53
    move-result v1

    .line 54
    invoke-static {v0, v1}, Lfhf;->l(Landroid/view/View;F)Lflw;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    :cond_0
    iget-object v1, p0, Lfnm;->d:Landroid/view/View;

    .line 59
    .line 60
    invoke-virtual {p0, v1, v0}, Lfmo;->W(Landroid/view/View;Lflw;)V

    .line 61
    .line 62
    .line 63
    :cond_1
    iget-object v0, p0, Lfnm;->p:Landroid/view/ViewGroup;

    .line 64
    .line 65
    const/4 v1, 0x1

    .line 66
    invoke-virtual {p0, v0, v1}, Lfnm;->aj(Landroid/view/ViewGroup;Z)V

    .line 67
    .line 68
    .line 69
    iget-object v0, p0, Lfnm;->g:Ljava/lang/CharSequence;

    .line 70
    .line 71
    iget-boolean v1, p0, Lfnm;->h:Z

    .line 72
    .line 73
    invoke-virtual {p1}, Lfmg;->ordinal()I

    .line 74
    .line 75
    .line 76
    move-result p1

    .line 77
    packed-switch p1, :pswitch_data_0

    .line 78
    .line 79
    .line 80
    goto :goto_0

    .line 81
    :pswitch_0
    invoke-virtual {p0}, Lfmo;->c()V

    .line 82
    .line 83
    .line 84
    goto :goto_0

    .line 85
    :pswitch_1
    invoke-virtual {p0}, Lfmo;->f()V

    .line 86
    .line 87
    .line 88
    goto :goto_0

    .line 89
    :pswitch_2
    invoke-virtual {p0}, Lfmo;->g()V

    .line 90
    .line 91
    .line 92
    goto :goto_0

    .line 93
    :pswitch_3
    invoke-virtual {p0}, Lfmo;->e()V

    .line 94
    .line 95
    .line 96
    goto :goto_0

    .line 97
    :pswitch_4
    invoke-virtual {p0}, Lfmo;->h()V

    .line 98
    .line 99
    .line 100
    :goto_0
    invoke-virtual {p0, v0, v1}, Lfmo;->U(Ljava/lang/CharSequence;Z)V

    .line 101
    .line 102
    .line 103
    :cond_2
    return-void

    .line 104
    nop

    .line 105
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final n(Landroid/content/Context;Lsna;Lflr;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lfnm;->v:Ljava/util/concurrent/ScheduledFuture;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    invoke-interface {v0, v2}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 8
    .line 9
    .line 10
    iput-object v1, p0, Lfnm;->v:Ljava/util/concurrent/ScheduledFuture;

    .line 11
    .line 12
    :cond_0
    const/4 v0, 0x1

    .line 13
    iput v0, p0, Lfnm;->y:I

    .line 14
    .line 15
    iput-object v1, p0, Lfnm;->s:Ljava/lang/Runnable;

    .line 16
    .line 17
    invoke-direct {p0}, Lfnm;->aq()V

    .line 18
    .line 19
    .line 20
    invoke-super {p0, p1, p2, p3}, Lfmo;->n(Landroid/content/Context;Lsna;Lflr;)V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public final o()V
    .locals 2

    .line 1
    invoke-super {p0}, Lfmo;->o()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lfnm;->p:Landroid/view/ViewGroup;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-virtual {p0, v0, v1}, Lfnm;->aj(Landroid/view/ViewGroup;Z)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final u(ILjava/lang/Runnable;)V
    .locals 0

    .line 1
    iput p1, p0, Lfnm;->y:I

    .line 2
    .line 3
    iput-object p2, p0, Lfnm;->s:Ljava/lang/Runnable;

    .line 4
    .line 5
    return-void
.end method

.method protected final y()I
    .locals 0

    .line 1
    const p0, 0x7f0b04ff

    .line 2
    .line 3
    .line 4
    return p0
.end method
