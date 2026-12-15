.class final Laehq;
.super Ljava/util/AbstractMap;
.source "PG"


# instance fields
.field public a:[Ljava/lang/Object;

.field public b:I

.field public c:Z

.field private volatile d:Laehp;

.field private volatile e:Z


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/util/AbstractMap;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Laehq;->c:Z

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    iput-object v1, p0, Laehq;->a:[Ljava/lang/Object;

    .line 9
    .line 10
    iput v0, p0, Laehq;->b:I

    .line 11
    .line 12
    const/4 v0, 0x1

    .line 13
    iput-boolean v0, p0, Laehq;->e:Z

    .line 14
    .line 15
    return-void
.end method

.method private final e(I)V
    .locals 3

    .line 1
    iget-object v0, p0, Laehq;->a:[Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    array-length v0, v0

    .line 6
    if-eqz v0, :cond_3

    .line 7
    .line 8
    if-le p1, v0, :cond_4

    .line 9
    .line 10
    iget-boolean v0, p0, Laehq;->e:Z

    .line 11
    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0}, Laehq;->c()V

    .line 15
    .line 16
    .line 17
    iget-object v0, p0, Laehq;->a:[Ljava/lang/Object;

    .line 18
    .line 19
    array-length v0, v0

    .line 20
    if-le p1, v0, :cond_4

    .line 21
    .line 22
    :cond_0
    iget-object v0, p0, Laehq;->a:[Ljava/lang/Object;

    .line 23
    .line 24
    array-length v1, v0

    .line 25
    shr-int/lit8 v2, v1, 0x1

    .line 26
    .line 27
    add-int/2addr v1, v2

    .line 28
    sub-int v2, v1, p1

    .line 29
    .line 30
    if-ltz v2, :cond_1

    .line 31
    .line 32
    move p1, v1

    .line 33
    :cond_1
    const v1, -0x7ffffff7

    .line 34
    .line 35
    .line 36
    add-int/2addr v1, p1

    .line 37
    if-lez v1, :cond_2

    .line 38
    .line 39
    const p1, 0x7ffffff7

    .line 40
    .line 41
    .line 42
    :cond_2
    invoke-static {v0, p1}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    iput-object p1, p0, Laehq;->a:[Ljava/lang/Object;

    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_3
    const/16 v0, 0x10

    .line 50
    .line 51
    invoke-static {v0, p1}, Ljava/lang/Math;->max(II)I

    .line 52
    .line 53
    .line 54
    move-result p1

    .line 55
    new-array p1, p1, [Ljava/lang/Object;

    .line 56
    .line 57
    iput-object p1, p0, Laehq;->a:[Ljava/lang/Object;

    .line 58
    .line 59
    :cond_4
    :goto_0
    return-void
.end method

.method private final declared-synchronized f()V
    .locals 9

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Laehq;->e:Z

    .line 3
    .line 4
    if-nez v0, :cond_4

    .line 5
    .line 6
    iget v0, p0, Laehq;->b:I

    .line 7
    .line 8
    const/4 v1, 0x1

    .line 9
    if-le v0, v1, :cond_4

    .line 10
    .line 11
    iget-object v2, p0, Laehq;->a:[Ljava/lang/Object;

    .line 12
    .line 13
    const/4 v3, 0x0

    .line 14
    invoke-static {v2, v3, v0}, Ljava/util/Arrays;->sort([Ljava/lang/Object;II)V

    .line 15
    .line 16
    .line 17
    iget-object v0, p0, Laehq;->a:[Ljava/lang/Object;

    .line 18
    .line 19
    iget v2, p0, Laehq;->b:I

    .line 20
    .line 21
    aget-object v3, v0, v3

    .line 22
    .line 23
    check-cast v3, Laehn;

    .line 24
    .line 25
    iget-object v3, v3, Laehn;->c:Laegk;

    .line 26
    .line 27
    move v4, v1

    .line 28
    move v5, v4

    .line 29
    :goto_0
    if-ge v4, v2, :cond_2

    .line 30
    .line 31
    aget-object v6, v0, v4

    .line 32
    .line 33
    check-cast v6, Laehn;

    .line 34
    .line 35
    iget-object v7, v6, Laehn;->c:Laegk;

    .line 36
    .line 37
    invoke-virtual {v3, v7}, Laegk;->equals(Ljava/lang/Object;)Z

    .line 38
    .line 39
    .line 40
    move-result v8

    .line 41
    if-eqz v8, :cond_0

    .line 42
    .line 43
    add-int/lit8 v7, v5, -0x1

    .line 44
    .line 45
    aput-object v6, v0, v7

    .line 46
    .line 47
    goto :goto_1

    .line 48
    :cond_0
    if-eq v5, v4, :cond_1

    .line 49
    .line 50
    aput-object v6, v0, v5

    .line 51
    .line 52
    :cond_1
    add-int/lit8 v5, v5, 0x1

    .line 53
    .line 54
    move-object v3, v7

    .line 55
    :goto_1
    add-int/lit8 v4, v4, 0x1

    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_2
    move v3, v5

    .line 59
    :goto_2
    if-ge v3, v2, :cond_3

    .line 60
    .line 61
    const/4 v4, 0x0

    .line 62
    aput-object v4, v0, v3

    .line 63
    .line 64
    add-int/lit8 v3, v3, 0x1

    .line 65
    .line 66
    goto :goto_2

    .line 67
    :cond_3
    iput v5, p0, Laehq;->b:I

    .line 68
    .line 69
    iput-boolean v1, p0, Laehq;->e:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 70
    .line 71
    monitor-exit p0

    .line 72
    goto :goto_3

    .line 73
    :cond_4
    monitor-exit p0

    .line 74
    :goto_3
    return-void

    .line 75
    :goto_4
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 76
    throw v0

    .line 77
    :catchall_0
    move-exception v0

    .line 78
    goto :goto_4
.end method

.method private final g(Laegk;)I
    .locals 2

    .line 1
    iget v0, p0, Laehq;->b:I

    .line 2
    .line 3
    const/4 v1, -0x1

    .line 4
    add-int/2addr v0, v1

    .line 5
    if-ltz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Laehq;->a:[Ljava/lang/Object;

    .line 8
    .line 9
    ushr-int/lit8 v1, v0, 0x1

    .line 10
    .line 11
    aget-object p0, p0, v1

    .line 12
    .line 13
    check-cast p0, Laehn;

    .line 14
    .line 15
    iget-object p0, p0, Laehn;->c:Laegk;

    .line 16
    .line 17
    if-ne p0, p1, :cond_1

    .line 18
    .line 19
    :cond_0
    return v1

    .line 20
    :cond_1
    const/4 p0, 0x0

    .line 21
    throw p0
.end method


# virtual methods
.method public final a(I)Ljava/util/Map$Entry;
    .locals 1

    .line 1
    invoke-virtual {p0}, Laehq;->c()V

    .line 2
    .line 3
    .line 4
    iget v0, p0, Laehq;->b:I

    .line 5
    .line 6
    if-ge p1, v0, :cond_0

    .line 7
    .line 8
    iget-object p0, p0, Laehq;->a:[Ljava/lang/Object;

    .line 9
    .line 10
    aget-object p0, p0, p1

    .line 11
    .line 12
    check-cast p0, Laehn;

    .line 13
    .line 14
    return-object p0

    .line 15
    :cond_0
    new-instance p0, Ljava/lang/ArrayIndexOutOfBoundsException;

    .line 16
    .line 17
    invoke-direct {p0, p1}, Ljava/lang/ArrayIndexOutOfBoundsException;-><init>(I)V

    .line 18
    .line 19
    .line 20
    throw p0
.end method

.method public final b()V
    .locals 0

    .line 1
    iget-boolean p0, p0, Laehq;->c:Z

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/UnsupportedOperationException;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/UnsupportedOperationException;-><init>()V

    .line 9
    .line 10
    .line 11
    throw p0
.end method

.method public final c()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Laehq;->c:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-boolean v0, p0, Laehq;->e:Z

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    invoke-direct {p0}, Laehq;->f()V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final clear()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Laehq;->b()V

    .line 2
    .line 3
    .line 4
    iget v0, p0, Laehq;->b:I

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Laehq;->a:[Ljava/lang/Object;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput v0, p0, Laehq;->b:I

    .line 13
    .line 14
    const/4 v0, 0x1

    .line 15
    iput-boolean v0, p0, Laehq;->e:Z

    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final containsKey(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    check-cast p1, Laegk;

    .line 2
    .line 3
    invoke-virtual {p0}, Laehq;->c()V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0, p1}, Laehq;->g(Laegk;)I

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    if-ltz p0, :cond_0

    .line 11
    .line 12
    const/4 p0, 0x1

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 p0, 0x0

    .line 15
    :goto_0
    return p0
.end method

.method public final d(Laegk;Ljava/lang/Object;)V
    .locals 4

    .line 1
    invoke-virtual {p0}, Laehq;->b()V

    .line 2
    .line 3
    .line 4
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    iget-boolean v0, p0, Laehq;->e:Z

    .line 8
    .line 9
    iget v1, p0, Laehq;->b:I

    .line 10
    .line 11
    if-gtz v1, :cond_0

    .line 12
    .line 13
    add-int/lit8 v1, v1, 0x1

    .line 14
    .line 15
    invoke-direct {p0, v1}, Laehq;->e(I)V

    .line 16
    .line 17
    .line 18
    iget-object v1, p0, Laehq;->a:[Ljava/lang/Object;

    .line 19
    .line 20
    iget v2, p0, Laehq;->b:I

    .line 21
    .line 22
    add-int/lit8 v3, v2, 0x1

    .line 23
    .line 24
    iput v3, p0, Laehq;->b:I

    .line 25
    .line 26
    new-instance v3, Laehn;

    .line 27
    .line 28
    invoke-direct {v3, p0, p1, p2}, Laehn;-><init>(Laehq;Laegk;Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    aput-object v3, v1, v2

    .line 32
    .line 33
    iput-boolean v0, p0, Laehq;->e:Z

    .line 34
    .line 35
    return-void

    .line 36
    :cond_0
    iget-object p0, p0, Laehq;->a:[Ljava/lang/Object;

    .line 37
    .line 38
    add-int/lit8 v1, v1, -0x1

    .line 39
    .line 40
    aget-object p0, p0, v1

    .line 41
    .line 42
    check-cast p0, Laehn;

    .line 43
    .line 44
    iget-object p0, p0, Laehn;->c:Laegk;

    .line 45
    .line 46
    const/4 p0, 0x0

    .line 47
    throw p0
.end method

.method public final entrySet()Ljava/util/Set;
    .locals 1

    .line 1
    invoke-virtual {p0}, Laehq;->c()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Laehq;->d:Laehp;

    .line 5
    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    new-instance v0, Laehp;

    .line 9
    .line 10
    invoke-direct {v0, p0}, Laehp;-><init>(Laehq;)V

    .line 11
    .line 12
    .line 13
    iput-object v0, p0, Laehq;->d:Laehp;

    .line 14
    .line 15
    :cond_0
    return-object v0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 6

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_3

    .line 3
    .line 4
    instance-of v1, p1, Laehq;

    .line 5
    .line 6
    if-nez v1, :cond_0

    .line 7
    .line 8
    invoke-super {p0, p1}, Ljava/util/AbstractMap;->equals(Ljava/lang/Object;)Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    goto :goto_1

    .line 13
    :cond_0
    check-cast p1, Laehq;

    .line 14
    .line 15
    invoke-virtual {p0}, Laehq;->size()I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    invoke-virtual {p1}, Laehq;->size()I

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    const/4 v3, 0x0

    .line 24
    if-ne v1, v2, :cond_1

    .line 25
    .line 26
    iget-object p0, p0, Laehq;->a:[Ljava/lang/Object;

    .line 27
    .line 28
    iget-object p1, p1, Laehq;->a:[Ljava/lang/Object;

    .line 29
    .line 30
    move v2, v3

    .line 31
    :goto_0
    if-ge v2, v1, :cond_3

    .line 32
    .line 33
    aget-object v4, p0, v2

    .line 34
    .line 35
    aget-object v5, p1, v2

    .line 36
    .line 37
    invoke-virtual {v4, v5}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 38
    .line 39
    .line 40
    move-result v4

    .line 41
    if-nez v4, :cond_2

    .line 42
    .line 43
    :cond_1
    move v0, v3

    .line 44
    goto :goto_1

    .line 45
    :cond_2
    add-int/lit8 v2, v2, 0x1

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_3
    :goto_1
    return v0
.end method

.method public final get(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Laegk;

    .line 2
    .line 3
    invoke-virtual {p0}, Laehq;->c()V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0, p1}, Laehq;->g(Laegk;)I

    .line 7
    .line 8
    .line 9
    move-result p1

    .line 10
    if-ltz p1, :cond_0

    .line 11
    .line 12
    iget-object p0, p0, Laehq;->a:[Ljava/lang/Object;

    .line 13
    .line 14
    aget-object p0, p0, p1

    .line 15
    .line 16
    check-cast p0, Laehn;

    .line 17
    .line 18
    iget-object p0, p0, Laehn;->a:Ljava/lang/Object;

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 p0, 0x0

    .line 22
    :goto_0
    return-object p0
.end method

.method public final hashCode()I
    .locals 4

    .line 1
    invoke-virtual {p0}, Laehq;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    move v2, v1

    .line 7
    :goto_0
    if-ge v1, v0, :cond_0

    .line 8
    .line 9
    iget-object v3, p0, Laehq;->a:[Ljava/lang/Object;

    .line 10
    .line 11
    aget-object v3, v3, v1

    .line 12
    .line 13
    invoke-virtual {v3}, Ljava/lang/Object;->hashCode()I

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    add-int/2addr v2, v3

    .line 18
    add-int/lit8 v1, v1, 0x1

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    return v2
.end method

.method public final isEmpty()Z
    .locals 0

    .line 1
    iget p0, p0, Laehq;->b:I

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final bridge synthetic put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Laegk;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Laehq;->d(Laegk;Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    const/4 p0, 0x0

    .line 7
    return-object p0
.end method

.method public final putAll(Ljava/util/Map;)V
    .locals 5

    .line 1
    invoke-virtual {p0}, Laehq;->b()V

    .line 2
    .line 3
    .line 4
    instance-of v0, p1, Laehq;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    check-cast p1, Laehq;

    .line 9
    .line 10
    iget v0, p0, Laehq;->b:I

    .line 11
    .line 12
    iget v1, p1, Laehq;->b:I

    .line 13
    .line 14
    add-int/2addr v0, v1

    .line 15
    invoke-direct {p0, v0}, Laehq;->e(I)V

    .line 16
    .line 17
    .line 18
    iget v0, p0, Laehq;->b:I

    .line 19
    .line 20
    iget v1, p1, Laehq;->b:I

    .line 21
    .line 22
    add-int/2addr v1, v0

    .line 23
    move v2, v0

    .line 24
    :goto_0
    if-ge v2, v1, :cond_1

    .line 25
    .line 26
    iget-object v3, p1, Laehq;->a:[Ljava/lang/Object;

    .line 27
    .line 28
    sub-int v4, v2, v0

    .line 29
    .line 30
    aget-object v3, v3, v4

    .line 31
    .line 32
    check-cast v3, Laehn;

    .line 33
    .line 34
    iget-object v4, v3, Laehn;->c:Laegk;

    .line 35
    .line 36
    iget-object v3, v3, Laehn;->a:Ljava/lang/Object;

    .line 37
    .line 38
    invoke-virtual {p0, v4, v3}, Laehq;->d(Laegk;Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    add-int/lit8 v2, v2, 0x1

    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_0
    iget v0, p0, Laehq;->b:I

    .line 45
    .line 46
    invoke-interface {p1}, Ljava/util/Map;->size()I

    .line 47
    .line 48
    .line 49
    move-result v1

    .line 50
    add-int/2addr v0, v1

    .line 51
    invoke-direct {p0, v0}, Laehq;->e(I)V

    .line 52
    .line 53
    .line 54
    invoke-interface {p1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 63
    .line 64
    .line 65
    move-result v0

    .line 66
    if-eqz v0, :cond_1

    .line 67
    .line 68
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    check-cast v0, Ljava/util/Map$Entry;

    .line 73
    .line 74
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object v1

    .line 78
    check-cast v1, Laegk;

    .line 79
    .line 80
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    invoke-virtual {p0, v1, v0}, Laehq;->d(Laegk;Ljava/lang/Object;)V

    .line 85
    .line 86
    .line 87
    goto :goto_1

    .line 88
    :cond_1
    return-void
.end method

.method public final remove(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 5

    .line 1
    invoke-virtual {p0}, Laehq;->b()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Laehq;->c()V

    .line 5
    .line 6
    .line 7
    check-cast p1, Laegk;

    .line 8
    .line 9
    invoke-direct {p0, p1}, Laehq;->g(Laegk;)I

    .line 10
    .line 11
    .line 12
    move-result p1

    .line 13
    const/4 v0, 0x0

    .line 14
    if-ltz p1, :cond_0

    .line 15
    .line 16
    iget-object v1, p0, Laehq;->a:[Ljava/lang/Object;

    .line 17
    .line 18
    aget-object v2, v1, p1

    .line 19
    .line 20
    check-cast v2, Laehn;

    .line 21
    .line 22
    iget-object v2, v2, Laehn;->a:Ljava/lang/Object;

    .line 23
    .line 24
    add-int/lit8 v3, p1, 0x1

    .line 25
    .line 26
    iget v4, p0, Laehq;->b:I

    .line 27
    .line 28
    sub-int/2addr v4, p1

    .line 29
    add-int/lit8 v4, v4, -0x1

    .line 30
    .line 31
    invoke-static {v1, v3, v1, p1, v4}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 32
    .line 33
    .line 34
    iget-object p1, p0, Laehq;->a:[Ljava/lang/Object;

    .line 35
    .line 36
    iget v1, p0, Laehq;->b:I

    .line 37
    .line 38
    add-int/lit8 v1, v1, -0x1

    .line 39
    .line 40
    iput v1, p0, Laehq;->b:I

    .line 41
    .line 42
    aput-object v0, p1, v1

    .line 43
    .line 44
    move-object v0, v2

    .line 45
    :cond_0
    return-object v0
.end method

.method public final size()I
    .locals 0

    .line 1
    invoke-virtual {p0}, Laehq;->c()V

    .line 2
    .line 3
    .line 4
    iget p0, p0, Laehq;->b:I

    .line 5
    .line 6
    return p0
.end method
