.class Lbqb;
.super Lbqa;
.source "PG"


# instance fields
.field private f:Lbkz;

.field private g:Lbkz;

.field private j:Lbkz;


# direct methods
.method public constructor <init>(Lbqj;Landroid/view/WindowInsets;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Lbqa;-><init>(Lbqj;Landroid/view/WindowInsets;)V

    .line 2
    .line 3
    .line 4
    const/4 p1, 0x0

    .line 5
    iput-object p1, p0, Lbqb;->f:Lbkz;

    .line 6
    .line 7
    iput-object p1, p0, Lbqb;->g:Lbkz;

    .line 8
    .line 9
    iput-object p1, p0, Lbqb;->j:Lbkz;

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public A()Lbkz;
    .locals 1

    .line 1
    iget-object v0, p0, Lbqb;->g:Lbkz;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lbqb;->a:Landroid/view/WindowInsets;

    .line 6
    .line 7
    invoke-static {v0}, Lck$$ExternalSyntheticApiModelOutline0;->m$2(Landroid/view/WindowInsets;)Landroid/graphics/Insets;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-static {v0}, Lbkz;->f(Landroid/graphics/Insets;)Lbkz;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iput-object v0, p0, Lbqb;->g:Lbkz;

    .line 16
    .line 17
    :cond_0
    return-object v0
.end method

.method public B()Lbkz;
    .locals 1

    .line 1
    iget-object v0, p0, Lbqb;->f:Lbkz;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lbqb;->a:Landroid/view/WindowInsets;

    .line 6
    .line 7
    invoke-static {v0}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/WindowInsets;)Landroid/graphics/Insets;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-static {v0}, Lbkz;->f(Landroid/graphics/Insets;)Lbkz;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iput-object v0, p0, Lbqb;->f:Lbkz;

    .line 16
    .line 17
    :cond_0
    return-object v0
.end method

.method public C()Lbkz;
    .locals 1

    .line 1
    iget-object v0, p0, Lbqb;->j:Lbkz;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lbqb;->a:Landroid/view/WindowInsets;

    .line 6
    .line 7
    invoke-static {v0}, Lck$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/view/WindowInsets;)Landroid/graphics/Insets;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-static {v0}, Lbkz;->f(Landroid/graphics/Insets;)Lbkz;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iput-object v0, p0, Lbqb;->j:Lbkz;

    .line 16
    .line 17
    :cond_0
    return-object v0
.end method

.method public e(IIII)Lbqj;
    .locals 0

    .line 1
    iget-object p0, p0, Lbqb;->a:Landroid/view/WindowInsets;

    .line 2
    .line 3
    invoke-static {p0, p1, p2, p3, p4}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/WindowInsets;IIII)Landroid/view/WindowInsets;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const/4 p1, 0x0

    .line 8
    invoke-static {p0, p1}, Lbqj;->n(Landroid/view/WindowInsets;Landroid/view/View;)Lbqj;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public w(Lbkz;)V
    .locals 0

    .line 1
    return-void
.end method
