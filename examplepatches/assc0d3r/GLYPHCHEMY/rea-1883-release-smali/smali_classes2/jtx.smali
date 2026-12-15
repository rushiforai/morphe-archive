.class public final Ljtx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lgzx;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lpnq;

.field public final c:Ljto;

.field public final d:Lqhw;

.field public e:Ljava/lang/String;

.field public f:Lhdw;

.field public g:Z

.field public final h:Ldis;

.field private final i:Landroid/content/Context;

.field private final j:Lgzw;

.field private final k:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

.field private final l:Lqzm;

.field private m:Lycb;

.field private n:Lycb;

.field private final o:Lizl;

.field private final p:Lhax;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/sticker/StickerSimplifiedKeyboardPeer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljtx;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lpnq;Lgzw;Lgxq;Lqzm;Lhax;Ldis;Llhc;Lqhw;)V
    .locals 10

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const-string v0, ""

    .line 5
    .line 6
    iput-object v0, p0, Ljtx;->e:Ljava/lang/String;

    .line 7
    .line 8
    sget-object v0, Lhdw;->a:Lhdw;

    .line 9
    .line 10
    iput-object v0, p0, Ljtx;->f:Lhdw;

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    iput-boolean v0, p0, Ljtx;->g:Z

    .line 14
    .line 15
    iput-object p1, p0, Ljtx;->i:Landroid/content/Context;

    .line 16
    .line 17
    iput-object p3, p0, Ljtx;->j:Lgzw;

    .line 18
    .line 19
    invoke-virtual {p4}, Lgxq;->a()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    iput-object v0, p0, Ljtx;->k:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 24
    .line 25
    new-instance v0, Lizl;

    .line 26
    .line 27
    invoke-interface {p3}, Lgzw;->o()Lqge;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    invoke-direct {v0, v1}, Lizl;-><init>(Lqge;)V

    .line 32
    .line 33
    .line 34
    iput-object v0, p0, Ljtx;->o:Lizl;

    .line 35
    .line 36
    iput-object p5, p0, Ljtx;->l:Lqzm;

    .line 37
    .line 38
    iput-object p2, p0, Ljtx;->b:Lpnq;

    .line 39
    .line 40
    move-object/from16 p5, p6

    .line 41
    .line 42
    iput-object p5, p0, Ljtx;->p:Lhax;

    .line 43
    .line 44
    move-object/from16 p5, p7

    .line 45
    .line 46
    iput-object p5, p0, Ljtx;->h:Ldis;

    .line 47
    .line 48
    move-object/from16 p5, p8

    .line 49
    .line 50
    iget-object p5, p5, Llhc;->a:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast p5, Lvet;

    .line 53
    .line 54
    iget-object v0, p5, Lvet;->c:Ljava/lang/Object;

    .line 55
    .line 56
    check-cast v0, Lqzt;

    .line 57
    .line 58
    invoke-virtual {v0}, Lqzt;->a()Lqzm;

    .line 59
    .line 60
    .line 61
    move-result-object v5

    .line 62
    iget-object v0, p5, Lvet;->e:Ljava/lang/Object;

    .line 63
    .line 64
    check-cast v0, Lqzt;

    .line 65
    .line 66
    invoke-virtual {v0}, Lqzt;->a()Lqzm;

    .line 67
    .line 68
    .line 69
    move-result-object v6

    .line 70
    iget-object v0, p5, Lvet;->a:Ljava/lang/Object;

    .line 71
    .line 72
    check-cast v0, Lgtu;

    .line 73
    .line 74
    invoke-virtual {v0}, Lgtu;->a()Lgtt;

    .line 75
    .line 76
    .line 77
    move-result-object v7

    .line 78
    iget-object v0, p5, Lvet;->b:Ljava/lang/Object;

    .line 79
    .line 80
    check-cast v0, Lgtp;

    .line 81
    .line 82
    invoke-virtual {v0}, Lgtp;->a()Lgto;

    .line 83
    .line 84
    .line 85
    move-result-object v8

    .line 86
    iget-object p5, p5, Lvet;->d:Ljava/lang/Object;

    .line 87
    .line 88
    invoke-static {}, Lppx;->a()Lqhw;

    .line 89
    .line 90
    .line 91
    move-result-object v9

    .line 92
    new-instance v0, Ljto;

    .line 93
    .line 94
    move-object v1, p1

    .line 95
    move-object v2, p2

    .line 96
    move-object v3, p3

    .line 97
    move-object v4, p4

    .line 98
    invoke-direct/range {v0 .. v9}, Ljto;-><init>(Landroid/content/Context;Lpnq;Lgzw;Lgxq;Lqzm;Lqzm;Lgtt;Lgto;Lqhw;)V

    .line 99
    .line 100
    .line 101
    iput-object v0, p0, Ljtx;->c:Ljto;

    .line 102
    .line 103
    move-object/from16 p1, p9

    .line 104
    .line 105
    iput-object p1, p0, Ljtx;->d:Lqhw;

    .line 106
    .line 107
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/String;
    .locals 1

    .line 1
    iget-object p0, p0, Ljtx;->i:Landroid/content/Context;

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
    iput-object p1, p0, Ljtx;->e:Ljava/lang/String;

    .line 2
    .line 3
    iget-object v0, p0, Ljtx;->c:Ljto;

    .line 4
    .line 5
    iput-object p1, v0, Ljto;->p:Ljava/lang/String;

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
    iget-object p0, p0, Ljtx;->j:Lgzw;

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

.method public final c()V
    .locals 5

    .line 1
    iget-object v0, p0, Ljtx;->n:Lycb;

    .line 2
    .line 3
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Ljtx;->c:Ljto;

    .line 7
    .line 8
    invoke-virtual {v0}, Ljto;->m()V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Ljtx;->p:Lhax;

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
    new-instance v1, Ljfh;

    .line 27
    .line 28
    const/16 v2, 0x10

    .line 29
    .line 30
    invoke-direct {v1, p0, v2}, Ljfh;-><init>(Ljava/lang/Object;I)V

    .line 31
    .line 32
    .line 33
    sget-object v2, Lnqi;->b:Lnqi;

    .line 34
    .line 35
    invoke-virtual {v0, v1, v2}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    new-instance v1, Lorv;

    .line 40
    .line 41
    invoke-direct {v1}, Lorv;-><init>()V

    .line 42
    .line 43
    .line 44
    iget-object v3, p0, Ljtx;->j:Lgzw;

    .line 45
    .line 46
    iput-object v3, v1, Lorv;->b:Lcdh;

    .line 47
    .line 48
    new-instance v3, Ljtw;

    .line 49
    .line 50
    invoke-direct {v3, p0}, Ljtw;-><init>(Ljtx;)V

    .line 51
    .line 52
    .line 53
    invoke-virtual {v1, v3}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 54
    .line 55
    .line 56
    new-instance v3, Ljpy;

    .line 57
    .line 58
    const/16 v4, 0xe

    .line 59
    .line 60
    invoke-direct {v3, p0, v4}, Ljpy;-><init>(Ljava/lang/Object;I)V

    .line 61
    .line 62
    .line 63
    invoke-virtual {v1, v3}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 64
    .line 65
    .line 66
    iput-object v2, v1, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 67
    .line 68
    invoke-virtual {v1}, Lorv;->a()Lorh;

    .line 69
    .line 70
    .line 71
    move-result-object v1

    .line 72
    invoke-virtual {v0, v1}, Lorm;->E(Lorh;)V

    .line 73
    .line 74
    .line 75
    iput-object v0, p0, Ljtx;->n:Lycb;

    .line 76
    .line 77
    return-void
.end method

.method public final close()V
    .locals 0

    .line 1
    iget-object p0, p0, Ljtx;->c:Ljto;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljto;->close()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final d(Ljava/lang/String;)V
    .locals 5

    .line 1
    iget-object v0, p0, Ljtx;->m:Lycb;

    .line 2
    .line 3
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Ljtx;->c:Ljto;

    .line 7
    .line 8
    invoke-virtual {v0}, Ljto;->m()V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Ljtx;->p:Lhax;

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
    iget-object v3, p0, Ljtx;->j:Lgzw;

    .line 31
    .line 32
    iput-object v3, v2, Lorv;->b:Lcdh;

    .line 33
    .line 34
    new-instance v3, Lgnr;

    .line 35
    .line 36
    const/16 v4, 0xb

    .line 37
    .line 38
    invoke-direct {v3, p0, p1, v0, v4}, Lgnr;-><init>(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;I)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v2, v3}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 42
    .line 43
    .line 44
    new-instance v0, Ljle;

    .line 45
    .line 46
    const/4 v3, 0x6

    .line 47
    invoke-direct {v0, p0, p1, v3}, Ljle;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 48
    .line 49
    .line 50
    invoke-virtual {v2, v0}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 51
    .line 52
    .line 53
    sget-object p1, Lnqi;->b:Lnqi;

    .line 54
    .line 55
    iput-object p1, v2, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 56
    .line 57
    invoke-virtual {v2}, Lorv;->a()Lorh;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    invoke-virtual {v1, p1}, Lorm;->E(Lorh;)V

    .line 62
    .line 63
    .line 64
    iput-object v1, p0, Ljtx;->m:Lycb;

    .line 65
    .line 66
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
    .locals 1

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
    invoke-virtual {p0}, Ljtx;->c()V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-virtual {p0, p1}, Ljtx;->d(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    :goto_0
    return-void
.end method

.method public final g(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Object;)V
    .locals 9

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Ljtx;->g:Z

    .line 3
    .line 4
    invoke-static {p2}, Lccz;->D(Ljava/lang/Object;)Lhdw;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    iput-object v1, p0, Ljtx;->f:Lhdw;

    .line 9
    .line 10
    iget-object v3, p0, Ljtx;->k:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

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
    instance-of v2, v1, Lcom/google/android/apps/inputmethod/libs/expression/navbar/FixedHeightNavigationRow;

    .line 20
    .line 21
    if-eqz v2, :cond_0

    .line 22
    .line 23
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/expression/navbar/FixedHeightNavigationRow;

    .line 24
    .line 25
    iget-object v2, p0, Ljtx;->b:Lpnq;

    .line 26
    .line 27
    invoke-interface {v2}, Lpnq;->ay()Z

    .line 28
    .line 29
    .line 30
    move-result v2

    .line 31
    invoke-virtual {v1, v2}, Lcom/google/android/apps/inputmethod/libs/expression/navbar/FixedHeightNavigationRow;->b(I)V

    .line 32
    .line 33
    .line 34
    :cond_0
    iget-object v1, p0, Ljtx;->o:Lizl;

    .line 35
    .line 36
    iget-object v2, p0, Ljtx;->b:Lpnq;

    .line 37
    .line 38
    invoke-interface {v2}, Lpnq;->as()Z

    .line 39
    .line 40
    .line 41
    move-result v4

    .line 42
    new-instance v5, Ljpy;

    .line 43
    .line 44
    const/16 v6, 0xf

    .line 45
    .line 46
    invoke-direct {v5, p0, v6}, Ljpy;-><init>(Ljava/lang/Object;I)V

    .line 47
    .line 48
    .line 49
    new-instance v7, Ljng;

    .line 50
    .line 51
    const/4 v6, 0x6

    .line 52
    invoke-direct {v7, p0, v6}, Ljng;-><init>(Ljava/lang/Object;I)V

    .line 53
    .line 54
    .line 55
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    new-instance v8, Ljng;

    .line 59
    .line 60
    const/4 v6, 0x7

    .line 61
    invoke-direct {v8, v2, v6}, Ljng;-><init>(Ljava/lang/Object;I)V

    .line 62
    .line 63
    .line 64
    move-object v2, p1

    .line 65
    move-object v6, p2

    .line 66
    invoke-virtual/range {v1 .. v8}, Lizl;->a(Landroid/view/inputmethod/EditorInfo;Landroid/view/View;ZLjava/util/function/Consumer;Ljava/lang/Object;Ljava/util/function/Supplier;Ljava/util/function/Supplier;)V

    .line 67
    .line 68
    .line 69
    iget-object p1, p0, Ljtx;->l:Lqzm;

    .line 70
    .line 71
    const-class p2, Lcom/google/android/apps/inputmethod/libs/expression/extension/IStickerExtension;

    .line 72
    .line 73
    invoke-static {p1, p2}, Lgzo;->b(Lqzm;Ljava/lang/Class;)V

    .line 74
    .line 75
    .line 76
    invoke-static {v6}, Lccz;->L(Ljava/lang/Object;)Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object p1

    .line 80
    invoke-virtual {p0, p1}, Ljtx;->b(Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    sget-object p2, Lojw;->b:Lojw;

    .line 84
    .line 85
    invoke-static {v6, p2}, Lccz;->F(Ljava/lang/Object;Lojw;)Lojw;

    .line 86
    .line 87
    .line 88
    move-result-object p2

    .line 89
    iget-object v1, p0, Ljtx;->c:Ljto;

    .line 90
    .line 91
    iget-object v2, p0, Ljtx;->f:Lhdw;

    .line 92
    .line 93
    sget-object v3, Lnev;->a:Lnev;

    .line 94
    .line 95
    invoke-virtual {v1, v3}, Ljto;->h(Lnev;)V

    .line 96
    .line 97
    .line 98
    iput-boolean v0, v1, Ljto;->r:Z

    .line 99
    .line 100
    iput-object p2, v1, Ljto;->q:Lojw;

    .line 101
    .line 102
    iget-object v3, v1, Ljto;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 103
    .line 104
    iget-object v4, v1, Ljto;->h:Landroid/support/v7/widget/GridLayoutManager;

    .line 105
    .line 106
    invoke-virtual {v3, v4}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 107
    .line 108
    .line 109
    iget-object v4, v1, Ljto;->g:Lreh;

    .line 110
    .line 111
    invoke-virtual {v3, v4}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 112
    .line 113
    .line 114
    iget-object v4, v1, Ljto;->w:Ljz;

    .line 115
    .line 116
    invoke-virtual {v3, v4}, Landroid/support/v7/widget/RecyclerView;->aC(Ljz;)V

    .line 117
    .line 118
    .line 119
    iget-object v1, v1, Ljto;->e:Lgor;

    .line 120
    .line 121
    invoke-virtual {v1}, Lgor;->a()V

    .line 122
    .line 123
    .line 124
    sget-object v1, Lhdw;->a:Lhdw;

    .line 125
    .line 126
    invoke-static {v2, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 127
    .line 128
    .line 129
    move-result v1

    .line 130
    if-nez v1, :cond_1

    .line 131
    .line 132
    iget-object v1, v2, Lhdw;->c:Lwrk;

    .line 133
    .line 134
    :cond_1
    invoke-virtual {p0, p1}, Ljtx;->e(Ljava/lang/String;)V

    .line 135
    .line 136
    .line 137
    sget-object v1, Lojw;->c:Lojw;

    .line 138
    .line 139
    if-eq p2, v1, :cond_3

    .line 140
    .line 141
    iget-object v1, p0, Ljtx;->d:Lqhw;

    .line 142
    .line 143
    sget-object v2, Lgyn;->r:Lgyn;

    .line 144
    .line 145
    sget-object v3, Lxqp;->a:Lxqp;

    .line 146
    .line 147
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 148
    .line 149
    .line 150
    move-result-object v3

    .line 151
    invoke-virtual {v3}, Laawz;->O()V

    .line 152
    .line 153
    .line 154
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 155
    .line 156
    check-cast v4, Lxqp;

    .line 157
    .line 158
    const/4 v5, 0x3

    .line 159
    iput v5, v4, Lxqp;->c:I

    .line 160
    .line 161
    iget v5, v4, Lxqp;->b:I

    .line 162
    .line 163
    const/4 v6, 0x1

    .line 164
    or-int/2addr v5, v6

    .line 165
    iput v5, v4, Lxqp;->b:I

    .line 166
    .line 167
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 168
    .line 169
    .line 170
    move-result v4

    .line 171
    if-eqz v4, :cond_2

    .line 172
    .line 173
    sget-object v4, Lxqo;->b:Lxqo;

    .line 174
    .line 175
    goto :goto_0

    .line 176
    :cond_2
    sget-object v4, Lxqo;->c:Lxqo;

    .line 177
    .line 178
    :goto_0
    invoke-virtual {v3}, Laawz;->O()V

    .line 179
    .line 180
    .line 181
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 182
    .line 183
    check-cast v5, Lxqp;

    .line 184
    .line 185
    iget v4, v4, Lxqo;->w:I

    .line 186
    .line 187
    iput v4, v5, Lxqp;->d:I

    .line 188
    .line 189
    iget v4, v5, Lxqp;->b:I

    .line 190
    .line 191
    or-int/lit8 v4, v4, 0x2

    .line 192
    .line 193
    iput v4, v5, Lxqp;->b:I

    .line 194
    .line 195
    invoke-static {p2}, Lgyo;->a(Lojw;)I

    .line 196
    .line 197
    .line 198
    move-result p2

    .line 199
    invoke-virtual {v3}, Laawz;->O()V

    .line 200
    .line 201
    .line 202
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 203
    .line 204
    check-cast v4, Lxqp;

    .line 205
    .line 206
    add-int/lit8 p2, p2, -0x1

    .line 207
    .line 208
    iput p2, v4, Lxqp;->e:I

    .line 209
    .line 210
    iget p2, v4, Lxqp;->b:I

    .line 211
    .line 212
    or-int/lit8 p2, p2, 0x4

    .line 213
    .line 214
    iput p2, v4, Lxqp;->b:I

    .line 215
    .line 216
    invoke-virtual {v3}, Laawz;->O()V

    .line 217
    .line 218
    .line 219
    iget-object p2, v3, Laawz;->b:Laaxe;

    .line 220
    .line 221
    check-cast p2, Lxqp;

    .line 222
    .line 223
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 224
    .line 225
    .line 226
    iget v4, p2, Lxqp;->b:I

    .line 227
    .line 228
    or-int/lit16 v4, v4, 0x400

    .line 229
    .line 230
    iput v4, p2, Lxqp;->b:I

    .line 231
    .line 232
    iput-object p1, p2, Lxqp;->l:Ljava/lang/String;

    .line 233
    .line 234
    iget-object p0, p0, Ljtx;->i:Landroid/content/Context;

    .line 235
    .line 236
    invoke-static {p0}, Lgqi;->ae(Landroid/content/Context;)Lfxa;

    .line 237
    .line 238
    .line 239
    move-result-object p0

    .line 240
    invoke-interface {p0}, Lfxa;->d()I

    .line 241
    .line 242
    .line 243
    move-result p0

    .line 244
    invoke-virtual {v3}, Laawz;->O()V

    .line 245
    .line 246
    .line 247
    iget-object p1, v3, Laawz;->b:Laaxe;

    .line 248
    .line 249
    check-cast p1, Lxqp;

    .line 250
    .line 251
    add-int/lit8 p0, p0, -0x1

    .line 252
    .line 253
    iput p0, p1, Lxqp;->o:I

    .line 254
    .line 255
    iget p0, p1, Lxqp;->b:I

    .line 256
    .line 257
    or-int/lit16 p0, p0, 0x2000

    .line 258
    .line 259
    iput p0, p1, Lxqp;->b:I

    .line 260
    .line 261
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 262
    .line 263
    .line 264
    move-result-object p0

    .line 265
    new-array p1, v6, [Ljava/lang/Object;

    .line 266
    .line 267
    aput-object p0, p1, v0

    .line 268
    .line 269
    invoke-interface {v1, v2, p1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 270
    .line 271
    .line 272
    :cond_3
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
    .locals 5

    .line 1
    sget-object v0, Lgyn;->aj:Lgyn;

    .line 2
    .line 3
    iget-boolean v1, p0, Ljtx;->g:Z

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, 0x0

    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    iget-object v1, p0, Ljtx;->c:Ljto;

    .line 10
    .line 11
    iget-boolean v1, v1, Ljto;->r:Z

    .line 12
    .line 13
    if-nez v1, :cond_0

    .line 14
    .line 15
    move v1, v3

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    move v1, v2

    .line 18
    :goto_0
    iget-object v4, p0, Ljtx;->d:Lqhw;

    .line 19
    .line 20
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    new-array v2, v2, [Ljava/lang/Object;

    .line 25
    .line 26
    aput-object v1, v2, v3

    .line 27
    .line 28
    invoke-interface {v4, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    iput-boolean v3, p0, Ljtx;->g:Z

    .line 32
    .line 33
    sget-object v0, Lhdw;->a:Lhdw;

    .line 34
    .line 35
    iput-object v0, p0, Ljtx;->f:Lhdw;

    .line 36
    .line 37
    iget-object v0, p0, Ljtx;->c:Ljto;

    .line 38
    .line 39
    sget-object v1, Lnev;->a:Lnev;

    .line 40
    .line 41
    invoke-virtual {v0, v1}, Ljto;->h(Lnev;)V

    .line 42
    .line 43
    .line 44
    iget-object v1, v0, Ljto;->y:Lmbk;

    .line 45
    .line 46
    invoke-virtual {v1}, Lmbk;->n()V

    .line 47
    .line 48
    .line 49
    sget-object v1, Ljtn;->a:Ljtn;

    .line 50
    .line 51
    invoke-virtual {v0, v1}, Ljto;->i(Ljtn;)V

    .line 52
    .line 53
    .line 54
    iget-object v1, v0, Ljto;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 55
    .line 56
    iget-object v2, v0, Ljto;->w:Ljz;

    .line 57
    .line 58
    invoke-virtual {v1, v2}, Landroid/support/v7/widget/RecyclerView;->aD(Ljz;)V

    .line 59
    .line 60
    .line 61
    const/4 v2, 0x0

    .line 62
    invoke-virtual {v1, v2}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 63
    .line 64
    .line 65
    invoke-virtual {v1, v2}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 66
    .line 67
    .line 68
    iget-object v1, v0, Ljto;->l:Lres;

    .line 69
    .line 70
    invoke-virtual {v1}, Lres;->e()V

    .line 71
    .line 72
    .line 73
    sget-object v1, Lhbm;->a:Lhbm;

    .line 74
    .line 75
    iput-object v1, v0, Ljto;->o:Lhbm;

    .line 76
    .line 77
    iput-object v2, v0, Ljto;->v:Lgzz;

    .line 78
    .line 79
    sget-object v1, Lxed;->a:Lwyx;

    .line 80
    .line 81
    iput-object v1, v0, Ljto;->t:Lwyx;

    .line 82
    .line 83
    iput-boolean v3, v0, Ljto;->r:Z

    .line 84
    .line 85
    iget-object v0, v0, Ljto;->e:Lgor;

    .line 86
    .line 87
    invoke-virtual {v0}, Lgor;->b()V

    .line 88
    .line 89
    .line 90
    iget-object v0, p0, Ljtx;->k:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 91
    .line 92
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->clearAnimation()V

    .line 93
    .line 94
    .line 95
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->J()V

    .line 96
    .line 97
    .line 98
    iget-object v0, p0, Ljtx;->m:Lycb;

    .line 99
    .line 100
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 101
    .line 102
    .line 103
    iput-object v2, p0, Ljtx;->m:Lycb;

    .line 104
    .line 105
    iget-object v0, p0, Ljtx;->n:Lycb;

    .line 106
    .line 107
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 108
    .line 109
    .line 110
    iput-object v2, p0, Ljtx;->n:Lycb;

    .line 111
    .line 112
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
    iget-object v0, p0, Ljtx;->b:Lpnq;

    .line 14
    .line 15
    iget-object v1, p0, Ljtx;->i:Landroid/content/Context;

    .line 16
    .line 17
    iget-object p0, p0, Ljtx;->e:Ljava/lang/String;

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
