.class public final Loqv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loqy;


# instance fields
.field final synthetic a:Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;

.field private final b:I

.field private final c:Landroid/graphics/PointF;

.field private final d:I

.field private final e:Ljava/util/Collection;

.field private final f:J

.field private final g:I

.field private final h:Lj$/time/Duration;

.field private i:Loqw;


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;ILandroid/graphics/PointF;ILjava/util/Collection;JILj$/time/Duration;)V
    .locals 1

    .line 1
    const-string v0, "allowedDirections"

    .line 2
    .line 3
    invoke-static {p5, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "requiredMaintenanceDuration"

    .line 7
    .line 8
    invoke-static {p9, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Loqv;->a:Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;

    .line 12
    .line 13
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 14
    .line 15
    .line 16
    iput p2, p0, Loqv;->b:I

    .line 17
    .line 18
    iput-object p3, p0, Loqv;->c:Landroid/graphics/PointF;

    .line 19
    .line 20
    iput p4, p0, Loqv;->d:I

    .line 21
    .line 22
    iput-object p5, p0, Loqv;->e:Ljava/util/Collection;

    .line 23
    .line 24
    iput-wide p6, p0, Loqv;->f:J

    .line 25
    .line 26
    iput p8, p0, Loqv;->g:I

    .line 27
    .line 28
    iput-object p9, p0, Loqv;->h:Lj$/time/Duration;

    .line 29
    .line 30
    return-void
.end method

.method private final b(Landroid/view/MotionEvent;I)Landroid/graphics/PointF;
    .locals 4

    .line 1
    invoke-virtual {p1, p2}, Landroid/view/MotionEvent;->getX(I)F

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget-object v1, p0, Loqv;->c:Landroid/graphics/PointF;

    .line 6
    .line 7
    iget v2, v1, Landroid/graphics/PointF;->x:F

    .line 8
    .line 9
    sub-float/2addr v0, v2

    .line 10
    iget-object p0, p0, Loqv;->a:Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;

    .line 11
    .line 12
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 13
    .line 14
    const/high16 v3, 0x3f800000    # 1.0f

    .line 15
    .line 16
    if-eqz v2, :cond_0

    .line 17
    .line 18
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getScaleX()F

    .line 19
    .line 20
    .line 21
    move-result v2

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    move v2, v3

    .line 24
    :goto_0
    mul-float/2addr v0, v2

    .line 25
    invoke-virtual {p1, p2}, Landroid/view/MotionEvent;->getY(I)F

    .line 26
    .line 27
    .line 28
    move-result p1

    .line 29
    iget p2, v1, Landroid/graphics/PointF;->y:F

    .line 30
    .line 31
    sub-float/2addr p1, p2

    .line 32
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 33
    .line 34
    if-eqz p0, :cond_1

    .line 35
    .line 36
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getScaleY()F

    .line 37
    .line 38
    .line 39
    move-result v3

    .line 40
    :cond_1
    mul-float/2addr p1, v3

    .line 41
    new-instance p0, Landroid/graphics/PointF;

    .line 42
    .line 43
    invoke-direct {p0, v0, p1}, Landroid/graphics/PointF;-><init>(FF)V

    .line 44
    .line 45
    .line 46
    return-object p0
.end method

.method private final c(Landroid/graphics/PointF;)Z
    .locals 8

    .line 1
    sget-object v0, Loou;->aF:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const-string v1, "getValue(...)"

    .line 8
    .line 9
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    check-cast v0, Ljava/lang/Number;

    .line 13
    .line 14
    invoke-virtual {v0}, Ljava/lang/Number;->doubleValue()D

    .line 15
    .line 16
    .line 17
    move-result-wide v0

    .line 18
    const-wide/16 v2, 0x0

    .line 19
    .line 20
    cmpg-double v2, v0, v2

    .line 21
    .line 22
    const/4 v3, 0x0

    .line 23
    if-lez v2, :cond_0

    .line 24
    .line 25
    iget v2, p1, Landroid/graphics/PointF;->x:F

    .line 26
    .line 27
    float-to-double v4, v2

    .line 28
    iget p1, p1, Landroid/graphics/PointF;->y:F

    .line 29
    .line 30
    float-to-double v6, p1

    .line 31
    invoke-static {v4, v5, v6, v7}, Ljava/lang/Math;->hypot(DD)D

    .line 32
    .line 33
    .line 34
    move-result-wide v4

    .line 35
    double-to-float p1, v4

    .line 36
    iget-object p0, p0, Loqv;->a:Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;

    .line 37
    .line 38
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->o:Landroid/content/Context;

    .line 39
    .line 40
    const-string v2, "access$getContext$p$s642136160(...)"

    .line 41
    .line 42
    invoke-static {p0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    float-to-double v4, p1

    .line 46
    invoke-static {v4, v5, p0}, Loqe;->c(DLandroid/content/Context;)D

    .line 47
    .line 48
    .line 49
    move-result-wide p0

    .line 50
    cmpl-double p0, p0, v0

    .line 51
    .line 52
    if-ltz p0, :cond_0

    .line 53
    .line 54
    const/4 v3, 0x1

    .line 55
    :cond_0
    return v3
.end method

.method private static final d(Landroid/graphics/PointF;)Loqw;
    .locals 3

    .line 1
    sget-object v0, Loqw;->a:Loqw;

    .line 2
    .line 3
    iget v0, p0, Landroid/graphics/PointF;->x:F

    .line 4
    .line 5
    iget p0, p0, Landroid/graphics/PointF;->y:F

    .line 6
    .line 7
    invoke-static {v0}, Ljava/lang/Math;->abs(F)F

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    invoke-static {p0}, Ljava/lang/Math;->abs(F)F

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    cmpl-float v1, v1, v2

    .line 16
    .line 17
    const/4 v2, 0x0

    .line 18
    if-lez v1, :cond_1

    .line 19
    .line 20
    cmpl-float p0, v0, v2

    .line 21
    .line 22
    if-lez p0, :cond_0

    .line 23
    .line 24
    sget-object p0, Loqw;->b:Loqw;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    sget-object p0, Loqw;->a:Loqw;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_1
    cmpl-float p0, p0, v2

    .line 31
    .line 32
    if-lez p0, :cond_2

    .line 33
    .line 34
    sget-object p0, Loqw;->d:Loqw;

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_2
    sget-object p0, Loqw;->c:Loqw;

    .line 38
    .line 39
    :goto_0
    return-object p0
.end method

.method private static final e(Landroid/graphics/PointF;)Z
    .locals 6

    .line 1
    iget v0, p0, Landroid/graphics/PointF;->x:F

    .line 2
    .line 3
    invoke-static {v0}, Ljava/lang/Math;->abs(F)F

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget p0, p0, Landroid/graphics/PointF;->y:F

    .line 8
    .line 9
    invoke-static {p0}, Ljava/lang/Math;->abs(F)F

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    const/4 v1, 0x0

    .line 14
    cmpg-float v2, v0, v1

    .line 15
    .line 16
    const/4 v3, 0x0

    .line 17
    if-gtz v2, :cond_0

    .line 18
    .line 19
    cmpg-float v1, p0, v1

    .line 20
    .line 21
    if-lez v1, :cond_1

    .line 22
    .line 23
    :cond_0
    invoke-static {v0, p0}, Ljava/lang/Math;->min(FF)F

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    float-to-double v1, v1

    .line 28
    invoke-static {v0, p0}, Ljava/lang/Math;->max(FF)F

    .line 29
    .line 30
    .line 31
    move-result p0

    .line 32
    float-to-double v4, p0

    .line 33
    invoke-static {v1, v2, v4, v5}, Ljava/lang/Math;->atan2(DD)D

    .line 34
    .line 35
    .line 36
    move-result-wide v0

    .line 37
    invoke-static {v0, v1}, Ljava/lang/Math;->toDegrees(D)D

    .line 38
    .line 39
    .line 40
    move-result-wide v0

    .line 41
    sget-object p0, Loou;->W:Lomh;

    .line 42
    .line 43
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    check-cast p0, Ljava/lang/Number;

    .line 48
    .line 49
    invoke-virtual {p0}, Ljava/lang/Number;->doubleValue()D

    .line 50
    .line 51
    .line 52
    move-result-wide v4

    .line 53
    cmpg-double p0, v0, v4

    .line 54
    .line 55
    if-gtz p0, :cond_1

    .line 56
    .line 57
    const/4 v3, 0x1

    .line 58
    :cond_1
    return v3
.end method


# virtual methods
.method public final a(Landroid/view/MotionEvent;)Loqy;
    .locals 14

    .line 1
    const-string v0, "event"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_9

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    const/4 v2, 0x1

    .line 14
    if-eq v0, v2, :cond_7

    .line 15
    .line 16
    const/4 v3, 0x3

    .line 17
    if-eq v0, v3, :cond_8

    .line 18
    .line 19
    const/4 v4, 0x5

    .line 20
    if-eq v0, v4, :cond_8

    .line 21
    .line 22
    const/4 v4, 0x6

    .line 23
    if-eq v0, v4, :cond_8

    .line 24
    .line 25
    iget v0, p0, Loqv;->b:I

    .line 26
    .line 27
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->findPointerIndex(I)I

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    if-ltz v0, :cond_a

    .line 32
    .line 33
    iget-object v4, p0, Loqv;->a:Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;

    .line 34
    .line 35
    iget-object v5, v4, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->c:Landroid/view/VelocityTracker;

    .line 36
    .line 37
    if-eqz v5, :cond_0

    .line 38
    .line 39
    invoke-virtual {v5, p1}, Landroid/view/VelocityTracker;->addMovement(Landroid/view/MotionEvent;)V

    .line 40
    .line 41
    .line 42
    :cond_0
    invoke-direct {p0, p1, v0}, Loqv;->b(Landroid/view/MotionEvent;I)Landroid/graphics/PointF;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    invoke-static {v0}, Loqv;->d(Landroid/graphics/PointF;)Loqw;

    .line 47
    .line 48
    .line 49
    move-result-object v5

    .line 50
    iget-object v6, p0, Loqv;->e:Ljava/util/Collection;

    .line 51
    .line 52
    invoke-interface {v6, v5}, Ljava/util/Collection;->contains(Ljava/lang/Object;)Z

    .line 53
    .line 54
    .line 55
    move-result v6

    .line 56
    if-eqz v6, :cond_a

    .line 57
    .line 58
    sget-object v6, Loou;->ag:Lomh;

    .line 59
    .line 60
    invoke-interface {v6}, Lomh;->g()Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object v6

    .line 64
    const-string v7, "getValue(...)"

    .line 65
    .line 66
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    check-cast v6, Ljava/lang/Number;

    .line 70
    .line 71
    invoke-virtual {v6}, Ljava/lang/Number;->doubleValue()D

    .line 72
    .line 73
    .line 74
    move-result-wide v6

    .line 75
    const-wide/16 v8, 0x0

    .line 76
    .line 77
    cmpg-double v10, v6, v8

    .line 78
    .line 79
    if-lez v10, :cond_1

    .line 80
    .line 81
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 82
    .line 83
    .line 84
    move-result-wide v10

    .line 85
    iget-wide v12, p0, Loqv;->f:J

    .line 86
    .line 87
    sub-long/2addr v10, v12

    .line 88
    long-to-double v10, v10

    .line 89
    const-wide v12, 0x408f400000000000L    # 1000.0

    .line 90
    .line 91
    .line 92
    .line 93
    .line 94
    div-double/2addr v10, v12

    .line 95
    cmpg-double v8, v10, v8

    .line 96
    .line 97
    if-lez v8, :cond_1

    .line 98
    .line 99
    iget v8, v0, Landroid/graphics/PointF;->x:F

    .line 100
    .line 101
    float-to-double v8, v8

    .line 102
    iget v12, v0, Landroid/graphics/PointF;->y:F

    .line 103
    .line 104
    float-to-double v12, v12

    .line 105
    invoke-static {v8, v9, v12, v13}, Ljava/lang/Math;->hypot(DD)D

    .line 106
    .line 107
    .line 108
    move-result-wide v8

    .line 109
    double-to-float v8, v8

    .line 110
    iget-object v9, v4, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->o:Landroid/content/Context;

    .line 111
    .line 112
    const-string v12, "access$getContext$p$s642136160(...)"

    .line 113
    .line 114
    invoke-static {v9, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    float-to-double v12, v8

    .line 118
    invoke-static {v12, v13, v9}, Loqe;->c(DLandroid/content/Context;)D

    .line 119
    .line 120
    .line 121
    move-result-wide v8

    .line 122
    div-double/2addr v8, v10

    .line 123
    cmpl-double v6, v8, v6

    .line 124
    .line 125
    if-ltz v6, :cond_a

    .line 126
    .line 127
    :cond_1
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 128
    .line 129
    .line 130
    move-result-wide v6

    .line 131
    iget-wide v8, p0, Loqv;->f:J

    .line 132
    .line 133
    sub-long/2addr v6, v8

    .line 134
    iget-object p1, p0, Loqv;->h:Lj$/time/Duration;

    .line 135
    .line 136
    invoke-static {v6, v7}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 137
    .line 138
    .line 139
    move-result-object v6

    .line 140
    invoke-virtual {v6, p1}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 141
    .line 142
    .line 143
    move-result p1

    .line 144
    if-gez p1, :cond_3

    .line 145
    .line 146
    iget-object p1, p0, Loqv;->i:Loqw;

    .line 147
    .line 148
    if-nez p1, :cond_a

    .line 149
    .line 150
    sget-object p1, Loou;->aE:Lomh;

    .line 151
    .line 152
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 153
    .line 154
    .line 155
    move-result-object p1

    .line 156
    check-cast p1, Ljava/lang/Boolean;

    .line 157
    .line 158
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 159
    .line 160
    .line 161
    move-result p1

    .line 162
    if-eqz p1, :cond_a

    .line 163
    .line 164
    iget p1, p0, Loqv;->d:I

    .line 165
    .line 166
    sget-object v1, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->a:Ljava/util/Set;

    .line 167
    .line 168
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 169
    .line 170
    .line 171
    move-result-object p1

    .line 172
    invoke-interface {v1, p1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 173
    .line 174
    .line 175
    move-result p1

    .line 176
    if-eqz p1, :cond_a

    .line 177
    .line 178
    sget-object p1, Loou;->b:Lomh;

    .line 179
    .line 180
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 181
    .line 182
    .line 183
    move-result-object p1

    .line 184
    check-cast p1, Ljava/lang/Boolean;

    .line 185
    .line 186
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 187
    .line 188
    .line 189
    move-result p1

    .line 190
    if-eqz p1, :cond_2

    .line 191
    .line 192
    iget p1, p0, Loqv;->g:I

    .line 193
    .line 194
    if-nez p1, :cond_a

    .line 195
    .line 196
    :cond_2
    invoke-direct {p0, v0}, Loqv;->c(Landroid/graphics/PointF;)Z

    .line 197
    .line 198
    .line 199
    move-result p1

    .line 200
    if-eqz p1, :cond_a

    .line 201
    .line 202
    invoke-static {v0}, Loqv;->e(Landroid/graphics/PointF;)Z

    .line 203
    .line 204
    .line 205
    move-result p1

    .line 206
    if-eqz p1, :cond_a

    .line 207
    .line 208
    iput-object v5, p0, Loqv;->i:Loqw;

    .line 209
    .line 210
    iget-object p1, v4, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->p:Lqml;

    .line 211
    .line 212
    invoke-interface {p1}, Lqml;->n()V

    .line 213
    .line 214
    .line 215
    return-object p0

    .line 216
    :cond_3
    iget p1, v0, Landroid/graphics/PointF;->x:F

    .line 217
    .line 218
    float-to-double v6, p1

    .line 219
    iget p1, v0, Landroid/graphics/PointF;->y:F

    .line 220
    .line 221
    float-to-double v8, p1

    .line 222
    invoke-static {v6, v7, v8, v9}, Ljava/lang/Math;->hypot(DD)D

    .line 223
    .line 224
    .line 225
    move-result-wide v6

    .line 226
    double-to-float p1, v6

    .line 227
    const/4 v6, 0x0

    .line 228
    cmpg-float v7, p1, v6

    .line 229
    .line 230
    if-lez v7, :cond_4

    .line 231
    .line 232
    iget-object v7, v4, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->c:Landroid/view/VelocityTracker;

    .line 233
    .line 234
    if-eqz v7, :cond_4

    .line 235
    .line 236
    const/16 v8, 0x3e8

    .line 237
    .line 238
    invoke-virtual {v7, v8}, Landroid/view/VelocityTracker;->computeCurrentVelocity(I)V

    .line 239
    .line 240
    .line 241
    invoke-virtual {v7}, Landroid/view/VelocityTracker;->getXVelocity()F

    .line 242
    .line 243
    .line 244
    move-result v8

    .line 245
    float-to-double v9, v8

    .line 246
    invoke-virtual {v7}, Landroid/view/VelocityTracker;->getYVelocity()F

    .line 247
    .line 248
    .line 249
    move-result v7

    .line 250
    float-to-double v11, v7

    .line 251
    invoke-static {v9, v10, v11, v12}, Ljava/lang/Math;->hypot(DD)D

    .line 252
    .line 253
    .line 254
    move-result-wide v9

    .line 255
    double-to-float v9, v9

    .line 256
    cmpg-float v6, v9, v6

    .line 257
    .line 258
    if-lez v6, :cond_4

    .line 259
    .line 260
    iget v6, v0, Landroid/graphics/PointF;->x:F

    .line 261
    .line 262
    mul-float/2addr v6, v8

    .line 263
    iget v0, v0, Landroid/graphics/PointF;->y:F

    .line 264
    .line 265
    mul-float/2addr v0, v7

    .line 266
    mul-float/2addr p1, v9

    .line 267
    add-float/2addr v6, v0

    .line 268
    div-float/2addr v6, p1

    .line 269
    const/high16 p1, -0x40800000    # -1.0f

    .line 270
    .line 271
    const/high16 v0, 0x3f800000    # 1.0f

    .line 272
    .line 273
    invoke-static {v6, p1, v0}, Lacyo;->q(FFF)F

    .line 274
    .line 275
    .line 276
    move-result p1

    .line 277
    float-to-double v6, p1

    .line 278
    invoke-static {v6, v7}, Ljava/lang/Math;->acos(D)D

    .line 279
    .line 280
    .line 281
    move-result-wide v6

    .line 282
    invoke-static {v6, v7}, Ljava/lang/Math;->toDegrees(D)D

    .line 283
    .line 284
    .line 285
    move-result-wide v6

    .line 286
    sget-object p1, Loou;->ad:Lomh;

    .line 287
    .line 288
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 289
    .line 290
    .line 291
    move-result-object p1

    .line 292
    check-cast p1, Ljava/lang/Number;

    .line 293
    .line 294
    invoke-virtual {p1}, Ljava/lang/Number;->doubleValue()D

    .line 295
    .line 296
    .line 297
    move-result-wide v8

    .line 298
    cmpg-double p1, v6, v8

    .line 299
    .line 300
    if-gtz p1, :cond_a

    .line 301
    .line 302
    :cond_4
    iget p0, p0, Loqv;->d:I

    .line 303
    .line 304
    const/16 p1, 0x3e

    .line 305
    .line 306
    if-eq p0, p1, :cond_6

    .line 307
    .line 308
    const/16 p1, 0x43

    .line 309
    .line 310
    if-eq p0, p1, :cond_5

    .line 311
    .line 312
    packed-switch p0, :pswitch_data_0

    .line 313
    .line 314
    .line 315
    sget-object p0, Lxqv;->a:Lxqv;

    .line 316
    .line 317
    goto :goto_0

    .line 318
    :pswitch_0
    sget-object p0, Lxqv;->d:Lxqv;

    .line 319
    .line 320
    goto :goto_0

    .line 321
    :cond_5
    sget-object p0, Lxqv;->g:Lxqv;

    .line 322
    .line 323
    goto :goto_0

    .line 324
    :cond_6
    sget-object p0, Lxqv;->c:Lxqv;

    .line 325
    .line 326
    :goto_0
    new-array p1, v3, [Lactk;

    .line 327
    .line 328
    sget-object v0, Lojw;->c:Lojw;

    .line 329
    .line 330
    new-instance v3, Lactk;

    .line 331
    .line 332
    const-string v6, "activation_source"

    .line 333
    .line 334
    invoke-direct {v3, v6, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 335
    .line 336
    .line 337
    const/4 v0, 0x0

    .line 338
    aput-object v3, p1, v0

    .line 339
    .line 340
    new-instance v0, Lactk;

    .line 341
    .line 342
    const-string v3, "free_cursor_activation_source"

    .line 343
    .line 344
    invoke-direct {v0, v3, p0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 345
    .line 346
    .line 347
    aput-object v0, p1, v2

    .line 348
    .line 349
    iget-object p0, v5, Loqw;->g:Lxqw;

    .line 350
    .line 351
    new-instance v0, Lactk;

    .line 352
    .line 353
    const-string v2, "free_cursor_activation_swipe_direction"

    .line 354
    .line 355
    invoke-direct {v0, v2, p0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 356
    .line 357
    .line 358
    const/4 p0, 0x2

    .line 359
    aput-object v0, p1, p0

    .line 360
    .line 361
    invoke-static {p1}, Lzws;->aa([Lactk;)Ljava/util/Map;

    .line 362
    .line 363
    .line 364
    move-result-object p0

    .line 365
    iget-object p1, v4, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->p:Lqml;

    .line 366
    .line 367
    new-instance v0, Lqey;

    .line 368
    .line 369
    new-instance v2, Lqgf;

    .line 370
    .line 371
    sget-object v3, Lopj;->a:Lqge;

    .line 372
    .line 373
    invoke-direct {v2, v3, p0}, Lqgf;-><init>(Lqge;Ljava/lang/Object;)V

    .line 374
    .line 375
    .line 376
    const p0, 0x7fffffff

    .line 377
    .line 378
    .line 379
    const/16 v3, -0x2778

    .line 380
    .line 381
    invoke-direct {v0, v3, v1, v2, p0}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 382
    .line 383
    .line 384
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 385
    .line 386
    .line 387
    move-result-object p0

    .line 388
    invoke-interface {p1, p0}, Lqml;->o(Lojj;)V

    .line 389
    .line 390
    .line 391
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->b()V

    .line 392
    .line 393
    .line 394
    new-instance p0, Loqx;

    .line 395
    .line 396
    invoke-direct {p0, v4}, Loqx;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;)V

    .line 397
    .line 398
    .line 399
    goto :goto_1

    .line 400
    :cond_7
    sget-object v0, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->a:Ljava/util/Set;

    .line 401
    .line 402
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 403
    .line 404
    .line 405
    move-result v0

    .line 406
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 407
    .line 408
    .line 409
    move-result v0

    .line 410
    iget v2, p0, Loqv;->b:I

    .line 411
    .line 412
    if-ne v0, v2, :cond_8

    .line 413
    .line 414
    iget-object v0, p0, Loqv;->i:Loqw;

    .line 415
    .line 416
    if-eqz v0, :cond_8

    .line 417
    .line 418
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 419
    .line 420
    .line 421
    move-result-wide v3

    .line 422
    iget-wide v5, p0, Loqv;->f:J

    .line 423
    .line 424
    sub-long/2addr v3, v5

    .line 425
    iget-object v5, p0, Loqv;->h:Lj$/time/Duration;

    .line 426
    .line 427
    invoke-static {v3, v4}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 428
    .line 429
    .line 430
    move-result-object v3

    .line 431
    invoke-virtual {v3, v5}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 432
    .line 433
    .line 434
    move-result v3

    .line 435
    if-gez v3, :cond_8

    .line 436
    .line 437
    invoke-virtual {p1, v2}, Landroid/view/MotionEvent;->findPointerIndex(I)I

    .line 438
    .line 439
    .line 440
    move-result v2

    .line 441
    if-ltz v2, :cond_8

    .line 442
    .line 443
    invoke-direct {p0, p1, v2}, Loqv;->b(Landroid/view/MotionEvent;I)Landroid/graphics/PointF;

    .line 444
    .line 445
    .line 446
    move-result-object v2

    .line 447
    invoke-static {v2}, Loqv;->d(Landroid/graphics/PointF;)Loqw;

    .line 448
    .line 449
    .line 450
    move-result-object v3

    .line 451
    if-ne v3, v0, :cond_8

    .line 452
    .line 453
    iget-object v0, p0, Loqv;->e:Ljava/util/Collection;

    .line 454
    .line 455
    invoke-interface {v0, v3}, Ljava/util/Collection;->contains(Ljava/lang/Object;)Z

    .line 456
    .line 457
    .line 458
    move-result v0

    .line 459
    if-eqz v0, :cond_8

    .line 460
    .line 461
    invoke-direct {p0, v2}, Loqv;->c(Landroid/graphics/PointF;)Z

    .line 462
    .line 463
    .line 464
    move-result v0

    .line 465
    if-eqz v0, :cond_8

    .line 466
    .line 467
    invoke-static {v2}, Loqv;->e(Landroid/graphics/PointF;)Z

    .line 468
    .line 469
    .line 470
    move-result v0

    .line 471
    if-eqz v0, :cond_8

    .line 472
    .line 473
    iget v0, v3, Loqw;->h:I

    .line 474
    .line 475
    invoke-static {v0, v1}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 476
    .line 477
    .line 478
    move-result-object v0

    .line 479
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 480
    .line 481
    .line 482
    move-result-wide v1

    .line 483
    iput-wide v1, v0, Lojj;->j:J

    .line 484
    .line 485
    iget-object p1, p0, Loqv;->a:Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;

    .line 486
    .line 487
    iget-object v1, p1, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->p:Lqml;

    .line 488
    .line 489
    invoke-interface {v1, v0}, Lqml;->o(Lojj;)V

    .line 490
    .line 491
    .line 492
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 493
    .line 494
    .line 495
    move-result-object v0

    .line 496
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 497
    .line 498
    const/16 v1, 0x9

    .line 499
    .line 500
    invoke-interface {v0, p1, v1}, Lpxm;->e(Landroid/view/View;I)V

    .line 501
    .line 502
    .line 503
    :cond_8
    iget-object p0, p0, Loqv;->a:Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;

    .line 504
    .line 505
    new-instance p1, Loqx;

    .line 506
    .line 507
    invoke-direct {p1, p0}, Loqx;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;)V

    .line 508
    .line 509
    .line 510
    move-object p0, p1

    .line 511
    goto :goto_1

    .line 512
    :cond_9
    iget-object p0, p0, Loqv;->a:Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;

    .line 513
    .line 514
    new-instance v0, Loqx;

    .line 515
    .line 516
    invoke-direct {v0, p0}, Loqx;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;)V

    .line 517
    .line 518
    .line 519
    invoke-interface {v0, p1}, Loqy;->a(Landroid/view/MotionEvent;)Loqy;

    .line 520
    .line 521
    .line 522
    move-result-object p0

    .line 523
    :cond_a
    :goto_1
    return-object p0

    .line 524
    nop

    .line 525
    :pswitch_data_0
    .packed-switch 0x13
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch
.end method
