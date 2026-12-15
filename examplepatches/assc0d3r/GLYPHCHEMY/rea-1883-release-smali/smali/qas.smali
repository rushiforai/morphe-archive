.class public final Lqas;
.super Landroid/content/BroadcastReceiver;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field public static final a:Lqpc;

.field private static final e:Lxhg;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Ljava/util/concurrent/Executor;

.field public d:Z

.field private final f:Lqhw;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/managedconfig/ManagedConfigs"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lqas;->e:Lxhg;

    .line 8
    .line 9
    new-instance v0, Lqar;

    .line 10
    .line 11
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    sput-object v0, Lqas;->a:Lqpc;

    .line 15
    .line 16
    const-string v1, "ManagedConfigs"

    .line 17
    .line 18
    invoke-static {v1, v0}, Lqpg;->e(Ljava/lang/String;Lqpc;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Landroid/content/BroadcastReceiver;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqas;->b:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lqas;->f:Lqhw;

    .line 7
    .line 8
    sget-boolean p1, Lskm;->b:Z

    .line 9
    .line 10
    if-eqz p1, :cond_0

    .line 11
    .line 12
    sget-object p1, Lyav;->a:Lyav;

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    const/4 p2, 0x2

    .line 20
    invoke-virtual {p1, p2}, Lnqa;->b(I)Lycf;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    :goto_0
    iput-object p1, p0, Lqas;->c:Ljava/util/concurrent/Executor;

    .line 25
    .line 26
    return-void
.end method


# virtual methods
.method public final a()Landroid/os/Bundle;
    .locals 1

    .line 1
    iget-object p0, p0, Lqas;->b:Landroid/content/Context;

    .line 2
    .line 3
    const-string v0, "restrictions"

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Landroid/content/RestrictionsManager;

    .line 10
    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0}, Landroid/content/RestrictionsManager;->getApplicationRestrictions()Landroid/os/Bundle;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 p0, 0x0

    .line 19
    :goto_0
    return-object p0
.end method

.method final b(Landroid/util/Printer;Landroid/os/Bundle;)V
    .locals 6

    .line 1
    if-eqz p2, :cond_1

    .line 2
    .line 3
    invoke-virtual {p2}, Landroid/os/Bundle;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_1

    .line 8
    .line 9
    invoke-virtual {p2}, Landroid/os/Bundle;->keySet()Ljava/util/Set;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    if-eqz v1, :cond_1

    .line 22
    .line 23
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    check-cast v1, Ljava/lang/String;

    .line 28
    .line 29
    invoke-virtual {p2, v1}, Landroid/os/Bundle;->get(Ljava/lang/String;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    instance-of v3, v2, Landroid/os/Bundle;

    .line 34
    .line 35
    if-eqz v3, :cond_0

    .line 36
    .line 37
    check-cast v2, Landroid/os/Bundle;

    .line 38
    .line 39
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    const-string v3, ":"

    .line 44
    .line 45
    invoke-virtual {v1, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    invoke-interface {p1, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    new-instance v1, Loca;

    .line 53
    .line 54
    invoke-direct {v1, p1}, Loca;-><init>(Landroid/util/Printer;)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {p0, v1, v2}, Lqas;->b(Landroid/util/Printer;Landroid/os/Bundle;)V

    .line 58
    .line 59
    .line 60
    goto :goto_1

    .line 61
    :cond_0
    sget-object v3, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 62
    .line 63
    const/4 v4, 0x2

    .line 64
    new-array v4, v4, [Ljava/lang/Object;

    .line 65
    .line 66
    const/4 v5, 0x0

    .line 67
    aput-object v1, v4, v5

    .line 68
    .line 69
    const/4 v1, 0x1

    .line 70
    aput-object v2, v4, v1

    .line 71
    .line 72
    const-string v1, "%s: %s"

    .line 73
    .line 74
    invoke-static {v3, v1, v4}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object v1

    .line 78
    invoke-interface {p1, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    :goto_1
    goto :goto_0

    .line 82
    :cond_1
    return-void
.end method

.method public final c(Landroid/os/Bundle;)V
    .locals 8

    .line 1
    new-instance v0, Lwza;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    .line 5
    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    const/4 v3, 0x1

    .line 9
    if-eqz p1, :cond_2

    .line 10
    .line 11
    invoke-virtual {p1}, Landroid/os/Bundle;->isEmpty()Z

    .line 12
    .line 13
    .line 14
    move-result v4

    .line 15
    if-nez v4, :cond_2

    .line 16
    .line 17
    const-string v4, "preferences"

    .line 18
    .line 19
    invoke-virtual {p1, v4}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 20
    .line 21
    .line 22
    move-result-object v5

    .line 23
    invoke-virtual {p1, v4}, Landroid/os/Bundle;->remove(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {p1}, Landroid/os/Bundle;->keySet()Ljava/util/Set;

    .line 27
    .line 28
    .line 29
    move-result-object v4

    .line 30
    invoke-interface {v4}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 31
    .line 32
    .line 33
    move-result-object v4

    .line 34
    :goto_0
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 35
    .line 36
    .line 37
    move-result v6

    .line 38
    if-eqz v6, :cond_1

    .line 39
    .line 40
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v6

    .line 44
    check-cast v6, Ljava/lang/String;

    .line 45
    .line 46
    invoke-virtual {p1, v6}, Landroid/os/Bundle;->getSerializable(Ljava/lang/String;)Ljava/io/Serializable;

    .line 47
    .line 48
    .line 49
    move-result-object v7

    .line 50
    if-eqz v7, :cond_0

    .line 51
    .line 52
    invoke-virtual {v0, v6, v7}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    :cond_0
    goto :goto_0

    .line 56
    :cond_1
    iput-boolean v3, p0, Lqas;->d:Z

    .line 57
    .line 58
    goto :goto_1

    .line 59
    :cond_2
    iget-boolean p1, p0, Lqas;->d:Z

    .line 60
    .line 61
    if-eqz p1, :cond_b

    .line 62
    .line 63
    iput-boolean v2, p0, Lqas;->d:Z

    .line 64
    .line 65
    const/4 v5, 0x0

    .line 66
    :goto_1
    iget-object p1, p0, Lqas;->f:Lqhw;

    .line 67
    .line 68
    sget-object v4, Lqaw;->a:Lqaw;

    .line 69
    .line 70
    new-array v2, v2, [Ljava/lang/Object;

    .line 71
    .line 72
    invoke-interface {p1, v4, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    new-instance p1, Lwza;

    .line 76
    .line 77
    invoke-direct {p1, v1}, Lwza;-><init>(I)V

    .line 78
    .line 79
    .line 80
    if-eqz v5, :cond_4

    .line 81
    .line 82
    invoke-virtual {v5}, Landroid/os/Bundle;->keySet()Ljava/util/Set;

    .line 83
    .line 84
    .line 85
    move-result-object v1

    .line 86
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 87
    .line 88
    .line 89
    move-result-object v1

    .line 90
    :goto_2
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 91
    .line 92
    .line 93
    move-result v2

    .line 94
    if-eqz v2, :cond_4

    .line 95
    .line 96
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object v2

    .line 100
    check-cast v2, Ljava/lang/String;

    .line 101
    .line 102
    invoke-virtual {v5, v2}, Landroid/os/Bundle;->get(Ljava/lang/String;)Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object v4

    .line 106
    if-eqz v4, :cond_3

    .line 107
    .line 108
    invoke-virtual {p1, v2, v4}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 109
    .line 110
    .line 111
    :cond_3
    goto :goto_2

    .line 112
    :cond_4
    iget-object v1, p0, Lqas;->b:Landroid/content/Context;

    .line 113
    .line 114
    invoke-static {v1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 115
    .line 116
    .line 117
    move-result-object v1

    .line 118
    invoke-virtual {p1, v3}, Lwza;->f(Z)Lwze;

    .line 119
    .line 120
    .line 121
    move-result-object p1

    .line 122
    invoke-virtual {v1, p1, v3}, Lqzm;->af(Lwze;Z)V

    .line 123
    .line 124
    .line 125
    invoke-virtual {v0, v3}, Lwza;->f(Z)Lwze;

    .line 126
    .line 127
    .line 128
    move-result-object p1

    .line 129
    sget-object v3, Lonp;->d:Lonp;

    .line 130
    .line 131
    sget-object v0, Lomk;->a:Lomh;

    .line 132
    .line 133
    new-instance v1, Lomi;

    .line 134
    .line 135
    sget-object v2, Lomq;->a:Lomq;

    .line 136
    .line 137
    const/4 v6, 0x0

    .line 138
    const/4 v7, 0x0

    .line 139
    const/4 v4, 0x1

    .line 140
    const/4 v5, 0x0

    .line 141
    invoke-direct/range {v1 .. v7}, Lomi;-><init>(Lomq;Lonp;ZZLjava/lang/String;Z)V

    .line 142
    .line 143
    .line 144
    const-string v0, "ManagedConfigs.java"

    .line 145
    .line 146
    :try_start_0
    invoke-virtual {p1}, Lwze;->js()Lxaf;

    .line 147
    .line 148
    .line 149
    move-result-object p1

    .line 150
    invoke-virtual {p1}, Lxaf;->k()Lxfo;

    .line 151
    .line 152
    .line 153
    move-result-object p1

    .line 154
    :goto_3
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 155
    .line 156
    .line 157
    move-result v2

    .line 158
    if-eqz v2, :cond_9

    .line 159
    .line 160
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 161
    .line 162
    .line 163
    move-result-object v2

    .line 164
    check-cast v2, Ljava/util/Map$Entry;

    .line 165
    .line 166
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    move-result-object v3

    .line 170
    check-cast v3, Ljava/lang/String;

    .line 171
    .line 172
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    move-result-object v2

    .line 176
    instance-of v4, v2, Ljava/lang/Boolean;

    .line 177
    .line 178
    if-eqz v4, :cond_5

    .line 179
    .line 180
    check-cast v2, Ljava/lang/Boolean;

    .line 181
    .line 182
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 183
    .line 184
    .line 185
    move-result v2

    .line 186
    invoke-virtual {v1, v3, v2}, Lomi;->e(Ljava/lang/String;Z)V

    .line 187
    .line 188
    .line 189
    goto :goto_4

    .line 190
    :cond_5
    instance-of v4, v2, Ljava/lang/Integer;

    .line 191
    .line 192
    if-eqz v4, :cond_6

    .line 193
    .line 194
    check-cast v2, Ljava/lang/Integer;

    .line 195
    .line 196
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 197
    .line 198
    .line 199
    move-result v2

    .line 200
    int-to-long v4, v2

    .line 201
    invoke-virtual {v1, v3, v4, v5}, Lomi;->i(Ljava/lang/String;J)V

    .line 202
    .line 203
    .line 204
    goto :goto_4

    .line 205
    :cond_6
    instance-of v4, v2, Ljava/lang/Float;

    .line 206
    .line 207
    if-eqz v4, :cond_7

    .line 208
    .line 209
    check-cast v2, Ljava/lang/Float;

    .line 210
    .line 211
    invoke-virtual {v2}, Ljava/lang/Float;->floatValue()F

    .line 212
    .line 213
    .line 214
    move-result v2

    .line 215
    float-to-double v4, v2

    .line 216
    invoke-virtual {v1, v3, v4, v5}, Lomi;->g(Ljava/lang/String;D)V

    .line 217
    .line 218
    .line 219
    goto :goto_4

    .line 220
    :cond_7
    instance-of v4, v2, Ljava/lang/String;

    .line 221
    .line 222
    if-eqz v4, :cond_8

    .line 223
    .line 224
    check-cast v2, Ljava/lang/String;

    .line 225
    .line 226
    invoke-virtual {v1, v3, v2}, Lomi;->j(Ljava/lang/String;Ljava/lang/String;)V

    .line 227
    .line 228
    .line 229
    goto :goto_4

    .line 230
    :cond_8
    sget-object v3, Lqas;->e:Lxhg;

    .line 231
    .line 232
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 233
    .line 234
    .line 235
    move-result-object v3

    .line 236
    check-cast v3, Lxhd;

    .line 237
    .line 238
    const-string v4, "com/google/android/libraries/inputmethod/managedconfig/ManagedConfigs"

    .line 239
    .line 240
    const-string v5, "applyToFlags"

    .line 241
    .line 242
    const/16 v6, 0xc0

    .line 243
    .line 244
    invoke-interface {v3, v4, v5, v6, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 245
    .line 246
    .line 247
    move-result-object v3

    .line 248
    check-cast v3, Lxhd;

    .line 249
    .line 250
    const-string v4, "Unsupported type: %s"

    .line 251
    .line 252
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 253
    .line 254
    .line 255
    move-result-object v2

    .line 256
    invoke-interface {v3, v4, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 257
    .line 258
    .line 259
    :goto_4
    goto :goto_3

    .line 260
    :cond_9
    invoke-virtual {v1}, Lomi;->close()V

    .line 261
    .line 262
    .line 263
    iget-boolean p0, p0, Lqas;->d:Z

    .line 264
    .line 265
    sget-object p1, Lqas;->a:Lqpc;

    .line 266
    .line 267
    if-eqz p0, :cond_a

    .line 268
    .line 269
    invoke-static {p1}, Lqpg;->g(Lqpc;)Z

    .line 270
    .line 271
    .line 272
    goto :goto_5

    .line 273
    :cond_a
    invoke-static {p1}, Lqpg;->h(Lqpc;)Z

    .line 274
    .line 275
    .line 276
    :goto_5
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 277
    .line 278
    .line 279
    move-result-object p0

    .line 280
    new-instance p1, Lqba;

    .line 281
    .line 282
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 283
    .line 284
    .line 285
    const-string v0, "ManagedConfigs.reloadApplicationRestrictions->NotificationCenter.notify"

    .line 286
    .line 287
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 288
    .line 289
    .line 290
    :try_start_1
    invoke-virtual {p0, p1}, Lqpm;->k(Lqph;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 291
    .line 292
    .line 293
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 294
    .line 295
    .line 296
    :cond_b
    return-void

    .line 297
    :catchall_0
    move-exception v0

    .line 298
    move-object p0, v0

    .line 299
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 300
    .line 301
    .line 302
    throw p0

    .line 303
    :catchall_1
    move-exception v0

    .line 304
    move-object p0, v0

    .line 305
    :try_start_2
    invoke-virtual {v1}, Lomi;->close()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 306
    .line 307
    .line 308
    goto :goto_6

    .line 309
    :catchall_2
    move-exception v0

    .line 310
    move-object p1, v0

    .line 311
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 312
    .line 313
    .line 314
    :goto_6
    throw p0
.end method

.method public final close()V
    .locals 2

    .line 1
    new-instance v0, Lpyg;

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    invoke-direct {v0, p0, v1}, Lpyg;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lqas;->c:Ljava/util/concurrent/Executor;

    .line 8
    .line 9
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final onReceive(Landroid/content/Context;Landroid/content/Intent;)V
    .locals 0

    .line 1
    new-instance p1, Lpyg;

    .line 2
    .line 3
    const/4 p2, 0x7

    .line 4
    invoke-direct {p1, p0, p2}, Lpyg;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lqas;->c:Ljava/util/concurrent/Executor;

    .line 8
    .line 9
    invoke-interface {p0, p1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method
