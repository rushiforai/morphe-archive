.class final Lptr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpvx;


# instance fields
.field final synthetic a:Lptv;


# direct methods
.method public constructor <init>(Lptv;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lptr;->a:Lptv;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Lqge;Lqgi;Landroid/view/View;)V
    .locals 1

    .line 1
    sget-object v0, Lqgi;->b:Lqgi;

    .line 2
    .line 3
    if-ne p2, v0, :cond_3

    .line 4
    .line 5
    iget-object p0, p0, Lptr;->a:Lptv;

    .line 6
    .line 7
    invoke-virtual {p0}, Lptv;->ac()V

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lptv;->s:Lqge;

    .line 11
    .line 12
    instance-of p2, p3, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 13
    .line 14
    if-eqz p2, :cond_2

    .line 15
    .line 16
    check-cast p3, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 17
    .line 18
    iget p2, p3, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->A:I

    .line 19
    .line 20
    if-nez p2, :cond_0

    .line 21
    .line 22
    const/4 p2, 0x0

    .line 23
    iput-boolean p2, p0, Lptv;->k:Z

    .line 24
    .line 25
    invoke-virtual {p0}, Lptv;->aa()V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    const/4 p3, 0x1

    .line 30
    if-eq p2, p3, :cond_1

    .line 31
    .line 32
    const/4 v0, 0x3

    .line 33
    if-ne p2, v0, :cond_2

    .line 34
    .line 35
    :cond_1
    iput-boolean p3, p0, Lptv;->k:Z

    .line 36
    .line 37
    invoke-virtual {p0}, Lptv;->aa()V

    .line 38
    .line 39
    .line 40
    :cond_2
    :goto_0
    iget-object p2, p0, Lptv;->f:Lpsr;

    .line 41
    .line 42
    if-eqz p2, :cond_3

    .line 43
    .line 44
    iget-boolean p0, p0, Lptv;->g:Z

    .line 45
    .line 46
    if-nez p0, :cond_3

    .line 47
    .line 48
    invoke-interface {p2, p1}, Lpsr;->P(Lqge;)V

    .line 49
    .line 50
    .line 51
    :cond_3
    return-void
.end method

.method public final synthetic d(Lqgi;Landroid/view/View;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic e(Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic f(Lqgi;Landroid/view/View;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic g(Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic gw(Lqge;Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final gx(Lqge;Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    sget-object p1, Lqgi;->c:Lqgi;

    .line 2
    .line 3
    if-eq p2, p1, :cond_0

    .line 4
    .line 5
    sget-object p1, Lqgi;->d:Lqgi;

    .line 6
    .line 7
    if-eq p2, p1, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lptr;->a:Lptv;

    .line 10
    .line 11
    iget-object p0, p0, Lptv;->f:Lpsr;

    .line 12
    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    invoke-interface {p0}, Lpsr;->iM()V

    .line 16
    .line 17
    .line 18
    :cond_0
    return-void
.end method
