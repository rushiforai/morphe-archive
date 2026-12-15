.class public final synthetic Liuv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Supplier;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Landroid/content/Context;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Landroid/content/Context;Lqhw;Livu;Lycf;I)V
    .locals 0

    .line 16
    iput p5, p0, Liuv;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Liuv;->a:Landroid/content/Context;

    iput-object p2, p0, Liuv;->b:Ljava/lang/Object;

    iput-object p3, p0, Liuv;->c:Ljava/lang/Object;

    iput-object p4, p0, Liuv;->d:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lipb;Landroid/content/Context;Lqhw;I)V
    .locals 0

    .line 1
    iput p4, p0, Liuv;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Liuv;->c:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Liuv;->a:Landroid/content/Context;

    .line 9
    .line 10
    iput-object p3, p0, Liuv;->d:Ljava/lang/Object;

    .line 11
    .line 12
    const/4 p1, 0x0

    .line 13
    iput-object p1, p0, Liuv;->b:Ljava/lang/Object;

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 12

    .line 1
    iget v0, p0, Liuv;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_8

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    iget-object v0, p0, Liuv;->d:Ljava/lang/Object;

    .line 9
    .line 10
    iget-object v1, p0, Liuv;->c:Ljava/lang/Object;

    .line 11
    .line 12
    iget-object v2, p0, Liuv;->b:Ljava/lang/Object;

    .line 13
    .line 14
    new-instance v3, Liwf;

    .line 15
    .line 16
    iget-object p0, p0, Liuv;->a:Landroid/content/Context;

    .line 17
    .line 18
    check-cast v1, Livu;

    .line 19
    .line 20
    invoke-direct {v3, p0, v2, v1, v0}, Liwf;-><init>(Landroid/content/Context;Lqhw;Livu;Lycf;)V

    .line 21
    .line 22
    .line 23
    return-object v3

    .line 24
    :cond_0
    iget-object v0, p0, Liuv;->c:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast v0, Lipb;

    .line 27
    .line 28
    iget-object v0, v0, Lipb;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 29
    .line 30
    iget-object v2, p0, Liuv;->d:Ljava/lang/Object;

    .line 31
    .line 32
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 33
    .line 34
    .line 35
    move-result v3

    .line 36
    const/4 v4, 0x0

    .line 37
    if-nez v3, :cond_2

    .line 38
    .line 39
    sget-object v3, Lipb;->c:Lotf;

    .line 40
    .line 41
    if-eqz v3, :cond_1

    .line 42
    .line 43
    sget-object v3, Lipb;->c:Lotf;

    .line 44
    .line 45
    return-object v3

    .line 46
    :cond_1
    iget-object p0, p0, Liuv;->a:Landroid/content/Context;

    .line 47
    .line 48
    if-eqz p0, :cond_2

    .line 49
    .line 50
    sget-object v3, Lipb;->b:Ljava/lang/Object;

    .line 51
    .line 52
    monitor-enter v3

    .line 53
    :try_start_0
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 54
    .line 55
    .line 56
    move-result v0

    .line 57
    if-eqz v0, :cond_3

    .line 58
    .line 59
    monitor-exit v3

    .line 60
    :cond_2
    move-object v3, v4

    .line 61
    return-object v3

    .line 62
    :cond_3
    sget-object v0, Lipb;->c:Lotf;

    .line 63
    .line 64
    if-nez v0, :cond_7

    .line 65
    .line 66
    const-string v10, "P13nPostProcessor.java"

    .line 67
    .line 68
    sget-object v0, Lipb;->d:Lipa;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 69
    .line 70
    :try_start_1
    const-string v0, "osz"

    .line 71
    .line 72
    invoke-static {v0}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 77
    .line 78
    .line 79
    move-result-object v5

    .line 80
    if-eqz v5, :cond_4

    .line 81
    .line 82
    move-object p0, v5

    .line 83
    :cond_4
    const-string v5, "create"

    .line 84
    .line 85
    const/4 v6, 0x2

    .line 86
    new-array v7, v6, [Ljava/lang/Class;

    .line 87
    .line 88
    const-class v8, Landroid/content/Context;

    .line 89
    .line 90
    const/4 v9, 0x0

    .line 91
    aput-object v8, v7, v9

    .line 92
    .line 93
    const-class v8, Lqhw;

    .line 94
    .line 95
    aput-object v8, v7, v1

    .line 96
    .line 97
    invoke-virtual {v0, v5, v7}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    new-array v5, v6, [Ljava/lang/Object;

    .line 102
    .line 103
    aput-object p0, v5, v9

    .line 104
    .line 105
    aput-object v2, v5, v1

    .line 106
    .line 107
    invoke-virtual {v0, v4, v5}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object p0

    .line 111
    check-cast p0, Lotf;

    .line 112
    .line 113
    if-eqz p0, :cond_5

    .line 114
    .line 115
    sget-object v0, Lipb;->a:Lxhg;

    .line 116
    .line 117
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 118
    .line 119
    .line 120
    move-result-object v0

    .line 121
    check-cast v0, Lxhd;

    .line 122
    .line 123
    const-string v1, "com/google/android/apps/inputmethod/libs/news3/recognition/p13n/P13nPostProcessor"

    .line 124
    .line 125
    const-string v5, "resolveRequestHandler"

    .line 126
    .line 127
    const/16 v6, 0x1ca

    .line 128
    .line 129
    invoke-interface {v0, v1, v5, v6, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 130
    .line 131
    .line 132
    move-result-object v0

    .line 133
    check-cast v0, Lxhd;

    .line 134
    .line 135
    const-string v1, "Resolved GenAiPrivateInferenceAstreaHandler dynamically [news3]"

    .line 136
    .line 137
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_1
    .catch Ljava/lang/ClassNotFoundException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 138
    .line 139
    .line 140
    move-object v4, p0

    .line 141
    goto :goto_1

    .line 142
    :catchall_0
    move-exception v0

    .line 143
    move-object p0, v0

    .line 144
    move-object v11, p0

    .line 145
    :try_start_2
    sget-object p0, Lipb;->a:Lxhg;

    .line 146
    .line 147
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 148
    .line 149
    .line 150
    move-result-object v5

    .line 151
    const-string v7, "com/google/android/apps/inputmethod/libs/news3/recognition/p13n/P13nPostProcessor"

    .line 152
    .line 153
    const-string v8, "resolveRequestHandler"

    .line 154
    .line 155
    const-string v6, "Failed to dynamically instantiate GenAiPrivateInferenceAstreaHandler [news3]"

    .line 156
    .line 157
    const/16 v9, 0x1d0

    .line 158
    .line 159
    invoke-static/range {v5 .. v11}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 160
    .line 161
    .line 162
    goto :goto_0

    .line 163
    :catch_0
    sget-object p0, Lipb;->a:Lxhg;

    .line 164
    .line 165
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 166
    .line 167
    .line 168
    move-result-object p0

    .line 169
    check-cast p0, Lxhd;

    .line 170
    .line 171
    const-string v0, "com/google/android/apps/inputmethod/libs/news3/recognition/p13n/P13nPostProcessor"

    .line 172
    .line 173
    const-string v1, "resolveRequestHandler"

    .line 174
    .line 175
    const/16 v5, 0x1ce

    .line 176
    .line 177
    invoke-interface {p0, v0, v1, v5, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 178
    .line 179
    .line 180
    move-result-object p0

    .line 181
    check-cast p0, Lxhd;

    .line 182
    .line 183
    const-string v0, "Astrea handler class not found on classpath [news3]"

    .line 184
    .line 185
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 186
    .line 187
    .line 188
    :cond_5
    :goto_0
    :try_start_3
    invoke-static {}, Losq;->c()Losq;

    .line 189
    .line 190
    .line 191
    move-result-object p0

    .line 192
    if-nez v2, :cond_6

    .line 193
    .line 194
    invoke-static {}, Lqht;->b()Lqhw;

    .line 195
    .line 196
    .line 197
    move-result-object v2

    .line 198
    :cond_6
    invoke-virtual {p0, v2}, Losq;->d(Lqhw;)Lotg;

    .line 199
    .line 200
    .line 201
    move-result-object v4
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 202
    goto :goto_1

    .line 203
    :catchall_1
    move-exception v0

    .line 204
    move-object p0, v0

    .line 205
    move-object v11, p0

    .line 206
    :try_start_4
    sget-object p0, Lipb;->a:Lxhg;

    .line 207
    .line 208
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 209
    .line 210
    .line 211
    move-result-object v5

    .line 212
    const-string v7, "com/google/android/apps/inputmethod/libs/news3/recognition/p13n/P13nPostProcessor"

    .line 213
    .line 214
    const-string v8, "resolveRequestHandler"

    .line 215
    .line 216
    const-string v6, "Failed to resolve IGenAiRequestHandler from GenAiHandlerFactory [news3]"

    .line 217
    .line 218
    const/16 v9, 0x1d9

    .line 219
    .line 220
    invoke-static/range {v5 .. v11}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 221
    .line 222
    .line 223
    :goto_1
    sput-object v4, Lipb;->c:Lotf;

    .line 224
    .line 225
    :cond_7
    sget-object p0, Lipb;->c:Lotf;

    .line 226
    .line 227
    monitor-exit v3

    .line 228
    move-object v3, p0

    .line 229
    goto :goto_3

    .line 230
    :goto_2
    monitor-exit v3
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 231
    throw p0

    .line 232
    :catchall_2
    move-exception v0

    .line 233
    move-object p0, v0

    .line 234
    goto :goto_2

    .line 235
    :cond_8
    iget-object v0, p0, Liuv;->d:Ljava/lang/Object;

    .line 236
    .line 237
    iget-object v1, p0, Liuv;->c:Ljava/lang/Object;

    .line 238
    .line 239
    iget-object v2, p0, Liuv;->b:Ljava/lang/Object;

    .line 240
    .line 241
    new-instance v3, Liwa;

    .line 242
    .line 243
    iget-object p0, p0, Liuv;->a:Landroid/content/Context;

    .line 244
    .line 245
    check-cast v1, Livu;

    .line 246
    .line 247
    invoke-direct {v3, p0, v2, v1, v0}, Liwa;-><init>(Landroid/content/Context;Lqhw;Livu;Lycf;)V

    .line 248
    .line 249
    .line 250
    :goto_3
    return-object v3
.end method
