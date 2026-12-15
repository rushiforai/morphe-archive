.class final Lecg;
.super Lecl;
.source "PG"


# virtual methods
.method public final a(IIII)F
    .locals 0

    .line 1
    sget-object p0, Lecg;->b:Lecl;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2, p3, p4}, Lecl;->a(IIII)F

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    const/high16 p1, 0x3f800000    # 1.0f

    .line 8
    .line 9
    invoke-static {p1, p0}, Ljava/lang/Math;->min(FF)F

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method public final b(IIII)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2, p3, p4}, Lecg;->a(IIII)F

    .line 2
    .line 3
    .line 4
    return-void
.end method
