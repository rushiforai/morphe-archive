.class public final Lara;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Ljava/util/Set;

.field private static final b:Ljava/util/Set;

.field private static final c:Ljava/util/Set;

.field private static final d:Ljava/util/Set;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    sget-object v0, Lapm;->d:Lapm;

    .line 2
    .line 3
    sget-object v1, Lapm;->e:Lapm;

    .line 4
    .line 5
    sget-object v2, Lapm;->f:Lapm;

    .line 6
    .line 7
    sget-object v3, Lapm;->g:Lapm;

    .line 8
    .line 9
    invoke-static {v0, v1, v2, v3}, Ljava/util/EnumSet;->of(Ljava/lang/Enum;Ljava/lang/Enum;Ljava/lang/Enum;Ljava/lang/Enum;)Ljava/util/EnumSet;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableSet(Ljava/util/Set;)Ljava/util/Set;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Lara;->a:Ljava/util/Set;

    .line 18
    .line 19
    sget-object v0, Lapn;->d:Lapn;

    .line 20
    .line 21
    sget-object v1, Lapn;->a:Lapn;

    .line 22
    .line 23
    invoke-static {v0, v1}, Ljava/util/EnumSet;->of(Ljava/lang/Enum;Ljava/lang/Enum;)Ljava/util/EnumSet;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableSet(Ljava/util/Set;)Ljava/util/Set;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    sput-object v0, Lara;->b:Ljava/util/Set;

    .line 32
    .line 33
    sget-object v0, Lapl;->e:Lapl;

    .line 34
    .line 35
    sget-object v1, Lapl;->d:Lapl;

    .line 36
    .line 37
    sget-object v2, Lapl;->a:Lapl;

    .line 38
    .line 39
    invoke-static {v0, v1, v2}, Ljava/util/EnumSet;->of(Ljava/lang/Enum;Ljava/lang/Enum;Ljava/lang/Enum;)Ljava/util/EnumSet;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableSet(Ljava/util/Set;)Ljava/util/Set;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    sput-object v0, Lara;->c:Ljava/util/Set;

    .line 48
    .line 49
    invoke-static {v0}, Ljava/util/EnumSet;->copyOf(Ljava/util/Collection;)Ljava/util/EnumSet;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    sget-object v1, Lapl;->d:Lapl;

    .line 54
    .line 55
    invoke-virtual {v0, v1}, Ljava/util/EnumSet;->remove(Ljava/lang/Object;)Z

    .line 56
    .line 57
    .line 58
    sget-object v1, Lapl;->a:Lapl;

    .line 59
    .line 60
    invoke-virtual {v0, v1}, Ljava/util/EnumSet;->remove(Ljava/lang/Object;)Z

    .line 61
    .line 62
    .line 63
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableSet(Ljava/util/Set;)Ljava/util/Set;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    sput-object v0, Lara;->d:Ljava/util/Set;

    .line 68
    .line 69
    return-void
.end method

.method public static a(Lapp;Z)Z
    .locals 13

    .line 1
    sget-object v0, Landroid/hardware/camera2/CaptureResult;->CONTROL_AF_MODE:Landroid/hardware/camera2/CaptureResult$Key;

    .line 2
    .line 3
    const-string v1, "CONTROL_AF_MODE"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    move-object v1, p0

    .line 9
    check-cast v1, Lqe;

    .line 10
    .line 11
    iget-object v1, v1, Lqe;->a:Laae;

    .line 12
    .line 13
    invoke-interface {v1, v0}, Laae;->b(Landroid/hardware/camera2/CaptureResult$Key;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Ljava/lang/Integer;

    .line 18
    .line 19
    const-string v2, "CXCP"

    .line 20
    .line 21
    const/4 v3, 0x5

    .line 22
    const/4 v4, 0x0

    .line 23
    const/4 v5, 0x4

    .line 24
    const/4 v6, 0x2

    .line 25
    const/4 v7, 0x3

    .line 26
    const/4 v8, 0x1

    .line 27
    if-eqz v0, :cond_0

    .line 28
    .line 29
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 30
    .line 31
    .line 32
    move-result v9

    .line 33
    if-eqz v9, :cond_1

    .line 34
    .line 35
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 36
    .line 37
    .line 38
    move-result v9

    .line 39
    if-eq v9, v3, :cond_1

    .line 40
    .line 41
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 42
    .line 43
    .line 44
    move-result v9

    .line 45
    if-eq v9, v8, :cond_0

    .line 46
    .line 47
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 48
    .line 49
    .line 50
    move-result v9

    .line 51
    if-eq v9, v6, :cond_0

    .line 52
    .line 53
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 54
    .line 55
    .line 56
    move-result v9

    .line 57
    if-eq v9, v5, :cond_0

    .line 58
    .line 59
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 60
    .line 61
    .line 62
    move-result v0

    .line 63
    if-eq v0, v7, :cond_0

    .line 64
    .line 65
    invoke-static {v2, v7}, Lamq;->f(Ljava/lang/String;I)Z

    .line 66
    .line 67
    .line 68
    move-result v0

    .line 69
    if-eqz v0, :cond_0

    .line 70
    .line 71
    invoke-interface {v1}, Laae;->a()J

    .line 72
    .line 73
    .line 74
    move-result-wide v9

    .line 75
    invoke-static {v9, v10}, Lajt;->a(J)Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    :cond_0
    sget-object v0, Lara;->a:Ljava/util/Set;

    .line 79
    .line 80
    invoke-interface {p0}, Lapp;->d()Lapm;

    .line 81
    .line 82
    .line 83
    move-result-object v9

    .line 84
    invoke-interface {v0, v9}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 85
    .line 86
    .line 87
    move-result v0

    .line 88
    if-eqz v0, :cond_2

    .line 89
    .line 90
    :cond_1
    move v0, v8

    .line 91
    goto :goto_0

    .line 92
    :cond_2
    move v0, v4

    .line 93
    :goto_0
    sget-object v9, Landroid/hardware/camera2/CaptureResult;->CONTROL_AE_MODE:Landroid/hardware/camera2/CaptureResult$Key;

    .line 94
    .line 95
    const-string v10, "CONTROL_AE_MODE"

    .line 96
    .line 97
    invoke-static {v9, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 98
    .line 99
    .line 100
    invoke-interface {v1, v9}, Laae;->b(Landroid/hardware/camera2/CaptureResult$Key;)Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v9

    .line 104
    check-cast v9, Ljava/lang/Integer;

    .line 105
    .line 106
    const/4 v10, 0x6

    .line 107
    if-eqz v9, :cond_8

    .line 108
    .line 109
    invoke-virtual {v9}, Ljava/lang/Integer;->intValue()I

    .line 110
    .line 111
    .line 112
    move-result v11

    .line 113
    if-nez v11, :cond_3

    .line 114
    .line 115
    move v9, v6

    .line 116
    goto :goto_1

    .line 117
    :cond_3
    invoke-virtual {v9}, Ljava/lang/Integer;->intValue()I

    .line 118
    .line 119
    .line 120
    move-result v11

    .line 121
    if-ne v11, v8, :cond_4

    .line 122
    .line 123
    move v9, v7

    .line 124
    goto :goto_1

    .line 125
    :cond_4
    invoke-virtual {v9}, Ljava/lang/Integer;->intValue()I

    .line 126
    .line 127
    .line 128
    move-result v11

    .line 129
    if-ne v11, v6, :cond_5

    .line 130
    .line 131
    move v9, v5

    .line 132
    goto :goto_1

    .line 133
    :cond_5
    invoke-virtual {v9}, Ljava/lang/Integer;->intValue()I

    .line 134
    .line 135
    .line 136
    move-result v11

    .line 137
    if-ne v11, v7, :cond_6

    .line 138
    .line 139
    move v9, v3

    .line 140
    goto :goto_1

    .line 141
    :cond_6
    invoke-virtual {v9}, Ljava/lang/Integer;->intValue()I

    .line 142
    .line 143
    .line 144
    move-result v9

    .line 145
    if-ne v9, v5, :cond_7

    .line 146
    .line 147
    move v9, v10

    .line 148
    goto :goto_1

    .line 149
    :cond_7
    invoke-static {v2, v7}, Lamq;->f(Ljava/lang/String;I)Z

    .line 150
    .line 151
    .line 152
    move-result v9

    .line 153
    if-eqz v9, :cond_8

    .line 154
    .line 155
    invoke-interface {v1}, Laae;->a()J

    .line 156
    .line 157
    .line 158
    move-result-wide v11

    .line 159
    invoke-static {v11, v12}, Lajt;->a(J)Ljava/lang/String;

    .line 160
    .line 161
    .line 162
    :cond_8
    move v9, v8

    .line 163
    :goto_1
    if-eqz p1, :cond_9

    .line 164
    .line 165
    if-eq v9, v6, :cond_9

    .line 166
    .line 167
    sget-object p1, Lara;->d:Ljava/util/Set;

    .line 168
    .line 169
    invoke-interface {p0}, Lapp;->c()Lapl;

    .line 170
    .line 171
    .line 172
    move-result-object v9

    .line 173
    invoke-interface {p1, v9}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 174
    .line 175
    .line 176
    move-result p1

    .line 177
    if-nez p1, :cond_9

    .line 178
    .line 179
    move p1, v4

    .line 180
    goto :goto_2

    .line 181
    :cond_9
    move p1, v8

    .line 182
    :goto_2
    sget-object v9, Landroid/hardware/camera2/CaptureResult;->CONTROL_AWB_MODE:Landroid/hardware/camera2/CaptureResult$Key;

    .line 183
    .line 184
    const-string v11, "CONTROL_AWB_MODE"

    .line 185
    .line 186
    invoke-static {v9, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 187
    .line 188
    .line 189
    invoke-interface {v1, v9}, Laae;->b(Landroid/hardware/camera2/CaptureResult$Key;)Ljava/lang/Object;

    .line 190
    .line 191
    .line 192
    move-result-object v9

    .line 193
    check-cast v9, Ljava/lang/Integer;

    .line 194
    .line 195
    if-eqz v9, :cond_a

    .line 196
    .line 197
    invoke-virtual {v9}, Ljava/lang/Integer;->intValue()I

    .line 198
    .line 199
    .line 200
    move-result v11

    .line 201
    if-eqz v11, :cond_b

    .line 202
    .line 203
    invoke-virtual {v9}, Ljava/lang/Integer;->intValue()I

    .line 204
    .line 205
    .line 206
    move-result v11

    .line 207
    if-eq v11, v8, :cond_a

    .line 208
    .line 209
    invoke-virtual {v9}, Ljava/lang/Integer;->intValue()I

    .line 210
    .line 211
    .line 212
    move-result v11

    .line 213
    if-eq v11, v6, :cond_a

    .line 214
    .line 215
    invoke-virtual {v9}, Ljava/lang/Integer;->intValue()I

    .line 216
    .line 217
    .line 218
    move-result v6

    .line 219
    if-eq v6, v7, :cond_a

    .line 220
    .line 221
    invoke-virtual {v9}, Ljava/lang/Integer;->intValue()I

    .line 222
    .line 223
    .line 224
    move-result v6

    .line 225
    if-eq v6, v5, :cond_a

    .line 226
    .line 227
    invoke-virtual {v9}, Ljava/lang/Integer;->intValue()I

    .line 228
    .line 229
    .line 230
    move-result v5

    .line 231
    if-eq v5, v3, :cond_a

    .line 232
    .line 233
    invoke-virtual {v9}, Ljava/lang/Integer;->intValue()I

    .line 234
    .line 235
    .line 236
    move-result v3

    .line 237
    if-eq v3, v10, :cond_a

    .line 238
    .line 239
    invoke-virtual {v9}, Ljava/lang/Integer;->intValue()I

    .line 240
    .line 241
    .line 242
    move-result v3

    .line 243
    const/4 v5, 0x7

    .line 244
    if-eq v3, v5, :cond_a

    .line 245
    .line 246
    invoke-virtual {v9}, Ljava/lang/Integer;->intValue()I

    .line 247
    .line 248
    .line 249
    move-result v3

    .line 250
    const/16 v5, 0x8

    .line 251
    .line 252
    if-eq v3, v5, :cond_a

    .line 253
    .line 254
    invoke-static {v2, v7}, Lamq;->f(Ljava/lang/String;I)Z

    .line 255
    .line 256
    .line 257
    move-result v2

    .line 258
    if-eqz v2, :cond_a

    .line 259
    .line 260
    invoke-interface {v1}, Laae;->a()J

    .line 261
    .line 262
    .line 263
    move-result-wide v1

    .line 264
    invoke-static {v1, v2}, Lajt;->a(J)Ljava/lang/String;

    .line 265
    .line 266
    .line 267
    :cond_a
    sget-object v1, Lara;->b:Ljava/util/Set;

    .line 268
    .line 269
    invoke-interface {p0}, Lapp;->e()Lapn;

    .line 270
    .line 271
    .line 272
    move-result-object v2

    .line 273
    invoke-interface {v1, v2}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 274
    .line 275
    .line 276
    move-result v1

    .line 277
    if-eqz v1, :cond_c

    .line 278
    .line 279
    :cond_b
    move v1, v8

    .line 280
    goto :goto_3

    .line 281
    :cond_c
    move v1, v4

    .line 282
    :goto_3
    invoke-interface {p0}, Lapp;->c()Lapl;

    .line 283
    .line 284
    .line 285
    move-result-object v2

    .line 286
    invoke-static {v2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 287
    .line 288
    .line 289
    invoke-interface {p0}, Lapp;->d()Lapm;

    .line 290
    .line 291
    .line 292
    move-result-object v2

    .line 293
    invoke-static {v2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 294
    .line 295
    .line 296
    invoke-interface {p0}, Lapp;->e()Lapn;

    .line 297
    .line 298
    .line 299
    move-result-object p0

    .line 300
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 301
    .line 302
    .line 303
    const-string p0, "ConvergenceUtils"

    .line 304
    .line 305
    invoke-static {p0, v7}, Lamq;->f(Ljava/lang/String;I)Z

    .line 306
    .line 307
    .line 308
    if-eqz v0, :cond_d

    .line 309
    .line 310
    if-eqz p1, :cond_d

    .line 311
    .line 312
    if-eqz v1, :cond_d

    .line 313
    .line 314
    move v4, v8

    .line 315
    :cond_d
    return v4
.end method
