.class public final synthetic Lutn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Luti;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Lutn;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lutn;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lutl;I)V
    .locals 0

    .line 1
    iput p2, p0, Lutn;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lutn;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(Laawz;)Z
    .locals 10

    .line 1
    iget v0, p0, Lutn;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    const/4 v1, 0x2

    .line 6
    const/4 v2, 0x1

    .line 7
    if-eq v0, v2, :cond_3

    .line 8
    .line 9
    sget-object v0, Lutc;->a:Lutc;

    .line 10
    .line 11
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iget-object p0, p0, Lutn;->a:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast p0, Lutq;

    .line 18
    .line 19
    iget-object v3, p0, Lutq;->a:Lactd;

    .line 20
    .line 21
    check-cast v3, Luwm;

    .line 22
    .line 23
    invoke-virtual {v3}, Luwm;->a()Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object v4

    .line 27
    if-eqz v4, :cond_0

    .line 28
    .line 29
    invoke-virtual {v3}, Luwm;->a()Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object v3

    .line 33
    invoke-virtual {v0}, Laawz;->O()V

    .line 34
    .line 35
    .line 36
    iget-object v4, v0, Laawz;->b:Laaxe;

    .line 37
    .line 38
    check-cast v4, Lutc;

    .line 39
    .line 40
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    iget v5, v4, Lutc;->b:I

    .line 44
    .line 45
    or-int/2addr v5, v2

    .line 46
    iput v5, v4, Lutc;->b:I

    .line 47
    .line 48
    iput-object v3, v4, Lutc;->c:Ljava/lang/String;

    .line 49
    .line 50
    :cond_0
    iget-object v3, p0, Lutq;->b:Lactd;

    .line 51
    .line 52
    check-cast v3, Luwl;

    .line 53
    .line 54
    invoke-virtual {v3}, Luwl;->a()Ljava/lang/Integer;

    .line 55
    .line 56
    .line 57
    move-result-object v4

    .line 58
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 59
    .line 60
    .line 61
    move-result v4

    .line 62
    if-lez v4, :cond_1

    .line 63
    .line 64
    invoke-virtual {v3}, Luwl;->a()Ljava/lang/Integer;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 69
    .line 70
    .line 71
    move-result v3

    .line 72
    invoke-virtual {v0}, Laawz;->O()V

    .line 73
    .line 74
    .line 75
    iget-object v4, v0, Laawz;->b:Laaxe;

    .line 76
    .line 77
    check-cast v4, Lutc;

    .line 78
    .line 79
    iget v5, v4, Lutc;->b:I

    .line 80
    .line 81
    or-int/2addr v5, v1

    .line 82
    iput v5, v4, Lutc;->b:I

    .line 83
    .line 84
    iput v3, v4, Lutc;->d:I

    .line 85
    .line 86
    :cond_1
    iget-object p0, p0, Lutq;->c:Lactd;

    .line 87
    .line 88
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v1

    .line 92
    check-cast v1, Ljava/lang/Integer;

    .line 93
    .line 94
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 95
    .line 96
    .line 97
    move-result v1

    .line 98
    const/4 v3, 0x4

    .line 99
    if-lez v1, :cond_2

    .line 100
    .line 101
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    check-cast p0, Ljava/lang/Integer;

    .line 106
    .line 107
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 108
    .line 109
    .line 110
    move-result p0

    .line 111
    invoke-virtual {v0}, Laawz;->O()V

    .line 112
    .line 113
    .line 114
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 115
    .line 116
    check-cast v1, Lutc;

    .line 117
    .line 118
    iget v4, v1, Lutc;->b:I

    .line 119
    .line 120
    or-int/2addr v4, v3

    .line 121
    iput v4, v1, Lutc;->b:I

    .line 122
    .line 123
    iput p0, v1, Lutc;->e:I

    .line 124
    .line 125
    :cond_2
    sget p0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 126
    .line 127
    invoke-virtual {v0}, Laawz;->O()V

    .line 128
    .line 129
    .line 130
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 131
    .line 132
    check-cast v1, Lutc;

    .line 133
    .line 134
    iget v4, v1, Lutc;->b:I

    .line 135
    .line 136
    or-int/lit8 v4, v4, 0x8

    .line 137
    .line 138
    iput v4, v1, Lutc;->b:I

    .line 139
    .line 140
    iput p0, v1, Lutc;->f:I

    .line 141
    .line 142
    sget-object p0, Lusz;->a:Lusz;

    .line 143
    .line 144
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    invoke-virtual {p0}, Laawz;->O()V

    .line 149
    .line 150
    .line 151
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 152
    .line 153
    check-cast v1, Lusz;

    .line 154
    .line 155
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 156
    .line 157
    .line 158
    move-result-object v0

    .line 159
    check-cast v0, Lutc;

    .line 160
    .line 161
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 162
    .line 163
    .line 164
    iput-object v0, v1, Lusz;->c:Ljava/lang/Object;

    .line 165
    .line 166
    iput v3, v1, Lusz;->b:I

    .line 167
    .line 168
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 169
    .line 170
    .line 171
    move-result-object p0

    .line 172
    check-cast p0, Lusz;

    .line 173
    .line 174
    invoke-virtual {p1}, Laawz;->O()V

    .line 175
    .line 176
    .line 177
    iget-object p1, p1, Laawz;->b:Laaxe;

    .line 178
    .line 179
    check-cast p1, Lutd;

    .line 180
    .line 181
    sget-object v0, Lutd;->a:Lutd;

    .line 182
    .line 183
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 184
    .line 185
    .line 186
    invoke-virtual {p1}, Lutd;->b()V

    .line 187
    .line 188
    .line 189
    iget-object p1, p1, Lutd;->e:Laaxu;

    .line 190
    .line 191
    invoke-interface {p1, p0}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 192
    .line 193
    .line 194
    goto :goto_0

    .line 195
    :cond_3
    sget-object v0, Lusz;->a:Lusz;

    .line 196
    .line 197
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 198
    .line 199
    .line 200
    move-result-object v0

    .line 201
    sget-object v3, Luta;->a:Luta;

    .line 202
    .line 203
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 204
    .line 205
    .line 206
    move-result-object v3

    .line 207
    iget-object p0, p0, Lutn;->a:Ljava/lang/Object;

    .line 208
    .line 209
    invoke-static {}, Lk$$ExternalSyntheticApiModelOutline0;->m()J

    .line 210
    .line 211
    .line 212
    move-result-wide v4

    .line 213
    check-cast p0, Lutl;

    .line 214
    .line 215
    iget-object p0, p0, Lutl;->a:Lmph;

    .line 216
    .line 217
    invoke-interface {p0}, Lmph;->e()Lj$/time/Instant;

    .line 218
    .line 219
    .line 220
    move-result-object v6

    .line 221
    invoke-virtual {v6}, Lj$/time/Instant;->toEpochMilli()J

    .line 222
    .line 223
    .line 224
    move-result-wide v6

    .line 225
    invoke-interface {p0}, Lmph;->a()J

    .line 226
    .line 227
    .line 228
    move-result-wide v8

    .line 229
    sub-long/2addr v8, v4

    .line 230
    sub-long/2addr v6, v8

    .line 231
    invoke-static {v6, v7}, Labak;->b(J)Laazg;

    .line 232
    .line 233
    .line 234
    move-result-object p0

    .line 235
    invoke-virtual {v3}, Laawz;->O()V

    .line 236
    .line 237
    .line 238
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 239
    .line 240
    check-cast v4, Luta;

    .line 241
    .line 242
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 243
    .line 244
    .line 245
    iput-object p0, v4, Luta;->c:Laazg;

    .line 246
    .line 247
    iget p0, v4, Luta;->b:I

    .line 248
    .line 249
    or-int/2addr p0, v2

    .line 250
    iput p0, v4, Luta;->b:I

    .line 251
    .line 252
    invoke-virtual {v0}, Laawz;->O()V

    .line 253
    .line 254
    .line 255
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 256
    .line 257
    check-cast p0, Lusz;

    .line 258
    .line 259
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 260
    .line 261
    .line 262
    move-result-object v3

    .line 263
    check-cast v3, Luta;

    .line 264
    .line 265
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 266
    .line 267
    .line 268
    iput-object v3, p0, Lusz;->c:Ljava/lang/Object;

    .line 269
    .line 270
    iput v1, p0, Lusz;->b:I

    .line 271
    .line 272
    invoke-virtual {p1, v0}, Laawz;->bY(Laawz;)V

    .line 273
    .line 274
    .line 275
    goto :goto_0

    .line 276
    :cond_4
    iget-object p0, p0, Lutn;->a:Ljava/lang/Object;

    .line 277
    .line 278
    check-cast p0, Luto;

    .line 279
    .line 280
    iget-object p0, p0, Luto;->a:Labso;

    .line 281
    .line 282
    invoke-interface {p0}, Labso;->get()Ljava/lang/Object;

    .line 283
    .line 284
    .line 285
    move-result-object p0

    .line 286
    check-cast p0, Luxp;

    .line 287
    .line 288
    const/4 v2, 0x0

    .line 289
    :goto_0
    return v2
.end method
