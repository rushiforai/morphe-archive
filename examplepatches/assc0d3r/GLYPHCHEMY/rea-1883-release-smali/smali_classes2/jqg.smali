.class public final synthetic Ljqg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/BiConsumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ljqg;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljqg;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 13

    .line 1
    iget v0, p0, Ljqg;->$cid:I

    const-string v1, "Cannot handle clicked browse pack"

    const/4 v2, 0x7

    const-string v3, "Failed to open pack details for %s"

    const-string v4, "onClickBrowseItem"

    const/4 v5, 0x4

    const/4 v6, 0x5

    const/4 v7, -0x1

    const/4 v8, 0x2

    const/4 v9, 0x3

    const/4 v10, 0x0

    const/4 v11, 0x1

    packed-switch v0, :pswitch_data_0

    check-cast p1, Ljro;

    check-cast p2, Ljava/lang/Integer;

    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    move-result p2

    iget-object p0, p0, Ljqg;->a:Ljava/lang/Object;

    check-cast p0, Ljuf;

    iput-boolean v11, p0, Ljuf;->D:Z

    iput p2, p0, Ljuf;->s:I

    .line 2
    invoke-virtual {p1}, Ljro;->b()I

    move-result p2

    add-int/2addr p2, v7

    if-eq p2, v11, :cond_35

    goto/16 :goto_7

    .line 3
    :pswitch_0
    check-cast p1, Lhbe;

    check-cast p2, Ljava/lang/Integer;

    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    move-result p2

    iget-object p0, p0, Ljqg;->a:Ljava/lang/Object;

    check-cast p0, Ljuf;

    iput-boolean v11, p0, Ljuf;->D:Z

    iget-object v0, p0, Ljuf;->C:Lnev;

    sget-object v1, Lnev;->b:Lnev;

    if-ne v0, v1, :cond_0

    iget-object p0, p0, Ljuf;->b:Landroid/content/Context;

    iget-object p1, p1, Lhbe;->a:Landroid/net/Uri;

    .line 4
    invoke-static {p0, p1}, Lnrp;->ax(Landroid/content/Context;Landroid/net/Uri;)V

    return-void

    :cond_0
    iget v0, p0, Ljuf;->r:I

    if-eq v0, v7, :cond_2

    .line 5
    sget-object v1, Ljsq;->p:Lomh;

    .line 6
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/Boolean;

    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v1

    if-eqz v1, :cond_2

    .line 7
    invoke-virtual {p0, v0}, Ljuf;->h(I)Ljrz;

    move-result-object v1

    if-eqz v1, :cond_2

    invoke-virtual {v1}, Ljrz;->a()Ljry;

    move-result-object v2

    sget-object v3, Ljry;->f:Ljry;

    if-ne v2, v3, :cond_2

    iget-object v2, p0, Ljuf;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 8
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v0

    invoke-virtual {v2, v0}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->u(Ljava/lang/Integer;)Landroid/view/View;

    move-result-object v0

    if-eqz v0, :cond_2

    .line 9
    invoke-virtual {v1}, Ljrz;->b()Lhbk;

    move-result-object v1

    invoke-virtual {p0, v1, v11}, Ljuf;->k(Lhbk;Z)V

    .line 10
    invoke-static {v0}, Ljuf;->i(Landroid/view/View;)Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    move-result-object v0

    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->a()Lreh;

    move-result-object v0

    if-eqz v0, :cond_1

    sget-object v1, Ljvi;->b:Ljava/lang/Object;

    .line 11
    invoke-virtual {v0, v10, v1}, Lreh;->L(ILjava/lang/Object;)V

    :cond_1
    iget-object v0, p0, Ljuf;->j:Lqhw;

    sget-object v1, Lgyq;->a:Lgyq;

    new-array v2, v11, [Ljava/lang/Object;

    sget-object v3, Lgys;->b:Lgys;

    aput-object v3, v2, v10

    .line 12
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 13
    :cond_2
    invoke-virtual {p1}, Lhbe;->t()Lozf;

    move-result-object p1

    invoke-virtual {p0, p1, p2}, Ljuf;->w(Lozf;I)V

    return-void

    .line 14
    :pswitch_1
    check-cast p1, Lozf;

    check-cast p2, Ljava/lang/Integer;

    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    move-result p2

    iget-object p0, p0, Ljqg;->a:Ljava/lang/Object;

    check-cast p0, Ljuf;

    iput-boolean v11, p0, Ljuf;->D:Z

    .line 15
    invoke-static {p1}, Lhbe;->s(Lozf;)Lhbe;

    .line 16
    invoke-virtual {p0, p1, p2}, Ljuf;->w(Lozf;I)V

    return-void

    .line 17
    :pswitch_2
    check-cast p1, Ljrz;

    check-cast p2, Ljava/lang/Integer;

    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    move-result p2

    iget-object p0, p0, Ljqg;->a:Ljava/lang/Object;

    check-cast p0, Ljuf;

    iput-boolean v11, p0, Ljuf;->D:Z

    sget-object v0, Lnev;->a:Lnev;

    .line 18
    invoke-virtual {p0, v0}, Ljuf;->o(Lnev;)V

    iget-object v0, p0, Ljuf;->y:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 19
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->a()Lreh;

    move-result-object v0

    if-eqz v0, :cond_3

    iget v1, p0, Ljuf;->r:I

    if-eq v1, v7, :cond_3

    .line 20
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    invoke-virtual {v0, v1, v2}, Lreh;->M(ILjava/lang/Object;)V

    iput v7, p0, Ljuf;->r:I

    .line 21
    :cond_3
    invoke-virtual {p1}, Ljrz;->a()Ljry;

    move-result-object v1

    sget-object v2, Ljry;->e:Ljry;

    if-eq v1, v2, :cond_4

    .line 22
    invoke-virtual {p0}, Ljuf;->m()V

    .line 23
    invoke-virtual {p0}, Ljuf;->n()V

    if-eqz v0, :cond_4

    .line 24
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    invoke-virtual {v0, p2, v1}, Lreh;->M(ILjava/lang/Object;)V

    iput p2, p0, Ljuf;->r:I

    .line 25
    :cond_4
    invoke-virtual {p1}, Ljrz;->a()Ljry;

    move-result-object v0

    invoke-virtual {v0}, Ljry;->ordinal()I

    move-result v0

    if-eqz v0, :cond_9

    if-eq v0, v11, :cond_8

    if-eq v0, v8, :cond_7

    if-eq v0, v9, :cond_6

    if-eq v0, v5, :cond_5

    if-eq v0, v6, :cond_9

    goto :goto_0

    .line 26
    :cond_5
    invoke-virtual {p0}, Ljuf;->l()V

    goto :goto_0

    .line 27
    :cond_6
    sget-object v0, Ljue;->h:Ljue;

    .line 28
    invoke-virtual {p0, v0}, Ljuf;->p(Ljue;)V

    iget-object v0, p0, Ljuf;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    iget-object v1, p0, Ljuf;->p:Lhbm;

    iget-object v1, v1, Lhbm;->d:Lwyx;

    .line 29
    invoke-virtual {v1}, Lwyx;->size()I

    move-result v1

    add-int/2addr v1, v8

    .line 30
    invoke-virtual {v0, v1, v11, v9}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->z(IZI)V

    iget-object v0, p0, Ljuf;->j:Lqhw;

    .line 31
    sget-object v1, Lgyn;->n:Lgyn;

    new-array v2, v10, [Ljava/lang/Object;

    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    goto :goto_0

    :cond_7
    sget-object v0, Ljue;->d:Ljue;

    .line 32
    invoke-virtual {p0, v0}, Ljuf;->p(Ljue;)V

    iget-object v0, p0, Ljuf;->p:Lhbm;

    .line 33
    invoke-virtual {p0, v0, p2, v10, v10}, Ljuf;->s(Lhbm;IZZ)V

    iget-object v0, p0, Ljuf;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 34
    invoke-virtual {v0, v11, v11, v9}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->z(IZI)V

    goto :goto_0

    :cond_8
    sget-object v0, Ljue;->e:Ljue;

    .line 35
    invoke-virtual {p0, v0}, Ljuf;->p(Ljue;)V

    iget-object v0, p0, Ljuf;->p:Lhbm;

    .line 36
    invoke-virtual {v0}, Lhbm;->a()Lhbm;

    move-result-object v0

    iput-object v0, p0, Ljuf;->p:Lhbm;

    iget-object v0, p0, Ljuf;->p:Lhbm;

    iget-object v1, p0, Ljuf;->g:Lhba;

    .line 37
    invoke-virtual {v0, v1}, Lhbm;->r(Lhba;)Lhbm;

    move-result-object v0

    iput-object v0, p0, Ljuf;->p:Lhbm;

    iget-object v0, p0, Ljuf;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 38
    invoke-virtual {v0, v10, v11, v9}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->z(IZI)V

    iget-object v0, p0, Ljuf;->j:Lqhw;

    .line 39
    sget-object v1, Lgyn;->m:Lgyn;

    new-array v2, v10, [Ljava/lang/Object;

    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    goto :goto_0

    :cond_9
    sget-object v0, Ljue;->d:Ljue;

    .line 40
    invoke-virtual {p0, v0}, Ljuf;->p(Ljue;)V

    iget-object v0, p0, Ljuf;->p:Lhbm;

    .line 41
    invoke-virtual {p0, v0, p2, v10, v10}, Ljuf;->s(Lhbm;IZZ)V

    iget-object v0, p0, Ljuf;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 42
    invoke-virtual {v0, p2, v11, v9}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->z(IZI)V

    .line 43
    :goto_0
    invoke-virtual {p0, p1, p2, v9}, Ljuf;->u(Ljrz;II)V

    return-void

    .line 44
    :pswitch_3
    check-cast p1, Ljtv;

    check-cast p2, Ljava/lang/Integer;

    .line 45
    check-cast p1, Ljts;

    iget-object p1, p1, Ljts;->a:Lhbe;

    .line 46
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    move-result p2

    iget-object p0, p0, Ljqg;->a:Ljava/lang/Object;

    check-cast p0, Ljto;

    iput-boolean v11, p0, Ljto;->r:Z

    iget-object v0, p0, Ljto;->u:Lnev;

    sget-object v1, Lnev;->b:Lnev;

    if-ne v0, v1, :cond_a

    iget-object p0, p0, Ljto;->b:Landroid/content/Context;

    iget-object p1, p1, Lhbe;->a:Landroid/net/Uri;

    .line 47
    invoke-static {p0, p1}, Lnrp;->ax(Landroid/content/Context;Landroid/net/Uri;)V

    return-void

    .line 48
    :cond_a
    invoke-virtual {p1}, Lhbe;->t()Lozf;

    move-result-object p1

    invoke-virtual {p0, p1, p2}, Ljto;->n(Lozf;I)V

    return-void

    .line 49
    :pswitch_4
    check-cast p1, Ljtv;

    check-cast p2, Ljava/lang/Integer;

    .line 50
    check-cast p1, Ljtr;

    iget-object p1, p1, Ljtr;->a:Lozf;

    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    move-result p2

    iget-object p0, p0, Ljqg;->a:Ljava/lang/Object;

    check-cast p0, Ljto;

    iput-boolean v11, p0, Ljto;->r:Z

    .line 51
    invoke-virtual {p0, p1, p2}, Ljto;->n(Lozf;I)V

    return-void

    .line 52
    :pswitch_5
    check-cast p1, Lgoz;

    check-cast p2, Ljava/lang/Integer;

    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    move-result p1

    iget-object p0, p0, Ljqg;->a:Ljava/lang/Object;

    check-cast p0, Ljto;

    iput-boolean v11, p0, Ljto;->r:Z

    .line 53
    invoke-virtual {p0, p1}, Ljto;->d(I)Ljry;

    move-result-object p2

    .line 54
    invoke-virtual {p2}, Ljry;->ordinal()I

    move-result v0

    if-eqz v0, :cond_c

    if-eq v0, v6, :cond_b

    if-eq v0, v8, :cond_c

    if-ne v0, v9, :cond_38

    .line 55
    invoke-virtual {p0, v11}, Ljto;->p(I)V

    return-void

    .line 56
    :cond_b
    sget-object p0, Ljto;->a:Lxhg;

    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    move-result-object p0

    .line 57
    check-cast p0, Lxhd;

    const/16 p1, 0x287

    const-string p2, "StickerSimplifiedController.java"

    const-string v0, "com/google/android/apps/inputmethod/libs/search/sticker/StickerSimplifiedController"

    const-string v1, "onExpandableHeaderItemClicked"

    invoke-interface {p0, v0, v1, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object p0

    check-cast p0, Lxhd;

    const-string p1, "Featured sticker pack is not supported in the simplified sticker keyboard."

    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    return-void

    .line 58
    :cond_c
    iput p1, p0, Ljto;->i:I

    sget-object v0, Ljtn;->d:Ljtn;

    .line 59
    invoke-virtual {p0, v0}, Ljto;->i(Ljtn;)V

    iget-object v0, p0, Ljto;->v:Lgzz;

    if-eqz v0, :cond_d

    .line 60
    invoke-virtual {v0, p1}, Lgzz;->c(I)I

    move-result p1

    iget-object v0, p0, Ljto;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 61
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->ao()V

    iget-object v0, p0, Ljto;->h:Landroid/support/v7/widget/GridLayoutManager;

    .line 62
    invoke-virtual {v0, p1, v10}, Landroid/support/v7/widget/LinearLayoutManager;->ak(II)V

    :cond_d
    iget p1, p0, Ljto;->i:I

    .line 63
    invoke-virtual {p0, p2, p1, v9}, Ljto;->r(Ljry;II)V

    return-void

    .line 64
    :pswitch_6
    check-cast p1, Lhbk;

    check-cast p2, Ljava/lang/Integer;

    iget-object p0, p0, Ljqg;->a:Ljava/lang/Object;

    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/sticker/StickerPacksManagementActivity;

    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/sticker/StickerPacksManagementActivity;->q:Ljta;

    .line 65
    invoke-virtual {p0, p1, v11}, Ljta;->a(Lhbk;Z)V

    .line 66
    invoke-static {p1, v11}, Lcom/google/android/apps/inputmethod/libs/search/sticker/StickerPacksManagementActivity;->w(Lhbk;Z)V

    return-void

    .line 67
    :pswitch_7
    check-cast p1, Lhbk;

    check-cast p2, Ljava/lang/Integer;

    iget-object p0, p0, Ljqg;->a:Ljava/lang/Object;

    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/sticker/StickerPacksManagementActivity;

    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/sticker/StickerPacksManagementActivity;->q:Ljta;

    .line 68
    invoke-virtual {p0, p1, v10}, Ljta;->a(Lhbk;Z)V

    .line 69
    invoke-static {p1, v10}, Lcom/google/android/apps/inputmethod/libs/search/sticker/StickerPacksManagementActivity;->w(Lhbk;Z)V

    return-void

    .line 70
    :pswitch_8
    check-cast p1, Ljava/lang/Integer;

    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    move-result p1

    check-cast p2, Ljava/lang/Integer;

    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    move-result p2

    iget-object p0, p0, Ljqg;->a:Ljava/lang/Object;

    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/sticker/StickerPacksManagementActivity;

    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/search/sticker/StickerPacksManagementActivity;->p:Lreh;

    const-class v1, Lhbk;

    .line 71
    invoke-virtual {v0, v1, p1}, Lreh;->D(Ljava/lang/Class;I)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Lhbk;

    .line 72
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/search/sticker/StickerPacksManagementActivity;->v(I)I

    move-result v1

    .line 73
    invoke-virtual {p0, p2}, Lcom/google/android/apps/inputmethod/libs/search/sticker/StickerPacksManagementActivity;->v(I)I

    move-result v2

    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/sticker/StickerPacksManagementActivity;->q:Ljta;

    if-ne v1, v2, :cond_e

    sget-object p0, Ljta;->a:Lxhg;

    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    move-result-object p0

    .line 74
    check-cast p0, Lxhd;

    const/16 v1, 0x34

    const-string v2, "StickerPacksManagementViewModel.java"

    const-string v3, "com/google/android/apps/inputmethod/libs/search/sticker/StickerPacksManagementViewModel"

    const-string v4, "reorderFavoriteStickerPacks"

    invoke-interface {p0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object p0

    check-cast p0, Lxhd;

    const-string v1, "Reorder item has the same position"

    invoke-interface {p0, v1}, Lxhd;->t(Ljava/lang/String;)V

    goto :goto_1

    .line 75
    :cond_e
    iget-object v3, p0, Ljta;->b:Lgxz;

    .line 76
    invoke-virtual {v3}, Lcdo;->c()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Lgxy;

    if-eqz v4, :cond_11

    invoke-virtual {v4}, Lgxy;->b()I

    move-result v12

    if-ne v12, v11, :cond_11

    .line 77
    invoke-virtual {v4}, Lgxy;->d()Ljava/lang/Object;

    move-result-object v12

    check-cast v12, Lhbm;

    iget-object v12, v12, Lhbm;->d:Lwyx;

    invoke-virtual {v12}, Lwyx;->isEmpty()Z

    move-result v12

    if-nez v12, :cond_10

    .line 78
    iget-object p0, p0, Ljta;->d:Ldis;

    .line 79
    invoke-virtual {v4}, Lgxy;->d()Ljava/lang/Object;

    move-result-object v12

    check-cast v12, Lhbm;

    iget-object v12, v12, Lhbm;->d:Lwyx;

    .line 80
    invoke-virtual {p0, v12, v1, v2}, Ldis;->l(Lwyx;II)Lwyx;

    move-result-object p0

    .line 81
    invoke-virtual {v4}, Lgxy;->d()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Lhbm;

    new-instance v2, Lhbl;

    invoke-direct {v2, v1}, Lhbl;-><init>(Lhbm;)V

    invoke-virtual {v2, p0}, Lhbl;->d(Ljava/util/List;)V

    invoke-virtual {v2}, Lhbl;->a()Lhbm;

    move-result-object p0

    .line 82
    invoke-static {p0}, Lgqi;->K(Ljava/lang/Object;)Lgxy;

    move-result-object p0

    .line 83
    invoke-virtual {v3, p0}, Lgxz;->o(Lgxy;)V

    .line 84
    :goto_1
    invoke-static {}, Lqht;->b()Lqhw;

    move-result-object p0

    sget-object v1, Lgyn;->i:Lgyn;

    .line 85
    sget-object v2, Lxqp;->a:Lxqp;

    .line 86
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    move-result-object v2

    .line 87
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v3, v2, Laawz;->b:Laaxe;

    check-cast v3, Lxqp;

    iput v9, v3, Lxqp;->c:I

    iget v4, v3, Lxqp;->b:I

    or-int/2addr v4, v11

    iput v4, v3, Lxqp;->b:I

    sget-object v3, Lxqo;->v:Lxqo;

    .line 88
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v4, v2, Laawz;->b:Laaxe;

    check-cast v4, Lxqp;

    iget v3, v3, Lxqo;->w:I

    iput v3, v4, Lxqp;->d:I

    iget v3, v4, Lxqp;->b:I

    or-int/2addr v3, v8

    iput v3, v4, Lxqp;->b:I

    .line 89
    sget-object v3, Lxqt;->a:Lxqt;

    .line 90
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    move-result-object v3

    if-gt p1, p2, :cond_f

    move v5, v6

    .line 91
    :cond_f
    invoke-virtual {v3}, Laawz;->O()V

    iget-object p1, v3, Laawz;->b:Laaxe;

    check-cast p1, Lxqt;

    add-int/2addr v5, v7

    iput v5, p1, Lxqt;->d:I

    iget p2, p1, Lxqt;->b:I

    or-int/2addr p2, v8

    iput p2, p1, Lxqt;->b:I

    iget-object p1, v0, Lhbk;->b:Ljava/lang/String;

    .line 92
    invoke-virtual {v3}, Laawz;->O()V

    iget-object p2, v3, Laawz;->b:Laaxe;

    check-cast p2, Lxqt;

    .line 93
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v0, p2, Lxqt;->b:I

    or-int/2addr v0, v11

    iput v0, p2, Lxqt;->b:I

    iput-object p1, p2, Lxqt;->c:Ljava/lang/String;

    .line 94
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    move-result-object p1

    check-cast p1, Lxqt;

    .line 95
    invoke-virtual {v2}, Laawz;->O()V

    iget-object p2, v2, Laawz;->b:Laaxe;

    check-cast p2, Lxqp;

    .line 96
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p2, Lxqp;->k:Lxqt;

    iget p1, p2, Lxqp;->b:I

    or-int/lit16 p1, p1, 0x200

    iput p1, p2, Lxqp;->b:I

    .line 97
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    move-result-object p1

    new-array p2, v11, [Ljava/lang/Object;

    aput-object p1, p2, v10

    .line 98
    invoke-interface {p0, v1, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    return-void

    .line 99
    :cond_10
    new-instance p0, Ljava/lang/IllegalStateException;

    const-string p1, "Favorite sticker packs is empty"

    .line 100
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw p0

    .line 101
    :cond_11
    new-instance p0, Ljava/lang/IllegalStateException;

    const-string p1, "Fail to fetch sticker packs."

    .line 102
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw p0

    .line 103
    :pswitch_9
    check-cast p1, Ljava/lang/Integer;

    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    move-result p1

    check-cast p2, Ljava/lang/Integer;

    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    move-result p2

    iget-object p0, p0, Ljqg;->a:Ljava/lang/Object;

    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/sticker/StickerFavoritePacksReorderActivity;

    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/search/sticker/StickerFavoritePacksReorderActivity;->p:Lreh;

    const-class v1, Lhbk;

    .line 104
    invoke-virtual {v0, v1, p1}, Lreh;->D(Ljava/lang/Class;I)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Lhbk;

    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/sticker/StickerFavoritePacksReorderActivity;->q:Ljrs;

    iget-object v1, p0, Ljrs;->a:Lgxz;

    .line 105
    invoke-virtual {v1}, Lcdo;->c()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lgxy;

    if-eqz v2, :cond_13

    invoke-virtual {v2}, Lgxy;->b()I

    move-result v3

    if-ne v3, v11, :cond_13

    .line 106
    iget-object p0, p0, Ljrs;->c:Ldis;

    .line 107
    invoke-virtual {v2}, Lgxy;->d()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lwyx;

    invoke-virtual {p0, v2, p1, p2}, Ldis;->l(Lwyx;II)Lwyx;

    move-result-object p0

    .line 108
    invoke-static {p0}, Lgqi;->K(Ljava/lang/Object;)Lgxy;

    move-result-object p0

    .line 109
    invoke-virtual {v1, p0}, Lgxz;->o(Lgxy;)V

    .line 110
    invoke-static {}, Lqht;->b()Lqhw;

    move-result-object p0

    sget-object v1, Lgyn;->i:Lgyn;

    .line 111
    sget-object v2, Lxqp;->a:Lxqp;

    .line 112
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    move-result-object v2

    .line 113
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v3, v2, Laawz;->b:Laaxe;

    check-cast v3, Lxqp;

    iput v9, v3, Lxqp;->c:I

    iget v4, v3, Lxqp;->b:I

    or-int/2addr v4, v11

    iput v4, v3, Lxqp;->b:I

    sget-object v3, Lxqo;->h:Lxqo;

    .line 114
    invoke-virtual {v2}, Laawz;->O()V

    iget-object v4, v2, Laawz;->b:Laaxe;

    check-cast v4, Lxqp;

    iget v3, v3, Lxqo;->w:I

    iput v3, v4, Lxqp;->d:I

    iget v3, v4, Lxqp;->b:I

    or-int/2addr v3, v8

    iput v3, v4, Lxqp;->b:I

    .line 115
    sget-object v3, Lxqt;->a:Lxqt;

    .line 116
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    move-result-object v3

    if-gt p1, p2, :cond_12

    move v5, v6

    .line 117
    :cond_12
    invoke-virtual {v3}, Laawz;->O()V

    iget-object p1, v3, Laawz;->b:Laaxe;

    check-cast p1, Lxqt;

    add-int/2addr v5, v7

    iput v5, p1, Lxqt;->d:I

    iget p2, p1, Lxqt;->b:I

    or-int/2addr p2, v8

    iput p2, p1, Lxqt;->b:I

    iget-object p1, v0, Lhbk;->b:Ljava/lang/String;

    .line 118
    invoke-virtual {v3}, Laawz;->O()V

    iget-object p2, v3, Laawz;->b:Laaxe;

    check-cast p2, Lxqt;

    .line 119
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v0, p2, Lxqt;->b:I

    or-int/2addr v0, v11

    iput v0, p2, Lxqt;->b:I

    iput-object p1, p2, Lxqt;->c:Ljava/lang/String;

    .line 120
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    move-result-object p1

    check-cast p1, Lxqt;

    .line 121
    invoke-virtual {v2}, Laawz;->O()V

    iget-object p2, v2, Laawz;->b:Laaxe;

    check-cast p2, Lxqp;

    .line 122
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p2, Lxqp;->k:Lxqt;

    iget p1, p2, Lxqp;->b:I

    or-int/lit16 p1, p1, 0x200

    iput p1, p2, Lxqp;->b:I

    .line 123
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    move-result-object p1

    new-array p2, v11, [Ljava/lang/Object;

    aput-object p1, p2, v10

    .line 124
    invoke-interface {p0, v1, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    return-void

    .line 125
    :cond_13
    new-instance p0, Ljava/lang/IllegalStateException;

    const-string p1, "Fail to fetch favorite pack list."

    .line 126
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw p0

    .line 127
    :pswitch_a
    check-cast p1, Ljrz;

    check-cast p2, Ljava/lang/Integer;

    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    move-result p2

    iget-object p0, p0, Ljqg;->a:Ljava/lang/Object;

    check-cast p0, Ljso;

    iput-boolean v11, p0, Ljso;->w:Z

    .line 128
    invoke-virtual {p1}, Ljrz;->a()Ljry;

    move-result-object v0

    sget-object v1, Ljry;->e:Ljry;

    if-eq v0, v1, :cond_14

    .line 129
    invoke-virtual {p0}, Ljso;->h()V

    .line 130
    :cond_14
    invoke-virtual {p1}, Ljrz;->a()Ljry;

    move-result-object v0

    invoke-virtual {v0}, Ljry;->ordinal()I

    move-result v0

    if-eqz v0, :cond_19

    if-eq v0, v11, :cond_18

    if-eq v0, v8, :cond_17

    const/4 v1, 0x0

    if-eq v0, v9, :cond_16

    if-eq v0, v5, :cond_15

    if-eq v0, v6, :cond_19

    goto/16 :goto_2

    :cond_15
    sget-object v5, Lojw;->c:Lojw;

    iget-object v7, p0, Ljso;->t:Ljava/lang/String;

    const-class v3, Lcom/google/android/apps/inputmethod/libs/expression/extension/IStickerExtension;

    const-string v6, "query"

    const-string v4, "activation_source"

    .line 131
    const-string v2, "extension_interface"

    invoke-static/range {v2 .. v7}, Lwze;->m(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    move-result-object v0

    iget-object v2, p0, Ljso;->l:Lpnq;

    .line 132
    new-instance v3, Lqey;

    const/16 v4, -0x274b

    const v5, 0x7fffffff

    .line 133
    invoke-direct {v3, v4, v1, v0, v5}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 134
    invoke-static {v3}, Lojj;->d(Lqey;)Lojj;

    move-result-object v0

    .line 135
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v3

    iput-wide v3, v0, Lojj;->j:J

    .line 136
    invoke-interface {v2, v0}, Lpnq;->O(Lojj;)V

    goto :goto_2

    .line 137
    :cond_16
    iget-object v0, p0, Ljso;->b:Landroid/content/Context;

    iget-object v2, p0, Ljso;->f:Lgzw;

    .line 138
    invoke-interface {v2}, Lgzw;->k()Landroid/view/inputmethod/EditorInfo;

    move-result-object v2

    sget v3, Lcom/google/android/apps/inputmethod/libs/search/sticker/StickerFavoritePacksReorderActivity;->r:I

    const-class v3, Lcom/google/android/apps/inputmethod/libs/search/sticker/StickerFavoritePacksReorderActivity;

    new-instance v4, Landroid/content/Intent;

    .line 139
    invoke-direct {v4, v0, v3}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    const-string v3, "EDITOR_INFO_EXTRA"

    .line 140
    invoke-virtual {v4, v3, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Landroid/os/Parcelable;)Landroid/content/Intent;

    const v2, 0x808000

    .line 141
    invoke-virtual {v4, v2}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 142
    invoke-static {v0, v4, v1}, Lpmv;->a(Landroid/content/Context;Landroid/content/Intent;Landroid/os/Bundle;)Z

    iget-object v0, p0, Ljso;->k:Lqhw;

    .line 143
    sget-object v1, Lgyn;->n:Lgyn;

    new-array v2, v10, [Ljava/lang/Object;

    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    goto :goto_2

    :cond_17
    sget-object v0, Ljsn;->d:Ljsn;

    .line 144
    invoke-virtual {p0, v0}, Ljso;->i(Ljsn;)V

    iget-object v0, p0, Ljso;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 145
    sget-object v1, Ljrx;->a:Lxhg;

    .line 146
    invoke-virtual {v0, v11, v11, v9}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->z(IZI)V

    goto :goto_2

    :cond_18
    sget-object v0, Ljsn;->e:Ljsn;

    .line 147
    invoke-virtual {p0, v0}, Ljso;->i(Ljsn;)V

    iget-object v0, p0, Ljso;->q:Lhbm;

    .line 148
    invoke-virtual {v0}, Lhbm;->a()Lhbm;

    move-result-object v0

    iput-object v0, p0, Ljso;->q:Lhbm;

    iget-object v0, p0, Ljso;->q:Lhbm;

    iget-object v1, p0, Ljso;->h:Lhba;

    .line 149
    invoke-virtual {v0, v1}, Lhbm;->r(Lhba;)Lhbm;

    move-result-object v0

    iput-object v0, p0, Ljso;->q:Lhbm;

    iget-object v0, p0, Ljso;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 150
    sget-object v1, Ljrx;->a:Lxhg;

    .line 151
    invoke-virtual {v0, v10, v11, v9}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->z(IZI)V

    iget-object v0, p0, Ljso;->k:Lqhw;

    .line 152
    sget-object v1, Lgyn;->m:Lgyn;

    new-array v2, v10, [Ljava/lang/Object;

    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    goto :goto_2

    :cond_19
    sget-object v0, Ljsn;->d:Ljsn;

    .line 153
    invoke-virtual {p0, v0}, Ljso;->i(Ljsn;)V

    iget-object v0, p0, Ljso;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 154
    sget-object v1, Ljrx;->a:Lxhg;

    add-int/lit8 v1, p2, -0x1

    .line 155
    invoke-virtual {v0, v1, v11, v9}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->z(IZI)V

    .line 156
    :goto_2
    invoke-virtual {p0, p1, p2, v9}, Ljso;->m(Ljrz;II)V

    return-void

    .line 157
    :pswitch_b
    check-cast p1, Ljsw;

    check-cast p2, Ljava/lang/Boolean;

    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    move-result p2

    iget-object p0, p0, Ljqg;->a:Ljava/lang/Object;

    move-object v0, p0

    check-cast v0, Ljso;

    iput-boolean v11, v0, Ljso;->w:Z

    .line 158
    invoke-virtual {p1}, Ljsw;->e()Lhbk;

    move-result-object v1

    .line 159
    invoke-virtual {p1}, Ljsw;->b()Ljsv;

    move-result-object p1

    invoke-virtual {p1}, Ljsv;->ordinal()I

    move-result p1

    if-eqz p1, :cond_1c

    if-ne p1, v11, :cond_38

    if-eqz p2, :cond_1a

    .line 160
    iget-object p1, v0, Ljso;->b:Landroid/content/Context;

    const v2, 0x7f1403c2

    .line 161
    invoke-virtual {p1, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    move-result-object p1

    goto :goto_3

    .line 162
    :cond_1a
    iget-object p1, v0, Ljso;->b:Landroid/content/Context;

    const v2, 0x7f1403c4

    .line 163
    invoke-virtual {p1, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    move-result-object p1

    .line 164
    :goto_3
    invoke-static {}, Loyz;->a()Loyq;

    move-result-object v2

    sget-object v3, Loyw;->a:Loyw;

    iput-object v3, v2, Loyq;->a:Loyw;

    new-instance v3, Ljsi;

    invoke-direct {v3, p0, p1, v10}, Ljsi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    iput-object v3, v2, Loyq;->c:Loyy;

    const-string v3, "FEATURE_PACK_ACTION_TOOLTIP_ID"

    .line 165
    invoke-virtual {v2, v3}, Loyq;->s(Ljava/lang/String;)V

    iget-object v3, v0, Ljso;->d:Landroid/view/View;

    iput-object v3, v2, Loyq;->d:Landroid/view/View;

    const v3, 0x7f0e0122

    .line 166
    invoke-virtual {v2, v3}, Loyq;->A(I)V

    .line 167
    invoke-virtual {v2, p1}, Loyq;->h(Ljava/lang/CharSequence;)V

    new-instance p1, Ljsj;

    invoke-direct {p1, p0, v10}, Ljsj;-><init>(Ljava/lang/Object;I)V

    iput-object p1, v2, Loyq;->e:Loyv;

    sget-object p0, Loyx;->b:Loyx;

    iput-object p0, v2, Loyq;->h:Loyx;

    .line 168
    sget-object p0, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 169
    invoke-virtual {v2, p0}, Loyq;->v(Lj$/time/Duration;)V

    const-wide/16 p0, 0xdac

    .line 170
    invoke-static {p0, p1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    move-result-object p0

    .line 171
    invoke-virtual {v2, p0}, Loyq;->p(Lj$/time/Duration;)V

    .line 172
    invoke-virtual {v2}, Loyq;->a()Loyz;

    move-result-object p0

    .line 173
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 174
    invoke-virtual {v0, v1, p2}, Ljso;->g(Lhbk;Z)V

    iget-object p0, v0, Ljso;->k:Lqhw;

    sget-object p1, Lgyq;->a:Lgyq;

    if-eqz p2, :cond_1b

    sget-object p2, Lgys;->a:Lgys;

    goto :goto_4

    .line 175
    :cond_1b
    sget-object p2, Lgys;->c:Lgys;

    .line 176
    :goto_4
    new-array v0, v11, [Ljava/lang/Object;

    aput-object p2, v0, v10

    .line 177
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    return-void

    .line 178
    :cond_1c
    iget-object p0, v0, Ljso;->q:Lhbm;

    iget-object p0, p0, Lhbm;->e:Lwrk;

    .line 179
    invoke-virtual {p0}, Lwrk;->f()Z

    move-result p0

    if-eqz p0, :cond_1d

    iget-object p0, v1, Lhbk;->b:Ljava/lang/String;

    iget-object p1, v0, Ljso;->q:Lhbm;

    iget-object p1, p1, Lhbm;->e:Lwrk;

    .line 180
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    move-result-object p1

    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p0

    if-eqz p0, :cond_1d

    iget-object p0, v0, Ljso;->k:Lqhw;

    sget-object p1, Lgyq;->a:Lgyq;

    new-array p2, v11, [Ljava/lang/Object;

    sget-object v2, Lgys;->d:Lgys;

    aput-object v2, p2, v10

    .line 181
    invoke-interface {p0, p1, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    :cond_1d
    iget-object p0, v0, Ljso;->y:Ldis;

    .line 182
    invoke-virtual {p0, v1, v10}, Ldis;->m(Lhbk;Z)V

    iget-object p1, v0, Ljso;->q:Lhbm;

    iget-object p2, p1, Lhbm;->b:Lwyx;

    iget-object p1, p1, Lhbm;->e:Lwrk;

    .line 183
    invoke-virtual {p1}, Lwrk;->f()Z

    move-result p1

    if-eqz p1, :cond_1e

    iget-object p1, v1, Lhbk;->b:Ljava/lang/String;

    iget-object v1, v0, Ljso;->q:Lhbm;

    iget-object v1, v1, Lhbm;->e:Lwrk;

    .line 184
    invoke-virtual {v1}, Lwrk;->b()Ljava/lang/Object;

    move-result-object v1

    invoke-virtual {p1, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_1e

    iget-object v1, v0, Ljso;->m:Ljrt;

    .line 185
    invoke-virtual {v1, p1}, Ljrt;->c(Ljava/lang/String;)V

    :cond_1e
    iget-object p1, v0, Ljso;->q:Lhbm;

    new-instance v1, Lhbl;

    invoke-direct {v1, p1}, Lhbl;-><init>(Lhbm;)V

    .line 186
    invoke-virtual {v1, p2, p0}, Lhbl;->i(Ljava/util/List;Ldis;)V

    invoke-virtual {v1}, Lhbl;->a()Lhbm;

    move-result-object p0

    iput-object p0, v0, Ljso;->q:Lhbm;

    iget-object p0, v0, Ljso;->o:Ljsn;

    sget-object p1, Ljsn;->d:Ljsn;

    if-ne p0, p1, :cond_20

    .line 187
    iget-object p0, v0, Ljso;->g:Ljrx;

    .line 188
    invoke-virtual {p0}, Ljrx;->f()I

    move-result p1

    .line 189
    invoke-virtual {p0}, Ljrx;->e()I

    move-result p2

    if-gt p2, v8, :cond_1f

    sget-object p1, Ljsn;->e:Ljsn;

    .line 190
    invoke-virtual {v0, p1}, Ljso;->i(Ljsn;)V

    iget-object p1, v0, Ljso;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 191
    invoke-virtual {p1, v10, v11, v8}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->z(IZI)V

    .line 192
    invoke-virtual {p0, v11}, Ljrx;->h(I)Ljrz;

    move-result-object p0

    .line 193
    invoke-virtual {v0, p0, v11, v8}, Ljso;->m(Ljrz;II)V

    return-void

    :cond_1f
    iget-object p2, v0, Ljso;->e:Ljwy;

    .line 194
    invoke-virtual {p2}, Lcqb;->k()V

    iget-object p2, v0, Ljso;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    add-int/lit8 v1, p1, -0x1

    .line 195
    invoke-virtual {p2, v1, v10, v8}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->z(IZI)V

    .line 196
    invoke-virtual {p0, p1}, Ljrx;->h(I)Ljrz;

    move-result-object p0

    .line 197
    invoke-virtual {v0, p0, p1, v8}, Ljso;->m(Ljrz;II)V

    return-void

    .line 198
    :cond_20
    new-instance p0, Ljava/lang/IllegalStateException;

    const-string p1, "remove pack clicked from outside my packs"

    .line 199
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw p0

    .line 200
    :pswitch_c
    check-cast p1, Ljro;

    check-cast p2, Ljava/lang/Boolean;

    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    move-result p2

    iget-object p0, p0, Ljqg;->a:Ljava/lang/Object;

    check-cast p0, Ljso;

    iput-boolean v11, p0, Ljso;->w:Z

    .line 201
    invoke-virtual {p1}, Ljro;->b()I

    move-result v0

    if-ne v0, v8, :cond_21

    if-eqz p2, :cond_21

    iget-object v0, p0, Ljso;->k:Lqhw;

    sget-object v1, Lgyq;->a:Lgyq;

    new-array v2, v11, [Ljava/lang/Object;

    sget-object v3, Lgys;->h:Lgys;

    aput-object v3, v2, v10

    .line 202
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    :cond_21
    iget-object v0, p0, Ljso;->y:Ldis;

    .line 203
    invoke-virtual {p1}, Ljro;->d()Lhbk;

    move-result-object v1

    invoke-virtual {v0, v1, p2}, Ldis;->m(Lhbk;Z)V

    iget-object v1, p0, Ljso;->k:Lqhw;

    .line 204
    sget-object v2, Lgyn;->i:Lgyn;

    .line 205
    sget-object v3, Lxqp;->a:Lxqp;

    .line 206
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    move-result-object v3

    .line 207
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v4, v3, Laawz;->b:Laaxe;

    check-cast v4, Lxqp;

    iput v9, v4, Lxqp;->c:I

    iget v5, v4, Lxqp;->b:I

    or-int/2addr v5, v11

    iput v5, v4, Lxqp;->b:I

    sget-object v4, Lxqo;->b:Lxqo;

    .line 208
    invoke-virtual {v3}, Laawz;->O()V

    iget-object v5, v3, Laawz;->b:Laaxe;

    check-cast v5, Lxqp;

    iget v4, v4, Lxqo;->w:I

    iput v4, v5, Lxqp;->d:I

    iget v4, v5, Lxqp;->b:I

    or-int/2addr v4, v8

    iput v4, v5, Lxqp;->b:I

    .line 209
    sget-object v4, Lxqt;->a:Lxqt;

    .line 210
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    move-result-object v4

    if-ne v11, p2, :cond_22

    move v9, v8

    .line 211
    :cond_22
    invoke-virtual {v4}, Laawz;->O()V

    iget-object p2, v4, Laawz;->b:Laaxe;

    check-cast p2, Lxqt;

    add-int/2addr v9, v7

    iput v9, p2, Lxqt;->d:I

    iget v5, p2, Lxqt;->b:I

    or-int/2addr v5, v8

    iput v5, p2, Lxqt;->b:I

    .line 212
    invoke-virtual {p1}, Ljro;->d()Lhbk;

    move-result-object p1

    iget-object p1, p1, Lhbk;->b:Ljava/lang/String;

    .line 213
    invoke-virtual {v4}, Laawz;->O()V

    iget-object p2, v4, Laawz;->b:Laaxe;

    check-cast p2, Lxqt;

    .line 214
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v5, p2, Lxqt;->b:I

    or-int/2addr v5, v11

    iput v5, p2, Lxqt;->b:I

    iput-object p1, p2, Lxqt;->c:Ljava/lang/String;

    .line 215
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    move-result-object p1

    check-cast p1, Lxqt;

    .line 216
    invoke-virtual {v3}, Laawz;->O()V

    iget-object p2, v3, Laawz;->b:Laaxe;

    check-cast p2, Lxqp;

    .line 217
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p2, Lxqp;->k:Lxqt;

    iget p1, p2, Lxqp;->b:I

    or-int/lit16 p1, p1, 0x200

    iput p1, p2, Lxqp;->b:I

    .line 218
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    move-result-object p1

    new-array p2, v11, [Ljava/lang/Object;

    aput-object p1, p2, v10

    .line 219
    invoke-interface {v1, v2, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    iget-object p1, p0, Ljso;->q:Lhbm;

    .line 220
    invoke-virtual {p1, v0}, Lhbm;->t(Ldis;)Lhbm;

    move-result-object p1

    iput-object p1, p0, Ljso;->q:Lhbm;

    iget-object p1, p0, Ljso;->g:Ljrx;

    iget-object p2, p0, Ljso;->q:Lhbm;

    .line 221
    invoke-virtual {p1, p2, v11}, Ljrx;->ac(Lhbm;I)V

    iput-boolean v11, p0, Ljso;->v:Z

    return-void

    .line 222
    :pswitch_d
    check-cast p1, Ljro;

    check-cast p2, Ljava/lang/Integer;

    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    move-result p2

    iget-object p0, p0, Ljqg;->a:Ljava/lang/Object;

    move-object v0, p0

    check-cast v0, Ljso;

    iput-boolean v11, v0, Ljso;->w:Z

    iput p2, v0, Ljso;->s:I

    .line 223
    invoke-virtual {p1}, Ljro;->b()I

    move-result p2

    add-int/2addr p2, v7

    if-ne p2, v11, :cond_23

    .line 224
    iget-object p2, v0, Ljso;->k:Lqhw;

    sget-object v5, Lgyq;->a:Lgyq;

    new-array v8, v11, [Ljava/lang/Object;

    sget-object v12, Lgys;->g:Lgys;

    aput-object v12, v8, v10

    .line 225
    invoke-interface {p2, v5, v8}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 226
    :cond_23
    invoke-virtual {p1}, Ljro;->d()Lhbk;

    move-result-object p1

    iget-object p2, v0, Ljso;->q:Lhbm;

    iget-object p2, p2, Lhbm;->c:Lwyx;

    .line 227
    invoke-virtual {p2, p1}, Lwyx;->indexOf(Ljava/lang/Object;)I

    move-result p2

    if-ne p2, v7, :cond_25

    sget-object p0, Ljso;->a:Lxhg;

    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    move-result-object p0

    .line 228
    check-cast p0, Lxhd;

    const/16 p2, 0x323

    const-string v2, "PagerController.java"

    const-string v5, "com/google/android/apps/inputmethod/libs/search/sticker/PagerController"

    invoke-interface {p0, v5, v4, p2, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object p0

    check-cast p0, Lxhd;

    iget-object p2, p1, Lhbk;->b:Ljava/lang/String;

    invoke-interface {p0, v3, p2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    iget-object p0, v0, Ljso;->q:Lhbm;

    iget-object p0, p0, Lhbm;->d:Lwyx;

    .line 229
    invoke-virtual {p0, p1}, Lwyx;->indexOf(Ljava/lang/Object;)I

    move-result p0

    if-eq p0, v7, :cond_24

    .line 230
    iget-object p1, v0, Ljso;->q:Lhbm;

    add-int/2addr p0, v9

    .line 231
    invoke-virtual {v0, p1, p0, v10}, Ljso;->l(Lhbm;IZ)V

    return-void

    .line 232
    :cond_24
    invoke-virtual {v1, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    new-instance p1, Ljava/lang/IllegalStateException;

    .line 233
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw p1

    .line 234
    :cond_25
    iget-object v1, v0, Ljso;->g:Ljrx;

    iget-object v3, v0, Ljso;->y:Ldis;

    new-instance v4, Ljqg;

    invoke-direct {v4, p0, v9}, Ljqg;-><init>(Ljava/lang/Object;I)V

    new-instance v5, Ljnk;

    invoke-direct {v5, p0, v6}, Ljnk;-><init>(Ljava/lang/Object;I)V

    .line 235
    invoke-virtual {v1, v11}, Ljrx;->ad(I)V

    .line 236
    invoke-virtual {v1, v10}, Ljrx;->ae(I)V

    iget-object p0, v1, Ljrx;->e:Lgrm;

    iget-object v6, p0, Lgrm;->b:Lgru;

    sget-object v8, Ljrx;->d:Lgru;

    .line 237
    invoke-virtual {v6, v8}, Lgru;->r(Ljava/lang/Object;)Z

    move-result v6

    if-nez v6, :cond_27

    .line 238
    invoke-virtual {p0, v8}, Lgrm;->h(Lgru;)V

    iget-object v6, v1, Ljrx;->m:Landroid/view/View;

    new-instance v8, Ljse;

    .line 239
    invoke-direct {v8, v6, v3}, Ljse;-><init>(Landroid/view/View;Ldis;)V

    iget-object v3, v1, Ljrx;->j:Landroid/widget/ViewSwitcher;

    iget-object v10, v8, Ljse;->a:Landroid/widget/TextView;

    .line 240
    invoke-static {v3}, Ljvi;->a(Landroid/view/View;)I

    move-result v3

    .line 241
    invoke-virtual {v10, v3}, Landroid/widget/TextView;->setTextDirection(I)V

    iget-object v12, p1, Lhbk;->d:Ljava/lang/String;

    .line 242
    invoke-virtual {v10, v12}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    iget-object v10, v8, Ljse;->b:Landroid/widget/TextView;

    .line 243
    invoke-virtual {v10, v3}, Landroid/widget/TextView;->setTextDirection(I)V

    iget-object v3, p1, Lhbk;->f:Ljava/lang/String;

    .line 244
    invoke-virtual {v10, v3}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    iget-object v3, v8, Ljse;->c:Ldis;

    .line 245
    invoke-virtual {v3, p1}, Ldis;->n(Lhbk;)Z

    move-result v3

    invoke-virtual {v8, p1, v3, v4}, Ljse;->a(Ljava/lang/Object;ZLjava/util/function/BiConsumer;)V

    const p1, 0x7f0b28f9

    .line 246
    invoke-virtual {v6, p1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object p1

    if-eqz p1, :cond_26

    new-instance v3, Ljoe;

    invoke-direct {v3, v5, v2}, Ljoe;-><init>(Ljava/lang/Object;I)V

    .line 247
    invoke-virtual {p1, v3}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 248
    :cond_26
    invoke-static {}, Lgrn;->a()Lrqd;

    move-result-object p1

    invoke-virtual {p1}, Lrqd;->g()Lgrn;

    move-result-object p1

    invoke-virtual {p0, p1}, Lgrm;->k(Lgrn;)V

    :cond_27
    iget-object p0, v1, Ljrx;->i:Lreh;

    .line 249
    invoke-virtual {p0}, Lreh;->J()V

    iput v7, v1, Ljrx;->p:I

    sget-object p0, Ljte;->b:Ljava/lang/Runnable;

    iput-object p0, v1, Ljrx;->o:Ljava/lang/Runnable;

    sget-object p0, Ljsn;->f:Ljsn;

    .line 250
    invoke-virtual {v0, p0}, Ljso;->i(Ljsn;)V

    iget-object p0, v0, Ljso;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 251
    invoke-virtual {p0, p2, v11, v9}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->z(IZI)V

    .line 252
    invoke-virtual {v0, p2, v9}, Ljso;->n(II)V

    return-void

    .line 253
    :pswitch_e
    check-cast p1, Lhbe;

    check-cast p2, Ljava/lang/Integer;

    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    move-result p2

    iget-object p0, p0, Ljqg;->a:Ljava/lang/Object;

    check-cast p0, Ljso;

    iput-boolean v11, p0, Ljso;->w:Z

    iget-object v0, p0, Ljso;->n:Lnev;

    sget-object v1, Lnev;->b:Lnev;

    if-ne v0, v1, :cond_28

    iget-object p0, p0, Ljso;->b:Landroid/content/Context;

    iget-object p1, p1, Lhbe;->a:Landroid/net/Uri;

    .line 254
    invoke-static {p0, p1}, Lnrp;->ax(Landroid/content/Context;Landroid/net/Uri;)V

    return-void

    :cond_28
    iget-object v0, p0, Ljso;->g:Ljrx;

    iget v1, v0, Ljrx;->p:I

    if-eq v1, v7, :cond_2a

    .line 255
    sget-object v2, Ljsq;->p:Lomh;

    .line 256
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/lang/Boolean;

    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v2

    if-eqz v2, :cond_2a

    .line 257
    invoke-virtual {v0, v1}, Ljrx;->h(I)Ljrz;

    move-result-object v0

    .line 258
    invoke-virtual {v0}, Ljrz;->a()Ljry;

    move-result-object v2

    sget-object v3, Ljry;->f:Ljry;

    if-ne v2, v3, :cond_2a

    iget-object v2, p0, Ljso;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    add-int/2addr v1, v7

    .line 259
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v1

    .line 260
    invoke-virtual {v2, v1}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->u(Ljava/lang/Integer;)Landroid/view/View;

    move-result-object v1

    if-eqz v1, :cond_2a

    .line 261
    invoke-virtual {v0}, Ljrz;->b()Lhbk;

    move-result-object v0

    invoke-virtual {p0, v0, v11}, Ljso;->g(Lhbk;Z)V

    .line 262
    invoke-static {v1}, Ljso;->e(Landroid/view/View;)Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    move-result-object v0

    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->a()Lreh;

    move-result-object v0

    if-eqz v0, :cond_29

    sget-object v1, Ljvi;->b:Ljava/lang/Object;

    .line 263
    invoke-virtual {v0, v10, v1}, Lreh;->L(ILjava/lang/Object;)V

    :cond_29
    iget-object v0, p0, Ljso;->k:Lqhw;

    sget-object v1, Lgyq;->a:Lgyq;

    new-array v2, v11, [Ljava/lang/Object;

    sget-object v3, Lgys;->b:Lgys;

    aput-object v3, v2, v10

    .line 264
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 265
    :cond_2a
    invoke-virtual {p1}, Lhbe;->t()Lozf;

    move-result-object p1

    invoke-virtual {p0, p1, p2}, Ljso;->o(Lozf;I)V

    return-void

    .line 266
    :pswitch_f
    check-cast p1, Lozf;

    check-cast p2, Ljava/lang/Integer;

    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    move-result p2

    iget-object p0, p0, Ljqg;->a:Ljava/lang/Object;

    check-cast p0, Ljso;

    iput-boolean v11, p0, Ljso;->w:Z

    .line 267
    invoke-static {p1}, Lhbe;->s(Lozf;)Lhbe;

    .line 268
    invoke-virtual {p0, p1, p2}, Ljso;->o(Lozf;I)V

    return-void

    .line 269
    :pswitch_10
    check-cast p1, Lhbk;

    check-cast p2, Ljava/lang/Boolean;

    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    move-result p2

    iget-object p0, p0, Ljqg;->a:Ljava/lang/Object;

    check-cast p0, Ljso;

    iput-boolean v11, p0, Ljso;->w:Z

    iget-object v0, p0, Ljso;->y:Ldis;

    .line 270
    invoke-virtual {v0, p1, p2}, Ldis;->m(Lhbk;Z)V

    .line 271
    sget-object v0, Lgyn;->i:Lgyn;

    .line 272
    sget-object v1, Lxqp;->a:Lxqp;

    .line 273
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    move-result-object v1

    .line 274
    invoke-virtual {v1}, Laawz;->O()V

    iget-object v2, v1, Laawz;->b:Laaxe;

    check-cast v2, Lxqp;

    iput v9, v2, Lxqp;->c:I

    iget v3, v2, Lxqp;->b:I

    or-int/2addr v3, v11

    iput v3, v2, Lxqp;->b:I

    sget-object v2, Lxqo;->f:Lxqo;

    .line 275
    invoke-virtual {v1}, Laawz;->O()V

    iget-object v3, v1, Laawz;->b:Laaxe;

    check-cast v3, Lxqp;

    iget v2, v2, Lxqo;->w:I

    iput v2, v3, Lxqp;->d:I

    iget v2, v3, Lxqp;->b:I

    or-int/2addr v2, v8

    iput v2, v3, Lxqp;->b:I

    .line 276
    sget-object v2, Lxqt;->a:Lxqt;

    .line 277
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    move-result-object v2

    if-ne v11, p2, :cond_2b

    move v9, v8

    .line 278
    :cond_2b
    invoke-virtual {v2}, Laawz;->O()V

    iget-object p2, v2, Laawz;->b:Laaxe;

    check-cast p2, Lxqt;

    add-int/2addr v9, v7

    iput v9, p2, Lxqt;->d:I

    iget v3, p2, Lxqt;->b:I

    or-int/2addr v3, v8

    iput v3, p2, Lxqt;->b:I

    iget-object p1, p1, Lhbk;->b:Ljava/lang/String;

    .line 279
    invoke-virtual {v2}, Laawz;->O()V

    iget-object p2, v2, Laawz;->b:Laaxe;

    check-cast p2, Lxqt;

    .line 280
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iget v3, p2, Lxqt;->b:I

    or-int/2addr v3, v11

    iput v3, p2, Lxqt;->b:I

    iput-object p1, p2, Lxqt;->c:Ljava/lang/String;

    .line 281
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    move-result-object p1

    check-cast p1, Lxqt;

    .line 282
    invoke-virtual {v1}, Laawz;->O()V

    iget-object p2, v1, Laawz;->b:Laaxe;

    check-cast p2, Lxqp;

    .line 283
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p2, Lxqp;->k:Lxqt;

    iget p1, p2, Lxqp;->b:I

    or-int/lit16 p1, p1, 0x200

    iput p1, p2, Lxqp;->b:I

    .line 284
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    move-result-object p1

    new-array p2, v11, [Ljava/lang/Object;

    aput-object p1, p2, v10

    iget-object p0, p0, Ljso;->k:Lqhw;

    .line 285
    invoke-interface {p0, v0, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    return-void

    .line 286
    :pswitch_11
    check-cast p1, Ljrz;

    check-cast p2, Ljava/lang/Integer;

    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    move-result p2

    iget-object p0, p0, Ljqg;->a:Ljava/lang/Object;

    check-cast p0, Ljrx;

    .line 287
    invoke-virtual {p0, p1, p2}, Ljrx;->k(Ljrz;I)V

    return-void

    .line 288
    :pswitch_12
    check-cast p1, Ljpt;

    check-cast p2, Ljava/lang/Integer;

    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    move-result p1

    iget-object p0, p0, Ljqg;->a:Ljava/lang/Object;

    if-eq p1, v7, :cond_2e

    move-object p2, p0

    check-cast p2, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/RichSymbolKeyboardTablet;

    iget v0, p2, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/RichSymbolKeyboardTablet;->e:I

    if-eq p1, v0, :cond_2e

    iget-object v0, p2, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/RichSymbolKeyboardTablet;->d:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    if-eqz v0, :cond_2d

    .line 289
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->a()Lreh;

    move-result-object v0

    if-eqz v0, :cond_2c

    iget v1, p2, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/RichSymbolKeyboardTablet;->e:I

    .line 290
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    invoke-virtual {v0, v1, v2}, Lreh;->M(ILjava/lang/Object;)V

    .line 291
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    invoke-virtual {v0, p1, v1}, Lreh;->M(ILjava/lang/Object;)V

    :cond_2c
    iget-object v0, p2, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/RichSymbolKeyboardTablet;->d:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    if-eqz v0, :cond_2d

    .line 292
    invoke-virtual {v0, p1}, Landroid/support/v7/widget/RecyclerView;->ak(I)V

    :cond_2d
    iput p1, p2, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/RichSymbolKeyboardTablet;->e:I

    iget-object v0, p2, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/RichSymbolKeyboardTablet;->c:Lcom/google/android/apps/inputmethod/libs/search/richsymbol/RichSymbolRecyclerView;

    if-eqz v0, :cond_2e

    iget-object v1, p2, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/RichSymbolKeyboardTablet;->a:Ljpz;

    iget-object p2, p2, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/RichSymbolKeyboardTablet;->b:Landroid/view/ViewGroup;

    .line 293
    invoke-virtual {v1, v0, p1, p2}, Ljpz;->i(Lcom/google/android/apps/inputmethod/libs/search/richsymbol/RichSymbolRecyclerView;ILandroid/view/ViewGroup;)V

    :cond_2e
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/RichSymbolKeyboardTablet;

    iget p1, p0, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/RichSymbolKeyboardTablet;->e:I

    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/RichSymbolKeyboardTablet;->a:Ljpz;

    .line 294
    invoke-virtual {p0, p1, v9}, Ljpz;->j(II)V

    return-void

    .line 295
    :pswitch_13
    check-cast p1, Lgoz;

    check-cast p2, Ljava/lang/Integer;

    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    move-result p2

    .line 296
    invoke-interface {p1}, Lgoz;->r()Ljava/lang/String;

    move-result-object p1

    .line 297
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v0

    const-string v1, "handleHeaderClick"

    const-string v3, "RichSymbolSimplifiedKeyboard.java"

    const-string v4, "com/google/android/apps/inputmethod/libs/search/richsymbol/RichSymbolSimplifiedKeyboard"

    if-eqz v0, :cond_2f

    sget-object p0, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/RichSymbolSimplifiedKeyboard;->a:Lxhg;

    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    move-result-object p0

    .line 298
    check-cast p0, Lxhd;

    const/16 p1, 0x1f2

    invoke-interface {p0, v4, v1, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object p0

    check-cast p0, Lxhd;

    const-string p1, "handleHeaderClick() : Selected category is empty"

    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    return-void

    :cond_2f
    iget-object p0, p0, Ljqg;->a:Ljava/lang/Object;

    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/RichSymbolSimplifiedKeyboard;

    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/RichSymbolSimplifiedKeyboard;->d:Lgor;

    if-eqz v0, :cond_34

    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/RichSymbolSimplifiedKeyboard;->f:Lgzz;

    if-eqz v0, :cond_32

    .line 299
    sget-object v1, Ljpz;->a:Lwyx;

    .line 300
    invoke-virtual {v1, v10}, Lwyx;->E(I)Lxfp;

    move-result-object v1

    new-instance v5, Lhdr;

    invoke-direct {v5, p1, v2}, Lhdr;-><init>(Ljava/lang/Object;I)V

    .line 301
    invoke-static {v1, v5}, Lwcs;->ag(Ljava/util/Iterator;Lwrm;)I

    move-result p1

    if-ne p1, v7, :cond_30

    sget-object p1, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/RichSymbolSimplifiedKeyboard;->a:Lxhg;

    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    move-result-object p1

    .line 302
    check-cast p1, Lxhd;

    const-string v0, "selectCategory"

    const/16 v1, 0x20a

    invoke-interface {p1, v4, v0, v1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object p1

    check-cast p1, Lxhd;

    const-string v0, "Select invalid category"

    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    goto :goto_5

    :cond_30
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/RichSymbolSimplifiedKeyboard;->e:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    if-eqz v1, :cond_31

    .line 303
    invoke-virtual {v1}, Landroid/support/v7/widget/RecyclerView;->ao()V

    .line 304
    :cond_31
    invoke-virtual {v0, p1}, Lgzz;->c(I)I

    move-result p1

    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/RichSymbolSimplifiedKeyboard;->c:Landroid/support/v7/widget/GridLayoutManager;

    .line 305
    invoke-virtual {v0, p1, v10}, Landroid/support/v7/widget/LinearLayoutManager;->ak(II)V

    :cond_32
    :goto_5
    if-nez p2, :cond_33

    .line 306
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/RichSymbolSimplifiedKeyboard;->k()V

    goto :goto_6

    :cond_33
    move v10, p2

    :goto_6
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/RichSymbolSimplifiedKeyboard;->b:Ljpz;

    .line 307
    invoke-virtual {p0, v10, v9}, Ljpz;->j(II)V

    goto :goto_8

    .line 308
    :cond_34
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/RichSymbolSimplifiedKeyboard;->a:Lxhg;

    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    move-result-object p0

    .line 309
    check-cast p0, Lxhd;

    const/16 p1, 0x1f7

    invoke-interface {p0, v4, v1, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object p0

    check-cast p0, Lxhd;

    const-string p1, "handleHeaderClick() : View is null"

    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    goto :goto_8

    .line 310
    :cond_35
    iget-object p2, p0, Ljuf;->j:Lqhw;

    sget-object v0, Lgyq;->a:Lgyq;

    new-array v2, v11, [Ljava/lang/Object;

    sget-object v5, Lgys;->g:Lgys;

    aput-object v5, v2, v10

    .line 311
    invoke-interface {p2, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 312
    :goto_7
    invoke-virtual {p1}, Ljro;->d()Lhbk;

    move-result-object p1

    iget-object p2, p0, Ljuf;->p:Lhbm;

    iget-object p2, p2, Lhbm;->c:Lwyx;

    .line 313
    invoke-virtual {p2, p1}, Lwyx;->indexOf(Ljava/lang/Object;)I

    move-result p2

    if-ne p2, v7, :cond_37

    sget-object p2, Ljuf;->a:Lxhg;

    invoke-virtual {p2}, Lxgw;->c()Lxhu;

    move-result-object p2

    .line 314
    check-cast p2, Lxhd;

    const/16 v0, 0x3f8

    const-string v2, "TabletPagerController.java"

    const-string v5, "com/google/android/apps/inputmethod/libs/search/sticker/TabletPagerController"

    invoke-interface {p2, v5, v4, v0, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object p2

    check-cast p2, Lxhd;

    iget-object v0, p1, Lhbk;->b:Ljava/lang/String;

    invoke-interface {p2, v3, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    iget-object p2, p0, Ljuf;->p:Lhbm;

    iget-object p2, p2, Lhbm;->d:Lwyx;

    .line 315
    invoke-virtual {p2, p1}, Lwyx;->indexOf(Ljava/lang/Object;)I

    move-result p1

    if-eq p1, v7, :cond_36

    .line 316
    iget-object p2, p0, Ljuf;->p:Lhbm;

    add-int/2addr p1, v8

    .line 317
    invoke-virtual {p0, p2, p1, v10, v11}, Ljuf;->s(Lhbm;IZZ)V

    goto :goto_8

    .line 318
    :cond_36
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    new-instance p1, Ljava/lang/IllegalStateException;

    .line 319
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw p1

    .line 320
    :cond_37
    sget-object p1, Ljue;->f:Ljue;

    .line 321
    invoke-virtual {p0, p1}, Ljuf;->p(Ljue;)V

    iget-object p1, p0, Ljuf;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 322
    invoke-virtual {p1, p2, v11, v9}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->z(IZI)V

    .line 323
    invoke-virtual {p0, p2, v9}, Ljuf;->v(II)V

    :cond_38
    :goto_8
    return-void

    nop

    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final synthetic andThen(Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;
    .locals 1

    .line 1
    iget v0, p0, Ljqg;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :pswitch_1
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :pswitch_3
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :pswitch_5
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :pswitch_6
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :pswitch_7
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    goto :goto_0

    .line 51
    :pswitch_8
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    goto :goto_0

    .line 56
    :pswitch_9
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    goto :goto_0

    .line 61
    :pswitch_a
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    goto :goto_0

    .line 66
    :pswitch_b
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    goto :goto_0

    .line 71
    :pswitch_c
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    goto :goto_0

    .line 76
    :pswitch_d
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    goto :goto_0

    .line 81
    :pswitch_e
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    goto :goto_0

    .line 86
    :pswitch_f
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    goto :goto_0

    .line 91
    :pswitch_10
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    goto :goto_0

    .line 96
    :pswitch_11
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    goto :goto_0

    .line 101
    :pswitch_12
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    goto :goto_0

    .line 106
    :pswitch_13
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    :goto_0
    return-object p0

    .line 111
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
