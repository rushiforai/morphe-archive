.class final Ladbv;
.super Laddv;
.source "PG"


# instance fields
.field public final a:Ladbs;


# direct methods
.method public constructor <init>(Ladbs;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Laddv;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ladbv;->a:Ladbs;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 4

    .line 1
    iget-object p1, p0, Ladbv;->a:Ladbs;

    .line 2
    .line 3
    invoke-virtual {p0}, Laddv;->e()Ladef;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-virtual {p1, p0}, Ladbs;->s(Ladds;)Ljava/lang/Throwable;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-virtual {p1}, Ladbs;->E()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_2

    .line 16
    .line 17
    iget-object v0, p1, Ladbs;->a:Lacvx;

    .line 18
    .line 19
    if-nez v0, :cond_0

    .line 20
    .line 21
    const-string v1, "null cannot be cast to non-null type kotlinx.coroutines.internal.DispatchedContinuation<*>"

    .line 22
    .line 23
    invoke-static {v1}, Lacyo;->h(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    :cond_0
    check-cast v0, Ladlf;

    .line 27
    .line 28
    iget-object v0, v0, Ladlf;->f:Ladbg;

    .line 29
    .line 30
    :goto_0
    iget-object v1, v0, Ladbg;->a:Ljava/lang/Object;

    .line 31
    .line 32
    sget-object v2, Ladlg;->b:Ladme;

    .line 33
    .line 34
    invoke-static {v1, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    if-eqz v3, :cond_1

    .line 39
    .line 40
    invoke-virtual {v0, v2, p0}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 41
    .line 42
    .line 43
    move-result v1

    .line 44
    if-eqz v1, :cond_3

    .line 45
    .line 46
    goto :goto_1

    .line 47
    :cond_1
    instance-of v2, v1, Ljava/lang/Throwable;

    .line 48
    .line 49
    if-nez v2, :cond_4

    .line 50
    .line 51
    const/4 v2, 0x0

    .line 52
    invoke-virtual {v0, v1, v2}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 53
    .line 54
    .line 55
    move-result v1

    .line 56
    if-eqz v1, :cond_3

    .line 57
    .line 58
    :cond_2
    invoke-virtual {p1, p0}, Ladbs;->m(Ljava/lang/Throwable;)V

    .line 59
    .line 60
    .line 61
    invoke-virtual {p1}, Ladbs;->z()V

    .line 62
    .line 63
    .line 64
    goto :goto_1

    .line 65
    :cond_3
    goto :goto_0

    .line 66
    :cond_4
    :goto_1
    return-void
.end method

.method public final b()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
