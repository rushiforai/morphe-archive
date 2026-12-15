.class final Laayb;
.super Ljava/io/InputStream;
.source "PG"

# interfaces
.implements Lj$/io/InputStreamRetargetInterface;


# instance fields
.field private a:Ljava/util/Iterator;

.field private b:Ljava/nio/ByteBuffer;

.field private c:I

.field private d:I

.field private e:I

.field private f:Z

.field private g:[B

.field private h:I

.field private i:J


# direct methods
.method public constructor <init>(Ljava/lang/Iterable;)V
    .locals 5

    .line 1
    invoke-direct {p0}, Ljava/io/InputStream;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    iput-object v0, p0, Laayb;->a:Ljava/util/Iterator;

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    iput v0, p0, Laayb;->c:I

    .line 12
    .line 13
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    const-wide/16 v1, 0x0

    .line 18
    .line 19
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 20
    .line 21
    .line 22
    move-result v3

    .line 23
    if-eqz v3, :cond_0

    .line 24
    .line 25
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    check-cast v3, Ljava/nio/ByteBuffer;

    .line 30
    .line 31
    iget v4, p0, Laayb;->c:I

    .line 32
    .line 33
    add-int/lit8 v4, v4, 0x1

    .line 34
    .line 35
    iput v4, p0, Laayb;->c:I

    .line 36
    .line 37
    invoke-virtual {v3}, Ljava/nio/ByteBuffer;->remaining()I

    .line 38
    .line 39
    .line 40
    move-result v3

    .line 41
    int-to-long v3, v3

    .line 42
    add-long/2addr v1, v3

    .line 43
    goto :goto_0

    .line 44
    :cond_0
    iput-wide v1, p0, Laayb;->i:J

    .line 45
    .line 46
    const/4 p1, -0x1

    .line 47
    iput p1, p0, Laayb;->d:I

    .line 48
    .line 49
    invoke-direct {p0}, Laayb;->b()Z

    .line 50
    .line 51
    .line 52
    move-result p1

    .line 53
    if-nez p1, :cond_1

    .line 54
    .line 55
    sget-object p1, Laaxv;->b:Ljava/nio/ByteBuffer;

    .line 56
    .line 57
    iput-object p1, p0, Laayb;->b:Ljava/nio/ByteBuffer;

    .line 58
    .line 59
    iput v0, p0, Laayb;->e:I

    .line 60
    .line 61
    :cond_1
    return-void
.end method

.method private final a(I)V
    .locals 5

    .line 1
    iget v0, p0, Laayb;->e:I

    .line 2
    .line 3
    add-int/2addr v0, p1

    .line 4
    iput v0, p0, Laayb;->e:I

    .line 5
    .line 6
    iget-wide v1, p0, Laayb;->i:J

    .line 7
    .line 8
    int-to-long v3, p1

    .line 9
    sub-long/2addr v1, v3

    .line 10
    iput-wide v1, p0, Laayb;->i:J

    .line 11
    .line 12
    iget-object p1, p0, Laayb;->b:Ljava/nio/ByteBuffer;

    .line 13
    .line 14
    invoke-virtual {p1}, Ljava/nio/ByteBuffer;->limit()I

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    if-ne v0, p1, :cond_0

    .line 19
    .line 20
    invoke-direct {p0}, Laayb;->b()Z

    .line 21
    .line 22
    .line 23
    :cond_0
    return-void
.end method

.method private final b()Z
    .locals 3

    .line 1
    :goto_0
    iget v0, p0, Laayb;->d:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    add-int/2addr v0, v1

    .line 5
    iput v0, p0, Laayb;->d:I

    .line 6
    .line 7
    iget-object v0, p0, Laayb;->a:Ljava/util/Iterator;

    .line 8
    .line 9
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const/4 v2, 0x0

    .line 14
    if-nez v0, :cond_0

    .line 15
    .line 16
    move v1, v2

    .line 17
    goto :goto_1

    .line 18
    :cond_0
    iget-object v0, p0, Laayb;->a:Ljava/util/Iterator;

    .line 19
    .line 20
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    check-cast v0, Ljava/nio/ByteBuffer;

    .line 25
    .line 26
    iput-object v0, p0, Laayb;->b:Ljava/nio/ByteBuffer;

    .line 27
    .line 28
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->hasRemaining()Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    if-eqz v0, :cond_2

    .line 33
    .line 34
    iget-object v0, p0, Laayb;->b:Ljava/nio/ByteBuffer;

    .line 35
    .line 36
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->position()I

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    iput v0, p0, Laayb;->e:I

    .line 41
    .line 42
    iget-object v0, p0, Laayb;->b:Ljava/nio/ByteBuffer;

    .line 43
    .line 44
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->hasArray()Z

    .line 45
    .line 46
    .line 47
    move-result v0

    .line 48
    if-eqz v0, :cond_1

    .line 49
    .line 50
    iput-boolean v1, p0, Laayb;->f:Z

    .line 51
    .line 52
    iget-object v0, p0, Laayb;->b:Ljava/nio/ByteBuffer;

    .line 53
    .line 54
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->array()[B

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    iput-object v0, p0, Laayb;->g:[B

    .line 59
    .line 60
    iget-object v0, p0, Laayb;->b:Ljava/nio/ByteBuffer;

    .line 61
    .line 62
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->arrayOffset()I

    .line 63
    .line 64
    .line 65
    move-result v0

    .line 66
    iput v0, p0, Laayb;->h:I

    .line 67
    .line 68
    goto :goto_1

    .line 69
    :cond_1
    iput-boolean v2, p0, Laayb;->f:Z

    .line 70
    .line 71
    const/4 v0, 0x0

    .line 72
    iput-object v0, p0, Laayb;->g:[B

    .line 73
    .line 74
    :goto_1
    return v1

    .line 75
    :cond_2
    goto :goto_0
.end method


# virtual methods
.method public final available()I
    .locals 4

    .line 1
    iget-wide v0, p0, Laayb;->i:J

    .line 2
    .line 3
    const-wide/32 v2, 0x7fffffff

    .line 4
    .line 5
    .line 6
    invoke-static {v0, v1, v2, v3}, Ljava/lang/Math;->min(JJ)J

    .line 7
    .line 8
    .line 9
    move-result-wide v0

    .line 10
    long-to-int p0, v0

    .line 11
    return p0
.end method

.method public final read()I
    .locals 4

    .line 65
    iget v0, p0, Laayb;->d:I

    iget v1, p0, Laayb;->c:I

    if-ne v0, v1, :cond_0

    const/4 p0, -0x1

    goto :goto_1

    :cond_0
    iget-boolean v0, p0, Laayb;->f:Z

    const/4 v1, 0x1

    if-eqz v0, :cond_1

    iget-object v0, p0, Laayb;->g:[B

    iget v2, p0, Laayb;->e:I

    iget v3, p0, Laayb;->h:I

    add-int/2addr v2, v3

    aget-byte v0, v0, v2

    and-int/lit16 v0, v0, 0xff

    .line 66
    invoke-direct {p0, v1}, Laayb;->a(I)V

    goto :goto_0

    :cond_1
    iget-object v0, p0, Laayb;->b:Ljava/nio/ByteBuffer;

    iget v2, p0, Laayb;->e:I

    .line 67
    invoke-virtual {v0, v2}, Ljava/nio/ByteBuffer;->get(I)B

    move-result v0

    and-int/lit16 v0, v0, 0xff

    .line 68
    invoke-direct {p0, v1}, Laayb;->a(I)V

    :goto_0
    move p0, v0

    :goto_1
    return p0
.end method

.method public final read([BII)I
    .locals 3

    .line 1
    iget v0, p0, Laayb;->d:I

    .line 2
    .line 3
    iget v1, p0, Laayb;->c:I

    .line 4
    .line 5
    if-ne v0, v1, :cond_0

    .line 6
    .line 7
    const/4 p0, -0x1

    .line 8
    goto :goto_1

    .line 9
    :cond_0
    iget-object v0, p0, Laayb;->b:Ljava/nio/ByteBuffer;

    .line 10
    .line 11
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->limit()I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    iget v1, p0, Laayb;->e:I

    .line 16
    .line 17
    sub-int/2addr v0, v1

    .line 18
    if-le p3, v0, :cond_1

    .line 19
    .line 20
    move p3, v0

    .line 21
    :cond_1
    iget-boolean v0, p0, Laayb;->f:Z

    .line 22
    .line 23
    if-eqz v0, :cond_2

    .line 24
    .line 25
    iget-object v0, p0, Laayb;->g:[B

    .line 26
    .line 27
    iget v2, p0, Laayb;->h:I

    .line 28
    .line 29
    add-int/2addr v1, v2

    .line 30
    invoke-static {v0, v1, p1, p2, p3}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 31
    .line 32
    .line 33
    invoke-direct {p0, p3}, Laayb;->a(I)V

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_2
    iget-object v0, p0, Laayb;->b:Ljava/nio/ByteBuffer;

    .line 38
    .line 39
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->position()I

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    iget-object v1, p0, Laayb;->b:Ljava/nio/ByteBuffer;

    .line 44
    .line 45
    iget v2, p0, Laayb;->e:I

    .line 46
    .line 47
    invoke-virtual {v1, v2}, Ljava/nio/Buffer;->position(I)Ljava/nio/Buffer;

    .line 48
    .line 49
    .line 50
    iget-object v1, p0, Laayb;->b:Ljava/nio/ByteBuffer;

    .line 51
    .line 52
    invoke-virtual {v1, p1, p2, p3}, Ljava/nio/ByteBuffer;->get([BII)Ljava/nio/ByteBuffer;

    .line 53
    .line 54
    .line 55
    iget-object p1, p0, Laayb;->b:Ljava/nio/ByteBuffer;

    .line 56
    .line 57
    invoke-virtual {p1, v0}, Ljava/nio/Buffer;->position(I)Ljava/nio/Buffer;

    .line 58
    .line 59
    .line 60
    invoke-direct {p0, p3}, Laayb;->a(I)V

    .line 61
    .line 62
    .line 63
    :goto_0
    move p0, p3

    .line 64
    :goto_1
    return p0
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
