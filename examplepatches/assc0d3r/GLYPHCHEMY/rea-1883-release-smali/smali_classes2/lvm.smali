.class public final Llvm;
.super Leml;
.source "PG"

# interfaces
.implements Llvn;


# instance fields
.field public final a:Ljava/lang/String;

.field private final b:Llxz;

.field private final c:Lwsp;

.field private final d:Ljava/lang/Object;

.field private e:Z

.field private final f:Ljava/util/List;

.field private final g:Lacjv;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 31
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>(Ljava/lang/String;Llxz;Lwsp;Ljava/lang/Object;Ljava/util/List;Lacjv;)V
    .locals 1

    .line 1
    const-string v0, "com.google.android.gms.learning.dynamite.proxy.IExampleStoreChunkingIterator"

    .line 2
    .line 3
    invoke-direct {p0, v0}, Leml;-><init>(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-boolean v0, p0, Llvm;->e:Z

    .line 8
    .line 9
    iput-object p1, p0, Llvm;->a:Ljava/lang/String;

    .line 10
    .line 11
    iput-object p2, p0, Llvm;->b:Llxz;

    .line 12
    .line 13
    iput-object p3, p0, Llvm;->c:Lwsp;

    .line 14
    .line 15
    iput-object p4, p0, Llvm;->d:Ljava/lang/Object;

    .line 16
    .line 17
    iput-object p5, p0, Llvm;->f:Ljava/util/List;

    .line 18
    .line 19
    iput-object p6, p0, Llvm;->g:Lacjv;

    .line 20
    .line 21
    monitor-enter p4

    .line 22
    :try_start_0
    invoke-interface {p5, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    monitor-exit p4

    .line 26
    return-void

    .line 27
    :goto_0
    monitor-exit p4
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 28
    throw p0

    .line 29
    :catchall_0
    move-exception p0

    .line 30
    goto :goto_0
.end method


# virtual methods
.method protected final B(ILandroid/os/Parcel;Landroid/os/Parcel;)Z
    .locals 1

    .line 1
    const/4 p3, 0x2

    .line 2
    const/4 v0, 0x0

    .line 3
    if-eq p1, p3, :cond_3

    .line 4
    .line 5
    const/4 p3, 0x3

    .line 6
    if-eq p1, p3, :cond_0

    .line 7
    .line 8
    const/4 p0, 0x0

    .line 9
    goto :goto_3

    .line 10
    :cond_0
    invoke-virtual {p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    if-eqz p1, :cond_2

    .line 15
    .line 16
    const-string p3, "com.google.android.gms.common.api.internal.IStatusCallback"

    .line 17
    .line 18
    invoke-interface {p1, p3}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 19
    .line 20
    .line 21
    move-result-object p3

    .line 22
    instance-of v0, p3, Llli;

    .line 23
    .line 24
    if-eqz v0, :cond_1

    .line 25
    .line 26
    move-object v0, p3

    .line 27
    check-cast v0, Llli;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_1
    new-instance v0, Lllg;

    .line 31
    .line 32
    invoke-direct {v0, p1}, Lllg;-><init>(Landroid/os/IBinder;)V

    .line 33
    .line 34
    .line 35
    :cond_2
    :goto_0
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {p0, v0}, Llvm;->e(Llli;)V

    .line 39
    .line 40
    .line 41
    goto :goto_2

    .line 42
    :cond_3
    invoke-virtual {p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    if-eqz p1, :cond_5

    .line 47
    .line 48
    const-string p3, "com.google.android.gms.learning.dynamite.proxy.IExampleStoreChunkingIteratorCallback"

    .line 49
    .line 50
    invoke-interface {p1, p3}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 51
    .line 52
    .line 53
    move-result-object p3

    .line 54
    instance-of v0, p3, Llvq;

    .line 55
    .line 56
    if-eqz v0, :cond_4

    .line 57
    .line 58
    move-object v0, p3

    .line 59
    check-cast v0, Llvq;

    .line 60
    .line 61
    goto :goto_1

    .line 62
    :cond_4
    new-instance v0, Llvo;

    .line 63
    .line 64
    invoke-direct {v0, p1}, Llvo;-><init>(Landroid/os/IBinder;)V

    .line 65
    .line 66
    .line 67
    :cond_5
    :goto_1
    invoke-virtual {p2}, Landroid/os/Parcel;->readInt()I

    .line 68
    .line 69
    .line 70
    move-result p1

    .line 71
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {p0, v0, p1}, Llvm;->f(Llvq;I)V

    .line 75
    .line 76
    .line 77
    :goto_2
    const/4 p0, 0x1

    .line 78
    :goto_3
    return p0
.end method

.method public final b()V
    .locals 2

    .line 1
    new-instance v0, Ljuo;

    .line 2
    .line 3
    const/16 v1, 0xb

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljuo;-><init>(I)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0, v0}, Llvm;->c(Ljava/lang/Runnable;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final c(Ljava/lang/Runnable;)V
    .locals 5

    .line 1
    iget-object v0, p0, Llvm;->d:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-boolean v1, p0, Llvm;->e:Z

    .line 5
    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 9
    .line 10
    .line 11
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 12
    goto :goto_2

    .line 13
    :cond_0
    const/4 v1, 0x1

    .line 14
    :try_start_1
    iget-object v2, p0, Llvm;->b:Llxz;

    .line 15
    .line 16
    invoke-interface {v2}, Llxz;->b()V
    :try_end_1
    .catch Landroid/os/RemoteException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 17
    .line 18
    .line 19
    goto :goto_1

    .line 20
    :catch_0
    move-exception v2

    .line 21
    goto :goto_0

    .line 22
    :catch_1
    move-exception v2

    .line 23
    :goto_0
    :try_start_2
    const-string v3, "ExmplStrChkngIterator"

    .line 24
    .line 25
    const-string v4, "Failed to call close() on app\'s iterator"

    .line 26
    .line 27
    invoke-static {v3, v4, v2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 28
    .line 29
    .line 30
    instance-of v2, v2, Ljava/lang/RuntimeException;

    .line 31
    .line 32
    if-eqz v2, :cond_1

    .line 33
    .line 34
    iget-object v2, p0, Llvm;->g:Lacjv;

    .line 35
    .line 36
    sget-object v3, Lufj;->bH:Lufj;

    .line 37
    .line 38
    iget-object v4, p0, Llvm;->a:Ljava/lang/String;

    .line 39
    .line 40
    invoke-virtual {v2, v3, v4}, Lacjv;->U(Lufj;Ljava/lang/String;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 41
    .line 42
    .line 43
    :cond_1
    :goto_1
    :try_start_3
    iget-object v2, p0, Llvm;->f:Ljava/util/List;

    .line 44
    .line 45
    invoke-interface {v2, p0}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    iput-boolean v1, p0, Llvm;->e:Z

    .line 49
    .line 50
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 51
    .line 52
    .line 53
    monitor-exit v0

    .line 54
    :goto_2
    return-void

    .line 55
    :catchall_0
    move-exception v2

    .line 56
    iget-object v3, p0, Llvm;->f:Ljava/util/List;

    .line 57
    .line 58
    invoke-interface {v3, p0}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 59
    .line 60
    .line 61
    iput-boolean v1, p0, Llvm;->e:Z

    .line 62
    .line 63
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 64
    .line 65
    .line 66
    throw v2

    .line 67
    :goto_3
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 68
    throw p0

    .line 69
    :catchall_1
    move-exception p0

    .line 70
    goto :goto_3
.end method

.method public final e(Llli;)V
    .locals 2

    .line 1
    new-instance v0, Llkx;

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    invoke-direct {v0, p1, v1}, Llkx;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0, v0}, Llvm;->c(Ljava/lang/Runnable;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final f(Llvq;I)V
    .locals 16

    .line 1
    move-object/from16 v3, p0

    .line 2
    .line 3
    iget-object v4, v3, Llvm;->c:Lwsp;

    .line 4
    .line 5
    invoke-virtual {v4}, Lwsp;->a()J

    .line 6
    .line 7
    .line 8
    move-result-wide v5

    .line 9
    iget-object v7, v3, Llvm;->d:Ljava/lang/Object;

    .line 10
    .line 11
    monitor-enter v7

    .line 12
    :try_start_0
    iget-boolean v0, v3, Llvm;->e:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 13
    .line 14
    const/16 v8, 0x8

    .line 15
    .line 16
    const/4 v9, 0x0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    :try_start_1
    const-string v0, "ExmplStrChkngIterator"

    .line 20
    .line 21
    const-string v1, "next() called after close()"

    .line 22
    .line 23
    invoke-static {v0, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 24
    .line 25
    .line 26
    new-instance v11, Lcom/google/android/gms/common/api/Status;

    .line 27
    .line 28
    const-string v0, "next() called after close()"

    .line 29
    .line 30
    invoke-direct {v11, v8, v0, v9, v9}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 31
    .line 32
    .line 33
    iget-object v0, v3, Llvm;->c:Lwsp;

    .line 34
    .line 35
    invoke-virtual {v0}, Lwsp;->a()J

    .line 36
    .line 37
    .line 38
    move-result-wide v0

    .line 39
    sub-long v14, v0, v5

    .line 40
    .line 41
    const-wide/16 v12, 0x0

    .line 42
    .line 43
    move-object/from16 v10, p1

    .line 44
    .line 45
    invoke-interface/range {v10 .. v15}, Llvq;->f(Lcom/google/android/gms/common/api/Status;JJ)V
    :try_end_1
    .catch Landroid/os/RemoteException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :catch_0
    move-exception v0

    .line 50
    :try_start_2
    const-string v1, "ExmplStrChkngIterator"

    .line 51
    .line 52
    const-string v2, "Failed to call onIteratorNextFailure on AIDL callback"

    .line 53
    .line 54
    invoke-static {v1, v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 55
    .line 56
    .line 57
    :goto_0
    monitor-exit v7
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 58
    goto :goto_4

    .line 59
    :cond_0
    :try_start_3
    new-instance v0, Llvk;

    .line 60
    .line 61
    move-object/from16 v1, p1

    .line 62
    .line 63
    move/from16 v2, p2

    .line 64
    .line 65
    invoke-direct/range {v0 .. v6}, Llvk;-><init>(Llvq;ILlvm;Lwsp;J)V

    .line 66
    .line 67
    .line 68
    iget-object v1, v3, Llvm;->b:Llxz;

    .line 69
    .line 70
    invoke-interface {v1, v0}, Llxz;->c(Llxw;)V
    :try_end_3
    .catch Landroid/os/RemoteException; {:try_start_3 .. :try_end_3} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_1
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 71
    .line 72
    .line 73
    goto :goto_3

    .line 74
    :catch_1
    move-exception v0

    .line 75
    goto :goto_1

    .line 76
    :catch_2
    move-exception v0

    .line 77
    :goto_1
    :try_start_4
    const-string v1, "ExmplStrChkngIterator"

    .line 78
    .line 79
    const-string v2, "Failed to call next() on app\'s iterator"

    .line 80
    .line 81
    invoke-static {v1, v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 82
    .line 83
    .line 84
    instance-of v1, v0, Ljava/lang/RuntimeException;

    .line 85
    .line 86
    if-eqz v1, :cond_1

    .line 87
    .line 88
    iget-object v1, v3, Llvm;->g:Lacjv;

    .line 89
    .line 90
    sget-object v2, Lufj;->bB:Lufj;

    .line 91
    .line 92
    iget-object v4, v3, Llvm;->a:Ljava/lang/String;

    .line 93
    .line 94
    invoke-virtual {v1, v2, v4}, Lacjv;->U(Lufj;Ljava/lang/String;)V

    .line 95
    .line 96
    .line 97
    :cond_1
    new-instance v11, Lcom/google/android/gms/common/api/Status;

    .line 98
    .line 99
    instance-of v1, v0, Landroid/os/RemoteException;

    .line 100
    .line 101
    const/4 v2, 0x1

    .line 102
    if-eq v2, v1, :cond_2

    .line 103
    .line 104
    const/16 v8, 0xa

    .line 105
    .line 106
    :cond_2
    invoke-static {v0}, Lwsn;->a(Ljava/lang/Throwable;)Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    invoke-direct {v11, v8, v0, v9, v9}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 111
    .line 112
    .line 113
    :try_start_5
    iget-object v0, v3, Llvm;->c:Lwsp;

    .line 114
    .line 115
    invoke-virtual {v0}, Lwsp;->a()J

    .line 116
    .line 117
    .line 118
    move-result-wide v0

    .line 119
    sub-long v14, v0, v5

    .line 120
    .line 121
    const-wide/16 v12, 0x0

    .line 122
    .line 123
    move-object/from16 v10, p1

    .line 124
    .line 125
    invoke-interface/range {v10 .. v15}, Llvq;->f(Lcom/google/android/gms/common/api/Status;JJ)V
    :try_end_5
    .catch Landroid/os/RemoteException; {:try_start_5 .. :try_end_5} :catch_3
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 126
    .line 127
    .line 128
    goto :goto_2

    .line 129
    :catch_3
    move-exception v0

    .line 130
    :try_start_6
    const-string v1, "ExmplStrChkngIterator"

    .line 131
    .line 132
    const-string v2, "Failed to call onIteratorNextFailure on AIDL callback"

    .line 133
    .line 134
    invoke-static {v1, v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 135
    .line 136
    .line 137
    :goto_2
    invoke-virtual {v3}, Llvm;->b()V

    .line 138
    .line 139
    .line 140
    :goto_3
    monitor-exit v7

    .line 141
    :goto_4
    return-void

    .line 142
    :goto_5
    monitor-exit v7
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 143
    throw v0

    .line 144
    :catchall_0
    move-exception v0

    .line 145
    goto :goto_5
.end method
