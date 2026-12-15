.class public abstract Lpta;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic ae:I

.field protected static final p:Landroid/view/View$OnHoverListener;


# instance fields
.field protected final A:Lpsx;

.field protected final B:Lqxf;

.field protected final C:Lqhw;

.field public final D:Lptd;

.field protected final E:Landroid/graphics/Rect;

.field protected final F:I

.field protected final G:Lwsj;

.field public H:Landroid/view/View;

.field protected final I:[I

.field protected J:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

.field protected K:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

.field protected L:I

.field public M:Landroid/view/View;

.field protected N:Landroid/view/View;

.field protected O:Landroid/view/View;

.field protected P:Landroid/view/View;

.field protected Q:Landroid/view/View;

.field public R:Landroid/view/View;

.field public S:Landroid/view/View;

.field public T:Landroid/view/View;

.field public U:Landroid/view/View;

.field protected V:Landroid/view/View;

.field protected W:Landroid/view/View;

.field protected X:Landroid/view/View;

.field protected Y:Z

.field Z:I

.field private final a:Z

.field protected final aa:Z

.field protected final ab:Ljava/lang/Runnable;

.field protected final ac:Landroid/view/View$OnTouchListener;

.field protected final ad:Landroid/view/View$OnLayoutChangeListener;

.field private final b:Z

.field protected final q:I

.field protected final r:I

.field protected final s:I

.field protected final t:I

.field protected final u:I

.field protected final v:Landroid/graphics/Rect;

.field protected final w:Landroid/content/Context;

.field final x:I

.field final y:I

.field public z:Landroid/view/View;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lfrf;

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    invoke-direct {v0, v1}, Lfrf;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lpta;->p:Landroid/view/View$OnHoverListener;

    .line 8
    .line 9
    return-void
.end method

.method protected constructor <init>(Lpsz;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/graphics/Rect;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lpta;->v:Landroid/graphics/Rect;

    .line 10
    .line 11
    new-instance v1, Landroid/graphics/Rect;

    .line 12
    .line 13
    invoke-direct {v1}, Landroid/graphics/Rect;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v1, p0, Lpta;->E:Landroid/graphics/Rect;

    .line 17
    .line 18
    const/4 v1, 0x2

    .line 19
    new-array v2, v1, [I

    .line 20
    .line 21
    iput-object v2, p0, Lpta;->I:[I

    .line 22
    .line 23
    const/4 v2, -0x1

    .line 24
    iput v2, p0, Lpta;->Z:I

    .line 25
    .line 26
    new-instance v2, Lpog;

    .line 27
    .line 28
    const/16 v3, 0x12

    .line 29
    .line 30
    invoke-direct {v2, p0, v3}, Lpog;-><init>(Ljava/lang/Object;I)V

    .line 31
    .line 32
    .line 33
    iput-object v2, p0, Lpta;->ab:Ljava/lang/Runnable;

    .line 34
    .line 35
    new-instance v2, Leyp;

    .line 36
    .line 37
    const/16 v3, 0xe

    .line 38
    .line 39
    invoke-direct {v2, p0, v3}, Leyp;-><init>(Ljava/lang/Object;I)V

    .line 40
    .line 41
    .line 42
    iput-object v2, p0, Lpta;->ac:Landroid/view/View$OnTouchListener;

    .line 43
    .line 44
    new-instance v2, Lprt;

    .line 45
    .line 46
    invoke-direct {v2, p0, v1}, Lprt;-><init>(Lpta;I)V

    .line 47
    .line 48
    .line 49
    iput-object v2, p0, Lpta;->ad:Landroid/view/View$OnLayoutChangeListener;

    .line 50
    .line 51
    iget-object v1, p1, Lpsz;->p:Landroid/content/Context;

    .line 52
    .line 53
    iput-object v1, p0, Lpta;->w:Landroid/content/Context;

    .line 54
    .line 55
    iget-boolean v1, p1, Lpsz;->a:Z

    .line 56
    .line 57
    iput-boolean v1, p0, Lpta;->a:Z

    .line 58
    .line 59
    iget v1, p1, Lpsz;->b:I

    .line 60
    .line 61
    iput v1, p0, Lpta;->q:I

    .line 62
    .line 63
    iget v1, p1, Lpsz;->c:I

    .line 64
    .line 65
    iput v1, p0, Lpta;->r:I

    .line 66
    .line 67
    iget v1, p1, Lpsz;->d:I

    .line 68
    .line 69
    iput v1, p0, Lpta;->s:I

    .line 70
    .line 71
    iget v1, p1, Lpsz;->e:I

    .line 72
    .line 73
    iput v1, p0, Lpta;->t:I

    .line 74
    .line 75
    iget v1, p1, Lpsz;->f:I

    .line 76
    .line 77
    iput v1, p0, Lpta;->u:I

    .line 78
    .line 79
    iget-boolean v1, p1, Lpsz;->g:Z

    .line 80
    .line 81
    iput-boolean v1, p0, Lpta;->b:Z

    .line 82
    .line 83
    iget-object v1, p1, Lpsz;->k:Landroid/graphics/Rect;

    .line 84
    .line 85
    invoke-virtual {v0, v1}, Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V

    .line 86
    .line 87
    .line 88
    iget-object v0, p1, Lpsz;->m:Landroid/view/View;

    .line 89
    .line 90
    iput-object v0, p0, Lpta;->z:Landroid/view/View;

    .line 91
    .line 92
    iget-object v0, p1, Lpsz;->n:Lpsx;

    .line 93
    .line 94
    iput-object v0, p0, Lpta;->A:Lpsx;

    .line 95
    .line 96
    iget-object v0, p1, Lpsz;->o:Lqxf;

    .line 97
    .line 98
    iput-object v0, p0, Lpta;->B:Lqxf;

    .line 99
    .line 100
    iget-object v0, p1, Lpsz;->q:Lqhw;

    .line 101
    .line 102
    iput-object v0, p0, Lpta;->C:Lqhw;

    .line 103
    .line 104
    iget-object v0, p1, Lpsz;->r:Lptd;

    .line 105
    .line 106
    iput-object v0, p0, Lpta;->D:Lptd;

    .line 107
    .line 108
    iget-object v0, p1, Lpsz;->l:Lpnt;

    .line 109
    .line 110
    sget-object v1, Lqgi;->a:Lqgi;

    .line 111
    .line 112
    invoke-static {v1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 113
    .line 114
    .line 115
    move-result-object v1

    .line 116
    const/4 v2, 0x0

    .line 117
    invoke-interface {v0, v1, v2}, Lpnt;->c(Ljava/lang/Iterable;Z)I

    .line 118
    .line 119
    .line 120
    move-result v0

    .line 121
    iput v0, p0, Lpta;->x:I

    .line 122
    .line 123
    iget-object v0, p1, Lpsz;->l:Lpnt;

    .line 124
    .line 125
    sget-object v1, Lqgi;->b:Lqgi;

    .line 126
    .line 127
    invoke-static {v1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 128
    .line 129
    .line 130
    move-result-object v1

    .line 131
    invoke-interface {v0, v1, v2}, Lpnt;->c(Ljava/lang/Iterable;Z)I

    .line 132
    .line 133
    .line 134
    move-result v0

    .line 135
    iput v0, p0, Lpta;->y:I

    .line 136
    .line 137
    iget-object v0, p1, Lpsz;->p:Landroid/content/Context;

    .line 138
    .line 139
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 140
    .line 141
    .line 142
    move-result-object v0

    .line 143
    const v1, 0x7f0703c6

    .line 144
    .line 145
    .line 146
    invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 147
    .line 148
    .line 149
    move-result v0

    .line 150
    iput v0, p0, Lpta;->F:I

    .line 151
    .line 152
    iget-object v0, p1, Lpsz;->s:Lwsj;

    .line 153
    .line 154
    iput-object v0, p0, Lpta;->G:Lwsj;

    .line 155
    .line 156
    iget-boolean p1, p1, Lpsz;->t:Z

    .line 157
    .line 158
    iput-boolean p1, p0, Lpta;->aa:Z

    .line 159
    .line 160
    return-void
.end method

.method protected static G(Landroid/view/View;Z)V
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Landroid/view/View;->setActivated(Z)V

    .line 4
    .line 5
    .line 6
    :cond_0
    return-void
.end method


# virtual methods
.method protected final A(Z)V
    .locals 3

    .line 1
    iget-object v0, p0, Lpta;->w:Landroid/content/Context;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    sget-boolean v1, Lmqs;->a:Z

    .line 6
    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    iget-object v1, p0, Lpta;->J:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 10
    .line 11
    if-eqz v1, :cond_1

    .line 12
    .line 13
    const/4 v2, 0x1

    .line 14
    invoke-virtual {v1, v2}, Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;->setAccessibilityLiveRegion(I)V

    .line 15
    .line 16
    .line 17
    iget-object v1, p0, Lpta;->J:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 18
    .line 19
    iget-object p0, p0, Lpta;->G:Lwsj;

    .line 20
    .line 21
    if-eqz p1, :cond_0

    .line 22
    .line 23
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lmrd;

    .line 28
    .line 29
    const p1, 0x7f140d0d

    .line 30
    .line 31
    .line 32
    invoke-virtual {v0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    invoke-interface {p0, p1}, Lmrd;->b(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :cond_0
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    check-cast p0, Lmrd;

    .line 46
    .line 47
    const p1, 0x7f140392

    .line 48
    .line 49
    .line 50
    invoke-virtual {v0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    invoke-interface {p0, p1}, Lmrd;->b(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    :goto_0
    invoke-virtual {v1, p0}, Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 59
    .line 60
    .line 61
    :cond_1
    return-void
.end method

.method final B(IIIIIZ)V
    .locals 6

    .line 1
    int-to-float p2, p2

    .line 2
    const/high16 v0, 0x3f800000    # 1.0f

    .line 3
    .line 4
    if-eqz p6, :cond_0

    .line 5
    .line 6
    iget v1, p0, Lpta;->y:I

    .line 7
    .line 8
    iget v2, p0, Lpta;->x:I

    .line 9
    .line 10
    int-to-float v3, p1

    .line 11
    int-to-float p3, p3

    .line 12
    add-int/2addr v2, v1

    .line 13
    int-to-float v1, v2

    .line 14
    div-float v1, p2, v1

    .line 15
    .line 16
    div-float/2addr v3, p3

    .line 17
    invoke-static {v3, v1}, Ljava/lang/Math;->min(FF)F

    .line 18
    .line 19
    .line 20
    move-result p3

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    move p3, v0

    .line 23
    :goto_0
    iget-boolean v1, p0, Lpta;->b:Z

    .line 24
    .line 25
    if-nez v1, :cond_1

    .line 26
    .line 27
    float-to-double v0, p3

    .line 28
    invoke-static {v0, v1}, Ljava/lang/Math;->sqrt(D)D

    .line 29
    .line 30
    .line 31
    move-result-wide v0

    .line 32
    double-to-float v0, v0

    .line 33
    :cond_1
    iget v1, p0, Lpta;->x:I

    .line 34
    .line 35
    iget v2, p0, Lpta;->y:I

    .line 36
    .line 37
    int-to-float v2, v2

    .line 38
    mul-float/2addr v2, p3

    .line 39
    iget-object v3, p0, Lpta;->z:Landroid/view/View;

    .line 40
    .line 41
    const v4, 0x7f0b05df

    .line 42
    .line 43
    .line 44
    invoke-virtual {v3, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 45
    .line 46
    .line 47
    move-result-object v3

    .line 48
    if-eqz v3, :cond_2

    .line 49
    .line 50
    invoke-virtual {v3}, Landroid/view/View;->isShown()Z

    .line 51
    .line 52
    .line 53
    move-result v3

    .line 54
    if-eqz v3, :cond_2

    .line 55
    .line 56
    int-to-float v1, v1

    .line 57
    mul-float/2addr v1, v0

    .line 58
    sub-float/2addr p2, v1

    .line 59
    :cond_2
    div-float v3, p2, v2

    .line 60
    .line 61
    iget-object v0, p0, Lpta;->D:Lptd;

    .line 62
    .line 63
    const/4 p0, 0x1

    .line 64
    if-eq p0, p6, :cond_3

    .line 65
    .line 66
    const/high16 p3, -0x40800000    # -1.0f

    .line 67
    .line 68
    :cond_3
    move v1, p1

    .line 69
    move v2, p3

    .line 70
    move v4, p4

    .line 71
    move v5, p5

    .line 72
    invoke-interface/range {v0 .. v5}, Lptd;->ix(IFFII)V

    .line 73
    .line 74
    .line 75
    return-void
.end method

.method public final C()V
    .locals 2

    .line 1
    iget-object v0, p0, Lpta;->z:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    invoke-virtual {v0, v1}, Landroid/view/View;->setImportantForAccessibility(I)V

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Lpta;->z:Landroid/view/View;

    .line 10
    .line 11
    iget-object p0, p0, Lpta;->ad:Landroid/view/View$OnLayoutChangeListener;

    .line 12
    .line 13
    invoke-virtual {v0, p0}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final D()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lpta;->Y:Z

    .line 3
    .line 4
    invoke-virtual {p0}, Lpta;->C()V

    .line 5
    .line 6
    .line 7
    iget-object v1, p0, Lpta;->M:Landroid/view/View;

    .line 8
    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    iget-object v2, p0, Lpta;->ab:Ljava/lang/Runnable;

    .line 12
    .line 13
    invoke-virtual {v1, v2}, Landroid/view/View;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 14
    .line 15
    .line 16
    :cond_0
    iget-object p0, p0, Lpta;->H:Landroid/view/View;

    .line 17
    .line 18
    if-eqz p0, :cond_1

    .line 19
    .line 20
    invoke-static {p0, v0}, Ltrw;->z(Landroid/view/View;Z)V

    .line 21
    .line 22
    .line 23
    :cond_1
    return-void
.end method

.method protected final E(II)V
    .locals 3

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x1d

    .line 4
    .line 5
    if-lt v0, v1, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lpta;->z:Landroid/view/View;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    new-instance v0, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 14
    .line 15
    .line 16
    new-instance v1, Landroid/graphics/Rect;

    .line 17
    .line 18
    invoke-direct {v1}, Landroid/graphics/Rect;-><init>()V

    .line 19
    .line 20
    .line 21
    neg-int v2, p2

    .line 22
    iput v2, v1, Landroid/graphics/Rect;->left:I

    .line 23
    .line 24
    iget-object v2, p0, Lpta;->z:Landroid/view/View;

    .line 25
    .line 26
    invoke-virtual {v2}, Landroid/view/View;->getWidth()I

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    add-int/2addr v2, p2

    .line 31
    iput v2, v1, Landroid/graphics/Rect;->right:I

    .line 32
    .line 33
    neg-int p2, p1

    .line 34
    iput p2, v1, Landroid/graphics/Rect;->top:I

    .line 35
    .line 36
    iget-object p2, p0, Lpta;->z:Landroid/view/View;

    .line 37
    .line 38
    invoke-virtual {p2}, Landroid/view/View;->getHeight()I

    .line 39
    .line 40
    .line 41
    move-result p2

    .line 42
    add-int/2addr p2, p1

    .line 43
    iput p2, v1, Landroid/graphics/Rect;->bottom:I

    .line 44
    .line 45
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    iget-object p0, p0, Lpta;->M:Landroid/view/View;

    .line 49
    .line 50
    invoke-static {p0, v0}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/View;Ljava/util/List;)V

    .line 51
    .line 52
    .line 53
    :cond_0
    return-void
.end method

.method protected final F(Landroid/view/View;Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;)V
    .locals 2

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    new-instance v0, Landroid/graphics/Rect;

    .line 4
    .line 5
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 6
    .line 7
    .line 8
    invoke-static {p1, p2, v0}, Ltrw;->G(Landroid/view/View;Landroid/view/View;Landroid/graphics/Rect;)V

    .line 9
    .line 10
    .line 11
    iget v1, v0, Landroid/graphics/Rect;->left:I

    .line 12
    .line 13
    iget p0, p0, Lpta;->F:I

    .line 14
    .line 15
    sub-int/2addr v1, p0

    .line 16
    iput v1, v0, Landroid/graphics/Rect;->left:I

    .line 17
    .line 18
    iget v1, v0, Landroid/graphics/Rect;->top:I

    .line 19
    .line 20
    sub-int/2addr v1, p0

    .line 21
    iput v1, v0, Landroid/graphics/Rect;->top:I

    .line 22
    .line 23
    iget v1, v0, Landroid/graphics/Rect;->right:I

    .line 24
    .line 25
    add-int/2addr v1, p0

    .line 26
    iput v1, v0, Landroid/graphics/Rect;->right:I

    .line 27
    .line 28
    iget v1, v0, Landroid/graphics/Rect;->bottom:I

    .line 29
    .line 30
    add-int/2addr v1, p0

    .line 31
    iput v1, v0, Landroid/graphics/Rect;->bottom:I

    .line 32
    .line 33
    invoke-virtual {p2, v0, p1}, Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;->a(Landroid/graphics/Rect;Landroid/view/View;)V

    .line 34
    .line 35
    .line 36
    :cond_0
    return-void
.end method

.method public final H()V
    .locals 3

    .line 1
    iget-object v0, p0, Lpta;->z:Landroid/view/View;

    .line 2
    .line 3
    iget-object v1, p0, Lpta;->ad:Landroid/view/View$OnLayoutChangeListener;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Landroid/view/View;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lpta;->z:Landroid/view/View;

    .line 9
    .line 10
    const/16 v1, 0x80

    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    invoke-virtual {v0, v1, v2}, Landroid/view/View;->performAccessibilityAction(ILandroid/os/Bundle;)Z

    .line 14
    .line 15
    .line 16
    iget-boolean v0, p0, Lpta;->a:Z

    .line 17
    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    iget-object p0, p0, Lpta;->z:Landroid/view/View;

    .line 21
    .line 22
    const/4 v0, 0x4

    .line 23
    invoke-virtual {p0, v0}, Landroid/view/View;->setImportantForAccessibility(I)V

    .line 24
    .line 25
    .line 26
    :cond_0
    return-void
.end method

.method public final I()V
    .locals 4

    .line 1
    iget-object v0, p0, Lpta;->z:Landroid/view/View;

    .line 2
    .line 3
    iget-object v1, p0, Lpta;->E:Landroid/graphics/Rect;

    .line 4
    .line 5
    invoke-static {v0, v1}, Ltrw;->H(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 6
    .line 7
    .line 8
    iget v0, v1, Landroid/graphics/Rect;->left:I

    .line 9
    .line 10
    iget-object v2, p0, Lpta;->A:Lpsx;

    .line 11
    .line 12
    iget-object v3, v2, Lpsx;->a:Lwsj;

    .line 13
    .line 14
    invoke-interface {v3}, Lwsj;->get()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v3

    .line 18
    check-cast v3, Ljava/lang/Integer;

    .line 19
    .line 20
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 21
    .line 22
    .line 23
    move-result v3

    .line 24
    add-int/2addr v0, v3

    .line 25
    iput v0, v1, Landroid/graphics/Rect;->left:I

    .line 26
    .line 27
    iget v0, v1, Landroid/graphics/Rect;->right:I

    .line 28
    .line 29
    iget-object v2, v2, Lpsx;->b:Lwsj;

    .line 30
    .line 31
    invoke-interface {v2}, Lwsj;->get()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    check-cast v2, Ljava/lang/Integer;

    .line 36
    .line 37
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 38
    .line 39
    .line 40
    move-result v2

    .line 41
    sub-int/2addr v0, v2

    .line 42
    iput v0, v1, Landroid/graphics/Rect;->right:I

    .line 43
    .line 44
    iget v0, v1, Landroid/graphics/Rect;->top:I

    .line 45
    .line 46
    invoke-virtual {p0, v0}, Lpta;->J(I)V

    .line 47
    .line 48
    .line 49
    return-void
.end method

.method public final J(I)V
    .locals 1

    .line 1
    iget-object v0, p0, Lpta;->J:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lpta;->z(I)I

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    iput p1, p0, Lpta;->L:I

    .line 10
    .line 11
    int-to-float p0, p1

    .line 12
    invoke-virtual {v0, p0}, Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;->setY(F)V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method protected abstract b()I
.end method

.method protected abstract c(II)Landroid/view/View$OnTouchListener;
.end method

.method protected d()Landroid/view/View$OnTouchListener;
    .locals 0

    .line 1
    iget-object p0, p0, Lpta;->ac:Landroid/view/View$OnTouchListener;

    .line 2
    .line 3
    return-object p0
.end method

.method protected abstract e()Lpud;
.end method

.method public k()V
    .locals 3

    .line 1
    iget-object v0, p0, Lpta;->B:Lqxf;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lpta;->H:Landroid/view/View;

    .line 6
    .line 7
    invoke-interface {v0, v1}, Lqxf;->A(Landroid/view/View;)Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-virtual {p0, v1}, Lpta;->A(Z)V

    .line 15
    .line 16
    .line 17
    iget-object p0, p0, Lpta;->H:Landroid/view/View;

    .line 18
    .line 19
    const/4 v1, 0x0

    .line 20
    const/4 v2, 0x1

    .line 21
    invoke-interface {v0, p0, v1, v2}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 22
    .line 23
    .line 24
    :cond_0
    return-void
.end method

.method protected l()V
    .locals 2

    .line 1
    iget-object v0, p0, Lpta;->J:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;->b()V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lpta;->U:Landroid/view/View;

    .line 9
    .line 10
    iget-object v1, p0, Lpta;->J:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 11
    .line 12
    invoke-virtual {p0, v0, v1}, Lpta;->F(Landroid/view/View;Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;)V

    .line 13
    .line 14
    .line 15
    iget-object v0, p0, Lpta;->S:Landroid/view/View;

    .line 16
    .line 17
    iget-object v1, p0, Lpta;->J:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 18
    .line 19
    invoke-virtual {p0, v0, v1}, Lpta;->F(Landroid/view/View;Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;)V

    .line 20
    .line 21
    .line 22
    iget-object v0, p0, Lpta;->T:Landroid/view/View;

    .line 23
    .line 24
    iget-object v1, p0, Lpta;->J:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 25
    .line 26
    invoke-virtual {p0, v0, v1}, Lpta;->F(Landroid/view/View;Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;)V

    .line 27
    .line 28
    .line 29
    iget-object v0, p0, Lpta;->R:Landroid/view/View;

    .line 30
    .line 31
    iget-object v1, p0, Lpta;->J:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 32
    .line 33
    invoke-virtual {p0, v0, v1}, Lpta;->F(Landroid/view/View;Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;)V

    .line 34
    .line 35
    .line 36
    iget-object v0, p0, Lpta;->N:Landroid/view/View;

    .line 37
    .line 38
    iget-object v1, p0, Lpta;->J:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 39
    .line 40
    invoke-virtual {p0, v0, v1}, Lpta;->F(Landroid/view/View;Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;)V

    .line 41
    .line 42
    .line 43
    iget-object v0, p0, Lpta;->P:Landroid/view/View;

    .line 44
    .line 45
    iget-object v1, p0, Lpta;->J:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 46
    .line 47
    invoke-virtual {p0, v0, v1}, Lpta;->F(Landroid/view/View;Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;)V

    .line 48
    .line 49
    .line 50
    iget-object v0, p0, Lpta;->O:Landroid/view/View;

    .line 51
    .line 52
    iget-object v1, p0, Lpta;->J:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 53
    .line 54
    invoke-virtual {p0, v0, v1}, Lpta;->F(Landroid/view/View;Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;)V

    .line 55
    .line 56
    .line 57
    iget-object v0, p0, Lpta;->Q:Landroid/view/View;

    .line 58
    .line 59
    iget-object v1, p0, Lpta;->J:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 60
    .line 61
    invoke-virtual {p0, v0, v1}, Lpta;->F(Landroid/view/View;Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;)V

    .line 62
    .line 63
    .line 64
    :cond_0
    iget-object v0, p0, Lpta;->K:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 65
    .line 66
    if-eqz v0, :cond_1

    .line 67
    .line 68
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;->b()V

    .line 69
    .line 70
    .line 71
    iget-object v0, p0, Lpta;->U:Landroid/view/View;

    .line 72
    .line 73
    iget-object v1, p0, Lpta;->K:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 74
    .line 75
    invoke-virtual {p0, v0, v1}, Lpta;->F(Landroid/view/View;Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;)V

    .line 76
    .line 77
    .line 78
    iget-object v0, p0, Lpta;->S:Landroid/view/View;

    .line 79
    .line 80
    iget-object v1, p0, Lpta;->K:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 81
    .line 82
    invoke-virtual {p0, v0, v1}, Lpta;->F(Landroid/view/View;Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;)V

    .line 83
    .line 84
    .line 85
    iget-object v0, p0, Lpta;->T:Landroid/view/View;

    .line 86
    .line 87
    iget-object v1, p0, Lpta;->K:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 88
    .line 89
    invoke-virtual {p0, v0, v1}, Lpta;->F(Landroid/view/View;Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;)V

    .line 90
    .line 91
    .line 92
    iget-object v0, p0, Lpta;->R:Landroid/view/View;

    .line 93
    .line 94
    iget-object v1, p0, Lpta;->K:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 95
    .line 96
    invoke-virtual {p0, v0, v1}, Lpta;->F(Landroid/view/View;Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;)V

    .line 97
    .line 98
    .line 99
    iget-object v0, p0, Lpta;->N:Landroid/view/View;

    .line 100
    .line 101
    iget-object v1, p0, Lpta;->K:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 102
    .line 103
    invoke-virtual {p0, v0, v1}, Lpta;->F(Landroid/view/View;Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;)V

    .line 104
    .line 105
    .line 106
    iget-object v0, p0, Lpta;->P:Landroid/view/View;

    .line 107
    .line 108
    iget-object v1, p0, Lpta;->K:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 109
    .line 110
    invoke-virtual {p0, v0, v1}, Lpta;->F(Landroid/view/View;Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;)V

    .line 111
    .line 112
    .line 113
    iget-object v0, p0, Lpta;->O:Landroid/view/View;

    .line 114
    .line 115
    iget-object v1, p0, Lpta;->K:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 116
    .line 117
    invoke-virtual {p0, v0, v1}, Lpta;->F(Landroid/view/View;Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;)V

    .line 118
    .line 119
    .line 120
    iget-object v0, p0, Lpta;->Q:Landroid/view/View;

    .line 121
    .line 122
    iget-object v1, p0, Lpta;->K:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 123
    .line 124
    invoke-virtual {p0, v0, v1}, Lpta;->F(Landroid/view/View;Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;)V

    .line 125
    .line 126
    .line 127
    :cond_1
    return-void
.end method

.method protected m(Landroid/content/Context;)V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lpta;->b()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget-object v1, p0, Lpta;->B:Lqxf;

    .line 6
    .line 7
    invoke-interface {v1, p1, v0}, Lqxf;->d(Landroid/content/Context;I)Landroid/view/View;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    iput-object p1, p0, Lpta;->H:Landroid/view/View;

    .line 12
    .line 13
    const v0, 0x7f0b05c3

    .line 14
    .line 15
    .line 16
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    check-cast p1, Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 21
    .line 22
    iput-object p1, p0, Lpta;->J:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 23
    .line 24
    iget-object p1, p0, Lpta;->H:Landroid/view/View;

    .line 25
    .line 26
    const v0, 0x7f0b05c4

    .line 27
    .line 28
    .line 29
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    check-cast p1, Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 34
    .line 35
    iput-object p1, p0, Lpta;->K:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 36
    .line 37
    iget-object p1, p0, Lpta;->H:Landroid/view/View;

    .line 38
    .line 39
    const v0, 0x7f0b05c5

    .line 40
    .line 41
    .line 42
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    iput-object p1, p0, Lpta;->M:Landroid/view/View;

    .line 47
    .line 48
    const v0, 0x7f0b023c

    .line 49
    .line 50
    .line 51
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    iput-object p1, p0, Lpta;->V:Landroid/view/View;

    .line 56
    .line 57
    iget-object p1, p0, Lpta;->M:Landroid/view/View;

    .line 58
    .line 59
    const v0, 0x7f0b0662

    .line 60
    .line 61
    .line 62
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    iput-object p1, p0, Lpta;->W:Landroid/view/View;

    .line 67
    .line 68
    iget-object p1, p0, Lpta;->M:Landroid/view/View;

    .line 69
    .line 70
    const v0, 0x7f0b0769

    .line 71
    .line 72
    .line 73
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    iput-object p1, p0, Lpta;->X:Landroid/view/View;

    .line 78
    .line 79
    iget-object p1, p0, Lpta;->M:Landroid/view/View;

    .line 80
    .line 81
    const v0, 0x7f0b05cb

    .line 82
    .line 83
    .line 84
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    iput-object p1, p0, Lpta;->N:Landroid/view/View;

    .line 89
    .line 90
    iget-object p1, p0, Lpta;->M:Landroid/view/View;

    .line 91
    .line 92
    const v0, 0x7f0b05cd

    .line 93
    .line 94
    .line 95
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    iput-object p1, p0, Lpta;->O:Landroid/view/View;

    .line 100
    .line 101
    iget-object p1, p0, Lpta;->M:Landroid/view/View;

    .line 102
    .line 103
    const v0, 0x7f0b05cc

    .line 104
    .line 105
    .line 106
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 107
    .line 108
    .line 109
    move-result-object p1

    .line 110
    iput-object p1, p0, Lpta;->P:Landroid/view/View;

    .line 111
    .line 112
    iget-object p1, p0, Lpta;->M:Landroid/view/View;

    .line 113
    .line 114
    const v0, 0x7f0b05ca

    .line 115
    .line 116
    .line 117
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 118
    .line 119
    .line 120
    move-result-object p1

    .line 121
    iput-object p1, p0, Lpta;->Q:Landroid/view/View;

    .line 122
    .line 123
    iget-object p1, p0, Lpta;->M:Landroid/view/View;

    .line 124
    .line 125
    const v0, 0x7f0b05c6

    .line 126
    .line 127
    .line 128
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 129
    .line 130
    .line 131
    move-result-object p1

    .line 132
    iput-object p1, p0, Lpta;->R:Landroid/view/View;

    .line 133
    .line 134
    iget-object p1, p0, Lpta;->M:Landroid/view/View;

    .line 135
    .line 136
    const v0, 0x7f0b05c7

    .line 137
    .line 138
    .line 139
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 140
    .line 141
    .line 142
    move-result-object p1

    .line 143
    iput-object p1, p0, Lpta;->S:Landroid/view/View;

    .line 144
    .line 145
    iget-object p1, p0, Lpta;->M:Landroid/view/View;

    .line 146
    .line 147
    const v0, 0x7f0b05c8

    .line 148
    .line 149
    .line 150
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 151
    .line 152
    .line 153
    move-result-object p1

    .line 154
    iput-object p1, p0, Lpta;->T:Landroid/view/View;

    .line 155
    .line 156
    iget-object p1, p0, Lpta;->M:Landroid/view/View;

    .line 157
    .line 158
    const v0, 0x7f0b05c9

    .line 159
    .line 160
    .line 161
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 162
    .line 163
    .line 164
    move-result-object p1

    .line 165
    iput-object p1, p0, Lpta;->U:Landroid/view/View;

    .line 166
    .line 167
    iget-boolean p1, p0, Lpta;->aa:Z

    .line 168
    .line 169
    const/4 v0, 0x1

    .line 170
    if-eqz p1, :cond_0

    .line 171
    .line 172
    iget-object p1, p0, Lpta;->H:Landroid/view/View;

    .line 173
    .line 174
    invoke-virtual {p1, v0}, Landroid/view/View;->setEnabled(Z)V

    .line 175
    .line 176
    .line 177
    iget-object p1, p0, Lpta;->H:Landroid/view/View;

    .line 178
    .line 179
    invoke-virtual {p0}, Lpta;->d()Landroid/view/View$OnTouchListener;

    .line 180
    .line 181
    .line 182
    move-result-object v1

    .line 183
    invoke-virtual {p1, v1}, Landroid/view/View;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 184
    .line 185
    .line 186
    :cond_0
    invoke-virtual {p0}, Lpta;->e()Lpud;

    .line 187
    .line 188
    .line 189
    move-result-object p1

    .line 190
    if-eqz p1, :cond_1

    .line 191
    .line 192
    iget-object v1, p0, Lpta;->M:Landroid/view/View;

    .line 193
    .line 194
    new-instance v2, Lpue;

    .line 195
    .line 196
    invoke-direct {v2, p1}, Lpue;-><init>(Lpud;)V

    .line 197
    .line 198
    .line 199
    invoke-virtual {v1, v2}, Landroid/view/View;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 200
    .line 201
    .line 202
    iget-object v1, p0, Lpta;->W:Landroid/view/View;

    .line 203
    .line 204
    if-eqz v1, :cond_1

    .line 205
    .line 206
    new-instance v2, Lpue;

    .line 207
    .line 208
    invoke-direct {v2, p1}, Lpue;-><init>(Lpud;)V

    .line 209
    .line 210
    .line 211
    invoke-virtual {v1, v2}, Landroid/view/View;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 212
    .line 213
    .line 214
    :cond_1
    iget-object p1, p0, Lpta;->J:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 215
    .line 216
    if-eqz p1, :cond_2

    .line 217
    .line 218
    sget-object v1, Lpta;->p:Landroid/view/View$OnHoverListener;

    .line 219
    .line 220
    invoke-virtual {p1, v1}, Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;->setOnHoverListener(Landroid/view/View$OnHoverListener;)V

    .line 221
    .line 222
    .line 223
    :cond_2
    iget-object p1, p0, Lpta;->K:Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;

    .line 224
    .line 225
    if-eqz p1, :cond_3

    .line 226
    .line 227
    sget-object v1, Lpta;->p:Landroid/view/View$OnHoverListener;

    .line 228
    .line 229
    invoke-virtual {p1, v1}, Lcom/google/android/libraries/inputmethod/keyboardmode/MultiTargetTouchDelegateView;->setOnHoverListener(Landroid/view/View$OnHoverListener;)V

    .line 230
    .line 231
    .line 232
    :cond_3
    iget-object p1, p0, Lpta;->R:Landroid/view/View;

    .line 233
    .line 234
    if-eqz p1, :cond_4

    .line 235
    .line 236
    invoke-virtual {p0, v0, v0}, Lpta;->c(II)Landroid/view/View$OnTouchListener;

    .line 237
    .line 238
    .line 239
    move-result-object v1

    .line 240
    invoke-virtual {p1, v1}, Landroid/view/View;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 241
    .line 242
    .line 243
    :cond_4
    iget-object p1, p0, Lpta;->S:Landroid/view/View;

    .line 244
    .line 245
    const/4 v1, 0x0

    .line 246
    if-eqz p1, :cond_5

    .line 247
    .line 248
    invoke-virtual {p0, v0, v1}, Lpta;->c(II)Landroid/view/View$OnTouchListener;

    .line 249
    .line 250
    .line 251
    move-result-object v2

    .line 252
    invoke-virtual {p1, v2}, Landroid/view/View;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 253
    .line 254
    .line 255
    :cond_5
    iget-object p1, p0, Lpta;->T:Landroid/view/View;

    .line 256
    .line 257
    if-eqz p1, :cond_6

    .line 258
    .line 259
    invoke-virtual {p0, v1, v0}, Lpta;->c(II)Landroid/view/View$OnTouchListener;

    .line 260
    .line 261
    .line 262
    move-result-object v2

    .line 263
    invoke-virtual {p1, v2}, Landroid/view/View;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 264
    .line 265
    .line 266
    :cond_6
    iget-object p1, p0, Lpta;->U:Landroid/view/View;

    .line 267
    .line 268
    if-eqz p1, :cond_7

    .line 269
    .line 270
    invoke-virtual {p0, v1, v1}, Lpta;->c(II)Landroid/view/View$OnTouchListener;

    .line 271
    .line 272
    .line 273
    move-result-object v2

    .line 274
    invoke-virtual {p1, v2}, Landroid/view/View;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 275
    .line 276
    .line 277
    :cond_7
    iget-object p1, p0, Lpta;->N:Landroid/view/View;

    .line 278
    .line 279
    const/4 v2, -0x1

    .line 280
    if-eqz p1, :cond_8

    .line 281
    .line 282
    invoke-virtual {p0, v0, v2}, Lpta;->c(II)Landroid/view/View$OnTouchListener;

    .line 283
    .line 284
    .line 285
    move-result-object v3

    .line 286
    invoke-virtual {p1, v3}, Landroid/view/View;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 287
    .line 288
    .line 289
    :cond_8
    iget-object p1, p0, Lpta;->O:Landroid/view/View;

    .line 290
    .line 291
    if-eqz p1, :cond_9

    .line 292
    .line 293
    invoke-virtual {p0, v2, v1}, Lpta;->c(II)Landroid/view/View$OnTouchListener;

    .line 294
    .line 295
    .line 296
    move-result-object v3

    .line 297
    invoke-virtual {p1, v3}, Landroid/view/View;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 298
    .line 299
    .line 300
    :cond_9
    iget-object p1, p0, Lpta;->P:Landroid/view/View;

    .line 301
    .line 302
    if-eqz p1, :cond_a

    .line 303
    .line 304
    invoke-virtual {p0, v1, v2}, Lpta;->c(II)Landroid/view/View$OnTouchListener;

    .line 305
    .line 306
    .line 307
    move-result-object v1

    .line 308
    invoke-virtual {p1, v1}, Landroid/view/View;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 309
    .line 310
    .line 311
    :cond_a
    iget-object p1, p0, Lpta;->Q:Landroid/view/View;

    .line 312
    .line 313
    if-eqz p1, :cond_b

    .line 314
    .line 315
    invoke-virtual {p0, v2, v0}, Lpta;->c(II)Landroid/view/View$OnTouchListener;

    .line 316
    .line 317
    .line 318
    move-result-object v1

    .line 319
    invoke-virtual {p1, v1}, Landroid/view/View;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 320
    .line 321
    .line 322
    :cond_b
    iget-object p1, p0, Lpta;->V:Landroid/view/View;

    .line 323
    .line 324
    if-eqz p1, :cond_c

    .line 325
    .line 326
    new-instance v1, Lpmp;

    .line 327
    .line 328
    const/4 v2, 0x4

    .line 329
    invoke-direct {v1, p0, v2}, Lpmp;-><init>(Ljava/lang/Object;I)V

    .line 330
    .line 331
    .line 332
    invoke-virtual {p1, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 333
    .line 334
    .line 335
    :cond_c
    iget-object p1, p0, Lpta;->X:Landroid/view/View;

    .line 336
    .line 337
    if-eqz p1, :cond_d

    .line 338
    .line 339
    new-instance v1, Lpmp;

    .line 340
    .line 341
    const/4 v2, 0x5

    .line 342
    invoke-direct {v1, p0, v2}, Lpmp;-><init>(Ljava/lang/Object;I)V

    .line 343
    .line 344
    .line 345
    invoke-virtual {p1, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 346
    .line 347
    .line 348
    :cond_d
    invoke-virtual {p0, v0}, Lpta;->q(Z)V

    .line 349
    .line 350
    .line 351
    return-void
.end method

.method public n()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lpta;->l()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method protected o()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lpta;->Y:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lpta;->z:Landroid/view/View;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lpta;->u()V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method protected q(Z)V
    .locals 1

    .line 1
    iget-object v0, p0, Lpta;->R:Landroid/view/View;

    .line 2
    .line 3
    invoke-static {v0, p1}, Lpta;->G(Landroid/view/View;Z)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lpta;->T:Landroid/view/View;

    .line 7
    .line 8
    invoke-static {v0, p1}, Lpta;->G(Landroid/view/View;Z)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lpta;->S:Landroid/view/View;

    .line 12
    .line 13
    invoke-static {v0, p1}, Lpta;->G(Landroid/view/View;Z)V

    .line 14
    .line 15
    .line 16
    iget-object v0, p0, Lpta;->U:Landroid/view/View;

    .line 17
    .line 18
    invoke-static {v0, p1}, Lpta;->G(Landroid/view/View;Z)V

    .line 19
    .line 20
    .line 21
    iget-object v0, p0, Lpta;->O:Landroid/view/View;

    .line 22
    .line 23
    invoke-static {v0, p1}, Lpta;->G(Landroid/view/View;Z)V

    .line 24
    .line 25
    .line 26
    iget-object v0, p0, Lpta;->Q:Landroid/view/View;

    .line 27
    .line 28
    invoke-static {v0, p1}, Lpta;->G(Landroid/view/View;Z)V

    .line 29
    .line 30
    .line 31
    iget-object v0, p0, Lpta;->N:Landroid/view/View;

    .line 32
    .line 33
    invoke-static {v0, p1}, Lpta;->G(Landroid/view/View;Z)V

    .line 34
    .line 35
    .line 36
    iget-object v0, p0, Lpta;->P:Landroid/view/View;

    .line 37
    .line 38
    invoke-static {v0, p1}, Lpta;->G(Landroid/view/View;Z)V

    .line 39
    .line 40
    .line 41
    iget-object p0, p0, Lpta;->M:Landroid/view/View;

    .line 42
    .line 43
    invoke-static {p0, p1}, Lpta;->G(Landroid/view/View;Z)V

    .line 44
    .line 45
    .line 46
    return-void
.end method

.method public t()V
    .locals 4

    .line 1
    iget-object v0, p0, Lpta;->w:Landroid/content/Context;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lpta;->m(Landroid/content/Context;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Lqyi;->v()Lqye;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iget-object v1, p0, Lpta;->H:Landroid/view/View;

    .line 11
    .line 12
    invoke-virtual {v0, v1}, Lqye;->F(Landroid/view/View;)V

    .line 13
    .line 14
    .line 15
    iget-object v1, p0, Lpta;->z:Landroid/view/View;

    .line 16
    .line 17
    invoke-virtual {v0, v1}, Lqye;->e(Landroid/view/View;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v0}, Lqye;->N()V

    .line 21
    .line 22
    .line 23
    const/4 v1, 0x1

    .line 24
    invoke-virtual {v0, v1}, Lqye;->B(Z)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {v0, v1}, Lqye;->o(Z)V

    .line 28
    .line 29
    .line 30
    new-instance v2, Lpsy;

    .line 31
    .line 32
    const/4 v3, 0x0

    .line 33
    invoke-direct {v2, p0, v3}, Lpsy;-><init>(Lpta;I)V

    .line 34
    .line 35
    .line 36
    iput-object v2, v0, Lqye;->d:Lqxc;

    .line 37
    .line 38
    invoke-virtual {v0}, Lqye;->c()Lqyi;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    iget-object v2, p0, Lpta;->B:Lqxf;

    .line 43
    .line 44
    invoke-interface {v2, v0}, Lqxf;->v(Lqyi;)V

    .line 45
    .line 46
    .line 47
    iget-object v0, p0, Lpta;->H:Landroid/view/View;

    .line 48
    .line 49
    iget-object v2, p0, Lpta;->I:[I

    .line 50
    .line 51
    invoke-virtual {v0, v2}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 52
    .line 53
    .line 54
    iput-boolean v1, p0, Lpta;->Y:Z

    .line 55
    .line 56
    invoke-virtual {p0}, Lpta;->u()V

    .line 57
    .line 58
    .line 59
    invoke-virtual {p0, v1}, Lpta;->A(Z)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {p0}, Lpta;->H()V

    .line 63
    .line 64
    .line 65
    iget-object v0, p0, Lpta;->V:Landroid/view/View;

    .line 66
    .line 67
    if-eqz v0, :cond_0

    .line 68
    .line 69
    const/16 v2, 0x40

    .line 70
    .line 71
    const/4 v3, 0x0

    .line 72
    invoke-virtual {v0, v2, v3}, Landroid/view/View;->performAccessibilityAction(ILandroid/os/Bundle;)Z

    .line 73
    .line 74
    .line 75
    iget-object v0, p0, Lpta;->V:Landroid/view/View;

    .line 76
    .line 77
    invoke-virtual {v0, v1}, Landroid/view/View;->setSelected(Z)V

    .line 78
    .line 79
    .line 80
    :cond_0
    iget-object v0, p0, Lpta;->X:Landroid/view/View;

    .line 81
    .line 82
    if-eqz v0, :cond_1

    .line 83
    .line 84
    invoke-virtual {v0, v1}, Landroid/view/View;->setSelected(Z)V

    .line 85
    .line 86
    .line 87
    :cond_1
    iget-object p0, p0, Lpta;->H:Landroid/view/View;

    .line 88
    .line 89
    invoke-static {p0, v1}, Ltrw;->z(Landroid/view/View;Z)V

    .line 90
    .line 91
    .line 92
    return-void
.end method

.method public u()V
    .locals 4

    .line 1
    iget-object v0, p0, Lpta;->z:Landroid/view/View;

    .line 2
    .line 3
    iget-object v1, p0, Lpta;->E:Landroid/graphics/Rect;

    .line 4
    .line 5
    invoke-static {v0, v1}, Ltrw;->H(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 6
    .line 7
    .line 8
    iget v0, v1, Landroid/graphics/Rect;->left:I

    .line 9
    .line 10
    iget-object v2, p0, Lpta;->A:Lpsx;

    .line 11
    .line 12
    iget-object v3, v2, Lpsx;->a:Lwsj;

    .line 13
    .line 14
    invoke-interface {v3}, Lwsj;->get()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v3

    .line 18
    check-cast v3, Ljava/lang/Integer;

    .line 19
    .line 20
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 21
    .line 22
    .line 23
    move-result v3

    .line 24
    add-int/2addr v0, v3

    .line 25
    iput v0, v1, Landroid/graphics/Rect;->left:I

    .line 26
    .line 27
    iget v0, v1, Landroid/graphics/Rect;->right:I

    .line 28
    .line 29
    iget-object v2, v2, Lpsx;->b:Lwsj;

    .line 30
    .line 31
    invoke-interface {v2}, Lwsj;->get()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    check-cast v2, Ljava/lang/Integer;

    .line 36
    .line 37
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 38
    .line 39
    .line 40
    move-result v2

    .line 41
    sub-int/2addr v0, v2

    .line 42
    iput v0, v1, Landroid/graphics/Rect;->right:I

    .line 43
    .line 44
    iget-object v0, p0, Lpta;->M:Landroid/view/View;

    .line 45
    .line 46
    invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    check-cast v0, Landroid/widget/FrameLayout$LayoutParams;

    .line 51
    .line 52
    invoke-virtual {v1}, Landroid/graphics/Rect;->width()I

    .line 53
    .line 54
    .line 55
    move-result v2

    .line 56
    iput v2, v0, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 57
    .line 58
    invoke-virtual {v1}, Landroid/graphics/Rect;->height()I

    .line 59
    .line 60
    .line 61
    move-result v2

    .line 62
    iput v2, v0, Landroid/widget/FrameLayout$LayoutParams;->height:I

    .line 63
    .line 64
    iget-object v2, p0, Lpta;->M:Landroid/view/View;

    .line 65
    .line 66
    invoke-virtual {v2, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 67
    .line 68
    .line 69
    iget-object v0, p0, Lpta;->M:Landroid/view/View;

    .line 70
    .line 71
    const/high16 v2, 0x3f800000    # 1.0f

    .line 72
    .line 73
    invoke-virtual {v0, v2}, Landroid/view/View;->setScaleX(F)V

    .line 74
    .line 75
    .line 76
    iget-object v0, p0, Lpta;->M:Landroid/view/View;

    .line 77
    .line 78
    invoke-virtual {v0, v2}, Landroid/view/View;->setScaleY(F)V

    .line 79
    .line 80
    .line 81
    iget-object v0, p0, Lpta;->M:Landroid/view/View;

    .line 82
    .line 83
    iget v2, v1, Landroid/graphics/Rect;->left:I

    .line 84
    .line 85
    invoke-virtual {p0, v2}, Lpta;->y(I)I

    .line 86
    .line 87
    .line 88
    move-result v2

    .line 89
    int-to-float v2, v2

    .line 90
    invoke-virtual {v0, v2}, Landroid/view/View;->setX(F)V

    .line 91
    .line 92
    .line 93
    iget-object v0, p0, Lpta;->M:Landroid/view/View;

    .line 94
    .line 95
    iget v2, v1, Landroid/graphics/Rect;->top:I

    .line 96
    .line 97
    invoke-virtual {p0, v2}, Lpta;->z(I)I

    .line 98
    .line 99
    .line 100
    move-result v2

    .line 101
    int-to-float v2, v2

    .line 102
    invoke-virtual {v0, v2}, Landroid/view/View;->setY(F)V

    .line 103
    .line 104
    .line 105
    iget-object v0, p0, Lpta;->M:Landroid/view/View;

    .line 106
    .line 107
    iget-object v2, p0, Lpta;->ab:Ljava/lang/Runnable;

    .line 108
    .line 109
    invoke-virtual {v0, v2}, Landroid/view/View;->post(Ljava/lang/Runnable;)Z

    .line 110
    .line 111
    .line 112
    iget v0, v1, Landroid/graphics/Rect;->top:I

    .line 113
    .line 114
    invoke-virtual {p0, v0}, Lpta;->J(I)V

    .line 115
    .line 116
    .line 117
    return-void
.end method

.method protected final x()I
    .locals 0

    .line 1
    iget-object p0, p0, Lpta;->v:Landroid/graphics/Rect;

    .line 2
    .line 3
    iget p0, p0, Landroid/graphics/Rect;->bottom:I

    .line 4
    .line 5
    return p0
.end method

.method protected final y(I)I
    .locals 1

    .line 1
    iget-object p0, p0, Lpta;->I:[I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    aget p0, p0, v0

    .line 5
    .line 6
    sub-int/2addr p1, p0

    .line 7
    return p1
.end method

.method protected final z(I)I
    .locals 1

    .line 1
    iget-object p0, p0, Lpta;->I:[I

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    aget p0, p0, v0

    .line 5
    .line 6
    sub-int/2addr p1, p0

    .line 7
    return p1
.end method
