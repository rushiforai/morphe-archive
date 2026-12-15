.class final Lacek;
.super Ljava/io/InputStream;
.source "PG"

# interfaces
.implements Lj$/io/InputStreamRetargetInterface;
.implements Lacap;
.implements Labzu;


# instance fields
.field private a:[[B

.field private b:[B

.field private c:I

.field private d:I

.field private e:I

.field private f:Z


# direct methods
.method public constructor <init>([B)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/io/InputStream;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lacek;->a:[[B

    .line 6
    .line 7
    array-length v1, p1

    .line 8
    if-gtz v1, :cond_0

    .line 9
    .line 10
    move-object p1, v0

    .line 11
    :cond_0
    iput-object p1, p0, Lacek;->b:[B

    .line 12
    .line 13
    iput v1, p0, Lacek;->e:I

    .line 14
    .line 15
    return-void
.end method

.method public constructor <init>([[BI)V
    .locals 0

    .line 16
    invoke-direct {p0}, Ljava/io/InputStream;-><init>()V

    iput-object p1, p0, Lacek;->a:[[B

    iput p2, p0, Lacek;->e:I

    const/4 p1, -0x1

    iput p1, p0, Lacek;->c:I

    .line 17
    invoke-direct {p0}, Lacek;->b()V

    return-void
.end method

.method private final b()V
    .locals 3

    .line 1
    iget v0, p0, Lacek;->c:I

    .line 2
    .line 3
    add-int/lit8 v0, v0, 0x1

    .line 4
    .line 5
    iput v0, p0, Lacek;->c:I

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    iput v0, p0, Lacek;->d:I

    .line 9
    .line 10
    :goto_0
    iget-object v0, p0, Lacek;->a:[[B

    .line 11
    .line 12
    if-eqz v0, :cond_1

    .line 13
    .line 14
    iget v1, p0, Lacek;->c:I

    .line 15
    .line 16
    array-length v2, v0

    .line 17
    if-ge v1, v2, :cond_1

    .line 18
    .line 19
    iget v2, p0, Lacek;->e:I

    .line 20
    .line 21
    if-lez v2, :cond_1

    .line 22
    .line 23
    aget-object v0, v0, v1

    .line 24
    .line 25
    array-length v2, v0

    .line 26
    if-lez v2, :cond_0

    .line 27
    .line 28
    iput-object v0, p0, Lacek;->b:[B

    .line 29
    .line 30
    goto :goto_1

    .line 31
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 32
    .line 33
    iput v1, p0, Lacek;->c:I

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_1
    const/4 v0, 0x0

    .line 37
    iput-object v0, p0, Lacek;->b:[B

    .line 38
    .line 39
    :goto_1
    return-void
.end method


# virtual methods
.method public final a(Ljava/io/OutputStream;)I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final available()I
    .locals 0

    .line 1
    iget p0, p0, Lacek;->e:I

    .line 2
    .line 3
    return p0
.end method

.method public final close()V
    .locals 3

    .line 1
    iget-boolean v0, p0, Lacek;->f:Z

    .line 2
    .line 3
    if-nez v0, :cond_2

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    iput-boolean v0, p0, Lacek;->f:Z

    .line 7
    .line 8
    iget-object v0, p0, Lacek;->a:[[B

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    :goto_0
    array-length v2, v0

    .line 14
    if-ge v1, v2, :cond_1

    .line 15
    .line 16
    aget-object v2, v0, v1

    .line 17
    .line 18
    invoke-static {v2}, Lacel;->a([B)V

    .line 19
    .line 20
    .line 21
    add-int/lit8 v1, v1, 0x1

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    iget-object v0, p0, Lacek;->b:[B

    .line 25
    .line 26
    if-eqz v0, :cond_1

    .line 27
    .line 28
    invoke-static {v0}, Lacel;->a([B)V

    .line 29
    .line 30
    .line 31
    :cond_1
    const/4 v0, 0x0

    .line 32
    iput-object v0, p0, Lacek;->b:[B

    .line 33
    .line 34
    iput-object v0, p0, Lacek;->a:[[B

    .line 35
    .line 36
    :cond_2
    return-void
.end method

.method public final read()I
    .locals 5

    .line 71
    iget-object v0, p0, Lacek;->b:[B

    const/4 v1, -0x1

    if-eqz v0, :cond_2

    iget v2, p0, Lacek;->d:I

    add-int/lit8 v3, v2, 0x1

    iput v3, p0, Lacek;->d:I

    aget-byte v2, v0, v2

    and-int/lit16 v2, v2, 0xff

    iget v4, p0, Lacek;->e:I

    add-int/2addr v4, v1

    iput v4, p0, Lacek;->e:I

    array-length v0, v0

    if-eq v3, v0, :cond_0

    if-nez v4, :cond_1

    .line 72
    :cond_0
    invoke-direct {p0}, Lacek;->b()V

    :cond_1
    move v1, v2

    :cond_2
    return v1
.end method

.method public final read([BII)I
    .locals 4

    .line 1
    add-int v0, p2, p3

    .line 2
    .line 3
    array-length v1, p1

    .line 4
    invoke-static {p2, v0, v1}, Lwcs;->bs(III)V

    .line 5
    .line 6
    .line 7
    if-eqz p3, :cond_3

    .line 8
    .line 9
    move v0, p3

    .line 10
    :goto_0
    iget-object v1, p0, Lacek;->b:[B

    .line 11
    .line 12
    if-eqz v1, :cond_2

    .line 13
    .line 14
    iget v2, p0, Lacek;->d:I

    .line 15
    .line 16
    array-length v1, v1

    .line 17
    sub-int/2addr v1, v2

    .line 18
    iget v2, p0, Lacek;->e:I

    .line 19
    .line 20
    filled-new-array {v0, v1, v2}, [I

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    invoke-static {v1}, Lxku;->aD([I)I

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    iget-object v2, p0, Lacek;->b:[B

    .line 29
    .line 30
    iget v3, p0, Lacek;->d:I

    .line 31
    .line 32
    invoke-static {v2, v3, p1, p2, v1}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 33
    .line 34
    .line 35
    add-int/2addr p2, v1

    .line 36
    sub-int/2addr v0, v1

    .line 37
    iget v2, p0, Lacek;->e:I

    .line 38
    .line 39
    sub-int/2addr v2, v1

    .line 40
    iput v2, p0, Lacek;->e:I

    .line 41
    .line 42
    if-nez v0, :cond_1

    .line 43
    .line 44
    iget p1, p0, Lacek;->d:I

    .line 45
    .line 46
    add-int/2addr p1, v1

    .line 47
    iput p1, p0, Lacek;->d:I

    .line 48
    .line 49
    iget-object p2, p0, Lacek;->b:[B

    .line 50
    .line 51
    array-length p2, p2

    .line 52
    if-eq p1, p2, :cond_0

    .line 53
    .line 54
    if-nez v2, :cond_2

    .line 55
    .line 56
    :cond_0
    invoke-direct {p0}, Lacek;->b()V

    .line 57
    .line 58
    .line 59
    goto :goto_1

    .line 60
    :cond_1
    invoke-direct {p0}, Lacek;->b()V

    .line 61
    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_2
    :goto_1
    sub-int/2addr p3, v0

    .line 65
    if-gtz p3, :cond_4

    .line 66
    .line 67
    const/4 p3, -0x1

    .line 68
    goto :goto_2

    .line 69
    :cond_3
    const/4 p3, 0x0

    .line 70
    :cond_4
    :goto_2
    return p3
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
