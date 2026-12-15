.class public abstract Ljc;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field final a:Landroid/util/SparseIntArray;

.field final b:Landroid/util/SparseIntArray;

.field public c:Z


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/util/SparseIntArray;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/util/SparseIntArray;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Ljc;->a:Landroid/util/SparseIntArray;

    .line 10
    .line 11
    new-instance v0, Landroid/util/SparseIntArray;

    .line 12
    .line 13
    invoke-direct {v0}, Landroid/util/SparseIntArray;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Ljc;->b:Landroid/util/SparseIntArray;

    .line 17
    .line 18
    const/4 v0, 0x0

    .line 19
    iput-boolean v0, p0, Ljc;->c:Z

    .line 20
    .line 21
    return-void
.end method


# virtual methods
.method public a(II)I
    .locals 5

    .line 1
    invoke-virtual {p0, p1}, Ljc;->b(I)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eq v0, p2, :cond_3

    .line 7
    .line 8
    move v2, v1

    .line 9
    move v3, v2

    .line 10
    :goto_0
    if-ge v2, p1, :cond_2

    .line 11
    .line 12
    invoke-virtual {p0, v2}, Ljc;->b(I)I

    .line 13
    .line 14
    .line 15
    move-result v4

    .line 16
    add-int/2addr v3, v4

    .line 17
    if-ne v3, p2, :cond_0

    .line 18
    .line 19
    move v3, v1

    .line 20
    goto :goto_1

    .line 21
    :cond_0
    if-le v3, p2, :cond_1

    .line 22
    .line 23
    move v3, v4

    .line 24
    :cond_1
    :goto_1
    add-int/lit8 v2, v2, 0x1

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_2
    add-int/2addr v0, v3

    .line 28
    if-gt v0, p2, :cond_3

    .line 29
    .line 30
    move v1, v3

    .line 31
    :cond_3
    return v1
.end method

.method public abstract b(I)I
.end method

.method public final c(II)I
    .locals 3

    .line 1
    iget-boolean v0, p0, Ljc;->c:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Ljc;->d(II)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object v0, p0, Ljc;->b:Landroid/util/SparseIntArray;

    .line 11
    .line 12
    const/4 v1, -0x1

    .line 13
    invoke-virtual {v0, p1, v1}, Landroid/util/SparseIntArray;->get(II)I

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    if-eq v2, v1, :cond_1

    .line 18
    .line 19
    move p0, v2

    .line 20
    goto :goto_0

    .line 21
    :cond_1
    invoke-virtual {p0, p1, p2}, Ljc;->d(II)I

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    invoke-virtual {v0, p1, p0}, Landroid/util/SparseIntArray;->put(II)V

    .line 26
    .line 27
    .line 28
    :goto_0
    return p0
.end method

.method public final d(II)I
    .locals 7

    .line 1
    iget-boolean v0, p0, Ljc;->c:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_3

    .line 5
    .line 6
    iget-object v0, p0, Ljc;->b:Landroid/util/SparseIntArray;

    .line 7
    .line 8
    invoke-virtual {v0}, Landroid/util/SparseIntArray;->size()I

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    const/4 v3, -0x1

    .line 13
    add-int/2addr v2, v3

    .line 14
    move v4, v1

    .line 15
    :goto_0
    if-gt v4, v2, :cond_1

    .line 16
    .line 17
    add-int v5, v4, v2

    .line 18
    .line 19
    ushr-int/lit8 v5, v5, 0x1

    .line 20
    .line 21
    invoke-virtual {v0, v5}, Landroid/util/SparseIntArray;->keyAt(I)I

    .line 22
    .line 23
    .line 24
    move-result v6

    .line 25
    if-ge v6, p1, :cond_0

    .line 26
    .line 27
    add-int/lit8 v4, v5, 0x1

    .line 28
    .line 29
    goto :goto_1

    .line 30
    :cond_0
    add-int/lit8 v5, v5, -0x1

    .line 31
    .line 32
    move v2, v5

    .line 33
    :goto_1
    goto :goto_0

    .line 34
    :cond_1
    add-int/2addr v4, v3

    .line 35
    if-ltz v4, :cond_2

    .line 36
    .line 37
    invoke-virtual {v0}, Landroid/util/SparseIntArray;->size()I

    .line 38
    .line 39
    .line 40
    move-result v2

    .line 41
    if-ge v4, v2, :cond_2

    .line 42
    .line 43
    invoke-virtual {v0, v4}, Landroid/util/SparseIntArray;->keyAt(I)I

    .line 44
    .line 45
    .line 46
    move-result v2

    .line 47
    goto :goto_2

    .line 48
    :cond_2
    move v2, v3

    .line 49
    :goto_2
    if-eq v2, v3, :cond_3

    .line 50
    .line 51
    invoke-virtual {v0, v2}, Landroid/util/SparseIntArray;->get(I)I

    .line 52
    .line 53
    .line 54
    move-result v0

    .line 55
    add-int/lit8 v3, v2, 0x1

    .line 56
    .line 57
    invoke-virtual {p0, v2, p2}, Ljc;->a(II)I

    .line 58
    .line 59
    .line 60
    move-result v4

    .line 61
    invoke-virtual {p0, v2}, Ljc;->b(I)I

    .line 62
    .line 63
    .line 64
    move-result v2

    .line 65
    add-int/2addr v4, v2

    .line 66
    if-ne v4, p2, :cond_4

    .line 67
    .line 68
    add-int/lit8 v0, v0, 0x1

    .line 69
    .line 70
    move v4, v1

    .line 71
    goto :goto_3

    .line 72
    :cond_3
    move v0, v1

    .line 73
    move v3, v0

    .line 74
    move v4, v3

    .line 75
    :cond_4
    :goto_3
    invoke-virtual {p0, p1}, Ljc;->b(I)I

    .line 76
    .line 77
    .line 78
    move-result v2

    .line 79
    :goto_4
    if-ge v3, p1, :cond_7

    .line 80
    .line 81
    invoke-virtual {p0, v3}, Ljc;->b(I)I

    .line 82
    .line 83
    .line 84
    move-result v5

    .line 85
    add-int/2addr v4, v5

    .line 86
    if-ne v4, p2, :cond_5

    .line 87
    .line 88
    add-int/lit8 v0, v0, 0x1

    .line 89
    .line 90
    move v4, v1

    .line 91
    goto :goto_5

    .line 92
    :cond_5
    if-le v4, p2, :cond_6

    .line 93
    .line 94
    add-int/lit8 v0, v0, 0x1

    .line 95
    .line 96
    move v4, v5

    .line 97
    :cond_6
    :goto_5
    add-int/lit8 v3, v3, 0x1

    .line 98
    .line 99
    goto :goto_4

    .line 100
    :cond_7
    add-int/2addr v4, v2

    .line 101
    if-le v4, p2, :cond_8

    .line 102
    .line 103
    add-int/lit8 v0, v0, 0x1

    .line 104
    .line 105
    :cond_8
    return v0
.end method

.method public final e()V
    .locals 0

    .line 1
    iget-object p0, p0, Ljc;->b:Landroid/util/SparseIntArray;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/util/SparseIntArray;->clear()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final f()V
    .locals 0

    .line 1
    iget-object p0, p0, Ljc;->a:Landroid/util/SparseIntArray;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/util/SparseIntArray;->clear()V

    .line 4
    .line 5
    .line 6
    return-void
.end method
