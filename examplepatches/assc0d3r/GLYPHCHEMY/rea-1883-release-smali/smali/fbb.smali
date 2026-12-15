.class public final Lfbb;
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
    iput p1, p0, Lfbb;->$cid:I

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
    .locals 2

    .line 1
    iget p0, p0, Lfbb;->$cid:I

    .line 2
    .line 3
    packed-switch p0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    new-instance p0, Lfzz;

    .line 7
    .line 8
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-direct {p0, p1}, Lfzz;-><init>(Landroid/content/Context;)V

    .line 13
    .line 14
    .line 15
    return-object p0

    .line 16
    :pswitch_0
    new-instance p0, Lfyk;

    .line 17
    .line 18
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    invoke-direct {p0, p1}, Lfyk;-><init>(Lqhw;)V

    .line 23
    .line 24
    .line 25
    return-object p0

    .line 26
    :pswitch_1
    new-instance p0, Lfxb;

    .line 27
    .line 28
    invoke-direct {p0}, Lfxb;-><init>()V

    .line 29
    .line 30
    .line 31
    return-object p0

    .line 32
    :pswitch_2
    new-instance p0, Lfuu;

    .line 33
    .line 34
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    invoke-direct {p0, v0, p1}, Lfuu;-><init>(Landroid/content/Context;Lqhw;)V

    .line 43
    .line 44
    .line 45
    return-object p0

    .line 46
    :pswitch_3
    new-instance p0, Lfuq;

    .line 47
    .line 48
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    iget-object v1, v1, Lnqa;->b:Lycf;

    .line 61
    .line 62
    invoke-direct {p0, v0, p1, v1}, Lfuq;-><init>(Landroid/content/Context;Lqhw;Ljava/util/concurrent/Executor;)V

    .line 63
    .line 64
    .line 65
    return-object p0

    .line 66
    :pswitch_4
    new-instance p0, Lfuo;

    .line 67
    .line 68
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 69
    .line 70
    .line 71
    move-result-object p1

    .line 72
    invoke-direct {p0, p1}, Lfuo;-><init>(Landroid/content/Context;)V

    .line 73
    .line 74
    .line 75
    return-object p0

    .line 76
    :pswitch_5
    new-instance p0, Lfub;

    .line 77
    .line 78
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    invoke-direct {p0, p1}, Lfub;-><init>(Lqhw;)V

    .line 83
    .line 84
    .line 85
    return-object p0

    .line 86
    :pswitch_6
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    const-class p1, Lfsq;

    .line 91
    .line 92
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    check-cast p0, Lfsq;

    .line 97
    .line 98
    invoke-interface {p0}, Lfsq;->g()Lfsp;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    return-object p0

    .line 103
    :pswitch_7
    new-instance p0, Lfse;

    .line 104
    .line 105
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 106
    .line 107
    .line 108
    move-result-object p1

    .line 109
    invoke-direct {p0, p1}, Lfse;-><init>(Landroid/content/Context;)V

    .line 110
    .line 111
    .line 112
    return-object p0

    .line 113
    :pswitch_8
    new-instance p0, Lfrt;

    .line 114
    .line 115
    invoke-direct {p0}, Lfrt;-><init>()V

    .line 116
    .line 117
    .line 118
    goto :goto_0

    .line 119
    :pswitch_9
    new-instance p0, Lfpk;

    .line 120
    .line 121
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 122
    .line 123
    .line 124
    goto :goto_0

    .line 125
    :pswitch_a
    new-instance p0, Lfph;

    .line 126
    .line 127
    invoke-direct {p0}, Lfph;-><init>()V

    .line 128
    .line 129
    .line 130
    goto :goto_0

    .line 131
    :pswitch_b
    new-instance p0, Lfox;

    .line 132
    .line 133
    invoke-direct {p0, p1}, Lfox;-><init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)V

    .line 134
    .line 135
    .line 136
    goto :goto_0

    .line 137
    :pswitch_c
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 138
    .line 139
    .line 140
    move-result-object p0

    .line 141
    const-class p1, Lfoq;

    .line 142
    .line 143
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object p0

    .line 147
    check-cast p0, Lfoq;

    .line 148
    .line 149
    invoke-interface {p0}, Lfoq;->f()Lfop;

    .line 150
    .line 151
    .line 152
    move-result-object p0

    .line 153
    goto :goto_0

    .line 154
    :pswitch_d
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 155
    .line 156
    .line 157
    move-result-object p0

    .line 158
    const-class p1, Lfom;

    .line 159
    .line 160
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 161
    .line 162
    .line 163
    move-result-object p0

    .line 164
    check-cast p0, Lfom;

    .line 165
    .line 166
    invoke-interface {p0}, Lfom;->e()Lfol;

    .line 167
    .line 168
    .line 169
    move-result-object p0

    .line 170
    goto :goto_0

    .line 171
    :pswitch_e
    new-instance p0, Lfkl;

    .line 172
    .line 173
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 174
    .line 175
    .line 176
    goto :goto_0

    .line 177
    :pswitch_f
    new-instance p0, Lfhq;

    .line 178
    .line 179
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 180
    .line 181
    .line 182
    move-result-object v0

    .line 183
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 184
    .line 185
    .line 186
    move-result-object p1

    .line 187
    invoke-direct {p0, v0, p1}, Lfhq;-><init>(Landroid/content/Context;Lqhw;)V

    .line 188
    .line 189
    .line 190
    goto :goto_0

    .line 191
    :pswitch_10
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 192
    .line 193
    .line 194
    move-result-object p0

    .line 195
    const-class p1, Lffs;

    .line 196
    .line 197
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    check-cast p0, Lffs;

    .line 202
    .line 203
    invoke-interface {p0}, Lffs;->c()Lffr;

    .line 204
    .line 205
    .line 206
    move-result-object p0

    .line 207
    goto :goto_0

    .line 208
    :pswitch_11
    new-instance p0, Lfeb;

    .line 209
    .line 210
    invoke-direct {p0}, Lfeb;-><init>()V

    .line 211
    .line 212
    .line 213
    goto :goto_0

    .line 214
    :pswitch_12
    new-instance p0, Levi;

    .line 215
    .line 216
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 217
    .line 218
    .line 219
    move-result-object p1

    .line 220
    invoke-direct {p0, p1}, Levi;-><init>(Landroid/content/Context;)V

    .line 221
    .line 222
    .line 223
    goto :goto_0

    .line 224
    :pswitch_13
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 225
    .line 226
    .line 227
    move-result-object p0

    .line 228
    const-class p1, Lfbf;

    .line 229
    .line 230
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 231
    .line 232
    .line 233
    move-result-object p0

    .line 234
    check-cast p0, Lfbf;

    .line 235
    .line 236
    invoke-interface {p0}, Lfbf;->b()Lfbe;

    .line 237
    .line 238
    .line 239
    move-result-object p0

    .line 240
    :goto_0
    return-object p0

    .line 241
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
    iget p0, p0, Lfbb;->$cid:I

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
    const-class p0, Lfzz;

    .line 11
    .line 12
    sget-object p1, Lqku;->b:Lqku;

    .line 13
    .line 14
    new-instance v0, Lqkt;

    .line 15
    .line 16
    const/16 v1, 0x82

    .line 17
    .line 18
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 19
    .line 20
    .line 21
    new-instance p0, Lqkv;

    .line 22
    .line 23
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 24
    .line 25
    .line 26
    return-object p0

    .line 27
    :pswitch_0
    const-class p0, Lfyk;

    .line 28
    .line 29
    sget-object p1, Lqku;->b:Lqku;

    .line 30
    .line 31
    new-instance v0, Lqkt;

    .line 32
    .line 33
    const/16 v4, 0x20

    .line 34
    .line 35
    invoke-direct {v0, v4, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 36
    .line 37
    .line 38
    sget-object p0, Lqkq;->a:Lxhg;

    .line 39
    .line 40
    new-instance p0, Lqkn;

    .line 41
    .line 42
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 43
    .line 44
    .line 45
    new-array p1, v1, [Lqpc;

    .line 46
    .line 47
    sget-object v1, Lpmd;->b:Lqpc;

    .line 48
    .line 49
    aput-object v1, p1, v2

    .line 50
    .line 51
    sget-object v1, Lrjb;->a:Lqpc;

    .line 52
    .line 53
    aput-object v1, p1, v3

    .line 54
    .line 55
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 56
    .line 57
    .line 58
    sget-object p1, Lfyl;->a:Lomh;

    .line 59
    .line 60
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 61
    .line 62
    .line 63
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 64
    .line 65
    new-instance p0, Lqkv;

    .line 66
    .line 67
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 68
    .line 69
    .line 70
    return-object p0

    .line 71
    :pswitch_1
    const-class p0, Lfxb;

    .line 72
    .line 73
    sget-object p1, Lqku;->c:Lqku;

    .line 74
    .line 75
    new-instance v0, Lqkt;

    .line 76
    .line 77
    const/16 v4, 0x1d

    .line 78
    .line 79
    invoke-direct {v0, v4, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 80
    .line 81
    .line 82
    sget-object p0, Lqkq;->a:Lxhg;

    .line 83
    .line 84
    new-instance p0, Lqkn;

    .line 85
    .line 86
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 87
    .line 88
    .line 89
    new-array p1, v1, [Lqpc;

    .line 90
    .line 91
    sget-object v1, Lpmd;->c:Lqpc;

    .line 92
    .line 93
    aput-object v1, p1, v2

    .line 94
    .line 95
    sget-object v1, Lrjp;->a:Lrjp;

    .line 96
    .line 97
    aput-object v1, p1, v3

    .line 98
    .line 99
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 100
    .line 101
    .line 102
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 103
    .line 104
    new-instance p0, Lqkv;

    .line 105
    .line 106
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 107
    .line 108
    .line 109
    return-object p0

    .line 110
    :pswitch_2
    const-class p0, Lfuu;

    .line 111
    .line 112
    sget-object p1, Lqku;->c:Lqku;

    .line 113
    .line 114
    new-instance v4, Lqkt;

    .line 115
    .line 116
    const/16 v5, 0x14b

    .line 117
    .line 118
    invoke-direct {v4, v5, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 119
    .line 120
    .line 121
    sget-object p0, Lqkq;->a:Lxhg;

    .line 122
    .line 123
    new-instance p0, Lqkn;

    .line 124
    .line 125
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 126
    .line 127
    .line 128
    new-array p1, v0, [Lqpc;

    .line 129
    .line 130
    sget-object v0, Lpmd;->b:Lqpc;

    .line 131
    .line 132
    aput-object v0, p1, v2

    .line 133
    .line 134
    sget-object v0, Lrjb;->a:Lqpc;

    .line 135
    .line 136
    aput-object v0, p1, v3

    .line 137
    .line 138
    sget-object v0, Lrjp;->a:Lrjp;

    .line 139
    .line 140
    aput-object v0, p1, v1

    .line 141
    .line 142
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 143
    .line 144
    .line 145
    new-instance p1, Lfuv;

    .line 146
    .line 147
    invoke-direct {p1, v2}, Lfuv;-><init>(I)V

    .line 148
    .line 149
    .line 150
    const-string v0, "disable_contact_notice"

    .line 151
    .line 152
    invoke-virtual {p0, v0, p1}, Lqkn;->e(Ljava/lang/String;Ljava/util/function/BiPredicate;)V

    .line 153
    .line 154
    .line 155
    iput-object p0, v4, Lqkt;->f:Lqkn;

    .line 156
    .line 157
    new-instance p0, Lqkv;

    .line 158
    .line 159
    invoke-direct {p0, v4}, Lqkv;-><init>(Lqkt;)V

    .line 160
    .line 161
    .line 162
    return-object p0

    .line 163
    :pswitch_3
    const-class p0, Lfuq;

    .line 164
    .line 165
    sget-object p1, Lqku;->b:Lqku;

    .line 166
    .line 167
    new-instance v0, Lqkt;

    .line 168
    .line 169
    const/16 v1, 0x1a

    .line 170
    .line 171
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 172
    .line 173
    .line 174
    sget-object p0, Lqkq;->a:Lxhg;

    .line 175
    .line 176
    new-instance p0, Lqkn;

    .line 177
    .line 178
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 179
    .line 180
    .line 181
    sget-object p1, Lipj;->t:Lomh;

    .line 182
    .line 183
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 184
    .line 185
    .line 186
    new-instance p1, Lfuv;

    .line 187
    .line 188
    invoke-direct {p1, v3}, Lfuv;-><init>(I)V

    .line 189
    .line 190
    .line 191
    const-string v1, "disable_contact_promo_extension"

    .line 192
    .line 193
    invoke-virtual {p0, v1, p1}, Lqkn;->e(Ljava/lang/String;Ljava/util/function/BiPredicate;)V

    .line 194
    .line 195
    .line 196
    new-array p1, v3, [Ljava/lang/Class;

    .line 197
    .line 198
    const-class v1, Liph;

    .line 199
    .line 200
    aput-object v1, p1, v2

    .line 201
    .line 202
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 203
    .line 204
    .line 205
    new-array p1, v3, [Lqpc;

    .line 206
    .line 207
    sget-object v1, Lpmd;->c:Lqpc;

    .line 208
    .line 209
    aput-object v1, p1, v2

    .line 210
    .line 211
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 212
    .line 213
    .line 214
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 215
    .line 216
    new-instance p0, Lqkv;

    .line 217
    .line 218
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 219
    .line 220
    .line 221
    return-object p0

    .line 222
    :pswitch_4
    const-class p0, Lfuo;

    .line 223
    .line 224
    sget-object p1, Lqku;->b:Lqku;

    .line 225
    .line 226
    new-instance v0, Lqkt;

    .line 227
    .line 228
    const/16 v1, 0x112

    .line 229
    .line 230
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 231
    .line 232
    .line 233
    sget-object p0, Lqkq;->a:Lxhg;

    .line 234
    .line 235
    new-instance p0, Lqkn;

    .line 236
    .line 237
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 238
    .line 239
    .line 240
    new-array p1, v3, [Ljava/lang/Class;

    .line 241
    .line 242
    const-class v1, Lfth;

    .line 243
    .line 244
    aput-object v1, p1, v2

    .line 245
    .line 246
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 247
    .line 248
    .line 249
    sget-object p1, Lkbm;->c:Lomh;

    .line 250
    .line 251
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 252
    .line 253
    .line 254
    sget-object p1, Lrhi;->c:Lomh;

    .line 255
    .line 256
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 257
    .line 258
    .line 259
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 260
    .line 261
    new-instance p0, Lqkv;

    .line 262
    .line 263
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 264
    .line 265
    .line 266
    return-object p0

    .line 267
    :pswitch_5
    const-class p0, Lfub;

    .line 268
    .line 269
    sget-object p1, Lqku;->b:Lqku;

    .line 270
    .line 271
    new-instance v0, Lqkt;

    .line 272
    .line 273
    const/16 v1, 0xa4

    .line 274
    .line 275
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 276
    .line 277
    .line 278
    sget-object p0, Lqkq;->a:Lxhg;

    .line 279
    .line 280
    new-instance p0, Lqkn;

    .line 281
    .line 282
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 283
    .line 284
    .line 285
    new-array p1, v3, [Ljava/lang/Class;

    .line 286
    .line 287
    const-class v1, Lfth;

    .line 288
    .line 289
    aput-object v1, p1, v2

    .line 290
    .line 291
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 292
    .line 293
    .line 294
    const/16 p1, 0x21

    .line 295
    .line 296
    iput p1, p0, Lqkn;->d:I

    .line 297
    .line 298
    sget-object p1, Lfub;->c:Lomh;

    .line 299
    .line 300
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 301
    .line 302
    .line 303
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 304
    .line 305
    new-instance p0, Lqkv;

    .line 306
    .line 307
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 308
    .line 309
    .line 310
    return-object p0

    .line 311
    :pswitch_6
    sget-object p0, Lqkq;->a:Lxhg;

    .line 312
    .line 313
    new-instance p0, Lqkn;

    .line 314
    .line 315
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 316
    .line 317
    .line 318
    new-array p1, v3, [Ljava/lang/Class;

    .line 319
    .line 320
    const-class v4, Lfru;

    .line 321
    .line 322
    aput-object v4, p1, v2

    .line 323
    .line 324
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 325
    .line 326
    .line 327
    sget-object p1, Lftu;->a:Lomh;

    .line 328
    .line 329
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 330
    .line 331
    .line 332
    new-array p1, v0, [Lqpc;

    .line 333
    .line 334
    sget-object v0, Lpmd;->b:Lqpc;

    .line 335
    .line 336
    aput-object v0, p1, v2

    .line 337
    .line 338
    sget-object v0, Lrjp;->a:Lrjp;

    .line 339
    .line 340
    aput-object v0, p1, v3

    .line 341
    .line 342
    sget-object v0, Lrjb;->a:Lqpc;

    .line 343
    .line 344
    aput-object v0, p1, v1

    .line 345
    .line 346
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 347
    .line 348
    .line 349
    const-class p1, Lfth;

    .line 350
    .line 351
    const-class v0, Lfsp;

    .line 352
    .line 353
    sget-object v1, Lqku;->b:Lqku;

    .line 354
    .line 355
    new-instance v2, Lqkt;

    .line 356
    .line 357
    const/16 v3, 0x16

    .line 358
    .line 359
    invoke-direct {v2, v3, p1, v0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 360
    .line 361
    .line 362
    iput-object p0, v2, Lqkt;->f:Lqkn;

    .line 363
    .line 364
    sget-object p0, Lftv;->a:Lqge;

    .line 365
    .line 366
    invoke-virtual {v2, p0}, Lqkt;->a(Lqge;)V

    .line 367
    .line 368
    .line 369
    sget-object p0, Lftv;->b:Lqge;

    .line 370
    .line 371
    invoke-virtual {v2, p0}, Lqkt;->a(Lqge;)V

    .line 372
    .line 373
    .line 374
    new-instance p0, Lqkv;

    .line 375
    .line 376
    invoke-direct {p0, v2}, Lqkv;-><init>(Lqkt;)V

    .line 377
    .line 378
    .line 379
    return-object p0

    .line 380
    :pswitch_7
    const-class p0, Lfse;

    .line 381
    .line 382
    sget-object p1, Lqku;->a:Lqku;

    .line 383
    .line 384
    new-instance v0, Lqkt;

    .line 385
    .line 386
    const/16 v1, 0x15

    .line 387
    .line 388
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 389
    .line 390
    .line 391
    sget-object p0, Lqkq;->a:Lxhg;

    .line 392
    .line 393
    new-instance p0, Lqkn;

    .line 394
    .line 395
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 396
    .line 397
    .line 398
    new-array p1, v3, [Lqpc;

    .line 399
    .line 400
    sget-object v1, Lnfk;->b:Lnfj;

    .line 401
    .line 402
    aput-object v1, p1, v2

    .line 403
    .line 404
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 405
    .line 406
    .line 407
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 408
    .line 409
    new-instance p0, Lqkv;

    .line 410
    .line 411
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 412
    .line 413
    .line 414
    return-object p0

    .line 415
    :pswitch_8
    const-class p0, Lfru;

    .line 416
    .line 417
    const-class p1, Lfrt;

    .line 418
    .line 419
    sget-object v0, Lqku;->b:Lqku;

    .line 420
    .line 421
    new-instance v4, Lqkt;

    .line 422
    .line 423
    const/16 v5, 0x14

    .line 424
    .line 425
    invoke-direct {v4, v5, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 426
    .line 427
    .line 428
    sget-object p0, Lqkq;->a:Lxhg;

    .line 429
    .line 430
    new-instance p0, Lqkn;

    .line 431
    .line 432
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 433
    .line 434
    .line 435
    sget-object p1, Lftu;->a:Lomh;

    .line 436
    .line 437
    invoke-virtual {p0, p1}, Lqkn;->j(Lomh;)V

    .line 438
    .line 439
    .line 440
    new-array p1, v1, [Lqpc;

    .line 441
    .line 442
    sget-object v0, Lmvj;->a:Lqpc;

    .line 443
    .line 444
    aput-object v0, p1, v2

    .line 445
    .line 446
    sget-object v0, Lpiy;->a:Lpiy;

    .line 447
    .line 448
    aput-object v0, p1, v3

    .line 449
    .line 450
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 451
    .line 452
    .line 453
    iput-object p0, v4, Lqkt;->f:Lqkn;

    .line 454
    .line 455
    new-instance p0, Lqkv;

    .line 456
    .line 457
    invoke-direct {p0, v4}, Lqkv;-><init>(Lqkt;)V

    .line 458
    .line 459
    .line 460
    return-object p0

    .line 461
    :pswitch_9
    invoke-static {p1}, Lslh;->b(Landroid/content/Context;)Z

    .line 462
    .line 463
    .line 464
    move-result p0

    .line 465
    if-eqz p0, :cond_0

    .line 466
    .line 467
    sget-object p0, Lqku;->c:Lqku;

    .line 468
    .line 469
    goto :goto_0

    .line 470
    :cond_0
    sget-object p0, Lqku;->b:Lqku;

    .line 471
    .line 472
    :goto_0
    new-instance p1, Lqkt;

    .line 473
    .line 474
    const/16 v0, 0x11

    .line 475
    .line 476
    const-class v1, Lfpk;

    .line 477
    .line 478
    invoke-direct {p1, v0, v1, v1, p0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 479
    .line 480
    .line 481
    sget-object p0, Lqkq;->a:Lxhg;

    .line 482
    .line 483
    new-instance p0, Lqkn;

    .line 484
    .line 485
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 486
    .line 487
    .line 488
    new-instance v0, Lgdd;

    .line 489
    .line 490
    invoke-direct {v0, v3}, Lgdd;-><init>(I)V

    .line 491
    .line 492
    .line 493
    iput-object v0, p0, Lqkn;->n:Ljava/util/function/Predicate;

    .line 494
    .line 495
    new-array v0, v3, [Lqpc;

    .line 496
    .line 497
    sget-object v1, Lnfk;->a:Lqpc;

    .line 498
    .line 499
    aput-object v1, v0, v2

    .line 500
    .line 501
    invoke-virtual {p0, v0}, Lqkn;->h([Lqpc;)V

    .line 502
    .line 503
    .line 504
    iput-object p0, p1, Lqkt;->f:Lqkn;

    .line 505
    .line 506
    new-instance p0, Lqkv;

    .line 507
    .line 508
    invoke-direct {p0, p1}, Lqkv;-><init>(Lqkt;)V

    .line 509
    .line 510
    .line 511
    return-object p0

    .line 512
    :pswitch_a
    const-class p0, Lfpj;

    .line 513
    .line 514
    const-class p1, Lfph;

    .line 515
    .line 516
    sget-object v0, Lqku;->c:Lqku;

    .line 517
    .line 518
    new-instance v1, Lqkt;

    .line 519
    .line 520
    const/16 v4, 0x13f

    .line 521
    .line 522
    invoke-direct {v1, v4, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 523
    .line 524
    .line 525
    sget-object p0, Lqkq;->a:Lxhg;

    .line 526
    .line 527
    new-instance p0, Lqkn;

    .line 528
    .line 529
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 530
    .line 531
    .line 532
    new-array p1, v3, [Lqpc;

    .line 533
    .line 534
    sget-object v0, Lcom/google/android/libraries/inputmethod/nativelib/NativeLibHelper;->a:Lqpc;

    .line 535
    .line 536
    aput-object v0, p1, v2

    .line 537
    .line 538
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 539
    .line 540
    .line 541
    sget-object p1, Lfpi;->b:Lomh;

    .line 542
    .line 543
    new-instance v0, Lhff;

    .line 544
    .line 545
    invoke-direct {v0, v3}, Lhff;-><init>(I)V

    .line 546
    .line 547
    .line 548
    invoke-virtual {p0, p1, v0}, Lqkn;->c(Lomh;Loms;)V

    .line 549
    .line 550
    .line 551
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 552
    .line 553
    new-instance p0, Lqkv;

    .line 554
    .line 555
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 556
    .line 557
    .line 558
    return-object p0

    .line 559
    :pswitch_b
    const-class p0, Lfox;

    .line 560
    .line 561
    sget-object p1, Lqku;->b:Lqku;

    .line 562
    .line 563
    new-instance v0, Lqkt;

    .line 564
    .line 565
    const/16 v1, 0xa

    .line 566
    .line 567
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 568
    .line 569
    .line 570
    sget-object p0, Lqkq;->a:Lxhg;

    .line 571
    .line 572
    new-instance p0, Lqkn;

    .line 573
    .line 574
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 575
    .line 576
    .line 577
    new-array p1, v3, [Lqpc;

    .line 578
    .line 579
    sget-object v1, Lpmd;->c:Lqpc;

    .line 580
    .line 581
    aput-object v1, p1, v2

    .line 582
    .line 583
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 584
    .line 585
    .line 586
    sget-object p1, Lfou;->a:Lomh;

    .line 587
    .line 588
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 589
    .line 590
    .line 591
    new-instance v1, Lqkp;

    .line 592
    .line 593
    const/4 v5, 0x1

    .line 594
    const/4 v6, 0x0

    .line 595
    const/4 v2, 0x0

    .line 596
    const/4 v3, 0x0

    .line 597
    const-string v4, "morse_2"

    .line 598
    .line 599
    invoke-direct/range {v1 .. v6}, Lqkp;-><init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 600
    .line 601
    .line 602
    invoke-virtual {p0, v1}, Lqkn;->d(Lqkp;)V

    .line 603
    .line 604
    .line 605
    const/16 p1, 0x1f

    .line 606
    .line 607
    iput p1, p0, Lqkn;->d:I

    .line 608
    .line 609
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 610
    .line 611
    new-instance p0, Lqkv;

    .line 612
    .line 613
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 614
    .line 615
    .line 616
    return-object p0

    .line 617
    :pswitch_c
    const-class p0, Lfop;

    .line 618
    .line 619
    sget-object p1, Lqku;->b:Lqku;

    .line 620
    .line 621
    new-instance v0, Lqkt;

    .line 622
    .line 623
    const/16 v1, 0x140

    .line 624
    .line 625
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 626
    .line 627
    .line 628
    sget-object p0, Lqkq;->a:Lxhg;

    .line 629
    .line 630
    new-instance p0, Lqkn;

    .line 631
    .line 632
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 633
    .line 634
    .line 635
    new-array p1, v3, [Lqpc;

    .line 636
    .line 637
    sget-object v1, Lpmd;->c:Lqpc;

    .line 638
    .line 639
    aput-object v1, p1, v2

    .line 640
    .line 641
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 642
    .line 643
    .line 644
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 645
    .line 646
    new-instance p0, Lqkv;

    .line 647
    .line 648
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 649
    .line 650
    .line 651
    return-object p0

    .line 652
    :pswitch_d
    sget-object p0, Lqkq;->a:Lxhg;

    .line 653
    .line 654
    new-instance p0, Lqkn;

    .line 655
    .line 656
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 657
    .line 658
    .line 659
    new-array p1, v0, [Lqpc;

    .line 660
    .line 661
    sget-object v0, Lpmd;->c:Lqpc;

    .line 662
    .line 663
    aput-object v0, p1, v2

    .line 664
    .line 665
    sget-object v0, Lrjp;->a:Lrjp;

    .line 666
    .line 667
    aput-object v0, p1, v3

    .line 668
    .line 669
    sget-object v0, Lpiy;->a:Lpiy;

    .line 670
    .line 671
    aput-object v0, p1, v1

    .line 672
    .line 673
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 674
    .line 675
    .line 676
    sget-object p1, Lfof;->a:Lomh;

    .line 677
    .line 678
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 679
    .line 680
    .line 681
    new-instance v0, Lqkp;

    .line 682
    .line 683
    sget-object v1, Lfof;->e:Lomh;

    .line 684
    .line 685
    const/4 v4, 0x0

    .line 686
    const/4 v5, 0x0

    .line 687
    const/4 v2, 0x0

    .line 688
    const/4 v3, 0x0

    .line 689
    invoke-direct/range {v0 .. v5}, Lqkp;-><init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 690
    .line 691
    .line 692
    invoke-virtual {p0, v0}, Lqkn;->d(Lqkp;)V

    .line 693
    .line 694
    .line 695
    const-class p1, Lfoe;

    .line 696
    .line 697
    const-class v0, Lfol;

    .line 698
    .line 699
    sget-object v1, Lqku;->c:Lqku;

    .line 700
    .line 701
    new-instance v2, Lqkt;

    .line 702
    .line 703
    const/16 v3, 0x161

    .line 704
    .line 705
    invoke-direct {v2, v3, p1, v0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 706
    .line 707
    .line 708
    iput-object p0, v2, Lqkt;->f:Lqkn;

    .line 709
    .line 710
    new-instance p0, Lqkv;

    .line 711
    .line 712
    invoke-direct {p0, v2}, Lqkv;-><init>(Lqkt;)V

    .line 713
    .line 714
    .line 715
    return-object p0

    .line 716
    :pswitch_e
    const-class p0, Lfju;

    .line 717
    .line 718
    const-class v0, Lfkl;

    .line 719
    .line 720
    sget-object v1, Lqku;->d:Lqku;

    .line 721
    .line 722
    new-instance v4, Lqkt;

    .line 723
    .line 724
    const/16 v5, 0x183

    .line 725
    .line 726
    invoke-direct {v4, v5, p0, v0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 727
    .line 728
    .line 729
    sget-object p0, Lqkq;->a:Lxhg;

    .line 730
    .line 731
    new-instance p0, Lqkn;

    .line 732
    .line 733
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 734
    .line 735
    .line 736
    sget-object v0, Ltly;->a:Lomh;

    .line 737
    .line 738
    invoke-virtual {p0, v0}, Lqkn;->k(Lomh;)V

    .line 739
    .line 740
    .line 741
    sget-object v0, Lndf;->M:Lomh;

    .line 742
    .line 743
    const-wide/16 v5, 0x1

    .line 744
    .line 745
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 746
    .line 747
    .line 748
    move-result-object v1

    .line 749
    invoke-virtual {p0, v0, v1}, Lqkn;->i(Lomh;Ljava/lang/Object;)V

    .line 750
    .line 751
    .line 752
    const v0, 0x7f140956

    .line 753
    .line 754
    .line 755
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 756
    .line 757
    .line 758
    move-result-object p1

    .line 759
    invoke-virtual {p0, p1}, Lqkn;->f(Ljava/lang/String;)V

    .line 760
    .line 761
    .line 762
    new-array p1, v3, [Lqpc;

    .line 763
    .line 764
    sget-object v0, Lpmd;->c:Lqpc;

    .line 765
    .line 766
    aput-object v0, p1, v2

    .line 767
    .line 768
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 769
    .line 770
    .line 771
    iput-object p0, v4, Lqkt;->f:Lqkn;

    .line 772
    .line 773
    new-instance p0, Lqkv;

    .line 774
    .line 775
    invoke-direct {p0, v4}, Lqkv;-><init>(Lqkt;)V

    .line 776
    .line 777
    .line 778
    return-object p0

    .line 779
    :pswitch_f
    sget-object p0, Lqkq;->a:Lxhg;

    .line 780
    .line 781
    new-instance p0, Lqkn;

    .line 782
    .line 783
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 784
    .line 785
    .line 786
    sget-object p1, Ltly;->a:Lomh;

    .line 787
    .line 788
    invoke-virtual {p0, p1}, Lqkn;->j(Lomh;)V

    .line 789
    .line 790
    .line 791
    new-array p1, v1, [Lqpc;

    .line 792
    .line 793
    sget-object v0, Lpmd;->b:Lqpc;

    .line 794
    .line 795
    aput-object v0, p1, v2

    .line 796
    .line 797
    sget-object v0, Lmvj;->a:Lqpc;

    .line 798
    .line 799
    aput-object v0, p1, v3

    .line 800
    .line 801
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 802
    .line 803
    .line 804
    const-class p1, Lfhq;

    .line 805
    .line 806
    sget-object v0, Lqku;->b:Lqku;

    .line 807
    .line 808
    new-instance v1, Lqkt;

    .line 809
    .line 810
    const/16 v2, 0xef

    .line 811
    .line 812
    invoke-direct {v1, v2, p1, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 813
    .line 814
    .line 815
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 816
    .line 817
    new-instance p0, Lqkv;

    .line 818
    .line 819
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 820
    .line 821
    .line 822
    return-object p0

    .line 823
    :pswitch_10
    const-class p0, Lffr;

    .line 824
    .line 825
    sget-object p1, Lqku;->b:Lqku;

    .line 826
    .line 827
    new-instance v4, Lqkt;

    .line 828
    .line 829
    const/16 v5, 0x110

    .line 830
    .line 831
    invoke-direct {v4, v5, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 832
    .line 833
    .line 834
    sget-object p0, Lqkq;->a:Lxhg;

    .line 835
    .line 836
    new-instance p0, Lqkn;

    .line 837
    .line 838
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 839
    .line 840
    .line 841
    new-array p1, v0, [Lqpc;

    .line 842
    .line 843
    sget-object v0, Lrjp;->a:Lrjp;

    .line 844
    .line 845
    aput-object v0, p1, v2

    .line 846
    .line 847
    sget-object v0, Lpmd;->b:Lqpc;

    .line 848
    .line 849
    aput-object v0, p1, v3

    .line 850
    .line 851
    sget-object v0, Lmvj;->a:Lqpc;

    .line 852
    .line 853
    aput-object v0, p1, v1

    .line 854
    .line 855
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 856
    .line 857
    .line 858
    sget-object p1, Lffr;->b:Lomh;

    .line 859
    .line 860
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 861
    .line 862
    .line 863
    new-array p1, v3, [Ljava/lang/Class;

    .line 864
    .line 865
    const-class v0, Lolq;

    .line 866
    .line 867
    aput-object v0, p1, v2

    .line 868
    .line 869
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 870
    .line 871
    .line 872
    iput-object p0, v4, Lqkt;->f:Lqkn;

    .line 873
    .line 874
    new-instance p0, Lqkv;

    .line 875
    .line 876
    invoke-direct {p0, v4}, Lqkv;-><init>(Lqkt;)V

    .line 877
    .line 878
    .line 879
    goto :goto_1

    .line 880
    :pswitch_11
    sget-object p0, Lqkq;->a:Lxhg;

    .line 881
    .line 882
    new-instance p0, Lqkn;

    .line 883
    .line 884
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 885
    .line 886
    .line 887
    new-array p1, v3, [Lqpc;

    .line 888
    .line 889
    sget-object v0, Lpmd;->a:Lqpc;

    .line 890
    .line 891
    aput-object v0, p1, v2

    .line 892
    .line 893
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 894
    .line 895
    .line 896
    const-class p1, Lfeb;

    .line 897
    .line 898
    sget-object v0, Lqku;->b:Lqku;

    .line 899
    .line 900
    new-instance v1, Lqkt;

    .line 901
    .line 902
    const/16 v2, 0x7b

    .line 903
    .line 904
    invoke-direct {v1, v2, p1, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 905
    .line 906
    .line 907
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 908
    .line 909
    new-instance p0, Lqkv;

    .line 910
    .line 911
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 912
    .line 913
    .line 914
    goto :goto_1

    .line 915
    :pswitch_12
    const-class p0, Levi;

    .line 916
    .line 917
    sget-object p1, Lqku;->b:Lqku;

    .line 918
    .line 919
    new-instance v0, Lqkt;

    .line 920
    .line 921
    const/16 v1, 0x5a

    .line 922
    .line 923
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 924
    .line 925
    .line 926
    sget-object p0, Lqkq;->a:Lxhg;

    .line 927
    .line 928
    new-instance p0, Lqkn;

    .line 929
    .line 930
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 931
    .line 932
    .line 933
    new-array p1, v3, [Lqpc;

    .line 934
    .line 935
    sget-object v1, Lnfk;->a:Lqpc;

    .line 936
    .line 937
    aput-object v1, p1, v2

    .line 938
    .line 939
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 940
    .line 941
    .line 942
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 943
    .line 944
    new-instance p0, Lqkv;

    .line 945
    .line 946
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 947
    .line 948
    .line 949
    goto :goto_1

    .line 950
    :pswitch_13
    const-class p0, Lfbe;

    .line 951
    .line 952
    sget-object v0, Lqku;->c:Lqku;

    .line 953
    .line 954
    new-instance v1, Lqkt;

    .line 955
    .line 956
    const/16 v4, 0x157

    .line 957
    .line 958
    invoke-direct {v1, v4, p0, p0, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 959
    .line 960
    .line 961
    sget-object p0, Lqkq;->a:Lxhg;

    .line 962
    .line 963
    new-instance p0, Lqkn;

    .line 964
    .line 965
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 966
    .line 967
    .line 968
    new-array v0, v3, [Lqpc;

    .line 969
    .line 970
    sget-object v3, Lnfk;->b:Lnfj;

    .line 971
    .line 972
    aput-object v3, v0, v2

    .line 973
    .line 974
    invoke-virtual {p0, v0}, Lqkn;->h([Lqpc;)V

    .line 975
    .line 976
    .line 977
    const v0, 0x7f140976

    .line 978
    .line 979
    .line 980
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 981
    .line 982
    .line 983
    move-result-object p1

    .line 984
    invoke-virtual {p0, p1}, Lqkn;->f(Ljava/lang/String;)V

    .line 985
    .line 986
    .line 987
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 988
    .line 989
    new-instance p0, Lqkv;

    .line 990
    .line 991
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 992
    .line 993
    .line 994
    :goto_1
    return-object p0

    .line 995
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
