.class public final Lcho;
.super Landroid/os/Binder;
.source "PG"

# interfaces
.implements Landroid/os/IInterface;


# instance fields
.field final synthetic a:Landroidx/room/MultiInstanceInvalidationService;


# direct methods
.method public constructor <init>(Landroidx/room/MultiInstanceInvalidationService;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lcho;->a:Landroidx/room/MultiInstanceInvalidationService;

    .line 2
    .line 3
    invoke-direct {p0}, Landroid/os/Binder;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string p1, "androidx.room.IMultiInstanceInvalidationService"

    .line 7
    .line 8
    invoke-virtual {p0, p0, p1}, Lcho;->attachInterface(Landroid/os/IInterface;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final asBinder()Landroid/os/IBinder;
    .locals 0

    .line 1
    return-object p0
.end method

.method public final onTransact(ILandroid/os/Parcel;Landroid/os/Parcel;I)Z
    .locals 8

    .line 1
    const-string v0, "androidx.room.IMultiInstanceInvalidationService"

    .line 2
    .line 3
    if-lez p1, :cond_0

    .line 4
    .line 5
    const v1, 0xffffff

    .line 6
    .line 7
    .line 8
    if-gt p1, v1, :cond_0

    .line 9
    .line 10
    invoke-virtual {p2, v0}, Landroid/os/Parcel;->enforceInterface(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    :cond_0
    const v1, 0x5f4e5446

    .line 14
    .line 15
    .line 16
    const/4 v2, 0x1

    .line 17
    if-ne p1, v1, :cond_1

    .line 18
    .line 19
    invoke-virtual {p3, v0}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    return v2

    .line 23
    :cond_1
    const/4 v0, 0x0

    .line 24
    const/4 v1, 0x0

    .line 25
    if-eq p1, v2, :cond_9

    .line 26
    .line 27
    const/4 v3, 0x2

    .line 28
    if-eq p1, v3, :cond_6

    .line 29
    .line 30
    const/4 v3, 0x3

    .line 31
    if-eq p1, v3, :cond_2

    .line 32
    .line 33
    invoke-super {p0, p1, p2, p3, p4}, Landroid/os/Binder;->onTransact(ILandroid/os/Parcel;Landroid/os/Parcel;I)Z

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    return v2

    .line 38
    :cond_2
    invoke-virtual {p2}, Landroid/os/Parcel;->readInt()I

    .line 39
    .line 40
    .line 41
    move-result p1

    .line 42
    invoke-virtual {p2}, Landroid/os/Parcel;->createStringArray()[Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object p2

    .line 46
    const-string p3, "tables"

    .line 47
    .line 48
    invoke-static {p2, p3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    iget-object p0, p0, Lcho;->a:Landroidx/room/MultiInstanceInvalidationService;

    .line 52
    .line 53
    iget-object p3, p0, Landroidx/room/MultiInstanceInvalidationService;->c:Landroid/os/RemoteCallbackList;

    .line 54
    .line 55
    monitor-enter p3

    .line 56
    :try_start_0
    iget-object p4, p0, Landroidx/room/MultiInstanceInvalidationService;->b:Ljava/util/Map;

    .line 57
    .line 58
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 59
    .line 60
    .line 61
    move-result-object v3

    .line 62
    invoke-interface {p4, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object v3

    .line 66
    check-cast v3, Ljava/lang/String;

    .line 67
    .line 68
    if-nez v3, :cond_3

    .line 69
    .line 70
    const-string p0, "ROOM"

    .line 71
    .line 72
    const-string p1, "Remote invalidation client ID not registered"

    .line 73
    .line 74
    invoke-static {p0, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 75
    .line 76
    .line 77
    monitor-exit p3

    .line 78
    return v2

    .line 79
    :cond_3
    :try_start_1
    invoke-virtual {p3}, Landroid/os/RemoteCallbackList;->beginBroadcast()I

    .line 80
    .line 81
    .line 82
    move-result v4
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 83
    :goto_0
    if-ge v0, v4, :cond_5

    .line 84
    .line 85
    :try_start_2
    invoke-virtual {p3, v0}, Landroid/os/RemoteCallbackList;->getBroadcastCookie(I)Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object v5

    .line 89
    const-string v6, "null cannot be cast to non-null type kotlin.Int"

    .line 90
    .line 91
    invoke-static {v5, v6}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    check-cast v5, Ljava/lang/Integer;

    .line 95
    .line 96
    invoke-virtual {v5}, Ljava/lang/Integer;->intValue()I

    .line 97
    .line 98
    .line 99
    move-result v6

    .line 100
    invoke-interface {p4, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v5

    .line 104
    check-cast v5, Ljava/lang/String;

    .line 105
    .line 106
    if-eq p1, v6, :cond_4

    .line 107
    .line 108
    invoke-static {v3, v5}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 109
    .line 110
    .line 111
    move-result v5
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 112
    if-eqz v5, :cond_4

    .line 113
    .line 114
    :try_start_3
    invoke-virtual {p3, v0}, Landroid/os/RemoteCallbackList;->getBroadcastItem(I)Landroid/os/IInterface;

    .line 115
    .line 116
    .line 117
    move-result-object v5

    .line 118
    check-cast v5, Lchn;

    .line 119
    .line 120
    const-string v6, "androidx.room.IMultiInstanceInvalidationCallback"

    .line 121
    .line 122
    invoke-static {}, Landroid/os/Parcel;->obtain()Landroid/os/Parcel;

    .line 123
    .line 124
    .line 125
    move-result-object v7
    :try_end_3
    .catch Landroid/os/RemoteException; {:try_start_3 .. :try_end_3} :catch_0
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 126
    :try_start_4
    invoke-virtual {v7, v6}, Landroid/os/Parcel;->writeInterfaceToken(Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    invoke-virtual {v7, p2}, Landroid/os/Parcel;->writeStringArray([Ljava/lang/String;)V

    .line 130
    .line 131
    .line 132
    iget-object v5, v5, Lchn;->a:Landroid/os/IBinder;

    .line 133
    .line 134
    invoke-interface {v5, v2, v7, v1, v2}, Landroid/os/IBinder;->transact(ILandroid/os/Parcel;Landroid/os/Parcel;I)Z
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 135
    .line 136
    .line 137
    :try_start_5
    invoke-virtual {v7}, Landroid/os/Parcel;->recycle()V

    .line 138
    .line 139
    .line 140
    goto :goto_1

    .line 141
    :catchall_0
    move-exception v5

    .line 142
    invoke-virtual {v7}, Landroid/os/Parcel;->recycle()V

    .line 143
    .line 144
    .line 145
    throw v5
    :try_end_5
    .catch Landroid/os/RemoteException; {:try_start_5 .. :try_end_5} :catch_0
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 146
    :catch_0
    move-exception v5

    .line 147
    :try_start_6
    const-string v6, "ROOM"

    .line 148
    .line 149
    const-string v7, "Error invoking a remote callback"

    .line 150
    .line 151
    invoke-static {v6, v7, v5}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 152
    .line 153
    .line 154
    :cond_4
    :goto_1
    add-int/lit8 v0, v0, 0x1

    .line 155
    .line 156
    goto :goto_0

    .line 157
    :catchall_1
    move-exception p1

    .line 158
    :try_start_7
    iget-object p0, p0, Landroidx/room/MultiInstanceInvalidationService;->c:Landroid/os/RemoteCallbackList;

    .line 159
    .line 160
    invoke-virtual {p0}, Landroid/os/RemoteCallbackList;->finishBroadcast()V

    .line 161
    .line 162
    .line 163
    throw p1

    .line 164
    :cond_5
    iget-object p0, p0, Landroidx/room/MultiInstanceInvalidationService;->c:Landroid/os/RemoteCallbackList;

    .line 165
    .line 166
    invoke-virtual {p0}, Landroid/os/RemoteCallbackList;->finishBroadcast()V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 167
    .line 168
    .line 169
    monitor-exit p3

    .line 170
    return v2

    .line 171
    :catchall_2
    move-exception p0

    .line 172
    monitor-exit p3

    .line 173
    throw p0

    .line 174
    :cond_6
    invoke-virtual {p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 175
    .line 176
    .line 177
    move-result-object p1

    .line 178
    if-eqz p1, :cond_8

    .line 179
    .line 180
    const-string p4, "androidx.room.IMultiInstanceInvalidationCallback"

    .line 181
    .line 182
    invoke-interface {p1, p4}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 183
    .line 184
    .line 185
    move-result-object p4

    .line 186
    if-eqz p4, :cond_7

    .line 187
    .line 188
    instance-of v0, p4, Lchn;

    .line 189
    .line 190
    if-eqz v0, :cond_7

    .line 191
    .line 192
    move-object v1, p4

    .line 193
    check-cast v1, Lchn;

    .line 194
    .line 195
    goto :goto_2

    .line 196
    :cond_7
    new-instance v1, Lchn;

    .line 197
    .line 198
    invoke-direct {v1, p1}, Lchn;-><init>(Landroid/os/IBinder;)V

    .line 199
    .line 200
    .line 201
    :cond_8
    :goto_2
    invoke-virtual {p2}, Landroid/os/Parcel;->readInt()I

    .line 202
    .line 203
    .line 204
    move-result p1

    .line 205
    const-string p2, "callback"

    .line 206
    .line 207
    invoke-static {v1, p2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 208
    .line 209
    .line 210
    iget-object p0, p0, Lcho;->a:Landroidx/room/MultiInstanceInvalidationService;

    .line 211
    .line 212
    iget-object p2, p0, Landroidx/room/MultiInstanceInvalidationService;->c:Landroid/os/RemoteCallbackList;

    .line 213
    .line 214
    monitor-enter p2

    .line 215
    :try_start_8
    invoke-virtual {p2, v1}, Landroid/os/RemoteCallbackList;->unregister(Landroid/os/IInterface;)Z

    .line 216
    .line 217
    .line 218
    iget-object p0, p0, Landroidx/room/MultiInstanceInvalidationService;->b:Ljava/util/Map;

    .line 219
    .line 220
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 221
    .line 222
    .line 223
    move-result-object p1

    .line 224
    invoke-interface {p0, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 225
    .line 226
    .line 227
    move-result-object p0

    .line 228
    check-cast p0, Ljava/lang/String;
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_3

    .line 229
    .line 230
    monitor-exit p2

    .line 231
    invoke-virtual {p3}, Landroid/os/Parcel;->writeNoException()V

    .line 232
    .line 233
    .line 234
    goto :goto_5

    .line 235
    :catchall_3
    move-exception p0

    .line 236
    monitor-exit p2

    .line 237
    throw p0

    .line 238
    :cond_9
    invoke-virtual {p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 239
    .line 240
    .line 241
    move-result-object p1

    .line 242
    if-eqz p1, :cond_b

    .line 243
    .line 244
    const-string p4, "androidx.room.IMultiInstanceInvalidationCallback"

    .line 245
    .line 246
    invoke-interface {p1, p4}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 247
    .line 248
    .line 249
    move-result-object p4

    .line 250
    if-eqz p4, :cond_a

    .line 251
    .line 252
    instance-of v1, p4, Lchn;

    .line 253
    .line 254
    if-eqz v1, :cond_a

    .line 255
    .line 256
    move-object v1, p4

    .line 257
    check-cast v1, Lchn;

    .line 258
    .line 259
    goto :goto_3

    .line 260
    :cond_a
    new-instance v1, Lchn;

    .line 261
    .line 262
    invoke-direct {v1, p1}, Lchn;-><init>(Landroid/os/IBinder;)V

    .line 263
    .line 264
    .line 265
    :cond_b
    :goto_3
    invoke-virtual {p2}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 266
    .line 267
    .line 268
    move-result-object p1

    .line 269
    const-string p2, "callback"

    .line 270
    .line 271
    invoke-static {v1, p2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 272
    .line 273
    .line 274
    if-eqz p1, :cond_d

    .line 275
    .line 276
    iget-object p0, p0, Lcho;->a:Landroidx/room/MultiInstanceInvalidationService;

    .line 277
    .line 278
    iget-object p2, p0, Landroidx/room/MultiInstanceInvalidationService;->c:Landroid/os/RemoteCallbackList;

    .line 279
    .line 280
    monitor-enter p2

    .line 281
    :try_start_9
    iget p4, p0, Landroidx/room/MultiInstanceInvalidationService;->a:I

    .line 282
    .line 283
    add-int/2addr p4, v2

    .line 284
    iput p4, p0, Landroidx/room/MultiInstanceInvalidationService;->a:I

    .line 285
    .line 286
    invoke-static {p4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 287
    .line 288
    .line 289
    move-result-object v3

    .line 290
    invoke-virtual {p2, v1, v3}, Landroid/os/RemoteCallbackList;->register(Landroid/os/IInterface;Ljava/lang/Object;)Z

    .line 291
    .line 292
    .line 293
    move-result v1

    .line 294
    if-eqz v1, :cond_c

    .line 295
    .line 296
    iget-object p0, p0, Landroidx/room/MultiInstanceInvalidationService;->b:Ljava/util/Map;

    .line 297
    .line 298
    invoke-interface {p0, v3, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 299
    .line 300
    .line 301
    move v0, p4

    .line 302
    goto :goto_4

    .line 303
    :cond_c
    iget p1, p0, Landroidx/room/MultiInstanceInvalidationService;->a:I

    .line 304
    .line 305
    add-int/lit8 p1, p1, -0x1

    .line 306
    .line 307
    iput p1, p0, Landroidx/room/MultiInstanceInvalidationService;->a:I
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_4

    .line 308
    .line 309
    :goto_4
    monitor-exit p2

    .line 310
    :cond_d
    invoke-virtual {p3}, Landroid/os/Parcel;->writeNoException()V

    .line 311
    .line 312
    .line 313
    invoke-virtual {p3, v0}, Landroid/os/Parcel;->writeInt(I)V

    .line 314
    .line 315
    .line 316
    :goto_5
    return v2

    .line 317
    :catchall_4
    move-exception p0

    .line 318
    monitor-exit p2

    .line 319
    throw p0
.end method
