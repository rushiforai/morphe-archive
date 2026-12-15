.class public final Lbus;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# direct methods
.method public constructor <init>(Lacvx;)V
    .locals 1

    .line 1
    const/4 v0, 0x2

    .line 2
    invoke-direct {p0, v0, p1}, Lacws;-><init>(ILacvx;)V

    .line 3
    .line 4
    .line 5
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladhe;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    new-instance p0, Lbus;

    .line 6
    .line 7
    invoke-direct {p0, p2}, Lbus;-><init>(Lacvx;)V

    .line 8
    .line 9
    .line 10
    sget-object p1, Lactx;->a:Lactx;

    .line 11
    .line 12
    invoke-virtual {p0, p1}, Lbus;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    sget-object p0, Lactx;->a:Lactx;

    .line 5
    .line 6
    return-object p0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 0

    .line 1
    new-instance p0, Lbus;

    .line 2
    .line 3
    invoke-direct {p0, p2}, Lbus;-><init>(Lacvx;)V

    .line 4
    .line 5
    .line 6
    return-object p0
.end method
