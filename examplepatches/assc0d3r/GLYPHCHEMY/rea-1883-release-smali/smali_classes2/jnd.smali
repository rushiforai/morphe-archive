.class public final Ljnd;
.super Lner;
.source "PG"


# instance fields
.field private final A:Landroid/view/View;

.field public final s:Landroid/view/View;

.field public final t:Ljava/util/function/BiConsumer;

.field public final u:Ljava/util/function/BiConsumer;

.field public final v:Ljava/util/function/BiConsumer;

.field public w:Lnil;

.field private final z:Landroid/widget/TextView;


# direct methods
.method public constructor <init>(Landroid/view/View;Lwsj;Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;Lnyp;)V
    .locals 8

    .line 1
    sget-object v3, Lwrb;->a:Lwrb;

    .line 2
    .line 3
    new-instance v7, Ljnc;

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    invoke-direct {v7, v0}, Ljnc;-><init>(I)V

    .line 7
    .line 8
    .line 9
    const/4 v4, 0x0

    .line 10
    const/4 v5, 0x0

    .line 11
    move-object v0, p0

    .line 12
    move-object v1, p1

    .line 13
    move-object v2, p2

    .line 14
    move-object v6, p6

    .line 15
    invoke-direct/range {v0 .. v7}, Lner;-><init>(Landroid/view/View;Lwsj;Lwqz;Ljava/util/function/BiConsumer;Ljava/util/function/BiFunction;Lnyp;Lwqz;)V

    .line 16
    .line 17
    .line 18
    const p0, 0x7f0b03e1

    .line 19
    .line 20
    .line 21
    invoke-static {v1, p0}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    iput-object p0, v0, Ljnd;->s:Landroid/view/View;

    .line 26
    .line 27
    iput-object p3, v0, Ljnd;->t:Ljava/util/function/BiConsumer;

    .line 28
    .line 29
    iput-object p4, v0, Ljnd;->u:Ljava/util/function/BiConsumer;

    .line 30
    .line 31
    iput-object p5, v0, Ljnd;->v:Ljava/util/function/BiConsumer;

    .line 32
    .line 33
    const p1, 0x7f0b03e3

    .line 34
    .line 35
    .line 36
    invoke-static {p0, p1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    check-cast p1, Landroid/widget/TextView;

    .line 41
    .line 42
    iput-object p1, v0, Ljnd;->z:Landroid/widget/TextView;

    .line 43
    .line 44
    const p1, 0x7f0b03e2

    .line 45
    .line 46
    .line 47
    invoke-static {p0, p1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    iput-object p0, v0, Ljnd;->A:Landroid/view/View;

    .line 52
    .line 53
    return-void
.end method


# virtual methods
.method public final bridge synthetic G(Ljava/lang/Object;I)V
    .locals 2

    .line 1
    check-cast p1, Lozf;

    .line 2
    .line 3
    invoke-super {p0, p1, p2}, Lner;->G(Ljava/lang/Object;I)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p1, Lozf;->n:Ljava/lang/String;

    .line 7
    .line 8
    iget-object v1, p0, Ljnd;->z:Landroid/widget/TextView;

    .line 9
    .line 10
    invoke-virtual {v1, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 11
    .line 12
    .line 13
    new-instance v0, Lgpg;

    .line 14
    .line 15
    const/4 v1, 0x3

    .line 16
    invoke-direct {v0, p0, p1, p2, v1}, Lgpg;-><init>(Ljnd;Lozf;II)V

    .line 17
    .line 18
    .line 19
    iget-object p0, p0, Ljnd;->A:Landroid/view/View;

    .line 20
    .line 21
    invoke-virtual {p0, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public final I()V
    .locals 3

    .line 1
    invoke-super {p0}, Lner;->I()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Ljnd;->x:Lnem;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-interface {v0, v1}, Lnem;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Ljnd;->s:Landroid/view/View;

    .line 11
    .line 12
    const/16 v2, 0x8

    .line 13
    .line 14
    invoke-virtual {v0, v2}, Landroid/view/View;->setVisibility(I)V

    .line 15
    .line 16
    .line 17
    iget-object v0, p0, Ljnd;->z:Landroid/widget/TextView;

    .line 18
    .line 19
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 20
    .line 21
    .line 22
    iget-object p0, p0, Ljnd;->A:Landroid/view/View;

    .line 23
    .line 24
    invoke-virtual {p0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 25
    .line 26
    .line 27
    return-void
.end method

.method protected final bridge synthetic J(ILjava/lang/Object;)V
    .locals 4

    .line 1
    check-cast p2, Lozf;

    .line 2
    .line 3
    invoke-super {p0, p1, p2}, Lner;->J(ILjava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x1

    .line 7
    if-ne p1, v0, :cond_0

    .line 8
    .line 9
    iget-object p1, p0, Ljnd;->x:Lnem;

    .line 10
    .line 11
    new-instance v0, Lokr;

    .line 12
    .line 13
    new-instance v1, Ljdi;

    .line 14
    .line 15
    const/4 v2, 0x6

    .line 16
    const/4 v3, 0x0

    .line 17
    invoke-direct {v1, p0, p2, v2, v3}, Ljdi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 18
    .line 19
    .line 20
    const/4 p0, 0x2

    .line 21
    invoke-direct {v0, v1, p0}, Lokr;-><init>(Ljava/lang/Object;I)V

    .line 22
    .line 23
    .line 24
    invoke-interface {p1, v0}, Lnem;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 25
    .line 26
    .line 27
    :cond_0
    return-void
.end method

.method public final gz()V
    .locals 1

    .line 1
    iget-object v0, p0, Ljnd;->w:Lnil;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0}, Lnil;->e()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Ljnd;->w:Lnil;

    .line 10
    .line 11
    :cond_0
    return-void
.end method
