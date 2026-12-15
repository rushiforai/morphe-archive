.class public final Ljdj;
.super Ljdk;
.source "PG"


# static fields
.field private static final B:Lkvl;

.field public static final synthetic x:I


# instance fields
.field private final A:Lowj;

.field public final s:Ljdn;

.field public final t:Ljava/util/function/Consumer;

.field public final u:Ljava/util/function/Supplier;

.field public final v:Landroid/widget/ImageView;

.field public final w:Lcom/google/android/material/loadingindicator/LoadingIndicator;

.field private final y:Ladci;

.field private final z:Landroid/widget/ImageView;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lkvl;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ljdj;->B:Lkvl;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Landroid/view/View;Ladci;Ljdn;Ljava/util/function/Consumer;Ljava/util/function/Supplier;)V
    .locals 1

    .line 1
    const-string v0, "view"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "viewModel"

    .line 7
    .line 8
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0, p1}, Ljdk;-><init>(Landroid/view/View;)V

    .line 12
    .line 13
    .line 14
    iput-object p2, p0, Ljdj;->y:Ladci;

    .line 15
    .line 16
    iput-object p3, p0, Ljdj;->s:Ljdn;

    .line 17
    .line 18
    iput-object p4, p0, Ljdj;->t:Ljava/util/function/Consumer;

    .line 19
    .line 20
    iput-object p5, p0, Ljdj;->u:Ljava/util/function/Supplier;

    .line 21
    .line 22
    const p2, 0x7f0b0209

    .line 23
    .line 24
    .line 25
    invoke-static {p1, p2}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 26
    .line 27
    .line 28
    move-result-object p2

    .line 29
    const-string p3, "requireViewById(...)"

    .line 30
    .line 31
    invoke-static {p2, p3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    check-cast p2, Landroid/widget/ImageView;

    .line 35
    .line 36
    iput-object p2, p0, Ljdj;->v:Landroid/widget/ImageView;

    .line 37
    .line 38
    const p4, 0x7f0b0207

    .line 39
    .line 40
    .line 41
    invoke-static {p1, p4}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 42
    .line 43
    .line 44
    move-result-object p4

    .line 45
    invoke-static {p4, p3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    check-cast p4, Landroid/widget/ImageView;

    .line 49
    .line 50
    iput-object p4, p0, Ljdj;->z:Landroid/widget/ImageView;

    .line 51
    .line 52
    const p4, 0x7f0b0206

    .line 53
    .line 54
    .line 55
    invoke-static {p1, p4}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    invoke-static {p1, p3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    check-cast p1, Lcom/google/android/material/loadingindicator/LoadingIndicator;

    .line 63
    .line 64
    iput-object p1, p0, Ljdj;->w:Lcom/google/android/material/loadingindicator/LoadingIndicator;

    .line 65
    .line 66
    new-instance p1, Lowj;

    .line 67
    .line 68
    const/4 p3, 0x1

    .line 69
    invoke-direct {p1, p2, p3}, Lowj;-><init>(Landroid/widget/ImageView;Z)V

    .line 70
    .line 71
    .line 72
    iput-object p1, p0, Ljdj;->A:Lowj;

    .line 73
    .line 74
    return-void
.end method


# virtual methods
.method public final bridge synthetic G(Ljava/lang/Object;I)V
    .locals 3

    .line 1
    check-cast p1, Ljbw;

    .line 2
    .line 3
    const-string p2, "item"

    .line 4
    .line 5
    invoke-static {p1, p2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    instance-of p2, p1, Ljbv;

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    const/4 v1, 0x1

    .line 12
    if-eq v1, p2, :cond_0

    .line 13
    .line 14
    const/16 p2, 0x8

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    move p2, v0

    .line 18
    :goto_0
    iget-object v2, p0, Ljdj;->z:Landroid/widget/ImageView;

    .line 19
    .line 20
    invoke-virtual {v2, p2}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 21
    .line 22
    .line 23
    invoke-interface {p1}, Ljbw;->c()Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object p2

    .line 27
    iget-object v2, p0, Ljdj;->a:Landroid/view/View;

    .line 28
    .line 29
    invoke-virtual {v2, p2}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 30
    .line 31
    .line 32
    new-instance p2, Ljdi;

    .line 33
    .line 34
    invoke-direct {p2, p0, p1, v0}, Ljdi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {v2, p2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 38
    .line 39
    .line 40
    new-instance p2, Lkbu;

    .line 41
    .line 42
    invoke-direct {p2, p0, p1, v1}, Lkbu;-><init>(Ljdj;Ljbw;I)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {v2, p2}, Landroid/view/View;->setOnLongClickListener(Landroid/view/View$OnLongClickListener;)V

    .line 46
    .line 47
    .line 48
    invoke-virtual {v2}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 49
    .line 50
    .line 51
    move-result-object p2

    .line 52
    invoke-static {p2}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 53
    .line 54
    .line 55
    move-result-object p2

    .line 56
    invoke-interface {p1}, Ljbw;->b()Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    invoke-virtual {p2, v1}, Lduw;->h(Ljava/lang/Object;)Ldut;

    .line 61
    .line 62
    .line 63
    move-result-object p2

    .line 64
    sget-object v1, Ljbr;->a:Ljbr;

    .line 65
    .line 66
    sget v1, Ljbr;->d:I

    .line 67
    .line 68
    invoke-virtual {p2, v1}, Lefu;->J(I)Lefu;

    .line 69
    .line 70
    .line 71
    move-result-object p2

    .line 72
    check-cast p2, Ldut;

    .line 73
    .line 74
    iget-object v1, p0, Ljdj;->A:Lowj;

    .line 75
    .line 76
    invoke-virtual {p2, v1}, Ldut;->t(Legn;)V

    .line 77
    .line 78
    .line 79
    const-string p2, "sticker"

    .line 80
    .line 81
    invoke-static {p1, p2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    iget-object p2, p0, Ljdj;->s:Ljdn;

    .line 85
    .line 86
    check-cast p2, Ljdt;

    .line 87
    .line 88
    iget-object p2, p2, Ljdt;->g:Ladjb;

    .line 89
    .line 90
    new-instance v1, Ljds;

    .line 91
    .line 92
    invoke-direct {v1, p2, p1, v0}, Ljds;-><init>(Ladhd;Ljava/lang/Object;I)V

    .line 93
    .line 94
    .line 95
    invoke-static {v1}, Ladhi;->a(Ladhd;)Ladhd;

    .line 96
    .line 97
    .line 98
    move-result-object p2

    .line 99
    new-instance v0, Lacu;

    .line 100
    .line 101
    const/4 v1, 0x2

    .line 102
    invoke-direct {v0, p1, p0, v1}, Lacu;-><init>(Ljbw;Ljdj;I)V

    .line 103
    .line 104
    .line 105
    iget-object p1, p0, Ljdj;->y:Ladci;

    .line 106
    .line 107
    invoke-virtual {p0, p2, p1, v0}, Ljdk;->J(Ladhd;Ladci;Ladhe;)V

    .line 108
    .line 109
    .line 110
    return-void
.end method

.method public final H(ZZ)V
    .locals 1

    .line 1
    iget-object p0, p0, Ljdj;->a:Landroid/view/View;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Landroid/view/View;->setClickable(Z)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, p2}, Landroid/view/View;->setLongClickable(Z)V

    .line 7
    .line 8
    .line 9
    const/4 p1, 0x0

    .line 10
    if-eqz p2, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 13
    .line 14
    .line 15
    move-result-object p2

    .line 16
    const v0, 0x7f14026e

    .line 17
    .line 18
    .line 19
    invoke-virtual {p2, v0}, Landroid/content/Context;->getText(I)Ljava/lang/CharSequence;

    .line 20
    .line 21
    .line 22
    move-result-object p2

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    move-object p2, p1

    .line 25
    :goto_0
    sget-object v0, Lbqq;->b:Lbqq;

    .line 26
    .line 27
    invoke-static {p0, v0, p2, p1}, Lboz;->o(Landroid/view/View;Lbqq;Ljava/lang/CharSequence;Lbrc;)V

    .line 28
    .line 29
    .line 30
    return-void
.end method

.method public final I()V
    .locals 3

    .line 1
    invoke-super {p0}, Ljdk;->I()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Ljdj;->a:Landroid/view/View;

    .line 5
    .line 6
    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-static {v1}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    iget-object v2, p0, Ljdj;->A:Lowj;

    .line 15
    .line 16
    invoke-virtual {v1, v2}, Lduw;->l(Legn;)V

    .line 17
    .line 18
    .line 19
    const/4 v1, 0x0

    .line 20
    invoke-virtual {v0, v1}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {v0, v1}, Landroid/view/View;->setOnLongClickListener(Landroid/view/View$OnLongClickListener;)V

    .line 27
    .line 28
    .line 29
    const/4 v1, 0x0

    .line 30
    invoke-virtual {p0, v1, v1}, Ljdj;->H(ZZ)V

    .line 31
    .line 32
    .line 33
    const/high16 v2, 0x3f800000    # 1.0f

    .line 34
    .line 35
    invoke-virtual {v0, v2}, Landroid/view/View;->setAlpha(F)V

    .line 36
    .line 37
    .line 38
    const/4 v2, 0x1

    .line 39
    invoke-virtual {v0, v2}, Landroid/view/View;->setEnabled(Z)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {v0, v1}, Landroid/view/View;->setSelected(Z)V

    .line 43
    .line 44
    .line 45
    iget-object v0, p0, Ljdj;->v:Landroid/widget/ImageView;

    .line 46
    .line 47
    invoke-virtual {v0, v1}, Landroid/widget/ImageView;->setSelected(Z)V

    .line 48
    .line 49
    .line 50
    iget-object v0, p0, Ljdj;->w:Lcom/google/android/material/loadingindicator/LoadingIndicator;

    .line 51
    .line 52
    const/16 v1, 0x8

    .line 53
    .line 54
    invoke-virtual {v0, v1}, Lcom/google/android/material/loadingindicator/LoadingIndicator;->setVisibility(I)V

    .line 55
    .line 56
    .line 57
    iget-object p0, p0, Ljdj;->z:Landroid/widget/ImageView;

    .line 58
    .line 59
    invoke-virtual {p0, v1}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 60
    .line 61
    .line 62
    return-void
.end method
