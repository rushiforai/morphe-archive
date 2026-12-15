.class public final Licf;
.super Lqhj;
.source "PG"


# static fields
.field private static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Lice;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/4 v0, 0x3

    .line 2
    new-array v0, v0, [Lqic;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    sget-object v2, Louz;->b:Louz;

    .line 6
    .line 7
    aput-object v2, v0, v1

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    sget-object v2, Louz;->a:Louz;

    .line 11
    .line 12
    aput-object v2, v0, v1

    .line 13
    .line 14
    const/4 v1, 0x2

    .line 15
    sget-object v2, Louz;->d:Louz;

    .line 16
    .line 17
    aput-object v2, v0, v1

    .line 18
    .line 19
    sput-object v0, Licf;->a:[Lqic;

    .line 20
    .line 21
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/prompt/metricsprocessor/JarvisPromptSessionTrackerMetricsProcessorHelper"

    .line 22
    .line 23
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sput-object v0, Licf;->f:Lxhg;

    .line 28
    .line 29
    return-void
.end method

.method public constructor <init>(Lice;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Licf;->g:Lice;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Licf;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 12

    .line 1
    sget-object v0, Louz;->b:Louz;

    .line 2
    .line 3
    const-string v1, "unusedSessionStateSummary"

    .line 4
    .line 5
    const-string v2, "unusedElapsedTimeSinceSessionStart"

    .line 6
    .line 7
    const/4 v3, 0x1

    .line 8
    const/4 v4, 0x0

    .line 9
    if-ne v0, p1, :cond_2

    .line 10
    .line 11
    iget-object p0, p0, Licf;->g:Lice;

    .line 12
    .line 13
    aget-object p1, p2, v4

    .line 14
    .line 15
    check-cast p1, Lj$/time/Duration;

    .line 16
    .line 17
    aget-object p2, p2, v3

    .line 18
    .line 19
    check-cast p2, Louu;

    .line 20
    .line 21
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    invoke-static {p2, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    iget-object v4, p0, Lice;->c:Ljava/util/List;

    .line 28
    .line 29
    iget-object v5, p0, Lice;->d:Ljava/lang/String;

    .line 30
    .line 31
    const/4 v8, 0x0

    .line 32
    const/16 v9, 0x3e

    .line 33
    .line 34
    const/4 v6, 0x0

    .line 35
    const/4 v7, 0x0

    .line 36
    invoke-static/range {v4 .. v9}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object v6

    .line 40
    invoke-virtual {p0}, Lice;->c()Lqia;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    invoke-interface {p1}, Lqia;->c()J

    .line 45
    .line 46
    .line 47
    move-result-wide v7

    .line 48
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 49
    .line 50
    .line 51
    move-result p1

    .line 52
    int-to-long v9, p1

    .line 53
    iget-object p1, p0, Lice;->b:Landroid/content/Context;

    .line 54
    .line 55
    invoke-static {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    const-class p2, Lsjz;

    .line 60
    .line 61
    invoke-virtual {p1, p2}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    check-cast p1, Lsjz;

    .line 66
    .line 67
    invoke-virtual {p0}, Lice;->c()Lqia;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    invoke-interface {p0}, Lqia;->e()Lqii;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    sget-object p2, Lnyb;->a:Lnyb;

    .line 76
    .line 77
    const-string v0, ""

    .line 78
    .line 79
    invoke-static {v0}, Lqih;->r(Ljava/lang/String;)Lqih;

    .line 80
    .line 81
    .line 82
    move-result-object v0

    .line 83
    invoke-virtual {p0, p2, v0}, Lqii;->b(Lqid;Lqih;)Lqih;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    iget-object p2, p0, Lqih;->b:Ljava/lang/String;

    .line 88
    .line 89
    if-nez p2, :cond_0

    .line 90
    .line 91
    iget-object p0, p0, Lqih;->a:Ljava/lang/Long;

    .line 92
    .line 93
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 94
    .line 95
    .line 96
    move-result-object p2

    .line 97
    :cond_0
    move-object v11, p2

    .line 98
    const-string p0, "asString(...)"

    .line 99
    .line 100
    invoke-static {v11, p0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    if-eqz p1, :cond_1

    .line 104
    .line 105
    sget-object p0, Lsji;->s:Lsji;

    .line 106
    .line 107
    new-instance v5, Licd;

    .line 108
    .line 109
    invoke-direct/range {v5 .. v11}, Licd;-><init>(Ljava/lang/String;JJLjava/lang/String;)V

    .line 110
    .line 111
    .line 112
    const-class p2, Lsjv;

    .line 113
    .line 114
    invoke-interface {p1, p0, p2, v5}, Lsjz;->n(Lsji;Ljava/lang/Class;Lwqz;)V

    .line 115
    .line 116
    .line 117
    goto :goto_0

    .line 118
    :cond_1
    sget-object p0, Lice;->a:Lxhg;

    .line 119
    .line 120
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    const/16 p1, 0x79

    .line 125
    .line 126
    const-string p2, "JarvisPromptSessionTrackerMetricsProcessor.kt"

    .line 127
    .line 128
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/prompt/metricsprocessor/JarvisPromptSessionTrackerMetricsProcessor"

    .line 129
    .line 130
    const-string v1, "processesWritingToolsPromptClosed"

    .line 131
    .line 132
    invoke-interface {p0, v0, v1, p1, p2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    check-cast p0, Lxhd;

    .line 137
    .line 138
    const-string p1, "IUserFeatureCache not found."

    .line 139
    .line 140
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 141
    .line 142
    .line 143
    :goto_0
    invoke-interface {v4}, Ljava/util/List;->clear()V

    .line 144
    .line 145
    .line 146
    return v3

    .line 147
    :cond_2
    sget-object v0, Louz;->a:Louz;

    .line 148
    .line 149
    if-ne v0, p1, :cond_3

    .line 150
    .line 151
    iget-object p0, p0, Licf;->g:Lice;

    .line 152
    .line 153
    aget-object p1, p2, v4

    .line 154
    .line 155
    check-cast p1, Lxtw;

    .line 156
    .line 157
    const-string p2, "triggerSource"

    .line 158
    .line 159
    invoke-static {p1, p2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 160
    .line 161
    .line 162
    iget-object p0, p0, Lice;->c:Ljava/util/List;

    .line 163
    .line 164
    invoke-interface {p0}, Ljava/util/List;->clear()V

    .line 165
    .line 166
    .line 167
    return v3

    .line 168
    :cond_3
    sget-object v0, Louz;->d:Louz;

    .line 169
    .line 170
    const-string v5, "doProcessMetrics"

    .line 171
    .line 172
    const-string v6, "com/google/android/apps/inputmethod/libs/jarvis/prompt/metricsprocessor/JarvisPromptSessionTrackerMetricsProcessorHelper"

    .line 173
    .line 174
    const-string v7, "JarvisPromptSessionTrackerMetricsProcessorHelper.java"

    .line 175
    .line 176
    if-ne v0, p1, :cond_6

    .line 177
    .line 178
    const/4 p1, 0x7

    .line 179
    aget-object p1, p2, p1

    .line 180
    .line 181
    if-nez p1, :cond_4

    .line 182
    .line 183
    sget-object p0, Licf;->f:Lxhg;

    .line 184
    .line 185
    sget-object p1, Lood;->a:Lood;

    .line 186
    .line 187
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 188
    .line 189
    .line 190
    move-result-object p0

    .line 191
    const/16 p1, 0x28

    .line 192
    .line 193
    invoke-interface {p0, v6, v5, p1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 194
    .line 195
    .line 196
    move-result-object p0

    .line 197
    check-cast p0, Lxhd;

    .line 198
    .line 199
    const-string p1, "the 7th argument is null!"

    .line 200
    .line 201
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 202
    .line 203
    .line 204
    goto/16 :goto_1

    .line 205
    .line 206
    :cond_4
    const/16 v0, 0x8

    .line 207
    .line 208
    aget-object v8, p2, v0

    .line 209
    .line 210
    if-nez v8, :cond_5

    .line 211
    .line 212
    sget-object p0, Licf;->f:Lxhg;

    .line 213
    .line 214
    sget-object p1, Lood;->a:Lood;

    .line 215
    .line 216
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 217
    .line 218
    .line 219
    move-result-object p0

    .line 220
    const/16 p1, 0x2c

    .line 221
    .line 222
    invoke-interface {p0, v6, v5, p1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 223
    .line 224
    .line 225
    move-result-object p0

    .line 226
    check-cast p0, Lxhd;

    .line 227
    .line 228
    const-string p1, "the 8th argument is null!"

    .line 229
    .line 230
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 231
    .line 232
    .line 233
    goto :goto_1

    .line 234
    :cond_5
    iget-object p0, p0, Licf;->g:Lice;

    .line 235
    .line 236
    aget-object v4, p2, v4

    .line 237
    .line 238
    check-cast v4, Lj$/time/Duration;

    .line 239
    .line 240
    aget-object v5, p2, v3

    .line 241
    .line 242
    check-cast v5, Ljava/lang/String;

    .line 243
    .line 244
    const/4 v6, 0x2

    .line 245
    aget-object v6, p2, v6

    .line 246
    .line 247
    check-cast v6, Ljava/lang/String;

    .line 248
    .line 249
    const/4 v7, 0x3

    .line 250
    aget-object v7, p2, v7

    .line 251
    .line 252
    check-cast v7, Lyxd;

    .line 253
    .line 254
    const/4 v8, 0x4

    .line 255
    aget-object v8, p2, v8

    .line 256
    .line 257
    check-cast v8, Ljava/lang/String;

    .line 258
    .line 259
    const/4 v9, 0x5

    .line 260
    aget-object v9, p2, v9

    .line 261
    .line 262
    check-cast v9, Louu;

    .line 263
    .line 264
    const/4 v10, 0x6

    .line 265
    aget-object v10, p2, v10

    .line 266
    .line 267
    check-cast v10, Lrmc;

    .line 268
    .line 269
    check-cast p1, Ljava/lang/Boolean;

    .line 270
    .line 271
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 272
    .line 273
    .line 274
    aget-object p1, p2, v0

    .line 275
    .line 276
    check-cast p1, Ljava/lang/Boolean;

    .line 277
    .line 278
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 279
    .line 280
    .line 281
    const/16 p1, 0x9

    .line 282
    .line 283
    aget-object p1, p2, p1

    .line 284
    .line 285
    check-cast p1, Ljava/lang/String;

    .line 286
    .line 287
    invoke-static {v4, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 288
    .line 289
    .line 290
    const-string p2, "userCommand"

    .line 291
    .line 292
    invoke-static {v5, p2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 293
    .line 294
    .line 295
    const-string p2, "unusedUserDraft"

    .line 296
    .line 297
    invoke-static {v6, p2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 298
    .line 299
    .line 300
    const-string p2, "unusedInputModalityAnnotations"

    .line 301
    .line 302
    invoke-static {v7, p2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 303
    .line 304
    .line 305
    const-string p2, "unusedPromptTemplateVersion"

    .line 306
    .line 307
    invoke-static {v8, p2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 308
    .line 309
    .line 310
    invoke-static {v9, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 311
    .line 312
    .line 313
    const-string p2, "unusedConversationData"

    .line 314
    .line 315
    invoke-static {v10, p2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 316
    .line 317
    .line 318
    const-string p2, "unusedConversationHistory"

    .line 319
    .line 320
    invoke-static {p1, p2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 321
    .line 322
    .line 323
    iget-object p0, p0, Lice;->c:Ljava/util/List;

    .line 324
    .line 325
    invoke-interface {p0, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 326
    .line 327
    .line 328
    goto :goto_2

    .line 329
    :cond_6
    sget-object p0, Licf;->f:Lxhg;

    .line 330
    .line 331
    sget-object p2, Lood;->a:Lood;

    .line 332
    .line 333
    invoke-virtual {p0, p2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 334
    .line 335
    .line 336
    move-result-object p0

    .line 337
    const/16 p2, 0x32

    .line 338
    .line 339
    invoke-interface {p0, v6, v5, p2, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 340
    .line 341
    .line 342
    move-result-object p0

    .line 343
    check-cast p0, Lxhd;

    .line 344
    .line 345
    const-string p2, "unhandled metricsType: %s"

    .line 346
    .line 347
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 348
    .line 349
    .line 350
    :goto_1
    move v3, v4

    .line 351
    :goto_2
    return v3
.end method
