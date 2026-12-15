.class public abstract Lvib;
.super Landroid/content/BroadcastReceiver;
.source "PG"


# instance fields
.field private volatile a:Lcdy;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Landroid/content/BroadcastReceiver;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method protected abstract a(Lvhy;)V
.end method

.method protected abstract c(Landroid/content/Intent;)V
.end method

.method protected d(Landroid/content/Context;)Lkvl;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final onReceive(Landroid/content/Context;Landroid/content/Intent;)V
    .locals 10

    .line 1
    iget-object v0, p0, Lvib;->a:Lcdy;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-nez v0, :cond_2

    .line 5
    .line 6
    monitor-enter p0

    .line 7
    :try_start_0
    iget-object v0, p0, Lvib;->a:Lcdy;

    .line 8
    .line 9
    if-nez v0, :cond_1

    .line 10
    .line 11
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {v0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    new-instance v2, Lvhy;

    .line 20
    .line 21
    invoke-direct {v2, v0}, Lvhy;-><init>(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {p0, v2}, Lvib;->a(Lvhy;)V

    .line 25
    .line 26
    .line 27
    new-instance v0, Ladng;

    .line 28
    .line 29
    iget-object v3, v2, Lvhy;->a:Ljava/lang/String;

    .line 30
    .line 31
    iget-object v4, v2, Lvhy;->b:Lwza;

    .line 32
    .line 33
    invoke-virtual {v4, v1}, Lwza;->f(Z)Lwze;

    .line 34
    .line 35
    .line 36
    iget-object v4, v2, Lvhy;->c:Lvhz;

    .line 37
    .line 38
    iget-object v5, v2, Lvhy;->e:Ljava/lang/Boolean;

    .line 39
    .line 40
    iget-object v2, v2, Lvhy;->f:Ljava/lang/Boolean;

    .line 41
    .line 42
    invoke-direct {v0, v3, v4, v5, v2}, Ladng;-><init>(Ljava/lang/String;Lvhz;Ljava/lang/Boolean;Ljava/lang/Boolean;)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {p0, p1}, Lvib;->d(Landroid/content/Context;)Lkvl;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    if-eqz p1, :cond_0

    .line 50
    .line 51
    new-instance p1, Lcdy;

    .line 52
    .line 53
    invoke-direct {p1, v0}, Lcdy;-><init>(Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    iput-object p1, p0, Lvib;->a:Lcdy;

    .line 57
    .line 58
    move-object v0, p1

    .line 59
    goto :goto_0

    .line 60
    :cond_0
    new-instance p1, Ljava/lang/NullPointerException;

    .line 61
    .line 62
    const-string p2, "Null resultLogger"

    .line 63
    .line 64
    invoke-direct {p1, p2}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    throw p1

    .line 68
    :cond_1
    :goto_0
    monitor-exit p0

    .line 69
    goto :goto_2

    .line 70
    :goto_1
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 71
    throw p1

    .line 72
    :catchall_0
    move-exception v0

    .line 73
    move-object p1, v0

    .line 74
    goto :goto_1

    .line 75
    :cond_2
    :goto_2
    invoke-virtual {v0}, Lcdy;->I()Z

    .line 76
    .line 77
    .line 78
    move-result p1

    .line 79
    if-nez p1, :cond_3

    .line 80
    .line 81
    invoke-virtual {v0}, Lcdy;->H()Z

    .line 82
    .line 83
    .line 84
    move-result p1

    .line 85
    if-eqz p1, :cond_a

    .line 86
    .line 87
    :cond_3
    if-eqz p2, :cond_a

    .line 88
    .line 89
    sget-object p1, Lwpq;->a:Lwsp;

    .line 90
    .line 91
    invoke-static {p1}, Lwsi;->b(Lwsp;)Lwsi;

    .line 92
    .line 93
    .line 94
    move-result-object p1

    .line 95
    invoke-virtual {p2}, Landroid/content/Intent;->getExtras()Landroid/os/Bundle;

    .line 96
    .line 97
    .line 98
    move-result-object v2

    .line 99
    if-eqz v2, :cond_4

    .line 100
    .line 101
    invoke-virtual {v2}, Landroid/os/Bundle;->keySet()Ljava/util/Set;

    .line 102
    .line 103
    .line 104
    move-result-object v2

    .line 105
    invoke-static {v2}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 106
    .line 107
    .line 108
    move-result-object v2

    .line 109
    goto :goto_3

    .line 110
    :cond_4
    sget-object v2, Lxej;->a:Lxej;

    .line 111
    .line 112
    :goto_3
    iget-object v3, v0, Lcdy;->a:Ljava/lang/Object;

    .line 113
    .line 114
    invoke-virtual {v0}, Lcdy;->I()Z

    .line 115
    .line 116
    .line 117
    move-result v4

    .line 118
    if-nez v4, :cond_5

    .line 119
    .line 120
    invoke-virtual {v0}, Lcdy;->H()Z

    .line 121
    .line 122
    .line 123
    move-result v4

    .line 124
    if-eqz v4, :cond_5

    .line 125
    .line 126
    move-object v4, v3

    .line 127
    check-cast v4, Ladng;

    .line 128
    .line 129
    invoke-virtual {v4, p2, v1}, Ladng;->c(Landroid/content/Intent;Z)Lvia;

    .line 130
    .line 131
    .line 132
    move-result-object p2

    .line 133
    goto :goto_4

    .line 134
    :cond_5
    move-object v1, v3

    .line 135
    check-cast v1, Ladng;

    .line 136
    .line 137
    const/4 v4, 0x0

    .line 138
    invoke-virtual {v1, p2, v4}, Ladng;->c(Landroid/content/Intent;Z)Lvia;

    .line 139
    .line 140
    .line 141
    move-result-object p2

    .line 142
    :goto_4
    move-object v5, p2

    .line 143
    check-cast v3, Ladng;

    .line 144
    .line 145
    iget-object p2, v3, Ladng;->a:Ljava/lang/Object;

    .line 146
    .line 147
    if-eqz p2, :cond_9

    .line 148
    .line 149
    invoke-static {v2}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 150
    .line 151
    .line 152
    move-result-object v7

    .line 153
    invoke-virtual {p1}, Lwsi;->c()Lj$/time/Duration;

    .line 154
    .line 155
    .line 156
    move-result-object v8

    .line 157
    if-eqz v8, :cond_8

    .line 158
    .line 159
    sget-object v9, Lvhu;->d:Lvhu;

    .line 160
    .line 161
    if-eqz v7, :cond_7

    .line 162
    .line 163
    new-instance v4, Lvhv;

    .line 164
    .line 165
    move-object v6, p2

    .line 166
    check-cast v6, Ljava/lang/String;

    .line 167
    .line 168
    invoke-direct/range {v4 .. v9}, Lvhv;-><init>(Lvia;Ljava/lang/String;Lxaf;Lj$/time/Duration;Lvhu;)V

    .line 169
    .line 170
    .line 171
    invoke-virtual {v0}, Lcdy;->H()Z

    .line 172
    .line 173
    .line 174
    move-result p1

    .line 175
    if-eqz p1, :cond_6

    .line 176
    .line 177
    sget p1, Lmbu;->b:I

    .line 178
    .line 179
    :cond_6
    iget-object p1, v4, Lvhv;->a:Lvia;

    .line 180
    .line 181
    iget-object p2, p1, Lvia;->a:Landroid/content/Intent;

    .line 182
    .line 183
    goto :goto_5

    .line 184
    :cond_7
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 185
    .line 186
    const-string p1, " originalExtras"

    .line 187
    .line 188
    const-string p2, "Missing required properties:"

    .line 189
    .line 190
    invoke-virtual {p2, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 191
    .line 192
    .line 193
    move-result-object p1

    .line 194
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 195
    .line 196
    .line 197
    throw p0

    .line 198
    :cond_8
    new-instance p0, Ljava/lang/NullPointerException;

    .line 199
    .line 200
    const-string p1, "Null sanitizationTime"

    .line 201
    .line 202
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 203
    .line 204
    .line 205
    throw p0

    .line 206
    :cond_9
    new-instance p0, Ljava/lang/NullPointerException;

    .line 207
    .line 208
    const-string p1, "Null className"

    .line 209
    .line 210
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 211
    .line 212
    .line 213
    throw p0

    .line 214
    :cond_a
    :goto_5
    invoke-virtual {p0, p2}, Lvib;->c(Landroid/content/Intent;)V

    .line 215
    .line 216
    .line 217
    return-void
.end method
