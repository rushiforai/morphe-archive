.class public final Ltla;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/media/AudioManager$OnAudioFocusChangeListener;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Landroid/os/Handler;

.field public final c:Lqhw;

.field public d:Lswj;

.field private final e:Landroid/content/Context;

.field private final f:Landroid/media/AudioManager;

.field private g:Landroid/media/AudioFocusRequest;

.field private final h:Ltld;

.field private final i:Ljava/util/function/Supplier;

.field private j:Z

.field private k:Landroid/media/AudioManager$OnCommunicationDeviceChangedListener;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/utils/AudioFocusHandler"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ltla;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ljava/util/function/Supplier;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget v0, Lqht;->a:I

    .line 5
    .line 6
    sget-object v0, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 7
    .line 8
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    check-cast v0, Lqhw;

    .line 13
    .line 14
    iput-object v0, p0, Ltla;->c:Lqhw;

    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    iput-boolean v0, p0, Ltla;->j:Z

    .line 18
    .line 19
    iput-object p1, p0, Ltla;->e:Landroid/content/Context;

    .line 20
    .line 21
    const-string v0, "audio"

    .line 22
    .line 23
    invoke-virtual {p1, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Landroid/media/AudioManager;

    .line 28
    .line 29
    iput-object v0, p0, Ltla;->f:Landroid/media/AudioManager;

    .line 30
    .line 31
    iput-object p2, p0, Ltla;->i:Ljava/util/function/Supplier;

    .line 32
    .line 33
    new-instance p2, Ltld;

    .line 34
    .line 35
    invoke-direct {p2, p1}, Ltld;-><init>(Landroid/content/Context;)V

    .line 36
    .line 37
    .line 38
    iput-object p2, p0, Ltla;->h:Ltld;

    .line 39
    .line 40
    new-instance p1, Landroid/os/Handler;

    .line 41
    .line 42
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 43
    .line 44
    .line 45
    move-result-object p2

    .line 46
    invoke-direct {p1, p2}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 47
    .line 48
    .line 49
    iput-object p1, p0, Ltla;->b:Landroid/os/Handler;

    .line 50
    .line 51
    return-void
.end method


# virtual methods
.method public final declared-synchronized a()V
    .locals 6

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Ltla;->j:Z

    .line 3
    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-boolean v0, p0, Ltla;->j:Z

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Ltla;->d:Lswj;

    .line 11
    .line 12
    iget-object v1, p0, Ltla;->b:Landroid/os/Handler;

    .line 13
    .line 14
    invoke-virtual {v1, v0}, Landroid/os/Handler;->removeCallbacksAndMessages(Ljava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {p0}, Ltla;->b()V

    .line 18
    .line 19
    .line 20
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 21
    .line 22
    const-string v2, "AudioFocusHandler.java"

    .line 23
    .line 24
    const/16 v3, 0x1f

    .line 25
    .line 26
    if-lt v1, v3, :cond_0

    .line 27
    .line 28
    iget-object v1, p0, Ltla;->e:Landroid/content/Context;

    .line 29
    .line 30
    invoke-static {v1}, Ltma;->c(Landroid/content/Context;)Z

    .line 31
    .line 32
    .line 33
    move-result v1

    .line 34
    if-eqz v1, :cond_0

    .line 35
    .line 36
    iget-object v1, p0, Ltla;->i:Ljava/util/function/Supplier;

    .line 37
    .line 38
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    check-cast v1, Ljava/lang/Boolean;

    .line 43
    .line 44
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 45
    .line 46
    .line 47
    move-result v1

    .line 48
    if-nez v1, :cond_0

    .line 49
    .line 50
    sget-object v1, Ltla;->a:Lxhg;

    .line 51
    .line 52
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 53
    .line 54
    .line 55
    move-result-object v1

    .line 56
    check-cast v1, Lxhd;

    .line 57
    .line 58
    const-string v3, "com/google/android/libraries/inputmethod/voice/utils/AudioFocusHandler"

    .line 59
    .line 60
    const-string v4, "releaseFocus"

    .line 61
    .line 62
    const/16 v5, 0xd1

    .line 63
    .line 64
    invoke-interface {v1, v3, v4, v5, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    check-cast v1, Lxhd;

    .line 69
    .line 70
    const-string v3, "Clearing communication device."

    .line 71
    .line 72
    invoke-interface {v1, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    iget-object v1, p0, Ltla;->f:Landroid/media/AudioManager;

    .line 76
    .line 77
    invoke-static {v1}, Lpz$$ExternalSyntheticApiModelOutline6;->m(Landroid/media/AudioManager;)V

    .line 78
    .line 79
    .line 80
    :cond_0
    sget-object v1, Ltla;->a:Lxhg;

    .line 81
    .line 82
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 83
    .line 84
    .line 85
    move-result-object v1

    .line 86
    check-cast v1, Lxhd;

    .line 87
    .line 88
    const-string v3, "com/google/android/libraries/inputmethod/voice/utils/AudioFocusHandler"

    .line 89
    .line 90
    const-string v4, "releaseFocus"

    .line 91
    .line 92
    const/16 v5, 0xd5

    .line 93
    .line 94
    invoke-interface {v1, v3, v4, v5, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 95
    .line 96
    .line 97
    move-result-object v1

    .line 98
    check-cast v1, Lxhd;

    .line 99
    .line 100
    const-string v2, "releasing audio focus."

    .line 101
    .line 102
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 103
    .line 104
    .line 105
    iget-object v1, p0, Ltla;->g:Landroid/media/AudioFocusRequest;

    .line 106
    .line 107
    if-eqz v1, :cond_1

    .line 108
    .line 109
    iget-object v2, p0, Ltla;->f:Landroid/media/AudioManager;

    .line 110
    .line 111
    invoke-static {v2, v1}, Lk$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/media/AudioManager;Landroid/media/AudioFocusRequest;)I

    .line 112
    .line 113
    .line 114
    iput-object v0, p0, Ltla;->g:Landroid/media/AudioFocusRequest;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 115
    .line 116
    monitor-exit p0

    .line 117
    goto :goto_0

    .line 118
    :cond_1
    monitor-exit p0

    .line 119
    :goto_0
    return-void

    .line 120
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 121
    throw v0

    .line 122
    :catchall_0
    move-exception v0

    .line 123
    goto :goto_1
.end method

.method public final declared-synchronized b()V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 3
    .line 4
    const/16 v1, 0x1f

    .line 5
    .line 6
    if-lt v0, v1, :cond_0

    .line 7
    .line 8
    iget-object v0, p0, Ltla;->k:Landroid/media/AudioManager$OnCommunicationDeviceChangedListener;

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget-object v1, p0, Ltla;->f:Landroid/media/AudioManager;

    .line 13
    .line 14
    invoke-static {v1, v0}, Lpz$$ExternalSyntheticApiModelOutline6;->m(Landroid/media/AudioManager;Landroid/media/AudioManager$OnCommunicationDeviceChangedListener;)V

    .line 15
    .line 16
    .line 17
    const/4 v0, 0x0

    .line 18
    iput-object v0, p0, Ltla;->k:Landroid/media/AudioManager$OnCommunicationDeviceChangedListener;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 19
    .line 20
    :cond_0
    monitor-exit p0

    .line 21
    return-void

    .line 22
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 23
    throw v0

    .line 24
    :catchall_0
    move-exception v0

    .line 25
    goto :goto_0
.end method

.method public final declared-synchronized c()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-virtual {p0}, Ltla;->a()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    .line 5
    monitor-exit p0

    .line 6
    return-void

    .line 7
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 8
    throw v0

    .line 9
    :catchall_0
    move-exception v0

    .line 10
    goto :goto_0
.end method

.method public final declared-synchronized d(Ljava/lang/Runnable;)Z
    .locals 24

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    monitor-enter p0

    .line 4
    :try_start_0
    const-string v2, "AudioFocusHandler.java"

    .line 5
    .line 6
    iget-boolean v0, v1, Ltla;->j:Z

    .line 7
    .line 8
    const/4 v6, 0x1

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    sget-object v0, Ltla;->a:Lxhg;

    .line 12
    .line 13
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Lxhd;

    .line 18
    .line 19
    const-string v3, "com/google/android/libraries/inputmethod/voice/utils/AudioFocusHandler"

    .line 20
    .line 21
    const-string v4, "requestFocus"

    .line 22
    .line 23
    const/16 v5, 0x3f

    .line 24
    .line 25
    invoke-interface {v0, v3, v4, v5, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    check-cast v0, Lxhd;

    .line 30
    .line 31
    const-string v2, "Focus already requested, ignoring."

    .line 32
    .line 33
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 34
    .line 35
    .line 36
    monitor-exit p0

    .line 37
    return v6

    .line 38
    :cond_0
    :try_start_1
    iput-boolean v6, v1, Ltla;->j:Z

    .line 39
    .line 40
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 41
    .line 42
    const/16 v3, 0x6e

    .line 43
    .line 44
    const/16 v4, 0x1f

    .line 45
    .line 46
    if-lt v0, v4, :cond_14

    .line 47
    .line 48
    iget-object v0, v1, Ltla;->e:Landroid/content/Context;

    .line 49
    .line 50
    invoke-static {v0}, Ltma;->c(Landroid/content/Context;)Z

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    if-eqz v0, :cond_14

    .line 55
    .line 56
    iget-object v0, v1, Ltla;->i:Ljava/util/function/Supplier;

    .line 57
    .line 58
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    check-cast v0, Ljava/lang/Boolean;

    .line 63
    .line 64
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 65
    .line 66
    .line 67
    move-result v0

    .line 68
    if-nez v0, :cond_14

    .line 69
    .line 70
    iget-object v0, v1, Ltla;->h:Ltld;

    .line 71
    .line 72
    iget-object v8, v0, Ltld;->c:Landroid/media/AudioManager;

    .line 73
    .line 74
    if-eqz v8, :cond_1

    .line 75
    .line 76
    iget-object v9, v0, Ltld;->b:Landroid/content/Context;

    .line 77
    .line 78
    invoke-static {v9}, Ltma;->c(Landroid/content/Context;)Z

    .line 79
    .line 80
    .line 81
    move-result v9

    .line 82
    if-nez v9, :cond_2

    .line 83
    .line 84
    :cond_1
    const/4 v7, 0x0

    .line 85
    const/16 v16, 0x0

    .line 86
    .line 87
    goto/16 :goto_7

    .line 88
    .line 89
    :cond_2
    invoke-virtual {v8, v6}, Landroid/media/AudioManager;->getDevices(I)[Landroid/media/AudioDeviceInfo;

    .line 90
    .line 91
    .line 92
    move-result-object v9

    .line 93
    sget-object v10, Ltld;->a:Lxhg;

    .line 94
    .line 95
    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    .line 96
    .line 97
    .line 98
    move-result-object v11

    .line 99
    check-cast v11, Lxhd;

    .line 100
    .line 101
    const-string v12, "com/google/android/libraries/inputmethod/voice/utils/DictationAudioAttributeFactory"

    .line 102
    .line 103
    const-string v13, "shouldProceedWithExpensiveCheck"

    .line 104
    .line 105
    const-string v14, "DictationAudioAttributeFactory.java"

    .line 106
    .line 107
    const/16 v15, 0x62

    .line 108
    .line 109
    invoke-interface {v11, v12, v13, v15, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 110
    .line 111
    .line 112
    move-result-object v11

    .line 113
    check-cast v11, Lxhd;

    .line 114
    .line 115
    if-nez v9, :cond_3

    .line 116
    .line 117
    const/4 v12, 0x0

    .line 118
    goto :goto_0

    .line 119
    :cond_3
    array-length v12, v9

    .line 120
    :goto_0
    const-string v13, "Found %d input devices."

    .line 121
    .line 122
    invoke-interface {v11, v13, v12}, Lxhd;->u(Ljava/lang/String;I)V

    .line 123
    .line 124
    .line 125
    if-eqz v9, :cond_12

    .line 126
    .line 127
    array-length v11, v9

    .line 128
    if-eqz v11, :cond_12

    .line 129
    .line 130
    const/4 v12, 0x0

    .line 131
    const/4 v13, 0x0

    .line 132
    :goto_1
    const/4 v15, 0x7

    .line 133
    const/16 v7, 0x1a

    .line 134
    .line 135
    if-ge v12, v11, :cond_8

    .line 136
    .line 137
    aget-object v4, v9, v12

    .line 138
    .line 139
    const/16 v16, 0x0

    .line 140
    .line 141
    invoke-virtual {v4}, Landroid/media/AudioDeviceInfo;->getType()I

    .line 142
    .line 143
    .line 144
    move-result v5

    .line 145
    const/4 v6, 0x3

    .line 146
    if-eq v5, v6, :cond_7

    .line 147
    .line 148
    const/16 v6, 0x16

    .line 149
    .line 150
    if-eq v5, v6, :cond_7

    .line 151
    .line 152
    if-eq v5, v15, :cond_4

    .line 153
    .line 154
    if-ne v5, v7, :cond_6

    .line 155
    .line 156
    :cond_4
    invoke-virtual {v0, v4}, Ltld;->a(Landroid/media/AudioDeviceInfo;)Z

    .line 157
    .line 158
    .line 159
    move-result v5

    .line 160
    if-nez v5, :cond_5

    .line 161
    .line 162
    const/4 v13, 0x1

    .line 163
    goto :goto_2

    .line 164
    :cond_5
    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    .line 165
    .line 166
    .line 167
    move-result-object v5

    .line 168
    check-cast v5, Lxhd;

    .line 169
    .line 170
    const-string v6, "com/google/android/libraries/inputmethod/voice/utils/DictationAudioAttributeFactory"

    .line 171
    .line 172
    const-string v7, "shouldProceedWithExpensiveCheck"

    .line 173
    .line 174
    const/16 v15, 0x7a

    .line 175
    .line 176
    invoke-interface {v5, v6, v7, v15, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 177
    .line 178
    .line 179
    move-result-object v5

    .line 180
    check-cast v5, Lxhd;

    .line 181
    .line 182
    invoke-virtual {v4}, Landroid/media/AudioDeviceInfo;->getProductName()Ljava/lang/CharSequence;

    .line 183
    .line 184
    .line 185
    move-result-object v4

    .line 186
    const-string v6, "Bypassing potential car Bluetooth device during initial scan: %s"

    .line 187
    .line 188
    invoke-interface {v5, v6, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 189
    .line 190
    .line 191
    :cond_6
    :goto_2
    add-int/lit8 v12, v12, 0x1

    .line 192
    .line 193
    goto :goto_1

    .line 194
    :cond_7
    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    .line 195
    .line 196
    .line 197
    move-result-object v0

    .line 198
    check-cast v0, Lxhd;

    .line 199
    .line 200
    const-string v5, "com/google/android/libraries/inputmethod/voice/utils/DictationAudioAttributeFactory"

    .line 201
    .line 202
    const-string v6, "shouldProceedWithExpensiveCheck"

    .line 203
    .line 204
    invoke-interface {v0, v5, v6, v3, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 205
    .line 206
    .line 207
    move-result-object v0

    .line 208
    check-cast v0, Lxhd;

    .line 209
    .line 210
    invoke-virtual {v4}, Landroid/media/AudioDeviceInfo;->getProductName()Ljava/lang/CharSequence;

    .line 211
    .line 212
    .line 213
    move-result-object v4

    .line 214
    const-string v5, "Wired/USB headset found (%s). Prioritizing it. Stopping search for Bluetooth audio device."

    .line 215
    .line 216
    invoke-interface {v0, v5, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 217
    .line 218
    .line 219
    goto/16 :goto_6

    .line 220
    .line 221
    :cond_8
    const/16 v16, 0x0

    .line 222
    .line 223
    if-nez v13, :cond_9

    .line 224
    .line 225
    sget-object v0, Ltld;->a:Lxhg;

    .line 226
    .line 227
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 228
    .line 229
    .line 230
    move-result-object v0

    .line 231
    check-cast v0, Lxhd;

    .line 232
    .line 233
    const-string v4, "com/google/android/libraries/inputmethod/voice/utils/DictationAudioAttributeFactory"

    .line 234
    .line 235
    const-string v5, "shouldProceedWithExpensiveCheck"

    .line 236
    .line 237
    const/16 v6, 0x84

    .line 238
    .line 239
    invoke-interface {v0, v4, v5, v6, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 240
    .line 241
    .line 242
    move-result-object v0

    .line 243
    check-cast v0, Lxhd;

    .line 244
    .line 245
    const-string v4, "No wired headset and no non-car Bluetooth candidates found in initial scan."

    .line 246
    .line 247
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 248
    .line 249
    .line 250
    goto/16 :goto_6

    .line 251
    .line 252
    :cond_9
    invoke-static {v8}, Lpz$$ExternalSyntheticApiModelOutline6;->m(Landroid/media/AudioManager;)Ljava/util/List;

    .line 253
    .line 254
    .line 255
    move-result-object v4

    .line 256
    const-string v5, "DictationAudioAttributeFactory.java"

    .line 257
    .line 258
    if-eqz v4, :cond_11

    .line 259
    .line 260
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 261
    .line 262
    .line 263
    move-result v6

    .line 264
    if-nez v6, :cond_11

    .line 265
    .line 266
    new-instance v6, Ljava/util/HashSet;

    .line 267
    .line 268
    invoke-direct {v6}, Ljava/util/HashSet;-><init>()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 269
    .line 270
    .line 271
    :try_start_2
    invoke-static {v8}, Lojg$$ExternalSyntheticApiModelOutline6;->m(Landroid/media/AudioManager;)Ljava/util/List;

    .line 272
    .line 273
    .line 274
    move-result-object v8

    .line 275
    if-nez v8, :cond_a

    .line 276
    .line 277
    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    .line 278
    .line 279
    .line 280
    move-result-object v0

    .line 281
    check-cast v0, Lxhd;

    .line 282
    .line 283
    const-string v4, "com/google/android/libraries/inputmethod/voice/utils/DictationAudioAttributeFactory"

    .line 284
    .line 285
    const-string v6, "findValidatedBluetoothAudioDevice"

    .line 286
    .line 287
    const/16 v7, 0x9e

    .line 288
    .line 289
    invoke-interface {v0, v4, v6, v7, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 290
    .line 291
    .line 292
    move-result-object v0

    .line 293
    check-cast v0, Lxhd;

    .line 294
    .line 295
    const-string v4, "No microphones found."

    .line 296
    .line 297
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 298
    .line 299
    .line 300
    goto/16 :goto_6

    .line 301
    .line 302
    :cond_a
    invoke-interface {v8}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 303
    .line 304
    .line 305
    move-result-object v8

    .line 306
    :goto_3
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 307
    .line 308
    .line 309
    move-result v9

    .line 310
    if-eqz v9, :cond_c

    .line 311
    .line 312
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 313
    .line 314
    .line 315
    move-result-object v9

    .line 316
    invoke-static {v9}, Lojg$$ExternalSyntheticApiModelOutline6;->m(Ljava/lang/Object;)Landroid/media/MicrophoneInfo;

    .line 317
    .line 318
    .line 319
    move-result-object v9

    .line 320
    invoke-static {v9}, Lojg$$ExternalSyntheticApiModelOutline6;->m(Landroid/media/MicrophoneInfo;)Ljava/lang/String;

    .line 321
    .line 322
    .line 323
    move-result-object v9

    .line 324
    if-eqz v9, :cond_b

    .line 325
    .line 326
    invoke-virtual {v9}, Ljava/lang/String;->isEmpty()Z

    .line 327
    .line 328
    .line 329
    move-result v11

    .line 330
    if-nez v11, :cond_b

    .line 331
    .line 332
    invoke-interface {v6, v9}, Ljava/util/Set;->add(Ljava/lang/Object;)Z
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 333
    .line 334
    .line 335
    :cond_b
    goto :goto_3

    .line 336
    :cond_c
    :try_start_3
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 337
    .line 338
    .line 339
    move-result-object v4

    .line 340
    :goto_4
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 341
    .line 342
    .line 343
    move-result v8

    .line 344
    if-eqz v8, :cond_13

    .line 345
    .line 346
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 347
    .line 348
    .line 349
    move-result-object v8

    .line 350
    check-cast v8, Landroid/media/AudioDeviceInfo;

    .line 351
    .line 352
    invoke-virtual {v8}, Landroid/media/AudioDeviceInfo;->getType()I

    .line 353
    .line 354
    .line 355
    move-result v9

    .line 356
    if-eq v9, v15, :cond_d

    .line 357
    .line 358
    if-ne v9, v7, :cond_10

    .line 359
    .line 360
    move v9, v7

    .line 361
    :cond_d
    invoke-virtual {v0, v8}, Ltld;->a(Landroid/media/AudioDeviceInfo;)Z

    .line 362
    .line 363
    .line 364
    move-result v11

    .line 365
    if-eqz v11, :cond_e

    .line 366
    .line 367
    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    .line 368
    .line 369
    .line 370
    move-result-object v11

    .line 371
    check-cast v11, Lxhd;

    .line 372
    .line 373
    const-string v12, "com/google/android/libraries/inputmethod/voice/utils/DictationAudioAttributeFactory"

    .line 374
    .line 375
    const-string v13, "findValidatedBluetoothAudioDevice"

    .line 376
    .line 377
    const/16 v14, 0xb2

    .line 378
    .line 379
    invoke-interface {v11, v12, v13, v14, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 380
    .line 381
    .line 382
    move-result-object v11

    .line 383
    check-cast v11, Lxhd;

    .line 384
    .line 385
    invoke-virtual {v8}, Landroid/media/AudioDeviceInfo;->getProductName()Ljava/lang/CharSequence;

    .line 386
    .line 387
    .line 388
    move-result-object v8

    .line 389
    const-string v12, "Bypassing validated Bluetooth device %s (type=%d) because it\'s a car."

    .line 390
    .line 391
    invoke-interface {v11, v12, v8, v9}, Lxhd;->G(Ljava/lang/String;Ljava/lang/Object;I)V

    .line 392
    .line 393
    .line 394
    goto :goto_5

    .line 395
    :cond_e
    invoke-static {v8}, Lojg$$ExternalSyntheticApiModelOutline6;->m(Landroid/media/AudioDeviceInfo;)Ljava/lang/String;

    .line 396
    .line 397
    .line 398
    move-result-object v11

    .line 399
    if-eqz v11, :cond_f

    .line 400
    .line 401
    invoke-virtual {v11}, Ljava/lang/String;->isEmpty()Z

    .line 402
    .line 403
    .line 404
    move-result v12

    .line 405
    if-nez v12, :cond_f

    .line 406
    .line 407
    invoke-interface {v6, v11}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 408
    .line 409
    .line 410
    move-result v11

    .line 411
    if-eqz v11, :cond_f

    .line 412
    .line 413
    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    .line 414
    .line 415
    .line 416
    move-result-object v0

    .line 417
    check-cast v0, Lxhd;

    .line 418
    .line 419
    const-string v4, "com/google/android/libraries/inputmethod/voice/utils/DictationAudioAttributeFactory"

    .line 420
    .line 421
    const-string v6, "findValidatedBluetoothAudioDevice"

    .line 422
    .line 423
    const/16 v7, 0xbc

    .line 424
    .line 425
    invoke-interface {v0, v4, v6, v7, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 426
    .line 427
    .line 428
    move-result-object v0

    .line 429
    check-cast v0, Lxhd;

    .line 430
    .line 431
    invoke-virtual {v8}, Landroid/media/AudioDeviceInfo;->getProductName()Ljava/lang/CharSequence;

    .line 432
    .line 433
    .line 434
    move-result-object v4

    .line 435
    const-string v5, "Found valid Bluetooth device (is also a microphone): %s (type=%d)"

    .line 436
    .line 437
    invoke-interface {v0, v5, v4, v9}, Lxhd;->G(Ljava/lang/String;Ljava/lang/Object;I)V

    .line 438
    .line 439
    .line 440
    move-object v7, v8

    .line 441
    goto :goto_7

    .line 442
    :cond_f
    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    .line 443
    .line 444
    .line 445
    move-result-object v11

    .line 446
    check-cast v11, Lxhd;

    .line 447
    .line 448
    const-string v12, "com/google/android/libraries/inputmethod/voice/utils/DictationAudioAttributeFactory"

    .line 449
    .line 450
    const-string v13, "findValidatedBluetoothAudioDevice"

    .line 451
    .line 452
    const/16 v14, 0xc1

    .line 453
    .line 454
    invoke-interface {v11, v12, v13, v14, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 455
    .line 456
    .line 457
    move-result-object v11

    .line 458
    check-cast v11, Lxhd;

    .line 459
    .line 460
    invoke-virtual {v8}, Landroid/media/AudioDeviceInfo;->getProductName()Ljava/lang/CharSequence;

    .line 461
    .line 462
    .line 463
    move-result-object v8

    .line 464
    const-string v12, "Found Bluetooth device %s (type=%d), but not in microphone list"

    .line 465
    .line 466
    invoke-interface {v11, v12, v8, v9}, Lxhd;->G(Ljava/lang/String;Ljava/lang/Object;I)V

    .line 467
    .line 468
    .line 469
    :cond_10
    :goto_5
    goto/16 :goto_4

    .line 470
    .line 471
    :catch_0
    move-exception v0

    .line 472
    move-object/from16 v23, v0

    .line 473
    .line 474
    sget-object v0, Ltld;->a:Lxhg;

    .line 475
    .line 476
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 477
    .line 478
    .line 479
    move-result-object v17

    .line 480
    const-string v18, "getMicrophones() failed. Cannot verify Bluetooth device mic."

    .line 481
    .line 482
    const-string v19, "com/google/android/libraries/inputmethod/voice/utils/DictationAudioAttributeFactory"

    .line 483
    .line 484
    const-string v20, "findValidatedBluetoothAudioDevice"

    .line 485
    .line 486
    const/16 v21, 0xa9

    .line 487
    .line 488
    move-object/from16 v22, v5

    .line 489
    .line 490
    invoke-static/range {v17 .. v23}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 491
    .line 492
    .line 493
    goto :goto_6

    .line 494
    :cond_11
    move-object v4, v5

    .line 495
    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    .line 496
    .line 497
    .line 498
    move-result-object v0

    .line 499
    check-cast v0, Lxhd;

    .line 500
    .line 501
    const-string v5, "com/google/android/libraries/inputmethod/voice/utils/DictationAudioAttributeFactory"

    .line 502
    .line 503
    const-string v6, "findValidatedBluetoothAudioDevice"

    .line 504
    .line 505
    const/16 v7, 0x94

    .line 506
    .line 507
    invoke-interface {v0, v5, v6, v7, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 508
    .line 509
    .line 510
    move-result-object v0

    .line 511
    check-cast v0, Lxhd;

    .line 512
    .line 513
    const-string v4, "No available communication devices."

    .line 514
    .line 515
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 516
    .line 517
    .line 518
    goto :goto_6

    .line 519
    :cond_12
    const/16 v16, 0x0

    .line 520
    .line 521
    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    .line 522
    .line 523
    .line 524
    move-result-object v0

    .line 525
    check-cast v0, Lxhd;

    .line 526
    .line 527
    const-string v4, "com/google/android/libraries/inputmethod/voice/utils/DictationAudioAttributeFactory"

    .line 528
    .line 529
    const-string v5, "shouldProceedWithExpensiveCheck"

    .line 530
    .line 531
    const/16 v6, 0x64

    .line 532
    .line 533
    invoke-interface {v0, v4, v5, v6, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 534
    .line 535
    .line 536
    move-result-object v0

    .line 537
    check-cast v0, Lxhd;

    .line 538
    .line 539
    const-string v4, "No input devices found at all. Stopping search."

    .line 540
    .line 541
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 542
    .line 543
    .line 544
    :cond_13
    :goto_6
    const/4 v7, 0x0

    .line 545
    :goto_7
    if-eqz v7, :cond_15

    .line 546
    .line 547
    iget-object v0, v1, Ltla;->c:Lqhw;

    .line 548
    .line 549
    sget-object v4, Lsmt;->l:Lsmt;

    .line 550
    .line 551
    sget-object v5, Ltlz;->a:Ltlz;

    .line 552
    .line 553
    iget v5, v5, Ltlz;->e:I

    .line 554
    .line 555
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 556
    .line 557
    .line 558
    move-result-object v5

    .line 559
    const/4 v6, 0x1

    .line 560
    new-array v8, v6, [Ljava/lang/Object;

    .line 561
    .line 562
    aput-object v5, v8, v16

    .line 563
    .line 564
    invoke-interface {v0, v4, v8}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 565
    .line 566
    .line 567
    sget-object v0, Ltla;->a:Lxhg;

    .line 568
    .line 569
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 570
    .line 571
    .line 572
    move-result-object v0

    .line 573
    check-cast v0, Lxhd;

    .line 574
    .line 575
    const-string v4, "com/google/android/libraries/inputmethod/voice/utils/AudioFocusHandler"

    .line 576
    .line 577
    const-string v5, "requestFocus"

    .line 578
    .line 579
    const/16 v6, 0x4e

    .line 580
    .line 581
    invoke-interface {v0, v4, v5, v6, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 582
    .line 583
    .line 584
    move-result-object v0

    .line 585
    check-cast v0, Lxhd;

    .line 586
    .line 587
    invoke-virtual {v7}, Landroid/media/AudioDeviceInfo;->getProductName()Ljava/lang/CharSequence;

    .line 588
    .line 589
    .line 590
    move-result-object v4

    .line 591
    invoke-virtual {v7}, Landroid/media/AudioDeviceInfo;->getType()I

    .line 592
    .line 593
    .line 594
    move-result v5

    .line 595
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 596
    .line 597
    .line 598
    move-result-object v5

    .line 599
    invoke-virtual {v7}, Landroid/media/AudioDeviceInfo;->getId()I

    .line 600
    .line 601
    .line 602
    move-result v6

    .line 603
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 604
    .line 605
    .line 606
    move-result-object v6

    .line 607
    const-string v8, "Bluetooth audio input device selected: %s (type=%d, id=%d)"

    .line 608
    .line 609
    invoke-interface {v0, v8, v4, v5, v6}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 610
    .line 611
    .line 612
    goto :goto_8

    .line 613
    :cond_14
    const/16 v16, 0x0

    .line 614
    .line 615
    const/4 v7, 0x0

    .line 616
    :cond_15
    :goto_8
    new-instance v0, Landroid/media/AudioAttributes$Builder;

    .line 617
    .line 618
    invoke-direct {v0}, Landroid/media/AudioAttributes$Builder;-><init>()V

    .line 619
    .line 620
    .line 621
    const-string v4, "DictationAudioAttributeFactory.java"

    .line 622
    .line 623
    const/4 v5, 0x2

    .line 624
    const/4 v6, 0x4

    .line 625
    if-eqz v7, :cond_16

    .line 626
    .line 627
    sget-object v8, Ltld;->a:Lxhg;

    .line 628
    .line 629
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 630
    .line 631
    .line 632
    move-result-object v8

    .line 633
    check-cast v8, Lxhd;

    .line 634
    .line 635
    const-string v9, "com/google/android/libraries/inputmethod/voice/utils/DictationAudioAttributeFactory"

    .line 636
    .line 637
    const-string v10, "buildAttributes"

    .line 638
    .line 639
    const/16 v11, 0x3c

    .line 640
    .line 641
    invoke-interface {v8, v9, v10, v11, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 642
    .line 643
    .line 644
    move-result-object v4

    .line 645
    check-cast v4, Lxhd;

    .line 646
    .line 647
    const-string v8, "Bluetooth audio device available: %s (type=%d). Using USAGE_VOICE_COMMUNICATION."

    .line 648
    .line 649
    invoke-virtual {v7}, Landroid/media/AudioDeviceInfo;->getProductName()Ljava/lang/CharSequence;

    .line 650
    .line 651
    .line 652
    move-result-object v9

    .line 653
    invoke-virtual {v7}, Landroid/media/AudioDeviceInfo;->getType()I

    .line 654
    .line 655
    .line 656
    move-result v10

    .line 657
    invoke-interface {v4, v8, v9, v10}, Lxhd;->G(Ljava/lang/String;Ljava/lang/Object;I)V

    .line 658
    .line 659
    .line 660
    invoke-virtual {v0, v5}, Landroid/media/AudioAttributes$Builder;->setUsage(I)Landroid/media/AudioAttributes$Builder;

    .line 661
    .line 662
    .line 663
    move-result-object v4

    .line 664
    const/4 v8, 0x1

    .line 665
    invoke-virtual {v4, v8}, Landroid/media/AudioAttributes$Builder;->setContentType(I)Landroid/media/AudioAttributes$Builder;

    .line 666
    .line 667
    .line 668
    goto :goto_9

    .line 669
    :cond_16
    sget-object v8, Ltld;->a:Lxhg;

    .line 670
    .line 671
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 672
    .line 673
    .line 674
    move-result-object v8

    .line 675
    check-cast v8, Lxhd;

    .line 676
    .line 677
    const-string v9, "com/google/android/libraries/inputmethod/voice/utils/DictationAudioAttributeFactory"

    .line 678
    .line 679
    const-string v10, "buildAttributes"

    .line 680
    .line 681
    const/16 v11, 0x43

    .line 682
    .line 683
    invoke-interface {v8, v9, v10, v11, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 684
    .line 685
    .line 686
    move-result-object v4

    .line 687
    check-cast v4, Lxhd;

    .line 688
    .line 689
    const-string v8, "No Bluetooth audio device. Using USAGE_ASSISTANCE_SONIFICATION."

    .line 690
    .line 691
    invoke-interface {v4, v8}, Lxhd;->t(Ljava/lang/String;)V

    .line 692
    .line 693
    .line 694
    const/16 v4, 0xd

    .line 695
    .line 696
    invoke-virtual {v0, v4}, Landroid/media/AudioAttributes$Builder;->setUsage(I)Landroid/media/AudioAttributes$Builder;

    .line 697
    .line 698
    .line 699
    move-result-object v4

    .line 700
    invoke-virtual {v4, v6}, Landroid/media/AudioAttributes$Builder;->setContentType(I)Landroid/media/AudioAttributes$Builder;

    .line 701
    .line 702
    .line 703
    :goto_9
    invoke-virtual {v0}, Landroid/media/AudioAttributes$Builder;->build()Landroid/media/AudioAttributes;

    .line 704
    .line 705
    .line 706
    move-result-object v0

    .line 707
    sget-object v8, Ltla;->a:Lxhg;

    .line 708
    .line 709
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 710
    .line 711
    .line 712
    move-result-object v4

    .line 713
    check-cast v4, Lxhd;

    .line 714
    .line 715
    const-string v9, "com/google/android/libraries/inputmethod/voice/utils/AudioFocusHandler"

    .line 716
    .line 717
    const-string v10, "requestFocus"

    .line 718
    .line 719
    const/16 v11, 0x54

    .line 720
    .line 721
    invoke-interface {v4, v9, v10, v11, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 722
    .line 723
    .line 724
    move-result-object v4

    .line 725
    check-cast v4, Lxhd;

    .line 726
    .line 727
    const-string v9, "Requesting focus with AudioAttributes: %s"

    .line 728
    .line 729
    invoke-interface {v4, v9, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 730
    .line 731
    .line 732
    sget-object v4, Lsms;->w:Lomh;

    .line 733
    .line 734
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 735
    .line 736
    .line 737
    move-result-object v4

    .line 738
    check-cast v4, Ljava/lang/Boolean;

    .line 739
    .line 740
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 741
    .line 742
    .line 743
    move-result v4

    .line 744
    if-eqz v4, :cond_17

    .line 745
    .line 746
    iget-object v4, v1, Ltla;->i:Ljava/util/function/Supplier;

    .line 747
    .line 748
    invoke-static {v4}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 749
    .line 750
    .line 751
    move-result-object v4

    .line 752
    check-cast v4, Ljava/lang/Boolean;

    .line 753
    .line 754
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 755
    .line 756
    .line 757
    move-result v4

    .line 758
    if-nez v4, :cond_18

    .line 759
    .line 760
    :cond_17
    move v5, v6

    .line 761
    :cond_18
    new-instance v4, Landroid/media/AudioFocusRequest$Builder;

    .line 762
    .line 763
    invoke-direct {v4, v5}, Landroid/media/AudioFocusRequest$Builder;-><init>(I)V

    .line 764
    .line 765
    .line 766
    invoke-static {v4, v1}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/media/AudioFocusRequest$Builder;Landroid/media/AudioManager$OnAudioFocusChangeListener;)Landroid/media/AudioFocusRequest$Builder;

    .line 767
    .line 768
    .line 769
    move-result-object v4

    .line 770
    invoke-static {v4, v0}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/media/AudioFocusRequest$Builder;Landroid/media/AudioAttributes;)Landroid/media/AudioFocusRequest$Builder;

    .line 771
    .line 772
    .line 773
    move-result-object v0

    .line 774
    move/from16 v4, v16

    .line 775
    .line 776
    invoke-static {v0, v4}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/media/AudioFocusRequest$Builder;Z)Landroid/media/AudioFocusRequest$Builder;

    .line 777
    .line 778
    .line 779
    move-result-object v0

    .line 780
    invoke-static {v0, v4}, Lk$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/media/AudioFocusRequest$Builder;Z)Landroid/media/AudioFocusRequest$Builder;

    .line 781
    .line 782
    .line 783
    move-result-object v0

    .line 784
    invoke-static {v0}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/media/AudioFocusRequest$Builder;)Landroid/media/AudioFocusRequest;

    .line 785
    .line 786
    .line 787
    move-result-object v0

    .line 788
    iput-object v0, v1, Ltla;->g:Landroid/media/AudioFocusRequest;

    .line 789
    .line 790
    iget-object v6, v1, Ltla;->f:Landroid/media/AudioManager;

    .line 791
    .line 792
    invoke-static {v6, v0}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/media/AudioManager;Landroid/media/AudioFocusRequest;)I

    .line 793
    .line 794
    .line 795
    move-result v0

    .line 796
    const/4 v9, 0x1

    .line 797
    if-eq v0, v9, :cond_19

    .line 798
    .line 799
    invoke-virtual {v8}, Lxgw;->d()Lxhu;

    .line 800
    .line 801
    .line 802
    move-result-object v0

    .line 803
    check-cast v0, Lxhd;

    .line 804
    .line 805
    const-string v3, "com/google/android/libraries/inputmethod/voice/utils/AudioFocusHandler"

    .line 806
    .line 807
    const-string v5, "requestFocus"

    .line 808
    .line 809
    const/16 v6, 0x63

    .line 810
    .line 811
    invoke-interface {v0, v3, v5, v6, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 812
    .line 813
    .line 814
    move-result-object v0

    .line 815
    check-cast v0, Lxhd;

    .line 816
    .line 817
    const-string v2, "Audio focus not granted, returning."

    .line 818
    .line 819
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 820
    .line 821
    .line 822
    monitor-exit p0

    .line 823
    move v6, v4

    .line 824
    return v6

    .line 825
    :cond_19
    :try_start_4
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 826
    .line 827
    const/16 v4, 0x1f

    .line 828
    .line 829
    if-lt v0, v4, :cond_1c

    .line 830
    .line 831
    iget-object v0, v1, Ltla;->e:Landroid/content/Context;

    .line 832
    .line 833
    invoke-static {v0}, Ltma;->c(Landroid/content/Context;)Z

    .line 834
    .line 835
    .line 836
    move-result v0

    .line 837
    if-eqz v0, :cond_1c

    .line 838
    .line 839
    iget-object v0, v1, Ltla;->i:Ljava/util/function/Supplier;

    .line 840
    .line 841
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 842
    .line 843
    .line 844
    move-result-object v0

    .line 845
    check-cast v0, Ljava/lang/Boolean;

    .line 846
    .line 847
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 848
    .line 849
    .line 850
    move-result v0

    .line 851
    if-nez v0, :cond_1c

    .line 852
    .line 853
    invoke-static {v6}, Lpz$$ExternalSyntheticApiModelOutline6;->m(Landroid/media/AudioManager;)Landroid/media/AudioDeviceInfo;

    .line 854
    .line 855
    .line 856
    move-result-object v0

    .line 857
    if-eqz v7, :cond_1b

    .line 858
    .line 859
    if-eqz v0, :cond_1a

    .line 860
    .line 861
    invoke-virtual {v0}, Landroid/media/AudioDeviceInfo;->getId()I

    .line 862
    .line 863
    .line 864
    move-result v0

    .line 865
    invoke-virtual {v7}, Landroid/media/AudioDeviceInfo;->getId()I

    .line 866
    .line 867
    .line 868
    move-result v4

    .line 869
    if-eq v0, v4, :cond_1b

    .line 870
    .line 871
    :cond_1a
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 872
    .line 873
    .line 874
    move-result-object v0

    .line 875
    check-cast v0, Lxhd;

    .line 876
    .line 877
    const-string v3, "com/google/android/libraries/inputmethod/voice/utils/AudioFocusHandler"

    .line 878
    .line 879
    const-string v4, "requestFocus"

    .line 880
    .line 881
    const/16 v5, 0x75

    .line 882
    .line 883
    invoke-interface {v0, v3, v4, v5, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 884
    .line 885
    .line 886
    move-result-object v0

    .line 887
    check-cast v0, Lxhd;

    .line 888
    .line 889
    const-string v2, "Current device is not the desired bluetooth device. Setting it now."

    .line 890
    .line 891
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 892
    .line 893
    .line 894
    new-instance v2, Lswj;

    .line 895
    .line 896
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 897
    .line 898
    .line 899
    iput-object v2, v1, Ltla;->d:Lswj;

    .line 900
    .line 901
    new-instance v0, Lgnr;

    .line 902
    .line 903
    const/16 v4, 0x14

    .line 904
    .line 905
    const/4 v5, 0x0

    .line 906
    move-object/from16 v3, p1

    .line 907
    .line 908
    invoke-direct/range {v0 .. v5}, Lgnr;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V

    .line 909
    .line 910
    .line 911
    iget-object v3, v1, Ltla;->b:Landroid/os/Handler;

    .line 912
    .line 913
    new-instance v4, Ltky;

    .line 914
    .line 915
    invoke-direct {v4, v0}, Ltky;-><init>(Ljava/util/function/Consumer;)V

    .line 916
    .line 917
    .line 918
    const-wide/16 v10, 0x7d0

    .line 919
    .line 920
    invoke-static {v3, v4, v2, v10, v11}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/os/Handler;Ljava/lang/Runnable;Ljava/lang/Object;J)Z

    .line 921
    .line 922
    .line 923
    new-instance v4, Ltkz;

    .line 924
    .line 925
    invoke-direct {v4, v1, v7, v2, v0}, Ltkz;-><init>(Ltla;Landroid/media/AudioDeviceInfo;Lswj;Ljava/util/function/Consumer;)V

    .line 926
    .line 927
    .line 928
    iput-object v4, v1, Ltla;->k:Landroid/media/AudioManager$OnCommunicationDeviceChangedListener;

    .line 929
    .line 930
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 931
    .line 932
    .line 933
    move-result-object v4

    .line 934
    iget-object v4, v4, Lnqa;->b:Lycf;

    .line 935
    .line 936
    iget-object v5, v1, Ltla;->k:Landroid/media/AudioManager$OnCommunicationDeviceChangedListener;

    .line 937
    .line 938
    invoke-static {v6, v4, v5}, Lpz$$ExternalSyntheticApiModelOutline6;->m(Landroid/media/AudioManager;Ljava/util/concurrent/Executor;Landroid/media/AudioManager$OnCommunicationDeviceChangedListener;)V

    .line 939
    .line 940
    .line 941
    invoke-static {v6, v7}, Lpz$$ExternalSyntheticApiModelOutline6;->m(Landroid/media/AudioManager;Landroid/media/AudioDeviceInfo;)Z

    .line 942
    .line 943
    .line 944
    move-result v4

    .line 945
    if-nez v4, :cond_1d

    .line 946
    .line 947
    invoke-virtual {v8}, Lxgw;->c()Lxhu;

    .line 948
    .line 949
    .line 950
    move-result-object v4

    .line 951
    check-cast v4, Lxhd;

    .line 952
    .line 953
    const-string v5, "com/google/android/libraries/inputmethod/voice/utils/AudioFocusHandler"

    .line 954
    .line 955
    const-string v6, "setDeviceWithTimeout"

    .line 956
    .line 957
    const-string v7, "AudioFocusHandler.java"

    .line 958
    .line 959
    const/16 v8, 0xb0

    .line 960
    .line 961
    invoke-interface {v4, v5, v6, v8, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 962
    .line 963
    .line 964
    move-result-object v4

    .line 965
    check-cast v4, Lxhd;

    .line 966
    .line 967
    const-string v5, "setCommunicationDevice() returned false. Aborting."

    .line 968
    .line 969
    invoke-interface {v4, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 970
    .line 971
    .line 972
    invoke-virtual {v3, v2}, Landroid/os/Handler;->removeCallbacksAndMessages(Ljava/lang/Object;)V

    .line 973
    .line 974
    .line 975
    sget-object v2, Ltlz;->d:Ltlz;

    .line 976
    .line 977
    invoke-static {v0, v2}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 978
    .line 979
    .line 980
    goto :goto_a

    .line 981
    :cond_1b
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 982
    .line 983
    .line 984
    move-result-object v0

    .line 985
    check-cast v0, Lxhd;

    .line 986
    .line 987
    const-string v4, "com/google/android/libraries/inputmethod/voice/utils/AudioFocusHandler"

    .line 988
    .line 989
    const-string v5, "requestFocus"

    .line 990
    .line 991
    invoke-interface {v0, v4, v5, v3, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 992
    .line 993
    .line 994
    move-result-object v0

    .line 995
    check-cast v0, Lxhd;

    .line 996
    .line 997
    const-string v2, "No bluetooth device or device is already set. Running callback immediately."

    .line 998
    .line 999
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 1000
    .line 1001
    .line 1002
    invoke-interface/range {p1 .. p1}, Ljava/lang/Runnable;->run()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 1003
    .line 1004
    .line 1005
    monitor-exit p0

    .line 1006
    goto :goto_b

    .line 1007
    :cond_1c
    :try_start_5
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 1008
    .line 1009
    .line 1010
    move-result-object v0

    .line 1011
    check-cast v0, Lxhd;

    .line 1012
    .line 1013
    const-string v3, "com/google/android/libraries/inputmethod/voice/utils/AudioFocusHandler"

    .line 1014
    .line 1015
    const-string v4, "requestFocus"

    .line 1016
    .line 1017
    const/16 v5, 0x79

    .line 1018
    .line 1019
    invoke-interface {v0, v3, v4, v5, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1020
    .line 1021
    .line 1022
    move-result-object v0

    .line 1023
    check-cast v0, Lxhd;

    .line 1024
    .line 1025
    const-string v2, "Requesting focus directly."

    .line 1026
    .line 1027
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 1028
    .line 1029
    .line 1030
    invoke-interface/range {p1 .. p1}, Ljava/lang/Runnable;->run()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 1031
    .line 1032
    .line 1033
    :cond_1d
    :goto_a
    monitor-exit p0

    .line 1034
    :goto_b
    move v6, v9

    .line 1035
    return v6

    .line 1036
    :goto_c
    :try_start_6
    monitor-exit p0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 1037
    throw v0

    .line 1038
    :catchall_0
    move-exception v0

    .line 1039
    goto :goto_c
.end method

.method public final onAudioFocusChange(I)V
    .locals 0

    .line 1
    return-void
.end method
