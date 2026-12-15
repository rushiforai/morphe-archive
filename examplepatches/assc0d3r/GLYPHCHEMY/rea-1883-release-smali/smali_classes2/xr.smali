.class public final Lxr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lxr;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lxr;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    iget v0, p0, Lxr;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_0

    .line 10
    .line 11
    check-cast p1, Lactk;

    .line 12
    .line 13
    iget-object p1, p1, Lactk;->a:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p1, Ljava/lang/Float;

    .line 16
    .line 17
    iget-object p0, p0, Lxr;->a:Ljava/lang/Object;

    .line 18
    .line 19
    invoke-static {p1, p0}, Lzws;->K(Ljava/lang/Comparable;Ljava/lang/Comparable;)I

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    check-cast p1, Ljava/lang/Throwable;

    .line 29
    .line 30
    iget-object p0, p0, Lxr;->a:Ljava/lang/Object;

    .line 31
    .line 32
    const/4 p1, 0x0

    .line 33
    invoke-interface {p0, p1}, Lycb;->cancel(Z)Z

    .line 34
    .line 35
    .line 36
    sget-object p0, Lactx;->a:Lactx;

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_1
    check-cast p1, Ljava/lang/Throwable;

    .line 40
    .line 41
    iget-object p0, p0, Lxr;->a:Ljava/lang/Object;

    .line 42
    .line 43
    sget-object p1, Lactx;->a:Lactx;

    .line 44
    .line 45
    check-cast p0, Ladef;

    .line 46
    .line 47
    invoke-virtual {p0, p1}, Ladef;->S(Ljava/lang/Object;)Z

    .line 48
    .line 49
    .line 50
    move-object p0, p1

    .line 51
    goto :goto_0

    .line 52
    :cond_2
    check-cast p1, Ljava/lang/Throwable;

    .line 53
    .line 54
    if-eqz p1, :cond_3

    .line 55
    .line 56
    iget-object p0, p0, Lxr;->a:Ljava/lang/Object;

    .line 57
    .line 58
    check-cast p0, Ladby;

    .line 59
    .line 60
    invoke-static {p0, p1}, Ljz;->E(Ladby;Ljava/lang/Throwable;)V

    .line 61
    .line 62
    .line 63
    :cond_3
    sget-object p0, Lactx;->a:Lactx;

    .line 64
    .line 65
    :goto_0
    return-object p0
.end method
