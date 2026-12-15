.class public final Lrlw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkl;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lrlw;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)Lqkk;
    .locals 4

    .line 1
    iget p0, p0, Lrlw;->$cid:I

    .line 2
    .line 3
    const/16 v0, 0xb

    .line 4
    .line 5
    packed-switch p0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    new-instance p0, Ltmp;

    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    return-object p0

    .line 14
    :pswitch_0
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    const-class p1, Lsnh;

    .line 19
    .line 20
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    check-cast p0, Lsnh;

    .line 25
    .line 26
    invoke-interface {p0}, Lsnh;->aE()Lsng;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    return-object p0

    .line 31
    :pswitch_1
    new-instance p0, Lsjy;

    .line 32
    .line 33
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    invoke-virtual {v1, v0}, Lnqa;->b(I)Lycf;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    invoke-direct {p0, p1, v0}, Lsjy;-><init>(Landroid/content/Context;Ljava/util/concurrent/Executor;)V

    .line 46
    .line 47
    .line 48
    return-object p0

    .line 49
    :pswitch_2
    new-instance p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;

    .line 50
    .line 51
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    invoke-direct {p0, p1}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;-><init>(Landroid/content/Context;)V

    .line 56
    .line 57
    .line 58
    return-object p0

    .line 59
    :pswitch_3
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    const-class p1, Lsjd;

    .line 64
    .line 65
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    check-cast p0, Lsjd;

    .line 70
    .line 71
    invoke-interface {p0}, Lsjd;->aD()Lsjc;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    return-object p0

    .line 76
    :pswitch_4
    new-instance p0, Lsfh;

    .line 77
    .line 78
    invoke-direct {p0, p1}, Lsfh;-><init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)V

    .line 79
    .line 80
    .line 81
    return-object p0

    .line 82
    :pswitch_5
    new-instance p0, Lsdw;

    .line 83
    .line 84
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    invoke-direct {p0, p1}, Lsdw;-><init>(Lqhw;)V

    .line 89
    .line 90
    .line 91
    return-object p0

    .line 92
    :pswitch_6
    new-instance p0, Lsdj;

    .line 93
    .line 94
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 95
    .line 96
    .line 97
    return-object p0

    .line 98
    :pswitch_7
    new-instance p0, Lsby;

    .line 99
    .line 100
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 101
    .line 102
    .line 103
    move-result-object v0

    .line 104
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 105
    .line 106
    .line 107
    move-result-object p1

    .line 108
    invoke-direct {p0, v0, p1}, Lsby;-><init>(Landroid/content/Context;Lqhw;)V

    .line 109
    .line 110
    .line 111
    return-object p0

    .line 112
    :pswitch_8
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    const-class p1, Lsbu;

    .line 117
    .line 118
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object p0

    .line 122
    check-cast p0, Lsbu;

    .line 123
    .line 124
    invoke-interface {p0}, Lsbu;->ay()Lsbt;

    .line 125
    .line 126
    .line 127
    move-result-object p0

    .line 128
    return-object p0

    .line 129
    :pswitch_9
    new-instance p0, Lsbg;

    .line 130
    .line 131
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 132
    .line 133
    .line 134
    move-result-object v1

    .line 135
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 136
    .line 137
    .line 138
    move-result-object p1

    .line 139
    sget-object v2, Lnhz;->a:Lmph;

    .line 140
    .line 141
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 142
    .line 143
    .line 144
    move-result-object v3

    .line 145
    invoke-virtual {v3, v0}, Lnqa;->b(I)Lycf;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    invoke-direct {p0, v1, p1, v2, v0}, Lsbg;-><init>(Landroid/content/Context;Lqhw;Lmph;Ljava/util/concurrent/Executor;)V

    .line 150
    .line 151
    .line 152
    goto :goto_0

    .line 153
    :pswitch_a
    new-instance p0, Lrzp;

    .line 154
    .line 155
    invoke-direct {p0, p1}, Lrzp;-><init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)V

    .line 156
    .line 157
    .line 158
    goto :goto_0

    .line 159
    :pswitch_b
    new-instance p0, Lrzb;

    .line 160
    .line 161
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 162
    .line 163
    .line 164
    move-result-object p1

    .line 165
    invoke-direct {p0, p1}, Lrzb;-><init>(Lqhw;)V

    .line 166
    .line 167
    .line 168
    goto :goto_0

    .line 169
    :pswitch_c
    new-instance p0, Lrza;

    .line 170
    .line 171
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 172
    .line 173
    .line 174
    move-result-object v1

    .line 175
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 176
    .line 177
    .line 178
    move-result-object p1

    .line 179
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 180
    .line 181
    .line 182
    move-result-object v2

    .line 183
    invoke-virtual {v2, v0}, Lnqa;->b(I)Lycf;

    .line 184
    .line 185
    .line 186
    move-result-object v0

    .line 187
    invoke-direct {p0, v1, p1, v0}, Lrza;-><init>(Landroid/content/Context;Lqhw;Ljava/util/concurrent/Executor;)V

    .line 188
    .line 189
    .line 190
    goto :goto_0

    .line 191
    :pswitch_d
    new-instance p0, Lrwi;

    .line 192
    .line 193
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 194
    .line 195
    .line 196
    move-result-object v0

    .line 197
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 198
    .line 199
    .line 200
    move-result-object p1

    .line 201
    sget-object v1, Lnhz;->a:Lmph;

    .line 202
    .line 203
    invoke-direct {p0, v0, p1, v1}, Lrwi;-><init>(Landroid/content/Context;Lqhw;Lmph;)V

    .line 204
    .line 205
    .line 206
    goto :goto_0

    .line 207
    :pswitch_e
    new-instance p0, Lrqz;

    .line 208
    .line 209
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 210
    .line 211
    .line 212
    move-result-object p1

    .line 213
    invoke-direct {p0, p1}, Lrqz;-><init>(Landroid/content/Context;)V

    .line 214
    .line 215
    .line 216
    goto :goto_0

    .line 217
    :pswitch_f
    new-instance p0, Lrqv;

    .line 218
    .line 219
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 220
    .line 221
    .line 222
    move-result-object p1

    .line 223
    invoke-direct {p0, p1}, Lrqv;-><init>(Landroid/content/Context;)V

    .line 224
    .line 225
    .line 226
    goto :goto_0

    .line 227
    :pswitch_10
    new-instance p0, Lrqt;

    .line 228
    .line 229
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 230
    .line 231
    .line 232
    goto :goto_0

    .line 233
    :pswitch_11
    new-instance p0, Lrnx;

    .line 234
    .line 235
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 236
    .line 237
    .line 238
    move-result-object p1

    .line 239
    invoke-direct {p0, p1}, Lrnx;-><init>(Landroid/content/Context;)V

    .line 240
    .line 241
    .line 242
    goto :goto_0

    .line 243
    :pswitch_12
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 244
    .line 245
    .line 246
    move-result-object p0

    .line 247
    const-class p1, Lrlp;

    .line 248
    .line 249
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 250
    .line 251
    .line 252
    move-result-object p0

    .line 253
    check-cast p0, Lrlp;

    .line 254
    .line 255
    invoke-interface {p0}, Lrlp;->aw()Lrlo;

    .line 256
    .line 257
    .line 258
    move-result-object p0

    .line 259
    goto :goto_0

    .line 260
    :pswitch_13
    new-instance p0, Lrlv;

    .line 261
    .line 262
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 263
    .line 264
    .line 265
    move-result-object p1

    .line 266
    invoke-direct {p0, p1}, Lrlv;-><init>(Landroid/content/Context;)V

    .line 267
    .line 268
    .line 269
    :goto_0
    return-object p0

    .line 270
    nop

    .line 271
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

.method public final getModuleDef(Landroid/content/Context;)Lqkv;
    .locals 8

    .line 1
    iget p0, p0, Lrlw;->$cid:I

    .line 2
    .line 3
    const v0, 0x7f140a41

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x2

    .line 7
    const/4 v2, 0x1

    .line 8
    const/4 v3, 0x0

    .line 9
    packed-switch p0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    const-class p0, Ltmp;

    .line 13
    .line 14
    sget-object p1, Lqku;->a:Lqku;

    .line 15
    .line 16
    new-instance v0, Lqkt;

    .line 17
    .line 18
    const/16 v1, 0x60

    .line 19
    .line 20
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 21
    .line 22
    .line 23
    sget-object p0, Lqkq;->a:Lxhg;

    .line 24
    .line 25
    new-instance p0, Lqkn;

    .line 26
    .line 27
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 28
    .line 29
    .line 30
    new-array p1, v2, [Lqpc;

    .line 31
    .line 32
    sget-object v1, Lnfk;->b:Lnfj;

    .line 33
    .line 34
    aput-object v1, p1, v3

    .line 35
    .line 36
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 37
    .line 38
    .line 39
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 40
    .line 41
    new-instance p0, Lqkv;

    .line 42
    .line 43
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 44
    .line 45
    .line 46
    return-object p0

    .line 47
    :pswitch_0
    const-class p0, Lsng;

    .line 48
    .line 49
    sget-object p1, Lqku;->b:Lqku;

    .line 50
    .line 51
    new-instance v0, Lqkt;

    .line 52
    .line 53
    const/16 v1, 0xf1

    .line 54
    .line 55
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 56
    .line 57
    .line 58
    new-instance p0, Lqkv;

    .line 59
    .line 60
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 61
    .line 62
    .line 63
    return-object p0

    .line 64
    :pswitch_1
    const-class p0, Lsjw;

    .line 65
    .line 66
    const-class p1, Lsjy;

    .line 67
    .line 68
    sget-object v0, Lqku;->c:Lqku;

    .line 69
    .line 70
    new-instance v1, Lqkt;

    .line 71
    .line 72
    const/16 v4, 0xe3

    .line 73
    .line 74
    invoke-direct {v1, v4, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 75
    .line 76
    .line 77
    sget-object p0, Lqkq;->a:Lxhg;

    .line 78
    .line 79
    new-instance p0, Lqkn;

    .line 80
    .line 81
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 82
    .line 83
    .line 84
    new-array p1, v2, [Lqpc;

    .line 85
    .line 86
    sget-object v0, Lnfk;->b:Lnfj;

    .line 87
    .line 88
    aput-object v0, p1, v3

    .line 89
    .line 90
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 91
    .line 92
    .line 93
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 94
    .line 95
    new-instance p0, Lqkv;

    .line 96
    .line 97
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 98
    .line 99
    .line 100
    return-object p0

    .line 101
    :pswitch_2
    const-class p0, Lsjz;

    .line 102
    .line 103
    const-class v1, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;

    .line 104
    .line 105
    sget-object v4, Lqku;->c:Lqku;

    .line 106
    .line 107
    new-instance v5, Lqkt;

    .line 108
    .line 109
    const/16 v6, 0xed

    .line 110
    .line 111
    invoke-direct {v5, v6, p0, v1, v4}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 112
    .line 113
    .line 114
    sget-object p0, Lqkq;->a:Lxhg;

    .line 115
    .line 116
    new-instance p0, Lqkn;

    .line 117
    .line 118
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 119
    .line 120
    .line 121
    sget-object v1, Lsjn;->a:Lomh;

    .line 122
    .line 123
    invoke-virtual {p0, v1}, Lqkn;->k(Lomh;)V

    .line 124
    .line 125
    .line 126
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 127
    .line 128
    .line 129
    move-result-object p1

    .line 130
    invoke-virtual {p1, v0}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 131
    .line 132
    .line 133
    move-result-object p1

    .line 134
    invoke-virtual {p0, p1}, Lqkn;->f(Ljava/lang/String;)V

    .line 135
    .line 136
    .line 137
    new-array p1, v2, [Lqpc;

    .line 138
    .line 139
    sget-object v0, Lnfk;->b:Lnfj;

    .line 140
    .line 141
    aput-object v0, p1, v3

    .line 142
    .line 143
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 144
    .line 145
    .line 146
    iput-object p0, v5, Lqkt;->f:Lqkn;

    .line 147
    .line 148
    new-instance p0, Lqkv;

    .line 149
    .line 150
    invoke-direct {p0, v5}, Lqkv;-><init>(Lqkt;)V

    .line 151
    .line 152
    .line 153
    return-object p0

    .line 154
    :pswitch_3
    const-class p0, Lsjc;

    .line 155
    .line 156
    sget-object p1, Lqku;->c:Lqku;

    .line 157
    .line 158
    new-instance v0, Lqkt;

    .line 159
    .line 160
    const/16 v1, 0xe4

    .line 161
    .line 162
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 163
    .line 164
    .line 165
    sget-object p0, Lqkq;->a:Lxhg;

    .line 166
    .line 167
    new-instance p0, Lqkn;

    .line 168
    .line 169
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 170
    .line 171
    .line 172
    new-array p1, v2, [Ljava/lang/Class;

    .line 173
    .line 174
    const-class v1, Lsjz;

    .line 175
    .line 176
    aput-object v1, p1, v3

    .line 177
    .line 178
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 179
    .line 180
    .line 181
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 182
    .line 183
    new-instance p0, Lqkv;

    .line 184
    .line 185
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 186
    .line 187
    .line 188
    return-object p0

    .line 189
    :pswitch_4
    const-class p0, Lsfh;

    .line 190
    .line 191
    sget-object p1, Lqku;->b:Lqku;

    .line 192
    .line 193
    new-instance v0, Lqkt;

    .line 194
    .line 195
    const/16 v1, 0x11e

    .line 196
    .line 197
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 198
    .line 199
    .line 200
    new-instance p0, Lqkv;

    .line 201
    .line 202
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 203
    .line 204
    .line 205
    return-object p0

    .line 206
    :pswitch_5
    const-class p0, Lsdv;

    .line 207
    .line 208
    const-class p1, Lsdw;

    .line 209
    .line 210
    sget-object v0, Lqku;->b:Lqku;

    .line 211
    .line 212
    new-instance v1, Lqkt;

    .line 213
    .line 214
    const/16 v4, 0xe2

    .line 215
    .line 216
    invoke-direct {v1, v4, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 217
    .line 218
    .line 219
    sget-object p0, Lqkq;->a:Lxhg;

    .line 220
    .line 221
    new-instance p0, Lqkn;

    .line 222
    .line 223
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 224
    .line 225
    .line 226
    new-array p1, v2, [Lqpc;

    .line 227
    .line 228
    sget-object v0, Lpmd;->c:Lqpc;

    .line 229
    .line 230
    aput-object v0, p1, v3

    .line 231
    .line 232
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 233
    .line 234
    .line 235
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 236
    .line 237
    new-instance p0, Lqkv;

    .line 238
    .line 239
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 240
    .line 241
    .line 242
    return-object p0

    .line 243
    :pswitch_6
    const-class p0, Lsdj;

    .line 244
    .line 245
    sget-object p1, Lqku;->a:Lqku;

    .line 246
    .line 247
    new-instance v0, Lqkt;

    .line 248
    .line 249
    const/16 v1, 0x189

    .line 250
    .line 251
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 252
    .line 253
    .line 254
    sget-object p0, Lqkq;->a:Lxhg;

    .line 255
    .line 256
    new-instance p0, Lqkn;

    .line 257
    .line 258
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 259
    .line 260
    .line 261
    new-array p1, v2, [Lqpc;

    .line 262
    .line 263
    sget-object v1, Lnfk;->b:Lnfj;

    .line 264
    .line 265
    aput-object v1, p1, v3

    .line 266
    .line 267
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 268
    .line 269
    .line 270
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 271
    .line 272
    new-instance p0, Lqkv;

    .line 273
    .line 274
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 275
    .line 276
    .line 277
    return-object p0

    .line 278
    :pswitch_7
    const-class p0, Lsbz;

    .line 279
    .line 280
    const-class v4, Lsby;

    .line 281
    .line 282
    sget-object v5, Lqku;->b:Lqku;

    .line 283
    .line 284
    new-instance v6, Lqkt;

    .line 285
    .line 286
    const/16 v7, 0xdd

    .line 287
    .line 288
    invoke-direct {v6, v7, p0, v4, v5}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 289
    .line 290
    .line 291
    sget-object p0, Lqkq;->a:Lxhg;

    .line 292
    .line 293
    new-instance p0, Lqkn;

    .line 294
    .line 295
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 296
    .line 297
    .line 298
    new-array v1, v1, [Lqpc;

    .line 299
    .line 300
    sget-object v4, Lpmd;->b:Lqpc;

    .line 301
    .line 302
    aput-object v4, v1, v3

    .line 303
    .line 304
    sget-object v3, Lrxt;->b:Lqpc;

    .line 305
    .line 306
    aput-object v3, v1, v2

    .line 307
    .line 308
    invoke-virtual {p0, v1}, Lqkn;->h([Lqpc;)V

    .line 309
    .line 310
    .line 311
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 312
    .line 313
    .line 314
    move-result-object p1

    .line 315
    invoke-virtual {p1, v0}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 316
    .line 317
    .line 318
    move-result-object p1

    .line 319
    invoke-virtual {p0, p1}, Lqkn;->f(Ljava/lang/String;)V

    .line 320
    .line 321
    .line 322
    sget-object p1, Lrxu;->a:Lomh;

    .line 323
    .line 324
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 325
    .line 326
    .line 327
    iput-object p0, v6, Lqkt;->f:Lqkn;

    .line 328
    .line 329
    new-instance p0, Lqkv;

    .line 330
    .line 331
    invoke-direct {p0, v6}, Lqkv;-><init>(Lqkt;)V

    .line 332
    .line 333
    .line 334
    return-object p0

    .line 335
    :pswitch_8
    const-class p0, Lsbt;

    .line 336
    .line 337
    sget-object p1, Lqku;->c:Lqku;

    .line 338
    .line 339
    new-instance v0, Lqkt;

    .line 340
    .line 341
    const/16 v1, 0xde

    .line 342
    .line 343
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 344
    .line 345
    .line 346
    sget-object p0, Lqkq;->a:Lxhg;

    .line 347
    .line 348
    new-instance p0, Lqkn;

    .line 349
    .line 350
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 351
    .line 352
    .line 353
    new-instance p1, Lpwx;

    .line 354
    .line 355
    const/16 v1, 0xb

    .line 356
    .line 357
    invoke-direct {p1, v1}, Lpwx;-><init>(I)V

    .line 358
    .line 359
    .line 360
    iput-object p1, p0, Lqkn;->n:Ljava/util/function/Predicate;

    .line 361
    .line 362
    new-array p1, v2, [Lqpc;

    .line 363
    .line 364
    sget-object v1, Lnfk;->b:Lnfj;

    .line 365
    .line 366
    aput-object v1, p1, v3

    .line 367
    .line 368
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 369
    .line 370
    .line 371
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 372
    .line 373
    new-instance p0, Lqkv;

    .line 374
    .line 375
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 376
    .line 377
    .line 378
    return-object p0

    .line 379
    :pswitch_9
    const-class p0, Lsbe;

    .line 380
    .line 381
    const-class p1, Lsbg;

    .line 382
    .line 383
    sget-object v0, Lqku;->c:Lqku;

    .line 384
    .line 385
    new-instance v1, Lqkt;

    .line 386
    .line 387
    const/16 v4, 0x83

    .line 388
    .line 389
    invoke-direct {v1, v4, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 390
    .line 391
    .line 392
    sget-object p0, Lqkq;->a:Lxhg;

    .line 393
    .line 394
    new-instance p0, Lqkn;

    .line 395
    .line 396
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 397
    .line 398
    .line 399
    new-array p1, v2, [Lqpc;

    .line 400
    .line 401
    sget-object v0, Lnfk;->b:Lnfj;

    .line 402
    .line 403
    aput-object v0, p1, v3

    .line 404
    .line 405
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 406
    .line 407
    .line 408
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 409
    .line 410
    new-instance p0, Lqkv;

    .line 411
    .line 412
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 413
    .line 414
    .line 415
    return-object p0

    .line 416
    :pswitch_a
    invoke-static {p1}, Lslh;->b(Landroid/content/Context;)Z

    .line 417
    .line 418
    .line 419
    move-result p0

    .line 420
    if-eqz p0, :cond_0

    .line 421
    .line 422
    sget-object p0, Lqku;->c:Lqku;

    .line 423
    .line 424
    goto :goto_0

    .line 425
    :cond_0
    sget-object p0, Lqku;->b:Lqku;

    .line 426
    .line 427
    :goto_0
    new-instance v0, Lqkt;

    .line 428
    .line 429
    const/16 v1, 0x91

    .line 430
    .line 431
    const-class v4, Lrzp;

    .line 432
    .line 433
    invoke-direct {v0, v1, v4, v4, p0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 434
    .line 435
    .line 436
    sget-object p0, Lqkq;->a:Lxhg;

    .line 437
    .line 438
    new-instance p0, Lqkn;

    .line 439
    .line 440
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 441
    .line 442
    .line 443
    new-array v1, v2, [Lqpc;

    .line 444
    .line 445
    sget-object v2, Lnfk;->b:Lnfj;

    .line 446
    .line 447
    aput-object v2, v1, v3

    .line 448
    .line 449
    invoke-virtual {p0, v1}, Lqkn;->h([Lqpc;)V

    .line 450
    .line 451
    .line 452
    sget-object v1, Lrit;->a:Lomh;

    .line 453
    .line 454
    new-instance v2, Lrzo;

    .line 455
    .line 456
    invoke-direct {v2, p1, v3}, Lrzo;-><init>(Landroid/content/Context;I)V

    .line 457
    .line 458
    .line 459
    invoke-virtual {p0, v1, v2}, Lqkn;->c(Lomh;Loms;)V

    .line 460
    .line 461
    .line 462
    new-instance p1, Lncd;

    .line 463
    .line 464
    const/16 v1, 0x11

    .line 465
    .line 466
    invoke-direct {p1, v1}, Lncd;-><init>(I)V

    .line 467
    .line 468
    .line 469
    iput-object p1, p0, Lqkn;->n:Ljava/util/function/Predicate;

    .line 470
    .line 471
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 472
    .line 473
    new-instance p0, Lqkv;

    .line 474
    .line 475
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 476
    .line 477
    .line 478
    return-object p0

    .line 479
    :pswitch_b
    const-class p0, Lrzb;

    .line 480
    .line 481
    sget-object p1, Lqku;->a:Lqku;

    .line 482
    .line 483
    new-instance v0, Lqkt;

    .line 484
    .line 485
    const/16 v1, 0x68

    .line 486
    .line 487
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 488
    .line 489
    .line 490
    sget-object p0, Lqkq;->a:Lxhg;

    .line 491
    .line 492
    new-instance p0, Lqkn;

    .line 493
    .line 494
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 495
    .line 496
    .line 497
    new-array p1, v2, [Ljava/lang/Class;

    .line 498
    .line 499
    const-class v1, Lsbz;

    .line 500
    .line 501
    aput-object v1, p1, v3

    .line 502
    .line 503
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 504
    .line 505
    .line 506
    new-array p1, v2, [Lqpc;

    .line 507
    .line 508
    sget-object v1, Lnfk;->b:Lnfj;

    .line 509
    .line 510
    aput-object v1, p1, v3

    .line 511
    .line 512
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 513
    .line 514
    .line 515
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 516
    .line 517
    new-instance p0, Lqkv;

    .line 518
    .line 519
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 520
    .line 521
    .line 522
    return-object p0

    .line 523
    :pswitch_c
    const-class p0, Lryx;

    .line 524
    .line 525
    const-class p1, Lrza;

    .line 526
    .line 527
    sget-object v0, Lqku;->c:Lqku;

    .line 528
    .line 529
    new-instance v1, Lqkt;

    .line 530
    .line 531
    const/16 v4, 0xdc

    .line 532
    .line 533
    invoke-direct {v1, v4, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 534
    .line 535
    .line 536
    sget-object p0, Lqkq;->a:Lxhg;

    .line 537
    .line 538
    new-instance p0, Lqkn;

    .line 539
    .line 540
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 541
    .line 542
    .line 543
    new-array p1, v2, [Lqpc;

    .line 544
    .line 545
    sget-object v0, Lnfk;->b:Lnfj;

    .line 546
    .line 547
    aput-object v0, p1, v3

    .line 548
    .line 549
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 550
    .line 551
    .line 552
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 553
    .line 554
    new-instance p0, Lqkv;

    .line 555
    .line 556
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 557
    .line 558
    .line 559
    return-object p0

    .line 560
    :pswitch_d
    const-class p0, Lrwi;

    .line 561
    .line 562
    sget-object v0, Lqku;->b:Lqku;

    .line 563
    .line 564
    new-instance v4, Lqkt;

    .line 565
    .line 566
    const/16 v5, 0xb7

    .line 567
    .line 568
    invoke-direct {v4, v5, p0, p0, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 569
    .line 570
    .line 571
    sget-object p0, Lqkq;->a:Lxhg;

    .line 572
    .line 573
    new-instance p0, Lqkn;

    .line 574
    .line 575
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 576
    .line 577
    .line 578
    sget-object v0, Lrrh;->o:Lomh;

    .line 579
    .line 580
    invoke-virtual {p0, v0}, Lqkn;->k(Lomh;)V

    .line 581
    .line 582
    .line 583
    sget-object v0, Lrrh;->u:Lomh;

    .line 584
    .line 585
    invoke-virtual {p0, v0}, Lqkn;->k(Lomh;)V

    .line 586
    .line 587
    .line 588
    sget-object v0, Lrrh;->t:Lomh;

    .line 589
    .line 590
    invoke-virtual {p0, v0}, Lqkn;->k(Lomh;)V

    .line 591
    .line 592
    .line 593
    const v0, 0x7f140aaa

    .line 594
    .line 595
    .line 596
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 597
    .line 598
    .line 599
    move-result-object p1

    .line 600
    new-instance v0, Lfuv;

    .line 601
    .line 602
    const/16 v5, 0xa

    .line 603
    .line 604
    invoke-direct {v0, v5}, Lfuv;-><init>(I)V

    .line 605
    .line 606
    .line 607
    invoke-virtual {p0, p1, v0}, Lqkn;->e(Ljava/lang/String;Ljava/util/function/BiPredicate;)V

    .line 608
    .line 609
    .line 610
    const/4 p1, 0x3

    .line 611
    new-array p1, p1, [Lqpc;

    .line 612
    .line 613
    sget-object v0, Lpmd;->c:Lqpc;

    .line 614
    .line 615
    aput-object v0, p1, v3

    .line 616
    .line 617
    sget-object v0, Lrjp;->a:Lrjp;

    .line 618
    .line 619
    aput-object v0, p1, v2

    .line 620
    .line 621
    sget-object v0, Lrjb;->a:Lqpc;

    .line 622
    .line 623
    aput-object v0, p1, v1

    .line 624
    .line 625
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 626
    .line 627
    .line 628
    iput-object p0, v4, Lqkt;->f:Lqkn;

    .line 629
    .line 630
    new-instance p0, Lqkv;

    .line 631
    .line 632
    invoke-direct {p0, v4}, Lqkv;-><init>(Lqkt;)V

    .line 633
    .line 634
    .line 635
    return-object p0

    .line 636
    :pswitch_e
    const-class p0, Lrqy;

    .line 637
    .line 638
    const-class p1, Lrqz;

    .line 639
    .line 640
    sget-object v0, Lqku;->b:Lqku;

    .line 641
    .line 642
    new-instance v1, Lqkt;

    .line 643
    .line 644
    const/16 v4, 0xe

    .line 645
    .line 646
    invoke-direct {v1, v4, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 647
    .line 648
    .line 649
    sget-object p0, Lqkq;->a:Lxhg;

    .line 650
    .line 651
    new-instance p0, Lqkn;

    .line 652
    .line 653
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 654
    .line 655
    .line 656
    new-array p1, v2, [Lqpc;

    .line 657
    .line 658
    sget-object v0, Lpmd;->b:Lqpc;

    .line 659
    .line 660
    aput-object v0, p1, v3

    .line 661
    .line 662
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 663
    .line 664
    .line 665
    const/16 p1, 0x1c

    .line 666
    .line 667
    iput p1, p0, Lqkn;->d:I

    .line 668
    .line 669
    iput p1, p0, Lqkn;->e:I

    .line 670
    .line 671
    const-string p1, "oppo"

    .line 672
    .line 673
    const-string v0, "vivo"

    .line 674
    .line 675
    const-string v2, "huawei"

    .line 676
    .line 677
    filled-new-array {v2, p1, v0}, [Ljava/lang/String;

    .line 678
    .line 679
    .line 680
    move-result-object p1

    .line 681
    new-instance v0, Lglg;

    .line 682
    .line 683
    const/16 v2, 0xd

    .line 684
    .line 685
    invoke-direct {v0, p1, v2}, Lglg;-><init>(Ljava/lang/Object;I)V

    .line 686
    .line 687
    .line 688
    iput-object v0, p0, Lqkn;->l:Ljava/util/function/Predicate;

    .line 689
    .line 690
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 691
    .line 692
    new-instance p0, Lqkv;

    .line 693
    .line 694
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 695
    .line 696
    .line 697
    return-object p0

    .line 698
    :pswitch_f
    const-class p0, Lrqv;

    .line 699
    .line 700
    sget-object p1, Lqku;->a:Lqku;

    .line 701
    .line 702
    new-instance v0, Lqkt;

    .line 703
    .line 704
    const/16 v1, 0xd6

    .line 705
    .line 706
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 707
    .line 708
    .line 709
    sget-object p0, Lqkq;->a:Lxhg;

    .line 710
    .line 711
    new-instance p0, Lqkn;

    .line 712
    .line 713
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 714
    .line 715
    .line 716
    new-array p1, v2, [Lqpc;

    .line 717
    .line 718
    sget-object v1, Lnfk;->b:Lnfj;

    .line 719
    .line 720
    aput-object v1, p1, v3

    .line 721
    .line 722
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 723
    .line 724
    .line 725
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 726
    .line 727
    new-instance p0, Lqkv;

    .line 728
    .line 729
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 730
    .line 731
    .line 732
    return-object p0

    .line 733
    :pswitch_10
    const-class p0, Lrqt;

    .line 734
    .line 735
    sget-object v0, Lqku;->b:Lqku;

    .line 736
    .line 737
    new-instance v1, Lqkt;

    .line 738
    .line 739
    const/16 v4, 0xd8

    .line 740
    .line 741
    invoke-direct {v1, v4, p0, p0, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 742
    .line 743
    .line 744
    sget-object p0, Lqkq;->a:Lxhg;

    .line 745
    .line 746
    new-instance p0, Lqkn;

    .line 747
    .line 748
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 749
    .line 750
    .line 751
    const v0, 0x7f140915

    .line 752
    .line 753
    .line 754
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 755
    .line 756
    .line 757
    move-result-object v0

    .line 758
    new-instance v4, Lrqu;

    .line 759
    .line 760
    invoke-direct {v4, p1}, Lrqu;-><init>(Landroid/content/Context;)V

    .line 761
    .line 762
    .line 763
    invoke-virtual {p0, v0, v4}, Lqkn;->e(Ljava/lang/String;Ljava/util/function/BiPredicate;)V

    .line 764
    .line 765
    .line 766
    sget-object p1, Lrra;->a:Lomh;

    .line 767
    .line 768
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 769
    .line 770
    .line 771
    new-array p1, v2, [Lqpc;

    .line 772
    .line 773
    sget-object v0, Lmvj;->a:Lqpc;

    .line 774
    .line 775
    aput-object v0, p1, v3

    .line 776
    .line 777
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 778
    .line 779
    .line 780
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 781
    .line 782
    new-instance p0, Lqkv;

    .line 783
    .line 784
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 785
    .line 786
    .line 787
    goto :goto_1

    .line 788
    :pswitch_11
    const-class p0, Lrnx;

    .line 789
    .line 790
    sget-object p1, Lqku;->b:Lqku;

    .line 791
    .line 792
    new-instance v0, Lqkt;

    .line 793
    .line 794
    const/16 v1, 0x117

    .line 795
    .line 796
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 797
    .line 798
    .line 799
    sget-object p0, Lqkq;->a:Lxhg;

    .line 800
    .line 801
    new-instance p0, Lqkn;

    .line 802
    .line 803
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 804
    .line 805
    .line 806
    new-array p1, v2, [Lqpc;

    .line 807
    .line 808
    sget-object v1, Lnfk;->b:Lnfj;

    .line 809
    .line 810
    aput-object v1, p1, v3

    .line 811
    .line 812
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 813
    .line 814
    .line 815
    sget-object p1, Lrny;->d:Lomh;

    .line 816
    .line 817
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 818
    .line 819
    .line 820
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 821
    .line 822
    new-instance p0, Lqkv;

    .line 823
    .line 824
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 825
    .line 826
    .line 827
    goto :goto_1

    .line 828
    :pswitch_12
    const-class p0, Lrlo;

    .line 829
    .line 830
    sget-object p1, Lqku;->c:Lqku;

    .line 831
    .line 832
    new-instance v0, Lqkt;

    .line 833
    .line 834
    const/16 v1, 0xcd

    .line 835
    .line 836
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 837
    .line 838
    .line 839
    sget-object p0, Lqkq;->a:Lxhg;

    .line 840
    .line 841
    new-instance p0, Lqkn;

    .line 842
    .line 843
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 844
    .line 845
    .line 846
    new-array p1, v2, [Ljava/lang/Class;

    .line 847
    .line 848
    const-class v1, Lrjr;

    .line 849
    .line 850
    aput-object v1, p1, v3

    .line 851
    .line 852
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 853
    .line 854
    .line 855
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 856
    .line 857
    new-instance p0, Lqkv;

    .line 858
    .line 859
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 860
    .line 861
    .line 862
    goto :goto_1

    .line 863
    :pswitch_13
    sget-object p0, Lqkq;->a:Lxhg;

    .line 864
    .line 865
    new-instance p0, Lqkn;

    .line 866
    .line 867
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 868
    .line 869
    .line 870
    const/16 p1, 0x22

    .line 871
    .line 872
    iput p1, p0, Lqkn;->d:I

    .line 873
    .line 874
    new-array p1, v1, [Lqpc;

    .line 875
    .line 876
    sget-object v0, Lnfk;->a:Lqpc;

    .line 877
    .line 878
    aput-object v0, p1, v3

    .line 879
    .line 880
    sget-object v0, Lpiq;->c:Lqpc;

    .line 881
    .line 882
    aput-object v0, p1, v2

    .line 883
    .line 884
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 885
    .line 886
    .line 887
    const-class p1, Lrlv;

    .line 888
    .line 889
    sget-object v0, Lqku;->c:Lqku;

    .line 890
    .line 891
    new-instance v1, Lqkt;

    .line 892
    .line 893
    const/16 v2, 0xd2

    .line 894
    .line 895
    invoke-direct {v1, v2, p1, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 896
    .line 897
    .line 898
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 899
    .line 900
    new-instance p0, Lqkv;

    .line 901
    .line 902
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 903
    .line 904
    .line 905
    :goto_1
    return-object p0

    .line 906
    nop

    .line 907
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
