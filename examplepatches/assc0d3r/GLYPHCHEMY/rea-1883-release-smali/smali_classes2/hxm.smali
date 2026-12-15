.class final Lhxm;
.super Lkn;
.source "PG"


# instance fields
.field final synthetic a:Landroid/support/v7/widget/RecyclerView;

.field final synthetic b:Lhxp;


# direct methods
.method public constructor <init>(Lhxp;Landroid/support/v7/widget/RecyclerView;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lhxm;->a:Landroid/support/v7/widget/RecyclerView;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhxm;->b:Lhxp;

    .line 7
    .line 8
    invoke-direct {p0}, Lkn;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final k(Landroid/view/MotionEvent;)Z
    .locals 4

    .line 1
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getAction()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x1

    .line 6
    if-ne v0, v1, :cond_2

    .line 7
    .line 8
    iget-object v0, p0, Lhxm;->b:Lhxp;

    .line 9
    .line 10
    invoke-virtual {v0}, Lhxp;->f()Z

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    if-eqz v2, :cond_2

    .line 15
    .line 16
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    float-to-int v2, v2

    .line 21
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getY()F

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    float-to-int p1, p1

    .line 26
    iget-object p0, p0, Lhxm;->a:Landroid/support/v7/widget/RecyclerView;

    .line 27
    .line 28
    iget-object p0, p0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 29
    .line 30
    instance-of v3, p0, Landroid/support/v7/widget/LinearLayoutManager;

    .line 31
    .line 32
    if-eqz v3, :cond_0

    .line 33
    .line 34
    check-cast p0, Landroid/support/v7/widget/LinearLayoutManager;

    .line 35
    .line 36
    invoke-virtual {p0}, Landroid/support/v7/widget/LinearLayoutManager;->P()I

    .line 37
    .line 38
    .line 39
    move-result p0

    .line 40
    iput p0, v0, Lhxp;->s:I

    .line 41
    .line 42
    :cond_0
    iget-object p0, v0, Lhxp;->d:Landroid/graphics/Rect;

    .line 43
    .line 44
    invoke-virtual {p0, v2, p1}, Landroid/graphics/Rect;->contains(II)Z

    .line 45
    .line 46
    .line 47
    move-result p0

    .line 48
    if-eqz p0, :cond_1

    .line 49
    .line 50
    invoke-virtual {v0}, Lhxp;->k()Z

    .line 51
    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_1
    iget-object p0, v0, Lhxp;->e:Landroid/graphics/Rect;

    .line 55
    .line 56
    invoke-virtual {p0, v2, p1}, Landroid/graphics/Rect;->contains(II)Z

    .line 57
    .line 58
    .line 59
    move-result p0

    .line 60
    if-eqz p0, :cond_2

    .line 61
    .line 62
    invoke-virtual {v0}, Lhxp;->i()Z

    .line 63
    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_2
    const/4 v1, 0x0

    .line 67
    :goto_0
    return v1
.end method
