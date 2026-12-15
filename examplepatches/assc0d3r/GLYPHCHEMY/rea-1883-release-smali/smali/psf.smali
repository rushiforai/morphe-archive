.class final Lpsf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnLayoutChangeListener;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;

.field private b:I


# direct methods
.method public constructor <init>(Lpsd;I)V
    .locals 0

    .line 1
    iput p2, p0, Lpsf;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lpsf;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lpsj;I)V
    .locals 0

    .line 12
    iput p2, p0, Lpsf;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lpsf;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lpuc;I)V
    .locals 0

    .line 13
    iput p2, p0, Lpsf;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lpsf;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final onLayoutChange(Landroid/view/View;IIIIIIII)V
    .locals 22

    move-object/from16 v0, p0

    move/from16 v1, p2

    move/from16 v2, p3

    move/from16 v3, p4

    move/from16 v4, p5

    move/from16 v5, p6

    move/from16 v6, p7

    move/from16 v7, p8

    move/from16 v8, p9

    iget v9, v0, Lpsf;->$cid:I

    if-eqz v9, :cond_d

    iget-object v10, v0, Lpsf;->a:Ljava/lang/Object;

    const/4 v11, 0x1

    if-eq v9, v11, :cond_8

    check-cast v10, Lpuc;

    .line 1
    iget-object v1, v10, Lpuc;->e:Lcom/google/android/libraries/inputmethod/widgets/KeyboardHolder;

    if-eqz v1, :cond_10

    iget v2, v0, Lpsf;->b:I

    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/widgets/KeyboardHolder;->getHeight()I

    move-result v1

    iput v1, v0, Lpsf;->b:I

    iget-object v1, v10, Lpuc;->b:Lpub;

    .line 2
    invoke-interface {v1}, Lpub;->a()Lptf;

    move-result-object v3

    if-nez v3, :cond_0

    .line 3
    invoke-static {}, Lpvr;->p()V

    return-void

    :cond_0
    if-eqz v2, :cond_1

    sub-int v2, v8, v6

    if-nez v2, :cond_6

    :cond_1
    iget v0, v0, Lpsf;->b:I

    if-lez v0, :cond_6

    iget-object v0, v10, Lpuc;->e:Lcom/google/android/libraries/inputmethod/widgets/KeyboardHolder;

    if-eqz v0, :cond_6

    .line 4
    invoke-virtual {v10}, Lpuc;->h()V

    .line 5
    invoke-virtual {v10}, Lpuc;->n()V

    iget-boolean v0, v10, Lpuc;->f:Z

    if-eqz v0, :cond_6

    iget-object v0, v10, Lpuc;->h:Lpmq;

    if-eqz v0, :cond_6

    iget-object v0, v10, Lpuc;->c:Landroid/view/View;

    if-eqz v0, :cond_6

    .line 6
    invoke-virtual {v0}, Landroid/view/View;->getHeight()I

    move-result v0

    if-lez v0, :cond_6

    .line 7
    invoke-static {}, Ltsh;->x()Ltsh;

    move-result-object v0

    iget-object v0, v0, Ltsh;->c:Landroid/graphics/Rect;

    iget v0, v0, Landroid/graphics/Rect;->bottom:I

    iget-object v2, v10, Lpuc;->d:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    const/4 v3, -0x1

    if-nez v2, :cond_2

    move v2, v3

    goto :goto_0

    .line 8
    :cond_2
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->getPaddingBottom()I

    move-result v2

    :goto_0
    add-int v4, v0, v2

    .line 9
    invoke-static {}, Lriw;->f()Z

    move-result v5

    if-eq v11, v5, :cond_3

    const-string v5, "normal_mode_keyboard_bottom_gap_portrait"

    goto :goto_1

    .line 10
    :cond_3
    const-string v5, "normal_mode_keyboard_bottom_gap_landscape"

    .line 11
    :goto_1
    invoke-virtual {v10, v5, v4}, Lpuc;->q(Ljava/lang/String;I)Z

    move-result v5

    .line 12
    invoke-static {}, Ltsh;->x()Ltsh;

    move-result-object v6

    iget-object v6, v6, Ltsh;->c:Landroid/graphics/Rect;

    iget v6, v6, Landroid/graphics/Rect;->bottom:I

    .line 13
    invoke-static {}, Lriw;->f()Z

    move-result v7

    if-eq v11, v7, :cond_4

    const-string v7, "normal_mode_decor_view_stable_inset_bottom_portrait"

    goto :goto_2

    .line 14
    :cond_4
    const-string v7, "normal_mode_decor_view_stable_inset_bottom_landscape"

    .line 15
    :goto_2
    invoke-virtual {v10, v7, v6}, Lpuc;->q(Ljava/lang/String;I)Z

    move-result v7

    or-int/2addr v5, v7

    const/4 v7, 0x0

    iput-boolean v7, v10, Lpuc;->f:Z

    .line 16
    invoke-static {}, Ltsh;->x()Ltsh;

    move-result-object v8

    invoke-virtual {v8}, Ltsh;->r()I

    move-result v8

    sget-object v9, Lpuc;->a:Lxhg;

    invoke-virtual {v9}, Lxgw;->b()Lxhu;

    move-result-object v9

    .line 17
    check-cast v9, Lxhd;

    const/16 v11, 0x145

    const-string v12, "KeyboardViewManager.java"

    const-string v13, "com/google/android/libraries/inputmethod/keyboardmode/KeyboardViewManager"

    const-string v14, "saveKeyboardBottomGap"

    invoke-interface {v9, v13, v14, v11, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v9

    move-object v11, v9

    check-cast v11, Lxhd;

    .line 18
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v13

    int-to-float v8, v8

    .line 19
    invoke-static {}, Ltsh;->x()Ltsh;

    move-result-object v9

    iget v9, v9, Ltsh;->e:I

    int-to-float v9, v9

    div-float/2addr v8, v9

    .line 20
    invoke-static {v8}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v14

    iget-object v8, v10, Lpuc;->e:Lcom/google/android/libraries/inputmethod/widgets/KeyboardHolder;

    if-eqz v8, :cond_5

    .line 21
    invoke-virtual {v8}, Lcom/google/android/libraries/inputmethod/widgets/KeyboardHolder;->getHeight()I

    move-result v3

    :cond_5
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v15

    .line 22
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v16

    .line 23
    invoke-virtual {v10}, Lpuc;->a()I

    move-result v0

    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v17

    .line 24
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v18

    .line 25
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v19

    .line 26
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v20

    .line 27
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v21

    const-string v12, "windowHeight: %d windowHeightInInches: %f\nkeyboardHolderHeight: %d navigationHeight: %d\ngetKeyboardBodyViewHolderPaddingBottom(): %d\nkeyboardBottomGap: %d bodyViewHolderBottomPadding: %d\ndecorViewStableInsetBottom: %d updated: %b"

    .line 28
    invoke-interface/range {v11 .. v21}, Lxhd;->U(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    if-eqz v5, :cond_6

    iget-object v0, v10, Lpuc;->g:Lqhw;

    .line 29
    sget-object v2, Lptw;->a:Lptw;

    new-array v3, v7, [Ljava/lang/Object;

    invoke-interface {v0, v2, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 30
    :cond_6
    iget-object v0, v10, Lpuc;->h:Lpmq;

    if-eqz v0, :cond_7

    .line 31
    invoke-virtual {v10}, Lpuc;->i()V

    .line 32
    invoke-virtual {v10}, Lpuc;->m()V

    .line 33
    :cond_7
    invoke-interface {v1}, Lpub;->b()Z

    move-result v0

    if-eqz v0, :cond_10

    .line 34
    invoke-virtual {v10}, Lpuc;->n()V

    goto :goto_3

    .line 35
    :cond_8
    move-object v9, v10

    check-cast v9, Lpsd;

    iget-object v11, v9, Lpsd;->h:Landroid/view/View;

    if-eqz v11, :cond_10

    if-ne v1, v5, :cond_9

    if-ne v2, v6, :cond_9

    if-ne v3, v7, :cond_9

    if-eq v4, v8, :cond_10

    :cond_9
    iget v1, v0, Lpsf;->b:I

    .line 36
    invoke-virtual {v11}, Landroid/view/View;->getHeight()I

    move-result v2

    iput v2, v0, Lpsf;->b:I

    if-eqz v1, :cond_a

    sub-int v0, v8, v6

    if-nez v0, :cond_b

    :cond_a
    if-lez v2, :cond_b

    .line 37
    invoke-virtual {v9}, Lpsd;->X()V

    :cond_b
    iget-boolean v0, v9, Lpsd;->r:Z

    if-eqz v0, :cond_c

    iget-object v0, v9, Lpsd;->h:Landroid/view/View;

    if-eqz v0, :cond_c

    .line 38
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    new-instance v1, Lpog;

    const/16 v2, 0x10

    invoke-direct {v1, v10, v2}, Lpog;-><init>(Ljava/lang/Object;I)V

    invoke-virtual {v0, v1}, Landroid/view/View;->post(Ljava/lang/Runnable;)Z

    :cond_c
    iget-object v0, v9, Lpsd;->h:Landroid/view/View;

    if-eqz v0, :cond_10

    iget-object v1, v9, Lpsd;->u:Landroid/view/View$OnLayoutChangeListener;

    .line 39
    invoke-virtual {v0, v1}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    goto :goto_3

    :cond_d
    iget-object v9, v0, Lpsf;->a:Ljava/lang/Object;

    check-cast v9, Lpsj;

    iget-object v10, v9, Lpsj;->h:Landroid/view/View;

    if-eqz v10, :cond_10

    if-ne v1, v5, :cond_e

    if-ne v2, v6, :cond_e

    if-ne v3, v7, :cond_e

    if-eq v4, v8, :cond_10

    :cond_e
    iget v1, v0, Lpsf;->b:I

    .line 40
    invoke-virtual {v10}, Landroid/view/View;->getHeight()I

    move-result v2

    iput v2, v0, Lpsf;->b:I

    if-eqz v1, :cond_f

    sub-int v0, v8, v6

    if-nez v0, :cond_10

    :cond_f
    if-lez v2, :cond_10

    .line 41
    invoke-virtual {v9}, Lpsj;->R()V

    iget-object v0, v9, Lpsj;->h:Landroid/view/View;

    if-eqz v0, :cond_10

    iget-object v1, v9, Lpsj;->p:Landroid/view/View$OnLayoutChangeListener;

    .line 42
    invoke-virtual {v0, v1}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    :cond_10
    :goto_3
    return-void
.end method
