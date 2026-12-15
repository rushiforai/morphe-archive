.class public final Leqd;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Leso;

.field public final b:Z


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 9
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>(Leso;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Leqd;->a:Leso;

    .line 5
    .line 6
    iput-boolean p2, p0, Leqd;->b:Z

    .line 7
    .line 8
    return-void
.end method

.method public static a(Lepa;)Leqd;
    .locals 3

    .line 1
    instance-of v0, p0, Leqb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, Leqb;

    .line 6
    .line 7
    iget-object v0, p0, Leqb;->i:Lwsp;

    .line 8
    .line 9
    new-instance v1, Leqd;

    .line 10
    .line 11
    new-instance v2, Leso;

    .line 12
    .line 13
    invoke-direct {v2, v0}, Leso;-><init>(Lwsp;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0}, Leqb;->h()Z

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    invoke-direct {v1, v2, p0}, Leqd;-><init>(Leso;Z)V

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    new-instance v1, Leqd;

    .line 25
    .line 26
    new-instance p0, Leso;

    .line 27
    .line 28
    sget-object v0, Lwpq;->a:Lwsp;

    .line 29
    .line 30
    invoke-direct {p0, v0}, Leso;-><init>(Lwsp;)V

    .line 31
    .line 32
    .line 33
    const/4 v0, 0x0

    .line 34
    invoke-direct {v1, p0, v0}, Leqd;-><init>(Leso;Z)V

    .line 35
    .line 36
    .line 37
    :goto_0
    return-object v1
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, p0, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Leqd;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Leqd;

    .line 10
    .line 11
    iget-object v1, p0, Leqd;->a:Leso;

    .line 12
    .line 13
    iget-object v3, p1, Leqd;->a:Leso;

    .line 14
    .line 15
    invoke-virtual {v1, v3}, Leso;->equals(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    iget-boolean p0, p0, Leqd;->b:Z

    .line 22
    .line 23
    iget-boolean p1, p1, Leqd;->b:Z

    .line 24
    .line 25
    if-eq p0, p1, :cond_1

    .line 26
    .line 27
    :cond_0
    move v0, v2

    .line 28
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 3

    .line 1
    iget-object v0, p0, Leqd;->a:Leso;

    .line 2
    .line 3
    invoke-virtual {v0}, Leso;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const v1, 0xf4243

    .line 8
    .line 9
    .line 10
    xor-int/2addr v0, v1

    .line 11
    const/4 v2, 0x1

    .line 12
    iget-boolean p0, p0, Leqd;->b:Z

    .line 13
    .line 14
    if-eq v2, p0, :cond_0

    .line 15
    .line 16
    const/16 p0, 0x4d5

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/16 p0, 0x4cf

    .line 20
    .line 21
    :goto_0
    mul-int/2addr v0, v1

    .line 22
    xor-int/2addr v0, p0

    .line 23
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    iget-object v0, p0, Leqd;->a:Leso;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Ljava/lang/StringBuilder;

    .line 8
    .line 9
    const-string v2, "ApiCallContext{startTime="

    .line 10
    .line 11
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 15
    .line 16
    .line 17
    const-string v0, ", isServiceOriginallyBound="

    .line 18
    .line 19
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 20
    .line 21
    .line 22
    iget-boolean p0, p0, Leqd;->b:Z

    .line 23
    .line 24
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 25
    .line 26
    .line 27
    const/16 p0, 0x7d

    .line 28
    .line 29
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 30
    .line 31
    .line 32
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    return-object p0
.end method
