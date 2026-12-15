.class public final Lvdq;
.super Ljava/io/InputStream;
.source "PG"

# interfaces
.implements Lj$/io/InputStreamRetargetInterface;


# instance fields
.field final synthetic a:Laawj;


# direct methods
.method public constructor <init>(Lvdr;Laawj;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lvdq;->a:Laawj;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/io/InputStream;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final read()I
    .locals 3

    const/4 v0, 0x1

    .line 85
    new-array v1, v0, [B

    const/4 v2, 0x0

    invoke-virtual {p0, v1, v2, v0}, Lvdq;->read([BII)I

    move-result p0

    const/4 v0, -0x1

    if-eq p0, v0, :cond_0

    aget-byte v0, v1, v2

    :cond_0
    return v0
.end method

.method public final read([BII)I
    .locals 3

    .line 1
    array-length v0, p1

    .line 2
    sub-int/2addr v0, p2

    .line 3
    sub-int/2addr v0, p3

    .line 4
    if-ltz v0, :cond_4

    .line 5
    .line 6
    or-int v0, p2, p3

    .line 7
    .line 8
    if-ltz v0, :cond_4

    .line 9
    .line 10
    if-nez p3, :cond_0

    .line 11
    .line 12
    const/4 p0, 0x0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iget-object p0, p0, Lvdq;->a:Laawj;

    .line 15
    .line 16
    check-cast p0, Laawi;

    .line 17
    .line 18
    iget v0, p0, Laawi;->c:I

    .line 19
    .line 20
    iget v1, p0, Laawi;->d:I

    .line 21
    .line 22
    sub-int/2addr v0, v1

    .line 23
    if-lez v0, :cond_1

    .line 24
    .line 25
    invoke-static {p3, v0}, Ljava/lang/Math;->min(II)I

    .line 26
    .line 27
    .line 28
    move-result p3

    .line 29
    iget-object v0, p0, Laawi;->b:[B

    .line 30
    .line 31
    iget v1, p0, Laawi;->d:I

    .line 32
    .line 33
    invoke-static {v0, v1, p1, p2, p3}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 34
    .line 35
    .line 36
    iget p1, p0, Laawi;->d:I

    .line 37
    .line 38
    add-int/2addr p1, p3

    .line 39
    iput p1, p0, Laawi;->d:I

    .line 40
    .line 41
    move p0, p3

    .line 42
    goto :goto_0

    .line 43
    :cond_1
    iget v0, p0, Laawi;->e:I

    .line 44
    .line 45
    add-int/2addr v0, v1

    .line 46
    iget v1, p0, Laawi;->f:I

    .line 47
    .line 48
    iget v2, p0, Laawi;->j:I

    .line 49
    .line 50
    invoke-static {v1, v2}, Ljava/lang/Math;->min(II)I

    .line 51
    .line 52
    .line 53
    move-result v1

    .line 54
    sub-int/2addr v1, v0

    .line 55
    const/4 v0, -0x1

    .line 56
    if-gtz v1, :cond_2

    .line 57
    .line 58
    move p0, v0

    .line 59
    goto :goto_0

    .line 60
    :cond_2
    invoke-static {p3, v1}, Ljava/lang/Math;->min(II)I

    .line 61
    .line 62
    .line 63
    move-result p3

    .line 64
    iget-object v1, p0, Laawi;->a:Ljava/io/InputStream;

    .line 65
    .line 66
    invoke-static {v1, p1, p2, p3}, Laawi;->j(Ljava/io/InputStream;[BII)I

    .line 67
    .line 68
    .line 69
    move-result p1

    .line 70
    if-eq p1, v0, :cond_3

    .line 71
    .line 72
    iget p2, p0, Laawi;->e:I

    .line 73
    .line 74
    add-int/2addr p2, p1

    .line 75
    iput p2, p0, Laawi;->e:I

    .line 76
    .line 77
    :cond_3
    move p0, p1

    .line 78
    :goto_0
    return p0

    .line 79
    :cond_4
    new-instance p0, Ljava/lang/IndexOutOfBoundsException;

    .line 80
    .line 81
    invoke-direct {p0}, Ljava/lang/IndexOutOfBoundsException;-><init>()V

    .line 82
    .line 83
    .line 84
    throw p0
.end method

.method public final skip(J)J
    .locals 3

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    cmp-long v2, p1, v0

    .line 4
    .line 5
    if-lez v2, :cond_1

    .line 6
    .line 7
    const-wide/32 v0, 0x7fffffff

    .line 8
    .line 9
    .line 10
    cmp-long v0, p1, v0

    .line 11
    .line 12
    if-lez v0, :cond_0

    .line 13
    .line 14
    const p1, 0x7fffffff

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    long-to-int p1, p1

    .line 19
    :goto_0
    iget-object p0, p0, Lvdq;->a:Laawj;

    .line 20
    .line 21
    invoke-virtual {p0, p1}, Laawj;->B(I)V

    .line 22
    .line 23
    .line 24
    int-to-long v0, p1

    .line 25
    :cond_1
    return-wide v0
.end method

.method public final synthetic transferTo(Ljava/io/OutputStream;)J
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/io/DesugarInputStream;->transferTo(Ljava/io/InputStream;Ljava/io/OutputStream;)J

    .line 2
    .line 3
    .line 4
    move-result-wide p0

    .line 5
    return-wide p0
.end method
