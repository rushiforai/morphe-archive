.class public final Lj$/time/q;
.super Ljava/lang/Object;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Ljava/io/Externalizable;


# static fields
.field private static final serialVersionUID:J = -0x6aa27b45e4ddb74eL


# instance fields
.field public a:B

.field public b:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 9
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(BLjava/lang/Object;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-byte p1, p0, Lj$/time/q;->a:B

    .line 5
    .line 6
    iput-object p2, p0, Lj$/time/q;->b:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method

.method public static a(BLjava/io/ObjectInput;)Ljava/io/Serializable;
    .locals 3

    .line 1
    packed-switch p0, :pswitch_data_0

    .line 2
    .line 3
    .line 4
    new-instance p0, Ljava/io/StreamCorruptedException;

    .line 5
    .line 6
    const-string p1, "Unknown serialized type"

    .line 7
    .line 8
    invoke-direct {p0, p1}, Ljava/io/StreamCorruptedException;-><init>(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    throw p0

    .line 12
    :pswitch_0
    sget-object p0, Lj$/time/p;->d:Lj$/time/p;

    .line 13
    .line 14
    invoke-interface {p1}, Ljava/io/DataInput;->readInt()I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    invoke-interface {p1}, Ljava/io/DataInput;->readInt()I

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    invoke-interface {p1}, Ljava/io/DataInput;->readInt()I

    .line 23
    .line 24
    .line 25
    move-result p1

    .line 26
    invoke-static {p0, v0, p1}, Lj$/time/p;->a(III)Lj$/time/p;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    return-object p0

    .line 31
    :pswitch_1
    sget-boolean p0, Lj$/time/l;->c:Z

    .line 32
    .line 33
    invoke-interface {p1}, Ljava/io/DataInput;->readByte()B

    .line 34
    .line 35
    .line 36
    move-result p0

    .line 37
    invoke-interface {p1}, Ljava/io/DataInput;->readByte()B

    .line 38
    .line 39
    .line 40
    move-result p1

    .line 41
    invoke-static {p0}, Lj$/time/j;->G(I)Lj$/time/j;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    const-string v0, "month"

    .line 46
    .line 47
    invoke-static {p0, v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    sget-object v0, Lj$/time/temporal/a;->DAY_OF_MONTH:Lj$/time/temporal/a;

    .line 51
    .line 52
    int-to-long v1, p1

    .line 53
    invoke-virtual {v0, v1, v2}, Lj$/time/temporal/a;->v(J)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {p0}, Lj$/time/j;->F()I

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    if-gt p1, v0, :cond_0

    .line 61
    .line 62
    new-instance v0, Lj$/time/l;

    .line 63
    .line 64
    invoke-virtual {p0}, Lj$/time/j;->getValue()I

    .line 65
    .line 66
    .line 67
    move-result p0

    .line 68
    invoke-direct {v0, p0, p1}, Lj$/time/l;-><init>(II)V

    .line 69
    .line 70
    .line 71
    goto/16 :goto_0

    .line 72
    .line 73
    :cond_0
    new-instance v0, Lj$/time/DateTimeException;

    .line 74
    .line 75
    invoke-virtual {p0}, Ljava/lang/Enum;->name()Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    new-instance v1, Ljava/lang/StringBuilder;

    .line 80
    .line 81
    const-string v2, "Illegal value for DayOfMonth field, value "

    .line 82
    .line 83
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 87
    .line 88
    .line 89
    const-string p1, " is not valid for month "

    .line 90
    .line 91
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 92
    .line 93
    .line 94
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 95
    .line 96
    .line 97
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 98
    .line 99
    .line 100
    move-result-object p0

    .line 101
    invoke-direct {v0, p0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 102
    .line 103
    .line 104
    throw v0

    .line 105
    :pswitch_2
    sget-boolean p0, Lj$/time/u;->c:Z

    .line 106
    .line 107
    invoke-interface {p1}, Ljava/io/DataInput;->readInt()I

    .line 108
    .line 109
    .line 110
    move-result p0

    .line 111
    invoke-interface {p1}, Ljava/io/DataInput;->readByte()B

    .line 112
    .line 113
    .line 114
    move-result p1

    .line 115
    sget-object v0, Lj$/time/temporal/a;->YEAR:Lj$/time/temporal/a;

    .line 116
    .line 117
    int-to-long v1, p0

    .line 118
    invoke-virtual {v0, v1, v2}, Lj$/time/temporal/a;->v(J)V

    .line 119
    .line 120
    .line 121
    sget-object v0, Lj$/time/temporal/a;->MONTH_OF_YEAR:Lj$/time/temporal/a;

    .line 122
    .line 123
    int-to-long v1, p1

    .line 124
    invoke-virtual {v0, v1, v2}, Lj$/time/temporal/a;->v(J)V

    .line 125
    .line 126
    .line 127
    new-instance v0, Lj$/time/u;

    .line 128
    .line 129
    invoke-direct {v0, p0, p1}, Lj$/time/u;-><init>(II)V

    .line 130
    .line 131
    .line 132
    goto :goto_0

    .line 133
    :pswitch_3
    sget-boolean p0, Lj$/time/s;->b:Z

    .line 134
    .line 135
    invoke-interface {p1}, Ljava/io/DataInput;->readInt()I

    .line 136
    .line 137
    .line 138
    move-result p0

    .line 139
    invoke-static {p0}, Lj$/time/s;->D(I)Lj$/time/s;

    .line 140
    .line 141
    .line 142
    move-result-object p0

    .line 143
    return-object p0

    .line 144
    :pswitch_4
    sget-boolean p0, Lj$/time/OffsetDateTime;->c:Z

    .line 145
    .line 146
    sget-object p0, Lj$/time/LocalDate;->d:Lj$/time/LocalDate;

    .line 147
    .line 148
    invoke-interface {p1}, Ljava/io/DataInput;->readInt()I

    .line 149
    .line 150
    .line 151
    move-result p0

    .line 152
    invoke-interface {p1}, Ljava/io/DataInput;->readByte()B

    .line 153
    .line 154
    .line 155
    move-result v0

    .line 156
    invoke-interface {p1}, Ljava/io/DataInput;->readByte()B

    .line 157
    .line 158
    .line 159
    move-result v1

    .line 160
    invoke-static {p0, v0, v1}, Lj$/time/LocalDate;->P(III)Lj$/time/LocalDate;

    .line 161
    .line 162
    .line 163
    move-result-object p0

    .line 164
    invoke-static {p1}, Lj$/time/i;->O(Ljava/io/ObjectInput;)Lj$/time/i;

    .line 165
    .line 166
    .line 167
    move-result-object v0

    .line 168
    invoke-static {p0, v0}, Lj$/time/LocalDateTime;->F(Lj$/time/LocalDate;Lj$/time/i;)Lj$/time/LocalDateTime;

    .line 169
    .line 170
    .line 171
    move-result-object p0

    .line 172
    invoke-static {p1}, Lj$/time/ZoneOffset;->N(Ljava/io/DataInput;)Lj$/time/ZoneOffset;

    .line 173
    .line 174
    .line 175
    move-result-object p1

    .line 176
    new-instance v0, Lj$/time/OffsetDateTime;

    .line 177
    .line 178
    invoke-direct {v0, p0, p1}, Lj$/time/OffsetDateTime;-><init>(Lj$/time/LocalDateTime;Lj$/time/ZoneOffset;)V

    .line 179
    .line 180
    .line 181
    goto :goto_0

    .line 182
    :pswitch_5
    sget-boolean p0, Lj$/time/o;->c:Z

    .line 183
    .line 184
    invoke-static {p1}, Lj$/time/i;->O(Ljava/io/ObjectInput;)Lj$/time/i;

    .line 185
    .line 186
    .line 187
    move-result-object p0

    .line 188
    invoke-static {p1}, Lj$/time/ZoneOffset;->N(Ljava/io/DataInput;)Lj$/time/ZoneOffset;

    .line 189
    .line 190
    .line 191
    move-result-object p1

    .line 192
    new-instance v0, Lj$/time/o;

    .line 193
    .line 194
    invoke-direct {v0, p0, p1}, Lj$/time/o;-><init>(Lj$/time/i;Lj$/time/ZoneOffset;)V

    .line 195
    .line 196
    .line 197
    :goto_0
    move-object p0, v0

    .line 198
    return-object p0

    .line 199
    :pswitch_6
    invoke-static {p1}, Lj$/time/ZoneOffset;->N(Ljava/io/DataInput;)Lj$/time/ZoneOffset;

    .line 200
    .line 201
    .line 202
    move-result-object p0

    .line 203
    return-object p0

    .line 204
    :pswitch_7
    sget-boolean p0, Lj$/time/v;->d:Z

    .line 205
    .line 206
    invoke-interface {p1}, Ljava/io/DataInput;->readUTF()Ljava/lang/String;

    .line 207
    .line 208
    .line 209
    move-result-object p0

    .line 210
    const/4 p1, 0x0

    .line 211
    invoke-static {p0, p1}, Lj$/time/ZoneId;->F(Ljava/lang/String;Z)Lj$/time/ZoneId;

    .line 212
    .line 213
    .line 214
    move-result-object p0

    .line 215
    return-object p0

    .line 216
    :pswitch_8
    sget-object p0, Lj$/time/LocalDateTime;->c:Lj$/time/LocalDateTime;

    .line 217
    .line 218
    sget-object p0, Lj$/time/LocalDate;->d:Lj$/time/LocalDate;

    .line 219
    .line 220
    invoke-interface {p1}, Ljava/io/DataInput;->readInt()I

    .line 221
    .line 222
    .line 223
    move-result p0

    .line 224
    invoke-interface {p1}, Ljava/io/DataInput;->readByte()B

    .line 225
    .line 226
    .line 227
    move-result v0

    .line 228
    invoke-interface {p1}, Ljava/io/DataInput;->readByte()B

    .line 229
    .line 230
    .line 231
    move-result v1

    .line 232
    invoke-static {p0, v0, v1}, Lj$/time/LocalDate;->P(III)Lj$/time/LocalDate;

    .line 233
    .line 234
    .line 235
    move-result-object p0

    .line 236
    invoke-static {p1}, Lj$/time/i;->O(Ljava/io/ObjectInput;)Lj$/time/i;

    .line 237
    .line 238
    .line 239
    move-result-object v0

    .line 240
    invoke-static {p0, v0}, Lj$/time/LocalDateTime;->F(Lj$/time/LocalDate;Lj$/time/i;)Lj$/time/LocalDateTime;

    .line 241
    .line 242
    .line 243
    move-result-object p0

    .line 244
    invoke-static {p1}, Lj$/time/ZoneOffset;->N(Ljava/io/DataInput;)Lj$/time/ZoneOffset;

    .line 245
    .line 246
    .line 247
    move-result-object v0

    .line 248
    invoke-interface {p1}, Ljava/io/DataInput;->readByte()B

    .line 249
    .line 250
    .line 251
    move-result v1

    .line 252
    invoke-static {v1, p1}, Lj$/time/q;->a(BLjava/io/ObjectInput;)Ljava/io/Serializable;

    .line 253
    .line 254
    .line 255
    move-result-object p1

    .line 256
    check-cast p1, Lj$/time/ZoneId;

    .line 257
    .line 258
    const-string v1, "localDateTime"

    .line 259
    .line 260
    invoke-static {p0, v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 261
    .line 262
    .line 263
    const-string v1, "offset"

    .line 264
    .line 265
    invoke-static {v0, v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 266
    .line 267
    .line 268
    const-string v1, "zone"

    .line 269
    .line 270
    invoke-static {p1, v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 271
    .line 272
    .line 273
    instance-of v1, p1, Lj$/time/ZoneOffset;

    .line 274
    .line 275
    if-eqz v1, :cond_1

    .line 276
    .line 277
    invoke-virtual {v0, p1}, Lj$/time/ZoneOffset;->equals(Ljava/lang/Object;)Z

    .line 278
    .line 279
    .line 280
    move-result v1

    .line 281
    if-nez v1, :cond_1

    .line 282
    .line 283
    const-string p0, "ZoneId must match ZoneOffset"

    .line 284
    .line 285
    invoke-static {p0}, Lj$/time/f;->b(Ljava/lang/String;)V

    .line 286
    .line 287
    .line 288
    const/4 p0, 0x0

    .line 289
    goto :goto_1

    .line 290
    :cond_1
    new-instance v1, Lj$/time/ZonedDateTime;

    .line 291
    .line 292
    invoke-direct {v1, p0, p1, v0}, Lj$/time/ZonedDateTime;-><init>(Lj$/time/LocalDateTime;Lj$/time/ZoneId;Lj$/time/ZoneOffset;)V

    .line 293
    .line 294
    .line 295
    move-object p0, v1

    .line 296
    goto :goto_1

    .line 297
    :pswitch_9
    sget-object p0, Lj$/time/LocalDateTime;->c:Lj$/time/LocalDateTime;

    .line 298
    .line 299
    sget-object p0, Lj$/time/LocalDate;->d:Lj$/time/LocalDate;

    .line 300
    .line 301
    invoke-interface {p1}, Ljava/io/DataInput;->readInt()I

    .line 302
    .line 303
    .line 304
    move-result p0

    .line 305
    invoke-interface {p1}, Ljava/io/DataInput;->readByte()B

    .line 306
    .line 307
    .line 308
    move-result v0

    .line 309
    invoke-interface {p1}, Ljava/io/DataInput;->readByte()B

    .line 310
    .line 311
    .line 312
    move-result v1

    .line 313
    invoke-static {p0, v0, v1}, Lj$/time/LocalDate;->P(III)Lj$/time/LocalDate;

    .line 314
    .line 315
    .line 316
    move-result-object p0

    .line 317
    invoke-static {p1}, Lj$/time/i;->O(Ljava/io/ObjectInput;)Lj$/time/i;

    .line 318
    .line 319
    .line 320
    move-result-object p1

    .line 321
    invoke-static {p0, p1}, Lj$/time/LocalDateTime;->F(Lj$/time/LocalDate;Lj$/time/i;)Lj$/time/LocalDateTime;

    .line 322
    .line 323
    .line 324
    move-result-object p0

    .line 325
    goto :goto_1

    .line 326
    :pswitch_a
    invoke-static {p1}, Lj$/time/i;->O(Ljava/io/ObjectInput;)Lj$/time/i;

    .line 327
    .line 328
    .line 329
    move-result-object p0

    .line 330
    goto :goto_1

    .line 331
    :pswitch_b
    sget-object p0, Lj$/time/LocalDate;->d:Lj$/time/LocalDate;

    .line 332
    .line 333
    invoke-interface {p1}, Ljava/io/DataInput;->readInt()I

    .line 334
    .line 335
    .line 336
    move-result p0

    .line 337
    invoke-interface {p1}, Ljava/io/DataInput;->readByte()B

    .line 338
    .line 339
    .line 340
    move-result v0

    .line 341
    invoke-interface {p1}, Ljava/io/DataInput;->readByte()B

    .line 342
    .line 343
    .line 344
    move-result p1

    .line 345
    invoke-static {p0, v0, p1}, Lj$/time/LocalDate;->P(III)Lj$/time/LocalDate;

    .line 346
    .line 347
    .line 348
    move-result-object p0

    .line 349
    goto :goto_1

    .line 350
    :pswitch_c
    sget-object p0, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 351
    .line 352
    invoke-interface {p1}, Ljava/io/DataInput;->readLong()J

    .line 353
    .line 354
    .line 355
    move-result-wide v0

    .line 356
    invoke-interface {p1}, Ljava/io/DataInput;->readInt()I

    .line 357
    .line 358
    .line 359
    move-result p0

    .line 360
    int-to-long p0, p0

    .line 361
    invoke-static {v0, v1, p0, p1}, Lj$/time/Instant;->ofEpochSecond(JJ)Lj$/time/Instant;

    .line 362
    .line 363
    .line 364
    move-result-object p0

    .line 365
    goto :goto_1

    .line 366
    :pswitch_d
    sget-object p0, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 367
    .line 368
    invoke-interface {p1}, Ljava/io/DataInput;->readLong()J

    .line 369
    .line 370
    .line 371
    move-result-wide v0

    .line 372
    invoke-interface {p1}, Ljava/io/DataInput;->readInt()I

    .line 373
    .line 374
    .line 375
    move-result p0

    .line 376
    int-to-long p0, p0

    .line 377
    invoke-static {v0, v1, p0, p1}, Lj$/time/Duration;->ofSeconds(JJ)Lj$/time/Duration;

    .line 378
    .line 379
    .line 380
    move-result-object p0

    .line 381
    :goto_1
    return-object p0

    .line 382
    nop

    .line 383
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method private readResolve()Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lj$/time/q;->b:Ljava/lang/Object;

    .line 2
    .line 3
    return-object p0
.end method


# virtual methods
.method public final readExternal(Ljava/io/ObjectInput;)V
    .locals 1

    .line 1
    invoke-interface {p1}, Ljava/io/DataInput;->readByte()B

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iput-byte v0, p0, Lj$/time/q;->a:B

    .line 6
    .line 7
    invoke-static {v0, p1}, Lj$/time/q;->a(BLjava/io/ObjectInput;)Ljava/io/Serializable;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    iput-object p1, p0, Lj$/time/q;->b:Ljava/lang/Object;

    .line 12
    .line 13
    return-void
.end method

.method public final writeExternal(Ljava/io/ObjectOutput;)V
    .locals 3

    .line 1
    iget-byte v0, p0, Lj$/time/q;->a:B

    .line 2
    .line 3
    iget-object p0, p0, Lj$/time/q;->b:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-interface {p1, v0}, Ljava/io/DataOutput;->writeByte(I)V

    .line 6
    .line 7
    .line 8
    packed-switch v0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    new-instance p0, Ljava/io/InvalidClassException;

    .line 12
    .line 13
    const-string p1, "Unknown serialized type"

    .line 14
    .line 15
    invoke-direct {p0, p1}, Ljava/io/InvalidClassException;-><init>(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    throw p0

    .line 19
    :pswitch_0
    check-cast p0, Lj$/time/p;

    .line 20
    .line 21
    iget v0, p0, Lj$/time/p;->a:I

    .line 22
    .line 23
    invoke-interface {p1, v0}, Ljava/io/DataOutput;->writeInt(I)V

    .line 24
    .line 25
    .line 26
    iget v0, p0, Lj$/time/p;->b:I

    .line 27
    .line 28
    invoke-interface {p1, v0}, Ljava/io/DataOutput;->writeInt(I)V

    .line 29
    .line 30
    .line 31
    iget p0, p0, Lj$/time/p;->c:I

    .line 32
    .line 33
    invoke-interface {p1, p0}, Ljava/io/DataOutput;->writeInt(I)V

    .line 34
    .line 35
    .line 36
    return-void

    .line 37
    :pswitch_1
    check-cast p0, Lj$/time/l;

    .line 38
    .line 39
    iget v0, p0, Lj$/time/l;->a:I

    .line 40
    .line 41
    invoke-interface {p1, v0}, Ljava/io/DataOutput;->writeByte(I)V

    .line 42
    .line 43
    .line 44
    iget p0, p0, Lj$/time/l;->b:I

    .line 45
    .line 46
    invoke-interface {p1, p0}, Ljava/io/DataOutput;->writeByte(I)V

    .line 47
    .line 48
    .line 49
    return-void

    .line 50
    :pswitch_2
    check-cast p0, Lj$/time/u;

    .line 51
    .line 52
    iget v0, p0, Lj$/time/u;->a:I

    .line 53
    .line 54
    invoke-interface {p1, v0}, Ljava/io/DataOutput;->writeInt(I)V

    .line 55
    .line 56
    .line 57
    iget p0, p0, Lj$/time/u;->b:I

    .line 58
    .line 59
    invoke-interface {p1, p0}, Ljava/io/DataOutput;->writeByte(I)V

    .line 60
    .line 61
    .line 62
    return-void

    .line 63
    :pswitch_3
    check-cast p0, Lj$/time/s;

    .line 64
    .line 65
    iget p0, p0, Lj$/time/s;->a:I

    .line 66
    .line 67
    invoke-interface {p1, p0}, Ljava/io/DataOutput;->writeInt(I)V

    .line 68
    .line 69
    .line 70
    return-void

    .line 71
    :pswitch_4
    check-cast p0, Lj$/time/OffsetDateTime;

    .line 72
    .line 73
    iget-object v0, p0, Lj$/time/OffsetDateTime;->a:Lj$/time/LocalDateTime;

    .line 74
    .line 75
    iget-object v1, v0, Lj$/time/LocalDateTime;->a:Lj$/time/LocalDate;

    .line 76
    .line 77
    iget v2, v1, Lj$/time/LocalDate;->a:I

    .line 78
    .line 79
    invoke-interface {p1, v2}, Ljava/io/DataOutput;->writeInt(I)V

    .line 80
    .line 81
    .line 82
    iget-short v2, v1, Lj$/time/LocalDate;->b:S

    .line 83
    .line 84
    invoke-interface {p1, v2}, Ljava/io/DataOutput;->writeByte(I)V

    .line 85
    .line 86
    .line 87
    iget-short v1, v1, Lj$/time/LocalDate;->c:S

    .line 88
    .line 89
    invoke-interface {p1, v1}, Ljava/io/DataOutput;->writeByte(I)V

    .line 90
    .line 91
    .line 92
    iget-object v0, v0, Lj$/time/LocalDateTime;->b:Lj$/time/i;

    .line 93
    .line 94
    invoke-virtual {v0, p1}, Lj$/time/i;->U(Ljava/io/DataOutput;)V

    .line 95
    .line 96
    .line 97
    iget-object p0, p0, Lj$/time/OffsetDateTime;->b:Lj$/time/ZoneOffset;

    .line 98
    .line 99
    invoke-virtual {p0, p1}, Lj$/time/ZoneOffset;->O(Ljava/io/DataOutput;)V

    .line 100
    .line 101
    .line 102
    return-void

    .line 103
    :pswitch_5
    check-cast p0, Lj$/time/o;

    .line 104
    .line 105
    iget-object v0, p0, Lj$/time/o;->a:Lj$/time/i;

    .line 106
    .line 107
    invoke-virtual {v0, p1}, Lj$/time/i;->U(Ljava/io/DataOutput;)V

    .line 108
    .line 109
    .line 110
    iget-object p0, p0, Lj$/time/o;->b:Lj$/time/ZoneOffset;

    .line 111
    .line 112
    invoke-virtual {p0, p1}, Lj$/time/ZoneOffset;->O(Ljava/io/DataOutput;)V

    .line 113
    .line 114
    .line 115
    goto :goto_0

    .line 116
    :pswitch_6
    check-cast p0, Lj$/time/ZoneOffset;

    .line 117
    .line 118
    invoke-virtual {p0, p1}, Lj$/time/ZoneOffset;->O(Ljava/io/DataOutput;)V

    .line 119
    .line 120
    .line 121
    goto :goto_0

    .line 122
    :pswitch_7
    check-cast p0, Lj$/time/v;

    .line 123
    .line 124
    iget-object p0, p0, Lj$/time/v;->b:Ljava/lang/String;

    .line 125
    .line 126
    invoke-interface {p1, p0}, Ljava/io/DataOutput;->writeUTF(Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    goto :goto_0

    .line 130
    :pswitch_8
    check-cast p0, Lj$/time/ZonedDateTime;

    .line 131
    .line 132
    iget-object v0, p0, Lj$/time/ZonedDateTime;->a:Lj$/time/LocalDateTime;

    .line 133
    .line 134
    iget-object v1, v0, Lj$/time/LocalDateTime;->a:Lj$/time/LocalDate;

    .line 135
    .line 136
    iget v2, v1, Lj$/time/LocalDate;->a:I

    .line 137
    .line 138
    invoke-interface {p1, v2}, Ljava/io/DataOutput;->writeInt(I)V

    .line 139
    .line 140
    .line 141
    iget-short v2, v1, Lj$/time/LocalDate;->b:S

    .line 142
    .line 143
    invoke-interface {p1, v2}, Ljava/io/DataOutput;->writeByte(I)V

    .line 144
    .line 145
    .line 146
    iget-short v1, v1, Lj$/time/LocalDate;->c:S

    .line 147
    .line 148
    invoke-interface {p1, v1}, Ljava/io/DataOutput;->writeByte(I)V

    .line 149
    .line 150
    .line 151
    iget-object v0, v0, Lj$/time/LocalDateTime;->b:Lj$/time/i;

    .line 152
    .line 153
    invoke-virtual {v0, p1}, Lj$/time/i;->U(Ljava/io/DataOutput;)V

    .line 154
    .line 155
    .line 156
    iget-object v0, p0, Lj$/time/ZonedDateTime;->b:Lj$/time/ZoneOffset;

    .line 157
    .line 158
    invoke-virtual {v0, p1}, Lj$/time/ZoneOffset;->O(Ljava/io/DataOutput;)V

    .line 159
    .line 160
    .line 161
    iget-object p0, p0, Lj$/time/ZonedDateTime;->c:Lj$/time/ZoneId;

    .line 162
    .line 163
    invoke-virtual {p0, p1}, Lj$/time/ZoneId;->I(Ljava/io/ObjectOutput;)V

    .line 164
    .line 165
    .line 166
    goto :goto_0

    .line 167
    :pswitch_9
    check-cast p0, Lj$/time/LocalDateTime;

    .line 168
    .line 169
    iget-object v0, p0, Lj$/time/LocalDateTime;->a:Lj$/time/LocalDate;

    .line 170
    .line 171
    iget v1, v0, Lj$/time/LocalDate;->a:I

    .line 172
    .line 173
    invoke-interface {p1, v1}, Ljava/io/DataOutput;->writeInt(I)V

    .line 174
    .line 175
    .line 176
    iget-short v1, v0, Lj$/time/LocalDate;->b:S

    .line 177
    .line 178
    invoke-interface {p1, v1}, Ljava/io/DataOutput;->writeByte(I)V

    .line 179
    .line 180
    .line 181
    iget-short v0, v0, Lj$/time/LocalDate;->c:S

    .line 182
    .line 183
    invoke-interface {p1, v0}, Ljava/io/DataOutput;->writeByte(I)V

    .line 184
    .line 185
    .line 186
    iget-object p0, p0, Lj$/time/LocalDateTime;->b:Lj$/time/i;

    .line 187
    .line 188
    invoke-virtual {p0, p1}, Lj$/time/i;->U(Ljava/io/DataOutput;)V

    .line 189
    .line 190
    .line 191
    goto :goto_0

    .line 192
    :pswitch_a
    check-cast p0, Lj$/time/i;

    .line 193
    .line 194
    invoke-virtual {p0, p1}, Lj$/time/i;->U(Ljava/io/DataOutput;)V

    .line 195
    .line 196
    .line 197
    goto :goto_0

    .line 198
    :pswitch_b
    check-cast p0, Lj$/time/LocalDate;

    .line 199
    .line 200
    iget v0, p0, Lj$/time/LocalDate;->a:I

    .line 201
    .line 202
    invoke-interface {p1, v0}, Ljava/io/DataOutput;->writeInt(I)V

    .line 203
    .line 204
    .line 205
    iget-short v0, p0, Lj$/time/LocalDate;->b:S

    .line 206
    .line 207
    invoke-interface {p1, v0}, Ljava/io/DataOutput;->writeByte(I)V

    .line 208
    .line 209
    .line 210
    iget-short p0, p0, Lj$/time/LocalDate;->c:S

    .line 211
    .line 212
    invoke-interface {p1, p0}, Ljava/io/DataOutput;->writeByte(I)V

    .line 213
    .line 214
    .line 215
    goto :goto_0

    .line 216
    :pswitch_c
    check-cast p0, Lj$/time/Instant;

    .line 217
    .line 218
    iget-wide v0, p0, Lj$/time/Instant;->a:J

    .line 219
    .line 220
    invoke-interface {p1, v0, v1}, Ljava/io/DataOutput;->writeLong(J)V

    .line 221
    .line 222
    .line 223
    iget p0, p0, Lj$/time/Instant;->b:I

    .line 224
    .line 225
    invoke-interface {p1, p0}, Ljava/io/DataOutput;->writeInt(I)V

    .line 226
    .line 227
    .line 228
    goto :goto_0

    .line 229
    :pswitch_d
    check-cast p0, Lj$/time/Duration;

    .line 230
    .line 231
    iget-wide v0, p0, Lj$/time/Duration;->a:J

    .line 232
    .line 233
    invoke-interface {p1, v0, v1}, Ljava/io/DataOutput;->writeLong(J)V

    .line 234
    .line 235
    .line 236
    iget p0, p0, Lj$/time/Duration;->b:I

    .line 237
    .line 238
    invoke-interface {p1, p0}, Ljava/io/DataOutput;->writeInt(I)V

    .line 239
    .line 240
    .line 241
    :goto_0
    return-void

    .line 242
    nop

    .line 243
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
