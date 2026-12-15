.class public final Lhsf;
.super Lla;
.source "PG"


# instance fields
.field final synthetic i:Lhsn;


# direct methods
.method public constructor <init>(Lhsn;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhsf;->i:Lhsn;

    .line 5
    .line 6
    invoke-direct {p0}, Lla;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final k(Lku;Lcsb;Lcsb;)Z
    .locals 1

    .line 1
    iget-object v0, p0, Lhsf;->i:Lhsn;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lhsn;->i(Lku;)V

    .line 4
    .line 5
    .line 6
    invoke-super {p0, p1, p2, p3}, Lla;->k(Lku;Lcsb;Lcsb;)Z

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    return p0
.end method

.method public final l(Lku;Lku;Lcsb;Lcsb;)Z
    .locals 1

    .line 1
    iget-object v0, p0, Lhsf;->i:Lhsn;

    .line 2
    .line 3
    invoke-virtual {v0, p2}, Lhsn;->i(Lku;)V

    .line 4
    .line 5
    .line 6
    invoke-super {p0, p1, p2, p3, p4}, Lla;->l(Lku;Lku;Lcsb;Lcsb;)Z

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    return p0
.end method

.method public final q(Lku;IIII)Z
    .locals 1

    .line 1
    sget-object v0, Lhwk;->ah:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    iget-object p2, p1, Lku;->a:Landroid/view/View;

    .line 16
    .line 17
    int-to-float p3, p4

    .line 18
    invoke-virtual {p2, p3}, Landroid/view/View;->setX(F)V

    .line 19
    .line 20
    .line 21
    int-to-float p3, p5

    .line 22
    invoke-virtual {p2, p3}, Landroid/view/View;->setY(F)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {p0, p1}, Lka;->a(Lku;)V

    .line 26
    .line 27
    .line 28
    const/4 p0, 0x1

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    invoke-super/range {p0 .. p5}, Lla;->q(Lku;IIII)Z

    .line 31
    .line 32
    .line 33
    move-result p0

    .line 34
    :goto_0
    return p0
.end method
