.class public final Lkpp;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static b:Lkpp;


# instance fields
.field public final a:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 73
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Lcom/google/android/enterprise/connectedapps/internal/BundleCallReceiver;

    invoke-direct {v0}, Lcom/google/android/enterprise/connectedapps/internal/BundleCallReceiver;-><init>()V

    iput-object v0, p0, Lkpp;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    .line 69
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Lkur;

    invoke-direct {v0, p1}, Lkur;-><init>(Landroid/content/Context;)V

    iput-object v0, p0, Lkpp;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;[B)V
    .locals 9

    .line 1
    sget-object p2, Llfw;->l:Lrig;

    .line 2
    .line 3
    new-instance p2, Llfv;

    .line 4
    .line 5
    const-string v0, "FIREBASE_ML_SDK"

    .line 6
    .line 7
    invoke-direct {p2, p1, v0}, Llfv;-><init>(Landroid/content/Context;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    sget-object p1, Llha;->b:Llha;

    .line 11
    .line 12
    invoke-virtual {p2, p1}, Llfv;->b(Llha;)V

    .line 13
    .line 14
    .line 15
    new-instance v1, Llfw;

    .line 16
    .line 17
    iget-object v2, p2, Llfv;->a:Landroid/content/Context;

    .line 18
    .line 19
    iget-object v3, p2, Llfv;->b:Ljava/lang/String;

    .line 20
    .line 21
    iget-object v5, p2, Llfv;->c:Llha;

    .line 22
    .line 23
    const/4 v7, 0x0

    .line 24
    iget-object v8, p2, Llfv;->d:Llhc;

    .line 25
    .line 26
    const/4 v4, 0x0

    .line 27
    const/4 v6, 0x0

    .line 28
    invoke-direct/range {v1 .. v8}, Llfw;-><init>(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Llha;Llgc;Llgx;Llhc;)V

    .line 29
    .line 30
    .line 31
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 32
    .line 33
    .line 34
    :try_start_0
    invoke-static {v0}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 35
    .line 36
    .line 37
    move-result p1

    .line 38
    new-instance p2, Ljava/lang/IllegalArgumentException;

    .line 39
    .line 40
    const-string v2, "Clearcut does not support setting log source int values (%s, %d). Use log source name instead."

    .line 41
    .line 42
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    const/4 v3, 0x2

    .line 47
    new-array v3, v3, [Ljava/lang/Object;

    .line 48
    .line 49
    const/4 v4, 0x0

    .line 50
    aput-object v0, v3, v4

    .line 51
    .line 52
    const/4 v0, 0x1

    .line 53
    aput-object p1, v3, v0

    .line 54
    .line 55
    invoke-static {v2, v3}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    invoke-direct {p2, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    throw p2
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 63
    :catch_0
    iput-object v1, p0, Lkpp;->a:Ljava/lang/Object;

    .line 64
    .line 65
    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;)V
    .locals 0

    .line 66
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lkpp;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;[B)V
    .locals 0

    .line 67
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lkpp;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([B)V
    .locals 1

    .line 70
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance p1, Ljava/util/concurrent/atomic/AtomicInteger;

    const/4 v0, 0x1

    invoke-direct {p1, v0}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    iput-object p1, p0, Lkpp;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([B[B)V
    .locals 0

    .line 68
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance p1, Lmgy;

    invoke-direct {p1}, Lmgy;-><init>()V

    iput-object p1, p0, Lkpp;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([B[B[B)V
    .locals 0

    .line 71
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance p1, Ljava/util/ArrayList;

    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    iput-object p1, p0, Lkpp;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([C)V
    .locals 0

    .line 72
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance p1, Ljava/util/HashMap;

    invoke-direct {p1}, Ljava/util/HashMap;-><init>()V

    iput-object p1, p0, Lkpp;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Llae;)V
    .locals 2

    .line 1
    iget-object v0, p1, Llae;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, [B

    .line 4
    .line 5
    invoke-static {v0}, Laawg;->s([B)Laawg;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    new-instance v1, Llhd;

    .line 10
    .line 11
    invoke-static {v0}, Llqe;->av(Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lkpp;->a:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast p0, Llfw;

    .line 17
    .line 18
    invoke-direct {v1, p0, v0}, Llhd;-><init>(Llfw;Laawg;)V

    .line 19
    .line 20
    .line 21
    iget p0, p1, Llae;->b:I

    .line 22
    .line 23
    add-int/lit8 p0, p0, -0x1

    .line 24
    .line 25
    const/4 p1, 0x0

    .line 26
    const/4 v0, 0x1

    .line 27
    if-eq p0, v0, :cond_0

    .line 28
    .line 29
    move p0, p1

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    move p0, v0

    .line 32
    :goto_0
    invoke-static {p0}, La;->aC(I)I

    .line 33
    .line 34
    .line 35
    move-result p0

    .line 36
    iput p0, v1, Llfx;->l:I

    .line 37
    .line 38
    iget-boolean p0, v1, Llhd;->b:Z

    .line 39
    .line 40
    if-nez p0, :cond_1

    .line 41
    .line 42
    iput-boolean v0, v1, Llhd;->b:Z

    .line 43
    .line 44
    iget-object p0, v1, Llhd;->a:Llfw;

    .line 45
    .line 46
    iget-object p0, p0, Llfw;->f:Llgc;

    .line 47
    .line 48
    check-cast p0, Llhh;

    .line 49
    .line 50
    invoke-virtual {p0, v1}, Llhh;->b(Llfx;)Lmgt;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    new-instance v0, Llag;

    .line 55
    .line 56
    invoke-direct {v0, p1}, Llag;-><init>(I)V

    .line 57
    .line 58
    .line 59
    invoke-virtual {p0, v0}, Lmgt;->l(Lmgm;)V

    .line 60
    .line 61
    .line 62
    return-void

    .line 63
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 64
    .line 65
    const-string p1, "do not reuse LogEventBuilder"

    .line 66
    .line 67
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    throw p0
.end method

.method public final b(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V
    .locals 1

    .line 1
    const/4 v0, 0x6

    .line 2
    invoke-virtual {p0, v0}, Lkpp;->c(I)Z

    .line 3
    .line 4
    .line 5
    move-result p0

    .line 6
    if-eqz p0, :cond_0

    .line 7
    .line 8
    invoke-static {p1, p2, p3}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final c(I)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lkpp;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ljava/lang/String;

    .line 4
    .line 5
    invoke-static {p0, p1}, Landroid/util/Log;->isLoggable(Ljava/lang/String;I)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final d(Landroid/content/Context;JIJI[BLlch;)[B
    .locals 21

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-wide/from16 v2, p2

    .line 4
    .line 5
    move-wide/from16 v4, p5

    .line 6
    .line 7
    move/from16 v0, p7

    .line 8
    .line 9
    move-object/from16 v6, p9

    .line 10
    .line 11
    const-string v7, "throwable"

    .line 12
    .line 13
    const-wide/16 v8, 0x1388

    .line 14
    .line 15
    :try_start_0
    iget-object v10, v1, Lkpp;->a:Ljava/lang/Object;

    .line 16
    .line 17
    move-object v11, v10

    .line 18
    check-cast v11, Lcom/google/android/enterprise/connectedapps/internal/BundleCallReceiver;

    .line 19
    .line 20
    move/from16 v12, p4

    .line 21
    .line 22
    move-object/from16 v13, p8

    .line 23
    .line 24
    invoke-virtual {v11, v2, v3, v12, v13}, Lcom/google/android/enterprise/connectedapps/internal/BundleCallReceiver;->getPreparedCall(JI[B)Landroid/os/Bundle;

    .line 25
    .line 26
    .line 27
    move-result-object v11

    .line 28
    const-wide v12, -0x3098796f114221f1L    # -3.325297910010015E74

    .line 29
    .line 30
    .line 31
    .line 32
    .line 33
    cmp-long v12, v4, v12

    .line 34
    .line 35
    const-wide v13, 0x833fdd7ae22a299L

    .line 36
    .line 37
    .line 38
    .line 39
    .line 40
    const-wide v15, 0x3eb8a8ce5a1fe6a3L    # 1.4698146988387357E-6

    .line 41
    .line 42
    .line 43
    .line 44
    .line 45
    const-wide v17, 0x22a4074086092da0L    # 8.21214771559004E-142

    .line 46
    .line 47
    .line 48
    .line 49
    .line 50
    if-eqz v12, :cond_0

    .line 51
    .line 52
    cmp-long v19, v4, v17

    .line 53
    .line 54
    if-eqz v19, :cond_0

    .line 55
    .line 56
    cmp-long v19, v4, v15

    .line 57
    .line 58
    if-eqz v19, :cond_0

    .line 59
    .line 60
    cmp-long v19, v4, v13

    .line 61
    .line 62
    if-eqz v19, :cond_0

    .line 63
    .line 64
    const-wide v19, 0x16704484bc58bdcbL

    .line 65
    .line 66
    .line 67
    .line 68
    .line 69
    cmp-long v19, v4, v19

    .line 70
    .line 71
    if-eqz v19, :cond_0

    .line 72
    .line 73
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 74
    .line 75
    const-string v6, "Unknown type identifier "

    .line 76
    .line 77
    invoke-static {v4, v5, v6}, La;->co(JLjava/lang/String;)Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v4

    .line 81
    invoke-direct {v0, v4}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    throw v0

    .line 85
    :cond_0
    move-wide/from16 v19, v13

    .line 86
    .line 87
    invoke-virtual/range {p1 .. p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 88
    .line 89
    .line 90
    move-result-object v13
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/Error; {:try_start_0 .. :try_end_0} :catch_0

    .line 91
    const-string v14, "Invalid method identifier"

    .line 92
    .line 93
    if-nez v12, :cond_2

    .line 94
    .line 95
    :try_start_1
    sget-object v4, Lttp;->a:Lttp;

    .line 96
    .line 97
    iget-object v4, v4, Lttp;->c:[Llcx;

    .line 98
    .line 99
    array-length v5, v4

    .line 100
    const/16 v5, 0xa

    .line 101
    .line 102
    if-ge v0, v5, :cond_1

    .line 103
    .line 104
    aget-object v0, v4, v0

    .line 105
    .line 106
    invoke-interface {v0, v13, v11, v6}, Llcx;->a(Landroid/content/Context;Landroid/os/Bundle;Llch;)Landroid/os/Bundle;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    goto :goto_0

    .line 111
    :cond_1
    new-instance v4, Ljava/lang/IllegalArgumentException;

    .line 112
    .line 113
    invoke-static {v0, v14}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object v0

    .line 117
    invoke-direct {v4, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 118
    .line 119
    .line 120
    throw v4

    .line 121
    :cond_2
    cmp-long v12, v4, v17

    .line 122
    .line 123
    if-nez v12, :cond_4

    .line 124
    .line 125
    sget-object v4, Ltsv;->a:Ltsv;

    .line 126
    .line 127
    iget-object v4, v4, Ltsv;->c:[Llcx;

    .line 128
    .line 129
    array-length v5, v4

    .line 130
    const/4 v5, 0x4

    .line 131
    if-ge v0, v5, :cond_3

    .line 132
    .line 133
    aget-object v0, v4, v0

    .line 134
    .line 135
    invoke-interface {v0, v13, v11, v6}, Llcx;->a(Landroid/content/Context;Landroid/os/Bundle;Llch;)Landroid/os/Bundle;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    goto :goto_0

    .line 140
    :cond_3
    new-instance v4, Ljava/lang/IllegalArgumentException;

    .line 141
    .line 142
    invoke-static {v0, v14}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 143
    .line 144
    .line 145
    move-result-object v0

    .line 146
    invoke-direct {v4, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 147
    .line 148
    .line 149
    throw v4

    .line 150
    :cond_4
    cmp-long v12, v4, v15

    .line 151
    .line 152
    if-nez v12, :cond_6

    .line 153
    .line 154
    sget-object v4, Lsfr;->a:Lsfr;

    .line 155
    .line 156
    iget-object v4, v4, Lsfr;->c:[Llcx;

    .line 157
    .line 158
    array-length v5, v4

    .line 159
    if-gtz v0, :cond_5

    .line 160
    .line 161
    aget-object v0, v4, v0

    .line 162
    .line 163
    invoke-interface {v0, v13, v11, v6}, Llcx;->a(Landroid/content/Context;Landroid/os/Bundle;Llch;)Landroid/os/Bundle;

    .line 164
    .line 165
    .line 166
    move-result-object v0

    .line 167
    goto :goto_0

    .line 168
    :cond_5
    new-instance v4, Ljava/lang/IllegalArgumentException;

    .line 169
    .line 170
    invoke-static {v0, v14}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 171
    .line 172
    .line 173
    move-result-object v0

    .line 174
    invoke-direct {v4, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 175
    .line 176
    .line 177
    throw v4

    .line 178
    :cond_6
    cmp-long v4, v4, v19

    .line 179
    .line 180
    if-nez v4, :cond_8

    .line 181
    .line 182
    sget-object v4, Lsfo;->a:Lsfo;

    .line 183
    .line 184
    iget-object v4, v4, Lsfo;->c:[Llcx;

    .line 185
    .line 186
    array-length v5, v4

    .line 187
    if-gtz v0, :cond_7

    .line 188
    .line 189
    aget-object v0, v4, v0

    .line 190
    .line 191
    invoke-interface {v0, v13, v11, v6}, Llcx;->a(Landroid/content/Context;Landroid/os/Bundle;Llch;)Landroid/os/Bundle;

    .line 192
    .line 193
    .line 194
    move-result-object v0

    .line 195
    goto :goto_0

    .line 196
    :cond_7
    new-instance v4, Ljava/lang/IllegalArgumentException;

    .line 197
    .line 198
    invoke-static {v0, v14}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 199
    .line 200
    .line 201
    move-result-object v0

    .line 202
    invoke-direct {v4, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 203
    .line 204
    .line 205
    throw v4

    .line 206
    :cond_8
    sget-object v4, Lsgh;->a:Lsgh;

    .line 207
    .line 208
    iget-object v4, v4, Lsgh;->c:[Llcx;

    .line 209
    .line 210
    array-length v5, v4

    .line 211
    if-gtz v0, :cond_9

    .line 212
    .line 213
    aget-object v0, v4, v0

    .line 214
    .line 215
    invoke-interface {v0, v13, v11, v6}, Llcx;->a(Landroid/content/Context;Landroid/os/Bundle;Llch;)Landroid/os/Bundle;

    .line 216
    .line 217
    .line 218
    move-result-object v0

    .line 219
    :goto_0
    check-cast v10, Lcom/google/android/enterprise/connectedapps/internal/BundleCallReceiver;

    .line 220
    .line 221
    invoke-virtual {v10, v2, v3, v0}, Lcom/google/android/enterprise/connectedapps/internal/BundleCallReceiver;->prepareResponse(JLandroid/os/Bundle;)[B

    .line 222
    .line 223
    .line 224
    move-result-object v0

    .line 225
    return-object v0

    .line 226
    :cond_9
    new-instance v4, Ljava/lang/IllegalArgumentException;

    .line 227
    .line 228
    invoke-static {v0, v14}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 229
    .line 230
    .line 231
    move-result-object v0

    .line 232
    invoke-direct {v4, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 233
    .line 234
    .line 235
    throw v4
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/Error; {:try_start_1 .. :try_end_1} :catch_0

    .line 236
    :catch_0
    move-exception v0

    .line 237
    const-class v4, Llcs;

    .line 238
    .line 239
    new-instance v5, Landroid/os/Bundle;

    .line 240
    .line 241
    invoke-virtual {v4}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 242
    .line 243
    .line 244
    move-result-object v4

    .line 245
    invoke-direct {v5, v4}, Landroid/os/Bundle;-><init>(Ljava/lang/ClassLoader;)V

    .line 246
    .line 247
    .line 248
    invoke-virtual {v5, v7, v0}, Landroid/os/Bundle;->putSerializable(Ljava/lang/String;Ljava/io/Serializable;)V

    .line 249
    .line 250
    .line 251
    iget-object v0, v1, Lkpp;->a:Ljava/lang/Object;

    .line 252
    .line 253
    check-cast v0, Lcom/google/android/enterprise/connectedapps/internal/BundleCallReceiver;

    .line 254
    .line 255
    invoke-virtual {v0, v2, v3, v5}, Lcom/google/android/enterprise/connectedapps/internal/BundleCallReceiver;->prepareResponse(JLandroid/os/Bundle;)[B

    .line 256
    .line 257
    .line 258
    move-result-object v0

    .line 259
    new-instance v1, Landroid/os/Handler;

    .line 260
    .line 261
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 262
    .line 263
    .line 264
    move-result-object v2

    .line 265
    invoke-direct {v1, v2}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 266
    .line 267
    .line 268
    new-instance v2, Llcw;

    .line 269
    .line 270
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 271
    .line 272
    .line 273
    invoke-virtual {v1, v2, v8, v9}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 274
    .line 275
    .line 276
    return-object v0

    .line 277
    :catch_1
    move-exception v0

    .line 278
    const-class v4, Llcs;

    .line 279
    .line 280
    new-instance v5, Landroid/os/Bundle;

    .line 281
    .line 282
    invoke-virtual {v4}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 283
    .line 284
    .line 285
    move-result-object v4

    .line 286
    invoke-direct {v5, v4}, Landroid/os/Bundle;-><init>(Ljava/lang/ClassLoader;)V

    .line 287
    .line 288
    .line 289
    invoke-virtual {v5, v7, v0}, Landroid/os/Bundle;->putSerializable(Ljava/lang/String;Ljava/io/Serializable;)V

    .line 290
    .line 291
    .line 292
    iget-object v1, v1, Lkpp;->a:Ljava/lang/Object;

    .line 293
    .line 294
    check-cast v1, Lcom/google/android/enterprise/connectedapps/internal/BundleCallReceiver;

    .line 295
    .line 296
    invoke-virtual {v1, v2, v3, v5}, Lcom/google/android/enterprise/connectedapps/internal/BundleCallReceiver;->prepareResponse(JLandroid/os/Bundle;)[B

    .line 297
    .line 298
    .line 299
    move-result-object v1

    .line 300
    new-instance v2, Landroid/os/Handler;

    .line 301
    .line 302
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 303
    .line 304
    .line 305
    move-result-object v3

    .line 306
    invoke-direct {v2, v3}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 307
    .line 308
    .line 309
    new-instance v3, Llcw;

    .line 310
    .line 311
    invoke-direct {v3, v0}, Llcw;-><init>(Ljava/lang/RuntimeException;)V

    .line 312
    .line 313
    .line 314
    invoke-virtual {v2, v3, v8, v9}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 315
    .line 316
    .line 317
    return-object v1
.end method

.method public final e(Llad;Llaf;)Lkpp;
    .locals 1

    .line 1
    new-instance p2, Llad;

    .line 2
    .line 3
    const-string v0, "proto"

    .line 4
    .line 5
    invoke-direct {p2, v0}, Llad;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p2, p1}, Llad;->equals(Ljava/lang/Object;)Z

    .line 9
    .line 10
    .line 11
    move-result p2

    .line 12
    if-eqz p2, :cond_0

    .line 13
    .line 14
    iget-object p0, p0, Lkpp;->a:Ljava/lang/Object;

    .line 15
    .line 16
    new-instance p1, Lkpp;

    .line 17
    .line 18
    check-cast p0, Landroid/content/Context;

    .line 19
    .line 20
    const/4 p2, 0x0

    .line 21
    invoke-direct {p1, p0, p2}, Lkpp;-><init>(Landroid/content/Context;[B)V

    .line 22
    .line 23
    .line 24
    return-object p1

    .line 25
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 26
    .line 27
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    const-string p2, "Only \"proto\" encoding is supported by firelog1p. Got: "

    .line 32
    .line 33
    invoke-virtual {p2, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    throw p0
.end method

.method public final f()I
    .locals 0

    .line 1
    iget-object p0, p0, Lkpp;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 4
    .line 5
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndIncrement()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final g()V
    .locals 1

    .line 1
    iget-object p0, p0, Lkpp;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lmgy;

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    invoke-virtual {p0, v0}, Lmgy;->r(Ljava/lang/Object;)Z

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final h()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lkpp;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lmgy;

    .line 4
    .line 5
    invoke-virtual {p0}, Lmgy;->f()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final declared-synchronized i()Ljava/util/List;
    .locals 4

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    new-instance v0, Ljava/util/ArrayList;

    .line 3
    .line 4
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 5
    .line 6
    .line 7
    iget-object v1, p0, Lkpp;->a:Ljava/lang/Object;

    .line 8
    .line 9
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    if-eqz v3, :cond_0

    .line 18
    .line 19
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    check-cast v3, Lmba;

    .line 24
    .line 25
    invoke-virtual {v3}, Lmba;->a()Lltz;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    invoke-interface {v0, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    invoke-interface {v1}, Ljava/util/List;->clear()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 34
    .line 35
    .line 36
    monitor-exit p0

    .line 37
    return-object v0

    .line 38
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 39
    throw v0

    .line 40
    :catchall_0
    move-exception v0

    .line 41
    goto :goto_1
.end method

.method public final declared-synchronized j(Ljava/lang/String;Laavs;)Lmba;
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    new-instance v0, Lmba;

    .line 3
    .line 4
    invoke-direct {v0, p1, p2}, Lmba;-><init>(Ljava/lang/String;Laavs;)V

    .line 5
    .line 6
    .line 7
    iget-object p1, p0, Lkpp;->a:Ljava/lang/Object;

    .line 8
    .line 9
    invoke-interface {p1, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 10
    .line 11
    .line 12
    monitor-exit p0

    .line 13
    return-object v0

    .line 14
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 15
    throw p1

    .line 16
    :catchall_0
    move-exception p1

    .line 17
    goto :goto_0
.end method

.method public final k(Lcom/google/android/gms/common/api/Status;)V
    .locals 0

    .line 1
    :try_start_0
    iget-object p0, p0, Lkpp;->a:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Llli;->b(Lcom/google/android/gms/common/api/Status;)V
    :try_end_0
    .catch Landroid/os/RemoteException; {:try_start_0 .. :try_end_0} :catch_0

    .line 4
    .line 5
    .line 6
    goto :goto_0

    .line 7
    :catch_0
    const-string p0, "brella.ResultHdlingSvc"

    .line 8
    .line 9
    const-string p1, "An error occurred when trying to communicate with Brella."

    .line 10
    .line 11
    invoke-static {p0, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 12
    .line 13
    .line 14
    :goto_0
    return-void
.end method

.method public final l()Ljava/lang/String;
    .locals 1

    .line 1
    iget-object p0, p0, Lkpp;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, [B

    .line 4
    .line 5
    const/16 v0, 0xb

    .line 6
    .line 7
    invoke-static {p0, v0}, Landroid/util/Base64;->encodeToString([BI)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public final m(Llqs;)Ljava/lang/Class;
    .locals 0

    .line 1
    iget-object p0, p0, Lkpp;->a:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/lang/Class;

    .line 8
    .line 9
    return-object p0
.end method
