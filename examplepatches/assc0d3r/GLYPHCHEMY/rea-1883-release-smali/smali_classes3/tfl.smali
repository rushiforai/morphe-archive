.class public final synthetic Ltfl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxh;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ltfl;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ltfl;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 2

    .line 1
    iget v0, p0, Ltfl;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    packed-switch v0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Ltfl;->a:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast p0, Ladwx;

    .line 10
    .line 11
    const/4 v0, 0x2

    .line 12
    invoke-virtual {p0, v1, v0, v1}, Ladwx;->i(ZII)V

    .line 13
    .line 14
    .line 15
    sget-object p0, Lactx;->a:Lactx;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :pswitch_0
    iget-object p0, p0, Ltfl;->a:Ljava/lang/Object;

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :pswitch_1
    iget-object p0, p0, Ltfl;->a:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast p0, Lzwz;

    .line 24
    .line 25
    invoke-virtual {p0}, Lzwz;->y()Z

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    goto :goto_0

    .line 34
    :pswitch_2
    sget-object v0, Lywi;->a:Lywi;

    .line 35
    .line 36
    iget-object p0, p0, Ltfl;->a:Ljava/lang/Object;

    .line 37
    .line 38
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    const-string v0, "get(...)"

    .line 43
    .line 44
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    check-cast p0, Lj$/util/Optional;

    .line 48
    .line 49
    invoke-static {p0}, Lacyo;->E(Lj$/util/Optional;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    check-cast p0, Lywk;

    .line 54
    .line 55
    goto :goto_0

    .line 56
    :pswitch_3
    iget-object p0, p0, Ltfl;->a:Ljava/lang/Object;

    .line 57
    .line 58
    check-cast p0, Lvgw;

    .line 59
    .line 60
    invoke-virtual {p0, v1}, Lvgw;->c(Z)V

    .line 61
    .line 62
    .line 63
    sget-object p0, Lactx;->a:Lactx;

    .line 64
    .line 65
    goto :goto_0

    .line 66
    :pswitch_4
    iget-object p0, p0, Ltfl;->a:Ljava/lang/Object;

    .line 67
    .line 68
    check-cast p0, Lvgw;

    .line 69
    .line 70
    const/4 v0, 0x1

    .line 71
    invoke-virtual {p0, v0}, Lvgw;->c(Z)V

    .line 72
    .line 73
    .line 74
    sget-object p0, Lactx;->a:Lactx;

    .line 75
    .line 76
    goto :goto_0

    .line 77
    :pswitch_5
    iget-object p0, p0, Ltfl;->a:Ljava/lang/Object;

    .line 78
    .line 79
    sget-object v0, Lvgu;->c:Lvgu;

    .line 80
    .line 81
    check-cast p0, Lvgw;

    .line 82
    .line 83
    invoke-virtual {p0, v0}, Lvgw;->e(Lvgu;)V

    .line 84
    .line 85
    .line 86
    sget-object p0, Lactx;->a:Lactx;

    .line 87
    .line 88
    goto :goto_0

    .line 89
    :pswitch_6
    iget-object p0, p0, Ltfl;->a:Ljava/lang/Object;

    .line 90
    .line 91
    sget-object v0, Lvgu;->b:Lvgu;

    .line 92
    .line 93
    check-cast p0, Lvgw;

    .line 94
    .line 95
    invoke-virtual {p0, v0}, Lvgw;->e(Lvgu;)V

    .line 96
    .line 97
    .line 98
    sget-object p0, Lactx;->a:Lactx;

    .line 99
    .line 100
    goto :goto_0

    .line 101
    :pswitch_7
    iget-object p0, p0, Ltfl;->a:Ljava/lang/Object;

    .line 102
    .line 103
    goto :goto_0

    .line 104
    :pswitch_8
    iget-object p0, p0, Ltfl;->a:Ljava/lang/Object;

    .line 105
    .line 106
    check-cast p0, Ltfk;

    .line 107
    .line 108
    iget-object p0, p0, Ltfk;->q:Ljava/lang/String;

    .line 109
    .line 110
    :goto_0
    return-object p0

    .line 111
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
        :pswitch_0
    .end packed-switch
.end method
