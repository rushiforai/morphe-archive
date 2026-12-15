.class public final Lhtt;
.super Ljx;
.source "PG"


# static fields
.field private static final A:Lxhg;

.field private static final B:[I

.field public static final synthetic z:I


# instance fields
.field private final C:Landroid/content/Context;

.field private final D:Z

.field private final E:Z

.field private final F:I

.field private final G:I

.field private final H:I

.field private final I:Z

.field private final J:Z

.field private final K:Lbwb;

.field private final L:Lbwb;

.field private final M:Lkh;

.field private final N:Lbnb;

.field private final O:Lbnb;

.field private final P:Lbnb;

.field private Q:I

.field private R:I

.field private S:I

.field private T:I

.field private U:Z

.field private V:Z

.field private W:Z

.field public final a:Lhtq;

.field public final d:Landroid/view/View;

.field public final e:Landroid/view/View;

.field public final f:Landroid/support/v7/widget/RecyclerView;

.field public g:Lwyx;

.field public final h:Ljava/util/Set;

.field public final i:Ljava/util/Map;

.field public j:Z

.field public final k:Landroid/view/View$OnLayoutChangeListener;

.field public l:Lovu;

.field public m:Lovu;

.field public n:Lwyx;

.field public o:I

.field public p:Z

.field public q:Z

.field public r:Landroid/view/View;

.field public s:Z

.field public t:Z

.field public u:I

.field public v:I

.field public w:Z

.field public x:Z

.field public final y:Lmhr;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/WritingToolsStylesAdapter"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhtt;->A:Lxhg;

    .line 8
    .line 9
    const/16 v0, 0x32

    .line 10
    .line 11
    const/16 v1, 0x21

    .line 12
    .line 13
    const/16 v2, 0x46

    .line 14
    .line 15
    const/16 v3, 0x64

    .line 16
    .line 17
    filled-new-array {v2, v3, v0, v0, v1}, [I

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    sput-object v0, Lhtt;->B:[I

    .line 22
    .line 23
    return-void
.end method

.method public constructor <init>(Lhtq;Landroid/content/Context;Landroid/view/View;Landroid/view/View;ZZZLandroid/support/v7/widget/RecyclerView;Lwyx;Z)V
    .locals 5

    .line 1
    invoke-direct {p0}, Ljx;-><init>()V

    new-instance v0, Ljava/util/HashSet;

    .line 2
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    iput-object v0, p0, Lhtt;->h:Ljava/util/Set;

    new-instance v0, Ljava/util/HashMap;

    .line 3
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    iput-object v0, p0, Lhtt;->i:Ljava/util/Map;

    const/4 v0, 0x1

    iput-boolean v0, p0, Lhtt;->j:Z

    new-instance v1, Lhtj;

    .line 4
    invoke-direct {v1, p0}, Lhtj;-><init>(Lhtt;)V

    iput-object v1, p0, Lhtt;->K:Lbwb;

    new-instance v1, Lhtk;

    .line 5
    invoke-direct {v1, p0}, Lhtk;-><init>(Lhtt;)V

    iput-object v1, p0, Lhtt;->L:Lbwb;

    new-instance v1, Lhtl;

    .line 6
    invoke-direct {v1, p0}, Lhtl;-><init>(Lhtt;)V

    iput-object v1, p0, Lhtt;->M:Lkh;

    const/4 v1, -0x1

    iput v1, p0, Lhtt;->o:I

    const/4 v1, 0x0

    iput-boolean v1, p0, Lhtt;->s:Z

    iput v1, p0, Lhtt;->Q:I

    iput v1, p0, Lhtt;->R:I

    iput-object p8, p0, Lhtt;->f:Landroid/support/v7/widget/RecyclerView;

    iput-boolean p6, p0, Lhtt;->E:Z

    iput-object p1, p0, Lhtt;->a:Lhtq;

    iput-boolean p7, p0, Lhtt;->I:Z

    iput-boolean p10, p0, Lhtt;->J:Z

    sget-object p1, Lhtt;->A:Lxhg;

    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    move-result-object p1

    .line 7
    check-cast p1, Lxhd;

    const/16 p6, 0x10b

    const-string p10, "WritingToolsStylesAdapter.java"

    const-string v2, "com/google/android/apps/inputmethod/libs/jarvis/WritingToolsStylesAdapter"

    const-string v3, "<init>"

    invoke-interface {p1, v2, v3, p6, p10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object p1

    check-cast p1, Lxhd;

    const-string p6, "isScreenContextAvailable: %s"

    invoke-static {p7}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object p7

    invoke-interface {p1, p6, p7}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    iput-object p9, p0, Lhtt;->n:Lwyx;

    if-eqz p9, :cond_0

    .line 8
    invoke-virtual {p0, p9}, Lhtt;->C(Lwyx;)Lwyx;

    move-result-object p1

    iput-object p1, p0, Lhtt;->g:Lwyx;

    invoke-virtual {p0}, Lhtt;->y()I

    move-result p1

    iput p1, p0, Lhtt;->o:I

    iget-object p6, p0, Lhtt;->g:Lwyx;

    .line 9
    invoke-virtual {p6, p1}, Lwyx;->get(I)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Lovu;

    iput-object p1, p0, Lhtt;->l:Lovu;

    goto/16 :goto_2

    .line 10
    :cond_0
    new-instance p1, Lwys;

    const/4 p6, 0x4

    .line 11
    invoke-direct {p1, p6}, Lwym;-><init>(I)V

    .line 12
    invoke-static {}, Lrji;->c()Z

    move-result p6

    .line 13
    invoke-static {}, Lovu;->values()[Lovu;

    move-result-object p7

    array-length p9, p7

    move p10, v1

    :goto_0
    if-ge p10, p9, :cond_9

    aget-object v2, p7, p10

    sget-object v3, Lovu;->a:Lovu;

    if-ne v2, v3, :cond_1

    iget-boolean v3, p0, Lhtt;->E:Z

    if-eqz v3, :cond_8

    :cond_1
    sget-object v3, Lovu;->b:Lovu;

    if-ne v2, v3, :cond_2

    iget-boolean v3, p0, Lhtt;->D:Z

    .line 14
    invoke-static {v3}, Lhwk;->a(Z)Z

    move-result v3

    if-eqz v3, :cond_8

    sget-object v3, Lhwk;->E:Lomh;

    .line 15
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Ljava/lang/Boolean;

    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v3

    if-eqz v3, :cond_8

    iget-boolean v3, p0, Lhtt;->I:Z

    if-eqz v3, :cond_8

    if-eqz p6, :cond_8

    move v3, v0

    goto :goto_1

    :cond_2
    move v3, p6

    :goto_1
    sget-object v4, Lovu;->c:Lovu;

    if-ne v2, v4, :cond_4

    iget-boolean v4, p0, Lhtt;->D:Z

    .line 16
    invoke-static {v4}, Lhwk;->a(Z)Z

    move-result v4

    if-eqz v4, :cond_8

    sget-object v4, Lhwk;->F:Lomh;

    .line 17
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ljava/lang/Boolean;

    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v4

    if-eqz v4, :cond_8

    iget-boolean v4, p0, Lhtt;->I:Z

    if-nez v4, :cond_3

    .line 18
    invoke-static {}, Lhqm;->h()Z

    move-result v4

    if-eqz v4, :cond_8

    .line 19
    invoke-static {p2}, Lhqm;->c(Landroid/content/Context;)Ljava/lang/String;

    move-result-object v4

    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v4

    if-nez v4, :cond_8

    :cond_3
    if-eqz v3, :cond_8

    move v3, v0

    :cond_4
    sget-object v4, Lovu;->d:Lovu;

    if-ne v2, v4, :cond_6

    iget-boolean v4, p0, Lhtt;->D:Z

    .line 20
    invoke-static {v4}, Lhwk;->a(Z)Z

    move-result v4

    if-eqz v4, :cond_8

    sget-object v4, Lhwk;->G:Lomh;

    .line 21
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ljava/lang/Boolean;

    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v4

    if-eqz v4, :cond_8

    iget-boolean v4, p0, Lhtt;->I:Z

    if-nez v4, :cond_5

    sget-object v4, Lhwk;->H:Lomh;

    .line 22
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ljava/lang/Boolean;

    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v4

    if-eqz v4, :cond_8

    :cond_5
    if-eqz v3, :cond_8

    :cond_6
    sget-object v3, Lovu;->l:Lovu;

    if-ne v2, v3, :cond_7

    .line 23
    invoke-static {p2}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    move-result-object v3

    const-class v4, Lgqo;

    .line 24
    invoke-virtual {v3, v4}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a(Ljava/lang/Class;)Lqkk;

    move-result-object v3

    if-eqz v3, :cond_8

    :cond_7
    sget-object v3, Lovu;->m:Lovu;

    if-eq v2, v3, :cond_8

    .line 25
    invoke-virtual {p1, v2}, Lwys;->h(Ljava/lang/Object;)V

    :cond_8
    add-int/lit8 p10, p10, 0x1

    goto/16 :goto_0

    .line 26
    :cond_9
    invoke-virtual {p1}, Lwys;->g()Lwyx;

    move-result-object p1

    iput-object p1, p0, Lhtt;->g:Lwyx;

    .line 27
    :goto_2
    iput-object p2, p0, Lhtt;->C:Landroid/content/Context;

    iput-object p3, p0, Lhtt;->d:Landroid/view/View;

    iput-object p4, p0, Lhtt;->e:Landroid/view/View;

    .line 28
    invoke-virtual {p2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object p1

    const p3, 0x7f070a41

    .line 29
    invoke-virtual {p1, p3}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    move-result p1

    iput p1, p0, Lhtt;->F:I

    new-instance p1, Lmhr;

    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lhtt;->y:Lmhr;

    iput-boolean p5, p0, Lhtt;->D:Z

    .line 30
    sget-object p1, Lhwk;->ai:Lomh;

    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Ljava/lang/Boolean;

    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result p1

    iput-boolean p1, p0, Lhtt;->t:Z

    .line 31
    invoke-virtual {p8}, Landroid/support/v7/widget/RecyclerView;->getContext()Landroid/content/Context;

    move-result-object p1

    const p3, 0x7f04034e

    .line 32
    invoke-static {p1, p3, v1}, Lslw;->g(Landroid/content/Context;II)I

    move-result p1

    iput p1, p0, Lhtt;->G:I

    .line 33
    invoke-virtual {p2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object p1

    const p2, 0x7f070a57

    .line 34
    invoke-virtual {p1, p2}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    move-result p1

    iput p1, p0, Lhtt;->H:I

    iget-object p1, p8, Landroid/support/v7/widget/RecyclerView;->P:Lkw;

    if-nez p1, :cond_a

    .line 35
    new-instance p1, Lkw;

    invoke-direct {p1, p8}, Lkw;-><init>(Landroid/support/v7/widget/RecyclerView;)V

    .line 36
    :cond_a
    new-instance p2, Lhtr;

    invoke-direct {p2, p0, p1, v0, v0}, Lhtr;-><init>(Lhtt;Lkw;ZZ)V

    iput-object p2, p0, Lhtt;->N:Lbnb;

    new-instance p2, Lhtr;

    .line 37
    invoke-direct {p2, p0, p1, v1, v0}, Lhtr;-><init>(Lhtt;Lkw;ZZ)V

    iput-object p2, p0, Lhtt;->O:Lbnb;

    new-instance p2, Lhtr;

    .line 38
    invoke-direct {p2, p0, p1, v1, v1}, Lhtr;-><init>(Lhtt;Lkw;ZZ)V

    iput-object p2, p0, Lhtt;->P:Lbnb;

    new-instance p1, Lfbq;

    const/16 p2, 0xa

    invoke-direct {p1, p0, p2}, Lfbq;-><init>(Ljava/lang/Object;I)V

    iput-object p1, p0, Lhtt;->k:Landroid/view/View$OnLayoutChangeListener;

    return-void
.end method

.method public static L(Landroid/support/v7/widget/RecyclerView;Landroid/support/v7/widget/LinearLayoutManager;Landroid/view/View;)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p2}, Landroid/view/View;->getWidth()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    sub-int/2addr v0, v1

    .line 10
    invoke-static {p2}, Landroid/support/v7/widget/LinearLayoutManager;->bK(Landroid/view/View;)I

    .line 11
    .line 12
    .line 13
    move-result p2

    .line 14
    div-int/lit8 v0, v0, 0x2

    .line 15
    .line 16
    sub-int/2addr p2, v0

    .line 17
    invoke-virtual {p1}, Lkd;->aJ()I

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    sub-int/2addr p2, p1

    .line 22
    const/4 p1, 0x0

    .line 23
    invoke-virtual {p0, p2, p1}, Landroid/support/v7/widget/RecyclerView;->scrollBy(II)V

    .line 24
    .line 25
    .line 26
    return-void
.end method

.method public static O(Landroid/view/View;I)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget v1, v0, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 8
    .line 9
    if-eq v1, p1, :cond_0

    .line 10
    .line 11
    iput p1, v0, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 12
    .line 13
    invoke-virtual {p0, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method private final Y(I)F
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lhtt;->V(I)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    const/high16 p0, 0x3f000000    # 0.5f

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/high16 p0, 0x3f800000    # 1.0f

    .line 11
    .line 12
    :goto_0
    return p0
.end method

.method private final Z(Lcom/google/android/material/button/MaterialButton;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lhtt;->i:Ljava/util/Map;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/lang/Runnable;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method private static aa(Landroid/view/View;Ljava/lang/Runnable;)V
    .locals 2

    .line 1
    new-instance v0, Lhmm;

    .line 2
    .line 3
    const/16 v1, 0x10

    .line 4
    .line 5
    invoke-direct {v0, p0, p1, v1}, Lhmm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0, v0}, Landroid/view/View;->postOnAnimation(Ljava/lang/Runnable;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method private final ab(Lcom/google/android/material/button/MaterialButton;ZJ)V
    .locals 10

    .line 1
    invoke-direct {p0, p1}, Lhtt;->Z(Lcom/google/android/material/button/MaterialButton;)V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lhtt;->C:Landroid/content/Context;

    .line 5
    .line 6
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    invoke-virtual {v0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    iget v0, v0, Landroid/util/DisplayMetrics;->density:F

    .line 15
    .line 16
    const/high16 v1, 0x42d80000    # 108.0f

    .line 17
    .line 18
    mul-float/2addr v0, v1

    .line 19
    const/4 v1, 0x0

    .line 20
    invoke-virtual {p1, v1}, Lcom/google/android/material/button/MaterialButton;->setClickable(Z)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {p1}, Lcom/google/android/material/button/MaterialButton;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    if-eqz v2, :cond_0

    .line 28
    .line 29
    const/4 v3, -0x2

    .line 30
    iput v3, v2, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 31
    .line 32
    invoke-virtual {p1, v2}, Lcom/google/android/material/button/MaterialButton;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 33
    .line 34
    .line 35
    :cond_0
    float-to-int v0, v0

    .line 36
    invoke-virtual {p1, v1, v1}, Lcom/google/android/material/button/MaterialButton;->measure(II)V

    .line 37
    .line 38
    .line 39
    invoke-virtual {p1}, Lcom/google/android/material/button/MaterialButton;->getMeasuredWidth()I

    .line 40
    .line 41
    .line 42
    move-result v1

    .line 43
    if-eqz v2, :cond_1

    .line 44
    .line 45
    iput v0, v2, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 46
    .line 47
    invoke-virtual {p1, v2}, Lcom/google/android/material/button/MaterialButton;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 48
    .line 49
    .line 50
    :cond_1
    iget-object v2, p0, Lhtt;->L:Lbwb;

    .line 51
    .line 52
    new-instance v7, Lbwe;

    .line 53
    .line 54
    invoke-direct {v7, p1, v2}, Lbwe;-><init>(Ljava/lang/Object;Lbwb;)V

    .line 55
    .line 56
    .line 57
    int-to-float v1, v1

    .line 58
    new-instance v2, Lbwf;

    .line 59
    .line 60
    invoke-direct {v2, v1}, Lbwf;-><init>(F)V

    .line 61
    .line 62
    .line 63
    const v1, 0x3f4ccccd    # 0.8f

    .line 64
    .line 65
    .line 66
    invoke-virtual {v2, v1}, Lbwf;->c(F)V

    .line 67
    .line 68
    .line 69
    const/high16 v1, 0x43be0000    # 380.0f

    .line 70
    .line 71
    invoke-virtual {v2, v1}, Lbwf;->e(F)V

    .line 72
    .line 73
    .line 74
    iput-object v2, v7, Lbwe;->t:Lbwf;

    .line 75
    .line 76
    int-to-float v0, v0

    .line 77
    invoke-virtual {v7, v0}, Lbvz;->o(F)V

    .line 78
    .line 79
    .line 80
    const/4 v0, 0x2

    .line 81
    new-array v0, v0, [F

    .line 82
    .line 83
    fill-array-data v0, :array_0

    .line 84
    .line 85
    .line 86
    invoke-static {v0}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 87
    .line 88
    .line 89
    move-result-object v8

    .line 90
    const-wide/16 v0, 0xa6

    .line 91
    .line 92
    invoke-virtual {v8, v0, v1}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 93
    .line 94
    .line 95
    new-instance v0, Lhti;

    .line 96
    .line 97
    invoke-direct {v0, p0, p1, p2}, Lhti;-><init>(Lhtt;Lcom/google/android/material/button/MaterialButton;Z)V

    .line 98
    .line 99
    .line 100
    invoke-virtual {v8, v0}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 101
    .line 102
    .line 103
    new-instance v0, Lhtm;

    .line 104
    .line 105
    invoke-direct {v0, p0, p1, v7, p2}, Lhtm;-><init>(Lhtt;Lcom/google/android/material/button/MaterialButton;Lbwe;Z)V

    .line 106
    .line 107
    .line 108
    invoke-virtual {v8, v0}, Landroid/animation/ValueAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 109
    .line 110
    .line 111
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    new-instance v5, Lhrc;

    .line 115
    .line 116
    const/16 p2, 0xb

    .line 117
    .line 118
    invoke-direct {v5, v7, p2}, Lhrc;-><init>(Ljava/lang/Object;I)V

    .line 119
    .line 120
    .line 121
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 122
    .line 123
    .line 124
    new-instance v6, Lhrc;

    .line 125
    .line 126
    const/16 p2, 0xc

    .line 127
    .line 128
    invoke-direct {v6, v8, p2}, Lhrc;-><init>(Ljava/lang/Object;I)V

    .line 129
    .line 130
    .line 131
    iget-object p0, p0, Lhtt;->i:Ljava/util/Map;

    .line 132
    .line 133
    new-instance v3, Lfkg;

    .line 134
    .line 135
    const/4 v9, 0x3

    .line 136
    move-object v4, p1

    .line 137
    invoke-direct/range {v3 .. v9}, Lfkg;-><init>(Lcom/google/android/material/button/MaterialButton;Ljava/lang/Runnable;Ljava/lang/Runnable;Lbwe;Landroid/animation/ValueAnimator;I)V

    .line 138
    .line 139
    .line 140
    invoke-interface {p0, v4, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 141
    .line 142
    .line 143
    const-wide/16 p0, 0x0

    .line 144
    .line 145
    cmp-long p0, p3, p0

    .line 146
    .line 147
    if-lez p0, :cond_2

    .line 148
    .line 149
    invoke-virtual {v4, v5, p3, p4}, Lcom/google/android/material/button/MaterialButton;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 150
    .line 151
    .line 152
    goto :goto_0

    .line 153
    :cond_2
    invoke-interface {v5}, Ljava/lang/Runnable;->run()V

    .line 154
    .line 155
    .line 156
    :goto_0
    const-wide/16 p0, 0xc8

    .line 157
    .line 158
    add-long/2addr p3, p0

    .line 159
    invoke-virtual {v4, v6, p3, p4}, Lcom/google/android/material/button/MaterialButton;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 160
    .line 161
    .line 162
    return-void

    .line 163
    :array_0
    .array-data 4
        0x0
        0x3f800000    # 1.0f
    .end array-data
.end method

.method private final ac(Landroid/view/View;ZZ)V
    .locals 0

    .line 1
    if-eqz p1, :cond_2

    .line 2
    .line 3
    if-nez p3, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lhtt;->P:Lbnb;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    if-eqz p2, :cond_1

    .line 9
    .line 10
    iget-object p0, p0, Lhtt;->N:Lbnb;

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_1
    iget-object p0, p0, Lhtt;->O:Lbnb;

    .line 14
    .line 15
    :goto_0
    invoke-static {p1, p0}, Lboz;->q(Landroid/view/View;Lbnb;)V

    .line 16
    .line 17
    .line 18
    :cond_2
    return-void
.end method

.method private final ad(Lhts;I)V
    .locals 5

    .line 1
    iget-object v0, p1, Lhts;->a:Landroid/view/View;

    .line 2
    .line 3
    iget-boolean v1, p0, Lhtt;->j:Z

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0, p2}, Lhtt;->V(I)Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-nez v1, :cond_0

    .line 14
    .line 15
    move v1, v3

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    move v1, v2

    .line 18
    :goto_0
    const v4, 0x7f0b0699

    .line 19
    .line 20
    .line 21
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-virtual {v0, v4, v1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    if-ltz p2, :cond_3

    .line 29
    .line 30
    iget-object v1, p0, Lhtt;->g:Lwyx;

    .line 31
    .line 32
    check-cast v1, Lxed;

    .line 33
    .line 34
    iget v1, v1, Lxed;->d:I

    .line 35
    .line 36
    if-ge p2, v1, :cond_3

    .line 37
    .line 38
    iget-object v1, p0, Lhtt;->i:Ljava/util/Map;

    .line 39
    .line 40
    iget-object p1, p1, Lhts;->s:Lcom/google/android/material/button/MaterialButton;

    .line 41
    .line 42
    invoke-interface {v1, p1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    move-result p1

    .line 46
    if-nez p1, :cond_3

    .line 47
    .line 48
    invoke-virtual {p0}, Lhtt;->W()Z

    .line 49
    .line 50
    .line 51
    move-result p1

    .line 52
    invoke-virtual {p0}, Lhtt;->z()I

    .line 53
    .line 54
    .line 55
    move-result v1

    .line 56
    if-nez p1, :cond_1

    .line 57
    .line 58
    iget-boolean p0, p0, Lhtt;->j:Z

    .line 59
    .line 60
    if-eqz p0, :cond_1

    .line 61
    .line 62
    if-ne p2, v1, :cond_2

    .line 63
    .line 64
    :cond_1
    move v2, v3

    .line 65
    :cond_2
    invoke-virtual {v0, v2}, Landroid/view/View;->setClickable(Z)V

    .line 66
    .line 67
    .line 68
    goto :goto_1

    .line 69
    :cond_3
    invoke-virtual {v0, v3}, Landroid/view/View;->setClickable(Z)V

    .line 70
    .line 71
    .line 72
    :goto_1
    return-void
.end method

.method private static ae(Landroid/view/View;Z)V
    .locals 1

    .line 1
    if-eqz p0, :cond_1

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/view/View;->hasOnClickListeners()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Landroid/view/View;->setClickable(Z)V

    .line 10
    .line 11
    .line 12
    :cond_0
    xor-int/lit8 p1, p1, 0x1

    .line 13
    .line 14
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    const v0, 0x7f0b0699

    .line 19
    .line 20
    .line 21
    invoke-virtual {p0, v0, p1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    :cond_1
    return-void
.end method

.method private final af(Landroid/view/View;ZZ)V
    .locals 2

    .line 1
    instance-of v0, p1, Lcom/google/android/material/button/MaterialButton;

    .line 2
    .line 3
    if-eqz v0, :cond_7

    .line 4
    .line 5
    check-cast p1, Lcom/google/android/material/button/MaterialButton;

    .line 6
    .line 7
    if-eqz p2, :cond_0

    .line 8
    .line 9
    iget v0, p0, Lhtt;->G:I

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iget v0, p0, Lhtt;->H:I

    .line 13
    .line 14
    :goto_0
    invoke-virtual {p1, v0}, Lcom/google/android/material/button/MaterialButton;->m(I)V

    .line 15
    .line 16
    .line 17
    if-nez p3, :cond_2

    .line 18
    .line 19
    invoke-direct {p0, p1}, Lhtt;->Z(Lcom/google/android/material/button/MaterialButton;)V

    .line 20
    .line 21
    .line 22
    const/4 v0, -0x2

    .line 23
    invoke-static {p1, v0}, Lhtt;->O(Landroid/view/View;I)V

    .line 24
    .line 25
    .line 26
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 27
    .line 28
    const/16 v1, 0x21

    .line 29
    .line 30
    if-lt v0, v1, :cond_1

    .line 31
    .line 32
    invoke-virtual {p1}, Lcom/google/android/material/button/MaterialButton;->getForeground()Landroid/graphics/drawable/Drawable;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    instance-of v1, v0, Lowa;

    .line 37
    .line 38
    if-eqz v1, :cond_1

    .line 39
    .line 40
    check-cast v0, Lowa;

    .line 41
    .line 42
    invoke-virtual {v0}, Lowa;->b()V

    .line 43
    .line 44
    .line 45
    :cond_1
    const/4 v0, 0x0

    .line 46
    invoke-virtual {p1, v0}, Lcom/google/android/material/button/MaterialButton;->setForeground(Landroid/graphics/drawable/Drawable;)V

    .line 47
    .line 48
    .line 49
    :cond_2
    iget-boolean v0, p0, Lhtt;->U:Z

    .line 50
    .line 51
    if-eqz v0, :cond_7

    .line 52
    .line 53
    if-eqz p2, :cond_3

    .line 54
    .line 55
    if-nez p3, :cond_3

    .line 56
    .line 57
    iget v0, p0, Lhtt;->u:I

    .line 58
    .line 59
    goto :goto_1

    .line 60
    :cond_3
    iget v0, p0, Lhtt;->v:I

    .line 61
    .line 62
    :goto_1
    invoke-static {v0}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    invoke-virtual {p1, v0}, Lcom/google/android/material/button/MaterialButton;->z(Landroid/content/res/ColorStateList;)V

    .line 67
    .line 68
    .line 69
    if-eqz p2, :cond_4

    .line 70
    .line 71
    iget v0, p0, Lhtt;->S:I

    .line 72
    .line 73
    goto :goto_2

    .line 74
    :cond_4
    iget v0, p0, Lhtt;->T:I

    .line 75
    .line 76
    :goto_2
    invoke-virtual {p1, v0}, Lcom/google/android/material/button/MaterialButton;->setTextColor(I)V

    .line 77
    .line 78
    .line 79
    if-eqz p2, :cond_5

    .line 80
    .line 81
    iget p0, p0, Lhtt;->S:I

    .line 82
    .line 83
    goto :goto_3

    .line 84
    :cond_5
    iget p0, p0, Lhtt;->T:I

    .line 85
    .line 86
    :goto_3
    invoke-static {p0}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    invoke-virtual {p1, p0}, Lcom/google/android/material/button/MaterialButton;->r(Landroid/content/res/ColorStateList;)V

    .line 91
    .line 92
    .line 93
    const/4 p0, 0x1

    .line 94
    if-eq p0, p3, :cond_6

    .line 95
    .line 96
    const/16 p0, 0xff

    .line 97
    .line 98
    goto :goto_4

    .line 99
    :cond_6
    const/4 p0, 0x0

    .line 100
    :goto_4
    invoke-static {p1, p0}, Lhqx;->b(Lcom/google/android/material/button/MaterialButton;I)V

    .line 101
    .line 102
    .line 103
    :cond_7
    return-void
.end method

.method private final ag()Z
    .locals 3

    .line 1
    sget-object v0, Lhwk;->an:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const/4 v1, 0x0

    .line 14
    if-eqz v0, :cond_2

    .line 15
    .line 16
    iget-boolean v0, p0, Lhtt;->t:Z

    .line 17
    .line 18
    const/4 v2, 0x1

    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    iget-boolean v0, p0, Lhtt;->s:Z

    .line 22
    .line 23
    if-eqz v0, :cond_1

    .line 24
    .line 25
    :cond_0
    iget-boolean v0, p0, Lhtt;->p:Z

    .line 26
    .line 27
    if-nez v0, :cond_1

    .line 28
    .line 29
    invoke-virtual {p0}, Lhtt;->W()Z

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    if-eqz p0, :cond_2

    .line 34
    .line 35
    :cond_1
    move v1, v2

    .line 36
    :cond_2
    return v1
.end method

.method private final ah(Lovu;)Z
    .locals 1

    .line 1
    sget-object v0, Lovu;->a:Lovu;

    .line 2
    .line 3
    if-ne p1, v0, :cond_0

    .line 4
    .line 5
    iget-boolean p0, p0, Lhtt;->J:Z

    .line 6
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


# virtual methods
.method public final A(Lovu;)I
    .locals 0

    .line 1
    iget-object p0, p0, Lhtt;->g:Lwyx;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lwyx;->indexOf(Ljava/lang/Object;)I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final B(Lrco;)Lovu;
    .locals 6

    .line 1
    iget-object v0, p0, Lhtt;->n:Lwyx;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lhtt;->l:Lovu;

    .line 6
    .line 7
    if-nez v0, :cond_5

    .line 8
    .line 9
    :cond_0
    invoke-static {p1}, Lrco;->w(Lrco;)Lxtw;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-static {p1}, Lrco;->v(Lrco;)Lrqj;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    sget-object v1, Lxtw;->r:Lxtw;

    .line 18
    .line 19
    if-eq v0, v1, :cond_4

    .line 20
    .line 21
    sget-object v1, Lxtw;->z:Lxtw;

    .line 22
    .line 23
    if-eq v0, v1, :cond_4

    .line 24
    .line 25
    if-eqz p1, :cond_1

    .line 26
    .line 27
    invoke-virtual {p1}, Lrqj;->b()Z

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    if-nez p1, :cond_4

    .line 32
    .line 33
    :cond_1
    sget-object p1, Lhwk;->I:Lomh;

    .line 34
    .line 35
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    check-cast p1, Ljava/lang/Long;

    .line 40
    .line 41
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 42
    .line 43
    .line 44
    move-result-wide v0

    .line 45
    iget-object p0, p0, Lhtt;->g:Lwyx;

    .line 46
    .line 47
    move-object p1, p0

    .line 48
    check-cast p1, Lxed;

    .line 49
    .line 50
    iget p1, p1, Lxed;->d:I

    .line 51
    .line 52
    const/4 v2, 0x0

    .line 53
    :goto_0
    if-ge v2, p1, :cond_3

    .line 54
    .line 55
    invoke-interface {p0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v3

    .line 59
    check-cast v3, Lovu;

    .line 60
    .line 61
    iget v4, v3, Lovu;->p:I

    .line 62
    .line 63
    int-to-long v4, v4

    .line 64
    add-int/lit8 v2, v2, 0x1

    .line 65
    .line 66
    cmp-long v4, v4, v0

    .line 67
    .line 68
    if-nez v4, :cond_2

    .line 69
    .line 70
    move-object v0, v3

    .line 71
    goto :goto_1

    .line 72
    :cond_2
    goto :goto_0

    .line 73
    :cond_3
    sget-object v0, Lovu;->e:Lovu;

    .line 74
    .line 75
    goto :goto_1

    .line 76
    :cond_4
    sget-object v0, Lovu;->e:Lovu;

    .line 77
    .line 78
    :cond_5
    :goto_1
    return-object v0
.end method

.method public final C(Lwyx;)Lwyx;
    .locals 2

    .line 1
    new-instance v0, Lwys;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 5
    .line 6
    .line 7
    iget-boolean p0, p0, Lhtt;->E:Z

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    sget-object p0, Lovu;->a:Lovu;

    .line 12
    .line 13
    invoke-virtual {v0, p0}, Lwys;->h(Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    :cond_0
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    if-eqz p0, :cond_1

    .line 21
    .line 22
    const/4 p0, 0x3

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    invoke-virtual {p1}, Lwyx;->size()I

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    :goto_0
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 29
    .line 30
    .line 31
    move-result p1

    .line 32
    if-eqz p1, :cond_2

    .line 33
    .line 34
    sget-object p1, Lovu;->m:Lovu;

    .line 35
    .line 36
    goto :goto_1

    .line 37
    :cond_2
    sget-object p1, Lovu;->b:Lovu;

    .line 38
    .line 39
    :goto_1
    invoke-static {p0, p1}, Ljava/util/Collections;->nCopies(ILjava/lang/Object;)Ljava/util/List;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    invoke-virtual {v0, p0}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    return-object p0
.end method

.method public final D(Landroid/view/View;Z)V
    .locals 2

    .line 1
    iget-object v0, p0, Lhtt;->k:Landroid/view/View$OnLayoutChangeListener;

    .line 2
    .line 3
    invoke-virtual {p1, v0}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    if-nez p2, :cond_0

    .line 8
    .line 9
    invoke-virtual {p1, v1}, Landroid/view/View;->setSelected(Z)V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    invoke-virtual {p1, v0}, Landroid/view/View;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0, p1, v1}, Lhtt;->S(Landroid/view/View;Z)V

    .line 17
    .line 18
    .line 19
    :goto_0
    return-void
.end method

.method public final E(Landroid/support/v7/widget/RecyclerView;I)V
    .locals 6

    .line 1
    iget-object v0, p1, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 2
    .line 3
    instance-of v1, v0, Landroid/support/v7/widget/LinearLayoutManager;

    .line 4
    .line 5
    if-eqz v1, :cond_2

    .line 6
    .line 7
    move-object v3, v0

    .line 8
    check-cast v3, Landroid/support/v7/widget/LinearLayoutManager;

    .line 9
    .line 10
    invoke-virtual {p0, p1, p2}, Lhtt;->U(Landroid/support/v7/widget/RecyclerView;I)Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_2

    .line 15
    .line 16
    invoke-virtual {v3}, Landroid/support/v7/widget/LinearLayoutManager;->O()I

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-lt p2, v0, :cond_0

    .line 21
    .line 22
    invoke-virtual {v3}, Landroid/support/v7/widget/LinearLayoutManager;->Q()I

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-le p2, v0, :cond_2

    .line 27
    .line 28
    :cond_0
    invoke-virtual {v3, p2}, Lkd;->Z(I)Landroid/view/View;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    if-eqz v0, :cond_1

    .line 33
    .line 34
    invoke-static {p1, v3, v0}, Lhtt;->L(Landroid/support/v7/widget/RecyclerView;Landroid/support/v7/widget/LinearLayoutManager;Landroid/view/View;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_1
    invoke-virtual {v3, p2}, Lkd;->aj(I)V

    .line 39
    .line 40
    .line 41
    new-instance v0, Ldt;

    .line 42
    .line 43
    const/4 v5, 0x3

    .line 44
    move-object v1, p0

    .line 45
    move-object v2, p1

    .line 46
    move v4, p2

    .line 47
    invoke-direct/range {v0 .. v5}, Ldt;-><init>(Lhtt;Landroid/support/v7/widget/RecyclerView;Landroid/support/v7/widget/LinearLayoutManager;II)V

    .line 48
    .line 49
    .line 50
    invoke-static {v2, v0}, Lhtt;->aa(Landroid/view/View;Ljava/lang/Runnable;)V

    .line 51
    .line 52
    .line 53
    :cond_2
    :goto_0
    return-void
.end method

.method public final F()V
    .locals 9

    .line 1
    iget-boolean v0, p0, Lhtt;->p:Z

    .line 2
    .line 3
    if-eqz v0, :cond_9

    .line 4
    .line 5
    iget-boolean v0, p0, Lhtt;->q:Z

    .line 6
    .line 7
    if-eqz v0, :cond_9

    .line 8
    .line 9
    invoke-virtual {p0}, Lhtt;->W()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_9

    .line 14
    .line 15
    const/4 v0, 0x0

    .line 16
    iput-boolean v0, p0, Lhtt;->p:Z

    .line 17
    .line 18
    iget-object v1, p0, Lhtt;->f:Landroid/support/v7/widget/RecyclerView;

    .line 19
    .line 20
    iget-object v2, v1, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 21
    .line 22
    instance-of v3, v2, Landroid/support/v7/widget/LinearLayoutManager;

    .line 23
    .line 24
    if-eqz v3, :cond_9

    .line 25
    .line 26
    check-cast v2, Landroid/support/v7/widget/LinearLayoutManager;

    .line 27
    .line 28
    invoke-virtual {v2}, Landroid/support/v7/widget/LinearLayoutManager;->P()I

    .line 29
    .line 30
    .line 31
    move-result v3

    .line 32
    invoke-virtual {v2}, Landroid/support/v7/widget/LinearLayoutManager;->R()I

    .line 33
    .line 34
    .line 35
    move-result v2

    .line 36
    :goto_0
    if-gt v3, v2, :cond_8

    .line 37
    .line 38
    invoke-virtual {v1, v3}, Landroid/support/v7/widget/RecyclerView;->im(I)Lku;

    .line 39
    .line 40
    .line 41
    move-result-object v4

    .line 42
    instance-of v5, v4, Lhts;

    .line 43
    .line 44
    if-eqz v5, :cond_7

    .line 45
    .line 46
    check-cast v4, Lhts;

    .line 47
    .line 48
    iget-object v5, p0, Lhtt;->h:Ljava/util/Set;

    .line 49
    .line 50
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 51
    .line 52
    .line 53
    move-result-object v6

    .line 54
    invoke-interface {v5, v6}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    iget-object v5, v4, Lhts;->t:Lhqx;

    .line 58
    .line 59
    sget v6, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 60
    .line 61
    const/16 v7, 0x21

    .line 62
    .line 63
    const/4 v8, 0x0

    .line 64
    if-lt v6, v7, :cond_2

    .line 65
    .line 66
    iget-object v6, v5, Lhqx;->c:Landroid/view/View;

    .line 67
    .line 68
    invoke-virtual {v6}, Landroid/view/View;->getForeground()Landroid/graphics/drawable/Drawable;

    .line 69
    .line 70
    .line 71
    move-result-object v6

    .line 72
    instance-of v7, v6, Lowa;

    .line 73
    .line 74
    if-eqz v7, :cond_0

    .line 75
    .line 76
    check-cast v6, Lowa;

    .line 77
    .line 78
    invoke-virtual {v6}, Lowa;->b()V

    .line 79
    .line 80
    .line 81
    :cond_0
    iget-object v6, v5, Lhqx;->a:Lowa;

    .line 82
    .line 83
    if-eqz v6, :cond_1

    .line 84
    .line 85
    invoke-virtual {v6}, Lowa;->b()V

    .line 86
    .line 87
    .line 88
    :cond_1
    iget-object v6, v5, Lhqx;->b:Lowb;

    .line 89
    .line 90
    if-eqz v6, :cond_2

    .line 91
    .line 92
    iput-object v8, v6, Lowb;->j:Lacxh;

    .line 93
    .line 94
    :cond_2
    iget-object v6, v5, Lhqx;->f:Landroid/view/View$OnAttachStateChangeListener;

    .line 95
    .line 96
    if-eqz v6, :cond_3

    .line 97
    .line 98
    iget-object v7, v5, Lhqx;->c:Landroid/view/View;

    .line 99
    .line 100
    invoke-virtual {v7, v6}, Landroid/view/View;->removeOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 101
    .line 102
    .line 103
    iput-object v8, v5, Lhqx;->f:Landroid/view/View$OnAttachStateChangeListener;

    .line 104
    .line 105
    :cond_3
    iget-object v6, v5, Lhqx;->c:Landroid/view/View;

    .line 106
    .line 107
    invoke-virtual {v6, v8}, Landroid/view/View;->setForeground(Landroid/graphics/drawable/Drawable;)V

    .line 108
    .line 109
    .line 110
    iget-boolean v7, v5, Lhqx;->d:Z

    .line 111
    .line 112
    if-eqz v7, :cond_4

    .line 113
    .line 114
    invoke-virtual {v6}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 115
    .line 116
    .line 117
    move-result-object v6

    .line 118
    instance-of v7, v6, Landroid/view/View;

    .line 119
    .line 120
    if-eqz v7, :cond_4

    .line 121
    .line 122
    check-cast v6, Landroid/view/View;

    .line 123
    .line 124
    invoke-virtual {v6, v8}, Landroid/view/View;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 125
    .line 126
    .line 127
    :cond_4
    iput-boolean v0, v5, Lhqx;->d:Z

    .line 128
    .line 129
    iget-boolean v5, p0, Lhtt;->U:Z

    .line 130
    .line 131
    if-eqz v5, :cond_5

    .line 132
    .line 133
    iget-object v5, v4, Lhts;->s:Lcom/google/android/material/button/MaterialButton;

    .line 134
    .line 135
    iget v6, p0, Lhtt;->v:I

    .line 136
    .line 137
    invoke-static {v6}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    .line 138
    .line 139
    .line 140
    move-result-object v6

    .line 141
    invoke-virtual {v5, v6}, Lcom/google/android/material/button/MaterialButton;->z(Landroid/content/res/ColorStateList;)V

    .line 142
    .line 143
    .line 144
    :cond_5
    iget-object v4, v4, Lhts;->s:Lcom/google/android/material/button/MaterialButton;

    .line 145
    .line 146
    invoke-virtual {p0}, Lhtt;->z()I

    .line 147
    .line 148
    .line 149
    move-result v5

    .line 150
    if-ne v3, v5, :cond_6

    .line 151
    .line 152
    const/4 v5, 0x1

    .line 153
    goto :goto_1

    .line 154
    :cond_6
    move v5, v0

    .line 155
    :goto_1
    const-wide/16 v6, 0x0

    .line 156
    .line 157
    invoke-direct {p0, v4, v5, v6, v7}, Lhtt;->ab(Lcom/google/android/material/button/MaterialButton;ZJ)V

    .line 158
    .line 159
    .line 160
    :cond_7
    add-int/lit8 v3, v3, 0x1

    .line 161
    .line 162
    goto :goto_0

    .line 163
    :cond_8
    invoke-virtual {p0, v2}, Lhtt;->R(I)V

    .line 164
    .line 165
    .line 166
    iget-object v0, p0, Lhtt;->i:Ljava/util/Map;

    .line 167
    .line 168
    invoke-interface {v0}, Ljava/util/Map;->isEmpty()Z

    .line 169
    .line 170
    .line 171
    move-result v0

    .line 172
    if-eqz v0, :cond_9

    .line 173
    .line 174
    invoke-virtual {p0, v1}, Lhtt;->K(Landroid/support/v7/widget/RecyclerView;)V

    .line 175
    .line 176
    .line 177
    :cond_9
    return-void
.end method

.method public final G(Landroid/support/v7/widget/RecyclerView;I)V
    .locals 6

    .line 1
    iget-object v0, p1, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 2
    .line 3
    check-cast v0, Landroid/support/v7/widget/LinearLayoutManager;

    .line 4
    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    if-ltz p2, :cond_3

    .line 8
    .line 9
    invoke-virtual {p0}, Lhtt;->gJ()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-ge p2, v1, :cond_3

    .line 14
    .line 15
    iget-object v1, p0, Lhtt;->C:Landroid/content/Context;

    .line 16
    .line 17
    iget-boolean v2, p0, Lhtt;->D:Z

    .line 18
    .line 19
    invoke-static {v2}, Lhwk;->a(Z)Z

    .line 20
    .line 21
    .line 22
    move-result v3

    .line 23
    if-eqz v3, :cond_1

    .line 24
    .line 25
    iget-boolean v0, p0, Lhtt;->t:Z

    .line 26
    .line 27
    if-eqz v0, :cond_0

    .line 28
    .line 29
    iget-boolean v0, p0, Lhtt;->s:Z

    .line 30
    .line 31
    if-eqz v0, :cond_3

    .line 32
    .line 33
    :cond_0
    iget-boolean v0, p0, Lhtt;->p:Z

    .line 34
    .line 35
    if-nez v0, :cond_3

    .line 36
    .line 37
    iget-boolean v0, p0, Lhtt;->x:Z

    .line 38
    .line 39
    if-nez v0, :cond_3

    .line 40
    .line 41
    iget-object v0, p0, Lhtt;->i:Ljava/util/Map;

    .line 42
    .line 43
    invoke-interface {v0}, Ljava/util/Map;->isEmpty()Z

    .line 44
    .line 45
    .line 46
    move-result v0

    .line 47
    if-eqz v0, :cond_3

    .line 48
    .line 49
    new-instance v0, Lmp;

    .line 50
    .line 51
    const/16 v4, 0xc

    .line 52
    .line 53
    const/4 v5, 0x0

    .line 54
    move-object v1, p0

    .line 55
    move-object v2, p1

    .line 56
    move v3, p2

    .line 57
    invoke-direct/range {v0 .. v5}, Lmp;-><init>(Ljava/lang/Object;Ljava/lang/Object;II[B)V

    .line 58
    .line 59
    .line 60
    invoke-static {v2, v0}, Lhtt;->aa(Landroid/view/View;Ljava/lang/Runnable;)V

    .line 61
    .line 62
    .line 63
    goto :goto_1

    .line 64
    :cond_1
    move v3, p2

    .line 65
    if-nez v3, :cond_2

    .line 66
    .line 67
    if-eqz v2, :cond_2

    .line 68
    .line 69
    const p0, 0x7f040350

    .line 70
    .line 71
    .line 72
    goto :goto_0

    .line 73
    :cond_2
    const p0, 0x7f04034f

    .line 74
    .line 75
    .line 76
    :goto_0
    const/4 p1, 0x0

    .line 77
    invoke-static {v1, p0, p1}, Lslw;->g(Landroid/content/Context;II)I

    .line 78
    .line 79
    .line 80
    move-result p0

    .line 81
    neg-int p0, p0

    .line 82
    invoke-virtual {v0, v3, p0}, Landroid/support/v7/widget/LinearLayoutManager;->ak(II)V

    .line 83
    .line 84
    .line 85
    :cond_3
    :goto_1
    return-void
.end method

.method public final H(Lhts;I)V
    .locals 12

    .line 1
    iget-object v0, p0, Lhtt;->g:Lwyx;

    .line 2
    .line 3
    invoke-virtual {v0, p2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lovu;

    .line 8
    .line 9
    invoke-virtual {p0}, Lhtt;->z()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    const/4 v2, 0x1

    .line 14
    const/4 v3, 0x0

    .line 15
    if-ne p2, v1, :cond_0

    .line 16
    .line 17
    move v1, v2

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    move v1, v3

    .line 20
    :goto_0
    if-eqz v1, :cond_1

    .line 21
    .line 22
    invoke-virtual {p0, p2, p1, v3, v3}, Lhtt;->M(ILhts;ZZ)V

    .line 23
    .line 24
    .line 25
    :cond_1
    invoke-virtual {p0}, Lhtt;->y()I

    .line 26
    .line 27
    .line 28
    move-result v4

    .line 29
    sub-int v4, p2, v4

    .line 30
    .line 31
    iget-object v5, p0, Lhtt;->n:Lwyx;

    .line 32
    .line 33
    if-eqz v5, :cond_2

    .line 34
    .line 35
    sget-object v5, Lovu;->a:Lovu;

    .line 36
    .line 37
    if-eq v0, v5, :cond_2

    .line 38
    .line 39
    if-ltz v4, :cond_2

    .line 40
    .line 41
    iget-object v5, p0, Lhtt;->n:Lwyx;

    .line 42
    .line 43
    invoke-virtual {v5}, Lwyx;->size()I

    .line 44
    .line 45
    .line 46
    move-result v5

    .line 47
    if-ge v4, v5, :cond_2

    .line 48
    .line 49
    iget-object v5, p1, Lhts;->s:Lcom/google/android/material/button/MaterialButton;

    .line 50
    .line 51
    iget-object v6, p0, Lhtt;->n:Lwyx;

    .line 52
    .line 53
    invoke-virtual {v6, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v4

    .line 57
    check-cast v4, Lovd;

    .line 58
    .line 59
    iget-object v4, v4, Lovd;->a:Ljava/lang/String;

    .line 60
    .line 61
    invoke-virtual {v5, v4}, Lcom/google/android/material/button/MaterialButton;->setText(Ljava/lang/CharSequence;)V

    .line 62
    .line 63
    .line 64
    goto :goto_1

    .line 65
    :cond_2
    invoke-virtual {p0}, Lhtt;->W()Z

    .line 66
    .line 67
    .line 68
    move-result v4

    .line 69
    if-eqz v4, :cond_3

    .line 70
    .line 71
    iget-object v4, p1, Lhts;->s:Lcom/google/android/material/button/MaterialButton;

    .line 72
    .line 73
    const-string v5, ""

    .line 74
    .line 75
    invoke-virtual {v4, v5}, Lcom/google/android/material/button/MaterialButton;->setText(Ljava/lang/CharSequence;)V

    .line 76
    .line 77
    .line 78
    goto :goto_1

    .line 79
    :cond_3
    iget-object v4, p1, Lhts;->s:Lcom/google/android/material/button/MaterialButton;

    .line 80
    .line 81
    iget v5, v0, Lovu;->n:I

    .line 82
    .line 83
    invoke-virtual {v4, v5}, Lcom/google/android/material/button/MaterialButton;->setText(I)V

    .line 84
    .line 85
    .line 86
    :goto_1
    iget-object v4, p1, Lhts;->s:Lcom/google/android/material/button/MaterialButton;

    .line 87
    .line 88
    invoke-virtual {p0}, Lhtt;->W()Z

    .line 89
    .line 90
    .line 91
    move-result v5

    .line 92
    if-eqz v5, :cond_4

    .line 93
    .line 94
    move v5, v3

    .line 95
    goto :goto_2

    .line 96
    :cond_4
    iget v5, v0, Lovu;->o:I

    .line 97
    .line 98
    :goto_2
    invoke-virtual {v4, v5}, Lcom/google/android/material/button/MaterialButton;->p(I)V

    .line 99
    .line 100
    .line 101
    iget-object v5, p1, Lhts;->a:Landroid/view/View;

    .line 102
    .line 103
    invoke-virtual {v5, v1}, Landroid/view/View;->setActivated(Z)V

    .line 104
    .line 105
    .line 106
    iget-boolean v6, p0, Lhtt;->U:Z

    .line 107
    .line 108
    if-nez v6, :cond_9

    .line 109
    .line 110
    iget-object v6, p0, Lhtt;->C:Landroid/content/Context;

    .line 111
    .line 112
    const v7, 0x7f0404cb

    .line 113
    .line 114
    .line 115
    invoke-static {v6, v7, v3}, Lrrl;->a(Landroid/content/Context;II)I

    .line 116
    .line 117
    .line 118
    move-result v7

    .line 119
    const v8, 0x7f0404e5

    .line 120
    .line 121
    .line 122
    invoke-static {v6, v8, v3}, Lrrl;->a(Landroid/content/Context;II)I

    .line 123
    .line 124
    .line 125
    move-result v8

    .line 126
    const v9, 0x7f0404ab

    .line 127
    .line 128
    .line 129
    invoke-static {v6, v9, v3}, Lrrl;->a(Landroid/content/Context;II)I

    .line 130
    .line 131
    .line 132
    move-result v9

    .line 133
    const v10, 0x7f0404b9

    .line 134
    .line 135
    .line 136
    invoke-static {v6, v10, v3}, Lrrl;->a(Landroid/content/Context;II)I

    .line 137
    .line 138
    .line 139
    move-result v6

    .line 140
    invoke-virtual {v4}, Lcom/google/android/material/button/MaterialButton;->g()Landroid/content/res/ColorStateList;

    .line 141
    .line 142
    .line 143
    move-result-object v10

    .line 144
    invoke-virtual {v4}, Lcom/google/android/material/button/MaterialButton;->getTextColors()Landroid/content/res/ColorStateList;

    .line 145
    .line 146
    .line 147
    move-result-object v11

    .line 148
    if-eqz v10, :cond_5

    .line 149
    .line 150
    invoke-virtual {v10}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 151
    .line 152
    .line 153
    move-result v8

    .line 154
    :cond_5
    iput v8, p0, Lhtt;->v:I

    .line 155
    .line 156
    if-eqz v11, :cond_6

    .line 157
    .line 158
    invoke-virtual {v11}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 159
    .line 160
    .line 161
    move-result v6

    .line 162
    :cond_6
    iput v6, p0, Lhtt;->T:I

    .line 163
    .line 164
    const v6, 0x10102fe

    .line 165
    .line 166
    .line 167
    if-eqz v10, :cond_7

    .line 168
    .line 169
    filled-new-array {v6}, [I

    .line 170
    .line 171
    .line 172
    move-result-object v8

    .line 173
    invoke-virtual {v10, v8, v7}, Landroid/content/res/ColorStateList;->getColorForState([II)I

    .line 174
    .line 175
    .line 176
    move-result v7

    .line 177
    :cond_7
    iput v7, p0, Lhtt;->u:I

    .line 178
    .line 179
    if-eqz v11, :cond_8

    .line 180
    .line 181
    filled-new-array {v6}, [I

    .line 182
    .line 183
    .line 184
    move-result-object v6

    .line 185
    invoke-virtual {v11, v6, v9}, Landroid/content/res/ColorStateList;->getColorForState([II)I

    .line 186
    .line 187
    .line 188
    move-result v9

    .line 189
    :cond_8
    iput v9, p0, Lhtt;->S:I

    .line 190
    .line 191
    iput-boolean v2, p0, Lhtt;->U:Z

    .line 192
    .line 193
    :cond_9
    invoke-direct {p0}, Lhtt;->ag()Z

    .line 194
    .line 195
    .line 196
    move-result v6

    .line 197
    invoke-direct {p0, v4, v1, v6}, Lhtt;->af(Landroid/view/View;ZZ)V

    .line 198
    .line 199
    .line 200
    if-eqz v6, :cond_a

    .line 201
    .line 202
    iget-object v7, p1, Lhts;->t:Lhqx;

    .line 203
    .line 204
    iget-boolean v7, v7, Lhqx;->d:Z

    .line 205
    .line 206
    if-eqz v7, :cond_a

    .line 207
    .line 208
    invoke-static {v3}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    .line 209
    .line 210
    .line 211
    move-result-object v7

    .line 212
    invoke-virtual {v4, v7}, Lcom/google/android/material/button/MaterialButton;->z(Landroid/content/res/ColorStateList;)V

    .line 213
    .line 214
    .line 215
    :cond_a
    iget-object v7, p1, Lhts;->t:Lhqx;

    .line 216
    .line 217
    invoke-virtual {v4}, Lcom/google/android/material/button/MaterialButton;->c()I

    .line 218
    .line 219
    .line 220
    move-result v8

    .line 221
    int-to-float v8, v8

    .line 222
    iput v8, v7, Lhqx;->e:F

    .line 223
    .line 224
    new-instance v8, Lgpg;

    .line 225
    .line 226
    const/4 v9, 0x2

    .line 227
    invoke-direct {v8, p0, p2, p1, v9}, Lgpg;-><init>(Ljava/lang/Object;ILjava/lang/Object;I)V

    .line 228
    .line 229
    .line 230
    invoke-virtual {v5, v8}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 231
    .line 232
    .line 233
    invoke-direct {p0, p1, p2}, Lhtt;->ad(Lhts;I)V

    .line 234
    .line 235
    .line 236
    new-instance v8, Lhmm;

    .line 237
    .line 238
    const/16 v9, 0x11

    .line 239
    .line 240
    const/4 v10, 0x0

    .line 241
    invoke-direct {v8, p0, p1, v9, v10}, Lhmm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 242
    .line 243
    .line 244
    invoke-virtual {v5, v8}, Landroid/view/View;->post(Ljava/lang/Runnable;)Z

    .line 245
    .line 246
    .line 247
    invoke-virtual {p1}, Lku;->b()I

    .line 248
    .line 249
    .line 250
    move-result p1

    .line 251
    invoke-virtual {v5}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 252
    .line 253
    .line 254
    move-result-object v8

    .line 255
    const v9, 0x7f04034f

    .line 256
    .line 257
    .line 258
    invoke-static {v8, v9, v3}, Lslw;->g(Landroid/content/Context;II)I

    .line 259
    .line 260
    .line 261
    move-result v8

    .line 262
    iget-boolean v9, p0, Lhtt;->D:Z

    .line 263
    .line 264
    if-eqz v9, :cond_b

    .line 265
    .line 266
    invoke-virtual {v5}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 267
    .line 268
    .line 269
    move-result-object v9

    .line 270
    const v10, 0x7f040350

    .line 271
    .line 272
    .line 273
    invoke-static {v9, v10, v3}, Lslw;->g(Landroid/content/Context;II)I

    .line 274
    .line 275
    .line 276
    move-result v9

    .line 277
    goto :goto_3

    .line 278
    :cond_b
    invoke-virtual {v5}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 279
    .line 280
    .line 281
    move-result-object v9

    .line 282
    const v10, 0x7f040357

    .line 283
    .line 284
    .line 285
    invoke-static {v9, v10, v3}, Lslw;->g(Landroid/content/Context;II)I

    .line 286
    .line 287
    .line 288
    move-result v9

    .line 289
    :goto_3
    invoke-static {v5, p1, v8, v9}, Lhpo;->f(Landroid/view/View;III)V

    .line 290
    .line 291
    .line 292
    invoke-virtual {p0}, Lhtt;->gJ()I

    .line 293
    .line 294
    .line 295
    move-result v8

    .line 296
    invoke-static {v5, p1, v8, v9}, Lhpo;->e(Landroid/view/View;III)V

    .line 297
    .line 298
    .line 299
    invoke-virtual {v4}, Lcom/google/android/material/button/MaterialButton;->getText()Ljava/lang/CharSequence;

    .line 300
    .line 301
    .line 302
    move-result-object p1

    .line 303
    invoke-static {v5, p1}, Ltrw;->x(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 304
    .line 305
    .line 306
    invoke-direct {p0, v0}, Lhtt;->ah(Lovu;)Z

    .line 307
    .line 308
    .line 309
    move-result p1

    .line 310
    xor-int/2addr p1, v2

    .line 311
    invoke-direct {p0, v5, v1, p1}, Lhtt;->ac(Landroid/view/View;ZZ)V

    .line 312
    .line 313
    .line 314
    invoke-direct {p0, v0}, Lhtt;->ah(Lovu;)Z

    .line 315
    .line 316
    .line 317
    move-result p1

    .line 318
    const/high16 v0, 0x3f800000    # 1.0f

    .line 319
    .line 320
    if-eq v2, p1, :cond_c

    .line 321
    .line 322
    move p1, v0

    .line 323
    goto :goto_4

    .line 324
    :cond_c
    const/high16 p1, 0x3f000000    # 0.5f

    .line 325
    .line 326
    :goto_4
    sget-object v8, Lhwk;->an:Lomh;

    .line 327
    .line 328
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 329
    .line 330
    .line 331
    move-result-object v8

    .line 332
    check-cast v8, Ljava/lang/Boolean;

    .line 333
    .line 334
    invoke-virtual {v8}, Ljava/lang/Boolean;->booleanValue()Z

    .line 335
    .line 336
    .line 337
    move-result v8

    .line 338
    if-nez v8, :cond_10

    .line 339
    .line 340
    iget-boolean v3, p0, Lhtt;->t:Z

    .line 341
    .line 342
    if-eqz v3, :cond_e

    .line 343
    .line 344
    iget-boolean v3, p0, Lhtt;->s:Z

    .line 345
    .line 346
    if-nez v3, :cond_e

    .line 347
    .line 348
    const/4 p1, 0x0

    .line 349
    invoke-virtual {v5, p1}, Landroid/view/View;->setAlpha(F)V

    .line 350
    .line 351
    .line 352
    iget-object v0, p0, Lhtt;->d:Landroid/view/View;

    .line 353
    .line 354
    if-eqz v0, :cond_d

    .line 355
    .line 356
    if-ne p2, v2, :cond_d

    .line 357
    .line 358
    invoke-virtual {v0, p1}, Landroid/view/View;->setAlpha(F)V

    .line 359
    .line 360
    .line 361
    move p2, v2

    .line 362
    :cond_d
    iget-object v0, p0, Lhtt;->e:Landroid/view/View;

    .line 363
    .line 364
    if-eqz v0, :cond_13

    .line 365
    .line 366
    if-ne p2, v2, :cond_13

    .line 367
    .line 368
    invoke-virtual {v0, p1}, Landroid/view/View;->setAlpha(F)V

    .line 369
    .line 370
    .line 371
    goto :goto_5

    .line 372
    :cond_e
    invoke-virtual {v5, p1}, Landroid/view/View;->setAlpha(F)V

    .line 373
    .line 374
    .line 375
    iget-object p1, p0, Lhtt;->d:Landroid/view/View;

    .line 376
    .line 377
    if-eqz p1, :cond_f

    .line 378
    .line 379
    if-ne p2, v2, :cond_f

    .line 380
    .line 381
    invoke-virtual {p1, v0}, Landroid/view/View;->setAlpha(F)V

    .line 382
    .line 383
    .line 384
    move p2, v2

    .line 385
    :cond_f
    iget-object p1, p0, Lhtt;->e:Landroid/view/View;

    .line 386
    .line 387
    if-eqz p1, :cond_13

    .line 388
    .line 389
    if-ne p2, v2, :cond_13

    .line 390
    .line 391
    invoke-virtual {p1, v0}, Landroid/view/View;->setAlpha(F)V

    .line 392
    .line 393
    .line 394
    goto :goto_5

    .line 395
    :cond_10
    invoke-virtual {v5, p1}, Landroid/view/View;->setAlpha(F)V

    .line 396
    .line 397
    .line 398
    iget-object p1, p0, Lhtt;->C:Landroid/content/Context;

    .line 399
    .line 400
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 401
    .line 402
    .line 403
    move-result-object p1

    .line 404
    invoke-virtual {p1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 405
    .line 406
    .line 407
    move-result-object p1

    .line 408
    iget p1, p1, Landroid/util/DisplayMetrics;->density:F

    .line 409
    .line 410
    if-eqz v6, :cond_11

    .line 411
    .line 412
    iput-boolean v2, p0, Lhtt;->V:Z

    .line 413
    .line 414
    const/high16 v0, 0x42d80000    # 108.0f

    .line 415
    .line 416
    mul-float/2addr p1, v0

    .line 417
    float-to-int p1, p1

    .line 418
    invoke-static {v4, p1}, Lhtt;->O(Landroid/view/View;I)V

    .line 419
    .line 420
    .line 421
    invoke-static {v4, v3}, Lhqx;->b(Lcom/google/android/material/button/MaterialButton;I)V

    .line 422
    .line 423
    .line 424
    iget-boolean p1, p0, Lhtt;->p:Z

    .line 425
    .line 426
    if-eqz p1, :cond_13

    .line 427
    .line 428
    iget-boolean p1, p0, Lhtt;->q:Z

    .line 429
    .line 430
    if-nez p1, :cond_13

    .line 431
    .line 432
    invoke-virtual {p0}, Lhtt;->W()Z

    .line 433
    .line 434
    .line 435
    move-result p1

    .line 436
    if-eqz p1, :cond_13

    .line 437
    .line 438
    iget-boolean p1, v7, Lhqx;->d:Z

    .line 439
    .line 440
    if-nez p1, :cond_13

    .line 441
    .line 442
    iget-object p1, p0, Lhtt;->h:Ljava/util/Set;

    .line 443
    .line 444
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 445
    .line 446
    .line 447
    move-result-object p2

    .line 448
    invoke-interface {p1, p2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 449
    .line 450
    .line 451
    move-result p1

    .line 452
    if-eqz p1, :cond_13

    .line 453
    .line 454
    invoke-virtual {v7, v2}, Lhqx;->a(Z)V

    .line 455
    .line 456
    .line 457
    goto :goto_5

    .line 458
    :cond_11
    invoke-direct {p0}, Lhtt;->ag()Z

    .line 459
    .line 460
    .line 461
    move-result p1

    .line 462
    if-nez p1, :cond_12

    .line 463
    .line 464
    iput-boolean v3, p0, Lhtt;->V:Z

    .line 465
    .line 466
    :cond_12
    const/4 p1, -0x2

    .line 467
    invoke-static {v4, p1}, Lhtt;->O(Landroid/view/View;I)V

    .line 468
    .line 469
    .line 470
    const/16 p1, 0xff

    .line 471
    .line 472
    invoke-static {v4, p1}, Lhqx;->b(Lcom/google/android/material/button/MaterialButton;I)V

    .line 473
    .line 474
    .line 475
    :cond_13
    :goto_5
    invoke-virtual {p0, v5, v1}, Lhtt;->D(Landroid/view/View;Z)V

    .line 476
    .line 477
    .line 478
    return-void
.end method

.method public final I(Landroid/view/View;IZ)V
    .locals 6

    .line 1
    sget-object v0, Lhwk;->an:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    instance-of v0, p1, Lcom/google/android/material/button/MaterialButton;

    .line 16
    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    move-object p2, p1

    .line 20
    check-cast p2, Lcom/google/android/material/button/MaterialButton;

    .line 21
    .line 22
    invoke-virtual {p1}, Landroid/view/View;->getWidth()I

    .line 23
    .line 24
    .line 25
    const-wide/16 v0, 0x5dc

    .line 26
    .line 27
    invoke-direct {p0, p2, p3, v0, v1}, Lhtt;->ab(Lcom/google/android/material/button/MaterialButton;ZJ)V

    .line 28
    .line 29
    .line 30
    goto :goto_2

    .line 31
    :cond_0
    invoke-direct {p0, p2}, Lhtt;->Y(I)F

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    const/4 v1, 0x2

    .line 36
    new-array v1, v1, [F

    .line 37
    .line 38
    const/4 v2, 0x0

    .line 39
    const/4 v3, 0x0

    .line 40
    aput v2, v1, v3

    .line 41
    .line 42
    const/4 v2, 0x1

    .line 43
    aput v0, v1, v2

    .line 44
    .line 45
    const-string v0, "alpha"

    .line 46
    .line 47
    invoke-static {p1, v0, v1}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    const-wide/16 v1, 0x0

    .line 52
    .line 53
    :goto_0
    if-gt v3, p2, :cond_2

    .line 54
    .line 55
    sget-object v4, Lhtt;->B:[I

    .line 56
    .line 57
    const/4 v5, 0x5

    .line 58
    if-lt v3, v5, :cond_1

    .line 59
    .line 60
    const/4 v5, 0x4

    .line 61
    aget v4, v4, v5

    .line 62
    .line 63
    goto :goto_1

    .line 64
    :cond_1
    aget v4, v4, v3

    .line 65
    .line 66
    :goto_1
    int-to-long v4, v4

    .line 67
    add-long/2addr v1, v4

    .line 68
    add-int/lit8 v3, v3, 0x1

    .line 69
    .line 70
    goto :goto_0

    .line 71
    :cond_2
    invoke-virtual {v0, v1, v2}, Landroid/animation/ObjectAnimator;->setStartDelay(J)V

    .line 72
    .line 73
    .line 74
    const-wide/16 v1, 0x12c

    .line 75
    .line 76
    invoke-virtual {v0, v1, v2}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;

    .line 77
    .line 78
    .line 79
    if-ltz p2, :cond_3

    .line 80
    .line 81
    new-instance v1, Lhtp;

    .line 82
    .line 83
    invoke-direct {v1, p0, p3, p1, p2}, Lhtp;-><init>(Lhtt;ZLandroid/view/View;I)V

    .line 84
    .line 85
    .line 86
    invoke-virtual {v0, v1}, Landroid/animation/ObjectAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 87
    .line 88
    .line 89
    :cond_3
    invoke-virtual {v0}, Landroid/animation/ObjectAnimator;->start()V

    .line 90
    .line 91
    .line 92
    :goto_2
    return-void
.end method

.method public final J(Lcom/google/android/material/button/MaterialButton;Z)V
    .locals 4

    .line 1
    invoke-direct {p0, p1}, Lhtt;->Z(Lcom/google/android/material/button/MaterialButton;)V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lbwe;

    .line 5
    .line 6
    iget-object v1, p0, Lhtt;->K:Lbwb;

    .line 7
    .line 8
    invoke-direct {v0, p1, v1}, Lbwe;-><init>(Ljava/lang/Object;Lbwb;)V

    .line 9
    .line 10
    .line 11
    new-instance v1, Lbwf;

    .line 12
    .line 13
    if-eqz p2, :cond_0

    .line 14
    .line 15
    iget v2, p0, Lhtt;->G:I

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    iget v2, p0, Lhtt;->H:I

    .line 19
    .line 20
    :goto_0
    int-to-float v2, v2

    .line 21
    invoke-direct {v1, v2}, Lbwf;-><init>(F)V

    .line 22
    .line 23
    .line 24
    const v2, 0x3f4ccccd    # 0.8f

    .line 25
    .line 26
    .line 27
    invoke-virtual {v1, v2}, Lbwf;->c(F)V

    .line 28
    .line 29
    .line 30
    const/high16 v2, 0x43be0000    # 380.0f

    .line 31
    .line 32
    invoke-virtual {v1, v2}, Lbwf;->e(F)V

    .line 33
    .line 34
    .line 35
    iput-object v1, v0, Lbwe;->t:Lbwf;

    .line 36
    .line 37
    if-eqz p2, :cond_1

    .line 38
    .line 39
    iget v1, p0, Lhtt;->v:I

    .line 40
    .line 41
    iget v2, p0, Lhtt;->u:I

    .line 42
    .line 43
    filled-new-array {v1, v2}, [I

    .line 44
    .line 45
    .line 46
    move-result-object v1

    .line 47
    invoke-static {v1}, Landroid/animation/ValueAnimator;->ofArgb([I)Landroid/animation/ValueAnimator;

    .line 48
    .line 49
    .line 50
    move-result-object v1

    .line 51
    goto :goto_1

    .line 52
    :cond_1
    iget v1, p0, Lhtt;->u:I

    .line 53
    .line 54
    iget v2, p0, Lhtt;->v:I

    .line 55
    .line 56
    filled-new-array {v1, v2}, [I

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    invoke-static {v1}, Landroid/animation/ValueAnimator;->ofArgb([I)Landroid/animation/ValueAnimator;

    .line 61
    .line 62
    .line 63
    move-result-object v1

    .line 64
    :goto_1
    new-instance v2, Lhth;

    .line 65
    .line 66
    const/4 v3, 0x0

    .line 67
    invoke-direct {v2, p1, v3}, Lhth;-><init>(Ljava/lang/Object;I)V

    .line 68
    .line 69
    .line 70
    invoke-virtual {v1, v2}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 71
    .line 72
    .line 73
    if-eqz p2, :cond_2

    .line 74
    .line 75
    iget p2, p0, Lhtt;->T:I

    .line 76
    .line 77
    iget p0, p0, Lhtt;->S:I

    .line 78
    .line 79
    filled-new-array {p2, p0}, [I

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    invoke-static {p0}, Landroid/animation/ValueAnimator;->ofArgb([I)Landroid/animation/ValueAnimator;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    goto :goto_2

    .line 88
    :cond_2
    iget p2, p0, Lhtt;->S:I

    .line 89
    .line 90
    iget p0, p0, Lhtt;->T:I

    .line 91
    .line 92
    filled-new-array {p2, p0}, [I

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    invoke-static {p0}, Landroid/animation/ValueAnimator;->ofArgb([I)Landroid/animation/ValueAnimator;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    :goto_2
    new-instance p2, Lhth;

    .line 101
    .line 102
    const/4 v2, 0x2

    .line 103
    invoke-direct {p2, p1, v2}, Lhth;-><init>(Ljava/lang/Object;I)V

    .line 104
    .line 105
    .line 106
    invoke-virtual {p0, p2}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 107
    .line 108
    .line 109
    new-instance p1, Landroid/animation/AnimatorSet;

    .line 110
    .line 111
    invoke-direct {p1}, Landroid/animation/AnimatorSet;-><init>()V

    .line 112
    .line 113
    .line 114
    new-array p2, v2, [Landroid/animation/Animator;

    .line 115
    .line 116
    aput-object v1, p2, v3

    .line 117
    .line 118
    const/4 v1, 0x1

    .line 119
    aput-object p0, p2, v1

    .line 120
    .line 121
    invoke-virtual {p1, p2}, Landroid/animation/AnimatorSet;->playTogether([Landroid/animation/Animator;)V

    .line 122
    .line 123
    .line 124
    const-wide/16 v1, 0xa6

    .line 125
    .line 126
    invoke-virtual {p1, v1, v2}, Landroid/animation/AnimatorSet;->setDuration(J)Landroid/animation/AnimatorSet;

    .line 127
    .line 128
    .line 129
    invoke-virtual {v0}, Lbvz;->j()V

    .line 130
    .line 131
    .line 132
    invoke-virtual {p1}, Landroid/animation/AnimatorSet;->start()V

    .line 133
    .line 134
    .line 135
    return-void
.end method

.method public final K(Landroid/support/v7/widget/RecyclerView;)V
    .locals 1

    .line 1
    iget-object v0, p1, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 2
    .line 3
    if-ne v0, p0, :cond_0

    .line 4
    .line 5
    iget-boolean v0, p0, Lhtt;->D:Z

    .line 6
    .line 7
    invoke-static {v0}, Lhwk;->a(Z)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0}, Lhtt;->z()I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    invoke-virtual {p0, p1, v0}, Lhtt;->G(Landroid/support/v7/widget/RecyclerView;I)V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method

.method public final M(ILhts;ZZ)V
    .locals 6

    .line 1
    const/4 v0, 0x1

    .line 2
    const/4 v1, 0x0

    .line 3
    if-ltz p1, :cond_8

    .line 4
    .line 5
    iget-object v2, p0, Lhtt;->g:Lwyx;

    .line 6
    .line 7
    check-cast v2, Lxed;

    .line 8
    .line 9
    iget v2, v2, Lxed;->d:I

    .line 10
    .line 11
    if-ge p1, v2, :cond_8

    .line 12
    .line 13
    if-eqz p2, :cond_8

    .line 14
    .line 15
    invoke-virtual {p0}, Lhtt;->W()Z

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    if-nez v2, :cond_8

    .line 20
    .line 21
    invoke-virtual {p0}, Lhtt;->z()I

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    iget-object p2, p2, Lhts;->a:Landroid/view/View;

    .line 26
    .line 27
    if-ne p1, v2, :cond_0

    .line 28
    .line 29
    iget-object v2, p0, Lhtt;->r:Landroid/view/View;

    .line 30
    .line 31
    if-eqz v2, :cond_0

    .line 32
    .line 33
    invoke-virtual {v2, p2}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    if-nez v2, :cond_a

    .line 38
    .line 39
    :cond_0
    iget-object v2, p0, Lhtt;->m:Lovu;

    .line 40
    .line 41
    iget-object v3, p0, Lhtt;->l:Lovu;

    .line 42
    .line 43
    iget v4, p0, Lhtt;->o:I

    .line 44
    .line 45
    iput-object v3, p0, Lhtt;->m:Lovu;

    .line 46
    .line 47
    iget-object v5, p0, Lhtt;->g:Lwyx;

    .line 48
    .line 49
    invoke-virtual {v5, p1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v5

    .line 53
    check-cast v5, Lovu;

    .line 54
    .line 55
    iput-object v5, p0, Lhtt;->l:Lovu;

    .line 56
    .line 57
    iput p1, p0, Lhtt;->o:I

    .line 58
    .line 59
    if-eqz p3, :cond_2

    .line 60
    .line 61
    iget-object p3, p0, Lhtt;->n:Lwyx;

    .line 62
    .line 63
    if-eqz p3, :cond_1

    .line 64
    .line 65
    sget-object p3, Lovu;->a:Lovu;

    .line 66
    .line 67
    if-eq v5, p3, :cond_1

    .line 68
    .line 69
    iget-object p3, p0, Lhtt;->n:Lwyx;

    .line 70
    .line 71
    invoke-virtual {p0}, Lhtt;->y()I

    .line 72
    .line 73
    .line 74
    move-result v2

    .line 75
    sub-int v2, p1, v2

    .line 76
    .line 77
    iget-object v4, p0, Lhtt;->a:Lhtq;

    .line 78
    .line 79
    invoke-virtual {p3, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object p3

    .line 83
    check-cast p3, Lovd;

    .line 84
    .line 85
    invoke-interface {v4, v2, p3}, Lhtq;->e(ILovd;)V

    .line 86
    .line 87
    .line 88
    goto :goto_0

    .line 89
    :cond_1
    iget-object p3, p0, Lhtt;->a:Lhtq;

    .line 90
    .line 91
    iget-object v5, p0, Lhtt;->l:Lovu;

    .line 92
    .line 93
    invoke-interface {p3, v5}, Lhtq;->r(Lovu;)Z

    .line 94
    .line 95
    .line 96
    move-result p3

    .line 97
    if-nez p3, :cond_2

    .line 98
    .line 99
    iput-object v2, p0, Lhtt;->m:Lovu;

    .line 100
    .line 101
    iput-object v3, p0, Lhtt;->l:Lovu;

    .line 102
    .line 103
    iput v4, p0, Lhtt;->o:I

    .line 104
    .line 105
    return-void

    .line 106
    :cond_2
    :goto_0
    iget-object p3, p0, Lhtt;->r:Landroid/view/View;

    .line 107
    .line 108
    if-eqz p3, :cond_3

    .line 109
    .line 110
    invoke-virtual {p3, v1}, Landroid/view/View;->setActivated(Z)V

    .line 111
    .line 112
    .line 113
    invoke-virtual {p0, p3, v1}, Lhtt;->D(Landroid/view/View;Z)V

    .line 114
    .line 115
    .line 116
    iget-boolean v2, p0, Lhtt;->j:Z

    .line 117
    .line 118
    invoke-virtual {p3, v2}, Landroid/view/View;->setClickable(Z)V

    .line 119
    .line 120
    .line 121
    :cond_3
    iput-object p2, p0, Lhtt;->r:Landroid/view/View;

    .line 122
    .line 123
    invoke-virtual {p2, v0}, Landroid/view/View;->setActivated(Z)V

    .line 124
    .line 125
    .line 126
    iget-object v2, p0, Lhtt;->r:Landroid/view/View;

    .line 127
    .line 128
    invoke-virtual {v2, v1}, Landroid/view/View;->setClickable(Z)V

    .line 129
    .line 130
    .line 131
    iget-object v2, p0, Lhtt;->C:Landroid/content/Context;

    .line 132
    .line 133
    iget-boolean v4, p0, Lhtt;->D:Z

    .line 134
    .line 135
    invoke-static {v4}, Lhwk;->a(Z)Z

    .line 136
    .line 137
    .line 138
    move-result v4

    .line 139
    if-eqz v4, :cond_4

    .line 140
    .line 141
    iget-object v4, p0, Lhtt;->f:Landroid/support/v7/widget/RecyclerView;

    .line 142
    .line 143
    iget-object v4, v4, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 144
    .line 145
    if-eqz v4, :cond_4

    .line 146
    .line 147
    if-eqz p4, :cond_4

    .line 148
    .line 149
    new-instance v5, Lhtn;

    .line 150
    .line 151
    invoke-direct {v5, p0, v2}, Lhtn;-><init>(Lhtt;Landroid/content/Context;)V

    .line 152
    .line 153
    .line 154
    iput p1, v5, Lkq;->b:I

    .line 155
    .line 156
    invoke-virtual {v4, v5}, Lkd;->br(Lkq;)V

    .line 157
    .line 158
    .line 159
    :cond_4
    invoke-direct {p0, v3}, Lhtt;->ah(Lovu;)Z

    .line 160
    .line 161
    .line 162
    move-result p1

    .line 163
    xor-int/2addr p1, v0

    .line 164
    invoke-direct {p0, p3, v1, p1}, Lhtt;->ac(Landroid/view/View;ZZ)V

    .line 165
    .line 166
    .line 167
    iget-object p1, p0, Lhtt;->r:Landroid/view/View;

    .line 168
    .line 169
    iget-object v2, p0, Lhtt;->l:Lovu;

    .line 170
    .line 171
    invoke-direct {p0, v2}, Lhtt;->ah(Lovu;)Z

    .line 172
    .line 173
    .line 174
    move-result v2

    .line 175
    xor-int/2addr v2, v0

    .line 176
    invoke-direct {p0, p1, v0, v2}, Lhtt;->ac(Landroid/view/View;ZZ)V

    .line 177
    .line 178
    .line 179
    if-eqz p4, :cond_6

    .line 180
    .line 181
    instance-of p1, p3, Lcom/google/android/material/button/MaterialButton;

    .line 182
    .line 183
    if-eqz p1, :cond_5

    .line 184
    .line 185
    check-cast p3, Lcom/google/android/material/button/MaterialButton;

    .line 186
    .line 187
    invoke-virtual {p0, p3, v1}, Lhtt;->J(Lcom/google/android/material/button/MaterialButton;Z)V

    .line 188
    .line 189
    .line 190
    :cond_5
    iget-object p1, p0, Lhtt;->r:Landroid/view/View;

    .line 191
    .line 192
    instance-of p3, p1, Lcom/google/android/material/button/MaterialButton;

    .line 193
    .line 194
    if-eqz p3, :cond_7

    .line 195
    .line 196
    check-cast p1, Lcom/google/android/material/button/MaterialButton;

    .line 197
    .line 198
    invoke-virtual {p0, p1, v0}, Lhtt;->J(Lcom/google/android/material/button/MaterialButton;Z)V

    .line 199
    .line 200
    .line 201
    goto :goto_1

    .line 202
    :cond_6
    invoke-direct {p0}, Lhtt;->ag()Z

    .line 203
    .line 204
    .line 205
    move-result p1

    .line 206
    invoke-direct {p0, p3, v1, p1}, Lhtt;->af(Landroid/view/View;ZZ)V

    .line 207
    .line 208
    .line 209
    invoke-direct {p0, p2, v0, p1}, Lhtt;->af(Landroid/view/View;ZZ)V

    .line 210
    .line 211
    .line 212
    :cond_7
    :goto_1
    invoke-virtual {p0, p2, v0}, Lhtt;->D(Landroid/view/View;Z)V

    .line 213
    .line 214
    .line 215
    goto :goto_2

    .line 216
    :cond_8
    iget-object p1, p0, Lhtt;->n:Lwyx;

    .line 217
    .line 218
    if-nez p1, :cond_a

    .line 219
    .line 220
    iget-object p1, p0, Lhtt;->r:Landroid/view/View;

    .line 221
    .line 222
    const/4 p2, 0x0

    .line 223
    if-eqz p1, :cond_9

    .line 224
    .line 225
    invoke-virtual {p1, v1}, Landroid/view/View;->setActivated(Z)V

    .line 226
    .line 227
    .line 228
    invoke-virtual {p0, p1, v1}, Lhtt;->D(Landroid/view/View;Z)V

    .line 229
    .line 230
    .line 231
    iget-boolean p3, p0, Lhtt;->j:Z

    .line 232
    .line 233
    invoke-virtual {p1, p3}, Landroid/view/View;->setClickable(Z)V

    .line 234
    .line 235
    .line 236
    invoke-direct {p0, p1, v1, v1}, Lhtt;->af(Landroid/view/View;ZZ)V

    .line 237
    .line 238
    .line 239
    iget-object p3, p0, Lhtt;->l:Lovu;

    .line 240
    .line 241
    invoke-direct {p0, p3}, Lhtt;->ah(Lovu;)Z

    .line 242
    .line 243
    .line 244
    move-result p3

    .line 245
    xor-int/2addr p3, v0

    .line 246
    invoke-direct {p0, p1, v1, p3}, Lhtt;->ac(Landroid/view/View;ZZ)V

    .line 247
    .line 248
    .line 249
    iput-object p2, p0, Lhtt;->r:Landroid/view/View;

    .line 250
    .line 251
    :cond_9
    iget-object p1, p0, Lhtt;->l:Lovu;

    .line 252
    .line 253
    iput-object p1, p0, Lhtt;->m:Lovu;

    .line 254
    .line 255
    iput-object p2, p0, Lhtt;->l:Lovu;

    .line 256
    .line 257
    const/4 p1, -0x1

    .line 258
    iput p1, p0, Lhtt;->o:I

    .line 259
    .line 260
    :cond_a
    :goto_2
    return-void
.end method

.method public final N(Lovu;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lhtt;->l:Lovu;

    .line 2
    .line 3
    iput-object v0, p0, Lhtt;->m:Lovu;

    .line 4
    .line 5
    iput-object p1, p0, Lhtt;->l:Lovu;

    .line 6
    .line 7
    return-void
.end method

.method public final P(Landroid/support/v7/widget/RecyclerView;Z)V
    .locals 8

    .line 1
    iget-object v0, p1, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 2
    .line 3
    move-object v3, v0

    .line 4
    check-cast v3, Landroid/support/v7/widget/LinearLayoutManager;

    .line 5
    .line 6
    if-eqz v3, :cond_c

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    const/4 v1, 0x1

    .line 10
    if-nez p2, :cond_1

    .line 11
    .line 12
    iget-boolean v2, p0, Lhtt;->D:Z

    .line 13
    .line 14
    invoke-static {v2}, Lhwk;->a(Z)Z

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    if-eqz v2, :cond_1

    .line 19
    .line 20
    invoke-direct {p0}, Lhtt;->ag()Z

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    if-eqz v2, :cond_1

    .line 25
    .line 26
    iget-boolean v2, p0, Lhtt;->V:Z

    .line 27
    .line 28
    if-nez v2, :cond_1

    .line 29
    .line 30
    iget-boolean v2, p0, Lhtt;->x:Z

    .line 31
    .line 32
    if-nez v2, :cond_0

    .line 33
    .line 34
    iget-boolean v2, p0, Lhtt;->W:Z

    .line 35
    .line 36
    if-nez v2, :cond_1

    .line 37
    .line 38
    :cond_0
    iget-boolean p2, p0, Lhtt;->W:Z

    .line 39
    .line 40
    if-nez p2, :cond_c

    .line 41
    .line 42
    iput-boolean v1, p0, Lhtt;->W:Z

    .line 43
    .line 44
    iput-boolean v1, p0, Lhtt;->x:Z

    .line 45
    .line 46
    invoke-virtual {p1, v0}, Landroid/support/v7/widget/RecyclerView;->setAlpha(F)V

    .line 47
    .line 48
    .line 49
    new-instance p2, Lhmm;

    .line 50
    .line 51
    const/16 v0, 0x12

    .line 52
    .line 53
    const/4 v1, 0x0

    .line 54
    invoke-direct {p2, p0, p1, v0, v1}, Lhmm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 55
    .line 56
    .line 57
    invoke-static {p1, p2}, Lhtt;->aa(Landroid/view/View;Ljava/lang/Runnable;)V

    .line 58
    .line 59
    .line 60
    return-void

    .line 61
    :cond_1
    const/4 v2, 0x0

    .line 62
    iput-boolean v2, p0, Lhtt;->x:Z

    .line 63
    .line 64
    iget-boolean v4, p0, Lhtt;->t:Z

    .line 65
    .line 66
    if-eqz v4, :cond_2

    .line 67
    .line 68
    iget-boolean v4, p0, Lhtt;->s:Z

    .line 69
    .line 70
    if-nez v4, :cond_2

    .line 71
    .line 72
    move v4, v1

    .line 73
    goto :goto_0

    .line 74
    :cond_2
    move v4, v2

    .line 75
    :goto_0
    iput-boolean p2, p0, Lhtt;->t:Z

    .line 76
    .line 77
    if-eqz p2, :cond_4

    .line 78
    .line 79
    iget-boolean p2, p0, Lhtt;->s:Z

    .line 80
    .line 81
    if-nez p2, :cond_c

    .line 82
    .line 83
    iget-object p2, p0, Lhtt;->h:Ljava/util/Set;

    .line 84
    .line 85
    invoke-interface {p2}, Ljava/util/Set;->clear()V

    .line 86
    .line 87
    .line 88
    iput-boolean v2, p0, Lhtt;->p:Z

    .line 89
    .line 90
    iput-boolean v2, p0, Lhtt;->q:Z

    .line 91
    .line 92
    sget-object p2, Lhwk;->an:Lomh;

    .line 93
    .line 94
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object p2

    .line 98
    check-cast p2, Ljava/lang/Boolean;

    .line 99
    .line 100
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 101
    .line 102
    .line 103
    move-result p2

    .line 104
    if-eqz p2, :cond_3

    .line 105
    .line 106
    iget-boolean p2, p0, Lhtt;->w:Z

    .line 107
    .line 108
    if-nez p2, :cond_3

    .line 109
    .line 110
    invoke-virtual {p1, v0}, Landroid/support/v7/widget/RecyclerView;->setAlpha(F)V

    .line 111
    .line 112
    .line 113
    :cond_3
    new-instance v0, Lkdo;

    .line 114
    .line 115
    const/4 v5, 0x1

    .line 116
    move-object v1, p0

    .line 117
    move-object v2, p1

    .line 118
    invoke-direct/range {v0 .. v5}, Lkdo;-><init>(Lhtt;Landroid/support/v7/widget/RecyclerView;Landroid/support/v7/widget/LinearLayoutManager;ZI)V

    .line 119
    .line 120
    .line 121
    move-object p0, v2

    .line 122
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->post(Ljava/lang/Runnable;)Z

    .line 123
    .line 124
    .line 125
    return-void

    .line 126
    :cond_4
    move-object v7, p1

    .line 127
    move-object p1, p0

    .line 128
    move-object p0, v7

    .line 129
    iput-boolean v1, p1, Lhtt;->s:Z

    .line 130
    .line 131
    iput-boolean v2, p1, Lhtt;->p:Z

    .line 132
    .line 133
    iput-boolean v2, p1, Lhtt;->q:Z

    .line 134
    .line 135
    iget-object p2, p1, Lhtt;->h:Ljava/util/Set;

    .line 136
    .line 137
    invoke-interface {p2}, Ljava/util/Set;->clear()V

    .line 138
    .line 139
    .line 140
    iget-object p2, p1, Lhtt;->i:Ljava/util/Map;

    .line 141
    .line 142
    invoke-interface {p2}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 143
    .line 144
    .line 145
    move-result-object v0

    .line 146
    new-instance v5, Lffk;

    .line 147
    .line 148
    const/16 v6, 0x11

    .line 149
    .line 150
    invoke-direct {v5, v6}, Lffk;-><init>(I)V

    .line 151
    .line 152
    .line 153
    invoke-static {v0, v5}, Lj$/lang/Iterable$-EL;->forEach(Ljava/lang/Iterable;Ljava/util/function/Consumer;)V

    .line 154
    .line 155
    .line 156
    invoke-interface {p2}, Ljava/util/Map;->clear()V

    .line 157
    .line 158
    .line 159
    invoke-virtual {v3}, Landroid/support/v7/widget/LinearLayoutManager;->R()I

    .line 160
    .line 161
    .line 162
    move-result p2

    .line 163
    sget-object v0, Lhwk;->an:Lomh;

    .line 164
    .line 165
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 166
    .line 167
    .line 168
    move-result-object v5

    .line 169
    check-cast v5, Ljava/lang/Boolean;

    .line 170
    .line 171
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 172
    .line 173
    .line 174
    move-result v5

    .line 175
    if-eqz v5, :cond_6

    .line 176
    .line 177
    iget-boolean v5, p1, Lhtt;->j:Z

    .line 178
    .line 179
    if-eq v1, v5, :cond_5

    .line 180
    .line 181
    const/high16 v5, 0x3f000000    # 0.5f

    .line 182
    .line 183
    goto :goto_1

    .line 184
    :cond_5
    const/high16 v5, 0x3f800000    # 1.0f

    .line 185
    .line 186
    :goto_1
    invoke-virtual {p0, v5}, Landroid/support/v7/widget/RecyclerView;->setAlpha(F)V

    .line 187
    .line 188
    .line 189
    :cond_6
    iget-boolean v5, p1, Lhtt;->t:Z

    .line 190
    .line 191
    if-eqz v5, :cond_7

    .line 192
    .line 193
    iget-boolean v5, p1, Lhtt;->s:Z

    .line 194
    .line 195
    if-nez v5, :cond_7

    .line 196
    .line 197
    move v5, v1

    .line 198
    goto :goto_2

    .line 199
    :cond_7
    move v5, v2

    .line 200
    :goto_2
    if-eq v5, v4, :cond_8

    .line 201
    .line 202
    new-instance v4, Lagi;

    .line 203
    .line 204
    const/16 v5, 0x9

    .line 205
    .line 206
    invoke-direct {v4, p1, p2, v5}, Lagi;-><init>(Ljava/lang/Object;II)V

    .line 207
    .line 208
    .line 209
    invoke-virtual {p0, v4}, Landroid/support/v7/widget/RecyclerView;->post(Ljava/lang/Runnable;)Z

    .line 210
    .line 211
    .line 212
    :cond_8
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 213
    .line 214
    .line 215
    move-result-object p2

    .line 216
    check-cast p2, Ljava/lang/Boolean;

    .line 217
    .line 218
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 219
    .line 220
    .line 221
    move-result p2

    .line 222
    if-eqz p2, :cond_b

    .line 223
    .line 224
    iget-boolean p2, p1, Lhtt;->V:Z

    .line 225
    .line 226
    if-eqz p2, :cond_b

    .line 227
    .line 228
    invoke-virtual {v3}, Lkd;->bl()V

    .line 229
    .line 230
    .line 231
    invoke-virtual {v3}, Landroid/support/v7/widget/LinearLayoutManager;->P()I

    .line 232
    .line 233
    .line 234
    move-result p2

    .line 235
    invoke-virtual {v3}, Landroid/support/v7/widget/LinearLayoutManager;->R()I

    .line 236
    .line 237
    .line 238
    move-result v0

    .line 239
    :goto_3
    if-gt p2, v0, :cond_b

    .line 240
    .line 241
    invoke-virtual {p0, p2}, Landroid/support/v7/widget/RecyclerView;->im(I)Lku;

    .line 242
    .line 243
    .line 244
    move-result-object v4

    .line 245
    check-cast v4, Lhts;

    .line 246
    .line 247
    if-eqz v4, :cond_a

    .line 248
    .line 249
    iget-object v5, v4, Lhts;->t:Lhqx;

    .line 250
    .line 251
    iget-boolean v5, v5, Lhqx;->d:Z

    .line 252
    .line 253
    if-nez v5, :cond_a

    .line 254
    .line 255
    iget-object v4, v4, Lhts;->s:Lcom/google/android/material/button/MaterialButton;

    .line 256
    .line 257
    invoke-virtual {p1}, Lhtt;->z()I

    .line 258
    .line 259
    .line 260
    move-result v5

    .line 261
    if-ne p2, v5, :cond_9

    .line 262
    .line 263
    move v5, v1

    .line 264
    goto :goto_4

    .line 265
    :cond_9
    move v5, v2

    .line 266
    :goto_4
    invoke-direct {p1, v4, v5, v2}, Lhtt;->af(Landroid/view/View;ZZ)V

    .line 267
    .line 268
    .line 269
    :cond_a
    add-int/lit8 p2, p2, 0x1

    .line 270
    .line 271
    goto :goto_3

    .line 272
    :cond_b
    iput-boolean v2, p1, Lhtt;->V:Z

    .line 273
    .line 274
    iput-boolean v1, p1, Lhtt;->w:Z

    .line 275
    .line 276
    invoke-virtual {p1, v3, p0}, Lhtt;->T(Landroid/support/v7/widget/LinearLayoutManager;Landroid/support/v7/widget/RecyclerView;)V

    .line 277
    .line 278
    .line 279
    invoke-virtual {p1, p0}, Lhtt;->K(Landroid/support/v7/widget/RecyclerView;)V

    .line 280
    .line 281
    .line 282
    :cond_c
    return-void
.end method

.method public final Q(Landroid/support/v7/widget/RecyclerView;Z)V
    .locals 2

    .line 1
    if-eqz p1, :cond_4

    .line 2
    .line 3
    iput-boolean p2, p0, Lhtt;->j:Z

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq v0, p2, :cond_0

    .line 7
    .line 8
    const/high16 v1, 0x3f000000    # 0.5f

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/high16 v1, 0x3f800000    # 1.0f

    .line 12
    .line 13
    :goto_0
    invoke-virtual {p1, v1}, Landroid/support/v7/widget/RecyclerView;->setAlpha(F)V

    .line 14
    .line 15
    .line 16
    if-eq v0, p2, :cond_1

    .line 17
    .line 18
    const/4 v0, 0x4

    .line 19
    :cond_1
    invoke-virtual {p1, v0}, Landroid/support/v7/widget/RecyclerView;->setImportantForAccessibility(I)V

    .line 20
    .line 21
    .line 22
    xor-int/lit8 v0, p2, 0x1

    .line 23
    .line 24
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    const v1, 0x7f0b0699

    .line 29
    .line 30
    .line 31
    invoke-virtual {p1, v1, v0}, Landroid/support/v7/widget/RecyclerView;->setTag(ILjava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    iget-object v0, p0, Lhtt;->M:Lkh;

    .line 35
    .line 36
    if-eqz p2, :cond_2

    .line 37
    .line 38
    invoke-virtual {p1, v0}, Landroid/support/v7/widget/RecyclerView;->ab(Lkh;)V

    .line 39
    .line 40
    .line 41
    goto :goto_1

    .line 42
    :cond_2
    invoke-virtual {p1, v0}, Landroid/support/v7/widget/RecyclerView;->ab(Lkh;)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {p1, v0}, Landroid/support/v7/widget/RecyclerView;->is(Lkh;)V

    .line 46
    .line 47
    .line 48
    :goto_1
    iget-object v0, p0, Lhtt;->d:Landroid/view/View;

    .line 49
    .line 50
    invoke-static {v0, p2}, Lhtt;->ae(Landroid/view/View;Z)V

    .line 51
    .line 52
    .line 53
    iget-object v0, p0, Lhtt;->e:Landroid/view/View;

    .line 54
    .line 55
    invoke-static {v0, p2}, Lhtt;->ae(Landroid/view/View;Z)V

    .line 56
    .line 57
    .line 58
    const/4 p2, 0x0

    .line 59
    :goto_2
    invoke-virtual {p1}, Landroid/support/v7/widget/RecyclerView;->getChildCount()I

    .line 60
    .line 61
    .line 62
    move-result v0

    .line 63
    if-ge p2, v0, :cond_4

    .line 64
    .line 65
    invoke-virtual {p1, p2}, Landroid/support/v7/widget/RecyclerView;->getChildAt(I)Landroid/view/View;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    invoke-virtual {p1, v0}, Landroid/support/v7/widget/RecyclerView;->in(Landroid/view/View;)Lku;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    instance-of v1, v0, Lhts;

    .line 74
    .line 75
    if-eqz v1, :cond_3

    .line 76
    .line 77
    check-cast v0, Lhts;

    .line 78
    .line 79
    invoke-virtual {v0}, Lku;->b()I

    .line 80
    .line 81
    .line 82
    move-result v1

    .line 83
    invoke-direct {p0, v0, v1}, Lhtt;->ad(Lhts;I)V

    .line 84
    .line 85
    .line 86
    :cond_3
    add-int/lit8 p2, p2, 0x1

    .line 87
    .line 88
    goto :goto_2

    .line 89
    :cond_4
    return-void
.end method

.method public final R(I)V
    .locals 1

    .line 1
    if-ltz p1, :cond_0

    .line 2
    .line 3
    add-int/lit8 p1, p1, 0x1

    .line 4
    .line 5
    :goto_0
    invoke-virtual {p0}, Lhtt;->gJ()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-ge p1, v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Ljx;->gP(I)V

    .line 12
    .line 13
    .line 14
    add-int/lit8 p1, p1, 0x1

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    return-void
.end method

.method public final S(Landroid/view/View;Z)V
    .locals 4

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-direct {p0}, Lhtt;->ag()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const/4 v2, 0x0

    .line 10
    if-nez v1, :cond_4

    .line 11
    .line 12
    iget-object p0, p0, Lhtt;->i:Ljava/util/Map;

    .line 13
    .line 14
    invoke-interface {p0, p1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    if-nez p0, :cond_4

    .line 19
    .line 20
    if-eqz v0, :cond_4

    .line 21
    .line 22
    if-nez p2, :cond_0

    .line 23
    .line 24
    invoke-virtual {p1}, Landroid/view/View;->isLayoutRequested()Z

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    if-nez p0, :cond_4

    .line 29
    .line 30
    :cond_0
    instance-of p0, p1, Landroid/widget/TextView;

    .line 31
    .line 32
    if-eqz p0, :cond_4

    .line 33
    .line 34
    move-object p0, p1

    .line 35
    check-cast p0, Landroid/widget/TextView;

    .line 36
    .line 37
    iget p2, v0, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 38
    .line 39
    const/4 v0, -0x2

    .line 40
    if-eq p2, v0, :cond_1

    .line 41
    .line 42
    invoke-virtual {p0}, Landroid/widget/TextView;->getMaxWidth()I

    .line 43
    .line 44
    .line 45
    move-result p2

    .line 46
    if-lez p2, :cond_4

    .line 47
    .line 48
    invoke-virtual {p0}, Landroid/widget/TextView;->getWidth()I

    .line 49
    .line 50
    .line 51
    move-result p2

    .line 52
    invoke-virtual {p0}, Landroid/widget/TextView;->getMaxWidth()I

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    if-lt p2, v0, :cond_4

    .line 57
    .line 58
    :cond_1
    invoke-virtual {p0}, Landroid/widget/TextView;->getLayout()Landroid/text/Layout;

    .line 59
    .line 60
    .line 61
    move-result-object p2

    .line 62
    if-eqz p2, :cond_3

    .line 63
    .line 64
    invoke-virtual {p2}, Landroid/text/Layout;->getLineCount()I

    .line 65
    .line 66
    .line 67
    move-result v0

    .line 68
    const/4 v1, 0x1

    .line 69
    if-ne v0, v1, :cond_3

    .line 70
    .line 71
    invoke-virtual {p0}, Landroid/widget/TextView;->getWidth()I

    .line 72
    .line 73
    .line 74
    move-result v0

    .line 75
    invoke-virtual {p0}, Landroid/widget/TextView;->getCompoundPaddingLeft()I

    .line 76
    .line 77
    .line 78
    move-result v3

    .line 79
    sub-int/2addr v0, v3

    .line 80
    invoke-virtual {p0}, Landroid/widget/TextView;->getCompoundPaddingRight()I

    .line 81
    .line 82
    .line 83
    move-result p0

    .line 84
    sub-int/2addr v0, p0

    .line 85
    if-lez v0, :cond_3

    .line 86
    .line 87
    invoke-virtual {p2, v2}, Landroid/text/Layout;->getEllipsisCount(I)I

    .line 88
    .line 89
    .line 90
    move-result p0

    .line 91
    if-gtz p0, :cond_2

    .line 92
    .line 93
    invoke-virtual {p2, v2}, Landroid/text/Layout;->getLineWidth(I)F

    .line 94
    .line 95
    .line 96
    move-result p0

    .line 97
    int-to-float p2, v0

    .line 98
    const/high16 v0, 0x3f000000    # 0.5f

    .line 99
    .line 100
    add-float/2addr p2, v0

    .line 101
    cmpl-float p0, p0, p2

    .line 102
    .line 103
    if-lez p0, :cond_3

    .line 104
    .line 105
    :cond_2
    move v2, v1

    .line 106
    :cond_3
    invoke-virtual {p1, v2}, Landroid/view/View;->setSelected(Z)V

    .line 107
    .line 108
    .line 109
    goto :goto_0

    .line 110
    :cond_4
    invoke-virtual {p1, v2}, Landroid/view/View;->setSelected(Z)V

    .line 111
    .line 112
    .line 113
    :goto_0
    return-void
.end method

.method public final T(Landroid/support/v7/widget/LinearLayoutManager;Landroid/support/v7/widget/RecyclerView;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lhtt;->d:Landroid/view/View;

    .line 2
    .line 3
    invoke-virtual {p1}, Landroid/support/v7/widget/LinearLayoutManager;->P()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    invoke-virtual {p1}, Landroid/support/v7/widget/LinearLayoutManager;->R()I

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    const/high16 v2, 0x3f800000    # 1.0f

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {v0, v2}, Landroid/view/View;->setAlpha(F)V

    .line 16
    .line 17
    .line 18
    :cond_0
    iget-object v0, p0, Lhtt;->e:Landroid/view/View;

    .line 19
    .line 20
    if-eqz v0, :cond_1

    .line 21
    .line 22
    invoke-virtual {v0, v2}, Landroid/view/View;->setAlpha(F)V

    .line 23
    .line 24
    .line 25
    :cond_1
    :goto_0
    if-gt v1, p1, :cond_3

    .line 26
    .line 27
    invoke-virtual {p2, v1}, Landroid/support/v7/widget/RecyclerView;->im(I)Lku;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    check-cast v0, Lhts;

    .line 32
    .line 33
    if-eqz v0, :cond_2

    .line 34
    .line 35
    invoke-direct {p0, v1}, Lhtt;->Y(I)F

    .line 36
    .line 37
    .line 38
    move-result v2

    .line 39
    iget-object v0, v0, Lhts;->a:Landroid/view/View;

    .line 40
    .line 41
    invoke-virtual {v0, v2}, Landroid/view/View;->setAlpha(F)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {p0}, Lhtt;->z()I

    .line 45
    .line 46
    .line 47
    move-result v2

    .line 48
    if-ne v1, v2, :cond_2

    .line 49
    .line 50
    const/4 v2, 0x1

    .line 51
    invoke-virtual {v0, v2}, Landroid/view/View;->setActivated(Z)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {p0, v0, v2}, Lhtt;->D(Landroid/view/View;Z)V

    .line 55
    .line 56
    .line 57
    :cond_2
    add-int/lit8 v1, v1, 0x1

    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_3
    return-void
.end method

.method public final U(Landroid/support/v7/widget/RecyclerView;I)Z
    .locals 1

    .line 1
    iget-object v0, p1, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 2
    .line 3
    if-ne v0, p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lhtt;->z()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-ne p0, p2, :cond_0

    .line 10
    .line 11
    iget p0, p1, Landroid/support/v7/widget/RecyclerView;->C:I

    .line 12
    .line 13
    if-nez p0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x0

    .line 18
    :goto_0
    return p0
.end method

.method public final V(I)Z
    .locals 2

    .line 1
    if-ltz p1, :cond_0

    .line 2
    .line 3
    iget-object v0, p0, Lhtt;->g:Lwyx;

    .line 4
    .line 5
    move-object v1, v0

    .line 6
    check-cast v1, Lxed;

    .line 7
    .line 8
    iget v1, v1, Lxed;->d:I

    .line 9
    .line 10
    if-ge p1, v1, :cond_0

    .line 11
    .line 12
    invoke-virtual {v0, p1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    check-cast p1, Lovu;

    .line 17
    .line 18
    invoke-direct {p0, p1}, Lhtt;->ah(Lovu;)Z

    .line 19
    .line 20
    .line 21
    move-result p0

    .line 22
    if-eqz p0, :cond_0

    .line 23
    .line 24
    const/4 p0, 0x1

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    const/4 p0, 0x0

    .line 27
    :goto_0
    return p0
.end method

.method public final W()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lhtt;->n:Lwyx;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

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

.method public final X(Landroid/view/View;)Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Lhtt;->z()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-ltz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lhtt;->f:Landroid/support/v7/widget/RecyclerView;

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/RecyclerView;->ih(Landroid/view/View;)I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-ne p0, v0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x0

    .line 18
    :goto_0
    return p0
.end method

.method public final bridge synthetic d(Landroid/view/ViewGroup;I)Lku;
    .locals 6

    .line 1
    iget p2, p0, Lhtt;->Q:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-nez p2, :cond_a

    .line 5
    .line 6
    iget p2, p0, Lhtt;->R:I

    .line 7
    .line 8
    if-nez p2, :cond_2

    .line 9
    .line 10
    iget-object p2, p0, Lhtt;->a:Lhtq;

    .line 11
    .line 12
    invoke-interface {p2}, Lhtq;->a()Landroid/view/View;

    .line 13
    .line 14
    .line 15
    move-result-object p2

    .line 16
    if-nez p2, :cond_0

    .line 17
    .line 18
    move v1, v0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    invoke-virtual {p2}, Landroid/view/View;->getMeasuredHeight()I

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    const v2, 0x7f0b02d8

    .line 25
    .line 26
    .line 27
    invoke-virtual {p2, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 28
    .line 29
    .line 30
    move-result-object p2

    .line 31
    if-eqz p2, :cond_1

    .line 32
    .line 33
    invoke-virtual {p2}, Landroid/view/View;->getVisibility()I

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    const/16 v3, 0x8

    .line 38
    .line 39
    if-eq v2, v3, :cond_1

    .line 40
    .line 41
    invoke-virtual {p2}, Landroid/view/View;->getMeasuredHeight()I

    .line 42
    .line 43
    .line 44
    move-result p2

    .line 45
    sub-int/2addr v1, p2

    .line 46
    invoke-static {v0, v1}, Ljava/lang/Math;->max(II)I

    .line 47
    .line 48
    .line 49
    move-result v1

    .line 50
    :cond_1
    :goto_0
    iput v1, p0, Lhtt;->R:I

    .line 51
    .line 52
    :cond_2
    iget-object p2, p0, Lhtt;->n:Lwyx;

    .line 53
    .line 54
    if-eqz p2, :cond_3

    .line 55
    .line 56
    const p2, 0x7f0e0852

    .line 57
    .line 58
    .line 59
    iput p2, p0, Lhtt;->Q:I

    .line 60
    .line 61
    goto/16 :goto_2

    .line 62
    .line 63
    :cond_3
    iget-boolean p2, p0, Lhtt;->D:Z

    .line 64
    .line 65
    if-eqz p2, :cond_5

    .line 66
    .line 67
    sget-object p2, Lpvn;->m:Lomh;

    .line 68
    .line 69
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object p2

    .line 73
    check-cast p2, Ljava/lang/Boolean;

    .line 74
    .line 75
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 76
    .line 77
    .line 78
    move-result p2

    .line 79
    if-eqz p2, :cond_4

    .line 80
    .line 81
    const p2, 0x7f0e084f

    .line 82
    .line 83
    .line 84
    goto :goto_1

    .line 85
    :cond_4
    const p2, 0x7f0e084e

    .line 86
    .line 87
    .line 88
    :goto_1
    iput p2, p0, Lhtt;->Q:I

    .line 89
    .line 90
    goto :goto_2

    .line 91
    :cond_5
    invoke-static {v0}, Lhwk;->a(Z)Z

    .line 92
    .line 93
    .line 94
    move-result p2

    .line 95
    if-eqz p2, :cond_6

    .line 96
    .line 97
    const p2, 0x7f0e0851

    .line 98
    .line 99
    .line 100
    iput p2, p0, Lhtt;->Q:I

    .line 101
    .line 102
    goto :goto_2

    .line 103
    :cond_6
    invoke-static {}, Loaq;->f()Z

    .line 104
    .line 105
    .line 106
    move-result p2

    .line 107
    const v1, 0x7f0e084d

    .line 108
    .line 109
    .line 110
    if-eqz p2, :cond_9

    .line 111
    .line 112
    iget p2, p0, Lhtt;->R:I

    .line 113
    .line 114
    if-eqz p2, :cond_7

    .line 115
    .line 116
    iget v2, p0, Lhtt;->F:I

    .line 117
    .line 118
    if-lt p2, v2, :cond_8

    .line 119
    .line 120
    :cond_7
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;

    .line 121
    .line 122
    .line 123
    move-result-object v2

    .line 124
    invoke-static {v2}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 125
    .line 126
    .line 127
    move-result-object v2

    .line 128
    invoke-virtual {v2, v1, p1, v0}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 129
    .line 130
    .line 131
    move-result-object v2

    .line 132
    instance-of v3, v2, Lcom/google/android/material/button/MaterialButton;

    .line 133
    .line 134
    if-eqz v3, :cond_9

    .line 135
    .line 136
    check-cast v2, Lcom/google/android/material/button/MaterialButton;

    .line 137
    .line 138
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getWidth()I

    .line 139
    .line 140
    .line 141
    move-result v3

    .line 142
    const/high16 v4, -0x80000000

    .line 143
    .line 144
    invoke-static {v3, v4}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 145
    .line 146
    .line 147
    move-result v3

    .line 148
    invoke-virtual {v2, v3, v0}, Lcom/google/android/material/button/MaterialButton;->measure(II)V

    .line 149
    .line 150
    .line 151
    invoke-virtual {v2}, Lcom/google/android/material/button/MaterialButton;->getMeasuredHeight()I

    .line 152
    .line 153
    .line 154
    move-result v2

    .line 155
    int-to-double v2, v2

    .line 156
    const-wide/high16 v4, 0x4012000000000000L    # 4.5

    .line 157
    .line 158
    mul-double/2addr v2, v4

    .line 159
    int-to-double v4, p2

    .line 160
    cmpl-double p2, v2, v4

    .line 161
    .line 162
    if-lez p2, :cond_9

    .line 163
    .line 164
    :cond_8
    const p2, 0x7f0e0850

    .line 165
    .line 166
    .line 167
    iput p2, p0, Lhtt;->Q:I

    .line 168
    .line 169
    goto :goto_2

    .line 170
    :cond_9
    iput v1, p0, Lhtt;->Q:I

    .line 171
    .line 172
    :cond_a
    :goto_2
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;

    .line 173
    .line 174
    .line 175
    move-result-object p2

    .line 176
    invoke-static {p2}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 177
    .line 178
    .line 179
    move-result-object p2

    .line 180
    iget p0, p0, Lhtt;->Q:I

    .line 181
    .line 182
    invoke-virtual {p2, p0, p1, v0}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 183
    .line 184
    .line 185
    move-result-object p0

    .line 186
    new-instance p1, Lhts;

    .line 187
    .line 188
    invoke-direct {p1, p0}, Lhts;-><init>(Landroid/view/View;)V

    .line 189
    .line 190
    .line 191
    return-object p1
.end method

.method public final gJ()I
    .locals 0

    .line 1
    iget-object p0, p0, Lhtt;->g:Lwyx;

    .line 2
    .line 3
    check-cast p0, Lxed;

    .line 4
    .line 5
    iget p0, p0, Lxed;->d:I

    .line 6
    .line 7
    return p0
.end method

.method public final bridge synthetic gX(Lku;)V
    .locals 1

    .line 1
    check-cast p1, Lhts;

    .line 2
    .line 3
    invoke-virtual {p1}, Lku;->b()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    invoke-direct {p0, p1, v0}, Lhtt;->ad(Lhts;I)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final bridge synthetic p(Lku;I)V
    .locals 0

    .line 1
    check-cast p1, Lhts;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Lhtt;->H(Lhts;I)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final r(Landroid/support/v7/widget/RecyclerView;)V
    .locals 1

    .line 1
    iget-object p1, p0, Lhtt;->r:Landroid/view/View;

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    invoke-virtual {p0, p1, v0}, Lhtt;->D(Landroid/view/View;Z)V

    .line 7
    .line 8
    .line 9
    :cond_0
    return-void
.end method

.method public final y()I
    .locals 1

    .line 1
    iget-object v0, p0, Lhtt;->n:Lwyx;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-boolean p0, p0, Lhtt;->E:Z

    .line 6
    .line 7
    if-eqz p0, :cond_0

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

.method public final z()I
    .locals 1

    .line 1
    invoke-virtual {p0}, Lhtt;->W()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const/4 p0, -0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object v0, p0, Lhtt;->n:Lwyx;

    .line 10
    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    iget p0, p0, Lhtt;->o:I

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_1
    iget-object v0, p0, Lhtt;->g:Lwyx;

    .line 17
    .line 18
    iget-object p0, p0, Lhtt;->l:Lovu;

    .line 19
    .line 20
    invoke-virtual {v0, p0}, Lwyx;->indexOf(Ljava/lang/Object;)I

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    :goto_0
    return p0
.end method
