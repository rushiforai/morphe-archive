.class public abstract Llmj;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final s:[Llhz;


# instance fields
.field public final a:Landroid/content/Context;

.field public final b:Landroid/os/Looper;

.field public final c:Llid;

.field public final d:Landroid/os/Handler;

.field public final e:Ljava/lang/Object;

.field public f:Llmf;

.field public final g:Ljava/util/ArrayList;

.field public final h:I

.field public volatile i:Ljava/lang/String;

.field public volatile j:Llqg;

.field public k:Llhx;

.field public volatile l:Llms;

.field public final m:Ljava/util/concurrent/atomic/AtomicInteger;

.field public volatile n:I

.field public o:Llnq;

.field p:Lwsg;

.field public final q:Ladxy;

.field public final r:Ladxy;

.field private volatile t:Ljava/lang/String;

.field private final u:Llng;

.field private final v:Ljava/lang/Object;

.field private w:Landroid/os/IInterface;

.field private x:Lcom/google/android/gms/common/internal/BaseGmsClient$GmsServiceConnection;

.field private y:I

.field private final z:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    new-array v0, v0, [Llhz;

    .line 3
    .line 4
    sput-object v0, Llmj;->s:[Llhz;

    .line 5
    .line 6
    return-void
.end method

.method protected constructor <init>(Landroid/content/Context;Landroid/os/Looper;Llng;Llid;ILadxy;Ladxy;Ljava/lang/String;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Llmj;->t:Ljava/lang/String;

    .line 6
    .line 7
    new-instance v1, Ljava/lang/Object;

    .line 8
    .line 9
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 10
    .line 11
    .line 12
    iput-object v1, p0, Llmj;->v:Ljava/lang/Object;

    .line 13
    .line 14
    new-instance v1, Ljava/lang/Object;

    .line 15
    .line 16
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 17
    .line 18
    .line 19
    iput-object v1, p0, Llmj;->e:Ljava/lang/Object;

    .line 20
    .line 21
    new-instance v1, Ljava/util/ArrayList;

    .line 22
    .line 23
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 24
    .line 25
    .line 26
    iput-object v1, p0, Llmj;->g:Ljava/util/ArrayList;

    .line 27
    .line 28
    const/4 v1, 0x1

    .line 29
    iput v1, p0, Llmj;->y:I

    .line 30
    .line 31
    iput-object v0, p0, Llmj;->k:Llhx;

    .line 32
    .line 33
    iput-object v0, p0, Llmj;->l:Llms;

    .line 34
    .line 35
    new-instance v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 36
    .line 37
    const/4 v1, 0x0

    .line 38
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 39
    .line 40
    .line 41
    iput-object v0, p0, Llmj;->m:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 42
    .line 43
    const/4 v0, -0x1

    .line 44
    iput v0, p0, Llmj;->n:I

    .line 45
    .line 46
    if-eqz p1, :cond_3

    .line 47
    .line 48
    iput-object p1, p0, Llmj;->a:Landroid/content/Context;

    .line 49
    .line 50
    if-eqz p2, :cond_2

    .line 51
    .line 52
    iput-object p2, p0, Llmj;->b:Landroid/os/Looper;

    .line 53
    .line 54
    if-eqz p3, :cond_1

    .line 55
    .line 56
    iput-object p3, p0, Llmj;->u:Llng;

    .line 57
    .line 58
    if-eqz p4, :cond_0

    .line 59
    .line 60
    iput-object p4, p0, Llmj;->c:Llid;

    .line 61
    .line 62
    new-instance p1, Llmd;

    .line 63
    .line 64
    invoke-direct {p1, p0, p2}, Llmd;-><init>(Llmj;Landroid/os/Looper;)V

    .line 65
    .line 66
    .line 67
    iput-object p1, p0, Llmj;->d:Landroid/os/Handler;

    .line 68
    .line 69
    iput p5, p0, Llmj;->h:I

    .line 70
    .line 71
    iput-object p6, p0, Llmj;->r:Ladxy;

    .line 72
    .line 73
    iput-object p7, p0, Llmj;->q:Ladxy;

    .line 74
    .line 75
    iput-object p8, p0, Llmj;->z:Ljava/lang/String;

    .line 76
    .line 77
    return-void

    .line 78
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 79
    .line 80
    const-string p1, "API availability must not be null"

    .line 81
    .line 82
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    throw p0

    .line 86
    :cond_1
    new-instance p0, Ljava/lang/NullPointerException;

    .line 87
    .line 88
    const-string p1, "Supervisor must not be null"

    .line 89
    .line 90
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    throw p0

    .line 94
    :cond_2
    new-instance p0, Ljava/lang/NullPointerException;

    .line 95
    .line 96
    const-string p1, "Looper must not be null"

    .line 97
    .line 98
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 99
    .line 100
    .line 101
    throw p0

    .line 102
    :cond_3
    new-instance p0, Ljava/lang/NullPointerException;

    .line 103
    .line 104
    const-string p1, "Context must not be null"

    .line 105
    .line 106
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 107
    .line 108
    .line 109
    throw p0
.end method


# virtual methods
.method public A()V
    .locals 5

    .line 1
    iget-object v0, p0, Llmj;->d:Landroid/os/Handler;

    .line 2
    .line 3
    instance-of v1, v0, Llmd;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    invoke-virtual {v0, v2}, Landroid/os/Handler;->removeCallbacksAndMessages(Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    :cond_0
    iget-object v0, p0, Llmj;->m:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 12
    .line 13
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 14
    .line 15
    .line 16
    iget-object v0, p0, Llmj;->g:Ljava/util/ArrayList;

    .line 17
    .line 18
    monitor-enter v0

    .line 19
    :try_start_0
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    const/4 v3, 0x0

    .line 24
    :goto_0
    if-ge v3, v1, :cond_1

    .line 25
    .line 26
    invoke-virtual {v0, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v4

    .line 30
    check-cast v4, Llme;

    .line 31
    .line 32
    invoke-virtual {v4}, Llme;->d()V

    .line 33
    .line 34
    .line 35
    add-int/lit8 v3, v3, 0x1

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_1
    invoke-virtual {v0}, Ljava/util/ArrayList;->clear()V

    .line 39
    .line 40
    .line 41
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 42
    iget-object v1, p0, Llmj;->e:Ljava/lang/Object;

    .line 43
    .line 44
    monitor-enter v1

    .line 45
    :try_start_1
    iput-object v2, p0, Llmj;->o:Llnq;

    .line 46
    .line 47
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 48
    const/4 v0, -0x1

    .line 49
    const/4 v1, 0x1

    .line 50
    invoke-virtual {p0, v1, v2, v0}, Llmj;->F(ILandroid/os/IInterface;I)Z

    .line 51
    .line 52
    .line 53
    return-void

    .line 54
    :goto_1
    :try_start_2
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 55
    throw p0

    .line 56
    :catchall_0
    move-exception p0

    .line 57
    goto :goto_1

    .line 58
    :goto_2
    :try_start_3
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 59
    throw p0

    .line 60
    :catchall_1
    move-exception p0

    .line 61
    goto :goto_2
.end method

.method protected final B(ILandroid/os/IBinder;Landroid/os/Bundle;I)V
    .locals 6

    .line 1
    new-instance v0, Llmh;

    .line 2
    .line 3
    move-object v1, p0

    .line 4
    move v2, p1

    .line 5
    move-object v3, p2

    .line 6
    move-object v4, p3

    .line 7
    move v5, p4

    .line 8
    invoke-direct/range {v0 .. v5}, Llmh;-><init>(Llmj;ILandroid/os/IBinder;Landroid/os/Bundle;I)V

    .line 9
    .line 10
    .line 11
    iget-object p0, v1, Llmj;->d:Landroid/os/Handler;

    .line 12
    .line 13
    const/4 p1, 0x1

    .line 14
    const/4 p2, -0x1

    .line 15
    invoke-virtual {p0, p1, v5, p2, v0}, Landroid/os/Handler;->obtainMessage(IIILjava/lang/Object;)Landroid/os/Message;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    invoke-virtual {p0, p1}, Landroid/os/Handler;->sendMessage(Landroid/os/Message;)Z

    .line 20
    .line 21
    .line 22
    return-void
.end method

.method public final C(ILandroid/os/Bundle;I)V
    .locals 1

    .line 1
    new-instance v0, Llmi;

    .line 2
    .line 3
    invoke-direct {v0, p0, p1, p2, p3}, Llmi;-><init>(Llmj;ILandroid/os/Bundle;I)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Llmj;->d:Landroid/os/Handler;

    .line 7
    .line 8
    const/4 p1, 0x7

    .line 9
    const/4 p2, -0x1

    .line 10
    invoke-virtual {p0, p1, p3, p2, v0}, Landroid/os/Handler;->obtainMessage(IIILjava/lang/Object;)Landroid/os/Message;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    invoke-virtual {p0, p1}, Landroid/os/Handler;->sendMessage(Landroid/os/Message;)Z

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final D(IILandroid/os/IInterface;I)Z
    .locals 2

    .line 1
    iget-object v0, p0, Llmj;->v:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget v1, p0, Llmj;->y:I

    .line 5
    .line 6
    if-eq v1, p1, :cond_0

    .line 7
    .line 8
    monitor-exit v0

    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-virtual {p0, p2, p3, p4}, Llmj;->F(ILandroid/os/IInterface;I)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    monitor-exit v0

    .line 16
    :goto_0
    return p0

    .line 17
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    throw p0

    .line 19
    :catchall_0
    move-exception p0

    .line 20
    goto :goto_1
.end method

.method public final E()Z
    .locals 0

    .line 1
    iget-object p0, p0, Llmj;->l:Llms;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final F(ILandroid/os/IInterface;I)Z
    .locals 10

    .line 1
    const-string v0, "unable to connect to service: "

    .line 2
    .line 3
    const-string v1, "Calling connect() while still connected, missing disconnect() for "

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    const/4 v4, 0x4

    .line 8
    if-eq p1, v4, :cond_0

    .line 9
    .line 10
    move v5, v2

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    move v5, v3

    .line 13
    :goto_0
    if-nez p2, :cond_1

    .line 14
    .line 15
    move v6, v2

    .line 16
    goto :goto_1

    .line 17
    :cond_1
    move v6, v3

    .line 18
    :goto_1
    if-ne v5, v6, :cond_d

    .line 19
    .line 20
    iget-object v5, p0, Llmj;->v:Ljava/lang/Object;

    .line 21
    .line 22
    monitor-enter v5

    .line 23
    const/4 v6, -0x1

    .line 24
    if-eq p3, v6, :cond_2

    .line 25
    .line 26
    :try_start_0
    iget-object v7, p0, Llmj;->m:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 27
    .line 28
    invoke-virtual {v7}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 29
    .line 30
    .line 31
    move-result v7

    .line 32
    if-eq p3, v7, :cond_2

    .line 33
    .line 34
    monitor-exit v5

    .line 35
    return v2

    .line 36
    :cond_2
    const/4 p3, 0x2

    .line 37
    if-ne p1, p3, :cond_3

    .line 38
    .line 39
    iput v6, p0, Llmj;->n:I

    .line 40
    .line 41
    move p1, p3

    .line 42
    :cond_3
    iput p1, p0, Llmj;->y:I

    .line 43
    .line 44
    iput-object p2, p0, Llmj;->w:Landroid/os/IInterface;

    .line 45
    .line 46
    const/4 v7, 0x0

    .line 47
    if-eq p1, v3, :cond_b

    .line 48
    .line 49
    const/4 v8, 0x3

    .line 50
    if-eq p1, p3, :cond_5

    .line 51
    .line 52
    if-eq p1, v8, :cond_5

    .line 53
    .line 54
    if-ne p1, v4, :cond_c

    .line 55
    .line 56
    if-eqz p2, :cond_4

    .line 57
    .line 58
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 59
    .line 60
    .line 61
    goto/16 :goto_2

    .line 62
    .line 63
    :cond_4
    new-instance p0, Ljava/lang/NullPointerException;

    .line 64
    .line 65
    const-string p1, "null reference"

    .line 66
    .line 67
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    throw p0

    .line 71
    :cond_5
    iget-object p1, p0, Llmj;->x:Lcom/google/android/gms/common/internal/BaseGmsClient$GmsServiceConnection;

    .line 72
    .line 73
    if-eqz p1, :cond_6

    .line 74
    .line 75
    iget-object p2, p0, Llmj;->p:Lwsg;

    .line 76
    .line 77
    if-eqz p2, :cond_6

    .line 78
    .line 79
    const-string p3, "GmsClient"

    .line 80
    .line 81
    iget-object v4, p2, Lwsg;->d:Ljava/lang/Object;

    .line 82
    .line 83
    iget-object p2, p2, Lwsg;->c:Ljava/lang/Object;

    .line 84
    .line 85
    new-instance v9, Ljava/lang/StringBuilder;

    .line 86
    .line 87
    invoke-direct {v9, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 88
    .line 89
    .line 90
    check-cast v4, Ljava/lang/String;

    .line 91
    .line 92
    invoke-virtual {v9, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 93
    .line 94
    .line 95
    const-string v1, " on "

    .line 96
    .line 97
    invoke-virtual {v9, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 98
    .line 99
    .line 100
    check-cast p2, Ljava/lang/String;

    .line 101
    .line 102
    invoke-virtual {v9, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 103
    .line 104
    .line 105
    invoke-virtual {v9}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 106
    .line 107
    .line 108
    move-result-object p2

    .line 109
    invoke-static {p3, p2}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 110
    .line 111
    .line 112
    iget-object p2, p0, Llmj;->u:Llng;

    .line 113
    .line 114
    iget-object p3, p0, Llmj;->p:Lwsg;

    .line 115
    .line 116
    iget-object v1, p3, Lwsg;->d:Ljava/lang/Object;

    .line 117
    .line 118
    iget-object v4, p3, Lwsg;->c:Ljava/lang/Object;

    .line 119
    .line 120
    iget p3, p3, Lwsg;->b:I

    .line 121
    .line 122
    invoke-virtual {p0}, Llmj;->w()Ljava/lang/String;

    .line 123
    .line 124
    .line 125
    iget-object p3, p0, Llmj;->p:Lwsg;

    .line 126
    .line 127
    iget-boolean p3, p3, Lwsg;->a:Z

    .line 128
    .line 129
    new-instance v4, Llnf;

    .line 130
    .line 131
    check-cast v1, Ljava/lang/String;

    .line 132
    .line 133
    invoke-direct {v4, v1, p3}, Llnf;-><init>(Ljava/lang/String;Z)V

    .line 134
    .line 135
    .line 136
    invoke-virtual {p2, v4, p1}, Llng;->f(Llnf;Landroid/content/ServiceConnection;)V

    .line 137
    .line 138
    .line 139
    iget-object p1, p0, Llmj;->m:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 140
    .line 141
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 142
    .line 143
    .line 144
    :cond_6
    iget p1, p0, Llmj;->y:I

    .line 145
    .line 146
    if-ne p1, v8, :cond_7

    .line 147
    .line 148
    move v2, v3

    .line 149
    :cond_7
    new-instance p1, Lcom/google/android/gms/common/internal/BaseGmsClient$GmsServiceConnection;

    .line 150
    .line 151
    iget-object p2, p0, Llmj;->m:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 152
    .line 153
    invoke-virtual {p2}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 154
    .line 155
    .line 156
    move-result p3

    .line 157
    invoke-direct {p1, p0, p3, v2}, Lcom/google/android/gms/common/internal/BaseGmsClient$GmsServiceConnection;-><init>(Llmj;IZ)V

    .line 158
    .line 159
    .line 160
    iput-object p1, p0, Llmj;->x:Lcom/google/android/gms/common/internal/BaseGmsClient$GmsServiceConnection;

    .line 161
    .line 162
    new-instance p3, Lwsg;

    .line 163
    .line 164
    invoke-virtual {p0}, Llmj;->d()Ljava/lang/String;

    .line 165
    .line 166
    .line 167
    move-result-object v1

    .line 168
    invoke-virtual {p0}, Llmj;->f()Z

    .line 169
    .line 170
    .line 171
    move-result v2

    .line 172
    invoke-direct {p3, v1, v2}, Lwsg;-><init>(Ljava/lang/String;Z)V

    .line 173
    .line 174
    .line 175
    iput-object p3, p0, Llmj;->p:Lwsg;

    .line 176
    .line 177
    iget-boolean v1, p3, Lwsg;->a:Z

    .line 178
    .line 179
    if-eqz v1, :cond_8

    .line 180
    .line 181
    invoke-virtual {p0}, Llmj;->a()I

    .line 182
    .line 183
    .line 184
    move-result v1

    .line 185
    const v2, 0x1110e58

    .line 186
    .line 187
    .line 188
    if-ge v1, v2, :cond_8

    .line 189
    .line 190
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 191
    .line 192
    iget-object p1, p3, Lwsg;->d:Ljava/lang/Object;

    .line 193
    .line 194
    const-string p2, "Internal Error, the minimum apk version of this BaseGmsClient is too low to support dynamic lookup. Start service action: "

    .line 195
    .line 196
    check-cast p1, Ljava/lang/String;

    .line 197
    .line 198
    invoke-virtual {p2, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 199
    .line 200
    .line 201
    move-result-object p1

    .line 202
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 203
    .line 204
    .line 205
    throw p0

    .line 206
    :cond_8
    iget-object v1, p0, Llmj;->u:Llng;

    .line 207
    .line 208
    iget-object v2, p3, Lwsg;->d:Ljava/lang/Object;

    .line 209
    .line 210
    iget-object v4, p3, Lwsg;->c:Ljava/lang/Object;

    .line 211
    .line 212
    iget p3, p3, Lwsg;->b:I

    .line 213
    .line 214
    invoke-virtual {p0}, Llmj;->w()Ljava/lang/String;

    .line 215
    .line 216
    .line 217
    move-result-object p3

    .line 218
    iget-object v4, p0, Llmj;->p:Lwsg;

    .line 219
    .line 220
    iget-boolean v4, v4, Lwsg;->a:Z

    .line 221
    .line 222
    invoke-virtual {p0}, Llmj;->z()Ljava/util/concurrent/Executor;

    .line 223
    .line 224
    .line 225
    move-result-object v8

    .line 226
    new-instance v9, Llnf;

    .line 227
    .line 228
    check-cast v2, Ljava/lang/String;

    .line 229
    .line 230
    invoke-direct {v9, v2, v4}, Llnf;-><init>(Ljava/lang/String;Z)V

    .line 231
    .line 232
    .line 233
    invoke-virtual {v1, v9, p1, p3, v8}, Llng;->c(Llnf;Landroid/content/ServiceConnection;Ljava/lang/String;Ljava/util/concurrent/Executor;)Llhx;

    .line 234
    .line 235
    .line 236
    move-result-object p1

    .line 237
    invoke-virtual {p1}, Llhx;->d()Z

    .line 238
    .line 239
    .line 240
    move-result p3

    .line 241
    if-nez p3, :cond_c

    .line 242
    .line 243
    const-string p3, "GmsClient"

    .line 244
    .line 245
    iget-object v1, p0, Llmj;->p:Lwsg;

    .line 246
    .line 247
    iget-object v2, v1, Lwsg;->d:Ljava/lang/Object;

    .line 248
    .line 249
    iget-object v1, v1, Lwsg;->c:Ljava/lang/Object;

    .line 250
    .line 251
    new-instance v4, Ljava/lang/StringBuilder;

    .line 252
    .line 253
    invoke-direct {v4, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 254
    .line 255
    .line 256
    check-cast v2, Ljava/lang/String;

    .line 257
    .line 258
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 259
    .line 260
    .line 261
    const-string v0, " on "

    .line 262
    .line 263
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 264
    .line 265
    .line 266
    check-cast v1, Ljava/lang/String;

    .line 267
    .line 268
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 269
    .line 270
    .line 271
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 272
    .line 273
    .line 274
    move-result-object v0

    .line 275
    invoke-static {p3, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 276
    .line 277
    .line 278
    iget p3, p1, Llhx;->c:I

    .line 279
    .line 280
    if-ne p3, v6, :cond_9

    .line 281
    .line 282
    const/16 p3, 0x10

    .line 283
    .line 284
    :cond_9
    invoke-virtual {p1}, Llhx;->a()Landroid/app/PendingIntent;

    .line 285
    .line 286
    .line 287
    move-result-object v0

    .line 288
    if-eqz v0, :cond_a

    .line 289
    .line 290
    new-instance v7, Landroid/os/Bundle;

    .line 291
    .line 292
    invoke-direct {v7}, Landroid/os/Bundle;-><init>()V

    .line 293
    .line 294
    .line 295
    const-string v0, "pendingIntent"

    .line 296
    .line 297
    invoke-virtual {p1}, Llhx;->a()Landroid/app/PendingIntent;

    .line 298
    .line 299
    .line 300
    move-result-object p1

    .line 301
    invoke-virtual {v7, v0, p1}, Landroid/os/Bundle;->putParcelable(Ljava/lang/String;Landroid/os/Parcelable;)V

    .line 302
    .line 303
    .line 304
    :cond_a
    invoke-virtual {p2}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 305
    .line 306
    .line 307
    move-result p1

    .line 308
    invoke-virtual {p0, p3, v7, p1}, Llmj;->C(ILandroid/os/Bundle;I)V

    .line 309
    .line 310
    .line 311
    goto :goto_2

    .line 312
    :cond_b
    iget-object p1, p0, Llmj;->x:Lcom/google/android/gms/common/internal/BaseGmsClient$GmsServiceConnection;

    .line 313
    .line 314
    if-eqz p1, :cond_c

    .line 315
    .line 316
    iget-object p2, p0, Llmj;->u:Llng;

    .line 317
    .line 318
    iget-object p3, p0, Llmj;->p:Lwsg;

    .line 319
    .line 320
    iget-object v0, p3, Lwsg;->d:Ljava/lang/Object;

    .line 321
    .line 322
    iget-object v1, p3, Lwsg;->c:Ljava/lang/Object;

    .line 323
    .line 324
    iget p3, p3, Lwsg;->b:I

    .line 325
    .line 326
    invoke-virtual {p0}, Llmj;->w()Ljava/lang/String;

    .line 327
    .line 328
    .line 329
    iget-object p3, p0, Llmj;->p:Lwsg;

    .line 330
    .line 331
    iget-boolean p3, p3, Lwsg;->a:Z

    .line 332
    .line 333
    new-instance v1, Llnf;

    .line 334
    .line 335
    check-cast v0, Ljava/lang/String;

    .line 336
    .line 337
    invoke-direct {v1, v0, p3}, Llnf;-><init>(Ljava/lang/String;Z)V

    .line 338
    .line 339
    .line 340
    invoke-virtual {p2, v1, p1}, Llng;->f(Llnf;Landroid/content/ServiceConnection;)V

    .line 341
    .line 342
    .line 343
    iput-object v7, p0, Llmj;->x:Lcom/google/android/gms/common/internal/BaseGmsClient$GmsServiceConnection;

    .line 344
    .line 345
    :cond_c
    :goto_2
    monitor-exit v5

    .line 346
    move v2, v3

    .line 347
    return v2

    .line 348
    :goto_3
    monitor-exit v5
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 349
    throw p0

    .line 350
    :catchall_0
    move-exception p0

    .line 351
    goto :goto_3

    .line 352
    :cond_d
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 353
    .line 354
    invoke-direct {p0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 355
    .line 356
    .line 357
    throw p0
.end method

.method public G()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public H()[Llhz;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final I()V
    .locals 3

    .line 1
    iget-object v0, p0, Llmj;->m:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-object p0, p0, Llmj;->d:Landroid/os/Handler;

    .line 8
    .line 9
    const/4 v1, 0x6

    .line 10
    const/4 v2, 0x3

    .line 11
    invoke-virtual {p0, v1, v0, v2}, Landroid/os/Handler;->obtainMessage(III)Landroid/os/Message;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {p0, v0}, Landroid/os/Handler;->sendMessage(Landroid/os/Message;)Z

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public a()I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method protected abstract b(Landroid/os/IBinder;)Landroid/os/IInterface;
.end method

.method protected abstract c()Ljava/lang/String;
.end method

.method protected abstract d()Ljava/lang/String;
.end method

.method public e()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method protected f()Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Llmj;->a()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const v0, 0xc9e4920

    .line 6
    .line 7
    .line 8
    if-lt p0, v0, :cond_0

    .line 9
    .line 10
    const/4 p0, 0x1

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    return p0
.end method

.method public g()[Llhz;
    .locals 0

    .line 1
    sget-object p0, Llmj;->s:[Llhz;

    .line 2
    .line 3
    return-object p0
.end method

.method public final h()Ljava/lang/String;
    .locals 1

    .line 1
    invoke-virtual {p0}, Llmj;->m()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Llmj;->p:Lwsg;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lwsg;->c:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p0, Ljava/lang/String;

    .line 14
    .line 15
    return-object p0

    .line 16
    :cond_0
    new-instance p0, Ljava/lang/RuntimeException;

    .line 17
    .line 18
    const-string v0, "Failed to connect when checking package"

    .line 19
    .line 20
    invoke-direct {p0, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    throw p0
.end method

.method public final i()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Llmj;->t:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method

.method public final k(Llmf;)V
    .locals 2

    .line 1
    iput-object p1, p0, Llmj;->f:Llmf;

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    const/4 v0, -0x1

    .line 5
    const/4 v1, 0x2

    .line 6
    invoke-virtual {p0, v1, p1, v0}, Llmj;->F(ILandroid/os/IInterface;I)Z

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final l(Ljava/lang/String;)V
    .locals 0

    .line 1
    iput-object p1, p0, Llmj;->t:Ljava/lang/String;

    .line 2
    .line 3
    invoke-virtual {p0}, Llmj;->A()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final m()Z
    .locals 2

    .line 1
    iget-object v0, p0, Llmj;->v:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget p0, p0, Llmj;->y:I

    .line 5
    .line 6
    const/4 v1, 0x4

    .line 7
    if-ne p0, v1, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    monitor-exit v0

    .line 13
    return p0

    .line 14
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    throw p0

    .line 16
    :catchall_0
    move-exception p0

    .line 17
    goto :goto_1
.end method

.method public final n()Z
    .locals 3

    .line 1
    iget-object v0, p0, Llmj;->v:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget p0, p0, Llmj;->y:I

    .line 5
    .line 6
    const/4 v1, 0x2

    .line 7
    const/4 v2, 0x1

    .line 8
    if-eq p0, v1, :cond_0

    .line 9
    .line 10
    const/4 v1, 0x3

    .line 11
    if-eq p0, v1, :cond_0

    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    :cond_0
    monitor-exit v0

    .line 15
    return v2

    .line 16
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 17
    throw p0

    .line 18
    :catchall_0
    move-exception p0

    .line 19
    goto :goto_0
.end method

.method public o()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final p()[Llhz;
    .locals 0

    .line 1
    iget-object p0, p0, Llmj;->l:Llms;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    return-object p0

    .line 7
    :cond_0
    iget-object p0, p0, Llms;->b:[Llhz;

    .line 8
    .line 9
    return-object p0
.end method

.method public final q(Llnl;Ljava/util/Set;)V
    .locals 19

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    invoke-virtual {v1}, Llmj;->t()Landroid/os/Bundle;

    .line 8
    .line 9
    .line 10
    move-result-object v3

    .line 11
    new-instance v4, Llmz;

    .line 12
    .line 13
    sget v5, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 14
    .line 15
    const/16 v6, 0x1f

    .line 16
    .line 17
    if-ge v5, v6, :cond_0

    .line 18
    .line 19
    iget-object v5, v1, Llmj;->i:Ljava/lang/String;

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    iget-object v5, v1, Llmj;->j:Llqg;

    .line 23
    .line 24
    if-eqz v5, :cond_1

    .line 25
    .line 26
    iget-object v5, v1, Llmj;->j:Llqg;

    .line 27
    .line 28
    iget-object v5, v5, Llqg;->a:Landroid/content/AttributionSource;

    .line 29
    .line 30
    if-nez v5, :cond_2

    .line 31
    .line 32
    :cond_1
    iget-object v5, v1, Llmj;->i:Ljava/lang/String;

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_2
    invoke-static {v5}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/AttributionSource;)Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object v6

    .line 39
    if-nez v6, :cond_3

    .line 40
    .line 41
    iget-object v5, v1, Llmj;->i:Ljava/lang/String;

    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_3
    invoke-static {v5}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/AttributionSource;)Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v5

    .line 48
    :goto_0
    move-object/from16 v18, v5

    .line 49
    .line 50
    iget v6, v1, Llmj;->h:I

    .line 51
    .line 52
    sget v7, Llid;->c:I

    .line 53
    .line 54
    sget-object v10, Llmz;->a:[Lcom/google/android/gms/common/api/Scope;

    .line 55
    .line 56
    new-instance v11, Landroid/os/Bundle;

    .line 57
    .line 58
    invoke-direct {v11}, Landroid/os/Bundle;-><init>()V

    .line 59
    .line 60
    .line 61
    sget-object v13, Llmz;->b:[Llhz;

    .line 62
    .line 63
    const/16 v16, 0x0

    .line 64
    .line 65
    const/16 v17, 0x0

    .line 66
    .line 67
    const/4 v5, 0x6

    .line 68
    const/4 v8, 0x0

    .line 69
    const/4 v9, 0x0

    .line 70
    const/4 v12, 0x0

    .line 71
    const/4 v15, 0x1

    .line 72
    move-object v14, v13

    .line 73
    invoke-direct/range {v4 .. v18}, Llmz;-><init>(IIILjava/lang/String;Landroid/os/IBinder;[Lcom/google/android/gms/common/api/Scope;Landroid/os/Bundle;Landroid/accounts/Account;[Llhz;[Llhz;ZIZLjava/lang/String;)V

    .line 74
    .line 75
    .line 76
    iget-object v5, v1, Llmj;->a:Landroid/content/Context;

    .line 77
    .line 78
    invoke-virtual {v5}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object v5

    .line 82
    iput-object v5, v4, Llmz;->f:Ljava/lang/String;

    .line 83
    .line 84
    iput-object v3, v4, Llmz;->i:Landroid/os/Bundle;

    .line 85
    .line 86
    const/4 v3, 0x0

    .line 87
    if-eqz v2, :cond_4

    .line 88
    .line 89
    new-array v5, v3, [Lcom/google/android/gms/common/api/Scope;

    .line 90
    .line 91
    invoke-interface {v2, v5}, Ljava/util/Collection;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object v2

    .line 95
    check-cast v2, [Lcom/google/android/gms/common/api/Scope;

    .line 96
    .line 97
    iput-object v2, v4, Llmz;->h:[Lcom/google/android/gms/common/api/Scope;

    .line 98
    .line 99
    :cond_4
    invoke-virtual {v1}, Llmj;->o()Z

    .line 100
    .line 101
    .line 102
    move-result v2

    .line 103
    if-eqz v2, :cond_6

    .line 104
    .line 105
    invoke-virtual {v1}, Llmj;->s()Landroid/accounts/Account;

    .line 106
    .line 107
    .line 108
    move-result-object v2

    .line 109
    if-nez v2, :cond_5

    .line 110
    .line 111
    new-instance v2, Landroid/accounts/Account;

    .line 112
    .line 113
    const-string v5, "<<default account>>"

    .line 114
    .line 115
    const-string v6, "com.google"

    .line 116
    .line 117
    invoke-direct {v2, v5, v6}, Landroid/accounts/Account;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 118
    .line 119
    .line 120
    :cond_5
    iput-object v2, v4, Llmz;->j:Landroid/accounts/Account;

    .line 121
    .line 122
    if-eqz v0, :cond_6

    .line 123
    .line 124
    iget-object v0, v0, Lemk;->a:Landroid/os/IBinder;

    .line 125
    .line 126
    iput-object v0, v4, Llmz;->g:Landroid/os/IBinder;

    .line 127
    .line 128
    :cond_6
    invoke-virtual {v1}, Llmj;->H()[Llhz;

    .line 129
    .line 130
    .line 131
    move-result-object v0

    .line 132
    iput-object v0, v4, Llmz;->k:[Llhz;

    .line 133
    .line 134
    invoke-virtual {v1}, Llmj;->g()[Llhz;

    .line 135
    .line 136
    .line 137
    move-result-object v0

    .line 138
    iput-object v0, v4, Llmz;->l:[Llhz;

    .line 139
    .line 140
    invoke-virtual {v1}, Llmj;->e()Z

    .line 141
    .line 142
    .line 143
    move-result v0

    .line 144
    const/4 v2, 0x1

    .line 145
    if-eqz v0, :cond_7

    .line 146
    .line 147
    iput-boolean v2, v4, Llmz;->o:Z

    .line 148
    .line 149
    :cond_7
    :try_start_0
    iget-object v5, v1, Llmj;->e:Ljava/lang/Object;

    .line 150
    .line 151
    monitor-enter v5
    :try_end_0
    .catch Landroid/os/DeadObjectException; {:try_start_0 .. :try_end_0} :catch_3
    .catch Ljava/lang/SecurityException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Landroid/os/RemoteException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 152
    :try_start_1
    iget-object v0, v1, Llmj;->o:Llnq;

    .line 153
    .line 154
    if-eqz v0, :cond_8

    .line 155
    .line 156
    new-instance v6, Llnp;

    .line 157
    .line 158
    iget-object v7, v1, Llmj;->m:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 159
    .line 160
    invoke-virtual {v7}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 161
    .line 162
    .line 163
    move-result v7

    .line 164
    invoke-direct {v6, v1, v7}, Llnp;-><init>(Llmj;I)V

    .line 165
    .line 166
    .line 167
    invoke-static {}, Landroid/os/Parcel;->obtain()Landroid/os/Parcel;

    .line 168
    .line 169
    .line 170
    move-result-object v7

    .line 171
    invoke-static {}, Landroid/os/Parcel;->obtain()Landroid/os/Parcel;

    .line 172
    .line 173
    .line 174
    move-result-object v8
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 175
    :try_start_2
    const-string v9, "com.google.android.gms.common.internal.IGmsServiceBroker"

    .line 176
    .line 177
    invoke-virtual {v7, v9}, Landroid/os/Parcel;->writeInterfaceToken(Ljava/lang/String;)V

    .line 178
    .line 179
    .line 180
    invoke-virtual {v7, v6}, Landroid/os/Parcel;->writeStrongBinder(Landroid/os/IBinder;)V

    .line 181
    .line 182
    .line 183
    invoke-virtual {v7, v2}, Landroid/os/Parcel;->writeInt(I)V

    .line 184
    .line 185
    .line 186
    invoke-static {v4, v7, v3}, Lley;->a(Llmz;Landroid/os/Parcel;I)V

    .line 187
    .line 188
    .line 189
    iget-object v0, v0, Llnq;->a:Landroid/os/IBinder;

    .line 190
    .line 191
    const/16 v2, 0x2e

    .line 192
    .line 193
    invoke-interface {v0, v2, v7, v8, v3}, Landroid/os/IBinder;->transact(ILandroid/os/Parcel;Landroid/os/Parcel;I)Z

    .line 194
    .line 195
    .line 196
    invoke-virtual {v8}, Landroid/os/Parcel;->readException()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 197
    .line 198
    .line 199
    :try_start_3
    invoke-virtual {v8}, Landroid/os/Parcel;->recycle()V

    .line 200
    .line 201
    .line 202
    invoke-virtual {v7}, Landroid/os/Parcel;->recycle()V

    .line 203
    .line 204
    .line 205
    goto :goto_1

    .line 206
    :catchall_0
    move-exception v0

    .line 207
    invoke-virtual {v8}, Landroid/os/Parcel;->recycle()V

    .line 208
    .line 209
    .line 210
    invoke-virtual {v7}, Landroid/os/Parcel;->recycle()V

    .line 211
    .line 212
    .line 213
    throw v0

    .line 214
    :cond_8
    const-string v0, "GmsClient"

    .line 215
    .line 216
    const-string v2, "mServiceBroker is null, client disconnected"

    .line 217
    .line 218
    invoke-static {v0, v2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 219
    .line 220
    .line 221
    :goto_1
    monitor-exit v5

    .line 222
    goto :goto_4

    .line 223
    :goto_2
    monitor-exit v5
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 224
    :try_start_4
    throw v0
    :try_end_4
    .catch Landroid/os/DeadObjectException; {:try_start_4 .. :try_end_4} :catch_3
    .catch Ljava/lang/SecurityException; {:try_start_4 .. :try_end_4} :catch_2
    .catch Landroid/os/RemoteException; {:try_start_4 .. :try_end_4} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_0

    .line 225
    :catchall_1
    move-exception v0

    .line 226
    goto :goto_2

    .line 227
    :catch_0
    move-exception v0

    .line 228
    goto :goto_3

    .line 229
    :catch_1
    move-exception v0

    .line 230
    :goto_3
    const-string v2, "GmsClient"

    .line 231
    .line 232
    const-string v3, "IGmsServiceBroker.getService failed"

    .line 233
    .line 234
    invoke-static {v2, v3, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 235
    .line 236
    .line 237
    iget-object v0, v1, Llmj;->m:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 238
    .line 239
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 240
    .line 241
    .line 242
    move-result v0

    .line 243
    const/16 v2, 0x8

    .line 244
    .line 245
    const/4 v3, 0x0

    .line 246
    invoke-virtual {v1, v2, v3, v3, v0}, Llmj;->B(ILandroid/os/IBinder;Landroid/os/Bundle;I)V

    .line 247
    .line 248
    .line 249
    goto :goto_4

    .line 250
    :catch_2
    move-exception v0

    .line 251
    throw v0

    .line 252
    :catch_3
    move-exception v0

    .line 253
    const-string v2, "GmsClient"

    .line 254
    .line 255
    const-string v3, "IGmsServiceBroker.getService failed"

    .line 256
    .line 257
    invoke-static {v2, v3, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 258
    .line 259
    .line 260
    invoke-virtual {v1}, Llmj;->I()V

    .line 261
    .line 262
    .line 263
    :goto_4
    return-void
.end method

.method public final r(Lacjv;)V
    .locals 1

    .line 1
    new-instance p0, Llkx;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-direct {p0, p1, v0}, Llkx;-><init>(Lacjv;I)V

    .line 5
    .line 6
    .line 7
    iget-object p1, p1, Lacjv;->a:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast p1, Llky;

    .line 10
    .line 11
    iget-object p1, p1, Llky;->l:Llld;

    .line 12
    .line 13
    iget-object p1, p1, Llld;->q:Landroid/os/Handler;

    .line 14
    .line 15
    invoke-virtual {p1, p0}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public s()Landroid/accounts/Account;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method protected t()Landroid/os/Bundle;
    .locals 0

    .line 1
    new-instance p0, Landroid/os/Bundle;

    .line 2
    .line 3
    invoke-direct {p0}, Landroid/os/Bundle;-><init>()V

    .line 4
    .line 5
    .line 6
    return-object p0
.end method

.method public final u()Landroid/os/IInterface;
    .locals 3

    .line 1
    iget-object v0, p0, Llmj;->v:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget v1, p0, Llmj;->y:I

    .line 5
    .line 6
    const/4 v2, 0x5

    .line 7
    if-eq v1, v2, :cond_2

    .line 8
    .line 9
    invoke-virtual {p0}, Llmj;->m()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-eqz v1, :cond_1

    .line 14
    .line 15
    iget-object p0, p0, Llmj;->w:Landroid/os/IInterface;

    .line 16
    .line 17
    const-string v1, "Client is connected but service is null"

    .line 18
    .line 19
    if-eqz p0, :cond_0

    .line 20
    .line 21
    monitor-exit v0

    .line 22
    return-object p0

    .line 23
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 24
    .line 25
    invoke-direct {p0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    throw p0

    .line 29
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 30
    .line 31
    const-string v1, "Not connected. Call connect() and wait for onConnected() to be called."

    .line 32
    .line 33
    invoke-direct {p0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    throw p0

    .line 37
    :cond_2
    new-instance p0, Landroid/os/DeadObjectException;

    .line 38
    .line 39
    invoke-direct {p0}, Landroid/os/DeadObjectException;-><init>()V

    .line 40
    .line 41
    .line 42
    throw p0

    .line 43
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 44
    throw p0

    .line 45
    :catchall_0
    move-exception p0

    .line 46
    goto :goto_0
.end method

.method public final v()Llmu;
    .locals 0

    .line 1
    iget-object p0, p0, Llmj;->l:Llms;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    iget-object p0, p0, Llms;->e:Llmu;

    .line 8
    .line 9
    :goto_0
    return-object p0
.end method

.method protected final w()Ljava/lang/String;
    .locals 1

    .line 1
    iget-object v0, p0, Llmj;->z:Ljava/lang/String;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Llmj;->a:Landroid/content/Context;

    .line 6
    .line 7
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-virtual {p0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    :cond_0
    return-object v0
.end method

.method public final x()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Llmj;->l:Llms;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    iget-object p0, p0, Llms;->f:Ljava/lang/String;

    .line 8
    .line 9
    :goto_0
    return-object p0
.end method

.method protected y()Ljava/util/Set;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method protected z()Ljava/util/concurrent/Executor;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method
