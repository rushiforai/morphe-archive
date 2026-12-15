.class public final Lhii;
.super Lnqf;
.source "PG"


# instance fields
.field public final synthetic a:Lhij;


# direct methods
.method public constructor <init>(Lhij;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhii;->a:Lhij;

    .line 5
    .line 6
    const-string p1, "RecognitionTask"

    .line 7
    .line 8
    invoke-direct {p0, p1}, Lnqf;-><init>(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 14

    .line 1
    sget-object v0, Lhij;->g:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lxhd;

    .line 8
    .line 9
    const/16 v2, 0xcd

    .line 10
    .line 11
    const-string v3, "com/google/android/apps/inputmethod/libs/handwriting/recognition/AbstractHandwritingRecognizerWrapper$RecognitionTask"

    .line 12
    .line 13
    const-string v4, "run"

    .line 14
    .line 15
    const-string v10, "AbstractHandwritingRecognizerWrapper.java"

    .line 16
    .line 17
    invoke-interface {v1, v3, v4, v2, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lxhd;

    .line 22
    .line 23
    const-string v2, "handleRecognition()"

    .line 24
    .line 25
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget-object v1, p0, Lhii;->a:Lhij;

    .line 29
    .line 30
    iget-object v2, v1, Lhij;->o:Lacnd;

    .line 31
    .line 32
    invoke-virtual {v2}, Lacnd;->i()Lzzx;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    if-eqz v2, :cond_4

    .line 37
    .line 38
    iget-object v5, v1, Lhij;->m:Ljava/util/concurrent/atomic/AtomicReference;

    .line 39
    .line 40
    invoke-virtual {v5}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v5

    .line 44
    check-cast v5, Lmqh;

    .line 45
    .line 46
    if-nez v5, :cond_0

    .line 47
    .line 48
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    check-cast p0, Lxhd;

    .line 53
    .line 54
    const/16 v0, 0xd5

    .line 55
    .line 56
    invoke-interface {p0, v3, v4, v0, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    check-cast p0, Lxhd;

    .line 61
    .line 62
    const-string v0, "handleRecognition(): recognizer not set"

    .line 63
    .line 64
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    return-void

    .line 68
    :cond_0
    iget-object v0, v2, Lzzx;->a:Ljava/lang/Object;

    .line 69
    .line 70
    move-object v3, v0

    .line 71
    check-cast v3, Lmqo;

    .line 72
    .line 73
    invoke-virtual {v3}, Lmqo;->size()I

    .line 74
    .line 75
    .line 76
    move-result v4

    .line 77
    invoke-virtual {v3}, Lmqo;->size()I

    .line 78
    .line 79
    .line 80
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 81
    .line 82
    .line 83
    move-result-wide v12

    .line 84
    :try_start_0
    check-cast v0, Lmqo;

    .line 85
    .line 86
    invoke-virtual {v5, v0}, Lmqh;->c(Lmqo;)Lcom/google/android/libraries/handwriting/base/RecognitionResult;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    iget-object v5, v2, Lzzx;->b:Ljava/lang/Object;

    .line 91
    .line 92
    check-cast v5, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 93
    .line 94
    invoke-virtual {v5}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 95
    .line 96
    .line 97
    move-result v5

    .line 98
    if-nez v5, :cond_3

    .line 99
    .line 100
    invoke-virtual {v0}, Lcom/google/android/libraries/handwriting/base/RecognitionResult;->a()I

    .line 101
    .line 102
    .line 103
    move-result v5

    .line 104
    const/4 v6, 0x0

    .line 105
    if-lez v5, :cond_1

    .line 106
    .line 107
    invoke-virtual {v0, v6}, Lcom/google/android/libraries/handwriting/base/RecognitionResult;->b(I)Lmql;

    .line 108
    .line 109
    .line 110
    move-result-object v5

    .line 111
    iget-object v5, v5, Lmql;->a:Ljava/lang/String;

    .line 112
    .line 113
    invoke-virtual {v0, v6}, Lcom/google/android/libraries/handwriting/base/RecognitionResult;->b(I)Lmql;

    .line 114
    .line 115
    .line 116
    move-result-object v7

    .line 117
    iget-object v7, v7, Lmql;->a:Ljava/lang/String;

    .line 118
    .line 119
    invoke-virtual {v7}, Ljava/lang/String;->length()I

    .line 120
    .line 121
    .line 122
    move-result v7

    .line 123
    invoke-virtual {v5, v6, v7}, Ljava/lang/String;->codePointCount(II)I

    .line 124
    .line 125
    .line 126
    move-result v5

    .line 127
    goto :goto_0

    .line 128
    :cond_1
    move v5, v6

    .line 129
    :goto_0
    new-instance v7, Lhih;

    .line 130
    .line 131
    invoke-direct {v7}, Ljava/lang/Object;-><init>()V

    .line 132
    .line 133
    .line 134
    new-instance v8, Ljava/util/ArrayList;

    .line 135
    .line 136
    invoke-virtual {v0}, Lcom/google/android/libraries/handwriting/base/RecognitionResult;->a()I

    .line 137
    .line 138
    .line 139
    move-result v9

    .line 140
    invoke-direct {v8, v9}, Ljava/util/ArrayList;-><init>(I)V

    .line 141
    .line 142
    .line 143
    iput-object v8, v7, Lhih;->a:Ljava/util/List;

    .line 144
    .line 145
    :goto_1
    invoke-virtual {v0}, Lcom/google/android/libraries/handwriting/base/RecognitionResult;->a()I

    .line 146
    .line 147
    .line 148
    move-result v8

    .line 149
    if-ge v6, v8, :cond_2

    .line 150
    .line 151
    iget-object v8, v7, Lhih;->a:Ljava/util/List;

    .line 152
    .line 153
    invoke-virtual {v0, v6}, Lcom/google/android/libraries/handwriting/base/RecognitionResult;->b(I)Lmql;

    .line 154
    .line 155
    .line 156
    move-result-object v9

    .line 157
    iget-object v9, v9, Lmql;->a:Ljava/lang/String;

    .line 158
    .line 159
    invoke-interface {v8, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 160
    .line 161
    .line 162
    add-int/lit8 v6, v6, 0x1

    .line 163
    .line 164
    goto :goto_1

    .line 165
    :cond_2
    iput v5, v7, Lhih;->c:I

    .line 166
    .line 167
    iput v4, v7, Lhih;->b:I

    .line 168
    .line 169
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 170
    .line 171
    .line 172
    move-result-wide v4

    .line 173
    sub-long/2addr v4, v12

    .line 174
    iput-wide v4, v7, Lhih;->d:J

    .line 175
    .line 176
    iput-object v7, v1, Lhij;->n:Lhih;
    :try_end_0
    .catch Lmqg; {:try_start_0 .. :try_end_0} :catch_0

    .line 177
    .line 178
    :cond_3
    iget-object v1, p0, Lhii;->a:Lhij;

    .line 179
    .line 180
    iget-object v4, v1, Lhij;->k:Lhik;

    .line 181
    .line 182
    invoke-interface {v4, v0}, Lhik;->y(Lcom/google/android/libraries/handwriting/base/RecognitionResult;)Lycb;

    .line 183
    .line 184
    .line 185
    move-result-object v4

    .line 186
    invoke-static {v0, v3}, Lhim;->a(Lcom/google/android/libraries/handwriting/base/RecognitionResult;Lmqo;)[I

    .line 187
    .line 188
    .line 189
    move-result-object v0

    .line 190
    iget-object v3, v2, Lzzx;->b:Ljava/lang/Object;

    .line 191
    .line 192
    check-cast v3, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 193
    .line 194
    invoke-virtual {v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 195
    .line 196
    .line 197
    move-result v3

    .line 198
    if-nez v3, :cond_4

    .line 199
    .line 200
    new-instance v3, Lfir;

    .line 201
    .line 202
    const/4 v5, 0x3

    .line 203
    invoke-direct {v3, p0, v0, v2, v5}, Lfir;-><init>(Lhii;[ILzzx;I)V

    .line 204
    .line 205
    .line 206
    iget-object p0, v1, Lhij;->i:Ljava/util/concurrent/ExecutorService;

    .line 207
    .line 208
    invoke-static {v4, v3, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 209
    .line 210
    .line 211
    goto :goto_2

    .line 212
    :catch_0
    move-exception v0

    .line 213
    move-object v11, v0

    .line 214
    sget-object v0, Lhij;->g:Lxhg;

    .line 215
    .line 216
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 217
    .line 218
    .line 219
    move-result-object v5

    .line 220
    const-string v8, "run"

    .line 221
    .line 222
    const/16 v9, 0xf8

    .line 223
    .line 224
    const-string v6, "handleRecognition()"

    .line 225
    .line 226
    const-string v7, "com/google/android/apps/inputmethod/libs/handwriting/recognition/AbstractHandwritingRecognizerWrapper$RecognitionTask"

    .line 227
    .line 228
    invoke-static/range {v5 .. v11}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 229
    .line 230
    .line 231
    iget-object v4, p0, Lhii;->a:Lhij;

    .line 232
    .line 233
    iget-object v5, v4, Lhij;->j:Lqhw;

    .line 234
    .line 235
    invoke-virtual {v3}, Lmqo;->size()I

    .line 236
    .line 237
    .line 238
    move-result v6

    .line 239
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 240
    .line 241
    .line 242
    move-result-wide v0

    .line 243
    sub-long v9, v0, v12

    .line 244
    .line 245
    const/4 v7, 0x0

    .line 246
    const/4 v8, 0x0

    .line 247
    invoke-virtual/range {v4 .. v10}, Lhij;->b(Lqhw;IIZJ)V

    .line 248
    .line 249
    .line 250
    :cond_4
    :goto_2
    return-void
.end method
