.class public final Lnxm;
.super Lrek;
.source "PG"


# instance fields
.field private final s:Landroid/widget/ImageView;

.field private final t:Lduw;

.field private final u:Lwqz;


# direct methods
.method public constructor <init>(Landroid/view/View;Lwqz;)V
    .locals 1

    .line 1
    invoke-direct {p0, p1}, Lrek;-><init>(Landroid/view/View;)V

    .line 2
    .line 3
    .line 4
    iput-object p2, p0, Lnxm;->u:Lwqz;

    .line 5
    .line 6
    const p2, 0x7f0b025c

    .line 7
    .line 8
    .line 9
    invoke-static {p1, p2}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 10
    .line 11
    .line 12
    move-result-object p2

    .line 13
    check-cast p2, Landroid/widget/ImageView;

    .line 14
    .line 15
    iput-object p2, p0, Lnxm;->s:Landroid/widget/ImageView;

    .line 16
    .line 17
    invoke-virtual {p2}, Landroid/widget/ImageView;->getContext()Landroid/content/Context;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    invoke-static {p2}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 22
    .line 23
    .line 24
    move-result-object p2

    .line 25
    invoke-static {v0, p2}, Lnsx;->i(Landroid/content/Context;Lwyx;)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    invoke-static {p1}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    iput-object p1, p0, Lnxm;->t:Lduw;

    .line 37
    .line 38
    return-void
.end method


# virtual methods
.method public final bridge synthetic G(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iget-object p2, p0, Lnxm;->u:Lwqz;

    .line 2
    .line 3
    check-cast p1, Lnxc;

    .line 4
    .line 5
    invoke-interface {p2, p1}, Lwqz;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    invoke-static {p1}, Lskj;->d(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result p2

    .line 13
    if-eqz p2, :cond_0

    .line 14
    .line 15
    iget-object p0, p0, Lnxm;->s:Landroid/widget/ImageView;

    .line 16
    .line 17
    check-cast p1, Lnxl;

    .line 18
    .line 19
    iget p2, p1, Lnxl;->c:I

    .line 20
    .line 21
    invoke-virtual {p0, p2}, Landroid/widget/ImageView;->setImageAlpha(I)V

    .line 22
    .line 23
    .line 24
    iget-object p2, p1, Lnxl;->a:Ldut;

    .line 25
    .line 26
    invoke-virtual {p2, p0}, Ldut;->r(Landroid/widget/ImageView;)V

    .line 27
    .line 28
    .line 29
    iget-object p1, p1, Lnxl;->b:Ljava/lang/String;

    .line 30
    .line 31
    invoke-virtual {p0, p1}, Landroid/widget/ImageView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 32
    .line 33
    .line 34
    :cond_0
    return-void
.end method

.method public final I()V
    .locals 1

    .line 1
    iget-object v0, p0, Lnxm;->t:Lduw;

    .line 2
    .line 3
    iget-object p0, p0, Lnxm;->s:Landroid/widget/ImageView;

    .line 4
    .line 5
    invoke-virtual {v0, p0}, Lduw;->k(Landroid/view/View;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method
