.class public final Lni;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:I

.field public final b:I

.field public final c:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 18
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const/16 v0, 0x100

    new-array v0, v0, [Lni;

    iput-object v0, p0, Lni;->c:Ljava/lang/Object;

    const/4 v0, 0x0

    iput v0, p0, Lni;->b:I

    iput v0, p0, Lni;->a:I

    return-void
.end method

.method public constructor <init>(II)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lni;->c:Ljava/lang/Object;

    .line 6
    .line 7
    iput p1, p0, Lni;->b:I

    .line 8
    .line 9
    and-int/lit8 p2, p2, 0x7

    .line 10
    .line 11
    if-nez p2, :cond_0

    .line 12
    .line 13
    const/16 p2, 0x8

    .line 14
    .line 15
    :cond_0
    iput p2, p0, Lni;->a:I

    .line 16
    .line 17
    return-void
.end method

.method public constructor <init>(IILacxs;[B)V
    .locals 0

    .line 19
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput p1, p0, Lni;->a:I

    iput p2, p0, Lni;->b:I

    iput-object p3, p0, Lni;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(IILjava/lang/Object;)V
    .locals 0

    .line 20
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput p1, p0, Lni;->a:I

    iput p2, p0, Lni;->b:I

    iput-object p3, p0, Lni;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(ILjava/lang/String;I)V
    .locals 0

    .line 21
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput p1, p0, Lni;->b:I

    iput-object p2, p0, Lni;->c:Ljava/lang/Object;

    iput p3, p0, Lni;->a:I

    return-void
.end method

.method public constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 22
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lni;->c:Ljava/lang/Object;

    iput p2, p0, Lni;->a:I

    iput p3, p0, Lni;->b:I

    return-void
.end method

.method public constructor <init>([BII)V
    .locals 0

    .line 23
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lni;->c:Ljava/lang/Object;

    iput p2, p0, Lni;->a:I

    iput p3, p0, Lni;->b:I

    return-void
.end method


# virtual methods
.method public final a(Z)I
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget p0, p0, Lni;->b:I

    .line 4
    .line 5
    goto :goto_0

    .line 6
    :cond_0
    iget p0, p0, Lni;->a:I

    .line 7
    .line 8
    :goto_0
    return p0
.end method

.method public final b(I)F
    .locals 1

    .line 1
    invoke-virtual {p0}, Lni;->h()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    sub-int/2addr v0, p1

    .line 6
    iget p1, p0, Lni;->b:I

    .line 7
    .line 8
    iget p0, p0, Lni;->a:I

    .line 9
    .line 10
    sub-int/2addr p1, p0

    .line 11
    int-to-float p0, v0

    .line 12
    int-to-float p1, p1

    .line 13
    div-float/2addr p0, p1

    .line 14
    invoke-static {p0}, Lswv;->h(F)F

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    return p0
.end method

.method public final c(I)F
    .locals 1

    .line 1
    invoke-virtual {p0}, Lni;->i()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    sub-int/2addr p1, v0

    .line 6
    iget v0, p0, Lni;->b:I

    .line 7
    .line 8
    iget p0, p0, Lni;->a:I

    .line 9
    .line 10
    sub-int/2addr v0, p0

    .line 11
    int-to-float p0, p1

    .line 12
    int-to-float p1, v0

    .line 13
    div-float/2addr p0, p1

    .line 14
    invoke-static {p0}, Lswv;->h(F)F

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    return p0
.end method

.method public final d(I)I
    .locals 2

    .line 1
    invoke-virtual {p0}, Lni;->f()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    neg-int v0, v0

    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-static {v1, v0}, Ljava/lang/Math;->max(II)I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    invoke-virtual {p0}, Lni;->e()I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    invoke-virtual {p0}, Lni;->g()I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    invoke-static {v1, p0}, Ljava/lang/Math;->min(II)I

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    invoke-static {p1, v0, p0}, Lxku;->aA(III)I

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    return p0
.end method

.method public final e()I
    .locals 0

    .line 1
    iget-object p0, p0, Lni;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Landroid/view/View;

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/view/View;->getWidth()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final f()I
    .locals 1

    .line 1
    iget-object p0, p0, Lni;->c:Ljava/lang/Object;

    .line 2
    .line 3
    const/4 v0, 0x2

    .line 4
    new-array v0, v0, [I

    .line 5
    .line 6
    check-cast p0, Landroid/view/View;

    .line 7
    .line 8
    invoke-virtual {p0, v0}, Landroid/view/View;->getLocationInWindow([I)V

    .line 9
    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    aget p0, v0, p0

    .line 13
    .line 14
    return p0
.end method

.method public final g()I
    .locals 2

    .line 1
    iget-object p0, p0, Lni;->c:Ljava/lang/Object;

    .line 2
    .line 3
    const/4 v0, 0x2

    .line 4
    new-array v0, v0, [I

    .line 5
    .line 6
    check-cast p0, Landroid/view/View;

    .line 7
    .line 8
    invoke-virtual {p0, v0}, Landroid/view/View;->getLocationInWindow([I)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p0}, Landroid/view/View;->getRootView()Landroid/view/View;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    invoke-virtual {p0}, Landroid/view/View;->getWidth()I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    const/4 v1, 0x0

    .line 20
    aget v0, v0, v1

    .line 21
    .line 22
    sub-int/2addr p0, v0

    .line 23
    return p0
.end method

.method public final h()I
    .locals 1

    .line 1
    iget v0, p0, Lni;->b:I

    .line 2
    .line 3
    invoke-virtual {p0}, Lni;->f()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    sub-int/2addr v0, p0

    .line 8
    return v0
.end method

.method public final i()I
    .locals 1

    .line 1
    invoke-virtual {p0}, Lni;->g()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget p0, p0, Lni;->b:I

    .line 6
    .line 7
    sub-int/2addr v0, p0

    .line 8
    return v0
.end method

.method public final j(I)Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Lni;->h()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-ge p1, p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method

.method public final k(I)Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Lni;->i()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-le p1, p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method
