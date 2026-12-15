.class public final Luku;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/String;

.field public final b:I

.field public final c:I

.field public final d:C

.field public final e:Z

.field public final f:Z


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 17
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>(Ljava/lang/String;IICZZ)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luku;->a:Ljava/lang/String;

    .line 5
    .line 6
    iput p2, p0, Luku;->b:I

    .line 7
    .line 8
    iput p3, p0, Luku;->c:I

    .line 9
    .line 10
    iput-char p4, p0, Luku;->d:C

    .line 11
    .line 12
    iput-boolean p5, p0, Luku;->e:Z

    .line 13
    .line 14
    iput-boolean p6, p0, Luku;->f:Z

    .line 15
    .line 16
    return-void
.end method

.method public static a()Lukt;
    .locals 3

    .line 1
    new-instance v0, Lukt;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-byte v1, v0, Lukt;->c:B

    .line 7
    .line 8
    const/4 v2, 0x1

    .line 9
    or-int/2addr v1, v2

    .line 10
    int-to-byte v1, v1

    .line 11
    iput-byte v1, v0, Lukt;->c:B

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-virtual {v0, v1}, Lukt;->b(C)V

    .line 15
    .line 16
    .line 17
    iput-boolean v2, v0, Lukt;->b:Z

    .line 18
    .line 19
    iget-byte v2, v0, Lukt;->c:B

    .line 20
    .line 21
    or-int/lit8 v2, v2, 0x10

    .line 22
    .line 23
    int-to-byte v2, v2

    .line 24
    iput-byte v2, v0, Lukt;->c:B

    .line 25
    .line 26
    invoke-virtual {v0, v1}, Lukt;->e(I)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v0, v1}, Lukt;->c(Z)V

    .line 30
    .line 31
    .line 32
    const v1, 0x7fffffff

    .line 33
    .line 34
    .line 35
    invoke-virtual {v0, v1}, Lukt;->d(I)V

    .line 36
    .line 37
    .line 38
    return-object v0
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, p0, :cond_2

    .line 3
    .line 4
    instance-of v1, p1, Luku;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    check-cast p1, Luku;

    .line 10
    .line 11
    iget-object v1, p0, Luku;->a:Ljava/lang/String;

    .line 12
    .line 13
    if-nez v1, :cond_0

    .line 14
    .line 15
    iget-object v1, p1, Luku;->a:Ljava/lang/String;

    .line 16
    .line 17
    if-nez v1, :cond_1

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    iget-object v3, p1, Luku;->a:Ljava/lang/String;

    .line 21
    .line 22
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    if-eqz v1, :cond_1

    .line 27
    .line 28
    :goto_0
    iget v1, p0, Luku;->b:I

    .line 29
    .line 30
    iget v3, p1, Luku;->b:I

    .line 31
    .line 32
    if-ne v1, v3, :cond_1

    .line 33
    .line 34
    iget v1, p0, Luku;->c:I

    .line 35
    .line 36
    iget v3, p1, Luku;->c:I

    .line 37
    .line 38
    if-ne v1, v3, :cond_1

    .line 39
    .line 40
    iget-char v1, p0, Luku;->d:C

    .line 41
    .line 42
    iget-char v3, p1, Luku;->d:C

    .line 43
    .line 44
    if-ne v1, v3, :cond_1

    .line 45
    .line 46
    iget-boolean v1, p0, Luku;->e:Z

    .line 47
    .line 48
    iget-boolean v3, p1, Luku;->e:Z

    .line 49
    .line 50
    if-ne v1, v3, :cond_1

    .line 51
    .line 52
    iget-boolean p0, p0, Luku;->f:Z

    .line 53
    .line 54
    iget-boolean p1, p1, Luku;->f:Z

    .line 55
    .line 56
    if-eq p0, p1, :cond_2

    .line 57
    .line 58
    :cond_1
    move v0, v2

    .line 59
    :cond_2
    return v0
.end method

.method public final hashCode()I
    .locals 10

    .line 1
    iget-object v0, p0, Luku;->a:Ljava/lang/String;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    invoke-virtual {v0}, Ljava/lang/String;->hashCode()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    :goto_0
    iget v1, p0, Luku;->b:I

    .line 12
    .line 13
    iget v2, p0, Luku;->c:I

    .line 14
    .line 15
    iget-char v3, p0, Luku;->d:C

    .line 16
    .line 17
    iget-boolean v4, p0, Luku;->e:Z

    .line 18
    .line 19
    const/16 v5, 0x4d5

    .line 20
    .line 21
    const/16 v6, 0x4cf

    .line 22
    .line 23
    const/4 v7, 0x1

    .line 24
    if-eq v7, v4, :cond_1

    .line 25
    .line 26
    move v4, v5

    .line 27
    goto :goto_1

    .line 28
    :cond_1
    move v4, v6

    .line 29
    :goto_1
    const v8, 0xf4243

    .line 30
    .line 31
    .line 32
    xor-int/2addr v0, v8

    .line 33
    const v9, -0x2aff6277

    .line 34
    .line 35
    .line 36
    mul-int/2addr v0, v9

    .line 37
    xor-int/2addr v0, v1

    .line 38
    mul-int/2addr v0, v8

    .line 39
    xor-int/2addr v0, v2

    .line 40
    mul-int/2addr v0, v8

    .line 41
    xor-int/2addr v0, v3

    .line 42
    iget-boolean p0, p0, Luku;->f:Z

    .line 43
    .line 44
    if-ne v7, p0, :cond_2

    .line 45
    .line 46
    move v5, v6

    .line 47
    :cond_2
    mul-int/2addr v0, v8

    .line 48
    xor-int/2addr v0, v4

    .line 49
    mul-int/2addr v0, v8

    .line 50
    xor-int/2addr v0, v5

    .line 51
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "Column{name="

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Luku;->a:Ljava/lang/String;

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    const-string v1, ", width=0, minWidth="

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 16
    .line 17
    .line 18
    iget v1, p0, Luku;->b:I

    .line 19
    .line 20
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    const-string v1, ", maxWidth="

    .line 24
    .line 25
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    iget v1, p0, Luku;->c:I

    .line 29
    .line 30
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 31
    .line 32
    .line 33
    const-string v1, ", border="

    .line 34
    .line 35
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 36
    .line 37
    .line 38
    iget-char v1, p0, Luku;->d:C

    .line 39
    .line 40
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    const-string v1, ", autoWidth="

    .line 44
    .line 45
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    iget-boolean v1, p0, Luku;->e:Z

    .line 49
    .line 50
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 51
    .line 52
    .line 53
    const-string v1, ", leftAligned="

    .line 54
    .line 55
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 56
    .line 57
    .line 58
    iget-boolean p0, p0, Luku;->f:Z

    .line 59
    .line 60
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 61
    .line 62
    .line 63
    const/16 p0, 0x7d

    .line 64
    .line 65
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    return-object p0
.end method
