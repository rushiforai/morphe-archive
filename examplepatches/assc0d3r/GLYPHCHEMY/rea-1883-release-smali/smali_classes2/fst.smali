.class public final Lfst;
.super Landroid/support/v7/widget/StaggeredGridLayoutManager;
.source "PG"


# instance fields
.field final synthetic l:Landroid/support/v7/widget/RecyclerView;


# direct methods
.method public constructor <init>(Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;ILandroid/support/v7/widget/RecyclerView;)V
    .locals 0

    .line 1
    iput-object p3, p0, Lfst;->l:Landroid/support/v7/widget/RecyclerView;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    invoke-direct {p0, p2}, Landroid/support/v7/widget/StaggeredGridLayoutManager;-><init>(I)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final G(Landroid/support/v7/widget/RecyclerView;II)V
    .locals 7

    .line 1
    const/16 v0, 0x8

    .line 2
    .line 3
    :try_start_0
    invoke-super {p0, p2, p3, v0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->F(III)V
    :try_end_0
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_0 .. :try_end_0} :catch_0

    .line 4
    .line 5
    .line 6
    goto :goto_0

    .line 7
    :catch_0
    move-exception v0

    .line 8
    move-object v6, v0

    .line 9
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->a:Lxhg;

    .line 10
    .line 11
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    const/16 v4, 0x1dc

    .line 16
    .line 17
    const-string v5, "ClipboardKeyboard.java"

    .line 18
    .line 19
    const-string v1, "onItemsMoved failed, requesting layout..."

    .line 20
    .line 21
    const-string v2, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard$1"

    .line 22
    .line 23
    const-string v3, "onItemsMoved"

    .line 24
    .line 25
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {p1}, Landroid/support/v7/widget/RecyclerView;->requestLayout()V

    .line 29
    .line 30
    .line 31
    :goto_0
    return-void
.end method

.method public final br(Lkq;)V
    .locals 7

    .line 1
    :try_start_0
    invoke-super {p0, p1}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->br(Lkq;)V
    :try_end_0
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_0 .. :try_end_0} :catch_0

    .line 2
    .line 3
    .line 4
    goto :goto_0

    .line 5
    :catch_0
    move-exception v0

    .line 6
    move-object v6, v0

    .line 7
    sget-object p1, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->a:Lxhg;

    .line 8
    .line 9
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    const/16 v4, 0x1b9

    .line 14
    .line 15
    const-string v5, "ClipboardKeyboard.java"

    .line 16
    .line 17
    const-string v1, "Scrolling failed, requesting layout..."

    .line 18
    .line 19
    const-string v2, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard$1"

    .line 20
    .line 21
    const-string v3, "startSmoothScroll"

    .line 22
    .line 23
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 24
    .line 25
    .line 26
    iget-object p0, p0, Lfst;->l:Landroid/support/v7/widget/RecyclerView;

    .line 27
    .line 28
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->requestLayout()V

    .line 29
    .line 30
    .line 31
    :goto_0
    return-void
.end method

.method public final t(Landroid/support/v7/widget/RecyclerView;II)V
    .locals 7

    .line 1
    const/4 v0, 0x1

    .line 2
    :try_start_0
    invoke-super {p0, p2, p3, v0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->F(III)V
    :try_end_0
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_0 .. :try_end_0} :catch_0

    .line 3
    .line 4
    .line 5
    goto :goto_0

    .line 6
    :catch_0
    move-exception v0

    .line 7
    move-object v6, v0

    .line 8
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->a:Lxhg;

    .line 9
    .line 10
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    const/16 v4, 0x1f2

    .line 15
    .line 16
    const-string v5, "ClipboardKeyboard.java"

    .line 17
    .line 18
    const-string v1, "onItemsAdded failed, requesting layout..."

    .line 19
    .line 20
    const-string v2, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard$1"

    .line 21
    .line 22
    const-string v3, "onItemsAdded"

    .line 23
    .line 24
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {p1}, Landroid/support/v7/widget/RecyclerView;->requestLayout()V

    .line 28
    .line 29
    .line 30
    :goto_0
    return-void
.end method

.method public final v(Landroid/support/v7/widget/RecyclerView;II)V
    .locals 7

    .line 1
    const/4 v0, 0x2

    .line 2
    :try_start_0
    invoke-super {p0, p2, p3, v0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->F(III)V
    :try_end_0
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_0 .. :try_end_0} :catch_0

    .line 3
    .line 4
    .line 5
    goto :goto_0

    .line 6
    :catch_0
    move-exception v0

    .line 7
    move-object v6, v0

    .line 8
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->a:Lxhg;

    .line 9
    .line 10
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    const/16 v4, 0x1e7

    .line 15
    .line 16
    const-string v5, "ClipboardKeyboard.java"

    .line 17
    .line 18
    const-string v1, "onItemsRemoved failed, requesting layout..."

    .line 19
    .line 20
    const-string v2, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard$1"

    .line 21
    .line 22
    const-string v3, "onItemsRemoved"

    .line 23
    .line 24
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {p1}, Landroid/support/v7/widget/RecyclerView;->requestLayout()V

    .line 28
    .line 29
    .line 30
    :goto_0
    return-void
.end method

.method public final w(Landroid/support/v7/widget/RecyclerView;IILjava/lang/Object;)V
    .locals 7

    .line 1
    const/4 p4, 0x4

    .line 2
    :try_start_0
    invoke-super {p0, p2, p3, p4}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->F(III)V
    :try_end_0
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_0 .. :try_end_0} :catch_0

    .line 3
    .line 4
    .line 5
    goto :goto_0

    .line 6
    :catch_0
    move-exception v0

    .line 7
    move-object v6, v0

    .line 8
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->a:Lxhg;

    .line 9
    .line 10
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    const/16 v4, 0x1d1

    .line 15
    .line 16
    const-string v5, "ClipboardKeyboard.java"

    .line 17
    .line 18
    const-string v1, "onItemsUpdated failed, requesting layout..."

    .line 19
    .line 20
    const-string v2, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard$1"

    .line 21
    .line 22
    const-string v3, "onItemsUpdated"

    .line 23
    .line 24
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {p1}, Landroid/support/v7/widget/RecyclerView;->requestLayout()V

    .line 28
    .line 29
    .line 30
    :goto_0
    return-void
.end method

.method public final x(Lkj;Lkr;)V
    .locals 7

    .line 1
    const/4 v0, 0x1

    .line 2
    :try_start_0
    invoke-super {p0, p1, p2, v0}, Landroid/support/v7/widget/StaggeredGridLayoutManager;->J(Lkj;Lkr;Z)V
    :try_end_0
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_0 .. :try_end_0} :catch_0

    .line 3
    .line 4
    .line 5
    goto :goto_0

    .line 6
    :catch_0
    move-exception v0

    .line 7
    move-object v6, v0

    .line 8
    sget-object p1, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->a:Lxhg;

    .line 9
    .line 10
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    const/16 v4, 0x1c4

    .line 15
    .line 16
    const-string v5, "ClipboardKeyboard.java"

    .line 17
    .line 18
    const-string v1, "Layout failed, requesting layout..."

    .line 19
    .line 20
    const-string v2, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard$1"

    .line 21
    .line 22
    const-string v3, "onLayoutChildren"

    .line 23
    .line 24
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 25
    .line 26
    .line 27
    iget-object p0, p0, Lfst;->l:Landroid/support/v7/widget/RecyclerView;

    .line 28
    .line 29
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->requestLayout()V

    .line 30
    .line 31
    .line 32
    :goto_0
    return-void
.end method
