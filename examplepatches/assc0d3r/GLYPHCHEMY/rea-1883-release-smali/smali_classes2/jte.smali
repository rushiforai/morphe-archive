.class public final Ljte;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lgzx;


# static fields
.field public static final a:Lxhg;

.field public static final b:Ljava/lang/Runnable;


# instance fields
.field public final c:Lpnq;

.field public final d:Ljso;

.field public final e:Ljrt;

.field public f:Ljava/lang/String;

.field public g:Lhdw;

.field public h:Z

.field public final i:Ldis;

.field private final j:Landroid/content/Context;

.field private final k:Lgzw;

.field private final l:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

.field private final m:Landroid/view/View;

.field private final n:Ljrx;

.field private final o:Lqzm;

.field private final p:Lhba;

.field private final q:Lqhw;

.field private r:Lycb;

.field private s:Lycb;

.field private final t:Lizl;

.field private final u:Lhax;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/sticker/StickerRevampKeyboardPeer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljte;->a:Lxhg;

    .line 8
    .line 9
    new-instance v0, Laww;

    .line 10
    .line 11
    const/16 v1, 0x14

    .line 12
    .line 13
    invoke-direct {v0, v1}, Laww;-><init>(I)V

    .line 14
    .line 15
    .line 16
    sput-object v0, Ljte;->b:Ljava/lang/Runnable;

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lpnq;Lgzw;Lgxq;Lqzm;Lhax;Lhba;Ldis;Llhc;Llhc;Lqhw;Ljrt;)V
    .locals 13

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const-string v0, ""

    .line 5
    .line 6
    iput-object v0, p0, Ljte;->f:Ljava/lang/String;

    .line 7
    .line 8
    sget-object v0, Lhdw;->a:Lhdw;

    .line 9
    .line 10
    iput-object v0, p0, Ljte;->g:Lhdw;

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    iput-boolean v0, p0, Ljte;->h:Z

    .line 14
    .line 15
    iput-object p1, p0, Ljte;->j:Landroid/content/Context;

    .line 16
    .line 17
    move-object/from16 v3, p3

    .line 18
    .line 19
    iput-object v3, p0, Ljte;->k:Lgzw;

    .line 20
    .line 21
    invoke-virtual/range {p4 .. p4}, Lgxq;->r()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    const v1, 0x7f0b03b2

    .line 26
    .line 27
    .line 28
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    iput-object v0, p0, Ljte;->m:Landroid/view/View;

    .line 33
    .line 34
    invoke-virtual/range {p4 .. p4}, Lgxq;->a()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    iput-object v0, p0, Ljte;->l:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 39
    .line 40
    move-object/from16 v0, p9

    .line 41
    .line 42
    iget-object v0, v0, Llhc;->a:Ljava/lang/Object;

    .line 43
    .line 44
    check-cast v0, Llhc;

    .line 45
    .line 46
    iget-object v0, v0, Llhc;->a:Ljava/lang/Object;

    .line 47
    .line 48
    check-cast v0, Ljru;

    .line 49
    .line 50
    invoke-virtual {v0}, Ljru;->a()Ljrt;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    new-instance v5, Ljrx;

    .line 55
    .line 56
    move-object/from16 v4, p4

    .line 57
    .line 58
    invoke-direct {v5, p1, p2, v4, v0}, Ljrx;-><init>(Landroid/content/Context;Lpnq;Lgxq;Ljrt;)V

    .line 59
    .line 60
    .line 61
    iput-object v5, p0, Ljte;->n:Ljrx;

    .line 62
    .line 63
    new-instance v0, Lizl;

    .line 64
    .line 65
    invoke-interface {v3}, Lgzw;->o()Lqge;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    invoke-direct {v0, v1}, Lizl;-><init>(Lqge;)V

    .line 70
    .line 71
    .line 72
    iput-object v0, p0, Ljte;->t:Lizl;

    .line 73
    .line 74
    move-object/from16 v0, p5

    .line 75
    .line 76
    iput-object v0, p0, Ljte;->o:Lqzm;

    .line 77
    .line 78
    iput-object p2, p0, Ljte;->c:Lpnq;

    .line 79
    .line 80
    move-object/from16 v0, p6

    .line 81
    .line 82
    iput-object v0, p0, Ljte;->u:Lhax;

    .line 83
    .line 84
    move-object/from16 v0, p7

    .line 85
    .line 86
    iput-object v0, p0, Ljte;->p:Lhba;

    .line 87
    .line 88
    move-object/from16 v0, p8

    .line 89
    .line 90
    iput-object v0, p0, Ljte;->i:Ldis;

    .line 91
    .line 92
    move-object/from16 v0, p10

    .line 93
    .line 94
    iget-object v0, v0, Llhc;->a:Ljava/lang/Object;

    .line 95
    .line 96
    check-cast v0, Luww;

    .line 97
    .line 98
    iget-object v1, v0, Luww;->b:Ljava/lang/Object;

    .line 99
    .line 100
    check-cast v1, Lqzt;

    .line 101
    .line 102
    invoke-virtual {v1}, Lqzt;->a()Lqzm;

    .line 103
    .line 104
    .line 105
    move-result-object v6

    .line 106
    iget-object v1, v0, Luww;->g:Ljava/lang/Object;

    .line 107
    .line 108
    check-cast v1, Lgtu;

    .line 109
    .line 110
    invoke-virtual {v1}, Lgtu;->a()Lgtt;

    .line 111
    .line 112
    .line 113
    move-result-object v7

    .line 114
    iget-object v1, v0, Luww;->d:Ljava/lang/Object;

    .line 115
    .line 116
    check-cast v1, Lhaz;

    .line 117
    .line 118
    invoke-virtual {v1}, Lhaz;->a()Ldis;

    .line 119
    .line 120
    .line 121
    move-result-object v8

    .line 122
    iget-object v1, v0, Luww;->f:Ljava/lang/Object;

    .line 123
    .line 124
    new-instance v9, Lhba;

    .line 125
    .line 126
    invoke-direct {v9}, Lhba;-><init>()V

    .line 127
    .line 128
    .line 129
    iget-object v1, v0, Luww;->e:Ljava/lang/Object;

    .line 130
    .line 131
    check-cast v1, Lgtp;

    .line 132
    .line 133
    invoke-virtual {v1}, Lgtp;->a()Lgto;

    .line 134
    .line 135
    .line 136
    move-result-object v10

    .line 137
    iget-object v1, v0, Luww;->c:Ljava/lang/Object;

    .line 138
    .line 139
    invoke-static {}, Lppx;->a()Lqhw;

    .line 140
    .line 141
    .line 142
    move-result-object v11

    .line 143
    iget-object v0, v0, Luww;->a:Ljava/lang/Object;

    .line 144
    .line 145
    check-cast v0, Ljru;

    .line 146
    .line 147
    invoke-virtual {v0}, Ljru;->a()Ljrt;

    .line 148
    .line 149
    .line 150
    move-result-object v12

    .line 151
    new-instance v0, Ljso;

    .line 152
    .line 153
    move-object v1, p1

    .line 154
    move-object v2, p2

    .line 155
    invoke-direct/range {v0 .. v12}, Ljso;-><init>(Landroid/content/Context;Lpnq;Lgzw;Lgxq;Ljrx;Lqzm;Lgtt;Ldis;Lhba;Lgto;Lqhw;Ljrt;)V

    .line 156
    .line 157
    .line 158
    iput-object v0, p0, Ljte;->d:Ljso;

    .line 159
    .line 160
    move-object/from16 p1, p11

    .line 161
    .line 162
    iput-object p1, p0, Ljte;->q:Lqhw;

    .line 163
    .line 164
    move-object/from16 p1, p12

    .line 165
    .line 166
    iput-object p1, p0, Ljte;->e:Ljrt;

    .line 167
    .line 168
    return-void
.end method

.method public static c(Ljava/lang/Runnable;)Lgol;
    .locals 2

    .line 1
    invoke-static {}, Lgol;->a()Lgok;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-virtual {v0, v1}, Lgok;->c(Z)V

    .line 7
    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    invoke-virtual {v0, v1}, Lgok;->f(I)V

    .line 11
    .line 12
    .line 13
    const v1, 0x7f0805fd

    .line 14
    .line 15
    .line 16
    invoke-virtual {v0, v1}, Lgok;->h(I)V

    .line 17
    .line 18
    .line 19
    const v1, 0x7f140509

    .line 20
    .line 21
    .line 22
    invoke-virtual {v0, v1}, Lgok;->e(I)V

    .line 23
    .line 24
    .line 25
    const v1, 0x7f140d68

    .line 26
    .line 27
    .line 28
    invoke-virtual {v0, v1}, Lgok;->g(I)V

    .line 29
    .line 30
    .line 31
    iput-object p0, v0, Lgok;->a:Ljava/lang/Runnable;

    .line 32
    .line 33
    invoke-virtual {v0}, Lgok;->a()Lgol;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    return-object p0
.end method


# virtual methods
.method public final a()Ljava/lang/String;
    .locals 1

    .line 1
    iget-object p0, p0, Ljte;->j:Landroid/content/Context;

    .line 2
    .line 3
    const v0, 0x7f14043d

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    return-object p0
.end method

.method public final b(Ljava/lang/String;)V
    .locals 1

    .line 1
    iput-object p1, p0, Ljte;->f:Ljava/lang/String;

    .line 2
    .line 3
    iget-object v0, p0, Ljte;->d:Ljso;

    .line 4
    .line 5
    iput-object p1, v0, Ljso;->t:Ljava/lang/String;

    .line 6
    .line 7
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    if-eqz p1, :cond_0

    .line 12
    .line 13
    iget-object p0, p0, Ljte;->k:Lgzw;

    .line 14
    .line 15
    invoke-interface {p0}, Lgzw;->eA()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    invoke-static {p1}, Lccz;->J(Ljava/lang/Object;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    invoke-interface {p0, p1}, Lgzw;->B(Ljava/lang/Object;)V

    .line 24
    .line 25
    .line 26
    :cond_0
    return-void
.end method

.method public final close()V
    .locals 0

    .line 1
    return-void
.end method

.method public final d()V
    .locals 5

    .line 1
    iget-object v0, p0, Ljte;->s:Lycb;

    .line 2
    .line 3
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Ljte;->d:Ljso;

    .line 7
    .line 8
    invoke-virtual {v0}, Ljso;->k()V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Ljte;->u:Lhax;

    .line 12
    .line 13
    const/4 v1, 0x1

    .line 14
    invoke-virtual {v0, v1}, Lhax;->c(I)Lycb;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-virtual {v0}, Lorm;->h()Lorm;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    iget-object v2, p0, Ljte;->p:Lhba;

    .line 27
    .line 28
    invoke-virtual {v2}, Lhba;->a()Lorm;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    const/4 v3, 0x2

    .line 33
    new-array v3, v3, [Lycb;

    .line 34
    .line 35
    const/4 v4, 0x0

    .line 36
    aput-object v0, v3, v4

    .line 37
    .line 38
    aput-object v2, v3, v1

    .line 39
    .line 40
    invoke-static {v3}, Lorm;->M([Lycb;)Llut;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    new-instance v3, Lftq;

    .line 45
    .line 46
    const/16 v4, 0x8

    .line 47
    .line 48
    invoke-direct {v3, p0, v0, v2, v4}, Lftq;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 49
    .line 50
    .line 51
    sget-object v0, Lnqi;->b:Lnqi;

    .line 52
    .line 53
    invoke-virtual {v1, v3, v0}, Llut;->l(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    new-instance v2, Lorv;

    .line 58
    .line 59
    invoke-direct {v2}, Lorv;-><init>()V

    .line 60
    .line 61
    .line 62
    iget-object v3, p0, Ljte;->k:Lgzw;

    .line 63
    .line 64
    iput-object v3, v2, Lorv;->b:Lcdh;

    .line 65
    .line 66
    new-instance v3, Ljpy;

    .line 67
    .line 68
    invoke-direct {v3, p0, v4}, Ljpy;-><init>(Ljava/lang/Object;I)V

    .line 69
    .line 70
    .line 71
    invoke-virtual {v2, v3}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 72
    .line 73
    .line 74
    new-instance v3, Ljpy;

    .line 75
    .line 76
    const/16 v4, 0x9

    .line 77
    .line 78
    invoke-direct {v3, p0, v4}, Ljpy;-><init>(Ljava/lang/Object;I)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v2, v3}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 82
    .line 83
    .line 84
    iput-object v0, v2, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 85
    .line 86
    invoke-virtual {v2}, Lorv;->a()Lorh;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    invoke-virtual {v1, v0}, Lorm;->E(Lorh;)V

    .line 91
    .line 92
    .line 93
    iput-object v1, p0, Ljte;->s:Lycb;

    .line 94
    .line 95
    return-void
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

.method public final e(Ljava/lang/String;)V
    .locals 5

    .line 1
    iget-object v0, p0, Ljte;->r:Lycb;

    .line 2
    .line 3
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Ljte;->d:Ljso;

    .line 7
    .line 8
    invoke-virtual {v0}, Ljso;->k()V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Ljte;->u:Lhax;

    .line 12
    .line 13
    invoke-virtual {v0, p1}, Lhax;->b(Ljava/lang/String;)Lorn;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-static {v0}, Lpjh;->z(Lorn;)Lorm;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-virtual {v1}, Lorm;->h()Lorm;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    new-instance v2, Lorv;

    .line 26
    .line 27
    invoke-direct {v2}, Lorv;-><init>()V

    .line 28
    .line 29
    .line 30
    iget-object v3, p0, Ljte;->k:Lgzw;

    .line 31
    .line 32
    iput-object v3, v2, Lorv;->b:Lcdh;

    .line 33
    .line 34
    new-instance v3, Ljle;

    .line 35
    .line 36
    const/4 v4, 0x4

    .line 37
    invoke-direct {v3, p0, v0, v4}, Ljle;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {v2, v3}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 41
    .line 42
    .line 43
    new-instance v0, Ljle;

    .line 44
    .line 45
    const/4 v3, 0x5

    .line 46
    invoke-direct {v0, p0, p1, v3}, Ljle;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 47
    .line 48
    .line 49
    invoke-virtual {v2, v0}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 50
    .line 51
    .line 52
    sget-object p1, Lnqi;->b:Lnqi;

    .line 53
    .line 54
    iput-object p1, v2, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 55
    .line 56
    invoke-virtual {v2}, Lorv;->a()Lorh;

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    invoke-virtual {v1, p1}, Lorm;->E(Lorh;)V

    .line 61
    .line 62
    .line 63
    iput-object v1, p0, Ljte;->r:Lycb;

    .line 64
    .line 65
    return-void
.end method

.method public final f(Ljava/lang/String;)V
    .locals 6

    .line 1
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget-object v1, p0, Ljte;->n:Ljrx;

    .line 6
    .line 7
    const/4 v2, -0x1

    .line 8
    if-eqz v0, :cond_1

    .line 9
    .line 10
    const/4 p1, 0x0

    .line 11
    invoke-virtual {v1, p1}, Ljrx;->ad(I)V

    .line 12
    .line 13
    .line 14
    iget-object p1, v1, Ljrx;->e:Lgrm;

    .line 15
    .line 16
    iget-object v0, p1, Lgrm;->b:Lgru;

    .line 17
    .line 18
    sget-object v3, Ljrx;->b:Lgru;

    .line 19
    .line 20
    invoke-virtual {v0, v3}, Lgru;->r(Ljava/lang/Object;)Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-nez v0, :cond_0

    .line 25
    .line 26
    invoke-virtual {p1, v3}, Lgrm;->h(Lgru;)V

    .line 27
    .line 28
    .line 29
    invoke-static {}, Ljrx;->g()Lgrn;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    invoke-virtual {p1, v0}, Lgrm;->k(Lgrn;)V

    .line 34
    .line 35
    .line 36
    :cond_0
    iget-object p1, v1, Ljrx;->i:Lreh;

    .line 37
    .line 38
    invoke-virtual {p1}, Lreh;->J()V

    .line 39
    .line 40
    .line 41
    iput v2, v1, Ljrx;->p:I

    .line 42
    .line 43
    sget-object p1, Ljte;->b:Ljava/lang/Runnable;

    .line 44
    .line 45
    iput-object p1, v1, Ljrx;->o:Ljava/lang/Runnable;

    .line 46
    .line 47
    invoke-virtual {p0}, Ljte;->d()V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_1
    new-instance v0, Ljnk;

    .line 52
    .line 53
    const/4 v3, 0x6

    .line 54
    invoke-direct {v0, p0, v3}, Ljnk;-><init>(Ljava/lang/Object;I)V

    .line 55
    .line 56
    .line 57
    const/4 v3, 0x1

    .line 58
    invoke-virtual {v1, v3}, Ljrx;->ad(I)V

    .line 59
    .line 60
    .line 61
    invoke-virtual {v1, v3}, Ljrx;->ae(I)V

    .line 62
    .line 63
    .line 64
    iget-object v3, v1, Ljrx;->e:Lgrm;

    .line 65
    .line 66
    sget-object v4, Ljrx;->c:Lgru;

    .line 67
    .line 68
    invoke-virtual {v3, v4}, Lgrm;->h(Lgru;)V

    .line 69
    .line 70
    .line 71
    const v4, 0x7f140502

    .line 72
    .line 73
    .line 74
    invoke-static {p1, v4}, Lgqi;->O(Ljava/lang/String;I)Lrqd;

    .line 75
    .line 76
    .line 77
    move-result-object v4

    .line 78
    invoke-virtual {v4}, Lrqd;->g()Lgrn;

    .line 79
    .line 80
    .line 81
    move-result-object v4

    .line 82
    invoke-virtual {v3, v4}, Lgrm;->k(Lgrn;)V

    .line 83
    .line 84
    .line 85
    iget-object v3, v1, Ljrx;->k:Landroid/view/View;

    .line 86
    .line 87
    if-eqz v3, :cond_2

    .line 88
    .line 89
    new-instance v4, Ljoe;

    .line 90
    .line 91
    const/16 v5, 0x8

    .line 92
    .line 93
    invoke-direct {v4, v1, v5}, Ljoe;-><init>(Ljava/lang/Object;I)V

    .line 94
    .line 95
    .line 96
    invoke-virtual {v3, v4}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 97
    .line 98
    .line 99
    :cond_2
    iget-object v3, v1, Ljrx;->i:Lreh;

    .line 100
    .line 101
    invoke-virtual {v3}, Lreh;->J()V

    .line 102
    .line 103
    .line 104
    iput v2, v1, Ljrx;->p:I

    .line 105
    .line 106
    iput-object v0, v1, Ljrx;->o:Ljava/lang/Runnable;

    .line 107
    .line 108
    invoke-virtual {p0, p1}, Ljte;->e(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    :goto_0
    return-void
.end method

.method public final g(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Object;)V
    .locals 11

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Ljte;->h:Z

    .line 3
    .line 4
    invoke-static {p2}, Lccz;->D(Ljava/lang/Object;)Lhdw;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    iput-object v1, p0, Ljte;->g:Lhdw;

    .line 9
    .line 10
    iget-object v3, p0, Ljte;->l:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 11
    .line 12
    const v1, 0x7f0b02c7

    .line 13
    .line 14
    .line 15
    invoke-virtual {v3, v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/expression/navbar/FixedHeightNavigationRow;

    .line 20
    .line 21
    iget-object v2, p0, Ljte;->c:Lpnq;

    .line 22
    .line 23
    invoke-interface {v2}, Lpnq;->ay()Z

    .line 24
    .line 25
    .line 26
    move-result v4

    .line 27
    invoke-virtual {v1, v4}, Lcom/google/android/apps/inputmethod/libs/expression/navbar/FixedHeightNavigationRow;->b(I)V

    .line 28
    .line 29
    .line 30
    invoke-interface {v2}, Lpnq;->as()Z

    .line 31
    .line 32
    .line 33
    move-result v4

    .line 34
    new-instance v5, Ljpy;

    .line 35
    .line 36
    const/16 v1, 0xa

    .line 37
    .line 38
    invoke-direct {v5, p0, v1}, Ljpy;-><init>(Ljava/lang/Object;I)V

    .line 39
    .line 40
    .line 41
    new-instance v7, Ljng;

    .line 42
    .line 43
    const/4 v9, 0x3

    .line 44
    invoke-direct {v7, p0, v9}, Ljng;-><init>(Ljava/lang/Object;I)V

    .line 45
    .line 46
    .line 47
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    new-instance v8, Ljng;

    .line 51
    .line 52
    const/4 v10, 0x4

    .line 53
    invoke-direct {v8, v2, v10}, Ljng;-><init>(Ljava/lang/Object;I)V

    .line 54
    .line 55
    .line 56
    iget-object v1, p0, Ljte;->t:Lizl;

    .line 57
    .line 58
    move-object v2, p1

    .line 59
    move-object v6, p2

    .line 60
    invoke-virtual/range {v1 .. v8}, Lizl;->a(Landroid/view/inputmethod/EditorInfo;Landroid/view/View;ZLjava/util/function/Consumer;Ljava/lang/Object;Ljava/util/function/Supplier;Ljava/util/function/Supplier;)V

    .line 61
    .line 62
    .line 63
    iget-object p1, p0, Ljte;->o:Lqzm;

    .line 64
    .line 65
    const-class p2, Lcom/google/android/apps/inputmethod/libs/expression/extension/IStickerExtension;

    .line 66
    .line 67
    invoke-static {p1, p2}, Lgzo;->b(Lqzm;Ljava/lang/Class;)V

    .line 68
    .line 69
    .line 70
    invoke-static {v6}, Lccz;->L(Ljava/lang/Object;)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    invoke-virtual {p0, p1}, Ljte;->b(Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    iget-object p2, p0, Ljte;->m:Landroid/view/View;

    .line 78
    .line 79
    instance-of v1, p2, Lcom/google/android/apps/inputmethod/libs/expression/header/ScrollableHeaderViewWrapper;

    .line 80
    .line 81
    if-eqz v1, :cond_0

    .line 82
    .line 83
    check-cast p2, Lcom/google/android/apps/inputmethod/libs/expression/header/ScrollableHeaderViewWrapper;

    .line 84
    .line 85
    iget-object v1, p0, Ljte;->f:Ljava/lang/String;

    .line 86
    .line 87
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 88
    .line 89
    .line 90
    move-result v1

    .line 91
    invoke-virtual {p2, v1}, Lcom/google/android/apps/inputmethod/libs/expression/header/ScrollableHeaderViewWrapper;->a(Z)V

    .line 92
    .line 93
    .line 94
    :cond_0
    sget-object p2, Lojw;->b:Lojw;

    .line 95
    .line 96
    invoke-static {v6, p2}, Lccz;->F(Ljava/lang/Object;Lojw;)Lojw;

    .line 97
    .line 98
    .line 99
    move-result-object p2

    .line 100
    iget-object v1, p0, Ljte;->n:Ljrx;

    .line 101
    .line 102
    iput-boolean v0, v1, Ljrx;->t:Z

    .line 103
    .line 104
    sget-object v2, Lnev;->a:Lnev;

    .line 105
    .line 106
    invoke-virtual {v1, v2}, Ljrx;->l(Lnev;)V

    .line 107
    .line 108
    .line 109
    new-instance v2, Ljit;

    .line 110
    .line 111
    invoke-direct {v2, v1, v10}, Ljit;-><init>(Ljava/lang/Object;I)V

    .line 112
    .line 113
    .line 114
    iget-object v3, v1, Ljrx;->e:Lgrm;

    .line 115
    .line 116
    iput-object v2, v3, Lgrm;->a:Lgrl;

    .line 117
    .line 118
    iget-object v2, v1, Ljrx;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 119
    .line 120
    iget-object v3, v1, Ljrx;->i:Lreh;

    .line 121
    .line 122
    invoke-virtual {v2, v3}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 123
    .line 124
    .line 125
    iget-object v2, v1, Ljrx;->l:Landroid/widget/ViewAnimator;

    .line 126
    .line 127
    const/4 v4, 0x1

    .line 128
    invoke-virtual {v2, v4}, Landroid/widget/ViewAnimator;->setDisplayedChild(I)V

    .line 129
    .line 130
    .line 131
    iget-object v2, v1, Ljrx;->g:Landroid/view/View;

    .line 132
    .line 133
    if-eqz v2, :cond_1

    .line 134
    .line 135
    iget-object v5, v1, Ljrx;->h:Landroid/view/View;

    .line 136
    .line 137
    if-eqz v5, :cond_1

    .line 138
    .line 139
    const/16 v6, 0x8

    .line 140
    .line 141
    invoke-virtual {v2, v6}, Landroid/view/View;->setVisibility(I)V

    .line 142
    .line 143
    .line 144
    invoke-virtual {v5, v6}, Landroid/view/View;->setVisibility(I)V

    .line 145
    .line 146
    .line 147
    invoke-virtual {v1}, Ljrx;->i()V

    .line 148
    .line 149
    .line 150
    :cond_1
    iget-object v1, v1, Ljrx;->y:La;

    .line 151
    .line 152
    invoke-virtual {v3, v1}, Ljx;->gZ(La;)V

    .line 153
    .line 154
    .line 155
    iget-object v1, p0, Ljte;->d:Ljso;

    .line 156
    .line 157
    iget-object v2, p0, Ljte;->g:Lhdw;

    .line 158
    .line 159
    iput-boolean v0, v1, Ljso;->w:Z

    .line 160
    .line 161
    iput-object p2, v1, Ljso;->u:Lojw;

    .line 162
    .line 163
    iget-object v3, v1, Ljso;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 164
    .line 165
    iget-object v5, v1, Ljso;->e:Ljwy;

    .line 166
    .line 167
    invoke-virtual {v3, v5}, Lcql;->k(Lcqb;)V

    .line 168
    .line 169
    .line 170
    invoke-virtual {v3, v1}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->w(Ljwx;)V

    .line 171
    .line 172
    .line 173
    new-instance v3, Ljqg;

    .line 174
    .line 175
    const/16 v5, 0x9

    .line 176
    .line 177
    invoke-direct {v3, v1, v5}, Ljqg;-><init>(Ljava/lang/Object;I)V

    .line 178
    .line 179
    .line 180
    iget-object v5, v1, Ljso;->g:Ljrx;

    .line 181
    .line 182
    iget-object v6, v5, Ljrx;->q:Ljava/util/List;

    .line 183
    .line 184
    invoke-interface {v6, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 185
    .line 186
    .line 187
    new-instance v3, Ljpy;

    .line 188
    .line 189
    invoke-direct {v3, v1, v10}, Ljpy;-><init>(Ljava/lang/Object;I)V

    .line 190
    .line 191
    .line 192
    iget-object v1, v5, Ljrx;->r:Ljava/util/List;

    .line 193
    .line 194
    invoke-interface {v1, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 195
    .line 196
    .line 197
    iget-object v1, v5, Ljrx;->v:Lnev;

    .line 198
    .line 199
    invoke-static {v3, v1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 200
    .line 201
    .line 202
    sget-object v1, Lhdw;->a:Lhdw;

    .line 203
    .line 204
    invoke-virtual {v1, v2}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 205
    .line 206
    .line 207
    move-result v1

    .line 208
    if-nez v1, :cond_2

    .line 209
    .line 210
    iget-object v1, v2, Lhdw;->c:Lwrk;

    .line 211
    .line 212
    :cond_2
    invoke-virtual {p0, p1}, Ljte;->f(Ljava/lang/String;)V

    .line 213
    .line 214
    .line 215
    sget-object v1, Lojw;->c:Lojw;

    .line 216
    .line 217
    if-eq p2, v1, :cond_4

    .line 218
    .line 219
    iget-object v1, p0, Ljte;->q:Lqhw;

    .line 220
    .line 221
    sget-object v2, Lgyn;->r:Lgyn;

    .line 222
    .line 223
    sget-object v3, Lxqp;->a:Lxqp;

    .line 224
    .line 225
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 226
    .line 227
    .line 228
    move-result-object v3

    .line 229
    invoke-virtual {v3}, Laawz;->O()V

    .line 230
    .line 231
    .line 232
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 233
    .line 234
    check-cast v5, Lxqp;

    .line 235
    .line 236
    iput v9, v5, Lxqp;->c:I

    .line 237
    .line 238
    iget v6, v5, Lxqp;->b:I

    .line 239
    .line 240
    or-int/2addr v6, v4

    .line 241
    iput v6, v5, Lxqp;->b:I

    .line 242
    .line 243
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 244
    .line 245
    .line 246
    move-result v5

    .line 247
    if-eqz v5, :cond_3

    .line 248
    .line 249
    sget-object v5, Lxqo;->b:Lxqo;

    .line 250
    .line 251
    goto :goto_0

    .line 252
    :cond_3
    sget-object v5, Lxqo;->c:Lxqo;

    .line 253
    .line 254
    :goto_0
    invoke-virtual {v3}, Laawz;->O()V

    .line 255
    .line 256
    .line 257
    iget-object v6, v3, Laawz;->b:Laaxe;

    .line 258
    .line 259
    check-cast v6, Lxqp;

    .line 260
    .line 261
    iget v5, v5, Lxqo;->w:I

    .line 262
    .line 263
    iput v5, v6, Lxqp;->d:I

    .line 264
    .line 265
    iget v5, v6, Lxqp;->b:I

    .line 266
    .line 267
    or-int/lit8 v5, v5, 0x2

    .line 268
    .line 269
    iput v5, v6, Lxqp;->b:I

    .line 270
    .line 271
    invoke-static {p2}, Lgyo;->a(Lojw;)I

    .line 272
    .line 273
    .line 274
    move-result p2

    .line 275
    invoke-virtual {v3}, Laawz;->O()V

    .line 276
    .line 277
    .line 278
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 279
    .line 280
    check-cast v5, Lxqp;

    .line 281
    .line 282
    add-int/lit8 p2, p2, -0x1

    .line 283
    .line 284
    iput p2, v5, Lxqp;->e:I

    .line 285
    .line 286
    iget p2, v5, Lxqp;->b:I

    .line 287
    .line 288
    or-int/2addr p2, v10

    .line 289
    iput p2, v5, Lxqp;->b:I

    .line 290
    .line 291
    invoke-virtual {v3}, Laawz;->O()V

    .line 292
    .line 293
    .line 294
    iget-object p2, v3, Laawz;->b:Laaxe;

    .line 295
    .line 296
    check-cast p2, Lxqp;

    .line 297
    .line 298
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 299
    .line 300
    .line 301
    iget v5, p2, Lxqp;->b:I

    .line 302
    .line 303
    or-int/lit16 v5, v5, 0x400

    .line 304
    .line 305
    iput v5, p2, Lxqp;->b:I

    .line 306
    .line 307
    iput-object p1, p2, Lxqp;->l:Ljava/lang/String;

    .line 308
    .line 309
    iget-object p0, p0, Ljte;->j:Landroid/content/Context;

    .line 310
    .line 311
    invoke-static {p0}, Lgqi;->ae(Landroid/content/Context;)Lfxa;

    .line 312
    .line 313
    .line 314
    move-result-object p0

    .line 315
    invoke-interface {p0}, Lfxa;->d()I

    .line 316
    .line 317
    .line 318
    move-result p0

    .line 319
    invoke-virtual {v3}, Laawz;->O()V

    .line 320
    .line 321
    .line 322
    iget-object p1, v3, Laawz;->b:Laaxe;

    .line 323
    .line 324
    check-cast p1, Lxqp;

    .line 325
    .line 326
    add-int/lit8 p0, p0, -0x1

    .line 327
    .line 328
    iput p0, p1, Lxqp;->o:I

    .line 329
    .line 330
    iget p0, p1, Lxqp;->b:I

    .line 331
    .line 332
    or-int/lit16 p0, p0, 0x2000

    .line 333
    .line 334
    iput p0, p1, Lxqp;->b:I

    .line 335
    .line 336
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 337
    .line 338
    .line 339
    move-result-object p0

    .line 340
    new-array p1, v4, [Ljava/lang/Object;

    .line 341
    .line 342
    aput-object p0, p1, v0

    .line 343
    .line 344
    invoke-interface {v1, v2, p1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 345
    .line 346
    .line 347
    :cond_4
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
    .locals 6

    .line 1
    sget-object v0, Lgyn;->aj:Lgyn;

    .line 2
    .line 3
    iget-boolean v1, p0, Ljte;->h:Z

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    iget-object v1, p0, Ljte;->n:Ljrx;

    .line 10
    .line 11
    iget-boolean v1, v1, Ljrx;->t:Z

    .line 12
    .line 13
    if-nez v1, :cond_0

    .line 14
    .line 15
    iget-object v1, p0, Ljte;->d:Ljso;

    .line 16
    .line 17
    iget-boolean v1, v1, Ljso;->w:Z

    .line 18
    .line 19
    if-nez v1, :cond_0

    .line 20
    .line 21
    move v1, v2

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    move v1, v3

    .line 24
    :goto_0
    iget-object v4, p0, Ljte;->q:Lqhw;

    .line 25
    .line 26
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    new-array v5, v3, [Ljava/lang/Object;

    .line 31
    .line 32
    aput-object v1, v5, v2

    .line 33
    .line 34
    invoke-interface {v4, v0, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    iput-boolean v2, p0, Ljte;->h:Z

    .line 38
    .line 39
    sget-object v0, Lhdw;->a:Lhdw;

    .line 40
    .line 41
    iput-object v0, p0, Ljte;->g:Lhdw;

    .line 42
    .line 43
    iget-object v0, p0, Ljte;->n:Ljrx;

    .line 44
    .line 45
    sget-object v1, Lnev;->a:Lnev;

    .line 46
    .line 47
    invoke-virtual {v0, v1}, Ljrx;->l(Lnev;)V

    .line 48
    .line 49
    .line 50
    iget-object v1, v0, Ljrx;->x:Lmbk;

    .line 51
    .line 52
    invoke-virtual {v1}, Lmbk;->n()V

    .line 53
    .line 54
    .line 55
    iget-object v1, v0, Ljrx;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 56
    .line 57
    iget-object v4, v0, Ljrx;->w:Ljz;

    .line 58
    .line 59
    invoke-virtual {v1, v4}, Landroid/support/v7/widget/RecyclerView;->aD(Ljz;)V

    .line 60
    .line 61
    .line 62
    const/4 v4, 0x0

    .line 63
    invoke-virtual {v1, v4}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 64
    .line 65
    .line 66
    iget-object v1, v0, Ljrx;->i:Lreh;

    .line 67
    .line 68
    invoke-virtual {v1}, Lreh;->J()V

    .line 69
    .line 70
    .line 71
    iget-object v5, v0, Ljrx;->y:La;

    .line 72
    .line 73
    invoke-virtual {v1, v5}, Ljx;->ha(La;)V

    .line 74
    .line 75
    .line 76
    iget-object v1, v0, Ljrx;->e:Lgrm;

    .line 77
    .line 78
    invoke-virtual {v1}, Lgrm;->i()V

    .line 79
    .line 80
    .line 81
    iput-object v4, v1, Lgrm;->a:Lgrl;

    .line 82
    .line 83
    sget-object v1, Ljte;->b:Ljava/lang/Runnable;

    .line 84
    .line 85
    iput-object v1, v0, Ljrx;->o:Ljava/lang/Runnable;

    .line 86
    .line 87
    const/4 v1, -0x1

    .line 88
    iput v1, v0, Ljrx;->p:I

    .line 89
    .line 90
    iget-object v5, v0, Ljrx;->n:Lgsa;

    .line 91
    .line 92
    invoke-virtual {v5}, Lgsa;->d()V

    .line 93
    .line 94
    .line 95
    iget-object v5, v0, Ljrx;->l:Landroid/widget/ViewAnimator;

    .line 96
    .line 97
    invoke-virtual {v5, v3}, Landroid/widget/ViewAnimator;->setDisplayedChild(I)V

    .line 98
    .line 99
    .line 100
    iput-boolean v2, v0, Ljrx;->t:Z

    .line 101
    .line 102
    iget-object v0, p0, Ljte;->d:Ljso;

    .line 103
    .line 104
    sget-object v3, Ljsn;->a:Ljsn;

    .line 105
    .line 106
    invoke-virtual {v0, v3}, Ljso;->i(Ljsn;)V

    .line 107
    .line 108
    .line 109
    iget-object v3, v0, Ljso;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 110
    .line 111
    invoke-virtual {v3, v4}, Lcql;->k(Lcqb;)V

    .line 112
    .line 113
    .line 114
    invoke-virtual {v3}, Lcql;->f()V

    .line 115
    .line 116
    .line 117
    iget-object v3, v0, Ljso;->g:Ljrx;

    .line 118
    .line 119
    iget-object v5, v3, Ljrx;->r:Ljava/util/List;

    .line 120
    .line 121
    invoke-interface {v5}, Ljava/util/List;->clear()V

    .line 122
    .line 123
    .line 124
    iget-object v3, v3, Ljrx;->q:Ljava/util/List;

    .line 125
    .line 126
    invoke-interface {v3}, Ljava/util/List;->clear()V

    .line 127
    .line 128
    .line 129
    sget-object v3, Lgon;->a:Lgol;

    .line 130
    .line 131
    iput-object v3, v0, Ljso;->p:Lgol;

    .line 132
    .line 133
    sget-object v3, Lhbm;->a:Lhbm;

    .line 134
    .line 135
    iput-object v3, v0, Ljso;->q:Lhbm;

    .line 136
    .line 137
    sget-object v3, Lxed;->a:Lwyx;

    .line 138
    .line 139
    iput-object v3, v0, Ljso;->r:Lwyx;

    .line 140
    .line 141
    iget-object v3, v0, Ljso;->j:Lgzy;

    .line 142
    .line 143
    iput-object v4, v3, Lgzy;->b:Lorn;

    .line 144
    .line 145
    iput v1, v0, Ljso;->s:I

    .line 146
    .line 147
    invoke-virtual {v0}, Ljso;->h()V

    .line 148
    .line 149
    .line 150
    iput-boolean v2, v0, Ljso;->w:Z

    .line 151
    .line 152
    iget-object v0, p0, Ljte;->l:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 153
    .line 154
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->clearAnimation()V

    .line 155
    .line 156
    .line 157
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->J()V

    .line 158
    .line 159
    .line 160
    iget-object v0, p0, Ljte;->r:Lycb;

    .line 161
    .line 162
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 163
    .line 164
    .line 165
    iput-object v4, p0, Ljte;->r:Lycb;

    .line 166
    .line 167
    iget-object v0, p0, Ljte;->s:Lycb;

    .line 168
    .line 169
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 170
    .line 171
    .line 172
    iput-object v4, p0, Ljte;->s:Lycb;

    .line 173
    .line 174
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 5

    .line 1
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    iget v0, p1, Lqey;->c:I

    .line 8
    .line 9
    const/16 v1, -0x2714

    .line 10
    .line 11
    if-ne v0, v1, :cond_0

    .line 12
    .line 13
    iget-object v0, p0, Ljte;->c:Lpnq;

    .line 14
    .line 15
    iget-object v1, p0, Ljte;->j:Landroid/content/Context;

    .line 16
    .line 17
    iget-object p0, p0, Ljte;->f:Ljava/lang/String;

    .line 18
    .line 19
    const-string v2, "query"

    .line 20
    .line 21
    sget-object v3, Lojw;->b:Lojw;

    .line 22
    .line 23
    const-string v4, "activation_source"

    .line 24
    .line 25
    invoke-static {v2, p0, v4, v3}, Lwze;->l(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    invoke-static {v1, p1, p0}, Lccz;->P(Landroid/content/Context;Lqey;Ljava/util/Map;)Lojj;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    invoke-interface {v0, p0}, Lpnq;->O(Lojj;)V

    .line 34
    .line 35
    .line 36
    const/4 p0, 0x1

    .line 37
    goto :goto_0

    .line 38
    :cond_0
    const/4 p0, 0x0

    .line 39
    :goto_0
    return p0
.end method

.method public final synthetic n()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic o()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
