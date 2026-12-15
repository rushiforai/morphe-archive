.class public final Lrni;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqpl;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;I)V
    .locals 0

    .line 1
    iput p2, p0, Lrni;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lrni;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lrnk;I)V
    .locals 0

    .line 12
    iput p2, p0, Lrni;->$cid:I

    iput-object p1, p0, Lrni;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final synthetic ei(Ljava/lang/Class;)V
    .locals 0

    .line 1
    iget p0, p0, Lrni;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    const/4 p1, 0x1

    .line 6
    if-eq p0, p1, :cond_0

    .line 7
    .line 8
    const-string p0, "RemoteSuperIconRendererModule$listener$1.onClear"

    .line 9
    .line 10
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const-string p0, "PersonalDictionaryWordsFragment$Listener.onClear"

    .line 18
    .line 19
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_1
    const-string p0, "RemoteSuperIconRendererModule$consentToggleListener$1.onClear"

    .line 27
    .line 28
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 32
    .line 33
    .line 34
    :goto_0
    return-void
.end method

.method public final synthetic ej(Lqph;)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const-string v1, "content://"

    .line 4
    .line 5
    iget v2, v0, Lrni;->$cid:I

    .line 6
    .line 7
    const-string v3, "callbackContext"

    .line 8
    .line 9
    const-string v4, "RemoteSuperIconRendererModule.kt"

    .line 10
    .line 11
    const-string v5, "configuration"

    .line 12
    .line 13
    if-eqz v2, :cond_2

    .line 14
    .line 15
    const/4 v6, 0x1

    .line 16
    if-eq v2, v6, :cond_1

    .line 17
    .line 18
    const-string v1, "RemoteSuperIconRendererModule$listener$1.onReceive"

    .line 19
    .line 20
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    :try_start_0
    move-object/from16 v1, p1

    .line 24
    .line 25
    check-cast v1, Lrlz;

    .line 26
    .line 27
    iget-object v9, v1, Lrlz;->a:Lrmg;

    .line 28
    .line 29
    iget v10, v1, Lrlz;->b:I

    .line 30
    .line 31
    iget-object v11, v1, Lrlz;->c:Landroid/content/res/Configuration;

    .line 32
    .line 33
    iget-object v8, v1, Lrlz;->d:Landroid/window/InputTransferToken;

    .line 34
    .line 35
    iget-object v13, v1, Lrlz;->e:Lrmf;

    .line 36
    .line 37
    invoke-static {v11, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    sget-object v1, Lrnk;->a:Lxhg;

    .line 41
    .line 42
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    const-string v2, "render"

    .line 47
    .line 48
    const-string v6, "com/google/android/libraries/inputmethod/supericon/impl/RemoteSuperIconRendererModule$listener$<anonymous>"

    .line 49
    .line 50
    const/16 v7, 0x30

    .line 51
    .line 52
    invoke-interface {v1, v6, v2, v7, v4}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 53
    .line 54
    .line 55
    move-result-object v1

    .line 56
    check-cast v1, Lxhd;

    .line 57
    .line 58
    const-string v2, "RenderRemoteSurfaceViewNotification.Listener#render, renderOptions: %s"

    .line 59
    .line 60
    invoke-interface {v1, v2, v9}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    iget-object v0, v0, Lrni;->a:Ljava/lang/Object;

    .line 64
    .line 65
    move-object v1, v0

    .line 66
    check-cast v1, Lrnk;

    .line 67
    .line 68
    invoke-virtual {v1}, Lrnk;->a()Lrnh;

    .line 69
    .line 70
    .line 71
    move-result-object v7

    .line 72
    if-eqz v7, :cond_0

    .line 73
    .line 74
    check-cast v0, Lrnk;

    .line 75
    .line 76
    iget-object v12, v0, Lrnk;->c:Lacwc;

    .line 77
    .line 78
    invoke-static {v11, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    invoke-static {v12, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    invoke-virtual {v7, v9}, Lrnh;->e(Lrmg;)Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v14

    .line 88
    new-instance v6, Lrnf;

    .line 89
    .line 90
    const/4 v15, 0x0

    .line 91
    const/16 v16, 0x1

    .line 92
    .line 93
    invoke-direct/range {v6 .. v16}, Lrnf;-><init>(Lrnh;Landroid/window/InputTransferToken;Lrmg;ILandroid/content/res/Configuration;Lacwc;Lrmf;Ljava/lang/Object;Lacvx;I)V

    .line 94
    .line 95
    .line 96
    invoke-virtual {v7, v13, v6}, Lrnh;->j(Ljava/lang/Object;Lacxs;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 97
    .line 98
    .line 99
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 100
    .line 101
    .line 102
    return-void

    .line 103
    :catchall_0
    move-exception v0

    .line 104
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 105
    .line 106
    .line 107
    throw v0

    .line 108
    :cond_1
    const-string v2, "PersonalDictionaryWordsFragment$Listener.onReceive"

    .line 109
    .line 110
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 111
    .line 112
    .line 113
    :try_start_1
    move-object/from16 v2, p1

    .line 114
    .line 115
    check-cast v2, Lqun;

    .line 116
    .line 117
    iget-object v0, v0, Lrni;->a:Ljava/lang/Object;

    .line 118
    .line 119
    iget-object v2, v2, Lqun;->a:Ljava/io/File;

    .line 120
    .line 121
    new-instance v3, Landroid/content/Intent;

    .line 122
    .line 123
    const-string v4, "android.intent.action.SEND"

    .line 124
    .line 125
    invoke-direct {v3, v4}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    const-string v4, "android.intent.extra.SUBJECT"

    .line 129
    .line 130
    const-string v5, "PersonalDictionary.zip"

    .line 131
    .line 132
    invoke-virtual {v3, v4, v5}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 133
    .line 134
    .line 135
    const-string v4, "application/zip"

    .line 136
    .line 137
    invoke-virtual {v3, v4}, Landroid/content/Intent;->setType(Ljava/lang/String;)Landroid/content/Intent;

    .line 138
    .line 139
    .line 140
    const-string v4, "android.intent.extra.STREAM"

    .line 141
    .line 142
    move-object v5, v0

    .line 143
    check-cast v5, Lac;

    .line 144
    .line 145
    invoke-virtual {v5}, Lac;->x()Landroid/content/Context;

    .line 146
    .line 147
    .line 148
    move-result-object v5

    .line 149
    invoke-virtual {v5}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 150
    .line 151
    .line 152
    move-result-object v5

    .line 153
    invoke-virtual {v2}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 154
    .line 155
    .line 156
    move-result-object v2

    .line 157
    new-instance v6, Ljava/lang/StringBuilder;

    .line 158
    .line 159
    invoke-direct {v6, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 160
    .line 161
    .line 162
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 163
    .line 164
    .line 165
    const-string v1, ".fileprovider/personal-dictionary/"

    .line 166
    .line 167
    invoke-virtual {v6, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 168
    .line 169
    .line 170
    invoke-virtual {v6, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 171
    .line 172
    .line 173
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 174
    .line 175
    .line 176
    move-result-object v1

    .line 177
    invoke-static {v1}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 178
    .line 179
    .line 180
    move-result-object v1

    .line 181
    invoke-virtual {v3, v4, v1}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Landroid/os/Parcelable;)Landroid/content/Intent;

    .line 182
    .line 183
    .line 184
    const v1, 0x10000001

    .line 185
    .line 186
    .line 187
    invoke-virtual {v3, v1}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 188
    .line 189
    .line 190
    check-cast v0, Lac;

    .line 191
    .line 192
    invoke-virtual {v0, v3}, Lac;->ax(Landroid/content/Intent;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 193
    .line 194
    .line 195
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 196
    .line 197
    .line 198
    goto :goto_0

    .line 199
    :catchall_1
    move-exception v0

    .line 200
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 201
    .line 202
    .line 203
    throw v0

    .line 204
    :cond_2
    const-string v1, "RemoteSuperIconRendererModule$consentToggleListener$1.onReceive"

    .line 205
    .line 206
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 207
    .line 208
    .line 209
    :try_start_2
    move-object/from16 v1, p1

    .line 210
    .line 211
    check-cast v1, Lrly;

    .line 212
    .line 213
    iget-object v8, v1, Lrly;->b:Lrmg;

    .line 214
    .line 215
    iget v9, v1, Lrly;->c:I

    .line 216
    .line 217
    iget-object v10, v1, Lrly;->d:Landroid/content/res/Configuration;

    .line 218
    .line 219
    iget-object v11, v1, Lrly;->a:Landroid/window/InputTransferToken;

    .line 220
    .line 221
    iget-object v13, v1, Lrly;->e:Lrmf;

    .line 222
    .line 223
    invoke-static {v10, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 224
    .line 225
    .line 226
    sget-object v1, Lrnk;->a:Lxhg;

    .line 227
    .line 228
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 229
    .line 230
    .line 231
    move-result-object v1

    .line 232
    const-string v2, "renderConsentToggle"

    .line 233
    .line 234
    const-string v6, "com/google/android/libraries/inputmethod/supericon/impl/RemoteSuperIconRendererModule$consentToggleListener$<anonymous>"

    .line 235
    .line 236
    const/16 v7, 0x49

    .line 237
    .line 238
    invoke-interface {v1, v6, v2, v7, v4}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 239
    .line 240
    .line 241
    move-result-object v1

    .line 242
    check-cast v1, Lxhd;

    .line 243
    .line 244
    const-string v2, "RenderConsentToggleNotification.Listener#renderConsentToggle"

    .line 245
    .line 246
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 247
    .line 248
    .line 249
    iget-object v0, v0, Lrni;->a:Ljava/lang/Object;

    .line 250
    .line 251
    move-object v1, v0

    .line 252
    check-cast v1, Lrnk;

    .line 253
    .line 254
    invoke-virtual {v1}, Lrnk;->a()Lrnh;

    .line 255
    .line 256
    .line 257
    move-result-object v7

    .line 258
    if-eqz v7, :cond_3

    .line 259
    .line 260
    check-cast v0, Lrnk;

    .line 261
    .line 262
    iget-object v12, v0, Lrnk;->c:Lacwc;

    .line 263
    .line 264
    invoke-static {v10, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 265
    .line 266
    .line 267
    invoke-static {v12, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 268
    .line 269
    .line 270
    invoke-virtual {v7, v8}, Lrnh;->e(Lrmg;)Ljava/lang/Object;

    .line 271
    .line 272
    .line 273
    move-result-object v14

    .line 274
    new-instance v6, Lrnf;

    .line 275
    .line 276
    const/4 v15, 0x0

    .line 277
    const/16 v16, 0x0

    .line 278
    .line 279
    invoke-direct/range {v6 .. v16}, Lrnf;-><init>(Lrnh;Lrmg;ILandroid/content/res/Configuration;Landroid/window/InputTransferToken;Lacwc;Lrmf;Ljava/lang/Object;Lacvx;I)V

    .line 280
    .line 281
    .line 282
    invoke-virtual {v7, v13, v6}, Lrnh;->j(Ljava/lang/Object;Lacxs;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 283
    .line 284
    .line 285
    :cond_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 286
    .line 287
    .line 288
    :goto_0
    return-void

    .line 289
    :catchall_2
    move-exception v0

    .line 290
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 291
    .line 292
    .line 293
    throw v0
.end method
