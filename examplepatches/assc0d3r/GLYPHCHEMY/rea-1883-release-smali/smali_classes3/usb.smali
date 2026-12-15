.class public final synthetic Lusb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lactd;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lusb;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 4

    .line 1
    iget p0, p0, Lusb;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const/4 v1, 0x2

    .line 5
    packed-switch p0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    sget-object p0, Lywi;->a:Lywi;

    .line 9
    .line 10
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    goto :goto_0

    .line 15
    :pswitch_0
    new-instance p0, Luwo;

    .line 16
    .line 17
    invoke-direct {p0, v0}, Luwo;-><init>([B)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :pswitch_1
    invoke-static {}, Luwu;->d()Luwt;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    iput v1, p0, Luwt;->d:I

    .line 26
    .line 27
    invoke-virtual {p0}, Luwt;->a()Luwu;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    goto :goto_0

    .line 32
    :pswitch_2
    new-instance p0, Luyg;

    .line 33
    .line 34
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 35
    .line 36
    .line 37
    new-instance v0, Lvau;

    .line 38
    .line 39
    invoke-direct {v0, p0}, Lvau;-><init>(Luyg;)V

    .line 40
    .line 41
    .line 42
    move-object p0, v0

    .line 43
    goto :goto_0

    .line 44
    :pswitch_3
    invoke-static {}, Luvk;->d()Lval;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    iput v1, p0, Lval;->b:I

    .line 49
    .line 50
    invoke-virtual {p0}, Lval;->c()Luvk;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    goto :goto_0

    .line 55
    :pswitch_4
    invoke-static {}, Lvaq;->d()Lvap;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    invoke-virtual {p0}, Lvap;->b()V

    .line 60
    .line 61
    .line 62
    invoke-virtual {p0}, Lvap;->a()Lvaq;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    goto :goto_0

    .line 67
    :pswitch_5
    sget-object p0, Lwpr;->a:Lwpr;

    .line 68
    .line 69
    sget-object v0, Lxed;->a:Lwyx;

    .line 70
    .line 71
    new-instance v2, Luzv;

    .line 72
    .line 73
    const/16 v3, 0x32

    .line 74
    .line 75
    invoke-direct {v2, v1, v3, p0, v0}, Luzv;-><init>(IILwrk;Lwyx;)V

    .line 76
    .line 77
    .line 78
    move-object p0, v2

    .line 79
    goto :goto_0

    .line 80
    :pswitch_6
    invoke-static {}, Lvam;->d()Lval;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    invoke-virtual {p0}, Lval;->a()Lvam;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    goto :goto_0

    .line 89
    :pswitch_7
    invoke-static {}, Luyo;->d()Luyn;

    .line 90
    .line 91
    .line 92
    move-result-object p0

    .line 93
    iput v1, p0, Luyn;->c:I

    .line 94
    .line 95
    invoke-virtual {p0}, Luyn;->a()Luyo;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    goto :goto_0

    .line 100
    :pswitch_8
    new-instance p0, Luxw;

    .line 101
    .line 102
    invoke-direct {p0, v0}, Luxw;-><init>([B)V

    .line 103
    .line 104
    .line 105
    goto :goto_0

    .line 106
    :pswitch_9
    new-instance p0, Luxp;

    .line 107
    .line 108
    invoke-direct {p0, v0}, Luxp;-><init>([B)V

    .line 109
    .line 110
    .line 111
    :goto_0
    return-object p0

    .line 112
    nop

    .line 113
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
