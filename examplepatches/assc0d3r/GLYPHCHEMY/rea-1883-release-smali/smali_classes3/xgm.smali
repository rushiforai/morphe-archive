.class final Lxgm;
.super Lxgl;
.source "PG"


# virtual methods
.method public final a(I)I
    .locals 0

    .line 1
    and-int/lit8 p0, p1, -0x80

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/16 p1, 0x80

    .line 6
    .line 7
    :cond_0
    return p1
.end method

.method public final c()I
    .locals 0

    .line 1
    const/16 p0, 0x81

    .line 2
    .line 3
    return p0
.end method
