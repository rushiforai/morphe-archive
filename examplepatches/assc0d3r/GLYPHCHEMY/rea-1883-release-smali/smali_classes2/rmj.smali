.class public final synthetic Lrmj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmva;


# instance fields
.field public final synthetic a:Lrmo;

.field public final synthetic b:Ltqv;


# direct methods
.method public synthetic constructor <init>(Lrmo;Ltqv;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lrmj;->a:Lrmo;

    .line 5
    .line 6
    iput-object p2, p0, Lrmj;->b:Ltqv;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/View;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lrmj;->a:Lrmo;

    .line 2
    .line 3
    iget-object v1, v0, Lrmo;->g:Landroid/view/View;

    .line 4
    .line 5
    invoke-static {p1, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_3

    .line 10
    .line 11
    iget-object v1, v0, Lrmo;->g:Landroid/view/View;

    .line 12
    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    iget v2, v0, Lrmo;->p:I

    .line 16
    .line 17
    invoke-virtual {v1, v2}, Landroid/view/View;->setImportantForAccessibility(I)V

    .line 18
    .line 19
    .line 20
    :cond_0
    iget-object p0, p0, Lrmj;->b:Ltqv;

    .line 21
    .line 22
    const/16 v1, 0x8

    .line 23
    .line 24
    invoke-virtual {p0, v1}, Ltqv;->setVisibility(I)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {p0}, Ltqv;->getParent()Landroid/view/ViewParent;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    instance-of v2, v1, Landroid/view/ViewGroup;

    .line 32
    .line 33
    if-eqz v2, :cond_1

    .line 34
    .line 35
    check-cast v1, Landroid/view/ViewGroup;

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_1
    const/4 v1, 0x0

    .line 39
    :goto_0
    if-eqz v1, :cond_2

    .line 40
    .line 41
    invoke-virtual {v1, p0}, Landroid/view/ViewGroup;->removeView(Landroid/view/View;)V

    .line 42
    .line 43
    .line 44
    :cond_2
    invoke-virtual {v0}, Lrmo;->f()V

    .line 45
    .line 46
    .line 47
    iget-object p0, v0, Lrmo;->b:Lrmn;

    .line 48
    .line 49
    invoke-interface {p0, p1}, Lrmn;->f(Landroid/view/View;)V

    .line 50
    .line 51
    .line 52
    :cond_3
    const/4 p0, 0x0

    .line 53
    invoke-static {p1, p0}, Lrmo;->j(Landroid/view/View;I)V

    .line 54
    .line 55
    .line 56
    return-void
.end method
