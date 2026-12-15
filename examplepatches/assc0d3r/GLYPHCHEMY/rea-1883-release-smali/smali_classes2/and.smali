.class public final synthetic Land;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Larr;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Land;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Land;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Land;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final h(Lars;)V
    .locals 6

    .line 1
    iget v0, p0, Land;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_7

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    iget-object p1, p0, Land;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iget-object p0, p0, Land;->a:Ljava/lang/Object;

    .line 11
    .line 12
    invoke-interface {p1, p0}, Larr;->h(Lars;)V

    .line 13
    .line 14
    .line 15
    return-void

    .line 16
    :cond_0
    iget-object v0, p0, Land;->a:Ljava/lang/Object;

    .line 17
    .line 18
    :try_start_0
    invoke-interface {p1}, Lars;->f()Lamm;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    if-eqz p1, :cond_8

    .line 23
    .line 24
    move-object v1, v0

    .line 25
    check-cast v1, Lqv;

    .line 26
    .line 27
    iget-boolean v1, v1, Lqv;->b:Z

    .line 28
    .line 29
    if-nez v1, :cond_6

    .line 30
    .line 31
    move-object v1, v0

    .line 32
    check-cast v1, Lqv;

    .line 33
    .line 34
    iget-boolean v1, v1, Lqv;->c:Z

    .line 35
    .line 36
    if-nez v1, :cond_6

    .line 37
    .line 38
    move-object v1, v0

    .line 39
    check-cast v1, Lqv;

    .line 40
    .line 41
    iget-boolean v1, v1, Lqv;->d:Z

    .line 42
    .line 43
    if-nez v1, :cond_6

    .line 44
    .line 45
    move-object v1, v0

    .line 46
    check-cast v1, Lqv;

    .line 47
    .line 48
    iget-object v1, v1, Lqv;->e:Lane;
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_0

    .line 49
    .line 50
    iget-object p0, p0, Land;->b:Ljava/lang/Object;

    .line 51
    .line 52
    if-ne v1, p0, :cond_6

    .line 53
    .line 54
    :try_start_1
    move-object v1, v0

    .line 55
    check-cast v1, Lqv;

    .line 56
    .line 57
    iget-object v1, v1, Lqv;->f:Lbxi;

    .line 58
    .line 59
    invoke-interface {p1}, Lamm;->e()Lamg;

    .line 60
    .line 61
    .line 62
    move-result-object v2

    .line 63
    invoke-static {v2}, Lauh;->Q(Lamg;)Lapp;

    .line 64
    .line 65
    .line 66
    move-result-object v2

    .line 67
    if-eqz v2, :cond_3

    .line 68
    .line 69
    invoke-interface {v2}, Lapp;->d()Lapm;

    .line 70
    .line 71
    .line 72
    move-result-object v3

    .line 73
    sget-object v4, Lapm;->f:Lapm;

    .line 74
    .line 75
    if-eq v3, v4, :cond_1

    .line 76
    .line 77
    invoke-interface {v2}, Lapp;->d()Lapm;

    .line 78
    .line 79
    .line 80
    move-result-object v3

    .line 81
    sget-object v4, Lapm;->d:Lapm;

    .line 82
    .line 83
    if-ne v3, v4, :cond_3

    .line 84
    .line 85
    :cond_1
    invoke-interface {v2}, Lapp;->c()Lapl;

    .line 86
    .line 87
    .line 88
    move-result-object v3

    .line 89
    sget-object v4, Lapl;->e:Lapl;

    .line 90
    .line 91
    if-ne v3, v4, :cond_3

    .line 92
    .line 93
    invoke-interface {v2}, Lapp;->e()Lapn;

    .line 94
    .line 95
    .line 96
    move-result-object v2

    .line 97
    sget-object v3, Lapn;->d:Lapn;

    .line 98
    .line 99
    if-ne v2, v3, :cond_3

    .line 100
    .line 101
    iget-object v2, v1, Lbxi;->a:Ljava/lang/Object;

    .line 102
    .line 103
    monitor-enter v2
    :try_end_1
    .catch Ljava/lang/IllegalStateException; {:try_start_1 .. :try_end_1} :catch_0

    .line 104
    :try_start_2
    iget-object v3, v1, Lbxi;->b:Ljava/lang/Object;

    .line 105
    .line 106
    move-object v4, v3

    .line 107
    check-cast v4, Ljava/util/ArrayDeque;

    .line 108
    .line 109
    invoke-virtual {v4}, Ljava/util/ArrayDeque;->size()I

    .line 110
    .line 111
    .line 112
    move-result v4

    .line 113
    const/4 v5, 0x3

    .line 114
    if-lt v4, v5, :cond_2

    .line 115
    .line 116
    invoke-virtual {v1}, Lbxi;->h()Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    move-result-object v1

    .line 120
    goto :goto_0

    .line 121
    :cond_2
    const/4 v1, 0x0

    .line 122
    :goto_0
    check-cast v3, Ljava/util/ArrayDeque;

    .line 123
    .line 124
    invoke-virtual {v3, p1}, Ljava/util/ArrayDeque;->addFirst(Ljava/lang/Object;)V

    .line 125
    .line 126
    .line 127
    monitor-exit v2
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 128
    if-eqz v1, :cond_4

    .line 129
    .line 130
    :try_start_3
    invoke-static {v1}, Ljz;->z(Ljava/lang/Object;)V
    :try_end_3
    .catch Ljava/lang/IllegalStateException; {:try_start_3 .. :try_end_3} :catch_0

    .line 131
    .line 132
    .line 133
    goto :goto_2

    .line 134
    :goto_1
    :try_start_4
    monitor-exit v2
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 135
    :try_start_5
    throw p0

    .line 136
    :catchall_0
    move-exception p0

    .line 137
    goto :goto_1

    .line 138
    :cond_3
    invoke-static {p1}, Ljz;->z(Ljava/lang/Object;)V

    .line 139
    .line 140
    .line 141
    :cond_4
    :goto_2
    move-object p1, v0

    .line 142
    check-cast p1, Lqv;

    .line 143
    .line 144
    iget-boolean p1, p1, Lqv;->b:Z

    .line 145
    .line 146
    if-nez p1, :cond_5

    .line 147
    .line 148
    move-object p1, v0

    .line 149
    check-cast p1, Lqv;

    .line 150
    .line 151
    iget-boolean p1, p1, Lqv;->c:Z

    .line 152
    .line 153
    if-nez p1, :cond_5

    .line 154
    .line 155
    move-object p1, v0

    .line 156
    check-cast p1, Lqv;

    .line 157
    .line 158
    iget-boolean p1, p1, Lqv;->d:Z

    .line 159
    .line 160
    if-nez p1, :cond_5

    .line 161
    .line 162
    move-object p1, v0

    .line 163
    check-cast p1, Lqv;

    .line 164
    .line 165
    iget-object p1, p1, Lqv;->e:Lane;

    .line 166
    .line 167
    if-eq p1, p0, :cond_8

    .line 168
    .line 169
    :cond_5
    check-cast v0, Lqv;

    .line 170
    .line 171
    invoke-virtual {v0}, Lqv;->b()V

    .line 172
    .line 173
    .line 174
    goto :goto_3

    .line 175
    :cond_6
    invoke-interface {p1}, Lamm;->close()V
    :try_end_5
    .catch Ljava/lang/IllegalStateException; {:try_start_5 .. :try_end_5} :catch_0

    .line 176
    .line 177
    .line 178
    goto :goto_3

    .line 179
    :catch_0
    const-string p0, "CXCP"

    .line 180
    .line 181
    const/4 p1, 0x6

    .line 182
    invoke-static {p0, p1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 183
    .line 184
    .line 185
    move-result p0

    .line 186
    if-eqz p0, :cond_8

    .line 187
    .line 188
    const-string p0, "CXCP"

    .line 189
    .line 190
    const-string p1, "Failed to acquire latest image"

    .line 191
    .line 192
    invoke-static {p0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 193
    .line 194
    .line 195
    goto :goto_3

    .line 196
    :cond_7
    iget-object p1, p0, Land;->b:Ljava/lang/Object;

    .line 197
    .line 198
    iget-object p0, p0, Land;->a:Ljava/lang/Object;

    .line 199
    .line 200
    invoke-interface {p1, p0}, Larr;->h(Lars;)V

    .line 201
    .line 202
    .line 203
    :cond_8
    :goto_3
    return-void
.end method
