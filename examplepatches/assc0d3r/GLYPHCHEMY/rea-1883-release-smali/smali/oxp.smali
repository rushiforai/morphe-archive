.class public final synthetic Loxp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Loxp;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 3

    .line 1
    iget p0, p0, Loxp;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    packed-switch p0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    check-cast p1, Ljava/util/Locale;

    .line 8
    .line 9
    invoke-static {p1}, Lskw;->e(Ljava/util/Locale;)Lskw;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0

    .line 14
    :pswitch_0
    check-cast p1, Landroid/content/Context;

    .line 15
    .line 16
    invoke-static {p1}, Lqob;->b(Landroid/content/Context;)Lorg/chromium/net/CronetEngine;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    return-object p0

    .line 21
    :pswitch_1
    check-cast p1, Ljava/lang/Boolean;

    .line 22
    .line 23
    if-eqz p1, :cond_0

    .line 24
    .line 25
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    if-eqz p0, :cond_0

    .line 30
    .line 31
    new-instance p0, Lcvw;

    .line 32
    .line 33
    invoke-direct {p0}, Lcvw;-><init>()V

    .line 34
    .line 35
    .line 36
    return-object p0

    .line 37
    :cond_0
    new-instance p0, Lcvv;

    .line 38
    .line 39
    invoke-direct {p0}, Lcvv;-><init>()V

    .line 40
    .line 41
    .line 42
    return-object p0

    .line 43
    :pswitch_2
    check-cast p1, Ljava/util/concurrent/CancellationException;

    .line 44
    .line 45
    sget-object p0, Lqbw;->a:Lxhg;

    .line 46
    .line 47
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    check-cast p0, Lxhd;

    .line 52
    .line 53
    const/16 p1, 0x55

    .line 54
    .line 55
    const-string v0, "MDDTaskScheduler.java"

    .line 56
    .line 57
    const-string v1, "com/google/android/libraries/inputmethod/mdd/MDDTaskScheduler$Worker"

    .line 58
    .line 59
    const-string v2, "startJob"

    .line 60
    .line 61
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    check-cast p0, Lxhd;

    .line 66
    .line 67
    const-string p1, "download canceled, will retry later"

    .line 68
    .line 69
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 73
    .line 74
    return-object p0

    .line 75
    :pswitch_3
    check-cast p1, Ljava/lang/Boolean;

    .line 76
    .line 77
    if-eqz p1, :cond_1

    .line 78
    .line 79
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 80
    .line 81
    .line 82
    move-result p0

    .line 83
    if-eqz p0, :cond_1

    .line 84
    .line 85
    new-instance p0, Lcvw;

    .line 86
    .line 87
    invoke-direct {p0}, Lcvw;-><init>()V

    .line 88
    .line 89
    .line 90
    return-object p0

    .line 91
    :cond_1
    new-instance p0, Lcvv;

    .line 92
    .line 93
    invoke-direct {p0}, Lcvv;-><init>()V

    .line 94
    .line 95
    .line 96
    return-object p0

    .line 97
    :pswitch_4
    check-cast p1, Ljava/util/concurrent/CancellationException;

    .line 98
    .line 99
    sget-object p0, Lcom/google/android/libraries/inputmethod/mdd/ForegroundDownloadTaskWorker;->d:Lxhg;

    .line 100
    .line 101
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    check-cast p0, Lxhd;

    .line 106
    .line 107
    const/16 p1, 0x4a

    .line 108
    .line 109
    const-string v0, "ForegroundDownloadTaskWorker.java"

    .line 110
    .line 111
    const-string v1, "com/google/android/libraries/inputmethod/mdd/ForegroundDownloadTaskWorker"

    .line 112
    .line 113
    const-string v2, "startWorkInner"

    .line 114
    .line 115
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    check-cast p0, Lxhd;

    .line 120
    .line 121
    const-string p1, "foreground download canceled, will retry later"

    .line 122
    .line 123
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 124
    .line 125
    .line 126
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 127
    .line 128
    return-object p0

    .line 129
    :pswitch_5
    check-cast p1, Lwyx;

    .line 130
    .line 131
    sget-object p0, Lqbo;->a:Lxhg;

    .line 132
    .line 133
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 134
    .line 135
    .line 136
    move-result-object p0

    .line 137
    new-instance p1, Ljjr;

    .line 138
    .line 139
    const/16 v0, 0xb

    .line 140
    .line 141
    invoke-direct {p1, v0}, Ljjr;-><init>(I)V

    .line 142
    .line 143
    .line 144
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    new-instance p1, Lonv;

    .line 149
    .line 150
    const/4 v0, 0x4

    .line 151
    invoke-direct {p1, v0}, Lonv;-><init>(I)V

    .line 152
    .line 153
    .line 154
    invoke-static {p1}, Lj$/util/stream/Collectors;->toCollection(Ljava/util/function/Supplier;)Lj$/util/stream/Collector;

    .line 155
    .line 156
    .line 157
    move-result-object p1

    .line 158
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 159
    .line 160
    .line 161
    move-result-object p0

    .line 162
    check-cast p0, Ljava/util/List;

    .line 163
    .line 164
    goto :goto_0

    .line 165
    :pswitch_6
    check-cast p1, Lpwk;

    .line 166
    .line 167
    new-instance p0, Lazq;

    .line 168
    .line 169
    invoke-direct {p0, v0}, Lazq;-><init>(I)V

    .line 170
    .line 171
    .line 172
    goto :goto_0

    .line 173
    :pswitch_7
    check-cast p1, Lpwn;

    .line 174
    .line 175
    new-instance p0, Ljava/util/concurrent/CopyOnWriteArraySet;

    .line 176
    .line 177
    invoke-direct {p0}, Ljava/util/concurrent/CopyOnWriteArraySet;-><init>()V

    .line 178
    .line 179
    .line 180
    goto :goto_0

    .line 181
    :pswitch_8
    check-cast p1, Lpwk;

    .line 182
    .line 183
    new-instance p0, Lazq;

    .line 184
    .line 185
    invoke-direct {p0, v0}, Lazq;-><init>(I)V

    .line 186
    .line 187
    .line 188
    goto :goto_0

    .line 189
    :pswitch_9
    check-cast p1, Landroid/view/View;

    .line 190
    .line 191
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 192
    .line 193
    goto :goto_0

    .line 194
    :pswitch_a
    check-cast p1, Landroid/view/View;

    .line 195
    .line 196
    invoke-virtual {p1}, Landroid/view/View;->isShown()Z

    .line 197
    .line 198
    .line 199
    move-result p0

    .line 200
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 201
    .line 202
    .line 203
    move-result-object p0

    .line 204
    goto :goto_0

    .line 205
    :pswitch_b
    check-cast p1, Lpwk;

    .line 206
    .line 207
    new-instance p0, Lazq;

    .line 208
    .line 209
    invoke-direct {p0, v0}, Lazq;-><init>(I)V

    .line 210
    .line 211
    .line 212
    goto :goto_0

    .line 213
    :pswitch_c
    check-cast p1, Lpwk;

    .line 214
    .line 215
    new-instance p0, Ljava/util/concurrent/CopyOnWriteArraySet;

    .line 216
    .line 217
    invoke-direct {p0}, Ljava/util/concurrent/CopyOnWriteArraySet;-><init>()V

    .line 218
    .line 219
    .line 220
    goto :goto_0

    .line 221
    :pswitch_d
    check-cast p1, Lpho;

    .line 222
    .line 223
    invoke-static {p1}, Lpix;->a(Lpho;)Lpix;

    .line 224
    .line 225
    .line 226
    move-result-object p0

    .line 227
    goto :goto_0

    .line 228
    :pswitch_e
    check-cast p1, Lpho;

    .line 229
    .line 230
    sget-object p0, Lpiq;->a:Lxhg;

    .line 231
    .line 232
    invoke-interface {p1, v0}, Lpho;->n(I)Ljava/lang/CharSequence;

    .line 233
    .line 234
    .line 235
    move-result-object p0

    .line 236
    goto :goto_0

    .line 237
    :pswitch_f
    check-cast p1, Lpho;

    .line 238
    .line 239
    invoke-interface {p1}, Lpho;->i()Lskw;

    .line 240
    .line 241
    .line 242
    move-result-object p0

    .line 243
    goto :goto_0

    .line 244
    :pswitch_10
    check-cast p1, Lpho;

    .line 245
    .line 246
    sget-object p0, Lpid;->a:Lxin;

    .line 247
    .line 248
    invoke-static {p1}, Lpix;->a(Lpho;)Lpix;

    .line 249
    .line 250
    .line 251
    move-result-object p0

    .line 252
    invoke-virtual {p0}, Lpix;->c()Ljava/lang/String;

    .line 253
    .line 254
    .line 255
    move-result-object p0

    .line 256
    goto :goto_0

    .line 257
    :pswitch_11
    check-cast p1, Loyz;

    .line 258
    .line 259
    iget-boolean p0, p1, Loyz;->y:Z

    .line 260
    .line 261
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 262
    .line 263
    .line 264
    move-result-object p0

    .line 265
    goto :goto_0

    .line 266
    :pswitch_12
    check-cast p1, Lorq;

    .line 267
    .line 268
    iget-object p0, p1, Lorq;->a:Ljava/lang/Object;

    .line 269
    .line 270
    goto :goto_0

    .line 271
    :pswitch_13
    check-cast p1, Loyz;

    .line 272
    .line 273
    iget-boolean p0, p1, Loyz;->x:Z

    .line 274
    .line 275
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 276
    .line 277
    .line 278
    move-result-object p0

    .line 279
    :goto_0
    return-object p0

    .line 280
    nop

    .line 281
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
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
