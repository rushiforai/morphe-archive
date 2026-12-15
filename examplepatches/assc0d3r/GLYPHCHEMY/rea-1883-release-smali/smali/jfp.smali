.class public final Ljfp;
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
    iput p1, p0, Ljfp;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public static final a()Lmmu;
    .locals 6

    .line 1
    new-instance v0, Lmnb;

    .line 2
    .line 3
    invoke-direct {v0}, Lmnb;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v1, Ljng;

    .line 7
    .line 8
    const/16 v2, 0xc

    .line 9
    .line 10
    invoke-direct {v1, v0, v2}, Ljng;-><init>(Ljava/lang/Object;I)V

    .line 11
    .line 12
    .line 13
    new-instance v2, Lacca;

    .line 14
    .line 15
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 16
    .line 17
    .line 18
    sget-object v3, Lacca;->c:Lacbr;

    .line 19
    .line 20
    sget v4, Lacbv;->d:I

    .line 21
    .line 22
    new-instance v4, Lacbq;

    .line 23
    .line 24
    const-string v5, "X-GOOG-API-KEY"

    .line 25
    .line 26
    invoke-direct {v4, v5, v3}, Lacbq;-><init>(Ljava/lang/String;Lacbr;)V

    .line 27
    .line 28
    .line 29
    iget-object v0, v0, Lmnb;->b:Ljava/lang/String;

    .line 30
    .line 31
    invoke-virtual {v2, v4, v0}, Lacca;->f(Lacbv;Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    new-instance v0, Lmmu;

    .line 35
    .line 36
    invoke-direct {v0, v1, v2}, Lmmu;-><init>(Ljava/util/function/Supplier;Lacca;)V

    .line 37
    .line 38
    .line 39
    return-object v0
.end method


# virtual methods
.method public final synthetic get()Ljava/lang/Object;
    .locals 3

    .line 1
    iget p0, p0, Ljfp;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x6

    .line 4
    const/4 v1, 0x4

    .line 5
    const/4 v2, 0x5

    .line 6
    packed-switch p0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    new-instance p0, Lkuy;

    .line 10
    .line 11
    invoke-direct {p0, v0}, Lkuy;-><init>(I)V

    .line 12
    .line 13
    .line 14
    return-object p0

    .line 15
    :pswitch_0
    new-instance p0, Lkuy;

    .line 16
    .line 17
    invoke-direct {p0, v2}, Lkuy;-><init>(I)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :pswitch_1
    new-instance p0, Lkuy;

    .line 22
    .line 23
    const/4 v0, 0x3

    .line 24
    invoke-direct {p0, v0}, Lkuy;-><init>(I)V

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :pswitch_2
    new-instance p0, Lkuy;

    .line 29
    .line 30
    invoke-direct {p0, v1}, Lkuy;-><init>(I)V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :pswitch_3
    new-instance p0, Lmpm;

    .line 35
    .line 36
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :pswitch_4
    const/4 p0, 0x0

    .line 41
    throw p0

    .line 42
    :pswitch_5
    new-instance p0, Lmmi;

    .line 43
    .line 44
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 45
    .line 46
    .line 47
    goto :goto_0

    .line 48
    :pswitch_6
    new-instance p0, Lkuy;

    .line 49
    .line 50
    const/4 v0, 0x0

    .line 51
    invoke-direct {p0, v0}, Lkuy;-><init>(I)V

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :pswitch_7
    new-instance p0, Lkuy;

    .line 56
    .line 57
    const/4 v0, 0x2

    .line 58
    invoke-direct {p0, v0}, Lkuy;-><init>(I)V

    .line 59
    .line 60
    .line 61
    goto :goto_0

    .line 62
    :pswitch_8
    new-instance p0, Lfaf;

    .line 63
    .line 64
    const/16 v0, 0xc

    .line 65
    .line 66
    invoke-direct {p0, v0}, Lfaf;-><init>(I)V

    .line 67
    .line 68
    .line 69
    goto :goto_0

    .line 70
    :pswitch_9
    new-instance p0, Lfaf;

    .line 71
    .line 72
    const/16 v0, 0xd

    .line 73
    .line 74
    invoke-direct {p0, v0}, Lfaf;-><init>(I)V

    .line 75
    .line 76
    .line 77
    goto :goto_0

    .line 78
    :pswitch_a
    sget-object p0, Lkac;->a:Lj$/time/Duration;

    .line 79
    .line 80
    const-string p0, "trainingcachev3.db"

    .line 81
    .line 82
    goto :goto_0

    .line 83
    :pswitch_b
    new-instance p0, Lfaf;

    .line 84
    .line 85
    const/16 v0, 0xa

    .line 86
    .line 87
    invoke-direct {p0, v0}, Lfaf;-><init>(I)V

    .line 88
    .line 89
    .line 90
    goto :goto_0

    .line 91
    :pswitch_c
    new-instance p0, Lfaf;

    .line 92
    .line 93
    const/16 v0, 0xb

    .line 94
    .line 95
    invoke-direct {p0, v0}, Lfaf;-><init>(I)V

    .line 96
    .line 97
    .line 98
    goto :goto_0

    .line 99
    :pswitch_d
    new-instance p0, Lfaf;

    .line 100
    .line 101
    const/16 v0, 0x8

    .line 102
    .line 103
    invoke-direct {p0, v0}, Lfaf;-><init>(I)V

    .line 104
    .line 105
    .line 106
    goto :goto_0

    .line 107
    :pswitch_e
    new-instance p0, Lfaf;

    .line 108
    .line 109
    const/16 v0, 0x9

    .line 110
    .line 111
    invoke-direct {p0, v0}, Lfaf;-><init>(I)V

    .line 112
    .line 113
    .line 114
    goto :goto_0

    .line 115
    :pswitch_f
    new-instance p0, Lfaf;

    .line 116
    .line 117
    invoke-direct {p0, v0}, Lfaf;-><init>(I)V

    .line 118
    .line 119
    .line 120
    goto :goto_0

    .line 121
    :pswitch_10
    new-instance p0, Lfaf;

    .line 122
    .line 123
    const/4 v0, 0x7

    .line 124
    invoke-direct {p0, v0}, Lfaf;-><init>(I)V

    .line 125
    .line 126
    .line 127
    goto :goto_0

    .line 128
    :pswitch_11
    new-instance p0, Lfaf;

    .line 129
    .line 130
    invoke-direct {p0, v1}, Lfaf;-><init>(I)V

    .line 131
    .line 132
    .line 133
    goto :goto_0

    .line 134
    :pswitch_12
    new-instance p0, Lkuy;

    .line 135
    .line 136
    const/4 v0, 0x1

    .line 137
    invoke-direct {p0, v0}, Lkuy;-><init>(I)V

    .line 138
    .line 139
    .line 140
    goto :goto_0

    .line 141
    :pswitch_13
    new-instance p0, Lfaf;

    .line 142
    .line 143
    invoke-direct {p0, v2}, Lfaf;-><init>(I)V

    .line 144
    .line 145
    .line 146
    :goto_0
    return-object p0

    .line 147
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
