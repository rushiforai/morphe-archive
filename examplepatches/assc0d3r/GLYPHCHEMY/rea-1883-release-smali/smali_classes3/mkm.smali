.class public final Lmkm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laaxm;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lmkm;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final synthetic a(I)Ljava/lang/Object;
    .locals 3

    .line 1
    iget p0, p0, Lmkm;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const/4 v1, 0x2

    .line 5
    const/4 v2, 0x1

    .line 6
    packed-switch p0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    invoke-static {p1}, Lkxr;->b(I)Lkxr;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    if-nez p0, :cond_7

    .line 14
    .line 15
    sget-object p0, Lkxr;->a:Lkxr;

    .line 16
    .line 17
    return-object p0

    .line 18
    :pswitch_0
    invoke-static {p1}, Labkd;->b(I)Labkd;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    if-nez p0, :cond_7

    .line 23
    .line 24
    sget-object p0, Labkd;->a:Labkd;

    .line 25
    .line 26
    goto :goto_2

    .line 27
    :pswitch_1
    if-eqz p1, :cond_1

    .line 28
    .line 29
    if-eq p1, v2, :cond_0

    .line 30
    .line 31
    if-ne p1, v1, :cond_2

    .line 32
    .line 33
    sget-object v0, Labey;->c:Labey;

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    sget-object v0, Labey;->b:Labey;

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_1
    sget-object v0, Labey;->a:Labey;

    .line 40
    .line 41
    :cond_2
    :goto_0
    if-nez v0, :cond_6

    .line 42
    .line 43
    sget-object p0, Labey;->d:Labey;

    .line 44
    .line 45
    goto :goto_2

    .line 46
    :pswitch_2
    if-eqz p1, :cond_4

    .line 47
    .line 48
    if-eq p1, v2, :cond_3

    .line 49
    .line 50
    if-ne p1, v1, :cond_5

    .line 51
    .line 52
    sget-object v0, Labev;->c:Labev;

    .line 53
    .line 54
    goto :goto_1

    .line 55
    :cond_3
    sget-object v0, Labev;->b:Labev;

    .line 56
    .line 57
    goto :goto_1

    .line 58
    :cond_4
    sget-object v0, Labev;->a:Labev;

    .line 59
    .line 60
    :cond_5
    :goto_1
    if-nez v0, :cond_6

    .line 61
    .line 62
    sget-object p0, Labev;->d:Labev;

    .line 63
    .line 64
    goto :goto_2

    .line 65
    :cond_6
    move-object p0, v0

    .line 66
    goto :goto_2

    .line 67
    :pswitch_3
    invoke-static {p1}, Lzim;->b(I)Lzim;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    if-nez p0, :cond_7

    .line 72
    .line 73
    sget-object p0, Lzim;->a:Lzim;

    .line 74
    .line 75
    goto :goto_2

    .line 76
    :pswitch_4
    invoke-static {p1}, Lzml;->b(I)Lzml;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    if-nez p0, :cond_7

    .line 81
    .line 82
    sget-object p0, Lzml;->a:Lzml;

    .line 83
    .line 84
    goto :goto_2

    .line 85
    :pswitch_5
    invoke-static {p1}, Lzmi;->b(I)Lzmi;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    if-nez p0, :cond_7

    .line 90
    .line 91
    sget-object p0, Lzmi;->a:Lzmi;

    .line 92
    .line 93
    goto :goto_2

    .line 94
    :pswitch_6
    invoke-static {p1}, Lzfx;->b(I)Lzfx;

    .line 95
    .line 96
    .line 97
    move-result-object p0

    .line 98
    if-nez p0, :cond_7

    .line 99
    .line 100
    sget-object p0, Lzfx;->a:Lzfx;

    .line 101
    .line 102
    goto :goto_2

    .line 103
    :pswitch_7
    invoke-static {p1}, Lxqq;->b(I)Lxqq;

    .line 104
    .line 105
    .line 106
    move-result-object p0

    .line 107
    if-nez p0, :cond_7

    .line 108
    .line 109
    sget-object p0, Lxqq;->a:Lxqq;

    .line 110
    .line 111
    goto :goto_2

    .line 112
    :pswitch_8
    invoke-static {p1}, Lswf;->s(I)Labbm;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    goto :goto_2

    .line 117
    :pswitch_9
    invoke-static {p1}, Lswf;->s(I)Labbm;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    goto :goto_2

    .line 122
    :pswitch_a
    invoke-static {p1}, Lmlb;->b(I)Lmlb;

    .line 123
    .line 124
    .line 125
    move-result-object p0

    .line 126
    if-nez p0, :cond_7

    .line 127
    .line 128
    sget-object p0, Lmlb;->a:Lmlb;

    .line 129
    .line 130
    goto :goto_2

    .line 131
    :pswitch_b
    invoke-static {p1}, Letq;->b(I)Letq;

    .line 132
    .line 133
    .line 134
    move-result-object p0

    .line 135
    if-nez p0, :cond_7

    .line 136
    .line 137
    sget-object p0, Letq;->a:Letq;

    .line 138
    .line 139
    goto :goto_2

    .line 140
    :pswitch_c
    invoke-static {p1}, Lmkj;->b(I)Lmkj;

    .line 141
    .line 142
    .line 143
    move-result-object p0

    .line 144
    if-nez p0, :cond_7

    .line 145
    .line 146
    sget-object p0, Lmkj;->a:Lmkj;

    .line 147
    .line 148
    :cond_7
    :goto_2
    return-object p0

    .line 149
    :pswitch_data_0
    .packed-switch 0x0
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
