.class public final Lopz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lopy;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;I)V
    .locals 0

    .line 1
    iput p2, p0, Lopz;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lopz;->a:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/MotionEvent;)Lopy;
    .locals 9

    .line 1
    iget v1, p0, Lopz;->$cid:I

    .line 2
    .line 3
    const/4 v3, 0x3

    .line 4
    const-string v4, "event"

    .line 5
    .line 6
    const/4 v5, 0x1

    .line 7
    const/4 v6, 0x2

    .line 8
    const/4 v7, 0x0

    .line 9
    if-eqz v1, :cond_5

    .line 10
    .line 11
    invoke-static {p1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    const/16 v1, -0x27e7

    .line 15
    .line 16
    sget-object v4, Loqi;->a:Loqi;

    .line 17
    .line 18
    invoke-static {v1, v4}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    iget-object v0, p0, Lopz;->a:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;

    .line 23
    .line 24
    iget-object v4, v0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->p:Lqml;

    .line 25
    .line 26
    invoke-interface {v4, v1}, Lqml;->o(Lojj;)V

    .line 27
    .line 28
    .line 29
    const/4 v1, 0x0

    .line 30
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 31
    .line 32
    .line 33
    move-result-object v4

    .line 34
    new-array v3, v3, [Ljava/lang/Integer;

    .line 35
    .line 36
    aput-object v4, v3, v1

    .line 37
    .line 38
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 39
    .line 40
    .line 41
    move-result-object v4

    .line 42
    aput-object v4, v3, v5

    .line 43
    .line 44
    const/4 v4, 0x5

    .line 45
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 46
    .line 47
    .line 48
    move-result-object v4

    .line 49
    aput-object v4, v3, v6

    .line 50
    .line 51
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 52
    .line 53
    .line 54
    move-result v4

    .line 55
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 56
    .line 57
    .line 58
    move-result-object v4

    .line 59
    invoke-static {v3, v4}, Lacsp;->w([Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 60
    .line 61
    .line 62
    move-result v3

    .line 63
    if-eqz v3, :cond_4

    .line 64
    .line 65
    iput-boolean v1, v0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->h:Z

    .line 66
    .line 67
    iget-object v3, v0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->o:Landroid/content/Context;

    .line 68
    .line 69
    const-string v4, "context"

    .line 70
    .line 71
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    iget-object v4, v0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->c:Landroid/view/inputmethod/EditorInfo;

    .line 75
    .line 76
    invoke-static {v3, v4}, Loqe;->h(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 77
    .line 78
    .line 79
    move-result v3

    .line 80
    if-eqz v3, :cond_0

    .line 81
    .line 82
    new-instance v3, Lopz;

    .line 83
    .line 84
    invoke-direct {v3, v0, v1}, Lopz;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;I)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {v3, p1}, Lopz;->a(Landroid/view/MotionEvent;)Lopy;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    return-object v0

    .line 92
    :cond_0
    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->l:Landroid/view/VelocityTracker;

    .line 93
    .line 94
    if-eqz v1, :cond_1

    .line 95
    .line 96
    invoke-virtual {v1}, Landroid/view/VelocityTracker;->recycle()V

    .line 97
    .line 98
    .line 99
    :cond_1
    invoke-static {}, Landroid/view/VelocityTracker;->obtain()Landroid/view/VelocityTracker;

    .line 100
    .line 101
    .line 102
    move-result-object v1

    .line 103
    iput-object v1, v0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->l:Landroid/view/VelocityTracker;

    .line 104
    .line 105
    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->l:Landroid/view/VelocityTracker;

    .line 106
    .line 107
    if-eqz v1, :cond_2

    .line 108
    .line 109
    invoke-virtual {v1, p1}, Landroid/view/VelocityTracker;->addMovement(Landroid/view/MotionEvent;)V

    .line 110
    .line 111
    .line 112
    :cond_2
    new-instance v1, Lopu;

    .line 113
    .line 114
    invoke-virtual {v0, p1, v7, v7}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->c(Landroid/view/MotionEvent;Ljava/lang/Integer;Ljava/lang/Integer;)Lopx;

    .line 115
    .line 116
    .line 117
    move-result-object v3

    .line 118
    if-eqz v3, :cond_3

    .line 119
    .line 120
    iget-object v7, v3, Lopx;->d:Landroid/graphics/PointF;

    .line 121
    .line 122
    :cond_3
    move-object v8, v7

    .line 123
    const/4 v6, 0x0

    .line 124
    const/4 v7, 0x0

    .line 125
    const/4 v3, 0x0

    .line 126
    const/4 v4, 0x0

    .line 127
    const/4 v5, 0x0

    .line 128
    move-object v2, v1

    .line 129
    move-object v1, v0

    .line 130
    move-object v0, v2

    .line 131
    move-object v2, p1

    .line 132
    invoke-direct/range {v0 .. v8}, Lopu;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;Landroid/view/MotionEvent;FFZZZLandroid/graphics/PointF;)V

    .line 133
    .line 134
    .line 135
    goto :goto_0

    .line 136
    :cond_4
    move-object v1, v0

    .line 137
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->u()Lopy;

    .line 138
    .line 139
    .line 140
    move-result-object v0

    .line 141
    goto :goto_0

    .line 142
    :cond_5
    invoke-static {p1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 143
    .line 144
    .line 145
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 146
    .line 147
    .line 148
    move-result v1

    .line 149
    if-eqz v1, :cond_6

    .line 150
    .line 151
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 152
    .line 153
    .line 154
    move-result v1

    .line 155
    if-ne v1, v6, :cond_7

    .line 156
    .line 157
    :cond_6
    iget-object v1, p0, Lopz;->a:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;

    .line 158
    .line 159
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->i()V

    .line 160
    .line 161
    .line 162
    :cond_7
    invoke-static {p1}, Landroid/view/MotionEvent;->obtain(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;

    .line 163
    .line 164
    .line 165
    move-result-object v1

    .line 166
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 167
    .line 168
    .line 169
    const/16 v4, -0x27ff

    .line 170
    .line 171
    invoke-static {v4, v1}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 172
    .line 173
    .line 174
    move-result-object v4

    .line 175
    new-instance v6, Loqd;

    .line 176
    .line 177
    invoke-direct {v6, v7}, Loqd;-><init>(Ljava/lang/Double;)V

    .line 178
    .line 179
    .line 180
    iput-object v6, v4, Lojj;->l:Ljava/lang/Object;

    .line 181
    .line 182
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 183
    .line 184
    .line 185
    move-result-wide v6

    .line 186
    iput-wide v6, v4, Lojj;->j:J

    .line 187
    .line 188
    iget-object v1, p0, Lopz;->a:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;

    .line 189
    .line 190
    iget-object v6, v1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->p:Lqml;

    .line 191
    .line 192
    invoke-interface {v6, v4}, Lqml;->o(Lojj;)V

    .line 193
    .line 194
    .line 195
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 196
    .line 197
    .line 198
    move-result v2

    .line 199
    if-eq v2, v5, :cond_8

    .line 200
    .line 201
    if-ne v2, v3, :cond_9

    .line 202
    .line 203
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->u()Lopy;

    .line 204
    .line 205
    .line 206
    move-result-object v0

    .line 207
    goto :goto_0

    .line 208
    :cond_8
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->h()Ladba;

    .line 209
    .line 210
    .line 211
    move-result-object v2

    .line 212
    if-eqz v2, :cond_a

    .line 213
    .line 214
    iput-boolean v5, v1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->h:Z

    .line 215
    .line 216
    iget-wide v2, v2, Ladba;->a:J

    .line 217
    .line 218
    invoke-virtual {v1, v2, v3}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->s(J)V

    .line 219
    .line 220
    .line 221
    :cond_9
    move-object v0, p0

    .line 222
    goto :goto_0

    .line 223
    :cond_a
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->u()Lopy;

    .line 224
    .line 225
    .line 226
    move-result-object v0

    .line 227
    :goto_0
    return-object v0
.end method
