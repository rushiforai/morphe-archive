.class public final Lyqz;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljava/lang/Object;

.field public static final b:Ljava/util/Map;


# instance fields
.field public final c:Landroid/content/Context;

.field public final d:Lyrs;

.field public final e:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final f:Lyuk;

.field public final g:Ljava/util/List;

.field private final h:Ljava/lang/String;

.field private final i:Lyrc;

.field private final j:Ljava/util/concurrent/atomic/AtomicBoolean;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Ljava/lang/Object;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lyqz;->a:Ljava/lang/Object;

    .line 7
    .line 8
    new-instance v0, Lazo;

    .line 9
    .line 10
    invoke-direct {v0}, Lazo;-><init>()V

    .line 11
    .line 12
    .line 13
    sput-object v0, Lyqz;->b:Ljava/util/Map;

    .line 14
    .line 15
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ljava/lang/String;Lyrc;)V
    .locals 8

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lyqz;->e:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 11
    .line 12
    new-instance v2, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 13
    .line 14
    invoke-direct {v2}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>()V

    .line 15
    .line 16
    .line 17
    iput-object v2, p0, Lyqz;->j:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 18
    .line 19
    new-instance v2, Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 20
    .line 21
    invoke-direct {v2}, Ljava/util/concurrent/CopyOnWriteArrayList;-><init>()V

    .line 22
    .line 23
    .line 24
    iput-object v2, p0, Lyqz;->g:Ljava/util/List;

    .line 25
    .line 26
    new-instance v3, Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 27
    .line 28
    invoke-direct {v3}, Ljava/util/concurrent/CopyOnWriteArrayList;-><init>()V

    .line 29
    .line 30
    .line 31
    iput-object p1, p0, Lyqz;->c:Landroid/content/Context;

    .line 32
    .line 33
    invoke-static {p2}, Llqe;->as(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    iput-object p2, p0, Lyqz;->h:Ljava/lang/String;

    .line 37
    .line 38
    iput-object p3, p0, Lyqz;->i:Lyrc;

    .line 39
    .line 40
    sget-object p2, Lyur;->a:Lyrd;

    .line 41
    .line 42
    const-string v3, "Firebase"

    .line 43
    .line 44
    invoke-static {v3}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    const-string v3, "ComponentDiscovery"

    .line 48
    .line 49
    invoke-static {v3}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    new-instance v3, Lzww;

    .line 53
    .line 54
    const-class v4, Lcom/google/firebase/components/ComponentDiscoveryService;

    .line 55
    .line 56
    invoke-direct {v3, v4}, Lzww;-><init>(Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    invoke-static {p1, v3}, Lxku;->T(Ljava/lang/Object;Lzww;)Ljava/util/List;

    .line 60
    .line 61
    .line 62
    move-result-object v3

    .line 63
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 64
    .line 65
    .line 66
    const-string v4, "Runtime"

    .line 67
    .line 68
    invoke-static {v4}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    sget-object v4, Lysq;->a:Lysq;

    .line 72
    .line 73
    new-instance v4, Ljava/util/ArrayList;

    .line 74
    .line 75
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 76
    .line 77
    .line 78
    new-instance v5, Ljava/util/ArrayList;

    .line 79
    .line 80
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 81
    .line 82
    .line 83
    invoke-interface {v4, v3}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 84
    .line 85
    .line 86
    new-instance v3, Lcom/google/firebase/FirebaseCommonRegistrar;

    .line 87
    .line 88
    invoke-direct {v3}, Lcom/google/firebase/FirebaseCommonRegistrar;-><init>()V

    .line 89
    .line 90
    .line 91
    new-instance v6, Lyrr;

    .line 92
    .line 93
    invoke-direct {v6, v3, v1}, Lyrr;-><init>(Ljava/lang/Object;I)V

    .line 94
    .line 95
    .line 96
    invoke-interface {v4, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 97
    .line 98
    .line 99
    new-instance v3, Lcom/google/firebase/concurrent/ExecutorsRegistrar;

    .line 100
    .line 101
    invoke-direct {v3}, Lcom/google/firebase/concurrent/ExecutorsRegistrar;-><init>()V

    .line 102
    .line 103
    .line 104
    new-instance v6, Lyrr;

    .line 105
    .line 106
    invoke-direct {v6, v3, v1}, Lyrr;-><init>(Ljava/lang/Object;I)V

    .line 107
    .line 108
    .line 109
    invoke-interface {v4, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 110
    .line 111
    .line 112
    new-array v3, v1, [Ljava/lang/Class;

    .line 113
    .line 114
    new-instance v6, Lyrk;

    .line 115
    .line 116
    const-class v7, Landroid/content/Context;

    .line 117
    .line 118
    invoke-direct {v6, v7, v3}, Lyrk;-><init>(Ljava/lang/Class;[Ljava/lang/Class;)V

    .line 119
    .line 120
    .line 121
    new-instance v3, Lyrj;

    .line 122
    .line 123
    invoke-direct {v3, p1, v1}, Lyrj;-><init>(Ljava/lang/Object;I)V

    .line 124
    .line 125
    .line 126
    iput-object v3, v6, Lyrk;->d:Ljava/lang/Object;

    .line 127
    .line 128
    invoke-virtual {v6}, Lyrk;->a()Lyrl;

    .line 129
    .line 130
    .line 131
    move-result-object v3

    .line 132
    invoke-interface {v5, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 133
    .line 134
    .line 135
    new-array v3, v1, [Ljava/lang/Class;

    .line 136
    .line 137
    new-instance v6, Lyrk;

    .line 138
    .line 139
    const-class v7, Lyqz;

    .line 140
    .line 141
    invoke-direct {v6, v7, v3}, Lyrk;-><init>(Ljava/lang/Class;[Ljava/lang/Class;)V

    .line 142
    .line 143
    .line 144
    new-instance v3, Lyrj;

    .line 145
    .line 146
    invoke-direct {v3, p0, v1}, Lyrj;-><init>(Ljava/lang/Object;I)V

    .line 147
    .line 148
    .line 149
    iput-object v3, v6, Lyrk;->d:Ljava/lang/Object;

    .line 150
    .line 151
    invoke-virtual {v6}, Lyrk;->a()Lyrl;

    .line 152
    .line 153
    .line 154
    move-result-object v3

    .line 155
    invoke-interface {v5, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 156
    .line 157
    .line 158
    const-class v3, Lyrc;

    .line 159
    .line 160
    new-array v6, v1, [Ljava/lang/Class;

    .line 161
    .line 162
    new-instance v7, Lyrk;

    .line 163
    .line 164
    invoke-direct {v7, v3, v6}, Lyrk;-><init>(Ljava/lang/Class;[Ljava/lang/Class;)V

    .line 165
    .line 166
    .line 167
    new-instance v3, Lyrj;

    .line 168
    .line 169
    invoke-direct {v3, p3, v1}, Lyrj;-><init>(Ljava/lang/Object;I)V

    .line 170
    .line 171
    .line 172
    iput-object v3, v7, Lyrk;->d:Ljava/lang/Object;

    .line 173
    .line 174
    invoke-virtual {v7}, Lyrk;->a()Lyrl;

    .line 175
    .line 176
    .line 177
    move-result-object p3

    .line 178
    invoke-interface {v5, p3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 179
    .line 180
    .line 181
    new-instance p3, Lyus;

    .line 182
    .line 183
    invoke-direct {p3, v1}, Lyus;-><init>(I)V

    .line 184
    .line 185
    .line 186
    const-class v3, Landroid/os/UserManager;

    .line 187
    .line 188
    invoke-virtual {p1, v3}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    .line 189
    .line 190
    .line 191
    move-result-object p1

    .line 192
    check-cast p1, Landroid/os/UserManager;

    .line 193
    .line 194
    invoke-static {p1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/os/UserManager;)Z

    .line 195
    .line 196
    .line 197
    move-result p1

    .line 198
    if-eqz p1, :cond_0

    .line 199
    .line 200
    sget-object p1, Lyur;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 201
    .line 202
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 203
    .line 204
    .line 205
    move-result p1

    .line 206
    if-eqz p1, :cond_0

    .line 207
    .line 208
    new-array p1, v1, [Ljava/lang/Class;

    .line 209
    .line 210
    new-instance v3, Lyrk;

    .line 211
    .line 212
    const-class v6, Lyrd;

    .line 213
    .line 214
    invoke-direct {v3, v6, p1}, Lyrk;-><init>(Ljava/lang/Class;[Ljava/lang/Class;)V

    .line 215
    .line 216
    .line 217
    new-instance p1, Lyrj;

    .line 218
    .line 219
    invoke-direct {p1, p2, v1}, Lyrj;-><init>(Ljava/lang/Object;I)V

    .line 220
    .line 221
    .line 222
    iput-object p1, v3, Lyrk;->d:Ljava/lang/Object;

    .line 223
    .line 224
    invoke-virtual {v3}, Lyrk;->a()Lyrl;

    .line 225
    .line 226
    .line 227
    move-result-object p1

    .line 228
    invoke-interface {v5, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 229
    .line 230
    .line 231
    :cond_0
    new-instance p1, Lyrs;

    .line 232
    .line 233
    invoke-direct {p1, v4, v5, p3}, Lyrs;-><init>(Ljava/lang/Iterable;Ljava/util/Collection;Lyro;)V

    .line 234
    .line 235
    .line 236
    iput-object p1, p0, Lyqz;->d:Lyrs;

    .line 237
    .line 238
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 239
    .line 240
    .line 241
    new-instance p2, Lysf;

    .line 242
    .line 243
    const-class p3, Lyse;

    .line 244
    .line 245
    const-class v1, Lyug;

    .line 246
    .line 247
    invoke-direct {p2, p3, v1}, Lysf;-><init>(Ljava/lang/Class;Ljava/lang/Class;)V

    .line 248
    .line 249
    .line 250
    invoke-interface {p1, p2}, Lyrm;->a(Lysf;)Lyuk;

    .line 251
    .line 252
    .line 253
    move-result-object p1

    .line 254
    iput-object p1, p0, Lyqz;->f:Lyuk;

    .line 255
    .line 256
    new-instance p1, Ladxy;

    .line 257
    .line 258
    invoke-direct {p1, p0}, Ladxy;-><init>(Ljava/lang/Object;)V

    .line 259
    .line 260
    .line 261
    invoke-virtual {p0}, Lyqz;->d()V

    .line 262
    .line 263
    .line 264
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 265
    .line 266
    .line 267
    move-result p0

    .line 268
    if-eqz p0, :cond_1

    .line 269
    .line 270
    sget-object p0, Llkk;->a:Llkk;

    .line 271
    .line 272
    invoke-virtual {p0}, Llkk;->c()Z

    .line 273
    .line 274
    .line 275
    :cond_1
    invoke-interface {v2, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 276
    .line 277
    .line 278
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 279
    .line 280
    .line 281
    return-void
.end method

.method public static a()Lyqz;
    .locals 5

    .line 1
    const-string v0, "Default FirebaseApp is not initialized in this process "

    .line 2
    .line 3
    sget-object v1, Lyqz;->a:Ljava/lang/Object;

    .line 4
    .line 5
    monitor-enter v1

    .line 6
    :try_start_0
    sget-object v2, Lyqz;->b:Ljava/util/Map;

    .line 7
    .line 8
    const-string v3, "[DEFAULT]"

    .line 9
    .line 10
    invoke-interface {v2, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    check-cast v2, Lyqz;

    .line 15
    .line 16
    if-eqz v2, :cond_0

    .line 17
    .line 18
    iget-object v0, v2, Lyqz;->f:Lyuk;

    .line 19
    .line 20
    invoke-interface {v0}, Lyuk;->a()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    check-cast v0, Lyug;

    .line 25
    .line 26
    invoke-virtual {v0}, Lyug;->a()V

    .line 27
    .line 28
    .line 29
    monitor-exit v1

    .line 30
    return-object v2

    .line 31
    :cond_0
    new-instance v2, Ljava/lang/IllegalStateException;

    .line 32
    .line 33
    invoke-static {}, Llqd;->a()Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    new-instance v4, Ljava/lang/StringBuilder;

    .line 38
    .line 39
    invoke-direct {v4, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 43
    .line 44
    .line 45
    const-string v0, ". Make sure to call FirebaseApp.initializeApp(Context) first."

    .line 46
    .line 47
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 48
    .line 49
    .line 50
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    invoke-direct {v2, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    throw v2

    .line 58
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 59
    throw v0

    .line 60
    :catchall_0
    move-exception v0

    .line 61
    goto :goto_0
.end method


# virtual methods
.method public final b()Lyrc;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lyqz;->d()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lyqz;->i:Lyrc;

    .line 5
    .line 6
    return-object p0
.end method

.method public final c()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lyqz;->d()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lyqz;->h:Ljava/lang/String;

    .line 5
    .line 6
    return-object p0
.end method

.method public final d()V
    .locals 1

    .line 1
    iget-object p0, p0, Lyqz;->j:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    return-void

    .line 10
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 11
    .line 12
    const-string v0, "FirebaseApp was deleted"

    .line 13
    .line 14
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    throw p0
.end method

.method public final e()V
    .locals 3

    .line 1
    iget-object v0, p0, Lyqz;->c:Landroid/content/Context;

    .line 2
    .line 3
    const-class v1, Landroid/os/UserManager;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    check-cast v1, Landroid/os/UserManager;

    .line 10
    .line 11
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/os/UserManager;)Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    const-string v2, "FirebaseApp"

    .line 16
    .line 17
    if-nez v1, :cond_0

    .line 18
    .line 19
    invoke-virtual {p0}, Lyqz;->c()Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    const-string v1, "Device in Direct Boot Mode: postponing initialization of Firebase APIs for app "

    .line 28
    .line 29
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    invoke-static {v2, p0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 34
    .line 35
    .line 36
    sget-object p0, Lyqy;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 37
    .line 38
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    if-nez v1, :cond_1

    .line 43
    .line 44
    new-instance v1, Lyqy;

    .line 45
    .line 46
    invoke-direct {v1, v0}, Lyqy;-><init>(Landroid/content/Context;)V

    .line 47
    .line 48
    .line 49
    invoke-static {p0, v1}, La;->x(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;)Z

    .line 50
    .line 51
    .line 52
    move-result p0

    .line 53
    if-eqz p0, :cond_1

    .line 54
    .line 55
    new-instance p0, Landroid/content/IntentFilter;

    .line 56
    .line 57
    const-string v2, "android.intent.action.USER_UNLOCKED"

    .line 58
    .line 59
    invoke-direct {p0, v2}, Landroid/content/IntentFilter;-><init>(Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {v0, v1, p0}, Landroid/content/Context;->registerReceiver(Landroid/content/BroadcastReceiver;Landroid/content/IntentFilter;)Landroid/content/Intent;

    .line 63
    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_0
    invoke-virtual {p0}, Lyqz;->c()Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    const-string v1, "Device unlocked: initializing all Firebase APIs for app "

    .line 75
    .line 76
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    invoke-static {v2, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 81
    .line 82
    .line 83
    iget-object v0, p0, Lyqz;->d:Lyrs;

    .line 84
    .line 85
    invoke-virtual {p0}, Lyqz;->c()Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object v1

    .line 89
    const-string v2, "[DEFAULT]"

    .line 90
    .line 91
    invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 92
    .line 93
    .line 94
    move-result v1

    .line 95
    invoke-virtual {v0, v1}, Lyrs;->g(Z)V

    .line 96
    .line 97
    .line 98
    iget-object p0, p0, Lyqz;->f:Lyuk;

    .line 99
    .line 100
    invoke-interface {p0}, Lyuk;->a()Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object p0

    .line 104
    check-cast p0, Lyug;

    .line 105
    .line 106
    invoke-virtual {p0}, Lyug;->a()V

    .line 107
    .line 108
    .line 109
    :cond_1
    :goto_0
    return-void
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    instance-of v0, p1, Lyqz;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    iget-object p0, p0, Lyqz;->h:Ljava/lang/String;

    .line 8
    .line 9
    check-cast p1, Lyqz;

    .line 10
    .line 11
    invoke-virtual {p1}, Lyqz;->c()Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    :goto_0
    return p0
.end method

.method public final hashCode()I
    .locals 0

    .line 1
    iget-object p0, p0, Lyqz;->h:Ljava/lang/String;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/lang/String;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string v1, "name"

    .line 7
    .line 8
    iget-object v2, p0, Lyqz;->h:Ljava/lang/String;

    .line 9
    .line 10
    invoke-static {v1, v2, v0}, Llqe;->ay(Ljava/lang/String;Ljava/lang/Object;Ljava/util/List;)V

    .line 11
    .line 12
    .line 13
    const-string v1, "options"

    .line 14
    .line 15
    iget-object v2, p0, Lyqz;->i:Lyrc;

    .line 16
    .line 17
    invoke-static {v1, v2, v0}, Llqe;->ay(Ljava/lang/String;Ljava/lang/Object;Ljava/util/List;)V

    .line 18
    .line 19
    .line 20
    invoke-static {v0, p0}, Llqe;->ax(Ljava/util/List;Ljava/lang/Object;)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    return-object p0
.end method
