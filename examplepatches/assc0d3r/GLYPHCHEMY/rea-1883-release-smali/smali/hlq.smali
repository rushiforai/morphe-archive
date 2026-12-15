.class public final Lhlq;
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
    iput p1, p0, Lhlq;->$cid:I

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
    iget p0, p0, Lhlq;->$cid:I

    .line 2
    .line 3
    packed-switch p0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    new-instance p0, Lijf;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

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
    const-class p1, Lihs;

    .line 17
    .line 18
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    check-cast p0, Lihs;

    .line 23
    .line 24
    invoke-interface {p0}, Lihs;->x()Lihr;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    return-object p0

    .line 29
    :pswitch_1
    new-instance p0, Lihj;

    .line 30
    .line 31
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    invoke-direct {p0, p1}, Lihj;-><init>(Landroid/content/Context;)V

    .line 36
    .line 37
    .line 38
    return-object p0

    .line 39
    :pswitch_2
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    new-instance v0, Ligb;

    .line 44
    .line 45
    invoke-static {p0}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    sget-object v2, Lnqi;->b:Lnqi;

    .line 54
    .line 55
    invoke-direct {v0, p0, v1, p1, v2}, Ligb;-><init>(Landroid/content/Context;Lphq;Lqhw;Lycf;)V

    .line 56
    .line 57
    .line 58
    goto :goto_0

    .line 59
    :pswitch_3
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    new-instance v0, Lifo;

    .line 64
    .line 65
    invoke-static {p0}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 70
    .line 71
    .line 72
    move-result-object p1

    .line 73
    invoke-direct {v0, p0, v1, p1}, Lifo;-><init>(Landroid/content/Context;Lphq;Lqhw;)V

    .line 74
    .line 75
    .line 76
    :goto_0
    move-object p0, v0

    .line 77
    return-object p0

    .line 78
    :pswitch_4
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    const-class p1, Lift;

    .line 83
    .line 84
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    check-cast p0, Lift;

    .line 89
    .line 90
    invoke-interface {p0}, Lift;->w()Lifs;

    .line 91
    .line 92
    .line 93
    move-result-object p0

    .line 94
    return-object p0

    .line 95
    :pswitch_5
    new-instance p0, Liek;

    .line 96
    .line 97
    invoke-direct {p0}, Liek;-><init>()V

    .line 98
    .line 99
    .line 100
    return-object p0

    .line 101
    :pswitch_6
    new-instance p0, Licx;

    .line 102
    .line 103
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 104
    .line 105
    .line 106
    return-object p0

    .line 107
    :pswitch_7
    new-instance p0, Licr;

    .line 108
    .line 109
    invoke-direct {p0, p1}, Licr;-><init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)V

    .line 110
    .line 111
    .line 112
    goto :goto_1

    .line 113
    :pswitch_8
    new-instance p0, Licm;

    .line 114
    .line 115
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 116
    .line 117
    .line 118
    goto :goto_1

    .line 119
    :pswitch_9
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 120
    .line 121
    .line 122
    move-result-object p0

    .line 123
    const-class p1, Lhzb;

    .line 124
    .line 125
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 126
    .line 127
    .line 128
    move-result-object p0

    .line 129
    check-cast p0, Lhzb;

    .line 130
    .line 131
    invoke-interface {p0}, Lhzb;->v()Lhza;

    .line 132
    .line 133
    .line 134
    move-result-object p0

    .line 135
    goto :goto_1

    .line 136
    :pswitch_a
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    const-class p1, Lhxh;

    .line 141
    .line 142
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    check-cast p0, Lhxh;

    .line 147
    .line 148
    invoke-interface {p0}, Lhxh;->u()Lhxg;

    .line 149
    .line 150
    .line 151
    move-result-object p0

    .line 152
    goto :goto_1

    .line 153
    :pswitch_b
    new-instance p0, Lhvo;

    .line 154
    .line 155
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 156
    .line 157
    .line 158
    move-result-object p1

    .line 159
    invoke-direct {p0, p1}, Lhvo;-><init>(Lqhw;)V

    .line 160
    .line 161
    .line 162
    goto :goto_1

    .line 163
    :pswitch_c
    new-instance p0, Lhva;

    .line 164
    .line 165
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 166
    .line 167
    .line 168
    move-result-object p1

    .line 169
    invoke-direct {p0, p1}, Lhva;-><init>(Lqhw;)V

    .line 170
    .line 171
    .line 172
    goto :goto_1

    .line 173
    :pswitch_d
    new-instance p0, Lhql;

    .line 174
    .line 175
    invoke-direct {p0}, Lhql;-><init>()V

    .line 176
    .line 177
    .line 178
    goto :goto_1

    .line 179
    :pswitch_e
    new-instance p0, Lhpn;

    .line 180
    .line 181
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 182
    .line 183
    .line 184
    move-result-object v0

    .line 185
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 186
    .line 187
    .line 188
    move-result-object p1

    .line 189
    invoke-direct {p0, v0, p1}, Lhpn;-><init>(Landroid/content/Context;Lqhw;)V

    .line 190
    .line 191
    .line 192
    goto :goto_1

    .line 193
    :pswitch_f
    new-instance p0, Lhmw;

    .line 194
    .line 195
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 196
    .line 197
    .line 198
    move-result-object p1

    .line 199
    invoke-direct {p0, p1}, Lhmw;-><init>(Lqhw;)V

    .line 200
    .line 201
    .line 202
    goto :goto_1

    .line 203
    :pswitch_10
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 204
    .line 205
    .line 206
    move-result-object p0

    .line 207
    const-class p1, Lhmb;

    .line 208
    .line 209
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 210
    .line 211
    .line 212
    move-result-object p0

    .line 213
    check-cast p0, Lhmb;

    .line 214
    .line 215
    invoke-interface {p0}, Lhmb;->t()Lhma;

    .line 216
    .line 217
    .line 218
    move-result-object p0

    .line 219
    goto :goto_1

    .line 220
    :pswitch_11
    new-instance p0, Lhlw;

    .line 221
    .line 222
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 223
    .line 224
    .line 225
    goto :goto_1

    .line 226
    :pswitch_12
    new-instance p0, Lcom/google/android/apps/inputmethod/libs/hint/CentralizedHintManager;

    .line 227
    .line 228
    invoke-direct {p0}, Lcom/google/android/apps/inputmethod/libs/hint/CentralizedHintManager;-><init>()V

    .line 229
    .line 230
    .line 231
    goto :goto_1

    .line 232
    :pswitch_13
    new-instance p0, Lhlp;

    .line 233
    .line 234
    invoke-direct {p0}, Lhlp;-><init>()V

    .line 235
    .line 236
    .line 237
    :goto_1
    return-object p0

    .line 238
    nop

    .line 239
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
    .locals 12

    .line 1
    iget p0, p0, Lhlq;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x4

    .line 4
    const v1, 0x7f140976

    .line 5
    .line 6
    .line 7
    const/4 v2, 0x3

    .line 8
    const/4 v3, 0x2

    .line 9
    const/4 v4, 0x0

    .line 10
    const/4 v5, 0x1

    .line 11
    packed-switch p0, :pswitch_data_0

    .line 12
    .line 13
    .line 14
    sget-object p0, Lqkq;->a:Lxhg;

    .line 15
    .line 16
    new-instance p0, Lqkn;

    .line 17
    .line 18
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 19
    .line 20
    .line 21
    new-array p1, v2, [Lqpc;

    .line 22
    .line 23
    sget-object v0, Lpmd;->b:Lqpc;

    .line 24
    .line 25
    aput-object v0, p1, v4

    .line 26
    .line 27
    sget-object v0, Lpiy;->a:Lpiy;

    .line 28
    .line 29
    aput-object v0, p1, v5

    .line 30
    .line 31
    sget-object v0, Lrjb;->a:Lqpc;

    .line 32
    .line 33
    aput-object v0, p1, v3

    .line 34
    .line 35
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 36
    .line 37
    .line 38
    sget-object p1, Lovx;->a:Lomh;

    .line 39
    .line 40
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 41
    .line 42
    .line 43
    const-class p1, Lijc;

    .line 44
    .line 45
    const-class v0, Lijf;

    .line 46
    .line 47
    sget-object v1, Lqku;->c:Lqku;

    .line 48
    .line 49
    new-instance v2, Lqkt;

    .line 50
    .line 51
    const/16 v3, 0x7f

    .line 52
    .line 53
    invoke-direct {v2, v3, p1, v0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 54
    .line 55
    .line 56
    iput-object p0, v2, Lqkt;->f:Lqkn;

    .line 57
    .line 58
    new-instance p0, Lqkv;

    .line 59
    .line 60
    invoke-direct {p0, v2}, Lqkv;-><init>(Lqkt;)V

    .line 61
    .line 62
    .line 63
    return-object p0

    .line 64
    :pswitch_0
    const-class p0, Lihn;

    .line 65
    .line 66
    const-class v0, Lihr;

    .line 67
    .line 68
    sget-object v2, Lqku;->b:Lqku;

    .line 69
    .line 70
    new-instance v3, Lqkt;

    .line 71
    .line 72
    const/16 v4, 0x7a

    .line 73
    .line 74
    invoke-direct {v3, v4, p0, v0, v2}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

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
    invoke-virtual {p1, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    invoke-virtual {p0, p1}, Lqkn;->f(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    iput-object p0, v3, Lqkt;->f:Lqkn;

    .line 92
    .line 93
    new-instance p0, Lqkv;

    .line 94
    .line 95
    invoke-direct {p0, v3}, Lqkv;-><init>(Lqkt;)V

    .line 96
    .line 97
    .line 98
    return-object p0

    .line 99
    :pswitch_1
    const-class p0, Lihj;

    .line 100
    .line 101
    sget-object p1, Lqku;->c:Lqku;

    .line 102
    .line 103
    new-instance v0, Lqkt;

    .line 104
    .line 105
    const/16 v1, 0x25

    .line 106
    .line 107
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 108
    .line 109
    .line 110
    sget-object p0, Lqkq;->a:Lxhg;

    .line 111
    .line 112
    new-instance p0, Lqkn;

    .line 113
    .line 114
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 115
    .line 116
    .line 117
    new-array p1, v3, [Lqpc;

    .line 118
    .line 119
    sget-object v1, Lpmd;->b:Lqpc;

    .line 120
    .line 121
    aput-object v1, p1, v4

    .line 122
    .line 123
    sget-object v1, Lgbk;->a:Lqpc;

    .line 124
    .line 125
    aput-object v1, p1, v5

    .line 126
    .line 127
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 128
    .line 129
    .line 130
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 131
    .line 132
    new-instance p0, Lqkv;

    .line 133
    .line 134
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 135
    .line 136
    .line 137
    return-object p0

    .line 138
    :pswitch_2
    const-class p0, Ligb;

    .line 139
    .line 140
    sget-object p1, Lqku;->b:Lqku;

    .line 141
    .line 142
    new-instance v1, Lqkt;

    .line 143
    .line 144
    const/16 v6, 0x93

    .line 145
    .line 146
    invoke-direct {v1, v6, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 147
    .line 148
    .line 149
    sget-object p0, Lqkq;->a:Lxhg;

    .line 150
    .line 151
    new-instance p0, Lqkn;

    .line 152
    .line 153
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 154
    .line 155
    .line 156
    new-array p1, v0, [Lqpc;

    .line 157
    .line 158
    sget-object v0, Lpmd;->b:Lqpc;

    .line 159
    .line 160
    aput-object v0, p1, v4

    .line 161
    .line 162
    sget-object v0, Lrjp;->a:Lrjp;

    .line 163
    .line 164
    aput-object v0, p1, v5

    .line 165
    .line 166
    sget-object v0, Lpiq;->c:Lqpc;

    .line 167
    .line 168
    aput-object v0, p1, v3

    .line 169
    .line 170
    sget-object v0, Lpiq;->b:Lqpc;

    .line 171
    .line 172
    aput-object v0, p1, v2

    .line 173
    .line 174
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 175
    .line 176
    .line 177
    new-instance p1, Lfuv;

    .line 178
    .line 179
    invoke-direct {p1, v3}, Lfuv;-><init>(I)V

    .line 180
    .line 181
    .line 182
    const-string v0, "disable_new_language_prompt_in_test"

    .line 183
    .line 184
    invoke-virtual {p0, v0, p1}, Lqkn;->e(Ljava/lang/String;Ljava/util/function/BiPredicate;)V

    .line 185
    .line 186
    .line 187
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 188
    .line 189
    new-instance p0, Lqkv;

    .line 190
    .line 191
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 192
    .line 193
    .line 194
    return-object p0

    .line 195
    :pswitch_3
    const-class p0, Lifo;

    .line 196
    .line 197
    sget-object p1, Lqku;->b:Lqku;

    .line 198
    .line 199
    new-instance v0, Lqkt;

    .line 200
    .line 201
    const/16 v1, 0x76

    .line 202
    .line 203
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 204
    .line 205
    .line 206
    sget-object p0, Lqkq;->a:Lxhg;

    .line 207
    .line 208
    new-instance p0, Lqkn;

    .line 209
    .line 210
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 211
    .line 212
    .line 213
    sget-object p1, Lpie;->a:Lomh;

    .line 214
    .line 215
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 216
    .line 217
    .line 218
    new-array p1, v3, [Lqpc;

    .line 219
    .line 220
    sget-object v1, Lpmd;->c:Lqpc;

    .line 221
    .line 222
    aput-object v1, p1, v4

    .line 223
    .line 224
    sget-object v1, Lrjp;->a:Lrjp;

    .line 225
    .line 226
    aput-object v1, p1, v5

    .line 227
    .line 228
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 229
    .line 230
    .line 231
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 232
    .line 233
    new-instance p0, Lqkv;

    .line 234
    .line 235
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 236
    .line 237
    .line 238
    return-object p0

    .line 239
    :pswitch_4
    const-class p0, Lifs;

    .line 240
    .line 241
    sget-object p1, Lqku;->c:Lqku;

    .line 242
    .line 243
    new-instance v0, Lqkt;

    .line 244
    .line 245
    const/16 v1, 0x77

    .line 246
    .line 247
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 248
    .line 249
    .line 250
    sget-object p0, Lqkq;->a:Lxhg;

    .line 251
    .line 252
    new-instance p0, Lqkn;

    .line 253
    .line 254
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 255
    .line 256
    .line 257
    new-array p1, v5, [Lqpc;

    .line 258
    .line 259
    sget-object v1, Lpmd;->c:Lqpc;

    .line 260
    .line 261
    aput-object v1, p1, v4

    .line 262
    .line 263
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 264
    .line 265
    .line 266
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 267
    .line 268
    new-instance p0, Lqkv;

    .line 269
    .line 270
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 271
    .line 272
    .line 273
    return-object p0

    .line 274
    :pswitch_5
    const-class p0, Lief;

    .line 275
    .line 276
    const-class p1, Liek;

    .line 277
    .line 278
    sget-object v0, Lqku;->b:Lqku;

    .line 279
    .line 280
    new-instance v1, Lqkt;

    .line 281
    .line 282
    const/16 v2, 0x73

    .line 283
    .line 284
    invoke-direct {v1, v2, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 285
    .line 286
    .line 287
    sget-object p0, Lqkq;->a:Lxhg;

    .line 288
    .line 289
    new-instance p0, Lqkn;

    .line 290
    .line 291
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 292
    .line 293
    .line 294
    new-array p1, v5, [Lqpc;

    .line 295
    .line 296
    sget-object v0, Lpmd;->b:Lqpc;

    .line 297
    .line 298
    aput-object v0, p1, v4

    .line 299
    .line 300
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 301
    .line 302
    .line 303
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 304
    .line 305
    new-instance p0, Lqkv;

    .line 306
    .line 307
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 308
    .line 309
    .line 310
    return-object p0

    .line 311
    :pswitch_6
    const-class p0, Licx;

    .line 312
    .line 313
    sget-object p1, Lqku;->a:Lqku;

    .line 314
    .line 315
    new-instance v0, Lqkt;

    .line 316
    .line 317
    const/16 v1, 0x165

    .line 318
    .line 319
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 320
    .line 321
    .line 322
    sget-object p0, Lqkq;->a:Lxhg;

    .line 323
    .line 324
    new-instance p0, Lqkn;

    .line 325
    .line 326
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 327
    .line 328
    .line 329
    new-array p1, v5, [Lqpc;

    .line 330
    .line 331
    sget-object v1, Lpmd;->b:Lqpc;

    .line 332
    .line 333
    aput-object v1, p1, v4

    .line 334
    .line 335
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 336
    .line 337
    .line 338
    sget-object p1, Licu;->a:Lomh;

    .line 339
    .line 340
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 341
    .line 342
    .line 343
    new-array p1, v5, [Ljava/lang/Class;

    .line 344
    .line 345
    const-class v1, Lsbz;

    .line 346
    .line 347
    aput-object v1, p1, v4

    .line 348
    .line 349
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 350
    .line 351
    .line 352
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 353
    .line 354
    new-instance p0, Lqkv;

    .line 355
    .line 356
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 357
    .line 358
    .line 359
    return-object p0

    .line 360
    :pswitch_7
    invoke-static {p1}, Lslh;->b(Landroid/content/Context;)Z

    .line 361
    .line 362
    .line 363
    move-result p0

    .line 364
    if-eqz p0, :cond_0

    .line 365
    .line 366
    sget-object p0, Lqku;->c:Lqku;

    .line 367
    .line 368
    goto :goto_0

    .line 369
    :cond_0
    sget-object p0, Lqku;->b:Lqku;

    .line 370
    .line 371
    :goto_0
    new-instance p1, Lqkt;

    .line 372
    .line 373
    const/16 v0, 0x18b

    .line 374
    .line 375
    const-class v1, Licr;

    .line 376
    .line 377
    invoke-direct {p1, v0, v1, v1, p0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 378
    .line 379
    .line 380
    sget-object p0, Lqkq;->a:Lxhg;

    .line 381
    .line 382
    new-instance p0, Lqkn;

    .line 383
    .line 384
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 385
    .line 386
    .line 387
    new-array v0, v5, [Lqpc;

    .line 388
    .line 389
    sget-object v1, Lnfk;->b:Lnfj;

    .line 390
    .line 391
    aput-object v1, v0, v4

    .line 392
    .line 393
    invoke-virtual {p0, v0}, Lqkn;->h([Lqpc;)V

    .line 394
    .line 395
    .line 396
    new-instance v0, Lgdd;

    .line 397
    .line 398
    const/4 v1, 0x5

    .line 399
    invoke-direct {v0, v1}, Lgdd;-><init>(I)V

    .line 400
    .line 401
    .line 402
    iput-object v0, p0, Lqkn;->n:Ljava/util/function/Predicate;

    .line 403
    .line 404
    iput-object p0, p1, Lqkt;->f:Lqkn;

    .line 405
    .line 406
    new-instance p0, Lqkv;

    .line 407
    .line 408
    invoke-direct {p0, p1}, Lqkv;-><init>(Lqkt;)V

    .line 409
    .line 410
    .line 411
    return-object p0

    .line 412
    :pswitch_8
    const-class p0, Licm;

    .line 413
    .line 414
    sget-object p1, Lqku;->c:Lqku;

    .line 415
    .line 416
    new-instance v0, Lqkt;

    .line 417
    .line 418
    const/16 v1, 0x172

    .line 419
    .line 420
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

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
    sget-object p1, Lhwk;->c:Lomh;

    .line 431
    .line 432
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 433
    .line 434
    .line 435
    new-array p1, v5, [Ljava/lang/Class;

    .line 436
    .line 437
    const-class v1, Lhwe;

    .line 438
    .line 439
    aput-object v1, p1, v4

    .line 440
    .line 441
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 442
    .line 443
    .line 444
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 445
    .line 446
    new-instance p0, Lqkv;

    .line 447
    .line 448
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 449
    .line 450
    .line 451
    return-object p0

    .line 452
    :pswitch_9
    new-instance p0, Ljava/util/ArrayList;

    .line 453
    .line 454
    invoke-direct {p0}, Ljava/util/ArrayList;-><init>()V

    .line 455
    .line 456
    .line 457
    sget-object p1, Lpmd;->c:Lqpc;

    .line 458
    .line 459
    invoke-interface {p0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 460
    .line 461
    .line 462
    sget-object p1, Lmvj;->a:Lqpc;

    .line 463
    .line 464
    invoke-interface {p0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 465
    .line 466
    .line 467
    sget-object p1, Lhql;->a:Lqpc;

    .line 468
    .line 469
    invoke-interface {p0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 470
    .line 471
    .line 472
    sget-object p1, Lqkq;->a:Lxhg;

    .line 473
    .line 474
    new-instance p1, Lqkn;

    .line 475
    .line 476
    invoke-direct {p1}, Lqkn;-><init>()V

    .line 477
    .line 478
    .line 479
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 480
    .line 481
    .line 482
    move-result v0

    .line 483
    new-array v0, v0, [Lqpc;

    .line 484
    .line 485
    invoke-interface {p0, v0}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 486
    .line 487
    .line 488
    move-result-object p0

    .line 489
    check-cast p0, [Lqpc;

    .line 490
    .line 491
    invoke-virtual {p1, p0}, Lqkn;->h([Lqpc;)V

    .line 492
    .line 493
    .line 494
    sget-object p0, Lhwk;->D:Lomh;

    .line 495
    .line 496
    invoke-virtual {p1, p0}, Lqkn;->k(Lomh;)V

    .line 497
    .line 498
    .line 499
    new-array p0, v5, [Ljava/lang/Class;

    .line 500
    .line 501
    const-class v0, Lhem;

    .line 502
    .line 503
    aput-object v0, p0, v4

    .line 504
    .line 505
    invoke-virtual {p1, p0}, Lqkn;->g([Ljava/lang/Class;)V

    .line 506
    .line 507
    .line 508
    new-instance v6, Lqkp;

    .line 509
    .line 510
    sget-object v7, Lhwk;->b:Lomh;

    .line 511
    .line 512
    const/4 v10, 0x0

    .line 513
    const/4 v11, 0x0

    .line 514
    const/4 v8, 0x0

    .line 515
    const/4 v9, 0x0

    .line 516
    invoke-direct/range {v6 .. v11}, Lqkp;-><init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 517
    .line 518
    .line 519
    invoke-virtual {p1, v6}, Lqkn;->d(Lqkp;)V

    .line 520
    .line 521
    .line 522
    new-instance v6, Lqkp;

    .line 523
    .line 524
    const/4 v10, 0x1

    .line 525
    const/4 v7, 0x0

    .line 526
    const-string v9, "morse_2"

    .line 527
    .line 528
    invoke-direct/range {v6 .. v11}, Lqkp;-><init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 529
    .line 530
    .line 531
    invoke-virtual {p1, v6}, Lqkn;->d(Lqkp;)V

    .line 532
    .line 533
    .line 534
    new-array p0, v5, [Ljava/lang/Class;

    .line 535
    .line 536
    const-class v0, Lhwe;

    .line 537
    .line 538
    aput-object v0, p0, v4

    .line 539
    .line 540
    invoke-virtual {p1, p0}, Lqkn;->g([Ljava/lang/Class;)V

    .line 541
    .line 542
    .line 543
    const-class p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/IJarvisPromptExtension;

    .line 544
    .line 545
    const-class v0, Lhza;

    .line 546
    .line 547
    sget-object v1, Lqku;->b:Lqku;

    .line 548
    .line 549
    new-instance v2, Lqkt;

    .line 550
    .line 551
    const/16 v3, 0x6e

    .line 552
    .line 553
    invoke-direct {v2, v3, p0, v0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 554
    .line 555
    .line 556
    iput-object p1, v2, Lqkt;->f:Lqkn;

    .line 557
    .line 558
    sget-object p0, Lhwl;->a:Lqge;

    .line 559
    .line 560
    invoke-virtual {v2, p0}, Lqkt;->a(Lqge;)V

    .line 561
    .line 562
    .line 563
    new-instance p0, Lqkv;

    .line 564
    .line 565
    invoke-direct {p0, v2}, Lqkv;-><init>(Lqkt;)V

    .line 566
    .line 567
    .line 568
    return-object p0

    .line 569
    :pswitch_a
    const-class p0, Lhxg;

    .line 570
    .line 571
    sget-object p1, Lqku;->c:Lqku;

    .line 572
    .line 573
    new-instance v0, Lqkt;

    .line 574
    .line 575
    const/16 v1, 0x6d

    .line 576
    .line 577
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 578
    .line 579
    .line 580
    sget-object p0, Lqkq;->a:Lxhg;

    .line 581
    .line 582
    new-instance p0, Lqkn;

    .line 583
    .line 584
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 585
    .line 586
    .line 587
    new-array p1, v5, [Ljava/lang/Class;

    .line 588
    .line 589
    const-class v1, Lhwe;

    .line 590
    .line 591
    aput-object v1, p1, v4

    .line 592
    .line 593
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 594
    .line 595
    .line 596
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 597
    .line 598
    new-instance p0, Lqkv;

    .line 599
    .line 600
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 601
    .line 602
    .line 603
    return-object p0

    .line 604
    :pswitch_b
    const-class p0, Lhvo;

    .line 605
    .line 606
    sget-object p1, Lqku;->b:Lqku;

    .line 607
    .line 608
    new-instance v0, Lqkt;

    .line 609
    .line 610
    const/16 v1, 0xf5

    .line 611
    .line 612
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 613
    .line 614
    .line 615
    sget-object p0, Lqkq;->a:Lxhg;

    .line 616
    .line 617
    new-instance p0, Lqkn;

    .line 618
    .line 619
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 620
    .line 621
    .line 622
    new-array p1, v5, [Ljava/lang/Class;

    .line 623
    .line 624
    const-class v1, Lhwc;

    .line 625
    .line 626
    aput-object v1, p1, v4

    .line 627
    .line 628
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 629
    .line 630
    .line 631
    sget-object p1, Lhwk;->t:Lomh;

    .line 632
    .line 633
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 634
    .line 635
    .line 636
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 637
    .line 638
    new-instance p0, Lqkv;

    .line 639
    .line 640
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 641
    .line 642
    .line 643
    return-object p0

    .line 644
    :pswitch_c
    const-class p0, Lhwc;

    .line 645
    .line 646
    const-class p1, Lhva;

    .line 647
    .line 648
    sget-object v1, Lqku;->b:Lqku;

    .line 649
    .line 650
    new-instance v6, Lqkt;

    .line 651
    .line 652
    const/16 v7, 0x6b

    .line 653
    .line 654
    invoke-direct {v6, v7, p0, p1, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 655
    .line 656
    .line 657
    sget-object p0, Lqkq;->a:Lxhg;

    .line 658
    .line 659
    new-instance p0, Lqkn;

    .line 660
    .line 661
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 662
    .line 663
    .line 664
    new-array p1, v0, [Lqpc;

    .line 665
    .line 666
    sget-object v0, Lmvj;->a:Lqpc;

    .line 667
    .line 668
    aput-object v0, p1, v4

    .line 669
    .line 670
    sget-object v0, Lhql;->a:Lqpc;

    .line 671
    .line 672
    aput-object v0, p1, v5

    .line 673
    .line 674
    sget-object v0, Lrcj;->h:Lqpc;

    .line 675
    .line 676
    aput-object v0, p1, v3

    .line 677
    .line 678
    sget-object v0, Lcom/google/android/libraries/inputmethod/nativelib/NativeLibHelper;->a:Lqpc;

    .line 679
    .line 680
    aput-object v0, p1, v2

    .line 681
    .line 682
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 683
    .line 684
    .line 685
    new-array p1, v5, [Ljava/lang/Class;

    .line 686
    .line 687
    const-class v0, Lhem;

    .line 688
    .line 689
    aput-object v0, p1, v4

    .line 690
    .line 691
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 692
    .line 693
    .line 694
    sget-object p1, Lhwk;->a:Lomh;

    .line 695
    .line 696
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 697
    .line 698
    .line 699
    sget-object p1, Lhwk;->c:Lomh;

    .line 700
    .line 701
    invoke-virtual {p0, p1}, Lqkn;->j(Lomh;)V

    .line 702
    .line 703
    .line 704
    new-instance v0, Lqkp;

    .line 705
    .line 706
    sget-object v1, Lhwk;->b:Lomh;

    .line 707
    .line 708
    const/4 v4, 0x0

    .line 709
    const/4 v5, 0x0

    .line 710
    const/4 v2, 0x0

    .line 711
    const/4 v3, 0x0

    .line 712
    invoke-direct/range {v0 .. v5}, Lqkp;-><init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 713
    .line 714
    .line 715
    invoke-virtual {p0, v0}, Lqkn;->d(Lqkp;)V

    .line 716
    .line 717
    .line 718
    new-instance v0, Lqkp;

    .line 719
    .line 720
    const/4 v4, 0x1

    .line 721
    const/4 v1, 0x0

    .line 722
    const-string v3, "morse_2"

    .line 723
    .line 724
    invoke-direct/range {v0 .. v5}, Lqkp;-><init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 725
    .line 726
    .line 727
    invoke-virtual {p0, v0}, Lqkn;->d(Lqkp;)V

    .line 728
    .line 729
    .line 730
    iput-object p0, v6, Lqkt;->f:Lqkn;

    .line 731
    .line 732
    new-instance p0, Lqkv;

    .line 733
    .line 734
    invoke-direct {p0, v6}, Lqkv;-><init>(Lqkt;)V

    .line 735
    .line 736
    .line 737
    return-object p0

    .line 738
    :pswitch_d
    const-class p0, Lhql;

    .line 739
    .line 740
    sget-object p1, Lqku;->b:Lqku;

    .line 741
    .line 742
    new-instance v0, Lqkt;

    .line 743
    .line 744
    const/16 v1, 0x8d

    .line 745
    .line 746
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 747
    .line 748
    .line 749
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
    sget-object p1, Lhwk;->a:Lomh;

    .line 757
    .line 758
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 759
    .line 760
    .line 761
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 762
    .line 763
    new-instance p0, Lqkv;

    .line 764
    .line 765
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 766
    .line 767
    .line 768
    return-object p0

    .line 769
    :pswitch_e
    const-class p0, Lhwe;

    .line 770
    .line 771
    const-class p1, Lhpn;

    .line 772
    .line 773
    sget-object v0, Lqku;->b:Lqku;

    .line 774
    .line 775
    new-instance v1, Lqkt;

    .line 776
    .line 777
    const/16 v2, 0x6c

    .line 778
    .line 779
    invoke-direct {v1, v2, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 780
    .line 781
    .line 782
    sget-object p0, Lqkq;->a:Lxhg;

    .line 783
    .line 784
    new-instance p0, Lqkn;

    .line 785
    .line 786
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 787
    .line 788
    .line 789
    new-array p1, v3, [Lqpc;

    .line 790
    .line 791
    sget-object v0, Lpmd;->c:Lqpc;

    .line 792
    .line 793
    aput-object v0, p1, v4

    .line 794
    .line 795
    sget-object v0, Lrjp;->a:Lrjp;

    .line 796
    .line 797
    aput-object v0, p1, v5

    .line 798
    .line 799
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 800
    .line 801
    .line 802
    new-array p1, v5, [Ljava/lang/Class;

    .line 803
    .line 804
    const-class v0, Lhwc;

    .line 805
    .line 806
    aput-object v0, p1, v4

    .line 807
    .line 808
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 809
    .line 810
    .line 811
    sget-object p1, Lhwk;->c:Lomh;

    .line 812
    .line 813
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 814
    .line 815
    .line 816
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 817
    .line 818
    sget-object p0, Lhwl;->a:Lqge;

    .line 819
    .line 820
    invoke-virtual {v1, p0}, Lqkt;->a(Lqge;)V

    .line 821
    .line 822
    .line 823
    new-instance p0, Lqkv;

    .line 824
    .line 825
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 826
    .line 827
    .line 828
    return-object p0

    .line 829
    :pswitch_f
    const-class p0, Lhmw;

    .line 830
    .line 831
    sget-object p1, Lqku;->b:Lqku;

    .line 832
    .line 833
    new-instance v0, Lqkt;

    .line 834
    .line 835
    const/16 v1, 0x154

    .line 836
    .line 837
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 838
    .line 839
    .line 840
    sget-object p0, Lqkq;->a:Lxhg;

    .line 841
    .line 842
    new-instance p0, Lqkn;

    .line 843
    .line 844
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 845
    .line 846
    .line 847
    new-array p1, v3, [Lqpc;

    .line 848
    .line 849
    sget-object v1, Lcom/google/android/libraries/inputmethod/nativelib/NativeLibHelper;->a:Lqpc;

    .line 850
    .line 851
    aput-object v1, p1, v4

    .line 852
    .line 853
    sget-object v1, Lpmd;->c:Lqpc;

    .line 854
    .line 855
    aput-object v1, p1, v5

    .line 856
    .line 857
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 858
    .line 859
    .line 860
    sget-object p1, Lhmx;->a:Lomh;

    .line 861
    .line 862
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 863
    .line 864
    .line 865
    sget-object p1, Lhwk;->t:Lomh;

    .line 866
    .line 867
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 868
    .line 869
    .line 870
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 871
    .line 872
    new-instance p0, Lqkv;

    .line 873
    .line 874
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 875
    .line 876
    .line 877
    return-object p0

    .line 878
    :pswitch_10
    const-class p0, Lhmd;

    .line 879
    .line 880
    const-class v0, Lhma;

    .line 881
    .line 882
    sget-object v2, Lqku;->c:Lqku;

    .line 883
    .line 884
    new-instance v3, Lqkt;

    .line 885
    .line 886
    const/16 v4, 0x61

    .line 887
    .line 888
    invoke-direct {v3, v4, p0, v0, v2}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 889
    .line 890
    .line 891
    sget-object p0, Lqkq;->a:Lxhg;

    .line 892
    .line 893
    new-instance p0, Lqkn;

    .line 894
    .line 895
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 896
    .line 897
    .line 898
    new-instance v4, Lqkp;

    .line 899
    .line 900
    const-string v0, "ko"

    .line 901
    .line 902
    const-string v2, "zh"

    .line 903
    .line 904
    filled-new-array {v2, v0}, [Ljava/lang/String;

    .line 905
    .line 906
    .line 907
    move-result-object v6

    .line 908
    const/4 v8, 0x0

    .line 909
    const/4 v9, 0x0

    .line 910
    const/4 v5, 0x0

    .line 911
    const/4 v7, 0x0

    .line 912
    invoke-direct/range {v4 .. v9}, Lqkp;-><init>(Lomh;[Ljava/lang/String;Ljava/lang/String;ZZ)V

    .line 913
    .line 914
    .line 915
    invoke-virtual {p0, v4}, Lqkn;->d(Lqkp;)V

    .line 916
    .line 917
    .line 918
    invoke-virtual {p1, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 919
    .line 920
    .line 921
    move-result-object p1

    .line 922
    invoke-virtual {p0, p1}, Lqkn;->f(Ljava/lang/String;)V

    .line 923
    .line 924
    .line 925
    iput-object p0, v3, Lqkt;->f:Lqkn;

    .line 926
    .line 927
    new-instance p0, Lqkv;

    .line 928
    .line 929
    invoke-direct {p0, v3}, Lqkv;-><init>(Lqkt;)V

    .line 930
    .line 931
    .line 932
    goto :goto_1

    .line 933
    :pswitch_11
    const-class p0, Lhlw;

    .line 934
    .line 935
    sget-object p1, Lqku;->a:Lqku;

    .line 936
    .line 937
    new-instance v0, Lqkt;

    .line 938
    .line 939
    const/16 v1, 0x145

    .line 940
    .line 941
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 942
    .line 943
    .line 944
    sget-object p0, Lqkq;->a:Lxhg;

    .line 945
    .line 946
    new-instance p0, Lqkn;

    .line 947
    .line 948
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 949
    .line 950
    .line 951
    sget-object p1, Lhla;->c:Lomh;

    .line 952
    .line 953
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 954
    .line 955
    .line 956
    new-array p1, v5, [Lqpc;

    .line 957
    .line 958
    sget-object v1, Lnfk;->b:Lnfj;

    .line 959
    .line 960
    aput-object v1, p1, v4

    .line 961
    .line 962
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 963
    .line 964
    .line 965
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 966
    .line 967
    new-instance p0, Lqkv;

    .line 968
    .line 969
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 970
    .line 971
    .line 972
    goto :goto_1

    .line 973
    :pswitch_12
    const-class p0, Lhjw;

    .line 974
    .line 975
    const-class p1, Lcom/google/android/apps/inputmethod/libs/hint/CentralizedHintManager;

    .line 976
    .line 977
    sget-object v0, Lqku;->b:Lqku;

    .line 978
    .line 979
    new-instance v1, Lqkt;

    .line 980
    .line 981
    const/16 v2, 0x13

    .line 982
    .line 983
    invoke-direct {v1, v2, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 984
    .line 985
    .line 986
    sget-object p0, Lqkq;->a:Lxhg;

    .line 987
    .line 988
    new-instance p0, Lqkn;

    .line 989
    .line 990
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 991
    .line 992
    .line 993
    new-array p1, v5, [Lqpc;

    .line 994
    .line 995
    sget-object v0, Lpmd;->b:Lqpc;

    .line 996
    .line 997
    aput-object v0, p1, v4

    .line 998
    .line 999
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 1000
    .line 1001
    .line 1002
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 1003
    .line 1004
    new-instance p0, Lqkv;

    .line 1005
    .line 1006
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 1007
    .line 1008
    .line 1009
    goto :goto_1

    .line 1010
    :pswitch_13
    const-class p0, Lhlp;

    .line 1011
    .line 1012
    sget-object p1, Lqku;->c:Lqku;

    .line 1013
    .line 1014
    new-instance v0, Lqkt;

    .line 1015
    .line 1016
    const/16 v1, 0xb9

    .line 1017
    .line 1018
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 1019
    .line 1020
    .line 1021
    sget-object p0, Lqkq;->a:Lxhg;

    .line 1022
    .line 1023
    new-instance p0, Lqkn;

    .line 1024
    .line 1025
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 1026
    .line 1027
    .line 1028
    new-array p1, v5, [Lqpc;

    .line 1029
    .line 1030
    sget-object v1, Lpmd;->b:Lqpc;

    .line 1031
    .line 1032
    aput-object v1, p1, v4

    .line 1033
    .line 1034
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 1035
    .line 1036
    .line 1037
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 1038
    .line 1039
    new-instance p0, Lqkv;

    .line 1040
    .line 1041
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 1042
    .line 1043
    .line 1044
    :goto_1
    return-object p0

    .line 1045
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
