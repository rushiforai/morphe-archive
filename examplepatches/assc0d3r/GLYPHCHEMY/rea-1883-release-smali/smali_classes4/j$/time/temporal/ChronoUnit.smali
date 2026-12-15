.class public final enum Lj$/time/temporal/ChronoUnit;
.super Ljava/lang/Enum;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Lj$/time/temporal/TemporalUnit;


# annotations
.annotation system Ldalvik/annotation/Signature;
    value = {
        "Ljava/lang/Enum<",
        "Lj$/time/temporal/ChronoUnit;",
        ">;",
        "Lj$/time/temporal/TemporalUnit;"
    }
.end annotation


# static fields
.field public static final enum CENTURIES:Lj$/time/temporal/ChronoUnit;

.field public static final enum DAYS:Lj$/time/temporal/ChronoUnit;

.field public static final enum DECADES:Lj$/time/temporal/ChronoUnit;

.field public static final enum ERAS:Lj$/time/temporal/ChronoUnit;

.field public static final enum FOREVER:Lj$/time/temporal/ChronoUnit;

.field public static final enum HALF_DAYS:Lj$/time/temporal/ChronoUnit;

.field public static final enum HOURS:Lj$/time/temporal/ChronoUnit;

.field public static final enum MICROS:Lj$/time/temporal/ChronoUnit;

.field public static final enum MILLENNIA:Lj$/time/temporal/ChronoUnit;

.field public static final enum MILLIS:Lj$/time/temporal/ChronoUnit;

.field public static final enum MINUTES:Lj$/time/temporal/ChronoUnit;

.field public static final enum MONTHS:Lj$/time/temporal/ChronoUnit;

.field public static final enum NANOS:Lj$/time/temporal/ChronoUnit;

.field public static final enum SECONDS:Lj$/time/temporal/ChronoUnit;

.field public static final enum WEEKS:Lj$/time/temporal/ChronoUnit;

.field public static final enum YEARS:Lj$/time/temporal/ChronoUnit;

.field public static final synthetic c:[Lj$/time/temporal/ChronoUnit;


# instance fields
.field public final a:Ljava/lang/String;

.field public final b:Lj$/time/Duration;


# direct methods
.method static constructor <clinit>()V
    .locals 8

    .line 1
    new-instance v0, Lj$/time/temporal/ChronoUnit;

    .line 2
    .line 3
    const-wide/16 v1, 0x1

    .line 4
    .line 5
    invoke-static {v1, v2}, Lj$/time/Duration;->ofNanos(J)Lj$/time/Duration;

    .line 6
    .line 7
    .line 8
    move-result-object v3

    .line 9
    const-string v4, "NANOS"

    .line 10
    .line 11
    const/4 v5, 0x0

    .line 12
    const-string v6, "Nanos"

    .line 13
    .line 14
    invoke-direct {v0, v4, v5, v6, v3}, Lj$/time/temporal/ChronoUnit;-><init>(Ljava/lang/String;ILjava/lang/String;Lj$/time/Duration;)V

    .line 15
    .line 16
    .line 17
    sput-object v0, Lj$/time/temporal/ChronoUnit;->NANOS:Lj$/time/temporal/ChronoUnit;

    .line 18
    .line 19
    const/16 v3, 0x10

    .line 20
    .line 21
    new-array v3, v3, [Lj$/time/temporal/ChronoUnit;

    .line 22
    .line 23
    aput-object v0, v3, v5

    .line 24
    .line 25
    new-instance v0, Lj$/time/temporal/ChronoUnit;

    .line 26
    .line 27
    const-wide/16 v4, 0x3e8

    .line 28
    .line 29
    invoke-static {v4, v5}, Lj$/time/Duration;->ofNanos(J)Lj$/time/Duration;

    .line 30
    .line 31
    .line 32
    move-result-object v4

    .line 33
    const-string v5, "MICROS"

    .line 34
    .line 35
    const/4 v6, 0x1

    .line 36
    const-string v7, "Micros"

    .line 37
    .line 38
    invoke-direct {v0, v5, v6, v7, v4}, Lj$/time/temporal/ChronoUnit;-><init>(Ljava/lang/String;ILjava/lang/String;Lj$/time/Duration;)V

    .line 39
    .line 40
    .line 41
    sput-object v0, Lj$/time/temporal/ChronoUnit;->MICROS:Lj$/time/temporal/ChronoUnit;

    .line 42
    .line 43
    aput-object v0, v3, v6

    .line 44
    .line 45
    new-instance v0, Lj$/time/temporal/ChronoUnit;

    .line 46
    .line 47
    const-wide/32 v4, 0xf4240

    .line 48
    .line 49
    .line 50
    invoke-static {v4, v5}, Lj$/time/Duration;->ofNanos(J)Lj$/time/Duration;

    .line 51
    .line 52
    .line 53
    move-result-object v4

    .line 54
    const-string v5, "MILLIS"

    .line 55
    .line 56
    const/4 v6, 0x2

    .line 57
    const-string v7, "Millis"

    .line 58
    .line 59
    invoke-direct {v0, v5, v6, v7, v4}, Lj$/time/temporal/ChronoUnit;-><init>(Ljava/lang/String;ILjava/lang/String;Lj$/time/Duration;)V

    .line 60
    .line 61
    .line 62
    sput-object v0, Lj$/time/temporal/ChronoUnit;->MILLIS:Lj$/time/temporal/ChronoUnit;

    .line 63
    .line 64
    aput-object v0, v3, v6

    .line 65
    .line 66
    new-instance v0, Lj$/time/temporal/ChronoUnit;

    .line 67
    .line 68
    const-string v4, "Seconds"

    .line 69
    .line 70
    invoke-static {v1, v2}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 71
    .line 72
    .line 73
    move-result-object v1

    .line 74
    const-string v2, "SECONDS"

    .line 75
    .line 76
    const/4 v5, 0x3

    .line 77
    invoke-direct {v0, v2, v5, v4, v1}, Lj$/time/temporal/ChronoUnit;-><init>(Ljava/lang/String;ILjava/lang/String;Lj$/time/Duration;)V

    .line 78
    .line 79
    .line 80
    sput-object v0, Lj$/time/temporal/ChronoUnit;->SECONDS:Lj$/time/temporal/ChronoUnit;

    .line 81
    .line 82
    aput-object v0, v3, v5

    .line 83
    .line 84
    new-instance v0, Lj$/time/temporal/ChronoUnit;

    .line 85
    .line 86
    const-wide/16 v1, 0x3c

    .line 87
    .line 88
    invoke-static {v1, v2}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 89
    .line 90
    .line 91
    move-result-object v1

    .line 92
    const-string v2, "MINUTES"

    .line 93
    .line 94
    const/4 v4, 0x4

    .line 95
    const-string v5, "Minutes"

    .line 96
    .line 97
    invoke-direct {v0, v2, v4, v5, v1}, Lj$/time/temporal/ChronoUnit;-><init>(Ljava/lang/String;ILjava/lang/String;Lj$/time/Duration;)V

    .line 98
    .line 99
    .line 100
    sput-object v0, Lj$/time/temporal/ChronoUnit;->MINUTES:Lj$/time/temporal/ChronoUnit;

    .line 101
    .line 102
    aput-object v0, v3, v4

    .line 103
    .line 104
    new-instance v0, Lj$/time/temporal/ChronoUnit;

    .line 105
    .line 106
    const-wide/16 v1, 0xe10

    .line 107
    .line 108
    invoke-static {v1, v2}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 109
    .line 110
    .line 111
    move-result-object v1

    .line 112
    const-string v2, "HOURS"

    .line 113
    .line 114
    const/4 v4, 0x5

    .line 115
    const-string v5, "Hours"

    .line 116
    .line 117
    invoke-direct {v0, v2, v4, v5, v1}, Lj$/time/temporal/ChronoUnit;-><init>(Ljava/lang/String;ILjava/lang/String;Lj$/time/Duration;)V

    .line 118
    .line 119
    .line 120
    sput-object v0, Lj$/time/temporal/ChronoUnit;->HOURS:Lj$/time/temporal/ChronoUnit;

    .line 121
    .line 122
    aput-object v0, v3, v4

    .line 123
    .line 124
    new-instance v0, Lj$/time/temporal/ChronoUnit;

    .line 125
    .line 126
    const-wide/32 v1, 0xa8c0

    .line 127
    .line 128
    .line 129
    invoke-static {v1, v2}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 130
    .line 131
    .line 132
    move-result-object v1

    .line 133
    const-string v2, "HALF_DAYS"

    .line 134
    .line 135
    const/4 v4, 0x6

    .line 136
    const-string v5, "HalfDays"

    .line 137
    .line 138
    invoke-direct {v0, v2, v4, v5, v1}, Lj$/time/temporal/ChronoUnit;-><init>(Ljava/lang/String;ILjava/lang/String;Lj$/time/Duration;)V

    .line 139
    .line 140
    .line 141
    sput-object v0, Lj$/time/temporal/ChronoUnit;->HALF_DAYS:Lj$/time/temporal/ChronoUnit;

    .line 142
    .line 143
    aput-object v0, v3, v4

    .line 144
    .line 145
    new-instance v0, Lj$/time/temporal/ChronoUnit;

    .line 146
    .line 147
    const-wide/32 v1, 0x15180

    .line 148
    .line 149
    .line 150
    invoke-static {v1, v2}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 151
    .line 152
    .line 153
    move-result-object v1

    .line 154
    const-string v2, "DAYS"

    .line 155
    .line 156
    const/4 v4, 0x7

    .line 157
    const-string v5, "Days"

    .line 158
    .line 159
    invoke-direct {v0, v2, v4, v5, v1}, Lj$/time/temporal/ChronoUnit;-><init>(Ljava/lang/String;ILjava/lang/String;Lj$/time/Duration;)V

    .line 160
    .line 161
    .line 162
    sput-object v0, Lj$/time/temporal/ChronoUnit;->DAYS:Lj$/time/temporal/ChronoUnit;

    .line 163
    .line 164
    aput-object v0, v3, v4

    .line 165
    .line 166
    new-instance v0, Lj$/time/temporal/ChronoUnit;

    .line 167
    .line 168
    const-wide/32 v1, 0x93a80

    .line 169
    .line 170
    .line 171
    invoke-static {v1, v2}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 172
    .line 173
    .line 174
    move-result-object v1

    .line 175
    const-string v2, "WEEKS"

    .line 176
    .line 177
    const/16 v4, 0x8

    .line 178
    .line 179
    const-string v5, "Weeks"

    .line 180
    .line 181
    invoke-direct {v0, v2, v4, v5, v1}, Lj$/time/temporal/ChronoUnit;-><init>(Ljava/lang/String;ILjava/lang/String;Lj$/time/Duration;)V

    .line 182
    .line 183
    .line 184
    sput-object v0, Lj$/time/temporal/ChronoUnit;->WEEKS:Lj$/time/temporal/ChronoUnit;

    .line 185
    .line 186
    aput-object v0, v3, v4

    .line 187
    .line 188
    new-instance v0, Lj$/time/temporal/ChronoUnit;

    .line 189
    .line 190
    const-wide/32 v1, 0x282072

    .line 191
    .line 192
    .line 193
    invoke-static {v1, v2}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 194
    .line 195
    .line 196
    move-result-object v1

    .line 197
    const-string v2, "MONTHS"

    .line 198
    .line 199
    const/16 v4, 0x9

    .line 200
    .line 201
    const-string v5, "Months"

    .line 202
    .line 203
    invoke-direct {v0, v2, v4, v5, v1}, Lj$/time/temporal/ChronoUnit;-><init>(Ljava/lang/String;ILjava/lang/String;Lj$/time/Duration;)V

    .line 204
    .line 205
    .line 206
    sput-object v0, Lj$/time/temporal/ChronoUnit;->MONTHS:Lj$/time/temporal/ChronoUnit;

    .line 207
    .line 208
    aput-object v0, v3, v4

    .line 209
    .line 210
    new-instance v0, Lj$/time/temporal/ChronoUnit;

    .line 211
    .line 212
    const-wide/32 v1, 0x1e18558

    .line 213
    .line 214
    .line 215
    invoke-static {v1, v2}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 216
    .line 217
    .line 218
    move-result-object v1

    .line 219
    const-string v2, "YEARS"

    .line 220
    .line 221
    const/16 v4, 0xa

    .line 222
    .line 223
    const-string v5, "Years"

    .line 224
    .line 225
    invoke-direct {v0, v2, v4, v5, v1}, Lj$/time/temporal/ChronoUnit;-><init>(Ljava/lang/String;ILjava/lang/String;Lj$/time/Duration;)V

    .line 226
    .line 227
    .line 228
    sput-object v0, Lj$/time/temporal/ChronoUnit;->YEARS:Lj$/time/temporal/ChronoUnit;

    .line 229
    .line 230
    aput-object v0, v3, v4

    .line 231
    .line 232
    new-instance v0, Lj$/time/temporal/ChronoUnit;

    .line 233
    .line 234
    const-wide/32 v1, 0x12cf3570

    .line 235
    .line 236
    .line 237
    invoke-static {v1, v2}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 238
    .line 239
    .line 240
    move-result-object v1

    .line 241
    const-string v2, "DECADES"

    .line 242
    .line 243
    const/16 v4, 0xb

    .line 244
    .line 245
    const-string v5, "Decades"

    .line 246
    .line 247
    invoke-direct {v0, v2, v4, v5, v1}, Lj$/time/temporal/ChronoUnit;-><init>(Ljava/lang/String;ILjava/lang/String;Lj$/time/Duration;)V

    .line 248
    .line 249
    .line 250
    sput-object v0, Lj$/time/temporal/ChronoUnit;->DECADES:Lj$/time/temporal/ChronoUnit;

    .line 251
    .line 252
    aput-object v0, v3, v4

    .line 253
    .line 254
    new-instance v0, Lj$/time/temporal/ChronoUnit;

    .line 255
    .line 256
    const-wide v1, 0xbc181660L

    .line 257
    .line 258
    .line 259
    .line 260
    .line 261
    invoke-static {v1, v2}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 262
    .line 263
    .line 264
    move-result-object v1

    .line 265
    const-string v2, "CENTURIES"

    .line 266
    .line 267
    const/16 v4, 0xc

    .line 268
    .line 269
    const-string v5, "Centuries"

    .line 270
    .line 271
    invoke-direct {v0, v2, v4, v5, v1}, Lj$/time/temporal/ChronoUnit;-><init>(Ljava/lang/String;ILjava/lang/String;Lj$/time/Duration;)V

    .line 272
    .line 273
    .line 274
    sput-object v0, Lj$/time/temporal/ChronoUnit;->CENTURIES:Lj$/time/temporal/ChronoUnit;

    .line 275
    .line 276
    aput-object v0, v3, v4

    .line 277
    .line 278
    new-instance v0, Lj$/time/temporal/ChronoUnit;

    .line 279
    .line 280
    const-wide v1, 0x758f0dfc0L

    .line 281
    .line 282
    .line 283
    .line 284
    .line 285
    invoke-static {v1, v2}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 286
    .line 287
    .line 288
    move-result-object v1

    .line 289
    const-string v2, "MILLENNIA"

    .line 290
    .line 291
    const/16 v4, 0xd

    .line 292
    .line 293
    const-string v5, "Millennia"

    .line 294
    .line 295
    invoke-direct {v0, v2, v4, v5, v1}, Lj$/time/temporal/ChronoUnit;-><init>(Ljava/lang/String;ILjava/lang/String;Lj$/time/Duration;)V

    .line 296
    .line 297
    .line 298
    sput-object v0, Lj$/time/temporal/ChronoUnit;->MILLENNIA:Lj$/time/temporal/ChronoUnit;

    .line 299
    .line 300
    aput-object v0, v3, v4

    .line 301
    .line 302
    new-instance v0, Lj$/time/temporal/ChronoUnit;

    .line 303
    .line 304
    const-wide v1, 0x701ce172277000L

    .line 305
    .line 306
    .line 307
    .line 308
    .line 309
    invoke-static {v1, v2}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 310
    .line 311
    .line 312
    move-result-object v1

    .line 313
    const-string v2, "ERAS"

    .line 314
    .line 315
    const/16 v4, 0xe

    .line 316
    .line 317
    const-string v5, "Eras"

    .line 318
    .line 319
    invoke-direct {v0, v2, v4, v5, v1}, Lj$/time/temporal/ChronoUnit;-><init>(Ljava/lang/String;ILjava/lang/String;Lj$/time/Duration;)V

    .line 320
    .line 321
    .line 322
    sput-object v0, Lj$/time/temporal/ChronoUnit;->ERAS:Lj$/time/temporal/ChronoUnit;

    .line 323
    .line 324
    aput-object v0, v3, v4

    .line 325
    .line 326
    new-instance v0, Lj$/time/temporal/ChronoUnit;

    .line 327
    .line 328
    const-wide v1, 0x7fffffffffffffffL

    .line 329
    .line 330
    .line 331
    .line 332
    .line 333
    const-wide/32 v4, 0x3b9ac9ff

    .line 334
    .line 335
    .line 336
    invoke-static {v1, v2, v4, v5}, Lj$/time/Duration;->ofSeconds(JJ)Lj$/time/Duration;

    .line 337
    .line 338
    .line 339
    move-result-object v1

    .line 340
    const-string v2, "FOREVER"

    .line 341
    .line 342
    const/16 v4, 0xf

    .line 343
    .line 344
    const-string v5, "Forever"

    .line 345
    .line 346
    invoke-direct {v0, v2, v4, v5, v1}, Lj$/time/temporal/ChronoUnit;-><init>(Ljava/lang/String;ILjava/lang/String;Lj$/time/Duration;)V

    .line 347
    .line 348
    .line 349
    sput-object v0, Lj$/time/temporal/ChronoUnit;->FOREVER:Lj$/time/temporal/ChronoUnit;

    .line 350
    .line 351
    aput-object v0, v3, v4

    .line 352
    .line 353
    sput-object v3, Lj$/time/temporal/ChronoUnit;->c:[Lj$/time/temporal/ChronoUnit;

    .line 354
    .line 355
    return-void
.end method

.method public constructor <init>(Ljava/lang/String;ILjava/lang/String;Lj$/time/Duration;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lj$/time/temporal/ChronoUnit;->a:Ljava/lang/String;

    .line 5
    .line 6
    iput-object p4, p0, Lj$/time/temporal/ChronoUnit;->b:Lj$/time/Duration;

    .line 7
    .line 8
    return-void
.end method

.method public static valueOf(Ljava/lang/String;)Lj$/time/temporal/ChronoUnit;
    .locals 1

    .line 1
    const-class v0, Lj$/time/temporal/ChronoUnit;

    .line 2
    .line 3
    invoke-static {v0, p0}, Ljava/lang/Enum;->valueOf(Ljava/lang/Class;Ljava/lang/String;)Ljava/lang/Enum;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lj$/time/temporal/ChronoUnit;

    .line 8
    .line 9
    return-object p0
.end method

.method public static values()[Lj$/time/temporal/ChronoUnit;
    .locals 1

    .line 1
    sget-object v0, Lj$/time/temporal/ChronoUnit;->c:[Lj$/time/temporal/ChronoUnit;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lj$/time/temporal/ChronoUnit;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lj$/time/temporal/ChronoUnit;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)J
    .locals 0

    .line 1
    invoke-interface {p1, p2, p0}, Lj$/time/temporal/Temporal;->d(Lj$/time/temporal/Temporal;Lj$/time/temporal/TemporalUnit;)J

    .line 2
    .line 3
    .line 4
    move-result-wide p0

    .line 5
    return-wide p0
.end method

.method public getDuration()Lj$/time/Duration;
    .locals 0

    .line 1
    iget-object p0, p0, Lj$/time/temporal/ChronoUnit;->b:Lj$/time/Duration;

    .line 2
    .line 3
    return-object p0
.end method

.method public final h(Lj$/time/temporal/Temporal;J)Lj$/time/temporal/Temporal;
    .locals 0

    .line 1
    invoke-interface {p1, p2, p3, p0}, Lj$/time/temporal/Temporal;->b(JLj$/time/temporal/TemporalUnit;)Lj$/time/temporal/Temporal;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final isDurationEstimated()Z
    .locals 1

    .line 1
    sget-object v0, Lj$/time/temporal/ChronoUnit;->DAYS:Lj$/time/temporal/ChronoUnit;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Ljava/lang/Enum;->compareTo(Ljava/lang/Enum;)I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    not-int p0, p0

    .line 8
    ushr-int/lit8 p0, p0, 0x1f

    .line 9
    .line 10
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lj$/time/temporal/ChronoUnit;->a:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method
