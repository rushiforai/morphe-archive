.class public final Lj$/time/format/u;
.super Ljava/lang/Object;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"


# static fields
.field public static final h:Lj$/desugar/sun/nio/fs/n;

.field public static final i:Ljava/util/HashMap;


# instance fields
.field public a:Lj$/time/format/u;

.field public final b:Lj$/time/format/u;

.field public final c:Ljava/util/ArrayList;

.field public final d:Z

.field public e:I

.field public f:C

.field public g:I


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lj$/desugar/sun/nio/fs/n;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    invoke-direct {v0, v1}, Lj$/desugar/sun/nio/fs/n;-><init>(B)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lj$/time/format/u;->h:Lj$/desugar/sun/nio/fs/n;

    .line 8
    .line 9
    new-instance v0, Ljava/util/HashMap;

    .line 10
    .line 11
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 12
    .line 13
    .line 14
    sput-object v0, Lj$/time/format/u;->i:Ljava/util/HashMap;

    .line 15
    .line 16
    const/16 v1, 0x47

    .line 17
    .line 18
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    sget-object v2, Lj$/time/temporal/a;->ERA:Lj$/time/temporal/a;

    .line 23
    .line 24
    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    const/16 v1, 0x79

    .line 28
    .line 29
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    sget-object v2, Lj$/time/temporal/a;->YEAR_OF_ERA:Lj$/time/temporal/a;

    .line 34
    .line 35
    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    const/16 v1, 0x75

    .line 39
    .line 40
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    sget-object v2, Lj$/time/temporal/a;->YEAR:Lj$/time/temporal/a;

    .line 45
    .line 46
    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    const/16 v1, 0x51

    .line 50
    .line 51
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    sget-object v2, Lj$/time/temporal/h;->a:Lj$/time/temporal/f;

    .line 56
    .line 57
    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    const/16 v1, 0x71

    .line 61
    .line 62
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 63
    .line 64
    .line 65
    move-result-object v1

    .line 66
    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    const/16 v1, 0x4d

    .line 70
    .line 71
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 72
    .line 73
    .line 74
    move-result-object v1

    .line 75
    sget-object v2, Lj$/time/temporal/a;->MONTH_OF_YEAR:Lj$/time/temporal/a;

    .line 76
    .line 77
    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    const/16 v1, 0x4c

    .line 81
    .line 82
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 83
    .line 84
    .line 85
    move-result-object v1

    .line 86
    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    const/16 v1, 0x44

    .line 90
    .line 91
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 92
    .line 93
    .line 94
    move-result-object v1

    .line 95
    sget-object v2, Lj$/time/temporal/a;->DAY_OF_YEAR:Lj$/time/temporal/a;

    .line 96
    .line 97
    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    const/16 v1, 0x64

    .line 101
    .line 102
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 103
    .line 104
    .line 105
    move-result-object v1

    .line 106
    sget-object v2, Lj$/time/temporal/a;->DAY_OF_MONTH:Lj$/time/temporal/a;

    .line 107
    .line 108
    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    const/16 v1, 0x46

    .line 112
    .line 113
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 114
    .line 115
    .line 116
    move-result-object v1

    .line 117
    sget-object v2, Lj$/time/temporal/a;->ALIGNED_DAY_OF_WEEK_IN_MONTH:Lj$/time/temporal/a;

    .line 118
    .line 119
    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    const/16 v1, 0x45

    .line 123
    .line 124
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 125
    .line 126
    .line 127
    move-result-object v1

    .line 128
    sget-object v2, Lj$/time/temporal/a;->DAY_OF_WEEK:Lj$/time/temporal/a;

    .line 129
    .line 130
    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    const/16 v1, 0x63

    .line 134
    .line 135
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 136
    .line 137
    .line 138
    move-result-object v1

    .line 139
    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 140
    .line 141
    .line 142
    const/16 v1, 0x65

    .line 143
    .line 144
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 145
    .line 146
    .line 147
    move-result-object v1

    .line 148
    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 149
    .line 150
    .line 151
    const/16 v1, 0x61

    .line 152
    .line 153
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 154
    .line 155
    .line 156
    move-result-object v1

    .line 157
    sget-object v2, Lj$/time/temporal/a;->AMPM_OF_DAY:Lj$/time/temporal/a;

    .line 158
    .line 159
    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 160
    .line 161
    .line 162
    const/16 v1, 0x48

    .line 163
    .line 164
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 165
    .line 166
    .line 167
    move-result-object v1

    .line 168
    sget-object v2, Lj$/time/temporal/a;->HOUR_OF_DAY:Lj$/time/temporal/a;

    .line 169
    .line 170
    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 171
    .line 172
    .line 173
    const/16 v1, 0x6b

    .line 174
    .line 175
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 176
    .line 177
    .line 178
    move-result-object v1

    .line 179
    sget-object v2, Lj$/time/temporal/a;->CLOCK_HOUR_OF_DAY:Lj$/time/temporal/a;

    .line 180
    .line 181
    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 182
    .line 183
    .line 184
    const/16 v1, 0x4b

    .line 185
    .line 186
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 187
    .line 188
    .line 189
    move-result-object v1

    .line 190
    sget-object v2, Lj$/time/temporal/a;->HOUR_OF_AMPM:Lj$/time/temporal/a;

    .line 191
    .line 192
    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 193
    .line 194
    .line 195
    const/16 v1, 0x68

    .line 196
    .line 197
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 198
    .line 199
    .line 200
    move-result-object v1

    .line 201
    sget-object v2, Lj$/time/temporal/a;->CLOCK_HOUR_OF_AMPM:Lj$/time/temporal/a;

    .line 202
    .line 203
    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 204
    .line 205
    .line 206
    const/16 v1, 0x6d

    .line 207
    .line 208
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 209
    .line 210
    .line 211
    move-result-object v1

    .line 212
    sget-object v2, Lj$/time/temporal/a;->MINUTE_OF_HOUR:Lj$/time/temporal/a;

    .line 213
    .line 214
    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 215
    .line 216
    .line 217
    const/16 v1, 0x73

    .line 218
    .line 219
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 220
    .line 221
    .line 222
    move-result-object v1

    .line 223
    sget-object v2, Lj$/time/temporal/a;->SECOND_OF_MINUTE:Lj$/time/temporal/a;

    .line 224
    .line 225
    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 226
    .line 227
    .line 228
    const/16 v1, 0x53

    .line 229
    .line 230
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 231
    .line 232
    .line 233
    move-result-object v1

    .line 234
    sget-object v2, Lj$/time/temporal/a;->NANO_OF_SECOND:Lj$/time/temporal/a;

    .line 235
    .line 236
    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 237
    .line 238
    .line 239
    const/16 v1, 0x41

    .line 240
    .line 241
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 242
    .line 243
    .line 244
    move-result-object v1

    .line 245
    sget-object v3, Lj$/time/temporal/a;->MILLI_OF_DAY:Lj$/time/temporal/a;

    .line 246
    .line 247
    invoke-virtual {v0, v1, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 248
    .line 249
    .line 250
    const/16 v1, 0x6e

    .line 251
    .line 252
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 253
    .line 254
    .line 255
    move-result-object v1

    .line 256
    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 257
    .line 258
    .line 259
    const/16 v1, 0x4e

    .line 260
    .line 261
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 262
    .line 263
    .line 264
    move-result-object v1

    .line 265
    sget-object v2, Lj$/time/temporal/a;->NANO_OF_DAY:Lj$/time/temporal/a;

    .line 266
    .line 267
    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 268
    .line 269
    .line 270
    const/16 v1, 0x67

    .line 271
    .line 272
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 273
    .line 274
    .line 275
    move-result-object v1

    .line 276
    sget-object v2, Lj$/time/temporal/j;->a:Lj$/time/temporal/i;

    .line 277
    .line 278
    invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 279
    .line 280
    .line 281
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p0, p0, Lj$/time/format/u;->a:Lj$/time/format/u;

    .line 5
    .line 6
    new-instance v0, Ljava/util/ArrayList;

    .line 7
    .line 8
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Lj$/time/format/u;->c:Ljava/util/ArrayList;

    .line 12
    .line 13
    const/4 v0, -0x1

    .line 14
    iput v0, p0, Lj$/time/format/u;->g:I

    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    iput-object v0, p0, Lj$/time/format/u;->b:Lj$/time/format/u;

    .line 18
    .line 19
    const/4 v0, 0x0

    .line 20
    iput-boolean v0, p0, Lj$/time/format/u;->d:Z

    .line 21
    .line 22
    return-void
.end method

.method public constructor <init>(Lj$/time/format/u;)V
    .locals 1

    .line 23
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 24
    iput-object p0, p0, Lj$/time/format/u;->a:Lj$/time/format/u;

    .line 25
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Lj$/time/format/u;->c:Ljava/util/ArrayList;

    const/4 v0, -0x1

    .line 26
    iput v0, p0, Lj$/time/format/u;->g:I

    .line 27
    iput-object p1, p0, Lj$/time/format/u;->b:Lj$/time/format/u;

    const/4 p1, 0x1

    .line 28
    iput-boolean p1, p0, Lj$/time/format/u;->d:Z

    return-void
.end method


# virtual methods
.method public final a(Lj$/time/format/DateTimeFormatter;)V
    .locals 2

    .line 1
    const-string v0, "formatter"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iget-object p1, p1, Lj$/time/format/DateTimeFormatter;->a:Lj$/time/format/d;

    .line 7
    .line 8
    iget-boolean v0, p1, Lj$/time/format/d;->b:Z

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    new-instance v0, Lj$/time/format/d;

    .line 13
    .line 14
    iget-object p1, p1, Lj$/time/format/d;->a:[Lj$/time/format/e;

    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    invoke-direct {v0, p1, v1}, Lj$/time/format/d;-><init>([Lj$/time/format/e;Z)V

    .line 18
    .line 19
    .line 20
    move-object p1, v0

    .line 21
    :cond_0
    invoke-virtual {p0, p1}, Lj$/time/format/u;->c(Lj$/time/format/e;)I

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public final b(Lj$/time/temporal/a;IIZ)V
    .locals 1

    .line 1
    if-ne p2, p3, :cond_0

    .line 2
    .line 3
    if-nez p4, :cond_0

    .line 4
    .line 5
    new-instance v0, Lj$/time/format/f;

    .line 6
    .line 7
    invoke-direct {v0, p1, p2, p3, p4}, Lj$/time/format/f;-><init>(Lj$/time/temporal/a;IIZ)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0, v0}, Lj$/time/format/u;->k(Lj$/time/format/i;)V

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    new-instance v0, Lj$/time/format/f;

    .line 15
    .line 16
    invoke-direct {v0, p1, p2, p3, p4}, Lj$/time/format/f;-><init>(Lj$/time/temporal/a;IIZ)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {p0, v0}, Lj$/time/format/u;->c(Lj$/time/format/e;)I

    .line 20
    .line 21
    .line 22
    :goto_0
    return-void
.end method

.method public final c(Lj$/time/format/e;)I
    .locals 4

    .line 1
    const-string v0, "pp"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lj$/time/format/u;->a:Lj$/time/format/u;

    .line 7
    .line 8
    iget v1, v0, Lj$/time/format/u;->e:I

    .line 9
    .line 10
    if-lez v1, :cond_1

    .line 11
    .line 12
    if-eqz p1, :cond_0

    .line 13
    .line 14
    new-instance v2, Lj$/time/format/k;

    .line 15
    .line 16
    iget-char v3, v0, Lj$/time/format/u;->f:C

    .line 17
    .line 18
    invoke-direct {v2, p1, v1, v3}, Lj$/time/format/k;-><init>(Lj$/time/format/e;IC)V

    .line 19
    .line 20
    .line 21
    move-object p1, v2

    .line 22
    :cond_0
    const/4 v1, 0x0

    .line 23
    iput v1, v0, Lj$/time/format/u;->e:I

    .line 24
    .line 25
    iput-char v1, v0, Lj$/time/format/u;->f:C

    .line 26
    .line 27
    :cond_1
    iget-object v0, v0, Lj$/time/format/u;->c:Ljava/util/ArrayList;

    .line 28
    .line 29
    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 30
    .line 31
    .line 32
    iget-object p0, p0, Lj$/time/format/u;->a:Lj$/time/format/u;

    .line 33
    .line 34
    const/4 p1, -0x1

    .line 35
    iput p1, p0, Lj$/time/format/u;->g:I

    .line 36
    .line 37
    iget-object p0, p0, Lj$/time/format/u;->c:Ljava/util/ArrayList;

    .line 38
    .line 39
    invoke-virtual {p0}, Ljava/util/ArrayList;->size()I

    .line 40
    .line 41
    .line 42
    move-result p0

    .line 43
    add-int/lit8 p0, p0, -0x1

    .line 44
    .line 45
    return p0
.end method

.method public final d(C)V
    .locals 1

    .line 1
    new-instance v0, Lj$/time/format/c;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Lj$/time/format/c;-><init>(C)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0}, Lj$/time/format/u;->c(Lj$/time/format/e;)I

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final e(Ljava/lang/String;)V
    .locals 2

    .line 1
    const-string v0, "literal"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-nez v0, :cond_1

    .line 11
    .line 12
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    const/4 v1, 0x1

    .line 17
    if-ne v0, v1, :cond_0

    .line 18
    .line 19
    new-instance v0, Lj$/time/format/c;

    .line 20
    .line 21
    const/4 v1, 0x0

    .line 22
    invoke-virtual {p1, v1}, Ljava/lang/String;->charAt(I)C

    .line 23
    .line 24
    .line 25
    move-result p1

    .line 26
    invoke-direct {v0, p1}, Lj$/time/format/c;-><init>(C)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {p0, v0}, Lj$/time/format/u;->c(Lj$/time/format/e;)I

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    new-instance v0, Lj$/time/format/h;

    .line 34
    .line 35
    invoke-direct {v0, v1, p1}, Lj$/time/format/h;-><init>(BLjava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {p0, v0}, Lj$/time/format/u;->c(Lj$/time/format/e;)I

    .line 39
    .line 40
    .line 41
    :cond_1
    :goto_0
    return-void
.end method

.method public final f(Lj$/time/format/TextStyle;)V
    .locals 2

    .line 1
    const-string v0, "style"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    sget-object v0, Lj$/time/format/TextStyle;->FULL:Lj$/time/format/TextStyle;

    .line 7
    .line 8
    if-eq p1, v0, :cond_0

    .line 9
    .line 10
    sget-object v0, Lj$/time/format/TextStyle;->SHORT:Lj$/time/format/TextStyle;

    .line 11
    .line 12
    if-eq p1, v0, :cond_0

    .line 13
    .line 14
    const-string p0, "Style must be either full or short"

    .line 15
    .line 16
    invoke-static {p0}, Lj$/time/f;->b(Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lj$/time/format/h;

    .line 21
    .line 22
    const/4 v1, 0x0

    .line 23
    invoke-direct {v0, v1, p1}, Lj$/time/format/h;-><init>(BLjava/lang/Object;)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {p0, v0}, Lj$/time/format/u;->c(Lj$/time/format/e;)I

    .line 27
    .line 28
    .line 29
    :goto_0
    return-void
.end method

.method public final g(Ljava/lang/String;Ljava/lang/String;)V
    .locals 1

    .line 1
    new-instance v0, Lj$/time/format/j;

    .line 2
    .line 3
    invoke-direct {v0, p1, p2}, Lj$/time/format/j;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0}, Lj$/time/format/u;->c(Lj$/time/format/e;)I

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final h(Ljava/lang/String;)V
    .locals 23

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    .line 1
    const-string v2, "pattern"

    invoke-static {v1, v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    const/4 v2, 0x0

    move v3, v2

    .line 2
    :goto_0
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    move-result v4

    if-ge v3, v4, :cond_53

    .line 3
    invoke-virtual {v1, v3}, Ljava/lang/String;->charAt(I)C

    move-result v4

    const/16 v5, 0x7a

    const/16 v6, 0x61

    const/16 v7, 0x5a

    const/16 v8, 0x41

    const/4 v9, 0x1

    if-lt v4, v8, :cond_0

    if-le v4, v7, :cond_1

    :cond_0
    if-lt v4, v6, :cond_49

    if-gt v4, v5, :cond_49

    :cond_1
    add-int/lit8 v10, v3, 0x1

    .line 4
    :goto_1
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    move-result v11

    if-ge v10, v11, :cond_2

    invoke-virtual {v1, v10}, Ljava/lang/String;->charAt(I)C

    move-result v11

    if-ne v11, v4, :cond_2

    add-int/lit8 v10, v10, 0x1

    goto :goto_1

    :cond_2
    sub-int v3, v10, v3

    const/16 v11, 0x70

    const/4 v12, -0x1

    if-ne v4, v11, :cond_9

    .line 5
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    move-result v11

    if-ge v10, v11, :cond_6

    .line 6
    invoke-virtual {v1, v10}, Ljava/lang/String;->charAt(I)C

    move-result v4

    if-lt v4, v8, :cond_3

    if-le v4, v7, :cond_4

    :cond_3
    if-lt v4, v6, :cond_6

    if-gt v4, v5, :cond_6

    :cond_4
    add-int/lit8 v11, v10, 0x1

    .line 7
    :goto_2
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    move-result v13

    if-ge v11, v13, :cond_5

    invoke-virtual {v1, v11}, Ljava/lang/String;->charAt(I)C

    move-result v13

    if-ne v13, v4, :cond_5

    add-int/lit8 v11, v11, 0x1

    goto :goto_2

    :cond_5
    sub-int v10, v11, v10

    goto :goto_3

    :cond_6
    move v11, v10

    move v10, v3

    move v3, v2

    :goto_3
    if-eqz v3, :cond_8

    if-lt v3, v9, :cond_7

    .line 8
    iget-object v13, v0, Lj$/time/format/u;->a:Lj$/time/format/u;

    iput v3, v13, Lj$/time/format/u;->e:I

    const/16 v3, 0x20

    .line 9
    iput-char v3, v13, Lj$/time/format/u;->f:C

    .line 10
    iput v12, v13, Lj$/time/format/u;->g:I

    move v15, v10

    move v10, v11

    goto :goto_4

    .line 11
    :cond_7
    const-string v0, "The pad width must be at least one but was "

    invoke-static {v0, v3}, Lj$/time/f;->i(Ljava/lang/String;I)V

    return-void

    .line 12
    :cond_8
    const-string v0, "Pad letter \'p\' must be followed by valid pad pattern: "

    invoke-virtual {v0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Lj$/time/f;->b(Ljava/lang/String;)V

    return-void

    :cond_9
    move v15, v3

    :goto_4
    move v14, v4

    .line 13
    sget-object v3, Lj$/time/format/u;->i:Ljava/util/HashMap;

    invoke-static {v14}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    move-result-object v4

    invoke-virtual {v3, v4}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Lj$/time/temporal/m;

    const/4 v4, 0x5

    const/4 v11, 0x2

    .line 14
    const-string v13, "Too many pattern letters: "

    move/from16 v22, v12

    const/4 v12, 0x4

    if-eqz v3, :cond_2b

    const/16 v5, 0x13

    if-eq v14, v8, :cond_2a

    const/16 v7, 0x51

    const/4 v8, 0x3

    if-eq v14, v7, :cond_1f

    const/16 v7, 0x53

    if-eq v14, v7, :cond_1e

    if-eq v14, v6, :cond_1c

    const/16 v6, 0x6b

    if-eq v14, v6, :cond_19

    const/16 v6, 0x71

    if-eq v14, v6, :cond_18

    const/16 v6, 0x73

    if-eq v14, v6, :cond_19

    const/16 v6, 0x75

    if-eq v14, v6, :cond_13

    const/16 v6, 0x79

    if-eq v14, v6, :cond_13

    const/16 v6, 0x67

    if-eq v14, v6, :cond_12

    const/16 v6, 0x68

    if-eq v14, v6, :cond_19

    const/16 v6, 0x6d

    if-eq v14, v6, :cond_19

    const/16 v6, 0x6e

    if-eq v14, v6, :cond_2a

    packed-switch v14, :pswitch_data_0

    packed-switch v14, :pswitch_data_1

    packed-switch v14, :pswitch_data_2

    if-ne v15, v9, :cond_a

    .line 15
    invoke-virtual {v0, v3}, Lj$/time/format/u;->l(Lj$/time/temporal/m;)V

    goto/16 :goto_c

    .line 16
    :cond_a
    invoke-virtual {v0, v3, v15}, Lj$/time/format/u;->m(Lj$/time/temporal/m;I)V

    goto/16 :goto_c

    :pswitch_0
    if-ne v15, v9, :cond_b

    .line 17
    new-instance v13, Lj$/time/format/r;

    const/16 v18, 0x0

    move/from16 v16, v15

    move/from16 v17, v15

    .line 18
    invoke-direct/range {v13 .. v18}, Lj$/time/format/r;-><init>(CIIII)V

    .line 19
    invoke-virtual {v0, v13}, Lj$/time/format/u;->k(Lj$/time/format/i;)V

    goto/16 :goto_c

    :cond_b
    if-ne v15, v11, :cond_18

    .line 20
    const-string v0, "Invalid pattern \"cc\""

    invoke-static {v0}, Lj$/time/f;->b(Ljava/lang/String;)V

    return-void

    :pswitch_1
    if-eq v15, v9, :cond_e

    if-eq v15, v11, :cond_e

    if-eq v15, v8, :cond_e

    if-eq v15, v12, :cond_d

    if-ne v15, v4, :cond_c

    .line 21
    sget-object v4, Lj$/time/format/TextStyle;->NARROW:Lj$/time/format/TextStyle;

    invoke-virtual {v0, v3, v4}, Lj$/time/format/u;->j(Lj$/time/temporal/m;Lj$/time/format/TextStyle;)V

    goto/16 :goto_c

    .line 22
    :cond_c
    invoke-static {v13, v14}, Lj$/time/f;->g(Ljava/lang/String;I)V

    return-void

    .line 23
    :cond_d
    sget-object v4, Lj$/time/format/TextStyle;->FULL:Lj$/time/format/TextStyle;

    invoke-virtual {v0, v3, v4}, Lj$/time/format/u;->j(Lj$/time/temporal/m;Lj$/time/format/TextStyle;)V

    goto/16 :goto_c

    .line 24
    :cond_e
    sget-object v4, Lj$/time/format/TextStyle;->SHORT:Lj$/time/format/TextStyle;

    invoke-virtual {v0, v3, v4}, Lj$/time/format/u;->j(Lj$/time/temporal/m;Lj$/time/format/TextStyle;)V

    goto/16 :goto_c

    :pswitch_2
    if-ne v15, v9, :cond_f

    .line 25
    invoke-virtual {v0, v3}, Lj$/time/format/u;->l(Lj$/time/temporal/m;)V

    goto/16 :goto_c

    .line 26
    :cond_f
    invoke-static {v13, v14}, Lj$/time/f;->g(Ljava/lang/String;I)V

    return-void

    :pswitch_3
    if-ne v15, v9, :cond_10

    .line 27
    invoke-virtual {v0, v3}, Lj$/time/format/u;->l(Lj$/time/temporal/m;)V

    goto/16 :goto_c

    :cond_10
    if-eq v15, v11, :cond_11

    if-eq v15, v8, :cond_11

    .line 28
    invoke-static {v13, v14}, Lj$/time/f;->g(Ljava/lang/String;I)V

    return-void

    .line 29
    :cond_11
    sget-object v4, Lj$/time/format/d0;->NOT_NEGATIVE:Lj$/time/format/d0;

    invoke-virtual {v0, v3, v15, v8, v4}, Lj$/time/format/u;->n(Lj$/time/temporal/m;IILj$/time/format/d0;)V

    goto/16 :goto_c

    .line 30
    :cond_12
    sget-object v4, Lj$/time/format/d0;->NORMAL:Lj$/time/format/d0;

    invoke-virtual {v0, v3, v15, v5, v4}, Lj$/time/format/u;->n(Lj$/time/temporal/m;IILj$/time/format/d0;)V

    goto/16 :goto_c

    :cond_13
    if-ne v15, v11, :cond_16

    .line 31
    sget-object v4, Lj$/time/format/o;->h:Lj$/time/LocalDate;

    .line 32
    const-string v5, "field"

    invoke-static {v3, v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 33
    const-string v5, "baseDate"

    invoke-static {v4, v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 34
    new-instance v16, Lj$/time/format/o;

    const/16 v21, 0x0

    const/16 v18, 0x2

    const/16 v19, 0x2

    move-object/from16 v17, v3

    move-object/from16 v20, v4

    .line 35
    invoke-direct/range {v16 .. v21}, Lj$/time/format/o;-><init>(Lj$/time/temporal/m;IILj$/time/LocalDate;I)V

    move-object/from16 v4, v16

    if-nez v20, :cond_15

    .line 36
    invoke-interface {v3}, Lj$/time/temporal/m;->range()Lj$/time/temporal/p;

    move-result-object v3

    const-wide/16 v5, 0x0

    invoke-virtual {v3, v5, v6}, Lj$/time/temporal/p;->e(J)Z

    move-result v3

    if-eqz v3, :cond_14

    .line 37
    sget-object v3, Lj$/time/format/i;->f:[J

    aget-wide v5, v3, v19

    const-wide/32 v7, 0x7fffffff

    cmp-long v3, v5, v7

    if-lez v3, :cond_15

    .line 38
    const-string v0, "Unable to add printer-parser as the range exceeds the capacity of an int"

    invoke-static {v0}, Lj$/time/f;->h(Ljava/lang/String;)V

    return-void

    .line 39
    :cond_14
    const-string v0, "The base value must be within the range of the field"

    invoke-static {v0}, Lj$/time/f;->b(Ljava/lang/String;)V

    return-void

    .line 40
    :cond_15
    invoke-virtual {v0, v4}, Lj$/time/format/u;->k(Lj$/time/format/i;)V

    goto/16 :goto_c

    :cond_16
    if-ge v15, v12, :cond_17

    .line 41
    sget-object v4, Lj$/time/format/d0;->NORMAL:Lj$/time/format/d0;

    invoke-virtual {v0, v3, v15, v5, v4}, Lj$/time/format/u;->n(Lj$/time/temporal/m;IILj$/time/format/d0;)V

    goto/16 :goto_c

    .line 42
    :cond_17
    sget-object v4, Lj$/time/format/d0;->EXCEEDS_PAD:Lj$/time/format/d0;

    invoke-virtual {v0, v3, v15, v5, v4}, Lj$/time/format/u;->n(Lj$/time/temporal/m;IILj$/time/format/d0;)V

    goto/16 :goto_c

    :cond_18
    :pswitch_4
    move v5, v9

    goto :goto_5

    :cond_19
    :pswitch_5
    if-ne v15, v9, :cond_1a

    .line 43
    invoke-virtual {v0, v3}, Lj$/time/format/u;->l(Lj$/time/temporal/m;)V

    goto/16 :goto_c

    :cond_1a
    if-ne v15, v11, :cond_1b

    .line 44
    invoke-virtual {v0, v3, v15}, Lj$/time/format/u;->m(Lj$/time/temporal/m;I)V

    goto/16 :goto_c

    .line 45
    :cond_1b
    invoke-static {v13, v14}, Lj$/time/f;->g(Ljava/lang/String;I)V

    return-void

    :cond_1c
    if-ne v15, v9, :cond_1d

    .line 46
    sget-object v4, Lj$/time/format/TextStyle;->SHORT:Lj$/time/format/TextStyle;

    invoke-virtual {v0, v3, v4}, Lj$/time/format/u;->j(Lj$/time/temporal/m;Lj$/time/format/TextStyle;)V

    goto/16 :goto_c

    .line 47
    :cond_1d
    invoke-static {v13, v14}, Lj$/time/f;->g(Ljava/lang/String;I)V

    return-void

    .line 48
    :cond_1e
    sget-object v3, Lj$/time/temporal/a;->NANO_OF_SECOND:Lj$/time/temporal/a;

    invoke-virtual {v0, v3, v15, v15, v2}, Lj$/time/format/u;->b(Lj$/time/temporal/a;IIZ)V

    goto/16 :goto_c

    :cond_1f
    :pswitch_6
    move v5, v2

    :goto_5
    if-eq v15, v9, :cond_26

    if-eq v15, v11, :cond_26

    if-eq v15, v8, :cond_24

    if-eq v15, v12, :cond_22

    if-ne v15, v4, :cond_21

    if-eqz v5, :cond_20

    .line 49
    sget-object v4, Lj$/time/format/TextStyle;->NARROW_STANDALONE:Lj$/time/format/TextStyle;

    goto :goto_6

    :cond_20
    sget-object v4, Lj$/time/format/TextStyle;->NARROW:Lj$/time/format/TextStyle;

    :goto_6
    invoke-virtual {v0, v3, v4}, Lj$/time/format/u;->j(Lj$/time/temporal/m;Lj$/time/format/TextStyle;)V

    goto/16 :goto_c

    .line 50
    :cond_21
    invoke-static {v13, v14}, Lj$/time/f;->g(Ljava/lang/String;I)V

    return-void

    :cond_22
    if-eqz v5, :cond_23

    .line 51
    sget-object v4, Lj$/time/format/TextStyle;->FULL_STANDALONE:Lj$/time/format/TextStyle;

    goto :goto_7

    :cond_23
    sget-object v4, Lj$/time/format/TextStyle;->FULL:Lj$/time/format/TextStyle;

    :goto_7
    invoke-virtual {v0, v3, v4}, Lj$/time/format/u;->j(Lj$/time/temporal/m;Lj$/time/format/TextStyle;)V

    goto/16 :goto_c

    :cond_24
    if-eqz v5, :cond_25

    .line 52
    sget-object v4, Lj$/time/format/TextStyle;->SHORT_STANDALONE:Lj$/time/format/TextStyle;

    goto :goto_8

    :cond_25
    sget-object v4, Lj$/time/format/TextStyle;->SHORT:Lj$/time/format/TextStyle;

    :goto_8
    invoke-virtual {v0, v3, v4}, Lj$/time/format/u;->j(Lj$/time/temporal/m;Lj$/time/format/TextStyle;)V

    goto/16 :goto_c

    :cond_26
    const/16 v4, 0x65

    if-ne v14, v4, :cond_27

    .line 53
    new-instance v13, Lj$/time/format/r;

    const/16 v18, 0x0

    move/from16 v16, v15

    move/from16 v17, v15

    .line 54
    invoke-direct/range {v13 .. v18}, Lj$/time/format/r;-><init>(CIIII)V

    .line 55
    invoke-virtual {v0, v13}, Lj$/time/format/u;->k(Lj$/time/format/i;)V

    goto/16 :goto_c

    :cond_27
    const/16 v4, 0x45

    if-ne v14, v4, :cond_28

    .line 56
    sget-object v4, Lj$/time/format/TextStyle;->SHORT:Lj$/time/format/TextStyle;

    invoke-virtual {v0, v3, v4}, Lj$/time/format/u;->j(Lj$/time/temporal/m;Lj$/time/format/TextStyle;)V

    goto/16 :goto_c

    :cond_28
    if-ne v15, v9, :cond_29

    .line 57
    invoke-virtual {v0, v3}, Lj$/time/format/u;->l(Lj$/time/temporal/m;)V

    goto/16 :goto_c

    .line 58
    :cond_29
    invoke-virtual {v0, v3, v11}, Lj$/time/format/u;->m(Lj$/time/temporal/m;I)V

    goto/16 :goto_c

    .line 59
    :cond_2a
    :pswitch_7
    sget-object v4, Lj$/time/format/d0;->NOT_NEGATIVE:Lj$/time/format/d0;

    invoke-virtual {v0, v3, v15, v5, v4}, Lj$/time/format/u;->n(Lj$/time/temporal/m;IILj$/time/format/d0;)V

    goto/16 :goto_c

    :cond_2b
    if-ne v14, v5, :cond_2e

    if-gt v15, v12, :cond_2d

    if-ne v15, v12, :cond_2c

    .line 60
    sget-object v3, Lj$/time/format/TextStyle;->FULL:Lj$/time/format/TextStyle;

    .line 61
    new-instance v4, Lj$/time/format/t;

    invoke-direct {v4, v3, v2}, Lj$/time/format/t;-><init>(Lj$/time/format/TextStyle;Z)V

    invoke-virtual {v0, v4}, Lj$/time/format/u;->c(Lj$/time/format/e;)I

    goto/16 :goto_c

    .line 62
    :cond_2c
    sget-object v3, Lj$/time/format/TextStyle;->SHORT:Lj$/time/format/TextStyle;

    .line 63
    new-instance v4, Lj$/time/format/t;

    invoke-direct {v4, v3, v2}, Lj$/time/format/t;-><init>(Lj$/time/format/TextStyle;Z)V

    invoke-virtual {v0, v4}, Lj$/time/format/u;->c(Lj$/time/format/e;)I

    goto/16 :goto_c

    .line 64
    :cond_2d
    invoke-static {v13, v14}, Lj$/time/f;->g(Ljava/lang/String;I)V

    return-void

    :cond_2e
    const/16 v3, 0x56

    if-ne v14, v3, :cond_30

    if-ne v15, v11, :cond_2f

    .line 65
    new-instance v3, Lj$/time/format/s;

    .line 66
    sget-object v4, Lj$/time/temporal/n;->a:Lj$/desugar/sun/nio/fs/n;

    .line 67
    const-string v5, "ZoneId()"

    invoke-direct {v3, v4, v5}, Lj$/time/format/s;-><init>(Lj$/time/temporal/TemporalQuery;Ljava/lang/String;)V

    invoke-virtual {v0, v3}, Lj$/time/format/u;->c(Lj$/time/format/e;)I

    goto/16 :goto_c

    .line 68
    :cond_2f
    const-string v0, "Pattern letter count must be 2: "

    invoke-static {v0, v14}, Lj$/time/f;->g(Ljava/lang/String;I)V

    return-void

    :cond_30
    const/16 v3, 0x76

    if-ne v14, v3, :cond_33

    if-ne v15, v9, :cond_31

    .line 69
    sget-object v3, Lj$/time/format/TextStyle;->SHORT:Lj$/time/format/TextStyle;

    .line 70
    new-instance v4, Lj$/time/format/t;

    invoke-direct {v4, v3, v9}, Lj$/time/format/t;-><init>(Lj$/time/format/TextStyle;Z)V

    invoke-virtual {v0, v4}, Lj$/time/format/u;->c(Lj$/time/format/e;)I

    goto/16 :goto_c

    :cond_31
    if-ne v15, v12, :cond_32

    .line 71
    sget-object v3, Lj$/time/format/TextStyle;->FULL:Lj$/time/format/TextStyle;

    .line 72
    new-instance v4, Lj$/time/format/t;

    invoke-direct {v4, v3, v9}, Lj$/time/format/t;-><init>(Lj$/time/format/TextStyle;Z)V

    invoke-virtual {v0, v4}, Lj$/time/format/u;->c(Lj$/time/format/e;)I

    goto/16 :goto_c

    .line 73
    :cond_32
    const-string v0, "Wrong number of  pattern letters: "

    invoke-static {v0, v14}, Lj$/time/f;->g(Ljava/lang/String;I)V

    return-void

    .line 74
    :cond_33
    const-string v3, "Z"

    const-string v5, "+0000"

    if-ne v14, v7, :cond_37

    if-ge v15, v12, :cond_34

    .line 75
    const-string v3, "+HHMM"

    invoke-virtual {v0, v3, v5}, Lj$/time/format/u;->g(Ljava/lang/String;Ljava/lang/String;)V

    goto/16 :goto_c

    :cond_34
    if-ne v15, v12, :cond_35

    .line 76
    sget-object v3, Lj$/time/format/TextStyle;->FULL:Lj$/time/format/TextStyle;

    invoke-virtual {v0, v3}, Lj$/time/format/u;->f(Lj$/time/format/TextStyle;)V

    goto/16 :goto_c

    :cond_35
    if-ne v15, v4, :cond_36

    .line 77
    const-string v4, "+HH:MM:ss"

    invoke-virtual {v0, v4, v3}, Lj$/time/format/u;->g(Ljava/lang/String;Ljava/lang/String;)V

    goto/16 :goto_c

    .line 78
    :cond_36
    invoke-static {v13, v14}, Lj$/time/f;->g(Ljava/lang/String;I)V

    return-void

    :cond_37
    const/16 v6, 0x4f

    if-ne v14, v6, :cond_3a

    if-ne v15, v9, :cond_38

    .line 79
    sget-object v3, Lj$/time/format/TextStyle;->SHORT:Lj$/time/format/TextStyle;

    invoke-virtual {v0, v3}, Lj$/time/format/u;->f(Lj$/time/format/TextStyle;)V

    goto/16 :goto_c

    :cond_38
    if-ne v15, v12, :cond_39

    .line 80
    sget-object v3, Lj$/time/format/TextStyle;->FULL:Lj$/time/format/TextStyle;

    invoke-virtual {v0, v3}, Lj$/time/format/u;->f(Lj$/time/format/TextStyle;)V

    goto/16 :goto_c

    .line 81
    :cond_39
    const-string v0, "Pattern letter count must be 1 or 4: "

    invoke-static {v0, v14}, Lj$/time/f;->g(Ljava/lang/String;I)V

    return-void

    :cond_3a
    const/16 v6, 0x58

    if-ne v14, v6, :cond_3d

    if-gt v15, v4, :cond_3c

    .line 82
    sget-object v4, Lj$/time/format/j;->d:[Ljava/lang/String;

    if-ne v15, v9, :cond_3b

    move v5, v2

    goto :goto_9

    :cond_3b
    move v5, v9

    :goto_9
    add-int/2addr v15, v5

    aget-object v4, v4, v15

    invoke-virtual {v0, v4, v3}, Lj$/time/format/u;->g(Ljava/lang/String;Ljava/lang/String;)V

    goto/16 :goto_c

    .line 83
    :cond_3c
    invoke-static {v13, v14}, Lj$/time/f;->g(Ljava/lang/String;I)V

    return-void

    :cond_3d
    const/16 v3, 0x78

    if-ne v14, v3, :cond_42

    if-gt v15, v4, :cond_41

    if-ne v15, v9, :cond_3e

    .line 84
    const-string v5, "+00"

    goto :goto_a

    :cond_3e
    rem-int/lit8 v3, v15, 0x2

    if-eqz v3, :cond_3f

    const-string v5, "+00:00"

    .line 85
    :cond_3f
    :goto_a
    sget-object v3, Lj$/time/format/j;->d:[Ljava/lang/String;

    if-ne v15, v9, :cond_40

    move v4, v2

    goto :goto_b

    :cond_40
    move v4, v9

    :goto_b
    add-int/2addr v15, v4

    aget-object v3, v3, v15

    invoke-virtual {v0, v3, v5}, Lj$/time/format/u;->g(Ljava/lang/String;Ljava/lang/String;)V

    goto :goto_c

    .line 86
    :cond_41
    invoke-static {v13, v14}, Lj$/time/f;->g(Ljava/lang/String;I)V

    return-void

    :cond_42
    const/16 v3, 0x57

    if-ne v14, v3, :cond_44

    if-gt v15, v9, :cond_43

    .line 87
    new-instance v13, Lj$/time/format/r;

    const/16 v18, 0x0

    move/from16 v16, v15

    move/from16 v17, v15

    .line 88
    invoke-direct/range {v13 .. v18}, Lj$/time/format/r;-><init>(CIIII)V

    .line 89
    invoke-virtual {v0, v13}, Lj$/time/format/u;->k(Lj$/time/format/i;)V

    goto :goto_c

    .line 90
    :cond_43
    invoke-static {v13, v14}, Lj$/time/f;->g(Ljava/lang/String;I)V

    return-void

    :cond_44
    const/16 v3, 0x77

    if-ne v14, v3, :cond_46

    if-gt v15, v11, :cond_45

    .line 91
    new-instance v13, Lj$/time/format/r;

    const/16 v17, 0x2

    const/16 v18, 0x0

    move/from16 v16, v15

    .line 92
    invoke-direct/range {v13 .. v18}, Lj$/time/format/r;-><init>(CIIII)V

    .line 93
    invoke-virtual {v0, v13}, Lj$/time/format/u;->k(Lj$/time/format/i;)V

    goto :goto_c

    .line 94
    :cond_45
    invoke-static {v13, v14}, Lj$/time/f;->g(Ljava/lang/String;I)V

    return-void

    :cond_46
    const/16 v3, 0x59

    if-ne v14, v3, :cond_48

    if-ne v15, v11, :cond_47

    .line 95
    new-instance v13, Lj$/time/format/r;

    const/16 v17, 0x2

    const/16 v18, 0x0

    move/from16 v16, v15

    .line 96
    invoke-direct/range {v13 .. v18}, Lj$/time/format/r;-><init>(CIIII)V

    .line 97
    invoke-virtual {v0, v13}, Lj$/time/format/u;->k(Lj$/time/format/i;)V

    goto :goto_c

    .line 98
    :cond_47
    new-instance v13, Lj$/time/format/r;

    const/16 v17, 0x13

    const/16 v18, 0x0

    move/from16 v16, v15

    .line 99
    invoke-direct/range {v13 .. v18}, Lj$/time/format/r;-><init>(CIIII)V

    .line 100
    invoke-virtual {v0, v13}, Lj$/time/format/u;->k(Lj$/time/format/i;)V

    :goto_c
    add-int/lit8 v3, v10, -0x1

    goto/16 :goto_f

    .line 101
    :cond_48
    const-string v0, "Unknown pattern letter: "

    invoke-static {v0, v14}, Lj$/time/f;->g(Ljava/lang/String;I)V

    return-void

    .line 102
    :cond_49
    const-string v5, "\'"

    const/16 v6, 0x27

    if-ne v4, v6, :cond_4e

    add-int/lit8 v3, v3, 0x1

    move v4, v3

    .line 103
    :goto_d
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    move-result v7

    if-ge v4, v7, :cond_4b

    .line 104
    invoke-virtual {v1, v4}, Ljava/lang/String;->charAt(I)C

    move-result v7

    if-ne v7, v6, :cond_4a

    add-int/lit8 v7, v4, 0x1

    .line 105
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    move-result v8

    if-ge v7, v8, :cond_4b

    invoke-virtual {v1, v7}, Ljava/lang/String;->charAt(I)C

    move-result v8

    if-ne v8, v6, :cond_4b

    move v4, v7

    :cond_4a
    add-int/2addr v4, v9

    goto :goto_d

    .line 106
    :cond_4b
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    move-result v7

    if-ge v4, v7, :cond_4d

    .line 107
    invoke-virtual {v1, v3, v4}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v3

    .line 108
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    move-result v7

    if-eqz v7, :cond_4c

    .line 109
    invoke-virtual {v0, v6}, Lj$/time/format/u;->d(C)V

    goto :goto_e

    .line 110
    :cond_4c
    const-string v6, "\'\'"

    invoke-virtual {v3, v6, v5}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v0, v3}, Lj$/time/format/u;->e(Ljava/lang/String;)V

    :goto_e
    move v3, v4

    goto :goto_f

    .line 111
    :cond_4d
    const-string v0, "Pattern ends with an incomplete string literal: "

    invoke-virtual {v0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Lj$/time/f;->b(Ljava/lang/String;)V

    goto :goto_10

    :cond_4e
    const/16 v6, 0x5b

    if-ne v4, v6, :cond_4f

    .line 112
    invoke-virtual {v0}, Lj$/time/format/u;->p()V

    goto :goto_f

    :cond_4f
    const/16 v6, 0x5d

    if-ne v4, v6, :cond_51

    .line 113
    iget-object v4, v0, Lj$/time/format/u;->a:Lj$/time/format/u;

    iget-object v4, v4, Lj$/time/format/u;->b:Lj$/time/format/u;

    if-eqz v4, :cond_50

    .line 114
    invoke-virtual {v0}, Lj$/time/format/u;->o()V

    goto :goto_f

    .line 115
    :cond_50
    const-string v0, "Pattern invalid as it contains ] without previous ["

    invoke-static {v0}, Lj$/time/f;->b(Ljava/lang/String;)V

    goto :goto_10

    :cond_51
    const/16 v6, 0x7b

    if-eq v4, v6, :cond_52

    const/16 v6, 0x7d

    if-eq v4, v6, :cond_52

    const/16 v6, 0x23

    if-eq v4, v6, :cond_52

    .line 116
    invoke-virtual {v0, v4}, Lj$/time/format/u;->d(C)V

    :goto_f
    add-int/2addr v3, v9

    goto/16 :goto_0

    .line 117
    :cond_52
    new-instance v0, Ljava/lang/IllegalArgumentException;

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "Pattern includes reserved character: \'"

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    invoke-virtual {v1, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0

    :cond_53
    :goto_10
    return-void

    nop

    :pswitch_data_0
    .packed-switch 0x44
        :pswitch_3
        :pswitch_6
        :pswitch_2
        :pswitch_1
        :pswitch_5
    .end packed-switch

    :pswitch_data_1
    .packed-switch 0x4b
        :pswitch_5
        :pswitch_4
        :pswitch_6
        :pswitch_7
    .end packed-switch

    :pswitch_data_2
    .packed-switch 0x63
        :pswitch_0
        :pswitch_5
        :pswitch_6
    .end packed-switch
.end method

.method public final i(Lj$/time/temporal/a;Ljava/util/HashMap;)V
    .locals 2

    .line 1
    const-string v0, "field"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    const-string v0, "textLookup"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    new-instance v0, Ljava/util/LinkedHashMap;

    .line 12
    .line 13
    invoke-direct {v0, p2}, Ljava/util/LinkedHashMap;-><init>(Ljava/util/Map;)V

    .line 14
    .line 15
    .line 16
    sget-object p2, Lj$/time/format/TextStyle;->FULL:Lj$/time/format/TextStyle;

    .line 17
    .line 18
    invoke-static {p2, v0}, Ljava/util/Collections;->singletonMap(Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/Map;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    new-instance v1, Lj$/nio/file/x;

    .line 23
    .line 24
    invoke-direct {v1, v0}, Lj$/nio/file/x;-><init>(Ljava/util/Map;)V

    .line 25
    .line 26
    .line 27
    new-instance v0, Lj$/time/format/a;

    .line 28
    .line 29
    invoke-direct {v0, v1}, Lj$/time/format/a;-><init>(Lj$/nio/file/x;)V

    .line 30
    .line 31
    .line 32
    new-instance v1, Lj$/time/format/q;

    .line 33
    .line 34
    invoke-direct {v1, p1, p2, v0}, Lj$/time/format/q;-><init>(Lj$/time/temporal/m;Lj$/time/format/TextStyle;Lj$/time/format/z;)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {p0, v1}, Lj$/time/format/u;->c(Lj$/time/format/e;)I

    .line 38
    .line 39
    .line 40
    return-void
.end method

.method public final j(Lj$/time/temporal/m;Lj$/time/format/TextStyle;)V
    .locals 2

    .line 1
    const-string v0, "field"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    const-string v0, "textStyle"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    new-instance v0, Lj$/time/format/q;

    .line 12
    .line 13
    sget-object v1, Lj$/time/format/z;->c:Lj$/time/format/z;

    .line 14
    .line 15
    invoke-direct {v0, p1, p2, v1}, Lj$/time/format/q;-><init>(Lj$/time/temporal/m;Lj$/time/format/TextStyle;Lj$/time/format/z;)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {p0, v0}, Lj$/time/format/u;->c(Lj$/time/format/e;)I

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final k(Lj$/time/format/i;)V
    .locals 5

    .line 1
    iget-object v0, p0, Lj$/time/format/u;->a:Lj$/time/format/u;

    .line 2
    .line 3
    iget v1, v0, Lj$/time/format/u;->g:I

    .line 4
    .line 5
    if-ltz v1, :cond_1

    .line 6
    .line 7
    iget-object v0, v0, Lj$/time/format/u;->c:Ljava/util/ArrayList;

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Lj$/time/format/i;

    .line 14
    .line 15
    iget v2, p1, Lj$/time/format/i;->b:I

    .line 16
    .line 17
    iget v3, p1, Lj$/time/format/i;->c:I

    .line 18
    .line 19
    if-ne v2, v3, :cond_0

    .line 20
    .line 21
    iget-object v2, p1, Lj$/time/format/i;->d:Lj$/time/format/d0;

    .line 22
    .line 23
    sget-object v4, Lj$/time/format/d0;->NOT_NEGATIVE:Lj$/time/format/d0;

    .line 24
    .line 25
    if-ne v2, v4, :cond_0

    .line 26
    .line 27
    invoke-virtual {v0, v3}, Lj$/time/format/i;->e(I)Lj$/time/format/i;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    invoke-virtual {p1}, Lj$/time/format/i;->d()Lj$/time/format/i;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    invoke-virtual {p0, p1}, Lj$/time/format/u;->c(Lj$/time/format/e;)I

    .line 36
    .line 37
    .line 38
    iget-object p1, p0, Lj$/time/format/u;->a:Lj$/time/format/u;

    .line 39
    .line 40
    iput v1, p1, Lj$/time/format/u;->g:I

    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_0
    invoke-virtual {v0}, Lj$/time/format/i;->d()Lj$/time/format/i;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    iget-object v2, p0, Lj$/time/format/u;->a:Lj$/time/format/u;

    .line 48
    .line 49
    invoke-virtual {p0, p1}, Lj$/time/format/u;->c(Lj$/time/format/e;)I

    .line 50
    .line 51
    .line 52
    move-result p1

    .line 53
    iput p1, v2, Lj$/time/format/u;->g:I

    .line 54
    .line 55
    :goto_0
    iget-object p0, p0, Lj$/time/format/u;->a:Lj$/time/format/u;

    .line 56
    .line 57
    iget-object p0, p0, Lj$/time/format/u;->c:Ljava/util/ArrayList;

    .line 58
    .line 59
    invoke-virtual {p0, v1, v0}, Ljava/util/ArrayList;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    goto :goto_1

    .line 63
    :cond_1
    invoke-virtual {p0, p1}, Lj$/time/format/u;->c(Lj$/time/format/e;)I

    .line 64
    .line 65
    .line 66
    move-result p0

    .line 67
    iput p0, v0, Lj$/time/format/u;->g:I

    .line 68
    .line 69
    :goto_1
    return-void
.end method

.method public final l(Lj$/time/temporal/m;)V
    .locals 4

    .line 1
    const-string v0, "field"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    new-instance v0, Lj$/time/format/i;

    .line 7
    .line 8
    const/16 v1, 0x13

    .line 9
    .line 10
    sget-object v2, Lj$/time/format/d0;->NORMAL:Lj$/time/format/d0;

    .line 11
    .line 12
    const/4 v3, 0x1

    .line 13
    invoke-direct {v0, p1, v3, v1, v2}, Lj$/time/format/i;-><init>(Lj$/time/temporal/m;IILj$/time/format/d0;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0, v0}, Lj$/time/format/u;->k(Lj$/time/format/i;)V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method public final m(Lj$/time/temporal/m;I)V
    .locals 2

    .line 1
    const-string v0, "field"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x1

    .line 7
    if-lt p2, v0, :cond_0

    .line 8
    .line 9
    const/16 v0, 0x13

    .line 10
    .line 11
    if-gt p2, v0, :cond_0

    .line 12
    .line 13
    new-instance v0, Lj$/time/format/i;

    .line 14
    .line 15
    sget-object v1, Lj$/time/format/d0;->NOT_NEGATIVE:Lj$/time/format/d0;

    .line 16
    .line 17
    invoke-direct {v0, p1, p2, p2, v1}, Lj$/time/format/i;-><init>(Lj$/time/temporal/m;IILj$/time/format/d0;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0, v0}, Lj$/time/format/u;->k(Lj$/time/format/i;)V

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    const-string p0, "The width must be from 1 to 19 inclusive but was "

    .line 25
    .line 26
    invoke-static {p0, p2}, Lj$/time/f;->i(Ljava/lang/String;I)V

    .line 27
    .line 28
    .line 29
    :goto_0
    return-void
.end method

.method public final n(Lj$/time/temporal/m;IILj$/time/format/d0;)V
    .locals 2

    .line 1
    if-ne p2, p3, :cond_0

    .line 2
    .line 3
    sget-object v0, Lj$/time/format/d0;->NOT_NEGATIVE:Lj$/time/format/d0;

    .line 4
    .line 5
    if-ne p4, v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1, p3}, Lj$/time/format/u;->m(Lj$/time/temporal/m;I)V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const-string v0, "field"

    .line 12
    .line 13
    invoke-static {p1, v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    const-string v0, "signStyle"

    .line 17
    .line 18
    invoke-static {p4, v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    const/4 v0, 0x1

    .line 22
    if-lt p2, v0, :cond_3

    .line 23
    .line 24
    const/16 v1, 0x13

    .line 25
    .line 26
    if-gt p2, v1, :cond_3

    .line 27
    .line 28
    if-lt p3, v0, :cond_2

    .line 29
    .line 30
    if-gt p3, v1, :cond_2

    .line 31
    .line 32
    if-lt p3, p2, :cond_1

    .line 33
    .line 34
    new-instance v0, Lj$/time/format/i;

    .line 35
    .line 36
    invoke-direct {v0, p1, p2, p3, p4}, Lj$/time/format/i;-><init>(Lj$/time/temporal/m;IILj$/time/format/d0;)V

    .line 37
    .line 38
    .line 39
    invoke-virtual {p0, v0}, Lj$/time/format/u;->k(Lj$/time/format/i;)V

    .line 40
    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 44
    .line 45
    new-instance p1, Ljava/lang/StringBuilder;

    .line 46
    .line 47
    const-string p4, "The maximum width must exceed or equal the minimum width but "

    .line 48
    .line 49
    invoke-direct {p1, p4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {p1, p3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 53
    .line 54
    .line 55
    const-string p3, " < "

    .line 56
    .line 57
    invoke-virtual {p1, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 58
    .line 59
    .line 60
    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 61
    .line 62
    .line 63
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    throw p0

    .line 71
    :cond_2
    const-string p0, "The maximum width must be from 1 to 19 inclusive but was "

    .line 72
    .line 73
    invoke-static {p0, p3}, Lj$/time/f;->i(Ljava/lang/String;I)V

    .line 74
    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_3
    const-string p0, "The minimum width must be from 1 to 19 inclusive but was "

    .line 78
    .line 79
    invoke-static {p0, p2}, Lj$/time/f;->i(Ljava/lang/String;I)V

    .line 80
    .line 81
    .line 82
    :goto_0
    return-void
.end method

.method public final o()V
    .locals 3

    .line 1
    iget-object v0, p0, Lj$/time/format/u;->a:Lj$/time/format/u;

    .line 2
    .line 3
    iget-object v1, v0, Lj$/time/format/u;->b:Lj$/time/format/u;

    .line 4
    .line 5
    if-eqz v1, :cond_1

    .line 6
    .line 7
    iget-object v0, v0, Lj$/time/format/u;->c:Ljava/util/ArrayList;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    iget-object v1, p0, Lj$/time/format/u;->a:Lj$/time/format/u;

    .line 14
    .line 15
    if-lez v0, :cond_0

    .line 16
    .line 17
    new-instance v0, Lj$/time/format/d;

    .line 18
    .line 19
    iget-object v2, v1, Lj$/time/format/u;->c:Ljava/util/ArrayList;

    .line 20
    .line 21
    iget-boolean v1, v1, Lj$/time/format/u;->d:Z

    .line 22
    .line 23
    invoke-direct {v0, v2, v1}, Lj$/time/format/d;-><init>(Ljava/util/ArrayList;Z)V

    .line 24
    .line 25
    .line 26
    iget-object v1, p0, Lj$/time/format/u;->a:Lj$/time/format/u;

    .line 27
    .line 28
    iget-object v1, v1, Lj$/time/format/u;->b:Lj$/time/format/u;

    .line 29
    .line 30
    iput-object v1, p0, Lj$/time/format/u;->a:Lj$/time/format/u;

    .line 31
    .line 32
    invoke-virtual {p0, v0}, Lj$/time/format/u;->c(Lj$/time/format/e;)I

    .line 33
    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    iget-object v0, v1, Lj$/time/format/u;->b:Lj$/time/format/u;

    .line 37
    .line 38
    iput-object v0, p0, Lj$/time/format/u;->a:Lj$/time/format/u;

    .line 39
    .line 40
    :goto_0
    return-void

    .line 41
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 42
    .line 43
    const-string v0, "Cannot call optionalEnd() as there was no previous call to optionalStart()"

    .line 44
    .line 45
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    throw p0
.end method

.method public final p()V
    .locals 2

    .line 1
    iget-object v0, p0, Lj$/time/format/u;->a:Lj$/time/format/u;

    .line 2
    .line 3
    const/4 v1, -0x1

    .line 4
    iput v1, v0, Lj$/time/format/u;->g:I

    .line 5
    .line 6
    new-instance v1, Lj$/time/format/u;

    .line 7
    .line 8
    invoke-direct {v1, v0}, Lj$/time/format/u;-><init>(Lj$/time/format/u;)V

    .line 9
    .line 10
    .line 11
    iput-object v1, p0, Lj$/time/format/u;->a:Lj$/time/format/u;

    .line 12
    .line 13
    return-void
.end method

.method public final q(Lj$/time/format/c0;Lj$/time/chrono/r;)Lj$/time/format/DateTimeFormatter;
    .locals 1

    .line 1
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0, v0, p1, p2}, Lj$/time/format/u;->r(Ljava/util/Locale;Lj$/time/format/c0;Lj$/time/chrono/r;)Lj$/time/format/DateTimeFormatter;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final r(Ljava/util/Locale;Lj$/time/format/c0;Lj$/time/chrono/r;)Lj$/time/format/DateTimeFormatter;
    .locals 7

    .line 1
    const-string v0, "locale"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    :goto_0
    iget-object v0, p0, Lj$/time/format/u;->a:Lj$/time/format/u;

    .line 7
    .line 8
    iget-object v0, v0, Lj$/time/format/u;->b:Lj$/time/format/u;

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0}, Lj$/time/format/u;->o()V

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    new-instance v1, Lj$/time/format/d;

    .line 17
    .line 18
    iget-object p0, p0, Lj$/time/format/u;->c:Ljava/util/ArrayList;

    .line 19
    .line 20
    const/4 v0, 0x0

    .line 21
    invoke-direct {v1, p0, v0}, Lj$/time/format/d;-><init>(Ljava/util/ArrayList;Z)V

    .line 22
    .line 23
    .line 24
    new-instance v0, Lj$/time/format/DateTimeFormatter;

    .line 25
    .line 26
    sget-object v3, Lj$/time/format/a0;->a:Lj$/time/format/a0;

    .line 27
    .line 28
    const/4 v6, 0x0

    .line 29
    move-object v2, p1

    .line 30
    move-object v4, p2

    .line 31
    move-object v5, p3

    .line 32
    invoke-direct/range {v0 .. v6}, Lj$/time/format/DateTimeFormatter;-><init>(Lj$/time/format/d;Ljava/util/Locale;Lj$/time/format/a0;Lj$/time/format/c0;Lj$/time/chrono/r;Lj$/time/ZoneId;)V

    .line 33
    .line 34
    .line 35
    return-object v0
.end method
