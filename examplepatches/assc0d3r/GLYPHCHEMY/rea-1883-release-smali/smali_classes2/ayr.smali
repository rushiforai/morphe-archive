.class public final Layr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lamw;


# instance fields
.field public final synthetic a:Landroidx/camera/view/PreviewView;


# direct methods
.method public constructor <init>(Landroidx/camera/view/PreviewView;)V
    .locals 0

    .line 1
    iput-object p1, p0, Layr;->a:Landroidx/camera/view/PreviewView;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lanq;)V
    .locals 8

    .line 1
    invoke-static {}, La;->ak()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Layr;->a:Landroidx/camera/view/PreviewView;

    .line 8
    .line 9
    invoke-virtual {v0}, Landroidx/camera/view/PreviewView;->getContext()Landroid/content/Context;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-static {v0}, Lbkj;->e(Landroid/content/Context;)Ljava/util/concurrent/Executor;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    new-instance v1, Laqg;

    .line 18
    .line 19
    const/16 v2, 0xf

    .line 20
    .line 21
    const/4 v3, 0x0

    .line 22
    invoke-direct {v1, p0, p1, v2, v3}, Laqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 23
    .line 24
    .line 25
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 26
    .line 27
    .line 28
    return-void

    .line 29
    :cond_0
    const-string v0, "PreviewView"

    .line 30
    .line 31
    const/4 v1, 0x3

    .line 32
    invoke-static {v0, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 33
    .line 34
    .line 35
    iget-object v0, p1, Lanq;->d:Laqf;

    .line 36
    .line 37
    iget-object v1, p0, Layr;->a:Landroidx/camera/view/PreviewView;

    .line 38
    .line 39
    invoke-interface {v0}, Laqf;->d()Laqd;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    iput-object v2, v1, Landroidx/camera/view/PreviewView;->h:Laqd;

    .line 44
    .line 45
    iget-object v1, v1, Landroidx/camera/view/PreviewView;->g:Layv;

    .line 46
    .line 47
    invoke-interface {v0}, Laqf;->d()Laqd;

    .line 48
    .line 49
    .line 50
    move-result-object v2

    .line 51
    invoke-interface {v2}, Laqd;->e()Landroid/graphics/Rect;

    .line 52
    .line 53
    .line 54
    move-result-object v2

    .line 55
    new-instance v3, Landroid/util/Rational;

    .line 56
    .line 57
    invoke-virtual {v2}, Landroid/graphics/Rect;->width()I

    .line 58
    .line 59
    .line 60
    move-result v4

    .line 61
    invoke-virtual {v2}, Landroid/graphics/Rect;->height()I

    .line 62
    .line 63
    .line 64
    move-result v5

    .line 65
    invoke-direct {v3, v4, v5}, Landroid/util/Rational;-><init>(II)V

    .line 66
    .line 67
    .line 68
    monitor-enter v1

    .line 69
    :try_start_0
    iput-object v2, v1, Layv;->b:Landroid/graphics/Rect;

    .line 70
    .line 71
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 72
    iget-object v1, p0, Layr;->a:Landroidx/camera/view/PreviewView;

    .line 73
    .line 74
    invoke-virtual {v1}, Landroidx/camera/view/PreviewView;->getContext()Landroid/content/Context;

    .line 75
    .line 76
    .line 77
    move-result-object v2

    .line 78
    invoke-static {v2}, Lbkj;->e(Landroid/content/Context;)Ljava/util/concurrent/Executor;

    .line 79
    .line 80
    .line 81
    move-result-object v2

    .line 82
    new-instance v3, Layq;

    .line 83
    .line 84
    invoke-direct {v3, p0, v0, p1}, Layq;-><init>(Layr;Laqf;Lanq;)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {p1, v2, v3}, Lanq;->d(Ljava/util/concurrent/Executor;Lanp;)V

    .line 88
    .line 89
    .line 90
    iget-object v2, v1, Landroidx/camera/view/PreviewView;->a:Layu;

    .line 91
    .line 92
    instance-of v2, v2, Laza;

    .line 93
    .line 94
    iget v3, v1, Landroidx/camera/view/PreviewView;->k:I

    .line 95
    .line 96
    if-eqz v2, :cond_1

    .line 97
    .line 98
    invoke-static {p1, v3}, Landroidx/camera/view/PreviewView;->f(Lanq;I)Z

    .line 99
    .line 100
    .line 101
    move-result v2

    .line 102
    if-eqz v2, :cond_3

    .line 103
    .line 104
    :cond_1
    iget v2, v1, Landroidx/camera/view/PreviewView;->k:I

    .line 105
    .line 106
    invoke-static {p1, v2}, Landroidx/camera/view/PreviewView;->f(Lanq;I)Z

    .line 107
    .line 108
    .line 109
    move-result v2

    .line 110
    if-eqz v2, :cond_2

    .line 111
    .line 112
    iget-object v2, v1, Landroidx/camera/view/PreviewView;->c:Layp;

    .line 113
    .line 114
    new-instance v3, Lazc;

    .line 115
    .line 116
    invoke-direct {v3, v1, v2}, Lazc;-><init>(Landroid/widget/FrameLayout;Layp;)V

    .line 117
    .line 118
    .line 119
    goto :goto_0

    .line 120
    :cond_2
    iget-object v2, v1, Landroidx/camera/view/PreviewView;->c:Layp;

    .line 121
    .line 122
    new-instance v3, Laza;

    .line 123
    .line 124
    invoke-direct {v3, v1, v2}, Laza;-><init>(Landroid/widget/FrameLayout;Layp;)V

    .line 125
    .line 126
    .line 127
    :goto_0
    iput-object v3, v1, Landroidx/camera/view/PreviewView;->a:Layu;

    .line 128
    .line 129
    :cond_3
    new-instance v2, Layo;

    .line 130
    .line 131
    invoke-interface {v0}, Laqf;->d()Laqd;

    .line 132
    .line 133
    .line 134
    move-result-object v3

    .line 135
    iget-object v4, v1, Landroidx/camera/view/PreviewView;->e:Lcdr;

    .line 136
    .line 137
    iget-object v5, v1, Landroidx/camera/view/PreviewView;->a:Layu;

    .line 138
    .line 139
    invoke-direct {v2, v3, v4, v5}, Layo;-><init>(Laqd;Lcdr;Layu;)V

    .line 140
    .line 141
    .line 142
    iget-object v3, v1, Landroidx/camera/view/PreviewView;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 143
    .line 144
    invoke-virtual {v3, v2}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 145
    .line 146
    .line 147
    invoke-interface {v0}, Laqf;->e()Lasb;

    .line 148
    .line 149
    .line 150
    move-result-object v3

    .line 151
    invoke-virtual {v1}, Landroidx/camera/view/PreviewView;->getContext()Landroid/content/Context;

    .line 152
    .line 153
    .line 154
    move-result-object v4

    .line 155
    invoke-static {v4}, Lbkj;->e(Landroid/content/Context;)Ljava/util/concurrent/Executor;

    .line 156
    .line 157
    .line 158
    move-result-object v4

    .line 159
    move-object v5, v3

    .line 160
    check-cast v5, Larx;

    .line 161
    .line 162
    iget-object v5, v5, Larx;->b:Ljava/util/Map;

    .line 163
    .line 164
    monitor-enter v5

    .line 165
    :try_start_1
    invoke-interface {v5}, Ljava/util/Map;->isEmpty()Z

    .line 166
    .line 167
    .line 168
    move-result v6

    .line 169
    invoke-interface {v5, v2, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 170
    .line 171
    .line 172
    if-eqz v6, :cond_4

    .line 173
    .line 174
    invoke-static {}, Laus;->a()Ljava/util/concurrent/ScheduledExecutorService;

    .line 175
    .line 176
    .line 177
    move-result-object v4

    .line 178
    new-instance v6, Laos;

    .line 179
    .line 180
    const/16 v7, 0x8

    .line 181
    .line 182
    invoke-direct {v6, v3, v7}, Laos;-><init>(Ljava/lang/Object;I)V

    .line 183
    .line 184
    .line 185
    invoke-interface {v4, v6}, Ljava/util/concurrent/ScheduledExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 186
    .line 187
    .line 188
    goto :goto_1

    .line 189
    :cond_4
    new-instance v6, Laqg;

    .line 190
    .line 191
    const/4 v7, 0x5

    .line 192
    invoke-direct {v6, v3, v2, v7}, Laqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 193
    .line 194
    .line 195
    invoke-interface {v4, v6}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 196
    .line 197
    .line 198
    :goto_1
    monitor-exit v5
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 199
    iget-object v3, v1, Landroidx/camera/view/PreviewView;->a:Layu;

    .line 200
    .line 201
    new-instance v4, Lvqp;

    .line 202
    .line 203
    invoke-direct {v4, p0, v2, v0}, Lvqp;-><init>(Layr;Layo;Laqf;)V

    .line 204
    .line 205
    .line 206
    invoke-virtual {v3, p1, v4}, Layu;->h(Lanq;Lvqp;)V

    .line 207
    .line 208
    .line 209
    iget-object p0, v1, Landroidx/camera/view/PreviewView;->b:Layx;

    .line 210
    .line 211
    invoke-virtual {v1, p0}, Landroidx/camera/view/PreviewView;->indexOfChild(Landroid/view/View;)I

    .line 212
    .line 213
    .line 214
    move-result p1

    .line 215
    const/4 v0, -0x1

    .line 216
    if-ne p1, v0, :cond_5

    .line 217
    .line 218
    invoke-virtual {v1, p0}, Landroidx/camera/view/PreviewView;->addView(Landroid/view/View;)V

    .line 219
    .line 220
    .line 221
    :cond_5
    return-void

    .line 222
    :goto_2
    :try_start_2
    monitor-exit v5
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 223
    throw p0

    .line 224
    :catchall_0
    move-exception p0

    .line 225
    goto :goto_2

    .line 226
    :goto_3
    :try_start_3
    monitor-exit v1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 227
    throw p0

    .line 228
    :catchall_1
    move-exception p0

    .line 229
    goto :goto_3
.end method
