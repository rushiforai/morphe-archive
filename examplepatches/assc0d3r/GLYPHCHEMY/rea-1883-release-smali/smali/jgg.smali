.class public final Ljgg;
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
    iput p1, p0, Ljgg;->$cid:I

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
    iget p0, p0, Ljgg;->$cid:I

    .line 2
    .line 3
    packed-switch p0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    new-instance p0, Ljsp;

    .line 7
    .line 8
    invoke-direct {p0}, Ljsp;-><init>()V

    .line 9
    .line 10
    .line 11
    return-object p0

    .line 12
    :pswitch_0
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    const-class p1, Ljss;

    .line 17
    .line 18
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    check-cast p0, Ljss;

    .line 23
    .line 24
    invoke-interface {p0}, Ljss;->M()Ljsq;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    return-object p0

    .line 29
    :pswitch_1
    new-instance p0, Ljpv;

    .line 30
    .line 31
    invoke-direct {p0}, Ljpv;-><init>()V

    .line 32
    .line 33
    .line 34
    return-object p0

    .line 35
    :pswitch_2
    new-instance p0, Ljpr;

    .line 36
    .line 37
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    invoke-direct {p0, p1}, Ljpr;-><init>(Landroid/content/Context;)V

    .line 42
    .line 43
    .line 44
    return-object p0

    .line 45
    :pswitch_3
    new-instance p0, Ljpq;

    .line 46
    .line 47
    invoke-direct {p0}, Ljpq;-><init>()V

    .line 48
    .line 49
    .line 50
    return-object p0

    .line 51
    :pswitch_4
    new-instance p0, Ljpc;

    .line 52
    .line 53
    invoke-direct {p0}, Ljpc;-><init>()V

    .line 54
    .line 55
    .line 56
    return-object p0

    .line 57
    :pswitch_5
    new-instance p0, Ljon;

    .line 58
    .line 59
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 60
    .line 61
    .line 62
    move-result-object p1

    .line 63
    invoke-direct {p0, p1}, Ljon;-><init>(Lqhw;)V

    .line 64
    .line 65
    .line 66
    return-object p0

    .line 67
    :pswitch_6
    new-instance p0, Ljnz;

    .line 68
    .line 69
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 70
    .line 71
    .line 72
    return-object p0

    .line 73
    :pswitch_7
    new-instance p0, Ljnw;

    .line 74
    .line 75
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    invoke-direct {p0, v0, p1}, Ljnw;-><init>(Landroid/content/Context;Lqhw;)V

    .line 84
    .line 85
    .line 86
    return-object p0

    .line 87
    :pswitch_8
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    const-class p1, Ljoc;

    .line 92
    .line 93
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    check-cast p0, Ljoc;

    .line 98
    .line 99
    invoke-interface {p0}, Ljoc;->L()Ljob;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    goto :goto_0

    .line 104
    :pswitch_9
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 105
    .line 106
    .line 107
    move-result-object p0

    .line 108
    const-class p1, Ljlo;

    .line 109
    .line 110
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    check-cast p0, Ljlo;

    .line 115
    .line 116
    invoke-interface {p0}, Ljlo;->K()Ljln;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    goto :goto_0

    .line 121
    :pswitch_a
    new-instance p0, Ljll;

    .line 122
    .line 123
    invoke-direct {p0}, Ljll;-><init>()V

    .line 124
    .line 125
    .line 126
    goto :goto_0

    .line 127
    :pswitch_b
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 128
    .line 129
    .line 130
    move-result-object p0

    .line 131
    const-class p1, Ljkx;

    .line 132
    .line 133
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 134
    .line 135
    .line 136
    move-result-object p0

    .line 137
    check-cast p0, Ljkx;

    .line 138
    .line 139
    invoke-interface {p0}, Ljkx;->J()Ljkw;

    .line 140
    .line 141
    .line 142
    move-result-object p0

    .line 143
    goto :goto_0

    .line 144
    :pswitch_c
    new-instance p0, Ljjq;

    .line 145
    .line 146
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 147
    .line 148
    .line 149
    move-result-object p1

    .line 150
    invoke-direct {p0, p1}, Ljjq;-><init>(Landroid/content/Context;)V

    .line 151
    .line 152
    .line 153
    goto :goto_0

    .line 154
    :pswitch_d
    new-instance p0, Ljip;

    .line 155
    .line 156
    invoke-direct {p0}, Ljip;-><init>()V

    .line 157
    .line 158
    .line 159
    goto :goto_0

    .line 160
    :pswitch_e
    new-instance p0, Ljil;

    .line 161
    .line 162
    invoke-direct {p0}, Ljil;-><init>()V

    .line 163
    .line 164
    .line 165
    goto :goto_0

    .line 166
    :pswitch_f
    new-instance p0, Ljid;

    .line 167
    .line 168
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 169
    .line 170
    .line 171
    move-result-object p1

    .line 172
    invoke-direct {p0, p1}, Ljid;-><init>(Landroid/content/Context;)V

    .line 173
    .line 174
    .line 175
    goto :goto_0

    .line 176
    :pswitch_10
    new-instance p0, Ljhd;

    .line 177
    .line 178
    invoke-direct {p0}, Ljhd;-><init>()V

    .line 179
    .line 180
    .line 181
    goto :goto_0

    .line 182
    :pswitch_11
    new-instance p0, Ljhc;

    .line 183
    .line 184
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 185
    .line 186
    .line 187
    move-result-object v0

    .line 188
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 189
    .line 190
    .line 191
    move-result-object p1

    .line 192
    invoke-direct {p0, v0, p1}, Ljhc;-><init>(Landroid/content/Context;Lqhw;)V

    .line 193
    .line 194
    .line 195
    goto :goto_0

    .line 196
    :pswitch_12
    new-instance p0, Ljek;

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
    invoke-direct {p0, v0, p1}, Ljek;-><init>(Landroid/content/Context;Lqhw;)V

    .line 207
    .line 208
    .line 209
    goto :goto_0

    .line 210
    :pswitch_13
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 211
    .line 212
    .line 213
    move-result-object p0

    .line 214
    const-class p1, Ljge;

    .line 215
    .line 216
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 217
    .line 218
    .line 219
    move-result-object p0

    .line 220
    check-cast p0, Ljge;

    .line 221
    .line 222
    invoke-interface {p0}, Ljge;->I()Ljgd;

    .line 223
    .line 224
    .line 225
    move-result-object p0

    .line 226
    :goto_0
    return-object p0

    .line 227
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
    .locals 10

    .line 1
    iget p0, p0, Ljgg;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x5

    .line 4
    const-string v1, "ja"

    .line 5
    .line 6
    const-string v2, "expression_corpus_selector_provider"

    .line 7
    .line 8
    const-string v3, "default_keyboard"

    .line 9
    .line 10
    const/4 v4, 0x4

    .line 11
    const/4 v5, 0x3

    .line 12
    const/4 v6, 0x2

    .line 13
    const/4 v7, 0x1

    .line 14
    const/4 v8, 0x0

    .line 15
    packed-switch p0, :pswitch_data_0

    .line 16
    .line 17
    .line 18
    sget-object p0, Lqkq;->a:Lxhg;

    .line 19
    .line 20
    new-instance p0, Lqkn;

    .line 21
    .line 22
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 23
    .line 24
    .line 25
    sget-object p1, Lojp;->c:Lomh;

    .line 26
    .line 27
    invoke-virtual {p0, p1}, Lqkn;->j(Lomh;)V

    .line 28
    .line 29
    .line 30
    new-array p1, v6, [Lqpc;

    .line 31
    .line 32
    sget-object v0, Lmvj;->a:Lqpc;

    .line 33
    .line 34
    aput-object v0, p1, v8

    .line 35
    .line 36
    sget-object v0, Lpiy;->a:Lpiy;

    .line 37
    .line 38
    aput-object v0, p1, v7

    .line 39
    .line 40
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 41
    .line 42
    .line 43
    sget-object p1, Lojp;->b:Lomh;

    .line 44
    .line 45
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    check-cast p1, Ljava/lang/Long;

    .line 50
    .line 51
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 52
    .line 53
    .line 54
    move-result-wide v0

    .line 55
    iput-wide v0, p0, Lqkn;->f:J

    .line 56
    .line 57
    const-class p1, Lgze;

    .line 58
    .line 59
    const-class v0, Ljsp;

    .line 60
    .line 61
    sget-object v1, Lqku;->b:Lqku;

    .line 62
    .line 63
    new-instance v2, Lqkt;

    .line 64
    .line 65
    const/16 v3, 0xc8

    .line 66
    .line 67
    invoke-direct {v2, v3, p1, v0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 68
    .line 69
    .line 70
    iput-object p0, v2, Lqkt;->f:Lqkn;

    .line 71
    .line 72
    new-instance p0, Lqkv;

    .line 73
    .line 74
    invoke-direct {p0, v2}, Lqkv;-><init>(Lqkt;)V

    .line 75
    .line 76
    .line 77
    return-object p0

    .line 78
    :pswitch_0
    sget-object p0, Lqkq;->a:Lxhg;

    .line 79
    .line 80
    new-instance p0, Lqkn;

    .line 81
    .line 82
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 83
    .line 84
    .line 85
    new-array p1, v7, [Ljava/lang/Class;

    .line 86
    .line 87
    const-class v0, Lgze;

    .line 88
    .line 89
    aput-object v0, p1, v8

    .line 90
    .line 91
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 92
    .line 93
    .line 94
    new-array p1, v5, [Lqpc;

    .line 95
    .line 96
    sget-object v0, Lpmd;->b:Lqpc;

    .line 97
    .line 98
    aput-object v0, p1, v8

    .line 99
    .line 100
    sget-object v0, Lrjp;->a:Lrjp;

    .line 101
    .line 102
    aput-object v0, p1, v7

    .line 103
    .line 104
    sget-object v0, Lrjb;->a:Lqpc;

    .line 105
    .line 106
    aput-object v0, p1, v6

    .line 107
    .line 108
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 109
    .line 110
    .line 111
    sget-object p1, Lojp;->c:Lomh;

    .line 112
    .line 113
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 114
    .line 115
    .line 116
    const-class p1, Lcom/google/android/apps/inputmethod/libs/expression/extension/IStickerExtension;

    .line 117
    .line 118
    const-class v0, Ljsq;

    .line 119
    .line 120
    sget-object v1, Lqku;->a:Lqku;

    .line 121
    .line 122
    new-instance v4, Lqkt;

    .line 123
    .line 124
    const/16 v5, 0xc9

    .line 125
    .line 126
    invoke-direct {v4, v5, p1, v0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 127
    .line 128
    .line 129
    iput-object p0, v4, Lqkt;->f:Lqkn;

    .line 130
    .line 131
    sget-object p0, Lhab;->e:Lqge;

    .line 132
    .line 133
    invoke-virtual {v4, p0}, Lqkt;->a(Lqge;)V

    .line 134
    .line 135
    .line 136
    invoke-virtual {v4, v3, p0}, Lqkt;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 137
    .line 138
    .line 139
    new-instance p0, Ljsr;

    .line 140
    .line 141
    invoke-direct {p0, v8}, Ljsr;-><init>(I)V

    .line 142
    .line 143
    .line 144
    invoke-virtual {v4, v2, p0}, Lqkt;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 145
    .line 146
    .line 147
    new-instance p0, Lqkv;

    .line 148
    .line 149
    invoke-direct {p0, v4}, Lqkv;-><init>(Lqkt;)V

    .line 150
    .line 151
    .line 152
    return-object p0

    .line 153
    :pswitch_1
    const-class p0, Lcom/google/android/apps/inputmethod/libs/expression/extension/RichSymbolExtension;

    .line 154
    .line 155
    const-class p1, Ljpv;

    .line 156
    .line 157
    sget-object v0, Lqku;->a:Lqku;

    .line 158
    .line 159
    new-instance v1, Lqkt;

    .line 160
    .line 161
    const/16 v4, 0xb6

    .line 162
    .line 163
    invoke-direct {v1, v4, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 164
    .line 165
    .line 166
    sget-object p0, Lqkq;->a:Lxhg;

    .line 167
    .line 168
    new-instance p0, Lqkn;

    .line 169
    .line 170
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 171
    .line 172
    .line 173
    new-array p1, v7, [Ljava/lang/Class;

    .line 174
    .line 175
    const-class v0, Ljpq;

    .line 176
    .line 177
    aput-object v0, p1, v8

    .line 178
    .line 179
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 180
    .line 181
    .line 182
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 183
    .line 184
    sget-object p0, Lhab;->a:Lqge;

    .line 185
    .line 186
    invoke-virtual {v1, p0}, Lqkt;->a(Lqge;)V

    .line 187
    .line 188
    .line 189
    invoke-virtual {v1, v3, p0}, Lqkt;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 190
    .line 191
    .line 192
    new-instance p0, Ljpw;

    .line 193
    .line 194
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 195
    .line 196
    .line 197
    invoke-virtual {v1, v2, p0}, Lqkt;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 198
    .line 199
    .line 200
    new-instance p0, Lqkv;

    .line 201
    .line 202
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 203
    .line 204
    .line 205
    return-object p0

    .line 206
    :pswitch_2
    const-class p0, Ljpr;

    .line 207
    .line 208
    sget-object p1, Lqku;->a:Lqku;

    .line 209
    .line 210
    new-instance v0, Lqkt;

    .line 211
    .line 212
    const/16 v1, 0x150

    .line 213
    .line 214
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 215
    .line 216
    .line 217
    sget-object p0, Lqkq;->a:Lxhg;

    .line 218
    .line 219
    new-instance p0, Lqkn;

    .line 220
    .line 221
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 222
    .line 223
    .line 224
    new-array p1, v7, [Lqpc;

    .line 225
    .line 226
    sget-object v1, Lnfk;->b:Lnfj;

    .line 227
    .line 228
    aput-object v1, p1, v8

    .line 229
    .line 230
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 231
    .line 232
    .line 233
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 234
    .line 235
    new-instance p0, Lqkv;

    .line 236
    .line 237
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 238
    .line 239
    .line 240
    return-object p0

    .line 241
    :pswitch_3
    sget-object p0, Lqkq;->a:Lxhg;

    .line 242
    .line 243
    new-instance p0, Lqkn;

    .line 244
    .line 245
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 246
    .line 247
    .line 248
    new-array p1, v7, [Lqpc;

    .line 249
    .line 250
    sget-object v0, Lmvj;->a:Lqpc;

    .line 251
    .line 252
    aput-object v0, p1, v8

    .line 253
    .line 254
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 255
    .line 256
    .line 257
    new-instance p1, Lidn;

    .line 258
    .line 259
    const/16 v0, 0x12

    .line 260
    .line 261
    invoke-direct {p1, v0}, Lidn;-><init>(I)V

    .line 262
    .line 263
    .line 264
    iput-object p1, p0, Lqkn;->m:Ljava/util/function/Predicate;

    .line 265
    .line 266
    new-instance v2, Lqkp;

    .line 267
    .line 268
    filled-new-array {v1}, [Ljava/lang/String;

    .line 269
    .line 270
    .line 271
    move-result-object v4

    .line 272
    const/4 v6, 0x0

    .line 273
    const/4 v7, 0x0

    .line 274
    const/4 v3, 0x0

    .line 275
    const/4 v5, 0x0

    .line 276
    invoke-direct/range {v2 .. v7}, Lqkp;-><init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 277
    .line 278
    .line 279
    invoke-virtual {p0, v2}, Lqkn;->d(Lqkp;)V

    .line 280
    .line 281
    .line 282
    const-class p1, Ljpq;

    .line 283
    .line 284
    sget-object v0, Lqku;->b:Lqku;

    .line 285
    .line 286
    new-instance v1, Lqkt;

    .line 287
    .line 288
    const/16 v2, 0xb5

    .line 289
    .line 290
    invoke-direct {v1, v2, p1, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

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
    const-class p0, Ljpp;

    .line 302
    .line 303
    const-class p1, Ljpc;

    .line 304
    .line 305
    sget-object v0, Lqku;->a:Lqku;

    .line 306
    .line 307
    new-instance v1, Lqkt;

    .line 308
    .line 309
    const/16 v2, 0x152

    .line 310
    .line 311
    invoke-direct {v1, v2, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 312
    .line 313
    .line 314
    sget-object p0, Lqkq;->a:Lxhg;

    .line 315
    .line 316
    new-instance p0, Lqkn;

    .line 317
    .line 318
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 319
    .line 320
    .line 321
    new-instance p1, Lidn;

    .line 322
    .line 323
    const/16 v0, 0x11

    .line 324
    .line 325
    invoke-direct {p1, v0}, Lidn;-><init>(I)V

    .line 326
    .line 327
    .line 328
    iput-object p1, p0, Lqkn;->m:Ljava/util/function/Predicate;

    .line 329
    .line 330
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 331
    .line 332
    sget-object p0, Lqge;->k:Lqge;

    .line 333
    .line 334
    invoke-virtual {v1, p0}, Lqkt;->a(Lqge;)V

    .line 335
    .line 336
    .line 337
    new-instance p0, Lqkv;

    .line 338
    .line 339
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 340
    .line 341
    .line 342
    return-object p0

    .line 343
    :pswitch_5
    const-class p0, Ljon;

    .line 344
    .line 345
    sget-object p1, Lqku;->b:Lqku;

    .line 346
    .line 347
    new-instance v1, Lqkt;

    .line 348
    .line 349
    const/16 v2, 0x99

    .line 350
    .line 351
    invoke-direct {v1, v2, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 352
    .line 353
    .line 354
    sget-object p0, Lqkq;->a:Lxhg;

    .line 355
    .line 356
    new-instance p0, Lqkn;

    .line 357
    .line 358
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 359
    .line 360
    .line 361
    new-array p1, v0, [Lqpc;

    .line 362
    .line 363
    sget-object v0, Lpmd;->b:Lqpc;

    .line 364
    .line 365
    aput-object v0, p1, v8

    .line 366
    .line 367
    sget-object v0, Lrjp;->a:Lrjp;

    .line 368
    .line 369
    aput-object v0, p1, v7

    .line 370
    .line 371
    sget-object v0, Lpiy;->a:Lpiy;

    .line 372
    .line 373
    aput-object v0, p1, v6

    .line 374
    .line 375
    sget-object v0, Lrjb;->a:Lqpc;

    .line 376
    .line 377
    aput-object v0, p1, v5

    .line 378
    .line 379
    sget-object v0, Ljny;->a:Lqpc;

    .line 380
    .line 381
    aput-object v0, p1, v4

    .line 382
    .line 383
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 384
    .line 385
    .line 386
    sget-object p1, Ljoo;->a:Lomh;

    .line 387
    .line 388
    new-instance v0, Lhff;

    .line 389
    .line 390
    const/16 v2, 0x8

    .line 391
    .line 392
    invoke-direct {v0, v2}, Lhff;-><init>(I)V

    .line 393
    .line 394
    .line 395
    invoke-virtual {p0, p1, v0}, Lqkn;->c(Lomh;Loms;)V

    .line 396
    .line 397
    .line 398
    sget-object p1, Ljoo;->b:Lomh;

    .line 399
    .line 400
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 401
    .line 402
    .line 403
    new-instance v2, Lqkp;

    .line 404
    .line 405
    sget-object v3, Ljoo;->c:Lomh;

    .line 406
    .line 407
    const/4 v6, 0x0

    .line 408
    const/4 v7, 0x0

    .line 409
    const/4 v4, 0x0

    .line 410
    const/4 v5, 0x0

    .line 411
    invoke-direct/range {v2 .. v7}, Lqkp;-><init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 412
    .line 413
    .line 414
    invoke-virtual {p0, v2}, Lqkn;->d(Lqkp;)V

    .line 415
    .line 416
    .line 417
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 418
    .line 419
    new-instance p0, Lqkv;

    .line 420
    .line 421
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 422
    .line 423
    .line 424
    return-object p0

    .line 425
    :pswitch_6
    sget-object p0, Lqkq;->a:Lxhg;

    .line 426
    .line 427
    new-instance p0, Lqkn;

    .line 428
    .line 429
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 430
    .line 431
    .line 432
    sget-object p1, Ljoo;->b:Lomh;

    .line 433
    .line 434
    invoke-virtual {p0, p1}, Lqkn;->j(Lomh;)V

    .line 435
    .line 436
    .line 437
    sget-object p1, Ljoo;->a:Lomh;

    .line 438
    .line 439
    new-instance v0, Lhff;

    .line 440
    .line 441
    const/4 v1, 0x6

    .line 442
    invoke-direct {v0, v1}, Lhff;-><init>(I)V

    .line 443
    .line 444
    .line 445
    invoke-virtual {p0, p1, v0}, Lqkn;->c(Lomh;Loms;)V

    .line 446
    .line 447
    .line 448
    new-array p1, v6, [Lqpc;

    .line 449
    .line 450
    sget-object v0, Lmvj;->a:Lqpc;

    .line 451
    .line 452
    aput-object v0, p1, v8

    .line 453
    .line 454
    sget-object v0, Ljny;->a:Lqpc;

    .line 455
    .line 456
    aput-object v0, p1, v7

    .line 457
    .line 458
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 459
    .line 460
    .line 461
    new-instance v0, Lqkp;

    .line 462
    .line 463
    sget-object v1, Ljoo;->c:Lomh;

    .line 464
    .line 465
    const/4 v4, 0x0

    .line 466
    const/4 v5, 0x0

    .line 467
    const/4 v2, 0x0

    .line 468
    const/4 v3, 0x0

    .line 469
    invoke-direct/range {v0 .. v5}, Lqkp;-><init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 470
    .line 471
    .line 472
    invoke-virtual {p0, v0}, Lqkn;->d(Lqkp;)V

    .line 473
    .line 474
    .line 475
    const-class p1, Ljnz;

    .line 476
    .line 477
    sget-object v0, Lqku;->b:Lqku;

    .line 478
    .line 479
    new-instance v1, Lqkt;

    .line 480
    .line 481
    const/16 v2, 0x97

    .line 482
    .line 483
    invoke-direct {v1, v2, p1, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 484
    .line 485
    .line 486
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 487
    .line 488
    new-instance p0, Lqkv;

    .line 489
    .line 490
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 491
    .line 492
    .line 493
    return-object p0

    .line 494
    :pswitch_7
    const-class p0, Lqkk;

    .line 495
    .line 496
    const-class p1, Ljnw;

    .line 497
    .line 498
    sget-object v1, Lqku;->d:Lqku;

    .line 499
    .line 500
    new-instance v2, Lqkt;

    .line 501
    .line 502
    const/16 v3, 0x8e

    .line 503
    .line 504
    invoke-direct {v2, v3, p0, p1, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 505
    .line 506
    .line 507
    sget-object p0, Lqkq;->a:Lxhg;

    .line 508
    .line 509
    new-instance p0, Lqkn;

    .line 510
    .line 511
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 512
    .line 513
    .line 514
    sget-object p1, Ljoo;->a:Lomh;

    .line 515
    .line 516
    new-instance v1, Lhff;

    .line 517
    .line 518
    invoke-direct {v1, v0}, Lhff;-><init>(I)V

    .line 519
    .line 520
    .line 521
    invoke-virtual {p0, p1, v1}, Lqkn;->c(Lomh;Loms;)V

    .line 522
    .line 523
    .line 524
    new-array p1, v7, [Lqpc;

    .line 525
    .line 526
    sget-object v0, Lpmd;->c:Lqpc;

    .line 527
    .line 528
    aput-object v0, p1, v8

    .line 529
    .line 530
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 531
    .line 532
    .line 533
    iput-object p0, v2, Lqkt;->f:Lqkn;

    .line 534
    .line 535
    new-instance p0, Lqkv;

    .line 536
    .line 537
    invoke-direct {p0, v2}, Lqkv;-><init>(Lqkt;)V

    .line 538
    .line 539
    .line 540
    return-object p0

    .line 541
    :pswitch_8
    const-class p0, Ljnq;

    .line 542
    .line 543
    const-class p1, Ljob;

    .line 544
    .line 545
    sget-object v0, Lqku;->a:Lqku;

    .line 546
    .line 547
    new-instance v1, Lqkt;

    .line 548
    .line 549
    const/16 v2, 0x98

    .line 550
    .line 551
    invoke-direct {v1, v2, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 552
    .line 553
    .line 554
    sget-object p0, Lqkq;->a:Lxhg;

    .line 555
    .line 556
    new-instance p0, Lqkn;

    .line 557
    .line 558
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 559
    .line 560
    .line 561
    sget-object p1, Ljoo;->a:Lomh;

    .line 562
    .line 563
    new-instance v0, Lhff;

    .line 564
    .line 565
    const/4 v2, 0x7

    .line 566
    invoke-direct {v0, v2}, Lhff;-><init>(I)V

    .line 567
    .line 568
    .line 569
    invoke-virtual {p0, p1, v0}, Lqkn;->c(Lomh;Loms;)V

    .line 570
    .line 571
    .line 572
    new-array p1, v7, [Lqpc;

    .line 573
    .line 574
    sget-object v0, Lpmd;->b:Lqpc;

    .line 575
    .line 576
    aput-object v0, p1, v8

    .line 577
    .line 578
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 579
    .line 580
    .line 581
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 582
    .line 583
    sget-object p0, Lhab;->g:Lqge;

    .line 584
    .line 585
    invoke-virtual {v1, p0}, Lqkt;->a(Lqge;)V

    .line 586
    .line 587
    .line 588
    new-instance p0, Lqkv;

    .line 589
    .line 590
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 591
    .line 592
    .line 593
    return-object p0

    .line 594
    :pswitch_9
    sget-object p0, Lqkq;->a:Lxhg;

    .line 595
    .line 596
    new-instance p0, Lqkn;

    .line 597
    .line 598
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 599
    .line 600
    .line 601
    new-array p1, v7, [Ljava/lang/Class;

    .line 602
    .line 603
    const-class v0, Ljll;

    .line 604
    .line 605
    aput-object v0, p1, v8

    .line 606
    .line 607
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 608
    .line 609
    .line 610
    new-array p1, v5, [Lqpc;

    .line 611
    .line 612
    sget-object v0, Lpmd;->b:Lqpc;

    .line 613
    .line 614
    aput-object v0, p1, v8

    .line 615
    .line 616
    sget-object v0, Lrjp;->a:Lrjp;

    .line 617
    .line 618
    aput-object v0, p1, v7

    .line 619
    .line 620
    sget-object v0, Lrjb;->a:Lqpc;

    .line 621
    .line 622
    aput-object v0, p1, v6

    .line 623
    .line 624
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 625
    .line 626
    .line 627
    sget-object p1, Lojp;->c:Lomh;

    .line 628
    .line 629
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 630
    .line 631
    .line 632
    const-class p1, Lcom/google/android/apps/inputmethod/libs/expression/extension/IGifKeyboardExtension;

    .line 633
    .line 634
    const-class v0, Ljln;

    .line 635
    .line 636
    sget-object v1, Lqku;->a:Lqku;

    .line 637
    .line 638
    new-instance v4, Lqkt;

    .line 639
    .line 640
    const/16 v5, 0x58

    .line 641
    .line 642
    invoke-direct {v4, v5, p1, v0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 643
    .line 644
    .line 645
    iput-object p0, v4, Lqkt;->f:Lqkn;

    .line 646
    .line 647
    sget-object p0, Lhab;->c:Lqge;

    .line 648
    .line 649
    invoke-virtual {v4, p0}, Lqkt;->a(Lqge;)V

    .line 650
    .line 651
    .line 652
    invoke-virtual {v4, v3, p0}, Lqkt;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 653
    .line 654
    .line 655
    new-instance p0, Ljsr;

    .line 656
    .line 657
    invoke-direct {p0, v7}, Ljsr;-><init>(I)V

    .line 658
    .line 659
    .line 660
    invoke-virtual {v4, v2, p0}, Lqkt;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 661
    .line 662
    .line 663
    new-instance p0, Lqkv;

    .line 664
    .line 665
    invoke-direct {p0, v4}, Lqkv;-><init>(Lqkt;)V

    .line 666
    .line 667
    .line 668
    return-object p0

    .line 669
    :pswitch_a
    sget-object p0, Lqkq;->a:Lxhg;

    .line 670
    .line 671
    new-instance p0, Lqkn;

    .line 672
    .line 673
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 674
    .line 675
    .line 676
    sget-object p1, Lojp;->c:Lomh;

    .line 677
    .line 678
    invoke-virtual {p0, p1}, Lqkn;->j(Lomh;)V

    .line 679
    .line 680
    .line 681
    new-array p1, v6, [Lqpc;

    .line 682
    .line 683
    sget-object v0, Lmvj;->a:Lqpc;

    .line 684
    .line 685
    aput-object v0, p1, v8

    .line 686
    .line 687
    sget-object v0, Lpiy;->a:Lpiy;

    .line 688
    .line 689
    aput-object v0, p1, v7

    .line 690
    .line 691
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 692
    .line 693
    .line 694
    sget-object p1, Lojp;->b:Lomh;

    .line 695
    .line 696
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 697
    .line 698
    .line 699
    move-result-object p1

    .line 700
    check-cast p1, Ljava/lang/Long;

    .line 701
    .line 702
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 703
    .line 704
    .line 705
    move-result-wide v0

    .line 706
    iput-wide v0, p0, Lqkn;->f:J

    .line 707
    .line 708
    const-class p1, Ljll;

    .line 709
    .line 710
    sget-object v0, Lqku;->b:Lqku;

    .line 711
    .line 712
    new-instance v1, Lqkt;

    .line 713
    .line 714
    const/16 v2, 0x57

    .line 715
    .line 716
    invoke-direct {v1, v2, p1, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 717
    .line 718
    .line 719
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 720
    .line 721
    new-instance p0, Lqkv;

    .line 722
    .line 723
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 724
    .line 725
    .line 726
    return-object p0

    .line 727
    :pswitch_b
    const-class p0, Lcom/google/android/apps/inputmethod/libs/search/fastaccessbar/FastAccessBarExtension;

    .line 728
    .line 729
    const-class v0, Ljkw;

    .line 730
    .line 731
    sget-object v1, Lqku;->b:Lqku;

    .line 732
    .line 733
    new-instance v2, Lqkt;

    .line 734
    .line 735
    const/16 v3, 0x4b

    .line 736
    .line 737
    invoke-direct {v2, v3, p0, v0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 738
    .line 739
    .line 740
    sget-object p0, Lqkq;->a:Lxhg;

    .line 741
    .line 742
    new-instance p0, Lqkn;

    .line 743
    .line 744
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 745
    .line 746
    .line 747
    new-array v0, v4, [Lqpc;

    .line 748
    .line 749
    sget-object v1, Lpmd;->b:Lqpc;

    .line 750
    .line 751
    aput-object v1, v0, v8

    .line 752
    .line 753
    sget-object v1, Lrjp;->a:Lrjp;

    .line 754
    .line 755
    aput-object v1, v0, v7

    .line 756
    .line 757
    sget-object v1, Lpiy;->a:Lpiy;

    .line 758
    .line 759
    aput-object v1, v0, v6

    .line 760
    .line 761
    sget-object v1, Lrjb;->a:Lqpc;

    .line 762
    .line 763
    aput-object v1, v0, v5

    .line 764
    .line 765
    invoke-virtual {p0, v0}, Lqkn;->h([Lqpc;)V

    .line 766
    .line 767
    .line 768
    sget-object v0, Lojp;->b:Lomh;

    .line 769
    .line 770
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 771
    .line 772
    .line 773
    move-result-object v0

    .line 774
    check-cast v0, Ljava/lang/Long;

    .line 775
    .line 776
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 777
    .line 778
    .line 779
    move-result-wide v0

    .line 780
    iput-wide v0, p0, Lqkn;->f:J

    .line 781
    .line 782
    sget-object v0, Ljky;->a:Lomh;

    .line 783
    .line 784
    invoke-virtual {p0, v0}, Lqkn;->k(Lomh;)V

    .line 785
    .line 786
    .line 787
    sget-object v0, Lojp;->c:Lomh;

    .line 788
    .line 789
    invoke-virtual {p0, v0}, Lqkn;->k(Lomh;)V

    .line 790
    .line 791
    .line 792
    sget-object v0, Ljky;->b:Lomd;

    .line 793
    .line 794
    invoke-virtual {v0, p1}, Lomd;->d(Landroid/content/Context;)Lomh;

    .line 795
    .line 796
    .line 797
    move-result-object p1

    .line 798
    invoke-virtual {p0, p1}, Lqkn;->l(Lomh;)V

    .line 799
    .line 800
    .line 801
    new-instance v3, Lqkp;

    .line 802
    .line 803
    const/4 v7, 0x1

    .line 804
    const/4 v8, 0x0

    .line 805
    const/4 v4, 0x0

    .line 806
    const/4 v5, 0x0

    .line 807
    const-string v6, "morse_2"

    .line 808
    .line 809
    invoke-direct/range {v3 .. v8}, Lqkp;-><init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 810
    .line 811
    .line 812
    invoke-virtual {p0, v3}, Lqkn;->d(Lqkp;)V

    .line 813
    .line 814
    .line 815
    iput-object p0, v2, Lqkt;->f:Lqkn;

    .line 816
    .line 817
    new-instance p0, Lqkv;

    .line 818
    .line 819
    invoke-direct {p0, v2}, Lqkv;-><init>(Lqkt;)V

    .line 820
    .line 821
    .line 822
    return-object p0

    .line 823
    :pswitch_c
    const-class p0, Ljjq;

    .line 824
    .line 825
    sget-object p1, Lqku;->c:Lqku;

    .line 826
    .line 827
    new-instance v0, Lqkt;

    .line 828
    .line 829
    const/16 v1, 0x40

    .line 830
    .line 831
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 832
    .line 833
    .line 834
    invoke-static {}, Lccz;->M()Lqkn;

    .line 835
    .line 836
    .line 837
    move-result-object p0

    .line 838
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 839
    .line 840
    new-instance p0, Lqkv;

    .line 841
    .line 842
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 843
    .line 844
    .line 845
    return-object p0

    .line 846
    :pswitch_d
    const-class p0, Lcom/google/android/apps/inputmethod/libs/expression/extension/IEmoticonExtension;

    .line 847
    .line 848
    const-class p1, Ljip;

    .line 849
    .line 850
    sget-object v0, Lqku;->a:Lqku;

    .line 851
    .line 852
    new-instance v1, Lqkt;

    .line 853
    .line 854
    const/16 v4, 0x41

    .line 855
    .line 856
    invoke-direct {v1, v4, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 857
    .line 858
    .line 859
    invoke-static {}, Lccz;->M()Lqkn;

    .line 860
    .line 861
    .line 862
    move-result-object p0

    .line 863
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 864
    .line 865
    sget-object p0, Lqge;->f:Lqge;

    .line 866
    .line 867
    invoke-virtual {v1, p0}, Lqkt;->a(Lqge;)V

    .line 868
    .line 869
    .line 870
    invoke-virtual {v1, v3, p0}, Lqkt;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 871
    .line 872
    .line 873
    new-instance p0, Ljiq;

    .line 874
    .line 875
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 876
    .line 877
    .line 878
    invoke-virtual {v1, v2, p0}, Lqkt;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 879
    .line 880
    .line 881
    new-instance p0, Lqkv;

    .line 882
    .line 883
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 884
    .line 885
    .line 886
    return-object p0

    .line 887
    :pswitch_e
    const-class p0, Ljil;

    .line 888
    .line 889
    sget-object p1, Lqku;->b:Lqku;

    .line 890
    .line 891
    new-instance v0, Lqkt;

    .line 892
    .line 893
    const/16 v2, 0x3f

    .line 894
    .line 895
    invoke-direct {v0, v2, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 896
    .line 897
    .line 898
    sget-object p0, Lqkq;->a:Lxhg;

    .line 899
    .line 900
    new-instance p0, Lqkn;

    .line 901
    .line 902
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 903
    .line 904
    .line 905
    sget-object p1, Lojp;->c:Lomh;

    .line 906
    .line 907
    invoke-virtual {p0, p1}, Lqkn;->j(Lomh;)V

    .line 908
    .line 909
    .line 910
    new-array p1, v7, [Lqpc;

    .line 911
    .line 912
    sget-object v2, Lmvj;->a:Lqpc;

    .line 913
    .line 914
    aput-object v2, p1, v8

    .line 915
    .line 916
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 917
    .line 918
    .line 919
    new-instance v2, Lqkp;

    .line 920
    .line 921
    filled-new-array {v1}, [Ljava/lang/String;

    .line 922
    .line 923
    .line 924
    move-result-object v4

    .line 925
    const/4 v6, 0x0

    .line 926
    const/4 v7, 0x0

    .line 927
    const/4 v3, 0x0

    .line 928
    const/4 v5, 0x0

    .line 929
    invoke-direct/range {v2 .. v7}, Lqkp;-><init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 930
    .line 931
    .line 932
    invoke-virtual {p0, v2}, Lqkn;->d(Lqkp;)V

    .line 933
    .line 934
    .line 935
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 936
    .line 937
    new-instance p0, Lqkv;

    .line 938
    .line 939
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 940
    .line 941
    .line 942
    return-object p0

    .line 943
    :pswitch_f
    sget-object p0, Lqkq;->a:Lxhg;

    .line 944
    .line 945
    new-instance p0, Lqkn;

    .line 946
    .line 947
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 948
    .line 949
    .line 950
    new-array p1, v4, [Lqpc;

    .line 951
    .line 952
    sget-object v0, Lpmd;->b:Lqpc;

    .line 953
    .line 954
    aput-object v0, p1, v8

    .line 955
    .line 956
    sget-object v0, Lskh;->b:Lqpc;

    .line 957
    .line 958
    aput-object v0, p1, v7

    .line 959
    .line 960
    sget-object v0, Lrjp;->a:Lrjp;

    .line 961
    .line 962
    aput-object v0, p1, v6

    .line 963
    .line 964
    sget-object v0, Lpiy;->a:Lpiy;

    .line 965
    .line 966
    aput-object v0, p1, v5

    .line 967
    .line 968
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 969
    .line 970
    .line 971
    sget-object p1, Ljic;->a:Lomh;

    .line 972
    .line 973
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 974
    .line 975
    .line 976
    sget-object p1, Ljic;->c:Lona;

    .line 977
    .line 978
    new-instance v0, Lhff;

    .line 979
    .line 980
    invoke-direct {v0, v4}, Lhff;-><init>(I)V

    .line 981
    .line 982
    .line 983
    invoke-virtual {p0, p1, v0}, Lqkn;->c(Lomh;Loms;)V

    .line 984
    .line 985
    .line 986
    sget-object p1, Lojp;->b:Lomh;

    .line 987
    .line 988
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 989
    .line 990
    .line 991
    move-result-object p1

    .line 992
    check-cast p1, Ljava/lang/Long;

    .line 993
    .line 994
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 995
    .line 996
    .line 997
    move-result-wide v0

    .line 998
    iput-wide v0, p0, Lqkn;->f:J

    .line 999
    .line 1000
    sget-object p1, Lojp;->c:Lomh;

    .line 1001
    .line 1002
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 1003
    .line 1004
    .line 1005
    new-instance v0, Lqkp;

    .line 1006
    .line 1007
    sget-object v1, Ljic;->b:Lomh;

    .line 1008
    .line 1009
    const/4 v4, 0x0

    .line 1010
    const/4 v5, 0x0

    .line 1011
    const/4 v2, 0x0

    .line 1012
    const/4 v3, 0x0

    .line 1013
    invoke-direct/range {v0 .. v5}, Lqkp;-><init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 1014
    .line 1015
    .line 1016
    invoke-virtual {p0, v0}, Lqkn;->d(Lqkp;)V

    .line 1017
    .line 1018
    .line 1019
    const-class p1, Ljih;

    .line 1020
    .line 1021
    const-class v0, Ljid;

    .line 1022
    .line 1023
    sget-object v1, Lqku;->c:Lqku;

    .line 1024
    .line 1025
    new-instance v2, Lqkt;

    .line 1026
    .line 1027
    const/16 v3, 0x17f

    .line 1028
    .line 1029
    invoke-direct {v2, v3, p1, v0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 1030
    .line 1031
    .line 1032
    iput-object p0, v2, Lqkt;->f:Lqkn;

    .line 1033
    .line 1034
    new-instance p0, Lqkv;

    .line 1035
    .line 1036
    invoke-direct {p0, v2}, Lqkv;-><init>(Lqkt;)V

    .line 1037
    .line 1038
    .line 1039
    return-object p0

    .line 1040
    :pswitch_10
    sget-object p0, Lqkq;->a:Lxhg;

    .line 1041
    .line 1042
    new-instance p0, Lqkn;

    .line 1043
    .line 1044
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 1045
    .line 1046
    .line 1047
    new-array p1, v4, [Lqpc;

    .line 1048
    .line 1049
    sget-object v0, Lpmd;->b:Lqpc;

    .line 1050
    .line 1051
    aput-object v0, p1, v8

    .line 1052
    .line 1053
    sget-object v0, Lrjp;->a:Lrjp;

    .line 1054
    .line 1055
    aput-object v0, p1, v7

    .line 1056
    .line 1057
    sget-object v0, Lpiy;->a:Lpiy;

    .line 1058
    .line 1059
    aput-object v0, p1, v6

    .line 1060
    .line 1061
    sget-object v0, Lrjb;->a:Lqpc;

    .line 1062
    .line 1063
    aput-object v0, p1, v5

    .line 1064
    .line 1065
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 1066
    .line 1067
    .line 1068
    sget-object p1, Lojp;->b:Lomh;

    .line 1069
    .line 1070
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 1071
    .line 1072
    .line 1073
    move-result-object p1

    .line 1074
    check-cast p1, Ljava/lang/Long;

    .line 1075
    .line 1076
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 1077
    .line 1078
    .line 1079
    move-result-wide v0

    .line 1080
    iput-wide v0, p0, Lqkn;->f:J

    .line 1081
    .line 1082
    sget-object p1, Lojp;->c:Lomh;

    .line 1083
    .line 1084
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 1085
    .line 1086
    .line 1087
    new-instance v4, Lqkp;

    .line 1088
    .line 1089
    sget-object v5, Ljhn;->a:Lomh;

    .line 1090
    .line 1091
    const/4 v8, 0x0

    .line 1092
    const/4 v9, 0x0

    .line 1093
    const/4 v6, 0x0

    .line 1094
    const/4 v7, 0x0

    .line 1095
    invoke-direct/range {v4 .. v9}, Lqkp;-><init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 1096
    .line 1097
    .line 1098
    invoke-virtual {p0, v4}, Lqkn;->d(Lqkp;)V

    .line 1099
    .line 1100
    .line 1101
    const-class p1, Lcom/google/android/apps/inputmethod/libs/expression/extension/IEmojiKitchenBrowseExtension;

    .line 1102
    .line 1103
    const-class v0, Ljhd;

    .line 1104
    .line 1105
    sget-object v1, Lqku;->a:Lqku;

    .line 1106
    .line 1107
    new-instance v2, Lqkt;

    .line 1108
    .line 1109
    const/16 v4, 0x3a

    .line 1110
    .line 1111
    invoke-direct {v2, v4, p1, v0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 1112
    .line 1113
    .line 1114
    iput-object p0, v2, Lqkt;->f:Lqkn;

    .line 1115
    .line 1116
    sget-object p0, Lhab;->f:Lqge;

    .line 1117
    .line 1118
    invoke-virtual {v2, p0}, Lqkt;->a(Lqge;)V

    .line 1119
    .line 1120
    .line 1121
    invoke-virtual {v2, v3, p0}, Lqkt;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1122
    .line 1123
    .line 1124
    new-instance p0, Lqkv;

    .line 1125
    .line 1126
    invoke-direct {p0, v2}, Lqkv;-><init>(Lqkt;)V

    .line 1127
    .line 1128
    .line 1129
    return-object p0

    .line 1130
    :pswitch_11
    sget-object p0, Lqkq;->a:Lxhg;

    .line 1131
    .line 1132
    new-instance p0, Lqkn;

    .line 1133
    .line 1134
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 1135
    .line 1136
    .line 1137
    new-array p1, v7, [Ljava/lang/Class;

    .line 1138
    .line 1139
    const-class v0, Ljdx;

    .line 1140
    .line 1141
    aput-object v0, p1, v8

    .line 1142
    .line 1143
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 1144
    .line 1145
    .line 1146
    new-array p1, v7, [Lqpc;

    .line 1147
    .line 1148
    sget-object v0, Lpmd;->b:Lqpc;

    .line 1149
    .line 1150
    aput-object v0, p1, v8

    .line 1151
    .line 1152
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 1153
    .line 1154
    .line 1155
    sget-object p1, Lojp;->c:Lomh;

    .line 1156
    .line 1157
    invoke-virtual {p0, p1}, Lqkn;->j(Lomh;)V

    .line 1158
    .line 1159
    .line 1160
    const-class p1, Lcom/google/android/apps/inputmethod/libs/expression/extension/IEmojiSearchExtension;

    .line 1161
    .line 1162
    const-class v0, Ljhc;

    .line 1163
    .line 1164
    sget-object v1, Lqku;->b:Lqku;

    .line 1165
    .line 1166
    new-instance v4, Lqkt;

    .line 1167
    .line 1168
    const/16 v5, 0x3c

    .line 1169
    .line 1170
    invoke-direct {v4, v5, p1, v0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 1171
    .line 1172
    .line 1173
    iput-object p0, v4, Lqkt;->f:Lqkn;

    .line 1174
    .line 1175
    sget-object p0, Lqge;->e:Lqge;

    .line 1176
    .line 1177
    invoke-virtual {v4, p0}, Lqkt;->a(Lqge;)V

    .line 1178
    .line 1179
    .line 1180
    sget-object p1, Lhab;->b:Lqge;

    .line 1181
    .line 1182
    invoke-virtual {v4, p1}, Lqkt;->a(Lqge;)V

    .line 1183
    .line 1184
    .line 1185
    invoke-virtual {v4, v3, p0}, Lqkt;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1186
    .line 1187
    .line 1188
    new-instance p0, Ljes;

    .line 1189
    .line 1190
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 1191
    .line 1192
    .line 1193
    invoke-virtual {v4, v2, p0}, Lqkt;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1194
    .line 1195
    .line 1196
    new-instance p0, Lqkv;

    .line 1197
    .line 1198
    invoke-direct {p0, v4}, Lqkv;-><init>(Lqkt;)V

    .line 1199
    .line 1200
    .line 1201
    return-object p0

    .line 1202
    :pswitch_12
    sget-object p0, Lqkq;->a:Lxhg;

    .line 1203
    .line 1204
    new-instance p0, Lqkn;

    .line 1205
    .line 1206
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 1207
    .line 1208
    .line 1209
    new-array p1, v5, [Lqpc;

    .line 1210
    .line 1211
    sget-object v0, Lpmd;->b:Lqpc;

    .line 1212
    .line 1213
    aput-object v0, p1, v8

    .line 1214
    .line 1215
    sget-object v0, Lrjp;->a:Lrjp;

    .line 1216
    .line 1217
    aput-object v0, p1, v7

    .line 1218
    .line 1219
    sget-object v0, Lpiy;->a:Lpiy;

    .line 1220
    .line 1221
    aput-object v0, p1, v6

    .line 1222
    .line 1223
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 1224
    .line 1225
    .line 1226
    sget-object p1, Lojp;->f:Lomh;

    .line 1227
    .line 1228
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 1229
    .line 1230
    .line 1231
    sget-object p1, Lojp;->b:Lomh;

    .line 1232
    .line 1233
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 1234
    .line 1235
    .line 1236
    move-result-object p1

    .line 1237
    check-cast p1, Ljava/lang/Long;

    .line 1238
    .line 1239
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 1240
    .line 1241
    .line 1242
    move-result-wide v0

    .line 1243
    iput-wide v0, p0, Lqkn;->f:J

    .line 1244
    .line 1245
    sget-object p1, Lojp;->c:Lomh;

    .line 1246
    .line 1247
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 1248
    .line 1249
    .line 1250
    const-class p1, Ljeo;

    .line 1251
    .line 1252
    const-class v0, Ljek;

    .line 1253
    .line 1254
    sget-object v1, Lqku;->c:Lqku;

    .line 1255
    .line 1256
    new-instance v2, Lqkt;

    .line 1257
    .line 1258
    const/16 v3, 0x14a

    .line 1259
    .line 1260
    invoke-direct {v2, v3, p1, v0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 1261
    .line 1262
    .line 1263
    iput-object p0, v2, Lqkt;->f:Lqkn;

    .line 1264
    .line 1265
    new-instance p0, Lqkv;

    .line 1266
    .line 1267
    invoke-direct {p0, v2}, Lqkv;-><init>(Lqkt;)V

    .line 1268
    .line 1269
    .line 1270
    goto :goto_0

    .line 1271
    :pswitch_13
    sget-object p0, Lqkq;->a:Lxhg;

    .line 1272
    .line 1273
    new-instance p0, Lqkn;

    .line 1274
    .line 1275
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 1276
    .line 1277
    .line 1278
    new-array p1, v4, [Lqpc;

    .line 1279
    .line 1280
    sget-object v0, Lpmd;->b:Lqpc;

    .line 1281
    .line 1282
    aput-object v0, p1, v8

    .line 1283
    .line 1284
    sget-object v0, Lskh;->b:Lqpc;

    .line 1285
    .line 1286
    aput-object v0, p1, v7

    .line 1287
    .line 1288
    sget-object v0, Lrjp;->a:Lrjp;

    .line 1289
    .line 1290
    aput-object v0, p1, v6

    .line 1291
    .line 1292
    sget-object v0, Lpiy;->a:Lpiy;

    .line 1293
    .line 1294
    aput-object v0, p1, v5

    .line 1295
    .line 1296
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 1297
    .line 1298
    .line 1299
    sget-object p1, Ljfz;->a:Lomh;

    .line 1300
    .line 1301
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 1302
    .line 1303
    .line 1304
    sget-object p1, Ljfz;->c:Lona;

    .line 1305
    .line 1306
    new-instance v0, Lhff;

    .line 1307
    .line 1308
    invoke-direct {v0, v5}, Lhff;-><init>(I)V

    .line 1309
    .line 1310
    .line 1311
    invoke-virtual {p0, p1, v0}, Lqkn;->c(Lomh;Loms;)V

    .line 1312
    .line 1313
    .line 1314
    sget-object p1, Lojp;->c:Lomh;

    .line 1315
    .line 1316
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 1317
    .line 1318
    .line 1319
    sget-object p1, Lojp;->b:Lomh;

    .line 1320
    .line 1321
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 1322
    .line 1323
    .line 1324
    move-result-object p1

    .line 1325
    check-cast p1, Ljava/lang/Long;

    .line 1326
    .line 1327
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 1328
    .line 1329
    .line 1330
    move-result-wide v0

    .line 1331
    iput-wide v0, p0, Lqkn;->f:J

    .line 1332
    .line 1333
    new-instance v0, Lqkp;

    .line 1334
    .line 1335
    sget-object v1, Ljfz;->b:Lomh;

    .line 1336
    .line 1337
    const/4 v4, 0x0

    .line 1338
    const/4 v5, 0x0

    .line 1339
    const/4 v2, 0x0

    .line 1340
    const/4 v3, 0x0

    .line 1341
    invoke-direct/range {v0 .. v5}, Lqkp;-><init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 1342
    .line 1343
    .line 1344
    invoke-virtual {p0, v0}, Lqkn;->d(Lqkp;)V

    .line 1345
    .line 1346
    .line 1347
    const-class p1, Ljfv;

    .line 1348
    .line 1349
    const-class v0, Ljgd;

    .line 1350
    .line 1351
    sget-object v1, Lqku;->c:Lqku;

    .line 1352
    .line 1353
    new-instance v2, Lqkt;

    .line 1354
    .line 1355
    const/16 v3, 0x173

    .line 1356
    .line 1357
    invoke-direct {v2, v3, p1, v0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 1358
    .line 1359
    .line 1360
    iput-object p0, v2, Lqkt;->f:Lqkn;

    .line 1361
    .line 1362
    new-instance p0, Lqkv;

    .line 1363
    .line 1364
    invoke-direct {p0, v2}, Lqkv;-><init>(Lqkt;)V

    .line 1365
    .line 1366
    .line 1367
    :goto_0
    return-object p0

    .line 1368
    nop

    .line 1369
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
