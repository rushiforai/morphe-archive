.class public Lpki;
.super Landroid/inputmethodservice/InputMethodService;
.source "PG"

# interfaces
.implements Lpjg;
.implements Lpkr;
.implements Lpeb;
.implements Lokd;
.implements Lqxp;
.implements Lpec;
.implements Lpfs;


# static fields
.field private static final a:Locc;

.field private static final b:Lomh;

.field private static final c:Ljava/util/concurrent/atomic/AtomicReference;

.field public static final d:Lxhg;

.field public static final e:Locc;

.field public static final f:Lomh;

.field public static final g:Lomh;

.field static final h:Lomh;


# instance fields
.field public A:Ljava/lang/String;

.field public B:Lqyc;

.field public C:Z

.field public final D:Lpox;

.field public E:Z

.field public F:Z

.field public final G:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public H:Lqpd;

.field public I:Lokm;

.field public final J:Lpwo;

.field public K:Lpho;

.field public final L:Lphe;

.field public final M:Lnhp;

.field public final N:Lqpl;

.field public final O:Lqpl;

.field public final P:Lpkv;

.field public final Q:Lpku;

.field public R:Lpkm;

.field public final S:Lqco;

.field public final T:Locb;

.field public final U:Lpjf;

.field public final V:Lqpd;

.field public final W:Lpmf;

.field public final X:Lpks;

.field public Y:Ltsg;

.field public final Z:Lmtr;

.field public final aa:Lmtr;

.field private volatile ab:Lrre;

.field private ac:Landroid/view/LayoutInflater;

.field private ad:Z

.field private ae:Z

.field private final af:Landroid/content/res/Configuration;

.field private ag:Landroid/content/Context;

.field private ah:I

.field private ai:Lpnt;

.field private final aj:Lnqh;

.field private final ak:Lpky;

.field private final al:Lpkj;

.field private am:Lpkk;

.field private an:I

.field private ao:I

.field private ap:I

.field private aq:I

.field private final ar:Landroid/graphics/Region;

.field private as:Z

.field public i:Lpdu;

.field public final j:Lppu;

.field public k:Lcom/google/android/libraries/inputmethod/inputview/InputView;

.field protected l:Lqzm;

.field public m:Lpiq;

.field protected n:Lskr;

.field public o:Z

.field public p:Lmqv;

.field public q:Ljava/lang/CharSequence;

.field public r:Lycb;

.field public s:Z

.field public final t:Lpfw;

.field public final u:Lpfg;

.field public final v:Lpfw;

.field public final w:Lpfg;

.field public x:Lpfw;

.field public final y:Landroid/content/res/Configuration;

.field public z:Landroid/content/Context;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lpki;->d:Lxhg;

    .line 8
    .line 9
    new-instance v0, Locc;

    .line 10
    .line 11
    const-string v1, "InputMethodService"

    .line 12
    .line 13
    invoke-direct {v0, v1}, Locc;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    sput-object v0, Lpki;->e:Locc;

    .line 17
    .line 18
    new-instance v0, Locc;

    .line 19
    .line 20
    const-string v1, "StartInputHistory"

    .line 21
    .line 22
    invoke-direct {v0, v1}, Locc;-><init>(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lpki;->a:Locc;

    .line 26
    .line 27
    const-string v0, "reset_input_view_while_keyboard_is_not_shown"

    .line 28
    .line 29
    const/4 v1, 0x0

    .line 30
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    sput-object v0, Lpki;->f:Lomh;

    .line 35
    .line 36
    const-string v0, "fix_content_capture_leak"

    .line 37
    .line 38
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    sput-object v0, Lpki;->g:Lomh;

    .line 43
    .line 44
    const-string v0, "show_dummy_ic_toast"

    .line 45
    .line 46
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    sput-object v0, Lpki;->b:Lomh;

    .line 51
    .line 52
    const-string v0, "trigger_reset_input_view"

    .line 53
    .line 54
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    invoke-static {v0}, Lply;->c(Lomh;)V

    .line 59
    .line 60
    .line 61
    sput-object v0, Lpki;->h:Lomh;

    .line 62
    .line 63
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 64
    .line 65
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    .line 66
    .line 67
    .line 68
    sput-object v0, Lpki;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 69
    .line 70
    return-void
.end method

.method public constructor <init>()V
    .locals 7

    .line 1
    invoke-direct {p0}, Landroid/inputmethodservice/InputMethodService;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lpdu;->a:Lpdu;

    .line 5
    .line 6
    iput-object v0, p0, Lpki;->i:Lpdu;

    .line 7
    .line 8
    new-instance v0, Lppu;

    .line 9
    .line 10
    invoke-direct {v0}, Lppu;-><init>()V

    .line 11
    .line 12
    .line 13
    iput-object v0, p0, Lpki;->j:Lppu;

    .line 14
    .line 15
    const/4 v0, 0x1

    .line 16
    invoke-direct {p0, v0}, Lpki;->F(Z)Lpfw;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    iput-object v0, p0, Lpki;->t:Lpfw;

    .line 21
    .line 22
    new-instance v1, Lpez;

    .line 23
    .line 24
    sget-object v2, Lpgb;->b:Lpgb;

    .line 25
    .line 26
    new-instance v3, Lwza;

    .line 27
    .line 28
    const/4 v4, 0x4

    .line 29
    invoke-direct {v3, v4}, Lwza;-><init>(I)V

    .line 30
    .line 31
    .line 32
    invoke-static {v2, v3}, Lpjh;->k(Lpgb;Lwza;)Lpgc;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    invoke-direct {v1, v3, v0}, Lpez;-><init>(Lpgc;Lpfw;)V

    .line 37
    .line 38
    .line 39
    iput-object v1, p0, Lpki;->u:Lpfg;

    .line 40
    .line 41
    const/4 v1, 0x0

    .line 42
    invoke-direct {p0, v1}, Lpki;->F(Z)Lpfw;

    .line 43
    .line 44
    .line 45
    move-result-object v3

    .line 46
    iput-object v3, p0, Lpki;->v:Lpfw;

    .line 47
    .line 48
    new-instance v5, Lpez;

    .line 49
    .line 50
    new-instance v6, Lwza;

    .line 51
    .line 52
    invoke-direct {v6, v4}, Lwza;-><init>(I)V

    .line 53
    .line 54
    .line 55
    invoke-static {v2, v6}, Lpjh;->k(Lpgb;Lwza;)Lpgc;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    invoke-direct {v5, v2, v3}, Lpez;-><init>(Lpgc;Lpfw;)V

    .line 60
    .line 61
    .line 62
    iput-object v5, p0, Lpki;->w:Lpfg;

    .line 63
    .line 64
    iput-object v0, p0, Lpki;->x:Lpfw;

    .line 65
    .line 66
    new-instance v2, Landroid/content/res/Configuration;

    .line 67
    .line 68
    invoke-direct {v2}, Landroid/content/res/Configuration;-><init>()V

    .line 69
    .line 70
    .line 71
    iput-object v2, p0, Lpki;->af:Landroid/content/res/Configuration;

    .line 72
    .line 73
    new-instance v2, Landroid/content/res/Configuration;

    .line 74
    .line 75
    invoke-direct {v2}, Landroid/content/res/Configuration;-><init>()V

    .line 76
    .line 77
    .line 78
    iput-object v2, p0, Lpki;->y:Landroid/content/res/Configuration;

    .line 79
    .line 80
    new-instance v2, Lpkb;

    .line 81
    .line 82
    invoke-direct {v2, p0}, Lpkb;-><init>(Lpki;)V

    .line 83
    .line 84
    .line 85
    iput-object v2, p0, Lpki;->D:Lpox;

    .line 86
    .line 87
    new-instance v2, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 88
    .line 89
    invoke-direct {v2}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>()V

    .line 90
    .line 91
    .line 92
    iput-object v2, p0, Lpki;->G:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 93
    .line 94
    sget-object v2, Lokm;->n:Lokm;

    .line 95
    .line 96
    iput-object v2, p0, Lpki;->I:Lokm;

    .line 97
    .line 98
    new-instance v2, Lpwo;

    .line 99
    .line 100
    invoke-direct {v2}, Lpwo;-><init>()V

    .line 101
    .line 102
    .line 103
    iput-object v2, p0, Lpki;->J:Lpwo;

    .line 104
    .line 105
    new-instance v2, Lpkc;

    .line 106
    .line 107
    invoke-direct {v2, p0}, Lpkc;-><init>(Lpki;)V

    .line 108
    .line 109
    .line 110
    iput-object v2, p0, Lpki;->L:Lphe;

    .line 111
    .line 112
    new-instance v2, Lpkd;

    .line 113
    .line 114
    invoke-direct {v2, p0}, Lpkd;-><init>(Lpki;)V

    .line 115
    .line 116
    .line 117
    iput-object v2, p0, Lpki;->M:Lnhp;

    .line 118
    .line 119
    new-instance v2, Lnqh;

    .line 120
    .line 121
    invoke-direct {v2}, Lnqh;-><init>()V

    .line 122
    .line 123
    .line 124
    iput-object v2, p0, Lpki;->aj:Lnqh;

    .line 125
    .line 126
    new-instance v2, Lizi;

    .line 127
    .line 128
    invoke-direct {v2, p0, v4}, Lizi;-><init>(Ljava/lang/Object;I)V

    .line 129
    .line 130
    .line 131
    iput-object v2, p0, Lpki;->N:Lqpl;

    .line 132
    .line 133
    new-instance v2, Lizi;

    .line 134
    .line 135
    const/4 v4, 0x5

    .line 136
    invoke-direct {v2, p0, v4}, Lizi;-><init>(Ljava/lang/Object;I)V

    .line 137
    .line 138
    .line 139
    iput-object v2, p0, Lpki;->O:Lqpl;

    .line 140
    .line 141
    new-instance v2, Lmtr;

    .line 142
    .line 143
    const/16 v4, 0xa

    .line 144
    .line 145
    invoke-direct {v2, p0, v4}, Lmtr;-><init>(Lpki;I)V

    .line 146
    .line 147
    .line 148
    iput-object v2, p0, Lpki;->Z:Lmtr;

    .line 149
    .line 150
    new-instance v2, Lpkv;

    .line 151
    .line 152
    invoke-direct {v2}, Lpkv;-><init>()V

    .line 153
    .line 154
    .line 155
    iput-object v2, p0, Lpki;->P:Lpkv;

    .line 156
    .line 157
    new-instance v2, Lpku;

    .line 158
    .line 159
    invoke-direct {v2}, Lpku;-><init>()V

    .line 160
    .line 161
    .line 162
    iput-object v2, p0, Lpki;->Q:Lpku;

    .line 163
    .line 164
    new-instance v2, Lmtr;

    .line 165
    .line 166
    const/16 v4, 0xb

    .line 167
    .line 168
    const/4 v5, 0x0

    .line 169
    invoke-direct {v2, p0, v4, v5}, Lmtr;-><init>(Lpki;I[B)V

    .line 170
    .line 171
    .line 172
    iput-object v2, p0, Lpki;->aa:Lmtr;

    .line 173
    .line 174
    new-instance v2, Lpke;

    .line 175
    .line 176
    invoke-direct {v2, p0}, Lpke;-><init>(Lpki;)V

    .line 177
    .line 178
    .line 179
    iput-object v2, p0, Lpki;->S:Lqco;

    .line 180
    .line 181
    new-instance v2, Locb;

    .line 182
    .line 183
    invoke-direct {v2}, Locb;-><init>()V

    .line 184
    .line 185
    .line 186
    iput-object v2, p0, Lpki;->T:Locb;

    .line 187
    .line 188
    new-instance v2, Lpjf;

    .line 189
    .line 190
    sget v4, Lqht;->a:I

    .line 191
    .line 192
    sget-object v4, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 193
    .line 194
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 195
    .line 196
    .line 197
    move-result-object v5

    .line 198
    check-cast v5, Lqhw;

    .line 199
    .line 200
    invoke-direct {v2, v0, v3, v5}, Lpjf;-><init>(Lpfw;Lpfw;Lqhw;)V

    .line 201
    .line 202
    .line 203
    iput-object v2, p0, Lpki;->U:Lpjf;

    .line 204
    .line 205
    new-instance v0, Lnuc;

    .line 206
    .line 207
    const/16 v2, 0x10

    .line 208
    .line 209
    invoke-direct {v0, p0, v2}, Lnuc;-><init>(Ljava/lang/Object;I)V

    .line 210
    .line 211
    .line 212
    new-instance v3, Lnuc;

    .line 213
    .line 214
    invoke-direct {v3, p0, v2}, Lnuc;-><init>(Ljava/lang/Object;I)V

    .line 215
    .line 216
    .line 217
    sget-object v2, Lrjb;->a:Lqpc;

    .line 218
    .line 219
    sget-object v5, Lqpg;->a:Ljava/util/Map;

    .line 220
    .line 221
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 222
    .line 223
    .line 224
    move-result-object v2

    .line 225
    new-instance v5, Lqpf;

    .line 226
    .line 227
    invoke-direct {v5, v1, v0, v3, v2}, Lqpf;-><init>(ZLjava/lang/Runnable;Ljava/lang/Runnable;Ljava/lang/Class;)V

    .line 228
    .line 229
    .line 230
    iput-object v5, p0, Lpki;->V:Lqpd;

    .line 231
    .line 232
    new-instance v0, Lpmf;

    .line 233
    .line 234
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 235
    .line 236
    .line 237
    move-result-object v2

    .line 238
    check-cast v2, Lqhw;

    .line 239
    .line 240
    invoke-direct {v0, v2}, Lpmf;-><init>(Lqhw;)V

    .line 241
    .line 242
    .line 243
    iput-object v0, p0, Lpki;->W:Lpmf;

    .line 244
    .line 245
    new-instance v0, Lpks;

    .line 246
    .line 247
    invoke-direct {v0, p0}, Lpks;-><init>(Lpkr;)V

    .line 248
    .line 249
    .line 250
    iput-object v0, p0, Lpki;->X:Lpks;

    .line 251
    .line 252
    new-instance v0, Lpky;

    .line 253
    .line 254
    invoke-direct {v0}, Lpky;-><init>()V

    .line 255
    .line 256
    .line 257
    iput-object v0, p0, Lpki;->ak:Lpky;

    .line 258
    .line 259
    new-instance v0, Lpkj;

    .line 260
    .line 261
    invoke-direct {v0}, Lpkj;-><init>()V

    .line 262
    .line 263
    .line 264
    iput-object v0, p0, Lpki;->al:Lpkj;

    .line 265
    .line 266
    const/4 v0, -0x1

    .line 267
    iput v0, p0, Lpki;->an:I

    .line 268
    .line 269
    iput v0, p0, Lpki;->ao:I

    .line 270
    .line 271
    iput v0, p0, Lpki;->ap:I

    .line 272
    .line 273
    iput v0, p0, Lpki;->aq:I

    .line 274
    .line 275
    new-instance v0, Landroid/graphics/Region;

    .line 276
    .line 277
    invoke-direct {v0}, Landroid/graphics/Region;-><init>()V

    .line 278
    .line 279
    .line 280
    iput-object v0, p0, Lpki;->ar:Landroid/graphics/Region;

    .line 281
    .line 282
    iput-boolean v1, p0, Lpki;->as:Z

    .line 283
    .line 284
    return-void
.end method

.method private final F(Z)Lpfw;
    .locals 8

    .line 1
    new-instance v1, Lvvk;

    .line 2
    .line 3
    invoke-direct {v1, p0, p1}, Lvvk;-><init>(Lpki;Z)V

    .line 4
    .line 5
    .line 6
    new-instance v2, Lpkf;

    .line 7
    .line 8
    invoke-direct {v2, p0, p1}, Lpkf;-><init>(Lpki;Z)V

    .line 9
    .line 10
    .line 11
    new-instance v0, Lpfw;

    .line 12
    .line 13
    if-eqz p1, :cond_0

    .line 14
    .line 15
    new-instance v3, Louh;

    .line 16
    .line 17
    const/4 v4, 0x3

    .line 18
    invoke-direct {v3, p0, v4}, Louh;-><init>(Ljava/lang/Object;I)V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    new-instance v3, Lpjz;

    .line 23
    .line 24
    const/4 v4, 0x0

    .line 25
    invoke-direct {v3, p0, v4}, Lpjz;-><init>(Ljava/lang/Object;I)V

    .line 26
    .line 27
    .line 28
    :goto_0
    new-instance v4, Lsqe;

    .line 29
    .line 30
    invoke-direct {v4, p0}, Lsqe;-><init>(Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    sget v5, Lqht;->a:I

    .line 34
    .line 35
    sget-object v5, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 36
    .line 37
    invoke-virtual {v5}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v5

    .line 41
    check-cast v5, Lqhw;

    .line 42
    .line 43
    if-nez p1, :cond_1

    .line 44
    .line 45
    new-instance v6, Lyaw;

    .line 46
    .line 47
    invoke-direct {v6}, Lyaw;-><init>()V

    .line 48
    .line 49
    .line 50
    goto :goto_1

    .line 51
    :cond_1
    new-instance v6, Lpfb;

    .line 52
    .line 53
    invoke-direct {v6}, Lpfb;-><init>()V

    .line 54
    .line 55
    .line 56
    :goto_1
    move v7, p1

    .line 57
    invoke-direct/range {v0 .. v7}, Lpfw;-><init>(Lvvk;Lpkf;Ljava/util/function/Consumer;Lsqe;Lqhw;Lyce;Z)V

    .line 58
    .line 59
    .line 60
    if-eqz v7, :cond_2

    .line 61
    .line 62
    sget-object p1, Lpki;->e:Locc;

    .line 63
    .line 64
    const-string v1, "setInputConnectionProvider()"

    .line 65
    .line 66
    invoke-virtual {p1, v1}, Locc;->a(Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    invoke-virtual {v0, p0}, Lpfw;->n(Lpfs;)V

    .line 70
    .line 71
    .line 72
    :cond_2
    return-object v0
.end method

.method static bridge synthetic aF(Lpki;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lpki;->r:Lycb;

    .line 3
    .line 4
    return-void
.end method

.method private final aG()Lpgo;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lpki;->ai()Lpfg;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const/4 v0, -0x1

    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-interface {p0, v0, v0, v1}, Lpfg;->m(III)Lpgo;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method private final aH()V
    .locals 9

    .line 1
    iget-boolean v0, p0, Lpki;->E:Z

    .line 2
    .line 3
    if-nez v0, :cond_3

    .line 4
    .line 5
    iget-boolean v0, p0, Lpki;->o:Z

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0, v1}, Lpki;->onFinishInputView(Z)V

    .line 11
    .line 12
    .line 13
    :cond_0
    invoke-virtual {p0}, Lpki;->onFinishInput()V

    .line 14
    .line 15
    .line 16
    sget-object v0, Lpki;->d:Lxhg;

    .line 17
    .line 18
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    check-cast v2, Lxhd;

    .line 23
    .line 24
    const/16 v3, 0x485

    .line 25
    .line 26
    const-string v4, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 27
    .line 28
    const-string v5, "performDestroy"

    .line 29
    .line 30
    const-string v6, "GoogleInputMethodService.java"

    .line 31
    .line 32
    invoke-interface {v2, v4, v5, v3, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    check-cast v2, Lxhd;

    .line 37
    .line 38
    invoke-interface {v2}, Lxhd;->r()V

    .line 39
    .line 40
    .line 41
    iget-object v2, p0, Lpki;->Y:Ltsg;

    .line 42
    .line 43
    if-eqz v2, :cond_1

    .line 44
    .line 45
    invoke-virtual {v2}, Ltsg;->f()V

    .line 46
    .line 47
    .line 48
    :cond_1
    iget-object v2, p0, Lpki;->L:Lphe;

    .line 49
    .line 50
    invoke-virtual {v2}, Lphe;->h()V

    .line 51
    .line 52
    .line 53
    iget-object v2, p0, Lpki;->aa:Lmtr;

    .line 54
    .line 55
    const-class v3, Lply;

    .line 56
    .line 57
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 58
    .line 59
    .line 60
    move-result-object v7

    .line 61
    invoke-virtual {v7, v2, v3}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 62
    .line 63
    .line 64
    iget-object v2, p0, Lpki;->S:Lqco;

    .line 65
    .line 66
    invoke-virtual {v2}, Lqco;->e()V

    .line 67
    .line 68
    .line 69
    iget-object v2, p0, Lpki;->V:Lqpd;

    .line 70
    .line 71
    invoke-virtual {v2}, Lqpd;->g()V

    .line 72
    .line 73
    .line 74
    iget-object v2, p0, Lpki;->M:Lnhp;

    .line 75
    .line 76
    invoke-virtual {v2}, Lnhp;->e()V

    .line 77
    .line 78
    .line 79
    iget-object v2, p0, Lpki;->Z:Lmtr;

    .line 80
    .line 81
    const-class v3, Lplt;

    .line 82
    .line 83
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 84
    .line 85
    .line 86
    move-result-object v7

    .line 87
    invoke-virtual {v7, v2, v3}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 88
    .line 89
    .line 90
    const/4 v2, 0x4

    .line 91
    new-array v2, v2, [Lqpc;

    .line 92
    .line 93
    sget-object v3, Lpmd;->a:Lqpc;

    .line 94
    .line 95
    const/4 v7, 0x0

    .line 96
    aput-object v3, v2, v7

    .line 97
    .line 98
    sget-object v3, Lpmd;->b:Lqpc;

    .line 99
    .line 100
    aput-object v3, v2, v1

    .line 101
    .line 102
    const/4 v3, 0x2

    .line 103
    sget-object v8, Lpmd;->c:Lqpc;

    .line 104
    .line 105
    aput-object v8, v2, v3

    .line 106
    .line 107
    const/4 v3, 0x3

    .line 108
    sget-object v8, Lpmd;->d:Lqpc;

    .line 109
    .line 110
    aput-object v8, v2, v3

    .line 111
    .line 112
    invoke-static {v2}, Lqpg;->d([Lqpc;)V

    .line 113
    .line 114
    .line 115
    const/4 v2, 0x0

    .line 116
    invoke-static {v2}, Lriw;->e(Landroid/content/Context;)V

    .line 117
    .line 118
    .line 119
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 120
    .line 121
    .line 122
    move-result-object v3

    .line 123
    const-string v8, "ServiceLifecycleNotification.notifyDestroyed->NotificationCenter.clearNotification"

    .line 124
    .line 125
    invoke-static {v8}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    const-class v8, Lpjv;

    .line 129
    .line 130
    :try_start_0
    invoke-virtual {v3, v8}, Lqpm;->h(Ljava/lang/Class;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 131
    .line 132
    .line 133
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 134
    .line 135
    .line 136
    iget-object v3, p0, Lpki;->H:Lqpd;

    .line 137
    .line 138
    if-eqz v3, :cond_2

    .line 139
    .line 140
    invoke-virtual {v3}, Lqpd;->g()V

    .line 141
    .line 142
    .line 143
    iput-object v2, p0, Lpki;->H:Lqpd;

    .line 144
    .line 145
    :cond_2
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    check-cast v0, Lxhd;

    .line 150
    .line 151
    const/16 v3, 0x4a9

    .line 152
    .line 153
    invoke-interface {v0, v4, v5, v3, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 154
    .line 155
    .line 156
    move-result-object v0

    .line 157
    check-cast v0, Lxhd;

    .line 158
    .line 159
    const-string v3, "Maybe update OEM conditional config because of service destruction"

    .line 160
    .line 161
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 162
    .line 163
    .line 164
    invoke-static {p0}, Lqqf;->a(Landroid/content/Context;)Lqqf;

    .line 165
    .line 166
    .line 167
    move-result-object v0

    .line 168
    invoke-virtual {p0}, Lpki;->getApplicationContext()Landroid/content/Context;

    .line 169
    .line 170
    .line 171
    move-result-object v3

    .line 172
    invoke-virtual {v0, v3}, Lqqf;->d(Landroid/content/Context;)Z

    .line 173
    .line 174
    .line 175
    invoke-static {}, Lqju;->a()V

    .line 176
    .line 177
    .line 178
    invoke-virtual {p0}, Lpki;->r()V

    .line 179
    .line 180
    .line 181
    iget-object v0, p0, Lpki;->t:Lpfw;

    .line 182
    .line 183
    invoke-virtual {v0}, Lpfw;->close()V

    .line 184
    .line 185
    .line 186
    iget-object v0, p0, Lpki;->v:Lpfw;

    .line 187
    .line 188
    invoke-virtual {v0}, Lpfw;->close()V

    .line 189
    .line 190
    .line 191
    invoke-static {}, Lqht;->b()Lqhw;

    .line 192
    .line 193
    .line 194
    move-result-object v0

    .line 195
    sget-object v3, Lpjs;->i:Lpjs;

    .line 196
    .line 197
    new-array v4, v7, [Ljava/lang/Object;

    .line 198
    .line 199
    invoke-interface {v0, v3, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 200
    .line 201
    .line 202
    iget-object v0, p0, Lpki;->T:Locb;

    .line 203
    .line 204
    iput-object v2, v0, Locb;->a:Landroid/view/View;

    .line 205
    .line 206
    iput-object v2, p0, Lpki;->K:Lpho;

    .line 207
    .line 208
    iput-object v2, p0, Lpki;->z:Landroid/content/Context;

    .line 209
    .line 210
    iput-object v2, p0, Lpki;->A:Ljava/lang/String;

    .line 211
    .line 212
    sget-object v0, Lpki;->e:Locc;

    .line 213
    .line 214
    const-string v3, "onDestroy()"

    .line 215
    .line 216
    invoke-virtual {v0, v3}, Locc;->a(Ljava/lang/String;)V

    .line 217
    .line 218
    .line 219
    iput-boolean v1, p0, Lpki;->E:Z

    .line 220
    .line 221
    iput-object v2, p0, Lpki;->ac:Landroid/view/LayoutInflater;

    .line 222
    .line 223
    iget-object v0, p0, Lpki;->al:Lpkj;

    .line 224
    .line 225
    sget-object v1, Lcda;->ON_DESTROY:Lcda;

    .line 226
    .line 227
    invoke-virtual {v0, v1}, Lpkj;->a(Lcda;)V

    .line 228
    .line 229
    .line 230
    sget-object v0, Lpki;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 231
    .line 232
    invoke-static {v0, p0}, La;->y(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;)Z

    .line 233
    .line 234
    .line 235
    :cond_3
    return-void

    .line 236
    :catchall_0
    move-exception p0

    .line 237
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 238
    .line 239
    .line 240
    throw p0
.end method

.method private final aI(Z)V
    .locals 6

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lpki;->s:Z

    .line 3
    .line 4
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 5
    .line 6
    const/16 v1, 0x1c

    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    if-lt v0, v1, :cond_1

    .line 10
    .line 11
    sget-object v0, Lpki;->d:Lxhg;

    .line 12
    .line 13
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Lxhd;

    .line 18
    .line 19
    const/16 v1, 0x8a8

    .line 20
    .line 21
    const-string v3, "GoogleInputMethodService.java"

    .line 22
    .line 23
    const-string v4, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 24
    .line 25
    const-string v5, "showKeyboard"

    .line 26
    .line 27
    invoke-interface {v0, v4, v5, v1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    check-cast v0, Lxhd;

    .line 32
    .line 33
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    const-string v3, "requestShowSelf() showForced=%s"

    .line 38
    .line 39
    invoke-interface {v0, v3, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    sget-object v0, Lpki;->e:Locc;

    .line 43
    .line 44
    invoke-virtual {v0, v3, v1}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    if-eqz p1, :cond_0

    .line 48
    .line 49
    const/4 p1, 0x2

    .line 50
    invoke-static {p0, p1}, Lojg$$ExternalSyntheticApiModelOutline6;->m(Lpki;I)V

    .line 51
    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_0
    invoke-static {p0, v2}, Lojg$$ExternalSyntheticApiModelOutline6;->m(Lpki;I)V

    .line 55
    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_1
    invoke-virtual {p0}, Lpki;->getWindow()Landroid/app/Dialog;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    invoke-virtual {p1}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    if-eqz p1, :cond_2

    .line 67
    .line 68
    sget-object v0, Lpki;->e:Locc;

    .line 69
    .line 70
    const-string v1, "showSoftInputFromInputMethod()"

    .line 71
    .line 72
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    iget-object p0, p0, Lpki;->n:Lskr;

    .line 76
    .line 77
    if-eqz p0, :cond_2

    .line 78
    .line 79
    invoke-virtual {p1}, Landroid/view/Window;->getAttributes()Landroid/view/WindowManager$LayoutParams;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    iget-object p1, p1, Landroid/view/WindowManager$LayoutParams;->token:Landroid/os/IBinder;

    .line 84
    .line 85
    invoke-virtual {p0}, Lskr;->d()Landroid/view/inputmethod/InputMethodManager;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    invoke-virtual {p0, p1, v2}, Landroid/view/inputmethod/InputMethodManager;->showSoftInputFromInputMethod(Landroid/os/IBinder;I)V

    .line 90
    .line 91
    .line 92
    :cond_2
    :goto_0
    return-void
.end method

.method private final aJ(Lpfs;ZZ)V
    .locals 5

    .line 1
    iget-boolean v0, p0, Lpki;->E:Z

    .line 2
    .line 3
    if-nez v0, :cond_4

    .line 4
    .line 5
    sget-object v0, Lpki;->e:Locc;

    .line 6
    .line 7
    invoke-static {p2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    const-string v2, "updateInputConnectionProvider(), reset=%s"

    .line 12
    .line 13
    invoke-virtual {v0, v2, v1}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    const/4 v0, 0x1

    .line 17
    const/4 v1, 0x0

    .line 18
    if-nez p1, :cond_0

    .line 19
    .line 20
    iget-object v2, p0, Lpki;->t:Lpfw;

    .line 21
    .line 22
    iget-object v3, p0, Lpki;->v:Lpfw;

    .line 23
    .line 24
    const/4 v4, 0x0

    .line 25
    invoke-virtual {v3, v4}, Lpfw;->n(Lpfs;)V

    .line 26
    .line 27
    .line 28
    move v3, v1

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    iget-object v2, p0, Lpki;->v:Lpfw;

    .line 31
    .line 32
    invoke-virtual {v2}, Lpfw;->d()Landroid/view/inputmethod/InputConnection;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    invoke-interface {p1}, Lpfs;->getCurrentInputConnection()Landroid/view/inputmethod/InputConnection;

    .line 37
    .line 38
    .line 39
    move-result-object v4

    .line 40
    invoke-static {v3, v4}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 41
    .line 42
    .line 43
    move-result v3

    .line 44
    xor-int/2addr v3, v0

    .line 45
    invoke-virtual {v2, p1}, Lpfw;->n(Lpfs;)V

    .line 46
    .line 47
    .line 48
    :goto_0
    if-eqz p1, :cond_1

    .line 49
    .line 50
    invoke-interface {p1}, Lpfs;->ee()Z

    .line 51
    .line 52
    .line 53
    move-result p1

    .line 54
    if-nez p1, :cond_2

    .line 55
    .line 56
    :cond_1
    move v0, v1

    .line 57
    :cond_2
    if-nez v3, :cond_3

    .line 58
    .line 59
    iget-object p1, p0, Lpki;->x:Lpfw;

    .line 60
    .line 61
    invoke-static {p1, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    move-result p1

    .line 65
    if-eqz p1, :cond_3

    .line 66
    .line 67
    if-eqz p2, :cond_4

    .line 68
    .line 69
    :cond_3
    invoke-virtual {p0, v2, p3, v0}, Lpki;->E(Lpfw;ZZ)V

    .line 70
    .line 71
    .line 72
    :cond_4
    return-void
.end method

.method protected static ax(Landroid/view/inputmethod/EditorInfo;I)V
    .locals 2

    .line 1
    iget v0, p0, Landroid/view/inputmethod/EditorInfo;->imeOptions:I

    .line 2
    .line 3
    const v1, -0x40000100    # -1.9999695f

    .line 4
    .line 5
    .line 6
    and-int/2addr v0, v1

    .line 7
    or-int/2addr v0, p1

    .line 8
    iput v0, p0, Landroid/view/inputmethod/EditorInfo;->imeOptions:I

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method protected A()V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public synthetic B(Z)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method protected E(Lpfw;ZZ)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public G(Lpvj;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public I()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public J()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public synthetic K()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method protected M(Z)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public N()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method protected P(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public synthetic Q()V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method protected R()V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final S()I
    .locals 0

    .line 1
    invoke-virtual {p0}, Lpki;->ah()Lpea;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-nez p0, :cond_1

    .line 6
    .line 7
    invoke-static {}, Laakf;->l()Lpho;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    invoke-interface {p0}, Lpho;->i()Lskw;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-virtual {p0}, Lskw;->a()I

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const/4 p0, 0x0

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    invoke-virtual {p0}, Lpea;->a()I

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    :goto_0
    return p0
.end method

.method public final T()Landroid/content/Context;
    .locals 1

    .line 1
    invoke-static {}, Laakf;->l()Lpho;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-interface {v0}, Lpho;->a()Landroid/content/Context;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-virtual {p0}, Lpki;->ad()Landroid/content/Context;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    :goto_0
    return-object p0
.end method

.method public final U()Landroid/view/inputmethod/EditorInfo;
    .locals 4

    .line 1
    invoke-virtual {p0}, Lpki;->getCurrentInputEditorInfo()Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lpki;->d:Lxhg;

    .line 8
    .line 9
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lxhd;

    .line 14
    .line 15
    const/16 v0, 0x8dc

    .line 16
    .line 17
    const-string v1, "GoogleInputMethodService.java"

    .line 18
    .line 19
    const-string v2, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 20
    .line 21
    const-string v3, "getAppEditorInfo"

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
    const-string v0, "App EditorInfo should never be null."

    .line 30
    .line 31
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    sget-object p0, Lodi;->a:Landroid/view/inputmethod/EditorInfo;

    .line 35
    .line 36
    :cond_0
    return-object p0
.end method

.method public final V()Lokj;
    .locals 0

    .line 1
    iget-object p0, p0, Lpki;->X:Lpks;

    .line 2
    .line 3
    return-object p0
.end method

.method public final W(Lpgc;)Lpfg;
    .locals 2

    .line 1
    iget-object v0, p1, Lpgc;->i:Lpgb;

    .line 2
    .line 3
    sget-object v1, Lpgb;->b:Lpgb;

    .line 4
    .line 5
    if-ne v0, v1, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lpki;->u:Lpfg;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object v0, p0, Lpki;->t:Lpfw;

    .line 11
    .line 12
    iget-object v1, p0, Lpki;->x:Lpfw;

    .line 13
    .line 14
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    if-eqz v1, :cond_1

    .line 19
    .line 20
    const/4 v0, 0x1

    .line 21
    invoke-virtual {p0, p1, v0}, Lpki;->dF(Lpgc;Z)Lpfg;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :cond_1
    new-instance p0, Lpez;

    .line 27
    .line 28
    invoke-direct {p0, p1, v0}, Lpez;-><init>(Lpgc;Lpfw;)V

    .line 29
    .line 30
    .line 31
    :goto_0
    return-object p0
.end method

.method public final X()Lqgf;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lpki;->ah()Lpea;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lpea;->l()Lqgf;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    return-object p0
.end method

.method public final Y()V
    .locals 4

    .line 1
    iget-boolean v0, p0, Lpki;->o:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lpki;->d:Lxhg;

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
    const/16 v0, 0xb93

    .line 14
    .line 15
    const-string v1, "GoogleInputMethodService.java"

    .line 16
    .line 17
    const-string v2, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 18
    .line 19
    const-string v3, "reactivateKeyboard"

    .line 20
    .line 21
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const-string v0, "No need to reactivate keyboard when input view is not started."

    .line 28
    .line 29
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    invoke-virtual {p0}, Lpki;->aq()V

    .line 34
    .line 35
    .line 36
    :goto_0
    return-void
.end method

.method public final Z(Lqge;Lpdx;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lpki;->ah()Lpea;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1, p2}, Lpea;->D(Lqge;Lpdx;)V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    invoke-interface {p2, p0, p0, p1}, Lpdx;->a(Lpnp;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lqge;)V

    .line 13
    .line 14
    .line 15
    :goto_0
    return-void
.end method

.method public a()F
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final aA(Landroid/view/KeyEvent;)Z
    .locals 1

    .line 1
    invoke-virtual {p1}, Landroid/view/KeyEvent;->getKeyCode()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-super {p0, v0, p1}, Landroid/inputmethodservice/InputMethodService;->onKeyUp(ILandroid/view/KeyEvent;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final aB()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lpki;->i:Lpdu;

    .line 2
    .line 3
    invoke-interface {p0}, Lpdu;->p()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final aC()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lpki;->o:Z

    .line 2
    .line 3
    return p0
.end method

.method protected final aD()Z
    .locals 3

    .line 1
    invoke-virtual {p0}, Lpki;->getCurrentInputConnection()Landroid/view/inputmethod/InputConnection;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0}, Lpki;->getCurrentInputBinding()Landroid/view/inputmethod/InputBinding;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0}, Landroid/view/inputmethod/InputBinding;->getConnection()Landroid/view/inputmethod/InputConnection;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 p0, 0x0

    .line 17
    :goto_0
    const/4 v1, 0x1

    .line 18
    const/4 v2, 0x0

    .line 19
    if-nez v0, :cond_1

    .line 20
    .line 21
    if-nez p0, :cond_1

    .line 22
    .line 23
    sget-boolean p0, Lskm;->g:Z

    .line 24
    .line 25
    if-eqz p0, :cond_2

    .line 26
    .line 27
    goto :goto_1

    .line 28
    :cond_1
    invoke-static {v0, p0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 29
    .line 30
    .line 31
    move-result p0

    .line 32
    if-eqz p0, :cond_3

    .line 33
    .line 34
    :cond_2
    move v1, v2

    .line 35
    :cond_3
    :goto_1
    return v1
.end method

.method protected final aE()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lpki;->x:Lpfw;

    .line 2
    .line 3
    iget-object p0, p0, Lpki;->t:Lpfw;

    .line 4
    .line 5
    invoke-static {v0, p0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final aa()V
    .locals 0

    .line 1
    iget-object p0, p0, Lpki;->k:Lcom/google/android/libraries/inputmethod/inputview/InputView;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->requestLayout()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final ab(Lpfs;Z)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-direct {p0, p1, p2, v0}, Lpki;->aJ(Lpfs;ZZ)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final ac(Lqge;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lpki;->i:Lpdu;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lpdu;->q(Lqge;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final ad()Landroid/content/Context;
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lpki;->ag:Landroid/content/Context;

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    move-object p0, v0

    .line 11
    :cond_0
    return-object p0
.end method

.method public final ae()Ljava/lang/CharSequence;
    .locals 0

    .line 1
    iget-object p0, p0, Lpki;->q:Ljava/lang/CharSequence;

    .line 2
    .line 3
    return-object p0
.end method

.method public final af(Landroid/util/Printer;)V
    .locals 9

    .line 1
    sget-object v0, Lskm;->a:Lxhg;

    .line 2
    .line 3
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 8
    .line 9
    .line 10
    move-result-wide v0

    .line 11
    const/16 v2, 0x11

    .line 12
    .line 13
    invoke-static {p0, v0, v1, v2}, Landroid/text/format/DateUtils;->formatDateTime(Landroid/content/Context;JI)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    const-string v1, "\nDump Time : "

    .line 22
    .line 23
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    const-string v0, "Version Info :"

    .line 31
    .line 32
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    invoke-static {p0}, Lskm;->a(Landroid/content/Context;)I

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    new-instance v1, Ljava/lang/StringBuilder;

    .line 40
    .line 41
    const-string v2, "VersionCode = "

    .line 42
    .line 43
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 47
    .line 48
    .line 49
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    invoke-static {p0}, Lskm;->f(Landroid/content/Context;)Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    const-string v1, "VersionName = "

    .line 65
    .line 66
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    invoke-static {p0}, Lskm;->t(Landroid/content/Context;)Z

    .line 74
    .line 75
    .line 76
    move-result v0

    .line 77
    new-instance v1, Ljava/lang/StringBuilder;

    .line 78
    .line 79
    const-string v2, "isWorkProfile = "

    .line 80
    .line 81
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 85
    .line 86
    .line 87
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    const-string v0, "Dependent Packages :"

    .line 95
    .line 96
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 97
    .line 98
    .line 99
    sget-object v0, Lskm;->d:Lwyx;

    .line 100
    .line 101
    move-object v1, v0

    .line 102
    check-cast v1, Lxed;

    .line 103
    .line 104
    iget v1, v1, Lxed;->d:I

    .line 105
    .line 106
    const/4 v2, 0x0

    .line 107
    move v3, v2

    .line 108
    :goto_0
    const-string v4, ""

    .line 109
    .line 110
    if-ge v3, v1, :cond_3

    .line 111
    .line 112
    invoke-interface {v0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object v5

    .line 116
    check-cast v5, Ljava/lang/String;

    .line 117
    .line 118
    invoke-static {p0, v5, v2}, Lsle;->d(Landroid/content/Context;Ljava/lang/String;I)Landroid/content/pm/PackageInfo;

    .line 119
    .line 120
    .line 121
    move-result-object v6

    .line 122
    if-eqz v6, :cond_1

    .line 123
    .line 124
    sget v4, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 125
    .line 126
    const/16 v7, 0x1c

    .line 127
    .line 128
    if-ge v4, v7, :cond_0

    .line 129
    .line 130
    iget v4, v6, Landroid/content/pm/PackageInfo;->versionCode:I

    .line 131
    .line 132
    int-to-long v7, v4

    .line 133
    goto :goto_1

    .line 134
    :cond_0
    invoke-static {v6}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/PackageInfo;)J

    .line 135
    .line 136
    .line 137
    move-result-wide v7

    .line 138
    :goto_1
    iget-object v4, v6, Landroid/content/pm/PackageInfo;->versionName:Ljava/lang/String;

    .line 139
    .line 140
    new-instance v6, Ljava/lang/StringBuilder;

    .line 141
    .line 142
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    .line 143
    .line 144
    .line 145
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 146
    .line 147
    .line 148
    const/16 v4, 0x20

    .line 149
    .line 150
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 151
    .line 152
    .line 153
    invoke-virtual {v6, v7, v8}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 154
    .line 155
    .line 156
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 157
    .line 158
    .line 159
    move-result-object v4

    .line 160
    invoke-virtual {v4}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 161
    .line 162
    .line 163
    move-result-object v4

    .line 164
    :cond_1
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 165
    .line 166
    .line 167
    move-result v6

    .line 168
    const/4 v7, 0x1

    .line 169
    if-ne v7, v6, :cond_2

    .line 170
    .line 171
    const-string v4, "[Not Installed]"

    .line 172
    .line 173
    :cond_2
    new-instance v6, Ljava/lang/StringBuilder;

    .line 174
    .line 175
    const-string v7, "  "

    .line 176
    .line 177
    invoke-direct {v6, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 178
    .line 179
    .line 180
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 181
    .line 182
    .line 183
    const-string v5, " = "

    .line 184
    .line 185
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 186
    .line 187
    .line 188
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 189
    .line 190
    .line 191
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 192
    .line 193
    .line 194
    move-result-object v4

    .line 195
    invoke-interface {p1, v4}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 196
    .line 197
    .line 198
    add-int/lit8 v3, v3, 0x1

    .line 199
    .line 200
    goto :goto_0

    .line 201
    :cond_3
    iget-object v0, p0, Lpki;->K:Lpho;

    .line 202
    .line 203
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 204
    .line 205
    .line 206
    move-result-object v0

    .line 207
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 208
    .line 209
    .line 210
    move-result-object v0

    .line 211
    const-string v1, "initializedInputMethodEntry = "

    .line 212
    .line 213
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 214
    .line 215
    .line 216
    move-result-object v0

    .line 217
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 218
    .line 219
    .line 220
    invoke-virtual {p0}, Lpki;->ad()Landroid/content/Context;

    .line 221
    .line 222
    .line 223
    move-result-object v0

    .line 224
    invoke-virtual {v0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 225
    .line 226
    .line 227
    move-result-object v0

    .line 228
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 229
    .line 230
    .line 231
    move-result-object v0

    .line 232
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 233
    .line 234
    .line 235
    move-result-object v0

    .line 236
    const-string v1, "currentAppliedThemes = "

    .line 237
    .line 238
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 239
    .line 240
    .line 241
    move-result-object v0

    .line 242
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 243
    .line 244
    .line 245
    invoke-virtual {p0}, Lpki;->getApplicationContext()Landroid/content/Context;

    .line 246
    .line 247
    .line 248
    move-result-object p0

    .line 249
    sget-object v0, Lrjb;->a:Lqpc;

    .line 250
    .line 251
    const-string v0, "keyguard"

    .line 252
    .line 253
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 254
    .line 255
    .line 256
    move-result-object p0

    .line 257
    check-cast p0, Landroid/app/KeyguardManager;

    .line 258
    .line 259
    if-eqz p0, :cond_4

    .line 260
    .line 261
    invoke-virtual {p0}, Landroid/app/KeyguardManager;->isKeyguardLocked()Z

    .line 262
    .line 263
    .line 264
    move-result v0

    .line 265
    new-instance v1, Ljava/lang/StringBuilder;

    .line 266
    .line 267
    const-string v2, "isKeyguardLocked = "

    .line 268
    .line 269
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 270
    .line 271
    .line 272
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 273
    .line 274
    .line 275
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 276
    .line 277
    .line 278
    move-result-object v0

    .line 279
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 280
    .line 281
    .line 282
    invoke-virtual {p0}, Landroid/app/KeyguardManager;->isDeviceLocked()Z

    .line 283
    .line 284
    .line 285
    move-result p0

    .line 286
    new-instance v0, Ljava/lang/StringBuilder;

    .line 287
    .line 288
    const-string v1, "isDeviceLocked = "

    .line 289
    .line 290
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 291
    .line 292
    .line 293
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 294
    .line 295
    .line 296
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 297
    .line 298
    .line 299
    move-result-object p0

    .line 300
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 301
    .line 302
    .line 303
    :cond_4
    sget-object p0, Lrjb;->c:Ljava/lang/Boolean;

    .line 304
    .line 305
    const-string p0, "simulatedDeviceLockedStatus = null"

    .line 306
    .line 307
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 308
    .line 309
    .line 310
    invoke-static {}, Lrjb;->c()Z

    .line 311
    .line 312
    .line 313
    move-result p0

    .line 314
    new-instance v0, Ljava/lang/StringBuilder;

    .line 315
    .line 316
    const-string v1, "deviceLockedNotification = "

    .line 317
    .line 318
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 319
    .line 320
    .line 321
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 322
    .line 323
    .line 324
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 325
    .line 326
    .line 327
    move-result-object p0

    .line 328
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 329
    .line 330
    .line 331
    invoke-static {}, Lrjb;->b()Z

    .line 332
    .line 333
    .line 334
    move-result p0

    .line 335
    new-instance v0, Ljava/lang/StringBuilder;

    .line 336
    .line 337
    const-string v1, "blockPersonalData = "

    .line 338
    .line 339
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 340
    .line 341
    .line 342
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 343
    .line 344
    .line 345
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 346
    .line 347
    .line 348
    move-result-object p0

    .line 349
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 350
    .line 351
    .line 352
    invoke-interface {p1, v4}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 353
    .line 354
    .line 355
    return-void
.end method

.method public final ag()Landroid/content/res/Configuration;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lpki;->getResources()Landroid/content/res/Resources;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final ah()Lpea;
    .locals 0

    .line 1
    iget-object p0, p0, Lpki;->i:Lpdu;

    .line 2
    .line 3
    invoke-interface {p0}, Lpdu;->a()Lpea;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method protected final ai()Lpfg;
    .locals 3

    .line 1
    sget-object v0, Lpgb;->b:Lpgb;

    .line 2
    .line 3
    new-instance v1, Lwza;

    .line 4
    .line 5
    const/4 v2, 0x4

    .line 6
    invoke-direct {v1, v2}, Lwza;-><init>(I)V

    .line 7
    .line 8
    .line 9
    invoke-static {v0, v1}, Lpjh;->k(Lpgb;Lwza;)Lpgc;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-virtual {p0, v0, v1}, Lpki;->dF(Lpgc;Z)Lpfg;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0
.end method

.method public final aj()Lpkk;
    .locals 1

    .line 1
    iget-object v0, p0, Lpki;->am:Lpkk;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lpkl;

    .line 6
    .line 7
    invoke-direct {v0, p0}, Lpkk;-><init>(Lpki;)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lpki;->am:Lpkk;

    .line 11
    .line 12
    :cond_0
    iget-object p0, p0, Lpki;->am:Lpkk;

    .line 13
    .line 14
    return-object p0
.end method

.method protected final ak()Lrrd;
    .locals 0

    .line 1
    iget-object p0, p0, Lpki;->m:Lpiq;

    .line 2
    .line 3
    iget-object p0, p0, Lpiq;->x:Lnxw;

    .line 4
    .line 5
    iget-object p0, p0, Lnxw;->c:Lrrd;

    .line 6
    .line 7
    return-object p0
.end method

.method public final al(Ljava/lang/String;Z)V
    .locals 5

    .line 1
    sget-object v0, Lpki;->d:Lxhg;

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
    const/16 v1, 0x4f5

    .line 10
    .line 11
    const-string v2, "GoogleInputMethodService.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 14
    .line 15
    const-string v4, "clearInputMethodServiceData"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "clearInputMethodServiceData for %s"

    .line 24
    .line 25
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    sget-object v0, Lpki;->e:Locc;

    .line 29
    .line 30
    const-string v1, "clearInputMethodServiceData(): %s"

    .line 31
    .line 32
    invoke-virtual {v0, v1, p1}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    iget-object p1, p0, Lpki;->i:Lpdu;

    .line 36
    .line 37
    invoke-interface {p1, p2}, Lpdu;->c(Z)V

    .line 38
    .line 39
    .line 40
    sget-object p1, Lqfy;->a:Lxhg;

    .line 41
    .line 42
    invoke-static {p0}, Lqev;->E(Landroid/content/Context;)Lqfy;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    invoke-virtual {p1}, Lqfy;->a()V

    .line 47
    .line 48
    .line 49
    iget-object p1, p0, Lpki;->X:Lpks;

    .line 50
    .line 51
    const/4 p2, 0x0

    .line 52
    iput-boolean p2, p1, Lpks;->k:Z

    .line 53
    .line 54
    iget-object v0, p1, Lpks;->j:[Lppc;

    .line 55
    .line 56
    array-length v1, v0

    .line 57
    :goto_0
    const/4 v2, 0x0

    .line 58
    if-ge p2, v1, :cond_1

    .line 59
    .line 60
    aget-object v3, v0, p2

    .line 61
    .line 62
    if-eqz v3, :cond_0

    .line 63
    .line 64
    iget-object v4, v3, Lppc;->a:Ljava/util/List;

    .line 65
    .line 66
    invoke-interface {v4}, Ljava/util/List;->clear()V

    .line 67
    .line 68
    .line 69
    iput-object v2, v3, Lppc;->b:Lpnu;

    .line 70
    .line 71
    :cond_0
    add-int/lit8 p2, p2, 0x1

    .line 72
    .line 73
    goto :goto_0

    .line 74
    :cond_1
    iget-object p1, p1, Lpks;->n:Ljava/util/ArrayList;

    .line 75
    .line 76
    invoke-virtual {p1}, Ljava/util/ArrayList;->clear()V

    .line 77
    .line 78
    .line 79
    iput-object v2, p0, Lpki;->K:Lpho;

    .line 80
    .line 81
    return-void
.end method

.method protected final am(Z)V
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object v0, p0, Lpki;->X:Lpks;

    .line 4
    .line 5
    invoke-virtual {v0}, Lpks;->g()V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object v0, p0, Lpki;->i:Lpdu;

    .line 9
    .line 10
    invoke-interface {v0}, Lpdu;->e()V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lpki;->j:Lppu;

    .line 14
    .line 15
    invoke-virtual {v0, p1}, Lppu;->a(Z)V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Lpki;->I:Lokm;

    .line 19
    .line 20
    invoke-interface {p0}, Lokm;->h()V

    .line 21
    .line 22
    .line 23
    invoke-static {}, Lpof;->a()V

    .line 24
    .line 25
    .line 26
    return-void
.end method

.method public final an()V
    .locals 14

    .line 1
    invoke-static {}, Laakf;->l()Lpho;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iput-object v0, p0, Lpki;->K:Lpho;

    .line 6
    .line 7
    sget-object v0, Lpki;->d:Lxhg;

    .line 8
    .line 9
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Lxhd;

    .line 14
    .line 15
    const/16 v2, 0x3b7

    .line 16
    .line 17
    const-string v3, "GoogleInputMethodService.java"

    .line 18
    .line 19
    const-string v4, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 20
    .line 21
    const-string v5, "initializeInputMethodServiceData"

    .line 22
    .line 23
    invoke-interface {v0, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lxhd;

    .line 28
    .line 29
    const-string v2, "initializeInputMethodServiceData for %s"

    .line 30
    .line 31
    iget-object v3, p0, Lpki;->K:Lpho;

    .line 32
    .line 33
    invoke-interface {v0, v2, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    sget-object v0, Lpki;->e:Locc;

    .line 37
    .line 38
    const-string v2, "initializeInputMethodServiceData(): %s"

    .line 39
    .line 40
    iget-object v3, p0, Lpki;->K:Lpho;

    .line 41
    .line 42
    invoke-virtual {v0, v2, v3}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {p0}, Lpki;->m()V

    .line 46
    .line 47
    .line 48
    const-string v10, "GoogleInputMethodService.java"

    .line 49
    .line 50
    invoke-static {}, Laakf;->l()Lpho;

    .line 51
    .line 52
    .line 53
    move-result-object v2

    .line 54
    const/4 v12, 0x0

    .line 55
    if-eqz v2, :cond_3

    .line 56
    .line 57
    invoke-interface {v2}, Lpho;->a()Landroid/content/Context;

    .line 58
    .line 59
    .line 60
    move-result-object v3

    .line 61
    invoke-interface {v2}, Lpho;->l()Lycb;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    invoke-static {}, Lskh;->a()Z

    .line 66
    .line 67
    .line 68
    move-result v5

    .line 69
    if-eqz v5, :cond_0

    .line 70
    .line 71
    invoke-interface {v2}, Lpho;->g()Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 72
    .line 73
    .line 74
    move-result-object v5

    .line 75
    new-instance v6, Lpea;

    .line 76
    .line 77
    invoke-direct {v6, v3, p0, v5}, Lpea;-><init>(Landroid/content/Context;Lpeb;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)V

    .line 78
    .line 79
    .line 80
    sget-object v5, Lqge;->b:Lqge;

    .line 81
    .line 82
    sget-object v7, Lpea;->b:Lxhg;

    .line 83
    .line 84
    invoke-virtual {v7}, Lxgw;->b()Lxhu;

    .line 85
    .line 86
    .line 87
    move-result-object v7

    .line 88
    check-cast v7, Lxhd;

    .line 89
    .line 90
    const/16 v8, 0x2be

    .line 91
    .line 92
    const-string v9, "InputBundle.java"

    .line 93
    .line 94
    const-string v11, "com/google/android/libraries/inputmethod/inputbundle/InputBundle"

    .line 95
    .line 96
    const-string v13, "prefetchKeyboard"

    .line 97
    .line 98
    invoke-interface {v7, v11, v13, v8, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 99
    .line 100
    .line 101
    move-result-object v7

    .line 102
    check-cast v7, Lxhd;

    .line 103
    .line 104
    const-string v8, "prefetchKeyboard: %s"

    .line 105
    .line 106
    invoke-interface {v7, v8, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 107
    .line 108
    .line 109
    sget-object v7, Lpea;->c:Locc;

    .line 110
    .line 111
    invoke-virtual {v7, v8, v5}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 112
    .line 113
    .line 114
    iget-object v7, v6, Lpea;->k:Lpep;

    .line 115
    .line 116
    invoke-virtual {v7, v5}, Lpep;->i(Lqge;)V

    .line 117
    .line 118
    .line 119
    iget-object v5, p0, Lpki;->i:Lpdu;

    .line 120
    .line 121
    invoke-interface {v5, v6}, Lpdu;->b(Lpea;)V

    .line 122
    .line 123
    .line 124
    :cond_0
    iget-object v5, p0, Lpki;->r:Lycb;

    .line 125
    .line 126
    if-eq v0, v5, :cond_3

    .line 127
    .line 128
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 129
    .line 130
    .line 131
    move-result v5

    .line 132
    if-eqz v5, :cond_2

    .line 133
    .line 134
    iput-object v12, p0, Lpki;->r:Lycb;

    .line 135
    .line 136
    :try_start_0
    invoke-interface {v0}, Ljava/util/concurrent/Future;->isDone()Z

    .line 137
    .line 138
    .line 139
    move-result v5

    .line 140
    const-string v6, "Future was expected to be done: %s"

    .line 141
    .line 142
    invoke-static {v5, v6, v0}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 143
    .line 144
    .line 145
    invoke-static {v0}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    check-cast v0, Lwyx;
    :try_end_0
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_0

    .line 150
    .line 151
    goto :goto_0

    .line 152
    :catch_0
    move-exception v0

    .line 153
    move-object v11, v0

    .line 154
    sget-object v0, Lpki;->d:Lxhg;

    .line 155
    .line 156
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 157
    .line 158
    .line 159
    move-result-object v5

    .line 160
    const-string v8, "initializeInputBundles"

    .line 161
    .line 162
    const/16 v9, 0x3f4

    .line 163
    .line 164
    const-string v6, "Failed to get additional ImeDefs"

    .line 165
    .line 166
    const-string v7, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 167
    .line 168
    invoke-static/range {v5 .. v11}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 169
    .line 170
    .line 171
    sget-object v0, Lxed;->a:Lwyx;

    .line 172
    .line 173
    :goto_0
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 174
    .line 175
    .line 176
    move-result v5

    .line 177
    const/4 v6, 0x0

    .line 178
    :goto_1
    if-ge v6, v5, :cond_1

    .line 179
    .line 180
    invoke-interface {v0, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 181
    .line 182
    .line 183
    move-result-object v7

    .line 184
    check-cast v7, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 185
    .line 186
    iget-object v8, p0, Lpki;->i:Lpdu;

    .line 187
    .line 188
    new-instance v9, Lpea;

    .line 189
    .line 190
    invoke-direct {v9, v3, p0, v7}, Lpea;-><init>(Landroid/content/Context;Lpeb;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)V

    .line 191
    .line 192
    .line 193
    invoke-interface {v8, v9}, Lpdu;->b(Lpea;)V

    .line 194
    .line 195
    .line 196
    add-int/lit8 v6, v6, 0x1

    .line 197
    .line 198
    goto :goto_1

    .line 199
    :cond_1
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 200
    .line 201
    .line 202
    move-result v0

    .line 203
    if-eqz v0, :cond_3

    .line 204
    .line 205
    sget-object v0, Lpki;->d:Lxhg;

    .line 206
    .line 207
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 208
    .line 209
    .line 210
    move-result-object v0

    .line 211
    check-cast v0, Lxhd;

    .line 212
    .line 213
    const-string v3, "initializeInputBundles"

    .line 214
    .line 215
    const/16 v5, 0x3fb

    .line 216
    .line 217
    invoke-interface {v0, v4, v3, v5, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 218
    .line 219
    .line 220
    move-result-object v0

    .line 221
    check-cast v0, Lxhd;

    .line 222
    .line 223
    const-string v3, "No additional ImeDefs found for entry: %s"

    .line 224
    .line 225
    invoke-interface {v0, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 226
    .line 227
    .line 228
    goto :goto_2

    .line 229
    :cond_2
    iput-object v0, p0, Lpki;->r:Lycb;

    .line 230
    .line 231
    move-object v4, v2

    .line 232
    move-object v2, v0

    .line 233
    new-instance v0, Lpka;

    .line 234
    .line 235
    const/4 v5, 0x0

    .line 236
    move-object v1, p0

    .line 237
    invoke-direct/range {v0 .. v5}, Lpka;-><init>(Lpki;Lycb;Landroid/content/Context;Lpho;I)V

    .line 238
    .line 239
    .line 240
    sget-object v3, Lnqi;->a:Lnqi;

    .line 241
    .line 242
    new-instance v4, Lybp;

    .line 243
    .line 244
    invoke-direct {v4, v2, v0}, Lybp;-><init>(Lycb;Lybn;)V

    .line 245
    .line 246
    .line 247
    invoke-interface {v2, v4, v3}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 248
    .line 249
    .line 250
    :cond_3
    :goto_2
    iget-object v0, p0, Lpki;->i:Lpdu;

    .line 251
    .line 252
    invoke-interface {v0}, Lpdu;->k()V

    .line 253
    .line 254
    .line 255
    invoke-virtual {p0}, Lpki;->dM()Lrrc;

    .line 256
    .line 257
    .line 258
    move-result-object v0

    .line 259
    if-eqz v0, :cond_4

    .line 260
    .line 261
    check-cast v0, Lrvr;

    .line 262
    .line 263
    iget-object v12, v0, Lrvr;->c:Ljava/lang/String;

    .line 264
    .line 265
    :cond_4
    iput-object v12, p0, Lpki;->A:Ljava/lang/String;

    .line 266
    .line 267
    return-void
.end method

.method public final ao(Z)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lpki;->ah()Lpea;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, v0, Lpea;->k:Lpep;

    .line 8
    .line 9
    invoke-virtual {v0}, Lpep;->p()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    iget-object v0, v0, Lpep;->d:Lpnp;

    .line 16
    .line 17
    invoke-interface {v0, p1}, Lpnp;->v(Z)V

    .line 18
    .line 19
    .line 20
    :cond_0
    iget-object p0, p0, Lpki;->I:Lokm;

    .line 21
    .line 22
    invoke-interface {p0, p1}, Lokm;->p(Z)V

    .line 23
    .line 24
    .line 25
    return-void
.end method

.method protected final ap(I)V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lpki;->ah()Lpea;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v1, v0, Lpea;->s:Lpdy;

    .line 8
    .line 9
    sget-object v2, Lpdy;->b:Lpdy;

    .line 10
    .line 11
    if-ne v1, v2, :cond_0

    .line 12
    .line 13
    iget-object v0, v0, Lpea;->k:Lpep;

    .line 14
    .line 15
    iget-object v0, v0, Lpep;->d:Lpnp;

    .line 16
    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    invoke-interface {v0, p1}, Lpnp;->ac(I)V

    .line 20
    .line 21
    .line 22
    :cond_0
    iget-object p0, p0, Lpki;->I:Lokm;

    .line 23
    .line 24
    invoke-interface {p0}, Lokm;->z()V

    .line 25
    .line 26
    .line 27
    return-void
.end method

.method public final aq()V
    .locals 3

    .line 1
    iget-object v0, p0, Lpki;->i:Lpdu;

    .line 2
    .line 3
    new-instance v1, Lnuc;

    .line 4
    .line 5
    const/16 v2, 0x11

    .line 6
    .line 7
    invoke-direct {v1, p0, v2}, Lnuc;-><init>(Ljava/lang/Object;I)V

    .line 8
    .line 9
    .line 10
    invoke-interface {v0, v1}, Lpdu;->j(Ljava/lang/Runnable;)V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Lpki;->I:Lokm;

    .line 14
    .line 15
    invoke-interface {p0}, Lokm;->n()V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public final ar(ZZ)V
    .locals 4

    .line 1
    sget-object v0, Lpki;->e:Locc;

    .line 2
    .line 3
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-static {p2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    const-string v3, "requestShowKeyboard() pendingTillFocused=%s showForced=%s"

    .line 12
    .line 13
    invoke-virtual {v0, v3, v1, v2}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    const/4 v0, 0x1

    .line 17
    if-eqz p2, :cond_0

    .line 18
    .line 19
    invoke-direct {p0, v0}, Lpki;->aI(Z)V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    if-eqz p1, :cond_1

    .line 24
    .line 25
    iput-boolean v0, p0, Lpki;->ad:Z

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_1
    invoke-virtual {p0}, Lpki;->aD()Z

    .line 29
    .line 30
    .line 31
    move-result p1

    .line 32
    if-eqz p1, :cond_2

    .line 33
    .line 34
    const/4 p1, 0x0

    .line 35
    invoke-direct {p0, p1}, Lpki;->aI(Z)V

    .line 36
    .line 37
    .line 38
    :cond_2
    :goto_0
    return-void
.end method

.method public final as()V
    .locals 3

    .line 1
    sget-object v0, Lpki;->e:Locc;

    .line 2
    .line 3
    const-string v1, "resetInputView"

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lpki;->k:Lcom/google/android/libraries/inputmethod/inputview/InputView;

    .line 9
    .line 10
    const/4 v2, 0x1

    .line 11
    invoke-virtual {p0, v1, v2}, Lpki;->al(Ljava/lang/String;Z)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0}, Lpki;->l()V

    .line 15
    .line 16
    .line 17
    invoke-virtual {p0}, Lpki;->an()V

    .line 18
    .line 19
    .line 20
    if-eqz v0, :cond_0

    .line 21
    .line 22
    invoke-virtual {p0}, Lpki;->onCreateInputView()Landroid/view/View;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    invoke-virtual {p0, v0}, Lpki;->setInputView(Landroid/view/View;)V

    .line 27
    .line 28
    .line 29
    iget-object v0, p0, Lpki;->B:Lqyc;

    .line 30
    .line 31
    if-eqz v0, :cond_0

    .line 32
    .line 33
    iget-object v1, p0, Lpki;->k:Lcom/google/android/libraries/inputmethod/inputview/InputView;

    .line 34
    .line 35
    invoke-virtual {v0, v1}, Lqyc;->r(Landroid/view/View;)V

    .line 36
    .line 37
    .line 38
    :cond_0
    const/4 v0, 0x0

    .line 39
    invoke-virtual {p0, v0}, Lpki;->au(Z)V

    .line 40
    .line 41
    .line 42
    return-void
.end method

.method public final at()V
    .locals 3

    .line 1
    sget-object v0, Lnqi;->b:Lnqi;

    .line 2
    .line 3
    new-instance v1, Lnuc;

    .line 4
    .line 5
    const/16 v2, 0xf

    .line 6
    .line 7
    invoke-direct {v1, p0, v2}, Lnuc;-><init>(Ljava/lang/Object;I)V

    .line 8
    .line 9
    .line 10
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method protected final attachBaseContext(Landroid/content/Context;)V
    .locals 2

    .line 1
    new-instance v0, Lpmz;

    .line 2
    .line 3
    new-instance v1, Lnxy;

    .line 4
    .line 5
    invoke-direct {v1, p1}, Landroid/content/ContextWrapper;-><init>(Landroid/content/Context;)V

    .line 6
    .line 7
    .line 8
    invoke-direct {v0, v1}, Landroid/content/ContextWrapper;-><init>(Landroid/content/Context;)V

    .line 9
    .line 10
    .line 11
    invoke-super {p0, v0}, Landroid/inputmethodservice/InputMethodService;->attachBaseContext(Landroid/content/Context;)V

    .line 12
    .line 13
    .line 14
    invoke-static {p1}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    iput-object p1, p0, Lpki;->m:Lpiq;

    .line 19
    .line 20
    return-void
.end method

.method public final au(Z)V
    .locals 5

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    sget-object v0, Lpki;->d:Lxhg;

    .line 4
    .line 5
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Lxhd;

    .line 10
    .line 11
    const/16 v1, 0xc7d

    .line 12
    .line 13
    const-string v2, "GoogleInputMethodService.java"

    .line 14
    .line 15
    const-string v3, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 16
    .line 17
    const-string v4, "setShouldResetInputView"

    .line 18
    .line 19
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    check-cast v0, Lxhd;

    .line 24
    .line 25
    const-string v1, "Reset input view at next onStartInput()"

    .line 26
    .line 27
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    :cond_0
    iget-object p0, p0, Lpki;->G:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 31
    .line 32
    invoke-virtual {p0, p1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 33
    .line 34
    .line 35
    return-void
.end method

.method protected final av()V
    .locals 1

    .line 1
    iget-object v0, p0, Lpki;->x:Lpfw;

    .line 2
    .line 3
    invoke-virtual {v0}, Lpfw;->p()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lpki;->x:Lpfw;

    .line 7
    .line 8
    iget-object p0, p0, Lpki;->t:Lpfw;

    .line 9
    .line 10
    invoke-virtual {v0, p0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-nez v0, :cond_0

    .line 15
    .line 16
    invoke-virtual {p0}, Lpfw;->p()V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method protected final aw()V
    .locals 1

    .line 1
    iget-object v0, p0, Lpki;->x:Lpfw;

    .line 2
    .line 3
    invoke-virtual {v0}, Lpfw;->q()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lpki;->x:Lpfw;

    .line 7
    .line 8
    iget-object p0, p0, Lpki;->t:Lpfw;

    .line 9
    .line 10
    invoke-virtual {v0, p0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-nez v0, :cond_0

    .line 15
    .line 16
    invoke-virtual {p0}, Lpfw;->q()V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method public final ay(Lojj;)Z
    .locals 26

    .line 1
    move-object/from16 v1, p1

    .line 2
    .line 3
    if-nez v1, :cond_0

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    return v2

    .line 7
    :cond_0
    invoke-virtual/range {p0 .. p0}, Lpki;->ah()Lpea;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const/16 v3, 0x73

    .line 12
    .line 13
    const-wide v4, 0x60000000000L

    .line 14
    .line 15
    .line 16
    .line 17
    .line 18
    const/4 v10, 0x1

    .line 19
    if-eqz v0, :cond_e

    .line 20
    .line 21
    iget-object v0, v0, Lpea;->k:Lpep;

    .line 22
    .line 23
    invoke-virtual {v0}, Lpep;->p()Z

    .line 24
    .line 25
    .line 26
    move-result v11

    .line 27
    if-eqz v11, :cond_1

    .line 28
    .line 29
    iget-object v11, v1, Lojj;->u:Landroid/view/KeyEvent;

    .line 30
    .line 31
    if-eqz v11, :cond_e

    .line 32
    .line 33
    invoke-virtual {v1}, Lojj;->j()Z

    .line 34
    .line 35
    .line 36
    move-result v12

    .line 37
    if-eqz v12, :cond_e

    .line 38
    .line 39
    invoke-virtual {v11}, Landroid/view/KeyEvent;->getKeyCode()I

    .line 40
    .line 41
    .line 42
    move-result v12

    .line 43
    invoke-static {v12}, Landroid/view/KeyEvent;->isModifierKey(I)Z

    .line 44
    .line 45
    .line 46
    move-result v13

    .line 47
    if-nez v13, :cond_2

    .line 48
    .line 49
    if-eq v12, v3, :cond_2

    .line 50
    .line 51
    iget-boolean v13, v0, Lpep;->u:Z

    .line 52
    .line 53
    if-nez v13, :cond_1

    .line 54
    .line 55
    invoke-static {v12}, Lqfa;->b(I)Z

    .line 56
    .line 57
    .line 58
    move-result v12

    .line 59
    if-eqz v12, :cond_2

    .line 60
    .line 61
    :cond_1
    move-object/from16 v0, p0

    .line 62
    .line 63
    const/16 v16, 0x0

    .line 64
    .line 65
    const-wide/16 v17, 0x0

    .line 66
    .line 67
    goto/16 :goto_a

    .line 68
    .line 69
    :cond_2
    invoke-virtual {v11}, Landroid/view/KeyEvent;->getRepeatCount()I

    .line 70
    .line 71
    .line 72
    move-result v12

    .line 73
    if-gtz v12, :cond_e

    .line 74
    .line 75
    iput-boolean v10, v0, Lpep;->u:Z

    .line 76
    .line 77
    iget-object v12, v0, Lpep;->d:Lpnp;

    .line 78
    .line 79
    invoke-virtual {v11}, Landroid/view/KeyEvent;->isShiftPressed()Z

    .line 80
    .line 81
    .line 82
    move-result v13

    .line 83
    if-eq v10, v13, :cond_3

    .line 84
    .line 85
    const-wide/16 v13, 0x0

    .line 86
    .line 87
    goto :goto_0

    .line 88
    :cond_3
    const-wide/16 v13, 0x41

    .line 89
    .line 90
    :goto_0
    invoke-virtual {v11}, Landroid/view/KeyEvent;->isCapsLockOn()Z

    .line 91
    .line 92
    .line 93
    move-result v15

    .line 94
    if-eq v10, v15, :cond_4

    .line 95
    .line 96
    const-wide/16 v15, 0x0

    .line 97
    .line 98
    goto :goto_1

    .line 99
    :cond_4
    move-wide v15, v4

    .line 100
    :goto_1
    const-wide/16 v17, 0x0

    .line 101
    .line 102
    iget-object v6, v0, Lpep;->q:Lpdq;

    .line 103
    .line 104
    iget-object v6, v6, Lpdq;->e:Lpds;

    .line 105
    .line 106
    or-long/2addr v13, v15

    .line 107
    invoke-interface {v6, v13, v14}, Lpds;->b(J)V

    .line 108
    .line 109
    .line 110
    invoke-interface {v12}, Lpnp;->eD()V

    .line 111
    .line 112
    .line 113
    invoke-virtual {v11}, Landroid/view/KeyEvent;->isCapsLockOn()Z

    .line 114
    .line 115
    .line 116
    move-result v6

    .line 117
    invoke-interface {v12, v4, v5, v6}, Lpnp;->eE(JZ)V

    .line 118
    .line 119
    .line 120
    invoke-virtual {v11}, Landroid/view/KeyEvent;->isCapsLockOn()Z

    .line 121
    .line 122
    .line 123
    move-result v6

    .line 124
    if-eq v10, v6, :cond_5

    .line 125
    .line 126
    const-wide/16 v6, 0x41

    .line 127
    .line 128
    goto :goto_2

    .line 129
    :cond_5
    const-wide/16 v6, 0x40

    .line 130
    .line 131
    :goto_2
    invoke-virtual {v11}, Landroid/view/KeyEvent;->isShiftPressed()Z

    .line 132
    .line 133
    .line 134
    move-result v15

    .line 135
    invoke-interface {v12, v6, v7, v15}, Lpnp;->eE(JZ)V

    .line 136
    .line 137
    .line 138
    invoke-virtual {v11}, Landroid/view/KeyEvent;->getMetaState()I

    .line 139
    .line 140
    .line 141
    move-result v6

    .line 142
    and-int/lit8 v6, v6, 0x10

    .line 143
    .line 144
    invoke-virtual {v11}, Landroid/view/KeyEvent;->getMetaState()I

    .line 145
    .line 146
    .line 147
    move-result v7

    .line 148
    and-int/lit8 v7, v7, 0x20

    .line 149
    .line 150
    if-eqz v7, :cond_6

    .line 151
    .line 152
    move v7, v10

    .line 153
    goto :goto_3

    .line 154
    :cond_6
    const/4 v7, 0x0

    .line 155
    :goto_3
    if-eqz v6, :cond_7

    .line 156
    .line 157
    move v6, v10

    .line 158
    goto :goto_4

    .line 159
    :cond_7
    const/4 v6, 0x0

    .line 160
    :goto_4
    if-nez v7, :cond_8

    .line 161
    .line 162
    if-nez v6, :cond_8

    .line 163
    .line 164
    const/4 v15, 0x0

    .line 165
    goto :goto_5

    .line 166
    :cond_8
    move v15, v10

    .line 167
    :goto_5
    const-wide/16 v13, 0x4

    .line 168
    .line 169
    invoke-interface {v12, v13, v14, v15}, Lpnp;->eE(JZ)V

    .line 170
    .line 171
    .line 172
    const-wide v8, 0x100000000000L

    .line 173
    .line 174
    .line 175
    .line 176
    .line 177
    invoke-interface {v12, v8, v9, v7}, Lpnp;->eE(JZ)V

    .line 178
    .line 179
    .line 180
    invoke-virtual {v11}, Landroid/view/KeyEvent;->isCtrlPressed()Z

    .line 181
    .line 182
    .line 183
    move-result v15

    .line 184
    const/16 v16, 0x0

    .line 185
    .line 186
    const-wide/16 v2, 0x8

    .line 187
    .line 188
    invoke-interface {v12, v2, v3, v15}, Lpnp;->eE(JZ)V

    .line 189
    .line 190
    .line 191
    invoke-virtual {v11}, Landroid/view/KeyEvent;->isMetaPressed()Z

    .line 192
    .line 193
    .line 194
    move-result v15

    .line 195
    const-wide/16 v2, 0x10

    .line 196
    .line 197
    invoke-interface {v12, v2, v3, v15}, Lpnp;->eE(JZ)V

    .line 198
    .line 199
    .line 200
    invoke-interface {v12}, Lpnp;->eG()V

    .line 201
    .line 202
    .line 203
    iget-object v0, v0, Lpep;->r:Lpey;

    .line 204
    .line 205
    iget-object v12, v0, Lpey;->b:Ljava/util/HashMap;

    .line 206
    .line 207
    invoke-virtual {v12}, Ljava/util/HashMap;->values()Ljava/util/Collection;

    .line 208
    .line 209
    .line 210
    move-result-object v15

    .line 211
    invoke-interface {v15}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 212
    .line 213
    .line 214
    move-result-object v15

    .line 215
    :goto_6
    invoke-interface {v15}, Ljava/util/Iterator;->hasNext()Z

    .line 216
    .line 217
    .line 218
    move-result v25

    .line 219
    if-eqz v25, :cond_a

    .line 220
    .line 221
    invoke-interface {v15}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 222
    .line 223
    .line 224
    move-result-object v25

    .line 225
    move-object/from16 v2, v25

    .line 226
    .line 227
    check-cast v2, Lpex;

    .line 228
    .line 229
    iget-object v2, v2, Lpex;->b:Ljava/lang/Object;

    .line 230
    .line 231
    if-eqz v2, :cond_9

    .line 232
    .line 233
    invoke-interface {v2}, Lpnp;->eD()V

    .line 234
    .line 235
    .line 236
    :cond_9
    goto :goto_6

    .line 237
    :cond_a
    invoke-virtual {v11}, Landroid/view/KeyEvent;->isCapsLockOn()Z

    .line 238
    .line 239
    .line 240
    move-result v2

    .line 241
    invoke-virtual {v0, v4, v5, v2}, Lpey;->b(JZ)V

    .line 242
    .line 243
    .line 244
    invoke-virtual {v11}, Landroid/view/KeyEvent;->isCapsLockOn()Z

    .line 245
    .line 246
    .line 247
    move-result v2

    .line 248
    if-eq v10, v2, :cond_b

    .line 249
    .line 250
    const-wide/16 v2, 0x41

    .line 251
    .line 252
    goto :goto_7

    .line 253
    :cond_b
    const-wide/16 v2, 0x40

    .line 254
    .line 255
    :goto_7
    invoke-virtual {v11}, Landroid/view/KeyEvent;->isShiftPressed()Z

    .line 256
    .line 257
    .line 258
    move-result v15

    .line 259
    invoke-virtual {v0, v2, v3, v15}, Lpey;->b(JZ)V

    .line 260
    .line 261
    .line 262
    if-nez v6, :cond_c

    .line 263
    .line 264
    if-nez v7, :cond_c

    .line 265
    .line 266
    move/from16 v2, v16

    .line 267
    .line 268
    goto :goto_8

    .line 269
    :cond_c
    move v2, v10

    .line 270
    :goto_8
    invoke-virtual {v0, v13, v14, v2}, Lpey;->b(JZ)V

    .line 271
    .line 272
    .line 273
    invoke-virtual {v0, v8, v9, v7}, Lpey;->b(JZ)V

    .line 274
    .line 275
    .line 276
    invoke-virtual {v11}, Landroid/view/KeyEvent;->isCtrlPressed()Z

    .line 277
    .line 278
    .line 279
    move-result v2

    .line 280
    const-wide/16 v6, 0x8

    .line 281
    .line 282
    invoke-virtual {v0, v6, v7, v2}, Lpey;->b(JZ)V

    .line 283
    .line 284
    .line 285
    invoke-virtual {v11}, Landroid/view/KeyEvent;->isMetaPressed()Z

    .line 286
    .line 287
    .line 288
    move-result v2

    .line 289
    const-wide/16 v6, 0x10

    .line 290
    .line 291
    invoke-virtual {v0, v6, v7, v2}, Lpey;->b(JZ)V

    .line 292
    .line 293
    .line 294
    invoke-virtual {v12}, Ljava/util/HashMap;->values()Ljava/util/Collection;

    .line 295
    .line 296
    .line 297
    move-result-object v0

    .line 298
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 299
    .line 300
    .line 301
    move-result-object v0

    .line 302
    :goto_9
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 303
    .line 304
    .line 305
    move-result v2

    .line 306
    if-eqz v2, :cond_f

    .line 307
    .line 308
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 309
    .line 310
    .line 311
    move-result-object v2

    .line 312
    check-cast v2, Lpex;

    .line 313
    .line 314
    iget-object v2, v2, Lpex;->b:Ljava/lang/Object;

    .line 315
    .line 316
    if-eqz v2, :cond_d

    .line 317
    .line 318
    invoke-interface {v2}, Lpnp;->eG()V

    .line 319
    .line 320
    .line 321
    :cond_d
    goto :goto_9

    .line 322
    :cond_e
    const/16 v16, 0x0

    .line 323
    .line 324
    const-wide/16 v17, 0x0

    .line 325
    .line 326
    :cond_f
    move-object/from16 v0, p0

    .line 327
    .line 328
    :goto_a
    :try_start_0
    iget-object v2, v0, Lpki;->I:Lokm;

    .line 329
    .line 330
    invoke-interface {v2, v1}, Lokm;->x(Lojj;)Z

    .line 331
    .line 332
    .line 333
    move-result v2

    .line 334
    if-eqz v2, :cond_11

    .line 335
    .line 336
    invoke-virtual {v0}, Lpki;->ah()Lpea;

    .line 337
    .line 338
    .line 339
    move-result-object v0

    .line 340
    if-eqz v0, :cond_10

    .line 341
    .line 342
    iget-boolean v2, v0, Lpea;->o:Z

    .line 343
    .line 344
    if-eqz v2, :cond_10

    .line 345
    .line 346
    iget-object v0, v0, Lpea;->n:Lpes;

    .line 347
    .line 348
    invoke-virtual {v0, v1}, Lpes;->g(Lojj;)V

    .line 349
    .line 350
    .line 351
    invoke-virtual {v0, v1}, Lpes;->i(Lojj;)V

    .line 352
    .line 353
    .line 354
    invoke-virtual {v0, v1}, Lpes;->h(Lojj;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    .line 355
    .line 356
    .line 357
    :cond_10
    sget v0, Lqht;->a:I

    .line 358
    .line 359
    sget-object v0, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 360
    .line 361
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 362
    .line 363
    .line 364
    move-result-object v0

    .line 365
    check-cast v0, Lqhw;

    .line 366
    .line 367
    sget-object v2, Lojk;->b:Lojk;

    .line 368
    .line 369
    new-array v3, v10, [Ljava/lang/Object;

    .line 370
    .line 371
    aput-object v1, v3, v16

    .line 372
    .line 373
    invoke-interface {v0, v2, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 374
    .line 375
    .line 376
    move v2, v10

    .line 377
    return v2

    .line 378
    :cond_11
    :try_start_1
    invoke-virtual {v0}, Lpki;->ah()Lpea;

    .line 379
    .line 380
    .line 381
    move-result-object v2

    .line 382
    if-eqz v2, :cond_64

    .line 383
    .line 384
    const-string v0, "InputBundle.consumeEvent"

    .line 385
    .line 386
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_3

    .line 387
    .line 388
    .line 389
    :try_start_2
    invoke-static {}, La;->ak()Z

    .line 390
    .line 391
    .line 392
    move-result v0

    .line 393
    if-eqz v0, :cond_63

    .line 394
    .line 395
    iget-object v0, v2, Lpea;->s:Lpdy;

    .line 396
    .line 397
    sget-object v3, Lpdy;->b:Lpdy;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 398
    .line 399
    const-string v6, "consumeEvent"

    .line 400
    .line 401
    const-string v7, "InputBundle.java"

    .line 402
    .line 403
    const-string v8, "com/google/android/libraries/inputmethod/inputbundle/InputBundle"

    .line 404
    .line 405
    if-eq v0, v3, :cond_12

    .line 406
    .line 407
    :try_start_3
    sget-object v0, Lpea;->b:Lxhg;

    .line 408
    .line 409
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 410
    .line 411
    .line 412
    move-result-object v0

    .line 413
    check-cast v0, Lxhd;

    .line 414
    .line 415
    const/16 v3, 0x43a

    .line 416
    .line 417
    invoke-interface {v0, v8, v6, v3, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 418
    .line 419
    .line 420
    move-result-object v0

    .line 421
    check-cast v0, Lxhd;

    .line 422
    .line 423
    const-string v3, "Skip consuming an event as imeStatus is %s"

    .line 424
    .line 425
    iget-object v4, v2, Lpea;->s:Lpdy;

    .line 426
    .line 427
    invoke-interface {v0, v3, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 428
    .line 429
    .line 430
    iget-object v0, v2, Lpea;->g:Lpeb;

    .line 431
    .line 432
    invoke-interface {v0, v1}, Lpeb;->ec(Lojj;)Z

    .line 433
    .line 434
    .line 435
    move-result v0

    .line 436
    goto/16 :goto_1e

    .line 437
    .line 438
    :cond_12
    iget-object v0, v2, Lpea;->k:Lpep;

    .line 439
    .line 440
    iget-object v9, v0, Lpep;->h:Lpdy;

    .line 441
    .line 442
    if-eq v9, v3, :cond_13

    .line 443
    .line 444
    sget-object v0, Lpea;->b:Lxhg;

    .line 445
    .line 446
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 447
    .line 448
    .line 449
    move-result-object v0

    .line 450
    check-cast v0, Lxhd;

    .line 451
    .line 452
    const/16 v3, 0x43e

    .line 453
    .line 454
    invoke-interface {v0, v8, v6, v3, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 455
    .line 456
    .line 457
    move-result-object v0

    .line 458
    check-cast v0, Lxhd;

    .line 459
    .line 460
    const-string v3, "Skip consuming an event as keyboard status is %s"

    .line 461
    .line 462
    iget-object v4, v2, Lpea;->k:Lpep;

    .line 463
    .line 464
    iget-object v4, v4, Lpep;->h:Lpdy;

    .line 465
    .line 466
    invoke-interface {v0, v3, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 467
    .line 468
    .line 469
    iget-object v0, v2, Lpea;->g:Lpeb;

    .line 470
    .line 471
    invoke-interface {v0, v1}, Lpeb;->ec(Lojj;)Z

    .line 472
    .line 473
    .line 474
    move-result v0

    .line 475
    goto/16 :goto_1e

    .line 476
    .line 477
    :cond_13
    invoke-virtual {v1}, Lojj;->g()Lqey;

    .line 478
    .line 479
    .line 480
    move-result-object v9

    .line 481
    if-nez v9, :cond_14

    .line 482
    .line 483
    sget-object v0, Lpea;->b:Lxhg;

    .line 484
    .line 485
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 486
    .line 487
    .line 488
    move-result-object v0

    .line 489
    check-cast v0, Lxhd;

    .line 490
    .line 491
    const-string v3, "isValidEvent"

    .line 492
    .line 493
    const/16 v4, 0x477

    .line 494
    .line 495
    invoke-interface {v0, v8, v3, v4, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 496
    .line 497
    .line 498
    move-result-object v0

    .line 499
    check-cast v0, Lxhd;

    .line 500
    .line 501
    const-string v3, "Skip consuming an event as keydata is empty."

    .line 502
    .line 503
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 504
    .line 505
    .line 506
    goto/16 :goto_1d

    .line 507
    .line 508
    :cond_14
    iget v9, v9, Lqey;->c:I
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 509
    .line 510
    const/16 v11, 0xee

    .line 511
    .line 512
    if-eq v9, v11, :cond_62

    .line 513
    .line 514
    :try_start_4
    iget-object v9, v0, Lpep;->d:Lpnp;

    .line 515
    .line 516
    if-eqz v9, :cond_15

    .line 517
    .line 518
    iget v11, v1, Lojj;->w:I

    .line 519
    .line 520
    if-eq v11, v10, :cond_15

    .line 521
    .line 522
    invoke-virtual {v1}, Lojj;->k()Z

    .line 523
    .line 524
    .line 525
    move-result v11

    .line 526
    if-nez v11, :cond_15

    .line 527
    .line 528
    invoke-interface {v9}, Lpnp;->ex()J

    .line 529
    .line 530
    .line 531
    move-result-wide v11

    .line 532
    invoke-static {v11, v12}, Lqev;->r(J)I

    .line 533
    .line 534
    .line 535
    move-result v11

    .line 536
    iput v11, v1, Lojj;->h:I

    .line 537
    .line 538
    :cond_15
    if-eqz v9, :cond_16

    .line 539
    .line 540
    invoke-interface {v9}, Lpnp;->eD()V

    .line 541
    .line 542
    .line 543
    :cond_16
    iget-boolean v9, v2, Lpea;->o:Z

    .line 544
    .line 545
    if-eqz v9, :cond_17

    .line 546
    .line 547
    iget-object v11, v2, Lpea;->n:Lpes;

    .line 548
    .line 549
    invoke-virtual {v11, v1}, Lpes;->g(Lojj;)V

    .line 550
    .line 551
    .line 552
    goto :goto_b

    .line 553
    :cond_17
    iget-object v11, v2, Lpea;->l:Lpeu;

    .line 554
    .line 555
    invoke-virtual {v1}, Lojj;->k()Z

    .line 556
    .line 557
    .line 558
    move-result v12

    .line 559
    if-nez v12, :cond_19

    .line 560
    .line 561
    iget-object v12, v11, Lpeu;->c:Lpdq;

    .line 562
    .line 563
    if-eqz v12, :cond_18

    .line 564
    .line 565
    invoke-virtual {v12}, Lpdq;->d()V

    .line 566
    .line 567
    .line 568
    :cond_18
    iget v12, v11, Lpeu;->n:I

    .line 569
    .line 570
    add-int/2addr v12, v10

    .line 571
    iput v12, v11, Lpeu;->n:I

    .line 572
    .line 573
    if-ne v12, v10, :cond_19

    .line 574
    .line 575
    iget v12, v1, Lojj;->w:I

    .line 576
    .line 577
    if-eq v12, v10, :cond_19

    .line 578
    .line 579
    iget-boolean v12, v11, Lpeu;->d:Z

    .line 580
    .line 581
    if-eqz v12, :cond_19

    .line 582
    .line 583
    invoke-virtual {v11}, Lpeu;->g()J

    .line 584
    .line 585
    .line 586
    move-result-wide v12

    .line 587
    iput-wide v12, v11, Lpeu;->l:J

    .line 588
    .line 589
    iput-boolean v10, v11, Lpeu;->h:Z

    .line 590
    .line 591
    move/from16 v12, v16

    .line 592
    .line 593
    iput-boolean v12, v11, Lpeu;->i:Z

    .line 594
    .line 595
    iput v12, v11, Lpeu;->j:I

    .line 596
    .line 597
    :cond_19
    :goto_b
    invoke-virtual {v0}, Lpep;->p()Z

    .line 598
    .line 599
    .line 600
    move-result v11
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 601
    const-string v12, "KeyboardWrapper.java"

    .line 602
    .line 603
    const-string v13, "com/google/android/libraries/inputmethod/inputbundle/KeyboardWrapper"

    .line 604
    .line 605
    if-nez v11, :cond_1b

    .line 606
    .line 607
    :try_start_5
    sget-object v11, Lpep;->a:Lxhg;

    .line 608
    .line 609
    invoke-virtual {v11}, Lxgw;->b()Lxhu;

    .line 610
    .line 611
    .line 612
    move-result-object v11

    .line 613
    check-cast v11, Lxhd;

    .line 614
    .line 615
    const/16 v14, 0x1b0

    .line 616
    .line 617
    invoke-interface {v11, v13, v6, v14, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 618
    .line 619
    .line 620
    move-result-object v6

    .line 621
    check-cast v6, Lxhd;

    .line 622
    .line 623
    const-string v11, "Skip consuming an event as current keyboard is deactivated (state=%s, keyboard existence=%s)"

    .line 624
    .line 625
    iget-object v14, v0, Lpep;->h:Lpdy;

    .line 626
    .line 627
    iget-object v15, v0, Lpep;->d:Lpnp;

    .line 628
    .line 629
    if-eqz v15, :cond_1a

    .line 630
    .line 631
    move v15, v10

    .line 632
    goto :goto_c

    .line 633
    :cond_1a
    const/4 v15, 0x0

    .line 634
    :goto_c
    invoke-interface {v6, v11, v14, v15}, Lxhd;->J(Ljava/lang/String;Ljava/lang/Object;Z)V

    .line 635
    .line 636
    .line 637
    :cond_1b
    iget-object v6, v0, Lpep;->d:Lpnp;

    .line 638
    .line 639
    if-eqz v6, :cond_1c

    .line 640
    .line 641
    invoke-interface {v6, v1}, Lpnp;->m(Lojj;)Z

    .line 642
    .line 643
    .line 644
    move-result v6

    .line 645
    if-nez v6, :cond_1d

    .line 646
    .line 647
    :cond_1c
    iget-object v6, v0, Lpep;->r:Lpey;

    .line 648
    .line 649
    invoke-virtual {v6, v1}, Lpey;->m(Lojj;)Z

    .line 650
    .line 651
    .line 652
    move-result v6

    .line 653
    if-nez v6, :cond_1d

    .line 654
    .line 655
    iget-object v6, v1, Lojj;->b:[Lqey;

    .line 656
    .line 657
    const/16 v16, 0x0

    .line 658
    .line 659
    aget-object v6, v6, v16

    .line 660
    .line 661
    iget v6, v6, Lqey;->c:I
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 662
    .line 663
    const/16 v11, -0x2729

    .line 664
    .line 665
    if-eq v6, v11, :cond_1d

    .line 666
    .line 667
    const/16 v11, -0x272a

    .line 668
    .line 669
    if-eq v6, v11, :cond_1d

    .line 670
    .line 671
    const/4 v6, 0x0

    .line 672
    goto :goto_d

    .line 673
    :cond_1d
    move v6, v10

    .line 674
    :goto_d
    if-nez v6, :cond_5d

    .line 675
    .line 676
    if-nez v9, :cond_30

    .line 677
    .line 678
    :try_start_6
    iget-object v9, v2, Lpea;->l:Lpeu;

    .line 679
    .line 680
    invoke-virtual {v1}, Lojj;->k()Z

    .line 681
    .line 682
    .line 683
    move-result v11

    .line 684
    if-nez v11, :cond_30

    .line 685
    .line 686
    iget v11, v1, Lojj;->w:I

    .line 687
    .line 688
    if-eq v11, v10, :cond_30

    .line 689
    .line 690
    invoke-virtual {v1}, Lojj;->g()Lqey;

    .line 691
    .line 692
    .line 693
    move-result-object v11

    .line 694
    if-eqz v11, :cond_30

    .line 695
    .line 696
    iget-object v14, v1, Lojj;->a:Lqdz;

    .line 697
    .line 698
    iget-boolean v15, v9, Lpeu;->h:Z

    .line 699
    .line 700
    if-eqz v15, :cond_30

    .line 701
    .line 702
    iget-boolean v15, v9, Lpeu;->d:Z

    .line 703
    .line 704
    if-eqz v15, :cond_30

    .line 705
    .line 706
    iput-boolean v10, v9, Lpeu;->i:Z

    .line 707
    .line 708
    iget v11, v11, Lqey;->c:I

    .line 709
    .line 710
    iput v11, v9, Lpeu;->j:I

    .line 711
    .line 712
    const/16 v15, -0x2731

    .line 713
    .line 714
    if-eq v11, v15, :cond_2e

    .line 715
    .line 716
    const/16 v15, -0x2730

    .line 717
    .line 718
    if-eq v11, v15, :cond_2d

    .line 719
    .line 720
    const/16 v15, -0x271d

    .line 721
    .line 722
    if-eq v11, v15, :cond_2c

    .line 723
    .line 724
    const/16 v15, -0x271c

    .line 725
    .line 726
    if-eq v11, v15, :cond_2b

    .line 727
    .line 728
    const/16 v15, 0x3b

    .line 729
    .line 730
    if-eq v11, v15, :cond_24

    .line 731
    .line 732
    const/16 v15, 0x3c

    .line 733
    .line 734
    if-eq v11, v15, :cond_24

    .line 735
    .line 736
    const/16 v15, 0x73

    .line 737
    .line 738
    if-eq v11, v15, :cond_20

    .line 739
    .line 740
    iget v4, v9, Lpeu;->g:I

    .line 741
    .line 742
    if-lez v4, :cond_30

    .line 743
    .line 744
    iget-boolean v4, v9, Lpeu;->k:Z

    .line 745
    .line 746
    if-nez v4, :cond_30

    .line 747
    .line 748
    invoke-virtual {v9}, Lpeu;->k()Z

    .line 749
    .line 750
    .line 751
    move-result v4

    .line 752
    if-nez v4, :cond_1e

    .line 753
    .line 754
    invoke-virtual {v9}, Lpeu;->i()Z

    .line 755
    .line 756
    .line 757
    move-result v4

    .line 758
    if-eqz v4, :cond_30

    .line 759
    .line 760
    :cond_1e
    iget-object v4, v9, Lpeu;->b:Lpnp;

    .line 761
    .line 762
    if-eqz v4, :cond_1f

    .line 763
    .line 764
    const-wide/16 v14, 0x21

    .line 765
    .line 766
    invoke-interface {v4, v14, v15, v10}, Lpnp;->eE(JZ)V

    .line 767
    .line 768
    .line 769
    :cond_1f
    iput-boolean v10, v9, Lpeu;->k:Z

    .line 770
    .line 771
    goto/16 :goto_10

    .line 772
    .line 773
    :cond_20
    iget-object v4, v9, Lpeu;->b:Lpnp;

    .line 774
    .line 775
    iget-boolean v5, v9, Lpeu;->f:Z

    .line 776
    .line 777
    if-eqz v5, :cond_30

    .line 778
    .line 779
    if-eqz v4, :cond_30

    .line 780
    .line 781
    const-wide/16 v10, 0x63

    .line 782
    .line 783
    const/4 v5, 0x0

    .line 784
    invoke-interface {v4, v10, v11, v5}, Lpnp;->eE(JZ)V

    .line 785
    .line 786
    .line 787
    invoke-virtual {v9}, Lpeu;->i()Z

    .line 788
    .line 789
    .line 790
    move-result v5

    .line 791
    if-nez v5, :cond_21

    .line 792
    .line 793
    invoke-virtual {v9}, Lpeu;->j()Z

    .line 794
    .line 795
    .line 796
    move-result v5

    .line 797
    if-eqz v5, :cond_22

    .line 798
    .line 799
    :cond_21
    invoke-virtual {v9}, Lpeu;->i()Z

    .line 800
    .line 801
    .line 802
    move-result v5

    .line 803
    if-eqz v5, :cond_23

    .line 804
    .line 805
    sget-object v5, Lqdz;->b:Lqdz;

    .line 806
    .line 807
    if-eq v14, v5, :cond_22

    .line 808
    .line 809
    sget-object v5, Lqdz;->g:Lqdz;

    .line 810
    .line 811
    if-ne v14, v5, :cond_23

    .line 812
    .line 813
    :cond_22
    const/4 v5, 0x1

    .line 814
    goto :goto_e

    .line 815
    :cond_23
    const/4 v5, 0x0

    .line 816
    :goto_e
    const-wide v10, 0x60000000000L

    .line 817
    .line 818
    .line 819
    .line 820
    .line 821
    invoke-interface {v4, v10, v11, v5}, Lpnp;->eE(JZ)V

    .line 822
    .line 823
    .line 824
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 825
    .line 826
    .line 827
    move-result-wide v4

    .line 828
    iput-wide v4, v9, Lpeu;->m:J

    .line 829
    .line 830
    goto/16 :goto_10

    .line 831
    .line 832
    :cond_24
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 833
    .line 834
    .line 835
    move-result-wide v10

    .line 836
    const-wide/16 v19, 0x3

    .line 837
    .line 838
    iget-wide v4, v9, Lpeu;->m:J

    .line 839
    .line 840
    sub-long/2addr v10, v4

    .line 841
    const-wide/16 v23, -0x1

    .line 842
    .line 843
    cmp-long v4, v4, v23

    .line 844
    .line 845
    if-eqz v4, :cond_25

    .line 846
    .line 847
    sget-wide v4, Lpeu;->a:J

    .line 848
    .line 849
    cmp-long v4, v10, v4

    .line 850
    .line 851
    if-ltz v4, :cond_5d

    .line 852
    .line 853
    :cond_25
    iget-object v4, v9, Lpeu;->b:Lpnp;

    .line 854
    .line 855
    iget v5, v9, Lpeu;->g:I

    .line 856
    .line 857
    const/4 v15, 0x1

    .line 858
    if-ne v5, v15, :cond_30

    .line 859
    .line 860
    if-eqz v4, :cond_30

    .line 861
    .line 862
    iget-wide v10, v9, Lpeu;->l:J

    .line 863
    .line 864
    cmp-long v5, v10, v17

    .line 865
    .line 866
    const-wide/16 v10, 0x41

    .line 867
    .line 868
    if-nez v5, :cond_26

    .line 869
    .line 870
    invoke-interface {v4, v10, v11, v15}, Lpnp;->eE(JZ)V

    .line 871
    .line 872
    .line 873
    goto/16 :goto_10

    .line 874
    .line 875
    :cond_26
    invoke-virtual {v9}, Lpeu;->j()Z

    .line 876
    .line 877
    .line 878
    move-result v5

    .line 879
    if-eqz v5, :cond_28

    .line 880
    .line 881
    move-wide/from16 v21, v10

    .line 882
    .line 883
    iget-wide v10, v9, Lpeu;->l:J

    .line 884
    .line 885
    and-long v10, v10, v21

    .line 886
    .line 887
    cmp-long v5, v10, v21

    .line 888
    .line 889
    if-nez v5, :cond_27

    .line 890
    .line 891
    const/4 v15, 0x1

    .line 892
    goto :goto_f

    .line 893
    :cond_27
    const/4 v15, 0x0

    .line 894
    :goto_f
    const/4 v5, 0x1

    .line 895
    xor-int/lit8 v9, v15, 0x1

    .line 896
    .line 897
    move-wide/from16 v10, v21

    .line 898
    .line 899
    invoke-interface {v4, v10, v11, v9}, Lpnp;->eE(JZ)V

    .line 900
    .line 901
    .line 902
    goto/16 :goto_10

    .line 903
    .line 904
    :cond_28
    invoke-virtual {v9}, Lpeu;->k()Z

    .line 905
    .line 906
    .line 907
    move-result v5

    .line 908
    if-eqz v5, :cond_29

    .line 909
    .line 910
    const-wide v9, 0x20000000041L

    .line 911
    .line 912
    .line 913
    .line 914
    .line 915
    const/4 v5, 0x0

    .line 916
    invoke-interface {v4, v9, v10, v5}, Lpnp;->eE(JZ)V

    .line 917
    .line 918
    .line 919
    goto :goto_10

    .line 920
    :cond_29
    invoke-virtual {v9}, Lpeu;->i()Z

    .line 921
    .line 922
    .line 923
    move-result v5

    .line 924
    if-nez v5, :cond_2a

    .line 925
    .line 926
    iget-wide v9, v9, Lpeu;->l:J

    .line 927
    .line 928
    and-long v9, v9, v19

    .line 929
    .line 930
    cmp-long v5, v9, v19

    .line 931
    .line 932
    if-nez v5, :cond_30

    .line 933
    .line 934
    :cond_2a
    const-wide v9, 0x60000000063L

    .line 935
    .line 936
    .line 937
    .line 938
    .line 939
    const/4 v5, 0x0

    .line 940
    invoke-interface {v4, v9, v10, v5}, Lpnp;->eE(JZ)V

    .line 941
    .line 942
    .line 943
    goto :goto_10

    .line 944
    :cond_2b
    const-wide/16 v19, 0x3

    .line 945
    .line 946
    iget-boolean v4, v9, Lpeu;->e:Z

    .line 947
    .line 948
    if-eqz v4, :cond_30

    .line 949
    .line 950
    iget-object v4, v9, Lpeu;->b:Lpnp;

    .line 951
    .line 952
    if-eqz v4, :cond_30

    .line 953
    .line 954
    const-wide/16 v10, 0x60

    .line 955
    .line 956
    const/4 v5, 0x0

    .line 957
    invoke-interface {v4, v10, v11, v5}, Lpnp;->eE(JZ)V

    .line 958
    .line 959
    .line 960
    iget-object v4, v9, Lpeu;->b:Lpnp;

    .line 961
    .line 962
    move-wide/from16 v10, v19

    .line 963
    .line 964
    const/4 v15, 0x1

    .line 965
    invoke-interface {v4, v10, v11, v15}, Lpnp;->eE(JZ)V

    .line 966
    .line 967
    .line 968
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 969
    .line 970
    .line 971
    move-result-wide v4

    .line 972
    iput-wide v4, v9, Lpeu;->m:J

    .line 973
    .line 974
    goto :goto_10

    .line 975
    :cond_2c
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 976
    .line 977
    .line 978
    move-result-wide v4

    .line 979
    iput-wide v4, v9, Lpeu;->m:J

    .line 980
    .line 981
    iget-object v4, v9, Lpeu;->b:Lpnp;

    .line 982
    .line 983
    if-eqz v4, :cond_30

    .line 984
    .line 985
    const-wide/16 v9, 0x63

    .line 986
    .line 987
    const/4 v5, 0x0

    .line 988
    invoke-interface {v4, v9, v10, v5}, Lpnp;->eE(JZ)V

    .line 989
    .line 990
    .line 991
    goto :goto_10

    .line 992
    :cond_2d
    iget v4, v9, Lpeu;->g:I

    .line 993
    .line 994
    const/4 v15, 0x1

    .line 995
    add-int/2addr v4, v15

    .line 996
    iput v4, v9, Lpeu;->g:I

    .line 997
    .line 998
    goto :goto_10

    .line 999
    :cond_2e
    iget v4, v9, Lpeu;->g:I

    .line 1000
    .line 1001
    if-lez v4, :cond_2f

    .line 1002
    .line 1003
    add-int/lit8 v4, v4, -0x1

    .line 1004
    .line 1005
    iput v4, v9, Lpeu;->g:I

    .line 1006
    .line 1007
    :cond_2f
    iget-boolean v4, v9, Lpeu;->k:Z

    .line 1008
    .line 1009
    if-eqz v4, :cond_30

    .line 1010
    .line 1011
    iget-object v4, v9, Lpeu;->c:Lpdq;

    .line 1012
    .line 1013
    if-eqz v4, :cond_30

    .line 1014
    .line 1015
    invoke-virtual {v4}, Lpdq;->e()V

    .line 1016
    .line 1017
    .line 1018
    :cond_30
    :goto_10
    invoke-virtual {v1}, Lojj;->k()Z

    .line 1019
    .line 1020
    .line 1021
    move-result v4

    .line 1022
    if-eqz v4, :cond_31

    .line 1023
    .line 1024
    iget-object v4, v1, Lojj;->a:Lqdz;

    .line 1025
    .line 1026
    sget-object v5, Lqdz;->i:Lqdz;

    .line 1027
    .line 1028
    if-eq v4, v5, :cond_5c

    .line 1029
    .line 1030
    :cond_31
    invoke-virtual {v1}, Lojj;->a()I

    .line 1031
    .line 1032
    .line 1033
    move-result v4

    .line 1034
    const/4 v5, 0x4

    .line 1035
    if-eq v4, v5, :cond_5c

    .line 1036
    .line 1037
    iget-object v5, v1, Lojj;->b:[Lqey;

    .line 1038
    .line 1039
    const/16 v16, 0x0

    .line 1040
    .line 1041
    aget-object v5, v5, v16

    .line 1042
    .line 1043
    iget v9, v5, Lqey;->c:I
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 1044
    .line 1045
    const/16 v10, -0x27e2

    .line 1046
    .line 1047
    const-string v11, "handleSpecialEvent"

    .line 1048
    .line 1049
    if-eq v9, v10, :cond_59

    .line 1050
    .line 1051
    const/16 v10, -0x27d6

    .line 1052
    .line 1053
    if-eq v9, v10, :cond_56

    .line 1054
    .line 1055
    const/16 v10, -0x2778

    .line 1056
    .line 1057
    if-eq v9, v10, :cond_53

    .line 1058
    .line 1059
    const/16 v10, -0x276f

    .line 1060
    .line 1061
    const-string v14, ""

    .line 1062
    .line 1063
    if-eq v9, v10, :cond_4f

    .line 1064
    .line 1065
    const/16 v10, -0x276a

    .line 1066
    .line 1067
    if-eq v9, v10, :cond_4d

    .line 1068
    .line 1069
    const/16 v10, -0x275d

    .line 1070
    .line 1071
    if-eq v9, v10, :cond_4c

    .line 1072
    .line 1073
    const/16 v10, -0x2739

    .line 1074
    .line 1075
    if-eq v9, v10, :cond_5d

    .line 1076
    .line 1077
    const/16 v10, -0x2728

    .line 1078
    .line 1079
    if-eq v9, v10, :cond_4b

    .line 1080
    .line 1081
    const/16 v10, -0x2724

    .line 1082
    .line 1083
    if-eq v9, v10, :cond_45

    .line 1084
    .line 1085
    const/16 v10, -0x2722

    .line 1086
    .line 1087
    if-eq v9, v10, :cond_44

    .line 1088
    .line 1089
    const/16 v10, -0x27b5

    .line 1090
    .line 1091
    if-eq v9, v10, :cond_42

    .line 1092
    .line 1093
    const/16 v3, -0x27b4

    .line 1094
    .line 1095
    if-eq v9, v3, :cond_41

    .line 1096
    .line 1097
    const/16 v3, -0x272f

    .line 1098
    .line 1099
    if-eq v9, v3, :cond_40

    .line 1100
    .line 1101
    const/16 v3, -0x272e

    .line 1102
    .line 1103
    if-eq v9, v3, :cond_3d

    .line 1104
    .line 1105
    packed-switch v9, :pswitch_data_0

    .line 1106
    .line 1107
    .line 1108
    packed-switch v9, :pswitch_data_1

    .line 1109
    .line 1110
    .line 1111
    packed-switch v9, :pswitch_data_2

    .line 1112
    .line 1113
    .line 1114
    :try_start_7
    iget v0, v2, Lpea;->y:I

    .line 1115
    .line 1116
    iget-object v3, v1, Lojj;->l:Ljava/lang/Object;

    .line 1117
    .line 1118
    iget-object v5, v2, Lpea;->u:Ljava/lang/Object;

    .line 1119
    .line 1120
    if-eq v3, v5, :cond_33

    .line 1121
    .line 1122
    iget v3, v1, Lojj;->h:I

    .line 1123
    .line 1124
    iget-object v5, v2, Lpea;->h:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 1125
    .line 1126
    iget v5, v5, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->s:I

    .line 1127
    .line 1128
    and-int/2addr v3, v5

    .line 1129
    if-eqz v3, :cond_32

    .line 1130
    .line 1131
    invoke-virtual {v1}, Lojj;->g()Lqey;

    .line 1132
    .line 1133
    .line 1134
    move-result-object v3

    .line 1135
    if-eqz v3, :cond_33

    .line 1136
    .line 1137
    iget-object v3, v3, Lqey;->e:Ljava/lang/Object;

    .line 1138
    .line 1139
    instance-of v3, v3, Ljava/lang/CharSequence;

    .line 1140
    .line 1141
    if-eqz v3, :cond_33

    .line 1142
    .line 1143
    :cond_32
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 1144
    .line 1145
    .line 1146
    move-result-wide v7

    .line 1147
    invoke-virtual {v2}, Lpea;->c()Lozy;

    .line 1148
    .line 1149
    .line 1150
    move-result-object v3

    .line 1151
    invoke-interface {v3, v1}, Lozy;->p(Lojj;)Z

    .line 1152
    .line 1153
    .line 1154
    move-result v3

    .line 1155
    goto :goto_11

    .line 1156
    :cond_33
    move-wide/from16 v7, v17

    .line 1157
    .line 1158
    const/4 v3, 0x0

    .line 1159
    :goto_11
    iget-object v5, v2, Lpea;->m:Lpdq;

    .line 1160
    .line 1161
    invoke-virtual {v5, v1, v3}, Lpdq;->c(Lojj;Z)V

    .line 1162
    .line 1163
    .line 1164
    if-eqz v3, :cond_34

    .line 1165
    .line 1166
    iget-wide v3, v1, Lojj;->j:J

    .line 1167
    .line 1168
    cmp-long v0, v3, v17

    .line 1169
    .line 1170
    if-lez v0, :cond_5d

    .line 1171
    .line 1172
    invoke-virtual {v2}, Lpea;->n()Lqhw;

    .line 1173
    .line 1174
    .line 1175
    move-result-object v0

    .line 1176
    sget-object v3, Lqik;->c:Lqik;

    .line 1177
    .line 1178
    iget-wide v4, v1, Lojj;->j:J

    .line 1179
    .line 1180
    sub-long/2addr v7, v4

    .line 1181
    invoke-interface {v0, v3, v7, v8}, Lqhw;->p(Lqif;J)V

    .line 1182
    .line 1183
    .line 1184
    goto/16 :goto_18

    .line 1185
    .line 1186
    :cond_34
    invoke-virtual {v1}, Lojj;->k()Z

    .line 1187
    .line 1188
    .line 1189
    move-result v3

    .line 1190
    if-eqz v3, :cond_35

    .line 1191
    .line 1192
    const/4 v15, 0x1

    .line 1193
    if-eq v0, v15, :cond_35

    .line 1194
    .line 1195
    iget v0, v2, Lpea;->y:I

    .line 1196
    .line 1197
    if-ne v0, v15, :cond_35

    .line 1198
    .line 1199
    invoke-virtual {v2}, Lpea;->f()Lpfg;

    .line 1200
    .line 1201
    .line 1202
    move-result-object v0

    .line 1203
    invoke-interface {v0}, Lpfg;->k()I

    .line 1204
    .line 1205
    .line 1206
    :cond_35
    invoke-virtual {v2}, Lpea;->n()Lqhw;

    .line 1207
    .line 1208
    .line 1209
    move-result-object v0

    .line 1210
    sget-object v3, Lojk;->a:Lojk;

    .line 1211
    .line 1212
    const/4 v5, 0x0

    .line 1213
    new-array v7, v5, [Ljava/lang/Object;

    .line 1214
    .line 1215
    invoke-interface {v0, v3, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1216
    .line 1217
    .line 1218
    invoke-virtual {v2, v4, v1}, Lpea;->N(ILojj;)Z

    .line 1219
    .line 1220
    .line 1221
    move-result v0

    .line 1222
    if-eqz v0, :cond_5c

    .line 1223
    .line 1224
    goto/16 :goto_18

    .line 1225
    .line 1226
    :pswitch_0
    iget-object v0, v5, Lqey;->e:Ljava/lang/Object;

    .line 1227
    .line 1228
    instance-of v3, v0, Ltoi;

    .line 1229
    .line 1230
    if-eqz v3, :cond_37

    .line 1231
    .line 1232
    check-cast v0, Ltoi;

    .line 1233
    .line 1234
    iget-object v3, v0, Ltoi;->a:Lozm;

    .line 1235
    .line 1236
    iget v4, v3, Lozm;->w:I

    .line 1237
    .line 1238
    const/4 v5, 0x6

    .line 1239
    if-eq v4, v5, :cond_36

    .line 1240
    .line 1241
    const/16 v5, 0xa

    .line 1242
    .line 1243
    if-eq v4, v5, :cond_36

    .line 1244
    .line 1245
    invoke-virtual {v2}, Lpea;->c()Lozy;

    .line 1246
    .line 1247
    .line 1248
    move-result-object v4

    .line 1249
    const/4 v15, 0x1

    .line 1250
    invoke-interface {v4, v3, v15}, Lozy;->t(Lozm;Z)V

    .line 1251
    .line 1252
    .line 1253
    invoke-virtual {v2}, Lpea;->n()Lqhw;

    .line 1254
    .line 1255
    .line 1256
    move-result-object v3

    .line 1257
    sget-object v4, Lpee;->e:Lpee;

    .line 1258
    .line 1259
    iget-object v5, v1, Lojj;->s:Lqgi;

    .line 1260
    .line 1261
    invoke-static {v5}, Lpea;->d(Lqgi;)Lpdz;

    .line 1262
    .line 1263
    .line 1264
    move-result-object v5

    .line 1265
    const/4 v7, 0x2

    .line 1266
    new-array v7, v7, [Ljava/lang/Object;

    .line 1267
    .line 1268
    const/16 v16, 0x0

    .line 1269
    .line 1270
    aput-object v0, v7, v16

    .line 1271
    .line 1272
    const/4 v15, 0x1

    .line 1273
    aput-object v5, v7, v15

    .line 1274
    .line 1275
    invoke-interface {v3, v4, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1276
    .line 1277
    .line 1278
    goto/16 :goto_16

    .line 1279
    .line 1280
    :cond_36
    sget-object v0, Lpea;->b:Lxhg;

    .line 1281
    .line 1282
    sget-object v3, Lood;->a:Lood;

    .line 1283
    .line 1284
    invoke-virtual {v0, v3}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1285
    .line 1286
    .line 1287
    move-result-object v0

    .line 1288
    const/16 v3, 0x31c

    .line 1289
    .line 1290
    invoke-interface {v0, v8, v11, v3, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1291
    .line 1292
    .line 1293
    move-result-object v0

    .line 1294
    check-cast v0, Lxhd;

    .line 1295
    .line 1296
    const-string v3, "CANDIDATE_SELECT: expected text candidate"

    .line 1297
    .line 1298
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 1299
    .line 1300
    .line 1301
    goto/16 :goto_18

    .line 1302
    .line 1303
    :cond_37
    sget-object v0, Lpea;->b:Lxhg;

    .line 1304
    .line 1305
    sget-object v3, Lood;->a:Lood;

    .line 1306
    .line 1307
    invoke-virtual {v0, v3}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1308
    .line 1309
    .line 1310
    move-result-object v0

    .line 1311
    const/16 v3, 0x316

    .line 1312
    .line 1313
    invoke-interface {v0, v8, v11, v3, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1314
    .line 1315
    .line 1316
    move-result-object v0

    .line 1317
    check-cast v0, Lxhd;

    .line 1318
    .line 1319
    const-string v3, "CANDIDATE_SELECT: data not a CandidateData"

    .line 1320
    .line 1321
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 1322
    .line 1323
    .line 1324
    goto/16 :goto_18

    .line 1325
    .line 1326
    :pswitch_1
    invoke-virtual {v2}, Lpea;->c()Lozy;

    .line 1327
    .line 1328
    .line 1329
    move-result-object v0

    .line 1330
    iget-object v3, v5, Lqey;->e:Ljava/lang/Object;

    .line 1331
    .line 1332
    check-cast v3, Lozm;

    .line 1333
    .line 1334
    const/4 v15, 0x1

    .line 1335
    invoke-interface {v0, v3, v15}, Lozy;->s(Lozm;Z)V

    .line 1336
    .line 1337
    .line 1338
    goto/16 :goto_16

    .line 1339
    .line 1340
    :pswitch_2
    iget-object v0, v5, Lqey;->e:Ljava/lang/Object;

    .line 1341
    .line 1342
    sget-object v3, Lqge;->a:Lxhg;

    .line 1343
    .line 1344
    invoke-static {v0}, Lqev;->q(Ljava/lang/Object;)Lqge;

    .line 1345
    .line 1346
    .line 1347
    move-result-object v0

    .line 1348
    if-nez v0, :cond_38

    .line 1349
    .line 1350
    sget-object v0, Lpea;->b:Lxhg;

    .line 1351
    .line 1352
    sget-object v3, Lood;->a:Lood;

    .line 1353
    .line 1354
    invoke-virtual {v0, v3}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1355
    .line 1356
    .line 1357
    move-result-object v0

    .line 1358
    const/16 v3, 0x347

    .line 1359
    .line 1360
    invoke-interface {v0, v8, v11, v3, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1361
    .line 1362
    .line 1363
    move-result-object v0

    .line 1364
    check-cast v0, Lxhd;

    .line 1365
    .line 1366
    const-string v3, "SWITCH_KEYBOARD: data is empty"

    .line 1367
    .line 1368
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 1369
    .line 1370
    .line 1371
    goto/16 :goto_18

    .line 1372
    .line 1373
    :cond_38
    new-instance v3, Lqgf;

    .line 1374
    .line 1375
    invoke-direct {v3, v0}, Lqgf;-><init>(Lqge;)V

    .line 1376
    .line 1377
    .line 1378
    invoke-virtual {v2, v3}, Lpea;->k(Lqgf;)Lqgf;

    .line 1379
    .line 1380
    .line 1381
    move-result-object v0

    .line 1382
    invoke-virtual {v2, v0}, Lpea;->I(Lqgf;)V

    .line 1383
    .line 1384
    .line 1385
    goto/16 :goto_18

    .line 1386
    .line 1387
    :pswitch_3
    iget-object v0, v2, Lpea;->f:Landroid/content/Context;

    .line 1388
    .line 1389
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 1390
    .line 1391
    .line 1392
    move-result-object v0

    .line 1393
    invoke-virtual {v2}, Lpea;->o()Lskw;

    .line 1394
    .line 1395
    .line 1396
    move-result-object v3

    .line 1397
    iget-object v3, v3, Lskw;->g:Ljava/lang/String;

    .line 1398
    .line 1399
    if-eqz v3, :cond_39

    .line 1400
    .line 1401
    invoke-virtual {v2}, Lpea;->o()Lskw;

    .line 1402
    .line 1403
    .line 1404
    move-result-object v3

    .line 1405
    iget-object v3, v3, Lskw;->g:Ljava/lang/String;

    .line 1406
    .line 1407
    const-string v4, "zh"

    .line 1408
    .line 1409
    invoke-static {v3, v4}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 1410
    .line 1411
    .line 1412
    move-result v3

    .line 1413
    if-eqz v3, :cond_39

    .line 1414
    .line 1415
    const v3, 0x7f140a94

    .line 1416
    .line 1417
    .line 1418
    const/4 v4, 0x0

    .line 1419
    goto :goto_12

    .line 1420
    :cond_39
    const v3, 0x7f140a93

    .line 1421
    .line 1422
    .line 1423
    const/4 v4, 0x1

    .line 1424
    :goto_12
    invoke-virtual {v0, v3, v14}, Lcgm;->o(ILjava/lang/String;)Ljava/lang/String;

    .line 1425
    .line 1426
    .line 1427
    move-result-object v5

    .line 1428
    invoke-virtual {v5}, Ljava/lang/String;->hashCode()I

    .line 1429
    .line 1430
    .line 1431
    move-result v7
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_0

    .line 1432
    const v8, 0x32a007

    .line 1433
    .line 1434
    .line 1435
    const-string v9, "right"

    .line 1436
    .line 1437
    if-eq v7, v8, :cond_3a

    .line 1438
    .line 1439
    const v4, 0x677c21c

    .line 1440
    .line 1441
    .line 1442
    if-ne v7, v4, :cond_3b

    .line 1443
    .line 1444
    invoke-virtual {v5, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1445
    .line 1446
    .line 1447
    move-result v4

    .line 1448
    if-eqz v4, :cond_3b

    .line 1449
    .line 1450
    :try_start_8
    const-string v9, "left"
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_0

    .line 1451
    .line 1452
    goto :goto_13

    .line 1453
    :cond_3a
    const-string v7, "left"

    .line 1454
    .line 1455
    invoke-virtual {v5, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1456
    .line 1457
    .line 1458
    move-result v5

    .line 1459
    if-eqz v5, :cond_3b

    .line 1460
    .line 1461
    if-eqz v4, :cond_3b

    .line 1462
    .line 1463
    :try_start_9
    const-string v9, "both"

    .line 1464
    .line 1465
    :cond_3b
    :goto_13
    invoke-virtual {v0, v3, v9}, Lcgm;->t(ILjava/lang/String;)V

    .line 1466
    .line 1467
    .line 1468
    goto/16 :goto_18

    .line 1469
    .line 1470
    :pswitch_4
    iget-object v0, v5, Lqey;->e:Ljava/lang/Object;

    .line 1471
    .line 1472
    instance-of v3, v0, Lqge;

    .line 1473
    .line 1474
    if-eqz v3, :cond_5d

    .line 1475
    .line 1476
    check-cast v0, Lqge;

    .line 1477
    .line 1478
    new-instance v3, Lqgf;

    .line 1479
    .line 1480
    invoke-direct {v3, v0}, Lqgf;-><init>(Lqge;)V

    .line 1481
    .line 1482
    .line 1483
    invoke-virtual {v2}, Lpea;->j()Lqge;

    .line 1484
    .line 1485
    .line 1486
    move-result-object v0

    .line 1487
    invoke-virtual {v2, v3, v0}, Lpea;->L(Lqgf;Lqge;)V

    .line 1488
    .line 1489
    .line 1490
    goto/16 :goto_18

    .line 1491
    .line 1492
    :pswitch_5
    iget-object v0, v5, Lqey;->e:Ljava/lang/Object;

    .line 1493
    .line 1494
    instance-of v3, v0, Lozm;

    .line 1495
    .line 1496
    if-eqz v3, :cond_3c

    .line 1497
    .line 1498
    check-cast v0, Lozm;

    .line 1499
    .line 1500
    invoke-virtual {v2}, Lpea;->c()Lozy;

    .line 1501
    .line 1502
    .line 1503
    move-result-object v3

    .line 1504
    invoke-interface {v3, v0, v9}, Lozy;->fU(Lozm;I)V

    .line 1505
    .line 1506
    .line 1507
    goto/16 :goto_16

    .line 1508
    .line 1509
    :cond_3c
    sget-object v0, Lpea;->b:Lxhg;

    .line 1510
    .line 1511
    sget-object v3, Lood;->a:Lood;

    .line 1512
    .line 1513
    invoke-virtual {v0, v3}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1514
    .line 1515
    .line 1516
    move-result-object v0

    .line 1517
    const/16 v3, 0x32d

    .line 1518
    .line 1519
    invoke-interface {v0, v8, v11, v3, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1520
    .line 1521
    .line 1522
    move-result-object v0

    .line 1523
    check-cast v0, Lxhd;

    .line 1524
    .line 1525
    const-string v3, "INLINE_SUGGESTION_SELECT: data not a candidate"

    .line 1526
    .line 1527
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 1528
    .line 1529
    .line 1530
    goto/16 :goto_18

    .line 1531
    .line 1532
    :cond_3d
    iget-object v3, v5, Lqey;->e:Ljava/lang/Object;

    .line 1533
    .line 1534
    check-cast v3, Ljava/lang/String;

    .line 1535
    .line 1536
    iget-object v4, v0, Lpep;->o:Lqzm;

    .line 1537
    .line 1538
    invoke-virtual {v0}, Lpep;->e()Ljava/lang/String;

    .line 1539
    .line 1540
    .line 1541
    move-result-object v5

    .line 1542
    invoke-virtual {v4, v5, v14}, Lcgm;->d(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 1543
    .line 1544
    .line 1545
    move-result-object v4

    .line 1546
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1547
    .line 1548
    .line 1549
    move-result v5

    .line 1550
    if-nez v5, :cond_3e

    .line 1551
    .line 1552
    sget-object v3, Lqge;->a:Lxhg;

    .line 1553
    .line 1554
    invoke-static {v4}, Lqev;->p(Ljava/lang/String;)Lqge;

    .line 1555
    .line 1556
    .line 1557
    move-result-object v3

    .line 1558
    goto :goto_14

    .line 1559
    :cond_3e
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1560
    .line 1561
    .line 1562
    move-result v4

    .line 1563
    if-nez v4, :cond_3f

    .line 1564
    .line 1565
    sget-object v4, Lqge;->a:Lxhg;

    .line 1566
    .line 1567
    invoke-static {v3}, Lqev;->p(Ljava/lang/String;)Lqge;

    .line 1568
    .line 1569
    .line 1570
    move-result-object v3

    .line 1571
    goto :goto_14

    .line 1572
    :cond_3f
    sget-object v3, Lqge;->d:Lqge;

    .line 1573
    .line 1574
    :goto_14
    new-instance v4, Lqgf;

    .line 1575
    .line 1576
    invoke-direct {v4, v3}, Lqgf;-><init>(Lqge;)V

    .line 1577
    .line 1578
    .line 1579
    invoke-virtual {v0, v4}, Lpep;->m(Lqgf;)V

    .line 1580
    .line 1581
    .line 1582
    goto/16 :goto_18

    .line 1583
    .line 1584
    :cond_40
    invoke-virtual {v2}, Lpea;->c()Lozy;

    .line 1585
    .line 1586
    .line 1587
    move-result-object v0

    .line 1588
    iget-object v3, v5, Lqey;->e:Ljava/lang/Object;

    .line 1589
    .line 1590
    check-cast v3, Lozm;

    .line 1591
    .line 1592
    invoke-interface {v0, v3}, Lozy;->fJ(Lozm;)V

    .line 1593
    .line 1594
    .line 1595
    goto/16 :goto_16

    .line 1596
    .line 1597
    :cond_41
    invoke-virtual {v2, v1}, Lpea;->y(Lojj;)V

    .line 1598
    .line 1599
    .line 1600
    goto/16 :goto_16

    .line 1601
    .line 1602
    :cond_42
    iget-object v0, v5, Lqey;->e:Ljava/lang/Object;

    .line 1603
    .line 1604
    instance-of v4, v0, Ljava/lang/Runnable;

    .line 1605
    .line 1606
    if-eqz v4, :cond_43

    .line 1607
    .line 1608
    check-cast v0, Ljava/lang/Runnable;

    .line 1609
    .line 1610
    iget-object v4, v2, Lpea;->s:Lpdy;

    .line 1611
    .line 1612
    if-ne v4, v3, :cond_4e

    .line 1613
    .line 1614
    invoke-virtual {v2}, Lpea;->c()Lozy;

    .line 1615
    .line 1616
    .line 1617
    move-result-object v3

    .line 1618
    invoke-interface {v3, v0}, Lozy;->fT(Ljava/lang/Runnable;)V

    .line 1619
    .line 1620
    .line 1621
    goto/16 :goto_16

    .line 1622
    .line 1623
    :cond_43
    sget-object v0, Lpea;->b:Lxhg;

    .line 1624
    .line 1625
    sget-object v3, Lood;->a:Lood;

    .line 1626
    .line 1627
    invoke-virtual {v0, v3}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1628
    .line 1629
    .line 1630
    move-result-object v0

    .line 1631
    const/16 v3, 0x3a6

    .line 1632
    .line 1633
    invoke-interface {v0, v8, v11, v3, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1634
    .line 1635
    .line 1636
    move-result-object v0

    .line 1637
    check-cast v0, Lxhd;

    .line 1638
    .line 1639
    const-string v3, "RUN_ON_IME_IDLE: expected a runnable"

    .line 1640
    .line 1641
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 1642
    .line 1643
    .line 1644
    goto/16 :goto_18

    .line 1645
    .line 1646
    :cond_44
    invoke-virtual {v2, v1}, Lpea;->y(Lojj;)V

    .line 1647
    .line 1648
    .line 1649
    iget-object v0, v2, Lpea;->g:Lpeb;

    .line 1650
    .line 1651
    iget-object v3, v5, Lqey;->e:Ljava/lang/Object;

    .line 1652
    .line 1653
    check-cast v3, Ljava/lang/String;

    .line 1654
    .line 1655
    invoke-interface {v0, v3}, Lpeb;->dX(Ljava/lang/String;)V

    .line 1656
    .line 1657
    .line 1658
    goto/16 :goto_16

    .line 1659
    .line 1660
    :cond_45
    iget v0, v2, Lpea;->y:I

    .line 1661
    .line 1662
    const/4 v15, 0x1

    .line 1663
    if-ne v0, v15, :cond_46

    .line 1664
    .line 1665
    invoke-virtual {v2}, Lpea;->f()Lpfg;

    .line 1666
    .line 1667
    .line 1668
    move-result-object v0

    .line 1669
    invoke-interface {v0}, Lpfg;->o()V

    .line 1670
    .line 1671
    .line 1672
    goto :goto_15

    .line 1673
    :cond_46
    const/4 v4, 0x2

    .line 1674
    const/4 v5, 0x0

    .line 1675
    if-ne v0, v4, :cond_47

    .line 1676
    .line 1677
    const/4 v15, 0x1

    .line 1678
    invoke-virtual {v2, v14, v15, v5}, Lpea;->E(Ljava/lang/CharSequence;ILjava/lang/Object;)V

    .line 1679
    .line 1680
    .line 1681
    :cond_47
    iget-object v0, v2, Lpea;->s:Lpdy;

    .line 1682
    .line 1683
    if-ne v0, v3, :cond_4a

    .line 1684
    .line 1685
    invoke-virtual {v2, v5}, Lpea;->F(Ljava/util/List;)V

    .line 1686
    .line 1687
    .line 1688
    const/4 v12, 0x0

    .line 1689
    invoke-virtual {v2, v12}, Lpea;->K(Z)V

    .line 1690
    .line 1691
    .line 1692
    iget v0, v2, Lpea;->y:I

    .line 1693
    .line 1694
    const/4 v3, 0x3

    .line 1695
    if-ne v0, v3, :cond_49

    .line 1696
    .line 1697
    iget-boolean v0, v2, Lpea;->p:Z

    .line 1698
    .line 1699
    if-eqz v0, :cond_48

    .line 1700
    .line 1701
    invoke-virtual {v2}, Lpea;->f()Lpfg;

    .line 1702
    .line 1703
    .line 1704
    move-result-object v0

    .line 1705
    invoke-interface {v0, v14}, Lpfg;->d(Ljava/lang/CharSequence;)V

    .line 1706
    .line 1707
    .line 1708
    :cond_48
    const/4 v15, 0x1

    .line 1709
    invoke-virtual {v2, v14, v15, v5}, Lpea;->E(Ljava/lang/CharSequence;ILjava/lang/Object;)V

    .line 1710
    .line 1711
    .line 1712
    :cond_49
    invoke-virtual {v2}, Lpea;->c()Lozy;

    .line 1713
    .line 1714
    .line 1715
    move-result-object v0

    .line 1716
    invoke-interface {v0}, Lozy;->a()V

    .line 1717
    .line 1718
    .line 1719
    invoke-virtual {v2}, Lpea;->n()Lqhw;

    .line 1720
    .line 1721
    .line 1722
    move-result-object v0

    .line 1723
    sget-object v3, Lpee;->c:Lpee;

    .line 1724
    .line 1725
    const/4 v5, 0x0

    .line 1726
    new-array v4, v5, [Ljava/lang/Object;

    .line 1727
    .line 1728
    invoke-interface {v0, v3, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1729
    .line 1730
    .line 1731
    :cond_4a
    :goto_15
    iget-object v0, v2, Lpea;->m:Lpdq;

    .line 1732
    .line 1733
    const/4 v5, 0x0

    .line 1734
    invoke-virtual {v0, v1, v5}, Lpdq;->c(Lojj;Z)V

    .line 1735
    .line 1736
    .line 1737
    goto/16 :goto_18

    .line 1738
    .line 1739
    :cond_4b
    iget-object v0, v2, Lpea;->g:Lpeb;

    .line 1740
    .line 1741
    invoke-interface {v0}, Lpeb;->dR()V

    .line 1742
    .line 1743
    .line 1744
    goto/16 :goto_18

    .line 1745
    .line 1746
    :cond_4c
    const-class v0, Lqee;

    .line 1747
    .line 1748
    invoke-virtual {v1, v0, v10}, Lojj;->h(Ljava/lang/Class;I)Ljava/lang/Object;

    .line 1749
    .line 1750
    .line 1751
    move-result-object v0

    .line 1752
    check-cast v0, Lqee;

    .line 1753
    .line 1754
    if-eqz v0, :cond_5d

    .line 1755
    .line 1756
    iget-object v3, v2, Lpea;->g:Lpeb;

    .line 1757
    .line 1758
    iget-object v4, v0, Lqee;->a:Lpgc;

    .line 1759
    .line 1760
    const/4 v15, 0x1

    .line 1761
    invoke-interface {v3, v4, v15}, Lpeb;->dF(Lpgc;Z)Lpfg;

    .line 1762
    .line 1763
    .line 1764
    move-result-object v3

    .line 1765
    iget-object v4, v2, Lpea;->f:Landroid/content/Context;

    .line 1766
    .line 1767
    iget-object v5, v0, Lqee;->c:Lcdy;

    .line 1768
    .line 1769
    invoke-interface {v3, v4, v5}, Lpfg;->j(Landroid/content/Context;Lcdy;)Z

    .line 1770
    .line 1771
    .line 1772
    move-result v3

    .line 1773
    iget-object v0, v0, Lqee;->b:Ljava/util/function/Consumer;

    .line 1774
    .line 1775
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 1776
    .line 1777
    .line 1778
    move-result-object v3

    .line 1779
    invoke-static {v0, v3}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 1780
    .line 1781
    .line 1782
    goto/16 :goto_18

    .line 1783
    .line 1784
    :cond_4d
    invoke-virtual {v2}, Lpea;->u()V

    .line 1785
    .line 1786
    .line 1787
    :cond_4e
    :goto_16
    iget-object v0, v2, Lpea;->m:Lpdq;

    .line 1788
    .line 1789
    const/4 v15, 0x1

    .line 1790
    invoke-virtual {v0, v1, v15}, Lpdq;->c(Lojj;Z)V

    .line 1791
    .line 1792
    .line 1793
    goto/16 :goto_18

    .line 1794
    .line 1795
    :cond_4f
    iget-object v4, v5, Lqey;->e:Ljava/lang/Object;

    .line 1796
    .line 1797
    check-cast v4, Ljava/lang/String;

    .line 1798
    .line 1799
    iget-object v5, v0, Lpep;->h:Lpdy;

    .line 1800
    .line 1801
    if-ne v5, v3, :cond_5d

    .line 1802
    .line 1803
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1804
    .line 1805
    .line 1806
    move-result v3

    .line 1807
    if-eqz v3, :cond_50

    .line 1808
    .line 1809
    sget-object v0, Lpep;->a:Lxhg;

    .line 1810
    .line 1811
    sget-object v3, Lood;->a:Lood;

    .line 1812
    .line 1813
    invoke-virtual {v0, v3}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1814
    .line 1815
    .line 1816
    move-result-object v0

    .line 1817
    const-string v3, "switchToKeyboardInPref"

    .line 1818
    .line 1819
    const/16 v4, 0x2d1

    .line 1820
    .line 1821
    invoke-interface {v0, v13, v3, v4, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1822
    .line 1823
    .line 1824
    move-result-object v0

    .line 1825
    check-cast v0, Lxhd;

    .line 1826
    .line 1827
    const-string v3, "SWITCH_TO_KEYBOARD_IN_PREF: prefKey should not be empty"

    .line 1828
    .line 1829
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 1830
    .line 1831
    .line 1832
    goto/16 :goto_18

    .line 1833
    .line 1834
    :cond_50
    iget-object v3, v0, Lpep;->o:Lqzm;

    .line 1835
    .line 1836
    invoke-virtual {v3, v4, v14}, Lcgm;->d(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 1837
    .line 1838
    .line 1839
    move-result-object v3

    .line 1840
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1841
    .line 1842
    .line 1843
    move-result v4

    .line 1844
    if-nez v4, :cond_51

    .line 1845
    .line 1846
    sget-object v4, Lqge;->a:Lxhg;

    .line 1847
    .line 1848
    invoke-static {v3}, Lqev;->p(Ljava/lang/String;)Lqge;

    .line 1849
    .line 1850
    .line 1851
    move-result-object v3

    .line 1852
    goto :goto_17

    .line 1853
    :cond_51
    sget-object v3, Lqge;->b:Lqge;

    .line 1854
    .line 1855
    :goto_17
    iget-object v4, v0, Lpep;->c:Lpeo;

    .line 1856
    .line 1857
    iget-object v5, v4, Lpeo;->f:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 1858
    .line 1859
    iget-object v5, v5, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 1860
    .line 1861
    invoke-virtual {v5, v3}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->c(Lqge;)Z

    .line 1862
    .line 1863
    .line 1864
    move-result v5

    .line 1865
    if-nez v5, :cond_52

    .line 1866
    .line 1867
    iget-object v4, v4, Lpeo;->g:Lpeb;

    .line 1868
    .line 1869
    invoke-interface {v4, v3}, Lpeb;->dH(Lqge;)Lpns;

    .line 1870
    .line 1871
    .line 1872
    move-result-object v4

    .line 1873
    if-nez v4, :cond_52

    .line 1874
    .line 1875
    sget-object v4, Lpep;->a:Lxhg;

    .line 1876
    .line 1877
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 1878
    .line 1879
    .line 1880
    move-result-object v4

    .line 1881
    check-cast v4, Lxhd;

    .line 1882
    .line 1883
    const-string v5, "switchToKeyboardInPref"

    .line 1884
    .line 1885
    const/16 v7, 0x2dc

    .line 1886
    .line 1887
    invoke-interface {v4, v13, v5, v7, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1888
    .line 1889
    .line 1890
    move-result-object v4

    .line 1891
    check-cast v4, Lxhd;

    .line 1892
    .line 1893
    const-string v5, "SWITCH_TO_KEYBOARD_IN_PREF: no such keyboard type: %s"

    .line 1894
    .line 1895
    invoke-interface {v4, v5, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1896
    .line 1897
    .line 1898
    sget-object v3, Lqge;->b:Lqge;

    .line 1899
    .line 1900
    :cond_52
    new-instance v4, Lqgf;

    .line 1901
    .line 1902
    invoke-direct {v4, v3}, Lqgf;-><init>(Lqge;)V

    .line 1903
    .line 1904
    .line 1905
    invoke-virtual {v0, v4}, Lpep;->m(Lqgf;)V

    .line 1906
    .line 1907
    .line 1908
    goto/16 :goto_18

    .line 1909
    .line 1910
    :cond_53
    iget-object v0, v5, Lqey;->e:Ljava/lang/Object;

    .line 1911
    .line 1912
    instance-of v3, v0, Lqgf;

    .line 1913
    .line 1914
    if-eqz v3, :cond_55

    .line 1915
    .line 1916
    check-cast v0, Lqgf;

    .line 1917
    .line 1918
    iget-object v3, v0, Lqgf;->a:Lqge;

    .line 1919
    .line 1920
    if-nez v3, :cond_54

    .line 1921
    .line 1922
    sget-object v0, Lpea;->b:Lxhg;

    .line 1923
    .line 1924
    sget-object v3, Lood;->a:Lood;

    .line 1925
    .line 1926
    invoke-virtual {v0, v3}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1927
    .line 1928
    .line 1929
    move-result-object v0

    .line 1930
    const/16 v3, 0x354

    .line 1931
    .line 1932
    invoke-interface {v0, v8, v11, v3, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1933
    .line 1934
    .line 1935
    move-result-object v0

    .line 1936
    check-cast v0, Lxhd;

    .line 1937
    .line 1938
    const-string v3, "SWITCH_KEYBOARD_WITH_PAYLOAD: keyboard type is empty"

    .line 1939
    .line 1940
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 1941
    .line 1942
    .line 1943
    goto/16 :goto_18

    .line 1944
    .line 1945
    :cond_54
    invoke-virtual {v2, v0}, Lpea;->k(Lqgf;)Lqgf;

    .line 1946
    .line 1947
    .line 1948
    move-result-object v0

    .line 1949
    invoke-virtual {v2, v0}, Lpea;->I(Lqgf;)V

    .line 1950
    .line 1951
    .line 1952
    goto/16 :goto_18

    .line 1953
    .line 1954
    :cond_55
    sget-object v0, Lpea;->b:Lxhg;

    .line 1955
    .line 1956
    sget-object v3, Lood;->a:Lood;

    .line 1957
    .line 1958
    invoke-virtual {v0, v3}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1959
    .line 1960
    .line 1961
    move-result-object v0

    .line 1962
    const/16 v3, 0x350

    .line 1963
    .line 1964
    invoke-interface {v0, v8, v11, v3, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1965
    .line 1966
    .line 1967
    move-result-object v0

    .line 1968
    check-cast v0, Lxhd;

    .line 1969
    .line 1970
    const-string v3, "SWITCH_KEYBOARD: data is empty"

    .line 1971
    .line 1972
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 1973
    .line 1974
    .line 1975
    goto/16 :goto_18

    .line 1976
    .line 1977
    :cond_56
    iget-object v0, v5, Lqey;->e:Ljava/lang/Object;

    .line 1978
    .line 1979
    instance-of v3, v0, Lqgf;

    .line 1980
    .line 1981
    if-eqz v3, :cond_58

    .line 1982
    .line 1983
    check-cast v0, Lqgf;

    .line 1984
    .line 1985
    iget-object v3, v0, Lqgf;->a:Lqge;

    .line 1986
    .line 1987
    if-nez v3, :cond_57

    .line 1988
    .line 1989
    sget-object v0, Lpea;->b:Lxhg;

    .line 1990
    .line 1991
    sget-object v3, Lood;->a:Lood;

    .line 1992
    .line 1993
    invoke-virtual {v0, v3}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1994
    .line 1995
    .line 1996
    move-result-object v0

    .line 1997
    const/16 v3, 0x396

    .line 1998
    .line 1999
    invoke-interface {v0, v8, v11, v3, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 2000
    .line 2001
    .line 2002
    move-result-object v0

    .line 2003
    check-cast v0, Lxhd;

    .line 2004
    .line 2005
    const-string v3, "TOGGLE_SECONDARY_KEYBOARD_WITH_PAYLOAD: keyboard type is empty"

    .line 2006
    .line 2007
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 2008
    .line 2009
    .line 2010
    goto/16 :goto_18

    .line 2011
    .line 2012
    :cond_57
    invoke-virtual {v2}, Lpea;->j()Lqge;

    .line 2013
    .line 2014
    .line 2015
    move-result-object v3

    .line 2016
    invoke-virtual {v2, v0, v3}, Lpea;->L(Lqgf;Lqge;)V

    .line 2017
    .line 2018
    .line 2019
    goto :goto_18

    .line 2020
    :cond_58
    sget-object v0, Lpea;->b:Lxhg;

    .line 2021
    .line 2022
    sget-object v3, Lood;->a:Lood;

    .line 2023
    .line 2024
    invoke-virtual {v0, v3}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 2025
    .line 2026
    .line 2027
    move-result-object v0

    .line 2028
    const/16 v3, 0x391

    .line 2029
    .line 2030
    invoke-interface {v0, v8, v11, v3, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 2031
    .line 2032
    .line 2033
    move-result-object v0

    .line 2034
    check-cast v0, Lxhd;

    .line 2035
    .line 2036
    const-string v3, "TOGGLE_SECONDARY_KEYBOARD_WITH_PAYLOAD: data not KeyboardTypeAndPayload"

    .line 2037
    .line 2038
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 2039
    .line 2040
    .line 2041
    goto :goto_18

    .line 2042
    :cond_59
    iget-object v0, v5, Lqey;->e:Ljava/lang/Object;

    .line 2043
    .line 2044
    instance-of v3, v0, Lqgf;

    .line 2045
    .line 2046
    if-eqz v3, :cond_5b

    .line 2047
    .line 2048
    check-cast v0, Lqgf;

    .line 2049
    .line 2050
    iget-object v3, v0, Lqgf;->b:Ljava/lang/Object;

    .line 2051
    .line 2052
    instance-of v4, v3, Lpnm;

    .line 2053
    .line 2054
    if-eqz v4, :cond_5a

    .line 2055
    .line 2056
    check-cast v3, Lpnm;

    .line 2057
    .line 2058
    iget-object v4, v2, Lpea;->g:Lpeb;

    .line 2059
    .line 2060
    iget-object v3, v3, Lpnm;->a:Landroid/view/inputmethod/EditorInfo;

    .line 2061
    .line 2062
    invoke-interface {v4, v0, v3}, Lpeb;->dP(Lqgf;Landroid/view/inputmethod/EditorInfo;)V

    .line 2063
    .line 2064
    .line 2065
    goto :goto_18

    .line 2066
    :cond_5a
    sget-object v0, Lpea;->b:Lxhg;

    .line 2067
    .line 2068
    sget-object v3, Lood;->a:Lood;

    .line 2069
    .line 2070
    invoke-virtual {v0, v3}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 2071
    .line 2072
    .line 2073
    move-result-object v0

    .line 2074
    const/16 v3, 0x365

    .line 2075
    .line 2076
    invoke-interface {v0, v8, v11, v3, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 2077
    .line 2078
    .line 2079
    move-result-object v0

    .line 2080
    check-cast v0, Lxhd;

    .line 2081
    .line 2082
    const-string v3, "SWITCH_KEYBOARD_WITH_INPUT: invalid payload"

    .line 2083
    .line 2084
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 2085
    .line 2086
    .line 2087
    goto :goto_18

    .line 2088
    :cond_5b
    sget-object v0, Lpea;->b:Lxhg;

    .line 2089
    .line 2090
    sget-object v3, Lood;->a:Lood;

    .line 2091
    .line 2092
    invoke-virtual {v0, v3}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 2093
    .line 2094
    .line 2095
    move-result-object v0

    .line 2096
    const/16 v3, 0x35c

    .line 2097
    .line 2098
    invoke-interface {v0, v8, v11, v3, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 2099
    .line 2100
    .line 2101
    move-result-object v0

    .line 2102
    check-cast v0, Lxhd;

    .line 2103
    .line 2104
    const-string v3, "SWITCH_KEYBOARD_WITH_INPUT: invalid data"

    .line 2105
    .line 2106
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 2107
    .line 2108
    .line 2109
    goto :goto_18

    .line 2110
    :cond_5c
    iget-object v0, v2, Lpea;->g:Lpeb;

    .line 2111
    .line 2112
    invoke-interface {v0, v1}, Lpeb;->ec(Lojj;)Z

    .line 2113
    .line 2114
    .line 2115
    move-result v0
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_0

    .line 2116
    if-nez v0, :cond_5d

    .line 2117
    .line 2118
    const/4 v0, 0x0

    .line 2119
    goto :goto_19

    .line 2120
    :catchall_0
    move-exception v0

    .line 2121
    goto :goto_1b

    .line 2122
    :cond_5d
    :goto_18
    const/4 v0, 0x1

    .line 2123
    :goto_19
    :try_start_a
    iget-boolean v3, v2, Lpea;->o:Z

    .line 2124
    .line 2125
    if-eqz v3, :cond_5f

    .line 2126
    .line 2127
    if-nez v6, :cond_5e

    .line 2128
    .line 2129
    iget-object v3, v2, Lpea;->n:Lpes;

    .line 2130
    .line 2131
    invoke-virtual {v3, v1}, Lpes;->i(Lojj;)V

    .line 2132
    .line 2133
    .line 2134
    :cond_5e
    iget-object v3, v2, Lpea;->n:Lpes;

    .line 2135
    .line 2136
    invoke-virtual {v3, v1}, Lpes;->h(Lojj;)V

    .line 2137
    .line 2138
    .line 2139
    goto :goto_1a

    .line 2140
    :cond_5f
    iget-object v3, v2, Lpea;->l:Lpeu;

    .line 2141
    .line 2142
    invoke-virtual {v3, v1}, Lpeu;->h(Lojj;)V

    .line 2143
    .line 2144
    .line 2145
    :goto_1a
    iget-object v2, v2, Lpea;->k:Lpep;

    .line 2146
    .line 2147
    invoke-virtual {v2, v1}, Lpep;->f(Lojj;)V

    .line 2148
    .line 2149
    .line 2150
    goto :goto_1e

    .line 2151
    :catchall_1
    move-exception v0

    .line 2152
    const/4 v6, 0x0

    .line 2153
    :goto_1b
    iget-boolean v3, v2, Lpea;->o:Z

    .line 2154
    .line 2155
    if-eqz v3, :cond_61

    .line 2156
    .line 2157
    if-nez v6, :cond_60

    .line 2158
    .line 2159
    iget-object v3, v2, Lpea;->n:Lpes;

    .line 2160
    .line 2161
    invoke-virtual {v3, v1}, Lpes;->i(Lojj;)V

    .line 2162
    .line 2163
    .line 2164
    :cond_60
    iget-object v3, v2, Lpea;->n:Lpes;

    .line 2165
    .line 2166
    invoke-virtual {v3, v1}, Lpes;->h(Lojj;)V

    .line 2167
    .line 2168
    .line 2169
    goto :goto_1c

    .line 2170
    :cond_61
    iget-object v3, v2, Lpea;->l:Lpeu;

    .line 2171
    .line 2172
    invoke-virtual {v3, v1}, Lpeu;->h(Lojj;)V

    .line 2173
    .line 2174
    .line 2175
    :goto_1c
    iget-object v2, v2, Lpea;->k:Lpep;

    .line 2176
    .line 2177
    invoke-virtual {v2, v1}, Lpep;->f(Lojj;)V

    .line 2178
    .line 2179
    .line 2180
    throw v0

    .line 2181
    :cond_62
    :goto_1d
    iget-object v0, v2, Lpea;->g:Lpeb;

    .line 2182
    .line 2183
    invoke-interface {v0, v1}, Lpeb;->ec(Lojj;)Z

    .line 2184
    .line 2185
    .line 2186
    move-result v0
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_2

    .line 2187
    :goto_1e
    :try_start_b
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_3

    .line 2188
    .line 2189
    .line 2190
    if-eqz v0, :cond_64

    .line 2191
    .line 2192
    const/4 v0, 0x1

    .line 2193
    goto :goto_1f

    .line 2194
    :cond_63
    :try_start_c
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 2195
    .line 2196
    const-string v2, "The code should only be called from UI thread."

    .line 2197
    .line 2198
    invoke-direct {v0, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 2199
    .line 2200
    .line 2201
    throw v0
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_2

    .line 2202
    :catchall_2
    move-exception v0

    .line 2203
    :try_start_d
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 2204
    .line 2205
    .line 2206
    throw v0
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_3

    .line 2207
    :cond_64
    const/4 v0, 0x0

    .line 2208
    :goto_1f
    sget v2, Lqht;->a:I

    .line 2209
    .line 2210
    sget-object v2, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2211
    .line 2212
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 2213
    .line 2214
    .line 2215
    move-result-object v2

    .line 2216
    check-cast v2, Lqhw;

    .line 2217
    .line 2218
    sget-object v3, Lojk;->b:Lojk;

    .line 2219
    .line 2220
    const/4 v15, 0x1

    .line 2221
    new-array v4, v15, [Ljava/lang/Object;

    .line 2222
    .line 2223
    const/16 v16, 0x0

    .line 2224
    .line 2225
    aput-object v1, v4, v16

    .line 2226
    .line 2227
    invoke-interface {v2, v3, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 2228
    .line 2229
    .line 2230
    move v2, v0

    .line 2231
    return v2

    .line 2232
    :catchall_3
    move-exception v0

    .line 2233
    sget v2, Lqht;->a:I

    .line 2234
    .line 2235
    sget-object v2, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2236
    .line 2237
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 2238
    .line 2239
    .line 2240
    move-result-object v2

    .line 2241
    check-cast v2, Lqhw;

    .line 2242
    .line 2243
    sget-object v3, Lojk;->b:Lojk;

    .line 2244
    .line 2245
    const/4 v15, 0x1

    .line 2246
    new-array v4, v15, [Ljava/lang/Object;

    .line 2247
    .line 2248
    const/16 v16, 0x0

    .line 2249
    .line 2250
    aput-object v1, v4, v16

    .line 2251
    .line 2252
    invoke-interface {v2, v3, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 2253
    .line 2254
    .line 2255
    throw v0

    .line 2256
    nop

    :pswitch_data_0
    .packed-switch -0x27a9
        :pswitch_5
        :pswitch_5
        :pswitch_4
        :pswitch_3
    .end packed-switch

    :pswitch_data_1
    .packed-switch -0x2794
        :pswitch_5
        :pswitch_5
        :pswitch_5
    .end packed-switch

    :pswitch_data_2
    .packed-switch -0x2714
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final az(Landroid/view/KeyEvent;)Z
    .locals 1

    .line 1
    invoke-virtual {p1}, Landroid/view/KeyEvent;->getKeyCode()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-super {p0, v0, p1}, Landroid/inputmethodservice/InputMethodService;->onKeyDown(ILandroid/view/KeyEvent;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public b()I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public c()J
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method protected d(Landroid/content/res/Configuration;)Landroid/content/Context;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final dA()Landroid/view/inputmethod/EditorInfo;
    .locals 4

    .line 1
    iget-object p0, p0, Lpki;->x:Lpfw;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpfw;->c()Landroid/view/inputmethod/EditorInfo;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    sget-object p0, Lpki;->d:Lxhg;

    .line 10
    .line 11
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Lxhd;

    .line 16
    .line 17
    const/16 v0, 0x8d2

    .line 18
    .line 19
    const-string v1, "GoogleInputMethodService.java"

    .line 20
    .line 21
    const-string v2, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 22
    .line 23
    const-string v3, "getEditorInfo"

    .line 24
    .line 25
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lxhd;

    .line 30
    .line 31
    const-string v0, "EditorInfo should never be null."

    .line 32
    .line 33
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    sget-object p0, Lodi;->a:Landroid/view/inputmethod/EditorInfo;

    .line 37
    .line 38
    :cond_0
    return-object p0
.end method

.method public final dB()Lmrd;
    .locals 0

    .line 1
    iget-object p0, p0, Lpki;->p:Lmqv;

    .line 2
    .line 3
    return-object p0
.end method

.method public final dC()Lnzh;
    .locals 0

    .line 1
    iget-object p0, p0, Lpki;->U:Lpjf;

    .line 2
    .line 3
    return-object p0
.end method

.method public final dD()Lokq;
    .locals 0

    .line 1
    iget-object p0, p0, Lpki;->X:Lpks;

    .line 2
    .line 3
    return-object p0
.end method

.method public final dE()Lpdr;
    .locals 0

    .line 1
    iget-object p0, p0, Lpki;->X:Lpks;

    .line 2
    .line 3
    return-object p0
.end method

.method public final dF(Lpgc;Z)Lpfg;
    .locals 2

    .line 1
    iget-object v0, p1, Lpgc;->i:Lpgb;

    .line 2
    .line 3
    sget-object v1, Lpgb;->b:Lpgb;

    .line 4
    .line 5
    if-ne v0, v1, :cond_1

    .line 6
    .line 7
    iget-object p1, p0, Lpki;->x:Lpfw;

    .line 8
    .line 9
    iget-object p2, p0, Lpki;->t:Lpfw;

    .line 10
    .line 11
    invoke-static {p1, p2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    if-eqz p1, :cond_0

    .line 16
    .line 17
    iget-object p0, p0, Lpki;->u:Lpfg;

    .line 18
    .line 19
    goto :goto_1

    .line 20
    :cond_0
    iget-object p0, p0, Lpki;->w:Lpfg;

    .line 21
    .line 22
    goto :goto_1

    .line 23
    :cond_1
    if-eqz p2, :cond_3

    .line 24
    .line 25
    invoke-virtual {p0}, Lpki;->ah()Lpea;

    .line 26
    .line 27
    .line 28
    move-result-object p2

    .line 29
    if-eqz p2, :cond_3

    .line 30
    .line 31
    iget-object p2, p2, Lpea;->r:Lozy;

    .line 32
    .line 33
    if-eqz p2, :cond_2

    .line 34
    .line 35
    invoke-interface {p2, p1}, Lozy;->fI(Lpgc;)Lpfg;

    .line 36
    .line 37
    .line 38
    move-result-object p2

    .line 39
    goto :goto_0

    .line 40
    :cond_2
    const/4 p2, 0x0

    .line 41
    :goto_0
    if-nez p2, :cond_4

    .line 42
    .line 43
    :cond_3
    new-instance p2, Lpez;

    .line 44
    .line 45
    iget-object p0, p0, Lpki;->x:Lpfw;

    .line 46
    .line 47
    invoke-direct {p2, p1, p0}, Lpez;-><init>(Lpgc;Lpfw;)V

    .line 48
    .line 49
    .line 50
    :cond_4
    move-object p0, p2

    .line 51
    :goto_1
    return-object p0
.end method

.method public final dG()Lpho;
    .locals 0

    .line 1
    invoke-static {}, Laakf;->l()Lpho;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final dH(Lqge;)Lpns;
    .locals 0

    .line 1
    iget-object p0, p0, Lpki;->I:Lokm;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lokm;->c(Lqge;)Lpns;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final dI()Lpnt;
    .locals 1

    .line 1
    iget-object v0, p0, Lpki;->ai:Lpnt;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lpki;->g()Lpnt;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iput-object v0, p0, Lpki;->ai:Lpnt;

    .line 10
    .line 11
    :cond_0
    return-object v0
.end method

.method public final dJ()Lpvz;
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lpki;->J:Lpwo;

    .line 7
    .line 8
    return-object p0
.end method

.method public final dK()Lqhw;
    .locals 0

    .line 1
    sget p0, Lqht;->a:I

    .line 2
    .line 3
    sget-object p0, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 4
    .line 5
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Lqhw;

    .line 10
    .line 11
    return-object p0
.end method

.method public final dL()Lqxf;
    .locals 1

    .line 1
    iget-object p0, p0, Lpki;->B:Lqyc;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    return-object p0

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 7
    .line 8
    const-string v0, "GIMS is not properly created!"

    .line 9
    .line 10
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final dM()Lrrc;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lpki;->ak()Lrrd;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    iget-object p0, p0, Lrrd;->b:Lrrc;

    .line 6
    .line 7
    return-object p0
.end method

.method public final dN(Landroid/view/inputmethod/EditorInfo;)Lskw;
    .locals 0

    .line 1
    invoke-static {p1}, Lodi;->F(Landroid/view/inputmethod/EditorInfo;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    invoke-static {}, Laakf;->l()Lpho;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    invoke-interface {p0}, Lpho;->h()Lskw;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    sget-object p0, Lskw;->e:Lskw;

    .line 19
    .line 20
    :goto_0
    return-object p0
.end method

.method public final dO()Ljava/util/List;
    .locals 0

    .line 1
    invoke-static {}, Lphn;->a()Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final dP(Lqgf;Landroid/view/inputmethod/EditorInfo;)V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lpki;->E:Z

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lpki;->u:Lpfg;

    .line 6
    .line 7
    invoke-interface {v0}, Lpfg;->l()Landroid/view/inputmethod/EditorInfo;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    iget-object v1, p0, Lpki;->x:Lpfw;

    .line 12
    .line 13
    invoke-virtual {v1}, Lpfw;->d()Landroid/view/inputmethod/InputConnection;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    invoke-interface {v1}, Landroid/view/inputmethod/InputConnection;->finishComposingText()Z

    .line 20
    .line 21
    .line 22
    :cond_0
    if-eqz v0, :cond_1

    .line 23
    .line 24
    iget-object p0, p0, Lpki;->i:Lpdu;

    .line 25
    .line 26
    invoke-interface {p0, v0, p2, p1}, Lpdu;->n(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;Lqgf;)V

    .line 27
    .line 28
    .line 29
    :cond_1
    return-void
.end method

.method public final dQ(Lojj;)V
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, p1}, Lpki;->ay(Lojj;)Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    invoke-virtual {p0}, Lpki;->ai()Lpfg;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    invoke-interface {p0, p1}, Lpfg;->C(Lojj;)V

    .line 23
    .line 24
    .line 25
    :cond_0
    return-void
.end method

.method public final dR()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Lpki;->requestHideSelf(I)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final synthetic dS(Lpfr;Ljava/util/function/Consumer;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final dT(Lqge;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpki;->I:Lokm;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lokm;->r(Lqge;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic dU()V
    .locals 0

    .line 1
    return-void
.end method

.method public final dV(JJ)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpki;->I:Lokm;

    .line 2
    .line 3
    invoke-interface {p0, p1, p2, p3, p4}, Lokm;->k(JJ)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final dW(Lqxg;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpki;->X:Lpks;

    .line 2
    .line 3
    iget-object p0, p0, Lpks;->n:Ljava/util/ArrayList;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final dX(Ljava/lang/String;)V
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    :goto_0
    sget-object v2, Lodi;->q:[Ljava/lang/String;

    .line 4
    .line 5
    array-length v3, v2

    .line 6
    const/16 v3, 0x8

    .line 7
    .line 8
    if-ge v1, v3, :cond_0

    .line 9
    .line 10
    aget-object v2, v2, v1

    .line 11
    .line 12
    invoke-virtual {v2, p1}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    if-nez v2, :cond_1

    .line 17
    .line 18
    add-int/lit8 v1, v1, 0x1

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    move v1, v0

    .line 22
    :cond_1
    invoke-virtual {p0}, Lpki;->ai()Lpfg;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    if-eqz v1, :cond_2

    .line 27
    .line 28
    invoke-interface {p0, v1}, Lpfg;->y(I)V

    .line 29
    .line 30
    .line 31
    goto :goto_1

    .line 32
    :cond_2
    sget-object p1, Lpki;->d:Lxhg;

    .line 33
    .line 34
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    check-cast p1, Lxhd;

    .line 39
    .line 40
    const/16 v1, 0x903

    .line 41
    .line 42
    const-string v2, "GoogleInputMethodService.java"

    .line 43
    .line 44
    const-string v3, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 45
    .line 46
    const-string v4, "sendImeAction"

    .line 47
    .line 48
    invoke-interface {p1, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    check-cast p1, Lxhd;

    .line 53
    .line 54
    invoke-static {v0}, Lodi;->j(I)Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    const-string v1, "Unknown ime action: %s"

    .line 59
    .line 60
    invoke-interface {p1, v1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    new-instance p1, Lqey;

    .line 64
    .line 65
    const/4 v0, 0x0

    .line 66
    const v1, 0x7fffffff

    .line 67
    .line 68
    .line 69
    const/16 v2, 0x42

    .line 70
    .line 71
    const-string v3, "\n"

    .line 72
    .line 73
    invoke-direct {p1, v2, v0, v3, v1}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 74
    .line 75
    .line 76
    invoke-interface {p0, p1}, Lpfg;->M(Lqey;)I

    .line 77
    .line 78
    .line 79
    :goto_1
    return-void
.end method

.method public final dY(Lpfs;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, p1, v0, v0}, Lpki;->aJ(Lpfs;ZZ)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final dZ(Ljava/lang/CharSequence;)V
    .locals 6

    .line 1
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-static {p0}, Lpjh;->aN(Landroid/content/Context;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iget-object v0, p0, Lpki;->p:Lmqv;

    .line 13
    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    invoke-virtual {v0, p1}, Lmqv;->b(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    :cond_1
    :goto_0
    iput-object p1, p0, Lpki;->q:Ljava/lang/CharSequence;

    .line 21
    .line 22
    invoke-virtual {p0}, Lpki;->getWindow()Landroid/app/Dialog;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    if-eqz p0, :cond_2

    .line 27
    .line 28
    invoke-virtual {p0}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    if-eqz p0, :cond_2

    .line 33
    .line 34
    :try_start_0
    invoke-virtual {p0, p1}, Landroid/view/Window;->setTitle(Ljava/lang/CharSequence;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 35
    .line 36
    .line 37
    goto :goto_1

    .line 38
    :catch_0
    move-exception v0

    .line 39
    move-object v5, v0

    .line 40
    sget-object p0, Lpki;->d:Lxhg;

    .line 41
    .line 42
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    const/16 v3, 0xd2a

    .line 47
    .line 48
    const-string v4, "GoogleInputMethodService.java"

    .line 49
    .line 50
    const-string v1, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 51
    .line 52
    const-string v2, "setWindowTitle"

    .line 53
    .line 54
    invoke-static/range {v0 .. v5}, Ldkc;->g(Lxhu;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 55
    .line 56
    .line 57
    :cond_2
    :goto_1
    return-void
.end method

.method protected final dump(Ljava/io/FileDescriptor;Ljava/io/PrintWriter;[Ljava/lang/String;)V
    .locals 1

    .line 1
    invoke-super {p0, p1, p2, p3}, Landroid/inputmethodservice/InputMethodService;->dump(Ljava/io/FileDescriptor;Ljava/io/PrintWriter;[Ljava/lang/String;)V

    .line 2
    .line 3
    .line 4
    new-instance p1, Landroid/util/PrintWriterPrinter;

    .line 5
    .line 6
    invoke-direct {p1, p2}, Landroid/util/PrintWriterPrinter;-><init>(Ljava/io/PrintWriter;)V

    .line 7
    .line 8
    .line 9
    invoke-virtual {p0, p1}, Lpki;->af(Landroid/util/Printer;)V

    .line 10
    .line 11
    .line 12
    sget-object p0, Lobw;->b:Lobw;

    .line 13
    .line 14
    sget-object p2, Loby;->a:Loby;

    .line 15
    .line 16
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 17
    .line 18
    .line 19
    move-result-object p3

    .line 20
    iget-object p3, p3, Lnqa;->b:Lycf;

    .line 21
    .line 22
    sget-object v0, Lobw;->a:Lj$/time/Duration;

    .line 23
    .line 24
    invoke-virtual {p0, p2, p1, p3, v0}, Lobw;->d(Loby;Landroid/util/Printer;Lyce;Lj$/time/Duration;)V

    .line 25
    .line 26
    .line 27
    return-void
.end method

.method protected e()Landroid/view/LayoutInflater;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final ea(Lngt;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpki;->Q:Lpku;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lpku;->ea(Lngt;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final eb(Lqxg;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpki;->X:Lpks;

    .line 2
    .line 3
    iget-object p0, p0, Lpks;->n:Ljava/util/ArrayList;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final ec(Lojj;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lpki;->I:Lokm;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lokm;->y(Lojj;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final synthetic ed()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic ee()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final ef(Lpou;Landroid/view/ViewGroup;II)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;
    .locals 3

    .line 1
    sget-object v0, Lrrh;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpki;->ak()Lrrd;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-nez p4, :cond_0

    .line 8
    .line 9
    const p4, 0x7f1503ad

    .line 10
    .line 11
    .line 12
    :cond_0
    iput p4, v0, Lrrd;->c:I

    .line 13
    .line 14
    invoke-virtual {p0}, Lpki;->T()Landroid/content/Context;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    const-string v1, "SoftKeyboardViewManager.requestSoftKeyboardView"

    .line 19
    .line 20
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    iget-object p0, p0, Lpki;->j:Lppu;

    .line 24
    .line 25
    :try_start_0
    new-instance v1, Lppt;

    .line 26
    .line 27
    invoke-direct {v1, p3, p4}, Lppt;-><init>(II)V

    .line 28
    .line 29
    .line 30
    iget-object p4, p0, Lppu;->a:Ljava/util/Map;

    .line 31
    .line 32
    invoke-interface {p4, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    check-cast v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 37
    .line 38
    if-nez v2, :cond_2

    .line 39
    .line 40
    if-nez p2, :cond_1

    .line 41
    .line 42
    new-instance p2, Landroid/widget/FrameLayout;

    .line 43
    .line 44
    invoke-direct {p2, v0}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 45
    .line 46
    .line 47
    :cond_1
    invoke-static {v0}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    const/4 v2, 0x0

    .line 52
    invoke-virtual {v0, p3, p2, v2}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 53
    .line 54
    .line 55
    move-result-object p2

    .line 56
    move-object v2, p2

    .line 57
    check-cast v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 58
    .line 59
    invoke-interface {p4, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_2
    iget-object p2, p0, Lppu;->b:Ljava/util/Map;

    .line 64
    .line 65
    invoke-interface {p2, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object p2

    .line 69
    check-cast p2, Lpou;

    .line 70
    .line 71
    if-eq p2, p1, :cond_3

    .line 72
    .line 73
    invoke-static {p2, v2}, Lppu;->b(Lpou;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V

    .line 74
    .line 75
    .line 76
    :cond_3
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->J()V

    .line 77
    .line 78
    .line 79
    :goto_0
    iget-object p2, p0, Lppu;->b:Ljava/util/Map;

    .line 80
    .line 81
    invoke-interface {p2, v2, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    new-instance p2, Lsqe;

    .line 85
    .line 86
    invoke-direct {p2, p0}, Lsqe;-><init>(Ljava/lang/Object;)V

    .line 87
    .line 88
    .line 89
    iput-object p2, p1, Lpou;->h:Lsqe;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 90
    .line 91
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 92
    .line 93
    .line 94
    return-object v2

    .line 95
    :catchall_0
    move-exception p0

    .line 96
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 97
    .line 98
    .line 99
    throw p0
.end method

.method public final eg()V
    .locals 0

    .line 1
    sget-object p0, Lrrh;->a:Lxhg;

    .line 2
    .line 3
    return-void
.end method

.method public final eh(Lngt;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpki;->Q:Lpku;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lpku;->eh(Lngt;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method protected f()Landroid/view/View;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method protected g()Lpnt;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final getResources()Landroid/content/res/Resources;
    .locals 1

    .line 1
    iget-object v0, p0, Lpki;->ag:Landroid/content/Context;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0, p0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lpki;->ag:Landroid/content/Context;

    .line 12
    .line 13
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    invoke-super {p0}, Landroid/inputmethodservice/InputMethodService;->getResources()Landroid/content/res/Resources;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    :goto_0
    return-object p0
.end method

.method public final getSystemService(Ljava/lang/String;)Ljava/lang/Object;
    .locals 1

    .line 1
    const-string v0, "layout_inflater"

    .line 2
    .line 3
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-boolean v0, p0, Lpki;->E:Z

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    iget-object p1, p0, Lpki;->ac:Landroid/view/LayoutInflater;

    .line 14
    .line 15
    if-nez p1, :cond_1

    .line 16
    .line 17
    invoke-virtual {p0}, Lpki;->e()Landroid/view/LayoutInflater;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    iput-object p1, p0, Lpki;->ac:Landroid/view/LayoutInflater;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    invoke-super {p0, p1}, Landroid/inputmethodservice/InputMethodService;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    :cond_1
    :goto_0
    return-object p1
.end method

.method public final getTheme()Landroid/content/res/Resources$Theme;
    .locals 1

    .line 1
    iget-object v0, p0, Lpki;->ab:Lrre;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    monitor-enter p0

    .line 6
    :try_start_0
    iget-object v0, p0, Lpki;->ab:Lrre;

    .line 7
    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0}, Lpki;->i()Lrre;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    iput-object v0, p0, Lpki;->ab:Lrre;

    .line 15
    .line 16
    :cond_0
    monitor-exit p0

    .line 17
    goto :goto_1

    .line 18
    :goto_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 19
    throw v0

    .line 20
    :catchall_0
    move-exception v0

    .line 21
    goto :goto_0

    .line 22
    :cond_1
    :goto_1
    invoke-virtual {v0}, Lrre;->a()Landroid/content/res/Resources$Theme;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    return-object p0
.end method

.method public final getWindow()Landroid/app/Dialog;
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-super {p0}, Landroid/inputmethodservice/InputMethodService;->getWindow()Landroid/app/Dialog;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    return-object p0
.end method

.method protected h()Lrrc;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method protected i()Lrre;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final isFullscreenMode()Z
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-super {p0}, Landroid/inputmethodservice/InputMethodService;->isFullscreenMode()Z

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    return p0
.end method

.method public synthetic j()V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public synthetic k(Lpfs;I)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method protected l()V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public m()V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method protected n()V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method protected o()V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final onBindInput()V
    .locals 3

    .line 1
    sget-object v0, Lpki;->e:Locc;

    .line 2
    .line 3
    const-string v1, "onBindInput()"

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-boolean v0, p0, Lpki;->E:Z

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    invoke-super {p0}, Landroid/inputmethodservice/InputMethodService;->onBindInput()V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0}, Lpki;->aj()Lpkk;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    new-instance v1, Lpjv;

    .line 24
    .line 25
    const/4 v2, 0x3

    .line 26
    invoke-direct {v1, v2, p0}, Lpjv;-><init>(ILpjg;)V

    .line 27
    .line 28
    .line 29
    const-string p0, "ServiceLifecycleNotification.notifyBoundInput->NotificationCenter.notify"

    .line 30
    .line 31
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    :try_start_0
    invoke-virtual {v0, v1}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 35
    .line 36
    .line 37
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 38
    .line 39
    .line 40
    :cond_0
    return-void

    .line 41
    :catchall_0
    move-exception p0

    .line 42
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 43
    .line 44
    .line 45
    throw p0
.end method

.method public final onComputeInsets(Landroid/inputmethodservice/InputMethodService$Insets;)V
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    sget-object v2, Lcom/google/android/libraries/inputmethod/inputview/InputView;->a:Locc;

    .line 6
    .line 7
    const-string v3, "onComputeInsets()"

    .line 8
    .line 9
    invoke-virtual {v2, v3}, Locc;->e(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    iget-object v2, v0, Lpki;->k:Lcom/google/android/libraries/inputmethod/inputview/InputView;

    .line 13
    .line 14
    const/4 v3, 0x3

    .line 15
    const/4 v4, -0x1

    .line 16
    const/4 v5, 0x0

    .line 17
    const/4 v6, 0x1

    .line 18
    if-eqz v2, :cond_8

    .line 19
    .line 20
    iget-object v7, v0, Lpki;->X:Lpks;

    .line 21
    .line 22
    iget-object v8, v0, Lpki;->B:Lqyc;

    .line 23
    .line 24
    iget-object v9, v7, Lpks;->r:Lpmq;

    .line 25
    .line 26
    if-eqz v9, :cond_8

    .line 27
    .line 28
    invoke-virtual {v9}, Lpmq;->h()Z

    .line 29
    .line 30
    .line 31
    move-result v9

    .line 32
    iget-object v10, v7, Lpks;->r:Lpmq;

    .line 33
    .line 34
    iget-object v10, v10, Lpmq;->d:Landroid/view/View;

    .line 35
    .line 36
    if-eqz v10, :cond_8

    .line 37
    .line 38
    invoke-virtual {v2}, Landroid/view/View;->getRootView()Landroid/view/View;

    .line 39
    .line 40
    .line 41
    move-result-object v11

    .line 42
    invoke-virtual {v2}, Landroid/view/View;->getPaddingBottom()I

    .line 43
    .line 44
    .line 45
    move-result v2

    .line 46
    iget-object v12, v7, Lpks;->p:[I

    .line 47
    .line 48
    invoke-virtual {v10, v12}, Landroid/view/View;->getLocationInWindow([I)V

    .line 49
    .line 50
    .line 51
    if-nez v8, :cond_0

    .line 52
    .line 53
    const v13, 0x7fffffff

    .line 54
    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_0
    iget-object v13, v8, Lqyc;->b:Lqyj;

    .line 58
    .line 59
    iget-object v14, v8, Lqyc;->a:Lqxo;

    .line 60
    .line 61
    invoke-virtual {v14}, Lqxo;->G()I

    .line 62
    .line 63
    .line 64
    move-result v14

    .line 65
    invoke-virtual {v13}, Lqyj;->G()I

    .line 66
    .line 67
    .line 68
    move-result v13

    .line 69
    invoke-static {v14, v13}, Ljava/lang/Math;->min(II)I

    .line 70
    .line 71
    .line 72
    move-result v13

    .line 73
    iget-object v14, v8, Lqyc;->d:Lqxb;

    .line 74
    .line 75
    iget-object v15, v8, Lqyc;->c:Lqxk;

    .line 76
    .line 77
    invoke-virtual {v15}, Lqxk;->G()I

    .line 78
    .line 79
    .line 80
    move-result v15

    .line 81
    invoke-virtual {v14}, Lqxo;->G()I

    .line 82
    .line 83
    .line 84
    move-result v14

    .line 85
    invoke-static {v15, v14}, Ljava/lang/Math;->min(II)I

    .line 86
    .line 87
    .line 88
    move-result v14

    .line 89
    invoke-static {v13, v14}, Ljava/lang/Math;->min(II)I

    .line 90
    .line 91
    .line 92
    move-result v13

    .line 93
    :goto_0
    iget-object v14, v7, Lpks;->q:Landroid/graphics/Rect;

    .line 94
    .line 95
    aget v15, v12, v5

    .line 96
    .line 97
    move/from16 v16, v5

    .line 98
    .line 99
    aget v5, v12, v6

    .line 100
    .line 101
    invoke-virtual {v10}, Landroid/view/View;->getWidth()I

    .line 102
    .line 103
    .line 104
    move-result v17

    .line 105
    move/from16 v18, v6

    .line 106
    .line 107
    add-int v6, v15, v17

    .line 108
    .line 109
    aget v12, v12, v18

    .line 110
    .line 111
    invoke-virtual {v10}, Landroid/view/View;->getHeight()I

    .line 112
    .line 113
    .line 114
    move-result v17

    .line 115
    add-int v12, v12, v17

    .line 116
    .line 117
    add-int/2addr v12, v2

    .line 118
    invoke-virtual {v14, v15, v5, v6, v12}, Landroid/graphics/Rect;->set(IIII)V

    .line 119
    .line 120
    .line 121
    iget v2, v14, Landroid/graphics/Rect;->top:I

    .line 122
    .line 123
    invoke-static {v2, v13}, Ljava/lang/Math;->min(II)I

    .line 124
    .line 125
    .line 126
    move-result v2

    .line 127
    iput v2, v1, Landroid/inputmethodservice/InputMethodService$Insets;->visibleTopInsets:I

    .line 128
    .line 129
    iget v2, v1, Landroid/inputmethodservice/InputMethodService$Insets;->visibleTopInsets:I

    .line 130
    .line 131
    iput v2, v1, Landroid/inputmethodservice/InputMethodService$Insets;->contentTopInsets:I

    .line 132
    .line 133
    if-eqz v8, :cond_1

    .line 134
    .line 135
    iget-object v2, v1, Landroid/inputmethodservice/InputMethodService$Insets;->touchableRegion:Landroid/graphics/Region;

    .line 136
    .line 137
    iget-object v5, v8, Lqyc;->a:Lqxo;

    .line 138
    .line 139
    invoke-virtual {v5, v2}, Lqxo;->X(Landroid/graphics/Region;)V

    .line 140
    .line 141
    .line 142
    new-instance v5, Landroid/graphics/Region;

    .line 143
    .line 144
    invoke-direct {v5}, Landroid/graphics/Region;-><init>()V

    .line 145
    .line 146
    .line 147
    iget-object v6, v8, Lqyc;->d:Lqxb;

    .line 148
    .line 149
    invoke-virtual {v6, v5}, Lqxo;->X(Landroid/graphics/Region;)V

    .line 150
    .line 151
    .line 152
    sget-object v6, Landroid/graphics/Region$Op;->UNION:Landroid/graphics/Region$Op;

    .line 153
    .line 154
    invoke-virtual {v2, v5, v6}, Landroid/graphics/Region;->op(Landroid/graphics/Region;Landroid/graphics/Region$Op;)Z

    .line 155
    .line 156
    .line 157
    invoke-virtual {v8, v10}, Lqyc;->F(Landroid/view/View;)I

    .line 158
    .line 159
    .line 160
    move-result v2

    .line 161
    if-ne v2, v4, :cond_1

    .line 162
    .line 163
    move/from16 v2, v18

    .line 164
    .line 165
    goto :goto_1

    .line 166
    :cond_1
    move/from16 v2, v16

    .line 167
    .line 168
    :goto_1
    sget-object v5, Lpks;->a:Lomh;

    .line 169
    .line 170
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 171
    .line 172
    .line 173
    move-result-object v5

    .line 174
    check-cast v5, Ljava/lang/Boolean;

    .line 175
    .line 176
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 177
    .line 178
    .line 179
    move-result v5

    .line 180
    if-eqz v5, :cond_2

    .line 181
    .line 182
    iget-object v5, v7, Lpks;->c:Lpkr;

    .line 183
    .line 184
    invoke-interface {v5}, Lpkr;->aC()Z

    .line 185
    .line 186
    .line 187
    move-result v5

    .line 188
    goto :goto_2

    .line 189
    :cond_2
    move/from16 v5, v18

    .line 190
    .line 191
    :goto_2
    invoke-virtual {v10}, Landroid/view/View;->isShown()Z

    .line 192
    .line 193
    .line 194
    move-result v6

    .line 195
    if-eqz v6, :cond_3

    .line 196
    .line 197
    if-eqz v5, :cond_3

    .line 198
    .line 199
    move/from16 v5, v18

    .line 200
    .line 201
    goto :goto_3

    .line 202
    :cond_3
    move/from16 v5, v16

    .line 203
    .line 204
    :goto_3
    invoke-virtual {v10}, Landroid/view/View;->isEnabled()Z

    .line 205
    .line 206
    .line 207
    move-result v6

    .line 208
    if-eqz v6, :cond_4

    .line 209
    .line 210
    if-eqz v5, :cond_4

    .line 211
    .line 212
    if-eqz v2, :cond_4

    .line 213
    .line 214
    iget-object v2, v1, Landroid/inputmethodservice/InputMethodService$Insets;->touchableRegion:Landroid/graphics/Region;

    .line 215
    .line 216
    invoke-virtual {v2, v14}, Landroid/graphics/Region;->union(Landroid/graphics/Rect;)Z

    .line 217
    .line 218
    .line 219
    :cond_4
    iput v3, v1, Landroid/inputmethodservice/InputMethodService$Insets;->touchableInsets:I

    .line 220
    .line 221
    iget v2, v1, Landroid/inputmethodservice/InputMethodService$Insets;->contentTopInsets:I

    .line 222
    .line 223
    if-eqz v2, :cond_5

    .line 224
    .line 225
    if-eqz v9, :cond_5

    .line 226
    .line 227
    if-nez v5, :cond_7

    .line 228
    .line 229
    :cond_5
    invoke-virtual {v11}, Landroid/view/View;->getHeight()I

    .line 230
    .line 231
    .line 232
    move-result v2

    .line 233
    sget v5, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 234
    .line 235
    const/16 v6, 0x23

    .line 236
    .line 237
    if-lt v5, v6, :cond_6

    .line 238
    .line 239
    sget-object v5, Lrvz;->b:Lomh;

    .line 240
    .line 241
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 242
    .line 243
    .line 244
    move-result-object v5

    .line 245
    check-cast v5, Ljava/lang/Boolean;

    .line 246
    .line 247
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 248
    .line 249
    .line 250
    move-result v5

    .line 251
    if-nez v5, :cond_6

    .line 252
    .line 253
    invoke-static {v2, v13}, Ljava/lang/Math;->min(II)I

    .line 254
    .line 255
    .line 256
    move-result v5

    .line 257
    iput v5, v1, Landroid/inputmethodservice/InputMethodService$Insets;->contentTopInsets:I

    .line 258
    .line 259
    invoke-static {v2, v13}, Ljava/lang/Math;->min(II)I

    .line 260
    .line 261
    .line 262
    move-result v2

    .line 263
    iput v2, v1, Landroid/inputmethodservice/InputMethodService$Insets;->visibleTopInsets:I

    .line 264
    .line 265
    goto :goto_4

    .line 266
    :cond_6
    invoke-static {}, Ltsh;->x()Ltsh;

    .line 267
    .line 268
    .line 269
    move-result-object v5

    .line 270
    iget-object v5, v5, Ltsh;->c:Landroid/graphics/Rect;

    .line 271
    .line 272
    iget v5, v5, Landroid/graphics/Rect;->bottom:I

    .line 273
    .line 274
    sub-int/2addr v2, v5

    .line 275
    invoke-static {v2, v13}, Ljava/lang/Math;->min(II)I

    .line 276
    .line 277
    .line 278
    move-result v5

    .line 279
    iput v5, v1, Landroid/inputmethodservice/InputMethodService$Insets;->contentTopInsets:I

    .line 280
    .line 281
    invoke-static {v2, v13}, Ljava/lang/Math;->min(II)I

    .line 282
    .line 283
    .line 284
    move-result v2

    .line 285
    iput v2, v1, Landroid/inputmethodservice/InputMethodService$Insets;->visibleTopInsets:I

    .line 286
    .line 287
    :cond_7
    :goto_4
    move/from16 v6, v16

    .line 288
    .line 289
    goto :goto_5

    .line 290
    :cond_8
    move/from16 v16, v5

    .line 291
    .line 292
    move/from16 v18, v6

    .line 293
    .line 294
    :goto_5
    if-eqz v6, :cond_9

    .line 295
    .line 296
    invoke-super/range {p0 .. p1}, Landroid/inputmethodservice/InputMethodService;->onComputeInsets(Landroid/inputmethodservice/InputMethodService$Insets;)V

    .line 297
    .line 298
    .line 299
    :cond_9
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 300
    .line 301
    .line 302
    move-result-object v2

    .line 303
    const-class v5, Lplq;

    .line 304
    .line 305
    invoke-virtual {v2, v5}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 306
    .line 307
    .line 308
    move-result-object v2

    .line 309
    check-cast v2, Lplq;

    .line 310
    .line 311
    if-eqz v2, :cond_a

    .line 312
    .line 313
    iget-object v2, v2, Lplq;->a:Landroid/inputmethodservice/InputMethodService$Insets;

    .line 314
    .line 315
    iget v5, v2, Landroid/inputmethodservice/InputMethodService$Insets;->contentTopInsets:I

    .line 316
    .line 317
    iget v7, v1, Landroid/inputmethodservice/InputMethodService$Insets;->contentTopInsets:I

    .line 318
    .line 319
    if-ne v5, v7, :cond_a

    .line 320
    .line 321
    iget v5, v2, Landroid/inputmethodservice/InputMethodService$Insets;->visibleTopInsets:I

    .line 322
    .line 323
    iget v7, v1, Landroid/inputmethodservice/InputMethodService$Insets;->visibleTopInsets:I

    .line 324
    .line 325
    if-ne v5, v7, :cond_a

    .line 326
    .line 327
    iget v5, v2, Landroid/inputmethodservice/InputMethodService$Insets;->touchableInsets:I

    .line 328
    .line 329
    iget v7, v1, Landroid/inputmethodservice/InputMethodService$Insets;->touchableInsets:I

    .line 330
    .line 331
    if-ne v5, v7, :cond_a

    .line 332
    .line 333
    iget-object v2, v2, Landroid/inputmethodservice/InputMethodService$Insets;->touchableRegion:Landroid/graphics/Region;

    .line 334
    .line 335
    iget-object v5, v1, Landroid/inputmethodservice/InputMethodService$Insets;->touchableRegion:Landroid/graphics/Region;

    .line 336
    .line 337
    invoke-virtual {v2, v5}, Landroid/graphics/Region;->equals(Ljava/lang/Object;)Z

    .line 338
    .line 339
    .line 340
    move-result v2

    .line 341
    if-nez v2, :cond_b

    .line 342
    .line 343
    :cond_a
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 344
    .line 345
    .line 346
    move-result-object v2

    .line 347
    new-instance v5, Lplq;

    .line 348
    .line 349
    new-instance v7, Landroid/inputmethodservice/InputMethodService$Insets;

    .line 350
    .line 351
    invoke-direct {v7}, Landroid/inputmethodservice/InputMethodService$Insets;-><init>()V

    .line 352
    .line 353
    .line 354
    iget v8, v1, Landroid/inputmethodservice/InputMethodService$Insets;->contentTopInsets:I

    .line 355
    .line 356
    iput v8, v7, Landroid/inputmethodservice/InputMethodService$Insets;->contentTopInsets:I

    .line 357
    .line 358
    iget v8, v1, Landroid/inputmethodservice/InputMethodService$Insets;->visibleTopInsets:I

    .line 359
    .line 360
    iput v8, v7, Landroid/inputmethodservice/InputMethodService$Insets;->visibleTopInsets:I

    .line 361
    .line 362
    iget v8, v1, Landroid/inputmethodservice/InputMethodService$Insets;->touchableInsets:I

    .line 363
    .line 364
    iput v8, v7, Landroid/inputmethodservice/InputMethodService$Insets;->touchableInsets:I

    .line 365
    .line 366
    iget-object v8, v7, Landroid/inputmethodservice/InputMethodService$Insets;->touchableRegion:Landroid/graphics/Region;

    .line 367
    .line 368
    iget-object v9, v1, Landroid/inputmethodservice/InputMethodService$Insets;->touchableRegion:Landroid/graphics/Region;

    .line 369
    .line 370
    invoke-virtual {v8, v9}, Landroid/graphics/Region;->set(Landroid/graphics/Region;)Z

    .line 371
    .line 372
    .line 373
    invoke-direct {v5, v7}, Lplq;-><init>(Landroid/inputmethodservice/InputMethodService$Insets;)V

    .line 374
    .line 375
    .line 376
    const-string v7, "ComputeInsetsNotification.notifyOutInsets->NotificationCenter.notify"

    .line 377
    .line 378
    invoke-static {v7}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 379
    .line 380
    .line 381
    :try_start_0
    invoke-virtual {v2, v5}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 382
    .line 383
    .line 384
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 385
    .line 386
    .line 387
    :cond_b
    invoke-virtual {v0}, Lpki;->getWindow()Landroid/app/Dialog;

    .line 388
    .line 389
    .line 390
    move-result-object v2

    .line 391
    if-eqz v2, :cond_c

    .line 392
    .line 393
    invoke-virtual {v2}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    .line 394
    .line 395
    .line 396
    move-result-object v2

    .line 397
    if-eqz v2, :cond_c

    .line 398
    .line 399
    invoke-virtual {v2}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    .line 400
    .line 401
    .line 402
    move-result-object v2

    .line 403
    if-eqz v2, :cond_c

    .line 404
    .line 405
    invoke-virtual {v2}, Landroid/view/View;->getVisibility()I

    .line 406
    .line 407
    .line 408
    move-result v4

    .line 409
    :cond_c
    iget v2, v0, Lpki;->an:I

    .line 410
    .line 411
    if-ne v4, v2, :cond_d

    .line 412
    .line 413
    iget v2, v1, Landroid/inputmethodservice/InputMethodService$Insets;->visibleTopInsets:I

    .line 414
    .line 415
    iget v5, v0, Lpki;->ao:I

    .line 416
    .line 417
    if-ne v2, v5, :cond_d

    .line 418
    .line 419
    iget v2, v1, Landroid/inputmethodservice/InputMethodService$Insets;->contentTopInsets:I

    .line 420
    .line 421
    iget v5, v0, Lpki;->ap:I

    .line 422
    .line 423
    if-ne v2, v5, :cond_d

    .line 424
    .line 425
    iget v2, v1, Landroid/inputmethodservice/InputMethodService$Insets;->touchableInsets:I

    .line 426
    .line 427
    iget v5, v0, Lpki;->aq:I

    .line 428
    .line 429
    if-ne v2, v5, :cond_d

    .line 430
    .line 431
    iget-object v2, v1, Landroid/inputmethodservice/InputMethodService$Insets;->touchableRegion:Landroid/graphics/Region;

    .line 432
    .line 433
    iget-object v5, v0, Lpki;->ar:Landroid/graphics/Region;

    .line 434
    .line 435
    invoke-virtual {v2, v5}, Landroid/graphics/Region;->equals(Ljava/lang/Object;)Z

    .line 436
    .line 437
    .line 438
    move-result v2

    .line 439
    if-eqz v2, :cond_d

    .line 440
    .line 441
    iget-boolean v2, v0, Lpki;->as:Z

    .line 442
    .line 443
    if-eq v6, v2, :cond_f

    .line 444
    .line 445
    :cond_d
    iput v4, v0, Lpki;->an:I

    .line 446
    .line 447
    iget v2, v1, Landroid/inputmethodservice/InputMethodService$Insets;->visibleTopInsets:I

    .line 448
    .line 449
    iput v2, v0, Lpki;->ao:I

    .line 450
    .line 451
    iget v2, v1, Landroid/inputmethodservice/InputMethodService$Insets;->contentTopInsets:I

    .line 452
    .line 453
    iput v2, v0, Lpki;->ap:I

    .line 454
    .line 455
    iget v2, v1, Landroid/inputmethodservice/InputMethodService$Insets;->touchableInsets:I

    .line 456
    .line 457
    iput v2, v0, Lpki;->aq:I

    .line 458
    .line 459
    iget-object v2, v0, Lpki;->ar:Landroid/graphics/Region;

    .line 460
    .line 461
    iget-object v5, v1, Landroid/inputmethodservice/InputMethodService$Insets;->touchableRegion:Landroid/graphics/Region;

    .line 462
    .line 463
    invoke-virtual {v2, v5}, Landroid/graphics/Region;->set(Landroid/graphics/Region;)Z

    .line 464
    .line 465
    .line 466
    iput-boolean v6, v0, Lpki;->as:Z

    .line 467
    .line 468
    if-eqz v6, :cond_e

    .line 469
    .line 470
    sget-object v0, Lpki;->e:Locc;

    .line 471
    .line 472
    const-string v2, "onComputeInsets() : super.onComputeInsets()"

    .line 473
    .line 474
    invoke-virtual {v0, v2}, Locc;->a(Ljava/lang/String;)V

    .line 475
    .line 476
    .line 477
    :cond_e
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 478
    .line 479
    .line 480
    move-result-object v0

    .line 481
    iget v2, v1, Landroid/inputmethodservice/InputMethodService$Insets;->visibleTopInsets:I

    .line 482
    .line 483
    iget v2, v1, Landroid/inputmethodservice/InputMethodService$Insets;->contentTopInsets:I

    .line 484
    .line 485
    iget v2, v1, Landroid/inputmethodservice/InputMethodService$Insets;->touchableInsets:I

    .line 486
    .line 487
    iget-object v2, v1, Landroid/inputmethodservice/InputMethodService$Insets;->touchableRegion:Landroid/graphics/Region;

    .line 488
    .line 489
    sget-object v2, Lpki;->e:Locc;

    .line 490
    .line 491
    iget v4, v1, Landroid/inputmethodservice/InputMethodService$Insets;->visibleTopInsets:I

    .line 492
    .line 493
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 494
    .line 495
    .line 496
    move-result-object v4

    .line 497
    iget v5, v1, Landroid/inputmethodservice/InputMethodService$Insets;->contentTopInsets:I

    .line 498
    .line 499
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 500
    .line 501
    .line 502
    move-result-object v5

    .line 503
    new-array v3, v3, [Ljava/lang/Object;

    .line 504
    .line 505
    aput-object v5, v3, v16

    .line 506
    .line 507
    iget v5, v1, Landroid/inputmethodservice/InputMethodService$Insets;->touchableInsets:I

    .line 508
    .line 509
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 510
    .line 511
    .line 512
    move-result-object v5

    .line 513
    aput-object v5, v3, v18

    .line 514
    .line 515
    iget-object v1, v1, Landroid/inputmethodservice/InputMethodService$Insets;->touchableRegion:Landroid/graphics/Region;

    .line 516
    .line 517
    const/4 v5, 0x2

    .line 518
    aput-object v1, v3, v5

    .line 519
    .line 520
    const-string v1, "onComputeInsets(): windowVisibility=%d, insets=%s, %s, %s, %s"

    .line 521
    .line 522
    invoke-virtual {v2, v1, v0, v4, v3}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 523
    .line 524
    .line 525
    :cond_f
    return-void

    .line 526
    :catchall_0
    move-exception v0

    .line 527
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 528
    .line 529
    .line 530
    throw v0
.end method

.method public onConfigurationChanged(Landroid/content/res/Configuration;)V
    .locals 17

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    iget-boolean v2, v1, Lpki;->E:Z

    .line 6
    .line 7
    if-nez v2, :cond_2

    .line 8
    .line 9
    sget-object v2, Lpki;->d:Lxhg;

    .line 10
    .line 11
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object v3

    .line 15
    check-cast v3, Lxhd;

    .line 16
    .line 17
    const/16 v4, 0x503

    .line 18
    .line 19
    const-string v5, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 20
    .line 21
    const-string v6, "onConfigurationChanged"

    .line 22
    .line 23
    const-string v12, "GoogleInputMethodService.java"

    .line 24
    .line 25
    invoke-interface {v3, v5, v6, v4, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    check-cast v3, Lxhd;

    .line 30
    .line 31
    const-string v4, "onConfigurationChanged() : NewConfig = %s"

    .line 32
    .line 33
    invoke-interface {v3, v4, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    check-cast v3, Lxhd;

    .line 41
    .line 42
    const/16 v4, 0x504

    .line 43
    .line 44
    invoke-interface {v3, v5, v6, v4, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 45
    .line 46
    .line 47
    move-result-object v3

    .line 48
    check-cast v3, Lxhd;

    .line 49
    .line 50
    invoke-static {v1}, Lnig;->c(Landroid/content/Context;)Landroid/util/DisplayMetrics;

    .line 51
    .line 52
    .line 53
    move-result-object v4

    .line 54
    const-string v7, "device real metrics: %s"

    .line 55
    .line 56
    invoke-interface {v3, v7, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    sget-object v3, Lpki;->e:Locc;

    .line 60
    .line 61
    const-string v4, "onConfigurationChanged(%s)"

    .line 62
    .line 63
    invoke-virtual {v3, v4, v0}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    const/4 v3, 0x1

    .line 67
    iput-boolean v3, v1, Lpki;->F:Z

    .line 68
    .line 69
    invoke-virtual/range {p0 .. p1}, Lpki;->d(Landroid/content/res/Configuration;)Landroid/content/Context;

    .line 70
    .line 71
    .line 72
    move-result-object v4

    .line 73
    if-eqz v4, :cond_0

    .line 74
    .line 75
    invoke-virtual {v4}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 76
    .line 77
    .line 78
    move-result-object v7

    .line 79
    invoke-virtual {v7}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 80
    .line 81
    .line 82
    move-result-object v7

    .line 83
    goto :goto_0

    .line 84
    :cond_0
    move-object v7, v0

    .line 85
    :goto_0
    iget-object v8, v1, Lpki;->af:Landroid/content/res/Configuration;

    .line 86
    .line 87
    invoke-static {v8, v7}, Lpjh;->aT(Landroid/content/res/Configuration;Landroid/content/res/Configuration;)I

    .line 88
    .line 89
    .line 90
    move-result v9

    .line 91
    and-int/lit16 v10, v9, 0x80

    .line 92
    .line 93
    if-eqz v10, :cond_1

    .line 94
    .line 95
    and-int/lit16 v10, v9, 0x100

    .line 96
    .line 97
    if-nez v10, :cond_1

    .line 98
    .line 99
    iget-object v10, v1, Lpki;->i:Lpdu;

    .line 100
    .line 101
    invoke-interface {v10}, Lpdu;->h()V

    .line 102
    .line 103
    .line 104
    :cond_1
    iget-object v10, v1, Lpki;->I:Lokm;

    .line 105
    .line 106
    invoke-interface {v10}, Lokm;->j()V

    .line 107
    .line 108
    .line 109
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 110
    .line 111
    .line 112
    move-result-object v10

    .line 113
    check-cast v10, Lxhd;

    .line 114
    .line 115
    const/16 v11, 0x51c

    .line 116
    .line 117
    invoke-interface {v10, v5, v6, v11, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 118
    .line 119
    .line 120
    move-result-object v10

    .line 121
    check-cast v10, Lxhd;

    .line 122
    .line 123
    const-string v11, "Maybe update OEM conditional config because of configuration change"

    .line 124
    .line 125
    invoke-interface {v10, v11}, Lxhd;->t(Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    invoke-static {v1}, Lqqf;->a(Landroid/content/Context;)Lqqf;

    .line 129
    .line 130
    .line 131
    move-result-object v10

    .line 132
    invoke-virtual {v10, v1}, Lqqf;->d(Landroid/content/Context;)Z

    .line 133
    .line 134
    .line 135
    iput-object v4, v1, Lpki;->ag:Landroid/content/Context;

    .line 136
    .line 137
    iget-object v4, v1, Lpki;->m:Lpiq;

    .line 138
    .line 139
    invoke-virtual {v1}, Lpki;->ad()Landroid/content/Context;

    .line 140
    .line 141
    .line 142
    move-result-object v10

    .line 143
    invoke-virtual {v4, v10}, Lpiq;->aj(Landroid/content/Context;)V

    .line 144
    .line 145
    .line 146
    iget-object v4, v1, Lpki;->y:Landroid/content/res/Configuration;

    .line 147
    .line 148
    invoke-static {}, Lqht;->b()Lqhw;

    .line 149
    .line 150
    .line 151
    move-result-object v10

    .line 152
    sget-object v11, Lpjs;->q:Lpjs;

    .line 153
    .line 154
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 155
    .line 156
    .line 157
    move-result-object v13

    .line 158
    const/4 v14, 0x3

    .line 159
    new-array v14, v14, [Ljava/lang/Object;

    .line 160
    .line 161
    const/4 v15, 0x0

    .line 162
    aput-object v4, v14, v15

    .line 163
    .line 164
    aput-object v0, v14, v3

    .line 165
    .line 166
    const/16 v16, 0x2

    .line 167
    .line 168
    aput-object v13, v14, v16

    .line 169
    .line 170
    invoke-interface {v10, v11, v14}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 171
    .line 172
    .line 173
    invoke-virtual {v4, v0}, Landroid/content/res/Configuration;->setTo(Landroid/content/res/Configuration;)V

    .line 174
    .line 175
    .line 176
    invoke-virtual {v8, v7}, Landroid/content/res/Configuration;->setTo(Landroid/content/res/Configuration;)V

    .line 177
    .line 178
    .line 179
    invoke-virtual {v1}, Lpki;->ad()Landroid/content/Context;

    .line 180
    .line 181
    .line 182
    move-result-object v0

    .line 183
    invoke-static {v0}, Lriw;->e(Landroid/content/Context;)V

    .line 184
    .line 185
    .line 186
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 187
    .line 188
    .line 189
    move-result-object v0

    .line 190
    check-cast v0, Lxhd;

    .line 191
    .line 192
    const/16 v2, 0x52e

    .line 193
    .line 194
    invoke-interface {v0, v5, v6, v2, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 195
    .line 196
    .line 197
    move-result-object v0

    .line 198
    check-cast v0, Lxhd;

    .line 199
    .line 200
    const-string v2, "changedMask : %x"

    .line 201
    .line 202
    invoke-interface {v0, v2, v9}, Lxhd;->u(Ljava/lang/String;I)V

    .line 203
    .line 204
    .line 205
    const-string v0, "configurationChange"

    .line 206
    .line 207
    invoke-virtual {v1, v0, v3}, Lpki;->al(Ljava/lang/String;Z)V

    .line 208
    .line 209
    .line 210
    invoke-virtual {v1}, Lpki;->l()V

    .line 211
    .line 212
    .line 213
    iget-object v0, v1, Lpki;->ak:Lpky;

    .line 214
    .line 215
    invoke-virtual {v0}, Lpky;->a()V

    .line 216
    .line 217
    .line 218
    invoke-virtual {v1}, Lpki;->an()V

    .line 219
    .line 220
    .line 221
    invoke-static {}, Lqht;->b()Lqhw;

    .line 222
    .line 223
    .line 224
    move-result-object v0

    .line 225
    sget-object v2, Lqir;->i:Lqir;

    .line 226
    .line 227
    invoke-virtual {v1}, Lpki;->ag()Landroid/content/res/Configuration;

    .line 228
    .line 229
    .line 230
    move-result-object v4

    .line 231
    new-array v5, v3, [Ljava/lang/Object;

    .line 232
    .line 233
    aput-object v4, v5, v15

    .line 234
    .line 235
    invoke-interface {v0, v2, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 236
    .line 237
    .line 238
    :try_start_0
    invoke-super {v1, v7}, Landroid/inputmethodservice/InputMethodService;->onConfigurationChanged(Landroid/content/res/Configuration;)V
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 239
    .line 240
    .line 241
    goto :goto_1

    .line 242
    :catch_0
    move-exception v0

    .line 243
    move-object v13, v0

    .line 244
    sget-object v0, Lpki;->d:Lxhg;

    .line 245
    .line 246
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 247
    .line 248
    .line 249
    move-result-object v7

    .line 250
    const-string v10, "onConfigurationChanged"

    .line 251
    .line 252
    const/16 v11, 0x545

    .line 253
    .line 254
    const-string v8, "Error in super.onConfigurationChanged"

    .line 255
    .line 256
    const-string v9, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 257
    .line 258
    invoke-static/range {v7 .. v13}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 259
    .line 260
    .line 261
    :goto_1
    iput-boolean v15, v1, Lpki;->F:Z

    .line 262
    .line 263
    sget-object v0, Lpkj;->b:Lusg;

    .line 264
    .line 265
    invoke-static {v3, v0}, Lpne;->a(ILusg;)V

    .line 266
    .line 267
    .line 268
    :cond_2
    return-void
.end method

.method public onConfigureWindow(Landroid/view/Window;ZZ)V
    .locals 7

    .line 1
    sget-object v0, Lpki;->e:Locc;

    .line 2
    .line 3
    invoke-static {p2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-static {p3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 8
    .line 9
    .line 10
    move-result-object p3

    .line 11
    const-string v2, "onConfigureWindow(<window>, %b, %b)"

    .line 12
    .line 13
    invoke-virtual {v0, v2, v1, p3}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0}, Lpki;->ah()Lpea;

    .line 17
    .line 18
    .line 19
    move-result-object p3

    .line 20
    if-eqz p3, :cond_0

    .line 21
    .line 22
    iget-boolean v0, p3, Lpea;->i:Z

    .line 23
    .line 24
    if-eq v0, p2, :cond_0

    .line 25
    .line 26
    iput-boolean p2, p3, Lpea;->i:Z

    .line 27
    .line 28
    iget-object v0, p3, Lpea;->s:Lpdy;

    .line 29
    .line 30
    sget-object v1, Lpdy;->b:Lpdy;

    .line 31
    .line 32
    if-ne v0, v1, :cond_0

    .line 33
    .line 34
    invoke-virtual {p3}, Lpea;->c()Lozy;

    .line 35
    .line 36
    .line 37
    move-result-object p3

    .line 38
    invoke-interface {p3, p2}, Lozy;->fP(Z)V

    .line 39
    .line 40
    .line 41
    :cond_0
    iget-object p3, p0, Lpki;->k:Lcom/google/android/libraries/inputmethod/inputview/InputView;

    .line 42
    .line 43
    if-eqz p3, :cond_1

    .line 44
    .line 45
    invoke-virtual {p3, p2}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->b(Z)V

    .line 46
    .line 47
    .line 48
    :cond_1
    const/4 p2, -0x1

    .line 49
    :try_start_0
    invoke-virtual {p1, p2, p2}, Landroid/view/Window;->setLayout(II)V
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 50
    .line 51
    .line 52
    goto :goto_0

    .line 53
    :catch_0
    move-exception v0

    .line 54
    move-object v6, v0

    .line 55
    sget-object p2, Lpki;->d:Lxhg;

    .line 56
    .line 57
    invoke-virtual {p2}, Lxgw;->c()Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    const/16 v4, 0x94c

    .line 62
    .line 63
    const-string v5, "GoogleInputMethodService.java"

    .line 64
    .line 65
    const-string v1, "Failed to update window layout."

    .line 66
    .line 67
    const-string v2, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 68
    .line 69
    const-string v3, "onConfigureWindow"

    .line 70
    .line 71
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 72
    .line 73
    .line 74
    :goto_0
    iget-object p0, p0, Lpki;->T:Locb;

    .line 75
    .line 76
    invoke-virtual {p1}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    .line 77
    .line 78
    .line 79
    move-result-object p1

    .line 80
    iput-object p1, p0, Locb;->a:Landroid/view/View;

    .line 81
    .line 82
    return-void
.end method

.method public final onCreate()V
    .locals 11

    .line 1
    const-string v0, "onCreate"

    .line 2
    .line 3
    const-string v1, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 4
    .line 5
    const-string v2, "GoogleInputMethodService.onCreate"

    .line 6
    .line 7
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    const-string v2, "GoogleInputMethodService.java"

    .line 11
    .line 12
    :try_start_0
    sget-object v3, Lpki;->d:Lxhg;

    .line 13
    .line 14
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 15
    .line 16
    .line 17
    move-result-object v4

    .line 18
    check-cast v4, Lxhd;

    .line 19
    .line 20
    const/16 v5, 0x2b5

    .line 21
    .line 22
    invoke-interface {v4, v1, v0, v5, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object v4

    .line 26
    check-cast v4, Lxhd;

    .line 27
    .line 28
    invoke-interface {v4}, Lxhd;->r()V

    .line 29
    .line 30
    .line 31
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 32
    .line 33
    .line 34
    move-result-wide v4

    .line 35
    sget-object v6, Lpki;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 36
    .line 37
    invoke-virtual {v6, p0}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v6

    .line 41
    check-cast v6, Lpki;

    .line 42
    .line 43
    if-eqz v6, :cond_0

    .line 44
    .line 45
    if-eq v6, p0, :cond_0

    .line 46
    .line 47
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object v7

    .line 51
    check-cast v7, Lxhd;

    .line 52
    .line 53
    const-string v8, "destroyPreviousActiveInstance"

    .line 54
    .line 55
    const/16 v9, 0x462

    .line 56
    .line 57
    invoke-interface {v7, v1, v8, v9, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object v7

    .line 61
    check-cast v7, Lxhd;

    .line 62
    .line 63
    const-string v8, "Destroying previous active service instance before creating a new one"

    .line 64
    .line 65
    invoke-interface {v7, v8}, Lxhd;->t(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    sget-object v7, Lpki;->e:Locc;

    .line 69
    .line 70
    const-string v8, "performDestroy() before new onCreate()"

    .line 71
    .line 72
    invoke-virtual {v7, v8}, Locc;->a(Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    invoke-direct {v6}, Lpki;->aH()V

    .line 76
    .line 77
    .line 78
    :cond_0
    const/4 v6, 0x0

    .line 79
    iput-boolean v6, p0, Lpki;->E:Z

    .line 80
    .line 81
    sget-object v7, Lpki;->e:Locc;

    .line 82
    .line 83
    const-string v8, "onCreate()"

    .line 84
    .line 85
    invoke-virtual {v7, v8}, Locc;->a(Ljava/lang/String;)V

    .line 86
    .line 87
    .line 88
    invoke-super {p0}, Landroid/inputmethodservice/InputMethodService;->onCreate()V

    .line 89
    .line 90
    .line 91
    sget v7, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 92
    .line 93
    const/16 v8, 0x1e

    .line 94
    .line 95
    const/4 v9, 0x2

    .line 96
    const/4 v10, 0x1

    .line 97
    if-lt v7, v8, :cond_2

    .line 98
    .line 99
    invoke-virtual {p0}, Lpki;->getWindow()Landroid/app/Dialog;

    .line 100
    .line 101
    .line 102
    move-result-object v7

    .line 103
    invoke-virtual {v7}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    .line 104
    .line 105
    .line 106
    move-result-object v7

    .line 107
    if-eqz v7, :cond_2

    .line 108
    .line 109
    invoke-virtual {v7}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    .line 110
    .line 111
    .line 112
    move-result-object v7

    .line 113
    sget-object v8, Lpki;->g:Lomh;

    .line 114
    .line 115
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object v8

    .line 119
    check-cast v8, Ljava/lang/Boolean;

    .line 120
    .line 121
    invoke-virtual {v8}, Ljava/lang/Boolean;->booleanValue()Z

    .line 122
    .line 123
    .line 124
    move-result v8

    .line 125
    if-eq v10, v8, :cond_1

    .line 126
    .line 127
    move v8, v9

    .line 128
    goto :goto_0

    .line 129
    :cond_1
    const/16 v8, 0x8

    .line 130
    .line 131
    :goto_0
    invoke-static {v7, v8}, Lqy$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/View;I)V

    .line 132
    .line 133
    .line 134
    :cond_2
    iget-object v7, p0, Lpki;->y:Landroid/content/res/Configuration;

    .line 135
    .line 136
    invoke-super {p0}, Landroid/inputmethodservice/InputMethodService;->getResources()Landroid/content/res/Resources;

    .line 137
    .line 138
    .line 139
    move-result-object v8

    .line 140
    invoke-virtual {v8}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 141
    .line 142
    .line 143
    move-result-object v8

    .line 144
    invoke-virtual {v7, v8}, Landroid/content/res/Configuration;->setTo(Landroid/content/res/Configuration;)V

    .line 145
    .line 146
    .line 147
    invoke-virtual {p0, v7}, Lpki;->d(Landroid/content/res/Configuration;)Landroid/content/Context;

    .line 148
    .line 149
    .line 150
    move-result-object v7

    .line 151
    iput-object v7, p0, Lpki;->ag:Landroid/content/Context;

    .line 152
    .line 153
    iget-object v7, p0, Lpki;->af:Landroid/content/res/Configuration;

    .line 154
    .line 155
    invoke-virtual {p0}, Lpki;->ag()Landroid/content/res/Configuration;

    .line 156
    .line 157
    .line 158
    move-result-object v8

    .line 159
    invoke-virtual {v7, v8}, Landroid/content/res/Configuration;->setTo(Landroid/content/res/Configuration;)V

    .line 160
    .line 161
    .line 162
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 163
    .line 164
    .line 165
    move-result-object v3

    .line 166
    check-cast v3, Lxhd;

    .line 167
    .line 168
    const/16 v7, 0x2cd

    .line 169
    .line 170
    invoke-interface {v3, v1, v0, v7, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 171
    .line 172
    .line 173
    move-result-object v0

    .line 174
    check-cast v0, Lxhd;

    .line 175
    .line 176
    const-string v1, "Maybe update OEM conditional config because of service creation"

    .line 177
    .line 178
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 179
    .line 180
    .line 181
    invoke-static {p0}, Lqqf;->a(Landroid/content/Context;)Lqqf;

    .line 182
    .line 183
    .line 184
    move-result-object v0

    .line 185
    invoke-virtual {v0, p0}, Lqqf;->d(Landroid/content/Context;)Z

    .line 186
    .line 187
    .line 188
    new-instance v0, Lped;

    .line 189
    .line 190
    new-instance v1, Lrig;

    .line 191
    .line 192
    invoke-direct {v1, p0}, Lrig;-><init>(Lpeb;)V

    .line 193
    .line 194
    .line 195
    invoke-direct {v0, p0, v1}, Lped;-><init>(Lpec;Lrig;)V

    .line 196
    .line 197
    .line 198
    iput-object v0, p0, Lpki;->i:Lpdu;

    .line 199
    .line 200
    new-instance v0, Lmqv;

    .line 201
    .line 202
    invoke-direct {v0, p0}, Lmqv;-><init>(Landroid/content/Context;)V

    .line 203
    .line 204
    .line 205
    iput-object v0, p0, Lpki;->p:Lmqv;

    .line 206
    .line 207
    iget-object v0, p0, Lpki;->ak:Lpky;

    .line 208
    .line 209
    invoke-virtual {p0}, Lpki;->getWindow()Landroid/app/Dialog;

    .line 210
    .line 211
    .line 212
    move-result-object v1

    .line 213
    invoke-virtual {v1}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    .line 214
    .line 215
    .line 216
    move-result-object v1

    .line 217
    iput-object v1, v0, Lpky;->a:Landroid/view/Window;

    .line 218
    .line 219
    if-eqz v1, :cond_3

    .line 220
    .line 221
    invoke-virtual {v1}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    .line 222
    .line 223
    .line 224
    move-result-object v1

    .line 225
    sget-object v2, Lobw;->b:Lobw;

    .line 226
    .line 227
    invoke-virtual {v2, v0}, Lobw;->a(Lobz;)V

    .line 228
    .line 229
    .line 230
    invoke-virtual {v1, v0}, Landroid/view/View;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 231
    .line 232
    .line 233
    invoke-virtual {v1, v0}, Landroid/view/View;->setOnApplyWindowInsetsListener(Landroid/view/View$OnApplyWindowInsetsListener;)V

    .line 234
    .line 235
    .line 236
    invoke-virtual {v0}, Lpky;->a()V

    .line 237
    .line 238
    .line 239
    :cond_3
    invoke-virtual {p0}, Lpki;->o()V

    .line 240
    .line 241
    .line 242
    invoke-virtual {p0}, Lpki;->aj()Lpkk;

    .line 243
    .line 244
    .line 245
    move-result-object v0

    .line 246
    const-string v1, "ServiceLifecycleNotification.notifyCreated->NotificationCenter.notify"

    .line 247
    .line 248
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 249
    .line 250
    .line 251
    move-result-object v2

    .line 252
    new-instance v3, Lpjv;

    .line 253
    .line 254
    invoke-direct {v3, v10, v0}, Lpjv;-><init>(ILpjg;)V

    .line 255
    .line 256
    .line 257
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 258
    .line 259
    .line 260
    :try_start_1
    invoke-virtual {v2, v3}, Lqpm;->k(Lqph;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 261
    .line 262
    .line 263
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 264
    .line 265
    .line 266
    invoke-virtual {p0}, Lpki;->ad()Landroid/content/Context;

    .line 267
    .line 268
    .line 269
    move-result-object v0

    .line 270
    invoke-static {v0}, Lriw;->e(Landroid/content/Context;)V

    .line 271
    .line 272
    .line 273
    sget-object v0, Lpmd;->a:Lqpc;

    .line 274
    .line 275
    invoke-static {v0}, Lqpg;->g(Lqpc;)Z

    .line 276
    .line 277
    .line 278
    invoke-static {}, Lskh;->a()Z

    .line 279
    .line 280
    .line 281
    move-result v0

    .line 282
    new-instance v1, Lefj;

    .line 283
    .line 284
    const/16 v2, 0xc

    .line 285
    .line 286
    invoke-direct {v1, p0, v0, v2}, Lefj;-><init>(Ljava/lang/Object;ZI)V

    .line 287
    .line 288
    .line 289
    const/4 v2, 0x3

    .line 290
    new-array v2, v2, [Lqpc;

    .line 291
    .line 292
    sget-object v3, Lskh;->a:Lqpc;

    .line 293
    .line 294
    aput-object v3, v2, v6

    .line 295
    .line 296
    sget-object v3, Lpiq;->b:Lqpc;

    .line 297
    .line 298
    aput-object v3, v2, v10

    .line 299
    .line 300
    sget-object v3, Lnfk;->b:Lnfj;

    .line 301
    .line 302
    aput-object v3, v2, v9

    .line 303
    .line 304
    invoke-static {v1, v2}, Lqpg;->b(Ljava/lang/Runnable;[Lqpc;)Lqpd;

    .line 305
    .line 306
    .line 307
    move-result-object v1

    .line 308
    iput-object v1, p0, Lpki;->H:Lqpd;

    .line 309
    .line 310
    sget-object v2, Lnqi;->a:Lnqi;

    .line 311
    .line 312
    invoke-virtual {v1, v2}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 313
    .line 314
    .line 315
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 316
    .line 317
    .line 318
    move-result-wide v1

    .line 319
    sub-long/2addr v1, v4

    .line 320
    sget v3, Lqht;->a:I

    .line 321
    .line 322
    sget-object v3, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 323
    .line 324
    invoke-virtual {v3}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 325
    .line 326
    .line 327
    move-result-object v7

    .line 328
    check-cast v7, Lqhw;

    .line 329
    .line 330
    sget-object v8, Lpjt;->a:Lpjt;

    .line 331
    .line 332
    invoke-interface {v7, v8, v1, v2}, Lqhw;->p(Lqif;J)V

    .line 333
    .line 334
    .line 335
    invoke-virtual {v3}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 336
    .line 337
    .line 338
    move-result-object v3

    .line 339
    check-cast v3, Lqhw;

    .line 340
    .line 341
    if-eqz v0, :cond_4

    .line 342
    .line 343
    sget-object v0, Lpjs;->b:Lpjs;

    .line 344
    .line 345
    goto :goto_1

    .line 346
    :cond_4
    sget-object v0, Lpjs;->a:Lpjs;

    .line 347
    .line 348
    :goto_1
    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 349
    .line 350
    .line 351
    move-result-object v4

    .line 352
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 353
    .line 354
    .line 355
    move-result-object v1

    .line 356
    new-array v2, v9, [Ljava/lang/Object;

    .line 357
    .line 358
    aput-object v4, v2, v6

    .line 359
    .line 360
    aput-object v1, v2, v10

    .line 361
    .line 362
    invoke-interface {v3, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 363
    .line 364
    .line 365
    iget-object v0, p0, Lpki;->al:Lpkj;

    .line 366
    .line 367
    invoke-virtual {p0}, Lpki;->getWindow()Landroid/app/Dialog;

    .line 368
    .line 369
    .line 370
    move-result-object p0

    .line 371
    invoke-virtual {p0}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    .line 372
    .line 373
    .line 374
    move-result-object p0

    .line 375
    sget-object v1, Lpkj;->a:Lomh;

    .line 376
    .line 377
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 378
    .line 379
    .line 380
    move-result-object v1

    .line 381
    check-cast v1, Ljava/lang/Boolean;

    .line 382
    .line 383
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 384
    .line 385
    .line 386
    move-result v1

    .line 387
    if-eqz v1, :cond_5

    .line 388
    .line 389
    iput-object p0, v0, Lpkj;->c:Landroid/view/Window;

    .line 390
    .line 391
    const-string p0, "MonitorJankNotification.instrument->NotificationCenter.notify"

    .line 392
    .line 393
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 394
    .line 395
    .line 396
    move-result-object v1

    .line 397
    new-instance v2, Lpne;

    .line 398
    .line 399
    const-string v3, "GoogleInputMethodService"

    .line 400
    .line 401
    new-instance v4, Lusg;

    .line 402
    .line 403
    invoke-direct {v4, v3}, Lusg;-><init>(Ljava/lang/String;)V

    .line 404
    .line 405
    .line 406
    invoke-direct {v2, v9, v4, v0}, Lpne;-><init>(ILusg;Luyv;)V

    .line 407
    .line 408
    .line 409
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 410
    .line 411
    .line 412
    :try_start_3
    invoke-virtual {v1, v2}, Lqpm;->k(Lqph;)Z
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 413
    .line 414
    .line 415
    :try_start_4
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 416
    .line 417
    .line 418
    sget-object p0, Lcda;->ON_CREATE:Lcda;

    .line 419
    .line 420
    invoke-virtual {v0, p0}, Lpkj;->a(Lcda;)V

    .line 421
    .line 422
    .line 423
    goto :goto_2

    .line 424
    :catchall_0
    move-exception p0

    .line 425
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 426
    .line 427
    .line 428
    throw p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 429
    :cond_5
    :goto_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 430
    .line 431
    .line 432
    return-void

    .line 433
    :catchall_1
    move-exception p0

    .line 434
    :try_start_5
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 435
    .line 436
    .line 437
    throw p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 438
    :catchall_2
    move-exception p0

    .line 439
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 440
    .line 441
    .line 442
    throw p0
.end method

.method public final onCreateCandidatesView()Landroid/view/View;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public onCreateInlineSuggestionsRequest(Landroid/os/Bundle;)Landroid/view/inputmethod/InlineSuggestionsRequest;
    .locals 0

    .line 1
    iget-object p1, p0, Lpki;->P:Lpkv;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpki;->T()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-virtual {p1, p0}, Lpkv;->e(Landroid/content/Context;)Landroid/view/inputmethod/InlineSuggestionsRequest;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public final onCreateInputMethodInterface()Landroid/inputmethodservice/AbstractInputMethodService$AbstractInputMethodImpl;
    .locals 1

    .line 1
    new-instance v0, Lpkh;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Lpkh;-><init>(Lpki;)V

    .line 4
    .line 5
    .line 6
    return-object v0
.end method

.method public final onCreateInputView()Landroid/view/View;
    .locals 10

    .line 1
    const-string v0, "onCreateInputView()"

    .line 2
    .line 3
    const-string v1, "GoogleInputMethodService.onCreateInputView"

    .line 4
    .line 5
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const-string v1, "GoogleInputMethodService.java"

    .line 9
    .line 10
    :try_start_0
    sget-object v2, Lpki;->d:Lxhg;

    .line 11
    .line 12
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    check-cast v2, Lxhd;

    .line 17
    .line 18
    const-string v3, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 19
    .line 20
    const-string v4, "onCreateInputView"

    .line 21
    .line 22
    const/16 v5, 0x639

    .line 23
    .line 24
    invoke-interface {v2, v3, v4, v5, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    check-cast v1, Lxhd;

    .line 29
    .line 30
    invoke-interface {v1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    iget-boolean v1, p0, Lpki;->E:Z

    .line 34
    .line 35
    if-eqz v1, :cond_0

    .line 36
    .line 37
    iget-object v0, p0, Lpki;->k:Lcom/google/android/libraries/inputmethod/inputview/InputView;

    .line 38
    .line 39
    if-nez v0, :cond_1

    .line 40
    .line 41
    new-instance v0, Landroid/widget/FrameLayout;

    .line 42
    .line 43
    invoke-direct {v0, p0}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 44
    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_0
    sget-object v1, Lpki;->e:Locc;

    .line 48
    .line 49
    invoke-virtual {v1, v0}, Locc;->a(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 53
    .line 54
    .line 55
    move-result-wide v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 56
    const/4 v2, 0x1

    .line 57
    const/4 v3, 0x0

    .line 58
    const/4 v4, 0x2

    .line 59
    :try_start_1
    invoke-virtual {p0}, Lpki;->f()Landroid/view/View;

    .line 60
    .line 61
    .line 62
    move-result-object v5

    .line 63
    invoke-virtual {p0, v5}, Lpki;->t(Landroid/view/View;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 64
    .line 65
    .line 66
    :try_start_2
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 67
    .line 68
    .line 69
    move-result-wide v6

    .line 70
    sub-long/2addr v6, v0

    .line 71
    sget p0, Lqht;->a:I

    .line 72
    .line 73
    sget-object p0, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 74
    .line 75
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object v8

    .line 79
    check-cast v8, Lqhw;

    .line 80
    .line 81
    sget-object v9, Lpjt;->b:Lpjt;

    .line 82
    .line 83
    invoke-interface {v8, v9, v6, v7}, Lqhw;->p(Lqif;J)V

    .line 84
    .line 85
    .line 86
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    check-cast p0, Lqhw;

    .line 91
    .line 92
    sget-object v8, Lpjs;->c:Lpjs;

    .line 93
    .line 94
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 99
    .line 100
    .line 101
    move-result-object v1

    .line 102
    new-array v4, v4, [Ljava/lang/Object;

    .line 103
    .line 104
    aput-object v0, v4, v3

    .line 105
    .line 106
    aput-object v1, v4, v2

    .line 107
    .line 108
    invoke-interface {p0, v8, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 109
    .line 110
    .line 111
    move-object v0, v5

    .line 112
    :cond_1
    :goto_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 113
    .line 114
    .line 115
    return-object v0

    .line 116
    :catchall_0
    move-exception p0

    .line 117
    :try_start_3
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 118
    .line 119
    .line 120
    move-result-wide v5

    .line 121
    sub-long/2addr v5, v0

    .line 122
    sget v7, Lqht;->a:I

    .line 123
    .line 124
    sget-object v7, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 125
    .line 126
    invoke-virtual {v7}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    move-result-object v8

    .line 130
    check-cast v8, Lqhw;

    .line 131
    .line 132
    sget-object v9, Lpjt;->b:Lpjt;

    .line 133
    .line 134
    invoke-interface {v8, v9, v5, v6}, Lqhw;->p(Lqif;J)V

    .line 135
    .line 136
    .line 137
    invoke-virtual {v7}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 138
    .line 139
    .line 140
    move-result-object v7

    .line 141
    check-cast v7, Lqhw;

    .line 142
    .line 143
    sget-object v8, Lpjs;->c:Lpjs;

    .line 144
    .line 145
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 150
    .line 151
    .line 152
    move-result-object v1

    .line 153
    new-array v4, v4, [Ljava/lang/Object;

    .line 154
    .line 155
    aput-object v0, v4, v3

    .line 156
    .line 157
    aput-object v1, v4, v2

    .line 158
    .line 159
    invoke-interface {v7, v8, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 160
    .line 161
    .line 162
    throw p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 163
    :catchall_1
    move-exception p0

    .line 164
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 165
    .line 166
    .line 167
    throw p0
.end method

.method public final onCurrentInputMethodSubtypeChanged(Landroid/view/inputmethod/InputMethodSubtype;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lphh;->a(Landroid/view/inputmethod/InputMethodSubtype;)V

    .line 2
    .line 3
    .line 4
    invoke-super {p0, p1}, Landroid/inputmethodservice/InputMethodService;->onCurrentInputMethodSubtypeChanged(Landroid/view/inputmethod/InputMethodSubtype;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final onDestroy()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lpki;->aH()V

    .line 2
    .line 3
    .line 4
    invoke-super {p0}, Landroid/inputmethodservice/InputMethodService;->onDestroy()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final onDisplayCompletions([Landroid/view/inputmethod/CompletionInfo;)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lpki;->ah()Lpea;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lpea;->s:Lpdy;

    .line 8
    .line 9
    sget-object v1, Lpdy;->b:Lpdy;

    .line 10
    .line 11
    if-ne v0, v1, :cond_0

    .line 12
    .line 13
    iget-object v0, p0, Lpea;->h:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 14
    .line 15
    iget-boolean v0, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->p:Z

    .line 16
    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    invoke-virtual {p0}, Lpea;->c()Lozy;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-interface {p0, p1}, Lozy;->fO([Landroid/view/inputmethod/CompletionInfo;)V

    .line 24
    .line 25
    .line 26
    :cond_0
    return-void
.end method

.method public final onEvaluateFullscreenMode()Z
    .locals 1

    .line 1
    :try_start_0
    invoke-super {p0}, Landroid/inputmethodservice/InputMethodService;->onEvaluateFullscreenMode()Z

    .line 2
    .line 3
    .line 4
    move-result v0
    :try_end_0
    .catch Ljava/lang/NullPointerException; {:try_start_0 .. :try_end_0} :catch_0

    .line 5
    goto :goto_0

    .line 6
    :catch_0
    const/4 v0, 0x1

    .line 7
    :goto_0
    invoke-virtual {p0, v0}, Lpki;->M(Z)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    sget-object v0, Lpmd;->d:Lqpc;

    .line 14
    .line 15
    invoke-static {v0}, Lqpg;->g(Lqpc;)Z

    .line 16
    .line 17
    .line 18
    goto :goto_1

    .line 19
    :cond_0
    sget-object v0, Lpmd;->d:Lqpc;

    .line 20
    .line 21
    invoke-static {v0}, Lqpg;->h(Lqpc;)Z

    .line 22
    .line 23
    .line 24
    :goto_1
    return p0
.end method

.method public onEvaluateInputViewShown()Z
    .locals 9

    .line 1
    invoke-super {p0}, Landroid/inputmethodservice/InputMethodService;->onEvaluateInputViewShown()Z

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lpki;->aD()Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    invoke-virtual {p0}, Lpki;->U()Landroid/view/inputmethod/EditorInfo;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    const/4 v2, 0x0

    .line 13
    const/4 v3, 0x1

    .line 14
    if-nez v0, :cond_0

    .line 15
    .line 16
    invoke-virtual {p0}, Lpki;->J()Z

    .line 17
    .line 18
    .line 19
    move-result v4

    .line 20
    if-nez v4, :cond_0

    .line 21
    .line 22
    sget-object v4, Lpki;->d:Lxhg;

    .line 23
    .line 24
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object v4

    .line 28
    check-cast v4, Lxhd;

    .line 29
    .line 30
    const/16 v5, 0x997

    .line 31
    .line 32
    const-string v6, "GoogleInputMethodService.java"

    .line 33
    .line 34
    const-string v7, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 35
    .line 36
    const-string v8, "onEvaluateInputViewShown"

    .line 37
    .line 38
    invoke-interface {v4, v7, v8, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 39
    .line 40
    .line 41
    move-result-object v4

    .line 42
    check-cast v4, Lxhd;

    .line 43
    .line 44
    const-string v5, "Not showing keyboard because handling dummy ic is disallowed in the current app."

    .line 45
    .line 46
    invoke-interface {v4, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    move v4, v2

    .line 50
    goto :goto_0

    .line 51
    :cond_0
    move v4, v3

    .line 52
    :goto_0
    xor-int/lit8 v5, v4, 0x1

    .line 53
    .line 54
    iput-boolean v5, p0, Lpki;->ae:Z

    .line 55
    .line 56
    sget p0, Lqht;->a:I

    .line 57
    .line 58
    sget-object p0, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 59
    .line 60
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    check-cast p0, Lqhw;

    .line 65
    .line 66
    sget-object v5, Lpjs;->s:Lpjs;

    .line 67
    .line 68
    invoke-static {v4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 69
    .line 70
    .line 71
    move-result-object v6

    .line 72
    const/4 v7, 0x3

    .line 73
    new-array v7, v7, [Ljava/lang/Object;

    .line 74
    .line 75
    aput-object v6, v7, v3

    .line 76
    .line 77
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    aput-object v1, v7, v2

    .line 82
    .line 83
    const/4 v1, 0x2

    .line 84
    aput-object v0, v7, v1

    .line 85
    .line 86
    invoke-interface {p0, v5, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 87
    .line 88
    .line 89
    return v4
.end method

.method public final onFinishInput()V
    .locals 6

    .line 1
    iget-boolean v0, p0, Lpki;->E:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Lpki;->d:Lxhg;

    .line 6
    .line 7
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lxhd;

    .line 12
    .line 13
    const/16 v1, 0x9e2

    .line 14
    .line 15
    const-string v2, "GoogleInputMethodService.java"

    .line 16
    .line 17
    const-string v3, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 18
    .line 19
    const-string v4, "onFinishInput"

    .line 20
    .line 21
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    check-cast v0, Lxhd;

    .line 26
    .line 27
    invoke-interface {v0}, Lxhd;->r()V

    .line 28
    .line 29
    .line 30
    sget-object v0, Lpki;->e:Locc;

    .line 31
    .line 32
    const-string v1, "onFinishInput()"

    .line 33
    .line 34
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {p0}, Lpki;->aD()Z

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    invoke-virtual {p0, v0}, Lpki;->s(Z)V

    .line 42
    .line 43
    .line 44
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    new-instance v2, Lpmh;

    .line 49
    .line 50
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 51
    .line 52
    .line 53
    const/4 v3, 0x3

    .line 54
    iput v3, v2, Lpmh;->a:I

    .line 55
    .line 56
    const/4 v3, 0x1

    .line 57
    iput-boolean v3, v2, Lpmh;->e:Z

    .line 58
    .line 59
    new-instance v4, Lpmj;

    .line 60
    .line 61
    invoke-direct {v4, v2}, Lpmj;-><init>(Lpmh;)V

    .line 62
    .line 63
    .line 64
    const-string v2, "InputSessionNotification.inputFinished->NotificationCenter.notify"

    .line 65
    .line 66
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    :try_start_0
    invoke-virtual {v1, v4}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 70
    .line 71
    .line 72
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 73
    .line 74
    .line 75
    sget v1, Lqht;->a:I

    .line 76
    .line 77
    sget-object v1, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 78
    .line 79
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object v2

    .line 83
    check-cast v2, Lqhw;

    .line 84
    .line 85
    sget-object v4, Lpjs;->h:Lpjs;

    .line 86
    .line 87
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    new-array v3, v3, [Ljava/lang/Object;

    .line 92
    .line 93
    const/4 v5, 0x0

    .line 94
    aput-object v0, v3, v5

    .line 95
    .line 96
    invoke-interface {v2, v4, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    check-cast v0, Lqhw;

    .line 104
    .line 105
    sget-object v2, Lqis;->a:Lqis;

    .line 106
    .line 107
    invoke-interface {v0, v2}, Lqhw;->j(Lqid;)V

    .line 108
    .line 109
    .line 110
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    check-cast v0, Lqhw;

    .line 115
    .line 116
    invoke-interface {v0, v5}, Lqhw;->r(Z)V

    .line 117
    .line 118
    .line 119
    iget-object p0, p0, Lpki;->al:Lpkj;

    .line 120
    .line 121
    sget-object v0, Lcda;->ON_STOP:Lcda;

    .line 122
    .line 123
    invoke-virtual {p0, v0}, Lpkj;->a(Lcda;)V

    .line 124
    .line 125
    .line 126
    :cond_0
    return-void

    .line 127
    :catchall_0
    move-exception p0

    .line 128
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 129
    .line 130
    .line 131
    throw p0
.end method

.method public final onFinishInputView(Z)V
    .locals 11

    .line 1
    const-string v0, "INPUT_VIEW"

    .line 2
    .line 3
    iget v1, p0, Lpki;->ah:I

    .line 4
    .line 5
    invoke-static {v0, v1}, Lrxk;->c(Ljava/lang/String;I)V

    .line 6
    .line 7
    .line 8
    iget-boolean v0, p0, Lpki;->E:Z

    .line 9
    .line 10
    if-nez v0, :cond_5

    .line 11
    .line 12
    sget-object v0, Lpki;->d:Lxhg;

    .line 13
    .line 14
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    check-cast v0, Lxhd;

    .line 19
    .line 20
    const/16 v1, 0x776

    .line 21
    .line 22
    const-string v2, "GoogleInputMethodService.java"

    .line 23
    .line 24
    const-string v3, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 25
    .line 26
    const-string v4, "onFinishInputView"

    .line 27
    .line 28
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    check-cast v0, Lxhd;

    .line 33
    .line 34
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    const-string v2, "onFinishInputView(%b)"

    .line 39
    .line 40
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    sget-object v0, Lpki;->e:Locc;

    .line 44
    .line 45
    invoke-virtual {v0, v2, v1}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 46
    .line 47
    .line 48
    invoke-virtual {p0}, Lpki;->aD()Z

    .line 49
    .line 50
    .line 51
    move-result v0

    .line 52
    const/4 v1, 0x0

    .line 53
    if-nez v0, :cond_0

    .line 54
    .line 55
    invoke-virtual {p0}, Lpki;->J()Z

    .line 56
    .line 57
    .line 58
    move-result v2

    .line 59
    if-nez v2, :cond_0

    .line 60
    .line 61
    iget-boolean v2, p0, Lpki;->o:Z

    .line 62
    .line 63
    if-nez v2, :cond_0

    .line 64
    .line 65
    iput-boolean v1, p0, Lpki;->s:Z

    .line 66
    .line 67
    return-void

    .line 68
    :cond_0
    iput-boolean v1, p0, Lpki;->s:Z

    .line 69
    .line 70
    iget-object v2, p0, Lpki;->W:Lpmf;

    .line 71
    .line 72
    invoke-virtual {p0}, Lpki;->getCurrentInputEditorInfo()Landroid/view/inputmethod/EditorInfo;

    .line 73
    .line 74
    .line 75
    move-result-object v3

    .line 76
    invoke-direct {p0}, Lpki;->aG()Lpgo;

    .line 77
    .line 78
    .line 79
    move-result-object v4

    .line 80
    iput-boolean v1, v2, Lpmf;->f:Z

    .line 81
    .line 82
    invoke-virtual {v2, v3, v4, v1}, Lpmf;->a(Landroid/view/inputmethod/EditorInfo;Lpgo;Z)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {p0}, Lpki;->R()V

    .line 86
    .line 87
    .line 88
    invoke-virtual {p0}, Lpki;->U()Landroid/view/inputmethod/EditorInfo;

    .line 89
    .line 90
    .line 91
    move-result-object v2

    .line 92
    invoke-virtual {p0}, Lpki;->I()Z

    .line 93
    .line 94
    .line 95
    move-result v3

    .line 96
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 97
    .line 98
    .line 99
    move-result-object v4

    .line 100
    new-instance v5, Lpmh;

    .line 101
    .line 102
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 103
    .line 104
    .line 105
    const/4 v6, 0x2

    .line 106
    iput v6, v5, Lpmh;->a:I

    .line 107
    .line 108
    iput-object v2, v5, Lpmh;->b:Landroid/view/inputmethod/EditorInfo;

    .line 109
    .line 110
    iput-boolean p1, v5, Lpmh;->e:Z

    .line 111
    .line 112
    iput-boolean v3, v5, Lpmh;->f:Z

    .line 113
    .line 114
    iput-boolean v0, v5, Lpmh;->g:Z

    .line 115
    .line 116
    new-instance p1, Lpmj;

    .line 117
    .line 118
    invoke-direct {p1, v5}, Lpmj;-><init>(Lpmh;)V

    .line 119
    .line 120
    .line 121
    const-string v0, "InputSessionNotification.inputViewFinished->NotificationCenter.notify"

    .line 122
    .line 123
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 124
    .line 125
    .line 126
    :try_start_0
    invoke-virtual {v4, p1}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 127
    .line 128
    .line 129
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 130
    .line 131
    .line 132
    const/4 p1, 0x0

    .line 133
    const/4 v0, 0x1

    .line 134
    invoke-direct {p0, p1, v1, v0}, Lpki;->aJ(Lpfs;ZZ)V

    .line 135
    .line 136
    .line 137
    sget p1, Lqht;->a:I

    .line 138
    .line 139
    sget-object p1, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 140
    .line 141
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    move-result-object v2

    .line 145
    check-cast v2, Lqhw;

    .line 146
    .line 147
    iget-object v3, p0, Lpki;->W:Lpmf;

    .line 148
    .line 149
    sget-object v4, Lpjs;->f:Lpjs;

    .line 150
    .line 151
    sget-object v5, Lxtk;->a:Lxtk;

    .line 152
    .line 153
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 154
    .line 155
    .line 156
    move-result-object v5

    .line 157
    iget-boolean v7, v3, Lpmf;->a:Z

    .line 158
    .line 159
    const/4 v8, 0x3

    .line 160
    if-eq v0, v7, :cond_1

    .line 161
    .line 162
    move v7, v6

    .line 163
    goto :goto_0

    .line 164
    :cond_1
    move v7, v8

    .line 165
    :goto_0
    invoke-virtual {v5}, Laawz;->O()V

    .line 166
    .line 167
    .line 168
    iget-object v9, v5, Laawz;->b:Laaxe;

    .line 169
    .line 170
    check-cast v9, Lxtk;

    .line 171
    .line 172
    add-int/lit8 v7, v7, -0x1

    .line 173
    .line 174
    iput v7, v9, Lxtk;->c:I

    .line 175
    .line 176
    iget v7, v9, Lxtk;->b:I

    .line 177
    .line 178
    or-int/2addr v7, v0

    .line 179
    iput v7, v9, Lxtk;->b:I

    .line 180
    .line 181
    iget-boolean v7, v3, Lpmf;->b:Z

    .line 182
    .line 183
    if-eq v0, v7, :cond_2

    .line 184
    .line 185
    move v7, v6

    .line 186
    goto :goto_1

    .line 187
    :cond_2
    move v7, v8

    .line 188
    :goto_1
    invoke-virtual {v5}, Laawz;->O()V

    .line 189
    .line 190
    .line 191
    iget-object v9, v5, Laawz;->b:Laaxe;

    .line 192
    .line 193
    check-cast v9, Lxtk;

    .line 194
    .line 195
    add-int/lit8 v7, v7, -0x1

    .line 196
    .line 197
    iput v7, v9, Lxtk;->d:I

    .line 198
    .line 199
    iget v7, v9, Lxtk;->b:I

    .line 200
    .line 201
    or-int/2addr v7, v6

    .line 202
    iput v7, v9, Lxtk;->b:I

    .line 203
    .line 204
    iget-boolean v7, v3, Lpmf;->c:Z

    .line 205
    .line 206
    if-ne v0, v7, :cond_3

    .line 207
    .line 208
    move v6, v8

    .line 209
    :cond_3
    invoke-virtual {v5}, Laawz;->O()V

    .line 210
    .line 211
    .line 212
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 213
    .line 214
    check-cast v7, Lxtk;

    .line 215
    .line 216
    add-int/lit8 v6, v6, -0x1

    .line 217
    .line 218
    iput v6, v7, Lxtk;->e:I

    .line 219
    .line 220
    iget v6, v7, Lxtk;->b:I

    .line 221
    .line 222
    or-int/lit8 v6, v6, 0x4

    .line 223
    .line 224
    iput v6, v7, Lxtk;->b:I

    .line 225
    .line 226
    iget v6, v3, Lpmf;->d:I

    .line 227
    .line 228
    int-to-long v6, v6

    .line 229
    invoke-virtual {v5}, Laawz;->O()V

    .line 230
    .line 231
    .line 232
    iget-object v9, v5, Laawz;->b:Laaxe;

    .line 233
    .line 234
    check-cast v9, Lxtk;

    .line 235
    .line 236
    iget v10, v9, Lxtk;->b:I

    .line 237
    .line 238
    or-int/lit8 v10, v10, 0x8

    .line 239
    .line 240
    iput v10, v9, Lxtk;->b:I

    .line 241
    .line 242
    iput-wide v6, v9, Lxtk;->f:J

    .line 243
    .line 244
    iget v6, v3, Lpmf;->e:I

    .line 245
    .line 246
    int-to-long v6, v6

    .line 247
    invoke-virtual {v5}, Laawz;->O()V

    .line 248
    .line 249
    .line 250
    iget-object v9, v5, Laawz;->b:Laaxe;

    .line 251
    .line 252
    check-cast v9, Lxtk;

    .line 253
    .line 254
    iget v10, v9, Lxtk;->b:I

    .line 255
    .line 256
    or-int/lit8 v10, v10, 0x10

    .line 257
    .line 258
    iput v10, v9, Lxtk;->b:I

    .line 259
    .line 260
    iput-wide v6, v9, Lxtk;->g:J

    .line 261
    .line 262
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 263
    .line 264
    .line 265
    move-result-object v5

    .line 266
    check-cast v5, Lxtk;

    .line 267
    .line 268
    new-array v0, v0, [Ljava/lang/Object;

    .line 269
    .line 270
    aput-object v5, v0, v1

    .line 271
    .line 272
    invoke-interface {v2, v4, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 273
    .line 274
    .line 275
    invoke-virtual {v3}, Lpmf;->c()V

    .line 276
    .line 277
    .line 278
    iget-object v0, p0, Lpki;->aj:Lnqh;

    .line 279
    .line 280
    iget-boolean v2, v0, Lnqh;->a:Z

    .line 281
    .line 282
    if-eqz v2, :cond_4

    .line 283
    .line 284
    iget v2, v0, Lnqh;->b:I

    .line 285
    .line 286
    invoke-static {v2}, Landroid/os/Process;->setThreadPriority(I)V

    .line 287
    .line 288
    .line 289
    iput-boolean v1, v0, Lnqh;->a:Z

    .line 290
    .line 291
    :cond_4
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 292
    .line 293
    .line 294
    move-result-object v0

    .line 295
    check-cast v0, Lqhw;

    .line 296
    .line 297
    sget-object v2, Lqis;->b:Lqis;

    .line 298
    .line 299
    invoke-interface {v0, v2}, Lqhw;->j(Lqid;)V

    .line 300
    .line 301
    .line 302
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 303
    .line 304
    .line 305
    move-result-object p1

    .line 306
    check-cast p1, Lqhw;

    .line 307
    .line 308
    invoke-interface {p1, v1}, Lqhw;->r(Z)V

    .line 309
    .line 310
    .line 311
    sget-object p1, Lpmm;->a:Lqpc;

    .line 312
    .line 313
    invoke-static {p1}, Lqpg;->h(Lqpc;)Z

    .line 314
    .line 315
    .line 316
    sget-object p1, Lpmm;->b:Lqpc;

    .line 317
    .line 318
    invoke-static {p1}, Lqpg;->h(Lqpc;)Z

    .line 319
    .line 320
    .line 321
    iget-object p0, p0, Lpki;->al:Lpkj;

    .line 322
    .line 323
    sget-object p1, Lcda;->ON_PAUSE:Lcda;

    .line 324
    .line 325
    invoke-virtual {p0, p1}, Lpkj;->a(Lcda;)V

    .line 326
    .line 327
    .line 328
    sget-object p0, Lpkj;->b:Lusg;

    .line 329
    .line 330
    invoke-static {v8, p0}, Lpne;->a(ILusg;)V

    .line 331
    .line 332
    .line 333
    :cond_5
    return-void

    .line 334
    :catchall_0
    move-exception p0

    .line 335
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 336
    .line 337
    .line 338
    throw p0
.end method

.method public final onGenericMotionEvent(Landroid/view/MotionEvent;)Z
    .locals 1

    .line 1
    iget-object v0, p0, Lpki;->I:Lokm;

    .line 2
    .line 3
    invoke-interface {v0}, Lokm;->A()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-super {p0, p1}, Landroid/inputmethodservice/InputMethodService;->onGenericMotionEvent(Landroid/view/MotionEvent;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    :goto_0
    return p0
.end method

.method public final onInlineSuggestionsResponse(Landroid/view/inputmethod/InlineSuggestionsResponse;)Z
    .locals 3

    .line 1
    sget-object v0, Lpki;->e:Locc;

    .line 2
    .line 3
    invoke-static {p1}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InlineSuggestionsResponse;)Ljava/util/List;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    const-string v2, "onInlineSuggestionsResponse(suggestionsSize = %d)"

    .line 16
    .line 17
    invoke-virtual {v0, v2, v1}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    iget-object v0, p0, Lpki;->P:Lpkv;

    .line 21
    .line 22
    invoke-virtual {p0}, Lpki;->T()Landroid/content/Context;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    invoke-virtual {v0, p0, p1}, Lpkv;->z(Landroid/content/Context;Landroid/view/inputmethod/InlineSuggestionsResponse;)Z

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    return p0
.end method

.method public onKeyDown(ILandroid/view/KeyEvent;)Z
    .locals 5

    .line 1
    iget-boolean v0, p0, Lpki;->E:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_b

    .line 5
    .line 6
    iget-object v0, p0, Lpki;->W:Lpmf;

    .line 7
    .line 8
    invoke-virtual {v0, p2}, Lpmf;->b(Landroid/view/KeyEvent;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lpki;->R:Lpkm;

    .line 12
    .line 13
    if-eqz v0, :cond_a

    .line 14
    .line 15
    invoke-virtual {p2}, Landroid/view/KeyEvent;->getDeviceId()I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    invoke-static {p0}, Lpgy;->e(I)Z

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    const/4 p1, 0x1

    .line 24
    if-eqz p0, :cond_2

    .line 25
    .line 26
    invoke-static {p2}, Lpkm;->b(Landroid/view/KeyEvent;)Z

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    if-eqz p0, :cond_0

    .line 31
    .line 32
    iget-object p0, v0, Lpkm;->g:Lsqe;

    .line 33
    .line 34
    invoke-virtual {p0, p2}, Lsqe;->d(Landroid/view/KeyEvent;)Z

    .line 35
    .line 36
    .line 37
    move-result p0

    .line 38
    if-nez p0, :cond_9

    .line 39
    .line 40
    invoke-virtual {v0, p2}, Lpkm;->c(Landroid/view/KeyEvent;)Z

    .line 41
    .line 42
    .line 43
    move-result p0

    .line 44
    if-eqz p0, :cond_b

    .line 45
    .line 46
    goto/16 :goto_0

    .line 47
    .line 48
    :cond_0
    invoke-virtual {p2}, Landroid/view/KeyEvent;->isSystem()Z

    .line 49
    .line 50
    .line 51
    move-result p0

    .line 52
    if-nez p0, :cond_1

    .line 53
    .line 54
    iget-boolean p0, v0, Lpkm;->b:Z

    .line 55
    .line 56
    if-eqz p0, :cond_1

    .line 57
    .line 58
    iget-object p0, v0, Lpkm;->a:Lpfg;

    .line 59
    .line 60
    invoke-interface {p0, p2}, Lpfg;->D(Landroid/view/KeyEvent;)V

    .line 61
    .line 62
    .line 63
    goto/16 :goto_1

    .line 64
    .line 65
    :cond_1
    iget-object p0, v0, Lpkm;->g:Lsqe;

    .line 66
    .line 67
    invoke-virtual {p0, p2}, Lsqe;->d(Landroid/view/KeyEvent;)Z

    .line 68
    .line 69
    .line 70
    move-result v1

    .line 71
    return v1

    .line 72
    :cond_2
    invoke-static {p2}, Lpkm;->b(Landroid/view/KeyEvent;)Z

    .line 73
    .line 74
    .line 75
    move-result p0

    .line 76
    if-eqz p0, :cond_3

    .line 77
    .line 78
    iget-object p0, v0, Lpkm;->g:Lsqe;

    .line 79
    .line 80
    invoke-virtual {p0, p2}, Lsqe;->d(Landroid/view/KeyEvent;)Z

    .line 81
    .line 82
    .line 83
    move-result p0

    .line 84
    if-nez p0, :cond_9

    .line 85
    .line 86
    invoke-virtual {v0, p2}, Lpkm;->c(Landroid/view/KeyEvent;)Z

    .line 87
    .line 88
    .line 89
    move-result p0

    .line 90
    if-eqz p0, :cond_b

    .line 91
    .line 92
    goto/16 :goto_0

    .line 93
    .line 94
    :cond_3
    iget-boolean p0, v0, Lpkm;->c:Z

    .line 95
    .line 96
    if-eqz p0, :cond_4

    .line 97
    .line 98
    iget-object p0, v0, Lpkm;->f:Ljava/util/ArrayList;

    .line 99
    .line 100
    invoke-virtual {p0, p2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 101
    .line 102
    .line 103
    goto/16 :goto_1

    .line 104
    .line 105
    :cond_4
    iget-object p0, v0, Lpkm;->g:Lsqe;

    .line 106
    .line 107
    invoke-virtual {p0, p2}, Lsqe;->c(Landroid/view/KeyEvent;)Z

    .line 108
    .line 109
    .line 110
    move-result v2

    .line 111
    if-nez v2, :cond_9

    .line 112
    .line 113
    invoke-virtual {p2}, Landroid/view/KeyEvent;->getKeyCode()I

    .line 114
    .line 115
    .line 116
    move-result v2

    .line 117
    sget-object v3, Lqfa;->a:Lqez;

    .line 118
    .line 119
    invoke-static {p2}, Lqez;->c(Landroid/view/KeyEvent;)I

    .line 120
    .line 121
    .line 122
    move-result v3

    .line 123
    if-nez v3, :cond_5

    .line 124
    .line 125
    invoke-static {v2}, Landroid/view/KeyEvent;->isModifierKey(I)Z

    .line 126
    .line 127
    .line 128
    move-result v3

    .line 129
    if-nez v3, :cond_5

    .line 130
    .line 131
    invoke-virtual {p2}, Landroid/view/KeyEvent;->getMetaState()I

    .line 132
    .line 133
    .line 134
    move-result v3

    .line 135
    invoke-static {}, Landroid/view/KeyEvent;->getModifierMetaStateMask()I

    .line 136
    .line 137
    .line 138
    move-result v4

    .line 139
    and-int/2addr v3, v4

    .line 140
    if-nez v3, :cond_5

    .line 141
    .line 142
    iget-object v3, v0, Lpkm;->e:Lpkw;

    .line 143
    .line 144
    invoke-virtual {v3, p2}, Lpkw;->c(Landroid/view/KeyEvent;)Z

    .line 145
    .line 146
    .line 147
    move-result v3

    .line 148
    if-eqz v3, :cond_6

    .line 149
    .line 150
    :cond_5
    const/16 v3, 0x42

    .line 151
    .line 152
    if-eq v2, v3, :cond_6

    .line 153
    .line 154
    const/16 v3, 0xa0

    .line 155
    .line 156
    if-eq v2, v3, :cond_6

    .line 157
    .line 158
    iget-object v2, p0, Lsqe;->a:Ljava/lang/Object;

    .line 159
    .line 160
    check-cast v2, Lpki;

    .line 161
    .line 162
    iget-boolean v3, v2, Lpki;->o:Z

    .line 163
    .line 164
    if-nez v3, :cond_6

    .line 165
    .line 166
    invoke-virtual {v2}, Lpki;->aD()Z

    .line 167
    .line 168
    .line 169
    move-result v3

    .line 170
    if-eqz v3, :cond_6

    .line 171
    .line 172
    invoke-virtual {v2}, Lpki;->dA()Landroid/view/inputmethod/EditorInfo;

    .line 173
    .line 174
    .line 175
    move-result-object v3

    .line 176
    sget-object v4, Lodi;->a:Landroid/view/inputmethod/EditorInfo;

    .line 177
    .line 178
    if-eqz v3, :cond_6

    .line 179
    .line 180
    iget v3, v3, Landroid/view/inputmethod/EditorInfo;->inputType:I

    .line 181
    .line 182
    and-int/lit8 v3, v3, 0xf

    .line 183
    .line 184
    if-eqz v3, :cond_6

    .line 185
    .line 186
    invoke-virtual {v2, v1, v1}, Lpki;->ar(ZZ)V

    .line 187
    .line 188
    .line 189
    iput-boolean p1, v0, Lpkm;->c:Z

    .line 190
    .line 191
    iget-object p0, v0, Lpkm;->f:Ljava/util/ArrayList;

    .line 192
    .line 193
    invoke-virtual {p0}, Ljava/util/ArrayList;->clear()V

    .line 194
    .line 195
    .line 196
    invoke-virtual {p0, p2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 197
    .line 198
    .line 199
    goto :goto_1

    .line 200
    :cond_6
    invoke-static {p2}, Lpkm;->a(Landroid/view/KeyEvent;)Z

    .line 201
    .line 202
    .line 203
    move-result v2

    .line 204
    if-nez v2, :cond_7

    .line 205
    .line 206
    iget-boolean v2, v0, Lpkm;->b:Z

    .line 207
    .line 208
    if-eqz v2, :cond_7

    .line 209
    .line 210
    iget-object p0, v0, Lpkm;->a:Lpfg;

    .line 211
    .line 212
    invoke-interface {p0, p2}, Lpfg;->D(Landroid/view/KeyEvent;)V

    .line 213
    .line 214
    .line 215
    goto :goto_1

    .line 216
    :cond_7
    invoke-virtual {p0, p2}, Lsqe;->d(Landroid/view/KeyEvent;)Z

    .line 217
    .line 218
    .line 219
    move-result v2

    .line 220
    if-eqz v2, :cond_8

    .line 221
    .line 222
    :goto_0
    goto :goto_1

    .line 223
    :cond_8
    invoke-static {p2}, Lpkm;->a(Landroid/view/KeyEvent;)Z

    .line 224
    .line 225
    .line 226
    move-result v2

    .line 227
    if-nez v2, :cond_b

    .line 228
    .line 229
    invoke-virtual {p0}, Lsqe;->f()Z

    .line 230
    .line 231
    .line 232
    move-result p0

    .line 233
    if-eqz p0, :cond_b

    .line 234
    .line 235
    iget-boolean p0, v0, Lpkm;->d:Z

    .line 236
    .line 237
    if-eqz p0, :cond_b

    .line 238
    .line 239
    iget-object p0, v0, Lpkm;->a:Lpfg;

    .line 240
    .line 241
    invoke-interface {p0, p2}, Lpfg;->D(Landroid/view/KeyEvent;)V

    .line 242
    .line 243
    .line 244
    :cond_9
    :goto_1
    move v1, p1

    .line 245
    goto :goto_2

    .line 246
    :cond_a
    invoke-super {p0, p1, p2}, Landroid/inputmethodservice/InputMethodService;->onKeyDown(ILandroid/view/KeyEvent;)Z

    .line 247
    .line 248
    .line 249
    move-result v1

    .line 250
    :cond_b
    :goto_2
    return v1
.end method

.method public final onKeyLongPress(ILandroid/view/KeyEvent;)Z
    .locals 1

    .line 1
    iget-object v0, p0, Lpki;->W:Lpmf;

    .line 2
    .line 3
    invoke-virtual {v0, p2}, Lpmf;->b(Landroid/view/KeyEvent;)V

    .line 4
    .line 5
    .line 6
    invoke-super {p0, p1, p2}, Landroid/inputmethodservice/InputMethodService;->onKeyLongPress(ILandroid/view/KeyEvent;)Z

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    return p0
.end method

.method public final onKeyMultiple(IILandroid/view/KeyEvent;)Z
    .locals 1

    .line 1
    iget-object v0, p0, Lpki;->W:Lpmf;

    .line 2
    .line 3
    invoke-virtual {v0, p3}, Lpmf;->b(Landroid/view/KeyEvent;)V

    .line 4
    .line 5
    .line 6
    invoke-super {p0, p1, p2, p3}, Landroid/inputmethodservice/InputMethodService;->onKeyMultiple(IILandroid/view/KeyEvent;)Z

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    return p0
.end method

.method public onKeyUp(ILandroid/view/KeyEvent;)Z
    .locals 3

    .line 1
    iget-object v0, p0, Lpki;->W:Lpmf;

    .line 2
    .line 3
    invoke-virtual {v0, p2}, Lpmf;->b(Landroid/view/KeyEvent;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lpki;->R:Lpkm;

    .line 7
    .line 8
    if-eqz v0, :cond_7

    .line 9
    .line 10
    invoke-virtual {p2}, Landroid/view/KeyEvent;->getDeviceId()I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    invoke-static {p0}, Lpgy;->e(I)Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    const/4 p1, 0x1

    .line 19
    if-eqz p0, :cond_2

    .line 20
    .line 21
    invoke-static {p2}, Lpkm;->b(Landroid/view/KeyEvent;)Z

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    if-eqz p0, :cond_0

    .line 26
    .line 27
    iget-object p0, v0, Lpkm;->g:Lsqe;

    .line 28
    .line 29
    invoke-virtual {p0, p2}, Lsqe;->e(Landroid/view/KeyEvent;)Z

    .line 30
    .line 31
    .line 32
    move-result p1

    .line 33
    goto :goto_0

    .line 34
    :cond_0
    invoke-virtual {p2}, Landroid/view/KeyEvent;->isSystem()Z

    .line 35
    .line 36
    .line 37
    move-result p0

    .line 38
    if-nez p0, :cond_1

    .line 39
    .line 40
    iget-boolean p0, v0, Lpkm;->b:Z

    .line 41
    .line 42
    if-eqz p0, :cond_1

    .line 43
    .line 44
    iget-object p0, v0, Lpkm;->a:Lpfg;

    .line 45
    .line 46
    invoke-interface {p0, p2}, Lpfg;->D(Landroid/view/KeyEvent;)V

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_1
    iget-object p0, v0, Lpkm;->g:Lsqe;

    .line 51
    .line 52
    invoke-virtual {p0, p2}, Lsqe;->e(Landroid/view/KeyEvent;)Z

    .line 53
    .line 54
    .line 55
    move-result p1

    .line 56
    goto :goto_0

    .line 57
    :cond_2
    invoke-static {p2}, Lpkm;->b(Landroid/view/KeyEvent;)Z

    .line 58
    .line 59
    .line 60
    move-result p0

    .line 61
    if-eqz p0, :cond_3

    .line 62
    .line 63
    iget-object p0, v0, Lpkm;->g:Lsqe;

    .line 64
    .line 65
    invoke-virtual {p0, p2}, Lsqe;->e(Landroid/view/KeyEvent;)Z

    .line 66
    .line 67
    .line 68
    move-result p1

    .line 69
    goto :goto_0

    .line 70
    :cond_3
    iget-boolean p0, v0, Lpkm;->c:Z

    .line 71
    .line 72
    if-eqz p0, :cond_4

    .line 73
    .line 74
    iget-object p0, v0, Lpkm;->f:Ljava/util/ArrayList;

    .line 75
    .line 76
    invoke-virtual {p0, p2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 77
    .line 78
    .line 79
    goto :goto_0

    .line 80
    :cond_4
    iget-object p0, v0, Lpkm;->g:Lsqe;

    .line 81
    .line 82
    invoke-virtual {p0, p2}, Lsqe;->c(Landroid/view/KeyEvent;)Z

    .line 83
    .line 84
    .line 85
    move-result v1

    .line 86
    if-nez v1, :cond_8

    .line 87
    .line 88
    invoke-static {p2}, Lpkm;->a(Landroid/view/KeyEvent;)Z

    .line 89
    .line 90
    .line 91
    move-result v1

    .line 92
    if-nez v1, :cond_5

    .line 93
    .line 94
    iget-boolean v1, v0, Lpkm;->b:Z

    .line 95
    .line 96
    if-eqz v1, :cond_5

    .line 97
    .line 98
    iget-object p0, v0, Lpkm;->a:Lpfg;

    .line 99
    .line 100
    invoke-interface {p0, p2}, Lpfg;->D(Landroid/view/KeyEvent;)V

    .line 101
    .line 102
    .line 103
    goto :goto_0

    .line 104
    :cond_5
    invoke-virtual {p0, p2}, Lsqe;->e(Landroid/view/KeyEvent;)Z

    .line 105
    .line 106
    .line 107
    move-result v1

    .line 108
    if-nez v1, :cond_8

    .line 109
    .line 110
    invoke-static {p2}, Lpkm;->a(Landroid/view/KeyEvent;)Z

    .line 111
    .line 112
    .line 113
    move-result v1

    .line 114
    const/4 v2, 0x0

    .line 115
    if-nez v1, :cond_6

    .line 116
    .line 117
    invoke-virtual {p0}, Lsqe;->f()Z

    .line 118
    .line 119
    .line 120
    move-result p0

    .line 121
    if-eqz p0, :cond_6

    .line 122
    .line 123
    iget-boolean p0, v0, Lpkm;->d:Z

    .line 124
    .line 125
    if-eqz p0, :cond_6

    .line 126
    .line 127
    iget-object p0, v0, Lpkm;->a:Lpfg;

    .line 128
    .line 129
    invoke-interface {p0, p2}, Lpfg;->D(Landroid/view/KeyEvent;)V

    .line 130
    .line 131
    .line 132
    goto :goto_0

    .line 133
    :cond_6
    move p1, v2

    .line 134
    goto :goto_0

    .line 135
    :cond_7
    invoke-super {p0, p1, p2}, Landroid/inputmethodservice/InputMethodService;->onKeyUp(ILandroid/view/KeyEvent;)Z

    .line 136
    .line 137
    .line 138
    move-result p1

    .line 139
    :cond_8
    :goto_0
    return p1
.end method

.method public onShowInputRequested(IZ)Z
    .locals 2

    .line 1
    invoke-super {p0, p1, p2}, Landroid/inputmethodservice/InputMethodService;->onShowInputRequested(IZ)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    invoke-static {p2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 10
    .line 11
    .line 12
    move-result-object p2

    .line 13
    sget-object v0, Lpki;->e:Locc;

    .line 14
    .line 15
    const-string v1, "onShowInputRequested(%d, %b)"

    .line 16
    .line 17
    invoke-virtual {v0, v1, p1, p2}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    const/4 v0, 0x2

    .line 21
    new-array v0, v0, [Ljava/lang/Object;

    .line 22
    .line 23
    const/4 v1, 0x0

    .line 24
    aput-object p1, v0, v1

    .line 25
    .line 26
    const/4 p1, 0x1

    .line 27
    aput-object p2, v0, p1

    .line 28
    .line 29
    sget p1, Lqht;->a:I

    .line 30
    .line 31
    sget-object p1, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 32
    .line 33
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    check-cast p1, Lqhw;

    .line 38
    .line 39
    sget-object p2, Lpjs;->m:Lpjs;

    .line 40
    .line 41
    invoke-interface {p1, p2, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    return p0
.end method

.method public final onStartInput(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move/from16 v2, p2

    .line 6
    .line 7
    const-string v3, "onStartInput(EditorInfo{%s}, %b)"

    .line 8
    .line 9
    const-string v4, "onStartInput"

    .line 10
    .line 11
    const-string v5, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 12
    .line 13
    const-string v6, "GoogleInputMethodService.onStartInput"

    .line 14
    .line 15
    invoke-static {v6}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    const-string v6, "GoogleInputMethodService.java"

    .line 19
    .line 20
    :try_start_0
    invoke-static {v1}, Lodi;->m(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object v7

    .line 24
    sget-object v8, Lpki;->d:Lxhg;

    .line 25
    .line 26
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object v9

    .line 30
    check-cast v9, Lxhd;

    .line 31
    .line 32
    const/16 v10, 0x67a

    .line 33
    .line 34
    invoke-interface {v9, v5, v4, v10, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object v9

    .line 38
    check-cast v9, Lxhd;

    .line 39
    .line 40
    invoke-interface {v9, v3, v7, v2}, Lxhd;->J(Ljava/lang/String;Ljava/lang/Object;Z)V

    .line 41
    .line 42
    .line 43
    sget-object v9, Lpki;->e:Locc;

    .line 44
    .line 45
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 46
    .line 47
    .line 48
    move-result-object v10

    .line 49
    invoke-virtual {v9, v3, v7, v10}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    sget-object v3, Lpki;->a:Locc;

    .line 53
    .line 54
    const-string v9, "StartInput: %s, restart=%s"

    .line 55
    .line 56
    invoke-virtual {v3, v9, v7, v10}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    iget-boolean v3, v0, Lpki;->E:Z

    .line 60
    .line 61
    if-eqz v3, :cond_0

    .line 62
    .line 63
    invoke-virtual {v8}, Lxgw;->d()Lxhu;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    check-cast v0, Lxhd;

    .line 68
    .line 69
    const/16 v1, 0x67e

    .line 70
    .line 71
    invoke-interface {v0, v5, v4, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    check-cast v0, Lxhd;

    .line 76
    .line 77
    const-string v1, "destroyed"

    .line 78
    .line 79
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    goto/16 :goto_3

    .line 83
    .line 84
    :cond_0
    invoke-virtual {v0}, Lpki;->aD()Z

    .line 85
    .line 86
    .line 87
    move-result v3

    .line 88
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 89
    .line 90
    .line 91
    move-result-wide v9

    .line 92
    invoke-virtual {v0}, Lpki;->I()Z

    .line 93
    .line 94
    .line 95
    move-result v7

    .line 96
    sget v11, Lqht;->a:I

    .line 97
    .line 98
    sget-object v11, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 99
    .line 100
    invoke-virtual {v11}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v12

    .line 104
    check-cast v12, Lqhw;

    .line 105
    .line 106
    invoke-interface {v12, v7}, Lqhw;->r(Z)V

    .line 107
    .line 108
    .line 109
    invoke-virtual {v11}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    move-result-object v11

    .line 113
    check-cast v11, Lqhw;

    .line 114
    .line 115
    sget-object v12, Lqis;->a:Lqis;

    .line 116
    .line 117
    invoke-interface {v11, v12}, Lqhw;->h(Lqid;)V

    .line 118
    .line 119
    .line 120
    iget-object v11, v0, Lpki;->m:Lpiq;

    .line 121
    .line 122
    const-string v12, "InputMethodEntryManager.java"

    .line 123
    .line 124
    iget-object v13, v11, Lpiq;->m:Lqzm;

    .line 125
    .line 126
    const v14, 0x7f140a99

    .line 127
    .line 128
    .line 129
    const/4 v15, 0x0

    .line 130
    invoke-virtual {v13, v14, v15}, Lcgm;->x(IZ)Z

    .line 131
    .line 132
    .line 133
    move-result v16

    .line 134
    if-eqz v16, :cond_5

    .line 135
    .line 136
    const v14, 0x7f140a99

    .line 137
    .line 138
    .line 139
    invoke-virtual {v13, v14, v15}, Lcgm;->q(IZ)V

    .line 140
    .line 141
    .line 142
    iget-object v13, v11, Lpiq;->aa:Lrig;

    .line 143
    .line 144
    if-eqz v13, :cond_1

    .line 145
    .line 146
    iget-object v14, v13, Lrig;->b:Ljava/lang/Object;

    .line 147
    .line 148
    move/from16 v17, v15

    .line 149
    .line 150
    move-object v15, v14

    .line 151
    check-cast v15, [I

    .line 152
    .line 153
    array-length v15, v15

    .line 154
    if-eqz v15, :cond_2

    .line 155
    .line 156
    iget-object v13, v13, Lrig;->c:Ljava/lang/Object;

    .line 157
    .line 158
    check-cast v14, [I

    .line 159
    .line 160
    aget v14, v14, v17

    .line 161
    .line 162
    check-cast v13, Lwyx;

    .line 163
    .line 164
    invoke-virtual {v13, v14}, Lwyx;->get(I)Ljava/lang/Object;

    .line 165
    .line 166
    .line 167
    move-result-object v13

    .line 168
    check-cast v13, Lpho;

    .line 169
    .line 170
    goto :goto_0

    .line 171
    :cond_1
    move/from16 v17, v15

    .line 172
    .line 173
    :cond_2
    const/4 v13, 0x0

    .line 174
    :goto_0
    if-nez v13, :cond_3

    .line 175
    .line 176
    invoke-static {}, Lphn;->a()Lwyx;

    .line 177
    .line 178
    .line 179
    move-result-object v13

    .line 180
    invoke-interface {v13}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 181
    .line 182
    .line 183
    move-result-object v13

    .line 184
    const/4 v14, 0x0

    .line 185
    invoke-static {v13, v14}, Lwcs;->al(Ljava/util/Iterator;Ljava/lang/Object;)Ljava/lang/Object;

    .line 186
    .line 187
    .line 188
    move-result-object v13

    .line 189
    check-cast v13, Lpho;

    .line 190
    .line 191
    :cond_3
    if-eqz v13, :cond_4

    .line 192
    .line 193
    sget-object v12, Lpib;->a:Lpib;

    .line 194
    .line 195
    const/4 v14, 0x1

    .line 196
    const/4 v15, 0x0

    .line 197
    invoke-virtual {v11, v13, v12, v15, v14}, Lpiq;->Q(Lpho;Lpib;Ljava/lang/Runnable;Z)V

    .line 198
    .line 199
    .line 200
    goto :goto_1

    .line 201
    :cond_4
    sget-object v11, Lpiq;->a:Lxhg;

    .line 202
    .line 203
    invoke-virtual {v11}, Lxgw;->d()Lxhu;

    .line 204
    .line 205
    .line 206
    move-result-object v11

    .line 207
    check-cast v11, Lxhd;

    .line 208
    .line 209
    const-string v13, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 210
    .line 211
    const-string v14, "maybeResetToFirstInputMethodEntry"

    .line 212
    .line 213
    const/16 v15, 0x4dc

    .line 214
    .line 215
    invoke-interface {v11, v13, v14, v15, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 216
    .line 217
    .line 218
    move-result-object v11

    .line 219
    check-cast v11, Lxhd;

    .line 220
    .line 221
    const-string v12, "The first input method entry is null."

    .line 222
    .line 223
    invoke-interface {v11, v12}, Lxhd;->t(Ljava/lang/String;)V

    .line 224
    .line 225
    .line 226
    goto :goto_1

    .line 227
    :cond_5
    move/from16 v17, v15

    .line 228
    .line 229
    :goto_1
    invoke-super/range {p0 .. p2}, Landroid/inputmethodservice/InputMethodService;->onStartInput(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 230
    .line 231
    .line 232
    invoke-virtual {v0, v1, v2, v3}, Lpki;->w(Landroid/view/inputmethod/EditorInfo;ZZ)V

    .line 233
    .line 234
    .line 235
    iget-object v11, v0, Lpki;->x:Lpfw;

    .line 236
    .line 237
    iget-object v12, v0, Lpki;->t:Lpfw;

    .line 238
    .line 239
    invoke-static {v11, v12}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 240
    .line 241
    .line 242
    move-result v11

    .line 243
    if-eqz v11, :cond_6

    .line 244
    .line 245
    const/4 v14, 0x0

    .line 246
    goto :goto_2

    .line 247
    :cond_6
    iget-object v11, v0, Lpki;->x:Lpfw;

    .line 248
    .line 249
    invoke-virtual {v11}, Lpfw;->c()Landroid/view/inputmethod/EditorInfo;

    .line 250
    .line 251
    .line 252
    move-result-object v14

    .line 253
    :goto_2
    const-string v11, "InputSessionNotification.inputStarted->NotificationCenter.notify"

    .line 254
    .line 255
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 256
    .line 257
    .line 258
    move-result-object v12

    .line 259
    new-instance v13, Lpmh;

    .line 260
    .line 261
    invoke-direct {v13}, Ljava/lang/Object;-><init>()V

    .line 262
    .line 263
    .line 264
    move/from16 v15, v17

    .line 265
    .line 266
    iput v15, v13, Lpmh;->a:I

    .line 267
    .line 268
    iput-object v1, v13, Lpmh;->b:Landroid/view/inputmethod/EditorInfo;

    .line 269
    .line 270
    iput-object v14, v13, Lpmh;->c:Landroid/view/inputmethod/EditorInfo;

    .line 271
    .line 272
    iput-boolean v2, v13, Lpmh;->d:Z

    .line 273
    .line 274
    iput-boolean v7, v13, Lpmh;->f:Z

    .line 275
    .line 276
    iput-boolean v3, v13, Lpmh;->g:Z

    .line 277
    .line 278
    new-instance v1, Lpmj;

    .line 279
    .line 280
    invoke-direct {v1, v13}, Lpmj;-><init>(Lpmh;)V

    .line 281
    .line 282
    .line 283
    invoke-static {v11}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 284
    .line 285
    .line 286
    :try_start_1
    invoke-virtual {v12, v1}, Lqpm;->k(Lqph;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 287
    .line 288
    .line 289
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 290
    .line 291
    .line 292
    if-nez v2, :cond_7

    .line 293
    .line 294
    iget-object v1, v0, Lpki;->G:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 295
    .line 296
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 297
    .line 298
    .line 299
    move-result v1

    .line 300
    if-eqz v1, :cond_7

    .line 301
    .line 302
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 303
    .line 304
    .line 305
    move-result-object v1

    .line 306
    check-cast v1, Lxhd;

    .line 307
    .line 308
    const/16 v2, 0x697

    .line 309
    .line 310
    invoke-interface {v1, v5, v4, v2, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 311
    .line 312
    .line 313
    move-result-object v1

    .line 314
    check-cast v1, Lxhd;

    .line 315
    .line 316
    const-string v2, "Reset input view per cached request."

    .line 317
    .line 318
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 319
    .line 320
    .line 321
    invoke-virtual {v0}, Lpki;->as()V

    .line 322
    .line 323
    .line 324
    :cond_7
    iget-boolean v1, v0, Lpki;->ad:Z

    .line 325
    .line 326
    if-eqz v1, :cond_8

    .line 327
    .line 328
    const/4 v15, 0x0

    .line 329
    iput-boolean v15, v0, Lpki;->ad:Z

    .line 330
    .line 331
    if-eqz v3, :cond_8

    .line 332
    .line 333
    invoke-direct {v0, v15}, Lpki;->aI(Z)V

    .line 334
    .line 335
    .line 336
    :cond_8
    sget-object v1, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 337
    .line 338
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 339
    .line 340
    .line 341
    move-result-object v1

    .line 342
    check-cast v1, Lqhw;

    .line 343
    .line 344
    sget-object v2, Lpjs;->g:Lpjs;

    .line 345
    .line 346
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 347
    .line 348
    .line 349
    move-result-object v3

    .line 350
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 351
    .line 352
    .line 353
    move-result-object v4

    .line 354
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 355
    .line 356
    .line 357
    move-result-wide v5

    .line 358
    sub-long/2addr v5, v9

    .line 359
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 360
    .line 361
    .line 362
    move-result-object v5

    .line 363
    const/4 v6, 0x3

    .line 364
    new-array v6, v6, [Ljava/lang/Object;

    .line 365
    .line 366
    const/16 v17, 0x0

    .line 367
    .line 368
    aput-object v3, v6, v17

    .line 369
    .line 370
    const/16 v18, 0x1

    .line 371
    .line 372
    aput-object v4, v6, v18

    .line 373
    .line 374
    const/4 v3, 0x2

    .line 375
    aput-object v5, v6, v3

    .line 376
    .line 377
    invoke-interface {v1, v2, v6}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 378
    .line 379
    .line 380
    iget-object v0, v0, Lpki;->al:Lpkj;

    .line 381
    .line 382
    iget-object v1, v0, Lpkj;->c:Landroid/view/Window;

    .line 383
    .line 384
    if-eqz v1, :cond_9

    .line 385
    .line 386
    sget-object v1, Lcda;->ON_START:Lcda;

    .line 387
    .line 388
    invoke-virtual {v0, v1}, Lpkj;->a(Lcda;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 389
    .line 390
    .line 391
    :cond_9
    :goto_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 392
    .line 393
    .line 394
    return-void

    .line 395
    :catchall_0
    move-exception v0

    .line 396
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 397
    .line 398
    .line 399
    throw v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 400
    :catchall_1
    move-exception v0

    .line 401
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 402
    .line 403
    .line 404
    throw v0
.end method

.method public final onStartInputView(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move/from16 v2, p2

    .line 6
    .line 7
    const-string v3, "onStartInputView(EditorInfo{%s}, %b)"

    .line 8
    .line 9
    const-string v4, "onStartInputView"

    .line 10
    .line 11
    const-string v5, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 12
    .line 13
    const-string v6, "GoogleInputMethodService.onStartInputView"

    .line 14
    .line 15
    invoke-static {v6}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    const-string v6, "GoogleInputMethodService.java"

    .line 19
    .line 20
    const-string v7, "INPUT_VIEW"

    .line 21
    .line 22
    :try_start_0
    sget-object v8, Lrxk;->a:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 23
    .line 24
    invoke-virtual {v8}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndIncrement()I

    .line 25
    .line 26
    .line 27
    move-result v8

    .line 28
    invoke-static {v7, v8}, Lrxk;->b(Ljava/lang/String;I)V

    .line 29
    .line 30
    .line 31
    iput v8, v0, Lpki;->ah:I

    .line 32
    .line 33
    invoke-static {v1}, Lodi;->m(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v7

    .line 37
    sget-object v8, Lpki;->d:Lxhg;

    .line 38
    .line 39
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object v9

    .line 43
    check-cast v9, Lxhd;

    .line 44
    .line 45
    const/16 v10, 0x6d0

    .line 46
    .line 47
    invoke-interface {v9, v5, v4, v10, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object v9

    .line 51
    check-cast v9, Lxhd;

    .line 52
    .line 53
    invoke-interface {v9, v3, v7, v2}, Lxhd;->J(Ljava/lang/String;Ljava/lang/Object;Z)V

    .line 54
    .line 55
    .line 56
    sget-object v9, Lpki;->e:Locc;

    .line 57
    .line 58
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 59
    .line 60
    .line 61
    move-result-object v10

    .line 62
    invoke-virtual {v9, v3, v7, v10}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    iget-boolean v3, v0, Lpki;->E:Z

    .line 66
    .line 67
    if-eqz v3, :cond_0

    .line 68
    .line 69
    invoke-virtual {v8}, Lxgw;->d()Lxhu;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    check-cast v0, Lxhd;

    .line 74
    .line 75
    const/16 v1, 0x6d3

    .line 76
    .line 77
    invoke-interface {v0, v5, v4, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    check-cast v0, Lxhd;

    .line 82
    .line 83
    const-string v1, "destroyed"

    .line 84
    .line 85
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 86
    .line 87
    .line 88
    goto/16 :goto_4

    .line 89
    .line 90
    :cond_0
    iget-boolean v3, v0, Lpki;->o:Z

    .line 91
    .line 92
    const/4 v7, 0x0

    .line 93
    if-eqz v3, :cond_1

    .line 94
    .line 95
    iget-object v3, v0, Lpki;->i:Lpdu;

    .line 96
    .line 97
    invoke-interface {v3, v7}, Lpdu;->f(Z)V

    .line 98
    .line 99
    .line 100
    :cond_1
    invoke-virtual {v0}, Lpki;->aD()Z

    .line 101
    .line 102
    .line 103
    move-result v3

    .line 104
    invoke-virtual {v0, v1, v3}, Lpki;->P(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 105
    .line 106
    .line 107
    const/4 v9, 0x1

    .line 108
    if-nez v3, :cond_2

    .line 109
    .line 110
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 111
    .line 112
    .line 113
    move-result-object v11

    .line 114
    check-cast v11, Lxhd;

    .line 115
    .line 116
    const/16 v12, 0x6df

    .line 117
    .line 118
    invoke-interface {v11, v5, v4, v12, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 119
    .line 120
    .line 121
    move-result-object v11

    .line 122
    check-cast v11, Lxhd;

    .line 123
    .line 124
    const-string v12, "onStartInputView() : Dummy InputConnection bound"

    .line 125
    .line 126
    invoke-interface {v11, v12}, Lxhd;->t(Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    invoke-virtual {v0}, Lpki;->J()Z

    .line 130
    .line 131
    .line 132
    move-result v11

    .line 133
    if-nez v11, :cond_2

    .line 134
    .line 135
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 136
    .line 137
    .line 138
    move-result-object v1

    .line 139
    check-cast v1, Lxhd;

    .line 140
    .line 141
    const/16 v2, 0x6e3

    .line 142
    .line 143
    invoke-interface {v1, v5, v4, v2, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 144
    .line 145
    .line 146
    move-result-object v1

    .line 147
    check-cast v1, Lxhd;

    .line 148
    .line 149
    const-string v2, "Do not handle dummy InputConnection"

    .line 150
    .line 151
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 152
    .line 153
    .line 154
    invoke-virtual {v0, v7}, Lpki;->requestHideSelf(I)V

    .line 155
    .line 156
    .line 157
    sget v0, Lqht;->a:I

    .line 158
    .line 159
    sget-object v0, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 160
    .line 161
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 162
    .line 163
    .line 164
    move-result-object v0

    .line 165
    check-cast v0, Lqhw;

    .line 166
    .line 167
    sget-object v1, Lpjs;->k:Lpjs;

    .line 168
    .line 169
    new-array v2, v9, [Ljava/lang/Object;

    .line 170
    .line 171
    sget-object v3, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 172
    .line 173
    aput-object v3, v2, v7

    .line 174
    .line 175
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 176
    .line 177
    .line 178
    goto/16 :goto_4

    .line 179
    .line 180
    :cond_2
    iget-boolean v11, v0, Lpki;->ae:Z

    .line 181
    .line 182
    if-nez v11, :cond_3

    .line 183
    .line 184
    iget-object v11, v0, Lpki;->k:Lcom/google/android/libraries/inputmethod/inputview/InputView;

    .line 185
    .line 186
    if-eqz v11, :cond_4

    .line 187
    .line 188
    invoke-virtual {v11}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->getParent()Landroid/view/ViewParent;

    .line 189
    .line 190
    .line 191
    move-result-object v11

    .line 192
    instance-of v12, v11, Landroid/view/View;

    .line 193
    .line 194
    if-eqz v12, :cond_4

    .line 195
    .line 196
    check-cast v11, Landroid/view/View;

    .line 197
    .line 198
    invoke-virtual {v11}, Landroid/view/View;->getVisibility()I

    .line 199
    .line 200
    .line 201
    move-result v11

    .line 202
    if-eqz v11, :cond_4

    .line 203
    .line 204
    :cond_3
    iput-boolean v7, v0, Lpki;->ae:Z

    .line 205
    .line 206
    invoke-virtual {v0}, Lpki;->updateInputViewShown()V

    .line 207
    .line 208
    .line 209
    :cond_4
    iget-object v11, v0, Lpki;->W:Lpmf;

    .line 210
    .line 211
    invoke-direct {v0}, Lpki;->aG()Lpgo;

    .line 212
    .line 213
    .line 214
    move-result-object v12

    .line 215
    iget-boolean v13, v11, Lpmf;->f:Z

    .line 216
    .line 217
    if-eqz v13, :cond_5

    .line 218
    .line 219
    iget-object v13, v11, Lpmf;->g:Landroid/view/inputmethod/EditorInfo;

    .line 220
    .line 221
    invoke-virtual {v11, v13, v12, v9}, Lpmf;->a(Landroid/view/inputmethod/EditorInfo;Lpgo;Z)V

    .line 222
    .line 223
    .line 224
    :cond_5
    iput-boolean v9, v11, Lpmf;->f:Z

    .line 225
    .line 226
    if-nez v2, :cond_6

    .line 227
    .line 228
    invoke-virtual {v11}, Lpmf;->c()V

    .line 229
    .line 230
    .line 231
    :cond_6
    sget-object v12, Lpmm;->a:Lqpc;

    .line 232
    .line 233
    invoke-static {v1}, Lodi;->Q(Landroid/view/inputmethod/EditorInfo;)Z

    .line 234
    .line 235
    .line 236
    move-result v12

    .line 237
    if-eqz v12, :cond_7

    .line 238
    .line 239
    sget-object v12, Lpmm;->a:Lqpc;

    .line 240
    .line 241
    invoke-static {v12}, Lqpg;->h(Lqpc;)Z

    .line 242
    .line 243
    .line 244
    sget-object v12, Lpmm;->b:Lqpc;

    .line 245
    .line 246
    invoke-static {v12}, Lqpg;->g(Lqpc;)Z

    .line 247
    .line 248
    .line 249
    goto :goto_0

    .line 250
    :cond_7
    sget-object v12, Lpmm;->b:Lqpc;

    .line 251
    .line 252
    invoke-static {v12}, Lqpg;->h(Lqpc;)Z

    .line 253
    .line 254
    .line 255
    sget-object v12, Lpmm;->a:Lqpc;

    .line 256
    .line 257
    invoke-static {v12}, Lqpg;->g(Lqpc;)Z

    .line 258
    .line 259
    .line 260
    :goto_0
    invoke-virtual {v0}, Lpki;->I()Z

    .line 261
    .line 262
    .line 263
    move-result v12

    .line 264
    sget v13, Lqht;->a:I

    .line 265
    .line 266
    sget-object v13, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 267
    .line 268
    invoke-virtual {v13}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 269
    .line 270
    .line 271
    move-result-object v14

    .line 272
    check-cast v14, Lqhw;

    .line 273
    .line 274
    invoke-interface {v14, v12}, Lqhw;->r(Z)V

    .line 275
    .line 276
    .line 277
    invoke-virtual {v13}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 278
    .line 279
    .line 280
    move-result-object v14

    .line 281
    check-cast v14, Lqhw;

    .line 282
    .line 283
    sget-object v15, Lqis;->b:Lqis;

    .line 284
    .line 285
    invoke-interface {v14, v15}, Lqhw;->h(Lqid;)V

    .line 286
    .line 287
    .line 288
    invoke-virtual {v13}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 289
    .line 290
    .line 291
    move-result-object v14

    .line 292
    check-cast v14, Lqhw;

    .line 293
    .line 294
    sget-object v15, Lpjs;->d:Lpjs;

    .line 295
    .line 296
    move/from16 v16, v7

    .line 297
    .line 298
    invoke-virtual {v0}, Lpki;->ag()Landroid/content/res/Configuration;

    .line 299
    .line 300
    .line 301
    move-result-object v7

    .line 302
    iget v7, v7, Landroid/content/res/Configuration;->orientation:I

    .line 303
    .line 304
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 305
    .line 306
    .line 307
    move-result-object v7

    .line 308
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 309
    .line 310
    .line 311
    move-result-object v17

    .line 312
    sget-object v18, Lrjb;->b:Lqpc;

    .line 313
    .line 314
    invoke-static/range {v18 .. v18}, Lqpg;->f(Lqpc;)Z

    .line 315
    .line 316
    .line 317
    move-result v18

    .line 318
    invoke-static/range {v18 .. v18}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 319
    .line 320
    .line 321
    move-result-object v18

    .line 322
    move/from16 v19, v9

    .line 323
    .line 324
    const/4 v9, 0x5

    .line 325
    move-object/from16 v20, v7

    .line 326
    .line 327
    new-array v7, v9, [Ljava/lang/Object;

    .line 328
    .line 329
    aput-object v1, v7, v16

    .line 330
    .line 331
    aput-object v20, v7, v19

    .line 332
    .line 333
    move/from16 v20, v9

    .line 334
    .line 335
    const/4 v9, 0x2

    .line 336
    aput-object v10, v7, v9

    .line 337
    .line 338
    const/4 v10, 0x3

    .line 339
    aput-object v17, v7, v10

    .line 340
    .line 341
    const/4 v10, 0x4

    .line 342
    aput-object v18, v7, v10

    .line 343
    .line 344
    invoke-interface {v14, v15, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 345
    .line 346
    .line 347
    iget-object v7, v0, Lpki;->aj:Lnqh;

    .line 348
    .line 349
    invoke-static {}, Landroid/os/Process;->myTid()I

    .line 350
    .line 351
    .line 352
    move-result v10

    .line 353
    invoke-static {v10}, Landroid/os/Process;->getThreadPriority(I)I

    .line 354
    .line 355
    .line 356
    move-result v14

    .line 357
    const/16 v15, -0xa

    .line 358
    .line 359
    if-le v14, v15, :cond_8

    .line 360
    .line 361
    invoke-static {v10, v15}, Landroid/os/Process;->setThreadPriority(II)V

    .line 362
    .line 363
    .line 364
    iput v14, v7, Lnqh;->b:I

    .line 365
    .line 366
    move/from16 v10, v19

    .line 367
    .line 368
    iput-boolean v10, v7, Lnqh;->a:Z

    .line 369
    .line 370
    :cond_8
    sget-object v7, Lqju;->a:Lqju;

    .line 371
    .line 372
    invoke-static {v7}, Lqju;->c(Lqju;)V

    .line 373
    .line 374
    .line 375
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 376
    .line 377
    .line 378
    move-result-wide v14

    .line 379
    iget-object v7, v0, Lpki;->k:Lcom/google/android/libraries/inputmethod/inputview/InputView;

    .line 380
    .line 381
    if-nez v7, :cond_9

    .line 382
    .line 383
    invoke-virtual {v8}, Lxgw;->d()Lxhu;

    .line 384
    .line 385
    .line 386
    move-result-object v7

    .line 387
    check-cast v7, Lxhd;

    .line 388
    .line 389
    const/16 v8, 0x713

    .line 390
    .line 391
    invoke-interface {v7, v5, v4, v8, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 392
    .line 393
    .line 394
    move-result-object v4

    .line 395
    check-cast v4, Lxhd;

    .line 396
    .line 397
    const-string v5, "onStartInputView() : Called when inputView is null, recreate it."

    .line 398
    .line 399
    invoke-interface {v4, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 400
    .line 401
    .line 402
    invoke-virtual {v0}, Lpki;->onCreateInputView()Landroid/view/View;

    .line 403
    .line 404
    .line 405
    move-result-object v4

    .line 406
    invoke-virtual {v0, v4}, Lpki;->setInputView(Landroid/view/View;)V

    .line 407
    .line 408
    .line 409
    invoke-virtual {v13}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 410
    .line 411
    .line 412
    move-result-object v4

    .line 413
    check-cast v4, Lqhw;

    .line 414
    .line 415
    sget-object v5, Lpjs;->n:Lpjs;

    .line 416
    .line 417
    invoke-static/range {v20 .. v20}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 418
    .line 419
    .line 420
    move-result-object v6

    .line 421
    const/4 v10, 0x1

    .line 422
    new-array v7, v10, [Ljava/lang/Object;

    .line 423
    .line 424
    aput-object v6, v7, v16

    .line 425
    .line 426
    invoke-interface {v4, v5, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 427
    .line 428
    .line 429
    :cond_9
    invoke-super/range {p0 .. p2}, Landroid/inputmethodservice/InputMethodService;->onStartInputView(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 430
    .line 431
    .line 432
    invoke-virtual/range {p0 .. p2}, Lpki;->x(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 433
    .line 434
    .line 435
    iget-object v4, v0, Lpki;->x:Lpfw;

    .line 436
    .line 437
    iget-object v5, v0, Lpki;->t:Lpfw;

    .line 438
    .line 439
    invoke-static {v4, v5}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 440
    .line 441
    .line 442
    move-result v4

    .line 443
    if-eqz v4, :cond_a

    .line 444
    .line 445
    const/4 v4, 0x0

    .line 446
    invoke-static {v1, v4, v2, v12, v3}, Lpmj;->e(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;ZZZ)V

    .line 447
    .line 448
    .line 449
    goto :goto_1

    .line 450
    :cond_a
    iget-object v4, v0, Lpki;->x:Lpfw;

    .line 451
    .line 452
    invoke-virtual {v4}, Lpfw;->c()Landroid/view/inputmethod/EditorInfo;

    .line 453
    .line 454
    .line 455
    move-result-object v4

    .line 456
    if-eqz v4, :cond_b

    .line 457
    .line 458
    invoke-static {v1, v4, v2, v12, v3}, Lpmj;->e(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;ZZZ)V

    .line 459
    .line 460
    .line 461
    :cond_b
    :goto_1
    iget-object v2, v0, Lpki;->R:Lpkm;

    .line 462
    .line 463
    if-eqz v2, :cond_10

    .line 464
    .line 465
    invoke-virtual {v0}, Lpki;->U()Landroid/view/inputmethod/EditorInfo;

    .line 466
    .line 467
    .line 468
    move-result-object v3

    .line 469
    invoke-static {v3}, Lodi;->L(Landroid/view/inputmethod/EditorInfo;)Z

    .line 470
    .line 471
    .line 472
    move-result v3

    .line 473
    iput-boolean v3, v2, Lpkm;->d:Z

    .line 474
    .line 475
    iget-boolean v3, v2, Lpkm;->c:Z

    .line 476
    .line 477
    if-eqz v3, :cond_10

    .line 478
    .line 479
    move/from16 v3, v16

    .line 480
    .line 481
    iput-boolean v3, v2, Lpkm;->c:Z

    .line 482
    .line 483
    iget-object v3, v2, Lpkm;->f:Ljava/util/ArrayList;

    .line 484
    .line 485
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 486
    .line 487
    .line 488
    move-result v4

    .line 489
    const/4 v5, 0x0

    .line 490
    :goto_2
    if-ge v5, v4, :cond_f

    .line 491
    .line 492
    invoke-interface {v3, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 493
    .line 494
    .line 495
    move-result-object v6

    .line 496
    check-cast v6, Landroid/view/KeyEvent;

    .line 497
    .line 498
    iget-object v7, v2, Lpkm;->g:Lsqe;

    .line 499
    .line 500
    invoke-virtual {v7, v6}, Lsqe;->c(Landroid/view/KeyEvent;)Z

    .line 501
    .line 502
    .line 503
    move-result v8

    .line 504
    if-nez v8, :cond_e

    .line 505
    .line 506
    invoke-virtual {v6}, Landroid/view/KeyEvent;->getAction()I

    .line 507
    .line 508
    .line 509
    move-result v8

    .line 510
    if-nez v8, :cond_c

    .line 511
    .line 512
    invoke-virtual {v7, v6}, Lsqe;->d(Landroid/view/KeyEvent;)Z

    .line 513
    .line 514
    .line 515
    move-result v8

    .line 516
    if-nez v8, :cond_e

    .line 517
    .line 518
    :cond_c
    invoke-virtual {v6}, Landroid/view/KeyEvent;->getAction()I

    .line 519
    .line 520
    .line 521
    move-result v8

    .line 522
    const/4 v10, 0x1

    .line 523
    if-ne v8, v10, :cond_d

    .line 524
    .line 525
    invoke-virtual {v7, v6}, Lsqe;->e(Landroid/view/KeyEvent;)Z

    .line 526
    .line 527
    .line 528
    move-result v7

    .line 529
    if-nez v7, :cond_e

    .line 530
    .line 531
    :cond_d
    iget-object v7, v2, Lpkm;->a:Lpfg;

    .line 532
    .line 533
    invoke-interface {v7, v6}, Lpfg;->D(Landroid/view/KeyEvent;)V

    .line 534
    .line 535
    .line 536
    :cond_e
    add-int/lit8 v5, v5, 0x1

    .line 537
    .line 538
    goto :goto_2

    .line 539
    :cond_f
    invoke-virtual {v3}, Ljava/util/ArrayList;->clear()V

    .line 540
    .line 541
    .line 542
    :cond_10
    invoke-virtual {v13}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 543
    .line 544
    .line 545
    move-result-object v2

    .line 546
    check-cast v2, Lqhw;

    .line 547
    .line 548
    sget-object v3, Lpjs;->e:Lpjs;

    .line 549
    .line 550
    invoke-static {v14, v15}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 551
    .line 552
    .line 553
    move-result-object v4

    .line 554
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 555
    .line 556
    .line 557
    move-result-wide v5

    .line 558
    sub-long/2addr v5, v14

    .line 559
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 560
    .line 561
    .line 562
    move-result-object v5

    .line 563
    new-array v6, v9, [Ljava/lang/Object;

    .line 564
    .line 565
    const/16 v16, 0x0

    .line 566
    .line 567
    aput-object v4, v6, v16

    .line 568
    .line 569
    const/16 v19, 0x1

    .line 570
    .line 571
    aput-object v5, v6, v19

    .line 572
    .line 573
    invoke-interface {v2, v3, v6}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 574
    .line 575
    .line 576
    invoke-direct {v0}, Lpki;->aG()Lpgo;

    .line 577
    .line 578
    .line 579
    move-result-object v2

    .line 580
    iput-object v1, v11, Lpmf;->g:Landroid/view/inputmethod/EditorInfo;

    .line 581
    .line 582
    new-instance v3, Lpme;

    .line 583
    .line 584
    invoke-direct {v3, v1, v2}, Lpme;-><init>(Landroid/view/inputmethod/EditorInfo;Lpgo;)V

    .line 585
    .line 586
    .line 587
    iget-object v1, v11, Lpmf;->i:Ljava/util/List;

    .line 588
    .line 589
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 590
    .line 591
    .line 592
    move-result v2

    .line 593
    if-ne v2, v9, :cond_12

    .line 594
    .line 595
    const/4 v2, 0x0

    .line 596
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 597
    .line 598
    .line 599
    move-result-object v4

    .line 600
    check-cast v4, Lpme;

    .line 601
    .line 602
    const/4 v10, 0x1

    .line 603
    invoke-interface {v1, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 604
    .line 605
    .line 606
    move-result-object v1

    .line 607
    check-cast v1, Lpme;

    .line 608
    .line 609
    iget-object v2, v3, Lpme;->a:Landroid/view/inputmethod/EditorInfo;

    .line 610
    .line 611
    iget-object v5, v4, Lpme;->a:Landroid/view/inputmethod/EditorInfo;

    .line 612
    .line 613
    invoke-static {v2, v5, v10}, Lodi;->ag(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;Z)Z

    .line 614
    .line 615
    .line 616
    move-result v5

    .line 617
    if-eqz v5, :cond_12

    .line 618
    .line 619
    iget-object v5, v3, Lpme;->b:Lpgo;

    .line 620
    .line 621
    iget-object v4, v4, Lpme;->b:Lpgo;

    .line 622
    .line 623
    iget-object v6, v5, Lpgo;->b:Ljava/lang/CharSequence;

    .line 624
    .line 625
    iget-object v7, v4, Lpgo;->b:Ljava/lang/CharSequence;

    .line 626
    .line 627
    invoke-static {v6, v7}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 628
    .line 629
    .line 630
    move-result v6

    .line 631
    if-eqz v6, :cond_12

    .line 632
    .line 633
    iget-boolean v6, v5, Lpgo;->g:Z

    .line 634
    .line 635
    iget-boolean v7, v4, Lpgo;->g:Z

    .line 636
    .line 637
    if-ne v6, v7, :cond_12

    .line 638
    .line 639
    iget v5, v5, Lpgo;->e:I

    .line 640
    .line 641
    iget v4, v4, Lpgo;->e:I

    .line 642
    .line 643
    if-eq v5, v4, :cond_11

    .line 644
    .line 645
    const/4 v6, -0x1

    .line 646
    if-eq v5, v6, :cond_11

    .line 647
    .line 648
    if-ne v4, v6, :cond_12

    .line 649
    .line 650
    :cond_11
    iget-object v4, v1, Lpme;->a:Landroid/view/inputmethod/EditorInfo;

    .line 651
    .line 652
    const/4 v5, 0x0

    .line 653
    invoke-static {v2, v4, v5}, Lodi;->ag(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;Z)Z

    .line 654
    .line 655
    .line 656
    move-result v2

    .line 657
    if-eqz v2, :cond_12

    .line 658
    .line 659
    iget-object v1, v1, Lpme;->b:Lpgo;

    .line 660
    .line 661
    invoke-virtual {v1}, Lpgo;->q()Z

    .line 662
    .line 663
    .line 664
    move-result v1

    .line 665
    if-eqz v1, :cond_12

    .line 666
    .line 667
    const/4 v10, 0x1

    .line 668
    goto :goto_3

    .line 669
    :cond_12
    const/4 v10, 0x0

    .line 670
    :goto_3
    iget-object v1, v11, Lpmf;->h:Lqhw;

    .line 671
    .line 672
    sget-object v2, Lpmg;->b:Lpmg;

    .line 673
    .line 674
    invoke-static {v10}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 675
    .line 676
    .line 677
    move-result-object v4

    .line 678
    new-array v5, v9, [Ljava/lang/Object;

    .line 679
    .line 680
    const/16 v16, 0x0

    .line 681
    .line 682
    aput-object v3, v5, v16

    .line 683
    .line 684
    const/16 v19, 0x1

    .line 685
    .line 686
    aput-object v4, v5, v19

    .line 687
    .line 688
    invoke-interface {v1, v2, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 689
    .line 690
    .line 691
    iget-object v0, v0, Lpki;->al:Lpkj;

    .line 692
    .line 693
    sget-object v1, Lcda;->ON_RESUME:Lcda;

    .line 694
    .line 695
    invoke-virtual {v0, v1}, Lpkj;->a(Lcda;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 696
    .line 697
    .line 698
    :goto_4
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 699
    .line 700
    .line 701
    return-void

    .line 702
    :catchall_0
    move-exception v0

    .line 703
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 704
    .line 705
    .line 706
    throw v0
.end method

.method public final onUnbindInput()V
    .locals 3

    .line 1
    sget-object v0, Lpki;->e:Locc;

    .line 2
    .line 3
    const-string v1, "onUnbindInput()"

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-boolean v0, p0, Lpki;->E:Z

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    invoke-super {p0}, Landroid/inputmethodservice/InputMethodService;->onUnbindInput()V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0}, Lpki;->aj()Lpkk;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    new-instance v1, Lpjv;

    .line 24
    .line 25
    const/4 v2, 0x2

    .line 26
    invoke-direct {v1, v2, p0}, Lpjv;-><init>(ILpjg;)V

    .line 27
    .line 28
    .line 29
    const-string p0, "ServiceLifecycleNotification.notifyUnboundInput->NotificationCenter.notify"

    .line 30
    .line 31
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    :try_start_0
    invoke-virtual {v0, v1}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 35
    .line 36
    .line 37
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 38
    .line 39
    .line 40
    :cond_0
    return-void

    .line 41
    :catchall_0
    move-exception p0

    .line 42
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 43
    .line 44
    .line 45
    throw p0
.end method

.method public final onUpdateCursorAnchorInfo(Landroid/view/inputmethod/CursorAnchorInfo;)V
    .locals 1

    .line 1
    invoke-super {p0, p1}, Landroid/inputmethodservice/InputMethodService;->onUpdateCursorAnchorInfo(Landroid/view/inputmethod/CursorAnchorInfo;)V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lpki;->t:Lpfw;

    .line 5
    .line 6
    iget-object p0, p0, Lpki;->U:Lpjf;

    .line 7
    .line 8
    invoke-virtual {p0, p1, v0}, Lpjf;->k(Landroid/view/inputmethod/CursorAnchorInfo;Lpfw;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final onUpdateSelection(IIIIII)V
    .locals 1

    .line 1
    const-string v0, "GoogleInputMethodService.onUpdateSelection"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-boolean v0, p0, Lpki;->E:Z

    .line 7
    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    invoke-super/range {p0 .. p6}, Landroid/inputmethodservice/InputMethodService;->onUpdateSelection(IIIIII)V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lpki;->I:Lokm;

    .line 14
    .line 15
    invoke-interface {v0, p3, p4, p5, p6}, Lokm;->B(IIII)V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Lpki;->t:Lpfw;

    .line 19
    .line 20
    invoke-virtual/range {p0 .. p6}, Lpfw;->a(IIIIII)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 21
    .line 22
    .line 23
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 24
    .line 25
    .line 26
    return-void

    .line 27
    :catchall_0
    move-exception v0

    .line 28
    move-object p0, v0

    .line 29
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 30
    .line 31
    .line 32
    throw p0
.end method

.method public final onViewClicked(Z)V
    .locals 1

    .line 1
    iget-object v0, p0, Lpki;->I:Lokm;

    .line 2
    .line 3
    invoke-interface {v0}, Lokm;->C()V

    .line 4
    .line 5
    .line 6
    invoke-super {p0, p1}, Landroid/inputmethodservice/InputMethodService;->onViewClicked(Z)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final onWindowHidden()V
    .locals 5

    .line 1
    sget-object v0, Lpki;->d:Lxhg;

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
    const/16 v1, 0xa72

    .line 10
    .line 11
    const-string v2, "GoogleInputMethodService.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 14
    .line 15
    const-string v4, "onWindowHidden"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    invoke-interface {v0}, Lxhd;->r()V

    .line 24
    .line 25
    .line 26
    sget-object v0, Lpki;->e:Locc;

    .line 27
    .line 28
    const-string v1, "onWindowHidden()"

    .line 29
    .line 30
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    invoke-super {p0}, Landroid/inputmethodservice/InputMethodService;->onWindowHidden()V

    .line 34
    .line 35
    .line 36
    return-void
.end method

.method public final onWindowShown()V
    .locals 5

    .line 1
    sget-object v0, Lpki;->d:Lxhg;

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
    const/16 v1, 0xa7a

    .line 10
    .line 11
    const-string v2, "GoogleInputMethodService.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 14
    .line 15
    const-string v4, "onWindowShown"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    invoke-interface {v0}, Lxhd;->r()V

    .line 24
    .line 25
    .line 26
    sget-object v0, Lpki;->e:Locc;

    .line 27
    .line 28
    const-string v1, "onWindowShown()"

    .line 29
    .line 30
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    invoke-super {p0}, Landroid/inputmethodservice/InputMethodService;->onWindowShown()V

    .line 34
    .line 35
    .line 36
    return-void
.end method

.method protected p(Lpho;Z)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public synthetic q()V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method protected r()V
    .locals 9

    .line 1
    iget-object v0, p0, Lpki;->P:Lpkv;

    .line 2
    .line 3
    iget-object v0, v0, Lpkv;->a:Lpkt;

    .line 4
    .line 5
    invoke-virtual {v0}, Lpkt;->b()V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lpki;->Q:Lpku;

    .line 9
    .line 10
    iget-object v0, v0, Lpku;->a:Lpkt;

    .line 11
    .line 12
    invoke-virtual {v0}, Lpkt;->b()V

    .line 13
    .line 14
    .line 15
    iget-object v0, p0, Lpki;->ak:Lpky;

    .line 16
    .line 17
    iget-object v1, v0, Lpky;->a:Landroid/view/Window;

    .line 18
    .line 19
    const/4 v2, 0x0

    .line 20
    if-eqz v1, :cond_0

    .line 21
    .line 22
    invoke-virtual {v1}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    invoke-virtual {v1, v0}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v1, v2}, Landroid/view/View;->setOnApplyWindowInsetsListener(Landroid/view/View$OnApplyWindowInsetsListener;)V

    .line 30
    .line 31
    .line 32
    iput-object v2, v0, Lpky;->a:Landroid/view/Window;

    .line 33
    .line 34
    sget-object v1, Lobw;->b:Lobw;

    .line 35
    .line 36
    invoke-virtual {v1, v0}, Lobw;->c(Lobz;)V

    .line 37
    .line 38
    .line 39
    :cond_0
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    const-string v1, "WindowMetricsNotification.clear->NotificationCenter.clearNotification"

    .line 44
    .line 45
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    const-class v3, Ltsf;

    .line 49
    .line 50
    :try_start_0
    invoke-virtual {v0, v3}, Lqpm;->h(Ljava/lang/Class;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 51
    .line 52
    .line 53
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 54
    .line 55
    .line 56
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    const-class v1, Ltsh;

    .line 64
    .line 65
    :try_start_1
    invoke-virtual {v0, v1}, Lqpm;->h(Ljava/lang/Class;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 66
    .line 67
    .line 68
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 69
    .line 70
    .line 71
    const-string v0, "onDestroy"

    .line 72
    .line 73
    const/4 v1, 0x0

    .line 74
    invoke-virtual {p0, v0, v1}, Lpki;->al(Ljava/lang/String;Z)V

    .line 75
    .line 76
    .line 77
    iget-object v0, p0, Lpki;->i:Lpdu;

    .line 78
    .line 79
    invoke-interface {v0}, Lpdu;->d()V

    .line 80
    .line 81
    .line 82
    sget-object v0, Lpdu;->a:Lpdu;

    .line 83
    .line 84
    iput-object v0, p0, Lpki;->i:Lpdu;

    .line 85
    .line 86
    invoke-virtual {p0}, Lpki;->l()V

    .line 87
    .line 88
    .line 89
    invoke-virtual {p0, v1}, Lpki;->au(Z)V

    .line 90
    .line 91
    .line 92
    iget-object v0, p0, Lpki;->X:Lpks;

    .line 93
    .line 94
    iget-object v3, v0, Lpks;->j:[Lppc;

    .line 95
    .line 96
    invoke-static {v3, v2}, Ljava/util/Arrays;->fill([Ljava/lang/Object;Ljava/lang/Object;)V

    .line 97
    .line 98
    .line 99
    iget-object v3, v0, Lpks;->m:Landroid/view/Window;

    .line 100
    .line 101
    if-eqz v3, :cond_1

    .line 102
    .line 103
    invoke-virtual {v3}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    .line 104
    .line 105
    .line 106
    move-result-object v3

    .line 107
    invoke-virtual {v3}, Landroid/view/View;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 108
    .line 109
    .line 110
    move-result-object v3

    .line 111
    iget-object v0, v0, Lpks;->l:Landroid/view/ViewTreeObserver$OnPreDrawListener;

    .line 112
    .line 113
    invoke-virtual {v3, v0}, Landroid/view/ViewTreeObserver;->removeOnPreDrawListener(Landroid/view/ViewTreeObserver$OnPreDrawListener;)V

    .line 114
    .line 115
    .line 116
    :cond_1
    iget-object v0, p0, Lpki;->I:Lokm;

    .line 117
    .line 118
    invoke-interface {v0}, Lokm;->i()V

    .line 119
    .line 120
    .line 121
    sget-object v0, Lokm;->n:Lokm;

    .line 122
    .line 123
    iput-object v0, p0, Lpki;->I:Lokm;

    .line 124
    .line 125
    iget-object v0, p0, Lpki;->B:Lqyc;

    .line 126
    .line 127
    if-eqz v0, :cond_2

    .line 128
    .line 129
    iget-object v3, v0, Lqyc;->l:Ltsg;

    .line 130
    .line 131
    invoke-virtual {v3}, Ltsg;->f()V

    .line 132
    .line 133
    .line 134
    iget-object v3, v0, Lqyc;->m:Lbar;

    .line 135
    .line 136
    invoke-virtual {v3}, Lbar;->clear()V

    .line 137
    .line 138
    .line 139
    invoke-virtual {v0}, Lqyc;->M()V

    .line 140
    .line 141
    .line 142
    iput-object v2, p0, Lpki;->B:Lqyc;

    .line 143
    .line 144
    :cond_2
    iget-object v0, p0, Lpki;->m:Lpiq;

    .line 145
    .line 146
    invoke-virtual {v0, v2}, Lpiq;->ae(Landroid/os/IBinder;)V

    .line 147
    .line 148
    .line 149
    iget-object v0, p0, Lpki;->m:Lpiq;

    .line 150
    .line 151
    invoke-virtual {p0}, Lpki;->ad()Landroid/content/Context;

    .line 152
    .line 153
    .line 154
    move-result-object v3

    .line 155
    iget-object v0, v0, Lpiq;->x:Lnxw;

    .line 156
    .line 157
    iget-object v4, v0, Lnxw;->e:Lnxv;

    .line 158
    .line 159
    iget-object v4, v4, Lnxv;->a:Landroid/content/Context;

    .line 160
    .line 161
    if-eq v4, v3, :cond_3

    .line 162
    .line 163
    sget-object v4, Lnxw;->a:Lxhg;

    .line 164
    .line 165
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 166
    .line 167
    .line 168
    move-result-object v4

    .line 169
    check-cast v4, Lxhd;

    .line 170
    .line 171
    const-string v5, "com/google/android/libraries/inputmethod/context/KeyboardContextProvider"

    .line 172
    .line 173
    const-string v6, "clearBaseContextAndInvalidateKeyboardContextCache"

    .line 174
    .line 175
    const/16 v7, 0x5d

    .line 176
    .line 177
    const-string v8, "KeyboardContextProvider.java"

    .line 178
    .line 179
    invoke-interface {v4, v5, v6, v7, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 180
    .line 181
    .line 182
    move-result-object v4

    .line 183
    check-cast v4, Lxhd;

    .line 184
    .line 185
    iget-object v0, v0, Lnxw;->e:Lnxv;

    .line 186
    .line 187
    iget-object v0, v0, Lnxv;->a:Landroid/content/Context;

    .line 188
    .line 189
    const-string v5, "baseContext %s != %s"

    .line 190
    .line 191
    invoke-interface {v4, v5, v0, v3}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 192
    .line 193
    .line 194
    goto :goto_0

    .line 195
    :cond_3
    invoke-virtual {v0, v2}, Lnxw;->a(Landroid/content/Context;)V

    .line 196
    .line 197
    .line 198
    :goto_0
    iput-object v2, p0, Lpki;->ag:Landroid/content/Context;

    .line 199
    .line 200
    iput-object v2, p0, Lpki;->ac:Landroid/view/LayoutInflater;

    .line 201
    .line 202
    iput-object v2, p0, Lpki;->n:Lskr;

    .line 203
    .line 204
    iget-object v0, p0, Lpki;->t:Lpfw;

    .line 205
    .line 206
    iput-object v0, p0, Lpki;->x:Lpfw;

    .line 207
    .line 208
    iget-object v0, p0, Lpki;->v:Lpfw;

    .line 209
    .line 210
    invoke-virtual {v0, v2}, Lpfw;->n(Lpfs;)V

    .line 211
    .line 212
    .line 213
    iget-object v0, p0, Lpki;->R:Lpkm;

    .line 214
    .line 215
    if-eqz v0, :cond_4

    .line 216
    .line 217
    iget-object v0, v0, Lpkm;->e:Lpkw;

    .line 218
    .line 219
    iget-object v0, v0, Lpkw;->a:Lpkt;

    .line 220
    .line 221
    invoke-virtual {v0}, Lpkt;->b()V

    .line 222
    .line 223
    .line 224
    iput-object v2, p0, Lpki;->R:Lpkm;

    .line 225
    .line 226
    :cond_4
    sget-object v0, Lppr;->a:Lbar;

    .line 227
    .line 228
    monitor-enter v0

    .line 229
    :try_start_2
    new-instance v2, Ljava/util/ArrayList;

    .line 230
    .line 231
    iget v3, v0, Lbar;->d:I

    .line 232
    .line 233
    invoke-direct {v2, v3}, Ljava/util/ArrayList;-><init>(I)V

    .line 234
    .line 235
    .line 236
    move v3, v1

    .line 237
    :goto_1
    iget v4, v0, Lbar;->d:I

    .line 238
    .line 239
    if-ge v3, v4, :cond_6

    .line 240
    .line 241
    invoke-virtual {v0, v3}, Lbar;->g(I)Ljava/lang/Object;

    .line 242
    .line 243
    .line 244
    move-result-object v4

    .line 245
    check-cast v4, Lppr;

    .line 246
    .line 247
    if-eqz v4, :cond_5

    .line 248
    .line 249
    invoke-interface {v2, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 250
    .line 251
    .line 252
    :cond_5
    add-int/lit8 v3, v3, 0x1

    .line 253
    .line 254
    goto :goto_1

    .line 255
    :cond_6
    invoke-virtual {v0}, Lbar;->clear()V

    .line 256
    .line 257
    .line 258
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 259
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 260
    .line 261
    .line 262
    move-result v0

    .line 263
    :goto_2
    if-ge v1, v0, :cond_7

    .line 264
    .line 265
    invoke-interface {v2, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 266
    .line 267
    .line 268
    move-result-object v3

    .line 269
    check-cast v3, Lppr;

    .line 270
    .line 271
    invoke-virtual {v3}, Lppr;->close()V

    .line 272
    .line 273
    .line 274
    add-int/lit8 v1, v1, 0x1

    .line 275
    .line 276
    goto :goto_2

    .line 277
    :cond_7
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 278
    .line 279
    .line 280
    move-result-object v0

    .line 281
    const-string v1, "ComputeInsetsNotification.clear->NotificationCenter.clearNotification"

    .line 282
    .line 283
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 284
    .line 285
    .line 286
    const-class v1, Lplq;

    .line 287
    .line 288
    :try_start_3
    invoke-virtual {v0, v1}, Lqpm;->h(Ljava/lang/Class;)Z
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 289
    .line 290
    .line 291
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 292
    .line 293
    .line 294
    iget-object v0, p0, Lpki;->N:Lqpl;

    .line 295
    .line 296
    const-class v1, Lplv;

    .line 297
    .line 298
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 299
    .line 300
    .line 301
    move-result-object v2

    .line 302
    invoke-virtual {v2, v0, v1}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 303
    .line 304
    .line 305
    iget-object v0, p0, Lpki;->O:Lqpl;

    .line 306
    .line 307
    const-class v1, Lplu;

    .line 308
    .line 309
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 310
    .line 311
    .line 312
    move-result-object v2

    .line 313
    invoke-virtual {v2, v0, v1}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 314
    .line 315
    .line 316
    iget-object p0, p0, Lpki;->S:Lqco;

    .line 317
    .line 318
    invoke-virtual {p0}, Lqco;->e()V

    .line 319
    .line 320
    .line 321
    return-void

    .line 322
    :catchall_0
    move-exception p0

    .line 323
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 324
    .line 325
    .line 326
    throw p0

    .line 327
    :goto_3
    :try_start_4
    monitor-exit v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 328
    throw p0

    .line 329
    :catchall_1
    move-exception p0

    .line 330
    goto :goto_3

    .line 331
    :catchall_2
    move-exception p0

    .line 332
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 333
    .line 334
    .line 335
    throw p0
.end method

.method public final requestHideSelf(I)V
    .locals 5

    .line 1
    sget-object v0, Lpki;->d:Lxhg;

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
    const/16 v1, 0x88f

    .line 10
    .line 11
    const-string v2, "GoogleInputMethodService.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 14
    .line 15
    const-string v4, "requestHideSelf"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "requestHideSelf() : flags = %d"

    .line 24
    .line 25
    invoke-interface {v0, v1, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 26
    .line 27
    .line 28
    sget-object v0, Lpki;->e:Locc;

    .line 29
    .line 30
    const-string v1, "requestHideSelf(): flags=%d"

    .line 31
    .line 32
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    invoke-virtual {v0, v1, v2}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    invoke-super {p0, p1}, Landroid/inputmethodservice/InputMethodService;->requestHideSelf(I)V

    .line 40
    .line 41
    .line 42
    return-void
.end method

.method protected s(Z)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final setTheme(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public final showWindow(Z)V
    .locals 7

    .line 1
    sget-object v0, Lpki;->e:Locc;

    .line 2
    .line 3
    const-string v1, "showWindow(), showInput=%s"

    .line 4
    .line 5
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    invoke-virtual {v0, v1, v2}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    :try_start_0
    invoke-super {p0, p1}, Landroid/inputmethodservice/InputMethodService;->showWindow(Z)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :catch_0
    move-exception v0

    .line 17
    move-object v6, v0

    .line 18
    sget-object p0, Lpki;->d:Lxhg;

    .line 19
    .line 20
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    const/16 v4, 0xa87

    .line 25
    .line 26
    const-string v5, "GoogleInputMethodService.java"

    .line 27
    .line 28
    const-string v1, "Failed to show window in showWindow()"

    .line 29
    .line 30
    const-string v2, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 31
    .line 32
    const-string v3, "showWindow"

    .line 33
    .line 34
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 35
    .line 36
    .line 37
    instance-of p0, v6, Landroid/view/WindowManager$InvalidDisplayException;

    .line 38
    .line 39
    if-eqz p0, :cond_0

    .line 40
    .line 41
    :goto_0
    return-void

    .line 42
    :cond_0
    throw v6
.end method

.method protected t(Landroid/view/View;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public u()V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public synthetic v(Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method protected w(Landroid/view/inputmethod/EditorInfo;ZZ)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method protected x(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method
