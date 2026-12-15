.class public Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;
.super Llzs;
.source "PG"


# static fields
.field public static final a:Luey;

.field private static final f:Lyce;

.field private static g:Lyce;


# instance fields
.field public b:Landroid/content/Context;

.field public c:Llug;

.field public d:Llty;

.field public e:Ljava/lang/String;

.field private final h:Ljava/lang/Object;

.field private final i:Ljava/util/Map;

.field private final j:Ljava/util/Set;

.field private k:Luer;

.field private l:Lugo;

.field private m:Lyce;

.field private final n:Ljava/util/Map;

.field private final o:Ljava/util/Map;

.field private final p:Landroid/os/IBinder;

.field private q:Lppj;

.field private r:Lppj;

.field private s:Lacjv;


# direct methods
.method public static synthetic $r8$lambda$7yFM7fFTrbxxIw4saooezJO5994(Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;Lycb;Llwx;)V
    .locals 1

    .line 1
    invoke-interface {p1}, Lycb;->isCancelled()Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    new-instance p1, Llxc;

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    invoke-direct {p1, p2, v0}, Llxc;-><init>(Llwx;I)V

    .line 11
    .line 12
    .line 13
    invoke-direct {p0, p1}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->f(Llxf;)V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public static synthetic $r8$lambda$elG7aL0nNheYE8qgOgTttDQpQnY(Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;Ljava/lang/String;Ljava/lang/String;Llug;Ljava/lang/String;JLlwo;Llxp;Ljava/lang/String;Lufk;[BLjava/lang/String;[BLj$/util/Optional;Llwx;)V
    .locals 43

    move-object/from16 v1, p0

    move-object/from16 v2, p3

    move-object/from16 v4, p4

    move-wide/from16 v5, p5

    move-object/from16 v3, p7

    move-object/from16 v7, p10

    .line 1
    iget-object v8, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->k:Luer;

    invoke-virtual {v8}, Luer;->d()V

    :try_start_0
    sget-object v0, Lufj;->b:Lufj;

    .line 2
    invoke-interface {v2, v0}, Llug;->e(Lufj;)V

    iget-object v9, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->b:Landroid/content/Context;

    iget-object v0, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->d:Llty;

    .line 3
    invoke-interface {v0}, Llty;->ba()Z

    move-result v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_3c

    const/4 v12, 0x0

    if-eqz v0, :cond_a

    .line 4
    :try_start_1
    sget-object v0, Lmfr;->a:Llid;

    const-string v0, "Context must not be null"

    .line 5
    invoke-static {v9, v0}, Llqe;->aw(Ljava/lang/Object;Ljava/lang/Object;)V

    sget-object v0, Lmfr;->a:Llid;

    .line 6
    invoke-virtual {v0, v9}, Llid;->o(Landroid/content/Context;)V

    .line 7
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v15

    sget-object v17, Lmfr;->b:Ljava/lang/Object;

    .line 8
    monitor-enter v17
    :try_end_1
    .catch Llit; {:try_start_1 .. :try_end_1} :catch_a
    .catch Llis; {:try_start_1 .. :try_end_1} :catch_8
    .catchall {:try_start_1 .. :try_end_1} :catchall_7

    :try_start_2
    sget-boolean v0, Lmfr;->c:Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_5

    if-nez v0, :cond_0

    .line 9
    :try_start_3
    sget-object v0, Llsb;->d:Llsa;
    :try_end_3
    .catch Llrx; {:try_start_3 .. :try_end_3} :catch_1
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    const/16 p12, 0x2

    :try_start_4
    const-string v11, "com.google.android.gms.providerinstaller.dynamite"

    invoke-static {v9, v0, v11}, Llsb;->d(Landroid/content/Context;Llsa;Ljava/lang/String;)Llsb;

    move-result-object v0

    iget-object v0, v0, Llsb;->e:Landroid/content/Context;
    :try_end_4
    .catch Llrx; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    const/16 v18, 0x1

    goto :goto_2

    :catchall_0
    move-exception v0

    goto :goto_0

    :catch_0
    move-exception v0

    goto :goto_1

    :catchall_1
    move-exception v0

    const/16 p12, 0x2

    :goto_0
    move-object/from16 v22, v8

    move/from16 v20, v12

    goto/16 :goto_b

    :catch_1
    move-exception v0

    const/16 p12, 0x2

    .line 10
    :goto_1
    :try_start_5
    const-string v11, "ProviderInstaller"

    .line 11
    invoke-virtual {v0}, Llrx;->getMessage()Ljava/lang/String;

    move-result-object v0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    const/16 v18, 0x1

    :try_start_6
    const-string v13, "Failed to load providerinstaller module: "

    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v13, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    invoke-static {v11, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    const/4 v0, 0x0

    :goto_2
    if-eqz v0, :cond_1

    .line 12
    const-string v9, "com.google.android.gms.providerinstaller.ProviderInstallerImpl"

    .line 13
    invoke-static {v0, v9}, Lmfr;->a(Landroid/content/Context;Ljava/lang/String;)V

    .line 14
    monitor-exit v17

    move-object/from16 v22, v8

    move/from16 v20, v12

    goto/16 :goto_9

    :catchall_2
    move-exception v0

    const/16 v18, 0x1

    goto/16 :goto_a

    :cond_0
    const/16 p12, 0x2

    const/16 v18, 0x1

    .line 15
    :cond_1
    sget-boolean v11, Lmfr;->c:Z
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_4

    if-nez v11, :cond_4

    .line 16
    :try_start_7
    invoke-virtual {v9}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    move-result-object v0

    const-string v13, "com.google.android.gms.chimera"

    .line 17
    invoke-virtual {v0, v13}, Landroid/content/ContentResolver;->acquireUnstableContentProviderClient(Ljava/lang/String;)Landroid/content/ContentProviderClient;

    move-result-object v0

    if-eqz v0, :cond_2

    .line 18
    invoke-virtual {v0}, Landroid/content/ContentProviderClient;->release()Z
    :try_end_7
    .catch Ljava/lang/RuntimeException; {:try_start_7 .. :try_end_7} :catch_2
    .catchall {:try_start_7 .. :try_end_7} :catchall_4

    goto :goto_4

    :catch_2
    move-exception v0

    .line 19
    :try_start_8
    const-string v13, "ProviderInstaller"

    const-string v14, "Failed to probe GMS Core provider responsiveness."

    .line 20
    invoke-static {v13, v14, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 21
    :cond_2
    :try_start_9
    invoke-virtual {v9}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    move-result-object v0

    invoke-virtual {v0}, Landroid/content/pm/PackageManager;->getPackageInstaller()Landroid/content/pm/PackageInstaller;

    move-result-object v0

    invoke-virtual {v0}, Landroid/content/pm/PackageInstaller;->getAllSessions()Ljava/util/List;

    move-result-object v0

    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v0

    :goto_3
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    move-result v13

    if-eqz v13, :cond_4

    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v13

    check-cast v13, Landroid/content/pm/PackageInstaller$SessionInfo;

    const-string v14, "com.google.android.gms"

    .line 22
    invoke-virtual {v13}, Landroid/content/pm/PackageInstaller$SessionInfo;->getAppPackageName()Ljava/lang/String;

    move-result-object v10

    invoke-virtual {v14, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v10

    if-eqz v10, :cond_3

    .line 23
    invoke-virtual {v13}, Landroid/content/pm/PackageInstaller$SessionInfo;->isActive()Z

    move-result v10
    :try_end_9
    .catch Ljava/lang/RuntimeException; {:try_start_9 .. :try_end_9} :catch_3
    .catchall {:try_start_9 .. :try_end_9} :catchall_4

    if-eqz v10, :cond_3

    :try_start_a
    const-string v0, "ProviderInstaller"

    const-string v9, "Blocked due to GMS updating."

    .line 24
    invoke-static {v0, v9}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    new-instance v0, Llis;

    .line 25
    invoke-direct {v0}, Llis;-><init>()V

    throw v0

    :cond_3
    goto :goto_3

    .line 26
    :catch_3
    :cond_4
    :goto_4
    sget-boolean v0, Lliu;->d:Z

    if-nez v0, :cond_5

    .line 27
    invoke-static {v9, v12}, Lliu;->b(Landroid/content/Context;I)I

    move-result v0

    if-eqz v0, :cond_5

    const-string v0, "GooglePlayServicesUtil"

    const-string v10, "Invalid GmsCore APK, remote loading disabled."

    .line 28
    invoke-static {v0, v10}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_4

    goto :goto_5

    .line 29
    :cond_5
    :try_start_b
    const-string v0, "com.google.android.gms"

    const/4 v10, 0x3

    .line 30
    invoke-virtual {v9, v0, v10}, Landroid/content/Context;->createPackageContext(Ljava/lang/String;I)Landroid/content/Context;

    move-result-object v0
    :try_end_b
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_b .. :try_end_b} :catch_4
    .catchall {:try_start_b .. :try_end_b} :catchall_4

    if-eqz v0, :cond_6

    :try_start_c
    sput-boolean v18, Lliu;->d:Z

    :cond_6
    move-object v10, v0

    goto :goto_6

    :catch_4
    :goto_5
    const/4 v10, 0x0

    :goto_6
    if-nez v10, :cond_7

    move-object/from16 v22, v8

    move/from16 v20, v12

    const/4 v10, 0x0

    goto :goto_8

    .line 31
    :cond_7
    sput-boolean v18, Lmfr;->c:Z
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_4

    if-nez v11, :cond_8

    .line 32
    :try_start_d
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v13

    .line 33
    invoke-virtual {v10}, Landroid/content/Context;->getClassLoader()Ljava/lang/ClassLoader;

    move-result-object v0
    :try_end_d
    .catch Ljava/lang/Exception; {:try_start_d .. :try_end_d} :catch_7
    .catchall {:try_start_d .. :try_end_d} :catchall_4

    move/from16 v20, v12

    const/4 v11, 0x3

    :try_start_e
    new-array v12, v11, [Lrig;

    const-class v11, Landroid/content/Context;
    :try_end_e
    .catch Ljava/lang/Exception; {:try_start_e .. :try_end_e} :catch_6
    .catchall {:try_start_e .. :try_end_e} :catchall_3

    move-object/from16 v22, v8

    :try_start_f
    new-instance v8, Lrig;

    invoke-direct {v8, v11, v9}, Lrig;-><init>(Ljava/lang/Class;Ljava/lang/Object;)V

    aput-object v8, v12, v20

    .line 34
    invoke-static/range {v15 .. v16}, Lrig;->m(J)Lrig;

    move-result-object v8

    aput-object v8, v12, v18

    .line 35
    invoke-static {v13, v14}, Lrig;->m(J)Lrig;

    move-result-object v8

    aput-object v8, v12, p12

    const-string v8, "com.google.android.gms.common.security.ProviderInstallerImpl"

    const-string v9, "reportRequestStats2"

    .line 36
    invoke-virtual {v0, v8}, Ljava/lang/ClassLoader;->loadClass(Ljava/lang/String;)Ljava/lang/Class;

    move-result-object v0

    .line 37
    invoke-static {v0, v9, v12}, Lpjh;->bx(Ljava/lang/Class;Ljava/lang/String;[Lrig;)Ljava/lang/Object;
    :try_end_f
    .catch Ljava/lang/Exception; {:try_start_f .. :try_end_f} :catch_5
    .catchall {:try_start_f .. :try_end_f} :catchall_6

    goto :goto_8

    :catch_5
    move-exception v0

    goto :goto_7

    :catchall_3
    move-exception v0

    move-object/from16 v22, v8

    goto :goto_c

    :catch_6
    move-exception v0

    move-object/from16 v22, v8

    goto :goto_7

    :catch_7
    move-exception v0

    move-object/from16 v22, v8

    move/from16 v20, v12

    .line 38
    :goto_7
    :try_start_10
    const-string v8, "ProviderInstaller"

    .line 39
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v0

    const-string v9, "Failed to report request stats: "

    invoke-virtual {v9, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    invoke-static {v8, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    goto :goto_8

    :cond_8
    move-object/from16 v22, v8

    move/from16 v20, v12

    :goto_8
    if-eqz v10, :cond_9

    .line 40
    const-string v0, "com.google.android.gms.common.security.ProviderInstallerImpl"

    .line 41
    invoke-static {v10, v0}, Lmfr;->a(Landroid/content/Context;Ljava/lang/String;)V

    .line 42
    monitor-exit v17
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_6

    .line 43
    :goto_9
    :try_start_11
    sget-object v0, Lufj;->ah:Lufj;

    .line 44
    invoke-interface {v2, v0}, Llug;->e(Lufj;)V
    :try_end_11
    .catch Llit; {:try_start_11 .. :try_end_11} :catch_b
    .catch Llis; {:try_start_11 .. :try_end_11} :catch_9
    .catchall {:try_start_11 .. :try_end_11} :catchall_8

    goto :goto_e

    .line 45
    :cond_9
    :try_start_12
    const-string v0, "ProviderInstaller"

    const-string v8, "Failed to get remote context"

    .line 46
    invoke-static {v0, v8}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    new-instance v0, Llis;

    .line 47
    invoke-direct {v0}, Llis;-><init>()V

    throw v0

    :catchall_4
    move-exception v0

    :goto_a
    move-object/from16 v22, v8

    move/from16 v20, v12

    goto :goto_c

    :catchall_5
    move-exception v0

    move-object/from16 v22, v8

    move/from16 v20, v12

    const/16 p12, 0x2

    :goto_b
    const/16 v18, 0x1

    .line 48
    :goto_c
    monitor-exit v17
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_6

    :try_start_13
    throw v0
    :try_end_13
    .catch Llit; {:try_start_13 .. :try_end_13} :catch_b
    .catch Llis; {:try_start_13 .. :try_end_13} :catch_9
    .catchall {:try_start_13 .. :try_end_13} :catchall_8

    :catchall_6
    move-exception v0

    goto :goto_c

    :catchall_7
    move-exception v0

    move-object/from16 v22, v8

    goto :goto_d

    :catch_8
    move-object/from16 v22, v8

    move/from16 v20, v12

    const/16 p12, 0x2

    const/16 v18, 0x1

    .line 49
    :catch_9
    :try_start_14
    sget-object v0, Lufj;->aj:Lufj;

    .line 50
    invoke-interface {v2, v0}, Llug;->e(Lufj;)V

    goto :goto_e

    :catch_a
    move-object/from16 v22, v8

    move/from16 v20, v12

    const/16 p12, 0x2

    const/16 v18, 0x1

    .line 51
    :catch_b
    sget-object v0, Lufj;->ai:Lufj;

    .line 52
    invoke-interface {v2, v0}, Llug;->e(Lufj;)V
    :try_end_14
    .catchall {:try_start_14 .. :try_end_14} :catchall_8

    goto :goto_e

    :catchall_8
    move-exception v0

    :goto_d
    move-object v1, v0

    move-object/from16 v29, v22

    goto/16 :goto_41

    :cond_a
    move-object/from16 v22, v8

    move/from16 v20, v12

    const/16 p12, 0x2

    const/16 v18, 0x1

    .line 53
    :goto_e
    :try_start_15
    iget-object v0, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->d:Llty;

    .line 54
    invoke-static {v2, v0, v4, v5, v6}, Lvki;->F(Llug;Llty;Ljava/lang/String;J)Lxxl;

    move-result-object v12

    new-instance v0, Lkpp;

    const/4 v8, 0x0

    .line 55
    invoke-direct {v0, v8, v8, v8}, Lkpp;-><init>([B[B[B)V
    :try_end_15
    .catchall {:try_start_15 .. :try_end_15} :catchall_3b

    :try_start_16
    iget-object v8, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->c:Llug;
    :try_end_16
    .catch Lcom/google/android/libraries/micore/learning/base/ErrorStatusException; {:try_start_16 .. :try_end_16} :catch_16
    .catch Ljava/lang/RuntimeException; {:try_start_16 .. :try_end_16} :catch_15
    .catchall {:try_start_16 .. :try_end_16} :catchall_36

    move/from16 v9, v18

    .line 56
    :try_start_17
    invoke-interface {v8, v9, v12}, Llug;->j(ILxxl;)Lmab;

    move-result-object v28
    :try_end_17
    .catch Lcom/google/android/libraries/micore/learning/base/ErrorStatusException; {:try_start_17 .. :try_end_17} :catch_14
    .catch Ljava/lang/RuntimeException; {:try_start_17 .. :try_end_17} :catch_15
    .catchall {:try_start_17 .. :try_end_17} :catchall_36

    :try_start_18
    iget-object v8, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->d:Llty;

    .line 57
    invoke-interface {v8}, Llty;->j()I

    move-result v8

    const-class v9, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;

    monitor-enter v9
    :try_end_18
    .catchall {:try_start_18 .. :try_end_18} :catchall_34

    :try_start_19
    sget-object v10, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->g:Lyce;

    if-nez v10, :cond_b

    .line 58
    sget-object v10, Lmbr;->a:Lkvl;

    new-instance v10, Lycq;

    invoke-direct {v10}, Lycq;-><init>()V

    const-string v11, "brella-http-%d"

    .line 59
    invoke-virtual {v10, v11}, Lycq;->c(Ljava/lang/String;)V

    .line 60
    invoke-static {v10}, Lycq;->a(Lycq;)Ljava/util/concurrent/ThreadFactory;

    move-result-object v10

    .line 61
    invoke-static {v8, v10}, Lkvl;->j(ILjava/util/concurrent/ThreadFactory;)Ljava/util/concurrent/ExecutorService;

    move-result-object v8

    .line 62
    invoke-static {v8}, Lxku;->Z(Ljava/util/concurrent/ExecutorService;)Lyce;

    move-result-object v10

    sput-object v10, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->g:Lyce;

    :cond_b
    move-object/from16 v32, v10

    .line 63
    monitor-exit v9
    :try_end_19
    .catchall {:try_start_19 .. :try_end_19} :catchall_31

    :try_start_1a
    iget-object v8, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->q:Lppj;

    iget-object v8, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->r:Lppj;

    iget-object v8, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->s:Lacjv;

    .line 64
    invoke-virtual/range {p8 .. p8}, Llxp;->b()I

    move-result v9

    const/4 v10, 0x1

    if-ne v9, v10, :cond_c

    const/4 v9, 0x1

    goto :goto_f

    :cond_c
    move/from16 v9, v20

    .line 65
    :goto_f
    invoke-virtual {v3, v9, v4, v7}, Llwo;->c(ZLjava/lang/String;Lufk;)Z

    move-result v9
    :try_end_1a
    .catchall {:try_start_1a .. :try_end_1a} :catchall_34

    if-nez v9, :cond_d

    :try_start_1b
    sget-object v0, Llwn;->a:Llwn;
    :try_end_1b
    .catchall {:try_start_1b .. :try_end_1b} :catchall_9

    move/from16 v11, p12

    move/from16 v39, v20

    move-object/from16 v29, v22

    const/4 v4, 0x1

    goto/16 :goto_31

    .line 66
    :cond_d
    :try_start_1c
    iget-object v9, v3, Llwo;->i:Lufb;

    new-instance v10, Lyaw;

    .line 67
    invoke-direct {v10}, Lyaw;-><init>()V

    .line 68
    invoke-interface {v9, v10}, Lufb;->b(Ljava/util/concurrent/ExecutorService;)V
    :try_end_1c
    .catchall {:try_start_1c .. :try_end_1c} :catchall_34

    :try_start_1d
    sget-object v10, Lufj;->w:Lufj;

    .line 69
    invoke-interface {v9, v10}, Lufb;->a(Lufj;)V
    :try_end_1d
    .catch Lufa; {:try_start_1d .. :try_end_1d} :catch_f
    .catch Ljava/lang/InterruptedException; {:try_start_1d .. :try_end_1d} :catch_f
    .catchall {:try_start_1d .. :try_end_1d} :catchall_2b

    :try_start_1e
    new-instance v10, Lyum;

    new-instance v9, Llwl;

    iget-object v11, v3, Llwo;->a:Landroid/content/Context;

    .line 70
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    move-result-object v13

    invoke-virtual {v13}, Ljava/lang/Thread;->getUncaughtExceptionHandler()Ljava/lang/Thread$UncaughtExceptionHandler;

    move-result-object v13

    invoke-static {v13}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 71
    invoke-direct {v9, v11, v13}, Llwl;-><init>(Landroid/content/Context;Ljava/lang/Thread$UncaughtExceptionHandler;)V

    .line 72
    invoke-direct {v10, v9}, Lyum;-><init>(Ljava/lang/Object;)V

    .line 73
    invoke-virtual {v11}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    move-result-object v9

    const-string v13, "com.google.android.gms"

    .line 74
    invoke-virtual {v9, v13}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v9
    :try_end_1e
    .catchall {:try_start_1e .. :try_end_1e} :catchall_2b

    if-eqz v9, :cond_e

    :try_start_1f
    iget-object v9, v3, Llwo;->h:Ljava/util/Map;

    .line 75
    invoke-interface {v9}, Ljava/util/Map;->isEmpty()Z

    move-result v13

    if-nez v13, :cond_e

    .line 76
    invoke-interface {v9}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    move-result-object v13

    invoke-interface {v13}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v13

    invoke-interface {v13}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v13

    check-cast v13, Ljava/util/Map$Entry;

    invoke-interface {v13}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v13

    const-string v14, "gms_net_engine"

    .line 77
    invoke-static {v13, v14}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v13

    if-eqz v13, :cond_e

    .line 78
    iget-object v13, v3, Llwo;->r:Lugf;

    .line 79
    invoke-virtual {v13}, Lugf;->a()Lugg;

    move-result-object v33

    .line 80
    invoke-interface {v9}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    move-result-object v9

    invoke-interface {v9}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v9

    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v9

    move-object/from16 v31, v9

    check-cast v31, Ljava/util/Map$Entry;

    iget-object v9, v3, Llwo;->b:Llug;

    sget-object v13, Lufj;->fk:Lufj;

    check-cast v9, Llul;

    const/4 v14, 0x0

    .line 81
    invoke-virtual {v9, v13, v14}, Llul;->g(Lufj;Ljava/lang/String;)V

    new-instance v29, Llwh;

    const/16 v34, 0x0

    move-object/from16 v30, v10

    .line 82
    invoke-direct/range {v29 .. v34}, Llwh;-><init>(Lyum;Ljava/util/Map$Entry;Ljava/util/concurrent/ExecutorService;Lugg;I)V
    :try_end_1f
    .catchall {:try_start_1f .. :try_end_1f} :catchall_9

    goto/16 :goto_12

    :catchall_9
    move-exception v0

    goto/16 :goto_10

    :cond_e
    move-object/from16 v30, v10

    .line 83
    :try_start_20
    iget-object v9, v3, Llwo;->g:Ljava/util/Map;

    iget-object v10, v3, Llwo;->c:Llty;

    iget-object v13, v3, Llwo;->b:Llug;

    iget-object v14, v3, Llwo;->r:Lugf;

    .line 84
    invoke-interface {v10}, Llty;->bk()V

    new-instance v15, Ljava/util/HashMap;

    .line 85
    invoke-direct {v15, v9}, Ljava/util/HashMap;-><init>(Ljava/util/Map;)V

    const-string v9, "gms"

    .line 86
    invoke-interface {v15, v9}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Llze;
    :try_end_20
    .catchall {:try_start_20 .. :try_end_20} :catchall_2b

    if-eqz v9, :cond_f

    :try_start_21
    sget-object v15, Lufj;->fc:Lufj;

    move-object v5, v13

    check-cast v5, Llul;

    const/4 v6, 0x0

    .line 87
    invoke-virtual {v5, v15, v6}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 88
    invoke-static {v9, v10, v13, v14, v12}, Lppj;->x(Llze;Llty;Llug;Lugf;Lxxl;)Lyqq;

    move-result-object v5
    :try_end_21
    .catchall {:try_start_21 .. :try_end_21} :catchall_a

    goto/16 :goto_11

    .line 89
    :cond_f
    :try_start_22
    const-string v5, "cronet"

    .line 90
    invoke-interface {v15, v5}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Llze;

    .line 91
    invoke-interface {v15}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    move-result-object v6

    invoke-interface {v6}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v6

    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    move-result v9
    :try_end_22
    .catchall {:try_start_22 .. :try_end_22} :catchall_2b

    if-eqz v9, :cond_10

    :try_start_23
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Ljava/util/Map$Entry;

    sget-object v6, Lufj;->fd:Lufj;

    move-object v9, v13

    check-cast v9, Llul;

    const/4 v15, 0x0

    .line 92
    invoke-virtual {v9, v6, v15}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 93
    invoke-interface {v5}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Llze;

    .line 94
    invoke-static {v5, v10, v13, v14, v12}, Lppj;->x(Llze;Llty;Llug;Lugf;Lxxl;)Lyqq;

    move-result-object v5
    :try_end_23
    .catchall {:try_start_23 .. :try_end_23} :catchall_a

    goto :goto_11

    .line 95
    :cond_10
    :try_start_24
    invoke-interface {v10}, Llty;->ay()Z

    move-result v6
    :try_end_24
    .catchall {:try_start_24 .. :try_end_24} :catchall_2b

    if-eqz v6, :cond_11

    if-eqz v5, :cond_11

    :try_start_25
    sget-object v6, Lufj;->fb:Lufj;

    move-object v9, v13

    check-cast v9, Llul;

    const/4 v15, 0x0

    .line 96
    invoke-virtual {v9, v6, v15}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 97
    invoke-static {v5, v10, v13, v14, v12}, Lppj;->x(Llze;Llty;Llug;Lugf;Lxxl;)Lyqq;

    move-result-object v5
    :try_end_25
    .catchall {:try_start_25 .. :try_end_25} :catchall_a

    goto :goto_11

    :catchall_a
    move-exception v0

    move-wide/from16 v5, p5

    :goto_10
    move/from16 v11, p12

    move-object v7, v0

    move-object v3, v1

    move-object v1, v2

    move/from16 v39, v20

    move-object/from16 v29, v22

    const/4 v4, 0x1

    move-object/from16 v2, p15

    goto/16 :goto_37

    :cond_11
    :try_start_26
    sget-object v5, Lufj;->fa:Lufj;

    check-cast v13, Llul;

    const/4 v15, 0x0

    .line 98
    invoke-virtual {v13, v5, v15}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 99
    invoke-interface {v10}, Llty;->Y()Ljava/lang/String;

    move-result-object v5

    new-instance v6, Llwr;

    invoke-direct {v6, v5}, Llwr;-><init>(Ljava/lang/String;)V

    move-object v5, v6

    .line 100
    :goto_11
    invoke-virtual {v14}, Lugf;->a()Lugg;

    move-result-object v33

    new-instance v29, Llwh;

    const/16 v34, 0x1

    move-object/from16 v31, v32

    move-object/from16 v32, v5

    .line 101
    invoke-direct/range {v29 .. v34}, Llwh;-><init>(Lyum;Ljava/util/concurrent/ExecutorService;Lyqq;Lugg;I)V
    :try_end_26
    .catchall {:try_start_26 .. :try_end_26} :catchall_2b

    :goto_12
    move-object/from16 v17, v29

    :try_start_27
    iget v5, v7, Lufk;->b:I
    :try_end_27
    .catchall {:try_start_27 .. :try_end_27} :catchall_2a

    and-int/lit8 v5, v5, 0x2

    if-eqz v5, :cond_13

    :try_start_28
    iget-object v5, v7, Lufk;->g:Laavw;
    :try_end_28
    .catchall {:try_start_28 .. :try_end_28} :catchall_b

    if-nez v5, :cond_12

    .line 102
    :try_start_29
    sget-object v5, Laavw;->a:Laavw;
    :try_end_29
    .catchall {:try_start_29 .. :try_end_29} :catchall_2a

    :cond_12
    :try_start_2a
    iget-boolean v5, v5, Laavw;->b:Z

    if-eqz v5, :cond_13

    .line 103
    new-instance v5, Llwk;

    invoke-direct {v5, v3}, Llwk;-><init>(Llwo;)V

    iput-object v5, v3, Llwo;->s:Landroid/content/BroadcastReceiver;

    iget-object v5, v3, Llwo;->s:Landroid/content/BroadcastReceiver;

    new-instance v6, Landroid/content/IntentFilter;

    const-string v9, "android.intent.action.SCREEN_ON"

    .line 104
    invoke-direct {v6, v9}, Landroid/content/IntentFilter;-><init>(Ljava/lang/String;)V
    :try_end_2a
    .catchall {:try_start_2a .. :try_end_2a} :catchall_b

    move/from16 v9, p12

    const/4 v15, 0x0

    .line 105
    :try_start_2b
    invoke-static {v11, v5, v6, v15, v9}, Lbkj;->f(Landroid/content/Context;Landroid/content/BroadcastReceiver;Landroid/content/IntentFilter;Ljava/lang/String;I)Landroid/content/Intent;

    goto :goto_13

    :catchall_b
    move-exception v0

    move/from16 v9, p12

    goto/16 :goto_2e

    :cond_13
    move/from16 v9, p12

    const/4 v15, 0x0

    .line 106
    :goto_13
    invoke-virtual/range {p8 .. p8}, Llxp;->b()I

    move-result v5
    :try_end_2b
    .catchall {:try_start_2b .. :try_end_2b} :catchall_29

    const/4 v10, 0x1

    if-ne v5, v10, :cond_21

    .line 107
    :try_start_2c
    invoke-virtual/range {p14 .. p14}, Lj$/util/Optional;->isPresent()Z

    move-result v5
    :try_end_2c
    .catchall {:try_start_2c .. :try_end_2c} :catchall_1c

    if-nez v5, :cond_14

    :try_start_2d
    iget-object v5, v3, Llwo;->c:Llty;

    .line 108
    invoke-interface {v5, v4}, Llty;->aR(Ljava/lang/String;)Z

    move-result v5

    if-nez v5, :cond_14

    .line 109
    new-instance v33, Llwm;

    iget-object v5, v3, Llwo;->f:Luey;

    move-object/from16 v36, p1

    move-object/from16 v37, p8

    move-object/from16 v38, p11

    move-object/from16 v34, v5

    move-object/from16 v35, v8

    .line 110
    invoke-direct/range {v33 .. v38}, Llwm;-><init>(Luey;Lacjv;Ljava/lang/String;Llxp;[B)V
    :try_end_2d
    .catchall {:try_start_2d .. :try_end_2d} :catchall_c

    move-object/from16 v26, v33

    goto :goto_14

    :catchall_c
    move-exception v0

    move-object v7, v3

    move v11, v9

    move v4, v10

    move/from16 v39, v20

    move-object/from16 v29, v22

    goto/16 :goto_30

    .line 111
    :cond_14
    :try_start_2e
    new-instance v5, Llwi;

    .line 112
    invoke-direct {v5, v3}, Llwi;-><init>(Llwo;)V

    move-object/from16 v26, v5

    :goto_14
    iget-object v5, v3, Llwo;->f:Luey;

    iget-object v7, v3, Llwo;->q:Lugl;

    iget-object v8, v3, Llwo;->d:Ljava/lang/String;

    iget-object v11, v3, Llwo;->b:Llug;

    move-object v14, v12

    iget-object v12, v3, Llwo;->e:Lugo;

    iget-object v13, v3, Llwo;->l:Lugm;

    iget-object v15, v3, Llwo;->c:Llty;

    iget-object v9, v3, Llwo;->m:Lluk;

    iget-object v10, v9, Lluk;->c:Ljava/lang/Object;
    :try_end_2e
    .catchall {:try_start_2e .. :try_end_2e} :catchall_1c

    if-nez v10, :cond_15

    const-string v6, "gms_264680000_265000"

    goto/16 :goto_1a

    .line 113
    :cond_15
    :try_start_2f
    iget-object v10, v9, Lluk;->b:Ljava/lang/Object;

    sget-object v6, Lufd;->aH:Lufd;

    .line 114
    invoke-interface {v10, v6}, Llug;->d(Lufd;)V

    const-string v6, "gboard_brella"

    iget-object v9, v9, Lluk;->a:Ljava/lang/Object;

    .line 115
    sget v10, Llpx;->a:I
    :try_end_2f
    .catchall {:try_start_2f .. :try_end_2f} :catchall_1c

    const/4 v4, -0x1

    if-eq v10, v4, :cond_16

    :try_start_30
    sget v4, Llpx;->a:I
    :try_end_30
    .catchall {:try_start_30 .. :try_end_30} :catchall_d

    goto :goto_18

    :catchall_d
    move-exception v0

    move-object v7, v3

    move/from16 v39, v20

    goto :goto_16

    .line 116
    :cond_16
    :try_start_31
    move-object v4, v9

    check-cast v4, Landroid/content/Context;

    .line 117
    invoke-virtual {v4}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    move-result-object v4
    :try_end_31
    .catchall {:try_start_31 .. :try_end_31} :catchall_1c

    :try_start_32
    check-cast v9, Landroid/content/Context;

    .line 118
    invoke-static {v9}, Llqh;->b(Landroid/content/Context;)Llut;

    move-result-object v9
    :try_end_32
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_32 .. :try_end_32} :catch_c
    .catchall {:try_start_32 .. :try_end_32} :catchall_f

    move/from16 v10, v20

    :try_start_33
    invoke-virtual {v9, v4, v10}, Llut;->g(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;

    move-result-object v9

    .line 119
    iget v9, v9, Landroid/content/pm/PackageInfo;->versionCode:I

    sput v9, Llpx;->a:I
    :try_end_33
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_33 .. :try_end_33} :catch_c
    .catchall {:try_start_33 .. :try_end_33} :catchall_e

    goto :goto_17

    :catchall_e
    move-exception v0

    goto :goto_15

    :catchall_f
    move-exception v0

    move/from16 v10, v20

    :goto_15
    move-object v7, v3

    move/from16 v39, v10

    :goto_16
    move-object/from16 v29, v22

    const/4 v4, 0x1

    const/4 v11, 0x2

    goto/16 :goto_30

    .line 120
    :catch_c
    :try_start_34
    const-string v9, "AndroidUtilsLight"

    const-string v10, "Could not find package info for package: "

    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v10, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v4

    .line 121
    invoke-static {v9, v4}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 122
    :goto_17
    sget v4, Llpx;->a:I
    :try_end_34
    .catchall {:try_start_34 .. :try_end_34} :catchall_1c

    :goto_18
    const/4 v9, -0x1

    if-ne v4, v9, :cond_17

    .line 123
    :try_start_35
    const-string v4, "unknown"
    :try_end_35
    .catchall {:try_start_35 .. :try_end_35} :catchall_10

    goto :goto_19

    :catchall_10
    move-exception v0

    move-object v7, v3

    move-object/from16 v29, v22

    goto/16 :goto_2d

    .line 124
    :cond_17
    :try_start_36
    invoke-static {v4}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    move-result-object v4

    .line 125
    :goto_19
    new-instance v9, Ljava/lang/StringBuilder;

    .line 126
    invoke-direct {v9}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v9, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const/16 v6, 0x5f

    invoke-virtual {v9, v6}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    invoke-virtual {v9, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v4, "_265000"

    invoke-virtual {v9, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v9}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v6

    :goto_1a
    move-object/from16 v16, v6

    .line 127
    iget-object v4, v3, Llwo;->n:Luew;

    iget-object v6, v3, Llwo;->b:Llug;

    move-object/from16 v9, p14

    .line 128
    invoke-virtual {v3, v0, v6, v9}, Llwo;->d(Lkpp;Llug;Lj$/util/Optional;)Lmaz;

    move-result-object v0

    iget-object v6, v3, Llwo;->j:Ljava/io/File;

    iget-object v9, v3, Llwo;->k:Ljava/io/File;

    iget-object v10, v3, Llwo;->o:Lltu;

    move-object/from16 v19, v6

    move-object v6, v5

    new-instance v5, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerWrapper;
    :try_end_36
    .catchall {:try_start_36 .. :try_end_36} :catchall_1c

    move-wide/from16 v24, p5

    move-object/from16 v27, p13

    move-object/from16 v18, v0

    move-object/from16 v20, v9

    move-object/from16 v23, v10

    move-object/from16 v21, v17

    move-object/from16 v29, v22

    move-object/from16 v10, v30

    move-object/from16 v9, p10

    move-object/from16 v22, p11

    move-object/from16 v17, v4

    const/4 v4, 0x1

    :try_start_37
    invoke-direct/range {v5 .. v27}, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerWrapper;-><init>(Luey;Lugl;Ljava/lang/String;Lufk;Lyum;Llug;Lugo;Lugm;Lxxl;Llty;Ljava/lang/String;Luew;Lufp;Ljava/io/File;Ljava/io/File;Luge;[BLltu;JLugh;[B)V
    :try_end_37
    .catchall {:try_start_37 .. :try_end_37} :catchall_1b

    .line 129
    :try_start_38
    invoke-virtual/range {p8 .. p8}, Llxp;->a()Lufg;

    move-result-object v0

    iget-object v0, v0, Lufg;->c:Ljava/lang/String;

    .line 130
    invoke-virtual/range {p8 .. p8}, Llxp;->a()Lufg;

    move-result-object v6

    iget v6, v6, Lufg;->d:I

    invoke-static {v6}, Luff;->b(I)Luff;

    move-result-object v6

    if-nez v6, :cond_18

    sget-object v6, Luff;->e:Luff;

    .line 131
    :cond_18
    invoke-virtual {v6}, Luff;->ordinal()I

    move-result v6

    if-eqz v6, :cond_1c

    if-eq v6, v4, :cond_1b

    const/4 v9, 0x2

    if-eq v6, v9, :cond_1a

    const/4 v7, 0x3

    if-eq v6, v7, :cond_19

    sget-object v6, Lmaf;->e:Lmaf;

    goto :goto_1b

    .line 132
    :cond_19
    sget-object v6, Lmaf;->d:Lmaf;

    goto :goto_1b

    :cond_1a
    const/4 v7, 0x3

    sget-object v6, Lmaf;->c:Lmaf;

    goto :goto_1b

    :cond_1b
    const/4 v7, 0x3

    sget-object v6, Lmaf;->b:Lmaf;

    goto :goto_1b

    :cond_1c
    const/4 v7, 0x3

    sget-object v6, Lmaf;->a:Lmaf;

    .line 133
    :goto_1b
    iget-object v4, v5, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerWrapper;->c:Llty;

    .line 134
    invoke-interface {v4}, Llty;->bm()V

    const-string v26, ""

    new-instance v3, Lugi;

    iget-object v8, v5, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerWrapper;->a:Luey;

    iget-object v10, v5, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerWrapper;->h:Lugl;

    move/from16 v20, v7

    iget-object v7, v5, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerWrapper;->i:Ljava/lang/String;

    iget-object v9, v5, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerWrapper;->j:Lufk;

    move-object v12, v10

    iget-object v10, v5, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerWrapper;->k:Llug;

    iget-object v11, v5, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerWrapper;->l:Lugo;

    move-object v14, v12

    iget-object v12, v5, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerWrapper;->m:Lugm;

    iget-object v13, v5, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerWrapper;->n:Lxxl;

    move-object/from16 v16, v14

    iget-object v14, v5, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerWrapper;->o:Lufp;

    iget-object v15, v5, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerWrapper;->e:Ljava/io/File;

    move-object/from16 p8, v3

    iget-object v3, v5, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerWrapper;->f:Ljava/io/File;

    move-object/from16 v19, v3

    iget-object v3, v5, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerWrapper;->v:Lyum;

    move-object/from16 v21, v3

    iget-object v3, v5, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerWrapper;->p:Luge;

    move-object/from16 v22, v3

    iget-object v3, v5, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerWrapper;->q:[B

    move-object/from16 v24, v3

    move-object/from16 v23, v4

    iget-wide v3, v5, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerWrapper;->s:J

    move-wide/from16 v30, v3

    iget-object v3, v5, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerWrapper;->t:Lugh;

    iget-object v4, v5, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerWrapper;->u:[B

    move-object/from16 v25, v3

    new-instance v3, Lufx;

    .line 135
    invoke-direct {v3, v5, v6, v0}, Lufx;-><init>(Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerWrapper;Lmaf;Ljava/lang/String;)V

    const/16 v18, 0x1

    move-object v1, v5

    move-object v5, v8

    move-object/from16 v6, v16

    move-object/from16 v16, v19

    move/from16 v2, v20

    move-object/from16 v17, v21

    move-object/from16 v19, v22

    move-object/from16 v20, v24

    move-wide/from16 v21, v30

    move-object/from16 v8, p4

    move-object/from16 v24, v4

    move-object/from16 v4, v23

    move-object/from16 v23, v25

    move-object/from16 v25, v3

    move-object/from16 v3, p8

    invoke-direct/range {v3 .. v25}, Lugi;-><init>(Llty;Luey;Lugl;Ljava/lang/String;Ljava/lang/String;Lufk;Llug;Lugo;Lugm;Lxxl;Lufp;Ljava/io/File;Ljava/io/File;Lyum;ZLuge;[BJLugh;[BLugd;)V
    :try_end_38
    .catchall {:try_start_38 .. :try_end_38} :catchall_1a

    move-object v5, v3

    move-object v3, v4

    move-object v4, v8

    :try_start_39
    sget-object v6, Lufj;->at:Lufj;

    .line 136
    invoke-interface {v10, v6, v7}, Llug;->g(Lufj;Ljava/lang/String;)V

    const-string v13, ""
    :try_end_39
    .catchall {:try_start_39 .. :try_end_39} :catchall_18

    move-object v6, v5

    :try_start_3a
    new-instance v5, Ljava/lang/Object;

    invoke-direct {v5}, Ljava/lang/Object;-><init>()V
    :try_end_3a
    .catchall {:try_start_3a .. :try_end_3a} :catchall_17

    move-object v7, v6

    :try_start_3b
    iget-object v6, v1, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerWrapper;->b:Lcom/google/android/libraries/micore/learning/training/nativeshared/NativeLogManager;
    :try_end_3b
    .catchall {:try_start_3b .. :try_end_3b} :catchall_16

    move-object v8, v7

    .line 137
    :try_start_3c
    invoke-interface {v3}, Llty;->X()Ljava/lang/String;

    move-result-object v7
    :try_end_3c
    .catchall {:try_start_3c .. :try_end_3c} :catchall_15

    move-object v9, v8

    :try_start_3d
    const-string v8, "AIzaSyBsykzj3pi4sQVspMqIUqMiMNtQtMlu3Ec"
    :try_end_3d
    .catchall {:try_start_3d .. :try_end_3d} :catchall_14

    move-object v10, v9

    .line 138
    :try_start_3e
    invoke-interface {v3}, Llty;->W()Ljava/lang/String;

    move-result-object v9

    iget-object v12, v1, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerWrapper;->d:Ljava/lang/String;

    .line 139
    invoke-static {v3, v4}, Lswv;->c(Llty;Ljava/lang/String;)Lzrf;

    move-result-object v3

    invoke-virtual {v3}, Laavp;->j()[B

    move-result-object v14
    :try_end_3e
    .catchall {:try_start_3e .. :try_end_3e} :catchall_13

    move-object/from16 v15, p1

    move-object v3, v10

    move-object/from16 v11, v26

    move-object v10, v0

    .line 140
    :try_start_3f
    invoke-static/range {v3 .. v15}, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerWrapper;->runNative(Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerDeps;Ljava/lang/String;Ljava/lang/Object;Lcom/google/android/libraries/micore/learning/training/nativeshared/NativeLogManager;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;[BLjava/lang/String;)[B

    move-result-object v0
    :try_end_3f
    .catchall {:try_start_3f .. :try_end_3f} :catchall_12

    .line 141
    :try_start_40
    invoke-virtual {v3}, Lugi;->close()V
    :try_end_40
    .catchall {:try_start_40 .. :try_end_40} :catchall_1a

    .line 142
    :try_start_41
    invoke-static {}, Laawt;->a()Laawt;

    move-result-object v3

    .line 143
    sget-object v4, Lzqz;->a:Lzqz;

    .line 144
    invoke-static {v4, v0, v3}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    move-result-object v0

    check-cast v0, Lzqz;
    :try_end_41
    .catch Laaya; {:try_start_41 .. :try_end_41} :catch_d
    .catchall {:try_start_41 .. :try_end_41} :catchall_1a

    :try_start_42
    iget-object v1, v0, Lzqz;->b:Lzrh;

    if-nez v1, :cond_1d

    .line 145
    sget-object v1, Lzrh;->a:Lzrh;

    .line 146
    :cond_1d
    sget-object v3, Lzrn;->a:Lzrn;

    .line 147
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    move-result-object v3

    iget-object v4, v1, Lzrh;->b:Ljava/lang/String;

    .line 148
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 149
    check-cast v5, Lzrn;

    .line 150
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v4, v5, Lzrn;->b:Ljava/lang/String;

    iget-object v4, v1, Lzrh;->c:Laawq;

    if-nez v4, :cond_1e

    .line 151
    sget-object v4, Laawq;->a:Laawq;

    .line 152
    :cond_1e
    invoke-static {v4}, Labai;->a(Laawq;)J

    move-result-wide v4

    .line 153
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v6, v3, Laawz;->b:Laaxe;

    .line 154
    check-cast v6, Lzrn;

    iput-wide v4, v6, Lzrn;->c:J

    iget-object v1, v1, Lzrh;->c:Laawq;

    if-nez v1, :cond_1f

    sget-object v1, Laawq;->a:Laawq;

    .line 155
    :cond_1f
    invoke-static {v1}, Labai;->a(Laawq;)J

    move-result-wide v4

    .line 156
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v1, v3, Laawz;->b:Laaxe;

    .line 157
    check-cast v1, Lzrn;

    iput-wide v4, v1, Lzrn;->d:J

    .line 158
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    move-result-object v1

    check-cast v1, Lzrn;

    iget v0, v0, Lzqz;->c:I

    invoke-static {v0}, La;->aw(I)I

    move-result v0

    if-eqz v0, :cond_20

    if-ne v0, v2, :cond_20

    const/4 v12, 0x0

    goto :goto_1c

    :cond_20
    const/4 v12, 0x1

    :goto_1c
    new-instance v0, Llwn;

    invoke-direct {v0, v1, v12}, Llwn;-><init>(Lzrn;I)V
    :try_end_42
    .catchall {:try_start_42 .. :try_end_42} :catchall_1a

    .line 159
    :try_start_43
    invoke-virtual/range {p7 .. p7}, Llwo;->b()V
    :try_end_43
    .catchall {:try_start_43 .. :try_end_43} :catchall_11

    const/4 v4, 0x1

    const/4 v11, 0x2

    const/16 v39, 0x0

    goto/16 :goto_31

    :catchall_11
    move-exception v0

    move-object/from16 v3, p0

    move-object/from16 v1, p3

    move-wide/from16 v5, p5

    move-object/from16 v2, p15

    move-object v7, v0

    const/4 v4, 0x1

    const/4 v11, 0x2

    const/16 v39, 0x0

    goto/16 :goto_37

    :catch_d
    move-exception v0

    .line 160
    :try_start_44
    iget-object v1, v1, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerWrapper;->a:Luey;

    const-string v3, "Cannot parse native result"

    .line 161
    invoke-virtual {v1, v0, v3}, Luey;->f(Ljava/lang/Throwable;Ljava/lang/String;)V

    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 162
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/Throwable;)V

    throw v1
    :try_end_44
    .catchall {:try_start_44 .. :try_end_44} :catchall_1a

    :catchall_12
    move-exception v0

    goto :goto_1d

    :catchall_13
    move-exception v0

    move-object v3, v10

    goto :goto_1d

    :catchall_14
    move-exception v0

    move-object v3, v9

    goto :goto_1d

    :catchall_15
    move-exception v0

    move-object v3, v8

    goto :goto_1d

    :catchall_16
    move-exception v0

    move-object v3, v7

    goto :goto_1d

    :catchall_17
    move-exception v0

    move-object v3, v6

    goto :goto_1d

    :catchall_18
    move-exception v0

    move-object v3, v5

    :goto_1d
    move-object v1, v0

    .line 163
    :try_start_45
    invoke-virtual {v3}, Lugi;->close()V
    :try_end_45
    .catchall {:try_start_45 .. :try_end_45} :catchall_19

    goto :goto_1e

    :catchall_19
    move-exception v0

    :try_start_46
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    :goto_1e
    throw v1
    :try_end_46
    .catchall {:try_start_46 .. :try_end_46} :catchall_1a

    :catchall_1a
    move-exception v0

    .line 164
    :try_start_47
    throw v0
    :try_end_47
    .catchall {:try_start_47 .. :try_end_47} :catchall_1b

    :catchall_1b
    move-exception v0

    goto :goto_1f

    :catchall_1c
    move-exception v0

    move-object/from16 v29, v22

    :goto_1f
    move-object/from16 v7, p7

    goto/16 :goto_2d

    :cond_21
    move-object v1, v3

    move-object/from16 v35, v8

    move-object v14, v12

    move-object/from16 v29, v22

    const/4 v9, -0x1

    .line 165
    :try_start_48
    iget-object v4, v1, Llwo;->f:Luey;

    iget-object v5, v1, Llwo;->q:Lugl;

    iget-object v6, v1, Llwo;->d:Ljava/lang/String;

    move/from16 v16, v9

    iget-object v9, v1, Llwo;->b:Llug;

    iget-object v10, v1, Llwo;->e:Lugo;

    move-object v3, v11

    iget-object v11, v1, Llwo;->l:Lugm;

    iget-object v13, v1, Llwo;->c:Llty;

    .line 166
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    move-result-object v7

    .line 167
    invoke-virtual {v1, v0, v9, v7}, Llwo;->d(Lkpp;Llug;Lj$/util/Optional;)Lmaz;

    move-result-object v7

    move-object/from16 v19, v15

    iget-object v15, v1, Llwo;->j:Ljava/io/File;

    iget-object v8, v1, Llwo;->k:Ljava/io/File;

    move-object v12, v3

    new-instance v3, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeLCRunnerWrapper;

    move-object/from16 v18, p11

    move-object v2, v12

    move-object v12, v14

    move/from16 v26, v16

    move-object/from16 v21, v19

    move-object/from16 v40, v35

    move-wide/from16 v19, p5

    move-object v14, v7

    move-object/from16 v16, v8

    move-object/from16 v8, v30

    move-object/from16 v7, p10

    invoke-direct/range {v3 .. v20}, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeLCRunnerWrapper;-><init>(Luey;Lugl;Ljava/lang/String;Lufk;Lyum;Llug;Lugo;Lugm;Lxxl;Llty;Lufp;Ljava/io/File;Ljava/io/File;Luge;[BJ)V
    :try_end_48
    .catchall {:try_start_48 .. :try_end_48} :catchall_28

    .line 168
    :try_start_49
    invoke-virtual/range {p8 .. p8}, Llxp;->c()Lufi;

    move-result-object v4

    iget-object v4, v4, Lufi;->c:Ljava/lang/String;

    .line 169
    invoke-static {v2, v4}, Lmbg;->a(Landroid/content/Context;Ljava/lang/String;)Ljava/io/File;

    move-result-object v4

    .line 170
    invoke-virtual {v4}, Ljava/io/File;->exists()Z

    move-result v5

    if-nez v5, :cond_22

    sget-object v0, Lufj;->T:Lufj;

    .line 171
    invoke-interface {v9, v0, v6}, Llug;->g(Lufj;Ljava/lang/String;)V

    sget-object v0, Llwn;->a:Llwn;

    goto :goto_21

    .line 172
    :cond_22
    new-instance v5, Ljava/util/HashMap;

    .line 173
    invoke-direct {v5}, Ljava/util/HashMap;-><init>()V

    .line 174
    invoke-virtual/range {p8 .. p8}, Llxp;->c()Lufi;

    move-result-object v7

    iget-object v7, v7, Lufi;->h:Laaxu;

    invoke-interface {v7}, Ljava/util/List;->isEmpty()Z

    move-result v7

    if-eqz v7, :cond_23

    .line 175
    invoke-virtual/range {p8 .. p8}, Llxp;->c()Lufi;

    move-result-object v7

    iget-object v7, v7, Lufi;->g:Ljava/lang/String;

    .line 176
    invoke-static {v2, v7}, Lmbg;->a(Landroid/content/Context;Ljava/lang/String;)Ljava/io/File;

    move-result-object v14

    .line 177
    invoke-virtual {v14}, Ljava/io/File;->exists()Z

    move-result v7

    if-nez v7, :cond_26

    sget-object v0, Lufj;->U:Lufj;

    .line 178
    invoke-interface {v9, v0, v6}, Llug;->g(Lufj;Ljava/lang/String;)V

    sget-object v0, Llwn;->a:Llwn;

    goto :goto_21

    .line 179
    :cond_23
    invoke-virtual/range {p8 .. p8}, Llxp;->c()Lufi;

    move-result-object v7

    iget-object v7, v7, Lufi;->h:Laaxu;

    invoke-interface {v7}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v7

    :goto_20
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    move-result v8

    if-eqz v8, :cond_25

    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Lufh;

    iget-object v10, v8, Lufh;->c:Ljava/lang/String;

    .line 180
    invoke-static {v2, v10}, Lmbg;->a(Landroid/content/Context;Ljava/lang/String;)Ljava/io/File;

    move-result-object v10

    .line 181
    invoke-virtual {v10}, Ljava/io/File;->exists()Z

    move-result v11

    if-nez v11, :cond_24

    sget-object v0, Lufj;->U:Lufj;

    .line 182
    invoke-interface {v9, v0, v6}, Llug;->g(Lufj;Ljava/lang/String;)V

    sget-object v0, Llwn;->a:Llwn;

    :goto_21
    move-object v7, v1

    const/4 v4, 0x1

    const/4 v11, 0x2

    const/16 v39, 0x0

    goto/16 :goto_27

    :cond_24
    iget-object v8, v8, Lufh;->b:Ljava/lang/String;

    .line 183
    invoke-virtual {v10}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    move-result-object v10

    invoke-interface {v5, v8, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    goto :goto_20

    :cond_25
    move-object/from16 v14, v21

    .line 184
    :cond_26
    invoke-virtual/range {p8 .. p8}, Llxp;->c()Lufi;

    move-result-object v7

    iget-object v7, v7, Lufi;->e:Ljava/lang/String;

    .line 185
    invoke-static {v2, v7}, Lmbg;->a(Landroid/content/Context;Ljava/lang/String;)Ljava/io/File;

    move-result-object v2

    new-instance v7, Ljava/io/File;

    .line 186
    invoke-virtual {v2}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    move-result-object v8

    const-string v10, "__brella__"

    filled-new-array {v8, v10}, [Ljava/lang/String;

    move-result-object v8

    invoke-static {v8}, Lxzf;->a([Ljava/lang/String;)Ljava/lang/String;

    move-result-object v8

    invoke-direct {v7, v8}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 187
    invoke-virtual {v2}, Ljava/io/File;->exists()Z

    move-result v8
    :try_end_49
    .catchall {:try_start_49 .. :try_end_49} :catchall_26

    if-eqz v8, :cond_27

    :try_start_4a
    invoke-virtual {v7}, Ljava/io/File;->exists()Z

    move-result v8

    if-nez v8, :cond_27

    sget-object v0, Lufj;->dr:Lufj;

    .line 188
    invoke-interface {v9, v0, v6}, Llug;->g(Lufj;Ljava/lang/String;)V

    const-string v0, "Output directory already exists."
    :try_end_4a
    .catchall {:try_start_4a .. :try_end_4a} :catchall_1d

    const/4 v8, 0x0

    :try_start_4b
    new-array v2, v8, [Ljava/lang/Object;

    const/4 v7, 0x3

    .line 189
    invoke-static {v7, v0, v2}, Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;->b(ILjava/lang/String;[Ljava/lang/Object;)Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;

    move-result-object v0

    throw v0

    :catchall_1d
    move-exception v0

    const/4 v8, 0x0

    goto/16 :goto_2a

    :cond_27
    const/4 v8, 0x0

    .line 190
    invoke-virtual {v2}, Ljava/io/File;->exists()Z

    move-result v10

    if-eqz v10, :cond_28

    invoke-virtual {v7}, Ljava/io/File;->exists()Z

    move-result v10

    if-eqz v10, :cond_28

    .line 191
    invoke-static {v2}, Lmbg;->f(Ljava/io/File;)V
    :try_end_4b
    .catchall {:try_start_4b .. :try_end_4b} :catchall_25

    goto :goto_22

    .line 192
    :cond_28
    :try_start_4c
    invoke-virtual {v2}, Ljava/io/File;->mkdirs()Z

    .line 193
    invoke-virtual {v7}, Ljava/io/File;->createNewFile()Z
    :try_end_4c
    .catch Ljava/io/IOException; {:try_start_4c .. :try_end_4c} :catch_e
    .catchall {:try_start_4c .. :try_end_4c} :catchall_25

    .line 194
    :goto_22
    :try_start_4d
    invoke-virtual {v4}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    move-result-object v27

    if-nez v14, :cond_29

    const-string v4, ""

    goto :goto_23

    .line 195
    :cond_29
    invoke-virtual {v14}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    move-result-object v4

    :goto_23
    move-object/from16 v30, v4

    .line 196
    invoke-virtual {v2}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    move-result-object v31

    new-instance v4, Lugi;

    move-object v6, v4

    iget-object v4, v3, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeLCRunnerWrapper;->c:Llty;

    move-object v7, v5

    iget-object v5, v3, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeLCRunnerWrapper;->a:Luey;

    move-object v9, v6

    iget-object v6, v3, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeLCRunnerWrapper;->d:Lugl;

    move-object v10, v7

    iget-object v7, v3, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeLCRunnerWrapper;->e:Ljava/lang/String;

    move-object v11, v9

    iget-object v9, v3, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeLCRunnerWrapper;->f:Lufk;

    move-object v12, v10

    iget-object v10, v3, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeLCRunnerWrapper;->g:Llug;

    move-object v13, v11

    iget-object v11, v3, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeLCRunnerWrapper;->h:Lugo;

    move-object v14, v12

    iget-object v12, v3, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeLCRunnerWrapper;->i:Lugm;

    move-object v15, v13

    iget-object v13, v3, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeLCRunnerWrapper;->j:Lxxl;

    move-object/from16 v16, v14

    iget-object v14, v3, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeLCRunnerWrapper;->m:Lufp;

    move-object/from16 v17, v15

    iget-object v15, v3, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeLCRunnerWrapper;->k:Ljava/io/File;
    :try_end_4d
    .catchall {:try_start_4d .. :try_end_4d} :catchall_25

    :try_start_4e
    iget-object v8, v3, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeLCRunnerWrapper;->l:Ljava/io/File;

    move-object/from16 p10, v2

    iget-object v2, v3, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeLCRunnerWrapper;->q:Lyum;

    move-object/from16 v18, v2

    iget-object v2, v3, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeLCRunnerWrapper;->n:Luge;

    move-object/from16 v19, v2

    iget-object v2, v3, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeLCRunnerWrapper;->o:[B

    move-object/from16 v21, v4

    move-object/from16 v22, v5

    iget-wide v4, v3, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeLCRunnerWrapper;->p:J

    new-instance v23, Lufz;

    invoke-direct/range {v23 .. v23}, Ljava/lang/Object;-><init>()V
    :try_end_4e
    .catchall {:try_start_4e .. :try_end_4e} :catchall_26

    move-object/from16 v24, v2

    move-object/from16 v20, v3

    const/4 v2, 0x0

    :try_start_4f
    new-array v3, v2, [B

    new-instance v25, Luga;

    invoke-direct/range {v25 .. v25}, Ljava/lang/Object;-><init>()V
    :try_end_4f
    .catchall {:try_start_4f .. :try_end_4f} :catchall_23

    move-object/from16 v32, v20

    move-object/from16 v20, v24

    move-object/from16 v24, v3

    move-object/from16 v3, v17

    move-object/from16 v17, v18

    const/16 v18, 0x0

    move/from16 v39, v2

    move-object/from16 v1, v16

    move-object/from16 v2, v32

    move-object/from16 v16, v8

    move-object/from16 v8, p4

    move-wide/from16 v41, v4

    move-object/from16 v4, v21

    move-object/from16 v5, v22

    move-wide/from16 v21, v41

    .line 197
    :try_start_50
    invoke-direct/range {v3 .. v25}, Lugi;-><init>(Llty;Luey;Lugl;Ljava/lang/String;Ljava/lang/String;Lufk;Llug;Lugo;Lugm;Lxxl;Lufp;Ljava/io/File;Ljava/io/File;Lyum;ZLuge;[BJLugh;[BLugd;)V
    :try_end_50
    .catchall {:try_start_50 .. :try_end_50} :catchall_22

    move-object v5, v4

    move-object v4, v8

    :try_start_51
    sget-object v6, Lufj;->au:Lufj;

    .line 198
    invoke-interface {v10, v6, v7}, Llug;->g(Lufj;Ljava/lang/String;)V

    .line 199
    sget-object v6, Lzrd;->a:Lzrd;

    .line 200
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    move-result-object v6

    .line 201
    invoke-virtual {v6}, Laawz;->O()V

    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 202
    check-cast v7, Lzrd;

    iget-object v8, v7, Lzrd;->b:Laayf;

    iget-boolean v9, v8, Laayf;->b:Z
    :try_end_51
    .catchall {:try_start_51 .. :try_end_51} :catchall_20

    if-nez v9, :cond_2a

    .line 203
    :try_start_52
    invoke-virtual {v8}, Laayf;->a()Laayf;

    move-result-object v8

    iput-object v8, v7, Lzrd;->b:Laayf;
    :try_end_52
    .catchall {:try_start_52 .. :try_end_52} :catchall_1e

    goto :goto_24

    :catchall_1e
    move-exception v0

    move-object/from16 v7, p7

    move-object v1, v0

    const/4 v4, 0x1

    const/4 v11, 0x2

    goto/16 :goto_28

    :cond_2a
    :goto_24
    :try_start_53
    iget-object v7, v7, Lzrd;->b:Laayf;

    .line 204
    invoke-interface {v7, v1}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 205
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    move-result-object v1

    check-cast v1, Lzrd;

    iget-object v2, v2, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeLCRunnerWrapper;->b:Lcom/google/android/libraries/micore/learning/training/nativeshared/NativeLogManager;

    .line 206
    invoke-static {v5, v4}, Lswv;->c(Llty;Ljava/lang/String;)Lzrf;

    move-result-object v5

    invoke-virtual {v5}, Laavp;->j()[B

    move-result-object v6

    .line 207
    invoke-virtual {v1}, Laavp;->j()[B

    move-result-object v11

    move-object/from16 v10, p1

    move-object v5, v2

    move-object/from16 v7, v27

    move-object/from16 v8, v30

    move-object/from16 v9, v31

    .line 208
    invoke-static/range {v3 .. v11}, Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeLCRunnerWrapper;->runNative(Lcom/google/android/libraries/micore/learning/training/nflrunner/NativeFLRunnerDeps;Ljava/lang/String;Lcom/google/android/libraries/micore/learning/training/nativeshared/NativeLogManager;[BLjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;[B)V
    :try_end_53
    .catchall {:try_start_53 .. :try_end_53} :catchall_20

    .line 209
    :try_start_54
    invoke-virtual {v3}, Lugi;->close()V

    .line 210
    invoke-virtual {v0}, Lkpp;->i()Ljava/util/List;

    move-result-object v2

    .line 211
    invoke-virtual/range {p8 .. p8}, Llxp;->b()I

    move-result v0
    :try_end_54
    .catchall {:try_start_54 .. :try_end_54} :catchall_22

    const/4 v11, 0x2

    if-eq v0, v11, :cond_2b

    move-object/from16 v7, p7

    :try_start_55
    iget-object v0, v7, Llwo;->c:Llty;

    .line 212
    invoke-interface {v0}, Llty;->ar()Z

    move-result v0

    if-nez v0, :cond_2c

    const/4 v4, 0x1

    const/4 v13, 0x1

    goto :goto_25

    :cond_2b
    move-object/from16 v7, p7

    :cond_2c
    new-instance v0, Lmbk;

    move-object/from16 v1, v40

    iget-object v1, v1, Lacjv;->a:Ljava/lang/Object;

    move-object v3, v1

    check-cast v3, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;

    iget-object v3, v3, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->b:Landroid/content/Context;

    move-object v4, v1

    check-cast v4, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;

    iget-object v4, v4, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->c:Llug;

    check-cast v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;

    iget-object v1, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->d:Llty;

    sget-object v5, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->a:Luey;

    move-object/from16 v41, v4

    move-object v4, v1

    move-object v1, v3

    move-object/from16 v3, v41

    .line 213
    invoke-direct/range {v0 .. v5}, Lmbk;-><init>(Landroid/content/Context;Ljava/util/List;Llug;Llty;Luey;)V
    :try_end_55
    .catchall {:try_start_55 .. :try_end_55} :catchall_1f

    move-object/from16 v10, p1

    move-object/from16 v1, p8

    move-object/from16 v2, p11

    const/4 v4, 0x1

    .line 214
    :try_start_56
    invoke-virtual {v0, v10, v1, v2, v4}, Lmbk;->a(Ljava/lang/String;Llxp;[BZ)I

    move-result v13

    .line 215
    :goto_25
    invoke-static/range {p10 .. p10}, Lmbg;->f(Ljava/io/File;)V

    iget-object v0, v7, Llwo;->c:Llty;

    .line 216
    invoke-interface {v0}, Llty;->as()Z

    move-result v0

    add-int/lit8 v13, v13, -0x1

    if-eqz v13, :cond_2e

    if-eq v13, v11, :cond_2d

    move v0, v4

    goto :goto_26

    :cond_2d
    if-eqz v0, :cond_2e

    move v0, v11

    goto :goto_26

    :cond_2e
    move/from16 v0, v39

    :goto_26
    new-instance v1, Llwn;

    .line 217
    sget-object v2, Lzrn;->a:Lzrn;

    invoke-direct {v1, v2, v0}, Llwn;-><init>(Lzrn;I)V
    :try_end_56
    .catchall {:try_start_56 .. :try_end_56} :catchall_24

    move-object v0, v1

    .line 218
    :goto_27
    :try_start_57
    invoke-virtual {v7}, Llwo;->b()V
    :try_end_57
    .catchall {:try_start_57 .. :try_end_57} :catchall_30

    goto/16 :goto_31

    :catchall_1f
    move-exception v0

    const/4 v4, 0x1

    goto :goto_2c

    :catchall_20
    move-exception v0

    move-object/from16 v7, p7

    const/4 v4, 0x1

    const/4 v11, 0x2

    move-object v1, v0

    .line 219
    :goto_28
    :try_start_58
    invoke-virtual {v3}, Lugi;->close()V
    :try_end_58
    .catchall {:try_start_58 .. :try_end_58} :catchall_21

    goto :goto_29

    :catchall_21
    move-exception v0

    :try_start_59
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    :goto_29
    throw v1

    :catchall_22
    move-exception v0

    move-object/from16 v7, p7

    goto :goto_2b

    :catchall_23
    move-exception v0

    move-object v7, v1

    move/from16 v39, v2

    goto :goto_2b

    :catch_e
    move-exception v0

    move-object v7, v1

    move/from16 v39, v8

    const/4 v4, 0x1

    const/4 v11, 0x2

    sget-object v1, Lufj;->ds:Lufj;

    .line 220
    invoke-interface {v9, v1, v6}, Llug;->g(Lufj;Ljava/lang/String;)V

    const/16 v1, 0xd

    .line 221
    invoke-static {v1, v0}, Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;->a(ILjava/lang/Throwable;)Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;

    move-result-object v0

    throw v0
    :try_end_59
    .catchall {:try_start_59 .. :try_end_59} :catchall_24

    :catchall_24
    move-exception v0

    goto :goto_2c

    :catchall_25
    move-exception v0

    :goto_2a
    move-object v7, v1

    move/from16 v39, v8

    :goto_2b
    const/4 v4, 0x1

    const/4 v11, 0x2

    goto :goto_2c

    :catchall_26
    move-exception v0

    move-object v7, v1

    const/4 v4, 0x1

    const/4 v11, 0x2

    const/16 v39, 0x0

    .line 222
    :goto_2c
    :try_start_5a
    throw v0
    :try_end_5a
    .catchall {:try_start_5a .. :try_end_5a} :catchall_27

    :catchall_27
    move-exception v0

    goto :goto_30

    :catchall_28
    move-exception v0

    move-object v7, v1

    :goto_2d
    const/4 v4, 0x1

    const/4 v11, 0x2

    const/16 v39, 0x0

    goto :goto_30

    :catchall_29
    move-exception v0

    :goto_2e
    move-object v7, v3

    move v11, v9

    goto :goto_2f

    :catchall_2a
    move-exception v0

    move/from16 v11, p12

    move-object v7, v3

    :goto_2f
    move/from16 v39, v20

    move-object/from16 v29, v22

    const/4 v4, 0x1

    .line 223
    :goto_30
    :try_start_5b
    invoke-virtual {v7}, Llwo;->b()V

    .line 224
    throw v0

    :catchall_2b
    move-exception v0

    move/from16 v11, p12

    move/from16 v39, v20

    move-object/from16 v29, v22

    const/4 v4, 0x1

    goto :goto_33

    :catch_f
    move/from16 v11, p12

    move/from16 v39, v20

    move-object/from16 v29, v22

    const/4 v4, 0x1

    .line 225
    sget-object v0, Llwn;->a:Llwn;

    .line 226
    :goto_31
    new-instance v1, Llxd;
    :try_end_5b
    .catchall {:try_start_5b .. :try_end_5b} :catchall_30

    move-object/from16 v2, p15

    :try_start_5c
    invoke-direct {v1, v2, v0}, Llxd;-><init>(Llwx;Llwn;)V
    :try_end_5c
    .catchall {:try_start_5c .. :try_end_5c} :catchall_2f

    move-object/from16 v3, p0

    move-wide/from16 v5, p5

    .line 227
    :try_start_5d
    invoke-virtual {v3, v5, v6, v1}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->d(JLlxf;)V
    :try_end_5d
    .catchall {:try_start_5d .. :try_end_5d} :catchall_2e

    .line 228
    :try_start_5e
    invoke-virtual/range {v28 .. v28}, Lmab;->close()V
    :try_end_5e
    .catch Lcom/google/android/libraries/micore/learning/base/ErrorStatusException; {:try_start_5e .. :try_end_5e} :catch_11
    .catch Ljava/lang/RuntimeException; {:try_start_5e .. :try_end_5e} :catch_10
    .catchall {:try_start_5e .. :try_end_5e} :catchall_2d

    :try_start_5f
    sget-object v0, Lufj;->c:Lufj;

    move-object/from16 v1, p3

    .line 229
    invoke-interface {v1, v0}, Llug;->e(Lufj;)V

    .line 230
    invoke-interface {v1}, Llug;->b()V

    iget-object v1, v3, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->h:Ljava/lang/Object;

    .line 231
    monitor-enter v1
    :try_end_5f
    .catchall {:try_start_5f .. :try_end_5f} :catchall_3a

    :try_start_60
    iget-object v0, v3, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->i:Ljava/util/Map;

    .line 232
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v2

    invoke-interface {v0, v2}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 233
    monitor-exit v1

    goto/16 :goto_3c

    :goto_32
    monitor-exit v1
    :try_end_60
    .catchall {:try_start_60 .. :try_end_60} :catchall_2c

    :try_start_61
    throw v0
    :try_end_61
    .catchall {:try_start_61 .. :try_end_61} :catchall_3a

    :catchall_2c
    move-exception v0

    goto :goto_32

    :catchall_2d
    move-exception v0

    move-object/from16 v1, p3

    goto/16 :goto_3e

    :catch_10
    move-exception v0

    move-object/from16 v1, p3

    goto/16 :goto_39

    :catch_11
    move-exception v0

    move-object/from16 v1, p3

    goto/16 :goto_3b

    :catchall_2e
    move-exception v0

    move-object/from16 v1, p3

    goto :goto_36

    :catchall_2f
    move-exception v0

    move-object/from16 v3, p0

    move-object/from16 v1, p3

    move-wide/from16 v5, p5

    goto :goto_36

    :catchall_30
    move-exception v0

    :goto_33
    move-object/from16 v3, p0

    move-object/from16 v1, p3

    move-wide/from16 v5, p5

    goto :goto_35

    :catchall_31
    move-exception v0

    move/from16 v11, p12

    move-object v3, v1

    move-object v1, v2

    move/from16 v39, v20

    move-object/from16 v29, v22

    const/4 v4, 0x1

    move-object/from16 v2, p15

    .line 234
    :goto_34
    :try_start_62
    monitor-exit v9
    :try_end_62
    .catchall {:try_start_62 .. :try_end_62} :catchall_33

    :try_start_63
    throw v0
    :try_end_63
    .catchall {:try_start_63 .. :try_end_63} :catchall_32

    :catchall_32
    move-exception v0

    goto :goto_36

    :catchall_33
    move-exception v0

    goto :goto_34

    :catchall_34
    move-exception v0

    move/from16 v11, p12

    move-object v3, v1

    move-object v1, v2

    move/from16 v39, v20

    move-object/from16 v29, v22

    const/4 v4, 0x1

    :goto_35
    move-object/from16 v2, p15

    :goto_36
    move-object v7, v0

    .line 235
    :goto_37
    :try_start_64
    invoke-virtual/range {v28 .. v28}, Lmab;->close()V
    :try_end_64
    .catchall {:try_start_64 .. :try_end_64} :catchall_35

    goto :goto_38

    :catchall_35
    move-exception v0

    :try_start_65
    invoke-virtual {v7, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    :goto_38
    throw v7
    :try_end_65
    .catch Lcom/google/android/libraries/micore/learning/base/ErrorStatusException; {:try_start_65 .. :try_end_65} :catch_13
    .catch Ljava/lang/RuntimeException; {:try_start_65 .. :try_end_65} :catch_12
    .catchall {:try_start_65 .. :try_end_65} :catchall_38

    :catch_12
    move-exception v0

    goto :goto_39

    :catch_13
    move-exception v0

    goto :goto_3b

    :catch_14
    move-exception v0

    move/from16 v11, p12

    move-object v3, v1

    move-object v1, v2

    move v4, v9

    goto :goto_3a

    :catchall_36
    move-exception v0

    move-object v3, v1

    move-object v1, v2

    move-object/from16 v29, v22

    goto :goto_3e

    :catch_15
    move-exception v0

    move-object v3, v1

    move-object v1, v2

    move-object/from16 v29, v22

    .line 236
    :goto_39
    :try_start_66
    sget-object v2, Lufj;->t:Lufj;

    .line 237
    invoke-interface {v1, v2}, Llug;->e(Lufj;)V

    .line 238
    throw v0

    :catch_16
    move-exception v0

    move/from16 v11, p12

    move-object v3, v1

    move-object v1, v2

    move/from16 v4, v18

    :goto_3a
    move/from16 v39, v20

    move-object/from16 v29, v22

    move-object/from16 v2, p15

    .line 239
    :goto_3b
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    move-result-object v7

    const-string v8, "ErrorStatusException during training for task=%s, details=%s (code=%d)"

    iget-object v9, v0, Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;->a:Luex;

    iget v9, v9, Luex;->a:I

    .line 240
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v9

    const/4 v10, 0x3

    new-array v10, v10, [Ljava/lang/Object;

    aput-object p9, v10, v39

    aput-object p2, v10, v4

    aput-object v9, v10, v11

    .line 241
    invoke-static {v7, v8, v10}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v4

    sget-object v7, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->a:Luey;

    .line 242
    invoke-virtual {v7, v0, v4}, Luey;->j(Ljava/lang/Throwable;Ljava/lang/String;)V

    new-instance v0, Llxc;

    invoke-direct {v0, v2, v11}, Llxc;-><init>(Llwx;I)V

    .line 243
    invoke-virtual {v3, v5, v6, v0}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->d(JLlxf;)V

    sget-object v0, Lufj;->d:Lufj;

    .line 244
    invoke-interface {v1, v0}, Llug;->e(Lufj;)V
    :try_end_66
    .catchall {:try_start_66 .. :try_end_66} :catchall_38

    :try_start_67
    sget-object v0, Lufj;->c:Lufj;

    .line 245
    invoke-interface {v1, v0}, Llug;->e(Lufj;)V

    .line 246
    invoke-interface {v1}, Llug;->b()V

    iget-object v1, v3, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->h:Ljava/lang/Object;

    .line 247
    monitor-enter v1
    :try_end_67
    .catchall {:try_start_67 .. :try_end_67} :catchall_3a

    :try_start_68
    iget-object v0, v3, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->i:Ljava/util/Map;

    .line 248
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v2

    invoke-interface {v0, v2}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 249
    monitor-exit v1
    :try_end_68
    .catchall {:try_start_68 .. :try_end_68} :catchall_37

    :goto_3c
    if-eqz v29, :cond_2f

    .line 250
    invoke-virtual/range {v29 .. v29}, Luer;->close()V

    :cond_2f
    return-void

    .line 251
    :goto_3d
    :try_start_69
    monitor-exit v1
    :try_end_69
    .catchall {:try_start_69 .. :try_end_69} :catchall_37

    :try_start_6a
    throw v0

    :catchall_37
    move-exception v0

    goto :goto_3d

    :catchall_38
    move-exception v0

    .line 252
    :goto_3e
    sget-object v2, Lufj;->c:Lufj;

    .line 253
    invoke-interface {v1, v2}, Llug;->e(Lufj;)V

    .line 254
    invoke-interface {v1}, Llug;->b()V

    iget-object v1, v3, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->h:Ljava/lang/Object;

    .line 255
    monitor-enter v1
    :try_end_6a
    .catchall {:try_start_6a .. :try_end_6a} :catchall_3a

    :try_start_6b
    iget-object v2, v3, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->i:Ljava/util/Map;

    .line 256
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v3

    invoke-interface {v2, v3}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 257
    monitor-exit v1
    :try_end_6b
    .catchall {:try_start_6b .. :try_end_6b} :catchall_39

    .line 258
    :try_start_6c
    throw v0
    :try_end_6c
    .catchall {:try_start_6c .. :try_end_6c} :catchall_3a

    .line 259
    :goto_3f
    :try_start_6d
    monitor-exit v1
    :try_end_6d
    .catchall {:try_start_6d .. :try_end_6d} :catchall_39

    :try_start_6e
    throw v0
    :try_end_6e
    .catchall {:try_start_6e .. :try_end_6e} :catchall_3a

    :catchall_39
    move-exception v0

    goto :goto_3f

    :catchall_3a
    move-exception v0

    goto :goto_40

    :catchall_3b
    move-exception v0

    move-object/from16 v29, v22

    goto :goto_40

    :catchall_3c
    move-exception v0

    move-object/from16 v29, v8

    :goto_40
    move-object v1, v0

    :goto_41
    if-eqz v29, :cond_30

    .line 260
    :try_start_6f
    invoke-virtual/range {v29 .. v29}, Luer;->close()V
    :try_end_6f
    .catchall {:try_start_6f .. :try_end_6f} :catchall_3d

    goto :goto_42

    :catchall_3d
    move-exception v0

    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    :cond_30
    :goto_42
    throw v1
.end method

.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "brella"

    .line 2
    .line 3
    const-string v1, "InAppTrngSvcImpl"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lues;->b(Ljava/lang/String;Ljava/lang/String;)Luey;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->a:Luey;

    .line 10
    .line 11
    sget-object v0, Lmbr;->a:Lkvl;

    .line 12
    .line 13
    new-instance v0, Lycq;

    .line 14
    .line 15
    invoke-direct {v0}, Lycq;-><init>()V

    .line 16
    .line 17
    .line 18
    const-string v1, "brella-inapptrngsvc-%d"

    .line 19
    .line 20
    invoke-virtual {v0, v1}, Lycq;->c(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    invoke-static {v0}, Lycq;->a(Lycq;)Ljava/util/concurrent/ThreadFactory;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    const/4 v1, 0x1

    .line 28
    invoke-static {v1, v0}, Lkvl;->j(ILjava/util/concurrent/ThreadFactory;)Ljava/util/concurrent/ExecutorService;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    invoke-static {v0}, Lxku;->Z(Ljava/util/concurrent/ExecutorService;)Lyce;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    sput-object v0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->f:Lyce;

    .line 37
    .line 38
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Llzs;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/lang/Object;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->h:Ljava/lang/Object;

    .line 10
    .line 11
    new-instance v0, Ljava/util/HashMap;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->i:Ljava/util/Map;

    .line 17
    .line 18
    new-instance v0, Ljava/util/HashSet;

    .line 19
    .line 20
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->j:Ljava/util/Set;

    .line 24
    .line 25
    new-instance v0, Ljava/util/HashMap;

    .line 26
    .line 27
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 28
    .line 29
    .line 30
    invoke-static {v0}, Lj$/util/DesugarCollections;->synchronizedMap(Ljava/util/Map;)Ljava/util/Map;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    iput-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->n:Ljava/util/Map;

    .line 35
    .line 36
    new-instance v0, Ljava/util/HashMap;

    .line 37
    .line 38
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 39
    .line 40
    .line 41
    invoke-static {v0}, Lj$/util/DesugarCollections;->synchronizedMap(Ljava/util/Map;)Ljava/util/Map;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    iput-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->o:Ljava/util/Map;

    .line 46
    .line 47
    new-instance v0, Llwt;

    .line 48
    .line 49
    invoke-direct {v0, p0}, Llwt;-><init>(Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;)V

    .line 50
    .line 51
    .line 52
    iput-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->p:Landroid/os/IBinder;

    .line 53
    .line 54
    return-void
.end method

.method public static b(Lycb;Landroid/content/Context;)V
    .locals 2

    .line 1
    :try_start_0
    invoke-static {p0}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;
    :try_end_0
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_0

    .line 2
    .line 3
    .line 4
    goto :goto_0

    .line 5
    :catch_0
    move-exception p0

    .line 6
    const-string v0, "Training failed"

    .line 7
    .line 8
    sget-object v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->a:Luey;

    .line 9
    .line 10
    invoke-virtual {v1, p0, v0}, Luey;->j(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    new-instance v0, Lycx;

    .line 14
    .line 15
    invoke-direct {v0, p0}, Lycx;-><init>(Ljava/lang/Throwable;)V

    .line 16
    .line 17
    .line 18
    invoke-static {p1, v0}, Lotv;->w(Landroid/content/Context;Ljava/lang/Throwable;)V

    .line 19
    .line 20
    .line 21
    throw v0

    .line 22
    :catch_1
    :goto_0
    return-void
.end method

.method private final f(Llxf;)V
    .locals 0

    .line 1
    :try_start_0
    invoke-interface {p1}, Llxf;->a()V
    :try_end_0
    .catch Landroid/os/RemoteException; {:try_start_0 .. :try_end_0} :catch_0

    .line 2
    .line 3
    .line 4
    :catch_0
    return-void
.end method

.method private final g(Lufj;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->h:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->i:Ljava/util/Map;

    .line 5
    .line 6
    invoke-interface {v1}, Ljava/util/Map;->isEmpty()Z

    .line 7
    .line 8
    .line 9
    move-result v2

    .line 10
    if-eqz v2, :cond_0

    .line 11
    .line 12
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->c:Llug;

    .line 13
    .line 14
    invoke-interface {p0, p1}, Llug;->e(Lufj;)V

    .line 15
    .line 16
    .line 17
    goto :goto_1

    .line 18
    :cond_0
    invoke-interface {v1}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 27
    .line 28
    .line 29
    move-result v1

    .line 30
    if-eqz v1, :cond_1

    .line 31
    .line 32
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    check-cast v1, Llxg;

    .line 37
    .line 38
    iget-object v1, v1, Llxg;->c:Ljava/lang/Object;

    .line 39
    .line 40
    check-cast v1, Llul;

    .line 41
    .line 42
    const/4 v2, 0x0

    .line 43
    invoke-virtual {v1, p1, v2}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_1
    :goto_1
    monitor-exit v0

    .line 48
    return-void

    .line 49
    :goto_2
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 50
    throw p0

    .line 51
    :catchall_0
    move-exception p0

    .line 52
    goto :goto_2
.end method


# virtual methods
.method public addHttpRequestHandleFactory(Ljava/lang/String;Llyu;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->o:Ljava/util/Map;

    .line 2
    .line 3
    invoke-interface {p0, p1, p2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public addHttpUrlConnectionFactory(Ljava/lang/String;Llze;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->n:Ljava/util/Map;

    .line 2
    .line 3
    invoke-interface {p0, p1, p2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final c(J)V
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->h:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->i:Ljava/util/Map;

    .line 5
    .line 6
    invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    invoke-interface {v1, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p2

    .line 14
    check-cast p2, Llxg;

    .line 15
    .line 16
    if-eqz p2, :cond_0

    .line 17
    .line 18
    iget-object p0, p2, Llxg;->c:Ljava/lang/Object;

    .line 19
    .line 20
    sget-object p1, Lufj;->cG:Lufj;

    .line 21
    .line 22
    check-cast p0, Llul;

    .line 23
    .line 24
    const/4 v1, 0x0

    .line 25
    invoke-virtual {p0, p1, v1}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget-object p0, p2, Llxg;->a:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast p0, Llwo;

    .line 31
    .line 32
    invoke-virtual {p0}, Llwo;->a()V

    .line 33
    .line 34
    .line 35
    iget-object p0, p2, Llxg;->b:Ljava/lang/Object;

    .line 36
    .line 37
    const/4 p1, 0x1

    .line 38
    invoke-interface {p0, p1}, Lycb;->cancel(Z)Z

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    iget-object p2, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->c:Llug;

    .line 43
    .line 44
    sget-object v1, Lufj;->cG:Lufj;

    .line 45
    .line 46
    invoke-interface {p2, v1}, Llug;->e(Lufj;)V

    .line 47
    .line 48
    .line 49
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->j:Ljava/util/Set;

    .line 50
    .line 51
    invoke-interface {p0, p1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 52
    .line 53
    .line 54
    :goto_0
    monitor-exit v0

    .line 55
    return-void

    .line 56
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 57
    throw p0

    .line 58
    :catchall_0
    move-exception p0

    .line 59
    goto :goto_1
.end method

.method public final d(JLlxf;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->h:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->i:Ljava/util/Map;

    .line 5
    .line 6
    invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    invoke-interface {v1, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 14
    invoke-direct {p0, p3}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->f(Llxf;)V

    .line 15
    .line 16
    .line 17
    return-void

    .line 18
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 19
    throw p0

    .line 20
    :catchall_0
    move-exception p0

    .line 21
    goto :goto_0
.end method

.method public final e(Ljava/lang/String;Llxp;Ljava/lang/String;Lufk;[BLlwx;J[BLj$/util/Optional;)V
    .locals 22

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    :try_start_0
    iget-object v3, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->k:Luer;

    .line 6
    .line 7
    invoke-virtual {v3}, Luer;->d()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_4

    .line 8
    .line 9
    .line 10
    :try_start_1
    new-instance v6, Llul;

    .line 11
    .line 12
    iget-object v0, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->d:Llty;

    .line 13
    .line 14
    iget-object v4, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->c:Llug;

    .line 15
    .line 16
    move-wide/from16 v7, p7

    .line 17
    .line 18
    invoke-direct {v6, v0, v4, v7, v8}, Llul;-><init>(Llty;Llug;J)V

    .line 19
    .line 20
    .line 21
    new-instance v4, Llwo;

    .line 22
    .line 23
    iget-object v5, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->b:Landroid/content/Context;

    .line 24
    .line 25
    iget-object v7, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->d:Llty;

    .line 26
    .line 27
    iget-object v8, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->l:Lugo;

    .line 28
    .line 29
    sget-object v9, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->a:Luey;

    .line 30
    .line 31
    iget-object v10, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->n:Ljava/util/Map;

    .line 32
    .line 33
    iget-object v11, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->o:Ljava/util/Map;

    .line 34
    .line 35
    iget-object v0, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->k:Luer;

    .line 36
    .line 37
    const-class v12, Lufb;

    .line 38
    .line 39
    invoke-virtual {v0, v12}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    move-object v12, v0

    .line 44
    check-cast v12, Lufb;

    .line 45
    .line 46
    iget-object v0, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->k:Luer;

    .line 47
    .line 48
    invoke-virtual {v0}, Luer;->a()Landroid/content/Context;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    invoke-virtual {v0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 53
    .line 54
    .line 55
    move-result-object v13

    .line 56
    iget-object v0, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->k:Luer;

    .line 57
    .line 58
    invoke-virtual {v0}, Luer;->a()Landroid/content/Context;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    invoke-virtual {v0}, Landroid/content/Context;->getCacheDir()Ljava/io/File;

    .line 63
    .line 64
    .line 65
    move-result-object v14

    .line 66
    iget-object v0, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->k:Luer;

    .line 67
    .line 68
    const-class v15, Lugm;

    .line 69
    .line 70
    invoke-virtual {v0, v15}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    move-object v15, v0

    .line 75
    check-cast v15, Lugm;

    .line 76
    .line 77
    iget-object v0, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->k:Luer;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 78
    .line 79
    move-object/from16 v20, v3

    .line 80
    .line 81
    :try_start_2
    const-class v3, Lluk;

    .line 82
    .line 83
    invoke-virtual {v0, v3}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    move-object/from16 v16, v0

    .line 88
    .line 89
    check-cast v16, Lluk;

    .line 90
    .line 91
    iget-object v0, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->k:Luer;

    .line 92
    .line 93
    const-class v3, Luew;

    .line 94
    .line 95
    invoke-virtual {v0, v3}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object v0

    .line 99
    move-object/from16 v17, v0

    .line 100
    .line 101
    check-cast v17, Luew;

    .line 102
    .line 103
    iget-object v0, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->k:Luer;

    .line 104
    .line 105
    const-class v3, Lltu;

    .line 106
    .line 107
    invoke-virtual {v0, v3}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    move-object/from16 v18, v0

    .line 112
    .line 113
    check-cast v18, Lltu;

    .line 114
    .line 115
    move-object/from16 v19, p6

    .line 116
    .line 117
    invoke-direct/range {v4 .. v19}, Llwo;-><init>(Landroid/content/Context;Llug;Llty;Lugo;Luey;Ljava/util/Map;Ljava/util/Map;Lufb;Ljava/io/File;Ljava/io/File;Lugm;Lluk;Luew;Lltu;Llwx;)V

    .line 118
    .line 119
    .line 120
    move-object v8, v4

    .line 121
    invoke-virtual/range {p2 .. p2}, Llxp;->b()I

    .line 122
    .line 123
    .line 124
    move-result v0

    .line 125
    const/4 v3, 0x1

    .line 126
    if-ne v0, v3, :cond_0

    .line 127
    .line 128
    move v0, v3

    .line 129
    goto :goto_0

    .line 130
    :cond_0
    const/4 v0, 0x0

    .line 131
    :goto_0
    iget-object v4, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->e:Ljava/lang/String;

    .line 132
    .line 133
    new-instance v5, Ljava/lang/StringBuilder;

    .line 134
    .line 135
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 136
    .line 137
    .line 138
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 139
    .line 140
    .line 141
    const/16 v4, 0x2f

    .line 142
    .line 143
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 144
    .line 145
    .line 146
    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 147
    .line 148
    .line 149
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 150
    .line 151
    .line 152
    move-result-object v10

    .line 153
    iget-object v5, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->e:Ljava/lang/String;

    .line 154
    .line 155
    invoke-virtual/range {p2 .. p2}, Llxp;->b()I

    .line 156
    .line 157
    .line 158
    move-result v7

    .line 159
    invoke-static {v2, v4, v5}, La;->ct(Ljava/lang/String;BLjava/lang/String;)Ljava/lang/String;

    .line 160
    .line 161
    .line 162
    move-result-object v4

    .line 163
    if-ne v7, v3, :cond_1

    .line 164
    .line 165
    invoke-virtual/range {p2 .. p2}, Llxp;->a()Lufg;

    .line 166
    .line 167
    .line 168
    move-result-object v3

    .line 169
    iget-object v3, v3, Lufg;->c:Ljava/lang/String;

    .line 170
    .line 171
    goto :goto_1

    .line 172
    :cond_1
    const-string v3, ""

    .line 173
    .line 174
    :goto_1
    invoke-static {v4, v3}, Lvki;->G(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 175
    .line 176
    .line 177
    move-result-object v5

    .line 178
    if-eqz v0, :cond_2

    .line 179
    .line 180
    invoke-virtual/range {p2 .. p2}, Llxp;->a()Lufg;

    .line 181
    .line 182
    .line 183
    move-result-object v3

    .line 184
    iget-object v3, v3, Lufg;->c:Ljava/lang/String;

    .line 185
    .line 186
    goto :goto_2

    .line 187
    :cond_2
    invoke-virtual/range {p2 .. p2}, Llxp;->c()Lufi;

    .line 188
    .line 189
    .line 190
    move-result-object v3

    .line 191
    iget-object v3, v3, Lufi;->e:Ljava/lang/String;

    .line 192
    .line 193
    :goto_2
    move v4, v0

    .line 194
    new-instance v0, Llxe;

    .line 195
    .line 196
    move-object/from16 v9, p2

    .line 197
    .line 198
    move-object/from16 v13, p3

    .line 199
    .line 200
    move-object/from16 v11, p4

    .line 201
    .line 202
    move-object/from16 v12, p5

    .line 203
    .line 204
    move-object/from16 v16, p6

    .line 205
    .line 206
    move-object/from16 v14, p9

    .line 207
    .line 208
    move-object/from16 v15, p10

    .line 209
    .line 210
    move/from16 v21, v4

    .line 211
    .line 212
    move-object v4, v6

    .line 213
    move-wide/from16 v6, p7

    .line 214
    .line 215
    invoke-direct/range {v0 .. v16}, Llxe;-><init>(Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;Ljava/lang/String;Ljava/lang/String;Llug;Ljava/lang/String;JLlwo;Llxp;Ljava/lang/String;Lufk;[BLjava/lang/String;[BLj$/util/Optional;Llwx;)V

    .line 216
    .line 217
    .line 218
    move-object v6, v4

    .line 219
    iget-object v7, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->h:Ljava/lang/Object;

    .line 220
    .line 221
    monitor-enter v7
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 222
    :try_start_3
    iget-object v2, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->j:Ljava/util/Set;

    .line 223
    .line 224
    invoke-virtual {v2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 225
    .line 226
    .line 227
    invoke-static/range {p7 .. p8}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 228
    .line 229
    .line 230
    move-result-object v9

    .line 231
    invoke-interface {v2, v9}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 232
    .line 233
    .line 234
    move-result v2

    .line 235
    if-nez v2, :cond_3

    .line 236
    .line 237
    move-object/from16 v11, p4

    .line 238
    .line 239
    move/from16 v4, v21

    .line 240
    .line 241
    invoke-virtual {v8, v4, v5, v11}, Llwo;->c(ZLjava/lang/String;Lufk;)Z

    .line 242
    .line 243
    .line 244
    move-result v2

    .line 245
    if-eqz v2, :cond_3

    .line 246
    .line 247
    iget-object v2, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->m:Lyce;

    .line 248
    .line 249
    invoke-interface {v2, v0}, Lyce;->hV(Ljava/lang/Runnable;)Lycb;

    .line 250
    .line 251
    .line 252
    move-result-object v2

    .line 253
    new-instance v0, Lkcu;

    .line 254
    .line 255
    const/16 v4, 0xe

    .line 256
    .line 257
    const/4 v5, 0x0

    .line 258
    move-object/from16 v3, p6

    .line 259
    .line 260
    invoke-direct/range {v0 .. v5}, Lkcu;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V

    .line 261
    .line 262
    .line 263
    sget-object v3, Lyav;->a:Lyav;

    .line 264
    .line 265
    invoke-interface {v2, v0, v3}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 266
    .line 267
    .line 268
    iget-object v0, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->i:Ljava/util/Map;

    .line 269
    .line 270
    new-instance v3, Llxg;

    .line 271
    .line 272
    invoke-direct {v3, v8, v2, v6}, Llxg;-><init>(Llwo;Lycb;Llug;)V

    .line 273
    .line 274
    .line 275
    invoke-interface {v0, v9, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 276
    .line 277
    .line 278
    iget-object v0, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->b:Landroid/content/Context;

    .line 279
    .line 280
    invoke-virtual {v0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 281
    .line 282
    .line 283
    move-result-object v0

    .line 284
    iget-object v3, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->m:Lyce;

    .line 285
    .line 286
    new-instance v4, Lkru;

    .line 287
    .line 288
    const/16 v5, 0x13

    .line 289
    .line 290
    const/4 v6, 0x0

    .line 291
    invoke-direct {v4, v2, v0, v5, v6}, Lkru;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 292
    .line 293
    .line 294
    invoke-interface {v3, v4}, Lyce;->execute(Ljava/lang/Runnable;)V

    .line 295
    .line 296
    .line 297
    monitor-exit v7

    .line 298
    if-eqz v20, :cond_4

    .line 299
    .line 300
    goto :goto_3

    .line 301
    :cond_3
    new-instance v0, Llxc;

    .line 302
    .line 303
    const/4 v2, 0x3

    .line 304
    move-object/from16 v3, p6

    .line 305
    .line 306
    invoke-direct {v0, v3, v2}, Llxc;-><init>(Llwx;I)V

    .line 307
    .line 308
    .line 309
    invoke-direct {v1, v0}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->f(Llxf;)V

    .line 310
    .line 311
    .line 312
    monitor-exit v7
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 313
    if-eqz v20, :cond_4

    .line 314
    .line 315
    :goto_3
    :try_start_4
    invoke-virtual/range {v20 .. v20}, Luer;->close()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_4

    .line 316
    .line 317
    .line 318
    :cond_4
    return-void

    .line 319
    :goto_4
    :try_start_5
    monitor-exit v7
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 320
    :try_start_6
    throw v0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 321
    :catchall_0
    move-exception v0

    .line 322
    goto :goto_4

    .line 323
    :catchall_1
    move-exception v0

    .line 324
    goto :goto_5

    .line 325
    :catchall_2
    move-exception v0

    .line 326
    move-object/from16 v20, v3

    .line 327
    .line 328
    :goto_5
    move-object v2, v0

    .line 329
    if-eqz v20, :cond_5

    .line 330
    .line 331
    :try_start_7
    invoke-virtual/range {v20 .. v20}, Luer;->close()V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 332
    .line 333
    .line 334
    goto :goto_6

    .line 335
    :catchall_3
    move-exception v0

    .line 336
    :try_start_8
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 337
    .line 338
    .line 339
    :cond_5
    :goto_6
    throw v2
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 340
    :catchall_4
    move-exception v0

    .line 341
    iget-object v1, v1, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->b:Landroid/content/Context;

    .line 342
    .line 343
    invoke-static {v1, v0}, Lotv;->w(Landroid/content/Context;Ljava/lang/Throwable;)V

    .line 344
    .line 345
    .line 346
    throw v0
.end method

.method public onBind(Landroid/content/Intent;)Landroid/os/IBinder;
    .locals 0

    .line 1
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->p:Landroid/os/IBinder;

    .line 5
    .line 6
    return-object p0
.end method

.method public onCreate(Llrp;)V
    .locals 5

    .line 1
    sget-object v0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->f:Lyce;

    .line 2
    .line 3
    new-instance v1, Lacjv;

    .line 4
    .line 5
    invoke-direct {v1, p0}, Lacjv;-><init>(Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;)V

    .line 6
    .line 7
    .line 8
    new-instance v2, Lppj;

    .line 9
    .line 10
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    new-instance v3, Lppj;

    .line 14
    .line 15
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 16
    .line 17
    .line 18
    :try_start_0
    invoke-static {p1}, Llro;->b(Llrp;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v4

    .line 22
    check-cast v4, Landroid/content/Context;

    .line 23
    .line 24
    iput-object v4, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->b:Landroid/content/Context;

    .line 25
    .line 26
    iput-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->m:Lyce;

    .line 27
    .line 28
    iput-object v1, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->s:Lacjv;

    .line 29
    .line 30
    iput-object v2, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->r:Lppj;

    .line 31
    .line 32
    iput-object v3, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->q:Lppj;

    .line 33
    .line 34
    invoke-static {}, Lluz;->a()V

    .line 35
    .line 36
    .line 37
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->b:Landroid/content/Context;

    .line 38
    .line 39
    invoke-virtual {v0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    invoke-static {v0}, Luer;->b(Landroid/content/Context;)Luer;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    iput-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->k:Luer;

    .line 48
    .line 49
    const-class v1, Llug;

    .line 50
    .line 51
    invoke-virtual {v0, v1}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    check-cast v0, Llug;

    .line 56
    .line 57
    iput-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->c:Llug;

    .line 58
    .line 59
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->k:Luer;

    .line 60
    .line 61
    const-class v1, Llty;

    .line 62
    .line 63
    invoke-virtual {v0, v1}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    check-cast v0, Llty;

    .line 68
    .line 69
    iput-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->d:Llty;

    .line 70
    .line 71
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->b:Landroid/content/Context;

    .line 72
    .line 73
    invoke-virtual {v0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    invoke-virtual {v0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    iput-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->e:Ljava/lang/String;

    .line 82
    .line 83
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->k:Luer;

    .line 84
    .line 85
    const-class v1, Lugo;

    .line 86
    .line 87
    invoke-virtual {v0, v1}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    check-cast v0, Lugo;

    .line 92
    .line 93
    iput-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->l:Lugo;

    .line 94
    .line 95
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->c:Llug;

    .line 96
    .line 97
    sget-object v1, Lufj;->u:Lufj;

    .line 98
    .line 99
    invoke-interface {v0, v1}, Llug;->e(Lufj;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 100
    .line 101
    .line 102
    return-void

    .line 103
    :catchall_0
    move-exception v0

    .line 104
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->c:Llug;

    .line 105
    .line 106
    if-eqz p0, :cond_0

    .line 107
    .line 108
    sget-object v1, Lufj;->r:Lufj;

    .line 109
    .line 110
    invoke-interface {p0, v1}, Llug;->e(Lufj;)V

    .line 111
    .line 112
    .line 113
    :cond_0
    invoke-static {p1}, Llro;->b(Llrp;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object p0

    .line 117
    check-cast p0, Landroid/content/Context;

    .line 118
    .line 119
    invoke-static {p0, v0}, Lotv;->w(Landroid/content/Context;Ljava/lang/Throwable;)V

    .line 120
    .line 121
    .line 122
    throw v0
.end method

.method public onDestroy()V
    .locals 4

    .line 1
    :try_start_0
    sget-object v0, Lufj;->v:Lufj;

    .line 2
    .line 3
    invoke-direct {p0, v0}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->g(Lufj;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->h:Ljava/lang/Object;

    .line 7
    .line 8
    monitor-enter v0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 9
    :try_start_1
    iget-object v1, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->i:Ljava/util/Map;

    .line 10
    .line 11
    invoke-interface {v1}, Ljava/util/Map;->isEmpty()Z

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    if-nez v2, :cond_0

    .line 16
    .line 17
    sget-object v2, Lufj;->x:Lufj;

    .line 18
    .line 19
    invoke-direct {p0, v2}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->g(Lufj;)V

    .line 20
    .line 21
    .line 22
    invoke-interface {v1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    invoke-static {v1}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    invoke-virtual {v1}, Lxaf;->k()Lxfo;

    .line 31
    .line 32
    .line 33
    move-result-object v1

    .line 34
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 35
    .line 36
    .line 37
    move-result v2

    .line 38
    if-eqz v2, :cond_0

    .line 39
    .line 40
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    check-cast v2, Ljava/lang/Long;

    .line 45
    .line 46
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 47
    .line 48
    .line 49
    move-result-wide v2

    .line 50
    invoke-virtual {p0, v2, v3}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->c(J)V

    .line 51
    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_0
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 55
    :try_start_2
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->k:Luer;

    .line 56
    .line 57
    invoke-virtual {v0}, Luer;->close()V
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_0

    .line 58
    .line 59
    .line 60
    return-void

    .line 61
    :goto_1
    :try_start_3
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 62
    :try_start_4
    throw v1
    :try_end_4
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_0

    .line 63
    :catchall_0
    move-exception v1

    .line 64
    goto :goto_1

    .line 65
    :catch_0
    move-exception v0

    .line 66
    sget-object v1, Lufj;->s:Lufj;

    .line 67
    .line 68
    invoke-direct {p0, v1}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->g(Lufj;)V

    .line 69
    .line 70
    .line 71
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->b:Landroid/content/Context;

    .line 72
    .line 73
    invoke-static {p0, v0}, Lotv;->w(Landroid/content/Context;Ljava/lang/Throwable;)V

    .line 74
    .line 75
    .line 76
    throw v0
.end method

.method public onRebind(Landroid/content/Intent;)V
    .locals 0

    .line 1
    return-void
.end method

.method public onStartCommand(Landroid/content/Intent;II)I
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public onTrimMemory(I)V
    .locals 3

    .line 1
    :try_start_0
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->d:Llty;

    .line 2
    .line 3
    invoke-interface {v0}, Llty;->o()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-lt p1, v0, :cond_1

    .line 8
    .line 9
    sget-object p1, Lufj;->e:Lufj;

    .line 10
    .line 11
    invoke-direct {p0, p1}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->g(Lufj;)V

    .line 12
    .line 13
    .line 14
    iget-object p1, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->h:Ljava/lang/Object;

    .line 15
    .line 16
    monitor-enter p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 17
    :try_start_1
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->i:Ljava/util/Map;

    .line 18
    .line 19
    invoke-interface {v0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    invoke-static {v0}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    invoke-virtual {v0}, Lxaf;->k()Lxfo;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    if-eqz v1, :cond_0

    .line 36
    .line 37
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    check-cast v1, Ljava/lang/Long;

    .line 42
    .line 43
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 44
    .line 45
    .line 46
    move-result-wide v1

    .line 47
    invoke-virtual {p0, v1, v2}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->c(J)V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_0
    monitor-exit p1

    .line 52
    goto :goto_2

    .line 53
    :goto_1
    monitor-exit p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 54
    :try_start_2
    throw v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 55
    :catchall_0
    move-exception v0

    .line 56
    goto :goto_1

    .line 57
    :cond_1
    :goto_2
    return-void

    .line 58
    :catchall_1
    move-exception p1

    .line 59
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->b:Landroid/content/Context;

    .line 60
    .line 61
    invoke-static {p0, p1}, Lotv;->w(Landroid/content/Context;Ljava/lang/Throwable;)V

    .line 62
    .line 63
    .line 64
    throw p1
.end method

.method public onUnbind(Landroid/content/Intent;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public runFlTraining(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Luff;Lufk;[BLlwx;J[B)V
    .locals 0

    .line 1
    invoke-static {p2, p4}, Lppj;->y(Ljava/lang/String;Luff;)Llxp;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    move-object p4, p5

    .line 6
    move-object p5, p6

    .line 7
    move-object p6, p7

    .line 8
    move-wide p7, p8

    .line 9
    move-object p9, p10

    .line 10
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 11
    .line 12
    .line 13
    move-result-object p10

    .line 14
    invoke-virtual/range {p0 .. p10}, Lcom/google/android/gms/learning/dynamite/training/InAppTrainingServiceImpl;->e(Ljava/lang/String;Llxp;Ljava/lang/String;Lufk;[BLlwx;J[BLj$/util/Optional;)V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public setPRFSdkImpl()V
    .locals 0

    .line 1
    return-void
.end method
