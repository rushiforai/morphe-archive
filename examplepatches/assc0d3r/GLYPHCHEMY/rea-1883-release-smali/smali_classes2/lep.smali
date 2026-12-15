.class public Llep;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Landroid/content/ComponentName;

.field public static final b:[Ljava/lang/String;

.field public static final c:Ljava/lang/String;

.field public static final d:Lueq;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com.google.work"

    .line 2
    .line 3
    const-string v1, "cn.google"

    .line 4
    .line 5
    const-string v2, "com.google"

    .line 6
    .line 7
    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    sput-object v0, Llep;->b:[Ljava/lang/String;

    .line 12
    .line 13
    const-string v0, "androidPackageName"

    .line 14
    .line 15
    sput-object v0, Llep;->c:Ljava/lang/String;

    .line 16
    .line 17
    new-instance v0, Landroid/content/ComponentName;

    .line 18
    .line 19
    const-string v1, "com.google.android.gms"

    .line 20
    .line 21
    const-string v2, "com.google.android.gms.auth.GetToken"

    .line 22
    .line 23
    invoke-direct {v0, v1, v2}, Landroid/content/ComponentName;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    sput-object v0, Llep;->a:Landroid/content/ComponentName;

    .line 27
    .line 28
    const-string v0, "GoogleAuthUtil"

    .line 29
    .line 30
    filled-new-array {v0}, [Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    new-instance v1, Lueq;

    .line 35
    .line 36
    const-string v2, "Auth"

    .line 37
    .line 38
    invoke-direct {v1, v2, v0}, Lueq;-><init>(Ljava/lang/String;[Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    sput-object v1, Llep;->d:Lueq;

    .line 42
    .line 43
    return-void
.end method

.method public static a(Landroid/content/Context;Landroid/accounts/Account;Ljava/lang/String;Landroid/os/Bundle;)Ljava/lang/String;
    .locals 10

    .line 1
    invoke-static {p1}, Llep;->c(Landroid/accounts/Account;)V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 5
    .line 6
    .line 7
    move-result-wide v3

    .line 8
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 9
    .line 10
    .line 11
    move-result-wide v7

    .line 12
    invoke-static {p0}, Lvcz;->c(Landroid/content/Context;)V

    .line 13
    .line 14
    .line 15
    new-instance v1, Llxg;

    .line 16
    .line 17
    invoke-direct {v1, p0}, Llxg;-><init>(Landroid/content/Context;)V

    .line 18
    .line 19
    .line 20
    :try_start_0
    const-string v0, "Calling this from your main thread can lead to deadlock"

    .line 21
    .line 22
    invoke-static {v0}, Llqe;->ap(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    const-string v0, "Scope cannot be empty or null."

    .line 26
    .line 27
    invoke-static {p2, v0}, Llqe;->at(Ljava/lang/String;Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    invoke-static {p1}, Llep;->c(Landroid/accounts/Account;)V

    .line 31
    .line 32
    .line 33
    invoke-static {p0}, Llep;->b(Landroid/content/Context;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_2

    .line 34
    .line 35
    .line 36
    move-wide v8, v7

    .line 37
    move-wide v6, v3

    .line 38
    :try_start_1
    new-instance v3, Landroid/os/Bundle;

    .line 39
    .line 40
    invoke-direct {v3, p3}, Landroid/os/Bundle;-><init>(Landroid/os/Bundle;)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationInfo()Landroid/content/pm/ApplicationInfo;

    .line 44
    .line 45
    .line 46
    move-result-object p3

    .line 47
    iget-object p3, p3, Landroid/content/pm/ApplicationInfo;->packageName:Ljava/lang/String;

    .line 48
    .line 49
    const-string v0, "clientPackageName"

    .line 50
    .line 51
    invoke-virtual {v3, v0, p3}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    sget-object v0, Llep;->c:Ljava/lang/String;

    .line 55
    .line 56
    invoke-virtual {v3, v0}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 61
    .line 62
    .line 63
    move-result v2

    .line 64
    if-eqz v2, :cond_0

    .line 65
    .line 66
    invoke-virtual {v3, v0, p3}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    :cond_0
    const-string p3, "service_connection_start_time_millis"

    .line 70
    .line 71
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 72
    .line 73
    .line 74
    move-result-wide v4

    .line 75
    invoke-virtual {v3, p3, v4, v5}, Landroid/os/Bundle;->putLong(Ljava/lang/String;J)V

    .line 76
    .line 77
    .line 78
    new-instance v0, Lleo;
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    .line 79
    .line 80
    move-object v4, p0

    .line 81
    move-object v2, p2

    .line 82
    move-object v5, v1

    .line 83
    move-object v1, p1

    .line 84
    :try_start_2
    invoke-direct/range {v0 .. v9}, Lleo;-><init>(Landroid/accounts/Account;Ljava/lang/String;Landroid/os/Bundle;Landroid/content/Context;Llxg;JJ)V
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0

    .line 85
    .line 86
    .line 87
    move-object v1, v5

    .line 88
    :try_start_3
    sget-object p0, Llep;->a:Landroid/content/ComponentName;

    .line 89
    .line 90
    invoke-static {v4, p0, v0}, Llep;->d(Landroid/content/Context;Landroid/content/ComponentName;Lleo;)Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object p0
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_1

    .line 94
    check-cast p0, Lcom/google/android/gms/auth/TokenData;

    .line 95
    .line 96
    iget-object p0, p0, Lcom/google/android/gms/auth/TokenData;->b:Ljava/lang/String;

    .line 97
    .line 98
    return-object p0

    .line 99
    :catch_0
    move-exception v0

    .line 100
    move-object v1, v5

    .line 101
    goto :goto_0

    .line 102
    :catch_1
    move-exception v0

    .line 103
    goto :goto_0

    .line 104
    :catch_2
    move-exception v0

    .line 105
    move-wide v8, v7

    .line 106
    move-wide v6, v3

    .line 107
    :goto_0
    move-object p0, v0

    .line 108
    const/16 v2, 0xd

    .line 109
    .line 110
    move-wide v3, v6

    .line 111
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 112
    .line 113
    .line 114
    move-result-wide v5

    .line 115
    move-wide v7, v8

    .line 116
    invoke-virtual/range {v1 .. v8}, Llxg;->a(IJJJ)V

    .line 117
    .line 118
    .line 119
    throw p0
.end method

.method public static b(Landroid/content/Context;)V
    .locals 3

    .line 1
    :try_start_0
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const v0, 0x802c80

    .line 6
    .line 7
    .line 8
    invoke-static {p0, v0}, Lliu;->c(Landroid/content/Context;I)V
    :try_end_0
    .catch Llit; {:try_start_0 .. :try_end_0} :catch_2
    .catch Llis; {:try_start_0 .. :try_end_0} :catch_1
    .catch Lcom/google/android/gms/common/GooglePlayServicesIncorrectManifestValueException; {:try_start_0 .. :try_end_0} :catch_0

    .line 9
    .line 10
    .line 11
    return-void

    .line 12
    :catch_0
    move-exception p0

    .line 13
    goto :goto_0

    .line 14
    :catch_1
    move-exception p0

    .line 15
    :goto_0
    new-instance v0, Llem;

    .line 16
    .line 17
    invoke-virtual {p0}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-direct {v0, v1, p0}, Llem;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 22
    .line 23
    .line 24
    throw v0

    .line 25
    :catch_2
    move-exception p0

    .line 26
    new-instance v0, Lleq;

    .line 27
    .line 28
    invoke-virtual {p0}, Llit;->getMessage()Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    new-instance v2, Landroid/content/Intent;

    .line 33
    .line 34
    iget-object p0, p0, Llix;->a:Landroid/content/Intent;

    .line 35
    .line 36
    invoke-direct {v2, p0}, Landroid/content/Intent;-><init>(Landroid/content/Intent;)V

    .line 37
    .line 38
    .line 39
    invoke-direct {v0, v1}, Lleq;-><init>(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    throw v0
.end method

.method private static c(Landroid/accounts/Account;)V
    .locals 4

    .line 1
    iget-object v0, p0, Landroid/accounts/Account;->name:Ljava/lang/String;

    .line 2
    .line 3
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_2

    .line 8
    .line 9
    sget-object v0, Llep;->b:[Ljava/lang/String;

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    :goto_0
    const/4 v2, 0x3

    .line 13
    if-ge v1, v2, :cond_1

    .line 14
    .line 15
    aget-object v2, v0, v1

    .line 16
    .line 17
    iget-object v3, p0, Landroid/accounts/Account;->type:Ljava/lang/String;

    .line 18
    .line 19
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    if-eqz v2, :cond_0

    .line 24
    .line 25
    return-void

    .line 26
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 30
    .line 31
    const-string v0, "Account type not supported"

    .line 32
    .line 33
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    throw p0

    .line 37
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 38
    .line 39
    const-string v0, "Account name cannot be empty!"

    .line 40
    .line 41
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    throw p0
.end method

.method private static d(Landroid/content/Context;Landroid/content/ComponentName;Lleo;)Ljava/lang/Object;
    .locals 23

    .line 1
    move-object/from16 v1, p1

    .line 2
    .line 3
    move-object/from16 v0, p2

    .line 4
    .line 5
    const-string v2, "Error on service connection."

    .line 6
    .line 7
    const-string v3, "GoogleAuthUtil"

    .line 8
    .line 9
    new-instance v4, Llhw;

    .line 10
    .line 11
    invoke-direct {v4}, Llhw;-><init>()V

    .line 12
    .line 13
    .line 14
    invoke-static/range {p0 .. p0}, Llng;->b(Landroid/content/Context;)Llng;

    .line 15
    .line 16
    .line 17
    move-result-object v5

    .line 18
    const/4 v6, 0x1

    .line 19
    :try_start_0
    new-instance v8, Llnf;

    .line 20
    .line 21
    invoke-direct {v8, v1}, Llnf;-><init>(Landroid/content/ComponentName;)V

    .line 22
    .line 23
    .line 24
    const/4 v9, 0x0

    .line 25
    invoke-virtual {v5, v8, v4, v3, v9}, Llng;->c(Llnf;Landroid/content/ServiceConnection;Ljava/lang/String;Ljava/util/concurrent/Executor;)Llhx;

    .line 26
    .line 27
    .line 28
    move-result-object v8

    .line 29
    invoke-virtual {v8}, Llhx;->d()Z

    .line 30
    .line 31
    .line 32
    move-result v8
    :try_end_0
    .catch Ljava/lang/SecurityException; {:try_start_0 .. :try_end_0} :catch_3

    .line 33
    if-eqz v8, :cond_12

    .line 34
    .line 35
    :try_start_1
    const-string v8, "BlockingServiceConnection.getService() called on main thread"

    .line 36
    .line 37
    invoke-static {v8}, Llqe;->ap(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    iget-boolean v8, v4, Llhw;->a:Z

    .line 41
    .line 42
    if-nez v8, :cond_11

    .line 43
    .line 44
    iput-boolean v6, v4, Llhw;->a:Z

    .line 45
    .line 46
    iget-object v8, v4, Llhw;->b:Ljava/util/concurrent/BlockingQueue;

    .line 47
    .line 48
    invoke-interface {v8}, Ljava/util/concurrent/BlockingQueue;->take()Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v8

    .line 52
    check-cast v8, Landroid/os/IBinder;

    .line 53
    .line 54
    iget-object v10, v0, Lleo;->a:Landroid/accounts/Account;

    .line 55
    .line 56
    iget-object v11, v0, Lleo;->b:Ljava/lang/String;

    .line 57
    .line 58
    iget-object v12, v0, Lleo;->c:Landroid/os/Bundle;

    .line 59
    .line 60
    iget-object v13, v0, Lleo;->d:Landroid/content/Context;

    .line 61
    .line 62
    iget-object v14, v0, Lleo;->g:Llxg;

    .line 63
    .line 64
    move/from16 p0, v6

    .line 65
    .line 66
    const/16 v22, 0x0

    .line 67
    .line 68
    iget-wide v6, v0, Lleo;->e:J

    .line 69
    .line 70
    move-object/from16 v16, v10

    .line 71
    .line 72
    iget-wide v9, v0, Lleo;->f:J

    .line 73
    .line 74
    if-nez v8, :cond_0

    .line 75
    .line 76
    const/4 v0, 0x0

    .line 77
    goto :goto_0

    .line 78
    :cond_0
    const-string v0, "com.google.android.auth.IAuthManagerService"

    .line 79
    .line 80
    invoke-interface {v8, v0}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    instance-of v15, v0, Llac;

    .line 85
    .line 86
    if-eqz v15, :cond_1

    .line 87
    .line 88
    check-cast v0, Llac;

    .line 89
    .line 90
    goto :goto_0

    .line 91
    :cond_1
    new-instance v0, Llac;

    .line 92
    .line 93
    invoke-direct {v0, v8}, Llac;-><init>(Landroid/os/IBinder;)V

    .line 94
    .line 95
    .line 96
    :goto_0
    invoke-virtual {v0}, Lemk;->a()Landroid/os/Parcel;

    .line 97
    .line 98
    .line 99
    move-result-object v8

    .line 100
    move-object/from16 v15, v16

    .line 101
    .line 102
    invoke-static {v8, v15}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 103
    .line 104
    .line 105
    invoke-virtual {v8, v11}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    invoke-static {v8, v12}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 109
    .line 110
    .line 111
    const/4 v11, 0x5

    .line 112
    invoke-virtual {v0, v11, v8}, Lemk;->A(ILandroid/os/Parcel;)Landroid/os/Parcel;

    .line 113
    .line 114
    .line 115
    move-result-object v0

    .line 116
    sget-object v8, Landroid/os/Bundle;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 117
    .line 118
    invoke-static {v0, v8}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 119
    .line 120
    .line 121
    move-result-object v8

    .line 122
    check-cast v8, Landroid/os/Bundle;

    .line 123
    .line 124
    invoke-virtual {v0}, Landroid/os/Parcel;->recycle()V

    .line 125
    .line 126
    .line 127
    if-eqz v8, :cond_10

    .line 128
    .line 129
    const-class v0, Lcom/google/android/gms/auth/TokenData;

    .line 130
    .line 131
    const-string v11, "tokenDetails"

    .line 132
    .line 133
    invoke-virtual {v0}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 134
    .line 135
    .line 136
    move-result-object v12

    .line 137
    if-eqz v12, :cond_2

    .line 138
    .line 139
    invoke-virtual {v8, v12}, Landroid/os/Bundle;->setClassLoader(Ljava/lang/ClassLoader;)V

    .line 140
    .line 141
    .line 142
    :cond_2
    invoke-virtual {v8, v11}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 143
    .line 144
    .line 145
    move-result-object v11

    .line 146
    if-nez v11, :cond_3

    .line 147
    .line 148
    const/4 v0, 0x0

    .line 149
    goto :goto_1

    .line 150
    :cond_3
    if-eqz v12, :cond_4

    .line 151
    .line 152
    invoke-virtual {v11, v12}, Landroid/os/Bundle;->setClassLoader(Ljava/lang/ClassLoader;)V

    .line 153
    .line 154
    .line 155
    :cond_4
    const-string v12, "TokenData"

    .line 156
    .line 157
    invoke-static {v11, v12, v0}, Lbon;->t(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    move-result-object v0

    .line 161
    check-cast v0, Lcom/google/android/gms/auth/TokenData;

    .line 162
    .line 163
    :goto_1
    if-eqz v0, :cond_5

    .line 164
    .line 165
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 166
    .line 167
    .line 168
    move-result-wide v18

    .line 169
    const/4 v15, 0x0

    .line 170
    move-wide/from16 v16, v6

    .line 171
    .line 172
    move-wide/from16 v20, v9

    .line 173
    .line 174
    invoke-virtual/range {v14 .. v21}, Llxg;->a(IJJJ)V
    :try_end_1
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_1 .. :try_end_1} :catch_2
    .catch Landroid/os/RemoteException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/InterruptedException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 175
    .line 176
    .line 177
    invoke-virtual {v5, v1, v4}, Llng;->e(Landroid/content/ComponentName;Landroid/content/ServiceConnection;)V

    .line 178
    .line 179
    .line 180
    return-object v0

    .line 181
    :cond_5
    move-wide/from16 v16, v6

    .line 182
    .line 183
    move-wide/from16 v20, v9

    .line 184
    .line 185
    :try_start_2
    const-string v0, "Error"

    .line 186
    .line 187
    invoke-virtual {v8, v0}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 188
    .line 189
    .line 190
    move-result-object v0

    .line 191
    const-string v6, "userRecoveryIntent"

    .line 192
    .line 193
    const-class v7, Landroid/content/Intent;

    .line 194
    .line 195
    invoke-static {v8, v6, v7}, Lbon;->t(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 196
    .line 197
    .line 198
    move-result-object v6

    .line 199
    check-cast v6, Landroid/content/Intent;

    .line 200
    .line 201
    const-string v7, "userRecoveryPendingIntent"

    .line 202
    .line 203
    const-class v9, Landroid/app/PendingIntent;

    .line 204
    .line 205
    invoke-static {v8, v7, v9}, Lbon;->t(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 206
    .line 207
    .line 208
    move-result-object v7

    .line 209
    check-cast v7, Landroid/app/PendingIntent;

    .line 210
    .line 211
    const v8, 0xc15c

    .line 212
    .line 213
    .line 214
    :goto_2
    const v9, 0xc350

    .line 215
    .line 216
    .line 217
    if-ge v8, v9, :cond_7

    .line 218
    .line 219
    const v9, 0x78e8b

    .line 220
    .line 221
    .line 222
    if-eq v8, v9, :cond_6

    .line 223
    .line 224
    packed-switch v8, :pswitch_data_0

    .line 225
    .line 226
    .line 227
    packed-switch v8, :pswitch_data_1

    .line 228
    .line 229
    .line 230
    packed-switch v8, :pswitch_data_2

    .line 231
    .line 232
    .line 233
    packed-switch v8, :pswitch_data_3

    .line 234
    .line 235
    .line 236
    packed-switch v8, :pswitch_data_4

    .line 237
    .line 238
    .line 239
    invoke-static {v8}, Llqe;->aB(I)Ljava/lang/String;

    .line 240
    .line 241
    .line 242
    move-result-object v9

    .line 243
    goto/16 :goto_3

    .line 244
    .line 245
    :pswitch_0
    const-string v9, "CapabilityResponseFailedToSync"

    .line 246
    .line 247
    goto/16 :goto_3

    .line 248
    .line 249
    :pswitch_1
    const-string v9, "CapabilityResponseUnknownCapability"

    .line 250
    .line 251
    goto/16 :goto_3

    .line 252
    .line 253
    :pswitch_2
    const-string v9, "CapabilityResponseRequestFailed"

    .line 254
    .line 255
    goto/16 :goto_3

    .line 256
    .line 257
    :pswitch_3
    const-string v9, "CapabilityResponseNotPermitted"

    .line 258
    .line 259
    goto/16 :goto_3

    .line 260
    .line 261
    :pswitch_4
    const-string v9, "CapabilityResponseNo"

    .line 262
    .line 263
    goto/16 :goto_3

    .line 264
    .line 265
    :pswitch_5
    const-string v9, "CapabilityResponseYes"

    .line 266
    .line 267
    goto/16 :goto_3

    .line 268
    .line 269
    :pswitch_6
    const-string v9, "NetworkError"

    .line 270
    .line 271
    goto/16 :goto_3

    .line 272
    .line 273
    :pswitch_7
    const-string v9, "BadAuthentication"

    .line 274
    .line 275
    goto/16 :goto_3

    .line 276
    .line 277
    :pswitch_8
    const-string v9, "AuthBindingError"

    .line 278
    .line 279
    goto/16 :goto_3

    .line 280
    .line 281
    :pswitch_9
    const-string v9, "AuthSecurityError"

    .line 282
    .line 283
    goto/16 :goto_3

    .line 284
    .line 285
    :pswitch_a
    const-string v9, "DeviceManagementRequiredOrSyncDisabled"

    .line 286
    .line 287
    goto :goto_3

    .line 288
    :pswitch_b
    const-string v9, "DeviceManagementRequired"

    .line 289
    .line 290
    goto :goto_3

    .line 291
    :pswitch_c
    const-string v9, "DeviceManagementScreenlockRequired"

    .line 292
    .line 293
    goto :goto_3

    .line 294
    :pswitch_d
    const-string v9, "DeviceManagementDeactivated"

    .line 295
    .line 296
    goto :goto_3

    .line 297
    :pswitch_e
    const-string v9, "DeviceManagementAdminPendingApproval"

    .line 298
    .line 299
    goto :goto_3

    .line 300
    :pswitch_f
    const-string v9, "DeviceManagementAdminBlocked"

    .line 301
    .line 302
    goto :goto_3

    .line 303
    :pswitch_10
    const-string v9, "DeviceManagementSyncDisabled"

    .line 304
    .line 305
    goto :goto_3

    .line 306
    :pswitch_11
    const-string v9, "DeviceManagementInternalError"

    .line 307
    .line 308
    goto :goto_3

    .line 309
    :pswitch_12
    const-string v9, "ThirdPartyDeviceManagementRequired"

    .line 310
    .line 311
    goto :goto_3

    .line 312
    :pswitch_13
    const-string v9, "UnregisteredOnApiConsole"

    .line 313
    .line 314
    goto :goto_3

    .line 315
    :pswitch_14
    const-string v9, "InvalidAudience"

    .line 316
    .line 317
    goto :goto_3

    .line 318
    :pswitch_15
    const-string v9, "RestrictedClient"

    .line 319
    .line 320
    goto :goto_3

    .line 321
    :pswitch_16
    const-string v9, "UserCancel"

    .line 322
    .line 323
    goto :goto_3

    .line 324
    :pswitch_17
    const-string v9, "NeedsBrowser"

    .line 325
    .line 326
    goto :goto_3

    .line 327
    :pswitch_18
    const-string v9, "NeedsTwoFactorAuth"

    .line 328
    .line 329
    goto :goto_3

    .line 330
    :pswitch_19
    const-string v9, "EmptyConsumerPackageOrSignature"

    .line 331
    .line 332
    goto :goto_3

    .line 333
    :pswitch_1a
    const-string v9, "InvalidRequest"

    .line 334
    .line 335
    goto :goto_3

    .line 336
    :pswitch_1b
    const-string v9, "ServiceUnavailable"

    .line 337
    .line 338
    goto :goto_3

    .line 339
    :pswitch_1c
    const-string v9, "UnknownError"

    .line 340
    .line 341
    goto :goto_3

    .line 342
    :pswitch_1d
    const-string v9, "PermissionDenied"

    .line 343
    .line 344
    goto :goto_3

    .line 345
    :pswitch_1e
    const-string v9, "NeedRemoteConsent"

    .line 346
    .line 347
    goto :goto_3

    .line 348
    :pswitch_1f
    const-string v9, "NeedPermission"

    .line 349
    .line 350
    goto :goto_3

    .line 351
    :pswitch_20
    const-string v9, "InvalidScope"

    .line 352
    .line 353
    goto :goto_3

    .line 354
    :pswitch_21
    const-string v9, "AppSuspended"

    .line 355
    .line 356
    goto :goto_3

    .line 357
    :pswitch_22
    const-string v9, "AccountNotPresent"

    .line 358
    .line 359
    goto :goto_3

    .line 360
    :cond_6
    const-string v9, "DeviceManagementStaleSyncRequired"

    .line 361
    .line 362
    :goto_3
    invoke-virtual {v9, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 363
    .line 364
    .line 365
    move-result v9

    .line 366
    if-nez v9, :cond_8

    .line 367
    .line 368
    add-int/lit8 v8, v8, 0x1

    .line 369
    .line 370
    goto/16 :goto_2

    .line 371
    .line 372
    :cond_7
    const/16 v8, 0xd

    .line 373
    .line 374
    :cond_8
    move v15, v8

    .line 375
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 376
    .line 377
    .line 378
    move-result-wide v18

    .line 379
    invoke-virtual/range {v14 .. v21}, Llxg;->a(IJJJ)V

    .line 380
    .line 381
    .line 382
    const-string v8, "getTokenWithDetails"

    .line 383
    .line 384
    invoke-static {}, Llft;->values()[Llft;

    .line 385
    .line 386
    .line 387
    move-result-object v9

    .line 388
    array-length v10, v9

    .line 389
    move/from16 v11, v22

    .line 390
    .line 391
    :goto_4
    if-ge v11, v10, :cond_9

    .line 392
    .line 393
    aget-object v12, v9, v11

    .line 394
    .line 395
    iget-object v14, v12, Llft;->al:Ljava/lang/String;

    .line 396
    .line 397
    invoke-virtual {v14, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 398
    .line 399
    .line 400
    move-result v14

    .line 401
    if-nez v14, :cond_a

    .line 402
    .line 403
    add-int/lit8 v11, v11, 0x1

    .line 404
    .line 405
    goto :goto_4

    .line 406
    :cond_9
    sget-object v12, Llft;->o:Llft;

    .line 407
    .line 408
    :cond_a
    sget-object v9, Llep;->d:Lueq;

    .line 409
    .line 410
    const-string v10, "[GoogleAuthUtil] error status:%s with method:%s"

    .line 411
    .line 412
    const/4 v11, 0x2

    .line 413
    new-array v14, v11, [Ljava/lang/Object;

    .line 414
    .line 415
    aput-object v12, v14, v22

    .line 416
    .line 417
    aput-object v8, v14, p0

    .line 418
    .line 419
    invoke-static {v10, v14}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 420
    .line 421
    .line 422
    move-result-object v10

    .line 423
    move/from16 v14, v22

    .line 424
    .line 425
    new-array v15, v14, [Ljava/lang/Object;

    .line 426
    .line 427
    invoke-virtual {v9, v10, v15}, Lueq;->d(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 428
    .line 429
    .line 430
    sget-object v10, Llft;->i:Llft;

    .line 431
    .line 432
    invoke-virtual {v10, v12}, Llft;->equals(Ljava/lang/Object;)Z

    .line 433
    .line 434
    .line 435
    move-result v10

    .line 436
    if-nez v10, :cond_c

    .line 437
    .line 438
    sget-object v10, Llft;->s:Llft;

    .line 439
    .line 440
    invoke-virtual {v10, v12}, Llft;->equals(Ljava/lang/Object;)Z

    .line 441
    .line 442
    .line 443
    move-result v10

    .line 444
    if-nez v10, :cond_c

    .line 445
    .line 446
    sget-object v10, Llft;->w:Llft;

    .line 447
    .line 448
    invoke-virtual {v10, v12}, Llft;->equals(Ljava/lang/Object;)Z

    .line 449
    .line 450
    .line 451
    move-result v10

    .line 452
    if-nez v10, :cond_c

    .line 453
    .line 454
    sget-object v10, Llft;->x:Llft;

    .line 455
    .line 456
    invoke-virtual {v10, v12}, Llft;->equals(Ljava/lang/Object;)Z

    .line 457
    .line 458
    .line 459
    move-result v10

    .line 460
    if-nez v10, :cond_c

    .line 461
    .line 462
    sget-object v10, Llft;->n:Llft;

    .line 463
    .line 464
    invoke-virtual {v10, v12}, Llft;->equals(Ljava/lang/Object;)Z

    .line 465
    .line 466
    .line 467
    move-result v10

    .line 468
    if-nez v10, :cond_c

    .line 469
    .line 470
    sget-object v10, Llft;->z:Llft;

    .line 471
    .line 472
    invoke-virtual {v10, v12}, Llft;->equals(Ljava/lang/Object;)Z

    .line 473
    .line 474
    .line 475
    move-result v10

    .line 476
    if-nez v10, :cond_c

    .line 477
    .line 478
    sget-object v10, Llft;->N:Llft;

    .line 479
    .line 480
    invoke-virtual {v10, v12}, Llft;->equals(Ljava/lang/Object;)Z

    .line 481
    .line 482
    .line 483
    move-result v10

    .line 484
    if-nez v10, :cond_c

    .line 485
    .line 486
    sget-object v10, Llft;->F:Llft;

    .line 487
    .line 488
    invoke-virtual {v10, v12}, Llft;->equals(Ljava/lang/Object;)Z

    .line 489
    .line 490
    .line 491
    move-result v10

    .line 492
    if-nez v10, :cond_c

    .line 493
    .line 494
    sget-object v10, Llft;->G:Llft;

    .line 495
    .line 496
    invoke-virtual {v10, v12}, Llft;->equals(Ljava/lang/Object;)Z

    .line 497
    .line 498
    .line 499
    move-result v10

    .line 500
    if-nez v10, :cond_c

    .line 501
    .line 502
    sget-object v10, Llft;->H:Llft;

    .line 503
    .line 504
    invoke-virtual {v10, v12}, Llft;->equals(Ljava/lang/Object;)Z

    .line 505
    .line 506
    .line 507
    move-result v10

    .line 508
    if-nez v10, :cond_c

    .line 509
    .line 510
    sget-object v10, Llft;->I:Llft;

    .line 511
    .line 512
    invoke-virtual {v10, v12}, Llft;->equals(Ljava/lang/Object;)Z

    .line 513
    .line 514
    .line 515
    move-result v10

    .line 516
    if-nez v10, :cond_c

    .line 517
    .line 518
    sget-object v10, Llft;->J:Llft;

    .line 519
    .line 520
    invoke-virtual {v10, v12}, Llft;->equals(Ljava/lang/Object;)Z

    .line 521
    .line 522
    .line 523
    move-result v10

    .line 524
    if-nez v10, :cond_c

    .line 525
    .line 526
    sget-object v10, Llft;->K:Llft;

    .line 527
    .line 528
    invoke-virtual {v10, v12}, Llft;->equals(Ljava/lang/Object;)Z

    .line 529
    .line 530
    .line 531
    move-result v10

    .line 532
    if-nez v10, :cond_c

    .line 533
    .line 534
    sget-object v10, Llft;->M:Llft;

    .line 535
    .line 536
    invoke-virtual {v10, v12}, Llft;->equals(Ljava/lang/Object;)Z

    .line 537
    .line 538
    .line 539
    move-result v10

    .line 540
    if-nez v10, :cond_c

    .line 541
    .line 542
    sget-object v10, Llft;->E:Llft;

    .line 543
    .line 544
    invoke-virtual {v10, v12}, Llft;->equals(Ljava/lang/Object;)Z

    .line 545
    .line 546
    .line 547
    move-result v10

    .line 548
    if-nez v10, :cond_c

    .line 549
    .line 550
    sget-object v10, Llft;->L:Llft;

    .line 551
    .line 552
    invoke-virtual {v10, v12}, Llft;->equals(Ljava/lang/Object;)Z

    .line 553
    .line 554
    .line 555
    move-result v10

    .line 556
    if-nez v10, :cond_c

    .line 557
    .line 558
    sget-object v6, Llft;->e:Llft;

    .line 559
    .line 560
    invoke-virtual {v6, v12}, Llft;->equals(Ljava/lang/Object;)Z

    .line 561
    .line 562
    .line 563
    move-result v6

    .line 564
    if-nez v6, :cond_b

    .line 565
    .line 566
    sget-object v6, Llft;->f:Llft;

    .line 567
    .line 568
    invoke-virtual {v6, v12}, Llft;->equals(Ljava/lang/Object;)Z

    .line 569
    .line 570
    .line 571
    move-result v6

    .line 572
    if-nez v6, :cond_b

    .line 573
    .line 574
    sget-object v6, Llft;->g:Llft;

    .line 575
    .line 576
    invoke-virtual {v6, v12}, Llft;->equals(Ljava/lang/Object;)Z

    .line 577
    .line 578
    .line 579
    move-result v6

    .line 580
    if-nez v6, :cond_b

    .line 581
    .line 582
    sget-object v6, Llft;->af:Llft;

    .line 583
    .line 584
    invoke-virtual {v6, v12}, Llft;->equals(Ljava/lang/Object;)Z

    .line 585
    .line 586
    .line 587
    move-result v6

    .line 588
    if-nez v6, :cond_b

    .line 589
    .line 590
    new-instance v6, Llem;

    .line 591
    .line 592
    invoke-direct {v6, v0}, Llem;-><init>(Ljava/lang/String;)V

    .line 593
    .line 594
    .line 595
    throw v6

    .line 596
    :cond_b
    new-instance v6, Ljava/io/IOException;

    .line 597
    .line 598
    invoke-direct {v6, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 599
    .line 600
    .line 601
    throw v6

    .line 602
    :cond_c
    if-eqz v7, :cond_d

    .line 603
    .line 604
    if-eqz v6, :cond_d

    .line 605
    .line 606
    invoke-static {v0, v6}, Lcom/google/android/gms/auth/UserRecoverableAuthException;->a(Ljava/lang/String;Landroid/content/Intent;)Lcom/google/android/gms/auth/UserRecoverableAuthException;

    .line 607
    .line 608
    .line 609
    move-result-object v0

    .line 610
    throw v0

    .line 611
    :cond_d
    sget-object v10, Llic;->a:Llic;

    .line 612
    .line 613
    invoke-static {v13}, Lliu;->a(Landroid/content/Context;)I

    .line 614
    .line 615
    .line 616
    move-result v10

    .line 617
    const v12, 0xdef8140

    .line 618
    .line 619
    .line 620
    if-lt v10, v12, :cond_e

    .line 621
    .line 622
    if-nez v7, :cond_e

    .line 623
    .line 624
    const-string v7, "Recovery PendingIntent is missing on current Gms version: %s for method: %s. It should always be present on or above Gms version %s. This indicates a bug in Gms implementation."

    .line 625
    .line 626
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 627
    .line 628
    .line 629
    move-result-object v10

    .line 630
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 631
    .line 632
    .line 633
    move-result-object v12

    .line 634
    const/4 v13, 0x3

    .line 635
    new-array v13, v13, [Ljava/lang/Object;

    .line 636
    .line 637
    const/4 v14, 0x0

    .line 638
    aput-object v10, v13, v14

    .line 639
    .line 640
    aput-object v8, v13, p0

    .line 641
    .line 642
    aput-object v12, v13, v11

    .line 643
    .line 644
    invoke-static {v7, v13}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 645
    .line 646
    .line 647
    move-result-object v7

    .line 648
    new-array v10, v14, [Ljava/lang/Object;

    .line 649
    .line 650
    invoke-virtual {v9, v7, v10}, Lueq;->c(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 651
    .line 652
    .line 653
    :cond_e
    if-nez v6, :cond_f

    .line 654
    .line 655
    const-string v6, "no recovery Intent found with status=%s for method=%s. This shouldn\'t happen"

    .line 656
    .line 657
    new-array v7, v11, [Ljava/lang/Object;

    .line 658
    .line 659
    const/4 v14, 0x0

    .line 660
    aput-object v0, v7, v14

    .line 661
    .line 662
    aput-object v8, v7, p0

    .line 663
    .line 664
    invoke-static {v6, v7}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 665
    .line 666
    .line 667
    move-result-object v6

    .line 668
    new-array v7, v14, [Ljava/lang/Object;

    .line 669
    .line 670
    invoke-virtual {v9, v6, v7}, Lueq;->c(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 671
    .line 672
    .line 673
    :cond_f
    new-instance v6, Lcom/google/android/gms/auth/UserRecoverableAuthException;

    .line 674
    .line 675
    invoke-direct {v6, v0}, Lcom/google/android/gms/auth/UserRecoverableAuthException;-><init>(Ljava/lang/String;)V

    .line 676
    .line 677
    .line 678
    throw v6

    .line 679
    :cond_10
    new-instance v0, Ljava/io/IOException;

    .line 680
    .line 681
    const-string v6, "Service call returned null"

    .line 682
    .line 683
    invoke-direct {v0, v6}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 684
    .line 685
    .line 686
    throw v0

    .line 687
    :cond_11
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 688
    .line 689
    const-string v6, "Cannot call get on this connection more than once"

    .line 690
    .line 691
    invoke-direct {v0, v6}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 692
    .line 693
    .line 694
    throw v0
    :try_end_2
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_2 .. :try_end_2} :catch_2
    .catch Landroid/os/RemoteException; {:try_start_2 .. :try_end_2} :catch_1
    .catch Ljava/lang/InterruptedException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 695
    :catch_0
    move-exception v0

    .line 696
    goto :goto_5

    .line 697
    :catch_1
    move-exception v0

    .line 698
    goto :goto_5

    .line 699
    :catch_2
    move-exception v0

    .line 700
    :goto_5
    :try_start_3
    invoke-static {v3, v2, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 701
    .line 702
    .line 703
    new-instance v3, Ljava/io/IOException;

    .line 704
    .line 705
    invoke-direct {v3, v2, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 706
    .line 707
    .line 708
    throw v3
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 709
    :catchall_0
    move-exception v0

    .line 710
    invoke-virtual {v5, v1, v4}, Llng;->e(Landroid/content/ComponentName;Landroid/content/ServiceConnection;)V

    .line 711
    .line 712
    .line 713
    throw v0

    .line 714
    :cond_12
    new-instance v0, Ljava/io/IOException;

    .line 715
    .line 716
    const-string v1, "Could not bind to service."

    .line 717
    .line 718
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 719
    .line 720
    .line 721
    throw v0

    .line 722
    :catch_3
    move-exception v0

    .line 723
    move/from16 p0, v6

    .line 724
    .line 725
    invoke-virtual {v0}, Ljava/lang/SecurityException;->getMessage()Ljava/lang/String;

    .line 726
    .line 727
    .line 728
    move-result-object v1

    .line 729
    move/from16 v2, p0

    .line 730
    .line 731
    new-array v2, v2, [Ljava/lang/Object;

    .line 732
    .line 733
    const/16 v22, 0x0

    .line 734
    .line 735
    aput-object v1, v2, v22

    .line 736
    .line 737
    const-string v1, "SecurityException while bind to auth service: %s"

    .line 738
    .line 739
    invoke-static {v1, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 740
    .line 741
    .line 742
    move-result-object v1

    .line 743
    invoke-static {v3, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 744
    .line 745
    .line 746
    new-instance v1, Ljava/io/IOException;

    .line 747
    .line 748
    const-string v2, "SecurityException while binding to Auth service."

    .line 749
    .line 750
    invoke-direct {v1, v2, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 751
    .line 752
    .line 753
    throw v1

    .line 754
    nop

    .line 755
    :pswitch_data_0
    .packed-switch 0xc15c
        :pswitch_22
        :pswitch_21
        :pswitch_20
        :pswitch_1f
        :pswitch_1e
        :pswitch_1d
        :pswitch_1c
    .end packed-switch

    .line 756
    .line 757
    .line 758
    .line 759
    .line 760
    .line 761
    .line 762
    .line 763
    .line 764
    .line 765
    .line 766
    .line 767
    .line 768
    .line 769
    .line 770
    .line 771
    .line 772
    .line 773
    :pswitch_data_1
    .packed-switch 0xc164
        :pswitch_1b
        :pswitch_1a
        :pswitch_19
        :pswitch_18
        :pswitch_17
    .end packed-switch

    .line 774
    .line 775
    .line 776
    .line 777
    .line 778
    .line 779
    .line 780
    .line 781
    .line 782
    .line 783
    .line 784
    .line 785
    .line 786
    .line 787
    :pswitch_data_2
    .packed-switch 0xc16a
        :pswitch_16
        :pswitch_15
        :pswitch_14
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
    .end packed-switch

    .line 788
    .line 789
    .line 790
    .line 791
    .line 792
    .line 793
    .line 794
    .line 795
    .line 796
    .line 797
    .line 798
    .line 799
    .line 800
    .line 801
    .line 802
    .line 803
    .line 804
    .line 805
    .line 806
    .line 807
    .line 808
    .line 809
    :pswitch_data_3
    .packed-switch 0xc174
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
    .end packed-switch

    .line 810
    .line 811
    .line 812
    .line 813
    .line 814
    .line 815
    .line 816
    .line 817
    .line 818
    .line 819
    .line 820
    .line 821
    .line 822
    .line 823
    .line 824
    .line 825
    .line 826
    .line 827
    .line 828
    .line 829
    :pswitch_data_4
    .packed-switch 0xc25a
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
