.class final Lvbj;
.super Lvbu;
.source "PG"


# instance fields
.field private final c:D

.field private final d:Lvbb;


# direct methods
.method public constructor <init>(Ladql;D)V
    .locals 2

    .line 1
    invoke-static {p1}, Lvbs;->b(Ladql;)Lvbs;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget v1, v0, Lvbs;->c:I

    .line 6
    .line 7
    if-lez v1, :cond_0

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 v1, 0x0

    .line 12
    :goto_0
    invoke-direct {p0, v1, p1}, Lvbu;-><init>(ZLadql;)V

    .line 13
    .line 14
    .line 15
    iput-wide p2, p0, Lvbj;->c:D

    .line 16
    .line 17
    new-instance v1, Lvbb;

    .line 18
    .line 19
    invoke-virtual {v0, p2, p3}, Lvbs;->c(D)Z

    .line 20
    .line 21
    .line 22
    move-result p2

    .line 23
    invoke-direct {v1, p1, p2}, Lvbb;-><init>(Ladql;Z)V

    .line 24
    .line 25
    .line 26
    iput-object v1, p0, Lvbj;->d:Lvbb;

    .line 27
    .line 28
    return-void
.end method


# virtual methods
.method public final b(Lvbs;)Ladql;
    .locals 2

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Lvbj;->d:Lvbb;

    .line 4
    .line 5
    const/4 p1, 0x0

    .line 6
    invoke-virtual {p0, p1}, Lvbb;->c(Lvbs;)Ladql;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    iget-wide v0, p0, Lvbj;->c:D

    .line 12
    .line 13
    invoke-virtual {p1, v0, v1}, Lvbs;->c(D)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    invoke-virtual {p0, p1}, Lvbu;->f(Lvbs;)Ladql;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    invoke-virtual {p0}, Lvbu;->e()Ladql;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    :goto_0
    return-object p0
.end method

.method public final d(Ljava/lang/String;)Lvbs;
    .locals 0

    .line 1
    iget-object p0, p0, Lvbj;->d:Lvbb;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lvbu;->a(Ljava/lang/String;)Lvbs;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
