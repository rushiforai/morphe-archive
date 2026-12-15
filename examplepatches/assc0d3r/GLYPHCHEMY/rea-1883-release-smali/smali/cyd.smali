.class public final Lcyd;
.super Lcwj;
.source "PG"


# static fields
.field public static final a:Ljava/lang/Object;

.field private static l:Lcyd;

.field private static m:Lcyd;


# instance fields
.field public b:Landroid/content/Context;

.field public c:Lcvf;

.field public d:Landroidx/work/impl/WorkDatabase;

.field public e:Ljava/util/List;

.field public f:Lcxc;

.field public g:Z

.field public h:Landroid/content/BroadcastReceiver$PendingResult;

.field public i:Lvet;

.field public final j:Lvet;

.field public k:Llut;

.field private final n:Ladci;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "WorkManagerImpl"

    .line 2
    .line 3
    invoke-static {v0}, Lcvy;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    sput-object v0, Lcyd;->l:Lcyd;

    .line 8
    .line 9
    sput-object v0, Lcyd;->m:Lcyd;

    .line 10
    .line 11
    new-instance v0, Ljava/lang/Object;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 14
    .line 15
    .line 16
    sput-object v0, Lcyd;->a:Ljava/lang/Object;

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lcvf;Lvet;Landroidx/work/impl/WorkDatabase;Ljava/util/List;Lcxc;Lvet;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Lcwj;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lcyd;->g:Z

    .line 6
    .line 7
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    invoke-static {p1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;)Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-nez v1, :cond_7

    .line 16
    .line 17
    new-instance v1, Lcvy;

    .line 18
    .line 19
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 20
    .line 21
    .line 22
    sget-object v2, Lcvy;->a:Ljava/lang/Object;

    .line 23
    .line 24
    monitor-enter v2

    .line 25
    :try_start_0
    sget-object v3, Lcvy;->b:Lcvy;

    .line 26
    .line 27
    if-nez v3, :cond_0

    .line 28
    .line 29
    sput-object v1, Lcvy;->b:Lcvy;

    .line 30
    .line 31
    :cond_0
    monitor-exit v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 32
    iput-object p1, p0, Lcyd;->b:Landroid/content/Context;

    .line 33
    .line 34
    iput-object p3, p0, Lcyd;->i:Lvet;

    .line 35
    .line 36
    iput-object p4, p0, Lcyd;->d:Landroidx/work/impl/WorkDatabase;

    .line 37
    .line 38
    iput-object p6, p0, Lcyd;->f:Lcxc;

    .line 39
    .line 40
    iput-object p7, p0, Lcyd;->j:Lvet;

    .line 41
    .line 42
    iput-object p2, p0, Lcyd;->c:Lcvf;

    .line 43
    .line 44
    iput-object p5, p0, Lcyd;->e:Ljava/util/List;

    .line 45
    .line 46
    iget-object p6, p3, Lvet;->a:Ljava/lang/Object;

    .line 47
    .line 48
    iput-object p6, p0, Lcyd;->n:Ladci;

    .line 49
    .line 50
    new-instance p6, Llut;

    .line 51
    .line 52
    iget-object p7, p0, Lcyd;->d:Landroidx/work/impl/WorkDatabase;

    .line 53
    .line 54
    const/4 v1, 0x0

    .line 55
    invoke-direct {p6, p7, v1}, Llut;-><init>(Ljava/lang/Object;[B)V

    .line 56
    .line 57
    .line 58
    iput-object p6, p0, Lcyd;->k:Llut;

    .line 59
    .line 60
    iget-object p6, p0, Lcyd;->f:Lcxc;

    .line 61
    .line 62
    iget-object p3, p3, Lvet;->d:Ljava/lang/Object;

    .line 63
    .line 64
    sget v2, Lcxh;->a:I

    .line 65
    .line 66
    new-instance v2, Lcxf;

    .line 67
    .line 68
    invoke-direct {v2, p3, p7, p5, p2}, Lcxf;-><init>(Ljava/util/concurrent/Executor;Landroidx/work/impl/WorkDatabase;Ljava/util/List;Lcvf;)V

    .line 69
    .line 70
    .line 71
    invoke-virtual {p6, v2}, Lcxc;->c(Lcwq;)V

    .line 72
    .line 73
    .line 74
    check-cast p5, Lacvd;

    .line 75
    .line 76
    invoke-virtual {p5, v0}, Lacvd;->listIterator(I)Ljava/util/ListIterator;

    .line 77
    .line 78
    .line 79
    move-result-object p3

    .line 80
    :goto_0
    invoke-interface {p3}, Ljava/util/Iterator;->hasNext()Z

    .line 81
    .line 82
    .line 83
    move-result p5

    .line 84
    if-eqz p5, :cond_2

    .line 85
    .line 86
    invoke-interface {p3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object p5

    .line 90
    check-cast p5, Lcxe;

    .line 91
    .line 92
    instance-of p6, p5, Lcwr;

    .line 93
    .line 94
    if-eqz p6, :cond_1

    .line 95
    .line 96
    iget-object p6, p0, Lcyd;->f:Lcxc;

    .line 97
    .line 98
    check-cast p5, Lcwr;

    .line 99
    .line 100
    iget-object p7, p6, Lcxc;->l:Ljava/lang/Object;

    .line 101
    .line 102
    monitor-enter p7

    .line 103
    :try_start_1
    iget-object p6, p6, Lcxc;->k:Ljava/util/List;

    .line 104
    .line 105
    invoke-interface {p6, p5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 106
    .line 107
    .line 108
    monitor-exit p7

    .line 109
    goto :goto_2

    .line 110
    :goto_1
    monitor-exit p7
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 111
    throw p0

    .line 112
    :catchall_0
    move-exception p0

    .line 113
    goto :goto_1

    .line 114
    :cond_1
    :goto_2
    goto :goto_0

    .line 115
    :cond_2
    iget-object p3, p0, Lcyd;->i:Lvet;

    .line 116
    .line 117
    new-instance p5, Ldbz;

    .line 118
    .line 119
    invoke-direct {p5, p1, p0}, Ldbz;-><init>(Landroid/content/Context;Lcyd;)V

    .line 120
    .line 121
    .line 122
    invoke-virtual {p3, p5}, Lvet;->g(Ljava/lang/Runnable;)V

    .line 123
    .line 124
    .line 125
    iget-object p1, p0, Lcyd;->n:Ladci;

    .line 126
    .line 127
    iget-object p0, p0, Lcyd;->b:Landroid/content/Context;

    .line 128
    .line 129
    sget-object p3, Lcxn;->a:Ljava/lang/String;

    .line 130
    .line 131
    if-nez p1, :cond_3

    .line 132
    .line 133
    const-string p3, "<this>"

    .line 134
    .line 135
    invoke-static {p3}, Lacyo;->i(Ljava/lang/String;)V

    .line 136
    .line 137
    .line 138
    :cond_3
    if-nez p0, :cond_4

    .line 139
    .line 140
    const-string p3, "appContext"

    .line 141
    .line 142
    invoke-static {p3}, Lacyo;->i(Ljava/lang/String;)V

    .line 143
    .line 144
    .line 145
    :cond_4
    if-nez p4, :cond_5

    .line 146
    .line 147
    const-string p3, "db"

    .line 148
    .line 149
    invoke-static {p3}, Lacyo;->i(Ljava/lang/String;)V

    .line 150
    .line 151
    .line 152
    :cond_5
    invoke-static {p0, p2}, Ldcf;->a(Landroid/content/Context;Lcvf;)Z

    .line 153
    .line 154
    .line 155
    move-result p2

    .line 156
    if-eqz p2, :cond_6

    .line 157
    .line 158
    invoke-static {p0}, Lcvf;->a(Landroid/content/Context;)V

    .line 159
    .line 160
    .line 161
    invoke-virtual {p4}, Landroidx/work/impl/WorkDatabase;->E()Ldbh;

    .line 162
    .line 163
    .line 164
    move-result-object p2

    .line 165
    invoke-interface {p2}, Ldbh;->k()Ladhd;

    .line 166
    .line 167
    .line 168
    move-result-object p2

    .line 169
    new-instance p3, Lcxl;

    .line 170
    .line 171
    invoke-direct {p3, v1}, Lcxl;-><init>(Lacvx;)V

    .line 172
    .line 173
    .line 174
    new-instance p3, Lnbw;

    .line 175
    .line 176
    const/4 p4, 0x2

    .line 177
    invoke-direct {p3, p2, p4}, Lnbw;-><init>(Ljava/lang/Object;I)V

    .line 178
    .line 179
    .line 180
    const/4 p2, -0x1

    .line 181
    invoke-static {p3, p2}, Laegz;->y(Ladhd;I)Ladhd;

    .line 182
    .line 183
    .line 184
    move-result-object p2

    .line 185
    invoke-static {p2}, Ladhi;->a(Ladhd;)Ladhd;

    .line 186
    .line 187
    .line 188
    move-result-object p2

    .line 189
    new-instance p3, Lcxm;

    .line 190
    .line 191
    invoke-direct {p3, p0, v1}, Lcxm;-><init>(Landroid/content/Context;Lacvx;)V

    .line 192
    .line 193
    .line 194
    new-instance p0, Ladhm;

    .line 195
    .line 196
    invoke-direct {p0, p2, p3, p4}, Ladhm;-><init>(Ladhd;Ljava/lang/Object;I)V

    .line 197
    .line 198
    .line 199
    new-instance p2, Lbtr;

    .line 200
    .line 201
    const/16 p3, 0xc

    .line 202
    .line 203
    invoke-direct {p2, p0, v1, p3}, Lbtr;-><init>(Ladhd;Lacvx;I)V

    .line 204
    .line 205
    .line 206
    const/4 p0, 0x3

    .line 207
    invoke-static {p1, v1, v0, p2, p0}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 208
    .line 209
    .line 210
    :cond_6
    return-void

    .line 211
    :goto_3
    :try_start_2
    monitor-exit v2
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 212
    throw p0

    .line 213
    :catchall_1
    move-exception p0

    .line 214
    goto :goto_3

    .line 215
    :cond_7
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 216
    .line 217
    const-string p1, "Cannot initialize WorkManager in direct boot mode"

    .line 218
    .line 219
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 220
    .line 221
    .line 222
    throw p0
.end method

.method public static d(Landroid/content/Context;)Lcyd;
    .locals 2

    .line 1
    sget-object v0, Lcyd;->a:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    monitor-enter v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 5
    :try_start_1
    sget-object v1, Lcyd;->l:Lcyd;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    monitor-exit v0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    sget-object v1, Lcyd;->m:Lcyd;

    .line 12
    .line 13
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 14
    :goto_0
    if-nez v1, :cond_2

    .line 15
    .line 16
    :try_start_2
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    instance-of v1, p0, Lpmy;

    .line 21
    .line 22
    if-eqz v1, :cond_1

    .line 23
    .line 24
    move-object v1, p0

    .line 25
    check-cast v1, Lpmy;

    .line 26
    .line 27
    invoke-virtual {v1}, Lpmy;->c()Lcvf;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    invoke-static {p0, v1}, Lcyd;->e(Landroid/content/Context;Lcvf;)V

    .line 32
    .line 33
    .line 34
    invoke-static {p0}, Lcyd;->d(Landroid/content/Context;)Lcyd;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    goto :goto_1

    .line 39
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 40
    .line 41
    const-string v1, "WorkManager is not initialized properly.  You have explicitly disabled WorkManagerInitializer in your manifest, have not manually called WorkManager#initialize at this point, and your Application does not implement Configuration.Provider."

    .line 42
    .line 43
    invoke-direct {p0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    throw p0

    .line 47
    :cond_2
    :goto_1
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 48
    return-object v1

    .line 49
    :goto_2
    :try_start_3
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 50
    :try_start_4
    throw p0

    .line 51
    :catchall_0
    move-exception p0

    .line 52
    goto :goto_2

    .line 53
    :goto_3
    monitor-exit v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 54
    throw p0

    .line 55
    :catchall_1
    move-exception p0

    .line 56
    goto :goto_3
.end method

.method public static e(Landroid/content/Context;Lcvf;)V
    .locals 19

    .line 1
    move-object/from16 v2, p1

    .line 2
    .line 3
    sget-object v8, Lcyd;->a:Ljava/lang/Object;

    .line 4
    .line 5
    monitor-enter v8

    .line 6
    :try_start_0
    sget-object v0, Lcyd;->l:Lcyd;

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    sget-object v0, Lcyd;->m:Lcyd;

    .line 11
    .line 12
    if-eqz v0, :cond_10

    .line 13
    .line 14
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 15
    .line 16
    const-string v1, "WorkManager is already initialized.  Did you try to initialize it manually without disabling WorkManagerInitializer? See WorkManager#initialize(Context, Configuration) or the class level Javadoc for more information."

    .line 17
    .line 18
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    throw v0

    .line 22
    :cond_0
    invoke-virtual/range {p0 .. p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 23
    .line 24
    .line 25
    move-result-object v7

    .line 26
    sget-object v0, Lcyd;->m:Lcyd;

    .line 27
    .line 28
    if-nez v0, :cond_f

    .line 29
    .line 30
    const-string v0, "context"

    .line 31
    .line 32
    if-nez v7, :cond_1

    .line 33
    .line 34
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    :cond_1
    new-instance v9, Lvet;

    .line 38
    .line 39
    iget-object v0, v2, Lcvf;->c:Ljava/util/concurrent/Executor;

    .line 40
    .line 41
    invoke-direct {v9, v0}, Lvet;-><init>(Ljava/util/concurrent/Executor;)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {v7}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    const-string v1, "getApplicationContext(...)"

    .line 49
    .line 50
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    iget-object v1, v9, Lvet;->d:Ljava/lang/Object;

    .line 54
    .line 55
    const-string v3, "getSerialTaskExecutor(...)"

    .line 56
    .line 57
    invoke-static {v1, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {v7}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 61
    .line 62
    .line 63
    move-result-object v3

    .line 64
    const v4, 0x7f0500d9

    .line 65
    .line 66
    .line 67
    invoke-virtual {v3, v4}, Landroid/content/res/Resources;->getBoolean(I)Z

    .line 68
    .line 69
    .line 70
    move-result v3

    .line 71
    const-string v4, "context"

    .line 72
    .line 73
    if-nez v0, :cond_2

    .line 74
    .line 75
    invoke-static {v4}, Lacyo;->i(Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    :cond_2
    const-string v4, "queryExecutor"

    .line 79
    .line 80
    if-nez v1, :cond_3

    .line 81
    .line 82
    invoke-static {v4}, Lacyo;->i(Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    :cond_3
    const/4 v4, 0x0

    .line 86
    const/4 v10, 0x1

    .line 87
    if-eqz v3, :cond_5

    .line 88
    .line 89
    const-class v3, Landroidx/work/impl/WorkDatabase;

    .line 90
    .line 91
    const-string v5, "context"

    .line 92
    .line 93
    if-nez v0, :cond_4

    .line 94
    .line 95
    invoke-static {v5}, Lacyo;->i(Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    :cond_4
    new-instance v5, Lcib;

    .line 99
    .line 100
    invoke-direct {v5, v0, v3, v4}, Lcib;-><init>(Landroid/content/Context;Ljava/lang/Class;Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    iput-boolean v10, v5, Lcib;->f:Z

    .line 104
    .line 105
    goto :goto_0

    .line 106
    :cond_5
    const-class v3, Landroidx/work/impl/WorkDatabase;

    .line 107
    .line 108
    const-string v5, "androidx.work.workdb"

    .line 109
    .line 110
    invoke-static {v0, v3, v5}, Lccz;->i(Landroid/content/Context;Ljava/lang/Class;Ljava/lang/String;)Lcib;

    .line 111
    .line 112
    .line 113
    move-result-object v5

    .line 114
    new-instance v3, Lcxp;

    .line 115
    .line 116
    invoke-direct {v3, v0}, Lcxp;-><init>(Landroid/content/Context;)V

    .line 117
    .line 118
    .line 119
    iput-object v3, v5, Lcib;->e:Lclc;

    .line 120
    .line 121
    :goto_0
    const-string v3, "executor"

    .line 122
    .line 123
    if-nez v1, :cond_6

    .line 124
    .line 125
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    :cond_6
    iget-object v3, v5, Lcib;->j:Lacwc;

    .line 129
    .line 130
    if-nez v3, :cond_e

    .line 131
    .line 132
    iput-object v1, v5, Lcib;->c:Ljava/util/concurrent/Executor;

    .line 133
    .line 134
    new-instance v1, Lcwo;

    .line 135
    .line 136
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 137
    .line 138
    .line 139
    invoke-virtual {v5, v1}, Lcib;->d(Lcii;)V

    .line 140
    .line 141
    .line 142
    new-array v1, v10, [Lcjs;

    .line 143
    .line 144
    sget-object v3, Lcww;->c:Lcww;

    .line 145
    .line 146
    const/4 v6, 0x0

    .line 147
    aput-object v3, v1, v6

    .line 148
    .line 149
    invoke-virtual {v5, v1}, Lcib;->b([Lcjs;)V

    .line 150
    .line 151
    .line 152
    new-array v1, v10, [Lcjs;

    .line 153
    .line 154
    new-instance v3, Lcxd;

    .line 155
    .line 156
    const/4 v11, 0x2

    .line 157
    const/4 v12, 0x3

    .line 158
    invoke-direct {v3, v0, v11, v12}, Lcxd;-><init>(Landroid/content/Context;II)V

    .line 159
    .line 160
    .line 161
    aput-object v3, v1, v6

    .line 162
    .line 163
    invoke-virtual {v5, v1}, Lcib;->b([Lcjs;)V

    .line 164
    .line 165
    .line 166
    new-array v1, v10, [Lcjs;

    .line 167
    .line 168
    sget-object v3, Lcwx;->c:Lcwx;

    .line 169
    .line 170
    aput-object v3, v1, v6

    .line 171
    .line 172
    invoke-virtual {v5, v1}, Lcib;->b([Lcjs;)V

    .line 173
    .line 174
    .line 175
    new-array v1, v10, [Lcjs;

    .line 176
    .line 177
    sget-object v3, Lcwy;->c:Lcwy;

    .line 178
    .line 179
    aput-object v3, v1, v6

    .line 180
    .line 181
    invoke-virtual {v5, v1}, Lcib;->b([Lcjs;)V

    .line 182
    .line 183
    .line 184
    new-array v1, v10, [Lcjs;

    .line 185
    .line 186
    new-instance v3, Lcxd;

    .line 187
    .line 188
    const/4 v11, 0x5

    .line 189
    const/4 v12, 0x6

    .line 190
    invoke-direct {v3, v0, v11, v12}, Lcxd;-><init>(Landroid/content/Context;II)V

    .line 191
    .line 192
    .line 193
    aput-object v3, v1, v6

    .line 194
    .line 195
    invoke-virtual {v5, v1}, Lcib;->b([Lcjs;)V

    .line 196
    .line 197
    .line 198
    new-array v1, v10, [Lcjs;

    .line 199
    .line 200
    sget-object v3, Lcwz;->c:Lcwz;

    .line 201
    .line 202
    aput-object v3, v1, v6

    .line 203
    .line 204
    invoke-virtual {v5, v1}, Lcib;->b([Lcjs;)V

    .line 205
    .line 206
    .line 207
    new-array v1, v10, [Lcjs;

    .line 208
    .line 209
    sget-object v3, Lcxa;->c:Lcxa;

    .line 210
    .line 211
    aput-object v3, v1, v6

    .line 212
    .line 213
    invoke-virtual {v5, v1}, Lcib;->b([Lcjs;)V

    .line 214
    .line 215
    .line 216
    new-array v1, v10, [Lcjs;

    .line 217
    .line 218
    sget-object v3, Lcxb;->c:Lcxb;

    .line 219
    .line 220
    aput-object v3, v1, v6

    .line 221
    .line 222
    invoke-virtual {v5, v1}, Lcib;->b([Lcjs;)V

    .line 223
    .line 224
    .line 225
    new-array v1, v10, [Lcjs;

    .line 226
    .line 227
    new-instance v3, Lcye;

    .line 228
    .line 229
    invoke-direct {v3, v0}, Lcye;-><init>(Landroid/content/Context;)V

    .line 230
    .line 231
    .line 232
    aput-object v3, v1, v6

    .line 233
    .line 234
    invoke-virtual {v5, v1}, Lcib;->b([Lcjs;)V

    .line 235
    .line 236
    .line 237
    new-array v1, v10, [Lcjs;

    .line 238
    .line 239
    new-instance v3, Lcxd;

    .line 240
    .line 241
    const/16 v11, 0xb

    .line 242
    .line 243
    const/16 v12, 0xa

    .line 244
    .line 245
    invoke-direct {v3, v0, v12, v11}, Lcxd;-><init>(Landroid/content/Context;II)V

    .line 246
    .line 247
    .line 248
    aput-object v3, v1, v6

    .line 249
    .line 250
    invoke-virtual {v5, v1}, Lcib;->b([Lcjs;)V

    .line 251
    .line 252
    .line 253
    new-array v1, v10, [Lcjs;

    .line 254
    .line 255
    sget-object v3, Lcws;->c:Lcws;

    .line 256
    .line 257
    aput-object v3, v1, v6

    .line 258
    .line 259
    invoke-virtual {v5, v1}, Lcib;->b([Lcjs;)V

    .line 260
    .line 261
    .line 262
    new-array v1, v10, [Lcjs;

    .line 263
    .line 264
    sget-object v3, Lcwt;->c:Lcwt;

    .line 265
    .line 266
    aput-object v3, v1, v6

    .line 267
    .line 268
    invoke-virtual {v5, v1}, Lcib;->b([Lcjs;)V

    .line 269
    .line 270
    .line 271
    new-array v1, v10, [Lcjs;

    .line 272
    .line 273
    sget-object v3, Lcwu;->c:Lcwu;

    .line 274
    .line 275
    aput-object v3, v1, v6

    .line 276
    .line 277
    invoke-virtual {v5, v1}, Lcib;->b([Lcjs;)V

    .line 278
    .line 279
    .line 280
    new-array v1, v10, [Lcjs;

    .line 281
    .line 282
    sget-object v3, Lcwv;->c:Lcwv;

    .line 283
    .line 284
    aput-object v3, v1, v6

    .line 285
    .line 286
    invoke-virtual {v5, v1}, Lcib;->b([Lcjs;)V

    .line 287
    .line 288
    .line 289
    new-array v1, v10, [Lcjs;

    .line 290
    .line 291
    new-instance v3, Lcxd;

    .line 292
    .line 293
    const/16 v11, 0x15

    .line 294
    .line 295
    const/16 v13, 0x16

    .line 296
    .line 297
    invoke-direct {v3, v0, v11, v13}, Lcxd;-><init>(Landroid/content/Context;II)V

    .line 298
    .line 299
    .line 300
    aput-object v3, v1, v6

    .line 301
    .line 302
    invoke-virtual {v5, v1}, Lcib;->b([Lcjs;)V

    .line 303
    .line 304
    .line 305
    invoke-virtual {v5}, Lcib;->c()V

    .line 306
    .line 307
    .line 308
    invoke-virtual {v5}, Lcib;->a()Lcig;

    .line 309
    .line 310
    .line 311
    move-result-object v0

    .line 312
    check-cast v0, Landroidx/work/impl/WorkDatabase;

    .line 313
    .line 314
    new-instance v3, Lvet;

    .line 315
    .line 316
    invoke-virtual {v7}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 317
    .line 318
    .line 319
    move-result-object v14

    .line 320
    const-string v1, "getApplicationContext(...)"

    .line 321
    .line 322
    invoke-static {v14, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 323
    .line 324
    .line 325
    new-instance v15, Lczu;

    .line 326
    .line 327
    invoke-virtual {v14}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 328
    .line 329
    .line 330
    move-result-object v1

    .line 331
    const-string v5, "getApplicationContext(...)"

    .line 332
    .line 333
    invoke-static {v1, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 334
    .line 335
    .line 336
    invoke-direct {v15, v1, v9}, Lczu;-><init>(Landroid/content/Context;Lvet;)V

    .line 337
    .line 338
    .line 339
    new-instance v1, Lczw;

    .line 340
    .line 341
    invoke-virtual {v14}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 342
    .line 343
    .line 344
    move-result-object v5

    .line 345
    const-string v6, "getApplicationContext(...)"

    .line 346
    .line 347
    invoke-static {v5, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 348
    .line 349
    .line 350
    invoke-direct {v1, v5, v9}, Lczw;-><init>(Landroid/content/Context;Lvet;)V

    .line 351
    .line 352
    .line 353
    sget v5, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 354
    .line 355
    const/16 v6, 0x1c

    .line 356
    .line 357
    if-ge v5, v6, :cond_8

    .line 358
    .line 359
    invoke-virtual {v14}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 360
    .line 361
    .line 362
    move-result-object v5

    .line 363
    const-string v6, "getApplicationContext(...)"

    .line 364
    .line 365
    invoke-static {v5, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 366
    .line 367
    .line 368
    sget-object v6, Ldad;->a:Ljava/lang/String;

    .line 369
    .line 370
    const-string v6, "context"

    .line 371
    .line 372
    if-nez v5, :cond_7

    .line 373
    .line 374
    invoke-static {v6}, Lacyo;->i(Ljava/lang/String;)V

    .line 375
    .line 376
    .line 377
    :cond_7
    new-instance v6, Ldaf;

    .line 378
    .line 379
    invoke-direct {v6, v5, v9}, Ldaf;-><init>(Landroid/content/Context;Lvet;)V

    .line 380
    .line 381
    .line 382
    move-object/from16 v17, v6

    .line 383
    .line 384
    goto :goto_1

    .line 385
    :cond_8
    move-object/from16 v17, v4

    .line 386
    .line 387
    :goto_1
    new-instance v5, Ldag;

    .line 388
    .line 389
    invoke-virtual {v14}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 390
    .line 391
    .line 392
    move-result-object v6

    .line 393
    const-string v11, "getApplicationContext(...)"

    .line 394
    .line 395
    invoke-static {v6, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 396
    .line 397
    .line 398
    invoke-direct {v5, v6, v9}, Ldag;-><init>(Landroid/content/Context;Lvet;)V

    .line 399
    .line 400
    .line 401
    move-object/from16 v16, v1

    .line 402
    .line 403
    move-object v13, v3

    .line 404
    move-object/from16 v18, v5

    .line 405
    .line 406
    invoke-direct/range {v13 .. v18}, Lvet;-><init>(Landroid/content/Context;Ldab;Lczw;Ldab;Ldab;)V

    .line 407
    .line 408
    .line 409
    new-instance v11, Lcxc;

    .line 410
    .line 411
    invoke-virtual {v7}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 412
    .line 413
    .line 414
    move-result-object v1

    .line 415
    invoke-direct {v11, v1, v2, v9, v0}, Lcxc;-><init>(Landroid/content/Context;Lcvf;Lvet;Landroidx/work/impl/WorkDatabase;)V

    .line 416
    .line 417
    .line 418
    const-string v1, "context"

    .line 419
    .line 420
    if-nez v7, :cond_9

    .line 421
    .line 422
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 423
    .line 424
    .line 425
    :cond_9
    const-string v1, "workDatabase"

    .line 426
    .line 427
    if-nez v0, :cond_a

    .line 428
    .line 429
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 430
    .line 431
    .line 432
    :cond_a
    if-nez v7, :cond_b

    .line 433
    .line 434
    const-string v1, "p0"

    .line 435
    .line 436
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 437
    .line 438
    .line 439
    move-object v1, v4

    .line 440
    goto :goto_2

    .line 441
    :cond_b
    move-object v1, v7

    .line 442
    :goto_2
    if-nez v0, :cond_c

    .line 443
    .line 444
    const-string v3, "p3"

    .line 445
    .line 446
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 447
    .line 448
    .line 449
    :cond_c
    new-instance v14, Lacvd;

    .line 450
    .line 451
    invoke-direct {v14, v12}, Lacvd;-><init>(I)V

    .line 452
    .line 453
    .line 454
    sget v3, Lcxh;->a:I

    .line 455
    .line 456
    move-object v4, v0

    .line 457
    new-instance v0, Lcyx;

    .line 458
    .line 459
    move-object v2, v4

    .line 460
    invoke-static {v1}, Lcyv;->a(Landroid/content/Context;)Landroid/app/job/JobScheduler;

    .line 461
    .line 462
    .line 463
    move-result-object v4

    .line 464
    new-instance v5, Lcyw;

    .line 465
    .line 466
    invoke-static {v1}, Lcvf;->a(Landroid/content/Context;)V

    .line 467
    .line 468
    .line 469
    invoke-direct {v5, v1}, Lcyw;-><init>(Landroid/content/Context;)V

    .line 470
    .line 471
    .line 472
    new-instance v6, Ldbx;

    .line 473
    .line 474
    invoke-direct {v6, v9}, Ldbx;-><init>(Lvet;)V

    .line 475
    .line 476
    .line 477
    move-object/from16 v3, p1

    .line 478
    .line 479
    invoke-direct/range {v0 .. v6}, Lcyx;-><init>(Landroid/content/Context;Landroidx/work/impl/WorkDatabase;Lcvf;Landroid/app/job/JobScheduler;Lcyw;Lcwg;)V

    .line 480
    .line 481
    .line 482
    move-object v12, v2

    .line 483
    sget-object v2, Ldce;->a:Ljava/lang/String;

    .line 484
    .line 485
    if-nez v1, :cond_d

    .line 486
    .line 487
    const-string v2, "context"

    .line 488
    .line 489
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 490
    .line 491
    .line 492
    :cond_d
    invoke-virtual {v1}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 493
    .line 494
    .line 495
    move-result-object v2

    .line 496
    const-string v3, "getPackageManager(...)"

    .line 497
    .line 498
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 499
    .line 500
    .line 501
    new-instance v3, Landroid/content/ComponentName;

    .line 502
    .line 503
    const-class v4, Landroidx/work/impl/background/systemjob/SystemJobService;

    .line 504
    .line 505
    invoke-direct {v3, v1, v4}, Landroid/content/ComponentName;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 506
    .line 507
    .line 508
    sget-object v4, Ldcd;->a:Ldcd;

    .line 509
    .line 510
    invoke-static {v2, v3, v10, v4}, Ldce;->a(Landroid/content/pm/PackageManager;Landroid/content/ComponentName;ZLacxw;)V

    .line 511
    .line 512
    .line 513
    invoke-static {}, Lcvy;->b()V

    .line 514
    .line 515
    .line 516
    invoke-interface {v14, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 517
    .line 518
    .line 519
    new-instance v0, Lcyu;

    .line 520
    .line 521
    new-instance v5, Ljcv;

    .line 522
    .line 523
    invoke-direct {v5, v11, v9}, Ljcv;-><init>(Lcxc;Lvet;)V

    .line 524
    .line 525
    .line 526
    move-object/from16 v2, p1

    .line 527
    .line 528
    move-object v6, v9

    .line 529
    move-object v4, v11

    .line 530
    move-object v3, v13

    .line 531
    invoke-direct/range {v0 .. v6}, Lcyu;-><init>(Landroid/content/Context;Lcvf;Lvet;Lcxc;Ljcv;Lvet;)V

    .line 532
    .line 533
    .line 534
    move-object v13, v3

    .line 535
    move-object v3, v6

    .line 536
    invoke-interface {v14, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 537
    .line 538
    .line 539
    invoke-virtual {v14}, Lacvd;->f()Ljava/util/List;

    .line 540
    .line 541
    .line 542
    move-result-object v5

    .line 543
    new-instance v0, Lcyd;

    .line 544
    .line 545
    invoke-virtual {v7}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 546
    .line 547
    .line 548
    move-result-object v1

    .line 549
    move-object/from16 v2, p1

    .line 550
    .line 551
    move-object v6, v4

    .line 552
    move-object v4, v12

    .line 553
    move-object v7, v13

    .line 554
    invoke-direct/range {v0 .. v7}, Lcyd;-><init>(Landroid/content/Context;Lcvf;Lvet;Landroidx/work/impl/WorkDatabase;Ljava/util/List;Lcxc;Lvet;)V

    .line 555
    .line 556
    .line 557
    sput-object v0, Lcyd;->m:Lcyd;

    .line 558
    .line 559
    goto :goto_3

    .line 560
    :cond_e
    const-string v0, "This builder has already been configured with a CoroutineContext. A RoomDatabasecan only be configured with either an Executor or a CoroutineContext."

    .line 561
    .line 562
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 563
    .line 564
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 565
    .line 566
    .line 567
    throw v1

    .line 568
    :cond_f
    :goto_3
    sput-object v0, Lcyd;->l:Lcyd;

    .line 569
    .line 570
    :cond_10
    monitor-exit v8

    .line 571
    return-void

    .line 572
    :goto_4
    monitor-exit v8
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 573
    throw v0

    .line 574
    :catchall_0
    move-exception v0

    .line 575
    goto :goto_4
.end method


# virtual methods
.method public final a(Ljava/lang/String;)Lcwd;
    .locals 5

    .line 1
    iget-object v0, p0, Lcyd;->c:Lcvf;

    .line 2
    .line 3
    iget-object v0, v0, Lcvf;->p:Lcii;

    .line 4
    .line 5
    iget-object v1, p0, Lcyd;->i:Lvet;

    .line 6
    .line 7
    iget-object v1, v1, Lvet;->d:Ljava/lang/Object;

    .line 8
    .line 9
    const-string v2, "getSerialTaskExecutor(...)"

    .line 10
    .line 11
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    new-instance v2, Lqm;

    .line 15
    .line 16
    const/16 v3, 0x8

    .line 17
    .line 18
    const/4 v4, 0x0

    .line 19
    invoke-direct {v2, p1, p0, v3, v4}, Lqm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 20
    .line 21
    .line 22
    const-string p0, "CancelWorkByName_"

    .line 23
    .line 24
    invoke-virtual {p0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    invoke-static {v0, p0, v1, v2}, Lbou;->aa(Lcii;Ljava/lang/String;Ljava/util/concurrent/Executor;Lacxh;)Lcwd;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    return-object p0
.end method

.method public final b(Ljava/lang/String;ILjava/util/List;)Lcwd;
    .locals 1

    .line 1
    new-instance v0, Lcxo;

    .line 2
    .line 3
    invoke-direct {v0, p0, p1, p2, p3}, Lcxo;-><init>(Lcyd;Ljava/lang/String;ILjava/util/List;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0}, Lcxo;->c()Lcwd;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    return-object p0
.end method

.method public final c(Ljava/lang/String;Lluk;)Lcwd;
    .locals 4

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string v0, "workRequest"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object v0, p0, Lcyd;->c:Lcvf;

    .line 9
    .line 10
    iget-object v0, v0, Lcvf;->p:Lcii;

    .line 11
    .line 12
    iget-object v1, p0, Lcyd;->i:Lvet;

    .line 13
    .line 14
    iget-object v1, v1, Lvet;->d:Ljava/lang/Object;

    .line 15
    .line 16
    const-string v2, "getSerialTaskExecutor(...)"

    .line 17
    .line 18
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    new-instance v2, Lcyh;

    .line 22
    .line 23
    const/4 v3, 0x0

    .line 24
    invoke-direct {v2, p0, p1, p2, v3}, Lcyh;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 25
    .line 26
    .line 27
    const-string p0, "enqueueUniquePeriodic_"

    .line 28
    .line 29
    invoke-virtual {p0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    invoke-static {v0, p0, v1, v2}, Lbou;->aa(Lcii;Ljava/lang/String;Ljava/util/concurrent/Executor;Lacxh;)Lcwd;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    return-object p0
.end method

.method public final f()V
    .locals 2

    .line 1
    sget-object v0, Lcyd;->a:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    const/4 v1, 0x1

    .line 5
    :try_start_0
    iput-boolean v1, p0, Lcyd;->g:Z

    .line 6
    .line 7
    iget-object v1, p0, Lcyd;->h:Landroid/content/BroadcastReceiver$PendingResult;

    .line 8
    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    invoke-virtual {v1}, Landroid/content/BroadcastReceiver$PendingResult;->finish()V

    .line 12
    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    iput-object v1, p0, Lcyd;->h:Landroid/content/BroadcastReceiver$PendingResult;

    .line 16
    .line 17
    :cond_0
    monitor-exit v0

    .line 18
    return-void

    .line 19
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 20
    throw p0

    .line 21
    :catchall_0
    move-exception p0

    .line 22
    goto :goto_0
.end method

.method public final g()V
    .locals 2

    .line 1
    iget-object v0, p0, Lcyd;->c:Lcvf;

    .line 2
    .line 3
    iget-object v0, v0, Lcvf;->p:Lcii;

    .line 4
    .line 5
    new-instance v0, Lmm;

    .line 6
    .line 7
    const/16 v1, 0x14

    .line 8
    .line 9
    invoke-direct {v0, p0, v1}, Lmm;-><init>(Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    const-string p0, "ReschedulingWork"

    .line 13
    .line 14
    invoke-static {}, Lcii;->y()Z

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    if-eqz v1, :cond_0

    .line 19
    .line 20
    :try_start_0
    invoke-static {p0}, Lcii;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    :cond_0
    invoke-interface {v0}, Lacxh;->a()Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 28
    .line 29
    .line 30
    if-eqz v1, :cond_1

    .line 31
    .line 32
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 33
    .line 34
    .line 35
    :cond_1
    return-void

    .line 36
    :catchall_0
    move-exception p0

    .line 37
    if-eqz v1, :cond_2

    .line 38
    .line 39
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 40
    .line 41
    .line 42
    :cond_2
    throw p0
.end method

.method public final h(Ldaz;I)V
    .locals 3

    .line 1
    iget-object v0, p0, Lcyd;->i:Lvet;

    .line 2
    .line 3
    new-instance v1, Ldci;

    .line 4
    .line 5
    iget-object p0, p0, Lcyd;->f:Lcxc;

    .line 6
    .line 7
    new-instance v2, Llut;

    .line 8
    .line 9
    invoke-direct {v2, p1}, Llut;-><init>(Ldaz;)V

    .line 10
    .line 11
    .line 12
    const/4 p1, 0x1

    .line 13
    invoke-direct {v1, p0, v2, p1, p2}, Ldci;-><init>(Lcxc;Llut;ZI)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {v0, v1}, Lvet;->g(Ljava/lang/Runnable;)V

    .line 17
    .line 18
    .line 19
    return-void
.end method
