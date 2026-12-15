.class public final Lgkb;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Lwrk;

.field public b:Lgkh;

.field public c:I

.field private d:Lzeg;

.field private e:Lozf;

.field private f:Ljava/lang/Object;

.field private g:Ldut;

.field private h:Z

.field private i:B


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 45
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>(Lgkc;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lwpr;->a:Lwpr;

    .line 5
    .line 6
    iput-object v0, p0, Lgkb;->a:Lwrk;

    .line 7
    .line 8
    const/4 v0, 0x1

    .line 9
    iput v0, p0, Lgkb;->c:I

    .line 10
    .line 11
    check-cast p1, Lgiu;

    .line 12
    .line 13
    iget-object v0, p1, Lgiu;->a:Lzeg;

    .line 14
    .line 15
    iput-object v0, p0, Lgkb;->d:Lzeg;

    .line 16
    .line 17
    iget-object v0, p1, Lgiu;->b:Lozf;

    .line 18
    .line 19
    iput-object v0, p0, Lgkb;->e:Lozf;

    .line 20
    .line 21
    iget-object v0, p1, Lgiu;->c:Ljava/lang/Object;

    .line 22
    .line 23
    iput-object v0, p0, Lgkb;->f:Ljava/lang/Object;

    .line 24
    .line 25
    iget-object v0, p1, Lgiu;->e:Ldut;

    .line 26
    .line 27
    iput-object v0, p0, Lgkb;->g:Ldut;

    .line 28
    .line 29
    iget-object v0, p1, Lgiu;->f:Lwrk;

    .line 30
    .line 31
    iput-object v0, p0, Lgkb;->a:Lwrk;

    .line 32
    .line 33
    iget-boolean v0, p1, Lgiu;->g:Z

    .line 34
    .line 35
    iput-boolean v0, p0, Lgkb;->h:Z

    .line 36
    .line 37
    iget-object p1, p1, Lgiu;->h:Lgkh;

    .line 38
    .line 39
    iput-object p1, p0, Lgkb;->b:Lgkh;

    .line 40
    .line 41
    const/4 p1, 0x3

    .line 42
    iput-byte p1, p0, Lgkb;->i:B

    .line 43
    .line 44
    return-void
.end method

.method public constructor <init>([B)V
    .locals 0

    .line 46
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    sget-object p1, Lwpr;->a:Lwpr;

    iput-object p1, p0, Lgkb;->a:Lwrk;

    return-void
.end method


# virtual methods
.method public final a()Lgkc;
    .locals 11

    .line 1
    iget-byte v0, p0, Lgkb;->i:B

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    const/4 v2, 0x1

    .line 5
    if-ne v0, v1, :cond_3

    .line 6
    .line 7
    iget v0, p0, Lgkb;->c:I

    .line 8
    .line 9
    if-eqz v0, :cond_3

    .line 10
    .line 11
    iget-object v4, p0, Lgkb;->d:Lzeg;

    .line 12
    .line 13
    if-eqz v4, :cond_3

    .line 14
    .line 15
    iget-object v5, p0, Lgkb;->e:Lozf;

    .line 16
    .line 17
    if-eqz v5, :cond_3

    .line 18
    .line 19
    iget-object v6, p0, Lgkb;->f:Ljava/lang/Object;

    .line 20
    .line 21
    if-eqz v6, :cond_3

    .line 22
    .line 23
    iget-object v7, p0, Lgkb;->g:Ldut;

    .line 24
    .line 25
    if-eqz v7, :cond_3

    .line 26
    .line 27
    iget-object v10, p0, Lgkb;->b:Lgkh;

    .line 28
    .line 29
    if-eqz v10, :cond_3

    .line 30
    .line 31
    new-instance v3, Lgiu;

    .line 32
    .line 33
    iget-object v8, p0, Lgkb;->a:Lwrk;

    .line 34
    .line 35
    iget-boolean v9, p0, Lgkb;->h:Z

    .line 36
    .line 37
    invoke-direct/range {v3 .. v10}, Lgiu;-><init>(Lzeg;Lozf;Ljava/lang/Object;Ldut;Lwrk;ZLgkh;)V

    .line 38
    .line 39
    .line 40
    iget-object p0, v3, Lgiu;->a:Lzeg;

    .line 41
    .line 42
    iget-object v0, p0, Lzeg;->r:Ljava/lang/String;

    .line 43
    .line 44
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 45
    .line 46
    .line 47
    move-result v0

    .line 48
    if-eqz v0, :cond_2

    .line 49
    .line 50
    iget-object v0, p0, Lzeg;->e:Ljava/lang/String;

    .line 51
    .line 52
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    if-eqz v0, :cond_2

    .line 57
    .line 58
    iget p0, p0, Lzeg;->d:I

    .line 59
    .line 60
    invoke-static {p0}, Lzdq;->b(I)Lzdq;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    if-nez v0, :cond_0

    .line 65
    .line 66
    sget-object v0, Lzdq;->a:Lzdq;

    .line 67
    .line 68
    :cond_0
    sget-object v1, Lzdq;->y:Lzdq;

    .line 69
    .line 70
    if-eq v0, v1, :cond_2

    .line 71
    .line 72
    invoke-static {p0}, Lzdq;->b(I)Lzdq;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    if-nez p0, :cond_1

    .line 77
    .line 78
    sget-object p0, Lzdq;->a:Lzdq;

    .line 79
    .line 80
    :cond_1
    sget-object v0, Lzdq;->H:Lzdq;

    .line 81
    .line 82
    if-eq p0, v0, :cond_2

    .line 83
    .line 84
    const/4 p0, 0x0

    .line 85
    goto :goto_0

    .line 86
    :cond_2
    move p0, v2

    .line 87
    :goto_0
    const-string v0, "candidate is empty for non EXPRESSION_MOMENT or PROACTIVE_CREATIVE_STICKER"

    .line 88
    .line 89
    invoke-static {p0, v0}, Lskj;->j(ZLjava/lang/Object;)V

    .line 90
    .line 91
    .line 92
    iget-object p0, v3, Lgiu;->b:Lozf;

    .line 93
    .line 94
    iget-object p0, p0, Lozf;->p:Ljava/lang/String;

    .line 95
    .line 96
    const-string v0, ""

    .line 97
    .line 98
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 99
    .line 100
    .line 101
    move-result p0

    .line 102
    xor-int/2addr p0, v2

    .line 103
    const-string v0, "image has no tag"

    .line 104
    .line 105
    invoke-static {p0, v0}, Lskj;->j(ZLjava/lang/Object;)V

    .line 106
    .line 107
    .line 108
    return-object v3

    .line 109
    :cond_3
    new-instance v0, Ljava/lang/StringBuilder;

    .line 110
    .line 111
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 112
    .line 113
    .line 114
    iget v1, p0, Lgkb;->c:I

    .line 115
    .line 116
    if-nez v1, :cond_4

    .line 117
    .line 118
    const-string v1, " candidateMode"

    .line 119
    .line 120
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 121
    .line 122
    .line 123
    :cond_4
    iget-object v1, p0, Lgkb;->d:Lzeg;

    .line 124
    .line 125
    if-nez v1, :cond_5

    .line 126
    .line 127
    const-string v1, " candidate"

    .line 128
    .line 129
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 130
    .line 131
    .line 132
    :cond_5
    iget-object v1, p0, Lgkb;->e:Lozf;

    .line 133
    .line 134
    if-nez v1, :cond_6

    .line 135
    .line 136
    const-string v1, " image"

    .line 137
    .line 138
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 139
    .line 140
    .line 141
    :cond_6
    iget-object v1, p0, Lgkb;->f:Ljava/lang/Object;

    .line 142
    .line 143
    if-nez v1, :cond_7

    .line 144
    .line 145
    const-string v1, " glideModel"

    .line 146
    .line 147
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 148
    .line 149
    .line 150
    :cond_7
    iget-object v1, p0, Lgkb;->g:Ldut;

    .line 151
    .line 152
    if-nez v1, :cond_8

    .line 153
    .line 154
    const-string v1, " candidateRequest"

    .line 155
    .line 156
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 157
    .line 158
    .line 159
    :cond_8
    iget-byte v1, p0, Lgkb;->i:B

    .line 160
    .line 161
    and-int/2addr v1, v2

    .line 162
    if-nez v1, :cond_9

    .line 163
    .line 164
    const-string v1, " isExpressionMoment"

    .line 165
    .line 166
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 167
    .line 168
    .line 169
    :cond_9
    iget-byte v1, p0, Lgkb;->i:B

    .line 170
    .line 171
    and-int/lit8 v1, v1, 0x2

    .line 172
    .line 173
    if-nez v1, :cond_a

    .line 174
    .line 175
    const-string v1, " isProactiveCreativeSticker"

    .line 176
    .line 177
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 178
    .line 179
    .line 180
    :cond_a
    iget-object p0, p0, Lgkb;->b:Lgkh;

    .line 181
    .line 182
    if-nez p0, :cond_b

    .line 183
    .line 184
    const-string p0, " supplierType"

    .line 185
    .line 186
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 187
    .line 188
    .line 189
    :cond_b
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 190
    .line 191
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 192
    .line 193
    .line 194
    move-result-object v0

    .line 195
    const-string v1, "Missing required properties:"

    .line 196
    .line 197
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 198
    .line 199
    .line 200
    move-result-object v0

    .line 201
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 202
    .line 203
    .line 204
    throw p0
.end method

.method public final b(Lzeg;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lgkb;->d:Lzeg;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null candidate"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final c(Ldut;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lgkb;->g:Ldut;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null candidateRequest"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final d(Ljava/lang/Object;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lgkb;->f:Ljava/lang/Object;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null glideModel"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final e(Lozf;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lgkb;->e:Lozf;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null image"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final f(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lgkb;->h:Z

    .line 2
    .line 3
    iget-byte p1, p0, Lgkb;->i:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x1

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lgkb;->i:B

    .line 9
    .line 10
    return-void
.end method

.method public final g()V
    .locals 1

    .line 1
    iget-byte v0, p0, Lgkb;->i:B

    .line 2
    .line 3
    or-int/lit8 v0, v0, 0x2

    .line 4
    .line 5
    int-to-byte v0, v0

    .line 6
    iput-byte v0, p0, Lgkb;->i:B

    .line 7
    .line 8
    return-void
.end method
