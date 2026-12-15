.class public final synthetic Lfch;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lfch;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 3

    .line 1
    iget p0, p0, Lfch;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    const/4 v1, 0x0

    .line 5
    packed-switch p0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    check-cast p1, Ljava/lang/Boolean;

    .line 9
    .line 10
    sget-object p0, Lgaf;->a:Lxhg;

    .line 11
    .line 12
    return-object v1

    .line 13
    :pswitch_0
    check-cast p1, Ltwi;

    .line 14
    .line 15
    sget-object p0, Lgaf;->a:Lxhg;

    .line 16
    .line 17
    if-eqz p1, :cond_0

    .line 18
    .line 19
    iget p0, p1, Ltwi;->f:I

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const/4 p0, -0x1

    .line 23
    :goto_0
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    return-object v1

    .line 28
    :pswitch_1
    check-cast p1, Ltwi;

    .line 29
    .line 30
    sget-object p0, Lgaf;->a:Lxhg;

    .line 31
    .line 32
    return-object v1

    .line 33
    :pswitch_2
    check-cast p1, Lrqn;

    .line 34
    .line 35
    iget-object p0, p1, Lrqn;->a:Lrqm;

    .line 36
    .line 37
    sget v0, Lfpe;->a:I

    .line 38
    .line 39
    sget-object v0, Lrqm;->b:Lrqm;

    .line 40
    .line 41
    if-ne p0, v0, :cond_1

    .line 42
    .line 43
    iget-object p0, p1, Lrqn;->b:Ljava/lang/CharSequence;

    .line 44
    .line 45
    invoke-interface {p0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    goto :goto_1

    .line 50
    :cond_1
    const-string p0, ""

    .line 51
    .line 52
    :goto_1
    new-instance p1, Lbmt;

    .line 53
    .line 54
    invoke-direct {p1, v1, p0}, Lbmt;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 55
    .line 56
    .line 57
    move-object v1, p1

    .line 58
    return-object v1

    .line 59
    :pswitch_3
    check-cast p1, Ljava/lang/Integer;

    .line 60
    .line 61
    sget-object p0, Lfnz;->a:Locc;

    .line 62
    .line 63
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 64
    .line 65
    .line 66
    move-result p0

    .line 67
    if-eq p0, v0, :cond_4

    .line 68
    .line 69
    const/4 p1, 0x2

    .line 70
    if-eq p0, p1, :cond_3

    .line 71
    .line 72
    const/4 p1, 0x3

    .line 73
    if-eq p0, p1, :cond_2

    .line 74
    .line 75
    sget-object v1, Losd;->d:Losd;

    .line 76
    .line 77
    goto :goto_2

    .line 78
    :cond_2
    sget-object v1, Losd;->b:Losd;

    .line 79
    .line 80
    goto :goto_2

    .line 81
    :cond_3
    sget-object v1, Losd;->f:Losd;

    .line 82
    .line 83
    goto :goto_2

    .line 84
    :cond_4
    sget-object v1, Losd;->e:Losd;

    .line 85
    .line 86
    goto :goto_2

    .line 87
    :pswitch_4
    check-cast p1, Ljava/lang/Throwable;

    .line 88
    .line 89
    sget-object p0, Lfnz;->a:Locc;

    .line 90
    .line 91
    const-string v0, "Failed to prepare engine after download due to %s."

    .line 92
    .line 93
    invoke-virtual {p0, v0, p1}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 94
    .line 95
    .line 96
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 97
    .line 98
    goto :goto_2

    .line 99
    :pswitch_5
    check-cast p1, Ljava/lang/Void;

    .line 100
    .line 101
    sget-object p0, Lfnz;->a:Locc;

    .line 102
    .line 103
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 104
    .line 105
    goto :goto_2

    .line 106
    :pswitch_6
    check-cast p1, Ljava/lang/Throwable;

    .line 107
    .line 108
    sget-object p0, Lfnz;->a:Locc;

    .line 109
    .line 110
    sget-object v1, Losd;->c:Losd;

    .line 111
    .line 112
    goto :goto_2

    .line 113
    :pswitch_7
    move-object v1, p1

    .line 114
    check-cast v1, Lepi;

    .line 115
    .line 116
    iget p0, v1, Lepi;->c:I

    .line 117
    .line 118
    sget-object p1, Lfno;->a:Locc;

    .line 119
    .line 120
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    iget v0, v1, Lepi;->d:I

    .line 125
    .line 126
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 127
    .line 128
    .line 129
    move-result-object v0

    .line 130
    const-string v2, "getFeature: response id: %d, version: %d"

    .line 131
    .line 132
    invoke-virtual {p1, v2, p0, v0}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 133
    .line 134
    .line 135
    goto :goto_2

    .line 136
    :pswitch_8
    check-cast p1, Lndh;

    .line 137
    .line 138
    sget-object p0, Lflf;->a:Lxhg;

    .line 139
    .line 140
    goto :goto_2

    .line 141
    :pswitch_9
    check-cast p1, Lndg;

    .line 142
    .line 143
    iget-object p0, p1, Lndg;->e:Laaxu;

    .line 144
    .line 145
    invoke-interface {p0}, Laaxu;->size()I

    .line 146
    .line 147
    .line 148
    move-result p0

    .line 149
    if-eqz p0, :cond_5

    .line 150
    .line 151
    const/4 v0, 0x0

    .line 152
    :cond_5
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 153
    .line 154
    .line 155
    move-result-object v1

    .line 156
    goto :goto_2

    .line 157
    :pswitch_a
    check-cast p1, Lndg;

    .line 158
    .line 159
    goto :goto_2

    .line 160
    :pswitch_b
    check-cast p1, Lndg;

    .line 161
    .line 162
    goto :goto_2

    .line 163
    :pswitch_c
    check-cast p1, Lndg;

    .line 164
    .line 165
    goto :goto_2

    .line 166
    :pswitch_d
    check-cast p1, Lndg;

    .line 167
    .line 168
    goto :goto_2

    .line 169
    :pswitch_e
    check-cast p1, Lndg;

    .line 170
    .line 171
    goto :goto_2

    .line 172
    :pswitch_f
    check-cast p1, Lndg;

    .line 173
    .line 174
    goto :goto_2

    .line 175
    :pswitch_10
    check-cast p1, Lndg;

    .line 176
    .line 177
    goto :goto_2

    .line 178
    :pswitch_11
    check-cast p1, Lndg;

    .line 179
    .line 180
    goto :goto_2

    .line 181
    :pswitch_12
    check-cast p1, Leoz;

    .line 182
    .line 183
    iget-object v1, p1, Leoz;->a:Lena;

    .line 184
    .line 185
    goto :goto_2

    .line 186
    :pswitch_13
    check-cast p1, Lsic;

    .line 187
    .line 188
    sget-object v1, Lsic;->a:Lsic;

    .line 189
    .line 190
    :goto_2
    return-object v1

    .line 191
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
