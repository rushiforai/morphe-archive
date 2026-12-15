.class public final Lerw;
.super Lesb;
.source "PG"


# instance fields
.field private final a:Lwyx;

.field private final b:I


# direct methods
.method public constructor <init>(Lwyx;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lesb;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lerw;->a:Lwyx;

    .line 5
    .line 6
    iput p2, p0, Lerw;->b:I

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Lerw;->b:I

    .line 2
    .line 3
    return p0
.end method

.method public final b()Lwyx;
    .locals 0

    .line 1
    iget-object p0, p0, Lerw;->a:Lwyx;

    .line 2
    .line 3
    return-object p0
.end method

.method public final c()V
    .locals 0

    .line 1
    return-void
.end method

.method public final d()V
    .locals 0

    .line 1
    return-void
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, p0, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Lesb;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Lesb;

    .line 10
    .line 11
    iget-object v1, p0, Lerw;->a:Lwyx;

    .line 12
    .line 13
    invoke-virtual {p1}, Lesb;->b()Lwyx;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    invoke-static {v1, v3}, Lwcs;->ae(Ljava/util/List;Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    if-eqz v1, :cond_0

    .line 22
    .line 23
    iget p0, p0, Lerw;->b:I

    .line 24
    .line 25
    invoke-virtual {p1}, Lesb;->a()I

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    if-ne p0, v1, :cond_0

    .line 30
    .line 31
    invoke-virtual {p1}, Lesb;->d()V

    .line 32
    .line 33
    .line 34
    invoke-virtual {p1}, Lesb;->c()V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    move v0, v2

    .line 39
    :cond_1
    :goto_0
    return v0
.end method

.method public final hashCode()I
    .locals 2

    .line 1
    iget-object v0, p0, Lerw;->a:Lwyx;

    .line 2
    .line 3
    invoke-virtual {v0}, Lwyx;->hashCode()I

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
    mul-int/2addr v0, v1

    .line 12
    iget p0, p0, Lerw;->b:I

    .line 13
    .line 14
    xor-int/2addr v0, p0

    .line 15
    const p0, -0x2aff6277

    .line 16
    .line 17
    .line 18
    mul-int/2addr v0, p0

    .line 19
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    iget-object v0, p0, Lerw;->a:Lwyx;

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
    const-string v2, "TextEmbeddingRequest{messages="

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
    const-string v0, ", overrideRequestKind="

    .line 18
    .line 19
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 20
    .line 21
    .line 22
    iget p0, p0, Lerw;->b:I

    .line 23
    .line 24
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 25
    .line 26
    .line 27
    const-string p0, ", taskConfig=null, outputDimension=null}"

    .line 28
    .line 29
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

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
