.class public final Lnll;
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
    iput p1, p0, Lnll;->$cid:I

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
    .locals 1

    .line 1
    iget p0, p0, Lnll;->$cid:I

    .line 2
    .line 3
    packed-switch p0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    new-instance p0, Loye;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-object p0

    .line 12
    :pswitch_0
    new-instance p0, Lowr;

    .line 13
    .line 14
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 15
    .line 16
    .line 17
    return-object p0

    .line 18
    :pswitch_1
    new-instance p0, Looe;

    .line 19
    .line 20
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    check-cast p1, Landroid/app/Application;

    .line 25
    .line 26
    invoke-direct {p0, p1}, Looe;-><init>(Landroid/app/Application;)V

    .line 27
    .line 28
    .line 29
    return-object p0

    .line 30
    :pswitch_2
    new-instance p0, Lonx;

    .line 31
    .line 32
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 33
    .line 34
    .line 35
    return-object p0

    .line 36
    :pswitch_3
    new-instance p0, Lone;

    .line 37
    .line 38
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    invoke-direct {p0, v0, p1}, Lone;-><init>(Landroid/content/Context;Lqhw;)V

    .line 47
    .line 48
    .line 49
    return-object p0

    .line 50
    :pswitch_4
    new-instance p0, Lonb;

    .line 51
    .line 52
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 53
    .line 54
    .line 55
    return-object p0

    .line 56
    :pswitch_5
    new-instance p0, Loma;

    .line 57
    .line 58
    invoke-direct {p0}, Loma;-><init>()V

    .line 59
    .line 60
    .line 61
    return-object p0

    .line 62
    :pswitch_6
    new-instance p0, Lols;

    .line 63
    .line 64
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 69
    .line 70
    .line 71
    move-result-object p1

    .line 72
    invoke-static {p1}, Lwhw;->a(Landroid/content/Context;)Lwid;

    .line 73
    .line 74
    .line 75
    move-result-object p1

    .line 76
    invoke-direct {p0, v0, p1}, Lols;-><init>(Landroid/content/Context;Lwid;)V

    .line 77
    .line 78
    .line 79
    return-object p0

    .line 80
    :pswitch_7
    new-instance p0, Lodb;

    .line 81
    .line 82
    invoke-direct {p0, p1}, Lodb;-><init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)V

    .line 83
    .line 84
    .line 85
    goto :goto_0

    .line 86
    :pswitch_8
    new-instance p0, Locj;

    .line 87
    .line 88
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 89
    .line 90
    .line 91
    move-result-object p1

    .line 92
    invoke-direct {p0, p1}, Locj;-><init>(Lqhw;)V

    .line 93
    .line 94
    .line 95
    goto :goto_0

    .line 96
    :pswitch_9
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    const-class p1, Loci;

    .line 101
    .line 102
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    check-cast p0, Loci;

    .line 107
    .line 108
    invoke-interface {p0}, Loci;->Z()Loch;

    .line 109
    .line 110
    .line 111
    move-result-object p0

    .line 112
    goto :goto_0

    .line 113
    :pswitch_a
    new-instance p0, Lobf;

    .line 114
    .line 115
    new-instance p1, Lpjr;

    .line 116
    .line 117
    invoke-direct {p1}, Lpjq;-><init>()V

    .line 118
    .line 119
    .line 120
    invoke-direct {p0, p1}, Lobf;-><init>(Lpjq;)V

    .line 121
    .line 122
    .line 123
    goto :goto_0

    .line 124
    :pswitch_b
    new-instance p0, Loaz;

    .line 125
    .line 126
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 127
    .line 128
    .line 129
    move-result-object p1

    .line 130
    invoke-direct {p0, p1}, Loaz;-><init>(Lqhw;)V

    .line 131
    .line 132
    .line 133
    goto :goto_0

    .line 134
    :pswitch_c
    new-instance p0, Loat;

    .line 135
    .line 136
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 137
    .line 138
    .line 139
    move-result-object p1

    .line 140
    invoke-direct {p0, p1}, Loat;-><init>(Landroid/content/Context;)V

    .line 141
    .line 142
    .line 143
    goto :goto_0

    .line 144
    :pswitch_d
    new-instance p0, Loas;

    .line 145
    .line 146
    invoke-direct {p0, p1}, Loas;-><init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)V

    .line 147
    .line 148
    .line 149
    goto :goto_0

    .line 150
    :pswitch_e
    new-instance p0, Lnzz;

    .line 151
    .line 152
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 153
    .line 154
    .line 155
    goto :goto_0

    .line 156
    :pswitch_f
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 157
    .line 158
    .line 159
    move-result-object p0

    .line 160
    const-class p1, Lnzl;

    .line 161
    .line 162
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 163
    .line 164
    .line 165
    move-result-object p0

    .line 166
    check-cast p0, Lnzl;

    .line 167
    .line 168
    invoke-interface {p0}, Lnzl;->Y()Lnzk;

    .line 169
    .line 170
    .line 171
    move-result-object p0

    .line 172
    goto :goto_0

    .line 173
    :pswitch_10
    new-instance p0, Lnzj;

    .line 174
    .line 175
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 176
    .line 177
    .line 178
    move-result-object p1

    .line 179
    invoke-direct {p0, p1}, Lnzj;-><init>(Landroid/content/Context;)V

    .line 180
    .line 181
    .line 182
    goto :goto_0

    .line 183
    :pswitch_11
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 184
    .line 185
    .line 186
    move-result-object p0

    .line 187
    const-class p1, Lnnw;

    .line 188
    .line 189
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 190
    .line 191
    .line 192
    move-result-object p0

    .line 193
    check-cast p0, Lnnw;

    .line 194
    .line 195
    invoke-interface {p0}, Lnnw;->W()Lnnv;

    .line 196
    .line 197
    .line 198
    move-result-object p0

    .line 199
    goto :goto_0

    .line 200
    :pswitch_12
    new-instance p0, Lnjm;

    .line 201
    .line 202
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 203
    .line 204
    .line 205
    goto :goto_0

    .line 206
    :pswitch_13
    new-instance p0, Lnlm;

    .line 207
    .line 208
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 209
    .line 210
    .line 211
    :goto_0
    return-object p0

    .line 212
    nop

    .line 213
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
    iget p0, p0, Lnll;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x2

    .line 4
    const/4 v1, 0x0

    .line 5
    const/4 v2, 0x1

    .line 6
    packed-switch p0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    const-class p0, Lcom/google/android/libraries/inputmethod/hint/banner/IBannerExtension;

    .line 10
    .line 11
    const-class p1, Loye;

    .line 12
    .line 13
    sget-object v0, Lqku;->a:Lqku;

    .line 14
    .line 15
    new-instance v3, Lqkt;

    .line 16
    .line 17
    const/16 v4, 0xd

    .line 18
    .line 19
    invoke-direct {v3, v4, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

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
    sget-object v0, Lpmd;->b:Lqpc;

    .line 32
    .line 33
    aput-object v0, p1, v1

    .line 34
    .line 35
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 36
    .line 37
    .line 38
    iput-object p0, v3, Lqkt;->f:Lqkn;

    .line 39
    .line 40
    new-instance p0, Lqkv;

    .line 41
    .line 42
    invoke-direct {p0, v3}, Lqkv;-><init>(Lqkt;)V

    .line 43
    .line 44
    .line 45
    return-object p0

    .line 46
    :pswitch_0
    const-class p0, Lowr;

    .line 47
    .line 48
    sget-object p1, Lqku;->b:Lqku;

    .line 49
    .line 50
    new-instance v0, Lqkt;

    .line 51
    .line 52
    const/16 v3, 0x59

    .line 53
    .line 54
    invoke-direct {v0, v3, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 55
    .line 56
    .line 57
    sget-object p0, Lqkq;->a:Lxhg;

    .line 58
    .line 59
    new-instance p0, Lqkn;

    .line 60
    .line 61
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 62
    .line 63
    .line 64
    new-array p1, v2, [Lqpc;

    .line 65
    .line 66
    sget-object v2, Lpmd;->c:Lqpc;

    .line 67
    .line 68
    aput-object v2, p1, v1

    .line 69
    .line 70
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 71
    .line 72
    .line 73
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 74
    .line 75
    new-instance p0, Lqkv;

    .line 76
    .line 77
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 78
    .line 79
    .line 80
    return-object p0

    .line 81
    :pswitch_1
    const-class p0, Looe;

    .line 82
    .line 83
    sget-object p1, Lqku;->b:Lqku;

    .line 84
    .line 85
    new-instance v0, Lqkt;

    .line 86
    .line 87
    const/4 v1, 0x6

    .line 88
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 89
    .line 90
    .line 91
    new-instance p0, Lqkv;

    .line 92
    .line 93
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 94
    .line 95
    .line 96
    return-object p0

    .line 97
    :pswitch_2
    const-class p0, Lonx;

    .line 98
    .line 99
    sget-object p1, Lqku;->a:Lqku;

    .line 100
    .line 101
    new-instance v0, Lqkt;

    .line 102
    .line 103
    const/16 v3, 0xf2

    .line 104
    .line 105
    invoke-direct {v0, v3, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 106
    .line 107
    .line 108
    sget-object p0, Lqkq;->a:Lxhg;

    .line 109
    .line 110
    new-instance p0, Lqkn;

    .line 111
    .line 112
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 113
    .line 114
    .line 115
    new-array p1, v2, [Lqpc;

    .line 116
    .line 117
    sget-object v2, Lnfk;->b:Lnfj;

    .line 118
    .line 119
    aput-object v2, p1, v1

    .line 120
    .line 121
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 122
    .line 123
    .line 124
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 125
    .line 126
    new-instance p0, Lqkv;

    .line 127
    .line 128
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 129
    .line 130
    .line 131
    return-object p0

    .line 132
    :pswitch_3
    const-class p0, Lond;

    .line 133
    .line 134
    const-class p1, Lone;

    .line 135
    .line 136
    sget-object v0, Lqku;->b:Lqku;

    .line 137
    .line 138
    new-instance v3, Lqkt;

    .line 139
    .line 140
    const/16 v4, 0x129

    .line 141
    .line 142
    invoke-direct {v3, v4, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 143
    .line 144
    .line 145
    sget-object p0, Lqkq;->a:Lxhg;

    .line 146
    .line 147
    new-instance p0, Lqkn;

    .line 148
    .line 149
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 150
    .line 151
    .line 152
    new-array p1, v2, [Lqpc;

    .line 153
    .line 154
    sget-object v0, Lskh;->a:Lqpc;

    .line 155
    .line 156
    aput-object v0, p1, v1

    .line 157
    .line 158
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 159
    .line 160
    .line 161
    iput-object p0, v3, Lqkt;->f:Lqkn;

    .line 162
    .line 163
    new-instance p0, Lqkv;

    .line 164
    .line 165
    invoke-direct {p0, v3}, Lqkv;-><init>(Lqkt;)V

    .line 166
    .line 167
    .line 168
    return-object p0

    .line 169
    :pswitch_4
    const-class p0, Lonb;

    .line 170
    .line 171
    sget-object p1, Lqku;->d:Lqku;

    .line 172
    .line 173
    new-instance v0, Lqkt;

    .line 174
    .line 175
    const/16 v3, 0x4e

    .line 176
    .line 177
    invoke-direct {v0, v3, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 178
    .line 179
    .line 180
    sget-object p0, Lqkq;->a:Lxhg;

    .line 181
    .line 182
    new-instance p0, Lqkn;

    .line 183
    .line 184
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 185
    .line 186
    .line 187
    new-array p1, v2, [Lqpc;

    .line 188
    .line 189
    sget-object v2, Lskh;->a:Lqpc;

    .line 190
    .line 191
    aput-object v2, p1, v1

    .line 192
    .line 193
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 194
    .line 195
    .line 196
    new-instance p1, Lncd;

    .line 197
    .line 198
    const/4 v1, 0x4

    .line 199
    invoke-direct {p1, v1}, Lncd;-><init>(I)V

    .line 200
    .line 201
    .line 202
    iput-object p1, p0, Lqkn;->n:Ljava/util/function/Predicate;

    .line 203
    .line 204
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 205
    .line 206
    new-instance p0, Lqkv;

    .line 207
    .line 208
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 209
    .line 210
    .line 211
    return-object p0

    .line 212
    :pswitch_5
    const-class p0, Loma;

    .line 213
    .line 214
    sget-object p1, Lqku;->c:Lqku;

    .line 215
    .line 216
    new-instance v0, Lqkt;

    .line 217
    .line 218
    const/16 v3, 0x17

    .line 219
    .line 220
    invoke-direct {v0, v3, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 221
    .line 222
    .line 223
    sget-object p0, Lqkq;->a:Lxhg;

    .line 224
    .line 225
    new-instance p0, Lqkn;

    .line 226
    .line 227
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 228
    .line 229
    .line 230
    new-array p1, v2, [Lqpc;

    .line 231
    .line 232
    sget-object v2, Lnfk;->b:Lnfj;

    .line 233
    .line 234
    aput-object v2, p1, v1

    .line 235
    .line 236
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 237
    .line 238
    .line 239
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 240
    .line 241
    new-instance p0, Lqkv;

    .line 242
    .line 243
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 244
    .line 245
    .line 246
    return-object p0

    .line 247
    :pswitch_6
    const-class p0, Lolq;

    .line 248
    .line 249
    const-class p1, Lols;

    .line 250
    .line 251
    sget-object v0, Lqku;->a:Lqku;

    .line 252
    .line 253
    new-instance v3, Lqkt;

    .line 254
    .line 255
    const/16 v4, 0x13c

    .line 256
    .line 257
    invoke-direct {v3, v4, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 258
    .line 259
    .line 260
    sget-object p0, Lqkq;->a:Lxhg;

    .line 261
    .line 262
    new-instance p0, Lqkn;

    .line 263
    .line 264
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 265
    .line 266
    .line 267
    sget-object p1, Lolq;->a:Lomh;

    .line 268
    .line 269
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 270
    .line 271
    .line 272
    new-array p1, v2, [Lqpc;

    .line 273
    .line 274
    sget-object v0, Lnfk;->b:Lnfj;

    .line 275
    .line 276
    aput-object v0, p1, v1

    .line 277
    .line 278
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 279
    .line 280
    .line 281
    iput-object p0, v3, Lqkt;->f:Lqkn;

    .line 282
    .line 283
    new-instance p0, Lqkv;

    .line 284
    .line 285
    invoke-direct {p0, v3}, Lqkv;-><init>(Lqkt;)V

    .line 286
    .line 287
    .line 288
    return-object p0

    .line 289
    :pswitch_7
    sget-object p0, Lqkq;->a:Lxhg;

    .line 290
    .line 291
    new-instance p0, Lqkn;

    .line 292
    .line 293
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 294
    .line 295
    .line 296
    new-array p1, v0, [Lqpc;

    .line 297
    .line 298
    sget-object v0, Lpmd;->a:Lqpc;

    .line 299
    .line 300
    aput-object v0, p1, v1

    .line 301
    .line 302
    sget-object v0, Lpiq;->c:Lqpc;

    .line 303
    .line 304
    aput-object v0, p1, v2

    .line 305
    .line 306
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 307
    .line 308
    .line 309
    const-class p1, Lodb;

    .line 310
    .line 311
    sget-object v0, Lqku;->b:Lqku;

    .line 312
    .line 313
    new-instance v1, Lqkt;

    .line 314
    .line 315
    const/16 v2, 0x35

    .line 316
    .line 317
    invoke-direct {v1, v2, p1, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 318
    .line 319
    .line 320
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 321
    .line 322
    new-instance p0, Lqkv;

    .line 323
    .line 324
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 325
    .line 326
    .line 327
    return-object p0

    .line 328
    :pswitch_8
    sget-object p0, Lqkq;->a:Lxhg;

    .line 329
    .line 330
    new-instance p0, Lqkn;

    .line 331
    .line 332
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 333
    .line 334
    .line 335
    new-array v0, v2, [Lqpc;

    .line 336
    .line 337
    sget-object v2, Lpmd;->b:Lqpc;

    .line 338
    .line 339
    aput-object v2, v0, v1

    .line 340
    .line 341
    invoke-virtual {p0, v0}, Lqkn;->h([Lqpc;)V

    .line 342
    .line 343
    .line 344
    const v0, 0x7f140937

    .line 345
    .line 346
    .line 347
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 348
    .line 349
    .line 350
    move-result-object p1

    .line 351
    invoke-virtual {p0, p1}, Lqkn;->f(Ljava/lang/String;)V

    .line 352
    .line 353
    .line 354
    new-instance v0, Lqkp;

    .line 355
    .line 356
    const-string p1, "fr-FR"

    .line 357
    .line 358
    filled-new-array {p1}, [Ljava/lang/String;

    .line 359
    .line 360
    .line 361
    move-result-object v2

    .line 362
    const/4 v4, 0x0

    .line 363
    const/4 v5, 0x0

    .line 364
    const/4 v1, 0x0

    .line 365
    const-string v3, "azerty"

    .line 366
    .line 367
    invoke-direct/range {v0 .. v5}, Lqkp;-><init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 368
    .line 369
    .line 370
    invoke-virtual {p0, v0}, Lqkn;->d(Lqkp;)V

    .line 371
    .line 372
    .line 373
    const-class p1, Lock;

    .line 374
    .line 375
    const-class v0, Locj;

    .line 376
    .line 377
    sget-object v1, Lqku;->b:Lqku;

    .line 378
    .line 379
    new-instance v2, Lqkt;

    .line 380
    .line 381
    const/16 v3, 0x34

    .line 382
    .line 383
    invoke-direct {v2, v3, p1, v0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 384
    .line 385
    .line 386
    iput-object p0, v2, Lqkt;->f:Lqkn;

    .line 387
    .line 388
    new-instance p0, Lqkv;

    .line 389
    .line 390
    invoke-direct {p0, v2}, Lqkv;-><init>(Lqkt;)V

    .line 391
    .line 392
    .line 393
    return-object p0

    .line 394
    :pswitch_9
    const-class p0, Loch;

    .line 395
    .line 396
    sget-object p1, Lqku;->b:Lqku;

    .line 397
    .line 398
    new-instance v0, Lqkt;

    .line 399
    .line 400
    const/16 v1, 0xfd

    .line 401
    .line 402
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 403
    .line 404
    .line 405
    sget-object p0, Lqkq;->a:Lxhg;

    .line 406
    .line 407
    new-instance p0, Lqkn;

    .line 408
    .line 409
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 410
    .line 411
    .line 412
    sget-object p1, Locc;->a:Lomh;

    .line 413
    .line 414
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 415
    .line 416
    .line 417
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 418
    .line 419
    new-instance p0, Lqkv;

    .line 420
    .line 421
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 422
    .line 423
    .line 424
    return-object p0

    .line 425
    :pswitch_a
    const-class p0, Lobf;

    .line 426
    .line 427
    sget-object p1, Lqku;->b:Lqku;

    .line 428
    .line 429
    new-instance v0, Lqkt;

    .line 430
    .line 431
    const/16 v3, 0x32

    .line 432
    .line 433
    invoke-direct {v0, v3, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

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
    new-array p1, v2, [Lqpc;

    .line 444
    .line 445
    sget-object v2, Lpmd;->a:Lqpc;

    .line 446
    .line 447
    aput-object v2, p1, v1

    .line 448
    .line 449
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 450
    .line 451
    .line 452
    const/16 p1, 0x1e

    .line 453
    .line 454
    iput p1, p0, Lqkn;->d:I

    .line 455
    .line 456
    sget-object p1, Lobc;->a:Lomh;

    .line 457
    .line 458
    new-instance v1, Lhff;

    .line 459
    .line 460
    const/16 v2, 0xb

    .line 461
    .line 462
    invoke-direct {v1, v2}, Lhff;-><init>(I)V

    .line 463
    .line 464
    .line 465
    invoke-virtual {p0, p1, v1}, Lqkn;->c(Lomh;Loms;)V

    .line 466
    .line 467
    .line 468
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 469
    .line 470
    new-instance p0, Lqkv;

    .line 471
    .line 472
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 473
    .line 474
    .line 475
    return-object p0

    .line 476
    :pswitch_b
    const-class p0, Loaz;

    .line 477
    .line 478
    sget-object v3, Lqku;->b:Lqku;

    .line 479
    .line 480
    new-instance v4, Lqkt;

    .line 481
    .line 482
    const/16 v5, 0x2f

    .line 483
    .line 484
    invoke-direct {v4, v5, p0, p0, v3}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 485
    .line 486
    .line 487
    sget-object p0, Lqkq;->a:Lxhg;

    .line 488
    .line 489
    new-instance p0, Lqkn;

    .line 490
    .line 491
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 492
    .line 493
    .line 494
    const v3, 0x7f140a49

    .line 495
    .line 496
    .line 497
    invoke-virtual {p1, v3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 498
    .line 499
    .line 500
    move-result-object p1

    .line 501
    invoke-virtual {p0, p1}, Lqkn;->f(Ljava/lang/String;)V

    .line 502
    .line 503
    .line 504
    new-array p1, v0, [Lqpc;

    .line 505
    .line 506
    sget-object v0, Lpmd;->b:Lqpc;

    .line 507
    .line 508
    aput-object v0, p1, v1

    .line 509
    .line 510
    sget-object v0, Lrjk;->a:Lqpc;

    .line 511
    .line 512
    aput-object v0, p1, v2

    .line 513
    .line 514
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 515
    .line 516
    .line 517
    iput-object p0, v4, Lqkt;->f:Lqkn;

    .line 518
    .line 519
    new-instance p0, Lqkv;

    .line 520
    .line 521
    invoke-direct {p0, v4}, Lqkv;-><init>(Lqkt;)V

    .line 522
    .line 523
    .line 524
    return-object p0

    .line 525
    :pswitch_c
    const-class p0, Loat;

    .line 526
    .line 527
    sget-object p1, Lqku;->b:Lqku;

    .line 528
    .line 529
    new-instance v0, Lqkt;

    .line 530
    .line 531
    const/16 v3, 0xda

    .line 532
    .line 533
    invoke-direct {v0, v3, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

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
    sget-object v2, Lnfk;->a:Lqpc;

    .line 546
    .line 547
    aput-object v2, p1, v1

    .line 548
    .line 549
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 550
    .line 551
    .line 552
    new-instance p1, Lncd;

    .line 553
    .line 554
    const/4 v1, 0x3

    .line 555
    invoke-direct {p1, v1}, Lncd;-><init>(I)V

    .line 556
    .line 557
    .line 558
    iput-object p1, p0, Lqkn;->n:Ljava/util/function/Predicate;

    .line 559
    .line 560
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 561
    .line 562
    new-instance p0, Lqkv;

    .line 563
    .line 564
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 565
    .line 566
    .line 567
    return-object p0

    .line 568
    :pswitch_d
    const-class p0, Loas;

    .line 569
    .line 570
    sget-object p1, Lqku;->b:Lqku;

    .line 571
    .line 572
    new-instance v0, Lqkt;

    .line 573
    .line 574
    const/16 v3, 0x2e

    .line 575
    .line 576
    invoke-direct {v0, v3, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 577
    .line 578
    .line 579
    sget-object p0, Lqkq;->a:Lxhg;

    .line 580
    .line 581
    new-instance p0, Lqkn;

    .line 582
    .line 583
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 584
    .line 585
    .line 586
    new-array p1, v2, [Lqpc;

    .line 587
    .line 588
    sget-object v2, Lnfk;->a:Lqpc;

    .line 589
    .line 590
    aput-object v2, p1, v1

    .line 591
    .line 592
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 593
    .line 594
    .line 595
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 596
    .line 597
    new-instance p0, Lqkv;

    .line 598
    .line 599
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 600
    .line 601
    .line 602
    return-object p0

    .line 603
    :pswitch_e
    const-class p0, Lnzz;

    .line 604
    .line 605
    sget-object p1, Lqku;->a:Lqku;

    .line 606
    .line 607
    new-instance v0, Lqkt;

    .line 608
    .line 609
    const/16 v1, 0x26

    .line 610
    .line 611
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 612
    .line 613
    .line 614
    new-instance p0, Lqkv;

    .line 615
    .line 616
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 617
    .line 618
    .line 619
    return-object p0

    .line 620
    :pswitch_f
    const-class p0, Lnzk;

    .line 621
    .line 622
    sget-object p1, Lqku;->c:Lqku;

    .line 623
    .line 624
    new-instance v0, Lqkt;

    .line 625
    .line 626
    const/16 v3, 0x24

    .line 627
    .line 628
    invoke-direct {v0, v3, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 629
    .line 630
    .line 631
    sget-object p0, Lqkq;->a:Lxhg;

    .line 632
    .line 633
    new-instance p0, Lqkn;

    .line 634
    .line 635
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 636
    .line 637
    .line 638
    new-array p1, v2, [Ljava/lang/Class;

    .line 639
    .line 640
    const-class v2, Lnzj;

    .line 641
    .line 642
    aput-object v2, p1, v1

    .line 643
    .line 644
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 645
    .line 646
    .line 647
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 648
    .line 649
    new-instance p0, Lqkv;

    .line 650
    .line 651
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 652
    .line 653
    .line 654
    return-object p0

    .line 655
    :pswitch_10
    sget-object p0, Lqkq;->a:Lxhg;

    .line 656
    .line 657
    new-instance p0, Lqkn;

    .line 658
    .line 659
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 660
    .line 661
    .line 662
    new-array v0, v2, [Lqpc;

    .line 663
    .line 664
    sget-object v2, Lpmd;->c:Lqpc;

    .line 665
    .line 666
    aput-object v2, v0, v1

    .line 667
    .line 668
    invoke-virtual {p0, v0}, Lqkn;->h([Lqpc;)V

    .line 669
    .line 670
    .line 671
    const v0, 0x7f140976

    .line 672
    .line 673
    .line 674
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 675
    .line 676
    .line 677
    move-result-object p1

    .line 678
    invoke-virtual {p0, p1}, Lqkn;->f(Ljava/lang/String;)V

    .line 679
    .line 680
    .line 681
    const-class p1, Lnzj;

    .line 682
    .line 683
    sget-object v0, Lqku;->c:Lqku;

    .line 684
    .line 685
    new-instance v1, Lqkt;

    .line 686
    .line 687
    const/16 v2, 0x23

    .line 688
    .line 689
    invoke-direct {v1, v2, p1, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 690
    .line 691
    .line 692
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 693
    .line 694
    new-instance p0, Lqkv;

    .line 695
    .line 696
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 697
    .line 698
    .line 699
    goto :goto_0

    .line 700
    :pswitch_11
    const-class p0, Lnnv;

    .line 701
    .line 702
    sget-object p1, Lqku;->c:Lqku;

    .line 703
    .line 704
    new-instance v0, Lqkt;

    .line 705
    .line 706
    const/16 v1, 0xf6

    .line 707
    .line 708
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 709
    .line 710
    .line 711
    new-instance p0, Lqkv;

    .line 712
    .line 713
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 714
    .line 715
    .line 716
    goto :goto_0

    .line 717
    :pswitch_12
    const-class p0, Lnjm;

    .line 718
    .line 719
    sget-object p1, Lqku;->c:Lqku;

    .line 720
    .line 721
    new-instance v0, Lqkt;

    .line 722
    .line 723
    const/16 v3, 0x9

    .line 724
    .line 725
    invoke-direct {v0, v3, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 726
    .line 727
    .line 728
    sget-object p0, Lqkq;->a:Lxhg;

    .line 729
    .line 730
    new-instance p0, Lqkn;

    .line 731
    .line 732
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 733
    .line 734
    .line 735
    new-array p1, v2, [Lqpc;

    .line 736
    .line 737
    sget-object v2, Lnfk;->b:Lnfj;

    .line 738
    .line 739
    aput-object v2, p1, v1

    .line 740
    .line 741
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 742
    .line 743
    .line 744
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 745
    .line 746
    new-instance p0, Lqkv;

    .line 747
    .line 748
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 749
    .line 750
    .line 751
    goto :goto_0

    .line 752
    :pswitch_13
    const-class p0, Lnlm;

    .line 753
    .line 754
    sget-object p1, Lqku;->b:Lqku;

    .line 755
    .line 756
    new-instance v0, Lqkt;

    .line 757
    .line 758
    const/16 v3, 0xf8

    .line 759
    .line 760
    invoke-direct {v0, v3, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 761
    .line 762
    .line 763
    sget-object p0, Lqkq;->a:Lxhg;

    .line 764
    .line 765
    new-instance p0, Lqkn;

    .line 766
    .line 767
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 768
    .line 769
    .line 770
    new-array p1, v2, [Lqpc;

    .line 771
    .line 772
    sget-object v2, Lmvj;->a:Lqpc;

    .line 773
    .line 774
    aput-object v2, p1, v1

    .line 775
    .line 776
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 777
    .line 778
    .line 779
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 780
    .line 781
    new-instance p0, Lqkv;

    .line 782
    .line 783
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 784
    .line 785
    .line 786
    :goto_0
    return-object p0

    .line 787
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
