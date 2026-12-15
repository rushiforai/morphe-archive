.class public final Lgdo;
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
    iput p1, p0, Lgdo;->$cid:I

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
    .locals 5

    .line 1
    iget p0, p0, Lgdo;->$cid:I

    .line 2
    .line 3
    packed-switch p0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    new-instance v0, Lhjo;

    .line 11
    .line 12
    invoke-static {p0}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    invoke-direct {v0, p0, v1, p1}, Lhjo;-><init>(Landroid/content/Context;Lphq;Lqhw;)V

    .line 21
    .line 22
    .line 23
    goto/16 :goto_0

    .line 24
    .line 25
    :pswitch_0
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    const-class p1, Lhif;

    .line 30
    .line 31
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    check-cast p0, Lhif;

    .line 36
    .line 37
    invoke-interface {p0}, Lhif;->s()Lhie;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    return-object p0

    .line 42
    :pswitch_1
    new-instance p0, Lhgv;

    .line 43
    .line 44
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 45
    .line 46
    .line 47
    return-object p0

    .line 48
    :pswitch_2
    new-instance p0, Lhgk;

    .line 49
    .line 50
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 51
    .line 52
    .line 53
    return-object p0

    .line 54
    :pswitch_3
    new-instance p0, Lhfg;

    .line 55
    .line 56
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 57
    .line 58
    .line 59
    return-object p0

    .line 60
    :pswitch_4
    new-instance p0, Lhek;

    .line 61
    .line 62
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    invoke-direct {p0, p1}, Lhek;-><init>(Lqhw;)V

    .line 67
    .line 68
    .line 69
    return-object p0

    .line 70
    :pswitch_5
    new-instance p0, Lhdf;

    .line 71
    .line 72
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 73
    .line 74
    .line 75
    move-result-object p1

    .line 76
    invoke-direct {p0, p1}, Lhdf;-><init>(Landroid/content/Context;)V

    .line 77
    .line 78
    .line 79
    return-object p0

    .line 80
    :pswitch_6
    new-instance p0, Lhdc;

    .line 81
    .line 82
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 83
    .line 84
    .line 85
    return-object p0

    .line 86
    :pswitch_7
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    const-class p1, Lgyz;

    .line 91
    .line 92
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    check-cast p0, Lgyz;

    .line 97
    .line 98
    invoke-interface {p0}, Lgyz;->r()Lgyy;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    return-object p0

    .line 103
    :pswitch_8
    new-instance p0, Lgsy;

    .line 104
    .line 105
    invoke-direct {p0, p1}, Lgsy;-><init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)V

    .line 106
    .line 107
    .line 108
    return-object p0

    .line 109
    :pswitch_9
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 110
    .line 111
    .line 112
    move-result-object p0

    .line 113
    const-class p1, Lgpv;

    .line 114
    .line 115
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    check-cast p0, Lgpv;

    .line 120
    .line 121
    invoke-interface {p0}, Lgpv;->n()Lgpu;

    .line 122
    .line 123
    .line 124
    move-result-object p0

    .line 125
    return-object p0

    .line 126
    :pswitch_a
    new-instance p0, Lgnv;

    .line 127
    .line 128
    invoke-direct {p0, p1}, Lgnv;-><init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)V

    .line 129
    .line 130
    .line 131
    return-object p0

    .line 132
    :pswitch_b
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    const-class p1, Lgmz;

    .line 137
    .line 138
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    move-result-object p0

    .line 142
    check-cast p0, Lgmz;

    .line 143
    .line 144
    invoke-interface {p0}, Lgmz;->m()Lgmy;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    goto :goto_1

    .line 149
    :pswitch_c
    new-instance p0, Lgkq;

    .line 150
    .line 151
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 152
    .line 153
    .line 154
    move-result-object p1

    .line 155
    invoke-direct {p0, p1}, Lgkq;-><init>(Lqhw;)V

    .line 156
    .line 157
    .line 158
    goto :goto_1

    .line 159
    :pswitch_d
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 160
    .line 161
    .line 162
    move-result-object p0

    .line 163
    const-class p1, Lgka;

    .line 164
    .line 165
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 166
    .line 167
    .line 168
    move-result-object p0

    .line 169
    check-cast p0, Lgka;

    .line 170
    .line 171
    invoke-interface {p0}, Lgka;->l()Lgjz;

    .line 172
    .line 173
    .line 174
    move-result-object p0

    .line 175
    goto :goto_1

    .line 176
    :pswitch_e
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 177
    .line 178
    .line 179
    move-result-object p0

    .line 180
    const-class p1, Lgjv;

    .line 181
    .line 182
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 183
    .line 184
    .line 185
    move-result-object p0

    .line 186
    check-cast p0, Lgjv;

    .line 187
    .line 188
    invoke-interface {p0}, Lgjv;->k()Lgju;

    .line 189
    .line 190
    .line 191
    move-result-object p0

    .line 192
    goto :goto_1

    .line 193
    :pswitch_f
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 194
    .line 195
    .line 196
    move-result-object p0

    .line 197
    new-instance v0, Lgis;

    .line 198
    .line 199
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 200
    .line 201
    .line 202
    move-result-object v1

    .line 203
    new-instance v2, Lcte;

    .line 204
    .line 205
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 206
    .line 207
    .line 208
    move-result-object p1

    .line 209
    invoke-static {p0}, Lgta;->a(Landroid/content/Context;)Lgta;

    .line 210
    .line 211
    .line 212
    move-result-object v3

    .line 213
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 214
    .line 215
    .line 216
    move-result-object v4

    .line 217
    iget-object v4, v4, Lnqa;->c:Lycf;

    .line 218
    .line 219
    invoke-direct {v2, p0, p1, v3, v4}, Lcte;-><init>(Landroid/content/Context;Lqhw;Lgta;Lyce;)V

    .line 220
    .line 221
    .line 222
    invoke-direct {v0, v1, v2}, Lgis;-><init>(Lqhw;Lcte;)V

    .line 223
    .line 224
    .line 225
    :goto_0
    move-object p0, v0

    .line 226
    goto :goto_1

    .line 227
    :pswitch_10
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 228
    .line 229
    .line 230
    move-result-object p0

    .line 231
    const-class p1, Lgfi;

    .line 232
    .line 233
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 234
    .line 235
    .line 236
    move-result-object p0

    .line 237
    check-cast p0, Lgfi;

    .line 238
    .line 239
    invoke-interface {p0}, Lgfi;->i()Lgfh;

    .line 240
    .line 241
    .line 242
    move-result-object p0

    .line 243
    goto :goto_1

    .line 244
    :pswitch_11
    new-instance p0, Lgdw;

    .line 245
    .line 246
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 247
    .line 248
    .line 249
    move-result-object p1

    .line 250
    invoke-direct {p0, p1}, Lgdw;-><init>(Lqhw;)V

    .line 251
    .line 252
    .line 253
    goto :goto_1

    .line 254
    :pswitch_12
    new-instance p0, Lgdm;

    .line 255
    .line 256
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 257
    .line 258
    .line 259
    move-result-object p1

    .line 260
    invoke-direct {p0, p1}, Lgdm;-><init>(Landroid/content/Context;)V

    .line 261
    .line 262
    .line 263
    goto :goto_1

    .line 264
    :pswitch_13
    new-instance p0, Lgdn;

    .line 265
    .line 266
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 267
    .line 268
    .line 269
    move-result-object p1

    .line 270
    invoke-direct {p0, p1}, Lgdn;-><init>(Landroid/content/Context;)V

    .line 271
    .line 272
    .line 273
    :goto_1
    return-object p0

    .line 274
    nop

    .line 275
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
    iget p0, p0, Lgdo;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x4

    .line 4
    const/4 v1, 0x2

    .line 5
    const/4 v2, 0x3

    .line 6
    const/4 v3, 0x1

    .line 7
    const/4 v4, 0x0

    .line 8
    packed-switch p0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    const-class p0, Lhjo;

    .line 12
    .line 13
    sget-object p1, Lqku;->b:Lqku;

    .line 14
    .line 15
    new-instance v0, Lqkt;

    .line 16
    .line 17
    const/16 v5, 0x5d

    .line 18
    .line 19
    invoke-direct {v0, v5, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 20
    .line 21
    .line 22
    sget-object p0, Lqkq;->a:Lxhg;

    .line 23
    .line 24
    new-instance p0, Lqkn;

    .line 25
    .line 26
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 27
    .line 28
    .line 29
    new-array p1, v2, [Lqpc;

    .line 30
    .line 31
    sget-object v2, Lmvj;->a:Lqpc;

    .line 32
    .line 33
    aput-object v2, p1, v4

    .line 34
    .line 35
    sget-object v2, Lpmd;->b:Lqpc;

    .line 36
    .line 37
    aput-object v2, p1, v3

    .line 38
    .line 39
    sget-object v2, Lrjb;->a:Lqpc;

    .line 40
    .line 41
    aput-object v2, p1, v1

    .line 42
    .line 43
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 44
    .line 45
    .line 46
    sget-object p1, Lhjp;->b:Lomh;

    .line 47
    .line 48
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 49
    .line 50
    .line 51
    const-wide/16 v1, 0x0

    .line 52
    .line 53
    iput-wide v1, p0, Lqkn;->f:J

    .line 54
    .line 55
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 56
    .line 57
    new-instance p0, Lqkv;

    .line 58
    .line 59
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 60
    .line 61
    .line 62
    return-object p0

    .line 63
    :pswitch_0
    const-class p0, Lhie;

    .line 64
    .line 65
    sget-object v0, Lqku;->c:Lqku;

    .line 66
    .line 67
    new-instance v1, Lqkt;

    .line 68
    .line 69
    const/16 v2, 0x5c

    .line 70
    .line 71
    invoke-direct {v1, v2, p0, p0, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 72
    .line 73
    .line 74
    sget-object p0, Lqkq;->a:Lxhg;

    .line 75
    .line 76
    new-instance p0, Lqkn;

    .line 77
    .line 78
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 79
    .line 80
    .line 81
    const v0, 0x7f140976

    .line 82
    .line 83
    .line 84
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    invoke-virtual {p0, p1}, Lqkn;->f(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 92
    .line 93
    new-instance p0, Lqkv;

    .line 94
    .line 95
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 96
    .line 97
    .line 98
    return-object p0

    .line 99
    :pswitch_1
    const-class p0, Lhgw;

    .line 100
    .line 101
    const-class p1, Lhgv;

    .line 102
    .line 103
    sget-object v0, Lqku;->d:Lqku;

    .line 104
    .line 105
    new-instance v1, Lqkt;

    .line 106
    .line 107
    const/16 v2, 0x5b

    .line 108
    .line 109
    invoke-direct {v1, v2, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 110
    .line 111
    .line 112
    sget-object p0, Lqkq;->a:Lxhg;

    .line 113
    .line 114
    new-instance p0, Lqkn;

    .line 115
    .line 116
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 117
    .line 118
    .line 119
    new-array p1, v3, [Lqpc;

    .line 120
    .line 121
    sget-object v0, Lpmd;->b:Lqpc;

    .line 122
    .line 123
    aput-object v0, p1, v4

    .line 124
    .line 125
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 126
    .line 127
    .line 128
    new-instance v2, Lqkp;

    .line 129
    .line 130
    const/4 v6, 0x0

    .line 131
    const/4 v7, 0x0

    .line 132
    const/4 v3, 0x0

    .line 133
    const/4 v4, 0x0

    .line 134
    const-string v5, "handwriting"

    .line 135
    .line 136
    invoke-direct/range {v2 .. v7}, Lqkp;-><init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 137
    .line 138
    .line 139
    invoke-virtual {p0, v2}, Lqkn;->b(Lqkp;)V

    .line 140
    .line 141
    .line 142
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 143
    .line 144
    new-instance p0, Lqkv;

    .line 145
    .line 146
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 147
    .line 148
    .line 149
    return-object p0

    .line 150
    :pswitch_2
    const-class p0, Lhfj;

    .line 151
    .line 152
    const-class p1, Lhgk;

    .line 153
    .line 154
    sget-object v0, Lqku;->a:Lqku;

    .line 155
    .line 156
    new-instance v1, Lqkt;

    .line 157
    .line 158
    const/16 v2, 0xb0

    .line 159
    .line 160
    invoke-direct {v1, v2, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 161
    .line 162
    .line 163
    sget-object p0, Lqkq;->a:Lxhg;

    .line 164
    .line 165
    new-instance p0, Lqkn;

    .line 166
    .line 167
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 168
    .line 169
    .line 170
    sget-object p1, Lovx;->h:Lomh;

    .line 171
    .line 172
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 173
    .line 174
    .line 175
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 176
    .line 177
    new-instance p0, Lqkv;

    .line 178
    .line 179
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 180
    .line 181
    .line 182
    return-object p0

    .line 183
    :pswitch_3
    const-class p0, Lhfi;

    .line 184
    .line 185
    const-class p1, Lhfg;

    .line 186
    .line 187
    sget-object v0, Lqku;->a:Lqku;

    .line 188
    .line 189
    new-instance v1, Lqkt;

    .line 190
    .line 191
    const/16 v2, 0x19

    .line 192
    .line 193
    invoke-direct {v1, v2, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 194
    .line 195
    .line 196
    sget-object p0, Lqkq;->a:Lxhg;

    .line 197
    .line 198
    new-instance p0, Lqkn;

    .line 199
    .line 200
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 201
    .line 202
    .line 203
    sget-object p1, Lovx;->a:Lomh;

    .line 204
    .line 205
    new-instance v0, Lhff;

    .line 206
    .line 207
    invoke-direct {v0, v4}, Lhff;-><init>(I)V

    .line 208
    .line 209
    .line 210
    invoke-virtual {p0, p1, v0}, Lqkn;->c(Lomh;Loms;)V

    .line 211
    .line 212
    .line 213
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 214
    .line 215
    new-instance p0, Lqkv;

    .line 216
    .line 217
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 218
    .line 219
    .line 220
    return-object p0

    .line 221
    :pswitch_4
    const-class p0, Lhem;

    .line 222
    .line 223
    const-class p1, Lhek;

    .line 224
    .line 225
    sget-object v0, Lqku;->b:Lqku;

    .line 226
    .line 227
    new-instance v1, Lqkt;

    .line 228
    .line 229
    const/16 v2, 0x55

    .line 230
    .line 231
    invoke-direct {v1, v2, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 232
    .line 233
    .line 234
    sget-object p0, Lqkq;->a:Lxhg;

    .line 235
    .line 236
    new-instance p0, Lqkn;

    .line 237
    .line 238
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 239
    .line 240
    .line 241
    new-array p1, v3, [Lqpc;

    .line 242
    .line 243
    sget-object v0, Lpmd;->b:Lqpc;

    .line 244
    .line 245
    aput-object v0, p1, v4

    .line 246
    .line 247
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 248
    .line 249
    .line 250
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 251
    .line 252
    new-instance p0, Lqkv;

    .line 253
    .line 254
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 255
    .line 256
    .line 257
    return-object p0

    .line 258
    :pswitch_5
    const-class p0, Lhdf;

    .line 259
    .line 260
    sget-object p1, Lqku;->a:Lqku;

    .line 261
    .line 262
    new-instance v0, Lqkt;

    .line 263
    .line 264
    const/16 v1, 0x180

    .line 265
    .line 266
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 267
    .line 268
    .line 269
    sget-object p0, Lqkq;->a:Lxhg;

    .line 270
    .line 271
    new-instance p0, Lqkn;

    .line 272
    .line 273
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 274
    .line 275
    .line 276
    new-array p1, v3, [Lqpc;

    .line 277
    .line 278
    sget-object v1, Lnfk;->b:Lnfj;

    .line 279
    .line 280
    aput-object v1, p1, v4

    .line 281
    .line 282
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 283
    .line 284
    .line 285
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 286
    .line 287
    new-instance p0, Lqkv;

    .line 288
    .line 289
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 290
    .line 291
    .line 292
    return-object p0

    .line 293
    :pswitch_6
    const-class p0, Lhdd;

    .line 294
    .line 295
    const-class p1, Lhdc;

    .line 296
    .line 297
    sget-object v0, Lqku;->a:Lqku;

    .line 298
    .line 299
    new-instance v1, Lqkt;

    .line 300
    .line 301
    const/16 v2, 0x48

    .line 302
    .line 303
    invoke-direct {v1, v2, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 304
    .line 305
    .line 306
    sget-object p0, Lqkq;->a:Lxhg;

    .line 307
    .line 308
    new-instance p0, Lqkn;

    .line 309
    .line 310
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 311
    .line 312
    .line 313
    new-array p1, v3, [Lqpc;

    .line 314
    .line 315
    sget-object v0, Lpmd;->b:Lqpc;

    .line 316
    .line 317
    aput-object v0, p1, v4

    .line 318
    .line 319
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 320
    .line 321
    .line 322
    sget-object p1, Lojp;->c:Lomh;

    .line 323
    .line 324
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 325
    .line 326
    .line 327
    new-array p1, v3, [Ljava/lang/Class;

    .line 328
    .line 329
    const-class v0, Lsbz;

    .line 330
    .line 331
    aput-object v0, p1, v4

    .line 332
    .line 333
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 334
    .line 335
    .line 336
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 337
    .line 338
    new-instance p0, Lqkv;

    .line 339
    .line 340
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 341
    .line 342
    .line 343
    return-object p0

    .line 344
    :pswitch_7
    const-class p0, Lgyy;

    .line 345
    .line 346
    sget-object p1, Lqku;->c:Lqku;

    .line 347
    .line 348
    new-instance v0, Lqkt;

    .line 349
    .line 350
    const/16 v1, 0x14f

    .line 351
    .line 352
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 353
    .line 354
    .line 355
    new-instance p0, Lqkv;

    .line 356
    .line 357
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 358
    .line 359
    .line 360
    return-object p0

    .line 361
    :pswitch_8
    const-class p0, Lgsy;

    .line 362
    .line 363
    sget-object p1, Lqku;->c:Lqku;

    .line 364
    .line 365
    new-instance v0, Lqkt;

    .line 366
    .line 367
    const/16 v2, 0x45

    .line 368
    .line 369
    invoke-direct {v0, v2, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 370
    .line 371
    .line 372
    sget-object p0, Lqkq;->a:Lxhg;

    .line 373
    .line 374
    new-instance p0, Lqkn;

    .line 375
    .line 376
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 377
    .line 378
    .line 379
    sget-object p1, Lgsx;->a:Lomh;

    .line 380
    .line 381
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 382
    .line 383
    .line 384
    sget-object p1, Lojp;->c:Lomh;

    .line 385
    .line 386
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 387
    .line 388
    .line 389
    new-array p1, v1, [Lqpc;

    .line 390
    .line 391
    sget-object v1, Lpmd;->b:Lqpc;

    .line 392
    .line 393
    aput-object v1, p1, v4

    .line 394
    .line 395
    sget-object v1, Lrjp;->a:Lrjp;

    .line 396
    .line 397
    aput-object v1, p1, v3

    .line 398
    .line 399
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 400
    .line 401
    .line 402
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 403
    .line 404
    new-instance p0, Lqkv;

    .line 405
    .line 406
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 407
    .line 408
    .line 409
    return-object p0

    .line 410
    :pswitch_9
    const-class p0, Lcom/google/android/apps/inputmethod/libs/expression/expressionmoment/IExpressionMomentExtension;

    .line 411
    .line 412
    const-class p1, Lgpu;

    .line 413
    .line 414
    sget-object v5, Lqku;->b:Lqku;

    .line 415
    .line 416
    new-instance v6, Lqkt;

    .line 417
    .line 418
    const/16 v7, 0x46

    .line 419
    .line 420
    invoke-direct {v6, v7, p0, p1, v5}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 421
    .line 422
    .line 423
    sget-object p0, Lqkq;->a:Lxhg;

    .line 424
    .line 425
    new-instance p0, Lqkn;

    .line 426
    .line 427
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 428
    .line 429
    .line 430
    new-array p1, v0, [Lqpc;

    .line 431
    .line 432
    sget-object v0, Lpmd;->b:Lqpc;

    .line 433
    .line 434
    aput-object v0, p1, v4

    .line 435
    .line 436
    sget-object v0, Lrjp;->a:Lrjp;

    .line 437
    .line 438
    aput-object v0, p1, v3

    .line 439
    .line 440
    sget-object v0, Lpiy;->a:Lpiy;

    .line 441
    .line 442
    aput-object v0, p1, v1

    .line 443
    .line 444
    sget-object v0, Lrjb;->a:Lqpc;

    .line 445
    .line 446
    aput-object v0, p1, v2

    .line 447
    .line 448
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 449
    .line 450
    .line 451
    sget-object p1, Lojp;->b:Lomh;

    .line 452
    .line 453
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 454
    .line 455
    .line 456
    move-result-object p1

    .line 457
    check-cast p1, Ljava/lang/Long;

    .line 458
    .line 459
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 460
    .line 461
    .line 462
    move-result-wide v0

    .line 463
    iput-wide v0, p0, Lqkn;->f:J

    .line 464
    .line 465
    new-instance p1, Lgdd;

    .line 466
    .line 467
    invoke-direct {p1, v2}, Lgdd;-><init>(I)V

    .line 468
    .line 469
    .line 470
    iput-object p1, p0, Lqkn;->m:Ljava/util/function/Predicate;

    .line 471
    .line 472
    new-instance v0, Lqkp;

    .line 473
    .line 474
    const/4 v4, 0x0

    .line 475
    const/4 v5, 0x0

    .line 476
    const/4 v1, 0x0

    .line 477
    const/4 v2, 0x0

    .line 478
    const/4 v3, 0x0

    .line 479
    invoke-direct/range {v0 .. v5}, Lqkp;-><init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 480
    .line 481
    .line 482
    invoke-virtual {p0, v0}, Lqkn;->d(Lqkp;)V

    .line 483
    .line 484
    .line 485
    iput-object p0, v6, Lqkt;->f:Lqkn;

    .line 486
    .line 487
    new-instance p0, Lqkv;

    .line 488
    .line 489
    invoke-direct {p0, v6}, Lqkv;-><init>(Lqkt;)V

    .line 490
    .line 491
    .line 492
    return-object p0

    .line 493
    :pswitch_a
    const-class p0, Lgng;

    .line 494
    .line 495
    const-class p1, Lgnv;

    .line 496
    .line 497
    sget-object v5, Lqku;->b:Lqku;

    .line 498
    .line 499
    new-instance v6, Lqkt;

    .line 500
    .line 501
    const/16 v7, 0x3e

    .line 502
    .line 503
    invoke-direct {v6, v7, p0, p1, v5}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 504
    .line 505
    .line 506
    sget-object p0, Lqkq;->a:Lxhg;

    .line 507
    .line 508
    new-instance p0, Lqkn;

    .line 509
    .line 510
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 511
    .line 512
    .line 513
    new-array p1, v0, [Lqpc;

    .line 514
    .line 515
    sget-object v0, Lpmd;->b:Lqpc;

    .line 516
    .line 517
    aput-object v0, p1, v4

    .line 518
    .line 519
    sget-object v0, Lrjp;->a:Lrjp;

    .line 520
    .line 521
    aput-object v0, p1, v3

    .line 522
    .line 523
    sget-object v0, Lpiy;->a:Lpiy;

    .line 524
    .line 525
    aput-object v0, p1, v1

    .line 526
    .line 527
    sget-object v0, Lrjb;->a:Lqpc;

    .line 528
    .line 529
    aput-object v0, p1, v2

    .line 530
    .line 531
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 532
    .line 533
    .line 534
    sget-object p1, Lojp;->b:Lomh;

    .line 535
    .line 536
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 537
    .line 538
    .line 539
    move-result-object p1

    .line 540
    check-cast p1, Ljava/lang/Long;

    .line 541
    .line 542
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 543
    .line 544
    .line 545
    move-result-wide v0

    .line 546
    iput-wide v0, p0, Lqkn;->f:J

    .line 547
    .line 548
    sget-object p1, Lojp;->c:Lomh;

    .line 549
    .line 550
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 551
    .line 552
    .line 553
    new-instance v0, Lqkp;

    .line 554
    .line 555
    const/4 v4, 0x1

    .line 556
    const/4 v5, 0x0

    .line 557
    const/4 v1, 0x0

    .line 558
    const/4 v2, 0x0

    .line 559
    const-string v3, "morse_2"

    .line 560
    .line 561
    invoke-direct/range {v0 .. v5}, Lqkp;-><init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 562
    .line 563
    .line 564
    invoke-virtual {p0, v0}, Lqkn;->d(Lqkp;)V

    .line 565
    .line 566
    .line 567
    iput-object p0, v6, Lqkt;->f:Lqkn;

    .line 568
    .line 569
    new-instance p0, Lqkv;

    .line 570
    .line 571
    invoke-direct {p0, v6}, Lqkv;-><init>(Lqkt;)V

    .line 572
    .line 573
    .line 574
    return-object p0

    .line 575
    :pswitch_b
    const-class p0, Lgmx;

    .line 576
    .line 577
    const-class p1, Lgmy;

    .line 578
    .line 579
    sget-object v0, Lqku;->c:Lqku;

    .line 580
    .line 581
    new-instance v1, Lqkt;

    .line 582
    .line 583
    const/16 v2, 0x3d

    .line 584
    .line 585
    invoke-direct {v1, v2, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 586
    .line 587
    .line 588
    sget-object p0, Lqkq;->a:Lxhg;

    .line 589
    .line 590
    new-instance p0, Lqkn;

    .line 591
    .line 592
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 593
    .line 594
    .line 595
    new-array p1, v3, [Lqpc;

    .line 596
    .line 597
    sget-object v0, Lskh;->a:Lqpc;

    .line 598
    .line 599
    aput-object v0, p1, v4

    .line 600
    .line 601
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 602
    .line 603
    .line 604
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 605
    .line 606
    new-instance p0, Lqkv;

    .line 607
    .line 608
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 609
    .line 610
    .line 611
    return-object p0

    .line 612
    :pswitch_c
    const-class p0, Lgkq;

    .line 613
    .line 614
    sget-object p1, Lqku;->b:Lqku;

    .line 615
    .line 616
    new-instance v0, Lqkt;

    .line 617
    .line 618
    const/16 v1, 0x44

    .line 619
    .line 620
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 621
    .line 622
    .line 623
    sget-object p0, Lqkq;->a:Lxhg;

    .line 624
    .line 625
    new-instance p0, Lqkn;

    .line 626
    .line 627
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 628
    .line 629
    .line 630
    new-array p1, v3, [Lqpc;

    .line 631
    .line 632
    sget-object v1, Lpmd;->b:Lqpc;

    .line 633
    .line 634
    aput-object v1, p1, v4

    .line 635
    .line 636
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 637
    .line 638
    .line 639
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 640
    .line 641
    new-instance p0, Lqkv;

    .line 642
    .line 643
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 644
    .line 645
    .line 646
    return-object p0

    .line 647
    :pswitch_d
    const-class p0, Lgjz;

    .line 648
    .line 649
    sget-object p1, Lqku;->b:Lqku;

    .line 650
    .line 651
    new-instance v0, Lqkt;

    .line 652
    .line 653
    const/16 v5, 0x47

    .line 654
    .line 655
    invoke-direct {v0, v5, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 656
    .line 657
    .line 658
    sget-object p0, Lqkq;->a:Lxhg;

    .line 659
    .line 660
    new-instance p0, Lqkn;

    .line 661
    .line 662
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 663
    .line 664
    .line 665
    sget-object p1, Lojp;->c:Lomh;

    .line 666
    .line 667
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 668
    .line 669
    .line 670
    new-array p1, v2, [Lqpc;

    .line 671
    .line 672
    sget-object v2, Lpmd;->b:Lqpc;

    .line 673
    .line 674
    aput-object v2, p1, v4

    .line 675
    .line 676
    sget-object v2, Lrjp;->a:Lrjp;

    .line 677
    .line 678
    aput-object v2, p1, v3

    .line 679
    .line 680
    sget-object v2, Lpiy;->a:Lpiy;

    .line 681
    .line 682
    aput-object v2, p1, v1

    .line 683
    .line 684
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 685
    .line 686
    .line 687
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 688
    .line 689
    new-instance p0, Lqkv;

    .line 690
    .line 691
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 692
    .line 693
    .line 694
    return-object p0

    .line 695
    :pswitch_e
    const-class p0, Lgjs;

    .line 696
    .line 697
    const-class p1, Lgju;

    .line 698
    .line 699
    sget-object v0, Lqku;->b:Lqku;

    .line 700
    .line 701
    new-instance v1, Lqkt;

    .line 702
    .line 703
    const/16 v2, 0x43

    .line 704
    .line 705
    invoke-direct {v1, v2, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 706
    .line 707
    .line 708
    sget-object p0, Lqkq;->a:Lxhg;

    .line 709
    .line 710
    new-instance p0, Lqkn;

    .line 711
    .line 712
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 713
    .line 714
    .line 715
    new-array p1, v3, [Ljava/lang/Class;

    .line 716
    .line 717
    const-class v0, Lgjz;

    .line 718
    .line 719
    aput-object v0, p1, v4

    .line 720
    .line 721
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 722
    .line 723
    .line 724
    sget-object p1, Lojp;->c:Lomh;

    .line 725
    .line 726
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 727
    .line 728
    .line 729
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 730
    .line 731
    new-instance p0, Lqkv;

    .line 732
    .line 733
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 734
    .line 735
    .line 736
    return-object p0

    .line 737
    :pswitch_f
    const-class p0, Lgir;

    .line 738
    .line 739
    const-class p1, Lgis;

    .line 740
    .line 741
    sget-object v0, Lqku;->a:Lqku;

    .line 742
    .line 743
    new-instance v1, Lqkt;

    .line 744
    .line 745
    const/16 v2, 0x42

    .line 746
    .line 747
    invoke-direct {v1, v2, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 748
    .line 749
    .line 750
    sget-object p0, Lqkq;->a:Lxhg;

    .line 751
    .line 752
    new-instance p0, Lqkn;

    .line 753
    .line 754
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 755
    .line 756
    .line 757
    new-array p1, v3, [Lqpc;

    .line 758
    .line 759
    sget-object v0, Lnfk;->b:Lnfj;

    .line 760
    .line 761
    aput-object v0, p1, v4

    .line 762
    .line 763
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 764
    .line 765
    .line 766
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 767
    .line 768
    new-instance p0, Lqkv;

    .line 769
    .line 770
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 771
    .line 772
    .line 773
    return-object p0

    .line 774
    :pswitch_10
    sget-object p0, Lqkq;->a:Lxhg;

    .line 775
    .line 776
    new-instance p0, Lqkn;

    .line 777
    .line 778
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 779
    .line 780
    .line 781
    new-array v0, v3, [Lqpc;

    .line 782
    .line 783
    sget-object v1, Lnfk;->b:Lnfj;

    .line 784
    .line 785
    aput-object v1, v0, v4

    .line 786
    .line 787
    invoke-virtual {p0, v0}, Lqkn;->h([Lqpc;)V

    .line 788
    .line 789
    .line 790
    sget-object v0, Lrom;->l:Lpjh;

    .line 791
    .line 792
    invoke-virtual {v0, p1}, Lpjh;->bO(Landroid/content/Context;)Lrom;

    .line 793
    .line 794
    .line 795
    move-result-object p1

    .line 796
    iget-object p1, p1, Lrom;->j:Lacth;

    .line 797
    .line 798
    invoke-interface {p1}, Lacth;->a()Ljava/lang/Object;

    .line 799
    .line 800
    .line 801
    move-result-object p1

    .line 802
    check-cast p1, Lomh;

    .line 803
    .line 804
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 805
    .line 806
    .line 807
    const-class p1, Lgfo;

    .line 808
    .line 809
    const-class v0, Lgfh;

    .line 810
    .line 811
    sget-object v1, Lqku;->c:Lqku;

    .line 812
    .line 813
    new-instance v2, Lqkt;

    .line 814
    .line 815
    const/16 v3, 0x2b

    .line 816
    .line 817
    invoke-direct {v2, v3, p1, v0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 818
    .line 819
    .line 820
    iput-object p0, v2, Lqkt;->f:Lqkn;

    .line 821
    .line 822
    new-instance p0, Lqkv;

    .line 823
    .line 824
    invoke-direct {p0, v2}, Lqkv;-><init>(Lqkt;)V

    .line 825
    .line 826
    .line 827
    return-object p0

    .line 828
    :pswitch_11
    const-class p0, Lgdw;

    .line 829
    .line 830
    sget-object p1, Lqku;->b:Lqku;

    .line 831
    .line 832
    new-instance v0, Lqkt;

    .line 833
    .line 834
    const/16 v1, 0x70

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
    new-array p1, v3, [Lqpc;

    .line 847
    .line 848
    sget-object v1, Lpmd;->c:Lqpc;

    .line 849
    .line 850
    aput-object v1, p1, v4

    .line 851
    .line 852
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 853
    .line 854
    .line 855
    new-instance v1, Lqkp;

    .line 856
    .line 857
    const-string p1, "ja"

    .line 858
    .line 859
    const-string v2, "ko"

    .line 860
    .line 861
    const-string v3, "zh"

    .line 862
    .line 863
    filled-new-array {v3, p1, v2}, [Ljava/lang/String;

    .line 864
    .line 865
    .line 866
    move-result-object v3

    .line 867
    const/4 v5, 0x1

    .line 868
    const/4 v6, 0x0

    .line 869
    const/4 v2, 0x0

    .line 870
    const/4 v4, 0x0

    .line 871
    invoke-direct/range {v1 .. v6}, Lqkp;-><init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 872
    .line 873
    .line 874
    invoke-virtual {p0, v1}, Lqkn;->d(Lqkp;)V

    .line 875
    .line 876
    .line 877
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 878
    .line 879
    new-instance p0, Lqkv;

    .line 880
    .line 881
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 882
    .line 883
    .line 884
    goto :goto_0

    .line 885
    :pswitch_12
    const-class p0, Lgdm;

    .line 886
    .line 887
    sget-object p1, Lqku;->a:Lqku;

    .line 888
    .line 889
    new-instance v0, Lqkt;

    .line 890
    .line 891
    const/16 v1, 0x29

    .line 892
    .line 893
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 894
    .line 895
    .line 896
    sget-object p0, Lqkq;->a:Lxhg;

    .line 897
    .line 898
    new-instance p0, Lqkn;

    .line 899
    .line 900
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 901
    .line 902
    .line 903
    sget-object p1, Lgbn;->q:Lomh;

    .line 904
    .line 905
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 906
    .line 907
    .line 908
    new-array p1, v3, [Lqpc;

    .line 909
    .line 910
    sget-object v1, Lnfk;->b:Lnfj;

    .line 911
    .line 912
    aput-object v1, p1, v4

    .line 913
    .line 914
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 915
    .line 916
    .line 917
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 918
    .line 919
    new-instance p0, Lqkv;

    .line 920
    .line 921
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 922
    .line 923
    .line 924
    goto :goto_0

    .line 925
    :pswitch_13
    const-class p0, Lgdn;

    .line 926
    .line 927
    sget-object p1, Lqku;->a:Lqku;

    .line 928
    .line 929
    new-instance v0, Lqkt;

    .line 930
    .line 931
    const/16 v1, 0x2a

    .line 932
    .line 933
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 934
    .line 935
    .line 936
    sget-object p0, Lqkq;->a:Lxhg;

    .line 937
    .line 938
    new-instance p0, Lqkn;

    .line 939
    .line 940
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 941
    .line 942
    .line 943
    sget-object p1, Lgbn;->q:Lomh;

    .line 944
    .line 945
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 946
    .line 947
    .line 948
    new-array p1, v3, [Lqpc;

    .line 949
    .line 950
    sget-object v1, Lnfk;->b:Lnfj;

    .line 951
    .line 952
    aput-object v1, p1, v4

    .line 953
    .line 954
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 955
    .line 956
    .line 957
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 958
    .line 959
    new-instance p0, Lqkv;

    .line 960
    .line 961
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 962
    .line 963
    .line 964
    :goto_0
    return-object p0

    .line 965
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
