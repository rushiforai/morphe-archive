.class public final Lojs;
.super Ldtk;
.source "PG"


# instance fields
.field public final a:I

.field public final b:Lwyx;

.field public final c:Lqge;

.field public final d:I

.field public final e:Lojr;

.field public final f:I

.field public final g:Ljava/lang/Class;

.field public final h:Z


# direct methods
.method public constructor <init>(ILwyx;Lqge;ILojr;ILjava/lang/Class;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ldtk;-><init>()V

    .line 2
    .line 3
    .line 4
    iput p1, p0, Lojs;->a:I

    .line 5
    .line 6
    iput-object p2, p0, Lojs;->b:Lwyx;

    .line 7
    .line 8
    iput-object p3, p0, Lojs;->c:Lqge;

    .line 9
    .line 10
    iput p4, p0, Lojs;->d:I

    .line 11
    .line 12
    iput-object p5, p0, Lojs;->e:Lojr;

    .line 13
    .line 14
    iput p6, p0, Lojs;->f:I

    .line 15
    .line 16
    iput-object p7, p0, Lojs;->g:Ljava/lang/Class;

    .line 17
    .line 18
    iput-boolean p8, p0, Lojs;->h:Z

    .line 19
    .line 20
    return-void
.end method

.method public static a()Lojq;
    .locals 3

    .line 1
    new-instance v0, Lojq;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-virtual {v0, v1}, Lojq;->c(I)V

    .line 8
    .line 9
    .line 10
    const/16 v2, 0xff

    .line 11
    .line 12
    invoke-virtual {v0, v2}, Lojq;->d(I)V

    .line 13
    .line 14
    .line 15
    sget-object v2, Lojr;->a:Lojr;

    .line 16
    .line 17
    iput-object v2, v0, Lojq;->b:Lojr;

    .line 18
    .line 19
    invoke-virtual {v0, v1}, Lojq;->f(Z)V

    .line 20
    .line 21
    .line 22
    return-object v0
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    instance-of v0, p1, Lojs;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Lojs;

    .line 7
    .line 8
    iget-boolean v0, p0, Lojs;->h:Z

    .line 9
    .line 10
    iget-boolean v2, p1, Lojs;->h:Z

    .line 11
    .line 12
    if-ne v0, v2, :cond_0

    .line 13
    .line 14
    iget v0, p0, Lojs;->a:I

    .line 15
    .line 16
    iget v2, p1, Lojs;->a:I

    .line 17
    .line 18
    if-ne v0, v2, :cond_0

    .line 19
    .line 20
    iget v0, p0, Lojs;->d:I

    .line 21
    .line 22
    iget v2, p1, Lojs;->d:I

    .line 23
    .line 24
    if-ne v0, v2, :cond_0

    .line 25
    .line 26
    iget v0, p0, Lojs;->f:I

    .line 27
    .line 28
    iget v2, p1, Lojs;->f:I

    .line 29
    .line 30
    if-ne v0, v2, :cond_0

    .line 31
    .line 32
    iget-object v0, p0, Lojs;->b:Lwyx;

    .line 33
    .line 34
    iget-object v2, p1, Lojs;->b:Lwyx;

    .line 35
    .line 36
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    if-eqz v0, :cond_0

    .line 41
    .line 42
    iget-object v0, p0, Lojs;->c:Lqge;

    .line 43
    .line 44
    iget-object v2, p1, Lojs;->c:Lqge;

    .line 45
    .line 46
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 47
    .line 48
    .line 49
    move-result v0

    .line 50
    if-eqz v0, :cond_0

    .line 51
    .line 52
    iget-object v0, p0, Lojs;->e:Lojr;

    .line 53
    .line 54
    iget-object v2, p1, Lojs;->e:Lojr;

    .line 55
    .line 56
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    if-eqz v0, :cond_0

    .line 61
    .line 62
    iget-object p0, p0, Lojs;->g:Ljava/lang/Class;

    .line 63
    .line 64
    iget-object p1, p1, Lojs;->g:Ljava/lang/Class;

    .line 65
    .line 66
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 67
    .line 68
    .line 69
    move-result p0

    .line 70
    if-eqz p0, :cond_0

    .line 71
    .line 72
    const/4 v1, 0x1

    .line 73
    :cond_0
    return v1
.end method

.method public final hashCode()I
    .locals 3

    .line 1
    iget-boolean v0, p0, Lojs;->h:Z

    .line 2
    .line 3
    invoke-static {v0}, La;->i(Z)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    mul-int/lit8 v0, v0, 0x1f

    .line 8
    .line 9
    iget v1, p0, Lojs;->a:I

    .line 10
    .line 11
    add-int/2addr v0, v1

    .line 12
    mul-int/lit8 v0, v0, 0x1f

    .line 13
    .line 14
    iget v1, p0, Lojs;->d:I

    .line 15
    .line 16
    add-int/2addr v0, v1

    .line 17
    mul-int/lit8 v0, v0, 0x1f

    .line 18
    .line 19
    iget-object v1, p0, Lojs;->b:Lwyx;

    .line 20
    .line 21
    iget v2, p0, Lojs;->f:I

    .line 22
    .line 23
    add-int/2addr v0, v2

    .line 24
    mul-int/lit8 v0, v0, 0x1f

    .line 25
    .line 26
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 27
    .line 28
    .line 29
    move-result v1

    .line 30
    add-int/2addr v0, v1

    .line 31
    iget-object v1, p0, Lojs;->c:Lqge;

    .line 32
    .line 33
    mul-int/lit8 v0, v0, 0x1f

    .line 34
    .line 35
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    add-int/2addr v0, v1

    .line 40
    iget-object v1, p0, Lojs;->e:Lojr;

    .line 41
    .line 42
    mul-int/lit8 v0, v0, 0x1f

    .line 43
    .line 44
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 45
    .line 46
    .line 47
    move-result v1

    .line 48
    add-int/2addr v0, v1

    .line 49
    iget-object p0, p0, Lojs;->g:Ljava/lang/Class;

    .line 50
    .line 51
    mul-int/lit8 v0, v0, 0x1f

    .line 52
    .line 53
    invoke-static {p0}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 54
    .line 55
    .line 56
    move-result p0

    .line 57
    add-int/2addr v0, p0

    .line 58
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 7

    .line 1
    iget v0, p0, Lojs;->a:I

    .line 2
    .line 3
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v1, 0x8

    .line 8
    .line 9
    new-array v1, v1, [Ljava/lang/Object;

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    aput-object v0, v1, v2

    .line 13
    .line 14
    iget-object v0, p0, Lojs;->b:Lwyx;

    .line 15
    .line 16
    iget-object v3, p0, Lojs;->c:Lqge;

    .line 17
    .line 18
    iget v4, p0, Lojs;->d:I

    .line 19
    .line 20
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 21
    .line 22
    .line 23
    move-result-object v4

    .line 24
    const/4 v5, 0x3

    .line 25
    aput-object v4, v1, v5

    .line 26
    .line 27
    iget-object v4, p0, Lojs;->e:Lojr;

    .line 28
    .line 29
    iget v5, p0, Lojs;->f:I

    .line 30
    .line 31
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 32
    .line 33
    .line 34
    move-result-object v5

    .line 35
    const/4 v6, 0x5

    .line 36
    aput-object v5, v1, v6

    .line 37
    .line 38
    iget-object v5, p0, Lojs;->g:Ljava/lang/Class;

    .line 39
    .line 40
    iget-boolean p0, p0, Lojs;->h:Z

    .line 41
    .line 42
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    const/4 v6, 0x1

    .line 47
    aput-object v0, v1, v6

    .line 48
    .line 49
    const/4 v0, 0x2

    .line 50
    aput-object v3, v1, v0

    .line 51
    .line 52
    const/4 v0, 0x4

    .line 53
    aput-object v4, v1, v0

    .line 54
    .line 55
    const/4 v0, 0x6

    .line 56
    aput-object v5, v1, v0

    .line 57
    .line 58
    const/4 v0, 0x7

    .line 59
    aput-object p0, v1, v0

    .line 60
    .line 61
    const-string p0, "label;keyboardTypes;defaultKeyboardType;icon;status;imageAlpha;moduleInterface;supportsInternalEditors"

    .line 62
    .line 63
    const-string v0, ";"

    .line 64
    .line 65
    invoke-virtual {p0, v0}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    new-instance v0, Ljava/lang/StringBuilder;

    .line 70
    .line 71
    const-string v3, "ojs["

    .line 72
    .line 73
    invoke-direct {v0, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    :goto_0
    array-length v3, p0

    .line 77
    if-ge v2, v3, :cond_1

    .line 78
    .line 79
    aget-object v4, p0, v2

    .line 80
    .line 81
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 82
    .line 83
    .line 84
    const/16 v4, 0x3d

    .line 85
    .line 86
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 87
    .line 88
    .line 89
    aget-object v4, v1, v2

    .line 90
    .line 91
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 92
    .line 93
    .line 94
    add-int/lit8 v3, v3, -0x1

    .line 95
    .line 96
    if-eq v2, v3, :cond_0

    .line 97
    .line 98
    const-string v3, ", "

    .line 99
    .line 100
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 101
    .line 102
    .line 103
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 104
    .line 105
    goto :goto_0

    .line 106
    :cond_1
    const/16 p0, 0x5d

    .line 107
    .line 108
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 109
    .line 110
    .line 111
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    return-object p0
.end method
