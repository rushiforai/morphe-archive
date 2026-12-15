.class public final Ljlh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lgzv;
.implements Ljla;
.implements Ljks;


# static fields
.field public static final a:Lxhg;

.field private static final n:Lj$/time/Duration;

.field private static final o:Lxaf;


# instance fields
.field private final A:Ljz;

.field public final b:Lpnq;

.field public final c:Landroid/support/v7/widget/LinearLayoutManager;

.field public final d:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

.field public final e:Lqzm;

.field public final f:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final g:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public h:Z

.field public i:Ljlb;

.field public j:Ljava/lang/Runnable;

.field public k:Lwyx;

.field public l:I

.field public m:Ljkt;

.field private final p:Landroid/content/Context;

.field private final q:Lgzw;

.field private final r:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

.field private final s:Lqhw;

.field private final t:Ljko;

.field private final u:Landroid/view/View$OnClickListener;

.field private v:Lorm;

.field private w:Lqib;

.field private final x:Lqzl;

.field private y:Ljava/util/function/Supplier;

.field private final z:Loki;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/fastaccessbar/FastAccessKeyboardPeer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljlh;->a:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0x1f4

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Ljlh;->n:Lj$/time/Duration;

    .line 16
    .line 17
    const-string v0, "ko"

    .line 18
    .line 19
    const-string v1, "th"

    .line 20
    .line 21
    const-string v2, "zh"

    .line 22
    .line 23
    const-string v3, "ja"

    .line 24
    .line 25
    invoke-static {v2, v3, v0, v1}, Lxaf;->s(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    sput-object v0, Ljlh;->o:Lxaf;

    .line 30
    .line 31
    return-void
.end method

.method public constructor <init>(Lpnq;Lgzw;Lgxq;Loki;Landroid/content/Context;Lqzm;Lqhw;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 5
    .line 6
    const/4 v1, 0x1

    .line 7
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Ljlh;->f:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 11
    .line 12
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 13
    .line 14
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Ljlh;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 18
    .line 19
    new-instance v0, Ljlf;

    .line 20
    .line 21
    invoke-direct {v0, p0}, Ljlf;-><init>(Ljlh;)V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Ljlh;->A:Ljz;

    .line 25
    .line 26
    new-instance v0, Lokr;

    .line 27
    .line 28
    new-instance v1, Liuj;

    .line 29
    .line 30
    const/16 v2, 0xd

    .line 31
    .line 32
    invoke-direct {v1, p0, v2}, Liuj;-><init>(Ljava/lang/Object;I)V

    .line 33
    .line 34
    .line 35
    const/4 v2, 0x2

    .line 36
    invoke-direct {v0, v1, v2}, Lokr;-><init>(Ljava/lang/Object;I)V

    .line 37
    .line 38
    .line 39
    iput-object v0, p0, Ljlh;->u:Landroid/view/View$OnClickListener;

    .line 40
    .line 41
    sget-object v0, Lxed;->a:Lwyx;

    .line 42
    .line 43
    iput-object v0, p0, Ljlh;->k:Lwyx;

    .line 44
    .line 45
    invoke-virtual {p3}, Lgxq;->r()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 46
    .line 47
    .line 48
    move-result-object p3

    .line 49
    iput-object p3, p0, Ljlh;->r:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 50
    .line 51
    iput-object p5, p0, Ljlh;->p:Landroid/content/Context;

    .line 52
    .line 53
    iput-object p6, p0, Ljlh;->e:Lqzm;

    .line 54
    .line 55
    iput-object p1, p0, Ljlh;->b:Lpnq;

    .line 56
    .line 57
    iput-object p7, p0, Ljlh;->s:Lqhw;

    .line 58
    .line 59
    iput-object p2, p0, Ljlh;->q:Lgzw;

    .line 60
    .line 61
    iput-object p4, p0, Ljlh;->z:Loki;

    .line 62
    .line 63
    new-instance p2, Ljko;

    .line 64
    .line 65
    invoke-interface {p1}, Lpnq;->D()Lqhw;

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    invoke-direct {p2, p5, p1}, Ljko;-><init>(Landroid/content/Context;Lqhw;)V

    .line 70
    .line 71
    .line 72
    iput-object p2, p0, Ljlh;->t:Ljko;

    .line 73
    .line 74
    invoke-virtual {p0}, Ljlh;->p()V

    .line 75
    .line 76
    .line 77
    new-instance p1, Lfio;

    .line 78
    .line 79
    const/16 p2, 0x11

    .line 80
    .line 81
    invoke-direct {p1, p0, p2}, Lfio;-><init>(Ljava/lang/Object;I)V

    .line 82
    .line 83
    .line 84
    iput-object p1, p0, Ljlh;->x:Lqzl;

    .line 85
    .line 86
    const p2, 0x7f1409d2

    .line 87
    .line 88
    .line 89
    filled-new-array {p2}, [I

    .line 90
    .line 91
    .line 92
    move-result-object p2

    .line 93
    invoke-virtual {p6, p1, p2}, Lqzm;->ab(Lqzl;[I)V

    .line 94
    .line 95
    .line 96
    const p1, 0x7f0b030f

    .line 97
    .line 98
    .line 99
    invoke-static {p3, p1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 100
    .line 101
    .line 102
    move-result-object p1

    .line 103
    check-cast p1, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 104
    .line 105
    iput-object p1, p0, Ljlh;->d:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 106
    .line 107
    new-instance p2, Ljlg;

    .line 108
    .line 109
    invoke-direct {p2, p0}, Ljlg;-><init>(Ljlh;)V

    .line 110
    .line 111
    .line 112
    iput-object p2, p0, Ljlh;->c:Landroid/support/v7/widget/LinearLayoutManager;

    .line 113
    .line 114
    invoke-virtual {p1, p2}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 115
    .line 116
    .line 117
    invoke-virtual {p1}, Landroid/support/v7/widget/RecyclerView;->ii()I

    .line 118
    .line 119
    .line 120
    move-result p2

    .line 121
    if-nez p2, :cond_0

    .line 122
    .line 123
    new-instance p2, Ljli;

    .line 124
    .line 125
    invoke-direct {p2}, Ljli;-><init>()V

    .line 126
    .line 127
    .line 128
    invoke-virtual {p1, p2}, Landroid/support/v7/widget/RecyclerView;->aG(Ljz;)V

    .line 129
    .line 130
    .line 131
    new-instance p2, Lfbq;

    .line 132
    .line 133
    const/16 p3, 0xe

    .line 134
    .line 135
    invoke-direct {p2, p0, p3}, Lfbq;-><init>(Ljava/lang/Object;I)V

    .line 136
    .line 137
    .line 138
    invoke-virtual {p1, p2}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 139
    .line 140
    .line 141
    :cond_0
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/View;IZ)V
    .locals 8

    .line 1
    check-cast p1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 2
    .line 3
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->a()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    iget-object v0, p0, Ljlh;->b:Lpnq;

    .line 8
    .line 9
    invoke-interface {v0}, Lpnq;->y()Lpho;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    if-nez v1, :cond_0

    .line 14
    .line 15
    const/4 v1, 0x0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    invoke-interface {v0}, Lpnq;->y()Lpho;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-interface {v1}, Lpho;->r()Ljava/util/Locale;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    :goto_0
    const/4 v2, 0x0

    .line 26
    const v3, 0x7fffffff

    .line 27
    .line 28
    .line 29
    const/16 v4, -0x272b

    .line 30
    .line 31
    const/4 v5, 0x1

    .line 32
    if-eqz v1, :cond_2

    .line 33
    .line 34
    invoke-virtual {v1}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    sget-object v6, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 39
    .line 40
    invoke-virtual {v1, v6}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    sget-object v6, Ljlh;->o:Lxaf;

    .line 45
    .line 46
    invoke-virtual {v6, v1}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 47
    .line 48
    .line 49
    move-result v1

    .line 50
    if-nez v1, :cond_2

    .line 51
    .line 52
    iget-object v1, p0, Ljlh;->z:Loki;

    .line 53
    .line 54
    invoke-static {v1}, Lpjh;->G(Loki;)Lpfg;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    invoke-interface {v1, v5}, Lpfg;->L(I)Ljava/lang/CharSequence;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 63
    .line 64
    .line 65
    move-result v6

    .line 66
    if-nez v6, :cond_2

    .line 67
    .line 68
    invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object v6

    .line 72
    invoke-virtual {v6, v2}, Ljava/lang/String;->codePointAt(I)I

    .line 73
    .line 74
    .line 75
    move-result v6

    .line 76
    invoke-static {v6}, Ljava/lang/Character;->isLetterOrDigit(I)Z

    .line 77
    .line 78
    .line 79
    move-result v6

    .line 80
    if-nez v6, :cond_1

    .line 81
    .line 82
    const-string v6, ".!"

    .line 83
    .line 84
    invoke-virtual {v6, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 85
    .line 86
    .line 87
    move-result v1

    .line 88
    if-eqz v1, :cond_2

    .line 89
    .line 90
    :cond_1
    new-instance v1, Lqey;

    .line 91
    .line 92
    sget-object v6, Lqex;->c:Lqex;

    .line 93
    .line 94
    const-string v7, " "

    .line 95
    .line 96
    invoke-direct {v1, v4, v6, v7, v3}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 97
    .line 98
    .line 99
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 100
    .line 101
    .line 102
    move-result-object v1

    .line 103
    invoke-interface {v0, v1}, Lpnq;->O(Lojj;)V

    .line 104
    .line 105
    .line 106
    :cond_2
    new-instance v1, Lqey;

    .line 107
    .line 108
    sget-object v6, Lqex;->c:Lqex;

    .line 109
    .line 110
    invoke-direct {v1, v4, v6, p1, v3}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 111
    .line 112
    .line 113
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 114
    .line 115
    .line 116
    move-result-object v1

    .line 117
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 118
    .line 119
    .line 120
    move-result-wide v3

    .line 121
    iput-wide v3, v1, Lojj;->j:J

    .line 122
    .line 123
    invoke-interface {v0, v1}, Lpnq;->O(Lojj;)V

    .line 124
    .line 125
    .line 126
    iget-object v0, p0, Ljlh;->t:Ljko;

    .line 127
    .line 128
    iget-object v0, v0, Ljko;->f:Lgsq;

    .line 129
    .line 130
    invoke-virtual {v0, p1}, Lgsq;->d(Ljava/lang/String;)V

    .line 131
    .line 132
    .line 133
    if-eqz p3, :cond_3

    .line 134
    .line 135
    invoke-virtual {p0}, Ljlh;->d()Lreh;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    invoke-virtual {v0}, Ljx;->gO()V

    .line 140
    .line 141
    .line 142
    :cond_3
    iget-object p0, p0, Ljlh;->s:Lqhw;

    .line 143
    .line 144
    sget-object v0, Lojn;->a:Lojn;

    .line 145
    .line 146
    sget-object v1, Lxqp;->a:Lxqp;

    .line 147
    .line 148
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 149
    .line 150
    .line 151
    move-result-object v1

    .line 152
    invoke-virtual {v1}, Laawz;->O()V

    .line 153
    .line 154
    .line 155
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 156
    .line 157
    check-cast v3, Lxqp;

    .line 158
    .line 159
    const/4 v4, 0x7

    .line 160
    iput v4, v3, Lxqp;->c:I

    .line 161
    .line 162
    iget v4, v3, Lxqp;->b:I

    .line 163
    .line 164
    or-int/2addr v4, v5

    .line 165
    iput v4, v3, Lxqp;->b:I

    .line 166
    .line 167
    sget-object v3, Lxqo;->l:Lxqo;

    .line 168
    .line 169
    invoke-virtual {v1}, Laawz;->O()V

    .line 170
    .line 171
    .line 172
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 173
    .line 174
    check-cast v4, Lxqp;

    .line 175
    .line 176
    iget v3, v3, Lxqo;->w:I

    .line 177
    .line 178
    iput v3, v4, Lxqp;->d:I

    .line 179
    .line 180
    iget v3, v4, Lxqp;->b:I

    .line 181
    .line 182
    const/4 v6, 0x2

    .line 183
    or-int/2addr v3, v6

    .line 184
    iput v3, v4, Lxqp;->b:I

    .line 185
    .line 186
    sget-object v3, Lxui;->a:Lxui;

    .line 187
    .line 188
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 189
    .line 190
    .line 191
    move-result-object v3

    .line 192
    invoke-virtual {v3}, Laawz;->O()V

    .line 193
    .line 194
    .line 195
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 196
    .line 197
    check-cast v4, Lxui;

    .line 198
    .line 199
    iput v5, v4, Lxui;->c:I

    .line 200
    .line 201
    iget v7, v4, Lxui;->b:I

    .line 202
    .line 203
    or-int/2addr v7, v5

    .line 204
    iput v7, v4, Lxui;->b:I

    .line 205
    .line 206
    invoke-virtual {v3}, Laawz;->O()V

    .line 207
    .line 208
    .line 209
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 210
    .line 211
    check-cast v4, Lxui;

    .line 212
    .line 213
    iget v7, v4, Lxui;->b:I

    .line 214
    .line 215
    or-int/2addr v7, v6

    .line 216
    iput v7, v4, Lxui;->b:I

    .line 217
    .line 218
    iput p2, v4, Lxui;->d:I

    .line 219
    .line 220
    invoke-virtual {v3}, Laawz;->O()V

    .line 221
    .line 222
    .line 223
    iget-object p2, v3, Laawz;->b:Laaxe;

    .line 224
    .line 225
    check-cast p2, Lxui;

    .line 226
    .line 227
    iget v4, p2, Lxui;->b:I

    .line 228
    .line 229
    or-int/lit8 v4, v4, 0x4

    .line 230
    .line 231
    iput v4, p2, Lxui;->b:I

    .line 232
    .line 233
    iput-boolean p3, p2, Lxui;->e:Z

    .line 234
    .line 235
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 236
    .line 237
    .line 238
    move-result-object p2

    .line 239
    check-cast p2, Lxui;

    .line 240
    .line 241
    invoke-virtual {v1}, Laawz;->O()V

    .line 242
    .line 243
    .line 244
    iget-object p3, v1, Laawz;->b:Laaxe;

    .line 245
    .line 246
    check-cast p3, Lxqp;

    .line 247
    .line 248
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 249
    .line 250
    .line 251
    iput-object p2, p3, Lxqp;->m:Lxui;

    .line 252
    .line 253
    iget p2, p3, Lxqp;->b:I

    .line 254
    .line 255
    or-int/lit16 p2, p2, 0x800

    .line 256
    .line 257
    iput p2, p3, Lxqp;->b:I

    .line 258
    .line 259
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 260
    .line 261
    .line 262
    move-result-object p2

    .line 263
    new-array p3, v6, [Ljava/lang/Object;

    .line 264
    .line 265
    aput-object p1, p3, v2

    .line 266
    .line 267
    aput-object p2, p3, v5

    .line 268
    .line 269
    invoke-interface {p0, v0, p3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 270
    .line 271
    .line 272
    return-void
.end method

.method public final b(I)V
    .locals 7

    .line 1
    iget-object v0, p0, Ljlh;->i:Ljlb;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-ne p1, v0, :cond_0

    .line 7
    .line 8
    const/16 v1, 0x12c

    .line 9
    .line 10
    invoke-virtual {p0, v1}, Ljlh;->l(I)V

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    invoke-virtual {p0}, Ljlh;->e()V

    .line 15
    .line 16
    .line 17
    :goto_0
    iget-object p0, p0, Ljlh;->s:Lqhw;

    .line 18
    .line 19
    sget-object v1, Lgyn;->C:Lgyn;

    .line 20
    .line 21
    sget-object v2, Lxqp;->a:Lxqp;

    .line 22
    .line 23
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    invoke-virtual {v2}, Laawz;->O()V

    .line 28
    .line 29
    .line 30
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 31
    .line 32
    check-cast v3, Lxqp;

    .line 33
    .line 34
    const/4 v4, 0x7

    .line 35
    iput v4, v3, Lxqp;->c:I

    .line 36
    .line 37
    iget v4, v3, Lxqp;->b:I

    .line 38
    .line 39
    or-int/2addr v4, v0

    .line 40
    iput v4, v3, Lxqp;->b:I

    .line 41
    .line 42
    sget-object v3, Lxqo;->l:Lxqo;

    .line 43
    .line 44
    invoke-virtual {v2}, Laawz;->O()V

    .line 45
    .line 46
    .line 47
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 48
    .line 49
    check-cast v4, Lxqp;

    .line 50
    .line 51
    iget v3, v3, Lxqo;->w:I

    .line 52
    .line 53
    iput v3, v4, Lxqp;->d:I

    .line 54
    .line 55
    iget v3, v4, Lxqp;->b:I

    .line 56
    .line 57
    or-int/lit8 v3, v3, 0x2

    .line 58
    .line 59
    iput v3, v4, Lxqp;->b:I

    .line 60
    .line 61
    sget-object v3, Lxrk;->a:Lxrk;

    .line 62
    .line 63
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 64
    .line 65
    .line 66
    move-result-object v4

    .line 67
    invoke-virtual {v4}, Laawz;->O()V

    .line 68
    .line 69
    .line 70
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 71
    .line 72
    check-cast v5, Lxrk;

    .line 73
    .line 74
    const/16 v6, 0x10

    .line 75
    .line 76
    iput v6, v5, Lxrk;->d:I

    .line 77
    .line 78
    iget v6, v5, Lxrk;->b:I

    .line 79
    .line 80
    or-int/lit8 v6, v6, 0x2

    .line 81
    .line 82
    iput v6, v5, Lxrk;->b:I

    .line 83
    .line 84
    invoke-virtual {v2, v4}, Laawz;->cb(Laawz;)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 88
    .line 89
    .line 90
    move-result-object v3

    .line 91
    invoke-virtual {v3}, Laawz;->O()V

    .line 92
    .line 93
    .line 94
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 95
    .line 96
    check-cast v4, Lxrk;

    .line 97
    .line 98
    iget v5, v4, Lxrk;->b:I

    .line 99
    .line 100
    or-int/2addr v5, v0

    .line 101
    iput v5, v4, Lxrk;->b:I

    .line 102
    .line 103
    iput p1, v4, Lxrk;->c:I

    .line 104
    .line 105
    invoke-virtual {v2}, Laawz;->O()V

    .line 106
    .line 107
    .line 108
    iget-object p1, v2, Laawz;->b:Laaxe;

    .line 109
    .line 110
    check-cast p1, Lxqp;

    .line 111
    .line 112
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 113
    .line 114
    .line 115
    move-result-object v3

    .line 116
    check-cast v3, Lxrk;

    .line 117
    .line 118
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    iput-object v3, p1, Lxqp;->p:Lxrk;

    .line 122
    .line 123
    iget v3, p1, Lxqp;->b:I

    .line 124
    .line 125
    or-int/lit16 v3, v3, 0x4000

    .line 126
    .line 127
    iput v3, p1, Lxqp;->b:I

    .line 128
    .line 129
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 130
    .line 131
    .line 132
    move-result-object p1

    .line 133
    new-array v0, v0, [Ljava/lang/Object;

    .line 134
    .line 135
    const/4 v2, 0x0

    .line 136
    aput-object p1, v0, v2

    .line 137
    .line 138
    invoke-interface {p0, v1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 139
    .line 140
    .line 141
    :cond_1
    return-void
.end method

.method public final c(I)I
    .locals 1

    .line 1
    iget-object v0, p0, Ljlh;->p:Landroid/content/Context;

    .line 2
    .line 3
    iget-object p0, p0, Ljlh;->y:Ljava/util/function/Supplier;

    .line 4
    .line 5
    invoke-static {v0, p0, p1}, Lnrp;->o(Landroid/content/Context;Ljava/util/function/Supplier;I)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    invoke-static {p0, p1}, Ljava/lang/Math;->min(II)I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method public final close()V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Ljlh;->y:Ljava/util/function/Supplier;

    .line 3
    .line 4
    iget-object v0, p0, Ljlh;->e:Lqzm;

    .line 5
    .line 6
    iget-object v1, p0, Ljlh;->x:Lqzl;

    .line 7
    .line 8
    invoke-virtual {v0, v1}, Lqzm;->ag(Lqzl;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Ljlh;->t:Ljko;

    .line 12
    .line 13
    invoke-virtual {v0}, Ljko;->close()V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0}, Ljlh;->h()V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method public final d()Lreh;
    .locals 11

    .line 1
    iget-object v3, p0, Ljlh;->d:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 2
    .line 3
    invoke-virtual {v3}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->a()Lreh;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {v3}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->getContext()Landroid/content/Context;

    .line 10
    .line 11
    .line 12
    move-result-object v7

    .line 13
    new-instance v8, Lwza;

    .line 14
    .line 15
    const/4 v0, 0x4

    .line 16
    invoke-direct {v8, v0}, Lwza;-><init>(I)V

    .line 17
    .line 18
    .line 19
    new-instance v9, Lpqu;

    .line 20
    .line 21
    invoke-direct {v9}, Lpqu;-><init>()V

    .line 22
    .line 23
    .line 24
    new-instance v0, Ljhi;

    .line 25
    .line 26
    const/16 v1, 0xf

    .line 27
    .line 28
    invoke-direct {v0, v1}, Ljhi;-><init>(I)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {v9, v0}, Lpqu;->g(Lwqz;)V

    .line 32
    .line 33
    .line 34
    iget-object v2, p0, Ljlh;->t:Ljko;

    .line 35
    .line 36
    iget-object v4, p0, Ljlh;->f:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 37
    .line 38
    sget-object v10, Ljlc;->a:Ljlc;

    .line 39
    .line 40
    iget-object v5, p0, Ljlh;->y:Ljava/util/function/Supplier;

    .line 41
    .line 42
    iget-object v6, p0, Ljlh;->b:Lpnq;

    .line 43
    .line 44
    sget v0, Ljkt;->D:I

    .line 45
    .line 46
    new-instance v0, Ljkp;

    .line 47
    .line 48
    move-object v1, p0

    .line 49
    invoke-direct/range {v0 .. v6}, Ljkp;-><init>(Ljks;Ljko;Landroid/support/v7/widget/RecyclerView;Ljava/util/concurrent/atomic/AtomicBoolean;Ljava/util/function/Supplier;Lpnq;)V

    .line 50
    .line 51
    .line 52
    const p0, 0x7f0e011a

    .line 53
    .line 54
    .line 55
    invoke-virtual {v9, v10, p0, v0}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 56
    .line 57
    .line 58
    iget-object p0, v1, Ljlh;->u:Landroid/view/View$OnClickListener;

    .line 59
    .line 60
    iget-object v0, v1, Ljlh;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 61
    .line 62
    sget-object v1, Ljlc;->b:Ljlc;

    .line 63
    .line 64
    sget v2, Ljlk;->s:I

    .line 65
    .line 66
    new-instance v2, Lizo;

    .line 67
    .line 68
    const/16 v4, 0xb

    .line 69
    .line 70
    invoke-direct {v2, p0, v0, v4}, Lizo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 71
    .line 72
    .line 73
    const p0, 0x7f0e011e

    .line 74
    .line 75
    .line 76
    invoke-virtual {v9, v1, p0, v2}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 77
    .line 78
    .line 79
    sget-object p0, Ljlc;->c:Ljlc;

    .line 80
    .line 81
    new-instance v0, Ljhi;

    .line 82
    .line 83
    const/16 v1, 0x10

    .line 84
    .line 85
    invoke-direct {v0, v1}, Ljhi;-><init>(I)V

    .line 86
    .line 87
    .line 88
    const v1, 0x7f0e011f

    .line 89
    .line 90
    .line 91
    invoke-virtual {v9, p0, v1, v0}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 92
    .line 93
    .line 94
    invoke-virtual {v9}, Lpqu;->b()Lrfc;

    .line 95
    .line 96
    .line 97
    move-result-object p0

    .line 98
    const-class v0, Ljld;

    .line 99
    .line 100
    invoke-virtual {v8, v0, p0}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 101
    .line 102
    .line 103
    const/4 p0, 0x0

    .line 104
    invoke-static {v8, v7, p0}, Lrfl;->b(Lwza;Landroid/content/Context;Lmg;)Lreh;

    .line 105
    .line 106
    .line 107
    move-result-object v0

    .line 108
    invoke-virtual {v3, v0}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 109
    .line 110
    .line 111
    :cond_0
    return-object v0
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 2
    return-void
.end method

.method public final e()V
    .locals 1

    .line 1
    iget-object p0, p0, Ljlh;->c:Landroid/support/v7/widget/LinearLayoutManager;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-virtual {p0, v0, v0}, Landroid/support/v7/widget/LinearLayoutManager;->ak(II)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final f(Lxqm;)V
    .locals 5

    .line 1
    sget-object v0, Lgyn;->D:Lgyn;

    .line 2
    .line 3
    sget-object v1, Lxqp;->a:Lxqp;

    .line 4
    .line 5
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-virtual {v1}, Laawz;->O()V

    .line 10
    .line 11
    .line 12
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 13
    .line 14
    check-cast v2, Lxqp;

    .line 15
    .line 16
    const/4 v3, 0x7

    .line 17
    iput v3, v2, Lxqp;->c:I

    .line 18
    .line 19
    iget v3, v2, Lxqp;->b:I

    .line 20
    .line 21
    const/4 v4, 0x1

    .line 22
    or-int/2addr v3, v4

    .line 23
    iput v3, v2, Lxqp;->b:I

    .line 24
    .line 25
    sget-object v2, Lxqo;->l:Lxqo;

    .line 26
    .line 27
    invoke-virtual {v1}, Laawz;->O()V

    .line 28
    .line 29
    .line 30
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 31
    .line 32
    check-cast v3, Lxqp;

    .line 33
    .line 34
    iget v2, v2, Lxqo;->w:I

    .line 35
    .line 36
    iput v2, v3, Lxqp;->d:I

    .line 37
    .line 38
    iget v2, v3, Lxqp;->b:I

    .line 39
    .line 40
    or-int/lit8 v2, v2, 0x2

    .line 41
    .line 42
    iput v2, v3, Lxqp;->b:I

    .line 43
    .line 44
    invoke-virtual {v1}, Laawz;->O()V

    .line 45
    .line 46
    .line 47
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 48
    .line 49
    check-cast v2, Lxqp;

    .line 50
    .line 51
    iget p1, p1, Lxqm;->T:I

    .line 52
    .line 53
    iput p1, v2, Lxqp;->g:I

    .line 54
    .line 55
    iget p1, v2, Lxqp;->b:I

    .line 56
    .line 57
    or-int/lit8 p1, p1, 0x20

    .line 58
    .line 59
    iput p1, v2, Lxqp;->b:I

    .line 60
    .line 61
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    new-array v1, v4, [Ljava/lang/Object;

    .line 66
    .line 67
    const/4 v2, 0x0

    .line 68
    aput-object p1, v1, v2

    .line 69
    .line 70
    iget-object p0, p0, Ljlh;->s:Lqhw;

    .line 71
    .line 72
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    return-void
.end method

.method public final g(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Object;)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Ljlh;->s:Lqhw;

    .line 4
    .line 5
    sget-object v2, Lgyr;->u:Lgyr;

    .line 6
    .line 7
    invoke-interface {v1, v2}, Lqhw;->e(Lqif;)Lqib;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    iput-object v2, v0, Ljlh;->w:Lqib;

    .line 12
    .line 13
    sget-object v2, Lgyn;->C:Lgyn;

    .line 14
    .line 15
    sget-object v3, Lxqp;->a:Lxqp;

    .line 16
    .line 17
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 18
    .line 19
    .line 20
    move-result-object v3

    .line 21
    invoke-virtual {v3}, Laawz;->O()V

    .line 22
    .line 23
    .line 24
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 25
    .line 26
    check-cast v4, Lxqp;

    .line 27
    .line 28
    const/4 v5, 0x7

    .line 29
    iput v5, v4, Lxqp;->c:I

    .line 30
    .line 31
    iget v5, v4, Lxqp;->b:I

    .line 32
    .line 33
    const/4 v6, 0x1

    .line 34
    or-int/2addr v5, v6

    .line 35
    iput v5, v4, Lxqp;->b:I

    .line 36
    .line 37
    sget-object v4, Lxqo;->l:Lxqo;

    .line 38
    .line 39
    invoke-virtual {v3}, Laawz;->O()V

    .line 40
    .line 41
    .line 42
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 43
    .line 44
    check-cast v5, Lxqp;

    .line 45
    .line 46
    iget v4, v4, Lxqo;->w:I

    .line 47
    .line 48
    iput v4, v5, Lxqp;->d:I

    .line 49
    .line 50
    iget v4, v5, Lxqp;->b:I

    .line 51
    .line 52
    const/4 v7, 0x2

    .line 53
    or-int/2addr v4, v7

    .line 54
    iput v4, v5, Lxqp;->b:I

    .line 55
    .line 56
    sget-object v4, Lxrk;->a:Lxrk;

    .line 57
    .line 58
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 59
    .line 60
    .line 61
    move-result-object v4

    .line 62
    invoke-virtual {v4}, Laawz;->O()V

    .line 63
    .line 64
    .line 65
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 66
    .line 67
    check-cast v5, Lxrk;

    .line 68
    .line 69
    const/16 v8, 0xe

    .line 70
    .line 71
    iput v8, v5, Lxrk;->d:I

    .line 72
    .line 73
    iget v8, v5, Lxrk;->b:I

    .line 74
    .line 75
    or-int/2addr v8, v7

    .line 76
    iput v8, v5, Lxrk;->b:I

    .line 77
    .line 78
    invoke-virtual {v3, v4}, Laawz;->cb(Laawz;)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 82
    .line 83
    .line 84
    move-result-object v3

    .line 85
    new-array v4, v6, [Ljava/lang/Object;

    .line 86
    .line 87
    const/4 v5, 0x0

    .line 88
    aput-object v3, v4, v5

    .line 89
    .line 90
    invoke-interface {v1, v2, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 91
    .line 92
    .line 93
    iget-object v1, v0, Ljlh;->d:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 94
    .line 95
    iget-object v2, v0, Ljlh;->A:Ljz;

    .line 96
    .line 97
    invoke-virtual {v1, v2}, Landroid/support/v7/widget/RecyclerView;->aC(Ljz;)V

    .line 98
    .line 99
    .line 100
    iget-object v1, v0, Ljlh;->t:Ljko;

    .line 101
    .line 102
    move-object/from16 v2, p1

    .line 103
    .line 104
    iget-object v2, v2, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 105
    .line 106
    invoke-virtual {v1, v2}, Ljko;->b(Ljava/lang/String;)Lwyx;

    .line 107
    .line 108
    .line 109
    move-result-object v2

    .line 110
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 111
    .line 112
    .line 113
    move-result v3

    .line 114
    const/4 v4, 0x5

    .line 115
    if-gt v3, v4, :cond_0

    .line 116
    .line 117
    invoke-virtual {v0, v2}, Ljlh;->k(Ljava/util/List;)V

    .line 118
    .line 119
    .line 120
    return-void

    .line 121
    :cond_0
    iget-object v4, v1, Ljko;->d:Lqhw;

    .line 122
    .line 123
    sget-object v8, Lgyr;->v:Lgyr;

    .line 124
    .line 125
    invoke-interface {v4, v8}, Lqhw;->e(Lqif;)Lqib;

    .line 126
    .line 127
    .line 128
    move-result-object v4

    .line 129
    iget-object v8, v1, Ljko;->f:Lgsq;

    .line 130
    .line 131
    invoke-static {}, Lrjb;->c()Z

    .line 132
    .line 133
    .line 134
    move-result v9

    .line 135
    if-eqz v9, :cond_1

    .line 136
    .line 137
    sget-object v8, Lxed;->a:Lwyx;

    .line 138
    .line 139
    invoke-static {v8}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 140
    .line 141
    .line 142
    move-result-object v8

    .line 143
    goto :goto_0

    .line 144
    :cond_1
    int-to-long v9, v3

    .line 145
    iget-object v8, v8, Lgsq;->b:Lrif;

    .line 146
    .line 147
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 148
    .line 149
    .line 150
    move-result-object v11

    .line 151
    invoke-virtual {v11}, Lj$/time/Instant;->toEpochMilli()J

    .line 152
    .line 153
    .line 154
    move-result-wide v11

    .line 155
    const/4 v13, -0x1

    .line 156
    invoke-static {v11, v12, v13}, Lgqi;->G(JI)J

    .line 157
    .line 158
    .line 159
    move-result-wide v13

    .line 160
    new-instance v15, Ljava/lang/StringBuilder;

    .line 161
    .line 162
    invoke-direct {v15}, Ljava/lang/StringBuilder;-><init>()V

    .line 163
    .line 164
    .line 165
    new-instance v7, Ljava/util/ArrayList;

    .line 166
    .line 167
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 168
    .line 169
    .line 170
    const-string v6, "SELECT base_variant_emoji, SUM(shares) as total_shares, MAX(last_event_millis) as last_shared_timestamp FROM emoji_shares WHERE truncated_timestamp_millis BETWEEN ? AND ? GROUP BY base_variant_emoji ORDER BY total_shares DESC, last_shared_timestamp DESC LIMIT ?"

    .line 171
    .line 172
    invoke-virtual {v15, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 173
    .line 174
    .line 175
    invoke-static {v13, v14}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 176
    .line 177
    .line 178
    move-result-object v6

    .line 179
    invoke-virtual {v7, v6}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 180
    .line 181
    .line 182
    invoke-static {v11, v12}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 183
    .line 184
    .line 185
    move-result-object v6

    .line 186
    invoke-virtual {v7, v6}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 187
    .line 188
    .line 189
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 190
    .line 191
    .line 192
    move-result-object v6

    .line 193
    invoke-virtual {v7, v6}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 194
    .line 195
    .line 196
    invoke-static {v15, v7}, Lwcs;->x(Ljava/lang/StringBuilder;Ljava/util/ArrayList;)Luci;

    .line 197
    .line 198
    .line 199
    move-result-object v6

    .line 200
    new-instance v7, Lgsn;

    .line 201
    .line 202
    invoke-direct {v7, v5}, Lgsn;-><init>(I)V

    .line 203
    .line 204
    .line 205
    iget-object v9, v8, Lrif;->b:Lycf;

    .line 206
    .line 207
    invoke-virtual {v8, v6, v7, v9}, Lrif;->b(Luci;Lorf;Ljava/util/concurrent/Executor;)Lorm;

    .line 208
    .line 209
    .line 210
    move-result-object v8

    .line 211
    :goto_0
    new-instance v6, Lizo;

    .line 212
    .line 213
    const/16 v7, 0xa

    .line 214
    .line 215
    invoke-direct {v6, v1, v4, v7}, Lizo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 216
    .line 217
    .line 218
    sget-object v1, Lyav;->a:Lyav;

    .line 219
    .line 220
    invoke-virtual {v8, v6, v1}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 221
    .line 222
    .line 223
    move-result-object v1

    .line 224
    sget-object v4, Ljlh;->n:Lj$/time/Duration;

    .line 225
    .line 226
    sget-object v6, Lnqi;->b:Lnqi;

    .line 227
    .line 228
    invoke-virtual {v1, v4, v6}, Lorm;->u(Lj$/time/Duration;Ljava/util/concurrent/ScheduledExecutorService;)Lorm;

    .line 229
    .line 230
    .line 231
    move-result-object v1

    .line 232
    new-instance v4, Lorv;

    .line 233
    .line 234
    invoke-direct {v4}, Lorv;-><init>()V

    .line 235
    .line 236
    .line 237
    iget-object v7, v0, Ljlh;->q:Lgzw;

    .line 238
    .line 239
    iput-object v7, v4, Lorv;->b:Lcdh;

    .line 240
    .line 241
    new-instance v7, Lpwb;

    .line 242
    .line 243
    const/4 v8, 0x1

    .line 244
    invoke-direct {v7, v0, v2, v3, v8}, Lpwb;-><init>(Ljlh;Ljava/util/List;II)V

    .line 245
    .line 246
    .line 247
    invoke-virtual {v4, v7}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 248
    .line 249
    .line 250
    new-instance v3, Ljle;

    .line 251
    .line 252
    invoke-direct {v3, v0, v2, v5}, Ljle;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 253
    .line 254
    .line 255
    invoke-virtual {v4, v3}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 256
    .line 257
    .line 258
    new-instance v3, Ljle;

    .line 259
    .line 260
    const/4 v5, 0x2

    .line 261
    invoke-direct {v3, v0, v2, v5}, Ljle;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 262
    .line 263
    .line 264
    invoke-virtual {v4, v3}, Lorv;->b(Ljava/util/function/Consumer;)V

    .line 265
    .line 266
    .line 267
    iput-object v6, v4, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 268
    .line 269
    invoke-virtual {v4}, Lorv;->a()Lorh;

    .line 270
    .line 271
    .line 272
    move-result-object v2

    .line 273
    invoke-virtual {v1, v2}, Lorm;->E(Lorh;)V

    .line 274
    .line 275
    .line 276
    iput-object v1, v0, Ljlh;->v:Lorm;

    .line 277
    .line 278
    return-void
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

.method public final h()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Ljlh;->e()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Ljlh;->i:Ljlb;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {v0}, Ljlb;->close()V

    .line 10
    .line 11
    .line 12
    iput-object v1, p0, Ljlh;->i:Ljlb;

    .line 13
    .line 14
    :cond_0
    iget-object v0, p0, Ljlh;->v:Lorm;

    .line 15
    .line 16
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 17
    .line 18
    .line 19
    iput-object v1, p0, Ljlh;->v:Lorm;

    .line 20
    .line 21
    iget-object v0, p0, Ljlh;->d:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 22
    .line 23
    iget-object p0, p0, Ljlh;->A:Ljz;

    .line 24
    .line 25
    invoke-virtual {v0, p0}, Landroid/support/v7/widget/RecyclerView;->aD(Ljz;)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {v0, v1}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 29
    .line 30
    .line 31
    return-void
.end method

.method public final declared-synchronized i()V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object v0, Lxqm;->o:Lxqm;

    .line 3
    .line 4
    invoke-virtual {p0, v0}, Ljlh;->f(Lxqm;)V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Ljlh;->e:Lqzm;

    .line 8
    .line 9
    const v1, 0x7f140941

    .line 10
    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    invoke-virtual {v0, v1, v2}, Lcgm;->q(IZ)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 14
    .line 15
    .line 16
    monitor-exit p0

    .line 17
    return-void

    .line 18
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 19
    throw v0

    .line 20
    :catchall_0
    move-exception v0

    .line 21
    goto :goto_0
.end method

.method public final j(Ljava/util/List;)V
    .locals 3

    .line 1
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0, v0}, Ljlh;->c(I)I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    iput v0, p0, Ljlh;->l:I

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-interface {p1, v1, v0}, Ljava/util/List;->subList(II)Ljava/util/List;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    iget-object v0, p0, Ljlh;->d:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 17
    .line 18
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->ii()I

    .line 19
    .line 20
    .line 21
    move-result v2

    .line 22
    if-lez v2, :cond_0

    .line 23
    .line 24
    invoke-virtual {v0, v1}, Landroid/support/v7/widget/RecyclerView;->aE(I)Ljz;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    check-cast v0, Ljli;

    .line 29
    .line 30
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 31
    .line 32
    .line 33
    move-result v1

    .line 34
    iput v1, v0, Ljli;->a:I

    .line 35
    .line 36
    :cond_0
    new-instance v0, Ljava/util/ArrayList;

    .line 37
    .line 38
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 39
    .line 40
    .line 41
    new-instance v1, Ljhi;

    .line 42
    .line 43
    const/16 v2, 0xe

    .line 44
    .line 45
    invoke-direct {v1, v2}, Ljhi;-><init>(I)V

    .line 46
    .line 47
    .line 48
    invoke-static {p1, v1}, Lwcs;->ad(Ljava/util/List;Lwqz;)Ljava/util/List;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    invoke-interface {v0, p1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 53
    .line 54
    .line 55
    sget-object p1, Ljkl;->a:Ljkl;

    .line 56
    .line 57
    invoke-interface {v0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 58
    .line 59
    .line 60
    sget-object p1, Ljkm;->a:Ljkm;

    .line 61
    .line 62
    invoke-interface {v0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 63
    .line 64
    .line 65
    invoke-virtual {p0}, Ljlh;->d()Lreh;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    const-class p1, Ljld;

    .line 70
    .line 71
    invoke-virtual {p0, p1, v0}, Lreh;->T(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 72
    .line 73
    .line 74
    return-void
.end method

.method public final k(Ljava/util/List;)V
    .locals 5

    .line 1
    invoke-static {p1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iput-object v0, p0, Ljlh;->k:Lwyx;

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Ljlh;->j(Ljava/util/List;)V

    .line 8
    .line 9
    .line 10
    iget-object p1, p0, Ljlh;->e:Lqzm;

    .line 11
    .line 12
    const-string v0, "PREF_FAST_ACCESS_BAR_SHOWN"

    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    invoke-virtual {p1, v0, v1, v1}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 16
    .line 17
    .line 18
    move-result p1

    .line 19
    if-eqz p1, :cond_0

    .line 20
    .line 21
    const/4 p1, 0x0

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    iget-object p1, p0, Ljlh;->r:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 24
    .line 25
    iget-object v0, p0, Ljlh;->b:Lpnq;

    .line 26
    .line 27
    new-instance v2, Ljlb;

    .line 28
    .line 29
    invoke-interface {v0}, Lpnq;->dB()Lmrd;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    invoke-direct {v2, p0, p1, v0}, Ljlb;-><init>(Ljla;Landroid/view/View;Lmrd;)V

    .line 34
    .line 35
    .line 36
    move-object p1, v2

    .line 37
    :goto_0
    iput-object p1, p0, Ljlh;->i:Ljlb;

    .line 38
    .line 39
    if-eqz p1, :cond_3

    .line 40
    .line 41
    iget-boolean v0, p1, Ljlb;->j:Z

    .line 42
    .line 43
    if-nez v0, :cond_1

    .line 44
    .line 45
    iget-object v0, p1, Ljlb;->d:Landroid/widget/ImageView;

    .line 46
    .line 47
    new-instance v2, Lokr;

    .line 48
    .line 49
    new-instance v3, Liuj;

    .line 50
    .line 51
    const/16 v4, 0xc

    .line 52
    .line 53
    invoke-direct {v3, p1, v4}, Liuj;-><init>(Ljava/lang/Object;I)V

    .line 54
    .line 55
    .line 56
    const/4 v4, 0x2

    .line 57
    invoke-direct {v2, v3, v4}, Lokr;-><init>(Ljava/lang/Object;I)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {v0, v2}, Landroid/widget/ImageView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 61
    .line 62
    .line 63
    iget-object v0, p1, Ljlb;->e:Lcom/google/android/libraries/inputmethod/widgets/BidiViewPager;

    .line 64
    .line 65
    iget-object v2, p1, Ljlb;->g:Ljlj;

    .line 66
    .line 67
    invoke-virtual {v0, v2}, Lcql;->k(Lcqb;)V

    .line 68
    .line 69
    .line 70
    new-instance v2, Ljkz;

    .line 71
    .line 72
    invoke-direct {v2, p1, v1}, Ljkz;-><init>(Ljlb;I)V

    .line 73
    .line 74
    .line 75
    invoke-virtual {v0, v2}, Lcql;->e(Lcqh;)V

    .line 76
    .line 77
    .line 78
    const/4 v0, 0x1

    .line 79
    iput-boolean v0, p1, Ljlb;->j:Z

    .line 80
    .line 81
    :cond_1
    iget-object v0, p1, Ljlb;->c:Landroid/view/ViewGroup;

    .line 82
    .line 83
    invoke-virtual {v0}, Landroid/view/ViewGroup;->getVisibility()I

    .line 84
    .line 85
    .line 86
    move-result v2

    .line 87
    const/16 v3, 0x8

    .line 88
    .line 89
    if-ne v2, v3, :cond_3

    .line 90
    .line 91
    invoke-virtual {v0, v1}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 92
    .line 93
    .line 94
    invoke-virtual {v0}, Landroid/view/ViewGroup;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 95
    .line 96
    .line 97
    move-result-object v1

    .line 98
    iget v1, v1, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 99
    .line 100
    if-nez v1, :cond_2

    .line 101
    .line 102
    iget v1, p1, Ljlb;->i:I

    .line 103
    .line 104
    new-instance v2, Lvxe;

    .line 105
    .line 106
    invoke-direct {v2, v0, v1}, Lvxe;-><init>(Landroid/view/ViewGroup;I)V

    .line 107
    .line 108
    .line 109
    new-instance v0, Ljhg;

    .line 110
    .line 111
    const/4 v1, 0x3

    .line 112
    invoke-direct {v0, p1, v1}, Ljhg;-><init>(Ljava/lang/Object;I)V

    .line 113
    .line 114
    .line 115
    invoke-virtual {v2, v0}, Lvxe;->e(Ljxa;)V

    .line 116
    .line 117
    .line 118
    goto :goto_1

    .line 119
    :cond_2
    invoke-virtual {p1}, Ljlb;->c()V

    .line 120
    .line 121
    .line 122
    :cond_3
    :goto_1
    iget-object p0, p0, Ljlh;->w:Lqib;

    .line 123
    .line 124
    invoke-interface {p0}, Lqib;->b()V

    .line 125
    .line 126
    .line 127
    return-void
.end method

.method public final l(I)V
    .locals 3

    .line 1
    iget-object v0, p0, Ljlh;->p:Landroid/content/Context;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const v1, 0x7f07018c

    .line 8
    .line 9
    .line 10
    invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    iget-object p0, p0, Ljlh;->d:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 15
    .line 16
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->getLayoutDirection()I

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    const/4 v2, 0x1

    .line 21
    if-ne v1, v2, :cond_0

    .line 22
    .line 23
    neg-int v0, v0

    .line 24
    :cond_0
    const/4 v1, 0x0

    .line 25
    invoke-virtual {p0, v0, v1, p1, v1}, Landroid/support/v7/widget/RecyclerView;->az(IIIZ)V

    .line 26
    .line 27
    .line 28
    return-void
.end method

.method public final synthetic m(Lojj;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final n()V
    .locals 1

    .line 1
    iget-object p0, p0, Ljlh;->m:Ljkt;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Ljkt;->C:Logv;

    .line 6
    .line 7
    check-cast v0, Lhaf;

    .line 8
    .line 9
    invoke-virtual {v0}, Lhaf;->c()V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p0}, Ljkt;->H()V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method public final o()V
    .locals 1

    .line 1
    iget-object v0, p0, Ljlh;->q:Lgzw;

    .line 2
    .line 3
    invoke-interface {v0}, Lgzw;->eJ()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Ljlh;->v:Lorm;

    .line 10
    .line 11
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 12
    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    iput-object v0, p0, Ljlh;->v:Lorm;

    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final p()V
    .locals 1

    .line 1
    iget-object v0, p0, Ljlh;->p:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {v0}, Loet;->b(Landroid/content/Context;)Ljava/util/function/Supplier;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iput-object v0, p0, Ljlh;->y:Ljava/util/function/Supplier;

    .line 8
    .line 9
    return-void
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
