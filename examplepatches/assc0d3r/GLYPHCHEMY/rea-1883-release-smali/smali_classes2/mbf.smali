.class public final Lmbf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/io/Closeable;


# instance fields
.field public final a:Landroid/content/Context;

.field public final b:Llty;

.field public final c:Luey;

.field public final d:Llug;

.field public final e:Ljava/lang/String;

.field public final f:Ljava/lang/String;

.field public final g:Lxxl;

.field public final h:Lmba;

.field public final i:J

.field public j:Z

.field public k:Z

.field public l:Laawg;

.field public final m:Lmbc;

.field public n:I

.field public final o:Laalt;

.field public p:Lnyp;

.field private final q:Laavs;

.field private r:Lmbe;

.field private final s:Ljava/lang/String;

.field private final t:Lzrj;

.field private final u:Lj$/util/Optional;


# direct methods
.method public constructor <init>(Landroid/content/Context;Llty;Llug;Ljava/lang/String;Ljava/lang/String;Laavs;Laawg;Lxxl;Lmba;Ljava/lang/String;Lzrj;Lj$/util/Optional;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Lmbc;

    invoke-direct {v0, p0}, Lmbc;-><init>(Lmbf;)V

    iput-object v0, p0, Lmbf;->m:Lmbc;

    iput-object p1, p0, Lmbf;->a:Landroid/content/Context;

    iput-object p2, p0, Lmbf;->b:Llty;

    iput-object p3, p0, Lmbf;->d:Llug;

    iput-object p4, p0, Lmbf;->e:Ljava/lang/String;

    iput-object p5, p0, Lmbf;->f:Ljava/lang/String;

    iput-object p6, p0, Lmbf;->q:Laavs;

    iput-object p7, p0, Lmbf;->l:Laawg;

    new-instance p1, Lues;

    const-string p6, "InAppExampleIterator"

    invoke-direct {p1, p6}, Lues;-><init>(Ljava/lang/String;)V

    iput-object p1, p0, Lmbf;->c:Luey;

    iput-object p9, p0, Lmbf;->h:Lmba;

    iput-object p10, p0, Lmbf;->s:Ljava/lang/String;

    iput-object p12, p0, Lmbf;->u:Lj$/util/Optional;

    const/4 p1, 0x1

    iput p1, p0, Lmbf;->n:I

    const/4 p6, 0x0

    iput-object p6, p0, Lmbf;->p:Lnyp;

    .line 2
    invoke-virtual {p11}, Laaxe;->q()Laawz;

    move-result-object p7

    .line 3
    sget-object p9, Laavs;->a:Laavs;

    .line 4
    invoke-virtual {p9}, Laaxe;->n()Laawz;

    move-result-object p9

    .line 5
    invoke-virtual {p9}, Laawz;->O()V

    iget-object p10, p9, Laawz;->b:Laaxe;

    .line 6
    check-cast p10, Laavs;

    .line 7
    const-string p11, "type.googleapis.com/google.android.gms.learning.BrellaPlatformExtras"

    invoke-static {p11}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p11, p10, Laavs;->b:Ljava/lang/String;

    .line 8
    sget-object p10, Lmae;->a:Lmae;

    invoke-virtual {p10}, Laavp;->h()Laawg;

    move-result-object p10

    .line 9
    invoke-virtual {p9}, Laawz;->O()V

    iget-object p11, p9, Laawz;->b:Laaxe;

    .line 10
    check-cast p11, Laavs;

    .line 11
    invoke-static {p10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p10, p11, Laavs;->c:Laawg;

    .line 12
    invoke-virtual {p9}, Laawz;->J()Laaxe;

    move-result-object p9

    check-cast p9, Laavs;

    .line 13
    invoke-virtual {p7}, Laawz;->O()V

    iget-object p10, p7, Laawz;->b:Laaxe;

    .line 14
    check-cast p10, Lzrj;

    .line 15
    invoke-static {p9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p9, p10, Lzrj;->d:Laavs;

    iget p9, p10, Lzrj;->b:I

    or-int/lit8 p9, p9, 0x2

    iput p9, p10, Lzrj;->b:I

    .line 16
    invoke-virtual {p7}, Laawz;->J()Laaxe;

    move-result-object p7

    check-cast p7, Lzrj;

    iput-object p7, p0, Lmbf;->t:Lzrj;

    .line 17
    invoke-interface {p2}, Llty;->ac()Z

    move-result p7

    if-eqz p7, :cond_1

    if-eqz p8, :cond_0

    .line 18
    invoke-virtual {p8}, Laaxe;->q()Laawz;

    move-result-object p7

    goto :goto_0

    .line 19
    :cond_0
    sget-object p7, Lxxl;->a:Lxxl;

    .line 20
    invoke-virtual {p7}, Laaxe;->n()Laawz;

    move-result-object p7

    .line 21
    :goto_0
    sget-object p8, Lxxm;->a:Lxxm;

    .line 22
    invoke-virtual {p8}, Laaxe;->n()Laawz;

    move-result-object p8

    .line 23
    invoke-virtual {p8}, Laawz;->O()V

    iget-object p9, p8, Laawz;->b:Laaxe;

    .line 24
    check-cast p9, Lxxm;

    .line 25
    invoke-static {p4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget p10, p9, Lxxm;->b:I

    or-int/2addr p10, p1

    iput p10, p9, Lxxm;->b:I

    iput-object p4, p9, Lxxm;->c:Ljava/lang/String;

    .line 26
    invoke-virtual {p7}, Laawz;->O()V

    iget-object p4, p7, Laawz;->b:Laaxe;

    .line 27
    check-cast p4, Lxxl;

    invoke-virtual {p8}, Laawz;->J()Laaxe;

    move-result-object p8

    check-cast p8, Lxxm;

    .line 28
    invoke-static {p8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p8, p4, Lxxl;->c:Lxxm;

    iget p8, p4, Lxxl;->b:I

    or-int/2addr p8, p1

    iput p8, p4, Lxxl;->b:I

    .line 29
    sget-object p4, Lxxn;->a:Lxxn;

    .line 30
    invoke-virtual {p4}, Laaxe;->n()Laawz;

    move-result-object p4

    .line 31
    sget-object p8, Lxxp;->a:Lxxp;

    .line 32
    invoke-virtual {p8}, Laaxe;->n()Laawz;

    move-result-object p8

    .line 33
    invoke-virtual {p8}, Laawz;->O()V

    iget-object p9, p8, Laawz;->b:Laaxe;

    .line 34
    check-cast p9, Lxxp;

    .line 35
    invoke-static {p5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget p10, p9, Lxxp;->b:I

    or-int/2addr p10, p1

    iput p10, p9, Lxxp;->b:I

    iput-object p5, p9, Lxxp;->c:Ljava/lang/String;

    .line 36
    invoke-virtual {p4}, Laawz;->O()V

    iget-object p5, p4, Laawz;->b:Laaxe;

    .line 37
    check-cast p5, Lxxn;

    invoke-virtual {p8}, Laawz;->J()Laaxe;

    move-result-object p8

    check-cast p8, Lxxp;

    .line 38
    invoke-static {p8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p8, p5, Lxxn;->c:Lxxp;

    iget p8, p5, Lxxn;->b:I

    or-int/2addr p8, p1

    iput p8, p5, Lxxn;->b:I

    .line 39
    invoke-virtual {p7}, Laawz;->O()V

    iget-object p1, p7, Laawz;->b:Laaxe;

    .line 40
    check-cast p1, Lxxl;

    invoke-virtual {p4}, Laawz;->J()Laaxe;

    move-result-object p4

    check-cast p4, Lxxn;

    .line 41
    invoke-static {p4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p4, p1, Lxxl;->g:Lxxn;

    iget p4, p1, Lxxl;->b:I

    or-int/lit16 p4, p4, 0x1000

    iput p4, p1, Lxxl;->b:I

    .line 42
    invoke-virtual {p7}, Laawz;->J()Laaxe;

    move-result-object p1

    check-cast p1, Lxxl;

    .line 43
    invoke-interface {p3, p1}, Llug;->a(Lxxl;)Lxxl;

    move-result-object p1

    iput-object p1, p0, Lmbf;->g:Lxxl;

    goto :goto_1

    .line 44
    :cond_1
    sget-object p1, Lxxl;->a:Lxxl;

    iput-object p1, p0, Lmbf;->g:Lxxl;

    .line 45
    :goto_1
    invoke-interface {p2}, Llty;->ak()Z

    move-result p1

    if-eqz p1, :cond_2

    new-instance p6, Laalt;

    invoke-direct {p6}, Laalt;-><init>()V

    :cond_2
    iput-object p6, p0, Lmbf;->o:Laalt;

    .line 46
    invoke-interface {p2}, Llty;->x()J

    move-result-wide p1

    iput-wide p1, p0, Lmbf;->i:J

    return-void
.end method

.method public static final c(Ljava/lang/String;Ljava/lang/String;Lcom/google/android/gms/common/api/Status;)Ljava/lang/String;
    .locals 2

    .line 1
    iget p2, p2, Lcom/google/android/gms/common/api/Status;->f:I

    .line 2
    .line 3
    if-ltz p2, :cond_0

    .line 4
    .line 5
    const/16 v0, 0x32

    .line 6
    .line 7
    if-gt p2, v0, :cond_0

    .line 8
    .line 9
    invoke-static {p2}, Ljava/lang/Integer;->toString(I)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object p2

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const-string p2, ">50"

    .line 15
    .line 16
    :goto_0
    const/4 v0, 0x3

    .line 17
    new-array v0, v0, [Ljava/lang/Object;

    .line 18
    .line 19
    const/4 v1, 0x0

    .line 20
    aput-object p0, v0, v1

    .line 21
    .line 22
    const/4 p0, 0x1

    .line 23
    aput-object p2, v0, p0

    .line 24
    .line 25
    const/4 p0, 0x2

    .line 26
    aput-object p1, v0, p0

    .line 27
    .line 28
    const-string p0, "%s received (statusCode: %s): %s"

    .line 29
    .line 30
    invoke-static {p0, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    return-object p0
.end method

.method private final d()V
    .locals 14

    .line 1
    const-string v0, "startQuery failed due to dead process: "

    .line 2
    .line 3
    iget-object v1, p0, Lmbf;->r:Lmbe;

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, 0x0

    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    move v1, v2

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    move v1, v3

    .line 12
    :goto_0
    invoke-static {v1}, Lwcs;->bt(Z)V

    .line 13
    .line 14
    .line 15
    new-instance v1, Lyco;

    .line 16
    .line 17
    invoke-direct {v1}, Lyco;-><init>()V

    .line 18
    .line 19
    .line 20
    iget-object v4, p0, Lmbf;->u:Lj$/util/Optional;

    .line 21
    .line 22
    invoke-virtual {v4}, Lj$/util/Optional;->isEmpty()Z

    .line 23
    .line 24
    .line 25
    move-result v5

    .line 26
    const/16 v6, 0xe

    .line 27
    .line 28
    if-eqz v5, :cond_3

    .line 29
    .line 30
    new-instance v5, Lmbb;

    .line 31
    .line 32
    invoke-direct {v5, p0, v1}, Lmbb;-><init>(Lmbf;Lyco;)V

    .line 33
    .line 34
    .line 35
    new-instance v7, Landroid/content/Intent;

    .line 36
    .line 37
    invoke-direct {v7}, Landroid/content/Intent;-><init>()V

    .line 38
    .line 39
    .line 40
    iget-object v8, p0, Lmbf;->s:Ljava/lang/String;

    .line 41
    .line 42
    if-eqz v8, :cond_1

    .line 43
    .line 44
    new-array v9, v2, [Ljava/lang/Object;

    .line 45
    .line 46
    aput-object v8, v9, v3

    .line 47
    .line 48
    const-string v8, "com.google.android.gms.learning.%s.EXAMPLE_STORE"

    .line 49
    .line 50
    invoke-static {v8, v9}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object v8

    .line 54
    invoke-virtual {v7, v8}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;

    .line 55
    .line 56
    .line 57
    move-result-object v8

    .line 58
    sget-object v9, Llxq;->a:Landroid/content/ComponentName;

    .line 59
    .line 60
    invoke-virtual {v8, v9}, Landroid/content/Intent;->setComponent(Landroid/content/ComponentName;)Landroid/content/Intent;

    .line 61
    .line 62
    .line 63
    goto :goto_1

    .line 64
    :cond_1
    const-string v8, "com.google.android.gms.learning.EXAMPLE_STORE_V2"

    .line 65
    .line 66
    invoke-virtual {v7, v8}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;

    .line 67
    .line 68
    .line 69
    move-result-object v8

    .line 70
    iget-object v9, p0, Lmbf;->e:Ljava/lang/String;

    .line 71
    .line 72
    invoke-virtual {v8, v9}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;

    .line 73
    .line 74
    .line 75
    new-instance v8, Landroid/net/Uri$Builder;

    .line 76
    .line 77
    invoke-direct {v8}, Landroid/net/Uri$Builder;-><init>()V

    .line 78
    .line 79
    .line 80
    const-string v10, "app"

    .line 81
    .line 82
    invoke-virtual {v8, v10}, Landroid/net/Uri$Builder;->scheme(Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 83
    .line 84
    .line 85
    move-result-object v8

    .line 86
    invoke-virtual {v8, v9}, Landroid/net/Uri$Builder;->authority(Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 87
    .line 88
    .line 89
    move-result-object v8

    .line 90
    iget-object v9, p0, Lmbf;->f:Ljava/lang/String;

    .line 91
    .line 92
    invoke-virtual {v8, v9}, Landroid/net/Uri$Builder;->path(Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 93
    .line 94
    .line 95
    move-result-object v8

    .line 96
    invoke-virtual {v8}, Landroid/net/Uri$Builder;->build()Landroid/net/Uri;

    .line 97
    .line 98
    .line 99
    move-result-object v8

    .line 100
    invoke-virtual {v7, v8}, Landroid/content/Intent;->setData(Landroid/net/Uri;)Landroid/content/Intent;

    .line 101
    .line 102
    .line 103
    :goto_1
    iget-object v8, p0, Lmbf;->a:Landroid/content/Context;

    .line 104
    .line 105
    invoke-virtual {v8, v7, v5, v2}, Landroid/content/Context;->bindService(Landroid/content/Intent;Landroid/content/ServiceConnection;I)Z

    .line 106
    .line 107
    .line 108
    move-result v9

    .line 109
    if-eqz v9, :cond_2

    .line 110
    .line 111
    iget-object v7, p0, Lmbf;->d:Llug;

    .line 112
    .line 113
    iget-object v8, p0, Lmbf;->e:Ljava/lang/String;

    .line 114
    .line 115
    sget-object v9, Lufj;->bO:Lufj;

    .line 116
    .line 117
    invoke-interface {v7, v9, v8}, Llug;->g(Lufj;Ljava/lang/String;)V

    .line 118
    .line 119
    .line 120
    goto :goto_2

    .line 121
    :cond_2
    sget-object v0, Lufj;->br:Lufj;

    .line 122
    .line 123
    invoke-virtual {p0, v0}, Lmbf;->b(Lufj;)V

    .line 124
    .line 125
    .line 126
    invoke-virtual {v8, v5}, Landroid/content/Context;->unbindService(Landroid/content/ServiceConnection;)V

    .line 127
    .line 128
    .line 129
    invoke-virtual {v7}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    const-string v0, "bindService failed for example store service: "

    .line 134
    .line 135
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 136
    .line 137
    .line 138
    move-result-object p0

    .line 139
    new-array v0, v3, [Ljava/lang/Object;

    .line 140
    .line 141
    invoke-static {v6, p0, v0}, Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;->b(ILjava/lang/String;[Ljava/lang/Object;)Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;

    .line 142
    .line 143
    .line 144
    move-result-object p0

    .line 145
    throw p0

    .line 146
    :cond_3
    const/4 v5, 0x0

    .line 147
    :goto_2
    :try_start_0
    invoke-virtual {v4}, Lj$/util/Optional;->isPresent()Z

    .line 148
    .line 149
    .line 150
    move-result v7

    .line 151
    if-eqz v7, :cond_4

    .line 152
    .line 153
    invoke-virtual {v4}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 154
    .line 155
    .line 156
    move-result-object v1

    .line 157
    check-cast v1, Llvw;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_9

    .line 158
    .line 159
    goto :goto_3

    .line 160
    :cond_4
    :try_start_1
    iget-wide v7, p0, Lmbf;->i:J

    .line 161
    .line 162
    sget-object v4, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 163
    .line 164
    invoke-virtual {v1, v7, v8, v4}, Lxzq;->s(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;

    .line 165
    .line 166
    .line 167
    move-result-object v1

    .line 168
    check-cast v1, Llvw;
    :try_end_1
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_1 .. :try_end_1} :catch_8
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_1 .. :try_end_1} :catch_7
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_6
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_9

    .line 169
    .line 170
    :goto_3
    move-object v7, v1

    .line 171
    :try_start_2
    iget-object v1, p0, Lmbf;->b:Llty;

    .line 172
    .line 173
    invoke-interface {v1}, Llty;->bb()Z

    .line 174
    .line 175
    .line 176
    move-result v1
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_9

    .line 177
    if-eqz v1, :cond_6

    .line 178
    .line 179
    :try_start_3
    invoke-interface {v7}, Llvw;->f()Z

    .line 180
    .line 181
    .line 182
    move-result v1
    :try_end_3
    .catch Landroid/os/RemoteException; {:try_start_3 .. :try_end_3} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_0
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_9

    .line 183
    if-nez v1, :cond_6

    .line 184
    .line 185
    :try_start_4
    sget-object v0, Lufj;->by:Lufj;

    .line 186
    .line 187
    invoke-virtual {p0, v0}, Lmbf;->b(Lufj;)V

    .line 188
    .line 189
    .line 190
    const-string v0, "In-app proxy validateConnection returned false"

    .line 191
    .line 192
    new-array v1, v3, [Ljava/lang/Object;

    .line 193
    .line 194
    invoke-static {v6, v0, v1}, Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;->b(ILjava/lang/String;[Ljava/lang/Object;)Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;

    .line 195
    .line 196
    .line 197
    move-result-object v0

    .line 198
    throw v0

    .line 199
    :catch_0
    move-exception v0

    .line 200
    sget-object v1, Lufj;->bx:Lufj;

    .line 201
    .line 202
    invoke-virtual {p0, v1}, Lmbf;->b(Lufj;)V

    .line 203
    .line 204
    .line 205
    const-string v1, "In-app proxy validateConnection threw an exception"

    .line 206
    .line 207
    new-array v2, v3, [Ljava/lang/Object;

    .line 208
    .line 209
    invoke-static {v6, v0, v1, v2}, Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;->c(ILjava/lang/Throwable;Ljava/lang/String;[Ljava/lang/Object;)Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;

    .line 210
    .line 211
    .line 212
    move-result-object v0

    .line 213
    throw v0

    .line 214
    :catch_1
    move-exception v0

    .line 215
    instance-of v0, v0, Landroid/os/DeadObjectException;

    .line 216
    .line 217
    if-eqz v0, :cond_5

    .line 218
    .line 219
    sget-object v0, Lufj;->bw:Lufj;

    .line 220
    .line 221
    goto :goto_4

    .line 222
    :cond_5
    sget-object v0, Lufj;->bu:Lufj;

    .line 223
    .line 224
    :goto_4
    invoke-virtual {p0, v0}, Lmbf;->b(Lufj;)V

    .line 225
    .line 226
    .line 227
    const-string v0, "Service connection died during in-app proxy validateConnection"

    .line 228
    .line 229
    new-array v1, v3, [Ljava/lang/Object;

    .line 230
    .line 231
    invoke-static {v6, v0, v1}, Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;->b(ILjava/lang/String;[Ljava/lang/Object;)Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;

    .line 232
    .line 233
    .line 234
    move-result-object v0

    .line 235
    throw v0

    .line 236
    :cond_6
    new-instance v1, Lyco;

    .line 237
    .line 238
    invoke-direct {v1}, Lyco;-><init>()V

    .line 239
    .line 240
    .line 241
    iget-object v4, p0, Lmbf;->m:Lmbc;

    .line 242
    .line 243
    iget-object v4, v4, Lmbc;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 244
    .line 245
    invoke-virtual {v4, v1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 246
    .line 247
    .line 248
    iget-object v4, p0, Lmbf;->o:Laalt;

    .line 249
    .line 250
    if-eqz v4, :cond_7

    .line 251
    .line 252
    iget-object v4, v4, Laalt;->a:Ljava/lang/Object;

    .line 253
    .line 254
    check-cast v4, Lwsp;

    .line 255
    .line 256
    invoke-virtual {v4}, Lwsp;->a()J

    .line 257
    .line 258
    .line 259
    move-result-wide v8
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_9

    .line 260
    goto :goto_5

    .line 261
    :cond_7
    const-wide/16 v8, 0x0

    .line 262
    .line 263
    :goto_5
    :try_start_5
    iget-object v4, p0, Lmbf;->f:Ljava/lang/String;

    .line 264
    .line 265
    iget-object v10, p0, Lmbf;->q:Laavs;

    .line 266
    .line 267
    invoke-virtual {v10}, Laavp;->j()[B

    .line 268
    .line 269
    .line 270
    move-result-object v10

    .line 271
    iget-object v11, p0, Lmbf;->l:Laawg;

    .line 272
    .line 273
    invoke-virtual {v11}, Laawg;->A()[B

    .line 274
    .line 275
    .line 276
    move-result-object v11

    .line 277
    move-wide v12, v8

    .line 278
    move-object v9, v10

    .line 279
    move-object v10, v11

    .line 280
    new-instance v11, Llvs;

    .line 281
    .line 282
    invoke-direct {v11, p0, v12, v13, v1}, Llvs;-><init>(Lmbf;JLyco;)V

    .line 283
    .line 284
    .line 285
    iget-object v8, p0, Lmbf;->t:Lzrj;

    .line 286
    .line 287
    invoke-virtual {v8}, Laavp;->j()[B

    .line 288
    .line 289
    .line 290
    move-result-object v12

    .line 291
    move-object v8, v4

    .line 292
    invoke-interface/range {v7 .. v12}, Llvw;->e(Ljava/lang/String;[B[BLlvt;[B)V
    :try_end_5
    .catch Landroid/os/RemoteException; {:try_start_5 .. :try_end_5} :catch_5
    .catch Ljava/lang/Exception; {:try_start_5 .. :try_end_5} :catch_9

    .line 293
    .line 294
    .line 295
    :try_start_6
    iget-wide v7, p0, Lmbf;->i:J

    .line 296
    .line 297
    sget-object v4, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 298
    .line 299
    invoke-virtual {v1, v7, v8, v4}, Lxzq;->s(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;

    .line 300
    .line 301
    .line 302
    move-result-object v1

    .line 303
    check-cast v1, Lwrl;
    :try_end_6
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_6 .. :try_end_6} :catch_4
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_6 .. :try_end_6} :catch_3
    .catch Ljava/util/concurrent/CancellationException; {:try_start_6 .. :try_end_6} :catch_2
    .catch Ljava/lang/Exception; {:try_start_6 .. :try_end_6} :catch_9

    .line 304
    .line 305
    :try_start_7
    iget-object v0, v1, Lwrl;->b:Ljava/lang/Object;

    .line 306
    .line 307
    if-nez v0, :cond_8

    .line 308
    .line 309
    iget-object v0, v1, Lwrl;->a:Ljava/lang/Object;

    .line 310
    .line 311
    check-cast v0, Llvn;

    .line 312
    .line 313
    new-instance v1, Lmbe;

    .line 314
    .line 315
    invoke-direct {v1, p0, v0, v5}, Lmbe;-><init>(Lmbf;Llvn;Landroid/content/ServiceConnection;)V

    .line 316
    .line 317
    .line 318
    iput-object v1, p0, Lmbf;->r:Lmbe;

    .line 319
    .line 320
    return-void

    .line 321
    :cond_8
    sget-object v1, Lufj;->bz:Lufj;

    .line 322
    .line 323
    invoke-virtual {p0, v1}, Lmbf;->b(Lufj;)V

    .line 324
    .line 325
    .line 326
    const-string v1, "onStartQueryFailure"

    .line 327
    .line 328
    iget-object v2, p0, Lmbf;->f:Ljava/lang/String;

    .line 329
    .line 330
    check-cast v0, Lcom/google/android/gms/common/api/Status;

    .line 331
    .line 332
    invoke-static {v1, v2, v0}, Lmbf;->c(Ljava/lang/String;Ljava/lang/String;Lcom/google/android/gms/common/api/Status;)Ljava/lang/String;

    .line 333
    .line 334
    .line 335
    move-result-object v0

    .line 336
    new-array v1, v3, [Ljava/lang/Object;

    .line 337
    .line 338
    invoke-static {v6, v0, v1}, Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;->b(ILjava/lang/String;[Ljava/lang/Object;)Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;

    .line 339
    .line 340
    .line 341
    move-result-object v0

    .line 342
    throw v0

    .line 343
    :catch_2
    sget-object v1, Lufj;->bw:Lufj;

    .line 344
    .line 345
    invoke-virtual {p0, v1}, Lmbf;->b(Lufj;)V

    .line 346
    .line 347
    .line 348
    iget-object v1, p0, Lmbf;->f:Ljava/lang/String;

    .line 349
    .line 350
    new-instance v2, Ljava/lang/StringBuilder;

    .line 351
    .line 352
    invoke-direct {v2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 353
    .line 354
    .line 355
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 356
    .line 357
    .line 358
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 359
    .line 360
    .line 361
    move-result-object v0

    .line 362
    new-array v1, v3, [Ljava/lang/Object;

    .line 363
    .line 364
    invoke-static {v6, v0, v1}, Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;->b(ILjava/lang/String;[Ljava/lang/Object;)Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;

    .line 365
    .line 366
    .line 367
    move-result-object v0

    .line 368
    throw v0

    .line 369
    :catch_3
    sget-object v0, Lufj;->bA:Lufj;

    .line 370
    .line 371
    invoke-virtual {p0, v0}, Lmbf;->b(Lufj;)V

    .line 372
    .line 373
    .line 374
    const-string v0, "startQuery timed out (%ss): %s"

    .line 375
    .line 376
    iget-wide v7, p0, Lmbf;->i:J

    .line 377
    .line 378
    invoke-static {v7, v8}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 379
    .line 380
    .line 381
    move-result-object v1

    .line 382
    iget-object v4, p0, Lmbf;->f:Ljava/lang/String;

    .line 383
    .line 384
    const/4 v7, 0x2

    .line 385
    new-array v7, v7, [Ljava/lang/Object;

    .line 386
    .line 387
    aput-object v1, v7, v3

    .line 388
    .line 389
    aput-object v4, v7, v2

    .line 390
    .line 391
    invoke-static {v6, v0, v7}, Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;->b(ILjava/lang/String;[Ljava/lang/Object;)Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;

    .line 392
    .line 393
    .line 394
    move-result-object v0

    .line 395
    throw v0

    .line 396
    :catch_4
    move-exception v0

    .line 397
    new-instance v1, Lycx;

    .line 398
    .line 399
    invoke-direct {v1, v0}, Lycx;-><init>(Ljava/lang/Throwable;)V

    .line 400
    .line 401
    .line 402
    throw v1

    .line 403
    :catch_5
    move-exception v0

    .line 404
    instance-of v1, v0, Landroid/os/DeadObjectException;

    .line 405
    .line 406
    if-eqz v1, :cond_9

    .line 407
    .line 408
    sget-object v1, Lufj;->bw:Lufj;

    .line 409
    .line 410
    goto :goto_6

    .line 411
    :cond_9
    sget-object v1, Lufj;->bu:Lufj;

    .line 412
    .line 413
    :goto_6
    invoke-virtual {p0, v1}, Lmbf;->b(Lufj;)V

    .line 414
    .line 415
    .line 416
    const-string v1, "startQuery failed"

    .line 417
    .line 418
    new-array v2, v3, [Ljava/lang/Object;

    .line 419
    .line 420
    invoke-static {v6, v0, v1, v2}, Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;->c(ILjava/lang/Throwable;Ljava/lang/String;[Ljava/lang/Object;)Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;

    .line 421
    .line 422
    .line 423
    move-result-object v0

    .line 424
    throw v0

    .line 425
    :catch_6
    const-string v0, "Service connection died for in-app proxy service"

    .line 426
    .line 427
    new-array v1, v3, [Ljava/lang/Object;

    .line 428
    .line 429
    invoke-static {v6, v0, v1}, Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;->b(ILjava/lang/String;[Ljava/lang/Object;)Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;

    .line 430
    .line 431
    .line 432
    move-result-object v0

    .line 433
    throw v0

    .line 434
    :catch_7
    sget-object v0, Lufj;->bs:Lufj;

    .line 435
    .line 436
    invoke-virtual {p0, v0}, Lmbf;->b(Lufj;)V

    .line 437
    .line 438
    .line 439
    const-string v0, "service connection timed out (%ss) for in-app proxy service"

    .line 440
    .line 441
    iget-wide v7, p0, Lmbf;->i:J

    .line 442
    .line 443
    invoke-static {v7, v8}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 444
    .line 445
    .line 446
    move-result-object v1

    .line 447
    new-array v2, v2, [Ljava/lang/Object;

    .line 448
    .line 449
    aput-object v1, v2, v3

    .line 450
    .line 451
    invoke-static {v6, v0, v2}, Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;->b(ILjava/lang/String;[Ljava/lang/Object;)Lcom/google/android/libraries/micore/learning/base/ErrorStatusException;

    .line 452
    .line 453
    .line 454
    move-result-object v0

    .line 455
    throw v0

    .line 456
    :catch_8
    move-exception v0

    .line 457
    new-instance v1, Lycx;

    .line 458
    .line 459
    invoke-direct {v1, v0}, Lycx;-><init>(Ljava/lang/Throwable;)V

    .line 460
    .line 461
    .line 462
    throw v1
    :try_end_7
    .catch Ljava/lang/Exception; {:try_start_7 .. :try_end_7} :catch_9

    .line 463
    :catch_9
    move-exception v0

    .line 464
    if-eqz v5, :cond_a

    .line 465
    .line 466
    iget-object p0, p0, Lmbf;->a:Landroid/content/Context;

    .line 467
    .line 468
    invoke-virtual {p0, v5}, Landroid/content/Context;->unbindService(Landroid/content/ServiceConnection;)V

    .line 469
    .line 470
    .line 471
    :cond_a
    throw v0
.end method


# virtual methods
.method public final a()V
    .locals 7

    .line 1
    :try_start_0
    iget-object v0, p0, Lmbf;->o:Laalt;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, v0, Laalt;->a:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast v0, Lwsp;

    .line 8
    .line 9
    invoke-virtual {v0}, Lwsp;->a()J

    .line 10
    .line 11
    .line 12
    move-result-wide v0
    :try_end_0
    .catch Lcom/google/android/libraries/micore/learning/base/ErrorStatusException; {:try_start_0 .. :try_end_0} :catch_0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const-wide/16 v0, 0x0

    .line 15
    .line 16
    :goto_0
    :try_start_1
    iget-object v2, p0, Lmbf;->r:Lmbe;

    .line 17
    .line 18
    const/4 v3, 0x3

    .line 19
    if-nez v2, :cond_1

    .line 20
    .line 21
    iget-object v2, p0, Lmbf;->d:Llug;

    .line 22
    .line 23
    iget-object v4, p0, Lmbf;->g:Lxxl;

    .line 24
    .line 25
    invoke-interface {v2, v3, v4}, Llug;->j(ILxxl;)Lmab;

    .line 26
    .line 27
    .line 28
    move-result-object v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 29
    :try_start_2
    invoke-direct {p0}, Lmbf;->d()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 30
    .line 31
    .line 32
    :try_start_3
    invoke-virtual {v2}, Lmab;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 33
    .line 34
    .line 35
    goto :goto_2

    .line 36
    :catchall_0
    move-exception v3

    .line 37
    :try_start_4
    invoke-virtual {v2}, Lmab;->close()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 38
    .line 39
    .line 40
    goto :goto_1

    .line 41
    :catchall_1
    move-exception v2

    .line 42
    :try_start_5
    invoke-virtual {v3, v2}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 43
    .line 44
    .line 45
    :goto_1
    throw v3

    .line 46
    :cond_1
    :goto_2
    iget-object v2, p0, Lmbf;->r:Lmbe;

    .line 47
    .line 48
    invoke-virtual {v2}, Lmbe;->a()Lnyp;

    .line 49
    .line 50
    .line 51
    move-result-object v2

    .line 52
    iput-object v2, p0, Lmbf;->p:Lnyp;
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 53
    .line 54
    :try_start_6
    iget-object v2, p0, Lmbf;->o:Laalt;

    .line 55
    .line 56
    if-eqz v2, :cond_2

    .line 57
    .line 58
    iget-object v4, v2, Laalt;->e:Ljava/lang/Object;

    .line 59
    .line 60
    iget-object v5, v2, Laalt;->a:Ljava/lang/Object;

    .line 61
    .line 62
    check-cast v5, Lwsp;

    .line 63
    .line 64
    invoke-virtual {v5}, Lwsp;->a()J

    .line 65
    .line 66
    .line 67
    move-result-wide v5

    .line 68
    sub-long/2addr v5, v0

    .line 69
    check-cast v4, Ljava/util/concurrent/atomic/AtomicLong;

    .line 70
    .line 71
    invoke-virtual {v4, v5, v6}, Ljava/util/concurrent/atomic/AtomicLong;->addAndGet(J)J

    .line 72
    .line 73
    .line 74
    :cond_2
    iget-object v0, p0, Lmbf;->p:Lnyp;

    .line 75
    .line 76
    if-eqz v0, :cond_3

    .line 77
    .line 78
    iput v3, p0, Lmbf;->n:I

    .line 79
    .line 80
    if-eqz v2, :cond_4

    .line 81
    .line 82
    iget-object v0, v2, Laalt;->b:Ljava/lang/Object;

    .line 83
    .line 84
    check-cast v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 85
    .line 86
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 87
    .line 88
    .line 89
    iget-object v0, v2, Laalt;->d:Ljava/lang/Object;

    .line 90
    .line 91
    iget-object v1, p0, Lmbf;->p:Lnyp;

    .line 92
    .line 93
    iget-object v1, v1, Lnyp;->a:Ljava/lang/Object;

    .line 94
    .line 95
    check-cast v1, Laawg;

    .line 96
    .line 97
    invoke-virtual {v1}, Laawg;->c()I

    .line 98
    .line 99
    .line 100
    move-result v1

    .line 101
    check-cast v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 102
    .line 103
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;->addAndGet(I)I

    .line 104
    .line 105
    .line 106
    goto :goto_3

    .line 107
    :cond_3
    const/4 v0, 0x2

    .line 108
    iput v0, p0, Lmbf;->n:I

    .line 109
    .line 110
    :cond_4
    :goto_3
    return-void

    .line 111
    :catchall_2
    move-exception v2

    .line 112
    iget-object v3, p0, Lmbf;->o:Laalt;

    .line 113
    .line 114
    if-eqz v3, :cond_5

    .line 115
    .line 116
    iget-object v4, v3, Laalt;->e:Ljava/lang/Object;

    .line 117
    .line 118
    iget-object v3, v3, Laalt;->a:Ljava/lang/Object;

    .line 119
    .line 120
    check-cast v3, Lwsp;

    .line 121
    .line 122
    invoke-virtual {v3}, Lwsp;->a()J

    .line 123
    .line 124
    .line 125
    move-result-wide v5

    .line 126
    sub-long/2addr v5, v0

    .line 127
    check-cast v4, Ljava/util/concurrent/atomic/AtomicLong;

    .line 128
    .line 129
    invoke-virtual {v4, v5, v6}, Ljava/util/concurrent/atomic/AtomicLong;->addAndGet(J)J

    .line 130
    .line 131
    .line 132
    :cond_5
    throw v2
    :try_end_6
    .catch Lcom/google/android/libraries/micore/learning/base/ErrorStatusException; {:try_start_6 .. :try_end_6} :catch_0

    .line 133
    :catch_0
    move-exception v0

    .line 134
    const/4 v1, 0x1

    .line 135
    iput-boolean v1, p0, Lmbf;->k:Z

    .line 136
    .line 137
    throw v0
.end method

.method public final b(Lufj;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lmbf;->e:Ljava/lang/String;

    .line 2
    .line 3
    iget-object v1, p0, Lmbf;->d:Llug;

    .line 4
    .line 5
    invoke-interface {v1, p1, v0}, Llug;->g(Lufj;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lmbf;->b:Llty;

    .line 9
    .line 10
    invoke-interface {v0}, Llty;->aJ()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    iget-object p0, p0, Lmbf;->g:Lxxl;

    .line 17
    .line 18
    invoke-virtual {p1}, Lufj;->a()I

    .line 19
    .line 20
    .line 21
    move-result p1

    .line 22
    int-to-long v2, p1

    .line 23
    const/16 p1, 0x8

    .line 24
    .line 25
    invoke-interface {v1, p1, p0, v2, v3}, Llug;->i(ILxxl;J)V

    .line 26
    .line 27
    .line 28
    :cond_0
    return-void
.end method

.method public final close()V
    .locals 11

    .line 1
    const-string v0, "Must not be called on the main application thread"

    .line 2
    .line 3
    invoke-static {v0}, Llqe;->ap(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-boolean v0, p0, Lmbf;->j:Z

    .line 7
    .line 8
    if-nez v0, :cond_1

    .line 9
    .line 10
    const/4 v0, 0x1

    .line 11
    iput-boolean v0, p0, Lmbf;->j:Z

    .line 12
    .line 13
    iget-object v1, p0, Lmbf;->r:Lmbe;

    .line 14
    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    invoke-virtual {v1}, Lmbe;->close()V

    .line 18
    .line 19
    .line 20
    :cond_0
    iget-object v1, p0, Lmbf;->o:Laalt;

    .line 21
    .line 22
    if-eqz v1, :cond_1

    .line 23
    .line 24
    invoke-virtual {v1}, Laalt;->b()J

    .line 25
    .line 26
    .line 27
    invoke-virtual {v1}, Laalt;->c()J

    .line 28
    .line 29
    .line 30
    sget-object v2, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 31
    .line 32
    invoke-virtual {v1}, Laalt;->e()J

    .line 33
    .line 34
    .line 35
    sget-object v2, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 36
    .line 37
    invoke-virtual {v1}, Laalt;->d()J

    .line 38
    .line 39
    .line 40
    sget-object v2, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 41
    .line 42
    invoke-virtual {v1}, Laalt;->f()J

    .line 43
    .line 44
    .line 45
    sget-object v2, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 46
    .line 47
    invoke-virtual {v1}, Laalt;->a()J

    .line 48
    .line 49
    .line 50
    iget-object v2, p0, Lmbf;->d:Llug;

    .line 51
    .line 52
    iget-object p0, p0, Lmbf;->g:Lxxl;

    .line 53
    .line 54
    invoke-virtual {v1}, Laalt;->b()J

    .line 55
    .line 56
    .line 57
    move-result-wide v3

    .line 58
    const/4 v5, 0x2

    .line 59
    invoke-interface {v2, v5, p0, v3, v4}, Llug;->i(ILxxl;J)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {v1}, Laalt;->c()J

    .line 63
    .line 64
    .line 65
    move-result-wide v3

    .line 66
    const/4 v5, 0x3

    .line 67
    invoke-interface {v2, v5, p0, v3, v4}, Llug;->i(ILxxl;J)V

    .line 68
    .line 69
    .line 70
    sget-object v3, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 71
    .line 72
    invoke-virtual {v1}, Laalt;->e()J

    .line 73
    .line 74
    .line 75
    move-result-wide v3

    .line 76
    const-wide/32 v5, 0xf4240

    .line 77
    .line 78
    .line 79
    div-long/2addr v3, v5

    .line 80
    const/4 v7, 0x4

    .line 81
    invoke-interface {v2, v7, p0, v3, v4}, Llug;->i(ILxxl;J)V

    .line 82
    .line 83
    .line 84
    sget-object v3, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 85
    .line 86
    invoke-virtual {v1}, Laalt;->d()J

    .line 87
    .line 88
    .line 89
    move-result-wide v3

    .line 90
    div-long/2addr v3, v5

    .line 91
    const/4 v7, 0x5

    .line 92
    invoke-interface {v2, v7, p0, v3, v4}, Llug;->i(ILxxl;J)V

    .line 93
    .line 94
    .line 95
    sget-object v3, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 96
    .line 97
    invoke-virtual {v1}, Laalt;->f()J

    .line 98
    .line 99
    .line 100
    move-result-wide v3

    .line 101
    div-long/2addr v3, v5

    .line 102
    const/4 v7, 0x6

    .line 103
    invoke-interface {v2, v7, p0, v3, v4}, Llug;->i(ILxxl;J)V

    .line 104
    .line 105
    .line 106
    sget-object v3, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 107
    .line 108
    invoke-virtual {v1}, Laalt;->a()J

    .line 109
    .line 110
    .line 111
    move-result-wide v3

    .line 112
    div-long/2addr v3, v5

    .line 113
    const/4 v7, 0x7

    .line 114
    invoke-interface {v2, v7, p0, v3, v4}, Llug;->i(ILxxl;J)V

    .line 115
    .line 116
    .line 117
    sget-object v3, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 118
    .line 119
    invoke-virtual {v1}, Laalt;->e()J

    .line 120
    .line 121
    .line 122
    move-result-wide v3

    .line 123
    long-to-double v3, v3

    .line 124
    invoke-virtual {v1}, Laalt;->b()J

    .line 125
    .line 126
    .line 127
    move-result-wide v7

    .line 128
    const-wide/16 v9, 0x1

    .line 129
    .line 130
    add-long/2addr v7, v9

    .line 131
    long-to-double v7, v7

    .line 132
    div-double/2addr v3, v7

    .line 133
    double-to-long v3, v3

    .line 134
    div-long/2addr v3, v5

    .line 135
    invoke-interface {v2, v0, p0, v3, v4}, Llug;->i(ILxxl;J)V

    .line 136
    .line 137
    .line 138
    :cond_1
    return-void
.end method
