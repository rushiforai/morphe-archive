.class final Lhnw;
.super Ljz;
.source "PG"


# instance fields
.field final synthetic a:Landroid/support/v7/widget/LinearLayoutManager;

.field final synthetic b:Lhob;


# direct methods
.method public constructor <init>(Lhob;Landroid/support/v7/widget/LinearLayoutManager;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lhnw;->a:Landroid/support/v7/widget/LinearLayoutManager;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhnw;->b:Lhob;

    .line 7
    .line 8
    invoke-direct {p0}, Ljz;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final aj(Landroid/support/v7/widget/RecyclerView;II)V
    .locals 2

    .line 1
    sget-object p1, Lime;->d:Lime;

    .line 2
    .line 3
    iget-object p2, p0, Lhnw;->a:Landroid/support/v7/widget/LinearLayoutManager;

    .line 4
    .line 5
    invoke-virtual {p2}, Landroid/support/v7/widget/LinearLayoutManager;->O()I

    .line 6
    .line 7
    .line 8
    move-result p3

    .line 9
    invoke-static {p3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 10
    .line 11
    .line 12
    move-result-object p3

    .line 13
    const/4 v0, 0x2

    .line 14
    new-array v0, v0, [Ljava/lang/Object;

    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    aput-object p3, v0, v1

    .line 18
    .line 19
    invoke-virtual {p2}, Landroid/support/v7/widget/LinearLayoutManager;->R()I

    .line 20
    .line 21
    .line 22
    move-result p3

    .line 23
    invoke-static {p3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 24
    .line 25
    .line 26
    move-result-object p3

    .line 27
    const/4 v1, 0x1

    .line 28
    aput-object p3, v0, v1

    .line 29
    .line 30
    iget-object p0, p0, Lhnw;->b:Lhob;

    .line 31
    .line 32
    iget-object p3, p0, Lhob;->f:Lqhw;

    .line 33
    .line 34
    invoke-interface {p3, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    iget-object p1, p0, Lhob;->a:Lhoa;

    .line 38
    .line 39
    new-instance p3, Lhnz;

    .line 40
    .line 41
    invoke-direct {p3, p1}, Lhnz;-><init>(Lhoa;)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {p2}, Landroid/support/v7/widget/LinearLayoutManager;->Q()I

    .line 45
    .line 46
    .line 47
    move-result p1

    .line 48
    invoke-virtual {p3, p1}, Lhnz;->d(I)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {p3}, Lhnz;->a()Lhoa;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    invoke-virtual {p0, p1}, Lhob;->i(Lhoa;)V

    .line 56
    .line 57
    .line 58
    return-void
.end method
