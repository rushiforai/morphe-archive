.class public final Lwfq;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field private final A:F

.field public final a:Landroid/content/Context;

.field public final b:Lcom/google/android/material/textfield/TextInputLayout;

.field public c:Landroid/animation/Animator;

.field public d:I

.field public e:I

.field public f:Ljava/lang/CharSequence;

.field public g:Z

.field public h:Landroid/widget/TextView;

.field public i:Ljava/lang/CharSequence;

.field public j:I

.field public k:I

.field public l:Landroid/content/res/ColorStateList;

.field public m:Ljava/lang/CharSequence;

.field public n:Z

.field public o:Landroid/widget/TextView;

.field public p:I

.field public q:Landroid/content/res/ColorStateList;

.field private final r:I

.field private final s:I

.field private final t:I

.field private final u:Landroid/animation/TimeInterpolator;

.field private final v:Landroid/animation/TimeInterpolator;

.field private final w:Landroid/animation/TimeInterpolator;

.field private x:Landroid/widget/LinearLayout;

.field private y:I

.field private z:Landroid/widget/FrameLayout;


# direct methods
.method public constructor <init>(Lcom/google/android/material/textfield/TextInputLayout;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1}, Lcom/google/android/material/textfield/TextInputLayout;->getContext()Landroid/content/Context;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    iput-object v0, p0, Lwfq;->a:Landroid/content/Context;

    .line 9
    .line 10
    iput-object p1, p0, Lwfq;->b:Lcom/google/android/material/textfield/TextInputLayout;

    .line 11
    .line 12
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    const v1, 0x7f07012b

    .line 17
    .line 18
    .line 19
    invoke-virtual {p1, v1}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 20
    .line 21
    .line 22
    move-result p1

    .line 23
    int-to-float p1, p1

    .line 24
    iput p1, p0, Lwfq;->A:F

    .line 25
    .line 26
    const/16 p1, 0xd9

    .line 27
    .line 28
    const v1, 0x7f04083a

    .line 29
    .line 30
    .line 31
    invoke-static {v0, v1, p1}, Lwcs;->o(Landroid/content/Context;II)I

    .line 32
    .line 33
    .line 34
    move-result p1

    .line 35
    iput p1, p0, Lwfq;->r:I

    .line 36
    .line 37
    const p1, 0x7f040836

    .line 38
    .line 39
    .line 40
    const/16 v2, 0xa7

    .line 41
    .line 42
    invoke-static {v0, p1, v2}, Lwcs;->o(Landroid/content/Context;II)I

    .line 43
    .line 44
    .line 45
    move-result p1

    .line 46
    iput p1, p0, Lwfq;->s:I

    .line 47
    .line 48
    invoke-static {v0, v1, v2}, Lwcs;->o(Landroid/content/Context;II)I

    .line 49
    .line 50
    .line 51
    move-result p1

    .line 52
    iput p1, p0, Lwfq;->t:I

    .line 53
    .line 54
    sget-object p1, Lvtz;->d:Landroid/animation/TimeInterpolator;

    .line 55
    .line 56
    const v1, 0x7f04083f

    .line 57
    .line 58
    .line 59
    invoke-static {v0, v1, p1}, Lvzc;->c(Landroid/content/Context;ILandroid/animation/TimeInterpolator;)Landroid/animation/TimeInterpolator;

    .line 60
    .line 61
    .line 62
    move-result-object p1

    .line 63
    iput-object p1, p0, Lwfq;->u:Landroid/animation/TimeInterpolator;

    .line 64
    .line 65
    sget-object p1, Lvtz;->a:Landroid/animation/TimeInterpolator;

    .line 66
    .line 67
    invoke-static {v0, v1, p1}, Lvzc;->c(Landroid/content/Context;ILandroid/animation/TimeInterpolator;)Landroid/animation/TimeInterpolator;

    .line 68
    .line 69
    .line 70
    move-result-object v1

    .line 71
    iput-object v1, p0, Lwfq;->v:Landroid/animation/TimeInterpolator;

    .line 72
    .line 73
    const v1, 0x7f040842

    .line 74
    .line 75
    .line 76
    invoke-static {v0, v1, p1}, Lvzc;->c(Landroid/content/Context;ILandroid/animation/TimeInterpolator;)Landroid/animation/TimeInterpolator;

    .line 77
    .line 78
    .line 79
    move-result-object p1

    .line 80
    iput-object p1, p0, Lwfq;->w:Landroid/animation/TimeInterpolator;

    .line 81
    .line 82
    return-void
.end method

.method static final n(I)Z
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eqz p0, :cond_0

    .line 3
    .line 4
    if-eq p0, v0, :cond_0

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    :cond_0
    return v0
.end method

.method private final o(ZII)I
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Lwfq;->a:Landroid/content/Context;

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0, p2}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 10
    .line 11
    .line 12
    move-result p3

    .line 13
    :cond_0
    return p3
.end method

.method private final p(I)Landroid/widget/TextView;
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, v0, :cond_1

    .line 3
    .line 4
    const/4 v0, 0x2

    .line 5
    if-eq p1, v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object p0, p0, Lwfq;->o:Landroid/widget/TextView;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_1
    iget-object p0, p0, Lwfq;->h:Landroid/widget/TextView;

    .line 13
    .line 14
    :goto_0
    return-object p0
.end method

.method private final q(Ljava/util/List;ZLandroid/widget/TextView;III)V
    .locals 6

    .line 1
    if-eqz p3, :cond_5

    .line 2
    .line 3
    if-eqz p2, :cond_5

    .line 4
    .line 5
    const/4 p2, 0x0

    .line 6
    const/4 v0, 0x1

    .line 7
    if-eq p4, p6, :cond_0

    .line 8
    .line 9
    if-ne p4, p5, :cond_5

    .line 10
    .line 11
    move v1, p2

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    move v1, v0

    .line 14
    :goto_0
    sget-object v2, Landroid/view/View;->ALPHA:Landroid/util/Property;

    .line 15
    .line 16
    const/4 v3, 0x0

    .line 17
    if-ne p6, p4, :cond_1

    .line 18
    .line 19
    const/high16 v4, 0x3f800000    # 1.0f

    .line 20
    .line 21
    goto :goto_1

    .line 22
    :cond_1
    move v4, v3

    .line 23
    :goto_1
    new-array v5, v0, [F

    .line 24
    .line 25
    aput v4, v5, p2

    .line 26
    .line 27
    invoke-static {p3, v2, v5}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Landroid/util/Property;[F)Landroid/animation/ObjectAnimator;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    if-eqz v1, :cond_2

    .line 32
    .line 33
    iget v4, p0, Lwfq;->s:I

    .line 34
    .line 35
    goto :goto_2

    .line 36
    :cond_2
    iget v4, p0, Lwfq;->t:I

    .line 37
    .line 38
    :goto_2
    int-to-long v4, v4

    .line 39
    invoke-virtual {v2, v4, v5}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;

    .line 40
    .line 41
    .line 42
    if-eqz v1, :cond_3

    .line 43
    .line 44
    iget-object v1, p0, Lwfq;->v:Landroid/animation/TimeInterpolator;

    .line 45
    .line 46
    goto :goto_3

    .line 47
    :cond_3
    iget-object v1, p0, Lwfq;->w:Landroid/animation/TimeInterpolator;

    .line 48
    .line 49
    :goto_3
    invoke-virtual {v2, v1}, Landroid/animation/ObjectAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 50
    .line 51
    .line 52
    if-ne p6, p4, :cond_4

    .line 53
    .line 54
    if-eqz p5, :cond_4

    .line 55
    .line 56
    iget v1, p0, Lwfq;->t:I

    .line 57
    .line 58
    int-to-long v4, v1

    .line 59
    invoke-virtual {v2, v4, v5}, Landroid/animation/Animator;->setStartDelay(J)V

    .line 60
    .line 61
    .line 62
    :cond_4
    invoke-interface {p1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 63
    .line 64
    .line 65
    if-ne p6, p4, :cond_5

    .line 66
    .line 67
    if-eqz p5, :cond_5

    .line 68
    .line 69
    iget p4, p0, Lwfq;->A:F

    .line 70
    .line 71
    sget-object p5, Landroid/view/View;->TRANSLATION_Y:Landroid/util/Property;

    .line 72
    .line 73
    neg-float p4, p4

    .line 74
    const/4 p6, 0x2

    .line 75
    new-array p6, p6, [F

    .line 76
    .line 77
    aput p4, p6, p2

    .line 78
    .line 79
    aput v3, p6, v0

    .line 80
    .line 81
    invoke-static {p3, p5, p6}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Landroid/util/Property;[F)Landroid/animation/ObjectAnimator;

    .line 82
    .line 83
    .line 84
    move-result-object p2

    .line 85
    iget p3, p0, Lwfq;->r:I

    .line 86
    .line 87
    int-to-long p3, p3

    .line 88
    invoke-virtual {p2, p3, p4}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;

    .line 89
    .line 90
    .line 91
    iget-object p3, p0, Lwfq;->u:Landroid/animation/TimeInterpolator;

    .line 92
    .line 93
    invoke-virtual {p2, p3}, Landroid/animation/ObjectAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 94
    .line 95
    .line 96
    iget p0, p0, Lwfq;->t:I

    .line 97
    .line 98
    int-to-long p3, p0

    .line 99
    invoke-virtual {p2, p3, p4}, Landroid/animation/Animator;->setStartDelay(J)V

    .line 100
    .line 101
    .line 102
    invoke-interface {p1, p2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 103
    .line 104
    .line 105
    :cond_5
    return-void
.end method


# virtual methods
.method public final a(Landroid/widget/TextView;I)V
    .locals 6

    .line 1
    iget-object v0, p0, Lwfq;->x:Landroid/widget/LinearLayout;

    .line 2
    .line 3
    const/4 v1, -0x2

    .line 4
    const/4 v2, 0x0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lwfq;->z:Landroid/widget/FrameLayout;

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Lwfq;->a:Landroid/content/Context;

    .line 12
    .line 13
    new-instance v3, Landroid/widget/LinearLayout;

    .line 14
    .line 15
    invoke-direct {v3, v0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 16
    .line 17
    .line 18
    iput-object v3, p0, Lwfq;->x:Landroid/widget/LinearLayout;

    .line 19
    .line 20
    invoke-virtual {v3, v2}, Landroid/widget/LinearLayout;->setOrientation(I)V

    .line 21
    .line 22
    .line 23
    iget-object v3, p0, Lwfq;->b:Lcom/google/android/material/textfield/TextInputLayout;

    .line 24
    .line 25
    iget-object v4, p0, Lwfq;->x:Landroid/widget/LinearLayout;

    .line 26
    .line 27
    const/4 v5, -0x1

    .line 28
    invoke-virtual {v3, v4, v5, v1}, Lcom/google/android/material/textfield/TextInputLayout;->addView(Landroid/view/View;II)V

    .line 29
    .line 30
    .line 31
    new-instance v4, Landroid/widget/FrameLayout;

    .line 32
    .line 33
    invoke-direct {v4, v0}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 34
    .line 35
    .line 36
    iput-object v4, p0, Lwfq;->z:Landroid/widget/FrameLayout;

    .line 37
    .line 38
    new-instance v0, Landroid/widget/LinearLayout$LayoutParams;

    .line 39
    .line 40
    const/high16 v4, 0x3f800000    # 1.0f

    .line 41
    .line 42
    invoke-direct {v0, v2, v1, v4}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    .line 43
    .line 44
    .line 45
    iget-object v4, p0, Lwfq;->x:Landroid/widget/LinearLayout;

    .line 46
    .line 47
    iget-object v5, p0, Lwfq;->z:Landroid/widget/FrameLayout;

    .line 48
    .line 49
    invoke-virtual {v4, v5, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 50
    .line 51
    .line 52
    iget-object v0, v3, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 53
    .line 54
    if-eqz v0, :cond_0

    .line 55
    .line 56
    invoke-virtual {p0}, Lwfq;->b()V

    .line 57
    .line 58
    .line 59
    :cond_0
    invoke-static {p2}, Lwfq;->n(I)Z

    .line 60
    .line 61
    .line 62
    move-result p2

    .line 63
    if-eqz p2, :cond_1

    .line 64
    .line 65
    iget-object p2, p0, Lwfq;->z:Landroid/widget/FrameLayout;

    .line 66
    .line 67
    invoke-virtual {p2, v2}, Landroid/widget/FrameLayout;->setVisibility(I)V

    .line 68
    .line 69
    .line 70
    iget-object p2, p0, Lwfq;->z:Landroid/widget/FrameLayout;

    .line 71
    .line 72
    invoke-virtual {p2, p1}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;)V

    .line 73
    .line 74
    .line 75
    goto :goto_0

    .line 76
    :cond_1
    new-instance p2, Landroid/widget/LinearLayout$LayoutParams;

    .line 77
    .line 78
    invoke-direct {p2, v1, v1}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    .line 79
    .line 80
    .line 81
    iget-object v0, p0, Lwfq;->x:Landroid/widget/LinearLayout;

    .line 82
    .line 83
    invoke-virtual {v0, p1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 84
    .line 85
    .line 86
    :goto_0
    iget-object p1, p0, Lwfq;->x:Landroid/widget/LinearLayout;

    .line 87
    .line 88
    invoke-virtual {p1, v2}, Landroid/widget/LinearLayout;->setVisibility(I)V

    .line 89
    .line 90
    .line 91
    iget p1, p0, Lwfq;->y:I

    .line 92
    .line 93
    add-int/lit8 p1, p1, 0x1

    .line 94
    .line 95
    iput p1, p0, Lwfq;->y:I

    .line 96
    .line 97
    return-void
.end method

.method public final b()V
    .locals 7

    .line 1
    iget-object v0, p0, Lwfq;->x:Landroid/widget/LinearLayout;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lwfq;->b:Lcom/google/android/material/textfield/TextInputLayout;

    .line 6
    .line 7
    iget-object v0, v0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object v1, p0, Lwfq;->a:Landroid/content/Context;

    .line 12
    .line 13
    invoke-static {v1}, Lwcs;->k(Landroid/content/Context;)Z

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    iget-object v3, p0, Lwfq;->x:Landroid/widget/LinearLayout;

    .line 18
    .line 19
    invoke-virtual {v0}, Landroid/widget/EditText;->getPaddingStart()I

    .line 20
    .line 21
    .line 22
    move-result v4

    .line 23
    const v5, 0x7f0706ef

    .line 24
    .line 25
    .line 26
    invoke-direct {p0, v2, v5, v4}, Lwfq;->o(ZII)I

    .line 27
    .line 28
    .line 29
    move-result v4

    .line 30
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 31
    .line 32
    .line 33
    move-result-object v1

    .line 34
    const v6, 0x7f0706ee

    .line 35
    .line 36
    .line 37
    invoke-virtual {v1, v6}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 38
    .line 39
    .line 40
    move-result v1

    .line 41
    const v6, 0x7f0706f0

    .line 42
    .line 43
    .line 44
    invoke-direct {p0, v2, v6, v1}, Lwfq;->o(ZII)I

    .line 45
    .line 46
    .line 47
    move-result v1

    .line 48
    invoke-virtual {v0}, Landroid/widget/EditText;->getPaddingEnd()I

    .line 49
    .line 50
    .line 51
    move-result v0

    .line 52
    invoke-direct {p0, v2, v5, v0}, Lwfq;->o(ZII)I

    .line 53
    .line 54
    .line 55
    move-result p0

    .line 56
    const/4 v0, 0x0

    .line 57
    invoke-virtual {v3, v4, v1, p0, v0}, Landroid/widget/LinearLayout;->setPaddingRelative(IIII)V

    .line 58
    .line 59
    .line 60
    :cond_0
    return-void
.end method

.method public final c()V
    .locals 0

    .line 1
    iget-object p0, p0, Lwfq;->c:Landroid/animation/Animator;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/animation/Animator;->cancel()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final d()V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lwfq;->f:Ljava/lang/CharSequence;

    .line 3
    .line 4
    invoke-virtual {p0}, Lwfq;->c()V

    .line 5
    .line 6
    .line 7
    iget v0, p0, Lwfq;->d:I

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    if-ne v0, v1, :cond_1

    .line 11
    .line 12
    iget-boolean v0, p0, Lwfq;->n:Z

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    iget-object v0, p0, Lwfq;->m:Ljava/lang/CharSequence;

    .line 17
    .line 18
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-nez v0, :cond_0

    .line 23
    .line 24
    const/4 v0, 0x2

    .line 25
    iput v0, p0, Lwfq;->e:I

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    const/4 v0, 0x0

    .line 29
    iput v0, p0, Lwfq;->e:I

    .line 30
    .line 31
    :cond_1
    :goto_0
    iget v0, p0, Lwfq;->d:I

    .line 32
    .line 33
    iget v1, p0, Lwfq;->e:I

    .line 34
    .line 35
    iget-object v2, p0, Lwfq;->h:Landroid/widget/TextView;

    .line 36
    .line 37
    const-string v3, ""

    .line 38
    .line 39
    invoke-virtual {p0, v2, v3}, Lwfq;->m(Landroid/widget/TextView;Ljava/lang/CharSequence;)Z

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    invoke-virtual {p0, v0, v1, v2}, Lwfq;->l(IIZ)V

    .line 44
    .line 45
    .line 46
    return-void
.end method

.method public final e(Landroid/widget/TextView;I)V
    .locals 1

    .line 1
    iget-object v0, p0, Lwfq;->x:Landroid/widget/LinearLayout;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-static {p2}, Lwfq;->n(I)Z

    .line 6
    .line 7
    .line 8
    move-result p2

    .line 9
    if-eqz p2, :cond_0

    .line 10
    .line 11
    iget-object p2, p0, Lwfq;->z:Landroid/widget/FrameLayout;

    .line 12
    .line 13
    if-eqz p2, :cond_0

    .line 14
    .line 15
    invoke-virtual {p2, p1}, Landroid/widget/FrameLayout;->removeView(Landroid/view/View;)V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    invoke-virtual {v0, p1}, Landroid/widget/LinearLayout;->removeView(Landroid/view/View;)V

    .line 20
    .line 21
    .line 22
    :goto_0
    iget p1, p0, Lwfq;->y:I

    .line 23
    .line 24
    add-int/lit8 p1, p1, -0x1

    .line 25
    .line 26
    iput p1, p0, Lwfq;->y:I

    .line 27
    .line 28
    iget-object p0, p0, Lwfq;->x:Landroid/widget/LinearLayout;

    .line 29
    .line 30
    if-nez p1, :cond_1

    .line 31
    .line 32
    const/16 p1, 0x8

    .line 33
    .line 34
    invoke-virtual {p0, p1}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 35
    .line 36
    .line 37
    :cond_1
    return-void
.end method

.method public final f(I)V
    .locals 0

    .line 1
    iput p1, p0, Lwfq;->j:I

    .line 2
    .line 3
    iget-object p0, p0, Lwfq;->h:Landroid/widget/TextView;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setAccessibilityLiveRegion(I)V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final g(Ljava/lang/CharSequence;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lwfq;->i:Ljava/lang/CharSequence;

    .line 2
    .line 3
    iget-object p0, p0, Lwfq;->h:Landroid/widget/TextView;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final h(I)V
    .locals 1

    .line 1
    iput p1, p0, Lwfq;->k:I

    .line 2
    .line 3
    iget-object v0, p0, Lwfq;->h:Landroid/widget/TextView;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lwfq;->b:Lcom/google/android/material/textfield/TextInputLayout;

    .line 8
    .line 9
    invoke-virtual {p0, v0, p1}, Lcom/google/android/material/textfield/TextInputLayout;->t(Landroid/widget/TextView;I)V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final i(Landroid/content/res/ColorStateList;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lwfq;->l:Landroid/content/res/ColorStateList;

    .line 2
    .line 3
    iget-object p0, p0, Lwfq;->h:Landroid/widget/TextView;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setTextColor(Landroid/content/res/ColorStateList;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final j(I)V
    .locals 0

    .line 1
    iput p1, p0, Lwfq;->p:I

    .line 2
    .line 3
    iget-object p0, p0, Lwfq;->o:Landroid/widget/TextView;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setTextAppearance(I)V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final k(Landroid/content/res/ColorStateList;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lwfq;->q:Landroid/content/res/ColorStateList;

    .line 2
    .line 3
    iget-object p0, p0, Lwfq;->o:Landroid/widget/TextView;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setTextColor(Landroid/content/res/ColorStateList;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final l(IIZ)V
    .locals 9

    .line 1
    if-eq p1, p2, :cond_4

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p3, :cond_0

    .line 5
    .line 6
    new-instance v1, Landroid/animation/AnimatorSet;

    .line 7
    .line 8
    invoke-direct {v1}, Landroid/animation/AnimatorSet;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object v1, p0, Lwfq;->c:Landroid/animation/Animator;

    .line 12
    .line 13
    new-instance v3, Ljava/util/ArrayList;

    .line 14
    .line 15
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 16
    .line 17
    .line 18
    iget-boolean v4, p0, Lwfq;->n:Z

    .line 19
    .line 20
    iget-object v5, p0, Lwfq;->o:Landroid/widget/TextView;

    .line 21
    .line 22
    const/4 v6, 0x2

    .line 23
    move-object v2, p0

    .line 24
    move v7, p1

    .line 25
    move v8, p2

    .line 26
    invoke-direct/range {v2 .. v8}, Lwfq;->q(Ljava/util/List;ZLandroid/widget/TextView;III)V

    .line 27
    .line 28
    .line 29
    iget-boolean v4, v2, Lwfq;->g:Z

    .line 30
    .line 31
    iget-object v5, v2, Lwfq;->h:Landroid/widget/TextView;

    .line 32
    .line 33
    const/4 v6, 0x1

    .line 34
    invoke-direct/range {v2 .. v8}, Lwfq;->q(Ljava/util/List;ZLandroid/widget/TextView;III)V

    .line 35
    .line 36
    .line 37
    invoke-static {v1, v3}, Lvxv;->m(Landroid/animation/AnimatorSet;Ljava/util/List;)V

    .line 38
    .line 39
    .line 40
    invoke-direct {v2, v7}, Lwfq;->p(I)Landroid/widget/TextView;

    .line 41
    .line 42
    .line 43
    move-result-object v5

    .line 44
    move v6, v7

    .line 45
    invoke-direct {v2, v8}, Lwfq;->p(I)Landroid/widget/TextView;

    .line 46
    .line 47
    .line 48
    move-result-object v7

    .line 49
    move-object v3, v2

    .line 50
    new-instance v2, Lwfp;

    .line 51
    .line 52
    move v4, v8

    .line 53
    invoke-direct/range {v2 .. v7}, Lwfp;-><init>(Lwfq;ILandroid/widget/TextView;ILandroid/widget/TextView;)V

    .line 54
    .line 55
    .line 56
    move-object p0, v2

    .line 57
    move-object v2, v3

    .line 58
    invoke-virtual {v1, p0}, Landroid/animation/AnimatorSet;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 59
    .line 60
    .line 61
    invoke-virtual {v1}, Landroid/animation/AnimatorSet;->start()V

    .line 62
    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_0
    move-object v2, p0

    .line 66
    move v7, p1

    .line 67
    move v8, p2

    .line 68
    if-eq v7, v8, :cond_3

    .line 69
    .line 70
    if-eqz v8, :cond_1

    .line 71
    .line 72
    invoke-direct {v2, v8}, Lwfq;->p(I)Landroid/widget/TextView;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    if-eqz p0, :cond_1

    .line 77
    .line 78
    invoke-virtual {p0, v0}, Landroid/widget/TextView;->setVisibility(I)V

    .line 79
    .line 80
    .line 81
    const/high16 p1, 0x3f800000    # 1.0f

    .line 82
    .line 83
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setAlpha(F)V

    .line 84
    .line 85
    .line 86
    :cond_1
    if-eqz v7, :cond_2

    .line 87
    .line 88
    invoke-direct {v2, v7}, Lwfq;->p(I)Landroid/widget/TextView;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    if-eqz p0, :cond_2

    .line 93
    .line 94
    const/4 p1, 0x4

    .line 95
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setVisibility(I)V

    .line 96
    .line 97
    .line 98
    const/4 p1, 0x1

    .line 99
    if-ne v7, p1, :cond_2

    .line 100
    .line 101
    const/4 p1, 0x0

    .line 102
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 103
    .line 104
    .line 105
    :cond_2
    iput v8, v2, Lwfq;->d:I

    .line 106
    .line 107
    :cond_3
    :goto_0
    iget-object p0, v2, Lwfq;->b:Lcom/google/android/material/textfield/TextInputLayout;

    .line 108
    .line 109
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->v()V

    .line 110
    .line 111
    .line 112
    invoke-virtual {p0, p3, v0}, Lcom/google/android/material/textfield/TextInputLayout;->x(ZZ)V

    .line 113
    .line 114
    .line 115
    invoke-virtual {p0}, Lcom/google/android/material/textfield/TextInputLayout;->z()V

    .line 116
    .line 117
    .line 118
    :cond_4
    return-void
.end method

.method public final m(Landroid/widget/TextView;Ljava/lang/CharSequence;)Z
    .locals 3

    .line 1
    iget-object v0, p0, Lwfq;->b:Lcom/google/android/material/textfield/TextInputLayout;

    .line 2
    .line 3
    invoke-virtual {v0}, Lcom/google/android/material/textfield/TextInputLayout;->isLaidOut()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    if-eqz v1, :cond_1

    .line 9
    .line 10
    invoke-virtual {v0}, Lcom/google/android/material/textfield/TextInputLayout;->isEnabled()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    iget v0, p0, Lwfq;->e:I

    .line 17
    .line 18
    iget p0, p0, Lwfq;->d:I

    .line 19
    .line 20
    const/4 v1, 0x1

    .line 21
    if-ne v0, p0, :cond_0

    .line 22
    .line 23
    if-eqz p1, :cond_0

    .line 24
    .line 25
    invoke-virtual {p1}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    invoke-static {p0, p2}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    if-nez p0, :cond_1

    .line 34
    .line 35
    :cond_0
    move v2, v1

    .line 36
    :cond_1
    return v2
.end method
