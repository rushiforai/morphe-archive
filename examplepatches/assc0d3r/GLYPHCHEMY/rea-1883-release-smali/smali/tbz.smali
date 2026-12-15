.class public final Ltbz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Ltbz;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public static final a()Lylb;
    .locals 4

    .line 1
    invoke-static {}, Lnqj;->c()Lycf;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {}, Lnqj;->a()Lycf;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    new-instance v2, Lylb;

    .line 10
    .line 11
    const/4 v3, 0x0

    .line 12
    invoke-direct {v2, v0, v1, v3}, Lylb;-><init>(Ljava/lang/Object;Ljava/lang/Object;[C)V

    .line 13
    .line 14
    .line 15
    return-object v2
.end method

.method public static final b()Lya;
    .locals 3

    .line 1
    invoke-static {}, Lppx;->a()Lqhw;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lya;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    invoke-direct {v1, v0, v2}, Lya;-><init>(Ljava/lang/Object;[B)V

    .line 9
    .line 10
    .line 11
    return-object v1
.end method


# virtual methods
.method public final synthetic get()Ljava/lang/Object;
    .locals 1

    .line 1
    iget p0, p0, Ltbz;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    packed-switch p0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    sget-object p0, Lxzc;->a:Lxzc;

    .line 8
    .line 9
    return-object p0

    .line 10
    :pswitch_0
    new-instance p0, Lzww;

    .line 11
    .line 12
    invoke-direct {p0, v0}, Lzww;-><init>([B)V

    .line 13
    .line 14
    .line 15
    goto :goto_1

    .line 16
    :pswitch_1
    new-instance p0, Lvoh;

    .line 17
    .line 18
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 19
    .line 20
    .line 21
    goto :goto_1

    .line 22
    :pswitch_2
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 23
    .line 24
    goto :goto_1

    .line 25
    :pswitch_3
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 26
    .line 27
    goto :goto_1

    .line 28
    :pswitch_4
    new-instance p0, Lust;

    .line 29
    .line 30
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 31
    .line 32
    .line 33
    goto :goto_1

    .line 34
    :pswitch_5
    new-instance p0, Lmpm;

    .line 35
    .line 36
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 37
    .line 38
    .line 39
    goto :goto_1

    .line 40
    :pswitch_6
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    iget-object p0, p0, Lnqa;->b:Lycf;

    .line 45
    .line 46
    invoke-static {p0}, Lnqa;->h(Ljava/util/concurrent/Executor;)Z

    .line 47
    .line 48
    .line 49
    move-result v0

    .line 50
    if-nez v0, :cond_0

    .line 51
    .line 52
    new-instance v0, Lycn;

    .line 53
    .line 54
    invoke-direct {v0, p0}, Lycn;-><init>(Ljava/util/concurrent/Executor;)V

    .line 55
    .line 56
    .line 57
    goto :goto_0

    .line 58
    :pswitch_7
    new-instance p0, Lvki;

    .line 59
    .line 60
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 61
    .line 62
    .line 63
    goto :goto_1

    .line 64
    :pswitch_8
    sget-object p0, Lxzc;->a:Lxzc;

    .line 65
    .line 66
    new-instance v0, Ltjl;

    .line 67
    .line 68
    invoke-direct {v0, p0}, Ltjl;-><init>(Lxzd;)V

    .line 69
    .line 70
    .line 71
    goto :goto_0

    .line 72
    :pswitch_9
    new-instance p0, Ltjk;

    .line 73
    .line 74
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 75
    .line 76
    .line 77
    goto :goto_1

    .line 78
    :pswitch_a
    throw v0

    .line 79
    :pswitch_b
    new-instance p0, Ltiz;

    .line 80
    .line 81
    invoke-direct {p0}, Ltiz;-><init>()V

    .line 82
    .line 83
    .line 84
    goto :goto_1

    .line 85
    :pswitch_c
    new-instance p0, Lswy;

    .line 86
    .line 87
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 88
    .line 89
    .line 90
    goto :goto_1

    .line 91
    :pswitch_d
    new-instance p0, Lya;

    .line 92
    .line 93
    invoke-direct {p0, v0}, Lya;-><init>([S)V

    .line 94
    .line 95
    .line 96
    goto :goto_1

    .line 97
    :pswitch_e
    new-instance p0, Lswn;

    .line 98
    .line 99
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 100
    .line 101
    .line 102
    goto :goto_1

    .line 103
    :pswitch_f
    throw v0

    .line 104
    :pswitch_10
    invoke-static {}, Lnqj;->c()Lycf;

    .line 105
    .line 106
    .line 107
    move-result-object p0

    .line 108
    new-instance v0, Lylb;

    .line 109
    .line 110
    invoke-direct {v0, p0}, Lylb;-><init>(Ljava/util/concurrent/Executor;)V

    .line 111
    .line 112
    .line 113
    goto :goto_0

    .line 114
    :pswitch_11
    invoke-static {}, Lnqj;->c()Lycf;

    .line 115
    .line 116
    .line 117
    move-result-object p0

    .line 118
    new-instance v0, Lylb;

    .line 119
    .line 120
    invoke-direct {v0, p0}, Lylb;-><init>(Ljava/util/concurrent/Executor;)V

    .line 121
    .line 122
    .line 123
    goto :goto_0

    .line 124
    :pswitch_12
    new-instance p0, Ltbn;

    .line 125
    .line 126
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 127
    .line 128
    .line 129
    goto :goto_1

    .line 130
    :pswitch_13
    invoke-static {}, Lnqj;->c()Lycf;

    .line 131
    .line 132
    .line 133
    move-result-object p0

    .line 134
    new-instance v0, Lylb;

    .line 135
    .line 136
    invoke-direct {v0, p0}, Lylb;-><init>(Ljava/util/concurrent/Executor;)V

    .line 137
    .line 138
    .line 139
    :goto_0
    move-object p0, v0

    .line 140
    :cond_0
    :goto_1
    return-object p0

    .line 141
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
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
