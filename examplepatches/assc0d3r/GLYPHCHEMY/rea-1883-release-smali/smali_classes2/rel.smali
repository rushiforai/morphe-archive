.class public abstract Lrel;
.super Ljz;
.source "PG"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljz;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final a(Landroid/graphics/Rect;Landroid/view/View;Landroid/support/v7/widget/RecyclerView;Lkr;)V
    .locals 6

    .line 1
    iget-object v0, p3, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 2
    .line 3
    instance-of v1, v0, Lcom/google/android/libraries/inputmethod/recyclerview/DecoratedLinearLayoutManager;

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    move-object v5, v0

    .line 8
    check-cast v5, Lcom/google/android/libraries/inputmethod/recyclerview/DecoratedLinearLayoutManager;

    .line 9
    .line 10
    move-object v0, p0

    .line 11
    move-object v1, p1

    .line 12
    move-object v2, p2

    .line 13
    move-object v3, p3

    .line 14
    move-object v4, p4

    .line 15
    invoke-virtual/range {v0 .. v5}, Lrel;->d(Landroid/graphics/Rect;Landroid/view/View;Landroid/support/v7/widget/RecyclerView;Lkr;Lcom/google/android/libraries/inputmethod/recyclerview/DecoratedLinearLayoutManager;)V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    move-object v1, p1

    .line 20
    invoke-virtual {v1}, Landroid/graphics/Rect;->setEmpty()V

    .line 21
    .line 22
    .line 23
    :goto_0
    return-void
.end method

.method public abstract d(Landroid/graphics/Rect;Landroid/view/View;Landroid/support/v7/widget/RecyclerView;Lkr;Lcom/google/android/libraries/inputmethod/recyclerview/DecoratedLinearLayoutManager;)V
.end method
