.class public final synthetic Ltqd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# virtual methods
.method public final onClick(Landroid/view/View;)V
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
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-interface {p0, p1}, Ltqj;->a(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method
