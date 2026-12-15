.class public final synthetic Ltqg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnLayoutChangeListener;


# virtual methods
.method public final onLayoutChange(Landroid/view/View;IIIIIIII)V
    .locals 0

    .line 1
    sget p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->l:I

    .line 2
    .line 3
    check-cast p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 4
    .line 5
    iget-object p0, p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->k:Ltqj;

    .line 6
    .line 7
    if-eqz p0, :cond_1

    .line 8
    .line 9
    if-ne p2, p6, :cond_0

    .line 10
    .line 11
    if-ne p3, p7, :cond_0

    .line 12
    .line 13
    if-ne p4, p8, :cond_0

    .line 14
    .line 15
    if-eq p5, p9, :cond_1

    .line 16
    .line 17
    :cond_0
    invoke-interface {p0}, Ltqj;->hU()V

    .line 18
    .line 19
    .line 20
    :cond_1
    return-void
.end method
