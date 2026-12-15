.class public final Luer;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/io/Closeable;


# static fields
.field private static final a:Luey;

.field private static final b:Ljava/util/Map;

.field private static c:Luer;


# instance fields
.field private final d:Landroid/content/Context;

.field private final e:Ljava/util/Map;

.field private final f:Llug;

.field private g:I


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "AndroidLearningContext"

    .line 2
    .line 3
    invoke-static {v0}, Lues;->a(Ljava/lang/String;)Luey;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Luer;->a:Luey;

    .line 8
    .line 9
    new-instance v0, Ljava/util/HashMap;

    .line 10
    .line 11
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 12
    .line 13
    .line 14
    sput-object v0, Luer;->b:Ljava/util/Map;

    .line 15
    .line 16
    return-void
.end method

.method private constructor <init>(Landroid/content/Context;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/HashMap;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Luer;->e:Ljava/util/Map;

    .line 10
    .line 11
    iput-object p1, p0, Luer;->d:Landroid/content/Context;

    .line 12
    .line 13
    iget p1, p0, Luer;->g:I

    .line 14
    .line 15
    add-int/lit8 p1, p1, 0x1

    .line 16
    .line 17
    iput p1, p0, Luer;->g:I

    .line 18
    .line 19
    const-class p1, Llug;

    .line 20
    .line 21
    invoke-virtual {p0, p1}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    check-cast p1, Llug;

    .line 26
    .line 27
    iput-object p1, p0, Luer;->f:Llug;

    .line 28
    .line 29
    sget-object p0, Lufd;->aD:Lufd;

    .line 30
    .line 31
    invoke-interface {p1, p0}, Llug;->d(Lufd;)V

    .line 32
    .line 33
    .line 34
    sget-object p0, Lufd;->aB:Lufd;

    .line 35
    .line 36
    invoke-interface {p1, p0}, Llug;->d(Lufd;)V

    .line 37
    .line 38
    .line 39
    return-void
.end method

.method public static declared-synchronized b(Landroid/content/Context;)Luer;
    .locals 2

    .line 1
    const-class v0, Luer;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    if-eqz p0, :cond_1

    .line 5
    .line 6
    :try_start_0
    sget-object v1, Luer;->c:Luer;

    .line 7
    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    new-instance v1, Luer;

    .line 11
    .line 12
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-direct {v1, p0}, Luer;-><init>(Landroid/content/Context;)V

    .line 17
    .line 18
    .line 19
    sput-object v1, Luer;->c:Luer;

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    invoke-virtual {v1}, Luer;->d()V

    .line 23
    .line 24
    .line 25
    :goto_0
    sget-object p0, Luer;->c:Luer;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 26
    .line 27
    monitor-exit v0

    .line 28
    return-object p0

    .line 29
    :cond_1
    const/4 p0, 0x0

    .line 30
    :try_start_1
    throw p0

    .line 31
    :goto_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 32
    throw p0

    .line 33
    :catchall_0
    move-exception p0

    .line 34
    goto :goto_1
.end method

.method public static declared-synchronized e(Ljava/lang/Class;Lwqz;)V
    .locals 2

    .line 1
    const-class v0, Luer;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-object v1, Luer;->b:Ljava/util/Map;

    .line 5
    .line 6
    invoke-interface {v1, p0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 7
    .line 8
    .line 9
    monitor-exit v0

    .line 10
    return-void

    .line 11
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 12
    throw p0

    .line 13
    :catchall_0
    move-exception p0

    .line 14
    goto :goto_0
.end method


# virtual methods
.method public final a()Landroid/content/Context;
    .locals 3

    .line 1
    const-class v0, Luer;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget v1, p0, Luer;->g:I

    .line 5
    .line 6
    const-string v2, "#getContext() called after #close()"

    .line 7
    .line 8
    if-lez v1, :cond_0

    .line 9
    .line 10
    iget-object p0, p0, Luer;->d:Landroid/content/Context;

    .line 11
    .line 12
    monitor-exit v0

    .line 13
    return-object p0

    .line 14
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 15
    .line 16
    invoke-direct {p0, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    throw p0

    .line 20
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 21
    throw p0

    .line 22
    :catchall_0
    move-exception p0

    .line 23
    goto :goto_0
.end method

.method public final c(Ljava/lang/Class;)Ljava/lang/Object;
    .locals 3

    .line 1
    const-class v0, Luer;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget v1, p0, Luer;->g:I

    .line 5
    .line 6
    const-string v2, "#getComponent() called after #close()"

    .line 7
    .line 8
    if-lez v1, :cond_2

    .line 9
    .line 10
    iget-object v1, p0, Luer;->e:Ljava/util/Map;

    .line 11
    .line 12
    invoke-interface {v1, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    if-nez v2, :cond_1

    .line 17
    .line 18
    sget-object v2, Luer;->b:Ljava/util/Map;

    .line 19
    .line 20
    invoke-interface {v2, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    check-cast v2, Lwqz;

    .line 25
    .line 26
    if-eqz v2, :cond_0

    .line 27
    .line 28
    invoke-interface {v2, p0}, Lwqz;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    invoke-interface {v1, p1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 37
    .line 38
    const-string v1, "requested component type not registered: "

    .line 39
    .line 40
    invoke-static {p1, v1}, Ldkc;->l(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    sget-object p1, Luer;->a:Luey;

    .line 48
    .line 49
    const-string v1, "cannot retrieve component"

    .line 50
    .line 51
    invoke-virtual {p1, p0, v1}, Luey;->f(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    throw p0

    .line 55
    :cond_1
    :goto_0
    invoke-virtual {p1, v2}, Ljava/lang/Class;->cast(Ljava/lang/Object;)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    monitor-exit v0

    .line 60
    return-object p0

    .line 61
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 62
    .line 63
    invoke-direct {p0, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    throw p0

    .line 67
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 68
    throw p0

    .line 69
    :catchall_0
    move-exception p0

    .line 70
    goto :goto_1
.end method

.method public final close()V
    .locals 6

    .line 1
    const-class v0, Luer;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget v1, p0, Luer;->g:I

    .line 5
    .line 6
    if-gtz v1, :cond_0

    .line 7
    .line 8
    sget-object v1, Luer;->a:Luey;

    .line 9
    .line 10
    const-string v2, "close() called too many times!"

    .line 11
    .line 12
    invoke-virtual {v1, v2}, Luey;->e(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    iget-object p0, p0, Luer;->f:Llug;

    .line 16
    .line 17
    sget-object v1, Lufj;->bm:Lufj;

    .line 18
    .line 19
    invoke-interface {p0, v1}, Llug;->e(Lufj;)V

    .line 20
    .line 21
    .line 22
    monitor-exit v0

    .line 23
    return-void

    .line 24
    :cond_0
    iget-object v1, p0, Luer;->f:Llug;

    .line 25
    .line 26
    sget-object v2, Lufd;->aC:Lufd;

    .line 27
    .line 28
    invoke-interface {v1, v2}, Llug;->d(Lufd;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 29
    .line 30
    .line 31
    :try_start_1
    iget v2, p0, Luer;->g:I

    .line 32
    .line 33
    const/4 v3, 0x1

    .line 34
    if-ne v2, v3, :cond_a

    .line 35
    .line 36
    sget-object v2, Lufd;->aE:Lufd;

    .line 37
    .line 38
    invoke-interface {v1, v2}, Llug;->d(Lufd;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 39
    .line 40
    .line 41
    const/4 v1, 0x0

    .line 42
    :try_start_2
    iget-object v2, p0, Luer;->e:Ljava/util/Map;

    .line 43
    .line 44
    invoke-interface {v2}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 45
    .line 46
    .line 47
    move-result-object v2

    .line 48
    invoke-interface {v2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 49
    .line 50
    .line 51
    move-result-object v2

    .line 52
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 53
    .line 54
    .line 55
    move-result v3

    .line 56
    if-eqz v3, :cond_9

    .line 57
    .line 58
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v3

    .line 62
    instance-of v4, v3, Ljava/lang/AutoCloseable;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 63
    .line 64
    if-eqz v4, :cond_8

    .line 65
    .line 66
    :try_start_3
    check-cast v3, Ljava/lang/AutoCloseable;

    .line 67
    .line 68
    instance-of v4, v3, Ljava/lang/AutoCloseable;

    .line 69
    .line 70
    if-eqz v4, :cond_1

    .line 71
    .line 72
    invoke-interface {v3}, Ljava/lang/AutoCloseable;->close()V

    .line 73
    .line 74
    .line 75
    goto :goto_1

    .line 76
    :cond_1
    instance-of v4, v3, Ljava/util/concurrent/ExecutorService;

    .line 77
    .line 78
    if-eqz v4, :cond_2

    .line 79
    .line 80
    check-cast v3, Ljava/util/concurrent/ExecutorService;

    .line 81
    .line 82
    invoke-static {v3}, La;->r(Ljava/util/concurrent/ExecutorService;)V

    .line 83
    .line 84
    .line 85
    goto :goto_1

    .line 86
    :cond_2
    instance-of v4, v3, Landroid/content/res/TypedArray;

    .line 87
    .line 88
    if-eqz v4, :cond_3

    .line 89
    .line 90
    check-cast v3, Landroid/content/res/TypedArray;

    .line 91
    .line 92
    invoke-virtual {v3}, Landroid/content/res/TypedArray;->recycle()V

    .line 93
    .line 94
    .line 95
    goto :goto_1

    .line 96
    :cond_3
    instance-of v4, v3, Landroid/media/MediaMetadataRetriever;

    .line 97
    .line 98
    if-eqz v4, :cond_4

    .line 99
    .line 100
    check-cast v3, Landroid/media/MediaMetadataRetriever;

    .line 101
    .line 102
    invoke-virtual {v3}, Landroid/media/MediaMetadataRetriever;->release()V

    .line 103
    .line 104
    .line 105
    goto :goto_1

    .line 106
    :cond_4
    instance-of v4, v3, Landroid/media/MediaDrm;

    .line 107
    .line 108
    if-eqz v4, :cond_5

    .line 109
    .line 110
    check-cast v3, Landroid/media/MediaDrm;

    .line 111
    .line 112
    invoke-virtual {v3}, Landroid/media/MediaDrm;->release()V

    .line 113
    .line 114
    .line 115
    goto :goto_1

    .line 116
    :cond_5
    instance-of v4, v3, Landroid/drm/DrmManagerClient;

    .line 117
    .line 118
    if-eqz v4, :cond_6

    .line 119
    .line 120
    check-cast v3, Landroid/drm/DrmManagerClient;

    .line 121
    .line 122
    invoke-virtual {v3}, Landroid/drm/DrmManagerClient;->release()V

    .line 123
    .line 124
    .line 125
    goto :goto_1

    .line 126
    :cond_6
    instance-of v4, v3, Landroid/content/ContentProviderClient;

    .line 127
    .line 128
    if-eqz v4, :cond_7

    .line 129
    .line 130
    check-cast v3, Landroid/content/ContentProviderClient;

    .line 131
    .line 132
    invoke-virtual {v3}, Landroid/content/ContentProviderClient;->release()Z

    .line 133
    .line 134
    .line 135
    goto :goto_1

    .line 136
    :cond_7
    new-instance v3, Ljava/lang/IllegalArgumentException;

    .line 137
    .line 138
    invoke-direct {v3}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 139
    .line 140
    .line 141
    throw v3
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_0
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 142
    :catch_0
    move-exception v3

    .line 143
    :try_start_4
    sget-object v4, Luer;->a:Luey;

    .line 144
    .line 145
    const-string v5, "Cannot close component instance, ignored."

    .line 146
    .line 147
    invoke-virtual {v4, v3, v5}, Luey;->f(Ljava/lang/Throwable;Ljava/lang/String;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 148
    .line 149
    .line 150
    :cond_8
    :goto_1
    goto :goto_0

    .line 151
    :cond_9
    :try_start_5
    iget-object v2, p0, Luer;->e:Ljava/util/Map;

    .line 152
    .line 153
    invoke-interface {v2}, Ljava/util/Map;->clear()V

    .line 154
    .line 155
    .line 156
    sput-object v1, Luer;->c:Luer;

    .line 157
    .line 158
    goto :goto_2

    .line 159
    :catchall_0
    move-exception v2

    .line 160
    iget-object v3, p0, Luer;->e:Ljava/util/Map;

    .line 161
    .line 162
    invoke-interface {v3}, Ljava/util/Map;->clear()V

    .line 163
    .line 164
    .line 165
    sput-object v1, Luer;->c:Luer;

    .line 166
    .line 167
    throw v2
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 168
    :cond_a
    :goto_2
    :try_start_6
    iget v1, p0, Luer;->g:I

    .line 169
    .line 170
    add-int/lit8 v1, v1, -0x1

    .line 171
    .line 172
    iput v1, p0, Luer;->g:I

    .line 173
    .line 174
    monitor-exit v0

    .line 175
    return-void

    .line 176
    :catchall_1
    move-exception v1

    .line 177
    iget v2, p0, Luer;->g:I

    .line 178
    .line 179
    add-int/lit8 v2, v2, -0x1

    .line 180
    .line 181
    iput v2, p0, Luer;->g:I

    .line 182
    .line 183
    throw v1

    .line 184
    :goto_3
    monitor-exit v0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 185
    throw p0

    .line 186
    :catchall_2
    move-exception p0

    .line 187
    goto :goto_3
.end method

.method public final d()V
    .locals 2

    .line 1
    const-class v0, Luer;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget v1, p0, Luer;->g:I

    .line 5
    .line 6
    add-int/lit8 v1, v1, 0x1

    .line 7
    .line 8
    iput v1, p0, Luer;->g:I

    .line 9
    .line 10
    const-class v1, Llug;

    .line 11
    .line 12
    invoke-virtual {p0, v1}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    check-cast p0, Llug;

    .line 17
    .line 18
    sget-object v1, Lufd;->aB:Lufd;

    .line 19
    .line 20
    invoke-interface {p0, v1}, Llug;->d(Lufd;)V

    .line 21
    .line 22
    .line 23
    monitor-exit v0

    .line 24
    return-void

    .line 25
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 26
    throw p0

    .line 27
    :catchall_0
    move-exception p0

    .line 28
    goto :goto_0
.end method
