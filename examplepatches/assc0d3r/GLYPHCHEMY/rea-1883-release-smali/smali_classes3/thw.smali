.class public final Lthw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lthr;


# static fields
.field public static final a:Lxhg;

.field public static final b:Ljava/util/regex/Pattern;

.field public static final i:Lswf;


# instance fields
.field public final c:Landroid/content/Context;

.field public final d:Lesx;

.field public final e:Ljava/util/Locale;

.field public final f:Labjq;

.field public final g:Lmph;

.field public final h:Ltho;

.field private final j:Ladci;

.field private final k:Lsmr;

.field private final l:Ljava/lang/String;

.field private final m:I

.field private final n:Lswv;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lswf;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lthw;->i:Lswf;

    .line 7
    .line 8
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/s3/connection/S3AsrConnectionImpl"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Lthw;->a:Lxhg;

    .line 15
    .line 16
    const-string v0, "^(\\d+\\.\\d+).*$"

    .line 17
    .line 18
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    const-string v1, "compile(...)"

    .line 23
    .line 24
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    sput-object v0, Lthw;->b:Ljava/util/regex/Pattern;

    .line 28
    .line 29
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lesx;Ljava/util/Locale;Lswv;Labjq;Ladci;Lmph;Ltho;)V
    .locals 1

    .line 1
    const-string v0, "keyboardConfig"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "stub"

    .line 7
    .line 8
    invoke-static {p5, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "lightweightScope"

    .line 12
    .line 13
    invoke-static {p6, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string v0, "clock"

    .line 17
    .line 18
    invoke-static {p7, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 22
    .line 23
    .line 24
    iput-object p1, p0, Lthw;->c:Landroid/content/Context;

    .line 25
    .line 26
    iput-object p2, p0, Lthw;->d:Lesx;

    .line 27
    .line 28
    iput-object p3, p0, Lthw;->e:Ljava/util/Locale;

    .line 29
    .line 30
    iput-object p4, p0, Lthw;->n:Lswv;

    .line 31
    .line 32
    iput-object p5, p0, Lthw;->f:Labjq;

    .line 33
    .line 34
    iput-object p6, p0, Lthw;->j:Ladci;

    .line 35
    .line 36
    iput-object p7, p0, Lthw;->g:Lmph;

    .line 37
    .line 38
    iput-object p8, p0, Lthw;->h:Ltho;

    .line 39
    .line 40
    new-instance p2, Lsmr;

    .line 41
    .line 42
    invoke-direct {p2, p1}, Lsmr;-><init>(Landroid/content/Context;)V

    .line 43
    .line 44
    .line 45
    iput-object p2, p0, Lthw;->k:Lsmr;

    .line 46
    .line 47
    invoke-static {p1}, Lskm;->f(Landroid/content/Context;)Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object p2

    .line 51
    const-string p3, "getVersionName(...)"

    .line 52
    .line 53
    invoke-static {p2, p3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    invoke-interface {p2}, Ljava/lang/CharSequence;->length()I

    .line 57
    .line 58
    .line 59
    move-result p3

    .line 60
    const-string p4, "-1"

    .line 61
    .line 62
    if-eqz p3, :cond_0

    .line 63
    .line 64
    sget-object p3, Lthw;->b:Ljava/util/regex/Pattern;

    .line 65
    .line 66
    invoke-virtual {p3, p2}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 67
    .line 68
    .line 69
    move-result-object p2

    .line 70
    const-string p3, "matcher(...)"

    .line 71
    .line 72
    invoke-static {p2, p3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    invoke-virtual {p2}, Ljava/util/regex/Matcher;->find()Z

    .line 76
    .line 77
    .line 78
    move-result p3

    .line 79
    if-eqz p3, :cond_0

    .line 80
    .line 81
    const/4 p3, 0x1

    .line 82
    invoke-virtual {p2, p3}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object p2

    .line 86
    if-eqz p2, :cond_0

    .line 87
    .line 88
    invoke-interface {p2}, Ljava/lang/CharSequence;->length()I

    .line 89
    .line 90
    .line 91
    move-result p3

    .line 92
    if-eqz p3, :cond_0

    .line 93
    .line 94
    move-object p4, p2

    .line 95
    :cond_0
    iput-object p4, p0, Lthw;->l:Ljava/lang/String;

    .line 96
    .line 97
    invoke-static {p1}, Lqjq;->a(Landroid/content/Context;)Lqjq;

    .line 98
    .line 99
    .line 100
    const/4 p1, 0x2

    .line 101
    iput p1, p0, Lthw;->m:I

    .line 102
    .line 103
    return-void
.end method

.method public static final a(Ljava/util/Locale;)Labjc;
    .locals 4

    .line 1
    sget-object v0, Labjc;->a:Labjc;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const-string v1, "builder"

    .line 8
    .line 9
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v0}, Laawz;->O()V

    .line 13
    .line 14
    .line 15
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 16
    .line 17
    check-cast v1, Labjc;

    .line 18
    .line 19
    iget v2, v1, Labjc;->b:I

    .line 20
    .line 21
    or-int/lit8 v2, v2, 0x2

    .line 22
    .line 23
    iput v2, v1, Labjc;->b:I

    .line 24
    .line 25
    const/4 v2, 0x1

    .line 26
    iput v2, v1, Labjc;->d:I

    .line 27
    .line 28
    invoke-virtual {p0}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    const-string v1, "toLanguageTag(...)"

    .line 33
    .line 34
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {p0}, Ljava/lang/String;->hashCode()I

    .line 38
    .line 39
    .line 40
    move-result v1

    .line 41
    const v3, 0x6e72b6a

    .line 42
    .line 43
    .line 44
    if-eq v1, v3, :cond_1

    .line 45
    .line 46
    const v3, 0x6e72c02

    .line 47
    .line 48
    .line 49
    if-eq v1, v3, :cond_0

    .line 50
    .line 51
    const v3, 0x6e72d82

    .line 52
    .line 53
    .line 54
    if-ne v1, v3, :cond_2

    .line 55
    .line 56
    const-string v1, "zh-TW"

    .line 57
    .line 58
    invoke-virtual {p0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 59
    .line 60
    .line 61
    move-result v1

    .line 62
    if-eqz v1, :cond_2

    .line 63
    .line 64
    const-string p0, "zh-Hant"

    .line 65
    .line 66
    goto :goto_0

    .line 67
    :cond_0
    const-string v1, "zh-HK"

    .line 68
    .line 69
    invoke-virtual {p0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 70
    .line 71
    .line 72
    move-result v1

    .line 73
    if-eqz v1, :cond_2

    .line 74
    .line 75
    const-string p0, "yue"

    .line 76
    .line 77
    goto :goto_0

    .line 78
    :cond_1
    const-string v1, "zh-CN"

    .line 79
    .line 80
    invoke-virtual {p0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 81
    .line 82
    .line 83
    move-result v1

    .line 84
    if-eqz v1, :cond_2

    .line 85
    .line 86
    const-string p0, "zh-Hans"

    .line 87
    .line 88
    :cond_2
    :goto_0
    const-string v1, "value"

    .line 89
    .line 90
    invoke-static {p0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    invoke-virtual {v0}, Laawz;->O()V

    .line 94
    .line 95
    .line 96
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 97
    .line 98
    check-cast v1, Labjc;

    .line 99
    .line 100
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    iget v3, v1, Labjc;->b:I

    .line 104
    .line 105
    or-int/2addr v3, v2

    .line 106
    iput v3, v1, Labjc;->b:I

    .line 107
    .line 108
    iput-object p0, v1, Labjc;->c:Ljava/lang/String;

    .line 109
    .line 110
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    const-string v0, "build(...)"

    .line 115
    .line 116
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 117
    .line 118
    .line 119
    check-cast p0, Labjc;

    .line 120
    .line 121
    return-object p0
.end method


# virtual methods
.method public final b(Ljava/lang/Long;Lacvx;)Ljava/lang/Object;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    instance-of v2, v1, Lths;

    .line 6
    .line 7
    if-eqz v2, :cond_0

    .line 8
    .line 9
    move-object v2, v1

    .line 10
    check-cast v2, Lths;

    .line 11
    .line 12
    iget v3, v2, Lths;->e:I

    .line 13
    .line 14
    const/high16 v4, -0x80000000

    .line 15
    .line 16
    and-int v5, v3, v4

    .line 17
    .line 18
    if-eqz v5, :cond_0

    .line 19
    .line 20
    sub-int/2addr v3, v4

    .line 21
    iput v3, v2, Lths;->e:I

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    new-instance v2, Lths;

    .line 25
    .line 26
    invoke-direct {v2, v0, v1}, Lths;-><init>(Lthw;Lacvx;)V

    .line 27
    .line 28
    .line 29
    :goto_0
    iget-object v1, v2, Lths;->c:Ljava/lang/Object;

    .line 30
    .line 31
    sget-object v3, Lacwf;->a:Lacwf;

    .line 32
    .line 33
    iget v4, v2, Lths;->e:I

    .line 34
    .line 35
    const-string v5, "builder"

    .line 36
    .line 37
    const/4 v6, 0x2

    .line 38
    const-string v7, "build(...)"

    .line 39
    .line 40
    const/4 v8, 0x0

    .line 41
    const/4 v9, 0x1

    .line 42
    if-eqz v4, :cond_3

    .line 43
    .line 44
    if-eq v4, v9, :cond_2

    .line 45
    .line 46
    if-ne v4, v6, :cond_1

    .line 47
    .line 48
    iget-object v3, v2, Lths;->b:Ljava/lang/Object;

    .line 49
    .line 50
    check-cast v3, Laegx;

    .line 51
    .line 52
    iget-object v4, v2, Lths;->g:Laaql;

    .line 53
    .line 54
    iget-object v6, v2, Lths;->f:Laaql;

    .line 55
    .line 56
    iget-object v2, v2, Lths;->a:Ljava/lang/Object;

    .line 57
    .line 58
    check-cast v2, Laaql;

    .line 59
    .line 60
    invoke-static {v1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    goto/16 :goto_4

    .line 64
    .line 65
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 66
    .line 67
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 68
    .line 69
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    throw v0

    .line 73
    :cond_2
    iget-object v4, v2, Lths;->h:Laegx;

    .line 74
    .line 75
    iget-object v10, v2, Lths;->b:Ljava/lang/Object;

    .line 76
    .line 77
    check-cast v10, Laaql;

    .line 78
    .line 79
    iget-object v11, v2, Lths;->g:Laaql;

    .line 80
    .line 81
    iget-object v12, v2, Lths;->f:Laaql;

    .line 82
    .line 83
    iget-object v13, v2, Lths;->a:Ljava/lang/Object;

    .line 84
    .line 85
    check-cast v13, Ladco;

    .line 86
    .line 87
    invoke-static {v1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 88
    .line 89
    .line 90
    move/from16 p2, v6

    .line 91
    .line 92
    move-object v6, v11

    .line 93
    move-object v11, v12

    .line 94
    goto/16 :goto_3

    .line 95
    .line 96
    :cond_3
    invoke-static {v1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 97
    .line 98
    .line 99
    iget-object v1, v0, Lthw;->j:Ladci;

    .line 100
    .line 101
    new-instance v4, Lsfz;

    .line 102
    .line 103
    const/16 v10, 0x9

    .line 104
    .line 105
    invoke-direct {v4, v0, v8, v10}, Lsfz;-><init>(Lthw;Lacvx;I)V

    .line 106
    .line 107
    .line 108
    const/4 v10, 0x0

    .line 109
    const/4 v11, 0x3

    .line 110
    invoke-static {v1, v8, v10, v4, v11}, Lacyz;->m(Ladci;Lacwc;ILacxw;I)Ladco;

    .line 111
    .line 112
    .line 113
    move-result-object v4

    .line 114
    new-instance v12, Lsfz;

    .line 115
    .line 116
    const/16 v13, 0xa

    .line 117
    .line 118
    invoke-direct {v12, v0, v8, v13, v8}, Lsfz;-><init>(Lthw;Lacvx;I[B)V

    .line 119
    .line 120
    .line 121
    invoke-static {v1, v8, v10, v12, v11}, Lacyz;->m(Ladci;Lacwc;ILacxw;I)Ladco;

    .line 122
    .line 123
    .line 124
    move-result-object v13

    .line 125
    iget-object v1, v0, Lthw;->c:Landroid/content/Context;

    .line 126
    .line 127
    invoke-static {v1}, Lvki;->aO(Landroid/content/Context;)Ljava/util/List;

    .line 128
    .line 129
    .line 130
    move-result-object v10

    .line 131
    const-string v11, "getSecondaryVoiceLanguages(...)"

    .line 132
    .line 133
    invoke-static {v10, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 134
    .line 135
    .line 136
    invoke-interface {v10}, Ljava/util/Collection;->isEmpty()Z

    .line 137
    .line 138
    .line 139
    move-result v10

    .line 140
    if-eq v9, v10, :cond_4

    .line 141
    .line 142
    const-string v10, "multi-recognizer"

    .line 143
    .line 144
    goto :goto_1

    .line 145
    :cond_4
    const-string v10, "recognizer"

    .line 146
    .line 147
    :goto_1
    if-eqz p1, :cond_5

    .line 148
    .line 149
    iget-object v11, v0, Lthw;->g:Lmph;

    .line 150
    .line 151
    invoke-interface {v11}, Lmph;->a()J

    .line 152
    .line 153
    .line 154
    move-result-wide v11

    .line 155
    invoke-virtual/range {p1 .. p1}, Ljava/lang/Long;->longValue()J

    .line 156
    .line 157
    .line 158
    move-result-wide v14

    .line 159
    sub-long/2addr v11, v14

    .line 160
    invoke-static {v11, v12}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 161
    .line 162
    .line 163
    move-result-object v11

    .line 164
    const-string v12, "ofMillis(...)"

    .line 165
    .line 166
    invoke-static {v11, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 167
    .line 168
    .line 169
    invoke-static {}, Lacjv;->n()Labiy;

    .line 170
    .line 171
    .line 172
    move-result-object v12

    .line 173
    invoke-virtual {v12}, Laaxe;->q()Laawz;

    .line 174
    .line 175
    .line 176
    move-result-object v12

    .line 177
    invoke-virtual {v11}, Lj$/time/Duration;->toMillis()J

    .line 178
    .line 179
    .line 180
    move-result-wide v14

    .line 181
    invoke-virtual {v12}, Laawz;->O()V

    .line 182
    .line 183
    .line 184
    iget-object v11, v12, Laawz;->b:Laaxe;

    .line 185
    .line 186
    check-cast v11, Labiy;

    .line 187
    .line 188
    move/from16 p2, v6

    .line 189
    .line 190
    iget v6, v11, Labiy;->b:I

    .line 191
    .line 192
    or-int/lit16 v6, v6, 0x80

    .line 193
    .line 194
    iput v6, v11, Labiy;->b:I

    .line 195
    .line 196
    iput-wide v14, v11, Labiy;->f:J

    .line 197
    .line 198
    invoke-virtual {v12}, Laawz;->J()Laaxe;

    .line 199
    .line 200
    .line 201
    move-result-object v6

    .line 202
    check-cast v6, Labiy;

    .line 203
    .line 204
    goto :goto_2

    .line 205
    :cond_5
    move/from16 p2, v6

    .line 206
    .line 207
    invoke-static {}, Lacjv;->n()Labiy;

    .line 208
    .line 209
    .line 210
    move-result-object v6

    .line 211
    :goto_2
    invoke-static {v6}, Lacyo;->c(Ljava/lang/Object;)V

    .line 212
    .line 213
    .line 214
    sget-object v11, Labjf;->a:Labjf;

    .line 215
    .line 216
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    .line 217
    .line 218
    .line 219
    move-result-object v11

    .line 220
    check-cast v11, Laaxb;

    .line 221
    .line 222
    invoke-static {v11}, Lzzp;->a(Laaxb;)Laaql;

    .line 223
    .line 224
    .line 225
    move-result-object v11

    .line 226
    iget-object v12, v11, Laaql;->a:Ljava/lang/Object;

    .line 227
    .line 228
    move-object v14, v12

    .line 229
    check-cast v14, Laawz;

    .line 230
    .line 231
    invoke-virtual {v14}, Laawz;->O()V

    .line 232
    .line 233
    .line 234
    check-cast v12, Laaxb;

    .line 235
    .line 236
    iget-object v15, v12, Laaxb;->b:Laaxe;

    .line 237
    .line 238
    check-cast v15, Labjf;

    .line 239
    .line 240
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 241
    .line 242
    .line 243
    iget v8, v15, Labjf;->b:I

    .line 244
    .line 245
    or-int/2addr v8, v9

    .line 246
    iput v8, v15, Labjf;->b:I

    .line 247
    .line 248
    iput-object v10, v15, Labjf;->c:Ljava/lang/String;

    .line 249
    .line 250
    invoke-virtual {v14}, Laawz;->O()V

    .line 251
    .line 252
    .line 253
    iget-object v8, v12, Laaxb;->b:Laaxe;

    .line 254
    .line 255
    check-cast v8, Labjf;

    .line 256
    .line 257
    iget v10, v8, Labjf;->b:I

    .line 258
    .line 259
    or-int/lit8 v10, v10, 0x2

    .line 260
    .line 261
    iput v10, v8, Labjf;->b:I

    .line 262
    .line 263
    iput-boolean v9, v8, Labjf;->d:Z

    .line 264
    .line 265
    sget-object v8, Labiy;->g:Laegx;

    .line 266
    .line 267
    const-string v10, "audioInfo"

    .line 268
    .line 269
    invoke-static {v8, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 270
    .line 271
    .line 272
    invoke-virtual {v11, v8, v6}, Laaql;->b(Laegx;Ljava/lang/Object;)V

    .line 273
    .line 274
    .line 275
    sget-object v6, Labjd;->l:Laegx;

    .line 276
    .line 277
    const-string v8, "clientInfo"

    .line 278
    .line 279
    invoke-static {v6, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 280
    .line 281
    .line 282
    sget-object v8, Labjd;->a:Labjd;

    .line 283
    .line 284
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 285
    .line 286
    .line 287
    move-result-object v8

    .line 288
    invoke-static {v8, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 289
    .line 290
    .line 291
    invoke-virtual {v8}, Laawz;->O()V

    .line 292
    .line 293
    .line 294
    iget-object v10, v8, Laawz;->b:Laaxe;

    .line 295
    .line 296
    check-cast v10, Labjd;

    .line 297
    .line 298
    const-string v12, "Android"

    .line 299
    .line 300
    invoke-static {v12}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 301
    .line 302
    .line 303
    iget v14, v10, Labjd;->b:I

    .line 304
    .line 305
    or-int/lit8 v14, v14, 0x4

    .line 306
    .line 307
    iput v14, v10, Labjd;->b:I

    .line 308
    .line 309
    iput-object v12, v10, Labjd;->c:Ljava/lang/String;

    .line 310
    .line 311
    invoke-virtual {v8}, Laawz;->O()V

    .line 312
    .line 313
    .line 314
    iget-object v10, v8, Laawz;->b:Laaxe;

    .line 315
    .line 316
    check-cast v10, Labjd;

    .line 317
    .line 318
    const-string v12, "gboard"

    .line 319
    .line 320
    invoke-static {v12}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 321
    .line 322
    .line 323
    iget v14, v10, Labjd;->b:I

    .line 324
    .line 325
    or-int/lit8 v14, v14, 0x10

    .line 326
    .line 327
    iput v14, v10, Labjd;->b:I

    .line 328
    .line 329
    iput-object v12, v10, Labjd;->e:Ljava/lang/String;

    .line 330
    .line 331
    iget-object v10, v0, Lthw;->d:Lesx;

    .line 332
    .line 333
    iget-object v12, v10, Lesx;->h:Ljava/lang/String;

    .line 334
    .line 335
    const-string v14, "getForegroundPackage(...)"

    .line 336
    .line 337
    invoke-static {v12, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 338
    .line 339
    .line 340
    invoke-static {v1}, Lqjq;->a(Landroid/content/Context;)Lqjq;

    .line 341
    .line 342
    .line 343
    move-result-object v1

    .line 344
    invoke-virtual {v1, v12}, Lqjq;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 345
    .line 346
    .line 347
    move-result-object v1

    .line 348
    const-string v14, "getLoggablePackageName(...)"

    .line 349
    .line 350
    invoke-static {v1, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 351
    .line 352
    .line 353
    invoke-static {v1, v12}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 354
    .line 355
    .line 356
    move-result v1

    .line 357
    const-string v14, "value"

    .line 358
    .line 359
    if-eqz v1, :cond_6

    .line 360
    .line 361
    invoke-static {v12, v14}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 362
    .line 363
    .line 364
    invoke-virtual {v8}, Laawz;->O()V

    .line 365
    .line 366
    .line 367
    iget-object v1, v8, Laawz;->b:Laaxe;

    .line 368
    .line 369
    check-cast v1, Labjd;

    .line 370
    .line 371
    invoke-static {v12}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 372
    .line 373
    .line 374
    iget v15, v1, Labjd;->b:I

    .line 375
    .line 376
    or-int/lit16 v15, v15, 0x800

    .line 377
    .line 378
    iput v15, v1, Labjd;->b:I

    .line 379
    .line 380
    iput-object v12, v1, Labjd;->h:Ljava/lang/String;

    .line 381
    .line 382
    :cond_6
    iget-object v1, v0, Lthw;->l:Ljava/lang/String;

    .line 383
    .line 384
    invoke-static {v1, v14}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 385
    .line 386
    .line 387
    invoke-virtual {v8}, Laawz;->O()V

    .line 388
    .line 389
    .line 390
    iget-object v12, v8, Laawz;->b:Laaxe;

    .line 391
    .line 392
    check-cast v12, Labjd;

    .line 393
    .line 394
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 395
    .line 396
    .line 397
    iget v15, v12, Labjd;->b:I

    .line 398
    .line 399
    or-int/lit8 v15, v15, 0x20

    .line 400
    .line 401
    iput v15, v12, Labjd;->b:I

    .line 402
    .line 403
    iput-object v1, v12, Labjd;->f:Ljava/lang/String;

    .line 404
    .line 405
    invoke-virtual {v8}, Laawz;->O()V

    .line 406
    .line 407
    .line 408
    iget-object v1, v8, Laawz;->b:Laaxe;

    .line 409
    .line 410
    check-cast v1, Labjd;

    .line 411
    .line 412
    iput v9, v1, Labjd;->k:I

    .line 413
    .line 414
    iget v12, v1, Labjd;->b:I

    .line 415
    .line 416
    const/high16 v15, 0x40000

    .line 417
    .line 418
    or-int/2addr v12, v15

    .line 419
    iput v12, v1, Labjd;->b:I

    .line 420
    .line 421
    sget-object v1, Landroid/os/Build;->DISPLAY:Ljava/lang/String;

    .line 422
    .line 423
    const-string v12, "DISPLAY"

    .line 424
    .line 425
    invoke-static {v1, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 426
    .line 427
    .line 428
    invoke-static {v1, v14}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 429
    .line 430
    .line 431
    invoke-virtual {v8}, Laawz;->O()V

    .line 432
    .line 433
    .line 434
    iget-object v12, v8, Laawz;->b:Laaxe;

    .line 435
    .line 436
    check-cast v12, Labjd;

    .line 437
    .line 438
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 439
    .line 440
    .line 441
    iget v15, v12, Labjd;->b:I

    .line 442
    .line 443
    or-int/lit8 v15, v15, 0x8

    .line 444
    .line 445
    iput v15, v12, Labjd;->b:I

    .line 446
    .line 447
    iput-object v1, v12, Labjd;->d:Ljava/lang/String;

    .line 448
    .line 449
    sget-object v1, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 450
    .line 451
    const-string v12, "MODEL"

    .line 452
    .line 453
    invoke-static {v1, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 454
    .line 455
    .line 456
    invoke-static {v1, v14}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 457
    .line 458
    .line 459
    invoke-virtual {v8}, Laawz;->O()V

    .line 460
    .line 461
    .line 462
    iget-object v12, v8, Laawz;->b:Laaxe;

    .line 463
    .line 464
    check-cast v12, Labjd;

    .line 465
    .line 466
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 467
    .line 468
    .line 469
    iget v15, v12, Labjd;->b:I

    .line 470
    .line 471
    or-int/lit8 v15, v15, 0x40

    .line 472
    .line 473
    iput v15, v12, Labjd;->b:I

    .line 474
    .line 475
    iput-object v1, v12, Labjd;->g:Ljava/lang/String;

    .line 476
    .line 477
    sget-object v1, Labjb;->a:Labjb;

    .line 478
    .line 479
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 480
    .line 481
    .line 482
    move-result-object v1

    .line 483
    iget-boolean v10, v10, Lesx;->v:Z

    .line 484
    .line 485
    invoke-virtual {v1}, Laawz;->O()V

    .line 486
    .line 487
    .line 488
    iget-object v12, v1, Laawz;->b:Laaxe;

    .line 489
    .line 490
    check-cast v12, Labjb;

    .line 491
    .line 492
    iget v15, v12, Labjb;->b:I

    .line 493
    .line 494
    or-int/2addr v15, v9

    .line 495
    iput v15, v12, Labjb;->b:I

    .line 496
    .line 497
    iput-boolean v10, v12, Labjb;->c:Z

    .line 498
    .line 499
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 500
    .line 501
    .line 502
    move-result-object v1

    .line 503
    invoke-static {v1, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 504
    .line 505
    .line 506
    check-cast v1, Labjb;

    .line 507
    .line 508
    invoke-static {v1, v14}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 509
    .line 510
    .line 511
    invoke-virtual {v8}, Laawz;->O()V

    .line 512
    .line 513
    .line 514
    iget-object v10, v8, Laawz;->b:Laaxe;

    .line 515
    .line 516
    check-cast v10, Labjd;

    .line 517
    .line 518
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 519
    .line 520
    .line 521
    iput-object v1, v10, Labjd;->j:Labjb;

    .line 522
    .line 523
    iget v1, v10, Labjd;->b:I

    .line 524
    .line 525
    or-int/lit16 v1, v1, 0x4000

    .line 526
    .line 527
    iput v1, v10, Labjd;->b:I

    .line 528
    .line 529
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 530
    .line 531
    .line 532
    move-result-object v1

    .line 533
    invoke-static {v1, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 534
    .line 535
    .line 536
    check-cast v1, Labjd;

    .line 537
    .line 538
    invoke-virtual {v11, v6, v1}, Laaql;->b(Laegx;Ljava/lang/Object;)V

    .line 539
    .line 540
    .line 541
    sget-object v1, Labmk;->o:Laegx;

    .line 542
    .line 543
    const-string v6, "recognizerInfo"

    .line 544
    .line 545
    invoke-static {v1, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 546
    .line 547
    .line 548
    iput-object v13, v2, Lths;->a:Ljava/lang/Object;

    .line 549
    .line 550
    iput-object v11, v2, Lths;->f:Laaql;

    .line 551
    .line 552
    iput-object v11, v2, Lths;->g:Laaql;

    .line 553
    .line 554
    iput-object v11, v2, Lths;->b:Ljava/lang/Object;

    .line 555
    .line 556
    iput-object v1, v2, Lths;->h:Laegx;

    .line 557
    .line 558
    iput v9, v2, Lths;->e:I

    .line 559
    .line 560
    invoke-interface {v4, v2}, Ladco;->a(Lacvx;)Ljava/lang/Object;

    .line 561
    .line 562
    .line 563
    move-result-object v4

    .line 564
    if-eq v4, v3, :cond_7

    .line 565
    .line 566
    move-object v6, v4

    .line 567
    move-object v4, v1

    .line 568
    move-object v1, v6

    .line 569
    move-object v6, v11

    .line 570
    move-object v10, v6

    .line 571
    :goto_3
    check-cast v1, Laayi;

    .line 572
    .line 573
    invoke-virtual {v10, v4, v1}, Laaql;->b(Laegx;Ljava/lang/Object;)V

    .line 574
    .line 575
    .line 576
    sget-object v1, Labjh;->g:Laegx;

    .line 577
    .line 578
    const-string v4, "userInfo"

    .line 579
    .line 580
    invoke-static {v1, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 581
    .line 582
    .line 583
    iput-object v11, v2, Lths;->a:Ljava/lang/Object;

    .line 584
    .line 585
    iput-object v6, v2, Lths;->f:Laaql;

    .line 586
    .line 587
    iput-object v6, v2, Lths;->g:Laaql;

    .line 588
    .line 589
    iput-object v1, v2, Lths;->b:Ljava/lang/Object;

    .line 590
    .line 591
    const/4 v4, 0x0

    .line 592
    iput-object v4, v2, Lths;->h:Laegx;

    .line 593
    .line 594
    move/from16 v4, p2

    .line 595
    .line 596
    iput v4, v2, Lths;->e:I

    .line 597
    .line 598
    invoke-interface {v13, v2}, Ladco;->a(Lacvx;)Ljava/lang/Object;

    .line 599
    .line 600
    .line 601
    move-result-object v2

    .line 602
    if-eq v2, v3, :cond_7

    .line 603
    .line 604
    move-object v3, v1

    .line 605
    move-object v1, v2

    .line 606
    move-object v4, v6

    .line 607
    move-object v2, v11

    .line 608
    :goto_4
    check-cast v1, Laayi;

    .line 609
    .line 610
    invoke-virtual {v4, v3, v1}, Laaql;->b(Laegx;Ljava/lang/Object;)V

    .line 611
    .line 612
    .line 613
    sget-object v1, Labjm;->d:Laegx;

    .line 614
    .line 615
    const-string v3, "heartbeatRequest"

    .line 616
    .line 617
    invoke-static {v1, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 618
    .line 619
    .line 620
    sget-object v3, Labjm;->a:Labjm;

    .line 621
    .line 622
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 623
    .line 624
    .line 625
    move-result-object v3

    .line 626
    invoke-static {v3, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 627
    .line 628
    .line 629
    invoke-virtual {v3}, Laawz;->O()V

    .line 630
    .line 631
    .line 632
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 633
    .line 634
    check-cast v4, Labjm;

    .line 635
    .line 636
    iget v5, v4, Labjm;->b:I

    .line 637
    .line 638
    or-int/2addr v5, v9

    .line 639
    iput v5, v4, Labjm;->b:I

    .line 640
    .line 641
    const/16 v5, 0x1f4

    .line 642
    .line 643
    iput v5, v4, Labjm;->c:I

    .line 644
    .line 645
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 646
    .line 647
    .line 648
    move-result-object v3

    .line 649
    invoke-static {v3, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 650
    .line 651
    .line 652
    check-cast v3, Labjm;

    .line 653
    .line 654
    invoke-virtual {v6, v1, v3}, Laaql;->b(Laegx;Ljava/lang/Object;)V

    .line 655
    .line 656
    .line 657
    invoke-virtual {v2}, Laaql;->a()Labjf;

    .line 658
    .line 659
    .line 660
    move-result-object v1

    .line 661
    invoke-virtual {v1}, Laaxe;->q()Laawz;

    .line 662
    .line 663
    .line 664
    move-result-object v1

    .line 665
    const-string v2, "toBuilder(...)"

    .line 666
    .line 667
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 668
    .line 669
    .line 670
    check-cast v1, Laaxb;

    .line 671
    .line 672
    iget-object v2, v0, Lthw;->k:Lsmr;

    .line 673
    .line 674
    iget-object v0, v0, Lthw;->d:Lesx;

    .line 675
    .line 676
    iget-boolean v3, v0, Lesx;->K:Z

    .line 677
    .line 678
    iget v0, v0, Lesx;->L:I

    .line 679
    .line 680
    invoke-virtual {v2, v1, v3, v0}, Lsmr;->a(Laaxb;ZI)V

    .line 681
    .line 682
    .line 683
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 684
    .line 685
    .line 686
    move-result-object v3

    .line 687
    invoke-static {v3, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 688
    .line 689
    .line 690
    :cond_7
    return-object v3
.end method
