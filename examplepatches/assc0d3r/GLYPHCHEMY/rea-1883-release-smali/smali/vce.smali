.class public final Lvce;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final a:Labug;

.field private final b:Labug;


# direct methods
.method public constructor <init>(Labug;Labug;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lvce;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Lvce;->b:Labug;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/String;
    .locals 4

    .line 1
    iget-object v0, p0, Lvce;->a:Labug;

    .line 2
    .line 3
    check-cast v0, Leud;

    .line 4
    .line 5
    invoke-virtual {v0}, Leud;->a()Lwrk;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iget-object p0, p0, Lvce;->b:Labug;

    .line 10
    .line 11
    check-cast p0, Leud;

    .line 12
    .line 13
    invoke-virtual {p0}, Leud;->a()Lwrk;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    check-cast p0, Lwrt;

    .line 18
    .line 19
    iget-object p0, p0, Lwrt;->a:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast p0, Laavm;

    .line 22
    .line 23
    check-cast v0, Lwrt;

    .line 24
    .line 25
    iget-object p0, v0, Lwrt;->a:Ljava/lang/Object;

    .line 26
    .line 27
    check-cast p0, Ljava/lang/String;

    .line 28
    .line 29
    sget-object v0, Labqi;->a:Labqi;

    .line 30
    .line 31
    if-eqz v0, :cond_0

    .line 32
    .line 33
    invoke-virtual {v0}, Labqi;->b()Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 38
    .line 39
    .line 40
    move-result v1

    .line 41
    const-string v2, "gboard_android"

    .line 42
    .line 43
    const-string v3, "Inconsistent Primes log sources configured: %s from mobile spec %s != provided %s"

    .line 44
    .line 45
    invoke-static {v1, v3, v0, v2, p0}, Lwcs;->br(ZLjava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 46
    .line 47
    .line 48
    invoke-static {v0}, Lzws;->l(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    return-object v0

    .line 52
    :cond_0
    new-instance p0, Ljava/util/NoSuchElementException;

    .line 53
    .line 54
    invoke-direct {p0}, Ljava/util/NoSuchElementException;-><init>()V

    .line 55
    .line 56
    .line 57
    throw p0
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lvce;->a()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
