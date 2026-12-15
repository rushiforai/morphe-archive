.class final Lpcr;
.super Lplm;
.source "PG"


# instance fields
.field final synthetic a:Lpcu;


# direct methods
.method public constructor <init>(Lpcu;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpcr;->a:Lpcu;

    .line 5
    .line 6
    invoke-direct {p0}, Lplm;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;Landroid/os/Bundle;)V
    .locals 7

    .line 1
    iget-object p0, p0, Lpcr;->a:Lpcu;

    .line 2
    .line 3
    const-string v0, "SMART_COMPOSE_ACTION"

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const/4 v1, 0x1

    .line 10
    const/4 v2, 0x0

    .line 11
    if-eqz v0, :cond_4

    .line 12
    .line 13
    const-string p1, "smart_compose_status"

    .line 14
    .line 15
    invoke-virtual {p2, p1}, Landroid/os/Bundle;->get(Ljava/lang/String;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    const-string p2, "Show"

    .line 20
    .line 21
    invoke-virtual {p2, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result p2

    .line 25
    const/4 v0, 0x2

    .line 26
    if-eqz p2, :cond_0

    .line 27
    .line 28
    move p2, v1

    .line 29
    goto :goto_1

    .line 30
    :cond_0
    const-string p2, "Hide_Accept"

    .line 31
    .line 32
    invoke-virtual {p2, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 33
    .line 34
    .line 35
    move-result p2

    .line 36
    if-eqz p2, :cond_2

    .line 37
    .line 38
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 39
    .line 40
    .line 41
    move-result-wide v3

    .line 42
    iget-wide v5, p0, Lpcu;->i:J

    .line 43
    .line 44
    sub-long/2addr v3, v5

    .line 45
    sget-object p2, Lpcq;->b:Lomh;

    .line 46
    .line 47
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object p2

    .line 51
    check-cast p2, Ljava/lang/Long;

    .line 52
    .line 53
    invoke-virtual {p2}, Ljava/lang/Long;->longValue()J

    .line 54
    .line 55
    .line 56
    move-result-wide v5

    .line 57
    cmp-long p2, v3, v5

    .line 58
    .line 59
    if-gez p2, :cond_1

    .line 60
    .line 61
    move p2, v0

    .line 62
    goto :goto_0

    .line 63
    :cond_1
    const/4 p2, 0x4

    .line 64
    goto :goto_0

    .line 65
    :cond_2
    const-string p2, "Hide_Dismiss"

    .line 66
    .line 67
    invoke-virtual {p2, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 68
    .line 69
    .line 70
    move-result p2

    .line 71
    if-eqz p2, :cond_3

    .line 72
    .line 73
    const/4 p2, 0x3

    .line 74
    :goto_0
    move v3, v2

    .line 75
    goto :goto_2

    .line 76
    :cond_3
    move p2, v2

    .line 77
    :goto_1
    move v3, p2

    .line 78
    :goto_2
    iget-object v4, p0, Lpcu;->b:Lqhw;

    .line 79
    .line 80
    sget-object v5, Lpdh;->a:Lpdh;

    .line 81
    .line 82
    iget-object v6, p0, Lpcu;->h:Ljava/lang/String;

    .line 83
    .line 84
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 85
    .line 86
    .line 87
    move-result-object p2

    .line 88
    new-array v0, v0, [Ljava/lang/Object;

    .line 89
    .line 90
    aput-object v6, v0, v2

    .line 91
    .line 92
    aput-object p2, v0, v1

    .line 93
    .line 94
    invoke-interface {v4, v5, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 95
    .line 96
    .line 97
    iput-boolean v3, p0, Lpcu;->e:Z

    .line 98
    .line 99
    sget-object p2, Lpcu;->a:Lxhg;

    .line 100
    .line 101
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 102
    .line 103
    .line 104
    move-result-object p2

    .line 105
    check-cast p2, Lxhd;

    .line 106
    .line 107
    const/16 v0, 0x15e

    .line 108
    .line 109
    const-string v1, "AppSmartComposeSwipeSpaceExtension.java"

    .line 110
    .line 111
    const-string v2, "com/google/android/libraries/inputmethod/inlinesuggestion/AppSmartComposeSwipeSpaceExtension"

    .line 112
    .line 113
    const-string v3, "onAppPrivateCommandInternal"

    .line 114
    .line 115
    invoke-interface {p2, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 116
    .line 117
    .line 118
    move-result-object p2

    .line 119
    check-cast p2, Lxhd;

    .line 120
    .line 121
    iget-boolean v0, p0, Lpcu;->e:Z

    .line 122
    .line 123
    const-string v1, "SMART_COMPOSE_ACTION status=%s, isSmartComposeShowing=%b"

    .line 124
    .line 125
    invoke-interface {p2, v1, p1, v0}, Lxhd;->J(Ljava/lang/String;Ljava/lang/Object;Z)V

    .line 126
    .line 127
    .line 128
    iget-boolean p0, p0, Lpcu;->e:Z

    .line 129
    .line 130
    invoke-static {p0}, Lpjh;->u(Z)V

    .line 131
    .line 132
    .line 133
    goto :goto_3

    .line 134
    :cond_4
    const-string v0, "SMART_COMPOSE_TOOLTIP_ACTION"

    .line 135
    .line 136
    invoke-static {p1, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 137
    .line 138
    .line 139
    move-result p1

    .line 140
    if-eqz p1, :cond_7

    .line 141
    .line 142
    const-string p1, "tooltip_action"

    .line 143
    .line 144
    invoke-virtual {p2, p1}, Landroid/os/Bundle;->get(Ljava/lang/String;)Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    move-result-object p1

    .line 148
    iget-boolean p2, p0, Lpcu;->f:Z

    .line 149
    .line 150
    if-nez p2, :cond_5

    .line 151
    .line 152
    const-string p2, "Display"

    .line 153
    .line 154
    invoke-static {p1, p2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 155
    .line 156
    .line 157
    move-result p2

    .line 158
    if-eqz p2, :cond_5

    .line 159
    .line 160
    iput-boolean v1, p0, Lpcu;->f:Z

    .line 161
    .line 162
    invoke-virtual {p0}, Lpcu;->v()V

    .line 163
    .line 164
    .line 165
    iget-object p1, p0, Lpcu;->d:Lpgl;

    .line 166
    .line 167
    if-nez p1, :cond_7

    .line 168
    .line 169
    new-instance p1, Lpct;

    .line 170
    .line 171
    invoke-direct {p1, p0}, Lpct;-><init>(Lpcu;)V

    .line 172
    .line 173
    .line 174
    iput-object p1, p0, Lpcu;->d:Lpgl;

    .line 175
    .line 176
    iget-object p0, p0, Lpcu;->d:Lpgl;

    .line 177
    .line 178
    sget-object p1, Lyav;->a:Lyav;

    .line 179
    .line 180
    invoke-virtual {p0, p1}, Lpgl;->h(Ljava/util/concurrent/Executor;)V

    .line 181
    .line 182
    .line 183
    goto :goto_3

    .line 184
    :cond_5
    iget-boolean p2, p0, Lpcu;->f:Z

    .line 185
    .line 186
    if-eqz p2, :cond_7

    .line 187
    .line 188
    const-string p2, "Dismiss"

    .line 189
    .line 190
    invoke-static {p1, p2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 191
    .line 192
    .line 193
    move-result p1

    .line 194
    if-eqz p1, :cond_7

    .line 195
    .line 196
    iput-boolean v2, p0, Lpcu;->f:Z

    .line 197
    .line 198
    iget-object p1, p0, Lpcu;->d:Lpgl;

    .line 199
    .line 200
    if-eqz p1, :cond_6

    .line 201
    .line 202
    invoke-virtual {p1}, Lpgl;->j()V

    .line 203
    .line 204
    .line 205
    const/4 p1, 0x0

    .line 206
    iput-object p1, p0, Lpcu;->d:Lpgl;

    .line 207
    .line 208
    :cond_6
    invoke-virtual {p0}, Lpcu;->t()V

    .line 209
    .line 210
    .line 211
    invoke-virtual {p0}, Lpcu;->u()V

    .line 212
    .line 213
    .line 214
    :cond_7
    :goto_3
    return-void
.end method
