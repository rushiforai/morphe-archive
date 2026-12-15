.class public final Ladia;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladhe;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ladia;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Ladia;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget v0, p0, Ladia;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    check-cast p1, Lpjh;

    .line 6
    .line 7
    instance-of v0, p1, Lnyt;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    check-cast p1, Lnyt;

    .line 12
    .line 13
    iget-object p1, p1, Lnyt;->a:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p1, Lnbs;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 p1, 0x0

    .line 19
    :goto_0
    if-eqz p1, :cond_1

    .line 20
    .line 21
    iget-object p0, p0, Ladia;->a:Ljava/lang/Object;

    .line 22
    .line 23
    invoke-interface {p0, p1, p2}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    sget-object p1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    if-eq p0, p1, :cond_2

    .line 30
    .line 31
    :cond_1
    sget-object p0, Lactx;->a:Lactx;

    .line 32
    .line 33
    :cond_2
    return-object p0

    .line 34
    :cond_3
    iget-object p2, p0, Ladia;->a:Ljava/lang/Object;

    .line 35
    .line 36
    check-cast p2, Lacyx;

    .line 37
    .line 38
    iput-object p1, p2, Lacyx;->a:Ljava/lang/Object;

    .line 39
    .line 40
    new-instance p1, Ladji;

    .line 41
    .line 42
    invoke-direct {p1, p0}, Ladji;-><init>(Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    throw p1
.end method
