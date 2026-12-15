.class public Lpms;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkk;


# static fields
.field public static final a:Lxhg;

.field public static final b:Lwyx;


# instance fields
.field public final c:Landroid/content/Context;

.field public d:Ldla;

.field private final e:Lppj;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/installreferrer/InstallReferrerModule"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lpms;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "utm_content"

    .line 10
    .line 11
    const-string v1, "utm_term"

    .line 12
    .line 13
    const-string v2, "utm_source"

    .line 14
    .line 15
    const-string v3, "utm_medium"

    .line 16
    .line 17
    const-string v4, "utm_campaign"

    .line 18
    .line 19
    invoke-static {v2, v3, v4, v0, v1}, Lwyx;->u(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lpms;->b:Lwyx;

    .line 24
    .line 25
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    .line 1
    new-instance v0, Lppj;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lpms;->c:Landroid/content/Context;

    .line 10
    .line 11
    iput-object v0, p0, Lpms;->e:Lppj;

    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final declared-synchronized a()V
    .locals 6

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    const-string v0, "InstallReferrerModule.java"

    .line 3
    .line 4
    iget-object v1, p0, Lpms;->d:Ldla;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 5
    .line 6
    if-eqz v1, :cond_1

    .line 7
    .line 8
    const/4 v2, 0x3

    .line 9
    const/4 v3, 0x0

    .line 10
    :try_start_1
    iput v2, v1, Ldla;->a:I

    .line 11
    .line 12
    iget-object v2, v1, Ldla;->d:Landroid/content/ServiceConnection;

    .line 13
    .line 14
    if-eqz v2, :cond_0

    .line 15
    .line 16
    iget-object v4, v1, Ldla;->b:Landroid/content/Context;

    .line 17
    .line 18
    invoke-virtual {v4, v2}, Landroid/content/Context;->unbindService(Landroid/content/ServiceConnection;)V

    .line 19
    .line 20
    .line 21
    iput-object v3, v1, Ldla;->d:Landroid/content/ServiceConnection;

    .line 22
    .line 23
    :cond_0
    iput-object v3, v1, Ldla;->e:Llda;
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 24
    .line 25
    :try_start_2
    iput-object v3, p0, Lpms;->d:Ldla;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :catch_0
    move-exception v1

    .line 29
    :try_start_3
    sget-object v2, Lpms;->a:Lxhg;

    .line 30
    .line 31
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    check-cast v2, Lxhd;

    .line 36
    .line 37
    invoke-interface {v2, v1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    check-cast v1, Lxhd;

    .line 42
    .line 43
    const-string v2, "com/google/android/libraries/inputmethod/installreferrer/InstallReferrerModule"

    .line 44
    .line 45
    const-string v4, "safelyEndConnection"

    .line 46
    .line 47
    const/16 v5, 0xa6

    .line 48
    .line 49
    invoke-interface {v1, v2, v4, v5, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    check-cast v0, Lxhd;

    .line 54
    .line 55
    const-string v1, "Error closing InstallReferrerClient."

    .line 56
    .line 57
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 58
    .line 59
    .line 60
    :try_start_4
    iput-object v3, p0, Lpms;->d:Ldla;
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 61
    .line 62
    monitor-exit p0

    .line 63
    goto :goto_1

    .line 64
    :catchall_0
    move-exception v0

    .line 65
    :try_start_5
    iput-object v3, p0, Lpms;->d:Ldla;

    .line 66
    .line 67
    throw v0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 68
    :cond_1
    :goto_0
    monitor-exit p0

    .line 69
    :goto_1
    return-void

    .line 70
    :goto_2
    :try_start_6
    monitor-exit p0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 71
    throw v0

    .line 72
    :catchall_1
    move-exception v0

    .line 73
    goto :goto_2
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 6
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    const/4 p1, 0x0

    .line 2
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 10

    .line 1
    const-string p1, "com.android.vending"

    .line 2
    .line 3
    const-string p2, "InstallReferrerModule.onCreate"

    .line 4
    .line 5
    invoke-static {p2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :try_start_0
    iget-object p2, p0, Lpms;->c:Landroid/content/Context;

    .line 9
    .line 10
    invoke-static {p2}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    const-string v1, "pref_key_referrer_queried"

    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    invoke-virtual {v0, v1, v2, v2}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 18
    .line 19
    .line 20
    move-result v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 21
    const-string v8, "InstallReferrerModule.java"

    .line 22
    .line 23
    if-nez v1, :cond_6

    .line 24
    .line 25
    :try_start_1
    const-string v1, "pref_key_referrer_url"

    .line 26
    .line 27
    const/4 v3, 0x0

    .line 28
    invoke-virtual {v0, v1, v3}, Lcgm;->d(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 33
    .line 34
    .line 35
    move-result v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 36
    if-eqz v0, :cond_6

    .line 37
    .line 38
    if-eqz p2, :cond_5

    .line 39
    .line 40
    :try_start_2
    new-instance v0, Ldla;

    .line 41
    .line 42
    invoke-direct {v0, p2}, Ldla;-><init>(Landroid/content/Context;)V

    .line 43
    .line 44
    .line 45
    iput-object v0, p0, Lpms;->d:Ldla;
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_3
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 46
    .line 47
    :try_start_3
    new-instance p2, Lacjv;

    .line 48
    .line 49
    invoke-direct {p2, p0}, Lacjv;-><init>(Lpms;)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {v0}, Ldla;->a()Z

    .line 53
    .line 54
    .line 55
    move-result v1

    .line 56
    if-eqz v1, :cond_0

    .line 57
    .line 58
    invoke-virtual {p2, v2}, Lacjv;->N(I)V

    .line 59
    .line 60
    .line 61
    goto/16 :goto_0

    .line 62
    .line 63
    :cond_0
    iget v1, v0, Ldla;->a:I

    .line 64
    .line 65
    const/4 v3, 0x3

    .line 66
    const/4 v4, 0x1

    .line 67
    if-ne v1, v4, :cond_1

    .line 68
    .line 69
    const-string p1, "Client is already in the process of connecting to the service."

    .line 70
    .line 71
    invoke-static {p1}, Lfhf;->ak(Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {p2, v3}, Lacjv;->N(I)V

    .line 75
    .line 76
    .line 77
    goto/16 :goto_0

    .line 78
    .line 79
    :cond_1
    if-ne v1, v3, :cond_2

    .line 80
    .line 81
    const-string p1, "Client was already closed and can\'t be reused. Please create another instance."

    .line 82
    .line 83
    invoke-static {p1}, Lfhf;->ak(Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    invoke-virtual {p2, v3}, Lacjv;->N(I)V

    .line 87
    .line 88
    .line 89
    goto/16 :goto_0

    .line 90
    .line 91
    :cond_2
    const-string v1, "com.google.android.finsky.BIND_GET_INSTALL_REFERRER_SERVICE"

    .line 92
    .line 93
    new-instance v3, Landroid/content/Intent;

    .line 94
    .line 95
    invoke-direct {v3, v1}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    const-string v1, "com.google.android.finsky.externalreferrer.GetInstallReferrerService"

    .line 99
    .line 100
    new-instance v5, Landroid/content/ComponentName;

    .line 101
    .line 102
    invoke-direct {v5, p1, v1}, Landroid/content/ComponentName;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 103
    .line 104
    .line 105
    invoke-virtual {v3, v5}, Landroid/content/Intent;->setComponent(Landroid/content/ComponentName;)Landroid/content/Intent;

    .line 106
    .line 107
    .line 108
    iget-object v1, v0, Ldla;->b:Landroid/content/Context;

    .line 109
    .line 110
    invoke-virtual {v1}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 111
    .line 112
    .line 113
    move-result-object v5

    .line 114
    invoke-virtual {v5, v3, v2}, Landroid/content/pm/PackageManager;->queryIntentServices(Landroid/content/Intent;I)Ljava/util/List;

    .line 115
    .line 116
    .line 117
    move-result-object v5

    .line 118
    const/4 v6, 0x2

    .line 119
    if-eqz v5, :cond_4

    .line 120
    .line 121
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    .line 122
    .line 123
    .line 124
    move-result v7

    .line 125
    if-nez v7, :cond_4

    .line 126
    .line 127
    invoke-interface {v5, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object v5

    .line 131
    check-cast v5, Landroid/content/pm/ResolveInfo;

    .line 132
    .line 133
    iget-object v7, v5, Landroid/content/pm/ResolveInfo;->serviceInfo:Landroid/content/pm/ServiceInfo;

    .line 134
    .line 135
    if-eqz v7, :cond_4

    .line 136
    .line 137
    iget-object v7, v5, Landroid/content/pm/ResolveInfo;->serviceInfo:Landroid/content/pm/ServiceInfo;

    .line 138
    .line 139
    iget-object v7, v7, Landroid/content/pm/ServiceInfo;->packageName:Ljava/lang/String;

    .line 140
    .line 141
    iget-object v5, v5, Landroid/content/pm/ResolveInfo;->serviceInfo:Landroid/content/pm/ServiceInfo;

    .line 142
    .line 143
    iget-object v5, v5, Landroid/content/pm/ServiceInfo;->name:Ljava/lang/String;

    .line 144
    .line 145
    invoke-virtual {p1, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 146
    .line 147
    .line 148
    move-result v7

    .line 149
    if-eqz v7, :cond_3

    .line 150
    .line 151
    if-eqz v5, :cond_3

    .line 152
    .line 153
    invoke-virtual {v1}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 154
    .line 155
    .line 156
    move-result-object v1
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_2
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 157
    const/16 v5, 0x80

    .line 158
    .line 159
    :try_start_4
    invoke-virtual {v1, p1, v5}, Landroid/content/pm/PackageManager;->getPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;

    .line 160
    .line 161
    .line 162
    move-result-object p1

    .line 163
    iget p1, p1, Landroid/content/pm/PackageInfo;->versionCode:I
    :try_end_4
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_4 .. :try_end_4} :catch_1
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_2
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 164
    .line 165
    const v1, 0x4d17ab4

    .line 166
    .line 167
    .line 168
    if-lt p1, v1, :cond_3

    .line 169
    .line 170
    :try_start_5
    new-instance p1, Landroid/content/Intent;

    .line 171
    .line 172
    invoke-direct {p1, v3}, Landroid/content/Intent;-><init>(Landroid/content/Intent;)V

    .line 173
    .line 174
    .line 175
    new-instance v1, Ldlb;

    .line 176
    .line 177
    invoke-direct {v1, v0, p2}, Ldlb;-><init>(Ldla;Lacjv;)V

    .line 178
    .line 179
    .line 180
    iput-object v1, v0, Ldla;->d:Landroid/content/ServiceConnection;
    :try_end_5
    .catch Ljava/lang/Exception; {:try_start_5 .. :try_end_5} :catch_2
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 181
    .line 182
    :try_start_6
    iget-object v1, v0, Ldla;->b:Landroid/content/Context;

    .line 183
    .line 184
    iget-object v3, v0, Ldla;->d:Landroid/content/ServiceConnection;

    .line 185
    .line 186
    invoke-virtual {v1, p1, v3, v4}, Landroid/content/Context;->bindService(Landroid/content/Intent;Landroid/content/ServiceConnection;I)Z

    .line 187
    .line 188
    .line 189
    move-result p1
    :try_end_6
    .catch Ljava/lang/SecurityException; {:try_start_6 .. :try_end_6} :catch_0
    .catch Ljava/lang/Exception; {:try_start_6 .. :try_end_6} :catch_2
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 190
    if-nez p1, :cond_7

    .line 191
    .line 192
    :try_start_7
    const-string p1, "Connection to service is blocked."

    .line 193
    .line 194
    invoke-static {p1}, Lfhf;->ak(Ljava/lang/String;)V

    .line 195
    .line 196
    .line 197
    iput v2, v0, Ldla;->a:I

    .line 198
    .line 199
    invoke-virtual {p2, v4}, Lacjv;->N(I)V

    .line 200
    .line 201
    .line 202
    goto/16 :goto_0

    .line 203
    .line 204
    :catch_0
    const-string p1, "No permission to connect to service."

    .line 205
    .line 206
    invoke-static {p1}, Lfhf;->ak(Ljava/lang/String;)V

    .line 207
    .line 208
    .line 209
    iput v2, v0, Ldla;->a:I

    .line 210
    .line 211
    const/4 p1, 0x4

    .line 212
    invoke-virtual {p2, p1}, Lacjv;->N(I)V

    .line 213
    .line 214
    .line 215
    goto :goto_0

    .line 216
    :catch_1
    :cond_3
    const-string p1, "Play Store missing or incompatible. Version 8.3.73 or later required."

    .line 217
    .line 218
    invoke-static {p1}, Lfhf;->ak(Ljava/lang/String;)V

    .line 219
    .line 220
    .line 221
    iput v2, v0, Ldla;->a:I

    .line 222
    .line 223
    invoke-virtual {p2, v6}, Lacjv;->N(I)V

    .line 224
    .line 225
    .line 226
    goto :goto_0

    .line 227
    :cond_4
    iput v2, v0, Ldla;->a:I

    .line 228
    .line 229
    invoke-virtual {p2, v6}, Lacjv;->N(I)V
    :try_end_7
    .catch Ljava/lang/Exception; {:try_start_7 .. :try_end_7} :catch_2
    .catchall {:try_start_7 .. :try_end_7} :catchall_0

    .line 230
    .line 231
    .line 232
    goto :goto_0

    .line 233
    :catch_2
    move-exception v0

    .line 234
    move-object p1, v0

    .line 235
    move-object v9, p1

    .line 236
    :try_start_8
    sget-object p1, Lpms;->a:Lxhg;

    .line 237
    .line 238
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 239
    .line 240
    .line 241
    move-result-object v3

    .line 242
    const-string v5, "com/google/android/libraries/inputmethod/installreferrer/InstallReferrerModule"

    .line 243
    .line 244
    const-string v6, "onCreate"

    .line 245
    .line 246
    const-string v4, "Failed to start InstallReferrerClient connection."

    .line 247
    .line 248
    const/16 v7, 0x59

    .line 249
    .line 250
    invoke-static/range {v3 .. v9}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 251
    .line 252
    .line 253
    invoke-virtual {p0}, Lpms;->a()V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_0

    .line 254
    .line 255
    .line 256
    goto :goto_0

    .line 257
    :cond_5
    :try_start_9
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 258
    .line 259
    const-string p1, "Please provide a valid Context."

    .line 260
    .line 261
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 262
    .line 263
    .line 264
    throw p0
    :try_end_9
    .catch Ljava/lang/Exception; {:try_start_9 .. :try_end_9} :catch_3
    .catchall {:try_start_9 .. :try_end_9} :catchall_0

    .line 265
    :catch_3
    move-exception v0

    .line 266
    move-object p0, v0

    .line 267
    move-object v9, p0

    .line 268
    :try_start_a
    sget-object p0, Lpms;->a:Lxhg;

    .line 269
    .line 270
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 271
    .line 272
    .line 273
    move-result-object v3

    .line 274
    const-string v5, "com/google/android/libraries/inputmethod/installreferrer/InstallReferrerModule"

    .line 275
    .line 276
    const-string v6, "onCreate"

    .line 277
    .line 278
    const-string v4, "Failed to create InstallReferrerClient."

    .line 279
    .line 280
    const/16 v7, 0x42

    .line 281
    .line 282
    invoke-static/range {v3 .. v9}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 283
    .line 284
    .line 285
    goto :goto_0

    .line 286
    :cond_6
    sget-object p0, Lpms;->a:Lxhg;

    .line 287
    .line 288
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 289
    .line 290
    .line 291
    move-result-object p0

    .line 292
    check-cast p0, Lxhd;

    .line 293
    .line 294
    const-string p1, "com/google/android/libraries/inputmethod/installreferrer/InstallReferrerModule"

    .line 295
    .line 296
    const-string p2, "onCreate"

    .line 297
    .line 298
    const/16 v0, 0x3b

    .line 299
    .line 300
    invoke-interface {p0, p1, p2, v0, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 301
    .line 302
    .line 303
    move-result-object p0

    .line 304
    check-cast p0, Lxhd;

    .line 305
    .line 306
    const-string p1, "Play install referrer already queried or referrer URL already present."

    .line 307
    .line 308
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_0

    .line 309
    .line 310
    .line 311
    :cond_7
    :goto_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 312
    .line 313
    .line 314
    return-void

    .line 315
    :catchall_0
    move-exception v0

    .line 316
    move-object p0, v0

    .line 317
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 318
    .line 319
    .line 320
    throw p0
.end method

.method public final gc()V
    .locals 1

    .line 1
    const-string v0, "InstallReferrerModule.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-virtual {p0}, Lpms;->a()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 7
    .line 8
    .line 9
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 10
    .line 11
    .line 12
    return-void

    .line 13
    :catchall_0
    move-exception p0

    .line 14
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 15
    .line 16
    .line 17
    throw p0
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "InstallReferrerModule"

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
