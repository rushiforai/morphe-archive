.class public final Llqz;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:[Landroid/os/Bundle;


# instance fields
.field private final b:Lwsj;

.field private c:I

.field private d:Lj$/time/Instant;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    new-array v0, v0, [Landroid/os/Bundle;

    .line 3
    .line 4
    sput-object v0, Llqz;->a:[Landroid/os/Bundle;

    .line 5
    .line 6
    return-void
.end method

.method public constructor <init>(Lwsj;Lj$/time/Instant;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Llqz;->c:I

    .line 6
    .line 7
    sget-object v0, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 8
    .line 9
    iput-object p1, p0, Llqz;->b:Lwsj;

    .line 10
    .line 11
    iput-object p2, p0, Llqz;->d:Lj$/time/Instant;

    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final declared-synchronized a()Ljava/lang/String;
    .locals 10

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget v0, p0, Llqz;->c:I

    .line 3
    .line 4
    const/4 v1, 0x1

    .line 5
    add-int/2addr v0, v1

    .line 6
    iput v0, p0, Llqz;->c:I

    .line 7
    .line 8
    invoke-static {}, Labql;->n()Lj$/time/Instant;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    iget-object v2, p0, Llqz;->d:Lj$/time/Instant;

    .line 13
    .line 14
    iget v3, p0, Llqz;->c:I

    .line 15
    .line 16
    add-int/lit8 v3, v3, -0x1

    .line 17
    .line 18
    if-lez v3, :cond_0

    .line 19
    .line 20
    iget-object v3, p0, Llqz;->b:Lwsj;

    .line 21
    .line 22
    invoke-interface {v3}, Lwsj;->get()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v4

    .line 26
    check-cast v4, Lwxm;

    .line 27
    .line 28
    invoke-interface {v3}, Lwsj;->get()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v3

    .line 32
    check-cast v3, Lwxm;

    .line 33
    .line 34
    invoke-virtual {v3}, Lwxr;->size()I

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    new-array v3, v3, [Landroid/os/Bundle;

    .line 39
    .line 40
    invoke-virtual {v4, v3}, Lwxr;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v3

    .line 44
    check-cast v3, [Landroid/os/Bundle;

    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_0
    sget-object v3, Llqz;->a:[Landroid/os/Bundle;

    .line 48
    .line 49
    :goto_0
    iget v4, p0, Llqz;->c:I

    .line 50
    .line 51
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 52
    .line 53
    .line 54
    move-result-object v5

    .line 55
    new-instance v6, Landroid/os/Bundle;

    .line 56
    .line 57
    invoke-direct {v6}, Landroid/os/Bundle;-><init>()V

    .line 58
    .line 59
    .line 60
    const-string v7, "vs"

    .line 61
    .line 62
    invoke-virtual {v6, v7, v1}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 63
    .line 64
    .line 65
    if-eqz v0, :cond_1

    .line 66
    .line 67
    const-string v7, "stsc"

    .line 68
    .line 69
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 70
    .line 71
    .line 72
    move-result-wide v8

    .line 73
    invoke-virtual {v6, v7, v8, v9}, Landroid/os/Bundle;->putLong(Ljava/lang/String;J)V

    .line 74
    .line 75
    .line 76
    :cond_1
    if-eqz v2, :cond_2

    .line 77
    .line 78
    const-string v7, "stsp"

    .line 79
    .line 80
    invoke-virtual {v2}, Lj$/time/Instant;->toEpochMilli()J

    .line 81
    .line 82
    .line 83
    move-result-wide v8

    .line 84
    invoke-virtual {v6, v7, v8, v9}, Landroid/os/Bundle;->putLong(Ljava/lang/String;J)V

    .line 85
    .line 86
    .line 87
    :cond_2
    const-string v2, "cemp"

    .line 88
    .line 89
    const/4 v7, 0x0

    .line 90
    invoke-virtual {v6, v2, v7}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 91
    .line 92
    .line 93
    const-string v2, "cef"

    .line 94
    .line 95
    invoke-virtual {v6, v2, v7}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 96
    .line 97
    .line 98
    if-eqz v3, :cond_3

    .line 99
    .line 100
    const-string v2, "sei"

    .line 101
    .line 102
    invoke-virtual {v6, v2, v3}, Landroid/os/Bundle;->putParcelableArray(Ljava/lang/String;[Landroid/os/Parcelable;)V

    .line 103
    .line 104
    .line 105
    :cond_3
    const-string v2, "cempg"

    .line 106
    .line 107
    invoke-virtual {v6, v2, v7}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 108
    .line 109
    .line 110
    invoke-virtual {v5}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 111
    .line 112
    .line 113
    const-string v2, "cesg"

    .line 114
    .line 115
    invoke-virtual {v6, v2, v4}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 116
    .line 117
    .line 118
    const-string v2, "cefg"

    .line 119
    .line 120
    invoke-virtual {v6, v2, v7}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 121
    .line 122
    .line 123
    const-string v2, "stsc"

    .line 124
    .line 125
    invoke-static {v6, v2}, Lwov;->b(Landroid/os/Bundle;Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    const-string v2, "stsp"

    .line 129
    .line 130
    invoke-static {v6, v2}, Lwov;->b(Landroid/os/Bundle;Ljava/lang/String;)V

    .line 131
    .line 132
    .line 133
    const-string v2, "cemp"

    .line 134
    .line 135
    invoke-static {v6, v2}, Lwov;->a(Landroid/os/Bundle;Ljava/lang/String;)V

    .line 136
    .line 137
    .line 138
    const-string v2, "cef"

    .line 139
    .line 140
    invoke-static {v6, v2}, Lwov;->a(Landroid/os/Bundle;Ljava/lang/String;)V

    .line 141
    .line 142
    .line 143
    const-string v2, "sei"

    .line 144
    .line 145
    invoke-virtual {v6, v2}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 146
    .line 147
    .line 148
    move-result v3

    .line 149
    if-eqz v3, :cond_5

    .line 150
    .line 151
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 152
    .line 153
    const/16 v4, 0x21

    .line 154
    .line 155
    if-lt v3, v4, :cond_4

    .line 156
    .line 157
    const-class v3, Landroid/os/Bundle;

    .line 158
    .line 159
    invoke-static {v6, v2, v3}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Class;)[Ljava/lang/Object;

    .line 160
    .line 161
    .line 162
    move-result-object v2

    .line 163
    check-cast v2, [Landroid/os/Parcelable;

    .line 164
    .line 165
    goto :goto_1

    .line 166
    :cond_4
    invoke-virtual {v6, v2}, Landroid/os/Bundle;->getParcelableArray(Ljava/lang/String;)[Landroid/os/Parcelable;

    .line 167
    .line 168
    .line 169
    move-result-object v2

    .line 170
    :goto_1
    if-eqz v2, :cond_5

    .line 171
    .line 172
    array-length v2, v2

    .line 173
    invoke-static {v2}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 174
    .line 175
    .line 176
    :cond_5
    const-string v2, "cempg"

    .line 177
    .line 178
    invoke-static {v6, v2}, Lwov;->a(Landroid/os/Bundle;Ljava/lang/String;)V

    .line 179
    .line 180
    .line 181
    const-string v2, "cesg"

    .line 182
    .line 183
    invoke-static {v6, v2}, Lwov;->a(Landroid/os/Bundle;Ljava/lang/String;)V

    .line 184
    .line 185
    .line 186
    const-string v2, "cefg"

    .line 187
    .line 188
    invoke-static {v6, v2}, Lwov;->a(Landroid/os/Bundle;Ljava/lang/String;)V

    .line 189
    .line 190
    .line 191
    const-string v2, "e"

    .line 192
    .line 193
    invoke-virtual {v6, v2}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 194
    .line 195
    .line 196
    move-result v3

    .line 197
    if-eqz v3, :cond_6

    .line 198
    .line 199
    invoke-virtual {v6, v2}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 200
    .line 201
    .line 202
    :cond_6
    invoke-static {}, Landroid/os/Parcel;->obtain()Landroid/os/Parcel;

    .line 203
    .line 204
    .line 205
    move-result-object v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 206
    :try_start_1
    invoke-virtual {v2, v6}, Landroid/os/Parcel;->writeBundle(Landroid/os/Bundle;)V

    .line 207
    .line 208
    .line 209
    invoke-virtual {v2}, Landroid/os/Parcel;->marshall()[B

    .line 210
    .line 211
    .line 212
    move-result-object v3

    .line 213
    invoke-static {v3, v7}, Landroid/util/Base64;->encodeToString([BI)Ljava/lang/String;

    .line 214
    .line 215
    .line 216
    move-result-object v3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 217
    :try_start_2
    invoke-virtual {v2}, Landroid/os/Parcel;->recycle()V

    .line 218
    .line 219
    .line 220
    new-instance v2, Landroid/os/Bundle;

    .line 221
    .line 222
    invoke-direct {v2}, Landroid/os/Bundle;-><init>()V

    .line 223
    .line 224
    .line 225
    const-string v4, "t"

    .line 226
    .line 227
    const/4 v5, 0x2

    .line 228
    invoke-virtual {v2, v4, v5}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 229
    .line 230
    .line 231
    if-eqz v0, :cond_7

    .line 232
    .line 233
    const-string v4, "stp"

    .line 234
    .line 235
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 236
    .line 237
    .line 238
    move-result-wide v5

    .line 239
    invoke-virtual {v2, v4, v5, v6}, Landroid/os/Bundle;->putLong(Ljava/lang/String;J)V

    .line 240
    .line 241
    .line 242
    :cond_7
    const-string v4, "stp"

    .line 243
    .line 244
    invoke-virtual {v2, v4}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 245
    .line 246
    .line 247
    move-result v4

    .line 248
    if-eqz v4, :cond_8

    .line 249
    .line 250
    const-string v4, "stp"

    .line 251
    .line 252
    invoke-virtual {v2, v4}, Landroid/os/Bundle;->getLong(Ljava/lang/String;)J

    .line 253
    .line 254
    .line 255
    move-result-wide v4

    .line 256
    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 257
    .line 258
    .line 259
    move-result-object v4

    .line 260
    goto :goto_2

    .line 261
    :cond_8
    const-string v4, "<not set>"

    .line 262
    .line 263
    :goto_2
    invoke-virtual {v4}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 264
    .line 265
    .line 266
    const-string v4, "t"

    .line 267
    .line 268
    invoke-virtual {v2, v4}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 269
    .line 270
    .line 271
    move-result v4

    .line 272
    invoke-static {v4}, La;->at(I)I

    .line 273
    .line 274
    .line 275
    const-string v4, "em"

    .line 276
    .line 277
    invoke-virtual {v2, v4}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 278
    .line 279
    .line 280
    iget-object v4, p0, Llqz;->b:Lwsj;

    .line 281
    .line 282
    invoke-interface {v4}, Lwsj;->get()Ljava/lang/Object;

    .line 283
    .line 284
    .line 285
    move-result-object v4

    .line 286
    check-cast v4, Lwxm;

    .line 287
    .line 288
    iget v5, v4, Lwxm;->a:I

    .line 289
    .line 290
    invoke-virtual {v4}, Lwxr;->size()I

    .line 291
    .line 292
    .line 293
    move-result v6

    .line 294
    sub-int/2addr v5, v6

    .line 295
    if-nez v5, :cond_9

    .line 296
    .line 297
    invoke-virtual {v4}, Lwxw;->poll()Ljava/lang/Object;

    .line 298
    .line 299
    .line 300
    move-result-object v5

    .line 301
    check-cast v5, Landroid/os/Bundle;

    .line 302
    .line 303
    if-eqz v5, :cond_9

    .line 304
    .line 305
    const-string v6, "t"

    .line 306
    .line 307
    invoke-virtual {v5, v6}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 308
    .line 309
    .line 310
    move-result v6

    .line 311
    if-ne v6, v1, :cond_9

    .line 312
    .line 313
    const-string v1, "em"

    .line 314
    .line 315
    const-class v6, Landroid/view/MotionEvent;

    .line 316
    .line 317
    invoke-static {v5, v1, v6}, Lbon;->t(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 318
    .line 319
    .line 320
    move-result-object v1

    .line 321
    check-cast v1, Landroid/view/MotionEvent;

    .line 322
    .line 323
    if-eqz v1, :cond_9

    .line 324
    .line 325
    invoke-virtual {v1}, Landroid/view/MotionEvent;->recycle()V

    .line 326
    .line 327
    .line 328
    :cond_9
    invoke-virtual {v4, v2}, Lwxr;->add(Ljava/lang/Object;)Z

    .line 329
    .line 330
    .line 331
    iput-object v0, p0, Llqz;->d:Lj$/time/Instant;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 332
    .line 333
    monitor-exit p0

    .line 334
    return-object v3

    .line 335
    :catchall_0
    move-exception v0

    .line 336
    :try_start_3
    invoke-virtual {v2}, Landroid/os/Parcel;->recycle()V

    .line 337
    .line 338
    .line 339
    throw v0

    .line 340
    :goto_3
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 341
    throw v0

    .line 342
    :catchall_1
    move-exception v0

    .line 343
    goto :goto_3
.end method
