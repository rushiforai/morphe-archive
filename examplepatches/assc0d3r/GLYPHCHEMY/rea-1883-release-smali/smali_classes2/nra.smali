.class final Lnra;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Logd;


# instance fields
.field final synthetic a:Lnrc;


# direct methods
.method public constructor <init>(Lnrc;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnra;->a:Lnrc;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final F(Loip;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lnra;->a:Lnrc;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lnrc;->w(Loip;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final G(Loip;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lnra;->a:Lnrc;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lnrc;->w(Loip;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final I(Landroid/view/View;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic J()V
    .locals 0

    .line 1
    return-void
.end method

.method public final l(II)V
    .locals 0

    .line 1
    iget-object p0, p0, Lnra;->a:Lnrc;

    .line 2
    .line 3
    iget-object p0, p0, Lnrc;->c:Landroid/support/v7/widget/RecyclerView;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/RecyclerView;->ad(I)V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final o(I)V
    .locals 0

    .line 1
    return-void
.end method
