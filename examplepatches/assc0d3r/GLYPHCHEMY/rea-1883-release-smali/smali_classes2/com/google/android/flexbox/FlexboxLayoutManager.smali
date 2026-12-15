.class public Lcom/google/android/flexbox/FlexboxLayoutManager;
.super Lkd;
.source "PG"

# interfaces
.implements Lldb;
.implements Lkp;


# static fields
.field private static final h:Landroid/graphics/Rect;


# instance fields
.field private I:I

.field private final J:Landroid/util/SparseArray;

.field private final K:Landroid/content/Context;

.field private L:Landroid/view/View;

.field private M:I

.field private final N:Lquc;

.field public a:I

.field public b:I

.field public c:Z

.field public d:Ljava/util/List;

.field public final e:Lldd;

.field public f:Ljs;

.field public g:Ljs;

.field private i:I

.field private final j:I

.field private k:Z

.field private l:Lkj;

.field private m:Lkr;

.field private n:Lldg;

.field private final o:Llde;

.field private p:Lldh;

.field private q:I

.field private r:I

.field private s:I


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Landroid/graphics/Rect;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->h:Landroid/graphics/Rect;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 2

    .line 101
    invoke-direct {p0}, Lkd;-><init>()V

    const/4 v0, -0x1

    iput v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->j:I

    new-instance v1, Ljava/util/ArrayList;

    .line 102
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    iput-object v1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    new-instance v1, Lldd;

    invoke-direct {v1, p0}, Lldd;-><init>(Lldb;)V

    iput-object v1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->e:Lldd;

    new-instance v1, Llde;

    .line 103
    invoke-direct {v1, p0}, Llde;-><init>(Lcom/google/android/flexbox/FlexboxLayoutManager;)V

    iput-object v1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->o:Llde;

    iput v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->q:I

    const/high16 v1, -0x80000000

    iput v1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->r:I

    iput v1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->s:I

    iput v1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->I:I

    new-instance v1, Landroid/util/SparseArray;

    .line 104
    invoke-direct {v1}, Landroid/util/SparseArray;-><init>()V

    iput-object v1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->J:Landroid/util/SparseArray;

    iput v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->M:I

    new-instance v0, Lquc;

    const/4 v1, 0x0

    invoke-direct {v0, v1}, Lquc;-><init>([B)V

    iput-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->N:Lquc;

    const/4 v0, 0x0

    .line 105
    invoke-virtual {p0, v0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->J(I)V

    const/4 v0, 0x1

    .line 106
    invoke-virtual {p0, v0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->K(I)V

    .line 107
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->M()V

    iput-object p1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->K:Landroid/content/Context;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;II)V
    .locals 2

    .line 1
    invoke-direct {p0}, Lkd;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, -0x1

    .line 5
    iput v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->j:I

    .line 6
    .line 7
    new-instance v1, Ljava/util/ArrayList;

    .line 8
    .line 9
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 10
    .line 11
    .line 12
    iput-object v1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 13
    .line 14
    new-instance v1, Lldd;

    .line 15
    .line 16
    invoke-direct {v1, p0}, Lldd;-><init>(Lldb;)V

    .line 17
    .line 18
    .line 19
    iput-object v1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->e:Lldd;

    .line 20
    .line 21
    new-instance v1, Llde;

    .line 22
    .line 23
    invoke-direct {v1, p0}, Llde;-><init>(Lcom/google/android/flexbox/FlexboxLayoutManager;)V

    .line 24
    .line 25
    .line 26
    iput-object v1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->o:Llde;

    .line 27
    .line 28
    iput v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->q:I

    .line 29
    .line 30
    const/high16 v1, -0x80000000

    .line 31
    .line 32
    iput v1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->r:I

    .line 33
    .line 34
    iput v1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->s:I

    .line 35
    .line 36
    iput v1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->I:I

    .line 37
    .line 38
    new-instance v1, Landroid/util/SparseArray;

    .line 39
    .line 40
    invoke-direct {v1}, Landroid/util/SparseArray;-><init>()V

    .line 41
    .line 42
    .line 43
    iput-object v1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->J:Landroid/util/SparseArray;

    .line 44
    .line 45
    iput v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->M:I

    .line 46
    .line 47
    new-instance v0, Lquc;

    .line 48
    .line 49
    const/4 v1, 0x0

    .line 50
    invoke-direct {v0, v1}, Lquc;-><init>([B)V

    .line 51
    .line 52
    .line 53
    iput-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->N:Lquc;

    .line 54
    .line 55
    invoke-static {p1, p2, p3, p4}, Lcom/google/android/flexbox/FlexboxLayoutManager;->aN(Landroid/content/Context;Landroid/util/AttributeSet;II)Lkc;

    .line 56
    .line 57
    .line 58
    move-result-object p2

    .line 59
    iget p3, p2, Lkc;->a:I

    .line 60
    .line 61
    const/4 p4, 0x1

    .line 62
    if-eqz p3, :cond_1

    .line 63
    .line 64
    if-ne p3, p4, :cond_3

    .line 65
    .line 66
    iget-boolean p2, p2, Lkc;->c:Z

    .line 67
    .line 68
    if-eqz p2, :cond_0

    .line 69
    .line 70
    const/4 p2, 0x3

    .line 71
    invoke-virtual {p0, p2}, Lcom/google/android/flexbox/FlexboxLayoutManager;->J(I)V

    .line 72
    .line 73
    .line 74
    goto :goto_0

    .line 75
    :cond_0
    const/4 p2, 0x2

    .line 76
    invoke-virtual {p0, p2}, Lcom/google/android/flexbox/FlexboxLayoutManager;->J(I)V

    .line 77
    .line 78
    .line 79
    goto :goto_0

    .line 80
    :cond_1
    iget-boolean p2, p2, Lkc;->c:Z

    .line 81
    .line 82
    if-eqz p2, :cond_2

    .line 83
    .line 84
    invoke-virtual {p0, p4}, Lcom/google/android/flexbox/FlexboxLayoutManager;->J(I)V

    .line 85
    .line 86
    .line 87
    goto :goto_0

    .line 88
    :cond_2
    const/4 p2, 0x0

    .line 89
    invoke-virtual {p0, p2}, Lcom/google/android/flexbox/FlexboxLayoutManager;->J(I)V

    .line 90
    .line 91
    .line 92
    :cond_3
    :goto_0
    invoke-virtual {p0, p4}, Lcom/google/android/flexbox/FlexboxLayoutManager;->K(I)V

    .line 93
    .line 94
    .line 95
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->M()V

    .line 96
    .line 97
    .line 98
    iput-object p1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->K:Landroid/content/Context;

    .line 99
    .line 100
    return-void
.end method

.method private final N(Lkr;)I
    .locals 2

    .line 1
    invoke-virtual {p0}, Lkd;->aA()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p1}, Lkr;->a()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    invoke-direct {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->ak()V

    .line 12
    .line 13
    .line 14
    invoke-direct {p0, v0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->X(I)Landroid/view/View;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    invoke-direct {p0, v0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->aa(I)Landroid/view/View;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-virtual {p1}, Lkr;->a()I

    .line 23
    .line 24
    .line 25
    move-result p1

    .line 26
    if-eqz p1, :cond_0

    .line 27
    .line 28
    if-eqz v1, :cond_0

    .line 29
    .line 30
    if-eqz v0, :cond_0

    .line 31
    .line 32
    iget-object p1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 33
    .line 34
    invoke-virtual {p1, v0}, Ljs;->a(Landroid/view/View;)I

    .line 35
    .line 36
    .line 37
    move-result p1

    .line 38
    iget-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 39
    .line 40
    invoke-virtual {v0, v1}, Ljs;->d(Landroid/view/View;)I

    .line 41
    .line 42
    .line 43
    move-result v0

    .line 44
    sub-int/2addr p1, v0

    .line 45
    iget-object p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 46
    .line 47
    invoke-virtual {p0}, Ljs;->k()I

    .line 48
    .line 49
    .line 50
    move-result p0

    .line 51
    invoke-static {p0, p1}, Ljava/lang/Math;->min(II)I

    .line 52
    .line 53
    .line 54
    move-result p0

    .line 55
    goto :goto_0

    .line 56
    :cond_0
    const/4 p0, 0x0

    .line 57
    :goto_0
    return p0
.end method

.method private final O(Lkr;)I
    .locals 5

    .line 1
    invoke-virtual {p0}, Lkd;->aA()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p1}, Lkr;->a()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    invoke-direct {p0, v0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->X(I)Landroid/view/View;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-direct {p0, v0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->aa(I)Landroid/view/View;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    invoke-virtual {p1}, Lkr;->a()I

    .line 20
    .line 21
    .line 22
    move-result p1

    .line 23
    if-eqz p1, :cond_0

    .line 24
    .line 25
    if-eqz v1, :cond_0

    .line 26
    .line 27
    if-eqz v0, :cond_0

    .line 28
    .line 29
    invoke-static {v1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bz(Landroid/view/View;)I

    .line 30
    .line 31
    .line 32
    move-result p1

    .line 33
    invoke-static {v0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bz(Landroid/view/View;)I

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    iget-object v3, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 38
    .line 39
    invoke-virtual {v3, v0}, Ljs;->a(Landroid/view/View;)I

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    iget-object v3, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 44
    .line 45
    invoke-virtual {v3, v1}, Ljs;->d(Landroid/view/View;)I

    .line 46
    .line 47
    .line 48
    move-result v3

    .line 49
    sub-int/2addr v0, v3

    .line 50
    iget-object v3, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->e:Lldd;

    .line 51
    .line 52
    invoke-static {v0}, Ljava/lang/Math;->abs(I)I

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    iget-object v3, v3, Lldd;->a:[I

    .line 57
    .line 58
    aget p1, v3, p1

    .line 59
    .line 60
    if-eqz p1, :cond_0

    .line 61
    .line 62
    const/4 v4, -0x1

    .line 63
    if-eq p1, v4, :cond_0

    .line 64
    .line 65
    aget v2, v3, v2

    .line 66
    .line 67
    sub-int/2addr v2, p1

    .line 68
    int-to-float v0, v0

    .line 69
    iget-object v3, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 70
    .line 71
    invoke-virtual {v3}, Ljs;->j()I

    .line 72
    .line 73
    .line 74
    move-result v3

    .line 75
    iget-object p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 76
    .line 77
    invoke-virtual {p0, v1}, Ljs;->d(Landroid/view/View;)I

    .line 78
    .line 79
    .line 80
    move-result p0

    .line 81
    sub-int/2addr v3, p0

    .line 82
    int-to-float p0, p1

    .line 83
    add-int/lit8 v2, v2, 0x1

    .line 84
    .line 85
    int-to-float p1, v2

    .line 86
    div-float/2addr v0, p1

    .line 87
    mul-float/2addr p0, v0

    .line 88
    int-to-float p1, v3

    .line 89
    add-float/2addr p0, p1

    .line 90
    invoke-static {p0}, Ljava/lang/Math;->round(F)I

    .line 91
    .line 92
    .line 93
    move-result p0

    .line 94
    goto :goto_0

    .line 95
    :cond_0
    const/4 p0, 0x0

    .line 96
    :goto_0
    return p0
.end method

.method private final P(Lkr;)I
    .locals 5

    .line 1
    invoke-virtual {p0}, Lkd;->aA()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_1

    .line 7
    .line 8
    invoke-virtual {p1}, Lkr;->a()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    invoke-direct {p0, v0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->X(I)Landroid/view/View;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    invoke-direct {p0, v0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->aa(I)Landroid/view/View;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    invoke-virtual {p1}, Lkr;->a()I

    .line 21
    .line 22
    .line 23
    move-result v3

    .line 24
    if-eqz v3, :cond_1

    .line 25
    .line 26
    if-eqz v2, :cond_1

    .line 27
    .line 28
    if-eqz v0, :cond_1

    .line 29
    .line 30
    invoke-virtual {p0}, Lkd;->aA()I

    .line 31
    .line 32
    .line 33
    move-result v3

    .line 34
    invoke-direct {p0, v1, v3}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bP(II)Landroid/view/View;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    if-nez v1, :cond_0

    .line 39
    .line 40
    const/4 v1, -0x1

    .line 41
    goto :goto_0

    .line 42
    :cond_0
    invoke-static {v1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bz(Landroid/view/View;)I

    .line 43
    .line 44
    .line 45
    move-result v1

    .line 46
    :goto_0
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->F()I

    .line 47
    .line 48
    .line 49
    move-result v3

    .line 50
    iget-object v4, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 51
    .line 52
    invoke-virtual {v4, v0}, Ljs;->a(Landroid/view/View;)I

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    iget-object p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 57
    .line 58
    invoke-virtual {p0, v2}, Ljs;->d(Landroid/view/View;)I

    .line 59
    .line 60
    .line 61
    move-result p0

    .line 62
    sub-int/2addr v0, p0

    .line 63
    sub-int/2addr v3, v1

    .line 64
    invoke-static {v0}, Ljava/lang/Math;->abs(I)I

    .line 65
    .line 66
    .line 67
    move-result p0

    .line 68
    int-to-float p0, p0

    .line 69
    invoke-virtual {p1}, Lkr;->a()I

    .line 70
    .line 71
    .line 72
    move-result p1

    .line 73
    int-to-float p1, p1

    .line 74
    add-int/lit8 v3, v3, 0x1

    .line 75
    .line 76
    int-to-float v0, v3

    .line 77
    div-float/2addr p0, v0

    .line 78
    mul-float/2addr p0, p1

    .line 79
    float-to-int v1, p0

    .line 80
    :cond_1
    return v1
.end method

.method private final Q(Lkj;Lkr;Lldg;)I
    .locals 29

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p3

    .line 6
    .line 7
    iget v3, v2, Lldg;->f:I

    .line 8
    .line 9
    const/high16 v4, -0x80000000

    .line 10
    .line 11
    if-eq v3, v4, :cond_1

    .line 12
    .line 13
    iget v5, v2, Lldg;->a:I

    .line 14
    .line 15
    if-gez v5, :cond_0

    .line 16
    .line 17
    add-int/2addr v3, v5

    .line 18
    iput v3, v2, Lldg;->f:I

    .line 19
    .line 20
    :cond_0
    invoke-direct {v0, v1, v2}, Lcom/google/android/flexbox/FlexboxLayoutManager;->al(Lkj;Lldg;)V

    .line 21
    .line 22
    .line 23
    :cond_1
    iget v3, v2, Lldg;->a:I

    .line 24
    .line 25
    invoke-virtual {v0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 26
    .line 27
    .line 28
    move-result v5

    .line 29
    move v7, v3

    .line 30
    const/4 v8, 0x0

    .line 31
    :goto_0
    if-gtz v7, :cond_2

    .line 32
    .line 33
    iget-object v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 34
    .line 35
    iget-boolean v9, v9, Lldg;->b:Z

    .line 36
    .line 37
    if-eqz v9, :cond_11

    .line 38
    .line 39
    :cond_2
    iget-object v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 40
    .line 41
    iget v10, v2, Lldg;->d:I

    .line 42
    .line 43
    if-ltz v10, :cond_11

    .line 44
    .line 45
    invoke-virtual/range {p2 .. p2}, Lkr;->a()I

    .line 46
    .line 47
    .line 48
    move-result v11

    .line 49
    if-ge v10, v11, :cond_11

    .line 50
    .line 51
    iget v10, v2, Lldg;->c:I

    .line 52
    .line 53
    if-ltz v10, :cond_11

    .line 54
    .line 55
    invoke-interface {v9}, Ljava/util/List;->size()I

    .line 56
    .line 57
    .line 58
    move-result v9

    .line 59
    if-ge v10, v9, :cond_11

    .line 60
    .line 61
    iget-object v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 62
    .line 63
    iget v10, v2, Lldg;->c:I

    .line 64
    .line 65
    invoke-interface {v9, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v9

    .line 69
    move-object v11, v9

    .line 70
    check-cast v11, Lldc;

    .line 71
    .line 72
    iget v9, v11, Lldc;->k:I

    .line 73
    .line 74
    iput v9, v2, Lldg;->d:I

    .line 75
    .line 76
    invoke-virtual {v0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 77
    .line 78
    .line 79
    move-result v9

    .line 80
    const/16 v17, 0x0

    .line 81
    .line 82
    const/4 v10, -0x1

    .line 83
    const/4 v12, 0x1

    .line 84
    if-eqz v9, :cond_8

    .line 85
    .line 86
    invoke-virtual {v0}, Lkd;->aJ()I

    .line 87
    .line 88
    .line 89
    move-result v9

    .line 90
    invoke-virtual {v0}, Lkd;->aK()I

    .line 91
    .line 92
    .line 93
    move-result v13

    .line 94
    iget v14, v0, Lkd;->E:I

    .line 95
    .line 96
    iget v15, v2, Lldg;->e:I

    .line 97
    .line 98
    iget v4, v2, Lldg;->i:I

    .line 99
    .line 100
    if-ne v4, v10, :cond_3

    .line 101
    .line 102
    iget v4, v11, Lldc;->c:I

    .line 103
    .line 104
    sub-int/2addr v15, v4

    .line 105
    :cond_3
    move v4, v15

    .line 106
    iget v15, v2, Lldg;->d:I

    .line 107
    .line 108
    int-to-float v9, v9

    .line 109
    sub-int/2addr v14, v13

    .line 110
    iget-object v13, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->o:Llde;

    .line 111
    .line 112
    iget v13, v13, Llde;->d:I

    .line 113
    .line 114
    int-to-float v13, v13

    .line 115
    iget v6, v11, Lldc;->d:I

    .line 116
    .line 117
    int-to-float v14, v14

    .line 118
    sub-float/2addr v14, v13

    .line 119
    sub-float/2addr v9, v13

    .line 120
    move v13, v15

    .line 121
    const/16 v19, 0x0

    .line 122
    .line 123
    :goto_1
    add-int v10, v15, v6

    .line 124
    .line 125
    if-ge v13, v10, :cond_7

    .line 126
    .line 127
    invoke-virtual {v0, v13}, Lcom/google/android/flexbox/FlexboxLayoutManager;->H(I)Landroid/view/View;

    .line 128
    .line 129
    .line 130
    move-result-object v10

    .line 131
    move/from16 v20, v3

    .line 132
    .line 133
    iget v3, v2, Lldg;->i:I

    .line 134
    .line 135
    move/from16 v21, v4

    .line 136
    .line 137
    sget-object v4, Lcom/google/android/flexbox/FlexboxLayoutManager;->h:Landroid/graphics/Rect;

    .line 138
    .line 139
    if-ne v3, v12, :cond_4

    .line 140
    .line 141
    invoke-virtual {v0, v10, v4}, Lkd;->aS(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 142
    .line 143
    .line 144
    const/4 v3, -0x1

    .line 145
    const/4 v4, 0x0

    .line 146
    invoke-super {v0, v10, v3, v4}, Lkd;->aR(Landroid/view/View;IZ)V

    .line 147
    .line 148
    .line 149
    goto :goto_2

    .line 150
    :cond_4
    const/4 v3, 0x0

    .line 151
    invoke-virtual {v0, v10, v4}, Lkd;->aS(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 152
    .line 153
    .line 154
    move/from16 v4, v19

    .line 155
    .line 156
    invoke-super {v0, v10, v4, v3}, Lkd;->aR(Landroid/view/View;IZ)V

    .line 157
    .line 158
    .line 159
    add-int/lit8 v19, v4, 0x1

    .line 160
    .line 161
    :goto_2
    move v3, v9

    .line 162
    iget-object v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->e:Lldd;

    .line 163
    .line 164
    iget-object v4, v9, Lldd;->b:[J

    .line 165
    .line 166
    move/from16 v23, v13

    .line 167
    .line 168
    aget-wide v12, v4, v23

    .line 169
    .line 170
    long-to-int v4, v12

    .line 171
    invoke-static {v12, v13}, Lldd;->j(J)I

    .line 172
    .line 173
    .line 174
    move-result v12

    .line 175
    invoke-virtual {v10}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 176
    .line 177
    .line 178
    move-result-object v13

    .line 179
    check-cast v13, Lldf;

    .line 180
    .line 181
    invoke-direct {v0, v10, v4, v12, v13}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bO(Landroid/view/View;IILke;)Z

    .line 182
    .line 183
    .line 184
    move-result v24

    .line 185
    if-eqz v24, :cond_5

    .line 186
    .line 187
    invoke-virtual {v10, v4, v12}, Landroid/view/View;->measure(II)V

    .line 188
    .line 189
    .line 190
    :cond_5
    iget v4, v13, Lldf;->leftMargin:I

    .line 191
    .line 192
    invoke-static {v10}, Lcom/google/android/flexbox/FlexboxLayoutManager;->by(Landroid/view/View;)I

    .line 193
    .line 194
    .line 195
    move-result v12

    .line 196
    add-int/2addr v4, v12

    .line 197
    int-to-float v4, v4

    .line 198
    add-float/2addr v3, v4

    .line 199
    iget v4, v13, Lldf;->rightMargin:I

    .line 200
    .line 201
    invoke-static {v10}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bA(Landroid/view/View;)I

    .line 202
    .line 203
    .line 204
    move-result v12

    .line 205
    add-int/2addr v4, v12

    .line 206
    int-to-float v4, v4

    .line 207
    sub-float v4, v14, v4

    .line 208
    .line 209
    invoke-static {v10}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bB(Landroid/view/View;)I

    .line 210
    .line 211
    .line 212
    move-result v12

    .line 213
    add-int v12, v21, v12

    .line 214
    .line 215
    iget-boolean v14, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->c:Z

    .line 216
    .line 217
    if-eqz v14, :cond_6

    .line 218
    .line 219
    invoke-static {v4}, Ljava/lang/Math;->round(F)I

    .line 220
    .line 221
    .line 222
    move-result v14

    .line 223
    invoke-virtual {v10}, Landroid/view/View;->getMeasuredWidth()I

    .line 224
    .line 225
    .line 226
    move-result v24

    .line 227
    sub-int v14, v14, v24

    .line 228
    .line 229
    move-object/from16 v24, v13

    .line 230
    .line 231
    move v13, v12

    .line 232
    move v12, v14

    .line 233
    invoke-static {v4}, Ljava/lang/Math;->round(F)I

    .line 234
    .line 235
    .line 236
    move-result v14

    .line 237
    invoke-virtual {v10}, Landroid/view/View;->getMeasuredHeight()I

    .line 238
    .line 239
    .line 240
    move-result v25

    .line 241
    add-int v25, v13, v25

    .line 242
    .line 243
    move/from16 v22, v3

    .line 244
    .line 245
    move/from16 v16, v15

    .line 246
    .line 247
    move-object/from16 v3, v24

    .line 248
    .line 249
    move/from16 v15, v25

    .line 250
    .line 251
    move/from16 v24, v4

    .line 252
    .line 253
    invoke-virtual/range {v9 .. v15}, Lldd;->f(Landroid/view/View;Lldc;IIII)V

    .line 254
    .line 255
    .line 256
    goto :goto_3

    .line 257
    :cond_6
    move/from16 v22, v3

    .line 258
    .line 259
    move/from16 v24, v4

    .line 260
    .line 261
    move-object v3, v13

    .line 262
    move/from16 v16, v15

    .line 263
    .line 264
    move v13, v12

    .line 265
    invoke-static/range {v22 .. v22}, Ljava/lang/Math;->round(F)I

    .line 266
    .line 267
    .line 268
    move-result v12

    .line 269
    invoke-static/range {v22 .. v22}, Ljava/lang/Math;->round(F)I

    .line 270
    .line 271
    .line 272
    move-result v14

    .line 273
    invoke-virtual {v10}, Landroid/view/View;->getMeasuredWidth()I

    .line 274
    .line 275
    .line 276
    move-result v15

    .line 277
    add-int/2addr v14, v15

    .line 278
    invoke-virtual {v10}, Landroid/view/View;->getMeasuredHeight()I

    .line 279
    .line 280
    .line 281
    move-result v15

    .line 282
    add-int/2addr v15, v13

    .line 283
    invoke-virtual/range {v9 .. v15}, Lldd;->f(Landroid/view/View;Lldc;IIII)V

    .line 284
    .line 285
    .line 286
    :goto_3
    invoke-virtual {v10}, Landroid/view/View;->getMeasuredWidth()I

    .line 287
    .line 288
    .line 289
    move-result v9

    .line 290
    iget v12, v3, Lldf;->rightMargin:I

    .line 291
    .line 292
    add-int/2addr v9, v12

    .line 293
    invoke-static {v10}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bA(Landroid/view/View;)I

    .line 294
    .line 295
    .line 296
    move-result v12

    .line 297
    add-int/2addr v9, v12

    .line 298
    int-to-float v9, v9

    .line 299
    add-float v9, v9, v17

    .line 300
    .line 301
    add-float v9, v22, v9

    .line 302
    .line 303
    invoke-virtual {v10}, Landroid/view/View;->getMeasuredWidth()I

    .line 304
    .line 305
    .line 306
    move-result v12

    .line 307
    iget v3, v3, Lldf;->leftMargin:I

    .line 308
    .line 309
    add-int/2addr v12, v3

    .line 310
    invoke-static {v10}, Lcom/google/android/flexbox/FlexboxLayoutManager;->by(Landroid/view/View;)I

    .line 311
    .line 312
    .line 313
    move-result v3

    .line 314
    add-int/2addr v12, v3

    .line 315
    int-to-float v3, v12

    .line 316
    add-float v3, v3, v17

    .line 317
    .line 318
    sub-float v14, v24, v3

    .line 319
    .line 320
    add-int/lit8 v13, v23, 0x1

    .line 321
    .line 322
    move/from16 v15, v16

    .line 323
    .line 324
    move/from16 v3, v20

    .line 325
    .line 326
    move/from16 v4, v21

    .line 327
    .line 328
    const/4 v12, 0x1

    .line 329
    goto/16 :goto_1

    .line 330
    .line 331
    :cond_7
    move/from16 v20, v3

    .line 332
    .line 333
    iget v3, v2, Lldg;->c:I

    .line 334
    .line 335
    iget-object v4, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 336
    .line 337
    iget v4, v4, Lldg;->i:I

    .line 338
    .line 339
    add-int/2addr v3, v4

    .line 340
    iput v3, v2, Lldg;->c:I

    .line 341
    .line 342
    iget v3, v11, Lldc;->c:I

    .line 343
    .line 344
    move/from16 v23, v5

    .line 345
    .line 346
    goto/16 :goto_8

    .line 347
    .line 348
    :cond_8
    move/from16 v20, v3

    .line 349
    .line 350
    move v4, v10

    .line 351
    invoke-virtual {v0}, Lkd;->aM()I

    .line 352
    .line 353
    .line 354
    move-result v3

    .line 355
    invoke-virtual {v0}, Lkd;->aH()I

    .line 356
    .line 357
    .line 358
    move-result v6

    .line 359
    invoke-virtual {v0}, Lkd;->aC()I

    .line 360
    .line 361
    .line 362
    move-result v9

    .line 363
    iget v10, v2, Lldg;->e:I

    .line 364
    .line 365
    iget v12, v2, Lldg;->i:I

    .line 366
    .line 367
    if-ne v12, v4, :cond_9

    .line 368
    .line 369
    iget v12, v11, Lldc;->c:I

    .line 370
    .line 371
    sub-int v13, v10, v12

    .line 372
    .line 373
    add-int/2addr v10, v12

    .line 374
    move/from16 v21, v10

    .line 375
    .line 376
    move/from16 v19, v13

    .line 377
    .line 378
    goto :goto_4

    .line 379
    :cond_9
    move/from16 v19, v10

    .line 380
    .line 381
    move/from16 v21, v19

    .line 382
    .line 383
    :goto_4
    iget v10, v2, Lldg;->d:I

    .line 384
    .line 385
    int-to-float v3, v3

    .line 386
    sub-int/2addr v9, v6

    .line 387
    iget-object v6, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->o:Llde;

    .line 388
    .line 389
    iget v6, v6, Llde;->d:I

    .line 390
    .line 391
    int-to-float v6, v6

    .line 392
    iget v12, v11, Lldc;->d:I

    .line 393
    .line 394
    int-to-float v9, v9

    .line 395
    sub-float/2addr v9, v6

    .line 396
    sub-float/2addr v3, v6

    .line 397
    move v13, v10

    .line 398
    const/4 v6, 0x0

    .line 399
    :goto_5
    add-int v14, v10, v12

    .line 400
    .line 401
    if-ge v13, v14, :cond_f

    .line 402
    .line 403
    move v14, v10

    .line 404
    invoke-virtual {v0, v13}, Lcom/google/android/flexbox/FlexboxLayoutManager;->H(I)Landroid/view/View;

    .line 405
    .line 406
    .line 407
    move-result-object v10

    .line 408
    move v15, v9

    .line 409
    iget-object v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->e:Lldd;

    .line 410
    .line 411
    iget-object v4, v9, Lldd;->b:[J

    .line 412
    .line 413
    move/from16 v16, v3

    .line 414
    .line 415
    aget-wide v3, v4, v13

    .line 416
    .line 417
    move/from16 v23, v5

    .line 418
    .line 419
    long-to-int v5, v3

    .line 420
    invoke-static {v3, v4}, Lldd;->j(J)I

    .line 421
    .line 422
    .line 423
    move-result v3

    .line 424
    invoke-virtual {v10}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 425
    .line 426
    .line 427
    move-result-object v4

    .line 428
    check-cast v4, Lldf;

    .line 429
    .line 430
    invoke-direct {v0, v10, v5, v3, v4}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bO(Landroid/view/View;IILke;)Z

    .line 431
    .line 432
    .line 433
    move-result v24

    .line 434
    if-eqz v24, :cond_a

    .line 435
    .line 436
    invoke-virtual {v10, v5, v3}, Landroid/view/View;->measure(II)V

    .line 437
    .line 438
    .line 439
    :cond_a
    iget v3, v4, Lldf;->topMargin:I

    .line 440
    .line 441
    invoke-static {v10}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bB(Landroid/view/View;)I

    .line 442
    .line 443
    .line 444
    move-result v5

    .line 445
    add-int/2addr v3, v5

    .line 446
    int-to-float v3, v3

    .line 447
    add-float v3, v16, v3

    .line 448
    .line 449
    iget v5, v4, Lldf;->rightMargin:I

    .line 450
    .line 451
    invoke-static {v10}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bv(Landroid/view/View;)I

    .line 452
    .line 453
    .line 454
    move-result v16

    .line 455
    add-int v5, v5, v16

    .line 456
    .line 457
    int-to-float v5, v5

    .line 458
    sub-float v5, v15, v5

    .line 459
    .line 460
    iget v15, v2, Lldg;->i:I

    .line 461
    .line 462
    move/from16 v24, v3

    .line 463
    .line 464
    sget-object v3, Lcom/google/android/flexbox/FlexboxLayoutManager;->h:Landroid/graphics/Rect;

    .line 465
    .line 466
    move/from16 v16, v12

    .line 467
    .line 468
    const/4 v12, 0x1

    .line 469
    if-ne v15, v12, :cond_b

    .line 470
    .line 471
    invoke-virtual {v0, v10, v3}, Lkd;->aS(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 472
    .line 473
    .line 474
    const/4 v3, 0x0

    .line 475
    const/4 v15, -0x1

    .line 476
    invoke-super {v0, v10, v15, v3}, Lkd;->aR(Landroid/view/View;IZ)V

    .line 477
    .line 478
    .line 479
    goto :goto_6

    .line 480
    :cond_b
    const/4 v12, 0x0

    .line 481
    invoke-virtual {v0, v10, v3}, Lkd;->aS(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 482
    .line 483
    .line 484
    invoke-super {v0, v10, v6, v12}, Lkd;->aR(Landroid/view/View;IZ)V

    .line 485
    .line 486
    .line 487
    add-int/lit8 v6, v6, 0x1

    .line 488
    .line 489
    :goto_6
    invoke-static {v10}, Lcom/google/android/flexbox/FlexboxLayoutManager;->by(Landroid/view/View;)I

    .line 490
    .line 491
    .line 492
    move-result v3

    .line 493
    add-int v3, v19, v3

    .line 494
    .line 495
    invoke-static {v10}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bA(Landroid/view/View;)I

    .line 496
    .line 497
    .line 498
    move-result v18

    .line 499
    sub-int v18, v21, v18

    .line 500
    .line 501
    iget-boolean v12, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->c:Z

    .line 502
    .line 503
    iget-boolean v15, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->k:Z

    .line 504
    .line 505
    if-eqz v12, :cond_d

    .line 506
    .line 507
    if-eqz v15, :cond_c

    .line 508
    .line 509
    invoke-virtual {v10}, Landroid/view/View;->getMeasuredWidth()I

    .line 510
    .line 511
    .line 512
    move-result v3

    .line 513
    sub-int v3, v18, v3

    .line 514
    .line 515
    invoke-static {v5}, Ljava/lang/Math;->round(F)I

    .line 516
    .line 517
    .line 518
    move-result v12

    .line 519
    invoke-virtual {v10}, Landroid/view/View;->getMeasuredHeight()I

    .line 520
    .line 521
    .line 522
    move-result v15

    .line 523
    sub-int/2addr v12, v15

    .line 524
    move/from16 v15, v16

    .line 525
    .line 526
    invoke-static {v5}, Ljava/lang/Math;->round(F)I

    .line 527
    .line 528
    .line 529
    move-result v16

    .line 530
    move/from16 v27, v14

    .line 531
    .line 532
    move v14, v12

    .line 533
    const/4 v12, 0x1

    .line 534
    move/from16 v22, v18

    .line 535
    .line 536
    move/from16 v18, v15

    .line 537
    .line 538
    move/from16 v15, v22

    .line 539
    .line 540
    move/from16 v22, v13

    .line 541
    .line 542
    move v13, v3

    .line 543
    invoke-virtual/range {v9 .. v16}, Lldd;->g(Landroid/view/View;Lldc;ZIIII)V

    .line 544
    .line 545
    .line 546
    goto :goto_7

    .line 547
    :cond_c
    move/from16 v22, v13

    .line 548
    .line 549
    move/from16 v27, v14

    .line 550
    .line 551
    move/from16 v15, v18

    .line 552
    .line 553
    move/from16 v18, v16

    .line 554
    .line 555
    invoke-virtual {v10}, Landroid/view/View;->getMeasuredWidth()I

    .line 556
    .line 557
    .line 558
    move-result v3

    .line 559
    sub-int v13, v15, v3

    .line 560
    .line 561
    invoke-static/range {v24 .. v24}, Ljava/lang/Math;->round(F)I

    .line 562
    .line 563
    .line 564
    move-result v14

    .line 565
    invoke-static/range {v24 .. v24}, Ljava/lang/Math;->round(F)I

    .line 566
    .line 567
    .line 568
    move-result v3

    .line 569
    invoke-virtual {v10}, Landroid/view/View;->getMeasuredHeight()I

    .line 570
    .line 571
    .line 572
    move-result v12

    .line 573
    add-int v16, v3, v12

    .line 574
    .line 575
    const/4 v12, 0x1

    .line 576
    invoke-virtual/range {v9 .. v16}, Lldd;->g(Landroid/view/View;Lldc;ZIIII)V

    .line 577
    .line 578
    .line 579
    goto :goto_7

    .line 580
    :cond_d
    move/from16 v22, v13

    .line 581
    .line 582
    move/from16 v27, v14

    .line 583
    .line 584
    move/from16 v18, v16

    .line 585
    .line 586
    if-eqz v15, :cond_e

    .line 587
    .line 588
    invoke-static {v5}, Ljava/lang/Math;->round(F)I

    .line 589
    .line 590
    .line 591
    move-result v12

    .line 592
    invoke-virtual {v10}, Landroid/view/View;->getMeasuredHeight()I

    .line 593
    .line 594
    .line 595
    move-result v13

    .line 596
    sub-int v14, v12, v13

    .line 597
    .line 598
    invoke-virtual {v10}, Landroid/view/View;->getMeasuredWidth()I

    .line 599
    .line 600
    .line 601
    move-result v12

    .line 602
    add-int v15, v3, v12

    .line 603
    .line 604
    invoke-static {v5}, Ljava/lang/Math;->round(F)I

    .line 605
    .line 606
    .line 607
    move-result v16

    .line 608
    const/4 v12, 0x0

    .line 609
    move v13, v3

    .line 610
    invoke-virtual/range {v9 .. v16}, Lldd;->g(Landroid/view/View;Lldc;ZIIII)V

    .line 611
    .line 612
    .line 613
    goto :goto_7

    .line 614
    :cond_e
    move v13, v3

    .line 615
    invoke-static/range {v24 .. v24}, Ljava/lang/Math;->round(F)I

    .line 616
    .line 617
    .line 618
    move-result v14

    .line 619
    invoke-virtual {v10}, Landroid/view/View;->getMeasuredWidth()I

    .line 620
    .line 621
    .line 622
    move-result v3

    .line 623
    add-int v15, v13, v3

    .line 624
    .line 625
    invoke-static/range {v24 .. v24}, Ljava/lang/Math;->round(F)I

    .line 626
    .line 627
    .line 628
    move-result v3

    .line 629
    invoke-virtual {v10}, Landroid/view/View;->getMeasuredHeight()I

    .line 630
    .line 631
    .line 632
    move-result v12

    .line 633
    add-int v16, v3, v12

    .line 634
    .line 635
    const/4 v12, 0x0

    .line 636
    invoke-virtual/range {v9 .. v16}, Lldd;->g(Landroid/view/View;Lldc;ZIIII)V

    .line 637
    .line 638
    .line 639
    :goto_7
    invoke-virtual {v10}, Landroid/view/View;->getMeasuredHeight()I

    .line 640
    .line 641
    .line 642
    move-result v3

    .line 643
    iget v9, v4, Lldf;->topMargin:I

    .line 644
    .line 645
    add-int/2addr v3, v9

    .line 646
    invoke-static {v10}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bv(Landroid/view/View;)I

    .line 647
    .line 648
    .line 649
    move-result v9

    .line 650
    add-int/2addr v3, v9

    .line 651
    int-to-float v3, v3

    .line 652
    add-float v3, v3, v17

    .line 653
    .line 654
    add-float v3, v24, v3

    .line 655
    .line 656
    invoke-virtual {v10}, Landroid/view/View;->getMeasuredHeight()I

    .line 657
    .line 658
    .line 659
    move-result v9

    .line 660
    iget v4, v4, Lldf;->bottomMargin:I

    .line 661
    .line 662
    add-int/2addr v9, v4

    .line 663
    invoke-static {v10}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bB(Landroid/view/View;)I

    .line 664
    .line 665
    .line 666
    move-result v4

    .line 667
    add-int/2addr v9, v4

    .line 668
    int-to-float v4, v9

    .line 669
    add-float v4, v4, v17

    .line 670
    .line 671
    sub-float v9, v5, v4

    .line 672
    .line 673
    add-int/lit8 v13, v22, 0x1

    .line 674
    .line 675
    move/from16 v12, v18

    .line 676
    .line 677
    move/from16 v5, v23

    .line 678
    .line 679
    move/from16 v10, v27

    .line 680
    .line 681
    goto/16 :goto_5

    .line 682
    .line 683
    :cond_f
    move/from16 v23, v5

    .line 684
    .line 685
    iget v3, v2, Lldg;->c:I

    .line 686
    .line 687
    iget-object v4, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 688
    .line 689
    iget v4, v4, Lldg;->i:I

    .line 690
    .line 691
    add-int/2addr v3, v4

    .line 692
    iput v3, v2, Lldg;->c:I

    .line 693
    .line 694
    iget v3, v11, Lldc;->c:I

    .line 695
    .line 696
    :goto_8
    add-int/2addr v8, v3

    .line 697
    if-nez v23, :cond_10

    .line 698
    .line 699
    iget-boolean v3, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->c:Z

    .line 700
    .line 701
    if-eqz v3, :cond_10

    .line 702
    .line 703
    iget v3, v2, Lldg;->e:I

    .line 704
    .line 705
    iget v4, v11, Lldc;->c:I

    .line 706
    .line 707
    iget v5, v2, Lldg;->i:I

    .line 708
    .line 709
    mul-int/2addr v4, v5

    .line 710
    sub-int/2addr v3, v4

    .line 711
    iput v3, v2, Lldg;->e:I

    .line 712
    .line 713
    goto :goto_9

    .line 714
    :cond_10
    iget v3, v2, Lldg;->e:I

    .line 715
    .line 716
    iget v4, v11, Lldc;->c:I

    .line 717
    .line 718
    iget v5, v2, Lldg;->i:I

    .line 719
    .line 720
    mul-int/2addr v4, v5

    .line 721
    add-int/2addr v3, v4

    .line 722
    iput v3, v2, Lldg;->e:I

    .line 723
    .line 724
    :goto_9
    iget v3, v11, Lldc;->c:I

    .line 725
    .line 726
    sub-int/2addr v7, v3

    .line 727
    move/from16 v3, v20

    .line 728
    .line 729
    move/from16 v5, v23

    .line 730
    .line 731
    goto/16 :goto_0

    .line 732
    .line 733
    :cond_11
    move/from16 v20, v3

    .line 734
    .line 735
    iget v3, v2, Lldg;->a:I

    .line 736
    .line 737
    sub-int/2addr v3, v8

    .line 738
    iput v3, v2, Lldg;->a:I

    .line 739
    .line 740
    iget v4, v2, Lldg;->f:I

    .line 741
    .line 742
    const/high16 v5, -0x80000000

    .line 743
    .line 744
    if-eq v4, v5, :cond_13

    .line 745
    .line 746
    add-int/2addr v4, v8

    .line 747
    iput v4, v2, Lldg;->f:I

    .line 748
    .line 749
    if-gez v3, :cond_12

    .line 750
    .line 751
    add-int/2addr v4, v3

    .line 752
    iput v4, v2, Lldg;->f:I

    .line 753
    .line 754
    :cond_12
    invoke-direct {v0, v1, v2}, Lcom/google/android/flexbox/FlexboxLayoutManager;->al(Lkj;Lldg;)V

    .line 755
    .line 756
    .line 757
    :cond_13
    iget v0, v2, Lldg;->a:I

    .line 758
    .line 759
    sub-int v3, v20, v0

    .line 760
    .line 761
    return v3
.end method

.method private final R(ILkj;Lkr;Z)I
    .locals 2

    .line 1
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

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
    iget-boolean v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->c:Z

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 13
    .line 14
    invoke-virtual {v0}, Ljs;->j()I

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    sub-int v0, p1, v0

    .line 19
    .line 20
    if-lez v0, :cond_1

    .line 21
    .line 22
    invoke-direct {p0, v0, p2, p3}, Lcom/google/android/flexbox/FlexboxLayoutManager;->V(ILkj;Lkr;)I

    .line 23
    .line 24
    .line 25
    move-result p2

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    iget-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 28
    .line 29
    invoke-virtual {v0}, Ljs;->f()I

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    sub-int/2addr v0, p1

    .line 34
    if-lez v0, :cond_1

    .line 35
    .line 36
    neg-int v0, v0

    .line 37
    invoke-direct {p0, v0, p2, p3}, Lcom/google/android/flexbox/FlexboxLayoutManager;->V(ILkj;Lkr;)I

    .line 38
    .line 39
    .line 40
    move-result p2

    .line 41
    neg-int p2, p2

    .line 42
    :goto_0
    move v1, p2

    .line 43
    add-int/2addr p1, v1

    .line 44
    if-eqz p4, :cond_1

    .line 45
    .line 46
    iget-object p2, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 47
    .line 48
    invoke-virtual {p2}, Ljs;->f()I

    .line 49
    .line 50
    .line 51
    move-result p2

    .line 52
    sub-int/2addr p2, p1

    .line 53
    if-lez p2, :cond_1

    .line 54
    .line 55
    iget-object p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 56
    .line 57
    invoke-virtual {p0, p2}, Ljs;->n(I)V

    .line 58
    .line 59
    .line 60
    add-int/2addr v1, p2

    .line 61
    :cond_1
    return v1
.end method

.method private final S(ILkj;Lkr;Z)I
    .locals 2

    .line 1
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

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
    iget-boolean v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->c:Z

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 13
    .line 14
    invoke-virtual {v0}, Ljs;->f()I

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    sub-int/2addr v0, p1

    .line 19
    if-lez v0, :cond_1

    .line 20
    .line 21
    neg-int v0, v0

    .line 22
    invoke-direct {p0, v0, p2, p3}, Lcom/google/android/flexbox/FlexboxLayoutManager;->V(ILkj;Lkr;)I

    .line 23
    .line 24
    .line 25
    move-result p2

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    iget-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 28
    .line 29
    invoke-virtual {v0}, Ljs;->j()I

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    sub-int v0, p1, v0

    .line 34
    .line 35
    if-lez v0, :cond_1

    .line 36
    .line 37
    invoke-direct {p0, v0, p2, p3}, Lcom/google/android/flexbox/FlexboxLayoutManager;->V(ILkj;Lkr;)I

    .line 38
    .line 39
    .line 40
    move-result p2

    .line 41
    neg-int p2, p2

    .line 42
    :goto_0
    move v1, p2

    .line 43
    add-int/2addr p1, v1

    .line 44
    if-eqz p4, :cond_1

    .line 45
    .line 46
    iget-object p2, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 47
    .line 48
    invoke-virtual {p2}, Ljs;->j()I

    .line 49
    .line 50
    .line 51
    move-result p2

    .line 52
    sub-int/2addr p1, p2

    .line 53
    if-lez p1, :cond_1

    .line 54
    .line 55
    iget-object p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 56
    .line 57
    neg-int p2, p1

    .line 58
    invoke-virtual {p0, p2}, Ljs;->n(I)V

    .line 59
    .line 60
    .line 61
    sub-int/2addr v1, p1

    .line 62
    :cond_1
    return v1
.end method

.method private final V(ILkj;Lkr;)I
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-virtual {v0}, Lkd;->aA()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    if-eqz v1, :cond_11

    .line 9
    .line 10
    if-eqz p1, :cond_11

    .line 11
    .line 12
    invoke-direct {v0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->ak()V

    .line 13
    .line 14
    .line 15
    iget-object v1, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 16
    .line 17
    const/4 v3, 0x1

    .line 18
    iput-boolean v3, v1, Lldg;->j:Z

    .line 19
    .line 20
    invoke-virtual {v0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    if-nez v1, :cond_0

    .line 25
    .line 26
    iget-boolean v1, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->c:Z

    .line 27
    .line 28
    if-eqz v1, :cond_0

    .line 29
    .line 30
    move v1, v3

    .line 31
    goto :goto_0

    .line 32
    :cond_0
    move v1, v2

    .line 33
    :goto_0
    const/4 v4, -0x1

    .line 34
    if-eqz v1, :cond_1

    .line 35
    .line 36
    if-gez p1, :cond_2

    .line 37
    .line 38
    goto :goto_1

    .line 39
    :cond_1
    if-lez p1, :cond_2

    .line 40
    .line 41
    :goto_1
    move v5, v3

    .line 42
    goto :goto_2

    .line 43
    :cond_2
    move v5, v4

    .line 44
    :goto_2
    invoke-static/range {p1 .. p1}, Ljava/lang/Math;->abs(I)I

    .line 45
    .line 46
    .line 47
    move-result v6

    .line 48
    iget-object v7, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 49
    .line 50
    iput v5, v7, Lldg;->i:I

    .line 51
    .line 52
    invoke-virtual {v0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 53
    .line 54
    .line 55
    move-result v7

    .line 56
    iget v8, v0, Lkd;->E:I

    .line 57
    .line 58
    iget v9, v0, Lkd;->C:I

    .line 59
    .line 60
    invoke-static {v8, v9}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 61
    .line 62
    .line 63
    move-result v10

    .line 64
    invoke-virtual {v0}, Lkd;->aC()I

    .line 65
    .line 66
    .line 67
    move-result v8

    .line 68
    iget v9, v0, Lkd;->D:I

    .line 69
    .line 70
    invoke-static {v8, v9}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 71
    .line 72
    .line 73
    move-result v15

    .line 74
    if-nez v7, :cond_3

    .line 75
    .line 76
    iget-boolean v8, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->c:Z

    .line 77
    .line 78
    if-eqz v8, :cond_3

    .line 79
    .line 80
    move v8, v3

    .line 81
    goto :goto_3

    .line 82
    :cond_3
    move v8, v2

    .line 83
    :goto_3
    if-ne v5, v3, :cond_8

    .line 84
    .line 85
    invoke-virtual {v0}, Lkd;->aA()I

    .line 86
    .line 87
    .line 88
    move-result v3

    .line 89
    add-int/2addr v3, v4

    .line 90
    invoke-virtual {v0, v3}, Lkd;->aP(I)Landroid/view/View;

    .line 91
    .line 92
    .line 93
    move-result-object v3

    .line 94
    if-eqz v3, :cond_e

    .line 95
    .line 96
    iget-object v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 97
    .line 98
    iget-object v11, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 99
    .line 100
    invoke-virtual {v11, v3}, Ljs;->a(Landroid/view/View;)I

    .line 101
    .line 102
    .line 103
    move-result v11

    .line 104
    iput v11, v9, Lldg;->e:I

    .line 105
    .line 106
    iget-object v11, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->e:Lldd;

    .line 107
    .line 108
    invoke-static {v3}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bz(Landroid/view/View;)I

    .line 109
    .line 110
    .line 111
    move-result v9

    .line 112
    iget-object v12, v11, Lldd;->a:[I

    .line 113
    .line 114
    aget v12, v12, v9

    .line 115
    .line 116
    iget-object v13, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 117
    .line 118
    invoke-interface {v13, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object v12

    .line 122
    check-cast v12, Lldc;

    .line 123
    .line 124
    invoke-direct {v0, v3, v12}, Lcom/google/android/flexbox/FlexboxLayoutManager;->ac(Landroid/view/View;Lldc;)Landroid/view/View;

    .line 125
    .line 126
    .line 127
    move-result-object v3

    .line 128
    iget-object v12, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 129
    .line 130
    invoke-static {v12}, Lldg;->a(Lldg;)V

    .line 131
    .line 132
    .line 133
    iget-object v12, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 134
    .line 135
    iget v13, v12, Lldg;->h:I

    .line 136
    .line 137
    add-int/2addr v9, v13

    .line 138
    iput v9, v12, Lldg;->d:I

    .line 139
    .line 140
    iget-object v13, v11, Lldd;->a:[I

    .line 141
    .line 142
    array-length v14, v13

    .line 143
    if-gt v14, v9, :cond_4

    .line 144
    .line 145
    iput v4, v12, Lldg;->c:I

    .line 146
    .line 147
    goto :goto_4

    .line 148
    :cond_4
    aget v9, v13, v9

    .line 149
    .line 150
    iput v9, v12, Lldg;->c:I

    .line 151
    .line 152
    :goto_4
    iget-object v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 153
    .line 154
    if-eqz v8, :cond_5

    .line 155
    .line 156
    invoke-virtual {v9, v3}, Ljs;->d(Landroid/view/View;)I

    .line 157
    .line 158
    .line 159
    move-result v8

    .line 160
    iput v8, v12, Lldg;->e:I

    .line 161
    .line 162
    iget-object v8, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 163
    .line 164
    iget-object v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 165
    .line 166
    invoke-virtual {v9, v3}, Ljs;->d(Landroid/view/View;)I

    .line 167
    .line 168
    .line 169
    move-result v3

    .line 170
    neg-int v3, v3

    .line 171
    iget-object v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 172
    .line 173
    invoke-virtual {v9}, Ljs;->j()I

    .line 174
    .line 175
    .line 176
    move-result v9

    .line 177
    add-int/2addr v3, v9

    .line 178
    iput v3, v8, Lldg;->f:I

    .line 179
    .line 180
    iget-object v3, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 181
    .line 182
    iget v8, v3, Lldg;->f:I

    .line 183
    .line 184
    invoke-static {v8, v2}, Ljava/lang/Math;->max(II)I

    .line 185
    .line 186
    .line 187
    move-result v8

    .line 188
    iput v8, v3, Lldg;->f:I

    .line 189
    .line 190
    goto :goto_5

    .line 191
    :cond_5
    invoke-virtual {v9, v3}, Ljs;->a(Landroid/view/View;)I

    .line 192
    .line 193
    .line 194
    move-result v8

    .line 195
    iput v8, v12, Lldg;->e:I

    .line 196
    .line 197
    iget-object v8, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 198
    .line 199
    iget-object v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 200
    .line 201
    invoke-virtual {v9, v3}, Ljs;->a(Landroid/view/View;)I

    .line 202
    .line 203
    .line 204
    move-result v3

    .line 205
    iget-object v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 206
    .line 207
    invoke-virtual {v9}, Ljs;->f()I

    .line 208
    .line 209
    .line 210
    move-result v9

    .line 211
    sub-int/2addr v3, v9

    .line 212
    iput v3, v8, Lldg;->f:I

    .line 213
    .line 214
    :goto_5
    iget-object v3, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 215
    .line 216
    iget v3, v3, Lldg;->c:I

    .line 217
    .line 218
    if-eq v3, v4, :cond_6

    .line 219
    .line 220
    iget-object v8, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 221
    .line 222
    invoke-interface {v8}, Ljava/util/List;->size()I

    .line 223
    .line 224
    .line 225
    move-result v8

    .line 226
    add-int/2addr v8, v4

    .line 227
    if-le v3, v8, :cond_d

    .line 228
    .line 229
    :cond_6
    iget-object v3, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 230
    .line 231
    iget v3, v3, Lldg;->d:I

    .line 232
    .line 233
    invoke-virtual {v0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->k()I

    .line 234
    .line 235
    .line 236
    move-result v4

    .line 237
    if-gt v3, v4, :cond_d

    .line 238
    .line 239
    iget-object v3, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 240
    .line 241
    iget v3, v3, Lldg;->f:I

    .line 242
    .line 243
    sub-int v14, v6, v3

    .line 244
    .line 245
    iget-object v12, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->N:Lquc;

    .line 246
    .line 247
    invoke-virtual {v12}, Lquc;->a()V

    .line 248
    .line 249
    .line 250
    if-lez v14, :cond_d

    .line 251
    .line 252
    iget-object v3, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 253
    .line 254
    if-eqz v7, :cond_7

    .line 255
    .line 256
    move-object v9, v12

    .line 257
    iget v12, v3, Lldg;->d:I

    .line 258
    .line 259
    const/4 v13, -0x1

    .line 260
    move-object v8, v11

    .line 261
    move v11, v14

    .line 262
    iget-object v14, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 263
    .line 264
    invoke-virtual/range {v8 .. v14}, Lldd;->k(Lquc;IIIILjava/util/List;)V

    .line 265
    .line 266
    .line 267
    move v13, v15

    .line 268
    goto :goto_6

    .line 269
    :cond_7
    move-object v8, v11

    .line 270
    iget v3, v3, Lldg;->d:I

    .line 271
    .line 272
    const/16 v16, -0x1

    .line 273
    .line 274
    iget-object v4, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 275
    .line 276
    move-object/from16 v17, v4

    .line 277
    .line 278
    move v13, v15

    .line 279
    move v15, v3

    .line 280
    move-object v11, v8

    .line 281
    invoke-virtual/range {v11 .. v17}, Lldd;->k(Lquc;IIIILjava/util/List;)V

    .line 282
    .line 283
    .line 284
    :goto_6
    iget-object v3, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 285
    .line 286
    iget v3, v3, Lldg;->d:I

    .line 287
    .line 288
    invoke-virtual {v8, v10, v13, v3}, Lldd;->b(III)V

    .line 289
    .line 290
    .line 291
    iget-object v3, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 292
    .line 293
    iget v3, v3, Lldg;->d:I

    .line 294
    .line 295
    invoke-virtual {v8, v3}, Lldd;->h(I)V

    .line 296
    .line 297
    .line 298
    goto/16 :goto_9

    .line 299
    .line 300
    :cond_8
    invoke-virtual {v0, v2}, Lkd;->aP(I)Landroid/view/View;

    .line 301
    .line 302
    .line 303
    move-result-object v3

    .line 304
    if-eqz v3, :cond_e

    .line 305
    .line 306
    iget-object v7, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 307
    .line 308
    iget-object v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 309
    .line 310
    invoke-virtual {v9, v3}, Ljs;->d(Landroid/view/View;)I

    .line 311
    .line 312
    .line 313
    move-result v9

    .line 314
    iput v9, v7, Lldg;->e:I

    .line 315
    .line 316
    iget-object v7, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->e:Lldd;

    .line 317
    .line 318
    invoke-static {v3}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bz(Landroid/view/View;)I

    .line 319
    .line 320
    .line 321
    move-result v9

    .line 322
    iget-object v10, v7, Lldd;->a:[I

    .line 323
    .line 324
    aget v10, v10, v9

    .line 325
    .line 326
    iget-object v11, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 327
    .line 328
    invoke-interface {v11, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 329
    .line 330
    .line 331
    move-result-object v10

    .line 332
    check-cast v10, Lldc;

    .line 333
    .line 334
    invoke-direct {v0, v3, v10}, Lcom/google/android/flexbox/FlexboxLayoutManager;->Y(Landroid/view/View;Lldc;)Landroid/view/View;

    .line 335
    .line 336
    .line 337
    move-result-object v3

    .line 338
    iget-object v10, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 339
    .line 340
    invoke-static {v10}, Lldg;->a(Lldg;)V

    .line 341
    .line 342
    .line 343
    iget-object v7, v7, Lldd;->a:[I

    .line 344
    .line 345
    aget v7, v7, v9

    .line 346
    .line 347
    if-ne v7, v4, :cond_9

    .line 348
    .line 349
    move v7, v2

    .line 350
    :cond_9
    if-lez v7, :cond_a

    .line 351
    .line 352
    iget-object v10, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 353
    .line 354
    add-int/lit8 v11, v7, -0x1

    .line 355
    .line 356
    invoke-interface {v10, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 357
    .line 358
    .line 359
    move-result-object v10

    .line 360
    check-cast v10, Lldc;

    .line 361
    .line 362
    iget-object v11, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 363
    .line 364
    iget v10, v10, Lldc;->d:I

    .line 365
    .line 366
    sub-int/2addr v9, v10

    .line 367
    iput v9, v11, Lldg;->d:I

    .line 368
    .line 369
    goto :goto_7

    .line 370
    :cond_a
    iget-object v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 371
    .line 372
    iput v4, v9, Lldg;->d:I

    .line 373
    .line 374
    :goto_7
    iget-object v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 375
    .line 376
    if-lez v7, :cond_b

    .line 377
    .line 378
    add-int/2addr v7, v4

    .line 379
    goto :goto_8

    .line 380
    :cond_b
    move v7, v2

    .line 381
    :goto_8
    iput v7, v9, Lldg;->c:I

    .line 382
    .line 383
    iget-object v4, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 384
    .line 385
    if-eqz v8, :cond_c

    .line 386
    .line 387
    invoke-virtual {v4, v3}, Ljs;->a(Landroid/view/View;)I

    .line 388
    .line 389
    .line 390
    move-result v4

    .line 391
    iput v4, v9, Lldg;->e:I

    .line 392
    .line 393
    iget-object v4, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 394
    .line 395
    iget-object v7, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 396
    .line 397
    invoke-virtual {v7, v3}, Ljs;->a(Landroid/view/View;)I

    .line 398
    .line 399
    .line 400
    move-result v3

    .line 401
    iget-object v7, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 402
    .line 403
    invoke-virtual {v7}, Ljs;->f()I

    .line 404
    .line 405
    .line 406
    move-result v7

    .line 407
    sub-int/2addr v3, v7

    .line 408
    iput v3, v4, Lldg;->f:I

    .line 409
    .line 410
    iget-object v3, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 411
    .line 412
    iget v4, v3, Lldg;->f:I

    .line 413
    .line 414
    invoke-static {v4, v2}, Ljava/lang/Math;->max(II)I

    .line 415
    .line 416
    .line 417
    move-result v4

    .line 418
    iput v4, v3, Lldg;->f:I

    .line 419
    .line 420
    goto :goto_9

    .line 421
    :cond_c
    invoke-virtual {v4, v3}, Ljs;->d(Landroid/view/View;)I

    .line 422
    .line 423
    .line 424
    move-result v4

    .line 425
    iput v4, v9, Lldg;->e:I

    .line 426
    .line 427
    iget-object v4, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 428
    .line 429
    iget-object v7, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 430
    .line 431
    invoke-virtual {v7, v3}, Ljs;->d(Landroid/view/View;)I

    .line 432
    .line 433
    .line 434
    move-result v3

    .line 435
    neg-int v3, v3

    .line 436
    iget-object v7, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 437
    .line 438
    invoke-virtual {v7}, Ljs;->j()I

    .line 439
    .line 440
    .line 441
    move-result v7

    .line 442
    add-int/2addr v3, v7

    .line 443
    iput v3, v4, Lldg;->f:I

    .line 444
    .line 445
    :cond_d
    :goto_9
    iget-object v3, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 446
    .line 447
    iget v4, v3, Lldg;->f:I

    .line 448
    .line 449
    sub-int v4, v6, v4

    .line 450
    .line 451
    iput v4, v3, Lldg;->a:I

    .line 452
    .line 453
    :cond_e
    iget-object v3, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 454
    .line 455
    iget v4, v3, Lldg;->f:I

    .line 456
    .line 457
    move-object/from16 v7, p2

    .line 458
    .line 459
    move-object/from16 v8, p3

    .line 460
    .line 461
    invoke-direct {v0, v7, v8, v3}, Lcom/google/android/flexbox/FlexboxLayoutManager;->Q(Lkj;Lkr;Lldg;)I

    .line 462
    .line 463
    .line 464
    move-result v3

    .line 465
    add-int/2addr v4, v3

    .line 466
    if-ltz v4, :cond_11

    .line 467
    .line 468
    if-eqz v1, :cond_f

    .line 469
    .line 470
    if-le v6, v4, :cond_10

    .line 471
    .line 472
    neg-int v1, v5

    .line 473
    mul-int/2addr v1, v4

    .line 474
    goto :goto_a

    .line 475
    :cond_f
    if-le v6, v4, :cond_10

    .line 476
    .line 477
    mul-int v1, v5, v4

    .line 478
    .line 479
    goto :goto_a

    .line 480
    :cond_10
    move/from16 v1, p1

    .line 481
    .line 482
    :goto_a
    iget-object v2, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 483
    .line 484
    neg-int v3, v1

    .line 485
    invoke-virtual {v2, v3}, Ljs;->n(I)V

    .line 486
    .line 487
    .line 488
    iget-object v0, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 489
    .line 490
    iput v1, v0, Lldg;->g:I

    .line 491
    .line 492
    move v2, v1

    .line 493
    :cond_11
    return v2
.end method

.method private final W(I)I
    .locals 4

    .line 1
    invoke-virtual {p0}, Lkd;->aA()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_4

    .line 6
    .line 7
    if-eqz p1, :cond_4

    .line 8
    .line 9
    invoke-direct {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->ak()V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    iget-object v1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->L:Landroid/view/View;

    .line 17
    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    invoke-virtual {v1}, Landroid/view/View;->getWidth()I

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    iget v1, p0, Lkd;->E:I

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    invoke-virtual {v1}, Landroid/view/View;->getHeight()I

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    invoke-virtual {p0}, Lkd;->aC()I

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    :goto_0
    invoke-virtual {p0}, Lkd;->aE()I

    .line 36
    .line 37
    .line 38
    move-result v2

    .line 39
    const/4 v3, 0x1

    .line 40
    if-ne v2, v3, :cond_2

    .line 41
    .line 42
    invoke-static {p1}, Ljava/lang/Math;->abs(I)I

    .line 43
    .line 44
    .line 45
    move-result v2

    .line 46
    iget-object p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->o:Llde;

    .line 47
    .line 48
    if-gez p1, :cond_1

    .line 49
    .line 50
    iget p0, p0, Llde;->d:I

    .line 51
    .line 52
    add-int/2addr v1, p0

    .line 53
    sub-int/2addr v1, v0

    .line 54
    invoke-static {v1, v2}, Ljava/lang/Math;->min(II)I

    .line 55
    .line 56
    .line 57
    move-result p0

    .line 58
    goto :goto_1

    .line 59
    :cond_1
    iget p0, p0, Llde;->d:I

    .line 60
    .line 61
    add-int v0, p0, p1

    .line 62
    .line 63
    if-lez v0, :cond_5

    .line 64
    .line 65
    goto :goto_1

    .line 66
    :cond_2
    iget-object p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->o:Llde;

    .line 67
    .line 68
    if-lez p1, :cond_3

    .line 69
    .line 70
    iget p0, p0, Llde;->d:I

    .line 71
    .line 72
    sub-int/2addr v1, p0

    .line 73
    sub-int/2addr v1, v0

    .line 74
    invoke-static {v1, p1}, Ljava/lang/Math;->min(II)I

    .line 75
    .line 76
    .line 77
    move-result p1

    .line 78
    goto :goto_2

    .line 79
    :cond_3
    iget p0, p0, Llde;->d:I

    .line 80
    .line 81
    add-int v0, p0, p1

    .line 82
    .line 83
    if-gez v0, :cond_5

    .line 84
    .line 85
    :goto_1
    neg-int p1, p0

    .line 86
    goto :goto_2

    .line 87
    :cond_4
    const/4 p1, 0x0

    .line 88
    :cond_5
    :goto_2
    return p1
.end method

.method private final X(I)Landroid/view/View;
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0}, Lkd;->aA()I

    .line 3
    .line 4
    .line 5
    move-result v1

    .line 6
    invoke-direct {p0, v0, v1, p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->ad(III)Landroid/view/View;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    if-eqz p1, :cond_0

    .line 11
    .line 12
    iget-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->e:Lldd;

    .line 13
    .line 14
    invoke-static {p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bz(Landroid/view/View;)I

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    iget-object v0, v0, Lldd;->a:[I

    .line 19
    .line 20
    aget v0, v0, v1

    .line 21
    .line 22
    const/4 v1, -0x1

    .line 23
    if-eq v0, v1, :cond_0

    .line 24
    .line 25
    iget-object v1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 26
    .line 27
    invoke-interface {v1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    check-cast v0, Lldc;

    .line 32
    .line 33
    invoke-direct {p0, p1, v0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->Y(Landroid/view/View;Lldc;)Landroid/view/View;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    goto :goto_0

    .line 38
    :cond_0
    const/4 p0, 0x0

    .line 39
    :goto_0
    return-object p0
.end method

.method private final Y(Landroid/view/View;Lldc;)Landroid/view/View;
    .locals 5

    .line 1
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget p2, p2, Lldc;->d:I

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    :goto_0
    if-ge v1, p2, :cond_2

    .line 9
    .line 10
    invoke-virtual {p0, v1}, Lkd;->aP(I)Landroid/view/View;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    if-eqz v2, :cond_1

    .line 15
    .line 16
    invoke-virtual {v2}, Landroid/view/View;->getVisibility()I

    .line 17
    .line 18
    .line 19
    move-result v3

    .line 20
    const/16 v4, 0x8

    .line 21
    .line 22
    if-eq v3, v4, :cond_1

    .line 23
    .line 24
    iget-boolean v3, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->c:Z

    .line 25
    .line 26
    if-eqz v3, :cond_0

    .line 27
    .line 28
    if-nez v0, :cond_0

    .line 29
    .line 30
    iget-object v3, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 31
    .line 32
    invoke-virtual {v3, p1}, Ljs;->a(Landroid/view/View;)I

    .line 33
    .line 34
    .line 35
    move-result v3

    .line 36
    iget-object v4, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 37
    .line 38
    invoke-virtual {v4, v2}, Ljs;->a(Landroid/view/View;)I

    .line 39
    .line 40
    .line 41
    move-result v4

    .line 42
    if-ge v3, v4, :cond_1

    .line 43
    .line 44
    goto :goto_1

    .line 45
    :cond_0
    iget-object v3, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 46
    .line 47
    invoke-virtual {v3, p1}, Ljs;->d(Landroid/view/View;)I

    .line 48
    .line 49
    .line 50
    move-result v3

    .line 51
    iget-object v4, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 52
    .line 53
    invoke-virtual {v4, v2}, Ljs;->d(Landroid/view/View;)I

    .line 54
    .line 55
    .line 56
    move-result v4

    .line 57
    if-le v3, v4, :cond_1

    .line 58
    .line 59
    :goto_1
    move-object p1, v2

    .line 60
    :cond_1
    add-int/lit8 v1, v1, 0x1

    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_2
    return-object p1
.end method

.method private final aa(I)Landroid/view/View;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lkd;->aA()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, -0x1

    .line 6
    add-int/2addr v0, v1

    .line 7
    invoke-direct {p0, v0, v1, p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->ad(III)Landroid/view/View;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    if-nez p1, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    iget-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->e:Lldd;

    .line 16
    .line 17
    invoke-static {p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bz(Landroid/view/View;)I

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    iget-object v0, v0, Lldd;->a:[I

    .line 22
    .line 23
    aget v0, v0, v1

    .line 24
    .line 25
    iget-object v1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 26
    .line 27
    invoke-interface {v1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    check-cast v0, Lldc;

    .line 32
    .line 33
    invoke-direct {p0, p1, v0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->ac(Landroid/view/View;Lldc;)Landroid/view/View;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    :goto_0
    return-object p0
.end method

.method private final ac(Landroid/view/View;Lldc;)Landroid/view/View;
    .locals 5

    .line 1
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0}, Lkd;->aA()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    add-int/lit8 v1, v1, -0x2

    .line 10
    .line 11
    invoke-virtual {p0}, Lkd;->aA()I

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    iget p2, p2, Lldc;->d:I

    .line 16
    .line 17
    sub-int/2addr v2, p2

    .line 18
    :goto_0
    add-int/lit8 p2, v2, -0x1

    .line 19
    .line 20
    if-le v1, p2, :cond_2

    .line 21
    .line 22
    invoke-virtual {p0, v1}, Lkd;->aP(I)Landroid/view/View;

    .line 23
    .line 24
    .line 25
    move-result-object p2

    .line 26
    if-eqz p2, :cond_1

    .line 27
    .line 28
    invoke-virtual {p2}, Landroid/view/View;->getVisibility()I

    .line 29
    .line 30
    .line 31
    move-result v3

    .line 32
    const/16 v4, 0x8

    .line 33
    .line 34
    if-eq v3, v4, :cond_1

    .line 35
    .line 36
    iget-boolean v3, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->c:Z

    .line 37
    .line 38
    if-eqz v3, :cond_0

    .line 39
    .line 40
    if-nez v0, :cond_0

    .line 41
    .line 42
    iget-object v3, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 43
    .line 44
    invoke-virtual {v3, p1}, Ljs;->d(Landroid/view/View;)I

    .line 45
    .line 46
    .line 47
    move-result v3

    .line 48
    iget-object v4, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 49
    .line 50
    invoke-virtual {v4, p2}, Ljs;->d(Landroid/view/View;)I

    .line 51
    .line 52
    .line 53
    move-result v4

    .line 54
    if-le v3, v4, :cond_1

    .line 55
    .line 56
    goto :goto_1

    .line 57
    :cond_0
    iget-object v3, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 58
    .line 59
    invoke-virtual {v3, p1}, Ljs;->a(Landroid/view/View;)I

    .line 60
    .line 61
    .line 62
    move-result v3

    .line 63
    iget-object v4, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 64
    .line 65
    invoke-virtual {v4, p2}, Ljs;->a(Landroid/view/View;)I

    .line 66
    .line 67
    .line 68
    move-result v4

    .line 69
    if-ge v3, v4, :cond_1

    .line 70
    .line 71
    :goto_1
    move-object p1, p2

    .line 72
    :cond_1
    add-int/lit8 v1, v1, -0x1

    .line 73
    .line 74
    goto :goto_0

    .line 75
    :cond_2
    return-object p1
.end method

.method private final ad(III)Landroid/view/View;
    .locals 7

    .line 1
    invoke-direct {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->ak()V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->ai()V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljs;->j()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    iget-object v1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 14
    .line 15
    invoke-virtual {v1}, Ljs;->f()I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    const/4 v2, 0x0

    .line 20
    move v4, p1

    .line 21
    move-object v3, v2

    .line 22
    :goto_0
    if-eq v4, p2, :cond_4

    .line 23
    .line 24
    invoke-virtual {p0, v4}, Lkd;->aP(I)Landroid/view/View;

    .line 25
    .line 26
    .line 27
    move-result-object v5

    .line 28
    if-eqz v5, :cond_2

    .line 29
    .line 30
    invoke-static {v5}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bz(Landroid/view/View;)I

    .line 31
    .line 32
    .line 33
    move-result v6

    .line 34
    if-ltz v6, :cond_2

    .line 35
    .line 36
    if-ge v6, p3, :cond_2

    .line 37
    .line 38
    invoke-virtual {v5}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 39
    .line 40
    .line 41
    move-result-object v6

    .line 42
    check-cast v6, Lke;

    .line 43
    .line 44
    invoke-virtual {v6}, Lke;->c()Z

    .line 45
    .line 46
    .line 47
    move-result v6

    .line 48
    if-eqz v6, :cond_0

    .line 49
    .line 50
    if-nez v3, :cond_2

    .line 51
    .line 52
    move-object v3, v5

    .line 53
    goto :goto_1

    .line 54
    :cond_0
    iget-object v6, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 55
    .line 56
    invoke-virtual {v6, v5}, Ljs;->d(Landroid/view/View;)I

    .line 57
    .line 58
    .line 59
    move-result v6

    .line 60
    if-lt v6, v0, :cond_1

    .line 61
    .line 62
    iget-object v6, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 63
    .line 64
    invoke-virtual {v6, v5}, Ljs;->a(Landroid/view/View;)I

    .line 65
    .line 66
    .line 67
    move-result v6

    .line 68
    if-gt v6, v1, :cond_1

    .line 69
    .line 70
    move-object v2, v5

    .line 71
    goto :goto_3

    .line 72
    :cond_1
    if-nez v2, :cond_2

    .line 73
    .line 74
    move-object v2, v5

    .line 75
    :cond_2
    :goto_1
    if-le p2, p1, :cond_3

    .line 76
    .line 77
    const/4 v5, 0x1

    .line 78
    goto :goto_2

    .line 79
    :cond_3
    const/4 v5, -0x1

    .line 80
    :goto_2
    add-int/2addr v4, v5

    .line 81
    goto :goto_0

    .line 82
    :cond_4
    if-nez v2, :cond_5

    .line 83
    .line 84
    move-object v2, v3

    .line 85
    :cond_5
    :goto_3
    return-object v2
.end method

.method private final ag()V
    .locals 1

    .line 1
    iget-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->o:Llde;

    .line 7
    .line 8
    invoke-virtual {p0}, Llde;->b()V

    .line 9
    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput v0, p0, Llde;->d:I

    .line 13
    .line 14
    return-void
.end method

.method private final ai()V
    .locals 1

    .line 1
    iget-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lldg;

    .line 6
    .line 7
    invoke-direct {v0}, Lldg;-><init>()V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method private final ak()V
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 2
    .line 3
    if-nez v0, :cond_3

    .line 4
    .line 5
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    iget v1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->b:I

    .line 10
    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    if-nez v1, :cond_0

    .line 14
    .line 15
    new-instance v0, Ljq;

    .line 16
    .line 17
    invoke-direct {v0, p0}, Ljs;-><init>(Lkd;)V

    .line 18
    .line 19
    .line 20
    iput-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 21
    .line 22
    new-instance v0, Ljr;

    .line 23
    .line 24
    invoke-direct {v0, p0}, Ljs;-><init>(Lkd;)V

    .line 25
    .line 26
    .line 27
    iput-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->g:Ljs;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    new-instance v0, Ljr;

    .line 31
    .line 32
    invoke-direct {v0, p0}, Ljs;-><init>(Lkd;)V

    .line 33
    .line 34
    .line 35
    iput-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 36
    .line 37
    new-instance v0, Ljq;

    .line 38
    .line 39
    invoke-direct {v0, p0}, Ljs;-><init>(Lkd;)V

    .line 40
    .line 41
    .line 42
    iput-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->g:Ljs;

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_1
    if-nez v1, :cond_2

    .line 46
    .line 47
    new-instance v0, Ljr;

    .line 48
    .line 49
    invoke-direct {v0, p0}, Ljs;-><init>(Lkd;)V

    .line 50
    .line 51
    .line 52
    iput-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 53
    .line 54
    new-instance v0, Ljq;

    .line 55
    .line 56
    invoke-direct {v0, p0}, Ljs;-><init>(Lkd;)V

    .line 57
    .line 58
    .line 59
    iput-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->g:Ljs;

    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_2
    new-instance v0, Ljq;

    .line 63
    .line 64
    invoke-direct {v0, p0}, Ljs;-><init>(Lkd;)V

    .line 65
    .line 66
    .line 67
    iput-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 68
    .line 69
    new-instance v0, Ljr;

    .line 70
    .line 71
    invoke-direct {v0, p0}, Ljs;-><init>(Lkd;)V

    .line 72
    .line 73
    .line 74
    iput-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->g:Ljs;

    .line 75
    .line 76
    :cond_3
    :goto_0
    return-void
.end method

.method private final al(Lkj;Lldg;)V
    .locals 11

    .line 1
    iget-boolean v0, p2, Lldg;->j:Z

    .line 2
    .line 3
    if-eqz v0, :cond_9

    .line 4
    .line 5
    iget v0, p2, Lldg;->i:I

    .line 6
    .line 7
    const/4 v1, -0x1

    .line 8
    if-ne v0, v1, :cond_4

    .line 9
    .line 10
    iget v0, p2, Lldg;->f:I

    .line 11
    .line 12
    if-ltz v0, :cond_9

    .line 13
    .line 14
    invoke-virtual {p0}, Lkd;->aA()I

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-eqz v0, :cond_9

    .line 19
    .line 20
    add-int/lit8 v2, v0, -0x1

    .line 21
    .line 22
    invoke-virtual {p0, v2}, Lkd;->aP(I)Landroid/view/View;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    if-eqz v3, :cond_9

    .line 27
    .line 28
    iget-object v4, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->e:Lldd;

    .line 29
    .line 30
    iget-object v4, v4, Lldd;->a:[I

    .line 31
    .line 32
    invoke-static {v3}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bz(Landroid/view/View;)I

    .line 33
    .line 34
    .line 35
    move-result v3

    .line 36
    aget v3, v4, v3

    .line 37
    .line 38
    if-eq v3, v1, :cond_9

    .line 39
    .line 40
    iget-object v1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 41
    .line 42
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    check-cast v1, Lldc;

    .line 47
    .line 48
    move v4, v2

    .line 49
    :goto_0
    if-ltz v4, :cond_3

    .line 50
    .line 51
    invoke-virtual {p0, v4}, Lkd;->aP(I)Landroid/view/View;

    .line 52
    .line 53
    .line 54
    move-result-object v5

    .line 55
    if-eqz v5, :cond_2

    .line 56
    .line 57
    iget v6, p2, Lldg;->f:I

    .line 58
    .line 59
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 60
    .line 61
    .line 62
    move-result v7

    .line 63
    if-nez v7, :cond_0

    .line 64
    .line 65
    iget-boolean v7, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->c:Z

    .line 66
    .line 67
    if-eqz v7, :cond_0

    .line 68
    .line 69
    iget-object v7, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 70
    .line 71
    invoke-virtual {v7, v5}, Ljs;->a(Landroid/view/View;)I

    .line 72
    .line 73
    .line 74
    move-result v7

    .line 75
    if-gt v7, v6, :cond_3

    .line 76
    .line 77
    goto :goto_1

    .line 78
    :cond_0
    iget-object v7, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 79
    .line 80
    invoke-virtual {v7, v5}, Ljs;->d(Landroid/view/View;)I

    .line 81
    .line 82
    .line 83
    move-result v7

    .line 84
    iget-object v8, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 85
    .line 86
    invoke-virtual {v8}, Ljs;->e()I

    .line 87
    .line 88
    .line 89
    move-result v8

    .line 90
    sub-int/2addr v8, v6

    .line 91
    if-lt v7, v8, :cond_3

    .line 92
    .line 93
    :goto_1
    iget v6, v1, Lldc;->k:I

    .line 94
    .line 95
    invoke-static {v5}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bz(Landroid/view/View;)I

    .line 96
    .line 97
    .line 98
    move-result v5

    .line 99
    if-ne v6, v5, :cond_2

    .line 100
    .line 101
    if-gtz v3, :cond_1

    .line 102
    .line 103
    move v0, v4

    .line 104
    goto :goto_2

    .line 105
    :cond_1
    iget v0, p2, Lldg;->i:I

    .line 106
    .line 107
    add-int/2addr v3, v0

    .line 108
    iget-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 109
    .line 110
    invoke-interface {v0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    check-cast v0, Lldc;

    .line 115
    .line 116
    move-object v1, v0

    .line 117
    move v0, v4

    .line 118
    :cond_2
    add-int/lit8 v4, v4, -0x1

    .line 119
    .line 120
    goto :goto_0

    .line 121
    :cond_3
    :goto_2
    invoke-direct {p0, p1, v0, v2}, Lcom/google/android/flexbox/FlexboxLayoutManager;->am(Lkj;II)V

    .line 122
    .line 123
    .line 124
    goto :goto_5

    .line 125
    :cond_4
    iget v0, p2, Lldg;->f:I

    .line 126
    .line 127
    if-ltz v0, :cond_9

    .line 128
    .line 129
    invoke-virtual {p0}, Lkd;->aA()I

    .line 130
    .line 131
    .line 132
    move-result v0

    .line 133
    if-eqz v0, :cond_9

    .line 134
    .line 135
    const/4 v2, 0x0

    .line 136
    invoke-virtual {p0, v2}, Lkd;->aP(I)Landroid/view/View;

    .line 137
    .line 138
    .line 139
    move-result-object v3

    .line 140
    if-eqz v3, :cond_9

    .line 141
    .line 142
    iget-object v4, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->e:Lldd;

    .line 143
    .line 144
    iget-object v4, v4, Lldd;->a:[I

    .line 145
    .line 146
    invoke-static {v3}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bz(Landroid/view/View;)I

    .line 147
    .line 148
    .line 149
    move-result v3

    .line 150
    aget v3, v4, v3

    .line 151
    .line 152
    if-eq v3, v1, :cond_9

    .line 153
    .line 154
    iget-object v4, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 155
    .line 156
    invoke-interface {v4, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 157
    .line 158
    .line 159
    move-result-object v4

    .line 160
    check-cast v4, Lldc;

    .line 161
    .line 162
    move v6, v1

    .line 163
    move v5, v2

    .line 164
    :goto_3
    if-ge v5, v0, :cond_7

    .line 165
    .line 166
    invoke-virtual {p0, v5}, Lkd;->aP(I)Landroid/view/View;

    .line 167
    .line 168
    .line 169
    move-result-object v7

    .line 170
    if-eqz v7, :cond_6

    .line 171
    .line 172
    iget v8, p2, Lldg;->f:I

    .line 173
    .line 174
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 175
    .line 176
    .line 177
    move-result v9

    .line 178
    if-nez v9, :cond_5

    .line 179
    .line 180
    iget-boolean v9, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->c:Z

    .line 181
    .line 182
    if-eqz v9, :cond_5

    .line 183
    .line 184
    iget-object v9, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 185
    .line 186
    invoke-virtual {v9}, Ljs;->e()I

    .line 187
    .line 188
    .line 189
    move-result v9

    .line 190
    iget-object v10, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 191
    .line 192
    invoke-virtual {v10, v7}, Ljs;->d(Landroid/view/View;)I

    .line 193
    .line 194
    .line 195
    move-result v10

    .line 196
    sub-int/2addr v9, v10

    .line 197
    if-gt v9, v8, :cond_7

    .line 198
    .line 199
    goto :goto_4

    .line 200
    :cond_5
    iget-object v9, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 201
    .line 202
    invoke-virtual {v9, v7}, Ljs;->a(Landroid/view/View;)I

    .line 203
    .line 204
    .line 205
    move-result v9

    .line 206
    if-gt v9, v8, :cond_7

    .line 207
    .line 208
    :goto_4
    iget v8, v4, Lldc;->l:I

    .line 209
    .line 210
    invoke-static {v7}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bz(Landroid/view/View;)I

    .line 211
    .line 212
    .line 213
    move-result v7

    .line 214
    if-ne v8, v7, :cond_6

    .line 215
    .line 216
    iget-object v4, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 217
    .line 218
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 219
    .line 220
    .line 221
    move-result v4

    .line 222
    add-int/2addr v4, v1

    .line 223
    if-ge v3, v4, :cond_8

    .line 224
    .line 225
    iget v4, p2, Lldg;->i:I

    .line 226
    .line 227
    add-int/2addr v3, v4

    .line 228
    iget-object v4, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 229
    .line 230
    invoke-interface {v4, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 231
    .line 232
    .line 233
    move-result-object v4

    .line 234
    check-cast v4, Lldc;

    .line 235
    .line 236
    move v6, v5

    .line 237
    :cond_6
    add-int/lit8 v5, v5, 0x1

    .line 238
    .line 239
    goto :goto_3

    .line 240
    :cond_7
    move v5, v6

    .line 241
    :cond_8
    invoke-direct {p0, p1, v2, v5}, Lcom/google/android/flexbox/FlexboxLayoutManager;->am(Lkj;II)V

    .line 242
    .line 243
    .line 244
    :cond_9
    :goto_5
    return-void
.end method

.method private final am(Lkj;II)V
    .locals 0

    .line 1
    :goto_0
    if-lt p3, p2, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0, p3, p1}, Lkd;->bi(ILkj;)V

    .line 4
    .line 5
    .line 6
    add-int/lit8 p3, p3, -0x1

    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    return-void
.end method

.method private final aq()V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget v0, p0, Lkd;->D:I

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget v0, p0, Lkd;->C:I

    .line 11
    .line 12
    :goto_0
    iget-object p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 13
    .line 14
    const/4 v1, 0x1

    .line 15
    if-eqz v0, :cond_1

    .line 16
    .line 17
    const/high16 v2, -0x80000000

    .line 18
    .line 19
    if-eq v0, v2, :cond_1

    .line 20
    .line 21
    const/4 v1, 0x0

    .line 22
    :cond_1
    iput-boolean v1, p0, Lldg;->b:Z

    .line 23
    .line 24
    return-void
.end method

.method private final as(I)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->F()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-ge p1, v0, :cond_1

    .line 6
    .line 7
    invoke-virtual {p0}, Lkd;->aA()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    iget-object v1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->e:Lldd;

    .line 12
    .line 13
    invoke-virtual {v1, v0}, Lldd;->d(I)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {v1, v0}, Lldd;->e(I)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {v1, v0}, Lldd;->c(I)V

    .line 20
    .line 21
    .line 22
    iget-object v0, v1, Lldd;->a:[I

    .line 23
    .line 24
    array-length v0, v0

    .line 25
    if-ge p1, v0, :cond_1

    .line 26
    .line 27
    iput p1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->M:I

    .line 28
    .line 29
    const/4 p1, 0x0

    .line 30
    invoke-virtual {p0, p1}, Lkd;->aP(I)Landroid/view/View;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    if-eqz p1, :cond_1

    .line 35
    .line 36
    invoke-static {p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bz(Landroid/view/View;)I

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    iput v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->q:I

    .line 41
    .line 42
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    if-nez v0, :cond_0

    .line 47
    .line 48
    iget-boolean v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->c:Z

    .line 49
    .line 50
    if-eqz v0, :cond_0

    .line 51
    .line 52
    iget-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 53
    .line 54
    invoke-virtual {v0, p1}, Ljs;->a(Landroid/view/View;)I

    .line 55
    .line 56
    .line 57
    move-result p1

    .line 58
    iget-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 59
    .line 60
    invoke-virtual {v0}, Ljs;->g()I

    .line 61
    .line 62
    .line 63
    move-result v0

    .line 64
    add-int/2addr p1, v0

    .line 65
    iput p1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->r:I

    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_0
    iget-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 69
    .line 70
    invoke-virtual {v0, p1}, Ljs;->d(Landroid/view/View;)I

    .line 71
    .line 72
    .line 73
    move-result p1

    .line 74
    iget-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 75
    .line 76
    invoke-virtual {v0}, Ljs;->j()I

    .line 77
    .line 78
    .line 79
    move-result v0

    .line 80
    sub-int/2addr p1, v0

    .line 81
    iput p1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->r:I

    .line 82
    .line 83
    :cond_1
    :goto_0
    return-void
.end method

.method private final aw(Llde;ZZ)V
    .locals 2

    .line 1
    if-eqz p3, :cond_0

    .line 2
    .line 3
    invoke-direct {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->aq()V

    .line 4
    .line 5
    .line 6
    goto :goto_0

    .line 7
    :cond_0
    iget-object p3, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-boolean v0, p3, Lldg;->b:Z

    .line 11
    .line 12
    :goto_0
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 13
    .line 14
    .line 15
    move-result p3

    .line 16
    if-nez p3, :cond_1

    .line 17
    .line 18
    iget-boolean p3, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->c:Z

    .line 19
    .line 20
    if-eqz p3, :cond_1

    .line 21
    .line 22
    iget-object p3, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 23
    .line 24
    iget v0, p1, Llde;->c:I

    .line 25
    .line 26
    invoke-virtual {p0}, Lkd;->aK()I

    .line 27
    .line 28
    .line 29
    move-result v1

    .line 30
    sub-int/2addr v0, v1

    .line 31
    iput v0, p3, Lldg;->a:I

    .line 32
    .line 33
    goto :goto_1

    .line 34
    :cond_1
    iget-object p3, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 35
    .line 36
    iget-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 37
    .line 38
    invoke-virtual {v0}, Ljs;->f()I

    .line 39
    .line 40
    .line 41
    move-result v0

    .line 42
    iget v1, p1, Llde;->c:I

    .line 43
    .line 44
    sub-int/2addr v0, v1

    .line 45
    iput v0, p3, Lldg;->a:I

    .line 46
    .line 47
    :goto_1
    iget-object p3, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 48
    .line 49
    iget v0, p1, Llde;->a:I

    .line 50
    .line 51
    iput v0, p3, Lldg;->d:I

    .line 52
    .line 53
    invoke-static {p3}, Lldg;->a(Lldg;)V

    .line 54
    .line 55
    .line 56
    iget-object p3, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 57
    .line 58
    const/4 v0, 0x1

    .line 59
    iput v0, p3, Lldg;->i:I

    .line 60
    .line 61
    iget v1, p1, Llde;->c:I

    .line 62
    .line 63
    iput v1, p3, Lldg;->e:I

    .line 64
    .line 65
    const/high16 v1, -0x80000000

    .line 66
    .line 67
    iput v1, p3, Lldg;->f:I

    .line 68
    .line 69
    iget v1, p1, Llde;->b:I

    .line 70
    .line 71
    iput v1, p3, Lldg;->c:I

    .line 72
    .line 73
    if-eqz p2, :cond_2

    .line 74
    .line 75
    iget-object p2, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 76
    .line 77
    invoke-interface {p2}, Ljava/util/List;->size()I

    .line 78
    .line 79
    .line 80
    move-result p2

    .line 81
    if-le p2, v0, :cond_2

    .line 82
    .line 83
    iget p2, p1, Llde;->b:I

    .line 84
    .line 85
    if-ltz p2, :cond_2

    .line 86
    .line 87
    iget-object p3, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 88
    .line 89
    invoke-interface {p3}, Ljava/util/List;->size()I

    .line 90
    .line 91
    .line 92
    move-result p3

    .line 93
    add-int/lit8 p3, p3, -0x1

    .line 94
    .line 95
    if-ge p2, p3, :cond_2

    .line 96
    .line 97
    iget-object p2, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 98
    .line 99
    iget p1, p1, Llde;->b:I

    .line 100
    .line 101
    invoke-interface {p2, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    move-result-object p1

    .line 105
    check-cast p1, Lldc;

    .line 106
    .line 107
    iget-object p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 108
    .line 109
    iget p2, p0, Lldg;->c:I

    .line 110
    .line 111
    add-int/2addr p2, v0

    .line 112
    iput p2, p0, Lldg;->c:I

    .line 113
    .line 114
    iget p2, p0, Lldg;->d:I

    .line 115
    .line 116
    iget p1, p1, Lldc;->d:I

    .line 117
    .line 118
    add-int/2addr p2, p1

    .line 119
    iput p2, p0, Lldg;->d:I

    .line 120
    .line 121
    :cond_2
    return-void
.end method

.method private final ax(Llde;ZZ)V
    .locals 2

    .line 1
    if-eqz p3, :cond_0

    .line 2
    .line 3
    invoke-direct {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->aq()V

    .line 4
    .line 5
    .line 6
    goto :goto_0

    .line 7
    :cond_0
    iget-object p3, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-boolean v0, p3, Lldg;->b:Z

    .line 11
    .line 12
    :goto_0
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 13
    .line 14
    .line 15
    move-result p3

    .line 16
    if-nez p3, :cond_1

    .line 17
    .line 18
    iget-boolean p3, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->c:Z

    .line 19
    .line 20
    if-eqz p3, :cond_1

    .line 21
    .line 22
    iget-object p3, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 23
    .line 24
    iget-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->L:Landroid/view/View;

    .line 25
    .line 26
    invoke-virtual {v0}, Landroid/view/View;->getWidth()I

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    iget v1, p1, Llde;->c:I

    .line 31
    .line 32
    sub-int/2addr v0, v1

    .line 33
    iget-object v1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 34
    .line 35
    invoke-virtual {v1}, Ljs;->j()I

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    sub-int/2addr v0, v1

    .line 40
    iput v0, p3, Lldg;->a:I

    .line 41
    .line 42
    goto :goto_1

    .line 43
    :cond_1
    iget-object p3, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 44
    .line 45
    iget v0, p1, Llde;->c:I

    .line 46
    .line 47
    iget-object v1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 48
    .line 49
    invoke-virtual {v1}, Ljs;->j()I

    .line 50
    .line 51
    .line 52
    move-result v1

    .line 53
    sub-int/2addr v0, v1

    .line 54
    iput v0, p3, Lldg;->a:I

    .line 55
    .line 56
    :goto_1
    iget-object p3, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 57
    .line 58
    iget v0, p1, Llde;->a:I

    .line 59
    .line 60
    iput v0, p3, Lldg;->d:I

    .line 61
    .line 62
    invoke-static {p3}, Lldg;->a(Lldg;)V

    .line 63
    .line 64
    .line 65
    iget-object p3, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 66
    .line 67
    const/4 v0, -0x1

    .line 68
    iput v0, p3, Lldg;->i:I

    .line 69
    .line 70
    iget v1, p1, Llde;->c:I

    .line 71
    .line 72
    iput v1, p3, Lldg;->e:I

    .line 73
    .line 74
    const/high16 v1, -0x80000000

    .line 75
    .line 76
    iput v1, p3, Lldg;->f:I

    .line 77
    .line 78
    iget v1, p1, Llde;->b:I

    .line 79
    .line 80
    iput v1, p3, Lldg;->c:I

    .line 81
    .line 82
    if-eqz p2, :cond_2

    .line 83
    .line 84
    iget p2, p1, Llde;->b:I

    .line 85
    .line 86
    if-lez p2, :cond_2

    .line 87
    .line 88
    iget-object p2, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 89
    .line 90
    invoke-interface {p2}, Ljava/util/List;->size()I

    .line 91
    .line 92
    .line 93
    move-result p2

    .line 94
    iget p1, p1, Llde;->b:I

    .line 95
    .line 96
    if-le p2, p1, :cond_2

    .line 97
    .line 98
    iget-object p2, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 99
    .line 100
    invoke-interface {p2, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    check-cast p1, Lldc;

    .line 105
    .line 106
    iget-object p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 107
    .line 108
    iget p2, p0, Lldg;->c:I

    .line 109
    .line 110
    add-int/2addr p2, v0

    .line 111
    iput p2, p0, Lldg;->c:I

    .line 112
    .line 113
    iget p2, p0, Lldg;->d:I

    .line 114
    .line 115
    iget p1, p1, Lldc;->d:I

    .line 116
    .line 117
    sub-int/2addr p2, p1

    .line 118
    iput p2, p0, Lldg;->d:I

    .line 119
    .line 120
    :cond_2
    return-void
.end method

.method private final bO(Landroid/view/View;IILke;)Z
    .locals 1

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->isLayoutRequested()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-boolean p0, p0, Lkd;->y:Z

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p1}, Landroid/view/View;->getWidth()I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    iget v0, p4, Lke;->width:I

    .line 16
    .line 17
    invoke-static {p0, p2, v0}, Lrfl;->M(III)Z

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    if-eqz p0, :cond_0

    .line 22
    .line 23
    invoke-virtual {p1}, Landroid/view/View;->getHeight()I

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    iget p1, p4, Lke;->height:I

    .line 28
    .line 29
    invoke-static {p0, p3, p1}, Lrfl;->M(III)Z

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    if-eqz p0, :cond_0

    .line 34
    .line 35
    const/4 p0, 0x0

    .line 36
    goto :goto_0

    .line 37
    :cond_0
    const/4 p0, 0x1

    .line 38
    :goto_0
    return p0
.end method

.method private final bP(II)Landroid/view/View;
    .locals 12

    .line 1
    move v0, p1

    .line 2
    :goto_0
    if-eq v0, p2, :cond_5

    .line 3
    .line 4
    invoke-virtual {p0, v0}, Lkd;->aP(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    invoke-virtual {p0}, Lkd;->aJ()I

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    invoke-virtual {p0}, Lkd;->aM()I

    .line 13
    .line 14
    .line 15
    move-result v3

    .line 16
    iget v4, p0, Lkd;->E:I

    .line 17
    .line 18
    invoke-virtual {p0}, Lkd;->aK()I

    .line 19
    .line 20
    .line 21
    move-result v5

    .line 22
    sub-int/2addr v4, v5

    .line 23
    invoke-virtual {p0}, Lkd;->aC()I

    .line 24
    .line 25
    .line 26
    move-result v5

    .line 27
    invoke-virtual {p0}, Lkd;->aH()I

    .line 28
    .line 29
    .line 30
    move-result v6

    .line 31
    sub-int/2addr v5, v6

    .line 32
    invoke-virtual {v1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 33
    .line 34
    .line 35
    move-result-object v6

    .line 36
    check-cast v6, Lke;

    .line 37
    .line 38
    invoke-static {v1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bK(Landroid/view/View;)I

    .line 39
    .line 40
    .line 41
    move-result v7

    .line 42
    iget v6, v6, Lke;->leftMargin:I

    .line 43
    .line 44
    sub-int/2addr v7, v6

    .line 45
    invoke-virtual {v1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 46
    .line 47
    .line 48
    move-result-object v6

    .line 49
    check-cast v6, Lke;

    .line 50
    .line 51
    invoke-static {v1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bM(Landroid/view/View;)I

    .line 52
    .line 53
    .line 54
    move-result v8

    .line 55
    iget v6, v6, Lke;->topMargin:I

    .line 56
    .line 57
    sub-int/2addr v8, v6

    .line 58
    invoke-virtual {v1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 59
    .line 60
    .line 61
    move-result-object v6

    .line 62
    check-cast v6, Lke;

    .line 63
    .line 64
    invoke-static {v1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bL(Landroid/view/View;)I

    .line 65
    .line 66
    .line 67
    move-result v9

    .line 68
    iget v6, v6, Lke;->rightMargin:I

    .line 69
    .line 70
    add-int/2addr v9, v6

    .line 71
    invoke-virtual {v1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 72
    .line 73
    .line 74
    move-result-object v6

    .line 75
    check-cast v6, Lke;

    .line 76
    .line 77
    invoke-static {v1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bJ(Landroid/view/View;)I

    .line 78
    .line 79
    .line 80
    move-result v10

    .line 81
    iget v6, v6, Lke;->bottomMargin:I

    .line 82
    .line 83
    add-int/2addr v10, v6

    .line 84
    const/4 v6, 0x0

    .line 85
    const/4 v11, 0x1

    .line 86
    if-ge v7, v4, :cond_0

    .line 87
    .line 88
    if-ge v9, v2, :cond_0

    .line 89
    .line 90
    move v2, v6

    .line 91
    goto :goto_1

    .line 92
    :cond_0
    move v2, v11

    .line 93
    :goto_1
    if-ge v8, v5, :cond_1

    .line 94
    .line 95
    if-lt v10, v3, :cond_2

    .line 96
    .line 97
    :cond_1
    move v6, v11

    .line 98
    :cond_2
    if-eqz v2, :cond_3

    .line 99
    .line 100
    if-nez v6, :cond_6

    .line 101
    .line 102
    :cond_3
    if-gt p2, p1, :cond_4

    .line 103
    .line 104
    const/4 v11, -0x1

    .line 105
    :cond_4
    add-int/2addr v0, v11

    .line 106
    goto :goto_0

    .line 107
    :cond_5
    const/4 v1, 0x0

    .line 108
    :cond_6
    return-object v1
.end method


# virtual methods
.method public final A(Landroid/view/View;)I
    .locals 0

    .line 1
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-static {p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->by(Landroid/view/View;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    invoke-static {p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bA(Landroid/view/View;)I

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    invoke-static {p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bB(Landroid/view/View;)I

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    invoke-static {p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bv(Landroid/view/View;)I

    .line 21
    .line 22
    .line 23
    move-result p1

    .line 24
    :goto_0
    add-int/2addr p0, p1

    .line 25
    return p0
.end method

.method public final B(Landroid/view/View;Lldc;)V
    .locals 1

    .line 1
    sget-object v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->h:Landroid/graphics/Rect;

    .line 2
    .line 3
    invoke-virtual {p0, p1, v0}, Lkd;->aS(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    if-eqz p0, :cond_0

    .line 11
    .line 12
    invoke-static {p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->by(Landroid/view/View;)I

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    invoke-static {p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bA(Landroid/view/View;)I

    .line 17
    .line 18
    .line 19
    move-result p1

    .line 20
    add-int/2addr p0, p1

    .line 21
    iget p1, p2, Lldc;->a:I

    .line 22
    .line 23
    add-int/2addr p1, p0

    .line 24
    iput p1, p2, Lldc;->a:I

    .line 25
    .line 26
    iget p1, p2, Lldc;->b:I

    .line 27
    .line 28
    add-int/2addr p1, p0

    .line 29
    iput p1, p2, Lldc;->b:I

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    invoke-static {p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bB(Landroid/view/View;)I

    .line 33
    .line 34
    .line 35
    move-result p0

    .line 36
    invoke-static {p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bv(Landroid/view/View;)I

    .line 37
    .line 38
    .line 39
    move-result p1

    .line 40
    add-int/2addr p0, p1

    .line 41
    iget p1, p2, Lldc;->a:I

    .line 42
    .line 43
    add-int/2addr p1, p0

    .line 44
    iput p1, p2, Lldc;->a:I

    .line 45
    .line 46
    iget p1, p2, Lldc;->b:I

    .line 47
    .line 48
    add-int/2addr p1, p0

    .line 49
    iput p1, p2, Lldc;->b:I

    .line 50
    .line 51
    :goto_0
    return-void
.end method

.method public final C(Lke;)Z
    .locals 0

    .line 1
    instance-of p0, p1, Lldf;

    .line 2
    .line 3
    return p0
.end method

.method public F()I
    .locals 2

    .line 1
    invoke-virtual {p0}, Lkd;->aA()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, -0x1

    .line 6
    add-int/2addr v0, v1

    .line 7
    invoke-direct {p0, v0, v1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bP(II)Landroid/view/View;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    invoke-static {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bz(Landroid/view/View;)I

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    :cond_0
    return v1
.end method

.method public final G(Landroid/support/v7/widget/RecyclerView;II)V
    .locals 0

    .line 1
    invoke-static {p2, p3}, Ljava/lang/Math;->min(II)I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    invoke-direct {p0, p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->as(I)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final H(I)Landroid/view/View;
    .locals 1

    .line 1
    iget-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->J:Landroid/util/SparseArray;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Landroid/view/View;

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->l:Lkj;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lkj;->n(I)Landroid/view/View;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    :cond_0
    return-object v0
.end method

.method public final I(Lkr;)I
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->N(Lkr;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final J(I)V
    .locals 1

    .line 1
    iget v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->a:I

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lkd;->be()V

    .line 6
    .line 7
    .line 8
    iput p1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->a:I

    .line 9
    .line 10
    const/4 p1, 0x0

    .line 11
    iput-object p1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 12
    .line 13
    iput-object p1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->g:Ljs;

    .line 14
    .line 15
    invoke-direct {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->ag()V

    .line 16
    .line 17
    .line 18
    invoke-virtual {p0}, Lkd;->bk()V

    .line 19
    .line 20
    .line 21
    :cond_0
    return-void
.end method

.method public final K(I)V
    .locals 1

    .line 1
    iget v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->b:I

    .line 2
    .line 3
    if-eq v0, p1, :cond_2

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    if-nez p1, :cond_1

    .line 8
    .line 9
    :cond_0
    invoke-virtual {p0}, Lkd;->be()V

    .line 10
    .line 11
    .line 12
    invoke-direct {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->ag()V

    .line 13
    .line 14
    .line 15
    :cond_1
    iput p1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->b:I

    .line 16
    .line 17
    const/4 p1, 0x0

    .line 18
    iput-object p1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 19
    .line 20
    iput-object p1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->g:Ljs;

    .line 21
    .line 22
    invoke-virtual {p0}, Lkd;->bk()V

    .line 23
    .line 24
    .line 25
    :cond_2
    return-void
.end method

.method public final L(Lkr;)I
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->N(Lkr;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final M()V
    .locals 2

    .line 1
    iget v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->i:I

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    if-eq v0, v1, :cond_0

    .line 5
    .line 6
    invoke-virtual {p0}, Lkd;->be()V

    .line 7
    .line 8
    .line 9
    invoke-direct {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->ag()V

    .line 10
    .line 11
    .line 12
    iput v1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->i:I

    .line 13
    .line 14
    invoke-virtual {p0}, Lkd;->bk()V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final T(I)Landroid/graphics/PointF;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lkd;->aA()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    invoke-virtual {p0, v0}, Lkd;->aP(I)Landroid/view/View;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    if-eqz v0, :cond_2

    .line 13
    .line 14
    invoke-static {v0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bz(Landroid/view/View;)I

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-ge p1, v0, :cond_0

    .line 19
    .line 20
    const/4 p1, -0x1

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const/4 p1, 0x1

    .line 23
    :goto_0
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    int-to-float p1, p1

    .line 28
    const/4 v0, 0x0

    .line 29
    if-eqz p0, :cond_1

    .line 30
    .line 31
    new-instance p0, Landroid/graphics/PointF;

    .line 32
    .line 33
    invoke-direct {p0, v0, p1}, Landroid/graphics/PointF;-><init>(FF)V

    .line 34
    .line 35
    .line 36
    goto :goto_1

    .line 37
    :cond_1
    new-instance p0, Landroid/graphics/PointF;

    .line 38
    .line 39
    invoke-direct {p0, p1, v0}, Landroid/graphics/PointF;-><init>(FF)V

    .line 40
    .line 41
    .line 42
    goto :goto_1

    .line 43
    :cond_2
    const/4 p0, 0x0

    .line 44
    :goto_1
    return-object p0
.end method

.method public final U()Landroid/os/Parcelable;
    .locals 3

    .line 1
    iget-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->p:Lldh;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    new-instance p0, Lldh;

    .line 6
    .line 7
    invoke-direct {p0, v0}, Lldh;-><init>(Lldh;)V

    .line 8
    .line 9
    .line 10
    goto :goto_1

    .line 11
    :cond_0
    new-instance v0, Lldh;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0}, Lkd;->aA()I

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    if-lez v1, :cond_1

    .line 21
    .line 22
    const/4 v1, 0x0

    .line 23
    invoke-virtual {p0, v1}, Lkd;->aP(I)Landroid/view/View;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    invoke-static {v1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bz(Landroid/view/View;)I

    .line 28
    .line 29
    .line 30
    move-result v2

    .line 31
    iput v2, v0, Lldh;->a:I

    .line 32
    .line 33
    iget-object v2, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 34
    .line 35
    invoke-virtual {v2, v1}, Ljs;->d(Landroid/view/View;)I

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    iget-object p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 40
    .line 41
    invoke-virtual {p0}, Ljs;->j()I

    .line 42
    .line 43
    .line 44
    move-result p0

    .line 45
    sub-int/2addr v1, p0

    .line 46
    iput v1, v0, Lldh;->b:I

    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_1
    invoke-virtual {v0}, Lldh;->a()V

    .line 50
    .line 51
    .line 52
    :goto_0
    move-object p0, v0

    .line 53
    :goto_1
    return-object p0
.end method

.method public final a(Lkr;)I
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->O(Lkr;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final aZ(Ljx;Ljx;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lkd;->be()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final ae(Landroid/support/v7/widget/RecyclerView;Lkj;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final ah(Landroid/os/Parcelable;)V
    .locals 1

    .line 1
    instance-of v0, p1, Lldh;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Lldh;

    .line 6
    .line 7
    iput-object p1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->p:Lldh;

    .line 8
    .line 9
    invoke-virtual {p0}, Lkd;->bk()V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public aj(I)V
    .locals 0

    .line 1
    iput p1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->q:I

    .line 2
    .line 3
    const/high16 p1, -0x80000000

    .line 4
    .line 5
    iput p1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->r:I

    .line 6
    .line 7
    iget-object p1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->p:Lldh;

    .line 8
    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    invoke-virtual {p1}, Lldh;->a()V

    .line 12
    .line 13
    .line 14
    :cond_0
    invoke-virtual {p0}, Lkd;->bk()V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public an()Z
    .locals 2

    .line 1
    iget v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->b:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_1

    .line 10
    :cond_0
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_2

    .line 15
    .line 16
    iget v0, p0, Lkd;->E:I

    .line 17
    .line 18
    iget-object p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->L:Landroid/view/View;

    .line 19
    .line 20
    const/4 v1, 0x0

    .line 21
    if-eqz p0, :cond_1

    .line 22
    .line 23
    invoke-virtual {p0}, Landroid/view/View;->getWidth()I

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    goto :goto_0

    .line 28
    :cond_1
    move p0, v1

    .line 29
    :goto_0
    if-gt v0, p0, :cond_2

    .line 30
    .line 31
    move p0, v1

    .line 32
    goto :goto_1

    .line 33
    :cond_2
    const/4 p0, 0x1

    .line 34
    :goto_1
    return p0
.end method

.method public ao()Z
    .locals 3

    .line 1
    iget v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->b:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-nez p0, :cond_2

    .line 12
    .line 13
    goto :goto_1

    .line 14
    :cond_0
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-nez v0, :cond_3

    .line 19
    .line 20
    invoke-virtual {p0}, Lkd;->aC()I

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    iget-object p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->L:Landroid/view/View;

    .line 25
    .line 26
    if-eqz p0, :cond_1

    .line 27
    .line 28
    invoke-virtual {p0}, Landroid/view/View;->getHeight()I

    .line 29
    .line 30
    .line 31
    move-result p0

    .line 32
    goto :goto_0

    .line 33
    :cond_1
    move p0, v2

    .line 34
    :goto_0
    if-gt v0, p0, :cond_3

    .line 35
    .line 36
    :cond_2
    move v1, v2

    .line 37
    :cond_3
    :goto_1
    return v1
.end method

.method public final ap()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final ay(Landroid/support/v7/widget/RecyclerView;I)V
    .locals 1

    .line 1
    new-instance v0, Lkq;

    .line 2
    .line 3
    invoke-virtual {p1}, Landroid/support/v7/widget/RecyclerView;->getContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-direct {v0, p1}, Lkq;-><init>(Landroid/content/Context;)V

    .line 8
    .line 9
    .line 10
    iput p2, v0, Lkq;->b:I

    .line 11
    .line 12
    invoke-virtual {p0, v0}, Lkd;->br(Lkq;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final b(Lkr;)I
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->P(Lkr;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final ba(Landroid/support/v7/widget/RecyclerView;)V
    .locals 0

    .line 1
    invoke-virtual {p1}, Landroid/support/v7/widget/RecyclerView;->getParent()Landroid/view/ViewParent;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    check-cast p1, Landroid/view/View;

    .line 6
    .line 7
    iput-object p1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->L:Landroid/view/View;

    .line 8
    .line 9
    return-void
.end method

.method public final bc(Landroid/support/v7/widget/RecyclerView;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p2}, Lcom/google/android/flexbox/FlexboxLayoutManager;->as(I)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final c(Lkr;)I
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->O(Lkr;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final d(Lkr;)I
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->P(Lkr;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final e()I
    .locals 0

    .line 1
    iget p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->i:I

    .line 2
    .line 3
    return p0
.end method

.method public final f(Landroid/view/View;)I
    .locals 0

    .line 1
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-static {p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bB(Landroid/view/View;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    invoke-static {p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bv(Landroid/view/View;)I

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    invoke-static {p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->by(Landroid/view/View;)I

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    invoke-static {p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bA(Landroid/view/View;)I

    .line 21
    .line 22
    .line 23
    move-result p1

    .line 24
    :goto_0
    add-int/2addr p0, p1

    .line 25
    return p0
.end method

.method public final g()I
    .locals 0

    .line 1
    iget p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->a:I

    .line 2
    .line 3
    return p0
.end method

.method public final h(ILkj;Lkr;)I
    .locals 1

    .line 1
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->b:I

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-direct {p0, p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->W(I)I

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    iget-object p2, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->o:Llde;

    .line 16
    .line 17
    iget p3, p2, Llde;->d:I

    .line 18
    .line 19
    add-int/2addr p3, p1

    .line 20
    iput p3, p2, Llde;->d:I

    .line 21
    .line 22
    iget-object p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->g:Ljs;

    .line 23
    .line 24
    neg-int p2, p1

    .line 25
    invoke-virtual {p0, p2}, Ljs;->n(I)V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    invoke-direct {p0, p1, p2, p3}, Lcom/google/android/flexbox/FlexboxLayoutManager;->V(ILkj;Lkr;)I

    .line 30
    .line 31
    .line 32
    move-result p1

    .line 33
    iget-object p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->J:Landroid/util/SparseArray;

    .line 34
    .line 35
    invoke-virtual {p0}, Landroid/util/SparseArray;->clear()V

    .line 36
    .line 37
    .line 38
    :goto_0
    return p1
.end method

.method public final i(ILkj;Lkr;)I
    .locals 1

    .line 1
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_1

    .line 6
    .line 7
    iget v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->b:I

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_1

    .line 16
    .line 17
    :cond_0
    invoke-direct {p0, p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->W(I)I

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    iget-object p2, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->o:Llde;

    .line 22
    .line 23
    iget p3, p2, Llde;->d:I

    .line 24
    .line 25
    add-int/2addr p3, p1

    .line 26
    iput p3, p2, Llde;->d:I

    .line 27
    .line 28
    iget-object p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->g:Ljs;

    .line 29
    .line 30
    neg-int p2, p1

    .line 31
    invoke-virtual {p0, p2}, Ljs;->n(I)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_1
    invoke-direct {p0, p1, p2, p3}, Lcom/google/android/flexbox/FlexboxLayoutManager;->V(ILkj;Lkr;)I

    .line 36
    .line 37
    .line 38
    move-result p1

    .line 39
    iget-object p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->J:Landroid/util/SparseArray;

    .line 40
    .line 41
    invoke-virtual {p0}, Landroid/util/SparseArray;->clear()V

    .line 42
    .line 43
    .line 44
    :goto_0
    return p1
.end method

.method public final j()Lke;
    .locals 0

    .line 1
    new-instance p0, Lldf;

    .line 2
    .line 3
    invoke-direct {p0}, Lldf;-><init>()V

    .line 4
    .line 5
    .line 6
    return-object p0
.end method

.method public final k()I
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->m:Lkr;

    .line 2
    .line 3
    invoke-virtual {p0}, Lkr;->a()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final l(Landroid/content/Context;Landroid/util/AttributeSet;)Lke;
    .locals 0

    .line 1
    new-instance p0, Lldf;

    .line 2
    .line 3
    invoke-direct {p0, p1, p2}, Lldf;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    .line 4
    .line 5
    .line 6
    return-object p0
.end method

.method public final m()I
    .locals 0

    .line 1
    iget p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->b:I

    .line 2
    .line 3
    return p0
.end method

.method public final n()I
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    if-eqz v0, :cond_1

    .line 9
    .line 10
    iget-object v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 11
    .line 12
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    const/high16 v2, -0x80000000

    .line 17
    .line 18
    :goto_0
    if-ge v1, v0, :cond_0

    .line 19
    .line 20
    iget-object v3, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 21
    .line 22
    invoke-interface {v3, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    check-cast v3, Lldc;

    .line 27
    .line 28
    iget v3, v3, Lldc;->a:I

    .line 29
    .line 30
    invoke-static {v2, v3}, Ljava/lang/Math;->max(II)I

    .line 31
    .line 32
    .line 33
    move-result v2

    .line 34
    add-int/lit8 v1, v1, 0x1

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    move v1, v2

    .line 38
    :cond_1
    return v1
.end method

.method public final o()I
    .locals 0

    .line 1
    iget p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->j:I

    .line 2
    .line 3
    return p0
.end method

.method public final p(I)Landroid/view/View;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lcom/google/android/flexbox/FlexboxLayoutManager;->H(I)Landroid/view/View;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final q()Ljava/util/List;
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 2
    .line 3
    return-object p0
.end method

.method public final r(ILandroid/view/View;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->J:Landroid/util/SparseArray;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final s()Z
    .locals 1

    .line 1
    iget p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->a:I

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eqz p0, :cond_0

    .line 5
    .line 6
    if-eq p0, v0, :cond_0

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    :cond_0
    return v0
.end method

.method public final t(Landroid/support/v7/widget/RecyclerView;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p2}, Lcom/google/android/flexbox/FlexboxLayoutManager;->as(I)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final u(II)I
    .locals 2

    .line 1
    invoke-virtual {p0}, Lkd;->aC()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget v1, p0, Lkd;->D:I

    .line 6
    .line 7
    invoke-virtual {p0}, Lkd;->ao()Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    invoke-static {v0, v1, p1, p2, p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->aB(IIIIZ)I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    return p0
.end method

.method public final v(Landroid/support/v7/widget/RecyclerView;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p2}, Lcom/google/android/flexbox/FlexboxLayoutManager;->as(I)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final w(Landroid/support/v7/widget/RecyclerView;IILjava/lang/Object;)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2, p3}, Lkd;->bc(Landroid/support/v7/widget/RecyclerView;II)V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0, p2}, Lcom/google/android/flexbox/FlexboxLayoutManager;->as(I)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final x(Lkj;Lkr;)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    iput-object v1, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->l:Lkj;

    .line 8
    .line 9
    iput-object v2, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->m:Lkr;

    .line 10
    .line 11
    invoke-virtual {v2}, Lkr;->a()I

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    const/4 v4, 0x0

    .line 16
    if-nez v3, :cond_0

    .line 17
    .line 18
    iget-boolean v3, v2, Lkr;->g:Z

    .line 19
    .line 20
    if-nez v3, :cond_2e

    .line 21
    .line 22
    move v3, v4

    .line 23
    :cond_0
    invoke-virtual {v0}, Lkd;->aE()I

    .line 24
    .line 25
    .line 26
    move-result v5

    .line 27
    iget v6, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->a:I

    .line 28
    .line 29
    const/4 v7, 0x1

    .line 30
    if-eqz v6, :cond_4

    .line 31
    .line 32
    if-eq v6, v7, :cond_3

    .line 33
    .line 34
    const/4 v8, 0x2

    .line 35
    if-eq v6, v8, :cond_2

    .line 36
    .line 37
    if-ne v5, v7, :cond_1

    .line 38
    .line 39
    move v5, v7

    .line 40
    goto :goto_0

    .line 41
    :cond_1
    move v5, v4

    .line 42
    :goto_0
    iput-boolean v5, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->c:Z

    .line 43
    .line 44
    iput-boolean v7, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->k:Z

    .line 45
    .line 46
    goto :goto_3

    .line 47
    :cond_2
    if-ne v5, v7, :cond_5

    .line 48
    .line 49
    goto :goto_1

    .line 50
    :cond_3
    if-eq v5, v7, :cond_5

    .line 51
    .line 52
    goto :goto_1

    .line 53
    :cond_4
    if-ne v5, v7, :cond_5

    .line 54
    .line 55
    :goto_1
    move v5, v7

    .line 56
    goto :goto_2

    .line 57
    :cond_5
    move v5, v4

    .line 58
    :goto_2
    iput-boolean v5, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->c:Z

    .line 59
    .line 60
    iput-boolean v4, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->k:Z

    .line 61
    .line 62
    :goto_3
    invoke-direct {v0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->ak()V

    .line 63
    .line 64
    .line 65
    invoke-direct {v0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->ai()V

    .line 66
    .line 67
    .line 68
    iget-object v8, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->e:Lldd;

    .line 69
    .line 70
    invoke-virtual {v8, v3}, Lldd;->d(I)V

    .line 71
    .line 72
    .line 73
    invoke-virtual {v8, v3}, Lldd;->e(I)V

    .line 74
    .line 75
    .line 76
    invoke-virtual {v8, v3}, Lldd;->c(I)V

    .line 77
    .line 78
    .line 79
    iget-object v5, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 80
    .line 81
    iput-boolean v4, v5, Lldg;->j:Z

    .line 82
    .line 83
    iget-object v5, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->p:Lldh;

    .line 84
    .line 85
    if-eqz v5, :cond_6

    .line 86
    .line 87
    invoke-virtual {v5, v3}, Lldh;->b(I)Z

    .line 88
    .line 89
    .line 90
    move-result v6

    .line 91
    if-eqz v6, :cond_6

    .line 92
    .line 93
    iget v6, v5, Lldh;->a:I

    .line 94
    .line 95
    iput v6, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->q:I

    .line 96
    .line 97
    :cond_6
    iget-object v6, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->o:Llde;

    .line 98
    .line 99
    iget-boolean v9, v6, Llde;->f:Z

    .line 100
    .line 101
    const/high16 v10, -0x80000000

    .line 102
    .line 103
    const/4 v11, -0x1

    .line 104
    if-eqz v9, :cond_7

    .line 105
    .line 106
    iget v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->q:I

    .line 107
    .line 108
    if-ne v9, v11, :cond_7

    .line 109
    .line 110
    if-eqz v5, :cond_1d

    .line 111
    .line 112
    :cond_7
    invoke-virtual {v6}, Llde;->b()V

    .line 113
    .line 114
    .line 115
    iget-object v5, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->p:Lldh;

    .line 116
    .line 117
    iget-boolean v9, v2, Lkr;->g:Z

    .line 118
    .line 119
    if-nez v9, :cond_13

    .line 120
    .line 121
    iget v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->q:I

    .line 122
    .line 123
    if-eq v9, v11, :cond_13

    .line 124
    .line 125
    if-ltz v9, :cond_12

    .line 126
    .line 127
    invoke-virtual {v2}, Lkr;->a()I

    .line 128
    .line 129
    .line 130
    move-result v12

    .line 131
    if-ge v9, v12, :cond_12

    .line 132
    .line 133
    iget v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->q:I

    .line 134
    .line 135
    iput v9, v6, Llde;->a:I

    .line 136
    .line 137
    iget-object v12, v8, Lldd;->a:[I

    .line 138
    .line 139
    aget v9, v12, v9

    .line 140
    .line 141
    iput v9, v6, Llde;->b:I

    .line 142
    .line 143
    iget-object v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->p:Lldh;

    .line 144
    .line 145
    if-eqz v9, :cond_8

    .line 146
    .line 147
    invoke-virtual {v2}, Lkr;->a()I

    .line 148
    .line 149
    .line 150
    move-result v12

    .line 151
    invoke-virtual {v9, v12}, Lldh;->b(I)Z

    .line 152
    .line 153
    .line 154
    move-result v9

    .line 155
    if-eqz v9, :cond_8

    .line 156
    .line 157
    iget-object v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 158
    .line 159
    invoke-virtual {v9}, Ljs;->j()I

    .line 160
    .line 161
    .line 162
    move-result v9

    .line 163
    iget v5, v5, Lldh;->b:I

    .line 164
    .line 165
    add-int/2addr v9, v5

    .line 166
    iput v9, v6, Llde;->c:I

    .line 167
    .line 168
    iput-boolean v7, v6, Llde;->g:Z

    .line 169
    .line 170
    iput v11, v6, Llde;->b:I

    .line 171
    .line 172
    goto/16 :goto_9

    .line 173
    .line 174
    :cond_8
    iget v5, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->r:I

    .line 175
    .line 176
    if-ne v5, v10, :cond_10

    .line 177
    .line 178
    iget v5, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->q:I

    .line 179
    .line 180
    invoke-virtual {v0, v5}, Lkd;->Z(I)Landroid/view/View;

    .line 181
    .line 182
    .line 183
    move-result-object v5

    .line 184
    if-eqz v5, :cond_d

    .line 185
    .line 186
    iget-object v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 187
    .line 188
    invoke-virtual {v9, v5}, Ljs;->b(Landroid/view/View;)I

    .line 189
    .line 190
    .line 191
    move-result v9

    .line 192
    iget-object v12, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 193
    .line 194
    invoke-virtual {v12}, Ljs;->k()I

    .line 195
    .line 196
    .line 197
    move-result v12

    .line 198
    if-le v9, v12, :cond_9

    .line 199
    .line 200
    invoke-virtual {v6}, Llde;->a()V

    .line 201
    .line 202
    .line 203
    goto/16 :goto_9

    .line 204
    .line 205
    :cond_9
    iget-object v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 206
    .line 207
    invoke-virtual {v9, v5}, Ljs;->d(Landroid/view/View;)I

    .line 208
    .line 209
    .line 210
    move-result v9

    .line 211
    iget-object v12, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 212
    .line 213
    invoke-virtual {v12}, Ljs;->j()I

    .line 214
    .line 215
    .line 216
    move-result v12

    .line 217
    sub-int/2addr v9, v12

    .line 218
    iget-object v12, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 219
    .line 220
    if-gez v9, :cond_a

    .line 221
    .line 222
    invoke-virtual {v12}, Ljs;->j()I

    .line 223
    .line 224
    .line 225
    move-result v5

    .line 226
    iput v5, v6, Llde;->c:I

    .line 227
    .line 228
    iput-boolean v4, v6, Llde;->e:Z

    .line 229
    .line 230
    goto/16 :goto_9

    .line 231
    .line 232
    :cond_a
    invoke-virtual {v12}, Ljs;->f()I

    .line 233
    .line 234
    .line 235
    move-result v9

    .line 236
    iget-object v12, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 237
    .line 238
    invoke-virtual {v12, v5}, Ljs;->a(Landroid/view/View;)I

    .line 239
    .line 240
    .line 241
    move-result v12

    .line 242
    sub-int/2addr v9, v12

    .line 243
    if-gez v9, :cond_b

    .line 244
    .line 245
    iget-object v5, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 246
    .line 247
    invoke-virtual {v5}, Ljs;->f()I

    .line 248
    .line 249
    .line 250
    move-result v5

    .line 251
    iput v5, v6, Llde;->c:I

    .line 252
    .line 253
    iput-boolean v7, v6, Llde;->e:Z

    .line 254
    .line 255
    goto/16 :goto_9

    .line 256
    .line 257
    :cond_b
    iget-boolean v9, v6, Llde;->e:Z

    .line 258
    .line 259
    iget-object v12, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 260
    .line 261
    if-eqz v9, :cond_c

    .line 262
    .line 263
    invoke-virtual {v12, v5}, Ljs;->a(Landroid/view/View;)I

    .line 264
    .line 265
    .line 266
    move-result v5

    .line 267
    iget-object v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 268
    .line 269
    invoke-virtual {v9}, Ljs;->o()I

    .line 270
    .line 271
    .line 272
    move-result v9

    .line 273
    add-int/2addr v5, v9

    .line 274
    goto :goto_4

    .line 275
    :cond_c
    invoke-virtual {v12, v5}, Ljs;->d(Landroid/view/View;)I

    .line 276
    .line 277
    .line 278
    move-result v5

    .line 279
    :goto_4
    iput v5, v6, Llde;->c:I

    .line 280
    .line 281
    goto/16 :goto_9

    .line 282
    .line 283
    :cond_d
    invoke-virtual {v0}, Lkd;->aA()I

    .line 284
    .line 285
    .line 286
    move-result v5

    .line 287
    if-lez v5, :cond_f

    .line 288
    .line 289
    invoke-virtual {v0, v4}, Lkd;->aP(I)Landroid/view/View;

    .line 290
    .line 291
    .line 292
    move-result-object v5

    .line 293
    if-eqz v5, :cond_f

    .line 294
    .line 295
    invoke-static {v5}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bz(Landroid/view/View;)I

    .line 296
    .line 297
    .line 298
    move-result v5

    .line 299
    iget v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->q:I

    .line 300
    .line 301
    if-ge v9, v5, :cond_e

    .line 302
    .line 303
    move v5, v7

    .line 304
    goto :goto_5

    .line 305
    :cond_e
    move v5, v4

    .line 306
    :goto_5
    iput-boolean v5, v6, Llde;->e:Z

    .line 307
    .line 308
    :cond_f
    invoke-virtual {v6}, Llde;->a()V

    .line 309
    .line 310
    .line 311
    goto/16 :goto_9

    .line 312
    .line 313
    :cond_10
    invoke-virtual {v0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 314
    .line 315
    .line 316
    move-result v9

    .line 317
    if-nez v9, :cond_11

    .line 318
    .line 319
    iget-boolean v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->c:Z

    .line 320
    .line 321
    if-eqz v9, :cond_11

    .line 322
    .line 323
    iget-object v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 324
    .line 325
    invoke-virtual {v9}, Ljs;->g()I

    .line 326
    .line 327
    .line 328
    move-result v9

    .line 329
    sub-int/2addr v5, v9

    .line 330
    iput v5, v6, Llde;->c:I

    .line 331
    .line 332
    goto/16 :goto_9

    .line 333
    .line 334
    :cond_11
    iget-object v5, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 335
    .line 336
    invoke-virtual {v5}, Ljs;->j()I

    .line 337
    .line 338
    .line 339
    move-result v5

    .line 340
    iget v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->r:I

    .line 341
    .line 342
    add-int/2addr v5, v9

    .line 343
    iput v5, v6, Llde;->c:I

    .line 344
    .line 345
    goto/16 :goto_9

    .line 346
    .line 347
    :cond_12
    iput v11, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->q:I

    .line 348
    .line 349
    iput v10, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->r:I

    .line 350
    .line 351
    :cond_13
    invoke-virtual {v0}, Lkd;->aA()I

    .line 352
    .line 353
    .line 354
    move-result v5

    .line 355
    if-eqz v5, :cond_1c

    .line 356
    .line 357
    iget-boolean v5, v6, Llde;->e:Z

    .line 358
    .line 359
    if-eqz v5, :cond_14

    .line 360
    .line 361
    invoke-virtual {v2}, Lkr;->a()I

    .line 362
    .line 363
    .line 364
    move-result v5

    .line 365
    invoke-direct {v0, v5}, Lcom/google/android/flexbox/FlexboxLayoutManager;->aa(I)Landroid/view/View;

    .line 366
    .line 367
    .line 368
    move-result-object v5

    .line 369
    goto :goto_6

    .line 370
    :cond_14
    invoke-virtual {v2}, Lkr;->a()I

    .line 371
    .line 372
    .line 373
    move-result v5

    .line 374
    invoke-direct {v0, v5}, Lcom/google/android/flexbox/FlexboxLayoutManager;->X(I)Landroid/view/View;

    .line 375
    .line 376
    .line 377
    move-result-object v5

    .line 378
    :goto_6
    if-eqz v5, :cond_1c

    .line 379
    .line 380
    iget-object v9, v6, Llde;->h:Lcom/google/android/flexbox/FlexboxLayoutManager;

    .line 381
    .line 382
    iget v12, v9, Lcom/google/android/flexbox/FlexboxLayoutManager;->b:I

    .line 383
    .line 384
    if-nez v12, :cond_15

    .line 385
    .line 386
    iget-object v12, v9, Lcom/google/android/flexbox/FlexboxLayoutManager;->g:Ljs;

    .line 387
    .line 388
    goto :goto_7

    .line 389
    :cond_15
    iget-object v12, v9, Lcom/google/android/flexbox/FlexboxLayoutManager;->f:Ljs;

    .line 390
    .line 391
    :goto_7
    invoke-virtual {v9}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 392
    .line 393
    .line 394
    move-result v13

    .line 395
    if-nez v13, :cond_17

    .line 396
    .line 397
    iget-boolean v13, v9, Lcom/google/android/flexbox/FlexboxLayoutManager;->c:Z

    .line 398
    .line 399
    if-eqz v13, :cond_17

    .line 400
    .line 401
    iget-boolean v13, v6, Llde;->e:Z

    .line 402
    .line 403
    if-eqz v13, :cond_16

    .line 404
    .line 405
    invoke-virtual {v12, v5}, Ljs;->d(Landroid/view/View;)I

    .line 406
    .line 407
    .line 408
    move-result v13

    .line 409
    invoke-virtual {v12}, Ljs;->o()I

    .line 410
    .line 411
    .line 412
    move-result v12

    .line 413
    add-int/2addr v13, v12

    .line 414
    iput v13, v6, Llde;->c:I

    .line 415
    .line 416
    goto :goto_8

    .line 417
    :cond_16
    invoke-virtual {v12, v5}, Ljs;->a(Landroid/view/View;)I

    .line 418
    .line 419
    .line 420
    move-result v12

    .line 421
    iput v12, v6, Llde;->c:I

    .line 422
    .line 423
    goto :goto_8

    .line 424
    :cond_17
    iget-boolean v13, v6, Llde;->e:Z

    .line 425
    .line 426
    if-eqz v13, :cond_18

    .line 427
    .line 428
    invoke-virtual {v12, v5}, Ljs;->a(Landroid/view/View;)I

    .line 429
    .line 430
    .line 431
    move-result v13

    .line 432
    invoke-virtual {v12}, Ljs;->o()I

    .line 433
    .line 434
    .line 435
    move-result v12

    .line 436
    add-int/2addr v13, v12

    .line 437
    iput v13, v6, Llde;->c:I

    .line 438
    .line 439
    goto :goto_8

    .line 440
    :cond_18
    invoke-virtual {v12, v5}, Ljs;->d(Landroid/view/View;)I

    .line 441
    .line 442
    .line 443
    move-result v12

    .line 444
    iput v12, v6, Llde;->c:I

    .line 445
    .line 446
    :goto_8
    invoke-static {v5}, Lcom/google/android/flexbox/FlexboxLayoutManager;->bz(Landroid/view/View;)I

    .line 447
    .line 448
    .line 449
    move-result v5

    .line 450
    iput v5, v6, Llde;->a:I

    .line 451
    .line 452
    iput-boolean v4, v6, Llde;->g:Z

    .line 453
    .line 454
    iget-object v12, v9, Lcom/google/android/flexbox/FlexboxLayoutManager;->e:Lldd;

    .line 455
    .line 456
    if-ne v5, v11, :cond_19

    .line 457
    .line 458
    move v5, v4

    .line 459
    :cond_19
    iget-object v12, v12, Lldd;->a:[I

    .line 460
    .line 461
    aget v5, v12, v5

    .line 462
    .line 463
    if-ne v5, v11, :cond_1a

    .line 464
    .line 465
    move v5, v4

    .line 466
    :cond_1a
    iput v5, v6, Llde;->b:I

    .line 467
    .line 468
    iget-object v5, v9, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 469
    .line 470
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 471
    .line 472
    .line 473
    move-result v5

    .line 474
    iget v12, v6, Llde;->b:I

    .line 475
    .line 476
    if-le v5, v12, :cond_1b

    .line 477
    .line 478
    iget-object v5, v9, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 479
    .line 480
    invoke-interface {v5, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 481
    .line 482
    .line 483
    move-result-object v5

    .line 484
    check-cast v5, Lldc;

    .line 485
    .line 486
    iget v5, v5, Lldc;->k:I

    .line 487
    .line 488
    iput v5, v6, Llde;->a:I

    .line 489
    .line 490
    :cond_1b
    iget-boolean v5, v2, Lkr;->g:Z

    .line 491
    .line 492
    goto :goto_9

    .line 493
    :cond_1c
    invoke-virtual {v6}, Llde;->a()V

    .line 494
    .line 495
    .line 496
    iput v4, v6, Llde;->a:I

    .line 497
    .line 498
    iput v4, v6, Llde;->b:I

    .line 499
    .line 500
    :goto_9
    iput-boolean v7, v6, Llde;->f:Z

    .line 501
    .line 502
    :cond_1d
    invoke-virtual/range {p0 .. p1}, Lkd;->aT(Lkj;)V

    .line 503
    .line 504
    .line 505
    iget-boolean v5, v6, Llde;->e:Z

    .line 506
    .line 507
    if-eqz v5, :cond_1e

    .line 508
    .line 509
    invoke-direct {v0, v6, v4, v7}, Lcom/google/android/flexbox/FlexboxLayoutManager;->ax(Llde;ZZ)V

    .line 510
    .line 511
    .line 512
    goto :goto_a

    .line 513
    :cond_1e
    invoke-direct {v0, v6, v4, v7}, Lcom/google/android/flexbox/FlexboxLayoutManager;->aw(Llde;ZZ)V

    .line 514
    .line 515
    .line 516
    :goto_a
    iget v5, v0, Lkd;->E:I

    .line 517
    .line 518
    iget v9, v0, Lkd;->C:I

    .line 519
    .line 520
    invoke-static {v5, v9}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 521
    .line 522
    .line 523
    move-result v5

    .line 524
    invoke-virtual {v0}, Lkd;->aC()I

    .line 525
    .line 526
    .line 527
    move-result v9

    .line 528
    iget v12, v0, Lkd;->D:I

    .line 529
    .line 530
    invoke-static {v9, v12}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 531
    .line 532
    .line 533
    move-result v15

    .line 534
    iget v9, v0, Lkd;->E:I

    .line 535
    .line 536
    invoke-virtual {v0}, Lkd;->aC()I

    .line 537
    .line 538
    .line 539
    move-result v12

    .line 540
    invoke-virtual {v0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 541
    .line 542
    .line 543
    move-result v13

    .line 544
    if-eqz v13, :cond_21

    .line 545
    .line 546
    iget v13, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->s:I

    .line 547
    .line 548
    if-eq v13, v10, :cond_1f

    .line 549
    .line 550
    if-eq v13, v9, :cond_1f

    .line 551
    .line 552
    move v10, v7

    .line 553
    goto :goto_b

    .line 554
    :cond_1f
    move v10, v4

    .line 555
    :goto_b
    iget-object v13, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 556
    .line 557
    iget-boolean v14, v13, Lldg;->b:Z

    .line 558
    .line 559
    if-eqz v14, :cond_20

    .line 560
    .line 561
    iget-object v13, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->K:Landroid/content/Context;

    .line 562
    .line 563
    invoke-virtual {v13}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 564
    .line 565
    .line 566
    move-result-object v13

    .line 567
    invoke-virtual {v13}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 568
    .line 569
    .line 570
    move-result-object v13

    .line 571
    iget v13, v13, Landroid/util/DisplayMetrics;->heightPixels:I

    .line 572
    .line 573
    goto :goto_d

    .line 574
    :cond_20
    iget v13, v13, Lldg;->a:I

    .line 575
    .line 576
    goto :goto_d

    .line 577
    :cond_21
    iget v13, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->I:I

    .line 578
    .line 579
    if-eq v13, v10, :cond_22

    .line 580
    .line 581
    if-eq v13, v12, :cond_22

    .line 582
    .line 583
    move v10, v7

    .line 584
    goto :goto_c

    .line 585
    :cond_22
    move v10, v4

    .line 586
    :goto_c
    iget-object v13, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 587
    .line 588
    iget-boolean v14, v13, Lldg;->b:Z

    .line 589
    .line 590
    if-eqz v14, :cond_23

    .line 591
    .line 592
    iget-object v13, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->K:Landroid/content/Context;

    .line 593
    .line 594
    invoke-virtual {v13}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 595
    .line 596
    .line 597
    move-result-object v13

    .line 598
    invoke-virtual {v13}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 599
    .line 600
    .line 601
    move-result-object v13

    .line 602
    iget v13, v13, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 603
    .line 604
    goto :goto_d

    .line 605
    :cond_23
    iget v13, v13, Lldg;->a:I

    .line 606
    .line 607
    :goto_d
    iput v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->s:I

    .line 608
    .line 609
    iput v12, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->I:I

    .line 610
    .line 611
    iget v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->M:I

    .line 612
    .line 613
    if-ne v9, v11, :cond_26

    .line 614
    .line 615
    iget v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->q:I

    .line 616
    .line 617
    if-ne v9, v11, :cond_24

    .line 618
    .line 619
    if-nez v10, :cond_24

    .line 620
    .line 621
    move v9, v11

    .line 622
    goto :goto_f

    .line 623
    :cond_24
    iget-boolean v3, v6, Llde;->e:Z

    .line 624
    .line 625
    if-nez v3, :cond_2b

    .line 626
    .line 627
    iget-object v3, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 628
    .line 629
    invoke-interface {v3}, Ljava/util/List;->clear()V

    .line 630
    .line 631
    .line 632
    iget-object v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->N:Lquc;

    .line 633
    .line 634
    invoke-virtual {v9}, Lquc;->a()V

    .line 635
    .line 636
    .line 637
    invoke-virtual {v0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 638
    .line 639
    .line 640
    move-result v3

    .line 641
    move v11, v13

    .line 642
    if-eqz v3, :cond_25

    .line 643
    .line 644
    iget v13, v6, Llde;->a:I

    .line 645
    .line 646
    iget-object v14, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 647
    .line 648
    const/4 v12, 0x0

    .line 649
    move v10, v5

    .line 650
    invoke-virtual/range {v8 .. v14}, Lldd;->k(Lquc;IIIILjava/util/List;)V

    .line 651
    .line 652
    .line 653
    goto :goto_e

    .line 654
    :cond_25
    iget v13, v6, Llde;->a:I

    .line 655
    .line 656
    iget-object v14, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 657
    .line 658
    const/4 v12, 0x0

    .line 659
    move v10, v15

    .line 660
    invoke-virtual/range {v8 .. v14}, Lldd;->k(Lquc;IIIILjava/util/List;)V

    .line 661
    .line 662
    .line 663
    :goto_e
    iget-object v3, v9, Lquc;->b:Ljava/lang/Object;

    .line 664
    .line 665
    iput-object v3, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 666
    .line 667
    invoke-virtual {v8, v5, v15, v4}, Lldd;->b(III)V

    .line 668
    .line 669
    .line 670
    invoke-virtual {v8, v4}, Lldd;->h(I)V

    .line 671
    .line 672
    .line 673
    iget-object v3, v8, Lldd;->a:[I

    .line 674
    .line 675
    iget v5, v6, Llde;->a:I

    .line 676
    .line 677
    aget v3, v3, v5

    .line 678
    .line 679
    iput v3, v6, Llde;->b:I

    .line 680
    .line 681
    iget-object v5, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 682
    .line 683
    iput v3, v5, Lldg;->c:I

    .line 684
    .line 685
    goto/16 :goto_13

    .line 686
    .line 687
    :cond_26
    :goto_f
    if-eq v9, v11, :cond_27

    .line 688
    .line 689
    iget v10, v6, Llde;->a:I

    .line 690
    .line 691
    invoke-static {v9, v10}, Ljava/lang/Math;->min(II)I

    .line 692
    .line 693
    .line 694
    move-result v9

    .line 695
    goto :goto_10

    .line 696
    :cond_27
    iget v9, v6, Llde;->a:I

    .line 697
    .line 698
    :goto_10
    move v12, v9

    .line 699
    iget-object v9, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->N:Lquc;

    .line 700
    .line 701
    invoke-virtual {v9}, Lquc;->a()V

    .line 702
    .line 703
    .line 704
    invoke-virtual {v0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->s()Z

    .line 705
    .line 706
    .line 707
    move-result v10

    .line 708
    iget-object v11, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 709
    .line 710
    if-eqz v10, :cond_29

    .line 711
    .line 712
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 713
    .line 714
    .line 715
    move-result v10

    .line 716
    if-lez v10, :cond_28

    .line 717
    .line 718
    iget-object v3, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 719
    .line 720
    invoke-virtual {v8, v3, v12}, Lldd;->a(Ljava/util/List;I)V

    .line 721
    .line 722
    .line 723
    move v11, v13

    .line 724
    iget v13, v6, Llde;->a:I

    .line 725
    .line 726
    iget-object v14, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 727
    .line 728
    move v10, v5

    .line 729
    invoke-virtual/range {v8 .. v14}, Lldd;->k(Lquc;IIIILjava/util/List;)V

    .line 730
    .line 731
    .line 732
    move v10, v15

    .line 733
    goto :goto_11

    .line 734
    :cond_28
    move v10, v5

    .line 735
    move v5, v12

    .line 736
    move v11, v13

    .line 737
    invoke-virtual {v8, v3}, Lldd;->c(I)V

    .line 738
    .line 739
    .line 740
    const/4 v13, -0x1

    .line 741
    iget-object v14, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 742
    .line 743
    const/4 v12, 0x0

    .line 744
    invoke-virtual/range {v8 .. v14}, Lldd;->k(Lquc;IIIILjava/util/List;)V

    .line 745
    .line 746
    .line 747
    move/from16 v16, v15

    .line 748
    .line 749
    move v15, v5

    .line 750
    move v5, v10

    .line 751
    move/from16 v10, v16

    .line 752
    .line 753
    goto :goto_12

    .line 754
    :cond_29
    move v10, v5

    .line 755
    move v5, v12

    .line 756
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 757
    .line 758
    .line 759
    move-result v11

    .line 760
    if-lez v11, :cond_2a

    .line 761
    .line 762
    iget-object v3, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 763
    .line 764
    invoke-virtual {v8, v3, v5}, Lldd;->a(Ljava/util/List;I)V

    .line 765
    .line 766
    .line 767
    move v11, v13

    .line 768
    iget v13, v6, Llde;->a:I

    .line 769
    .line 770
    iget-object v14, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 771
    .line 772
    move v12, v5

    .line 773
    move v5, v10

    .line 774
    move v10, v15

    .line 775
    invoke-virtual/range {v8 .. v14}, Lldd;->k(Lquc;IIIILjava/util/List;)V

    .line 776
    .line 777
    .line 778
    :goto_11
    move v15, v12

    .line 779
    goto :goto_12

    .line 780
    :cond_2a
    move v11, v15

    .line 781
    move v15, v5

    .line 782
    move v5, v10

    .line 783
    move v10, v11

    .line 784
    move v11, v13

    .line 785
    invoke-virtual {v8, v3}, Lldd;->c(I)V

    .line 786
    .line 787
    .line 788
    const/4 v13, -0x1

    .line 789
    iget-object v14, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 790
    .line 791
    const/4 v12, 0x0

    .line 792
    invoke-virtual/range {v8 .. v14}, Lldd;->k(Lquc;IIIILjava/util/List;)V

    .line 793
    .line 794
    .line 795
    :goto_12
    iget-object v3, v9, Lquc;->b:Ljava/lang/Object;

    .line 796
    .line 797
    iput-object v3, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->d:Ljava/util/List;

    .line 798
    .line 799
    invoke-virtual {v8, v5, v10, v15}, Lldd;->b(III)V

    .line 800
    .line 801
    .line 802
    invoke-virtual {v8, v15}, Lldd;->h(I)V

    .line 803
    .line 804
    .line 805
    :cond_2b
    :goto_13
    iget-object v3, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 806
    .line 807
    invoke-direct {v0, v1, v2, v3}, Lcom/google/android/flexbox/FlexboxLayoutManager;->Q(Lkj;Lkr;Lldg;)I

    .line 808
    .line 809
    .line 810
    iget-boolean v3, v6, Llde;->e:Z

    .line 811
    .line 812
    iget-object v5, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 813
    .line 814
    if-eqz v3, :cond_2c

    .line 815
    .line 816
    iget v3, v5, Lldg;->e:I

    .line 817
    .line 818
    invoke-direct {v0, v6, v7, v4}, Lcom/google/android/flexbox/FlexboxLayoutManager;->aw(Llde;ZZ)V

    .line 819
    .line 820
    .line 821
    iget-object v5, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 822
    .line 823
    invoke-direct {v0, v1, v2, v5}, Lcom/google/android/flexbox/FlexboxLayoutManager;->Q(Lkj;Lkr;Lldg;)I

    .line 824
    .line 825
    .line 826
    iget-object v5, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 827
    .line 828
    iget v5, v5, Lldg;->e:I

    .line 829
    .line 830
    goto :goto_14

    .line 831
    :cond_2c
    iget v5, v5, Lldg;->e:I

    .line 832
    .line 833
    invoke-direct {v0, v6, v7, v4}, Lcom/google/android/flexbox/FlexboxLayoutManager;->ax(Llde;ZZ)V

    .line 834
    .line 835
    .line 836
    iget-object v3, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 837
    .line 838
    invoke-direct {v0, v1, v2, v3}, Lcom/google/android/flexbox/FlexboxLayoutManager;->Q(Lkj;Lkr;Lldg;)I

    .line 839
    .line 840
    .line 841
    iget-object v3, v0, Lcom/google/android/flexbox/FlexboxLayoutManager;->n:Lldg;

    .line 842
    .line 843
    iget v3, v3, Lldg;->e:I

    .line 844
    .line 845
    :goto_14
    invoke-virtual {v0}, Lkd;->aA()I

    .line 846
    .line 847
    .line 848
    move-result v8

    .line 849
    if-lez v8, :cond_2e

    .line 850
    .line 851
    iget-boolean v6, v6, Llde;->e:Z

    .line 852
    .line 853
    if-eqz v6, :cond_2d

    .line 854
    .line 855
    invoke-direct {v0, v5, v1, v2, v7}, Lcom/google/android/flexbox/FlexboxLayoutManager;->R(ILkj;Lkr;Z)I

    .line 856
    .line 857
    .line 858
    move-result v5

    .line 859
    add-int/2addr v3, v5

    .line 860
    invoke-direct {v0, v3, v1, v2, v4}, Lcom/google/android/flexbox/FlexboxLayoutManager;->S(ILkj;Lkr;Z)I

    .line 861
    .line 862
    .line 863
    goto :goto_15

    .line 864
    :cond_2d
    invoke-direct {v0, v3, v1, v2, v7}, Lcom/google/android/flexbox/FlexboxLayoutManager;->S(ILkj;Lkr;Z)I

    .line 865
    .line 866
    .line 867
    move-result v3

    .line 868
    add-int/2addr v5, v3

    .line 869
    invoke-direct {v0, v5, v1, v2, v4}, Lcom/google/android/flexbox/FlexboxLayoutManager;->R(ILkj;Lkr;Z)I

    .line 870
    .line 871
    .line 872
    :cond_2e
    :goto_15
    return-void
.end method

.method public final y(Lkr;)V
    .locals 1

    .line 1
    const/4 p1, 0x0

    .line 2
    iput-object p1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->p:Lldh;

    .line 3
    .line 4
    const/4 p1, -0x1

    .line 5
    iput p1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->q:I

    .line 6
    .line 7
    const/high16 v0, -0x80000000

    .line 8
    .line 9
    iput v0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->r:I

    .line 10
    .line 11
    iput p1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->M:I

    .line 12
    .line 13
    iget-object p1, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->o:Llde;

    .line 14
    .line 15
    invoke-virtual {p1}, Llde;->b()V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Lcom/google/android/flexbox/FlexboxLayoutManager;->J:Landroid/util/SparseArray;

    .line 19
    .line 20
    invoke-virtual {p0}, Landroid/util/SparseArray;->clear()V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public final z(II)I
    .locals 2

    .line 1
    iget v0, p0, Lkd;->E:I

    .line 2
    .line 3
    iget v1, p0, Lkd;->C:I

    .line 4
    .line 5
    invoke-virtual {p0}, Lkd;->an()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    invoke-static {v0, v1, p1, p2, p0}, Lcom/google/android/flexbox/FlexboxLayoutManager;->aB(IIIIZ)I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method
