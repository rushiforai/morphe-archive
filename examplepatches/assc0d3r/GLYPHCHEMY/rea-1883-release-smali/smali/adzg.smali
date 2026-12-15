.class public final Ladzg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Cloneable;
.implements Ljava/nio/channels/ByteChannel;
.implements Ladzi;
.implements Ladzh;


# instance fields
.field public a:Laeaj;

.field public b:J


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final A(J)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final B(J)V
    .locals 6

    .line 1
    :goto_0
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    cmp-long v0, p1, v0

    .line 4
    .line 5
    if-lez v0, :cond_2

    .line 6
    .line 7
    iget-object v0, p0, Ladzg;->a:Laeaj;

    .line 8
    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    iget v1, v0, Laeaj;->c:I

    .line 12
    .line 13
    iget v2, v0, Laeaj;->b:I

    .line 14
    .line 15
    sub-int/2addr v1, v2

    .line 16
    int-to-long v1, v1

    .line 17
    invoke-static {p1, p2, v1, v2}, Ljava/lang/Math;->min(JJ)J

    .line 18
    .line 19
    .line 20
    move-result-wide v1

    .line 21
    long-to-int v1, v1

    .line 22
    iget-wide v2, p0, Ladzg;->b:J

    .line 23
    .line 24
    int-to-long v4, v1

    .line 25
    sub-long/2addr v2, v4

    .line 26
    iput-wide v2, p0, Ladzg;->b:J

    .line 27
    .line 28
    sub-long/2addr p1, v4

    .line 29
    iget v2, v0, Laeaj;->b:I

    .line 30
    .line 31
    add-int/2addr v2, v1

    .line 32
    iput v2, v0, Laeaj;->b:I

    .line 33
    .line 34
    iget v1, v0, Laeaj;->c:I

    .line 35
    .line 36
    if-ne v2, v1, :cond_0

    .line 37
    .line 38
    invoke-virtual {v0}, Laeaj;->a()Laeaj;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    iput-object v1, p0, Ladzg;->a:Laeaj;

    .line 43
    .line 44
    invoke-static {v0}, Laeak;->b(Laeaj;)V

    .line 45
    .line 46
    .line 47
    :cond_0
    goto :goto_0

    .line 48
    :cond_1
    new-instance p0, Ljava/io/EOFException;

    .line 49
    .line 50
    invoke-direct {p0}, Ljava/io/EOFException;-><init>()V

    .line 51
    .line 52
    .line 53
    throw p0

    .line 54
    :cond_2
    return-void
.end method

.method public final C()Z
    .locals 4

    .line 1
    iget-wide v0, p0, Ladzg;->b:J

    .line 2
    .line 3
    const-wide/16 v2, 0x0

    .line 4
    .line 5
    cmp-long p0, v0, v2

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

.method public final D(J)Z
    .locals 2

    .line 1
    iget-wide v0, p0, Ladzg;->b:J

    .line 2
    .line 3
    cmp-long p0, v0, p1

    .line 4
    .line 5
    if-ltz p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method

.method public final E()[B
    .locals 2

    .line 1
    iget-wide v0, p0, Ladzg;->b:J

    .line 2
    .line 3
    invoke-virtual {p0, v0, v1}, Ladzg;->F(J)[B

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final F(J)[B
    .locals 3

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    cmp-long v0, p1, v0

    .line 4
    .line 5
    if-ltz v0, :cond_3

    .line 6
    .line 7
    const-wide/32 v0, 0x7fffffff

    .line 8
    .line 9
    .line 10
    cmp-long v0, p1, v0

    .line 11
    .line 12
    if-gtz v0, :cond_3

    .line 13
    .line 14
    iget-wide v0, p0, Ladzg;->b:J

    .line 15
    .line 16
    cmp-long v0, v0, p1

    .line 17
    .line 18
    if-ltz v0, :cond_2

    .line 19
    .line 20
    long-to-int p1, p1

    .line 21
    new-array p2, p1, [B

    .line 22
    .line 23
    const/4 v0, 0x0

    .line 24
    :goto_0
    if-ge v0, p1, :cond_1

    .line 25
    .line 26
    sub-int v1, p1, v0

    .line 27
    .line 28
    invoke-virtual {p0, p2, v0, v1}, Ladzg;->e([BII)I

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    const/4 v2, -0x1

    .line 33
    if-eq v1, v2, :cond_0

    .line 34
    .line 35
    add-int/2addr v0, v1

    .line 36
    goto :goto_0

    .line 37
    :cond_0
    new-instance p0, Ljava/io/EOFException;

    .line 38
    .line 39
    invoke-direct {p0}, Ljava/io/EOFException;-><init>()V

    .line 40
    .line 41
    .line 42
    throw p0

    .line 43
    :cond_1
    return-object p2

    .line 44
    :cond_2
    new-instance p0, Ljava/io/EOFException;

    .line 45
    .line 46
    invoke-direct {p0}, Ljava/io/EOFException;-><init>()V

    .line 47
    .line 48
    .line 49
    throw p0

    .line 50
    :cond_3
    const-string p0, "byteCount: "

    .line 51
    .line 52
    invoke-static {p1, p2, p0}, La;->co(JLjava/lang/String;)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 57
    .line 58
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    throw p1
.end method

.method public final G(Ladzg;JJ)V
    .locals 6

    .line 1
    iget-wide v0, p0, Ladzg;->b:J

    .line 2
    .line 3
    move-wide v2, p2

    .line 4
    move-wide v4, p4

    .line 5
    invoke-static/range {v0 .. v5}, Ladzx;->k(JJJ)V

    .line 6
    .line 7
    .line 8
    const-wide/16 p2, 0x0

    .line 9
    .line 10
    cmp-long p4, v4, p2

    .line 11
    .line 12
    if-eqz p4, :cond_2

    .line 13
    .line 14
    iget-wide p4, p1, Ladzg;->b:J

    .line 15
    .line 16
    add-long/2addr p4, v4

    .line 17
    iput-wide p4, p1, Ladzg;->b:J

    .line 18
    .line 19
    iget-object p0, p0, Ladzg;->a:Laeaj;

    .line 20
    .line 21
    :goto_0
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    iget p4, p0, Laeaj;->c:I

    .line 25
    .line 26
    iget p5, p0, Laeaj;->b:I

    .line 27
    .line 28
    sub-int/2addr p4, p5

    .line 29
    int-to-long p4, p4

    .line 30
    cmp-long v0, v2, p4

    .line 31
    .line 32
    if-ltz v0, :cond_0

    .line 33
    .line 34
    iget-object p0, p0, Laeaj;->f:Laeaj;

    .line 35
    .line 36
    sub-long/2addr v2, p4

    .line 37
    goto :goto_0

    .line 38
    :cond_0
    move-wide p4, v4

    .line 39
    :goto_1
    cmp-long v0, p4, p2

    .line 40
    .line 41
    if-lez v0, :cond_2

    .line 42
    .line 43
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {p0}, Laeaj;->b()Laeaj;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    iget v1, v0, Laeaj;->b:I

    .line 51
    .line 52
    long-to-int v2, v2

    .line 53
    add-int/2addr v1, v2

    .line 54
    iput v1, v0, Laeaj;->b:I

    .line 55
    .line 56
    iget v2, v0, Laeaj;->c:I

    .line 57
    .line 58
    long-to-int v3, p4

    .line 59
    add-int/2addr v1, v3

    .line 60
    invoke-static {v1, v2}, Ljava/lang/Math;->min(II)I

    .line 61
    .line 62
    .line 63
    move-result v1

    .line 64
    iput v1, v0, Laeaj;->c:I

    .line 65
    .line 66
    iget-object v1, p1, Ladzg;->a:Laeaj;

    .line 67
    .line 68
    if-nez v1, :cond_1

    .line 69
    .line 70
    iput-object v0, v0, Laeaj;->g:Laeaj;

    .line 71
    .line 72
    iget-object v1, v0, Laeaj;->g:Laeaj;

    .line 73
    .line 74
    iput-object v1, v0, Laeaj;->f:Laeaj;

    .line 75
    .line 76
    iget-object v1, v0, Laeaj;->f:Laeaj;

    .line 77
    .line 78
    iput-object v1, p1, Ladzg;->a:Laeaj;

    .line 79
    .line 80
    goto :goto_2

    .line 81
    :cond_1
    iget-object v1, v1, Laeaj;->g:Laeaj;

    .line 82
    .line 83
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    invoke-virtual {v1, v0}, Laeaj;->d(Laeaj;)V

    .line 87
    .line 88
    .line 89
    :goto_2
    iget v1, v0, Laeaj;->c:I

    .line 90
    .line 91
    iget v0, v0, Laeaj;->b:I

    .line 92
    .line 93
    sub-int/2addr v1, v0

    .line 94
    int-to-long v0, v1

    .line 95
    sub-long/2addr p4, v0

    .line 96
    iget-object p0, p0, Laeaj;->f:Laeaj;

    .line 97
    .line 98
    move-wide v2, p2

    .line 99
    goto :goto_1

    .line 100
    :cond_2
    return-void
.end method

.method public final H(Ladzj;)Z
    .locals 3

    .line 1
    const-string v0, "bytes"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-wide/16 v0, 0x0

    .line 7
    .line 8
    invoke-virtual {p1}, Ladzj;->c()I

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    invoke-virtual {p0, v0, v1, p1, v2}, Ladzg;->I(JLadzj;I)Z

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    return p0
.end method

.method public final I(JLadzj;I)Z
    .locals 9

    .line 1
    const-string v0, "bytes"

    .line 2
    .line 3
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    if-ltz p4, :cond_1

    .line 8
    .line 9
    const-wide/16 v1, 0x0

    .line 10
    .line 11
    cmp-long v1, p1, v1

    .line 12
    .line 13
    if-ltz v1, :cond_1

    .line 14
    .line 15
    iget-wide v1, p0, Ladzg;->b:J

    .line 16
    .line 17
    int-to-long v3, p4

    .line 18
    add-long/2addr v3, p1

    .line 19
    cmp-long v1, v3, v1

    .line 20
    .line 21
    if-gtz v1, :cond_1

    .line 22
    .line 23
    invoke-virtual {p3}, Ladzj;->c()I

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    if-gt p4, v1, :cond_1

    .line 28
    .line 29
    const/4 v1, 0x1

    .line 30
    if-eqz p4, :cond_0

    .line 31
    .line 32
    const-wide/16 v2, 0x1

    .line 33
    .line 34
    add-long v6, p1, v2

    .line 35
    .line 36
    move-object v2, p0

    .line 37
    move-wide v4, p1

    .line 38
    move-object v3, p3

    .line 39
    move v8, p4

    .line 40
    invoke-static/range {v2 .. v8}, Laeas;->c(Ladzg;Ladzj;JJI)J

    .line 41
    .line 42
    .line 43
    move-result-wide p0

    .line 44
    const-wide/16 p2, -0x1

    .line 45
    .line 46
    cmp-long p0, p0, p2

    .line 47
    .line 48
    if-eqz p0, :cond_1

    .line 49
    .line 50
    :cond_0
    move v0, v1

    .line 51
    :cond_1
    return v0
.end method

.method public final J(Ladzj;)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "byteString"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-virtual {p1}, Ladzj;->c()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    invoke-virtual {p1, p0, v0}, Ladzj;->u(Ladzg;I)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final K([BII)V
    .locals 7

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "source"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    array-length v0, p1

    .line 9
    int-to-long v0, v0

    .line 10
    int-to-long v2, p2

    .line 11
    int-to-long v4, p3

    .line 12
    invoke-static/range {v0 .. v5}, Ladzx;->k(JJJ)V

    .line 13
    .line 14
    .line 15
    add-int/2addr p3, p2

    .line 16
    :goto_0
    if-ge p2, p3, :cond_1

    .line 17
    .line 18
    const/4 v0, 0x1

    .line 19
    invoke-virtual {p0, v0}, Ladzg;->w(I)Laeaj;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    iget v1, v0, Laeaj;->c:I

    .line 24
    .line 25
    rsub-int v1, v1, 0x2000

    .line 26
    .line 27
    sub-int v2, p3, p2

    .line 28
    .line 29
    invoke-static {v2, v1}, Ljava/lang/Math;->min(II)I

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    iget-object v2, v0, Laeaj;->a:[B

    .line 34
    .line 35
    iget v3, v0, Laeaj;->c:I

    .line 36
    .line 37
    add-int v6, p2, v1

    .line 38
    .line 39
    invoke-static {p1, v2, v3, p2, v6}, Lacsp;->x([B[BIII)V

    .line 40
    .line 41
    .line 42
    iget p2, v0, Laeaj;->c:I

    .line 43
    .line 44
    add-int/2addr p2, v1

    .line 45
    iput p2, v0, Laeaj;->c:I

    .line 46
    .line 47
    move p2, v6

    .line 48
    goto :goto_0

    .line 49
    :cond_1
    iget-wide p1, p0, Ladzg;->b:J

    .line 50
    .line 51
    add-long/2addr p1, v4

    .line 52
    iput-wide p1, p0, Ladzg;->b:J

    .line 53
    .line 54
    return-void
.end method

.method public final bridge synthetic L([BII)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2, p3}, Ladzg;->K([BII)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final M(Laeao;)V
    .locals 4

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "source"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    :goto_0
    const-wide/16 v0, 0x2000

    .line 9
    .line 10
    invoke-interface {p1, p0, v0, v1}, Laeao;->b(Ladzg;J)J

    .line 11
    .line 12
    .line 13
    move-result-wide v0

    .line 14
    const-wide/16 v2, -0x1

    .line 15
    .line 16
    cmp-long v0, v0, v2

    .line 17
    .line 18
    if-nez v0, :cond_1

    .line 19
    .line 20
    return-void

    .line 21
    :cond_1
    goto :goto_0
.end method

.method public final N(I)V
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-virtual {p0, v0}, Ladzg;->w(I)Laeaj;

    .line 3
    .line 4
    .line 5
    move-result-object v0

    .line 6
    iget-object v1, v0, Laeaj;->a:[B

    .line 7
    .line 8
    iget v2, v0, Laeaj;->c:I

    .line 9
    .line 10
    add-int/lit8 v3, v2, 0x1

    .line 11
    .line 12
    iput v3, v0, Laeaj;->c:I

    .line 13
    .line 14
    int-to-byte p1, p1

    .line 15
    aput-byte p1, v1, v2

    .line 16
    .line 17
    iget-wide v0, p0, Ladzg;->b:J

    .line 18
    .line 19
    const-wide/16 v2, 0x1

    .line 20
    .line 21
    add-long/2addr v0, v2

    .line 22
    iput-wide v0, p0, Ladzg;->b:J

    .line 23
    .line 24
    return-void
.end method

.method public final O(I)V
    .locals 6

    .line 1
    const/4 v0, 0x4

    .line 2
    invoke-virtual {p0, v0}, Ladzg;->w(I)Laeaj;

    .line 3
    .line 4
    .line 5
    move-result-object v1

    .line 6
    iget-object v2, v1, Laeaj;->a:[B

    .line 7
    .line 8
    iget v3, v1, Laeaj;->c:I

    .line 9
    .line 10
    add-int/lit8 v4, v3, 0x1

    .line 11
    .line 12
    shr-int/lit8 v5, p1, 0x18

    .line 13
    .line 14
    int-to-byte v5, v5

    .line 15
    aput-byte v5, v2, v3

    .line 16
    .line 17
    ushr-int/lit8 v5, p1, 0x10

    .line 18
    .line 19
    and-int/lit16 v5, v5, 0xff

    .line 20
    .line 21
    int-to-byte v5, v5

    .line 22
    aput-byte v5, v2, v4

    .line 23
    .line 24
    ushr-int/lit8 v4, p1, 0x8

    .line 25
    .line 26
    and-int/lit16 v4, v4, 0xff

    .line 27
    .line 28
    add-int/lit8 v5, v3, 0x2

    .line 29
    .line 30
    int-to-byte v4, v4

    .line 31
    aput-byte v4, v2, v5

    .line 32
    .line 33
    and-int/lit16 p1, p1, 0xff

    .line 34
    .line 35
    add-int/lit8 v4, v3, 0x3

    .line 36
    .line 37
    int-to-byte p1, p1

    .line 38
    aput-byte p1, v2, v4

    .line 39
    .line 40
    add-int/2addr v3, v0

    .line 41
    iput v3, v1, Laeaj;->c:I

    .line 42
    .line 43
    iget-wide v0, p0, Ladzg;->b:J

    .line 44
    .line 45
    const-wide/16 v2, 0x4

    .line 46
    .line 47
    add-long/2addr v0, v2

    .line 48
    iput-wide v0, p0, Ladzg;->b:J

    .line 49
    .line 50
    return-void
.end method

.method public final bridge synthetic P(I)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final bridge synthetic Q(I)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final R(Ljava/io/OutputStream;J)V
    .locals 7

    .line 1
    const-string v0, "out"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-wide v0, p0, Ladzg;->b:J

    .line 7
    .line 8
    const-wide/16 v2, 0x0

    .line 9
    .line 10
    move-wide v4, p2

    .line 11
    invoke-static/range {v0 .. v5}, Ladzx;->k(JJJ)V

    .line 12
    .line 13
    .line 14
    iget-object p2, p0, Ladzg;->a:Laeaj;

    .line 15
    .line 16
    move-object v0, p2

    .line 17
    move-wide p2, v4

    .line 18
    :goto_0
    const-wide/16 v1, 0x0

    .line 19
    .line 20
    cmp-long v1, p2, v1

    .line 21
    .line 22
    if-lez v1, :cond_1

    .line 23
    .line 24
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    iget v1, v0, Laeaj;->c:I

    .line 28
    .line 29
    iget v2, v0, Laeaj;->b:I

    .line 30
    .line 31
    sub-int/2addr v1, v2

    .line 32
    int-to-long v1, v1

    .line 33
    invoke-static {p2, p3, v1, v2}, Ljava/lang/Math;->min(JJ)J

    .line 34
    .line 35
    .line 36
    move-result-wide v1

    .line 37
    long-to-int v1, v1

    .line 38
    iget-object v2, v0, Laeaj;->a:[B

    .line 39
    .line 40
    iget v3, v0, Laeaj;->b:I

    .line 41
    .line 42
    invoke-virtual {p1, v2, v3, v1}, Ljava/io/OutputStream;->write([BII)V

    .line 43
    .line 44
    .line 45
    iget v2, v0, Laeaj;->b:I

    .line 46
    .line 47
    add-int/2addr v2, v1

    .line 48
    iput v2, v0, Laeaj;->b:I

    .line 49
    .line 50
    iget-wide v3, p0, Ladzg;->b:J

    .line 51
    .line 52
    int-to-long v5, v1

    .line 53
    sub-long/2addr v3, v5

    .line 54
    iput-wide v3, p0, Ladzg;->b:J

    .line 55
    .line 56
    iget v1, v0, Laeaj;->c:I

    .line 57
    .line 58
    sub-long/2addr p2, v5

    .line 59
    if-ne v2, v1, :cond_0

    .line 60
    .line 61
    invoke-virtual {v0}, Laeaj;->a()Laeaj;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    iput-object v1, p0, Ladzg;->a:Laeaj;

    .line 66
    .line 67
    invoke-static {v0}, Laeak;->b(Laeaj;)V

    .line 68
    .line 69
    .line 70
    move-object v0, v1

    .line 71
    :cond_0
    goto :goto_0

    .line 72
    :cond_1
    return-void
.end method

.method public final S(Ljava/lang/String;II)V
    .locals 9

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "string"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    if-ltz p2, :cond_b

    .line 9
    .line 10
    if-lt p3, p2, :cond_a

    .line 11
    .line 12
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-gt p3, v0, :cond_9

    .line 17
    .line 18
    :goto_0
    if-ge p2, p3, :cond_8

    .line 19
    .line 20
    add-int/lit8 v0, p2, 0x1

    .line 21
    .line 22
    invoke-virtual {p1, p2}, Ljava/lang/String;->charAt(I)C

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    const/16 v2, 0x80

    .line 27
    .line 28
    if-ge v1, v2, :cond_2

    .line 29
    .line 30
    int-to-byte v1, v1

    .line 31
    const/4 v3, 0x1

    .line 32
    invoke-virtual {p0, v3}, Ladzg;->w(I)Laeaj;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    iget-object v4, v3, Laeaj;->a:[B

    .line 37
    .line 38
    iget v5, v3, Laeaj;->c:I

    .line 39
    .line 40
    sub-int/2addr v5, p2

    .line 41
    rsub-int v6, v5, 0x2000

    .line 42
    .line 43
    invoke-static {p3, v6}, Ljava/lang/Math;->min(II)I

    .line 44
    .line 45
    .line 46
    move-result v6

    .line 47
    add-int/2addr p2, v5

    .line 48
    aput-byte v1, v4, p2

    .line 49
    .line 50
    :goto_1
    if-ge v0, v6, :cond_1

    .line 51
    .line 52
    invoke-virtual {p1, v0}, Ljava/lang/String;->charAt(I)C

    .line 53
    .line 54
    .line 55
    move-result p2

    .line 56
    if-ge p2, v2, :cond_1

    .line 57
    .line 58
    add-int/lit8 v1, v0, 0x1

    .line 59
    .line 60
    add-int/2addr v0, v5

    .line 61
    int-to-byte p2, p2

    .line 62
    aput-byte p2, v4, v0

    .line 63
    .line 64
    move v0, v1

    .line 65
    goto :goto_1

    .line 66
    :cond_1
    add-int/2addr v5, v0

    .line 67
    iget p2, v3, Laeaj;->c:I

    .line 68
    .line 69
    sub-int/2addr v5, p2

    .line 70
    add-int/2addr p2, v5

    .line 71
    iput p2, v3, Laeaj;->c:I

    .line 72
    .line 73
    iget-wide v1, p0, Ladzg;->b:J

    .line 74
    .line 75
    int-to-long v3, v5

    .line 76
    add-long/2addr v1, v3

    .line 77
    iput-wide v1, p0, Ladzg;->b:J

    .line 78
    .line 79
    goto/16 :goto_3

    .line 80
    .line 81
    :cond_2
    const/16 v3, 0x800

    .line 82
    .line 83
    if-ge v1, v3, :cond_3

    .line 84
    .line 85
    const/4 p2, 0x2

    .line 86
    invoke-virtual {p0, p2}, Ladzg;->w(I)Laeaj;

    .line 87
    .line 88
    .line 89
    move-result-object v3

    .line 90
    iget-object v4, v3, Laeaj;->a:[B

    .line 91
    .line 92
    iget v5, v3, Laeaj;->c:I

    .line 93
    .line 94
    shr-int/lit8 v6, v1, 0x6

    .line 95
    .line 96
    or-int/lit16 v6, v6, 0xc0

    .line 97
    .line 98
    int-to-byte v6, v6

    .line 99
    aput-byte v6, v4, v5

    .line 100
    .line 101
    add-int/lit8 v6, v5, 0x1

    .line 102
    .line 103
    and-int/lit8 v1, v1, 0x3f

    .line 104
    .line 105
    or-int/2addr v1, v2

    .line 106
    int-to-byte v1, v1

    .line 107
    aput-byte v1, v4, v6

    .line 108
    .line 109
    add-int/2addr v5, p2

    .line 110
    iput v5, v3, Laeaj;->c:I

    .line 111
    .line 112
    iget-wide v1, p0, Ladzg;->b:J

    .line 113
    .line 114
    const-wide/16 v3, 0x2

    .line 115
    .line 116
    add-long/2addr v1, v3

    .line 117
    iput-wide v1, p0, Ladzg;->b:J

    .line 118
    .line 119
    goto/16 :goto_3

    .line 120
    .line 121
    :cond_3
    const v3, 0xd800

    .line 122
    .line 123
    .line 124
    const v4, 0xe000

    .line 125
    .line 126
    .line 127
    const v5, 0xdc00

    .line 128
    .line 129
    .line 130
    const/16 v6, 0x3f

    .line 131
    .line 132
    if-lt v1, v3, :cond_6

    .line 133
    .line 134
    if-ge v1, v5, :cond_6

    .line 135
    .line 136
    if-ge v0, p3, :cond_4

    .line 137
    .line 138
    invoke-virtual {p1, v0}, Ljava/lang/String;->charAt(I)C

    .line 139
    .line 140
    .line 141
    move-result v3

    .line 142
    goto :goto_2

    .line 143
    :cond_4
    const/4 v3, 0x0

    .line 144
    :goto_2
    if-lt v3, v5, :cond_5

    .line 145
    .line 146
    if-ge v3, v4, :cond_5

    .line 147
    .line 148
    and-int/lit16 v1, v1, 0x3ff

    .line 149
    .line 150
    const/4 v0, 0x4

    .line 151
    invoke-virtual {p0, v0}, Ladzg;->w(I)Laeaj;

    .line 152
    .line 153
    .line 154
    move-result-object v4

    .line 155
    iget-object v5, v4, Laeaj;->a:[B

    .line 156
    .line 157
    iget v7, v4, Laeaj;->c:I

    .line 158
    .line 159
    shl-int/lit8 v1, v1, 0xa

    .line 160
    .line 161
    and-int/lit16 v3, v3, 0x3ff

    .line 162
    .line 163
    or-int/2addr v1, v3

    .line 164
    const/high16 v3, 0x10000

    .line 165
    .line 166
    add-int/2addr v1, v3

    .line 167
    shr-int/lit8 v3, v1, 0x12

    .line 168
    .line 169
    or-int/lit16 v3, v3, 0xf0

    .line 170
    .line 171
    int-to-byte v3, v3

    .line 172
    aput-byte v3, v5, v7

    .line 173
    .line 174
    add-int/lit8 v3, v7, 0x1

    .line 175
    .line 176
    shr-int/lit8 v8, v1, 0xc

    .line 177
    .line 178
    and-int/2addr v8, v6

    .line 179
    or-int/2addr v8, v2

    .line 180
    int-to-byte v8, v8

    .line 181
    aput-byte v8, v5, v3

    .line 182
    .line 183
    add-int/lit8 v3, v7, 0x2

    .line 184
    .line 185
    shr-int/lit8 v8, v1, 0x6

    .line 186
    .line 187
    and-int/2addr v8, v6

    .line 188
    or-int/2addr v8, v2

    .line 189
    int-to-byte v8, v8

    .line 190
    aput-byte v8, v5, v3

    .line 191
    .line 192
    add-int/lit8 v3, v7, 0x3

    .line 193
    .line 194
    and-int/2addr v1, v6

    .line 195
    or-int/2addr v1, v2

    .line 196
    int-to-byte v1, v1

    .line 197
    aput-byte v1, v5, v3

    .line 198
    .line 199
    add-int/2addr v7, v0

    .line 200
    iput v7, v4, Laeaj;->c:I

    .line 201
    .line 202
    iget-wide v0, p0, Ladzg;->b:J

    .line 203
    .line 204
    const-wide/16 v2, 0x4

    .line 205
    .line 206
    add-long/2addr v0, v2

    .line 207
    iput-wide v0, p0, Ladzg;->b:J

    .line 208
    .line 209
    add-int/lit8 p2, p2, 0x2

    .line 210
    .line 211
    goto :goto_4

    .line 212
    :cond_5
    invoke-virtual {p0, v6}, Ladzg;->N(I)V

    .line 213
    .line 214
    .line 215
    goto :goto_3

    .line 216
    :cond_6
    if-lt v1, v5, :cond_7

    .line 217
    .line 218
    if-ge v1, v4, :cond_7

    .line 219
    .line 220
    invoke-virtual {p0, v6}, Ladzg;->N(I)V

    .line 221
    .line 222
    .line 223
    goto :goto_3

    .line 224
    :cond_7
    const/4 p2, 0x3

    .line 225
    invoke-virtual {p0, p2}, Ladzg;->w(I)Laeaj;

    .line 226
    .line 227
    .line 228
    move-result-object v3

    .line 229
    iget-object v4, v3, Laeaj;->a:[B

    .line 230
    .line 231
    iget v5, v3, Laeaj;->c:I

    .line 232
    .line 233
    shr-int/lit8 v7, v1, 0xc

    .line 234
    .line 235
    or-int/lit16 v7, v7, 0xe0

    .line 236
    .line 237
    int-to-byte v7, v7

    .line 238
    aput-byte v7, v4, v5

    .line 239
    .line 240
    add-int/lit8 v7, v5, 0x1

    .line 241
    .line 242
    shr-int/lit8 v8, v1, 0x6

    .line 243
    .line 244
    and-int/2addr v8, v6

    .line 245
    or-int/2addr v8, v2

    .line 246
    int-to-byte v6, v8

    .line 247
    aput-byte v6, v4, v7

    .line 248
    .line 249
    add-int/lit8 v6, v5, 0x2

    .line 250
    .line 251
    and-int/lit8 v1, v1, 0x3f

    .line 252
    .line 253
    or-int/2addr v1, v2

    .line 254
    int-to-byte v1, v1

    .line 255
    aput-byte v1, v4, v6

    .line 256
    .line 257
    add-int/2addr v5, p2

    .line 258
    iput v5, v3, Laeaj;->c:I

    .line 259
    .line 260
    iget-wide v1, p0, Ladzg;->b:J

    .line 261
    .line 262
    const-wide/16 v3, 0x3

    .line 263
    .line 264
    add-long/2addr v1, v3

    .line 265
    iput-wide v1, p0, Ladzg;->b:J

    .line 266
    .line 267
    :goto_3
    move p2, v0

    .line 268
    :goto_4
    goto/16 :goto_0

    .line 269
    .line 270
    :cond_8
    return-void

    .line 271
    :cond_9
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 272
    .line 273
    .line 274
    move-result p0

    .line 275
    new-instance p1, Ljava/lang/StringBuilder;

    .line 276
    .line 277
    const-string p2, "endIndex > string.length: "

    .line 278
    .line 279
    invoke-direct {p1, p2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 280
    .line 281
    .line 282
    invoke-virtual {p1, p3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 283
    .line 284
    .line 285
    const-string p2, " > "

    .line 286
    .line 287
    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 288
    .line 289
    .line 290
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 291
    .line 292
    .line 293
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 294
    .line 295
    .line 296
    move-result-object p0

    .line 297
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 298
    .line 299
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 300
    .line 301
    .line 302
    throw p1

    .line 303
    :cond_a
    const-string p0, "endIndex < beginIndex: "

    .line 304
    .line 305
    const-string p1, " < "

    .line 306
    .line 307
    invoke-static {p2, p3, p0, p1}, La;->cc(IILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 308
    .line 309
    .line 310
    move-result-object p0

    .line 311
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 312
    .line 313
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 314
    .line 315
    .line 316
    throw p1

    .line 317
    :cond_b
    const-string p0, "beginIndex < 0: "

    .line 318
    .line 319
    invoke-static {p2, p0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 320
    .line 321
    .line 322
    move-result-object p0

    .line 323
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 324
    .line 325
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 326
    .line 327
    .line 328
    throw p1
.end method

.method public final T(I)V
    .locals 8

    .line 1
    const/16 v0, 0x80

    .line 2
    .line 3
    if-ge p1, v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Ladzg;->N(I)V

    .line 6
    .line 7
    .line 8
    return-void

    .line 9
    :cond_0
    const/16 v1, 0x800

    .line 10
    .line 11
    const/16 v2, 0x3f

    .line 12
    .line 13
    if-ge p1, v1, :cond_1

    .line 14
    .line 15
    const/4 v1, 0x2

    .line 16
    invoke-virtual {p0, v1}, Ladzg;->w(I)Laeaj;

    .line 17
    .line 18
    .line 19
    move-result-object v3

    .line 20
    iget-object v4, v3, Laeaj;->a:[B

    .line 21
    .line 22
    iget v5, v3, Laeaj;->c:I

    .line 23
    .line 24
    shr-int/lit8 v6, p1, 0x6

    .line 25
    .line 26
    or-int/lit16 v6, v6, 0xc0

    .line 27
    .line 28
    int-to-byte v6, v6

    .line 29
    aput-byte v6, v4, v5

    .line 30
    .line 31
    add-int/lit8 v6, v5, 0x1

    .line 32
    .line 33
    and-int/2addr p1, v2

    .line 34
    or-int/2addr p1, v0

    .line 35
    int-to-byte p1, p1

    .line 36
    aput-byte p1, v4, v6

    .line 37
    .line 38
    add-int/2addr v5, v1

    .line 39
    iput v5, v3, Laeaj;->c:I

    .line 40
    .line 41
    iget-wide v0, p0, Ladzg;->b:J

    .line 42
    .line 43
    const-wide/16 v2, 0x2

    .line 44
    .line 45
    add-long/2addr v0, v2

    .line 46
    iput-wide v0, p0, Ladzg;->b:J

    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_1
    const v1, 0xd800

    .line 50
    .line 51
    .line 52
    if-lt p1, v1, :cond_2

    .line 53
    .line 54
    const v1, 0xe000

    .line 55
    .line 56
    .line 57
    if-ge p1, v1, :cond_2

    .line 58
    .line 59
    invoke-virtual {p0, v2}, Ladzg;->N(I)V

    .line 60
    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_2
    const/high16 v1, 0x10000

    .line 64
    .line 65
    if-ge p1, v1, :cond_3

    .line 66
    .line 67
    const/4 v1, 0x3

    .line 68
    invoke-virtual {p0, v1}, Ladzg;->w(I)Laeaj;

    .line 69
    .line 70
    .line 71
    move-result-object v3

    .line 72
    iget-object v4, v3, Laeaj;->a:[B

    .line 73
    .line 74
    iget v5, v3, Laeaj;->c:I

    .line 75
    .line 76
    shr-int/lit8 v6, p1, 0xc

    .line 77
    .line 78
    or-int/lit16 v6, v6, 0xe0

    .line 79
    .line 80
    int-to-byte v6, v6

    .line 81
    aput-byte v6, v4, v5

    .line 82
    .line 83
    add-int/lit8 v6, v5, 0x1

    .line 84
    .line 85
    shr-int/lit8 v7, p1, 0x6

    .line 86
    .line 87
    and-int/2addr v7, v2

    .line 88
    or-int/2addr v7, v0

    .line 89
    int-to-byte v7, v7

    .line 90
    aput-byte v7, v4, v6

    .line 91
    .line 92
    add-int/lit8 v6, v5, 0x2

    .line 93
    .line 94
    and-int/2addr p1, v2

    .line 95
    or-int/2addr p1, v0

    .line 96
    int-to-byte p1, p1

    .line 97
    aput-byte p1, v4, v6

    .line 98
    .line 99
    add-int/2addr v5, v1

    .line 100
    iput v5, v3, Laeaj;->c:I

    .line 101
    .line 102
    iget-wide v0, p0, Ladzg;->b:J

    .line 103
    .line 104
    const-wide/16 v2, 0x3

    .line 105
    .line 106
    add-long/2addr v0, v2

    .line 107
    iput-wide v0, p0, Ladzg;->b:J

    .line 108
    .line 109
    goto :goto_0

    .line 110
    :cond_3
    const v1, 0x10ffff

    .line 111
    .line 112
    .line 113
    if-gt p1, v1, :cond_4

    .line 114
    .line 115
    const/4 v1, 0x4

    .line 116
    invoke-virtual {p0, v1}, Ladzg;->w(I)Laeaj;

    .line 117
    .line 118
    .line 119
    move-result-object v3

    .line 120
    iget-object v4, v3, Laeaj;->a:[B

    .line 121
    .line 122
    iget v5, v3, Laeaj;->c:I

    .line 123
    .line 124
    shr-int/lit8 v6, p1, 0x12

    .line 125
    .line 126
    or-int/lit16 v6, v6, 0xf0

    .line 127
    .line 128
    int-to-byte v6, v6

    .line 129
    aput-byte v6, v4, v5

    .line 130
    .line 131
    add-int/lit8 v6, v5, 0x1

    .line 132
    .line 133
    shr-int/lit8 v7, p1, 0xc

    .line 134
    .line 135
    and-int/2addr v7, v2

    .line 136
    or-int/2addr v7, v0

    .line 137
    int-to-byte v7, v7

    .line 138
    aput-byte v7, v4, v6

    .line 139
    .line 140
    add-int/lit8 v6, v5, 0x2

    .line 141
    .line 142
    shr-int/lit8 v7, p1, 0x6

    .line 143
    .line 144
    and-int/2addr v7, v2

    .line 145
    or-int/2addr v7, v0

    .line 146
    int-to-byte v7, v7

    .line 147
    aput-byte v7, v4, v6

    .line 148
    .line 149
    add-int/lit8 v6, v5, 0x3

    .line 150
    .line 151
    and-int/2addr p1, v2

    .line 152
    or-int/2addr p1, v0

    .line 153
    int-to-byte p1, p1

    .line 154
    aput-byte p1, v4, v6

    .line 155
    .line 156
    add-int/2addr v5, v1

    .line 157
    iput v5, v3, Laeaj;->c:I

    .line 158
    .line 159
    iget-wide v0, p0, Ladzg;->b:J

    .line 160
    .line 161
    const-wide/16 v2, 0x4

    .line 162
    .line 163
    add-long/2addr v0, v2

    .line 164
    iput-wide v0, p0, Ladzg;->b:J

    .line 165
    .line 166
    :goto_0
    return-void

    .line 167
    :cond_4
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 168
    .line 169
    invoke-static {p1}, Ladzx;->j(I)Ljava/lang/String;

    .line 170
    .line 171
    .line 172
    move-result-object p1

    .line 173
    const-string v0, "Unexpected code point: 0x"

    .line 174
    .line 175
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 176
    .line 177
    .line 178
    move-result-object p1

    .line 179
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 180
    .line 181
    .line 182
    throw p0
.end method

.method public final bridge synthetic U()V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final V(J)V
    .locals 12

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    cmp-long v0, p1, v0

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    const/16 p1, 0x30

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Ladzg;->N(I)V

    .line 10
    .line 11
    .line 12
    goto :goto_1

    .line 13
    :cond_0
    const/4 v0, 0x1

    .line 14
    ushr-long v1, p1, v0

    .line 15
    .line 16
    or-long/2addr v1, p1

    .line 17
    const/4 v3, 0x2

    .line 18
    ushr-long v4, v1, v3

    .line 19
    .line 20
    or-long/2addr v1, v4

    .line 21
    const/4 v4, 0x4

    .line 22
    ushr-long v5, v1, v4

    .line 23
    .line 24
    or-long/2addr v1, v5

    .line 25
    const/16 v5, 0x8

    .line 26
    .line 27
    ushr-long v6, v1, v5

    .line 28
    .line 29
    or-long/2addr v1, v6

    .line 30
    const/16 v6, 0x10

    .line 31
    .line 32
    ushr-long v7, v1, v6

    .line 33
    .line 34
    or-long/2addr v1, v7

    .line 35
    const/16 v7, 0x20

    .line 36
    .line 37
    ushr-long v8, v1, v7

    .line 38
    .line 39
    or-long/2addr v1, v8

    .line 40
    ushr-long v8, v1, v0

    .line 41
    .line 42
    const-wide v10, 0x5555555555555555L    # 1.1945305291614955E103

    .line 43
    .line 44
    .line 45
    .line 46
    .line 47
    and-long/2addr v8, v10

    .line 48
    sub-long/2addr v1, v8

    .line 49
    ushr-long v8, v1, v3

    .line 50
    .line 51
    const-wide v10, 0x3333333333333333L    # 4.667261458395856E-62

    .line 52
    .line 53
    .line 54
    .line 55
    .line 56
    and-long/2addr v8, v10

    .line 57
    and-long/2addr v1, v10

    .line 58
    add-long/2addr v8, v1

    .line 59
    ushr-long v0, v8, v4

    .line 60
    .line 61
    add-long/2addr v0, v8

    .line 62
    const-wide v8, 0xf0f0f0f0f0f0f0fL    # 3.815736827118017E-236

    .line 63
    .line 64
    .line 65
    .line 66
    .line 67
    and-long/2addr v0, v8

    .line 68
    ushr-long v8, v0, v5

    .line 69
    .line 70
    add-long/2addr v0, v8

    .line 71
    ushr-long v5, v0, v6

    .line 72
    .line 73
    add-long/2addr v0, v5

    .line 74
    ushr-long v5, v0, v7

    .line 75
    .line 76
    const-wide/16 v7, 0x3f

    .line 77
    .line 78
    and-long/2addr v0, v7

    .line 79
    and-long/2addr v5, v7

    .line 80
    add-long/2addr v0, v5

    .line 81
    const-wide/16 v5, 0x3

    .line 82
    .line 83
    add-long/2addr v0, v5

    .line 84
    shr-long/2addr v0, v3

    .line 85
    long-to-int v0, v0

    .line 86
    invoke-virtual {p0, v0}, Ladzg;->w(I)Laeaj;

    .line 87
    .line 88
    .line 89
    move-result-object v1

    .line 90
    iget-object v2, v1, Laeaj;->a:[B

    .line 91
    .line 92
    iget v3, v1, Laeaj;->c:I

    .line 93
    .line 94
    add-int v5, v3, v0

    .line 95
    .line 96
    add-int/lit8 v5, v5, -0x1

    .line 97
    .line 98
    :goto_0
    if-lt v5, v3, :cond_1

    .line 99
    .line 100
    const-wide/16 v6, 0xf

    .line 101
    .line 102
    and-long/2addr v6, p1

    .line 103
    sget-object v8, Laeas;->a:[B

    .line 104
    .line 105
    long-to-int v6, v6

    .line 106
    aget-byte v6, v8, v6

    .line 107
    .line 108
    aput-byte v6, v2, v5

    .line 109
    .line 110
    ushr-long/2addr p1, v4

    .line 111
    add-int/lit8 v5, v5, -0x1

    .line 112
    .line 113
    goto :goto_0

    .line 114
    :cond_1
    iget p1, v1, Laeaj;->c:I

    .line 115
    .line 116
    add-int/2addr p1, v0

    .line 117
    iput p1, v1, Laeaj;->c:I

    .line 118
    .line 119
    iget-wide p1, p0, Ladzg;->b:J

    .line 120
    .line 121
    int-to-long v0, v0

    .line 122
    add-long/2addr p1, v0

    .line 123
    iput-wide p1, p0, Ladzg;->b:J

    .line 124
    .line 125
    :goto_1
    return-void
.end method

.method public final W(Ljava/lang/String;)V
    .locals 2

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "string"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    const/4 v0, 0x0

    .line 9
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    invoke-virtual {p0, p1, v0, v1}, Ladzg;->S(Ljava/lang/String;II)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final bridge synthetic X(I)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final Y(J)V
    .locals 12

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    cmp-long v2, p1, v0

    .line 4
    .line 5
    if-nez v2, :cond_0

    .line 6
    .line 7
    const/16 p1, 0x30

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Ladzg;->N(I)V

    .line 10
    .line 11
    .line 12
    goto :goto_2

    .line 13
    :cond_0
    const/4 v3, 0x0

    .line 14
    const/4 v4, 0x1

    .line 15
    if-gez v2, :cond_2

    .line 16
    .line 17
    neg-long p1, p1

    .line 18
    cmp-long v2, p1, v0

    .line 19
    .line 20
    if-ltz v2, :cond_1

    .line 21
    .line 22
    move v2, v4

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    const-string p1, "-9223372036854775808"

    .line 25
    .line 26
    invoke-virtual {p0, p1}, Ladzg;->W(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    goto :goto_2

    .line 30
    :cond_2
    move v2, v3

    .line 31
    :goto_0
    sget-object v5, Laeas;->a:[B

    .line 32
    .line 33
    invoke-static {p1, p2}, Ljava/lang/Long;->numberOfLeadingZeros(J)I

    .line 34
    .line 35
    .line 36
    move-result v5

    .line 37
    rsub-int/lit8 v5, v5, 0x40

    .line 38
    .line 39
    mul-int/lit8 v5, v5, 0xa

    .line 40
    .line 41
    sget-object v6, Laeas;->b:[J

    .line 42
    .line 43
    ushr-int/lit8 v5, v5, 0x5

    .line 44
    .line 45
    aget-wide v7, v6, v5

    .line 46
    .line 47
    cmp-long v6, p1, v7

    .line 48
    .line 49
    if-lez v6, :cond_3

    .line 50
    .line 51
    move v3, v4

    .line 52
    :cond_3
    add-int/2addr v5, v3

    .line 53
    if-eqz v2, :cond_4

    .line 54
    .line 55
    add-int/lit8 v5, v5, 0x1

    .line 56
    .line 57
    :cond_4
    invoke-virtual {p0, v5}, Ladzg;->w(I)Laeaj;

    .line 58
    .line 59
    .line 60
    move-result-object v3

    .line 61
    iget-object v4, v3, Laeaj;->a:[B

    .line 62
    .line 63
    iget v6, v3, Laeaj;->c:I

    .line 64
    .line 65
    add-int/2addr v6, v5

    .line 66
    :goto_1
    cmp-long v7, p1, v0

    .line 67
    .line 68
    if-eqz v7, :cond_5

    .line 69
    .line 70
    add-int/lit8 v6, v6, -0x1

    .line 71
    .line 72
    const-wide/16 v7, 0xa

    .line 73
    .line 74
    rem-long v9, p1, v7

    .line 75
    .line 76
    sget-object v11, Laeas;->a:[B

    .line 77
    .line 78
    long-to-int v9, v9

    .line 79
    aget-byte v9, v11, v9

    .line 80
    .line 81
    aput-byte v9, v4, v6

    .line 82
    .line 83
    div-long/2addr p1, v7

    .line 84
    goto :goto_1

    .line 85
    :cond_5
    if-eqz v2, :cond_6

    .line 86
    .line 87
    add-int/lit8 v6, v6, -0x1

    .line 88
    .line 89
    const/16 p1, 0x2d

    .line 90
    .line 91
    aput-byte p1, v4, v6

    .line 92
    .line 93
    :cond_6
    iget p1, v3, Laeaj;->c:I

    .line 94
    .line 95
    add-int/2addr p1, v5

    .line 96
    iput p1, v3, Laeaj;->c:I

    .line 97
    .line 98
    iget-wide p1, p0, Ladzg;->b:J

    .line 99
    .line 100
    int-to-long v0, v5

    .line 101
    add-long/2addr p1, v0

    .line 102
    iput-wide p1, p0, Ladzg;->b:J

    .line 103
    .line 104
    :goto_2
    return-void
.end method

.method public final bridge synthetic Z(J)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final bridge synthetic aa(Ljava/lang/String;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final b(Ladzg;J)J
    .locals 4

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    cmp-long v2, p2, v0

    .line 4
    .line 5
    if-ltz v2, :cond_2

    .line 6
    .line 7
    iget-wide v2, p0, Ladzg;->b:J

    .line 8
    .line 9
    cmp-long v0, v2, v0

    .line 10
    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    cmp-long v0, p2, v2

    .line 14
    .line 15
    if-lez v0, :cond_0

    .line 16
    .line 17
    move-wide p2, v2

    .line 18
    :cond_0
    invoke-virtual {p1, p0, p2, p3}, Ladzg;->jW(Ladzg;J)V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_1
    const-wide/16 p2, -0x1

    .line 23
    .line 24
    :goto_0
    return-wide p2

    .line 25
    :cond_2
    const-string p0, "byteCount < 0: "

    .line 26
    .line 27
    invoke-static {p2, p3, p0}, La;->co(JLjava/lang/String;)Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 32
    .line 33
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    throw p1
.end method

.method public final c(J)B
    .locals 6

    .line 1
    iget-wide v0, p0, Ladzg;->b:J

    .line 2
    .line 3
    const-wide/16 v4, 0x1

    .line 4
    .line 5
    move-wide v2, p1

    .line 6
    invoke-static/range {v0 .. v5}, Ladzx;->k(JJJ)V

    .line 7
    .line 8
    .line 9
    iget-object p1, p0, Ladzg;->a:Laeaj;

    .line 10
    .line 11
    if-eqz p1, :cond_6

    .line 12
    .line 13
    iget-wide v0, p0, Ladzg;->b:J

    .line 14
    .line 15
    sub-long v4, v0, v2

    .line 16
    .line 17
    cmp-long p0, v4, v2

    .line 18
    .line 19
    if-gez p0, :cond_2

    .line 20
    .line 21
    :goto_0
    cmp-long p0, v0, v2

    .line 22
    .line 23
    if-lez p0, :cond_1

    .line 24
    .line 25
    iget-object p1, p1, Laeaj;->g:Laeaj;

    .line 26
    .line 27
    if-nez p1, :cond_0

    .line 28
    .line 29
    invoke-static {}, Lacyo;->g()V

    .line 30
    .line 31
    .line 32
    :cond_0
    iget p0, p1, Laeaj;->c:I

    .line 33
    .line 34
    iget p2, p1, Laeaj;->b:I

    .line 35
    .line 36
    sub-int/2addr p0, p2

    .line 37
    int-to-long v4, p0

    .line 38
    sub-long/2addr v0, v4

    .line 39
    goto :goto_0

    .line 40
    :cond_1
    if-nez p1, :cond_5

    .line 41
    .line 42
    goto :goto_2

    .line 43
    :cond_2
    const-wide/16 v0, 0x0

    .line 44
    .line 45
    :goto_1
    iget p0, p1, Laeaj;->c:I

    .line 46
    .line 47
    iget p2, p1, Laeaj;->b:I

    .line 48
    .line 49
    sub-int/2addr p0, p2

    .line 50
    int-to-long v4, p0

    .line 51
    add-long/2addr v4, v0

    .line 52
    cmp-long p0, v4, v2

    .line 53
    .line 54
    if-gtz p0, :cond_4

    .line 55
    .line 56
    iget-object p1, p1, Laeaj;->f:Laeaj;

    .line 57
    .line 58
    if-nez p1, :cond_3

    .line 59
    .line 60
    invoke-static {}, Lacyo;->g()V

    .line 61
    .line 62
    .line 63
    :cond_3
    move-wide v0, v4

    .line 64
    goto :goto_1

    .line 65
    :cond_4
    if-nez p1, :cond_5

    .line 66
    .line 67
    :goto_2
    invoke-static {}, Lacyo;->g()V

    .line 68
    .line 69
    .line 70
    :cond_5
    iget-object p0, p1, Laeaj;->a:[B

    .line 71
    .line 72
    iget p1, p1, Laeaj;->b:I

    .line 73
    .line 74
    int-to-long p1, p1

    .line 75
    add-long/2addr p1, v2

    .line 76
    sub-long/2addr p1, v0

    .line 77
    long-to-int p1, p1

    .line 78
    aget-byte p0, p0, p1

    .line 79
    .line 80
    return p0

    .line 81
    :cond_6
    invoke-static {}, Lacyo;->g()V

    .line 82
    .line 83
    .line 84
    const/4 p0, 0x0

    .line 85
    throw p0
.end method

.method public final synthetic clone()Ljava/lang/Object;
    .locals 6

    .line 1
    new-instance v0, Ladzg;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-wide v1, p0, Ladzg;->b:J

    .line 7
    .line 8
    const-wide/16 v3, 0x0

    .line 9
    .line 10
    cmp-long v1, v1, v3

    .line 11
    .line 12
    if-eqz v1, :cond_1

    .line 13
    .line 14
    iget-object v1, p0, Ladzg;->a:Laeaj;

    .line 15
    .line 16
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {v1}, Laeaj;->b()Laeaj;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    iput-object v2, v0, Ladzg;->a:Laeaj;

    .line 24
    .line 25
    iput-object v2, v2, Laeaj;->g:Laeaj;

    .line 26
    .line 27
    iget-object v3, v2, Laeaj;->g:Laeaj;

    .line 28
    .line 29
    iput-object v3, v2, Laeaj;->f:Laeaj;

    .line 30
    .line 31
    iget-object v3, v1, Laeaj;->f:Laeaj;

    .line 32
    .line 33
    :goto_0
    if-eq v3, v1, :cond_0

    .line 34
    .line 35
    iget-object v4, v2, Laeaj;->g:Laeaj;

    .line 36
    .line 37
    invoke-static {v4}, Lacyo;->c(Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    invoke-static {v3}, Lacyo;->c(Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {v3}, Laeaj;->b()Laeaj;

    .line 44
    .line 45
    .line 46
    move-result-object v5

    .line 47
    invoke-virtual {v4, v5}, Laeaj;->d(Laeaj;)V

    .line 48
    .line 49
    .line 50
    iget-object v3, v3, Laeaj;->f:Laeaj;

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_0
    iget-wide v1, p0, Ladzg;->b:J

    .line 54
    .line 55
    iput-wide v1, v0, Ladzg;->b:J

    .line 56
    .line 57
    :cond_1
    return-object v0
.end method

.method public final close()V
    .locals 0

    .line 1
    return-void
.end method

.method public final d()B
    .locals 8

    .line 1
    iget-wide v0, p0, Ladzg;->b:J

    .line 2
    .line 3
    const-wide/16 v2, 0x0

    .line 4
    .line 5
    cmp-long v0, v0, v2

    .line 6
    .line 7
    if-eqz v0, :cond_2

    .line 8
    .line 9
    iget-object v0, p0, Ladzg;->a:Laeaj;

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    invoke-static {}, Lacyo;->g()V

    .line 14
    .line 15
    .line 16
    :cond_0
    iget v1, v0, Laeaj;->b:I

    .line 17
    .line 18
    add-int/lit8 v2, v1, 0x1

    .line 19
    .line 20
    iget v3, v0, Laeaj;->c:I

    .line 21
    .line 22
    iget-object v4, v0, Laeaj;->a:[B

    .line 23
    .line 24
    aget-byte v1, v4, v1

    .line 25
    .line 26
    iget-wide v4, p0, Ladzg;->b:J

    .line 27
    .line 28
    const-wide/16 v6, -0x1

    .line 29
    .line 30
    add-long/2addr v4, v6

    .line 31
    iput-wide v4, p0, Ladzg;->b:J

    .line 32
    .line 33
    if-ne v2, v3, :cond_1

    .line 34
    .line 35
    invoke-virtual {v0}, Laeaj;->a()Laeaj;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    iput-object v2, p0, Ladzg;->a:Laeaj;

    .line 40
    .line 41
    invoke-static {v0}, Laeak;->b(Laeaj;)V

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_1
    iput v2, v0, Laeaj;->b:I

    .line 46
    .line 47
    :goto_0
    return v1

    .line 48
    :cond_2
    new-instance p0, Ljava/io/EOFException;

    .line 49
    .line 50
    invoke-direct {p0}, Ljava/io/EOFException;-><init>()V

    .line 51
    .line 52
    .line 53
    throw p0
.end method

.method public final e([BII)I
    .locals 6

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "sink"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    array-length v0, p1

    .line 9
    int-to-long v0, v0

    .line 10
    int-to-long v2, p2

    .line 11
    int-to-long v4, p3

    .line 12
    invoke-static/range {v0 .. v5}, Ladzx;->k(JJJ)V

    .line 13
    .line 14
    .line 15
    iget-object v0, p0, Ladzg;->a:Laeaj;

    .line 16
    .line 17
    if-nez v0, :cond_1

    .line 18
    .line 19
    const/4 p0, -0x1

    .line 20
    goto :goto_0

    .line 21
    :cond_1
    iget v1, v0, Laeaj;->c:I

    .line 22
    .line 23
    iget v2, v0, Laeaj;->b:I

    .line 24
    .line 25
    sub-int/2addr v1, v2

    .line 26
    invoke-static {p3, v1}, Ljava/lang/Math;->min(II)I

    .line 27
    .line 28
    .line 29
    move-result p3

    .line 30
    iget v1, v0, Laeaj;->b:I

    .line 31
    .line 32
    add-int v2, v1, p3

    .line 33
    .line 34
    iget-object v3, v0, Laeaj;->a:[B

    .line 35
    .line 36
    invoke-static {v3, p1, p2, v1, v2}, Lacsp;->x([B[BIII)V

    .line 37
    .line 38
    .line 39
    iget p1, v0, Laeaj;->b:I

    .line 40
    .line 41
    add-int/2addr p1, p3

    .line 42
    iput p1, v0, Laeaj;->b:I

    .line 43
    .line 44
    iget-wide v1, p0, Ladzg;->b:J

    .line 45
    .line 46
    int-to-long v3, p3

    .line 47
    sub-long/2addr v1, v3

    .line 48
    iput-wide v1, p0, Ladzg;->b:J

    .line 49
    .line 50
    iget p2, v0, Laeaj;->c:I

    .line 51
    .line 52
    if-ne p1, p2, :cond_2

    .line 53
    .line 54
    invoke-virtual {v0}, Laeaj;->a()Laeaj;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    iput-object p1, p0, Ladzg;->a:Laeaj;

    .line 59
    .line 60
    invoke-static {v0}, Laeak;->b(Laeaj;)V

    .line 61
    .line 62
    .line 63
    :cond_2
    move p0, p3

    .line 64
    :goto_0
    return p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    if-eq v0, v1, :cond_5

    .line 7
    .line 8
    instance-of v3, v1, Ladzg;

    .line 9
    .line 10
    const/4 v4, 0x0

    .line 11
    if-eqz v3, :cond_0

    .line 12
    .line 13
    iget-wide v5, v0, Ladzg;->b:J

    .line 14
    .line 15
    check-cast v1, Ladzg;

    .line 16
    .line 17
    iget-wide v7, v1, Ladzg;->b:J

    .line 18
    .line 19
    cmp-long v3, v5, v7

    .line 20
    .line 21
    if-nez v3, :cond_0

    .line 22
    .line 23
    const-wide/16 v7, 0x0

    .line 24
    .line 25
    cmp-long v3, v5, v7

    .line 26
    .line 27
    if-eqz v3, :cond_5

    .line 28
    .line 29
    iget-object v3, v0, Ladzg;->a:Laeaj;

    .line 30
    .line 31
    invoke-static {v3}, Lacyo;->c(Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    iget-object v1, v1, Ladzg;->a:Laeaj;

    .line 35
    .line 36
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    iget v5, v3, Laeaj;->b:I

    .line 40
    .line 41
    iget v6, v1, Laeaj;->b:I

    .line 42
    .line 43
    move-wide v9, v7

    .line 44
    :goto_0
    iget-wide v11, v0, Ladzg;->b:J

    .line 45
    .line 46
    cmp-long v11, v9, v11

    .line 47
    .line 48
    if-gez v11, :cond_5

    .line 49
    .line 50
    iget v11, v3, Laeaj;->c:I

    .line 51
    .line 52
    sub-int/2addr v11, v5

    .line 53
    iget v12, v1, Laeaj;->c:I

    .line 54
    .line 55
    sub-int/2addr v12, v6

    .line 56
    invoke-static {v11, v12}, Ljava/lang/Math;->min(II)I

    .line 57
    .line 58
    .line 59
    move-result v11

    .line 60
    int-to-long v11, v11

    .line 61
    move-wide v13, v7

    .line 62
    :goto_1
    cmp-long v15, v13, v11

    .line 63
    .line 64
    if-gez v15, :cond_2

    .line 65
    .line 66
    iget-object v15, v3, Laeaj;->a:[B

    .line 67
    .line 68
    add-int/lit8 v16, v5, 0x1

    .line 69
    .line 70
    aget-byte v5, v15, v5

    .line 71
    .line 72
    iget-object v15, v1, Laeaj;->a:[B

    .line 73
    .line 74
    add-int/lit8 v17, v6, 0x1

    .line 75
    .line 76
    aget-byte v6, v15, v6

    .line 77
    .line 78
    if-eq v5, v6, :cond_1

    .line 79
    .line 80
    :cond_0
    move v2, v4

    .line 81
    goto :goto_2

    .line 82
    :cond_1
    const-wide/16 v5, 0x1

    .line 83
    .line 84
    add-long/2addr v13, v5

    .line 85
    move/from16 v5, v16

    .line 86
    .line 87
    move/from16 v6, v17

    .line 88
    .line 89
    goto :goto_1

    .line 90
    :cond_2
    iget v13, v3, Laeaj;->c:I

    .line 91
    .line 92
    if-ne v5, v13, :cond_3

    .line 93
    .line 94
    iget-object v3, v3, Laeaj;->f:Laeaj;

    .line 95
    .line 96
    invoke-static {v3}, Lacyo;->c(Ljava/lang/Object;)V

    .line 97
    .line 98
    .line 99
    iget v5, v3, Laeaj;->b:I

    .line 100
    .line 101
    :cond_3
    iget v13, v1, Laeaj;->c:I

    .line 102
    .line 103
    if-ne v6, v13, :cond_4

    .line 104
    .line 105
    iget-object v1, v1, Laeaj;->f:Laeaj;

    .line 106
    .line 107
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 108
    .line 109
    .line 110
    iget v6, v1, Laeaj;->b:I

    .line 111
    .line 112
    :cond_4
    add-long/2addr v9, v11

    .line 113
    goto :goto_0

    .line 114
    :cond_5
    :goto_2
    return v2
.end method

.method public final f()I
    .locals 11

    .line 1
    iget-wide v0, p0, Ladzg;->b:J

    .line 2
    .line 3
    const-wide/16 v2, 0x4

    .line 4
    .line 5
    cmp-long v0, v0, v2

    .line 6
    .line 7
    if-ltz v0, :cond_3

    .line 8
    .line 9
    iget-object v0, p0, Ladzg;->a:Laeaj;

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    invoke-static {}, Lacyo;->g()V

    .line 14
    .line 15
    .line 16
    :cond_0
    iget v1, v0, Laeaj;->b:I

    .line 17
    .line 18
    iget v4, v0, Laeaj;->c:I

    .line 19
    .line 20
    sub-int v5, v4, v1

    .line 21
    .line 22
    int-to-long v5, v5

    .line 23
    cmp-long v2, v5, v2

    .line 24
    .line 25
    if-gez v2, :cond_1

    .line 26
    .line 27
    invoke-virtual {p0}, Ladzg;->d()B

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    and-int/lit16 v0, v0, 0xff

    .line 32
    .line 33
    shl-int/lit8 v0, v0, 0x18

    .line 34
    .line 35
    invoke-virtual {p0}, Ladzg;->d()B

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    and-int/lit16 v1, v1, 0xff

    .line 40
    .line 41
    shl-int/lit8 v1, v1, 0x10

    .line 42
    .line 43
    invoke-virtual {p0}, Ladzg;->d()B

    .line 44
    .line 45
    .line 46
    move-result v2

    .line 47
    and-int/lit16 v2, v2, 0xff

    .line 48
    .line 49
    shl-int/lit8 v2, v2, 0x8

    .line 50
    .line 51
    invoke-virtual {p0}, Ladzg;->d()B

    .line 52
    .line 53
    .line 54
    move-result p0

    .line 55
    and-int/lit16 p0, p0, 0xff

    .line 56
    .line 57
    or-int/2addr v0, v1

    .line 58
    or-int/2addr v0, v2

    .line 59
    or-int/2addr v0, p0

    .line 60
    goto :goto_1

    .line 61
    :cond_1
    iget-object v2, v0, Laeaj;->a:[B

    .line 62
    .line 63
    add-int/lit8 v3, v1, 0x1

    .line 64
    .line 65
    aget-byte v5, v2, v1

    .line 66
    .line 67
    and-int/lit16 v5, v5, 0xff

    .line 68
    .line 69
    shl-int/lit8 v5, v5, 0x18

    .line 70
    .line 71
    aget-byte v3, v2, v3

    .line 72
    .line 73
    and-int/lit16 v3, v3, 0xff

    .line 74
    .line 75
    shl-int/lit8 v3, v3, 0x10

    .line 76
    .line 77
    add-int/lit8 v6, v1, 0x2

    .line 78
    .line 79
    aget-byte v6, v2, v6

    .line 80
    .line 81
    and-int/lit16 v6, v6, 0xff

    .line 82
    .line 83
    shl-int/lit8 v6, v6, 0x8

    .line 84
    .line 85
    add-int/lit8 v7, v1, 0x3

    .line 86
    .line 87
    aget-byte v2, v2, v7

    .line 88
    .line 89
    and-int/lit16 v2, v2, 0xff

    .line 90
    .line 91
    iget-wide v7, p0, Ladzg;->b:J

    .line 92
    .line 93
    const-wide/16 v9, -0x4

    .line 94
    .line 95
    add-long/2addr v7, v9

    .line 96
    iput-wide v7, p0, Ladzg;->b:J

    .line 97
    .line 98
    or-int/2addr v5, v3

    .line 99
    or-int/2addr v5, v6

    .line 100
    or-int/2addr v2, v5

    .line 101
    add-int/lit8 v1, v1, 0x4

    .line 102
    .line 103
    if-ne v1, v4, :cond_2

    .line 104
    .line 105
    invoke-virtual {v0}, Laeaj;->a()Laeaj;

    .line 106
    .line 107
    .line 108
    move-result-object v1

    .line 109
    iput-object v1, p0, Ladzg;->a:Laeaj;

    .line 110
    .line 111
    invoke-static {v0}, Laeak;->b(Laeaj;)V

    .line 112
    .line 113
    .line 114
    goto :goto_0

    .line 115
    :cond_2
    iput v1, v0, Laeaj;->b:I

    .line 116
    .line 117
    :goto_0
    move v0, v2

    .line 118
    :goto_1
    return v0

    .line 119
    :cond_3
    new-instance p0, Ljava/io/EOFException;

    .line 120
    .line 121
    invoke-direct {p0}, Ljava/io/EOFException;-><init>()V

    .line 122
    .line 123
    .line 124
    throw p0
.end method

.method public final flush()V
    .locals 0

    .line 1
    return-void
.end method

.method public final g()I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final h(Ladzy;)I
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-static {p0, p1, v0}, Laeas;->a(Ladzg;Ladzy;Z)I

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    const/4 v1, -0x1

    .line 7
    if-ne v0, v1, :cond_0

    .line 8
    .line 9
    move v0, v1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    iget-object p1, p1, Ladzy;->a:[Ladzj;

    .line 12
    .line 13
    aget-object p1, p1, v0

    .line 14
    .line 15
    invoke-virtual {p1}, Ladzj;->c()I

    .line 16
    .line 17
    .line 18
    move-result p1

    .line 19
    int-to-long v1, p1

    .line 20
    invoke-virtual {p0, v1, v2}, Ladzg;->B(J)V

    .line 21
    .line 22
    .line 23
    :goto_0
    return v0
.end method

.method public final hashCode()I
    .locals 5

    .line 1
    iget-object v0, p0, Ladzg;->a:Laeaj;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_2

    .line 7
    :cond_0
    const/4 v1, 0x1

    .line 8
    :goto_0
    iget v2, v0, Laeaj;->b:I

    .line 9
    .line 10
    iget v3, v0, Laeaj;->c:I

    .line 11
    .line 12
    :goto_1
    if-ge v2, v3, :cond_1

    .line 13
    .line 14
    mul-int/lit8 v1, v1, 0x1f

    .line 15
    .line 16
    iget-object v4, v0, Laeaj;->a:[B

    .line 17
    .line 18
    aget-byte v4, v4, v2

    .line 19
    .line 20
    add-int/2addr v1, v4

    .line 21
    add-int/lit8 v2, v2, 0x1

    .line 22
    .line 23
    goto :goto_1

    .line 24
    :cond_1
    iget-object v0, v0, Laeaj;->f:Laeaj;

    .line 25
    .line 26
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    iget-object v2, p0, Ladzg;->a:Laeaj;

    .line 30
    .line 31
    if-ne v0, v2, :cond_2

    .line 32
    .line 33
    move p0, v1

    .line 34
    :goto_2
    return p0

    .line 35
    :cond_2
    goto :goto_0
.end method

.method public final i()J
    .locals 5

    .line 1
    iget-wide v0, p0, Ladzg;->b:J

    .line 2
    .line 3
    const-wide/16 v2, 0x0

    .line 4
    .line 5
    cmp-long v4, v0, v2

    .line 6
    .line 7
    if-nez v4, :cond_0

    .line 8
    .line 9
    move-wide v0, v2

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    iget-object p0, p0, Ladzg;->a:Laeaj;

    .line 12
    .line 13
    if-nez p0, :cond_1

    .line 14
    .line 15
    invoke-static {}, Lacyo;->g()V

    .line 16
    .line 17
    .line 18
    :cond_1
    iget-object p0, p0, Laeaj;->g:Laeaj;

    .line 19
    .line 20
    if-nez p0, :cond_2

    .line 21
    .line 22
    invoke-static {}, Lacyo;->g()V

    .line 23
    .line 24
    .line 25
    :cond_2
    iget v2, p0, Laeaj;->c:I

    .line 26
    .line 27
    const/16 v3, 0x2000

    .line 28
    .line 29
    if-ge v2, v3, :cond_3

    .line 30
    .line 31
    iget-boolean v3, p0, Laeaj;->e:Z

    .line 32
    .line 33
    if-eqz v3, :cond_3

    .line 34
    .line 35
    iget p0, p0, Laeaj;->b:I

    .line 36
    .line 37
    sub-int/2addr v2, p0

    .line 38
    int-to-long v2, v2

    .line 39
    sub-long/2addr v0, v2

    .line 40
    :cond_3
    :goto_0
    return-wide v0
.end method

.method public final isOpen()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final j(BJJ)J
    .locals 15

    .line 1
    move/from16 v1, p1

    .line 2
    .line 3
    move-wide/from16 v2, p2

    .line 4
    .line 5
    move-wide/from16 v4, p4

    .line 6
    .line 7
    const-wide/16 v6, 0x0

    .line 8
    .line 9
    cmp-long v8, v2, v6

    .line 10
    .line 11
    if-ltz v8, :cond_9

    .line 12
    .line 13
    cmp-long v8, v2, v4

    .line 14
    .line 15
    if-gtz v8, :cond_9

    .line 16
    .line 17
    iget-wide v8, p0, Ladzg;->b:J

    .line 18
    .line 19
    cmp-long v10, v4, v8

    .line 20
    .line 21
    if-lez v10, :cond_0

    .line 22
    .line 23
    move-wide v4, v8

    .line 24
    :cond_0
    cmp-long v10, v2, v4

    .line 25
    .line 26
    if-eqz v10, :cond_8

    .line 27
    .line 28
    iget-object v0, p0, Ladzg;->a:Laeaj;

    .line 29
    .line 30
    if-eqz v0, :cond_8

    .line 31
    .line 32
    sub-long v13, v8, v2

    .line 33
    .line 34
    cmp-long v10, v13, v2

    .line 35
    .line 36
    if-gez v10, :cond_4

    .line 37
    .line 38
    :goto_0
    cmp-long v6, v8, v2

    .line 39
    .line 40
    if-lez v6, :cond_1

    .line 41
    .line 42
    iget-object v0, v0, Laeaj;->g:Laeaj;

    .line 43
    .line 44
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    iget v6, v0, Laeaj;->c:I

    .line 48
    .line 49
    iget v7, v0, Laeaj;->b:I

    .line 50
    .line 51
    sub-int/2addr v6, v7

    .line 52
    int-to-long v6, v6

    .line 53
    sub-long/2addr v8, v6

    .line 54
    goto :goto_0

    .line 55
    :cond_1
    if-eqz v0, :cond_8

    .line 56
    .line 57
    :goto_1
    cmp-long v6, v8, v4

    .line 58
    .line 59
    if-gez v6, :cond_8

    .line 60
    .line 61
    iget-object v6, v0, Laeaj;->a:[B

    .line 62
    .line 63
    iget v7, v0, Laeaj;->c:I

    .line 64
    .line 65
    int-to-long v13, v7

    .line 66
    iget v7, v0, Laeaj;->b:I

    .line 67
    .line 68
    int-to-long v11, v7

    .line 69
    add-long/2addr v11, v4

    .line 70
    sub-long/2addr v11, v8

    .line 71
    invoke-static {v13, v14, v11, v12}, Ljava/lang/Math;->min(JJ)J

    .line 72
    .line 73
    .line 74
    move-result-wide v10

    .line 75
    long-to-int v7, v10

    .line 76
    iget v10, v0, Laeaj;->b:I

    .line 77
    .line 78
    int-to-long v10, v10

    .line 79
    add-long/2addr v10, v2

    .line 80
    sub-long/2addr v10, v8

    .line 81
    long-to-int v2, v10

    .line 82
    :goto_2
    if-ge v2, v7, :cond_3

    .line 83
    .line 84
    aget-byte v3, v6, v2

    .line 85
    .line 86
    if-ne v3, v1, :cond_2

    .line 87
    .line 88
    iget v0, v0, Laeaj;->b:I

    .line 89
    .line 90
    sub-int/2addr v2, v0

    .line 91
    int-to-long v0, v2

    .line 92
    add-long v11, v0, v8

    .line 93
    .line 94
    goto :goto_6

    .line 95
    :cond_2
    add-int/lit8 v2, v2, 0x1

    .line 96
    .line 97
    goto :goto_2

    .line 98
    :cond_3
    iget v2, v0, Laeaj;->c:I

    .line 99
    .line 100
    iget v3, v0, Laeaj;->b:I

    .line 101
    .line 102
    sub-int/2addr v2, v3

    .line 103
    int-to-long v2, v2

    .line 104
    add-long/2addr v8, v2

    .line 105
    iget-object v0, v0, Laeaj;->f:Laeaj;

    .line 106
    .line 107
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 108
    .line 109
    .line 110
    move-wide v2, v8

    .line 111
    goto :goto_1

    .line 112
    :cond_4
    :goto_3
    iget v8, v0, Laeaj;->c:I

    .line 113
    .line 114
    iget v9, v0, Laeaj;->b:I

    .line 115
    .line 116
    sub-int/2addr v8, v9

    .line 117
    int-to-long v8, v8

    .line 118
    add-long/2addr v8, v6

    .line 119
    cmp-long v10, v8, v2

    .line 120
    .line 121
    if-gtz v10, :cond_5

    .line 122
    .line 123
    iget-object v0, v0, Laeaj;->f:Laeaj;

    .line 124
    .line 125
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 126
    .line 127
    .line 128
    move-wide v6, v8

    .line 129
    goto :goto_3

    .line 130
    :cond_5
    if-eqz v0, :cond_8

    .line 131
    .line 132
    :goto_4
    cmp-long v8, v6, v4

    .line 133
    .line 134
    if-gez v8, :cond_8

    .line 135
    .line 136
    iget-object v8, v0, Laeaj;->a:[B

    .line 137
    .line 138
    iget v9, v0, Laeaj;->c:I

    .line 139
    .line 140
    int-to-long v9, v9

    .line 141
    iget v11, v0, Laeaj;->b:I

    .line 142
    .line 143
    int-to-long v11, v11

    .line 144
    add-long/2addr v11, v4

    .line 145
    sub-long/2addr v11, v6

    .line 146
    invoke-static {v9, v10, v11, v12}, Ljava/lang/Math;->min(JJ)J

    .line 147
    .line 148
    .line 149
    move-result-wide v9

    .line 150
    long-to-int v9, v9

    .line 151
    iget v10, v0, Laeaj;->b:I

    .line 152
    .line 153
    int-to-long v10, v10

    .line 154
    add-long/2addr v10, v2

    .line 155
    sub-long/2addr v10, v6

    .line 156
    long-to-int v2, v10

    .line 157
    :goto_5
    if-ge v2, v9, :cond_7

    .line 158
    .line 159
    aget-byte v3, v8, v2

    .line 160
    .line 161
    if-ne v3, v1, :cond_6

    .line 162
    .line 163
    iget v0, v0, Laeaj;->b:I

    .line 164
    .line 165
    sub-int/2addr v2, v0

    .line 166
    int-to-long v0, v2

    .line 167
    add-long v11, v0, v6

    .line 168
    .line 169
    goto :goto_6

    .line 170
    :cond_6
    add-int/lit8 v2, v2, 0x1

    .line 171
    .line 172
    goto :goto_5

    .line 173
    :cond_7
    iget v2, v0, Laeaj;->c:I

    .line 174
    .line 175
    iget v3, v0, Laeaj;->b:I

    .line 176
    .line 177
    sub-int/2addr v2, v3

    .line 178
    int-to-long v2, v2

    .line 179
    add-long/2addr v6, v2

    .line 180
    iget-object v0, v0, Laeaj;->f:Laeaj;

    .line 181
    .line 182
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 183
    .line 184
    .line 185
    move-wide v2, v6

    .line 186
    goto :goto_4

    .line 187
    :cond_8
    const-wide/16 v11, -0x1

    .line 188
    .line 189
    :goto_6
    return-wide v11

    .line 190
    :cond_9
    iget-wide v0, p0, Ladzg;->b:J

    .line 191
    .line 192
    new-instance v6, Ljava/lang/StringBuilder;

    .line 193
    .line 194
    const-string v7, "size="

    .line 195
    .line 196
    invoke-direct {v6, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 197
    .line 198
    .line 199
    invoke-virtual {v6, v0, v1}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 200
    .line 201
    .line 202
    const-string v0, " fromIndex="

    .line 203
    .line 204
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 205
    .line 206
    .line 207
    invoke-virtual {v6, v2, v3}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 208
    .line 209
    .line 210
    const-string v0, " toIndex="

    .line 211
    .line 212
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 213
    .line 214
    .line 215
    invoke-virtual {v6, v4, v5}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 216
    .line 217
    .line 218
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 219
    .line 220
    .line 221
    move-result-object v0

    .line 222
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 223
    .line 224
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 225
    .line 226
    .line 227
    throw v1
.end method

.method public final jV()Laeaq;
    .locals 0

    .line 1
    sget-object p0, Laeaq;->k:Laeaq;

    .line 2
    .line 3
    return-object p0
.end method

.method public final jW(Ladzg;J)V
    .locals 8

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "source"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    if-eq p1, p0, :cond_18

    .line 9
    .line 10
    iget-wide v0, p1, Ladzg;->b:J

    .line 11
    .line 12
    const-wide/16 v2, 0x0

    .line 13
    .line 14
    move-wide v4, p2

    .line 15
    invoke-static/range {v0 .. v5}, Ladzx;->k(JJJ)V

    .line 16
    .line 17
    .line 18
    :goto_0
    const-wide/16 v0, 0x0

    .line 19
    .line 20
    cmp-long v0, p2, v0

    .line 21
    .line 22
    if-lez v0, :cond_17

    .line 23
    .line 24
    iget-object v0, p1, Ladzg;->a:Laeaj;

    .line 25
    .line 26
    if-nez v0, :cond_1

    .line 27
    .line 28
    invoke-static {}, Lacyo;->g()V

    .line 29
    .line 30
    .line 31
    :cond_1
    iget v0, v0, Laeaj;->c:I

    .line 32
    .line 33
    iget-object v1, p1, Ladzg;->a:Laeaj;

    .line 34
    .line 35
    if-nez v1, :cond_2

    .line 36
    .line 37
    invoke-static {}, Lacyo;->g()V

    .line 38
    .line 39
    .line 40
    :cond_2
    iget v1, v1, Laeaj;->b:I

    .line 41
    .line 42
    sub-int/2addr v0, v1

    .line 43
    int-to-long v0, v0

    .line 44
    cmp-long v0, p2, v0

    .line 45
    .line 46
    const/4 v1, 0x0

    .line 47
    if-gez v0, :cond_b

    .line 48
    .line 49
    iget-object v0, p0, Ladzg;->a:Laeaj;

    .line 50
    .line 51
    if-eqz v0, :cond_3

    .line 52
    .line 53
    iget-object v0, v0, Laeaj;->g:Laeaj;

    .line 54
    .line 55
    goto :goto_1

    .line 56
    :cond_3
    const/4 v0, 0x0

    .line 57
    :goto_1
    long-to-int v2, p2

    .line 58
    if-eqz v0, :cond_6

    .line 59
    .line 60
    iget-boolean v3, v0, Laeaj;->e:Z

    .line 61
    .line 62
    if-eqz v3, :cond_6

    .line 63
    .line 64
    iget v3, v0, Laeaj;->c:I

    .line 65
    .line 66
    int-to-long v3, v3

    .line 67
    add-long/2addr v3, p2

    .line 68
    iget-boolean v5, v0, Laeaj;->d:Z

    .line 69
    .line 70
    if-eqz v5, :cond_4

    .line 71
    .line 72
    move v5, v1

    .line 73
    goto :goto_2

    .line 74
    :cond_4
    iget v5, v0, Laeaj;->b:I

    .line 75
    .line 76
    :goto_2
    int-to-long v5, v5

    .line 77
    sub-long/2addr v3, v5

    .line 78
    const-wide/16 v5, 0x2000

    .line 79
    .line 80
    cmp-long v3, v3, v5

    .line 81
    .line 82
    if-gtz v3, :cond_6

    .line 83
    .line 84
    iget-object v1, p1, Ladzg;->a:Laeaj;

    .line 85
    .line 86
    if-nez v1, :cond_5

    .line 87
    .line 88
    invoke-static {}, Lacyo;->g()V

    .line 89
    .line 90
    .line 91
    :cond_5
    invoke-virtual {v1, v0, v2}, Laeaj;->c(Laeaj;I)V

    .line 92
    .line 93
    .line 94
    iget-wide v0, p1, Ladzg;->b:J

    .line 95
    .line 96
    sub-long/2addr v0, p2

    .line 97
    iput-wide v0, p1, Ladzg;->b:J

    .line 98
    .line 99
    iget-wide v0, p0, Ladzg;->b:J

    .line 100
    .line 101
    add-long/2addr v0, p2

    .line 102
    iput-wide v0, p0, Ladzg;->b:J

    .line 103
    .line 104
    return-void

    .line 105
    :cond_6
    iget-object v0, p1, Ladzg;->a:Laeaj;

    .line 106
    .line 107
    if-nez v0, :cond_7

    .line 108
    .line 109
    invoke-static {}, Lacyo;->g()V

    .line 110
    .line 111
    .line 112
    :cond_7
    iget v3, v0, Laeaj;->c:I

    .line 113
    .line 114
    iget v4, v0, Laeaj;->b:I

    .line 115
    .line 116
    sub-int/2addr v3, v4

    .line 117
    if-gt v2, v3, :cond_a

    .line 118
    .line 119
    const/16 v3, 0x400

    .line 120
    .line 121
    if-lt v2, v3, :cond_8

    .line 122
    .line 123
    invoke-virtual {v0}, Laeaj;->b()Laeaj;

    .line 124
    .line 125
    .line 126
    move-result-object v3

    .line 127
    goto :goto_3

    .line 128
    :cond_8
    invoke-static {}, Laeak;->a()Laeaj;

    .line 129
    .line 130
    .line 131
    move-result-object v3

    .line 132
    iget-object v4, v0, Laeaj;->a:[B

    .line 133
    .line 134
    iget-object v5, v3, Laeaj;->a:[B

    .line 135
    .line 136
    iget v6, v0, Laeaj;->b:I

    .line 137
    .line 138
    add-int v7, v6, v2

    .line 139
    .line 140
    invoke-static {v4, v5, v1, v6, v7}, Lacsp;->x([B[BIII)V

    .line 141
    .line 142
    .line 143
    :goto_3
    iget v4, v3, Laeaj;->b:I

    .line 144
    .line 145
    add-int/2addr v4, v2

    .line 146
    iput v4, v3, Laeaj;->c:I

    .line 147
    .line 148
    iget v4, v0, Laeaj;->b:I

    .line 149
    .line 150
    add-int/2addr v4, v2

    .line 151
    iput v4, v0, Laeaj;->b:I

    .line 152
    .line 153
    iget-object v0, v0, Laeaj;->g:Laeaj;

    .line 154
    .line 155
    if-nez v0, :cond_9

    .line 156
    .line 157
    invoke-static {}, Lacyo;->g()V

    .line 158
    .line 159
    .line 160
    :cond_9
    invoke-virtual {v0, v3}, Laeaj;->d(Laeaj;)V

    .line 161
    .line 162
    .line 163
    iput-object v3, p1, Ladzg;->a:Laeaj;

    .line 164
    .line 165
    goto :goto_4

    .line 166
    :cond_a
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 167
    .line 168
    const-string p1, "byteCount out of range"

    .line 169
    .line 170
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 171
    .line 172
    .line 173
    throw p0

    .line 174
    :cond_b
    :goto_4
    iget-object v0, p1, Ladzg;->a:Laeaj;

    .line 175
    .line 176
    if-nez v0, :cond_c

    .line 177
    .line 178
    invoke-static {}, Lacyo;->g()V

    .line 179
    .line 180
    .line 181
    :cond_c
    iget v2, v0, Laeaj;->c:I

    .line 182
    .line 183
    iget v3, v0, Laeaj;->b:I

    .line 184
    .line 185
    sub-int/2addr v2, v3

    .line 186
    invoke-virtual {v0}, Laeaj;->a()Laeaj;

    .line 187
    .line 188
    .line 189
    move-result-object v3

    .line 190
    iput-object v3, p1, Ladzg;->a:Laeaj;

    .line 191
    .line 192
    iget-object v3, p0, Ladzg;->a:Laeaj;

    .line 193
    .line 194
    if-nez v3, :cond_d

    .line 195
    .line 196
    iput-object v0, p0, Ladzg;->a:Laeaj;

    .line 197
    .line 198
    iput-object v0, v0, Laeaj;->g:Laeaj;

    .line 199
    .line 200
    iget-object v1, v0, Laeaj;->g:Laeaj;

    .line 201
    .line 202
    iput-object v1, v0, Laeaj;->f:Laeaj;

    .line 203
    .line 204
    goto :goto_5

    .line 205
    :cond_d
    iget-object v3, v3, Laeaj;->g:Laeaj;

    .line 206
    .line 207
    if-nez v3, :cond_e

    .line 208
    .line 209
    invoke-static {}, Lacyo;->g()V

    .line 210
    .line 211
    .line 212
    :cond_e
    invoke-virtual {v3, v0}, Laeaj;->d(Laeaj;)V

    .line 213
    .line 214
    .line 215
    iget-object v3, v0, Laeaj;->g:Laeaj;

    .line 216
    .line 217
    if-eq v3, v0, :cond_16

    .line 218
    .line 219
    if-nez v3, :cond_f

    .line 220
    .line 221
    invoke-static {}, Lacyo;->g()V

    .line 222
    .line 223
    .line 224
    :cond_f
    iget-boolean v3, v3, Laeaj;->e:Z

    .line 225
    .line 226
    if-eqz v3, :cond_15

    .line 227
    .line 228
    iget v3, v0, Laeaj;->c:I

    .line 229
    .line 230
    iget v4, v0, Laeaj;->b:I

    .line 231
    .line 232
    sub-int/2addr v3, v4

    .line 233
    iget-object v4, v0, Laeaj;->g:Laeaj;

    .line 234
    .line 235
    if-nez v4, :cond_10

    .line 236
    .line 237
    invoke-static {}, Lacyo;->g()V

    .line 238
    .line 239
    .line 240
    :cond_10
    iget v4, v4, Laeaj;->c:I

    .line 241
    .line 242
    rsub-int v4, v4, 0x2000

    .line 243
    .line 244
    iget-object v5, v0, Laeaj;->g:Laeaj;

    .line 245
    .line 246
    if-nez v5, :cond_11

    .line 247
    .line 248
    invoke-static {}, Lacyo;->g()V

    .line 249
    .line 250
    .line 251
    :cond_11
    iget-boolean v5, v5, Laeaj;->d:Z

    .line 252
    .line 253
    if-nez v5, :cond_13

    .line 254
    .line 255
    iget-object v1, v0, Laeaj;->g:Laeaj;

    .line 256
    .line 257
    if-nez v1, :cond_12

    .line 258
    .line 259
    invoke-static {}, Lacyo;->g()V

    .line 260
    .line 261
    .line 262
    :cond_12
    iget v1, v1, Laeaj;->b:I

    .line 263
    .line 264
    :cond_13
    add-int/2addr v4, v1

    .line 265
    if-gt v3, v4, :cond_15

    .line 266
    .line 267
    iget-object v1, v0, Laeaj;->g:Laeaj;

    .line 268
    .line 269
    if-nez v1, :cond_14

    .line 270
    .line 271
    invoke-static {}, Lacyo;->g()V

    .line 272
    .line 273
    .line 274
    :cond_14
    invoke-virtual {v0, v1, v3}, Laeaj;->c(Laeaj;I)V

    .line 275
    .line 276
    .line 277
    invoke-virtual {v0}, Laeaj;->a()Laeaj;

    .line 278
    .line 279
    .line 280
    invoke-static {v0}, Laeak;->b(Laeaj;)V

    .line 281
    .line 282
    .line 283
    :cond_15
    :goto_5
    int-to-long v0, v2

    .line 284
    iget-wide v2, p1, Ladzg;->b:J

    .line 285
    .line 286
    sub-long/2addr v2, v0

    .line 287
    iput-wide v2, p1, Ladzg;->b:J

    .line 288
    .line 289
    iget-wide v2, p0, Ladzg;->b:J

    .line 290
    .line 291
    add-long/2addr v2, v0

    .line 292
    iput-wide v2, p0, Ladzg;->b:J

    .line 293
    .line 294
    sub-long/2addr p2, v0

    .line 295
    goto/16 :goto_0

    .line 296
    .line 297
    :cond_16
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 298
    .line 299
    const-string p1, "cannot compact"

    .line 300
    .line 301
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 302
    .line 303
    .line 304
    throw p0

    .line 305
    :cond_17
    return-void

    .line 306
    :cond_18
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 307
    .line 308
    const-string p1, "source == this"

    .line 309
    .line 310
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 311
    .line 312
    .line 313
    throw p0
.end method

.method public final k(Ladzj;)J
    .locals 2

    .line 1
    const-string v0, "targetBytes"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-wide/16 v0, 0x0

    .line 7
    .line 8
    invoke-virtual {p0, p1, v0, v1}, Ladzg;->l(Ladzj;J)J

    .line 9
    .line 10
    .line 11
    move-result-wide p0

    .line 12
    return-wide p0
.end method

.method public final l(Ladzj;J)J
    .locals 11

    .line 1
    const-string v0, "targetBytes"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-wide/16 v0, 0x0

    .line 7
    .line 8
    cmp-long v2, p2, v0

    .line 9
    .line 10
    if-ltz v2, :cond_10

    .line 11
    .line 12
    iget-object v2, p0, Ladzg;->a:Laeaj;

    .line 13
    .line 14
    const-wide/16 v3, -0x1

    .line 15
    .line 16
    if-eqz v2, :cond_f

    .line 17
    .line 18
    iget-wide v5, p0, Ladzg;->b:J

    .line 19
    .line 20
    sub-long v7, v5, p2

    .line 21
    .line 22
    cmp-long v7, v7, p2

    .line 23
    .line 24
    const/4 v8, 0x2

    .line 25
    const/4 v9, 0x0

    .line 26
    const/4 v10, 0x1

    .line 27
    if-gez v7, :cond_7

    .line 28
    .line 29
    :goto_0
    cmp-long v0, v5, p2

    .line 30
    .line 31
    if-lez v0, :cond_0

    .line 32
    .line 33
    iget-object v2, v2, Laeaj;->g:Laeaj;

    .line 34
    .line 35
    invoke-static {v2}, Lacyo;->c(Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    iget v0, v2, Laeaj;->c:I

    .line 39
    .line 40
    iget v1, v2, Laeaj;->b:I

    .line 41
    .line 42
    sub-int/2addr v0, v1

    .line 43
    int-to-long v0, v0

    .line 44
    sub-long/2addr v5, v0

    .line 45
    goto :goto_0

    .line 46
    :cond_0
    if-eqz v2, :cond_f

    .line 47
    .line 48
    invoke-virtual {p1}, Ladzj;->c()I

    .line 49
    .line 50
    .line 51
    move-result v0

    .line 52
    if-ne v0, v8, :cond_3

    .line 53
    .line 54
    invoke-virtual {p1, v9}, Ladzj;->a(I)B

    .line 55
    .line 56
    .line 57
    move-result v0

    .line 58
    invoke-virtual {p1, v10}, Ladzj;->a(I)B

    .line 59
    .line 60
    .line 61
    move-result p1

    .line 62
    :goto_1
    iget-wide v7, p0, Ladzg;->b:J

    .line 63
    .line 64
    cmp-long v1, v5, v7

    .line 65
    .line 66
    if-gez v1, :cond_f

    .line 67
    .line 68
    iget-object v1, v2, Laeaj;->a:[B

    .line 69
    .line 70
    iget v7, v2, Laeaj;->b:I

    .line 71
    .line 72
    int-to-long v7, v7

    .line 73
    add-long/2addr v7, p2

    .line 74
    iget p2, v2, Laeaj;->c:I

    .line 75
    .line 76
    sub-long/2addr v7, v5

    .line 77
    long-to-int p3, v7

    .line 78
    :goto_2
    if-ge p3, p2, :cond_2

    .line 79
    .line 80
    aget-byte v7, v1, p3

    .line 81
    .line 82
    if-eq v7, v0, :cond_1

    .line 83
    .line 84
    if-eq v7, p1, :cond_1

    .line 85
    .line 86
    add-int/lit8 p3, p3, 0x1

    .line 87
    .line 88
    goto :goto_2

    .line 89
    :cond_1
    iget p0, v2, Laeaj;->b:I

    .line 90
    .line 91
    goto :goto_6

    .line 92
    :cond_2
    iget p2, v2, Laeaj;->c:I

    .line 93
    .line 94
    iget p3, v2, Laeaj;->b:I

    .line 95
    .line 96
    sub-int/2addr p2, p3

    .line 97
    int-to-long p2, p2

    .line 98
    add-long/2addr v5, p2

    .line 99
    iget-object v2, v2, Laeaj;->f:Laeaj;

    .line 100
    .line 101
    invoke-static {v2}, Lacyo;->c(Ljava/lang/Object;)V

    .line 102
    .line 103
    .line 104
    move-wide p2, v5

    .line 105
    goto :goto_1

    .line 106
    :cond_3
    iget-object p1, p1, Ladzj;->b:[B

    .line 107
    .line 108
    :goto_3
    iget-wide v0, p0, Ladzg;->b:J

    .line 109
    .line 110
    cmp-long v0, v5, v0

    .line 111
    .line 112
    if-gez v0, :cond_f

    .line 113
    .line 114
    iget-object v0, v2, Laeaj;->a:[B

    .line 115
    .line 116
    iget v1, v2, Laeaj;->b:I

    .line 117
    .line 118
    int-to-long v7, v1

    .line 119
    add-long/2addr v7, p2

    .line 120
    iget p2, v2, Laeaj;->c:I

    .line 121
    .line 122
    sub-long/2addr v7, v5

    .line 123
    long-to-int p3, v7

    .line 124
    :goto_4
    if-ge p3, p2, :cond_6

    .line 125
    .line 126
    aget-byte v1, v0, p3

    .line 127
    .line 128
    array-length v7, p1

    .line 129
    move v8, v9

    .line 130
    :goto_5
    if-ge v8, v7, :cond_5

    .line 131
    .line 132
    aget-byte v10, p1, v8

    .line 133
    .line 134
    if-ne v1, v10, :cond_4

    .line 135
    .line 136
    iget p0, v2, Laeaj;->b:I

    .line 137
    .line 138
    :goto_6
    sub-int/2addr p3, p0

    .line 139
    int-to-long p0, p3

    .line 140
    add-long v3, p0, v5

    .line 141
    .line 142
    return-wide v3

    .line 143
    :cond_4
    add-int/lit8 v8, v8, 0x1

    .line 144
    .line 145
    goto :goto_5

    .line 146
    :cond_5
    add-int/lit8 p3, p3, 0x1

    .line 147
    .line 148
    goto :goto_4

    .line 149
    :cond_6
    iget p2, v2, Laeaj;->c:I

    .line 150
    .line 151
    iget p3, v2, Laeaj;->b:I

    .line 152
    .line 153
    sub-int/2addr p2, p3

    .line 154
    int-to-long p2, p2

    .line 155
    add-long/2addr v5, p2

    .line 156
    iget-object v2, v2, Laeaj;->f:Laeaj;

    .line 157
    .line 158
    invoke-static {v2}, Lacyo;->c(Ljava/lang/Object;)V

    .line 159
    .line 160
    .line 161
    move-wide p2, v5

    .line 162
    goto :goto_3

    .line 163
    :cond_7
    :goto_7
    iget v5, v2, Laeaj;->c:I

    .line 164
    .line 165
    iget v6, v2, Laeaj;->b:I

    .line 166
    .line 167
    sub-int/2addr v5, v6

    .line 168
    int-to-long v5, v5

    .line 169
    add-long/2addr v5, v0

    .line 170
    cmp-long v7, v5, p2

    .line 171
    .line 172
    if-gtz v7, :cond_8

    .line 173
    .line 174
    iget-object v2, v2, Laeaj;->f:Laeaj;

    .line 175
    .line 176
    invoke-static {v2}, Lacyo;->c(Ljava/lang/Object;)V

    .line 177
    .line 178
    .line 179
    move-wide v0, v5

    .line 180
    goto :goto_7

    .line 181
    :cond_8
    if-eqz v2, :cond_f

    .line 182
    .line 183
    invoke-virtual {p1}, Ladzj;->c()I

    .line 184
    .line 185
    .line 186
    move-result v5

    .line 187
    if-ne v5, v8, :cond_b

    .line 188
    .line 189
    invoke-virtual {p1, v9}, Ladzj;->a(I)B

    .line 190
    .line 191
    .line 192
    move-result v5

    .line 193
    invoke-virtual {p1, v10}, Ladzj;->a(I)B

    .line 194
    .line 195
    .line 196
    move-result p1

    .line 197
    :goto_8
    iget-wide v6, p0, Ladzg;->b:J

    .line 198
    .line 199
    cmp-long v6, v0, v6

    .line 200
    .line 201
    if-gez v6, :cond_f

    .line 202
    .line 203
    iget-object v6, v2, Laeaj;->a:[B

    .line 204
    .line 205
    iget v7, v2, Laeaj;->b:I

    .line 206
    .line 207
    int-to-long v7, v7

    .line 208
    add-long/2addr v7, p2

    .line 209
    iget p2, v2, Laeaj;->c:I

    .line 210
    .line 211
    sub-long/2addr v7, v0

    .line 212
    long-to-int p3, v7

    .line 213
    :goto_9
    if-ge p3, p2, :cond_a

    .line 214
    .line 215
    aget-byte v7, v6, p3

    .line 216
    .line 217
    if-eq v7, v5, :cond_9

    .line 218
    .line 219
    if-eq v7, p1, :cond_9

    .line 220
    .line 221
    add-int/lit8 p3, p3, 0x1

    .line 222
    .line 223
    goto :goto_9

    .line 224
    :cond_9
    iget p0, v2, Laeaj;->b:I

    .line 225
    .line 226
    goto :goto_d

    .line 227
    :cond_a
    iget p2, v2, Laeaj;->c:I

    .line 228
    .line 229
    iget p3, v2, Laeaj;->b:I

    .line 230
    .line 231
    sub-int/2addr p2, p3

    .line 232
    int-to-long p2, p2

    .line 233
    add-long/2addr v0, p2

    .line 234
    iget-object v2, v2, Laeaj;->f:Laeaj;

    .line 235
    .line 236
    invoke-static {v2}, Lacyo;->c(Ljava/lang/Object;)V

    .line 237
    .line 238
    .line 239
    move-wide p2, v0

    .line 240
    goto :goto_8

    .line 241
    :cond_b
    iget-object p1, p1, Ladzj;->b:[B

    .line 242
    .line 243
    :goto_a
    iget-wide v5, p0, Ladzg;->b:J

    .line 244
    .line 245
    cmp-long v5, v0, v5

    .line 246
    .line 247
    if-gez v5, :cond_f

    .line 248
    .line 249
    iget-object v5, v2, Laeaj;->a:[B

    .line 250
    .line 251
    iget v6, v2, Laeaj;->b:I

    .line 252
    .line 253
    int-to-long v6, v6

    .line 254
    add-long/2addr v6, p2

    .line 255
    iget p2, v2, Laeaj;->c:I

    .line 256
    .line 257
    sub-long/2addr v6, v0

    .line 258
    long-to-int p3, v6

    .line 259
    :goto_b
    if-ge p3, p2, :cond_e

    .line 260
    .line 261
    aget-byte v6, v5, p3

    .line 262
    .line 263
    array-length v7, p1

    .line 264
    move v8, v9

    .line 265
    :goto_c
    if-ge v8, v7, :cond_d

    .line 266
    .line 267
    aget-byte v10, p1, v8

    .line 268
    .line 269
    if-ne v6, v10, :cond_c

    .line 270
    .line 271
    iget p0, v2, Laeaj;->b:I

    .line 272
    .line 273
    :goto_d
    sub-int/2addr p3, p0

    .line 274
    int-to-long p0, p3

    .line 275
    add-long v3, p0, v0

    .line 276
    .line 277
    goto :goto_e

    .line 278
    :cond_c
    add-int/lit8 v8, v8, 0x1

    .line 279
    .line 280
    goto :goto_c

    .line 281
    :cond_d
    add-int/lit8 p3, p3, 0x1

    .line 282
    .line 283
    goto :goto_b

    .line 284
    :cond_e
    iget p2, v2, Laeaj;->c:I

    .line 285
    .line 286
    iget p3, v2, Laeaj;->b:I

    .line 287
    .line 288
    sub-int/2addr p2, p3

    .line 289
    int-to-long p2, p2

    .line 290
    add-long/2addr v0, p2

    .line 291
    iget-object v2, v2, Laeaj;->f:Laeaj;

    .line 292
    .line 293
    invoke-static {v2}, Lacyo;->c(Ljava/lang/Object;)V

    .line 294
    .line 295
    .line 296
    move-wide p2, v0

    .line 297
    goto :goto_a

    .line 298
    :cond_f
    :goto_e
    return-wide v3

    .line 299
    :cond_10
    const-string p0, "fromIndex < 0: "

    .line 300
    .line 301
    invoke-static {p2, p3, p0}, La;->co(JLjava/lang/String;)Ljava/lang/String;

    .line 302
    .line 303
    .line 304
    move-result-object p0

    .line 305
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 306
    .line 307
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 308
    .line 309
    .line 310
    throw p1
.end method

.method public final m()J
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final n()Ljava/io/InputStream;
    .locals 1

    .line 1
    new-instance v0, Ladzf;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Ladzf;-><init>(Ladzg;)V

    .line 4
    .line 5
    .line 6
    return-object v0
.end method

.method public final o(JLjava/nio/charset/Charset;)Ljava/lang/String;
    .locals 7

    .line 1
    if-nez p3, :cond_0

    .line 2
    .line 3
    const-string v0, "charset"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    const-wide/16 v0, 0x0

    .line 9
    .line 10
    cmp-long v0, p1, v0

    .line 11
    .line 12
    if-ltz v0, :cond_6

    .line 13
    .line 14
    const-wide/32 v1, 0x7fffffff

    .line 15
    .line 16
    .line 17
    cmp-long v1, p1, v1

    .line 18
    .line 19
    if-gtz v1, :cond_6

    .line 20
    .line 21
    iget-wide v1, p0, Ladzg;->b:J

    .line 22
    .line 23
    cmp-long v1, v1, p1

    .line 24
    .line 25
    if-ltz v1, :cond_5

    .line 26
    .line 27
    if-nez v0, :cond_1

    .line 28
    .line 29
    const-string p0, ""

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_1
    iget-object v0, p0, Ladzg;->a:Laeaj;

    .line 33
    .line 34
    if-nez v0, :cond_2

    .line 35
    .line 36
    invoke-static {}, Lacyo;->g()V

    .line 37
    .line 38
    .line 39
    :cond_2
    iget v1, v0, Laeaj;->b:I

    .line 40
    .line 41
    int-to-long v2, v1

    .line 42
    add-long/2addr v2, p1

    .line 43
    iget v4, v0, Laeaj;->c:I

    .line 44
    .line 45
    int-to-long v5, v4

    .line 46
    cmp-long v2, v2, v5

    .line 47
    .line 48
    if-lez v2, :cond_3

    .line 49
    .line 50
    new-instance v0, Ljava/lang/String;

    .line 51
    .line 52
    invoke-virtual {p0, p1, p2}, Ladzg;->F(J)[B

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    invoke-direct {v0, p0, p3}, Ljava/lang/String;-><init>([BLjava/nio/charset/Charset;)V

    .line 57
    .line 58
    .line 59
    move-object p0, v0

    .line 60
    goto :goto_0

    .line 61
    :cond_3
    new-instance v2, Ljava/lang/String;

    .line 62
    .line 63
    iget-object v3, v0, Laeaj;->a:[B

    .line 64
    .line 65
    long-to-int v5, p1

    .line 66
    invoke-direct {v2, v3, v1, v5, p3}, Ljava/lang/String;-><init>([BIILjava/nio/charset/Charset;)V

    .line 67
    .line 68
    .line 69
    add-int/2addr v1, v5

    .line 70
    iput v1, v0, Laeaj;->b:I

    .line 71
    .line 72
    iget-wide v5, p0, Ladzg;->b:J

    .line 73
    .line 74
    sub-long/2addr v5, p1

    .line 75
    iput-wide v5, p0, Ladzg;->b:J

    .line 76
    .line 77
    if-ne v1, v4, :cond_4

    .line 78
    .line 79
    invoke-virtual {v0}, Laeaj;->a()Laeaj;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    iput-object p1, p0, Ladzg;->a:Laeaj;

    .line 84
    .line 85
    invoke-static {v0}, Laeak;->b(Laeaj;)V

    .line 86
    .line 87
    .line 88
    :cond_4
    move-object p0, v2

    .line 89
    :goto_0
    return-object p0

    .line 90
    :cond_5
    new-instance p0, Ljava/io/EOFException;

    .line 91
    .line 92
    invoke-direct {p0}, Ljava/io/EOFException;-><init>()V

    .line 93
    .line 94
    .line 95
    throw p0

    .line 96
    :cond_6
    const-string p0, "byteCount: "

    .line 97
    .line 98
    invoke-static {p1, p2, p0}, La;->co(JLjava/lang/String;)Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 103
    .line 104
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    throw p1
.end method

.method public final p()Ljava/lang/String;
    .locals 3

    .line 1
    iget-wide v0, p0, Ladzg;->b:J

    .line 2
    .line 3
    sget-object v2, Ladan;->a:Ljava/nio/charset/Charset;

    .line 4
    .line 5
    invoke-virtual {p0, v0, v1, v2}, Ladzg;->o(JLjava/nio/charset/Charset;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final q(J)Ljava/lang/String;
    .locals 1

    .line 1
    sget-object v0, Ladan;->a:Ljava/nio/charset/Charset;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2, v0}, Ladzg;->o(JLjava/nio/charset/Charset;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final r(J)Ljava/lang/String;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final read(Ljava/nio/ByteBuffer;)I
    .locals 6

    .line 1
    const-string v0, "sink"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Ladzg;->a:Laeaj;

    .line 7
    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    const/4 p0, -0x1

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-virtual {p1}, Ljava/nio/ByteBuffer;->remaining()I

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    iget v2, v0, Laeaj;->c:I

    .line 17
    .line 18
    iget v3, v0, Laeaj;->b:I

    .line 19
    .line 20
    sub-int/2addr v2, v3

    .line 21
    invoke-static {v1, v2}, Ljava/lang/Math;->min(II)I

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    iget-object v2, v0, Laeaj;->a:[B

    .line 26
    .line 27
    iget v3, v0, Laeaj;->b:I

    .line 28
    .line 29
    invoke-virtual {p1, v2, v3, v1}, Ljava/nio/ByteBuffer;->put([BII)Ljava/nio/ByteBuffer;

    .line 30
    .line 31
    .line 32
    iget p1, v0, Laeaj;->b:I

    .line 33
    .line 34
    add-int/2addr p1, v1

    .line 35
    iput p1, v0, Laeaj;->b:I

    .line 36
    .line 37
    iget-wide v2, p0, Ladzg;->b:J

    .line 38
    .line 39
    int-to-long v4, v1

    .line 40
    sub-long/2addr v2, v4

    .line 41
    iput-wide v2, p0, Ladzg;->b:J

    .line 42
    .line 43
    iget v2, v0, Laeaj;->c:I

    .line 44
    .line 45
    if-ne p1, v2, :cond_1

    .line 46
    .line 47
    invoke-virtual {v0}, Laeaj;->a()Laeaj;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    iput-object p1, p0, Ladzg;->a:Laeaj;

    .line 52
    .line 53
    invoke-static {v0}, Laeak;->b(Laeaj;)V

    .line 54
    .line 55
    .line 56
    :cond_1
    move p0, v1

    .line 57
    :goto_0
    return p0
.end method

.method public final s()Ladzj;
    .locals 2

    .line 1
    iget-wide v0, p0, Ladzg;->b:J

    .line 2
    .line 3
    invoke-virtual {p0, v0, v1}, Ladzg;->t(J)Ladzj;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final t(J)Ladzj;
    .locals 2

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    cmp-long v0, p1, v0

    .line 4
    .line 5
    if-ltz v0, :cond_2

    .line 6
    .line 7
    const-wide/32 v0, 0x7fffffff

    .line 8
    .line 9
    .line 10
    cmp-long v0, p1, v0

    .line 11
    .line 12
    if-gtz v0, :cond_2

    .line 13
    .line 14
    iget-wide v0, p0, Ladzg;->b:J

    .line 15
    .line 16
    cmp-long v0, v0, p1

    .line 17
    .line 18
    if-ltz v0, :cond_1

    .line 19
    .line 20
    const-wide/16 v0, 0x1000

    .line 21
    .line 22
    cmp-long v0, p1, v0

    .line 23
    .line 24
    if-ltz v0, :cond_0

    .line 25
    .line 26
    long-to-int v0, p1

    .line 27
    invoke-virtual {p0, v0}, Ladzg;->v(I)Ladzj;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    invoke-virtual {p0, p1, p2}, Ladzg;->B(J)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    new-instance v0, Ladzj;

    .line 36
    .line 37
    invoke-virtual {p0, p1, p2}, Ladzg;->F(J)[B

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    invoke-direct {v0, p0}, Ladzj;-><init>([B)V

    .line 42
    .line 43
    .line 44
    :goto_0
    return-object v0

    .line 45
    :cond_1
    new-instance p0, Ljava/io/EOFException;

    .line 46
    .line 47
    invoke-direct {p0}, Ljava/io/EOFException;-><init>()V

    .line 48
    .line 49
    .line 50
    throw p0

    .line 51
    :cond_2
    const-string p0, "byteCount: "

    .line 52
    .line 53
    invoke-static {p1, p2, p0}, La;->co(JLjava/lang/String;)Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 58
    .line 59
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    throw p1
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-virtual {p0}, Ladzg;->u()Ladzj;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Ladzj;->toString()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final u()Ladzj;
    .locals 4

    .line 1
    iget-wide v0, p0, Ladzg;->b:J

    .line 2
    .line 3
    const-wide/32 v2, 0x7fffffff

    .line 4
    .line 5
    .line 6
    cmp-long v2, v0, v2

    .line 7
    .line 8
    if-gtz v2, :cond_0

    .line 9
    .line 10
    long-to-int v0, v0

    .line 11
    invoke-virtual {p0, v0}, Ladzg;->v(I)Ladzj;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0

    .line 16
    :cond_0
    const-string p0, "size > Int.MAX_VALUE: "

    .line 17
    .line 18
    invoke-static {v0, v1, p0}, La;->co(JLjava/lang/String;)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 23
    .line 24
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    throw v0
.end method

.method public final v(I)Ladzj;
    .locals 7

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    sget-object p0, Ladzj;->a:Ladzj;

    .line 4
    .line 5
    goto :goto_2

    .line 6
    :cond_0
    iget-wide v0, p0, Ladzg;->b:J

    .line 7
    .line 8
    const-wide/16 v2, 0x0

    .line 9
    .line 10
    int-to-long v4, p1

    .line 11
    invoke-static/range {v0 .. v5}, Ladzx;->k(JJJ)V

    .line 12
    .line 13
    .line 14
    iget-object v0, p0, Ladzg;->a:Laeaj;

    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    move v2, v1

    .line 18
    move v3, v2

    .line 19
    :goto_0
    if-ge v2, p1, :cond_2

    .line 20
    .line 21
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    iget v4, v0, Laeaj;->c:I

    .line 25
    .line 26
    iget v5, v0, Laeaj;->b:I

    .line 27
    .line 28
    if-eq v4, v5, :cond_1

    .line 29
    .line 30
    sub-int/2addr v4, v5

    .line 31
    add-int/2addr v2, v4

    .line 32
    add-int/lit8 v3, v3, 0x1

    .line 33
    .line 34
    iget-object v0, v0, Laeaj;->f:Laeaj;

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_1
    new-instance p0, Ljava/lang/AssertionError;

    .line 38
    .line 39
    const-string p1, "s.limit == s.pos"

    .line 40
    .line 41
    invoke-direct {p0, p1}, Ljava/lang/AssertionError;-><init>(Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    throw p0

    .line 45
    :cond_2
    new-array v0, v3, [[B

    .line 46
    .line 47
    shl-int/lit8 v2, v3, 0x1

    .line 48
    .line 49
    new-array v2, v2, [I

    .line 50
    .line 51
    iget-object p0, p0, Ladzg;->a:Laeaj;

    .line 52
    .line 53
    move v4, v1

    .line 54
    :goto_1
    if-ge v1, p1, :cond_3

    .line 55
    .line 56
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    iget-object v5, p0, Laeaj;->a:[B

    .line 60
    .line 61
    aput-object v5, v0, v4

    .line 62
    .line 63
    iget v5, p0, Laeaj;->c:I

    .line 64
    .line 65
    iget v6, p0, Laeaj;->b:I

    .line 66
    .line 67
    sub-int/2addr v5, v6

    .line 68
    add-int/2addr v1, v5

    .line 69
    invoke-static {v1, p1}, Ljava/lang/Math;->min(II)I

    .line 70
    .line 71
    .line 72
    move-result v5

    .line 73
    aput v5, v2, v4

    .line 74
    .line 75
    add-int v5, v4, v3

    .line 76
    .line 77
    iget v6, p0, Laeaj;->b:I

    .line 78
    .line 79
    aput v6, v2, v5

    .line 80
    .line 81
    const/4 v5, 0x1

    .line 82
    iput-boolean v5, p0, Laeaj;->d:Z

    .line 83
    .line 84
    add-int/2addr v4, v5

    .line 85
    iget-object p0, p0, Laeaj;->f:Laeaj;

    .line 86
    .line 87
    goto :goto_1

    .line 88
    :cond_3
    new-instance p0, Laeal;

    .line 89
    .line 90
    invoke-direct {p0, v0, v2}, Laeal;-><init>([[B[I)V

    .line 91
    .line 92
    .line 93
    :goto_2
    return-object p0
.end method

.method public final w(I)Laeaj;
    .locals 2

    .line 1
    if-lez p1, :cond_3

    .line 2
    .line 3
    const/16 v0, 0x2000

    .line 4
    .line 5
    if-gt p1, v0, :cond_3

    .line 6
    .line 7
    iget-object v1, p0, Ladzg;->a:Laeaj;

    .line 8
    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    invoke-static {}, Laeak;->a()Laeaj;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    iput-object p1, p0, Ladzg;->a:Laeaj;

    .line 16
    .line 17
    iput-object p1, p1, Laeaj;->g:Laeaj;

    .line 18
    .line 19
    iput-object p1, p1, Laeaj;->f:Laeaj;

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    iget-object p0, v1, Laeaj;->g:Laeaj;

    .line 23
    .line 24
    if-nez p0, :cond_1

    .line 25
    .line 26
    invoke-static {}, Lacyo;->g()V

    .line 27
    .line 28
    .line 29
    :cond_1
    iget v1, p0, Laeaj;->c:I

    .line 30
    .line 31
    add-int/2addr v1, p1

    .line 32
    if-gt v1, v0, :cond_2

    .line 33
    .line 34
    iget-boolean p1, p0, Laeaj;->e:Z

    .line 35
    .line 36
    if-eqz p1, :cond_2

    .line 37
    .line 38
    move-object p1, p0

    .line 39
    goto :goto_0

    .line 40
    :cond_2
    invoke-static {}, Laeak;->a()Laeaj;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    invoke-virtual {p0, p1}, Laeaj;->d(Laeaj;)V

    .line 45
    .line 46
    .line 47
    :goto_0
    return-object p1

    .line 48
    :cond_3
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 49
    .line 50
    const-string p1, "unexpected capacity"

    .line 51
    .line 52
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    throw p0
.end method

.method public final write(Ljava/nio/ByteBuffer;)I
    .locals 6

    .line 1
    const-string v0, "source"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p1}, Ljava/nio/ByteBuffer;->remaining()I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    move v1, v0

    .line 11
    :goto_0
    if-lez v1, :cond_0

    .line 12
    .line 13
    const/4 v2, 0x1

    .line 14
    invoke-virtual {p0, v2}, Ladzg;->w(I)Laeaj;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    iget v3, v2, Laeaj;->c:I

    .line 19
    .line 20
    rsub-int v3, v3, 0x2000

    .line 21
    .line 22
    invoke-static {v1, v3}, Ljava/lang/Math;->min(II)I

    .line 23
    .line 24
    .line 25
    move-result v3

    .line 26
    iget-object v4, v2, Laeaj;->a:[B

    .line 27
    .line 28
    iget v5, v2, Laeaj;->c:I

    .line 29
    .line 30
    invoke-virtual {p1, v4, v5, v3}, Ljava/nio/ByteBuffer;->get([BII)Ljava/nio/ByteBuffer;

    .line 31
    .line 32
    .line 33
    sub-int/2addr v1, v3

    .line 34
    iget v4, v2, Laeaj;->c:I

    .line 35
    .line 36
    add-int/2addr v4, v3

    .line 37
    iput v4, v2, Laeaj;->c:I

    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_0
    iget-wide v1, p0, Ladzg;->b:J

    .line 41
    .line 42
    int-to-long v3, v0

    .line 43
    add-long/2addr v1, v3

    .line 44
    iput-wide v1, p0, Ladzg;->b:J

    .line 45
    .line 46
    return v0
.end method

.method public final x()S
    .locals 11

    .line 1
    iget-wide v0, p0, Ladzg;->b:J

    .line 2
    .line 3
    const-wide/16 v2, 0x2

    .line 4
    .line 5
    cmp-long v0, v0, v2

    .line 6
    .line 7
    if-ltz v0, :cond_3

    .line 8
    .line 9
    iget-object v0, p0, Ladzg;->a:Laeaj;

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    invoke-static {}, Lacyo;->g()V

    .line 14
    .line 15
    .line 16
    :cond_0
    iget v1, v0, Laeaj;->b:I

    .line 17
    .line 18
    iget v2, v0, Laeaj;->c:I

    .line 19
    .line 20
    sub-int v3, v2, v1

    .line 21
    .line 22
    const/4 v4, 0x2

    .line 23
    if-ge v3, v4, :cond_1

    .line 24
    .line 25
    invoke-virtual {p0}, Ladzg;->d()B

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    and-int/lit16 v0, v0, 0xff

    .line 30
    .line 31
    shl-int/lit8 v0, v0, 0x8

    .line 32
    .line 33
    invoke-virtual {p0}, Ladzg;->d()B

    .line 34
    .line 35
    .line 36
    move-result p0

    .line 37
    and-int/lit16 p0, p0, 0xff

    .line 38
    .line 39
    or-int/2addr v0, p0

    .line 40
    int-to-short p0, v0

    .line 41
    goto :goto_1

    .line 42
    :cond_1
    iget-object v3, v0, Laeaj;->a:[B

    .line 43
    .line 44
    add-int/lit8 v5, v1, 0x1

    .line 45
    .line 46
    aget-byte v6, v3, v1

    .line 47
    .line 48
    and-int/lit16 v6, v6, 0xff

    .line 49
    .line 50
    shl-int/lit8 v6, v6, 0x8

    .line 51
    .line 52
    aget-byte v3, v3, v5

    .line 53
    .line 54
    and-int/lit16 v3, v3, 0xff

    .line 55
    .line 56
    iget-wide v7, p0, Ladzg;->b:J

    .line 57
    .line 58
    const-wide/16 v9, -0x2

    .line 59
    .line 60
    add-long/2addr v7, v9

    .line 61
    iput-wide v7, p0, Ladzg;->b:J

    .line 62
    .line 63
    add-int/2addr v1, v4

    .line 64
    if-ne v1, v2, :cond_2

    .line 65
    .line 66
    invoke-virtual {v0}, Laeaj;->a()Laeaj;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    iput-object v1, p0, Ladzg;->a:Laeaj;

    .line 71
    .line 72
    invoke-static {v0}, Laeak;->b(Laeaj;)V

    .line 73
    .line 74
    .line 75
    goto :goto_0

    .line 76
    :cond_2
    iput v1, v0, Laeaj;->b:I

    .line 77
    .line 78
    :goto_0
    or-int/2addr v6, v3

    .line 79
    int-to-short p0, v6

    .line 80
    :goto_1
    return p0

    .line 81
    :cond_3
    new-instance p0, Ljava/io/EOFException;

    .line 82
    .line 83
    invoke-direct {p0}, Ljava/io/EOFException;-><init>()V

    .line 84
    .line 85
    .line 86
    throw p0
.end method

.method public final y()S
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final z()V
    .locals 2

    .line 1
    iget-wide v0, p0, Ladzg;->b:J

    .line 2
    .line 3
    invoke-virtual {p0, v0, v1}, Ladzg;->B(J)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
