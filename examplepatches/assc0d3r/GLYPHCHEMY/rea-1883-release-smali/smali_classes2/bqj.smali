.class public final Lbqj;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lbqj;


# instance fields
.field public final b:Lbqg;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x22

    .line 4
    .line 5
    if-lt v0, v1, :cond_0

    .line 6
    .line 7
    sget-object v0, Lbqe;->g:Lbqj;

    .line 8
    .line 9
    sput-object v0, Lbqj;->a:Lbqj;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 13
    .line 14
    const/16 v1, 0x1e

    .line 15
    .line 16
    if-lt v0, v1, :cond_1

    .line 17
    .line 18
    sget-object v0, Lbqc;->f:Lbqj;

    .line 19
    .line 20
    sput-object v0, Lbqj;->a:Lbqj;

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_1
    sget-object v0, Lbqg;->h:Lbqj;

    .line 24
    .line 25
    sput-object v0, Lbqj;->a:Lbqj;

    .line 26
    .line 27
    :goto_0
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 90
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Lbqg;

    invoke-direct {v0, p0}, Lbqg;-><init>(Lbqj;)V

    iput-object v0, p0, Lbqj;->b:Lbqg;

    return-void
.end method

.method private constructor <init>(Landroid/view/WindowInsets;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 5
    .line 6
    const/16 v1, 0x23

    .line 7
    .line 8
    if-lt v0, v1, :cond_0

    .line 9
    .line 10
    new-instance v0, Lbqf;

    .line 11
    .line 12
    invoke-direct {v0, p0, p1}, Lbqf;-><init>(Lbqj;Landroid/view/WindowInsets;)V

    .line 13
    .line 14
    .line 15
    iput-object v0, p0, Lbqj;->b:Lbqg;

    .line 16
    .line 17
    goto :goto_1

    .line 18
    :cond_0
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 19
    .line 20
    const/16 v1, 0x22

    .line 21
    .line 22
    if-lt v0, v1, :cond_1

    .line 23
    .line 24
    new-instance v0, Lbqe;

    .line 25
    .line 26
    invoke-direct {v0, p0, p1}, Lbqe;-><init>(Lbqj;Landroid/view/WindowInsets;)V

    .line 27
    .line 28
    .line 29
    iput-object v0, p0, Lbqj;->b:Lbqg;

    .line 30
    .line 31
    goto :goto_1

    .line 32
    :cond_1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 33
    .line 34
    const/16 v1, 0x1f

    .line 35
    .line 36
    if-lt v0, v1, :cond_2

    .line 37
    .line 38
    new-instance v0, Lbqd;

    .line 39
    .line 40
    invoke-direct {v0, p0, p1}, Lbqd;-><init>(Lbqj;Landroid/view/WindowInsets;)V

    .line 41
    .line 42
    .line 43
    iput-object v0, p0, Lbqj;->b:Lbqg;

    .line 44
    .line 45
    goto :goto_1

    .line 46
    :cond_2
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 47
    .line 48
    const/16 v1, 0x1e

    .line 49
    .line 50
    if-lt v0, v1, :cond_3

    .line 51
    .line 52
    new-instance v0, Lbqc;

    .line 53
    .line 54
    invoke-direct {v0, p0, p1}, Lbqc;-><init>(Lbqj;Landroid/view/WindowInsets;)V

    .line 55
    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_3
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 59
    .line 60
    const/16 v1, 0x1d

    .line 61
    .line 62
    if-lt v0, v1, :cond_4

    .line 63
    .line 64
    new-instance v0, Lbqb;

    .line 65
    .line 66
    invoke-direct {v0, p0, p1}, Lbqb;-><init>(Lbqj;Landroid/view/WindowInsets;)V

    .line 67
    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_4
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 71
    .line 72
    const/16 v1, 0x1c

    .line 73
    .line 74
    if-lt v0, v1, :cond_5

    .line 75
    .line 76
    new-instance v0, Lbqa;

    .line 77
    .line 78
    invoke-direct {v0, p0, p1}, Lbqa;-><init>(Lbqj;Landroid/view/WindowInsets;)V

    .line 79
    .line 80
    .line 81
    goto :goto_0

    .line 82
    :cond_5
    new-instance v0, Lbpz;

    .line 83
    .line 84
    invoke-direct {v0, p0, p1}, Lbpz;-><init>(Lbqj;Landroid/view/WindowInsets;)V

    .line 85
    .line 86
    .line 87
    :goto_0
    iput-object v0, p0, Lbqj;->b:Lbqg;

    .line 88
    .line 89
    :goto_1
    return-void
.end method

.method static i(Lbkz;IIII)Lbkz;
    .locals 5

    .line 1
    iget v0, p0, Lbkz;->b:I

    .line 2
    .line 3
    sub-int/2addr v0, p1

    .line 4
    const/4 v1, 0x0

    .line 5
    invoke-static {v1, v0}, Ljava/lang/Math;->max(II)I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    iget v2, p0, Lbkz;->c:I

    .line 10
    .line 11
    sub-int/2addr v2, p2

    .line 12
    invoke-static {v1, v2}, Ljava/lang/Math;->max(II)I

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    iget v3, p0, Lbkz;->d:I

    .line 17
    .line 18
    sub-int/2addr v3, p3

    .line 19
    invoke-static {v1, v3}, Ljava/lang/Math;->max(II)I

    .line 20
    .line 21
    .line 22
    move-result v3

    .line 23
    iget v4, p0, Lbkz;->e:I

    .line 24
    .line 25
    sub-int/2addr v4, p4

    .line 26
    invoke-static {v1, v4}, Ljava/lang/Math;->max(II)I

    .line 27
    .line 28
    .line 29
    move-result v1

    .line 30
    if-ne v0, p1, :cond_0

    .line 31
    .line 32
    if-ne v2, p2, :cond_0

    .line 33
    .line 34
    if-ne v3, p3, :cond_0

    .line 35
    .line 36
    if-eq v1, p4, :cond_1

    .line 37
    .line 38
    :cond_0
    invoke-static {v0, v2, v3, v1}, Lbkz;->e(IIII)Lbkz;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    :cond_1
    return-object p0
.end method

.method public static n(Landroid/view/WindowInsets;Landroid/view/View;)Lbqj;
    .locals 1

    .line 1
    new-instance v0, Lbqj;

    .line 2
    .line 3
    invoke-static {p0}, Lbou;->m(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {v0, p0}, Lbqj;-><init>(Landroid/view/WindowInsets;)V

    .line 7
    .line 8
    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    invoke-virtual {p1}, Landroid/view/View;->isAttachedToWindow()Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    sget-object p0, Lboz;->a:[I

    .line 18
    .line 19
    invoke-static {p1}, Lboq;->a(Landroid/view/View;)Lbqj;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-virtual {v0, p0}, Lbqj;->q(Lbqj;)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {p1}, Landroid/view/View;->getRootView()Landroid/view/View;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    invoke-virtual {v0, p0}, Lbqj;->o(Landroid/view/View;)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {p1}, Landroid/view/View;->getWindowSystemUiVisibility()I

    .line 34
    .line 35
    .line 36
    move-result p0

    .line 37
    iget-object p1, v0, Lbqj;->b:Lbqg;

    .line 38
    .line 39
    invoke-virtual {p1, p0}, Lbqg;->o(I)V

    .line 40
    .line 41
    .line 42
    :cond_0
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation

    .line 1
    iget-object p0, p0, Lbqj;->b:Lbqg;

    .line 2
    .line 3
    invoke-virtual {p0}, Lbqg;->d()Lbkz;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    iget p0, p0, Lbkz;->e:I

    .line 8
    .line 9
    return p0
.end method

.method public final b()I
    .locals 0
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation

    .line 1
    iget-object p0, p0, Lbqj;->b:Lbqg;

    .line 2
    .line 3
    invoke-virtual {p0}, Lbqg;->d()Lbkz;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    iget p0, p0, Lbkz;->b:I

    .line 8
    .line 9
    return p0
.end method

.method public final c()I
    .locals 0
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation

    .line 1
    iget-object p0, p0, Lbqj;->b:Lbqg;

    .line 2
    .line 3
    invoke-virtual {p0}, Lbqg;->d()Lbkz;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    iget p0, p0, Lbkz;->d:I

    .line 8
    .line 9
    return p0
.end method

.method public final d()I
    .locals 0
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation

    .line 1
    iget-object p0, p0, Lbqj;->b:Lbqg;

    .line 2
    .line 3
    invoke-virtual {p0}, Lbqg;->d()Lbkz;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    iget p0, p0, Lbkz;->c:I

    .line 8
    .line 9
    return p0
.end method

.method public final e()Landroid/view/WindowInsets;
    .locals 1

    .line 1
    iget-object p0, p0, Lbqj;->b:Lbqg;

    .line 2
    .line 3
    instance-of v0, p0, Lbpy;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p0, Lbpy;

    .line 8
    .line 9
    iget-object p0, p0, Lbpy;->a:Landroid/view/WindowInsets;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    return-object p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    if-ne p0, p1, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x1

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    instance-of v0, p1, Lbqj;

    .line 6
    .line 7
    if-nez v0, :cond_1

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_1
    check-cast p1, Lbqj;

    .line 12
    .line 13
    iget-object p0, p0, Lbqj;->b:Lbqg;

    .line 14
    .line 15
    iget-object p1, p1, Lbqj;->b:Lbqg;

    .line 16
    .line 17
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    :goto_0
    return p0
.end method

.method public final f(I)Lbkz;
    .locals 0

    .line 1
    iget-object p0, p0, Lbqj;->b:Lbqg;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lbqg;->a(I)Lbkz;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final g(I)Lbkz;
    .locals 0

    .line 1
    iget-object p0, p0, Lbqj;->b:Lbqg;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lbqg;->c(I)Lbkz;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final h()Lbkz;
    .locals 0
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation

    .line 1
    iget-object p0, p0, Lbqj;->b:Lbqg;

    .line 2
    .line 3
    invoke-virtual {p0}, Lbqg;->t()Lbkz;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final hashCode()I
    .locals 0

    .line 1
    iget-object p0, p0, Lbqj;->b:Lbqg;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    invoke-virtual {p0}, Lbqg;->hashCode()I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    :goto_0
    return p0
.end method

.method public final j()Lbqj;
    .locals 0
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation

    .line 1
    iget-object p0, p0, Lbqj;->b:Lbqg;

    .line 2
    .line 3
    invoke-virtual {p0}, Lbqg;->z()Lbqj;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final k()Lbqj;
    .locals 0
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation

    .line 1
    iget-object p0, p0, Lbqj;->b:Lbqg;

    .line 2
    .line 3
    invoke-virtual {p0}, Lbqg;->u()Lbqj;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final l()Lbqj;
    .locals 0
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation

    .line 1
    iget-object p0, p0, Lbqj;->b:Lbqg;

    .line 2
    .line 3
    invoke-virtual {p0}, Lbqg;->v()Lbqj;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final m(IIII)Lbqj;
    .locals 0

    .line 1
    iget-object p0, p0, Lbqj;->b:Lbqg;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2, p3, p4}, Lbqg;->e(IIII)Lbqj;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method final o(Landroid/view/View;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lbqj;->b:Lbqg;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lbqg;->h(Landroid/view/View;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, p1}, Lbqg;->i(Landroid/view/View;)V

    .line 7
    .line 8
    .line 9
    invoke-virtual {p0}, Lbqg;->j()V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method final p([Lbkz;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lbqj;->b:Lbqg;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lbqg;->l([Lbkz;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method final q(Lbqj;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lbqj;->b:Lbqg;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lbqg;->n(Lbqj;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method final r([[Landroid/graphics/Rect;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lbqj;->b:Lbqg;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lbqg;->p([[Landroid/graphics/Rect;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method final s([[Landroid/graphics/Rect;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lbqj;->b:Lbqg;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lbqg;->q([[Landroid/graphics/Rect;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final t()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lbqj;->b:Lbqg;

    .line 2
    .line 3
    invoke-virtual {p0}, Lbqg;->x()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method final u()V
    .locals 1

    .line 1
    iget-object p0, p0, Lbqj;->b:Lbqg;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-virtual {p0, v0}, Lbqg;->k(Lbnn;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method
