.class public final Lopw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lopy;


# instance fields
.field public final a:I

.field public final b:J

.field final synthetic c:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;

.field private final d:I


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;IIJ)V
    .locals 0

    .line 1
    iput-object p1, p0, Lopw;->c:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput p2, p0, Lopw;->a:I

    .line 7
    .line 8
    iput p3, p0, Lopw;->d:I

    .line 9
    .line 10
    iput-wide p4, p0, Lopw;->b:J

    .line 11
    .line 12
    iget-object p2, p1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->e:Ladds;

    .line 13
    .line 14
    if-nez p2, :cond_0

    .line 15
    .line 16
    iget-object p2, p1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->b:Ladci;

    .line 17
    .line 18
    new-instance p3, Lopv;

    .line 19
    .line 20
    const/4 p4, 0x0

    .line 21
    const/4 p5, 0x0

    .line 22
    invoke-direct {p3, p1, p0, p4, p5}, Lopv;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;Lopw;Lacvx;I)V

    .line 23
    .line 24
    .line 25
    const/4 p0, 0x3

    .line 26
    invoke-static {p2, p4, p5, p3, p0}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 27
    .line 28
    .line 29
    move-result-object p2

    .line 30
    :cond_0
    iput-object p2, p1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->e:Ladds;

    .line 31
    .line 32
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/MotionEvent;)Lopy;
    .locals 9

    .line 1
    const-string v0, "event"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lopw;->c:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;

    .line 7
    .line 8
    iget-object v0, v1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->l:Landroid/view/VelocityTracker;

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    invoke-virtual {v0, p1}, Landroid/view/VelocityTracker;->addMovement(Landroid/view/MotionEvent;)V

    .line 13
    .line 14
    .line 15
    :cond_0
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    const/4 v2, 0x3

    .line 20
    const/4 v3, 0x0

    .line 21
    if-ne v0, v2, :cond_2

    .line 22
    .line 23
    iget-object p0, v1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->e:Ladds;

    .line 24
    .line 25
    if-eqz p0, :cond_1

    .line 26
    .line 27
    invoke-interface {p0, v3}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 28
    .line 29
    .line 30
    :cond_1
    iput-object v3, v1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->e:Ladds;

    .line 31
    .line 32
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->u()Lopy;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    return-object p0

    .line 37
    :cond_2
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    const/4 v2, 0x6

    .line 42
    if-ne v0, v2, :cond_3

    .line 43
    .line 44
    invoke-static {p1}, Lotv;->f(Landroid/view/MotionEvent;)I

    .line 45
    .line 46
    .line 47
    move-result v0

    .line 48
    iget v4, p0, Lopw;->d:I

    .line 49
    .line 50
    if-ne v0, v4, :cond_e

    .line 51
    .line 52
    :cond_3
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    const-string v4, "obtainNoHistory(...)"

    .line 57
    .line 58
    const/4 v5, 0x1

    .line 59
    if-eq v0, v5, :cond_9

    .line 60
    .line 61
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 62
    .line 63
    .line 64
    move-result v0

    .line 65
    if-ne v0, v2, :cond_4

    .line 66
    .line 67
    invoke-static {p1}, Lotv;->f(Landroid/view/MotionEvent;)I

    .line 68
    .line 69
    .line 70
    move-result v0

    .line 71
    iget v2, p0, Lopw;->d:I

    .line 72
    .line 73
    if-eq v0, v2, :cond_9

    .line 74
    .line 75
    :cond_4
    move-object v0, v3

    .line 76
    iget v3, p0, Lopw;->d:I

    .line 77
    .line 78
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 79
    .line 80
    .line 81
    move-result-object v2

    .line 82
    invoke-virtual {v1, p1, v0, v2}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->c(Landroid/view/MotionEvent;Ljava/lang/Integer;Ljava/lang/Integer;)Lopx;

    .line 83
    .line 84
    .line 85
    move-result-object v2

    .line 86
    if-eqz v2, :cond_7

    .line 87
    .line 88
    move-object v5, v2

    .line 89
    iget v2, p0, Lopw;->a:I

    .line 90
    .line 91
    move p0, v2

    .line 92
    iget v2, v5, Lopx;->a:I

    .line 93
    .line 94
    if-eq v2, p0, :cond_6

    .line 95
    .line 96
    iget-object p0, v1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->e:Ladds;

    .line 97
    .line 98
    if-eqz p0, :cond_5

    .line 99
    .line 100
    invoke-interface {p0, v0}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 101
    .line 102
    .line 103
    :cond_5
    iput-object v0, v1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->e:Ladds;

    .line 104
    .line 105
    iget v3, v5, Lopx;->b:I

    .line 106
    .line 107
    iget-wide v4, v5, Lopx;->c:J

    .line 108
    .line 109
    new-instance v0, Lopw;

    .line 110
    .line 111
    invoke-direct/range {v0 .. v5}, Lopw;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;IIJ)V

    .line 112
    .line 113
    .line 114
    goto/16 :goto_0

    .line 115
    .line 116
    :cond_6
    iget-wide v4, v5, Lopx;->c:J

    .line 117
    .line 118
    new-instance v0, Lopw;

    .line 119
    .line 120
    move v2, p0

    .line 121
    invoke-direct/range {v0 .. v5}, Lopw;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;IIJ)V

    .line 122
    .line 123
    .line 124
    goto/16 :goto_0

    .line 125
    .line 126
    :cond_7
    iget-object p0, v1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->e:Ladds;

    .line 127
    .line 128
    if-eqz p0, :cond_8

    .line 129
    .line 130
    invoke-interface {p0, v0}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 131
    .line 132
    .line 133
    :cond_8
    iput-object v0, v1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->e:Ladds;

    .line 134
    .line 135
    new-instance v0, Lopu;

    .line 136
    .line 137
    invoke-static {p1}, Landroid/view/MotionEvent;->obtainNoHistory(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;

    .line 138
    .line 139
    .line 140
    move-result-object v2

    .line 141
    invoke-static {v2, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    const/4 v7, 0x0

    .line 145
    const/4 v8, 0x0

    .line 146
    const/4 v3, 0x0

    .line 147
    const/4 v4, 0x0

    .line 148
    const/4 v5, 0x0

    .line 149
    const/4 v6, 0x0

    .line 150
    invoke-direct/range {v0 .. v8}, Lopu;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;Landroid/view/MotionEvent;FFZZZLandroid/graphics/PointF;)V

    .line 151
    .line 152
    .line 153
    goto :goto_0

    .line 154
    :cond_9
    move-object v0, v3

    .line 155
    iget-object v2, v1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->e:Ladds;

    .line 156
    .line 157
    if-eqz v2, :cond_a

    .line 158
    .line 159
    invoke-interface {v2, v0}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 160
    .line 161
    .line 162
    :cond_a
    iput-object v0, v1, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->e:Ladds;

    .line 163
    .line 164
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getPointerCount()I

    .line 165
    .line 166
    .line 167
    move-result v2

    .line 168
    if-ne v2, v5, :cond_c

    .line 169
    .line 170
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->h()Ladba;

    .line 171
    .line 172
    .line 173
    move-result-object p0

    .line 174
    if-eqz p0, :cond_b

    .line 175
    .line 176
    iget-wide v2, p0, Ladba;->a:J

    .line 177
    .line 178
    const/4 v4, 0x0

    .line 179
    const/4 v5, 0x0

    .line 180
    move-object v0, v1

    .line 181
    move-object v1, p1

    .line 182
    invoke-virtual/range {v0 .. v5}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->b(Landroid/view/MotionEvent;JZZ)Lopu;

    .line 183
    .line 184
    .line 185
    move-result-object p0

    .line 186
    goto :goto_1

    .line 187
    :cond_b
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->u()Lopy;

    .line 188
    .line 189
    .line 190
    move-result-object p0

    .line 191
    goto :goto_1

    .line 192
    :cond_c
    iget p0, p0, Lopw;->d:I

    .line 193
    .line 194
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 195
    .line 196
    .line 197
    move-result-object p0

    .line 198
    invoke-virtual {v1, p1, p0, v0}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->c(Landroid/view/MotionEvent;Ljava/lang/Integer;Ljava/lang/Integer;)Lopx;

    .line 199
    .line 200
    .line 201
    move-result-object p0

    .line 202
    if-eqz p0, :cond_d

    .line 203
    .line 204
    iget v2, p0, Lopx;->a:I

    .line 205
    .line 206
    iget v3, p0, Lopx;->b:I

    .line 207
    .line 208
    iget-wide v4, p0, Lopx;->c:J

    .line 209
    .line 210
    new-instance v0, Lopw;

    .line 211
    .line 212
    invoke-direct/range {v0 .. v5}, Lopw;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;IIJ)V

    .line 213
    .line 214
    .line 215
    goto :goto_0

    .line 216
    :cond_d
    new-instance v0, Lopu;

    .line 217
    .line 218
    invoke-static {p1}, Landroid/view/MotionEvent;->obtainNoHistory(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;

    .line 219
    .line 220
    .line 221
    move-result-object v2

    .line 222
    invoke-static {v2, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 223
    .line 224
    .line 225
    const/4 v7, 0x0

    .line 226
    const/4 v8, 0x0

    .line 227
    const/4 v3, 0x0

    .line 228
    const/4 v4, 0x0

    .line 229
    const/4 v5, 0x0

    .line 230
    const/4 v6, 0x0

    .line 231
    invoke-direct/range {v0 .. v8}, Lopu;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;Landroid/view/MotionEvent;FFZZZLandroid/graphics/PointF;)V

    .line 232
    .line 233
    .line 234
    :goto_0
    move-object p0, v0

    .line 235
    :cond_e
    :goto_1
    return-object p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    invoke-static {p0}, Lwcs;->bI(Ljava/lang/Object;)Lwrj;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lqfa;->a:Lqez;

    .line 6
    .line 7
    iget v2, p0, Lopw;->a:I

    .line 8
    .line 9
    invoke-virtual {v1, v2}, Lqez;->a(I)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    const-string v2, "keycode"

    .line 14
    .line 15
    invoke-virtual {v0, v2, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    const-string v1, "pointerId"

    .line 19
    .line 20
    iget p0, p0, Lopw;->d:I

    .line 21
    .line 22
    invoke-virtual {v0, v1, p0}, Lwrj;->f(Ljava/lang/String;I)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v0}, Lwrj;->toString()Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    return-object p0
.end method
