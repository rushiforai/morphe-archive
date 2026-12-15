.class public final Lnox;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqxc;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lfnd;I)V
    .locals 0

    .line 1
    iput p2, p0, Lnox;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lnox;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lnoy;I)V
    .locals 0

    .line 13
    iput p2, p0, Lnox;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lnox;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lrnr;I)V
    .locals 0

    .line 12
    iput p2, p0, Lnox;->$cid:I

    iput-object p1, p0, Lnox;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final synthetic a()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic b(Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic c(Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic d(Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic e(Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final f(Landroid/view/View;)V
    .locals 3

    .line 1
    iget p1, p0, Lnox;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const/4 v1, 0x0

    .line 5
    iget-object p0, p0, Lnox;->a:Ljava/lang/Object;

    .line 6
    .line 7
    if-eqz p1, :cond_1

    .line 8
    .line 9
    const/4 v2, 0x1

    .line 10
    if-eq p1, v2, :cond_0

    .line 11
    .line 12
    check-cast p0, Lrnr;

    .line 13
    .line 14
    iget-object p1, p0, Lrnr;->e:Ltqv;

    .line 15
    .line 16
    invoke-virtual {p0, p1}, Lrnr;->b(Ltqv;)V

    .line 17
    .line 18
    .line 19
    iput-object v1, p0, Lrnr;->e:Ltqv;

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    check-cast p0, Lfnd;

    .line 23
    .line 24
    iput-object v1, p0, Lfnd;->e:Landroid/view/View;

    .line 25
    .line 26
    iget-object p0, p0, Lfnd;->d:Landroid/view/View;

    .line 27
    .line 28
    if-eqz p0, :cond_3

    .line 29
    .line 30
    invoke-virtual {p0, v0}, Landroid/view/View;->setSelected(Z)V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_1
    check-cast p0, Lnoy;

    .line 35
    .line 36
    iput-object v1, p0, Lnoy;->c:Landroid/view/View;

    .line 37
    .line 38
    iget-object p1, p0, Lnoy;->d:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetPopupMenuContentWrapper;

    .line 39
    .line 40
    if-eqz p1, :cond_2

    .line 41
    .line 42
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetPopupMenuContentWrapper;->removeAllViews()V

    .line 43
    .line 44
    .line 45
    iget-object p1, p0, Lnoy;->d:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetPopupMenuContentWrapper;

    .line 46
    .line 47
    invoke-virtual {p1, v1, v0}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetPopupMenuContentWrapper;->d(Landroid/view/View;Z)V

    .line 48
    .line 49
    .line 50
    iput-object v1, p0, Lnoy;->d:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetPopupMenuContentWrapper;

    .line 51
    .line 52
    :cond_2
    invoke-virtual {p0, v1}, Lnoy;->c(Landroid/view/View;)V

    .line 53
    .line 54
    .line 55
    iget-object p0, p0, Lnoy;->b:Ljava/lang/Runnable;

    .line 56
    .line 57
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 58
    .line 59
    .line 60
    :cond_3
    :goto_0
    return-void
.end method

.method public final synthetic g(Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic h()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic i(Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method
