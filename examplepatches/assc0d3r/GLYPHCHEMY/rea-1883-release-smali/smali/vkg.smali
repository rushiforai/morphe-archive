.class public final Lvkg;
.super Lacrq;
.source "PG"


# direct methods
.method public constructor <init>(Labza;Labyz;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Lacrq;-><init>(Labza;Labyz;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method protected final synthetic a(Labza;Labyz;)Lacrs;
    .locals 0

    .line 1
    new-instance p0, Lvkg;

    .line 2
    .line 3
    invoke-direct {p0, p1, p2}, Lacrs;-><init>(Labza;Labyz;)V

    .line 4
    .line 5
    .line 6
    return-object p0
.end method

.method public final b(Lvko;)Lycb;
    .locals 2

    .line 1
    iget-object v0, p0, Lacrs;->a:Labza;

    .line 2
    .line 3
    invoke-static {}, Lvki;->l()Lacce;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    iget-object p0, p0, Lacrs;->b:Labyz;

    .line 8
    .line 9
    invoke-virtual {v0, v1, p0}, Labza;->b(Lacce;Labyz;)Lzwz;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    sget-object v0, Lacrz;->a:Labyy;

    .line 14
    .line 15
    new-instance v0, Lacru;

    .line 16
    .line 17
    invoke-direct {v0, p0}, Lacru;-><init>(Lzwz;)V

    .line 18
    .line 19
    .line 20
    new-instance v1, Lacry;

    .line 21
    .line 22
    invoke-direct {v1, v0}, Lacry;-><init>(Lacru;)V

    .line 23
    .line 24
    .line 25
    invoke-static {p0, p1, v1}, Lacrz;->c(Lzwz;Ljava/lang/Object;Lacrv;)V

    .line 26
    .line 27
    .line 28
    return-object v0
.end method
