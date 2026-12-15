.class public final Lebc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Leax;


# instance fields
.field private final synthetic $cid:I

.field public final a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lebc;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance p1, Ldis;

    .line 7
    .line 8
    invoke-direct {p1}, Ldis;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Lebc;->a:Ljava/lang/Object;

    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 14
    iput p2, p0, Lebc;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lebc;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final b(Lebb;)Leaw;
    .locals 4

    .line 1
    iget v0, p0, Lebc;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const-class v2, Landroid/net/Uri;

    .line 5
    .line 6
    const/4 v3, 0x2

    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    new-instance p1, Lowt;

    .line 11
    .line 12
    new-instance v0, Locl;

    .line 13
    .line 14
    const/16 v1, 0xd

    .line 15
    .line 16
    invoke-direct {v0, p0, v1}, Locl;-><init>(Ljava/lang/Object;I)V

    .line 17
    .line 18
    .line 19
    invoke-direct {p1, v0}, Lowt;-><init>(Lwqz;)V

    .line 20
    .line 21
    .line 22
    goto :goto_1

    .line 23
    :pswitch_0
    new-instance p1, Lowt;

    .line 24
    .line 25
    new-instance v0, Locl;

    .line 26
    .line 27
    const/16 v1, 0xc

    .line 28
    .line 29
    invoke-direct {v0, p0, v1}, Locl;-><init>(Ljava/lang/Object;I)V

    .line 30
    .line 31
    .line 32
    invoke-direct {p1, v0}, Lowt;-><init>(Lwqz;)V

    .line 33
    .line 34
    .line 35
    goto :goto_1

    .line 36
    :pswitch_1
    new-instance p1, Lowt;

    .line 37
    .line 38
    new-instance v0, Locl;

    .line 39
    .line 40
    const/16 v1, 0xb

    .line 41
    .line 42
    invoke-direct {v0, p0, v1}, Locl;-><init>(Ljava/lang/Object;I)V

    .line 43
    .line 44
    .line 45
    invoke-direct {p1, v0}, Lowt;-><init>(Lwqz;)V

    .line 46
    .line 47
    .line 48
    goto :goto_1

    .line 49
    :pswitch_2
    iget-object p0, p0, Lebc;->a:Ljava/lang/Object;

    .line 50
    .line 51
    new-instance p1, Leam;

    .line 52
    .line 53
    check-cast p0, Landroid/content/Context;

    .line 54
    .line 55
    const/4 v0, 0x5

    .line 56
    invoke-direct {p1, p0, v0, v1}, Leam;-><init>(Landroid/content/Context;I[C)V

    .line 57
    .line 58
    .line 59
    goto :goto_1

    .line 60
    :pswitch_3
    iget-object p0, p0, Lebc;->a:Ljava/lang/Object;

    .line 61
    .line 62
    new-instance p1, Leam;

    .line 63
    .line 64
    check-cast p0, Landroid/content/Context;

    .line 65
    .line 66
    const/4 v0, 0x4

    .line 67
    invoke-direct {p1, p0, v0, v1}, Leam;-><init>(Landroid/content/Context;I[B)V

    .line 68
    .line 69
    .line 70
    goto :goto_1

    .line 71
    :pswitch_4
    iget-object p0, p0, Lebc;->a:Ljava/lang/Object;

    .line 72
    .line 73
    new-instance p1, Lebk;

    .line 74
    .line 75
    check-cast p0, Ldis;

    .line 76
    .line 77
    invoke-direct {p1, p0}, Lebk;-><init>(Ldis;)V

    .line 78
    .line 79
    .line 80
    goto :goto_1

    .line 81
    :pswitch_5
    new-instance p1, Leah;

    .line 82
    .line 83
    iget-object p0, p0, Lebc;->a:Ljava/lang/Object;

    .line 84
    .line 85
    sget-object v0, Leba;->a:Leba;

    .line 86
    .line 87
    invoke-direct {p1, p0, v0, v3}, Leah;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 88
    .line 89
    .line 90
    goto :goto_1

    .line 91
    :pswitch_6
    iget-object p0, p0, Lebc;->a:Ljava/lang/Object;

    .line 92
    .line 93
    new-instance v0, Leah;

    .line 94
    .line 95
    const-class v1, Ljava/io/InputStream;

    .line 96
    .line 97
    invoke-virtual {p1, v2, v1}, Lebb;->a(Ljava/lang/Class;Ljava/lang/Class;)Leaw;

    .line 98
    .line 99
    .line 100
    move-result-object p1

    .line 101
    invoke-direct {v0, p0, p1, v3}, Leah;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 102
    .line 103
    .line 104
    goto :goto_0

    .line 105
    :pswitch_7
    new-instance p1, Leam;

    .line 106
    .line 107
    iget-object p0, p0, Lebc;->a:Ljava/lang/Object;

    .line 108
    .line 109
    invoke-direct {p1, p0, v3}, Leam;-><init>(Ljava/lang/Object;I)V

    .line 110
    .line 111
    .line 112
    goto :goto_1

    .line 113
    :pswitch_8
    iget-object p0, p0, Lebc;->a:Ljava/lang/Object;

    .line 114
    .line 115
    new-instance v0, Leah;

    .line 116
    .line 117
    const-class v1, Landroid/content/res/AssetFileDescriptor;

    .line 118
    .line 119
    invoke-virtual {p1, v2, v1}, Lebb;->a(Ljava/lang/Class;Ljava/lang/Class;)Leaw;

    .line 120
    .line 121
    .line 122
    move-result-object p1

    .line 123
    invoke-direct {v0, p0, p1, v3}, Leah;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 124
    .line 125
    .line 126
    :goto_0
    move-object p1, v0

    .line 127
    :goto_1
    return-object p1

    .line 128
    nop

    .line 129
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
    .end packed-switch
.end method

.method public final c()V
    .locals 0

    .line 1
    return-void
.end method
