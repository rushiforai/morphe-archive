.class public final Lktt;
.super Ldtk;
.source "PG"


# instance fields
.field public final a:Ljava/io/InputStream;

.field public final b:Lskw;

.field public final c:Ljava/util/Collection;

.field public final d:Ljava/lang/String;

.field public final e:Ljava/lang/String;

.field public final f:Lpgo;

.field public final g:Z

.field public final h:Z

.field public final i:Z

.field public final j:Z

.field public final k:Lkts;

.field public final l:Z

.field public final m:Z

.field public final n:Z

.field public final o:Lwyx;


# direct methods
.method public constructor <init>(Lskw;Ljava/util/Collection;Ljava/lang/String;Ljava/lang/String;Lpgo;ZZZZLkts;ZZZLwyx;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ldtk;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lktt;->a:Ljava/io/InputStream;

    .line 6
    .line 7
    iput-object p1, p0, Lktt;->b:Lskw;

    .line 8
    .line 9
    iput-object p2, p0, Lktt;->c:Ljava/util/Collection;

    .line 10
    .line 11
    iput-object p3, p0, Lktt;->d:Ljava/lang/String;

    .line 12
    .line 13
    iput-object p4, p0, Lktt;->e:Ljava/lang/String;

    .line 14
    .line 15
    iput-object p5, p0, Lktt;->f:Lpgo;

    .line 16
    .line 17
    iput-boolean p6, p0, Lktt;->g:Z

    .line 18
    .line 19
    iput-boolean p7, p0, Lktt;->h:Z

    .line 20
    .line 21
    iput-boolean p8, p0, Lktt;->i:Z

    .line 22
    .line 23
    iput-boolean p9, p0, Lktt;->j:Z

    .line 24
    .line 25
    iput-object p10, p0, Lktt;->k:Lkts;

    .line 26
    .line 27
    iput-boolean p11, p0, Lktt;->l:Z

    .line 28
    .line 29
    iput-boolean p12, p0, Lktt;->m:Z

    .line 30
    .line 31
    iput-boolean p13, p0, Lktt;->n:Z

    .line 32
    .line 33
    iput-object p14, p0, Lktt;->o:Lwyx;

    .line 34
    .line 35
    return-void
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    instance-of v0, p1, Lktt;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Lktt;

    .line 7
    .line 8
    iget-boolean v0, p0, Lktt;->g:Z

    .line 9
    .line 10
    iget-boolean v2, p1, Lktt;->g:Z

    .line 11
    .line 12
    if-ne v0, v2, :cond_0

    .line 13
    .line 14
    iget-boolean v0, p0, Lktt;->h:Z

    .line 15
    .line 16
    iget-boolean v2, p1, Lktt;->h:Z

    .line 17
    .line 18
    if-ne v0, v2, :cond_0

    .line 19
    .line 20
    iget-boolean v0, p0, Lktt;->i:Z

    .line 21
    .line 22
    iget-boolean v2, p1, Lktt;->i:Z

    .line 23
    .line 24
    if-ne v0, v2, :cond_0

    .line 25
    .line 26
    iget-boolean v0, p0, Lktt;->j:Z

    .line 27
    .line 28
    iget-boolean v2, p1, Lktt;->j:Z

    .line 29
    .line 30
    if-ne v0, v2, :cond_0

    .line 31
    .line 32
    iget-boolean v0, p0, Lktt;->l:Z

    .line 33
    .line 34
    iget-boolean v2, p1, Lktt;->l:Z

    .line 35
    .line 36
    if-ne v0, v2, :cond_0

    .line 37
    .line 38
    iget-boolean v0, p0, Lktt;->m:Z

    .line 39
    .line 40
    iget-boolean v2, p1, Lktt;->m:Z

    .line 41
    .line 42
    if-ne v0, v2, :cond_0

    .line 43
    .line 44
    iget-boolean v0, p0, Lktt;->n:Z

    .line 45
    .line 46
    iget-boolean v2, p1, Lktt;->n:Z

    .line 47
    .line 48
    if-ne v0, v2, :cond_0

    .line 49
    .line 50
    iget-object v0, p1, Lktt;->a:Ljava/io/InputStream;

    .line 51
    .line 52
    const/4 v0, 0x0

    .line 53
    invoke-static {v0, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 54
    .line 55
    .line 56
    move-result v0

    .line 57
    if-eqz v0, :cond_0

    .line 58
    .line 59
    iget-object v0, p0, Lktt;->b:Lskw;

    .line 60
    .line 61
    iget-object v2, p1, Lktt;->b:Lskw;

    .line 62
    .line 63
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 64
    .line 65
    .line 66
    move-result v0

    .line 67
    if-eqz v0, :cond_0

    .line 68
    .line 69
    iget-object v0, p0, Lktt;->c:Ljava/util/Collection;

    .line 70
    .line 71
    iget-object v2, p1, Lktt;->c:Ljava/util/Collection;

    .line 72
    .line 73
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 74
    .line 75
    .line 76
    move-result v0

    .line 77
    if-eqz v0, :cond_0

    .line 78
    .line 79
    iget-object v0, p0, Lktt;->d:Ljava/lang/String;

    .line 80
    .line 81
    iget-object v2, p1, Lktt;->d:Ljava/lang/String;

    .line 82
    .line 83
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 84
    .line 85
    .line 86
    move-result v0

    .line 87
    if-eqz v0, :cond_0

    .line 88
    .line 89
    iget-object v0, p0, Lktt;->e:Ljava/lang/String;

    .line 90
    .line 91
    iget-object v2, p1, Lktt;->e:Ljava/lang/String;

    .line 92
    .line 93
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 94
    .line 95
    .line 96
    move-result v0

    .line 97
    if-eqz v0, :cond_0

    .line 98
    .line 99
    iget-object v0, p0, Lktt;->f:Lpgo;

    .line 100
    .line 101
    iget-object v2, p1, Lktt;->f:Lpgo;

    .line 102
    .line 103
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 104
    .line 105
    .line 106
    move-result v0

    .line 107
    if-eqz v0, :cond_0

    .line 108
    .line 109
    iget-object v0, p0, Lktt;->k:Lkts;

    .line 110
    .line 111
    iget-object v2, p1, Lktt;->k:Lkts;

    .line 112
    .line 113
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 114
    .line 115
    .line 116
    move-result v0

    .line 117
    if-eqz v0, :cond_0

    .line 118
    .line 119
    iget-object p0, p0, Lktt;->o:Lwyx;

    .line 120
    .line 121
    iget-object p1, p1, Lktt;->o:Lwyx;

    .line 122
    .line 123
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 124
    .line 125
    .line 126
    move-result p0

    .line 127
    if-eqz p0, :cond_0

    .line 128
    .line 129
    const/4 v1, 0x1

    .line 130
    :cond_0
    return v1
.end method

.method public final hashCode()I
    .locals 7

    .line 1
    iget-boolean v0, p0, Lktt;->g:Z

    .line 2
    .line 3
    invoke-static {v0}, La;->i(Z)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-boolean v1, p0, Lktt;->n:Z

    .line 8
    .line 9
    iget-boolean v2, p0, Lktt;->m:Z

    .line 10
    .line 11
    iget-boolean v3, p0, Lktt;->l:Z

    .line 12
    .line 13
    iget-boolean v4, p0, Lktt;->j:Z

    .line 14
    .line 15
    iget-boolean v5, p0, Lktt;->i:Z

    .line 16
    .line 17
    iget-boolean v6, p0, Lktt;->h:Z

    .line 18
    .line 19
    mul-int/lit8 v0, v0, 0x1f

    .line 20
    .line 21
    invoke-static {v6}, La;->i(Z)I

    .line 22
    .line 23
    .line 24
    move-result v6

    .line 25
    add-int/2addr v0, v6

    .line 26
    mul-int/lit8 v0, v0, 0x1f

    .line 27
    .line 28
    invoke-static {v5}, La;->i(Z)I

    .line 29
    .line 30
    .line 31
    move-result v5

    .line 32
    add-int/2addr v0, v5

    .line 33
    mul-int/lit8 v0, v0, 0x1f

    .line 34
    .line 35
    invoke-static {v4}, La;->i(Z)I

    .line 36
    .line 37
    .line 38
    move-result v4

    .line 39
    add-int/2addr v0, v4

    .line 40
    mul-int/lit8 v0, v0, 0x1f

    .line 41
    .line 42
    invoke-static {v3}, La;->i(Z)I

    .line 43
    .line 44
    .line 45
    move-result v3

    .line 46
    add-int/2addr v0, v3

    .line 47
    mul-int/lit8 v0, v0, 0x1f

    .line 48
    .line 49
    invoke-static {v2}, La;->i(Z)I

    .line 50
    .line 51
    .line 52
    move-result v2

    .line 53
    add-int/2addr v0, v2

    .line 54
    mul-int/lit8 v0, v0, 0x1f

    .line 55
    .line 56
    invoke-static {v1}, La;->i(Z)I

    .line 57
    .line 58
    .line 59
    move-result v1

    .line 60
    add-int/2addr v0, v1

    .line 61
    mul-int/lit8 v0, v0, 0x1f

    .line 62
    .line 63
    const/4 v1, 0x0

    .line 64
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 65
    .line 66
    .line 67
    move-result v1

    .line 68
    add-int/2addr v0, v1

    .line 69
    iget-object v1, p0, Lktt;->b:Lskw;

    .line 70
    .line 71
    mul-int/lit8 v0, v0, 0x1f

    .line 72
    .line 73
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 74
    .line 75
    .line 76
    move-result v1

    .line 77
    add-int/2addr v0, v1

    .line 78
    iget-object v1, p0, Lktt;->c:Ljava/util/Collection;

    .line 79
    .line 80
    mul-int/lit8 v0, v0, 0x1f

    .line 81
    .line 82
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 83
    .line 84
    .line 85
    move-result v1

    .line 86
    add-int/2addr v0, v1

    .line 87
    iget-object v1, p0, Lktt;->d:Ljava/lang/String;

    .line 88
    .line 89
    mul-int/lit8 v0, v0, 0x1f

    .line 90
    .line 91
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 92
    .line 93
    .line 94
    move-result v1

    .line 95
    add-int/2addr v0, v1

    .line 96
    iget-object v1, p0, Lktt;->e:Ljava/lang/String;

    .line 97
    .line 98
    mul-int/lit8 v0, v0, 0x1f

    .line 99
    .line 100
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 101
    .line 102
    .line 103
    move-result v1

    .line 104
    add-int/2addr v0, v1

    .line 105
    iget-object v1, p0, Lktt;->f:Lpgo;

    .line 106
    .line 107
    mul-int/lit8 v0, v0, 0x1f

    .line 108
    .line 109
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 110
    .line 111
    .line 112
    move-result v1

    .line 113
    add-int/2addr v0, v1

    .line 114
    iget-object v1, p0, Lktt;->k:Lkts;

    .line 115
    .line 116
    mul-int/lit8 v0, v0, 0x1f

    .line 117
    .line 118
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 119
    .line 120
    .line 121
    move-result v1

    .line 122
    add-int/2addr v0, v1

    .line 123
    iget-object p0, p0, Lktt;->o:Lwyx;

    .line 124
    .line 125
    mul-int/lit8 v0, v0, 0x1f

    .line 126
    .line 127
    invoke-static {p0}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 128
    .line 129
    .line 130
    move-result p0

    .line 131
    add-int/2addr v0, p0

    .line 132
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 9

    .line 1
    iget-object v0, p0, Lktt;->b:Lskw;

    .line 2
    .line 3
    iget-object v1, p0, Lktt;->c:Ljava/util/Collection;

    .line 4
    .line 5
    iget-object v2, p0, Lktt;->d:Ljava/lang/String;

    .line 6
    .line 7
    iget-object v3, p0, Lktt;->e:Ljava/lang/String;

    .line 8
    .line 9
    iget-object v4, p0, Lktt;->f:Lpgo;

    .line 10
    .line 11
    iget-boolean v5, p0, Lktt;->g:Z

    .line 12
    .line 13
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 14
    .line 15
    .line 16
    move-result-object v5

    .line 17
    const/16 v6, 0xf

    .line 18
    .line 19
    new-array v6, v6, [Ljava/lang/Object;

    .line 20
    .line 21
    const/4 v7, 0x6

    .line 22
    aput-object v5, v6, v7

    .line 23
    .line 24
    iget-boolean v5, p0, Lktt;->h:Z

    .line 25
    .line 26
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 27
    .line 28
    .line 29
    move-result-object v5

    .line 30
    const/4 v7, 0x7

    .line 31
    aput-object v5, v6, v7

    .line 32
    .line 33
    iget-boolean v5, p0, Lktt;->i:Z

    .line 34
    .line 35
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 36
    .line 37
    .line 38
    move-result-object v5

    .line 39
    const/16 v7, 0x8

    .line 40
    .line 41
    aput-object v5, v6, v7

    .line 42
    .line 43
    iget-boolean v5, p0, Lktt;->j:Z

    .line 44
    .line 45
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 46
    .line 47
    .line 48
    move-result-object v5

    .line 49
    const/16 v7, 0x9

    .line 50
    .line 51
    aput-object v5, v6, v7

    .line 52
    .line 53
    iget-object v5, p0, Lktt;->k:Lkts;

    .line 54
    .line 55
    iget-boolean v7, p0, Lktt;->l:Z

    .line 56
    .line 57
    invoke-static {v7}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 58
    .line 59
    .line 60
    move-result-object v7

    .line 61
    const/16 v8, 0xb

    .line 62
    .line 63
    aput-object v7, v6, v8

    .line 64
    .line 65
    iget-boolean v7, p0, Lktt;->m:Z

    .line 66
    .line 67
    invoke-static {v7}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 68
    .line 69
    .line 70
    move-result-object v7

    .line 71
    const/16 v8, 0xc

    .line 72
    .line 73
    aput-object v7, v6, v8

    .line 74
    .line 75
    iget-boolean v7, p0, Lktt;->n:Z

    .line 76
    .line 77
    invoke-static {v7}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 78
    .line 79
    .line 80
    move-result-object v7

    .line 81
    const/16 v8, 0xd

    .line 82
    .line 83
    aput-object v7, v6, v8

    .line 84
    .line 85
    iget-object p0, p0, Lktt;->o:Lwyx;

    .line 86
    .line 87
    const/4 v7, 0x0

    .line 88
    const/4 v8, 0x0

    .line 89
    aput-object v8, v6, v7

    .line 90
    .line 91
    const/4 v8, 0x1

    .line 92
    aput-object v0, v6, v8

    .line 93
    .line 94
    const/4 v0, 0x2

    .line 95
    aput-object v1, v6, v0

    .line 96
    .line 97
    const/4 v0, 0x3

    .line 98
    aput-object v2, v6, v0

    .line 99
    .line 100
    const/4 v0, 0x4

    .line 101
    aput-object v3, v6, v0

    .line 102
    .line 103
    const/4 v0, 0x5

    .line 104
    aput-object v4, v6, v0

    .line 105
    .line 106
    const/16 v0, 0xa

    .line 107
    .line 108
    aput-object v5, v6, v0

    .line 109
    .line 110
    const/16 v0, 0xe

    .line 111
    .line 112
    aput-object p0, v6, v0

    .line 113
    .line 114
    const-string p0, "audioInputStream;primaryLanguageTag;secondaryLanguageTags;triggerApplicationId;triggerFieldName;surroundingText;isCursorAware;blockOffensiveWords;autoStarted;fallbackAvailable;fallbackReason;connectOnly;supervisionEnabled;jetsonVoiceInput;userPreferences"

    .line 115
    .line 116
    const-string v0, ";"

    .line 117
    .line 118
    invoke-virtual {p0, v0}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 119
    .line 120
    .line 121
    move-result-object p0

    .line 122
    new-instance v0, Ljava/lang/StringBuilder;

    .line 123
    .line 124
    const-string v1, "ktt["

    .line 125
    .line 126
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    :goto_0
    array-length v1, p0

    .line 130
    if-ge v7, v1, :cond_1

    .line 131
    .line 132
    aget-object v2, p0, v7

    .line 133
    .line 134
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 135
    .line 136
    .line 137
    const/16 v2, 0x3d

    .line 138
    .line 139
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 140
    .line 141
    .line 142
    aget-object v2, v6, v7

    .line 143
    .line 144
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 145
    .line 146
    .line 147
    add-int/lit8 v1, v1, -0x1

    .line 148
    .line 149
    if-eq v7, v1, :cond_0

    .line 150
    .line 151
    const-string v1, ", "

    .line 152
    .line 153
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 154
    .line 155
    .line 156
    :cond_0
    add-int/lit8 v7, v7, 0x1

    .line 157
    .line 158
    goto :goto_0

    .line 159
    :cond_1
    const/16 p0, 0x5d

    .line 160
    .line 161
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 162
    .line 163
    .line 164
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 165
    .line 166
    .line 167
    move-result-object p0

    .line 168
    return-object p0
.end method
