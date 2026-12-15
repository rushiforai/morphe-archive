.class public final Lopu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lopy;


# instance fields
.field public final a:Landroid/view/MotionEvent;

.field public final b:F

.field public final c:F

.field public final d:Z

.field public final e:Z

.field public final f:Z

.field public final g:Landroid/graphics/PointF;

.field final synthetic h:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;Landroid/view/MotionEvent;FFZZZLandroid/graphics/PointF;)V
    .locals 1

    .line 1
    const-string v0, "previousEvent"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lopu;->h:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object p2, p0, Lopu;->a:Landroid/view/MotionEvent;

    .line 12
    .line 13
    iput p3, p0, Lopu;->b:F

    .line 14
    .line 15
    iput p4, p0, Lopu;->c:F

    .line 16
    .line 17
    iput-boolean p5, p0, Lopu;->d:Z

    .line 18
    .line 19
    iput-boolean p6, p0, Lopu;->e:Z

    .line 20
    .line 21
    iput-boolean p7, p0, Lopu;->f:Z

    .line 22
    .line 23
    iput-object p8, p0, Lopu;->g:Landroid/graphics/PointF;

    .line 24
    .line 25
    return-void
.end method

.method private static final b(Landroid/view/MotionEvent;ILandroid/view/MotionEvent;I)F
    .locals 3

    .line 1
    invoke-static {p0, p1, p2, p3}, Lopu;->d(Landroid/view/MotionEvent;ILandroid/view/MotionEvent;I)F

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    cmpg-float v2, v0, v1

    .line 7
    .line 8
    if-eqz v2, :cond_0

    .line 9
    .line 10
    invoke-static {p0, p1, p2, p3}, Lopu;->c(Landroid/view/MotionEvent;ILandroid/view/MotionEvent;I)F

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    div-float v1, p0, v0

    .line 15
    .line 16
    :cond_0
    return v1
.end method

.method private static final c(Landroid/view/MotionEvent;ILandroid/view/MotionEvent;I)F
    .locals 0

    .line 1
    if-nez p3, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/view/MotionEvent;->getTouchMajor()F

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    add-int/lit8 p1, p1, -0x1

    .line 9
    .line 10
    if-ne p3, p1, :cond_1

    .line 11
    .line 12
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getTouchMajor()F

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    goto :goto_0

    .line 17
    :cond_1
    add-int/lit8 p3, p3, -0x1

    .line 18
    .line 19
    invoke-virtual {p2, p3}, Landroid/view/MotionEvent;->getHistoricalTouchMajor(I)F

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    :goto_0
    return p0
.end method

.method private static final d(Landroid/view/MotionEvent;ILandroid/view/MotionEvent;I)F
    .locals 0

    .line 1
    if-nez p3, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/view/MotionEvent;->getTouchMinor()F

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    add-int/lit8 p1, p1, -0x1

    .line 9
    .line 10
    if-ne p3, p1, :cond_1

    .line 11
    .line 12
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getTouchMinor()F

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    goto :goto_0

    .line 17
    :cond_1
    add-int/lit8 p3, p3, -0x1

    .line 18
    .line 19
    invoke-virtual {p2, p3}, Landroid/view/MotionEvent;->getHistoricalTouchMinor(I)F

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    :goto_0
    return p0
.end method

.method private static final e(FD)F
    .locals 2

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    cmpl-double v0, p1, v0

    .line 4
    .line 5
    if-lez v0, :cond_0

    .line 6
    .line 7
    const-wide/high16 v0, 0x3ff0000000000000L    # 1.0

    .line 8
    .line 9
    sub-double/2addr v0, p1

    .line 10
    float-to-double p0, p0

    .line 11
    invoke-static {v0, v1}, Lacyo;->B(D)D

    .line 12
    .line 13
    .line 14
    move-result-wide v0

    .line 15
    invoke-static {v0, v1, p0, p1}, Ljava/lang/Math;->pow(DD)D

    .line 16
    .line 17
    .line 18
    move-result-wide p0

    .line 19
    double-to-float p0, p0

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/high16 p0, 0x3f800000    # 1.0f

    .line 22
    .line 23
    :goto_0
    return p0
.end method

.method private static final f(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;FF)F
    .locals 6

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->o:Landroid/content/Context;

    .line 2
    .line 3
    const-string v0, "access$getContext$p$s-1296032056(...)"

    .line 4
    .line 5
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const-string v0, "context"

    .line 9
    .line 10
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    float-to-double v0, p2

    .line 14
    const/4 p2, 0x1

    .line 15
    invoke-static {v0, v1, p0, p2}, Loqe;->a(DLandroid/content/Context;I)D

    .line 16
    .line 17
    .line 18
    move-result-wide v0

    .line 19
    double-to-float p0, v0

    .line 20
    invoke-static {p0}, Ljava/lang/Math;->abs(F)F

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    sget-object p2, Loou;->p:Lomh;

    .line 25
    .line 26
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object p2

    .line 30
    check-cast p2, Ljava/lang/Number;

    .line 31
    .line 32
    invoke-virtual {p2}, Ljava/lang/Number;->doubleValue()D

    .line 33
    .line 34
    .line 35
    move-result-wide v0

    .line 36
    double-to-float p2, v0

    .line 37
    sget-object v0, Loou;->q:Lomh;

    .line 38
    .line 39
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    check-cast v0, Ljava/lang/Number;

    .line 44
    .line 45
    invoke-virtual {v0}, Ljava/lang/Number;->doubleValue()D

    .line 46
    .line 47
    .line 48
    move-result-wide v0

    .line 49
    double-to-float v0, v0

    .line 50
    sget-object v1, Loou;->s:Lomh;

    .line 51
    .line 52
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object v1

    .line 56
    check-cast v1, Ljava/lang/Number;

    .line 57
    .line 58
    invoke-virtual {v1}, Ljava/lang/Number;->doubleValue()D

    .line 59
    .line 60
    .line 61
    move-result-wide v1

    .line 62
    double-to-float v1, v1

    .line 63
    cmpg-float v2, v0, p2

    .line 64
    .line 65
    const/high16 v3, 0x3f800000    # 1.0f

    .line 66
    .line 67
    if-lez v2, :cond_0

    .line 68
    .line 69
    cmpg-float v2, p0, p2

    .line 70
    .line 71
    if-lez v2, :cond_0

    .line 72
    .line 73
    cmpl-float v2, p0, v0

    .line 74
    .line 75
    if-gez v2, :cond_1

    .line 76
    .line 77
    sub-float/2addr p0, p2

    .line 78
    sub-float/2addr v0, p2

    .line 79
    const/high16 p2, -0x40800000    # -1.0f

    .line 80
    .line 81
    add-float/2addr p1, p2

    .line 82
    float-to-double v1, v1

    .line 83
    div-float/2addr p0, v0

    .line 84
    float-to-double v4, p0

    .line 85
    invoke-static {v4, v5, v1, v2}, Ljava/lang/Math;->pow(DD)D

    .line 86
    .line 87
    .line 88
    move-result-wide v0

    .line 89
    double-to-float p0, v0

    .line 90
    mul-float/2addr p1, p0

    .line 91
    add-float/2addr p1, v3

    .line 92
    goto :goto_0

    .line 93
    :cond_0
    move p1, v3

    .line 94
    :cond_1
    :goto_0
    return p1
.end method

.method private static final g(Landroid/view/MotionEvent;ILandroid/view/MotionEvent;I)J
    .locals 0

    .line 1
    if-nez p3, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/view/MotionEvent;->getEventTime()J

    .line 4
    .line 5
    .line 6
    move-result-wide p0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    add-int/lit8 p1, p1, -0x1

    .line 9
    .line 10
    if-ne p3, p1, :cond_1

    .line 11
    .line 12
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getEventTime()J

    .line 13
    .line 14
    .line 15
    move-result-wide p0

    .line 16
    goto :goto_0

    .line 17
    :cond_1
    add-int/lit8 p3, p3, -0x1

    .line 18
    .line 19
    invoke-virtual {p2, p3}, Landroid/view/MotionEvent;->getHistoricalEventTime(I)J

    .line 20
    .line 21
    .line 22
    move-result-wide p0

    .line 23
    :goto_0
    return-wide p0
.end method


# virtual methods
.method public final a(Landroid/view/MotionEvent;)Lopy;
    .locals 43

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    const-string v2, "event"

    .line 6
    .line 7
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    if-nez v2, :cond_0

    .line 15
    .line 16
    iget-object v2, v0, Lopu;->h:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;

    .line 17
    .line 18
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->i()V

    .line 19
    .line 20
    .line 21
    iget-object v2, v2, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->l:Landroid/view/VelocityTracker;

    .line 22
    .line 23
    if-eqz v2, :cond_0

    .line 24
    .line 25
    invoke-virtual {v2}, Landroid/view/VelocityTracker;->clear()V

    .line 26
    .line 27
    .line 28
    :cond_0
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    const/4 v3, 0x2

    .line 33
    if-eq v2, v3, :cond_1

    .line 34
    .line 35
    iget-object v2, v0, Lopu;->h:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;

    .line 36
    .line 37
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->m()V

    .line 38
    .line 39
    .line 40
    :cond_1
    iget-object v5, v0, Lopu;->h:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;

    .line 41
    .line 42
    iget-object v2, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->l:Landroid/view/VelocityTracker;

    .line 43
    .line 44
    if-eqz v2, :cond_2

    .line 45
    .line 46
    invoke-virtual {v2, v1}, Landroid/view/VelocityTracker;->addMovement(Landroid/view/MotionEvent;)V

    .line 47
    .line 48
    .line 49
    :cond_2
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 50
    .line 51
    .line 52
    move-result v2

    .line 53
    const/16 v4, -0x27e7

    .line 54
    .line 55
    const-string v13, "obtainNoHistory(...)"

    .line 56
    .line 57
    const/4 v14, 0x0

    .line 58
    if-eqz v2, :cond_4c

    .line 59
    .line 60
    const/4 v15, 0x1

    .line 61
    if-eq v2, v15, :cond_48

    .line 62
    .line 63
    const/4 v6, 0x3

    .line 64
    if-eq v2, v3, :cond_6

    .line 65
    .line 66
    if-eq v2, v6, :cond_4

    .line 67
    .line 68
    const/4 v3, 0x5

    .line 69
    if-eq v2, v3, :cond_3

    .line 70
    .line 71
    const/4 v3, 0x6

    .line 72
    if-ne v2, v3, :cond_4b

    .line 73
    .line 74
    new-instance v4, Lopu;

    .line 75
    .line 76
    invoke-static {v1}, Landroid/view/MotionEvent;->obtainNoHistory(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;

    .line 77
    .line 78
    .line 79
    move-result-object v6

    .line 80
    invoke-static {v6, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    iget-boolean v9, v0, Lopu;->d:Z

    .line 84
    .line 85
    iget-boolean v10, v0, Lopu;->e:Z

    .line 86
    .line 87
    iget-boolean v11, v0, Lopu;->f:Z

    .line 88
    .line 89
    iget-object v12, v0, Lopu;->g:Landroid/graphics/PointF;

    .line 90
    .line 91
    const/4 v7, 0x0

    .line 92
    const/4 v8, 0x0

    .line 93
    invoke-direct/range {v4 .. v12}, Lopu;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;Landroid/view/MotionEvent;FFZZZLandroid/graphics/PointF;)V

    .line 94
    .line 95
    .line 96
    return-object v4

    .line 97
    :cond_3
    new-instance v4, Lopu;

    .line 98
    .line 99
    invoke-static {v1}, Landroid/view/MotionEvent;->obtainNoHistory(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;

    .line 100
    .line 101
    .line 102
    move-result-object v6

    .line 103
    invoke-static {v6, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 104
    .line 105
    .line 106
    iget-boolean v9, v0, Lopu;->d:Z

    .line 107
    .line 108
    iget-boolean v10, v0, Lopu;->e:Z

    .line 109
    .line 110
    iget-boolean v11, v0, Lopu;->f:Z

    .line 111
    .line 112
    iget-object v12, v0, Lopu;->g:Landroid/graphics/PointF;

    .line 113
    .line 114
    const/4 v7, 0x0

    .line 115
    const/4 v8, 0x0

    .line 116
    invoke-direct/range {v4 .. v12}, Lopu;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;Landroid/view/MotionEvent;FFZZZLandroid/graphics/PointF;)V

    .line 117
    .line 118
    .line 119
    return-object v4

    .line 120
    :cond_4
    iget-boolean v2, v0, Lopu;->d:Z

    .line 121
    .line 122
    if-eqz v2, :cond_5

    .line 123
    .line 124
    new-instance v4, Lopu;

    .line 125
    .line 126
    invoke-static {v1}, Landroid/view/MotionEvent;->obtainNoHistory(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;

    .line 127
    .line 128
    .line 129
    move-result-object v6

    .line 130
    invoke-static {v6, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 131
    .line 132
    .line 133
    iget-boolean v10, v0, Lopu;->e:Z

    .line 134
    .line 135
    iget-boolean v11, v0, Lopu;->f:Z

    .line 136
    .line 137
    const/4 v12, 0x0

    .line 138
    const/4 v7, 0x0

    .line 139
    const/4 v8, 0x0

    .line 140
    const/4 v9, 0x1

    .line 141
    invoke-direct/range {v4 .. v12}, Lopu;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;Landroid/view/MotionEvent;FFZZZLandroid/graphics/PointF;)V

    .line 142
    .line 143
    .line 144
    return-object v4

    .line 145
    :cond_5
    invoke-virtual {v5}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->u()Lopy;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    goto/16 :goto_2b

    .line 150
    .line 151
    :cond_6
    iget-object v2, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->i:Ladds;

    .line 152
    .line 153
    if-eqz v2, :cond_8

    .line 154
    .line 155
    invoke-virtual {v5}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->i()V

    .line 156
    .line 157
    .line 158
    invoke-virtual {v5}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->m()V

    .line 159
    .line 160
    .line 161
    iget-object v2, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->p:Lqml;

    .line 162
    .line 163
    sget-object v3, Loqi;->a:Loqi;

    .line 164
    .line 165
    invoke-static {v4, v3}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 166
    .line 167
    .line 168
    move-result-object v3

    .line 169
    invoke-interface {v2, v3}, Lqml;->o(Lojj;)V

    .line 170
    .line 171
    .line 172
    new-instance v4, Lopu;

    .line 173
    .line 174
    invoke-static {v1}, Landroid/view/MotionEvent;->obtainNoHistory(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;

    .line 175
    .line 176
    .line 177
    move-result-object v6

    .line 178
    invoke-static {v6, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 179
    .line 180
    .line 181
    iget-boolean v9, v0, Lopu;->d:Z

    .line 182
    .line 183
    iget-boolean v10, v0, Lopu;->e:Z

    .line 184
    .line 185
    iget-boolean v11, v0, Lopu;->f:Z

    .line 186
    .line 187
    invoke-virtual {v5, v1, v14, v14}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->c(Landroid/view/MotionEvent;Ljava/lang/Integer;Ljava/lang/Integer;)Lopx;

    .line 188
    .line 189
    .line 190
    move-result-object v0

    .line 191
    if-eqz v0, :cond_7

    .line 192
    .line 193
    iget-object v14, v0, Lopx;->d:Landroid/graphics/PointF;

    .line 194
    .line 195
    :cond_7
    move-object v12, v14

    .line 196
    const/4 v7, 0x0

    .line 197
    const/4 v8, 0x0

    .line 198
    invoke-direct/range {v4 .. v12}, Lopu;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;Landroid/view/MotionEvent;FFZZZLandroid/graphics/PointF;)V

    .line 199
    .line 200
    .line 201
    return-object v4

    .line 202
    :cond_8
    iget-boolean v2, v0, Lopu;->d:Z

    .line 203
    .line 204
    const/4 v10, 0x0

    .line 205
    if-nez v2, :cond_9

    .line 206
    .line 207
    iget-object v4, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->f:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 208
    .line 209
    if-eqz v4, :cond_9

    .line 210
    .line 211
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 212
    .line 213
    .line 214
    move-result v7

    .line 215
    invoke-virtual {v4, v1, v7}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->A(Landroid/view/MotionEvent;I)Landroid/view/View;

    .line 216
    .line 217
    .line 218
    move-result-object v4

    .line 219
    if-eqz v4, :cond_9

    .line 220
    .line 221
    invoke-virtual {v4}, Landroid/view/View;->getId()I

    .line 222
    .line 223
    .line 224
    move-result v4

    .line 225
    const v7, 0x7f0b0368

    .line 226
    .line 227
    .line 228
    if-ne v4, v7, :cond_9

    .line 229
    .line 230
    iget-object v4, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->g:Ladds;

    .line 231
    .line 232
    if-nez v4, :cond_a

    .line 233
    .line 234
    iget-object v4, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->b:Ladci;

    .line 235
    .line 236
    new-instance v7, Lops;

    .line 237
    .line 238
    invoke-direct {v7, v5, v14}, Lops;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;Lacvx;)V

    .line 239
    .line 240
    .line 241
    invoke-static {v4, v14, v10, v7, v6}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 242
    .line 243
    .line 244
    move-result-object v4

    .line 245
    iput-object v4, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->g:Ladds;

    .line 246
    .line 247
    goto :goto_0

    .line 248
    :cond_9
    iget-object v4, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->g:Ladds;

    .line 249
    .line 250
    if-eqz v4, :cond_a

    .line 251
    .line 252
    invoke-virtual {v5}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->l()V

    .line 253
    .line 254
    .line 255
    :cond_a
    :goto_0
    invoke-static {}, Loaq;->b()Z

    .line 256
    .line 257
    .line 258
    move-result v4

    .line 259
    if-eqz v4, :cond_b

    .line 260
    .line 261
    sget-object v4, Loou;->t:Lomh;

    .line 262
    .line 263
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 264
    .line 265
    .line 266
    move-result-object v4

    .line 267
    check-cast v4, Ljava/lang/Number;

    .line 268
    .line 269
    invoke-virtual {v4}, Ljava/lang/Number;->doubleValue()D

    .line 270
    .line 271
    .line 272
    move-result-wide v7

    .line 273
    goto :goto_1

    .line 274
    :cond_b
    invoke-static {}, Loaq;->g()Z

    .line 275
    .line 276
    .line 277
    move-result v4

    .line 278
    if-eqz v4, :cond_c

    .line 279
    .line 280
    sget-object v4, Loou;->u:Lomh;

    .line 281
    .line 282
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 283
    .line 284
    .line 285
    move-result-object v4

    .line 286
    check-cast v4, Ljava/lang/Number;

    .line 287
    .line 288
    invoke-virtual {v4}, Ljava/lang/Number;->doubleValue()D

    .line 289
    .line 290
    .line 291
    move-result-wide v7

    .line 292
    goto :goto_1

    .line 293
    :cond_c
    sget-object v4, Loou;->r:Lomh;

    .line 294
    .line 295
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 296
    .line 297
    .line 298
    move-result-object v4

    .line 299
    check-cast v4, Ljava/lang/Number;

    .line 300
    .line 301
    invoke-virtual {v4}, Ljava/lang/Number;->doubleValue()D

    .line 302
    .line 303
    .line 304
    move-result-wide v7

    .line 305
    :goto_1
    double-to-float v4, v7

    .line 306
    iget-object v7, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->l:Landroid/view/VelocityTracker;

    .line 307
    .line 308
    if-eqz v7, :cond_d

    .line 309
    .line 310
    invoke-virtual {v7, v1}, Landroid/view/VelocityTracker;->addMovement(Landroid/view/MotionEvent;)V

    .line 311
    .line 312
    .line 313
    :cond_d
    iget-object v7, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->l:Landroid/view/VelocityTracker;

    .line 314
    .line 315
    if-eqz v7, :cond_e

    .line 316
    .line 317
    const/16 v8, 0x3e8

    .line 318
    .line 319
    invoke-virtual {v7, v8}, Landroid/view/VelocityTracker;->computeCurrentVelocity(I)V

    .line 320
    .line 321
    .line 322
    :cond_e
    iget-object v7, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->f:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 323
    .line 324
    const/high16 v8, 0x3f800000    # 1.0f

    .line 325
    .line 326
    if-eqz v7, :cond_f

    .line 327
    .line 328
    invoke-virtual {v7}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getScaleX()F

    .line 329
    .line 330
    .line 331
    move-result v7

    .line 332
    goto :goto_2

    .line 333
    :cond_f
    move v7, v8

    .line 334
    :goto_2
    iget-object v9, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->f:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 335
    .line 336
    if-eqz v9, :cond_10

    .line 337
    .line 338
    invoke-virtual {v9}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getScaleY()F

    .line 339
    .line 340
    .line 341
    move-result v9

    .line 342
    goto :goto_3

    .line 343
    :cond_10
    move v9, v8

    .line 344
    :goto_3
    iget-object v11, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->l:Landroid/view/VelocityTracker;

    .line 345
    .line 346
    if-eqz v11, :cond_11

    .line 347
    .line 348
    invoke-virtual {v11}, Landroid/view/VelocityTracker;->getXVelocity()F

    .line 349
    .line 350
    .line 351
    move-result v11

    .line 352
    goto :goto_4

    .line 353
    :cond_11
    const/4 v11, 0x0

    .line 354
    :goto_4
    mul-float/2addr v11, v7

    .line 355
    move/from16 v16, v3

    .line 356
    .line 357
    iget-object v3, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->l:Landroid/view/VelocityTracker;

    .line 358
    .line 359
    if-eqz v3, :cond_12

    .line 360
    .line 361
    invoke-virtual {v3}, Landroid/view/VelocityTracker;->getYVelocity()F

    .line 362
    .line 363
    .line 364
    move-result v3

    .line 365
    goto :goto_5

    .line 366
    :cond_12
    const/4 v3, 0x0

    .line 367
    :goto_5
    invoke-static {v4, v8}, Lacyo;->p(FF)F

    .line 368
    .line 369
    .line 370
    move-result v4

    .line 371
    mul-float/2addr v3, v9

    .line 372
    invoke-static {v5, v4, v11}, Lopu;->f(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;FF)F

    .line 373
    .line 374
    .line 375
    move-result v6

    .line 376
    invoke-static {v5, v4, v3}, Lopu;->f(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;FF)F

    .line 377
    .line 378
    .line 379
    move-result v4

    .line 380
    iget-object v8, v0, Lopu;->a:Landroid/view/MotionEvent;

    .line 381
    .line 382
    const-string v10, "previousEvent"

    .line 383
    .line 384
    invoke-static {v8, v10}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 385
    .line 386
    .line 387
    const-string v10, "currentEvent"

    .line 388
    .line 389
    invoke-static {v1, v10}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 390
    .line 391
    .line 392
    invoke-static {v8}, Loqe;->g(Landroid/view/MotionEvent;)Ljava/util/Map;

    .line 393
    .line 394
    .line 395
    move-result-object v10

    .line 396
    invoke-static {v1}, Loqe;->g(Landroid/view/MotionEvent;)Ljava/util/Map;

    .line 397
    .line 398
    .line 399
    move-result-object v14

    .line 400
    invoke-interface {v10}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 401
    .line 402
    .line 403
    move-result-object v10

    .line 404
    invoke-interface {v10}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 405
    .line 406
    .line 407
    move-result-object v10

    .line 408
    const/4 v15, 0x0

    .line 409
    const/16 v20, 0x0

    .line 410
    .line 411
    const/16 v21, 0x0

    .line 412
    .line 413
    :goto_6
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 414
    .line 415
    .line 416
    move-result v22

    .line 417
    if-eqz v22, :cond_14

    .line 418
    .line 419
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 420
    .line 421
    .line 422
    move-result-object v22

    .line 423
    check-cast v22, Ljava/util/Map$Entry;

    .line 424
    .line 425
    invoke-interface/range {v22 .. v22}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 426
    .line 427
    .line 428
    move-result-object v23

    .line 429
    check-cast v23, Ljava/lang/Number;

    .line 430
    .line 431
    invoke-virtual/range {v23 .. v23}, Ljava/lang/Number;->intValue()I

    .line 432
    .line 433
    .line 434
    move-result v23

    .line 435
    invoke-interface/range {v22 .. v22}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 436
    .line 437
    .line 438
    move-result-object v22

    .line 439
    move-object/from16 v12, v22

    .line 440
    .line 441
    check-cast v12, Landroid/graphics/PointF;

    .line 442
    .line 443
    move/from16 v22, v2

    .line 444
    .line 445
    invoke-static/range {v23 .. v23}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 446
    .line 447
    .line 448
    move-result-object v2

    .line 449
    invoke-interface {v14, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 450
    .line 451
    .line 452
    move-result-object v2

    .line 453
    check-cast v2, Landroid/graphics/PointF;

    .line 454
    .line 455
    move/from16 v23, v7

    .line 456
    .line 457
    if-eqz v2, :cond_13

    .line 458
    .line 459
    iget v7, v2, Landroid/graphics/PointF;->x:F

    .line 460
    .line 461
    move/from16 v25, v7

    .line 462
    .line 463
    iget v7, v12, Landroid/graphics/PointF;->x:F

    .line 464
    .line 465
    sub-float v7, v25, v7

    .line 466
    .line 467
    add-float v21, v21, v7

    .line 468
    .line 469
    iget v2, v2, Landroid/graphics/PointF;->y:F

    .line 470
    .line 471
    iget v7, v12, Landroid/graphics/PointF;->y:F

    .line 472
    .line 473
    sub-float/2addr v2, v7

    .line 474
    add-float v20, v20, v2

    .line 475
    .line 476
    add-int/lit8 v15, v15, 0x1

    .line 477
    .line 478
    :cond_13
    move/from16 v2, v22

    .line 479
    .line 480
    move/from16 v7, v23

    .line 481
    .line 482
    goto :goto_6

    .line 483
    :cond_14
    move/from16 v22, v2

    .line 484
    .line 485
    move/from16 v23, v7

    .line 486
    .line 487
    if-lez v15, :cond_15

    .line 488
    .line 489
    int-to-float v2, v15

    .line 490
    div-float v7, v21, v2

    .line 491
    .line 492
    div-float v2, v20, v2

    .line 493
    .line 494
    new-instance v10, Landroid/graphics/PointF;

    .line 495
    .line 496
    invoke-direct {v10, v7, v2}, Landroid/graphics/PointF;-><init>(FF)V

    .line 497
    .line 498
    .line 499
    goto :goto_7

    .line 500
    :cond_15
    new-instance v10, Landroid/graphics/PointF;

    .line 501
    .line 502
    const/4 v2, 0x0

    .line 503
    invoke-direct {v10, v2, v2}, Landroid/graphics/PointF;-><init>(FF)V

    .line 504
    .line 505
    .line 506
    :goto_7
    iget v2, v10, Landroid/graphics/PointF;->x:F

    .line 507
    .line 508
    mul-float v2, v2, v23

    .line 509
    .line 510
    iget v7, v10, Landroid/graphics/PointF;->y:F

    .line 511
    .line 512
    mul-float/2addr v7, v9

    .line 513
    sget-object v9, Loou;->W:Lomh;

    .line 514
    .line 515
    invoke-interface {v9}, Lomh;->g()Ljava/lang/Object;

    .line 516
    .line 517
    .line 518
    move-result-object v9

    .line 519
    const-string v10, "getValue(...)"

    .line 520
    .line 521
    invoke-static {v9, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 522
    .line 523
    .line 524
    check-cast v9, Ljava/lang/Number;

    .line 525
    .line 526
    invoke-virtual {v9}, Ljava/lang/Number;->doubleValue()D

    .line 527
    .line 528
    .line 529
    move-result-wide v14

    .line 530
    invoke-static {v14, v15}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 531
    .line 532
    .line 533
    move-result-object v9

    .line 534
    invoke-virtual {v9}, Ljava/lang/Number;->doubleValue()D

    .line 535
    .line 536
    .line 537
    move-result-wide v20

    .line 538
    const-wide/16 v25, 0x0

    .line 539
    .line 540
    cmpl-double v9, v20, v25

    .line 541
    .line 542
    if-ltz v9, :cond_16

    .line 543
    .line 544
    const-wide v27, 0x4056800000000000L    # 90.0

    .line 545
    .line 546
    .line 547
    .line 548
    .line 549
    cmpg-double v9, v20, v27

    .line 550
    .line 551
    if-gez v9, :cond_16

    .line 552
    .line 553
    const/4 v9, 0x1

    .line 554
    goto :goto_8

    .line 555
    :cond_16
    const/4 v9, 0x0

    .line 556
    :goto_8
    invoke-static {v9}, Lskj;->e(Z)V

    .line 557
    .line 558
    .line 559
    invoke-static {v14, v15}, Ljava/lang/Math;->toRadians(D)D

    .line 560
    .line 561
    .line 562
    move-result-wide v14

    .line 563
    invoke-static {v14, v15}, Ljava/lang/Math;->tan(D)D

    .line 564
    .line 565
    .line 566
    move-result-wide v14

    .line 567
    invoke-static {v3}, Ljava/lang/Math;->abs(F)F

    .line 568
    .line 569
    .line 570
    move-result v9

    .line 571
    move/from16 v20, v11

    .line 572
    .line 573
    float-to-double v11, v9

    .line 574
    invoke-static/range {v20 .. v20}, Ljava/lang/Math;->abs(F)F

    .line 575
    .line 576
    .line 577
    move-result v9

    .line 578
    move-wide/from16 v27, v11

    .line 579
    .line 580
    float-to-double v11, v9

    .line 581
    mul-double/2addr v11, v14

    .line 582
    cmpg-double v9, v27, v11

    .line 583
    .line 584
    const-string v14, "access$getContext$p$s-1296032056(...)"

    .line 585
    .line 586
    if-gez v9, :cond_17

    .line 587
    .line 588
    move/from16 v21, v2

    .line 589
    .line 590
    move v15, v3

    .line 591
    goto :goto_9

    .line 592
    :cond_17
    sget-object v9, Loou;->X:Lomh;

    .line 593
    .line 594
    invoke-interface {v9}, Lomh;->g()Ljava/lang/Object;

    .line 595
    .line 596
    .line 597
    move-result-object v9

    .line 598
    check-cast v9, Ljava/lang/Boolean;

    .line 599
    .line 600
    invoke-virtual {v9}, Ljava/lang/Boolean;->booleanValue()Z

    .line 601
    .line 602
    .line 603
    move-result v9

    .line 604
    if-eqz v9, :cond_18

    .line 605
    .line 606
    invoke-static/range {v20 .. v20}, Ljava/lang/Math;->abs(F)F

    .line 607
    .line 608
    .line 609
    move-result v9

    .line 610
    invoke-static {v3}, Ljava/lang/Math;->abs(F)F

    .line 611
    .line 612
    .line 613
    move-result v11

    .line 614
    cmpl-float v9, v9, v11

    .line 615
    .line 616
    if-ltz v9, :cond_18

    .line 617
    .line 618
    sget-object v9, Loou;->Y:Lomh;

    .line 619
    .line 620
    invoke-interface {v9}, Lomh;->g()Ljava/lang/Object;

    .line 621
    .line 622
    .line 623
    move-result-object v9

    .line 624
    invoke-static {v9, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 625
    .line 626
    .line 627
    check-cast v9, Ljava/lang/Number;

    .line 628
    .line 629
    invoke-virtual {v9}, Ljava/lang/Number;->doubleValue()D

    .line 630
    .line 631
    .line 632
    move-result-wide v11

    .line 633
    cmpl-double v9, v11, v25

    .line 634
    .line 635
    if-lez v9, :cond_18

    .line 636
    .line 637
    invoke-static/range {v20 .. v20}, Ljava/lang/Math;->abs(F)F

    .line 638
    .line 639
    .line 640
    move-result v9

    .line 641
    move-wide/from16 v27, v11

    .line 642
    .line 643
    float-to-double v11, v9

    .line 644
    iget-object v9, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->o:Landroid/content/Context;

    .line 645
    .line 646
    invoke-static {v9, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 647
    .line 648
    .line 649
    move/from16 v21, v2

    .line 650
    .line 651
    move v15, v3

    .line 652
    float-to-double v2, v6

    .line 653
    invoke-static {v11, v12, v9}, Loqe;->c(DLandroid/content/Context;)D

    .line 654
    .line 655
    .line 656
    move-result-wide v11

    .line 657
    mul-double/2addr v11, v2

    .line 658
    cmpl-double v2, v11, v27

    .line 659
    .line 660
    if-ltz v2, :cond_19

    .line 661
    .line 662
    :goto_9
    const/4 v2, 0x0

    .line 663
    goto :goto_a

    .line 664
    :cond_18
    move/from16 v21, v2

    .line 665
    .line 666
    move v15, v3

    .line 667
    :cond_19
    move v2, v7

    .line 668
    :goto_a
    const/16 v24, 0x0

    .line 669
    .line 670
    cmpg-float v3, v2, v24

    .line 671
    .line 672
    if-eqz v3, :cond_1a

    .line 673
    .line 674
    sget-object v3, Loou;->Z:Lomh;

    .line 675
    .line 676
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 677
    .line 678
    .line 679
    move-result-object v3

    .line 680
    invoke-static {v3, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 681
    .line 682
    .line 683
    check-cast v3, Ljava/lang/Number;

    .line 684
    .line 685
    invoke-virtual {v3}, Ljava/lang/Number;->doubleValue()D

    .line 686
    .line 687
    .line 688
    move-result-wide v11

    .line 689
    cmpl-double v3, v11, v25

    .line 690
    .line 691
    if-lez v3, :cond_1a

    .line 692
    .line 693
    invoke-static {v15}, Ljava/lang/Math;->abs(F)F

    .line 694
    .line 695
    .line 696
    move-result v3

    .line 697
    move v7, v2

    .line 698
    float-to-double v2, v3

    .line 699
    iget-object v9, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->o:Landroid/content/Context;

    .line 700
    .line 701
    invoke-static {v9, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 702
    .line 703
    .line 704
    move/from16 v23, v6

    .line 705
    .line 706
    move/from16 v27, v7

    .line 707
    .line 708
    float-to-double v6, v4

    .line 709
    invoke-static {v2, v3, v9}, Loqe;->c(DLandroid/content/Context;)D

    .line 710
    .line 711
    .line 712
    move-result-wide v2

    .line 713
    mul-double/2addr v2, v6

    .line 714
    cmpg-double v2, v2, v11

    .line 715
    .line 716
    if-gez v2, :cond_1b

    .line 717
    .line 718
    const/4 v2, 0x0

    .line 719
    goto :goto_b

    .line 720
    :cond_1a
    move/from16 v27, v2

    .line 721
    .line 722
    move/from16 v23, v6

    .line 723
    .line 724
    :cond_1b
    move/from16 v2, v27

    .line 725
    .line 726
    :goto_b
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 727
    .line 728
    .line 729
    move-result-wide v6

    .line 730
    invoke-virtual {v8}, Landroid/view/MotionEvent;->getEventTime()J

    .line 731
    .line 732
    .line 733
    move-result-wide v11

    .line 734
    sub-long/2addr v6, v11

    .line 735
    const-wide/16 v11, 0x0

    .line 736
    .line 737
    cmp-long v3, v6, v11

    .line 738
    .line 739
    if-lez v3, :cond_1c

    .line 740
    .line 741
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 742
    .line 743
    .line 744
    move-result-wide v27

    .line 745
    invoke-virtual {v8}, Landroid/view/MotionEvent;->getEventTime()J

    .line 746
    .line 747
    .line 748
    move-result-wide v29

    .line 749
    const/high16 v3, 0x447a0000    # 1000.0f

    .line 750
    .line 751
    sub-long v6, v27, v29

    .line 752
    .line 753
    long-to-float v6, v6

    .line 754
    div-float/2addr v6, v3

    .line 755
    goto :goto_c

    .line 756
    :cond_1c
    const/high16 v3, 0x447a0000    # 1000.0f

    .line 757
    .line 758
    const/4 v6, 0x0

    .line 759
    :goto_c
    sget-object v7, Loou;->U:Lomh;

    .line 760
    .line 761
    invoke-interface {v7}, Lomh;->g()Ljava/lang/Object;

    .line 762
    .line 763
    .line 764
    move-result-object v7

    .line 765
    invoke-static {v7, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 766
    .line 767
    .line 768
    check-cast v7, Ljava/lang/Number;

    .line 769
    .line 770
    move/from16 v27, v3

    .line 771
    .line 772
    move v9, v4

    .line 773
    invoke-virtual {v7}, Ljava/lang/Number;->doubleValue()D

    .line 774
    .line 775
    .line 776
    move-result-wide v3

    .line 777
    invoke-static {v6, v3, v4}, Lopu;->e(FD)F

    .line 778
    .line 779
    .line 780
    move-result v3

    .line 781
    sget-object v4, Loou;->V:Lomh;

    .line 782
    .line 783
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 784
    .line 785
    .line 786
    move-result-object v4

    .line 787
    invoke-static {v4, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 788
    .line 789
    .line 790
    check-cast v4, Ljava/lang/Number;

    .line 791
    .line 792
    invoke-virtual {v4}, Ljava/lang/Number;->doubleValue()D

    .line 793
    .line 794
    .line 795
    move-result-wide v11

    .line 796
    invoke-static {v6, v11, v12}, Lopu;->e(FD)F

    .line 797
    .line 798
    .line 799
    move-result v4

    .line 800
    iget v6, v0, Lopu;->b:F

    .line 801
    .line 802
    mul-float/2addr v6, v3

    .line 803
    mul-float v3, v21, v23

    .line 804
    .line 805
    iget-boolean v11, v0, Lopu;->f:Z

    .line 806
    .line 807
    if-nez v11, :cond_1d

    .line 808
    .line 809
    sget-object v7, Loou;->h:Lomh;

    .line 810
    .line 811
    invoke-interface {v7}, Lomh;->g()Ljava/lang/Object;

    .line 812
    .line 813
    .line 814
    move-result-object v7

    .line 815
    check-cast v7, Ljava/lang/Boolean;

    .line 816
    .line 817
    invoke-virtual {v7}, Ljava/lang/Boolean;->booleanValue()Z

    .line 818
    .line 819
    .line 820
    move-result v7

    .line 821
    if-eqz v7, :cond_1d

    .line 822
    .line 823
    const/high16 v18, 0x3f800000    # 1.0f

    .line 824
    .line 825
    goto :goto_d

    .line 826
    :cond_1d
    move/from16 v18, v9

    .line 827
    .line 828
    :goto_d
    iget v7, v0, Lopu;->c:F

    .line 829
    .line 830
    mul-float/2addr v7, v4

    .line 831
    mul-float v2, v2, v18

    .line 832
    .line 833
    iget-boolean v12, v0, Lopu;->e:Z

    .line 834
    .line 835
    if-eqz v12, :cond_1e

    .line 836
    .line 837
    sget-object v4, Loou;->f:Lomh;

    .line 838
    .line 839
    goto :goto_e

    .line 840
    :cond_1e
    sget-object v4, Loou;->e:Lomh;

    .line 841
    .line 842
    :goto_e
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 843
    .line 844
    .line 845
    move-result-object v4

    .line 846
    invoke-static {v4, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 847
    .line 848
    .line 849
    check-cast v4, Ljava/lang/Number;

    .line 850
    .line 851
    move/from16 v18, v2

    .line 852
    .line 853
    move v9, v3

    .line 854
    invoke-virtual {v4}, Ljava/lang/Number;->doubleValue()D

    .line 855
    .line 856
    .line 857
    move-result-wide v2

    .line 858
    iget-object v4, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->o:Landroid/content/Context;

    .line 859
    .line 860
    invoke-static {v4, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 861
    .line 862
    .line 863
    invoke-static {v2, v3, v4}, Loqe;->b(DLandroid/content/Context;)D

    .line 864
    .line 865
    .line 866
    move-result-wide v2

    .line 867
    if-eqz v11, :cond_1f

    .line 868
    .line 869
    sget-object v21, Loou;->i:Lomh;

    .line 870
    .line 871
    goto :goto_f

    .line 872
    :cond_1f
    sget-object v21, Loou;->g:Lomh;

    .line 873
    .line 874
    :goto_f
    add-float v7, v7, v18

    .line 875
    .line 876
    add-float/2addr v6, v9

    .line 877
    invoke-interface/range {v21 .. v21}, Lomh;->g()Ljava/lang/Object;

    .line 878
    .line 879
    .line 880
    move-result-object v9

    .line 881
    invoke-static {v9, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 882
    .line 883
    .line 884
    check-cast v9, Ljava/lang/Number;

    .line 885
    .line 886
    move-wide/from16 v30, v2

    .line 887
    .line 888
    invoke-virtual {v9}, Ljava/lang/Number;->doubleValue()D

    .line 889
    .line 890
    .line 891
    move-result-wide v2

    .line 892
    invoke-static {v4, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 893
    .line 894
    .line 895
    invoke-static {v2, v3, v4}, Loqe;->b(DLandroid/content/Context;)D

    .line 896
    .line 897
    .line 898
    move-result-wide v2

    .line 899
    move-wide/from16 v32, v2

    .line 900
    .line 901
    float-to-double v2, v6

    .line 902
    div-double v2, v2, v30

    .line 903
    .line 904
    move/from16 v18, v11

    .line 905
    .line 906
    move/from16 v21, v12

    .line 907
    .line 908
    float-to-double v11, v7

    .line 909
    div-double v11, v11, v32

    .line 910
    .line 911
    double-to-int v9, v11

    .line 912
    double-to-int v2, v2

    .line 913
    if-nez v2, :cond_21

    .line 914
    .line 915
    if-eqz v9, :cond_20

    .line 916
    .line 917
    const/4 v2, 0x0

    .line 918
    goto :goto_10

    .line 919
    :cond_20
    move/from16 v32, v6

    .line 920
    .line 921
    move/from16 v41, v7

    .line 922
    .line 923
    const/4 v2, 0x0

    .line 924
    const/4 v3, 0x0

    .line 925
    const/4 v6, 0x1

    .line 926
    const/4 v9, 0x0

    .line 927
    const/16 v24, 0x0

    .line 928
    .line 929
    goto/16 :goto_17

    .line 930
    .line 931
    :cond_21
    :goto_10
    sget-object v3, Loou;->am:Lomh;

    .line 932
    .line 933
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 934
    .line 935
    .line 936
    move-result-object v3

    .line 937
    invoke-static {v3, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 938
    .line 939
    .line 940
    check-cast v3, Ljava/lang/Number;

    .line 941
    .line 942
    invoke-virtual {v3}, Ljava/lang/Number;->doubleValue()D

    .line 943
    .line 944
    .line 945
    move-result-wide v11

    .line 946
    invoke-static {v4, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 947
    .line 948
    .line 949
    const/4 v3, 0x1

    .line 950
    invoke-static {v11, v12, v4, v3}, Loqe;->d(DLandroid/content/Context;I)D

    .line 951
    .line 952
    .line 953
    move-result-wide v11

    .line 954
    double-to-float v3, v11

    .line 955
    mul-float v11, v20, v20

    .line 956
    .line 957
    mul-float v12, v15, v15

    .line 958
    .line 959
    move/from16 v23, v2

    .line 960
    .line 961
    iget-object v2, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->l:Landroid/view/VelocityTracker;

    .line 962
    .line 963
    if-eqz v2, :cond_2a

    .line 964
    .line 965
    mul-float/2addr v3, v3

    .line 966
    add-float/2addr v11, v12

    .line 967
    cmpg-float v2, v11, v3

    .line 968
    .line 969
    if-gez v2, :cond_2a

    .line 970
    .line 971
    invoke-static {v4, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 972
    .line 973
    .line 974
    const-wide/high16 v2, 0x4064000000000000L    # 160.0

    .line 975
    .line 976
    invoke-static {v2, v3, v4}, Loqe;->b(DLandroid/content/Context;)D

    .line 977
    .line 978
    .line 979
    move-result-wide v2

    .line 980
    double-to-float v2, v2

    .line 981
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getHistorySize()I

    .line 982
    .line 983
    .line 984
    move-result v3

    .line 985
    add-int/lit8 v3, v3, 0x2

    .line 986
    .line 987
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 988
    .line 989
    .line 990
    move-result-wide v11

    .line 991
    move/from16 v16, v2

    .line 992
    .line 993
    move/from16 v32, v6

    .line 994
    .line 995
    const/4 v2, 0x0

    .line 996
    const/4 v6, 0x0

    .line 997
    const/16 v30, 0x0

    .line 998
    .line 999
    const/16 v31, 0x0

    .line 1000
    .line 1001
    :goto_11
    if-ge v6, v3, :cond_27

    .line 1002
    .line 1003
    add-int/lit8 v33, v6, 0x1

    .line 1004
    .line 1005
    invoke-static {v8, v3, v1, v6}, Lopu;->g(Landroid/view/MotionEvent;ILandroid/view/MotionEvent;I)J

    .line 1006
    .line 1007
    .line 1008
    move-result-wide v34

    .line 1009
    sub-long v36, v11, v34

    .line 1010
    .line 1011
    const-wide/16 v38, 0x32

    .line 1012
    .line 1013
    cmp-long v36, v36, v38

    .line 1014
    .line 1015
    if-gtz v36, :cond_26

    .line 1016
    .line 1017
    invoke-static {v8, v3, v1, v6}, Lopu;->c(Landroid/view/MotionEvent;ILandroid/view/MotionEvent;I)F

    .line 1018
    .line 1019
    .line 1020
    move-result v36

    .line 1021
    invoke-static {v8, v3, v1, v6}, Lopu;->d(Landroid/view/MotionEvent;ILandroid/view/MotionEvent;I)F

    .line 1022
    .line 1023
    .line 1024
    move-result v37

    .line 1025
    invoke-static {v8, v3, v1, v6}, Lopu;->b(Landroid/view/MotionEvent;ILandroid/view/MotionEvent;I)F

    .line 1026
    .line 1027
    .line 1028
    move-result v6

    .line 1029
    move/from16 v38, v2

    .line 1030
    .line 1031
    move/from16 v2, v33

    .line 1032
    .line 1033
    :goto_12
    if-ge v2, v3, :cond_25

    .line 1034
    .line 1035
    invoke-static {v8, v3, v1, v2}, Lopu;->g(Landroid/view/MotionEvent;ILandroid/view/MotionEvent;I)J

    .line 1036
    .line 1037
    .line 1038
    move-result-wide v39

    .line 1039
    move/from16 v42, v6

    .line 1040
    .line 1041
    move/from16 v41, v7

    .line 1042
    .line 1043
    sub-long v6, v39, v34

    .line 1044
    .line 1045
    long-to-float v6, v6

    .line 1046
    div-float v6, v6, v27

    .line 1047
    .line 1048
    const/16 v24, 0x0

    .line 1049
    .line 1050
    cmpl-float v7, v6, v24

    .line 1051
    .line 1052
    if-lez v7, :cond_24

    .line 1053
    .line 1054
    invoke-static {v8, v3, v1, v2}, Lopu;->b(Landroid/view/MotionEvent;ILandroid/view/MotionEvent;I)F

    .line 1055
    .line 1056
    .line 1057
    move-result v7

    .line 1058
    sub-float v7, v7, v42

    .line 1059
    .line 1060
    invoke-static {v7}, Ljava/lang/Math;->abs(F)F

    .line 1061
    .line 1062
    .line 1063
    move-result v7

    .line 1064
    div-float/2addr v7, v6

    .line 1065
    invoke-static {v8, v3, v1, v2}, Lopu;->c(Landroid/view/MotionEvent;ILandroid/view/MotionEvent;I)F

    .line 1066
    .line 1067
    .line 1068
    move-result v39

    .line 1069
    sub-float v39, v39, v36

    .line 1070
    .line 1071
    invoke-static/range {v39 .. v39}, Ljava/lang/Math;->abs(F)F

    .line 1072
    .line 1073
    .line 1074
    move-result v39

    .line 1075
    div-float v39, v39, v6

    .line 1076
    .line 1077
    invoke-static {v8, v3, v1, v2}, Lopu;->d(Landroid/view/MotionEvent;ILandroid/view/MotionEvent;I)F

    .line 1078
    .line 1079
    .line 1080
    move-result v40

    .line 1081
    sub-float v40, v40, v37

    .line 1082
    .line 1083
    invoke-static/range {v40 .. v40}, Ljava/lang/Math;->abs(F)F

    .line 1084
    .line 1085
    .line 1086
    move-result v40

    .line 1087
    div-float v40, v40, v6

    .line 1088
    .line 1089
    cmpl-float v6, v7, v38

    .line 1090
    .line 1091
    if-gtz v6, :cond_22

    .line 1092
    .line 1093
    move/from16 v7, v38

    .line 1094
    .line 1095
    :cond_22
    cmpl-float v6, v39, v30

    .line 1096
    .line 1097
    if-lez v6, :cond_23

    .line 1098
    .line 1099
    move/from16 v30, v39

    .line 1100
    .line 1101
    :cond_23
    cmpl-float v6, v40, v31

    .line 1102
    .line 1103
    move/from16 v38, v7

    .line 1104
    .line 1105
    if-lez v6, :cond_24

    .line 1106
    .line 1107
    move/from16 v31, v40

    .line 1108
    .line 1109
    :cond_24
    add-int/lit8 v2, v2, 0x1

    .line 1110
    .line 1111
    move/from16 v7, v41

    .line 1112
    .line 1113
    move/from16 v6, v42

    .line 1114
    .line 1115
    goto :goto_12

    .line 1116
    :cond_25
    move/from16 v2, v38

    .line 1117
    .line 1118
    :cond_26
    move/from16 v41, v7

    .line 1119
    .line 1120
    move/from16 v6, v33

    .line 1121
    .line 1122
    move/from16 v7, v41

    .line 1123
    .line 1124
    goto :goto_11

    .line 1125
    :cond_27
    move/from16 v41, v7

    .line 1126
    .line 1127
    const/16 v24, 0x0

    .line 1128
    .line 1129
    float-to-double v2, v2

    .line 1130
    const-wide/high16 v6, 0x4010000000000000L    # 4.0

    .line 1131
    .line 1132
    cmpl-double v2, v2, v6

    .line 1133
    .line 1134
    if-lez v2, :cond_28

    .line 1135
    .line 1136
    const/4 v2, 0x1

    .line 1137
    goto :goto_13

    .line 1138
    :cond_28
    const/4 v2, 0x0

    .line 1139
    :goto_13
    cmpl-float v3, v30, v16

    .line 1140
    .line 1141
    if-gtz v3, :cond_29

    .line 1142
    .line 1143
    cmpl-float v3, v31, v16

    .line 1144
    .line 1145
    if-gtz v3, :cond_29

    .line 1146
    .line 1147
    const/4 v3, 0x0

    .line 1148
    goto :goto_14

    .line 1149
    :cond_29
    const/4 v3, 0x1

    .line 1150
    :goto_14
    new-instance v6, Lopr;

    .line 1151
    .line 1152
    invoke-direct {v6, v2, v3}, Lopr;-><init>(ZZ)V

    .line 1153
    .line 1154
    .line 1155
    goto :goto_15

    .line 1156
    :cond_2a
    move/from16 v32, v6

    .line 1157
    .line 1158
    move/from16 v41, v7

    .line 1159
    .line 1160
    const/16 v24, 0x0

    .line 1161
    .line 1162
    const/4 v6, 0x0

    .line 1163
    :goto_15
    if-eqz v6, :cond_2c

    .line 1164
    .line 1165
    iget-boolean v2, v6, Lopr;->a:Z

    .line 1166
    .line 1167
    if-nez v2, :cond_2b

    .line 1168
    .line 1169
    iget-boolean v2, v6, Lopr;->b:Z

    .line 1170
    .line 1171
    if-eqz v2, :cond_2c

    .line 1172
    .line 1173
    :cond_2b
    move/from16 v2, v23

    .line 1174
    .line 1175
    const/4 v3, 0x1

    .line 1176
    goto :goto_16

    .line 1177
    :cond_2c
    move/from16 v2, v23

    .line 1178
    .line 1179
    const/4 v3, 0x0

    .line 1180
    :goto_16
    const/4 v6, 0x1

    .line 1181
    :goto_17
    if-ne v6, v3, :cond_2d

    .line 1182
    .line 1183
    const/4 v2, 0x0

    .line 1184
    :cond_2d
    if-ne v6, v3, :cond_2e

    .line 1185
    .line 1186
    const/4 v9, 0x0

    .line 1187
    :cond_2e
    const/4 v3, 0x0

    .line 1188
    invoke-virtual {v5, v1, v3, v3}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->c(Landroid/view/MotionEvent;Ljava/lang/Integer;Ljava/lang/Integer;)Lopx;

    .line 1189
    .line 1190
    .line 1191
    move-result-object v6

    .line 1192
    iget-object v0, v0, Lopu;->g:Landroid/graphics/PointF;

    .line 1193
    .line 1194
    const/16 v3, 0x14

    .line 1195
    .line 1196
    if-eqz v0, :cond_30

    .line 1197
    .line 1198
    if-eqz v6, :cond_30

    .line 1199
    .line 1200
    iget v7, v6, Lopx;->a:I

    .line 1201
    .line 1202
    if-ne v7, v3, :cond_2f

    .line 1203
    .line 1204
    invoke-virtual {v4}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 1205
    .line 1206
    .line 1207
    move-result-object v7

    .line 1208
    invoke-virtual {v7}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 1209
    .line 1210
    .line 1211
    move-result-object v7

    .line 1212
    iget v7, v7, Landroid/util/DisplayMetrics;->heightPixels:I

    .line 1213
    .line 1214
    int-to-float v7, v7

    .line 1215
    iget v8, v0, Landroid/graphics/PointF;->y:F

    .line 1216
    .line 1217
    sub-float/2addr v7, v8

    .line 1218
    sget-object v8, Loou;->v:Lomh;

    .line 1219
    .line 1220
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 1221
    .line 1222
    .line 1223
    move-result-object v8

    .line 1224
    invoke-static {v8, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1225
    .line 1226
    .line 1227
    check-cast v8, Ljava/lang/Number;

    .line 1228
    .line 1229
    invoke-virtual {v8}, Ljava/lang/Number;->doubleValue()D

    .line 1230
    .line 1231
    .line 1232
    move-result-wide v11

    .line 1233
    invoke-static {v4, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1234
    .line 1235
    .line 1236
    invoke-static {v11, v12, v4}, Loqe;->b(DLandroid/content/Context;)D

    .line 1237
    .line 1238
    .line 1239
    move-result-wide v11

    .line 1240
    float-to-double v7, v7

    .line 1241
    cmpg-double v7, v7, v11

    .line 1242
    .line 1243
    if-ltz v7, :cond_31

    .line 1244
    .line 1245
    move v7, v3

    .line 1246
    :cond_2f
    sget-object v8, Loou;->y:Lomh;

    .line 1247
    .line 1248
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 1249
    .line 1250
    .line 1251
    move-result-object v8

    .line 1252
    invoke-static {v8, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1253
    .line 1254
    .line 1255
    check-cast v8, Ljava/lang/Number;

    .line 1256
    .line 1257
    invoke-virtual {v8}, Ljava/lang/Number;->doubleValue()D

    .line 1258
    .line 1259
    .line 1260
    move-result-wide v11

    .line 1261
    invoke-static {v11, v12}, Ljava/lang/Math;->abs(D)D

    .line 1262
    .line 1263
    .line 1264
    move-result-wide v30

    .line 1265
    const-wide v33, 0x7fefffffffffffffL    # Double.MAX_VALUE

    .line 1266
    .line 1267
    .line 1268
    .line 1269
    .line 1270
    cmpg-double v8, v30, v33

    .line 1271
    .line 1272
    if-gtz v8, :cond_31

    .line 1273
    .line 1274
    cmpg-double v8, v11, v25

    .line 1275
    .line 1276
    if-lez v8, :cond_31

    .line 1277
    .line 1278
    iget-object v8, v6, Lopx;->d:Landroid/graphics/PointF;

    .line 1279
    .line 1280
    invoke-static {v4, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1281
    .line 1282
    .line 1283
    invoke-static {v11, v12, v4}, Loqe;->b(DLandroid/content/Context;)D

    .line 1284
    .line 1285
    .line 1286
    move-result-wide v11

    .line 1287
    double-to-float v11, v11

    .line 1288
    packed-switch v7, :pswitch_data_0

    .line 1289
    .line 1290
    .line 1291
    iget v7, v8, Landroid/graphics/PointF;->x:F

    .line 1292
    .line 1293
    iget v8, v0, Landroid/graphics/PointF;->x:F

    .line 1294
    .line 1295
    goto :goto_18

    .line 1296
    :pswitch_0
    iget v7, v0, Landroid/graphics/PointF;->x:F

    .line 1297
    .line 1298
    iget v8, v8, Landroid/graphics/PointF;->x:F

    .line 1299
    .line 1300
    goto :goto_18

    .line 1301
    :pswitch_1
    iget v7, v8, Landroid/graphics/PointF;->y:F

    .line 1302
    .line 1303
    iget v8, v0, Landroid/graphics/PointF;->y:F

    .line 1304
    .line 1305
    goto :goto_18

    .line 1306
    :pswitch_2
    iget v7, v0, Landroid/graphics/PointF;->y:F

    .line 1307
    .line 1308
    iget v8, v8, Landroid/graphics/PointF;->y:F

    .line 1309
    .line 1310
    :goto_18
    sub-float/2addr v7, v8

    .line 1311
    cmpg-float v7, v7, v11

    .line 1312
    .line 1313
    if-ltz v7, :cond_31

    .line 1314
    .line 1315
    :cond_30
    const/4 v11, 0x0

    .line 1316
    goto :goto_19

    .line 1317
    :cond_31
    const/4 v11, 0x1

    .line 1318
    :goto_19
    if-nez v2, :cond_33

    .line 1319
    .line 1320
    if-nez v9, :cond_32

    .line 1321
    .line 1322
    const/4 v2, 0x0

    .line 1323
    const/4 v7, 0x1

    .line 1324
    const/4 v12, 0x0

    .line 1325
    goto :goto_1b

    .line 1326
    :cond_32
    move v12, v9

    .line 1327
    const/4 v2, 0x0

    .line 1328
    goto :goto_1a

    .line 1329
    :cond_33
    move v12, v9

    .line 1330
    :goto_1a
    const/4 v7, 0x0

    .line 1331
    :goto_1b
    if-eqz v6, :cond_3e

    .line 1332
    .line 1333
    if-nez v22, :cond_3e

    .line 1334
    .line 1335
    if-nez v11, :cond_3e

    .line 1336
    .line 1337
    iget-boolean v8, v6, Lopx;->e:Z

    .line 1338
    .line 1339
    if-nez v8, :cond_34

    .line 1340
    .line 1341
    invoke-virtual {v5}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->m()V

    .line 1342
    .line 1343
    .line 1344
    move-object/from16 v16, v0

    .line 1345
    .line 1346
    move-object/from16 v26, v4

    .line 1347
    .line 1348
    move/from16 v23, v7

    .line 1349
    .line 1350
    goto :goto_1c

    .line 1351
    :cond_34
    sget v8, Ladba;->b:I

    .line 1352
    .line 1353
    sget-object v8, Loou;->aH:Lomh;

    .line 1354
    .line 1355
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 1356
    .line 1357
    .line 1358
    move-result-object v8

    .line 1359
    invoke-static {v8, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1360
    .line 1361
    .line 1362
    check-cast v8, Ljava/lang/Number;

    .line 1363
    .line 1364
    invoke-virtual {v8}, Ljava/lang/Number;->longValue()J

    .line 1365
    .line 1366
    .line 1367
    move-result-wide v8

    .line 1368
    move-object/from16 v16, v4

    .line 1369
    .line 1370
    const-wide/16 v3, 0x0

    .line 1371
    .line 1372
    invoke-static {v8, v9, v3, v4}, Lacyo;->v(JJ)J

    .line 1373
    .line 1374
    .line 1375
    move-result-wide v8

    .line 1376
    sget-object v3, Ladbc;->c:Ladbc;

    .line 1377
    .line 1378
    invoke-static {v8, v9, v3}, Lacyo;->N(JLadbc;)J

    .line 1379
    .line 1380
    .line 1381
    move-result-wide v8

    .line 1382
    invoke-static {v8, v9}, Ladba;->n(J)Z

    .line 1383
    .line 1384
    .line 1385
    move-result v4

    .line 1386
    if-nez v4, :cond_37

    .line 1387
    .line 1388
    invoke-virtual {v5}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->m()V

    .line 1389
    .line 1390
    .line 1391
    sget-object v3, Loqq;->a:Loqq;

    .line 1392
    .line 1393
    sget-object v3, Loou;->aG:Lomh;

    .line 1394
    .line 1395
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 1396
    .line 1397
    .line 1398
    move-result-object v3

    .line 1399
    invoke-static {v3, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1400
    .line 1401
    .line 1402
    check-cast v3, Ljava/lang/Number;

    .line 1403
    .line 1404
    invoke-virtual {v3}, Ljava/lang/Number;->longValue()J

    .line 1405
    .line 1406
    .line 1407
    move-result-wide v3

    .line 1408
    invoke-static {v3, v4}, Lpjh;->E(J)Loqq;

    .line 1409
    .line 1410
    .line 1411
    move-result-object v3

    .line 1412
    sget-object v4, Loqq;->c:Loqq;

    .line 1413
    .line 1414
    if-ne v3, v4, :cond_36

    .line 1415
    .line 1416
    invoke-static {v15}, Ljava/lang/Math;->abs(F)F

    .line 1417
    .line 1418
    .line 1419
    move-result v3

    .line 1420
    float-to-double v3, v3

    .line 1421
    move-object/from16 v10, v16

    .line 1422
    .line 1423
    invoke-static {v10, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1424
    .line 1425
    .line 1426
    invoke-static {v3, v4, v10}, Loqe;->c(DLandroid/content/Context;)D

    .line 1427
    .line 1428
    .line 1429
    move-result-wide v3

    .line 1430
    const-wide/high16 v8, 0x4042000000000000L    # 36.0

    .line 1431
    .line 1432
    cmpl-double v3, v3, v8

    .line 1433
    .line 1434
    move-object/from16 v16, v0

    .line 1435
    .line 1436
    if-ltz v3, :cond_35

    .line 1437
    .line 1438
    move-object v3, v10

    .line 1439
    move/from16 v25, v11

    .line 1440
    .line 1441
    move-object/from16 v19, v13

    .line 1442
    .line 1443
    move/from16 v17, v15

    .line 1444
    .line 1445
    move/from16 v1, v20

    .line 1446
    .line 1447
    goto/16 :goto_20

    .line 1448
    .line 1449
    :cond_35
    move/from16 v23, v7

    .line 1450
    .line 1451
    move-object/from16 v26, v10

    .line 1452
    .line 1453
    :goto_1c
    move/from16 v25, v11

    .line 1454
    .line 1455
    goto :goto_1f

    .line 1456
    :cond_36
    move/from16 v23, v7

    .line 1457
    .line 1458
    move/from16 v25, v11

    .line 1459
    .line 1460
    move-object/from16 v26, v16

    .line 1461
    .line 1462
    move-object/from16 v16, v0

    .line 1463
    .line 1464
    goto :goto_1f

    .line 1465
    :cond_37
    move-object/from16 v10, v16

    .line 1466
    .line 1467
    move-object/from16 v16, v0

    .line 1468
    .line 1469
    invoke-virtual/range {p1 .. p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 1470
    .line 1471
    .line 1472
    move-result-wide v0

    .line 1473
    invoke-static {v0, v1, v3}, Lacyo;->N(JLadbc;)J

    .line 1474
    .line 1475
    .line 1476
    move-result-wide v0

    .line 1477
    if-nez v7, :cond_39

    .line 1478
    .line 1479
    iget-object v4, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->k:Ladds;

    .line 1480
    .line 1481
    move/from16 v23, v7

    .line 1482
    .line 1483
    const/4 v7, 0x0

    .line 1484
    if-eqz v4, :cond_38

    .line 1485
    .line 1486
    invoke-interface {v4, v7}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 1487
    .line 1488
    .line 1489
    :cond_38
    iput-object v7, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->k:Ladds;

    .line 1490
    .line 1491
    new-instance v4, Ladba;

    .line 1492
    .line 1493
    invoke-direct {v4, v0, v1}, Ladba;-><init>(J)V

    .line 1494
    .line 1495
    .line 1496
    iput-object v4, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->j:Ladba;

    .line 1497
    .line 1498
    const/4 v4, 0x0

    .line 1499
    goto :goto_1d

    .line 1500
    :cond_39
    move/from16 v23, v7

    .line 1501
    .line 1502
    const/4 v4, 0x1

    .line 1503
    :goto_1d
    iget-object v7, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->j:Ladba;

    .line 1504
    .line 1505
    move-object/from16 v26, v10

    .line 1506
    .line 1507
    move/from16 v25, v11

    .line 1508
    .line 1509
    if-eqz v7, :cond_3a

    .line 1510
    .line 1511
    iget-wide v10, v7, Ladba;->a:J

    .line 1512
    .line 1513
    goto :goto_1e

    .line 1514
    :cond_3a
    move-wide v10, v0

    .line 1515
    :goto_1e
    new-instance v7, Ladba;

    .line 1516
    .line 1517
    invoke-direct {v7, v10, v11}, Ladba;-><init>(J)V

    .line 1518
    .line 1519
    .line 1520
    iput-object v7, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->j:Ladba;

    .line 1521
    .line 1522
    invoke-static {v0, v1, v10, v11}, Ladba;->f(JJ)J

    .line 1523
    .line 1524
    .line 1525
    move-result-wide v0

    .line 1526
    new-instance v7, Ladba;

    .line 1527
    .line 1528
    invoke-direct {v7, v0, v1}, Ladba;-><init>(J)V

    .line 1529
    .line 1530
    .line 1531
    new-instance v0, Ladba;

    .line 1532
    .line 1533
    const-wide/16 v10, 0x0

    .line 1534
    .line 1535
    invoke-direct {v0, v10, v11}, Ladba;-><init>(J)V

    .line 1536
    .line 1537
    .line 1538
    invoke-static {v7, v0}, Lacyo;->y(Ljava/lang/Comparable;Ljava/lang/Comparable;)Ljava/lang/Comparable;

    .line 1539
    .line 1540
    .line 1541
    move-result-object v0

    .line 1542
    check-cast v0, Ladba;

    .line 1543
    .line 1544
    iget-wide v0, v0, Ladba;->a:J

    .line 1545
    .line 1546
    invoke-static {v0, v1, v8, v9}, Ladba;->b(JJ)I

    .line 1547
    .line 1548
    .line 1549
    move-result v7

    .line 1550
    if-ltz v7, :cond_3c

    .line 1551
    .line 1552
    if-eqz v4, :cond_3c

    .line 1553
    .line 1554
    :goto_1f
    if-nez v23, :cond_3b

    .line 1555
    .line 1556
    move-object/from16 v19, v13

    .line 1557
    .line 1558
    move/from16 v17, v15

    .line 1559
    .line 1560
    move/from16 v1, v20

    .line 1561
    .line 1562
    move-object/from16 v3, v26

    .line 1563
    .line 1564
    :goto_20
    const/4 v0, 0x0

    .line 1565
    const/4 v4, 0x0

    .line 1566
    goto :goto_21

    .line 1567
    :cond_3b
    invoke-virtual {v5}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->m()V

    .line 1568
    .line 1569
    .line 1570
    iget v0, v6, Lopx;->a:I

    .line 1571
    .line 1572
    iget v7, v6, Lopx;->b:I

    .line 1573
    .line 1574
    iget-wide v8, v6, Lopx;->c:J

    .line 1575
    .line 1576
    new-instance v4, Lopw;

    .line 1577
    .line 1578
    move v6, v0

    .line 1579
    move-object/from16 v10, v26

    .line 1580
    .line 1581
    invoke-direct/range {v4 .. v9}, Lopw;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;IIJ)V

    .line 1582
    .line 1583
    .line 1584
    move-object v3, v10

    .line 1585
    move-object/from16 v19, v13

    .line 1586
    .line 1587
    move/from16 v17, v15

    .line 1588
    .line 1589
    move/from16 v1, v20

    .line 1590
    .line 1591
    const/4 v0, 0x0

    .line 1592
    :goto_21
    move/from16 v20, v12

    .line 1593
    .line 1594
    goto/16 :goto_23

    .line 1595
    .line 1596
    :cond_3c
    move-object/from16 v10, v26

    .line 1597
    .line 1598
    iget-object v4, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->k:Ladds;

    .line 1599
    .line 1600
    if-nez v4, :cond_3d

    .line 1601
    .line 1602
    invoke-static {v8, v9, v0, v1}, Ladba;->f(JJ)J

    .line 1603
    .line 1604
    .line 1605
    move-result-wide v0

    .line 1606
    new-instance v4, Ladba;

    .line 1607
    .line 1608
    invoke-direct {v4, v0, v1}, Ladba;-><init>(J)V

    .line 1609
    .line 1610
    .line 1611
    const/4 v0, 0x1

    .line 1612
    invoke-static {v0, v3}, Lacyo;->M(ILadbc;)J

    .line 1613
    .line 1614
    .line 1615
    move-result-wide v7

    .line 1616
    new-instance v0, Ladba;

    .line 1617
    .line 1618
    invoke-direct {v0, v7, v8}, Ladba;-><init>(J)V

    .line 1619
    .line 1620
    .line 1621
    invoke-static {v4, v0}, Lacyo;->y(Ljava/lang/Comparable;Ljava/lang/Comparable;)Ljava/lang/Comparable;

    .line 1622
    .line 1623
    .line 1624
    move-result-object v0

    .line 1625
    check-cast v0, Ladba;

    .line 1626
    .line 1627
    iget-wide v0, v0, Ladba;->a:J

    .line 1628
    .line 1629
    iget v8, v6, Lopx;->a:I

    .line 1630
    .line 1631
    iget v9, v6, Lopx;->b:I

    .line 1632
    .line 1633
    iget-wide v3, v6, Lopx;->c:J

    .line 1634
    .line 1635
    iget-object v6, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->b:Ladci;

    .line 1636
    .line 1637
    move-object/from16 v26, v10

    .line 1638
    .line 1639
    move-wide v10, v3

    .line 1640
    new-instance v4, Lopt;

    .line 1641
    .line 1642
    move v3, v12

    .line 1643
    const/4 v12, 0x0

    .line 1644
    move-object v7, v5

    .line 1645
    move-object/from16 v19, v13

    .line 1646
    .line 1647
    move/from16 v17, v15

    .line 1648
    .line 1649
    const/4 v13, 0x3

    .line 1650
    move-object v15, v6

    .line 1651
    move-wide v5, v0

    .line 1652
    move/from16 v1, v20

    .line 1653
    .line 1654
    const/4 v0, 0x0

    .line 1655
    move/from16 v20, v3

    .line 1656
    .line 1657
    move-object/from16 v3, v26

    .line 1658
    .line 1659
    invoke-direct/range {v4 .. v12}, Lopt;-><init>(JLcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;IIJLacvx;)V

    .line 1660
    .line 1661
    .line 1662
    move-object v5, v7

    .line 1663
    const/4 v7, 0x0

    .line 1664
    invoke-static {v15, v7, v0, v4, v13}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 1665
    .line 1666
    .line 1667
    move-result-object v4

    .line 1668
    iput-object v4, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->k:Ladds;

    .line 1669
    .line 1670
    goto :goto_22

    .line 1671
    :cond_3d
    move-object v3, v10

    .line 1672
    move-object/from16 v19, v13

    .line 1673
    .line 1674
    move/from16 v17, v15

    .line 1675
    .line 1676
    move/from16 v1, v20

    .line 1677
    .line 1678
    const/4 v0, 0x0

    .line 1679
    move/from16 v20, v12

    .line 1680
    .line 1681
    goto :goto_22

    .line 1682
    :cond_3e
    move-object/from16 v16, v0

    .line 1683
    .line 1684
    move-object v3, v4

    .line 1685
    move/from16 v25, v11

    .line 1686
    .line 1687
    move-object/from16 v19, v13

    .line 1688
    .line 1689
    move/from16 v17, v15

    .line 1690
    .line 1691
    move/from16 v1, v20

    .line 1692
    .line 1693
    const/4 v0, 0x0

    .line 1694
    move/from16 v20, v12

    .line 1695
    .line 1696
    invoke-virtual {v5}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->m()V

    .line 1697
    .line 1698
    .line 1699
    :goto_22
    const/4 v4, 0x0

    .line 1700
    :goto_23
    if-nez v4, :cond_4f

    .line 1701
    .line 1702
    float-to-double v6, v1

    .line 1703
    move/from16 v15, v17

    .line 1704
    .line 1705
    float-to-double v8, v15

    .line 1706
    invoke-static {v6, v7, v8, v9}, Ljava/lang/Math;->hypot(DD)D

    .line 1707
    .line 1708
    .line 1709
    move-result-wide v6

    .line 1710
    double-to-float v1, v6

    .line 1711
    invoke-static {v3, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1712
    .line 1713
    .line 1714
    float-to-double v6, v1

    .line 1715
    invoke-static {v6, v7, v3}, Loqe;->c(DLandroid/content/Context;)D

    .line 1716
    .line 1717
    .line 1718
    move-result-wide v3

    .line 1719
    if-lez v2, :cond_3f

    .line 1720
    .line 1721
    invoke-virtual/range {p1 .. p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 1722
    .line 1723
    .line 1724
    move-result-wide v6

    .line 1725
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 1726
    .line 1727
    .line 1728
    move-result-object v1

    .line 1729
    invoke-static {v3, v4}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 1730
    .line 1731
    .line 1732
    move-result-object v6

    .line 1733
    const/16 v7, 0x16

    .line 1734
    .line 1735
    invoke-virtual {v5, v7, v1, v2, v6}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->p(ILjava/lang/Long;ILjava/lang/Double;)V

    .line 1736
    .line 1737
    .line 1738
    goto :goto_24

    .line 1739
    :cond_3f
    if-gez v2, :cond_40

    .line 1740
    .line 1741
    invoke-virtual/range {p1 .. p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 1742
    .line 1743
    .line 1744
    move-result-wide v6

    .line 1745
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 1746
    .line 1747
    .line 1748
    move-result-object v1

    .line 1749
    neg-int v6, v2

    .line 1750
    invoke-static {v3, v4}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 1751
    .line 1752
    .line 1753
    move-result-object v7

    .line 1754
    const/16 v8, 0x15

    .line 1755
    .line 1756
    invoke-virtual {v5, v8, v1, v6, v7}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->p(ILjava/lang/Long;ILjava/lang/Double;)V

    .line 1757
    .line 1758
    .line 1759
    :cond_40
    :goto_24
    if-lez v20, :cond_41

    .line 1760
    .line 1761
    invoke-virtual/range {p1 .. p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 1762
    .line 1763
    .line 1764
    move-result-wide v6

    .line 1765
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 1766
    .line 1767
    .line 1768
    move-result-object v1

    .line 1769
    invoke-static {v3, v4}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 1770
    .line 1771
    .line 1772
    move-result-object v3

    .line 1773
    move/from16 v9, v20

    .line 1774
    .line 1775
    const/16 v4, 0x14

    .line 1776
    .line 1777
    invoke-virtual {v5, v4, v1, v9, v3}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->p(ILjava/lang/Long;ILjava/lang/Double;)V

    .line 1778
    .line 1779
    .line 1780
    goto :goto_25

    .line 1781
    :cond_41
    move/from16 v9, v20

    .line 1782
    .line 1783
    if-gez v9, :cond_42

    .line 1784
    .line 1785
    invoke-virtual/range {p1 .. p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 1786
    .line 1787
    .line 1788
    move-result-wide v6

    .line 1789
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 1790
    .line 1791
    .line 1792
    move-result-object v1

    .line 1793
    neg-int v6, v9

    .line 1794
    invoke-static {v3, v4}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 1795
    .line 1796
    .line 1797
    move-result-object v3

    .line 1798
    const/16 v4, 0x13

    .line 1799
    .line 1800
    invoke-virtual {v5, v4, v1, v6, v3}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->p(ILjava/lang/Long;ILjava/lang/Double;)V

    .line 1801
    .line 1802
    .line 1803
    :cond_42
    :goto_25
    new-instance v4, Lopu;

    .line 1804
    .line 1805
    invoke-static/range {p1 .. p1}, Landroid/view/MotionEvent;->obtainNoHistory(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;

    .line 1806
    .line 1807
    .line 1808
    move-result-object v6

    .line 1809
    move-object/from16 v1, v19

    .line 1810
    .line 1811
    invoke-static {v6, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1812
    .line 1813
    .line 1814
    if-eqz v2, :cond_43

    .line 1815
    .line 1816
    move/from16 v7, v24

    .line 1817
    .line 1818
    goto :goto_26

    .line 1819
    :cond_43
    move/from16 v7, v32

    .line 1820
    .line 1821
    :goto_26
    if-eqz v9, :cond_44

    .line 1822
    .line 1823
    move/from16 v8, v24

    .line 1824
    .line 1825
    goto :goto_27

    .line 1826
    :cond_44
    move/from16 v8, v41

    .line 1827
    .line 1828
    :goto_27
    if-nez v21, :cond_45

    .line 1829
    .line 1830
    if-nez v2, :cond_45

    .line 1831
    .line 1832
    move v10, v0

    .line 1833
    goto :goto_28

    .line 1834
    :cond_45
    const/4 v10, 0x1

    .line 1835
    :goto_28
    if-nez v18, :cond_46

    .line 1836
    .line 1837
    if-nez v9, :cond_46

    .line 1838
    .line 1839
    move v11, v0

    .line 1840
    move/from16 v0, v25

    .line 1841
    .line 1842
    const/4 v3, 0x1

    .line 1843
    goto :goto_29

    .line 1844
    :cond_46
    move/from16 v0, v25

    .line 1845
    .line 1846
    const/4 v3, 0x1

    .line 1847
    const/4 v11, 0x1

    .line 1848
    :goto_29
    if-eq v3, v0, :cond_47

    .line 1849
    .line 1850
    const/4 v12, 0x0

    .line 1851
    goto :goto_2a

    .line 1852
    :cond_47
    move-object/from16 v12, v16

    .line 1853
    .line 1854
    :goto_2a
    move/from16 v9, v22

    .line 1855
    .line 1856
    invoke-direct/range {v4 .. v12}, Lopu;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;Landroid/view/MotionEvent;FFZZZLandroid/graphics/PointF;)V

    .line 1857
    .line 1858
    .line 1859
    goto :goto_2d

    .line 1860
    :cond_48
    move-object v1, v13

    .line 1861
    iget-boolean v2, v0, Lopu;->d:Z

    .line 1862
    .line 1863
    if-eqz v2, :cond_49

    .line 1864
    .line 1865
    new-instance v4, Lopu;

    .line 1866
    .line 1867
    invoke-static/range {p1 .. p1}, Landroid/view/MotionEvent;->obtainNoHistory(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;

    .line 1868
    .line 1869
    .line 1870
    move-result-object v6

    .line 1871
    invoke-static {v6, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1872
    .line 1873
    .line 1874
    iget-boolean v10, v0, Lopu;->e:Z

    .line 1875
    .line 1876
    iget-boolean v11, v0, Lopu;->f:Z

    .line 1877
    .line 1878
    const/4 v12, 0x0

    .line 1879
    const/4 v7, 0x0

    .line 1880
    const/4 v8, 0x0

    .line 1881
    const/4 v9, 0x1

    .line 1882
    invoke-direct/range {v4 .. v12}, Lopu;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;Landroid/view/MotionEvent;FFZZZLandroid/graphics/PointF;)V

    .line 1883
    .line 1884
    .line 1885
    goto :goto_2d

    .line 1886
    :cond_49
    invoke-virtual {v5}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->h()Ladba;

    .line 1887
    .line 1888
    .line 1889
    move-result-object v1

    .line 1890
    if-eqz v1, :cond_4a

    .line 1891
    .line 1892
    iget-boolean v4, v0, Lopu;->e:Z

    .line 1893
    .line 1894
    move-object v7, v5

    .line 1895
    iget-boolean v5, v0, Lopu;->f:Z

    .line 1896
    .line 1897
    iget-wide v2, v1, Ladba;->a:J

    .line 1898
    .line 1899
    move-object/from16 v1, p1

    .line 1900
    .line 1901
    move-object v0, v7

    .line 1902
    invoke-virtual/range {v0 .. v5}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->b(Landroid/view/MotionEvent;JZZ)Lopu;

    .line 1903
    .line 1904
    .line 1905
    move-result-object v0

    .line 1906
    goto :goto_2b

    .line 1907
    :cond_4a
    invoke-virtual {v5}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->u()Lopy;

    .line 1908
    .line 1909
    .line 1910
    move-result-object v0

    .line 1911
    :cond_4b
    :goto_2b
    move-object v4, v0

    .line 1912
    goto :goto_2d

    .line 1913
    :cond_4c
    move-object v2, v1

    .line 1914
    move-object v1, v13

    .line 1915
    iget-boolean v9, v0, Lopu;->d:Z

    .line 1916
    .line 1917
    if-nez v9, :cond_4d

    .line 1918
    .line 1919
    iget-object v3, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->p:Lqml;

    .line 1920
    .line 1921
    sget-object v6, Loqi;->a:Loqi;

    .line 1922
    .line 1923
    invoke-static {v4, v6}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 1924
    .line 1925
    .line 1926
    move-result-object v4

    .line 1927
    invoke-interface {v3, v4}, Lqml;->o(Lojj;)V

    .line 1928
    .line 1929
    .line 1930
    :cond_4d
    new-instance v4, Lopu;

    .line 1931
    .line 1932
    invoke-static {v2}, Landroid/view/MotionEvent;->obtainNoHistory(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;

    .line 1933
    .line 1934
    .line 1935
    move-result-object v6

    .line 1936
    invoke-static {v6, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1937
    .line 1938
    .line 1939
    iget-boolean v10, v0, Lopu;->e:Z

    .line 1940
    .line 1941
    iget-boolean v11, v0, Lopu;->f:Z

    .line 1942
    .line 1943
    const/4 v7, 0x0

    .line 1944
    invoke-virtual {v5, v2, v7, v7}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->c(Landroid/view/MotionEvent;Ljava/lang/Integer;Ljava/lang/Integer;)Lopx;

    .line 1945
    .line 1946
    .line 1947
    move-result-object v0

    .line 1948
    if-eqz v0, :cond_4e

    .line 1949
    .line 1950
    iget-object v14, v0, Lopx;->d:Landroid/graphics/PointF;

    .line 1951
    .line 1952
    move-object v12, v14

    .line 1953
    goto :goto_2c

    .line 1954
    :cond_4e
    move-object v12, v7

    .line 1955
    :goto_2c
    const/4 v7, 0x0

    .line 1956
    const/4 v8, 0x0

    .line 1957
    invoke-direct/range {v4 .. v12}, Lopu;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;Landroid/view/MotionEvent;FFZZZLandroid/graphics/PointF;)V

    .line 1958
    .line 1959
    .line 1960
    :cond_4f
    :goto_2d
    return-object v4

    .line 1961
    :pswitch_data_0
    .packed-switch 0x13
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final toString()Ljava/lang/String;
    .locals 4

    .line 1
    invoke-static {p0}, Lwcs;->bI(Ljava/lang/Object;)Lwrj;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Landroid/graphics/PointF;

    .line 6
    .line 7
    iget v2, p0, Lopu;->b:F

    .line 8
    .line 9
    iget v3, p0, Lopu;->c:F

    .line 10
    .line 11
    invoke-direct {v1, v2, v3}, Landroid/graphics/PointF;-><init>(FF)V

    .line 12
    .line 13
    .line 14
    const-string v2, "cumXY"

    .line 15
    .line 16
    invoke-virtual {v0, v2, v1}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    const-string v1, "locked"

    .line 20
    .line 21
    iget-boolean v2, p0, Lopu;->d:Z

    .line 22
    .line 23
    invoke-virtual {v0, v1, v2}, Lwrj;->h(Ljava/lang/String;Z)V

    .line 24
    .line 25
    .line 26
    const-string v1, "initialEdgeScreenPoint"

    .line 27
    .line 28
    iget-object v2, p0, Lopu;->g:Landroid/graphics/PointF;

    .line 29
    .line 30
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    const-string v1, "prevEvent"

    .line 34
    .line 35
    iget-object p0, p0, Lopu;->a:Landroid/view/MotionEvent;

    .line 36
    .line 37
    invoke-virtual {v0, v1, p0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {v0}, Lwrj;->toString()Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    return-object p0
.end method
