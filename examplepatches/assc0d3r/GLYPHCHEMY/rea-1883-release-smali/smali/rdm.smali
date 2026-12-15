.class public final Lrdm;
.super Ldtk;
.source "PG"


# instance fields
.field public final a:Lrdg;

.field public final b:Lwze;

.field public final c:Z

.field public final d:Ljava/lang/String;

.field public final e:Lrdl;

.field public final f:Lrcx;

.field public final g:Z

.field private final h:Z


# direct methods
.method public constructor <init>(Lrdg;Lwze;ZLjava/lang/String;Lrdl;Lrcx;Z)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ldtk;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p2}, Lwze;->f()Lxaf;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    invoke-virtual {v0}, Lxaf;->k()Lxfo;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-eqz v1, :cond_1

    .line 17
    .line 18
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    check-cast v1, Ljava/lang/String;

    .line 23
    .line 24
    const-string v2, "^__[a-z][a-z0-9]*(_[a-z0-9]+)*$"

    .line 25
    .line 26
    invoke-virtual {v1, v2}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    if-eqz v2, :cond_0

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 38
    .line 39
    const-string p2, "Invalid extra field name: "

    .line 40
    .line 41
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    throw p1

    .line 49
    :cond_1
    iput-object p1, p0, Lrdm;->a:Lrdg;

    .line 50
    .line 51
    iput-object p2, p0, Lrdm;->b:Lwze;

    .line 52
    .line 53
    iput-boolean p3, p0, Lrdm;->c:Z

    .line 54
    .line 55
    iput-object p4, p0, Lrdm;->d:Ljava/lang/String;

    .line 56
    .line 57
    iput-object p5, p0, Lrdm;->e:Lrdl;

    .line 58
    .line 59
    const/4 p1, 0x0

    .line 60
    iput-boolean p1, p0, Lrdm;->h:Z

    .line 61
    .line 62
    iput-object p6, p0, Lrdm;->f:Lrcx;

    .line 63
    .line 64
    iput-boolean p7, p0, Lrdm;->g:Z

    .line 65
    .line 66
    return-void
.end method

.method public static a(Lrdg;)Lrdk;
    .locals 2

    .line 1
    new-instance v0, Lrdk;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p0, v0, Lrdk;->a:Lrdg;

    .line 7
    .line 8
    const/4 p0, 0x0

    .line 9
    invoke-virtual {v0, p0}, Lrdk;->e(Z)V

    .line 10
    .line 11
    .line 12
    sget-object v1, Lrcx;->a:Lrcx;

    .line 13
    .line 14
    invoke-virtual {v0, v1}, Lrdk;->c(Lrcx;)V

    .line 15
    .line 16
    .line 17
    iget-byte v1, v0, Lrdk;->d:B

    .line 18
    .line 19
    or-int/lit8 v1, v1, 0x2

    .line 20
    .line 21
    int-to-byte v1, v1

    .line 22
    iput-byte v1, v0, Lrdk;->d:B

    .line 23
    .line 24
    invoke-virtual {v0, p0}, Lrdk;->d(Z)V

    .line 25
    .line 26
    .line 27
    return-object v0
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    instance-of v0, p1, Lrdm;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Lrdm;

    .line 7
    .line 8
    iget-boolean v0, p0, Lrdm;->c:Z

    .line 9
    .line 10
    iget-boolean v2, p1, Lrdm;->c:Z

    .line 11
    .line 12
    if-ne v0, v2, :cond_0

    .line 13
    .line 14
    iget-boolean v0, p1, Lrdm;->h:Z

    .line 15
    .line 16
    iget-boolean v0, p0, Lrdm;->g:Z

    .line 17
    .line 18
    iget-boolean v2, p1, Lrdm;->g:Z

    .line 19
    .line 20
    if-ne v0, v2, :cond_0

    .line 21
    .line 22
    iget-object v0, p0, Lrdm;->a:Lrdg;

    .line 23
    .line 24
    iget-object v2, p1, Lrdm;->a:Lrdg;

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
    iget-object v0, p0, Lrdm;->b:Lwze;

    .line 33
    .line 34
    iget-object v2, p1, Lrdm;->b:Lwze;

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
    iget-object v0, p0, Lrdm;->d:Ljava/lang/String;

    .line 43
    .line 44
    iget-object v2, p1, Lrdm;->d:Ljava/lang/String;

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
    iget-object v0, p0, Lrdm;->e:Lrdl;

    .line 53
    .line 54
    iget-object v2, p1, Lrdm;->e:Lrdl;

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
    iget-object p0, p0, Lrdm;->f:Lrcx;

    .line 63
    .line 64
    iget-object p1, p1, Lrdm;->f:Lrcx;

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
    .locals 6

    .line 1
    iget-boolean v0, p0, Lrdm;->g:Z

    .line 2
    .line 3
    iget-object v1, p0, Lrdm;->a:Lrdg;

    .line 4
    .line 5
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const/16 v2, 0x4cf

    .line 10
    .line 11
    const/16 v3, 0x4d5

    .line 12
    .line 13
    const/4 v4, 0x1

    .line 14
    if-eq v4, v0, :cond_0

    .line 15
    .line 16
    move v0, v3

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    move v0, v2

    .line 19
    :goto_0
    iget-boolean v5, p0, Lrdm;->c:Z

    .line 20
    .line 21
    if-eq v4, v5, :cond_1

    .line 22
    .line 23
    move v2, v3

    .line 24
    :cond_1
    mul-int/lit8 v2, v2, 0x1f

    .line 25
    .line 26
    add-int/2addr v2, v3

    .line 27
    mul-int/lit8 v2, v2, 0x1f

    .line 28
    .line 29
    add-int/2addr v2, v0

    .line 30
    mul-int/lit8 v2, v2, 0x1f

    .line 31
    .line 32
    add-int/2addr v2, v1

    .line 33
    iget-object v0, p0, Lrdm;->b:Lwze;

    .line 34
    .line 35
    mul-int/lit8 v2, v2, 0x1f

    .line 36
    .line 37
    invoke-static {v0}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    add-int/2addr v2, v0

    .line 42
    iget-object v0, p0, Lrdm;->d:Ljava/lang/String;

    .line 43
    .line 44
    mul-int/lit8 v2, v2, 0x1f

    .line 45
    .line 46
    invoke-static {v0}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 47
    .line 48
    .line 49
    move-result v0

    .line 50
    add-int/2addr v2, v0

    .line 51
    iget-object v0, p0, Lrdm;->e:Lrdl;

    .line 52
    .line 53
    mul-int/lit8 v2, v2, 0x1f

    .line 54
    .line 55
    invoke-static {v0}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 56
    .line 57
    .line 58
    move-result v0

    .line 59
    add-int/2addr v2, v0

    .line 60
    iget-object p0, p0, Lrdm;->f:Lrcx;

    .line 61
    .line 62
    mul-int/lit8 v2, v2, 0x1f

    .line 63
    .line 64
    invoke-static {p0}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 65
    .line 66
    .line 67
    move-result p0

    .line 68
    add-int/2addr v2, p0

    .line 69
    return v2
.end method

.method public final toString()Ljava/lang/String;
    .locals 7

    .line 1
    iget-object v0, p0, Lrdm;->a:Lrdg;

    .line 2
    .line 3
    iget-object v1, p0, Lrdm;->b:Lwze;

    .line 4
    .line 5
    iget-boolean v2, p0, Lrdm;->c:Z

    .line 6
    .line 7
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    const/16 v3, 0x8

    .line 12
    .line 13
    new-array v3, v3, [Ljava/lang/Object;

    .line 14
    .line 15
    const/4 v4, 0x2

    .line 16
    aput-object v2, v3, v4

    .line 17
    .line 18
    iget-object v2, p0, Lrdm;->d:Ljava/lang/String;

    .line 19
    .line 20
    iget-object v4, p0, Lrdm;->e:Lrdl;

    .line 21
    .line 22
    iget-object v5, p0, Lrdm;->f:Lrcx;

    .line 23
    .line 24
    iget-boolean p0, p0, Lrdm;->g:Z

    .line 25
    .line 26
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    const/4 v6, 0x0

    .line 31
    aput-object v0, v3, v6

    .line 32
    .line 33
    const/4 v0, 0x1

    .line 34
    aput-object v1, v3, v0

    .line 35
    .line 36
    const/4 v0, 0x3

    .line 37
    aput-object v2, v3, v0

    .line 38
    .line 39
    const/4 v0, 0x4

    .line 40
    aput-object v4, v3, v0

    .line 41
    .line 42
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 43
    .line 44
    const/4 v1, 0x5

    .line 45
    aput-object v0, v3, v1

    .line 46
    .line 47
    const/4 v0, 0x6

    .line 48
    aput-object v5, v3, v0

    .line 49
    .line 50
    const/4 v0, 0x7

    .line 51
    aput-object p0, v3, v0

    .line 52
    .line 53
    const-string p0, "tableDef;extraFields;indexQueryableFields;uniqueField;uniquePolicy;dropDataIfUpdated;dataPolicy;enableFileStorage"

    .line 54
    .line 55
    const-string v0, ";"

    .line 56
    .line 57
    invoke-virtual {p0, v0}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    new-instance v0, Ljava/lang/StringBuilder;

    .line 62
    .line 63
    const-string v1, "rdm["

    .line 64
    .line 65
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    :goto_0
    array-length v1, p0

    .line 69
    if-ge v6, v1, :cond_1

    .line 70
    .line 71
    aget-object v2, p0, v6

    .line 72
    .line 73
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 74
    .line 75
    .line 76
    const/16 v2, 0x3d

    .line 77
    .line 78
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 79
    .line 80
    .line 81
    aget-object v2, v3, v6

    .line 82
    .line 83
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 84
    .line 85
    .line 86
    add-int/lit8 v1, v1, -0x1

    .line 87
    .line 88
    if-eq v6, v1, :cond_0

    .line 89
    .line 90
    const-string v1, ", "

    .line 91
    .line 92
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 93
    .line 94
    .line 95
    :cond_0
    add-int/lit8 v6, v6, 0x1

    .line 96
    .line 97
    goto :goto_0

    .line 98
    :cond_1
    const/16 p0, 0x5d

    .line 99
    .line 100
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 101
    .line 102
    .line 103
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 104
    .line 105
    .line 106
    move-result-object p0

    .line 107
    return-object p0
.end method
