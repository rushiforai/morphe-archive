.class public final Lcom/google/android/libraries/inputmethod/backup/BackupAgent;
.super Lmpg;
.source "PG"


# static fields
.field public static final a:Lxaf;

.field private static final b:Lxhg;

.field private static final c:Lxaf;

.field private static final d:I

.field private static final e:Lomh;


# instance fields
.field private f:Lwze;

.field private g:Lwze;

.field private h:Lqib;

.field private final i:Lqhw;


# direct methods
.method static constructor <clinit>()V
    .locals 9

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/backup/BackupAgent"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->b:Lxhg;

    .line 8
    .line 9
    const-string v0, "is_foldable_device"

    .line 10
    .line 11
    const-string v1, "disable_contact_notice"

    .line 12
    .line 13
    filled-new-array {v0, v1}, [Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v8

    .line 17
    const-string v6, "restore_timestamp"

    .line 18
    .line 19
    const-string v7, "restore_times"

    .line 20
    .line 21
    const-string v2, "recent_backup"

    .line 22
    .line 23
    const-string v3, "recent_restore"

    .line 24
    .line 25
    const-string v4, "restore_app_version"

    .line 26
    .line 27
    const-string v5, "last_manual_restore_app_version"

    .line 28
    .line 29
    invoke-static/range {v2 .. v8}, Lxaf;->u(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)Lxaf;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    sput-object v0, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->a:Lxaf;

    .line 34
    .line 35
    new-instance v0, Lxev;

    .line 36
    .line 37
    invoke-direct {v0, v1}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    sput-object v0, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->c:Lxaf;

    .line 41
    .line 42
    const v0, 0x283acc5

    .line 43
    .line 44
    .line 45
    sput v0, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->d:I

    .line 46
    .line 47
    const-string v0, "skip_backup_predicate"

    .line 48
    .line 49
    const/4 v1, 0x0

    .line 50
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    sput-object v0, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->e:Lomh;

    .line 55
    .line 56
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lmpg;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lxei;->b:Lwze;

    .line 5
    .line 6
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->f:Lwze;

    .line 7
    .line 8
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->g:Lwze;

    .line 9
    .line 10
    invoke-static {}, Lqht;->b()Lqhw;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->i:Lqhw;

    .line 15
    .line 16
    return-void
.end method

.method private final f([Ljava/lang/String;)V
    .locals 1

    .line 1
    array-length v0, p1

    .line 2
    if-lez v0, :cond_0

    .line 3
    .line 4
    new-instance v0, Landroid/app/backup/FileBackupHelper;

    .line 5
    .line 6
    invoke-direct {v0, p0, p1}, Landroid/app/backup/FileBackupHelper;-><init>(Landroid/content/Context;[Ljava/lang/String;)V

    .line 7
    .line 8
    .line 9
    const-string p1, "ime_files"

    .line 10
    .line 11
    invoke-virtual {p0, p1, v0}, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->addHelper(Ljava/lang/String;Landroid/app/backup/BackupHelper;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method private final g()V
    .locals 8

    .line 1
    const-string v0, "Expected not in UI thread, but is."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aB(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    invoke-static {v0}, Lnhe;->t(Lcom/google/android/libraries/inputmethod/module/ModuleManager;)V

    .line 11
    .line 12
    .line 13
    const-class v1, Lquq;

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lquq;

    .line 20
    .line 21
    const-string v6, "BackupAgent.java"

    .line 22
    .line 23
    if-eqz v0, :cond_0

    .line 24
    .line 25
    :try_start_0
    sget-object v1, Lqup;->d:Lqup;

    .line 26
    .line 27
    invoke-interface {v0, v1}, Lquq;->a(Lqup;)Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    sget-object v1, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 32
    .line 33
    const-wide/16 v2, 0xa

    .line 34
    .line 35
    invoke-interface {v0, v2, v3, v1}, Lycb;->get(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;
    :try_end_0
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_0 .. :try_end_0} :catch_0

    .line 36
    .line 37
    .line 38
    goto :goto_1

    .line 39
    :catch_0
    move-exception v0

    .line 40
    goto :goto_0

    .line 41
    :catch_1
    move-exception v0

    .line 42
    goto :goto_0

    .line 43
    :catch_2
    move-exception v0

    .line 44
    :goto_0
    move-object v7, v0

    .line 45
    sget-object v0, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->b:Lxhg;

    .line 46
    .line 47
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object v1

    .line 51
    const-string v4, "fetchAndUpdatePhenotypeFlags"

    .line 52
    .line 53
    const/16 v5, 0x16a

    .line 54
    .line 55
    const-string v2, "Failed to fetch phenotype flags"

    .line 56
    .line 57
    const-string v3, "com/google/android/libraries/inputmethod/backup/BackupAgent"

    .line 58
    .line 59
    invoke-static/range {v1 .. v7}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 60
    .line 61
    .line 62
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->i:Lqhw;

    .line 63
    .line 64
    sget-object v0, Lnhf;->b:Lnhf;

    .line 65
    .line 66
    const/4 v1, 0x5

    .line 67
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 68
    .line 69
    .line 70
    move-result-object v1

    .line 71
    const/4 v2, 0x1

    .line 72
    new-array v2, v2, [Ljava/lang/Object;

    .line 73
    .line 74
    const/4 v3, 0x0

    .line 75
    aput-object v1, v2, v3

    .line 76
    .line 77
    invoke-interface {p0, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 78
    .line 79
    .line 80
    goto :goto_1

    .line 81
    :cond_0
    sget-object p0, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->b:Lxhg;

    .line 82
    .line 83
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    check-cast p0, Lxhd;

    .line 88
    .line 89
    const-string v0, "fetchAndUpdatePhenotypeFlags"

    .line 90
    .line 91
    const/16 v1, 0x164

    .line 92
    .line 93
    const-string v2, "com/google/android/libraries/inputmethod/backup/BackupAgent"

    .line 94
    .line 95
    invoke-interface {p0, v2, v0, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    check-cast p0, Lxhd;

    .line 100
    .line 101
    const-string v0, "Can\'t load phenotype module."

    .line 102
    .line 103
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 104
    .line 105
    .line 106
    :goto_1
    return-void
.end method


# virtual methods
.method protected final a(Ljava/lang/String;)Landroid/content/SharedPreferences;
    .locals 1

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->g:Lwze;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lqzm;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x3

    .line 12
    invoke-virtual {v0, p0}, Lqzm;->as(I)Landroid/content/SharedPreferences;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 v0, 0x0

    .line 18
    invoke-virtual {p0, p1, v0}, Lmpg;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    :goto_0
    return-object p0
.end method

.method protected final synthetic b()Ljava/util/Map;
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->f:Lwze;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final e()V
    .locals 1

    .line 1
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    sget-object v0, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->c:Lxaf;

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Lqzm;->ad(Ljava/util/Collection;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final onBackup(Landroid/os/ParcelFileDescriptor;Landroid/app/backup/BackupDataOutput;Landroid/os/ParcelFileDescriptor;)V
    .locals 26

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    const-string v0, "FileBackupRestoreHelper.java"

    .line 4
    .line 5
    const-string v2, "prepareBackupFiles"

    .line 6
    .line 7
    invoke-static {v1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 8
    .line 9
    .line 10
    move-result-object v3

    .line 11
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 12
    .line 13
    .line 14
    move-result-object v4

    .line 15
    invoke-virtual {v4}, Lj$/time/Instant;->toEpochMilli()J

    .line 16
    .line 17
    .line 18
    move-result-wide v4

    .line 19
    const-string v6, "backup_timestamp"

    .line 20
    .line 21
    invoke-virtual {v3, v6, v4, v5}, Lcgm;->h(Ljava/lang/String;J)V

    .line 22
    .line 23
    .line 24
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 25
    .line 26
    const-string v4, "BackupAgent.java"

    .line 27
    .line 28
    const-string v5, "com/google/android/libraries/inputmethod/backup/BackupAgent"

    .line 29
    .line 30
    const/16 v6, 0x1c

    .line 31
    .line 32
    if-lt v3, v6, :cond_0

    .line 33
    .line 34
    if-eqz p2, :cond_0

    .line 35
    .line 36
    sget-object v3, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->b:Lxhg;

    .line 37
    .line 38
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 39
    .line 40
    .line 41
    move-result-object v3

    .line 42
    check-cast v3, Lxhd;

    .line 43
    .line 44
    const-string v7, "onBackup"

    .line 45
    .line 46
    const/16 v8, 0x7b

    .line 47
    .line 48
    invoke-interface {v3, v5, v7, v8, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 49
    .line 50
    .line 51
    move-result-object v3

    .line 52
    check-cast v3, Lxhd;

    .line 53
    .line 54
    invoke-static/range {p2 .. p2}, Lnhe;->u(Landroid/app/backup/BackupDataOutput;)Z

    .line 55
    .line 56
    .line 57
    move-result v7

    .line 58
    invoke-static/range {p2 .. p2}, Lnhe;->v(Landroid/app/backup/BackupDataOutput;)Z

    .line 59
    .line 60
    .line 61
    move-result v8

    .line 62
    const-string v9, "TransportFlags clientSideEncryption=%b, deviceToDeviceTransfer=%b"

    .line 63
    .line 64
    invoke-interface {v3, v9, v7, v8}, Lxhd;->N(Ljava/lang/String;ZZ)V

    .line 65
    .line 66
    .line 67
    :cond_0
    invoke-direct {v1}, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->g()V

    .line 68
    .line 69
    .line 70
    new-instance v3, Lwza;

    .line 71
    .line 72
    const/4 v7, 0x4

    .line 73
    invoke-direct {v3, v7}, Lwza;-><init>(I)V

    .line 74
    .line 75
    .line 76
    new-instance v8, Lwza;

    .line 77
    .line 78
    invoke-direct {v8, v7}, Lwza;-><init>(I)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->getApplicationContext()Landroid/content/Context;

    .line 82
    .line 83
    .line 84
    move-result-object v7

    .line 85
    invoke-static {v7}, Lnhe;->d(Landroid/content/Context;)Lwze;

    .line 86
    .line 87
    .line 88
    move-result-object v7

    .line 89
    invoke-virtual {v7}, Lwze;->js()Lxaf;

    .line 90
    .line 91
    .line 92
    move-result-object v7

    .line 93
    invoke-virtual {v7}, Lxaf;->k()Lxfo;

    .line 94
    .line 95
    .line 96
    move-result-object v7

    .line 97
    :goto_0
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 98
    .line 99
    .line 100
    move-result v9

    .line 101
    if-eqz v9, :cond_1

    .line 102
    .line 103
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    move-result-object v9

    .line 107
    check-cast v9, Ljava/util/Map$Entry;

    .line 108
    .line 109
    invoke-interface {v9}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    move-result-object v10

    .line 113
    check-cast v10, Lqzm;

    .line 114
    .line 115
    invoke-virtual {v10}, Lqzm;->M()Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    move-result-object v11

    .line 119
    invoke-interface {v9}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    move-result-object v9

    .line 123
    check-cast v9, Lmpf;

    .line 124
    .line 125
    invoke-virtual {v3, v11, v9}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 126
    .line 127
    .line 128
    invoke-virtual {v8, v11, v10}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 129
    .line 130
    .line 131
    goto :goto_0

    .line 132
    :cond_1
    invoke-static {v1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 133
    .line 134
    .line 135
    move-result-object v7

    .line 136
    invoke-virtual {v7}, Lqzm;->M()Ljava/lang/String;

    .line 137
    .line 138
    .line 139
    move-result-object v9

    .line 140
    new-instance v10, Lnha;

    .line 141
    .line 142
    invoke-direct {v10}, Ljava/lang/Object;-><init>()V

    .line 143
    .line 144
    .line 145
    invoke-virtual {v3, v9, v10}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 146
    .line 147
    .line 148
    invoke-virtual {v8, v9, v7}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 149
    .line 150
    .line 151
    const/4 v7, 0x1

    .line 152
    invoke-virtual {v3, v7}, Lwza;->f(Z)Lwze;

    .line 153
    .line 154
    .line 155
    move-result-object v3

    .line 156
    iput-object v3, v1, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->f:Lwze;

    .line 157
    .line 158
    invoke-virtual {v8, v7}, Lwza;->f(Z)Lwze;

    .line 159
    .line 160
    .line 161
    move-result-object v3

    .line 162
    iput-object v3, v1, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->g:Lwze;

    .line 163
    .line 164
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->getApplicationContext()Landroid/content/Context;

    .line 165
    .line 166
    .line 167
    move-result-object v3

    .line 168
    sget v8, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 169
    .line 170
    if-lt v8, v6, :cond_2

    .line 171
    .line 172
    if-eqz p2, :cond_2

    .line 173
    .line 174
    sget-object v8, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->e:Lomh;

    .line 175
    .line 176
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    move-result-object v8

    .line 180
    check-cast v8, Ljava/lang/Boolean;

    .line 181
    .line 182
    invoke-virtual {v8}, Ljava/lang/Boolean;->booleanValue()Z

    .line 183
    .line 184
    .line 185
    move-result v8

    .line 186
    if-nez v8, :cond_2

    .line 187
    .line 188
    invoke-static/range {p2 .. p2}, Lnhe;->u(Landroid/app/backup/BackupDataOutput;)Z

    .line 189
    .line 190
    .line 191
    move-result v8

    .line 192
    invoke-static/range {p2 .. p2}, Lnhe;->v(Landroid/app/backup/BackupDataOutput;)Z

    .line 193
    .line 194
    .line 195
    move-result v9

    .line 196
    sget-object v10, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->b:Lxhg;

    .line 197
    .line 198
    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    .line 199
    .line 200
    .line 201
    move-result-object v10

    .line 202
    check-cast v10, Lxhd;

    .line 203
    .line 204
    const-string v11, "getBackupPredicate"

    .line 205
    .line 206
    const/16 v12, 0xf0

    .line 207
    .line 208
    invoke-interface {v10, v5, v11, v12, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 209
    .line 210
    .line 211
    move-result-object v4

    .line 212
    check-cast v4, Lxhd;

    .line 213
    .line 214
    const-string v5, "clientSideEncryption is %b, isDeviceToDeviceTransfer is %b"

    .line 215
    .line 216
    invoke-interface {v4, v5, v8, v9}, Lxhd;->N(Ljava/lang/String;ZZ)V

    .line 217
    .line 218
    .line 219
    new-instance v4, Lnhb;

    .line 220
    .line 221
    invoke-direct {v4, v8, v9}, Lnhb;-><init>(ZZ)V

    .line 222
    .line 223
    .line 224
    goto :goto_1

    .line 225
    :cond_2
    new-instance v4, Lgko;

    .line 226
    .line 227
    const/16 v5, 0x13

    .line 228
    .line 229
    invoke-direct {v4, v5}, Lgko;-><init>(I)V

    .line 230
    .line 231
    .line 232
    :goto_1
    iget-object v5, v1, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->i:Lqhw;

    .line 233
    .line 234
    sget-object v8, Lnhk;->a:Lxhg;

    .line 235
    .line 236
    const-wide/32 v8, 0x500000

    .line 237
    .line 238
    .line 239
    const-wide/16 v10, 0x0

    .line 240
    .line 241
    if-eqz p2, :cond_5

    .line 242
    .line 243
    sget-object v12, Lnhk;->b:Lomh;

    .line 244
    .line 245
    invoke-interface {v12}, Lomh;->g()Ljava/lang/Object;

    .line 246
    .line 247
    .line 248
    move-result-object v12

    .line 249
    check-cast v12, Ljava/lang/Boolean;

    .line 250
    .line 251
    invoke-virtual {v12}, Ljava/lang/Boolean;->booleanValue()Z

    .line 252
    .line 253
    .line 254
    move-result v12

    .line 255
    if-eqz v12, :cond_5

    .line 256
    .line 257
    invoke-static/range {p2 .. p2}, Lnhe;->u(Landroid/app/backup/BackupDataOutput;)Z

    .line 258
    .line 259
    .line 260
    move-result v12

    .line 261
    const-wide/32 v13, 0x1900000

    .line 262
    .line 263
    .line 264
    if-nez v12, :cond_3

    .line 265
    .line 266
    invoke-static/range {p2 .. p2}, Lnhe;->v(Landroid/app/backup/BackupDataOutput;)Z

    .line 267
    .line 268
    .line 269
    move-result v12

    .line 270
    if-eqz v12, :cond_4

    .line 271
    .line 272
    :cond_3
    move-wide v8, v13

    .line 273
    :cond_4
    invoke-static/range {p2 .. p2}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/app/backup/BackupDataOutput;)J

    .line 274
    .line 275
    .line 276
    move-result-wide v12

    .line 277
    cmp-long v14, v12, v10

    .line 278
    .line 279
    if-lez v14, :cond_5

    .line 280
    .line 281
    invoke-static {v12, v13, v8, v9}, Ljava/lang/Math;->min(JJ)J

    .line 282
    .line 283
    .line 284
    move-result-wide v8

    .line 285
    :cond_5
    const-wide/32 v12, -0x100000

    .line 286
    .line 287
    .line 288
    add-long/2addr v8, v12

    .line 289
    invoke-static {v10, v11, v8, v9}, Ljava/lang/Math;->max(JJ)J

    .line 290
    .line 291
    .line 292
    move-result-wide v8

    .line 293
    cmp-long v12, v8, v10

    .line 294
    .line 295
    const-string v13, "getBackupFiles"

    .line 296
    .line 297
    const-string v14, "com/google/android/libraries/inputmethod/backup/FileBackupRestoreHelper"

    .line 298
    .line 299
    const/4 v15, 0x0

    .line 300
    move-wide/from16 v16, v10

    .line 301
    .line 302
    const-string v10, "FileBackupRestoreHelper.java"

    .line 303
    .line 304
    if-nez v12, :cond_6

    .line 305
    .line 306
    sget-object v0, Lnhk;->a:Lxhg;

    .line 307
    .line 308
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 309
    .line 310
    .line 311
    move-result-object v0

    .line 312
    check-cast v0, Lxhd;

    .line 313
    .line 314
    const/16 v2, 0x6c

    .line 315
    .line 316
    invoke-interface {v0, v14, v13, v2, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 317
    .line 318
    .line 319
    move-result-object v0

    .line 320
    check-cast v0, Lxhd;

    .line 321
    .line 322
    const-string v2, "Files backup quota is 0."

    .line 323
    .line 324
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 325
    .line 326
    .line 327
    sget-object v0, Lnih;->g:[Ljava/lang/String;

    .line 328
    .line 329
    goto/16 :goto_13

    .line 330
    .line 331
    :cond_6
    invoke-static {v3}, Lnhe;->f(Landroid/content/Context;)Ljava/io/File;

    .line 332
    .line 333
    .line 334
    move-result-object v11

    .line 335
    sget-object v12, Lskp;->b:Lskp;

    .line 336
    .line 337
    invoke-virtual {v12, v11}, Lskp;->g(Ljava/io/File;)Z

    .line 338
    .line 339
    .line 340
    move-result v12

    .line 341
    if-eq v7, v12, :cond_7

    .line 342
    .line 343
    const/4 v11, 0x0

    .line 344
    :cond_7
    if-nez v11, :cond_8

    .line 345
    .line 346
    sget-object v0, Lnhk;->a:Lxhg;

    .line 347
    .line 348
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 349
    .line 350
    .line 351
    move-result-object v0

    .line 352
    check-cast v0, Lxhd;

    .line 353
    .line 354
    const/16 v2, 0x72

    .line 355
    .line 356
    invoke-interface {v0, v14, v13, v2, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 357
    .line 358
    .line 359
    move-result-object v0

    .line 360
    check-cast v0, Lxhd;

    .line 361
    .line 362
    const-string v2, "Failed to create reserved directory for backup."

    .line 363
    .line 364
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 365
    .line 366
    .line 367
    sget-object v0, Lnhf;->b:Lnhf;

    .line 368
    .line 369
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 370
    .line 371
    .line 372
    move-result-object v2

    .line 373
    new-array v3, v7, [Ljava/lang/Object;

    .line 374
    .line 375
    aput-object v2, v3, v15

    .line 376
    .line 377
    invoke-interface {v5, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 378
    .line 379
    .line 380
    sget-object v0, Lnih;->g:[Ljava/lang/String;

    .line 381
    .line 382
    goto/16 :goto_13

    .line 383
    .line 384
    :cond_8
    sget-object v11, Lnhu;->a:Lnhu;

    .line 385
    .line 386
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    .line 387
    .line 388
    .line 389
    move-result-object v11

    .line 390
    const-class v12, Lnhn;

    .line 391
    .line 392
    invoke-static {v3, v12}, Lnhe;->c(Landroid/content/Context;Ljava/lang/Class;)Lwze;

    .line 393
    .line 394
    .line 395
    move-result-object v12

    .line 396
    invoke-virtual {v12}, Lwze;->isEmpty()Z

    .line 397
    .line 398
    .line 399
    move-result v13

    .line 400
    if-eqz v13, :cond_9

    .line 401
    .line 402
    sget-object v0, Lnih;->g:[Ljava/lang/String;

    .line 403
    .line 404
    goto/16 :goto_13

    .line 405
    .line 406
    :cond_9
    invoke-virtual {v12}, Lwze;->d()Lwyn;

    .line 407
    .line 408
    .line 409
    invoke-virtual {v12}, Lwze;->d()Lwyn;

    .line 410
    .line 411
    .line 412
    move-result-object v13

    .line 413
    new-instance v6, Lxad;

    .line 414
    .line 415
    invoke-direct {v6}, Lxad;-><init>()V

    .line 416
    .line 417
    .line 418
    sget-object v7, Lnhk;->d:Lwyx;

    .line 419
    .line 420
    invoke-virtual {v6, v7}, Lxad;->j(Ljava/lang/Iterable;)V

    .line 421
    .line 422
    .line 423
    new-instance v7, Lwzp;

    .line 424
    .line 425
    invoke-direct {v7}, Ljava/lang/Object;-><init>()V

    .line 426
    .line 427
    .line 428
    check-cast v13, Lwyx;

    .line 429
    .line 430
    invoke-virtual {v13, v15}, Lwyx;->E(I)Lxfp;

    .line 431
    .line 432
    .line 433
    move-result-object v13

    .line 434
    :goto_2
    invoke-interface {v13}, Ljava/util/Iterator;->hasNext()Z

    .line 435
    .line 436
    .line 437
    move-result v18

    .line 438
    if-eqz v18, :cond_a

    .line 439
    .line 440
    invoke-interface {v13}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 441
    .line 442
    .line 443
    move-result-object v18

    .line 444
    move/from16 v24, v15

    .line 445
    .line 446
    move-object/from16 v15, v18

    .line 447
    .line 448
    check-cast v15, Lnhn;

    .line 449
    .line 450
    move-object/from16 v21, v10

    .line 451
    .line 452
    invoke-interface {v15}, Lnhn;->a()Ljava/lang/String;

    .line 453
    .line 454
    .line 455
    move-result-object v10

    .line 456
    invoke-virtual {v7, v10, v15}, Lwzp;->g(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 457
    .line 458
    .line 459
    invoke-interface {v15}, Lnhn;->a()Ljava/lang/String;

    .line 460
    .line 461
    .line 462
    move-result-object v10

    .line 463
    invoke-virtual {v6, v10}, Lxad;->h(Ljava/lang/Object;)V

    .line 464
    .line 465
    .line 466
    move-object/from16 v10, v21

    .line 467
    .line 468
    move/from16 v15, v24

    .line 469
    .line 470
    goto :goto_2

    .line 471
    :cond_a
    move-object/from16 v21, v10

    .line 472
    .line 473
    move/from16 v24, v15

    .line 474
    .line 475
    invoke-virtual {v7}, Lwzp;->e()Lwzu;

    .line 476
    .line 477
    .line 478
    move-result-object v7

    .line 479
    new-instance v10, Lwzp;

    .line 480
    .line 481
    invoke-direct {v10}, Ljava/lang/Object;-><init>()V

    .line 482
    .line 483
    .line 484
    invoke-virtual {v6}, Lxad;->g()Lxaf;

    .line 485
    .line 486
    .line 487
    move-result-object v6

    .line 488
    invoke-virtual {v6}, Lxaf;->k()Lxfo;

    .line 489
    .line 490
    .line 491
    move-result-object v6

    .line 492
    :goto_3
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 493
    .line 494
    .line 495
    move-result v13

    .line 496
    if-eqz v13, :cond_c

    .line 497
    .line 498
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 499
    .line 500
    .line 501
    move-result-object v13

    .line 502
    check-cast v13, Ljava/lang/String;

    .line 503
    .line 504
    invoke-virtual {v7, v13}, Lwzu;->a(Ljava/lang/Object;)Lwyn;

    .line 505
    .line 506
    .line 507
    move-result-object v15

    .line 508
    if-eqz v15, :cond_b

    .line 509
    .line 510
    invoke-virtual {v15}, Lwyn;->isEmpty()Z

    .line 511
    .line 512
    .line 513
    move-result v18

    .line 514
    if-nez v18, :cond_b

    .line 515
    .line 516
    invoke-virtual {v10, v13, v15}, Lwzp;->h(Ljava/lang/Object;Ljava/lang/Iterable;)V

    .line 517
    .line 518
    .line 519
    :cond_b
    goto :goto_3

    .line 520
    :cond_c
    invoke-virtual {v10}, Lwzp;->e()Lwzu;

    .line 521
    .line 522
    .line 523
    move-result-object v6

    .line 524
    invoke-static {v3}, Lnhe;->h(Landroid/content/Context;)Ljava/io/File;

    .line 525
    .line 526
    .line 527
    move-result-object v7

    .line 528
    :try_start_0
    new-instance v13, Ljava/io/FileOutputStream;

    .line 529
    .line 530
    invoke-direct {v13, v7}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_3
    .catch Ljava/lang/SecurityException; {:try_start_0 .. :try_end_0} :catch_2

    .line 531
    .line 532
    .line 533
    :try_start_1
    new-instance v15, Lnhi;

    .line 534
    .line 535
    invoke-direct {v15, v13, v8, v9}, Lnhi;-><init>(Ljava/io/OutputStream;J)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_4

    .line 536
    .line 537
    .line 538
    :try_start_2
    sget-object v8, Lnhk;->a:Lxhg;

    .line 539
    .line 540
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 541
    .line 542
    .line 543
    move-result-object v9

    .line 544
    check-cast v9, Lxhd;

    .line 545
    .line 546
    const/16 v10, 0x1b3

    .line 547
    .line 548
    invoke-interface {v9, v14, v2, v10, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 549
    .line 550
    .line 551
    move-result-object v9

    .line 552
    check-cast v9, Lxhd;

    .line 553
    .line 554
    const-string v10, "Preparing backup files: providers=%s"

    .line 555
    .line 556
    move-object/from16 v18, v7

    .line 557
    .line 558
    new-instance v7, Lwzr;

    .line 559
    .line 560
    invoke-direct {v7, v6}, Lwzr;-><init>(Lwzu;)V

    .line 561
    .line 562
    .line 563
    invoke-interface {v9, v10, v7}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 564
    .line 565
    .line 566
    invoke-virtual {v6}, Lwzu;->r()Lxaf;

    .line 567
    .line 568
    .line 569
    move-result-object v7

    .line 570
    invoke-virtual {v7}, Lxaf;->k()Lxfo;

    .line 571
    .line 572
    .line 573
    move-result-object v7

    .line 574
    :goto_4
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 575
    .line 576
    .line 577
    move-result v9

    .line 578
    if-eqz v9, :cond_10

    .line 579
    .line 580
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 581
    .line 582
    .line 583
    move-result-object v9

    .line 584
    check-cast v9, Ljava/lang/String;

    .line 585
    .line 586
    invoke-virtual {v6, v9}, Lwzu;->a(Ljava/lang/Object;)Lwyn;

    .line 587
    .line 588
    .line 589
    move-result-object v9

    .line 590
    if-eqz v9, :cond_f

    .line 591
    .line 592
    invoke-virtual {v9}, Lwyn;->isEmpty()Z

    .line 593
    .line 594
    .line 595
    move-result v10

    .line 596
    if-nez v10, :cond_f

    .line 597
    .line 598
    invoke-virtual {v9}, Lwyn;->k()Lxfo;

    .line 599
    .line 600
    .line 601
    move-result-object v9

    .line 602
    :goto_5
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 603
    .line 604
    .line 605
    move-result v10

    .line 606
    if-eqz v10, :cond_f

    .line 607
    .line 608
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 609
    .line 610
    .line 611
    move-result-object v10

    .line 612
    check-cast v10, Lnhn;

    .line 613
    .line 614
    move-object/from16 v19, v6

    .line 615
    .line 616
    move-object/from16 v20, v7

    .line 617
    .line 618
    iget-wide v6, v15, Lnhi;->c:J

    .line 619
    .line 620
    invoke-interface {v4, v10}, Lwrm;->a(Ljava/lang/Object;)Z

    .line 621
    .line 622
    .line 623
    move-result v22

    .line 624
    if-nez v22, :cond_d

    .line 625
    .line 626
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 627
    .line 628
    .line 629
    move-result-object v6

    .line 630
    check-cast v6, Lxhd;

    .line 631
    .line 632
    const/16 v7, 0x1c1

    .line 633
    .line 634
    invoke-interface {v6, v14, v2, v7, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 635
    .line 636
    .line 637
    move-result-object v6

    .line 638
    check-cast v6, Lxhd;

    .line 639
    .line 640
    const-string v7, "Disable to backup file for %s"

    .line 641
    .line 642
    invoke-interface {v6, v7, v10}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 643
    .line 644
    .line 645
    goto :goto_6

    .line 646
    :cond_d
    cmp-long v22, v6, v16

    .line 647
    .line 648
    if-gtz v22, :cond_e

    .line 649
    .line 650
    invoke-virtual {v8}, Lxgw;->d()Lxhu;

    .line 651
    .line 652
    .line 653
    move-result-object v9

    .line 654
    check-cast v9, Lxhd;

    .line 655
    .line 656
    const/16 v10, 0x1c5

    .line 657
    .line 658
    invoke-interface {v9, v14, v2, v10, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 659
    .line 660
    .line 661
    move-result-object v2

    .line 662
    check-cast v2, Lxhd;

    .line 663
    .line 664
    const-string v9, "Exceeds quota (%d)"

    .line 665
    .line 666
    invoke-interface {v2, v9, v6, v7}, Lxhd;->v(Ljava/lang/String;J)V

    .line 667
    .line 668
    .line 669
    goto :goto_7

    .line 670
    :cond_e
    invoke-interface {v10, v15}, Lnhn;->d(Lnhi;)V

    .line 671
    .line 672
    .line 673
    :goto_6
    move-object/from16 v6, v19

    .line 674
    .line 675
    move-object/from16 v7, v20

    .line 676
    .line 677
    goto :goto_5

    .line 678
    :cond_f
    move-object/from16 v19, v6

    .line 679
    .line 680
    move-object/from16 v20, v7

    .line 681
    .line 682
    move-object/from16 v6, v19

    .line 683
    .line 684
    move-object/from16 v7, v20

    .line 685
    .line 686
    goto :goto_4

    .line 687
    :cond_10
    iget-boolean v2, v15, Lnhi;->d:Z

    .line 688
    .line 689
    if-eqz v2, :cond_11

    .line 690
    .line 691
    :goto_7
    sget-object v2, Lnhf;->b:Lnhf;

    .line 692
    .line 693
    const/4 v6, 0x6

    .line 694
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 695
    .line 696
    .line 697
    move-result-object v6

    .line 698
    const/4 v7, 0x1

    .line 699
    new-array v9, v7, [Ljava/lang/Object;

    .line 700
    .line 701
    aput-object v6, v9, v24

    .line 702
    .line 703
    invoke-interface {v5, v2, v9}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 704
    .line 705
    .line 706
    :cond_11
    invoke-virtual {v12}, Lwze;->d()Lwyn;

    .line 707
    .line 708
    .line 709
    move-result-object v2

    .line 710
    invoke-static {v3}, Lnhe;->g(Landroid/content/Context;)Ljava/io/File;

    .line 711
    .line 712
    .line 713
    move-result-object v6

    .line 714
    invoke-virtual {v6}, Ljava/io/File;->exists()Z

    .line 715
    .line 716
    .line 717
    move-result v6

    .line 718
    if-eqz v6, :cond_16

    .line 719
    .line 720
    sget-object v6, Lnhk;->c:Lnhm;

    .line 721
    .line 722
    invoke-interface {v4, v6}, Lwrm;->a(Ljava/lang/Object;)Z

    .line 723
    .line 724
    .line 725
    move-result v4

    .line 726
    if-eqz v4, :cond_16

    .line 727
    .line 728
    invoke-static {v3}, Lnhe;->b(Landroid/content/Context;)Lnhu;

    .line 729
    .line 730
    .line 731
    move-result-object v4

    .line 732
    if-eqz v4, :cond_16

    .line 733
    .line 734
    invoke-static {v2}, Lnhk;->b(Ljava/util/Collection;)Lwze;

    .line 735
    .line 736
    .line 737
    move-result-object v2

    .line 738
    invoke-virtual {v2}, Lwze;->f()Lxaf;

    .line 739
    .line 740
    .line 741
    move-result-object v2

    .line 742
    iget-object v4, v4, Lnhu;->b:Laaxu;

    .line 743
    .line 744
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 745
    .line 746
    .line 747
    move-result-object v4

    .line 748
    :goto_8
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 749
    .line 750
    .line 751
    move-result v6

    .line 752
    if-eqz v6, :cond_16

    .line 753
    .line 754
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 755
    .line 756
    .line 757
    move-result-object v6

    .line 758
    check-cast v6, Lnhw;

    .line 759
    .line 760
    iget-object v7, v6, Lnhw;->c:Ljava/lang/String;

    .line 761
    .line 762
    invoke-virtual {v2, v7}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 763
    .line 764
    .line 765
    move-result v9

    .line 766
    if-nez v9, :cond_14

    .line 767
    .line 768
    iget-object v6, v6, Lnhw;->d:Laaxu;

    .line 769
    .line 770
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 771
    .line 772
    .line 773
    move-result-object v6

    .line 774
    move/from16 v9, v24

    .line 775
    .line 776
    :goto_9
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 777
    .line 778
    .line 779
    move-result v10

    .line 780
    if-eqz v10, :cond_13

    .line 781
    .line 782
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 783
    .line 784
    .line 785
    move-result-object v10

    .line 786
    check-cast v10, Lnhv;

    .line 787
    .line 788
    move-object/from16 v19, v2

    .line 789
    .line 790
    iget-object v2, v10, Lnhv;->c:Ljava/lang/String;

    .line 791
    .line 792
    invoke-static {v3, v7, v2}, Lnhe;->i(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Ljava/io/File;

    .line 793
    .line 794
    .line 795
    move-result-object v2

    .line 796
    move-object/from16 v20, v4

    .line 797
    .line 798
    iget-object v4, v10, Lnhv;->c:Ljava/lang/String;

    .line 799
    .line 800
    invoke-virtual {v15, v7, v4, v2}, Lnhi;->a(Ljava/lang/String;Ljava/lang/String;Ljava/io/File;)Z

    .line 801
    .line 802
    .line 803
    move-result v2

    .line 804
    if-eqz v2, :cond_12

    .line 805
    .line 806
    add-int/lit8 v9, v9, 0x1

    .line 807
    .line 808
    iget-object v2, v10, Lnhv;->c:Ljava/lang/String;

    .line 809
    .line 810
    :cond_12
    move-object/from16 v2, v19

    .line 811
    .line 812
    move-object/from16 v4, v20

    .line 813
    .line 814
    goto :goto_9

    .line 815
    :cond_13
    move-object/from16 v19, v2

    .line 816
    .line 817
    move-object/from16 v20, v4

    .line 818
    .line 819
    if-lez v9, :cond_15

    .line 820
    .line 821
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 822
    .line 823
    .line 824
    move-result-object v2

    .line 825
    check-cast v2, Lxhd;

    .line 826
    .line 827
    const-string v4, "appendStagedRestoreFiles"

    .line 828
    .line 829
    const/16 v6, 0x153

    .line 830
    .line 831
    invoke-interface {v2, v14, v4, v6, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 832
    .line 833
    .line 834
    move-result-object v2

    .line 835
    check-cast v2, Lxhd;

    .line 836
    .line 837
    const-string v4, "Re-emitted %d staged file(s) for provider=%s"

    .line 838
    .line 839
    invoke-interface {v2, v4, v9, v7}, Lxhd;->B(Ljava/lang/String;ILjava/lang/Object;)V

    .line 840
    .line 841
    .line 842
    goto :goto_a

    .line 843
    :cond_14
    move-object/from16 v19, v2

    .line 844
    .line 845
    move-object/from16 v20, v4

    .line 846
    .line 847
    :cond_15
    :goto_a
    move-object/from16 v2, v19

    .line 848
    .line 849
    move-object/from16 v4, v20

    .line 850
    .line 851
    goto :goto_8

    .line 852
    :cond_16
    iget-object v0, v15, Lnhi;->b:Lwzp;

    .line 853
    .line 854
    invoke-virtual {v0}, Lwzp;->e()Lwzu;

    .line 855
    .line 856
    .line 857
    move-result-object v0

    .line 858
    sget-object v2, Lnhw;->a:Lnhw;

    .line 859
    .line 860
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 861
    .line 862
    .line 863
    move-result-object v2

    .line 864
    new-instance v4, Ljava/util/ArrayList;

    .line 865
    .line 866
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 867
    .line 868
    .line 869
    invoke-virtual {v0}, Lwzu;->r()Lxaf;

    .line 870
    .line 871
    .line 872
    move-result-object v6

    .line 873
    invoke-virtual {v6}, Lxaf;->k()Lxfo;

    .line 874
    .line 875
    .line 876
    move-result-object v6

    .line 877
    :goto_b
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 878
    .line 879
    .line 880
    move-result v7

    .line 881
    if-eqz v7, :cond_17

    .line 882
    .line 883
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 884
    .line 885
    .line 886
    move-result-object v7

    .line 887
    check-cast v7, Ljava/lang/String;

    .line 888
    .line 889
    invoke-virtual {v0, v7}, Lwzu;->a(Ljava/lang/Object;)Lwyn;

    .line 890
    .line 891
    .line 892
    move-result-object v8

    .line 893
    invoke-virtual {v2}, Laawz;->R()V

    .line 894
    .line 895
    .line 896
    invoke-virtual {v2}, Laawz;->O()V

    .line 897
    .line 898
    .line 899
    iget-object v9, v2, Laawz;->b:Laaxe;

    .line 900
    .line 901
    check-cast v9, Lnhw;

    .line 902
    .line 903
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 904
    .line 905
    .line 906
    iget v10, v9, Lnhw;->b:I

    .line 907
    .line 908
    const/16 v23, 0x1

    .line 909
    .line 910
    or-int/lit8 v10, v10, 0x1

    .line 911
    .line 912
    iput v10, v9, Lnhw;->b:I

    .line 913
    .line 914
    iput-object v7, v9, Lnhw;->c:Ljava/lang/String;

    .line 915
    .line 916
    invoke-virtual {v2}, Laawz;->O()V

    .line 917
    .line 918
    .line 919
    iget-object v7, v2, Laawz;->b:Laaxe;

    .line 920
    .line 921
    check-cast v7, Lnhw;

    .line 922
    .line 923
    invoke-virtual {v7}, Lnhw;->b()V

    .line 924
    .line 925
    .line 926
    iget-object v7, v7, Lnhw;->d:Laaxu;

    .line 927
    .line 928
    invoke-static {v8, v7}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 929
    .line 930
    .line 931
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 932
    .line 933
    .line 934
    move-result-object v7

    .line 935
    check-cast v7, Lnhw;

    .line 936
    .line 937
    invoke-interface {v4, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 938
    .line 939
    .line 940
    goto :goto_b

    .line 941
    :cond_17
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 942
    .line 943
    .line 944
    move-result v0

    .line 945
    if-eqz v0, :cond_18

    .line 946
    .line 947
    sget-object v0, Lnih;->g:[Ljava/lang/String;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 948
    .line 949
    :try_start_3
    invoke-virtual {v15}, Lnhi;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_4

    .line 950
    .line 951
    .line 952
    :try_start_4
    invoke-virtual {v13}, Ljava/io/FileOutputStream;->close()V
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_3
    .catch Ljava/lang/SecurityException; {:try_start_4 .. :try_end_4} :catch_2

    .line 953
    .line 954
    .line 955
    goto/16 :goto_13

    .line 956
    .line 957
    :cond_18
    :try_start_5
    invoke-virtual {v11}, Laawz;->O()V

    .line 958
    .line 959
    .line 960
    iget-object v0, v11, Laawz;->b:Laaxe;

    .line 961
    .line 962
    check-cast v0, Lnhu;

    .line 963
    .line 964
    invoke-virtual {v0}, Lnhu;->b()V

    .line 965
    .line 966
    .line 967
    iget-object v0, v0, Lnhu;->b:Laaxu;

    .line 968
    .line 969
    invoke-static {v4, v0}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 970
    .line 971
    .line 972
    :try_start_6
    invoke-virtual {v15}, Lnhi;->close()V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_4

    .line 973
    .line 974
    .line 975
    :try_start_7
    invoke-virtual {v13}, Ljava/io/FileOutputStream;->close()V
    :try_end_7
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_3
    .catch Ljava/lang/SecurityException; {:try_start_7 .. :try_end_7} :catch_2

    .line 976
    .line 977
    .line 978
    invoke-virtual {v12}, Lwze;->f()Lxaf;

    .line 979
    .line 980
    .line 981
    move-result-object v0

    .line 982
    invoke-static {v3, v0}, Lnhe;->s(Landroid/content/Context;Ljava/util/Collection;)V

    .line 983
    .line 984
    .line 985
    invoke-static {v3}, Lnhe;->e(Landroid/content/Context;)Ljava/io/File;

    .line 986
    .line 987
    .line 988
    move-result-object v0

    .line 989
    invoke-virtual {v11}, Laawz;->J()Laaxe;

    .line 990
    .line 991
    .line 992
    move-result-object v2

    .line 993
    check-cast v2, Lnhu;

    .line 994
    .line 995
    :try_start_8
    new-instance v3, Ljava/io/FileOutputStream;

    .line 996
    .line 997
    invoke-direct {v3, v0}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_8
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_1
    .catch Ljava/lang/SecurityException; {:try_start_8 .. :try_end_8} :catch_0

    .line 998
    .line 999
    .line 1000
    :try_start_9
    invoke-virtual {v2, v3}, Laavp;->i(Ljava/io/OutputStream;)V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_0

    .line 1001
    .line 1002
    .line 1003
    :try_start_a
    invoke-virtual {v3}, Ljava/io/FileOutputStream;->close()V
    :try_end_a
    .catch Ljava/io/IOException; {:try_start_a .. :try_end_a} :catch_1
    .catch Ljava/lang/SecurityException; {:try_start_a .. :try_end_a} :catch_0

    .line 1004
    .line 1005
    .line 1006
    iget-object v2, v2, Lnhu;->b:Laaxu;

    .line 1007
    .line 1008
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1009
    .line 1010
    .line 1011
    move-result-object v2

    .line 1012
    move-wide/from16 v10, v16

    .line 1013
    .line 1014
    :goto_c
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 1015
    .line 1016
    .line 1017
    move-result v3

    .line 1018
    if-eqz v3, :cond_1a

    .line 1019
    .line 1020
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1021
    .line 1022
    .line 1023
    move-result-object v3

    .line 1024
    check-cast v3, Lnhw;

    .line 1025
    .line 1026
    iget-object v3, v3, Lnhw;->d:Laaxu;

    .line 1027
    .line 1028
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1029
    .line 1030
    .line 1031
    move-result-object v3

    .line 1032
    :goto_d
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 1033
    .line 1034
    .line 1035
    move-result v4

    .line 1036
    if-eqz v4, :cond_19

    .line 1037
    .line 1038
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1039
    .line 1040
    .line 1041
    move-result-object v4

    .line 1042
    check-cast v4, Lnhv;

    .line 1043
    .line 1044
    iget-wide v6, v4, Lnhv;->d:J

    .line 1045
    .line 1046
    add-long/2addr v10, v6

    .line 1047
    goto :goto_d

    .line 1048
    :cond_19
    goto :goto_c

    .line 1049
    :cond_1a
    invoke-virtual/range {v18 .. v18}, Ljava/io/File;->length()J

    .line 1050
    .line 1051
    .line 1052
    move-result-wide v2

    .line 1053
    invoke-virtual {v0}, Ljava/io/File;->length()J

    .line 1054
    .line 1055
    .line 1056
    move-result-wide v6

    .line 1057
    add-long/2addr v6, v2

    .line 1058
    sget-object v0, Lnhf;->f:Lnhf;

    .line 1059
    .line 1060
    invoke-static {v10, v11}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 1061
    .line 1062
    .line 1063
    move-result-object v4

    .line 1064
    const/4 v8, 0x2

    .line 1065
    new-array v9, v8, [Ljava/lang/Object;

    .line 1066
    .line 1067
    aput-object v4, v9, v24

    .line 1068
    .line 1069
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 1070
    .line 1071
    .line 1072
    move-result-object v4

    .line 1073
    const/4 v7, 0x1

    .line 1074
    aput-object v4, v9, v7

    .line 1075
    .line 1076
    invoke-interface {v5, v0, v9}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1077
    .line 1078
    .line 1079
    sget-object v0, Lnhf;->g:Lnhf;

    .line 1080
    .line 1081
    long-to-float v2, v2

    .line 1082
    long-to-float v3, v10

    .line 1083
    div-float/2addr v2, v3

    .line 1084
    const/high16 v3, 0x42c80000    # 100.0f

    .line 1085
    .line 1086
    mul-float/2addr v2, v3

    .line 1087
    float-to-int v2, v2

    .line 1088
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1089
    .line 1090
    .line 1091
    move-result-object v2

    .line 1092
    new-array v3, v7, [Ljava/lang/Object;

    .line 1093
    .line 1094
    aput-object v2, v3, v24

    .line 1095
    .line 1096
    invoke-interface {v5, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1097
    .line 1098
    .line 1099
    sget-object v0, Lnhf;->e:Lnhf;

    .line 1100
    .line 1101
    move/from16 v2, v24

    .line 1102
    .line 1103
    new-array v3, v2, [Ljava/lang/Object;

    .line 1104
    .line 1105
    invoke-interface {v5, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1106
    .line 1107
    .line 1108
    const/4 v8, 0x2

    .line 1109
    new-array v0, v8, [Ljava/lang/String;

    .line 1110
    .line 1111
    invoke-static {}, Lnhe;->k()Ljava/lang/String;

    .line 1112
    .line 1113
    .line 1114
    move-result-object v3

    .line 1115
    aput-object v3, v0, v2

    .line 1116
    .line 1117
    invoke-static {}, Lnhe;->j()Ljava/lang/String;

    .line 1118
    .line 1119
    .line 1120
    move-result-object v2

    .line 1121
    aput-object v2, v0, v7

    .line 1122
    .line 1123
    goto/16 :goto_13

    .line 1124
    .line 1125
    :catchall_0
    move-exception v0

    .line 1126
    move-object v2, v0

    .line 1127
    :try_start_b
    invoke-virtual {v3}, Ljava/io/FileOutputStream;->close()V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_1

    .line 1128
    .line 1129
    .line 1130
    goto :goto_e

    .line 1131
    :catchall_1
    move-exception v0

    .line 1132
    :try_start_c
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 1133
    .line 1134
    .line 1135
    :goto_e
    throw v2
    :try_end_c
    .catch Ljava/io/IOException; {:try_start_c .. :try_end_c} :catch_1
    .catch Ljava/lang/SecurityException; {:try_start_c .. :try_end_c} :catch_0

    .line 1136
    :catch_0
    move-exception v0

    .line 1137
    goto :goto_f

    .line 1138
    :catch_1
    move-exception v0

    .line 1139
    :goto_f
    move-object/from16 v22, v0

    .line 1140
    .line 1141
    sget-object v0, Lnhk;->a:Lxhg;

    .line 1142
    .line 1143
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 1144
    .line 1145
    .line 1146
    move-result-object v16

    .line 1147
    const-string v19, "getBackupFiles"

    .line 1148
    .line 1149
    const/16 v20, 0xa2

    .line 1150
    .line 1151
    const-string v17, "Failed to write BackupInfo to the file."

    .line 1152
    .line 1153
    const-string v18, "com/google/android/libraries/inputmethod/backup/FileBackupRestoreHelper"

    .line 1154
    .line 1155
    invoke-static/range {v16 .. v22}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 1156
    .line 1157
    .line 1158
    sget-object v0, Lnhf;->b:Lnhf;

    .line 1159
    .line 1160
    const/4 v2, 0x3

    .line 1161
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1162
    .line 1163
    .line 1164
    move-result-object v2

    .line 1165
    const/4 v7, 0x1

    .line 1166
    new-array v3, v7, [Ljava/lang/Object;

    .line 1167
    .line 1168
    const/16 v24, 0x0

    .line 1169
    .line 1170
    aput-object v2, v3, v24

    .line 1171
    .line 1172
    invoke-interface {v5, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1173
    .line 1174
    .line 1175
    sget-object v0, Lnih;->g:[Ljava/lang/String;

    .line 1176
    .line 1177
    goto :goto_13

    .line 1178
    :catchall_2
    move-exception v0

    .line 1179
    move-object v2, v0

    .line 1180
    :try_start_d
    invoke-virtual {v15}, Lnhi;->close()V
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_3

    .line 1181
    .line 1182
    .line 1183
    goto :goto_10

    .line 1184
    :catchall_3
    move-exception v0

    .line 1185
    :try_start_e
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 1186
    .line 1187
    .line 1188
    :goto_10
    throw v2
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_4

    .line 1189
    :catchall_4
    move-exception v0

    .line 1190
    move-object v2, v0

    .line 1191
    :try_start_f
    invoke-virtual {v13}, Ljava/io/FileOutputStream;->close()V
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_5

    .line 1192
    .line 1193
    .line 1194
    goto :goto_11

    .line 1195
    :catchall_5
    move-exception v0

    .line 1196
    :try_start_10
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 1197
    .line 1198
    .line 1199
    :goto_11
    throw v2
    :try_end_10
    .catch Ljava/io/IOException; {:try_start_10 .. :try_end_10} :catch_3
    .catch Ljava/lang/SecurityException; {:try_start_10 .. :try_end_10} :catch_2

    .line 1200
    :catch_2
    move-exception v0

    .line 1201
    goto :goto_12

    .line 1202
    :catch_3
    move-exception v0

    .line 1203
    :goto_12
    move-object/from16 v22, v0

    .line 1204
    .line 1205
    sget-object v0, Lnhk;->a:Lxhg;

    .line 1206
    .line 1207
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 1208
    .line 1209
    .line 1210
    move-result-object v16

    .line 1211
    const-string v19, "getBackupFiles"

    .line 1212
    .line 1213
    const/16 v20, 0x93

    .line 1214
    .line 1215
    const-string v17, "Failed to backup files"

    .line 1216
    .line 1217
    const-string v18, "com/google/android/libraries/inputmethod/backup/FileBackupRestoreHelper"

    .line 1218
    .line 1219
    invoke-static/range {v16 .. v22}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 1220
    .line 1221
    .line 1222
    sget-object v0, Lnhf;->b:Lnhf;

    .line 1223
    .line 1224
    const/16 v25, 0x2

    .line 1225
    .line 1226
    invoke-static/range {v25 .. v25}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1227
    .line 1228
    .line 1229
    move-result-object v2

    .line 1230
    const/4 v7, 0x1

    .line 1231
    new-array v3, v7, [Ljava/lang/Object;

    .line 1232
    .line 1233
    const/16 v24, 0x0

    .line 1234
    .line 1235
    aput-object v2, v3, v24

    .line 1236
    .line 1237
    invoke-interface {v5, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1238
    .line 1239
    .line 1240
    sget-object v0, Lnih;->g:[Ljava/lang/String;

    .line 1241
    .line 1242
    :goto_13
    invoke-direct {v1, v0}, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->f([Ljava/lang/String;)V

    .line 1243
    .line 1244
    .line 1245
    :try_start_11
    invoke-super/range {p0 .. p3}, Lmpg;->onBackup(Landroid/os/ParcelFileDescriptor;Landroid/app/backup/BackupDataOutput;Landroid/os/ParcelFileDescriptor;)V

    .line 1246
    .line 1247
    .line 1248
    const-string v0, "BackupUtil.java"

    .line 1249
    .line 1250
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 1251
    .line 1252
    .line 1253
    move-result-object v2

    .line 1254
    invoke-static {v2}, Lnhh;->a(Lj$/time/Instant;)Ljava/lang/String;

    .line 1255
    .line 1256
    .line 1257
    move-result-object v2

    .line 1258
    const-string v3, "type: KEYVALUE_BACKUP, "

    .line 1259
    .line 1260
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1261
    .line 1262
    .line 1263
    move-result-object v2

    .line 1264
    invoke-virtual {v3, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1265
    .line 1266
    .line 1267
    move-result-object v2

    .line 1268
    sget-object v3, Lnhh;->a:Lxhg;

    .line 1269
    .line 1270
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 1271
    .line 1272
    .line 1273
    move-result-object v3

    .line 1274
    check-cast v3, Lxhd;

    .line 1275
    .line 1276
    const-string v4, "com/google/android/libraries/inputmethod/backup/BackupUtil"

    .line 1277
    .line 1278
    const-string v5, "saveBackupHistoryInfo"

    .line 1279
    .line 1280
    const/16 v6, 0x19

    .line 1281
    .line 1282
    invoke-interface {v3, v4, v5, v6, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1283
    .line 1284
    .line 1285
    move-result-object v0

    .line 1286
    check-cast v0, Lxhd;

    .line 1287
    .line 1288
    const-string v3, "Save backup history info: %s"

    .line 1289
    .line 1290
    invoke-interface {v0, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1291
    .line 1292
    .line 1293
    invoke-static {v1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 1294
    .line 1295
    .line 1296
    move-result-object v0

    .line 1297
    const-string v3, "recent_backup"

    .line 1298
    .line 1299
    invoke-virtual {v0, v3, v2}, Lcgm;->i(Ljava/lang/String;Ljava/lang/String;)V
    :try_end_11
    .catch Ljava/io/IOException; {:try_start_11 .. :try_end_11} :catch_4
    .catchall {:try_start_11 .. :try_end_11} :catchall_6

    .line 1300
    .line 1301
    .line 1302
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->getApplicationContext()Landroid/content/Context;

    .line 1303
    .line 1304
    .line 1305
    move-result-object v0

    .line 1306
    invoke-static {v0}, Lnhe;->n(Landroid/content/Context;)V

    .line 1307
    .line 1308
    .line 1309
    iget-object v0, v1, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->h:Lqib;

    .line 1310
    .line 1311
    if-eqz v0, :cond_1b

    .line 1312
    .line 1313
    sget-object v2, Lnhg;->a:Lnhg;

    .line 1314
    .line 1315
    invoke-interface {v0, v2}, Lqib;->c(Lqif;)V

    .line 1316
    .line 1317
    .line 1318
    :cond_1b
    iget-object v0, v1, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->i:Lqhw;

    .line 1319
    .line 1320
    sget-object v1, Lnhf;->a:Lnhf;

    .line 1321
    .line 1322
    const/16 v24, 0x0

    .line 1323
    .line 1324
    invoke-static/range {v24 .. v24}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1325
    .line 1326
    .line 1327
    move-result-object v2

    .line 1328
    const/4 v7, 0x1

    .line 1329
    new-array v3, v7, [Ljava/lang/Object;

    .line 1330
    .line 1331
    aput-object v2, v3, v24

    .line 1332
    .line 1333
    invoke-interface {v0, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1334
    .line 1335
    .line 1336
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 1337
    .line 1338
    const/16 v2, 0x1c

    .line 1339
    .line 1340
    if-lt v1, v2, :cond_1c

    .line 1341
    .line 1342
    if-eqz p2, :cond_1c

    .line 1343
    .line 1344
    sget-object v1, Lnhf;->i:Lnhf;

    .line 1345
    .line 1346
    invoke-static/range {p2 .. p2}, Lnhe;->u(Landroid/app/backup/BackupDataOutput;)Z

    .line 1347
    .line 1348
    .line 1349
    move-result v2

    .line 1350
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 1351
    .line 1352
    .line 1353
    move-result-object v2

    .line 1354
    new-array v3, v7, [Ljava/lang/Object;

    .line 1355
    .line 1356
    aput-object v2, v3, v24

    .line 1357
    .line 1358
    invoke-interface {v0, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1359
    .line 1360
    .line 1361
    sget-object v1, Lnhf;->j:Lnhf;

    .line 1362
    .line 1363
    invoke-static/range {p2 .. p2}, Lnhe;->v(Landroid/app/backup/BackupDataOutput;)Z

    .line 1364
    .line 1365
    .line 1366
    move-result v2

    .line 1367
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 1368
    .line 1369
    .line 1370
    move-result-object v2

    .line 1371
    new-array v3, v7, [Ljava/lang/Object;

    .line 1372
    .line 1373
    aput-object v2, v3, v24

    .line 1374
    .line 1375
    invoke-interface {v0, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1376
    .line 1377
    .line 1378
    :cond_1c
    return-void

    .line 1379
    :catch_4
    move-exception v0

    .line 1380
    :try_start_12
    iget-object v2, v1, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->i:Lqhw;

    .line 1381
    .line 1382
    sget-object v3, Lnhf;->a:Lnhf;

    .line 1383
    .line 1384
    const/4 v7, 0x1

    .line 1385
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1386
    .line 1387
    .line 1388
    move-result-object v4

    .line 1389
    new-array v5, v7, [Ljava/lang/Object;

    .line 1390
    .line 1391
    const/16 v24, 0x0

    .line 1392
    .line 1393
    aput-object v4, v5, v24

    .line 1394
    .line 1395
    invoke-interface {v2, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1396
    .line 1397
    .line 1398
    throw v0
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_6

    .line 1399
    :catchall_6
    move-exception v0

    .line 1400
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->getApplicationContext()Landroid/content/Context;

    .line 1401
    .line 1402
    .line 1403
    move-result-object v1

    .line 1404
    invoke-static {v1}, Lnhe;->n(Landroid/content/Context;)V

    .line 1405
    .line 1406
    .line 1407
    throw v0
.end method

.method public final onCreate()V
    .locals 2

    .line 1
    new-instance v0, Landroid/app/backup/SharedPreferencesBackupHelper;

    .line 2
    .line 3
    const-string v1, "persistent_backup_agent_helper"

    .line 4
    .line 5
    filled-new-array {v1}, [Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-direct {v0, p0, v1}, Landroid/app/backup/SharedPreferencesBackupHelper;-><init>(Landroid/content/Context;[Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    const-string v1, "persistent_backup_agent_helper_prefs"

    .line 13
    .line 14
    invoke-virtual {p0, v1, v0}, Lmpg;->addHelper(Ljava/lang/String;Landroid/app/backup/BackupHelper;)V

    .line 15
    .line 16
    .line 17
    sget-object v0, Lskh;->c:Lqpc;

    .line 18
    .line 19
    invoke-static {v0}, Lqpg;->f(Lqpc;)Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-nez v0, :cond_0

    .line 24
    .line 25
    sget-object v0, Lskh;->a:Lqpc;

    .line 26
    .line 27
    invoke-static {v0}, Lqpg;->g(Lqpc;)Z

    .line 28
    .line 29
    .line 30
    :cond_0
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->i:Lqhw;

    .line 31
    .line 32
    sget-object v1, Lnhg;->a:Lnhg;

    .line 33
    .line 34
    invoke-interface {v0, v1}, Lqhw;->e(Lqif;)Lqib;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->h:Lqib;

    .line 39
    .line 40
    return-void
.end method

.method public final onQuotaExceeded(JJ)V
    .locals 6

    .line 1
    sget-object v0, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->b:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x15a

    .line 10
    .line 11
    const-string v2, "BackupAgent.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/backup/BackupAgent"

    .line 14
    .line 15
    const-string v4, "onQuotaExceeded"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "Quota is exceeded: backupDataBytes %d, quotaBytes %d"

    .line 24
    .line 25
    move-wide v2, p1

    .line 26
    move-wide v4, p3

    .line 27
    invoke-interface/range {v0 .. v5}, Lxhd;->D(Ljava/lang/String;JJ)V

    .line 28
    .line 29
    .line 30
    invoke-super {p0, v2, v3, v4, v5}, Lmpg;->onQuotaExceeded(JJ)V

    .line 31
    .line 32
    .line 33
    sget-object p1, Lnhf;->a:Lnhf;

    .line 34
    .line 35
    const/16 p2, 0x8

    .line 36
    .line 37
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 38
    .line 39
    .line 40
    move-result-object p2

    .line 41
    const/4 p3, 0x1

    .line 42
    new-array p3, p3, [Ljava/lang/Object;

    .line 43
    .line 44
    const/4 p4, 0x0

    .line 45
    aput-object p2, p3, p4

    .line 46
    .line 47
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->i:Lqhw;

    .line 48
    .line 49
    invoke-interface {p0, p1, p3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    return-void
.end method

.method public final onRestore(Landroid/app/backup/BackupDataInput;ILandroid/os/ParcelFileDescriptor;)V
    .locals 27

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move/from16 v2, p2

    .line 4
    .line 5
    invoke-direct {v1}, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->g()V

    .line 6
    .line 7
    .line 8
    new-instance v0, Lwza;

    .line 9
    .line 10
    const/4 v3, 0x4

    .line 11
    invoke-direct {v0, v3}, Lwza;-><init>(I)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->getApplicationContext()Landroid/content/Context;

    .line 15
    .line 16
    .line 17
    move-result-object v4

    .line 18
    invoke-static {v4}, Lnhe;->d(Landroid/content/Context;)Lwze;

    .line 19
    .line 20
    .line 21
    move-result-object v4

    .line 22
    invoke-virtual {v4}, Lwze;->f()Lxaf;

    .line 23
    .line 24
    .line 25
    move-result-object v4

    .line 26
    invoke-virtual {v4}, Lxaf;->k()Lxfo;

    .line 27
    .line 28
    .line 29
    move-result-object v4

    .line 30
    :goto_0
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 31
    .line 32
    .line 33
    move-result v5

    .line 34
    if-eqz v5, :cond_0

    .line 35
    .line 36
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v5

    .line 40
    check-cast v5, Lqzm;

    .line 41
    .line 42
    invoke-virtual {v5}, Lqzm;->M()Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object v6

    .line 46
    invoke-virtual {v0, v6, v5}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    invoke-static {v1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 51
    .line 52
    .line 53
    move-result-object v4

    .line 54
    invoke-virtual {v4}, Lqzm;->M()Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object v5

    .line 58
    invoke-virtual {v0, v5, v4}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 59
    .line 60
    .line 61
    const/4 v4, 0x1

    .line 62
    invoke-virtual {v0, v4}, Lwza;->f(Z)Lwze;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    iput-object v0, v1, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->g:Lwze;

    .line 67
    .line 68
    sget-object v0, Lnhk;->a:Lxhg;

    .line 69
    .line 70
    invoke-static {}, Lnhe;->k()Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    invoke-static {}, Lnhe;->j()Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object v5

    .line 78
    filled-new-array {v0, v5}, [Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object v0

    .line 82
    invoke-direct {v1, v0}, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->f([Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    const/4 v5, 0x3

    .line 86
    const/4 v6, 0x0

    .line 87
    :try_start_0
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    invoke-static {v1, v0}, Lnhh;->b(Landroid/content/Context;Lj$/time/Instant;)V

    .line 92
    .line 93
    .line 94
    sget v0, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->d:I
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_7

    .line 95
    .line 96
    if-lez v0, :cond_1

    .line 97
    .line 98
    if-lt v2, v0, :cond_1

    .line 99
    .line 100
    :try_start_1
    invoke-super/range {p0 .. p3}, Lmpg;->onRestore(Landroid/app/backup/BackupDataInput;ILandroid/os/ParcelFileDescriptor;)V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0

    .line 101
    .line 102
    .line 103
    goto/16 :goto_3

    .line 104
    .line 105
    :cond_1
    :try_start_2
    const-string v0, "shared_pref"

    .line 106
    .line 107
    new-instance v8, Landroid/app/backup/SharedPreferencesBackupHelper;

    .line 108
    .line 109
    invoke-static {v1}, Lnhe;->l(Landroid/content/Context;)Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object v9

    .line 113
    filled-new-array {v9}, [Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object v9

    .line 117
    invoke-direct {v8, v1, v9}, Landroid/app/backup/SharedPreferencesBackupHelper;-><init>(Landroid/content/Context;[Ljava/lang/String;)V

    .line 118
    .line 119
    .line 120
    invoke-virtual {v1, v0, v8}, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->addHelper(Ljava/lang/String;Landroid/app/backup/BackupHelper;)V

    .line 121
    .line 122
    .line 123
    invoke-super/range {p0 .. p3}, Lmpg;->onRestore(Landroid/app/backup/BackupDataInput;ILandroid/os/ParcelFileDescriptor;)V

    .line 124
    .line 125
    .line 126
    const-string v0, "BackupAgent.java"

    .line 127
    .line 128
    new-instance v8, Ljava/io/File;

    .line 129
    .line 130
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->getApplicationInfo()Landroid/content/pm/ApplicationInfo;

    .line 131
    .line 132
    .line 133
    move-result-object v9

    .line 134
    iget-object v9, v9, Landroid/content/pm/ApplicationInfo;->dataDir:Ljava/lang/String;

    .line 135
    .line 136
    sget-object v10, Ljava/io/File;->separator:Ljava/lang/String;

    .line 137
    .line 138
    new-instance v11, Ljava/lang/StringBuilder;

    .line 139
    .line 140
    invoke-direct {v11}, Ljava/lang/StringBuilder;-><init>()V

    .line 141
    .line 142
    .line 143
    invoke-virtual {v11, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 144
    .line 145
    .line 146
    invoke-virtual {v11, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 147
    .line 148
    .line 149
    const-string v9, "shared_prefs"

    .line 150
    .line 151
    invoke-virtual {v11, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 152
    .line 153
    .line 154
    invoke-virtual {v11}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 155
    .line 156
    .line 157
    move-result-object v9

    .line 158
    invoke-direct {v8, v9}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 159
    .line 160
    .line 161
    new-instance v9, Ljava/io/File;

    .line 162
    .line 163
    invoke-static {v1}, Lnhe;->l(Landroid/content/Context;)Ljava/lang/String;

    .line 164
    .line 165
    .line 166
    move-result-object v10

    .line 167
    const-string v11, ".xml"

    .line 168
    .line 169
    invoke-virtual {v10, v11}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 170
    .line 171
    .line 172
    move-result-object v10

    .line 173
    invoke-direct {v9, v8, v10}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 174
    .line 175
    .line 176
    new-instance v10, Ljava/io/File;

    .line 177
    .line 178
    const-string v11, "restore_default_shared_preference.xml"

    .line 179
    .line 180
    invoke-direct {v10, v8, v11}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 181
    .line 182
    .line 183
    sget-object v8, Lskp;->b:Lskp;

    .line 184
    .line 185
    invoke-virtual {v8, v9, v10}, Lskp;->b(Ljava/io/File;Ljava/io/File;)Z

    .line 186
    .line 187
    .line 188
    move-result v8
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_7

    .line 189
    if-eqz v8, :cond_2

    .line 190
    .line 191
    :try_start_3
    const-string v8, "restore_default_shared_preference"

    .line 192
    .line 193
    invoke-virtual {v1, v8, v6}, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    .line 194
    .line 195
    .line 196
    move-result-object v8

    .line 197
    goto :goto_1

    .line 198
    :cond_2
    const/4 v8, 0x0

    .line 199
    :goto_1
    if-nez v8, :cond_3

    .line 200
    .line 201
    sget-object v8, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->b:Lxhg;

    .line 202
    .line 203
    invoke-virtual {v8}, Lxgw;->d()Lxhu;

    .line 204
    .line 205
    .line 206
    move-result-object v8

    .line 207
    check-cast v8, Lxhd;

    .line 208
    .line 209
    const-string v9, "com/google/android/libraries/inputmethod/backup/BackupAgent"

    .line 210
    .line 211
    const-string v10, "restoreDefaultSharedPreferences"

    .line 212
    .line 213
    const/16 v11, 0x12b

    .line 214
    .line 215
    invoke-interface {v8, v9, v10, v11, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 216
    .line 217
    .line 218
    move-result-object v0

    .line 219
    check-cast v0, Lxhd;

    .line 220
    .line 221
    const-string v8, "Failed to get temporary SharedPreferences for restore default SharedPreferences."

    .line 222
    .line 223
    invoke-interface {v0, v8}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_0

    .line 224
    .line 225
    .line 226
    goto :goto_3

    .line 227
    :cond_3
    :try_start_4
    invoke-static {v1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 228
    .line 229
    .line 230
    move-result-object v0

    .line 231
    invoke-virtual {v0, v5}, Lqzm;->as(I)Landroid/content/SharedPreferences;

    .line 232
    .line 233
    .line 234
    move-result-object v0

    .line 235
    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 236
    .line 237
    .line 238
    move-result-object v0

    .line 239
    invoke-interface {v8}, Landroid/content/SharedPreferences;->getAll()Ljava/util/Map;

    .line 240
    .line 241
    .line 242
    move-result-object v9

    .line 243
    invoke-interface {v9}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 244
    .line 245
    .line 246
    move-result-object v10

    .line 247
    invoke-interface {v10}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 248
    .line 249
    .line 250
    move-result-object v10

    .line 251
    :goto_2
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 252
    .line 253
    .line 254
    move-result v11
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_7

    .line 255
    if-eqz v11, :cond_5

    .line 256
    .line 257
    :try_start_5
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 258
    .line 259
    .line 260
    move-result-object v11

    .line 261
    check-cast v11, Ljava/util/Map$Entry;

    .line 262
    .line 263
    invoke-interface {v11}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 264
    .line 265
    .line 266
    move-result-object v12

    .line 267
    if-eqz v12, :cond_4

    .line 268
    .line 269
    invoke-interface {v11}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 270
    .line 271
    .line 272
    move-result-object v11

    .line 273
    check-cast v11, Ljava/lang/String;

    .line 274
    .line 275
    invoke-static {v0, v11, v12}, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->c(Landroid/content/SharedPreferences$Editor;Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_0

    .line 276
    .line 277
    .line 278
    :cond_4
    goto :goto_2

    .line 279
    :cond_5
    :try_start_6
    invoke-interface {v9}, Ljava/util/Map;->size()I

    .line 280
    .line 281
    .line 282
    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V

    .line 283
    .line 284
    .line 285
    invoke-interface {v8}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 286
    .line 287
    .line 288
    move-result-object v0

    .line 289
    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->clear()Landroid/content/SharedPreferences$Editor;

    .line 290
    .line 291
    .line 292
    move-result-object v0

    .line 293
    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V

    .line 294
    .line 295
    .line 296
    :goto_3
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->getApplicationContext()Landroid/content/Context;

    .line 297
    .line 298
    .line 299
    move-result-object v8

    .line 300
    iget-object v9, v1, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->i:Lqhw;

    .line 301
    .line 302
    invoke-static {v8}, Lnhe;->p(Landroid/content/Context;)V

    .line 303
    .line 304
    .line 305
    invoke-static {v8}, Lnhe;->o(Landroid/content/Context;)V

    .line 306
    .line 307
    .line 308
    const-string v0, "BackupHelper.java"

    .line 309
    .line 310
    invoke-static {v8}, Lnhe;->e(Landroid/content/Context;)Ljava/io/File;

    .line 311
    .line 312
    .line 313
    move-result-object v10

    .line 314
    invoke-virtual {v10}, Ljava/io/File;->exists()Z

    .line 315
    .line 316
    .line 317
    move-result v11
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_7

    .line 318
    if-nez v11, :cond_6

    .line 319
    .line 320
    :try_start_7
    sget-object v10, Lnhe;->a:Lxhg;

    .line 321
    .line 322
    invoke-virtual {v10}, Lxgw;->c()Lxhu;

    .line 323
    .line 324
    .line 325
    move-result-object v10

    .line 326
    check-cast v10, Lxhd;

    .line 327
    .line 328
    const-string v11, "com/google/android/libraries/inputmethod/backup/BackupHelper"

    .line 329
    .line 330
    const-string v12, "parseBackupData"

    .line 331
    .line 332
    const/16 v13, 0x11b

    .line 333
    .line 334
    invoke-interface {v10, v11, v12, v13, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 335
    .line 336
    .line 337
    move-result-object v0

    .line 338
    check-cast v0, Lxhd;

    .line 339
    .line 340
    const-string v10, "The backup data file doesn\'t exist after restore."

    .line 341
    .line 342
    invoke-interface {v0, v10}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_7
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_0

    .line 343
    .line 344
    .line 345
    const/4 v10, 0x0

    .line 346
    goto :goto_4

    .line 347
    :cond_6
    :try_start_8
    invoke-static {v10}, Lnhe;->a(Ljava/io/File;)Lnhu;

    .line 348
    .line 349
    .line 350
    move-result-object v0

    .line 351
    move-object v10, v0

    .line 352
    :goto_4
    if-eqz v10, :cond_15

    .line 353
    .line 354
    iget-object v0, v10, Lnhu;->b:Laaxu;

    .line 355
    .line 356
    invoke-interface {v0}, Laaxu;->size()I

    .line 357
    .line 358
    .line 359
    move-result v0

    .line 360
    if-eqz v0, :cond_15

    .line 361
    .line 362
    invoke-static {v8}, Lnhe;->h(Landroid/content/Context;)Ljava/io/File;

    .line 363
    .line 364
    .line 365
    move-result-object v11

    .line 366
    const-string v0, "FileBackupRestoreHelper.java"

    .line 367
    .line 368
    iget-object v12, v10, Lnhu;->b:Laaxu;

    .line 369
    .line 370
    invoke-interface {v12}, Laaxu;->size()I

    .line 371
    .line 372
    .line 373
    move-result v12
    :try_end_8
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_7

    .line 374
    if-nez v12, :cond_7

    .line 375
    .line 376
    :try_start_9
    sget-object v0, Lxei;->b:Lwze;
    :try_end_9
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_0

    .line 377
    .line 378
    goto :goto_5

    .line 379
    :cond_7
    :try_start_a
    invoke-virtual {v11}, Ljava/io/File;->exists()Z

    .line 380
    .line 381
    .line 382
    move-result v12
    :try_end_a
    .catch Ljava/io/IOException; {:try_start_a .. :try_end_a} :catch_7

    .line 383
    const-string v13, "parseRestoredFile"

    .line 384
    .line 385
    if-nez v12, :cond_8

    .line 386
    .line 387
    :try_start_b
    sget-object v3, Lnhk;->a:Lxhg;

    .line 388
    .line 389
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 390
    .line 391
    .line 392
    move-result-object v3

    .line 393
    check-cast v3, Lxhd;

    .line 394
    .line 395
    const-string v7, "com/google/android/libraries/inputmethod/backup/FileBackupRestoreHelper"

    .line 396
    .line 397
    const/16 v12, 0x1db

    .line 398
    .line 399
    invoke-interface {v3, v7, v13, v12, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 400
    .line 401
    .line 402
    move-result-object v0

    .line 403
    check-cast v0, Lxhd;

    .line 404
    .line 405
    const-string v3, "The backup file %s doesn\'t exist"

    .line 406
    .line 407
    invoke-interface {v0, v3, v11}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 408
    .line 409
    .line 410
    sget-object v0, Lxei;->b:Lwze;
    :try_end_b
    .catch Ljava/io/IOException; {:try_start_b .. :try_end_b} :catch_0

    .line 411
    .line 412
    goto :goto_5

    .line 413
    :cond_8
    :try_start_c
    iget-object v0, v10, Lnhu;->b:Laaxu;

    .line 414
    .line 415
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 416
    .line 417
    .line 418
    move-result v12

    .line 419
    const-string v14, "FileBackupFunction.java"
    :try_end_c
    .catch Ljava/io/IOException; {:try_start_c .. :try_end_c} :catch_7

    .line 420
    .line 421
    if-eqz v12, :cond_9

    .line 422
    .line 423
    :try_start_d
    sget-object v0, Lxei;->b:Lwze;
    :try_end_d
    .catch Ljava/io/IOException; {:try_start_d .. :try_end_d} :catch_0

    .line 424
    .line 425
    :goto_5
    move/from16 v22, v5

    .line 426
    .line 427
    move/from16 v23, v6

    .line 428
    .line 429
    move-object/from16 v25, v9

    .line 430
    .line 431
    move-object/from16 v26, v10

    .line 432
    .line 433
    move-object/from16 v24, v11

    .line 434
    .line 435
    goto/16 :goto_12

    .line 436
    .line 437
    :catch_0
    move-exception v0

    .line 438
    move/from16 v22, v5

    .line 439
    .line 440
    move/from16 v23, v6

    .line 441
    .line 442
    goto/16 :goto_17

    .line 443
    .line 444
    :cond_9
    :try_start_e
    new-instance v12, Ljava/util/ArrayList;

    .line 445
    .line 446
    invoke-direct {v12}, Ljava/util/ArrayList;-><init>()V

    .line 447
    .line 448
    .line 449
    new-instance v15, Lazo;

    .line 450
    .line 451
    invoke-direct {v15}, Lazo;-><init>()V
    :try_end_e
    .catch Ljava/io/IOException; {:try_start_e .. :try_end_e} :catch_7

    .line 452
    .line 453
    .line 454
    move/from16 v22, v5

    .line 455
    .line 456
    :try_start_f
    sget-object v5, Lskp;->b:Lskp;
    :try_end_f
    .catch Ljava/io/IOException; {:try_start_f .. :try_end_f} :catch_6

    .line 457
    .line 458
    move/from16 v23, v6

    .line 459
    .line 460
    :try_start_10
    new-instance v6, Ljava/util/zip/ZipFile;

    .line 461
    .line 462
    invoke-direct {v6, v11}, Ljava/util/zip/ZipFile;-><init>(Ljava/io/File;)V
    :try_end_10
    .catch Ljava/io/IOException; {:try_start_10 .. :try_end_10} :catch_4
    .catch Ljava/lang/SecurityException; {:try_start_10 .. :try_end_10} :catch_3

    .line 463
    .line 464
    .line 465
    :try_start_11
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 466
    .line 467
    .line 468
    move-result-object v0

    .line 469
    :goto_6
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 470
    .line 471
    .line 472
    move-result v16

    .line 473
    if-eqz v16, :cond_11

    .line 474
    .line 475
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 476
    .line 477
    .line 478
    move-result-object v16

    .line 479
    move-object/from16 v4, v16

    .line 480
    .line 481
    check-cast v4, Lnhw;

    .line 482
    .line 483
    iget-object v7, v4, Lnhw;->c:Ljava/lang/String;

    .line 484
    .line 485
    move-object/from16 p1, v0

    .line 486
    .line 487
    new-instance v0, Lwza;

    .line 488
    .line 489
    invoke-direct {v0, v3}, Lwza;-><init>(I)V

    .line 490
    .line 491
    .line 492
    iget-object v4, v4, Lnhw;->d:Laaxu;

    .line 493
    .line 494
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 495
    .line 496
    .line 497
    move-result-object v4

    .line 498
    :goto_7
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 499
    .line 500
    .line 501
    move-result v17

    .line 502
    if-eqz v17, :cond_10

    .line 503
    .line 504
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 505
    .line 506
    .line 507
    move-result-object v17

    .line 508
    move-object/from16 v3, v17

    .line 509
    .line 510
    check-cast v3, Lnhv;

    .line 511
    .line 512
    move-object/from16 p3, v4

    .line 513
    .line 514
    iget-object v4, v3, Lnhv;->c:Ljava/lang/String;

    .line 515
    .line 516
    invoke-static {v7, v4}, La;->T(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 517
    .line 518
    .line 519
    move-result-object v4

    .line 520
    invoke-virtual {v6, v4}, Ljava/util/zip/ZipFile;->getEntry(Ljava/lang/String;)Ljava/util/zip/ZipEntry;

    .line 521
    .line 522
    .line 523
    move-result-object v4
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_6

    .line 524
    move-object/from16 v24, v11

    .line 525
    .line 526
    const-string v11, "com/google/android/libraries/inputmethod/backup/FileBackupFunction"

    .line 527
    .line 528
    if-nez v4, :cond_a

    .line 529
    .line 530
    :try_start_12
    sget-object v4, Lnhi;->a:Lxhg;

    .line 531
    .line 532
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 533
    .line 534
    .line 535
    move-result-object v4

    .line 536
    check-cast v4, Lxhd;

    .line 537
    .line 538
    const/16 v1, 0x93

    .line 539
    .line 540
    invoke-interface {v4, v11, v13, v1, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 541
    .line 542
    .line 543
    move-result-object v1

    .line 544
    check-cast v1, Lxhd;

    .line 545
    .line 546
    const-string v4, "The zip entry of file(%s) in provider(%s) is null."

    .line 547
    .line 548
    iget-object v3, v3, Lnhv;->c:Ljava/lang/String;

    .line 549
    .line 550
    invoke-interface {v1, v4, v3, v7}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_0

    .line 551
    .line 552
    .line 553
    move-object/from16 v25, v9

    .line 554
    .line 555
    move-object/from16 v26, v10

    .line 556
    .line 557
    goto :goto_8

    .line 558
    :catchall_0
    move-exception v0

    .line 559
    move-object v1, v0

    .line 560
    move-object/from16 v25, v9

    .line 561
    .line 562
    move-object/from16 v26, v10

    .line 563
    .line 564
    goto/16 :goto_d

    .line 565
    .line 566
    :cond_a
    :try_start_13
    iget-object v1, v3, Lnhv;->c:Ljava/lang/String;

    .line 567
    .line 568
    invoke-static {v8, v7, v1}, Lnhe;->i(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Ljava/io/File;

    .line 569
    .line 570
    .line 571
    move-result-object v1

    .line 572
    invoke-interface {v12, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 573
    .line 574
    .line 575
    invoke-virtual {v6, v4}, Ljava/util/zip/ZipFile;->getInputStream(Ljava/util/zip/ZipEntry;)Ljava/io/InputStream;

    .line 576
    .line 577
    .line 578
    move-result-object v4
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_4

    .line 579
    if-eqz v4, :cond_b

    .line 580
    .line 581
    :try_start_14
    invoke-virtual {v5, v4, v1}, Lskp;->c(Ljava/io/InputStream;Ljava/io/File;)Z

    .line 582
    .line 583
    .line 584
    move-result v17

    .line 585
    if-eqz v17, :cond_b

    .line 586
    .line 587
    invoke-virtual {v1}, Ljava/io/File;->length()J

    .line 588
    .line 589
    .line 590
    move-result-wide v19
    :try_end_14
    .catchall {:try_start_14 .. :try_end_14} :catchall_1

    .line 591
    move-object/from16 v25, v9

    .line 592
    .line 593
    move-object/from16 v26, v10

    .line 594
    .line 595
    :try_start_15
    iget-wide v9, v3, Lnhv;->d:J
    :try_end_15
    .catchall {:try_start_15 .. :try_end_15} :catchall_2

    .line 596
    .line 597
    cmp-long v9, v19, v9

    .line 598
    .line 599
    if-nez v9, :cond_c

    .line 600
    .line 601
    :try_start_16
    invoke-virtual {v4}, Ljava/io/InputStream;->close()V

    .line 602
    .line 603
    .line 604
    iget-object v3, v3, Lnhv;->c:Ljava/lang/String;

    .line 605
    .line 606
    invoke-virtual {v0, v3, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V
    :try_end_16
    .catchall {:try_start_16 .. :try_end_16} :catchall_5

    .line 607
    .line 608
    .line 609
    :goto_8
    move-object/from16 v4, p3

    .line 610
    .line 611
    move-object/from16 v11, v24

    .line 612
    .line 613
    move-object/from16 v9, v25

    .line 614
    .line 615
    move-object/from16 v10, v26

    .line 616
    .line 617
    goto :goto_7

    .line 618
    :catchall_1
    move-exception v0

    .line 619
    move-object/from16 v25, v9

    .line 620
    .line 621
    move-object/from16 v26, v10

    .line 622
    .line 623
    goto :goto_a

    .line 624
    :cond_b
    move-object/from16 v25, v9

    .line 625
    .line 626
    move-object/from16 v26, v10

    .line 627
    .line 628
    :cond_c
    :try_start_17
    sget-object v0, Lnhi;->a:Lxhg;

    .line 629
    .line 630
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 631
    .line 632
    .line 633
    move-result-object v0

    .line 634
    check-cast v0, Lxhd;

    .line 635
    .line 636
    const/16 v1, 0x9e

    .line 637
    .line 638
    invoke-interface {v0, v11, v13, v1, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 639
    .line 640
    .line 641
    move-result-object v0

    .line 642
    check-cast v0, Lxhd;

    .line 643
    .line 644
    const-string v1, "Failed to parse the backup file: %s"

    .line 645
    .line 646
    invoke-virtual/range {v24 .. v24}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 647
    .line 648
    .line 649
    move-result-object v3

    .line 650
    invoke-interface {v0, v1, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 651
    .line 652
    .line 653
    invoke-interface {v12}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 654
    .line 655
    .line 656
    move-result-object v0

    .line 657
    :goto_9
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 658
    .line 659
    .line 660
    move-result v1

    .line 661
    if-eqz v1, :cond_d

    .line 662
    .line 663
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 664
    .line 665
    .line 666
    move-result-object v1

    .line 667
    check-cast v1, Ljava/io/File;

    .line 668
    .line 669
    const/4 v3, 0x0

    .line 670
    invoke-virtual {v5, v1, v3}, Lskp;->e(Ljava/io/File;Ljava/io/FileFilter;)Z

    .line 671
    .line 672
    .line 673
    goto :goto_9

    .line 674
    :cond_d
    sget-object v0, Lxei;->b:Lwze;
    :try_end_17
    .catchall {:try_start_17 .. :try_end_17} :catchall_2

    .line 675
    .line 676
    if-eqz v4, :cond_e

    .line 677
    .line 678
    :try_start_18
    invoke-virtual {v4}, Ljava/io/InputStream;->close()V
    :try_end_18
    .catchall {:try_start_18 .. :try_end_18} :catchall_5

    .line 679
    .line 680
    .line 681
    :cond_e
    :try_start_19
    invoke-virtual {v6}, Ljava/util/zip/ZipFile;->close()V
    :try_end_19
    .catch Ljava/io/IOException; {:try_start_19 .. :try_end_19} :catch_2
    .catch Ljava/lang/SecurityException; {:try_start_19 .. :try_end_19} :catch_1

    .line 682
    .line 683
    .line 684
    goto/16 :goto_12

    .line 685
    .line 686
    :catchall_2
    move-exception v0

    .line 687
    :goto_a
    move-object v1, v0

    .line 688
    if-eqz v4, :cond_f

    .line 689
    .line 690
    :try_start_1a
    invoke-virtual {v4}, Ljava/io/InputStream;->close()V
    :try_end_1a
    .catchall {:try_start_1a .. :try_end_1a} :catchall_3

    .line 691
    .line 692
    .line 693
    goto :goto_b

    .line 694
    :catchall_3
    move-exception v0

    .line 695
    :try_start_1b
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 696
    .line 697
    .line 698
    :cond_f
    :goto_b
    throw v1

    .line 699
    :catchall_4
    move-exception v0

    .line 700
    move-object/from16 v25, v9

    .line 701
    .line 702
    move-object/from16 v26, v10

    .line 703
    .line 704
    goto :goto_c

    .line 705
    :cond_10
    move-object/from16 v25, v9

    .line 706
    .line 707
    move-object/from16 v26, v10

    .line 708
    .line 709
    move-object/from16 v24, v11

    .line 710
    .line 711
    const/4 v1, 0x1

    .line 712
    invoke-virtual {v0, v1}, Lwza;->f(Z)Lwze;

    .line 713
    .line 714
    .line 715
    move-result-object v0

    .line 716
    invoke-interface {v15, v7, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_1b
    .catchall {:try_start_1b .. :try_end_1b} :catchall_5

    .line 717
    .line 718
    .line 719
    move-object/from16 v0, p1

    .line 720
    .line 721
    move-object/from16 v11, v24

    .line 722
    .line 723
    move-object/from16 v9, v25

    .line 724
    .line 725
    move-object/from16 v10, v26

    .line 726
    .line 727
    const/4 v3, 0x4

    .line 728
    goto/16 :goto_6

    .line 729
    .line 730
    :catchall_5
    move-exception v0

    .line 731
    goto :goto_c

    .line 732
    :cond_11
    move-object/from16 v25, v9

    .line 733
    .line 734
    move-object/from16 v26, v10

    .line 735
    .line 736
    move-object/from16 v24, v11

    .line 737
    .line 738
    :try_start_1c
    invoke-virtual {v6}, Ljava/util/zip/ZipFile;->close()V
    :try_end_1c
    .catch Ljava/io/IOException; {:try_start_1c .. :try_end_1c} :catch_2
    .catch Ljava/lang/SecurityException; {:try_start_1c .. :try_end_1c} :catch_1

    .line 739
    .line 740
    .line 741
    move-object v1, v15

    .line 742
    goto :goto_11

    .line 743
    :catchall_6
    move-exception v0

    .line 744
    move-object/from16 v25, v9

    .line 745
    .line 746
    move-object/from16 v26, v10

    .line 747
    .line 748
    move-object/from16 v24, v11

    .line 749
    .line 750
    :goto_c
    move-object v1, v0

    .line 751
    :goto_d
    :try_start_1d
    invoke-virtual {v6}, Ljava/util/zip/ZipFile;->close()V
    :try_end_1d
    .catchall {:try_start_1d .. :try_end_1d} :catchall_7

    .line 752
    .line 753
    .line 754
    goto :goto_e

    .line 755
    :catchall_7
    move-exception v0

    .line 756
    :try_start_1e
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 757
    .line 758
    .line 759
    :goto_e
    throw v1
    :try_end_1e
    .catch Ljava/io/IOException; {:try_start_1e .. :try_end_1e} :catch_2
    .catch Ljava/lang/SecurityException; {:try_start_1e .. :try_end_1e} :catch_1

    .line 760
    :catch_1
    move-exception v0

    .line 761
    goto :goto_10

    .line 762
    :catch_2
    move-exception v0

    .line 763
    goto :goto_10

    .line 764
    :catch_3
    move-exception v0

    .line 765
    goto :goto_f

    .line 766
    :catch_4
    move-exception v0

    .line 767
    :goto_f
    move-object/from16 v25, v9

    .line 768
    .line 769
    move-object/from16 v26, v10

    .line 770
    .line 771
    move-object/from16 v24, v11

    .line 772
    .line 773
    :goto_10
    move-object/from16 v21, v0

    .line 774
    .line 775
    :try_start_1f
    sget-object v0, Lnhi;->a:Lxhg;

    .line 776
    .line 777
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 778
    .line 779
    .line 780
    move-result-object v0

    .line 781
    const-string v18, "parseRestoredFile"

    .line 782
    .line 783
    const-string v17, "com/google/android/libraries/inputmethod/backup/FileBackupFunction"

    .line 784
    .line 785
    invoke-virtual/range {v24 .. v24}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 786
    .line 787
    .line 788
    move-result-object v16

    .line 789
    move-object v1, v15

    .line 790
    const-string v15, "Failed to parse the backup file: %s"

    .line 791
    .line 792
    const/16 v19, 0xab

    .line 793
    .line 794
    move-object/from16 v20, v14

    .line 795
    .line 796
    move-object v14, v0

    .line 797
    invoke-static/range {v14 .. v21}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 798
    .line 799
    .line 800
    :goto_11
    move-object v0, v1

    .line 801
    :goto_12
    invoke-static {v8, v0}, Lnhk;->c(Landroid/content/Context;Ljava/util/Map;)Z

    .line 802
    .line 803
    .line 804
    move-result v0

    .line 805
    if-eqz v0, :cond_12

    .line 806
    .line 807
    invoke-static {v8}, Lnhe;->m(Landroid/content/Context;)V

    .line 808
    .line 809
    .line 810
    sget-object v0, Lnhf;->c:Lnhf;

    .line 811
    .line 812
    const/4 v1, 0x1

    .line 813
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 814
    .line 815
    .line 816
    move-result-object v2

    .line 817
    new-array v3, v1, [Ljava/lang/Object;

    .line 818
    .line 819
    aput-object v2, v3, v23

    .line 820
    .line 821
    move-object/from16 v1, v25

    .line 822
    .line 823
    invoke-interface {v1, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 824
    .line 825
    .line 826
    goto :goto_13

    .line 827
    :cond_12
    move-object/from16 v7, v26

    .line 828
    .line 829
    invoke-static {v8, v7}, Lnhk;->a(Landroid/content/Context;Lnhu;)Lnhu;

    .line 830
    .line 831
    .line 832
    move-result-object v0

    .line 833
    iget-object v1, v0, Lnhu;->b:Laaxu;

    .line 834
    .line 835
    invoke-interface {v1}, Laaxu;->size()I

    .line 836
    .line 837
    .line 838
    move-result v1

    .line 839
    if-nez v1, :cond_13

    .line 840
    .line 841
    invoke-static {v8}, Lnhe;->m(Landroid/content/Context;)V

    .line 842
    .line 843
    .line 844
    invoke-static {v8}, Lnhe;->p(Landroid/content/Context;)V

    .line 845
    .line 846
    .line 847
    goto :goto_13

    .line 848
    :cond_13
    invoke-static {v8, v0}, Lnhe;->w(Landroid/content/Context;Lnhu;)Z

    .line 849
    .line 850
    .line 851
    move-result v0

    .line 852
    if-eqz v0, :cond_14

    .line 853
    .line 854
    invoke-static {v8}, Lnhe;->m(Landroid/content/Context;)V

    .line 855
    .line 856
    .line 857
    :cond_14
    invoke-static {v8}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 858
    .line 859
    .line 860
    move-result-object v0

    .line 861
    const-string v1, "restore_app_version"

    .line 862
    .line 863
    invoke-virtual {v0, v1, v2}, Lcgm;->g(Ljava/lang/String;I)V

    .line 864
    .line 865
    .line 866
    const-string v1, "last_manual_restore_app_version"

    .line 867
    .line 868
    invoke-static {v8}, Lskm;->c(Landroid/content/Context;)J

    .line 869
    .line 870
    .line 871
    move-result-wide v2

    .line 872
    invoke-virtual {v0, v1, v2, v3}, Lcgm;->h(Ljava/lang/String;J)V

    .line 873
    .line 874
    .line 875
    const-string v1, "restore_timestamp"

    .line 876
    .line 877
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 878
    .line 879
    .line 880
    move-result-object v2

    .line 881
    invoke-virtual {v2}, Lj$/time/Instant;->toEpochMilli()J

    .line 882
    .line 883
    .line 884
    move-result-wide v2

    .line 885
    invoke-virtual {v0, v1, v2, v3}, Lcgm;->h(Ljava/lang/String;J)V

    .line 886
    .line 887
    .line 888
    const-string v1, "restore_times"

    .line 889
    .line 890
    const/4 v2, 0x1

    .line 891
    invoke-virtual {v0, v1, v2}, Lcgm;->g(Ljava/lang/String;I)V

    .line 892
    .line 893
    .line 894
    :goto_13
    invoke-static/range {v24 .. v24}, Lnhe;->q(Ljava/io/File;)V
    :try_end_1f
    .catch Ljava/io/IOException; {:try_start_1f .. :try_end_1f} :catch_5

    .line 895
    .line 896
    .line 897
    goto :goto_14

    .line 898
    :catch_5
    move-exception v0

    .line 899
    goto :goto_16

    .line 900
    :catch_6
    move-exception v0

    .line 901
    goto :goto_15

    .line 902
    :cond_15
    :goto_14
    return-void

    .line 903
    :catch_7
    move-exception v0

    .line 904
    move/from16 v22, v5

    .line 905
    .line 906
    :goto_15
    move/from16 v23, v6

    .line 907
    .line 908
    :goto_16
    move-object/from16 v1, p0

    .line 909
    .line 910
    :goto_17
    iget-object v1, v1, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->i:Lqhw;

    .line 911
    .line 912
    sget-object v2, Lnhf;->a:Lnhf;

    .line 913
    .line 914
    invoke-static/range {v22 .. v22}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 915
    .line 916
    .line 917
    move-result-object v3

    .line 918
    const/4 v4, 0x1

    .line 919
    new-array v4, v4, [Ljava/lang/Object;

    .line 920
    .line 921
    aput-object v3, v4, v23

    .line 922
    .line 923
    invoke-interface {v1, v2, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 924
    .line 925
    .line 926
    throw v0
.end method

.method public final onRestoreFinished()V
    .locals 8

    .line 1
    invoke-super {p0}, Lmpg;->onRestoreFinished()V

    .line 2
    .line 3
    .line 4
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    const-string v1, "backup_timestamp"

    .line 9
    .line 10
    const-wide/16 v2, -0x1

    .line 11
    .line 12
    invoke-virtual {v0, v1, v2, v3}, Lcgm;->c(Ljava/lang/String;J)J

    .line 13
    .line 14
    .line 15
    move-result-wide v0

    .line 16
    cmp-long v2, v0, v2

    .line 17
    .line 18
    const/4 v3, 0x0

    .line 19
    const/4 v4, 0x1

    .line 20
    if-eqz v2, :cond_0

    .line 21
    .line 22
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->i:Lqhw;

    .line 23
    .line 24
    sget-object v5, Lnhf;->h:Lnhf;

    .line 25
    .line 26
    sget-object v6, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 27
    .line 28
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 29
    .line 30
    .line 31
    move-result-object v6

    .line 32
    invoke-virtual {v6}, Lj$/time/Instant;->toEpochMilli()J

    .line 33
    .line 34
    .line 35
    move-result-wide v6

    .line 36
    sub-long/2addr v6, v0

    .line 37
    const-wide/32 v0, 0x5265c00

    .line 38
    .line 39
    .line 40
    div-long/2addr v6, v0

    .line 41
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    new-array v1, v4, [Ljava/lang/Object;

    .line 46
    .line 47
    aput-object v0, v1, v3

    .line 48
    .line 49
    invoke-interface {v2, v5, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    :cond_0
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->h:Lqib;

    .line 53
    .line 54
    if-eqz v0, :cond_1

    .line 55
    .line 56
    sget-object v1, Lnhg;->b:Lnhg;

    .line 57
    .line 58
    invoke-interface {v0, v1}, Lqib;->c(Lqif;)V

    .line 59
    .line 60
    .line 61
    :cond_1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/backup/BackupAgent;->i:Lqhw;

    .line 62
    .line 63
    sget-object v1, Lnhf;->a:Lnhf;

    .line 64
    .line 65
    const/4 v2, 0x2

    .line 66
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 67
    .line 68
    .line 69
    move-result-object v2

    .line 70
    new-array v4, v4, [Ljava/lang/Object;

    .line 71
    .line 72
    aput-object v2, v4, v3

    .line 73
    .line 74
    invoke-interface {v0, v1, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    invoke-static {v0}, Lnhh;->a(Lj$/time/Instant;)Ljava/lang/String;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    sget-object v1, Lnhh;->a:Lxhg;

    .line 90
    .line 91
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 92
    .line 93
    .line 94
    move-result-object v1

    .line 95
    check-cast v1, Lxhd;

    .line 96
    .line 97
    const/16 v2, 0x1f

    .line 98
    .line 99
    const-string v3, "BackupUtil.java"

    .line 100
    .line 101
    const-string v4, "com/google/android/libraries/inputmethod/backup/BackupUtil"

    .line 102
    .line 103
    const-string v5, "saveRestoreHistoryInfo"

    .line 104
    .line 105
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 106
    .line 107
    .line 108
    move-result-object v1

    .line 109
    check-cast v1, Lxhd;

    .line 110
    .line 111
    const-string v2, "type: KEYVALUE_RESTORE, "

    .line 112
    .line 113
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object v0

    .line 117
    const-string v2, "Save restore history info: %s"

    .line 118
    .line 119
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 120
    .line 121
    .line 122
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 123
    .line 124
    .line 125
    move-result-object p0

    .line 126
    const-string v1, "recent_restore"

    .line 127
    .line 128
    invoke-virtual {p0, v1, v0}, Lcgm;->i(Ljava/lang/String;Ljava/lang/String;)V

    .line 129
    .line 130
    .line 131
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 132
    .line 133
    .line 134
    move-result-object p0

    .line 135
    new-instance v0, Lnhq;

    .line 136
    .line 137
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 138
    .line 139
    .line 140
    const-string v1, "RestoreFinishedNotification.sendNotification->NotificationCenter.notify"

    .line 141
    .line 142
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 143
    .line 144
    .line 145
    :try_start_0
    invoke-virtual {p0, v0}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 146
    .line 147
    .line 148
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 149
    .line 150
    .line 151
    return-void

    .line 152
    :catchall_0
    move-exception p0

    .line 153
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 154
    .line 155
    .line 156
    throw p0
.end method
