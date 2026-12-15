.class public final Liay;
.super Ldtk;
.source "PG"


# instance fields
.field public final a:Ljava/lang/String;

.field public final b:Ljava/lang/CharSequence;

.field public final c:Ljava/lang/CharSequence;

.field public final d:Z

.field public final e:Z

.field public final f:Z

.field public final g:Lxtv;

.field public final h:Z

.field public final i:Lxru;

.field public final j:Louk;

.field public final k:Ljava/lang/Integer;


# direct methods
.method public constructor <init>(Ljava/lang/String;Ljava/lang/CharSequence;Ljava/lang/CharSequence;ZZZLxtv;ZLxru;Louk;Ljava/lang/Integer;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ldtk;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Liay;->a:Ljava/lang/String;

    .line 5
    .line 6
    iput-object p2, p0, Liay;->b:Ljava/lang/CharSequence;

    .line 7
    .line 8
    iput-object p3, p0, Liay;->c:Ljava/lang/CharSequence;

    .line 9
    .line 10
    iput-boolean p4, p0, Liay;->d:Z

    .line 11
    .line 12
    iput-boolean p5, p0, Liay;->e:Z

    .line 13
    .line 14
    iput-boolean p6, p0, Liay;->f:Z

    .line 15
    .line 16
    iput-object p7, p0, Liay;->g:Lxtv;

    .line 17
    .line 18
    iput-boolean p8, p0, Liay;->h:Z

    .line 19
    .line 20
    iput-object p9, p0, Liay;->i:Lxru;

    .line 21
    .line 22
    iput-object p10, p0, Liay;->j:Louk;

    .line 23
    .line 24
    iput-object p11, p0, Liay;->k:Ljava/lang/Integer;

    .line 25
    .line 26
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/String;
    .locals 5

    .line 1
    sget-object v0, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 2
    .line 3
    iget-object v1, p0, Liay;->a:Ljava/lang/String;

    .line 4
    .line 5
    iget-boolean v2, p0, Liay;->d:Z

    .line 6
    .line 7
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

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
    const/4 v4, 0x1

    .line 16
    aput-object v2, v3, v4

    .line 17
    .line 18
    iget-boolean v2, p0, Liay;->e:Z

    .line 19
    .line 20
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    const/4 v4, 0x2

    .line 25
    aput-object v2, v3, v4

    .line 26
    .line 27
    iget-boolean v2, p0, Liay;->f:Z

    .line 28
    .line 29
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    const/4 v4, 0x3

    .line 34
    aput-object v2, v3, v4

    .line 35
    .line 36
    iget-object v2, p0, Liay;->g:Lxtv;

    .line 37
    .line 38
    iget v2, v2, Lxtv;->Q:I

    .line 39
    .line 40
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    const/4 v4, 0x4

    .line 45
    aput-object v2, v3, v4

    .line 46
    .line 47
    iget-boolean v2, p0, Liay;->h:Z

    .line 48
    .line 49
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    const/4 v4, 0x5

    .line 54
    aput-object v2, v3, v4

    .line 55
    .line 56
    iget-object v2, p0, Liay;->i:Lxru;

    .line 57
    .line 58
    iget v2, v2, Lxru;->c:I

    .line 59
    .line 60
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 61
    .line 62
    .line 63
    move-result-object v2

    .line 64
    const/4 v4, 0x6

    .line 65
    aput-object v2, v3, v4

    .line 66
    .line 67
    iget-object v2, p0, Liay;->j:Louk;

    .line 68
    .line 69
    invoke-virtual {v2}, Louk;->a()I

    .line 70
    .line 71
    .line 72
    move-result v2

    .line 73
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 74
    .line 75
    .line 76
    move-result-object v2

    .line 77
    const/4 v4, 0x7

    .line 78
    aput-object v2, v3, v4

    .line 79
    .line 80
    iget-object p0, p0, Liay;->k:Ljava/lang/Integer;

    .line 81
    .line 82
    const/4 v2, 0x0

    .line 83
    aput-object v1, v3, v2

    .line 84
    .line 85
    const/16 v1, 0x8

    .line 86
    .line 87
    aput-object p0, v3, v1

    .line 88
    .line 89
    const-string p0, "[sessionId=%s, isSuccess=%b, isOriginalText=%b, isRegeneration=%b, respondType=%s, isPersonalized=%b, cujType=%d, instructionClass=%d, suggestedInstructionIndex=%d]"

    .line 90
    .line 91
    invoke-static {v0, p0, v3}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    return-object p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    instance-of v0, p1, Liay;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Liay;

    .line 7
    .line 8
    iget-boolean v0, p0, Liay;->d:Z

    .line 9
    .line 10
    iget-boolean v2, p1, Liay;->d:Z

    .line 11
    .line 12
    if-ne v0, v2, :cond_0

    .line 13
    .line 14
    iget-boolean v0, p0, Liay;->e:Z

    .line 15
    .line 16
    iget-boolean v2, p1, Liay;->e:Z

    .line 17
    .line 18
    if-ne v0, v2, :cond_0

    .line 19
    .line 20
    iget-boolean v0, p0, Liay;->f:Z

    .line 21
    .line 22
    iget-boolean v2, p1, Liay;->f:Z

    .line 23
    .line 24
    if-ne v0, v2, :cond_0

    .line 25
    .line 26
    iget-boolean v0, p0, Liay;->h:Z

    .line 27
    .line 28
    iget-boolean v2, p1, Liay;->h:Z

    .line 29
    .line 30
    if-ne v0, v2, :cond_0

    .line 31
    .line 32
    iget-object v0, p0, Liay;->a:Ljava/lang/String;

    .line 33
    .line 34
    iget-object v2, p1, Liay;->a:Ljava/lang/String;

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
    iget-object v0, p0, Liay;->b:Ljava/lang/CharSequence;

    .line 43
    .line 44
    iget-object v2, p1, Liay;->b:Ljava/lang/CharSequence;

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
    iget-object v0, p0, Liay;->c:Ljava/lang/CharSequence;

    .line 53
    .line 54
    iget-object v2, p1, Liay;->c:Ljava/lang/CharSequence;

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
    iget-object v0, p0, Liay;->g:Lxtv;

    .line 63
    .line 64
    iget-object v2, p1, Liay;->g:Lxtv;

    .line 65
    .line 66
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 67
    .line 68
    .line 69
    move-result v0

    .line 70
    if-eqz v0, :cond_0

    .line 71
    .line 72
    iget-object v0, p0, Liay;->i:Lxru;

    .line 73
    .line 74
    iget-object v2, p1, Liay;->i:Lxru;

    .line 75
    .line 76
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 77
    .line 78
    .line 79
    move-result v0

    .line 80
    if-eqz v0, :cond_0

    .line 81
    .line 82
    iget-object v0, p0, Liay;->j:Louk;

    .line 83
    .line 84
    iget-object v2, p1, Liay;->j:Louk;

    .line 85
    .line 86
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 87
    .line 88
    .line 89
    move-result v0

    .line 90
    if-eqz v0, :cond_0

    .line 91
    .line 92
    iget-object p0, p0, Liay;->k:Ljava/lang/Integer;

    .line 93
    .line 94
    iget-object p1, p1, Liay;->k:Ljava/lang/Integer;

    .line 95
    .line 96
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 97
    .line 98
    .line 99
    move-result p0

    .line 100
    if-eqz p0, :cond_0

    .line 101
    .line 102
    const/4 v1, 0x1

    .line 103
    :cond_0
    return v1
.end method

.method public final hashCode()I
    .locals 5

    .line 1
    iget-boolean v0, p0, Liay;->d:Z

    .line 2
    .line 3
    invoke-static {v0}, La;->i(Z)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-object v1, p0, Liay;->a:Ljava/lang/String;

    .line 8
    .line 9
    iget-boolean v2, p0, Liay;->h:Z

    .line 10
    .line 11
    iget-boolean v3, p0, Liay;->f:Z

    .line 12
    .line 13
    iget-boolean v4, p0, Liay;->e:Z

    .line 14
    .line 15
    mul-int/lit8 v0, v0, 0x1f

    .line 16
    .line 17
    invoke-static {v4}, La;->i(Z)I

    .line 18
    .line 19
    .line 20
    move-result v4

    .line 21
    add-int/2addr v0, v4

    .line 22
    mul-int/lit8 v0, v0, 0x1f

    .line 23
    .line 24
    invoke-static {v3}, La;->i(Z)I

    .line 25
    .line 26
    .line 27
    move-result v3

    .line 28
    add-int/2addr v0, v3

    .line 29
    mul-int/lit8 v0, v0, 0x1f

    .line 30
    .line 31
    invoke-static {v2}, La;->i(Z)I

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    add-int/2addr v0, v2

    .line 36
    mul-int/lit8 v0, v0, 0x1f

    .line 37
    .line 38
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 39
    .line 40
    .line 41
    move-result v1

    .line 42
    add-int/2addr v0, v1

    .line 43
    iget-object v1, p0, Liay;->b:Ljava/lang/CharSequence;

    .line 44
    .line 45
    mul-int/lit8 v0, v0, 0x1f

    .line 46
    .line 47
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 48
    .line 49
    .line 50
    move-result v1

    .line 51
    add-int/2addr v0, v1

    .line 52
    iget-object v1, p0, Liay;->c:Ljava/lang/CharSequence;

    .line 53
    .line 54
    mul-int/lit8 v0, v0, 0x1f

    .line 55
    .line 56
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 57
    .line 58
    .line 59
    move-result v1

    .line 60
    add-int/2addr v0, v1

    .line 61
    iget-object v1, p0, Liay;->g:Lxtv;

    .line 62
    .line 63
    mul-int/lit8 v0, v0, 0x1f

    .line 64
    .line 65
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 66
    .line 67
    .line 68
    move-result v1

    .line 69
    add-int/2addr v0, v1

    .line 70
    iget-object v1, p0, Liay;->i:Lxru;

    .line 71
    .line 72
    mul-int/lit8 v0, v0, 0x1f

    .line 73
    .line 74
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 75
    .line 76
    .line 77
    move-result v1

    .line 78
    add-int/2addr v0, v1

    .line 79
    iget-object v1, p0, Liay;->j:Louk;

    .line 80
    .line 81
    mul-int/lit8 v0, v0, 0x1f

    .line 82
    .line 83
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 84
    .line 85
    .line 86
    move-result v1

    .line 87
    add-int/2addr v0, v1

    .line 88
    iget-object p0, p0, Liay;->k:Ljava/lang/Integer;

    .line 89
    .line 90
    mul-int/lit8 v0, v0, 0x1f

    .line 91
    .line 92
    invoke-static {p0}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 93
    .line 94
    .line 95
    move-result p0

    .line 96
    add-int/2addr v0, p0

    .line 97
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 8

    .line 1
    iget-object v0, p0, Liay;->a:Ljava/lang/String;

    .line 2
    .line 3
    iget-object v1, p0, Liay;->b:Ljava/lang/CharSequence;

    .line 4
    .line 5
    iget-object v2, p0, Liay;->c:Ljava/lang/CharSequence;

    .line 6
    .line 7
    iget-boolean v3, p0, Liay;->d:Z

    .line 8
    .line 9
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 10
    .line 11
    .line 12
    move-result-object v3

    .line 13
    const/16 v4, 0xb

    .line 14
    .line 15
    new-array v4, v4, [Ljava/lang/Object;

    .line 16
    .line 17
    const/4 v5, 0x3

    .line 18
    aput-object v3, v4, v5

    .line 19
    .line 20
    iget-boolean v3, p0, Liay;->e:Z

    .line 21
    .line 22
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    const/4 v5, 0x4

    .line 27
    aput-object v3, v4, v5

    .line 28
    .line 29
    iget-boolean v3, p0, Liay;->f:Z

    .line 30
    .line 31
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 32
    .line 33
    .line 34
    move-result-object v3

    .line 35
    const/4 v5, 0x5

    .line 36
    aput-object v3, v4, v5

    .line 37
    .line 38
    iget-object v3, p0, Liay;->g:Lxtv;

    .line 39
    .line 40
    iget-boolean v5, p0, Liay;->h:Z

    .line 41
    .line 42
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 43
    .line 44
    .line 45
    move-result-object v5

    .line 46
    const/4 v6, 0x7

    .line 47
    aput-object v5, v4, v6

    .line 48
    .line 49
    iget-object v5, p0, Liay;->i:Lxru;

    .line 50
    .line 51
    iget-object v6, p0, Liay;->j:Louk;

    .line 52
    .line 53
    iget-object p0, p0, Liay;->k:Ljava/lang/Integer;

    .line 54
    .line 55
    const/4 v7, 0x0

    .line 56
    aput-object v0, v4, v7

    .line 57
    .line 58
    const/4 v0, 0x1

    .line 59
    aput-object v1, v4, v0

    .line 60
    .line 61
    const/4 v0, 0x2

    .line 62
    aput-object v2, v4, v0

    .line 63
    .line 64
    const/4 v0, 0x6

    .line 65
    aput-object v3, v4, v0

    .line 66
    .line 67
    const/16 v0, 0x8

    .line 68
    .line 69
    aput-object v5, v4, v0

    .line 70
    .line 71
    const/16 v0, 0x9

    .line 72
    .line 73
    aput-object v6, v4, v0

    .line 74
    .line 75
    const/16 v0, 0xa

    .line 76
    .line 77
    aput-object p0, v4, v0

    .line 78
    .line 79
    const-string p0, "sessionId;content;userCommand;isSuccess;isOriginalText;isRegeneration;respondType;isPersonalized;cujType;instructionClass;suggestedInstructionIndex"

    .line 80
    .line 81
    const-string v0, ";"

    .line 82
    .line 83
    invoke-virtual {p0, v0}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    new-instance v0, Ljava/lang/StringBuilder;

    .line 88
    .line 89
    const-string v1, "iay["

    .line 90
    .line 91
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    :goto_0
    array-length v1, p0

    .line 95
    if-ge v7, v1, :cond_1

    .line 96
    .line 97
    aget-object v2, p0, v7

    .line 98
    .line 99
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 100
    .line 101
    .line 102
    const/16 v2, 0x3d

    .line 103
    .line 104
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 105
    .line 106
    .line 107
    aget-object v2, v4, v7

    .line 108
    .line 109
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 110
    .line 111
    .line 112
    add-int/lit8 v1, v1, -0x1

    .line 113
    .line 114
    if-eq v7, v1, :cond_0

    .line 115
    .line 116
    const-string v1, ", "

    .line 117
    .line 118
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 119
    .line 120
    .line 121
    :cond_0
    add-int/lit8 v7, v7, 0x1

    .line 122
    .line 123
    goto :goto_0

    .line 124
    :cond_1
    const/16 p0, 0x5d

    .line 125
    .line 126
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 127
    .line 128
    .line 129
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    return-object p0
.end method
