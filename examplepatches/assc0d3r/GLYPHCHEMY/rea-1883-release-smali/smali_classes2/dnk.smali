.class public final Ldnk;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Landroid/content/Context;

.field public final b:Ladil;

.field public final c:Ladjb;

.field public final d:Ladio;

.field public final e:Ladjd;

.field public final f:Lykw;

.field private final g:Ladci;

.field private final h:Ladil;

.field private i:Ladds;

.field private final j:Limy;


# direct methods
.method public constructor <init>(Landroid/content/Context;Ladci;Lykw;Ldoj;)V
    .locals 4

    .line 1
    const-string v0, "context"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "coroutineScope"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "provider"

    .line 12
    .line 13
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string v0, "sessionModifier"

    .line 17
    .line 18
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 22
    .line 23
    .line 24
    iput-object p1, p0, Ldnk;->a:Landroid/content/Context;

    .line 25
    .line 26
    iput-object p2, p0, Ldnk;->g:Ladci;

    .line 27
    .line 28
    iput-object p3, p0, Ldnk;->f:Lykw;

    .line 29
    .line 30
    const/4 p2, 0x1

    .line 31
    const/4 p3, 0x2

    .line 32
    invoke-static {p2, p2, p3}, Ladis;->d(III)Ladil;

    .line 33
    .line 34
    .line 35
    move-result-object p2

    .line 36
    iput-object p2, p0, Ldnk;->b:Ladil;

    .line 37
    .line 38
    new-instance p2, Ldnl;

    .line 39
    .line 40
    const/4 v0, 0x0

    .line 41
    invoke-direct {p2, v0}, Ldnl;-><init>([B)V

    .line 42
    .line 43
    .line 44
    invoke-static {p2}, Ladje;->a(Ljava/lang/Object;)Ladjd;

    .line 45
    .line 46
    .line 47
    move-result-object p2

    .line 48
    iput-object p2, p0, Ldnk;->e:Ladjd;

    .line 49
    .line 50
    new-instance v1, Ladin;

    .line 51
    .line 52
    invoke-direct {v1, p2, v0}, Ladin;-><init>(Ladjb;Ladds;)V

    .line 53
    .line 54
    .line 55
    iput-object v1, p0, Ldnk;->c:Ladjb;

    .line 56
    .line 57
    const/4 p2, 0x0

    .line 58
    const/16 v1, 0x64

    .line 59
    .line 60
    invoke-static {p2, v1, p3}, Ladis;->d(III)Ladil;

    .line 61
    .line 62
    .line 63
    move-result-object v2

    .line 64
    iput-object v2, p0, Ldnk;->h:Ladil;

    .line 65
    .line 66
    new-instance v3, Ladim;

    .line 67
    .line 68
    invoke-direct {v3, v2, v0}, Ladim;-><init>(Ladio;Ladds;)V

    .line 69
    .line 70
    .line 71
    iput-object v3, p0, Ldnk;->d:Ladio;

    .line 72
    .line 73
    invoke-static {p2, v1, p3}, Ladis;->d(III)Ladil;

    .line 74
    .line 75
    .line 76
    invoke-static {p2, v1, p3}, Ladis;->d(III)Ladil;

    .line 77
    .line 78
    .line 79
    new-instance p2, Limy;

    .line 80
    .line 81
    const-string p3, "<this>"

    .line 82
    .line 83
    invoke-static {p4, p3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    if-eqz p4, :cond_0

    .line 87
    .line 88
    new-instance p3, Ldmu;

    .line 89
    .line 90
    const/16 p4, 0xf

    .line 91
    .line 92
    invoke-direct {p3, p0, p4}, Ldmu;-><init>(Ljava/lang/Object;I)V

    .line 93
    .line 94
    .line 95
    invoke-direct {p2, p1, p3}, Limy;-><init>(Landroid/content/Context;Lacxs;)V

    .line 96
    .line 97
    .line 98
    iput-object p2, p0, Ldnk;->j:Limy;

    .line 99
    .line 100
    return-void

    .line 101
    :cond_0
    new-instance p0, Lacti;

    .line 102
    .line 103
    invoke-direct {p0}, Lacti;-><init>()V

    .line 104
    .line 105
    .line 106
    throw p0
.end method

.method public static final synthetic e(Ldnk;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Ldnk;->i:Ladds;

    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final a(Ljava/util/concurrent/CancellationException;)V
    .locals 2

    .line 1
    const-string v0, "AceEmbeddedSessionState"

    .line 2
    .line 3
    const-string v1, "Client-sdk running close() [AceEmbeddedLifecycle]"

    .line 4
    .line 5
    invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Ldnk;->i:Ladds;

    .line 9
    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    if-nez p1, :cond_0

    .line 13
    .line 14
    new-instance p1, Ldmj;

    .line 15
    .line 16
    invoke-direct {p1}, Ldmj;-><init>()V

    .line 17
    .line 18
    .line 19
    :cond_0
    invoke-interface {v0, p1}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 20
    .line 21
    .line 22
    :cond_1
    const/4 p1, 0x0

    .line 23
    iput-object p1, p0, Ldnk;->i:Ladds;

    .line 24
    .line 25
    return-void
.end method

.method public final b(Landroid/service/personalcontext/insight/ContextInsight;)V
    .locals 8

    .line 1
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    invoke-static {p1}, Lfhf;->ac(Landroid/service/personalcontext/insight/ContextInsight;)Ldos;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    instance-of v0, v0, Ldrn;

    .line 9
    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    iget-object p1, p0, Ldnk;->e:Ladjd;

    .line 13
    .line 14
    invoke-virtual {p1}, Ladjd;->c()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    check-cast p1, Ldnl;

    .line 19
    .line 20
    iget-object p1, p1, Ldnl;->a:Ldoe;

    .line 21
    .line 22
    instance-of v0, p1, Ldob;

    .line 23
    .line 24
    const-string v1, "AceEmbeddedSessionState"

    .line 25
    .line 26
    if-eqz v0, :cond_0

    .line 27
    .line 28
    const-string v0, "Client-sdk received ServerSideCloseInsight, transitioning to Shown.ServerClosing [AceEmbeddedLifecycle]"

    .line 29
    .line 30
    invoke-static {v1, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 31
    .line 32
    .line 33
    new-instance v0, Ldnz;

    .line 34
    .line 35
    check-cast p1, Ldob;

    .line 36
    .line 37
    invoke-virtual {p1}, Ldob;->a()Landroid/view/SurfaceControlViewHost$SurfacePackage;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    invoke-direct {v0, p1}, Ldnz;-><init>(Landroid/view/SurfaceControlViewHost$SurfacePackage;)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {p0, v0}, Ldnk;->d(Ldoe;)V

    .line 45
    .line 46
    .line 47
    return-void

    .line 48
    :cond_0
    const-string p1, "Client-sdk received ServerSideCloseInsight when not Shown, closing [AceEmbeddedLifecycle]"

    .line 49
    .line 50
    invoke-static {v1, p1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 51
    .line 52
    .line 53
    new-instance p1, Ldmn;

    .line 54
    .line 55
    invoke-direct {p1}, Ldmn;-><init>()V

    .line 56
    .line 57
    .line 58
    invoke-virtual {p0, p1}, Ldnk;->a(Ljava/util/concurrent/CancellationException;)V

    .line 59
    .line 60
    .line 61
    return-void

    .line 62
    :cond_1
    iget-object v0, p0, Ldnk;->h:Ladil;

    .line 63
    .line 64
    invoke-interface {v0, p1}, Ladil;->d(Ljava/lang/Object;)Z

    .line 65
    .line 66
    .line 67
    iget-object p0, p0, Ldnk;->j:Limy;

    .line 68
    .line 69
    const-string v0, "insight"

    .line 70
    .line 71
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    instance-of v0, p1, Landroid/service/personalcontext/insight/ActionableInsight;

    .line 75
    .line 76
    const-string v1, "AceEmbeddedEgressedInsightHandler"

    .line 77
    .line 78
    if-eqz v0, :cond_5

    .line 79
    .line 80
    check-cast p1, Landroid/service/personalcontext/insight/ActionableInsight;

    .line 81
    .line 82
    invoke-virtual {p1}, Landroid/service/personalcontext/insight/ActionableInsight;->getActionDetails()Landroid/service/personalcontext/insight/InsightActionDetails;

    .line 83
    .line 84
    .line 85
    move-result-object p1

    .line 86
    const-string v0, "getActionDetails(...)"

    .line 87
    .line 88
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {p1}, Landroid/service/personalcontext/insight/InsightActionDetails;->getRemoteAction()Landroid/app/RemoteAction;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    if-eqz v0, :cond_2

    .line 96
    .line 97
    invoke-static {v0}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/app/RemoteAction;)Landroid/app/PendingIntent;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    if-nez v0, :cond_3

    .line 102
    .line 103
    :cond_2
    invoke-virtual {p1}, Landroid/service/personalcontext/insight/InsightActionDetails;->getPendingIntent()Landroid/app/PendingIntent;

    .line 104
    .line 105
    .line 106
    move-result-object v0

    .line 107
    :cond_3
    if-nez v0, :cond_4

    .line 108
    .line 109
    const-string p0, "Client-sdk InsightActionDetails has no pendingIntent [AceEmbeddedLifecycle]"

    .line 110
    .line 111
    invoke-static {v1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 112
    .line 113
    .line 114
    return-void

    .line 115
    :cond_4
    const/4 p1, 0x0

    .line 116
    invoke-virtual {p0, v0, p1}, Limy;->d(Landroid/app/PendingIntent;Landroid/content/Intent;)Z

    .line 117
    .line 118
    .line 119
    return-void

    .line 120
    :cond_5
    invoke-static {}, La;->ae()I

    .line 121
    .line 122
    .line 123
    move-result v0

    .line 124
    const v2, 0x387522

    .line 125
    .line 126
    .line 127
    if-lt v0, v2, :cond_8

    .line 128
    .line 129
    instance-of v0, p1, Landroid/service/personalcontext/insight/PromptInsight;

    .line 130
    .line 131
    if-eqz v0, :cond_8

    .line 132
    .line 133
    check-cast p1, Landroid/service/personalcontext/insight/PromptInsight;

    .line 134
    .line 135
    invoke-virtual {p1}, Landroid/service/personalcontext/insight/PromptInsight;->getPromptIntent()Landroid/app/PendingIntent;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    if-nez v0, :cond_6

    .line 140
    .line 141
    const-string p0, "Client-sdk PromptInsight has no promptIntent [AceEmbeddedLifecycle]"

    .line 142
    .line 143
    invoke-static {v1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 144
    .line 145
    .line 146
    return-void

    .line 147
    :cond_6
    invoke-virtual {v0}, Landroid/app/PendingIntent;->getIntentSender()Landroid/content/IntentSender;

    .line 148
    .line 149
    .line 150
    move-result-object v2

    .line 151
    invoke-static {v2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 152
    .line 153
    .line 154
    invoke-virtual {p1}, Landroid/service/personalcontext/insight/PromptInsight;->getInsightId()Ljava/util/UUID;

    .line 155
    .line 156
    .line 157
    move-result-object p1

    .line 158
    const-string v2, "getInsightId(...)"

    .line 159
    .line 160
    invoke-static {p1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 161
    .line 162
    .line 163
    iget-object v2, p0, Limy;->c:Ljava/lang/Object;

    .line 164
    .line 165
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 166
    .line 167
    .line 168
    move-result-wide v3

    .line 169
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 170
    .line 171
    .line 172
    move-result-object v3

    .line 173
    check-cast v2, Lj$/util/concurrent/ConcurrentHashMap;

    .line 174
    .line 175
    invoke-virtual {v2, p1, v3}, Lj$/util/concurrent/ConcurrentHashMap;->putIfAbsent(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 176
    .line 177
    .line 178
    move-result-object v3

    .line 179
    check-cast v3, Ljava/lang/Long;

    .line 180
    .line 181
    if-eqz v3, :cond_7

    .line 182
    .line 183
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 184
    .line 185
    .line 186
    move-result-wide p0

    .line 187
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    .line 188
    .line 189
    .line 190
    move-result-wide v2

    .line 191
    sub-long/2addr p0, v2

    .line 192
    new-instance v0, Ljava/lang/StringBuilder;

    .line 193
    .line 194
    const-string v2, "Client-sdk PromptInsight result still pending after "

    .line 195
    .line 196
    invoke-direct {v0, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 197
    .line 198
    .line 199
    invoke-virtual {v0, p0, p1}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 200
    .line 201
    .line 202
    const-string p0, "ms, ignoring tap. If this persists, the launched activity likely failed to start (check system_server for a Permission Denial) [AceEmbeddedLifecycle]"

    .line 203
    .line 204
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 205
    .line 206
    .line 207
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 208
    .line 209
    .line 210
    move-result-object p0

    .line 211
    invoke-static {v1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 212
    .line 213
    .line 214
    goto :goto_0

    .line 215
    :cond_7
    new-instance v1, Landroid/content/Intent;

    .line 216
    .line 217
    invoke-direct {v1}, Landroid/content/Intent;-><init>()V

    .line 218
    .line 219
    .line 220
    invoke-virtual {p1}, Ljava/util/UUID;->toString()Ljava/lang/String;

    .line 221
    .line 222
    .line 223
    move-result-object v3

    .line 224
    const-string v4, "com.android.personalcontext.ace.extra.PROMPT_INPUT_INSIGHT_ID_STRING"

    .line 225
    .line 226
    invoke-virtual {v1, v4, v3}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 227
    .line 228
    .line 229
    move-result-object v1

    .line 230
    const-string v3, "putExtra(...)"

    .line 231
    .line 232
    invoke-static {v1, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 233
    .line 234
    .line 235
    new-instance v4, Ldnh;

    .line 236
    .line 237
    const/4 v5, 0x1

    .line 238
    invoke-direct {v4, p0, p1, v5}, Ldnh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 239
    .line 240
    .line 241
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 242
    .line 243
    .line 244
    move-result-object v5

    .line 245
    const-string v6, "getMainLooper(...)"

    .line 246
    .line 247
    invoke-static {v5, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 248
    .line 249
    .line 250
    const-string v6, "<this>"

    .line 251
    .line 252
    invoke-static {v1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 253
    .line 254
    .line 255
    const-string v6, "looper"

    .line 256
    .line 257
    invoke-static {v5, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 258
    .line 259
    .line 260
    new-instance v6, Lcom/android/personalcontext/ace/common/result/AceActivityResultReceiver;

    .line 261
    .line 262
    new-instance v7, Landroid/os/Handler;

    .line 263
    .line 264
    invoke-direct {v7, v5}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 265
    .line 266
    .line 267
    invoke-direct {v6, v7, v4}, Lcom/android/personalcontext/ace/common/result/AceActivityResultReceiver;-><init>(Landroid/os/Handler;Lacxs;)V

    .line 268
    .line 269
    .line 270
    const-string v4, "com.android.personalcontext.ace.extra.ACTIVITY_RESULT_RECEIVER"

    .line 271
    .line 272
    invoke-virtual {v1, v4, v6}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Landroid/os/Parcelable;)Landroid/content/Intent;

    .line 273
    .line 274
    .line 275
    move-result-object v1

    .line 276
    invoke-static {v1, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 277
    .line 278
    .line 279
    invoke-virtual {p0, v0, v1}, Limy;->d(Landroid/app/PendingIntent;Landroid/content/Intent;)Z

    .line 280
    .line 281
    .line 282
    move-result p0

    .line 283
    if-nez p0, :cond_8

    .line 284
    .line 285
    invoke-virtual {v2, p1}, Lj$/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 286
    .line 287
    .line 288
    :cond_8
    :goto_0
    return-void
.end method

.method public final c(Ldmg;)V
    .locals 5

    .line 1
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    :goto_0
    iget-object v0, p0, Ldnk;->e:Ladjd;

    .line 5
    .line 6
    invoke-virtual {v0}, Ladjd;->c()Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    move-object v2, v1

    .line 11
    check-cast v2, Ldnl;

    .line 12
    .line 13
    const/4 v3, 0x5

    .line 14
    const/4 v4, 0x0

    .line 15
    invoke-static {v2, v4, p1, v4, v3}, Ldnl;->a(Ldnl;Ldoe;Ldmg;Ljava/util/UUID;I)Ldnl;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    invoke-virtual {v0, v1, v2}, Ladjd;->f(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-eqz v0, :cond_0

    .line 24
    .line 25
    return-void

    .line 26
    :cond_0
    goto :goto_0
.end method

.method public final d(Ldoe;)V
    .locals 5

    .line 1
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    :goto_0
    iget-object v0, p0, Ldnk;->e:Ladjd;

    .line 5
    .line 6
    invoke-virtual {v0}, Ladjd;->c()Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    move-object v2, v1

    .line 11
    check-cast v2, Ldnl;

    .line 12
    .line 13
    const/4 v3, 0x6

    .line 14
    const/4 v4, 0x0

    .line 15
    invoke-static {v2, p1, v4, v4, v3}, Ldnl;->a(Ldnl;Ldoe;Ldmg;Ljava/util/UUID;I)Ldnl;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    invoke-virtual {v0, v1, v2}, Ladjd;->f(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-eqz v0, :cond_0

    .line 24
    .line 25
    return-void

    .line 26
    :cond_0
    goto :goto_0
.end method

.method public final f()V
    .locals 10

    .line 1
    iget-object v0, p0, Ldnk;->e:Ladjd;

    .line 2
    .line 3
    invoke-virtual {v0}, Ladjd;->c()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ldnl;

    .line 8
    .line 9
    iget-object v0, v0, Ldnl;->a:Ldoe;

    .line 10
    .line 11
    if-eqz v0, :cond_5

    .line 12
    .line 13
    instance-of v1, v0, Ldnt;

    .line 14
    .line 15
    if-nez v1, :cond_0

    .line 16
    .line 17
    instance-of v1, v0, Ldnw;

    .line 18
    .line 19
    if-nez v1, :cond_4

    .line 20
    .line 21
    instance-of v1, v0, Ldnp;

    .line 22
    .line 23
    if-nez v1, :cond_0

    .line 24
    .line 25
    instance-of v1, v0, Ldob;

    .line 26
    .line 27
    if-nez v1, :cond_4

    .line 28
    .line 29
    instance-of v1, v0, Ldod;

    .line 30
    .line 31
    if-nez v1, :cond_0

    .line 32
    .line 33
    instance-of v0, v0, Ldnx;

    .line 34
    .line 35
    if-eqz v0, :cond_5

    .line 36
    .line 37
    :cond_0
    iget-object v0, p0, Ldnk;->i:Ladds;

    .line 38
    .line 39
    if-nez v0, :cond_4

    .line 40
    .line 41
    const-string v0, "AceEmbeddedSessionState"

    .line 42
    .line 43
    const-string v1, "Client-sdk running connect() [AceEmbeddedLifecycle]"

    .line 44
    .line 45
    invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 46
    .line 47
    .line 48
    sget-object v0, Ldnv;->a:Ldnv;

    .line 49
    .line 50
    invoke-virtual {p0, v0}, Ldnk;->d(Ldoe;)V

    .line 51
    .line 52
    .line 53
    iget-object v0, p0, Ldnk;->b:Ladil;

    .line 54
    .line 55
    monitor-enter v0

    .line 56
    :try_start_0
    move-object v1, v0

    .line 57
    check-cast v1, Ladir;

    .line 58
    .line 59
    invoke-virtual {v1}, Ladir;->e()I

    .line 60
    .line 61
    .line 62
    move-result v1

    .line 63
    const/4 v2, 0x0

    .line 64
    if-nez v1, :cond_1

    .line 65
    .line 66
    sget-object v1, Lacuo;->a:Lacuo;

    .line 67
    .line 68
    goto :goto_1

    .line 69
    :cond_1
    new-instance v3, Ljava/util/ArrayList;

    .line 70
    .line 71
    invoke-direct {v3, v1}, Ljava/util/ArrayList;-><init>(I)V

    .line 72
    .line 73
    .line 74
    move-object v4, v0

    .line 75
    check-cast v4, Ladir;

    .line 76
    .line 77
    iget-object v4, v4, Ladir;->a:[Ljava/lang/Object;

    .line 78
    .line 79
    invoke-static {v4}, Lacyo;->c(Ljava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    move v5, v2

    .line 83
    :goto_0
    if-ge v5, v1, :cond_2

    .line 84
    .line 85
    move-object v6, v0

    .line 86
    check-cast v6, Ladir;

    .line 87
    .line 88
    iget-wide v6, v6, Ladir;->b:J

    .line 89
    .line 90
    int-to-long v8, v5

    .line 91
    add-long/2addr v6, v8

    .line 92
    invoke-static {v4, v6, v7}, Ladis;->a([Ljava/lang/Object;J)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object v6

    .line 96
    invoke-interface {v3, v6}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 97
    .line 98
    .line 99
    add-int/lit8 v5, v5, 0x1

    .line 100
    .line 101
    goto :goto_0

    .line 102
    :cond_2
    move-object v1, v3

    .line 103
    :goto_1
    monitor-exit v0

    .line 104
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 105
    .line 106
    .line 107
    move-result v0

    .line 108
    if-nez v0, :cond_3

    .line 109
    .line 110
    iget-object v0, p0, Ldnk;->g:Ladci;

    .line 111
    .line 112
    new-instance v1, Ladch;

    .line 113
    .line 114
    const-string v3, "prepareDelegatedUiSession()"

    .line 115
    .line 116
    invoke-direct {v1, v3}, Ladch;-><init>(Ljava/lang/String;)V

    .line 117
    .line 118
    .line 119
    new-instance v3, Loos;

    .line 120
    .line 121
    const/4 v4, 0x0

    .line 122
    const/4 v5, 0x1

    .line 123
    invoke-direct {v3, p0, v4, v5}, Loos;-><init>(Ldnk;Lacvx;I)V

    .line 124
    .line 125
    .line 126
    const/4 v4, 0x2

    .line 127
    invoke-static {v0, v1, v2, v3, v4}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    iput-object v0, p0, Ldnk;->i:Ladds;

    .line 132
    .line 133
    goto :goto_2

    .line 134
    :cond_3
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 135
    .line 136
    const-string v0, "Missing inputs from update(), and you did not provide initialInputs."

    .line 137
    .line 138
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    throw p0

    .line 142
    :catchall_0
    move-exception p0

    .line 143
    monitor-exit v0

    .line 144
    throw p0

    .line 145
    :cond_4
    :goto_2
    return-void

    .line 146
    :cond_5
    new-instance p0, Lacti;

    .line 147
    .line 148
    invoke-direct {p0}, Lacti;-><init>()V

    .line 149
    .line 150
    .line 151
    throw p0
.end method
