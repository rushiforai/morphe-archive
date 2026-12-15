.class public final Lphg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqpl;


# instance fields
.field final synthetic a:Lrlv;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 10
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>(Lrlv;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lphg;->a:Lrlv;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final c(Landroid/view/inputmethod/InputMethodSubtype;)V
    .locals 12

    .line 1
    sget-object v0, Lrlv;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lxhd;

    .line 8
    .line 9
    const/16 v2, 0xf3

    .line 10
    .line 11
    const-string v3, "com/google/android/libraries/inputmethod/subtypes/SystemSubtypesReportModule$3"

    .line 12
    .line 13
    const-string v4, "onSetCurrentInputMethodSubtype"

    .line 14
    .line 15
    const-string v5, "SystemSubtypesReportModule.java"

    .line 16
    .line 17
    invoke-interface {v1, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lxhd;

    .line 22
    .line 23
    if-nez p1, :cond_0

    .line 24
    .line 25
    const-string v2, "null"

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    invoke-virtual {p1}, Landroid/view/inputmethod/InputMethodSubtype;->overridesImplicitlyEnabledSubtype()Z

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    if-eqz v2, :cond_1

    .line 33
    .line 34
    const-string v2, "implicit"

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_1
    invoke-virtual {p1}, Landroid/view/inputmethod/InputMethodSubtype;->getLocale()Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v2

    .line 41
    :goto_0
    const-string v6, "%s"

    .line 42
    .line 43
    invoke-interface {v1, v6, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    if-eqz p1, :cond_9

    .line 47
    .line 48
    invoke-static {}, Lphn;->a()Lwyx;

    .line 49
    .line 50
    .line 51
    move-result-object v1

    .line 52
    invoke-virtual {p1}, Landroid/view/inputmethod/InputMethodSubtype;->overridesImplicitlyEnabledSubtype()Z

    .line 53
    .line 54
    .line 55
    move-result v2

    .line 56
    if-nez v2, :cond_8

    .line 57
    .line 58
    iget-object v2, p0, Lphg;->a:Lrlv;

    .line 59
    .line 60
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 61
    .line 62
    .line 63
    move-result-wide v6

    .line 64
    :goto_1
    iget-object v8, v2, Lrlv;->f:Ljava/util/ArrayDeque;

    .line 65
    .line 66
    invoke-virtual {v8}, Ljava/util/ArrayDeque;->isEmpty()Z

    .line 67
    .line 68
    .line 69
    move-result v9

    .line 70
    if-nez v9, :cond_3

    .line 71
    .line 72
    invoke-virtual {v8}, Ljava/util/ArrayDeque;->remove()Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object v8

    .line 76
    check-cast v8, Lrlu;

    .line 77
    .line 78
    iget v9, v8, Lrlu;->a:I

    .line 79
    .line 80
    invoke-virtual {p1}, Landroid/view/inputmethod/InputMethodSubtype;->hashCode()I

    .line 81
    .line 82
    .line 83
    move-result v10

    .line 84
    if-ne v9, v10, :cond_2

    .line 85
    .line 86
    iget-wide v8, v8, Lrlu;->b:J

    .line 87
    .line 88
    sub-long v8, v6, v8

    .line 89
    .line 90
    const-wide/16 v10, 0x1f4

    .line 91
    .line 92
    cmp-long v8, v8, v10

    .line 93
    .line 94
    if-gez v8, :cond_2

    .line 95
    .line 96
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    check-cast p0, Lxhd;

    .line 101
    .line 102
    const/16 v0, 0xff

    .line 103
    .line 104
    invoke-interface {p0, v3, v4, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 105
    .line 106
    .line 107
    move-result-object p0

    .line 108
    check-cast p0, Lxhd;

    .line 109
    .line 110
    invoke-virtual {p1}, Landroid/view/inputmethod/InputMethodSubtype;->getLocale()Ljava/lang/String;

    .line 111
    .line 112
    .line 113
    move-result-object p1

    .line 114
    const-string v0, "Subtype %s was caused by entry"

    .line 115
    .line 116
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 117
    .line 118
    .line 119
    return-void

    .line 120
    :cond_2
    goto :goto_1

    .line 121
    :cond_3
    iget-boolean v6, v2, Lrlv;->e:Z

    .line 122
    .line 123
    if-nez v6, :cond_7

    .line 124
    .line 125
    iget-object v6, v2, Lrlv;->c:Lrlr;

    .line 126
    .line 127
    iget-object v7, v6, Lrlr;->f:Ljava/lang/Runnable;

    .line 128
    .line 129
    if-nez v7, :cond_7

    .line 130
    .line 131
    invoke-virtual {p1}, Landroid/view/inputmethod/InputMethodSubtype;->hashCode()I

    .line 132
    .line 133
    .line 134
    move-result v7

    .line 135
    invoke-virtual {v6, v7}, Lrlr;->d(I)Z

    .line 136
    .line 137
    .line 138
    move-result v7

    .line 139
    if-eqz v7, :cond_4

    .line 140
    .line 141
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 142
    .line 143
    .line 144
    move-result-object p0

    .line 145
    check-cast p0, Lxhd;

    .line 146
    .line 147
    const/16 v0, 0x10b

    .line 148
    .line 149
    invoke-interface {p0, v3, v4, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 150
    .line 151
    .line 152
    move-result-object p0

    .line 153
    check-cast p0, Lxhd;

    .line 154
    .line 155
    invoke-virtual {p1}, Landroid/view/inputmethod/InputMethodSubtype;->getLocale()Ljava/lang/String;

    .line 156
    .line 157
    .line 158
    move-result-object v0

    .line 159
    const-string v1, "Ignore subtype %s as it is the last known one"

    .line 160
    .line 161
    invoke-interface {p0, v1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 162
    .line 163
    .line 164
    invoke-virtual {v2, p1}, Lrlv;->e(Landroid/view/inputmethod/InputMethodSubtype;)V

    .line 165
    .line 166
    .line 167
    return-void

    .line 168
    :cond_4
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 169
    .line 170
    .line 171
    move-result v7

    .line 172
    const/4 v8, 0x0

    .line 173
    :goto_2
    if-ge v8, v7, :cond_6

    .line 174
    .line 175
    invoke-interface {v1, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 176
    .line 177
    .line 178
    move-result-object v9

    .line 179
    check-cast v9, Lpho;

    .line 180
    .line 181
    invoke-static {v9}, Lpix;->a(Lpho;)Lpix;

    .line 182
    .line 183
    .line 184
    move-result-object v10

    .line 185
    invoke-virtual {v10}, Ljava/lang/Object;->hashCode()I

    .line 186
    .line 187
    .line 188
    move-result v10

    .line 189
    invoke-virtual {p1}, Landroid/view/inputmethod/InputMethodSubtype;->hashCode()I

    .line 190
    .line 191
    .line 192
    move-result v11

    .line 193
    add-int/lit8 v8, v8, 0x1

    .line 194
    .line 195
    if-ne v10, v11, :cond_5

    .line 196
    .line 197
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    check-cast p0, Lxhd;

    .line 202
    .line 203
    const/16 v0, 0x116

    .line 204
    .line 205
    invoke-interface {p0, v3, v4, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 206
    .line 207
    .line 208
    move-result-object p0

    .line 209
    check-cast p0, Lxhd;

    .line 210
    .line 211
    invoke-interface {v9}, Lpho;->i()Lskw;

    .line 212
    .line 213
    .line 214
    move-result-object v0

    .line 215
    const-string v1, "switchEntry(%s)"

    .line 216
    .line 217
    invoke-interface {p0, v1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 218
    .line 219
    .line 220
    invoke-virtual {v6, p1}, Lrlr;->b(Landroid/view/inputmethod/InputMethodSubtype;)V

    .line 221
    .line 222
    .line 223
    iget-object p0, v2, Lrlv;->d:Ljava/util/function/Supplier;

    .line 224
    .line 225
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 226
    .line 227
    .line 228
    move-result-object p0

    .line 229
    check-cast p0, Lphq;

    .line 230
    .line 231
    sget-object p1, Lpib;->b:Lpib;

    .line 232
    .line 233
    invoke-interface {p0, v9, p1}, Lphq;->l(Lpho;Lpib;)V

    .line 234
    .line 235
    .line 236
    goto :goto_4

    .line 237
    :cond_5
    goto :goto_2

    .line 238
    :cond_6
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 239
    .line 240
    .line 241
    move-result-object v0

    .line 242
    check-cast v0, Lxhd;

    .line 243
    .line 244
    const/16 v2, 0x11e

    .line 245
    .line 246
    invoke-interface {v0, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 247
    .line 248
    .line 249
    move-result-object v0

    .line 250
    check-cast v0, Lxhd;

    .line 251
    .line 252
    invoke-virtual {p1}, Landroid/view/inputmethod/InputMethodSubtype;->hashCode()I

    .line 253
    .line 254
    .line 255
    move-result v2

    .line 256
    const-string v3, "Failed to find an input method entry for the subtype with id: %d"

    .line 257
    .line 258
    invoke-interface {v0, v3, v2}, Lxhd;->u(Ljava/lang/String;I)V

    .line 259
    .line 260
    .line 261
    goto :goto_3

    .line 262
    :cond_7
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 263
    .line 264
    .line 265
    move-result-object p0

    .line 266
    check-cast p0, Lxhd;

    .line 267
    .line 268
    const/16 v0, 0x103

    .line 269
    .line 270
    invoke-interface {p0, v3, v4, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 271
    .line 272
    .line 273
    move-result-object p0

    .line 274
    check-cast p0, Lxhd;

    .line 275
    .line 276
    invoke-virtual {p1}, Landroid/view/inputmethod/InputMethodSubtype;->getLocale()Ljava/lang/String;

    .line 277
    .line 278
    .line 279
    move-result-object p1

    .line 280
    const-string v0, "Ignore subtype %s as there is a pending switch by entry"

    .line 281
    .line 282
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 283
    .line 284
    .line 285
    goto :goto_4

    .line 286
    :cond_8
    :goto_3
    iget-object p0, p0, Lphg;->a:Lrlv;

    .line 287
    .line 288
    invoke-static {v1}, Lrlv;->a(Ljava/util/List;)Lwyx;

    .line 289
    .line 290
    .line 291
    move-result-object v0

    .line 292
    invoke-virtual {p0, v0}, Lrlv;->b(Lwyx;)V

    .line 293
    .line 294
    .line 295
    invoke-virtual {p0, p1}, Lrlv;->e(Landroid/view/inputmethod/InputMethodSubtype;)V

    .line 296
    .line 297
    .line 298
    :cond_9
    :goto_4
    return-void
.end method

.method public final ei(Ljava/lang/Class;)V
    .locals 0

    .line 1
    const-string p1, "CurrentInputMethodSubtypeNotification$Listener.onClear"

    .line 2
    .line 3
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 p1, 0x0

    .line 7
    :try_start_0
    invoke-virtual {p0, p1}, Lphg;->c(Landroid/view/inputmethod/InputMethodSubtype;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 8
    .line 9
    .line 10
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 11
    .line 12
    .line 13
    return-void

    .line 14
    :catchall_0
    move-exception p0

    .line 15
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 16
    .line 17
    .line 18
    throw p0
.end method

.method public final bridge synthetic ej(Lqph;)V
    .locals 1

    .line 1
    const-string v0, "CurrentInputMethodSubtypeNotification$Listener.onReceive"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    check-cast p1, Lphh;

    .line 7
    .line 8
    iget-object p1, p1, Lphh;->a:Landroid/view/inputmethod/InputMethodSubtype;

    .line 9
    .line 10
    invoke-virtual {p0, p1}, Lphg;->c(Landroid/view/inputmethod/InputMethodSubtype;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    .line 12
    .line 13
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 14
    .line 15
    .line 16
    return-void

    .line 17
    :catchall_0
    move-exception p0

    .line 18
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 19
    .line 20
    .line 21
    throw p0
.end method
