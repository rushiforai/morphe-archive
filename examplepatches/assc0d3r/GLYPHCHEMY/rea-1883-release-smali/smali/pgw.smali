.class public final Lpgw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/hardware/input/InputManager$InputDeviceListener;
.implements Lqkk;


# static fields
.field public static final a:Lomh;

.field static final b:Lomh;


# instance fields
.field public final c:Ljava/util/concurrent/Executor;

.field private final d:Lj$/util/concurrent/ConcurrentHashMap;

.field private final e:Lpju;

.field private final f:Lomf;

.field private g:Landroid/content/Context;

.field private h:Landroid/hardware/input/InputManager;

.field private volatile i:Lpha;

.field private volatile j:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "pdh_allow_disabled_pk"

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Lpgw;->a:Lomh;

    .line 9
    .line 10
    const-string v0, "disable_pk_when_virtual_device_present"

    .line 11
    .line 12
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Lpgw;->b:Lomh;

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>()V
    .locals 3

    .line 1
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Lnqa;->c()Lycf;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 10
    .line 11
    .line 12
    new-instance v1, Lj$/util/concurrent/ConcurrentHashMap;

    .line 13
    .line 14
    invoke-direct {v1}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 15
    .line 16
    .line 17
    iput-object v1, p0, Lpgw;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 18
    .line 19
    new-instance v1, Lpgv;

    .line 20
    .line 21
    invoke-direct {v1, p0}, Lpgv;-><init>(Lpgw;)V

    .line 22
    .line 23
    .line 24
    iput-object v1, p0, Lpgw;->e:Lpju;

    .line 25
    .line 26
    new-instance v1, Lfhl;

    .line 27
    .line 28
    const/16 v2, 0x13

    .line 29
    .line 30
    invoke-direct {v1, p0, v2}, Lfhl;-><init>(Ljava/lang/Object;I)V

    .line 31
    .line 32
    .line 33
    iput-object v1, p0, Lpgw;->f:Lomf;

    .line 34
    .line 35
    const/4 v1, 0x0

    .line 36
    iput v1, p0, Lpgw;->j:I

    .line 37
    .line 38
    iput-object v0, p0, Lpgw;->c:Ljava/util/concurrent/Executor;

    .line 39
    .line 40
    return-void
.end method

.method private final h(I)V
    .locals 12

    .line 1
    iget-object v0, p0, Lpgw;->h:Landroid/hardware/input/InputManager;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Landroid/hardware/input/InputManager;->getInputDevice(I)Landroid/view/InputDevice;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 v0, 0x0

    .line 11
    :goto_0
    move-object v2, v0

    .line 12
    if-eqz v2, :cond_c

    .line 13
    .line 14
    invoke-virtual {v2}, Landroid/view/InputDevice;->getName()Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    const-string v1, "gboard-vdm-keyboard"

    .line 19
    .line 20
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    const/4 v1, 0x2

    .line 25
    const/4 v3, 0x1

    .line 26
    if-nez v0, :cond_4

    .line 27
    .line 28
    invoke-virtual {v2}, Landroid/view/InputDevice;->getName()Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    const-string v4, "gboard-vdm-keyboard-wk"

    .line 33
    .line 34
    invoke-static {v0, v4}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 35
    .line 36
    .line 37
    move-result v0

    .line 38
    if-nez v0, :cond_4

    .line 39
    .line 40
    const/16 v0, 0x4002

    .line 41
    .line 42
    invoke-virtual {v2, v0}, Landroid/view/InputDevice;->supportsSource(I)Z

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    if-nez v0, :cond_3

    .line 47
    .line 48
    const v0, 0xc002

    .line 49
    .line 50
    .line 51
    invoke-virtual {v2, v0}, Landroid/view/InputDevice;->supportsSource(I)Z

    .line 52
    .line 53
    .line 54
    move-result v0

    .line 55
    if-nez v0, :cond_3

    .line 56
    .line 57
    invoke-virtual {v2}, Landroid/view/InputDevice;->getKeyboardType()I

    .line 58
    .line 59
    .line 60
    move-result v0

    .line 61
    if-eqz v0, :cond_2

    .line 62
    .line 63
    if-eq v0, v3, :cond_1

    .line 64
    .line 65
    if-ne v0, v1, :cond_2

    .line 66
    .line 67
    sget-object v0, Lpgz;->b:Lpgz;

    .line 68
    .line 69
    goto :goto_1

    .line 70
    :cond_1
    sget-object v0, Lpgz;->c:Lpgz;

    .line 71
    .line 72
    goto :goto_1

    .line 73
    :cond_2
    sget-object v0, Lpgz;->e:Lpgz;

    .line 74
    .line 75
    goto :goto_1

    .line 76
    :cond_3
    sget-object v0, Lpgz;->d:Lpgz;

    .line 77
    .line 78
    goto :goto_1

    .line 79
    :cond_4
    sget-object v0, Lpgz;->a:Lpgz;

    .line 80
    .line 81
    :goto_1
    sget v4, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 82
    .line 83
    const/16 v5, 0x1b

    .line 84
    .line 85
    const/4 v6, 0x0

    .line 86
    if-lt v4, v5, :cond_5

    .line 87
    .line 88
    invoke-static {v2}, Ledr$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/InputDevice;)Z

    .line 89
    .line 90
    .line 91
    move-result v4

    .line 92
    if-nez v4, :cond_5

    .line 93
    .line 94
    move v4, v3

    .line 95
    move v3, v6

    .line 96
    goto :goto_2

    .line 97
    :cond_5
    move v4, v3

    .line 98
    :goto_2
    invoke-virtual {v2}, Landroid/view/InputDevice;->getName()Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object v7

    .line 102
    if-nez v7, :cond_6

    .line 103
    .line 104
    sget-object v7, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 105
    .line 106
    invoke-virtual {v2}, Landroid/view/InputDevice;->getVendorId()I

    .line 107
    .line 108
    .line 109
    move-result v8

    .line 110
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 111
    .line 112
    .line 113
    move-result-object v8

    .line 114
    new-array v1, v1, [Ljava/lang/Object;

    .line 115
    .line 116
    aput-object v8, v1, v6

    .line 117
    .line 118
    invoke-virtual {v2}, Landroid/view/InputDevice;->getProductId()I

    .line 119
    .line 120
    .line 121
    move-result v8

    .line 122
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 123
    .line 124
    .line 125
    move-result-object v8

    .line 126
    aput-object v8, v1, v4

    .line 127
    .line 128
    const-string v8, "%d%d"

    .line 129
    .line 130
    invoke-static {v7, v8, v1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 131
    .line 132
    .line 133
    move-result-object v7

    .line 134
    :cond_6
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 135
    .line 136
    const/16 v8, 0x1d

    .line 137
    .line 138
    if-lt v1, v8, :cond_7

    .line 139
    .line 140
    invoke-static {v2}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/InputDevice;)Z

    .line 141
    .line 142
    .line 143
    move-result v1

    .line 144
    if-eqz v1, :cond_7

    .line 145
    .line 146
    move-object v8, v0

    .line 147
    move v1, v5

    .line 148
    move v5, v4

    .line 149
    goto :goto_3

    .line 150
    :cond_7
    move-object v8, v0

    .line 151
    move v1, v5

    .line 152
    move v5, v6

    .line 153
    :goto_3
    new-instance v0, Lpgt;

    .line 154
    .line 155
    move v9, v6

    .line 156
    invoke-virtual {v2}, Landroid/view/InputDevice;->isVirtual()Z

    .line 157
    .line 158
    .line 159
    move-result v6

    .line 160
    invoke-virtual {v2}, Landroid/view/InputDevice;->getKeyboardType()I

    .line 161
    .line 162
    .line 163
    move-result v10

    .line 164
    if-eqz v10, :cond_a

    .line 165
    .line 166
    if-ne v10, v4, :cond_8

    .line 167
    .line 168
    sget-object v10, Lpww;->b:Lrfe;

    .line 169
    .line 170
    invoke-virtual {v2}, Landroid/view/InputDevice;->getName()Ljava/lang/String;

    .line 171
    .line 172
    .line 173
    move-result-object v11

    .line 174
    invoke-virtual {v10, v11}, Lrfh;->k(Ljava/lang/Object;)Z

    .line 175
    .line 176
    .line 177
    move-result v10

    .line 178
    if-eqz v10, :cond_a

    .line 179
    .line 180
    :cond_8
    invoke-virtual {v2}, Landroid/view/InputDevice;->isVirtual()Z

    .line 181
    .line 182
    .line 183
    move-result v10

    .line 184
    if-eqz v10, :cond_9

    .line 185
    .line 186
    sget-object v10, Lmsb;->g:Lomh;

    .line 187
    .line 188
    invoke-interface {v10}, Lomh;->g()Ljava/lang/Object;

    .line 189
    .line 190
    .line 191
    move-result-object v10

    .line 192
    check-cast v10, Ljava/lang/Boolean;

    .line 193
    .line 194
    invoke-virtual {v10}, Ljava/lang/Boolean;->booleanValue()Z

    .line 195
    .line 196
    .line 197
    move-result v10

    .line 198
    if-eqz v10, :cond_a

    .line 199
    .line 200
    :cond_9
    sget v10, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 201
    .line 202
    if-lt v10, v1, :cond_b

    .line 203
    .line 204
    invoke-static {v2}, Ledr$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/InputDevice;)Z

    .line 205
    .line 206
    .line 207
    move-result v1

    .line 208
    if-nez v1, :cond_b

    .line 209
    .line 210
    sget-object v1, Lpgw;->a:Lomh;

    .line 211
    .line 212
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 213
    .line 214
    .line 215
    move-result-object v1

    .line 216
    check-cast v1, Ljava/lang/Boolean;

    .line 217
    .line 218
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 219
    .line 220
    .line 221
    move-result v1

    .line 222
    if-nez v1, :cond_b

    .line 223
    .line 224
    :cond_a
    move-object v4, v7

    .line 225
    move-object v1, v8

    .line 226
    move v7, v9

    .line 227
    goto :goto_4

    .line 228
    :cond_b
    move-object v1, v7

    .line 229
    move v7, v4

    .line 230
    move-object v4, v1

    .line 231
    move-object v1, v8

    .line 232
    :goto_4
    invoke-direct/range {v0 .. v7}, Lpgt;-><init>(Lpgz;Landroid/view/InputDevice;ZLjava/lang/String;ZZZ)V

    .line 233
    .line 234
    .line 235
    iget-object p0, p0, Lpgw;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 236
    .line 237
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 238
    .line 239
    .line 240
    move-result-object p1

    .line 241
    invoke-virtual {p0, p1, v0}, Lj$/util/concurrent/ConcurrentHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 242
    .line 243
    .line 244
    :cond_c
    return-void
.end method

.method private final j(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpgw;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 2
    .line 3
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-virtual {p0, p1}, Lj$/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lpgt;

    .line 12
    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    iget-object p0, p0, Lpgt;->b:Landroid/view/InputDevice;

    .line 16
    .line 17
    invoke-virtual {p0}, Landroid/view/InputDevice;->getName()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method


# virtual methods
.method public final declared-synchronized a(I)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lpgw;->g:Landroid/content/Context;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    monitor-exit p0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    :try_start_1
    invoke-direct {p0, p1}, Lpgw;->h(I)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p0}, Lpgw;->d()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 12
    .line 13
    .line 14
    monitor-exit p0

    .line 15
    :goto_0
    return-void

    .line 16
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 17
    throw p1

    .line 18
    :catchall_0
    move-exception p1

    .line 19
    goto :goto_1
.end method

.method public final declared-synchronized b(I)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lpgw;->g:Landroid/content/Context;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    monitor-exit p0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    :try_start_1
    invoke-direct {p0, p1}, Lpgw;->j(I)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0, p1}, Lpgw;->h(I)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0}, Lpgw;->d()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 15
    .line 16
    .line 17
    monitor-exit p0

    .line 18
    :goto_0
    return-void

    .line 19
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 20
    throw p1

    .line 21
    :catchall_0
    move-exception p1

    .line 22
    goto :goto_1
.end method

.method public final declared-synchronized c(I)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lpgw;->g:Landroid/content/Context;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    monitor-exit p0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    :try_start_1
    invoke-direct {p0, p1}, Lpgw;->j(I)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p0}, Lpgw;->d()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 12
    .line 13
    .line 14
    monitor-exit p0

    .line 15
    :goto_0
    return-void

    .line 16
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 17
    throw p1

    .line 18
    :catchall_0
    move-exception p1

    .line 19
    goto :goto_1
.end method

.method public final declared-synchronized d()V
    .locals 7

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lpgw;->g:Landroid/content/Context;

    .line 3
    .line 4
    if-eqz v0, :cond_4

    .line 5
    .line 6
    iget v0, p0, Lpgw;->j:I

    .line 7
    .line 8
    new-instance v1, Lwza;

    .line 9
    .line 10
    const/4 v2, 0x4

    .line 11
    invoke-direct {v1, v2}, Lwza;-><init>(I)V

    .line 12
    .line 13
    .line 14
    iget-object v2, p0, Lpgw;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 15
    .line 16
    invoke-virtual {v2}, Lj$/util/concurrent/ConcurrentHashMap;->entrySet()Ljava/util/Set;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 25
    .line 26
    .line 27
    move-result v3

    .line 28
    if-eqz v3, :cond_3

    .line 29
    .line 30
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    check-cast v3, Ljava/util/Map$Entry;

    .line 35
    .line 36
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v4

    .line 40
    check-cast v4, Lpgt;

    .line 41
    .line 42
    iget-boolean v5, v4, Lpgt;->f:Z

    .line 43
    .line 44
    if-eqz v5, :cond_1

    .line 45
    .line 46
    iget-object v5, v4, Lpgt;->a:Lpgz;

    .line 47
    .line 48
    sget-object v6, Lpgz;->a:Lpgz;

    .line 49
    .line 50
    if-eq v5, v6, :cond_1

    .line 51
    .line 52
    sget v5, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 53
    .line 54
    const/16 v6, 0x24

    .line 55
    .line 56
    if-le v5, v6, :cond_0

    .line 57
    .line 58
    iget-object v4, v4, Lpgt;->b:Landroid/view/InputDevice;

    .line 59
    .line 60
    invoke-static {v4}, Lvj$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/InputDevice;)I

    .line 61
    .line 62
    .line 63
    move-result v4

    .line 64
    const/4 v5, -0x1

    .line 65
    if-eq v4, v5, :cond_1

    .line 66
    .line 67
    if-eq v4, v0, :cond_1

    .line 68
    .line 69
    goto :goto_1

    .line 70
    :cond_0
    iget-object v4, p0, Lpgw;->i:Lpha;

    .line 71
    .line 72
    sget v5, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 73
    .line 74
    const/16 v6, 0x23

    .line 75
    .line 76
    if-lt v5, v6, :cond_1

    .line 77
    .line 78
    if-eqz v4, :cond_1

    .line 79
    .line 80
    iget-object v4, v4, Lpha;->c:Lxaf;

    .line 81
    .line 82
    invoke-virtual {v4}, Lxaf;->isEmpty()Z

    .line 83
    .line 84
    .line 85
    move-result v5

    .line 86
    if-nez v5, :cond_1

    .line 87
    .line 88
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 89
    .line 90
    .line 91
    move-result-object v5

    .line 92
    invoke-virtual {v4, v5}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 93
    .line 94
    .line 95
    move-result v4

    .line 96
    if-eqz v4, :cond_2

    .line 97
    .line 98
    :cond_1
    invoke-virtual {v1, v3}, Lwza;->g(Ljava/util/Map$Entry;)V

    .line 99
    .line 100
    .line 101
    :cond_2
    :goto_1
    goto :goto_0

    .line 102
    :cond_3
    const/4 v0, 0x1

    .line 103
    invoke-virtual {v1, v0}, Lwza;->f(Z)Lwze;

    .line 104
    .line 105
    .line 106
    move-result-object v0

    .line 107
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 108
    .line 109
    .line 110
    move-result-object v1

    .line 111
    new-instance v2, Lpgy;

    .line 112
    .line 113
    invoke-direct {v2, v0}, Lpgy;-><init>(Ljava/util/Map;)V

    .line 114
    .line 115
    .line 116
    const-string v3, "InputDeviceNotification.notify->NotificationCenter.notify"

    .line 117
    .line 118
    invoke-static {v3}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 119
    .line 120
    .line 121
    :try_start_1
    invoke-virtual {v1, v2}, Lqpm;->k(Lqph;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 122
    .line 123
    .line 124
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 125
    .line 126
    .line 127
    check-cast v0, Lxei;

    .line 128
    .line 129
    invoke-virtual {v0}, Lxei;->d()Lwyn;

    .line 130
    .line 131
    .line 132
    move-result-object v0

    .line 133
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 134
    .line 135
    .line 136
    move-result-object v0

    .line 137
    new-instance v1, Lncd;

    .line 138
    .line 139
    const/4 v2, 0x7

    .line 140
    invoke-direct {v1, v2}, Lncd;-><init>(I)V

    .line 141
    .line 142
    .line 143
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 144
    .line 145
    .line 146
    move-result v0

    .line 147
    iget-object v1, p0, Lpgw;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 148
    .line 149
    invoke-virtual {v1}, Lj$/util/concurrent/ConcurrentHashMap;->values()Ljava/util/Collection;

    .line 150
    .line 151
    .line 152
    move-result-object v1

    .line 153
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 154
    .line 155
    .line 156
    move-result-object v1

    .line 157
    new-instance v2, Lncd;

    .line 158
    .line 159
    const/4 v3, 0x6

    .line 160
    invoke-direct {v2, v3}, Lncd;-><init>(I)V

    .line 161
    .line 162
    .line 163
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 164
    .line 165
    .line 166
    move-result v1

    .line 167
    sget-object v2, Lnqi;->b:Lnqi;

    .line 168
    .line 169
    new-instance v3, Lpgu;

    .line 170
    .line 171
    invoke-direct {v3, v0, v1}, Lpgu;-><init>(ZZ)V

    .line 172
    .line 173
    .line 174
    invoke-interface {v2, v3}, Lycf;->execute(Ljava/lang/Runnable;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 175
    .line 176
    .line 177
    monitor-exit p0

    .line 178
    goto :goto_2

    .line 179
    :catchall_0
    move-exception v0

    .line 180
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 181
    .line 182
    .line 183
    throw v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 184
    :cond_4
    monitor-exit p0

    .line 185
    :goto_2
    return-void

    .line 186
    :goto_3
    :try_start_4
    monitor-exit p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 187
    throw v0

    .line 188
    :catchall_1
    move-exception v0

    .line 189
    goto :goto_3
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 2

    .line 1
    iget p2, p0, Lpgw;->j:I

    .line 2
    .line 3
    new-instance v0, Ljava/lang/StringBuilder;

    .line 4
    .line 5
    const-string v1, "currentDisplayId = "

    .line 6
    .line 7
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    iget-object p2, p0, Lpgw;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 21
    .line 22
    invoke-virtual {p2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p2

    .line 26
    const-string v0, "devices = "

    .line 27
    .line 28
    invoke-virtual {v0, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object p2

    .line 32
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    iget-object p0, p0, Lpgw;->i:Lpha;

    .line 36
    .line 37
    sget p2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 38
    .line 39
    const/16 v0, 0x23

    .line 40
    .line 41
    if-lt p2, v0, :cond_0

    .line 42
    .line 43
    if-eqz p0, :cond_0

    .line 44
    .line 45
    iget-object p0, p0, Lpha;->c:Lxaf;

    .line 46
    .line 47
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    const-string p2, "virtualDisplayIds = "

    .line 56
    .line 57
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    :cond_0
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 65
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final declared-synchronized e(I)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lpgw;->g:Landroid/content/Context;

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget v0, p0, Lpgw;->j:I

    .line 7
    .line 8
    if-eq p1, v0, :cond_0

    .line 9
    .line 10
    iput p1, p0, Lpgw;->j:I

    .line 11
    .line 12
    invoke-virtual {p0}, Lpgw;->d()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 13
    .line 14
    .line 15
    :cond_0
    monitor-exit p0

    .line 16
    return-void

    .line 17
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 18
    throw p1

    .line 19
    :catchall_0
    move-exception p1

    .line 20
    goto :goto_0
.end method

.method public final declared-synchronized g()V
    .locals 5

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 3
    .line 4
    const/16 v1, 0x23

    .line 5
    .line 6
    if-lt v0, v1, :cond_1

    .line 7
    .line 8
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 9
    .line 10
    const/16 v1, 0x24

    .line 11
    .line 12
    if-gt v0, v1, :cond_1

    .line 13
    .line 14
    iget-object v0, p0, Lpgw;->g:Landroid/content/Context;

    .line 15
    .line 16
    if-eqz v0, :cond_1

    .line 17
    .line 18
    sget-object v0, Lpgw;->b:Lomh;

    .line 19
    .line 20
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    check-cast v0, Ljava/lang/Boolean;

    .line 25
    .line 26
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    iget-object v1, p0, Lpgw;->i:Lpha;

    .line 31
    .line 32
    if-eqz v0, :cond_0

    .line 33
    .line 34
    if-nez v1, :cond_1

    .line 35
    .line 36
    new-instance v0, Lpha;

    .line 37
    .line 38
    iget-object v1, p0, Lpgw;->g:Landroid/content/Context;

    .line 39
    .line 40
    iget-object v2, p0, Lpgw;->c:Ljava/util/concurrent/Executor;

    .line 41
    .line 42
    new-instance v3, Lpai;

    .line 43
    .line 44
    const/16 v4, 0xf

    .line 45
    .line 46
    invoke-direct {v3, p0, v4}, Lpai;-><init>(Ljava/lang/Object;I)V

    .line 47
    .line 48
    .line 49
    invoke-direct {v0, v1, v2, v3}, Lpha;-><init>(Landroid/content/Context;Ljava/util/concurrent/Executor;Ljava/lang/Runnable;)V

    .line 50
    .line 51
    .line 52
    iput-object v0, p0, Lpgw;->i:Lpha;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 53
    .line 54
    monitor-exit p0

    .line 55
    goto :goto_0

    .line 56
    :cond_0
    if-eqz v1, :cond_1

    .line 57
    .line 58
    :try_start_1
    iget-object v0, p0, Lpgw;->i:Lpha;

    .line 59
    .line 60
    invoke-virtual {v0}, Lpha;->close()V

    .line 61
    .line 62
    .line 63
    const/4 v0, 0x0

    .line 64
    iput-object v0, p0, Lpgw;->i:Lpha;

    .line 65
    .line 66
    invoke-virtual {p0}, Lpgw;->d()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 67
    .line 68
    .line 69
    monitor-exit p0

    .line 70
    goto :goto_0

    .line 71
    :cond_1
    monitor-exit p0

    .line 72
    :goto_0
    return-void

    .line 73
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 74
    throw v0

    .line 75
    :catchall_0
    move-exception v0

    .line 76
    goto :goto_1
.end method

.method public final declared-synchronized gb(Landroid/content/Context;Lqkv;)V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    const-string p2, "InputDeviceMonitorModule.onCreate"

    .line 3
    .line 4
    invoke-static {p2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 5
    .line 6
    .line 7
    :try_start_1
    iput-object p1, p0, Lpgw;->g:Landroid/content/Context;

    .line 8
    .line 9
    const-string p2, "input"

    .line 10
    .line 11
    invoke-virtual {p1, p2}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    check-cast p1, Landroid/hardware/input/InputManager;

    .line 16
    .line 17
    iput-object p1, p0, Lpgw;->h:Landroid/hardware/input/InputManager;

    .line 18
    .line 19
    if-eqz p1, :cond_0

    .line 20
    .line 21
    new-instance p2, Landroid/os/Handler;

    .line 22
    .line 23
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    invoke-direct {p2, v0}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {p1, p0, p2}, Landroid/hardware/input/InputManager;->registerInputDeviceListener(Landroid/hardware/input/InputManager$InputDeviceListener;Landroid/os/Handler;)V

    .line 31
    .line 32
    .line 33
    :cond_0
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 34
    .line 35
    const/16 p2, 0x23

    .line 36
    .line 37
    if-lt p1, p2, :cond_1

    .line 38
    .line 39
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 40
    .line 41
    const/16 p2, 0x24

    .line 42
    .line 43
    if-gt p1, p2, :cond_1

    .line 44
    .line 45
    sget-object p1, Lpgw;->b:Lomh;

    .line 46
    .line 47
    iget-object p2, p0, Lpgw;->f:Lomf;

    .line 48
    .line 49
    iget-object v0, p0, Lpgw;->c:Ljava/util/concurrent/Executor;

    .line 50
    .line 51
    invoke-interface {p1, p2, v0}, Lomh;->j(Lomf;Ljava/util/concurrent/Executor;)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {p0}, Lpgw;->g()V

    .line 55
    .line 56
    .line 57
    :cond_1
    iget-object p1, p0, Lpgw;->e:Lpju;

    .line 58
    .line 59
    sget-object p2, Lnqi;->a:Lnqi;

    .line 60
    .line 61
    invoke-virtual {p1, p2}, Lpju;->g(Ljava/util/concurrent/Executor;)V

    .line 62
    .line 63
    .line 64
    invoke-static {}, Landroid/view/InputDevice;->getDeviceIds()[I

    .line 65
    .line 66
    .line 67
    move-result-object p1

    .line 68
    array-length p2, p1

    .line 69
    const/4 v0, 0x0

    .line 70
    :goto_0
    if-ge v0, p2, :cond_2

    .line 71
    .line 72
    aget v1, p1, v0

    .line 73
    .line 74
    invoke-direct {p0, v1}, Lpgw;->h(I)V

    .line 75
    .line 76
    .line 77
    add-int/lit8 v0, v0, 0x1

    .line 78
    .line 79
    goto :goto_0

    .line 80
    :cond_2
    invoke-virtual {p0}, Lpgw;->d()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 81
    .line 82
    .line 83
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 84
    .line 85
    .line 86
    monitor-exit p0

    .line 87
    return-void

    .line 88
    :catchall_0
    move-exception p1

    .line 89
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 90
    .line 91
    .line 92
    throw p1

    .line 93
    :goto_1
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 94
    throw p1

    .line 95
    :catchall_1
    move-exception p1

    .line 96
    goto :goto_1
.end method

.method public final declared-synchronized gc()V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    const-string v0, "InputDeviceMonitorModule.onDestroy"

    .line 3
    .line 4
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 5
    .line 6
    .line 7
    const-string v0, "InputDeviceMonitorModule.onDestroy->NotificationCenter.clearNotification"
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 8
    .line 9
    :try_start_1
    iget-object v1, p0, Lpgw;->e:Lpju;

    .line 10
    .line 11
    invoke-virtual {v1}, Lpju;->h()V

    .line 12
    .line 13
    .line 14
    sget-object v1, Lpgw;->b:Lomh;

    .line 15
    .line 16
    iget-object v2, p0, Lpgw;->f:Lomf;

    .line 17
    .line 18
    invoke-interface {v1, v2}, Lomh;->k(Lomf;)V

    .line 19
    .line 20
    .line 21
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 22
    .line 23
    const/16 v2, 0x23

    .line 24
    .line 25
    if-lt v1, v2, :cond_0

    .line 26
    .line 27
    iget-object v1, p0, Lpgw;->i:Lpha;

    .line 28
    .line 29
    if-eqz v1, :cond_0

    .line 30
    .line 31
    iget-object v1, p0, Lpgw;->i:Lpha;

    .line 32
    .line 33
    invoke-virtual {v1}, Lpha;->close()V

    .line 34
    .line 35
    .line 36
    :cond_0
    const/4 v1, 0x0

    .line 37
    iput-object v1, p0, Lpgw;->i:Lpha;

    .line 38
    .line 39
    iput-object v1, p0, Lpgw;->g:Landroid/content/Context;

    .line 40
    .line 41
    iget-object v2, p0, Lpgw;->h:Landroid/hardware/input/InputManager;

    .line 42
    .line 43
    if-eqz v2, :cond_1

    .line 44
    .line 45
    invoke-virtual {v2, p0}, Landroid/hardware/input/InputManager;->unregisterInputDeviceListener(Landroid/hardware/input/InputManager$InputDeviceListener;)V

    .line 46
    .line 47
    .line 48
    :cond_1
    iput-object v1, p0, Lpgw;->h:Landroid/hardware/input/InputManager;

    .line 49
    .line 50
    iget-object v1, p0, Lpgw;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 51
    .line 52
    invoke-virtual {v1}, Lj$/util/concurrent/ConcurrentHashMap;->clear()V

    .line 53
    .line 54
    .line 55
    const/4 v1, 0x0

    .line 56
    iput v1, p0, Lpgw;->j:I

    .line 57
    .line 58
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    const-class v2, Lpgy;

    .line 63
    .line 64
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 65
    .line 66
    .line 67
    :try_start_2
    invoke-virtual {v1, v2}, Lqpm;->h(Ljava/lang/Class;)Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 68
    .line 69
    .line 70
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 71
    .line 72
    .line 73
    :try_start_4
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 74
    .line 75
    .line 76
    monitor-exit p0

    .line 77
    return-void

    .line 78
    :catchall_0
    move-exception v0

    .line 79
    :try_start_5
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 80
    .line 81
    .line 82
    throw v0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 83
    :catchall_1
    move-exception v0

    .line 84
    :try_start_6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 85
    .line 86
    .line 87
    throw v0

    .line 88
    :goto_0
    monitor-exit p0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 89
    throw v0

    .line 90
    :catchall_2
    move-exception v0

    .line 91
    goto :goto_0
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final onInputDeviceAdded(I)V
    .locals 2

    .line 1
    new-instance v0, Lncs;

    .line 2
    .line 3
    const/4 v1, 0x7

    .line 4
    invoke-direct {v0, p0, p1, v1}, Lncs;-><init>(Ljava/lang/Object;II)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lpgw;->c:Ljava/util/concurrent/Executor;

    .line 8
    .line 9
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final onInputDeviceChanged(I)V
    .locals 2

    .line 1
    new-instance v0, Lncs;

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    invoke-direct {v0, p0, p1, v1}, Lncs;-><init>(Ljava/lang/Object;II)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lpgw;->c:Ljava/util/concurrent/Executor;

    .line 8
    .line 9
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final onInputDeviceRemoved(I)V
    .locals 2

    .line 1
    new-instance v0, Lncs;

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    invoke-direct {v0, p0, p1, v1}, Lncs;-><init>(Ljava/lang/Object;II)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lpgw;->c:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
