.class public final synthetic Lrnn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxx;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lrnn;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget p0, p0, Lrnn;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_2

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_1

    .line 7
    .line 8
    const/4 p1, 0x2

    .line 9
    if-eq p0, p1, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    check-cast p2, Lzsl;

    .line 14
    .line 15
    check-cast p3, Lzsl;

    .line 16
    .line 17
    const-string p0, "start"

    .line 18
    .line 19
    invoke-static {p2, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    const-string p0, "end"

    .line 23
    .line 24
    invoke-static {p3, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    new-instance p0, Lzsg;

    .line 28
    .line 29
    sget-object p1, Lactx;->a:Lactx;

    .line 30
    .line 31
    invoke-direct {p0, p1, p2, p3}, Lzsg;-><init>(Ljava/lang/Object;Lzsl;Lzsl;)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_1
    new-instance p0, Lawz;

    .line 36
    .line 37
    check-cast p1, Lalf;

    .line 38
    .line 39
    check-cast p2, Lale;

    .line 40
    .line 41
    check-cast p3, Lale;

    .line 42
    .line 43
    invoke-direct {p0, p1, p2, p3}, Lawz;-><init>(Lalf;Lale;Lale;)V

    .line 44
    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_2
    check-cast p1, Ljava/lang/Integer;

    .line 48
    .line 49
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 50
    .line 51
    .line 52
    check-cast p2, Ljava/lang/Integer;

    .line 53
    .line 54
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    .line 55
    .line 56
    .line 57
    check-cast p3, Ljava/lang/Integer;

    .line 58
    .line 59
    invoke-virtual {p3}, Ljava/lang/Integer;->intValue()I

    .line 60
    .line 61
    .line 62
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 63
    .line 64
    :goto_0
    return-object p0
.end method
