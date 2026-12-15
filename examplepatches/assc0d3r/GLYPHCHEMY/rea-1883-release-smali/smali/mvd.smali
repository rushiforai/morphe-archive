.class public final Lmvd;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Landroid/view/View;

.field public final b:Ljava/lang/String;

.field public final c:I

.field public final d:Landroid/graphics/drawable/Icon;

.field public final e:I

.field public final f:Ljava/lang/String;

.field public final g:I

.field public final h:I

.field public final i:I

.field public final j:Lwze;

.field public final k:Lmtu;

.field public final l:Lmvb;

.field public final m:Lmva;

.field public final n:Lmvc;

.field public final o:Lmuz;

.field public final p:Lmux;

.field public final q:Lwyx;

.field public final r:Lwze;

.field public final s:I


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 2
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>(Ljava/lang/String;ILandroid/graphics/drawable/Icon;ILjava/lang/String;IIILwze;Lmtu;Lmvb;Lmva;Lmvc;Lmuz;Lmux;Lwyx;Lwze;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmvd;->b:Ljava/lang/String;

    iput p2, p0, Lmvd;->c:I

    iput-object p3, p0, Lmvd;->d:Landroid/graphics/drawable/Icon;

    iput p4, p0, Lmvd;->e:I

    iput-object p5, p0, Lmvd;->f:Ljava/lang/String;

    iput p6, p0, Lmvd;->g:I

    iput p7, p0, Lmvd;->h:I

    iput p8, p0, Lmvd;->i:I

    iput-object p9, p0, Lmvd;->j:Lwze;

    iput-object p10, p0, Lmvd;->k:Lmtu;

    iput-object p11, p0, Lmvd;->l:Lmvb;

    iput-object p12, p0, Lmvd;->m:Lmva;

    iput-object p13, p0, Lmvd;->n:Lmvc;

    iput-object p14, p0, Lmvd;->o:Lmuz;

    iput-object p15, p0, Lmvd;->p:Lmux;

    move-object/from16 p1, p16

    iput-object p1, p0, Lmvd;->q:Lwyx;

    move-object/from16 p1, p17

    iput-object p1, p0, Lmvd;->r:Lwze;

    move/from16 p1, p18

    iput p1, p0, Lmvd;->s:I

    return-void
.end method

.method public static c()Lmuy;
    .locals 3

    .line 1
    new-instance v0, Lmuy;

    .line 2
    .line 3
    invoke-direct {v0}, Lmuy;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string v1, ""

    .line 7
    .line 8
    invoke-virtual {v0, v1}, Lmuy;->l(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-virtual {v0, v1}, Lmuy;->i(I)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {v0, v1}, Lmuy;->j(I)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {v0, v1}, Lmuy;->h(I)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {v0, v1}, Lmuy;->g(I)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {v0, v1}, Lmuy;->d(I)V

    .line 25
    .line 26
    .line 27
    sget-object v1, Lxei;->b:Lwze;

    .line 28
    .line 29
    iput-object v1, v0, Lmuy;->e:Lwze;

    .line 30
    .line 31
    iput-object v1, v0, Lmuy;->n:Lwze;

    .line 32
    .line 33
    const/4 v1, -0x1

    .line 34
    iput v1, v0, Lmuy;->o:I

    .line 35
    .line 36
    iget-byte v1, v0, Lmuy;->p:B

    .line 37
    .line 38
    or-int/lit8 v1, v1, 0x20

    .line 39
    .line 40
    int-to-byte v1, v1

    .line 41
    iput-byte v1, v0, Lmuy;->p:B

    .line 42
    .line 43
    sget-object v1, Lxed;->a:Lwyx;

    .line 44
    .line 45
    if-eqz v1, :cond_1

    .line 46
    .line 47
    iget-object v2, v0, Lmuy;->l:Lwys;

    .line 48
    .line 49
    if-nez v2, :cond_0

    .line 50
    .line 51
    iput-object v1, v0, Lmuy;->m:Lwyx;

    .line 52
    .line 53
    return-object v0

    .line 54
    :cond_0
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 55
    .line 56
    const-string v1, "Cannot set shortcuts after calling shortcutsBuilder()"

    .line 57
    .line 58
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    throw v0

    .line 62
    :cond_1
    new-instance v0, Ljava/lang/NullPointerException;

    .line 63
    .line 64
    const-string v1, "Null shortcuts"

    .line 65
    .line 66
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    throw v0
.end method


# virtual methods
.method public final a(Lmvg;)I
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lmvd;->f(Lmvg;)Ljava/lang/Integer;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    if-nez p1, :cond_0

    .line 6
    .line 7
    const-string p1, "layout"

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Lmvd;->g(Ljava/lang/String;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    move-object p1, p0

    .line 14
    check-cast p1, Ljava/lang/Integer;

    .line 15
    .line 16
    :cond_0
    if-eqz p1, :cond_1

    .line 17
    .line 18
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 19
    .line 20
    .line 21
    move-result p0

    .line 22
    goto :goto_0

    .line 23
    :cond_1
    const/4 p0, 0x0

    .line 24
    :goto_0
    return p0
.end method

.method public final b(Landroid/content/Context;)Landroid/graphics/drawable/Drawable;
    .locals 0

    .line 1
    iget-object p0, p0, Lmvd;->d:Landroid/graphics/drawable/Icon;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Landroid/graphics/drawable/Icon;->loadDrawable(Landroid/content/Context;)Landroid/graphics/drawable/Drawable;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return-object p0
.end method

.method public final d()Lmuy;
    .locals 3

    .line 1
    new-instance v0, Lmuy;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Lmuy;-><init>(Lmvd;)V

    .line 4
    .line 5
    .line 6
    iget-object v1, v0, Lmuy;->a:Lwza;

    .line 7
    .line 8
    iget-object v2, p0, Lmvd;->j:Lwze;

    .line 9
    .line 10
    invoke-virtual {v1, v2}, Lwza;->j(Ljava/util/Map;)V

    .line 11
    .line 12
    .line 13
    iget-object v1, v0, Lmuy;->b:Lwza;

    .line 14
    .line 15
    iget-object p0, p0, Lmvd;->r:Lwze;

    .line 16
    .line 17
    invoke-virtual {v1, p0}, Lwza;->j(Ljava/util/Map;)V

    .line 18
    .line 19
    .line 20
    return-object v0
.end method

.method public final e(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;
    .locals 0

    .line 1
    iget-object p0, p0, Lmvd;->j:Lwze;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 8
    .line 9
    return-object p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, p0, :cond_9

    .line 3
    .line 4
    instance-of v1, p1, Lmvd;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_8

    .line 8
    .line 9
    check-cast p1, Lmvd;

    .line 10
    .line 11
    iget-object v1, p0, Lmvd;->b:Ljava/lang/String;

    .line 12
    .line 13
    iget-object v3, p1, Lmvd;->b:Ljava/lang/String;

    .line 14
    .line 15
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_8

    .line 20
    .line 21
    iget v1, p0, Lmvd;->c:I

    .line 22
    .line 23
    iget v3, p1, Lmvd;->c:I

    .line 24
    .line 25
    if-ne v1, v3, :cond_8

    .line 26
    .line 27
    iget-object v1, p0, Lmvd;->d:Landroid/graphics/drawable/Icon;

    .line 28
    .line 29
    if-nez v1, :cond_0

    .line 30
    .line 31
    iget-object v1, p1, Lmvd;->d:Landroid/graphics/drawable/Icon;

    .line 32
    .line 33
    if-nez v1, :cond_8

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    iget-object v3, p1, Lmvd;->d:Landroid/graphics/drawable/Icon;

    .line 37
    .line 38
    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 39
    .line 40
    .line 41
    move-result v1

    .line 42
    if-eqz v1, :cond_8

    .line 43
    .line 44
    :goto_0
    iget v1, p0, Lmvd;->e:I

    .line 45
    .line 46
    iget v3, p1, Lmvd;->e:I

    .line 47
    .line 48
    if-ne v1, v3, :cond_8

    .line 49
    .line 50
    iget-object v1, p0, Lmvd;->f:Ljava/lang/String;

    .line 51
    .line 52
    if-nez v1, :cond_1

    .line 53
    .line 54
    iget-object v1, p1, Lmvd;->f:Ljava/lang/String;

    .line 55
    .line 56
    if-nez v1, :cond_8

    .line 57
    .line 58
    goto :goto_1

    .line 59
    :cond_1
    iget-object v3, p1, Lmvd;->f:Ljava/lang/String;

    .line 60
    .line 61
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    move-result v1

    .line 65
    if-eqz v1, :cond_8

    .line 66
    .line 67
    :goto_1
    iget v1, p0, Lmvd;->g:I

    .line 68
    .line 69
    iget v3, p1, Lmvd;->g:I

    .line 70
    .line 71
    if-ne v1, v3, :cond_8

    .line 72
    .line 73
    iget v1, p0, Lmvd;->h:I

    .line 74
    .line 75
    iget v3, p1, Lmvd;->h:I

    .line 76
    .line 77
    if-ne v1, v3, :cond_8

    .line 78
    .line 79
    iget v1, p0, Lmvd;->i:I

    .line 80
    .line 81
    iget v3, p1, Lmvd;->i:I

    .line 82
    .line 83
    if-ne v1, v3, :cond_8

    .line 84
    .line 85
    iget-object v1, p0, Lmvd;->j:Lwze;

    .line 86
    .line 87
    iget-object v3, p1, Lmvd;->j:Lwze;

    .line 88
    .line 89
    invoke-static {v1, v3}, Lwcs;->X(Ljava/util/Map;Ljava/lang/Object;)Z

    .line 90
    .line 91
    .line 92
    move-result v1

    .line 93
    if-eqz v1, :cond_8

    .line 94
    .line 95
    iget-object v1, p0, Lmvd;->k:Lmtu;

    .line 96
    .line 97
    if-nez v1, :cond_2

    .line 98
    .line 99
    iget-object v1, p1, Lmvd;->k:Lmtu;

    .line 100
    .line 101
    if-nez v1, :cond_8

    .line 102
    .line 103
    goto :goto_2

    .line 104
    :cond_2
    iget-object v3, p1, Lmvd;->k:Lmtu;

    .line 105
    .line 106
    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 107
    .line 108
    .line 109
    move-result v1

    .line 110
    if-eqz v1, :cond_8

    .line 111
    .line 112
    :goto_2
    iget-object v1, p0, Lmvd;->l:Lmvb;

    .line 113
    .line 114
    if-nez v1, :cond_3

    .line 115
    .line 116
    iget-object v1, p1, Lmvd;->l:Lmvb;

    .line 117
    .line 118
    if-nez v1, :cond_8

    .line 119
    .line 120
    goto :goto_3

    .line 121
    :cond_3
    iget-object v3, p1, Lmvd;->l:Lmvb;

    .line 122
    .line 123
    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 124
    .line 125
    .line 126
    move-result v1

    .line 127
    if-eqz v1, :cond_8

    .line 128
    .line 129
    :goto_3
    iget-object v1, p0, Lmvd;->m:Lmva;

    .line 130
    .line 131
    if-nez v1, :cond_4

    .line 132
    .line 133
    iget-object v1, p1, Lmvd;->m:Lmva;

    .line 134
    .line 135
    if-nez v1, :cond_8

    .line 136
    .line 137
    goto :goto_4

    .line 138
    :cond_4
    iget-object v3, p1, Lmvd;->m:Lmva;

    .line 139
    .line 140
    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 141
    .line 142
    .line 143
    move-result v1

    .line 144
    if-eqz v1, :cond_8

    .line 145
    .line 146
    :goto_4
    iget-object v1, p0, Lmvd;->n:Lmvc;

    .line 147
    .line 148
    if-nez v1, :cond_5

    .line 149
    .line 150
    iget-object v1, p1, Lmvd;->n:Lmvc;

    .line 151
    .line 152
    if-nez v1, :cond_8

    .line 153
    .line 154
    goto :goto_5

    .line 155
    :cond_5
    iget-object v3, p1, Lmvd;->n:Lmvc;

    .line 156
    .line 157
    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 158
    .line 159
    .line 160
    move-result v1

    .line 161
    if-eqz v1, :cond_8

    .line 162
    .line 163
    :goto_5
    iget-object v1, p0, Lmvd;->o:Lmuz;

    .line 164
    .line 165
    if-nez v1, :cond_6

    .line 166
    .line 167
    iget-object v1, p1, Lmvd;->o:Lmuz;

    .line 168
    .line 169
    if-nez v1, :cond_8

    .line 170
    .line 171
    goto :goto_6

    .line 172
    :cond_6
    iget-object v3, p1, Lmvd;->o:Lmuz;

    .line 173
    .line 174
    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 175
    .line 176
    .line 177
    move-result v1

    .line 178
    if-eqz v1, :cond_8

    .line 179
    .line 180
    :goto_6
    iget-object v1, p0, Lmvd;->p:Lmux;

    .line 181
    .line 182
    if-nez v1, :cond_7

    .line 183
    .line 184
    iget-object v1, p1, Lmvd;->p:Lmux;

    .line 185
    .line 186
    if-nez v1, :cond_8

    .line 187
    .line 188
    goto :goto_7

    .line 189
    :cond_7
    iget-object v3, p1, Lmvd;->p:Lmux;

    .line 190
    .line 191
    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 192
    .line 193
    .line 194
    move-result v1

    .line 195
    if-eqz v1, :cond_8

    .line 196
    .line 197
    :goto_7
    iget-object v1, p0, Lmvd;->q:Lwyx;

    .line 198
    .line 199
    iget-object v3, p1, Lmvd;->q:Lwyx;

    .line 200
    .line 201
    invoke-static {v1, v3}, Lwcs;->ae(Ljava/util/List;Ljava/lang/Object;)Z

    .line 202
    .line 203
    .line 204
    move-result v1

    .line 205
    if-eqz v1, :cond_8

    .line 206
    .line 207
    iget-object v1, p0, Lmvd;->r:Lwze;

    .line 208
    .line 209
    iget-object v3, p1, Lmvd;->r:Lwze;

    .line 210
    .line 211
    invoke-static {v1, v3}, Lwcs;->X(Ljava/util/Map;Ljava/lang/Object;)Z

    .line 212
    .line 213
    .line 214
    move-result v1

    .line 215
    if-eqz v1, :cond_8

    .line 216
    .line 217
    iget p0, p0, Lmvd;->s:I

    .line 218
    .line 219
    iget p1, p1, Lmvd;->s:I

    .line 220
    .line 221
    if-eq p0, p1, :cond_9

    .line 222
    .line 223
    :cond_8
    move v0, v2

    .line 224
    :cond_9
    return v0
.end method

.method public final f(Lmvg;)Ljava/lang/Integer;
    .locals 1

    .line 1
    const-string v0, "holder_specific_layout"

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lmvd;->g(Ljava/lang/String;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    instance-of v0, p0, Ljava/util/Map;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    check-cast p0, Ljava/util/Map;

    .line 12
    .line 13
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    check-cast p0, Ljava/lang/Integer;

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const/4 p0, 0x0

    .line 21
    :goto_0
    return-object p0
.end method

.method public final g(Ljava/lang/String;)Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lmvd;->r:Lwze;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return-object p0
.end method

.method public final h(Landroid/content/Context;)Ljava/lang/String;
    .locals 1

    .line 1
    iget v0, p0, Lmvd;->e:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object p0, p0, Lmvd;->f:Ljava/lang/String;

    .line 11
    .line 12
    :goto_0
    return-object p0
.end method

.method public final hashCode()I
    .locals 5

    .line 1
    iget-object v0, p0, Lmvd;->b:Ljava/lang/String;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/String;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const v1, 0xf4243

    .line 8
    .line 9
    .line 10
    xor-int/2addr v0, v1

    .line 11
    iget-object v2, p0, Lmvd;->d:Landroid/graphics/drawable/Icon;

    .line 12
    .line 13
    const/4 v3, 0x0

    .line 14
    if-nez v2, :cond_0

    .line 15
    .line 16
    move v2, v3

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    invoke-virtual {v2}, Ljava/lang/Object;->hashCode()I

    .line 19
    .line 20
    .line 21
    move-result v2

    .line 22
    :goto_0
    iget v4, p0, Lmvd;->c:I

    .line 23
    .line 24
    mul-int/2addr v0, v1

    .line 25
    xor-int/2addr v0, v4

    .line 26
    mul-int/2addr v0, v1

    .line 27
    xor-int/2addr v0, v2

    .line 28
    mul-int/2addr v0, v1

    .line 29
    iget v2, p0, Lmvd;->e:I

    .line 30
    .line 31
    xor-int/2addr v0, v2

    .line 32
    mul-int/2addr v0, v1

    .line 33
    iget-object v2, p0, Lmvd;->f:Ljava/lang/String;

    .line 34
    .line 35
    if-nez v2, :cond_1

    .line 36
    .line 37
    move v2, v3

    .line 38
    goto :goto_1

    .line 39
    :cond_1
    invoke-virtual {v2}, Ljava/lang/String;->hashCode()I

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    :goto_1
    xor-int/2addr v0, v2

    .line 44
    mul-int/2addr v0, v1

    .line 45
    iget v2, p0, Lmvd;->g:I

    .line 46
    .line 47
    xor-int/2addr v0, v2

    .line 48
    const v2, -0x2aff6277

    .line 49
    .line 50
    .line 51
    mul-int/2addr v0, v2

    .line 52
    iget v2, p0, Lmvd;->h:I

    .line 53
    .line 54
    xor-int/2addr v0, v2

    .line 55
    mul-int/2addr v0, v1

    .line 56
    iget v2, p0, Lmvd;->i:I

    .line 57
    .line 58
    xor-int/2addr v0, v2

    .line 59
    mul-int/2addr v0, v1

    .line 60
    iget-object v2, p0, Lmvd;->j:Lwze;

    .line 61
    .line 62
    invoke-virtual {v2}, Lwze;->hashCode()I

    .line 63
    .line 64
    .line 65
    move-result v2

    .line 66
    xor-int/2addr v0, v2

    .line 67
    mul-int/2addr v0, v1

    .line 68
    iget-object v2, p0, Lmvd;->k:Lmtu;

    .line 69
    .line 70
    if-nez v2, :cond_2

    .line 71
    .line 72
    move v2, v3

    .line 73
    goto :goto_2

    .line 74
    :cond_2
    invoke-virtual {v2}, Ljava/lang/Object;->hashCode()I

    .line 75
    .line 76
    .line 77
    move-result v2

    .line 78
    :goto_2
    xor-int/2addr v0, v2

    .line 79
    mul-int/2addr v0, v1

    .line 80
    iget-object v2, p0, Lmvd;->l:Lmvb;

    .line 81
    .line 82
    if-nez v2, :cond_3

    .line 83
    .line 84
    move v2, v3

    .line 85
    goto :goto_3

    .line 86
    :cond_3
    invoke-virtual {v2}, Ljava/lang/Object;->hashCode()I

    .line 87
    .line 88
    .line 89
    move-result v2

    .line 90
    :goto_3
    xor-int/2addr v0, v2

    .line 91
    mul-int/2addr v0, v1

    .line 92
    iget-object v2, p0, Lmvd;->m:Lmva;

    .line 93
    .line 94
    if-nez v2, :cond_4

    .line 95
    .line 96
    move v2, v3

    .line 97
    goto :goto_4

    .line 98
    :cond_4
    invoke-virtual {v2}, Ljava/lang/Object;->hashCode()I

    .line 99
    .line 100
    .line 101
    move-result v2

    .line 102
    :goto_4
    xor-int/2addr v0, v2

    .line 103
    mul-int/2addr v0, v1

    .line 104
    iget-object v2, p0, Lmvd;->n:Lmvc;

    .line 105
    .line 106
    if-nez v2, :cond_5

    .line 107
    .line 108
    move v2, v3

    .line 109
    goto :goto_5

    .line 110
    :cond_5
    invoke-virtual {v2}, Ljava/lang/Object;->hashCode()I

    .line 111
    .line 112
    .line 113
    move-result v2

    .line 114
    :goto_5
    xor-int/2addr v0, v2

    .line 115
    mul-int/2addr v0, v1

    .line 116
    iget-object v2, p0, Lmvd;->o:Lmuz;

    .line 117
    .line 118
    if-nez v2, :cond_6

    .line 119
    .line 120
    move v2, v3

    .line 121
    goto :goto_6

    .line 122
    :cond_6
    invoke-virtual {v2}, Ljava/lang/Object;->hashCode()I

    .line 123
    .line 124
    .line 125
    move-result v2

    .line 126
    :goto_6
    xor-int/2addr v0, v2

    .line 127
    mul-int/2addr v0, v1

    .line 128
    iget-object v2, p0, Lmvd;->p:Lmux;

    .line 129
    .line 130
    if-eqz v2, :cond_7

    .line 131
    .line 132
    invoke-virtual {v2}, Ljava/lang/Object;->hashCode()I

    .line 133
    .line 134
    .line 135
    move-result v3

    .line 136
    :cond_7
    xor-int/2addr v0, v3

    .line 137
    mul-int/2addr v0, v1

    .line 138
    iget-object v2, p0, Lmvd;->q:Lwyx;

    .line 139
    .line 140
    invoke-virtual {v2}, Lwyx;->hashCode()I

    .line 141
    .line 142
    .line 143
    move-result v2

    .line 144
    xor-int/2addr v0, v2

    .line 145
    mul-int/2addr v0, v1

    .line 146
    iget-object v2, p0, Lmvd;->r:Lwze;

    .line 147
    .line 148
    invoke-virtual {v2}, Lwze;->hashCode()I

    .line 149
    .line 150
    .line 151
    move-result v2

    .line 152
    xor-int/2addr v0, v2

    .line 153
    mul-int/2addr v0, v1

    .line 154
    iget p0, p0, Lmvd;->s:I

    .line 155
    .line 156
    xor-int/2addr v0, p0

    .line 157
    return v0
.end method

.method public final i(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lmvd;->p:Lmux;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0, p1}, Lmux;->a(Z)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final j(Landroid/view/View;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lmvd;->a:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    if-ne v0, p1, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lmvd;->o:Lmuz;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    if-eqz p1, :cond_0

    .line 12
    .line 13
    invoke-interface {p0, p1}, Lmuz;->c(Landroid/view/View;)V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final k(Landroid/view/View;Z)V
    .locals 1

    .line 1
    iget-object v0, p0, Lmvd;->a:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    if-ne v0, p1, :cond_1

    .line 6
    .line 7
    if-eqz p2, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Lmvd;->j(Landroid/view/View;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    const/4 p2, 0x0

    .line 13
    iput-object p2, p0, Lmvd;->a:Landroid/view/View;

    .line 14
    .line 15
    iget-object p0, p0, Lmvd;->m:Lmva;

    .line 16
    .line 17
    if-eqz p0, :cond_1

    .line 18
    .line 19
    if-eqz p1, :cond_1

    .line 20
    .line 21
    invoke-interface {p0, p1}, Lmva;->a(Landroid/view/View;)V

    .line 22
    .line 23
    .line 24
    :cond_1
    return-void
.end method

.method public final l(Lmvg;Landroid/view/View;Z)V
    .locals 2

    .line 1
    iget-object v0, p0, Lmvd;->a:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lmvd;->m:Lmva;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    invoke-interface {v1, v0}, Lmva;->a(Landroid/view/View;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    iput-object p2, p0, Lmvd;->a:Landroid/view/View;

    .line 13
    .line 14
    iget-object v0, p0, Lmvd;->l:Lmvb;

    .line 15
    .line 16
    if-eqz v0, :cond_1

    .line 17
    .line 18
    invoke-interface {v0, p2}, Lmvb;->a(Landroid/view/View;)V

    .line 19
    .line 20
    .line 21
    :cond_1
    if-eqz p3, :cond_2

    .line 22
    .line 23
    invoke-virtual {p0, p1, p2}, Lmvd;->m(Lmvg;Landroid/view/View;)V

    .line 24
    .line 25
    .line 26
    :cond_2
    return-void
.end method

.method public final m(Lmvg;Landroid/view/View;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lmvd;->a:Landroid/view/View;

    .line 2
    .line 3
    if-ne v0, p2, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lmvd;->n:Lmvc;

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-interface {p0, p1, p2}, Lmvc;->a(Lmvg;Landroid/view/View;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final n(Lqdz;)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lmvd;->e(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method

.method public final o()Z
    .locals 2

    .line 1
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 2
    .line 3
    const-string v1, "default"

    .line 4
    .line 5
    invoke-virtual {p0, v1}, Lmvd;->g(Ljava/lang/String;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {v0, p0}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method public final p()Z
    .locals 2

    .line 1
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 2
    .line 3
    const-string v1, "disabled"

    .line 4
    .line 5
    invoke-virtual {p0, v1}, Lmvd;->g(Ljava/lang/String;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {v0, p0}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method public final q()Z
    .locals 2

    .line 1
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 2
    .line 3
    const-string v1, "enable_expand_icon"

    .line 4
    .line 5
    invoke-virtual {p0, v1}, Lmvd;->g(Ljava/lang/String;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {v0, p0}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lmvd;->b:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method
