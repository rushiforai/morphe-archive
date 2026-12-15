.class public final Lj$/time/temporal/p;
.super Ljava/lang/Object;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Ljava/io/Serializable;


# static fields
.field private static final serialVersionUID:J = -0x658e56a90d32a548L


# instance fields
.field public final a:J

.field public final b:J

.field public final c:J

.field public final d:J


# direct methods
.method public constructor <init>(JJJJ)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-wide p1, p0, Lj$/time/temporal/p;->a:J

    .line 5
    .line 6
    iput-wide p3, p0, Lj$/time/temporal/p;->b:J

    .line 7
    .line 8
    iput-wide p5, p0, Lj$/time/temporal/p;->c:J

    .line 9
    .line 10
    iput-wide p7, p0, Lj$/time/temporal/p;->d:J

    .line 11
    .line 12
    return-void
.end method

.method public static f(JJ)Lj$/time/temporal/p;
    .locals 9

    .line 1
    cmp-long v0, p0, p2

    .line 2
    .line 3
    if-gtz v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lj$/time/temporal/p;

    .line 6
    .line 7
    move-wide v3, p0

    .line 8
    move-wide v7, p2

    .line 9
    move-wide v1, p0

    .line 10
    move-wide v5, p2

    .line 11
    invoke-direct/range {v0 .. v8}, Lj$/time/temporal/p;-><init>(JJJJ)V

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const-string p0, "Minimum value must be less than maximum value"

    .line 16
    .line 17
    invoke-static {p0}, Lj$/time/f;->b(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    const/4 v0, 0x0

    .line 21
    :goto_0
    return-object v0
.end method

.method public static g(JJJ)Lj$/time/temporal/p;
    .locals 9

    .line 1
    const-wide/16 v3, 0x1

    .line 2
    .line 3
    cmp-long v0, p0, v3

    .line 4
    .line 5
    if-gtz v0, :cond_2

    .line 6
    .line 7
    cmp-long v0, p2, p4

    .line 8
    .line 9
    if-gtz v0, :cond_1

    .line 10
    .line 11
    cmp-long v0, v3, p4

    .line 12
    .line 13
    if-gtz v0, :cond_0

    .line 14
    .line 15
    new-instance v0, Lj$/time/temporal/p;

    .line 16
    .line 17
    move-wide v1, p0

    .line 18
    move-wide v5, p2

    .line 19
    move-wide v7, p4

    .line 20
    invoke-direct/range {v0 .. v8}, Lj$/time/temporal/p;-><init>(JJJJ)V

    .line 21
    .line 22
    .line 23
    goto :goto_1

    .line 24
    :cond_0
    const-string p0, "Minimum value must be less than maximum value"

    .line 25
    .line 26
    invoke-static {p0}, Lj$/time/f;->b(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_1
    const-string p0, "Smallest maximum value must be less than largest maximum value"

    .line 31
    .line 32
    invoke-static {p0}, Lj$/time/f;->b(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_2
    const-string p0, "Smallest minimum value must be less than largest minimum value"

    .line 37
    .line 38
    invoke-static {p0}, Lj$/time/f;->b(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    :goto_0
    const/4 v0, 0x0

    .line 42
    :goto_1
    return-object v0
.end method

.method private readObject(Ljava/io/ObjectInputStream;)V
    .locals 4

    .line 1
    invoke-virtual {p1}, Ljava/io/ObjectInputStream;->defaultReadObject()V

    .line 2
    .line 3
    .line 4
    iget-wide v0, p0, Lj$/time/temporal/p;->a:J

    .line 5
    .line 6
    iget-wide v2, p0, Lj$/time/temporal/p;->b:J

    .line 7
    .line 8
    cmp-long p1, v0, v2

    .line 9
    .line 10
    if-gtz p1, :cond_2

    .line 11
    .line 12
    iget-wide v0, p0, Lj$/time/temporal/p;->c:J

    .line 13
    .line 14
    iget-wide p0, p0, Lj$/time/temporal/p;->d:J

    .line 15
    .line 16
    cmp-long v0, v0, p0

    .line 17
    .line 18
    if-gtz v0, :cond_1

    .line 19
    .line 20
    cmp-long p0, v2, p0

    .line 21
    .line 22
    if-gtz p0, :cond_0

    .line 23
    .line 24
    return-void

    .line 25
    :cond_0
    new-instance p0, Ljava/io/InvalidObjectException;

    .line 26
    .line 27
    const-string p1, "Minimum value must be less than maximum value"

    .line 28
    .line 29
    invoke-direct {p0, p1}, Ljava/io/InvalidObjectException;-><init>(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    throw p0

    .line 33
    :cond_1
    new-instance p0, Ljava/io/InvalidObjectException;

    .line 34
    .line 35
    const-string p1, "Smallest maximum value must be less than largest maximum value"

    .line 36
    .line 37
    invoke-direct {p0, p1}, Ljava/io/InvalidObjectException;-><init>(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    throw p0

    .line 41
    :cond_2
    new-instance p0, Ljava/io/InvalidObjectException;

    .line 42
    .line 43
    const-string p1, "Smallest minimum value must be less than largest minimum value"

    .line 44
    .line 45
    invoke-direct {p0, p1}, Ljava/io/InvalidObjectException;-><init>(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    throw p0
.end method


# virtual methods
.method public final a(JLj$/time/temporal/m;)I
    .locals 1

    .line 1
    invoke-virtual {p0}, Lj$/time/temporal/p;->d()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1, p2}, Lj$/time/temporal/p;->e(J)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    long-to-int p0, p1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    invoke-virtual {p0, p1, p2, p3}, Lj$/time/temporal/p;->c(JLj$/time/temporal/m;)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-static {p0}, Lj$/time/f;->h(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    const/4 p0, 0x0

    .line 23
    :goto_0
    return p0
.end method

.method public final b(JLj$/time/temporal/m;)V
    .locals 1

    .line 1
    invoke-virtual {p0, p1, p2}, Lj$/time/temporal/p;->e(J)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1, p2, p3}, Lj$/time/temporal/p;->c(JLj$/time/temporal/m;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-static {p0}, Lj$/time/f;->h(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final c(JLj$/time/temporal/m;)Ljava/lang/String;
    .locals 3

    .line 1
    const-string v0, "): "

    .line 2
    .line 3
    if-eqz p3, :cond_0

    .line 4
    .line 5
    invoke-static {p3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p3

    .line 9
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    new-instance v1, Ljava/lang/StringBuilder;

    .line 14
    .line 15
    const-string v2, "Invalid value for "

    .line 16
    .line 17
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v1, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    const-string p3, " (valid values "

    .line 24
    .line 25
    invoke-virtual {v1, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 29
    .line 30
    .line 31
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 32
    .line 33
    .line 34
    invoke-virtual {v1, p1, p2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 35
    .line 36
    .line 37
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    goto :goto_0

    .line 42
    :cond_0
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    new-instance p3, Ljava/lang/StringBuilder;

    .line 47
    .line 48
    const-string v1, "Invalid value (valid values "

    .line 49
    .line 50
    invoke-direct {p3, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    invoke-virtual {p3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 54
    .line 55
    .line 56
    invoke-virtual {p3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 57
    .line 58
    .line 59
    invoke-virtual {p3, p1, p2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 60
    .line 61
    .line 62
    invoke-virtual {p3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    :goto_0
    return-object p0
.end method

.method public final d()Z
    .locals 4

    .line 1
    iget-wide v0, p0, Lj$/time/temporal/p;->a:J

    .line 2
    .line 3
    const-wide/32 v2, -0x80000000

    .line 4
    .line 5
    .line 6
    cmp-long v0, v0, v2

    .line 7
    .line 8
    if-ltz v0, :cond_0

    .line 9
    .line 10
    iget-wide v0, p0, Lj$/time/temporal/p;->d:J

    .line 11
    .line 12
    const-wide/32 v2, 0x7fffffff

    .line 13
    .line 14
    .line 15
    cmp-long p0, v0, v2

    .line 16
    .line 17
    if-gtz p0, :cond_0

    .line 18
    .line 19
    const/4 p0, 0x1

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 p0, 0x0

    .line 22
    :goto_0
    return p0
.end method

.method public final e(J)Z
    .locals 2

    .line 1
    iget-wide v0, p0, Lj$/time/temporal/p;->a:J

    .line 2
    .line 3
    cmp-long v0, p1, v0

    .line 4
    .line 5
    if-ltz v0, :cond_0

    .line 6
    .line 7
    iget-wide v0, p0, Lj$/time/temporal/p;->d:J

    .line 8
    .line 9
    cmp-long p0, p1, v0

    .line 10
    .line 11
    if-gtz p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x0

    .line 16
    :goto_0
    return p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 7

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, p0, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Lj$/time/temporal/p;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Lj$/time/temporal/p;

    .line 10
    .line 11
    iget-wide v3, p0, Lj$/time/temporal/p;->a:J

    .line 12
    .line 13
    iget-wide v5, p1, Lj$/time/temporal/p;->a:J

    .line 14
    .line 15
    cmp-long v1, v3, v5

    .line 16
    .line 17
    if-nez v1, :cond_0

    .line 18
    .line 19
    iget-wide v3, p0, Lj$/time/temporal/p;->b:J

    .line 20
    .line 21
    iget-wide v5, p1, Lj$/time/temporal/p;->b:J

    .line 22
    .line 23
    cmp-long v1, v3, v5

    .line 24
    .line 25
    if-nez v1, :cond_0

    .line 26
    .line 27
    iget-wide v3, p0, Lj$/time/temporal/p;->c:J

    .line 28
    .line 29
    iget-wide v5, p1, Lj$/time/temporal/p;->c:J

    .line 30
    .line 31
    cmp-long v1, v3, v5

    .line 32
    .line 33
    if-nez v1, :cond_0

    .line 34
    .line 35
    iget-wide v3, p0, Lj$/time/temporal/p;->d:J

    .line 36
    .line 37
    iget-wide p0, p1, Lj$/time/temporal/p;->d:J

    .line 38
    .line 39
    cmp-long p0, v3, p0

    .line 40
    .line 41
    if-eqz p0, :cond_1

    .line 42
    .line 43
    :cond_0
    move v0, v2

    .line 44
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 9

    .line 1
    iget-wide v0, p0, Lj$/time/temporal/p;->b:J

    .line 2
    .line 3
    const/16 v2, 0x10

    .line 4
    .line 5
    shl-long v3, v0, v2

    .line 6
    .line 7
    iget-wide v5, p0, Lj$/time/temporal/p;->a:J

    .line 8
    .line 9
    add-long/2addr v5, v3

    .line 10
    const/16 v3, 0x30

    .line 11
    .line 12
    shr-long/2addr v0, v3

    .line 13
    add-long/2addr v5, v0

    .line 14
    iget-wide v0, p0, Lj$/time/temporal/p;->c:J

    .line 15
    .line 16
    const/16 v4, 0x20

    .line 17
    .line 18
    shl-long v7, v0, v4

    .line 19
    .line 20
    add-long/2addr v5, v7

    .line 21
    shr-long/2addr v0, v4

    .line 22
    add-long/2addr v5, v0

    .line 23
    iget-wide v0, p0, Lj$/time/temporal/p;->d:J

    .line 24
    .line 25
    shl-long v7, v0, v3

    .line 26
    .line 27
    add-long/2addr v5, v7

    .line 28
    shr-long/2addr v0, v2

    .line 29
    add-long/2addr v5, v0

    .line 30
    ushr-long v0, v5, v4

    .line 31
    .line 32
    xor-long/2addr v5, v0

    .line 33
    long-to-int p0, v5

    .line 34
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 7

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-wide v1, p0, Lj$/time/temporal/p;->a:J

    .line 7
    .line 8
    invoke-virtual {v0, v1, v2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 9
    .line 10
    .line 11
    iget-wide v3, p0, Lj$/time/temporal/p;->b:J

    .line 12
    .line 13
    cmp-long v1, v1, v3

    .line 14
    .line 15
    const/16 v2, 0x2f

    .line 16
    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 20
    .line 21
    .line 22
    invoke-virtual {v0, v3, v4}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 23
    .line 24
    .line 25
    :cond_0
    const-string v1, " - "

    .line 26
    .line 27
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 28
    .line 29
    .line 30
    iget-wide v3, p0, Lj$/time/temporal/p;->c:J

    .line 31
    .line 32
    invoke-virtual {v0, v3, v4}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 33
    .line 34
    .line 35
    iget-wide v5, p0, Lj$/time/temporal/p;->d:J

    .line 36
    .line 37
    cmp-long p0, v3, v5

    .line 38
    .line 39
    if-eqz p0, :cond_1

    .line 40
    .line 41
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 42
    .line 43
    .line 44
    invoke-virtual {v0, v5, v6}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 45
    .line 46
    .line 47
    :cond_1
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    return-object p0
.end method
