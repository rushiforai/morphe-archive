.class public final synthetic Lhqn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbvw;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lhqn;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhqn;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lbvz;ZFF)V
    .locals 0

    .line 1
    iget p1, p0, Lhqn;->$cid:I

    .line 2
    .line 3
    const/4 p3, 0x0

    .line 4
    packed-switch p1, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lhqn;->a:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast p0, Ltrb;

    .line 10
    .line 11
    iget-object p0, p0, Ltrb;->j:Ljava/lang/Runnable;

    .line 12
    .line 13
    if-eqz p0, :cond_2

    .line 14
    .line 15
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :pswitch_0
    iget-object p0, p0, Lhqn;->a:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast p0, Ltrb;

    .line 22
    .line 23
    iget-object p0, p0, Ltrb;->j:Ljava/lang/Runnable;

    .line 24
    .line 25
    if-eqz p0, :cond_2

    .line 26
    .line 27
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :pswitch_1
    if-nez p2, :cond_2

    .line 32
    .line 33
    iget-object p0, p0, Lhqn;->a:Ljava/lang/Object;

    .line 34
    .line 35
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :pswitch_2
    iget-object p0, p0, Lhqn;->a:Ljava/lang/Object;

    .line 40
    .line 41
    if-eqz p2, :cond_0

    .line 42
    .line 43
    move-object p1, p0

    .line 44
    check-cast p1, Lhyp;

    .line 45
    .line 46
    const/high16 p2, 0x3f800000    # 1.0f

    .line 47
    .line 48
    invoke-virtual {p1, p2}, Lhyp;->H(F)V

    .line 49
    .line 50
    .line 51
    :cond_0
    check-cast p0, Lhyp;

    .line 52
    .line 53
    iget-object p0, p0, Lhyp;->t:Lnyp;

    .line 54
    .line 55
    iget-object p1, p0, Lnyp;->b:Ljava/lang/Object;

    .line 56
    .line 57
    check-cast p1, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 58
    .line 59
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicInteger;->decrementAndGet()I

    .line 60
    .line 61
    .line 62
    move-result p1

    .line 63
    if-nez p1, :cond_2

    .line 64
    .line 65
    iget-object p0, p0, Lnyp;->a:Ljava/lang/Object;

    .line 66
    .line 67
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 68
    .line 69
    .line 70
    goto :goto_0

    .line 71
    :pswitch_3
    iget-object p0, p0, Lhqn;->a:Ljava/lang/Object;

    .line 72
    .line 73
    check-cast p0, Lhye;

    .line 74
    .line 75
    iget p1, p0, Lhye;->d:I

    .line 76
    .line 77
    add-int/lit8 p1, p1, 0x1

    .line 78
    .line 79
    iput p1, p0, Lhye;->d:I

    .line 80
    .line 81
    iget-object p1, p0, Lhye;->f:Lbvw;

    .line 82
    .line 83
    if-eqz p1, :cond_1

    .line 84
    .line 85
    iget-object p2, p0, Lhye;->c:Lbwe;

    .line 86
    .line 87
    invoke-virtual {p2, p1}, Lbvz;->e(Lbvw;)V

    .line 88
    .line 89
    .line 90
    iput-object p3, p0, Lhye;->f:Lbvw;

    .line 91
    .line 92
    :cond_1
    const/16 p1, 0x64

    .line 93
    .line 94
    invoke-virtual {p0, p1}, Lhye;->b(I)V

    .line 95
    .line 96
    .line 97
    goto :goto_0

    .line 98
    :pswitch_4
    iget-object p0, p0, Lhqn;->a:Ljava/lang/Object;

    .line 99
    .line 100
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 101
    .line 102
    .line 103
    goto :goto_0

    .line 104
    :pswitch_5
    iget-object p0, p0, Lhqn;->a:Ljava/lang/Object;

    .line 105
    .line 106
    check-cast p0, Lhpw;

    .line 107
    .line 108
    invoke-virtual {p0}, Lhpw;->f()V

    .line 109
    .line 110
    .line 111
    invoke-virtual {p0}, Lhpw;->g()V

    .line 112
    .line 113
    .line 114
    iput-object p3, p0, Lhpw;->b:Lbwe;

    .line 115
    .line 116
    goto :goto_0

    .line 117
    :pswitch_6
    iget-object p0, p0, Lhqn;->a:Ljava/lang/Object;

    .line 118
    .line 119
    check-cast p0, Lmhr;

    .line 120
    .line 121
    iput-object p3, p0, Lmhr;->a:Ljava/lang/Object;

    .line 122
    .line 123
    :cond_2
    :goto_0
    return-void

    .line 124
    nop

    .line 125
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
