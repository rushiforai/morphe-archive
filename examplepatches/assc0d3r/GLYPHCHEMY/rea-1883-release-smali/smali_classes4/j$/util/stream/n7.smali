.class public abstract Lj$/util/stream/n7;
.super Lj$/util/stream/c;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Ljava/lang/Iterable;
.implements Lj$/lang/a;


# instance fields
.field public e:Ljava/lang/Object;

.field public f:[Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 15
    invoke-direct {p0}, Lj$/util/stream/c;-><init>()V

    const/16 v0, 0x10

    .line 16
    invoke-virtual {p0, v0}, Lj$/util/stream/n7;->newArray(I)Ljava/lang/Object;

    move-result-object v0

    iput-object v0, p0, Lj$/util/stream/n7;->e:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(I)V
    .locals 1

    .line 1
    invoke-direct {p0, p1}, Lj$/util/stream/c;-><init>(I)V

    .line 2
    .line 3
    .line 4
    const/4 p1, 0x1

    .line 5
    iget v0, p0, Lj$/util/stream/c;->a:I

    .line 6
    .line 7
    shl-int/2addr p1, v0

    .line 8
    invoke-virtual {p0, p1}, Lj$/util/stream/n7;->newArray(I)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    iput-object p1, p0, Lj$/util/stream/n7;->e:Ljava/lang/Object;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final A()V
    .locals 6

    .line 1
    iget v0, p0, Lj$/util/stream/c;->b:I

    .line 2
    .line 3
    iget-object v1, p0, Lj$/util/stream/n7;->e:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-virtual {p0, v1}, Lj$/util/stream/n7;->w(Ljava/lang/Object;)I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-ne v0, v1, :cond_4

    .line 10
    .line 11
    iget-object v0, p0, Lj$/util/stream/n7;->f:[Ljava/lang/Object;

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    if-nez v0, :cond_0

    .line 15
    .line 16
    invoke-virtual {p0}, Lj$/util/stream/n7;->z()[Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    iput-object v0, p0, Lj$/util/stream/n7;->f:[Ljava/lang/Object;

    .line 21
    .line 22
    const/16 v2, 0x8

    .line 23
    .line 24
    new-array v2, v2, [J

    .line 25
    .line 26
    iput-object v2, p0, Lj$/util/stream/c;->d:[J

    .line 27
    .line 28
    iget-object v2, p0, Lj$/util/stream/n7;->e:Ljava/lang/Object;

    .line 29
    .line 30
    aput-object v2, v0, v1

    .line 31
    .line 32
    :cond_0
    iget v2, p0, Lj$/util/stream/c;->c:I

    .line 33
    .line 34
    add-int/lit8 v3, v2, 0x1

    .line 35
    .line 36
    array-length v4, v0

    .line 37
    if-ge v3, v4, :cond_1

    .line 38
    .line 39
    aget-object v3, v0, v3

    .line 40
    .line 41
    if-nez v3, :cond_3

    .line 42
    .line 43
    :cond_1
    if-nez v2, :cond_2

    .line 44
    .line 45
    iget-object v0, p0, Lj$/util/stream/n7;->e:Ljava/lang/Object;

    .line 46
    .line 47
    invoke-virtual {p0, v0}, Lj$/util/stream/n7;->w(Ljava/lang/Object;)I

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    int-to-long v2, v0

    .line 52
    goto :goto_0

    .line 53
    :cond_2
    iget-object v3, p0, Lj$/util/stream/c;->d:[J

    .line 54
    .line 55
    aget-wide v4, v3, v2

    .line 56
    .line 57
    aget-object v0, v0, v2

    .line 58
    .line 59
    invoke-virtual {p0, v0}, Lj$/util/stream/n7;->w(Ljava/lang/Object;)I

    .line 60
    .line 61
    .line 62
    move-result v0

    .line 63
    int-to-long v2, v0

    .line 64
    add-long/2addr v2, v4

    .line 65
    :goto_0
    const-wide/16 v4, 0x1

    .line 66
    .line 67
    add-long/2addr v2, v4

    .line 68
    invoke-virtual {p0, v2, v3}, Lj$/util/stream/n7;->y(J)V

    .line 69
    .line 70
    .line 71
    :cond_3
    iput v1, p0, Lj$/util/stream/c;->b:I

    .line 72
    .line 73
    iget v0, p0, Lj$/util/stream/c;->c:I

    .line 74
    .line 75
    add-int/lit8 v0, v0, 0x1

    .line 76
    .line 77
    iput v0, p0, Lj$/util/stream/c;->c:I

    .line 78
    .line 79
    iget-object v1, p0, Lj$/util/stream/n7;->f:[Ljava/lang/Object;

    .line 80
    .line 81
    aget-object v0, v1, v0

    .line 82
    .line 83
    iput-object v0, p0, Lj$/util/stream/n7;->e:Ljava/lang/Object;

    .line 84
    .line 85
    :cond_4
    return-void
.end method

.method public b()Ljava/lang/Object;
    .locals 4

    .line 1
    invoke-virtual {p0}, Lj$/util/stream/c;->count()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    const-wide/32 v2, 0x7ffffff7

    .line 6
    .line 7
    .line 8
    cmp-long v2, v0, v2

    .line 9
    .line 10
    if-gez v2, :cond_0

    .line 11
    .line 12
    long-to-int v0, v0

    .line 13
    invoke-virtual {p0, v0}, Lj$/util/stream/n7;->newArray(I)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    const/4 v1, 0x0

    .line 18
    invoke-virtual {p0, v1, v0}, Lj$/util/stream/n7;->h(ILjava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const-string p0, "Stream size exceeds max array size"

    .line 23
    .line 24
    invoke-static {p0}, Lj$/time/f;->b(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    const/4 v0, 0x0

    .line 28
    :goto_0
    return-object v0
.end method

.method public final clear()V
    .locals 2

    .line 1
    iget-object v0, p0, Lj$/util/stream/n7;->f:[Ljava/lang/Object;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    aget-object v0, v0, v1

    .line 7
    .line 8
    iput-object v0, p0, Lj$/util/stream/n7;->e:Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    iput-object v0, p0, Lj$/util/stream/n7;->f:[Ljava/lang/Object;

    .line 12
    .line 13
    iput-object v0, p0, Lj$/util/stream/c;->d:[J

    .line 14
    .line 15
    :cond_0
    iput v1, p0, Lj$/util/stream/c;->b:I

    .line 16
    .line 17
    iput v1, p0, Lj$/util/stream/c;->c:I

    .line 18
    .line 19
    return-void
.end method

.method public h(ILjava/lang/Object;)V
    .locals 6

    .line 1
    int-to-long v0, p1

    .line 2
    invoke-virtual {p0}, Lj$/util/stream/c;->count()J

    .line 3
    .line 4
    .line 5
    move-result-wide v2

    .line 6
    add-long/2addr v2, v0

    .line 7
    invoke-virtual {p0, p2}, Lj$/util/stream/n7;->w(Ljava/lang/Object;)I

    .line 8
    .line 9
    .line 10
    move-result v4

    .line 11
    int-to-long v4, v4

    .line 12
    cmp-long v4, v2, v4

    .line 13
    .line 14
    if-gtz v4, :cond_3

    .line 15
    .line 16
    cmp-long v0, v2, v0

    .line 17
    .line 18
    if-ltz v0, :cond_3

    .line 19
    .line 20
    iget v0, p0, Lj$/util/stream/c;->c:I

    .line 21
    .line 22
    const/4 v1, 0x0

    .line 23
    if-nez v0, :cond_0

    .line 24
    .line 25
    iget-object v0, p0, Lj$/util/stream/n7;->e:Ljava/lang/Object;

    .line 26
    .line 27
    iget p0, p0, Lj$/util/stream/c;->b:I

    .line 28
    .line 29
    invoke-static {v0, v1, p2, p1, p0}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 30
    .line 31
    .line 32
    goto :goto_1

    .line 33
    :cond_0
    move v0, v1

    .line 34
    :goto_0
    iget v2, p0, Lj$/util/stream/c;->c:I

    .line 35
    .line 36
    if-ge v0, v2, :cond_1

    .line 37
    .line 38
    iget-object v2, p0, Lj$/util/stream/n7;->f:[Ljava/lang/Object;

    .line 39
    .line 40
    aget-object v2, v2, v0

    .line 41
    .line 42
    invoke-virtual {p0, v2}, Lj$/util/stream/n7;->w(Ljava/lang/Object;)I

    .line 43
    .line 44
    .line 45
    move-result v3

    .line 46
    invoke-static {v2, v1, p2, p1, v3}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 47
    .line 48
    .line 49
    iget-object v2, p0, Lj$/util/stream/n7;->f:[Ljava/lang/Object;

    .line 50
    .line 51
    aget-object v2, v2, v0

    .line 52
    .line 53
    invoke-virtual {p0, v2}, Lj$/util/stream/n7;->w(Ljava/lang/Object;)I

    .line 54
    .line 55
    .line 56
    move-result v2

    .line 57
    add-int/2addr p1, v2

    .line 58
    add-int/lit8 v0, v0, 0x1

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_1
    iget v0, p0, Lj$/util/stream/c;->b:I

    .line 62
    .line 63
    if-lez v0, :cond_2

    .line 64
    .line 65
    iget-object p0, p0, Lj$/util/stream/n7;->e:Ljava/lang/Object;

    .line 66
    .line 67
    invoke-static {p0, v1, p2, p1, v0}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 68
    .line 69
    .line 70
    :cond_2
    :goto_1
    return-void

    .line 71
    :cond_3
    new-instance p0, Ljava/lang/IndexOutOfBoundsException;

    .line 72
    .line 73
    const-string p1, "does not fit"

    .line 74
    .line 75
    invoke-direct {p0, p1}, Ljava/lang/IndexOutOfBoundsException;-><init>(Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    throw p0
.end method

.method public i(Ljava/lang/Object;)V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    :goto_0
    iget v2, p0, Lj$/util/stream/c;->c:I

    .line 4
    .line 5
    if-ge v1, v2, :cond_0

    .line 6
    .line 7
    iget-object v2, p0, Lj$/util/stream/n7;->f:[Ljava/lang/Object;

    .line 8
    .line 9
    aget-object v2, v2, v1

    .line 10
    .line 11
    invoke-virtual {p0, v2}, Lj$/util/stream/n7;->w(Ljava/lang/Object;)I

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    invoke-virtual {p0, v2, v0, v3, p1}, Lj$/util/stream/n7;->v(Ljava/lang/Object;IILjava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    add-int/lit8 v1, v1, 0x1

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    iget-object v1, p0, Lj$/util/stream/n7;->e:Ljava/lang/Object;

    .line 22
    .line 23
    iget v2, p0, Lj$/util/stream/c;->b:I

    .line 24
    .line 25
    invoke-virtual {p0, v1, v0, v2, p1}, Lj$/util/stream/n7;->v(Ljava/lang/Object;IILjava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    return-void
.end method

.method public newArray(I)Ljava/lang/Object;
    .locals 0

    .line 1
    new-array p0, p1, [D

    .line 2
    .line 3
    return-object p0
.end method

.method public abstract v(Ljava/lang/Object;IILjava/lang/Object;)V
.end method

.method public w(Ljava/lang/Object;)I
    .locals 0

    .line 1
    check-cast p1, [D

    .line 2
    .line 3
    array-length p0, p1

    .line 4
    return p0
.end method

.method public final x(J)I
    .locals 6

    .line 1
    iget v0, p0, Lj$/util/stream/c;->c:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    iget p0, p0, Lj$/util/stream/c;->b:I

    .line 7
    .line 8
    int-to-long v2, p0

    .line 9
    cmp-long p0, p1, v2

    .line 10
    .line 11
    if-ltz p0, :cond_1

    .line 12
    .line 13
    new-instance p0, Ljava/lang/IndexOutOfBoundsException;

    .line 14
    .line 15
    invoke-static {p1, p2}, Ljava/lang/Long;->toString(J)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    invoke-direct {p0, p1}, Ljava/lang/IndexOutOfBoundsException;-><init>(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    throw p0

    .line 23
    :cond_0
    invoke-virtual {p0}, Lj$/util/stream/c;->count()J

    .line 24
    .line 25
    .line 26
    move-result-wide v2

    .line 27
    cmp-long v0, p1, v2

    .line 28
    .line 29
    if-gez v0, :cond_4

    .line 30
    .line 31
    :goto_0
    iget v0, p0, Lj$/util/stream/c;->c:I

    .line 32
    .line 33
    if-gt v1, v0, :cond_3

    .line 34
    .line 35
    iget-object v0, p0, Lj$/util/stream/c;->d:[J

    .line 36
    .line 37
    aget-wide v2, v0, v1

    .line 38
    .line 39
    iget-object v0, p0, Lj$/util/stream/n7;->f:[Ljava/lang/Object;

    .line 40
    .line 41
    aget-object v0, v0, v1

    .line 42
    .line 43
    invoke-virtual {p0, v0}, Lj$/util/stream/n7;->w(Ljava/lang/Object;)I

    .line 44
    .line 45
    .line 46
    move-result v0

    .line 47
    int-to-long v4, v0

    .line 48
    add-long/2addr v2, v4

    .line 49
    cmp-long v0, p1, v2

    .line 50
    .line 51
    if-gez v0, :cond_2

    .line 52
    .line 53
    :cond_1
    return v1

    .line 54
    :cond_2
    add-int/lit8 v1, v1, 0x1

    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_3
    new-instance p0, Ljava/lang/IndexOutOfBoundsException;

    .line 58
    .line 59
    invoke-static {p1, p2}, Ljava/lang/Long;->toString(J)Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object p1

    .line 63
    invoke-direct {p0, p1}, Ljava/lang/IndexOutOfBoundsException;-><init>(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    throw p0

    .line 67
    :cond_4
    new-instance p0, Ljava/lang/IndexOutOfBoundsException;

    .line 68
    .line 69
    invoke-static {p1, p2}, Ljava/lang/Long;->toString(J)Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object p1

    .line 73
    invoke-direct {p0, p1}, Ljava/lang/IndexOutOfBoundsException;-><init>(Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    throw p0
.end method

.method public final y(J)V
    .locals 11

    .line 1
    iget v0, p0, Lj$/util/stream/c;->c:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lj$/util/stream/n7;->e:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Lj$/util/stream/n7;->w(Ljava/lang/Object;)I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    int-to-long v0, v0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    iget-object v1, p0, Lj$/util/stream/c;->d:[J

    .line 14
    .line 15
    aget-wide v2, v1, v0

    .line 16
    .line 17
    iget-object v1, p0, Lj$/util/stream/n7;->f:[Ljava/lang/Object;

    .line 18
    .line 19
    aget-object v0, v1, v0

    .line 20
    .line 21
    invoke-virtual {p0, v0}, Lj$/util/stream/n7;->w(Ljava/lang/Object;)I

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    int-to-long v0, v0

    .line 26
    add-long/2addr v0, v2

    .line 27
    :goto_0
    cmp-long v2, p1, v0

    .line 28
    .line 29
    if-lez v2, :cond_4

    .line 30
    .line 31
    iget-object v2, p0, Lj$/util/stream/n7;->f:[Ljava/lang/Object;

    .line 32
    .line 33
    if-nez v2, :cond_1

    .line 34
    .line 35
    invoke-virtual {p0}, Lj$/util/stream/n7;->z()[Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    iput-object v2, p0, Lj$/util/stream/n7;->f:[Ljava/lang/Object;

    .line 40
    .line 41
    const/16 v3, 0x8

    .line 42
    .line 43
    new-array v3, v3, [J

    .line 44
    .line 45
    iput-object v3, p0, Lj$/util/stream/c;->d:[J

    .line 46
    .line 47
    const/4 v3, 0x0

    .line 48
    iget-object v4, p0, Lj$/util/stream/n7;->e:Ljava/lang/Object;

    .line 49
    .line 50
    aput-object v4, v2, v3

    .line 51
    .line 52
    :cond_1
    iget v2, p0, Lj$/util/stream/c;->c:I

    .line 53
    .line 54
    const/4 v3, 0x1

    .line 55
    add-int/2addr v2, v3

    .line 56
    :goto_1
    cmp-long v4, p1, v0

    .line 57
    .line 58
    if-lez v4, :cond_4

    .line 59
    .line 60
    iget-object v4, p0, Lj$/util/stream/n7;->f:[Ljava/lang/Object;

    .line 61
    .line 62
    array-length v5, v4

    .line 63
    if-lt v2, v5, :cond_2

    .line 64
    .line 65
    shl-int/lit8 v5, v5, 0x1

    .line 66
    .line 67
    invoke-static {v4, v5}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object v4

    .line 71
    iput-object v4, p0, Lj$/util/stream/n7;->f:[Ljava/lang/Object;

    .line 72
    .line 73
    iget-object v4, p0, Lj$/util/stream/c;->d:[J

    .line 74
    .line 75
    invoke-static {v4, v5}, Ljava/util/Arrays;->copyOf([JI)[J

    .line 76
    .line 77
    .line 78
    move-result-object v4

    .line 79
    iput-object v4, p0, Lj$/util/stream/c;->d:[J

    .line 80
    .line 81
    :cond_2
    iget v4, p0, Lj$/util/stream/c;->a:I

    .line 82
    .line 83
    if-eqz v2, :cond_3

    .line 84
    .line 85
    if-eq v2, v3, :cond_3

    .line 86
    .line 87
    add-int/2addr v4, v2

    .line 88
    sub-int/2addr v4, v3

    .line 89
    const/16 v5, 0x1e

    .line 90
    .line 91
    invoke-static {v4, v5}, Ljava/lang/Math;->min(II)I

    .line 92
    .line 93
    .line 94
    move-result v4

    .line 95
    :cond_3
    shl-int v4, v3, v4

    .line 96
    .line 97
    iget-object v5, p0, Lj$/util/stream/n7;->f:[Ljava/lang/Object;

    .line 98
    .line 99
    invoke-virtual {p0, v4}, Lj$/util/stream/n7;->newArray(I)Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object v6

    .line 103
    aput-object v6, v5, v2

    .line 104
    .line 105
    iget-object v5, p0, Lj$/util/stream/c;->d:[J

    .line 106
    .line 107
    add-int/lit8 v6, v2, -0x1

    .line 108
    .line 109
    aget-wide v7, v5, v6

    .line 110
    .line 111
    iget-object v9, p0, Lj$/util/stream/n7;->f:[Ljava/lang/Object;

    .line 112
    .line 113
    aget-object v6, v9, v6

    .line 114
    .line 115
    invoke-virtual {p0, v6}, Lj$/util/stream/n7;->w(Ljava/lang/Object;)I

    .line 116
    .line 117
    .line 118
    move-result v6

    .line 119
    int-to-long v9, v6

    .line 120
    add-long/2addr v7, v9

    .line 121
    aput-wide v7, v5, v2

    .line 122
    .line 123
    int-to-long v4, v4

    .line 124
    add-long/2addr v0, v4

    .line 125
    add-int/lit8 v2, v2, 0x1

    .line 126
    .line 127
    goto :goto_1

    .line 128
    :cond_4
    return-void
.end method

.method public z()[Ljava/lang/Object;
    .locals 0

    .line 1
    const/16 p0, 0x8

    .line 2
    .line 3
    new-array p0, p0, [[D

    .line 4
    .line 5
    return-object p0
.end method
