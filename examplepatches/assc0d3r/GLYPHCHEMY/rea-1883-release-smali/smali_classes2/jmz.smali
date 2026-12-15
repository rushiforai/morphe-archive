.class public final Ljmz;
.super Ljz;
.source "PG"


# instance fields
.field private final a:I

.field private final b:I


# direct methods
.method public constructor <init>(II)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljz;-><init>()V

    .line 2
    .line 3
    .line 4
    iput p1, p0, Ljmz;->a:I

    .line 5
    .line 6
    iput p2, p0, Ljmz;->b:I

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Landroid/graphics/Rect;Landroid/view/View;Landroid/support/v7/widget/RecyclerView;Lkr;)V
    .locals 2

    .line 1
    invoke-virtual {p2}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    check-cast p2, Lld;

    .line 6
    .line 7
    if-eqz p2, :cond_3

    .line 8
    .line 9
    invoke-virtual {p2}, Lld;->e()I

    .line 10
    .line 11
    .line 12
    move-result p3

    .line 13
    iget p4, p0, Ljmz;->b:I

    .line 14
    .line 15
    invoke-virtual {p2}, Lke;->a()I

    .line 16
    .line 17
    .line 18
    move-result p2

    .line 19
    const/4 v0, 0x0

    .line 20
    if-nez p3, :cond_0

    .line 21
    .line 22
    move v1, v0

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    iget v1, p0, Ljmz;->a:I

    .line 25
    .line 26
    :goto_0
    if-ge p2, p4, :cond_1

    .line 27
    .line 28
    move p2, v0

    .line 29
    goto :goto_1

    .line 30
    :cond_1
    iget p2, p0, Ljmz;->a:I

    .line 31
    .line 32
    :goto_1
    add-int/lit8 p4, p4, -0x1

    .line 33
    .line 34
    if-eq p3, p4, :cond_2

    .line 35
    .line 36
    iget v0, p0, Ljmz;->a:I

    .line 37
    .line 38
    :cond_2
    iget p0, p0, Ljmz;->a:I

    .line 39
    .line 40
    invoke-virtual {p1, v1, p2, v0, p0}, Landroid/graphics/Rect;->set(IIII)V

    .line 41
    .line 42
    .line 43
    :cond_3
    return-void
.end method
