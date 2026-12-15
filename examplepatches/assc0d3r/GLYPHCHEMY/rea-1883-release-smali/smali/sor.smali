.class public final Lsor;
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
    iput p1, p0, Lsor;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final synthetic get()Ljava/lang/Object;
    .locals 1

    .line 1
    iget p0, p0, Lsor;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    packed-switch p0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    new-instance p0, Ltas;

    .line 8
    .line 9
    invoke-direct {p0}, Ltas;-><init>()V

    .line 10
    .line 11
    .line 12
    return-object p0

    .line 13
    :pswitch_0
    new-instance p0, Lsza;

    .line 14
    .line 15
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :pswitch_1
    new-instance p0, Llhc;

    .line 20
    .line 21
    invoke-direct {p0, v0}, Llhc;-><init>([I)V

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :pswitch_2
    new-instance p0, Llhc;

    .line 26
    .line 27
    invoke-direct {p0, v0, v0}, Llhc;-><init>([B[S)V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :pswitch_3
    new-instance p0, Lsxe;

    .line 32
    .line 33
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :pswitch_4
    new-instance p0, Lswz;

    .line 38
    .line 39
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 40
    .line 41
    .line 42
    goto :goto_0

    .line 43
    :pswitch_5
    new-instance p0, Lsww;

    .line 44
    .line 45
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :pswitch_6
    new-instance p0, Lsws;

    .line 50
    .line 51
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :pswitch_7
    new-instance p0, Lswo;

    .line 56
    .line 57
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 58
    .line 59
    .line 60
    goto :goto_0

    .line 61
    :pswitch_8
    new-instance p0, Lswk;

    .line 62
    .line 63
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 64
    .line 65
    .line 66
    goto :goto_0

    .line 67
    :pswitch_9
    new-instance p0, Lswb;

    .line 68
    .line 69
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 70
    .line 71
    .line 72
    goto :goto_0

    .line 73
    :pswitch_a
    new-instance p0, Lsvt;

    .line 74
    .line 75
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 76
    .line 77
    .line 78
    goto :goto_0

    .line 79
    :pswitch_b
    new-instance p0, Lsrk;

    .line 80
    .line 81
    const/4 v0, 0x2

    .line 82
    invoke-direct {p0, v0}, Lsrk;-><init>(I)V

    .line 83
    .line 84
    .line 85
    goto :goto_0

    .line 86
    :pswitch_c
    new-instance p0, Lsrk;

    .line 87
    .line 88
    const/4 v0, 0x0

    .line 89
    invoke-direct {p0, v0}, Lsrk;-><init>(I)V

    .line 90
    .line 91
    .line 92
    goto :goto_0

    .line 93
    :pswitch_d
    new-instance p0, Lsrk;

    .line 94
    .line 95
    const/4 v0, 0x1

    .line 96
    invoke-direct {p0, v0}, Lsrk;-><init>(I)V

    .line 97
    .line 98
    .line 99
    goto :goto_0

    .line 100
    :pswitch_e
    sget-object p0, Ltlq;->a:Ljava/util/Set;

    .line 101
    .line 102
    if-nez p0, :cond_0

    .line 103
    .line 104
    new-instance p0, Ljava/lang/NullPointerException;

    .line 105
    .line 106
    const-string v0, "Cannot return null from a non-@Nullable @Provides method"

    .line 107
    .line 108
    invoke-direct {p0, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    throw p0

    .line 112
    :pswitch_f
    new-instance p0, Lsqc;

    .line 113
    .line 114
    invoke-direct {p0}, Lsqc;-><init>()V

    .line 115
    .line 116
    .line 117
    goto :goto_0

    .line 118
    :pswitch_10
    new-instance p0, Lsl;

    .line 119
    .line 120
    invoke-direct {p0, v0}, Lsl;-><init>([I)V

    .line 121
    .line 122
    .line 123
    goto :goto_0

    .line 124
    :pswitch_11
    sget-object p0, Lxzc;->a:Lxzc;

    .line 125
    .line 126
    new-instance v0, Lspl;

    .line 127
    .line 128
    invoke-direct {v0, p0}, Lspl;-><init>(Lxzd;)V

    .line 129
    .line 130
    .line 131
    move-object p0, v0

    .line 132
    goto :goto_0

    .line 133
    :pswitch_12
    new-instance p0, Lsom;

    .line 134
    .line 135
    invoke-direct {p0}, Lsom;-><init>()V

    .line 136
    .line 137
    .line 138
    goto :goto_0

    .line 139
    :pswitch_13
    new-instance p0, Lswa;

    .line 140
    .line 141
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 142
    .line 143
    .line 144
    :cond_0
    :goto_0
    return-object p0

    .line 145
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
