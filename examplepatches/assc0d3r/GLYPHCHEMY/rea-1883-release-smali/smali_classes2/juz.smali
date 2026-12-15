.class public final Ljuz;
.super Lrek;
.source "PG"

# interfaces
.implements Landroid/view/View$OnTouchListener;


# instance fields
.field final A:Z

.field public final B:Ljava/util/function/BiConsumer;

.field final s:Landroid/widget/ImageView;

.field final t:Landroid/widget/TextView;

.field final u:Landroid/widget/TextView;

.field final v:Landroid/widget/ImageButton;

.field final w:Landroid/widget/ImageButton;

.field final x:Lowj;

.field final y:Landroid/content/Context;

.field final z:Lmg;


# direct methods
.method public constructor <init>(Landroid/view/View;Lmg;ZLjava/util/function/BiConsumer;)V
    .locals 3

    .line 1
    invoke-direct {p0, p1}, Lrek;-><init>(Landroid/view/View;)V

    .line 2
    .line 3
    .line 4
    const v0, 0x7f0b28fc

    .line 5
    .line 6
    .line 7
    invoke-static {p1, v0}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Landroid/widget/ImageView;

    .line 12
    .line 13
    iput-object v0, p0, Ljuz;->s:Landroid/widget/ImageView;

    .line 14
    .line 15
    const v1, 0x7f0b28fd

    .line 16
    .line 17
    .line 18
    invoke-static {p1, v1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    check-cast v1, Landroid/widget/TextView;

    .line 23
    .line 24
    iput-object v1, p0, Ljuz;->t:Landroid/widget/TextView;

    .line 25
    .line 26
    const v1, 0x7f0b28f8

    .line 27
    .line 28
    .line 29
    invoke-static {p1, v1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    check-cast v1, Landroid/widget/TextView;

    .line 34
    .line 35
    iput-object v1, p0, Ljuz;->u:Landroid/widget/TextView;

    .line 36
    .line 37
    const v1, 0x7f0b075e

    .line 38
    .line 39
    .line 40
    invoke-static {p1, v1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    check-cast v1, Landroid/widget/ImageButton;

    .line 45
    .line 46
    iput-object v1, p0, Ljuz;->v:Landroid/widget/ImageButton;

    .line 47
    .line 48
    const v1, 0x7f0b075c

    .line 49
    .line 50
    .line 51
    invoke-static {p1, v1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    check-cast v1, Landroid/widget/ImageButton;

    .line 56
    .line 57
    iput-object v1, p0, Ljuz;->w:Landroid/widget/ImageButton;

    .line 58
    .line 59
    new-instance v1, Lowj;

    .line 60
    .line 61
    const/4 v2, 0x0

    .line 62
    invoke-direct {v1, v0, v2}, Lowj;-><init>(Landroid/widget/ImageView;Z)V

    .line 63
    .line 64
    .line 65
    iput-object v1, p0, Ljuz;->x:Lowj;

    .line 66
    .line 67
    iput-boolean p3, p0, Ljuz;->A:Z

    .line 68
    .line 69
    iput-object p2, p0, Ljuz;->z:Lmg;

    .line 70
    .line 71
    iput-object p4, p0, Ljuz;->B:Ljava/util/function/BiConsumer;

    .line 72
    .line 73
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    iput-object p1, p0, Ljuz;->y:Landroid/content/Context;

    .line 78
    .line 79
    return-void
.end method


# virtual methods
.method public final bridge synthetic G(Ljava/lang/Object;I)V
    .locals 6

    .line 1
    check-cast p1, Lhbk;

    .line 2
    .line 3
    iget-object v0, p0, Ljuz;->t:Landroid/widget/TextView;

    .line 4
    .line 5
    iget-object v1, p0, Ljuz;->u:Landroid/widget/TextView;

    .line 6
    .line 7
    const/4 v2, 0x2

    .line 8
    new-array v2, v2, [Landroid/widget/TextView;

    .line 9
    .line 10
    const/4 v3, 0x0

    .line 11
    aput-object v0, v2, v3

    .line 12
    .line 13
    const/4 v4, 0x1

    .line 14
    aput-object v1, v2, v4

    .line 15
    .line 16
    iget-object v5, p0, Ljuz;->a:Landroid/view/View;

    .line 17
    .line 18
    invoke-static {v5, v2}, Ljvi;->b(Landroid/view/View;[Landroid/widget/TextView;)V

    .line 19
    .line 20
    .line 21
    iget-object v2, p1, Lhbk;->h:Ljava/lang/String;

    .line 22
    .line 23
    invoke-virtual {v0, v2}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 24
    .line 25
    .line 26
    iget-object v0, p1, Lhbk;->f:Ljava/lang/String;

    .line 27
    .line 28
    invoke-virtual {v1, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 29
    .line 30
    .line 31
    iget-object v0, p1, Lhbk;->d:Ljava/lang/String;

    .line 32
    .line 33
    invoke-virtual {v5, v0}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 34
    .line 35
    .line 36
    iget-object v0, p0, Ljuz;->y:Landroid/content/Context;

    .line 37
    .line 38
    invoke-static {v0}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    invoke-virtual {v0}, Lduw;->c()Ldut;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    iget-object v1, p1, Lhbk;->c:Landroid/net/Uri;

    .line 47
    .line 48
    iget-object v2, p1, Lhbk;->e:Lqnz;

    .line 49
    .line 50
    invoke-static {v1, v2}, Lowi;->c(Landroid/net/Uri;Lqnz;)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    invoke-virtual {v0, v1}, Ldut;->k(Ljava/lang/Object;)Ldut;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    iget-object v1, p0, Ljuz;->x:Lowj;

    .line 59
    .line 60
    invoke-virtual {v0, v1}, Ldut;->t(Legn;)V

    .line 61
    .line 62
    .line 63
    iget-object v0, p0, Ljuz;->v:Landroid/widget/ImageButton;

    .line 64
    .line 65
    invoke-virtual {v0, p0}, Landroid/widget/ImageButton;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 66
    .line 67
    .line 68
    iget-boolean v0, p0, Ljuz;->A:Z

    .line 69
    .line 70
    if-eq v4, v0, :cond_0

    .line 71
    .line 72
    const/16 v3, 0x8

    .line 73
    .line 74
    :cond_0
    iget-object v0, p0, Ljuz;->w:Landroid/widget/ImageButton;

    .line 75
    .line 76
    invoke-virtual {v0, v3}, Landroid/widget/ImageButton;->setVisibility(I)V

    .line 77
    .line 78
    .line 79
    new-instance v1, Lgpg;

    .line 80
    .line 81
    const/4 v2, 0x4

    .line 82
    invoke-direct {v1, p0, p1, p2, v2}, Lgpg;-><init>(Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {v0, v1}, Landroid/widget/ImageButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 86
    .line 87
    .line 88
    return-void
.end method

.method public final I()V
    .locals 2

    .line 1
    iget-object v0, p0, Ljuz;->t:Landroid/widget/TextView;

    .line 2
    .line 3
    const-string v1, ""

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Ljuz;->u:Landroid/widget/TextView;

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Ljuz;->a:Landroid/view/View;

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 16
    .line 17
    .line 18
    iget-object v0, p0, Ljuz;->y:Landroid/content/Context;

    .line 19
    .line 20
    invoke-static {v0}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    iget-object v1, p0, Ljuz;->x:Lowj;

    .line 25
    .line 26
    invoke-virtual {v0, v1}, Lduw;->l(Legn;)V

    .line 27
    .line 28
    .line 29
    iget-object v0, p0, Ljuz;->v:Landroid/widget/ImageButton;

    .line 30
    .line 31
    const/4 v1, 0x0

    .line 32
    invoke-virtual {v0, v1}, Landroid/widget/ImageButton;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 33
    .line 34
    .line 35
    iget-object p0, p0, Ljuz;->w:Landroid/widget/ImageButton;

    .line 36
    .line 37
    const/16 v0, 0x8

    .line 38
    .line 39
    invoke-virtual {p0, v0}, Landroid/widget/ImageButton;->setVisibility(I)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {p0, v1}, Landroid/widget/ImageButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 43
    .line 44
    .line 45
    return-void
.end method

.method public final onTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z
    .locals 0

    .line 1
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getAction()I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    if-nez p1, :cond_0

    .line 6
    .line 7
    iget-object p1, p0, Ljuz;->z:Lmg;

    .line 8
    .line 9
    invoke-virtual {p1, p0}, Lmg;->ac(Lku;)V

    .line 10
    .line 11
    .line 12
    const/4 p0, 0x1

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 p0, 0x0

    .line 15
    :goto_0
    return p0
.end method
