.class public final Ljhv;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final g:Lxhg;


# instance fields
.field public final a:Landroid/content/Context;

.field public final b:Lpnq;

.field public final c:Lqhw;

.field public final d:Lnvv;

.field public final e:Lrfe;

.field public f:Lnws;

.field private final h:Lcdh;

.field private final i:Lgto;

.field private final j:Lgtt;

.field private final k:Lwsj;

.field private final l:Lwsj;

.field private final m:Lrfe;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/utils/EmojiKitchenBrowseStickerShareHandler"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljhv;->g:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lcdh;Lgto;Lgtt;Lpnq;Lwsj;Lwsj;Lqhw;Lnvv;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lnvz;->c:Lomh;

    .line 5
    .line 6
    invoke-static {v0}, Lrfe;->a(Lomh;)Lrfe;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iput-object v0, p0, Ljhv;->e:Lrfe;

    .line 11
    .line 12
    sget-object v0, Ljas;->n:Lomh;

    .line 13
    .line 14
    invoke-static {v0}, Lrfe;->a(Lomh;)Lrfe;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    iput-object v0, p0, Ljhv;->m:Lrfe;

    .line 19
    .line 20
    iput-object p1, p0, Ljhv;->a:Landroid/content/Context;

    .line 21
    .line 22
    iput-object p2, p0, Ljhv;->h:Lcdh;

    .line 23
    .line 24
    iput-object p3, p0, Ljhv;->i:Lgto;

    .line 25
    .line 26
    iput-object p4, p0, Ljhv;->j:Lgtt;

    .line 27
    .line 28
    iput-object p5, p0, Ljhv;->b:Lpnq;

    .line 29
    .line 30
    iput-object p6, p0, Ljhv;->k:Lwsj;

    .line 31
    .line 32
    iput-object p7, p0, Ljhv;->l:Lwsj;

    .line 33
    .line 34
    iput-object p8, p0, Ljhv;->c:Lqhw;

    .line 35
    .line 36
    iput-object p9, p0, Ljhv;->d:Lnvv;

    .line 37
    .line 38
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    iget-object v0, p0, Ljhv;->f:Lnws;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lqxi;->l()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Ljhv;->f:Lnws;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final b(Lnst;ILnyp;Ljava/lang/String;Lwrk;Lwyx;)V
    .locals 15

    .line 1
    invoke-static {}, Lpmj;->a()Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    .line 4
    move-result-object v5

    .line 5
    if-eqz v5, :cond_7

    .line 6
    .line 7
    iget-object v0, p0, Ljhv;->f:Lnws;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {v0}, Lqxi;->l()V

    .line 12
    .line 13
    .line 14
    :cond_0
    iget-object v0, p0, Ljhv;->m:Lrfe;

    .line 15
    .line 16
    iget-object v1, v5, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 17
    .line 18
    invoke-virtual {v0, v1}, Lrfh;->k(Ljava/lang/Object;)Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-eqz v0, :cond_6

    .line 23
    .line 24
    iget-object v9, p0, Ljhv;->b:Lpnq;

    .line 25
    .line 26
    invoke-interface {v9}, Lpnq;->k()Landroid/view/View;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    if-nez v0, :cond_1

    .line 31
    .line 32
    const/4 v0, 0x0

    .line 33
    goto :goto_0

    .line 34
    :cond_1
    const v1, 0x7f0b05e0

    .line 35
    .line 36
    .line 37
    invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    :goto_0
    move-object v10, v0

    .line 42
    if-nez v10, :cond_2

    .line 43
    .line 44
    sget-object p0, Ljhv;->g:Lxhg;

    .line 45
    .line 46
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    check-cast p0, Lxhd;

    .line 51
    .line 52
    const/16 v0, 0x8f

    .line 53
    .line 54
    const-string v1, "EmojiKitchenBrowseStickerShareHandler.java"

    .line 55
    .line 56
    const-string v2, "com/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/utils/EmojiKitchenBrowseStickerShareHandler"

    .line 57
    .line 58
    const-string v3, "onEmojiKitchenClicked"

    .line 59
    .line 60
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    check-cast p0, Lxhd;

    .line 65
    .line 66
    const-string v0, "Failed to get keyboard holder as anchor view."

    .line 67
    .line 68
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    return-void

    .line 72
    :cond_2
    new-instance v0, Ljhu;

    .line 73
    .line 74
    move-object v1, p0

    .line 75
    move-object/from16 v2, p1

    .line 76
    .line 77
    move/from16 v3, p2

    .line 78
    .line 79
    move-object/from16 v4, p3

    .line 80
    .line 81
    move-object/from16 v7, p4

    .line 82
    .line 83
    move-object/from16 v8, p6

    .line 84
    .line 85
    move-object v6, v5

    .line 86
    move-object/from16 v5, p5

    .line 87
    .line 88
    invoke-direct/range {v0 .. v8}, Ljhu;-><init>(Ljhv;Lnst;ILnyp;Lwrk;Landroid/view/inputmethod/EditorInfo;Ljava/lang/String;Lwyx;)V

    .line 89
    .line 90
    .line 91
    move-object v1, v2

    .line 92
    iget-object v2, p0, Ljhv;->k:Lwsj;

    .line 93
    .line 94
    invoke-interface {v2}, Lwsj;->get()Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object v2

    .line 98
    check-cast v2, Landroid/view/View;

    .line 99
    .line 100
    const/4 v11, 0x0

    .line 101
    if-nez v2, :cond_3

    .line 102
    .line 103
    move v2, v11

    .line 104
    move v3, v2

    .line 105
    goto :goto_1

    .line 106
    :cond_3
    invoke-virtual {v2}, Landroid/view/View;->getPaddingLeft()I

    .line 107
    .line 108
    .line 109
    move-result v3

    .line 110
    invoke-virtual {v2}, Landroid/view/View;->getPaddingRight()I

    .line 111
    .line 112
    .line 113
    move-result v2

    .line 114
    :goto_1
    iget-object v4, p0, Ljhv;->l:Lwsj;

    .line 115
    .line 116
    invoke-interface {v4}, Lwsj;->get()Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    move-result-object v4

    .line 120
    check-cast v4, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 121
    .line 122
    if-nez v4, :cond_4

    .line 123
    .line 124
    const/high16 v4, 0x3f800000    # 1.0f

    .line 125
    .line 126
    goto :goto_2

    .line 127
    :cond_4
    iget v4, v4, Ltob;->m:F

    .line 128
    .line 129
    :goto_2
    iget-object v5, p0, Ljhv;->a:Landroid/content/Context;

    .line 130
    .line 131
    move-object v6, v5

    .line 132
    move-object v5, v0

    .line 133
    new-instance v0, Lnws;

    .line 134
    .line 135
    invoke-interface {v9}, Lpnq;->E()Lqxf;

    .line 136
    .line 137
    .line 138
    move-result-object v7

    .line 139
    iget-object v12, p0, Ljhv;->d:Lnvv;

    .line 140
    .line 141
    iget-object v13, v1, Lnst;->a:Lozf;

    .line 142
    .line 143
    new-instance v14, Lnwr;

    .line 144
    .line 145
    invoke-interface {v12, v13}, Lnvv;->k(Lozf;)Lorm;

    .line 146
    .line 147
    .line 148
    move-result-object v12

    .line 149
    invoke-static {v12}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 150
    .line 151
    .line 152
    move-result-object v12

    .line 153
    invoke-direct {v14, v3, v2, v4, v12}, Lnwr;-><init>(IIFLwrk;)V

    .line 154
    .line 155
    .line 156
    invoke-interface {v9}, Lpnq;->dB()Lmrd;

    .line 157
    .line 158
    .line 159
    move-result-object v2

    .line 160
    move-object v1, v6

    .line 161
    move-object v6, v2

    .line 162
    move-object v2, v7

    .line 163
    iget-object v7, p0, Ljhv;->h:Lcdh;

    .line 164
    .line 165
    move-object/from16 v4, p1

    .line 166
    .line 167
    move-object v3, v14

    .line 168
    invoke-direct/range {v0 .. v7}, Lnws;-><init>(Landroid/content/Context;Lqxf;Lnwr;Lnst;Ljhu;Lmrd;Lcdh;)V

    .line 169
    .line 170
    .line 171
    move-object v1, v4

    .line 172
    iput-object v0, p0, Ljhv;->f:Lnws;

    .line 173
    .line 174
    invoke-virtual {v0, v10}, Lqxi;->k(Landroid/view/View;)V

    .line 175
    .line 176
    .line 177
    iget-object v0, p0, Ljhv;->f:Lnws;

    .line 178
    .line 179
    invoke-virtual {v0, v10}, Lqxi;->f(Landroid/view/View;)V

    .line 180
    .line 181
    .line 182
    invoke-static {}, Lpmj;->f()Z

    .line 183
    .line 184
    .line 185
    move-result v0

    .line 186
    if-nez v0, :cond_5

    .line 187
    .line 188
    iget-object v0, p0, Ljhv;->j:Lgtt;

    .line 189
    .line 190
    invoke-virtual {v0, v13}, Lgtt;->h(Lozf;)V

    .line 191
    .line 192
    .line 193
    :cond_5
    sget-object v0, Lxqp;->a:Lxqp;

    .line 194
    .line 195
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 196
    .line 197
    .line 198
    move-result-object v0

    .line 199
    invoke-virtual {v0}, Laawz;->O()V

    .line 200
    .line 201
    .line 202
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 203
    .line 204
    check-cast v2, Lxqp;

    .line 205
    .line 206
    const/16 v3, 0x9

    .line 207
    .line 208
    iput v3, v2, Lxqp;->c:I

    .line 209
    .line 210
    iget v3, v2, Lxqp;->b:I

    .line 211
    .line 212
    const/4 v4, 0x1

    .line 213
    or-int/2addr v3, v4

    .line 214
    iput v3, v2, Lxqp;->b:I

    .line 215
    .line 216
    iget-object v1, v1, Lnst;->b:Lnss;

    .line 217
    .line 218
    invoke-static {v1}, Ljhx;->b(Lnss;)Lxqo;

    .line 219
    .line 220
    .line 221
    move-result-object v1

    .line 222
    invoke-virtual {v0}, Laawz;->O()V

    .line 223
    .line 224
    .line 225
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 226
    .line 227
    check-cast v2, Lxqp;

    .line 228
    .line 229
    iget v1, v1, Lxqo;->w:I

    .line 230
    .line 231
    iput v1, v2, Lxqp;->d:I

    .line 232
    .line 233
    iget v1, v2, Lxqp;->b:I

    .line 234
    .line 235
    or-int/lit8 v1, v1, 0x2

    .line 236
    .line 237
    iput v1, v2, Lxqp;->b:I

    .line 238
    .line 239
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 240
    .line 241
    .line 242
    move-result-object v0

    .line 243
    check-cast v0, Lxqp;

    .line 244
    .line 245
    iget-object p0, p0, Ljhv;->c:Lqhw;

    .line 246
    .line 247
    sget-object v1, Lnsl;->f:Lnsl;

    .line 248
    .line 249
    new-array v2, v4, [Ljava/lang/Object;

    .line 250
    .line 251
    aput-object v0, v2, v11

    .line 252
    .line 253
    invoke-interface {p0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 254
    .line 255
    .line 256
    goto :goto_3

    .line 257
    :cond_6
    move-object v0, p0

    .line 258
    move-object/from16 v1, p1

    .line 259
    .line 260
    move/from16 v2, p2

    .line 261
    .line 262
    move-object/from16 v3, p3

    .line 263
    .line 264
    move-object/from16 v6, p4

    .line 265
    .line 266
    move-object/from16 v4, p5

    .line 267
    .line 268
    move-object/from16 v7, p6

    .line 269
    .line 270
    invoke-virtual/range {v0 .. v7}, Ljhv;->c(Lnst;ILnyp;Lwrk;Landroid/view/inputmethod/EditorInfo;Ljava/lang/String;Lwyx;)V

    .line 271
    .line 272
    .line 273
    :cond_7
    :goto_3
    return-void
.end method

.method public final c(Lnst;ILnyp;Lwrk;Landroid/view/inputmethod/EditorInfo;Ljava/lang/String;Lwyx;)V
    .locals 11

    .line 1
    iget-object v0, p1, Lnst;->a:Lozf;

    .line 2
    .line 3
    invoke-virtual {p3, v0}, Lnyp;->d(Lozf;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Lgtk;->a()Lgtj;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-virtual {v1, v0}, Lgtj;->f(Lozf;)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {v1, p2}, Lgtj;->h(I)V

    .line 14
    .line 15
    .line 16
    move-object/from16 v6, p5

    .line 17
    .line 18
    invoke-virtual {v1, v6}, Lgtj;->d(Landroid/view/inputmethod/EditorInfo;)V

    .line 19
    .line 20
    .line 21
    iget-object p2, p0, Ljhv;->j:Lgtt;

    .line 22
    .line 23
    invoke-virtual {v1, p2}, Lgtj;->i(Lgtt;)V

    .line 24
    .line 25
    .line 26
    iget-object p2, p0, Ljhv;->b:Lpnq;

    .line 27
    .line 28
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    new-instance v0, Ljht;

    .line 32
    .line 33
    const/4 v2, 0x0

    .line 34
    invoke-direct {v0, p2, v2}, Ljht;-><init>(Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    iput-object v0, v1, Lgtj;->c:Ljava/util/function/Consumer;

    .line 38
    .line 39
    invoke-virtual {v1}, Lgtj;->a()Lgtk;

    .line 40
    .line 41
    .line 42
    move-result-object p2

    .line 43
    iget-object v0, p0, Ljhv;->i:Lgto;

    .line 44
    .line 45
    invoke-virtual {v0, p2}, Lgto;->a(Lgtk;)Lorm;

    .line 46
    .line 47
    .line 48
    move-result-object p2

    .line 49
    new-instance v0, Lorv;

    .line 50
    .line 51
    invoke-direct {v0}, Lorv;-><init>()V

    .line 52
    .line 53
    .line 54
    new-instance v2, Ljmj;

    .line 55
    .line 56
    const/4 v10, 0x1

    .line 57
    move-object v3, p0

    .line 58
    move-object v5, p1

    .line 59
    move-object v4, p3

    .line 60
    move-object v8, p4

    .line 61
    move-object/from16 v7, p6

    .line 62
    .line 63
    move-object/from16 v9, p7

    .line 64
    .line 65
    invoke-direct/range {v2 .. v10}, Ljmj;-><init>(Ljhv;Lnyp;Lnst;Landroid/view/inputmethod/EditorInfo;Ljava/lang/String;Lwrk;Lwyx;I)V

    .line 66
    .line 67
    .line 68
    invoke-virtual {v0, v2}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 69
    .line 70
    .line 71
    iget-object p0, p0, Ljhv;->h:Lcdh;

    .line 72
    .line 73
    iput-object p0, v0, Lorv;->b:Lcdh;

    .line 74
    .line 75
    sget-object p0, Lnqi;->b:Lnqi;

    .line 76
    .line 77
    iput-object p0, v0, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 78
    .line 79
    invoke-virtual {v0}, Lorv;->a()Lorh;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    invoke-virtual {p2, p0}, Lorm;->E(Lorh;)V

    .line 84
    .line 85
    .line 86
    return-void
.end method
