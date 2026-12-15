.class public final Ljmo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lgzx;
.implements Lobz;


# static fields
.field public static final a:Lxhg;


# instance fields
.field private final A:Lcdh;

.field private final B:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

.field private final C:Lgqt;

.field private final D:Lqzm;

.field private final E:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

.field private final F:Landroid/view/View;

.field private final G:Landroid/view/ViewGroup;

.field private final H:Lcom/google/android/apps/inputmethod/libs/expression/navbar/FixedHeightNavigationRow;

.field private I:Ljava/util/List;

.field private final J:Ljava/util/Set;

.field private K:Ljls;

.field private L:I

.field private M:I

.field private N:Ljava/util/Locale;

.field private final O:Lizl;

.field private final P:Llxg;

.field public final b:Landroid/content/Context;

.field public final c:Lpnq;

.field public final d:Lgzw;

.field public final e:Lgto;

.field public final f:Ljava/util/concurrent/Executor;

.field public final g:Lqhw;

.field public final h:Lgtt;

.field public final i:Lgor;

.field public final j:Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;

.field public final k:Lreh;

.field public l:Lwyx;

.field public final m:Ljava/util/Map;

.field public n:Lgzz;

.field public o:Lwyx;

.field public p:Z

.field public q:Lnev;

.field public r:I

.field public s:Lojw;

.field public t:Lgqs;

.field public u:Ljava/lang/String;

.field public v:Z

.field public w:Z

.field public x:Landroid/view/inputmethod/EditorInfo;

.field public final y:Lnyp;

.field public final z:Lmbk;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/gif/GifSimplifiedKeyboardPeer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljmo;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lpnq;Lgzw;Lgxq;Lgqt;Llxg;Lgto;Ljava/util/concurrent/Executor;Lqhw;Lqzm;Lgtt;)V
    .locals 16

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    move-object/from16 v2, p3

    move-object/from16 v3, p9

    move-object/from16 v4, p10

    .line 1
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    new-instance v5, Lnyp;

    invoke-direct {v5}, Lnyp;-><init>()V

    iput-object v5, v0, Ljmo;->y:Lnyp;

    .line 2
    sget-object v6, Lxed;->a:Lwyx;

    iput-object v6, v0, Ljmo;->l:Lwyx;

    new-instance v7, Ljava/util/HashSet;

    .line 3
    invoke-direct {v7}, Ljava/util/HashSet;-><init>()V

    iput-object v7, v0, Ljmo;->J:Ljava/util/Set;

    new-instance v7, Ljava/util/HashMap;

    .line 4
    invoke-direct {v7}, Ljava/util/HashMap;-><init>()V

    iput-object v7, v0, Ljmo;->m:Ljava/util/Map;

    iput-object v6, v0, Ljmo;->o:Lwyx;

    sget-object v6, Lnev;->a:Lnev;

    iput-object v6, v0, Ljmo;->q:Lnev;

    const/4 v6, -0x1

    iput v6, v0, Ljmo;->L:I

    iput v6, v0, Ljmo;->r:I

    sget-object v7, Lojw;->b:Lojw;

    iput-object v7, v0, Ljmo;->s:Lojw;

    const-string v7, ""

    iput-object v7, v0, Ljmo;->u:Ljava/lang/String;

    const/4 v7, 0x0

    iput-boolean v7, v0, Ljmo;->w:Z

    iput-object v1, v0, Ljmo;->b:Landroid/content/Context;

    move-object/from16 v8, p2

    iput-object v8, v0, Ljmo;->c:Lpnq;

    iput-object v2, v0, Ljmo;->d:Lgzw;

    iput-object v2, v0, Ljmo;->A:Lcdh;

    move-object/from16 v9, p5

    iput-object v9, v0, Ljmo;->C:Lgqt;

    move-object/from16 v9, p6

    iput-object v9, v0, Ljmo;->P:Llxg;

    move-object/from16 v9, p7

    iput-object v9, v0, Ljmo;->e:Lgto;

    move-object/from16 v9, p8

    iput-object v9, v0, Ljmo;->f:Ljava/util/concurrent/Executor;

    iput-object v3, v0, Ljmo;->g:Lqhw;

    iput-object v4, v0, Ljmo;->D:Lqzm;

    move-object/from16 v9, p11

    iput-object v9, v0, Ljmo;->h:Lgtt;

    .line 5
    invoke-virtual/range {p4 .. p4}, Lgxq;->r()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    move-result-object v9

    .line 6
    invoke-virtual/range {p4 .. p4}, Lgxq;->a()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    move-result-object v10

    iput-object v10, v0, Ljmo;->B:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    new-instance v11, Lizl;

    invoke-interface {v2}, Lgzw;->o()Lqge;

    move-result-object v2

    invoke-direct {v11, v2}, Lizl;-><init>(Lqge;)V

    iput-object v11, v0, Ljmo;->O:Lizl;

    .line 7
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v2

    const v11, 0x7f140439

    invoke-virtual {v2, v11}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    new-instance v2, Lgor;

    const v11, 0x7f0b02a6

    .line 8
    invoke-static {v9, v11}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    move-result-object v11

    check-cast v11, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;

    new-instance v12, Lgoq;

    const/16 v13, 0x12

    invoke-direct {v12, v0, v13}, Lgoq;-><init>(Ljava/lang/Object;I)V

    new-instance v14, Lgop;

    sget-object v15, Lgoo;->a:Lgoo;

    new-instance v6, Lhpt;

    const/16 v13, 0x14

    invoke-direct {v6, v4, v13}, Lhpt;-><init>(Ljava/lang/Object;I)V

    new-instance v7, Ljmh;

    invoke-direct {v7, v4, v3}, Ljmh;-><init>(Lqzm;Lqhw;)V

    const/4 v3, 0x0

    const/4 v4, 0x1

    move/from16 p6, v3

    move/from16 p7, v4

    move-object/from16 p5, v6

    move-object/from16 p8, v7

    move-object/from16 p3, v14

    move-object/from16 p4, v15

    .line 9
    invoke-direct/range {p3 .. p8}, Lgop;-><init>(Lgoo;Ljava/util/function/Supplier;IZLgpl;)V

    move-object/from16 v3, p3

    invoke-direct {v2, v1, v11, v12, v3}, Lgor;-><init>(Landroid/content/Context;Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;Ljava/util/function/BiConsumer;Lgop;)V

    iput-object v2, v0, Ljmo;->i:Lgor;

    new-instance v2, Lmbk;

    .line 10
    invoke-interface {v8}, Lpnq;->E()Lqxf;

    move-result-object v3

    .line 11
    invoke-interface {v8}, Lpnq;->dB()Lmrd;

    move-result-object v4

    const v6, 0x7f0b02aa

    .line 12
    invoke-static {v9, v6}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    move-result-object v6

    invoke-direct {v2, v3, v4, v6}, Lmbk;-><init>(Lqxf;Lmrd;Landroid/view/View;)V

    iput-object v2, v0, Ljmo;->z:Lmbk;

    const v3, 0x7f0b0395

    .line 13
    invoke-static {v10, v3}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    move-result-object v3

    check-cast v3, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    iput-object v3, v0, Ljmo;->E:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    const v4, 0x7f0b010d

    .line 14
    invoke-static {v10, v4}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    move-result-object v4

    iput-object v4, v0, Ljmo;->F:Landroid/view/View;

    const v4, 0x7f0b07aa

    .line 15
    invoke-static {v10, v4}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    move-result-object v4

    check-cast v4, Landroid/view/ViewGroup;

    iput-object v4, v0, Ljmo;->G:Landroid/view/ViewGroup;

    const v4, 0x7f0b02c7

    .line 16
    invoke-static {v10, v4}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    move-result-object v4

    check-cast v4, Lcom/google/android/apps/inputmethod/libs/expression/navbar/FixedHeightNavigationRow;

    iput-object v4, v0, Ljmo;->H:Lcom/google/android/apps/inputmethod/libs/expression/navbar/FixedHeightNavigationRow;

    .line 17
    invoke-interface {v8}, Lpnq;->ay()Z

    move-result v6

    .line 18
    invoke-virtual {v4, v6}, Lcom/google/android/apps/inputmethod/libs/expression/navbar/FixedHeightNavigationRow;->b(I)V

    new-instance v4, Ljfm;

    const/16 v6, 0x10

    invoke-direct {v4, v0, v6}, Ljfm;-><init>(Ljava/lang/Object;I)V

    new-instance v6, Lgoq;

    const/16 v7, 0x13

    invoke-direct {v6, v0, v7}, Lgoq;-><init>(Ljava/lang/Object;I)V

    new-instance v8, Lgoq;

    invoke-direct {v8, v0, v13}, Lgoq;-><init>(Ljava/lang/Object;I)V

    new-instance v9, Ljmi;

    const/4 v10, 0x0

    invoke-direct {v9, v0, v1, v10}, Ljmi;-><init>(Ljava/lang/Object;Landroid/content/Context;I)V

    const v10, 0x7f0e015f

    move-object/from16 p3, v4

    move-object/from16 p7, v5

    move-object/from16 p4, v6

    move-object/from16 p5, v8

    move-object/from16 p6, v9

    move/from16 p2, v10

    .line 19
    invoke-static/range {p2 .. p7}, Lkvl;->ah(ILwsj;Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;Lnyp;)Lrfc;

    move-result-object v4

    new-instance v6, Lwza;

    const/4 v8, 0x4

    .line 20
    invoke-direct {v6, v8}, Lwza;-><init>(I)V

    new-instance v8, Lpqu;

    .line 21
    invoke-direct {v8}, Lpqu;-><init>()V

    new-instance v9, Ljhi;

    const/16 v10, 0x12

    invoke-direct {v9, v10}, Ljhi;-><init>(I)V

    const v10, 0x7f0e0163

    .line 22
    invoke-virtual {v8, v10, v9}, Lpqu;->f(ILwqz;)V

    const/4 v9, -0x1

    .line 23
    invoke-virtual {v8, v9}, Lpqu;->d(I)V

    .line 24
    invoke-virtual {v8}, Lpqu;->b()Lrfc;

    move-result-object v8

    const-class v9, Ljmu;

    .line 25
    invoke-virtual {v6, v9, v8}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    new-instance v8, Lacjv;

    invoke-direct {v8, v0}, Lacjv;-><init>(Ljava/lang/Object;)V

    new-instance v9, Lpqu;

    .line 26
    invoke-direct {v9}, Lpqu;-><init>()V

    new-instance v10, Ljfh;

    const/16 v11, 0xa

    invoke-direct {v10, v8, v11}, Ljfh;-><init>(Ljava/lang/Object;I)V

    const v8, 0x7f0e0164

    .line 27
    invoke-virtual {v9, v8, v10}, Lpqu;->f(ILwqz;)V

    const/4 v8, -0x1

    .line 28
    invoke-virtual {v9, v8}, Lpqu;->d(I)V

    .line 29
    invoke-virtual {v9}, Lpqu;->b()Lrfc;

    move-result-object v9

    const-class v10, Ljmw;

    .line 30
    invoke-virtual {v6, v10, v9}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    new-instance v9, Lpqu;

    .line 31
    invoke-direct {v9}, Lpqu;-><init>()V

    new-instance v10, Ljhi;

    invoke-direct {v10, v7}, Ljhi;-><init>(I)V

    const v7, 0x7f0e0161

    .line 32
    invoke-virtual {v9, v7, v10}, Lpqu;->f(ILwqz;)V

    .line 33
    invoke-virtual {v9, v8}, Lpqu;->d(I)V

    .line 34
    invoke-virtual {v9}, Lpqu;->b()Lrfc;

    move-result-object v7

    const-class v8, Ljmr;

    .line 35
    invoke-virtual {v6, v8, v7}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    const-class v7, Lozf;

    .line 36
    invoke-virtual {v6, v7, v4}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    new-instance v4, Lpqu;

    .line 37
    invoke-direct {v4}, Lpqu;-><init>()V

    new-instance v7, Ljhi;

    invoke-direct {v7, v13}, Ljhi;-><init>(I)V

    const v8, 0x7f0e0162

    .line 38
    invoke-virtual {v4, v8, v7}, Lpqu;->f(ILwqz;)V

    const/4 v8, -0x1

    .line 39
    invoke-virtual {v4, v8}, Lpqu;->d(I)V

    .line 40
    invoke-virtual {v4}, Lpqu;->b()Lrfc;

    move-result-object v4

    const-class v7, Ljmt;

    .line 41
    invoke-virtual {v6, v7, v4}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    const/4 v4, 0x0

    .line 42
    invoke-static {v6, v1, v4}, Lrfl;->b(Lwza;Landroid/content/Context;Lmg;)Lreh;

    move-result-object v6

    iput-object v6, v0, Ljmo;->k:Lreh;

    new-instance v7, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;

    const v8, 0x7f040162

    const/4 v9, 0x2

    .line 43
    invoke-static {v1, v8, v9}, Lslw;->j(Landroid/content/Context;II)I

    move-result v8

    new-instance v10, Lacjv;

    invoke-direct {v10, v0, v6}, Lacjv;-><init>(Ljmo;Lreh;)V

    invoke-direct {v7, v8, v10}, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;-><init>(ILacjv;)V

    iput-object v7, v0, Ljmo;->j:Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;

    .line 44
    invoke-virtual {v3, v7}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 45
    invoke-static {v3}, Lrev;->a(Landroid/support/v7/widget/RecyclerView;)V

    .line 46
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v1

    const v7, 0x7f0701df

    invoke-virtual {v1, v7}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    move-result v1

    new-instance v7, Lrem;

    invoke-direct {v7, v1}, Lrem;-><init>(I)V

    .line 47
    invoke-virtual {v3, v7}, Landroid/support/v7/widget/RecyclerView;->aG(Ljz;)V

    .line 48
    invoke-virtual {v3, v4}, Landroid/support/v7/widget/RecyclerView;->ag(Lka;)V

    .line 49
    sget-object v1, Lgxe;->a:Lgxe;

    .line 50
    invoke-static {v1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    move-result-object v1

    new-instance v4, Ljma;

    invoke-direct {v4, v0, v9}, Ljma;-><init>(Ljava/lang/Object;I)V

    .line 51
    invoke-virtual {v2, v1, v4}, Lmbk;->o(Ljava/util/List;Lgxh;)V

    new-instance v1, Ljmk;

    .line 52
    invoke-direct {v1, v0, v6}, Ljmk;-><init>(Ljmo;Lreh;)V

    invoke-virtual {v6, v1}, Ljx;->gZ(La;)V

    new-instance v1, Lnes;

    invoke-direct {v1, v6}, Lnes;-><init>(Lreh;)V

    .line 53
    invoke-virtual {v5, v3, v1}, Lnyp;->e(Ljava/lang/Object;Lnes;)V

    new-instance v1, Ljml;

    .line 54
    invoke-direct {v1, v0}, Ljml;-><init>(Ljmo;)V

    invoke-virtual {v3, v1}, Landroid/support/v7/widget/RecyclerView;->aC(Ljz;)V

    return-void
.end method

.method private final C()I
    .locals 2

    .line 1
    iget-object v0, p0, Ljmo;->i:Lgor;

    .line 2
    .line 3
    iget v0, v0, Lgor;->c:I

    .line 4
    .line 5
    if-ltz v0, :cond_0

    .line 6
    .line 7
    iget-object v1, p0, Ljmo;->o:Lwyx;

    .line 8
    .line 9
    invoke-virtual {v1}, Lwyx;->size()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-lt v0, v1, :cond_1

    .line 14
    .line 15
    :cond_0
    invoke-direct {p0}, Ljmo;->D()I

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    :cond_1
    return v0
.end method

.method private final D()I
    .locals 3

    .line 1
    iget-object v0, p0, Ljmo;->o:Lwyx;

    .line 2
    .line 3
    invoke-virtual {v0}, Lwyx;->size()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    const/4 v2, 0x1

    .line 9
    if-le v0, v2, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Ljmo;->h:Lgtt;

    .line 12
    .line 13
    invoke-virtual {p0}, Lgtt;->j()Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    move v1, v2

    .line 20
    :cond_0
    return v1
.end method

.method private final E(Ljava/lang/String;Lgqs;)Lorn;
    .locals 2

    .line 1
    if-eqz p2, :cond_1

    .line 2
    .line 3
    iget-object v0, p2, Lgqs;->b:Lxqk;

    .line 4
    .line 5
    sget-object v1, Lxqk;->b:Lxqk;

    .line 6
    .line 7
    if-ne v0, v1, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Ljmo;->P:Llxg;

    .line 10
    .line 11
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    new-instance p1, Ljfm;

    .line 15
    .line 16
    const/16 p2, 0xf

    .line 17
    .line 18
    invoke-direct {p1, p0, p2}, Ljfm;-><init>(Ljava/lang/Object;I)V

    .line 19
    .line 20
    .line 21
    invoke-static {p1}, Lpjh;->B(Lwsj;)Lorn;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    iget-object v0, p2, Lgqs;->b:Lxqk;

    .line 27
    .line 28
    sget-object v1, Lxqk;->p:Lxqk;

    .line 29
    .line 30
    if-ne v0, v1, :cond_1

    .line 31
    .line 32
    iget-object p0, p0, Ljmo;->P:Llxg;

    .line 33
    .line 34
    invoke-virtual {p0}, Llxg;->f()Lorn;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    goto :goto_0

    .line 39
    :cond_1
    invoke-static {}, Lgnf;->a()Lgne;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    invoke-virtual {v0, p1}, Lgne;->c(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    sget-object p1, Lqnt;->e:Lqnt;

    .line 47
    .line 48
    iput-object p1, v0, Lgne;->d:Ljava/lang/Object;

    .line 49
    .line 50
    if-eqz p2, :cond_2

    .line 51
    .line 52
    invoke-virtual {v0}, Lgne;->b()V

    .line 53
    .line 54
    .line 55
    :cond_2
    iget-object p0, p0, Ljmo;->P:Llxg;

    .line 56
    .line 57
    invoke-virtual {v0}, Lgne;->a()Lgnf;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    invoke-virtual {p0, p1}, Llxg;->g(Lgnf;)Lorn;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    :goto_0
    return-object p0
.end method

.method private final F()V
    .locals 2

    .line 1
    const/4 v0, -0x1

    .line 2
    iput v0, p0, Ljmo;->L:I

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    iput v1, p0, Ljmo;->M:I

    .line 6
    .line 7
    iput v0, p0, Ljmo;->r:I

    .line 8
    .line 9
    return-void
.end method

.method private final G()V
    .locals 2

    .line 1
    const-string v0, ""

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Ljmo;->b(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-object v0, p0, Ljmo;->t:Lgqs;

    .line 8
    .line 9
    iget-object v1, p0, Ljmo;->K:Ljls;

    .line 10
    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    invoke-virtual {v1}, Ljls;->e()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Ljmo;->K:Ljls;

    .line 17
    .line 18
    :cond_0
    iget-object p0, p0, Ljmo;->z:Lmbk;

    .line 19
    .line 20
    invoke-virtual {p0}, Lmbk;->n()V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public static c(Ljava/lang/String;Lj$/util/Optional;)Lxqo;
    .locals 0

    .line 1
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-nez p0, :cond_1

    .line 6
    .line 7
    invoke-virtual {p1}, Lj$/util/Optional;->isPresent()Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    sget-object p0, Lxqo;->f:Lxqo;

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    sget-object p0, Lxqo;->c:Lxqo;

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_1
    invoke-virtual {p1}, Lj$/util/Optional;->isPresent()Z

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    if-eqz p0, :cond_2

    .line 24
    .line 25
    invoke-virtual {p1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lgqs;

    .line 30
    .line 31
    iget-object p0, p0, Lgqs;->b:Lxqk;

    .line 32
    .line 33
    sget-object p1, Lxqk;->b:Lxqk;

    .line 34
    .line 35
    if-ne p0, p1, :cond_2

    .line 36
    .line 37
    sget-object p0, Lxqo;->e:Lxqo;

    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_2
    sget-object p0, Lxqo;->b:Lxqo;

    .line 41
    .line 42
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final A()Z
    .locals 0

    .line 1
    iget-object p0, p0, Ljmo;->u:Ljava/lang/String;

    .line 2
    .line 3
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method public final B(Lgqs;II)V
    .locals 4

    .line 1
    sget-object v0, Lxql;->a:Lxql;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lxql;

    .line 13
    .line 14
    iget-object v2, p1, Lgqs;->b:Lxqk;

    .line 15
    .line 16
    iget v2, v2, Lxqk;->t:I

    .line 17
    .line 18
    iput v2, v1, Lxql;->f:I

    .line 19
    .line 20
    iget v2, v1, Lxql;->b:I

    .line 21
    .line 22
    or-int/lit8 v2, v2, 0x8

    .line 23
    .line 24
    iput v2, v1, Lxql;->b:I

    .line 25
    .line 26
    invoke-virtual {v0}, Laawz;->O()V

    .line 27
    .line 28
    .line 29
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 30
    .line 31
    check-cast v1, Lxql;

    .line 32
    .line 33
    iget-object p1, p1, Lgqs;->a:Ljava/lang/String;

    .line 34
    .line 35
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    iget v2, v1, Lxql;->b:I

    .line 39
    .line 40
    const/4 v3, 0x1

    .line 41
    or-int/2addr v2, v3

    .line 42
    iput v2, v1, Lxql;->b:I

    .line 43
    .line 44
    iput-object p1, v1, Lxql;->c:Ljava/lang/String;

    .line 45
    .line 46
    invoke-virtual {v0}, Laawz;->O()V

    .line 47
    .line 48
    .line 49
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 50
    .line 51
    check-cast p1, Lxql;

    .line 52
    .line 53
    add-int/lit8 p3, p3, -0x1

    .line 54
    .line 55
    iput p3, p1, Lxql;->d:I

    .line 56
    .line 57
    iget p3, p1, Lxql;->b:I

    .line 58
    .line 59
    const/4 v1, 0x2

    .line 60
    or-int/2addr p3, v1

    .line 61
    iput p3, p1, Lxql;->b:I

    .line 62
    .line 63
    invoke-virtual {v0}, Laawz;->O()V

    .line 64
    .line 65
    .line 66
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 67
    .line 68
    check-cast p1, Lxql;

    .line 69
    .line 70
    iget p3, p1, Lxql;->b:I

    .line 71
    .line 72
    or-int/lit8 p3, p3, 0x4

    .line 73
    .line 74
    iput p3, p1, Lxql;->b:I

    .line 75
    .line 76
    iput p2, p1, Lxql;->e:I

    .line 77
    .line 78
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    check-cast p1, Lxql;

    .line 83
    .line 84
    sget-object p2, Lgyn;->B:Lgyn;

    .line 85
    .line 86
    sget-object p3, Lxqp;->a:Lxqp;

    .line 87
    .line 88
    invoke-virtual {p3}, Laaxe;->n()Laawz;

    .line 89
    .line 90
    .line 91
    move-result-object p3

    .line 92
    invoke-virtual {p3}, Laawz;->O()V

    .line 93
    .line 94
    .line 95
    iget-object v0, p3, Laawz;->b:Laaxe;

    .line 96
    .line 97
    check-cast v0, Lxqp;

    .line 98
    .line 99
    iput v1, v0, Lxqp;->c:I

    .line 100
    .line 101
    iget v2, v0, Lxqp;->b:I

    .line 102
    .line 103
    or-int/2addr v2, v3

    .line 104
    iput v2, v0, Lxqp;->b:I

    .line 105
    .line 106
    sget-object v0, Lxqo;->b:Lxqo;

    .line 107
    .line 108
    invoke-virtual {p3}, Laawz;->O()V

    .line 109
    .line 110
    .line 111
    iget-object v2, p3, Laawz;->b:Laaxe;

    .line 112
    .line 113
    check-cast v2, Lxqp;

    .line 114
    .line 115
    iget v0, v0, Lxqo;->w:I

    .line 116
    .line 117
    iput v0, v2, Lxqp;->d:I

    .line 118
    .line 119
    iget v0, v2, Lxqp;->b:I

    .line 120
    .line 121
    or-int/2addr v0, v1

    .line 122
    iput v0, v2, Lxqp;->b:I

    .line 123
    .line 124
    invoke-virtual {p3}, Laawz;->O()V

    .line 125
    .line 126
    .line 127
    iget-object v0, p3, Laawz;->b:Laaxe;

    .line 128
    .line 129
    check-cast v0, Lxqp;

    .line 130
    .line 131
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    iput-object p1, v0, Lxqp;->f:Lxql;

    .line 135
    .line 136
    iget p1, v0, Lxqp;->b:I

    .line 137
    .line 138
    or-int/lit8 p1, p1, 0x8

    .line 139
    .line 140
    iput p1, v0, Lxqp;->b:I

    .line 141
    .line 142
    invoke-virtual {p3}, Laawz;->J()Laaxe;

    .line 143
    .line 144
    .line 145
    move-result-object p1

    .line 146
    new-array p3, v3, [Ljava/lang/Object;

    .line 147
    .line 148
    const/4 v0, 0x0

    .line 149
    aput-object p1, p3, v0

    .line 150
    .line 151
    iget-object p0, p0, Ljmo;->g:Lqhw;

    .line 152
    .line 153
    invoke-interface {p0, p2, p3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 154
    .line 155
    .line 156
    return-void
.end method

.method public final a()Ljava/lang/String;
    .locals 1

    .line 1
    iget-object p0, p0, Ljmo;->b:Landroid/content/Context;

    .line 2
    .line 3
    const v0, 0x7f140426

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
    .locals 0

    .line 1
    invoke-static {p1}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    iput-object p1, p0, Ljmo;->u:Ljava/lang/String;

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
    const/4 p1, 0x0

    .line 14
    iput-boolean p1, p0, Ljmo;->v:Z

    .line 15
    .line 16
    iget-object p0, p0, Ljmo;->d:Lgzw;

    .line 17
    .line 18
    invoke-interface {p0}, Lgzw;->eA()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    invoke-static {p1}, Lccz;->J(Ljava/lang/Object;)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    invoke-interface {p0, p1}, Lgzw;->B(Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    :cond_0
    return-void
.end method

.method public final close()V
    .locals 2

    .line 1
    iget-object v0, p0, Ljmo;->y:Lnyp;

    .line 2
    .line 3
    iget-object v1, p0, Ljmo;->E:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Lnyp;->c(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {v1}, Landroid/support/v7/widget/RecyclerView;->A()V

    .line 9
    .line 10
    .line 11
    :goto_0
    invoke-virtual {v1}, Landroid/support/v7/widget/RecyclerView;->ii()I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-lez v0, :cond_0

    .line 16
    .line 17
    const/4 v0, 0x0

    .line 18
    invoke-virtual {v1, v0}, Landroid/support/v7/widget/RecyclerView;->Z(I)V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const/4 v0, 0x0

    .line 23
    invoke-virtual {v1, v0}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {v1, v0}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 27
    .line 28
    .line 29
    iget-object v1, p0, Ljmo;->K:Ljls;

    .line 30
    .line 31
    if-eqz v1, :cond_1

    .line 32
    .line 33
    invoke-virtual {v1}, Ljls;->e()V

    .line 34
    .line 35
    .line 36
    iput-object v0, p0, Ljmo;->K:Ljls;

    .line 37
    .line 38
    :cond_1
    iget-object p0, p0, Ljmo;->C:Lgqt;

    .line 39
    .line 40
    invoke-virtual {p0}, Lgqt;->close()V

    .line 41
    .line 42
    .line 43
    return-void
.end method

.method public final d(I)Lj$/util/Optional;
    .locals 2

    .line 1
    invoke-virtual {p0}, Ljmo;->A()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Ljmo;->t:Lgqs;

    .line 8
    .line 9
    invoke-static {p0}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iget-object v0, p0, Ljmo;->n:Lgzz;

    .line 15
    .line 16
    if-eqz v0, :cond_2

    .line 17
    .line 18
    if-ltz p1, :cond_2

    .line 19
    .line 20
    iget-object v1, p0, Ljmo;->k:Lreh;

    .line 21
    .line 22
    invoke-virtual {v1}, Lreh;->gJ()I

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    if-ge p1, v1, :cond_2

    .line 27
    .line 28
    invoke-virtual {v0, p1}, Lgzz;->a(I)I

    .line 29
    .line 30
    .line 31
    move-result p1

    .line 32
    if-ltz p1, :cond_1

    .line 33
    .line 34
    iget-object v0, p0, Ljmo;->o:Lwyx;

    .line 35
    .line 36
    invoke-virtual {v0}, Lwyx;->size()I

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    if-ge p1, v0, :cond_1

    .line 41
    .line 42
    iget-object p0, p0, Ljmo;->o:Lwyx;

    .line 43
    .line 44
    invoke-virtual {p0, p1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    check-cast p0, Lgqs;

    .line 49
    .line 50
    invoke-static {p0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    goto :goto_0

    .line 55
    :cond_1
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    goto :goto_0

    .line 60
    :cond_2
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    :goto_0
    return-object p0
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 3

    .line 1
    iget-object v0, p0, Ljmo;->d:Lgzw;

    .line 2
    .line 3
    invoke-interface {v0}, Lgzw;->eJ()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    new-instance v1, Ljava/lang/StringBuilder;

    .line 8
    .line 9
    const-string v2, "isActive = "

    .line 10
    .line 11
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 15
    .line 16
    .line 17
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    iget-object v0, p0, Ljmo;->u:Ljava/lang/String;

    .line 25
    .line 26
    if-eqz p2, :cond_0

    .line 27
    .line 28
    invoke-static {v0}, Lslv;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    :cond_0
    const-string p2, "getQuery = "

    .line 33
    .line 34
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-virtual {p2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object p2

    .line 42
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    iget-object p0, p0, Ljmo;->N:Ljava/util/Locale;

    .line 46
    .line 47
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    const-string p2, "systemLocale = "

    .line 56
    .line 57
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 65
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final e(I)Ljava/lang/String;
    .locals 1

    .line 1
    invoke-virtual {p0}, Ljmo;->A()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    iget-object p0, p0, Ljmo;->t:Lgqs;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lgqs;->a:Ljava/lang/String;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const-string p0, "custom-search"

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_1
    invoke-virtual {p0, p1}, Ljmo;->d(I)Lj$/util/Optional;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    const/4 p1, 0x1

    .line 22
    invoke-virtual {p0}, Lj$/util/Optional;->isPresent()Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-ne p1, v0, :cond_2

    .line 27
    .line 28
    invoke-virtual {p0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Lgqs;

    .line 33
    .line 34
    iget-object p0, p0, Lgqs;->a:Ljava/lang/String;

    .line 35
    .line 36
    invoke-static {p0}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    :cond_2
    const-string p1, "UNKNOWN"

    .line 41
    .line 42
    invoke-virtual {p0, p1}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    check-cast p0, Ljava/lang/String;

    .line 47
    .line 48
    :goto_0
    return-object p0
.end method

.method public final f(Lgqs;Z)V
    .locals 7

    .line 1
    iget-object v0, p0, Ljmo;->J:Ljava/util/Set;

    .line 2
    .line 3
    invoke-virtual {p1}, Lgqs;->a()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-interface {v0, v1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    if-eqz p2, :cond_1

    .line 14
    .line 15
    iget-object p2, p1, Lgqs;->b:Lxqk;

    .line 16
    .line 17
    sget-object v0, Lxqk;->b:Lxqk;

    .line 18
    .line 19
    if-ne p2, v0, :cond_1

    .line 20
    .line 21
    :cond_0
    invoke-virtual {p1}, Lgqs;->a()Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object p2

    .line 25
    invoke-direct {p0, p2, p1}, Ljmo;->E(Ljava/lang/String;Lgqs;)Lorn;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    invoke-interface {v3}, Lorn;->next()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p2

    .line 33
    new-instance v6, Lorv;

    .line 34
    .line 35
    invoke-direct {v6}, Lorv;-><init>()V

    .line 36
    .line 37
    .line 38
    iget-object v0, p0, Ljmo;->A:Lcdh;

    .line 39
    .line 40
    iput-object v0, v6, Lorv;->b:Lcdh;

    .line 41
    .line 42
    new-instance v0, Lgnr;

    .line 43
    .line 44
    const/16 v4, 0xa

    .line 45
    .line 46
    const/4 v5, 0x0

    .line 47
    move-object v1, p0

    .line 48
    move-object v2, p1

    .line 49
    invoke-direct/range {v0 .. v5}, Lgnr;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {v6, v0}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 53
    .line 54
    .line 55
    new-instance p0, Ljle;

    .line 56
    .line 57
    const/4 p1, 0x3

    .line 58
    const/4 v0, 0x0

    .line 59
    invoke-direct {p0, v1, v2, p1, v0}, Ljle;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {v6, p0}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 63
    .line 64
    .line 65
    iget-object p0, v1, Ljmo;->f:Ljava/util/concurrent/Executor;

    .line 66
    .line 67
    iput-object p0, v6, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 68
    .line 69
    invoke-virtual {v6}, Lorv;->a()Lorh;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    check-cast p2, Lorm;

    .line 74
    .line 75
    invoke-virtual {p2, p0}, Lorm;->E(Lorh;)V

    .line 76
    .line 77
    .line 78
    :cond_1
    return-void
.end method

.method public final g(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Object;)V
    .locals 10

    .line 1
    iget-object v0, p0, Ljmo;->H:Lcom/google/android/apps/inputmethod/libs/expression/navbar/FixedHeightNavigationRow;

    .line 2
    .line 3
    iget-object v1, p0, Ljmo;->c:Lpnq;

    .line 4
    .line 5
    invoke-interface {v1}, Lpnq;->ay()Z

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    invoke-virtual {v0, v2}, Lcom/google/android/apps/inputmethod/libs/expression/navbar/FixedHeightNavigationRow;->b(I)V

    .line 10
    .line 11
    .line 12
    invoke-interface {v1}, Lpnq;->as()Z

    .line 13
    .line 14
    .line 15
    move-result v5

    .line 16
    new-instance v6, Ljht;

    .line 17
    .line 18
    const/16 v0, 0x11

    .line 19
    .line 20
    invoke-direct {v6, p0, v0}, Ljht;-><init>(Ljava/lang/Object;I)V

    .line 21
    .line 22
    .line 23
    new-instance v8, Lhpt;

    .line 24
    .line 25
    const/16 v0, 0x12

    .line 26
    .line 27
    invoke-direct {v8, p0, v0}, Lhpt;-><init>(Ljava/lang/Object;I)V

    .line 28
    .line 29
    .line 30
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    new-instance v9, Lhpt;

    .line 34
    .line 35
    const/16 v0, 0x13

    .line 36
    .line 37
    invoke-direct {v9, v1, v0}, Lhpt;-><init>(Ljava/lang/Object;I)V

    .line 38
    .line 39
    .line 40
    iget-object v2, p0, Ljmo;->O:Lizl;

    .line 41
    .line 42
    iget-object v4, p0, Ljmo;->B:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 43
    .line 44
    move-object v3, p1

    .line 45
    move-object v7, p2

    .line 46
    invoke-virtual/range {v2 .. v9}, Lizl;->a(Landroid/view/inputmethod/EditorInfo;Landroid/view/View;ZLjava/util/function/Consumer;Ljava/lang/Object;Ljava/util/function/Supplier;Ljava/util/function/Supplier;)V

    .line 47
    .line 48
    .line 49
    iget-object p1, v3, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 50
    .line 51
    iput-object v3, p0, Ljmo;->x:Landroid/view/inputmethod/EditorInfo;

    .line 52
    .line 53
    iget-object p1, p0, Ljmo;->i:Lgor;

    .line 54
    .line 55
    invoke-virtual {p1}, Lgor;->a()V

    .line 56
    .line 57
    .line 58
    iget-object p1, p0, Ljmo;->E:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 59
    .line 60
    iget-object p2, p0, Ljmo;->k:Lreh;

    .line 61
    .line 62
    invoke-virtual {p1, p2}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 63
    .line 64
    .line 65
    const/4 p1, 0x0

    .line 66
    iput-boolean p1, p0, Ljmo;->p:Z

    .line 67
    .line 68
    sget-object p2, Lojw;->b:Lojw;

    .line 69
    .line 70
    invoke-static {v7, p2}, Lccz;->F(Ljava/lang/Object;Lojw;)Lojw;

    .line 71
    .line 72
    .line 73
    move-result-object p2

    .line 74
    iput-object p2, p0, Ljmo;->s:Lojw;

    .line 75
    .line 76
    invoke-static {v7}, Lccz;->L(Ljava/lang/Object;)Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object p2

    .line 80
    invoke-virtual {p0, p2}, Ljmo;->b(Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    invoke-static {v7}, Lccz;->H(Ljava/lang/Object;)Lxqk;

    .line 84
    .line 85
    .line 86
    move-result-object p2

    .line 87
    iget-object v0, p0, Ljmo;->u:Ljava/lang/String;

    .line 88
    .line 89
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 90
    .line 91
    .line 92
    move-result v0

    .line 93
    const/4 v1, 0x1

    .line 94
    if-nez v0, :cond_0

    .line 95
    .line 96
    sget-object v0, Lxqk;->c:Lxqk;

    .line 97
    .line 98
    if-ne p2, v0, :cond_0

    .line 99
    .line 100
    move p2, v1

    .line 101
    goto :goto_0

    .line 102
    :cond_0
    move p2, p1

    .line 103
    :goto_0
    iput-boolean p2, p0, Ljmo;->v:Z

    .line 104
    .line 105
    iget-object p2, p0, Ljmo;->D:Lqzm;

    .line 106
    .line 107
    const-class v0, Lcom/google/android/apps/inputmethod/libs/expression/extension/IGifKeyboardExtension;

    .line 108
    .line 109
    invoke-static {p2, v0}, Lgzo;->b(Lqzm;Ljava/lang/Class;)V

    .line 110
    .line 111
    .line 112
    invoke-direct {p0}, Ljmo;->F()V

    .line 113
    .line 114
    .line 115
    const/4 p2, 0x0

    .line 116
    iput-object p2, p0, Ljmo;->t:Lgqs;

    .line 117
    .line 118
    sget-object p2, Lnev;->a:Lnev;

    .line 119
    .line 120
    invoke-virtual {p0, p2}, Ljmo;->u(Lnev;)V

    .line 121
    .line 122
    .line 123
    invoke-virtual {p0, p1}, Ljmo;->t(Z)V

    .line 124
    .line 125
    .line 126
    invoke-virtual {p0}, Ljmo;->k()V

    .line 127
    .line 128
    .line 129
    iget-object p2, p0, Ljmo;->b:Landroid/content/Context;

    .line 130
    .line 131
    invoke-virtual {p2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 132
    .line 133
    .line 134
    move-result-object v0

    .line 135
    invoke-virtual {v0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    iget-object v0, v0, Landroid/content/res/Configuration;->locale:Ljava/util/Locale;

    .line 140
    .line 141
    iput-object v0, p0, Ljmo;->N:Ljava/util/Locale;

    .line 142
    .line 143
    iget-object v0, p0, Ljmo;->s:Lojw;

    .line 144
    .line 145
    sget-object v2, Lojw;->c:Lojw;

    .line 146
    .line 147
    if-eq v0, v2, :cond_3

    .line 148
    .line 149
    iget-object v2, p0, Ljmo;->u:Ljava/lang/String;

    .line 150
    .line 151
    iget-object v3, p0, Ljmo;->g:Lqhw;

    .line 152
    .line 153
    sget-object v4, Lgyn;->r:Lgyn;

    .line 154
    .line 155
    sget-object v5, Lxqp;->a:Lxqp;

    .line 156
    .line 157
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 158
    .line 159
    .line 160
    move-result-object v5

    .line 161
    invoke-virtual {v5}, Laawz;->O()V

    .line 162
    .line 163
    .line 164
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 165
    .line 166
    check-cast v6, Lxqp;

    .line 167
    .line 168
    const/4 v7, 0x2

    .line 169
    iput v7, v6, Lxqp;->c:I

    .line 170
    .line 171
    iget v8, v6, Lxqp;->b:I

    .line 172
    .line 173
    or-int/2addr v8, v1

    .line 174
    iput v8, v6, Lxqp;->b:I

    .line 175
    .line 176
    invoke-virtual {p0}, Ljmo;->A()Z

    .line 177
    .line 178
    .line 179
    move-result v6

    .line 180
    if-eqz v6, :cond_1

    .line 181
    .line 182
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 183
    .line 184
    .line 185
    move-result-object p0

    .line 186
    goto :goto_1

    .line 187
    :cond_1
    invoke-direct {p0}, Ljmo;->C()I

    .line 188
    .line 189
    .line 190
    move-result v6

    .line 191
    iget-object v8, p0, Ljmo;->o:Lwyx;

    .line 192
    .line 193
    invoke-virtual {v8}, Lwyx;->size()I

    .line 194
    .line 195
    .line 196
    move-result v8

    .line 197
    if-ge v6, v8, :cond_2

    .line 198
    .line 199
    iget-object p0, p0, Ljmo;->o:Lwyx;

    .line 200
    .line 201
    invoke-virtual {p0, v6}, Lwyx;->get(I)Ljava/lang/Object;

    .line 202
    .line 203
    .line 204
    move-result-object p0

    .line 205
    check-cast p0, Lgqs;

    .line 206
    .line 207
    invoke-static {p0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 208
    .line 209
    .line 210
    move-result-object p0

    .line 211
    goto :goto_1

    .line 212
    :cond_2
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 213
    .line 214
    .line 215
    move-result-object p0

    .line 216
    :goto_1
    invoke-static {v2, p0}, Ljmo;->c(Ljava/lang/String;Lj$/util/Optional;)Lxqo;

    .line 217
    .line 218
    .line 219
    move-result-object p0

    .line 220
    invoke-virtual {v5}, Laawz;->O()V

    .line 221
    .line 222
    .line 223
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 224
    .line 225
    check-cast v6, Lxqp;

    .line 226
    .line 227
    iget p0, p0, Lxqo;->w:I

    .line 228
    .line 229
    iput p0, v6, Lxqp;->d:I

    .line 230
    .line 231
    iget p0, v6, Lxqp;->b:I

    .line 232
    .line 233
    or-int/2addr p0, v7

    .line 234
    iput p0, v6, Lxqp;->b:I

    .line 235
    .line 236
    invoke-virtual {v5}, Laawz;->O()V

    .line 237
    .line 238
    .line 239
    iget-object p0, v5, Laawz;->b:Laaxe;

    .line 240
    .line 241
    check-cast p0, Lxqp;

    .line 242
    .line 243
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 244
    .line 245
    .line 246
    iget v6, p0, Lxqp;->b:I

    .line 247
    .line 248
    or-int/lit16 v6, v6, 0x400

    .line 249
    .line 250
    iput v6, p0, Lxqp;->b:I

    .line 251
    .line 252
    iput-object v2, p0, Lxqp;->l:Ljava/lang/String;

    .line 253
    .line 254
    invoke-static {v0}, Lgyo;->a(Lojw;)I

    .line 255
    .line 256
    .line 257
    move-result p0

    .line 258
    invoke-virtual {v5}, Laawz;->O()V

    .line 259
    .line 260
    .line 261
    iget-object v0, v5, Laawz;->b:Laaxe;

    .line 262
    .line 263
    check-cast v0, Lxqp;

    .line 264
    .line 265
    add-int/lit8 p0, p0, -0x1

    .line 266
    .line 267
    iput p0, v0, Lxqp;->e:I

    .line 268
    .line 269
    iget p0, v0, Lxqp;->b:I

    .line 270
    .line 271
    or-int/lit8 p0, p0, 0x4

    .line 272
    .line 273
    iput p0, v0, Lxqp;->b:I

    .line 274
    .line 275
    invoke-static {p2}, Lgqi;->ae(Landroid/content/Context;)Lfxa;

    .line 276
    .line 277
    .line 278
    move-result-object p0

    .line 279
    invoke-interface {p0}, Lfxa;->d()I

    .line 280
    .line 281
    .line 282
    move-result p0

    .line 283
    invoke-virtual {v5}, Laawz;->O()V

    .line 284
    .line 285
    .line 286
    iget-object p2, v5, Laawz;->b:Laaxe;

    .line 287
    .line 288
    check-cast p2, Lxqp;

    .line 289
    .line 290
    add-int/lit8 p0, p0, -0x1

    .line 291
    .line 292
    iput p0, p2, Lxqp;->o:I

    .line 293
    .line 294
    iget p0, p2, Lxqp;->b:I

    .line 295
    .line 296
    or-int/lit16 p0, p0, 0x2000

    .line 297
    .line 298
    iput p0, p2, Lxqp;->b:I

    .line 299
    .line 300
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 301
    .line 302
    .line 303
    move-result-object p0

    .line 304
    new-array p2, v1, [Ljava/lang/Object;

    .line 305
    .line 306
    aput-object p0, p2, p1

    .line 307
    .line 308
    invoke-interface {v3, v4, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 309
    .line 310
    .line 311
    :cond_3
    return-void
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "GifSimplifiedKeyboardPeer"

    .line 2
    .line 3
    return-object p0
.end method

.method public final h()V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljmo;->F()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    invoke-virtual {p0, v0}, Ljmo;->t(Z)V

    .line 6
    .line 7
    .line 8
    sget-object v1, Lxed;->a:Lwyx;

    .line 9
    .line 10
    iput-object v1, p0, Ljmo;->o:Lwyx;

    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    iput-object v2, p0, Ljmo;->n:Lgzz;

    .line 14
    .line 15
    invoke-direct {p0}, Ljmo;->G()V

    .line 16
    .line 17
    .line 18
    iput-object v2, p0, Ljmo;->I:Ljava/util/List;

    .line 19
    .line 20
    iput-object v1, p0, Ljmo;->l:Lwyx;

    .line 21
    .line 22
    iget-object v1, p0, Ljmo;->E:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 23
    .line 24
    invoke-virtual {v1, v2}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 25
    .line 26
    .line 27
    iget-object v1, p0, Ljmo;->k:Lreh;

    .line 28
    .line 29
    invoke-virtual {v1}, Lreh;->J()V

    .line 30
    .line 31
    .line 32
    iget-object v1, p0, Ljmo;->J:Ljava/util/Set;

    .line 33
    .line 34
    invoke-interface {v1}, Ljava/util/Set;->clear()V

    .line 35
    .line 36
    .line 37
    iget-object v1, p0, Ljmo;->m:Ljava/util/Map;

    .line 38
    .line 39
    invoke-interface {v1}, Ljava/util/Map;->clear()V

    .line 40
    .line 41
    .line 42
    sget-object v1, Lnev;->a:Lnev;

    .line 43
    .line 44
    invoke-virtual {p0, v1}, Ljmo;->u(Lnev;)V

    .line 45
    .line 46
    .line 47
    iget-object v1, p0, Ljmo;->z:Lmbk;

    .line 48
    .line 49
    invoke-virtual {v1}, Lmbk;->n()V

    .line 50
    .line 51
    .line 52
    iget-object v1, p0, Ljmo;->i:Lgor;

    .line 53
    .line 54
    invoke-virtual {v1}, Lgor;->b()V

    .line 55
    .line 56
    .line 57
    iget-object v1, p0, Ljmo;->G:Landroid/view/ViewGroup;

    .line 58
    .line 59
    invoke-virtual {v1}, Landroid/view/ViewGroup;->removeAllViews()V

    .line 60
    .line 61
    .line 62
    sget-object v1, Lgyn;->ai:Lgyn;

    .line 63
    .line 64
    iget-boolean v2, p0, Ljmo;->p:Z

    .line 65
    .line 66
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 67
    .line 68
    .line 69
    move-result-object v2

    .line 70
    const/4 v3, 0x1

    .line 71
    new-array v3, v3, [Ljava/lang/Object;

    .line 72
    .line 73
    aput-object v2, v3, v0

    .line 74
    .line 75
    iget-object v2, p0, Ljmo;->g:Lqhw;

    .line 76
    .line 77
    invoke-interface {v2, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 78
    .line 79
    .line 80
    iput-boolean v0, p0, Ljmo;->p:Z

    .line 81
    .line 82
    iget-object p0, p0, Ljmo;->B:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 83
    .line 84
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->clearAnimation()V

    .line 85
    .line 86
    .line 87
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->J()V

    .line 88
    .line 89
    .line 90
    return-void
.end method

.method public final i()V
    .locals 9

    .line 1
    iget-object v0, p0, Ljmo;->k:Lreh;

    .line 2
    .line 3
    invoke-virtual {v0}, Lreh;->X()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_7

    .line 8
    .line 9
    iget-object v1, p0, Ljmo;->n:Lgzz;

    .line 10
    .line 11
    if-eqz v1, :cond_7

    .line 12
    .line 13
    invoke-virtual {p0}, Ljmo;->A()Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-nez v1, :cond_7

    .line 18
    .line 19
    iget-object v1, p0, Ljmo;->j:Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;

    .line 20
    .line 21
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->X()I

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    iget v3, v1, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 26
    .line 27
    new-array v3, v3, [I

    .line 28
    .line 29
    invoke-virtual {v1, v3}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->W([I)[I

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    array-length v3, v1

    .line 34
    const/4 v4, 0x0

    .line 35
    const/4 v5, -0x1

    .line 36
    move v6, v4

    .line 37
    move v7, v5

    .line 38
    :goto_0
    if-ge v6, v3, :cond_2

    .line 39
    .line 40
    aget v8, v1, v6

    .line 41
    .line 42
    if-ltz v8, :cond_1

    .line 43
    .line 44
    if-eq v7, v5, :cond_0

    .line 45
    .line 46
    if-le v8, v7, :cond_1

    .line 47
    .line 48
    :cond_0
    move v7, v8

    .line 49
    :cond_1
    add-int/lit8 v6, v6, 0x1

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_2
    if-ne v2, v5, :cond_3

    .line 53
    .line 54
    move v2, v4

    .line 55
    :cond_3
    if-ne v7, v5, :cond_4

    .line 56
    .line 57
    add-int/lit8 v7, v2, 0x2

    .line 58
    .line 59
    :cond_4
    invoke-virtual {v0}, Lreh;->gJ()I

    .line 60
    .line 61
    .line 62
    move-result v0

    .line 63
    add-int/lit8 v2, v2, -0x2

    .line 64
    .line 65
    invoke-static {v4, v2}, Ljava/lang/Math;->max(II)I

    .line 66
    .line 67
    .line 68
    move-result v1

    .line 69
    add-int/2addr v0, v5

    .line 70
    add-int/lit8 v7, v7, 0x2

    .line 71
    .line 72
    invoke-static {v0, v7}, Ljava/lang/Math;->min(II)I

    .line 73
    .line 74
    .line 75
    move-result v0

    .line 76
    new-instance v2, Ljava/util/LinkedHashSet;

    .line 77
    .line 78
    invoke-direct {v2}, Ljava/util/LinkedHashSet;-><init>()V

    .line 79
    .line 80
    .line 81
    :goto_1
    if-gt v1, v0, :cond_6

    .line 82
    .line 83
    invoke-virtual {p0, v1}, Ljmo;->d(I)Lj$/util/Optional;

    .line 84
    .line 85
    .line 86
    move-result-object v3

    .line 87
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    new-instance v5, Liqz;

    .line 91
    .line 92
    const/4 v6, 0x3

    .line 93
    invoke-direct {v5, v2, v6}, Liqz;-><init>(Ljava/lang/Object;I)V

    .line 94
    .line 95
    .line 96
    invoke-virtual {v3}, Lj$/util/Optional;->isPresent()Z

    .line 97
    .line 98
    .line 99
    move-result v6

    .line 100
    const/4 v7, 0x1

    .line 101
    if-ne v7, v6, :cond_5

    .line 102
    .line 103
    invoke-virtual {v3}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    move-result-object v3

    .line 107
    iget-object v5, v5, Liqz;->a:Ljava/lang/Object;

    .line 108
    .line 109
    check-cast v3, Lgqs;

    .line 110
    .line 111
    invoke-interface {v5, v3}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 112
    .line 113
    .line 114
    :cond_5
    add-int/lit8 v1, v1, 0x1

    .line 115
    .line 116
    goto :goto_1

    .line 117
    :cond_6
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 118
    .line 119
    .line 120
    move-result-object v0

    .line 121
    :goto_2
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 122
    .line 123
    .line 124
    move-result v1

    .line 125
    if-eqz v1, :cond_7

    .line 126
    .line 127
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object v1

    .line 131
    check-cast v1, Lgqs;

    .line 132
    .line 133
    invoke-virtual {p0, v1, v4}, Ljmo;->f(Lgqs;Z)V

    .line 134
    .line 135
    .line 136
    goto :goto_2

    .line 137
    :cond_7
    return-void
.end method

.method public final j()V
    .locals 7

    .line 1
    iget-object v0, p0, Ljmo;->o:Lwyx;

    .line 2
    .line 3
    invoke-virtual {v0}, Lwyx;->size()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    new-array v0, v0, [I

    .line 8
    .line 9
    new-instance v1, Ljava/util/ArrayList;

    .line 10
    .line 11
    iget-object v2, p0, Ljmo;->o:Lwyx;

    .line 12
    .line 13
    invoke-virtual {v2}, Lwyx;->size()I

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    shl-int/lit8 v2, v2, 0x1

    .line 18
    .line 19
    invoke-direct {v1, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 20
    .line 21
    .line 22
    const/4 v2, 0x0

    .line 23
    :goto_0
    iget-object v3, p0, Ljmo;->o:Lwyx;

    .line 24
    .line 25
    invoke-virtual {v3}, Lwyx;->size()I

    .line 26
    .line 27
    .line 28
    move-result v3

    .line 29
    if-ge v2, v3, :cond_0

    .line 30
    .line 31
    iget-object v3, p0, Ljmo;->o:Lwyx;

    .line 32
    .line 33
    invoke-virtual {v3, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    check-cast v3, Lgqs;

    .line 38
    .line 39
    new-instance v4, Ljmu;

    .line 40
    .line 41
    invoke-direct {v4, v3}, Ljmu;-><init>(Lgqs;)V

    .line 42
    .line 43
    .line 44
    invoke-interface {v1, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 45
    .line 46
    .line 47
    new-instance v3, Ljmt;

    .line 48
    .line 49
    invoke-direct {v3}, Ljmt;-><init>()V

    .line 50
    .line 51
    .line 52
    invoke-interface {v1, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 53
    .line 54
    .line 55
    const/4 v3, 0x2

    .line 56
    aput v3, v0, v2

    .line 57
    .line 58
    add-int/lit8 v2, v2, 0x1

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_0
    new-instance v2, Lgzz;

    .line 62
    .line 63
    invoke-direct {v2, v0}, Lgzz;-><init>([I)V

    .line 64
    .line 65
    .line 66
    iput-object v2, p0, Ljmo;->n:Lgzz;

    .line 67
    .line 68
    sget-object v0, Lxed;->a:Lwyx;

    .line 69
    .line 70
    iput-object v0, p0, Ljmo;->l:Lwyx;

    .line 71
    .line 72
    iget-object v0, p0, Ljmo;->J:Ljava/util/Set;

    .line 73
    .line 74
    invoke-interface {v0}, Ljava/util/Set;->clear()V

    .line 75
    .line 76
    .line 77
    invoke-virtual {p0}, Ljmo;->A()Z

    .line 78
    .line 79
    .line 80
    move-result v0

    .line 81
    if-eqz v0, :cond_1

    .line 82
    .line 83
    iput-object v1, p0, Ljmo;->I:Ljava/util/List;

    .line 84
    .line 85
    goto :goto_2

    .line 86
    :cond_1
    const/4 v0, 0x0

    .line 87
    iput-object v0, p0, Ljmo;->I:Ljava/util/List;

    .line 88
    .line 89
    iget-object p0, p0, Ljmo;->k:Lreh;

    .line 90
    .line 91
    invoke-virtual {p0}, Lreh;->J()V

    .line 92
    .line 93
    .line 94
    iget-object v0, p0, Lreh;->a:Ljava/util/List;

    .line 95
    .line 96
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 97
    .line 98
    .line 99
    move-result v2

    .line 100
    invoke-interface {v1}, Ljava/util/Collection;->isEmpty()Z

    .line 101
    .line 102
    .line 103
    move-result v3

    .line 104
    if-nez v3, :cond_3

    .line 105
    .line 106
    new-instance v3, Ljava/util/ArrayList;

    .line 107
    .line 108
    invoke-interface {v1}, Ljava/util/Collection;->size()I

    .line 109
    .line 110
    .line 111
    move-result v4

    .line 112
    invoke-direct {v3, v4}, Ljava/util/ArrayList;-><init>(I)V

    .line 113
    .line 114
    .line 115
    invoke-interface {v1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 116
    .line 117
    .line 118
    move-result-object v1

    .line 119
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 120
    .line 121
    .line 122
    move-result v4

    .line 123
    if-eqz v4, :cond_2

    .line 124
    .line 125
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 126
    .line 127
    .line 128
    move-result-object v4

    .line 129
    invoke-virtual {v4}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 130
    .line 131
    .line 132
    move-result-object v5

    .line 133
    invoke-virtual {p0, v5}, Lreh;->aa(Ljava/lang/Class;)Lylb;

    .line 134
    .line 135
    .line 136
    move-result-object v5

    .line 137
    new-instance v6, Lreq;

    .line 138
    .line 139
    invoke-direct {v6, v4, v5}, Lreq;-><init>(Ljava/lang/Object;Lylb;)V

    .line 140
    .line 141
    .line 142
    invoke-interface {v3, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 143
    .line 144
    .line 145
    goto :goto_1

    .line 146
    :cond_2
    invoke-interface {v0, v2, v3}, Ljava/util/List;->addAll(ILjava/util/Collection;)Z

    .line 147
    .line 148
    .line 149
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 150
    .line 151
    .line 152
    move-result v0

    .line 153
    invoke-virtual {p0, v2, v0}, Ljx;->gV(II)V

    .line 154
    .line 155
    .line 156
    :cond_3
    :goto_2
    return-void
.end method

.method public final k()V
    .locals 4

    .line 1
    iget-object v0, p0, Ljmo;->C:Lgqt;

    .line 2
    .line 3
    invoke-virtual {v0}, Lgqt;->b()Lorm;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Lorv;

    .line 8
    .line 9
    invoke-direct {v1}, Lorv;-><init>()V

    .line 10
    .line 11
    .line 12
    iget-object v2, p0, Ljmo;->A:Lcdh;

    .line 13
    .line 14
    iput-object v2, v1, Lorv;->b:Lcdh;

    .line 15
    .line 16
    new-instance v2, Ljht;

    .line 17
    .line 18
    const/16 v3, 0x12

    .line 19
    .line 20
    invoke-direct {v2, p0, v3}, Ljht;-><init>(Ljava/lang/Object;I)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v1, v2}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 24
    .line 25
    .line 26
    iget-object p0, p0, Ljmo;->f:Ljava/util/concurrent/Executor;

    .line 27
    .line 28
    iput-object p0, v1, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 29
    .line 30
    invoke-virtual {v1}, Lorv;->a()Lorh;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    invoke-virtual {v0, p0}, Lorm;->E(Lorh;)V

    .line 35
    .line 36
    .line 37
    return-void
.end method

.method public final l(Lxqm;)V
    .locals 6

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
    const/4 v3, 0x2

    .line 17
    iput v3, v2, Lxqp;->c:I

    .line 18
    .line 19
    iget v4, v2, Lxqp;->b:I

    .line 20
    .line 21
    const/4 v5, 0x1

    .line 22
    or-int/2addr v4, v5

    .line 23
    iput v4, v2, Lxqp;->b:I

    .line 24
    .line 25
    iget-object v2, p0, Ljmo;->u:Ljava/lang/String;

    .line 26
    .line 27
    iget-object v4, p0, Ljmo;->t:Lgqs;

    .line 28
    .line 29
    invoke-static {v4}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 30
    .line 31
    .line 32
    move-result-object v4

    .line 33
    invoke-static {v2, v4}, Ljmo;->c(Ljava/lang/String;Lj$/util/Optional;)Lxqo;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    invoke-virtual {v1}, Laawz;->O()V

    .line 38
    .line 39
    .line 40
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 41
    .line 42
    check-cast v4, Lxqp;

    .line 43
    .line 44
    iget v2, v2, Lxqo;->w:I

    .line 45
    .line 46
    iput v2, v4, Lxqp;->d:I

    .line 47
    .line 48
    iget v2, v4, Lxqp;->b:I

    .line 49
    .line 50
    or-int/2addr v2, v3

    .line 51
    iput v2, v4, Lxqp;->b:I

    .line 52
    .line 53
    invoke-virtual {v1}, Laawz;->O()V

    .line 54
    .line 55
    .line 56
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 57
    .line 58
    check-cast v2, Lxqp;

    .line 59
    .line 60
    iget p1, p1, Lxqm;->T:I

    .line 61
    .line 62
    iput p1, v2, Lxqp;->g:I

    .line 63
    .line 64
    iget p1, v2, Lxqp;->b:I

    .line 65
    .line 66
    or-int/lit8 p1, p1, 0x20

    .line 67
    .line 68
    iput p1, v2, Lxqp;->b:I

    .line 69
    .line 70
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    new-array v1, v5, [Ljava/lang/Object;

    .line 75
    .line 76
    const/4 v2, 0x0

    .line 77
    aput-object p1, v1, v2

    .line 78
    .line 79
    iget-object p0, p0, Ljmo;->g:Lqhw;

    .line 80
    .line 81
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 82
    .line 83
    .line 84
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
    iget-object v0, p0, Ljmo;->c:Lpnq;

    .line 14
    .line 15
    iget-object v1, p0, Ljmo;->b:Landroid/content/Context;

    .line 16
    .line 17
    iget-object p0, p0, Ljmo;->u:Ljava/lang/String;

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

.method public final p(Lgqs;Ljava/lang/Throwable;)V
    .locals 4

    .line 1
    sget-object v0, Ljmo;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    invoke-interface {v0, p2}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object p2

    .line 13
    check-cast p2, Lxhd;

    .line 14
    .line 15
    const/16 v0, 0x338

    .line 16
    .line 17
    const-string v1, "GifSimplifiedKeyboardPeer.java"

    .line 18
    .line 19
    const-string v2, "com/google/android/apps/inputmethod/libs/search/gif/GifSimplifiedKeyboardPeer"

    .line 20
    .line 21
    const-string v3, "onCategoryLoadFailed"

    .line 22
    .line 23
    invoke-interface {p2, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p2

    .line 27
    check-cast p2, Lxhd;

    .line 28
    .line 29
    const-string v0, "Failed to fetch GIFs for category: %s"

    .line 30
    .line 31
    iget-object v1, p1, Lgqs;->a:Ljava/lang/String;

    .line 32
    .line 33
    invoke-interface {p2, v0, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    iget-object p2, p0, Ljmo;->o:Lwyx;

    .line 37
    .line 38
    invoke-virtual {p2, p1}, Lwyx;->indexOf(Ljava/lang/Object;)I

    .line 39
    .line 40
    .line 41
    move-result p2

    .line 42
    const/4 v0, -0x1

    .line 43
    if-eq p2, v0, :cond_0

    .line 44
    .line 45
    iget-object v0, p0, Ljmo;->b:Landroid/content/Context;

    .line 46
    .line 47
    new-instance v1, Ljmr;

    .line 48
    .line 49
    const v2, 0x7f140444

    .line 50
    .line 51
    .line 52
    invoke-virtual {v0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    invoke-direct {v1, v0}, Ljmr;-><init>(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    invoke-static {v1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    invoke-virtual {p0, p2, v0}, Ljmo;->r(ILjava/util/List;)V

    .line 64
    .line 65
    .line 66
    :cond_0
    iget-object p1, p1, Lgqs;->b:Lxqk;

    .line 67
    .line 68
    sget-object p2, Lxqk;->b:Lxqk;

    .line 69
    .line 70
    if-eq p1, p2, :cond_1

    .line 71
    .line 72
    iget-object p0, p0, Ljmo;->g:Lqhw;

    .line 73
    .line 74
    sget-object p1, Lgyn;->a:Lgyn;

    .line 75
    .line 76
    const/4 p2, 0x0

    .line 77
    new-array p2, p2, [Ljava/lang/Object;

    .line 78
    .line 79
    invoke-interface {p0, p1, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    :cond_1
    return-void
.end method

.method public final q(Ljava/lang/String;Lxqm;)V
    .locals 8

    .line 1
    const-class v1, Lcom/google/android/apps/inputmethod/libs/expression/extension/IGifKeyboardExtension;

    .line 2
    .line 3
    sget-object v3, Lojw;->c:Lojw;

    .line 4
    .line 5
    const-string v4, "query"

    .line 6
    .line 7
    const-string v0, "extension_interface"

    .line 8
    .line 9
    const-string v2, "activation_source"

    .line 10
    .line 11
    const-string v6, "click_type"

    .line 12
    .line 13
    move-object v5, p1

    .line 14
    move-object v7, p2

    .line 15
    invoke-static/range {v0 .. v7}, Lwze;->n(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    new-instance p2, Lqey;

    .line 20
    .line 21
    const/4 v0, 0x0

    .line 22
    const v1, 0x7fffffff

    .line 23
    .line 24
    .line 25
    const/16 v2, -0x274b

    .line 26
    .line 27
    invoke-direct {p2, v2, v0, p1, v1}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 28
    .line 29
    .line 30
    invoke-static {p2}, Lojj;->d(Lqey;)Lojj;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 35
    .line 36
    .line 37
    move-result-wide v0

    .line 38
    iput-wide v0, p1, Lojj;->j:J

    .line 39
    .line 40
    iget-object p0, p0, Ljmo;->c:Lpnq;

    .line 41
    .line 42
    invoke-interface {p0, p1}, Lpnq;->O(Lojj;)V

    .line 43
    .line 44
    .line 45
    return-void
.end method

.method public final r(ILjava/util/List;)V
    .locals 9

    .line 1
    iget-object v0, p0, Ljmo;->n:Lgzz;

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    if-ltz p1, :cond_4

    .line 6
    .line 7
    iget-object v1, p0, Ljmo;->o:Lwyx;

    .line 8
    .line 9
    invoke-virtual {v1}, Lwyx;->size()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-ge p1, v1, :cond_4

    .line 14
    .line 15
    invoke-virtual {v0, p1}, Lgzz;->c(I)I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    invoke-interface {p2}, Ljava/util/List;->size()I

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    const/4 v3, 0x1

    .line 24
    add-int/2addr v2, v3

    .line 25
    add-int/lit8 v4, v1, 0x1

    .line 26
    .line 27
    invoke-virtual {v0, p1, v2}, Lgzz;->d(II)I

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    add-int/lit8 v5, p1, -0x1

    .line 32
    .line 33
    iget v6, p0, Ljmo;->L:I

    .line 34
    .line 35
    const/4 v7, -0x1

    .line 36
    if-eq v6, v7, :cond_0

    .line 37
    .line 38
    add-int v8, v1, p1

    .line 39
    .line 40
    if-lt v6, v8, :cond_0

    .line 41
    .line 42
    sub-int/2addr v2, p1

    .line 43
    add-int/2addr v6, v2

    .line 44
    iput v6, p0, Ljmo;->L:I

    .line 45
    .line 46
    :cond_0
    invoke-virtual {p0}, Ljmo;->A()Z

    .line 47
    .line 48
    .line 49
    move-result v2

    .line 50
    if-eqz v2, :cond_1

    .line 51
    .line 52
    iget-object p0, p0, Ljmo;->I:Ljava/util/List;

    .line 53
    .line 54
    if-eqz p0, :cond_4

    .line 55
    .line 56
    add-int/2addr v1, p1

    .line 57
    invoke-interface {p0, v4, v1}, Ljava/util/List;->subList(II)Ljava/util/List;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    invoke-interface {p1}, Ljava/util/List;->clear()V

    .line 62
    .line 63
    .line 64
    invoke-interface {p0, v4, p2}, Ljava/util/List;->addAll(ILjava/util/Collection;)Z

    .line 65
    .line 66
    .line 67
    goto :goto_1

    .line 68
    :cond_1
    iput-boolean v3, p0, Ljmo;->w:Z

    .line 69
    .line 70
    iget-object p1, p0, Ljmo;->k:Lreh;

    .line 71
    .line 72
    invoke-virtual {p1, v4, v5}, Lreh;->W(II)V

    .line 73
    .line 74
    .line 75
    new-instance v1, Ljava/util/ArrayList;

    .line 76
    .line 77
    invoke-interface {p2}, Ljava/util/Collection;->size()I

    .line 78
    .line 79
    .line 80
    move-result v2

    .line 81
    invoke-direct {v1, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 82
    .line 83
    .line 84
    invoke-interface {p2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 85
    .line 86
    .line 87
    move-result-object p2

    .line 88
    :goto_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 89
    .line 90
    .line 91
    move-result v2

    .line 92
    if-eqz v2, :cond_2

    .line 93
    .line 94
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object v2

    .line 98
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 99
    .line 100
    .line 101
    move-result-object v3

    .line 102
    invoke-virtual {p1, v3}, Lreh;->aa(Ljava/lang/Class;)Lylb;

    .line 103
    .line 104
    .line 105
    move-result-object v3

    .line 106
    new-instance v6, Lreq;

    .line 107
    .line 108
    invoke-direct {v6, v2, v3}, Lreq;-><init>(Ljava/lang/Object;Lylb;)V

    .line 109
    .line 110
    .line 111
    invoke-interface {v1, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 112
    .line 113
    .line 114
    goto :goto_0

    .line 115
    :cond_2
    invoke-virtual {p1, v4, v5, v1}, Lreh;->R(IILjava/util/List;)V

    .line 116
    .line 117
    .line 118
    const/4 p1, 0x0

    .line 119
    iput-boolean p1, p0, Ljmo;->w:Z

    .line 120
    .line 121
    iget p2, p0, Ljmo;->r:I

    .line 122
    .line 123
    if-eq p2, v7, :cond_3

    .line 124
    .line 125
    iget-object v1, p0, Ljmo;->o:Lwyx;

    .line 126
    .line 127
    invoke-virtual {v1}, Lwyx;->size()I

    .line 128
    .line 129
    .line 130
    move-result v1

    .line 131
    if-ge p2, v1, :cond_3

    .line 132
    .line 133
    iget p2, p0, Ljmo;->r:I

    .line 134
    .line 135
    invoke-virtual {v0, p2}, Lgzz;->c(I)I

    .line 136
    .line 137
    .line 138
    move-result p2

    .line 139
    if-eq p2, v7, :cond_3

    .line 140
    .line 141
    iput p2, p0, Ljmo;->L:I

    .line 142
    .line 143
    iget-object v0, p0, Ljmo;->j:Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;

    .line 144
    .line 145
    invoke-virtual {v0, p2, p1}, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->aa(II)V

    .line 146
    .line 147
    .line 148
    :cond_3
    iget-object p1, p0, Ljmo;->E:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 149
    .line 150
    new-instance p2, Ljhh;

    .line 151
    .line 152
    const/16 v0, 0xf

    .line 153
    .line 154
    invoke-direct {p2, p0, v0}, Ljhh;-><init>(Ljava/lang/Object;I)V

    .line 155
    .line 156
    .line 157
    invoke-virtual {p1, p2}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->post(Ljava/lang/Runnable;)Z

    .line 158
    .line 159
    .line 160
    :cond_4
    :goto_1
    return-void
.end method

.method public final s(I)V
    .locals 1

    .line 1
    iget-object v0, p0, Ljmo;->n:Lgzz;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    if-ltz p1, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Ljmo;->o:Lwyx;

    .line 8
    .line 9
    invoke-virtual {v0}, Lwyx;->size()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-ge p1, v0, :cond_0

    .line 14
    .line 15
    iget-object v0, p0, Ljmo;->n:Lgzz;

    .line 16
    .line 17
    invoke-virtual {v0, p1}, Lgzz;->c(I)I

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    const/4 v0, -0x1

    .line 22
    if-eq p1, v0, :cond_0

    .line 23
    .line 24
    iput p1, p0, Ljmo;->L:I

    .line 25
    .line 26
    iget-object v0, p0, Ljmo;->E:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 27
    .line 28
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->ao()V

    .line 29
    .line 30
    .line 31
    iget-object p0, p0, Ljmo;->j:Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;

    .line 32
    .line 33
    const/4 v0, 0x0

    .line 34
    invoke-virtual {p0, p1, v0}, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->aa(II)V

    .line 35
    .line 36
    .line 37
    :cond_0
    return-void
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final t(Z)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq v0, p1, :cond_0

    .line 3
    .line 4
    const/16 p1, 0x8

    .line 5
    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p1, 0x0

    .line 8
    :goto_0
    iget-object p0, p0, Ljmo;->F:Landroid/view/View;

    .line 9
    .line 10
    invoke-virtual {p0, p1}, Landroid/view/View;->setVisibility(I)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final u(Lnev;)V
    .locals 3

    .line 1
    iget-object v0, p0, Ljmo;->q:Lnev;

    .line 2
    .line 3
    if-ne v0, p1, :cond_0

    .line 4
    .line 5
    sget-object p0, Ljmo;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lxhd;

    .line 12
    .line 13
    const/16 p1, 0x24b

    .line 14
    .line 15
    const-string v0, "GifSimplifiedKeyboardPeer.java"

    .line 16
    .line 17
    const-string v1, "com/google/android/apps/inputmethod/libs/search/gif/GifSimplifiedKeyboardPeer"

    .line 18
    .line 19
    const-string v2, "setReportContentState"

    .line 20
    .line 21
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const-string p1, "New report content state is the same as current one"

    .line 28
    .line 29
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    iget-object v0, p0, Ljmo;->i:Lgor;

    .line 34
    .line 35
    new-instance v1, Ljhh;

    .line 36
    .line 37
    const/16 v2, 0x11

    .line 38
    .line 39
    invoke-direct {v1, p0, v2}, Ljhh;-><init>(Ljava/lang/Object;I)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {v0, p1, v1}, Lgor;->d(Lnev;Ljava/lang/Runnable;)V

    .line 43
    .line 44
    .line 45
    iput-object p1, p0, Ljmo;->q:Lnev;

    .line 46
    .line 47
    iget-object p0, p0, Ljmo;->k:Lreh;

    .line 48
    .line 49
    invoke-virtual {p0, p1}, Lreh;->K(Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    :goto_0
    return-void
.end method

.method public final v(Landroid/view/ViewGroup;Ljlr;)V
    .locals 9

    .line 1
    invoke-virtual {p0}, Ljmo;->A()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iget-object v0, p0, Ljmo;->g:Lqhw;

    .line 9
    .line 10
    sget-object v2, Lgyn;->a:Lgyn;

    .line 11
    .line 12
    new-array v3, v1, [Ljava/lang/Object;

    .line 13
    .line 14
    invoke-interface {v0, v2, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    :cond_0
    iget-object v0, p0, Ljmo;->b:Landroid/content/Context;

    .line 18
    .line 19
    iget-object v2, p0, Ljmo;->c:Lpnq;

    .line 20
    .line 21
    invoke-interface {v2}, Lpnq;->dB()Lmrd;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    invoke-virtual {p2}, Ljlr;->ordinal()I

    .line 26
    .line 27
    .line 28
    move-result v3

    .line 29
    const/4 v4, 0x3

    .line 30
    const/4 v5, 0x1

    .line 31
    const/4 v6, 0x2

    .line 32
    if-eqz v3, :cond_1

    .line 33
    .line 34
    if-eq v3, v5, :cond_1

    .line 35
    .line 36
    if-eq v3, v6, :cond_1

    .line 37
    .line 38
    const/4 p0, 0x0

    .line 39
    if-eq v3, v4, :cond_2

    .line 40
    .line 41
    new-instance p1, Ljava/lang/RuntimeException;

    .line 42
    .line 43
    invoke-direct {p1, p0, p0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 44
    .line 45
    .line 46
    throw p1

    .line 47
    :cond_1
    new-instance v3, Ljhh;

    .line 48
    .line 49
    const/16 v7, 0x10

    .line 50
    .line 51
    invoke-direct {v3, p0, v7}, Ljhh;-><init>(Ljava/lang/Object;I)V

    .line 52
    .line 53
    .line 54
    move-object p0, v3

    .line 55
    :cond_2
    invoke-virtual {p2}, Ljlr;->ordinal()I

    .line 56
    .line 57
    .line 58
    move-result v3

    .line 59
    const v7, 0x7f080430

    .line 60
    .line 61
    .line 62
    const v8, 0x7f140509

    .line 63
    .line 64
    .line 65
    if-eqz v3, :cond_6

    .line 66
    .line 67
    if-eq v3, v5, :cond_5

    .line 68
    .line 69
    if-eq v3, v6, :cond_4

    .line 70
    .line 71
    if-eq v3, v4, :cond_3

    .line 72
    .line 73
    sget-object p0, Ljmy;->a:Lxhg;

    .line 74
    .line 75
    sget-object v3, Lood;->a:Lood;

    .line 76
    .line 77
    invoke-virtual {p0, v3}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    const/16 v3, 0xd7

    .line 82
    .line 83
    const-string v4, "GifSimplifiedViews.java"

    .line 84
    .line 85
    const-string v5, "com/google/android/apps/inputmethod/libs/search/gif/GifSimplifiedViews"

    .line 86
    .line 87
    const-string v6, "createErrorCard"

    .line 88
    .line 89
    invoke-interface {p0, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 90
    .line 91
    .line 92
    move-result-object p0

    .line 93
    check-cast p0, Lxhd;

    .line 94
    .line 95
    const-string v3, "Unexpected errorType: %s"

    .line 96
    .line 97
    invoke-interface {p0, v3, p2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    invoke-static {}, Lgol;->a()Lgok;

    .line 101
    .line 102
    .line 103
    move-result-object p0

    .line 104
    invoke-virtual {p0, v1}, Lgok;->f(I)V

    .line 105
    .line 106
    .line 107
    invoke-virtual {p0}, Lgok;->a()Lgol;

    .line 108
    .line 109
    .line 110
    move-result-object p0

    .line 111
    goto :goto_2

    .line 112
    :cond_3
    const p2, 0x7f14082a

    .line 113
    .line 114
    .line 115
    const v7, 0x7f0805f8

    .line 116
    .line 117
    .line 118
    goto :goto_1

    .line 119
    :cond_4
    const p2, 0x7f14042d

    .line 120
    .line 121
    .line 122
    goto :goto_0

    .line 123
    :cond_5
    const p2, 0x7f14041a

    .line 124
    .line 125
    .line 126
    goto :goto_0

    .line 127
    :cond_6
    const p2, 0x7f14042a

    .line 128
    .line 129
    .line 130
    :goto_0
    move v5, v6

    .line 131
    move v1, v8

    .line 132
    :goto_1
    invoke-static {}, Lgol;->a()Lgok;

    .line 133
    .line 134
    .line 135
    move-result-object v3

    .line 136
    invoke-virtual {v3, v5}, Lgok;->f(I)V

    .line 137
    .line 138
    .line 139
    invoke-virtual {v3, v7}, Lgok;->h(I)V

    .line 140
    .line 141
    .line 142
    invoke-virtual {v3, p2}, Lgok;->g(I)V

    .line 143
    .line 144
    .line 145
    invoke-virtual {v3, v1}, Lgok;->e(I)V

    .line 146
    .line 147
    .line 148
    iput-object p0, v3, Lgok;->a:Ljava/lang/Runnable;

    .line 149
    .line 150
    invoke-virtual {v3}, Lgok;->a()Lgol;

    .line 151
    .line 152
    .line 153
    move-result-object p0

    .line 154
    :goto_2
    invoke-virtual {p0, v0, p1, v2}, Lgol;->r(Landroid/content/Context;Landroid/view/ViewGroup;Lmrd;)V

    .line 155
    .line 156
    .line 157
    return-void
.end method

.method public final w(Z)V
    .locals 4

    .line 1
    new-instance v0, Lgpo;

    .line 2
    .line 3
    iget-object v1, p0, Ljmo;->u:Ljava/lang/String;

    .line 4
    .line 5
    new-instance v2, Ljgq;

    .line 6
    .line 7
    const/4 v3, 0x2

    .line 8
    invoke-direct {v2, p0, v3}, Ljgq;-><init>(Ljava/lang/Object;I)V

    .line 9
    .line 10
    .line 11
    invoke-direct {v0, v1, v2, p1}, Lgpo;-><init>(Ljava/lang/String;Lgpm;Z)V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Ljmo;->i:Lgor;

    .line 15
    .line 16
    invoke-virtual {p0, v0}, Lgor;->g(Lgpo;)V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method public final x()V
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Ljmo;->t:Lgqs;

    .line 4
    .line 5
    invoke-direct {v0}, Ljmo;->G()V

    .line 6
    .line 7
    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    iget-object v2, v0, Ljmo;->o:Lwyx;

    .line 11
    .line 12
    invoke-virtual {v2, v1}, Lwyx;->indexOf(Ljava/lang/Object;)I

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    invoke-direct {v0}, Ljmo;->D()I

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    :goto_0
    const/4 v3, -0x1

    .line 22
    if-ne v2, v3, :cond_1

    .line 23
    .line 24
    invoke-direct {v0}, Ljmo;->C()I

    .line 25
    .line 26
    .line 27
    move-result v2

    .line 28
    :cond_1
    iget-object v4, v0, Ljmo;->i:Lgor;

    .line 29
    .line 30
    iget-object v5, v0, Ljmo;->o:Lwyx;

    .line 31
    .line 32
    invoke-virtual {v5}, Lwyx;->isEmpty()Z

    .line 33
    .line 34
    .line 35
    move-result v5

    .line 36
    const/4 v6, 0x0

    .line 37
    if-eqz v5, :cond_2

    .line 38
    .line 39
    sget-object v5, Lxed;->a:Lwyx;

    .line 40
    .line 41
    goto :goto_3

    .line 42
    :cond_2
    new-instance v5, Lwys;

    .line 43
    .line 44
    const/4 v7, 0x4

    .line 45
    invoke-direct {v5, v7}, Lwym;-><init>(I)V

    .line 46
    .line 47
    .line 48
    iget-object v7, v0, Ljmo;->b:Landroid/content/Context;

    .line 49
    .line 50
    invoke-virtual {v7}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 51
    .line 52
    .line 53
    move-result-object v7

    .line 54
    iget-object v8, v0, Ljmo;->o:Lwyx;

    .line 55
    .line 56
    invoke-interface {v8}, Ljava/util/List;->size()I

    .line 57
    .line 58
    .line 59
    move-result v9

    .line 60
    move v10, v6

    .line 61
    :goto_1
    if-ge v10, v9, :cond_4

    .line 62
    .line 63
    invoke-interface {v8, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object v11

    .line 67
    check-cast v11, Lgqs;

    .line 68
    .line 69
    invoke-static {v11}, Ljlt;->c(Lgqs;)I

    .line 70
    .line 71
    .line 72
    move-result v12

    .line 73
    const/4 v13, 0x3

    .line 74
    if-ne v12, v13, :cond_3

    .line 75
    .line 76
    iget-object v13, v11, Lgqs;->a:Ljava/lang/String;

    .line 77
    .line 78
    new-instance v12, Lgow;

    .line 79
    .line 80
    sget-object v14, Lgoy;->b:Lgoy;

    .line 81
    .line 82
    invoke-static {v11}, Ljlt;->a(Lgqs;)I

    .line 83
    .line 84
    .line 85
    move-result v15

    .line 86
    invoke-static {v11, v7}, Ljlt;->b(Lgqs;Landroid/content/res/Resources;)Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    move-result-object v16

    .line 90
    const/16 v17, 0x0

    .line 91
    .line 92
    invoke-direct/range {v12 .. v17}, Lgow;-><init>(Ljava/lang/String;Lgoy;ILjava/lang/String;I)V

    .line 93
    .line 94
    .line 95
    invoke-virtual {v5, v12}, Lwys;->h(Ljava/lang/Object;)V

    .line 96
    .line 97
    .line 98
    goto :goto_2

    .line 99
    :cond_3
    iget-object v12, v11, Lgqs;->a:Ljava/lang/String;

    .line 100
    .line 101
    new-instance v13, Lgox;

    .line 102
    .line 103
    invoke-static {}, Lphf;->g()Ljava/util/Locale;

    .line 104
    .line 105
    .line 106
    move-result-object v14

    .line 107
    invoke-virtual {v12, v14}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 108
    .line 109
    .line 110
    move-result-object v15

    .line 111
    invoke-static {v15, v14}, Lslv;->n(Ljava/lang/String;Ljava/util/Locale;)Ljava/lang/String;

    .line 112
    .line 113
    .line 114
    move-result-object v14

    .line 115
    invoke-static {v11, v7}, Ljlt;->b(Lgqs;Landroid/content/res/Resources;)Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    move-result-object v15

    .line 119
    invoke-static {v11}, Ljlt;->a(Lgqs;)I

    .line 120
    .line 121
    .line 122
    move-result v11

    .line 123
    invoke-direct {v13, v12, v14, v15, v11}, Lgox;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)V

    .line 124
    .line 125
    .line 126
    invoke-virtual {v5, v13}, Lwys;->h(Ljava/lang/Object;)V

    .line 127
    .line 128
    .line 129
    :goto_2
    add-int/lit8 v10, v10, 0x1

    .line 130
    .line 131
    goto :goto_1

    .line 132
    :cond_4
    invoke-virtual {v5}, Lwys;->g()Lwyx;

    .line 133
    .line 134
    .line 135
    move-result-object v5

    .line 136
    :goto_3
    iget-object v7, v0, Ljmo;->b:Landroid/content/Context;

    .line 137
    .line 138
    new-instance v8, Lgpn;

    .line 139
    .line 140
    const v9, 0x7f141158

    .line 141
    .line 142
    .line 143
    invoke-virtual {v7, v9}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 144
    .line 145
    .line 146
    move-result-object v7

    .line 147
    new-instance v9, Ljgq;

    .line 148
    .line 149
    const/4 v10, 0x2

    .line 150
    invoke-direct {v9, v0, v10}, Ljgq;-><init>(Ljava/lang/Object;I)V

    .line 151
    .line 152
    .line 153
    invoke-direct {v8, v7, v9}, Lgpn;-><init>(Ljava/lang/String;Lgpm;)V

    .line 154
    .line 155
    .line 156
    invoke-static {v8}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 157
    .line 158
    .line 159
    move-result-object v7

    .line 160
    iget-object v8, v0, Ljmo;->D:Lqzm;

    .line 161
    .line 162
    const-string v9, "pref_key_gif_simplified_header_state"

    .line 163
    .line 164
    invoke-static {v8, v9}, Lgpk;->a(Lqzm;Ljava/lang/String;)Lgpk;

    .line 165
    .line 166
    .line 167
    move-result-object v8

    .line 168
    invoke-virtual {v4, v5, v2, v7, v8}, Lgor;->f(Lwyx;ILj$/util/Optional;Lgpk;)V

    .line 169
    .line 170
    .line 171
    iget-object v4, v0, Ljmo;->o:Lwyx;

    .line 172
    .line 173
    invoke-virtual {v4}, Lwyx;->isEmpty()Z

    .line 174
    .line 175
    .line 176
    move-result v4

    .line 177
    const/16 v5, 0x8

    .line 178
    .line 179
    if-eqz v4, :cond_5

    .line 180
    .line 181
    iget-object v1, v0, Ljmo;->E:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 182
    .line 183
    invoke-virtual {v1, v5}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->setVisibility(I)V

    .line 184
    .line 185
    .line 186
    iget-object v1, v0, Ljmo;->G:Landroid/view/ViewGroup;

    .line 187
    .line 188
    invoke-virtual {v1, v6}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 189
    .line 190
    .line 191
    sget-object v2, Ljlr;->d:Ljlr;

    .line 192
    .line 193
    invoke-virtual {v0, v1, v2}, Ljmo;->v(Landroid/view/ViewGroup;Ljlr;)V

    .line 194
    .line 195
    .line 196
    goto :goto_6

    .line 197
    :cond_5
    if-nez v1, :cond_6

    .line 198
    .line 199
    iget-object v1, v0, Ljmo;->o:Lwyx;

    .line 200
    .line 201
    invoke-virtual {v1}, Lwyx;->size()I

    .line 202
    .line 203
    .line 204
    move-result v1

    .line 205
    if-ge v2, v1, :cond_6

    .line 206
    .line 207
    iget-object v1, v0, Ljmo;->o:Lwyx;

    .line 208
    .line 209
    invoke-virtual {v1, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 210
    .line 211
    .line 212
    move-result-object v1

    .line 213
    check-cast v1, Lgqs;

    .line 214
    .line 215
    invoke-virtual {v0, v1, v2, v10}, Ljmo;->B(Lgqs;II)V

    .line 216
    .line 217
    .line 218
    :cond_6
    iget-object v1, v0, Ljmo;->E:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 219
    .line 220
    invoke-virtual {v1, v6}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->setVisibility(I)V

    .line 221
    .line 222
    .line 223
    iget-object v4, v0, Ljmo;->G:Landroid/view/ViewGroup;

    .line 224
    .line 225
    invoke-virtual {v4, v5}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 226
    .line 227
    .line 228
    iget-object v4, v0, Ljmo;->I:Ljava/util/List;

    .line 229
    .line 230
    if-eqz v4, :cond_7

    .line 231
    .line 232
    const/4 v5, 0x0

    .line 233
    iput-object v5, v0, Ljmo;->I:Ljava/util/List;

    .line 234
    .line 235
    const/4 v5, 0x1

    .line 236
    iput-boolean v5, v0, Ljmo;->w:Z

    .line 237
    .line 238
    iget-object v5, v0, Ljmo;->k:Lreh;

    .line 239
    .line 240
    invoke-virtual {v5, v4}, Lreh;->S(Ljava/lang/Iterable;)V

    .line 241
    .line 242
    .line 243
    iput-boolean v6, v0, Ljmo;->w:Z

    .line 244
    .line 245
    goto :goto_4

    .line 246
    :cond_7
    iget-object v4, v0, Ljmo;->k:Lreh;

    .line 247
    .line 248
    invoke-virtual {v4}, Lreh;->X()Z

    .line 249
    .line 250
    .line 251
    move-result v4

    .line 252
    if-eqz v4, :cond_8

    .line 253
    .line 254
    invoke-virtual {v0}, Ljmo;->j()V

    .line 255
    .line 256
    .line 257
    :cond_8
    :goto_4
    iget v4, v0, Ljmo;->L:I

    .line 258
    .line 259
    if-eq v4, v3, :cond_9

    .line 260
    .line 261
    iget-object v2, v0, Ljmo;->j:Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;

    .line 262
    .line 263
    iget v3, v0, Ljmo;->M:I

    .line 264
    .line 265
    invoke-virtual {v2, v4, v3}, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->aa(II)V

    .line 266
    .line 267
    .line 268
    invoke-direct {v0}, Ljmo;->F()V

    .line 269
    .line 270
    .line 271
    goto :goto_5

    .line 272
    :cond_9
    invoke-virtual {v0, v2}, Ljmo;->s(I)V

    .line 273
    .line 274
    .line 275
    :goto_5
    new-instance v2, Ljhh;

    .line 276
    .line 277
    const/16 v3, 0x12

    .line 278
    .line 279
    invoke-direct {v2, v0, v3}, Ljhh;-><init>(Ljava/lang/Object;I)V

    .line 280
    .line 281
    .line 282
    invoke-virtual {v1, v2}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->post(Ljava/lang/Runnable;)Z

    .line 283
    .line 284
    .line 285
    :goto_6
    return-void
.end method

.method public final y(Ljava/lang/String;Lgqs;Z)V
    .locals 5

    .line 1
    invoke-virtual {p0}, Ljmo;->A()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-nez v0, :cond_2

    .line 7
    .line 8
    iget-object v0, p0, Ljmo;->j:Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;

    .line 9
    .line 10
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->X()I

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    const/4 v3, -0x1

    .line 15
    if-eq v2, v3, :cond_1

    .line 16
    .line 17
    iput v2, p0, Ljmo;->L:I

    .line 18
    .line 19
    invoke-virtual {v0, v2}, Lkd;->Z(I)Landroid/view/View;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    if-eqz v0, :cond_0

    .line 24
    .line 25
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->ac(Landroid/view/View;)I

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    move v0, v1

    .line 31
    :goto_0
    iput v0, p0, Ljmo;->M:I

    .line 32
    .line 33
    :cond_1
    iget-object v0, p0, Ljmo;->k:Lreh;

    .line 34
    .line 35
    invoke-virtual {v0}, Lreh;->X()Z

    .line 36
    .line 37
    .line 38
    move-result v2

    .line 39
    if-nez v2, :cond_2

    .line 40
    .line 41
    iget-object v0, v0, Lreh;->a:Ljava/util/List;

    .line 42
    .line 43
    new-instance v2, Ljava/util/ArrayList;

    .line 44
    .line 45
    new-instance v3, Lqbv;

    .line 46
    .line 47
    const/4 v4, 0x6

    .line 48
    invoke-direct {v3, v4}, Lqbv;-><init>(I)V

    .line 49
    .line 50
    .line 51
    invoke-static {v0, v3}, Lwcs;->ad(Ljava/util/List;Lwqz;)Ljava/util/List;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    invoke-direct {v2, v0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 56
    .line 57
    .line 58
    iput-object v2, p0, Ljmo;->I:Ljava/util/List;

    .line 59
    .line 60
    :cond_2
    if-eqz p2, :cond_3

    .line 61
    .line 62
    iput-boolean v1, p0, Ljmo;->v:Z

    .line 63
    .line 64
    :cond_3
    invoke-virtual {p0, p1}, Ljmo;->b(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    iput-object p2, p0, Ljmo;->t:Lgqs;

    .line 68
    .line 69
    if-eqz p2, :cond_4

    .line 70
    .line 71
    iget-object v0, p0, Ljmo;->m:Ljava/util/Map;

    .line 72
    .line 73
    invoke-virtual {p2}, Lgqs;->a()Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object v1

    .line 77
    invoke-interface {v0, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    check-cast v0, Ljmn;

    .line 82
    .line 83
    goto :goto_1

    .line 84
    :cond_4
    const/4 v0, 0x0

    .line 85
    :goto_1
    iget-object v1, p0, Ljmo;->k:Lreh;

    .line 86
    .line 87
    if-eqz v0, :cond_5

    .line 88
    .line 89
    const-class p1, Lozf;

    .line 90
    .line 91
    iget-object p2, v0, Ljmn;->b:Ljava/util/List;

    .line 92
    .line 93
    invoke-virtual {v1, p1, p2}, Lreh;->T(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 94
    .line 95
    .line 96
    iget-object p1, v0, Ljmn;->a:Lorn;

    .line 97
    .line 98
    invoke-static {p1}, Lpjh;->D(Lorn;)Z

    .line 99
    .line 100
    .line 101
    move-result p2

    .line 102
    if-nez p2, :cond_6

    .line 103
    .line 104
    invoke-static {}, Ljava/util/Collections;->emptyIterator()Ljava/util/Iterator;

    .line 105
    .line 106
    .line 107
    move-result-object p1

    .line 108
    new-instance p2, Loro;

    .line 109
    .line 110
    invoke-direct {p2, p1}, Loro;-><init>(Ljava/util/Iterator;)V

    .line 111
    .line 112
    .line 113
    move-object p1, p2

    .line 114
    goto :goto_2

    .line 115
    :cond_5
    invoke-virtual {v1}, Lreh;->J()V

    .line 116
    .line 117
    .line 118
    invoke-direct {p0, p1, p2}, Ljmo;->E(Ljava/lang/String;Lgqs;)Lorn;

    .line 119
    .line 120
    .line 121
    move-result-object p1

    .line 122
    :cond_6
    :goto_2
    invoke-virtual {p0, p3}, Ljmo;->w(Z)V

    .line 123
    .line 124
    .line 125
    iget-object p2, p0, Ljmo;->K:Ljls;

    .line 126
    .line 127
    if-eqz p2, :cond_7

    .line 128
    .line 129
    invoke-virtual {p2}, Ljls;->e()V

    .line 130
    .line 131
    .line 132
    :cond_7
    new-instance p2, Ljls;

    .line 133
    .line 134
    invoke-direct {p2}, Ljls;-><init>()V

    .line 135
    .line 136
    .line 137
    iput-object p2, p0, Ljmo;->K:Ljls;

    .line 138
    .line 139
    iget-object p3, p0, Ljmo;->E:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 140
    .line 141
    iget-object v1, p0, Ljmo;->G:Landroid/view/ViewGroup;

    .line 142
    .line 143
    new-instance v2, Ljmm;

    .line 144
    .line 145
    invoke-direct {v2, p0, v0}, Ljmm;-><init>(Ljmo;Ljmn;)V

    .line 146
    .line 147
    .line 148
    invoke-virtual {p2, p3, v1, p1, v2}, Ljls;->d(Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;Landroid/view/ViewGroup;Lorn;Ljlq;)V

    .line 149
    .line 150
    .line 151
    return-void
.end method

.method public final z(Z)V
    .locals 5

    .line 1
    invoke-virtual {p0}, Ljmo;->A()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_1

    .line 6
    .line 7
    iget v0, p0, Ljmo;->r:I

    .line 8
    .line 9
    const/4 v1, -0x1

    .line 10
    if-ne v0, v1, :cond_1

    .line 11
    .line 12
    iget-object v0, p0, Ljmo;->j:Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;

    .line 13
    .line 14
    iget v2, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 15
    .line 16
    new-array v2, v2, [I

    .line 17
    .line 18
    invoke-virtual {v0, v2}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->S([I)[I

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    invoke-static {v2}, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->Y([I)I

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    if-ne v2, v1, :cond_0

    .line 27
    .line 28
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;->X()I

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    :cond_0
    invoke-virtual {p0}, Ljmo;->A()Z

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    if-nez v0, :cond_1

    .line 37
    .line 38
    if-eq v2, v1, :cond_1

    .line 39
    .line 40
    invoke-virtual {p0, v2}, Ljmo;->d(I)Lj$/util/Optional;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    new-instance v2, Ltif;

    .line 45
    .line 46
    const/4 v3, 0x1

    .line 47
    invoke-direct {v2, p0, p1, v3}, Ltif;-><init>(Ljava/lang/Object;ZI)V

    .line 48
    .line 49
    .line 50
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 51
    .line 52
    .line 53
    move-result p0

    .line 54
    if-ne v3, p0, :cond_1

    .line 55
    .line 56
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    iget-object p1, v2, Ltif;->b:Ljava/lang/Object;

    .line 61
    .line 62
    iget-boolean v0, v2, Ltif;->a:Z

    .line 63
    .line 64
    check-cast p0, Lgqs;

    .line 65
    .line 66
    check-cast p1, Ljmo;

    .line 67
    .line 68
    iget-object v2, p1, Ljmo;->o:Lwyx;

    .line 69
    .line 70
    invoke-virtual {v2, p0}, Lwyx;->indexOf(Ljava/lang/Object;)I

    .line 71
    .line 72
    .line 73
    move-result v2

    .line 74
    if-eq v2, v1, :cond_1

    .line 75
    .line 76
    iget-object v1, p1, Ljmo;->i:Lgor;

    .line 77
    .line 78
    iget v4, v1, Lgor;->c:I

    .line 79
    .line 80
    if-eq v2, v4, :cond_1

    .line 81
    .line 82
    invoke-virtual {v1, v2}, Lgor;->e(I)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {p1, p0, v3}, Ljmo;->f(Lgqs;Z)V

    .line 86
    .line 87
    .line 88
    if-eqz v0, :cond_1

    .line 89
    .line 90
    const/4 v0, 0x5

    .line 91
    invoke-virtual {p1, p0, v2, v0}, Ljmo;->B(Lgqs;II)V

    .line 92
    .line 93
    .line 94
    :cond_1
    return-void
.end method
