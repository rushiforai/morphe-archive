.class final Ladwd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laeam;


# instance fields
.field final synthetic a:Ladwf;

.field private final b:Ladzr;

.field private c:Z


# direct methods
.method public constructor <init>(Ladwf;)V
    .locals 1

    .line 1
    iput-object p1, p0, Ladwd;->a:Ladwf;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v0, Ladzr;

    .line 7
    .line 8
    iget-object p1, p1, Ladwf;->f:Ladug;

    .line 9
    .line 10
    iget-object p1, p1, Ladug;->c:Ladzh;

    .line 11
    .line 12
    invoke-interface {p1}, Ladzh;->jV()Laeaq;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    invoke-direct {v0, p1}, Ladzr;-><init>(Laeaq;)V

    .line 17
    .line 18
    .line 19
    iput-object v0, p0, Ladwd;->b:Ladzr;

    .line 20
    .line 21
    return-void
.end method


# virtual methods
.method public final close()V
    .locals 2

    .line 1
    iget-boolean v0, p0, Ladwd;->c:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    iput-boolean v0, p0, Ladwd;->c:Z

    .line 7
    .line 8
    iget-object v0, p0, Ladwd;->a:Ladwf;

    .line 9
    .line 10
    iget-object v1, v0, Ladwf;->f:Ladug;

    .line 11
    .line 12
    iget-object v1, v1, Ladug;->c:Ladzh;

    .line 13
    .line 14
    invoke-interface {v1}, Ladzh;->flush()V

    .line 15
    .line 16
    .line 17
    iget-object p0, p0, Ladwd;->b:Ladzr;

    .line 18
    .line 19
    invoke-static {p0}, Ladwf;->n(Ladzr;)V

    .line 20
    .line 21
    .line 22
    const/4 p0, 0x3

    .line 23
    iput p0, v0, Ladwf;->d:I

    .line 24
    .line 25
    :cond_0
    return-void
.end method

.method public final flush()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Ladwd;->c:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Ladwd;->a:Ladwf;

    .line 6
    .line 7
    iget-object p0, p0, Ladwf;->f:Ladug;

    .line 8
    .line 9
    iget-object p0, p0, Ladug;->c:Ladzh;

    .line 10
    .line 11
    invoke-interface {p0}, Ladzh;->flush()V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final jV()Laeaq;
    .locals 0

    .line 1
    iget-object p0, p0, Ladwd;->b:Ladzr;

    .line 2
    .line 3
    return-object p0
.end method

.method public final jW(Ladzg;J)V
    .locals 4

    .line 1
    iget-boolean v0, p0, Ladwd;->c:Z

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-wide v0, p1, Ladzg;->b:J

    .line 6
    .line 7
    sget v2, Ladto;->a:I

    .line 8
    .line 9
    const-wide/16 v2, 0x0

    .line 10
    .line 11
    cmp-long v2, v0, v2

    .line 12
    .line 13
    if-ltz v2, :cond_0

    .line 14
    .line 15
    cmp-long v2, v0, p2

    .line 16
    .line 17
    if-ltz v2, :cond_0

    .line 18
    .line 19
    iget-object p0, p0, Ladwd;->a:Ladwf;

    .line 20
    .line 21
    iget-object p0, p0, Ladwf;->f:Ladug;

    .line 22
    .line 23
    iget-object p0, p0, Ladug;->c:Ladzh;

    .line 24
    .line 25
    invoke-interface {p0, p1, p2, p3}, Ladzh;->jW(Ladzg;J)V

    .line 26
    .line 27
    .line 28
    return-void

    .line 29
    :cond_0
    new-instance p0, Ljava/lang/ArrayIndexOutOfBoundsException;

    .line 30
    .line 31
    new-instance p1, Ljava/lang/StringBuilder;

    .line 32
    .line 33
    const-string p2, "length="

    .line 34
    .line 35
    invoke-direct {p1, p2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {p1, v0, v1}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 39
    .line 40
    .line 41
    const-string p2, ", offset=0, count=0"

    .line 42
    .line 43
    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 44
    .line 45
    .line 46
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    invoke-direct {p0, p1}, Ljava/lang/ArrayIndexOutOfBoundsException;-><init>(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    throw p0

    .line 54
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 55
    .line 56
    const-string p1, "closed"

    .line 57
    .line 58
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    throw p0
.end method
