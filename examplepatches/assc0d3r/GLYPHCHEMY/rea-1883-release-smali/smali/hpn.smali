.class public final Lhpn;
.super Lojv;
.source "PG"

# interfaces
.implements Lhwe;
.implements Lpns;


# static fields
.field public static final a:Lxhg;

.field private static final u:Lwyx;


# instance fields
.field private final A:Lhwi;

.field private final B:Lycf;

.field private final C:Lycf;

.field private D:Lhzs;

.field private final E:Lpgl;

.field private final F:Lojx;

.field private G:Ljava/util/concurrent/ScheduledFuture;

.field private final H:Lrjg;

.field private final I:Lipn;

.field private final J:Lqzm;

.field private K:Lskw;

.field private L:Lhpe;

.field private final M:Lgqi;

.field public b:I

.field public final c:Lotc;

.field public d:Lotf;

.field public final e:Lqhw;

.field public f:Landroid/view/inputmethod/EditorInfo;

.field public g:Z

.field public final h:Ljava/util/Set;

.field public i:Z

.field public j:Z

.field public k:Z

.field public l:I

.field public m:Z

.field public n:Lpfx;

.field public o:Lpfx;

.field public p:Z

.field final q:Lqzl;

.field public r:Lrbr;

.field public final s:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public t:Lhzh;

.field private v:Z

.field private w:Z

.field private final x:Lhem;

.field private y:Lpgo;

.field private z:Lycb;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/JarvisExtension"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhpn;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, " Un"

    .line 10
    .line 11
    const-string v1, "Un"

    .line 12
    .line 13
    const-string v2, ""

    .line 14
    .line 15
    const-string v3, " un"

    .line 16
    .line 17
    const-string v4, "un"

    .line 18
    .line 19
    invoke-static {v2, v3, v4, v0, v1}, Lwyx;->u(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lhpn;->u:Lwyx;

    .line 24
    .line 25
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;)V
    .locals 7

    .line 1
    invoke-static {}, Losq;->c()Losq;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    new-instance v2, Lgqi;

    .line 10
    .line 11
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    invoke-static {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    const-class v3, Lhem;

    .line 19
    .line 20
    invoke-virtual {p1, v3}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    check-cast p1, Lhem;

    .line 25
    .line 26
    invoke-direct {p0}, Lojv;-><init>()V

    .line 27
    .line 28
    .line 29
    const/4 v3, 0x1

    .line 30
    iput-boolean v3, p0, Lhpn;->g:Z

    .line 31
    .line 32
    new-instance v4, Ljava/util/LinkedHashSet;

    .line 33
    .line 34
    invoke-direct {v4}, Ljava/util/LinkedHashSet;-><init>()V

    .line 35
    .line 36
    .line 37
    iput-object v4, p0, Lhpn;->h:Ljava/util/Set;

    .line 38
    .line 39
    new-instance v4, Lhpj;

    .line 40
    .line 41
    invoke-direct {v4, p0}, Lhpj;-><init>(Lhpn;)V

    .line 42
    .line 43
    .line 44
    iput-object v4, p0, Lhpn;->E:Lpgl;

    .line 45
    .line 46
    new-instance v4, Lhpk;

    .line 47
    .line 48
    invoke-direct {v4, p0}, Lhpk;-><init>(Lhpn;)V

    .line 49
    .line 50
    .line 51
    iput-object v4, p0, Lhpn;->F:Lojx;

    .line 52
    .line 53
    const/4 v4, 0x0

    .line 54
    iput-object v4, p0, Lhpn;->G:Ljava/util/concurrent/ScheduledFuture;

    .line 55
    .line 56
    const/4 v5, 0x0

    .line 57
    iput-boolean v5, p0, Lhpn;->i:Z

    .line 58
    .line 59
    iput-boolean v5, p0, Lhpn;->j:Z

    .line 60
    .line 61
    iput-boolean v5, p0, Lhpn;->k:Z

    .line 62
    .line 63
    iput v5, p0, Lhpn;->l:I

    .line 64
    .line 65
    iput-boolean v5, p0, Lhpn;->m:Z

    .line 66
    .line 67
    iput-object v4, p0, Lhpn;->n:Lpfx;

    .line 68
    .line 69
    iput-object v4, p0, Lhpn;->o:Lpfx;

    .line 70
    .line 71
    iput-boolean v3, p0, Lhpn;->p:Z

    .line 72
    .line 73
    new-instance v3, Lhpl;

    .line 74
    .line 75
    invoke-direct {v3, p0}, Lhpl;-><init>(Lhpn;)V

    .line 76
    .line 77
    .line 78
    iput-object v3, p0, Lhpn;->H:Lrjg;

    .line 79
    .line 80
    new-instance v3, Lhpm;

    .line 81
    .line 82
    invoke-direct {v3, p0}, Lhpm;-><init>(Lhpn;)V

    .line 83
    .line 84
    .line 85
    iput-object v3, p0, Lhpn;->I:Lipn;

    .line 86
    .line 87
    new-instance v3, Lfio;

    .line 88
    .line 89
    const/16 v6, 0x9

    .line 90
    .line 91
    invoke-direct {v3, p0, v6}, Lfio;-><init>(Ljava/lang/Object;I)V

    .line 92
    .line 93
    .line 94
    iput-object v3, p0, Lhpn;->q:Lqzl;

    .line 95
    .line 96
    new-instance v3, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 97
    .line 98
    invoke-direct {v3, v5}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 99
    .line 100
    .line 101
    iput-object v3, p0, Lhpn;->s:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 102
    .line 103
    iput-object v0, p0, Lhpn;->c:Lotc;

    .line 104
    .line 105
    iput-object v1, p0, Lhpn;->J:Lqzm;

    .line 106
    .line 107
    iput-object p2, p0, Lhpn;->e:Lqhw;

    .line 108
    .line 109
    new-instance v0, Lhwi;

    .line 110
    .line 111
    invoke-direct {v0, p2}, Lhwi;-><init>(Lqhw;)V

    .line 112
    .line 113
    .line 114
    iput-object v0, p0, Lhpn;->A:Lhwi;

    .line 115
    .line 116
    sget-object p2, Lnqi;->b:Lnqi;

    .line 117
    .line 118
    iput-object p2, p0, Lhpn;->B:Lycf;

    .line 119
    .line 120
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 121
    .line 122
    .line 123
    move-result-object p2

    .line 124
    iget-object p2, p2, Lnqa;->b:Lycf;

    .line 125
    .line 126
    iput-object p2, p0, Lhpn;->C:Lycf;

    .line 127
    .line 128
    iput-object v2, p0, Lhpn;->M:Lgqi;

    .line 129
    .line 130
    iput-object p1, p0, Lhpn;->x:Lhem;

    .line 131
    .line 132
    iput-object v4, p0, Lhpn;->t:Lhzh;

    .line 133
    .line 134
    iput-object v4, p0, Lhpn;->L:Lhpe;

    .line 135
    .line 136
    return-void
.end method

.method public static bridge synthetic Z(Lhpn;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lhpn;->z:Lycb;

    .line 3
    .line 4
    return-void
.end method

.method private final ae()Lgqo;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const-class v0, Lgqo;

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a(Ljava/lang/Class;)Lqkk;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Lgqo;

    .line 16
    .line 17
    return-object p0
.end method

.method private final ak()Lhep;
    .locals 0

    .line 1
    iget-object p0, p0, Lhpn;->x:Lhem;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Lhem;->t()Lhep;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return-object p0
.end method

.method private static al(Lotf;)Lhwd;
    .locals 1

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    check-cast p0, Losp;

    .line 4
    .line 5
    iget-object p0, p0, Losp;->a:Lotf;

    .line 6
    .line 7
    instance-of v0, p0, Lhwd;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    check-cast p0, Lhwd;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 p0, 0x0

    .line 15
    :goto_0
    return-object p0
.end method

.method private final am(Lpgo;Lrco;)Ljava/lang/String;
    .locals 17

    .line 1
    invoke-static/range {p2 .. p2}, Lrco;->v(Lrco;)Lrqj;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    move-object/from16 v1, p0

    .line 6
    .line 7
    iget-object v1, v1, Lhpn;->r:Lrbr;

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    if-eqz v1, :cond_c

    .line 11
    .line 12
    iget-boolean v1, v1, Lrbr;->e:Z

    .line 13
    .line 14
    if-eqz v1, :cond_c

    .line 15
    .line 16
    if-eqz v0, :cond_c

    .line 17
    .line 18
    invoke-virtual {v0}, Lrqj;->b()Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-eqz v0, :cond_c

    .line 23
    .line 24
    move-object/from16 v0, p1

    .line 25
    .line 26
    iget-object v0, v0, Lpgo;->b:Ljava/lang/CharSequence;

    .line 27
    .line 28
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    if-nez v1, :cond_c

    .line 33
    .line 34
    instance-of v1, v0, Landroid/text/Spanned;

    .line 35
    .line 36
    if-eqz v1, :cond_c

    .line 37
    .line 38
    move-object v1, v0

    .line 39
    check-cast v1, Landroid/text/Spanned;

    .line 40
    .line 41
    new-instance v3, Ljava/util/ArrayList;

    .line 42
    .line 43
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 44
    .line 45
    .line 46
    invoke-interface {v1}, Landroid/text/Spanned;->length()I

    .line 47
    .line 48
    .line 49
    move-result v4

    .line 50
    const-class v5, Landroid/text/style/SuggestionSpan;

    .line 51
    .line 52
    const/4 v6, 0x0

    .line 53
    invoke-interface {v1, v6, v4, v5}, Landroid/text/Spanned;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v4

    .line 57
    check-cast v4, [Landroid/text/style/SuggestionSpan;

    .line 58
    .line 59
    if-nez v4, :cond_0

    .line 60
    .line 61
    move-object v3, v2

    .line 62
    goto/16 :goto_1

    .line 63
    .line 64
    :cond_0
    move v5, v6

    .line 65
    :goto_0
    array-length v7, v4

    .line 66
    if-ge v5, v7, :cond_7

    .line 67
    .line 68
    aget-object v7, v4, v5

    .line 69
    .line 70
    invoke-interface {v1, v7}, Landroid/text/Spanned;->getSpanStart(Ljava/lang/Object;)I

    .line 71
    .line 72
    .line 73
    move-result v8

    .line 74
    invoke-interface {v1, v7}, Landroid/text/Spanned;->getSpanEnd(Ljava/lang/Object;)I

    .line 75
    .line 76
    .line 77
    move-result v9

    .line 78
    new-instance v10, Lrqh;

    .line 79
    .line 80
    invoke-direct {v10}, Ljava/lang/Object;-><init>()V

    .line 81
    .line 82
    .line 83
    invoke-virtual {v10, v6}, Lrqh;->c(I)V

    .line 84
    .line 85
    .line 86
    invoke-virtual {v10, v6}, Lrqh;->a(I)V

    .line 87
    .line 88
    .line 89
    const-string v11, ""

    .line 90
    .line 91
    invoke-virtual {v10, v11}, Lrqh;->b(Ljava/lang/CharSequence;)V

    .line 92
    .line 93
    .line 94
    sget-object v11, Lxed;->a:Lwyx;

    .line 95
    .line 96
    invoke-virtual {v10, v11}, Lrqh;->d(Ljava/util/List;)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {v10, v8}, Lrqh;->c(I)V

    .line 100
    .line 101
    .line 102
    invoke-virtual {v10, v9}, Lrqh;->a(I)V

    .line 103
    .line 104
    .line 105
    invoke-virtual {v7}, Landroid/text/style/SuggestionSpan;->getFlags()I

    .line 106
    .line 107
    .line 108
    move-result v11

    .line 109
    iput v11, v10, Lrqh;->c:I

    .line 110
    .line 111
    iget-byte v11, v10, Lrqh;->f:B

    .line 112
    .line 113
    or-int/lit8 v11, v11, 0x4

    .line 114
    .line 115
    int-to-byte v11, v11

    .line 116
    iput-byte v11, v10, Lrqh;->f:B

    .line 117
    .line 118
    invoke-interface {v1, v8, v9}, Landroid/text/Spanned;->subSequence(II)Ljava/lang/CharSequence;

    .line 119
    .line 120
    .line 121
    move-result-object v8

    .line 122
    invoke-virtual {v10, v8}, Lrqh;->b(Ljava/lang/CharSequence;)V

    .line 123
    .line 124
    .line 125
    invoke-virtual {v7}, Landroid/text/style/SuggestionSpan;->getSuggestions()[Ljava/lang/String;

    .line 126
    .line 127
    .line 128
    move-result-object v7

    .line 129
    invoke-static {v7}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 130
    .line 131
    .line 132
    move-result-object v7

    .line 133
    invoke-virtual {v10, v7}, Lrqh;->d(Ljava/util/List;)V

    .line 134
    .line 135
    .line 136
    iget-byte v7, v10, Lrqh;->f:B

    .line 137
    .line 138
    const/4 v8, 0x7

    .line 139
    if-ne v7, v8, :cond_1

    .line 140
    .line 141
    iget-object v15, v10, Lrqh;->d:Ljava/lang/CharSequence;

    .line 142
    .line 143
    if-eqz v15, :cond_1

    .line 144
    .line 145
    iget-object v7, v10, Lrqh;->e:Lwyx;

    .line 146
    .line 147
    if-eqz v7, :cond_1

    .line 148
    .line 149
    new-instance v11, Lrqi;

    .line 150
    .line 151
    iget v12, v10, Lrqh;->a:I

    .line 152
    .line 153
    iget v13, v10, Lrqh;->b:I

    .line 154
    .line 155
    iget v14, v10, Lrqh;->c:I

    .line 156
    .line 157
    move-object/from16 v16, v7

    .line 158
    .line 159
    invoke-direct/range {v11 .. v16}, Lrqi;-><init>(IIILjava/lang/CharSequence;Lwyx;)V

    .line 160
    .line 161
    .line 162
    invoke-interface {v3, v11}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 163
    .line 164
    .line 165
    add-int/lit8 v5, v5, 0x1

    .line 166
    .line 167
    goto :goto_0

    .line 168
    :cond_1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 169
    .line 170
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 171
    .line 172
    .line 173
    iget-byte v1, v10, Lrqh;->f:B

    .line 174
    .line 175
    and-int/lit8 v1, v1, 0x1

    .line 176
    .line 177
    if-nez v1, :cond_2

    .line 178
    .line 179
    const-string v1, " start"

    .line 180
    .line 181
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 182
    .line 183
    .line 184
    :cond_2
    iget-byte v1, v10, Lrqh;->f:B

    .line 185
    .line 186
    and-int/lit8 v1, v1, 0x2

    .line 187
    .line 188
    if-nez v1, :cond_3

    .line 189
    .line 190
    const-string v1, " end"

    .line 191
    .line 192
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 193
    .line 194
    .line 195
    :cond_3
    iget-byte v1, v10, Lrqh;->f:B

    .line 196
    .line 197
    and-int/lit8 v1, v1, 0x4

    .line 198
    .line 199
    if-nez v1, :cond_4

    .line 200
    .line 201
    const-string v1, " flags"

    .line 202
    .line 203
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 204
    .line 205
    .line 206
    :cond_4
    iget-object v1, v10, Lrqh;->d:Ljava/lang/CharSequence;

    .line 207
    .line 208
    if-nez v1, :cond_5

    .line 209
    .line 210
    const-string v1, " originalText"

    .line 211
    .line 212
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 213
    .line 214
    .line 215
    :cond_5
    iget-object v1, v10, Lrqh;->e:Lwyx;

    .line 216
    .line 217
    if-nez v1, :cond_6

    .line 218
    .line 219
    const-string v1, " suggestions"

    .line 220
    .line 221
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 222
    .line 223
    .line 224
    :cond_6
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 225
    .line 226
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 227
    .line 228
    .line 229
    move-result-object v0

    .line 230
    const-string v2, "Missing required properties:"

    .line 231
    .line 232
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 233
    .line 234
    .line 235
    move-result-object v0

    .line 236
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 237
    .line 238
    .line 239
    throw v1

    .line 240
    :cond_7
    new-instance v1, Lica;

    .line 241
    .line 242
    const/16 v4, 0xf

    .line 243
    .line 244
    invoke-direct {v1, v4}, Lica;-><init>(I)V

    .line 245
    .line 246
    .line 247
    invoke-static {v3, v1}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 248
    .line 249
    .line 250
    :goto_1
    if-eqz v3, :cond_c

    .line 251
    .line 252
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 253
    .line 254
    .line 255
    move-result v1

    .line 256
    if-nez v1, :cond_c

    .line 257
    .line 258
    new-instance v1, Ljava/lang/StringBuilder;

    .line 259
    .line 260
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 261
    .line 262
    .line 263
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 264
    .line 265
    .line 266
    move-result-object v3

    .line 267
    move v4, v6

    .line 268
    :goto_2
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 269
    .line 270
    .line 271
    move-result v5

    .line 272
    if-eqz v5, :cond_a

    .line 273
    .line 274
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 275
    .line 276
    .line 277
    move-result-object v5

    .line 278
    check-cast v5, Lrqi;

    .line 279
    .line 280
    iget v7, v5, Lrqi;->c:I

    .line 281
    .line 282
    and-int/lit8 v7, v7, 0x2

    .line 283
    .line 284
    if-eqz v7, :cond_9

    .line 285
    .line 286
    iget-object v7, v5, Lrqi;->d:Lwyx;

    .line 287
    .line 288
    invoke-virtual {v7}, Lwyx;->isEmpty()Z

    .line 289
    .line 290
    .line 291
    move-result v8

    .line 292
    if-nez v8, :cond_9

    .line 293
    .line 294
    iget v8, v5, Lrqi;->a:I

    .line 295
    .line 296
    if-le v8, v4, :cond_8

    .line 297
    .line 298
    invoke-virtual {v1, v0, v4, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;II)Ljava/lang/StringBuilder;

    .line 299
    .line 300
    .line 301
    goto :goto_3

    .line 302
    :cond_8
    if-lt v8, v4, :cond_9

    .line 303
    .line 304
    :goto_3
    invoke-virtual {v7, v6}, Lwyx;->get(I)Ljava/lang/Object;

    .line 305
    .line 306
    .line 307
    move-result-object v4

    .line 308
    check-cast v4, Ljava/lang/String;

    .line 309
    .line 310
    invoke-virtual {v1, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 311
    .line 312
    .line 313
    iget v4, v5, Lrqi;->b:I

    .line 314
    .line 315
    :cond_9
    goto :goto_2

    .line 316
    :cond_a
    if-eqz v4, :cond_c

    .line 317
    .line 318
    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    .line 319
    .line 320
    .line 321
    move-result v2

    .line 322
    if-ge v4, v2, :cond_b

    .line 323
    .line 324
    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    .line 325
    .line 326
    .line 327
    move-result v2

    .line 328
    invoke-virtual {v1, v0, v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;II)Ljava/lang/StringBuilder;

    .line 329
    .line 330
    .line 331
    :cond_b
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 332
    .line 333
    .line 334
    move-result-object v2

    .line 335
    :cond_c
    return-object v2
.end method

.method private final an()V
    .locals 1

    .line 1
    iget-object p0, p0, Lhpn;->x:Lhem;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Lhem;->w()V

    .line 6
    .line 7
    .line 8
    :cond_0
    new-instance p0, Lhfo;

    .line 9
    .line 10
    const/16 v0, 0x9

    .line 11
    .line 12
    invoke-direct {p0, v0}, Lhfo;-><init>(I)V

    .line 13
    .line 14
    .line 15
    invoke-static {p0}, Lipw;->c(Ljava/util/function/Function;)V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method private final ao(Lpgb;Lpfx;)V
    .locals 0

    .line 1
    invoke-virtual {p1}, Lpgb;->name()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, p2}, Lhpn;->X(Lpfx;)Z

    .line 5
    .line 6
    .line 7
    move-result p1

    .line 8
    if-nez p1, :cond_1

    .line 9
    .line 10
    iget-object p1, p0, Lhpn;->z:Lycb;

    .line 11
    .line 12
    if-eqz p1, :cond_0

    .line 13
    .line 14
    invoke-interface {p1}, Lycb;->isDone()Z

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    if-eqz p1, :cond_1

    .line 19
    .line 20
    :cond_0
    invoke-direct {p0}, Lhpn;->an()V

    .line 21
    .line 22
    .line 23
    invoke-direct {p0, p2}, Lhpn;->ar(Lpfx;)V

    .line 24
    .line 25
    .line 26
    :cond_1
    return-void
.end method

.method private final ap()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lhpn;->m:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lhpn;->y:Lpgo;

    .line 6
    .line 7
    invoke-static {v0}, Lpgo;->j(Lpgo;)Lpgo;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {v0}, Lpgo;->m()Ljava/lang/CharSequence;

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lhpn;->x:Lhem;

    .line 15
    .line 16
    if-eqz p0, :cond_0

    .line 17
    .line 18
    invoke-interface {p0}, Lhem;->x()V

    .line 19
    .line 20
    .line 21
    :cond_0
    return-void
.end method

.method private final aq()V
    .locals 5

    .line 1
    iget-boolean v0, p0, Lhpn;->k:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-boolean v0, p0, Lhpn;->i:Z

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iget-boolean v0, p0, Lhpn;->j:Z

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    iget v0, p0, Lhpn;->l:I

    .line 14
    .line 15
    if-gtz v0, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    invoke-virtual {v0}, Loki;->l()Landroid/view/View;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    if-eqz v0, :cond_0

    .line 26
    .line 27
    invoke-virtual {v0}, Landroid/view/View;->getHeight()I

    .line 28
    .line 29
    .line 30
    move-result v1

    .line 31
    if-lez v1, :cond_0

    .line 32
    .line 33
    invoke-virtual {v0}, Landroid/view/View;->getHeight()I

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    iput v0, p0, Lhpn;->l:I

    .line 38
    .line 39
    sget-object v0, Lhpn;->a:Lxhg;

    .line 40
    .line 41
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    check-cast v0, Lxhd;

    .line 46
    .line 47
    const/16 v1, 0x6e9

    .line 48
    .line 49
    const-string v2, "JarvisExtension.java"

    .line 50
    .line 51
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/JarvisExtension"

    .line 52
    .line 53
    const-string v4, "maybeRecordPrimeKeyboardHeight"

    .line 54
    .line 55
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    check-cast v0, Lxhd;

    .line 60
    .line 61
    iget p0, p0, Lhpn;->l:I

    .line 62
    .line 63
    const-string v1, "Recorded primeKeyboardHeight=%d"

    .line 64
    .line 65
    invoke-interface {v0, v1, p0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 66
    .line 67
    .line 68
    :cond_0
    return-void
.end method

.method private final ar(Lpfx;)V
    .locals 5

    .line 1
    iget-object v0, p0, Lhpn;->h:Ljava/util/Set;

    .line 2
    .line 3
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    const/4 v2, 0x0

    .line 12
    :goto_0
    if-ge v2, v1, :cond_0

    .line 13
    .line 14
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v3

    .line 18
    check-cast v3, Lhwd;

    .line 19
    .line 20
    iget-boolean v4, p0, Lhpn;->m:Z

    .line 21
    .line 22
    invoke-interface {v3, p1, v4}, Lhwd;->o(Lpfx;Z)V

    .line 23
    .line 24
    .line 25
    add-int/lit8 v2, v2, 0x1

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    return-void
.end method

.method private static as(Z)V
    .locals 2

    .line 1
    new-instance v0, Lhpi;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, p0, v1}, Lhpi;-><init>(ZI)V

    .line 5
    .line 6
    .line 7
    invoke-static {v0}, Lipw;->c(Ljava/util/function/Function;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method private final at()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lhpn;->an()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    invoke-static {v0}, Lhpn;->as(Z)V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lhpn;->y:Lpgo;

    .line 10
    .line 11
    invoke-virtual {p0}, Lhpn;->L()V

    .line 12
    .line 13
    .line 14
    new-instance p0, Lhfo;

    .line 15
    .line 16
    const/16 v0, 0xa

    .line 17
    .line 18
    invoke-direct {p0, v0}, Lhfo;-><init>(I)V

    .line 19
    .line 20
    .line 21
    invoke-static {p0}, Lipw;->c(Ljava/util/function/Function;)V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method private static au(Lpfx;Lpfx;)Z
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p0, :cond_1

    .line 3
    .line 4
    if-eqz p1, :cond_1

    .line 5
    .line 6
    invoke-virtual {p0}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    invoke-static {v1, v2}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    const/4 v2, 0x1

    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    invoke-virtual {p0}, Lpfx;->e()I

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    invoke-virtual {p1}, Lpfx;->e()I

    .line 26
    .line 27
    .line 28
    move-result v3

    .line 29
    if-ne v1, v3, :cond_0

    .line 30
    .line 31
    invoke-virtual {p0}, Lpfx;->d()I

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    invoke-virtual {p1}, Lpfx;->d()I

    .line 36
    .line 37
    .line 38
    move-result v3

    .line 39
    if-ne v1, v3, :cond_0

    .line 40
    .line 41
    invoke-virtual {p0}, Lpfx;->c()I

    .line 42
    .line 43
    .line 44
    move-result v1

    .line 45
    if-ltz v1, :cond_1

    .line 46
    .line 47
    invoke-virtual {p1}, Lpfx;->c()I

    .line 48
    .line 49
    .line 50
    move-result v1

    .line 51
    if-ltz v1, :cond_1

    .line 52
    .line 53
    invoke-virtual {p0}, Lpfx;->c()I

    .line 54
    .line 55
    .line 56
    move-result p0

    .line 57
    invoke-virtual {p1}, Lpfx;->c()I

    .line 58
    .line 59
    .line 60
    move-result p1

    .line 61
    if-eq p0, p1, :cond_1

    .line 62
    .line 63
    :cond_0
    move v0, v2

    .line 64
    :cond_1
    return v0
.end method

.method private final av()Lpgo;
    .locals 2

    .line 1
    iget-object v0, p0, Lhpn;->x:Lhem;

    .line 2
    .line 3
    sget-object v1, Lpgo;->a:Lpgo;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-interface {v0}, Lhem;->B()Lpgo;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    :cond_0
    iget-boolean v0, p0, Lhpn;->v:Z

    .line 12
    .line 13
    if-nez v0, :cond_1

    .line 14
    .line 15
    iget-boolean v0, p0, Lhpn;->w:Z

    .line 16
    .line 17
    if-eqz v0, :cond_2

    .line 18
    .line 19
    :cond_1
    invoke-virtual {v1}, Lpgo;->p()Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-eqz v0, :cond_2

    .line 24
    .line 25
    const/4 v0, 0x0

    .line 26
    invoke-virtual {v1, v0, v0}, Lpgo;->k(II)Lpgo;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    :cond_2
    iget-object p0, p0, Lhpn;->f:Landroid/view/inputmethod/EditorInfo;

    .line 31
    .line 32
    invoke-static {v1, p0}, Lhpo;->b(Lpgo;Landroid/view/inputmethod/EditorInfo;)Lpgo;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    return-object p0
.end method


# virtual methods
.method public final A(ZZ)Lwrl;
    .locals 9

    .line 1
    iget-object v0, p0, Lhpn;->x:Lhem;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lhpn;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lxhd;

    .line 12
    .line 13
    const/16 p1, 0x583

    .line 14
    .line 15
    const-string p2, "JarvisExtension.java"

    .line 16
    .line 17
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/JarvisExtension"

    .line 18
    .line 19
    const-string v1, "getGenAiRequestTextAndSelectionState"

    .line 20
    .line 21
    invoke-interface {p0, v0, v1, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const-string p1, "genAiEditHandler is null"

    .line 28
    .line 29
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    sget-object p0, Lpgo;->a:Lpgo;

    .line 33
    .line 34
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    new-instance p2, Lwrl;

    .line 39
    .line 40
    invoke-direct {p2, p0, p1}, Lwrl;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    return-object p2

    .line 44
    :cond_0
    invoke-interface {v0, p2}, Lhem;->C(Z)Lpgo;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    iget v2, v1, Lpgo;->e:I

    .line 49
    .line 50
    iget v3, v1, Lpgo;->c:I

    .line 51
    .line 52
    add-int/2addr v3, v2

    .line 53
    iget v1, v1, Lpgo;->d:I

    .line 54
    .line 55
    add-int/2addr v2, v1

    .line 56
    new-instance v8, Lrcn;

    .line 57
    .line 58
    invoke-direct {v8, v3, v2}, Lrcn;-><init>(II)V

    .line 59
    .line 60
    .line 61
    invoke-virtual {p0}, Lhpn;->t()Landroid/content/Context;

    .line 62
    .line 63
    .line 64
    invoke-virtual {p0}, Lhpn;->Y()Z

    .line 65
    .line 66
    .line 67
    move-result v1

    .line 68
    invoke-static {v1}, Lhwk;->a(Z)Z

    .line 69
    .line 70
    .line 71
    move-result v1

    .line 72
    if-eqz v1, :cond_1

    .line 73
    .line 74
    sget-object v1, Lhwk;->p:Lomh;

    .line 75
    .line 76
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v1

    .line 80
    check-cast v1, Ljava/lang/Long;

    .line 81
    .line 82
    invoke-virtual {v1}, Ljava/lang/Long;->intValue()I

    .line 83
    .line 84
    .line 85
    move-result v1

    .line 86
    sget-object v2, Lhwk;->k:Lomh;

    .line 87
    .line 88
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v2

    .line 92
    check-cast v2, Ljava/lang/Boolean;

    .line 93
    .line 94
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 95
    .line 96
    .line 97
    move-result v2

    .line 98
    sget-object v3, Lhwk;->m:Lomh;

    .line 99
    .line 100
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v3

    .line 104
    check-cast v3, Ljava/lang/Boolean;

    .line 105
    .line 106
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 107
    .line 108
    .line 109
    move-result v3

    .line 110
    goto :goto_1

    .line 111
    :cond_1
    invoke-static {}, Losq;->c()Losq;

    .line 112
    .line 113
    .line 114
    move-result-object v1

    .line 115
    invoke-virtual {v1}, Losq;->l()I

    .line 116
    .line 117
    .line 118
    move-result v1

    .line 119
    const/4 v2, 0x1

    .line 120
    if-ne v1, v2, :cond_2

    .line 121
    .line 122
    sget-object v1, Lhwk;->n:Lomh;

    .line 123
    .line 124
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    move-result-object v1

    .line 128
    check-cast v1, Ljava/lang/Long;

    .line 129
    .line 130
    invoke-virtual {v1}, Ljava/lang/Long;->intValue()I

    .line 131
    .line 132
    .line 133
    move-result v1

    .line 134
    goto :goto_0

    .line 135
    :cond_2
    sget-object v1, Lhwk;->o:Lomh;

    .line 136
    .line 137
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 138
    .line 139
    .line 140
    move-result-object v1

    .line 141
    check-cast v1, Ljava/lang/Long;

    .line 142
    .line 143
    invoke-virtual {v1}, Ljava/lang/Long;->intValue()I

    .line 144
    .line 145
    .line 146
    move-result v1

    .line 147
    :goto_0
    sget-object v2, Lhwk;->k:Lomh;

    .line 148
    .line 149
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object v2

    .line 153
    check-cast v2, Ljava/lang/Boolean;

    .line 154
    .line 155
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 156
    .line 157
    .line 158
    move-result v2

    .line 159
    sget-object v3, Lhwk;->m:Lomh;

    .line 160
    .line 161
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 162
    .line 163
    .line 164
    move-result-object v3

    .line 165
    check-cast v3, Ljava/lang/Boolean;

    .line 166
    .line 167
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 168
    .line 169
    .line 170
    move-result v3

    .line 171
    :goto_1
    move v7, v1

    .line 172
    move v5, v2

    .line 173
    move v6, v3

    .line 174
    iget-object v1, p0, Lhpn;->f:Landroid/view/inputmethod/EditorInfo;

    .line 175
    .line 176
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 177
    .line 178
    .line 179
    move-result-object v4

    .line 180
    move v2, p1

    .line 181
    move v3, p2

    .line 182
    invoke-static/range {v0 .. v7}, Lhpd;->b(Lhem;Landroid/view/inputmethod/EditorInfo;ZZLj$/util/Optional;ZZI)Lpgo;

    .line 183
    .line 184
    .line 185
    move-result-object p0

    .line 186
    invoke-static {v8}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 187
    .line 188
    .line 189
    move-result-object p1

    .line 190
    new-instance p2, Lwrl;

    .line 191
    .line 192
    invoke-direct {p2, p0, p1}, Lwrl;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 193
    .line 194
    .line 195
    return-object p2
.end method

.method public final B(Lrco;Lovu;Lote;)Lycb;
    .locals 3

    .line 1
    iget-object v0, p0, Lhpn;->t:Lhzh;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 6
    .line 7
    const-string p1, "JarvisPromptHandler is not initialized"

    .line 8
    .line 9
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    sget-object v1, Lxed;->a:Lwyx;

    .line 18
    .line 19
    invoke-virtual {v0, p1, v1, p3}, Lhzh;->i(Lrco;Lwyx;Lote;)Lycb;

    .line 20
    .line 21
    .line 22
    move-result-object p3

    .line 23
    new-instance v0, Lfnv;

    .line 24
    .line 25
    const/16 v1, 0x8

    .line 26
    .line 27
    const/4 v2, 0x0

    .line 28
    invoke-direct {v0, p2, p1, v1, v2}, Lfnv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 29
    .line 30
    .line 31
    iget-object p0, p0, Lhpn;->C:Lycf;

    .line 32
    .line 33
    invoke-static {p3, v0, p0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    :goto_0
    return-object p0
.end method

.method public final C(Lrco;)Lycb;
    .locals 14

    .line 1
    iget-boolean v0, p0, Lhpn;->v:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    iget-object v0, p1, Lrco;->c:Lpgo;

    .line 8
    .line 9
    invoke-virtual {v0}, Lpgo;->p()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-direct {p0}, Lhpn;->ap()V

    .line 16
    .line 17
    .line 18
    :cond_0
    const/4 v0, 0x1

    .line 19
    invoke-virtual {p0, v0}, Lhpn;->x(Z)Lpgo;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    if-eqz v1, :cond_1

    .line 24
    .line 25
    invoke-virtual {v1}, Lpgo;->q()Z

    .line 26
    .line 27
    .line 28
    move-result v2

    .line 29
    if-eqz v2, :cond_2

    .line 30
    .line 31
    :cond_1
    if-eqz p1, :cond_2

    .line 32
    .line 33
    iget-object v1, p1, Lrco;->c:Lpgo;

    .line 34
    .line 35
    :cond_2
    iget-object v2, p0, Lhpn;->z:Lycb;

    .line 36
    .line 37
    const/4 v3, 0x0

    .line 38
    if-eqz v2, :cond_4

    .line 39
    .line 40
    iget-object v4, p0, Lhpn;->y:Lpgo;

    .line 41
    .line 42
    invoke-static {v4, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    move-result v4

    .line 46
    if-nez v4, :cond_8

    .line 47
    .line 48
    if-eqz p1, :cond_3

    .line 49
    .line 50
    iget-object v4, p0, Lhpn;->y:Lpgo;

    .line 51
    .line 52
    iget-object v5, p1, Lrco;->c:Lpgo;

    .line 53
    .line 54
    invoke-static {v4, v5}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    move-result v4

    .line 58
    if-nez v4, :cond_8

    .line 59
    .line 60
    :cond_3
    invoke-interface {v2, v3}, Lycb;->cancel(Z)Z

    .line 61
    .line 62
    .line 63
    :cond_4
    invoke-direct {p0}, Lhpn;->an()V

    .line 64
    .line 65
    .line 66
    iput-object v1, p0, Lhpn;->y:Lpgo;

    .line 67
    .line 68
    if-eqz v1, :cond_7

    .line 69
    .line 70
    invoke-virtual {v1}, Lpgo;->q()Z

    .line 71
    .line 72
    .line 73
    move-result v2

    .line 74
    if-nez v2, :cond_7

    .line 75
    .line 76
    invoke-static {p1}, Lrco;->w(Lrco;)Lxtw;

    .line 77
    .line 78
    .line 79
    move-result-object v2

    .line 80
    invoke-static {p1}, Lrco;->u(Lrco;)Lrmc;

    .line 81
    .line 82
    .line 83
    move-result-object v4

    .line 84
    if-nez v4, :cond_5

    .line 85
    .line 86
    iget-object v5, p0, Lhpn;->t:Lhzh;

    .line 87
    .line 88
    if-eqz v5, :cond_5

    .line 89
    .line 90
    invoke-virtual {v5}, Lhzh;->c()Lrco;

    .line 91
    .line 92
    .line 93
    move-result-object v4

    .line 94
    invoke-static {v4}, Lrco;->u(Lrco;)Lrmc;

    .line 95
    .line 96
    .line 97
    move-result-object v4

    .line 98
    :cond_5
    move-object v11, v4

    .line 99
    invoke-virtual {p0, v11}, Lhpn;->W(Lrmc;)V

    .line 100
    .line 101
    .line 102
    iget-object v13, p0, Lhpn;->y:Lpgo;

    .line 103
    .line 104
    invoke-static {}, Lgqi;->u()Lyxf;

    .line 105
    .line 106
    .line 107
    move-result-object v10

    .line 108
    sget-object v4, Lhpn;->a:Lxhg;

    .line 109
    .line 110
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 111
    .line 112
    .line 113
    move-result-object v4

    .line 114
    check-cast v4, Lxhd;

    .line 115
    .line 116
    const/16 v5, 0x288

    .line 117
    .line 118
    const-string v6, "JarvisExtension.java"

    .line 119
    .line 120
    const-string v7, "com/google/android/apps/inputmethod/libs/jarvis/JarvisExtension"

    .line 121
    .line 122
    const-string v8, "getGenAiResponseForProofread"

    .line 123
    .line 124
    invoke-interface {v4, v7, v8, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 125
    .line 126
    .line 127
    move-result-object v4

    .line 128
    check-cast v4, Lxhd;

    .line 129
    .line 130
    invoke-virtual {v10}, Lyxf;->name()Ljava/lang/String;

    .line 131
    .line 132
    .line 133
    move-result-object v5

    .line 134
    const-string v6, "Determined input modality for proofread: %s"

    .line 135
    .line 136
    invoke-interface {v4, v6, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 137
    .line 138
    .line 139
    invoke-direct {p0, v13, p1}, Lhpn;->am(Lpgo;Lrco;)Ljava/lang/String;

    .line 140
    .line 141
    .line 142
    move-result-object v7

    .line 143
    iget-object v4, p0, Lhpn;->d:Lotf;

    .line 144
    .line 145
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 146
    .line 147
    .line 148
    move-result-object v5

    .line 149
    invoke-virtual {v13}, Lpgo;->toString()Ljava/lang/String;

    .line 150
    .line 151
    .line 152
    move-result-object v6

    .line 153
    iget-object v8, p0, Lhpn;->f:Landroid/view/inputmethod/EditorInfo;

    .line 154
    .line 155
    iget-object v9, p0, Lhpn;->K:Lskw;

    .line 156
    .line 157
    const/4 v12, 0x0

    .line 158
    invoke-interface/range {v4 .. v12}, Lotf;->e(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;Lskw;Lyxf;Lrmc;Lote;)Lycb;

    .line 159
    .line 160
    .line 161
    move-result-object v4

    .line 162
    new-instance v5, Lgsh;

    .line 163
    .line 164
    const/16 v6, 0x14

    .line 165
    .line 166
    invoke-direct {v5, v6}, Lgsh;-><init>(I)V

    .line 167
    .line 168
    .line 169
    iget-object v6, p0, Lhpn;->C:Lycf;

    .line 170
    .line 171
    invoke-static {v4, v5, v6}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 172
    .line 173
    .line 174
    move-result-object v4

    .line 175
    iput-object v4, p0, Lhpn;->z:Lycb;

    .line 176
    .line 177
    invoke-static {v7}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 178
    .line 179
    .line 180
    move-result v5

    .line 181
    xor-int/2addr v5, v0

    .line 182
    invoke-direct {p0}, Lhpn;->av()Lpgo;

    .line 183
    .line 184
    .line 185
    move-result-object v6

    .line 186
    iget-object v7, p0, Lhpn;->e:Lqhw;

    .line 187
    .line 188
    sget-object v8, Lhxj;->i:Lhxj;

    .line 189
    .line 190
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 191
    .line 192
    .line 193
    move-result-object v5

    .line 194
    invoke-virtual {v1}, Lpgo;->p()Z

    .line 195
    .line 196
    .line 197
    move-result v1

    .line 198
    if-eqz v1, :cond_6

    .line 199
    .line 200
    invoke-virtual {v6}, Lpgo;->e()I

    .line 201
    .line 202
    .line 203
    move-result v1

    .line 204
    invoke-virtual {v13}, Lpgo;->e()I

    .line 205
    .line 206
    .line 207
    move-result v9

    .line 208
    if-eq v1, v9, :cond_6

    .line 209
    .line 210
    move v1, v0

    .line 211
    goto :goto_0

    .line 212
    :cond_6
    move v1, v3

    .line 213
    :goto_0
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 214
    .line 215
    .line 216
    move-result-object v1

    .line 217
    const/4 v9, 0x6

    .line 218
    new-array v9, v9, [Ljava/lang/Object;

    .line 219
    .line 220
    const/4 v11, 0x4

    .line 221
    aput-object v1, v9, v11

    .line 222
    .line 223
    iget-object v1, v6, Lpgo;->b:Ljava/lang/CharSequence;

    .line 224
    .line 225
    invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 226
    .line 227
    .line 228
    move-result-object v1

    .line 229
    aput-object p1, v9, v3

    .line 230
    .line 231
    sget-object p1, Lovu;->e:Lovu;

    .line 232
    .line 233
    aput-object p1, v9, v0

    .line 234
    .line 235
    const/4 p1, 0x2

    .line 236
    aput-object v10, v9, p1

    .line 237
    .line 238
    const/4 p1, 0x3

    .line 239
    aput-object v5, v9, p1

    .line 240
    .line 241
    const/4 p1, 0x5

    .line 242
    aput-object v1, v9, p1

    .line 243
    .line 244
    invoke-interface {v7, v8, v9}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 245
    .line 246
    .line 247
    new-instance p1, Lfkj;

    .line 248
    .line 249
    const/16 v0, 0xa

    .line 250
    .line 251
    invoke-direct {p1, p0, v2, v0}, Lfkj;-><init>(Lhpn;Lxtw;I)V

    .line 252
    .line 253
    .line 254
    sget-object p0, Lyav;->a:Lyav;

    .line 255
    .line 256
    invoke-static {v4, p1, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 257
    .line 258
    .line 259
    move-object v2, v4

    .line 260
    goto :goto_1

    .line 261
    :cond_7
    sget-object p0, Lxed;->a:Lwyx;

    .line 262
    .line 263
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 264
    .line 265
    .line 266
    move-result-object v2

    .line 267
    :cond_8
    :goto_1
    return-object v2
.end method

.method public final D(Lovu;Lrco;Lote;)Lycb;
    .locals 19

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    move-object/from16 v0, p2

    .line 6
    .line 7
    sget-object v3, Lovu;->a:Lovu;

    .line 8
    .line 9
    const/4 v4, 0x0

    .line 10
    const/4 v5, 0x1

    .line 11
    if-ne v2, v3, :cond_0

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    iget-object v3, v0, Lrco;->e:Lj$/util/Optional;

    .line 16
    .line 17
    invoke-virtual {v3}, Lj$/util/Optional;->isPresent()Z

    .line 18
    .line 19
    .line 20
    move-result v3

    .line 21
    if-eqz v3, :cond_0

    .line 22
    .line 23
    move v3, v5

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    move v3, v4

    .line 26
    :goto_0
    iget-boolean v6, v1, Lhpn;->g:Z

    .line 27
    .line 28
    if-nez v6, :cond_1

    .line 29
    .line 30
    invoke-direct {v1}, Lhpn;->an()V

    .line 31
    .line 32
    .line 33
    :cond_1
    if-eqz v3, :cond_2

    .line 34
    .line 35
    iget-object v6, v0, Lrco;->c:Lpgo;

    .line 36
    .line 37
    iput-object v6, v1, Lhpn;->y:Lpgo;

    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_2
    iget-boolean v6, v1, Lhpn;->g:Z

    .line 41
    .line 42
    if-nez v6, :cond_3

    .line 43
    .line 44
    if-eqz v0, :cond_3

    .line 45
    .line 46
    iget-object v6, v0, Lrco;->c:Lpgo;

    .line 47
    .line 48
    invoke-virtual {v6}, Lpgo;->q()Z

    .line 49
    .line 50
    .line 51
    move-result v7

    .line 52
    if-eqz v7, :cond_4

    .line 53
    .line 54
    :cond_3
    invoke-virtual {v1, v5}, Lhpn;->x(Z)Lpgo;

    .line 55
    .line 56
    .line 57
    move-result-object v6

    .line 58
    :cond_4
    iput-object v6, v1, Lhpn;->y:Lpgo;

    .line 59
    .line 60
    if-eqz v6, :cond_5

    .line 61
    .line 62
    invoke-virtual {v6}, Lpgo;->q()Z

    .line 63
    .line 64
    .line 65
    move-result v6

    .line 66
    if-eqz v6, :cond_6

    .line 67
    .line 68
    :cond_5
    if-eqz v0, :cond_6

    .line 69
    .line 70
    iget-object v6, v0, Lrco;->c:Lpgo;

    .line 71
    .line 72
    iput-object v6, v1, Lhpn;->y:Lpgo;

    .line 73
    .line 74
    :cond_6
    iget-object v6, v1, Lhpn;->y:Lpgo;

    .line 75
    .line 76
    if-eqz v6, :cond_1a

    .line 77
    .line 78
    invoke-virtual {v6}, Lpgo;->q()Z

    .line 79
    .line 80
    .line 81
    move-result v6

    .line 82
    if-nez v6, :cond_1a

    .line 83
    .line 84
    :goto_1
    iget-boolean v6, v1, Lhpn;->v:Z

    .line 85
    .line 86
    if-eqz v6, :cond_7

    .line 87
    .line 88
    iget-object v6, v1, Lhpn;->y:Lpgo;

    .line 89
    .line 90
    invoke-virtual {v6}, Lpgo;->p()Z

    .line 91
    .line 92
    .line 93
    move-result v6

    .line 94
    if-eqz v6, :cond_7

    .line 95
    .line 96
    invoke-direct {v1}, Lhpn;->ap()V

    .line 97
    .line 98
    .line 99
    :cond_7
    iget-object v6, v1, Lhpn;->y:Lpgo;

    .line 100
    .line 101
    invoke-static {}, Lgqi;->u()Lyxf;

    .line 102
    .line 103
    .line 104
    move-result-object v13

    .line 105
    invoke-virtual {v13}, Lyxf;->name()Ljava/lang/String;

    .line 106
    .line 107
    .line 108
    if-nez v3, :cond_8

    .line 109
    .line 110
    iget-boolean v7, v1, Lhpn;->g:Z

    .line 111
    .line 112
    if-eqz v7, :cond_8

    .line 113
    .line 114
    invoke-direct {v1}, Lhpn;->av()Lpgo;

    .line 115
    .line 116
    .line 117
    move-result-object v7

    .line 118
    goto :goto_2

    .line 119
    :cond_8
    move-object v7, v6

    .line 120
    :goto_2
    invoke-virtual {v7}, Lpgo;->q()Z

    .line 121
    .line 122
    .line 123
    move-result v8

    .line 124
    if-ne v5, v8, :cond_9

    .line 125
    .line 126
    move-object v7, v6

    .line 127
    :cond_9
    invoke-direct {v1, v6, v0}, Lhpn;->am(Lpgo;Lrco;)Ljava/lang/String;

    .line 128
    .line 129
    .line 130
    move-result-object v10

    .line 131
    sget-object v8, Lovu;->b:Lovu;

    .line 132
    .line 133
    if-eq v2, v8, :cond_c

    .line 134
    .line 135
    sget-object v12, Lovu;->c:Lovu;

    .line 136
    .line 137
    if-eq v2, v12, :cond_c

    .line 138
    .line 139
    sget-object v12, Lovu;->d:Lovu;

    .line 140
    .line 141
    if-eq v2, v12, :cond_c

    .line 142
    .line 143
    iget-object v12, v1, Lhpn;->e:Lqhw;

    .line 144
    .line 145
    sget-object v14, Lhxj;->i:Lhxj;

    .line 146
    .line 147
    invoke-static {v10}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 148
    .line 149
    .line 150
    move-result v15

    .line 151
    xor-int/2addr v15, v5

    .line 152
    invoke-static {v15}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 153
    .line 154
    .line 155
    move-result-object v15

    .line 156
    invoke-virtual {v6}, Lpgo;->p()Z

    .line 157
    .line 158
    .line 159
    move-result v16

    .line 160
    if-eqz v16, :cond_a

    .line 161
    .line 162
    const/16 v16, 0x3

    .line 163
    .line 164
    invoke-virtual {v7}, Lpgo;->e()I

    .line 165
    .line 166
    .line 167
    move-result v9

    .line 168
    const/16 v17, 0x2

    .line 169
    .line 170
    invoke-virtual {v6}, Lpgo;->e()I

    .line 171
    .line 172
    .line 173
    move-result v11

    .line 174
    if-eq v9, v11, :cond_b

    .line 175
    .line 176
    move v9, v5

    .line 177
    goto :goto_3

    .line 178
    :cond_a
    const/16 v16, 0x3

    .line 179
    .line 180
    const/16 v17, 0x2

    .line 181
    .line 182
    :cond_b
    move v9, v4

    .line 183
    :goto_3
    invoke-static {v9}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 184
    .line 185
    .line 186
    move-result-object v9

    .line 187
    const/4 v11, 0x6

    .line 188
    new-array v11, v11, [Ljava/lang/Object;

    .line 189
    .line 190
    const/16 v18, 0x4

    .line 191
    .line 192
    aput-object v9, v11, v18

    .line 193
    .line 194
    iget-object v9, v7, Lpgo;->b:Ljava/lang/CharSequence;

    .line 195
    .line 196
    invoke-interface {v9}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 197
    .line 198
    .line 199
    move-result-object v9

    .line 200
    aput-object v0, v11, v4

    .line 201
    .line 202
    aput-object v2, v11, v5

    .line 203
    .line 204
    aput-object v13, v11, v17

    .line 205
    .line 206
    aput-object v15, v11, v16

    .line 207
    .line 208
    const/4 v15, 0x5

    .line 209
    aput-object v9, v11, v15

    .line 210
    .line 211
    invoke-interface {v12, v14, v11}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 212
    .line 213
    .line 214
    goto :goto_4

    .line 215
    :cond_c
    const/16 v16, 0x3

    .line 216
    .line 217
    const/16 v17, 0x2

    .line 218
    .line 219
    :goto_4
    iget-object v9, v1, Lhpn;->J:Lqzm;

    .line 220
    .line 221
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 222
    .line 223
    .line 224
    move-result-object v11

    .line 225
    invoke-virtual {v11}, Lj$/time/Instant;->toEpochMilli()J

    .line 226
    .line 227
    .line 228
    move-result-wide v11

    .line 229
    invoke-static {v11, v12}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 230
    .line 231
    .line 232
    move-result-object v11

    .line 233
    const-string v12, "jarvis_jarvis_writing_tools_last_used_timestamp"

    .line 234
    .line 235
    invoke-virtual {v9, v12, v11}, Lqzm;->U(Ljava/lang/String;Ljava/lang/Object;)V

    .line 236
    .line 237
    .line 238
    const-string v11, "jarvis_writing_tools_used_count"

    .line 239
    .line 240
    invoke-virtual {v9, v11, v4}, Lcgm;->b(Ljava/lang/String;I)I

    .line 241
    .line 242
    .line 243
    move-result v12

    .line 244
    add-int/2addr v12, v5

    .line 245
    invoke-virtual {v9, v11, v12}, Lcgm;->g(Ljava/lang/String;I)V

    .line 246
    .line 247
    .line 248
    sget-object v11, Lrbw;->c:Lomh;

    .line 249
    .line 250
    invoke-interface {v11}, Lomh;->g()Ljava/lang/Object;

    .line 251
    .line 252
    .line 253
    move-result-object v11

    .line 254
    check-cast v11, Ljava/lang/Boolean;

    .line 255
    .line 256
    invoke-virtual {v11}, Ljava/lang/Boolean;->booleanValue()Z

    .line 257
    .line 258
    .line 259
    move-result v11

    .line 260
    const-string v12, "JarvisExtension.java"

    .line 261
    .line 262
    const-string v14, "com/google/android/apps/inputmethod/libs/jarvis/JarvisExtension"

    .line 263
    .line 264
    if-eqz v11, :cond_d

    .line 265
    .line 266
    const v11, 0x7f140ab4

    .line 267
    .line 268
    .line 269
    invoke-virtual {v9, v11, v5}, Lcgm;->x(IZ)Z

    .line 270
    .line 271
    .line 272
    move-result v15

    .line 273
    if-nez v15, :cond_d

    .line 274
    .line 275
    const-string v15, "has_user_updated_jarvis_access_point_cooperative_mode_preference"

    .line 276
    .line 277
    invoke-virtual {v9, v15, v4, v4}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 278
    .line 279
    .line 280
    move-result v4

    .line 281
    if-nez v4, :cond_d

    .line 282
    .line 283
    sget-object v4, Lhpn;->a:Lxhg;

    .line 284
    .line 285
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 286
    .line 287
    .line 288
    move-result-object v4

    .line 289
    check-cast v4, Lxhd;

    .line 290
    .line 291
    const-string v15, "maybeEnableCooperativeMode"

    .line 292
    .line 293
    const/16 v5, 0x3a3

    .line 294
    .line 295
    invoke-interface {v4, v14, v15, v5, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 296
    .line 297
    .line 298
    move-result-object v4

    .line 299
    check-cast v4, Lxhd;

    .line 300
    .line 301
    const-string v5, "Auto enable cooperative mode preference as writing tools is used"

    .line 302
    .line 303
    invoke-interface {v4, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 304
    .line 305
    .line 306
    const/4 v4, 0x1

    .line 307
    invoke-virtual {v9, v11, v4}, Lcgm;->q(IZ)V

    .line 308
    .line 309
    .line 310
    :cond_d
    if-eqz v3, :cond_f

    .line 311
    .line 312
    iget-object v3, v1, Lhpn;->t:Lhzh;

    .line 313
    .line 314
    if-eqz v3, :cond_e

    .line 315
    .line 316
    invoke-virtual {v6}, Lpgo;->toString()Ljava/lang/String;

    .line 317
    .line 318
    .line 319
    move-result-object v4

    .line 320
    invoke-virtual {v3, v4}, Lhzh;->m(Ljava/lang/String;)Ljava/lang/String;

    .line 321
    .line 322
    .line 323
    :cond_e
    move-object/from16 v15, p3

    .line 324
    .line 325
    invoke-virtual {v1, v0, v2, v15}, Lhpn;->B(Lrco;Lovu;Lote;)Lycb;

    .line 326
    .line 327
    .line 328
    move-result-object v2

    .line 329
    invoke-virtual {v1, v0}, Lhpn;->V(Lrco;)V

    .line 330
    .line 331
    .line 332
    return-object v2

    .line 333
    :cond_f
    move-object/from16 v15, p3

    .line 334
    .line 335
    invoke-static {v0}, Lrco;->u(Lrco;)Lrmc;

    .line 336
    .line 337
    .line 338
    move-result-object v3

    .line 339
    if-nez v3, :cond_10

    .line 340
    .line 341
    iget-object v4, v1, Lhpn;->t:Lhzh;

    .line 342
    .line 343
    if-eqz v4, :cond_10

    .line 344
    .line 345
    invoke-virtual {v4}, Lhzh;->c()Lrco;

    .line 346
    .line 347
    .line 348
    move-result-object v3

    .line 349
    invoke-static {v3}, Lrco;->u(Lrco;)Lrmc;

    .line 350
    .line 351
    .line 352
    move-result-object v3

    .line 353
    :cond_10
    sget-object v4, Lovu;->e:Lovu;

    .line 354
    .line 355
    invoke-virtual {v2, v4}, Lovu;->equals(Ljava/lang/Object;)Z

    .line 356
    .line 357
    .line 358
    move-result v4

    .line 359
    if-eqz v4, :cond_11

    .line 360
    .line 361
    iget-object v7, v1, Lhpn;->d:Lotf;

    .line 362
    .line 363
    invoke-virtual {v1}, Lojv;->af()Landroid/content/Context;

    .line 364
    .line 365
    .line 366
    move-result-object v8

    .line 367
    invoke-virtual {v6}, Lpgo;->toString()Ljava/lang/String;

    .line 368
    .line 369
    .line 370
    move-result-object v9

    .line 371
    iget-object v11, v1, Lhpn;->f:Landroid/view/inputmethod/EditorInfo;

    .line 372
    .line 373
    iget-object v12, v1, Lhpn;->K:Lskw;

    .line 374
    .line 375
    move-object v14, v3

    .line 376
    invoke-interface/range {v7 .. v15}, Lotf;->e(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;Lskw;Lyxf;Lrmc;Lote;)Lycb;

    .line 377
    .line 378
    .line 379
    move-result-object v0

    .line 380
    goto/16 :goto_5

    .line 381
    .line 382
    :cond_11
    move-object v4, v10

    .line 383
    sget-object v5, Lovu;->l:Lovu;

    .line 384
    .line 385
    invoke-virtual {v2, v5}, Lovu;->equals(Ljava/lang/Object;)Z

    .line 386
    .line 387
    .line 388
    move-result v5

    .line 389
    if-eqz v5, :cond_14

    .line 390
    .line 391
    invoke-virtual {v6}, Lpgo;->toString()Ljava/lang/String;

    .line 392
    .line 393
    .line 394
    sget-object v0, Lojo;->b:Lwyx;

    .line 395
    .line 396
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 397
    .line 398
    .line 399
    move-result v2

    .line 400
    if-nez v2, :cond_12

    .line 401
    .line 402
    iget-object v2, v1, Lhpn;->f:Landroid/view/inputmethod/EditorInfo;

    .line 403
    .line 404
    invoke-static {v2, v0}, Lodi;->s(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Iterable;)Z

    .line 405
    .line 406
    .line 407
    move-result v0

    .line 408
    if-nez v0, :cond_12

    .line 409
    .line 410
    sget-object v0, Lxed;->a:Lwyx;

    .line 411
    .line 412
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 413
    .line 414
    .line 415
    move-result-object v2

    .line 416
    return-object v2

    .line 417
    :cond_12
    invoke-direct {v1}, Lhpn;->ae()Lgqo;

    .line 418
    .line 419
    .line 420
    move-result-object v0

    .line 421
    if-nez v0, :cond_13

    .line 422
    .line 423
    sget-object v0, Lhpn;->a:Lxhg;

    .line 424
    .line 425
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 426
    .line 427
    .line 428
    move-result-object v0

    .line 429
    check-cast v0, Lxhd;

    .line 430
    .line 431
    const-string v1, "generateGenAiImageResponse"

    .line 432
    .line 433
    const/16 v2, 0x383

    .line 434
    .line 435
    invoke-interface {v0, v14, v1, v2, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 436
    .line 437
    .line 438
    move-result-object v0

    .line 439
    check-cast v0, Lxhd;

    .line 440
    .line 441
    const-string v1, "Module is null while requiring to fetch images"

    .line 442
    .line 443
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 444
    .line 445
    .line 446
    sget-object v0, Lxed;->a:Lwyx;

    .line 447
    .line 448
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 449
    .line 450
    .line 451
    move-result-object v2

    .line 452
    return-object v2

    .line 453
    :cond_13
    invoke-interface {v0}, Lgqo;->a()Lorm;

    .line 454
    .line 455
    .line 456
    move-result-object v0

    .line 457
    new-instance v2, Lhyt;

    .line 458
    .line 459
    const/4 v4, 0x1

    .line 460
    invoke-direct {v2, v4}, Lhyt;-><init>(I)V

    .line 461
    .line 462
    .line 463
    iget-object v1, v1, Lhpn;->C:Lycf;

    .line 464
    .line 465
    invoke-virtual {v0, v2, v1}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 466
    .line 467
    .line 468
    move-result-object v2

    .line 469
    return-object v2

    .line 470
    :cond_14
    if-eq v2, v8, :cond_15

    .line 471
    .line 472
    sget-object v5, Lovu;->c:Lovu;

    .line 473
    .line 474
    if-eq v2, v5, :cond_15

    .line 475
    .line 476
    sget-object v5, Lovu;->d:Lovu;

    .line 477
    .line 478
    if-eq v2, v5, :cond_15

    .line 479
    .line 480
    iget-object v7, v1, Lhpn;->d:Lotf;

    .line 481
    .line 482
    invoke-virtual {v6}, Lpgo;->toString()Ljava/lang/String;

    .line 483
    .line 484
    .line 485
    move-result-object v8

    .line 486
    invoke-static {v2}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 487
    .line 488
    .line 489
    move-result-object v9

    .line 490
    iget-object v10, v1, Lhpn;->f:Landroid/view/inputmethod/EditorInfo;

    .line 491
    .line 492
    invoke-virtual {v1}, Lojv;->af()Landroid/content/Context;

    .line 493
    .line 494
    .line 495
    move-result-object v12

    .line 496
    move-object/from16 v14, p3

    .line 497
    .line 498
    move-object v11, v13

    .line 499
    move-object v13, v3

    .line 500
    invoke-interface/range {v7 .. v14}, Lotf;->f(Ljava/lang/String;Lwyx;Landroid/view/inputmethod/EditorInfo;Lyxf;Landroid/content/Context;Lrmc;Lote;)Lycb;

    .line 501
    .line 502
    .line 503
    move-result-object v0

    .line 504
    :goto_5
    new-instance v3, Lhph;

    .line 505
    .line 506
    invoke-direct {v3, v1, v2, v6}, Lhph;-><init>(Lhpn;Lovu;Lpgo;)V

    .line 507
    .line 508
    .line 509
    iget-object v1, v1, Lhpn;->C:Lycf;

    .line 510
    .line 511
    invoke-static {v0, v3, v1}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 512
    .line 513
    .line 514
    move-result-object v2

    .line 515
    return-object v2

    .line 516
    :cond_15
    invoke-virtual {v1}, Lojv;->af()Landroid/content/Context;

    .line 517
    .line 518
    .line 519
    move-result-object v3

    .line 520
    if-nez v0, :cond_16

    .line 521
    .line 522
    invoke-static {}, Lrco;->a()Lrcm;

    .line 523
    .line 524
    .line 525
    move-result-object v0

    .line 526
    invoke-virtual {v0}, Lrcm;->a()Lrco;

    .line 527
    .line 528
    .line 529
    move-result-object v0

    .line 530
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 531
    .line 532
    .line 533
    move-result-object v0

    .line 534
    goto :goto_7

    .line 535
    :cond_16
    invoke-static {v0}, Lrco;->r(Lrco;)Lrcm;

    .line 536
    .line 537
    .line 538
    move-result-object v5

    .line 539
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 540
    .line 541
    .line 542
    move-result-object v8

    .line 543
    invoke-virtual {v5, v8}, Lrcm;->j(Lj$/util/Optional;)V

    .line 544
    .line 545
    .line 546
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 547
    .line 548
    .line 549
    move-result-object v8

    .line 550
    invoke-virtual {v5, v8}, Lrcm;->d(Lj$/util/Optional;)V

    .line 551
    .line 552
    .line 553
    invoke-virtual {v5}, Lrcm;->a()Lrco;

    .line 554
    .line 555
    .line 556
    move-result-object v5

    .line 557
    invoke-virtual {v2}, Lovu;->ordinal()I

    .line 558
    .line 559
    .line 560
    move-result v8

    .line 561
    const/4 v9, 0x1

    .line 562
    if-eq v8, v9, :cond_19

    .line 563
    .line 564
    move/from16 v9, v17

    .line 565
    .line 566
    if-eq v8, v9, :cond_18

    .line 567
    .line 568
    move/from16 v9, v16

    .line 569
    .line 570
    if-eq v8, v9, :cond_17

    .line 571
    .line 572
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 573
    .line 574
    .line 575
    move-result-object v0

    .line 576
    goto :goto_6

    .line 577
    :cond_17
    invoke-static {v3, v5}, Lhqm;->b(Landroid/content/Context;Lrco;)Lycb;

    .line 578
    .line 579
    .line 580
    move-result-object v0

    .line 581
    goto :goto_6

    .line 582
    :cond_18
    new-instance v0, Lffi;

    .line 583
    .line 584
    const/16 v8, 0xc

    .line 585
    .line 586
    const/4 v9, 0x0

    .line 587
    invoke-direct {v0, v3, v5, v8, v9}, Lffi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 588
    .line 589
    .line 590
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 591
    .line 592
    .line 593
    move-result-object v3

    .line 594
    iget-object v3, v3, Lnqa;->c:Lycf;

    .line 595
    .line 596
    invoke-static {v0, v3}, Lxku;->am(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 597
    .line 598
    .line 599
    move-result-object v0

    .line 600
    goto :goto_6

    .line 601
    :cond_19
    invoke-static {v5}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 602
    .line 603
    .line 604
    move-result-object v0

    .line 605
    :goto_6
    new-instance v3, Lgtn;

    .line 606
    .line 607
    const/16 v5, 0x8

    .line 608
    .line 609
    invoke-direct {v3, v2, v5}, Lgtn;-><init>(Ljava/lang/Object;I)V

    .line 610
    .line 611
    .line 612
    sget-object v5, Lyav;->a:Lyav;

    .line 613
    .line 614
    invoke-static {v0, v3, v5}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 615
    .line 616
    .line 617
    move-result-object v0

    .line 618
    :goto_7
    move-object v9, v0

    .line 619
    new-instance v0, Liwh;

    .line 620
    .line 621
    const/4 v8, 0x1

    .line 622
    move-object v5, v6

    .line 623
    move-object v6, v7

    .line 624
    move-object v3, v13

    .line 625
    move-object/from16 v7, p3

    .line 626
    .line 627
    invoke-direct/range {v0 .. v8}, Liwh;-><init>(Lhpn;Lovu;Lyxf;Ljava/lang/String;Lpgo;Lpgo;Lote;I)V

    .line 628
    .line 629
    .line 630
    iget-object v1, v1, Lhpn;->C:Lycf;

    .line 631
    .line 632
    invoke-static {v9, v0, v1}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 633
    .line 634
    .line 635
    move-result-object v2

    .line 636
    goto :goto_8

    .line 637
    :cond_1a
    sget-object v0, Lxed;->a:Lwyx;

    .line 638
    .line 639
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 640
    .line 641
    .line 642
    move-result-object v2

    .line 643
    :goto_8
    return-object v2
.end method

.method public final E()Ljava/lang/CharSequence;
    .locals 0

    .line 1
    iget-object p0, p0, Lhpn;->y:Lpgo;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    iget-object p0, p0, Lpgo;->b:Ljava/lang/CharSequence;

    .line 8
    .line 9
    :goto_0
    return-object p0
.end method

.method public final F()Ljava/lang/CharSequence;
    .locals 0

    .line 1
    invoke-direct {p0}, Lhpn;->ak()Lhep;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object p0, p0, Lhep;->b:Lpgo;

    .line 10
    .line 11
    iget-object p0, p0, Lpgo;->b:Ljava/lang/CharSequence;

    .line 12
    .line 13
    :goto_0
    return-object p0
.end method

.method public final synthetic H(Lqge;)Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final I(Lhwd;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lhpn;->h:Ljava/util/Set;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final J(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V
    .locals 10

    .line 1
    iget-object p0, p0, Lhpn;->h:Ljava/util/Set;

    .line 2
    .line 3
    invoke-static {p0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/4 v1, 0x0

    .line 12
    :goto_0
    if-ge v1, v0, :cond_0

    .line 13
    .line 14
    invoke-interface {p0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    check-cast v2, Lhwd;

    .line 19
    .line 20
    move-object v3, p1

    .line 21
    move-object v4, p2

    .line 22
    move-object v5, p3

    .line 23
    move-object v6, p4

    .line 24
    move-object v7, p5

    .line 25
    move-object/from16 v8, p6

    .line 26
    .line 27
    move-object/from16 v9, p7

    .line 28
    .line 29
    invoke-interface/range {v2 .. v9}, Lhwd;->x(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)Z

    .line 30
    .line 31
    .line 32
    move-result v2

    .line 33
    add-int/lit8 v1, v1, 0x1

    .line 34
    .line 35
    if-nez v2, :cond_0

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    return-void
.end method

.method public final synthetic K(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final L()V
    .locals 1

    .line 1
    iget-object p0, p0, Lhpn;->z:Lycb;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    invoke-interface {p0, v0}, Lycb;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    :cond_0
    return-void
.end method

.method public final M()V
    .locals 2

    .line 1
    iget-object v0, p0, Lhpn;->G:Ljava/util/concurrent/ScheduledFuture;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0}, Ljava/util/concurrent/ScheduledFuture;->isDone()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Lhpn;->G:Ljava/util/concurrent/ScheduledFuture;

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-interface {v0, v1}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 15
    .line 16
    .line 17
    :cond_0
    const/4 v0, 0x0

    .line 18
    iput-object v0, p0, Lhpn;->G:Ljava/util/concurrent/ScheduledFuture;

    .line 19
    .line 20
    return-void
.end method

.method public final N(Landroid/content/Context;Ljava/lang/Runnable;)V
    .locals 1

    .line 1
    sget-object v0, Lhwk;->t:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-interface {p2}, Ljava/lang/Runnable;->run()V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    iget-object p0, p0, Lhpn;->A:Lhwi;

    .line 20
    .line 21
    const/4 v0, 0x0

    .line 22
    invoke-virtual {p0, p1, p2, v0}, Lhwi;->a(Landroid/content/Context;Ljava/lang/Runnable;Ljava/lang/Runnable;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    return-void
.end method

.method public final declared-synchronized O()V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lhpn;->D:Lhzs;

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-virtual {v0, v1}, Lhzs;->a(Z)V

    .line 8
    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    iput-object v0, p0, Lhpn;->D:Lhzs;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 12
    .line 13
    :cond_0
    monitor-exit p0

    .line 14
    return-void

    .line 15
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 16
    throw v0

    .line 17
    :catchall_0
    move-exception v0

    .line 18
    goto :goto_0
.end method

.method public final P(Lojj;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final Q()V
    .locals 5

    .line 1
    invoke-virtual {p0}, Lhpn;->M()V

    .line 2
    .line 3
    .line 4
    iget-boolean v0, p0, Lhpn;->k:Z

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iget-boolean v0, p0, Lhpn;->j:Z

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    iget-boolean v0, p0, Lhpn;->i:Z

    .line 13
    .line 14
    if-nez v0, :cond_0

    .line 15
    .line 16
    iget-object v0, p0, Lhpn;->B:Lycf;

    .line 17
    .line 18
    new-instance v1, Lhnr;

    .line 19
    .line 20
    const/16 v2, 0x9

    .line 21
    .line 22
    invoke-direct {v1, p0, v2}, Lhnr;-><init>(Ljava/lang/Object;I)V

    .line 23
    .line 24
    .line 25
    const-wide/16 v2, 0xc8

    .line 26
    .line 27
    sget-object v4, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 28
    .line 29
    invoke-interface {v0, v1, v2, v3, v4}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    iput-object v0, p0, Lhpn;->G:Ljava/util/concurrent/ScheduledFuture;

    .line 34
    .line 35
    :cond_0
    return-void
.end method

.method public final R(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 3

    .line 1
    iput-object p1, p0, Lhpn;->f:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    iput-boolean p2, p0, Lhpn;->p:Z

    .line 4
    .line 5
    invoke-virtual {p0}, Lojv;->ai()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lhpn;->h:Ljava/util/Set;

    .line 12
    .line 13
    invoke-static {p0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    const/4 v1, 0x0

    .line 22
    :goto_0
    if-ge v1, v0, :cond_0

    .line 23
    .line 24
    invoke-interface {p0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    check-cast v2, Lhwd;

    .line 29
    .line 30
    invoke-interface {v2, p1, p2}, Lhwd;->l(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 31
    .line 32
    .line 33
    add-int/lit8 v1, v1, 0x1

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    return-void
.end method

.method public final S(Lpfx;)V
    .locals 6

    .line 1
    const/4 v0, 0x0

    .line 2
    if-nez p1, :cond_0

    .line 3
    .line 4
    iput-object v0, p0, Lhpn;->n:Lpfx;

    .line 5
    .line 6
    iput-object v0, p0, Lhpn;->o:Lpfx;

    .line 7
    .line 8
    invoke-direct {p0, v0}, Lhpn;->ar(Lpfx;)V

    .line 9
    .line 10
    .line 11
    goto :goto_1

    .line 12
    :cond_0
    iget-object v1, p0, Lhpn;->n:Lpfx;

    .line 13
    .line 14
    iput-object p1, p0, Lhpn;->n:Lpfx;

    .line 15
    .line 16
    iget-object v2, p1, Lpfx;->b:Lpgc;

    .line 17
    .line 18
    iget-object v3, v2, Lpgc;->i:Lpgb;

    .line 19
    .line 20
    invoke-virtual {v3}, Lpgb;->ordinal()I

    .line 21
    .line 22
    .line 23
    move-result v4

    .line 24
    const/4 v5, 0x1

    .line 25
    if-eq v4, v5, :cond_1

    .line 26
    .line 27
    const/4 v5, 0x2

    .line 28
    if-eq v4, v5, :cond_1

    .line 29
    .line 30
    const/4 v5, 0x3

    .line 31
    if-eq v4, v5, :cond_1

    .line 32
    .line 33
    const/4 v5, 0x4

    .line 34
    if-eq v4, v5, :cond_1

    .line 35
    .line 36
    const/4 v1, 0x7

    .line 37
    if-ne v4, v1, :cond_5

    .line 38
    .line 39
    const-string v1, "model_interface"

    .line 40
    .line 41
    const-class v4, Ljava/lang/Class;

    .line 42
    .line 43
    invoke-virtual {v2, v1, v4}, Lpgc;->e(Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v1

    .line 47
    check-cast v1, Ljava/lang/Class;

    .line 48
    .line 49
    const-class v2, Lhem;

    .line 50
    .line 51
    if-eq v1, v2, :cond_3

    .line 52
    .line 53
    invoke-direct {p0, v3, p1}, Lhpn;->ao(Lpgb;Lpfx;)V

    .line 54
    .line 55
    .line 56
    goto :goto_1

    .line 57
    :cond_1
    sget-object v2, Lpgb;->b:Lpgb;

    .line 58
    .line 59
    if-ne v3, v2, :cond_4

    .line 60
    .line 61
    iget-object v2, p0, Lhpn;->o:Lpfx;

    .line 62
    .line 63
    invoke-static {p1, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 64
    .line 65
    .line 66
    move-result v2

    .line 67
    if-nez v2, :cond_3

    .line 68
    .line 69
    iget-boolean v0, p0, Lhpn;->j:Z

    .line 70
    .line 71
    if-eqz v0, :cond_4

    .line 72
    .line 73
    if-eqz v1, :cond_2

    .line 74
    .line 75
    invoke-static {v1, p1}, Lhpn;->au(Lpfx;Lpfx;)Z

    .line 76
    .line 77
    .line 78
    move-result v0

    .line 79
    if-eqz v0, :cond_5

    .line 80
    .line 81
    goto :goto_0

    .line 82
    :cond_2
    iget-object v0, p0, Lhpn;->y:Lpgo;

    .line 83
    .line 84
    if-eqz v0, :cond_4

    .line 85
    .line 86
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 87
    .line 88
    .line 89
    move-result-object v1

    .line 90
    iget-object v2, v0, Lpgo;->b:Ljava/lang/CharSequence;

    .line 91
    .line 92
    invoke-static {v2, v1}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 93
    .line 94
    .line 95
    move-result v1

    .line 96
    if-eqz v1, :cond_4

    .line 97
    .line 98
    iget v1, v0, Lpgo;->c:I

    .line 99
    .line 100
    invoke-virtual {p1}, Lpfx;->e()I

    .line 101
    .line 102
    .line 103
    move-result v2

    .line 104
    if-ne v1, v2, :cond_4

    .line 105
    .line 106
    iget v1, v0, Lpgo;->d:I

    .line 107
    .line 108
    invoke-virtual {p1}, Lpfx;->d()I

    .line 109
    .line 110
    .line 111
    move-result v2

    .line 112
    if-ne v1, v2, :cond_4

    .line 113
    .line 114
    iget v0, v0, Lpgo;->e:I

    .line 115
    .line 116
    if-ltz v0, :cond_5

    .line 117
    .line 118
    invoke-virtual {p1}, Lpfx;->c()I

    .line 119
    .line 120
    .line 121
    move-result v1

    .line 122
    if-ltz v1, :cond_5

    .line 123
    .line 124
    invoke-virtual {p1}, Lpfx;->c()I

    .line 125
    .line 126
    .line 127
    move-result v1

    .line 128
    if-ne v0, v1, :cond_4

    .line 129
    .line 130
    goto :goto_1

    .line 131
    :cond_3
    iput-object v0, p0, Lhpn;->o:Lpfx;

    .line 132
    .line 133
    goto :goto_1

    .line 134
    :cond_4
    :goto_0
    invoke-direct {p0, v3, p1}, Lhpn;->ao(Lpgb;Lpfx;)V

    .line 135
    .line 136
    .line 137
    :cond_5
    :goto_1
    return-void
.end method

.method public final T(Lhwd;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lhpn;->h:Ljava/util/Set;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final U(Ljava/lang/CharSequence;Ljava/lang/String;ILovu;)V
    .locals 11

    .line 1
    invoke-virtual {p0}, Lhpn;->w()Lpfx;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    new-instance v2, Lqey;

    .line 10
    .line 11
    const/4 v3, 0x0

    .line 12
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 13
    .line 14
    .line 15
    move-result-object v3

    .line 16
    const v4, 0x7fffffff

    .line 17
    .line 18
    .line 19
    const/16 v5, -0x276a

    .line 20
    .line 21
    const/4 v6, 0x0

    .line 22
    invoke-direct {v2, v5, v6, v3, v4}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 23
    .line 24
    .line 25
    invoke-static {v2}, Lojj;->d(Lqey;)Lojj;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    invoke-virtual {v1, v2}, Loki;->O(Lojj;)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {p0}, Lhpn;->w()Lpfx;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    invoke-static {v1, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    move-result v2

    .line 40
    const/4 v3, 0x1

    .line 41
    if-nez v2, :cond_0

    .line 42
    .line 43
    iput-object v1, p0, Lhpn;->o:Lpfx;

    .line 44
    .line 45
    iget-object v2, p0, Lhpn;->B:Lycf;

    .line 46
    .line 47
    new-instance v4, Lhmm;

    .line 48
    .line 49
    const/4 v5, 0x6

    .line 50
    invoke-direct {v4, p0, v1, v5}, Lhmm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 51
    .line 52
    .line 53
    invoke-interface {v2, v4}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 54
    .line 55
    .line 56
    invoke-static {v0, v1}, Lhpn;->au(Lpfx;Lpfx;)Z

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    if-eqz v0, :cond_0

    .line 61
    .line 62
    invoke-direct {p0}, Lhpn;->ak()Lhep;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    if-nez v0, :cond_0

    .line 67
    .line 68
    iget-object v0, p0, Lhpn;->y:Lpgo;

    .line 69
    .line 70
    if-eqz v0, :cond_0

    .line 71
    .line 72
    invoke-virtual {p0, v3}, Lhpn;->x(Z)Lpgo;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    iput-object v0, p0, Lhpn;->y:Lpgo;

    .line 77
    .line 78
    :cond_0
    iget-object v4, p0, Lhpn;->x:Lhem;

    .line 79
    .line 80
    if-eqz v4, :cond_1

    .line 81
    .line 82
    iget-object v6, p0, Lhpn;->y:Lpgo;

    .line 83
    .line 84
    iget-object v10, p0, Lhpn;->K:Lskw;

    .line 85
    .line 86
    move-object v5, p1

    .line 87
    move-object v7, p2

    .line 88
    move v8, p3

    .line 89
    move-object v9, p4

    .line 90
    invoke-interface/range {v4 .. v10}, Lhem;->A(Ljava/lang/CharSequence;Lpgo;Ljava/lang/String;ILovu;Lskw;)Z

    .line 91
    .line 92
    .line 93
    move-result p1

    .line 94
    if-eqz p1, :cond_1

    .line 95
    .line 96
    invoke-virtual {p0}, Lhpn;->w()Lpfx;

    .line 97
    .line 98
    .line 99
    move-result-object p1

    .line 100
    iput-object p1, p0, Lhpn;->n:Lpfx;

    .line 101
    .line 102
    invoke-static {v3}, Lhpn;->as(Z)V

    .line 103
    .line 104
    .line 105
    :cond_1
    return-void
.end method

.method public final V(Lrco;)V
    .locals 2

    .line 1
    iget-object v0, p1, Lrco;->c:Lpgo;

    .line 2
    .line 3
    invoke-virtual {v0}, Lpgo;->q()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    iput-object v0, p0, Lhpn;->y:Lpgo;

    .line 10
    .line 11
    :cond_0
    iget-object p0, p0, Lhpn;->t:Lhzh;

    .line 12
    .line 13
    if-eqz p0, :cond_1

    .line 14
    .line 15
    invoke-virtual {p0, p1}, Lhzh;->s(Lrco;)V

    .line 16
    .line 17
    .line 18
    :cond_1
    return-void
.end method

.method public final W(Lrmc;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lhpn;->t:Lhzh;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lhzh;->t(Lrmc;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final X(Lpfx;)Z
    .locals 9

    .line 1
    invoke-direct {p0}, Lhpn;->ak()Lhep;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x1

    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v0, :cond_2

    .line 8
    .line 9
    invoke-virtual {p1}, Lpfx;->k()Ljava/lang/CharSequence;

    .line 10
    .line 11
    .line 12
    move-result-object v3

    .line 13
    invoke-interface {v3}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    iget-object v4, p0, Lhpn;->s:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 18
    .line 19
    iget-object v0, v0, Lhep;->b:Lpgo;

    .line 20
    .line 21
    invoke-virtual {v0}, Lpgo;->toString()Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 26
    .line 27
    .line 28
    move-result v4

    .line 29
    if-eqz v4, :cond_0

    .line 30
    .line 31
    invoke-static {}, Lipw;->a()Lipu;

    .line 32
    .line 33
    .line 34
    move-result-object v4

    .line 35
    iget-boolean v4, v4, Lipu;->d:Z

    .line 36
    .line 37
    if-eqz v4, :cond_0

    .line 38
    .line 39
    move v4, v1

    .line 40
    goto :goto_0

    .line 41
    :cond_0
    move v4, v2

    .line 42
    :goto_0
    invoke-virtual {v3}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object v5

    .line 46
    if-nez v4, :cond_1

    .line 47
    .line 48
    invoke-virtual {v0}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    invoke-static {v0, v3}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    if-eqz v0, :cond_2

    .line 57
    .line 58
    goto :goto_2

    .line 59
    :cond_1
    sget-object v3, Lhpn;->u:Lwyx;

    .line 60
    .line 61
    move-object v4, v3

    .line 62
    check-cast v4, Lxed;

    .line 63
    .line 64
    iget v4, v4, Lxed;->d:I

    .line 65
    .line 66
    move v6, v2

    .line 67
    :goto_1
    if-ge v6, v4, :cond_2

    .line 68
    .line 69
    invoke-interface {v3, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object v7

    .line 73
    check-cast v7, Ljava/lang/String;

    .line 74
    .line 75
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    move-result-object v8

    .line 79
    invoke-static {v7}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    move-result-object v7

    .line 83
    invoke-virtual {v8, v7}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object v7

    .line 87
    invoke-virtual {v5, v7}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 88
    .line 89
    .line 90
    move-result v7

    .line 91
    add-int/lit8 v6, v6, 0x1

    .line 92
    .line 93
    if-nez v7, :cond_4

    .line 94
    .line 95
    goto :goto_1

    .line 96
    :cond_2
    iget-object v0, p0, Lhpn;->y:Lpgo;

    .line 97
    .line 98
    invoke-static {v0}, Lpgo;->j(Lpgo;)Lpgo;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    iget-boolean p0, p0, Lhpn;->w:Z

    .line 103
    .line 104
    if-eqz p0, :cond_3

    .line 105
    .line 106
    invoke-virtual {p1}, Lpfx;->m()Z

    .line 107
    .line 108
    .line 109
    move-result p0

    .line 110
    if-eqz p0, :cond_3

    .line 111
    .line 112
    invoke-virtual {p1}, Lpfx;->h()Ljava/lang/CharSequence;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    invoke-interface {p0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    invoke-virtual {p0}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    invoke-virtual {v0}, Lpgo;->toString()Ljava/lang/String;

    .line 125
    .line 126
    .line 127
    move-result-object p1

    .line 128
    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 129
    .line 130
    .line 131
    move-result-object p1

    .line 132
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 133
    .line 134
    .line 135
    move-result p0

    .line 136
    if-nez p0, :cond_4

    .line 137
    .line 138
    :cond_3
    move v1, v2

    .line 139
    :cond_4
    :goto_2
    return v1
.end method

.method public final Y()Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Loki;->ay()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final aa(Z)V
    .locals 2

    .line 1
    iget-object v0, p0, Lhpn;->z:Lycb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    :cond_0
    invoke-direct {p0}, Lhpn;->ak()Lhep;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    iget-boolean v0, v0, Lhep;->c:Z

    .line 16
    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    iget-object p0, p0, Lhpn;->x:Lhem;

    .line 20
    .line 21
    if-eqz p0, :cond_1

    .line 22
    .line 23
    invoke-interface {p0, p1}, Lhem;->F(Z)V

    .line 24
    .line 25
    .line 26
    :cond_1
    return-void
.end method

.method public final ab(Lxtw;Lovu;)Z
    .locals 2

    .line 1
    iget-object v0, p0, Lhpn;->x:Lhem;

    .line 2
    .line 3
    invoke-interface {v0}, Lhem;->t()Lhep;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    if-nez p2, :cond_0

    .line 8
    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    iget-object p2, v1, Lhep;->g:Lj$/util/Optional;

    .line 12
    .line 13
    sget-object v1, Lovu;->e:Lovu;

    .line 14
    .line 15
    invoke-virtual {p2, v1}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p2

    .line 19
    check-cast p2, Lovu;

    .line 20
    .line 21
    :cond_0
    invoke-interface {v0, p1, p2}, Lhem;->D(Lxtw;Lovu;)Z

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    if-eqz p1, :cond_2

    .line 26
    .line 27
    invoke-virtual {p0}, Lhpn;->w()Lpfx;

    .line 28
    .line 29
    .line 30
    move-result-object p2

    .line 31
    iput-object p2, p0, Lhpn;->n:Lpfx;

    .line 32
    .line 33
    invoke-interface {v0}, Lhem;->t()Lhep;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    const/4 p2, 0x0

    .line 38
    if-eqz p0, :cond_1

    .line 39
    .line 40
    const/4 p0, 0x1

    .line 41
    goto :goto_0

    .line 42
    :cond_1
    move p0, p2

    .line 43
    :goto_0
    new-instance v0, Lhpi;

    .line 44
    .line 45
    invoke-direct {v0, p0, p2}, Lhpi;-><init>(ZI)V

    .line 46
    .line 47
    .line 48
    invoke-static {v0}, Lipw;->c(Ljava/util/function/Function;)V

    .line 49
    .line 50
    .line 51
    :cond_2
    return p1
.end method

.method public final ac()V
    .locals 4

    .line 1
    invoke-direct {p0}, Lhpn;->ae()Lgqo;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lhpn;->a:Lxhg;

    .line 8
    .line 9
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lxhd;

    .line 14
    .line 15
    const/16 v0, 0x40d

    .line 16
    .line 17
    const-string v1, "JarvisExtension.java"

    .line 18
    .line 19
    const-string v2, "com/google/android/apps/inputmethod/libs/jarvis/JarvisExtension"

    .line 20
    .line 21
    const-string v3, "sendImageToApp"

    .line 22
    .line 23
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lxhd;

    .line 28
    .line 29
    const-string v0, "Module is null while requiring to send image"

    .line 30
    .line 31
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    invoke-virtual {p0}, Loki;->o()Landroid/view/inputmethod/EditorInfo;

    .line 40
    .line 41
    .line 42
    invoke-interface {v0}, Lgqo;->b()V

    .line 43
    .line 44
    .line 45
    :goto_0
    return-void
.end method

.method public final declared-synchronized ad(Landroid/view/View;Landroid/view/View;Ljava/lang/Runnable;Lmrd;ZLrco;)V
    .locals 12

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lhpn;->D:Lhzs;

    .line 3
    .line 4
    if-nez v0, :cond_2

    .line 5
    .line 6
    iget-object v0, p0, Lhpn;->t:Lhzh;

    .line 7
    .line 8
    const-string v1, "JarvisExtension.java"

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    sget-object p1, Lhpn;->a:Lxhg;

    .line 13
    .line 14
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    check-cast p1, Lxhd;

    .line 19
    .line 20
    const-string p2, "com/google/android/apps/inputmethod/libs/jarvis/JarvisExtension"

    .line 21
    .line 22
    const-string p3, "showMoreMenu"

    .line 23
    .line 24
    const/16 v0, 0x5cc

    .line 25
    .line 26
    invoke-interface {p1, p2, p3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    check-cast p1, Lxhd;

    .line 31
    .line 32
    const-string p2, "Cannot show more menu: prompt handler is null"

    .line 33
    .line 34
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 35
    .line 36
    .line 37
    monitor-exit p0

    .line 38
    goto :goto_0

    .line 39
    :cond_0
    :try_start_1
    invoke-virtual {p0}, Lhpn;->y()Lqxf;

    .line 40
    .line 41
    .line 42
    move-result-object v4

    .line 43
    invoke-virtual {p0}, Lojv;->ag()Landroid/content/Context;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    if-nez v0, :cond_1

    .line 48
    .line 49
    sget-object v0, Lhpn;->a:Lxhg;

    .line 50
    .line 51
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    check-cast v0, Lxhd;

    .line 56
    .line 57
    const-string v2, "com/google/android/apps/inputmethod/libs/jarvis/JarvisExtension"

    .line 58
    .line 59
    const-string v3, "showMoreMenu"

    .line 60
    .line 61
    const/16 v5, 0x5d6

    .line 62
    .line 63
    invoke-interface {v0, v2, v3, v5, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    check-cast v0, Lxhd;

    .line 68
    .line 69
    const-string v1, "Keyboard context is null, falling back to application context"

    .line 70
    .line 71
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    :cond_1
    sget-object v1, Lnxq;->a:Lnxr;

    .line 79
    .line 80
    invoke-interface {v1, v0}, Lnxr;->a(Landroid/content/Context;)Landroid/content/Context;

    .line 81
    .line 82
    .line 83
    move-result-object v3

    .line 84
    new-instance v2, Lhzs;

    .line 85
    .line 86
    iget-object v7, p0, Lhpn;->t:Lhzh;

    .line 87
    .line 88
    const/4 v11, 0x0

    .line 89
    move-object v5, p1

    .line 90
    move-object v6, p2

    .line 91
    move-object v8, p3

    .line 92
    move-object/from16 v9, p4

    .line 93
    .line 94
    move-object/from16 v10, p6

    .line 95
    .line 96
    invoke-direct/range {v2 .. v11}, Lhzs;-><init>(Landroid/content/Context;Lqxf;Landroid/view/View;Landroid/view/View;Lhzh;Ljava/lang/Runnable;Lmrd;Lrco;Z)V

    .line 97
    .line 98
    .line 99
    iput-object v2, p0, Lhpn;->D:Lhzs;

    .line 100
    .line 101
    new-instance p1, Lhnr;

    .line 102
    .line 103
    const/16 p2, 0x8

    .line 104
    .line 105
    invoke-direct {p1, p0, p2}, Lhnr;-><init>(Ljava/lang/Object;I)V

    .line 106
    .line 107
    .line 108
    iput-object p1, v2, Lhzs;->g:Ljava/lang/Runnable;

    .line 109
    .line 110
    move-object v0, v2

    .line 111
    :cond_2
    move/from16 p1, p5

    .line 112
    .line 113
    invoke-virtual {v0, p1}, Lhzs;->b(Z)V

    .line 114
    .line 115
    .line 116
    iget-object p1, p0, Lhpn;->D:Lhzs;

    .line 117
    .line 118
    invoke-virtual {p1}, Lhzs;->d()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 119
    .line 120
    .line 121
    monitor-exit p0

    .line 122
    :goto_0
    return-void

    .line 123
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 124
    throw p1

    .line 125
    :catchall_0
    move-exception v0

    .line 126
    move-object p1, v0

    .line 127
    goto :goto_1
.end method

.method public final c()V
    .locals 5

    .line 1
    sget-object v0, Lhpn;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const-string v1, "com/google/android/apps/inputmethod/libs/jarvis/JarvisExtension"

    .line 10
    .line 11
    const-string v2, "onDestroyExtension"

    .line 12
    .line 13
    const/16 v3, 0x662

    .line 14
    .line 15
    const-string v4, "JarvisExtension.java"

    .line 16
    .line 17
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "onDestroy"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget-object v0, p0, Lhpn;->H:Lrjg;

    .line 29
    .line 30
    invoke-virtual {v0}, Lrjg;->h()V

    .line 31
    .line 32
    .line 33
    iget-object v0, p0, Lhpn;->E:Lpgl;

    .line 34
    .line 35
    invoke-virtual {v0}, Lpgl;->j()V

    .line 36
    .line 37
    .line 38
    iget-object v0, p0, Lhpn;->I:Lipn;

    .line 39
    .line 40
    invoke-virtual {v0}, Lipn;->d()V

    .line 41
    .line 42
    .line 43
    iget-object v0, p0, Lhpn;->J:Lqzm;

    .line 44
    .line 45
    iget-object v1, p0, Lhpn;->q:Lqzl;

    .line 46
    .line 47
    invoke-virtual {v0, v1}, Lqzm;->ag(Lqzl;)V

    .line 48
    .line 49
    .line 50
    invoke-virtual {p0}, Lojv;->ai()Z

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    if-eqz v0, :cond_0

    .line 55
    .line 56
    invoke-virtual {p0}, Lojv;->hp()V

    .line 57
    .line 58
    .line 59
    :cond_0
    iget-object v0, p0, Lhpn;->h:Ljava/util/Set;

    .line 60
    .line 61
    invoke-interface {v0}, Ljava/util/Set;->clear()V

    .line 62
    .line 63
    .line 64
    monitor-enter p0

    .line 65
    :try_start_0
    iget-object v0, p0, Lhpn;->L:Lhpe;

    .line 66
    .line 67
    const/4 v1, 0x0

    .line 68
    if-nez v0, :cond_1

    .line 69
    .line 70
    move-object v0, v1

    .line 71
    :cond_1
    iput-object v1, p0, Lhpn;->L:Lhpe;

    .line 72
    .line 73
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 74
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 75
    .line 76
    .line 77
    iget-object v0, p0, Lhpn;->J:Lqzm;

    .line 78
    .line 79
    const v1, 0x7f1409af

    .line 80
    .line 81
    .line 82
    const/4 v2, 0x0

    .line 83
    invoke-virtual {v0, v1, v2}, Lcgm;->q(IZ)V

    .line 84
    .line 85
    .line 86
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    const-string v1, "JarvisExtension.onDestroyExtension->NotificationCenter.clearNotification"

    .line 91
    .line 92
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 93
    .line 94
    .line 95
    const-class v1, Lipw;

    .line 96
    .line 97
    :try_start_1
    invoke-virtual {v0, v1}, Lqpm;->h(Ljava/lang/Class;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 98
    .line 99
    .line 100
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 101
    .line 102
    .line 103
    iget-object p0, p0, Lhpn;->F:Lojx;

    .line 104
    .line 105
    invoke-virtual {p0}, Lojx;->e()V

    .line 106
    .line 107
    .line 108
    return-void

    .line 109
    :catchall_0
    move-exception p0

    .line 110
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 111
    .line 112
    .line 113
    throw p0

    .line 114
    :goto_0
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 115
    throw v0

    .line 116
    :catchall_1
    move-exception v0

    .line 117
    goto :goto_0
.end method

.method public final dump(Loby;Landroid/util/Printer;Z)V
    .locals 10

    .line 1
    const-string p3, "responses: %s"

    .line 2
    .line 3
    iget-object v0, p0, Lhpn;->J:Lqzm;

    .line 4
    .line 5
    const v1, 0x7f1409b0

    .line 6
    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    invoke-virtual {v0, v1, v2}, Lcgm;->x(IZ)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    new-instance v1, Ljava/lang/StringBuilder;

    .line 14
    .line 15
    const-string v3, "isPrivacyTermAccepted="

    .line 16
    .line 17
    invoke-direct {v1, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    invoke-interface {p2, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    iget-object v0, p0, Lhpn;->r:Lrbr;

    .line 31
    .line 32
    const-string v1, "null"

    .line 33
    .line 34
    if-nez v0, :cond_0

    .line 35
    .line 36
    invoke-interface {p2, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    goto/16 :goto_1

    .line 40
    .line 41
    :cond_0
    const-string v3, "proofread_config {"

    .line 42
    .line 43
    invoke-interface {p2, v3}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    new-instance v3, Loca;

    .line 47
    .line 48
    invoke-direct {v3, p2}, Loca;-><init>(Landroid/util/Printer;)V

    .line 49
    .line 50
    .line 51
    iget-boolean v4, v0, Lrbr;->d:Z

    .line 52
    .line 53
    new-instance v5, Ljava/lang/StringBuilder;

    .line 54
    .line 55
    const-string v6, "replace_emoji_group: "

    .line 56
    .line 57
    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 61
    .line 62
    .line 63
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object v4

    .line 67
    invoke-interface {v3, v4}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    iget-boolean v4, v0, Lrbr;->e:Z

    .line 71
    .line 72
    new-instance v5, Ljava/lang/StringBuilder;

    .line 73
    .line 74
    const-string v6, "attach_spell_checker_suggestions: "

    .line 75
    .line 76
    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 77
    .line 78
    .line 79
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 80
    .line 81
    .line 82
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object v4

    .line 86
    invoke-interface {v3, v4}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 87
    .line 88
    .line 89
    iget v4, v0, Lrbr;->b:I

    .line 90
    .line 91
    and-int/lit8 v4, v4, 0x1

    .line 92
    .line 93
    const-string v5, "}"

    .line 94
    .line 95
    if-eqz v4, :cond_2

    .line 96
    .line 97
    const-string v4, "trigger_criteria {"

    .line 98
    .line 99
    invoke-interface {v3, v4}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    new-instance v4, Loca;

    .line 103
    .line 104
    invoke-direct {v4, v3}, Loca;-><init>(Landroid/util/Printer;)V

    .line 105
    .line 106
    .line 107
    iget-object v6, v0, Lrbr;->c:Lrbs;

    .line 108
    .line 109
    if-nez v6, :cond_1

    .line 110
    .line 111
    sget-object v6, Lrbs;->a:Lrbs;

    .line 112
    .line 113
    :cond_1
    iget v7, v6, Lrbs;->d:F

    .line 114
    .line 115
    new-instance v8, Ljava/lang/StringBuilder;

    .line 116
    .line 117
    const-string v9, "default_end_of_sentence_threshold: "

    .line 118
    .line 119
    invoke-direct {v8, v9}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 120
    .line 121
    .line 122
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 123
    .line 124
    .line 125
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 126
    .line 127
    .line 128
    move-result-object v7

    .line 129
    invoke-interface {v4, v7}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 130
    .line 131
    .line 132
    iget-object v6, v6, Lrbs;->c:Laayf;

    .line 133
    .line 134
    invoke-static {v6}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 135
    .line 136
    .line 137
    move-result-object v6

    .line 138
    invoke-static {v6}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 139
    .line 140
    .line 141
    move-result-object v6

    .line 142
    invoke-static {v6}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 143
    .line 144
    .line 145
    move-result-object v6

    .line 146
    const-string v7, "end_of_sentence_thresholds: "

    .line 147
    .line 148
    invoke-virtual {v7, v6}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 149
    .line 150
    .line 151
    move-result-object v6

    .line 152
    invoke-interface {v4, v6}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 153
    .line 154
    .line 155
    invoke-interface {v3, v5}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 156
    .line 157
    .line 158
    :cond_2
    iget v4, v0, Lrbr;->b:I

    .line 159
    .line 160
    and-int/lit8 v4, v4, 0x8

    .line 161
    .line 162
    if-eqz v4, :cond_5

    .line 163
    .line 164
    iget-object v0, v0, Lrbr;->f:Lrbp;

    .line 165
    .line 166
    if-nez v0, :cond_3

    .line 167
    .line 168
    sget-object v0, Lrbp;->a:Lrbp;

    .line 169
    .line 170
    :cond_3
    if-nez v0, :cond_4

    .line 171
    .line 172
    invoke-interface {v3, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 173
    .line 174
    .line 175
    goto :goto_0

    .line 176
    :cond_4
    const-string v1, "correction_signifier_config {"

    .line 177
    .line 178
    invoke-interface {v3, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 179
    .line 180
    .line 181
    new-instance v1, Loca;

    .line 182
    .line 183
    invoke-direct {v1, v3}, Loca;-><init>(Landroid/util/Printer;)V

    .line 184
    .line 185
    .line 186
    iget v4, v0, Lrbp;->b:I

    .line 187
    .line 188
    new-instance v6, Ljava/lang/StringBuilder;

    .line 189
    .line 190
    const-string v7, "remain_for_chars: "

    .line 191
    .line 192
    invoke-direct {v6, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 193
    .line 194
    .line 195
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 196
    .line 197
    .line 198
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 199
    .line 200
    .line 201
    move-result-object v4

    .line 202
    invoke-interface {v1, v4}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 203
    .line 204
    .line 205
    iget v4, v0, Lrbp;->c:I

    .line 206
    .line 207
    new-instance v6, Ljava/lang/StringBuilder;

    .line 208
    .line 209
    const-string v7, "remain_for_words: "

    .line 210
    .line 211
    invoke-direct {v6, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 212
    .line 213
    .line 214
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 215
    .line 216
    .line 217
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 218
    .line 219
    .line 220
    move-result-object v4

    .line 221
    invoke-interface {v1, v4}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 222
    .line 223
    .line 224
    iget v4, v0, Lrbp;->d:I

    .line 225
    .line 226
    new-instance v6, Ljava/lang/StringBuilder;

    .line 227
    .line 228
    const-string v7, "remain_for_seconds: "

    .line 229
    .line 230
    invoke-direct {v6, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 231
    .line 232
    .line 233
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 234
    .line 235
    .line 236
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 237
    .line 238
    .line 239
    move-result-object v4

    .line 240
    invoke-interface {v1, v4}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 241
    .line 242
    .line 243
    iget-boolean v0, v0, Lrbp;->e:Z

    .line 244
    .line 245
    new-instance v4, Ljava/lang/StringBuilder;

    .line 246
    .line 247
    const-string v6, "meet_all_condition: "

    .line 248
    .line 249
    invoke-direct {v4, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 250
    .line 251
    .line 252
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 253
    .line 254
    .line 255
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 256
    .line 257
    .line 258
    move-result-object v0

    .line 259
    invoke-interface {v1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 260
    .line 261
    .line 262
    invoke-interface {v3, v5}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 263
    .line 264
    .line 265
    :cond_5
    :goto_0
    invoke-interface {p2, v5}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 266
    .line 267
    .line 268
    :goto_1
    sget-object v0, Loby;->c:Loby;

    .line 269
    .line 270
    if-ne p1, v0, :cond_7

    .line 271
    .line 272
    iget-object v0, p0, Lhpn;->y:Lpgo;

    .line 273
    .line 274
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 275
    .line 276
    .line 277
    move-result-object v0

    .line 278
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 279
    .line 280
    .line 281
    move-result-object v0

    .line 282
    const-string v1, "textForGenAiRequest:"

    .line 283
    .line 284
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 285
    .line 286
    .line 287
    move-result-object v0

    .line 288
    invoke-interface {p2, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 289
    .line 290
    .line 291
    iget-object v0, p0, Lhpn;->z:Lycb;

    .line 292
    .line 293
    if-eqz v0, :cond_6

    .line 294
    .line 295
    :try_start_0
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 296
    .line 297
    .line 298
    move-result v1

    .line 299
    if-eqz v1, :cond_6

    .line 300
    .line 301
    invoke-static {v0}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 302
    .line 303
    .line 304
    move-result-object v0

    .line 305
    check-cast v0, Lwyx;

    .line 306
    .line 307
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 308
    .line 309
    .line 310
    move-result-object v0

    .line 311
    new-instance v1, Ljava/lang/StringBuilder;

    .line 312
    .line 313
    invoke-direct {v1, p3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 314
    .line 315
    .line 316
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 317
    .line 318
    .line 319
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 320
    .line 321
    .line 322
    move-result-object p3

    .line 323
    invoke-interface {p2, p3}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 324
    .line 325
    .line 326
    goto :goto_2

    .line 327
    :cond_6
    const-string p3, "responses: null"

    .line 328
    .line 329
    invoke-interface {p2, p3}, Landroid/util/Printer;->println(Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_0

    .line 330
    .line 331
    .line 332
    :catch_0
    :cond_7
    :goto_2
    iget-object p3, p0, Lhpn;->h:Ljava/util/Set;

    .line 333
    .line 334
    invoke-static {p3}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 335
    .line 336
    .line 337
    move-result-object p3

    .line 338
    invoke-interface {p3}, Ljava/util/List;->size()I

    .line 339
    .line 340
    .line 341
    move-result v0

    .line 342
    move v1, v2

    .line 343
    :goto_3
    if-ge v1, v0, :cond_8

    .line 344
    .line 345
    invoke-interface {p3, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 346
    .line 347
    .line 348
    move-result-object v3

    .line 349
    check-cast v3, Lhwd;

    .line 350
    .line 351
    invoke-interface {v3, p1, p2, v2}, Lhwd;->dump(Loby;Landroid/util/Printer;Z)V

    .line 352
    .line 353
    .line 354
    add-int/lit8 v1, v1, 0x1

    .line 355
    .line 356
    goto :goto_3

    .line 357
    :cond_8
    iget-boolean p0, p0, Lhpn;->p:Z

    .line 358
    .line 359
    new-instance p1, Ljava/lang/StringBuilder;

    .line 360
    .line 361
    const-string p3, "networkAvailable="

    .line 362
    .line 363
    invoke-direct {p1, p3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 364
    .line 365
    .line 366
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 367
    .line 368
    .line 369
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 370
    .line 371
    .line 372
    move-result-object p0

    .line 373
    invoke-interface {p2, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 374
    .line 375
    .line 376
    return-void
.end method

.method public final e()I
    .locals 0

    .line 1
    iget p0, p0, Lhpn;->b:I

    .line 2
    .line 3
    return p0
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 8

    .line 1
    invoke-super/range {p0 .. p5}, Lojv;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z

    .line 2
    .line 3
    .line 4
    iput-boolean p3, p0, Lhpn;->g:Z

    .line 5
    .line 6
    sget-object p4, Lhwk;->k:Lomh;

    .line 7
    .line 8
    invoke-interface {p4}, Lomh;->g()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p4

    .line 12
    check-cast p4, Ljava/lang/Boolean;

    .line 13
    .line 14
    invoke-virtual {p4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 15
    .line 16
    .line 17
    move-result p4

    .line 18
    iput-boolean p4, p0, Lhpn;->v:Z

    .line 19
    .line 20
    sget-object p4, Lhwk;->m:Lomh;

    .line 21
    .line 22
    invoke-interface {p4}, Lomh;->g()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object p4

    .line 26
    check-cast p4, Ljava/lang/Boolean;

    .line 27
    .line 28
    invoke-virtual {p4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 29
    .line 30
    .line 31
    move-result p4

    .line 32
    iput-boolean p4, p0, Lhpn;->w:Z

    .line 33
    .line 34
    invoke-interface {p1}, Lpho;->i()Lskw;

    .line 35
    .line 36
    .line 37
    move-result-object p4

    .line 38
    iput-object p4, p0, Lhpn;->K:Lskw;

    .line 39
    .line 40
    iget-object p4, p0, Lhpn;->c:Lotc;

    .line 41
    .line 42
    check-cast p4, Losq;

    .line 43
    .line 44
    iget-object v5, p0, Lhpn;->e:Lqhw;

    .line 45
    .line 46
    invoke-virtual {p4, v5}, Losq;->d(Lqhw;)Lotg;

    .line 47
    .line 48
    .line 49
    move-result-object p4

    .line 50
    iput-object p4, p0, Lhpn;->d:Lotf;

    .line 51
    .line 52
    invoke-static {p4}, Lhpn;->al(Lotf;)Lhwd;

    .line 53
    .line 54
    .line 55
    move-result-object p4

    .line 56
    if-eqz p4, :cond_0

    .line 57
    .line 58
    iget-object p5, p0, Lhpn;->h:Ljava/util/Set;

    .line 59
    .line 60
    invoke-interface {p5, p4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 61
    .line 62
    .line 63
    :cond_0
    sget-object p4, Lhwk;->f:Lona;

    .line 64
    .line 65
    invoke-virtual {p4}, Lona;->l()Laayi;

    .line 66
    .line 67
    .line 68
    move-result-object p4

    .line 69
    check-cast p4, Lrbr;

    .line 70
    .line 71
    iput-object p4, p0, Lhpn;->r:Lrbr;

    .line 72
    .line 73
    if-eqz p3, :cond_1

    .line 74
    .line 75
    iput-object p2, p0, Lhpn;->f:Landroid/view/inputmethod/EditorInfo;

    .line 76
    .line 77
    :cond_1
    invoke-virtual {p0}, Lhpn;->w()Lpfx;

    .line 78
    .line 79
    .line 80
    move-result-object p4

    .line 81
    iput-object p4, p0, Lhpn;->n:Lpfx;

    .line 82
    .line 83
    iget-object p4, p0, Lhpn;->h:Ljava/util/Set;

    .line 84
    .line 85
    invoke-static {p4}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 86
    .line 87
    .line 88
    move-result-object p4

    .line 89
    invoke-interface {p4}, Ljava/util/List;->size()I

    .line 90
    .line 91
    .line 92
    move-result p5

    .line 93
    const/4 v0, 0x0

    .line 94
    move v1, v0

    .line 95
    :goto_0
    if-ge v1, p5, :cond_2

    .line 96
    .line 97
    invoke-interface {p4, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v2

    .line 101
    check-cast v2, Lhwd;

    .line 102
    .line 103
    iget-object v3, p0, Lhpn;->f:Landroid/view/inputmethod/EditorInfo;

    .line 104
    .line 105
    iget-boolean v4, p0, Lhpn;->p:Z

    .line 106
    .line 107
    invoke-interface {v2, p0, v3, v4}, Lhwd;->k(Lhwf;Landroid/view/inputmethod/EditorInfo;Z)V

    .line 108
    .line 109
    .line 110
    add-int/lit8 v1, v1, 0x1

    .line 111
    .line 112
    goto :goto_0

    .line 113
    :cond_2
    sget-object p4, Lhpn;->a:Lxhg;

    .line 114
    .line 115
    invoke-virtual {p4}, Lxgw;->b()Lxhu;

    .line 116
    .line 117
    .line 118
    move-result-object p4

    .line 119
    check-cast p4, Lxhd;

    .line 120
    .line 121
    const/16 p5, 0x1e9

    .line 122
    .line 123
    const-string v1, "JarvisExtension.java"

    .line 124
    .line 125
    const-string v2, "com/google/android/apps/inputmethod/libs/jarvis/JarvisExtension"

    .line 126
    .line 127
    const-string v3, "onActivate"

    .line 128
    .line 129
    invoke-interface {p4, v2, v3, p5, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 130
    .line 131
    .line 132
    move-result-object p4

    .line 133
    check-cast p4, Lxhd;

    .line 134
    .line 135
    invoke-interface {p4, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 136
    .line 137
    .line 138
    sget-object p4, Lnxq;->a:Lnxr;

    .line 139
    .line 140
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 141
    .line 142
    .line 143
    move-result-object p5

    .line 144
    invoke-interface {p4, p5}, Lnxr;->a(Landroid/content/Context;)Landroid/content/Context;

    .line 145
    .line 146
    .line 147
    move-result-object p4

    .line 148
    const p5, 0x7f0404de

    .line 149
    .line 150
    .line 151
    invoke-static {p4, p5, v0}, Lrrl;->a(Landroid/content/Context;II)I

    .line 152
    .line 153
    .line 154
    move-result p4

    .line 155
    const/16 p5, 0x4d

    .line 156
    .line 157
    invoke-static {p4, p5}, Lbky;->d(II)I

    .line 158
    .line 159
    .line 160
    move-result p4

    .line 161
    iput p4, p0, Lhpn;->b:I

    .line 162
    .line 163
    new-instance p4, Lhfo;

    .line 164
    .line 165
    const/16 p5, 0x8

    .line 166
    .line 167
    invoke-direct {p4, p5}, Lhfo;-><init>(I)V

    .line 168
    .line 169
    .line 170
    invoke-static {p4}, Lipw;->d(Ljava/util/function/Function;)V

    .line 171
    .line 172
    .line 173
    sget-object p4, Lrbv;->a:Lqpc;

    .line 174
    .line 175
    invoke-static {p4}, Lqpg;->g(Lqpc;)Z

    .line 176
    .line 177
    .line 178
    iget-object p4, p0, Lhpn;->t:Lhzh;

    .line 179
    .line 180
    if-nez p4, :cond_3

    .line 181
    .line 182
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 183
    .line 184
    .line 185
    move-result-object v1

    .line 186
    new-instance v2, Lcom/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl;

    .line 187
    .line 188
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 189
    .line 190
    .line 191
    move-result-object p4

    .line 192
    iget-object p4, p4, Lnqa;->c:Lycf;

    .line 193
    .line 194
    invoke-direct {v2, v1, p4}, Lcom/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl;-><init>(Landroid/content/Context;Ljava/util/concurrent/Executor;)V

    .line 195
    .line 196
    .line 197
    invoke-interface {p1}, Lpho;->i()Lskw;

    .line 198
    .line 199
    .line 200
    move-result-object v6

    .line 201
    iget-object v3, p0, Lhpn;->x:Lhem;

    .line 202
    .line 203
    new-instance v0, Lhzh;

    .line 204
    .line 205
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 206
    .line 207
    .line 208
    move-result-object v4

    .line 209
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 210
    .line 211
    .line 212
    move-result-object p1

    .line 213
    iget-object v7, p1, Lnqa;->b:Lycf;

    .line 214
    .line 215
    invoke-direct/range {v0 .. v7}, Lhzh;-><init>(Landroid/content/Context;Loug;Lhem;Loki;Lqhw;Lskw;Ljava/util/concurrent/Executor;)V

    .line 216
    .line 217
    .line 218
    iput-object v0, p0, Lhpn;->t:Lhzh;

    .line 219
    .line 220
    move-object p4, v0

    .line 221
    :cond_3
    invoke-virtual {p4, p2, p3}, Lhzh;->o(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 222
    .line 223
    .line 224
    const/4 p0, 0x1

    .line 225
    return p0
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "JarvisExtension"

    .line 2
    .line 3
    return-object p0
.end method

.method public final hD(Lpho;)V
    .locals 2

    .line 1
    iput-object p1, p0, Lojv;->O:Lpho;

    .line 2
    .line 3
    iget-object v0, p0, Lhpn;->K:Lskw;

    .line 4
    .line 5
    invoke-interface {p1}, Lpho;->i()Lskw;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    iput-object p1, p0, Lhpn;->K:Lskw;

    .line 10
    .line 11
    invoke-static {v0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    if-nez p1, :cond_0

    .line 16
    .line 17
    iget-object p0, p0, Lhpn;->h:Ljava/util/Set;

    .line 18
    .line 19
    invoke-static {p0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 24
    .line 25
    .line 26
    move-result p1

    .line 27
    const/4 v0, 0x0

    .line 28
    :goto_0
    if-ge v0, p1, :cond_0

    .line 29
    .line 30
    invoke-interface {p0, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v1

    .line 34
    check-cast v1, Lhwd;

    .line 35
    .line 36
    invoke-interface {v1}, Lhwd;->w()V

    .line 37
    .line 38
    .line 39
    add-int/lit8 v0, v0, 0x1

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    return-void
.end method

.method public final hE()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final synthetic hi(Lqge;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final hp()V
    .locals 11

    .line 1
    sget-object v0, Lhpn;->a:Lxhg;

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
    const/16 v2, 0x5fa

    .line 10
    .line 11
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/JarvisExtension"

    .line 12
    .line 13
    const-string v4, "onDeactivate"

    .line 14
    .line 15
    const-string v5, "JarvisExtension.java"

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
    invoke-interface {v1, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {p0}, Lhpn;->O()V

    .line 27
    .line 28
    .line 29
    iget-object v1, p0, Lhpn;->A:Lhwi;

    .line 30
    .line 31
    invoke-virtual {v1}, Lhwi;->c()V

    .line 32
    .line 33
    .line 34
    const/4 v2, 0x0

    .line 35
    iput-object v2, v1, Lhwi;->a:Ljava/lang/Runnable;

    .line 36
    .line 37
    iput-object v2, v1, Lhwi;->b:Ljava/lang/Runnable;

    .line 38
    .line 39
    iget-object v1, p0, Lhpn;->h:Ljava/util/Set;

    .line 40
    .line 41
    invoke-static {v1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 42
    .line 43
    .line 44
    move-result-object v6

    .line 45
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 46
    .line 47
    .line 48
    move-result v7

    .line 49
    const/4 v8, 0x0

    .line 50
    move v9, v8

    .line 51
    :goto_0
    if-ge v9, v7, :cond_0

    .line 52
    .line 53
    invoke-interface {v6, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v10

    .line 57
    check-cast v10, Lhwd;

    .line 58
    .line 59
    invoke-interface {v10}, Lhwd;->n()V

    .line 60
    .line 61
    .line 62
    add-int/lit8 v9, v9, 0x1

    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_0
    invoke-direct {p0}, Lhpn;->at()V

    .line 66
    .line 67
    .line 68
    invoke-virtual {p0}, Lhpn;->M()V

    .line 69
    .line 70
    .line 71
    iput-boolean v8, p0, Lhpn;->j:Z

    .line 72
    .line 73
    iput-boolean v8, p0, Lhpn;->i:Z

    .line 74
    .line 75
    iget-boolean v6, p0, Lhpn;->k:Z

    .line 76
    .line 77
    if-eqz v6, :cond_1

    .line 78
    .line 79
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 80
    .line 81
    .line 82
    move-result-object v0

    .line 83
    check-cast v0, Lxhd;

    .line 84
    .line 85
    const/16 v6, 0x606

    .line 86
    .line 87
    invoke-interface {v0, v3, v4, v6, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    check-cast v0, Lxhd;

    .line 92
    .line 93
    const-string v3, "onDeactivate: Writing Tools session deactivated"

    .line 94
    .line 95
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    iput-boolean v8, p0, Lhpn;->k:Z

    .line 99
    .line 100
    iput v8, p0, Lhpn;->l:I

    .line 101
    .line 102
    iget-object v0, p0, Lhpn;->d:Lotf;

    .line 103
    .line 104
    if-eqz v0, :cond_1

    .line 105
    .line 106
    invoke-interface {v0}, Lotf;->r()V

    .line 107
    .line 108
    .line 109
    :cond_1
    iget-object v0, p0, Lhpn;->d:Lotf;

    .line 110
    .line 111
    invoke-static {v0}, Lhpn;->al(Lotf;)Lhwd;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    if-eqz v0, :cond_2

    .line 116
    .line 117
    invoke-interface {v1, v0}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 118
    .line 119
    .line 120
    :cond_2
    iget-object v0, p0, Lhpn;->d:Lotf;

    .line 121
    .line 122
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 123
    .line 124
    .line 125
    iget-object v0, p0, Lhpn;->t:Lhzh;

    .line 126
    .line 127
    if-eqz v0, :cond_3

    .line 128
    .line 129
    invoke-virtual {v0}, Lhzh;->p()V

    .line 130
    .line 131
    .line 132
    :cond_3
    iput-boolean v8, p0, Lhpn;->m:Z

    .line 133
    .line 134
    iput-object v2, p0, Lhpn;->n:Lpfx;

    .line 135
    .line 136
    iput-object v2, p0, Lhpn;->o:Lpfx;

    .line 137
    .line 138
    iput-object v2, p0, Lhpn;->K:Lskw;

    .line 139
    .line 140
    iput-object v2, p0, Lhpn;->f:Landroid/view/inputmethod/EditorInfo;

    .line 141
    .line 142
    iput-boolean v8, p0, Lhpn;->v:Z

    .line 143
    .line 144
    iput-boolean v8, p0, Lhpn;->w:Z

    .line 145
    .line 146
    iput-object v2, p0, Lhpn;->z:Lycb;

    .line 147
    .line 148
    sget-object v0, Lrbv;->a:Lqpc;

    .line 149
    .line 150
    invoke-static {v0}, Lqpg;->h(Lqpc;)Z

    .line 151
    .line 152
    .line 153
    invoke-super {p0}, Lojv;->hp()V

    .line 154
    .line 155
    .line 156
    return-void
.end method

.method public final if()V
    .locals 5

    .line 1
    sget-object v0, Lhpn;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const-string v1, "com/google/android/apps/inputmethod/libs/jarvis/JarvisExtension"

    .line 10
    .line 11
    const-string v2, "onCreateExtension"

    .line 12
    .line 13
    const/16 v3, 0x1bc

    .line 14
    .line 15
    const-string v4, "JarvisExtension.java"

    .line 16
    .line 17
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "onCreate"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget-object v0, p0, Lhpn;->F:Lojx;

    .line 29
    .line 30
    sget-object v1, Lnqi;->a:Lnqi;

    .line 31
    .line 32
    invoke-virtual {v0, v1}, Lojx;->d(Ljava/util/concurrent/Executor;)V

    .line 33
    .line 34
    .line 35
    iget-object v0, p0, Lhpn;->J:Lqzm;

    .line 36
    .line 37
    const v1, 0x7f1409af

    .line 38
    .line 39
    .line 40
    const/4 v2, 0x1

    .line 41
    invoke-virtual {v0, v1, v2}, Lcgm;->q(IZ)V

    .line 42
    .line 43
    .line 44
    new-instance v1, Lhqg;

    .line 45
    .line 46
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 47
    .line 48
    .line 49
    move-result-object v2

    .line 50
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 51
    .line 52
    .line 53
    move-result-object v3

    .line 54
    iget-object v4, p0, Lhpn;->e:Lqhw;

    .line 55
    .line 56
    invoke-direct {v1, v2, v3, p0, v4}, Lhqg;-><init>(Landroid/content/Context;Loki;Lhwf;Lqhw;)V

    .line 57
    .line 58
    .line 59
    iget-object v2, p0, Lhpn;->h:Ljava/util/Set;

    .line 60
    .line 61
    invoke-interface {v2, v1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    new-instance v1, Lhqc;

    .line 65
    .line 66
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 67
    .line 68
    .line 69
    move-result-object v3

    .line 70
    iget-object v4, p0, Lhpn;->A:Lhwi;

    .line 71
    .line 72
    invoke-direct {v1, v3, v4, p0}, Lhqc;-><init>(Loki;Lhwi;Lhwf;)V

    .line 73
    .line 74
    .line 75
    invoke-interface {v2, v1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 76
    .line 77
    .line 78
    iget-object v1, p0, Lhpn;->H:Lrjg;

    .line 79
    .line 80
    iget-object v2, p0, Lhpn;->B:Lycf;

    .line 81
    .line 82
    invoke-virtual {v1, v2}, Lrjg;->g(Ljava/util/concurrent/Executor;)V

    .line 83
    .line 84
    .line 85
    iget-object v1, p0, Lhpn;->E:Lpgl;

    .line 86
    .line 87
    invoke-virtual {v1, v2}, Lpgl;->i(Ljava/util/concurrent/Executor;)V

    .line 88
    .line 89
    .line 90
    iget-object v1, p0, Lhpn;->I:Lipn;

    .line 91
    .line 92
    invoke-virtual {v1, v2}, Lipn;->c(Ljava/util/concurrent/Executor;)V

    .line 93
    .line 94
    .line 95
    const v1, 0x7f1409b2

    .line 96
    .line 97
    .line 98
    filled-new-array {v1}, [I

    .line 99
    .line 100
    .line 101
    move-result-object v1

    .line 102
    iget-object v2, p0, Lhpn;->q:Lqzl;

    .line 103
    .line 104
    invoke-virtual {v0, v2, v1}, Lqzm;->ab(Lqzl;[I)V

    .line 105
    .line 106
    .line 107
    monitor-enter p0

    .line 108
    :try_start_0
    iget-object v0, p0, Lhpn;->L:Lhpe;

    .line 109
    .line 110
    if-nez v0, :cond_0

    .line 111
    .line 112
    new-instance v0, Lhst;

    .line 113
    .line 114
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 115
    .line 116
    .line 117
    move-result-object v1

    .line 118
    invoke-direct {v0, v1}, Lhst;-><init>(Landroid/content/Context;)V

    .line 119
    .line 120
    .line 121
    iput-object v0, p0, Lhpn;->L:Lhpe;

    .line 122
    .line 123
    :cond_0
    monitor-exit p0

    .line 124
    return-void

    .line 125
    :goto_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 126
    throw v0

    .line 127
    :catchall_0
    move-exception v0

    .line 128
    goto :goto_0
.end method

.method public final j()Ljava/lang/String;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final k(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 1

    .line 1
    iput-object p1, p0, Lojv;->P:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    iput-boolean p2, p0, Lhpn;->g:Z

    .line 4
    .line 5
    iget-object v0, p0, Lhpn;->f:Landroid/view/inputmethod/EditorInfo;

    .line 6
    .line 7
    invoke-static {v0}, Lodi;->i(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    if-eqz p2, :cond_0

    .line 11
    .line 12
    iput-object p1, p0, Lhpn;->f:Landroid/view/inputmethod/EditorInfo;

    .line 13
    .line 14
    :cond_0
    iget-object p0, p0, Lhpn;->t:Lhzh;

    .line 15
    .line 16
    if-eqz p0, :cond_1

    .line 17
    .line 18
    invoke-virtual {p0, p1, p2}, Lhzh;->o(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 19
    .line 20
    .line 21
    :cond_1
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 22

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    invoke-virtual {v0}, Lojv;->ai()Z

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    const/4 v3, 0x0

    .line 10
    if-eqz v2, :cond_19

    .line 11
    .line 12
    iget-object v2, v1, Lojj;->b:[Lqey;

    .line 13
    .line 14
    if-eqz v2, :cond_19

    .line 15
    .line 16
    array-length v4, v2

    .line 17
    if-lez v4, :cond_19

    .line 18
    .line 19
    aget-object v2, v2, v3

    .line 20
    .line 21
    iget v4, v2, Lqey;->c:I

    .line 22
    .line 23
    const/16 v5, -0x27b7

    .line 24
    .line 25
    const-string v6, "consumeEvent"

    .line 26
    .line 27
    const-string v7, "com/google/android/apps/inputmethod/libs/jarvis/JarvisExtension"

    .line 28
    .line 29
    const/4 v8, 0x1

    .line 30
    const-string v9, "JarvisExtension.java"

    .line 31
    .line 32
    if-ne v4, v5, :cond_0

    .line 33
    .line 34
    sget-object v1, Lhpn;->a:Lxhg;

    .line 35
    .line 36
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    check-cast v1, Lxhd;

    .line 41
    .line 42
    const/16 v2, 0x4e2

    .line 43
    .line 44
    invoke-interface {v1, v7, v6, v2, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    check-cast v1, Lxhd;

    .line 49
    .line 50
    const-string v2, "JARVIS_RESET event received"

    .line 51
    .line 52
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    invoke-direct {v0}, Lhpn;->at()V

    .line 56
    .line 57
    .line 58
    goto/16 :goto_4

    .line 59
    .line 60
    :cond_0
    const v5, -0x9c4e

    .line 61
    .line 62
    .line 63
    if-ne v4, v5, :cond_2

    .line 64
    .line 65
    iget-object v1, v2, Lqey;->e:Ljava/lang/Object;

    .line 66
    .line 67
    instance-of v2, v1, Landroid/graphics/Bitmap;

    .line 68
    .line 69
    if-eqz v2, :cond_19

    .line 70
    .line 71
    check-cast v1, Landroid/graphics/Bitmap;

    .line 72
    .line 73
    iget-object v2, v0, Lhpn;->t:Lhzh;

    .line 74
    .line 75
    if-eqz v2, :cond_19

    .line 76
    .line 77
    iget-boolean v0, v0, Lhpn;->k:Z

    .line 78
    .line 79
    if-eqz v0, :cond_1

    .line 80
    .line 81
    invoke-virtual {v2, v1}, Lhzh;->v(Landroid/graphics/Bitmap;)V

    .line 82
    .line 83
    .line 84
    return v3

    .line 85
    :cond_1
    sget-object v0, Lhpn;->a:Lxhg;

    .line 86
    .line 87
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    check-cast v0, Lxhd;

    .line 92
    .line 93
    const/16 v1, 0x4ed

    .line 94
    .line 95
    invoke-interface {v0, v7, v6, v1, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 96
    .line 97
    .line 98
    move-result-object v0

    .line 99
    check-cast v0, Lxhd;

    .line 100
    .line 101
    const-string v1, "Ignoring screenshot received outside a Writing Tools session"

    .line 102
    .line 103
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 104
    .line 105
    .line 106
    return v3

    .line 107
    :cond_2
    const/16 v5, -0x27c6

    .line 108
    .line 109
    const/4 v6, 0x4

    .line 110
    const/4 v7, 0x0

    .line 111
    if-eq v4, v5, :cond_3

    .line 112
    .line 113
    const/16 v5, -0x27c8

    .line 114
    .line 115
    if-eq v4, v5, :cond_3

    .line 116
    .line 117
    const/16 v5, -0x27ca

    .line 118
    .line 119
    if-ne v4, v5, :cond_5

    .line 120
    .line 121
    move v4, v5

    .line 122
    :cond_3
    iget-object v5, v2, Lqey;->e:Ljava/lang/Object;

    .line 123
    .line 124
    instance-of v9, v5, Ljava/util/Map;

    .line 125
    .line 126
    if-eqz v9, :cond_5

    .line 127
    .line 128
    invoke-static {}, Lmtq;->y()Z

    .line 129
    .line 130
    .line 131
    move-result v1

    .line 132
    if-nez v1, :cond_4

    .line 133
    .line 134
    invoke-virtual {v0}, Lojv;->aj()Loki;

    .line 135
    .line 136
    .line 137
    move-result-object v1

    .line 138
    const/16 v2, -0x274c

    .line 139
    .line 140
    invoke-static {v2, v7}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 141
    .line 142
    .line 143
    move-result-object v2

    .line 144
    invoke-virtual {v1, v2}, Loki;->O(Lojj;)V

    .line 145
    .line 146
    .line 147
    :cond_4
    invoke-direct {v0}, Lhpn;->aq()V

    .line 148
    .line 149
    .line 150
    invoke-virtual {v0}, Lojv;->aj()Loki;

    .line 151
    .line 152
    .line 153
    move-result-object v0

    .line 154
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    new-instance v1, Lhiz;

    .line 158
    .line 159
    invoke-direct {v1, v0, v6}, Lhiz;-><init>(Ljava/lang/Object;I)V

    .line 160
    .line 161
    .line 162
    invoke-static {v5, v1}, Lfhf;->bE(Ljava/lang/Object;Ljava/util/function/Consumer;)V

    .line 163
    .line 164
    .line 165
    goto/16 :goto_4

    .line 166
    .line 167
    :cond_5
    const/16 v5, -0x27bb

    .line 168
    .line 169
    const v9, 0x7fffffff

    .line 170
    .line 171
    .line 172
    if-ne v4, v5, :cond_6

    .line 173
    .line 174
    invoke-virtual {v0}, Lojv;->aj()Loki;

    .line 175
    .line 176
    .line 177
    move-result-object v0

    .line 178
    new-instance v1, Lqey;

    .line 179
    .line 180
    const/16 v2, -0x27a7

    .line 181
    .line 182
    sget-object v3, Lhwl;->a:Lqge;

    .line 183
    .line 184
    invoke-direct {v1, v2, v7, v3, v9}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 185
    .line 186
    .line 187
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 188
    .line 189
    .line 190
    move-result-object v1

    .line 191
    invoke-virtual {v0, v1}, Loki;->O(Lojj;)V

    .line 192
    .line 193
    .line 194
    goto/16 :goto_4

    .line 195
    .line 196
    :cond_6
    const/16 v5, -0x27ef

    .line 197
    .line 198
    if-ne v4, v5, :cond_17

    .line 199
    .line 200
    iget-object v2, v2, Lqey;->e:Ljava/lang/Object;

    .line 201
    .line 202
    instance-of v4, v2, Ljava/util/Map;

    .line 203
    .line 204
    const-string v5, "trigger_info"

    .line 205
    .line 206
    if-eqz v4, :cond_a

    .line 207
    .line 208
    move-object v10, v2

    .line 209
    check-cast v10, Ljava/util/Map;

    .line 210
    .line 211
    const-string v11, "activation_source"

    .line 212
    .line 213
    invoke-interface {v10, v11}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 214
    .line 215
    .line 216
    move-result-object v11

    .line 217
    instance-of v12, v11, Lojw;

    .line 218
    .line 219
    if-eqz v12, :cond_7

    .line 220
    .line 221
    check-cast v11, Lojw;

    .line 222
    .line 223
    goto :goto_0

    .line 224
    :cond_7
    move-object v11, v7

    .line 225
    :goto_0
    invoke-interface {v10, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 226
    .line 227
    .line 228
    move-result-object v12

    .line 229
    instance-of v13, v12, Lrco;

    .line 230
    .line 231
    if-eqz v13, :cond_8

    .line 232
    .line 233
    check-cast v12, Lrco;

    .line 234
    .line 235
    goto :goto_1

    .line 236
    :cond_8
    move-object v12, v7

    .line 237
    :goto_1
    const-string v13, "writing_tool_style"

    .line 238
    .line 239
    invoke-interface {v10, v13}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 240
    .line 241
    .line 242
    move-result-object v10

    .line 243
    instance-of v13, v10, Lovu;

    .line 244
    .line 245
    if-eqz v13, :cond_9

    .line 246
    .line 247
    check-cast v10, Lovu;

    .line 248
    .line 249
    move-object v13, v10

    .line 250
    goto :goto_2

    .line 251
    :cond_9
    move-object v13, v7

    .line 252
    goto :goto_2

    .line 253
    :cond_a
    move-object v11, v7

    .line 254
    move-object v12, v11

    .line 255
    move-object v13, v12

    .line 256
    :goto_2
    if-nez v12, :cond_b

    .line 257
    .line 258
    move-object v10, v7

    .line 259
    goto :goto_3

    .line 260
    :cond_b
    iget-object v10, v12, Lrco;->c:Lpgo;

    .line 261
    .line 262
    :goto_3
    sget-object v14, Lojw;->g:Lojw;

    .line 263
    .line 264
    if-eq v11, v14, :cond_c

    .line 265
    .line 266
    sget-object v14, Lojw;->i:Lojw;

    .line 267
    .line 268
    if-ne v11, v14, :cond_d

    .line 269
    .line 270
    :cond_c
    if-eqz v10, :cond_d

    .line 271
    .line 272
    invoke-virtual {v10}, Lpgo;->q()Z

    .line 273
    .line 274
    .line 275
    move-result v11

    .line 276
    if-eqz v11, :cond_10

    .line 277
    .line 278
    :cond_d
    invoke-interface {v0, v8, v3}, Lhwf;->A(ZZ)Lwrl;

    .line 279
    .line 280
    .line 281
    move-result-object v3

    .line 282
    iget-object v11, v3, Lwrl;->a:Ljava/lang/Object;

    .line 283
    .line 284
    check-cast v11, Lpgo;

    .line 285
    .line 286
    invoke-virtual {v11}, Lpgo;->q()Z

    .line 287
    .line 288
    .line 289
    move-result v14

    .line 290
    if-eqz v14, :cond_e

    .line 291
    .line 292
    if-eqz v10, :cond_e

    .line 293
    .line 294
    invoke-virtual {v10}, Lpgo;->q()Z

    .line 295
    .line 296
    .line 297
    move-result v14

    .line 298
    if-eqz v14, :cond_10

    .line 299
    .line 300
    :cond_e
    invoke-static {v12}, Lrco;->r(Lrco;)Lrcm;

    .line 301
    .line 302
    .line 303
    move-result-object v10

    .line 304
    invoke-virtual {v10, v11}, Lrcm;->k(Lpgo;)V

    .line 305
    .line 306
    .line 307
    iget-object v3, v3, Lwrl;->b:Ljava/lang/Object;

    .line 308
    .line 309
    check-cast v3, Lj$/util/Optional;

    .line 310
    .line 311
    invoke-virtual {v10, v3}, Lrcm;->e(Lj$/util/Optional;)V

    .line 312
    .line 313
    .line 314
    invoke-virtual {v10}, Lrcm;->a()Lrco;

    .line 315
    .line 316
    .line 317
    move-result-object v12

    .line 318
    if-eqz v4, :cond_f

    .line 319
    .line 320
    check-cast v2, Ljava/util/Map;

    .line 321
    .line 322
    new-instance v3, Ljava/util/LinkedHashMap;

    .line 323
    .line 324
    invoke-direct {v3, v2}, Ljava/util/LinkedHashMap;-><init>(Ljava/util/Map;)V

    .line 325
    .line 326
    .line 327
    invoke-interface {v3, v5, v12}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 328
    .line 329
    .line 330
    move-object v2, v3

    .line 331
    :cond_f
    move-object v10, v11

    .line 332
    :cond_10
    iget-object v3, v12, Lrco;->a:Lxtw;

    .line 333
    .line 334
    sget-object v4, Lxtw;->t:Lxtw;

    .line 335
    .line 336
    if-eq v3, v4, :cond_12

    .line 337
    .line 338
    invoke-virtual {v0, v12}, Lhpn;->V(Lrco;)V

    .line 339
    .line 340
    .line 341
    iget-object v3, v0, Lhpn;->t:Lhzh;

    .line 342
    .line 343
    if-eqz v3, :cond_11

    .line 344
    .line 345
    iget-object v4, v12, Lrco;->h:Lwyx;

    .line 346
    .line 347
    invoke-static {v4, v7}, Lwcs;->ay(Ljava/lang/Iterable;Ljava/lang/Object;)Ljava/lang/Object;

    .line 348
    .line 349
    .line 350
    move-result-object v4

    .line 351
    check-cast v4, Landroid/graphics/Bitmap;

    .line 352
    .line 353
    invoke-virtual {v3, v4}, Lhzh;->v(Landroid/graphics/Bitmap;)V

    .line 354
    .line 355
    .line 356
    :cond_11
    invoke-direct {v0}, Lhpn;->aq()V

    .line 357
    .line 358
    .line 359
    :cond_12
    invoke-virtual {v10}, Lpgo;->q()Z

    .line 360
    .line 361
    .line 362
    move-result v3

    .line 363
    if-nez v3, :cond_13

    .line 364
    .line 365
    invoke-virtual {v10}, Lpgo;->toString()Ljava/lang/String;

    .line 366
    .line 367
    .line 368
    move-result-object v3

    .line 369
    invoke-virtual {v3}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 370
    .line 371
    .line 372
    move-result-object v3

    .line 373
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 374
    .line 375
    .line 376
    move-result v3

    .line 377
    if-eqz v3, :cond_15

    .line 378
    .line 379
    :cond_13
    iput-object v10, v0, Lhpn;->y:Lpgo;

    .line 380
    .line 381
    invoke-virtual {v0}, Lhpn;->t()Landroid/content/Context;

    .line 382
    .line 383
    .line 384
    move-result-object v10

    .line 385
    invoke-virtual {v0}, Lojv;->aj()Loki;

    .line 386
    .line 387
    .line 388
    move-result-object v3

    .line 389
    invoke-virtual {v3}, Loki;->ay()Z

    .line 390
    .line 391
    .line 392
    move-result v3

    .line 393
    invoke-static {v3}, Lhwk;->a(Z)Z

    .line 394
    .line 395
    .line 396
    move-result v3

    .line 397
    if-eqz v3, :cond_15

    .line 398
    .line 399
    iget-boolean v3, v0, Lhpn;->i:Z

    .line 400
    .line 401
    if-nez v3, :cond_16

    .line 402
    .line 403
    sget-object v3, Loum;->am:Lomh;

    .line 404
    .line 405
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 406
    .line 407
    .line 408
    move-result-object v3

    .line 409
    check-cast v3, Ljava/lang/Boolean;

    .line 410
    .line 411
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 412
    .line 413
    .line 414
    move-result v3

    .line 415
    if-eqz v3, :cond_14

    .line 416
    .line 417
    iget-boolean v3, v0, Lhpn;->g:Z

    .line 418
    .line 419
    if-eqz v3, :cond_14

    .line 420
    .line 421
    iget-boolean v3, v0, Lhpn;->p:Z

    .line 422
    .line 423
    if-eqz v3, :cond_14

    .line 424
    .line 425
    iget-object v3, v0, Lhpn;->t:Lhzh;

    .line 426
    .line 427
    if-eqz v3, :cond_14

    .line 428
    .line 429
    sget-object v3, Loum;->U:Lomh;

    .line 430
    .line 431
    invoke-static {v3}, Lrfj;->a(Lomh;)Lrfj;

    .line 432
    .line 433
    .line 434
    move-result-object v3

    .line 435
    invoke-virtual {v3}, Lrfj;->m()Z

    .line 436
    .line 437
    .line 438
    move-result v3

    .line 439
    if-eqz v3, :cond_14

    .line 440
    .line 441
    iget-object v3, v0, Lhpn;->t:Lhzh;

    .line 442
    .line 443
    sget-object v4, Lova;->b:Lova;

    .line 444
    .line 445
    new-instance v5, Lxev;

    .line 446
    .line 447
    invoke-direct {v5, v4}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 448
    .line 449
    .line 450
    invoke-virtual {v3, v12, v5}, Lhzh;->x(Lrco;Lxaf;)Z

    .line 451
    .line 452
    .line 453
    move-result v4

    .line 454
    if-nez v4, :cond_15

    .line 455
    .line 456
    iget-object v4, v3, Lhzh;->j:Liax;

    .line 457
    .line 458
    invoke-virtual {v3, v5}, Lhzh;->d(Lxaf;)Lxaf;

    .line 459
    .line 460
    .line 461
    move-result-object v5

    .line 462
    new-instance v11, Lhze;

    .line 463
    .line 464
    invoke-direct {v11, v3, v8}, Lhze;-><init>(Ljava/lang/Object;I)V

    .line 465
    .line 466
    .line 467
    const-string v3, "requestSuggestionTypes"

    .line 468
    .line 469
    invoke-static {v5, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 470
    .line 471
    .line 472
    invoke-virtual {v4, v12}, Liax;->a(Lrco;)Lrco;

    .line 473
    .line 474
    .line 475
    move-result-object v3

    .line 476
    iget-object v14, v3, Lrco;->a:Lxtw;

    .line 477
    .line 478
    invoke-virtual {v4, v14, v3, v5, v11}, Liax;->d(Lxtw;Lrco;Lxaf;Ljava/util/function/BooleanSupplier;)Z

    .line 479
    .line 480
    .line 481
    move-result v3

    .line 482
    if-nez v3, :cond_15

    .line 483
    .line 484
    :cond_14
    iget-boolean v11, v0, Lhpn;->g:Z

    .line 485
    .line 486
    sget-object v14, Lxrt;->a:Lxrt;

    .line 487
    .line 488
    invoke-virtual {v0}, Lhpn;->Y()Z

    .line 489
    .line 490
    .line 491
    move-result v16

    .line 492
    invoke-static {}, Lhqa;->d()Z

    .line 493
    .line 494
    .line 495
    move-result v17

    .line 496
    invoke-virtual {v0}, Lojv;->aj()Loki;

    .line 497
    .line 498
    .line 499
    move-result-object v3

    .line 500
    invoke-virtual {v3}, Loki;->l()Landroid/view/View;

    .line 501
    .line 502
    .line 503
    move-result-object v19

    .line 504
    iget v3, v0, Lhpn;->l:I

    .line 505
    .line 506
    invoke-virtual {v0}, Lojv;->aj()Loki;

    .line 507
    .line 508
    .line 509
    move-result-object v4

    .line 510
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 511
    .line 512
    .line 513
    new-instance v5, Lhiz;

    .line 514
    .line 515
    invoke-direct {v5, v4, v6}, Lhiz;-><init>(Ljava/lang/Object;I)V

    .line 516
    .line 517
    .line 518
    const/4 v15, 0x0

    .line 519
    const/16 v18, 0x0

    .line 520
    .line 521
    move/from16 v20, v3

    .line 522
    .line 523
    move-object/from16 v21, v5

    .line 524
    .line 525
    invoke-static/range {v10 .. v21}, Lhqa;->e(Landroid/content/Context;ZLrco;Lovu;Lxrt;ZZZZLandroid/view/View;ILjava/util/function/Consumer;)Z

    .line 526
    .line 527
    .line 528
    move-result v3

    .line 529
    if-nez v3, :cond_16

    .line 530
    .line 531
    :cond_15
    invoke-virtual {v0}, Lhpn;->M()V

    .line 532
    .line 533
    .line 534
    iput-boolean v8, v0, Lhpn;->k:Z

    .line 535
    .line 536
    invoke-virtual {v0}, Lojv;->aj()Loki;

    .line 537
    .line 538
    .line 539
    move-result-object v0

    .line 540
    invoke-static {v1}, Lojj;->c(Lojj;)Lojj;

    .line 541
    .line 542
    .line 543
    move-result-object v1

    .line 544
    new-instance v3, Lqey;

    .line 545
    .line 546
    new-instance v4, Lqgf;

    .line 547
    .line 548
    sget-object v5, Lhwl;->a:Lqge;

    .line 549
    .line 550
    invoke-direct {v4, v5, v2}, Lqgf;-><init>(Lqge;Ljava/lang/Object;)V

    .line 551
    .line 552
    .line 553
    const/16 v2, -0x27d6

    .line 554
    .line 555
    invoke-direct {v3, v2, v7, v4, v9}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 556
    .line 557
    .line 558
    invoke-virtual {v1, v3}, Lojj;->o(Lqey;)V

    .line 559
    .line 560
    .line 561
    invoke-virtual {v0, v1}, Loki;->O(Lojj;)V

    .line 562
    .line 563
    .line 564
    :cond_16
    :goto_4
    move v3, v8

    .line 565
    goto :goto_6

    .line 566
    :cond_17
    iget-object v0, v0, Lhpn;->h:Ljava/util/Set;

    .line 567
    .line 568
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 569
    .line 570
    .line 571
    move-result-object v0

    .line 572
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 573
    .line 574
    .line 575
    move-result v2

    .line 576
    move v4, v3

    .line 577
    :goto_5
    if-ge v3, v2, :cond_18

    .line 578
    .line 579
    invoke-interface {v0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 580
    .line 581
    .line 582
    move-result-object v5

    .line 583
    check-cast v5, Lhwd;

    .line 584
    .line 585
    invoke-interface {v5, v1}, Lhwd;->m(Lojj;)Z

    .line 586
    .line 587
    .line 588
    move-result v5

    .line 589
    or-int/2addr v4, v5

    .line 590
    add-int/lit8 v3, v3, 0x1

    .line 591
    .line 592
    goto :goto_5

    .line 593
    :cond_18
    move v3, v4

    .line 594
    :cond_19
    :goto_6
    return v3
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final t()Landroid/content/Context;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lojv;->ag()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    :cond_0
    return-object v0
.end method

.method public final u(Ljava/lang/CharSequence;Ljava/lang/CharSequence;I)Landroid/text/Spannable;
    .locals 6

    .line 1
    iget-object v0, p0, Lhpn;->x:Lhem;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    new-instance v3, Lhpt;

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    invoke-direct {v3, p0, v1}, Lhpt;-><init>(Ljava/lang/Object;I)V

    .line 9
    .line 10
    .line 11
    iget-object v5, p0, Lhpn;->K:Lskw;

    .line 12
    .line 13
    move-object v1, p1

    .line 14
    move-object v2, p2

    .line 15
    move v4, p3

    .line 16
    invoke-interface/range {v0 .. v5}, Lhem;->e(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/util/function/Supplier;ILskw;)Landroid/text/Spannable;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    move-object v2, p2

    .line 22
    new-instance p0, Landroid/text/SpannableString;

    .line 23
    .line 24
    invoke-direct {p0, v2}, Landroid/text/SpannableString;-><init>(Ljava/lang/CharSequence;)V

    .line 25
    .line 26
    .line 27
    :goto_0
    return-object p0
.end method

.method public final declared-synchronized v()Lhpe;
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lhpn;->L:Lhpe;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    monitor-exit p0

    .line 5
    return-object v0

    .line 6
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 7
    throw v0

    .line 8
    :catchall_0
    move-exception v0

    .line 9
    goto :goto_0
.end method

.method public final w()Lpfx;
    .locals 0

    .line 1
    iget-boolean p0, p0, Lhpn;->m:Z

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-static {}, Lpgm;->c()Lpfx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-static {}, Lpgm;->a()Lpfx;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    :goto_0
    return-object p0
.end method

.method public final x(Z)Lpgo;
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-interface {p0, p1, v0}, Lhwf;->A(ZZ)Lwrl;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    iget-object p0, p0, Lwrl;->a:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast p0, Lpgo;

    .line 9
    .line 10
    return-object p0
.end method

.method public final y()Lqxf;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Loki;->E()Lqxf;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final z()Lrco;
    .locals 0

    .line 1
    iget-object p0, p0, Lhpn;->t:Lhzh;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lhzh;->c()Lrco;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return-object p0
.end method
