.class public final Ltke;
.super Ldtk;
.source "PG"


# instance fields
.field public final a:Ljava/lang/String;

.field public final b:Ljava/lang/String;

.field public final c:I

.field public final d:Z

.field public final e:Z

.field public final f:Z

.field public final g:Z

.field private final h:Z

.field private final i:Z


# direct methods
.method public constructor <init>(Ljava/lang/String;Ljava/lang/String;IZZZZ)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ldtk;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltke;->a:Ljava/lang/String;

    .line 5
    .line 6
    iput-object p2, p0, Ltke;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput p3, p0, Ltke;->c:I

    .line 9
    .line 10
    const/4 p1, 0x0

    .line 11
    iput-boolean p1, p0, Ltke;->h:Z

    .line 12
    .line 13
    iput-boolean p4, p0, Ltke;->d:Z

    .line 14
    .line 15
    iput-boolean p1, p0, Ltke;->i:Z

    .line 16
    .line 17
    iput-boolean p5, p0, Ltke;->e:Z

    .line 18
    .line 19
    iput-boolean p6, p0, Ltke;->f:Z

    .line 20
    .line 21
    iput-boolean p7, p0, Ltke;->g:Z

    .line 22
    .line 23
    return-void
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    instance-of v0, p1, Ltke;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Ltke;

    .line 7
    .line 8
    iget-boolean v0, p1, Ltke;->h:Z

    .line 9
    .line 10
    iget-boolean v0, p0, Ltke;->d:Z

    .line 11
    .line 12
    iget-boolean v2, p1, Ltke;->d:Z

    .line 13
    .line 14
    if-ne v0, v2, :cond_0

    .line 15
    .line 16
    iget-boolean v0, p1, Ltke;->i:Z

    .line 17
    .line 18
    iget-boolean v0, p0, Ltke;->e:Z

    .line 19
    .line 20
    iget-boolean v2, p1, Ltke;->e:Z

    .line 21
    .line 22
    if-ne v0, v2, :cond_0

    .line 23
    .line 24
    iget-boolean v0, p0, Ltke;->f:Z

    .line 25
    .line 26
    iget-boolean v2, p1, Ltke;->f:Z

    .line 27
    .line 28
    if-ne v0, v2, :cond_0

    .line 29
    .line 30
    iget-boolean v0, p0, Ltke;->g:Z

    .line 31
    .line 32
    iget-boolean v2, p1, Ltke;->g:Z

    .line 33
    .line 34
    if-ne v0, v2, :cond_0

    .line 35
    .line 36
    iget v0, p0, Ltke;->c:I

    .line 37
    .line 38
    iget v2, p1, Ltke;->c:I

    .line 39
    .line 40
    if-ne v0, v2, :cond_0

    .line 41
    .line 42
    iget-object v0, p0, Ltke;->a:Ljava/lang/String;

    .line 43
    .line 44
    iget-object v2, p1, Ltke;->a:Ljava/lang/String;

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
    iget-object p0, p0, Ltke;->b:Ljava/lang/String;

    .line 53
    .line 54
    iget-object p1, p1, Ltke;->b:Ljava/lang/String;

    .line 55
    .line 56
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    move-result p0

    .line 60
    if-eqz p0, :cond_0

    .line 61
    .line 62
    const/4 v1, 0x1

    .line 63
    :cond_0
    return v1
.end method

.method public final hashCode()I
    .locals 6

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-static {v0}, La;->i(Z)I

    .line 3
    .line 4
    .line 5
    move-result v1

    .line 6
    iget-boolean v2, p0, Ltke;->g:Z

    .line 7
    .line 8
    iget-boolean v3, p0, Ltke;->f:Z

    .line 9
    .line 10
    iget-boolean v4, p0, Ltke;->e:Z

    .line 11
    .line 12
    iget-boolean v5, p0, Ltke;->d:Z

    .line 13
    .line 14
    mul-int/lit8 v1, v1, 0x1f

    .line 15
    .line 16
    invoke-static {v5}, La;->i(Z)I

    .line 17
    .line 18
    .line 19
    move-result v5

    .line 20
    add-int/2addr v1, v5

    .line 21
    mul-int/lit8 v1, v1, 0x1f

    .line 22
    .line 23
    invoke-static {v0}, La;->i(Z)I

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    add-int/2addr v1, v0

    .line 28
    mul-int/lit8 v1, v1, 0x1f

    .line 29
    .line 30
    invoke-static {v4}, La;->i(Z)I

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    add-int/2addr v1, v0

    .line 35
    mul-int/lit8 v1, v1, 0x1f

    .line 36
    .line 37
    invoke-static {v3}, La;->i(Z)I

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    add-int/2addr v1, v0

    .line 42
    mul-int/lit8 v1, v1, 0x1f

    .line 43
    .line 44
    invoke-static {v2}, La;->i(Z)I

    .line 45
    .line 46
    .line 47
    move-result v0

    .line 48
    add-int/2addr v1, v0

    .line 49
    mul-int/lit8 v1, v1, 0x1f

    .line 50
    .line 51
    iget-object v0, p0, Ltke;->a:Ljava/lang/String;

    .line 52
    .line 53
    iget v2, p0, Ltke;->c:I

    .line 54
    .line 55
    add-int/2addr v1, v2

    .line 56
    mul-int/lit8 v1, v1, 0x1f

    .line 57
    .line 58
    invoke-static {v0}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 59
    .line 60
    .line 61
    move-result v0

    .line 62
    add-int/2addr v1, v0

    .line 63
    iget-object p0, p0, Ltke;->b:Ljava/lang/String;

    .line 64
    .line 65
    mul-int/lit8 v1, v1, 0x1f

    .line 66
    .line 67
    invoke-static {p0}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 68
    .line 69
    .line 70
    move-result p0

    .line 71
    add-int/2addr v1, p0

    .line 72
    return v1
.end method

.method public final toString()Ljava/lang/String;
    .locals 5

    .line 1
    iget-object v0, p0, Ltke;->a:Ljava/lang/String;

    .line 2
    .line 3
    iget-object v1, p0, Ltke;->b:Ljava/lang/String;

    .line 4
    .line 5
    iget v2, p0, Ltke;->c:I

    .line 6
    .line 7
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    const/16 v3, 0x9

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
    iget-boolean v2, p0, Ltke;->d:Z

    .line 19
    .line 20
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    const/4 v4, 0x4

    .line 25
    aput-object v2, v3, v4

    .line 26
    .line 27
    iget-boolean v2, p0, Ltke;->e:Z

    .line 28
    .line 29
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    const/4 v4, 0x6

    .line 34
    aput-object v2, v3, v4

    .line 35
    .line 36
    iget-boolean v2, p0, Ltke;->f:Z

    .line 37
    .line 38
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    const/4 v4, 0x7

    .line 43
    aput-object v2, v3, v4

    .line 44
    .line 45
    iget-boolean p0, p0, Ltke;->g:Z

    .line 46
    .line 47
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    const/4 v2, 0x0

    .line 52
    aput-object v0, v3, v2

    .line 53
    .line 54
    const/4 v0, 0x1

    .line 55
    aput-object v1, v3, v0

    .line 56
    .line 57
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 58
    .line 59
    const/4 v1, 0x3

    .line 60
    aput-object v0, v3, v1

    .line 61
    .line 62
    const/4 v1, 0x5

    .line 63
    aput-object v0, v3, v1

    .line 64
    .line 65
    const/16 v0, 0x8

    .line 66
    .line 67
    aput-object p0, v3, v0

    .line 68
    .line 69
    const-string p0, "locale;text;startIndex;isVoiceSpan;isSymbol;isPredictedSymbol;isEmoji;isCorrectionBias;isContactBias"

    .line 70
    .line 71
    const-string v0, ";"

    .line 72
    .line 73
    invoke-virtual {p0, v0}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    new-instance v0, Ljava/lang/StringBuilder;

    .line 78
    .line 79
    const-string v1, "tke["

    .line 80
    .line 81
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    :goto_0
    array-length v1, p0

    .line 85
    if-ge v2, v1, :cond_1

    .line 86
    .line 87
    aget-object v4, p0, v2

    .line 88
    .line 89
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 90
    .line 91
    .line 92
    const/16 v4, 0x3d

    .line 93
    .line 94
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 95
    .line 96
    .line 97
    aget-object v4, v3, v2

    .line 98
    .line 99
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 100
    .line 101
    .line 102
    add-int/lit8 v1, v1, -0x1

    .line 103
    .line 104
    if-eq v2, v1, :cond_0

    .line 105
    .line 106
    const-string v1, ", "

    .line 107
    .line 108
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 109
    .line 110
    .line 111
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 112
    .line 113
    goto :goto_0

    .line 114
    :cond_1
    const/16 p0, 0x5d

    .line 115
    .line 116
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 117
    .line 118
    .line 119
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 120
    .line 121
    .line 122
    move-result-object p0

    .line 123
    return-object p0
.end method
