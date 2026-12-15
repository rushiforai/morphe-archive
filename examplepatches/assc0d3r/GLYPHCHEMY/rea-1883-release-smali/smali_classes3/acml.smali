.class final Lacml;
.super Lacge;
.source "PG"


# instance fields
.field a:I

.field final b:I

.field final c:[B

.field d:I


# direct methods
.method public constructor <init>([BII)V
    .locals 2

    .line 1
    invoke-direct {p0}, Lacge;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, -0x1

    .line 5
    iput v0, p0, Lacml;->d:I

    .line 6
    .line 7
    not-int v0, p2

    .line 8
    ushr-int/lit8 v0, v0, 0x1f

    .line 9
    .line 10
    const-string v1, "offset must be >= 0"

    .line 11
    .line 12
    invoke-static {v0, v1}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    not-int v0, p3

    .line 16
    ushr-int/lit8 v0, v0, 0x1f

    .line 17
    .line 18
    const-string v1, "length must be >= 0"

    .line 19
    .line 20
    invoke-static {v0, v1}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    add-int/2addr p3, p2

    .line 24
    if-gtz p3, :cond_0

    .line 25
    .line 26
    const/4 v0, 0x1

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    const/4 v0, 0x0

    .line 29
    :goto_0
    const-string v1, "offset + length exceeds array boundary"

    .line 30
    .line 31
    invoke-static {v0, v1}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    iput-object p1, p0, Lacml;->c:[B

    .line 35
    .line 36
    iput p2, p0, Lacml;->a:I

    .line 37
    .line 38
    iput p3, p0, Lacml;->b:I

    .line 39
    .line 40
    return-void
.end method


# virtual methods
.method public final b()V
    .locals 1

    .line 1
    iget v0, p0, Lacml;->a:I

    .line 2
    .line 3
    iput v0, p0, Lacml;->d:I

    .line 4
    .line 5
    return-void
.end method

.method public final c()V
    .locals 2

    .line 1
    iget v0, p0, Lacml;->d:I

    .line 2
    .line 3
    const/4 v1, -0x1

    .line 4
    if-eq v0, v1, :cond_0

    .line 5
    .line 6
    iput v0, p0, Lacml;->a:I

    .line 7
    .line 8
    return-void

    .line 9
    :cond_0
    new-instance p0, Ljava/nio/InvalidMarkException;

    .line 10
    .line 11
    invoke-direct {p0}, Ljava/nio/InvalidMarkException;-><init>()V

    .line 12
    .line 13
    .line 14
    throw p0
.end method

.method public final d()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final e()I
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-virtual {p0, v0}, Lacge;->a(I)V

    .line 3
    .line 4
    .line 5
    iget v0, p0, Lacml;->a:I

    .line 6
    .line 7
    add-int/lit8 v1, v0, 0x1

    .line 8
    .line 9
    iput v1, p0, Lacml;->a:I

    .line 10
    .line 11
    iget-object p0, p0, Lacml;->c:[B

    .line 12
    .line 13
    aget-byte p0, p0, v0

    .line 14
    .line 15
    and-int/lit16 p0, p0, 0xff

    .line 16
    .line 17
    return p0
.end method

.method public final f()I
    .locals 1

    .line 1
    iget v0, p0, Lacml;->b:I

    .line 2
    .line 3
    iget p0, p0, Lacml;->a:I

    .line 4
    .line 5
    sub-int/2addr v0, p0

    .line 6
    return v0
.end method

.method public final bridge synthetic g(I)Lacmj;
    .locals 2

    .line 1
    invoke-virtual {p0, p1}, Lacge;->a(I)V

    .line 2
    .line 3
    .line 4
    iget v0, p0, Lacml;->a:I

    .line 5
    .line 6
    add-int v1, v0, p1

    .line 7
    .line 8
    iput v1, p0, Lacml;->a:I

    .line 9
    .line 10
    new-instance v1, Lacml;

    .line 11
    .line 12
    iget-object p0, p0, Lacml;->c:[B

    .line 13
    .line 14
    invoke-direct {v1, p0, v0, p1}, Lacml;-><init>([BII)V

    .line 15
    .line 16
    .line 17
    return-object v1
.end method

.method public final i(Ljava/io/OutputStream;I)V
    .locals 2

    .line 1
    invoke-virtual {p0, p2}, Lacge;->a(I)V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lacml;->c:[B

    .line 5
    .line 6
    iget v1, p0, Lacml;->a:I

    .line 7
    .line 8
    invoke-virtual {p1, v0, v1, p2}, Ljava/io/OutputStream;->write([BII)V

    .line 9
    .line 10
    .line 11
    iget p1, p0, Lacml;->a:I

    .line 12
    .line 13
    add-int/2addr p1, p2

    .line 14
    iput p1, p0, Lacml;->a:I

    .line 15
    .line 16
    return-void
.end method

.method public final j([BII)V
    .locals 2

    .line 1
    iget-object v0, p0, Lacml;->c:[B

    .line 2
    .line 3
    iget v1, p0, Lacml;->a:I

    .line 4
    .line 5
    invoke-static {v0, v1, p1, p2, p3}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 6
    .line 7
    .line 8
    iget p1, p0, Lacml;->a:I

    .line 9
    .line 10
    add-int/2addr p1, p3

    .line 11
    iput p1, p0, Lacml;->a:I

    .line 12
    .line 13
    return-void
.end method

.method public final k(I)V
    .locals 1

    .line 1
    invoke-virtual {p0, p1}, Lacge;->a(I)V

    .line 2
    .line 3
    .line 4
    iget v0, p0, Lacml;->a:I

    .line 5
    .line 6
    add-int/2addr v0, p1

    .line 7
    iput v0, p0, Lacml;->a:I

    .line 8
    .line 9
    return-void
.end method
