.class public Landroid/support/v7/widget/GridLayoutManager;
.super Landroid/support/v7/widget/LinearLayoutManager;
.source "PG"


# static fields
.field private static final I:Ljava/util/Set;


# instance fields
.field private J:Z

.field private K:I

.field a:Z

.field public b:I

.field c:[I

.field d:[Landroid/view/View;

.field final e:Landroid/util/SparseIntArray;

.field final f:Landroid/util/SparseIntArray;

.field public g:Ljc;

.field final h:Landroid/graphics/Rect;

.field i:I

.field j:I


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Ljava/util/HashSet;

    .line 2
    .line 3
    const/16 v1, 0x11

    .line 4
    .line 5
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    const/4 v2, 0x4

    .line 10
    new-array v2, v2, [Ljava/lang/Integer;

    .line 11
    .line 12
    const/4 v3, 0x0

    .line 13
    aput-object v1, v2, v3

    .line 14
    .line 15
    const/16 v1, 0x42

    .line 16
    .line 17
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    const/4 v3, 0x1

    .line 22
    aput-object v1, v2, v3

    .line 23
    .line 24
    const/16 v1, 0x21

    .line 25
    .line 26
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    const/4 v3, 0x2

    .line 31
    aput-object v1, v2, v3

    .line 32
    .line 33
    const/16 v1, 0x82

    .line 34
    .line 35
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    const/4 v3, 0x3

    .line 40
    aput-object v1, v2, v3

    .line 41
    .line 42
    invoke-static {v2}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    invoke-direct {v0, v1}, Ljava/util/HashSet;-><init>(Ljava/util/Collection;)V

    .line 47
    .line 48
    .line 49
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableSet(Ljava/util/Set;)Ljava/util/Set;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    sput-object v0, Landroid/support/v7/widget/GridLayoutManager;->I:Ljava/util/Set;

    .line 54
    .line 55
    return-void
.end method

.method public constructor <init>(I)V
    .locals 2

    const/4 v0, 0x1

    .line 60
    invoke-direct {p0, v0}, Landroid/support/v7/widget/LinearLayoutManager;-><init>(I)V

    const/4 v0, 0x0

    iput-boolean v0, p0, Landroid/support/v7/widget/GridLayoutManager;->a:Z

    const/4 v0, -0x1

    iput v0, p0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    new-instance v1, Landroid/util/SparseIntArray;

    .line 61
    invoke-direct {v1}, Landroid/util/SparseIntArray;-><init>()V

    iput-object v1, p0, Landroid/support/v7/widget/GridLayoutManager;->e:Landroid/util/SparseIntArray;

    new-instance v1, Landroid/util/SparseIntArray;

    .line 62
    invoke-direct {v1}, Landroid/util/SparseIntArray;-><init>()V

    iput-object v1, p0, Landroid/support/v7/widget/GridLayoutManager;->f:Landroid/util/SparseIntArray;

    new-instance v1, Lja;

    .line 63
    invoke-direct {v1}, Ljc;-><init>()V

    iput-object v1, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    new-instance v1, Landroid/graphics/Rect;

    .line 64
    invoke-direct {v1}, Landroid/graphics/Rect;-><init>()V

    iput-object v1, p0, Landroid/support/v7/widget/GridLayoutManager;->h:Landroid/graphics/Rect;

    iput v0, p0, Landroid/support/v7/widget/GridLayoutManager;->K:I

    iput v0, p0, Landroid/support/v7/widget/GridLayoutManager;->i:I

    iput v0, p0, Landroid/support/v7/widget/GridLayoutManager;->j:I

    .line 65
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->A(I)V

    return-void
.end method

.method public constructor <init>(I[B)V
    .locals 1

    const/4 p2, 0x1

    .line 54
    invoke-direct {p0, p2}, Landroid/support/v7/widget/LinearLayoutManager;-><init>(I)V

    const/4 p2, 0x0

    iput-boolean p2, p0, Landroid/support/v7/widget/GridLayoutManager;->a:Z

    const/4 p2, -0x1

    iput p2, p0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    new-instance v0, Landroid/util/SparseIntArray;

    .line 55
    invoke-direct {v0}, Landroid/util/SparseIntArray;-><init>()V

    iput-object v0, p0, Landroid/support/v7/widget/GridLayoutManager;->e:Landroid/util/SparseIntArray;

    new-instance v0, Landroid/util/SparseIntArray;

    .line 56
    invoke-direct {v0}, Landroid/util/SparseIntArray;-><init>()V

    iput-object v0, p0, Landroid/support/v7/widget/GridLayoutManager;->f:Landroid/util/SparseIntArray;

    new-instance v0, Lja;

    .line 57
    invoke-direct {v0}, Ljc;-><init>()V

    iput-object v0, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    new-instance v0, Landroid/graphics/Rect;

    .line 58
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    iput-object v0, p0, Landroid/support/v7/widget/GridLayoutManager;->h:Landroid/graphics/Rect;

    iput p2, p0, Landroid/support/v7/widget/GridLayoutManager;->K:I

    iput p2, p0, Landroid/support/v7/widget/GridLayoutManager;->i:I

    iput p2, p0, Landroid/support/v7/widget/GridLayoutManager;->j:I

    .line 59
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->A(I)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;II)V
    .locals 2

    .line 1
    invoke-direct {p0, p1, p2, p3, p4}, Landroid/support/v7/widget/LinearLayoutManager;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;II)V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Landroid/support/v7/widget/GridLayoutManager;->a:Z

    .line 6
    .line 7
    const/4 v0, -0x1

    .line 8
    iput v0, p0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 9
    .line 10
    new-instance v1, Landroid/util/SparseIntArray;

    .line 11
    .line 12
    invoke-direct {v1}, Landroid/util/SparseIntArray;-><init>()V

    .line 13
    .line 14
    .line 15
    iput-object v1, p0, Landroid/support/v7/widget/GridLayoutManager;->e:Landroid/util/SparseIntArray;

    .line 16
    .line 17
    new-instance v1, Landroid/util/SparseIntArray;

    .line 18
    .line 19
    invoke-direct {v1}, Landroid/util/SparseIntArray;-><init>()V

    .line 20
    .line 21
    .line 22
    iput-object v1, p0, Landroid/support/v7/widget/GridLayoutManager;->f:Landroid/util/SparseIntArray;

    .line 23
    .line 24
    new-instance v1, Lja;

    .line 25
    .line 26
    invoke-direct {v1}, Ljc;-><init>()V

    .line 27
    .line 28
    .line 29
    iput-object v1, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 30
    .line 31
    new-instance v1, Landroid/graphics/Rect;

    .line 32
    .line 33
    invoke-direct {v1}, Landroid/graphics/Rect;-><init>()V

    .line 34
    .line 35
    .line 36
    iput-object v1, p0, Landroid/support/v7/widget/GridLayoutManager;->h:Landroid/graphics/Rect;

    .line 37
    .line 38
    iput v0, p0, Landroid/support/v7/widget/GridLayoutManager;->K:I

    .line 39
    .line 40
    iput v0, p0, Landroid/support/v7/widget/GridLayoutManager;->i:I

    .line 41
    .line 42
    iput v0, p0, Landroid/support/v7/widget/GridLayoutManager;->j:I

    .line 43
    .line 44
    invoke-static {p1, p2, p3, p4}, Landroid/support/v7/widget/GridLayoutManager;->aN(Landroid/content/Context;Landroid/util/AttributeSet;II)Lkc;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    iget p1, p1, Lkc;->b:I

    .line 49
    .line 50
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->A(I)V

    .line 51
    .line 52
    .line 53
    return-void
.end method

.method private final bO(Lkr;)I
    .locals 8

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
    if-eqz v0, :cond_1

    .line 13
    .line 14
    invoke-virtual {p0}, Landroid/support/v7/widget/LinearLayoutManager;->ad()V

    .line 15
    .line 16
    .line 17
    iget-boolean v0, p0, Landroid/support/v7/widget/LinearLayoutManager;->n:Z

    .line 18
    .line 19
    xor-int/lit8 v2, v0, 0x1

    .line 20
    .line 21
    invoke-virtual {p0, v2}, Landroid/support/v7/widget/LinearLayoutManager;->ax(Z)Landroid/view/View;

    .line 22
    .line 23
    .line 24
    move-result-object v3

    .line 25
    invoke-virtual {p0, v2}, Landroid/support/v7/widget/LinearLayoutManager;->aw(Z)Landroid/view/View;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    if-eqz v3, :cond_1

    .line 30
    .line 31
    if-eqz v2, :cond_1

    .line 32
    .line 33
    iget-object v4, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 34
    .line 35
    invoke-static {v3}, Landroid/support/v7/widget/GridLayoutManager;->bz(Landroid/view/View;)I

    .line 36
    .line 37
    .line 38
    move-result v5

    .line 39
    iget v6, p0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 40
    .line 41
    invoke-virtual {v4, v5, v6}, Ljc;->c(II)I

    .line 42
    .line 43
    .line 44
    move-result v4

    .line 45
    iget-object v5, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 46
    .line 47
    invoke-static {v2}, Landroid/support/v7/widget/GridLayoutManager;->bz(Landroid/view/View;)I

    .line 48
    .line 49
    .line 50
    move-result v6

    .line 51
    iget v7, p0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 52
    .line 53
    invoke-virtual {v5, v6, v7}, Ljc;->c(II)I

    .line 54
    .line 55
    .line 56
    move-result v5

    .line 57
    invoke-static {v4, v5}, Ljava/lang/Math;->min(II)I

    .line 58
    .line 59
    .line 60
    move-result v6

    .line 61
    invoke-static {v4, v5}, Ljava/lang/Math;->max(II)I

    .line 62
    .line 63
    .line 64
    move-result v4

    .line 65
    iget-object v5, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 66
    .line 67
    invoke-virtual {p1}, Lkr;->a()I

    .line 68
    .line 69
    .line 70
    move-result p1

    .line 71
    add-int/lit8 p1, p1, -0x1

    .line 72
    .line 73
    iget v7, p0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 74
    .line 75
    invoke-virtual {v5, p1, v7}, Ljc;->c(II)I

    .line 76
    .line 77
    .line 78
    move-result p1

    .line 79
    add-int/lit8 p1, p1, 0x1

    .line 80
    .line 81
    iget-boolean v5, p0, Landroid/support/v7/widget/GridLayoutManager;->m:Z

    .line 82
    .line 83
    if-eqz v5, :cond_0

    .line 84
    .line 85
    sub-int/2addr p1, v4

    .line 86
    add-int/lit8 p1, p1, -0x1

    .line 87
    .line 88
    invoke-static {v1, p1}, Ljava/lang/Math;->max(II)I

    .line 89
    .line 90
    .line 91
    move-result p1

    .line 92
    goto :goto_0

    .line 93
    :cond_0
    invoke-static {v1, v6}, Ljava/lang/Math;->max(II)I

    .line 94
    .line 95
    .line 96
    move-result p1

    .line 97
    :goto_0
    move v1, p1

    .line 98
    if-eqz v0, :cond_1

    .line 99
    .line 100
    iget-object p1, p0, Landroid/support/v7/widget/GridLayoutManager;->l:Ljs;

    .line 101
    .line 102
    invoke-virtual {p1, v2}, Ljs;->a(Landroid/view/View;)I

    .line 103
    .line 104
    .line 105
    move-result p1

    .line 106
    iget-object v0, p0, Landroid/support/v7/widget/GridLayoutManager;->l:Ljs;

    .line 107
    .line 108
    invoke-virtual {v0, v3}, Ljs;->d(Landroid/view/View;)I

    .line 109
    .line 110
    .line 111
    move-result v0

    .line 112
    sub-int/2addr p1, v0

    .line 113
    invoke-static {p1}, Ljava/lang/Math;->abs(I)I

    .line 114
    .line 115
    .line 116
    move-result p1

    .line 117
    iget-object v0, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 118
    .line 119
    invoke-static {v3}, Landroid/support/v7/widget/GridLayoutManager;->bz(Landroid/view/View;)I

    .line 120
    .line 121
    .line 122
    move-result v4

    .line 123
    iget v5, p0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 124
    .line 125
    invoke-virtual {v0, v4, v5}, Ljc;->c(II)I

    .line 126
    .line 127
    .line 128
    move-result v0

    .line 129
    iget-object v4, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 130
    .line 131
    invoke-static {v2}, Landroid/support/v7/widget/GridLayoutManager;->bz(Landroid/view/View;)I

    .line 132
    .line 133
    .line 134
    move-result v2

    .line 135
    iget v5, p0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 136
    .line 137
    invoke-virtual {v4, v2, v5}, Ljc;->c(II)I

    .line 138
    .line 139
    .line 140
    move-result v2

    .line 141
    sub-int/2addr v2, v0

    .line 142
    add-int/lit8 v2, v2, 0x1

    .line 143
    .line 144
    int-to-float p1, p1

    .line 145
    int-to-float v0, v1

    .line 146
    iget-object v1, p0, Landroid/support/v7/widget/GridLayoutManager;->l:Ljs;

    .line 147
    .line 148
    invoke-virtual {v1}, Ljs;->j()I

    .line 149
    .line 150
    .line 151
    move-result v1

    .line 152
    iget-object p0, p0, Landroid/support/v7/widget/GridLayoutManager;->l:Ljs;

    .line 153
    .line 154
    invoke-virtual {p0, v3}, Ljs;->d(Landroid/view/View;)I

    .line 155
    .line 156
    .line 157
    move-result p0

    .line 158
    sub-int/2addr v1, p0

    .line 159
    int-to-float p0, v2

    .line 160
    div-float/2addr p1, p0

    .line 161
    mul-float/2addr v0, p1

    .line 162
    int-to-float p0, v1

    .line 163
    add-float/2addr v0, p0

    .line 164
    invoke-static {v0}, Ljava/lang/Math;->round(F)I

    .line 165
    .line 166
    .line 167
    move-result v1

    .line 168
    :cond_1
    return v1
.end method

.method private final bP(Lkr;)I
    .locals 5

    .line 1
    invoke-virtual {p0}, Lkd;->aA()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    invoke-virtual {p1}, Lkr;->a()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    invoke-virtual {p0}, Landroid/support/v7/widget/LinearLayoutManager;->ad()V

    .line 14
    .line 15
    .line 16
    iget-boolean v0, p0, Landroid/support/v7/widget/LinearLayoutManager;->n:Z

    .line 17
    .line 18
    xor-int/lit8 v1, v0, 0x1

    .line 19
    .line 20
    invoke-virtual {p0, v1}, Landroid/support/v7/widget/LinearLayoutManager;->ax(Z)Landroid/view/View;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    invoke-virtual {p0, v1}, Landroid/support/v7/widget/LinearLayoutManager;->aw(Z)Landroid/view/View;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    if-eqz v2, :cond_1

    .line 29
    .line 30
    if-eqz v1, :cond_1

    .line 31
    .line 32
    if-nez v0, :cond_0

    .line 33
    .line 34
    iget-object v0, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 35
    .line 36
    invoke-virtual {p1}, Lkr;->a()I

    .line 37
    .line 38
    .line 39
    move-result p1

    .line 40
    add-int/lit8 p1, p1, -0x1

    .line 41
    .line 42
    iget p0, p0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 43
    .line 44
    invoke-virtual {v0, p1, p0}, Ljc;->c(II)I

    .line 45
    .line 46
    .line 47
    move-result p0

    .line 48
    add-int/lit8 p0, p0, 0x1

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_0
    iget-object v0, p0, Landroid/support/v7/widget/GridLayoutManager;->l:Ljs;

    .line 52
    .line 53
    invoke-virtual {v0, v1}, Ljs;->a(Landroid/view/View;)I

    .line 54
    .line 55
    .line 56
    move-result v0

    .line 57
    iget-object v3, p0, Landroid/support/v7/widget/GridLayoutManager;->l:Ljs;

    .line 58
    .line 59
    invoke-virtual {v3, v2}, Ljs;->d(Landroid/view/View;)I

    .line 60
    .line 61
    .line 62
    move-result v3

    .line 63
    sub-int/2addr v0, v3

    .line 64
    iget-object v3, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 65
    .line 66
    invoke-static {v2}, Landroid/support/v7/widget/GridLayoutManager;->bz(Landroid/view/View;)I

    .line 67
    .line 68
    .line 69
    move-result v2

    .line 70
    iget v4, p0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 71
    .line 72
    invoke-virtual {v3, v2, v4}, Ljc;->c(II)I

    .line 73
    .line 74
    .line 75
    move-result v2

    .line 76
    iget-object v3, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 77
    .line 78
    invoke-static {v1}, Landroid/support/v7/widget/GridLayoutManager;->bz(Landroid/view/View;)I

    .line 79
    .line 80
    .line 81
    move-result v1

    .line 82
    iget v4, p0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 83
    .line 84
    invoke-virtual {v3, v1, v4}, Ljc;->c(II)I

    .line 85
    .line 86
    .line 87
    move-result v1

    .line 88
    iget-object v3, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 89
    .line 90
    invoke-virtual {p1}, Lkr;->a()I

    .line 91
    .line 92
    .line 93
    move-result p1

    .line 94
    add-int/lit8 p1, p1, -0x1

    .line 95
    .line 96
    iget p0, p0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 97
    .line 98
    invoke-virtual {v3, p1, p0}, Ljc;->c(II)I

    .line 99
    .line 100
    .line 101
    move-result p0

    .line 102
    add-int/lit8 p0, p0, 0x1

    .line 103
    .line 104
    sub-int/2addr v1, v2

    .line 105
    add-int/lit8 v1, v1, 0x1

    .line 106
    .line 107
    int-to-float p1, v0

    .line 108
    int-to-float v0, v1

    .line 109
    div-float/2addr p1, v0

    .line 110
    int-to-float p0, p0

    .line 111
    mul-float/2addr p1, p0

    .line 112
    float-to-int p0, p1

    .line 113
    goto :goto_0

    .line 114
    :cond_1
    const/4 p0, 0x0

    .line 115
    :goto_0
    return p0
.end method

.method private final bQ(I)I
    .locals 2

    .line 1
    iget v0, p0, Landroid/support/v7/widget/GridLayoutManager;->k:I

    .line 2
    .line 3
    iget-object v1, p0, Landroid/support/v7/widget/GridLayoutManager;->u:Landroid/support/v7/widget/RecyclerView;

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object v0, v1, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 8
    .line 9
    iget-object v1, v1, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 10
    .line 11
    invoke-direct {p0, v0, v1, p1}, Landroid/support/v7/widget/GridLayoutManager;->bS(Lkj;Lkr;I)I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    iget-object v0, v1, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 17
    .line 18
    iget-object v1, v1, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 19
    .line 20
    invoke-direct {p0, v0, v1, p1}, Landroid/support/v7/widget/GridLayoutManager;->bT(Lkj;Lkr;I)I

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    :goto_0
    return p0
.end method

.method private final bR(I)I
    .locals 3

    .line 1
    iget v0, p0, Landroid/support/v7/widget/GridLayoutManager;->k:I

    .line 2
    .line 3
    iget-object v1, p0, Landroid/support/v7/widget/GridLayoutManager;->u:Landroid/support/v7/widget/RecyclerView;

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    if-ne v0, v2, :cond_0

    .line 7
    .line 8
    iget-object v0, v1, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 9
    .line 10
    iget-object v1, v1, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 11
    .line 12
    invoke-direct {p0, v0, v1, p1}, Landroid/support/v7/widget/GridLayoutManager;->bS(Lkj;Lkr;I)I

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    iget-object v0, v1, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 18
    .line 19
    iget-object v1, v1, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 20
    .line 21
    invoke-direct {p0, v0, v1, p1}, Landroid/support/v7/widget/GridLayoutManager;->bT(Lkj;Lkr;I)I

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    :goto_0
    return p0
.end method

.method private final bS(Lkj;Lkr;I)I
    .locals 0

    .line 1
    iget-boolean p2, p2, Lkr;->g:Z

    .line 2
    .line 3
    if-nez p2, :cond_0

    .line 4
    .line 5
    iget-object p1, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 6
    .line 7
    iget p0, p0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 8
    .line 9
    invoke-virtual {p1, p3, p0}, Ljc;->c(II)I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    invoke-virtual {p1, p3}, Lkj;->a(I)I

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    const/4 p2, -0x1

    .line 19
    if-ne p1, p2, :cond_1

    .line 20
    .line 21
    const-string p0, "Cannot find span size for pre layout position. "

    .line 22
    .line 23
    invoke-static {p3, p0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    const-string p1, "GridLayoutManager"

    .line 28
    .line 29
    invoke-static {p1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 30
    .line 31
    .line 32
    const/4 p0, 0x0

    .line 33
    goto :goto_0

    .line 34
    :cond_1
    iget-object p2, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 35
    .line 36
    iget p0, p0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 37
    .line 38
    invoke-virtual {p2, p1, p0}, Ljc;->c(II)I

    .line 39
    .line 40
    .line 41
    move-result p0

    .line 42
    :goto_0
    return p0
.end method

.method private final bT(Lkj;Lkr;I)I
    .locals 1

    .line 1
    iget-boolean p2, p2, Lkr;->g:Z

    .line 2
    .line 3
    if-nez p2, :cond_0

    .line 4
    .line 5
    iget-object p1, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 6
    .line 7
    iget p0, p0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 8
    .line 9
    invoke-virtual {p1, p3, p0}, Ljc;->a(II)I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iget-object p2, p0, Landroid/support/v7/widget/GridLayoutManager;->f:Landroid/util/SparseIntArray;

    .line 15
    .line 16
    const/4 v0, -0x1

    .line 17
    invoke-virtual {p2, p3, v0}, Landroid/util/SparseIntArray;->get(II)I

    .line 18
    .line 19
    .line 20
    move-result p2

    .line 21
    if-eq p2, v0, :cond_1

    .line 22
    .line 23
    move p0, p2

    .line 24
    goto :goto_0

    .line 25
    :cond_1
    invoke-virtual {p1, p3}, Lkj;->a(I)I

    .line 26
    .line 27
    .line 28
    move-result p1

    .line 29
    if-ne p1, v0, :cond_2

    .line 30
    .line 31
    const-string p0, "Cannot find span size for pre layout position. It is not cached, not in the adapter. Pos:"

    .line 32
    .line 33
    invoke-static {p3, p0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    const-string p1, "GridLayoutManager"

    .line 38
    .line 39
    invoke-static {p1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 40
    .line 41
    .line 42
    const/4 p0, 0x0

    .line 43
    goto :goto_0

    .line 44
    :cond_2
    iget-object p2, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 45
    .line 46
    iget p0, p0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 47
    .line 48
    invoke-virtual {p2, p1, p0}, Ljc;->a(II)I

    .line 49
    .line 50
    .line 51
    move-result p0

    .line 52
    :goto_0
    return p0
.end method

.method private final bU(Lkj;Lkr;I)I
    .locals 1

    .line 1
    iget-boolean p2, p2, Lkr;->g:Z

    .line 2
    .line 3
    if-nez p2, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 6
    .line 7
    invoke-virtual {p0, p3}, Ljc;->b(I)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iget-object p2, p0, Landroid/support/v7/widget/GridLayoutManager;->e:Landroid/util/SparseIntArray;

    .line 13
    .line 14
    const/4 v0, -0x1

    .line 15
    invoke-virtual {p2, p3, v0}, Landroid/util/SparseIntArray;->get(II)I

    .line 16
    .line 17
    .line 18
    move-result p2

    .line 19
    if-eq p2, v0, :cond_1

    .line 20
    .line 21
    move p0, p2

    .line 22
    goto :goto_0

    .line 23
    :cond_1
    invoke-virtual {p1, p3}, Lkj;->a(I)I

    .line 24
    .line 25
    .line 26
    move-result p1

    .line 27
    if-ne p1, v0, :cond_2

    .line 28
    .line 29
    const-string p0, "Cannot find span size for pre layout position. It is not cached, not in the adapter. Pos:"

    .line 30
    .line 31
    invoke-static {p3, p0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    const-string p1, "GridLayoutManager"

    .line 36
    .line 37
    invoke-static {p1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 38
    .line 39
    .line 40
    const/4 p0, 0x1

    .line 41
    goto :goto_0

    .line 42
    :cond_2
    iget-object p0, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 43
    .line 44
    invoke-virtual {p0, p1}, Ljc;->b(I)I

    .line 45
    .line 46
    .line 47
    move-result p0

    .line 48
    :goto_0
    return p0
.end method

.method private final bV(Landroid/view/View;ILkj;Lkr;)Landroid/view/View;
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move/from16 v2, p2

    .line 6
    .line 7
    move-object/from16 v3, p3

    .line 8
    .line 9
    move-object/from16 v4, p4

    .line 10
    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    invoke-virtual {v1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 14
    .line 15
    .line 16
    move-result-object v6

    .line 17
    check-cast v6, Ljb;

    .line 18
    .line 19
    iget v7, v6, Ljb;->a:I

    .line 20
    .line 21
    iget v6, v6, Ljb;->b:I

    .line 22
    .line 23
    add-int/2addr v6, v7

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    const/4 v6, 0x0

    .line 26
    const/4 v7, 0x0

    .line 27
    :goto_0
    invoke-super {v0, v2, v3, v4}, Landroid/support/v7/widget/LinearLayoutManager;->aa(ILkj;Lkr;)Landroid/view/View;

    .line 28
    .line 29
    .line 30
    move-result-object v8

    .line 31
    if-nez v8, :cond_1

    .line 32
    .line 33
    const/4 v9, 0x0

    .line 34
    return-object v9

    .line 35
    :cond_1
    invoke-virtual {v0, v2}, Landroid/support/v7/widget/LinearLayoutManager;->M(I)I

    .line 36
    .line 37
    .line 38
    move-result v2

    .line 39
    const/4 v8, 0x1

    .line 40
    if-eq v2, v8, :cond_2

    .line 41
    .line 42
    const/4 v2, 0x0

    .line 43
    goto :goto_1

    .line 44
    :cond_2
    move v2, v8

    .line 45
    :goto_1
    iget-boolean v10, v0, Landroid/support/v7/widget/GridLayoutManager;->m:Z

    .line 46
    .line 47
    const/4 v11, -0x1

    .line 48
    if-eq v2, v10, :cond_3

    .line 49
    .line 50
    invoke-virtual {v0}, Lkd;->aA()I

    .line 51
    .line 52
    .line 53
    move-result v2

    .line 54
    add-int/2addr v2, v11

    .line 55
    move v10, v11

    .line 56
    move v12, v10

    .line 57
    goto :goto_2

    .line 58
    :cond_3
    invoke-virtual {v0}, Lkd;->aA()I

    .line 59
    .line 60
    .line 61
    move-result v2

    .line 62
    move v10, v2

    .line 63
    move v12, v8

    .line 64
    const/4 v2, 0x0

    .line 65
    :goto_2
    iget v13, v0, Landroid/support/v7/widget/GridLayoutManager;->k:I

    .line 66
    .line 67
    if-ne v13, v8, :cond_4

    .line 68
    .line 69
    invoke-virtual {v0}, Landroid/support/v7/widget/LinearLayoutManager;->aq()Z

    .line 70
    .line 71
    .line 72
    move-result v13

    .line 73
    if-eqz v13, :cond_4

    .line 74
    .line 75
    move v13, v8

    .line 76
    goto :goto_3

    .line 77
    :cond_4
    const/4 v13, 0x0

    .line 78
    :goto_3
    invoke-direct {v0, v3, v4, v2}, Landroid/support/v7/widget/GridLayoutManager;->bS(Lkj;Lkr;I)I

    .line 79
    .line 80
    .line 81
    move-result v14

    .line 82
    move v15, v11

    .line 83
    const/4 v5, 0x0

    .line 84
    const/4 v8, 0x0

    .line 85
    const/16 v16, 0x0

    .line 86
    .line 87
    const/16 v17, 0x0

    .line 88
    .line 89
    :goto_4
    if-eq v2, v10, :cond_13

    .line 90
    .line 91
    invoke-direct {v0, v3, v4, v2}, Landroid/support/v7/widget/GridLayoutManager;->bS(Lkj;Lkr;I)I

    .line 92
    .line 93
    .line 94
    move-result v9

    .line 95
    invoke-virtual {v0, v2}, Lkd;->aP(I)Landroid/view/View;

    .line 96
    .line 97
    .line 98
    move-result-object v3

    .line 99
    if-eq v3, v1, :cond_13

    .line 100
    .line 101
    invoke-virtual {v3}, Landroid/view/View;->hasFocusable()Z

    .line 102
    .line 103
    .line 104
    move-result v18

    .line 105
    if-eqz v18, :cond_5

    .line 106
    .line 107
    if-eq v9, v14, :cond_5

    .line 108
    .line 109
    if-nez v16, :cond_13

    .line 110
    .line 111
    move/from16 v18, v2

    .line 112
    .line 113
    const/16 v16, 0x0

    .line 114
    .line 115
    goto/16 :goto_a

    .line 116
    .line 117
    :cond_5
    invoke-virtual {v3}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 118
    .line 119
    .line 120
    move-result-object v9

    .line 121
    check-cast v9, Ljb;

    .line 122
    .line 123
    iget v1, v9, Ljb;->a:I

    .line 124
    .line 125
    move/from16 v18, v2

    .line 126
    .line 127
    iget v2, v9, Ljb;->b:I

    .line 128
    .line 129
    add-int/2addr v2, v1

    .line 130
    if-eqz p1, :cond_6

    .line 131
    .line 132
    invoke-virtual {v3}, Landroid/view/View;->hasFocusable()Z

    .line 133
    .line 134
    .line 135
    move-result v19

    .line 136
    if-eqz v19, :cond_6

    .line 137
    .line 138
    if-ne v1, v7, :cond_6

    .line 139
    .line 140
    if-ne v2, v6, :cond_6

    .line 141
    .line 142
    move-object v9, v3

    .line 143
    return-object v9

    .line 144
    :cond_6
    invoke-virtual {v3}, Landroid/view/View;->hasFocusable()Z

    .line 145
    .line 146
    .line 147
    move-result v19

    .line 148
    if-eqz v19, :cond_7

    .line 149
    .line 150
    if-nez v16, :cond_7

    .line 151
    .line 152
    const/16 v16, 0x0

    .line 153
    .line 154
    goto :goto_9

    .line 155
    :cond_7
    invoke-virtual {v3}, Landroid/view/View;->hasFocusable()Z

    .line 156
    .line 157
    .line 158
    move-result v19

    .line 159
    if-nez v19, :cond_8

    .line 160
    .line 161
    if-eqz v17, :cond_10

    .line 162
    .line 163
    :cond_8
    if-eqz p1, :cond_c

    .line 164
    .line 165
    invoke-static {v1, v7}, Ljava/lang/Math;->max(II)I

    .line 166
    .line 167
    .line 168
    move-result v19

    .line 169
    invoke-static {v2, v6}, Ljava/lang/Math;->min(II)I

    .line 170
    .line 171
    .line 172
    move-result v20

    .line 173
    sub-int v4, v20, v19

    .line 174
    .line 175
    invoke-virtual {v3}, Landroid/view/View;->hasFocusable()Z

    .line 176
    .line 177
    .line 178
    move-result v19

    .line 179
    if-eqz v19, :cond_a

    .line 180
    .line 181
    if-gt v4, v5, :cond_10

    .line 182
    .line 183
    if-ne v4, v5, :cond_12

    .line 184
    .line 185
    if-gt v1, v11, :cond_9

    .line 186
    .line 187
    const/4 v4, 0x0

    .line 188
    goto :goto_5

    .line 189
    :cond_9
    const/4 v4, 0x1

    .line 190
    :goto_5
    if-ne v13, v4, :cond_12

    .line 191
    .line 192
    goto :goto_9

    .line 193
    :cond_a
    if-nez v16, :cond_12

    .line 194
    .line 195
    invoke-virtual {v0, v3}, Lkd;->bD(Landroid/view/View;)Z

    .line 196
    .line 197
    .line 198
    move-result v19

    .line 199
    if-eqz v19, :cond_12

    .line 200
    .line 201
    if-gt v4, v8, :cond_10

    .line 202
    .line 203
    if-ne v4, v8, :cond_12

    .line 204
    .line 205
    if-gt v1, v15, :cond_b

    .line 206
    .line 207
    const/4 v4, 0x0

    .line 208
    goto :goto_6

    .line 209
    :cond_b
    const/4 v4, 0x1

    .line 210
    :goto_6
    if-ne v13, v4, :cond_12

    .line 211
    .line 212
    goto :goto_9

    .line 213
    :cond_c
    invoke-virtual {v3}, Landroid/view/View;->hasFocusable()Z

    .line 214
    .line 215
    .line 216
    move-result v4

    .line 217
    if-eqz v4, :cond_e

    .line 218
    .line 219
    if-gt v1, v11, :cond_d

    .line 220
    .line 221
    const/4 v4, 0x0

    .line 222
    goto :goto_7

    .line 223
    :cond_d
    const/4 v4, 0x1

    .line 224
    :goto_7
    if-ne v13, v4, :cond_12

    .line 225
    .line 226
    goto :goto_9

    .line 227
    :cond_e
    if-nez v16, :cond_12

    .line 228
    .line 229
    invoke-virtual {v0, v3}, Lkd;->bD(Landroid/view/View;)Z

    .line 230
    .line 231
    .line 232
    move-result v4

    .line 233
    if-eqz v4, :cond_12

    .line 234
    .line 235
    if-gt v1, v15, :cond_f

    .line 236
    .line 237
    const/4 v4, 0x0

    .line 238
    goto :goto_8

    .line 239
    :cond_f
    const/4 v4, 0x1

    .line 240
    :goto_8
    if-ne v13, v4, :cond_12

    .line 241
    .line 242
    :cond_10
    :goto_9
    invoke-virtual {v3}, Landroid/view/View;->hasFocusable()Z

    .line 243
    .line 244
    .line 245
    move-result v4

    .line 246
    if-eqz v4, :cond_11

    .line 247
    .line 248
    iget v4, v9, Ljb;->a:I

    .line 249
    .line 250
    invoke-static {v2, v6}, Ljava/lang/Math;->min(II)I

    .line 251
    .line 252
    .line 253
    move-result v2

    .line 254
    invoke-static {v1, v7}, Ljava/lang/Math;->max(II)I

    .line 255
    .line 256
    .line 257
    move-result v1

    .line 258
    sub-int v5, v2, v1

    .line 259
    .line 260
    move-object/from16 v16, v3

    .line 261
    .line 262
    move v11, v4

    .line 263
    goto :goto_a

    .line 264
    :cond_11
    iget v4, v9, Ljb;->a:I

    .line 265
    .line 266
    invoke-static {v2, v6}, Ljava/lang/Math;->min(II)I

    .line 267
    .line 268
    .line 269
    move-result v2

    .line 270
    invoke-static {v1, v7}, Ljava/lang/Math;->max(II)I

    .line 271
    .line 272
    .line 273
    move-result v1

    .line 274
    sub-int v8, v2, v1

    .line 275
    .line 276
    move-object/from16 v17, v3

    .line 277
    .line 278
    move v15, v4

    .line 279
    :cond_12
    :goto_a
    add-int v2, v18, v12

    .line 280
    .line 281
    move-object/from16 v1, p1

    .line 282
    .line 283
    move-object/from16 v3, p3

    .line 284
    .line 285
    move-object/from16 v4, p4

    .line 286
    .line 287
    goto/16 :goto_4

    .line 288
    .line 289
    :cond_13
    if-eqz v16, :cond_14

    .line 290
    .line 291
    move-object/from16 v9, v16

    .line 292
    .line 293
    goto :goto_b

    .line 294
    :cond_14
    move-object/from16 v9, v17

    .line 295
    .line 296
    :goto_b
    return-object v9
.end method

.method private final bW(I)Ljava/util/Set;
    .locals 1

    .line 1
    invoke-direct {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bQ(I)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-direct {p0, v0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bY(II)Ljava/util/Set;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method private final bX(I)Ljava/util/Set;
    .locals 1

    .line 1
    invoke-direct {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bR(I)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-direct {p0, v0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bY(II)Ljava/util/Set;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method private final bY(II)Ljava/util/Set;
    .locals 3

    .line 1
    new-instance v0, Ljava/util/HashSet;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Landroid/support/v7/widget/GridLayoutManager;->u:Landroid/support/v7/widget/RecyclerView;

    .line 7
    .line 8
    iget-object v2, v1, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 9
    .line 10
    iget-object v1, v1, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 11
    .line 12
    invoke-direct {p0, v2, v1, p2}, Landroid/support/v7/widget/GridLayoutManager;->bU(Lkj;Lkr;I)I

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    move p2, p1

    .line 17
    :goto_0
    add-int v1, p1, p0

    .line 18
    .line 19
    if-ge p2, v1, :cond_0

    .line 20
    .line 21
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-interface {v0, v1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    add-int/lit8 p2, p2, 0x1

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    return-object v0
.end method

.method private final bZ(I)V
    .locals 7

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/GridLayoutManager;->c:[I

    .line 2
    .line 3
    iget v1, p0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 4
    .line 5
    add-int/lit8 v2, v1, 0x1

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    array-length v3, v0

    .line 10
    if-ne v3, v2, :cond_0

    .line 11
    .line 12
    add-int/lit8 v3, v3, -0x1

    .line 13
    .line 14
    aget v3, v0, v3

    .line 15
    .line 16
    if-eq v3, p1, :cond_1

    .line 17
    .line 18
    :cond_0
    new-array v0, v2, [I

    .line 19
    .line 20
    :cond_1
    const/4 v2, 0x0

    .line 21
    aput v2, v0, v2

    .line 22
    .line 23
    div-int v3, p1, v1

    .line 24
    .line 25
    rem-int/2addr p1, v1

    .line 26
    const/4 v4, 0x1

    .line 27
    move v5, v4

    .line 28
    move v4, v2

    .line 29
    :goto_0
    if-gt v5, v1, :cond_3

    .line 30
    .line 31
    add-int/2addr v2, p1

    .line 32
    if-lez v2, :cond_2

    .line 33
    .line 34
    sub-int v6, v1, v2

    .line 35
    .line 36
    if-ge v6, p1, :cond_2

    .line 37
    .line 38
    add-int/lit8 v6, v3, 0x1

    .line 39
    .line 40
    sub-int/2addr v2, v1

    .line 41
    goto :goto_1

    .line 42
    :cond_2
    move v6, v3

    .line 43
    :goto_1
    add-int/2addr v4, v6

    .line 44
    aput v4, v0, v5

    .line 45
    .line 46
    add-int/lit8 v5, v5, 0x1

    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_3
    iput-object v0, p0, Landroid/support/v7/widget/GridLayoutManager;->c:[I

    .line 50
    .line 51
    return-void
.end method

.method private final ca()V
    .locals 2

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/GridLayoutManager;->d:[Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget v1, p0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 6
    .line 7
    array-length v0, v0

    .line 8
    if-eq v0, v1, :cond_1

    .line 9
    .line 10
    :cond_0
    iget v0, p0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 11
    .line 12
    new-array v0, v0, [Landroid/view/View;

    .line 13
    .line 14
    iput-object v0, p0, Landroid/support/v7/widget/GridLayoutManager;->d:[Landroid/view/View;

    .line 15
    .line 16
    :cond_1
    return-void
.end method

.method private final cb(Landroid/view/View;IZ)V
    .locals 8

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    check-cast v0, Ljb;

    .line 6
    .line 7
    iget-object v1, v0, Ljb;->d:Landroid/graphics/Rect;

    .line 8
    .line 9
    iget v2, v1, Landroid/graphics/Rect;->top:I

    .line 10
    .line 11
    iget v3, v1, Landroid/graphics/Rect;->bottom:I

    .line 12
    .line 13
    add-int/2addr v2, v3

    .line 14
    iget v3, v0, Ljb;->topMargin:I

    .line 15
    .line 16
    add-int/2addr v2, v3

    .line 17
    iget v3, v0, Ljb;->bottomMargin:I

    .line 18
    .line 19
    add-int/2addr v2, v3

    .line 20
    iget v3, v1, Landroid/graphics/Rect;->left:I

    .line 21
    .line 22
    iget v1, v1, Landroid/graphics/Rect;->right:I

    .line 23
    .line 24
    add-int/2addr v3, v1

    .line 25
    iget v1, v0, Ljb;->leftMargin:I

    .line 26
    .line 27
    add-int/2addr v3, v1

    .line 28
    iget v1, v0, Ljb;->rightMargin:I

    .line 29
    .line 30
    add-int/2addr v3, v1

    .line 31
    iget v1, v0, Ljb;->a:I

    .line 32
    .line 33
    iget v4, v0, Ljb;->b:I

    .line 34
    .line 35
    invoke-virtual {p0, v1, v4}, Landroid/support/v7/widget/GridLayoutManager;->g(II)I

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    iget v4, p0, Landroid/support/v7/widget/GridLayoutManager;->k:I

    .line 40
    .line 41
    const/4 v5, 0x0

    .line 42
    const/4 v6, 0x1

    .line 43
    if-ne v4, v6, :cond_0

    .line 44
    .line 45
    iget v4, v0, Ljb;->width:I

    .line 46
    .line 47
    invoke-static {v1, p2, v3, v4, v5}, Landroid/support/v7/widget/GridLayoutManager;->aB(IIIIZ)I

    .line 48
    .line 49
    .line 50
    move-result p2

    .line 51
    iget-object v1, p0, Landroid/support/v7/widget/GridLayoutManager;->l:Ljs;

    .line 52
    .line 53
    invoke-virtual {v1}, Ljs;->k()I

    .line 54
    .line 55
    .line 56
    move-result v1

    .line 57
    iget v3, p0, Lkd;->D:I

    .line 58
    .line 59
    iget v0, v0, Ljb;->height:I

    .line 60
    .line 61
    invoke-static {v1, v3, v2, v0, v6}, Landroid/support/v7/widget/GridLayoutManager;->aB(IIIIZ)I

    .line 62
    .line 63
    .line 64
    move-result v0

    .line 65
    goto :goto_0

    .line 66
    :cond_0
    iget v4, v0, Ljb;->height:I

    .line 67
    .line 68
    invoke-static {v1, p2, v2, v4, v5}, Landroid/support/v7/widget/GridLayoutManager;->aB(IIIIZ)I

    .line 69
    .line 70
    .line 71
    move-result p2

    .line 72
    iget-object v1, p0, Landroid/support/v7/widget/GridLayoutManager;->l:Ljs;

    .line 73
    .line 74
    invoke-virtual {v1}, Ljs;->k()I

    .line 75
    .line 76
    .line 77
    move-result v1

    .line 78
    iget v2, p0, Lkd;->C:I

    .line 79
    .line 80
    iget v0, v0, Ljb;->width:I

    .line 81
    .line 82
    invoke-static {v1, v2, v3, v0, v6}, Landroid/support/v7/widget/GridLayoutManager;->aB(IIIIZ)I

    .line 83
    .line 84
    .line 85
    move-result v0

    .line 86
    move v7, v0

    .line 87
    move v0, p2

    .line 88
    move p2, v7

    .line 89
    :goto_0
    invoke-direct {p0, p1, p2, v0, p3}, Landroid/support/v7/widget/GridLayoutManager;->cc(Landroid/view/View;IIZ)V

    .line 90
    .line 91
    .line 92
    return-void
.end method

.method private final cc(Landroid/view/View;IIZ)V
    .locals 2

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    check-cast v0, Lke;

    .line 6
    .line 7
    if-eqz p4, :cond_0

    .line 8
    .line 9
    iget-boolean p0, p0, Lkd;->y:Z

    .line 10
    .line 11
    const/4 p4, 0x1

    .line 12
    if-eqz p0, :cond_1

    .line 13
    .line 14
    invoke-virtual {p1}, Landroid/view/View;->getMeasuredWidth()I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    iget v1, v0, Lke;->width:I

    .line 19
    .line 20
    invoke-static {p0, p2, v1}, Lrfl;->M(III)Z

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    if-eqz p0, :cond_1

    .line 25
    .line 26
    invoke-virtual {p1}, Landroid/view/View;->getMeasuredHeight()I

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    iget v0, v0, Lke;->height:I

    .line 31
    .line 32
    invoke-static {p0, p3, v0}, Lrfl;->M(III)Z

    .line 33
    .line 34
    .line 35
    move-result p0

    .line 36
    if-eqz p0, :cond_1

    .line 37
    .line 38
    const/4 p4, 0x0

    .line 39
    goto :goto_0

    .line 40
    :cond_0
    invoke-virtual {p0, p1, p2, p3, v0}, Lkd;->bu(Landroid/view/View;IILke;)Z

    .line 41
    .line 42
    .line 43
    move-result p4

    .line 44
    :cond_1
    :goto_0
    if-eqz p4, :cond_2

    .line 45
    .line 46
    invoke-virtual {p1, p2, p3}, Landroid/view/View;->measure(II)V

    .line 47
    .line 48
    .line 49
    :cond_2
    return-void
.end method

.method private final cd()V
    .locals 2

    .line 1
    iget v0, p0, Landroid/support/v7/widget/LinearLayoutManager;->k:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-ne v0, v1, :cond_0

    .line 5
    .line 6
    iget v0, p0, Lkd;->E:I

    .line 7
    .line 8
    invoke-virtual {p0}, Lkd;->aK()I

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    sub-int/2addr v0, v1

    .line 13
    invoke-virtual {p0}, Lkd;->aJ()I

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    invoke-virtual {p0}, Lkd;->aC()I

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    invoke-virtual {p0}, Lkd;->aH()I

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    sub-int/2addr v0, v1

    .line 27
    invoke-virtual {p0}, Lkd;->aM()I

    .line 28
    .line 29
    .line 30
    move-result v1

    .line 31
    :goto_0
    sub-int/2addr v0, v1

    .line 32
    invoke-direct {p0, v0}, Landroid/support/v7/widget/GridLayoutManager;->bZ(I)V

    .line 33
    .line 34
    .line 35
    return-void
.end method


# virtual methods
.method public final A(I)V
    .locals 1

    .line 1
    iget v0, p0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 2
    .line 3
    if-eq p1, v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    iput-boolean v0, p0, Landroid/support/v7/widget/GridLayoutManager;->a:Z

    .line 7
    .line 8
    if-lez p1, :cond_1

    .line 9
    .line 10
    iput p1, p0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 11
    .line 12
    iget-object p1, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 13
    .line 14
    invoke-virtual {p1}, Ljc;->f()V

    .line 15
    .line 16
    .line 17
    invoke-virtual {p0}, Lkd;->bk()V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void

    .line 21
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 22
    .line 23
    const-string v0, "Span count should be at least 1. Provided "

    .line 24
    .line 25
    invoke-static {p1, v0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    throw p0
.end method

.method public final B(Z)V
    .locals 0

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    invoke-super {p0, p1}, Landroid/support/v7/widget/LinearLayoutManager;->B(Z)V

    .line 5
    .line 6
    .line 7
    return-void

    .line 8
    :cond_0
    new-instance p0, Ljava/lang/UnsupportedOperationException;

    .line 9
    .line 10
    const-string p1, "GridLayoutManager does not support stack from end. Consider using reverse layout"

    .line 11
    .line 12
    invoke-direct {p0, p1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    throw p0
.end method

.method public final C(Lke;)Z
    .locals 0

    .line 1
    instance-of p0, p1, Ljb;

    .line 2
    .line 3
    return p0
.end method

.method public final D(ILandroid/os/Bundle;)Z
    .locals 11

    .line 1
    sget-object v0, Lbqq;->j:Lbqq;

    .line 2
    .line 3
    invoke-virtual {v0}, Lbqq;->a()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    const/4 v2, 0x1

    .line 9
    const/4 v3, -0x1

    .line 10
    if-ne p1, v0, :cond_22

    .line 11
    .line 12
    if-eq p1, v3, :cond_21

    .line 13
    .line 14
    move p1, v1

    .line 15
    :goto_0
    invoke-virtual {p0}, Lkd;->aA()I

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-ge p1, v0, :cond_1

    .line 20
    .line 21
    invoke-virtual {p0, p1}, Lkd;->aP(I)Landroid/view/View;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    check-cast v0, Landroid/view/View;

    .line 30
    .line 31
    invoke-virtual {v0}, Landroid/view/View;->isAccessibilityFocused()Z

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    if-eqz v0, :cond_0

    .line 36
    .line 37
    invoke-virtual {p0, p1}, Lkd;->aP(I)Landroid/view/View;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    goto :goto_1

    .line 42
    :cond_0
    add-int/lit8 p1, p1, 0x1

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_1
    const/4 p1, 0x0

    .line 46
    :goto_1
    if-eqz p1, :cond_28

    .line 47
    .line 48
    if-eqz p2, :cond_28

    .line 49
    .line 50
    const-string v0, "android.view.accessibility.action.ARGUMENT_DIRECTION_INT"

    .line 51
    .line 52
    invoke-virtual {p2, v0, v3}, Landroid/os/Bundle;->getInt(Ljava/lang/String;I)I

    .line 53
    .line 54
    .line 55
    move-result p2

    .line 56
    sget-object v0, Landroid/support/v7/widget/GridLayoutManager;->I:Ljava/util/Set;

    .line 57
    .line 58
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 59
    .line 60
    .line 61
    move-result-object v4

    .line 62
    invoke-interface {v0, v4}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 63
    .line 64
    .line 65
    move-result v0

    .line 66
    if-eqz v0, :cond_28

    .line 67
    .line 68
    iget-object v0, p0, Landroid/support/v7/widget/GridLayoutManager;->u:Landroid/support/v7/widget/RecyclerView;

    .line 69
    .line 70
    invoke-virtual {v0, p1}, Landroid/support/v7/widget/RecyclerView;->in(Landroid/view/View;)Lku;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    if-eqz p1, :cond_28

    .line 75
    .line 76
    invoke-virtual {p1}, Lku;->a()I

    .line 77
    .line 78
    .line 79
    move-result p1

    .line 80
    invoke-direct {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bR(I)I

    .line 81
    .line 82
    .line 83
    move-result v0

    .line 84
    invoke-direct {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bQ(I)I

    .line 85
    .line 86
    .line 87
    move-result v4

    .line 88
    if-ltz v0, :cond_28

    .line 89
    .line 90
    if-ltz v4, :cond_28

    .line 91
    .line 92
    invoke-direct {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bX(I)Ljava/util/Set;

    .line 93
    .line 94
    .line 95
    move-result-object v5

    .line 96
    iget v6, p0, Landroid/support/v7/widget/GridLayoutManager;->i:I

    .line 97
    .line 98
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 99
    .line 100
    .line 101
    move-result-object v6

    .line 102
    invoke-interface {v5, v6}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 103
    .line 104
    .line 105
    move-result v5

    .line 106
    if-eqz v5, :cond_2

    .line 107
    .line 108
    invoke-direct {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bW(I)Ljava/util/Set;

    .line 109
    .line 110
    .line 111
    move-result-object v5

    .line 112
    iget v6, p0, Landroid/support/v7/widget/GridLayoutManager;->j:I

    .line 113
    .line 114
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 115
    .line 116
    .line 117
    move-result-object v6

    .line 118
    invoke-interface {v5, v6}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 119
    .line 120
    .line 121
    move-result v5

    .line 122
    if-nez v5, :cond_3

    .line 123
    .line 124
    :cond_2
    iput v0, p0, Landroid/support/v7/widget/GridLayoutManager;->i:I

    .line 125
    .line 126
    iput v4, p0, Landroid/support/v7/widget/GridLayoutManager;->j:I

    .line 127
    .line 128
    :cond_3
    iget v5, p0, Landroid/support/v7/widget/GridLayoutManager;->i:I

    .line 129
    .line 130
    if-ne v5, v3, :cond_4

    .line 131
    .line 132
    move v5, v0

    .line 133
    :cond_4
    iget v6, p0, Landroid/support/v7/widget/GridLayoutManager;->j:I

    .line 134
    .line 135
    if-eq v6, v3, :cond_5

    .line 136
    .line 137
    move v4, v6

    .line 138
    :cond_5
    const/16 v6, 0x42

    .line 139
    .line 140
    const/16 v7, 0x11

    .line 141
    .line 142
    if-eq p2, v7, :cond_11

    .line 143
    .line 144
    const/16 v8, 0x21

    .line 145
    .line 146
    if-eq p2, v8, :cond_e

    .line 147
    .line 148
    if-eq p2, v6, :cond_9

    .line 149
    .line 150
    const/16 v8, 0x82

    .line 151
    .line 152
    if-ne p2, v8, :cond_28

    .line 153
    .line 154
    add-int/2addr p1, v2

    .line 155
    :goto_2
    invoke-virtual {p0}, Lkd;->aD()I

    .line 156
    .line 157
    .line 158
    move-result v8

    .line 159
    if-ge p1, v8, :cond_16

    .line 160
    .line 161
    invoke-direct {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bR(I)I

    .line 162
    .line 163
    .line 164
    move-result v8

    .line 165
    invoke-direct {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bQ(I)I

    .line 166
    .line 167
    .line 168
    move-result v9

    .line 169
    if-ltz v8, :cond_16

    .line 170
    .line 171
    if-ltz v9, :cond_16

    .line 172
    .line 173
    iget v10, p0, Landroid/support/v7/widget/GridLayoutManager;->k:I

    .line 174
    .line 175
    if-ne v10, v2, :cond_7

    .line 176
    .line 177
    if-le v8, v5, :cond_8

    .line 178
    .line 179
    if-eq v9, v4, :cond_6

    .line 180
    .line 181
    invoke-direct {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bW(I)Ljava/util/Set;

    .line 182
    .line 183
    .line 184
    move-result-object v9

    .line 185
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 186
    .line 187
    .line 188
    move-result-object v10

    .line 189
    invoke-interface {v9, v10}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 190
    .line 191
    .line 192
    move-result v9

    .line 193
    if-eqz v9, :cond_8

    .line 194
    .line 195
    :cond_6
    iput v8, p0, Landroid/support/v7/widget/GridLayoutManager;->i:I

    .line 196
    .line 197
    goto/16 :goto_6

    .line 198
    .line 199
    :cond_7
    if-le v8, v5, :cond_8

    .line 200
    .line 201
    if-ne v9, v4, :cond_8

    .line 202
    .line 203
    invoke-direct {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bR(I)I

    .line 204
    .line 205
    .line 206
    move-result v4

    .line 207
    iput v4, p0, Landroid/support/v7/widget/GridLayoutManager;->i:I

    .line 208
    .line 209
    goto/16 :goto_6

    .line 210
    .line 211
    :cond_8
    add-int/lit8 p1, p1, 0x1

    .line 212
    .line 213
    goto :goto_2

    .line 214
    :cond_9
    add-int/2addr p1, v2

    .line 215
    :goto_3
    invoke-virtual {p0}, Lkd;->aD()I

    .line 216
    .line 217
    .line 218
    move-result v8

    .line 219
    if-ge p1, v8, :cond_16

    .line 220
    .line 221
    invoke-direct {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bR(I)I

    .line 222
    .line 223
    .line 224
    move-result v8

    .line 225
    invoke-direct {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bQ(I)I

    .line 226
    .line 227
    .line 228
    move-result v9

    .line 229
    if-ltz v8, :cond_16

    .line 230
    .line 231
    if-ltz v9, :cond_16

    .line 232
    .line 233
    iget v10, p0, Landroid/support/v7/widget/GridLayoutManager;->k:I

    .line 234
    .line 235
    if-ne v10, v2, :cond_c

    .line 236
    .line 237
    if-ne v8, v5, :cond_a

    .line 238
    .line 239
    if-gt v9, v4, :cond_b

    .line 240
    .line 241
    :cond_a
    if-le v8, v5, :cond_d

    .line 242
    .line 243
    :cond_b
    iput v8, p0, Landroid/support/v7/widget/GridLayoutManager;->i:I

    .line 244
    .line 245
    iput v9, p0, Landroid/support/v7/widget/GridLayoutManager;->j:I

    .line 246
    .line 247
    goto/16 :goto_6

    .line 248
    .line 249
    :cond_c
    if-le v9, v4, :cond_d

    .line 250
    .line 251
    invoke-direct {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bX(I)Ljava/util/Set;

    .line 252
    .line 253
    .line 254
    move-result-object v8

    .line 255
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 256
    .line 257
    .line 258
    move-result-object v10

    .line 259
    invoke-interface {v8, v10}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 260
    .line 261
    .line 262
    move-result v8

    .line 263
    if-eqz v8, :cond_d

    .line 264
    .line 265
    iput v9, p0, Landroid/support/v7/widget/GridLayoutManager;->j:I

    .line 266
    .line 267
    goto/16 :goto_6

    .line 268
    .line 269
    :cond_d
    add-int/lit8 p1, p1, 0x1

    .line 270
    .line 271
    goto :goto_3

    .line 272
    :cond_e
    add-int/2addr p1, v3

    .line 273
    :goto_4
    if-ltz p1, :cond_16

    .line 274
    .line 275
    invoke-direct {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bR(I)I

    .line 276
    .line 277
    .line 278
    move-result v8

    .line 279
    invoke-direct {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bQ(I)I

    .line 280
    .line 281
    .line 282
    move-result v9

    .line 283
    if-ltz v8, :cond_16

    .line 284
    .line 285
    if-ltz v9, :cond_16

    .line 286
    .line 287
    iget v10, p0, Landroid/support/v7/widget/GridLayoutManager;->k:I

    .line 288
    .line 289
    if-ne v10, v2, :cond_f

    .line 290
    .line 291
    if-ge v8, v5, :cond_10

    .line 292
    .line 293
    invoke-direct {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bW(I)Ljava/util/Set;

    .line 294
    .line 295
    .line 296
    move-result-object v9

    .line 297
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 298
    .line 299
    .line 300
    move-result-object v10

    .line 301
    invoke-interface {v9, v10}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 302
    .line 303
    .line 304
    move-result v9

    .line 305
    if-eqz v9, :cond_10

    .line 306
    .line 307
    iput v8, p0, Landroid/support/v7/widget/GridLayoutManager;->i:I

    .line 308
    .line 309
    goto :goto_6

    .line 310
    :cond_f
    if-ge v8, v5, :cond_10

    .line 311
    .line 312
    if-ne v9, v4, :cond_10

    .line 313
    .line 314
    invoke-direct {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bX(I)Ljava/util/Set;

    .line 315
    .line 316
    .line 317
    move-result-object v4

    .line 318
    invoke-static {v4}, Ljava/util/Collections;->max(Ljava/util/Collection;)Ljava/lang/Object;

    .line 319
    .line 320
    .line 321
    move-result-object v4

    .line 322
    check-cast v4, Ljava/lang/Integer;

    .line 323
    .line 324
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 325
    .line 326
    .line 327
    move-result v4

    .line 328
    iput v4, p0, Landroid/support/v7/widget/GridLayoutManager;->i:I

    .line 329
    .line 330
    goto :goto_6

    .line 331
    :cond_10
    add-int/lit8 p1, p1, -0x1

    .line 332
    .line 333
    goto :goto_4

    .line 334
    :cond_11
    add-int/2addr p1, v3

    .line 335
    :goto_5
    if-ltz p1, :cond_16

    .line 336
    .line 337
    invoke-direct {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bR(I)I

    .line 338
    .line 339
    .line 340
    move-result v8

    .line 341
    invoke-direct {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bQ(I)I

    .line 342
    .line 343
    .line 344
    move-result v9

    .line 345
    if-ltz v8, :cond_16

    .line 346
    .line 347
    if-ltz v9, :cond_16

    .line 348
    .line 349
    iget v10, p0, Landroid/support/v7/widget/GridLayoutManager;->k:I

    .line 350
    .line 351
    if-ne v10, v2, :cond_14

    .line 352
    .line 353
    if-ne v8, v5, :cond_12

    .line 354
    .line 355
    if-lt v9, v4, :cond_13

    .line 356
    .line 357
    :cond_12
    if-ge v8, v5, :cond_15

    .line 358
    .line 359
    :cond_13
    iput v8, p0, Landroid/support/v7/widget/GridLayoutManager;->i:I

    .line 360
    .line 361
    iput v9, p0, Landroid/support/v7/widget/GridLayoutManager;->j:I

    .line 362
    .line 363
    goto :goto_6

    .line 364
    :cond_14
    invoke-direct {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bX(I)Ljava/util/Set;

    .line 365
    .line 366
    .line 367
    move-result-object v8

    .line 368
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 369
    .line 370
    .line 371
    move-result-object v10

    .line 372
    invoke-interface {v8, v10}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 373
    .line 374
    .line 375
    move-result v8

    .line 376
    if-eqz v8, :cond_15

    .line 377
    .line 378
    if-ge v9, v4, :cond_15

    .line 379
    .line 380
    iput v9, p0, Landroid/support/v7/widget/GridLayoutManager;->j:I

    .line 381
    .line 382
    goto :goto_6

    .line 383
    :cond_15
    add-int/lit8 p1, p1, -0x1

    .line 384
    .line 385
    goto :goto_5

    .line 386
    :cond_16
    move p1, v3

    .line 387
    :goto_6
    if-ne p1, v3, :cond_20

    .line 388
    .line 389
    iget p1, p0, Landroid/support/v7/widget/GridLayoutManager;->k:I

    .line 390
    .line 391
    if-nez p1, :cond_1f

    .line 392
    .line 393
    if-ne p2, v7, :cond_1a

    .line 394
    .line 395
    new-instance p1, Ljava/util/TreeMap;

    .line 396
    .line 397
    invoke-static {}, Ljava/util/Collections;->reverseOrder()Ljava/util/Comparator;

    .line 398
    .line 399
    .line 400
    move-result-object p2

    .line 401
    invoke-direct {p1, p2}, Ljava/util/TreeMap;-><init>(Ljava/util/Comparator;)V

    .line 402
    .line 403
    .line 404
    move p2, v1

    .line 405
    :goto_7
    invoke-virtual {p0}, Lkd;->aD()I

    .line 406
    .line 407
    .line 408
    move-result v4

    .line 409
    if-ge p2, v4, :cond_18

    .line 410
    .line 411
    invoke-direct {p0, p2}, Landroid/support/v7/widget/GridLayoutManager;->bX(I)Ljava/util/Set;

    .line 412
    .line 413
    .line 414
    move-result-object v4

    .line 415
    invoke-interface {v4}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 416
    .line 417
    .line 418
    move-result-object v4

    .line 419
    :goto_8
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 420
    .line 421
    .line 422
    move-result v5

    .line 423
    if-eqz v5, :cond_17

    .line 424
    .line 425
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 426
    .line 427
    .line 428
    move-result-object v5

    .line 429
    check-cast v5, Ljava/lang/Integer;

    .line 430
    .line 431
    invoke-virtual {v5}, Ljava/lang/Integer;->intValue()I

    .line 432
    .line 433
    .line 434
    move-result v6

    .line 435
    if-ltz v6, :cond_1f

    .line 436
    .line 437
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 438
    .line 439
    .line 440
    move-result-object v6

    .line 441
    invoke-interface {p1, v5, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 442
    .line 443
    .line 444
    goto :goto_8

    .line 445
    :cond_17
    add-int/lit8 p2, p2, 0x1

    .line 446
    .line 447
    goto :goto_7

    .line 448
    :cond_18
    invoke-interface {p1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 449
    .line 450
    .line 451
    move-result-object p2

    .line 452
    invoke-interface {p2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 453
    .line 454
    .line 455
    move-result-object p2

    .line 456
    :goto_9
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 457
    .line 458
    .line 459
    move-result v4

    .line 460
    if-eqz v4, :cond_1f

    .line 461
    .line 462
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 463
    .line 464
    .line 465
    move-result-object v4

    .line 466
    check-cast v4, Ljava/lang/Integer;

    .line 467
    .line 468
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 469
    .line 470
    .line 471
    move-result v5

    .line 472
    if-ge v5, v0, :cond_19

    .line 473
    .line 474
    invoke-interface {p1, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 475
    .line 476
    .line 477
    move-result-object p1

    .line 478
    check-cast p1, Ljava/lang/Integer;

    .line 479
    .line 480
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 481
    .line 482
    .line 483
    move-result p1

    .line 484
    iput v5, p0, Landroid/support/v7/widget/GridLayoutManager;->i:I

    .line 485
    .line 486
    invoke-direct {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bQ(I)I

    .line 487
    .line 488
    .line 489
    move-result p2

    .line 490
    iput p2, p0, Landroid/support/v7/widget/GridLayoutManager;->j:I

    .line 491
    .line 492
    goto :goto_d

    .line 493
    :cond_19
    goto :goto_9

    .line 494
    :cond_1a
    if-ne p2, v6, :cond_1f

    .line 495
    .line 496
    new-instance p1, Ljava/util/TreeMap;

    .line 497
    .line 498
    invoke-direct {p1}, Ljava/util/TreeMap;-><init>()V

    .line 499
    .line 500
    .line 501
    move p2, v1

    .line 502
    :goto_a
    invoke-virtual {p0}, Lkd;->aD()I

    .line 503
    .line 504
    .line 505
    move-result v4

    .line 506
    if-ge p2, v4, :cond_1d

    .line 507
    .line 508
    invoke-direct {p0, p2}, Landroid/support/v7/widget/GridLayoutManager;->bX(I)Ljava/util/Set;

    .line 509
    .line 510
    .line 511
    move-result-object v4

    .line 512
    invoke-interface {v4}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 513
    .line 514
    .line 515
    move-result-object v4

    .line 516
    :goto_b
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 517
    .line 518
    .line 519
    move-result v5

    .line 520
    if-eqz v5, :cond_1c

    .line 521
    .line 522
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 523
    .line 524
    .line 525
    move-result-object v5

    .line 526
    check-cast v5, Ljava/lang/Integer;

    .line 527
    .line 528
    invoke-virtual {v5}, Ljava/lang/Integer;->intValue()I

    .line 529
    .line 530
    .line 531
    move-result v6

    .line 532
    if-ltz v6, :cond_1f

    .line 533
    .line 534
    invoke-interface {p1, v5}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 535
    .line 536
    .line 537
    move-result v6

    .line 538
    if-nez v6, :cond_1b

    .line 539
    .line 540
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 541
    .line 542
    .line 543
    move-result-object v6

    .line 544
    invoke-interface {p1, v5, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 545
    .line 546
    .line 547
    :cond_1b
    goto :goto_b

    .line 548
    :cond_1c
    add-int/lit8 p2, p2, 0x1

    .line 549
    .line 550
    goto :goto_a

    .line 551
    :cond_1d
    invoke-interface {p1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 552
    .line 553
    .line 554
    move-result-object p2

    .line 555
    invoke-interface {p2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 556
    .line 557
    .line 558
    move-result-object p2

    .line 559
    :goto_c
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 560
    .line 561
    .line 562
    move-result v4

    .line 563
    if-eqz v4, :cond_1f

    .line 564
    .line 565
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 566
    .line 567
    .line 568
    move-result-object v4

    .line 569
    check-cast v4, Ljava/lang/Integer;

    .line 570
    .line 571
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 572
    .line 573
    .line 574
    move-result v5

    .line 575
    if-le v5, v0, :cond_1e

    .line 576
    .line 577
    invoke-interface {p1, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 578
    .line 579
    .line 580
    move-result-object p1

    .line 581
    check-cast p1, Ljava/lang/Integer;

    .line 582
    .line 583
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 584
    .line 585
    .line 586
    move-result p1

    .line 587
    iput v5, p0, Landroid/support/v7/widget/GridLayoutManager;->i:I

    .line 588
    .line 589
    iput v1, p0, Landroid/support/v7/widget/GridLayoutManager;->j:I

    .line 590
    .line 591
    goto :goto_d

    .line 592
    :cond_1e
    goto :goto_c

    .line 593
    :cond_1f
    move p1, v3

    .line 594
    :cond_20
    :goto_d
    if-eq p1, v3, :cond_28

    .line 595
    .line 596
    invoke-virtual {p0, p1}, Lkd;->aj(I)V

    .line 597
    .line 598
    .line 599
    iput p1, p0, Landroid/support/v7/widget/GridLayoutManager;->K:I

    .line 600
    .line 601
    goto :goto_11

    .line 602
    :cond_21
    move p1, v3

    .line 603
    :cond_22
    const v0, 0x1020037

    .line 604
    .line 605
    .line 606
    if-ne p1, v0, :cond_27

    .line 607
    .line 608
    if-eqz p2, :cond_26

    .line 609
    .line 610
    const-string p1, "android.view.accessibility.action.ARGUMENT_ROW_INT"

    .line 611
    .line 612
    invoke-virtual {p2, p1, v3}, Landroid/os/Bundle;->getInt(Ljava/lang/String;I)I

    .line 613
    .line 614
    .line 615
    move-result p1

    .line 616
    const-string v0, "android.view.accessibility.action.ARGUMENT_COLUMN_INT"

    .line 617
    .line 618
    invoke-virtual {p2, v0, v3}, Landroid/os/Bundle;->getInt(Ljava/lang/String;I)I

    .line 619
    .line 620
    .line 621
    move-result p2

    .line 622
    if-eq p1, v3, :cond_28

    .line 623
    .line 624
    if-eq p2, v3, :cond_28

    .line 625
    .line 626
    iget-object v0, p0, Landroid/support/v7/widget/GridLayoutManager;->u:Landroid/support/v7/widget/RecyclerView;

    .line 627
    .line 628
    iget-object v0, v0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 629
    .line 630
    invoke-virtual {v0}, Ljx;->gJ()I

    .line 631
    .line 632
    .line 633
    move-result v0

    .line 634
    move v4, v1

    .line 635
    :goto_e
    if-ge v4, v0, :cond_25

    .line 636
    .line 637
    iget-object v5, p0, Landroid/support/v7/widget/GridLayoutManager;->u:Landroid/support/v7/widget/RecyclerView;

    .line 638
    .line 639
    iget-object v6, v5, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 640
    .line 641
    iget-object v5, v5, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 642
    .line 643
    invoke-direct {p0, v6, v5, v4}, Landroid/support/v7/widget/GridLayoutManager;->bT(Lkj;Lkr;I)I

    .line 644
    .line 645
    .line 646
    move-result v5

    .line 647
    iget-object v6, p0, Landroid/support/v7/widget/GridLayoutManager;->u:Landroid/support/v7/widget/RecyclerView;

    .line 648
    .line 649
    iget-object v7, v6, Landroid/support/v7/widget/RecyclerView;->e:Lkj;

    .line 650
    .line 651
    iget-object v6, v6, Landroid/support/v7/widget/RecyclerView;->L:Lkr;

    .line 652
    .line 653
    invoke-direct {p0, v7, v6, v4}, Landroid/support/v7/widget/GridLayoutManager;->bS(Lkj;Lkr;I)I

    .line 654
    .line 655
    .line 656
    move-result v6

    .line 657
    iget v7, p0, Landroid/support/v7/widget/GridLayoutManager;->k:I

    .line 658
    .line 659
    if-ne v7, v2, :cond_23

    .line 660
    .line 661
    if-ne v5, p2, :cond_24

    .line 662
    .line 663
    if-ne v6, p1, :cond_24

    .line 664
    .line 665
    goto :goto_f

    .line 666
    :cond_23
    if-ne v5, p1, :cond_24

    .line 667
    .line 668
    if-ne v6, p2, :cond_24

    .line 669
    .line 670
    :goto_f
    move v3, v4

    .line 671
    goto :goto_10

    .line 672
    :cond_24
    add-int/lit8 v4, v4, 0x1

    .line 673
    .line 674
    goto :goto_e

    .line 675
    :cond_25
    :goto_10
    if-ltz v3, :cond_28

    .line 676
    .line 677
    invoke-virtual {p0, v3, v1}, Landroid/support/v7/widget/LinearLayoutManager;->ak(II)V

    .line 678
    .line 679
    .line 680
    :goto_11
    move v1, v2

    .line 681
    goto :goto_12

    .line 682
    :cond_26
    move p1, v0

    .line 683
    :cond_27
    invoke-super {p0, p1, p2}, Landroid/support/v7/widget/LinearLayoutManager;->D(ILandroid/os/Bundle;)Z

    .line 684
    .line 685
    .line 686
    move-result v1

    .line 687
    :cond_28
    :goto_12
    return v1
.end method

.method public final E()Z
    .locals 1

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/GridLayoutManager;->r:Ljj;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-boolean p0, p0, Landroid/support/v7/widget/GridLayoutManager;->a:Z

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

.method public final F(Lkr;Lji;Liy;)V
    .locals 5

    .line 1
    iget v0, p0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    move v2, v1

    .line 5
    :goto_0
    iget v3, p0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 6
    .line 7
    if-ge v2, v3, :cond_0

    .line 8
    .line 9
    invoke-virtual {p2, p1}, Lji;->c(Lkr;)Z

    .line 10
    .line 11
    .line 12
    move-result v3

    .line 13
    if-eqz v3, :cond_0

    .line 14
    .line 15
    if-lez v0, :cond_0

    .line 16
    .line 17
    iget v3, p2, Lji;->d:I

    .line 18
    .line 19
    iget v4, p2, Lji;->g:I

    .line 20
    .line 21
    invoke-static {v1, v4}, Ljava/lang/Math;->max(II)I

    .line 22
    .line 23
    .line 24
    move-result v4

    .line 25
    invoke-virtual {p3, v3, v4}, Liy;->a(II)V

    .line 26
    .line 27
    .line 28
    iget-object v4, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 29
    .line 30
    invoke-virtual {v4, v3}, Ljc;->b(I)I

    .line 31
    .line 32
    .line 33
    move-result v3

    .line 34
    sub-int/2addr v0, v3

    .line 35
    iget v3, p2, Lji;->d:I

    .line 36
    .line 37
    iget v4, p2, Lji;->e:I

    .line 38
    .line 39
    add-int/2addr v3, v4

    .line 40
    iput v3, p2, Lji;->d:I

    .line 41
    .line 42
    add-int/lit8 v2, v2, 0x1

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_0
    return-void
.end method

.method public final G(Landroid/support/v7/widget/RecyclerView;II)V
    .locals 0

    .line 1
    iget-object p1, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 2
    .line 3
    invoke-virtual {p1}, Ljc;->f()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 7
    .line 8
    invoke-virtual {p0}, Ljc;->e()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final H()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Landroid/support/v7/widget/GridLayoutManager;->J:Z

    .line 3
    .line 4
    return-void
.end method

.method public final a(Lkr;)I
    .locals 1

    .line 1
    iget-boolean v0, p0, Landroid/support/v7/widget/GridLayoutManager;->J:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bO(Lkr;)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-super {p0, p1}, Landroid/support/v7/widget/LinearLayoutManager;->J(Lkr;)I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    :goto_0
    return p0
.end method

.method public final b(Lkr;)I
    .locals 1

    .line 1
    iget-boolean v0, p0, Landroid/support/v7/widget/GridLayoutManager;->J:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bP(Lkr;)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-super {p0, p1}, Landroid/support/v7/widget/LinearLayoutManager;->K(Lkr;)I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    :goto_0
    return p0
.end method

.method public final c(Lkr;)I
    .locals 1

    .line 1
    iget-boolean v0, p0, Landroid/support/v7/widget/GridLayoutManager;->J:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bO(Lkr;)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-super {p0, p1}, Landroid/support/v7/widget/LinearLayoutManager;->J(Lkr;)I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    :goto_0
    return p0
.end method

.method public final ce(Lkj;Lkr;)I
    .locals 2

    .line 1
    iget v0, p0, Landroid/support/v7/widget/GridLayoutManager;->k:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-ne v0, v1, :cond_0

    .line 5
    .line 6
    iget p1, p0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 7
    .line 8
    invoke-virtual {p0}, Lkd;->aD()I

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    invoke-static {p1, p0}, Ljava/lang/Math;->min(II)I

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    invoke-virtual {p2}, Lkr;->a()I

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-gtz v0, :cond_1

    .line 22
    .line 23
    const/4 p0, 0x0

    .line 24
    goto :goto_0

    .line 25
    :cond_1
    invoke-virtual {p2}, Lkr;->a()I

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    add-int/lit8 v0, v0, -0x1

    .line 30
    .line 31
    invoke-direct {p0, p1, p2, v0}, Landroid/support/v7/widget/GridLayoutManager;->bS(Lkj;Lkr;I)I

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    add-int/2addr p0, v1

    .line 36
    :goto_0
    return p0
.end method

.method public final cf(Lkj;Lkr;)I
    .locals 1

    .line 1
    iget v0, p0, Landroid/support/v7/widget/GridLayoutManager;->k:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget p1, p0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 6
    .line 7
    invoke-virtual {p0}, Lkd;->aD()I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    invoke-static {p1, p0}, Ljava/lang/Math;->min(II)I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    invoke-virtual {p2}, Lkr;->a()I

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-gtz v0, :cond_1

    .line 21
    .line 22
    const/4 p0, 0x0

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    invoke-virtual {p2}, Lkr;->a()I

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    add-int/lit8 v0, v0, -0x1

    .line 29
    .line 30
    invoke-direct {p0, p1, p2, v0}, Landroid/support/v7/widget/GridLayoutManager;->bS(Lkj;Lkr;I)I

    .line 31
    .line 32
    .line 33
    move-result p0

    .line 34
    add-int/lit8 p0, p0, 0x1

    .line 35
    .line 36
    :goto_0
    return p0
.end method

.method public final cg(Landroid/view/ViewGroup$LayoutParams;)Lke;
    .locals 0

    .line 1
    instance-of p0, p1, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    new-instance p0, Ljb;

    .line 6
    .line 7
    check-cast p1, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 8
    .line 9
    invoke-direct {p0, p1}, Ljb;-><init>(Landroid/view/ViewGroup$MarginLayoutParams;)V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    new-instance p0, Ljb;

    .line 14
    .line 15
    invoke-direct {p0, p1}, Ljb;-><init>(Landroid/view/ViewGroup$LayoutParams;)V

    .line 16
    .line 17
    .line 18
    :goto_0
    return-object p0
.end method

.method public final ch(ILkj;Lkr;)Landroid/view/View;
    .locals 6

    .line 1
    invoke-virtual {p0}, Landroid/support/v7/widget/LinearLayoutManager;->ai()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lkd;->aA()I

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    const/4 v1, 0x0

    .line 9
    if-eqz v0, :cond_5

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/LinearLayoutManager;->M(I)I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    const/high16 v2, -0x80000000

    .line 16
    .line 17
    if-eq v0, v2, :cond_5

    .line 18
    .line 19
    invoke-virtual {p0}, Landroid/support/v7/widget/LinearLayoutManager;->ad()V

    .line 20
    .line 21
    .line 22
    const/4 v2, 0x0

    .line 23
    const/4 v3, -0x1

    .line 24
    if-ne v0, v3, :cond_0

    .line 25
    .line 26
    const/4 v4, 0x1

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    move v4, v2

    .line 29
    :goto_0
    iget-boolean v5, p0, Landroid/support/v7/widget/GridLayoutManager;->m:Z

    .line 30
    .line 31
    xor-int/2addr v4, v5

    .line 32
    if-eqz v4, :cond_1

    .line 33
    .line 34
    invoke-virtual {p3}, Lkr;->a()I

    .line 35
    .line 36
    .line 37
    move-result v2

    .line 38
    add-int/2addr v2, v3

    .line 39
    :cond_1
    invoke-virtual {p0, v2}, Lkd;->Z(I)Landroid/view/View;

    .line 40
    .line 41
    .line 42
    move-result-object v4

    .line 43
    if-eqz v4, :cond_2

    .line 44
    .line 45
    iget-object v4, p0, Landroid/support/v7/widget/GridLayoutManager;->u:Landroid/support/v7/widget/RecyclerView;

    .line 46
    .line 47
    invoke-virtual {p0, v4, v2}, Lkd;->ay(Landroid/support/v7/widget/RecyclerView;I)V

    .line 48
    .line 49
    .line 50
    goto :goto_1

    .line 51
    :cond_2
    iput v2, p0, Landroid/support/v7/widget/GridLayoutManager;->o:I

    .line 52
    .line 53
    invoke-virtual {p0, p2, p3}, Lkd;->x(Lkj;Lkr;)V

    .line 54
    .line 55
    .line 56
    :goto_1
    if-ne v0, v3, :cond_3

    .line 57
    .line 58
    invoke-virtual {p0}, Landroid/support/v7/widget/LinearLayoutManager;->V()Landroid/view/View;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    goto :goto_2

    .line 63
    :cond_3
    invoke-virtual {p0}, Landroid/support/v7/widget/LinearLayoutManager;->W()Landroid/view/View;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    :goto_2
    if-eqz v0, :cond_4

    .line 68
    .line 69
    invoke-virtual {v0}, Landroid/view/View;->hasFocusable()Z

    .line 70
    .line 71
    .line 72
    move-result v2

    .line 73
    if-eqz v2, :cond_4

    .line 74
    .line 75
    move-object v1, v0

    .line 76
    goto :goto_3

    .line 77
    :cond_4
    invoke-direct {p0, v1, p1, p2, p3}, Landroid/support/v7/widget/GridLayoutManager;->bV(Landroid/view/View;ILkj;Lkr;)Landroid/view/View;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    :cond_5
    :goto_3
    return-object v1
.end method

.method public final ci(Landroid/view/View;ILkj;Lkr;)Landroid/view/View;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lkd;->aO(Landroid/view/View;)Landroid/view/View;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    if-nez p1, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    invoke-direct {p0, p1, p2, p3, p4}, Landroid/support/v7/widget/GridLayoutManager;->bV(Landroid/view/View;ILkj;Lkr;)Landroid/view/View;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    :goto_0
    return-object p0
.end method

.method public final cj(Lkj;Lkr;Lbqr;)V
    .locals 0

    .line 1
    invoke-super {p0, p1, p2, p3}, Landroid/support/v7/widget/LinearLayoutManager;->cj(Lkj;Lkr;Lbqr;)V

    .line 2
    .line 3
    .line 4
    const-class p1, Landroid/widget/GridView;

    .line 5
    .line 6
    invoke-virtual {p1}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    invoke-virtual {p3, p1}, Lbqr;->q(Ljava/lang/CharSequence;)V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Landroid/support/v7/widget/GridLayoutManager;->u:Landroid/support/v7/widget/RecyclerView;

    .line 14
    .line 15
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 16
    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    invoke-virtual {p0}, Ljx;->gJ()I

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    const/4 p1, 0x1

    .line 24
    if-le p0, p1, :cond_0

    .line 25
    .line 26
    sget-object p0, Lbqq;->j:Lbqq;

    .line 27
    .line 28
    invoke-virtual {p3, p0}, Lbqr;->h(Lbqq;)V

    .line 29
    .line 30
    .line 31
    :cond_0
    return-void
.end method

.method public final ck(Lkj;Lkr;Landroid/view/View;Lbqr;)V
    .locals 2

    .line 1
    invoke-virtual {p3}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    instance-of v1, v0, Ljb;

    .line 6
    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    invoke-super {p0, p3, p4}, Landroid/support/v7/widget/LinearLayoutManager;->bb(Landroid/view/View;Lbqr;)V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    check-cast v0, Ljb;

    .line 14
    .line 15
    invoke-virtual {v0}, Lke;->a()I

    .line 16
    .line 17
    .line 18
    move-result p3

    .line 19
    invoke-direct {p0, p1, p2, p3}, Landroid/support/v7/widget/GridLayoutManager;->bS(Lkj;Lkr;I)I

    .line 20
    .line 21
    .line 22
    move-result p1

    .line 23
    iget p0, p0, Landroid/support/v7/widget/GridLayoutManager;->k:I

    .line 24
    .line 25
    const/4 p2, 0x0

    .line 26
    const/4 p3, 0x1

    .line 27
    if-nez p0, :cond_1

    .line 28
    .line 29
    iget p0, v0, Ljb;->a:I

    .line 30
    .line 31
    iget v0, v0, Ljb;->b:I

    .line 32
    .line 33
    invoke-static {p0, v0, p1, p3, p2}, Lcdy;->s(IIIIZ)Lcdy;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    invoke-virtual {p4, p0}, Lbqr;->t(Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_1
    iget p0, v0, Ljb;->a:I

    .line 42
    .line 43
    iget v0, v0, Ljb;->b:I

    .line 44
    .line 45
    invoke-static {p1, p3, p0, v0, p2}, Lcdy;->s(IIIIZ)Lcdy;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    invoke-virtual {p4, p0}, Lbqr;->t(Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    :goto_0
    return-void
.end method

.method public final cl(Landroid/support/v7/widget/RecyclerView;)V
    .locals 0

    .line 1
    iget-object p1, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 2
    .line 3
    invoke-virtual {p1}, Ljc;->f()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 7
    .line 8
    invoke-virtual {p0}, Ljc;->e()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final cm(Landroid/graphics/Rect;II)V
    .locals 4

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/GridLayoutManager;->c:[I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-super {p0, p1, p2, p3}, Landroid/support/v7/widget/LinearLayoutManager;->cm(Landroid/graphics/Rect;II)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-virtual {p0}, Lkd;->aJ()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    invoke-virtual {p0}, Lkd;->aK()I

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    add-int/2addr v0, v1

    .line 17
    invoke-virtual {p0}, Lkd;->aM()I

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    invoke-virtual {p0}, Lkd;->aH()I

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    add-int/2addr v1, v2

    .line 26
    iget v2, p0, Landroid/support/v7/widget/GridLayoutManager;->k:I

    .line 27
    .line 28
    const/4 v3, 0x1

    .line 29
    if-ne v2, v3, :cond_1

    .line 30
    .line 31
    invoke-virtual {p1}, Landroid/graphics/Rect;->height()I

    .line 32
    .line 33
    .line 34
    move-result p1

    .line 35
    add-int/2addr p1, v1

    .line 36
    invoke-virtual {p0}, Lkd;->aF()I

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    invoke-static {p3, p1, v1}, Landroid/support/v7/widget/GridLayoutManager;->az(III)I

    .line 41
    .line 42
    .line 43
    move-result p1

    .line 44
    iget-object p3, p0, Landroid/support/v7/widget/GridLayoutManager;->c:[I

    .line 45
    .line 46
    array-length v1, p3

    .line 47
    add-int/lit8 v1, v1, -0x1

    .line 48
    .line 49
    aget p3, p3, v1

    .line 50
    .line 51
    add-int/2addr p3, v0

    .line 52
    invoke-virtual {p0}, Lkd;->aG()I

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    invoke-static {p2, p3, v0}, Landroid/support/v7/widget/GridLayoutManager;->az(III)I

    .line 57
    .line 58
    .line 59
    move-result p2

    .line 60
    goto :goto_0

    .line 61
    :cond_1
    invoke-virtual {p1}, Landroid/graphics/Rect;->width()I

    .line 62
    .line 63
    .line 64
    move-result p1

    .line 65
    add-int/2addr p1, v0

    .line 66
    invoke-virtual {p0}, Lkd;->aG()I

    .line 67
    .line 68
    .line 69
    move-result v0

    .line 70
    invoke-static {p2, p1, v0}, Landroid/support/v7/widget/GridLayoutManager;->az(III)I

    .line 71
    .line 72
    .line 73
    move-result p2

    .line 74
    iget-object p1, p0, Landroid/support/v7/widget/GridLayoutManager;->c:[I

    .line 75
    .line 76
    array-length v0, p1

    .line 77
    add-int/lit8 v0, v0, -0x1

    .line 78
    .line 79
    aget p1, p1, v0

    .line 80
    .line 81
    add-int/2addr p1, v1

    .line 82
    invoke-virtual {p0}, Lkd;->aF()I

    .line 83
    .line 84
    .line 85
    move-result v0

    .line 86
    invoke-static {p3, p1, v0}, Landroid/support/v7/widget/GridLayoutManager;->az(III)I

    .line 87
    .line 88
    .line 89
    move-result p1

    .line 90
    :goto_0
    invoke-virtual {p0, p2, p1}, Lkd;->bo(II)V

    .line 91
    .line 92
    .line 93
    return-void
.end method

.method public final d(Lkr;)I
    .locals 1

    .line 1
    iget-boolean v0, p0, Landroid/support/v7/widget/GridLayoutManager;->J:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0, p1}, Landroid/support/v7/widget/GridLayoutManager;->bP(Lkr;)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-super {p0, p1}, Landroid/support/v7/widget/LinearLayoutManager;->K(Lkr;)I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    :goto_0
    return p0
.end method

.method final g(II)I
    .locals 2

    .line 1
    iget v0, p0, Landroid/support/v7/widget/GridLayoutManager;->k:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-ne v0, v1, :cond_0

    .line 5
    .line 6
    invoke-virtual {p0}, Landroid/support/v7/widget/LinearLayoutManager;->aq()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget-object v0, p0, Landroid/support/v7/widget/GridLayoutManager;->c:[I

    .line 13
    .line 14
    iget p0, p0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 15
    .line 16
    sub-int/2addr p0, p1

    .line 17
    aget p1, v0, p0

    .line 18
    .line 19
    sub-int/2addr p0, p2

    .line 20
    aget p0, v0, p0

    .line 21
    .line 22
    sub-int/2addr p1, p0

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    iget-object p0, p0, Landroid/support/v7/widget/GridLayoutManager;->c:[I

    .line 25
    .line 26
    add-int/2addr p2, p1

    .line 27
    aget p2, p0, p2

    .line 28
    .line 29
    aget p0, p0, p1

    .line 30
    .line 31
    sub-int p1, p2, p0

    .line 32
    .line 33
    :goto_0
    return p1
.end method

.method public final h(ILkj;Lkr;)I
    .locals 0

    .line 1
    invoke-direct {p0}, Landroid/support/v7/widget/GridLayoutManager;->cd()V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Landroid/support/v7/widget/GridLayoutManager;->ca()V

    .line 5
    .line 6
    .line 7
    invoke-super {p0, p1, p2, p3}, Landroid/support/v7/widget/LinearLayoutManager;->h(ILkj;Lkr;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final i(ILkj;Lkr;)I
    .locals 0

    .line 1
    invoke-direct {p0}, Landroid/support/v7/widget/GridLayoutManager;->cd()V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Landroid/support/v7/widget/GridLayoutManager;->ca()V

    .line 5
    .line 6
    .line 7
    invoke-super {p0, p1, p2, p3}, Landroid/support/v7/widget/LinearLayoutManager;->i(ILkj;Lkr;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final j()Lke;
    .locals 2

    .line 1
    iget p0, p0, Landroid/support/v7/widget/GridLayoutManager;->k:I

    .line 2
    .line 3
    const/4 v0, -0x2

    .line 4
    const/4 v1, -0x1

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    new-instance p0, Ljb;

    .line 8
    .line 9
    invoke-direct {p0, v0, v1}, Ljb;-><init>(II)V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    new-instance p0, Ljb;

    .line 14
    .line 15
    invoke-direct {p0, v1, v0}, Ljb;-><init>(II)V

    .line 16
    .line 17
    .line 18
    :goto_0
    return-object p0
.end method

.method public final l(Landroid/content/Context;Landroid/util/AttributeSet;)Lke;
    .locals 0

    .line 1
    new-instance p0, Ljb;

    .line 2
    .line 3
    invoke-direct {p0, p1, p2}, Ljb;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    .line 4
    .line 5
    .line 6
    return-object p0
.end method

.method public final m(Lkj;Lkr;ZZ)Landroid/view/View;
    .locals 9

    .line 1
    invoke-virtual {p0}, Lkd;->aA()I

    .line 2
    .line 3
    .line 4
    move-result p3

    .line 5
    if-eqz p4, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lkd;->aA()I

    .line 8
    .line 9
    .line 10
    move-result p3

    .line 11
    const/4 p4, -0x1

    .line 12
    add-int/2addr p3, p4

    .line 13
    move v0, p4

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p4, 0x1

    .line 16
    const/4 v0, 0x0

    .line 17
    move v8, p4

    .line 18
    move p4, p3

    .line 19
    move p3, v0

    .line 20
    move v0, v8

    .line 21
    :goto_0
    invoke-virtual {p2}, Lkr;->a()I

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    invoke-virtual {p0}, Landroid/support/v7/widget/LinearLayoutManager;->ad()V

    .line 26
    .line 27
    .line 28
    iget-object v2, p0, Landroid/support/v7/widget/GridLayoutManager;->l:Ljs;

    .line 29
    .line 30
    invoke-virtual {v2}, Ljs;->j()I

    .line 31
    .line 32
    .line 33
    move-result v2

    .line 34
    iget-object v3, p0, Landroid/support/v7/widget/GridLayoutManager;->l:Ljs;

    .line 35
    .line 36
    invoke-virtual {v3}, Ljs;->f()I

    .line 37
    .line 38
    .line 39
    move-result v3

    .line 40
    const/4 v4, 0x0

    .line 41
    move-object v5, v4

    .line 42
    :goto_1
    if-eq p3, p4, :cond_4

    .line 43
    .line 44
    invoke-virtual {p0, p3}, Lkd;->aP(I)Landroid/view/View;

    .line 45
    .line 46
    .line 47
    move-result-object v6

    .line 48
    invoke-static {v6}, Landroid/support/v7/widget/GridLayoutManager;->bz(Landroid/view/View;)I

    .line 49
    .line 50
    .line 51
    move-result v7

    .line 52
    if-ltz v7, :cond_3

    .line 53
    .line 54
    if-ge v7, v1, :cond_3

    .line 55
    .line 56
    invoke-direct {p0, p1, p2, v7}, Landroid/support/v7/widget/GridLayoutManager;->bT(Lkj;Lkr;I)I

    .line 57
    .line 58
    .line 59
    move-result v7

    .line 60
    if-nez v7, :cond_3

    .line 61
    .line 62
    invoke-virtual {v6}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 63
    .line 64
    .line 65
    move-result-object v7

    .line 66
    check-cast v7, Lke;

    .line 67
    .line 68
    invoke-virtual {v7}, Lke;->c()Z

    .line 69
    .line 70
    .line 71
    move-result v7

    .line 72
    if-eqz v7, :cond_1

    .line 73
    .line 74
    if-nez v5, :cond_3

    .line 75
    .line 76
    move-object v5, v6

    .line 77
    goto :goto_2

    .line 78
    :cond_1
    iget-object v7, p0, Landroid/support/v7/widget/GridLayoutManager;->l:Ljs;

    .line 79
    .line 80
    invoke-virtual {v7, v6}, Ljs;->d(Landroid/view/View;)I

    .line 81
    .line 82
    .line 83
    move-result v7

    .line 84
    if-ge v7, v3, :cond_2

    .line 85
    .line 86
    iget-object v7, p0, Landroid/support/v7/widget/GridLayoutManager;->l:Ljs;

    .line 87
    .line 88
    invoke-virtual {v7, v6}, Ljs;->a(Landroid/view/View;)I

    .line 89
    .line 90
    .line 91
    move-result v7

    .line 92
    if-lt v7, v2, :cond_2

    .line 93
    .line 94
    move-object v4, v6

    .line 95
    goto :goto_3

    .line 96
    :cond_2
    if-nez v4, :cond_3

    .line 97
    .line 98
    move-object v4, v6

    .line 99
    :cond_3
    :goto_2
    add-int/2addr p3, v0

    .line 100
    goto :goto_1

    .line 101
    :cond_4
    if-nez v4, :cond_5

    .line 102
    .line 103
    move-object v4, v5

    .line 104
    :cond_5
    :goto_3
    return-object v4
.end method

.method public final p(Lkj;Lkr;Lji;Ljh;)V
    .locals 18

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
    move-object/from16 v3, p3

    .line 8
    .line 9
    move-object/from16 v4, p4

    .line 10
    .line 11
    iget-object v5, v0, Landroid/support/v7/widget/GridLayoutManager;->l:Ljs;

    .line 12
    .line 13
    invoke-virtual {v5}, Ljs;->i()I

    .line 14
    .line 15
    .line 16
    move-result v5

    .line 17
    invoke-virtual {v0}, Lkd;->aA()I

    .line 18
    .line 19
    .line 20
    move-result v6

    .line 21
    if-lez v6, :cond_0

    .line 22
    .line 23
    iget-object v6, v0, Landroid/support/v7/widget/GridLayoutManager;->c:[I

    .line 24
    .line 25
    iget v8, v0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 26
    .line 27
    aget v6, v6, v8

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    const/4 v6, 0x0

    .line 31
    :goto_0
    const/high16 v8, 0x40000000    # 2.0f

    .line 32
    .line 33
    const/4 v9, 0x1

    .line 34
    if-eq v5, v8, :cond_1

    .line 35
    .line 36
    move v10, v9

    .line 37
    goto :goto_1

    .line 38
    :cond_1
    const/4 v10, 0x0

    .line 39
    :goto_1
    if-eqz v10, :cond_2

    .line 40
    .line 41
    invoke-direct {v0}, Landroid/support/v7/widget/GridLayoutManager;->cd()V

    .line 42
    .line 43
    .line 44
    :cond_2
    iget v11, v3, Lji;->e:I

    .line 45
    .line 46
    iget v12, v0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 47
    .line 48
    if-eq v11, v9, :cond_3

    .line 49
    .line 50
    iget v12, v3, Lji;->d:I

    .line 51
    .line 52
    invoke-direct {v0, v1, v2, v12}, Landroid/support/v7/widget/GridLayoutManager;->bT(Lkj;Lkr;I)I

    .line 53
    .line 54
    .line 55
    move-result v12

    .line 56
    iget v13, v3, Lji;->d:I

    .line 57
    .line 58
    invoke-direct {v0, v1, v2, v13}, Landroid/support/v7/widget/GridLayoutManager;->bU(Lkj;Lkr;I)I

    .line 59
    .line 60
    .line 61
    move-result v13

    .line 62
    add-int/2addr v12, v13

    .line 63
    :cond_3
    const/4 v13, 0x0

    .line 64
    :goto_2
    iget v14, v0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 65
    .line 66
    if-ge v13, v14, :cond_5

    .line 67
    .line 68
    invoke-virtual {v3, v2}, Lji;->c(Lkr;)Z

    .line 69
    .line 70
    .line 71
    move-result v14

    .line 72
    if-eqz v14, :cond_5

    .line 73
    .line 74
    if-lez v12, :cond_5

    .line 75
    .line 76
    iget v14, v3, Lji;->d:I

    .line 77
    .line 78
    invoke-direct {v0, v1, v2, v14}, Landroid/support/v7/widget/GridLayoutManager;->bU(Lkj;Lkr;I)I

    .line 79
    .line 80
    .line 81
    move-result v15

    .line 82
    iget v8, v0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 83
    .line 84
    if-gt v15, v8, :cond_4

    .line 85
    .line 86
    sub-int/2addr v12, v15

    .line 87
    if-ltz v12, :cond_5

    .line 88
    .line 89
    invoke-virtual {v3, v1}, Lji;->a(Lkj;)Landroid/view/View;

    .line 90
    .line 91
    .line 92
    move-result-object v8

    .line 93
    if-eqz v8, :cond_5

    .line 94
    .line 95
    iget-object v14, v0, Landroid/support/v7/widget/GridLayoutManager;->d:[Landroid/view/View;

    .line 96
    .line 97
    aput-object v8, v14, v13

    .line 98
    .line 99
    add-int/lit8 v13, v13, 0x1

    .line 100
    .line 101
    goto :goto_2

    .line 102
    :cond_4
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 103
    .line 104
    new-instance v2, Ljava/lang/StringBuilder;

    .line 105
    .line 106
    const-string v3, "Item at position "

    .line 107
    .line 108
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    invoke-virtual {v2, v14}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 112
    .line 113
    .line 114
    const-string v3, " requires "

    .line 115
    .line 116
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 117
    .line 118
    .line 119
    invoke-virtual {v2, v15}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 120
    .line 121
    .line 122
    const-string v3, " spans but GridLayoutManager has only "

    .line 123
    .line 124
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 125
    .line 126
    .line 127
    iget v0, v0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 128
    .line 129
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 130
    .line 131
    .line 132
    const-string v0, " spans."

    .line 133
    .line 134
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 135
    .line 136
    .line 137
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 138
    .line 139
    .line 140
    move-result-object v0

    .line 141
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    throw v1

    .line 145
    :cond_5
    if-eqz v13, :cond_1b

    .line 146
    .line 147
    if-ne v11, v9, :cond_6

    .line 148
    .line 149
    move v15, v9

    .line 150
    move v14, v13

    .line 151
    const/4 v12, 0x0

    .line 152
    goto :goto_3

    .line 153
    :cond_6
    add-int/lit8 v12, v13, -0x1

    .line 154
    .line 155
    const/4 v14, -0x1

    .line 156
    const/4 v15, -0x1

    .line 157
    :goto_3
    const/4 v7, 0x0

    .line 158
    :goto_4
    if-eq v12, v14, :cond_7

    .line 159
    .line 160
    iget-object v8, v0, Landroid/support/v7/widget/GridLayoutManager;->d:[Landroid/view/View;

    .line 161
    .line 162
    aget-object v8, v8, v12

    .line 163
    .line 164
    invoke-virtual {v8}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 165
    .line 166
    .line 167
    move-result-object v16

    .line 168
    move-object/from16 v9, v16

    .line 169
    .line 170
    check-cast v9, Ljb;

    .line 171
    .line 172
    invoke-static {v8}, Landroid/support/v7/widget/GridLayoutManager;->bz(Landroid/view/View;)I

    .line 173
    .line 174
    .line 175
    move-result v8

    .line 176
    invoke-direct {v0, v1, v2, v8}, Landroid/support/v7/widget/GridLayoutManager;->bU(Lkj;Lkr;I)I

    .line 177
    .line 178
    .line 179
    move-result v8

    .line 180
    iput v8, v9, Ljb;->b:I

    .line 181
    .line 182
    iput v7, v9, Ljb;->a:I

    .line 183
    .line 184
    add-int/2addr v7, v8

    .line 185
    add-int/2addr v12, v15

    .line 186
    goto :goto_4

    .line 187
    :cond_7
    const/4 v1, 0x0

    .line 188
    const/4 v2, 0x0

    .line 189
    const/4 v7, 0x0

    .line 190
    :goto_5
    if-ge v2, v13, :cond_d

    .line 191
    .line 192
    iget-object v8, v0, Landroid/support/v7/widget/GridLayoutManager;->d:[Landroid/view/View;

    .line 193
    .line 194
    aget-object v8, v8, v2

    .line 195
    .line 196
    iget-object v9, v3, Lji;->l:Ljava/util/List;

    .line 197
    .line 198
    if-nez v9, :cond_9

    .line 199
    .line 200
    const/4 v9, 0x1

    .line 201
    if-ne v11, v9, :cond_8

    .line 202
    .line 203
    const/4 v12, -0x1

    .line 204
    const/4 v14, 0x0

    .line 205
    invoke-super {v0, v8, v12, v14}, Lkd;->aR(Landroid/view/View;IZ)V

    .line 206
    .line 207
    .line 208
    goto :goto_6

    .line 209
    :cond_8
    const/4 v14, 0x0

    .line 210
    invoke-super {v0, v8, v14, v14}, Lkd;->aR(Landroid/view/View;IZ)V

    .line 211
    .line 212
    .line 213
    goto :goto_6

    .line 214
    :cond_9
    const/4 v9, 0x1

    .line 215
    const/4 v12, -0x1

    .line 216
    const/4 v14, 0x0

    .line 217
    if-ne v11, v9, :cond_a

    .line 218
    .line 219
    invoke-super {v0, v8, v12, v9}, Lkd;->aR(Landroid/view/View;IZ)V

    .line 220
    .line 221
    .line 222
    goto :goto_6

    .line 223
    :cond_a
    invoke-super {v0, v8, v14, v9}, Lkd;->aR(Landroid/view/View;IZ)V

    .line 224
    .line 225
    .line 226
    :goto_6
    iget-object v9, v0, Landroid/support/v7/widget/GridLayoutManager;->h:Landroid/graphics/Rect;

    .line 227
    .line 228
    invoke-virtual {v0, v8, v9}, Lkd;->aS(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 229
    .line 230
    .line 231
    invoke-direct {v0, v8, v5, v14}, Landroid/support/v7/widget/GridLayoutManager;->cb(Landroid/view/View;IZ)V

    .line 232
    .line 233
    .line 234
    iget-object v9, v0, Landroid/support/v7/widget/GridLayoutManager;->l:Ljs;

    .line 235
    .line 236
    invoke-virtual {v9, v8}, Ljs;->b(Landroid/view/View;)I

    .line 237
    .line 238
    .line 239
    move-result v9

    .line 240
    if-le v9, v7, :cond_b

    .line 241
    .line 242
    move v7, v9

    .line 243
    :cond_b
    invoke-virtual {v8}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 244
    .line 245
    .line 246
    move-result-object v9

    .line 247
    check-cast v9, Ljb;

    .line 248
    .line 249
    iget-object v12, v0, Landroid/support/v7/widget/GridLayoutManager;->l:Ljs;

    .line 250
    .line 251
    invoke-virtual {v12, v8}, Ljs;->c(Landroid/view/View;)I

    .line 252
    .line 253
    .line 254
    move-result v8

    .line 255
    int-to-float v8, v8

    .line 256
    iget v9, v9, Ljb;->b:I

    .line 257
    .line 258
    int-to-float v9, v9

    .line 259
    div-float/2addr v8, v9

    .line 260
    cmpl-float v9, v8, v1

    .line 261
    .line 262
    if-lez v9, :cond_c

    .line 263
    .line 264
    move v1, v8

    .line 265
    :cond_c
    add-int/lit8 v2, v2, 0x1

    .line 266
    .line 267
    goto :goto_5

    .line 268
    :cond_d
    if-eqz v10, :cond_f

    .line 269
    .line 270
    iget v2, v0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 271
    .line 272
    int-to-float v2, v2

    .line 273
    mul-float/2addr v1, v2

    .line 274
    invoke-static {v1}, Ljava/lang/Math;->round(F)I

    .line 275
    .line 276
    .line 277
    move-result v1

    .line 278
    invoke-static {v1, v6}, Ljava/lang/Math;->max(II)I

    .line 279
    .line 280
    .line 281
    move-result v1

    .line 282
    invoke-direct {v0, v1}, Landroid/support/v7/widget/GridLayoutManager;->bZ(I)V

    .line 283
    .line 284
    .line 285
    const/4 v7, 0x0

    .line 286
    const/4 v14, 0x0

    .line 287
    :goto_7
    if-ge v14, v13, :cond_f

    .line 288
    .line 289
    iget-object v1, v0, Landroid/support/v7/widget/GridLayoutManager;->d:[Landroid/view/View;

    .line 290
    .line 291
    aget-object v1, v1, v14

    .line 292
    .line 293
    const/high16 v2, 0x40000000    # 2.0f

    .line 294
    .line 295
    const/4 v9, 0x1

    .line 296
    invoke-direct {v0, v1, v2, v9}, Landroid/support/v7/widget/GridLayoutManager;->cb(Landroid/view/View;IZ)V

    .line 297
    .line 298
    .line 299
    iget-object v2, v0, Landroid/support/v7/widget/GridLayoutManager;->l:Ljs;

    .line 300
    .line 301
    invoke-virtual {v2, v1}, Ljs;->b(Landroid/view/View;)I

    .line 302
    .line 303
    .line 304
    move-result v1

    .line 305
    if-le v1, v7, :cond_e

    .line 306
    .line 307
    move v7, v1

    .line 308
    :cond_e
    add-int/lit8 v14, v14, 0x1

    .line 309
    .line 310
    goto :goto_7

    .line 311
    :cond_f
    const/4 v14, 0x0

    .line 312
    :goto_8
    if-ge v14, v13, :cond_12

    .line 313
    .line 314
    iget-object v1, v0, Landroid/support/v7/widget/GridLayoutManager;->d:[Landroid/view/View;

    .line 315
    .line 316
    aget-object v1, v1, v14

    .line 317
    .line 318
    iget-object v2, v0, Landroid/support/v7/widget/GridLayoutManager;->l:Ljs;

    .line 319
    .line 320
    invoke-virtual {v2, v1}, Ljs;->b(Landroid/view/View;)I

    .line 321
    .line 322
    .line 323
    move-result v2

    .line 324
    if-eq v2, v7, :cond_11

    .line 325
    .line 326
    invoke-virtual {v1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 327
    .line 328
    .line 329
    move-result-object v2

    .line 330
    check-cast v2, Ljb;

    .line 331
    .line 332
    iget-object v5, v2, Ljb;->d:Landroid/graphics/Rect;

    .line 333
    .line 334
    iget v6, v5, Landroid/graphics/Rect;->top:I

    .line 335
    .line 336
    iget v8, v5, Landroid/graphics/Rect;->bottom:I

    .line 337
    .line 338
    add-int/2addr v6, v8

    .line 339
    iget v8, v2, Ljb;->topMargin:I

    .line 340
    .line 341
    add-int/2addr v6, v8

    .line 342
    iget v8, v2, Ljb;->bottomMargin:I

    .line 343
    .line 344
    add-int/2addr v6, v8

    .line 345
    iget v8, v5, Landroid/graphics/Rect;->left:I

    .line 346
    .line 347
    iget v5, v5, Landroid/graphics/Rect;->right:I

    .line 348
    .line 349
    add-int/2addr v8, v5

    .line 350
    iget v5, v2, Ljb;->leftMargin:I

    .line 351
    .line 352
    add-int/2addr v8, v5

    .line 353
    iget v5, v2, Ljb;->rightMargin:I

    .line 354
    .line 355
    add-int/2addr v8, v5

    .line 356
    iget v5, v2, Ljb;->a:I

    .line 357
    .line 358
    iget v9, v2, Ljb;->b:I

    .line 359
    .line 360
    invoke-virtual {v0, v5, v9}, Landroid/support/v7/widget/GridLayoutManager;->g(II)I

    .line 361
    .line 362
    .line 363
    move-result v5

    .line 364
    iget v9, v0, Landroid/support/v7/widget/GridLayoutManager;->k:I

    .line 365
    .line 366
    const/4 v10, 0x1

    .line 367
    if-ne v9, v10, :cond_10

    .line 368
    .line 369
    iget v2, v2, Ljb;->width:I

    .line 370
    .line 371
    const/4 v9, 0x0

    .line 372
    const/high16 v11, 0x40000000    # 2.0f

    .line 373
    .line 374
    invoke-static {v5, v11, v8, v2, v9}, Landroid/support/v7/widget/GridLayoutManager;->aB(IIIIZ)I

    .line 375
    .line 376
    .line 377
    move-result v2

    .line 378
    sub-int v5, v7, v6

    .line 379
    .line 380
    invoke-static {v5, v11}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 381
    .line 382
    .line 383
    move-result v5

    .line 384
    goto :goto_9

    .line 385
    :cond_10
    const/4 v9, 0x0

    .line 386
    const/high16 v11, 0x40000000    # 2.0f

    .line 387
    .line 388
    sub-int v8, v7, v8

    .line 389
    .line 390
    invoke-static {v8, v11}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 391
    .line 392
    .line 393
    move-result v8

    .line 394
    iget v2, v2, Ljb;->height:I

    .line 395
    .line 396
    invoke-static {v5, v11, v6, v2, v9}, Landroid/support/v7/widget/GridLayoutManager;->aB(IIIIZ)I

    .line 397
    .line 398
    .line 399
    move-result v5

    .line 400
    move v2, v8

    .line 401
    :goto_9
    invoke-direct {v0, v1, v2, v5, v10}, Landroid/support/v7/widget/GridLayoutManager;->cc(Landroid/view/View;IIZ)V

    .line 402
    .line 403
    .line 404
    :cond_11
    add-int/lit8 v14, v14, 0x1

    .line 405
    .line 406
    goto :goto_8

    .line 407
    :cond_12
    const/4 v9, 0x0

    .line 408
    const/4 v10, 0x1

    .line 409
    iput v7, v4, Ljh;->a:I

    .line 410
    .line 411
    iget v1, v0, Landroid/support/v7/widget/GridLayoutManager;->k:I

    .line 412
    .line 413
    if-ne v1, v10, :cond_14

    .line 414
    .line 415
    iget v1, v3, Lji;->f:I

    .line 416
    .line 417
    const/4 v12, -0x1

    .line 418
    if-ne v1, v12, :cond_13

    .line 419
    .line 420
    iget v14, v3, Lji;->b:I

    .line 421
    .line 422
    sub-int v1, v14, v7

    .line 423
    .line 424
    move v2, v14

    .line 425
    move v14, v1

    .line 426
    move v1, v2

    .line 427
    goto :goto_a

    .line 428
    :cond_13
    iget v14, v3, Lji;->b:I

    .line 429
    .line 430
    add-int v1, v14, v7

    .line 431
    .line 432
    :goto_a
    move v2, v9

    .line 433
    move v3, v2

    .line 434
    goto :goto_c

    .line 435
    :cond_14
    const/4 v12, -0x1

    .line 436
    iget v1, v3, Lji;->f:I

    .line 437
    .line 438
    if-ne v1, v12, :cond_15

    .line 439
    .line 440
    iget v14, v3, Lji;->b:I

    .line 441
    .line 442
    sub-int v1, v14, v7

    .line 443
    .line 444
    move v2, v1

    .line 445
    move v1, v9

    .line 446
    move v3, v14

    .line 447
    goto :goto_b

    .line 448
    :cond_15
    iget v14, v3, Lji;->b:I

    .line 449
    .line 450
    add-int v1, v14, v7

    .line 451
    .line 452
    move v3, v1

    .line 453
    move v1, v9

    .line 454
    move v2, v14

    .line 455
    :goto_b
    move v14, v1

    .line 456
    :goto_c
    move v7, v9

    .line 457
    :goto_d
    iget-object v5, v0, Landroid/support/v7/widget/GridLayoutManager;->d:[Landroid/view/View;

    .line 458
    .line 459
    if-ge v7, v13, :cond_1a

    .line 460
    .line 461
    aget-object v5, v5, v7

    .line 462
    .line 463
    invoke-virtual {v5}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 464
    .line 465
    .line 466
    move-result-object v6

    .line 467
    check-cast v6, Ljb;

    .line 468
    .line 469
    iget v8, v0, Landroid/support/v7/widget/GridLayoutManager;->k:I

    .line 470
    .line 471
    const/4 v9, 0x1

    .line 472
    if-ne v8, v9, :cond_17

    .line 473
    .line 474
    invoke-virtual {v0}, Landroid/support/v7/widget/LinearLayoutManager;->aq()Z

    .line 475
    .line 476
    .line 477
    move-result v2

    .line 478
    if-eqz v2, :cond_16

    .line 479
    .line 480
    invoke-virtual {v0}, Lkd;->aJ()I

    .line 481
    .line 482
    .line 483
    move-result v2

    .line 484
    iget-object v3, v0, Landroid/support/v7/widget/GridLayoutManager;->c:[I

    .line 485
    .line 486
    iget v8, v0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 487
    .line 488
    iget v9, v6, Ljb;->a:I

    .line 489
    .line 490
    sub-int/2addr v8, v9

    .line 491
    aget v3, v3, v8

    .line 492
    .line 493
    add-int/2addr v2, v3

    .line 494
    iget-object v3, v0, Landroid/support/v7/widget/GridLayoutManager;->l:Ljs;

    .line 495
    .line 496
    invoke-virtual {v3, v5}, Ljs;->c(Landroid/view/View;)I

    .line 497
    .line 498
    .line 499
    move-result v3

    .line 500
    sub-int v3, v2, v3

    .line 501
    .line 502
    move/from16 v17, v3

    .line 503
    .line 504
    move v3, v2

    .line 505
    move/from16 v2, v17

    .line 506
    .line 507
    goto :goto_e

    .line 508
    :cond_16
    invoke-virtual {v0}, Lkd;->aJ()I

    .line 509
    .line 510
    .line 511
    move-result v2

    .line 512
    iget-object v3, v0, Landroid/support/v7/widget/GridLayoutManager;->c:[I

    .line 513
    .line 514
    iget v8, v6, Ljb;->a:I

    .line 515
    .line 516
    aget v3, v3, v8

    .line 517
    .line 518
    add-int/2addr v2, v3

    .line 519
    iget-object v3, v0, Landroid/support/v7/widget/GridLayoutManager;->l:Ljs;

    .line 520
    .line 521
    invoke-virtual {v3, v5}, Ljs;->c(Landroid/view/View;)I

    .line 522
    .line 523
    .line 524
    move-result v3

    .line 525
    add-int/2addr v3, v2

    .line 526
    goto :goto_e

    .line 527
    :cond_17
    invoke-virtual {v0}, Lkd;->aM()I

    .line 528
    .line 529
    .line 530
    move-result v1

    .line 531
    iget-object v8, v0, Landroid/support/v7/widget/GridLayoutManager;->c:[I

    .line 532
    .line 533
    iget v9, v6, Ljb;->a:I

    .line 534
    .line 535
    aget v8, v8, v9

    .line 536
    .line 537
    add-int/2addr v1, v8

    .line 538
    iget-object v8, v0, Landroid/support/v7/widget/GridLayoutManager;->l:Ljs;

    .line 539
    .line 540
    invoke-virtual {v8, v5}, Ljs;->c(Landroid/view/View;)I

    .line 541
    .line 542
    .line 543
    move-result v8

    .line 544
    add-int/2addr v8, v1

    .line 545
    move v14, v1

    .line 546
    move v1, v8

    .line 547
    :goto_e
    invoke-static {v5, v2, v14, v3, v1}, Landroid/support/v7/widget/GridLayoutManager;->bE(Landroid/view/View;IIII)V

    .line 548
    .line 549
    .line 550
    invoke-virtual {v6}, Lke;->c()Z

    .line 551
    .line 552
    .line 553
    move-result v8

    .line 554
    if-nez v8, :cond_18

    .line 555
    .line 556
    invoke-virtual {v6}, Lke;->b()Z

    .line 557
    .line 558
    .line 559
    move-result v6

    .line 560
    if-eqz v6, :cond_19

    .line 561
    .line 562
    :cond_18
    const/4 v9, 0x1

    .line 563
    iput-boolean v9, v4, Ljh;->c:Z

    .line 564
    .line 565
    :cond_19
    iget-boolean v6, v4, Ljh;->d:Z

    .line 566
    .line 567
    invoke-virtual {v5}, Landroid/view/View;->hasFocusable()Z

    .line 568
    .line 569
    .line 570
    move-result v5

    .line 571
    or-int/2addr v6, v5

    .line 572
    iput-boolean v6, v4, Ljh;->d:Z

    .line 573
    .line 574
    add-int/lit8 v7, v7, 0x1

    .line 575
    .line 576
    goto :goto_d

    .line 577
    :cond_1a
    const/4 v0, 0x0

    .line 578
    invoke-static {v5, v0}, Ljava/util/Arrays;->fill([Ljava/lang/Object;Ljava/lang/Object;)V

    .line 579
    .line 580
    .line 581
    goto :goto_f

    .line 582
    :cond_1b
    iput-boolean v9, v4, Ljh;->b:Z

    .line 583
    .line 584
    :goto_f
    return-void
.end method

.method public final q(Lkj;Lkr;Ljg;I)V
    .locals 4

    .line 1
    invoke-direct {p0}, Landroid/support/v7/widget/GridLayoutManager;->cd()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p2}, Lkr;->a()I

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-lez v0, :cond_2

    .line 9
    .line 10
    iget-boolean v0, p2, Lkr;->g:Z

    .line 11
    .line 12
    if-nez v0, :cond_2

    .line 13
    .line 14
    iget v0, p3, Ljg;->b:I

    .line 15
    .line 16
    invoke-direct {p0, p1, p2, v0}, Landroid/support/v7/widget/GridLayoutManager;->bT(Lkj;Lkr;I)I

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    const/4 v1, 0x1

    .line 21
    if-ne p4, v1, :cond_0

    .line 22
    .line 23
    :goto_0
    if-lez v0, :cond_2

    .line 24
    .line 25
    iget p4, p3, Ljg;->b:I

    .line 26
    .line 27
    if-lez p4, :cond_2

    .line 28
    .line 29
    add-int/lit8 p4, p4, -0x1

    .line 30
    .line 31
    iput p4, p3, Ljg;->b:I

    .line 32
    .line 33
    invoke-direct {p0, p1, p2, p4}, Landroid/support/v7/widget/GridLayoutManager;->bT(Lkj;Lkr;I)I

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    goto :goto_0

    .line 38
    :cond_0
    invoke-virtual {p2}, Lkr;->a()I

    .line 39
    .line 40
    .line 41
    move-result p4

    .line 42
    add-int/lit8 p4, p4, -0x1

    .line 43
    .line 44
    iget v1, p3, Ljg;->b:I

    .line 45
    .line 46
    :goto_1
    if-ge v1, p4, :cond_1

    .line 47
    .line 48
    add-int/lit8 v2, v1, 0x1

    .line 49
    .line 50
    invoke-direct {p0, p1, p2, v2}, Landroid/support/v7/widget/GridLayoutManager;->bT(Lkj;Lkr;I)I

    .line 51
    .line 52
    .line 53
    move-result v3

    .line 54
    if-le v3, v0, :cond_1

    .line 55
    .line 56
    move v1, v2

    .line 57
    move v0, v3

    .line 58
    goto :goto_1

    .line 59
    :cond_1
    iput v1, p3, Ljg;->b:I

    .line 60
    .line 61
    :cond_2
    invoke-direct {p0}, Landroid/support/v7/widget/GridLayoutManager;->ca()V

    .line 62
    .line 63
    .line 64
    return-void
.end method

.method public final t(Landroid/support/v7/widget/RecyclerView;II)V
    .locals 0

    .line 1
    iget-object p1, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 2
    .line 3
    invoke-virtual {p1}, Ljc;->f()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 7
    .line 8
    invoke-virtual {p0}, Ljc;->e()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final v(Landroid/support/v7/widget/RecyclerView;II)V
    .locals 0

    .line 1
    iget-object p1, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 2
    .line 3
    invoke-virtual {p1}, Ljc;->f()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 7
    .line 8
    invoke-virtual {p0}, Ljc;->e()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final w(Landroid/support/v7/widget/RecyclerView;IILjava/lang/Object;)V
    .locals 0

    .line 1
    iget-object p1, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 2
    .line 3
    invoke-virtual {p1}, Ljc;->f()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 7
    .line 8
    invoke-virtual {p0}, Ljc;->e()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final x(Lkj;Lkr;)V
    .locals 6

    .line 1
    iget-boolean v0, p2, Lkr;->g:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lkd;->aA()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const/4 v1, 0x0

    .line 10
    :goto_0
    if-ge v1, v0, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0, v1}, Lkd;->aP(I)Landroid/view/View;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    invoke-virtual {v2}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    check-cast v2, Ljb;

    .line 21
    .line 22
    invoke-virtual {v2}, Lke;->a()I

    .line 23
    .line 24
    .line 25
    move-result v3

    .line 26
    iget-object v4, p0, Landroid/support/v7/widget/GridLayoutManager;->e:Landroid/util/SparseIntArray;

    .line 27
    .line 28
    iget v5, v2, Ljb;->b:I

    .line 29
    .line 30
    invoke-virtual {v4, v3, v5}, Landroid/util/SparseIntArray;->put(II)V

    .line 31
    .line 32
    .line 33
    iget-object v4, p0, Landroid/support/v7/widget/GridLayoutManager;->f:Landroid/util/SparseIntArray;

    .line 34
    .line 35
    iget v2, v2, Ljb;->a:I

    .line 36
    .line 37
    invoke-virtual {v4, v3, v2}, Landroid/util/SparseIntArray;->put(II)V

    .line 38
    .line 39
    .line 40
    add-int/lit8 v1, v1, 0x1

    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_0
    invoke-super {p0, p1, p2}, Landroid/support/v7/widget/LinearLayoutManager;->ag(Lkj;Lkr;)V

    .line 44
    .line 45
    .line 46
    iget-object p1, p0, Landroid/support/v7/widget/GridLayoutManager;->e:Landroid/util/SparseIntArray;

    .line 47
    .line 48
    invoke-virtual {p1}, Landroid/util/SparseIntArray;->clear()V

    .line 49
    .line 50
    .line 51
    iget-object p0, p0, Landroid/support/v7/widget/GridLayoutManager;->f:Landroid/util/SparseIntArray;

    .line 52
    .line 53
    invoke-virtual {p0}, Landroid/util/SparseIntArray;->clear()V

    .line 54
    .line 55
    .line 56
    return-void
.end method

.method public final y(Lkr;)V
    .locals 2

    .line 1
    invoke-super {p0, p1}, Landroid/support/v7/widget/LinearLayoutManager;->y(Lkr;)V

    .line 2
    .line 3
    .line 4
    const/4 p1, 0x0

    .line 5
    iput-boolean p1, p0, Landroid/support/v7/widget/GridLayoutManager;->a:Z

    .line 6
    .line 7
    iget p1, p0, Landroid/support/v7/widget/GridLayoutManager;->K:I

    .line 8
    .line 9
    const/4 v0, -0x1

    .line 10
    if-eq p1, v0, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0, p1}, Lkd;->Z(I)Landroid/view/View;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    if-eqz p1, :cond_0

    .line 17
    .line 18
    const/high16 v1, 0x4000000

    .line 19
    .line 20
    invoke-virtual {p1, v1}, Landroid/view/View;->sendAccessibilityEvent(I)V

    .line 21
    .line 22
    .line 23
    iput v0, p0, Landroid/support/v7/widget/GridLayoutManager;->K:I

    .line 24
    .line 25
    :cond_0
    return-void
.end method
