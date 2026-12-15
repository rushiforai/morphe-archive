.class public final Lmtg;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field private A:I

.field private B:Z

.field private C:Z

.field private final D:Landroid/view/View$OnLayoutChangeListener;

.field private final E:Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;

.field private final F:Landroid/view/ViewTreeObserver$OnDrawListener;

.field public final a:Landroid/view/ViewGroup;

.field public final b:Landroid/view/FocusFinder;

.field public final c:Landroid/graphics/Rect;

.field public final d:Landroid/graphics/Rect;

.field public final e:Landroid/graphics/Rect;

.field final f:Ljava/util/Map;

.field public g:Lmtd;

.field public h:Landroid/view/View;

.field public i:Landroid/view/View;

.field public j:Lmti;

.field public k:Lmtj;

.field public l:Ljava/util/concurrent/Future;

.field public m:Lycd;

.field public n:Lycd;

.field public final o:Landroid/view/View$OnAttachStateChangeListener;

.field public p:Lmtg;

.field public q:Lmtg;

.field private final r:Lqxf;

.field private final s:Landroid/view/View;

.field private final t:Lqhw;

.field private final u:Lmsw;

.field private final v:Z

.field private final w:Ljava/util/function/Supplier;

.field private final x:Ljava/util/Set;

.field private final y:Ljava/util/Set;

.field private z:Landroid/view/View;


# direct methods
.method public constructor <init>(Lmtf;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Landroid/view/FocusFinder;->getInstance()Landroid/view/FocusFinder;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    iput-object v0, p0, Lmtg;->b:Landroid/view/FocusFinder;

    .line 9
    .line 10
    new-instance v0, Landroid/graphics/Rect;

    .line 11
    .line 12
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 13
    .line 14
    .line 15
    iput-object v0, p0, Lmtg;->c:Landroid/graphics/Rect;

    .line 16
    .line 17
    new-instance v0, Landroid/graphics/Rect;

    .line 18
    .line 19
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 20
    .line 21
    .line 22
    iput-object v0, p0, Lmtg;->d:Landroid/graphics/Rect;

    .line 23
    .line 24
    new-instance v0, Landroid/graphics/Rect;

    .line 25
    .line 26
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 27
    .line 28
    .line 29
    iput-object v0, p0, Lmtg;->e:Landroid/graphics/Rect;

    .line 30
    .line 31
    new-instance v0, Ljava/util/HashMap;

    .line 32
    .line 33
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 34
    .line 35
    .line 36
    iput-object v0, p0, Lmtg;->f:Ljava/util/Map;

    .line 37
    .line 38
    new-instance v0, Ljava/util/HashSet;

    .line 39
    .line 40
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 41
    .line 42
    .line 43
    iput-object v0, p0, Lmtg;->x:Ljava/util/Set;

    .line 44
    .line 45
    new-instance v0, Ljava/util/HashSet;

    .line 46
    .line 47
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 48
    .line 49
    .line 50
    iput-object v0, p0, Lmtg;->y:Ljava/util/Set;

    .line 51
    .line 52
    const/4 v0, -0x1

    .line 53
    iput v0, p0, Lmtg;->A:I

    .line 54
    .line 55
    new-instance v0, Lfbq;

    .line 56
    .line 57
    const/16 v1, 0x10

    .line 58
    .line 59
    invoke-direct {v0, p0, v1}, Lfbq;-><init>(Ljava/lang/Object;I)V

    .line 60
    .line 61
    .line 62
    iput-object v0, p0, Lmtg;->D:Landroid/view/View$OnLayoutChangeListener;

    .line 63
    .line 64
    new-instance v0, Lev;

    .line 65
    .line 66
    const/16 v1, 0xb

    .line 67
    .line 68
    invoke-direct {v0, p0, v1}, Lev;-><init>(Lmtg;I)V

    .line 69
    .line 70
    .line 71
    iput-object v0, p0, Lmtg;->o:Landroid/view/View$OnAttachStateChangeListener;

    .line 72
    .line 73
    new-instance v0, Lfu;

    .line 74
    .line 75
    const/4 v1, 0x4

    .line 76
    const/4 v2, 0x0

    .line 77
    invoke-direct {v0, p0, v1, v2}, Lfu;-><init>(Ljava/lang/Object;I[B)V

    .line 78
    .line 79
    .line 80
    iput-object v0, p0, Lmtg;->E:Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;

    .line 81
    .line 82
    new-instance v0, Ltqr;

    .line 83
    .line 84
    const/4 v1, 0x1

    .line 85
    invoke-direct {v0, p0, v1}, Ltqr;-><init>(Ljava/lang/Object;I)V

    .line 86
    .line 87
    .line 88
    iput-object v0, p0, Lmtg;->F:Landroid/view/ViewTreeObserver$OnDrawListener;

    .line 89
    .line 90
    iget-object v0, p1, Lmtf;->a:Landroid/view/ViewGroup;

    .line 91
    .line 92
    iput-object v0, p0, Lmtg;->a:Landroid/view/ViewGroup;

    .line 93
    .line 94
    iget-object v0, p1, Lmtf;->b:Lqxf;

    .line 95
    .line 96
    iput-object v0, p0, Lmtg;->r:Lqxf;

    .line 97
    .line 98
    iget-object v0, p1, Lmtf;->c:Landroid/view/View;

    .line 99
    .line 100
    iput-object v0, p0, Lmtg;->s:Landroid/view/View;

    .line 101
    .line 102
    iget-object v0, p1, Lmtf;->d:Lqhw;

    .line 103
    .line 104
    iput-object v0, p0, Lmtg;->t:Lqhw;

    .line 105
    .line 106
    iget-object v0, p1, Lmtf;->e:Lmsw;

    .line 107
    .line 108
    iput-object v0, p0, Lmtg;->u:Lmsw;

    .line 109
    .line 110
    iget-boolean v0, p1, Lmtf;->f:Z

    .line 111
    .line 112
    iput-boolean v0, p0, Lmtg;->v:Z

    .line 113
    .line 114
    iget-object p1, p1, Lmtf;->g:Ljava/util/function/Supplier;

    .line 115
    .line 116
    iput-object p1, p0, Lmtg;->w:Ljava/util/function/Supplier;

    .line 117
    .line 118
    return-void
.end method

.method private static H(Landroid/view/View;Landroid/graphics/Rect;)Landroid/graphics/Rect;
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    new-instance p0, Landroid/graphics/Rect;

    .line 4
    .line 5
    invoke-direct {p0, p1}, Landroid/graphics/Rect;-><init>(Landroid/graphics/Rect;)V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    new-instance p1, Landroid/graphics/Rect;

    .line 10
    .line 11
    invoke-direct {p1}, Landroid/graphics/Rect;-><init>()V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0, p1}, Landroid/view/View;->getGlobalVisibleRect(Landroid/graphics/Rect;)Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    if-eqz p0, :cond_1

    .line 19
    .line 20
    move-object p0, p1

    .line 21
    goto :goto_0

    .line 22
    :cond_1
    const/4 p0, 0x0

    .line 23
    :goto_0
    return-object p0
.end method

.method private final I(Landroid/view/ViewGroup;ILjava/util/Set;)Landroid/view/View;
    .locals 3

    .line 1
    invoke-virtual {p0, p1, p3}, Lmtg;->p(Landroid/view/View;Ljava/util/Set;)V

    .line 2
    .line 3
    .line 4
    const/4 v0, -0x1

    .line 5
    const/4 v1, 0x0

    .line 6
    const/4 v2, 0x0

    .line 7
    if-eq p2, v0, :cond_2

    .line 8
    .line 9
    invoke-virtual {p1, p2}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 10
    .line 11
    .line 12
    move-result-object p2

    .line 13
    if-eqz p2, :cond_1

    .line 14
    .line 15
    invoke-virtual {p0, p2, v1}, Lmtg;->D(Landroid/view/View;Z)Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    if-eqz p3, :cond_1

    .line 22
    .line 23
    invoke-interface {p3, p2}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-eqz v0, :cond_1

    .line 28
    .line 29
    :cond_0
    move-object p2, v2

    .line 30
    :cond_1
    if-nez p2, :cond_3

    .line 31
    .line 32
    iget-object v0, p0, Lmtg;->e:Landroid/graphics/Rect;

    .line 33
    .line 34
    invoke-virtual {v0}, Landroid/graphics/Rect;->isEmpty()Z

    .line 35
    .line 36
    .line 37
    move-result v0

    .line 38
    if-nez v0, :cond_3

    .line 39
    .line 40
    invoke-direct {p0, p1}, Lmtg;->J(Landroid/view/View;)Landroid/view/View;

    .line 41
    .line 42
    .line 43
    move-result-object p2

    .line 44
    if-eqz p2, :cond_3

    .line 45
    .line 46
    if-eqz p3, :cond_3

    .line 47
    .line 48
    invoke-interface {p3, p2}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 49
    .line 50
    .line 51
    move-result p3

    .line 52
    if-eqz p3, :cond_3

    .line 53
    .line 54
    :cond_2
    move-object p2, v2

    .line 55
    :cond_3
    if-nez p2, :cond_5

    .line 56
    .line 57
    const p2, 0x7f0b021d

    .line 58
    .line 59
    .line 60
    invoke-static {p1, p2}, Ltrw;->h(Landroid/view/View;I)Landroid/view/View;

    .line 61
    .line 62
    .line 63
    move-result-object p2

    .line 64
    if-eqz p2, :cond_4

    .line 65
    .line 66
    invoke-virtual {p2}, Landroid/view/View;->isFocusable()Z

    .line 67
    .line 68
    .line 69
    move-result p3

    .line 70
    if-eqz p3, :cond_4

    .line 71
    .line 72
    invoke-virtual {p2}, Landroid/view/View;->isFocusableInTouchMode()Z

    .line 73
    .line 74
    .line 75
    move-result p3

    .line 76
    if-nez p3, :cond_5

    .line 77
    .line 78
    :cond_4
    instance-of p3, p2, Landroid/view/ViewGroup;

    .line 79
    .line 80
    if-eqz p3, :cond_6

    .line 81
    .line 82
    move-object p3, p2

    .line 83
    check-cast p3, Landroid/view/ViewGroup;

    .line 84
    .line 85
    invoke-virtual {p0, p2}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 86
    .line 87
    .line 88
    move-result-object p2

    .line 89
    if-nez p2, :cond_6

    .line 90
    .line 91
    invoke-virtual {p0, p3, v1}, Lmtg;->c(Landroid/view/ViewGroup;Z)Landroid/view/View;

    .line 92
    .line 93
    .line 94
    move-result-object v2

    .line 95
    goto :goto_0

    .line 96
    :cond_5
    move-object v2, p2

    .line 97
    :cond_6
    :goto_0
    if-nez v2, :cond_7

    .line 98
    .line 99
    invoke-virtual {p0, p1, v1}, Lmtg;->c(Landroid/view/ViewGroup;Z)Landroid/view/View;

    .line 100
    .line 101
    .line 102
    move-result-object v2

    .line 103
    :cond_7
    invoke-virtual {p0}, Lmtg;->t()V

    .line 104
    .line 105
    .line 106
    return-object v2
.end method

.method private final J(Landroid/view/View;)Landroid/view/View;
    .locals 5

    .line 1
    invoke-static {p1}, Ltrw;->M(Landroid/view/View;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-nez v0, :cond_2

    .line 7
    .line 8
    invoke-static {p1}, Ltrw;->L(Landroid/view/View;)Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-eqz v0, :cond_2

    .line 13
    .line 14
    iget-object v0, p0, Lmtg;->c:Landroid/graphics/Rect;

    .line 15
    .line 16
    invoke-virtual {p1, v0}, Landroid/view/View;->getGlobalVisibleRect(Landroid/graphics/Rect;)Z

    .line 17
    .line 18
    .line 19
    iget-object v2, p0, Lmtg;->e:Landroid/graphics/Rect;

    .line 20
    .line 21
    invoke-virtual {v2}, Landroid/graphics/Rect;->centerX()I

    .line 22
    .line 23
    .line 24
    move-result v3

    .line 25
    invoke-virtual {v2}, Landroid/graphics/Rect;->centerY()I

    .line 26
    .line 27
    .line 28
    move-result v2

    .line 29
    iget v4, v0, Landroid/graphics/Rect;->left:I

    .line 30
    .line 31
    if-lt v3, v4, :cond_2

    .line 32
    .line 33
    iget v4, v0, Landroid/graphics/Rect;->right:I

    .line 34
    .line 35
    if-gt v3, v4, :cond_2

    .line 36
    .line 37
    iget v3, v0, Landroid/graphics/Rect;->top:I

    .line 38
    .line 39
    if-lt v2, v3, :cond_2

    .line 40
    .line 41
    iget v0, v0, Landroid/graphics/Rect;->bottom:I

    .line 42
    .line 43
    if-gt v2, v0, :cond_2

    .line 44
    .line 45
    invoke-virtual {p0, p1}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    if-nez v0, :cond_1

    .line 50
    .line 51
    instance-of v0, p1, Landroid/view/ViewGroup;

    .line 52
    .line 53
    if-eqz v0, :cond_1

    .line 54
    .line 55
    move-object v0, p1

    .line 56
    check-cast v0, Landroid/view/ViewGroup;

    .line 57
    .line 58
    invoke-virtual {v0}, Landroid/view/ViewGroup;->getChildCount()I

    .line 59
    .line 60
    .line 61
    move-result v2

    .line 62
    add-int/lit8 v2, v2, -0x1

    .line 63
    .line 64
    :goto_0
    if-ltz v2, :cond_1

    .line 65
    .line 66
    invoke-virtual {v0, v2}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 67
    .line 68
    .line 69
    move-result-object v3

    .line 70
    invoke-direct {p0, v3}, Lmtg;->J(Landroid/view/View;)Landroid/view/View;

    .line 71
    .line 72
    .line 73
    move-result-object v3

    .line 74
    if-eqz v3, :cond_0

    .line 75
    .line 76
    move-object p1, v3

    .line 77
    goto :goto_1

    .line 78
    :cond_0
    add-int/lit8 v2, v2, -0x1

    .line 79
    .line 80
    goto :goto_0

    .line 81
    :cond_1
    invoke-virtual {p1}, Landroid/view/View;->isFocusableInTouchMode()Z

    .line 82
    .line 83
    .line 84
    move-result v0

    .line 85
    if-eqz v0, :cond_2

    .line 86
    .line 87
    const/4 v0, 0x1

    .line 88
    invoke-virtual {p0, p1, v0}, Lmtg;->D(Landroid/view/View;Z)Z

    .line 89
    .line 90
    .line 91
    move-result p0

    .line 92
    if-nez p0, :cond_3

    .line 93
    .line 94
    :cond_2
    move-object p1, v1

    .line 95
    :cond_3
    :goto_1
    return-object p1
.end method

.method private final K()Landroid/widget/EditText;
    .locals 1

    .line 1
    iget-object v0, p0, Lmtg;->a:Landroid/view/ViewGroup;

    .line 2
    .line 3
    invoke-direct {p0, v0}, Lmtg;->L(Landroid/view/View;)Landroid/widget/EditText;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method private final L(Landroid/view/View;)Landroid/widget/EditText;
    .locals 3

    .line 1
    invoke-virtual {p0, p1}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-nez v0, :cond_2

    .line 7
    .line 8
    instance-of v0, p1, Landroid/widget/EditText;

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    move-object v0, p1

    .line 13
    check-cast v0, Landroid/widget/EditText;

    .line 14
    .line 15
    invoke-static {v0}, Ltrw;->L(Landroid/view/View;)Z

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    if-eqz v2, :cond_0

    .line 20
    .line 21
    move-object v1, v0

    .line 22
    goto :goto_1

    .line 23
    :cond_0
    instance-of v0, p1, Landroid/view/ViewGroup;

    .line 24
    .line 25
    if-eqz v0, :cond_2

    .line 26
    .line 27
    check-cast p1, Landroid/view/ViewGroup;

    .line 28
    .line 29
    const/4 v0, 0x0

    .line 30
    :goto_0
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getChildCount()I

    .line 31
    .line 32
    .line 33
    move-result v2

    .line 34
    if-ge v0, v2, :cond_2

    .line 35
    .line 36
    invoke-virtual {p1, v0}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 37
    .line 38
    .line 39
    move-result-object v2

    .line 40
    invoke-direct {p0, v2}, Lmtg;->L(Landroid/view/View;)Landroid/widget/EditText;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    if-eqz v2, :cond_1

    .line 45
    .line 46
    move-object v1, v2

    .line 47
    goto :goto_1

    .line 48
    :cond_1
    add-int/lit8 v0, v0, 0x1

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_2
    :goto_1
    return-object v1
.end method

.method private static M(Landroid/view/View;)Lcom/google/android/material/focus/FocusRingDrawable;
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Lcom/google/android/material/focus/FocusRingDrawable;->b(Landroid/graphics/drawable/Drawable;)Lcom/google/android/material/focus/FocusRingDrawable;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0}, Landroid/view/View;->getForeground()Landroid/graphics/drawable/Drawable;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-static {v0}, Lcom/google/android/material/focus/FocusRingDrawable;->b(Landroid/graphics/drawable/Drawable;)Lcom/google/android/material/focus/FocusRingDrawable;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    :cond_0
    if-nez v0, :cond_3

    .line 20
    .line 21
    instance-of v0, p0, Landroid/view/ViewGroup;

    .line 22
    .line 23
    if-eqz v0, :cond_2

    .line 24
    .line 25
    check-cast p0, Landroid/view/ViewGroup;

    .line 26
    .line 27
    const/4 v0, 0x0

    .line 28
    :goto_0
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getChildCount()I

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    if-ge v0, v1, :cond_2

    .line 33
    .line 34
    invoke-virtual {p0, v0}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    invoke-static {v1}, Lmtg;->M(Landroid/view/View;)Lcom/google/android/material/focus/FocusRingDrawable;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    if-eqz v1, :cond_1

    .line 43
    .line 44
    move-object v0, v1

    .line 45
    goto :goto_1

    .line 46
    :cond_1
    add-int/lit8 v0, v0, 0x1

    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_2
    const/4 v0, 0x0

    .line 50
    :cond_3
    :goto_1
    return-object v0
.end method

.method private final N()V
    .locals 3

    .line 1
    iget-object v0, p0, Lmtg;->l:Ljava/util/concurrent/Future;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-interface {v0, v2}, Ljava/util/concurrent/Future;->cancel(Z)Z

    .line 8
    .line 9
    .line 10
    iput-object v1, p0, Lmtg;->l:Ljava/util/concurrent/Future;

    .line 11
    .line 12
    :cond_0
    iget-object v0, p0, Lmtg;->m:Lycd;

    .line 13
    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    invoke-interface {v0, v2}, Lycd;->cancel(Z)Z

    .line 17
    .line 18
    .line 19
    iput-object v1, p0, Lmtg;->m:Lycd;

    .line 20
    .line 21
    :cond_1
    return-void
.end method

.method private final O()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lmtg;->z:Landroid/view/View;

    .line 3
    .line 4
    const/4 v0, -0x1

    .line 5
    iput v0, p0, Lmtg;->A:I

    .line 6
    .line 7
    return-void
.end method

.method private final P(Landroid/view/View;Ljava/util/List;)V
    .locals 4

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->getVisibility()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_2

    .line 6
    .line 7
    const v0, 0x7f0b0699

    .line 8
    .line 9
    .line 10
    invoke-static {p1, v0}, Ltrw;->J(Landroid/view/View;I)Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-nez v0, :cond_2

    .line 15
    .line 16
    invoke-virtual {p0, p1}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    if-nez v0, :cond_1

    .line 21
    .line 22
    instance-of v0, p1, Landroid/view/ViewGroup;

    .line 23
    .line 24
    if-eqz v0, :cond_1

    .line 25
    .line 26
    move-object v0, p1

    .line 27
    check-cast v0, Landroid/view/ViewGroup;

    .line 28
    .line 29
    invoke-interface {p2}, Ljava/util/List;->size()I

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    const/4 v2, 0x0

    .line 34
    :goto_0
    invoke-virtual {v0}, Landroid/view/ViewGroup;->getChildCount()I

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    if-ge v2, v3, :cond_0

    .line 39
    .line 40
    invoke-virtual {v0, v2}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 41
    .line 42
    .line 43
    move-result-object v3

    .line 44
    invoke-direct {p0, v3, p2}, Lmtg;->P(Landroid/view/View;Ljava/util/List;)V

    .line 45
    .line 46
    .line 47
    add-int/lit8 v2, v2, 0x1

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    invoke-interface {p2}, Ljava/util/List;->size()I

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    if-gt v0, v1, :cond_2

    .line 55
    .line 56
    :cond_1
    const/4 v0, 0x1

    .line 57
    invoke-virtual {p0, p1, v0}, Lmtg;->D(Landroid/view/View;Z)Z

    .line 58
    .line 59
    .line 60
    move-result p0

    .line 61
    if-eqz p0, :cond_2

    .line 62
    .line 63
    invoke-interface {p2, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 64
    .line 65
    .line 66
    :cond_2
    return-void
.end method

.method private final Q(Landroid/view/View;Z)V
    .locals 2

    .line 1
    if-nez p2, :cond_2

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    if-nez p2, :cond_2

    .line 8
    .line 9
    invoke-direct {p0, p1}, Lmtg;->ah(Landroid/view/View;)Z

    .line 10
    .line 11
    .line 12
    move-result p2

    .line 13
    if-eqz p2, :cond_3

    .line 14
    .line 15
    iget-object p2, p0, Lmtg;->e:Landroid/graphics/Rect;

    .line 16
    .line 17
    invoke-virtual {p1, p2}, Landroid/view/View;->getGlobalVisibleRect(Landroid/graphics/Rect;)Z

    .line 18
    .line 19
    .line 20
    const v0, 0x7f0b035a

    .line 21
    .line 22
    .line 23
    invoke-virtual {p1, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    instance-of v1, v0, Ljava/lang/Integer;

    .line 28
    .line 29
    if-eqz v1, :cond_0

    .line 30
    .line 31
    check-cast v0, Ljava/lang/Integer;

    .line 32
    .line 33
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    goto :goto_0

    .line 38
    :cond_0
    const v0, 0x7f0b0188

    .line 39
    .line 40
    .line 41
    invoke-static {p1, v0}, Ltrw;->J(Landroid/view/View;I)Z

    .line 42
    .line 43
    .line 44
    move-result v0

    .line 45
    if-eqz v0, :cond_1

    .line 46
    .line 47
    const v0, 0x7f1502ea

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_1
    const v0, 0x7f1502eb

    .line 52
    .line 53
    .line 54
    :goto_0
    iget-object v1, p0, Lmtg;->u:Lmsw;

    .line 55
    .line 56
    iget-boolean p0, p0, Lmtg;->v:Z

    .line 57
    .line 58
    invoke-virtual {v1, p1, p2, v0, p0}, Lmsw;->d(Landroid/view/View;Landroid/graphics/Rect;IZ)V

    .line 59
    .line 60
    .line 61
    goto :goto_1

    .line 62
    :cond_2
    iget-object p2, p0, Lmtg;->u:Lmsw;

    .line 63
    .line 64
    invoke-virtual {p2}, Lmsw;->b()V

    .line 65
    .line 66
    .line 67
    iget-object p0, p0, Lmtg;->e:Landroid/graphics/Rect;

    .line 68
    .line 69
    invoke-virtual {p1, p0}, Landroid/view/View;->getGlobalVisibleRect(Landroid/graphics/Rect;)Z

    .line 70
    .line 71
    .line 72
    :cond_3
    :goto_1
    return-void
.end method

.method private final R(Landroid/view/View;Ljava/util/Set;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lmtg;->f:Ljava/util/Map;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_8

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {v0}, Lmtg;->x()Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_3

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    instance-of v1, p1, Landroid/support/v7/widget/RecyclerView;

    .line 23
    .line 24
    if-nez v1, :cond_3

    .line 25
    .line 26
    invoke-virtual {p1}, Landroid/view/View;->isClickable()Z

    .line 27
    .line 28
    .line 29
    move-result v1

    .line 30
    if-eqz v1, :cond_3

    .line 31
    .line 32
    :goto_0
    if-eqz p2, :cond_1

    .line 33
    .line 34
    invoke-interface {p2, p1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 35
    .line 36
    .line 37
    move-result p2

    .line 38
    if-nez p2, :cond_3

    .line 39
    .line 40
    :cond_1
    const p2, 0x7f0b0699

    .line 41
    .line 42
    .line 43
    invoke-static {p1, p2}, Ltrw;->J(Landroid/view/View;I)Z

    .line 44
    .line 45
    .line 46
    move-result p2

    .line 47
    if-nez p2, :cond_3

    .line 48
    .line 49
    invoke-static {p1}, Ltrw;->L(Landroid/view/View;)Z

    .line 50
    .line 51
    .line 52
    move-result p2

    .line 53
    if-eqz p2, :cond_3

    .line 54
    .line 55
    invoke-direct {p0, p1}, Lmtg;->ah(Landroid/view/View;)Z

    .line 56
    .line 57
    .line 58
    move-result p2

    .line 59
    if-eqz p2, :cond_3

    .line 60
    .line 61
    invoke-virtual {p1}, Landroid/view/View;->isFocusable()Z

    .line 62
    .line 63
    .line 64
    move-result p2

    .line 65
    if-eqz p2, :cond_2

    .line 66
    .line 67
    invoke-virtual {p1}, Landroid/view/View;->isFocusableInTouchMode()Z

    .line 68
    .line 69
    .line 70
    move-result p2

    .line 71
    if-nez p2, :cond_6

    .line 72
    .line 73
    :cond_2
    const/4 p2, 0x1

    .line 74
    invoke-virtual {p0, p1, p2}, Lmtg;->u(Landroid/view/View;Z)V

    .line 75
    .line 76
    .line 77
    goto :goto_1

    .line 78
    :cond_3
    if-nez v0, :cond_4

    .line 79
    .line 80
    iget-object p2, p0, Lmtg;->h:Landroid/view/View;

    .line 81
    .line 82
    if-eq p1, p2, :cond_6

    .line 83
    .line 84
    :cond_4
    invoke-virtual {p1}, Landroid/view/View;->isFocusable()Z

    .line 85
    .line 86
    .line 87
    move-result p2

    .line 88
    if-eqz p2, :cond_6

    .line 89
    .line 90
    invoke-virtual {p1}, Landroid/view/View;->isInTouchMode()Z

    .line 91
    .line 92
    .line 93
    move-result p2

    .line 94
    if-eqz p2, :cond_5

    .line 95
    .line 96
    invoke-virtual {p1}, Landroid/view/View;->isFocusableInTouchMode()Z

    .line 97
    .line 98
    .line 99
    move-result p2

    .line 100
    if-eqz p2, :cond_6

    .line 101
    .line 102
    :cond_5
    const/4 p2, 0x0

    .line 103
    invoke-virtual {p0, p1, p2}, Lmtg;->u(Landroid/view/View;Z)V

    .line 104
    .line 105
    .line 106
    :cond_6
    :goto_1
    instance-of p2, p1, Landroid/view/ViewGroup;

    .line 107
    .line 108
    if-eqz p2, :cond_8

    .line 109
    .line 110
    check-cast p1, Landroid/view/ViewGroup;

    .line 111
    .line 112
    if-eqz v0, :cond_7

    .line 113
    .line 114
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getDescendantFocusability()I

    .line 115
    .line 116
    .line 117
    move-result p2

    .line 118
    const/high16 v0, 0x60000

    .line 119
    .line 120
    if-eq p2, v0, :cond_8

    .line 121
    .line 122
    invoke-direct {p0, p1, v0}, Lmtg;->X(Landroid/view/ViewGroup;I)V

    .line 123
    .line 124
    .line 125
    goto :goto_2

    .line 126
    :cond_7
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getDescendantFocusability()I

    .line 127
    .line 128
    .line 129
    move-result p2

    .line 130
    const/high16 v0, 0x40000

    .line 131
    .line 132
    if-eq p2, v0, :cond_8

    .line 133
    .line 134
    const p2, 0x7f0b0697

    .line 135
    .line 136
    .line 137
    invoke-static {p1, p2}, Ltrw;->J(Landroid/view/View;I)Z

    .line 138
    .line 139
    .line 140
    move-result p2

    .line 141
    if-eqz p2, :cond_8

    .line 142
    .line 143
    invoke-direct {p0, p1, v0}, Lmtg;->X(Landroid/view/ViewGroup;I)V

    .line 144
    .line 145
    .line 146
    :cond_8
    :goto_2
    return-void
.end method

.method private final S(Landroid/view/View;)V
    .locals 2

    .line 1
    invoke-virtual {p0, p1}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p1, p0, Lmtg;->y:Ljava/util/Set;

    .line 8
    .line 9
    invoke-interface {p1, v0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    iget-object p1, p0, Lmtg;->x:Ljava/util/Set;

    .line 13
    .line 14
    invoke-interface {p1, v0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    if-eqz p1, :cond_1

    .line 19
    .line 20
    new-instance p1, Lmtb;

    .line 21
    .line 22
    invoke-direct {p1, p0}, Lmtb;-><init>(Lmtg;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v0, p1}, Lmtg;->v(Lmtj;)V

    .line 26
    .line 27
    .line 28
    goto :goto_1

    .line 29
    :cond_0
    instance-of v0, p1, Landroid/view/ViewGroup;

    .line 30
    .line 31
    if-eqz v0, :cond_1

    .line 32
    .line 33
    check-cast p1, Landroid/view/ViewGroup;

    .line 34
    .line 35
    const/4 v0, 0x0

    .line 36
    :goto_0
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getChildCount()I

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    if-ge v0, v1, :cond_1

    .line 41
    .line 42
    invoke-virtual {p1, v0}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    invoke-direct {p0, v1}, Lmtg;->S(Landroid/view/View;)V

    .line 47
    .line 48
    .line 49
    add-int/lit8 v0, v0, 0x1

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_1
    :goto_1
    return-void
.end method

.method private final T(Landroid/view/View;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lmtg;->h:Landroid/view/View;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-ne p1, v0, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Lmtg;->g:Lmtd;

    .line 7
    .line 8
    iput-object v1, p0, Lmtg;->g:Lmtd;

    .line 9
    .line 10
    move-object v1, v0

    .line 11
    :cond_0
    invoke-direct {p0, p1, v1}, Lmtg;->U(Landroid/view/View;Lmtd;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method private final U(Landroid/view/View;Lmtd;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lmtg;->p:Lmtg;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    if-ne v1, v0, :cond_1

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    iput-object v1, p0, Lmtg;->p:Lmtg;

    .line 13
    .line 14
    iget-object v2, p0, Lmtg;->x:Ljava/util/Set;

    .line 15
    .line 16
    invoke-interface {v2, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    if-eqz v2, :cond_0

    .line 21
    .line 22
    new-instance v1, Lmtb;

    .line 23
    .line 24
    invoke-direct {v1, p0}, Lmtb;-><init>(Lmtg;)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {v0, v1}, Lmtg;->v(Lmtj;)V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    invoke-virtual {v0, v1}, Lmtg;->v(Lmtj;)V

    .line 32
    .line 33
    .line 34
    :goto_0
    invoke-virtual {v0}, Lmtg;->j()V

    .line 35
    .line 36
    .line 37
    :cond_1
    instance-of v0, p1, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 38
    .line 39
    const/4 v1, 0x0

    .line 40
    if-eqz v0, :cond_2

    .line 41
    .line 42
    move-object v0, p1

    .line 43
    check-cast v0, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 44
    .line 45
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->h(Z)V

    .line 46
    .line 47
    .line 48
    :cond_2
    invoke-virtual {p1}, Landroid/view/View;->hasFocus()Z

    .line 49
    .line 50
    .line 51
    move-result v0

    .line 52
    if-eqz v0, :cond_3

    .line 53
    .line 54
    invoke-virtual {p1}, Landroid/view/View;->clearFocus()V

    .line 55
    .line 56
    .line 57
    :cond_3
    if-eqz p2, :cond_4

    .line 58
    .line 59
    iget-boolean v0, p2, Lmtd;->a:Z

    .line 60
    .line 61
    invoke-virtual {p1, v0}, Landroid/view/View;->setFocusable(Z)V

    .line 62
    .line 63
    .line 64
    iget-boolean p2, p2, Lmtd;->b:Z

    .line 65
    .line 66
    invoke-virtual {p1, p2}, Landroid/view/View;->setFocusableInTouchMode(Z)V

    .line 67
    .line 68
    .line 69
    :cond_4
    const-class p2, Landroid/support/v7/widget/RecyclerView;

    .line 70
    .line 71
    invoke-static {p1, p2}, Ltrw;->p(Landroid/view/View;Ljava/lang/Class;)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object p2

    .line 75
    check-cast p2, Landroid/support/v7/widget/RecyclerView;

    .line 76
    .line 77
    if-eqz p2, :cond_5

    .line 78
    .line 79
    invoke-virtual {p2}, Landroid/support/v7/widget/RecyclerView;->ao()V

    .line 80
    .line 81
    .line 82
    :cond_5
    iget-object p2, p0, Lmtg;->o:Landroid/view/View$OnAttachStateChangeListener;

    .line 83
    .line 84
    invoke-virtual {p1, p2}, Landroid/view/View;->removeOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {p1}, Landroid/view/View;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 88
    .line 89
    .line 90
    move-result-object p2

    .line 91
    iget-object v0, p0, Lmtg;->E:Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;

    .line 92
    .line 93
    invoke-virtual {p2, v0}, Landroid/view/ViewTreeObserver;->removeOnGlobalLayoutListener(Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;)V

    .line 94
    .line 95
    .line 96
    invoke-virtual {p1}, Landroid/view/View;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 97
    .line 98
    .line 99
    move-result-object p2

    .line 100
    iget-object p0, p0, Lmtg;->F:Landroid/view/ViewTreeObserver$OnDrawListener;

    .line 101
    .line 102
    invoke-virtual {p2, p0}, Landroid/view/ViewTreeObserver;->removeOnDrawListener(Landroid/view/ViewTreeObserver$OnDrawListener;)V

    .line 103
    .line 104
    .line 105
    const p0, 0x7f0b0359

    .line 106
    .line 107
    .line 108
    invoke-virtual {p1, p0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    move-result-object p0

    .line 112
    instance-of p2, p0, Landroid/view/View$OnFocusChangeListener;

    .line 113
    .line 114
    if-eqz p2, :cond_6

    .line 115
    .line 116
    check-cast p0, Landroid/view/View$OnFocusChangeListener;

    .line 117
    .line 118
    invoke-interface {p0, p1, v1}, Landroid/view/View$OnFocusChangeListener;->onFocusChange(Landroid/view/View;Z)V

    .line 119
    .line 120
    .line 121
    :cond_6
    return-void
.end method

.method private final V(Landroid/view/View;Ljava/util/Set;)V
    .locals 2

    .line 1
    invoke-virtual {p0, p1}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-interface {p2, v0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-eqz p0, :cond_1

    .line 12
    .line 13
    invoke-virtual {v0}, Lmtg;->r()V

    .line 14
    .line 15
    .line 16
    goto :goto_1

    .line 17
    :cond_0
    instance-of v0, p1, Landroid/view/ViewGroup;

    .line 18
    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    check-cast p1, Landroid/view/ViewGroup;

    .line 22
    .line 23
    const/4 v0, 0x0

    .line 24
    :goto_0
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getChildCount()I

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    if-ge v0, v1, :cond_1

    .line 29
    .line 30
    invoke-virtual {p1, v0}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 31
    .line 32
    .line 33
    move-result-object v1

    .line 34
    invoke-direct {p0, v1, p2}, Lmtg;->V(Landroid/view/View;Ljava/util/Set;)V

    .line 35
    .line 36
    .line 37
    add-int/lit8 v0, v0, 0x1

    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_1
    :goto_1
    return-void
.end method

.method private static W(ZLandroid/view/ViewGroup;II)V
    .locals 6

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    instance-of p0, p1, Landroid/support/v7/widget/RecyclerView;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    move-object v0, p1

    .line 8
    check-cast v0, Landroid/support/v7/widget/RecyclerView;

    .line 9
    .line 10
    const/4 v4, -0x1

    .line 11
    const/4 v5, 0x0

    .line 12
    const/4 v3, -0x1

    .line 13
    move v1, p2

    .line 14
    move v2, p3

    .line 15
    invoke-virtual/range {v0 .. v5}, Landroid/support/v7/widget/RecyclerView;->ax(IIIILandroid/view/MotionEvent;)V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    move v1, p2

    .line 20
    move v2, p3

    .line 21
    invoke-virtual {p1, v1, v2}, Landroid/view/ViewGroup;->scrollBy(II)V

    .line 22
    .line 23
    .line 24
    :goto_0
    return-void
.end method

.method private final X(Landroid/view/ViewGroup;I)V
    .locals 2

    .line 1
    new-instance v0, Lmon;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    invoke-direct {v0, p0, v1}, Lmon;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lmtg;->f:Ljava/util/Map;

    .line 8
    .line 9
    invoke-static {p0, p1, v0}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    invoke-virtual {p1, p2}, Landroid/view/ViewGroup;->setDescendantFocusability(I)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method private final Y(Landroid/view/View;Z)V
    .locals 2

    .line 1
    new-instance v0, Lmon;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    invoke-direct {v0, p0, v1}, Lmon;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lmtg;->f:Ljava/util/Map;

    .line 8
    .line 9
    invoke-static {p0, p1, v0}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    invoke-static {p1, p2}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/View;Z)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method private final Z()V
    .locals 4

    .line 1
    iget-boolean v0, p0, Lmtg;->B:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lmtg;->a:Landroid/view/ViewGroup;

    .line 6
    .line 7
    iget-object v1, p0, Lmtg;->D:Landroid/view/View$OnLayoutChangeListener;

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Landroid/view/ViewGroup;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 10
    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    iput-boolean v0, p0, Lmtg;->B:Z

    .line 14
    .line 15
    :cond_0
    iget-object v0, p0, Lmtg;->x:Ljava/util/Set;

    .line 16
    .line 17
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    if-eqz v2, :cond_2

    .line 26
    .line 27
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    check-cast v2, Lmtg;

    .line 32
    .line 33
    iget-object v3, p0, Lmtg;->p:Lmtg;

    .line 34
    .line 35
    if-eq v2, v3, :cond_1

    .line 36
    .line 37
    const/4 v3, 0x0

    .line 38
    invoke-virtual {v2, v3}, Lmtg;->v(Lmtj;)V

    .line 39
    .line 40
    .line 41
    :cond_1
    goto :goto_0

    .line 42
    :cond_2
    invoke-interface {v0}, Ljava/util/Set;->clear()V

    .line 43
    .line 44
    .line 45
    return-void
.end method

.method private final aa(I)Z
    .locals 3

    .line 1
    iget-object v0, p0, Lmtg;->h:Landroid/view/View;

    .line 2
    .line 3
    iget-object v1, p0, Lmtg;->p:Lmtg;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    invoke-static {v0}, Ltrw;->L(Landroid/view/View;)Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-eqz v1, :cond_0

    .line 15
    .line 16
    invoke-direct {p0, v0, p1, v2}, Lmtg;->al(Landroid/view/View;ILandroid/graphics/Rect;)Z

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    if-eqz v1, :cond_1

    .line 21
    .line 22
    const/4 p0, 0x1

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    move-object v0, v2

    .line 25
    :cond_1
    iget-object v1, p0, Lmtg;->a:Landroid/view/ViewGroup;

    .line 26
    .line 27
    invoke-direct {p0, v1, p1, v0}, Lmtg;->ab(Landroid/view/View;ILandroid/view/View;)Z

    .line 28
    .line 29
    .line 30
    move-result p0

    .line 31
    :goto_0
    return p0
.end method

.method private final ab(Landroid/view/View;ILandroid/view/View;)Z
    .locals 4

    .line 1
    invoke-static {p1}, Ltrw;->L(Landroid/view/View;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_2

    .line 7
    .line 8
    const v0, 0x7f0b0699

    .line 9
    .line 10
    .line 11
    invoke-static {p1, v0}, Ltrw;->J(Landroid/view/View;I)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-nez v0, :cond_2

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    const/4 v2, 0x1

    .line 22
    if-eqz v0, :cond_0

    .line 23
    .line 24
    if-eq p1, p3, :cond_2

    .line 25
    .line 26
    invoke-virtual {v0}, Lmtg;->x()Z

    .line 27
    .line 28
    .line 29
    move-result p3

    .line 30
    if-eqz p3, :cond_2

    .line 31
    .line 32
    const/4 p3, 0x0

    .line 33
    invoke-direct {p0, p1, p2, p3}, Lmtg;->al(Landroid/view/View;ILandroid/graphics/Rect;)Z

    .line 34
    .line 35
    .line 36
    move-result p0

    .line 37
    if-eqz p0, :cond_2

    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_0
    instance-of v0, p1, Landroid/view/ViewGroup;

    .line 41
    .line 42
    if-eqz v0, :cond_2

    .line 43
    .line 44
    check-cast p1, Landroid/view/ViewGroup;

    .line 45
    .line 46
    move v0, v1

    .line 47
    :goto_0
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getChildCount()I

    .line 48
    .line 49
    .line 50
    move-result v3

    .line 51
    if-ge v0, v3, :cond_2

    .line 52
    .line 53
    invoke-virtual {p1, v0}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 54
    .line 55
    .line 56
    move-result-object v3

    .line 57
    invoke-direct {p0, v3, p2, p3}, Lmtg;->ab(Landroid/view/View;ILandroid/view/View;)Z

    .line 58
    .line 59
    .line 60
    move-result v3

    .line 61
    if-eqz v3, :cond_1

    .line 62
    .line 63
    :goto_1
    move v1, v2

    .line 64
    goto :goto_2

    .line 65
    :cond_1
    add-int/lit8 v0, v0, 0x1

    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_2
    :goto_2
    return v1
.end method

.method private final ac(II)Z
    .locals 7

    .line 1
    iget-object v0, p0, Lmtg;->h:Landroid/view/View;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_c

    .line 5
    .line 6
    const/16 v2, 0x15

    .line 7
    .line 8
    if-eq p1, v2, :cond_0

    .line 9
    .line 10
    const/16 v2, 0x16

    .line 11
    .line 12
    if-eq p1, v2, :cond_0

    .line 13
    .line 14
    const/16 v2, 0x13

    .line 15
    .line 16
    if-eq p1, v2, :cond_0

    .line 17
    .line 18
    const/16 v2, 0x14

    .line 19
    .line 20
    if-ne p1, v2, :cond_1

    .line 21
    .line 22
    move p1, v2

    .line 23
    :cond_0
    iget-object v2, p0, Lmtg;->a:Landroid/view/ViewGroup;

    .line 24
    .line 25
    const v3, 0x7f0b0150

    .line 26
    .line 27
    .line 28
    invoke-static {v2, v3}, Ltrw;->J(Landroid/view/View;I)Z

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    if-nez v2, :cond_c

    .line 33
    .line 34
    :cond_1
    const/16 v2, 0x3d

    .line 35
    .line 36
    const/16 v3, 0x42

    .line 37
    .line 38
    const/4 v4, 0x0

    .line 39
    const/4 v5, 0x1

    .line 40
    if-eq p1, v2, :cond_7

    .line 41
    .line 42
    if-eq p1, v3, :cond_2

    .line 43
    .line 44
    packed-switch p1, :pswitch_data_0

    .line 45
    .line 46
    .line 47
    move v0, v1

    .line 48
    goto/16 :goto_2

    .line 49
    .line 50
    :pswitch_0
    invoke-virtual {p0, v3, v4}, Lmtg;->h(ILandroid/graphics/Rect;)V

    .line 51
    .line 52
    .line 53
    goto :goto_1

    .line 54
    :pswitch_1
    const/16 v0, 0x11

    .line 55
    .line 56
    invoke-virtual {p0, v0, v4}, Lmtg;->h(ILandroid/graphics/Rect;)V

    .line 57
    .line 58
    .line 59
    goto :goto_1

    .line 60
    :pswitch_2
    const/16 v0, 0x82

    .line 61
    .line 62
    invoke-virtual {p0, v0, v4}, Lmtg;->h(ILandroid/graphics/Rect;)V

    .line 63
    .line 64
    .line 65
    goto :goto_1

    .line 66
    :pswitch_3
    const/16 v0, 0x21

    .line 67
    .line 68
    invoke-virtual {p0, v0, v4}, Lmtg;->h(ILandroid/graphics/Rect;)V

    .line 69
    .line 70
    .line 71
    goto :goto_1

    .line 72
    :cond_2
    and-int/lit16 v4, p2, 0x1000

    .line 73
    .line 74
    if-eqz v4, :cond_4

    .line 75
    .line 76
    invoke-virtual {v0}, Landroid/view/View;->isLongClickable()Z

    .line 77
    .line 78
    .line 79
    move-result v4

    .line 80
    if-eqz v4, :cond_4

    .line 81
    .line 82
    sget v4, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 83
    .line 84
    const/16 v6, 0x1e

    .line 85
    .line 86
    if-lt v4, v6, :cond_3

    .line 87
    .line 88
    new-instance v4, Lkam;

    .line 89
    .line 90
    const/16 v6, 0xb

    .line 91
    .line 92
    invoke-direct {v4, v6}, Lkam;-><init>(I)V

    .line 93
    .line 94
    .line 95
    new-instance v6, Lmta;

    .line 96
    .line 97
    invoke-direct {v6, v5}, Lmta;-><init>(I)V

    .line 98
    .line 99
    .line 100
    invoke-static {v0, v4, v6}, Lmtg;->aj(Landroid/view/View;Ljava/util/function/Predicate;Ljava/util/function/Consumer;)Z

    .line 101
    .line 102
    .line 103
    move-result v4

    .line 104
    goto :goto_0

    .line 105
    :cond_3
    invoke-virtual {v0}, Landroid/view/View;->performLongClick()Z

    .line 106
    .line 107
    .line 108
    move-result v4

    .line 109
    :goto_0
    if-nez v4, :cond_5

    .line 110
    .line 111
    :cond_4
    new-instance v4, Lkam;

    .line 112
    .line 113
    const/16 v6, 0xc

    .line 114
    .line 115
    invoke-direct {v4, v6}, Lkam;-><init>(I)V

    .line 116
    .line 117
    .line 118
    new-instance v6, Lmta;

    .line 119
    .line 120
    invoke-direct {v6, v1}, Lmta;-><init>(I)V

    .line 121
    .line 122
    .line 123
    invoke-static {v0, v4, v6}, Lmtg;->aj(Landroid/view/View;Ljava/util/function/Predicate;Ljava/util/function/Consumer;)Z

    .line 124
    .line 125
    .line 126
    :cond_5
    iget-object v4, p0, Lmtg;->h:Landroid/view/View;

    .line 127
    .line 128
    if-eqz v4, :cond_8

    .line 129
    .line 130
    invoke-static {v4}, Ltrw;->L(Landroid/view/View;)Z

    .line 131
    .line 132
    .line 133
    move-result v6

    .line 134
    if-eqz v6, :cond_6

    .line 135
    .line 136
    invoke-virtual {v4}, Landroid/view/View;->isClickable()Z

    .line 137
    .line 138
    .line 139
    move-result v4

    .line 140
    if-nez v4, :cond_8

    .line 141
    .line 142
    :cond_6
    invoke-virtual {v0}, Landroid/view/View;->getId()I

    .line 143
    .line 144
    .line 145
    move-result v0

    .line 146
    invoke-virtual {p0, v0}, Lmtg;->g(I)V

    .line 147
    .line 148
    .line 149
    goto :goto_1

    .line 150
    :cond_7
    invoke-virtual {p0, p2, v4}, Lmtg;->i(ILandroid/graphics/Rect;)V

    .line 151
    .line 152
    .line 153
    :cond_8
    :goto_1
    move v0, v5

    .line 154
    :goto_2
    iget-object p0, p0, Lmtg;->t:Lqhw;

    .line 155
    .line 156
    sget-object v4, Lmtm;->c:Lmtm;

    .line 157
    .line 158
    if-eq p1, v2, :cond_a

    .line 159
    .line 160
    if-eq p1, v3, :cond_9

    .line 161
    .line 162
    packed-switch p1, :pswitch_data_1

    .line 163
    .line 164
    .line 165
    sget-object p1, Lmtl;->e:Lmtl;

    .line 166
    .line 167
    goto :goto_3

    .line 168
    :pswitch_4
    sget-object p1, Lmtl;->c:Lmtl;

    .line 169
    .line 170
    goto :goto_3

    .line 171
    :cond_9
    sget-object p1, Lmtl;->d:Lmtl;

    .line 172
    .line 173
    goto :goto_3

    .line 174
    :cond_a
    and-int/2addr p2, v5

    .line 175
    if-eqz p2, :cond_b

    .line 176
    .line 177
    sget-object p1, Lmtl;->b:Lmtl;

    .line 178
    .line 179
    goto :goto_3

    .line 180
    :cond_b
    sget-object p1, Lmtl;->a:Lmtl;

    .line 181
    .line 182
    :goto_3
    new-array p2, v5, [Ljava/lang/Object;

    .line 183
    .line 184
    aput-object p1, p2, v1

    .line 185
    .line 186
    invoke-interface {p0, v4, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 187
    .line 188
    .line 189
    move v1, v0

    .line 190
    :cond_c
    return v1

    .line 191
    :pswitch_data_0
    .packed-switch 0x13
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch

    .line 192
    .line 193
    .line 194
    .line 195
    .line 196
    .line 197
    .line 198
    .line 199
    .line 200
    .line 201
    .line 202
    .line 203
    :pswitch_data_1
    .packed-switch 0x13
        :pswitch_4
        :pswitch_4
        :pswitch_4
        :pswitch_4
    .end packed-switch
.end method

.method private final ad(Landroid/view/View;)Z
    .locals 4

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->isFocusable()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x1

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {p1}, Landroid/view/View;->isFocusableInTouchMode()Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-nez v0, :cond_2

    .line 13
    .line 14
    :cond_0
    invoke-virtual {p0, p1}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    const/4 v2, 0x0

    .line 19
    if-nez v0, :cond_1

    .line 20
    .line 21
    instance-of v0, p1, Landroid/view/ViewGroup;

    .line 22
    .line 23
    if-eqz v0, :cond_1

    .line 24
    .line 25
    check-cast p1, Landroid/view/ViewGroup;

    .line 26
    .line 27
    move v0, v2

    .line 28
    :goto_0
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getChildCount()I

    .line 29
    .line 30
    .line 31
    move-result v3

    .line 32
    if-ge v0, v3, :cond_1

    .line 33
    .line 34
    invoke-virtual {p1, v0}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 35
    .line 36
    .line 37
    move-result-object v3

    .line 38
    invoke-direct {p0, v3}, Lmtg;->ad(Landroid/view/View;)Z

    .line 39
    .line 40
    .line 41
    move-result v3

    .line 42
    if-nez v3, :cond_2

    .line 43
    .line 44
    add-int/lit8 v0, v0, 0x1

    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_1
    move v1, v2

    .line 48
    :cond_2
    return v1
.end method

.method private static ae(Landroid/graphics/Rect;Landroid/graphics/Rect;)Z
    .locals 2

    .line 1
    iget v0, p0, Landroid/graphics/Rect;->bottom:I

    .line 2
    .line 3
    iget v1, p1, Landroid/graphics/Rect;->top:I

    .line 4
    .line 5
    if-le v0, v1, :cond_0

    .line 6
    .line 7
    iget p0, p0, Landroid/graphics/Rect;->top:I

    .line 8
    .line 9
    iget p1, p1, Landroid/graphics/Rect;->bottom:I

    .line 10
    .line 11
    if-ge p0, p1, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x0

    .line 16
    :goto_0
    return p0
.end method

.method private static af(Landroid/view/View;)Z
    .locals 0

    .line 1
    invoke-static {p0}, Lmtg;->M(Landroid/view/View;)Lcom/google/android/material/focus/FocusRingDrawable;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lcom/google/android/material/focus/FocusRingDrawable;->g()Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x0

    .line 16
    :goto_0
    return p0
.end method

.method private final ag(Landroid/view/ViewGroup;Landroid/view/View;Landroid/view/View;Landroid/graphics/Rect;)Z
    .locals 2

    .line 1
    if-eqz p4, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0, p2, p4}, Lmtg;->C(Landroid/view/View;Landroid/graphics/Rect;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    iget-object p4, p0, Lmtg;->c:Landroid/graphics/Rect;

    .line 9
    .line 10
    invoke-virtual {p2, p4}, Landroid/view/View;->getGlobalVisibleRect(Landroid/graphics/Rect;)Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    iget-object v0, p0, Lmtg;->d:Landroid/graphics/Rect;

    .line 17
    .line 18
    invoke-virtual {p3, v0}, Landroid/view/View;->getGlobalVisibleRect(Landroid/graphics/Rect;)Z

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    if-eqz v1, :cond_1

    .line 23
    .line 24
    invoke-static {p4, v0}, Lmtg;->ae(Landroid/graphics/Rect;Landroid/graphics/Rect;)Z

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    goto :goto_0

    .line 29
    :cond_1
    if-eqz p1, :cond_2

    .line 30
    .line 31
    invoke-static {p1, p2}, Ltrw;->K(Landroid/view/View;Landroid/view/View;)Z

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    if-eqz v0, :cond_2

    .line 36
    .line 37
    invoke-static {p1, p3}, Ltrw;->K(Landroid/view/View;Landroid/view/View;)Z

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    if-eqz v0, :cond_2

    .line 42
    .line 43
    invoke-static {p2, p1, p4}, Ltrw;->D(Landroid/view/View;Landroid/view/ViewGroup;Landroid/graphics/Rect;)V

    .line 44
    .line 45
    .line 46
    iget-object p0, p0, Lmtg;->d:Landroid/graphics/Rect;

    .line 47
    .line 48
    invoke-static {p3, p1, p0}, Ltrw;->D(Landroid/view/View;Landroid/view/ViewGroup;Landroid/graphics/Rect;)V

    .line 49
    .line 50
    .line 51
    invoke-static {p4, p0}, Lmtg;->ae(Landroid/graphics/Rect;Landroid/graphics/Rect;)Z

    .line 52
    .line 53
    .line 54
    move-result p0

    .line 55
    goto :goto_0

    .line 56
    :cond_2
    const/4 p0, 0x0

    .line 57
    :goto_0
    return p0
.end method

.method private final ah(Landroid/view/View;)Z
    .locals 2

    .line 1
    iget-object v0, p0, Lmtg;->a:Landroid/view/ViewGroup;

    .line 2
    .line 3
    if-eq p1, v0, :cond_0

    .line 4
    .line 5
    invoke-static {v0, p1}, Ltrw;->K(Landroid/view/View;Landroid/view/View;)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_1

    .line 10
    .line 11
    :cond_0
    iget-object v1, p0, Lmtg;->c:Landroid/graphics/Rect;

    .line 12
    .line 13
    invoke-virtual {p1, v1}, Landroid/view/View;->getGlobalVisibleRect(Landroid/graphics/Rect;)Z

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    if-eqz p1, :cond_1

    .line 18
    .line 19
    iget-object p0, p0, Lmtg;->d:Landroid/graphics/Rect;

    .line 20
    .line 21
    invoke-virtual {v0, p0}, Landroid/view/ViewGroup;->getGlobalVisibleRect(Landroid/graphics/Rect;)Z

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    if-eqz p1, :cond_1

    .line 26
    .line 27
    invoke-static {v1, p0}, Landroid/graphics/Rect;->intersects(Landroid/graphics/Rect;Landroid/graphics/Rect;)Z

    .line 28
    .line 29
    .line 30
    move-result p0

    .line 31
    if-eqz p0, :cond_1

    .line 32
    .line 33
    const/4 p0, 0x1

    .line 34
    goto :goto_0

    .line 35
    :cond_1
    const/4 p0, 0x0

    .line 36
    :goto_0
    return p0
.end method

.method private final ai(Z)Z
    .locals 13

    .line 1
    new-instance v0, Lndx;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, p0, v1}, Lndx;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object v2, p0, Lmtg;->a:Landroid/view/ViewGroup;

    .line 8
    .line 9
    invoke-static {v2, v0}, Ltrw;->g(Landroid/view/View;Ljava/util/function/Predicate;)Landroid/view/View;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    const/4 v3, 0x0

    .line 14
    if-nez v0, :cond_1

    .line 15
    .line 16
    const v0, 0x7f0b05df

    .line 17
    .line 18
    .line 19
    invoke-virtual {v2, v0}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    if-eqz v0, :cond_0

    .line 24
    .line 25
    invoke-virtual {v0}, Landroid/view/View;->isShown()Z

    .line 26
    .line 27
    .line 28
    move-result v2

    .line 29
    if-eqz v2, :cond_0

    .line 30
    .line 31
    invoke-virtual {p0, v0}, Lmtg;->A(Landroid/view/View;)Z

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    if-nez v2, :cond_1

    .line 36
    .line 37
    :cond_0
    move-object v0, v3

    .line 38
    :cond_1
    const/4 v2, 0x0

    .line 39
    if-eqz v0, :cond_14

    .line 40
    .line 41
    invoke-virtual {p0}, Lmtg;->B()Z

    .line 42
    .line 43
    .line 44
    move-result v4

    .line 45
    if-eq p1, v4, :cond_2

    .line 46
    .line 47
    move v5, v1

    .line 48
    goto :goto_0

    .line 49
    :cond_2
    move v5, v2

    .line 50
    :goto_0
    instance-of v6, v0, Landroid/view/ViewGroup;

    .line 51
    .line 52
    if-eqz v6, :cond_3

    .line 53
    .line 54
    move-object v6, v0

    .line 55
    check-cast v6, Landroid/view/ViewGroup;

    .line 56
    .line 57
    invoke-static {v6}, Ltrw;->M(Landroid/view/View;)Z

    .line 58
    .line 59
    .line 60
    move-result v7

    .line 61
    if-nez v7, :cond_4

    .line 62
    .line 63
    :cond_3
    move-object v6, v3

    .line 64
    :cond_4
    if-eqz v6, :cond_5

    .line 65
    .line 66
    new-instance v7, Lkam;

    .line 67
    .line 68
    const/16 v8, 0xa

    .line 69
    .line 70
    invoke-direct {v7, v8}, Lkam;-><init>(I)V

    .line 71
    .line 72
    .line 73
    invoke-static {v6, v7}, Ltrw;->n(Landroid/view/View;Ljava/util/function/Predicate;)Landroid/view/ViewGroup;

    .line 74
    .line 75
    .line 76
    move-result-object v7

    .line 77
    goto :goto_1

    .line 78
    :cond_5
    move-object v7, v3

    .line 79
    :goto_1
    if-eq v1, p1, :cond_6

    .line 80
    .line 81
    const/16 v8, 0x11

    .line 82
    .line 83
    goto :goto_2

    .line 84
    :cond_6
    const/16 v8, 0x42

    .line 85
    .line 86
    :goto_2
    const/4 v9, -0x1

    .line 87
    if-eqz v6, :cond_9

    .line 88
    .line 89
    invoke-virtual {v6, v1}, Landroid/view/ViewGroup;->canScrollVertically(I)Z

    .line 90
    .line 91
    .line 92
    move-result v10

    .line 93
    if-nez v10, :cond_7

    .line 94
    .line 95
    invoke-virtual {v6, v9}, Landroid/view/ViewGroup;->canScrollVertically(I)Z

    .line 96
    .line 97
    .line 98
    move-result v10

    .line 99
    if-eqz v10, :cond_9

    .line 100
    .line 101
    :cond_7
    if-eq p1, v4, :cond_8

    .line 102
    .line 103
    const/16 v8, 0x82

    .line 104
    .line 105
    goto :goto_3

    .line 106
    :cond_8
    const/16 v8, 0x21

    .line 107
    .line 108
    :cond_9
    :goto_3
    new-instance v4, Ljava/util/ArrayList;

    .line 109
    .line 110
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 111
    .line 112
    .line 113
    invoke-direct {p0, v0, v4}, Lmtg;->P(Landroid/view/View;Ljava/util/List;)V

    .line 114
    .line 115
    .line 116
    iget-object v10, p0, Lmtg;->h:Landroid/view/View;

    .line 117
    .line 118
    invoke-interface {v4, v10}, Ljava/util/List;->indexOf(Ljava/lang/Object;)I

    .line 119
    .line 120
    .line 121
    move-result v11

    .line 122
    if-eqz v6, :cond_b

    .line 123
    .line 124
    if-eqz v10, :cond_b

    .line 125
    .line 126
    invoke-static {v6, v10}, Ltrw;->K(Landroid/view/View;Landroid/view/View;)Z

    .line 127
    .line 128
    .line 129
    move-result v12

    .line 130
    if-eqz v12, :cond_b

    .line 131
    .line 132
    if-eqz v5, :cond_a

    .line 133
    .line 134
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 135
    .line 136
    .line 137
    move-result v12

    .line 138
    add-int/2addr v12, v9

    .line 139
    if-ne v11, v12, :cond_b

    .line 140
    .line 141
    goto :goto_4

    .line 142
    :cond_a
    if-nez v11, :cond_b

    .line 143
    .line 144
    :goto_4
    invoke-virtual {p0, v8, v6, v7, v10}, Lmtg;->k(ILandroid/view/ViewGroup;Landroid/view/ViewGroup;Landroid/view/View;)V

    .line 145
    .line 146
    .line 147
    invoke-interface {v4}, Ljava/util/List;->clear()V

    .line 148
    .line 149
    .line 150
    invoke-direct {p0, v0, v4}, Lmtg;->P(Landroid/view/View;Ljava/util/List;)V

    .line 151
    .line 152
    .line 153
    invoke-interface {v4, v10}, Ljava/util/List;->indexOf(Ljava/lang/Object;)I

    .line 154
    .line 155
    .line 156
    move-result v11

    .line 157
    :cond_b
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 158
    .line 159
    .line 160
    move-result v0

    .line 161
    if-nez v0, :cond_14

    .line 162
    .line 163
    if-gez v11, :cond_d

    .line 164
    .line 165
    if-eqz v5, :cond_c

    .line 166
    .line 167
    invoke-static {v4}, Lwcs;->az(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 168
    .line 169
    .line 170
    move-result-object v0

    .line 171
    goto :goto_5

    .line 172
    :cond_c
    invoke-interface {v4, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    :goto_5
    check-cast v0, Landroid/view/View;

    .line 177
    .line 178
    goto :goto_7

    .line 179
    :cond_d
    if-eqz v5, :cond_e

    .line 180
    .line 181
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 182
    .line 183
    .line 184
    move-result v0

    .line 185
    add-int/2addr v0, v9

    .line 186
    add-int/2addr v11, v1

    .line 187
    invoke-static {v0, v11}, Ljava/lang/Math;->min(II)I

    .line 188
    .line 189
    .line 190
    move-result v0

    .line 191
    goto :goto_6

    .line 192
    :cond_e
    add-int/2addr v11, v9

    .line 193
    invoke-static {v2, v11}, Ljava/lang/Math;->max(II)I

    .line 194
    .line 195
    .line 196
    move-result v0

    .line 197
    :goto_6
    invoke-interface {v4, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 198
    .line 199
    .line 200
    move-result-object v0

    .line 201
    check-cast v0, Landroid/view/View;

    .line 202
    .line 203
    :goto_7
    if-eqz v6, :cond_11

    .line 204
    .line 205
    if-eq v0, v10, :cond_11

    .line 206
    .line 207
    if-eqz v10, :cond_f

    .line 208
    .line 209
    iget-object v4, p0, Lmtg;->o:Landroid/view/View$OnAttachStateChangeListener;

    .line 210
    .line 211
    invoke-virtual {v10, v4}, Landroid/view/View;->removeOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 212
    .line 213
    .line 214
    :cond_f
    if-nez v7, :cond_10

    .line 215
    .line 216
    move v1, v2

    .line 217
    :cond_10
    invoke-virtual {p0, v0, v6, v1, v8}, Lmtg;->l(Landroid/view/View;Landroid/view/ViewGroup;ZI)V

    .line 218
    .line 219
    .line 220
    :cond_11
    invoke-virtual {p0, v0}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 221
    .line 222
    .line 223
    move-result-object v1

    .line 224
    if-eqz v1, :cond_13

    .line 225
    .line 226
    if-eqz p1, :cond_12

    .line 227
    .line 228
    const/4 v2, -0x4

    .line 229
    goto :goto_8

    .line 230
    :cond_12
    const/4 v2, -0x3

    .line 231
    :cond_13
    :goto_8
    invoke-direct {p0, v0, v2, v3}, Lmtg;->al(Landroid/view/View;ILandroid/graphics/Rect;)Z

    .line 232
    .line 233
    .line 234
    move-result v2

    .line 235
    :cond_14
    return v2
.end method

.method private static aj(Landroid/view/View;Ljava/util/function/Predicate;Ljava/util/function/Consumer;)Z
    .locals 3

    .line 1
    invoke-static {p1, p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Predicate;Ljava/lang/Object;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x1

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-static {p2, p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-virtual {p0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    instance-of v2, v0, Landroid/view/View;

    .line 17
    .line 18
    if-eqz v2, :cond_1

    .line 19
    .line 20
    check-cast v0, Landroid/view/View;

    .line 21
    .line 22
    invoke-static {p1, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Predicate;Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    if-eqz v2, :cond_1

    .line 27
    .line 28
    invoke-static {p2, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_1
    instance-of v0, p0, Landroid/view/ViewGroup;

    .line 33
    .line 34
    const/4 v2, 0x0

    .line 35
    if-eqz v0, :cond_2

    .line 36
    .line 37
    check-cast p0, Landroid/view/ViewGroup;

    .line 38
    .line 39
    invoke-virtual {p0, v2}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    if-eqz p0, :cond_2

    .line 44
    .line 45
    invoke-static {p1, p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Predicate;Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    move-result p1

    .line 49
    if-eqz p1, :cond_2

    .line 50
    .line 51
    invoke-static {p2, p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_2
    move v1, v2

    .line 56
    :goto_0
    return v1
.end method

.method private final ak(Ljava/util/function/Function;ILandroid/graphics/Rect;)Z
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    invoke-static {p1, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 3
    .line 4
    .line 5
    move-result-object v1

    .line 6
    check-cast v1, Landroid/view/View;

    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    if-eqz v1, :cond_2

    .line 10
    .line 11
    invoke-direct {p0, v1, p2, p3}, Lmtg;->al(Landroid/view/View;ILandroid/graphics/Rect;)Z

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    if-eqz v3, :cond_0

    .line 16
    .line 17
    const/4 v2, 0x1

    .line 18
    goto :goto_1

    .line 19
    :cond_0
    invoke-virtual {p0, v1}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    if-eqz v3, :cond_2

    .line 24
    .line 25
    if-nez v0, :cond_1

    .line 26
    .line 27
    new-instance v0, Ljava/util/HashSet;

    .line 28
    .line 29
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 30
    .line 31
    .line 32
    :cond_1
    invoke-interface {v0, v1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 33
    .line 34
    .line 35
    move-result v1

    .line 36
    if-nez v1, :cond_3

    .line 37
    .line 38
    :cond_2
    :goto_1
    return v2

    .line 39
    :cond_3
    goto :goto_0
.end method

.method private final al(Landroid/view/View;ILandroid/graphics/Rect;)Z
    .locals 9

    .line 1
    iget-object v0, p0, Lmtg;->h:Landroid/view/View;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-ne p1, v0, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Lmtg;->p:Lmtg;

    .line 7
    .line 8
    if-eqz v0, :cond_12

    .line 9
    .line 10
    new-instance v1, Lmtc;

    .line 11
    .line 12
    invoke-direct {v1, p0, p1, v0}, Lmtc;-><init>(Lmtg;Landroid/view/View;Lmtg;)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {v0, p2, p3, v1}, Lmtg;->y(ILandroid/graphics/Rect;Lmti;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    return v1

    .line 20
    :cond_0
    invoke-virtual {p0, p1}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    const/4 v3, 0x0

    .line 25
    if-eqz v2, :cond_2

    .line 26
    .line 27
    invoke-virtual {v2}, Lmtg;->x()Z

    .line 28
    .line 29
    .line 30
    move-result v4

    .line 31
    if-eqz v4, :cond_1

    .line 32
    .line 33
    new-instance v4, Lmtc;

    .line 34
    .line 35
    invoke-direct {v4, p0, p1, v2}, Lmtc;-><init>(Lmtg;Landroid/view/View;Lmtg;)V

    .line 36
    .line 37
    .line 38
    iget-object v5, p0, Lmtg;->i:Landroid/view/View;

    .line 39
    .line 40
    iget-object v6, p0, Lmtg;->q:Lmtg;

    .line 41
    .line 42
    iput-object p1, p0, Lmtg;->i:Landroid/view/View;

    .line 43
    .line 44
    iput-object v2, p0, Lmtg;->q:Lmtg;

    .line 45
    .line 46
    :try_start_0
    invoke-virtual {v2, p2, p3, v4}, Lmtg;->y(ILandroid/graphics/Rect;Lmti;)Z

    .line 47
    .line 48
    .line 49
    move-result p2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 50
    iput-object v5, p0, Lmtg;->i:Landroid/view/View;

    .line 51
    .line 52
    iput-object v6, p0, Lmtg;->q:Lmtg;

    .line 53
    .line 54
    if-nez p2, :cond_2

    .line 55
    .line 56
    goto :goto_0

    .line 57
    :catchall_0
    move-exception p1

    .line 58
    iput-object v5, p0, Lmtg;->i:Landroid/view/View;

    .line 59
    .line 60
    iput-object v6, p0, Lmtg;->q:Lmtg;

    .line 61
    .line 62
    throw p1

    .line 63
    :cond_1
    :goto_0
    move v1, v3

    .line 64
    return v1

    .line 65
    :cond_2
    invoke-direct {p0}, Lmtg;->N()V

    .line 66
    .line 67
    .line 68
    iget-object p2, p0, Lmtg;->g:Lmtd;

    .line 69
    .line 70
    const/4 p3, 0x0

    .line 71
    iput-object p3, p0, Lmtg;->g:Lmtd;

    .line 72
    .line 73
    iput-object p1, p0, Lmtg;->h:Landroid/view/View;

    .line 74
    .line 75
    iput-object p1, p0, Lmtg;->z:Landroid/view/View;

    .line 76
    .line 77
    invoke-virtual {p1}, Landroid/view/View;->getId()I

    .line 78
    .line 79
    .line 80
    move-result v4

    .line 81
    if-eqz v4, :cond_3

    .line 82
    .line 83
    invoke-virtual {p1}, Landroid/view/View;->getId()I

    .line 84
    .line 85
    .line 86
    move-result v4

    .line 87
    goto :goto_1

    .line 88
    :cond_3
    const/4 v4, -0x1

    .line 89
    :goto_1
    iput v4, p0, Lmtg;->A:I

    .line 90
    .line 91
    iget-object v4, p0, Lmtg;->f:Ljava/util/Map;

    .line 92
    .line 93
    invoke-interface {v4}, Ljava/util/Map;->isEmpty()Z

    .line 94
    .line 95
    .line 96
    move-result v5

    .line 97
    if-eqz v5, :cond_5

    .line 98
    .line 99
    iget-object v6, p0, Lmtg;->a:Landroid/view/ViewGroup;

    .line 100
    .line 101
    move-object v7, p1

    .line 102
    :goto_2
    if-eqz v7, :cond_5

    .line 103
    .line 104
    invoke-direct {p0, v7, p3}, Lmtg;->R(Landroid/view/View;Ljava/util/Set;)V

    .line 105
    .line 106
    .line 107
    if-eq v7, v6, :cond_5

    .line 108
    .line 109
    if-eq v7, v6, :cond_5

    .line 110
    .line 111
    invoke-virtual {v7}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 112
    .line 113
    .line 114
    move-result-object v7

    .line 115
    instance-of v8, v7, Landroid/view/View;

    .line 116
    .line 117
    if-eqz v8, :cond_4

    .line 118
    .line 119
    check-cast v7, Landroid/view/View;

    .line 120
    .line 121
    goto :goto_3

    .line 122
    :cond_4
    move-object v7, p3

    .line 123
    :goto_3
    goto :goto_2

    .line 124
    :cond_5
    instance-of p3, p1, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 125
    .line 126
    if-eqz p3, :cond_6

    .line 127
    .line 128
    move-object p3, p1

    .line 129
    check-cast p3, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 130
    .line 131
    invoke-virtual {p3, v1}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->h(Z)V

    .line 132
    .line 133
    .line 134
    :cond_6
    if-nez v2, :cond_7

    .line 135
    .line 136
    invoke-static {p1}, Lmtg;->af(Landroid/view/View;)Z

    .line 137
    .line 138
    .line 139
    move-result p3

    .line 140
    if-eqz p3, :cond_7

    .line 141
    .line 142
    move v3, v1

    .line 143
    :cond_7
    if-nez v2, :cond_d

    .line 144
    .line 145
    instance-of p3, p1, Landroid/widget/EditText;

    .line 146
    .line 147
    if-nez p3, :cond_8

    .line 148
    .line 149
    if-eqz v3, :cond_d

    .line 150
    .line 151
    :cond_8
    invoke-virtual {p1}, Landroid/view/View;->isFocusable()Z

    .line 152
    .line 153
    .line 154
    move-result p3

    .line 155
    if-eqz p3, :cond_9

    .line 156
    .line 157
    invoke-virtual {p1}, Landroid/view/View;->isFocusableInTouchMode()Z

    .line 158
    .line 159
    .line 160
    move-result p3

    .line 161
    if-nez p3, :cond_a

    .line 162
    .line 163
    :cond_9
    invoke-virtual {p0, p1, v1}, Lmtg;->u(Landroid/view/View;Z)V

    .line 164
    .line 165
    .line 166
    :cond_a
    invoke-interface {v4, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    move-result-object p3

    .line 170
    check-cast p3, Lmtd;

    .line 171
    .line 172
    if-eqz p3, :cond_c

    .line 173
    .line 174
    iget-boolean v4, p3, Lmtd;->a:Z

    .line 175
    .line 176
    if-eqz v4, :cond_b

    .line 177
    .line 178
    iget-boolean v4, p3, Lmtd;->b:Z

    .line 179
    .line 180
    if-nez v4, :cond_c

    .line 181
    .line 182
    :cond_b
    iput-object p3, p0, Lmtg;->g:Lmtd;

    .line 183
    .line 184
    :cond_c
    invoke-virtual {p1}, Landroid/view/View;->requestFocus()Z

    .line 185
    .line 186
    .line 187
    const-class p3, Landroid/support/v7/widget/RecyclerView;

    .line 188
    .line 189
    invoke-static {p1, p3}, Ltrw;->p(Landroid/view/View;Ljava/lang/Class;)Ljava/lang/Object;

    .line 190
    .line 191
    .line 192
    move-result-object p3

    .line 193
    check-cast p3, Landroid/support/v7/widget/RecyclerView;

    .line 194
    .line 195
    if-eqz p3, :cond_d

    .line 196
    .line 197
    invoke-virtual {p3}, Landroid/support/v7/widget/RecyclerView;->ao()V

    .line 198
    .line 199
    .line 200
    :cond_d
    if-eqz v5, :cond_e

    .line 201
    .line 202
    invoke-virtual {p0}, Lmtg;->t()V

    .line 203
    .line 204
    .line 205
    :cond_e
    if-eqz v0, :cond_f

    .line 206
    .line 207
    invoke-direct {p0, v0, p2}, Lmtg;->U(Landroid/view/View;Lmtd;)V

    .line 208
    .line 209
    .line 210
    :cond_f
    iget-object p2, p0, Lmtg;->o:Landroid/view/View$OnAttachStateChangeListener;

    .line 211
    .line 212
    invoke-virtual {p1, p2}, Landroid/view/View;->addOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 213
    .line 214
    .line 215
    invoke-virtual {p1}, Landroid/view/View;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 216
    .line 217
    .line 218
    move-result-object p2

    .line 219
    iget-object p3, p0, Lmtg;->E:Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;

    .line 220
    .line 221
    invoke-virtual {p2, p3}, Landroid/view/ViewTreeObserver;->addOnGlobalLayoutListener(Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;)V

    .line 222
    .line 223
    .line 224
    invoke-virtual {p1}, Landroid/view/View;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 225
    .line 226
    .line 227
    move-result-object p2

    .line 228
    iget-object p3, p0, Lmtg;->F:Landroid/view/ViewTreeObserver$OnDrawListener;

    .line 229
    .line 230
    invoke-virtual {p2, p3}, Landroid/view/ViewTreeObserver;->addOnDrawListener(Landroid/view/ViewTreeObserver$OnDrawListener;)V

    .line 231
    .line 232
    .line 233
    const p2, 0x7f0b0359

    .line 234
    .line 235
    .line 236
    invoke-virtual {p1, p2}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    .line 237
    .line 238
    .line 239
    move-result-object p2

    .line 240
    instance-of p3, p2, Landroid/view/View$OnFocusChangeListener;

    .line 241
    .line 242
    if-eqz p3, :cond_10

    .line 243
    .line 244
    check-cast p2, Landroid/view/View$OnFocusChangeListener;

    .line 245
    .line 246
    invoke-interface {p2, p1, v1}, Landroid/view/View$OnFocusChangeListener;->onFocusChange(Landroid/view/View;Z)V

    .line 247
    .line 248
    .line 249
    :cond_10
    iget-object p2, p0, Lmtg;->r:Lqxf;

    .line 250
    .line 251
    iget-object p3, p0, Lmtg;->a:Landroid/view/ViewGroup;

    .line 252
    .line 253
    invoke-interface {p2, p3, p1}, Lqxf;->o(Landroid/view/View;Landroid/view/View;)V

    .line 254
    .line 255
    .line 256
    if-eqz v2, :cond_11

    .line 257
    .line 258
    iget-object p2, p0, Lmtg;->u:Lmsw;

    .line 259
    .line 260
    invoke-virtual {p2, v0}, Lmsw;->c(Landroid/view/View;)V

    .line 261
    .line 262
    .line 263
    iget-object p2, p0, Lmtg;->y:Ljava/util/Set;

    .line 264
    .line 265
    invoke-interface {p2, v2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 266
    .line 267
    .line 268
    iput-object v2, p0, Lmtg;->p:Lmtg;

    .line 269
    .line 270
    new-instance p2, Lmsz;

    .line 271
    .line 272
    invoke-direct {p2, p0, p1, v2}, Lmsz;-><init>(Lmtg;Landroid/view/View;Lmtg;)V

    .line 273
    .line 274
    .line 275
    invoke-virtual {v2, p2}, Lmtg;->v(Lmtj;)V

    .line 276
    .line 277
    .line 278
    goto :goto_4

    .line 279
    :cond_11
    invoke-direct {p0, p1, v3}, Lmtg;->Q(Landroid/view/View;Z)V

    .line 280
    .line 281
    .line 282
    :cond_12
    :goto_4
    return v1
.end method

.method private final am(Landroid/view/View;Lmtg;)Z
    .locals 4

    .line 1
    invoke-static {p1}, Ltrw;->L(Landroid/view/View;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_2

    .line 7
    .line 8
    const v0, 0x7f0b0699

    .line 9
    .line 10
    .line 11
    invoke-static {p1, v0}, Ltrw;->J(Landroid/view/View;I)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-nez v0, :cond_2

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    const/4 v2, 0x1

    .line 22
    if-eqz v0, :cond_0

    .line 23
    .line 24
    if-eq v0, p2, :cond_2

    .line 25
    .line 26
    invoke-virtual {v0}, Lmtg;->F()Z

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    if-eqz p0, :cond_2

    .line 31
    .line 32
    goto :goto_1

    .line 33
    :cond_0
    instance-of v0, p1, Landroid/view/ViewGroup;

    .line 34
    .line 35
    if-eqz v0, :cond_2

    .line 36
    .line 37
    check-cast p1, Landroid/view/ViewGroup;

    .line 38
    .line 39
    move v0, v1

    .line 40
    :goto_0
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getChildCount()I

    .line 41
    .line 42
    .line 43
    move-result v3

    .line 44
    if-ge v0, v3, :cond_2

    .line 45
    .line 46
    invoke-virtual {p1, v0}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 47
    .line 48
    .line 49
    move-result-object v3

    .line 50
    invoke-direct {p0, v3, p2}, Lmtg;->am(Landroid/view/View;Lmtg;)Z

    .line 51
    .line 52
    .line 53
    move-result v3

    .line 54
    if-eqz v3, :cond_1

    .line 55
    .line 56
    :goto_1
    move v1, v2

    .line 57
    goto :goto_2

    .line 58
    :cond_1
    add-int/lit8 v0, v0, 0x1

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_2
    :goto_2
    return v1
.end method

.method public static d(Landroid/graphics/Rect;I)V
    .locals 2

    .line 1
    const/16 v0, 0x11

    .line 2
    .line 3
    if-eq p1, v0, :cond_1

    .line 4
    .line 5
    const/16 v0, 0x21

    .line 6
    .line 7
    if-eq p1, v0, :cond_0

    .line 8
    .line 9
    const/16 v0, 0x42

    .line 10
    .line 11
    if-eq p1, v0, :cond_1

    .line 12
    .line 13
    const/16 v0, 0x82

    .line 14
    .line 15
    if-ne p1, v0, :cond_2

    .line 16
    .line 17
    :cond_0
    iget p1, p0, Landroid/graphics/Rect;->left:I

    .line 18
    .line 19
    invoke-virtual {p0}, Landroid/graphics/Rect;->width()I

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    invoke-virtual {p0}, Landroid/graphics/Rect;->height()I

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    invoke-static {v0, v1}, Ljava/lang/Math;->min(II)I

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    add-int/2addr p1, v0

    .line 32
    iput p1, p0, Landroid/graphics/Rect;->right:I

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_1
    iget p1, p0, Landroid/graphics/Rect;->top:I

    .line 36
    .line 37
    invoke-virtual {p0}, Landroid/graphics/Rect;->width()I

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    invoke-virtual {p0}, Landroid/graphics/Rect;->height()I

    .line 42
    .line 43
    .line 44
    move-result v1

    .line 45
    invoke-static {v0, v1}, Ljava/lang/Math;->min(II)I

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    add-int/2addr p1, v0

    .line 50
    iput p1, p0, Landroid/graphics/Rect;->bottom:I

    .line 51
    .line 52
    :cond_2
    :goto_0
    return-void
.end method


# virtual methods
.method public final A(Landroid/view/View;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-virtual {p0, p1, v0}, Lmtg;->D(Landroid/view/View;Z)Z

    .line 3
    .line 4
    .line 5
    move-result v1

    .line 6
    if-nez v1, :cond_1

    .line 7
    .line 8
    invoke-virtual {p0, p1}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    const/4 v2, 0x0

    .line 13
    if-nez v1, :cond_0

    .line 14
    .line 15
    instance-of v1, p1, Landroid/view/ViewGroup;

    .line 16
    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    check-cast p1, Landroid/view/ViewGroup;

    .line 20
    .line 21
    move v1, v2

    .line 22
    :goto_0
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getChildCount()I

    .line 23
    .line 24
    .line 25
    move-result v3

    .line 26
    if-ge v1, v3, :cond_0

    .line 27
    .line 28
    invoke-virtual {p1, v1}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 29
    .line 30
    .line 31
    move-result-object v3

    .line 32
    invoke-virtual {p0, v3}, Lmtg;->A(Landroid/view/View;)Z

    .line 33
    .line 34
    .line 35
    move-result v3

    .line 36
    if-nez v3, :cond_1

    .line 37
    .line 38
    add-int/lit8 v1, v1, 0x1

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_0
    move v0, v2

    .line 42
    :cond_1
    return v0
.end method

.method public final B()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lmtg;->j:Lmti;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Lmti;->b()Z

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

.method public final C(Landroid/view/View;Landroid/graphics/Rect;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lmtg;->c:Landroid/graphics/Rect;

    .line 2
    .line 3
    invoke-virtual {p1, p0}, Landroid/view/View;->getGlobalVisibleRect(Landroid/graphics/Rect;)Z

    .line 4
    .line 5
    .line 6
    move-result p1

    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    invoke-static {p0, p2}, Lmtg;->ae(Landroid/graphics/Rect;Landroid/graphics/Rect;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-eqz p0, :cond_0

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

.method public final D(Landroid/view/View;Z)Z
    .locals 2

    .line 1
    invoke-static {p1}, Ltrw;->L(Landroid/view/View;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_2

    .line 7
    .line 8
    const v0, 0x7f0b0699

    .line 9
    .line 10
    .line 11
    invoke-static {p1, v0}, Ltrw;->J(Landroid/view/View;I)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-nez v0, :cond_2

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    if-eqz p0, :cond_0

    .line 22
    .line 23
    invoke-virtual {p0}, Lmtg;->x()Z

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    invoke-virtual {p1}, Landroid/view/View;->isClickable()Z

    .line 29
    .line 30
    .line 31
    move-result p0

    .line 32
    const/4 v0, 0x1

    .line 33
    if-nez p0, :cond_1

    .line 34
    .line 35
    if-eqz p2, :cond_2

    .line 36
    .line 37
    invoke-virtual {p1}, Landroid/view/View;->isFocusable()Z

    .line 38
    .line 39
    .line 40
    move-result p0

    .line 41
    if-eqz p0, :cond_2

    .line 42
    .line 43
    :cond_1
    move v1, v0

    .line 44
    :cond_2
    :goto_0
    return v1
.end method

.method public final E()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lmtg;->j:Lmti;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Lmti;->c()Z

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

.method public final F()Z
    .locals 2

    .line 1
    iget-object v0, p0, Lmtg;->z:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    if-eqz v1, :cond_1

    .line 10
    .line 11
    invoke-static {v0}, Ltrw;->L(Landroid/view/View;)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_1

    .line 16
    .line 17
    invoke-virtual {v1}, Lmtg;->x()Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-eqz v0, :cond_1

    .line 22
    .line 23
    invoke-virtual {v1}, Lmtg;->F()Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-nez v0, :cond_2

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    const/4 v1, 0x0

    .line 31
    :cond_1
    :goto_0
    invoke-direct {p0}, Lmtg;->K()Landroid/widget/EditText;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    if-eqz v0, :cond_3

    .line 36
    .line 37
    invoke-virtual {v0}, Landroid/widget/EditText;->requestFocus()Z

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    if-eqz v0, :cond_3

    .line 42
    .line 43
    :cond_2
    const/4 p0, 0x1

    .line 44
    goto :goto_1

    .line 45
    :cond_3
    iget-object v0, p0, Lmtg;->a:Landroid/view/ViewGroup;

    .line 46
    .line 47
    invoke-direct {p0, v0, v1}, Lmtg;->am(Landroid/view/View;Lmtg;)Z

    .line 48
    .line 49
    .line 50
    move-result p0

    .line 51
    :goto_1
    return p0
.end method

.method public final G(Landroid/view/View;)Lmtg;
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Lmtg;->a:Landroid/view/ViewGroup;

    .line 4
    .line 5
    if-eq p1, p0, :cond_0

    .line 6
    .line 7
    invoke-static {p1}, Lotv;->r(Landroid/view/View;)Lmtg;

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

.method public final a(Landroid/view/View;ZZLjava/util/Set;)Landroid/view/View;
    .locals 7

    .line 1
    iget-object v1, p0, Lmtg;->a:Landroid/view/ViewGroup;

    .line 2
    .line 3
    invoke-virtual {p0, v1, p4}, Lmtg;->p(Landroid/view/View;Ljava/util/Set;)V

    .line 4
    .line 5
    .line 6
    const/4 p4, 0x1

    .line 7
    if-eqz p3, :cond_1

    .line 8
    .line 9
    invoke-virtual {p1}, Landroid/view/View;->isFocusable()Z

    .line 10
    .line 11
    .line 12
    move-result p3

    .line 13
    if-eqz p3, :cond_0

    .line 14
    .line 15
    invoke-virtual {p1}, Landroid/view/View;->isFocusableInTouchMode()Z

    .line 16
    .line 17
    .line 18
    move-result p3

    .line 19
    if-nez p3, :cond_1

    .line 20
    .line 21
    :cond_0
    invoke-virtual {p0, p1, p4}, Lmtg;->u(Landroid/view/View;Z)V

    .line 22
    .line 23
    .line 24
    :cond_1
    invoke-virtual {p0, v1}, Lmtg;->q(Landroid/view/View;)V

    .line 25
    .line 26
    .line 27
    const/4 p3, 0x0

    .line 28
    if-eq p1, v1, :cond_c

    .line 29
    .line 30
    invoke-static {p1}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/View;)Z

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    if-nez v0, :cond_2

    .line 35
    .line 36
    new-instance v0, Lkam;

    .line 37
    .line 38
    const/16 v2, 0x9

    .line 39
    .line 40
    invoke-direct {v0, v2}, Lkam;-><init>(I)V

    .line 41
    .line 42
    .line 43
    invoke-static {p1, v0}, Ltrw;->n(Landroid/view/View;Ljava/util/function/Predicate;)Landroid/view/ViewGroup;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    :cond_2
    move-object v2, p1

    .line 48
    if-nez v2, :cond_3

    .line 49
    .line 50
    invoke-virtual {p0}, Lmtg;->t()V

    .line 51
    .line 52
    .line 53
    goto :goto_5

    .line 54
    :cond_3
    const/16 p1, 0x11

    .line 55
    .line 56
    const/16 v6, 0x42

    .line 57
    .line 58
    if-eq p4, p2, :cond_4

    .line 59
    .line 60
    move v3, v6

    .line 61
    goto :goto_0

    .line 62
    :cond_4
    move v3, p1

    .line 63
    :goto_0
    const/4 v4, 0x1

    .line 64
    const/4 v5, 0x0

    .line 65
    move-object v0, p0

    .line 66
    invoke-virtual/range {v0 .. v5}, Lmtg;->b(Landroid/view/ViewGroup;Landroid/view/View;IZLandroid/graphics/Rect;)Landroid/view/View;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    if-nez p0, :cond_9

    .line 71
    .line 72
    iget-object p0, v0, Lmtg;->b:Landroid/view/FocusFinder;

    .line 73
    .line 74
    if-eq p4, p2, :cond_5

    .line 75
    .line 76
    const/16 v3, 0x82

    .line 77
    .line 78
    goto :goto_1

    .line 79
    :cond_5
    const/16 v3, 0x21

    .line 80
    .line 81
    :goto_1
    invoke-static {p0, v1, v2, v3}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/FocusFinder;Landroid/view/View;Landroid/view/View;I)Landroid/view/View;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    if-eqz p0, :cond_6

    .line 86
    .line 87
    invoke-static {p0}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/View;)Z

    .line 88
    .line 89
    .line 90
    move-result v2

    .line 91
    if-nez v2, :cond_6

    .line 92
    .line 93
    move-object p0, p3

    .line 94
    :cond_6
    move-object v2, p0

    .line 95
    :goto_2
    if-eqz v2, :cond_9

    .line 96
    .line 97
    if-eq p4, p2, :cond_7

    .line 98
    .line 99
    move v3, p1

    .line 100
    goto :goto_3

    .line 101
    :cond_7
    move v3, v6

    .line 102
    :goto_3
    const/4 v4, 0x1

    .line 103
    const/4 v5, 0x0

    .line 104
    invoke-virtual/range {v0 .. v5}, Lmtg;->b(Landroid/view/ViewGroup;Landroid/view/View;IZLandroid/graphics/Rect;)Landroid/view/View;

    .line 105
    .line 106
    .line 107
    move-result-object v2

    .line 108
    if-eqz v2, :cond_8

    .line 109
    .line 110
    move-object p0, v2

    .line 111
    :cond_8
    goto :goto_2

    .line 112
    :cond_9
    instance-of p1, p0, Landroid/view/ViewGroup;

    .line 113
    .line 114
    if-eqz p1, :cond_b

    .line 115
    .line 116
    move-object p1, p0

    .line 117
    check-cast p1, Landroid/view/ViewGroup;

    .line 118
    .line 119
    invoke-virtual {v0, p0}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 120
    .line 121
    .line 122
    move-result-object p2

    .line 123
    if-nez p2, :cond_b

    .line 124
    .line 125
    invoke-virtual {p0}, Landroid/view/View;->isFocusable()Z

    .line 126
    .line 127
    .line 128
    move-result p2

    .line 129
    if-eqz p2, :cond_a

    .line 130
    .line 131
    invoke-virtual {p0}, Landroid/view/View;->isFocusableInTouchMode()Z

    .line 132
    .line 133
    .line 134
    move-result p2

    .line 135
    if-nez p2, :cond_b

    .line 136
    .line 137
    :cond_a
    iget-object p0, v0, Lmtg;->b:Landroid/view/FocusFinder;

    .line 138
    .line 139
    invoke-virtual {p0, p1, p3, v6}, Landroid/view/FocusFinder;->findNextFocus(Landroid/view/ViewGroup;Landroid/view/View;I)Landroid/view/View;

    .line 140
    .line 141
    .line 142
    move-result-object p3

    .line 143
    goto :goto_4

    .line 144
    :cond_b
    move-object p3, p0

    .line 145
    goto :goto_4

    .line 146
    :cond_c
    move-object v0, p0

    .line 147
    :goto_4
    invoke-virtual {v0}, Lmtg;->t()V

    .line 148
    .line 149
    .line 150
    :goto_5
    return-object p3
.end method

.method public final b(Landroid/view/ViewGroup;Landroid/view/View;IZLandroid/graphics/Rect;)Landroid/view/View;
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p4, :cond_0

    .line 3
    .line 4
    iget-object v1, p0, Lmtg;->b:Landroid/view/FocusFinder;

    .line 5
    .line 6
    invoke-static {v1, p1, p2, p3}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/FocusFinder;Landroid/view/View;Landroid/view/View;I)Landroid/view/View;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    if-eqz v1, :cond_2

    .line 11
    .line 12
    invoke-static {v1}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/View;)Z

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    if-nez v2, :cond_2

    .line 17
    .line 18
    move-object v1, v0

    .line 19
    goto :goto_1

    .line 20
    :cond_0
    if-eqz p5, :cond_1

    .line 21
    .line 22
    iget-object v1, p0, Lmtg;->d:Landroid/graphics/Rect;

    .line 23
    .line 24
    invoke-virtual {p1, v1}, Landroid/view/ViewGroup;->getGlobalVisibleRect(Landroid/graphics/Rect;)Z

    .line 25
    .line 26
    .line 27
    move-result v2

    .line 28
    if-eqz v2, :cond_1

    .line 29
    .line 30
    iget-object v2, p0, Lmtg;->c:Landroid/graphics/Rect;

    .line 31
    .line 32
    invoke-virtual {v2, p5}, Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V

    .line 33
    .line 34
    .line 35
    iget v3, v1, Landroid/graphics/Rect;->left:I

    .line 36
    .line 37
    neg-int v3, v3

    .line 38
    iget v1, v1, Landroid/graphics/Rect;->top:I

    .line 39
    .line 40
    neg-int v1, v1

    .line 41
    invoke-virtual {v2, v3, v1}, Landroid/graphics/Rect;->offset(II)V

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_1
    iget-object v1, p0, Lmtg;->c:Landroid/graphics/Rect;

    .line 46
    .line 47
    invoke-static {p2, p1, v1}, Ltrw;->D(Landroid/view/View;Landroid/view/ViewGroup;Landroid/graphics/Rect;)V

    .line 48
    .line 49
    .line 50
    :goto_0
    iget-object v1, p0, Lmtg;->c:Landroid/graphics/Rect;

    .line 51
    .line 52
    invoke-static {v1, p3}, Lmtg;->d(Landroid/graphics/Rect;I)V

    .line 53
    .line 54
    .line 55
    iget-object v2, p0, Lmtg;->b:Landroid/view/FocusFinder;

    .line 56
    .line 57
    invoke-virtual {v2, p1, v1, p3}, Landroid/view/FocusFinder;->findNextFocusFromRect(Landroid/view/ViewGroup;Landroid/graphics/Rect;I)Landroid/view/View;

    .line 58
    .line 59
    .line 60
    move-result-object v1

    .line 61
    :cond_2
    :goto_1
    if-eqz v1, :cond_8

    .line 62
    .line 63
    const/16 v2, 0x11

    .line 64
    .line 65
    if-eq p3, v2, :cond_3

    .line 66
    .line 67
    const/16 v2, 0x42

    .line 68
    .line 69
    if-ne p3, v2, :cond_8

    .line 70
    .line 71
    move p3, v2

    .line 72
    :cond_3
    invoke-direct {p0, p1, v1, p2, p5}, Lmtg;->ag(Landroid/view/ViewGroup;Landroid/view/View;Landroid/view/View;Landroid/graphics/Rect;)Z

    .line 73
    .line 74
    .line 75
    move-result v2

    .line 76
    if-nez v2, :cond_8

    .line 77
    .line 78
    invoke-virtual {p2}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 79
    .line 80
    .line 81
    move-result-object v1

    .line 82
    :goto_2
    if-eq v1, p1, :cond_7

    .line 83
    .line 84
    instance-of v2, v1, Landroid/view/ViewGroup;

    .line 85
    .line 86
    if-eqz v2, :cond_7

    .line 87
    .line 88
    move-object v2, v1

    .line 89
    check-cast v2, Landroid/view/ViewGroup;

    .line 90
    .line 91
    iget-object v3, p0, Lmtg;->b:Landroid/view/FocusFinder;

    .line 92
    .line 93
    if-eqz p4, :cond_4

    .line 94
    .line 95
    invoke-static {v3, v2, p2, p3}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/FocusFinder;Landroid/view/View;Landroid/view/View;I)Landroid/view/View;

    .line 96
    .line 97
    .line 98
    move-result-object v3

    .line 99
    goto :goto_3

    .line 100
    :cond_4
    invoke-virtual {v3, v2, p2, p3}, Landroid/view/FocusFinder;->findNextFocus(Landroid/view/ViewGroup;Landroid/view/View;I)Landroid/view/View;

    .line 101
    .line 102
    .line 103
    move-result-object v3

    .line 104
    :goto_3
    if-eqz v3, :cond_6

    .line 105
    .line 106
    invoke-direct {p0, v2, v3, p2, p5}, Lmtg;->ag(Landroid/view/ViewGroup;Landroid/view/View;Landroid/view/View;Landroid/graphics/Rect;)Z

    .line 107
    .line 108
    .line 109
    move-result v2

    .line 110
    if-eqz v2, :cond_6

    .line 111
    .line 112
    if-eqz p4, :cond_5

    .line 113
    .line 114
    invoke-static {v3}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/View;)Z

    .line 115
    .line 116
    .line 117
    move-result v2

    .line 118
    if-eqz v2, :cond_6

    .line 119
    .line 120
    :cond_5
    move-object v0, v3

    .line 121
    :cond_6
    invoke-interface {v1}, Landroid/view/ViewParent;->getParent()Landroid/view/ViewParent;

    .line 122
    .line 123
    .line 124
    move-result-object v1

    .line 125
    goto :goto_2

    .line 126
    :cond_7
    move-object v1, v0

    .line 127
    :cond_8
    return-object v1
.end method

.method public final c(Landroid/view/ViewGroup;Z)Landroid/view/View;
    .locals 4

    .line 1
    invoke-virtual {p1}, Landroid/view/ViewGroup;->isFocusable()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p1}, Landroid/view/ViewGroup;->isFocusableInTouchMode()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_5

    .line 12
    .line 13
    :cond_0
    iget-object v0, p0, Lmtg;->b:Landroid/view/FocusFinder;

    .line 14
    .line 15
    const/4 v1, 0x1

    .line 16
    if-eq v1, p2, :cond_1

    .line 17
    .line 18
    const/4 v1, 0x2

    .line 19
    :cond_1
    const/4 v2, 0x0

    .line 20
    invoke-virtual {v0, p1, v2, v1}, Landroid/view/FocusFinder;->findNextFocus(Landroid/view/ViewGroup;Landroid/view/View;I)Landroid/view/View;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    if-nez v3, :cond_3

    .line 25
    .line 26
    invoke-virtual {p0}, Lmtg;->B()Z

    .line 27
    .line 28
    .line 29
    move-result v3

    .line 30
    if-eq p2, v3, :cond_2

    .line 31
    .line 32
    const/16 p2, 0x11

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_2
    const/16 p2, 0x42

    .line 36
    .line 37
    :goto_0
    invoke-virtual {v0, p1, v2, p2}, Landroid/view/FocusFinder;->findNextFocus(Landroid/view/ViewGroup;Landroid/view/View;I)Landroid/view/View;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    goto :goto_1

    .line 42
    :cond_3
    move-object p1, v3

    .line 43
    :goto_1
    if-eqz p1, :cond_5

    .line 44
    .line 45
    invoke-virtual {p1}, Landroid/view/View;->isFocusable()Z

    .line 46
    .line 47
    .line 48
    move-result p2

    .line 49
    if-nez p2, :cond_5

    .line 50
    .line 51
    invoke-virtual {p0, p1}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 52
    .line 53
    .line 54
    move-result-object p2

    .line 55
    if-nez p2, :cond_5

    .line 56
    .line 57
    instance-of p2, p1, Landroid/view/ViewGroup;

    .line 58
    .line 59
    if-eqz p2, :cond_5

    .line 60
    .line 61
    check-cast p1, Landroid/view/ViewGroup;

    .line 62
    .line 63
    invoke-virtual {v0, p1, p1, v1}, Landroid/view/FocusFinder;->findNextFocus(Landroid/view/ViewGroup;Landroid/view/View;I)Landroid/view/View;

    .line 64
    .line 65
    .line 66
    move-result-object p2

    .line 67
    if-eq p2, p1, :cond_4

    .line 68
    .line 69
    move-object p1, p2

    .line 70
    goto :goto_1

    .line 71
    :cond_4
    move-object p1, v2

    .line 72
    :cond_5
    return-object p1
.end method

.method public final e()V
    .locals 2

    .line 1
    iget-object v0, p0, Lmtg;->h:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0, v0}, Lmtg;->T(Landroid/view/View;)V

    .line 6
    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    iput-object v1, p0, Lmtg;->h:Landroid/view/View;

    .line 10
    .line 11
    iget-object p0, p0, Lmtg;->u:Lmsw;

    .line 12
    .line 13
    invoke-virtual {p0, v0}, Lmsw;->c(Landroid/view/View;)V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final f(Landroid/view/View;)V
    .locals 2

    .line 1
    invoke-virtual {p0, p1}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    invoke-static {p1}, Lmtg;->af(Landroid/view/View;)Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    const/4 v1, 0x1

    .line 15
    :cond_0
    invoke-direct {p0, p1, v1}, Lmtg;->Q(Landroid/view/View;Z)V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public final g(I)V
    .locals 4

    .line 1
    invoke-direct {p0}, Lmtg;->N()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lmtg;->e()V

    .line 5
    .line 6
    .line 7
    sget-object v0, Lnqi;->b:Lnqi;

    .line 8
    .line 9
    new-instance v1, Lncs;

    .line 10
    .line 11
    const/4 v2, 0x1

    .line 12
    invoke-direct {v1, p0, p1, v2}, Lncs;-><init>(Ljava/lang/Object;II)V

    .line 13
    .line 14
    .line 15
    const-wide/16 v2, 0xc8

    .line 16
    .line 17
    sget-object p1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 18
    .line 19
    invoke-interface {v0, v1, v2, v3, p1}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    iput-object p1, p0, Lmtg;->m:Lycd;

    .line 24
    .line 25
    return-void
.end method

.method public final h(ILandroid/graphics/Rect;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lmtg;->h:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-static {v0, p2}, Lmtg;->H(Landroid/view/View;Landroid/graphics/Rect;)Landroid/graphics/Rect;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    new-instance v2, Lmsx;

    .line 10
    .line 11
    invoke-direct {v2, p0, v0, p1, p2}, Lmsx;-><init>(Lmtg;Landroid/view/View;ILandroid/graphics/Rect;)V

    .line 12
    .line 13
    .line 14
    invoke-direct {p0, v2, p1, v1}, Lmtg;->ak(Ljava/util/function/Function;ILandroid/graphics/Rect;)Z

    .line 15
    .line 16
    .line 17
    move-result p2

    .line 18
    if-nez p2, :cond_1

    .line 19
    .line 20
    iget-object p2, p0, Lmtg;->j:Lmti;

    .line 21
    .line 22
    if-eqz p2, :cond_0

    .line 23
    .line 24
    invoke-interface {p2, p1, v1}, Lmti;->a(ILandroid/graphics/Rect;)V

    .line 25
    .line 26
    .line 27
    :cond_0
    iget-object p1, p0, Lmtg;->h:Landroid/view/View;

    .line 28
    .line 29
    if-ne p1, v0, :cond_1

    .line 30
    .line 31
    iget-object p1, p0, Lmtg;->a:Landroid/view/ViewGroup;

    .line 32
    .line 33
    if-eq v0, p1, :cond_1

    .line 34
    .line 35
    invoke-static {p1, v0}, Ltrw;->K(Landroid/view/View;Landroid/view/View;)Z

    .line 36
    .line 37
    .line 38
    move-result p1

    .line 39
    if-nez p1, :cond_1

    .line 40
    .line 41
    invoke-virtual {v0}, Landroid/view/View;->getId()I

    .line 42
    .line 43
    .line 44
    move-result p1

    .line 45
    invoke-virtual {p0, p1}, Lmtg;->g(I)V

    .line 46
    .line 47
    .line 48
    :cond_1
    return-void
.end method

.method public final i(ILandroid/graphics/Rect;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lmtg;->h:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    and-int/2addr p1, v1

    .line 7
    if-eq v1, p1, :cond_0

    .line 8
    .line 9
    const/4 v2, 0x2

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    move v2, v1

    .line 12
    :goto_0
    const/4 v3, 0x0

    .line 13
    if-eq v1, p1, :cond_1

    .line 14
    .line 15
    move v1, v3

    .line 16
    :cond_1
    new-instance p1, Lmsy;

    .line 17
    .line 18
    invoke-direct {p1, p0, v0, v1, v3}, Lmsy;-><init>(Ljava/lang/Object;Ljava/lang/Object;ZI)V

    .line 19
    .line 20
    .line 21
    const/4 v1, 0x0

    .line 22
    invoke-direct {p0, p1, v2, v1}, Lmtg;->ak(Ljava/util/function/Function;ILandroid/graphics/Rect;)Z

    .line 23
    .line 24
    .line 25
    move-result p1

    .line 26
    if-nez p1, :cond_2

    .line 27
    .line 28
    iget-object p0, p0, Lmtg;->j:Lmti;

    .line 29
    .line 30
    if-eqz p0, :cond_2

    .line 31
    .line 32
    invoke-static {v0, p2}, Lmtg;->H(Landroid/view/View;Landroid/graphics/Rect;)Landroid/graphics/Rect;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    invoke-interface {p0, v2, p1}, Lmti;->a(ILandroid/graphics/Rect;)V

    .line 37
    .line 38
    .line 39
    :cond_2
    return-void
.end method

.method public final j()V
    .locals 4

    .line 1
    iget-object v0, p0, Lmtg;->h:Landroid/view/View;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lmtg;->m:Lycd;

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Lmtg;->l:Ljava/util/concurrent/Future;

    .line 12
    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    move v2, v1

    .line 16
    :cond_0
    invoke-direct {p0}, Lmtg;->N()V

    .line 17
    .line 18
    .line 19
    iget-object v0, p0, Lmtg;->n:Lycd;

    .line 20
    .line 21
    const/4 v3, 0x0

    .line 22
    if-eqz v0, :cond_1

    .line 23
    .line 24
    invoke-interface {v0, v1}, Lycd;->cancel(Z)Z

    .line 25
    .line 26
    .line 27
    iput-object v3, p0, Lmtg;->n:Lycd;

    .line 28
    .line 29
    :cond_1
    invoke-virtual {p0}, Lmtg;->t()V

    .line 30
    .line 31
    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    invoke-virtual {p0}, Lmtg;->e()V

    .line 35
    .line 36
    .line 37
    :cond_2
    iput-boolean v1, p0, Lmtg;->C:Z

    .line 38
    .line 39
    iput-object v3, p0, Lmtg;->j:Lmti;

    .line 40
    .line 41
    return-void
.end method

.method public final k(ILandroid/view/ViewGroup;Landroid/view/ViewGroup;Landroid/view/View;)V
    .locals 8

    .line 1
    const/4 v0, -0x1

    .line 2
    invoke-virtual {p2, v0}, Landroid/view/ViewGroup;->canScrollHorizontally(I)Z

    .line 3
    .line 4
    .line 5
    move-result v1

    .line 6
    const/4 v2, 0x1

    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p2, v2}, Landroid/view/ViewGroup;->canScrollHorizontally(I)Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-nez v1, :cond_0

    .line 14
    .line 15
    if-eqz p3, :cond_0

    .line 16
    .line 17
    move-object v1, p3

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    move-object v1, p2

    .line 20
    :goto_0
    invoke-virtual {v1}, Landroid/view/ViewGroup;->getWidth()I

    .line 21
    .line 22
    .line 23
    move-result v3

    .line 24
    invoke-virtual {p2}, Landroid/view/ViewGroup;->getHeight()I

    .line 25
    .line 26
    .line 27
    move-result v4

    .line 28
    const/4 v5, 0x0

    .line 29
    if-lez v3, :cond_1

    .line 30
    .line 31
    shr-int/lit8 v6, v3, 0x1

    .line 32
    .line 33
    invoke-static {v2, v6}, Ljava/lang/Math;->max(II)I

    .line 34
    .line 35
    .line 36
    move-result v6

    .line 37
    goto :goto_1

    .line 38
    :cond_1
    move v6, v5

    .line 39
    :goto_1
    if-lez v4, :cond_2

    .line 40
    .line 41
    shr-int/lit8 v7, v4, 0x1

    .line 42
    .line 43
    invoke-static {v2, v7}, Ljava/lang/Math;->max(II)I

    .line 44
    .line 45
    .line 46
    move-result v7

    .line 47
    goto :goto_2

    .line 48
    :cond_2
    move v7, v5

    .line 49
    :goto_2
    iget-object p0, p0, Lmtg;->c:Landroid/graphics/Rect;

    .line 50
    .line 51
    invoke-static {p4, p2, p0}, Ltrw;->D(Landroid/view/View;Landroid/view/ViewGroup;Landroid/graphics/Rect;)V

    .line 52
    .line 53
    .line 54
    const/16 p4, 0x11

    .line 55
    .line 56
    if-eq p1, p4, :cond_5

    .line 57
    .line 58
    const/16 p4, 0x21

    .line 59
    .line 60
    if-eq p1, p4, :cond_4

    .line 61
    .line 62
    const/16 p4, 0x42

    .line 63
    .line 64
    if-eq p1, p4, :cond_3

    .line 65
    .line 66
    const/16 p4, 0x82

    .line 67
    .line 68
    if-ne p1, p4, :cond_6

    .line 69
    .line 70
    invoke-virtual {p2, v2}, Landroid/view/ViewGroup;->canScrollVertically(I)Z

    .line 71
    .line 72
    .line 73
    move-result p1

    .line 74
    if-eqz p1, :cond_6

    .line 75
    .line 76
    div-int/lit8 v4, v4, 0x2

    .line 77
    .line 78
    iget p0, p0, Landroid/graphics/Rect;->bottom:I

    .line 79
    .line 80
    sub-int/2addr p0, v4

    .line 81
    invoke-static {v7, p0}, Ljava/lang/Math;->max(II)I

    .line 82
    .line 83
    .line 84
    move-result p0

    .line 85
    goto :goto_3

    .line 86
    :cond_3
    invoke-virtual {v1, v2}, Landroid/view/ViewGroup;->canScrollHorizontally(I)Z

    .line 87
    .line 88
    .line 89
    move-result p1

    .line 90
    if-eqz p1, :cond_6

    .line 91
    .line 92
    div-int/lit8 v3, v3, 0x2

    .line 93
    .line 94
    iget p0, p0, Landroid/graphics/Rect;->right:I

    .line 95
    .line 96
    sub-int/2addr p0, v3

    .line 97
    invoke-static {v6, p0}, Ljava/lang/Math;->max(II)I

    .line 98
    .line 99
    .line 100
    move-result p0

    .line 101
    goto :goto_4

    .line 102
    :cond_4
    invoke-virtual {p2, v0}, Landroid/view/ViewGroup;->canScrollVertically(I)Z

    .line 103
    .line 104
    .line 105
    move-result p1

    .line 106
    if-eqz p1, :cond_6

    .line 107
    .line 108
    neg-int p1, v7

    .line 109
    div-int/lit8 v4, v4, 0x2

    .line 110
    .line 111
    iget p0, p0, Landroid/graphics/Rect;->top:I

    .line 112
    .line 113
    sub-int/2addr p0, v4

    .line 114
    invoke-static {p1, p0}, Ljava/lang/Math;->min(II)I

    .line 115
    .line 116
    .line 117
    move-result p0

    .line 118
    :goto_3
    move p1, p0

    .line 119
    move p0, v5

    .line 120
    goto :goto_5

    .line 121
    :cond_5
    invoke-virtual {v1, v0}, Landroid/view/ViewGroup;->canScrollHorizontally(I)Z

    .line 122
    .line 123
    .line 124
    move-result p1

    .line 125
    if-eqz p1, :cond_6

    .line 126
    .line 127
    neg-int p1, v6

    .line 128
    div-int/lit8 v3, v3, 0x2

    .line 129
    .line 130
    iget p0, p0, Landroid/graphics/Rect;->left:I

    .line 131
    .line 132
    sub-int/2addr p0, v3

    .line 133
    invoke-static {p1, p0}, Ljava/lang/Math;->min(II)I

    .line 134
    .line 135
    .line 136
    move-result p0

    .line 137
    :goto_4
    move p1, v5

    .line 138
    goto :goto_5

    .line 139
    :cond_6
    move p0, v5

    .line 140
    move p1, p0

    .line 141
    :goto_5
    if-nez p0, :cond_7

    .line 142
    .line 143
    if-eqz p1, :cond_9

    .line 144
    .line 145
    move p0, v5

    .line 146
    :cond_7
    if-nez p3, :cond_8

    .line 147
    .line 148
    move v2, v5

    .line 149
    :cond_8
    invoke-static {v2, p2, p0, p1}, Lmtg;->W(ZLandroid/view/ViewGroup;II)V

    .line 150
    .line 151
    .line 152
    :cond_9
    return-void
.end method

.method public final l(Landroid/view/View;Landroid/view/ViewGroup;ZI)V
    .locals 8

    .line 1
    iget-object v0, p0, Lmtg;->s:Landroid/view/View;

    .line 2
    .line 3
    instance-of v1, v0, Landroid/view/ViewGroup;

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    iget-object v1, p0, Lmtg;->a:Landroid/view/ViewGroup;

    .line 8
    .line 9
    invoke-static {v0, v1}, Ltrw;->K(Landroid/view/View;Landroid/view/View;)Z

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    if-eqz v2, :cond_0

    .line 14
    .line 15
    iget-object v2, p0, Lmtg;->c:Landroid/graphics/Rect;

    .line 16
    .line 17
    check-cast v0, Landroid/view/ViewGroup;

    .line 18
    .line 19
    invoke-static {v1, v0, v2}, Ltrw;->D(Landroid/view/View;Landroid/view/ViewGroup;Landroid/graphics/Rect;)V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    iget-object v1, p0, Lmtg;->a:Landroid/view/ViewGroup;

    .line 24
    .line 25
    iget-object v2, p0, Lmtg;->c:Landroid/graphics/Rect;

    .line 26
    .line 27
    invoke-static {v1, v0, v2}, Ltrw;->G(Landroid/view/View;Landroid/view/View;Landroid/graphics/Rect;)V

    .line 28
    .line 29
    .line 30
    :goto_0
    iget-object v0, p0, Lmtg;->a:Landroid/view/ViewGroup;

    .line 31
    .line 32
    iget-object v1, p0, Lmtg;->d:Landroid/graphics/Rect;

    .line 33
    .line 34
    invoke-static {p2, v0, v1}, Ltrw;->D(Landroid/view/View;Landroid/view/ViewGroup;Landroid/graphics/Rect;)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {p0}, Lmtg;->B()Z

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    if-eqz v0, :cond_1

    .line 42
    .line 43
    iget v0, v1, Landroid/graphics/Rect;->right:I

    .line 44
    .line 45
    invoke-virtual {p2}, Landroid/view/ViewGroup;->getWidth()I

    .line 46
    .line 47
    .line 48
    move-result v2

    .line 49
    invoke-static {v0, v2}, Ljava/lang/Math;->min(II)I

    .line 50
    .line 51
    .line 52
    move-result v0

    .line 53
    goto :goto_1

    .line 54
    :cond_1
    iget-object v0, p0, Lmtg;->c:Landroid/graphics/Rect;

    .line 55
    .line 56
    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    iget v2, v1, Landroid/graphics/Rect;->left:I

    .line 61
    .line 62
    sub-int/2addr v0, v2

    .line 63
    invoke-virtual {p2}, Landroid/view/ViewGroup;->getWidth()I

    .line 64
    .line 65
    .line 66
    move-result v2

    .line 67
    invoke-static {v0, v2}, Ljava/lang/Math;->min(II)I

    .line 68
    .line 69
    .line 70
    move-result v0

    .line 71
    :goto_1
    iget-object v2, p0, Lmtg;->c:Landroid/graphics/Rect;

    .line 72
    .line 73
    invoke-virtual {v2}, Landroid/graphics/Rect;->height()I

    .line 74
    .line 75
    .line 76
    move-result v3

    .line 77
    iget v4, v1, Landroid/graphics/Rect;->top:I

    .line 78
    .line 79
    sub-int/2addr v3, v4

    .line 80
    invoke-virtual {p2}, Landroid/view/ViewGroup;->getHeight()I

    .line 81
    .line 82
    .line 83
    move-result v4

    .line 84
    invoke-static {v3, v4}, Ljava/lang/Math;->min(II)I

    .line 85
    .line 86
    .line 87
    move-result v3

    .line 88
    invoke-static {p1, p2, v2}, Ltrw;->D(Landroid/view/View;Landroid/view/ViewGroup;Landroid/graphics/Rect;)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {p1}, Landroid/view/View;->getWidth()I

    .line 92
    .line 93
    .line 94
    move-result v4

    .line 95
    const/16 v5, 0x11

    .line 96
    .line 97
    if-le v4, v0, :cond_3

    .line 98
    .line 99
    if-ne p4, v5, :cond_2

    .line 100
    .line 101
    iget v4, v2, Landroid/graphics/Rect;->right:I

    .line 102
    .line 103
    sub-int/2addr v4, v0

    .line 104
    goto :goto_2

    .line 105
    :cond_2
    iget v4, v2, Landroid/graphics/Rect;->left:I

    .line 106
    .line 107
    goto :goto_2

    .line 108
    :cond_3
    iget v4, v2, Landroid/graphics/Rect;->left:I

    .line 109
    .line 110
    invoke-virtual {p1}, Landroid/view/View;->getWidth()I

    .line 111
    .line 112
    .line 113
    move-result v6

    .line 114
    div-int/lit8 v6, v6, 0x2

    .line 115
    .line 116
    add-int/2addr v4, v6

    .line 117
    div-int/lit8 v6, v0, 0x2

    .line 118
    .line 119
    sub-int/2addr v4, v6

    .line 120
    :goto_2
    invoke-virtual {p1}, Landroid/view/View;->getHeight()I

    .line 121
    .line 122
    .line 123
    move-result v6

    .line 124
    const/16 v7, 0x21

    .line 125
    .line 126
    if-le v6, v3, :cond_5

    .line 127
    .line 128
    if-ne p4, v7, :cond_4

    .line 129
    .line 130
    iget p1, v2, Landroid/graphics/Rect;->bottom:I

    .line 131
    .line 132
    sub-int/2addr p1, v3

    .line 133
    goto :goto_3

    .line 134
    :cond_4
    iget p1, v2, Landroid/graphics/Rect;->top:I

    .line 135
    .line 136
    goto :goto_3

    .line 137
    :cond_5
    iget v6, v2, Landroid/graphics/Rect;->top:I

    .line 138
    .line 139
    invoke-virtual {p1}, Landroid/view/View;->getHeight()I

    .line 140
    .line 141
    .line 142
    move-result p1

    .line 143
    sub-int/2addr p1, v3

    .line 144
    div-int/lit8 p1, p1, 0x2

    .line 145
    .line 146
    add-int/2addr p1, v6

    .line 147
    :goto_3
    invoke-virtual {p0}, Lmtg;->B()Z

    .line 148
    .line 149
    .line 150
    move-result p0

    .line 151
    if-eqz p0, :cond_6

    .line 152
    .line 153
    iget p0, v1, Landroid/graphics/Rect;->left:I

    .line 154
    .line 155
    add-int/2addr v4, p0

    .line 156
    :cond_6
    const/16 p0, 0x42

    .line 157
    .line 158
    const/4 v1, 0x0

    .line 159
    if-ne p4, p0, :cond_7

    .line 160
    .line 161
    iget p0, v2, Landroid/graphics/Rect;->left:I

    .line 162
    .line 163
    if-ltz p0, :cond_7

    .line 164
    .line 165
    invoke-static {v1, v4}, Ljava/lang/Math;->max(II)I

    .line 166
    .line 167
    .line 168
    move-result v4

    .line 169
    goto :goto_4

    .line 170
    :cond_7
    if-ne p4, v5, :cond_8

    .line 171
    .line 172
    iget p0, v2, Landroid/graphics/Rect;->right:I

    .line 173
    .line 174
    if-gt p0, v0, :cond_8

    .line 175
    .line 176
    invoke-static {v1, v4}, Ljava/lang/Math;->min(II)I

    .line 177
    .line 178
    .line 179
    move-result v4

    .line 180
    goto :goto_4

    .line 181
    :cond_8
    const/16 p0, 0x82

    .line 182
    .line 183
    if-ne p4, p0, :cond_9

    .line 184
    .line 185
    iget p0, v2, Landroid/graphics/Rect;->top:I

    .line 186
    .line 187
    if-ltz p0, :cond_9

    .line 188
    .line 189
    invoke-static {v1, p1}, Ljava/lang/Math;->max(II)I

    .line 190
    .line 191
    .line 192
    move-result p1

    .line 193
    goto :goto_4

    .line 194
    :cond_9
    if-ne p4, v7, :cond_a

    .line 195
    .line 196
    iget p0, v2, Landroid/graphics/Rect;->bottom:I

    .line 197
    .line 198
    if-gt p0, v3, :cond_a

    .line 199
    .line 200
    invoke-static {v1, p1}, Ljava/lang/Math;->min(II)I

    .line 201
    .line 202
    .line 203
    move-result p1

    .line 204
    :cond_a
    :goto_4
    invoke-static {p3, p2, v4, p1}, Lmtg;->W(ZLandroid/view/ViewGroup;II)V

    .line 205
    .line 206
    .line 207
    return-void
.end method

.method public final m(I)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lmtg;->n(I)V

    .line 2
    .line 3
    .line 4
    iget-object p1, p0, Lmtg;->h:Landroid/view/View;

    .line 5
    .line 6
    if-nez p1, :cond_0

    .line 7
    .line 8
    invoke-direct {p0}, Lmtg;->O()V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p0}, Lmtg;->w()V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lmtg;->k:Lmtj;

    .line 15
    .line 16
    if-eqz p0, :cond_0

    .line 17
    .line 18
    const/4 p1, 0x0

    .line 19
    invoke-interface {p0, p1}, Lmtj;->a(Z)V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void
.end method

.method final n(I)V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    move-object v1, v0

    .line 3
    :goto_0
    iget-object v2, p0, Lmtg;->a:Landroid/view/ViewGroup;

    .line 4
    .line 5
    invoke-direct {p0, v2, p1, v1}, Lmtg;->I(Landroid/view/ViewGroup;ILjava/util/Set;)Landroid/view/View;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    instance-of v3, v2, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 10
    .line 11
    if-eqz v3, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0}, Lmtg;->E()Z

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    if-eqz v3, :cond_0

    .line 18
    .line 19
    iget-object p0, p0, Lmtg;->j:Lmti;

    .line 20
    .line 21
    if-eqz p0, :cond_2

    .line 22
    .line 23
    const/4 p1, -0x6

    .line 24
    invoke-interface {p0, p1, v0}, Lmti;->a(ILandroid/graphics/Rect;)V

    .line 25
    .line 26
    .line 27
    goto :goto_1

    .line 28
    :cond_0
    if-eqz v2, :cond_2

    .line 29
    .line 30
    const/4 v3, 0x0

    .line 31
    invoke-direct {p0, v2, v3, v0}, Lmtg;->al(Landroid/view/View;ILandroid/graphics/Rect;)Z

    .line 32
    .line 33
    .line 34
    move-result v3

    .line 35
    if-nez v3, :cond_2

    .line 36
    .line 37
    invoke-virtual {p0, v2}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    if-eqz v3, :cond_2

    .line 42
    .line 43
    if-nez v1, :cond_1

    .line 44
    .line 45
    new-instance v1, Ljava/util/HashSet;

    .line 46
    .line 47
    invoke-direct {v1}, Ljava/util/HashSet;-><init>()V

    .line 48
    .line 49
    .line 50
    :cond_1
    invoke-interface {v1, v2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 51
    .line 52
    .line 53
    move-result v2

    .line 54
    if-eqz v2, :cond_2

    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_2
    :goto_1
    return-void
.end method

.method public final o()V
    .locals 1

    .line 1
    iget-object v0, p0, Lmtg;->p:Lmtg;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lmtg;->o()V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object v0, p0, Lmtg;->h:Landroid/view/View;

    .line 9
    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    invoke-direct {p0, v0}, Lmtg;->T(Landroid/view/View;)V

    .line 13
    .line 14
    .line 15
    :cond_1
    return-void
.end method

.method public final p(Landroid/view/View;Ljava/util/Set;)V
    .locals 2

    .line 1
    invoke-direct {p0, p1, p2}, Lmtg;->R(Landroid/view/View;Ljava/util/Set;)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, p1}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    instance-of v0, p1, Landroid/view/ViewGroup;

    .line 11
    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    check-cast p1, Landroid/view/ViewGroup;

    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    :goto_0
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getChildCount()I

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    if-ge v0, v1, :cond_0

    .line 22
    .line 23
    invoke-virtual {p1, v0}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    invoke-virtual {p0, v1, p2}, Lmtg;->p(Landroid/view/View;Ljava/util/Set;)V

    .line 28
    .line 29
    .line 30
    add-int/lit8 v0, v0, 0x1

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    return-void
.end method

.method final q(Landroid/view/View;)V
    .locals 3

    .line 1
    if-eqz p1, :cond_5

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lmtg;->G(Landroid/view/View;)Lmtg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/4 v1, 0x1

    .line 8
    const/4 v2, 0x0

    .line 9
    if-eqz v0, :cond_2

    .line 10
    .line 11
    invoke-virtual {p1}, Landroid/view/View;->isFocusable()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    invoke-virtual {p1}, Landroid/view/View;->isFocusableInTouchMode()Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-nez v0, :cond_1

    .line 22
    .line 23
    :cond_0
    move v1, v2

    .line 24
    :cond_1
    invoke-static {p1}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/View;)Z

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-eq v0, v1, :cond_5

    .line 29
    .line 30
    invoke-direct {p0, p1, v1}, Lmtg;->Y(Landroid/view/View;Z)V

    .line 31
    .line 32
    .line 33
    goto :goto_1

    .line 34
    :cond_2
    invoke-static {p1}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/View;)Z

    .line 35
    .line 36
    .line 37
    move-result v0

    .line 38
    if-eqz v0, :cond_3

    .line 39
    .line 40
    invoke-direct {p0, p1}, Lmtg;->ad(Landroid/view/View;)Z

    .line 41
    .line 42
    .line 43
    move-result v0

    .line 44
    if-nez v0, :cond_5

    .line 45
    .line 46
    invoke-direct {p0, p1, v2}, Lmtg;->Y(Landroid/view/View;Z)V

    .line 47
    .line 48
    .line 49
    goto :goto_1

    .line 50
    :cond_3
    invoke-virtual {p1}, Landroid/view/View;->isFocusable()Z

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    if-eqz v0, :cond_4

    .line 55
    .line 56
    invoke-virtual {p1}, Landroid/view/View;->isFocusableInTouchMode()Z

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    if-eqz v0, :cond_4

    .line 61
    .line 62
    invoke-direct {p0, p1, v1}, Lmtg;->Y(Landroid/view/View;Z)V

    .line 63
    .line 64
    .line 65
    goto :goto_1

    .line 66
    :cond_4
    instance-of v0, p1, Landroid/view/ViewGroup;

    .line 67
    .line 68
    if-eqz v0, :cond_5

    .line 69
    .line 70
    check-cast p1, Landroid/view/ViewGroup;

    .line 71
    .line 72
    :goto_0
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getChildCount()I

    .line 73
    .line 74
    .line 75
    move-result v0

    .line 76
    if-ge v2, v0, :cond_5

    .line 77
    .line 78
    invoke-virtual {p1, v2}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 79
    .line 80
    .line 81
    move-result-object v0

    .line 82
    invoke-virtual {p0, v0}, Lmtg;->q(Landroid/view/View;)V

    .line 83
    .line 84
    .line 85
    add-int/lit8 v2, v2, 0x1

    .line 86
    .line 87
    goto :goto_0

    .line 88
    :cond_5
    :goto_1
    return-void
.end method

.method public final r()V
    .locals 4

    .line 1
    invoke-direct {p0}, Lmtg;->Z()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lmtg;->j()V

    .line 5
    .line 6
    .line 7
    invoke-direct {p0}, Lmtg;->O()V

    .line 8
    .line 9
    .line 10
    new-instance v0, Ljava/util/HashSet;

    .line 11
    .line 12
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 13
    .line 14
    .line 15
    iget-object v1, p0, Lmtg;->a:Landroid/view/ViewGroup;

    .line 16
    .line 17
    invoke-direct {p0, v1, v0}, Lmtg;->V(Landroid/view/View;Ljava/util/Set;)V

    .line 18
    .line 19
    .line 20
    iget-object p0, p0, Lmtg;->y:Ljava/util/Set;

    .line 21
    .line 22
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    if-eqz v2, :cond_1

    .line 31
    .line 32
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    check-cast v2, Lmtg;

    .line 37
    .line 38
    invoke-interface {v0, v2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 39
    .line 40
    .line 41
    move-result v3

    .line 42
    if-eqz v3, :cond_0

    .line 43
    .line 44
    invoke-virtual {v2}, Lmtg;->r()V

    .line 45
    .line 46
    .line 47
    :cond_0
    goto :goto_0

    .line 48
    :cond_1
    invoke-interface {p0}, Ljava/util/Set;->clear()V

    .line 49
    .line 50
    .line 51
    return-void
.end method

.method public final s(Landroid/view/View;Ljava/util/Map;)V
    .locals 4

    .line 1
    invoke-interface {p2, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    check-cast v0, Lmtd;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    if-eqz v0, :cond_1

    .line 9
    .line 10
    iget-object v2, p0, Lmtg;->h:Landroid/view/View;

    .line 11
    .line 12
    const/4 v3, 0x1

    .line 13
    if-ne p1, v2, :cond_0

    .line 14
    .line 15
    iget-object v2, p0, Lmtg;->g:Lmtd;

    .line 16
    .line 17
    if-eqz v2, :cond_0

    .line 18
    .line 19
    move v3, v1

    .line 20
    :cond_0
    invoke-virtual {v0, p1, v3}, Lmtd;->a(Landroid/view/View;Z)V

    .line 21
    .line 22
    .line 23
    :cond_1
    instance-of v0, p1, Landroid/view/ViewGroup;

    .line 24
    .line 25
    if-eqz v0, :cond_2

    .line 26
    .line 27
    check-cast p1, Landroid/view/ViewGroup;

    .line 28
    .line 29
    :goto_0
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getChildCount()I

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    if-ge v1, v0, :cond_2

    .line 34
    .line 35
    invoke-virtual {p1, v1}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    invoke-virtual {p0, v0, p2}, Lmtg;->s(Landroid/view/View;Ljava/util/Map;)V

    .line 40
    .line 41
    .line 42
    add-int/lit8 v1, v1, 0x1

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_2
    return-void
.end method

.method public final t()V
    .locals 2

    .line 1
    new-instance v0, Ljub;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    invoke-direct {v0, p0, v1}, Ljub;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lmtg;->f:Ljava/util/Map;

    .line 8
    .line 9
    invoke-static {p0, v0}, Lj$/util/Map$-EL;->forEach(Ljava/util/Map;Ljava/util/function/BiConsumer;)V

    .line 10
    .line 11
    .line 12
    invoke-interface {p0}, Ljava/util/Map;->clear()V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final u(Landroid/view/View;Z)V
    .locals 2

    .line 1
    new-instance v0, Lmon;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    invoke-direct {v0, p0, v1}, Lmon;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lmtg;->f:Ljava/util/Map;

    .line 8
    .line 9
    invoke-static {p0, p1, v0}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    invoke-virtual {p1, p2}, Landroid/view/View;->setFocusable(Z)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p1, p2}, Landroid/view/View;->setFocusableInTouchMode(Z)V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public final v(Lmtj;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lmtg;->k:Lmtj;

    .line 2
    .line 3
    invoke-virtual {p0}, Lmtg;->w()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final w()V
    .locals 2

    .line 1
    iget-object v0, p0, Lmtg;->k:Lmtj;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-virtual {p0}, Lmtg;->x()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_1

    .line 10
    .line 11
    iget-boolean v0, p0, Lmtg;->B:Z

    .line 12
    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    iget-object v0, p0, Lmtg;->a:Landroid/view/ViewGroup;

    .line 16
    .line 17
    iget-object v1, p0, Lmtg;->D:Landroid/view/View$OnLayoutChangeListener;

    .line 18
    .line 19
    invoke-virtual {v0, v1}, Landroid/view/ViewGroup;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 20
    .line 21
    .line 22
    const/4 v0, 0x1

    .line 23
    iput-boolean v0, p0, Lmtg;->B:Z

    .line 24
    .line 25
    :cond_0
    iget-object v0, p0, Lmtg;->a:Landroid/view/ViewGroup;

    .line 26
    .line 27
    invoke-direct {p0, v0}, Lmtg;->S(Landroid/view/View;)V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_1
    invoke-direct {p0}, Lmtg;->Z()V

    .line 32
    .line 33
    .line 34
    :goto_0
    return-void
.end method

.method public final x()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lmtg;->a:Landroid/view/ViewGroup;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lmtg;->A(Landroid/view/View;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final y(ILandroid/graphics/Rect;Lmti;)Z
    .locals 6

    .line 1
    invoke-virtual {p0}, Lmtg;->x()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    const/4 v0, -0x2

    .line 9
    if-ne p1, v0, :cond_e

    .line 10
    .line 11
    :cond_0
    iget-object v0, p0, Lmtg;->j:Lmti;

    .line 12
    .line 13
    iput-object p3, p0, Lmtg;->j:Lmti;

    .line 14
    .line 15
    const/16 v2, 0x11

    .line 16
    .line 17
    const/4 v3, -0x1

    .line 18
    const/4 v4, 0x1

    .line 19
    if-eq p1, v2, :cond_a

    .line 20
    .line 21
    const/16 v2, 0x21

    .line 22
    .line 23
    if-eq p1, v2, :cond_a

    .line 24
    .line 25
    const/16 v2, 0x42

    .line 26
    .line 27
    if-eq p1, v2, :cond_a

    .line 28
    .line 29
    const/16 v2, 0x82

    .line 30
    .line 31
    if-eq p1, v2, :cond_a

    .line 32
    .line 33
    const/4 p2, 0x0

    .line 34
    packed-switch p1, :pswitch_data_0

    .line 35
    .line 36
    .line 37
    goto/16 :goto_3

    .line 38
    .line 39
    :pswitch_0
    new-instance v2, Lhrp;

    .line 40
    .line 41
    const/4 v3, 0x4

    .line 42
    invoke-direct {v2, p0, p1, v3}, Lhrp;-><init>(Ljava/lang/Object;II)V

    .line 43
    .line 44
    .line 45
    invoke-direct {p0, v2, p1, p2}, Lmtg;->ak(Ljava/util/function/Function;ILandroid/graphics/Rect;)Z

    .line 46
    .line 47
    .line 48
    move-result v4

    .line 49
    goto/16 :goto_4

    .line 50
    .line 51
    :pswitch_1
    invoke-virtual {p0, v3}, Lmtg;->n(I)V

    .line 52
    .line 53
    .line 54
    iget-object p1, p0, Lmtg;->h:Landroid/view/View;

    .line 55
    .line 56
    if-eqz p1, :cond_b

    .line 57
    .line 58
    goto/16 :goto_4

    .line 59
    .line 60
    :pswitch_2
    iget-object p1, p0, Lmtg;->z:Landroid/view/View;

    .line 61
    .line 62
    iget v2, p0, Lmtg;->A:I

    .line 63
    .line 64
    if-eqz p1, :cond_2

    .line 65
    .line 66
    iget-object v5, p0, Lmtg;->a:Landroid/view/ViewGroup;

    .line 67
    .line 68
    if-eq p1, v5, :cond_1

    .line 69
    .line 70
    invoke-static {v5, p1}, Ltrw;->K(Landroid/view/View;Landroid/view/View;)Z

    .line 71
    .line 72
    .line 73
    move-result v5

    .line 74
    if-eqz v5, :cond_2

    .line 75
    .line 76
    :cond_1
    invoke-virtual {p0, p1, v1}, Lmtg;->D(Landroid/view/View;Z)Z

    .line 77
    .line 78
    .line 79
    move-result v5

    .line 80
    if-eqz v5, :cond_2

    .line 81
    .line 82
    invoke-direct {p0, p1, v3, p2}, Lmtg;->al(Landroid/view/View;ILandroid/graphics/Rect;)Z

    .line 83
    .line 84
    .line 85
    move-result p1

    .line 86
    if-nez p1, :cond_c

    .line 87
    .line 88
    :cond_2
    invoke-virtual {p0, v2}, Lmtg;->n(I)V

    .line 89
    .line 90
    .line 91
    iget-object p1, p0, Lmtg;->h:Landroid/view/View;

    .line 92
    .line 93
    if-eqz p1, :cond_b

    .line 94
    .line 95
    goto/16 :goto_4

    .line 96
    .line 97
    :pswitch_3
    invoke-direct {p0}, Lmtg;->O()V

    .line 98
    .line 99
    .line 100
    invoke-virtual {p0, v3}, Lmtg;->g(I)V

    .line 101
    .line 102
    .line 103
    goto/16 :goto_4

    .line 104
    .line 105
    :pswitch_4
    const/4 p2, -0x4

    .line 106
    if-ne p1, p2, :cond_3

    .line 107
    .line 108
    move p2, v4

    .line 109
    goto :goto_0

    .line 110
    :cond_3
    move p2, v1

    .line 111
    :goto_0
    invoke-direct {p0, p2}, Lmtg;->ai(Z)Z

    .line 112
    .line 113
    .line 114
    move-result p2

    .line 115
    if-nez p2, :cond_c

    .line 116
    .line 117
    invoke-direct {p0, p1}, Lmtg;->aa(I)Z

    .line 118
    .line 119
    .line 120
    move-result p1

    .line 121
    if-eqz p1, :cond_b

    .line 122
    .line 123
    goto/16 :goto_4

    .line 124
    .line 125
    :pswitch_5
    iget-object p1, p0, Lmtg;->h:Landroid/view/View;

    .line 126
    .line 127
    instance-of v2, p1, Landroid/widget/EditText;

    .line 128
    .line 129
    if-eqz v2, :cond_4

    .line 130
    .line 131
    invoke-static {p1}, Ltrw;->L(Landroid/view/View;)Z

    .line 132
    .line 133
    .line 134
    move-result p1

    .line 135
    if-eqz p1, :cond_4

    .line 136
    .line 137
    iget-object p1, p0, Lmtg;->h:Landroid/view/View;

    .line 138
    .line 139
    goto :goto_1

    .line 140
    :cond_4
    invoke-direct {p0}, Lmtg;->K()Landroid/widget/EditText;

    .line 141
    .line 142
    .line 143
    move-result-object p1

    .line 144
    if-nez p1, :cond_5

    .line 145
    .line 146
    move-object p1, p2

    .line 147
    goto :goto_1

    .line 148
    :cond_5
    const v2, 0x7f0b0692

    .line 149
    .line 150
    .line 151
    invoke-static {p1, v2}, Ltrw;->J(Landroid/view/View;I)Z

    .line 152
    .line 153
    .line 154
    move-result v2

    .line 155
    if-eqz v2, :cond_6

    .line 156
    .line 157
    invoke-virtual {p0, p1, v1, v4, p2}, Lmtg;->a(Landroid/view/View;ZZLjava/util/Set;)Landroid/view/View;

    .line 158
    .line 159
    .line 160
    move-result-object p1

    .line 161
    :cond_6
    :goto_1
    if-eqz p1, :cond_7

    .line 162
    .line 163
    invoke-direct {p0, p1, v1, p2}, Lmtg;->al(Landroid/view/View;ILandroid/graphics/Rect;)Z

    .line 164
    .line 165
    .line 166
    move-result p1

    .line 167
    if-nez p1, :cond_c

    .line 168
    .line 169
    :cond_7
    const/4 p1, -0x5

    .line 170
    invoke-direct {p0, p1}, Lmtg;->aa(I)Z

    .line 171
    .line 172
    .line 173
    move-result v4

    .line 174
    goto :goto_4

    .line 175
    :pswitch_6
    iget-object p1, p0, Lmtg;->w:Ljava/util/function/Supplier;

    .line 176
    .line 177
    invoke-static {p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 178
    .line 179
    .line 180
    move-result-object p1

    .line 181
    check-cast p1, Landroid/view/ViewGroup;

    .line 182
    .line 183
    if-eqz p1, :cond_9

    .line 184
    .line 185
    iget-object v2, p0, Lmtg;->a:Landroid/view/ViewGroup;

    .line 186
    .line 187
    if-eq p1, v2, :cond_8

    .line 188
    .line 189
    invoke-static {v2, p1}, Ltrw;->K(Landroid/view/View;Landroid/view/View;)Z

    .line 190
    .line 191
    .line 192
    move-result v2

    .line 193
    if-eqz v2, :cond_9

    .line 194
    .line 195
    :cond_8
    invoke-direct {p0, p1, v3, p2}, Lmtg;->I(Landroid/view/ViewGroup;ILjava/util/Set;)Landroid/view/View;

    .line 196
    .line 197
    .line 198
    move-result-object p1

    .line 199
    goto :goto_2

    .line 200
    :cond_9
    move-object p1, p2

    .line 201
    :goto_2
    if-eqz p1, :cond_b

    .line 202
    .line 203
    invoke-direct {p0, p1, v1, p2}, Lmtg;->al(Landroid/view/View;ILandroid/graphics/Rect;)Z

    .line 204
    .line 205
    .line 206
    move-result p1

    .line 207
    if-eqz p1, :cond_b

    .line 208
    .line 209
    goto :goto_4

    .line 210
    :cond_a
    new-instance v2, Lgjd;

    .line 211
    .line 212
    const/4 v5, 0x2

    .line 213
    invoke-direct {v2, p0, p1, p2, v5}, Lgjd;-><init>(Ljava/lang/Object;ILjava/lang/Object;I)V

    .line 214
    .line 215
    .line 216
    invoke-direct {p0, v2, p1, p2}, Lmtg;->ak(Ljava/util/function/Function;ILandroid/graphics/Rect;)Z

    .line 217
    .line 218
    .line 219
    move-result p1

    .line 220
    if-nez p1, :cond_c

    .line 221
    .line 222
    if-nez p2, :cond_b

    .line 223
    .line 224
    invoke-virtual {p0, v3}, Lmtg;->n(I)V

    .line 225
    .line 226
    .line 227
    iget-object p1, p0, Lmtg;->h:Landroid/view/View;

    .line 228
    .line 229
    if-nez p1, :cond_c

    .line 230
    .line 231
    :cond_b
    :goto_3
    move v4, v1

    .line 232
    :cond_c
    :goto_4
    if-nez v4, :cond_d

    .line 233
    .line 234
    iget-object p1, p0, Lmtg;->j:Lmti;

    .line 235
    .line 236
    if-ne p1, p3, :cond_d

    .line 237
    .line 238
    iput-object v0, p0, Lmtg;->j:Lmti;

    .line 239
    .line 240
    goto :goto_5

    .line 241
    :cond_d
    move v1, v4

    .line 242
    :cond_e
    :goto_5
    return v1

    .line 243
    :pswitch_data_0
    .packed-switch -0x6
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
        :pswitch_0
    .end packed-switch
.end method

.method public final z(Lojj;)Z
    .locals 7

    .line 1
    invoke-virtual {p1}, Lojj;->a()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/16 v1, -0x27fb

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    if-ne v0, v1, :cond_0

    .line 9
    .line 10
    const/4 p1, -0x1

    .line 11
    invoke-virtual {p0, p1}, Lmtg;->g(I)V

    .line 12
    .line 13
    .line 14
    return v2

    .line 15
    :cond_0
    const/16 v1, -0x280b

    .line 16
    .line 17
    const/16 v3, -0x280c

    .line 18
    .line 19
    const/4 v4, 0x0

    .line 20
    if-eq v0, v1, :cond_b

    .line 21
    .line 22
    if-eq v0, v3, :cond_b

    .line 23
    .line 24
    iget-object v1, p0, Lmtg;->p:Lmtg;

    .line 25
    .line 26
    if-eqz v1, :cond_1

    .line 27
    .line 28
    invoke-virtual {v1, p1}, Lmtg;->z(Lojj;)Z

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    return v2

    .line 33
    :cond_1
    const/16 v1, 0x3d

    .line 34
    .line 35
    const/16 v3, 0x42

    .line 36
    .line 37
    packed-switch v0, :pswitch_data_0

    .line 38
    .line 39
    .line 40
    iget-object v5, p0, Lmtg;->h:Landroid/view/View;

    .line 41
    .line 42
    if-nez v5, :cond_5

    .line 43
    .line 44
    iget-object p0, p0, Lmtg;->m:Lycd;

    .line 45
    .line 46
    if-eqz p0, :cond_a

    .line 47
    .line 48
    return v2

    .line 49
    :pswitch_0
    iget-object v0, p0, Lmtg;->h:Landroid/view/View;

    .line 50
    .line 51
    instance-of v3, v0, Landroid/widget/EditText;

    .line 52
    .line 53
    if-nez v3, :cond_3

    .line 54
    .line 55
    :goto_0
    if-eqz v0, :cond_a

    .line 56
    .line 57
    const v3, 0x7f0b063a

    .line 58
    .line 59
    .line 60
    invoke-static {v0, v3}, Ltrw;->J(Landroid/view/View;I)Z

    .line 61
    .line 62
    .line 63
    move-result v3

    .line 64
    if-nez v3, :cond_3

    .line 65
    .line 66
    invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    instance-of v3, v0, Landroid/view/View;

    .line 71
    .line 72
    if-eqz v3, :cond_2

    .line 73
    .line 74
    check-cast v0, Landroid/view/View;

    .line 75
    .line 76
    goto :goto_1

    .line 77
    :cond_2
    const/4 v0, 0x0

    .line 78
    :goto_1
    goto :goto_0

    .line 79
    :cond_3
    iget p1, p1, Lojj;->h:I

    .line 80
    .line 81
    invoke-direct {p0, v1, p1}, Lmtg;->ac(II)Z

    .line 82
    .line 83
    .line 84
    return v2

    .line 85
    :pswitch_1
    const/16 v1, -0x2805

    .line 86
    .line 87
    if-ne v0, v1, :cond_4

    .line 88
    .line 89
    iget p1, p1, Lojj;->h:I

    .line 90
    .line 91
    or-int/lit16 p1, p1, 0x1000

    .line 92
    .line 93
    goto :goto_2

    .line 94
    :cond_4
    iget p1, p1, Lojj;->h:I

    .line 95
    .line 96
    :goto_2
    invoke-direct {p0, v3, p1}, Lmtg;->ac(II)Z

    .line 97
    .line 98
    .line 99
    return v2

    .line 100
    :pswitch_2
    const/16 p1, 0x15

    .line 101
    .line 102
    invoke-direct {p0, p1, v4}, Lmtg;->ac(II)Z

    .line 103
    .line 104
    .line 105
    goto :goto_4

    .line 106
    :pswitch_3
    const/16 p1, 0x13

    .line 107
    .line 108
    invoke-direct {p0, p1, v4}, Lmtg;->ac(II)Z

    .line 109
    .line 110
    .line 111
    goto :goto_4

    .line 112
    :pswitch_4
    const/16 p1, 0x16

    .line 113
    .line 114
    invoke-direct {p0, p1, v4}, Lmtg;->ac(II)Z

    .line 115
    .line 116
    .line 117
    goto :goto_4

    .line 118
    :pswitch_5
    const/16 p1, 0x14

    .line 119
    .line 120
    invoke-direct {p0, p1, v4}, Lmtg;->ac(II)Z

    .line 121
    .line 122
    .line 123
    goto :goto_4

    .line 124
    :cond_5
    instance-of v6, v5, Landroid/widget/EditText;

    .line 125
    .line 126
    if-eqz v6, :cond_6

    .line 127
    .line 128
    if-ne v0, v1, :cond_a

    .line 129
    .line 130
    :cond_6
    if-ne v0, v3, :cond_9

    .line 131
    .line 132
    iget-object v0, p1, Lojj;->a:Lqdz;

    .line 133
    .line 134
    sget-object v1, Lqdz;->i:Lqdz;

    .line 135
    .line 136
    if-ne v0, v1, :cond_8

    .line 137
    .line 138
    iget-boolean v0, p0, Lmtg;->C:Z

    .line 139
    .line 140
    if-eqz v0, :cond_8

    .line 141
    .line 142
    iput-boolean v4, p0, Lmtg;->C:Z

    .line 143
    .line 144
    iget-object v0, p1, Lojj;->u:Landroid/view/KeyEvent;

    .line 145
    .line 146
    if-eqz v0, :cond_7

    .line 147
    .line 148
    const v1, 0x7f0b0294

    .line 149
    .line 150
    .line 151
    invoke-virtual {v5, v1}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    .line 152
    .line 153
    .line 154
    move-result-object v1

    .line 155
    instance-of v4, v1, Landroid/view/View$OnKeyListener;

    .line 156
    .line 157
    if-eqz v4, :cond_7

    .line 158
    .line 159
    check-cast v1, Landroid/view/View$OnKeyListener;

    .line 160
    .line 161
    iget-object v4, p0, Lmtg;->h:Landroid/view/View;

    .line 162
    .line 163
    invoke-virtual {v0}, Landroid/view/KeyEvent;->getKeyCode()I

    .line 164
    .line 165
    .line 166
    move-result v5

    .line 167
    invoke-interface {v1, v4, v5, v0}, Landroid/view/View$OnKeyListener;->onKey(Landroid/view/View;ILandroid/view/KeyEvent;)Z

    .line 168
    .line 169
    .line 170
    move-result v0

    .line 171
    if-nez v0, :cond_f

    .line 172
    .line 173
    :cond_7
    iget p1, p1, Lojj;->h:I

    .line 174
    .line 175
    invoke-direct {p0, v3, p1}, Lmtg;->ac(II)Z

    .line 176
    .line 177
    .line 178
    move-result v2

    .line 179
    goto :goto_4

    .line 180
    :cond_8
    iput-boolean v2, p0, Lmtg;->C:Z

    .line 181
    .line 182
    goto :goto_4

    .line 183
    :cond_9
    iput-boolean v4, p0, Lmtg;->C:Z

    .line 184
    .line 185
    iget-object v1, p1, Lojj;->a:Lqdz;

    .line 186
    .line 187
    sget-object v3, Lqdz;->i:Lqdz;

    .line 188
    .line 189
    if-eq v1, v3, :cond_f

    .line 190
    .line 191
    iget p1, p1, Lojj;->h:I

    .line 192
    .line 193
    invoke-direct {p0, v0, p1}, Lmtg;->ac(II)Z

    .line 194
    .line 195
    .line 196
    move-result p0

    .line 197
    if-nez p0, :cond_f

    .line 198
    .line 199
    :cond_a
    move v2, v4

    .line 200
    goto :goto_4

    .line 201
    :cond_b
    if-ne v0, v3, :cond_c

    .line 202
    .line 203
    move v4, v2

    .line 204
    :cond_c
    invoke-direct {p0, v4}, Lmtg;->ai(Z)Z

    .line 205
    .line 206
    .line 207
    move-result v1

    .line 208
    if-nez v1, :cond_f

    .line 209
    .line 210
    iget-object v1, p0, Lmtg;->p:Lmtg;

    .line 211
    .line 212
    if-eqz v1, :cond_d

    .line 213
    .line 214
    invoke-virtual {v1, p1}, Lmtg;->z(Lojj;)Z

    .line 215
    .line 216
    .line 217
    move-result v2

    .line 218
    goto :goto_4

    .line 219
    :cond_d
    if-ne v0, v3, :cond_e

    .line 220
    .line 221
    const/4 p1, -0x4

    .line 222
    goto :goto_3

    .line 223
    :cond_e
    const/4 p1, -0x3

    .line 224
    :goto_3
    invoke-direct {p0, p1}, Lmtg;->aa(I)Z

    .line 225
    .line 226
    .line 227
    move-result v2

    .line 228
    :cond_f
    :goto_4
    return v2

    .line 229
    :pswitch_data_0
    .packed-switch -0x2809
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
