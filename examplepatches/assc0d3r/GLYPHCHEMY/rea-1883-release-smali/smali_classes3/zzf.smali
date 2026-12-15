.class public final Lzzf;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method public static a(Laazg;Laazg;)I
    .locals 4

    .line 1
    invoke-static {p0}, Labak;->f(Laazg;)V

    .line 2
    .line 3
    .line 4
    invoke-static {p1}, Labak;->f(Laazg;)V

    .line 5
    .line 6
    .line 7
    iget-wide v0, p0, Laazg;->b:J

    .line 8
    .line 9
    iget-wide v2, p1, Laazg;->b:J

    .line 10
    .line 11
    invoke-static {v0, v1, v2, v3}, Ljava/lang/Long;->compare(JJ)I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-nez v0, :cond_0

    .line 16
    .line 17
    iget p0, p0, Laazg;->c:I

    .line 18
    .line 19
    iget p1, p1, Laazg;->c:I

    .line 20
    .line 21
    invoke-static {p0, p1}, Ljava/lang/Integer;->compare(II)I

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    :cond_0
    return v0
.end method

.method public static final synthetic b(Laawz;)Laaqg;
    .locals 1

    .line 1
    const-string v0, "builder"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v0, Laaqg;

    .line 7
    .line 8
    invoke-direct {v0, p0}, Laaqg;-><init>(Laawz;)V

    .line 9
    .line 10
    .line 11
    return-object v0
.end method

.method public static final synthetic c(Laawz;)Laaqg;
    .locals 1

    .line 1
    const-string v0, "builder"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v0, Laaqg;

    .line 7
    .line 8
    invoke-direct {v0, p0}, Laaqg;-><init>(Laawz;)V

    .line 9
    .line 10
    .line 11
    return-object v0
.end method
