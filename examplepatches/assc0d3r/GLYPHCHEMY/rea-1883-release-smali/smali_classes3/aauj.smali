.class final Laauj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laaun;


# instance fields
.field private final a:Landroid/content/Context;

.field private final b:Lmjw;

.field private c:Z

.field private d:Lmjs;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lmjw;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1}, Lmjw;-><init>(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Laauj;->b:Lmjw;

    .line 11
    .line 12
    iput-object p1, p0, Laauj;->a:Landroid/content/Context;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 8

    .line 1
    iget-object v0, p0, Laauj;->d:Lmjs;

    .line 2
    .line 3
    if-nez v0, :cond_6

    .line 4
    .line 5
    :try_start_0
    iget-object v0, p0, Laauj;->a:Landroid/content/Context;

    .line 6
    .line 7
    sget-object v1, Llsb;->b:Llsa;

    .line 8
    .line 9
    const-string v2, "com.google.android.gms.vision.dynamite"

    .line 10
    .line 11
    invoke-static {v0, v1, v2}, Llsb;->d(Landroid/content/Context;Llsa;Ljava/lang/String;)Llsb;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    const-string v2, "com.google.android.gms.vision.text.ChimeraNativeTextRecognizerCreator"

    .line 16
    .line 17
    invoke-virtual {v1, v2}, Llsb;->c(Ljava/lang/String;)Landroid/os/IBinder;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    const/4 v2, 0x0

    .line 22
    if-nez v1, :cond_0

    .line 23
    .line 24
    move-object v3, v2

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    const-string v3, "com.google.android.gms.vision.text.internal.client.INativeTextRecognizerCreator"

    .line 27
    .line 28
    invoke-interface {v1, v3}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 29
    .line 30
    .line 31
    move-result-object v3

    .line 32
    instance-of v4, v3, Lmjt;

    .line 33
    .line 34
    if-eqz v4, :cond_1

    .line 35
    .line 36
    check-cast v3, Lmjt;

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_1
    new-instance v3, Lmjt;

    .line 40
    .line 41
    invoke-direct {v3, v1}, Lmjt;-><init>(Landroid/os/IBinder;)V

    .line 42
    .line 43
    .line 44
    :goto_0
    new-instance v1, Llro;

    .line 45
    .line 46
    invoke-direct {v1, v0}, Llro;-><init>(Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    iget-object v4, p0, Laauj;->b:Lmjw;

    .line 50
    .line 51
    invoke-virtual {v3}, Lemk;->a()Landroid/os/Parcel;

    .line 52
    .line 53
    .line 54
    move-result-object v5

    .line 55
    invoke-static {v5, v1}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 56
    .line 57
    .line 58
    invoke-static {v5, v4}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 59
    .line 60
    .line 61
    const/4 v1, 0x1

    .line 62
    invoke-virtual {v3, v1, v5}, Lemk;->A(ILandroid/os/Parcel;)Landroid/os/Parcel;

    .line 63
    .line 64
    .line 65
    move-result-object v3

    .line 66
    invoke-virtual {v3}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 67
    .line 68
    .line 69
    move-result-object v4

    .line 70
    if-eqz v4, :cond_3

    .line 71
    .line 72
    const-string v2, "com.google.android.gms.vision.text.internal.client.INativeTextRecognizer"

    .line 73
    .line 74
    invoke-interface {v4, v2}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 75
    .line 76
    .line 77
    move-result-object v2

    .line 78
    instance-of v5, v2, Lmjs;

    .line 79
    .line 80
    if-eqz v5, :cond_2

    .line 81
    .line 82
    check-cast v2, Lmjs;

    .line 83
    .line 84
    goto :goto_1

    .line 85
    :cond_2
    new-instance v2, Lmjs;

    .line 86
    .line 87
    invoke-direct {v2, v4}, Lmjs;-><init>(Landroid/os/IBinder;)V

    .line 88
    .line 89
    .line 90
    :cond_3
    :goto_1
    invoke-virtual {v3}, Landroid/os/Parcel;->recycle()V

    .line 91
    .line 92
    .line 93
    iput-object v2, p0, Laauj;->d:Lmjs;

    .line 94
    .line 95
    if-nez v2, :cond_6

    .line 96
    .line 97
    iget-boolean v2, p0, Laauj;->c:Z

    .line 98
    .line 99
    if-nez v2, :cond_6

    .line 100
    .line 101
    sget-object v2, Lzxo;->a:[Llhz;

    .line 102
    .line 103
    const-string v2, "ocr"

    .line 104
    .line 105
    invoke-static {v2}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 106
    .line 107
    .line 108
    move-result-object v2

    .line 109
    sget v3, Llid;->c:I

    .line 110
    .line 111
    invoke-static {v0}, Lliu;->a(Landroid/content/Context;)I

    .line 112
    .line 113
    .line 114
    move-result v3

    .line 115
    const v4, 0xd33d260

    .line 116
    .line 117
    .line 118
    if-lt v3, v4, :cond_5

    .line 119
    .line 120
    sget-object v3, Lzxo;->l:Lwze;

    .line 121
    .line 122
    move-object v4, v2

    .line 123
    check-cast v4, Lxed;

    .line 124
    .line 125
    iget v4, v4, Lxed;->d:I

    .line 126
    .line 127
    new-array v5, v4, [Llhz;

    .line 128
    .line 129
    const/4 v6, 0x0

    .line 130
    :goto_2
    if-ge v6, v4, :cond_4

    .line 131
    .line 132
    invoke-interface {v2, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object v7

    .line 136
    invoke-interface {v3, v7}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 137
    .line 138
    .line 139
    move-result-object v7

    .line 140
    check-cast v7, Llhz;

    .line 141
    .line 142
    invoke-static {v7}, Llqe;->av(Ljava/lang/Object;)V

    .line 143
    .line 144
    .line 145
    aput-object v7, v5, v6

    .line 146
    .line 147
    add-int/lit8 v6, v6, 0x1

    .line 148
    .line 149
    goto :goto_2

    .line 150
    :cond_4
    invoke-static {v0, v5}, Lzxo;->a(Landroid/content/Context;[Llhz;)V

    .line 151
    .line 152
    .line 153
    goto :goto_3

    .line 154
    :cond_5
    new-instance v3, Landroid/content/Intent;

    .line 155
    .line 156
    invoke-direct {v3}, Landroid/content/Intent;-><init>()V

    .line 157
    .line 158
    .line 159
    const-string v4, "com.google.android.gms"

    .line 160
    .line 161
    const-string v5, "com.google.android.gms.vision.DependencyBroadcastReceiverProxy"

    .line 162
    .line 163
    invoke-virtual {v3, v4, v5}, Landroid/content/Intent;->setClassName(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 164
    .line 165
    .line 166
    const-string v4, "com.google.android.gms.vision.DEPENDENCY"

    .line 167
    .line 168
    invoke-virtual {v3, v4}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;

    .line 169
    .line 170
    .line 171
    const-string v4, "com.google.android.gms.vision.DEPENDENCIES"

    .line 172
    .line 173
    const-string v5, ","

    .line 174
    .line 175
    invoke-static {v5, v2}, Landroid/text/TextUtils;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    .line 176
    .line 177
    .line 178
    move-result-object v2

    .line 179
    invoke-virtual {v3, v4, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 180
    .line 181
    .line 182
    const-string v2, "requester_app_package"

    .line 183
    .line 184
    invoke-virtual {v0}, Landroid/content/Context;->getApplicationInfo()Landroid/content/pm/ApplicationInfo;

    .line 185
    .line 186
    .line 187
    move-result-object v4

    .line 188
    iget-object v4, v4, Landroid/content/pm/ApplicationInfo;->packageName:Ljava/lang/String;

    .line 189
    .line 190
    invoke-virtual {v3, v2, v4}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 191
    .line 192
    .line 193
    invoke-virtual {v0, v3}, Landroid/content/Context;->sendBroadcast(Landroid/content/Intent;)V

    .line 194
    .line 195
    .line 196
    :goto_3
    iput-boolean v1, p0, Laauj;->c:Z
    :try_end_0
    .catch Landroid/os/RemoteException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Llrx; {:try_start_0 .. :try_end_0} :catch_0

    .line 197
    .line 198
    :cond_6
    return-void

    .line 199
    :catch_0
    move-exception p0

    .line 200
    new-instance v0, Lzwr;

    .line 201
    .line 202
    const-string v1, "Failed to load deprecated vision dynamite module."

    .line 203
    .line 204
    invoke-direct {v0, v1, p0}, Lzwr;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 205
    .line 206
    .line 207
    throw v0

    .line 208
    :catch_1
    move-exception p0

    .line 209
    new-instance v0, Lzwr;

    .line 210
    .line 211
    const-string v1, "Failed to create legacy text recognizer."

    .line 212
    .line 213
    invoke-direct {v0, v1, p0}, Lzwr;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 214
    .line 215
    .line 216
    throw v0
.end method

.method public final b()V
    .locals 3

    .line 1
    iget-object v0, p0, Laauj;->d:Lmjs;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    :try_start_0
    invoke-virtual {v0}, Lemk;->a()Landroid/os/Parcel;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    const/4 v2, 0x2

    .line 10
    invoke-virtual {v0, v2, v1}, Lemk;->C(ILandroid/os/Parcel;)V
    :try_end_0
    .catch Landroid/os/RemoteException; {:try_start_0 .. :try_end_0} :catch_0

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :catch_0
    move-exception v0

    .line 15
    const-string v1, "LegacyTextDelegate"

    .line 16
    .line 17
    const-string v2, "Failed to release legacy text recognizer."

    .line 18
    .line 19
    invoke-static {v1, v2, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 20
    .line 21
    .line 22
    :goto_0
    const/4 v0, 0x0

    .line 23
    iput-object v0, p0, Laauj;->d:Lmjs;

    .line 24
    .line 25
    :cond_0
    return-void
.end method

.method public final c(Laatp;)Laaqf;
    .locals 28

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v0, Laauj;->d:Lmjs;

    .line 6
    .line 7
    if-nez v2, :cond_0

    .line 8
    .line 9
    invoke-virtual {v0}, Laauj;->a()V

    .line 10
    .line 11
    .line 12
    :cond_0
    iget-object v2, v0, Laauj;->d:Lmjs;

    .line 13
    .line 14
    if-eqz v2, :cond_c

    .line 15
    .line 16
    iget-object v2, v1, Laatp;->a:Landroid/graphics/Bitmap;

    .line 17
    .line 18
    new-instance v3, Llro;

    .line 19
    .line 20
    invoke-direct {v3, v2}, Llro;-><init>(Ljava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    iget v5, v1, Laatp;->b:I

    .line 24
    .line 25
    iget v6, v1, Laatp;->c:I

    .line 26
    .line 27
    new-instance v4, Lmjq;

    .line 28
    .line 29
    const-wide/16 v8, 0x0

    .line 30
    .line 31
    const/4 v10, 0x0

    .line 32
    const/4 v7, 0x0

    .line 33
    invoke-direct/range {v4 .. v10}, Lmjq;-><init>(IIIJI)V

    .line 34
    .line 35
    .line 36
    :try_start_0
    iget-object v0, v0, Laauj;->d:Lmjs;

    .line 37
    .line 38
    invoke-static {v0}, Llqe;->av(Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v0}, Lemk;->a()Landroid/os/Parcel;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    invoke-static {v1, v3}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 46
    .line 47
    .line 48
    invoke-static {v1, v4}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 49
    .line 50
    .line 51
    const/4 v2, 0x1

    .line 52
    invoke-virtual {v0, v2, v1}, Lemk;->A(ILandroid/os/Parcel;)Landroid/os/Parcel;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    sget-object v1, Lmju;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 57
    .line 58
    invoke-virtual {v0, v1}, Landroid/os/Parcel;->createTypedArray(Landroid/os/Parcelable$Creator;)[Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    check-cast v1, [Lmju;

    .line 63
    .line 64
    invoke-virtual {v0}, Landroid/os/Parcel;->recycle()V
    :try_end_0
    .catch Landroid/os/RemoteException; {:try_start_0 .. :try_end_0} :catch_0

    .line 65
    .line 66
    .line 67
    sget-object v0, Laauk;->b:Ljava/util/Comparator;

    .line 68
    .line 69
    new-instance v0, Landroid/util/SparseArray;

    .line 70
    .line 71
    invoke-direct {v0}, Landroid/util/SparseArray;-><init>()V

    .line 72
    .line 73
    .line 74
    array-length v3, v1

    .line 75
    const/4 v4, 0x0

    .line 76
    move v5, v4

    .line 77
    :goto_0
    if-ge v5, v3, :cond_2

    .line 78
    .line 79
    aget-object v6, v1, v5

    .line 80
    .line 81
    iget v7, v6, Lmju;->j:I

    .line 82
    .line 83
    invoke-virtual {v0, v7}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v8

    .line 87
    check-cast v8, Landroid/util/SparseArray;

    .line 88
    .line 89
    if-nez v8, :cond_1

    .line 90
    .line 91
    new-instance v8, Landroid/util/SparseArray;

    .line 92
    .line 93
    invoke-direct {v8}, Landroid/util/SparseArray;-><init>()V

    .line 94
    .line 95
    .line 96
    invoke-virtual {v0, v7, v8}, Landroid/util/SparseArray;->append(ILjava/lang/Object;)V

    .line 97
    .line 98
    .line 99
    :cond_1
    iget v7, v6, Lmju;->k:I

    .line 100
    .line 101
    invoke-virtual {v8, v7, v6}, Landroid/util/SparseArray;->append(ILjava/lang/Object;)V

    .line 102
    .line 103
    .line 104
    add-int/lit8 v5, v5, 0x1

    .line 105
    .line 106
    goto :goto_0

    .line 107
    :cond_2
    new-instance v1, Lwys;

    .line 108
    .line 109
    const/4 v3, 0x4

    .line 110
    invoke-direct {v1, v3}, Lwym;-><init>(I)V

    .line 111
    .line 112
    .line 113
    move v5, v4

    .line 114
    :goto_1
    invoke-virtual {v0}, Landroid/util/SparseArray;->size()I

    .line 115
    .line 116
    .line 117
    move-result v6

    .line 118
    if-ge v5, v6, :cond_b

    .line 119
    .line 120
    invoke-virtual {v0, v5}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object v6

    .line 124
    check-cast v6, Landroid/util/SparseArray;

    .line 125
    .line 126
    new-instance v7, Lwys;

    .line 127
    .line 128
    invoke-direct {v7, v3}, Lwym;-><init>(I)V

    .line 129
    .line 130
    .line 131
    move v8, v4

    .line 132
    :goto_2
    invoke-virtual {v6}, Landroid/util/SparseArray;->size()I

    .line 133
    .line 134
    .line 135
    move-result v9

    .line 136
    if-ge v8, v9, :cond_3

    .line 137
    .line 138
    invoke-virtual {v6, v8}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    move-result-object v9

    .line 142
    check-cast v9, Lmju;

    .line 143
    .line 144
    invoke-virtual {v7, v9}, Lwys;->h(Ljava/lang/Object;)V

    .line 145
    .line 146
    .line 147
    add-int/lit8 v8, v8, 0x1

    .line 148
    .line 149
    goto :goto_2

    .line 150
    :cond_3
    invoke-virtual {v7}, Lwys;->g()Lwyx;

    .line 151
    .line 152
    .line 153
    move-result-object v6

    .line 154
    new-instance v7, Lvnj;

    .line 155
    .line 156
    const/16 v8, 0x10

    .line 157
    .line 158
    invoke-direct {v7, v8}, Lvnj;-><init>(I)V

    .line 159
    .line 160
    .line 161
    invoke-static {v6, v7}, Lwcs;->ad(Ljava/util/List;Lwqz;)Ljava/util/List;

    .line 162
    .line 163
    .line 164
    move-result-object v12

    .line 165
    invoke-interface {v6, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 166
    .line 167
    .line 168
    move-result-object v7

    .line 169
    check-cast v7, Lmju;

    .line 170
    .line 171
    iget-object v7, v7, Lmju;->b:Lmjr;

    .line 172
    .line 173
    invoke-virtual {v6, v4}, Lwyx;->E(I)Lxfp;

    .line 174
    .line 175
    .line 176
    move-result-object v6

    .line 177
    const/high16 v8, -0x80000000

    .line 178
    .line 179
    const v9, 0x7fffffff

    .line 180
    .line 181
    .line 182
    move v10, v9

    .line 183
    move v11, v10

    .line 184
    move v9, v8

    .line 185
    :goto_3
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 186
    .line 187
    .line 188
    move-result v13

    .line 189
    if-eqz v13, :cond_5

    .line 190
    .line 191
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 192
    .line 193
    .line 194
    move-result-object v13

    .line 195
    check-cast v13, Lmju;

    .line 196
    .line 197
    iget-object v13, v13, Lmju;->b:Lmjr;

    .line 198
    .line 199
    move/from16 p0, v2

    .line 200
    .line 201
    iget v2, v7, Lmjr;->a:I

    .line 202
    .line 203
    neg-int v2, v2

    .line 204
    move/from16 p1, v4

    .line 205
    .line 206
    iget v4, v7, Lmjr;->b:I

    .line 207
    .line 208
    neg-int v4, v4

    .line 209
    const/16 v16, 0x3

    .line 210
    .line 211
    iget v14, v7, Lmjr;->e:F

    .line 212
    .line 213
    move/from16 v17, v4

    .line 214
    .line 215
    float-to-double v3, v14

    .line 216
    invoke-static {v3, v4}, Ljava/lang/Math;->toRadians(D)D

    .line 217
    .line 218
    .line 219
    move-result-wide v18

    .line 220
    invoke-static/range {v18 .. v19}, Ljava/lang/Math;->sin(D)D

    .line 221
    .line 222
    .line 223
    move-result-wide v18

    .line 224
    invoke-static {v3, v4}, Ljava/lang/Math;->toRadians(D)D

    .line 225
    .line 226
    .line 227
    move-result-wide v3

    .line 228
    invoke-static {v3, v4}, Ljava/lang/Math;->cos(D)D

    .line 229
    .line 230
    .line 231
    move-result-wide v3

    .line 232
    const/4 v14, 0x4

    .line 233
    const/16 v20, 0x2

    .line 234
    .line 235
    new-array v15, v14, [Landroid/graphics/Point;

    .line 236
    .line 237
    new-instance v14, Landroid/graphics/Point;

    .line 238
    .line 239
    move-object/from16 v21, v0

    .line 240
    .line 241
    iget v0, v13, Lmjr;->a:I

    .line 242
    .line 243
    move-wide/from16 v22, v3

    .line 244
    .line 245
    iget v3, v13, Lmjr;->b:I

    .line 246
    .line 247
    invoke-direct {v14, v0, v3}, Landroid/graphics/Point;-><init>(II)V

    .line 248
    .line 249
    .line 250
    aput-object v14, v15, p1

    .line 251
    .line 252
    move/from16 v0, v17

    .line 253
    .line 254
    invoke-virtual {v14, v2, v0}, Landroid/graphics/Point;->offset(II)V

    .line 255
    .line 256
    .line 257
    aget-object v0, v15, p1

    .line 258
    .line 259
    iget v0, v0, Landroid/graphics/Point;->x:I

    .line 260
    .line 261
    int-to-double v2, v0

    .line 262
    mul-double v2, v2, v22

    .line 263
    .line 264
    aget-object v0, v15, p1

    .line 265
    .line 266
    iget v0, v0, Landroid/graphics/Point;->y:I

    .line 267
    .line 268
    move-wide/from16 v24, v2

    .line 269
    .line 270
    int-to-double v2, v0

    .line 271
    mul-double v2, v2, v18

    .line 272
    .line 273
    aget-object v0, v15, p1

    .line 274
    .line 275
    iget v0, v0, Landroid/graphics/Point;->x:I

    .line 276
    .line 277
    neg-int v0, v0

    .line 278
    move-wide/from16 v26, v2

    .line 279
    .line 280
    int-to-double v2, v0

    .line 281
    mul-double v2, v2, v18

    .line 282
    .line 283
    aget-object v0, v15, p1

    .line 284
    .line 285
    iget v0, v0, Landroid/graphics/Point;->y:I

    .line 286
    .line 287
    move-wide/from16 v17, v2

    .line 288
    .line 289
    int-to-double v2, v0

    .line 290
    mul-double v2, v2, v22

    .line 291
    .line 292
    aget-object v0, v15, p1

    .line 293
    .line 294
    move-wide/from16 v22, v2

    .line 295
    .line 296
    add-double v2, v24, v26

    .line 297
    .line 298
    double-to-int v2, v2

    .line 299
    iput v2, v0, Landroid/graphics/Point;->x:I

    .line 300
    .line 301
    aget-object v0, v15, p1

    .line 302
    .line 303
    add-double v3, v17, v22

    .line 304
    .line 305
    double-to-int v3, v3

    .line 306
    iput v3, v0, Landroid/graphics/Point;->y:I

    .line 307
    .line 308
    new-instance v0, Landroid/graphics/Point;

    .line 309
    .line 310
    iget v4, v13, Lmjr;->c:I

    .line 311
    .line 312
    add-int/2addr v4, v2

    .line 313
    invoke-direct {v0, v4, v3}, Landroid/graphics/Point;-><init>(II)V

    .line 314
    .line 315
    .line 316
    aput-object v0, v15, p0

    .line 317
    .line 318
    new-instance v0, Landroid/graphics/Point;

    .line 319
    .line 320
    iget v13, v13, Lmjr;->d:I

    .line 321
    .line 322
    add-int/2addr v3, v13

    .line 323
    invoke-direct {v0, v4, v3}, Landroid/graphics/Point;-><init>(II)V

    .line 324
    .line 325
    .line 326
    aput-object v0, v15, v20

    .line 327
    .line 328
    new-instance v0, Landroid/graphics/Point;

    .line 329
    .line 330
    invoke-direct {v0, v2, v3}, Landroid/graphics/Point;-><init>(II)V

    .line 331
    .line 332
    .line 333
    aput-object v0, v15, v16

    .line 334
    .line 335
    move/from16 v0, p1

    .line 336
    .line 337
    const/4 v14, 0x4

    .line 338
    :goto_4
    if-ge v0, v14, :cond_4

    .line 339
    .line 340
    aget-object v2, v15, v0

    .line 341
    .line 342
    iget v3, v2, Landroid/graphics/Point;->x:I

    .line 343
    .line 344
    invoke-static {v10, v3}, Ljava/lang/Math;->min(II)I

    .line 345
    .line 346
    .line 347
    move-result v10

    .line 348
    iget v3, v2, Landroid/graphics/Point;->x:I

    .line 349
    .line 350
    invoke-static {v8, v3}, Ljava/lang/Math;->max(II)I

    .line 351
    .line 352
    .line 353
    move-result v8

    .line 354
    iget v3, v2, Landroid/graphics/Point;->y:I

    .line 355
    .line 356
    invoke-static {v11, v3}, Ljava/lang/Math;->min(II)I

    .line 357
    .line 358
    .line 359
    move-result v11

    .line 360
    iget v2, v2, Landroid/graphics/Point;->y:I

    .line 361
    .line 362
    invoke-static {v9, v2}, Ljava/lang/Math;->max(II)I

    .line 363
    .line 364
    .line 365
    move-result v9

    .line 366
    add-int/lit8 v0, v0, 0x1

    .line 367
    .line 368
    const/4 v14, 0x4

    .line 369
    goto :goto_4

    .line 370
    :cond_4
    move/from16 v2, p0

    .line 371
    .line 372
    move/from16 v4, p1

    .line 373
    .line 374
    move-object/from16 v0, v21

    .line 375
    .line 376
    goto/16 :goto_3

    .line 377
    .line 378
    :cond_5
    move-object/from16 v21, v0

    .line 379
    .line 380
    move/from16 p0, v2

    .line 381
    .line 382
    move/from16 p1, v4

    .line 383
    .line 384
    const/16 v16, 0x3

    .line 385
    .line 386
    const/16 v20, 0x2

    .line 387
    .line 388
    iget v0, v7, Lmjr;->a:I

    .line 389
    .line 390
    iget v2, v7, Lmjr;->b:I

    .line 391
    .line 392
    iget v3, v7, Lmjr;->e:F

    .line 393
    .line 394
    float-to-double v3, v3

    .line 395
    invoke-static {v3, v4}, Ljava/lang/Math;->toRadians(D)D

    .line 396
    .line 397
    .line 398
    move-result-wide v6

    .line 399
    invoke-static {v6, v7}, Ljava/lang/Math;->sin(D)D

    .line 400
    .line 401
    .line 402
    move-result-wide v6

    .line 403
    invoke-static {v3, v4}, Ljava/lang/Math;->toRadians(D)D

    .line 404
    .line 405
    .line 406
    move-result-wide v3

    .line 407
    invoke-static {v3, v4}, Ljava/lang/Math;->cos(D)D

    .line 408
    .line 409
    .line 410
    move-result-wide v3

    .line 411
    new-instance v13, Landroid/graphics/Point;

    .line 412
    .line 413
    invoke-direct {v13, v10, v11}, Landroid/graphics/Point;-><init>(II)V

    .line 414
    .line 415
    .line 416
    const/4 v14, 0x4

    .line 417
    new-array v15, v14, [Landroid/graphics/Point;

    .line 418
    .line 419
    aput-object v13, v15, p1

    .line 420
    .line 421
    new-instance v13, Landroid/graphics/Point;

    .line 422
    .line 423
    invoke-direct {v13, v8, v11}, Landroid/graphics/Point;-><init>(II)V

    .line 424
    .line 425
    .line 426
    aput-object v13, v15, p0

    .line 427
    .line 428
    new-instance v11, Landroid/graphics/Point;

    .line 429
    .line 430
    invoke-direct {v11, v8, v9}, Landroid/graphics/Point;-><init>(II)V

    .line 431
    .line 432
    .line 433
    aput-object v11, v15, v20

    .line 434
    .line 435
    new-instance v8, Landroid/graphics/Point;

    .line 436
    .line 437
    invoke-direct {v8, v10, v9}, Landroid/graphics/Point;-><init>(II)V

    .line 438
    .line 439
    .line 440
    aput-object v8, v15, v16

    .line 441
    .line 442
    move/from16 v8, p1

    .line 443
    .line 444
    const/4 v14, 0x4

    .line 445
    :goto_5
    if-ge v8, v14, :cond_6

    .line 446
    .line 447
    aget-object v9, v15, v8

    .line 448
    .line 449
    iget v9, v9, Landroid/graphics/Point;->x:I

    .line 450
    .line 451
    int-to-double v9, v9

    .line 452
    mul-double/2addr v9, v3

    .line 453
    aget-object v11, v15, v8

    .line 454
    .line 455
    iget v11, v11, Landroid/graphics/Point;->y:I

    .line 456
    .line 457
    move-object v13, v15

    .line 458
    int-to-double v14, v11

    .line 459
    mul-double/2addr v14, v6

    .line 460
    aget-object v11, v13, v8

    .line 461
    .line 462
    iget v11, v11, Landroid/graphics/Point;->x:I

    .line 463
    .line 464
    move-wide/from16 v17, v3

    .line 465
    .line 466
    int-to-double v3, v11

    .line 467
    mul-double/2addr v3, v6

    .line 468
    aget-object v11, v13, v8

    .line 469
    .line 470
    iget v11, v11, Landroid/graphics/Point;->y:I

    .line 471
    .line 472
    move-wide/from16 v19, v3

    .line 473
    .line 474
    int-to-double v3, v11

    .line 475
    mul-double v3, v3, v17

    .line 476
    .line 477
    aget-object v11, v13, v8

    .line 478
    .line 479
    sub-double/2addr v9, v14

    .line 480
    double-to-int v9, v9

    .line 481
    iput v9, v11, Landroid/graphics/Point;->x:I

    .line 482
    .line 483
    aget-object v9, v13, v8

    .line 484
    .line 485
    add-double v3, v19, v3

    .line 486
    .line 487
    double-to-int v3, v3

    .line 488
    iput v3, v9, Landroid/graphics/Point;->y:I

    .line 489
    .line 490
    aget-object v3, v13, v8

    .line 491
    .line 492
    invoke-virtual {v3, v0, v2}, Landroid/graphics/Point;->offset(II)V

    .line 493
    .line 494
    .line 495
    add-int/lit8 v8, v8, 0x1

    .line 496
    .line 497
    move-object v15, v13

    .line 498
    move-wide/from16 v3, v17

    .line 499
    .line 500
    const/4 v14, 0x4

    .line 501
    goto :goto_5

    .line 502
    :cond_6
    move-object v13, v15

    .line 503
    invoke-static {v13}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 504
    .line 505
    .line 506
    move-result-object v10

    .line 507
    new-instance v7, Laatv;

    .line 508
    .line 509
    sget-object v0, Laauk;->a:Lwrg;

    .line 510
    .line 511
    new-instance v2, Lvnj;

    .line 512
    .line 513
    const/16 v3, 0x11

    .line 514
    .line 515
    invoke-direct {v2, v3}, Lvnj;-><init>(I)V

    .line 516
    .line 517
    .line 518
    invoke-static {v12, v2}, Lwcs;->ad(Ljava/util/List;Lwqz;)Ljava/util/List;

    .line 519
    .line 520
    .line 521
    move-result-object v2

    .line 522
    invoke-virtual {v0, v2}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 523
    .line 524
    .line 525
    move-result-object v8

    .line 526
    invoke-static {v10}, Lzyt;->a(Ljava/util/List;)Landroid/graphics/Rect;

    .line 527
    .line 528
    .line 529
    move-result-object v9

    .line 530
    new-instance v0, Ljava/util/HashMap;

    .line 531
    .line 532
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 533
    .line 534
    .line 535
    invoke-interface {v12}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 536
    .line 537
    .line 538
    move-result-object v2

    .line 539
    :goto_6
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 540
    .line 541
    .line 542
    move-result v3

    .line 543
    if-eqz v3, :cond_8

    .line 544
    .line 545
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 546
    .line 547
    .line 548
    move-result-object v3

    .line 549
    check-cast v3, Laatt;

    .line 550
    .line 551
    iget-object v3, v3, Laatu;->d:Ljava/lang/String;

    .line 552
    .line 553
    invoke-virtual {v0, v3}, Ljava/util/HashMap;->containsKey(Ljava/lang/Object;)Z

    .line 554
    .line 555
    .line 556
    move-result v4

    .line 557
    if-eqz v4, :cond_7

    .line 558
    .line 559
    invoke-virtual {v0, v3}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 560
    .line 561
    .line 562
    move-result-object v4

    .line 563
    check-cast v4, Ljava/lang/Integer;

    .line 564
    .line 565
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 566
    .line 567
    .line 568
    move-result v4

    .line 569
    goto :goto_7

    .line 570
    :cond_7
    move/from16 v4, p1

    .line 571
    .line 572
    :goto_7
    add-int/lit8 v4, v4, 0x1

    .line 573
    .line 574
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 575
    .line 576
    .line 577
    move-result-object v4

    .line 578
    invoke-virtual {v0, v3, v4}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 579
    .line 580
    .line 581
    goto :goto_6

    .line 582
    :cond_8
    invoke-virtual {v0}, Ljava/util/HashMap;->entrySet()Ljava/util/Set;

    .line 583
    .line 584
    .line 585
    move-result-object v0

    .line 586
    invoke-interface {v0}, Ljava/util/Set;->isEmpty()Z

    .line 587
    .line 588
    .line 589
    move-result v2

    .line 590
    const-string v3, "und"

    .line 591
    .line 592
    if-nez v2, :cond_9

    .line 593
    .line 594
    sget-object v2, Laauk;->b:Ljava/util/Comparator;

    .line 595
    .line 596
    invoke-static {v0, v2}, Ljava/util/Collections;->max(Ljava/util/Collection;Ljava/util/Comparator;)Ljava/lang/Object;

    .line 597
    .line 598
    .line 599
    move-result-object v0

    .line 600
    check-cast v0, Ljava/util/Map$Entry;

    .line 601
    .line 602
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 603
    .line 604
    .line 605
    move-result-object v0

    .line 606
    check-cast v0, Ljava/lang/String;

    .line 607
    .line 608
    invoke-static {v0}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 609
    .line 610
    .line 611
    move-result v2

    .line 612
    if-eqz v2, :cond_a

    .line 613
    .line 614
    :cond_9
    move-object v11, v3

    .line 615
    goto :goto_8

    .line 616
    :cond_a
    move-object v11, v0

    .line 617
    :goto_8
    invoke-direct/range {v7 .. v12}, Laatv;-><init>(Ljava/lang/String;Landroid/graphics/Rect;Ljava/util/List;Ljava/lang/String;Ljava/util/List;)V

    .line 618
    .line 619
    .line 620
    invoke-virtual {v1, v7}, Lwys;->h(Ljava/lang/Object;)V

    .line 621
    .line 622
    .line 623
    add-int/lit8 v5, v5, 0x1

    .line 624
    .line 625
    const/4 v3, 0x4

    .line 626
    move/from16 v2, p0

    .line 627
    .line 628
    move/from16 v4, p1

    .line 629
    .line 630
    move-object/from16 v0, v21

    .line 631
    .line 632
    goto/16 :goto_1

    .line 633
    .line 634
    :cond_b
    invoke-virtual {v1}, Lwys;->g()Lwyx;

    .line 635
    .line 636
    .line 637
    move-result-object v0

    .line 638
    new-instance v1, Laaqf;

    .line 639
    .line 640
    sget-object v2, Laauk;->a:Lwrg;

    .line 641
    .line 642
    new-instance v3, Lvnj;

    .line 643
    .line 644
    const/16 v4, 0xf

    .line 645
    .line 646
    invoke-direct {v3, v4}, Lvnj;-><init>(I)V

    .line 647
    .line 648
    .line 649
    invoke-static {v0, v3}, Lwcs;->ad(Ljava/util/List;Lwqz;)Ljava/util/List;

    .line 650
    .line 651
    .line 652
    move-result-object v3

    .line 653
    invoke-virtual {v2, v3}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 654
    .line 655
    .line 656
    invoke-direct {v1, v0}, Laaqf;-><init>(Ljava/util/List;)V

    .line 657
    .line 658
    .line 659
    return-object v1

    .line 660
    :catch_0
    move-exception v0

    .line 661
    new-instance v1, Lzwr;

    .line 662
    .line 663
    const-string v2, "Failed to run legacy text recognizer."

    .line 664
    .line 665
    invoke-direct {v1, v2, v0}, Lzwr;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 666
    .line 667
    .line 668
    throw v1

    .line 669
    :cond_c
    new-instance v0, Lzwr;

    .line 670
    .line 671
    const-string v1, "Waiting for the text recognition module to be downloaded. Please wait."

    .line 672
    .line 673
    const/16 v2, 0xe

    .line 674
    .line 675
    invoke-direct {v0, v1, v2}, Lzwr;-><init>(Ljava/lang/String;I)V

    .line 676
    .line 677
    .line 678
    throw v0
.end method
