.class public final Ljty;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lgzx;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lpnq;

.field public final c:Ljuf;

.field public final d:Ljrt;

.field public e:Ljava/lang/String;

.field public f:Lhdw;

.field public g:Z

.field public final h:Ldis;

.field private final i:Landroid/content/Context;

.field private final j:Lgzw;

.field private final k:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

.field private final l:Lqzm;

.field private final m:Lhba;

.field private final n:Lqhw;

.field private o:Lycb;

.field private p:Lycb;

.field private final q:Lizl;

.field private final r:Lhax;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/sticker/StickerTabletKeyboardPeer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljty;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lpnq;Lgzw;Lgxq;Lqzm;Lhax;Lhba;Ldis;Llhc;Lqhw;Ljrt;)V
    .locals 12

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string v0, ""

    iput-object v0, p0, Ljty;->e:Ljava/lang/String;

    sget-object v0, Lhdw;->a:Lhdw;

    iput-object v0, p0, Ljty;->f:Lhdw;

    iput-object p1, p0, Ljty;->i:Landroid/content/Context;

    move-object v3, p3

    iput-object v3, p0, Ljty;->j:Lgzw;

    .line 2
    invoke-virtual/range {p4 .. p4}, Lgxq;->a()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    move-result-object v0

    iput-object v0, p0, Ljty;->k:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    new-instance v0, Lizl;

    invoke-interface {p3}, Lgzw;->o()Lqge;

    move-result-object v2

    invoke-direct {v0, v2}, Lizl;-><init>(Lqge;)V

    iput-object v0, p0, Ljty;->q:Lizl;

    move-object/from16 v0, p5

    iput-object v0, p0, Ljty;->l:Lqzm;

    iput-object p2, p0, Ljty;->b:Lpnq;

    move-object/from16 v0, p6

    iput-object v0, p0, Ljty;->r:Lhax;

    move-object/from16 v0, p7

    iput-object v0, p0, Ljty;->m:Lhba;

    move-object/from16 v0, p8

    iput-object v0, p0, Ljty;->h:Ldis;

    move-object/from16 v0, p9

    iget-object v0, v0, Llhc;->a:Ljava/lang/Object;

    check-cast v0, Luww;

    iget-object v4, v0, Luww;->b:Ljava/lang/Object;

    check-cast v4, Lqzt;

    .line 3
    invoke-virtual {v4}, Lqzt;->a()Lqzm;

    move-result-object v5

    iget-object v4, v0, Luww;->g:Ljava/lang/Object;

    check-cast v4, Lgtu;

    .line 4
    invoke-virtual {v4}, Lgtu;->a()Lgtt;

    move-result-object v6

    iget-object v4, v0, Luww;->d:Ljava/lang/Object;

    check-cast v4, Lhaz;

    .line 5
    invoke-virtual {v4}, Lhaz;->a()Ldis;

    move-result-object v7

    iget-object v4, v0, Luww;->f:Ljava/lang/Object;

    new-instance v8, Lhba;

    invoke-direct {v8}, Lhba;-><init>()V

    iget-object v4, v0, Luww;->e:Ljava/lang/Object;

    check-cast v4, Lgtp;

    .line 6
    invoke-virtual {v4}, Lgtp;->a()Lgto;

    move-result-object v9

    iget-object v4, v0, Luww;->c:Ljava/lang/Object;

    .line 7
    invoke-static {}, Lppx;->a()Lqhw;

    move-result-object v10

    iget-object v0, v0, Luww;->a:Ljava/lang/Object;

    check-cast v0, Ljru;

    .line 8
    invoke-virtual {v0}, Ljru;->a()Ljrt;

    move-result-object v11

    new-instance v0, Ljuf;

    move-object v1, p1

    move-object v2, p2

    move-object/from16 v4, p4

    .line 9
    invoke-direct/range {v0 .. v11}, Ljuf;-><init>(Landroid/content/Context;Lpnq;Lgzw;Lgxq;Lqzm;Lgtt;Ldis;Lhba;Lgto;Lqhw;Ljrt;)V

    iput-object v0, p0, Ljty;->c:Ljuf;

    move-object/from16 v0, p10

    iput-object v0, p0, Ljty;->n:Lqhw;

    move-object/from16 v0, p11

    iput-object v0, p0, Ljty;->d:Ljrt;

    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/String;
    .locals 1

    .line 1
    iget-object p0, p0, Ljty;->i:Landroid/content/Context;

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
    iput-object p1, p0, Ljty;->e:Ljava/lang/String;

    .line 2
    .line 3
    iget-object v0, p0, Ljty;->c:Ljuf;

    .line 4
    .line 5
    iput-object p1, v0, Ljuf;->t:Ljava/lang/String;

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
    iget-object p0, p0, Ljty;->j:Lgzw;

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

.method public final c(Ljava/lang/String;)V
    .locals 5

    .line 1
    iget-object v0, p0, Ljty;->p:Lycb;

    .line 2
    .line 3
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Ljty;->c:Ljuf;

    .line 7
    .line 8
    invoke-virtual {v0}, Ljuf;->r()V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Ljty;->r:Lhax;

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
    iget-object v2, p0, Ljty;->m:Lhba;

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
    const/16 v4, 0x9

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
    iget-object v3, p0, Ljty;->j:Lgzw;

    .line 63
    .line 64
    iput-object v3, v2, Lorv;->b:Lcdh;

    .line 65
    .line 66
    new-instance v3, Ljle;

    .line 67
    .line 68
    invoke-direct {v3, p0, p1, v4}, Ljle;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 69
    .line 70
    .line 71
    invoke-virtual {v2, v3}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 72
    .line 73
    .line 74
    new-instance v3, Ljle;

    .line 75
    .line 76
    const/16 v4, 0xa

    .line 77
    .line 78
    invoke-direct {v3, p0, p1, v4}, Ljle;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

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
    move-result-object p1

    .line 90
    invoke-virtual {v1, p1}, Lorm;->E(Lorh;)V

    .line 91
    .line 92
    .line 93
    iput-object v1, p0, Ljty;->p:Lycb;

    .line 94
    .line 95
    return-void
.end method

.method public final close()V
    .locals 0

    .line 1
    return-void
.end method

.method public final d(Ljava/lang/String;)V
    .locals 5

    .line 1
    iget-object v0, p0, Ljty;->o:Lycb;

    .line 2
    .line 3
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Ljty;->c:Ljuf;

    .line 7
    .line 8
    invoke-virtual {v0}, Ljuf;->r()V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Ljty;->r:Lhax;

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
    iget-object v3, p0, Ljty;->j:Lgzw;

    .line 31
    .line 32
    iput-object v3, v2, Lorv;->b:Lcdh;

    .line 33
    .line 34
    new-instance v3, Ljle;

    .line 35
    .line 36
    const/4 v4, 0x7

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
    const/16 v3, 0x8

    .line 46
    .line 47
    invoke-direct {v0, p0, p1, v3}, Ljle;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 48
    .line 49
    .line 50
    invoke-virtual {v2, v0}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 51
    .line 52
    .line 53
    sget-object v0, Lnqi;->b:Lnqi;

    .line 54
    .line 55
    iput-object v0, v2, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 56
    .line 57
    invoke-virtual {v2}, Lorv;->a()Lorh;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    invoke-virtual {v1, v0}, Lorm;->E(Lorh;)V

    .line 62
    .line 63
    .line 64
    iput-object v1, p0, Ljty;->o:Lycb;

    .line 65
    .line 66
    invoke-virtual {p0, p1}, Ljty;->c(Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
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
    .locals 3

    .line 1
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget-object v1, p0, Ljty;->c:Ljuf;

    .line 6
    .line 7
    const/4 v2, -0x1

    .line 8
    if-eqz v0, :cond_1

    .line 9
    .line 10
    iget-object p1, v1, Ljuf;->y:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 11
    .line 12
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->a()Lreh;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    if-eqz p1, :cond_0

    .line 17
    .line 18
    invoke-virtual {p1}, Lreh;->J()V

    .line 19
    .line 20
    .line 21
    :cond_0
    iput v2, v1, Ljuf;->r:I

    .line 22
    .line 23
    const/4 p1, 0x0

    .line 24
    invoke-virtual {p0, p1}, Ljty;->c(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_1
    iget-object v0, v1, Ljuf;->y:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 29
    .line 30
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->a()Lreh;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    if-eqz v0, :cond_2

    .line 35
    .line 36
    invoke-virtual {v0}, Lreh;->J()V

    .line 37
    .line 38
    .line 39
    :cond_2
    iput v2, v1, Ljuf;->r:I

    .line 40
    .line 41
    invoke-virtual {p0, p1}, Ljty;->d(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    :goto_0
    return-void
.end method

.method public final g(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Object;)V
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    iput-boolean v1, v0, Ljty;->g:Z

    .line 5
    .line 6
    invoke-static/range {p2 .. p2}, Lccz;->D(Ljava/lang/Object;)Lhdw;

    .line 7
    .line 8
    .line 9
    move-result-object v2

    .line 10
    iput-object v2, v0, Ljty;->f:Lhdw;

    .line 11
    .line 12
    iget-object v2, v0, Ljty;->b:Lpnq;

    .line 13
    .line 14
    invoke-interface {v2}, Lpnq;->as()Z

    .line 15
    .line 16
    .line 17
    move-result v6

    .line 18
    new-instance v7, Ljpy;

    .line 19
    .line 20
    const/16 v3, 0x10

    .line 21
    .line 22
    invoke-direct {v7, v0, v3}, Ljpy;-><init>(Ljava/lang/Object;I)V

    .line 23
    .line 24
    .line 25
    new-instance v9, Ljng;

    .line 26
    .line 27
    const/16 v3, 0x8

    .line 28
    .line 29
    invoke-direct {v9, v0, v3}, Ljng;-><init>(Ljava/lang/Object;I)V

    .line 30
    .line 31
    .line 32
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    new-instance v10, Ljng;

    .line 36
    .line 37
    const/16 v3, 0x9

    .line 38
    .line 39
    invoke-direct {v10, v2, v3}, Ljng;-><init>(Ljava/lang/Object;I)V

    .line 40
    .line 41
    .line 42
    iget-object v5, v0, Ljty;->k:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 43
    .line 44
    iget-object v3, v0, Ljty;->q:Lizl;

    .line 45
    .line 46
    move-object/from16 v4, p1

    .line 47
    .line 48
    move-object/from16 v8, p2

    .line 49
    .line 50
    invoke-virtual/range {v3 .. v10}, Lizl;->a(Landroid/view/inputmethod/EditorInfo;Landroid/view/View;ZLjava/util/function/Consumer;Ljava/lang/Object;Ljava/util/function/Supplier;Ljava/util/function/Supplier;)V

    .line 51
    .line 52
    .line 53
    iget-object v3, v0, Ljty;->l:Lqzm;

    .line 54
    .line 55
    const-class v4, Lcom/google/android/apps/inputmethod/libs/expression/extension/IStickerExtension;

    .line 56
    .line 57
    invoke-static {v3, v4}, Lgzo;->b(Lqzm;Ljava/lang/Class;)V

    .line 58
    .line 59
    .line 60
    invoke-static/range {p2 .. p2}, Lccz;->L(Ljava/lang/Object;)Ljava/lang/String;

    .line 61
    .line 62
    .line 63
    move-result-object v3

    .line 64
    invoke-virtual {v0, v3}, Ljty;->b(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    sget-object v4, Lojw;->b:Lojw;

    .line 68
    .line 69
    invoke-static {v8, v4}, Lccz;->F(Ljava/lang/Object;Lojw;)Lojw;

    .line 70
    .line 71
    .line 72
    move-result-object v4

    .line 73
    iget-object v6, v0, Ljty;->c:Ljuf;

    .line 74
    .line 75
    iput-boolean v1, v6, Ljuf;->D:Z

    .line 76
    .line 77
    iput-object v4, v6, Ljuf;->u:Lojw;

    .line 78
    .line 79
    sget-object v7, Lnev;->a:Lnev;

    .line 80
    .line 81
    invoke-virtual {v6, v7}, Ljuf;->o(Lnev;)V

    .line 82
    .line 83
    .line 84
    new-instance v7, Ljnk;

    .line 85
    .line 86
    const/16 v8, 0xe

    .line 87
    .line 88
    invoke-direct {v7, v6, v8}, Ljnk;-><init>(Ljava/lang/Object;I)V

    .line 89
    .line 90
    .line 91
    iput-object v7, v6, Ljuf;->z:Ljava/lang/Runnable;

    .line 92
    .line 93
    new-instance v7, Landroid/support/v7/widget/GridLayoutManager;

    .line 94
    .line 95
    const/4 v8, 0x1

    .line 96
    const/4 v9, 0x0

    .line 97
    invoke-direct {v7, v8, v9}, Landroid/support/v7/widget/GridLayoutManager;-><init>(I[B)V

    .line 98
    .line 99
    .line 100
    iget-object v10, v6, Ljuf;->y:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 101
    .line 102
    invoke-virtual {v10, v7}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 103
    .line 104
    .line 105
    new-instance v7, Lwza;

    .line 106
    .line 107
    const/4 v11, 0x4

    .line 108
    invoke-direct {v7, v11}, Lwza;-><init>(I)V

    .line 109
    .line 110
    .line 111
    new-instance v12, Ljqg;

    .line 112
    .line 113
    const/16 v13, 0x11

    .line 114
    .line 115
    invoke-direct {v12, v6, v13}, Ljqg;-><init>(Ljava/lang/Object;I)V

    .line 116
    .line 117
    .line 118
    new-instance v13, Ljuh;

    .line 119
    .line 120
    iget-object v15, v6, Ljuf;->b:Landroid/content/Context;

    .line 121
    .line 122
    invoke-direct {v13, v15, v12}, Ljuh;-><init>(Landroid/content/Context;Ljava/util/function/BiConsumer;)V

    .line 123
    .line 124
    .line 125
    new-instance v12, Lpqu;

    .line 126
    .line 127
    invoke-direct {v12}, Lpqu;-><init>()V

    .line 128
    .line 129
    .line 130
    new-instance v14, Ljtz;

    .line 131
    .line 132
    move/from16 v20, v1

    .line 133
    .line 134
    const/4 v1, 0x3

    .line 135
    invoke-direct {v14, v1}, Ljtz;-><init>(I)V

    .line 136
    .line 137
    .line 138
    invoke-virtual {v12, v14}, Lpqu;->g(Lwqz;)V

    .line 139
    .line 140
    .line 141
    sget-object v14, Ljuj;->a:Ljuj;

    .line 142
    .line 143
    move/from16 p1, v11

    .line 144
    .line 145
    const v11, 0x7f0e0056

    .line 146
    .line 147
    .line 148
    invoke-virtual {v12, v14, v11, v13}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 149
    .line 150
    .line 151
    sget-object v11, Ljuj;->b:Ljuj;

    .line 152
    .line 153
    const v14, 0x7f0e0057

    .line 154
    .line 155
    .line 156
    invoke-virtual {v12, v11, v14, v13}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 157
    .line 158
    .line 159
    sget-object v11, Ljuj;->c:Ljuj;

    .line 160
    .line 161
    const v14, 0x7f0e0055

    .line 162
    .line 163
    .line 164
    invoke-virtual {v12, v11, v14, v13}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 165
    .line 166
    .line 167
    invoke-virtual {v12}, Lpqu;->b()Lrfc;

    .line 168
    .line 169
    .line 170
    move-result-object v11

    .line 171
    const-class v12, Ljrz;

    .line 172
    .line 173
    invoke-virtual {v7, v12, v11}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 174
    .line 175
    .line 176
    invoke-static {v7, v15, v9}, Lrfl;->b(Lwza;Landroid/content/Context;Lmg;)Lreh;

    .line 177
    .line 178
    .line 179
    move-result-object v7

    .line 180
    invoke-virtual {v10, v7}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 181
    .line 182
    .line 183
    iget-object v7, v6, Ljuf;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 184
    .line 185
    iget-object v9, v6, Ljuf;->e:Ljwy;

    .line 186
    .line 187
    invoke-virtual {v7, v9}, Lcql;->k(Lcqb;)V

    .line 188
    .line 189
    .line 190
    invoke-virtual {v7, v6}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->w(Ljwx;)V

    .line 191
    .line 192
    .line 193
    iget-object v7, v6, Ljuf;->w:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 194
    .line 195
    if-eqz v7, :cond_0

    .line 196
    .line 197
    iget-object v14, v6, Ljuf;->m:Ljxf;

    .line 198
    .line 199
    new-instance v9, Ljnk;

    .line 200
    .line 201
    const/16 v10, 0xf

    .line 202
    .line 203
    invoke-direct {v9, v6, v10}, Ljnk;-><init>(Ljava/lang/Object;I)V

    .line 204
    .line 205
    .line 206
    iget-object v10, v6, Ljuf;->A:Ljava/lang/Runnable;

    .line 207
    .line 208
    const/16 v19, 0x1

    .line 209
    .line 210
    move-object/from16 v16, v7

    .line 211
    .line 212
    move-object/from16 v17, v9

    .line 213
    .line 214
    move-object/from16 v18, v10

    .line 215
    .line 216
    invoke-virtual/range {v14 .. v19}, Ljxf;->b(Landroid/content/Context;Landroid/view/View;Ljava/lang/Runnable;Ljava/lang/Runnable;Z)V

    .line 217
    .line 218
    .line 219
    :cond_0
    iget-object v7, v6, Ljuf;->t:Ljava/lang/String;

    .line 220
    .line 221
    invoke-static {v7}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 222
    .line 223
    .line 224
    move-result v7

    .line 225
    if-nez v7, :cond_1

    .line 226
    .line 227
    iget-object v7, v6, Ljuf;->m:Ljxf;

    .line 228
    .line 229
    iget-object v9, v6, Ljuf;->t:Ljava/lang/String;

    .line 230
    .line 231
    invoke-virtual {v7, v9}, Ljxf;->e(Ljava/lang/String;)V

    .line 232
    .line 233
    .line 234
    goto :goto_0

    .line 235
    :cond_1
    iget-object v7, v6, Ljuf;->m:Ljxf;

    .line 236
    .line 237
    invoke-virtual {v7}, Ljxf;->d()V

    .line 238
    .line 239
    .line 240
    :goto_0
    new-instance v7, Ljnk;

    .line 241
    .line 242
    const/16 v9, 0xc

    .line 243
    .line 244
    invoke-direct {v7, v0, v9}, Ljnk;-><init>(Ljava/lang/Object;I)V

    .line 245
    .line 246
    .line 247
    iput-object v7, v6, Ljuf;->B:Ljava/lang/Runnable;

    .line 248
    .line 249
    new-instance v7, Ljnk;

    .line 250
    .line 251
    const/16 v9, 0xd

    .line 252
    .line 253
    invoke-direct {v7, v0, v9}, Ljnk;-><init>(Ljava/lang/Object;I)V

    .line 254
    .line 255
    .line 256
    new-instance v9, Liwx;

    .line 257
    .line 258
    const/16 v10, 0x12

    .line 259
    .line 260
    invoke-direct {v9, v6, v7, v10}, Liwx;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 261
    .line 262
    .line 263
    iput-object v9, v6, Ljuf;->A:Ljava/lang/Runnable;

    .line 264
    .line 265
    invoke-virtual {v0, v3}, Ljty;->e(Ljava/lang/String;)V

    .line 266
    .line 267
    .line 268
    sget-object v6, Lojw;->c:Lojw;

    .line 269
    .line 270
    if-eq v4, v6, :cond_3

    .line 271
    .line 272
    iget-object v6, v0, Ljty;->n:Lqhw;

    .line 273
    .line 274
    sget-object v7, Lgyn;->r:Lgyn;

    .line 275
    .line 276
    sget-object v9, Lxqp;->a:Lxqp;

    .line 277
    .line 278
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    .line 279
    .line 280
    .line 281
    move-result-object v9

    .line 282
    invoke-virtual {v9}, Laawz;->O()V

    .line 283
    .line 284
    .line 285
    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 286
    .line 287
    check-cast v10, Lxqp;

    .line 288
    .line 289
    iput v1, v10, Lxqp;->c:I

    .line 290
    .line 291
    iget v1, v10, Lxqp;->b:I

    .line 292
    .line 293
    or-int/2addr v1, v8

    .line 294
    iput v1, v10, Lxqp;->b:I

    .line 295
    .line 296
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 297
    .line 298
    .line 299
    move-result v1

    .line 300
    if-eqz v1, :cond_2

    .line 301
    .line 302
    sget-object v1, Lxqo;->b:Lxqo;

    .line 303
    .line 304
    goto :goto_1

    .line 305
    :cond_2
    sget-object v1, Lxqo;->c:Lxqo;

    .line 306
    .line 307
    :goto_1
    invoke-virtual {v9}, Laawz;->O()V

    .line 308
    .line 309
    .line 310
    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 311
    .line 312
    check-cast v10, Lxqp;

    .line 313
    .line 314
    iget v1, v1, Lxqo;->w:I

    .line 315
    .line 316
    iput v1, v10, Lxqp;->d:I

    .line 317
    .line 318
    iget v1, v10, Lxqp;->b:I

    .line 319
    .line 320
    or-int/lit8 v1, v1, 0x2

    .line 321
    .line 322
    iput v1, v10, Lxqp;->b:I

    .line 323
    .line 324
    invoke-static {v4}, Lgyo;->a(Lojw;)I

    .line 325
    .line 326
    .line 327
    move-result v1

    .line 328
    invoke-virtual {v9}, Laawz;->O()V

    .line 329
    .line 330
    .line 331
    iget-object v4, v9, Laawz;->b:Laaxe;

    .line 332
    .line 333
    check-cast v4, Lxqp;

    .line 334
    .line 335
    add-int/lit8 v1, v1, -0x1

    .line 336
    .line 337
    iput v1, v4, Lxqp;->e:I

    .line 338
    .line 339
    iget v1, v4, Lxqp;->b:I

    .line 340
    .line 341
    or-int/lit8 v1, v1, 0x4

    .line 342
    .line 343
    iput v1, v4, Lxqp;->b:I

    .line 344
    .line 345
    invoke-virtual {v9}, Laawz;->O()V

    .line 346
    .line 347
    .line 348
    iget-object v1, v9, Laawz;->b:Laaxe;

    .line 349
    .line 350
    check-cast v1, Lxqp;

    .line 351
    .line 352
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 353
    .line 354
    .line 355
    iget v4, v1, Lxqp;->b:I

    .line 356
    .line 357
    or-int/lit16 v4, v4, 0x400

    .line 358
    .line 359
    iput v4, v1, Lxqp;->b:I

    .line 360
    .line 361
    iput-object v3, v1, Lxqp;->l:Ljava/lang/String;

    .line 362
    .line 363
    iget-object v1, v0, Ljty;->i:Landroid/content/Context;

    .line 364
    .line 365
    invoke-static {v1}, Lgqi;->ae(Landroid/content/Context;)Lfxa;

    .line 366
    .line 367
    .line 368
    move-result-object v1

    .line 369
    invoke-interface {v1}, Lfxa;->d()I

    .line 370
    .line 371
    .line 372
    move-result v1

    .line 373
    invoke-virtual {v9}, Laawz;->O()V

    .line 374
    .line 375
    .line 376
    iget-object v3, v9, Laawz;->b:Laaxe;

    .line 377
    .line 378
    check-cast v3, Lxqp;

    .line 379
    .line 380
    add-int/lit8 v1, v1, -0x1

    .line 381
    .line 382
    iput v1, v3, Lxqp;->o:I

    .line 383
    .line 384
    iget v1, v3, Lxqp;->b:I

    .line 385
    .line 386
    or-int/lit16 v1, v1, 0x2000

    .line 387
    .line 388
    iput v1, v3, Lxqp;->b:I

    .line 389
    .line 390
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 391
    .line 392
    .line 393
    move-result-object v1

    .line 394
    new-array v3, v8, [Ljava/lang/Object;

    .line 395
    .line 396
    aput-object v1, v3, v20

    .line 397
    .line 398
    invoke-interface {v6, v7, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 399
    .line 400
    .line 401
    :cond_3
    iget-object v0, v0, Ljty;->i:Landroid/content/Context;

    .line 402
    .line 403
    const v1, 0x7f14043d

    .line 404
    .line 405
    .line 406
    const v3, 0x7f140d9b

    .line 407
    .line 408
    .line 409
    invoke-static {v0, v5, v1, v3, v2}, Lgqi;->I(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;IILpnq;)V

    .line 410
    .line 411
    .line 412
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
    iget-boolean v1, p0, Ljty;->g:Z

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, 0x0

    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    iget-object v1, p0, Ljty;->c:Ljuf;

    .line 10
    .line 11
    iget-boolean v1, v1, Ljuf;->D:Z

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
    iget-object v4, p0, Ljty;->n:Lqhw;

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
    iput-boolean v3, p0, Ljty;->g:Z

    .line 32
    .line 33
    sget-object v0, Lhdw;->a:Lhdw;

    .line 34
    .line 35
    iput-object v0, p0, Ljty;->f:Lhdw;

    .line 36
    .line 37
    iget-object v0, p0, Ljty;->c:Ljuf;

    .line 38
    .line 39
    sget-object v1, Ljue;->a:Ljue;

    .line 40
    .line 41
    invoke-virtual {v0, v1}, Ljuf;->p(Ljue;)V

    .line 42
    .line 43
    .line 44
    iget-object v1, v0, Ljuf;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 45
    .line 46
    const/4 v2, 0x0

    .line 47
    invoke-virtual {v1, v2}, Lcql;->k(Lcqb;)V

    .line 48
    .line 49
    .line 50
    invoke-virtual {v1}, Lcql;->f()V

    .line 51
    .line 52
    .line 53
    iget-object v1, v0, Ljuf;->y:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 54
    .line 55
    invoke-virtual {v1, v2}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {v1, v2}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 59
    .line 60
    .line 61
    sget-object v1, Lgon;->a:Lgol;

    .line 62
    .line 63
    iput-object v1, v0, Ljuf;->o:Lgol;

    .line 64
    .line 65
    sget-object v1, Lhbm;->a:Lhbm;

    .line 66
    .line 67
    iput-object v1, v0, Ljuf;->p:Lhbm;

    .line 68
    .line 69
    sget-object v1, Lxed;->a:Lwyx;

    .line 70
    .line 71
    iput-object v1, v0, Ljuf;->q:Lwyx;

    .line 72
    .line 73
    iget-object v1, v0, Ljuf;->i:Lgzy;

    .line 74
    .line 75
    iput-object v2, v1, Lgzy;->b:Lorn;

    .line 76
    .line 77
    const/4 v1, -0x1

    .line 78
    iput v1, v0, Ljuf;->s:I

    .line 79
    .line 80
    invoke-virtual {v0}, Ljuf;->m()V

    .line 81
    .line 82
    .line 83
    sget-object v1, Ljvi;->a:Ljava/lang/Runnable;

    .line 84
    .line 85
    iput-object v1, v0, Ljuf;->z:Ljava/lang/Runnable;

    .line 86
    .line 87
    iget-object v1, v0, Ljuf;->m:Ljxf;

    .line 88
    .line 89
    if-eqz v1, :cond_1

    .line 90
    .line 91
    invoke-virtual {v1}, Ljxf;->a()V

    .line 92
    .line 93
    .line 94
    :cond_1
    sget-object v1, Lnev;->a:Lnev;

    .line 95
    .line 96
    invoke-virtual {v0, v1}, Ljuf;->o(Lnev;)V

    .line 97
    .line 98
    .line 99
    iget-object v1, v0, Ljuf;->F:Lmbk;

    .line 100
    .line 101
    invoke-virtual {v1}, Lmbk;->n()V

    .line 102
    .line 103
    .line 104
    iput-boolean v3, v0, Ljuf;->D:Z

    .line 105
    .line 106
    iget-object v0, p0, Ljty;->k:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 107
    .line 108
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->clearAnimation()V

    .line 109
    .line 110
    .line 111
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->J()V

    .line 112
    .line 113
    .line 114
    iget-object v0, p0, Ljty;->o:Lycb;

    .line 115
    .line 116
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 117
    .line 118
    .line 119
    iput-object v2, p0, Ljty;->o:Lycb;

    .line 120
    .line 121
    iget-object v0, p0, Ljty;->p:Lycb;

    .line 122
    .line 123
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 124
    .line 125
    .line 126
    iput-object v2, p0, Ljty;->p:Lycb;

    .line 127
    .line 128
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
    iget-object v0, p0, Ljty;->b:Lpnq;

    .line 14
    .line 15
    iget-object v1, p0, Ljty;->i:Landroid/content/Context;

    .line 16
    .line 17
    iget-object p0, p0, Ljty;->e:Ljava/lang/String;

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
