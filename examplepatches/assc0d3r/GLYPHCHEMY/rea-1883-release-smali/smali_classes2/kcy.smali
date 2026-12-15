.class public final Lkcy;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lkct;

.field public c:Lkbl;

.field private d:Lkcw;

.field private e:Lkcv;

.field private f:Lkcx;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertQueryHandler"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkcy;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lkct;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkcy;->b:Lkct;

    .line 5
    .line 6
    return-void
.end method

.method public static a()I
    .locals 1

    .line 1
    sget-object v0, Lkbm;->d:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Long;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Long;->intValue()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    return v0
.end method

.method public static c(Landroid/view/ViewGroup;Z)Lkcf;
    .locals 10

    .line 1
    new-instance v0, Lkcf;

    .line 2
    .line 3
    new-instance v1, Lkbi;

    .line 4
    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    const p1, 0x7f140695

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v3

    .line 18
    new-instance v8, Lfep;

    .line 19
    .line 20
    const/16 p0, 0x12

    .line 21
    .line 22
    invoke-direct {v8, p0}, Lfep;-><init>(I)V

    .line 23
    .line 24
    .line 25
    new-instance v2, Lkde;

    .line 26
    .line 27
    const/4 v7, 0x0

    .line 28
    const/4 v9, 0x0

    .line 29
    const/4 v4, 0x0

    .line 30
    const/4 v5, 0x0

    .line 31
    const v6, 0x7f080413

    .line 32
    .line 33
    .line 34
    invoke-direct/range {v2 .. v9}, Lkde;-><init>(Ljava/lang/CharSequence;Ljava/lang/String;Landroid/net/Uri;ILjava/lang/CharSequence;Landroid/view/View$OnClickListener;Ljava/util/function/Function;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    const p1, 0x7f140693

    .line 43
    .line 44
    .line 45
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    new-instance v2, Lkdd;

    .line 50
    .line 51
    const/4 p1, 0x0

    .line 52
    invoke-direct {v2, p0, p1}, Lkdd;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    :goto_0
    const-string p0, "placeholder"

    .line 56
    .line 57
    invoke-direct {v1, v2, p0}, Lkbi;-><init>(Lkbk;Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    const/4 p1, 0x0

    .line 61
    const/4 v2, 0x1

    .line 62
    invoke-direct {v0, v1, p1, v2, p0}, Lkcf;-><init>(Lkbi;IILjava/lang/String;)V

    .line 63
    .line 64
    .line 65
    return-object v0
.end method

.method private final g()V
    .locals 4

    .line 1
    iget-object v0, p0, Lkcy;->d:Lkcw;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    if-eqz v0, :cond_1

    .line 7
    .line 8
    iput-boolean v3, v0, Lkcw;->f:Z

    .line 9
    .line 10
    iget-object v0, v0, Lkcw;->d:Ljava/util/concurrent/ScheduledFuture;

    .line 11
    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    invoke-interface {v0, v1}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 15
    .line 16
    .line 17
    :cond_0
    iput-object v2, p0, Lkcy;->d:Lkcw;

    .line 18
    .line 19
    :cond_1
    iget-object v0, p0, Lkcy;->e:Lkcv;

    .line 20
    .line 21
    if-eqz v0, :cond_3

    .line 22
    .line 23
    iput-boolean v3, v0, Lkcv;->g:Z

    .line 24
    .line 25
    iget-object v0, v0, Lkcv;->e:Ljava/util/concurrent/ScheduledFuture;

    .line 26
    .line 27
    if-eqz v0, :cond_2

    .line 28
    .line 29
    invoke-interface {v0, v1}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 30
    .line 31
    .line 32
    :cond_2
    iput-object v2, p0, Lkcy;->e:Lkcv;

    .line 33
    .line 34
    :cond_3
    iget-object v0, p0, Lkcy;->f:Lkcx;

    .line 35
    .line 36
    if-eqz v0, :cond_5

    .line 37
    .line 38
    iput-boolean v3, v0, Lkcx;->h:Z

    .line 39
    .line 40
    iget-object v0, v0, Lkcx;->f:Ljava/util/concurrent/ScheduledFuture;

    .line 41
    .line 42
    if-eqz v0, :cond_4

    .line 43
    .line 44
    invoke-interface {v0, v1}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 45
    .line 46
    .line 47
    :cond_4
    iput-object v2, p0, Lkcy;->f:Lkcx;

    .line 48
    .line 49
    :cond_5
    return-void
.end method


# virtual methods
.method public final b(Lkbl;Landroid/view/ViewGroup;)Lkcf;
    .locals 7

    .line 1
    invoke-virtual {p2}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    invoke-interface {p1, p2}, Lkbl;->d(Landroid/content/Context;)Lkbh;

    .line 6
    .line 7
    .line 8
    move-result-object p2

    .line 9
    iget-object v0, p2, Lkbh;->c:Ljava/lang/String;

    .line 10
    .line 11
    new-instance v2, Lkbi;

    .line 12
    .line 13
    new-instance v1, Ljxq;

    .line 14
    .line 15
    const/4 v3, 0x4

    .line 16
    invoke-direct {v1, p0, p1, v3}, Ljxq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 17
    .line 18
    .line 19
    new-instance p0, Lkdf;

    .line 20
    .line 21
    const/4 p1, 0x1

    .line 22
    invoke-direct {p0, v0, p1, v1}, Lkdf;-><init>(Ljava/lang/String;ZLandroid/view/View$OnClickListener;)V

    .line 23
    .line 24
    .line 25
    iget-object v5, p2, Lkbh;->b:Ljava/lang/String;

    .line 26
    .line 27
    invoke-direct {v2, p0, v5}, Lkbi;-><init>(Lkbk;Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    new-instance v1, Lkcf;

    .line 31
    .line 32
    new-instance v6, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 33
    .line 34
    const/4 p0, 0x0

    .line 35
    invoke-direct {v6, p0}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 36
    .line 37
    .line 38
    const/4 v3, 0x0

    .line 39
    const/4 v4, 0x0

    .line 40
    invoke-direct/range {v1 .. v6}, Lkcf;-><init>(Lkbi;IILjava/lang/String;Ljava/util/concurrent/atomic/AtomicBoolean;)V

    .line 41
    .line 42
    .line 43
    return-object v1
.end method

.method public final d(Ljava/lang/String;)V
    .locals 13

    .line 1
    if-eqz p1, :cond_4

    .line 2
    .line 3
    invoke-direct {p0}, Lkcy;->g()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lkcy;->b:Lkct;

    .line 7
    .line 8
    invoke-interface {v0}, Lkct;->J()Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboard;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboard;->k()Landroid/support/v7/widget/RecyclerView;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    if-eqz v0, :cond_4

    .line 17
    .line 18
    iget-object v1, p0, Lkcy;->c:Lkbl;

    .line 19
    .line 20
    const/16 v2, 0x10

    .line 21
    .line 22
    const-class v3, Ljava/lang/Throwable;

    .line 23
    .line 24
    if-eqz v1, :cond_0

    .line 25
    .line 26
    new-instance v1, Lkcx;

    .line 27
    .line 28
    invoke-direct {v1, p0, v0, p1}, Lkcx;-><init>(Lkcy;Landroid/view/ViewGroup;Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    iput-object v1, p0, Lkcy;->f:Lkcx;

    .line 32
    .line 33
    iget-object p0, v1, Lkcx;->d:Ljava/util/Set;

    .line 34
    .line 35
    iget-object p1, v1, Lkcx;->c:Lkbl;

    .line 36
    .line 37
    invoke-interface {p0, p1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 38
    .line 39
    .line 40
    iget-object p0, v1, Lkcx;->b:Ljava/lang/String;

    .line 41
    .line 42
    invoke-static {p0}, Lkbj;->a(Ljava/lang/String;)Lkbj;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    iget-object v0, v1, Lkcx;->i:Lkcy;

    .line 47
    .line 48
    iget-object v0, v0, Lkcy;->b:Lkct;

    .line 49
    .line 50
    invoke-interface {v0, p1}, Lkct;->H(Lkbl;)Lkbf;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    iget-object v4, v1, Lkcx;->a:Landroid/view/ViewGroup;

    .line 55
    .line 56
    const/4 v5, 0x1

    .line 57
    invoke-interface {p1, p0, v0, v4, v5}, Lkbl;->g(Lkbj;Lkbf;Landroid/view/ViewGroup;Z)Lycb;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    invoke-static {p0}, Lorm;->i(Lycb;)Lorm;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    new-instance p1, Ljzj;

    .line 66
    .line 67
    const/4 v0, 0x4

    .line 68
    invoke-direct {p1, v1, v0}, Ljzj;-><init>(Ljava/lang/Object;I)V

    .line 69
    .line 70
    .line 71
    sget-object v0, Lyav;->a:Lyav;

    .line 72
    .line 73
    invoke-virtual {p0, v3, p1, v0}, Lorm;->c(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    new-instance p1, Lorv;

    .line 78
    .line 79
    invoke-direct {p1}, Lorv;-><init>()V

    .line 80
    .line 81
    .line 82
    new-instance v0, Lkak;

    .line 83
    .line 84
    const/4 v3, 0x6

    .line 85
    invoke-direct {v0, v1, v3}, Lkak;-><init>(Ljava/lang/Object;I)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {p1, v0}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 89
    .line 90
    .line 91
    new-instance v0, Lkak;

    .line 92
    .line 93
    const/4 v3, 0x7

    .line 94
    invoke-direct {v0, v1, v3}, Lkak;-><init>(Ljava/lang/Object;I)V

    .line 95
    .line 96
    .line 97
    invoke-virtual {p1, v0}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 98
    .line 99
    .line 100
    sget-object v0, Lnqi;->a:Lnqi;

    .line 101
    .line 102
    iput-object v0, p1, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 103
    .line 104
    invoke-virtual {p1}, Lorv;->a()Lorh;

    .line 105
    .line 106
    .line 107
    move-result-object p1

    .line 108
    invoke-virtual {p0, p1}, Lorm;->E(Lorh;)V

    .line 109
    .line 110
    .line 111
    new-instance p0, Lkai;

    .line 112
    .line 113
    invoke-direct {p0, v1, v2}, Lkai;-><init>(Ljava/lang/Object;I)V

    .line 114
    .line 115
    .line 116
    iget-wide v2, v1, Lkcx;->e:J

    .line 117
    .line 118
    sget-object p1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 119
    .line 120
    invoke-interface {v0, p0, v2, v3, p1}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    iput-object p0, v1, Lkcx;->f:Ljava/util/concurrent/ScheduledFuture;

    .line 125
    .line 126
    return-void

    .line 127
    :cond_0
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 128
    .line 129
    .line 130
    move-result v1

    .line 131
    const/16 v4, 0xd

    .line 132
    .line 133
    const/16 v5, 0xf

    .line 134
    .line 135
    const/4 v6, 0x0

    .line 136
    const/4 v7, 0x0

    .line 137
    if-eqz v1, :cond_2

    .line 138
    .line 139
    invoke-direct {p0}, Lkcy;->g()V

    .line 140
    .line 141
    .line 142
    new-instance p1, Lkcw;

    .line 143
    .line 144
    invoke-direct {p1, p0, v0}, Lkcw;-><init>(Lkcy;Landroid/view/ViewGroup;)V

    .line 145
    .line 146
    .line 147
    iput-object p1, p0, Lkcy;->d:Lkcw;

    .line 148
    .line 149
    iget-object p0, p1, Lkcw;->g:Lkcy;

    .line 150
    .line 151
    iget-object p0, p0, Lkcy;->b:Lkct;

    .line 152
    .line 153
    invoke-interface {p0}, Lkct;->ag()Lwyx;

    .line 154
    .line 155
    .line 156
    move-result-object v0

    .line 157
    iget-object v1, p1, Lkcw;->b:Ljava/util/Set;

    .line 158
    .line 159
    invoke-interface {v1, v0}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 160
    .line 161
    .line 162
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 163
    .line 164
    .line 165
    move-result v1

    .line 166
    :goto_0
    if-ge v6, v1, :cond_1

    .line 167
    .line 168
    invoke-interface {v0, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    move-result-object v8

    .line 172
    check-cast v8, Lkbl;

    .line 173
    .line 174
    const-string v9, ""

    .line 175
    .line 176
    invoke-static {v9}, Lkbj;->a(Ljava/lang/String;)Lkbj;

    .line 177
    .line 178
    .line 179
    move-result-object v9

    .line 180
    invoke-interface {p0, v8}, Lkct;->H(Lkbl;)Lkbf;

    .line 181
    .line 182
    .line 183
    move-result-object v10

    .line 184
    iget-object v11, p1, Lkcw;->a:Landroid/view/ViewGroup;

    .line 185
    .line 186
    invoke-interface {v8, v9, v10, v11}, Lkbl;->h(Lkbj;Lkbf;Landroid/view/ViewParent;)Lycb;

    .line 187
    .line 188
    .line 189
    move-result-object v9

    .line 190
    invoke-static {v9}, Lorm;->i(Lycb;)Lorm;

    .line 191
    .line 192
    .line 193
    move-result-object v9

    .line 194
    new-instance v10, Lizo;

    .line 195
    .line 196
    invoke-direct {v10, p1, v8, v2, v7}, Lizo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 197
    .line 198
    .line 199
    sget-object v11, Lyav;->a:Lyav;

    .line 200
    .line 201
    invoke-virtual {v9, v3, v10, v11}, Lorm;->c(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 202
    .line 203
    .line 204
    move-result-object v9

    .line 205
    new-instance v10, Lorv;

    .line 206
    .line 207
    invoke-direct {v10}, Lorv;-><init>()V

    .line 208
    .line 209
    .line 210
    new-instance v11, Ljle;

    .line 211
    .line 212
    invoke-direct {v11, p1, v8, v5, v7}, Ljle;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 213
    .line 214
    .line 215
    invoke-virtual {v10, v11}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 216
    .line 217
    .line 218
    new-instance v11, Ljle;

    .line 219
    .line 220
    invoke-direct {v11, p1, v8, v2, v7}, Ljle;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 221
    .line 222
    .line 223
    invoke-virtual {v10, v11}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 224
    .line 225
    .line 226
    sget-object v8, Lnqi;->a:Lnqi;

    .line 227
    .line 228
    iput-object v8, v10, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 229
    .line 230
    invoke-virtual {v10}, Lorv;->a()Lorh;

    .line 231
    .line 232
    .line 233
    move-result-object v8

    .line 234
    invoke-virtual {v9, v8}, Lorm;->E(Lorh;)V

    .line 235
    .line 236
    .line 237
    add-int/lit8 v6, v6, 0x1

    .line 238
    .line 239
    goto :goto_0

    .line 240
    :cond_1
    sget-object p0, Lnqi;->a:Lnqi;

    .line 241
    .line 242
    new-instance v0, Lkai;

    .line 243
    .line 244
    invoke-direct {v0, p1, v4}, Lkai;-><init>(Ljava/lang/Object;I)V

    .line 245
    .line 246
    .line 247
    iget-wide v1, p1, Lkcw;->c:J

    .line 248
    .line 249
    sget-object v3, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 250
    .line 251
    invoke-interface {p0, v0, v1, v2, v3}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 252
    .line 253
    .line 254
    move-result-object p0

    .line 255
    iput-object p0, p1, Lkcw;->d:Ljava/util/concurrent/ScheduledFuture;

    .line 256
    .line 257
    goto :goto_2

    .line 258
    :cond_2
    new-instance v1, Lkcv;

    .line 259
    .line 260
    invoke-direct {v1, p0, v0, p1}, Lkcv;-><init>(Lkcy;Landroid/view/ViewGroup;Ljava/lang/String;)V

    .line 261
    .line 262
    .line 263
    iput-object v1, p0, Lkcy;->e:Lkcv;

    .line 264
    .line 265
    iget-object p0, v1, Lkcv;->h:Lkcy;

    .line 266
    .line 267
    iget-object p0, p0, Lkcy;->b:Lkct;

    .line 268
    .line 269
    invoke-interface {p0}, Lkct;->ag()Lwyx;

    .line 270
    .line 271
    .line 272
    move-result-object p1

    .line 273
    iget-object v0, v1, Lkcv;->c:Ljava/util/Set;

    .line 274
    .line 275
    invoke-interface {v0, p1}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 276
    .line 277
    .line 278
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 279
    .line 280
    .line 281
    move-result v0

    .line 282
    move v2, v6

    .line 283
    :goto_1
    if-ge v2, v0, :cond_3

    .line 284
    .line 285
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 286
    .line 287
    .line 288
    move-result-object v8

    .line 289
    check-cast v8, Lkbl;

    .line 290
    .line 291
    iget-object v9, v1, Lkcv;->b:Ljava/lang/String;

    .line 292
    .line 293
    invoke-static {v9}, Lkbj;->a(Ljava/lang/String;)Lkbj;

    .line 294
    .line 295
    .line 296
    move-result-object v9

    .line 297
    invoke-interface {p0, v8}, Lkct;->H(Lkbl;)Lkbf;

    .line 298
    .line 299
    .line 300
    move-result-object v10

    .line 301
    iget-object v11, v1, Lkcv;->a:Landroid/view/ViewGroup;

    .line 302
    .line 303
    invoke-interface {v8, v9, v10, v11, v6}, Lkbl;->g(Lkbj;Lkbf;Landroid/view/ViewGroup;Z)Lycb;

    .line 304
    .line 305
    .line 306
    move-result-object v9

    .line 307
    invoke-static {v9}, Lorm;->i(Lycb;)Lorm;

    .line 308
    .line 309
    .line 310
    move-result-object v9

    .line 311
    new-instance v10, Lizo;

    .line 312
    .line 313
    invoke-direct {v10, v1, v8, v5, v7}, Lizo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 314
    .line 315
    .line 316
    sget-object v11, Lyav;->a:Lyav;

    .line 317
    .line 318
    invoke-virtual {v9, v3, v10, v11}, Lorm;->c(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 319
    .line 320
    .line 321
    move-result-object v9

    .line 322
    new-instance v10, Lorv;

    .line 323
    .line 324
    invoke-direct {v10}, Lorv;-><init>()V

    .line 325
    .line 326
    .line 327
    new-instance v11, Ljle;

    .line 328
    .line 329
    invoke-direct {v11, v1, v8, v4, v7}, Ljle;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 330
    .line 331
    .line 332
    invoke-virtual {v10, v11}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 333
    .line 334
    .line 335
    new-instance v11, Ljle;

    .line 336
    .line 337
    const/16 v12, 0xe

    .line 338
    .line 339
    invoke-direct {v11, v1, v8, v12, v7}, Ljle;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 340
    .line 341
    .line 342
    invoke-virtual {v10, v11}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 343
    .line 344
    .line 345
    sget-object v8, Lnqi;->a:Lnqi;

    .line 346
    .line 347
    iput-object v8, v10, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 348
    .line 349
    invoke-virtual {v10}, Lorv;->a()Lorh;

    .line 350
    .line 351
    .line 352
    move-result-object v8

    .line 353
    invoke-virtual {v9, v8}, Lorm;->E(Lorh;)V

    .line 354
    .line 355
    .line 356
    add-int/lit8 v2, v2, 0x1

    .line 357
    .line 358
    goto :goto_1

    .line 359
    :cond_3
    sget-object p0, Lnqi;->a:Lnqi;

    .line 360
    .line 361
    new-instance p1, Lkai;

    .line 362
    .line 363
    const/16 v0, 0xc

    .line 364
    .line 365
    invoke-direct {p1, v1, v0}, Lkai;-><init>(Ljava/lang/Object;I)V

    .line 366
    .line 367
    .line 368
    iget-wide v2, v1, Lkcv;->d:J

    .line 369
    .line 370
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 371
    .line 372
    invoke-interface {p0, p1, v2, v3, v0}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 373
    .line 374
    .line 375
    move-result-object p0

    .line 376
    iput-object p0, v1, Lkcv;->e:Ljava/util/concurrent/ScheduledFuture;

    .line 377
    .line 378
    :cond_4
    :goto_2
    return-void
.end method

.method public final e()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lkcy;->c:Lkbl;

    .line 3
    .line 4
    invoke-direct {p0}, Lkcy;->g()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final f(Lkbl;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lkcy;->b:Lkct;

    .line 2
    .line 3
    invoke-interface {v0}, Lkct;->J()Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboard;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    if-nez p1, :cond_0

    .line 8
    .line 9
    iget-object p1, p0, Lkcy;->c:Lkbl;

    .line 10
    .line 11
    if-eqz p1, :cond_1

    .line 12
    .line 13
    const/4 p1, 0x0

    .line 14
    iput-object p1, p0, Lkcy;->c:Lkbl;

    .line 15
    .line 16
    invoke-interface {v0}, Lkct;->J()Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboard;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    invoke-virtual {p1}, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboard;->l()Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    invoke-virtual {p0, p1}, Lkcy;->d(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboard;->l()Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    iput-object p1, p0, Lkcy;->c:Lkbl;

    .line 33
    .line 34
    invoke-virtual {p0, v0}, Lkcy;->d(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    :cond_1
    :goto_0
    return-void
.end method
