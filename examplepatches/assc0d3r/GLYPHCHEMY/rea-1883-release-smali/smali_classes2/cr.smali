.class final Lcr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Leg;


# instance fields
.field final synthetic a:Lda;

.field private final b:Leg;


# direct methods
.method public constructor <init>(Lda;Leg;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lcr;->a:Lda;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p2, p0, Lcr;->b:Leg;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Leh;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lcr;->b:Leg;

    .line 2
    .line 3
    check-cast v0, Lej;

    .line 4
    .line 5
    iget-object v1, v0, Lej;->a:Landroid/view/ActionMode$Callback;

    .line 6
    .line 7
    invoke-virtual {v0, p1}, Lej;->e(Leh;)Landroid/view/ActionMode;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    invoke-interface {v1, p1}, Landroid/view/ActionMode$Callback;->onDestroyActionMode(Landroid/view/ActionMode;)V

    .line 12
    .line 13
    .line 14
    iget-object p1, p0, Lcr;->a:Lda;

    .line 15
    .line 16
    iget-object v0, p1, Lda;->s:Landroid/widget/PopupWindow;

    .line 17
    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    iget-object v0, p1, Lda;->l:Landroid/view/Window;

    .line 21
    .line 22
    invoke-virtual {v0}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    iget-object v1, p1, Lda;->t:Ljava/lang/Runnable;

    .line 27
    .line 28
    invoke-virtual {v0, v1}, Landroid/view/View;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 29
    .line 30
    .line 31
    :cond_0
    iget-object v0, p1, Lda;->r:Landroid/support/v7/widget/ActionBarContextView;

    .line 32
    .line 33
    if-eqz v0, :cond_1

    .line 34
    .line 35
    invoke-virtual {p1}, Lda;->C()V

    .line 36
    .line 37
    .line 38
    iget-object v0, p1, Lda;->r:Landroid/support/v7/widget/ActionBarContextView;

    .line 39
    .line 40
    invoke-static {v0}, Lboz;->A(Landroid/view/View;)Lcdy;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    const/4 v1, 0x0

    .line 45
    invoke-virtual {v0, v1}, Lcdy;->l(F)V

    .line 46
    .line 47
    .line 48
    iput-object v0, p1, Lda;->L:Lcdy;

    .line 49
    .line 50
    iget-object v0, p1, Lda;->L:Lcdy;

    .line 51
    .line 52
    new-instance v1, Lcq;

    .line 53
    .line 54
    invoke-direct {v1, p0}, Lcq;-><init>(Lcr;)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {v0, v1}, Lcdy;->n(Lbpf;)V

    .line 58
    .line 59
    .line 60
    :cond_1
    const/4 p0, 0x0

    .line 61
    iput-object p0, p1, Lda;->q:Leh;

    .line 62
    .line 63
    iget-object p0, p1, Lda;->w:Landroid/view/ViewGroup;

    .line 64
    .line 65
    sget-object v0, Lboz;->a:[I

    .line 66
    .line 67
    invoke-virtual {p0}, Landroid/view/View;->requestApplyInsets()V

    .line 68
    .line 69
    .line 70
    invoke-virtual {p1}, Lda;->G()V

    .line 71
    .line 72
    .line 73
    return-void
.end method

.method public final b(Leh;Landroid/view/MenuItem;)Z
    .locals 2

    .line 1
    iget-object p0, p0, Lcr;->b:Leg;

    .line 2
    .line 3
    check-cast p0, Lej;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lej;->e(Leh;)Landroid/view/ActionMode;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    new-instance v0, Lfl;

    .line 10
    .line 11
    iget-object v1, p0, Lej;->b:Landroid/content/Context;

    .line 12
    .line 13
    invoke-direct {v0, v1, p2}, Lfl;-><init>(Landroid/content/Context;Lbln;)V

    .line 14
    .line 15
    .line 16
    iget-object p0, p0, Lej;->a:Landroid/view/ActionMode$Callback;

    .line 17
    .line 18
    invoke-interface {p0, p1, v0}, Landroid/view/ActionMode$Callback;->onActionItemClicked(Landroid/view/ActionMode;Landroid/view/MenuItem;)Z

    .line 19
    .line 20
    .line 21
    move-result p0

    .line 22
    return p0
.end method

.method public final c(Leh;Landroid/view/Menu;)Z
    .locals 1

    .line 1
    iget-object p0, p0, Lcr;->b:Leg;

    .line 2
    .line 3
    check-cast p0, Lej;

    .line 4
    .line 5
    iget-object v0, p0, Lej;->a:Landroid/view/ActionMode$Callback;

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Lej;->e(Leh;)Landroid/view/ActionMode;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    invoke-virtual {p0, p2}, Lej;->f(Landroid/view/Menu;)Landroid/view/Menu;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    invoke-interface {v0, p1, p0}, Landroid/view/ActionMode$Callback;->onCreateActionMode(Landroid/view/ActionMode;Landroid/view/Menu;)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    return p0
.end method

.method public final d(Leh;Landroid/view/Menu;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lcr;->a:Lda;

    .line 2
    .line 3
    iget-object v0, v0, Lda;->w:Landroid/view/ViewGroup;

    .line 4
    .line 5
    sget-object v1, Lboz;->a:[I

    .line 6
    .line 7
    invoke-virtual {v0}, Landroid/view/View;->requestApplyInsets()V

    .line 8
    .line 9
    .line 10
    iget-object p0, p0, Lcr;->b:Leg;

    .line 11
    .line 12
    check-cast p0, Lej;

    .line 13
    .line 14
    iget-object v0, p0, Lej;->a:Landroid/view/ActionMode$Callback;

    .line 15
    .line 16
    invoke-virtual {p0, p1}, Lej;->e(Leh;)Landroid/view/ActionMode;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    invoke-virtual {p0, p2}, Lej;->f(Landroid/view/Menu;)Landroid/view/Menu;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    invoke-interface {v0, p1, p0}, Landroid/view/ActionMode$Callback;->onPrepareActionMode(Landroid/view/ActionMode;Landroid/view/Menu;)Z

    .line 25
    .line 26
    .line 27
    return-void
.end method
