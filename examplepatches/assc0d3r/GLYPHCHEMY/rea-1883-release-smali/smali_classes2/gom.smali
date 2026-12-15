.class public final Lgom;
.super Lrek;
.source "PG"


# instance fields
.field private final s:Landroid/content/Context;

.field private final t:Landroid/view/ViewGroup;

.field private final u:Landroid/view/ViewGroup;

.field private final v:Lmrd;

.field private final w:Landroid/view/View$OnLayoutChangeListener;

.field private x:Landroid/view/View;


# direct methods
.method public constructor <init>(Landroid/content/Context;Landroid/view/ViewGroup;Landroid/view/ViewGroup;Lmrd;)V
    .locals 0

    .line 1
    invoke-direct {p0, p3}, Lrek;-><init>(Landroid/view/View;)V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgom;->s:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lgom;->t:Landroid/view/ViewGroup;

    .line 7
    .line 8
    iput-object p3, p0, Lgom;->u:Landroid/view/ViewGroup;

    .line 9
    .line 10
    iput-object p4, p0, Lgom;->v:Lmrd;

    .line 11
    .line 12
    new-instance p1, Lfbq;

    .line 13
    .line 14
    const/4 p2, 0x3

    .line 15
    invoke-direct {p1, p3, p2}, Lfbq;-><init>(Ljava/lang/Object;I)V

    .line 16
    .line 17
    .line 18
    iput-object p1, p0, Lgom;->w:Landroid/view/View$OnLayoutChangeListener;

    .line 19
    .line 20
    new-instance p1, Lev;

    .line 21
    .line 22
    const/4 p2, 0x4

    .line 23
    invoke-direct {p1, p0, p2}, Lev;-><init>(Lgom;I)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {p3, p1}, Landroid/view/ViewGroup;->addOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 27
    .line 28
    .line 29
    return-void
.end method

.method public static J(Landroid/view/ViewGroup;Landroid/view/View;)V
    .locals 2

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->getHeight()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p1}, Landroid/view/View;->getPaddingTop()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    sub-int/2addr v0, v1

    .line 10
    invoke-virtual {p1}, Landroid/view/View;->getPaddingBottom()I

    .line 11
    .line 12
    .line 13
    move-result p1

    .line 14
    sub-int/2addr v0, p1

    .line 15
    const/4 p1, 0x0

    .line 16
    invoke-static {p1, v0}, Ljava/lang/Math;->max(II)I

    .line 17
    .line 18
    .line 19
    move-result p1

    .line 20
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getMinimumHeight()I

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-eq v0, p1, :cond_0

    .line 25
    .line 26
    invoke-virtual {p0, p1}, Landroid/view/ViewGroup;->setMinimumHeight(I)V

    .line 27
    .line 28
    .line 29
    :cond_0
    return-void
.end method


# virtual methods
.method public final F()V
    .locals 3

    .line 1
    iget-object v0, p0, Lgom;->u:Landroid/view/ViewGroup;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/view/ViewGroup;->getParent()Landroid/view/ViewParent;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    instance-of v2, v1, Landroid/view/View;

    .line 8
    .line 9
    if-eqz v2, :cond_1

    .line 10
    .line 11
    check-cast v1, Landroid/view/View;

    .line 12
    .line 13
    iget-object v2, p0, Lgom;->x:Landroid/view/View;

    .line 14
    .line 15
    if-eq v2, v1, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0}, Lgom;->H()V

    .line 18
    .line 19
    .line 20
    iput-object v1, p0, Lgom;->x:Landroid/view/View;

    .line 21
    .line 22
    iget-object p0, p0, Lgom;->w:Landroid/view/View$OnLayoutChangeListener;

    .line 23
    .line 24
    invoke-virtual {v1, p0}, Landroid/view/View;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 25
    .line 26
    .line 27
    :cond_0
    invoke-static {v0, v1}, Lgom;->J(Landroid/view/ViewGroup;Landroid/view/View;)V

    .line 28
    .line 29
    .line 30
    :cond_1
    return-void
.end method

.method public final bridge synthetic G(Ljava/lang/Object;I)V
    .locals 1

    .line 1
    iget-object p2, p0, Lgom;->u:Landroid/view/ViewGroup;

    .line 2
    .line 3
    check-cast p1, Lgol;

    .line 4
    .line 5
    invoke-virtual {p2}, Landroid/view/ViewGroup;->isAttachedToWindow()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0}, Lgom;->F()V

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    iget-object v0, p0, Lgom;->t:Landroid/view/ViewGroup;

    .line 16
    .line 17
    invoke-static {p2, v0}, Lgom;->J(Landroid/view/ViewGroup;Landroid/view/View;)V

    .line 18
    .line 19
    .line 20
    :goto_0
    iget-object v0, p0, Lgom;->s:Landroid/content/Context;

    .line 21
    .line 22
    iget-object p0, p0, Lgom;->v:Lmrd;

    .line 23
    .line 24
    invoke-virtual {p1, v0, p2, p0}, Lgol;->r(Landroid/content/Context;Landroid/view/ViewGroup;Lmrd;)V

    .line 25
    .line 26
    .line 27
    return-void
.end method

.method public final H()V
    .locals 2

    .line 1
    iget-object v0, p0, Lgom;->x:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lgom;->w:Landroid/view/View$OnLayoutChangeListener;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 8
    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    iput-object v0, p0, Lgom;->x:Landroid/view/View;

    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method public final I()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lgom;->H()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lgom;->u:Landroid/view/ViewGroup;

    .line 5
    .line 6
    invoke-virtual {p0}, Landroid/view/ViewGroup;->removeAllViews()V

    .line 7
    .line 8
    .line 9
    return-void
.end method
