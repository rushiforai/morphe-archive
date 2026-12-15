.class public final Lkjx;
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
    iput p1, p0, Lkjx;->$cid:I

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
    iget p0, p0, Lkjx;->$cid:I

    .line 2
    .line 3
    packed-switch p0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    new-instance p0, Lnht;

    .line 7
    .line 8
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-direct {p0, p1}, Lnht;-><init>(Landroid/content/Context;)V

    .line 13
    .line 14
    .line 15
    return-object p0

    .line 16
    :pswitch_0
    new-instance p0, Lnhl;

    .line 17
    .line 18
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    invoke-direct {p0, p1}, Lnhl;-><init>(Lqhw;)V

    .line 23
    .line 24
    .line 25
    return-object p0

    .line 26
    :pswitch_1
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    const-class p1, Lngz;

    .line 31
    .line 32
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    check-cast p0, Lngz;

    .line 37
    .line 38
    invoke-interface {p0}, Lngz;->V()Lngy;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    return-object p0

    .line 43
    :pswitch_2
    new-instance p0, Lngn;

    .line 44
    .line 45
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 50
    .line 51
    .line 52
    move-result-object v1

    .line 53
    new-instance v2, Lskr;

    .line 54
    .line 55
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    invoke-direct {v2, p1}, Lskr;-><init>(Landroid/content/Context;)V

    .line 60
    .line 61
    .line 62
    invoke-direct {p0, v0, v1, v2}, Lngn;-><init>(Landroid/content/Context;Lqhw;Lskr;)V

    .line 63
    .line 64
    .line 65
    return-object p0

    .line 66
    :pswitch_3
    new-instance p0, Lnff;

    .line 67
    .line 68
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 69
    .line 70
    .line 71
    move-result-object p1

    .line 72
    check-cast p1, Landroid/app/Application;

    .line 73
    .line 74
    invoke-direct {p0, p1}, Lnff;-><init>(Landroid/app/Application;)V

    .line 75
    .line 76
    .line 77
    return-object p0

    .line 78
    :pswitch_4
    new-instance p0, Lmyl;

    .line 79
    .line 80
    invoke-direct {p0, p1}, Lmyl;-><init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)V

    .line 81
    .line 82
    .line 83
    return-object p0

    .line 84
    :pswitch_5
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    const-class p1, Lsgi;

    .line 89
    .line 90
    new-instance v0, Lmwq;

    .line 91
    .line 92
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    check-cast p0, Lsgi;

    .line 97
    .line 98
    invoke-interface {p0}, Lsgi;->aB()Lsfv;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 103
    .line 104
    .line 105
    move-result-object p1

    .line 106
    iget-object p1, p1, Lnqa;->c:Lycf;

    .line 107
    .line 108
    sget-object v1, Lnqi;->a:Lnqi;

    .line 109
    .line 110
    invoke-direct {v0, p0, p1, v1}, Lmwq;-><init>(Lsfv;Lycf;Lycf;)V

    .line 111
    .line 112
    .line 113
    move-object p0, v0

    .line 114
    return-object p0

    .line 115
    :pswitch_6
    new-instance p0, Lmso;

    .line 116
    .line 117
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 118
    .line 119
    .line 120
    move-result-object p1

    .line 121
    invoke-direct {p0, p1}, Lmso;-><init>(Lqhw;)V

    .line 122
    .line 123
    .line 124
    return-object p0

    .line 125
    :pswitch_7
    new-instance p0, Lmrr;

    .line 126
    .line 127
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 132
    .line 133
    .line 134
    move-result-object v1

    .line 135
    new-instance v2, Lnls;

    .line 136
    .line 137
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 138
    .line 139
    .line 140
    move-result-object v3

    .line 141
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 142
    .line 143
    .line 144
    move-result-object p1

    .line 145
    invoke-direct {v2, v3, p1}, Lnls;-><init>(Landroid/content/Context;Lqhw;)V

    .line 146
    .line 147
    .line 148
    invoke-direct {p0, v0, v1, v2}, Lmrr;-><init>(Landroid/content/Context;Lqhw;Lnls;)V

    .line 149
    .line 150
    .line 151
    goto :goto_0

    .line 152
    :pswitch_8
    new-instance p0, Lkuo;

    .line 153
    .line 154
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 155
    .line 156
    .line 157
    move-result-object p1

    .line 158
    invoke-direct {p0, p1}, Lkuo;-><init>(Lqhw;)V

    .line 159
    .line 160
    .line 161
    goto :goto_0

    .line 162
    :pswitch_9
    new-instance p0, Lkue;

    .line 163
    .line 164
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 165
    .line 166
    .line 167
    move-result-object p1

    .line 168
    invoke-direct {p0, p1}, Lkue;-><init>(Lqhw;)V

    .line 169
    .line 170
    .line 171
    goto :goto_0

    .line 172
    :pswitch_a
    new-instance p0, Lkuc;

    .line 173
    .line 174
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 175
    .line 176
    .line 177
    move-result-object v0

    .line 178
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 179
    .line 180
    .line 181
    move-result-object p1

    .line 182
    invoke-direct {p0, v0, p1}, Lkuc;-><init>(Landroid/content/Context;Lqhw;)V

    .line 183
    .line 184
    .line 185
    goto :goto_0

    .line 186
    :pswitch_b
    new-instance p0, Lktv;

    .line 187
    .line 188
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 189
    .line 190
    .line 191
    move-result-object p1

    .line 192
    invoke-direct {p0, p1}, Lktv;-><init>(Landroid/content/Context;)V

    .line 193
    .line 194
    .line 195
    goto :goto_0

    .line 196
    :pswitch_c
    new-instance p0, Lksw;

    .line 197
    .line 198
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 199
    .line 200
    .line 201
    move-result-object v0

    .line 202
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 203
    .line 204
    .line 205
    move-result-object p1

    .line 206
    invoke-direct {p0, v0, p1}, Lksw;-><init>(Landroid/content/Context;Lqhw;)V

    .line 207
    .line 208
    .line 209
    goto :goto_0

    .line 210
    :pswitch_d
    new-instance p0, Lkpz;

    .line 211
    .line 212
    invoke-direct {p0, p1}, Lkpz;-><init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)V

    .line 213
    .line 214
    .line 215
    goto :goto_0

    .line 216
    :pswitch_e
    new-instance p0, Lkoz;

    .line 217
    .line 218
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 219
    .line 220
    .line 221
    goto :goto_0

    .line 222
    :pswitch_f
    new-instance p0, Lknj;

    .line 223
    .line 224
    invoke-direct {p0, p1}, Lknj;-><init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)V

    .line 225
    .line 226
    .line 227
    goto :goto_0

    .line 228
    :pswitch_10
    new-instance p0, Lkmb;

    .line 229
    .line 230
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 231
    .line 232
    .line 233
    move-result-object p1

    .line 234
    invoke-direct {p0, p1}, Lkmb;-><init>(Lqhw;)V

    .line 235
    .line 236
    .line 237
    goto :goto_0

    .line 238
    :pswitch_11
    new-instance p0, Lkli;

    .line 239
    .line 240
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 241
    .line 242
    .line 243
    goto :goto_0

    .line 244
    :pswitch_12
    new-instance p0, Lkiq;

    .line 245
    .line 246
    invoke-direct {p0, p1}, Lkiq;-><init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)V

    .line 247
    .line 248
    .line 249
    goto :goto_0

    .line 250
    :pswitch_13
    new-instance p0, Lkjw;

    .line 251
    .line 252
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 253
    .line 254
    .line 255
    move-result-object p1

    .line 256
    invoke-direct {p0, p1}, Lkjw;-><init>(Landroid/content/Context;)V

    .line 257
    .line 258
    .line 259
    :goto_0
    return-object p0

    .line 260
    nop

    .line 261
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
    .locals 7

    .line 1
    iget p0, p0, Lkjx;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x3

    .line 4
    const v1, 0x7f140979

    .line 5
    .line 6
    .line 7
    const/4 v2, 0x2

    .line 8
    const/4 v3, 0x0

    .line 9
    const/4 v4, 0x1

    .line 10
    packed-switch p0, :pswitch_data_0

    .line 11
    .line 12
    .line 13
    const-class p0, Lnht;

    .line 14
    .line 15
    sget-object p1, Lqku;->c:Lqku;

    .line 16
    .line 17
    new-instance v0, Lqkt;

    .line 18
    .line 19
    const/16 v1, 0x143

    .line 20
    .line 21
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 22
    .line 23
    .line 24
    sget-object p0, Lqkq;->a:Lxhg;

    .line 25
    .line 26
    new-instance p0, Lqkn;

    .line 27
    .line 28
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 29
    .line 30
    .line 31
    new-array p1, v4, [Lqpc;

    .line 32
    .line 33
    sget-object v1, Lnfk;->b:Lnfj;

    .line 34
    .line 35
    aput-object v1, p1, v3

    .line 36
    .line 37
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 38
    .line 39
    .line 40
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 41
    .line 42
    new-instance p0, Lqkv;

    .line 43
    .line 44
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 45
    .line 46
    .line 47
    return-object p0

    .line 48
    :pswitch_0
    const-class p0, Lnhl;

    .line 49
    .line 50
    sget-object p1, Lqku;->c:Lqku;

    .line 51
    .line 52
    new-instance v0, Lqkt;

    .line 53
    .line 54
    const/16 v1, 0x4d

    .line 55
    .line 56
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 57
    .line 58
    .line 59
    sget-object p0, Lqkq;->a:Lxhg;

    .line 60
    .line 61
    new-instance p0, Lqkn;

    .line 62
    .line 63
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 64
    .line 65
    .line 66
    new-array p1, v4, [Lqpc;

    .line 67
    .line 68
    sget-object v1, Lnfk;->b:Lnfj;

    .line 69
    .line 70
    aput-object v1, p1, v3

    .line 71
    .line 72
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 73
    .line 74
    .line 75
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 76
    .line 77
    new-instance p0, Lqkv;

    .line 78
    .line 79
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 80
    .line 81
    .line 82
    return-object p0

    .line 83
    :pswitch_1
    const-class p0, Lngy;

    .line 84
    .line 85
    sget-object p1, Lqku;->b:Lqku;

    .line 86
    .line 87
    new-instance v0, Lqkt;

    .line 88
    .line 89
    const/16 v1, 0x15b

    .line 90
    .line 91
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 92
    .line 93
    .line 94
    sget-object p0, Lqkq;->a:Lxhg;

    .line 95
    .line 96
    new-instance p0, Lqkn;

    .line 97
    .line 98
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 99
    .line 100
    .line 101
    new-array p1, v4, [Lqpc;

    .line 102
    .line 103
    sget-object v1, Lpmd;->a:Lqpc;

    .line 104
    .line 105
    aput-object v1, p1, v3

    .line 106
    .line 107
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 108
    .line 109
    .line 110
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 111
    .line 112
    new-instance p0, Lqkv;

    .line 113
    .line 114
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 115
    .line 116
    .line 117
    return-object p0

    .line 118
    :pswitch_2
    const-class p0, Lngn;

    .line 119
    .line 120
    sget-object p1, Lqku;->b:Lqku;

    .line 121
    .line 122
    new-instance v0, Lqkt;

    .line 123
    .line 124
    const/16 v1, 0xc

    .line 125
    .line 126
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 127
    .line 128
    .line 129
    sget-object p0, Lqkq;->a:Lxhg;

    .line 130
    .line 131
    new-instance p0, Lqkn;

    .line 132
    .line 133
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 134
    .line 135
    .line 136
    sget-object p1, Lnfs;->a:Lomh;

    .line 137
    .line 138
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 139
    .line 140
    .line 141
    new-array p1, v4, [Lqpc;

    .line 142
    .line 143
    sget-object v1, Lmvj;->a:Lqpc;

    .line 144
    .line 145
    aput-object v1, p1, v3

    .line 146
    .line 147
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 148
    .line 149
    .line 150
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 151
    .line 152
    new-instance p0, Lqkv;

    .line 153
    .line 154
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 155
    .line 156
    .line 157
    return-object p0

    .line 158
    :pswitch_3
    const-class p0, Lnff;

    .line 159
    .line 160
    sget-object p1, Lqku;->b:Lqku;

    .line 161
    .line 162
    new-instance v0, Lqkt;

    .line 163
    .line 164
    const/16 v1, 0x51

    .line 165
    .line 166
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 167
    .line 168
    .line 169
    new-instance p0, Lqkv;

    .line 170
    .line 171
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 172
    .line 173
    .line 174
    return-object p0

    .line 175
    :pswitch_4
    const-class p0, Lmuq;

    .line 176
    .line 177
    const-class p1, Lmyl;

    .line 178
    .line 179
    sget-object v0, Lqku;->b:Lqku;

    .line 180
    .line 181
    new-instance v1, Lqkt;

    .line 182
    .line 183
    invoke-direct {v1, v2, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 184
    .line 185
    .line 186
    sget-object p0, Lmvf;->a:Lqge;

    .line 187
    .line 188
    invoke-virtual {v1, p0}, Lqkt;->a(Lqge;)V

    .line 189
    .line 190
    .line 191
    sget-object p0, Lqkq;->a:Lxhg;

    .line 192
    .line 193
    new-instance p0, Lqkn;

    .line 194
    .line 195
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 196
    .line 197
    .line 198
    new-array p1, v4, [Lqpc;

    .line 199
    .line 200
    sget-object v0, Lpmd;->a:Lqpc;

    .line 201
    .line 202
    aput-object v0, p1, v3

    .line 203
    .line 204
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 205
    .line 206
    .line 207
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 208
    .line 209
    new-instance p0, Lqkv;

    .line 210
    .line 211
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 212
    .line 213
    .line 214
    return-object p0

    .line 215
    :pswitch_5
    const-class p0, Lmwq;

    .line 216
    .line 217
    sget-object p1, Lqku;->b:Lqku;

    .line 218
    .line 219
    new-instance v0, Lqkt;

    .line 220
    .line 221
    const/16 v1, 0x15d

    .line 222
    .line 223
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 224
    .line 225
    .line 226
    sget-object p0, Lqkq;->a:Lxhg;

    .line 227
    .line 228
    new-instance p0, Lqkn;

    .line 229
    .line 230
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 231
    .line 232
    .line 233
    new-array p1, v2, [Lqpc;

    .line 234
    .line 235
    sget-object v1, Lmvj;->a:Lqpc;

    .line 236
    .line 237
    aput-object v1, p1, v3

    .line 238
    .line 239
    sget-object v1, Lpmd;->b:Lqpc;

    .line 240
    .line 241
    aput-object v1, p1, v4

    .line 242
    .line 243
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 244
    .line 245
    .line 246
    new-instance p1, Lfuv;

    .line 247
    .line 248
    const/4 v1, 0x5

    .line 249
    invoke-direct {p1, v1}, Lfuv;-><init>(I)V

    .line 250
    .line 251
    .line 252
    const-string v1, "stop_showing_access_points_customization_hint"

    .line 253
    .line 254
    invoke-virtual {p0, v1, p1}, Lqkn;->e(Ljava/lang/String;Ljava/util/function/BiPredicate;)V

    .line 255
    .line 256
    .line 257
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 258
    .line 259
    new-instance p0, Lqkv;

    .line 260
    .line 261
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 262
    .line 263
    .line 264
    return-object p0

    .line 265
    :pswitch_6
    const-class p0, Lmso;

    .line 266
    .line 267
    sget-object p1, Lqku;->b:Lqku;

    .line 268
    .line 269
    new-instance v0, Lqkt;

    .line 270
    .line 271
    const/16 v1, 0xa1

    .line 272
    .line 273
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 274
    .line 275
    .line 276
    sget-object p0, Lqkq;->a:Lxhg;

    .line 277
    .line 278
    new-instance p0, Lqkn;

    .line 279
    .line 280
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 281
    .line 282
    .line 283
    sget-object p1, Lmsb;->d:Lomh;

    .line 284
    .line 285
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 286
    .line 287
    .line 288
    new-array p1, v2, [Lqpc;

    .line 289
    .line 290
    sget-object v1, Lpmd;->a:Lqpc;

    .line 291
    .line 292
    aput-object v1, p1, v3

    .line 293
    .line 294
    sget-object v1, Lrjk;->a:Lqpc;

    .line 295
    .line 296
    aput-object v1, p1, v4

    .line 297
    .line 298
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 299
    .line 300
    .line 301
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 302
    .line 303
    new-instance p0, Lqkv;

    .line 304
    .line 305
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 306
    .line 307
    .line 308
    return-object p0

    .line 309
    :pswitch_7
    const-class p0, Lmrr;

    .line 310
    .line 311
    sget-object p1, Lqku;->b:Lqku;

    .line 312
    .line 313
    new-instance v1, Lqkt;

    .line 314
    .line 315
    invoke-direct {v1, v0, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 316
    .line 317
    .line 318
    sget-object p0, Lqkq;->a:Lxhg;

    .line 319
    .line 320
    new-instance p0, Lqkn;

    .line 321
    .line 322
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 323
    .line 324
    .line 325
    new-array p1, v4, [Ljava/lang/Class;

    .line 326
    .line 327
    const-class v0, Lmrt;

    .line 328
    .line 329
    aput-object v0, p1, v3

    .line 330
    .line 331
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 332
    .line 333
    .line 334
    new-array p1, v2, [Lqpc;

    .line 335
    .line 336
    sget-object v0, Lpmd;->a:Lqpc;

    .line 337
    .line 338
    aput-object v0, p1, v3

    .line 339
    .line 340
    sget-object v0, Lmvj;->a:Lqpc;

    .line 341
    .line 342
    aput-object v0, p1, v4

    .line 343
    .line 344
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 345
    .line 346
    .line 347
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 348
    .line 349
    new-instance p0, Lqkv;

    .line 350
    .line 351
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 352
    .line 353
    .line 354
    return-object p0

    .line 355
    :pswitch_8
    const-class p0, Lkug;

    .line 356
    .line 357
    const-class v0, Lkuo;

    .line 358
    .line 359
    sget-object v2, Lqku;->d:Lqku;

    .line 360
    .line 361
    new-instance v5, Lqkt;

    .line 362
    .line 363
    const/16 v6, 0x94

    .line 364
    .line 365
    invoke-direct {v5, v6, p0, v0, v2}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 366
    .line 367
    .line 368
    sget-object p0, Lqkq;->a:Lxhg;

    .line 369
    .line 370
    new-instance p0, Lqkn;

    .line 371
    .line 372
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 373
    .line 374
    .line 375
    sget-object v0, Ltly;->a:Lomh;

    .line 376
    .line 377
    invoke-virtual {p0, v0}, Lqkn;->k(Lomh;)V

    .line 378
    .line 379
    .line 380
    invoke-virtual {p1, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 381
    .line 382
    .line 383
    move-result-object p1

    .line 384
    invoke-virtual {p0, p1}, Lqkn;->f(Ljava/lang/String;)V

    .line 385
    .line 386
    .line 387
    new-array p1, v4, [Lqpc;

    .line 388
    .line 389
    sget-object v0, Lpmd;->b:Lqpc;

    .line 390
    .line 391
    aput-object v0, p1, v3

    .line 392
    .line 393
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 394
    .line 395
    .line 396
    iput-object p0, v5, Lqkt;->f:Lqkn;

    .line 397
    .line 398
    new-instance p0, Lqkv;

    .line 399
    .line 400
    invoke-direct {p0, v5}, Lqkv;-><init>(Lqkt;)V

    .line 401
    .line 402
    .line 403
    return-object p0

    .line 404
    :pswitch_9
    const-class p0, Lkuf;

    .line 405
    .line 406
    const-class p1, Lkue;

    .line 407
    .line 408
    sget-object v0, Lqku;->d:Lqku;

    .line 409
    .line 410
    new-instance v1, Lqkt;

    .line 411
    .line 412
    const/16 v2, 0x4a

    .line 413
    .line 414
    invoke-direct {v1, v2, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 415
    .line 416
    .line 417
    sget-object p0, Lqkq;->a:Lxhg;

    .line 418
    .line 419
    new-instance p0, Lqkn;

    .line 420
    .line 421
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 422
    .line 423
    .line 424
    sget-object p1, Lktp;->c:Lomh;

    .line 425
    .line 426
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 427
    .line 428
    .line 429
    new-array p1, v4, [Lqpc;

    .line 430
    .line 431
    sget-object v0, Lnfk;->b:Lnfj;

    .line 432
    .line 433
    aput-object v0, p1, v3

    .line 434
    .line 435
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 436
    .line 437
    .line 438
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 439
    .line 440
    new-instance p0, Lqkv;

    .line 441
    .line 442
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 443
    .line 444
    .line 445
    return-object p0

    .line 446
    :pswitch_a
    const-class p0, Lktw;

    .line 447
    .line 448
    const-class p1, Lkuc;

    .line 449
    .line 450
    sget-object v0, Lqku;->b:Lqku;

    .line 451
    .line 452
    new-instance v1, Lqkt;

    .line 453
    .line 454
    const/16 v2, 0xf0

    .line 455
    .line 456
    invoke-direct {v1, v2, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 457
    .line 458
    .line 459
    sget-object p0, Lqkq;->a:Lxhg;

    .line 460
    .line 461
    new-instance p0, Lqkn;

    .line 462
    .line 463
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 464
    .line 465
    .line 466
    sget-object p1, Ltly;->a:Lomh;

    .line 467
    .line 468
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 469
    .line 470
    .line 471
    new-array p1, v4, [Lqpc;

    .line 472
    .line 473
    sget-object v0, Lnfk;->b:Lnfj;

    .line 474
    .line 475
    aput-object v0, p1, v3

    .line 476
    .line 477
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 478
    .line 479
    .line 480
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 481
    .line 482
    new-instance p0, Lqkv;

    .line 483
    .line 484
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 485
    .line 486
    .line 487
    return-object p0

    .line 488
    :pswitch_b
    const-class p0, Lktv;

    .line 489
    .line 490
    sget-object v0, Lqku;->b:Lqku;

    .line 491
    .line 492
    new-instance v1, Lqkt;

    .line 493
    .line 494
    const/16 v2, 0x31

    .line 495
    .line 496
    invoke-direct {v1, v2, p0, p0, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 497
    .line 498
    .line 499
    sget-object p0, Lqkq;->a:Lxhg;

    .line 500
    .line 501
    new-instance p0, Lqkn;

    .line 502
    .line 503
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 504
    .line 505
    .line 506
    sget-object v0, Lsms;->A:Lomh;

    .line 507
    .line 508
    invoke-virtual {p0, v0}, Lqkn;->k(Lomh;)V

    .line 509
    .line 510
    .line 511
    sget-object v0, Lsms;->y:Lomd;

    .line 512
    .line 513
    invoke-virtual {v0, p1}, Lomd;->d(Landroid/content/Context;)Lomh;

    .line 514
    .line 515
    .line 516
    move-result-object p1

    .line 517
    invoke-virtual {p0, p1}, Lqkn;->j(Lomh;)V

    .line 518
    .line 519
    .line 520
    new-array p1, v4, [Lqpc;

    .line 521
    .line 522
    sget-object v0, Lmvj;->a:Lqpc;

    .line 523
    .line 524
    aput-object v0, p1, v3

    .line 525
    .line 526
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 527
    .line 528
    .line 529
    new-array p1, v4, [Ljava/lang/Class;

    .line 530
    .line 531
    const-class v0, Lktw;

    .line 532
    .line 533
    aput-object v0, p1, v3

    .line 534
    .line 535
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 536
    .line 537
    .line 538
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 539
    .line 540
    new-instance p0, Lqkv;

    .line 541
    .line 542
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 543
    .line 544
    .line 545
    return-object p0

    .line 546
    :pswitch_c
    const-class p0, Lkss;

    .line 547
    .line 548
    const-class p1, Lksw;

    .line 549
    .line 550
    sget-object v0, Lqku;->d:Lqku;

    .line 551
    .line 552
    new-instance v1, Lqkt;

    .line 553
    .line 554
    const/16 v2, 0xa0

    .line 555
    .line 556
    invoke-direct {v1, v2, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 557
    .line 558
    .line 559
    sget-object p0, Lqkq;->a:Lxhg;

    .line 560
    .line 561
    new-instance p0, Lqkn;

    .line 562
    .line 563
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 564
    .line 565
    .line 566
    sget-object p1, Lktp;->d:Lomh;

    .line 567
    .line 568
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 569
    .line 570
    .line 571
    new-array p1, v4, [Lqpc;

    .line 572
    .line 573
    sget-object v0, Lnfk;->b:Lnfj;

    .line 574
    .line 575
    aput-object v0, p1, v3

    .line 576
    .line 577
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 578
    .line 579
    .line 580
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 581
    .line 582
    new-instance p0, Lqkv;

    .line 583
    .line 584
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 585
    .line 586
    .line 587
    return-object p0

    .line 588
    :pswitch_d
    const-class p0, Lkpz;

    .line 589
    .line 590
    sget-object p1, Lqku;->b:Lqku;

    .line 591
    .line 592
    new-instance v0, Lqkt;

    .line 593
    .line 594
    const/16 v1, 0xee

    .line 595
    .line 596
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 597
    .line 598
    .line 599
    sget-object p0, Lqkq;->a:Lxhg;

    .line 600
    .line 601
    new-instance p0, Lqkn;

    .line 602
    .line 603
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 604
    .line 605
    .line 606
    new-array p1, v4, [Lqpc;

    .line 607
    .line 608
    sget-object v1, Lpmd;->b:Lqpc;

    .line 609
    .line 610
    aput-object v1, p1, v3

    .line 611
    .line 612
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 613
    .line 614
    .line 615
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 616
    .line 617
    new-instance p0, Lqkv;

    .line 618
    .line 619
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 620
    .line 621
    .line 622
    return-object p0

    .line 623
    :pswitch_e
    const-class p0, Lkoz;

    .line 624
    .line 625
    sget-object v0, Lqku;->a:Lqku;

    .line 626
    .line 627
    new-instance v2, Lqkt;

    .line 628
    .line 629
    const/16 v5, 0x124

    .line 630
    .line 631
    invoke-direct {v2, v5, p0, p0, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 632
    .line 633
    .line 634
    sget-object p0, Lqkq;->a:Lxhg;

    .line 635
    .line 636
    new-instance p0, Lqkn;

    .line 637
    .line 638
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 639
    .line 640
    .line 641
    invoke-virtual {p1, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 642
    .line 643
    .line 644
    move-result-object p1

    .line 645
    invoke-virtual {p0, p1}, Lqkn;->f(Ljava/lang/String;)V

    .line 646
    .line 647
    .line 648
    new-array p1, v4, [Lqpc;

    .line 649
    .line 650
    sget-object v0, Lpmd;->b:Lqpc;

    .line 651
    .line 652
    aput-object v0, p1, v3

    .line 653
    .line 654
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 655
    .line 656
    .line 657
    sget-object p1, Ltly;->a:Lomh;

    .line 658
    .line 659
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 660
    .line 661
    .line 662
    sget-object p1, Lknv;->b:Lomh;

    .line 663
    .line 664
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 665
    .line 666
    .line 667
    sget-object p1, Loam;->a:Loam;

    .line 668
    .line 669
    invoke-virtual {p0, p1}, Lqkn;->a(Loam;)V

    .line 670
    .line 671
    .line 672
    sget-object p1, Loam;->f:Loam;

    .line 673
    .line 674
    invoke-virtual {p0, p1}, Lqkn;->a(Loam;)V

    .line 675
    .line 676
    .line 677
    sget-object p1, Loam;->b:Loam;

    .line 678
    .line 679
    invoke-virtual {p0, p1}, Lqkn;->a(Loam;)V

    .line 680
    .line 681
    .line 682
    sget-object p1, Loam;->g:Loam;

    .line 683
    .line 684
    invoke-virtual {p0, p1}, Lqkn;->a(Loam;)V

    .line 685
    .line 686
    .line 687
    sget-object p1, Loam;->h:Loam;

    .line 688
    .line 689
    invoke-virtual {p0, p1}, Lqkn;->a(Loam;)V

    .line 690
    .line 691
    .line 692
    iput-object p0, v2, Lqkt;->f:Lqkn;

    .line 693
    .line 694
    new-instance p0, Lqkv;

    .line 695
    .line 696
    invoke-direct {p0, v2}, Lqkv;-><init>(Lqkt;)V

    .line 697
    .line 698
    .line 699
    return-object p0

    .line 700
    :pswitch_f
    const-class p0, Lkni;

    .line 701
    .line 702
    const-class v0, Lknj;

    .line 703
    .line 704
    sget-object v2, Lqku;->b:Lqku;

    .line 705
    .line 706
    new-instance v5, Lqkt;

    .line 707
    .line 708
    const/16 v6, 0xeb

    .line 709
    .line 710
    invoke-direct {v5, v6, p0, v0, v2}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 711
    .line 712
    .line 713
    sget-object p0, Lqkq;->a:Lxhg;

    .line 714
    .line 715
    new-instance p0, Lqkn;

    .line 716
    .line 717
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 718
    .line 719
    .line 720
    sget-object v0, Ltly;->a:Lomh;

    .line 721
    .line 722
    invoke-virtual {p0, v0}, Lqkn;->k(Lomh;)V

    .line 723
    .line 724
    .line 725
    invoke-virtual {p1, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 726
    .line 727
    .line 728
    move-result-object p1

    .line 729
    invoke-virtual {p0, p1}, Lqkn;->f(Ljava/lang/String;)V

    .line 730
    .line 731
    .line 732
    new-array p1, v4, [Lqpc;

    .line 733
    .line 734
    sget-object v0, Lpmd;->b:Lqpc;

    .line 735
    .line 736
    aput-object v0, p1, v3

    .line 737
    .line 738
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 739
    .line 740
    .line 741
    iput-object p0, v5, Lqkt;->f:Lqkn;

    .line 742
    .line 743
    new-instance p0, Lqkv;

    .line 744
    .line 745
    invoke-direct {p0, v5}, Lqkv;-><init>(Lqkt;)V

    .line 746
    .line 747
    .line 748
    return-object p0

    .line 749
    :pswitch_10
    sget-object p0, Lqkq;->a:Lxhg;

    .line 750
    .line 751
    new-instance p0, Lqkn;

    .line 752
    .line 753
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 754
    .line 755
    .line 756
    sget-object p1, Lklj;->a:Lomh;

    .line 757
    .line 758
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 759
    .line 760
    .line 761
    new-array p1, v4, [Ljava/lang/Class;

    .line 762
    .line 763
    const-class v1, Lkli;

    .line 764
    .line 765
    aput-object v1, p1, v3

    .line 766
    .line 767
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 768
    .line 769
    .line 770
    new-array p1, v0, [Lqpc;

    .line 771
    .line 772
    sget-object v0, Lrjb;->a:Lqpc;

    .line 773
    .line 774
    aput-object v0, p1, v3

    .line 775
    .line 776
    sget-object v0, Lpmd;->b:Lqpc;

    .line 777
    .line 778
    aput-object v0, p1, v4

    .line 779
    .line 780
    sget-object v0, Lrjp;->a:Lrjp;

    .line 781
    .line 782
    aput-object v0, p1, v2

    .line 783
    .line 784
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 785
    .line 786
    .line 787
    const-class p1, Lcom/google/android/apps/inputmethod/libs/translate/ITranslateUiExtension;

    .line 788
    .line 789
    const-class v0, Lkmb;

    .line 790
    .line 791
    sget-object v1, Lqku;->a:Lqku;

    .line 792
    .line 793
    new-instance v2, Lqkt;

    .line 794
    .line 795
    const/16 v3, 0xe0

    .line 796
    .line 797
    invoke-direct {v2, v3, p1, v0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 798
    .line 799
    .line 800
    iput-object p0, v2, Lqkt;->f:Lqkn;

    .line 801
    .line 802
    new-instance p0, Lqkv;

    .line 803
    .line 804
    invoke-direct {p0, v2}, Lqkv;-><init>(Lqkt;)V

    .line 805
    .line 806
    .line 807
    goto :goto_0

    .line 808
    :pswitch_11
    const-class p0, Lkli;

    .line 809
    .line 810
    sget-object p1, Lqku;->b:Lqku;

    .line 811
    .line 812
    new-instance v0, Lqkt;

    .line 813
    .line 814
    const/16 v1, 0xdf

    .line 815
    .line 816
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 817
    .line 818
    .line 819
    sget-object p0, Lqkq;->a:Lxhg;

    .line 820
    .line 821
    new-instance p0, Lqkn;

    .line 822
    .line 823
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 824
    .line 825
    .line 826
    sget-object p1, Lklj;->a:Lomh;

    .line 827
    .line 828
    invoke-virtual {p0, p1}, Lqkn;->j(Lomh;)V

    .line 829
    .line 830
    .line 831
    new-array p1, v2, [Lqpc;

    .line 832
    .line 833
    sget-object v1, Lmvj;->a:Lqpc;

    .line 834
    .line 835
    aput-object v1, p1, v3

    .line 836
    .line 837
    sget-object v1, Lpiy;->a:Lpiy;

    .line 838
    .line 839
    aput-object v1, p1, v4

    .line 840
    .line 841
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 842
    .line 843
    .line 844
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 845
    .line 846
    new-instance p0, Lqkv;

    .line 847
    .line 848
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 849
    .line 850
    .line 851
    goto :goto_0

    .line 852
    :pswitch_12
    const-class p0, Lkiq;

    .line 853
    .line 854
    sget-object p1, Lqku;->a:Lqku;

    .line 855
    .line 856
    new-instance v0, Lqkt;

    .line 857
    .line 858
    const/16 v1, 0x92

    .line 859
    .line 860
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 861
    .line 862
    .line 863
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
    new-array p1, v4, [Lqpc;

    .line 871
    .line 872
    sget-object v1, Lpmd;->b:Lqpc;

    .line 873
    .line 874
    aput-object v1, p1, v3

    .line 875
    .line 876
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 877
    .line 878
    .line 879
    new-array p1, v4, [Ljava/lang/Class;

    .line 880
    .line 881
    const-class v1, Lsbz;

    .line 882
    .line 883
    aput-object v1, p1, v3

    .line 884
    .line 885
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 886
    .line 887
    .line 888
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 889
    .line 890
    new-instance p0, Lqkv;

    .line 891
    .line 892
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 893
    .line 894
    .line 895
    goto :goto_0

    .line 896
    :pswitch_13
    const-class p0, Lkjw;

    .line 897
    .line 898
    sget-object p1, Lqku;->a:Lqku;

    .line 899
    .line 900
    new-instance v0, Lqkt;

    .line 901
    .line 902
    const/16 v1, 0x176

    .line 903
    .line 904
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 905
    .line 906
    .line 907
    sget-object p0, Lqkq;->a:Lxhg;

    .line 908
    .line 909
    new-instance p0, Lqkn;

    .line 910
    .line 911
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 912
    .line 913
    .line 914
    new-array p1, v4, [Lqpc;

    .line 915
    .line 916
    sget-object v1, Lnfk;->b:Lnfj;

    .line 917
    .line 918
    aput-object v1, p1, v3

    .line 919
    .line 920
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 921
    .line 922
    .line 923
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 924
    .line 925
    new-instance p0, Lqkv;

    .line 926
    .line 927
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 928
    .line 929
    .line 930
    :goto_0
    return-object p0

    .line 931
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
