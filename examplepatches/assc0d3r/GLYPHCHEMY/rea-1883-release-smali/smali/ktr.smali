.class public final Lktr;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Lskw;

.field public b:Ljava/util/Collection;

.field public c:Ljava/lang/String;

.field public d:Ljava/lang/String;

.field public e:Lpgo;

.field private f:Z

.field private g:Z

.field private h:Z

.field private i:Z

.field private j:Lkts;

.field private k:Z

.field private l:Z

.field private m:Z

.field private n:Lwyx;

.field private o:B


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 65
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lktt;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p1, Lktt;->b:Lskw;

    .line 5
    .line 6
    iput-object v0, p0, Lktr;->a:Lskw;

    .line 7
    .line 8
    iget-object v0, p1, Lktt;->c:Ljava/util/Collection;

    .line 9
    .line 10
    iput-object v0, p0, Lktr;->b:Ljava/util/Collection;

    .line 11
    .line 12
    iget-object v0, p1, Lktt;->d:Ljava/lang/String;

    .line 13
    .line 14
    iput-object v0, p0, Lktr;->c:Ljava/lang/String;

    .line 15
    .line 16
    iget-object v0, p1, Lktt;->e:Ljava/lang/String;

    .line 17
    .line 18
    iput-object v0, p0, Lktr;->d:Ljava/lang/String;

    .line 19
    .line 20
    iget-object v0, p1, Lktt;->f:Lpgo;

    .line 21
    .line 22
    iput-object v0, p0, Lktr;->e:Lpgo;

    .line 23
    .line 24
    iget-boolean v0, p1, Lktt;->g:Z

    .line 25
    .line 26
    iput-boolean v0, p0, Lktr;->f:Z

    .line 27
    .line 28
    iget-boolean v0, p1, Lktt;->h:Z

    .line 29
    .line 30
    iput-boolean v0, p0, Lktr;->g:Z

    .line 31
    .line 32
    iget-boolean v0, p1, Lktt;->i:Z

    .line 33
    .line 34
    iput-boolean v0, p0, Lktr;->h:Z

    .line 35
    .line 36
    iget-boolean v0, p1, Lktt;->j:Z

    .line 37
    .line 38
    iput-boolean v0, p0, Lktr;->i:Z

    .line 39
    .line 40
    iget-object v0, p1, Lktt;->k:Lkts;

    .line 41
    .line 42
    iput-object v0, p0, Lktr;->j:Lkts;

    .line 43
    .line 44
    iget-boolean v0, p1, Lktt;->l:Z

    .line 45
    .line 46
    iput-boolean v0, p0, Lktr;->k:Z

    .line 47
    .line 48
    iget-boolean v0, p1, Lktt;->m:Z

    .line 49
    .line 50
    iput-boolean v0, p0, Lktr;->l:Z

    .line 51
    .line 52
    iget-boolean v0, p1, Lktt;->n:Z

    .line 53
    .line 54
    iput-boolean v0, p0, Lktr;->m:Z

    .line 55
    .line 56
    iget-object p1, p1, Lktt;->o:Lwyx;

    .line 57
    .line 58
    iput-object p1, p0, Lktr;->n:Lwyx;

    .line 59
    .line 60
    const/16 p1, 0x7f

    .line 61
    .line 62
    iput-byte p1, p0, Lktr;->o:B

    .line 63
    .line 64
    return-void
.end method


# virtual methods
.method public final a()Lktt;
    .locals 15

    .line 1
    iget-byte v0, p0, Lktr;->o:B

    .line 2
    .line 3
    const/16 v1, 0x7f

    .line 4
    .line 5
    if-ne v0, v1, :cond_0

    .line 6
    .line 7
    iget-object v10, p0, Lktr;->j:Lkts;

    .line 8
    .line 9
    if-eqz v10, :cond_0

    .line 10
    .line 11
    iget-object v14, p0, Lktr;->n:Lwyx;

    .line 12
    .line 13
    if-eqz v14, :cond_0

    .line 14
    .line 15
    new-instance v0, Lktt;

    .line 16
    .line 17
    iget-object v1, p0, Lktr;->a:Lskw;

    .line 18
    .line 19
    iget-object v2, p0, Lktr;->b:Ljava/util/Collection;

    .line 20
    .line 21
    iget-object v3, p0, Lktr;->c:Ljava/lang/String;

    .line 22
    .line 23
    iget-object v4, p0, Lktr;->d:Ljava/lang/String;

    .line 24
    .line 25
    iget-object v5, p0, Lktr;->e:Lpgo;

    .line 26
    .line 27
    iget-boolean v6, p0, Lktr;->f:Z

    .line 28
    .line 29
    iget-boolean v7, p0, Lktr;->g:Z

    .line 30
    .line 31
    iget-boolean v8, p0, Lktr;->h:Z

    .line 32
    .line 33
    iget-boolean v9, p0, Lktr;->i:Z

    .line 34
    .line 35
    iget-boolean v11, p0, Lktr;->k:Z

    .line 36
    .line 37
    iget-boolean v12, p0, Lktr;->l:Z

    .line 38
    .line 39
    iget-boolean v13, p0, Lktr;->m:Z

    .line 40
    .line 41
    invoke-direct/range {v0 .. v14}, Lktt;-><init>(Lskw;Ljava/util/Collection;Ljava/lang/String;Ljava/lang/String;Lpgo;ZZZZLkts;ZZZLwyx;)V

    .line 42
    .line 43
    .line 44
    return-object v0

    .line 45
    :cond_0
    new-instance v0, Ljava/lang/StringBuilder;

    .line 46
    .line 47
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 48
    .line 49
    .line 50
    iget-byte v1, p0, Lktr;->o:B

    .line 51
    .line 52
    and-int/lit8 v1, v1, 0x1

    .line 53
    .line 54
    if-nez v1, :cond_1

    .line 55
    .line 56
    const-string v1, " isCursorAware"

    .line 57
    .line 58
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 59
    .line 60
    .line 61
    :cond_1
    iget-byte v1, p0, Lktr;->o:B

    .line 62
    .line 63
    and-int/lit8 v1, v1, 0x2

    .line 64
    .line 65
    if-nez v1, :cond_2

    .line 66
    .line 67
    const-string v1, " blockOffensiveWords"

    .line 68
    .line 69
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 70
    .line 71
    .line 72
    :cond_2
    iget-byte v1, p0, Lktr;->o:B

    .line 73
    .line 74
    and-int/lit8 v1, v1, 0x4

    .line 75
    .line 76
    if-nez v1, :cond_3

    .line 77
    .line 78
    const-string v1, " autoStarted"

    .line 79
    .line 80
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 81
    .line 82
    .line 83
    :cond_3
    iget-byte v1, p0, Lktr;->o:B

    .line 84
    .line 85
    and-int/lit8 v1, v1, 0x8

    .line 86
    .line 87
    if-nez v1, :cond_4

    .line 88
    .line 89
    const-string v1, " fallbackAvailable"

    .line 90
    .line 91
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 92
    .line 93
    .line 94
    :cond_4
    iget-object v1, p0, Lktr;->j:Lkts;

    .line 95
    .line 96
    if-nez v1, :cond_5

    .line 97
    .line 98
    const-string v1, " fallbackReason"

    .line 99
    .line 100
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 101
    .line 102
    .line 103
    :cond_5
    iget-byte v1, p0, Lktr;->o:B

    .line 104
    .line 105
    and-int/lit8 v1, v1, 0x10

    .line 106
    .line 107
    if-nez v1, :cond_6

    .line 108
    .line 109
    const-string v1, " connectOnly"

    .line 110
    .line 111
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 112
    .line 113
    .line 114
    :cond_6
    iget-byte v1, p0, Lktr;->o:B

    .line 115
    .line 116
    and-int/lit8 v1, v1, 0x20

    .line 117
    .line 118
    if-nez v1, :cond_7

    .line 119
    .line 120
    const-string v1, " supervisionEnabled"

    .line 121
    .line 122
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 123
    .line 124
    .line 125
    :cond_7
    iget-byte v1, p0, Lktr;->o:B

    .line 126
    .line 127
    and-int/lit8 v1, v1, 0x40

    .line 128
    .line 129
    if-nez v1, :cond_8

    .line 130
    .line 131
    const-string v1, " jetsonVoiceInput"

    .line 132
    .line 133
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 134
    .line 135
    .line 136
    :cond_8
    iget-object p0, p0, Lktr;->n:Lwyx;

    .line 137
    .line 138
    if-nez p0, :cond_9

    .line 139
    .line 140
    const-string p0, " userPreferences"

    .line 141
    .line 142
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 143
    .line 144
    .line 145
    :cond_9
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 146
    .line 147
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 148
    .line 149
    .line 150
    move-result-object v0

    .line 151
    const-string v1, "Missing required properties:"

    .line 152
    .line 153
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 154
    .line 155
    .line 156
    move-result-object v0

    .line 157
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 158
    .line 159
    .line 160
    throw p0
.end method

.method public final b(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lktr;->h:Z

    .line 2
    .line 3
    iget-byte p1, p0, Lktr;->o:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x4

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lktr;->o:B

    .line 9
    .line 10
    return-void
.end method

.method public final c(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lktr;->g:Z

    .line 2
    .line 3
    iget-byte p1, p0, Lktr;->o:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x2

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lktr;->o:B

    .line 9
    .line 10
    return-void
.end method

.method public final d(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lktr;->k:Z

    .line 2
    .line 3
    iget-byte p1, p0, Lktr;->o:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x10

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lktr;->o:B

    .line 9
    .line 10
    return-void
.end method

.method public final e(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lktr;->i:Z

    .line 2
    .line 3
    iget-byte p1, p0, Lktr;->o:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x8

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lktr;->o:B

    .line 9
    .line 10
    return-void
.end method

.method public final f(Lkts;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lktr;->j:Lkts;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null fallbackReason"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final g(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lktr;->f:Z

    .line 2
    .line 3
    iget-byte p1, p0, Lktr;->o:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x1

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lktr;->o:B

    .line 9
    .line 10
    return-void
.end method

.method public final h(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lktr;->m:Z

    .line 2
    .line 3
    iget-byte p1, p0, Lktr;->o:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x40

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lktr;->o:B

    .line 9
    .line 10
    return-void
.end method

.method public final i(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lktr;->l:Z

    .line 2
    .line 3
    iget-byte p1, p0, Lktr;->o:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x20

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lktr;->o:B

    .line 9
    .line 10
    return-void
.end method

.method public final j(Lwyx;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lktr;->n:Lwyx;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null userPreferences"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method
