.class public final Lwky;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Lwjw;

.field public b:Lwjy;

.field public c:Lwjz;

.field public d:Lwka;

.field public e:Lwkd;

.field public f:Lwjj;

.field public g:Lwjj;

.field public h:Lwkb;

.field public i:Lwjp;

.field public j:Lwjl;

.field public k:Lwjx;

.field private l:Lwjt;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 53
    const/4 v0, 0x0

    invoke-direct {p0, v0}, Lwky;-><init>([B)V

    return-void
.end method

.method public constructor <init>(Lwjn;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p1, Lwjn;->a:Lwjw;

    .line 5
    .line 6
    iput-object v0, p0, Lwky;->a:Lwjw;

    .line 7
    .line 8
    iget-object v0, p1, Lwjn;->b:Lwjy;

    .line 9
    .line 10
    iput-object v0, p0, Lwky;->b:Lwjy;

    .line 11
    .line 12
    iget-object v0, p1, Lwjn;->c:Lwjz;

    .line 13
    .line 14
    iput-object v0, p0, Lwky;->c:Lwjz;

    .line 15
    .line 16
    iget-object v0, p1, Lwjn;->d:Lwka;

    .line 17
    .line 18
    iput-object v0, p0, Lwky;->d:Lwka;

    .line 19
    .line 20
    iget-object v0, p1, Lwjn;->e:Lwkd;

    .line 21
    .line 22
    iput-object v0, p0, Lwky;->e:Lwkd;

    .line 23
    .line 24
    iget-object v0, p1, Lwjn;->f:Lwjj;

    .line 25
    .line 26
    iput-object v0, p0, Lwky;->f:Lwjj;

    .line 27
    .line 28
    iget-object v0, p1, Lwjn;->g:Lwjj;

    .line 29
    .line 30
    iput-object v0, p0, Lwky;->g:Lwjj;

    .line 31
    .line 32
    iget-object v0, p1, Lwjn;->h:Lwkb;

    .line 33
    .line 34
    iput-object v0, p0, Lwky;->h:Lwkb;

    .line 35
    .line 36
    iget-object v0, p1, Lwjn;->i:Lwjp;

    .line 37
    .line 38
    iput-object v0, p0, Lwky;->i:Lwjp;

    .line 39
    .line 40
    iget-object v0, p1, Lwjn;->j:Lwjl;

    .line 41
    .line 42
    iput-object v0, p0, Lwky;->j:Lwjl;

    .line 43
    .line 44
    iget-object v0, p1, Lwjn;->k:Lwjx;

    .line 45
    .line 46
    iput-object v0, p0, Lwky;->k:Lwjx;

    .line 47
    .line 48
    iget-object p1, p1, Lwjn;->l:Lwjt;

    .line 49
    .line 50
    iput-object p1, p0, Lwky;->l:Lwjt;

    .line 51
    .line 52
    return-void
.end method

.method public synthetic constructor <init>([B)V
    .locals 10

    .line 54
    new-instance v0, Lwjn;

    const/4 v8, 0x0

    const/16 v9, 0xfff

    const/4 v1, 0x0

    const/4 v2, 0x0

    const/4 v3, 0x0

    const/4 v4, 0x0

    const/4 v5, 0x0

    const/4 v6, 0x0

    const/4 v7, 0x0

    invoke-direct/range {v0 .. v9}, Lwjn;-><init>(Lwjw;Lwjy;Lwjz;Lwka;Lwkd;Lwjj;Lwkb;Lwjl;I)V

    invoke-direct {p0, v0}, Lwky;-><init>(Lwjn;)V

    return-void
.end method


# virtual methods
.method public final a()Lwjj;
    .locals 1

    .line 1
    iget-object p0, p0, Lwky;->f:Lwjj;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    new-instance p0, Lwjj;

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    invoke-direct {p0, v0}, Lwjj;-><init>([B)V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-object p0
.end method

.method public final b()Lwjl;
    .locals 1

    .line 1
    iget-object p0, p0, Lwky;->j:Lwjl;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    new-instance p0, Lwjl;

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    invoke-direct {p0, v0}, Lwjl;-><init>([B)V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-object p0
.end method

.method public final c()Lwjn;
    .locals 13

    .line 1
    new-instance v0, Lwjn;

    .line 2
    .line 3
    iget-object v1, p0, Lwky;->a:Lwjw;

    .line 4
    .line 5
    iget-object v2, p0, Lwky;->b:Lwjy;

    .line 6
    .line 7
    iget-object v3, p0, Lwky;->c:Lwjz;

    .line 8
    .line 9
    iget-object v4, p0, Lwky;->d:Lwka;

    .line 10
    .line 11
    iget-object v5, p0, Lwky;->e:Lwkd;

    .line 12
    .line 13
    iget-object v6, p0, Lwky;->f:Lwjj;

    .line 14
    .line 15
    iget-object v7, p0, Lwky;->g:Lwjj;

    .line 16
    .line 17
    iget-object v8, p0, Lwky;->h:Lwkb;

    .line 18
    .line 19
    iget-object v9, p0, Lwky;->i:Lwjp;

    .line 20
    .line 21
    iget-object v10, p0, Lwky;->j:Lwjl;

    .line 22
    .line 23
    iget-object v11, p0, Lwky;->k:Lwjx;

    .line 24
    .line 25
    iget-object v12, p0, Lwky;->l:Lwjt;

    .line 26
    .line 27
    invoke-direct/range {v0 .. v12}, Lwjn;-><init>(Lwjw;Lwjy;Lwjz;Lwka;Lwkd;Lwjj;Lwjj;Lwkb;Lwjp;Lwjl;Lwjx;Lwjt;)V

    .line 28
    .line 29
    .line 30
    return-object v0
.end method

.method public final d()Lwjp;
    .locals 29

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v0, v0, Lwky;->i:Lwjp;

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    new-instance v0, Lwjp;

    .line 8
    .line 9
    const/high16 v27, 0x3f000000    # 0.5f

    .line 10
    .line 11
    const/high16 v28, 0x40000000    # 2.0f

    .line 12
    .line 13
    const v1, 0x3f19999a    # 0.6f

    .line 14
    .line 15
    .line 16
    const/high16 v2, 0x3f800000    # 1.0f

    .line 17
    .line 18
    const/high16 v3, 0x3f800000    # 1.0f

    .line 19
    .line 20
    const/high16 v4, 0x41f00000    # 30.0f

    .line 21
    .line 22
    const/4 v5, 0x0

    .line 23
    const/4 v6, 0x0

    .line 24
    const/high16 v7, 0x3f800000    # 1.0f

    .line 25
    .line 26
    const/4 v8, 0x1

    .line 27
    const/4 v9, 0x0

    .line 28
    const/high16 v10, 0x42200000    # 40.0f

    .line 29
    .line 30
    const/4 v11, 0x0

    .line 31
    const/4 v12, 0x0

    .line 32
    const/4 v13, 0x0

    .line 33
    const/4 v14, 0x0

    .line 34
    const/high16 v15, 0x41f00000    # 30.0f

    .line 35
    .line 36
    const/high16 v16, 0x3f800000    # 1.0f

    .line 37
    .line 38
    const/high16 v17, 0x41a00000    # 20.0f

    .line 39
    .line 40
    const/high16 v19, 0x3f000000    # 0.5f

    .line 41
    .line 42
    const/high16 v20, 0x42400000    # 48.0f

    .line 43
    .line 44
    const/high16 v21, 0x41800000    # 16.0f

    .line 45
    .line 46
    const v22, 0x3d4ccccd    # 0.05f

    .line 47
    .line 48
    .line 49
    const/high16 v23, 0x41000000    # 8.0f

    .line 50
    .line 51
    const v24, 0x3f99999a    # 1.2f

    .line 52
    .line 53
    .line 54
    const/high16 v25, 0x3fc00000    # 1.5f

    .line 55
    .line 56
    const/high16 v26, 0x40c00000    # 6.0f

    .line 57
    .line 58
    move/from16 v18, v17

    .line 59
    .line 60
    invoke-direct/range {v0 .. v28}, Lwjp;-><init>(FFFFZFFZFFFFFFFFFFFFFFFFFFFF)V

    .line 61
    .line 62
    .line 63
    :cond_0
    return-object v0
.end method

.method public final e()Lwjy;
    .locals 1

    .line 1
    iget-object p0, p0, Lwky;->b:Lwjy;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    new-instance p0, Lwjy;

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    invoke-direct {p0, v0}, Lwjy;-><init>([B)V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-object p0
.end method

.method public final f()Lwkb;
    .locals 1

    .line 1
    iget-object p0, p0, Lwky;->h:Lwkb;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    new-instance p0, Lwkb;

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    invoke-direct {p0, v0}, Lwkb;-><init>([B)V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-object p0
.end method

.method public final g()Lwkd;
    .locals 3

    .line 1
    iget-object p0, p0, Lwky;->e:Lwkd;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    new-instance p0, Lwkd;

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    const/high16 v1, 0x42800000    # 64.0f

    .line 9
    .line 10
    const/high16 v2, 0x3f800000    # 1.0f

    .line 11
    .line 12
    invoke-direct {p0, v0, v1, v2, v2}, Lwkd;-><init>(FFFF)V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-object p0
.end method

.method public final h()V
    .locals 4

    .line 1
    iget-object v0, p0, Lwky;->b:Lwjy;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    new-instance v2, Lwkx;

    .line 7
    .line 8
    const/16 v3, 0xa

    .line 9
    .line 10
    invoke-direct {v2, v3}, Lwkx;-><init>(I)V

    .line 11
    .line 12
    .line 13
    invoke-static {v0, v2}, Lswn;->y(Lwjy;Lacxs;)Lwjy;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    move-object v0, v1

    .line 19
    :goto_0
    iput-object v0, p0, Lwky;->b:Lwjy;

    .line 20
    .line 21
    iget-object v0, p0, Lwky;->c:Lwjz;

    .line 22
    .line 23
    if-eqz v0, :cond_1

    .line 24
    .line 25
    new-instance v2, Lwkx;

    .line 26
    .line 27
    const/16 v3, 0xd

    .line 28
    .line 29
    invoke-direct {v2, v3}, Lwkx;-><init>(I)V

    .line 30
    .line 31
    .line 32
    invoke-static {v0, v2}, Lswn;->A(Lwjz;Lacxs;)Lwjz;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    goto :goto_1

    .line 37
    :cond_1
    move-object v0, v1

    .line 38
    :goto_1
    iput-object v0, p0, Lwky;->c:Lwjz;

    .line 39
    .line 40
    iget-object v0, p0, Lwky;->d:Lwka;

    .line 41
    .line 42
    if-eqz v0, :cond_2

    .line 43
    .line 44
    new-instance v2, Lwkx;

    .line 45
    .line 46
    const/16 v3, 0xe

    .line 47
    .line 48
    invoke-direct {v2, v3}, Lwkx;-><init>(I)V

    .line 49
    .line 50
    .line 51
    invoke-static {v0, v2}, Lswn;->C(Lwka;Lacxs;)Lwka;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    goto :goto_2

    .line 56
    :cond_2
    move-object v0, v1

    .line 57
    :goto_2
    iput-object v0, p0, Lwky;->d:Lwka;

    .line 58
    .line 59
    iget-object v0, p0, Lwky;->e:Lwkd;

    .line 60
    .line 61
    if-eqz v0, :cond_3

    .line 62
    .line 63
    new-instance v2, Lwkx;

    .line 64
    .line 65
    const/16 v3, 0xf

    .line 66
    .line 67
    invoke-direct {v2, v3}, Lwkx;-><init>(I)V

    .line 68
    .line 69
    .line 70
    invoke-static {v0, v2}, Lswn;->E(Lwkd;Lacxs;)Lwkd;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    goto :goto_3

    .line 75
    :cond_3
    move-object v0, v1

    .line 76
    :goto_3
    iput-object v0, p0, Lwky;->e:Lwkd;

    .line 77
    .line 78
    iget-object v0, p0, Lwky;->f:Lwjj;

    .line 79
    .line 80
    if-eqz v0, :cond_4

    .line 81
    .line 82
    new-instance v2, Lwkx;

    .line 83
    .line 84
    const/16 v3, 0x10

    .line 85
    .line 86
    invoke-direct {v2, v3}, Lwkx;-><init>(I)V

    .line 87
    .line 88
    .line 89
    invoke-static {v0, v2}, Lswn;->q(Lwjj;Lacxs;)Lwjj;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    goto :goto_4

    .line 94
    :cond_4
    move-object v0, v1

    .line 95
    :goto_4
    iput-object v0, p0, Lwky;->f:Lwjj;

    .line 96
    .line 97
    iget-object v0, p0, Lwky;->g:Lwjj;

    .line 98
    .line 99
    if-eqz v0, :cond_5

    .line 100
    .line 101
    new-instance v2, Lwkx;

    .line 102
    .line 103
    const/16 v3, 0x11

    .line 104
    .line 105
    invoke-direct {v2, v3}, Lwkx;-><init>(I)V

    .line 106
    .line 107
    .line 108
    invoke-static {v0, v2}, Lswn;->q(Lwjj;Lacxs;)Lwjj;

    .line 109
    .line 110
    .line 111
    move-result-object v0

    .line 112
    goto :goto_5

    .line 113
    :cond_5
    move-object v0, v1

    .line 114
    :goto_5
    iput-object v0, p0, Lwky;->g:Lwjj;

    .line 115
    .line 116
    iget-object v0, p0, Lwky;->h:Lwkb;

    .line 117
    .line 118
    if-eqz v0, :cond_6

    .line 119
    .line 120
    new-instance v2, Lwkx;

    .line 121
    .line 122
    const/16 v3, 0x12

    .line 123
    .line 124
    invoke-direct {v2, v3}, Lwkx;-><init>(I)V

    .line 125
    .line 126
    .line 127
    invoke-static {v0, v2}, Lswn;->D(Lwkb;Lacxs;)Lwkb;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    goto :goto_6

    .line 132
    :cond_6
    move-object v0, v1

    .line 133
    :goto_6
    iput-object v0, p0, Lwky;->h:Lwkb;

    .line 134
    .line 135
    iget-object v0, p0, Lwky;->i:Lwjp;

    .line 136
    .line 137
    if-eqz v0, :cond_7

    .line 138
    .line 139
    new-instance v2, Lwkx;

    .line 140
    .line 141
    const/16 v3, 0x13

    .line 142
    .line 143
    invoke-direct {v2, v3}, Lwkx;-><init>(I)V

    .line 144
    .line 145
    .line 146
    invoke-static {v0, v2}, Lswn;->v(Lwjp;Lacxs;)Lwjp;

    .line 147
    .line 148
    .line 149
    move-result-object v0

    .line 150
    goto :goto_7

    .line 151
    :cond_7
    move-object v0, v1

    .line 152
    :goto_7
    iput-object v0, p0, Lwky;->i:Lwjp;

    .line 153
    .line 154
    iget-object v0, p0, Lwky;->j:Lwjl;

    .line 155
    .line 156
    if-eqz v0, :cond_8

    .line 157
    .line 158
    new-instance v2, Lwkx;

    .line 159
    .line 160
    const/16 v3, 0x14

    .line 161
    .line 162
    invoke-direct {v2, v3}, Lwkx;-><init>(I)V

    .line 163
    .line 164
    .line 165
    invoke-static {v0, v2}, Lswn;->r(Lwjl;Lacxs;)Lwjl;

    .line 166
    .line 167
    .line 168
    move-result-object v0

    .line 169
    goto :goto_8

    .line 170
    :cond_8
    move-object v0, v1

    .line 171
    :goto_8
    iput-object v0, p0, Lwky;->j:Lwjl;

    .line 172
    .line 173
    iget-object v0, p0, Lwky;->k:Lwjx;

    .line 174
    .line 175
    if-eqz v0, :cond_9

    .line 176
    .line 177
    new-instance v2, Lwkx;

    .line 178
    .line 179
    const/16 v3, 0xb

    .line 180
    .line 181
    invoke-direct {v2, v3}, Lwkx;-><init>(I)V

    .line 182
    .line 183
    .line 184
    invoke-static {v0, v2}, Lswn;->x(Lwjx;Lacxs;)Lwjx;

    .line 185
    .line 186
    .line 187
    move-result-object v0

    .line 188
    goto :goto_9

    .line 189
    :cond_9
    move-object v0, v1

    .line 190
    :goto_9
    iput-object v0, p0, Lwky;->k:Lwjx;

    .line 191
    .line 192
    iget-object v0, p0, Lwky;->l:Lwjt;

    .line 193
    .line 194
    if-eqz v0, :cond_a

    .line 195
    .line 196
    new-instance v1, Lwkx;

    .line 197
    .line 198
    const/16 v2, 0xc

    .line 199
    .line 200
    invoke-direct {v1, v2}, Lwkx;-><init>(I)V

    .line 201
    .line 202
    .line 203
    new-instance v2, Lwlc;

    .line 204
    .line 205
    invoke-direct {v2, v0}, Lwlc;-><init>(Lwjt;)V

    .line 206
    .line 207
    .line 208
    invoke-interface {v1, v2}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 209
    .line 210
    .line 211
    new-instance v1, Lwjt;

    .line 212
    .line 213
    iget v0, v2, Lwlc;->a:F

    .line 214
    .line 215
    invoke-direct {v1, v0}, Lwjt;-><init>(F)V

    .line 216
    .line 217
    .line 218
    :cond_a
    iput-object v1, p0, Lwky;->l:Lwjt;

    .line 219
    .line 220
    return-void
.end method

.method public final i(Lwjw;)V
    .locals 1

    .line 1
    const-string v0, "<set-?>"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lwky;->a:Lwjw;

    .line 7
    .line 8
    return-void
.end method
