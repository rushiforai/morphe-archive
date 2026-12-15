.class final Ltec;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ltev;


# instance fields
.field public final a:Ljava/lang/String;

.field public final b:I

.field final synthetic c:Lted;

.field private final d:Lkyd;


# direct methods
.method public constructor <init>(Lted;Ljava/lang/String;JLkyd;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltec;->c:Lted;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p2, p0, Ltec;->a:Ljava/lang/String;

    .line 10
    .line 11
    long-to-int p1, p3

    .line 12
    iput p1, p0, Ltec;->b:I

    .line 13
    .line 14
    iput-object p5, p0, Ltec;->d:Lkyd;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final a(Lacsc;)Lacsc;
    .locals 3

    .line 1
    new-instance v0, Ltew;

    .line 2
    .line 3
    sget-object v1, Lsnk;->g:Lomh;

    .line 4
    .line 5
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    check-cast v1, Ljava/lang/Boolean;

    .line 10
    .line 11
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    const/4 v2, 0x1

    .line 16
    if-nez v1, :cond_0

    .line 17
    .line 18
    invoke-static {}, Lvon;->h()Z

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    if-nez v1, :cond_0

    .line 23
    .line 24
    const/4 v2, 0x0

    .line 25
    :cond_0
    iget-object p0, p0, Ltec;->c:Lted;

    .line 26
    .line 27
    iget-object v1, p0, Lted;->c:Lsqo;

    .line 28
    .line 29
    invoke-direct {v0, p0, v1, p1, v2}, Ltew;-><init>(Lted;Lsqo;Lacsc;Z)V

    .line 30
    .line 31
    .line 32
    return-object v0
.end method

.method public final b(Lacsc;)Lacsc;
    .locals 1

    .line 1
    new-instance v0, Ltex;

    .line 2
    .line 3
    invoke-direct {v0, p0, p1}, Ltex;-><init>(Ltec;Lacsc;)V

    .line 4
    .line 5
    .line 6
    return-object v0
.end method

.method public final c(II)V
    .locals 8

    .line 1
    sget-object v0, Lsni;->ap:Lsni;

    .line 2
    .line 3
    iget-object v1, p0, Ltec;->a:Ljava/lang/String;

    .line 4
    .line 5
    iget v2, p0, Ltec;->b:I

    .line 6
    .line 7
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    const/4 v3, 0x3

    .line 12
    new-array v3, v3, [Ljava/lang/Object;

    .line 13
    .line 14
    const/4 v4, 0x1

    .line 15
    aput-object v2, v3, v4

    .line 16
    .line 17
    sget-object v2, Ladoc;->a:Ladoc;

    .line 18
    .line 19
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    sget-object v5, Ladoa;->a:Ladoa;

    .line 24
    .line 25
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 26
    .line 27
    .line 28
    move-result-object v5

    .line 29
    invoke-virtual {v5}, Laawz;->O()V

    .line 30
    .line 31
    .line 32
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 33
    .line 34
    check-cast v6, Ladoa;

    .line 35
    .line 36
    iget v7, v6, Ladoa;->b:I

    .line 37
    .line 38
    or-int/2addr v7, v4

    .line 39
    iput v7, v6, Ladoa;->b:I

    .line 40
    .line 41
    iput p1, v6, Ladoa;->c:I

    .line 42
    .line 43
    invoke-virtual {v5}, Laawz;->O()V

    .line 44
    .line 45
    .line 46
    iget-object p1, v5, Laawz;->b:Laaxe;

    .line 47
    .line 48
    check-cast p1, Ladoa;

    .line 49
    .line 50
    iget v4, p1, Ladoa;->b:I

    .line 51
    .line 52
    const/4 v6, 0x2

    .line 53
    or-int/2addr v4, v6

    .line 54
    iput v4, p1, Ladoa;->b:I

    .line 55
    .line 56
    iput p2, p1, Ladoa;->d:I

    .line 57
    .line 58
    invoke-virtual {v2}, Laawz;->O()V

    .line 59
    .line 60
    .line 61
    iget-object p1, v2, Laawz;->b:Laaxe;

    .line 62
    .line 63
    check-cast p1, Ladoc;

    .line 64
    .line 65
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 66
    .line 67
    .line 68
    move-result-object p2

    .line 69
    check-cast p2, Ladoa;

    .line 70
    .line 71
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    iput-object p2, p1, Ladoc;->j:Ladoa;

    .line 75
    .line 76
    iget p2, p1, Ladoc;->b:I

    .line 77
    .line 78
    or-int/lit16 p2, p2, 0x80

    .line 79
    .line 80
    iput p2, p1, Ladoc;->b:I

    .line 81
    .line 82
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 83
    .line 84
    .line 85
    move-result-object p1

    .line 86
    const/4 p2, 0x0

    .line 87
    aput-object v1, v3, p2

    .line 88
    .line 89
    aput-object p1, v3, v6

    .line 90
    .line 91
    iget-object p0, p0, Ltec;->c:Lted;

    .line 92
    .line 93
    iget-object p0, p0, Lted;->n:Lqhw;

    .line 94
    .line 95
    invoke-interface {p0, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 96
    .line 97
    .line 98
    return-void
.end method

.method public final d(Ljava/util/List;Ljava/util/List;Ljava/util/List;)V
    .locals 8

    .line 1
    sget-object v0, Lsni;->Y:Lsni;

    .line 2
    .line 3
    iget-object v1, p0, Ltec;->a:Ljava/lang/String;

    .line 4
    .line 5
    iget v2, p0, Ltec;->b:I

    .line 6
    .line 7
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    sget-object v3, Ladoc;->a:Ladoc;

    .line 12
    .line 13
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    const-string v4, "prefix"

    .line 18
    .line 19
    invoke-static {p1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    const-string v4, "suffix"

    .line 23
    .line 24
    invoke-static {p2, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    const-string v4, "repeated"

    .line 28
    .line 29
    invoke-static {p3, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    sget-object v4, Ladnx;->a:Ladnx;

    .line 33
    .line 34
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 35
    .line 36
    .line 37
    move-result-object v4

    .line 38
    const-string v5, "builder"

    .line 39
    .line 40
    invoke-static {v4, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    invoke-static {p1}, Lzws;->aO(Ljava/util/List;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    check-cast p1, Lwoh;

    .line 48
    .line 49
    if-eqz p1, :cond_0

    .line 50
    .line 51
    invoke-static {p1}, Lten;->g(Lwoh;)Ladnz;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    if-nez p1, :cond_1

    .line 56
    .line 57
    :cond_0
    sget-object p1, Ladnz;->a:Ladnz;

    .line 58
    .line 59
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 60
    .line 61
    .line 62
    move-result-object p1

    .line 63
    invoke-static {p1}, Lzzf;->c(Laawz;)Laaqg;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    invoke-virtual {p1}, Laaqg;->b()Ladnz;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    :cond_1
    const-string v5, "value"

    .line 72
    .line 73
    invoke-static {p1, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    invoke-virtual {v4}, Laawz;->O()V

    .line 77
    .line 78
    .line 79
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 80
    .line 81
    check-cast v6, Ladnx;

    .line 82
    .line 83
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    iput-object p1, v6, Ladnx;->d:Ladnz;

    .line 87
    .line 88
    iget p1, v6, Ladnx;->b:I

    .line 89
    .line 90
    const/4 v7, 0x2

    .line 91
    or-int/2addr p1, v7

    .line 92
    iput p1, v6, Ladnx;->b:I

    .line 93
    .line 94
    invoke-static {p2}, Lzws;->aO(Ljava/util/List;)Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object p1

    .line 98
    check-cast p1, Lwoh;

    .line 99
    .line 100
    if-eqz p1, :cond_2

    .line 101
    .line 102
    invoke-static {p1}, Lten;->g(Lwoh;)Ladnz;

    .line 103
    .line 104
    .line 105
    move-result-object p1

    .line 106
    if-nez p1, :cond_3

    .line 107
    .line 108
    :cond_2
    sget-object p1, Ladnz;->a:Ladnz;

    .line 109
    .line 110
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 111
    .line 112
    .line 113
    move-result-object p1

    .line 114
    invoke-static {p1}, Lzzf;->c(Laawz;)Laaqg;

    .line 115
    .line 116
    .line 117
    move-result-object p1

    .line 118
    invoke-virtual {p1}, Laaqg;->b()Ladnz;

    .line 119
    .line 120
    .line 121
    move-result-object p1

    .line 122
    :cond_3
    invoke-static {p1, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 123
    .line 124
    .line 125
    invoke-virtual {v4}, Laawz;->O()V

    .line 126
    .line 127
    .line 128
    iget-object p2, v4, Laawz;->b:Laaxe;

    .line 129
    .line 130
    check-cast p2, Ladnx;

    .line 131
    .line 132
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    iput-object p1, p2, Ladnx;->c:Ladnz;

    .line 136
    .line 137
    iget p1, p2, Ladnx;->b:I

    .line 138
    .line 139
    const/4 v6, 0x1

    .line 140
    or-int/2addr p1, v6

    .line 141
    iput p1, p2, Ladnx;->b:I

    .line 142
    .line 143
    invoke-static {p3}, Lzws;->aO(Ljava/util/List;)Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object p1

    .line 147
    check-cast p1, Lwoh;

    .line 148
    .line 149
    if-eqz p1, :cond_4

    .line 150
    .line 151
    invoke-static {p1}, Lten;->g(Lwoh;)Ladnz;

    .line 152
    .line 153
    .line 154
    move-result-object p1

    .line 155
    if-nez p1, :cond_5

    .line 156
    .line 157
    :cond_4
    sget-object p1, Ladnz;->a:Ladnz;

    .line 158
    .line 159
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 160
    .line 161
    .line 162
    move-result-object p1

    .line 163
    invoke-static {p1}, Lzzf;->c(Laawz;)Laaqg;

    .line 164
    .line 165
    .line 166
    move-result-object p1

    .line 167
    invoke-virtual {p1}, Laaqg;->b()Ladnz;

    .line 168
    .line 169
    .line 170
    move-result-object p1

    .line 171
    :cond_5
    iget-object p0, p0, Ltec;->c:Lted;

    .line 172
    .line 173
    invoke-static {p1, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 174
    .line 175
    .line 176
    invoke-virtual {v4}, Laawz;->O()V

    .line 177
    .line 178
    .line 179
    iget-object p2, v4, Laawz;->b:Laaxe;

    .line 180
    .line 181
    check-cast p2, Ladnx;

    .line 182
    .line 183
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 184
    .line 185
    .line 186
    iput-object p1, p2, Ladnx;->e:Ladnz;

    .line 187
    .line 188
    iget p1, p2, Ladnx;->b:I

    .line 189
    .line 190
    or-int/lit8 p1, p1, 0x4

    .line 191
    .line 192
    iput p1, p2, Ladnx;->b:I

    .line 193
    .line 194
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 195
    .line 196
    .line 197
    move-result-object p1

    .line 198
    const-string p2, "build(...)"

    .line 199
    .line 200
    invoke-static {p1, p2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 201
    .line 202
    .line 203
    check-cast p1, Ladnx;

    .line 204
    .line 205
    invoke-virtual {v3}, Laawz;->O()V

    .line 206
    .line 207
    .line 208
    iget-object p2, v3, Laawz;->b:Laaxe;

    .line 209
    .line 210
    check-cast p2, Ladoc;

    .line 211
    .line 212
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 213
    .line 214
    .line 215
    iput-object p1, p2, Ladoc;->q:Ladnx;

    .line 216
    .line 217
    iget p1, p2, Ladoc;->b:I

    .line 218
    .line 219
    const/high16 p3, 0x80000

    .line 220
    .line 221
    or-int/2addr p1, p3

    .line 222
    iput p1, p2, Ladoc;->b:I

    .line 223
    .line 224
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 225
    .line 226
    .line 227
    move-result-object p1

    .line 228
    const/4 p2, 0x3

    .line 229
    new-array p2, p2, [Ljava/lang/Object;

    .line 230
    .line 231
    const/4 p3, 0x0

    .line 232
    aput-object v1, p2, p3

    .line 233
    .line 234
    aput-object v2, p2, v6

    .line 235
    .line 236
    aput-object p1, p2, v7

    .line 237
    .line 238
    iget-object p0, p0, Lted;->n:Lqhw;

    .line 239
    .line 240
    invoke-interface {p0, v0, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 241
    .line 242
    .line 243
    return-void
.end method

.method public final e(Letd;Lkxh;)V
    .locals 7

    .line 1
    sget-object v0, Lsni;->G:Lsni;

    .line 2
    .line 3
    iget-object v1, p0, Ltec;->a:Ljava/lang/String;

    .line 4
    .line 5
    iget v2, p0, Ltec;->b:I

    .line 6
    .line 7
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    const/4 v3, 0x3

    .line 12
    new-array v3, v3, [Ljava/lang/Object;

    .line 13
    .line 14
    const/4 v4, 0x1

    .line 15
    aput-object v2, v3, v4

    .line 16
    .line 17
    sget-object v2, Ladoc;->a:Ladoc;

    .line 18
    .line 19
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    iget-object p0, p0, Ltec;->c:Lted;

    .line 24
    .line 25
    iget-object v5, p0, Lted;->b:Lten;

    .line 26
    .line 27
    invoke-virtual {v5, p1}, Lten;->f(Letd;)Laawz;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    sget-object v5, Lkxi;->a:Lkxi;

    .line 32
    .line 33
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 34
    .line 35
    .line 36
    move-result-object v5

    .line 37
    invoke-virtual {v5}, Laawz;->O()V

    .line 38
    .line 39
    .line 40
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 41
    .line 42
    check-cast v6, Lkxi;

    .line 43
    .line 44
    invoke-virtual {p2}, Lkxh;->a()I

    .line 45
    .line 46
    .line 47
    move-result p2

    .line 48
    iput p2, v6, Lkxi;->c:I

    .line 49
    .line 50
    invoke-virtual {p1}, Laawz;->O()V

    .line 51
    .line 52
    .line 53
    iget-object p2, p1, Laawz;->b:Laaxe;

    .line 54
    .line 55
    check-cast p2, Ladod;

    .line 56
    .line 57
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 58
    .line 59
    .line 60
    move-result-object v5

    .line 61
    check-cast v5, Lkxi;

    .line 62
    .line 63
    sget-object v6, Ladod;->a:Ladod;

    .line 64
    .line 65
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    iput-object v5, p2, Ladod;->c:Lkxi;

    .line 69
    .line 70
    iget v5, p2, Ladod;->b:I

    .line 71
    .line 72
    or-int/2addr v5, v4

    .line 73
    iput v5, p2, Ladod;->b:I

    .line 74
    .line 75
    invoke-virtual {v2}, Laawz;->O()V

    .line 76
    .line 77
    .line 78
    iget-object p2, v2, Laawz;->b:Laaxe;

    .line 79
    .line 80
    check-cast p2, Ladoc;

    .line 81
    .line 82
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 83
    .line 84
    .line 85
    move-result-object p1

    .line 86
    check-cast p1, Ladod;

    .line 87
    .line 88
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    iput-object p1, p2, Ladoc;->e:Ladod;

    .line 92
    .line 93
    iget p1, p2, Ladoc;->b:I

    .line 94
    .line 95
    or-int/lit8 p1, p1, 0x4

    .line 96
    .line 97
    iput p1, p2, Ladoc;->b:I

    .line 98
    .line 99
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 100
    .line 101
    .line 102
    move-result-object p1

    .line 103
    const/4 p2, 0x0

    .line 104
    aput-object v1, v3, p2

    .line 105
    .line 106
    const/4 p2, 0x2

    .line 107
    aput-object p1, v3, p2

    .line 108
    .line 109
    iget-object p0, p0, Lted;->n:Lqhw;

    .line 110
    .line 111
    invoke-interface {p0, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 112
    .line 113
    .line 114
    return-void
.end method

.method public final f()V
    .locals 5

    .line 1
    sget-object v0, Lsni;->F:Lsni;

    .line 2
    .line 3
    iget-object v1, p0, Ltec;->a:Ljava/lang/String;

    .line 4
    .line 5
    iget v2, p0, Ltec;->b:I

    .line 6
    .line 7
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    const/4 v3, 0x2

    .line 12
    new-array v3, v3, [Ljava/lang/Object;

    .line 13
    .line 14
    const/4 v4, 0x0

    .line 15
    aput-object v1, v3, v4

    .line 16
    .line 17
    const/4 v1, 0x1

    .line 18
    aput-object v2, v3, v1

    .line 19
    .line 20
    iget-object p0, p0, Ltec;->c:Lted;

    .line 21
    .line 22
    iget-object p0, p0, Lted;->n:Lqhw;

    .line 23
    .line 24
    invoke-interface {p0, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    return-void
.end method

.method public final g(Letd;)V
    .locals 6

    .line 1
    iget-object v0, p0, Ltec;->c:Lted;

    .line 2
    .line 3
    iget-object v1, v0, Lted;->l:Ljava/util/concurrent/atomic/AtomicReference;

    .line 4
    .line 5
    const-string v2, ""

    .line 6
    .line 7
    invoke-virtual {v1, v2}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Lted;->k:Ljava/util/concurrent/atomic/AtomicReference;

    .line 11
    .line 12
    sget-object v2, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 13
    .line 14
    invoke-virtual {v1, v2}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    iget-object v1, v0, Lted;->m:Ljava/util/concurrent/atomic/AtomicReference;

    .line 18
    .line 19
    sget-object v2, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 20
    .line 21
    invoke-virtual {v1, v2}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    iget-object v1, p1, Letd;->c:Lesx;

    .line 25
    .line 26
    if-nez v1, :cond_0

    .line 27
    .line 28
    sget-object v1, Lesx;->a:Lesx;

    .line 29
    .line 30
    :cond_0
    iget-object v2, v0, Lted;->j:Ljava/util/concurrent/atomic/AtomicReference;

    .line 31
    .line 32
    invoke-virtual {v2, v1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    iget-object v1, v0, Lted;->n:Lqhw;

    .line 36
    .line 37
    iget-object v2, p0, Ltec;->a:Ljava/lang/String;

    .line 38
    .line 39
    sget-object v3, Lsni;->E:Lsni;

    .line 40
    .line 41
    iget p0, p0, Ltec;->b:I

    .line 42
    .line 43
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    const/4 v4, 0x3

    .line 48
    new-array v4, v4, [Ljava/lang/Object;

    .line 49
    .line 50
    const/4 v5, 0x1

    .line 51
    aput-object p0, v4, v5

    .line 52
    .line 53
    sget-object p0, Ladoc;->a:Ladoc;

    .line 54
    .line 55
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    iget-object v0, v0, Lted;->b:Lten;

    .line 60
    .line 61
    invoke-virtual {v0, p1}, Lten;->f(Letd;)Laawz;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    invoke-virtual {p0}, Laawz;->O()V

    .line 66
    .line 67
    .line 68
    iget-object v0, p0, Laawz;->b:Laaxe;

    .line 69
    .line 70
    check-cast v0, Ladoc;

    .line 71
    .line 72
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 73
    .line 74
    .line 75
    move-result-object p1

    .line 76
    check-cast p1, Ladod;

    .line 77
    .line 78
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    iput-object p1, v0, Ladoc;->e:Ladod;

    .line 82
    .line 83
    iget p1, v0, Ladoc;->b:I

    .line 84
    .line 85
    or-int/lit8 p1, p1, 0x4

    .line 86
    .line 87
    iput p1, v0, Ladoc;->b:I

    .line 88
    .line 89
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 90
    .line 91
    .line 92
    move-result-object p0

    .line 93
    const/4 p1, 0x0

    .line 94
    aput-object v2, v4, p1

    .line 95
    .line 96
    const/4 p1, 0x2

    .line 97
    aput-object p0, v4, p1

    .line 98
    .line 99
    invoke-interface {v1, v3, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 100
    .line 101
    .line 102
    return-void
.end method

.method public final h(Z)V
    .locals 9

    .line 1
    iget-object v0, p0, Ltec;->a:Ljava/lang/String;

    .line 2
    .line 3
    sget-object v1, Lsni;->U:Lsni;

    .line 4
    .line 5
    iget v2, p0, Ltec;->b:I

    .line 6
    .line 7
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    sget-object v3, Ladoc;->a:Ladoc;

    .line 12
    .line 13
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    sget-object v4, Ladoq;->a:Ladoq;

    .line 18
    .line 19
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 20
    .line 21
    .line 22
    move-result-object v4

    .line 23
    invoke-virtual {v4}, Laawz;->O()V

    .line 24
    .line 25
    .line 26
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 27
    .line 28
    check-cast v5, Ladoq;

    .line 29
    .line 30
    const/4 v6, 0x2

    .line 31
    const/4 v7, 0x3

    .line 32
    const/4 v8, 0x1

    .line 33
    if-eq v8, p1, :cond_0

    .line 34
    .line 35
    move p1, v6

    .line 36
    goto :goto_0

    .line 37
    :cond_0
    move p1, v7

    .line 38
    :goto_0
    add-int/lit8 p1, p1, -0x1

    .line 39
    .line 40
    iput p1, v5, Ladoq;->c:I

    .line 41
    .line 42
    iget p1, v5, Ladoq;->b:I

    .line 43
    .line 44
    or-int/2addr p1, v8

    .line 45
    iput p1, v5, Ladoq;->b:I

    .line 46
    .line 47
    invoke-virtual {v3}, Laawz;->O()V

    .line 48
    .line 49
    .line 50
    iget-object p1, v3, Laawz;->b:Laaxe;

    .line 51
    .line 52
    check-cast p1, Ladoc;

    .line 53
    .line 54
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 55
    .line 56
    .line 57
    move-result-object v4

    .line 58
    check-cast v4, Ladoq;

    .line 59
    .line 60
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    iput-object v4, p1, Ladoc;->m:Ladoq;

    .line 64
    .line 65
    iget v4, p1, Ladoc;->b:I

    .line 66
    .line 67
    or-int/lit16 v4, v4, 0x400

    .line 68
    .line 69
    iput v4, p1, Ladoc;->b:I

    .line 70
    .line 71
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 72
    .line 73
    .line 74
    move-result-object p1

    .line 75
    new-array v3, v7, [Ljava/lang/Object;

    .line 76
    .line 77
    const/4 v4, 0x0

    .line 78
    aput-object v0, v3, v4

    .line 79
    .line 80
    aput-object v2, v3, v8

    .line 81
    .line 82
    aput-object p1, v3, v6

    .line 83
    .line 84
    iget-object p0, p0, Ltec;->c:Lted;

    .line 85
    .line 86
    iget-object p0, p0, Lted;->n:Lqhw;

    .line 87
    .line 88
    invoke-interface {p0, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 89
    .line 90
    .line 91
    return-void
.end method

.method public final i(I)V
    .locals 8

    .line 1
    sget-object v0, Lsni;->aj:Lsni;

    .line 2
    .line 3
    iget-object v1, p0, Ltec;->a:Ljava/lang/String;

    .line 4
    .line 5
    iget v2, p0, Ltec;->b:I

    .line 6
    .line 7
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    const/4 v3, 0x3

    .line 12
    new-array v3, v3, [Ljava/lang/Object;

    .line 13
    .line 14
    const/4 v4, 0x1

    .line 15
    aput-object v2, v3, v4

    .line 16
    .line 17
    sget-object v2, Ladoc;->a:Ladoc;

    .line 18
    .line 19
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    sget-object v5, Ladop;->a:Ladop;

    .line 24
    .line 25
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 26
    .line 27
    .line 28
    move-result-object v5

    .line 29
    invoke-virtual {v5}, Laawz;->O()V

    .line 30
    .line 31
    .line 32
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 33
    .line 34
    check-cast v6, Ladop;

    .line 35
    .line 36
    iget v7, v6, Ladop;->b:I

    .line 37
    .line 38
    or-int/2addr v7, v4

    .line 39
    iput v7, v6, Ladop;->b:I

    .line 40
    .line 41
    iput p1, v6, Ladop;->c:I

    .line 42
    .line 43
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    check-cast p1, Ladop;

    .line 48
    .line 49
    invoke-virtual {v2}, Laawz;->O()V

    .line 50
    .line 51
    .line 52
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 53
    .line 54
    check-cast v4, Ladoc;

    .line 55
    .line 56
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    iput-object p1, v4, Ladoc;->o:Ladop;

    .line 60
    .line 61
    iget p1, v4, Ladoc;->b:I

    .line 62
    .line 63
    const v5, 0x8000

    .line 64
    .line 65
    .line 66
    or-int/2addr p1, v5

    .line 67
    iput p1, v4, Ladoc;->b:I

    .line 68
    .line 69
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 70
    .line 71
    .line 72
    move-result-object p1

    .line 73
    const/4 v2, 0x0

    .line 74
    aput-object v1, v3, v2

    .line 75
    .line 76
    const/4 v1, 0x2

    .line 77
    aput-object p1, v3, v1

    .line 78
    .line 79
    iget-object p0, p0, Ltec;->c:Lted;

    .line 80
    .line 81
    iget-object p0, p0, Lted;->n:Lqhw;

    .line 82
    .line 83
    invoke-interface {p0, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    return-void
.end method

.method public final j(Lkzn;)V
    .locals 7

    .line 1
    sget-object v0, Lsni;->Z:Lsni;

    .line 2
    .line 3
    iget-object v1, p0, Ltec;->a:Ljava/lang/String;

    .line 4
    .line 5
    iget v2, p0, Ltec;->b:I

    .line 6
    .line 7
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    const/4 v3, 0x3

    .line 12
    new-array v3, v3, [Ljava/lang/Object;

    .line 13
    .line 14
    const/4 v4, 0x1

    .line 15
    aput-object v2, v3, v4

    .line 16
    .line 17
    sget-object v2, Ladoc;->a:Ladoc;

    .line 18
    .line 19
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    sget-object v5, Lados;->a:Lados;

    .line 24
    .line 25
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 26
    .line 27
    .line 28
    move-result-object v5

    .line 29
    invoke-virtual {v5}, Laawz;->O()V

    .line 30
    .line 31
    .line 32
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 33
    .line 34
    check-cast v6, Lados;

    .line 35
    .line 36
    invoke-virtual {p1}, Lkzn;->a()I

    .line 37
    .line 38
    .line 39
    move-result p1

    .line 40
    iput p1, v6, Lados;->c:I

    .line 41
    .line 42
    iget p1, v6, Lados;->b:I

    .line 43
    .line 44
    or-int/2addr p1, v4

    .line 45
    iput p1, v6, Lados;->b:I

    .line 46
    .line 47
    invoke-virtual {v2}, Laawz;->O()V

    .line 48
    .line 49
    .line 50
    iget-object p1, v2, Laawz;->b:Laaxe;

    .line 51
    .line 52
    check-cast p1, Ladoc;

    .line 53
    .line 54
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 55
    .line 56
    .line 57
    move-result-object v4

    .line 58
    check-cast v4, Lados;

    .line 59
    .line 60
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    iput-object v4, p1, Ladoc;->s:Lados;

    .line 64
    .line 65
    iget v4, p1, Ladoc;->b:I

    .line 66
    .line 67
    const/high16 v5, 0x1000000

    .line 68
    .line 69
    or-int/2addr v4, v5

    .line 70
    iput v4, p1, Ladoc;->b:I

    .line 71
    .line 72
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 73
    .line 74
    .line 75
    move-result-object p1

    .line 76
    const/4 v2, 0x0

    .line 77
    aput-object v1, v3, v2

    .line 78
    .line 79
    const/4 v1, 0x2

    .line 80
    aput-object p1, v3, v1

    .line 81
    .line 82
    iget-object p0, p0, Ltec;->c:Lted;

    .line 83
    .line 84
    iget-object p0, p0, Lted;->n:Lqhw;

    .line 85
    .line 86
    invoke-interface {p0, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 87
    .line 88
    .line 89
    return-void
.end method

.method public final k(ZZ)V
    .locals 7

    .line 1
    sget-object v0, Ladol;->a:Ladol;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Ladol;

    .line 13
    .line 14
    const/4 v2, 0x1

    .line 15
    iput v2, v1, Ladol;->c:I

    .line 16
    .line 17
    iget v3, v1, Ladol;->b:I

    .line 18
    .line 19
    or-int/2addr v3, v2

    .line 20
    iput v3, v1, Ladol;->b:I

    .line 21
    .line 22
    invoke-virtual {v0}, Laawz;->O()V

    .line 23
    .line 24
    .line 25
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 26
    .line 27
    check-cast v1, Ladol;

    .line 28
    .line 29
    iget v3, v1, Ladol;->b:I

    .line 30
    .line 31
    const/4 v4, 0x2

    .line 32
    or-int/2addr v3, v4

    .line 33
    iput v3, v1, Ladol;->b:I

    .line 34
    .line 35
    iput-boolean p1, v1, Ladol;->d:Z

    .line 36
    .line 37
    invoke-virtual {v0}, Laawz;->O()V

    .line 38
    .line 39
    .line 40
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 41
    .line 42
    check-cast p1, Ladol;

    .line 43
    .line 44
    iget v1, p1, Ladol;->b:I

    .line 45
    .line 46
    or-int/lit8 v1, v1, 0x4

    .line 47
    .line 48
    iput v1, p1, Ladol;->b:I

    .line 49
    .line 50
    iput-boolean p2, p1, Ladol;->e:Z

    .line 51
    .line 52
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    check-cast p1, Ladol;

    .line 57
    .line 58
    sget-object p2, Lsni;->O:Lsni;

    .line 59
    .line 60
    iget-object v0, p0, Ltec;->a:Ljava/lang/String;

    .line 61
    .line 62
    iget v1, p0, Ltec;->b:I

    .line 63
    .line 64
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    const/4 v3, 0x3

    .line 69
    new-array v5, v3, [Ljava/lang/Object;

    .line 70
    .line 71
    aput-object v1, v5, v2

    .line 72
    .line 73
    sget-object v1, Ladoc;->a:Ladoc;

    .line 74
    .line 75
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 76
    .line 77
    .line 78
    move-result-object v1

    .line 79
    sget-object v2, Ladom;->a:Ladom;

    .line 80
    .line 81
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 82
    .line 83
    .line 84
    move-result-object v2

    .line 85
    invoke-virtual {v2}, Laawz;->O()V

    .line 86
    .line 87
    .line 88
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 89
    .line 90
    check-cast v6, Ladom;

    .line 91
    .line 92
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    iput-object p1, v6, Ladom;->c:Ljava/lang/Object;

    .line 96
    .line 97
    iput v3, v6, Ladom;->b:I

    .line 98
    .line 99
    invoke-virtual {v1}, Laawz;->O()V

    .line 100
    .line 101
    .line 102
    iget-object p1, v1, Laawz;->b:Laaxe;

    .line 103
    .line 104
    check-cast p1, Ladoc;

    .line 105
    .line 106
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 107
    .line 108
    .line 109
    move-result-object v2

    .line 110
    check-cast v2, Ladom;

    .line 111
    .line 112
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    iput-object v2, p1, Ladoc;->l:Ladom;

    .line 116
    .line 117
    iget v2, p1, Ladoc;->b:I

    .line 118
    .line 119
    or-int/lit16 v2, v2, 0x200

    .line 120
    .line 121
    iput v2, p1, Ladoc;->b:I

    .line 122
    .line 123
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 124
    .line 125
    .line 126
    move-result-object p1

    .line 127
    const/4 v1, 0x0

    .line 128
    aput-object v0, v5, v1

    .line 129
    .line 130
    aput-object p1, v5, v4

    .line 131
    .line 132
    iget-object p0, p0, Ltec;->c:Lted;

    .line 133
    .line 134
    iget-object p0, p0, Lted;->n:Lqhw;

    .line 135
    .line 136
    invoke-interface {p0, p2, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 137
    .line 138
    .line 139
    return-void
.end method

.method public final l(Z)V
    .locals 11

    .line 1
    sget-object v0, Lsni;->P:Lsni;

    .line 2
    .line 3
    iget-object v1, p0, Ltec;->a:Ljava/lang/String;

    .line 4
    .line 5
    iget v2, p0, Ltec;->b:I

    .line 6
    .line 7
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    const/4 v3, 0x3

    .line 12
    new-array v4, v3, [Ljava/lang/Object;

    .line 13
    .line 14
    const/4 v5, 0x1

    .line 15
    aput-object v2, v4, v5

    .line 16
    .line 17
    sget-object v2, Ladoc;->a:Ladoc;

    .line 18
    .line 19
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    sget-object v6, Ladom;->a:Ladom;

    .line 24
    .line 25
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 26
    .line 27
    .line 28
    move-result-object v6

    .line 29
    sget-object v7, Ladol;->a:Ladol;

    .line 30
    .line 31
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 32
    .line 33
    .line 34
    move-result-object v7

    .line 35
    invoke-virtual {v7}, Laawz;->O()V

    .line 36
    .line 37
    .line 38
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 39
    .line 40
    check-cast v8, Ladol;

    .line 41
    .line 42
    const/4 v9, 0x2

    .line 43
    iput v9, v8, Ladol;->c:I

    .line 44
    .line 45
    iget v10, v8, Ladol;->b:I

    .line 46
    .line 47
    or-int/2addr v10, v5

    .line 48
    iput v10, v8, Ladol;->b:I

    .line 49
    .line 50
    invoke-virtual {v7}, Laawz;->O()V

    .line 51
    .line 52
    .line 53
    iget-object v5, v7, Laawz;->b:Laaxe;

    .line 54
    .line 55
    check-cast v5, Ladol;

    .line 56
    .line 57
    iget v8, v5, Ladol;->b:I

    .line 58
    .line 59
    or-int/2addr v8, v9

    .line 60
    iput v8, v5, Ladol;->b:I

    .line 61
    .line 62
    iput-boolean p1, v5, Ladol;->d:Z

    .line 63
    .line 64
    invoke-virtual {v6}, Laawz;->O()V

    .line 65
    .line 66
    .line 67
    iget-object p1, v6, Laawz;->b:Laaxe;

    .line 68
    .line 69
    check-cast p1, Ladom;

    .line 70
    .line 71
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 72
    .line 73
    .line 74
    move-result-object v5

    .line 75
    check-cast v5, Ladol;

    .line 76
    .line 77
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    iput-object v5, p1, Ladom;->c:Ljava/lang/Object;

    .line 81
    .line 82
    iput v3, p1, Ladom;->b:I

    .line 83
    .line 84
    invoke-virtual {v2}, Laawz;->O()V

    .line 85
    .line 86
    .line 87
    iget-object p1, v2, Laawz;->b:Laaxe;

    .line 88
    .line 89
    check-cast p1, Ladoc;

    .line 90
    .line 91
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 92
    .line 93
    .line 94
    move-result-object v3

    .line 95
    check-cast v3, Ladom;

    .line 96
    .line 97
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    iput-object v3, p1, Ladoc;->l:Ladom;

    .line 101
    .line 102
    iget v3, p1, Ladoc;->b:I

    .line 103
    .line 104
    or-int/lit16 v3, v3, 0x200

    .line 105
    .line 106
    iput v3, p1, Ladoc;->b:I

    .line 107
    .line 108
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 109
    .line 110
    .line 111
    move-result-object p1

    .line 112
    const/4 v2, 0x0

    .line 113
    aput-object v1, v4, v2

    .line 114
    .line 115
    aput-object p1, v4, v9

    .line 116
    .line 117
    iget-object p0, p0, Ltec;->c:Lted;

    .line 118
    .line 119
    iget-object p0, p0, Lted;->n:Lqhw;

    .line 120
    .line 121
    invoke-interface {p0, v0, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 122
    .line 123
    .line 124
    return-void
.end method

.method public final m(Lwoh;)V
    .locals 5

    .line 1
    sget-object v0, Lsni;->X:Lsni;

    .line 2
    .line 3
    iget-object v1, p0, Ltec;->a:Ljava/lang/String;

    .line 4
    .line 5
    iget v2, p0, Ltec;->b:I

    .line 6
    .line 7
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    const/4 v3, 0x3

    .line 12
    new-array v3, v3, [Ljava/lang/Object;

    .line 13
    .line 14
    const/4 v4, 0x1

    .line 15
    aput-object v2, v3, v4

    .line 16
    .line 17
    sget-object v2, Ladoc;->a:Ladoc;

    .line 18
    .line 19
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    invoke-static {p1}, Lten;->g(Lwoh;)Ladnz;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    invoke-virtual {v2}, Laawz;->O()V

    .line 28
    .line 29
    .line 30
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 31
    .line 32
    check-cast v4, Ladoc;

    .line 33
    .line 34
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    iput-object p1, v4, Ladoc;->g:Ladnz;

    .line 38
    .line 39
    iget p1, v4, Ladoc;->b:I

    .line 40
    .line 41
    or-int/lit8 p1, p1, 0x10

    .line 42
    .line 43
    iput p1, v4, Ladoc;->b:I

    .line 44
    .line 45
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    const/4 v2, 0x0

    .line 50
    aput-object v1, v3, v2

    .line 51
    .line 52
    const/4 v1, 0x2

    .line 53
    aput-object p1, v3, v1

    .line 54
    .line 55
    iget-object p0, p0, Ltec;->c:Lted;

    .line 56
    .line 57
    iget-object p0, p0, Lted;->n:Lqhw;

    .line 58
    .line 59
    invoke-interface {p0, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    return-void
.end method

.method public final n(Ladog;)V
    .locals 3

    .line 1
    iget-object v0, p0, Ltec;->c:Lted;

    .line 2
    .line 3
    iget-object v1, p0, Ltec;->a:Ljava/lang/String;

    .line 4
    .line 5
    iget v2, p0, Ltec;->b:I

    .line 6
    .line 7
    iget-object p0, p0, Ltec;->d:Lkyd;

    .line 8
    .line 9
    invoke-virtual {v0, v1, v2, p1, p0}, Lted;->L(Ljava/lang/String;ILadog;Lkyd;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final o(II)V
    .locals 6

    .line 1
    sget-object v0, Ladoq;->a:Ladoq;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Ladoq;

    .line 13
    .line 14
    add-int/lit8 p2, p2, -0x1

    .line 15
    .line 16
    iput p2, v1, Ladoq;->d:I

    .line 17
    .line 18
    iget p2, v1, Ladoq;->b:I

    .line 19
    .line 20
    const/4 v2, 0x2

    .line 21
    or-int/2addr p2, v2

    .line 22
    iput p2, v1, Ladoq;->b:I

    .line 23
    .line 24
    add-int/lit8 p1, p1, -0x2

    .line 25
    .line 26
    const/4 p2, 0x0

    .line 27
    const/4 v1, 0x3

    .line 28
    const/4 v3, 0x4

    .line 29
    const/4 v4, 0x1

    .line 30
    if-eq p1, v4, :cond_3

    .line 31
    .line 32
    if-eq p1, v2, :cond_2

    .line 33
    .line 34
    if-eq p1, v1, :cond_1

    .line 35
    .line 36
    if-eq p1, v3, :cond_0

    .line 37
    .line 38
    invoke-virtual {v0}, Laawz;->O()V

    .line 39
    .line 40
    .line 41
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 42
    .line 43
    check-cast p1, Ladoq;

    .line 44
    .line 45
    iput p2, p1, Ladoq;->e:I

    .line 46
    .line 47
    iget v5, p1, Ladoq;->b:I

    .line 48
    .line 49
    or-int/2addr v5, v3

    .line 50
    iput v5, p1, Ladoq;->b:I

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_0
    invoke-virtual {v0}, Laawz;->O()V

    .line 54
    .line 55
    .line 56
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 57
    .line 58
    check-cast p1, Ladoq;

    .line 59
    .line 60
    iput v3, p1, Ladoq;->e:I

    .line 61
    .line 62
    iget v5, p1, Ladoq;->b:I

    .line 63
    .line 64
    or-int/2addr v5, v3

    .line 65
    iput v5, p1, Ladoq;->b:I

    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_1
    invoke-virtual {v0}, Laawz;->O()V

    .line 69
    .line 70
    .line 71
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 72
    .line 73
    check-cast p1, Ladoq;

    .line 74
    .line 75
    iput v1, p1, Ladoq;->e:I

    .line 76
    .line 77
    iget v5, p1, Ladoq;->b:I

    .line 78
    .line 79
    or-int/2addr v5, v3

    .line 80
    iput v5, p1, Ladoq;->b:I

    .line 81
    .line 82
    goto :goto_0

    .line 83
    :cond_2
    invoke-virtual {v0}, Laawz;->O()V

    .line 84
    .line 85
    .line 86
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 87
    .line 88
    check-cast p1, Ladoq;

    .line 89
    .line 90
    iput v2, p1, Ladoq;->e:I

    .line 91
    .line 92
    iget v5, p1, Ladoq;->b:I

    .line 93
    .line 94
    or-int/2addr v5, v3

    .line 95
    iput v5, p1, Ladoq;->b:I

    .line 96
    .line 97
    goto :goto_0

    .line 98
    :cond_3
    invoke-virtual {v0}, Laawz;->O()V

    .line 99
    .line 100
    .line 101
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 102
    .line 103
    check-cast p1, Ladoq;

    .line 104
    .line 105
    iput v4, p1, Ladoq;->e:I

    .line 106
    .line 107
    iget v5, p1, Ladoq;->b:I

    .line 108
    .line 109
    or-int/2addr v5, v3

    .line 110
    iput v5, p1, Ladoq;->b:I

    .line 111
    .line 112
    :goto_0
    iget-object p1, p0, Ltec;->c:Lted;

    .line 113
    .line 114
    sget-object v3, Lsni;->N:Lsni;

    .line 115
    .line 116
    iget-object v5, p0, Ltec;->a:Ljava/lang/String;

    .line 117
    .line 118
    iget p0, p0, Ltec;->b:I

    .line 119
    .line 120
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    new-array v1, v1, [Ljava/lang/Object;

    .line 125
    .line 126
    aput-object p0, v1, v4

    .line 127
    .line 128
    sget-object p0, Ladoc;->a:Ladoc;

    .line 129
    .line 130
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 131
    .line 132
    .line 133
    move-result-object p0

    .line 134
    invoke-virtual {p0}, Laawz;->O()V

    .line 135
    .line 136
    .line 137
    iget-object v4, p0, Laawz;->b:Laaxe;

    .line 138
    .line 139
    check-cast v4, Ladoc;

    .line 140
    .line 141
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    check-cast v0, Ladoq;

    .line 146
    .line 147
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 148
    .line 149
    .line 150
    iput-object v0, v4, Ladoc;->m:Ladoq;

    .line 151
    .line 152
    iget v0, v4, Ladoc;->b:I

    .line 153
    .line 154
    or-int/lit16 v0, v0, 0x400

    .line 155
    .line 156
    iput v0, v4, Ladoc;->b:I

    .line 157
    .line 158
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 159
    .line 160
    .line 161
    move-result-object p0

    .line 162
    aput-object v5, v1, p2

    .line 163
    .line 164
    aput-object p0, v1, v2

    .line 165
    .line 166
    iget-object p0, p1, Lted;->n:Lqhw;

    .line 167
    .line 168
    invoke-interface {p0, v3, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 169
    .line 170
    .line 171
    return-void
.end method

.method public final p(Lwoh;Ljava/util/List;Ljava/util/List;ILjava/util/List;)V
    .locals 6

    .line 1
    const-string v0, "primaryCommand"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "extraClientOps"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sget-object v0, Ladnz;->a:Ladnz;

    .line 12
    .line 13
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-static {v0}, Lzzf;->c(Laawz;)Laaqg;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    const/4 v1, 0x2

    .line 22
    invoke-virtual {v0, v1}, Laaqg;->d(I)V

    .line 23
    .line 24
    .line 25
    invoke-static {p1}, Lten;->c(Lwoh;)Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    invoke-virtual {v0, p1}, Laaqg;->c(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    iget-object p1, v0, Laaqg;->a:Ljava/lang/Object;

    .line 33
    .line 34
    new-instance v2, Laazx;

    .line 35
    .line 36
    check-cast p1, Laawz;

    .line 37
    .line 38
    iget-object v3, p1, Laawz;->b:Laaxe;

    .line 39
    .line 40
    check-cast v3, Ladnz;

    .line 41
    .line 42
    iget-object v3, v3, Ladnz;->e:Laaxu;

    .line 43
    .line 44
    invoke-static {v3}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 45
    .line 46
    .line 47
    move-result-object v3

    .line 48
    const-string v4, "getExtraActionNamesList(...)"

    .line 49
    .line 50
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    invoke-direct {v2, v3}, Laazx;-><init>(Ljava/util/List;)V

    .line 54
    .line 55
    .line 56
    new-instance v2, Ljava/util/ArrayList;

    .line 57
    .line 58
    const/16 v3, 0xa

    .line 59
    .line 60
    invoke-static {p2, v3}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 61
    .line 62
    .line 63
    move-result v4

    .line 64
    invoke-direct {v2, v4}, Ljava/util/ArrayList;-><init>(I)V

    .line 65
    .line 66
    .line 67
    invoke-interface {p2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 68
    .line 69
    .line 70
    move-result-object p2

    .line 71
    :goto_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 72
    .line 73
    .line 74
    move-result v4

    .line 75
    if-eqz v4, :cond_0

    .line 76
    .line 77
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object v4

    .line 81
    check-cast v4, Lwoh;

    .line 82
    .line 83
    invoke-static {v4}, Lten;->c(Lwoh;)Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object v4

    .line 87
    invoke-interface {v2, v4}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 88
    .line 89
    .line 90
    goto :goto_0

    .line 91
    :cond_0
    invoke-virtual {p1}, Laawz;->O()V

    .line 92
    .line 93
    .line 94
    iget-object p2, p1, Laawz;->b:Laaxe;

    .line 95
    .line 96
    check-cast p2, Ladnz;

    .line 97
    .line 98
    iget-object v4, p2, Ladnz;->e:Laaxu;

    .line 99
    .line 100
    invoke-interface {v4}, Laaxu;->c()Z

    .line 101
    .line 102
    .line 103
    move-result v5

    .line 104
    if-nez v5, :cond_1

    .line 105
    .line 106
    invoke-static {v4}, Laaxe;->E(Laaxu;)Laaxu;

    .line 107
    .line 108
    .line 109
    move-result-object v4

    .line 110
    iput-object v4, p2, Ladnz;->e:Laaxu;

    .line 111
    .line 112
    :cond_1
    iget-object p2, p2, Ladnz;->e:Laaxu;

    .line 113
    .line 114
    invoke-static {v2, p2}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 115
    .line 116
    .line 117
    new-instance p2, Laazx;

    .line 118
    .line 119
    iget-object v2, p1, Laawz;->b:Laaxe;

    .line 120
    .line 121
    check-cast v2, Ladnz;

    .line 122
    .line 123
    iget-object v2, v2, Ladnz;->f:Laaxu;

    .line 124
    .line 125
    invoke-static {v2}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 126
    .line 127
    .line 128
    move-result-object v2

    .line 129
    const-string v4, "getFollowUpActionNamesList(...)"

    .line 130
    .line 131
    invoke-static {v2, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 132
    .line 133
    .line 134
    invoke-direct {p2, v2}, Laazx;-><init>(Ljava/util/List;)V

    .line 135
    .line 136
    .line 137
    new-instance p2, Ljava/util/ArrayList;

    .line 138
    .line 139
    invoke-static {p3, v3}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 140
    .line 141
    .line 142
    move-result p3

    .line 143
    invoke-direct {p2, p3}, Ljava/util/ArrayList;-><init>(I)V

    .line 144
    .line 145
    .line 146
    invoke-virtual {p1}, Laawz;->O()V

    .line 147
    .line 148
    .line 149
    iget-object p3, p1, Laawz;->b:Laaxe;

    .line 150
    .line 151
    check-cast p3, Ladnz;

    .line 152
    .line 153
    iget-object v2, p3, Ladnz;->f:Laaxu;

    .line 154
    .line 155
    invoke-interface {v2}, Laaxu;->c()Z

    .line 156
    .line 157
    .line 158
    move-result v4

    .line 159
    if-nez v4, :cond_2

    .line 160
    .line 161
    invoke-static {v2}, Laaxe;->E(Laaxu;)Laaxu;

    .line 162
    .line 163
    .line 164
    move-result-object v2

    .line 165
    iput-object v2, p3, Ladnz;->f:Laaxu;

    .line 166
    .line 167
    :cond_2
    iget-object p3, p3, Ladnz;->f:Laaxu;

    .line 168
    .line 169
    invoke-static {p2, p3}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 170
    .line 171
    .line 172
    invoke-virtual {p1}, Laawz;->O()V

    .line 173
    .line 174
    .line 175
    iget-object p2, p1, Laawz;->b:Laaxe;

    .line 176
    .line 177
    check-cast p2, Ladnz;

    .line 178
    .line 179
    add-int/lit8 p4, p4, -0x1

    .line 180
    .line 181
    iput p4, p2, Ladnz;->g:I

    .line 182
    .line 183
    iget p3, p2, Ladnz;->b:I

    .line 184
    .line 185
    or-int/lit8 p3, p3, 0x4

    .line 186
    .line 187
    iput p3, p2, Ladnz;->b:I

    .line 188
    .line 189
    sget-object p2, Ladny;->b:Ladny;

    .line 190
    .line 191
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 192
    .line 193
    .line 194
    move-result-object p2

    .line 195
    const-string p3, "builder"

    .line 196
    .line 197
    invoke-static {p2, p3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 198
    .line 199
    .line 200
    new-instance p3, Laazx;

    .line 201
    .line 202
    iget-object p4, p2, Laawz;->b:Laaxe;

    .line 203
    .line 204
    check-cast p4, Ladny;

    .line 205
    .line 206
    new-instance v2, Laaxn;

    .line 207
    .line 208
    iget-object p4, p4, Ladny;->c:Laaxl;

    .line 209
    .line 210
    sget-object v4, Ladny;->a:Laaxm;

    .line 211
    .line 212
    invoke-direct {v2, p4, v4}, Laaxn;-><init>(Laaxl;Laaxm;)V

    .line 213
    .line 214
    .line 215
    invoke-direct {p3, v2}, Laazx;-><init>(Ljava/util/List;)V

    .line 216
    .line 217
    .line 218
    new-instance p3, Ljava/util/ArrayList;

    .line 219
    .line 220
    invoke-static {p5, v3}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 221
    .line 222
    .line 223
    move-result p4

    .line 224
    invoke-direct {p3, p4}, Ljava/util/ArrayList;-><init>(I)V

    .line 225
    .line 226
    .line 227
    invoke-interface {p5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 228
    .line 229
    .line 230
    move-result-object p4

    .line 231
    :goto_1
    invoke-interface {p4}, Ljava/util/Iterator;->hasNext()Z

    .line 232
    .line 233
    .line 234
    move-result p5

    .line 235
    if-eqz p5, :cond_3

    .line 236
    .line 237
    invoke-interface {p4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 238
    .line 239
    .line 240
    move-result-object p5

    .line 241
    check-cast p5, Ltbu;

    .line 242
    .line 243
    iget-object p5, p5, Ltbu;->d:Lkxr;

    .line 244
    .line 245
    invoke-interface {p3, p5}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 246
    .line 247
    .line 248
    goto :goto_1

    .line 249
    :cond_3
    invoke-virtual {p2}, Laawz;->O()V

    .line 250
    .line 251
    .line 252
    iget-object p4, p2, Laawz;->b:Laaxe;

    .line 253
    .line 254
    check-cast p4, Ladny;

    .line 255
    .line 256
    iget-object p5, p4, Ladny;->c:Laaxl;

    .line 257
    .line 258
    invoke-interface {p5}, Laaxl;->c()Z

    .line 259
    .line 260
    .line 261
    move-result v2

    .line 262
    if-nez v2, :cond_4

    .line 263
    .line 264
    invoke-static {p5}, Laaxe;->C(Laaxl;)Laaxl;

    .line 265
    .line 266
    .line 267
    move-result-object p5

    .line 268
    iput-object p5, p4, Ladny;->c:Laaxl;

    .line 269
    .line 270
    :cond_4
    invoke-interface {p3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 271
    .line 272
    .line 273
    move-result-object p3

    .line 274
    :goto_2
    invoke-interface {p3}, Ljava/util/Iterator;->hasNext()Z

    .line 275
    .line 276
    .line 277
    move-result p5

    .line 278
    if-eqz p5, :cond_5

    .line 279
    .line 280
    invoke-interface {p3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 281
    .line 282
    .line 283
    move-result-object p5

    .line 284
    check-cast p5, Lkxr;

    .line 285
    .line 286
    iget-object v2, p4, Ladny;->c:Laaxl;

    .line 287
    .line 288
    invoke-virtual {p5}, Lkxr;->a()I

    .line 289
    .line 290
    .line 291
    move-result p5

    .line 292
    invoke-interface {v2, p5}, Laaxl;->g(I)V

    .line 293
    .line 294
    .line 295
    goto :goto_2

    .line 296
    :cond_5
    iget-object p3, p0, Ltec;->c:Lted;

    .line 297
    .line 298
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 299
    .line 300
    .line 301
    move-result-object p2

    .line 302
    const-string p4, "build(...)"

    .line 303
    .line 304
    invoke-static {p2, p4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 305
    .line 306
    .line 307
    check-cast p2, Ladny;

    .line 308
    .line 309
    const-string p4, "value"

    .line 310
    .line 311
    invoke-static {p2, p4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 312
    .line 313
    .line 314
    invoke-virtual {p1}, Laawz;->O()V

    .line 315
    .line 316
    .line 317
    iget-object p1, p1, Laawz;->b:Laaxe;

    .line 318
    .line 319
    check-cast p1, Ladnz;

    .line 320
    .line 321
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 322
    .line 323
    .line 324
    iput-object p2, p1, Ladnz;->h:Ladny;

    .line 325
    .line 326
    iget p2, p1, Ladnz;->b:I

    .line 327
    .line 328
    or-int/lit8 p2, p2, 0x8

    .line 329
    .line 330
    iput p2, p1, Ladnz;->b:I

    .line 331
    .line 332
    invoke-virtual {v0}, Laaqg;->b()Ladnz;

    .line 333
    .line 334
    .line 335
    move-result-object p1

    .line 336
    invoke-static {p1}, Lten;->a(Ladnz;)Z

    .line 337
    .line 338
    .line 339
    move-result p2

    .line 340
    const/4 p4, 0x1

    .line 341
    if-eqz p2, :cond_6

    .line 342
    .line 343
    iget-object p2, p3, Lted;->e:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 344
    .line 345
    invoke-virtual {p2, p4}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 346
    .line 347
    .line 348
    :cond_6
    iget-object p2, p3, Lted;->n:Lqhw;

    .line 349
    .line 350
    iget-object p3, p0, Ltec;->a:Ljava/lang/String;

    .line 351
    .line 352
    sget-object p5, Lsni;->V:Lsni;

    .line 353
    .line 354
    iget p0, p0, Ltec;->b:I

    .line 355
    .line 356
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 357
    .line 358
    .line 359
    move-result-object p0

    .line 360
    const/4 v0, 0x3

    .line 361
    new-array v0, v0, [Ljava/lang/Object;

    .line 362
    .line 363
    aput-object p0, v0, p4

    .line 364
    .line 365
    sget-object p0, Ladoc;->a:Ladoc;

    .line 366
    .line 367
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 368
    .line 369
    .line 370
    move-result-object p0

    .line 371
    invoke-virtual {p0}, Laawz;->O()V

    .line 372
    .line 373
    .line 374
    iget-object p4, p0, Laawz;->b:Laaxe;

    .line 375
    .line 376
    check-cast p4, Ladoc;

    .line 377
    .line 378
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 379
    .line 380
    .line 381
    iput-object p1, p4, Ladoc;->g:Ladnz;

    .line 382
    .line 383
    iget p1, p4, Ladoc;->b:I

    .line 384
    .line 385
    or-int/lit8 p1, p1, 0x10

    .line 386
    .line 387
    iput p1, p4, Ladoc;->b:I

    .line 388
    .line 389
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 390
    .line 391
    .line 392
    move-result-object p0

    .line 393
    const/4 p1, 0x0

    .line 394
    aput-object p3, v0, p1

    .line 395
    .line 396
    aput-object p0, v0, v1

    .line 397
    .line 398
    invoke-interface {p2, p5, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 399
    .line 400
    .line 401
    return-void
.end method
