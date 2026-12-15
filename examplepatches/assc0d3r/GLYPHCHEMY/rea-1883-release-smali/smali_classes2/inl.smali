.class final Linl;
.super Ldtk;
.source "PG"


# instance fields
.field public final a:Ljava/lang/String;

.field public final b:Lwyx;

.field public final c:Lwyx;

.field private final d:I

.field private final e:I


# direct methods
.method public constructor <init>(Ljava/lang/String;Lwyx;Lwyx;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ldtk;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Linl;->a:Ljava/lang/String;

    .line 5
    .line 6
    const/4 p1, 0x0

    .line 7
    iput p1, p0, Linl;->d:I

    .line 8
    .line 9
    iput p1, p0, Linl;->e:I

    .line 10
    .line 11
    iput-object p2, p0, Linl;->b:Lwyx;

    .line 12
    .line 13
    iput-object p3, p0, Linl;->c:Lwyx;

    .line 14
    .line 15
    return-void
.end method

.method static a(Ljava/lang/String;)Linl;
    .locals 2

    .line 1
    new-instance v0, Linl;

    .line 2
    .line 3
    sget-object v1, Lxed;->a:Lwyx;

    .line 4
    .line 5
    invoke-direct {v0, p0, v1, v1}, Linl;-><init>(Ljava/lang/String;Lwyx;Lwyx;)V

    .line 6
    .line 7
    .line 8
    return-object v0
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    instance-of v0, p1, Linl;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Linl;

    .line 7
    .line 8
    iget v0, p1, Linl;->d:I

    .line 9
    .line 10
    iget v0, p1, Linl;->e:I

    .line 11
    .line 12
    iget-object v0, p0, Linl;->a:Ljava/lang/String;

    .line 13
    .line 14
    iget-object v2, p1, Linl;->a:Ljava/lang/String;

    .line 15
    .line 16
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-eqz v0, :cond_0

    .line 21
    .line 22
    iget-object v0, p0, Linl;->b:Lwyx;

    .line 23
    .line 24
    iget-object v2, p1, Linl;->b:Lwyx;

    .line 25
    .line 26
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    if-eqz v0, :cond_0

    .line 31
    .line 32
    iget-object p0, p0, Linl;->c:Lwyx;

    .line 33
    .line 34
    iget-object p1, p1, Linl;->c:Lwyx;

    .line 35
    .line 36
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    move-result p0

    .line 40
    if-eqz p0, :cond_0

    .line 41
    .line 42
    const/4 v1, 0x1

    .line 43
    :cond_0
    return v1
.end method

.method public final hashCode()I
    .locals 2

    .line 1
    iget-object v0, p0, Linl;->a:Ljava/lang/String;

    .line 2
    .line 3
    invoke-static {v0}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    mul-int/lit8 v0, v0, 0x1f

    .line 8
    .line 9
    iget-object v1, p0, Linl;->b:Lwyx;

    .line 10
    .line 11
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    add-int/2addr v0, v1

    .line 16
    iget-object p0, p0, Linl;->c:Lwyx;

    .line 17
    .line 18
    mul-int/lit8 v0, v0, 0x1f

    .line 19
    .line 20
    invoke-static {p0}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    add-int/2addr v0, p0

    .line 25
    return v0
.end method

.method final r()Z
    .locals 0

    .line 1
    iget-object p0, p0, Linl;->b:Lwyx;

    .line 2
    .line 3
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 5

    .line 1
    iget-object v0, p0, Linl;->a:Ljava/lang/String;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 5
    .line 6
    .line 7
    move-result-object v2

    .line 8
    const/4 v3, 0x5

    .line 9
    new-array v3, v3, [Ljava/lang/Object;

    .line 10
    .line 11
    const/4 v4, 0x1

    .line 12
    aput-object v2, v3, v4

    .line 13
    .line 14
    const/4 v4, 0x2

    .line 15
    aput-object v2, v3, v4

    .line 16
    .line 17
    iget-object v2, p0, Linl;->b:Lwyx;

    .line 18
    .line 19
    iget-object p0, p0, Linl;->c:Lwyx;

    .line 20
    .line 21
    aput-object v0, v3, v1

    .line 22
    .line 23
    const/4 v0, 0x3

    .line 24
    aput-object v2, v3, v0

    .line 25
    .line 26
    const/4 v0, 0x4

    .line 27
    aput-object p0, v3, v0

    .line 28
    .line 29
    const-string p0, "text;punctuationCount;caseCount;replacedWords;annotatedSubspans"

    .line 30
    .line 31
    const-string v0, ";"

    .line 32
    .line 33
    invoke-virtual {p0, v0}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    new-instance v0, Ljava/lang/StringBuilder;

    .line 38
    .line 39
    const-string v2, "inl["

    .line 40
    .line 41
    invoke-direct {v0, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    :goto_0
    array-length v2, p0

    .line 45
    if-ge v1, v2, :cond_1

    .line 46
    .line 47
    aget-object v4, p0, v1

    .line 48
    .line 49
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 50
    .line 51
    .line 52
    const/16 v4, 0x3d

    .line 53
    .line 54
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 55
    .line 56
    .line 57
    aget-object v4, v3, v1

    .line 58
    .line 59
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 60
    .line 61
    .line 62
    add-int/lit8 v2, v2, -0x1

    .line 63
    .line 64
    if-eq v1, v2, :cond_0

    .line 65
    .line 66
    const-string v2, ", "

    .line 67
    .line 68
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 69
    .line 70
    .line 71
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 72
    .line 73
    goto :goto_0

    .line 74
    :cond_1
    const/16 p0, 0x5d

    .line 75
    .line 76
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 77
    .line 78
    .line 79
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    return-object p0
.end method
