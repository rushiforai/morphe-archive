.class final Lhxs;
.super Lbwb;
.source "PG"


# instance fields
.field final synthetic a:Lhxt;


# direct methods
.method public constructor <init>(Lhxt;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhxs;->a:Lhxt;

    .line 5
    .line 6
    invoke-direct {p0}, Lbwb;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;)F
    .locals 0

    .line 1
    check-cast p1, Lhxt;

    .line 2
    .line 3
    iget p0, p1, Lhxt;->u:F

    .line 4
    .line 5
    return p0
.end method

.method public final bridge synthetic b(Ljava/lang/Object;F)V
    .locals 0

    .line 1
    check-cast p1, Lhxt;

    .line 2
    .line 3
    invoke-virtual {p1, p2}, Lhxt;->ae(F)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lhxs;->a:Lhxt;

    .line 7
    .line 8
    iget-object p0, p0, Lhxt;->q:Landroid/support/v7/widget/RecyclerView;

    .line 9
    .line 10
    if-eqz p0, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->P()V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method
