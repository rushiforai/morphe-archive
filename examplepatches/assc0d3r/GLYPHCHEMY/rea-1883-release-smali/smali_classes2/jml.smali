.class final Ljml;
.super Ljz;
.source "PG"


# instance fields
.field final synthetic a:Ljmo;


# direct methods
.method public constructor <init>(Ljmo;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljml;->a:Ljmo;

    .line 5
    .line 6
    invoke-direct {p0}, Ljz;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final aj(Landroid/support/v7/widget/RecyclerView;II)V
    .locals 0

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    if-eqz p3, :cond_1

    .line 4
    .line 5
    :cond_0
    iget-object p0, p0, Ljml;->a:Ljmo;

    .line 6
    .line 7
    const/4 p2, 0x1

    .line 8
    invoke-virtual {p0, p2}, Ljmo;->z(Z)V

    .line 9
    .line 10
    .line 11
    iget p1, p1, Landroid/support/v7/widget/RecyclerView;->C:I

    .line 12
    .line 13
    const/4 p2, 0x2

    .line 14
    if-eq p1, p2, :cond_1

    .line 15
    .line 16
    invoke-virtual {p0}, Ljmo;->i()V

    .line 17
    .line 18
    .line 19
    :cond_1
    return-void
.end method

.method public final o(Landroid/support/v7/widget/RecyclerView;I)V
    .locals 0

    .line 1
    const/4 p1, 0x1

    .line 2
    if-ne p2, p1, :cond_0

    .line 3
    .line 4
    iget-object p0, p0, Ljml;->a:Ljmo;

    .line 5
    .line 6
    const/4 p1, -0x1

    .line 7
    iput p1, p0, Ljmo;->r:I

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    if-nez p2, :cond_1

    .line 11
    .line 12
    iget-object p0, p0, Ljml;->a:Ljmo;

    .line 13
    .line 14
    invoke-virtual {p0, p1}, Ljmo;->z(Z)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {p0}, Ljmo;->i()V

    .line 18
    .line 19
    .line 20
    :cond_1
    :goto_0
    return-void
.end method
