.class public final Lijl;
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
    iput p1, p0, Lijl;->$cid:I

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
    .locals 3

    .line 1
    iget p0, p0, Lijl;->$cid:I

    .line 2
    .line 3
    packed-switch p0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    new-instance p0, Ljee;

    .line 7
    .line 8
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-direct {p0, p1}, Ljee;-><init>(Landroid/content/Context;)V

    .line 13
    .line 14
    .line 15
    return-object p0

    .line 16
    :pswitch_0
    new-instance p0, Ljdx;

    .line 17
    .line 18
    invoke-direct {p0}, Ljdx;-><init>()V

    .line 19
    .line 20
    .line 21
    return-object p0

    .line 22
    :pswitch_1
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    const-class p1, Ljbg;

    .line 27
    .line 28
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Ljbg;

    .line 33
    .line 34
    invoke-interface {p0}, Ljbg;->E()Ljbf;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    return-object p0

    .line 39
    :pswitch_2
    new-instance p0, Lizw;

    .line 40
    .line 41
    invoke-direct {p0}, Lizw;-><init>()V

    .line 42
    .line 43
    .line 44
    return-object p0

    .line 45
    :pswitch_3
    new-instance p0, Lizk;

    .line 46
    .line 47
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    invoke-direct {p0, v0, p1}, Lizk;-><init>(Lqhw;Lqzm;)V

    .line 60
    .line 61
    .line 62
    return-object p0

    .line 63
    :pswitch_4
    new-instance p0, Lizh;

    .line 64
    .line 65
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    invoke-direct {p0, p1}, Lizh;-><init>(Landroid/content/Context;)V

    .line 70
    .line 71
    .line 72
    return-object p0

    .line 73
    :pswitch_5
    new-instance p0, Lixf;

    .line 74
    .line 75
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 76
    .line 77
    .line 78
    move-result-object p1

    .line 79
    invoke-direct {p0, p1}, Lixf;-><init>(Landroid/content/Context;)V

    .line 80
    .line 81
    .line 82
    return-object p0

    .line 83
    :pswitch_6
    new-instance p0, Lixa;

    .line 84
    .line 85
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 86
    .line 87
    .line 88
    move-result-object p1

    .line 89
    invoke-direct {p0, p1}, Lixa;-><init>(Landroid/content/Context;)V

    .line 90
    .line 91
    .line 92
    return-object p0

    .line 93
    :pswitch_7
    new-instance p0, Livr;

    .line 94
    .line 95
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    invoke-direct {p0, p1}, Livr;-><init>(Lqhw;)V

    .line 100
    .line 101
    .line 102
    return-object p0

    .line 103
    :pswitch_8
    new-instance p0, Lcom/google/android/apps/inputmethod/libs/ondevicegenai/GenAiDelegate;

    .line 104
    .line 105
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 106
    .line 107
    .line 108
    move-result-object v0

    .line 109
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 110
    .line 111
    .line 112
    move-result-object p1

    .line 113
    invoke-direct {p0, v0, p1}, Lcom/google/android/apps/inputmethod/libs/ondevicegenai/GenAiDelegate;-><init>(Landroid/content/Context;Lqhw;)V

    .line 114
    .line 115
    .line 116
    return-object p0

    .line 117
    :pswitch_9
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    const-class p1, Lisf;

    .line 122
    .line 123
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    check-cast p0, Lisf;

    .line 128
    .line 129
    invoke-interface {p0}, Lisf;->D()Lise;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    return-object p0

    .line 134
    :pswitch_a
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 135
    .line 136
    .line 137
    move-result-object p0

    .line 138
    const-class p1, Lisa;

    .line 139
    .line 140
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 141
    .line 142
    .line 143
    move-result-object p0

    .line 144
    check-cast p0, Lisa;

    .line 145
    .line 146
    invoke-interface {p0}, Lisa;->C()Lirz;

    .line 147
    .line 148
    .line 149
    move-result-object p0

    .line 150
    goto :goto_0

    .line 151
    :pswitch_b
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 152
    .line 153
    .line 154
    move-result-object p0

    .line 155
    const-class p1, Lirt;

    .line 156
    .line 157
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    move-result-object p0

    .line 161
    check-cast p0, Lirt;

    .line 162
    .line 163
    invoke-interface {p0}, Lirt;->B()Lirs;

    .line 164
    .line 165
    .line 166
    move-result-object p0

    .line 167
    goto :goto_0

    .line 168
    :pswitch_c
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 169
    .line 170
    .line 171
    move-result-object p0

    .line 172
    const-class p1, Liqi;

    .line 173
    .line 174
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 175
    .line 176
    .line 177
    move-result-object p0

    .line 178
    check-cast p0, Liqi;

    .line 179
    .line 180
    invoke-interface {p0}, Liqi;->A()Liqh;

    .line 181
    .line 182
    .line 183
    move-result-object p0

    .line 184
    goto :goto_0

    .line 185
    :pswitch_d
    new-instance p0, Linf;

    .line 186
    .line 187
    invoke-direct {p0}, Linf;-><init>()V

    .line 188
    .line 189
    .line 190
    goto :goto_0

    .line 191
    :pswitch_e
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 192
    .line 193
    .line 194
    move-result-object p0

    .line 195
    const-class p1, Limg;

    .line 196
    .line 197
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    check-cast p0, Limg;

    .line 202
    .line 203
    invoke-interface {p0}, Limg;->z()Limf;

    .line 204
    .line 205
    .line 206
    move-result-object p0

    .line 207
    goto :goto_0

    .line 208
    :pswitch_f
    new-instance p0, Likk;

    .line 209
    .line 210
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 211
    .line 212
    .line 213
    move-result-object p1

    .line 214
    invoke-direct {p0, p1}, Likk;-><init>(Landroid/content/Context;)V

    .line 215
    .line 216
    .line 217
    goto :goto_0

    .line 218
    :pswitch_10
    new-instance p0, Likj;

    .line 219
    .line 220
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 221
    .line 222
    .line 223
    goto :goto_0

    .line 224
    :pswitch_11
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 225
    .line 226
    .line 227
    move-result-object p0

    .line 228
    const-class p1, Likc;

    .line 229
    .line 230
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 231
    .line 232
    .line 233
    move-result-object p0

    .line 234
    check-cast p0, Likc;

    .line 235
    .line 236
    invoke-interface {p0}, Likc;->y()Likb;

    .line 237
    .line 238
    .line 239
    move-result-object p0

    .line 240
    goto :goto_0

    .line 241
    :pswitch_12
    new-instance p0, Liji;

    .line 242
    .line 243
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 244
    .line 245
    .line 246
    move-result-object v0

    .line 247
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 248
    .line 249
    .line 250
    move-result-object p1

    .line 251
    new-instance v1, Lgeh;

    .line 252
    .line 253
    const-string v2, ""

    .line 254
    .line 255
    invoke-direct {v1, v0, p1, v2}, Lgeh;-><init>(Landroid/content/Context;Lqhw;Ljava/lang/String;)V

    .line 256
    .line 257
    .line 258
    invoke-static {v0}, Liee;->b(Landroid/content/Context;)Liee;

    .line 259
    .line 260
    .line 261
    move-result-object p1

    .line 262
    invoke-direct {p0, v0, v1, p1}, Liji;-><init>(Landroid/content/Context;Lgeh;Liee;)V

    .line 263
    .line 264
    .line 265
    goto :goto_0

    .line 266
    :pswitch_13
    new-instance p0, Lijm;

    .line 267
    .line 268
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 269
    .line 270
    .line 271
    move-result-object p1

    .line 272
    invoke-direct {p0, p1}, Lijm;-><init>(Landroid/content/Context;)V

    .line 273
    .line 274
    .line 275
    :goto_0
    return-object p0

    .line 276
    nop

    .line 277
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
    .locals 6

    .line 1
    iget p0, p0, Lijl;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x3

    .line 4
    const/4 v1, 0x2

    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    packed-switch p0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    const-class p0, Ljee;

    .line 11
    .line 12
    sget-object p1, Lqku;->b:Lqku;

    .line 13
    .line 14
    new-instance v0, Lqkt;

    .line 15
    .line 16
    const/16 v1, 0xf4

    .line 17
    .line 18
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 19
    .line 20
    .line 21
    sget-object p0, Lqkq;->a:Lxhg;

    .line 22
    .line 23
    new-instance p0, Lqkn;

    .line 24
    .line 25
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 26
    .line 27
    .line 28
    new-array p1, v3, [Ljava/lang/Class;

    .line 29
    .line 30
    const-class v1, Ljdx;

    .line 31
    .line 32
    aput-object v1, p1, v2

    .line 33
    .line 34
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 35
    .line 36
    .line 37
    new-array p1, v3, [Lqpc;

    .line 38
    .line 39
    sget-object v1, Lmvj;->a:Lqpc;

    .line 40
    .line 41
    aput-object v1, p1, v2

    .line 42
    .line 43
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 44
    .line 45
    .line 46
    sget-object p1, Lojp;->c:Lomh;

    .line 47
    .line 48
    invoke-virtual {p0, p1}, Lqkn;->j(Lomh;)V

    .line 49
    .line 50
    .line 51
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 52
    .line 53
    new-instance p0, Lqkv;

    .line 54
    .line 55
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 56
    .line 57
    .line 58
    return-object p0

    .line 59
    :pswitch_0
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
    new-array p1, v3, [Lqpc;

    .line 67
    .line 68
    sget-object v0, Lmvj;->a:Lqpc;

    .line 69
    .line 70
    aput-object v0, p1, v2

    .line 71
    .line 72
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 73
    .line 74
    .line 75
    sget-object p1, Lojp;->c:Lomh;

    .line 76
    .line 77
    invoke-virtual {p0, p1}, Lqkn;->j(Lomh;)V

    .line 78
    .line 79
    .line 80
    const-class p1, Ljdx;

    .line 81
    .line 82
    sget-object v0, Lqku;->b:Lqku;

    .line 83
    .line 84
    new-instance v1, Lqkt;

    .line 85
    .line 86
    const/16 v2, 0x38

    .line 87
    .line 88
    invoke-direct {v1, v2, p1, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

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
    sget-object p0, Lqkq;->a:Lxhg;

    .line 100
    .line 101
    new-instance p0, Lqkn;

    .line 102
    .line 103
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 104
    .line 105
    .line 106
    const/4 p1, 0x4

    .line 107
    new-array p1, p1, [Lqpc;

    .line 108
    .line 109
    sget-object v4, Lpmd;->b:Lqpc;

    .line 110
    .line 111
    aput-object v4, p1, v2

    .line 112
    .line 113
    sget-object v2, Lskh;->b:Lqpc;

    .line 114
    .line 115
    aput-object v2, p1, v3

    .line 116
    .line 117
    sget-object v2, Lrjp;->a:Lrjp;

    .line 118
    .line 119
    aput-object v2, p1, v1

    .line 120
    .line 121
    sget-object v2, Lpiy;->a:Lpiy;

    .line 122
    .line 123
    aput-object v2, p1, v0

    .line 124
    .line 125
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 126
    .line 127
    .line 128
    sget-object p1, Ljbh;->a:Lomh;

    .line 129
    .line 130
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 131
    .line 132
    .line 133
    sget-object p1, Ljbh;->c:Lona;

    .line 134
    .line 135
    new-instance v0, Lhff;

    .line 136
    .line 137
    invoke-direct {v0, v1}, Lhff;-><init>(I)V

    .line 138
    .line 139
    .line 140
    invoke-virtual {p0, p1, v0}, Lqkn;->c(Lomh;Loms;)V

    .line 141
    .line 142
    .line 143
    sget-object p1, Lojp;->c:Lomh;

    .line 144
    .line 145
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 146
    .line 147
    .line 148
    sget-object p1, Lojp;->b:Lomh;

    .line 149
    .line 150
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 151
    .line 152
    .line 153
    move-result-object p1

    .line 154
    check-cast p1, Ljava/lang/Long;

    .line 155
    .line 156
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 157
    .line 158
    .line 159
    move-result-wide v0

    .line 160
    iput-wide v0, p0, Lqkn;->f:J

    .line 161
    .line 162
    new-instance v0, Lqkp;

    .line 163
    .line 164
    sget-object v1, Ljbh;->b:Lomh;

    .line 165
    .line 166
    const/4 v4, 0x0

    .line 167
    const/4 v5, 0x0

    .line 168
    const/4 v2, 0x0

    .line 169
    const/4 v3, 0x0

    .line 170
    invoke-direct/range {v0 .. v5}, Lqkp;-><init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 171
    .line 172
    .line 173
    invoke-virtual {p0, v0}, Lqkn;->d(Lqkp;)V

    .line 174
    .line 175
    .line 176
    const-class p1, Ljbb;

    .line 177
    .line 178
    const-class v0, Ljbf;

    .line 179
    .line 180
    sget-object v1, Lqku;->c:Lqku;

    .line 181
    .line 182
    new-instance v2, Lqkt;

    .line 183
    .line 184
    const/16 v3, 0x167

    .line 185
    .line 186
    invoke-direct {v2, v3, p1, v0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 187
    .line 188
    .line 189
    iput-object p0, v2, Lqkt;->f:Lqkn;

    .line 190
    .line 191
    new-instance p0, Lqkv;

    .line 192
    .line 193
    invoke-direct {p0, v2}, Lqkv;-><init>(Lqkt;)V

    .line 194
    .line 195
    .line 196
    return-object p0

    .line 197
    :pswitch_2
    sget-object p0, Lqkq;->a:Lxhg;

    .line 198
    .line 199
    new-instance p0, Lqkn;

    .line 200
    .line 201
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 202
    .line 203
    .line 204
    new-array p1, v0, [Lqpc;

    .line 205
    .line 206
    sget-object v0, Lpmd;->b:Lqpc;

    .line 207
    .line 208
    aput-object v0, p1, v2

    .line 209
    .line 210
    sget-object v0, Lpiy;->a:Lpiy;

    .line 211
    .line 212
    aput-object v0, p1, v3

    .line 213
    .line 214
    sget-object v0, Lrjb;->a:Lqpc;

    .line 215
    .line 216
    aput-object v0, p1, v1

    .line 217
    .line 218
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 219
    .line 220
    .line 221
    sget-object p1, Lojp;->b:Lomh;

    .line 222
    .line 223
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 224
    .line 225
    .line 226
    move-result-object p1

    .line 227
    check-cast p1, Ljava/lang/Long;

    .line 228
    .line 229
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 230
    .line 231
    .line 232
    move-result-wide v0

    .line 233
    iput-wide v0, p0, Lqkn;->f:J

    .line 234
    .line 235
    sget-object p1, Lojp;->c:Lomh;

    .line 236
    .line 237
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 238
    .line 239
    .line 240
    const-class p1, Lizw;

    .line 241
    .line 242
    sget-object v0, Lqku;->c:Lqku;

    .line 243
    .line 244
    new-instance v1, Lqkt;

    .line 245
    .line 246
    const/16 v2, 0x1c

    .line 247
    .line 248
    invoke-direct {v1, v2, p1, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 249
    .line 250
    .line 251
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 252
    .line 253
    new-instance p0, Lqkv;

    .line 254
    .line 255
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 256
    .line 257
    .line 258
    return-object p0

    .line 259
    :pswitch_3
    const-class p0, Lcom/google/android/apps/inputmethod/libs/expression/extension/IEmojiOrGifExtension;

    .line 260
    .line 261
    const-class p1, Lizk;

    .line 262
    .line 263
    sget-object v0, Lqku;->a:Lqku;

    .line 264
    .line 265
    new-instance v1, Lqkt;

    .line 266
    .line 267
    const/16 v4, 0x8

    .line 268
    .line 269
    invoke-direct {v1, v4, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 270
    .line 271
    .line 272
    sget-object p0, Lqkq;->a:Lxhg;

    .line 273
    .line 274
    new-instance p0, Lqkn;

    .line 275
    .line 276
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 277
    .line 278
    .line 279
    new-array p1, v3, [Lqpc;

    .line 280
    .line 281
    sget-object v0, Lpmd;->b:Lqpc;

    .line 282
    .line 283
    aput-object v0, p1, v2

    .line 284
    .line 285
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 286
    .line 287
    .line 288
    sget-object p1, Lojp;->c:Lomh;

    .line 289
    .line 290
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 291
    .line 292
    .line 293
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 294
    .line 295
    new-instance p0, Lqkv;

    .line 296
    .line 297
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 298
    .line 299
    .line 300
    return-object p0

    .line 301
    :pswitch_4
    const-class p0, Lizh;

    .line 302
    .line 303
    sget-object p1, Lqku;->d:Lqku;

    .line 304
    .line 305
    new-instance v1, Lqkt;

    .line 306
    .line 307
    const/16 v2, 0x151

    .line 308
    .line 309
    invoke-direct {v1, v2, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 310
    .line 311
    .line 312
    sget-object p0, Lqkq;->a:Lxhg;

    .line 313
    .line 314
    new-instance p0, Lqkn;

    .line 315
    .line 316
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 317
    .line 318
    .line 319
    new-instance p1, Lfuv;

    .line 320
    .line 321
    invoke-direct {p1, v0}, Lfuv;-><init>(I)V

    .line 322
    .line 323
    .line 324
    const-string v0, "new_rlz_ping_sent"

    .line 325
    .line 326
    invoke-virtual {p0, v0, p1}, Lqkn;->e(Ljava/lang/String;Ljava/util/function/BiPredicate;)V

    .line 327
    .line 328
    .line 329
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 330
    .line 331
    new-instance p0, Lqkv;

    .line 332
    .line 333
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 334
    .line 335
    .line 336
    return-object p0

    .line 337
    :pswitch_5
    const-class p0, Lixf;

    .line 338
    .line 339
    sget-object p1, Lqku;->c:Lqku;

    .line 340
    .line 341
    new-instance v0, Lqkt;

    .line 342
    .line 343
    const/16 v1, 0x185

    .line 344
    .line 345
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 346
    .line 347
    .line 348
    sget-object p0, Lqkq;->a:Lxhg;

    .line 349
    .line 350
    new-instance p0, Lqkn;

    .line 351
    .line 352
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 353
    .line 354
    .line 355
    sget-object p1, Lkbm;->i:Lomh;

    .line 356
    .line 357
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 358
    .line 359
    .line 360
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 361
    .line 362
    new-instance p0, Lqkv;

    .line 363
    .line 364
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 365
    .line 366
    .line 367
    return-object p0

    .line 368
    :pswitch_6
    const-class p0, Lixa;

    .line 369
    .line 370
    sget-object p1, Lqku;->c:Lqku;

    .line 371
    .line 372
    new-instance v0, Lqkt;

    .line 373
    .line 374
    const/16 v1, 0x184

    .line 375
    .line 376
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 377
    .line 378
    .line 379
    sget-object p0, Lqkq;->a:Lxhg;

    .line 380
    .line 381
    new-instance p0, Lqkn;

    .line 382
    .line 383
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 384
    .line 385
    .line 386
    sget-object p1, Lkbm;->h:Lomh;

    .line 387
    .line 388
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 389
    .line 390
    .line 391
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 392
    .line 393
    new-instance p0, Lqkv;

    .line 394
    .line 395
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 396
    .line 397
    .line 398
    return-object p0

    .line 399
    :pswitch_7
    const-class p0, Livr;

    .line 400
    .line 401
    sget-object p1, Lqku;->b:Lqku;

    .line 402
    .line 403
    new-instance v0, Lqkt;

    .line 404
    .line 405
    const/16 v4, 0x9d

    .line 406
    .line 407
    invoke-direct {v0, v4, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 408
    .line 409
    .line 410
    sget-object p0, Lqkq;->a:Lxhg;

    .line 411
    .line 412
    new-instance p0, Lqkn;

    .line 413
    .line 414
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 415
    .line 416
    .line 417
    new-array p1, v1, [Lqpc;

    .line 418
    .line 419
    sget-object v1, Lcom/google/android/libraries/inputmethod/nativelib/NativeLibHelper;->a:Lqpc;

    .line 420
    .line 421
    aput-object v1, p1, v2

    .line 422
    .line 423
    sget-object v1, Lpmd;->c:Lqpc;

    .line 424
    .line 425
    aput-object v1, p1, v3

    .line 426
    .line 427
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 428
    .line 429
    .line 430
    sget-object p1, Livs;->a:Lomh;

    .line 431
    .line 432
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 433
    .line 434
    .line 435
    sget-object p1, Lhwk;->t:Lomh;

    .line 436
    .line 437
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 438
    .line 439
    .line 440
    sget-object p1, Lhmx;->a:Lomh;

    .line 441
    .line 442
    invoke-virtual {p0, p1}, Lqkn;->l(Lomh;)V

    .line 443
    .line 444
    .line 445
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 446
    .line 447
    new-instance p0, Lqkv;

    .line 448
    .line 449
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 450
    .line 451
    .line 452
    return-object p0

    .line 453
    :pswitch_8
    const-class p0, Livi;

    .line 454
    .line 455
    const-class p1, Lcom/google/android/apps/inputmethod/libs/ondevicegenai/GenAiDelegate;

    .line 456
    .line 457
    sget-object v0, Lqku;->b:Lqku;

    .line 458
    .line 459
    new-instance v1, Lqkt;

    .line 460
    .line 461
    const/16 v4, 0x54

    .line 462
    .line 463
    invoke-direct {v1, v4, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 464
    .line 465
    .line 466
    sget-object p0, Lqkq;->a:Lxhg;

    .line 467
    .line 468
    new-instance p0, Lqkn;

    .line 469
    .line 470
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 471
    .line 472
    .line 473
    new-array p1, v3, [Lqpc;

    .line 474
    .line 475
    sget-object v0, Lcom/google/android/libraries/inputmethod/nativelib/NativeLibHelper;->a:Lqpc;

    .line 476
    .line 477
    aput-object v0, p1, v2

    .line 478
    .line 479
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 480
    .line 481
    .line 482
    new-instance p1, Lidn;

    .line 483
    .line 484
    const/16 v0, 0xe

    .line 485
    .line 486
    invoke-direct {p1, v0}, Lidn;-><init>(I)V

    .line 487
    .line 488
    .line 489
    iput-object p1, p0, Lqkn;->n:Ljava/util/function/Predicate;

    .line 490
    .line 491
    sget-object p1, Live;->a:Lomh;

    .line 492
    .line 493
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 494
    .line 495
    .line 496
    sget-object p1, Livs;->a:Lomh;

    .line 497
    .line 498
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 499
    .line 500
    .line 501
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 502
    .line 503
    new-instance p0, Lqkv;

    .line 504
    .line 505
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 506
    .line 507
    .line 508
    return-object p0

    .line 509
    :pswitch_9
    const-class p0, Lise;

    .line 510
    .line 511
    sget-object v0, Lqku;->c:Lqku;

    .line 512
    .line 513
    new-instance v1, Lqkt;

    .line 514
    .line 515
    const/16 v2, 0xc1

    .line 516
    .line 517
    invoke-direct {v1, v2, p0, p0, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 518
    .line 519
    .line 520
    invoke-static {p1}, Lkii;->j(Landroid/content/Context;)Lqkn;

    .line 521
    .line 522
    .line 523
    move-result-object p0

    .line 524
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 525
    .line 526
    sget-object p0, Lqkq;->a:Lxhg;

    .line 527
    .line 528
    new-instance p0, Lqkn;

    .line 529
    .line 530
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 531
    .line 532
    .line 533
    sget-object p1, Lovx;->a:Lomh;

    .line 534
    .line 535
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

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
    :pswitch_a
    const-class p0, Lirz;

    .line 547
    .line 548
    sget-object v0, Lqku;->c:Lqku;

    .line 549
    .line 550
    new-instance v1, Lqkt;

    .line 551
    .line 552
    const/16 v2, 0xb4

    .line 553
    .line 554
    invoke-direct {v1, v2, p0, p0, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 555
    .line 556
    .line 557
    invoke-static {p1}, Lkii;->j(Landroid/content/Context;)Lqkn;

    .line 558
    .line 559
    .line 560
    move-result-object p0

    .line 561
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 562
    .line 563
    sget-object p0, Lqkq;->a:Lxhg;

    .line 564
    .line 565
    new-instance p0, Lqkn;

    .line 566
    .line 567
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 568
    .line 569
    .line 570
    sget-object p1, Lovx;->b:Lomh;

    .line 571
    .line 572
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 573
    .line 574
    .line 575
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 576
    .line 577
    new-instance p0, Lqkv;

    .line 578
    .line 579
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 580
    .line 581
    .line 582
    return-object p0

    .line 583
    :pswitch_b
    const-class p0, Lirs;

    .line 584
    .line 585
    sget-object v0, Lqku;->c:Lqku;

    .line 586
    .line 587
    new-instance v1, Lqkt;

    .line 588
    .line 589
    const/16 v2, 0x96

    .line 590
    .line 591
    invoke-direct {v1, v2, p0, p0, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 592
    .line 593
    .line 594
    invoke-static {p1}, Lkii;->j(Landroid/content/Context;)Lqkn;

    .line 595
    .line 596
    .line 597
    move-result-object p0

    .line 598
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 599
    .line 600
    new-instance p0, Lqkv;

    .line 601
    .line 602
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 603
    .line 604
    .line 605
    return-object p0

    .line 606
    :pswitch_c
    const-class p0, Liph;

    .line 607
    .line 608
    const-class v0, Liqh;

    .line 609
    .line 610
    sget-object v1, Lqku;->b:Lqku;

    .line 611
    .line 612
    new-instance v2, Lqkt;

    .line 613
    .line 614
    const/16 v3, 0x95

    .line 615
    .line 616
    invoke-direct {v2, v3, p0, v0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 617
    .line 618
    .line 619
    invoke-static {p1}, Lkii;->j(Landroid/content/Context;)Lqkn;

    .line 620
    .line 621
    .line 622
    move-result-object p0

    .line 623
    iput-object p0, v2, Lqkt;->f:Lqkn;

    .line 624
    .line 625
    new-instance p0, Lqkv;

    .line 626
    .line 627
    invoke-direct {p0, v2}, Lqkv;-><init>(Lqkt;)V

    .line 628
    .line 629
    .line 630
    return-object p0

    .line 631
    :pswitch_d
    const-class p0, Lind;

    .line 632
    .line 633
    const-class p1, Linf;

    .line 634
    .line 635
    sget-object v0, Lqku;->c:Lqku;

    .line 636
    .line 637
    new-instance v1, Lqkt;

    .line 638
    .line 639
    const/16 v2, 0x177

    .line 640
    .line 641
    invoke-direct {v1, v2, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 642
    .line 643
    .line 644
    new-instance p0, Lqkv;

    .line 645
    .line 646
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 647
    .line 648
    .line 649
    return-object p0

    .line 650
    :pswitch_e
    const-class p0, Lily;

    .line 651
    .line 652
    const-class v0, Limf;

    .line 653
    .line 654
    sget-object v1, Lqku;->c:Lqku;

    .line 655
    .line 656
    new-instance v2, Lqkt;

    .line 657
    .line 658
    const/16 v3, 0x90

    .line 659
    .line 660
    invoke-direct {v2, v3, p0, v0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 661
    .line 662
    .line 663
    sget-object p0, Lqkq;->a:Lxhg;

    .line 664
    .line 665
    new-instance p0, Lqkn;

    .line 666
    .line 667
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 668
    .line 669
    .line 670
    const v0, 0x7f140976

    .line 671
    .line 672
    .line 673
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 674
    .line 675
    .line 676
    move-result-object p1

    .line 677
    invoke-virtual {p0, p1}, Lqkn;->f(Ljava/lang/String;)V

    .line 678
    .line 679
    .line 680
    iput-object p0, v2, Lqkt;->f:Lqkn;

    .line 681
    .line 682
    new-instance p0, Lqkv;

    .line 683
    .line 684
    invoke-direct {p0, v2}, Lqkv;-><init>(Lqkt;)V

    .line 685
    .line 686
    .line 687
    return-object p0

    .line 688
    :pswitch_f
    const-class p0, Likk;

    .line 689
    .line 690
    sget-object p1, Lqku;->a:Lqku;

    .line 691
    .line 692
    new-instance v0, Lqkt;

    .line 693
    .line 694
    const/16 v1, 0x8f

    .line 695
    .line 696
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 697
    .line 698
    .line 699
    sget-object p0, Lqkq;->a:Lxhg;

    .line 700
    .line 701
    new-instance p0, Lqkn;

    .line 702
    .line 703
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 704
    .line 705
    .line 706
    new-array p1, v3, [Lqpc;

    .line 707
    .line 708
    sget-object v1, Lnfk;->b:Lnfj;

    .line 709
    .line 710
    aput-object v1, p1, v2

    .line 711
    .line 712
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 713
    .line 714
    .line 715
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 716
    .line 717
    new-instance p0, Lqkv;

    .line 718
    .line 719
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 720
    .line 721
    .line 722
    goto :goto_0

    .line 723
    :pswitch_10
    const-class p0, Liki;

    .line 724
    .line 725
    const-class p1, Likj;

    .line 726
    .line 727
    sget-object v0, Lqku;->d:Lqku;

    .line 728
    .line 729
    new-instance v1, Lqkt;

    .line 730
    .line 731
    const/16 v4, 0x6a

    .line 732
    .line 733
    invoke-direct {v1, v4, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 734
    .line 735
    .line 736
    sget-object p0, Lqkq;->a:Lxhg;

    .line 737
    .line 738
    new-instance p0, Lqkn;

    .line 739
    .line 740
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 741
    .line 742
    .line 743
    new-array p1, v3, [Lqpc;

    .line 744
    .line 745
    sget-object v0, Lpmd;->b:Lqpc;

    .line 746
    .line 747
    aput-object v0, p1, v2

    .line 748
    .line 749
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 750
    .line 751
    .line 752
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 753
    .line 754
    new-instance p0, Lqkv;

    .line 755
    .line 756
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 757
    .line 758
    .line 759
    goto :goto_0

    .line 760
    :pswitch_11
    const-class p0, Likb;

    .line 761
    .line 762
    sget-object p1, Lqku;->c:Lqku;

    .line 763
    .line 764
    new-instance v0, Lqkt;

    .line 765
    .line 766
    const/16 v1, 0x8b

    .line 767
    .line 768
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 769
    .line 770
    .line 771
    sget-object p0, Lqkq;->a:Lxhg;

    .line 772
    .line 773
    new-instance p0, Lqkn;

    .line 774
    .line 775
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 776
    .line 777
    .line 778
    new-array p1, v3, [Lqpc;

    .line 779
    .line 780
    sget-object v1, Lnfk;->b:Lnfj;

    .line 781
    .line 782
    aput-object v1, p1, v2

    .line 783
    .line 784
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 785
    .line 786
    .line 787
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 788
    .line 789
    new-instance p0, Lqkv;

    .line 790
    .line 791
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 792
    .line 793
    .line 794
    goto :goto_0

    .line 795
    :pswitch_12
    const-class p0, Lijh;

    .line 796
    .line 797
    const-class p1, Liji;

    .line 798
    .line 799
    sget-object v0, Lqku;->a:Lqku;

    .line 800
    .line 801
    new-instance v1, Lqkt;

    .line 802
    .line 803
    const/16 v2, 0x135

    .line 804
    .line 805
    invoke-direct {v1, v2, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 806
    .line 807
    .line 808
    new-instance p0, Lqkv;

    .line 809
    .line 810
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 811
    .line 812
    .line 813
    goto :goto_0

    .line 814
    :pswitch_13
    const-class p0, Lijm;

    .line 815
    .line 816
    sget-object p1, Lqku;->b:Lqku;

    .line 817
    .line 818
    new-instance v0, Lqkt;

    .line 819
    .line 820
    const/16 v1, 0x160

    .line 821
    .line 822
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 823
    .line 824
    .line 825
    sget-object p0, Lqkq;->a:Lxhg;

    .line 826
    .line 827
    new-instance p0, Lqkn;

    .line 828
    .line 829
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 830
    .line 831
    .line 832
    sget-object p1, Lkbm;->g:Lomh;

    .line 833
    .line 834
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 835
    .line 836
    .line 837
    sget-object p1, Lrhi;->c:Lomh;

    .line 838
    .line 839
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 840
    .line 841
    .line 842
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 843
    .line 844
    new-instance p0, Lqkv;

    .line 845
    .line 846
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 847
    .line 848
    .line 849
    :goto_0
    return-object p0

    .line 850
    nop

    .line 851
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
