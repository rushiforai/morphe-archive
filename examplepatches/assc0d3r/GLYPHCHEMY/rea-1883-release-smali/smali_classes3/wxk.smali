.class abstract Lwxk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/Iterator;


# instance fields
.field b:I

.field c:I

.field final synthetic d:Lwxl;


# direct methods
.method public constructor <init>(Lwxl;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lwxk;->d:Lwxl;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    const/4 p1, 0x0

    .line 10
    iput p1, p0, Lwxk;->b:I

    .line 11
    .line 12
    const/4 p1, -0x1

    .line 13
    iput p1, p0, Lwxk;->c:I

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public abstract a(I)Ljava/lang/Object;
.end method

.method public final hasNext()Z
    .locals 3

    .line 1
    :goto_0
    iget v0, p0, Lwxk;->b:I

    .line 2
    .line 3
    iget-object v1, p0, Lwxk;->d:Lwxl;

    .line 4
    .line 5
    iget-object v2, v1, Lwxl;->a:[Ljava/lang/Enum;

    .line 6
    .line 7
    array-length v2, v2

    .line 8
    if-ge v0, v2, :cond_1

    .line 9
    .line 10
    iget-object v1, v1, Lwxl;->b:[I

    .line 11
    .line 12
    aget v1, v1, v0

    .line 13
    .line 14
    if-lez v1, :cond_0

    .line 15
    .line 16
    const/4 p0, 0x1

    .line 17
    goto :goto_1

    .line 18
    :cond_0
    add-int/lit8 v0, v0, 0x1

    .line 19
    .line 20
    iput v0, p0, Lwxk;->b:I

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_1
    const/4 p0, 0x0

    .line 24
    :goto_1
    return p0
.end method

.method public final next()Ljava/lang/Object;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lwxk;->hasNext()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget v0, p0, Lwxk;->b:I

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Lwxk;->a(I)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iget v1, p0, Lwxk;->b:I

    .line 14
    .line 15
    iput v1, p0, Lwxk;->c:I

    .line 16
    .line 17
    add-int/lit8 v1, v1, 0x1

    .line 18
    .line 19
    iput v1, p0, Lwxk;->b:I

    .line 20
    .line 21
    return-object v0

    .line 22
    :cond_0
    new-instance p0, Ljava/util/NoSuchElementException;

    .line 23
    .line 24
    invoke-direct {p0}, Ljava/util/NoSuchElementException;-><init>()V

    .line 25
    .line 26
    .line 27
    throw p0
.end method

.method public final remove()V
    .locals 9

    .line 1
    iget v0, p0, Lwxk;->c:I

    .line 2
    .line 3
    not-int v0, v0

    .line 4
    ushr-int/lit8 v0, v0, 0x1f

    .line 5
    .line 6
    const-string v1, "no calls to next() since the last call to remove()"

    .line 7
    .line 8
    invoke-static {v0, v1}, Lwcs;->bu(ZLjava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lwxk;->d:Lwxl;

    .line 12
    .line 13
    iget-object v1, v0, Lwxl;->b:[I

    .line 14
    .line 15
    iget v2, p0, Lwxk;->c:I

    .line 16
    .line 17
    aget v3, v1, v2

    .line 18
    .line 19
    const/4 v4, -0x1

    .line 20
    if-lez v3, :cond_0

    .line 21
    .line 22
    iget v5, v0, Lwxl;->c:I

    .line 23
    .line 24
    add-int/2addr v5, v4

    .line 25
    iput v5, v0, Lwxl;->c:I

    .line 26
    .line 27
    iget-wide v5, v0, Lwxl;->d:J

    .line 28
    .line 29
    int-to-long v7, v3

    .line 30
    sub-long/2addr v5, v7

    .line 31
    iput-wide v5, v0, Lwxl;->d:J

    .line 32
    .line 33
    const/4 v0, 0x0

    .line 34
    aput v0, v1, v2

    .line 35
    .line 36
    :cond_0
    iput v4, p0, Lwxk;->c:I

    .line 37
    .line 38
    return-void
.end method
