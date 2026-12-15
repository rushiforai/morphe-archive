.class public final Lqbp;
.super Ldtk;
.source "PG"


# instance fields
.field public final a:Z

.field public final b:Z

.field public final c:Z

.field public final d:Z

.field public final e:I


# direct methods
.method public constructor <init>(ZZZZI)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ldtk;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-boolean p1, p0, Lqbp;->a:Z

    .line 5
    .line 6
    iput-boolean p2, p0, Lqbp;->b:Z

    .line 7
    .line 8
    iput-boolean p3, p0, Lqbp;->c:Z

    .line 9
    .line 10
    iput-boolean p4, p0, Lqbp;->d:Z

    .line 11
    .line 12
    iput p5, p0, Lqbp;->e:I

    .line 13
    .line 14
    return-void
.end method

.method public static r()Lqbd;
    .locals 2

    .line 1
    new-instance v0, Lqbd;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-virtual {v0, v1}, Lqbd;->b(Z)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {v0, v1}, Lqbd;->f(Z)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0, v1}, Lqbd;->c(Z)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {v0, v1}, Lqbd;->d(Z)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {v0, v1}, Lqbd;->e(I)V

    .line 20
    .line 21
    .line 22
    return-object v0
.end method


# virtual methods
.method public final a(Lqbp;)Z
    .locals 4

    .line 1
    iget-boolean v0, p0, Lqbp;->c:Z

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-nez v0, :cond_1

    .line 6
    .line 7
    iget-boolean v3, p1, Lqbp;->c:Z

    .line 8
    .line 9
    if-nez v3, :cond_1

    .line 10
    .line 11
    iget-boolean v0, p0, Lqbp;->d:Z

    .line 12
    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    iget-boolean v3, p1, Lqbp;->d:Z

    .line 16
    .line 17
    if-nez v3, :cond_0

    .line 18
    .line 19
    iget-boolean v0, p0, Lqbp;->b:Z

    .line 20
    .line 21
    iget-boolean v3, p1, Lqbp;->b:Z

    .line 22
    .line 23
    if-ne v0, v3, :cond_2

    .line 24
    .line 25
    iget-boolean p0, p0, Lqbp;->a:Z

    .line 26
    .line 27
    iget-boolean p1, p1, Lqbp;->a:Z

    .line 28
    .line 29
    if-ne p0, p1, :cond_2

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    iget-boolean p0, p1, Lqbp;->d:Z

    .line 33
    .line 34
    if-ne v0, p0, :cond_2

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_1
    iget-boolean p0, p1, Lqbp;->c:Z

    .line 38
    .line 39
    if-eq v0, p0, :cond_3

    .line 40
    .line 41
    :cond_2
    move v1, v2

    .line 42
    :cond_3
    :goto_0
    return v1
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    instance-of v0, p1, Lqbp;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Lqbp;

    .line 7
    .line 8
    iget-boolean v0, p0, Lqbp;->a:Z

    .line 9
    .line 10
    iget-boolean v2, p1, Lqbp;->a:Z

    .line 11
    .line 12
    if-ne v0, v2, :cond_0

    .line 13
    .line 14
    iget-boolean v0, p0, Lqbp;->b:Z

    .line 15
    .line 16
    iget-boolean v2, p1, Lqbp;->b:Z

    .line 17
    .line 18
    if-ne v0, v2, :cond_0

    .line 19
    .line 20
    iget-boolean v0, p0, Lqbp;->c:Z

    .line 21
    .line 22
    iget-boolean v2, p1, Lqbp;->c:Z

    .line 23
    .line 24
    if-ne v0, v2, :cond_0

    .line 25
    .line 26
    iget-boolean v0, p0, Lqbp;->d:Z

    .line 27
    .line 28
    iget-boolean v2, p1, Lqbp;->d:Z

    .line 29
    .line 30
    if-ne v0, v2, :cond_0

    .line 31
    .line 32
    iget p0, p0, Lqbp;->e:I

    .line 33
    .line 34
    iget p1, p1, Lqbp;->e:I

    .line 35
    .line 36
    if-ne p0, p1, :cond_0

    .line 37
    .line 38
    const/4 v1, 0x1

    .line 39
    :cond_0
    return v1
.end method

.method public final hashCode()I
    .locals 4

    .line 1
    iget-boolean v0, p0, Lqbp;->a:Z

    .line 2
    .line 3
    invoke-static {v0}, La;->i(Z)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-boolean v1, p0, Lqbp;->d:Z

    .line 8
    .line 9
    iget-boolean v2, p0, Lqbp;->c:Z

    .line 10
    .line 11
    iget-boolean v3, p0, Lqbp;->b:Z

    .line 12
    .line 13
    mul-int/lit8 v0, v0, 0x1f

    .line 14
    .line 15
    invoke-static {v3}, La;->i(Z)I

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    add-int/2addr v0, v3

    .line 20
    mul-int/lit8 v0, v0, 0x1f

    .line 21
    .line 22
    invoke-static {v2}, La;->i(Z)I

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    add-int/2addr v0, v2

    .line 27
    mul-int/lit8 v0, v0, 0x1f

    .line 28
    .line 29
    invoke-static {v1}, La;->i(Z)I

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    add-int/2addr v0, v1

    .line 34
    mul-int/lit8 v0, v0, 0x1f

    .line 35
    .line 36
    iget p0, p0, Lqbp;->e:I

    .line 37
    .line 38
    add-int/2addr v0, p0

    .line 39
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 5

    .line 1
    iget-boolean v0, p0, Lqbp;->a:Z

    .line 2
    .line 3
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/4 v1, 0x5

    .line 8
    new-array v1, v1, [Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    aput-object v0, v1, v2

    .line 12
    .line 13
    iget-boolean v0, p0, Lqbp;->b:Z

    .line 14
    .line 15
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    const/4 v3, 0x1

    .line 20
    aput-object v0, v1, v3

    .line 21
    .line 22
    iget-boolean v0, p0, Lqbp;->c:Z

    .line 23
    .line 24
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    const/4 v3, 0x2

    .line 29
    aput-object v0, v1, v3

    .line 30
    .line 31
    iget-boolean v0, p0, Lqbp;->d:Z

    .line 32
    .line 33
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    const/4 v3, 0x3

    .line 38
    aput-object v0, v1, v3

    .line 39
    .line 40
    iget p0, p0, Lqbp;->e:I

    .line 41
    .line 42
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    const/4 v0, 0x4

    .line 47
    aput-object p0, v1, v0

    .line 48
    .line 49
    const-string p0, "allowMetered;requireCharging;foreground;immediately;priority"

    .line 50
    .line 51
    const-string v0, ";"

    .line 52
    .line 53
    invoke-virtual {p0, v0}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    new-instance v0, Ljava/lang/StringBuilder;

    .line 58
    .line 59
    const-string v3, "qbp["

    .line 60
    .line 61
    invoke-direct {v0, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    :goto_0
    array-length v3, p0

    .line 65
    if-ge v2, v3, :cond_1

    .line 66
    .line 67
    aget-object v4, p0, v2

    .line 68
    .line 69
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 70
    .line 71
    .line 72
    const/16 v4, 0x3d

    .line 73
    .line 74
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 75
    .line 76
    .line 77
    aget-object v4, v1, v2

    .line 78
    .line 79
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 80
    .line 81
    .line 82
    add-int/lit8 v3, v3, -0x1

    .line 83
    .line 84
    if-eq v2, v3, :cond_0

    .line 85
    .line 86
    const-string v3, ", "

    .line 87
    .line 88
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 89
    .line 90
    .line 91
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 92
    .line 93
    goto :goto_0

    .line 94
    :cond_1
    const/16 p0, 0x5d

    .line 95
    .line 96
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 97
    .line 98
    .line 99
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    return-object p0
.end method
