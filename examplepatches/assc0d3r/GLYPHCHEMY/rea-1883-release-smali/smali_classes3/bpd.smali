.class public final Lbpd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladah;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lbpd;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lbpd;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Ljava/util/Iterator;
    .locals 2

    .line 1
    iget v0, p0, Lbpd;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    new-instance v0, Ladaq;

    .line 7
    .line 8
    iget-object p0, p0, Lbpd;->a:Ljava/lang/Object;

    .line 9
    .line 10
    invoke-direct {v0, p0}, Ladaq;-><init>(Ljava/lang/CharSequence;)V

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :pswitch_0
    new-instance v0, Ladak;

    .line 15
    .line 16
    iget-object p0, p0, Lbpd;->a:Ljava/lang/Object;

    .line 17
    .line 18
    invoke-direct {v0, p0}, Ladak;-><init>(Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :pswitch_1
    iget-object v0, p0, Lbpd;->a:Ljava/lang/Object;

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :pswitch_2
    iget-object p0, p0, Lbpd;->a:Ljava/lang/Object;

    .line 26
    .line 27
    invoke-static {p0}, Lzyr;->a(Lacxw;)Ljava/util/Iterator;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    goto :goto_0

    .line 32
    :pswitch_3
    iget-object p0, p0, Lbpd;->a:Ljava/lang/Object;

    .line 33
    .line 34
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    goto :goto_0

    .line 39
    :pswitch_4
    iget-object p0, p0, Lbpd;->a:Ljava/lang/Object;

    .line 40
    .line 41
    new-instance v0, Lacyf;

    .line 42
    .line 43
    check-cast p0, [I

    .line 44
    .line 45
    invoke-direct {v0, p0}, Lacyf;-><init>([I)V

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :pswitch_5
    iget-object p0, p0, Lbpd;->a:Ljava/lang/Object;

    .line 50
    .line 51
    check-cast p0, [Ljava/lang/Object;

    .line 52
    .line 53
    invoke-static {p0}, Lzyp;->b([Ljava/lang/Object;)Ljava/util/Iterator;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    goto :goto_0

    .line 58
    :pswitch_6
    iget-object p0, p0, Lbpd;->a:Ljava/lang/Object;

    .line 59
    .line 60
    const-string v0, "<this>"

    .line 61
    .line 62
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    new-instance v0, Lbpc;

    .line 66
    .line 67
    check-cast p0, Landroid/view/ViewGroup;

    .line 68
    .line 69
    invoke-direct {v0, p0}, Lbpc;-><init>(Landroid/view/ViewGroup;)V

    .line 70
    .line 71
    .line 72
    goto :goto_0

    .line 73
    :pswitch_7
    iget-object p0, p0, Lbpd;->a:Ljava/lang/Object;

    .line 74
    .line 75
    new-instance v0, Lboe;

    .line 76
    .line 77
    check-cast p0, Landroid/view/ViewGroup;

    .line 78
    .line 79
    invoke-static {p0}, Lbop;->d(Landroid/view/ViewGroup;)Ladah;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    invoke-interface {p0}, Ladah;->a()Ljava/util/Iterator;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    sget-object v1, Lwq;->c:Lwq;

    .line 88
    .line 89
    invoke-direct {v0, p0, v1}, Lboe;-><init>(Ljava/util/Iterator;Lacxs;)V

    .line 90
    .line 91
    .line 92
    :goto_0
    return-object v0

    .line 93
    :pswitch_data_0
    .packed-switch 0x0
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
