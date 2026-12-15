.class public final Leuy;
.super Lpjy;
.source "PG"


# instance fields
.field public final synthetic a:Leva;


# direct methods
.method public constructor <init>(Leva;Lpki;Ljava/util/function/Supplier;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Leuy;->a:Leva;

    .line 5
    .line 6
    invoke-direct {p0, p2, p3}, Lpjy;-><init>(Lpki;Ljava/util/function/Supplier;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Z)I
    .locals 1

    .line 1
    iget-object v0, p0, Leuy;->a:Leva;

    .line 2
    .line 3
    invoke-virtual {v0}, Leva;->L()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    const/4 p0, -0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-super {p0, p1}, Lpjy;->a(Z)I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    :goto_0
    return p0
.end method

.method public final b()I
    .locals 6

    .line 1
    iget-object v0, p0, Leuy;->a:Leva;

    .line 2
    .line 3
    invoke-virtual {v0}, Leva;->L()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, -0x1

    .line 8
    if-nez v0, :cond_1

    .line 9
    .line 10
    sget-object v0, Lpjy;->b:Lomh;

    .line 11
    .line 12
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Ljava/lang/Long;

    .line 17
    .line 18
    invoke-virtual {v0}, Ljava/lang/Long;->intValue()I

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-lez v0, :cond_0

    .line 23
    .line 24
    invoke-static {}, Ltsh;->x()Ltsh;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    iget-object p0, p0, Ltsh;->c:Landroid/graphics/Rect;

    .line 29
    .line 30
    iget p0, p0, Landroid/graphics/Rect;->bottom:I

    .line 31
    .line 32
    sub-int v1, v0, p0

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    iget-object v0, p0, Lpjy;->c:Lpki;

    .line 36
    .line 37
    invoke-virtual {v0}, Lpki;->T()Landroid/content/Context;

    .line 38
    .line 39
    .line 40
    move-result-object v2

    .line 41
    invoke-virtual {v0}, Lpki;->isFullscreenMode()Z

    .line 42
    .line 43
    .line 44
    move-result v0

    .line 45
    invoke-static {v2, v0}, Lpjy;->g(Landroid/content/Context;Z)I

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    const/4 v2, 0x1

    .line 50
    new-array v3, v2, [Lqgi;

    .line 51
    .line 52
    const/4 v4, 0x0

    .line 53
    sget-object v5, Lqgi;->a:Lqgi;

    .line 54
    .line 55
    aput-object v5, v3, v4

    .line 56
    .line 57
    invoke-virtual {p0, v3, v2}, Lpjy;->f([Lqgi;Z)I

    .line 58
    .line 59
    .line 60
    move-result p0

    .line 61
    if-lez p0, :cond_1

    .line 62
    .line 63
    if-lez v0, :cond_1

    .line 64
    .line 65
    add-int v1, p0, v0

    .line 66
    .line 67
    :cond_1
    :goto_0
    return v1
.end method
