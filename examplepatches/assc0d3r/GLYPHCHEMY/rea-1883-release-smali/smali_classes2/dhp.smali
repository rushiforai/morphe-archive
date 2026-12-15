.class public final Ldhp;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:[F

.field public final b:[I


# direct methods
.method public constructor <init>([F[I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ldhp;->a:[F

    .line 5
    .line 6
    iput-object p2, p0, Ldhp;->b:[I

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a([F)Ldhp;
    .locals 10

    .line 1
    array-length v0, p1

    .line 2
    new-array v1, v0, [I

    .line 3
    .line 4
    const/4 v2, 0x0

    .line 5
    move v3, v2

    .line 6
    :goto_0
    if-ge v3, v0, :cond_3

    .line 7
    .line 8
    aget v4, p1, v3

    .line 9
    .line 10
    iget-object v5, p0, Ldhp;->a:[F

    .line 11
    .line 12
    invoke-static {v5, v4}, Ljava/util/Arrays;->binarySearch([FF)I

    .line 13
    .line 14
    .line 15
    move-result v6

    .line 16
    if-ltz v6, :cond_0

    .line 17
    .line 18
    iget-object v4, p0, Ldhp;->b:[I

    .line 19
    .line 20
    aget v4, v4, v6

    .line 21
    .line 22
    goto :goto_1

    .line 23
    :cond_0
    add-int/lit8 v6, v6, 0x1

    .line 24
    .line 25
    neg-int v6, v6

    .line 26
    iget-object v7, p0, Ldhp;->b:[I

    .line 27
    .line 28
    if-nez v6, :cond_1

    .line 29
    .line 30
    aget v4, v7, v2

    .line 31
    .line 32
    goto :goto_1

    .line 33
    :cond_1
    array-length v8, v7

    .line 34
    add-int/lit8 v8, v8, -0x1

    .line 35
    .line 36
    if-ne v6, v8, :cond_2

    .line 37
    .line 38
    aget v4, v7, v8

    .line 39
    .line 40
    goto :goto_1

    .line 41
    :cond_2
    add-int/lit8 v8, v6, -0x1

    .line 42
    .line 43
    aget v9, v5, v8

    .line 44
    .line 45
    aget v5, v5, v6

    .line 46
    .line 47
    aget v8, v7, v8

    .line 48
    .line 49
    aget v6, v7, v6

    .line 50
    .line 51
    sub-float/2addr v4, v9

    .line 52
    sub-float/2addr v5, v9

    .line 53
    div-float/2addr v4, v5

    .line 54
    invoke-static {v4, v8, v6}, Lfhf;->am(FII)I

    .line 55
    .line 56
    .line 57
    move-result v4

    .line 58
    :goto_1
    aput v4, v1, v3

    .line 59
    .line 60
    add-int/lit8 v3, v3, 0x1

    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_3
    new-instance p0, Ldhp;

    .line 64
    .line 65
    invoke-direct {p0, p1, v1}, Ldhp;-><init>([F[I)V

    .line 66
    .line 67
    .line 68
    return-object p0
.end method

.method public final b(Ldhp;)V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    iget-object v1, p1, Ldhp;->b:[I

    .line 3
    .line 4
    array-length v2, v1

    .line 5
    if-ge v0, v2, :cond_0

    .line 6
    .line 7
    iget-object v2, p0, Ldhp;->a:[F

    .line 8
    .line 9
    iget-object v3, p1, Ldhp;->a:[F

    .line 10
    .line 11
    aget v3, v3, v0

    .line 12
    .line 13
    aput v3, v2, v0

    .line 14
    .line 15
    iget-object v2, p0, Ldhp;->b:[I

    .line 16
    .line 17
    aget v1, v1, v0

    .line 18
    .line 19
    aput v1, v2, v0

    .line 20
    .line 21
    add-int/lit8 v0, v0, 0x1

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    return-void
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 12
    .line 13
    .line 14
    move-result-object v3

    .line 15
    if-ne v2, v3, :cond_0

    .line 16
    .line 17
    check-cast p1, Ldhp;

    .line 18
    .line 19
    iget-object v2, p0, Ldhp;->a:[F

    .line 20
    .line 21
    iget-object v3, p1, Ldhp;->a:[F

    .line 22
    .line 23
    invoke-static {v2, v3}, Ljava/util/Arrays;->equals([F[F)Z

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    if-eqz v2, :cond_0

    .line 28
    .line 29
    iget-object p0, p0, Ldhp;->b:[I

    .line 30
    .line 31
    iget-object p1, p1, Ldhp;->b:[I

    .line 32
    .line 33
    invoke-static {p0, p1}, Ljava/util/Arrays;->equals([I[I)Z

    .line 34
    .line 35
    .line 36
    move-result p0

    .line 37
    if-nez p0, :cond_1

    .line 38
    .line 39
    :cond_0
    move v0, v1

    .line 40
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 1

    .line 1
    iget-object v0, p0, Ldhp;->a:[F

    .line 2
    .line 3
    invoke-static {v0}, Ljava/util/Arrays;->hashCode([F)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    mul-int/lit8 v0, v0, 0x1f

    .line 8
    .line 9
    iget-object p0, p0, Ldhp;->b:[I

    .line 10
    .line 11
    invoke-static {p0}, Ljava/util/Arrays;->hashCode([I)I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    add-int/2addr v0, p0

    .line 16
    return v0
.end method
