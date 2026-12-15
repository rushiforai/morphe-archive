.class public final synthetic Luxs;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# instance fields
.field public final synthetic a:Luxt;


# direct methods
.method public synthetic constructor <init>(Luxt;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luxs;->a:Luxt;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 47

    move-object/from16 v0, p0

    .line 1
    iget-object v1, v0, Luxs;->a:Luxt;

    iget-object v0, v1, Luxt;->e:Labso;

    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Luxp;

    invoke-virtual {v2}, Luxp;->b()Z

    move-result v2

    if-nez v2, :cond_0

    .line 2
    sget-object v0, Lybx;->a:Lycb;

    return-object v0

    :cond_0
    iget-object v2, v1, Luxt;->b:Landroid/content/Context;

    .line 3
    invoke-virtual {v2}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    move-result-object v2

    .line 4
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Luxp;

    iget-object v0, v0, Luxp;->a:Ljava/lang/String;

    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v2

    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    .line 5
    invoke-static {}, Lfe$$ExternalSyntheticApiModelOutline0;->m()Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v3, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_1

    .line 6
    sget-object v0, Lybx;->a:Lycb;

    return-object v0

    :cond_1
    iget-object v0, v1, Luxt;->f:Lactd;

    .line 7
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/Boolean;

    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v0

    if-nez v0, :cond_2

    .line 8
    sget-object v0, Lybx;->a:Lycb;

    return-object v0

    :cond_2
    iget-object v2, v1, Luxt;->i:Luxq;

    iget-object v0, v1, Luxt;->d:Lactd;

    .line 9
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Landroid/content/SharedPreferences;

    const-string v4, "lastExitProcessName"

    const/4 v5, 0x0

    invoke-interface {v3, v4, v5}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    .line 10
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/content/SharedPreferences;

    const-string v4, "lastExitTimestamp"

    const-wide/16 v6, -0x1

    invoke-interface {v0, v4, v6, v7}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

    move-result-wide v6

    iget-object v0, v2, Luxq;->a:Landroid/content/Context;

    const-string v4, "activity"

    .line 11
    invoke-virtual {v0, v4}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Landroid/app/ActivityManager;

    .line 12
    invoke-static {v4}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 13
    invoke-virtual {v0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    move-result-object v0

    const/4 v8, 0x0

    invoke-static {v4, v0, v8, v8}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/ActivityManager;Ljava/lang/String;II)Ljava/util/List;

    move-result-object v0

    new-instance v4, Lwys;

    const/4 v9, 0x4

    .line 14
    invoke-direct {v4, v9}, Lwym;-><init>(I)V

    .line 15
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v10

    :goto_0
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    move-result v0

    if-eqz v0, :cond_40

    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v0

    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/app/ApplicationExitInfo;

    move-result-object v13

    .line 16
    invoke-static {v13}, Lqy$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/ApplicationExitInfo;)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v0, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_3

    .line 17
    invoke-static {v13}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/ApplicationExitInfo;)J

    move-result-wide v14

    cmp-long v0, v14, v6

    if-eqz v0, :cond_40

    .line 18
    :cond_3
    sget-object v0, Ladoz;->a:Ladoz;

    .line 19
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    move-result-object v14

    .line 20
    invoke-static {v13}, Lqy$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/ApplicationExitInfo;)Ljava/lang/String;

    move-result-object v0

    .line 21
    invoke-virtual {v14}, Laawz;->O()V

    iget-object v15, v14, Laawz;->b:Laaxe;

    .line 22
    check-cast v15, Ladoz;

    .line 23
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v5, v15, Ladoz;->b:I

    const/4 v11, 0x1

    or-int/2addr v5, v11

    iput v5, v15, Ladoz;->b:I

    iput-object v0, v15, Ladoz;->c:Ljava/lang/String;

    .line 24
    invoke-static {v13}, Lqy$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/ApplicationExitInfo;)I

    move-result v0

    .line 25
    invoke-virtual {v14}, Laawz;->O()V

    iget-object v5, v14, Laawz;->b:Laaxe;

    .line 26
    check-cast v5, Ladoz;

    iget v15, v5, Ladoz;->b:I

    or-int/2addr v15, v9

    iput v15, v5, Ladoz;->b:I

    iput v0, v5, Ladoz;->e:I

    .line 27
    invoke-static {v13}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/ApplicationExitInfo;)J

    move-result-wide v8

    .line 28
    invoke-virtual {v14}, Laawz;->O()V

    iget-object v0, v14, Laawz;->b:Laaxe;

    .line 29
    check-cast v0, Ladoz;

    iget v5, v0, Ladoz;->b:I

    const/16 v18, 0x10

    or-int/lit8 v5, v5, 0x10

    iput v5, v0, Ladoz;->b:I

    iput-wide v8, v0, Ladoz;->g:J

    .line 30
    invoke-static {v13}, Lqy$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/ApplicationExitInfo;)J

    move-result-wide v8

    .line 31
    invoke-virtual {v14}, Laawz;->O()V

    iget-object v0, v14, Laawz;->b:Laaxe;

    .line 32
    check-cast v0, Ladoz;

    iget v5, v0, Ladoz;->b:I

    or-int/lit8 v5, v5, 0x40

    iput v5, v0, Ladoz;->b:I

    iput-wide v8, v0, Ladoz;->i:J

    .line 33
    invoke-static {v13}, Lqy$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/app/ApplicationExitInfo;)J

    move-result-wide v8

    .line 34
    invoke-virtual {v14}, Laawz;->O()V

    iget-object v0, v14, Laawz;->b:Laaxe;

    .line 35
    check-cast v0, Ladoz;

    iget v5, v0, Ladoz;->b:I

    or-int/lit16 v5, v5, 0x80

    iput v5, v0, Ladoz;->b:I

    iput-wide v8, v0, Ladoz;->j:J

    .line 36
    invoke-static {}, Lqy$$ExternalSyntheticApiModelOutline0;->m()Z

    move-result v0

    .line 37
    invoke-virtual {v14}, Laawz;->O()V

    iget-object v5, v14, Laawz;->b:Laaxe;

    .line 38
    check-cast v5, Ladoz;

    iget v8, v5, Ladoz;->b:I

    or-int/lit16 v8, v8, 0x100

    iput v8, v5, Ladoz;->b:I

    iput-boolean v0, v5, Ladoz;->k:Z

    .line 39
    invoke-static {v13}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/ApplicationExitInfo;)I

    move-result v0

    invoke-static {v13}, Lqy$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/app/ApplicationExitInfo;)Ljava/lang/String;

    move-result-object v5

    const/16 v19, 0x7

    const-string v9, "ApplicationExitInfoCaptureImpl.java"

    const-string v15, "com/google/android/libraries/performance/primes/metrics/crash/applicationexit/ApplicationExitInfoCaptureImpl"

    const/16 v23, 0x8

    move/from16 v24, v11

    move-object v8, v13

    packed-switch v0, :pswitch_data_0

    sget-object v5, Lusp;->a:Lxhg;

    invoke-virtual {v5}, Lxgw;->d()Lxhu;

    move-result-object v5

    .line 40
    check-cast v5, Lxhd;

    const/16 v18, 0x2

    const-string v11, "toReasonEnum"

    const/16 v8, 0x12f

    invoke-interface {v5, v15, v11, v8, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v5

    check-cast v5, Lxhd;

    move-object v8, v13

    int-to-long v12, v0

    new-instance v0, Luug;

    .line 41
    invoke-direct {v0, v12, v13}, Luug;-><init>(J)V

    const-string v12, "Unknown ApplicationExitInfo Reason: %s"

    .line 42
    invoke-interface {v5, v12, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    const/4 v0, 0x0

    goto :goto_3

    :pswitch_0
    const/16 v0, 0x11

    goto :goto_1

    :pswitch_1
    move/from16 v0, v18

    goto :goto_2

    :pswitch_2
    const/16 v0, 0x64

    goto :goto_1

    :pswitch_3
    if-eqz v5, :cond_4

    .line 43
    const-string v0, "MemoryLimiter:AnonSwap"

    .line 44
    invoke-virtual {v5, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v0

    if-eqz v0, :cond_4

    const/16 v0, 0x12

    goto :goto_1

    :cond_4
    move-object v8, v13

    const/16 v0, 0xe

    goto :goto_2

    :pswitch_4
    const/16 v0, 0xd

    goto :goto_1

    :pswitch_5
    const/16 v0, 0xc

    goto :goto_1

    :pswitch_6
    const/16 v0, 0xb

    :goto_1
    move-object v8, v13

    goto :goto_2

    :pswitch_7
    const/16 v0, 0xa

    goto :goto_2

    :pswitch_8
    const/16 v0, 0x9

    goto :goto_2

    :pswitch_9
    move/from16 v0, v23

    goto :goto_2

    :pswitch_a
    move/from16 v0, v19

    goto :goto_2

    :pswitch_b
    const/4 v0, 0x6

    goto :goto_2

    :pswitch_c
    const/4 v0, 0x5

    goto :goto_2

    :pswitch_d
    const/4 v0, 0x4

    goto :goto_2

    :pswitch_e
    const/4 v0, 0x3

    goto :goto_2

    :pswitch_f
    const/4 v0, 0x2

    goto :goto_2

    :pswitch_10
    const/16 v0, 0xf

    :goto_2
    const/16 v18, 0x2

    :goto_3
    if-eqz v0, :cond_2d

    .line 45
    invoke-virtual {v14}, Laawz;->O()V

    iget-object v5, v14, Laawz;->b:Laaxe;

    .line 46
    check-cast v5, Ladoz;

    add-int/lit8 v0, v0, -0x1

    iput v0, v5, Ladoz;->d:I

    iget v12, v5, Ladoz;->b:I

    or-int/lit8 v12, v12, 0x2

    iput v12, v5, Ladoz;->b:I

    const/4 v11, 0x5

    if-eq v0, v11, :cond_d

    const/4 v5, 0x6

    if-ne v0, v5, :cond_2d

    .line 47
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v12, 0x21

    if-lt v0, v12, :cond_c

    .line 48
    :try_start_0
    invoke-static {v8}, Lqy$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/ApplicationExitInfo;)Ljava/io/InputStream;

    move-result-object v12
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_2

    .line 49
    :try_start_1
    invoke-static {v8}, Lqy$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/app/ApplicationExitInfo;)Ljava/lang/String;

    move-result-object v0

    if-eqz v12, :cond_c

    invoke-static {v0}, Lwcs;->bG(Ljava/lang/String;)Z

    move-result v13
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_3

    if-eqz v13, :cond_5

    .line 50
    :try_start_2
    invoke-virtual {v12}, Ljava/io/InputStream;->close()V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0

    goto/16 :goto_21

    :catch_0
    move-exception v0

    move-object/from16 v33, v0

    move-wide/from16 v25, v6

    goto/16 :goto_9

    .line 51
    :cond_5
    :try_start_3
    invoke-static {v12}, Laawg;->C(Ljava/io/InputStream;)Laawg;

    move-result-object v13

    iget-object v5, v2, Luxq;->d:Lactd;

    .line 52
    invoke-interface {v5}, Lactd;->get()Ljava/lang/Object;

    move-result-object v16

    check-cast v16, Ljava/lang/Long;

    invoke-virtual/range {v16 .. v16}, Ljava/lang/Long;->longValue()J

    move-result-wide v25

    const-wide/16 v27, 0x0

    cmp-long v16, v25, v27

    if-ltz v16, :cond_6

    invoke-virtual {v13}, Laawg;->c()I

    move-result v11
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    move-wide/from16 v25, v6

    move-object v7, v5

    int-to-long v5, v11

    :try_start_4
    invoke-interface {v7}, Lactd;->get()Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Ljava/lang/Long;

    invoke-virtual {v7}, Ljava/lang/Long;->longValue()J

    move-result-wide v27

    cmp-long v5, v5, v27

    if-lez v5, :cond_7

    goto/16 :goto_4

    :cond_6
    move-wide/from16 v25, v6

    .line 53
    :cond_7
    sget-object v5, Ladox;->a:Ladox;

    .line 54
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    move-result-object v5

    .line 55
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 56
    check-cast v6, Ladox;

    .line 57
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v7, v6, Ladox;->b:I

    or-int/lit8 v7, v7, 0x1

    iput v7, v6, Ladox;->b:I

    iput-object v0, v6, Ladox;->e:Ljava/lang/String;

    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v6, 0x25

    if-lt v0, v6, :cond_8

    iget-object v0, v2, Luxq;->c:Lactd;

    .line 58
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/Boolean;

    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v0

    if-eqz v0, :cond_8

    .line 59
    invoke-static {v8}, Lvj$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/ApplicationExitInfo;)Landroid/app/ApplicationExitInfo$AnrInfo;

    move-result-object v0

    if-eqz v0, :cond_8

    .line 60
    invoke-static {v0}, Lvj$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/ApplicationExitInfo$AnrInfo;)Z

    move-result v0

    .line 61
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 62
    check-cast v6, Ladox;

    iget v7, v6, Ladox;->b:I

    or-int/lit8 v7, v7, 0x8

    iput v7, v6, Ladox;->b:I

    iput-boolean v0, v6, Ladox;->f:Z

    :cond_8
    new-instance v0, Laawf;

    .line 63
    invoke-direct {v0}, Laawf;-><init>()V

    .line 64
    new-instance v6, Ljava/util/zip/GZIPOutputStream;

    invoke-direct {v6, v0}, Ljava/util/zip/GZIPOutputStream;-><init>(Ljava/io/OutputStream;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 65
    :try_start_5
    invoke-virtual {v13, v6}, Laawg;->m(Ljava/io/OutputStream;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 66
    :try_start_6
    invoke-virtual {v6}, Ljava/util/zip/GZIPOutputStream;->close()V

    .line 67
    invoke-virtual {v0}, Laawf;->b()Laawg;

    move-result-object v0

    iget-object v6, v2, Luxq;->e:Lactd;

    .line 68
    invoke-interface {v6}, Lactd;->get()Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Ljava/lang/Long;

    invoke-virtual {v7}, Ljava/lang/Long;->longValue()J

    move-result-wide v27

    const-wide/16 v29, 0x0

    cmp-long v7, v27, v29

    if-ltz v7, :cond_9

    .line 69
    invoke-virtual {v0}, Laawg;->c()I

    move-result v7

    move-object v11, v6

    int-to-long v6, v7

    invoke-interface {v11}, Lactd;->get()Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Ljava/lang/Long;

    invoke-virtual {v11}, Ljava/lang/Long;->longValue()J

    move-result-wide v27

    cmp-long v6, v6, v27

    if-gtz v6, :cond_a

    .line 70
    :cond_9
    invoke-virtual {v5}, Laawz;->O()V

    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 71
    check-cast v6, Ladox;

    .line 72
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    const/4 v11, 0x5

    iput v11, v6, Ladox;->c:I

    iput-object v0, v6, Ladox;->d:Ljava/lang/Object;

    .line 73
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    move-result-object v0

    check-cast v0, Ladox;

    .line 74
    invoke-virtual {v14}, Laawz;->O()V

    iget-object v5, v14, Laawz;->b:Laaxe;

    .line 75
    check-cast v5, Ladoz;

    .line 76
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v0, v5, Ladoz;->l:Ladox;

    iget v0, v5, Ladoz;->b:I

    or-int/lit16 v0, v0, 0x200

    iput v0, v5, Ladoz;->b:I
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 77
    :cond_a
    :goto_4
    :try_start_7
    invoke-virtual {v12}, Ljava/io/InputStream;->close()V
    :try_end_7
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_1

    goto/16 :goto_20

    :catchall_0
    move-exception v0

    move-object v5, v0

    .line 78
    :try_start_8
    invoke-virtual {v6}, Ljava/util/zip/GZIPOutputStream;->close()V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_1

    goto :goto_5

    :catchall_1
    move-exception v0

    :try_start_9
    invoke-virtual {v5, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    :goto_5
    throw v5
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_2

    :catchall_2
    move-exception v0

    goto :goto_6

    :catchall_3
    move-exception v0

    move-wide/from16 v25, v6

    :goto_6
    move-object v5, v0

    if-eqz v12, :cond_b

    .line 79
    :try_start_a
    invoke-virtual {v12}, Ljava/io/InputStream;->close()V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_4

    goto :goto_7

    :catchall_4
    move-exception v0

    :try_start_b
    invoke-virtual {v5, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    :cond_b
    :goto_7
    throw v5
    :try_end_b
    .catch Ljava/io/IOException; {:try_start_b .. :try_end_b} :catch_1

    :catch_1
    move-exception v0

    goto :goto_8

    :catch_2
    move-exception v0

    move-wide/from16 v25, v6

    :goto_8
    move-object/from16 v33, v0

    .line 80
    :goto_9
    sget-object v0, Lusp;->a:Lxhg;

    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    move-result-object v27

    const/16 v31, 0x103

    const-string v32, "ApplicationExitInfoCaptureImpl.java"

    .line 81
    const-string v28, "Failed to read ANR trace"

    const-string v29, "com/google/android/libraries/performance/primes/metrics/crash/applicationexit/ApplicationExitInfoCaptureImpl"

    const-string v30, "maybeSetAnrDiagnostic"

    invoke-static/range {v27 .. v33}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    goto/16 :goto_20

    :cond_c
    move-wide/from16 v25, v6

    goto/16 :goto_20

    :cond_d
    move-wide/from16 v25, v6

    .line 82
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const-string v5, "ApplicationExitInfoCaptureImpl.java"

    const/16 v6, 0x1f

    if-lt v0, v6, :cond_2c

    iget-object v0, v2, Luxq;->f:Lactd;

    .line 83
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/Boolean;

    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v0

    if-eqz v0, :cond_2c

    .line 84
    :try_start_c
    invoke-static {v8}, Lqy$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/ApplicationExitInfo;)Ljava/io/InputStream;

    move-result-object v6
    :try_end_c
    .catch Ljava/io/IOException; {:try_start_c .. :try_end_c} :catch_4

    if-nez v6, :cond_e

    :try_start_d
    sget-object v0, Lusp;->a:Lxhg;

    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    move-result-object v0

    .line 85
    check-cast v0, Lxhd;

    const-string v7, "maybeSetNativeCrashInfo"

    const/16 v12, 0xc5

    invoke-interface {v0, v15, v7, v12, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v7, "Native crash tombstone input stream is null"

    invoke-interface {v0, v7}, Lxhd;->t(Ljava/lang/String;)V

    goto/16 :goto_20

    .line 86
    :cond_e
    invoke-static {}, Laawt;->a()Laawt;

    move-result-object v0

    sget-object v7, Labnw;->a:Labnw;

    .line 87
    invoke-static {v7, v6, v0}, Laaxe;->w(Laaxe;Ljava/io/InputStream;Laawt;)Laaxe;

    move-result-object v0

    check-cast v0, Labnw;

    iget-object v7, v2, Luxq;->g:Lactd;

    .line 88
    invoke-interface {v7}, Lactd;->get()Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Ljava/lang/Long;

    invoke-virtual {v7}, Ljava/lang/Long;->longValue()J

    move-result-wide v12

    iget v7, v0, Labnw;->c:I

    iget-object v11, v0, Labnw;->f:Laayf;

    .line 89
    invoke-static {v11}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    move-result-object v11
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_11

    move-object/from16 v34, v3

    .line 90
    :try_start_e
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v3

    invoke-interface {v11, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Labnv;

    if-nez v3, :cond_f

    sget-object v0, Lusp;->a:Lxhg;

    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    move-result-object v0

    .line 91
    check-cast v0, Lxhd;

    const-string v3, "toNativeCrashInfo"

    const/16 v11, 0x170

    invoke-interface {v0, v15, v3, v11, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v3, "Tombstone missing crashed thread %d"

    invoke-interface {v0, v3, v7}, Lxhd;->u(Ljava/lang/String;I)V

    move-object/from16 v37, v1

    move-object/from16 v39, v2

    move-object/from16 v38, v4

    move-object/from16 v32, v5

    move-object/from16 v27, v6

    move-object/from16 v35, v8

    move-object/from16 v36, v10

    const/4 v0, 0x0

    const/4 v5, 0x0

    goto/16 :goto_15

    .line 92
    :cond_f
    sget-object v11, Labba;->a:Labba;

    .line 93
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    move-result-object v11
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_10

    move-object/from16 v32, v5

    :try_start_f
    iget-object v5, v0, Labnw;->d:Labnu;

    if-nez v5, :cond_10

    .line 94
    sget-object v5, Labnu;->a:Labnu;

    :cond_10
    iget v5, v5, Labnu;->b:I

    .line 95
    invoke-virtual {v11}, Laawz;->O()V
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_f

    move-object/from16 v27, v6

    :try_start_10
    iget-object v6, v11, Laawz;->b:Laaxe;

    .line 96
    check-cast v6, Labba;
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_e

    move-object/from16 v35, v8

    :try_start_11
    iget v8, v6, Labba;->b:I

    or-int/lit8 v8, v8, 0x1

    iput v8, v6, Labba;->b:I

    iput v5, v6, Labba;->c:I

    iget-object v5, v0, Labnw;->d:Labnu;

    if-nez v5, :cond_11

    sget-object v5, Labnu;->a:Labnu;

    :cond_11
    iget v5, v5, Labnu;->c:I

    .line 97
    invoke-virtual {v11}, Laawz;->O()V

    iget-object v6, v11, Laawz;->b:Laaxe;

    .line 98
    check-cast v6, Labba;

    iget v8, v6, Labba;->b:I

    or-int/lit8 v8, v8, 0x2

    iput v8, v6, Labba;->b:I

    iput v5, v6, Labba;->d:I

    iget v5, v0, Labnw;->b:I

    invoke-static {v5}, La;->aA(I)I

    move-result v5

    if-nez v5, :cond_12

    move/from16 v5, v24

    :cond_12
    add-int/lit8 v5, v5, -0x2

    if-eqz v5, :cond_17

    move/from16 v6, v24

    if-eq v5, v6, :cond_16

    move/from16 v6, v18

    if-eq v5, v6, :cond_15

    const/4 v6, 0x3

    if-eq v5, v6, :cond_14

    const/4 v6, 0x4

    if-eq v5, v6, :cond_13

    const/4 v5, 0x1

    goto :goto_a

    :cond_13
    const/4 v5, 0x6

    goto :goto_a

    :cond_14
    const/4 v5, 0x5

    goto :goto_a

    :cond_15
    const/4 v5, 0x4

    goto :goto_a

    :cond_16
    const/4 v5, 0x3

    goto :goto_a

    :cond_17
    const/4 v5, 0x2

    .line 99
    :goto_a
    invoke-virtual {v11}, Laawz;->O()V

    iget-object v6, v11, Laawz;->b:Laaxe;

    .line 100
    check-cast v6, Labba;

    add-int/lit8 v5, v5, -0x1

    iput v5, v6, Labba;->f:I

    iget v5, v6, Labba;->b:I

    or-int/lit8 v5, v5, 0x8

    iput v5, v6, Labba;->b:I

    iget-object v5, v0, Labnw;->d:Labnu;

    if-nez v5, :cond_18

    sget-object v6, Labnu;->a:Labnu;

    goto :goto_b

    :cond_18
    move-object v6, v5

    :goto_b
    iget-boolean v6, v6, Labnu;->d:Z

    if-eqz v6, :cond_1a

    if-nez v5, :cond_19

    sget-object v5, Labnu;->a:Labnu;
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_d

    :cond_19
    :try_start_12
    iget-wide v5, v5, Labnu;->e:J

    .line 101
    invoke-virtual {v11}, Laawz;->O()V

    iget-object v8, v11, Laawz;->b:Laaxe;

    .line 102
    check-cast v8, Labba;
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_5

    move-object/from16 v36, v10

    :try_start_13
    iget v10, v8, Labba;->b:I

    const/16 v22, 0x4

    or-int/lit8 v10, v10, 0x4

    iput v10, v8, Labba;->b:I

    iput-wide v5, v8, Labba;->e:J

    goto :goto_c

    :catchall_5
    move-exception v0

    move-object/from16 v36, v10

    goto/16 :goto_16

    :cond_1a
    move-object/from16 v36, v10

    .line 103
    :goto_c
    sget-object v5, Labax;->a:Labax;

    .line 104
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    move-result-object v6

    .line 105
    invoke-virtual {v6}, Laawz;->O()V

    iget-object v8, v6, Laawz;->b:Laaxe;

    .line 106
    check-cast v8, Labax;

    iget v10, v8, Labax;->b:I

    const/16 v18, 0x2

    or-int/lit8 v10, v10, 0x2

    iput v10, v8, Labax;->b:I

    iput v7, v8, Labax;->d:I

    iget-object v8, v3, Labnv;->b:Ljava/lang/String;

    .line 107
    invoke-virtual {v8}, Ljava/lang/String;->isEmpty()Z

    move-result v8

    if-nez v8, :cond_1b

    iget-object v8, v3, Labnv;->b:Ljava/lang/String;

    .line 108
    invoke-virtual {v6}, Laawz;->O()V

    iget-object v10, v6, Laawz;->b:Laaxe;

    .line 109
    check-cast v10, Labax;

    .line 110
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    move-object/from16 v28, v5

    iget v5, v10, Labax;->b:I

    const/16 v24, 0x1

    or-int/lit8 v5, v5, 0x1

    iput v5, v10, Labax;->b:I

    iput-object v8, v10, Labax;->c:Ljava/lang/String;

    goto :goto_d

    :cond_1b
    move-object/from16 v28, v5

    .line 111
    :goto_d
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    move-result-object v5

    check-cast v5, Labax;

    .line 112
    invoke-virtual {v11}, Laawz;->O()V

    iget-object v6, v11, Laawz;->b:Laaxe;

    .line 113
    check-cast v6, Labba;

    .line 114
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v5, v6, Labba;->j:Labax;

    iget v5, v6, Labba;->b:I

    or-int/lit16 v5, v5, 0x80

    iput v5, v6, Labba;->b:I

    iget-object v5, v0, Labnw;->f:Laayf;

    .line 115
    invoke-static {v5}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    move-result-object v5

    .line 116
    invoke-interface {v5}, Ljava/util/Map;->values()Ljava/util/Collection;

    move-result-object v5

    new-instance v6, Lwza;

    const/4 v8, 0x4

    .line 117
    invoke-direct {v6, v8}, Lwza;-><init>(I)V

    new-instance v10, Ljava/util/HashSet;

    .line 118
    invoke-direct {v10}, Ljava/util/HashSet;-><init>()V

    .line 119
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v5

    :goto_e
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    move-result v22
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_c

    if-eqz v22, :cond_20

    :try_start_14
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v22

    move-object/from16 v8, v22

    check-cast v8, Labnv;

    iget-object v8, v8, Labnv;->c:Laaxu;

    .line 120
    invoke-interface {v8}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v8

    :goto_f
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    move-result v22

    if-eqz v22, :cond_1f

    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v22

    move-object/from16 v29, v5

    move-object/from16 v5, v22

    check-cast v5, Labnt;

    move-object/from16 v22, v8

    iget-object v8, v5, Labnt;->e:Ljava/lang/String;

    .line 121
    invoke-virtual {v8}, Ljava/lang/String;->isEmpty()Z

    move-result v8

    if-nez v8, :cond_1d

    .line 122
    invoke-interface {v10}, Ljava/util/Set;->size()I

    move-result v8
    :try_end_14
    .catchall {:try_start_14 .. :try_end_14} :catchall_9

    move-object/from16 v37, v1

    :try_start_15
    iget-object v1, v5, Labnt;->e:Ljava/lang/String;

    .line 123
    invoke-interface {v10, v1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_1e

    .line 124
    sget-object v1, Labay;->a:Labay;

    .line 125
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    move-result-object v1

    move-object/from16 v30, v10

    iget-object v10, v5, Labnt;->e:Ljava/lang/String;

    .line 126
    invoke-virtual {v1}, Laawz;->O()V
    :try_end_15
    .catchall {:try_start_15 .. :try_end_15} :catchall_8

    move-object/from16 v38, v4

    :try_start_16
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 127
    check-cast v4, Labay;

    .line 128
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_16
    .catchall {:try_start_16 .. :try_end_16} :catchall_7

    move-object/from16 v39, v2

    :try_start_17
    iget v2, v4, Labay;->b:I

    const/16 v18, 0x2

    or-int/lit8 v2, v2, 0x2

    iput v2, v4, Labay;->b:I

    iput-object v10, v4, Labay;->d:Ljava/lang/String;

    iget-object v2, v5, Labnt;->d:Ljava/lang/String;

    .line 129
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    move-result v2

    if-nez v2, :cond_1c

    iget-object v2, v5, Labnt;->d:Ljava/lang/String;

    .line 130
    invoke-virtual {v1}, Laawz;->O()V

    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 131
    check-cast v4, Labay;

    .line 132
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v10, v4, Labay;->b:I

    const/16 v24, 0x1

    or-int/lit8 v10, v10, 0x1

    iput v10, v4, Labay;->b:I

    iput-object v2, v4, Labay;->c:Ljava/lang/String;

    :cond_1c
    iget-object v2, v5, Labnt;->e:Ljava/lang/String;

    new-instance v4, Laekn;

    .line 133
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    move-result-object v1

    check-cast v1, Labay;

    invoke-direct {v4, v1, v8}, Laekn;-><init>(Ljava/lang/Object;I)V

    .line 134
    invoke-virtual {v6, v2, v4}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V
    :try_end_17
    .catchall {:try_start_17 .. :try_end_17} :catchall_6

    goto :goto_10

    :catchall_6
    move-exception v0

    goto :goto_12

    :catchall_7
    move-exception v0

    move-object/from16 v39, v2

    goto :goto_12

    :catchall_8
    move-exception v0

    goto :goto_11

    :cond_1d
    move-object/from16 v37, v1

    :cond_1e
    move-object/from16 v39, v2

    move-object/from16 v38, v4

    move-object/from16 v30, v10

    :goto_10
    move-object/from16 v8, v22

    move-object/from16 v5, v29

    move-object/from16 v10, v30

    move-object/from16 v1, v37

    move-object/from16 v4, v38

    move-object/from16 v2, v39

    goto/16 :goto_f

    :cond_1f
    goto/16 :goto_e

    :catchall_9
    move-exception v0

    move-object/from16 v37, v1

    :goto_11
    move-object/from16 v39, v2

    move-object/from16 v38, v4

    :goto_12
    move-object v1, v0

    const/4 v5, 0x0

    goto/16 :goto_1d

    :cond_20
    move-object/from16 v37, v1

    move-object/from16 v39, v2

    move-object/from16 v38, v4

    const/4 v1, 0x1

    .line 135
    :try_start_18
    invoke-virtual {v6, v1}, Lwza;->f(Z)Lwze;

    move-result-object v2

    .line 136
    invoke-virtual {v2}, Lwze;->d()Lwyn;

    move-result-object v1

    check-cast v1, Lwyx;
    :try_end_18
    .catchall {:try_start_18 .. :try_end_18} :catchall_b

    const/4 v5, 0x0

    .line 137
    :try_start_19
    invoke-virtual {v1, v5}, Lwyx;->E(I)Lxfp;

    move-result-object v1

    .line 138
    :goto_13
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v4

    if-eqz v4, :cond_22

    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Laekn;

    .line 139
    iget-object v4, v4, Laekn;->b:Ljava/lang/Object;

    .line 140
    invoke-virtual {v11}, Laawz;->O()V

    iget-object v6, v11, Laawz;->b:Laaxe;

    .line 141
    check-cast v6, Labba;

    .line 142
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget-object v8, v6, Labba;->h:Laaxu;

    .line 143
    invoke-interface {v8}, Laaxu;->c()Z

    move-result v10

    if-nez v10, :cond_21

    .line 144
    invoke-static {v8}, Laaxe;->E(Laaxu;)Laaxu;

    move-result-object v8

    iput-object v8, v6, Labba;->h:Laaxu;

    :cond_21
    iget-object v6, v6, Labba;->h:Laaxu;

    .line 145
    invoke-interface {v6, v4}, Laaxu;->add(Ljava/lang/Object;)Z

    goto :goto_13

    .line 146
    :cond_22
    invoke-static {v3, v2, v12, v13}, Luxq;->a(Labnv;Ljava/util/Map;J)Lwyx;

    move-result-object v1

    .line 147
    invoke-virtual {v11}, Laawz;->O()V

    iget-object v3, v11, Laawz;->b:Laaxe;

    .line 148
    check-cast v3, Labba;

    iget-object v4, v3, Labba;->g:Laaxu;

    .line 149
    invoke-interface {v4}, Laaxu;->c()Z

    move-result v6

    if-nez v6, :cond_23

    .line 150
    invoke-static {v4}, Laaxe;->E(Laaxu;)Laaxu;

    move-result-object v4

    iput-object v4, v3, Labba;->g:Laaxu;

    :cond_23
    iget-object v3, v3, Labba;->g:Laaxu;

    .line 151
    invoke-static {v1, v3}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    iget-object v1, v0, Labnw;->e:Ljava/lang/String;

    .line 152
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    move-result v1

    if-nez v1, :cond_24

    iget-object v1, v0, Labnw;->e:Ljava/lang/String;

    .line 153
    invoke-virtual {v11}, Laawz;->O()V

    iget-object v3, v11, Laawz;->b:Laaxe;

    .line 154
    check-cast v3, Labba;

    .line 155
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v4, v3, Labba;->b:I

    or-int/lit8 v4, v4, 0x40

    iput v4, v3, Labba;->b:I

    iput-object v1, v3, Labba;->i:Ljava/lang/String;

    :cond_24
    iget-object v0, v0, Labnw;->f:Laayf;

    .line 156
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    move-result-object v0

    .line 157
    sget-object v1, Lxan;->b:Ljava/util/Comparator;

    .line 158
    invoke-static {v0, v1}, Lxan;->a(Ljava/util/Map;Ljava/util/Comparator;)Lxan;

    move-result-object v0

    .line 159
    invoke-virtual {v0}, Lxan;->js()Lxaf;

    move-result-object v0

    invoke-virtual {v0}, Lxaf;->k()Lxfo;

    move-result-object v0

    :goto_14
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    move-result v1

    if-eqz v1, :cond_29

    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/util/Map$Entry;

    .line 160
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Ljava/lang/Integer;

    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    move-result v3

    if-eq v3, v7, :cond_28

    .line 161
    invoke-virtual/range {v28 .. v28}, Laaxe;->n()Laawz;

    move-result-object v4

    .line 162
    invoke-virtual {v4}, Laawz;->O()V

    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 163
    check-cast v6, Labax;

    iget v8, v6, Labax;->b:I

    const/16 v18, 0x2

    or-int/lit8 v8, v8, 0x2

    iput v8, v6, Labax;->b:I

    iput v3, v6, Labax;->d:I

    .line 164
    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Labnv;

    iget-object v3, v1, Labnv;->b:Ljava/lang/String;

    .line 165
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    move-result v3

    if-nez v3, :cond_25

    iget-object v3, v1, Labnv;->b:Ljava/lang/String;

    .line 166
    invoke-virtual {v4}, Laawz;->O()V

    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 167
    check-cast v6, Labax;

    .line 168
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v8, v6, Labax;->b:I

    const/16 v24, 0x1

    or-int/lit8 v8, v8, 0x1

    iput v8, v6, Labax;->b:I

    iput-object v3, v6, Labax;->c:Ljava/lang/String;

    .line 169
    :cond_25
    sget-object v3, Labaw;->a:Labaw;

    .line 170
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    move-result-object v3

    .line 171
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    move-result-object v4

    check-cast v4, Labax;

    .line 172
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v6, v3, Laawz;->b:Laaxe;

    .line 173
    check-cast v6, Labaw;

    .line 174
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v4, v6, Labaw;->c:Labax;

    iget v4, v6, Labaw;->b:I

    const/16 v24, 0x1

    or-int/lit8 v4, v4, 0x1

    iput v4, v6, Labaw;->b:I

    .line 175
    invoke-static {v1, v2, v12, v13}, Luxq;->a(Labnv;Ljava/util/Map;J)Lwyx;

    move-result-object v1

    .line 176
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 177
    check-cast v4, Labaw;

    iget-object v6, v4, Labaw;->d:Laaxu;

    .line 178
    invoke-interface {v6}, Laaxu;->c()Z

    move-result v8

    if-nez v8, :cond_26

    .line 179
    invoke-static {v6}, Laaxe;->E(Laaxu;)Laaxu;

    move-result-object v6

    iput-object v6, v4, Labaw;->d:Laaxu;

    :cond_26
    iget-object v4, v4, Labaw;->d:Laaxu;

    .line 180
    invoke-static {v1, v4}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 181
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    move-result-object v1

    check-cast v1, Labaw;

    .line 182
    invoke-virtual {v11}, Laawz;->O()V

    iget-object v3, v11, Laawz;->b:Laaxe;

    .line 183
    check-cast v3, Labba;

    .line 184
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget-object v4, v3, Labba;->k:Laaxu;

    .line 185
    invoke-interface {v4}, Laaxu;->c()Z

    move-result v6

    if-nez v6, :cond_27

    .line 186
    invoke-static {v4}, Laaxe;->E(Laaxu;)Laaxu;

    move-result-object v4

    iput-object v4, v3, Labba;->k:Laaxu;

    :cond_27
    iget-object v3, v3, Labba;->k:Laaxu;

    .line 187
    invoke-interface {v3, v1}, Laaxu;->add(Ljava/lang/Object;)Z

    :cond_28
    goto/16 :goto_14

    .line 188
    :cond_29
    invoke-virtual {v11}, Laawz;->J()Laaxe;

    move-result-object v0

    check-cast v0, Labba;

    :goto_15
    if-eqz v0, :cond_2a

    .line 189
    invoke-virtual {v14}, Laawz;->O()V

    iget-object v1, v14, Laawz;->b:Laaxe;

    .line 190
    check-cast v1, Ladoz;

    .line 191
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v0, v1, Ladoz;->p:Labba;

    iget v0, v1, Ladoz;->b:I

    or-int/lit16 v0, v0, 0x2000

    iput v0, v1, Ladoz;->b:I
    :try_end_19
    .catchall {:try_start_19 .. :try_end_19} :catchall_a

    .line 192
    :cond_2a
    :try_start_1a
    invoke-virtual/range {v27 .. v27}, Ljava/io/InputStream;->close()V
    :try_end_1a
    .catch Ljava/io/IOException; {:try_start_1a .. :try_end_1a} :catch_3

    goto/16 :goto_23

    :catchall_a
    move-exception v0

    goto :goto_1c

    :catchall_b
    move-exception v0

    goto :goto_1b

    :catchall_c
    move-exception v0

    :goto_16
    move-object/from16 v37, v1

    move-object/from16 v39, v2

    move-object/from16 v38, v4

    goto :goto_1b

    :catchall_d
    move-exception v0

    move-object/from16 v37, v1

    move-object/from16 v39, v2

    move-object/from16 v38, v4

    goto :goto_1a

    :catchall_e
    move-exception v0

    move-object/from16 v37, v1

    move-object/from16 v39, v2

    move-object/from16 v38, v4

    goto :goto_19

    :catchall_f
    move-exception v0

    move-object/from16 v37, v1

    move-object/from16 v39, v2

    move-object/from16 v38, v4

    goto :goto_18

    :catchall_10
    move-exception v0

    move-object/from16 v37, v1

    move-object/from16 v39, v2

    goto :goto_17

    :catchall_11
    move-exception v0

    move-object/from16 v37, v1

    move-object/from16 v39, v2

    move-object/from16 v34, v3

    :goto_17
    move-object/from16 v38, v4

    move-object/from16 v32, v5

    :goto_18
    move-object/from16 v27, v6

    :goto_19
    move-object/from16 v35, v8

    :goto_1a
    move-object/from16 v36, v10

    :goto_1b
    const/4 v5, 0x0

    :goto_1c
    move-object v1, v0

    :goto_1d
    if-eqz v27, :cond_2b

    .line 193
    :try_start_1b
    invoke-virtual/range {v27 .. v27}, Ljava/io/InputStream;->close()V
    :try_end_1b
    .catchall {:try_start_1b .. :try_end_1b} :catchall_12

    goto :goto_1e

    :catchall_12
    move-exception v0

    :try_start_1c
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    :cond_2b
    :goto_1e
    throw v1
    :try_end_1c
    .catch Ljava/io/IOException; {:try_start_1c .. :try_end_1c} :catch_3

    :catch_3
    move-exception v0

    goto :goto_1f

    :catch_4
    move-exception v0

    move-object/from16 v37, v1

    move-object/from16 v39, v2

    move-object/from16 v34, v3

    move-object/from16 v38, v4

    move-object/from16 v32, v5

    move-object/from16 v35, v8

    move-object/from16 v36, v10

    const/4 v5, 0x0

    :goto_1f
    move-object/from16 v33, v0

    .line 194
    sget-object v0, Lusp;->a:Lxhg;

    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    move-result-object v27

    const-string v30, "maybeSetNativeCrashInfo"

    const/16 v31, 0xd0

    .line 195
    const-string v28, "Failed to read native crash tombstone"

    const-string v29, "com/google/android/libraries/performance/primes/metrics/crash/applicationexit/ApplicationExitInfoCaptureImpl"

    invoke-static/range {v27 .. v33}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    goto :goto_23

    :cond_2c
    :goto_20
    move-object/from16 v37, v1

    move-object/from16 v39, v2

    move-object/from16 v34, v3

    move-object/from16 v38, v4

    goto :goto_22

    :cond_2d
    :goto_21
    move-object/from16 v37, v1

    move-object/from16 v39, v2

    move-object/from16 v34, v3

    move-object/from16 v38, v4

    move-wide/from16 v25, v6

    :goto_22
    move-object/from16 v35, v8

    move-object/from16 v36, v10

    const/4 v5, 0x0

    .line 196
    :goto_23
    invoke-static/range {v35 .. v35}, Lqy$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/app/ApplicationExitInfo;)I

    move-result v0

    const/16 v1, 0x64

    if-eq v0, v1, :cond_36

    const/16 v1, 0x7d

    if-eq v0, v1, :cond_35

    const/16 v1, 0xc8

    if-eq v0, v1, :cond_34

    const/16 v1, 0xe6

    if-eq v0, v1, :cond_33

    const/16 v1, 0x12c

    if-eq v0, v1, :cond_32

    const/16 v1, 0x145

    if-eq v0, v1, :cond_31

    const/16 v1, 0x15e

    if-eq v0, v1, :cond_30

    const/16 v1, 0x190

    if-eq v0, v1, :cond_2f

    const/16 v1, 0x3e8

    if-eq v0, v1, :cond_2e

    sget-object v1, Lusp;->a:Lxhg;

    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    move-result-object v1

    .line 197
    check-cast v1, Lxhd;

    const-string v2, "toImportanceEnum"

    const/16 v3, 0x14d

    invoke-interface {v1, v15, v2, v3, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v1

    check-cast v1, Lxhd;

    int-to-long v2, v0

    new-instance v0, Luug;

    .line 198
    invoke-direct {v0, v2, v3}, Luug;-><init>(J)V

    const-string v2, "Unknown ApplicationExitInfo Importance: %s"

    .line 199
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    move v12, v5

    goto :goto_24

    :cond_2e
    const/16 v12, 0xa

    goto :goto_24

    :cond_2f
    const/16 v12, 0x9

    goto :goto_24

    :cond_30
    move/from16 v12, v19

    goto :goto_24

    :cond_31
    const/4 v12, 0x4

    goto :goto_24

    :cond_32
    move/from16 v12, v23

    goto :goto_24

    :cond_33
    const/4 v12, 0x6

    goto :goto_24

    :cond_34
    const/4 v12, 0x5

    goto :goto_24

    :cond_35
    const/4 v12, 0x3

    goto :goto_24

    :cond_36
    const/4 v12, 0x2

    :goto_24
    if-eqz v12, :cond_37

    .line 200
    invoke-virtual {v14}, Laawz;->O()V

    iget-object v0, v14, Laawz;->b:Laaxe;

    .line 201
    check-cast v0, Ladoz;

    add-int/lit8 v12, v12, -0x1

    iput v12, v0, Ladoz;->f:I

    iget v1, v0, Ladoz;->b:I

    or-int/lit8 v1, v1, 0x8

    iput v1, v0, Ladoz;->b:I

    :cond_37
    move-object/from16 v1, v39

    iget-object v0, v1, Luxq;->h:Lvbf;

    .line 202
    invoke-static/range {v35 .. v35}, Lqy$$ExternalSyntheticApiModelOutline0;->m$2(Landroid/app/ApplicationExitInfo;)I

    move-result v2

    .line 203
    invoke-static/range {v35 .. v35}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/ApplicationExitInfo;)J

    move-result-wide v3

    invoke-static {v3, v4}, Labak;->b(J)Laazg;

    move-result-object v3

    iget-object v4, v0, Lvbf;->c:Ljava/lang/Object;

    .line 204
    invoke-interface {v4}, Lactd;->get()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ljava/lang/Boolean;

    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v4

    if-nez v4, :cond_38

    sget-object v0, Lwpr;->a:Lwpr;

    .line 205
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    move-result-object v0

    goto/16 :goto_29

    .line 206
    :cond_38
    iget-object v4, v0, Lvbf;->a:Landroid/content/Context;

    new-instance v6, Ljava/io/File;

    .line 207
    invoke-virtual {v4}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    move-result-object v4

    const-string v7, "flight_records"

    invoke-direct {v6, v4, v7}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    iget-object v0, v0, Lvbf;->b:Lmph;

    .line 208
    invoke-interface {v0}, Lmph;->e()Lj$/time/Instant;

    move-result-object v0

    invoke-virtual {v0}, Lj$/time/Instant;->getEpochSecond()J

    move-result-wide v7

    .line 209
    invoke-static {v6, v7, v8}, Lvbf;->a(Ljava/io/File;J)V

    .line 210
    invoke-virtual {v6}, Ljava/io/File;->exists()Z

    move-result v0

    const-string v4, "getFlightRecord"

    const-string v7, "com/google/android/libraries/performance/primes/flightrecorder/FlightRecordReaderImpl"

    const-string v8, "FlightRecordReaderImpl.java"

    if-nez v0, :cond_39

    sget-object v0, Lusp;->a:Lxhg;

    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    move-result-object v0

    .line 211
    check-cast v0, Lxhd;

    const/16 v2, 0x35

    invoke-interface {v0, v7, v4, v2, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v2, "Flight records directory does not exist"

    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    sget-object v0, Lwpr;->a:Lwpr;

    .line 212
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    move-result-object v0

    goto/16 :goto_29

    .line 213
    :cond_39
    new-instance v0, Lute;

    invoke-direct {v0, v2}, Lute;-><init>(I)V

    .line 214
    invoke-virtual {v6, v0}, Ljava/io/File;->listFiles(Ljava/io/FilenameFilter;)[Ljava/io/File;

    move-result-object v6

    if-nez v6, :cond_3a

    sget-object v0, Lusp;->a:Lxhg;

    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    move-result-object v0

    .line 215
    check-cast v0, Lxhd;

    const/16 v3, 0x3d

    invoke-interface {v0, v7, v4, v3, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v3, "Failed to find any valid flight records for process id %d"

    invoke-interface {v0, v3, v2}, Lxhd;->u(Ljava/lang/String;I)V

    sget-object v0, Lwpr;->a:Lwpr;

    .line 216
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    move-result-object v0

    goto/16 :goto_29

    :cond_3a
    move v9, v5

    const/4 v10, 0x0

    const/4 v11, 0x0

    :goto_25
    array-length v0, v6

    if-ge v9, v0, :cond_3e

    .line 217
    aget-object v12, v6, v9

    const/16 v0, 0x5f

    .line 218
    invoke-static {v0}, Lwsg;->b(C)Lwsg;

    move-result-object v0

    invoke-virtual {v12}, Ljava/io/File;->getName()Ljava/lang/String;

    move-result-object v13

    invoke-virtual {v0, v13}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    move-result-object v0

    .line 219
    invoke-interface {v0}, Ljava/util/List;->size()I

    move-result v13

    const/4 v15, 0x2

    if-eq v13, v15, :cond_3b

    sget-object v0, Lusp;->a:Lxhg;

    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    move-result-object v0

    .line 220
    check-cast v0, Lxhd;

    const/16 v13, 0x46

    invoke-interface {v0, v7, v4, v13, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    invoke-virtual {v12}, Ljava/io/File;->getName()Ljava/lang/String;

    move-result-object v12

    const-string v13, "Invalid flight record file name: %s"

    invoke-interface {v0, v13, v12}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    move-object/from16 v19, v6

    goto :goto_26

    :cond_3b
    const/4 v13, 0x1

    .line 221
    :try_start_1d
    invoke-interface {v0, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/String;

    invoke-static {v0}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    move-result-wide v16
    :try_end_1d
    .catch Ljava/lang/NumberFormatException; {:try_start_1d .. :try_end_1d} :catch_5

    move-object/from16 v19, v6

    iget-wide v5, v3, Laazg;->b:J

    cmp-long v0, v16, v5

    if-gtz v0, :cond_3d

    if-eqz v11, :cond_3c

    sub-long v5, v5, v16

    .line 222
    invoke-virtual {v11}, Ljava/lang/Long;->longValue()J

    move-result-wide v20

    cmp-long v0, v5, v20

    if-gez v0, :cond_3d

    :cond_3c
    iget-wide v5, v3, Laazg;->b:J

    sub-long v5, v5, v16

    .line 223
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v11

    move-object v5, v8

    move-object v10, v12

    goto :goto_27

    :cond_3d
    :goto_26
    move-object v5, v8

    goto :goto_27

    :catch_5
    move-exception v0

    move-object/from16 v19, v6

    move-object/from16 v46, v0

    .line 224
    sget-object v0, Lusp;->a:Lxhg;

    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    move-result-object v39

    .line 225
    invoke-virtual {v12}, Ljava/io/File;->getName()Ljava/lang/String;

    move-result-object v41

    const-string v40, "Invalid timestamp in flight record file name: %s"

    const/16 v44, 0x4d

    .line 226
    const-string v42, "com/google/android/libraries/performance/primes/flightrecorder/FlightRecordReaderImpl"

    const-string v43, "getFlightRecord"

    move-object/from16 v45, v8

    invoke-static/range {v39 .. v46}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    move-object/from16 v5, v45

    :goto_27
    add-int/lit8 v9, v9, 0x1

    move-object v8, v5

    move-object/from16 v6, v19

    goto/16 :goto_25

    :cond_3e
    move-object v5, v8

    if-nez v10, :cond_3f

    .line 227
    sget-object v0, Lusp;->a:Lxhg;

    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    move-result-object v0

    .line 228
    check-cast v0, Lxhd;

    const/16 v3, 0x5e

    invoke-interface {v0, v7, v4, v3, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v0

    check-cast v0, Lxhd;

    const-string v3, "Failed to find any valid flight records for process id %d"

    invoke-interface {v0, v3, v2}, Lxhd;->u(Ljava/lang/String;I)V

    sget-object v0, Lwpr;->a:Lwpr;

    .line 229
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    move-result-object v0

    goto :goto_29

    :cond_3f
    :try_start_1e
    new-instance v2, Ljava/io/FileInputStream;

    .line 230
    invoke-direct {v2, v10}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V
    :try_end_1e
    .catch Ljava/io/IOException; {:try_start_1e .. :try_end_1e} :catch_6

    .line 231
    :try_start_1f
    invoke-static {}, Laawt;->a()Laawt;

    move-result-object v0

    sget-object v3, Lutd;->a:Lutd;

    .line 232
    invoke-static {v3, v2, v0}, Laaxe;->w(Laaxe;Ljava/io/InputStream;Laawt;)Laaxe;

    move-result-object v0

    check-cast v0, Lutd;

    .line 233
    invoke-static {v0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    move-result-object v0

    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    move-result-object v0
    :try_end_1f
    .catchall {:try_start_1f .. :try_end_1f} :catchall_13

    .line 234
    :try_start_20
    invoke-virtual {v2}, Ljava/io/FileInputStream;->close()V
    :try_end_20
    .catch Ljava/io/IOException; {:try_start_20 .. :try_end_20} :catch_6

    goto :goto_29

    :catchall_13
    move-exception v0

    move-object v3, v0

    .line 235
    :try_start_21
    invoke-virtual {v2}, Ljava/io/FileInputStream;->close()V
    :try_end_21
    .catchall {:try_start_21 .. :try_end_21} :catchall_14

    goto :goto_28

    :catchall_14
    move-exception v0

    :try_start_22
    invoke-virtual {v3, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    :goto_28
    throw v3
    :try_end_22
    .catch Ljava/io/IOException; {:try_start_22 .. :try_end_22} :catch_6

    :catch_6
    move-exception v0

    move-object/from16 v33, v0

    .line 236
    sget-object v0, Lusp;->a:Lxhg;

    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    move-result-object v27

    const-string v30, "getFlightRecord"

    const/16 v31, 0x67

    .line 237
    const-string v28, "Failed to read FlightRecord from file"

    const-string v29, "com/google/android/libraries/performance/primes/flightrecorder/FlightRecordReaderImpl"

    move-object/from16 v32, v5

    invoke-static/range {v27 .. v33}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    sget-object v0, Lwpr;->a:Lwpr;

    .line 238
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    move-result-object v0

    .line 239
    :goto_29
    new-instance v2, Ltci;

    const/16 v3, 0xe

    invoke-direct {v2, v1, v14, v3}, Ltci;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    sget-object v3, Lyav;->a:Lyav;

    .line 240
    invoke-static {v0, v2, v3}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    move-result-object v0

    move-object/from16 v2, v38

    .line 241
    invoke-virtual {v2, v0}, Lwys;->h(Ljava/lang/Object;)V

    move-object v4, v2

    move-wide/from16 v6, v25

    move-object/from16 v3, v34

    move-object/from16 v10, v36

    const/4 v9, 0x4

    move-object v2, v1

    move-object/from16 v1, v37

    goto/16 :goto_0

    :cond_40
    move-object/from16 v37, v1

    move-object v2, v4

    .line 242
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    move-result-object v0

    invoke-static {v0}, Lxku;->ae(Ljava/lang/Iterable;)Lycb;

    move-result-object v0

    new-instance v1, Lunm;

    const/4 v6, 0x3

    invoke-direct {v1, v6}, Lunm;-><init>(I)V

    sget-object v2, Lyav;->a:Lyav;

    .line 243
    invoke-static {v0, v1, v2}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    move-result-object v0

    new-instance v1, Lubi;

    move-object/from16 v3, v37

    const/16 v4, 0xf

    invoke-direct {v1, v3, v4}, Lubi;-><init>(Ljava/lang/Object;I)V

    .line 244
    invoke-static {v0, v1, v2}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    move-result-object v0

    return-object v0

    :pswitch_data_0
    .packed-switch 0x0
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
