.class public final Luzf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Luvh;


# instance fields
.field public final a:Lwrk;

.field public final b:Z

.field public final c:Z

.field private final d:I

.field private final e:I


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 15
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>(IILwrk;ZZ)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput p1, p0, Luzf;->e:I

    .line 5
    .line 6
    iput p2, p0, Luzf;->d:I

    .line 7
    .line 8
    iput-object p3, p0, Luzf;->a:Lwrk;

    .line 9
    .line 10
    iput-boolean p4, p0, Luzf;->b:Z

    .line 11
    .line 12
    iput-boolean p5, p0, Luzf;->c:Z

    .line 13
    .line 14
    return-void
.end method

.method public static d()Luze;
    .locals 3

    .line 1
    new-instance v0, Luze;

    .line 2
    .line 3
    invoke-direct {v0}, Luze;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x3

    .line 7
    iput v1, v0, Luze;->a:I

    .line 8
    .line 9
    iget-byte v1, v0, Luze;->d:B

    .line 10
    .line 11
    sget-object v2, Lwpr;->a:Lwpr;

    .line 12
    .line 13
    iput-object v2, v0, Luze;->b:Lwrk;

    .line 14
    .line 15
    const/4 v2, 0x1

    .line 16
    iput-boolean v2, v0, Luze;->c:Z

    .line 17
    .line 18
    or-int/lit8 v1, v1, 0xb

    .line 19
    .line 20
    int-to-byte v1, v1

    .line 21
    iput-byte v1, v0, Luze;->d:B

    .line 22
    .line 23
    const/4 v1, 0x0

    .line 24
    invoke-virtual {v0, v1}, Luze;->b(Z)V

    .line 25
    .line 26
    .line 27
    iput v2, v0, Luze;->e:I

    .line 28
    .line 29
    iget-byte v1, v0, Luze;->d:B

    .line 30
    .line 31
    or-int/lit8 v1, v1, 0x30

    .line 32
    .line 33
    int-to-byte v1, v1

    .line 34
    iput-byte v1, v0, Luze;->d:B

    .line 35
    .line 36
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Luzf;->d:I

    .line 2
    .line 3
    return p0
.end method

.method public final b()Z
    .locals 1

    .line 1
    iget p0, p0, Luzf;->e:I

    .line 2
    .line 3
    const/4 v0, 0x2

    .line 4
    if-eq p0, v0, :cond_0

    .line 5
    .line 6
    const/4 p0, 0x1

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    :goto_0
    return p0
.end method

.method public final synthetic c()V
    .locals 0

    .line 1
    return-void
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, p0, :cond_2

    .line 3
    .line 4
    instance-of v1, p1, Luzf;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    check-cast p1, Luzf;

    .line 10
    .line 11
    iget v1, p0, Luzf;->e:I

    .line 12
    .line 13
    iget v3, p1, Luzf;->e:I

    .line 14
    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    if-ne v1, v3, :cond_1

    .line 18
    .line 19
    iget v1, p0, Luzf;->d:I

    .line 20
    .line 21
    iget v3, p1, Luzf;->d:I

    .line 22
    .line 23
    if-ne v1, v3, :cond_1

    .line 24
    .line 25
    iget-object v1, p0, Luzf;->a:Lwrk;

    .line 26
    .line 27
    iget-object v3, p1, Luzf;->a:Lwrk;

    .line 28
    .line 29
    invoke-virtual {v1, v3}, Lwrk;->equals(Ljava/lang/Object;)Z

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    if-eqz v1, :cond_1

    .line 34
    .line 35
    iget-boolean v1, p0, Luzf;->b:Z

    .line 36
    .line 37
    iget-boolean v3, p1, Luzf;->b:Z

    .line 38
    .line 39
    if-ne v1, v3, :cond_1

    .line 40
    .line 41
    iget-boolean p0, p0, Luzf;->c:Z

    .line 42
    .line 43
    iget-boolean p1, p1, Luzf;->c:Z

    .line 44
    .line 45
    if-ne p0, p1, :cond_1

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_0
    const/4 p0, 0x0

    .line 49
    throw p0

    .line 50
    :cond_1
    move v0, v2

    .line 51
    :cond_2
    :goto_0
    return v0
.end method

.method public final hashCode()I
    .locals 7

    .line 1
    iget v0, p0, Luzf;->e:I

    .line 2
    .line 3
    invoke-static {v0}, La;->aL(I)V

    .line 4
    .line 5
    .line 6
    iget-boolean v1, p0, Luzf;->b:Z

    .line 7
    .line 8
    const/16 v2, 0x4cf

    .line 9
    .line 10
    const/16 v3, 0x4d5

    .line 11
    .line 12
    const/4 v4, 0x1

    .line 13
    if-eq v4, v1, :cond_0

    .line 14
    .line 15
    move v1, v3

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    move v1, v2

    .line 18
    :goto_0
    const v5, 0xf4243

    .line 19
    .line 20
    .line 21
    xor-int/2addr v0, v5

    .line 22
    iget v6, p0, Luzf;->d:I

    .line 23
    .line 24
    mul-int/2addr v0, v5

    .line 25
    xor-int/2addr v0, v6

    .line 26
    mul-int/2addr v0, v5

    .line 27
    const v6, 0x79a31aac

    .line 28
    .line 29
    .line 30
    xor-int/2addr v0, v6

    .line 31
    mul-int/2addr v0, v5

    .line 32
    xor-int/2addr v0, v3

    .line 33
    iget-boolean p0, p0, Luzf;->c:Z

    .line 34
    .line 35
    if-eq v4, p0, :cond_1

    .line 36
    .line 37
    move v2, v3

    .line 38
    :cond_1
    mul-int/2addr v0, v5

    .line 39
    xor-int/2addr v0, v1

    .line 40
    mul-int/2addr v0, v5

    .line 41
    xor-int/2addr v0, v2

    .line 42
    mul-int/2addr v0, v5

    .line 43
    xor-int/2addr v0, v3

    .line 44
    mul-int/2addr v0, v5

    .line 45
    xor-int/2addr v0, v3

    .line 46
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    iget-object v0, p0, Luzf;->a:Lwrk;

    .line 2
    .line 3
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Ljava/lang/StringBuilder;

    .line 8
    .line 9
    const-string v2, "MemoryConfigurations{enablement="

    .line 10
    .line 11
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    iget v2, p0, Luzf;->e:I

    .line 15
    .line 16
    invoke-static {v2}, Luvi;->a(I)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    const-string v2, ", rateLimitPerSecond="

    .line 24
    .line 25
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    iget v2, p0, Luzf;->d:I

    .line 29
    .line 30
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 31
    .line 32
    .line 33
    const-string v2, ", metricExtensionProvider="

    .line 34
    .line 35
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 36
    .line 37
    .line 38
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 39
    .line 40
    .line 41
    const-string v0, ", forceGcBeforeRecordMemory=false, captureDebugMetrics="

    .line 42
    .line 43
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 44
    .line 45
    .line 46
    iget-boolean v0, p0, Luzf;->b:Z

    .line 47
    .line 48
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 49
    .line 50
    .line 51
    const-string v0, ", captureMemoryInfo="

    .line 52
    .line 53
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 54
    .line 55
    .line 56
    iget-boolean p0, p0, Luzf;->c:Z

    .line 57
    .line 58
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 59
    .line 60
    .line 61
    const-string p0, ", recordMemoryPeriodically=false, randomizePeriodicMemoryMetricStartTime=false}"

    .line 62
    .line 63
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 64
    .line 65
    .line 66
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    return-object p0
.end method
