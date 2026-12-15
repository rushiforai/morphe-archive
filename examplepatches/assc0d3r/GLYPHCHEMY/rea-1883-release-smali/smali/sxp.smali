.class public final Lsxp;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:Ljava/lang/Object;

.field b:Ljava/lang/Object;

.field c:Ljava/lang/Object;

.field d:I

.field final synthetic e:Lsxq;

.field final synthetic f:Lacsc;


# direct methods
.method public constructor <init>(Lsxq;Lacsc;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lsxp;->e:Lsxq;

    .line 2
    .line 3
    iput-object p2, p0, Lsxp;->f:Lacsc;

    .line 4
    .line 5
    const/4 p1, 0x2

    .line 6
    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladci;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Lsxp;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lsxp;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 8

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lsxp;->d:I

    .line 4
    .line 5
    const-string v2, "InteractionManager.kt"

    .line 6
    .line 7
    const/4 v3, 0x1

    .line 8
    if-eqz v1, :cond_1

    .line 9
    .line 10
    if-eq v1, v3, :cond_0

    .line 11
    .line 12
    iget-object v0, p0, Lsxp;->b:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast v0, Lsxo;

    .line 15
    .line 16
    iget-object p0, p0, Lsxp;->a:Ljava/lang/Object;

    .line 17
    .line 18
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 19
    .line 20
    .line 21
    goto/16 :goto_2

    .line 22
    .line 23
    :cond_0
    iget-object v1, p0, Lsxp;->c:Ljava/lang/Object;

    .line 24
    .line 25
    iget-object v3, p0, Lsxp;->b:Ljava/lang/Object;

    .line 26
    .line 27
    check-cast v3, Lsxq;

    .line 28
    .line 29
    iget-object v4, p0, Lsxp;->a:Ljava/lang/Object;

    .line 30
    .line 31
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    iget-object p1, p0, Lsxp;->e:Lsxq;

    .line 39
    .line 40
    iget-object v1, p0, Lsxp;->f:Lacsc;

    .line 41
    .line 42
    iget-object v4, p1, Lsxq;->c:Ladno;

    .line 43
    .line 44
    iput-object v4, p0, Lsxp;->a:Ljava/lang/Object;

    .line 45
    .line 46
    iput-object p1, p0, Lsxp;->b:Ljava/lang/Object;

    .line 47
    .line 48
    iput-object v1, p0, Lsxp;->c:Ljava/lang/Object;

    .line 49
    .line 50
    iput v3, p0, Lsxp;->d:I

    .line 51
    .line 52
    invoke-virtual {v4, p0}, Ladno;->b(Lacvx;)Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object v3

    .line 56
    if-eq v3, v0, :cond_5

    .line 57
    .line 58
    move-object v3, p1

    .line 59
    :goto_0
    :try_start_1
    sget-object p1, Lsxq;->a:Lxhg;

    .line 60
    .line 61
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    const-string v5, "com/google/android/libraries/inputmethod/voice/smartdictation/service/interaction/InteractionManager"

    .line 66
    .line 67
    const-string v6, "startInteraction$<anonymous>$<anonymous>"

    .line 68
    .line 69
    const/16 v7, 0x25

    .line 70
    .line 71
    invoke-interface {p1, v5, v6, v7, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 72
    .line 73
    .line 74
    move-result-object p1

    .line 75
    check-cast p1, Lxhd;

    .line 76
    .line 77
    const-string v2, "#startInteraction [SD]"

    .line 78
    .line 79
    invoke-interface {p1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    iget-object p1, v3, Lsxq;->e:Llhc;

    .line 83
    .line 84
    const/4 v2, 0x0

    .line 85
    if-eqz v1, :cond_4

    .line 86
    .line 87
    new-instance v5, Leuc;

    .line 88
    .line 89
    iget-object p1, p1, Llhc;->a:Ljava/lang/Object;

    .line 90
    .line 91
    check-cast p1, Leuq;

    .line 92
    .line 93
    invoke-direct {v5, p1, v1}, Leuc;-><init>(Leuq;Lacsc;)V

    .line 94
    .line 95
    .line 96
    iget-object p1, v5, Leuc;->ai:Labug;

    .line 97
    .line 98
    invoke-interface {p1}, Labug;->get()Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object p1

    .line 102
    check-cast p1, Lsxo;

    .line 103
    .line 104
    iget-object v1, v3, Lsxq;->d:Ladjd;

    .line 105
    .line 106
    :goto_1
    invoke-virtual {v1}, Ladjd;->c()Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object v3

    .line 110
    move-object v5, v3

    .line 111
    check-cast v5, Lsxo;

    .line 112
    .line 113
    invoke-virtual {v1, v3, p1}, Ladjd;->f(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 114
    .line 115
    .line 116
    move-result v3

    .line 117
    if-eqz v3, :cond_3

    .line 118
    .line 119
    if-eqz v5, :cond_2

    .line 120
    .line 121
    iput-object v4, p0, Lsxp;->a:Ljava/lang/Object;

    .line 122
    .line 123
    iput-object p1, p0, Lsxp;->b:Ljava/lang/Object;

    .line 124
    .line 125
    iput-object v2, p0, Lsxp;->c:Ljava/lang/Object;

    .line 126
    .line 127
    const/4 v1, 0x2

    .line 128
    iput v1, p0, Lsxp;->d:I

    .line 129
    .line 130
    invoke-virtual {v5, p0}, Lsxo;->b(Lacvx;)Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 134
    if-eq p0, v0, :cond_5

    .line 135
    .line 136
    move-object v0, p1

    .line 137
    move-object p1, p0

    .line 138
    move-object p0, v4

    .line 139
    :goto_2
    :try_start_2
    check-cast p1, Ljava/lang/Boolean;

    .line 140
    .line 141
    move-object p1, v0

    .line 142
    goto :goto_3

    .line 143
    :cond_2
    move-object p0, v4

    .line 144
    :goto_3
    const-string v0, "Interaction.kt"

    .line 145
    .line 146
    sget-object v1, Lsxo;->a:Lxhg;

    .line 147
    .line 148
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 149
    .line 150
    .line 151
    move-result-object v1

    .line 152
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/interaction/Interaction"

    .line 153
    .line 154
    const-string v3, "start"

    .line 155
    .line 156
    const/16 v4, 0x38

    .line 157
    .line 158
    invoke-interface {v1, v2, v3, v4, v0}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 159
    .line 160
    .line 161
    move-result-object v0

    .line 162
    check-cast v0, Lxhd;

    .line 163
    .line 164
    const-string v1, "Starting %s [SD]"

    .line 165
    .line 166
    iget-object v2, p1, Lsxo;->e:Ljava/lang/String;

    .line 167
    .line 168
    invoke-interface {v0, v1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 169
    .line 170
    .line 171
    iget-object v0, p1, Lsxo;->d:Lsxl;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 172
    .line 173
    check-cast p0, Ladno;

    .line 174
    .line 175
    invoke-virtual {p0}, Ladno;->d()V

    .line 176
    .line 177
    .line 178
    goto :goto_5

    .line 179
    :catchall_0
    move-exception p1

    .line 180
    goto :goto_4

    .line 181
    :cond_3
    goto :goto_1

    .line 182
    :cond_4
    :try_start_3
    throw v2
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 183
    :catchall_1
    move-exception p0

    .line 184
    move-object p1, p0

    .line 185
    move-object p0, v4

    .line 186
    :goto_4
    check-cast p0, Ladno;

    .line 187
    .line 188
    invoke-virtual {p0}, Ladno;->d()V

    .line 189
    .line 190
    .line 191
    throw p1

    .line 192
    :cond_5
    :goto_5
    return-object v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 1

    .line 1
    new-instance p1, Lsxp;

    .line 2
    .line 3
    iget-object v0, p0, Lsxp;->e:Lsxq;

    .line 4
    .line 5
    iget-object p0, p0, Lsxp;->f:Lacsc;

    .line 6
    .line 7
    invoke-direct {p1, v0, p0, p2}, Lsxp;-><init>(Lsxq;Lacsc;Lacvx;)V

    .line 8
    .line 9
    .line 10
    return-object p1
.end method
