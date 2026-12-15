.class public final Lfmp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqxg;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lfmr;I)V
    .locals 0

    .line 12
    iput p2, p0, Lfmp;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lfmp;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lfmr;I[B)V
    .locals 0

    .line 1
    iput p2, p0, Lfmp;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfmp;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lftn;I)V
    .locals 0

    .line 13
    iput p2, p0, Lfmp;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lfmp;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lhaf;I)V
    .locals 0

    .line 14
    iput p2, p0, Lfmp;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lfmp;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lhzs;I)V
    .locals 0

    .line 15
    iput p2, p0, Lfmp;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lfmp;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lhzw;I)V
    .locals 0

    .line 16
    iput p2, p0, Lfmp;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lfmp;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lnrx;I)V
    .locals 0

    .line 17
    iput p2, p0, Lfmp;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lfmp;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lnws;I)V
    .locals 0

    .line 18
    iput p2, p0, Lfmp;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lfmp;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final a(Landroid/view/View;I)V
    .locals 1

    .line 1
    iget p2, p0, Lfmp;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    packed-switch p2, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lfmp;->a:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast p0, Lqxi;

    .line 10
    .line 11
    invoke-virtual {p0}, Lqxi;->l()V

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :pswitch_0
    iget-object p0, p0, Lfmp;->a:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast p0, Lnrx;

    .line 18
    .line 19
    invoke-virtual {p0, v0}, Lnrx;->c(Z)V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :pswitch_1
    iget-object p0, p0, Lfmp;->a:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast p0, Lqxi;

    .line 26
    .line 27
    invoke-virtual {p0}, Lqxi;->l()V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :pswitch_2
    new-instance p2, Lhug;

    .line 32
    .line 33
    const/16 v0, 0x14

    .line 34
    .line 35
    invoke-direct {p2, p0, v0}, Lhug;-><init>(Ljava/lang/Object;I)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {p1, p2}, Landroid/view/View;->post(Ljava/lang/Runnable;)Z

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :pswitch_3
    iget-object p0, p0, Lfmp;->a:Ljava/lang/Object;

    .line 43
    .line 44
    check-cast p0, Lhaf;

    .line 45
    .line 46
    invoke-virtual {p0}, Lhaf;->c()V

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :pswitch_4
    iget-object p0, p0, Lfmp;->a:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast p0, Lqxi;

    .line 53
    .line 54
    invoke-virtual {p0}, Lqxi;->l()V

    .line 55
    .line 56
    .line 57
    goto :goto_0

    .line 58
    :pswitch_5
    iget-object p0, p0, Lfmp;->a:Ljava/lang/Object;

    .line 59
    .line 60
    check-cast p0, Lflk;

    .line 61
    .line 62
    invoke-virtual {p0, v0}, Lflk;->b(Z)V

    .line 63
    .line 64
    .line 65
    goto :goto_0

    .line 66
    :pswitch_6
    iget-object p0, p0, Lfmp;->a:Ljava/lang/Object;

    .line 67
    .line 68
    check-cast p0, Lflk;

    .line 69
    .line 70
    invoke-virtual {p0, v0}, Lflk;->b(Z)V

    .line 71
    .line 72
    .line 73
    :goto_0
    return-void

    .line 74
    nop

    .line 75
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final synthetic b(Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic c()V
    .locals 0

    .line 1
    return-void
.end method
