.class public final synthetic Leux;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 10
    iput p1, p0, Leux;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lxoq;I)V
    .locals 0

    .line 1
    iput p2, p0, Leux;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 4

    .line 1
    iget p0, p0, Leux;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_6

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_5

    .line 7
    .line 8
    const/4 v1, 0x4

    .line 9
    packed-switch p0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    return-void

    .line 13
    :pswitch_0
    invoke-static {}, Lvde;->e()V

    .line 14
    .line 15
    .line 16
    return-void

    .line 17
    :pswitch_1
    sget-object p0, Lsxy;->a:Lxhg;

    .line 18
    .line 19
    return-void

    .line 20
    :pswitch_2
    sget-object p0, Lrvz;->b:Lomh;

    .line 21
    .line 22
    return-void

    .line 23
    :pswitch_3
    sget-object p0, Lrvz;->b:Lomh;

    .line 24
    .line 25
    return-void

    .line 26
    :pswitch_4
    invoke-static {}, Lphf;->a()Landroid/content/Context;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    new-instance v2, Lrfu;

    .line 31
    .line 32
    invoke-direct {v2, v1}, Lrfu;-><init>(I)V

    .line 33
    .line 34
    .line 35
    const-string v1, "ENTER_PREF_HEADER"

    .line 36
    .line 37
    const v3, 0x7f140a76

    .line 38
    .line 39
    .line 40
    invoke-virtual {v2, v1, v3}, Lrfu;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    .line 41
    .line 42
    .line 43
    const-string v1, "ARGUMENT_EXIT_ON_APPLY"

    .line 44
    .line 45
    invoke-virtual {v2, v1, v0}, Lrfu;->putExtra(Ljava/lang/String;Z)Landroid/content/Intent;

    .line 46
    .line 47
    .line 48
    invoke-static {p0, v2}, Lppj;->f(Landroid/content/Context;Lrfu;)Z

    .line 49
    .line 50
    .line 51
    return-void

    .line 52
    :pswitch_5
    sget-object p0, Lrfw;->e:Lomh;

    .line 53
    .line 54
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    check-cast p0, Ljava/lang/Boolean;

    .line 59
    .line 60
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 61
    .line 62
    .line 63
    move-result p0

    .line 64
    if-eqz p0, :cond_0

    .line 65
    .line 66
    sget-object p0, Lpmd;->d:Lqpc;

    .line 67
    .line 68
    invoke-static {p0}, Lqpg;->f(Lqpc;)Z

    .line 69
    .line 70
    .line 71
    move-result p0

    .line 72
    if-nez p0, :cond_0

    .line 73
    .line 74
    invoke-static {}, Lrgr;->a()V

    .line 75
    .line 76
    .line 77
    goto :goto_1

    .line 78
    :cond_0
    invoke-static {}, Lphf;->a()Landroid/content/Context;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    new-instance v0, Lrfu;

    .line 83
    .line 84
    invoke-direct {v0, v1}, Lrfu;-><init>(I)V

    .line 85
    .line 86
    .line 87
    invoke-static {p0, v0}, Lppj;->f(Landroid/content/Context;Lrfu;)Z

    .line 88
    .line 89
    .line 90
    goto :goto_1

    .line 91
    :pswitch_6
    invoke-static {}, Lphf;->a()Landroid/content/Context;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    if-eqz p0, :cond_7

    .line 96
    .line 97
    invoke-static {}, Lmtq;->a()Lmsa;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    new-instance v1, Lrfu;

    .line 102
    .line 103
    const/16 v2, 0x15

    .line 104
    .line 105
    invoke-direct {v1, v2}, Lrfu;-><init>(I)V

    .line 106
    .line 107
    .line 108
    sget-object v2, Lmsa;->a:Lmsa;

    .line 109
    .line 110
    if-eq v0, v2, :cond_1

    .line 111
    .line 112
    sget-object v2, Lmsa;->f:Lmsa;

    .line 113
    .line 114
    if-ne v0, v2, :cond_2

    .line 115
    .line 116
    :cond_1
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 117
    .line 118
    const/16 v3, 0x22

    .line 119
    .line 120
    if-lt v2, v3, :cond_2

    .line 121
    .line 122
    const v0, 0x7f140a75

    .line 123
    .line 124
    .line 125
    filled-new-array {v0}, [I

    .line 126
    .line 127
    .line 128
    move-result-object v0

    .line 129
    invoke-virtual {v1, p0, v0}, Lrfu;->a(Landroid/content/Context;[I)V

    .line 130
    .line 131
    .line 132
    goto :goto_0

    .line 133
    :cond_2
    sget-object v2, Lmsa;->c:Lmsa;

    .line 134
    .line 135
    if-ne v0, v2, :cond_3

    .line 136
    .line 137
    const v0, 0x7f140a79

    .line 138
    .line 139
    .line 140
    filled-new-array {v0}, [I

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    invoke-virtual {v1, p0, v0}, Lrfu;->a(Landroid/content/Context;[I)V

    .line 145
    .line 146
    .line 147
    goto :goto_0

    .line 148
    :cond_3
    sget-object v2, Lmsa;->b:Lmsa;

    .line 149
    .line 150
    if-ne v0, v2, :cond_4

    .line 151
    .line 152
    const v0, 0x7f140a70

    .line 153
    .line 154
    .line 155
    filled-new-array {v0}, [I

    .line 156
    .line 157
    .line 158
    move-result-object v0

    .line 159
    invoke-virtual {v1, p0, v0}, Lrfu;->a(Landroid/content/Context;[I)V

    .line 160
    .line 161
    .line 162
    :cond_4
    :goto_0
    invoke-static {p0, v1}, Lppj;->f(Landroid/content/Context;Lrfu;)Z

    .line 163
    .line 164
    .line 165
    goto :goto_1

    .line 166
    :pswitch_7
    invoke-static {}, Lrcj;->a()V

    .line 167
    .line 168
    .line 169
    goto :goto_1

    .line 170
    :pswitch_8
    sget-object p0, Lqbo;->a:Lxhg;

    .line 171
    .line 172
    goto :goto_1

    .line 173
    :pswitch_9
    sget p0, Lofn;->a:I

    .line 174
    .line 175
    sget-object p0, Loid;->a:Lomh;

    .line 176
    .line 177
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 178
    .line 179
    .line 180
    move-result-object p0

    .line 181
    check-cast p0, Ljava/lang/Boolean;

    .line 182
    .line 183
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 184
    .line 185
    .line 186
    move-result p0

    .line 187
    if-eqz p0, :cond_7

    .line 188
    .line 189
    invoke-static {}, Lofn;->a()Lofl;

    .line 190
    .line 191
    .line 192
    goto :goto_1

    .line 193
    :cond_5
    sget-object p0, Leva;->a:Lona;

    .line 194
    .line 195
    goto :goto_1

    .line 196
    :cond_6
    invoke-static {}, Lplp;->a()V

    .line 197
    .line 198
    .line 199
    :cond_7
    :goto_1
    return-void

    .line 200
    nop

    .line 201
    :pswitch_data_0
    .packed-switch 0x5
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
