.class public final Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;
.super Landroid/view/ViewGroup;
.source "PG"

# interfaces
.implements Ltpe;
.implements Lmuo;
.implements Lmus;


# static fields
.field static final a:Lomh;

.field public static final synthetic j:I


# instance fields
.field private A:Z

.field private B:Lmvd;

.field private C:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

.field private D:Z

.field private final E:Lpex;

.field public final b:Lazo;

.field public final c:Lnat;

.field public d:I

.field final e:F

.field final f:F

.field public g:Ljava/lang/Runnable;

.field public h:Ljava/lang/String;

.field public i:Lnae;

.field private k:Lmvd;

.field private l:Landroid/view/View;

.field private final m:I

.field private final n:Lnak;

.field private o:Lwsj;

.field private p:F

.field private q:I

.field private r:I

.field private s:Landroid/widget/Space;

.field private t:Z

.field private u:I

.field private v:I

.field private w:F

.field private x:Landroid/view/View;

.field private y:Z

.field private z:Lqxf;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const-string v0, "config_max_access_points"

    .line 2
    .line 3
    const-wide/16 v1, -0x1

    .line 4
    .line 5
    const-string v3, "ro.com.google.ime.top_icon_num"

    .line 6
    .line 7
    invoke-static {v0, v1, v2, v3}, Lomk;->d(Ljava/lang/String;JLjava/lang/String;)Lomh;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    sput-object v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->a:Lomh;

    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 6

    .line 1
    invoke-direct {p0, p1, p2}, Landroid/view/ViewGroup;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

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
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->b:Lazo;

    .line 10
    .line 11
    new-instance v0, Lpex;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->E:Lpex;

    .line 17
    .line 18
    new-instance v0, Lfds;

    .line 19
    .line 20
    const/16 v1, 0xb

    .line 21
    .line 22
    invoke-direct {v0, v1}, Lfds;-><init>(I)V

    .line 23
    .line 24
    .line 25
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->o:Lwsj;

    .line 26
    .line 27
    const/high16 v0, 0x3f800000    # 1.0f

    .line 28
    .line 29
    iput v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->p:F

    .line 30
    .line 31
    const/4 v1, -0x1

    .line 32
    iput v1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->v:I

    .line 33
    .line 34
    iput v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->w:F

    .line 35
    .line 36
    :try_start_0
    sget-object v0, Lnbi;->b:[I

    .line 37
    .line 38
    const/4 v1, 0x0

    .line 39
    invoke-virtual {p1, p2, v0, v1, v1}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[III)Landroid/content/res/TypedArray;

    .line 40
    .line 41
    .line 42
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 43
    const/4 v2, 0x2

    .line 44
    const/4 v3, 0x3

    .line 45
    const/4 v4, 0x5

    .line 46
    :try_start_1
    invoke-virtual {v0, v2, v4}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 47
    .line 48
    .line 49
    move-result v2

    .line 50
    sget-object v5, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->a:Lomh;

    .line 51
    .line 52
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object v5

    .line 56
    check-cast v5, Ljava/lang/Long;

    .line 57
    .line 58
    invoke-virtual {v5}, Ljava/lang/Long;->intValue()I

    .line 59
    .line 60
    .line 61
    move-result v4
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 62
    const/16 v5, 0x8

    .line 63
    .line 64
    if-gt v4, v5, :cond_0

    .line 65
    .line 66
    if-ge v4, v3, :cond_1

    .line 67
    .line 68
    :cond_0
    move v4, v2

    .line 69
    :catch_0
    :cond_1
    :try_start_2
    iput v4, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->m:I

    .line 70
    .line 71
    const/4 v2, 0x0

    .line 72
    invoke-virtual {v0, v3, v2}, Landroid/content/res/TypedArray;->getDimension(IF)F

    .line 73
    .line 74
    .line 75
    move-result v3

    .line 76
    iput v3, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->e:F

    .line 77
    .line 78
    invoke-virtual {v0, v1, v2}, Landroid/content/res/TypedArray;->getDimension(IF)F

    .line 79
    .line 80
    .line 81
    move-result v1

    .line 82
    iput v1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->f:F
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 83
    .line 84
    if-eqz v0, :cond_2

    .line 85
    .line 86
    invoke-virtual {v0}, Landroid/content/res/TypedArray;->recycle()V

    .line 87
    .line 88
    .line 89
    :cond_2
    new-instance v0, Lnat;

    .line 90
    .line 91
    invoke-direct {v0, p1, p2}, Lnat;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    .line 92
    .line 93
    .line 94
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->c:Lnat;

    .line 95
    .line 96
    new-instance p1, Lnak;

    .line 97
    .line 98
    invoke-direct {p1}, Lnak;-><init>()V

    .line 99
    .line 100
    .line 101
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->n:Lnak;

    .line 102
    .line 103
    return-void

    .line 104
    :catchall_0
    move-exception p0

    .line 105
    goto :goto_0

    .line 106
    :catchall_1
    move-exception p0

    .line 107
    const/4 v0, 0x0

    .line 108
    :goto_0
    if-eqz v0, :cond_3

    .line 109
    .line 110
    invoke-virtual {v0}, Landroid/content/res/TypedArray;->recycle()V

    .line 111
    .line 112
    .line 113
    :cond_3
    throw p0
.end method

.method private final I(II)I
    .locals 1

    .line 1
    iget v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->e:F

    .line 2
    .line 3
    iget p0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->f:F

    .line 4
    .line 5
    add-float/2addr v0, p0

    .line 6
    float-to-int p0, v0

    .line 7
    div-int/lit8 p0, p0, 0x2

    .line 8
    .line 9
    add-int/2addr p0, p1

    .line 10
    add-int/lit8 v0, p2, 0x1

    .line 11
    .line 12
    div-int/2addr p0, v0

    .line 13
    if-lez p2, :cond_0

    .line 14
    .line 15
    div-int/2addr p1, p2

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p1, 0x0

    .line 18
    :goto_0
    invoke-static {p0, p1}, Ljava/lang/Math;->min(II)I

    .line 19
    .line 20
    .line 21
    move-result p0

    .line 22
    return p0
.end method

.method private final J()I
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->b:Lazo;

    .line 2
    .line 3
    invoke-virtual {v0}, Lazo;->values()Ljava/util/Collection;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const/4 v1, 0x0

    .line 12
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    if-eqz v2, :cond_1

    .line 17
    .line 18
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    check-cast v2, Lmzu;

    .line 23
    .line 24
    iget-object v2, v2, Lmzu;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 25
    .line 26
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getVisibility()I

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    const/16 v3, 0x8

    .line 31
    .line 32
    if-eq v2, v3, :cond_0

    .line 33
    .line 34
    add-int/lit8 v1, v1, 0x1

    .line 35
    .line 36
    :cond_0
    goto :goto_0

    .line 37
    :cond_1
    iget v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->m:I

    .line 38
    .line 39
    if-ge v1, v0, :cond_2

    .line 40
    .line 41
    iget v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->v:I

    .line 42
    .line 43
    if-ltz v0, :cond_2

    .line 44
    .line 45
    if-gt v0, v1, :cond_2

    .line 46
    .line 47
    add-int/lit8 v1, v1, 0x1

    .line 48
    .line 49
    :cond_2
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->C:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 50
    .line 51
    if-eqz p0, :cond_3

    .line 52
    .line 53
    add-int/lit8 v1, v1, 0x1

    .line 54
    .line 55
    :cond_3
    return v1
.end method

.method private final K(Landroid/view/View;)I
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->indexOfChild(Landroid/view/View;)I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    iget p0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->d:I

    .line 6
    .line 7
    if-lt p1, p0, :cond_0

    .line 8
    .line 9
    const/4 p1, -0x1

    .line 10
    :cond_0
    return p1
.end method

.method private static L(IIZ)I
    .locals 0

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    sub-int/2addr p0, p1

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    add-int/2addr p0, p1

    .line 6
    :goto_0
    return p0
.end method

.method private static M(Landroid/content/Context;)Lmtz;
    .locals 6

    .line 1
    new-instance v0, Lmtz;

    .line 2
    .line 3
    const v1, 0x7f040007

    .line 4
    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    invoke-static {p0, v1, v2}, Lslw;->g(Landroid/content/Context;II)I

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    const v3, 0x7f040011

    .line 12
    .line 13
    .line 14
    invoke-static {p0, v3, v2}, Lslw;->g(Landroid/content/Context;II)I

    .line 15
    .line 16
    .line 17
    move-result v3

    .line 18
    const v4, 0x7f040002

    .line 19
    .line 20
    .line 21
    move v5, v2

    .line 22
    move v2, v3

    .line 23
    invoke-static {p0, v4, v5}, Lslw;->g(Landroid/content/Context;II)I

    .line 24
    .line 25
    .line 26
    move-result v3

    .line 27
    invoke-static {p0, v4, v5}, Lslw;->g(Landroid/content/Context;II)I

    .line 28
    .line 29
    .line 30
    move-result v4

    .line 31
    const/4 v5, 0x0

    .line 32
    invoke-direct/range {v0 .. v5}, Lmtz;-><init>(IIIIZ)V

    .line 33
    .line 34
    .line 35
    return-object v0
.end method

.method private final N(Landroid/view/View;)Lmzu;
    .locals 4

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->b:Lazo;

    .line 2
    .line 3
    iget v0, p0, Lbar;->d:I

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    :goto_0
    if-ge v1, v0, :cond_1

    .line 7
    .line 8
    invoke-virtual {p0, v1}, Lbar;->g(I)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v2

    .line 12
    check-cast v2, Lmzu;

    .line 13
    .line 14
    if-eqz v2, :cond_0

    .line 15
    .line 16
    iget-object v3, v2, Lmzu;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 17
    .line 18
    if-eq v3, p1, :cond_2

    .line 19
    .line 20
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_1
    const/4 v2, 0x0

    .line 24
    :cond_2
    return-object v2
.end method

.method private final O()V
    .locals 5

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->C:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->c:Lnat;

    .line 6
    .line 7
    invoke-virtual {v0, p0}, Lmzq;->e(Landroid/view/ViewGroup;)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    new-instance v2, Lqgs;

    .line 12
    .line 13
    invoke-direct {v2}, Lqgs;-><init>()V

    .line 14
    .line 15
    .line 16
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->B:Lmvd;

    .line 17
    .line 18
    if-eqz v3, :cond_0

    .line 19
    .line 20
    const/4 v4, 0x0

    .line 21
    invoke-virtual {v0, v3, v4}, Lmzq;->c(Lmvd;Z)Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    invoke-virtual {v2, v0}, Lqgs;->m(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 26
    .line 27
    .line 28
    :cond_0
    const v0, 0x7f0e06e8

    .line 29
    .line 30
    .line 31
    iput v0, v2, Lqgs;->h:I

    .line 32
    .line 33
    iget v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->d:I

    .line 34
    .line 35
    invoke-virtual {p0, v1, v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->addView(Landroid/view/View;I)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {v2}, Lqgs;->b()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    invoke-virtual {v1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->c(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 43
    .line 44
    .line 45
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->C:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 46
    .line 47
    :cond_1
    return-void
.end method

.method private final P()V
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->g:Ljava/lang/Runnable;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 7
    .line 8
    .line 9
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->g:Ljava/lang/Runnable;

    .line 10
    .line 11
    :cond_0
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->h:Ljava/lang/String;

    .line 12
    .line 13
    return-void
.end method

.method private final Q(Lmvd;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->k:Lmvd;

    .line 2
    .line 3
    invoke-static {v0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->k:Lmvd;

    .line 10
    .line 11
    const/4 p1, 0x0

    .line 12
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->l:Landroid/view/View;

    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method private final R()V
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->z:Lqxf;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->x:Landroid/view/View;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    const/4 v3, 0x0

    .line 11
    invoke-interface {v0, v1, v3, v2}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 12
    .line 13
    .line 14
    iput-object v3, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->x:Landroid/view/View;

    .line 15
    .line 16
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->W()V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method private final S()V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->A:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->d:I

    .line 6
    .line 7
    iget v1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->m:I

    .line 8
    .line 9
    if-ne v0, v1, :cond_0

    .line 10
    .line 11
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->T()V

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->O()V

    .line 16
    .line 17
    .line 18
    :cond_1
    :goto_0
    return-void
.end method

.method private final T()V
    .locals 1

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->C:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->removeView(Landroid/view/View;)V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->C:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method private final U()V
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->b:Lazo;

    .line 2
    .line 3
    invoke-virtual {v0}, Lazo;->values()Ljava/util/Collection;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lmzu;

    .line 22
    .line 23
    iget-object v2, v1, Lmzu;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 24
    .line 25
    iget-object v1, v1, Lmzu;->a:Lmvd;

    .line 26
    .line 27
    invoke-direct {p0, v2}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->K(Landroid/view/View;)I

    .line 28
    .line 29
    .line 30
    move-result v3

    .line 31
    invoke-virtual {p0, v2, v1, v3}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->G(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Lmvd;I)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    return-void
.end method

.method private final V()V
    .locals 10

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getChildCount()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    iget v2, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->q:I

    .line 10
    .line 11
    sub-int/2addr v1, v2

    .line 12
    if-eqz v0, :cond_9

    .line 13
    .line 14
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getChildCount()I

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    iget v2, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->q:I

    .line 19
    .line 20
    if-le v0, v2, :cond_9

    .line 21
    .line 22
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->n:Lnak;

    .line 23
    .line 24
    iget-boolean v2, v0, Lnak;->e:Z

    .line 25
    .line 26
    if-eqz v2, :cond_9

    .line 27
    .line 28
    const/4 v2, 0x0

    .line 29
    const/4 v3, 0x0

    .line 30
    move-object v4, v2

    .line 31
    move v5, v3

    .line 32
    move v6, v5

    .line 33
    :goto_0
    if-ge v5, v1, :cond_2

    .line 34
    .line 35
    invoke-virtual {p0, v5}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getChildAt(I)Landroid/view/View;

    .line 36
    .line 37
    .line 38
    move-result-object v7

    .line 39
    invoke-virtual {v7}, Landroid/view/View;->getVisibility()I

    .line 40
    .line 41
    .line 42
    move-result v8

    .line 43
    const/16 v9, 0x8

    .line 44
    .line 45
    if-eq v8, v9, :cond_1

    .line 46
    .line 47
    if-nez v2, :cond_0

    .line 48
    .line 49
    move-object v2, v7

    .line 50
    :cond_0
    add-int/lit8 v6, v6, 0x1

    .line 51
    .line 52
    move-object v4, v7

    .line 53
    :cond_1
    add-int/lit8 v5, v5, 0x1

    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_2
    if-eqz v2, :cond_9

    .line 57
    .line 58
    if-eqz v4, :cond_9

    .line 59
    .line 60
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getContext()Landroid/content/Context;

    .line 61
    .line 62
    .line 63
    move-result-object v1

    .line 64
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    const v5, 0x7f070052

    .line 69
    .line 70
    .line 71
    invoke-virtual {v1, v5}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 72
    .line 73
    .line 74
    move-result v1

    .line 75
    int-to-float v5, v1

    .line 76
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->Z()Z

    .line 77
    .line 78
    .line 79
    move-result v7

    .line 80
    if-eqz v7, :cond_4

    .line 81
    .line 82
    invoke-virtual {v4}, Landroid/view/View;->getLeft()I

    .line 83
    .line 84
    .line 85
    move-result v7

    .line 86
    int-to-float v7, v7

    .line 87
    invoke-virtual {v4}, Landroid/view/View;->getTranslationX()F

    .line 88
    .line 89
    .line 90
    move-result v4

    .line 91
    add-float/2addr v7, v4

    .line 92
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getWidth()I

    .line 93
    .line 94
    .line 95
    move-result v4

    .line 96
    int-to-float v4, v4

    .line 97
    invoke-virtual {v2}, Landroid/view/View;->getRight()I

    .line 98
    .line 99
    .line 100
    move-result v8

    .line 101
    int-to-float v8, v8

    .line 102
    invoke-virtual {v2}, Landroid/view/View;->getTranslationX()F

    .line 103
    .line 104
    .line 105
    move-result v2

    .line 106
    add-float/2addr v8, v2

    .line 107
    iget v2, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->v:I

    .line 108
    .line 109
    add-float/2addr v8, v5

    .line 110
    sub-float/2addr v4, v8

    .line 111
    float-to-int v4, v4

    .line 112
    if-nez v2, :cond_3

    .line 113
    .line 114
    iget v2, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->r:I

    .line 115
    .line 116
    int-to-float v2, v2

    .line 117
    iget v8, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->w:F

    .line 118
    .line 119
    mul-float/2addr v2, v8

    .line 120
    float-to-int v2, v2

    .line 121
    sub-int/2addr v4, v2

    .line 122
    move v2, v3

    .line 123
    :cond_3
    sub-float/2addr v7, v5

    .line 124
    float-to-int v5, v7

    .line 125
    if-ne v2, v6, :cond_7

    .line 126
    .line 127
    iget v2, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->r:I

    .line 128
    .line 129
    int-to-float v2, v2

    .line 130
    iget v6, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->w:F

    .line 131
    .line 132
    mul-float/2addr v2, v6

    .line 133
    float-to-int v2, v2

    .line 134
    sub-int/2addr v5, v2

    .line 135
    goto :goto_2

    .line 136
    :cond_4
    invoke-virtual {v2}, Landroid/view/View;->getLeft()I

    .line 137
    .line 138
    .line 139
    move-result v7

    .line 140
    int-to-float v7, v7

    .line 141
    invoke-virtual {v2}, Landroid/view/View;->getTranslationX()F

    .line 142
    .line 143
    .line 144
    move-result v2

    .line 145
    add-float/2addr v7, v2

    .line 146
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getWidth()I

    .line 147
    .line 148
    .line 149
    move-result v2

    .line 150
    int-to-float v2, v2

    .line 151
    invoke-virtual {v4}, Landroid/view/View;->getRight()I

    .line 152
    .line 153
    .line 154
    move-result v8

    .line 155
    int-to-float v8, v8

    .line 156
    invoke-virtual {v4}, Landroid/view/View;->getTranslationX()F

    .line 157
    .line 158
    .line 159
    move-result v4

    .line 160
    add-float/2addr v8, v4

    .line 161
    iget v4, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->v:I

    .line 162
    .line 163
    sub-float/2addr v7, v5

    .line 164
    float-to-int v7, v7

    .line 165
    if-nez v4, :cond_5

    .line 166
    .line 167
    iget v4, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->r:I

    .line 168
    .line 169
    int-to-float v4, v4

    .line 170
    iget v9, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->w:F

    .line 171
    .line 172
    mul-float/2addr v4, v9

    .line 173
    float-to-int v4, v4

    .line 174
    sub-int/2addr v7, v4

    .line 175
    move v4, v3

    .line 176
    :cond_5
    add-float/2addr v8, v5

    .line 177
    sub-float/2addr v2, v8

    .line 178
    float-to-int v2, v2

    .line 179
    if-ne v4, v6, :cond_6

    .line 180
    .line 181
    iget v4, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->r:I

    .line 182
    .line 183
    int-to-float v4, v4

    .line 184
    iget v5, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->w:F

    .line 185
    .line 186
    mul-float/2addr v4, v5

    .line 187
    float-to-int v4, v4

    .line 188
    sub-int v4, v2, v4

    .line 189
    .line 190
    goto :goto_1

    .line 191
    :cond_6
    move v4, v2

    .line 192
    :goto_1
    move v5, v7

    .line 193
    :cond_7
    :goto_2
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getHeight()I

    .line 194
    .line 195
    .line 196
    move-result v2

    .line 197
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getContext()Landroid/content/Context;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    sget v6, Lslw;->a:I

    .line 202
    .line 203
    invoke-virtual {p0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 204
    .line 205
    .line 206
    move-result-object v6

    .line 207
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 208
    .line 209
    .line 210
    move-result-object p0

    .line 211
    invoke-virtual {p0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 212
    .line 213
    .line 214
    move-result-object p0

    .line 215
    const v7, 0x7f0402d9

    .line 216
    .line 217
    .line 218
    invoke-static {v6, p0, v7, v3}, Lslw;->h(Landroid/content/res/Resources$Theme;Landroid/util/DisplayMetrics;II)I

    .line 219
    .line 220
    .line 221
    move-result p0

    .line 222
    invoke-static {v2, p0}, Ljava/lang/Math;->min(II)I

    .line 223
    .line 224
    .line 225
    move-result p0

    .line 226
    sub-int/2addr v2, p0

    .line 227
    div-int/lit8 v2, v2, 0x2

    .line 228
    .line 229
    add-int/2addr v2, v1

    .line 230
    invoke-static {v5, v3}, Ljava/lang/Math;->max(II)I

    .line 231
    .line 232
    .line 233
    move-result p0

    .line 234
    invoke-static {v4, v3}, Ljava/lang/Math;->max(II)I

    .line 235
    .line 236
    .line 237
    move-result v1

    .line 238
    iget v3, v0, Lnak;->a:I

    .line 239
    .line 240
    if-ne p0, v3, :cond_8

    .line 241
    .line 242
    iget v3, v0, Lnak;->c:I

    .line 243
    .line 244
    if-ne v1, v3, :cond_8

    .line 245
    .line 246
    iget v3, v0, Lnak;->b:I

    .line 247
    .line 248
    if-ne v2, v3, :cond_8

    .line 249
    .line 250
    iget v3, v0, Lnak;->d:I

    .line 251
    .line 252
    if-eq v2, v3, :cond_9

    .line 253
    .line 254
    :cond_8
    iput p0, v0, Lnak;->a:I

    .line 255
    .line 256
    iput v1, v0, Lnak;->c:I

    .line 257
    .line 258
    iput v2, v0, Lnak;->b:I

    .line 259
    .line 260
    iput v2, v0, Lnak;->d:I

    .line 261
    .line 262
    invoke-virtual {v0}, Lnak;->getBounds()Landroid/graphics/Rect;

    .line 263
    .line 264
    .line 265
    move-result-object p0

    .line 266
    invoke-virtual {v0, p0}, Lnak;->a(Landroid/graphics/Rect;)V

    .line 267
    .line 268
    .line 269
    invoke-virtual {v0}, Lnak;->invalidateSelf()V

    .line 270
    .line 271
    .line 272
    :cond_9
    return-void
.end method

.method private final W()V
    .locals 3

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->n:Lnak;

    .line 2
    .line 3
    iget-boolean v1, v0, Lnak;->e:Z

    .line 4
    .line 5
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->E:Lpex;

    .line 6
    .line 7
    iget-boolean v2, v2, Lpex;->a:Z

    .line 8
    .line 9
    if-eqz v2, :cond_1

    .line 10
    .line 11
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->x:Landroid/view/View;

    .line 12
    .line 13
    if-nez v2, :cond_0

    .line 14
    .line 15
    const/4 v2, 0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 v2, 0x0

    .line 18
    goto :goto_0

    .line 19
    :cond_1
    iget-boolean v2, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->D:Z

    .line 20
    .line 21
    :goto_0
    if-eq v2, v1, :cond_2

    .line 22
    .line 23
    iput-boolean v2, v0, Lnak;->e:Z

    .line 24
    .line 25
    invoke-virtual {v0}, Lnak;->invalidateSelf()V

    .line 26
    .line 27
    .line 28
    :cond_2
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->X()V

    .line 29
    .line 30
    .line 31
    iget-boolean v0, v0, Lnak;->e:Z

    .line 32
    .line 33
    if-eq v1, v0, :cond_3

    .line 34
    .line 35
    const/high16 v0, 0x3f800000    # 1.0f

    .line 36
    .line 37
    iput v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->w:F

    .line 38
    .line 39
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->V()V

    .line 40
    .line 41
    .line 42
    :cond_3
    return-void
.end method

.method private final X()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->n:Lnak;

    .line 6
    .line 7
    if-eq v0, v1, :cond_0

    .line 8
    .line 9
    invoke-virtual {v1, v0}, Lnak;->setDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p0, v1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method private final Y()V
    .locals 3

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->b:Lazo;

    .line 2
    .line 3
    invoke-virtual {v0}, Lazo;->values()Ljava/util/Collection;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Lkka;

    .line 8
    .line 9
    const/16 v2, 0xb

    .line 10
    .line 11
    invoke-direct {v1, v2}, Lkka;-><init>(I)V

    .line 12
    .line 13
    .line 14
    new-instance v2, Lwwi;

    .line 15
    .line 16
    invoke-direct {v2, v0, v1}, Lwwi;-><init>(Ljava/util/Collection;Lwqz;)V

    .line 17
    .line 18
    .line 19
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->c:Lnat;

    .line 20
    .line 21
    invoke-virtual {p0, v2}, Lmzq;->g(Ljava/util/Collection;)V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method private final Z()Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getLayoutDirection()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_0

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    :cond_0
    return v0
.end method

.method private static aa(Lmvd;)Z
    .locals 1

    .line 1
    const-string v0, "expand_label_on_top_bar"

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lmvd;->g(Ljava/lang/String;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-static {p0, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method


# virtual methods
.method public final A(I)V
    .locals 2

    .line 1
    const/4 v0, -0x1

    .line 2
    if-ltz p1, :cond_0

    .line 3
    .line 4
    iget v1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->d:I

    .line 5
    .line 6
    if-le p1, v1, :cond_1

    .line 7
    .line 8
    :cond_0
    move p1, v0

    .line 9
    :cond_1
    iget v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->v:I

    .line 10
    .line 11
    if-eq v0, p1, :cond_2

    .line 12
    .line 13
    iput p1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->v:I

    .line 14
    .line 15
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->requestLayout()V

    .line 16
    .line 17
    .line 18
    :cond_2
    return-void
.end method

.method public final B(Lmvd;I)Z
    .locals 1

    .line 1
    if-ltz p2, :cond_1

    .line 2
    .line 3
    iget v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->d:I

    .line 4
    .line 5
    if-ge p2, v0, :cond_1

    .line 6
    .line 7
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->b:Lazo;

    .line 8
    .line 9
    iget-object p1, p1, Lmvd;->b:Ljava/lang/String;

    .line 10
    .line 11
    invoke-virtual {v0, p1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    check-cast p1, Lmzu;

    .line 16
    .line 17
    if-eqz p1, :cond_0

    .line 18
    .line 19
    iget-object v0, p1, Lmzu;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 20
    .line 21
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->indexOfChild(Landroid/view/View;)I

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    const/4 v0, -0x1

    .line 27
    :goto_0
    if-eqz p1, :cond_1

    .line 28
    .line 29
    if-eq v0, p2, :cond_1

    .line 30
    .line 31
    iget-object p1, p1, Lmzu;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 32
    .line 33
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->removeView(Landroid/view/View;)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->addView(Landroid/view/View;I)V

    .line 37
    .line 38
    .line 39
    const/4 p0, 0x1

    .line 40
    goto :goto_1

    .line 41
    :cond_1
    const/4 p0, 0x0

    .line 42
    :goto_1
    return p0
.end method

.method public final C(Lmvd;)I
    .locals 6

    .line 1
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->P()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->A:Z

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->B:Lmvd;

    .line 9
    .line 10
    iget v1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->d:I

    .line 11
    .line 12
    iget v2, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->m:I

    .line 13
    .line 14
    if-ne v1, v2, :cond_0

    .line 15
    .line 16
    add-int/lit8 v1, v1, -0x1

    .line 17
    .line 18
    :cond_0
    invoke-virtual {p0, v1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getChildAt(I)Landroid/view/View;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    instance-of v3, v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 23
    .line 24
    if-nez v3, :cond_1

    .line 25
    .line 26
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->c:Lnat;

    .line 27
    .line 28
    invoke-virtual {v2, p0}, Lmzq;->e(Landroid/view/ViewGroup;)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    invoke-virtual {p0, v2, v1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->addView(Landroid/view/View;I)V

    .line 33
    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_1
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->C:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 37
    .line 38
    if-eq v2, v3, :cond_2

    .line 39
    .line 40
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->T()V

    .line 41
    .line 42
    .line 43
    :cond_2
    :goto_0
    check-cast v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 44
    .line 45
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->C:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 46
    .line 47
    invoke-virtual {p0, v1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->j(I)Lmvd;

    .line 48
    .line 49
    .line 50
    move-result-object v3

    .line 51
    if-eqz v3, :cond_3

    .line 52
    .line 53
    iget-object v4, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->b:Lazo;

    .line 54
    .line 55
    iget-object v5, v3, Lmvd;->b:Ljava/lang/String;

    .line 56
    .line 57
    invoke-virtual {v4, v5}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    iget-object v4, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->c:Lnat;

    .line 61
    .line 62
    invoke-virtual {v4, v3}, Lmzq;->f(Lmvd;)V

    .line 63
    .line 64
    .line 65
    :cond_3
    iget-object v4, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->k:Lmvd;

    .line 66
    .line 67
    if-ne v4, v3, :cond_4

    .line 68
    .line 69
    move-object v4, v0

    .line 70
    :cond_4
    if-nez v4, :cond_5

    .line 71
    .line 72
    invoke-static {p1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->aa(Lmvd;)Z

    .line 73
    .line 74
    .line 75
    move-result v3

    .line 76
    if-eqz v3, :cond_5

    .line 77
    .line 78
    move-object v4, p1

    .line 79
    :cond_5
    invoke-direct {p0, v4}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->Q(Lmvd;)V

    .line 80
    .line 81
    .line 82
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->b:Lazo;

    .line 83
    .line 84
    iget-object v4, p1, Lmvd;->b:Ljava/lang/String;

    .line 85
    .line 86
    new-instance v5, Lmzu;

    .line 87
    .line 88
    invoke-direct {v5, p1, v2}, Lmzu;-><init>(Lmvd;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {v3, v4, v5}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    iget v3, v3, Lbar;->d:I

    .line 95
    .line 96
    iput v3, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->d:I

    .line 97
    .line 98
    const/4 v3, 0x1

    .line 99
    invoke-virtual {p0, v2, p1, v3}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->H(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Lmvd;Z)V

    .line 100
    .line 101
    .line 102
    iput-object v4, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->h:Ljava/lang/String;

    .line 103
    .line 104
    new-instance v2, Llxj;

    .line 105
    .line 106
    const/16 v3, 0x10

    .line 107
    .line 108
    invoke-direct {v2, p0, p1, v3, v0}, Llxj;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 109
    .line 110
    .line 111
    iput-object v2, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->g:Ljava/lang/Runnable;

    .line 112
    .line 113
    const-wide/16 v3, 0x7d0

    .line 114
    .line 115
    invoke-virtual {p0, v2, v3, v4}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 116
    .line 117
    .line 118
    return v1
.end method

.method public final D()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->A:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->A:Z

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->B:Lmvd;

    .line 10
    .line 11
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->C:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->T()V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->U()V

    .line 20
    .line 21
    .line 22
    :cond_1
    :goto_0
    return-void
.end method

.method public final E(Lmvd;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->P()V

    .line 2
    .line 3
    .line 4
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->A:Z

    .line 5
    .line 6
    if-nez v0, :cond_1

    .line 7
    .line 8
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->B:Lmvd;

    .line 9
    .line 10
    const/4 p1, 0x1

    .line 11
    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->A:Z

    .line 12
    .line 13
    iget p1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->d:I

    .line 14
    .line 15
    iget v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->m:I

    .line 16
    .line 17
    if-ne p1, v0, :cond_0

    .line 18
    .line 19
    const/4 p1, 0x0

    .line 20
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->C:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 21
    .line 22
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->U()V

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->O()V

    .line 27
    .line 28
    .line 29
    :cond_1
    :goto_0
    return-void
.end method

.method public final F()V
    .locals 7

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->E:Lpex;

    .line 2
    .line 3
    iget-boolean v0, v0, Lpex;->a:Z

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->b:Lazo;

    .line 8
    .line 9
    invoke-virtual {v0}, Lazo;->values()Ljava/util/Collection;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    if-eqz v1, :cond_2

    .line 22
    .line 23
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    check-cast v1, Lmzu;

    .line 28
    .line 29
    iget-object v1, v1, Lmzu;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 30
    .line 31
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getVisibility()I

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    if-nez v1, :cond_1

    .line 36
    .line 37
    :cond_0
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->R()V

    .line 38
    .line 39
    .line 40
    goto :goto_1

    .line 41
    :cond_1
    goto :goto_0

    .line 42
    :cond_2
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->z:Lqxf;

    .line 43
    .line 44
    if-eqz v0, :cond_4

    .line 45
    .line 46
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->x:Landroid/view/View;

    .line 47
    .line 48
    if-eqz v1, :cond_3

    .line 49
    .line 50
    invoke-interface {v0, v1}, Lqxf;->A(Landroid/view/View;)Z

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    if-nez v0, :cond_4

    .line 55
    .line 56
    :cond_3
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->z:Lqxf;

    .line 57
    .line 58
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getContext()Landroid/content/Context;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    const v2, 0x7f0e0021

    .line 63
    .line 64
    .line 65
    invoke-interface {v0, v1, v2}, Lqxf;->d(Landroid/content/Context;I)Landroid/view/View;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->x:Landroid/view/View;

    .line 70
    .line 71
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->z:Lqxf;

    .line 72
    .line 73
    const/4 v5, 0x0

    .line 74
    const/4 v6, 0x0

    .line 75
    const/16 v3, 0x2236

    .line 76
    .line 77
    const/4 v4, 0x0

    .line 78
    move-object v2, p0

    .line 79
    invoke-static/range {v0 .. v6}, Lrfl;->i(Lqxf;Landroid/view/View;Landroid/view/View;IIILandroid/animation/Animator;)V

    .line 80
    .line 81
    .line 82
    invoke-direct {v2}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->W()V

    .line 83
    .line 84
    .line 85
    :cond_4
    :goto_1
    return-void
.end method

.method public final G(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Lmvd;I)V
    .locals 4

    .line 1
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->A:Z

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    iget v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->d:I

    .line 8
    .line 9
    add-int/lit8 v3, v0, -0x1

    .line 10
    .line 11
    if-ne p3, v3, :cond_0

    .line 12
    .line 13
    iget p3, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->m:I

    .line 14
    .line 15
    if-eq v0, p3, :cond_1

    .line 16
    .line 17
    :cond_0
    move v1, v2

    .line 18
    :cond_1
    if-eqz v1, :cond_4

    .line 19
    .line 20
    iget-object p3, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->B:Lmvd;

    .line 21
    .line 22
    if-eqz p3, :cond_4

    .line 23
    .line 24
    move-object p2, p3

    .line 25
    goto :goto_0

    .line 26
    :cond_2
    iget-object p3, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->h:Ljava/lang/String;

    .line 27
    .line 28
    if-eqz p3, :cond_3

    .line 29
    .line 30
    iget-object v0, p2, Lmvd;->b:Ljava/lang/String;

    .line 31
    .line 32
    invoke-virtual {v0, p3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 33
    .line 34
    .line 35
    move-result p3

    .line 36
    if-nez p3, :cond_4

    .line 37
    .line 38
    :cond_3
    move v1, v2

    .line 39
    :cond_4
    :goto_0
    invoke-virtual {p0, p1, p2, v1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->H(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Lmvd;Z)V

    .line 40
    .line 41
    .line 42
    return-void
.end method

.method public final H(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Lmvd;Z)V
    .locals 8

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->k:Lmvd;

    .line 2
    .line 3
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->c:Lnat;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-ne p2, v0, :cond_1

    .line 7
    .line 8
    iget v4, v1, Lnat;->g:I

    .line 9
    .line 10
    const/high16 v0, -0x80000000

    .line 11
    .line 12
    if-eq v4, v0, :cond_0

    .line 13
    .line 14
    const/4 v6, 0x1

    .line 15
    const/4 v7, 0x0

    .line 16
    const/4 v3, 0x0

    .line 17
    const/4 v5, 0x1

    .line 18
    move-object v2, p2

    .line 19
    invoke-virtual/range {v1 .. v7}, Lmzq;->d(Lmvd;ZIZZZ)Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 20
    .line 21
    .line 22
    move-result-object p2

    .line 23
    move-object v0, v2

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    move-object v0, p2

    .line 26
    invoke-virtual {v1, v0, v2}, Lmzq;->c(Lmvd;Z)Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 27
    .line 28
    .line 29
    move-result-object p2

    .line 30
    goto :goto_0

    .line 31
    :cond_1
    move-object v0, p2

    .line 32
    invoke-virtual {v1, v0, v2}, Lmzq;->c(Lmvd;Z)Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 33
    .line 34
    .line 35
    move-result-object p2

    .line 36
    :goto_0
    if-eqz p3, :cond_2

    .line 37
    .line 38
    new-instance p3, Lqgs;

    .line 39
    .line 40
    invoke-direct {p3}, Lqgs;-><init>()V

    .line 41
    .line 42
    .line 43
    invoke-virtual {p3, p2}, Lqgs;->m(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 44
    .line 45
    .line 46
    const p2, 0x7f0e06e8

    .line 47
    .line 48
    .line 49
    iput p2, p3, Lqgs;->h:I

    .line 50
    .line 51
    invoke-virtual {p3}, Lqgs;->b()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 52
    .line 53
    .line 54
    move-result-object p2

    .line 55
    :cond_2
    invoke-static {p1, v0, p2}, Lmug;->g(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Lmvd;Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 56
    .line 57
    .line 58
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->k:Lmvd;

    .line 59
    .line 60
    if-ne v0, p2, :cond_4

    .line 61
    .line 62
    const p2, 0x7f0b05e9

    .line 63
    .line 64
    .line 65
    invoke-virtual {p1, p2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 66
    .line 67
    .line 68
    move-result-object p2

    .line 69
    if-eqz p2, :cond_3

    .line 70
    .line 71
    const/4 p3, 0x1

    .line 72
    invoke-virtual {p2, p3}, Landroid/view/View;->setSelected(Z)V

    .line 73
    .line 74
    .line 75
    :cond_3
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->l:Landroid/view/View;

    .line 76
    .line 77
    :cond_4
    return-void
.end method

.method public final a(Lmun;)Lmui;
    .locals 6

    .line 1
    new-instance v0, Lmzv;

    .line 2
    .line 3
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    sget-object v2, Lmvg;->a:Lmvg;

    .line 8
    .line 9
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getContext()Landroid/content/Context;

    .line 10
    .line 11
    .line 12
    move-result-object v3

    .line 13
    invoke-static {v3}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->M(Landroid/content/Context;)Lmtz;

    .line 14
    .line 15
    .line 16
    move-result-object v5

    .line 17
    move-object v3, p0

    .line 18
    move-object v4, p1

    .line 19
    invoke-direct/range {v0 .. v5}, Lmzv;-><init>(Landroid/content/Context;Lmvg;Lmus;Lmun;Lmtz;)V

    .line 20
    .line 21
    .line 22
    return-object v0
.end method

.method public final b(Lnrb;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Lmun;Ljava/lang/String;)Lmuj;
    .locals 10

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->b:Lazo;

    .line 2
    .line 3
    invoke-virtual {v0, p4}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p4

    .line 7
    check-cast p4, Lmzu;

    .line 8
    .line 9
    if-eqz p4, :cond_0

    .line 10
    .line 11
    new-instance v8, Lacjv;

    .line 12
    .line 13
    invoke-direct {v8, p0}, Lacjv;-><init>(Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getContext()Landroid/content/Context;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->M(Landroid/content/Context;)Lmtz;

    .line 21
    .line 22
    .line 23
    move-result-object v9

    .line 24
    iget-object v6, p4, Lmzu;->a:Lmvd;

    .line 25
    .line 26
    iget-object v7, p4, Lmzu;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 27
    .line 28
    new-instance v0, Lmzw;

    .line 29
    .line 30
    sget-object v2, Lmvg;->a:Lmvg;

    .line 31
    .line 32
    move-object v4, p0

    .line 33
    move-object v1, p1

    .line 34
    move-object v3, p2

    .line 35
    move-object v5, p3

    .line 36
    invoke-direct/range {v0 .. v9}, Lmzw;-><init>(Lnrb;Lmvg;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Lmus;Lmun;Lmvd;Landroid/view/View;Lacjv;Lmtz;)V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_0
    const/4 v0, 0x0

    .line 41
    :goto_0
    return-object v0
.end method

.method public final c()I
    .locals 0

    .line 1
    iget p0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->d:I

    .line 2
    .line 3
    return p0
.end method

.method public final d()V
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->i:Lnae;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->z:Lqxf;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    iget-object v0, v0, Lnae;->b:Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;

    .line 11
    .line 12
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;->g()V

    .line 13
    .line 14
    .line 15
    const/4 v3, 0x0

    .line 16
    invoke-interface {v1, v0, v2, v3}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 17
    .line 18
    .line 19
    :cond_0
    iput-object v2, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->i:Lnae;

    .line 20
    .line 21
    :cond_1
    return-void
.end method

.method public final e(Z)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->D:Z

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->D:Z

    .line 6
    .line 7
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->W()V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final f(Lqxf;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->z:Lqxf;

    .line 2
    .line 3
    return-void
.end method

.method public final g(Ljava/lang/String;Ljava/lang/Runnable;)Z
    .locals 11

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->i:Lnae;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, v0, Lnae;->a:Ljava/lang/String;

    .line 6
    .line 7
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_2

    .line 12
    .line 13
    :cond_0
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->d()V

    .line 14
    .line 15
    .line 16
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->z:Lqxf;

    .line 17
    .line 18
    if-eqz v0, :cond_2

    .line 19
    .line 20
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->i(Ljava/lang/String;)Landroid/view/View;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    if-eqz v1, :cond_2

    .line 25
    .line 26
    const v2, 0x7f0b0084

    .line 27
    .line 28
    .line 29
    invoke-virtual {v1, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    if-eqz v2, :cond_1

    .line 34
    .line 35
    invoke-virtual {v2}, Landroid/view/View;->getWidth()I

    .line 36
    .line 37
    .line 38
    move-result v3

    .line 39
    invoke-virtual {v2}, Landroid/view/View;->getHeight()I

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    goto :goto_0

    .line 44
    :cond_1
    invoke-virtual {v1}, Landroid/view/View;->getWidth()I

    .line 45
    .line 46
    .line 47
    move-result v3

    .line 48
    invoke-virtual {v1}, Landroid/view/View;->getHeight()I

    .line 49
    .line 50
    .line 51
    move-result v2

    .line 52
    :goto_0
    if-eqz v3, :cond_2

    .line 53
    .line 54
    if-eqz v2, :cond_2

    .line 55
    .line 56
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getContext()Landroid/content/Context;

    .line 57
    .line 58
    .line 59
    move-result-object v4

    .line 60
    const v5, 0x7f0e0022

    .line 61
    .line 62
    .line 63
    invoke-interface {v0, v4, v5}, Lqxf;->d(Landroid/content/Context;I)Landroid/view/View;

    .line 64
    .line 65
    .line 66
    move-result-object v4

    .line 67
    move-object v6, v4

    .line 68
    check-cast v6, Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;

    .line 69
    .line 70
    new-instance v4, Landroid/util/Size;

    .line 71
    .line 72
    invoke-direct {v4, v3, v2}, Landroid/util/Size;-><init>(II)V

    .line 73
    .line 74
    .line 75
    int-to-double v7, v3

    .line 76
    int-to-double v2, v2

    .line 77
    new-instance v5, Landroid/util/Size;

    .line 78
    .line 79
    const-wide/high16 v9, 0x3ff8000000000000L    # 1.5

    .line 80
    .line 81
    mul-double/2addr v7, v9

    .line 82
    double-to-int v7, v7

    .line 83
    mul-double/2addr v2, v9

    .line 84
    double-to-int v2, v2

    .line 85
    invoke-direct {v5, v7, v2}, Landroid/util/Size;-><init>(II)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {v6, v4, v5}, Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;->e(Landroid/util/Size;Landroid/util/Size;)V

    .line 89
    .line 90
    .line 91
    invoke-static {}, Lqyi;->v()Lqye;

    .line 92
    .line 93
    .line 94
    move-result-object v2

    .line 95
    invoke-virtual {v2, v1}, Lqye;->e(Landroid/view/View;)V

    .line 96
    .line 97
    .line 98
    invoke-virtual {v2, v6}, Lqye;->F(Landroid/view/View;)V

    .line 99
    .line 100
    .line 101
    invoke-virtual {v2}, Lqye;->P()V

    .line 102
    .line 103
    .line 104
    invoke-virtual {v2}, Lqye;->Q()V

    .line 105
    .line 106
    .line 107
    const/4 v1, 0x1

    .line 108
    invoke-virtual {v2, v1}, Lqye;->B(Z)V

    .line 109
    .line 110
    .line 111
    invoke-virtual {v2, v1}, Lqye;->o(Z)V

    .line 112
    .line 113
    .line 114
    new-instance v4, Lnad;

    .line 115
    .line 116
    const/4 v9, 0x0

    .line 117
    move-object v5, p0

    .line 118
    move-object v7, p1

    .line 119
    move-object v8, p2

    .line 120
    invoke-direct/range {v4 .. v9}, Lnad;-><init>(Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;Ljava/lang/String;Ljava/lang/Runnable;I)V

    .line 121
    .line 122
    .line 123
    iput-object v4, v2, Lqye;->d:Lqxc;

    .line 124
    .line 125
    invoke-virtual {v2}, Lqye;->c()Lqyi;

    .line 126
    .line 127
    .line 128
    move-result-object p0

    .line 129
    invoke-interface {v0, p0}, Lqxf;->v(Lqyi;)V

    .line 130
    .line 131
    .line 132
    goto :goto_1

    .line 133
    :cond_2
    const/4 v1, 0x0

    .line 134
    :goto_1
    return v1
.end method

.method public final h()I
    .locals 0

    .line 1
    iget p0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->m:I

    .line 2
    .line 3
    return p0
.end method

.method public final i(Ljava/lang/String;)Landroid/view/View;
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->b:Lazo;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lmzu;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lmzu;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 p0, 0x0

    .line 15
    :goto_0
    return-object p0
.end method

.method public final j(I)Lmvd;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->s(I)Landroid/view/View;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    invoke-direct {p0, p1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->N(Landroid/view/View;)Lmzu;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    iget-object p0, p0, Lmzu;->a:Lmvd;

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

.method public final k()V
    .locals 5

    .line 1
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->P()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->d:I

    .line 6
    .line 7
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->b:Lazo;

    .line 8
    .line 9
    invoke-virtual {v0}, Lazo;->values()Ljava/util/Collection;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-interface {v1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    if-eqz v2, :cond_1

    .line 22
    .line 23
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    check-cast v2, Lmzu;

    .line 28
    .line 29
    iget-object v3, v2, Lmzu;->a:Lmvd;

    .line 30
    .line 31
    iget-object v2, v2, Lmzu;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 32
    .line 33
    iget-boolean v4, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->y:Z

    .line 34
    .line 35
    invoke-virtual {v3, v2, v4}, Lmvd;->k(Landroid/view/View;Z)V

    .line 36
    .line 37
    .line 38
    iget-object v3, v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->e:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 39
    .line 40
    if-eqz v3, :cond_0

    .line 41
    .line 42
    new-instance v4, Lqgs;

    .line 43
    .line 44
    invoke-direct {v4}, Lqgs;-><init>()V

    .line 45
    .line 46
    .line 47
    invoke-virtual {v4, v3}, Lqgs;->n(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 48
    .line 49
    .line 50
    invoke-virtual {v4}, Lqgs;->b()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 51
    .line 52
    .line 53
    move-result-object v3

    .line 54
    invoke-virtual {v2, v3}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->c(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 55
    .line 56
    .line 57
    :cond_0
    goto :goto_0

    .line 58
    :cond_1
    invoke-virtual {v0}, Lbar;->clear()V

    .line 59
    .line 60
    .line 61
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->Y()V

    .line 62
    .line 63
    .line 64
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->D()V

    .line 65
    .line 66
    .line 67
    const/4 v0, 0x0

    .line 68
    invoke-direct {p0, v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->Q(Lmvd;)V

    .line 69
    .line 70
    .line 71
    return-void
.end method

.method public final l(Ljava/util/List;)V
    .locals 8

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->k:Lmvd;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {p1, v0}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_6

    .line 10
    .line 11
    :cond_0
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->k:Lmvd;

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    iget-object v0, v0, Lmvd;->b:Ljava/lang/String;

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_1
    move-object v0, v1

    .line 20
    :goto_0
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 25
    .line 26
    .line 27
    move-result v3

    .line 28
    if-eqz v3, :cond_5

    .line 29
    .line 30
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    check-cast v3, Lmvd;

    .line 35
    .line 36
    const-string v4, "expand_label_on_top_bar"

    .line 37
    .line 38
    invoke-virtual {v3, v4}, Lmvd;->g(Ljava/lang/String;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v4

    .line 42
    sget-object v5, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 43
    .line 44
    invoke-static {v4, v5}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 45
    .line 46
    .line 47
    move-result v4

    .line 48
    if-eqz v4, :cond_4

    .line 49
    .line 50
    iget-object v4, v3, Lmvd;->b:Ljava/lang/String;

    .line 51
    .line 52
    invoke-virtual {v4, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 53
    .line 54
    .line 55
    move-result v4

    .line 56
    if-nez v4, :cond_2

    .line 57
    .line 58
    if-nez v1, :cond_4

    .line 59
    .line 60
    if-nez v0, :cond_3

    .line 61
    .line 62
    :cond_2
    move-object v1, v3

    .line 63
    goto :goto_2

    .line 64
    :cond_3
    move-object v1, v3

    .line 65
    :cond_4
    goto :goto_1

    .line 66
    :cond_5
    :goto_2
    invoke-direct {p0, v1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->Q(Lmvd;)V

    .line 67
    .line 68
    .line 69
    :cond_6
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 70
    .line 71
    .line 72
    move-result v0

    .line 73
    iput v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->d:I

    .line 74
    .line 75
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->C:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 76
    .line 77
    iget v1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->q:I

    .line 78
    .line 79
    if-eqz v0, :cond_7

    .line 80
    .line 81
    add-int/lit8 v1, v1, 0x1

    .line 82
    .line 83
    :cond_7
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->b:Lazo;

    .line 84
    .line 85
    new-instance v4, Lnac;

    .line 86
    .line 87
    invoke-direct {v4, p0}, Lnac;-><init>(Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;)V

    .line 88
    .line 89
    .line 90
    sget-object v5, Lmvg;->a:Lmvg;

    .line 91
    .line 92
    const/4 v6, 0x1

    .line 93
    iget-boolean v7, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->y:Z

    .line 94
    .line 95
    move-object v0, p0

    .line 96
    move-object v2, p1

    .line 97
    invoke-static/range {v0 .. v7}, Lpjh;->bg(Landroid/view/ViewGroup;ILjava/util/List;Lazo;Lmzz;Lmvg;ZZ)V

    .line 98
    .line 99
    .line 100
    invoke-direct {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->Y()V

    .line 101
    .line 102
    .line 103
    invoke-direct {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->S()V

    .line 104
    .line 105
    .line 106
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->requestLayout()V

    .line 107
    .line 108
    .line 109
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->F()V

    .line 110
    .line 111
    .line 112
    return-void
.end method

.method public final m(Z)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->c:Lnat;

    .line 6
    .line 7
    iput-boolean v1, v2, Lnat;->h:Z

    .line 8
    .line 9
    iget-object v3, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->E:Lpex;

    .line 10
    .line 11
    iget-boolean v4, v3, Lpex;->a:Z

    .line 12
    .line 13
    if-eq v1, v4, :cond_9

    .line 14
    .line 15
    if-eq v1, v4, :cond_8

    .line 16
    .line 17
    invoke-virtual {v3}, Lpex;->a()V

    .line 18
    .line 19
    .line 20
    iput-boolean v1, v3, Lpex;->a:Z

    .line 21
    .line 22
    new-instance v4, Ljava/util/ArrayList;

    .line 23
    .line 24
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 25
    .line 26
    .line 27
    invoke-virtual {v0}, Landroid/view/ViewGroup;->getChildCount()I

    .line 28
    .line 29
    .line 30
    move-result v5

    .line 31
    const/4 v6, 0x0

    .line 32
    move v7, v6

    .line 33
    :goto_0
    if-ge v7, v5, :cond_1

    .line 34
    .line 35
    invoke-virtual {v0, v7}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 36
    .line 37
    .line 38
    move-result-object v8

    .line 39
    instance-of v9, v8, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBarItemSoftKeyView;

    .line 40
    .line 41
    if-eqz v9, :cond_0

    .line 42
    .line 43
    check-cast v8, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBarItemSoftKeyView;

    .line 44
    .line 45
    invoke-interface {v4, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    :cond_0
    add-int/lit8 v7, v7, 0x1

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_1
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getContext()Landroid/content/Context;

    .line 52
    .line 53
    .line 54
    move-result-object v5

    .line 55
    invoke-static {}, Lskm;->h()Z

    .line 56
    .line 57
    .line 58
    move-result v7

    .line 59
    const/4 v8, 0x0

    .line 60
    if-eqz v7, :cond_6

    .line 61
    .line 62
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 63
    .line 64
    .line 65
    move-result v7

    .line 66
    if-nez v7, :cond_6

    .line 67
    .line 68
    new-instance v7, Ljava/util/ArrayList;

    .line 69
    .line 70
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 71
    .line 72
    .line 73
    new-instance v9, Lcco;

    .line 74
    .line 75
    invoke-direct {v9}, Ljava/lang/Object;-><init>()V

    .line 76
    .line 77
    .line 78
    const v10, 0x7f040846

    .line 79
    .line 80
    .line 81
    invoke-static {v5, v10, v9}, Lvzc;->c(Landroid/content/Context;ILandroid/animation/TimeInterpolator;)Landroid/animation/TimeInterpolator;

    .line 82
    .line 83
    .line 84
    move-result-object v9

    .line 85
    const v10, 0x7f040834

    .line 86
    .line 87
    .line 88
    const/16 v11, 0x12c

    .line 89
    .line 90
    invoke-static {v5, v10, v11}, Lwcs;->o(Landroid/content/Context;II)I

    .line 91
    .line 92
    .line 93
    move-result v5

    .line 94
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 95
    .line 96
    .line 97
    move-result-object v10

    .line 98
    :goto_1
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 99
    .line 100
    .line 101
    move-result v11

    .line 102
    if-eqz v11, :cond_5

    .line 103
    .line 104
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object v11

    .line 108
    check-cast v11, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBarItemSoftKeyView;

    .line 109
    .line 110
    invoke-virtual {v11}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBarItemSoftKeyView;->isActivated()Z

    .line 111
    .line 112
    .line 113
    move-result v12

    .line 114
    if-nez v12, :cond_4

    .line 115
    .line 116
    new-instance v12, Lnaj;

    .line 117
    .line 118
    invoke-direct {v12}, Landroid/animation/ValueAnimator;-><init>()V

    .line 119
    .line 120
    .line 121
    const/high16 v13, 0x3f800000    # 1.0f

    .line 122
    .line 123
    const/4 v14, 0x0

    .line 124
    const/4 v15, 0x1

    .line 125
    if-eq v15, v1, :cond_2

    .line 126
    .line 127
    move/from16 v16, v13

    .line 128
    .line 129
    goto :goto_2

    .line 130
    :cond_2
    move/from16 v16, v14

    .line 131
    .line 132
    :goto_2
    if-eq v15, v1, :cond_3

    .line 133
    .line 134
    move v13, v14

    .line 135
    :cond_3
    const/4 v14, 0x2

    .line 136
    new-array v14, v14, [F

    .line 137
    .line 138
    aput v16, v14, v6

    .line 139
    .line 140
    aput v13, v14, v15

    .line 141
    .line 142
    invoke-virtual {v12, v14}, Lnaj;->setFloatValues([F)V

    .line 143
    .line 144
    .line 145
    new-instance v13, Lhth;

    .line 146
    .line 147
    const/16 v14, 0x11

    .line 148
    .line 149
    invoke-direct {v13, v12, v14}, Lhth;-><init>(Ljava/lang/Object;I)V

    .line 150
    .line 151
    .line 152
    invoke-virtual {v12, v13}, Lnaj;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 153
    .line 154
    .line 155
    invoke-virtual {v12, v9}, Landroid/animation/Animator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 156
    .line 157
    .line 158
    int-to-long v13, v5

    .line 159
    invoke-virtual {v12, v13, v14}, Landroid/animation/Animator;->setDuration(J)Landroid/animation/Animator;

    .line 160
    .line 161
    .line 162
    invoke-virtual {v11, v12}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBarItemSoftKeyView;->b(Landroid/animation/Animator;)V

    .line 163
    .line 164
    .line 165
    invoke-interface {v7, v12}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 166
    .line 167
    .line 168
    :cond_4
    goto :goto_1

    .line 169
    :cond_5
    invoke-interface {v7}, Ljava/util/List;->isEmpty()Z

    .line 170
    .line 171
    .line 172
    move-result v5

    .line 173
    if-nez v5, :cond_6

    .line 174
    .line 175
    new-instance v8, Landroid/animation/AnimatorSet;

    .line 176
    .line 177
    invoke-direct {v8}, Landroid/animation/AnimatorSet;-><init>()V

    .line 178
    .line 179
    .line 180
    invoke-virtual {v8, v7}, Landroid/animation/AnimatorSet;->playTogether(Ljava/util/Collection;)V

    .line 181
    .line 182
    .line 183
    new-instance v5, Lnai;

    .line 184
    .line 185
    invoke-direct {v5, v3, v1, v4}, Lnai;-><init>(Lpex;ZLjava/util/List;)V

    .line 186
    .line 187
    .line 188
    invoke-virtual {v8, v5}, Landroid/animation/AnimatorSet;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 189
    .line 190
    .line 191
    :cond_6
    iput-object v8, v3, Lpex;->b:Ljava/lang/Object;

    .line 192
    .line 193
    iget-object v3, v3, Lpex;->b:Ljava/lang/Object;

    .line 194
    .line 195
    if-nez v3, :cond_7

    .line 196
    .line 197
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 198
    .line 199
    .line 200
    move-result-object v3

    .line 201
    :goto_3
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 202
    .line 203
    .line 204
    move-result v4

    .line 205
    if-eqz v4, :cond_8

    .line 206
    .line 207
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 208
    .line 209
    .line 210
    move-result-object v4

    .line 211
    check-cast v4, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBarItemSoftKeyView;

    .line 212
    .line 213
    invoke-virtual {v4, v1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBarItemSoftKeyView;->a(Z)V

    .line 214
    .line 215
    .line 216
    goto :goto_3

    .line 217
    :cond_7
    check-cast v3, Landroid/animation/Animator;

    .line 218
    .line 219
    invoke-virtual {v3}, Landroid/animation/Animator;->start()V

    .line 220
    .line 221
    .line 222
    :cond_8
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->d()V

    .line 223
    .line 224
    .line 225
    invoke-virtual {v2, v1}, Lmzq;->h(Z)V

    .line 226
    .line 227
    .line 228
    invoke-virtual {v2, v1}, Lmzq;->i(Z)V

    .line 229
    .line 230
    .line 231
    invoke-direct {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->U()V

    .line 232
    .line 233
    .line 234
    invoke-direct {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->P()V

    .line 235
    .line 236
    .line 237
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->D()V

    .line 238
    .line 239
    .line 240
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->F()V

    .line 241
    .line 242
    .line 243
    invoke-direct {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->W()V

    .line 244
    .line 245
    .line 246
    :cond_9
    return-void
.end method

.method public final synthetic n(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public final o(Lwsj;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->o:Lwsj;

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->c:Lnat;

    .line 6
    .line 7
    iput-object p1, v0, Lmzq;->b:Lwsj;

    .line 8
    .line 9
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->o:Lwsj;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method protected final onDetachedFromWindow()V
    .locals 1

    .line 1
    invoke-super {p0}, Landroid/view/ViewGroup;->onDetachedFromWindow()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->E:Lpex;

    .line 5
    .line 6
    invoke-virtual {v0}, Lpex;->a()V

    .line 7
    .line 8
    .line 9
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->P()V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method protected final onFinishInflate()V
    .locals 3

    .line 1
    invoke-super {p0}, Landroid/view/ViewGroup;->onFinishInflate()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/widget/Space;

    .line 5
    .line 6
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getContext()Landroid/content/Context;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-direct {v0, v1}, Landroid/widget/Space;-><init>(Landroid/content/Context;)V

    .line 11
    .line 12
    .line 13
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->s:Landroid/widget/Space;

    .line 14
    .line 15
    const v1, 0x7f0b28e4

    .line 16
    .line 17
    .line 18
    invoke-virtual {v0, v1}, Landroid/widget/Space;->setId(I)V

    .line 19
    .line 20
    .line 21
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->s:Landroid/widget/Space;

    .line 22
    .line 23
    const/16 v1, 0x8

    .line 24
    .line 25
    invoke-virtual {v0, v1}, Landroid/widget/Space;->setVisibility(I)V

    .line 26
    .line 27
    .line 28
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->s:Landroid/widget/Space;

    .line 29
    .line 30
    new-instance v1, Landroid/view/ViewGroup$LayoutParams;

    .line 31
    .line 32
    const/4 v2, -0x1

    .line 33
    invoke-direct {v1, v2, v2}, Landroid/view/ViewGroup$LayoutParams;-><init>(II)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v0, v1}, Landroid/widget/Space;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 37
    .line 38
    .line 39
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->s:Landroid/widget/Space;

    .line 40
    .line 41
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->addView(Landroid/view/View;)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getChildCount()I

    .line 45
    .line 46
    .line 47
    move-result v0

    .line 48
    iput v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->q:I

    .line 49
    .line 50
    return-void
.end method

.method protected final onLayout(ZIIII)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-direct {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->X()V

    .line 4
    .line 5
    .line 6
    invoke-direct {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->J()I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    iget v2, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->r:I

    .line 11
    .line 12
    mul-int/2addr v1, v2

    .line 13
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->l:Landroid/view/View;

    .line 14
    .line 15
    const/16 v3, 0x8

    .line 16
    .line 17
    if-eqz v2, :cond_0

    .line 18
    .line 19
    invoke-virtual {v2}, Landroid/view/View;->getVisibility()I

    .line 20
    .line 21
    .line 22
    move-result v4

    .line 23
    if-eq v4, v3, :cond_0

    .line 24
    .line 25
    iget v4, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->r:I

    .line 26
    .line 27
    sub-int/2addr v1, v4

    .line 28
    invoke-virtual {v2}, Landroid/view/View;->getMeasuredWidth()I

    .line 29
    .line 30
    .line 31
    move-result v4

    .line 32
    iget v5, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->r:I

    .line 33
    .line 34
    invoke-static {v4, v5}, Ljava/lang/Math;->max(II)I

    .line 35
    .line 36
    .line 37
    move-result v4

    .line 38
    add-int/2addr v1, v4

    .line 39
    :cond_0
    iget-boolean v4, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->t:Z

    .line 40
    .line 41
    if-eqz v4, :cond_1

    .line 42
    .line 43
    iget v4, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->r:I

    .line 44
    .line 45
    add-int/2addr v1, v4

    .line 46
    :cond_1
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getWidth()I

    .line 47
    .line 48
    .line 49
    move-result v4

    .line 50
    sub-int/2addr v4, v1

    .line 51
    div-int/lit8 v4, v4, 0x2

    .line 52
    .line 53
    iput v4, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->u:I

    .line 54
    .line 55
    if-lez v1, :cond_9

    .line 56
    .line 57
    invoke-direct {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->Z()Z

    .line 58
    .line 59
    .line 60
    move-result v1

    .line 61
    if-eqz v1, :cond_2

    .line 62
    .line 63
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getWidth()I

    .line 64
    .line 65
    .line 66
    move-result v4

    .line 67
    iget v5, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->u:I

    .line 68
    .line 69
    sub-int/2addr v4, v5

    .line 70
    goto :goto_0

    .line 71
    :cond_2
    iget v4, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->u:I

    .line 72
    .line 73
    :goto_0
    iget v5, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->d:I

    .line 74
    .line 75
    iget-object v6, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->C:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 76
    .line 77
    if-eqz v6, :cond_3

    .line 78
    .line 79
    add-int/lit8 v5, v5, 0x1

    .line 80
    .line 81
    :cond_3
    const/4 v6, 0x0

    .line 82
    move v7, v6

    .line 83
    :goto_1
    if-ge v6, v5, :cond_8

    .line 84
    .line 85
    invoke-virtual {v0, v6}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getChildAt(I)Landroid/view/View;

    .line 86
    .line 87
    .line 88
    move-result-object v8

    .line 89
    if-eqz v8, :cond_7

    .line 90
    .line 91
    invoke-virtual {v8}, Landroid/view/View;->getVisibility()I

    .line 92
    .line 93
    .line 94
    move-result v9

    .line 95
    if-eq v9, v3, :cond_7

    .line 96
    .line 97
    iget v9, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->v:I

    .line 98
    .line 99
    if-ne v9, v7, :cond_4

    .line 100
    .line 101
    iget v9, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->r:I

    .line 102
    .line 103
    invoke-static {v4, v9, v1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->L(IIZ)I

    .line 104
    .line 105
    .line 106
    move-result v4

    .line 107
    :cond_4
    iget v9, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->r:I

    .line 108
    .line 109
    if-ne v8, v2, :cond_5

    .line 110
    .line 111
    invoke-virtual {v8}, Landroid/view/View;->getMeasuredWidth()I

    .line 112
    .line 113
    .line 114
    move-result v10

    .line 115
    invoke-static {v9, v10}, Ljava/lang/Math;->max(II)I

    .line 116
    .line 117
    .line 118
    move-result v9

    .line 119
    :cond_5
    sub-int v10, p5, p3

    .line 120
    .line 121
    invoke-virtual {v8}, Landroid/view/View;->getMeasuredWidth()I

    .line 122
    .line 123
    .line 124
    move-result v11

    .line 125
    invoke-virtual {v8}, Landroid/view/View;->getMeasuredHeight()I

    .line 126
    .line 127
    .line 128
    move-result v12

    .line 129
    if-eqz v1, :cond_6

    .line 130
    .line 131
    sub-int v13, v4, v9

    .line 132
    .line 133
    goto :goto_2

    .line 134
    :cond_6
    move v13, v4

    .line 135
    :goto_2
    sub-int v14, v9, v11

    .line 136
    .line 137
    div-int/lit8 v14, v14, 0x2

    .line 138
    .line 139
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getPaddingTop()I

    .line 140
    .line 141
    .line 142
    move-result v15

    .line 143
    sub-int/2addr v10, v12

    .line 144
    div-int/lit8 v10, v10, 0x2

    .line 145
    .line 146
    add-int/2addr v15, v10

    .line 147
    add-int/2addr v13, v14

    .line 148
    add-int/2addr v11, v13

    .line 149
    add-int/2addr v12, v15

    .line 150
    invoke-virtual {v8, v13, v15, v11, v12}, Landroid/view/View;->layout(IIII)V

    .line 151
    .line 152
    .line 153
    invoke-static {v4, v9, v1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->L(IIZ)I

    .line 154
    .line 155
    .line 156
    move-result v4

    .line 157
    add-int/lit8 v7, v7, 0x1

    .line 158
    .line 159
    :cond_7
    add-int/lit8 v6, v6, 0x1

    .line 160
    .line 161
    goto :goto_1

    .line 162
    :cond_8
    invoke-direct {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->V()V

    .line 163
    .line 164
    .line 165
    :cond_9
    return-void
.end method

.method protected final onMeasure(II)V
    .locals 7

    .line 1
    invoke-static {p1}, Landroid/view/View$MeasureSpec;->getSize(I)I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    invoke-static {p2}, Landroid/view/View$MeasureSpec;->getSize(I)I

    .line 6
    .line 7
    .line 8
    move-result p2

    .line 9
    invoke-virtual {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->setMeasuredDimension(II)V

    .line 10
    .line 11
    .line 12
    iget p1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->d:I

    .line 13
    .line 14
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->C:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 15
    .line 16
    if-eqz p2, :cond_0

    .line 17
    .line 18
    add-int/lit8 p1, p1, 0x1

    .line 19
    .line 20
    :cond_0
    const/4 p2, 0x0

    .line 21
    if-nez p1, :cond_1

    .line 22
    .line 23
    iput p2, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->r:I

    .line 24
    .line 25
    return-void

    .line 26
    :cond_1
    rem-int/lit8 v0, p1, 0x2

    .line 27
    .line 28
    const/4 v1, 0x1

    .line 29
    if-ne v0, v1, :cond_2

    .line 30
    .line 31
    iget v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->m:I

    .line 32
    .line 33
    if-ge p1, v0, :cond_2

    .line 34
    .line 35
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->s:Landroid/widget/Space;

    .line 36
    .line 37
    if-eqz p1, :cond_2

    .line 38
    .line 39
    invoke-virtual {p1}, Landroid/widget/Space;->getVisibility()I

    .line 40
    .line 41
    .line 42
    move-result p1

    .line 43
    if-nez p1, :cond_2

    .line 44
    .line 45
    move p1, v1

    .line 46
    goto :goto_0

    .line 47
    :cond_2
    move p1, p2

    .line 48
    :goto_0
    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->t:Z

    .line 49
    .line 50
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->l:Landroid/view/View;

    .line 51
    .line 52
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->J()I

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    iget-boolean v2, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->t:Z

    .line 57
    .line 58
    add-int/2addr v0, v2

    .line 59
    if-eqz p1, :cond_6

    .line 60
    .line 61
    invoke-virtual {p1}, Landroid/view/View;->getVisibility()I

    .line 62
    .line 63
    .line 64
    move-result v2

    .line 65
    const/16 v3, 0x8

    .line 66
    .line 67
    if-eq v2, v3, :cond_6

    .line 68
    .line 69
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getMeasuredWidth()I

    .line 70
    .line 71
    .line 72
    move-result v2

    .line 73
    if-le v0, v1, :cond_3

    .line 74
    .line 75
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getContext()Landroid/content/Context;

    .line 76
    .line 77
    .line 78
    move-result-object v1

    .line 79
    sget v3, Lslw;->a:I

    .line 80
    .line 81
    invoke-virtual {v1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 82
    .line 83
    .line 84
    move-result-object v3

    .line 85
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 86
    .line 87
    .line 88
    move-result-object v1

    .line 89
    invoke-virtual {v1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 90
    .line 91
    .line 92
    move-result-object v1

    .line 93
    const v4, 0x7f040006

    .line 94
    .line 95
    .line 96
    invoke-static {v3, v1, v4, p2}, Lslw;->h(Landroid/content/res/Resources$Theme;Landroid/util/DisplayMetrics;II)I

    .line 97
    .line 98
    .line 99
    move-result v1

    .line 100
    add-int/lit8 v3, v0, -0x1

    .line 101
    .line 102
    mul-int/2addr v3, v1

    .line 103
    sub-int/2addr v2, v3

    .line 104
    :cond_3
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 105
    .line 106
    .line 107
    move-result-object v1

    .line 108
    sget-object v3, Ltrw;->a:Landroid/graphics/RectF;

    .line 109
    .line 110
    const/high16 v3, -0x80000000

    .line 111
    .line 112
    invoke-static {v2, v3}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 113
    .line 114
    .line 115
    move-result v2

    .line 116
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getMeasuredHeight()I

    .line 117
    .line 118
    .line 119
    move-result v3

    .line 120
    const/4 v4, -0x1

    .line 121
    if-eqz v1, :cond_4

    .line 122
    .line 123
    iget v1, v1, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 124
    .line 125
    goto :goto_1

    .line 126
    :cond_4
    move v1, v4

    .line 127
    :goto_1
    invoke-static {v3, v1}, Ltrw;->c(II)I

    .line 128
    .line 129
    .line 130
    move-result v1

    .line 131
    invoke-virtual {p1, v2, v1}, Landroid/view/View;->measure(II)V

    .line 132
    .line 133
    .line 134
    invoke-virtual {p1}, Landroid/view/View;->getMeasuredWidth()I

    .line 135
    .line 136
    .line 137
    move-result v1

    .line 138
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getMeasuredWidth()I

    .line 139
    .line 140
    .line 141
    move-result v2

    .line 142
    invoke-direct {p0, v2, v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->I(II)I

    .line 143
    .line 144
    .line 145
    move-result v2

    .line 146
    if-lt v2, v1, :cond_5

    .line 147
    .line 148
    iput v2, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->r:I

    .line 149
    .line 150
    goto :goto_2

    .line 151
    :cond_5
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getMeasuredWidth()I

    .line 152
    .line 153
    .line 154
    move-result v2

    .line 155
    sub-int/2addr v2, v1

    .line 156
    add-int/2addr v0, v4

    .line 157
    invoke-direct {p0, v2, v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->I(II)I

    .line 158
    .line 159
    .line 160
    move-result v0

    .line 161
    iput v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->r:I

    .line 162
    .line 163
    goto :goto_2

    .line 164
    :cond_6
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getMeasuredWidth()I

    .line 165
    .line 166
    .line 167
    move-result v1

    .line 168
    invoke-direct {p0, v1, v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->I(II)I

    .line 169
    .line 170
    .line 171
    move-result v0

    .line 172
    iput v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->r:I

    .line 173
    .line 174
    :goto_2
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getMeasuredHeight()I

    .line 175
    .line 176
    .line 177
    move-result v0

    .line 178
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getChildCount()I

    .line 179
    .line 180
    .line 181
    move-result v1

    .line 182
    move v2, p2

    .line 183
    :goto_3
    if-ge v2, v1, :cond_9

    .line 184
    .line 185
    invoke-virtual {p0, v2}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getChildAt(I)Landroid/view/View;

    .line 186
    .line 187
    .line 188
    move-result-object v3

    .line 189
    if-eq p1, v3, :cond_8

    .line 190
    .line 191
    iget-object v4, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->s:Landroid/widget/Space;

    .line 192
    .line 193
    if-ne v3, v4, :cond_7

    .line 194
    .line 195
    iget-boolean v4, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->t:Z

    .line 196
    .line 197
    if-nez v4, :cond_7

    .line 198
    .line 199
    move v4, p2

    .line 200
    goto :goto_4

    .line 201
    :cond_7
    iget v4, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->r:I

    .line 202
    .line 203
    :goto_4
    invoke-virtual {v3}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 204
    .line 205
    .line 206
    move-result-object v5

    .line 207
    iget v6, v5, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 208
    .line 209
    invoke-static {v4, v6}, Ltrw;->c(II)I

    .line 210
    .line 211
    .line 212
    move-result v4

    .line 213
    iget v5, v5, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 214
    .line 215
    invoke-static {v0, v5}, Ltrw;->c(II)I

    .line 216
    .line 217
    .line 218
    move-result v5

    .line 219
    invoke-virtual {v3, v4, v5}, Landroid/view/View;->measure(II)V

    .line 220
    .line 221
    .line 222
    :cond_8
    add-int/lit8 v2, v2, 0x1

    .line 223
    .line 224
    goto :goto_3

    .line 225
    :cond_9
    return-void
.end method

.method protected final onVisibilityChanged(Landroid/view/View;I)V
    .locals 1

    .line 1
    invoke-super {p0, p1, p2}, Landroid/view/ViewGroup;->onVisibilityChanged(Landroid/view/View;I)V

    .line 2
    .line 3
    .line 4
    iget-boolean p1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->y:Z

    .line 5
    .line 6
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->isShown()Z

    .line 7
    .line 8
    .line 9
    move-result p2

    .line 10
    iput-boolean p2, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->y:Z

    .line 11
    .line 12
    if-eq p1, p2, :cond_2

    .line 13
    .line 14
    if-eqz p2, :cond_0

    .line 15
    .line 16
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->b:Lazo;

    .line 17
    .line 18
    invoke-virtual {p0}, Lazo;->values()Ljava/util/Collection;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 27
    .line 28
    .line 29
    move-result p1

    .line 30
    if-eqz p1, :cond_2

    .line 31
    .line 32
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    check-cast p1, Lmzu;

    .line 37
    .line 38
    iget-object p2, p1, Lmzu;->a:Lmvd;

    .line 39
    .line 40
    iget-object p1, p1, Lmzu;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 41
    .line 42
    sget-object v0, Lmvg;->a:Lmvg;

    .line 43
    .line 44
    invoke-virtual {p2, v0, p1}, Lmvd;->m(Lmvg;Landroid/view/View;)V

    .line 45
    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_0
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->d()V

    .line 49
    .line 50
    .line 51
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->E:Lpex;

    .line 52
    .line 53
    invoke-virtual {p1}, Lpex;->a()V

    .line 54
    .line 55
    .line 56
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->B:Lmvd;

    .line 57
    .line 58
    if-nez p1, :cond_1

    .line 59
    .line 60
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->P()V

    .line 61
    .line 62
    .line 63
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->D()V

    .line 64
    .line 65
    .line 66
    :cond_1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->b:Lazo;

    .line 67
    .line 68
    invoke-virtual {p0}, Lazo;->values()Ljava/util/Collection;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 77
    .line 78
    .line 79
    move-result p1

    .line 80
    if-eqz p1, :cond_2

    .line 81
    .line 82
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object p1

    .line 86
    check-cast p1, Lmzu;

    .line 87
    .line 88
    iget-object p2, p1, Lmzu;->a:Lmvd;

    .line 89
    .line 90
    iget-object p1, p1, Lmzu;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 91
    .line 92
    invoke-virtual {p2, p1}, Lmvd;->j(Landroid/view/View;)V

    .line 93
    .line 94
    .line 95
    goto :goto_1

    .line 96
    :cond_2
    return-void
.end method

.method public final p(Ljava/lang/String;)I
    .locals 1

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->b:Lazo;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    check-cast p1, Lmzu;

    .line 8
    .line 9
    if-nez p1, :cond_0

    .line 10
    .line 11
    const/4 p0, -0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    iget-object p1, p1, Lmzu;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 14
    .line 15
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->indexOfChild(Landroid/view/View;)I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    :goto_0
    return p0
.end method

.method public final q(Ljava/lang/String;)I
    .locals 5

    .line 1
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, -0x1

    .line 6
    if-nez v0, :cond_1

    .line 7
    .line 8
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->b:Lazo;

    .line 9
    .line 10
    invoke-virtual {v0, p1}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    check-cast v2, Lmzu;

    .line 15
    .line 16
    if-eqz v2, :cond_0

    .line 17
    .line 18
    iget-object v1, v2, Lmzu;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 19
    .line 20
    invoke-direct {p0, v1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->K(Landroid/view/View;)I

    .line 21
    .line 22
    .line 23
    move-result v3

    .line 24
    iget-object v4, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->c:Lnat;

    .line 25
    .line 26
    iget-object v2, v2, Lmzu;->a:Lmvd;

    .line 27
    .line 28
    invoke-virtual {v4, v2}, Lmzq;->f(Lmvd;)V

    .line 29
    .line 30
    .line 31
    iget-boolean v4, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->y:Z

    .line 32
    .line 33
    invoke-virtual {v2, v1, v4}, Lmvd;->k(Landroid/view/View;Z)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {p0, v1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->removeView(Landroid/view/View;)V

    .line 37
    .line 38
    .line 39
    move v1, v3

    .line 40
    :cond_0
    iget v0, v0, Lbar;->d:I

    .line 41
    .line 42
    iput v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->d:I

    .line 43
    .line 44
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->S()V

    .line 45
    .line 46
    .line 47
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->F()V

    .line 48
    .line 49
    .line 50
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->k:Lmvd;

    .line 51
    .line 52
    if-eqz v0, :cond_1

    .line 53
    .line 54
    iget-object v0, v0, Lmvd;->b:Ljava/lang/String;

    .line 55
    .line 56
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    move-result p1

    .line 60
    if-eqz p1, :cond_1

    .line 61
    .line 62
    const/4 p1, 0x0

    .line 63
    invoke-direct {p0, p1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->Q(Lmvd;)V

    .line 64
    .line 65
    .line 66
    :cond_1
    return v1
.end method

.method public final r(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->c:Lnat;

    .line 2
    .line 3
    iput-boolean p1, p0, Lmzq;->d:Z

    .line 4
    .line 5
    return-void
.end method

.method public final s(I)Landroid/view/View;
    .locals 1

    .line 1
    if-ltz p1, :cond_0

    .line 2
    .line 3
    iget v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->d:I

    .line 4
    .line 5
    if-ge p1, v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getChildAt(I)Landroid/view/View;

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

.method public final t(FF)V
    .locals 1

    .line 1
    iget v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->p:F

    .line 2
    .line 3
    mul-float/2addr p1, p2

    .line 4
    iput p1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->p:F

    .line 5
    .line 6
    cmpl-float p2, v0, p1

    .line 7
    .line 8
    if-eqz p2, :cond_0

    .line 9
    .line 10
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->c:Lnat;

    .line 11
    .line 12
    iput p1, p0, Lmzq;->c:F

    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final u(Ltqj;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->c:Lnat;

    .line 2
    .line 3
    iput-object p1, p0, Lmzq;->a:Ltqj;

    .line 4
    .line 5
    return-void
.end method

.method public final v(II)Lmuu;
    .locals 7

    .line 1
    int-to-float p1, p1

    .line 2
    invoke-static {p0}, Ltrw;->a(Landroid/view/View;)F

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    div-float/2addr p1, v0

    .line 7
    int-to-float p2, p2

    .line 8
    invoke-static {p0}, Ltrw;->b(Landroid/view/View;)F

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    div-float/2addr p2, v0

    .line 13
    float-to-int p1, p1

    .line 14
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getWidth()I

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getHeight()I

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    if-ltz p1, :cond_a

    .line 23
    .line 24
    if-gt p1, v0, :cond_a

    .line 25
    .line 26
    float-to-int p2, p2

    .line 27
    if-ltz p2, :cond_a

    .line 28
    .line 29
    if-gt p2, v1, :cond_a

    .line 30
    .line 31
    iget p2, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->d:I

    .line 32
    .line 33
    const/4 v2, 0x0

    .line 34
    if-nez p2, :cond_0

    .line 35
    .line 36
    shr-int/lit8 v0, v0, 0x1

    .line 37
    .line 38
    shr-int/lit8 v1, v1, 0x1

    .line 39
    .line 40
    new-instance p0, Lmuu;

    .line 41
    .line 42
    new-instance p1, Landroid/graphics/Point;

    .line 43
    .line 44
    invoke-direct {p1, v0, v1}, Landroid/graphics/Point;-><init>(II)V

    .line 45
    .line 46
    .line 47
    invoke-direct {p0, v2, p1}, Lmuu;-><init>(ILandroid/graphics/Point;)V

    .line 48
    .line 49
    .line 50
    goto :goto_4

    .line 51
    :cond_0
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->Z()Z

    .line 52
    .line 53
    .line 54
    move-result p2

    .line 55
    iget v1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->u:I

    .line 56
    .line 57
    if-eqz p2, :cond_1

    .line 58
    .line 59
    sub-int/2addr v0, v1

    .line 60
    iget v1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->r:I

    .line 61
    .line 62
    div-int/lit8 v1, v1, 0x2

    .line 63
    .line 64
    sub-int/2addr v0, v1

    .line 65
    goto :goto_0

    .line 66
    :cond_1
    iget v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->r:I

    .line 67
    .line 68
    div-int/lit8 v0, v0, 0x2

    .line 69
    .line 70
    add-int/2addr v0, v1

    .line 71
    :goto_0
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->J()I

    .line 72
    .line 73
    .line 74
    move-result v1

    .line 75
    iget v3, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->r:I

    .line 76
    .line 77
    if-eqz p2, :cond_2

    .line 78
    .line 79
    div-int/lit8 v3, v3, 0x2

    .line 80
    .line 81
    add-int/2addr v3, v0

    .line 82
    if-lt p1, v3, :cond_3

    .line 83
    .line 84
    goto :goto_3

    .line 85
    :cond_2
    div-int/lit8 v3, v3, 0x2

    .line 86
    .line 87
    sub-int v3, v0, v3

    .line 88
    .line 89
    if-le p1, v3, :cond_9

    .line 90
    .line 91
    :cond_3
    :goto_1
    const/4 v3, -0x1

    .line 92
    if-ge v2, v1, :cond_5

    .line 93
    .line 94
    sub-int v4, p1, v0

    .line 95
    .line 96
    invoke-static {v4}, Ljava/lang/Math;->abs(I)I

    .line 97
    .line 98
    .line 99
    move-result v4

    .line 100
    iget v5, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->r:I

    .line 101
    .line 102
    div-int/lit8 v6, v5, 0x2

    .line 103
    .line 104
    if-gt v4, v6, :cond_4

    .line 105
    .line 106
    move p1, v0

    .line 107
    goto :goto_2

    .line 108
    :cond_4
    invoke-static {v0, v5, p2}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->L(IIZ)I

    .line 109
    .line 110
    .line 111
    move-result v0

    .line 112
    add-int/lit8 v2, v2, 0x1

    .line 113
    .line 114
    goto :goto_1

    .line 115
    :cond_5
    move p1, v3

    .line 116
    move v2, p1

    .line 117
    :goto_2
    if-ne v2, v3, :cond_8

    .line 118
    .line 119
    iget v3, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->v:I

    .line 120
    .line 121
    if-ltz v3, :cond_7

    .line 122
    .line 123
    add-int/lit8 v2, v1, -0x1

    .line 124
    .line 125
    iget p1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->r:I

    .line 126
    .line 127
    if-eqz p2, :cond_6

    .line 128
    .line 129
    add-int/2addr v0, p1

    .line 130
    goto :goto_3

    .line 131
    :cond_6
    sub-int/2addr v0, p1

    .line 132
    goto :goto_3

    .line 133
    :cond_7
    iget p2, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->m:I

    .line 134
    .line 135
    if-ge v1, p2, :cond_8

    .line 136
    .line 137
    move v2, v1

    .line 138
    goto :goto_3

    .line 139
    :cond_8
    move v0, p1

    .line 140
    :cond_9
    :goto_3
    if-ltz v2, :cond_a

    .line 141
    .line 142
    new-instance p1, Lmuu;

    .line 143
    .line 144
    new-instance p2, Landroid/graphics/Point;

    .line 145
    .line 146
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getHeight()I

    .line 147
    .line 148
    .line 149
    move-result p0

    .line 150
    div-int/lit8 p0, p0, 0x2

    .line 151
    .line 152
    invoke-direct {p2, v0, p0}, Landroid/graphics/Point;-><init>(II)V

    .line 153
    .line 154
    .line 155
    invoke-direct {p1, v2, p2}, Lmuu;-><init>(ILandroid/graphics/Point;)V

    .line 156
    .line 157
    .line 158
    move-object p0, p1

    .line 159
    goto :goto_4

    .line 160
    :cond_a
    const/4 p0, 0x0

    .line 161
    :goto_4
    return-object p0
.end method

.method public final w(Lmvd;I)Lmvd;
    .locals 7

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    move v2, v1

    .line 4
    :goto_0
    iget v3, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->d:I

    .line 5
    .line 6
    if-ge v1, v3, :cond_1

    .line 7
    .line 8
    invoke-virtual {p0, v1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getChildAt(I)Landroid/view/View;

    .line 9
    .line 10
    .line 11
    move-result-object v3

    .line 12
    if-eqz v3, :cond_0

    .line 13
    .line 14
    invoke-virtual {v3}, Landroid/view/View;->getVisibility()I

    .line 15
    .line 16
    .line 17
    move-result v3

    .line 18
    if-nez v3, :cond_0

    .line 19
    .line 20
    add-int/lit8 v2, v2, 0x1

    .line 21
    .line 22
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_1
    iget v1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->m:I

    .line 26
    .line 27
    const/4 v4, 0x1

    .line 28
    if-lt v2, v1, :cond_2

    .line 29
    .line 30
    move v0, v4

    .line 31
    :cond_2
    const/4 v1, 0x0

    .line 32
    if-ltz p2, :cond_9

    .line 33
    .line 34
    if-eqz v0, :cond_3

    .line 35
    .line 36
    if-ge p2, v3, :cond_9

    .line 37
    .line 38
    goto :goto_1

    .line 39
    :cond_3
    if-gt p2, v3, :cond_9

    .line 40
    .line 41
    :goto_1
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->k:Lmvd;

    .line 42
    .line 43
    if-eqz v0, :cond_7

    .line 44
    .line 45
    add-int/lit8 v3, v3, -0x1

    .line 46
    .line 47
    invoke-virtual {p0, v3}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->getChildAt(I)Landroid/view/View;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    check-cast v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 52
    .line 53
    invoke-direct {p0, v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->N(Landroid/view/View;)Lmzu;

    .line 54
    .line 55
    .line 56
    move-result-object v3

    .line 57
    if-eqz v3, :cond_4

    .line 58
    .line 59
    iget-object v3, v3, Lmzu;->a:Lmvd;

    .line 60
    .line 61
    goto :goto_2

    .line 62
    :cond_4
    move-object v3, v1

    .line 63
    :goto_2
    if-eqz v3, :cond_5

    .line 64
    .line 65
    iget-object v5, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->b:Lazo;

    .line 66
    .line 67
    iget-object v6, v3, Lmvd;->b:Ljava/lang/String;

    .line 68
    .line 69
    invoke-virtual {v5, v6}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    iget-object v5, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->c:Lnat;

    .line 73
    .line 74
    invoke-virtual {v5, v3}, Lmzq;->f(Lmvd;)V

    .line 75
    .line 76
    .line 77
    iget-boolean v5, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->y:Z

    .line 78
    .line 79
    invoke-virtual {v3, v0, v5}, Lmvd;->k(Landroid/view/View;Z)V

    .line 80
    .line 81
    .line 82
    :cond_5
    iget-object v5, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->k:Lmvd;

    .line 83
    .line 84
    if-eq v5, v3, :cond_6

    .line 85
    .line 86
    move-object v1, v2

    .line 87
    :cond_6
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->removeView(Landroid/view/View;)V

    .line 88
    .line 89
    .line 90
    iget v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->d:I

    .line 91
    .line 92
    add-int/lit8 v0, v0, -0x1

    .line 93
    .line 94
    iput v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->d:I

    .line 95
    .line 96
    move-object v2, v1

    .line 97
    move-object v1, v3

    .line 98
    :cond_7
    if-nez v2, :cond_8

    .line 99
    .line 100
    invoke-static {p1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->aa(Lmvd;)Z

    .line 101
    .line 102
    .line 103
    move-result v0

    .line 104
    if-eqz v0, :cond_8

    .line 105
    .line 106
    move-object v2, p1

    .line 107
    :cond_8
    invoke-direct {p0, v2}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->Q(Lmvd;)V

    .line 108
    .line 109
    .line 110
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->c:Lnat;

    .line 111
    .line 112
    invoke-virtual {v0, p0}, Lmzq;->e(Landroid/view/ViewGroup;)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 113
    .line 114
    .line 115
    move-result-object v0

    .line 116
    invoke-virtual {p0, v0, p2}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->addView(Landroid/view/View;I)V

    .line 117
    .line 118
    .line 119
    invoke-virtual {p0, v0, p1, p2}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->G(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Lmvd;I)V

    .line 120
    .line 121
    .line 122
    sget-object p2, Lmvg;->a:Lmvg;

    .line 123
    .line 124
    iget-boolean v2, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->y:Z

    .line 125
    .line 126
    invoke-virtual {p1, p2, v0, v2}, Lmvd;->l(Lmvg;Landroid/view/View;Z)V

    .line 127
    .line 128
    .line 129
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->b:Lazo;

    .line 130
    .line 131
    iget-object v2, p1, Lmvd;->b:Ljava/lang/String;

    .line 132
    .line 133
    new-instance v3, Lmzu;

    .line 134
    .line 135
    invoke-direct {v3, p1, v0}, Lmzu;-><init>(Lmvd;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)V

    .line 136
    .line 137
    .line 138
    invoke-virtual {p2, v2, v3}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    iget p1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->d:I

    .line 142
    .line 143
    add-int/2addr p1, v4

    .line 144
    iput p1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->d:I

    .line 145
    .line 146
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->S()V

    .line 147
    .line 148
    .line 149
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->R()V

    .line 150
    .line 151
    .line 152
    :cond_9
    return-object v1
.end method

.method public final synthetic x()V
    .locals 0

    .line 1
    return-void
.end method

.method public final y(Landroid/graphics/Rect;Landroid/graphics/Point;)V
    .locals 0

    .line 1
    invoke-static {p0, p1, p2}, Ltrw;->u(Landroid/view/View;Landroid/graphics/Rect;Landroid/graphics/Point;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final z(F)V
    .locals 0

    .line 1
    iput p1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->w:F

    .line 2
    .line 3
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->V()V

    .line 4
    .line 5
    .line 6
    return-void
.end method
