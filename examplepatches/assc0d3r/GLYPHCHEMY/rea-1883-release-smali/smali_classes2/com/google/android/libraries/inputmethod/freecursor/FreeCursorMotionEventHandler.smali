.class public final Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;
.super Lcom/google/android/libraries/inputmethod/motioneventhandler/AbstractMotionEventHandler;
.source "PG"


# static fields
.field public static final a:J

.field public static final m:Lotv;


# instance fields
.field public final b:Ladci;

.field public c:Landroid/view/inputmethod/EditorInfo;

.field public d:Lopy;

.field public e:Ladds;

.field public f:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

.field public g:Ladds;

.field public h:Z

.field public i:Ladds;

.field public j:Ladba;

.field public k:Ladds;

.field public l:Landroid/view/VelocityTracker;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Lotv;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->m:Lotv;

    .line 7
    .line 8
    sget v0, Ladba;->b:I

    .line 9
    .line 10
    sget-object v0, Loou;->K:Lomh;

    .line 11
    .line 12
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    const-string v1, "getValue(...)"

    .line 17
    .line 18
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    check-cast v0, Ljava/lang/Number;

    .line 22
    .line 23
    invoke-virtual {v0}, Ljava/lang/Number;->doubleValue()D

    .line 24
    .line 25
    .line 26
    move-result-wide v0

    .line 27
    sget-object v2, Ladbc;->c:Ladbc;

    .line 28
    .line 29
    invoke-static {v0, v1, v2}, Lacyo;->L(DLadbc;)J

    .line 30
    .line 31
    .line 32
    move-result-wide v0

    .line 33
    sput-wide v0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->a:J

    .line 34
    .line 35
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqml;)V
    .locals 3

    .line 1
    const-string v0, "context"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v1, "delegate"

    .line 7
    .line 8
    invoke-static {p2, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-class v2, Lnyy;

    .line 12
    .line 13
    invoke-static {p1, v2}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    check-cast v2, Lnyy;

    .line 18
    .line 19
    invoke-interface {v2}, Lnyy;->bc()Ladci;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    invoke-static {p2, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    const-string v0, "mainScope"

    .line 30
    .line 31
    invoke-static {v2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    invoke-direct {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/motioneventhandler/AbstractMotionEventHandler;-><init>(Landroid/content/Context;Lqml;)V

    .line 35
    .line 36
    .line 37
    iput-object v2, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->b:Ladci;

    .line 38
    .line 39
    new-instance p1, Lopz;

    .line 40
    .line 41
    const/4 p2, 0x1

    .line 42
    invoke-direct {p1, p0, p2}, Lopz;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;I)V

    .line 43
    .line 44
    .line 45
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->d:Lopy;

    .line 46
    .line 47
    return-void
.end method

.method private final v()V
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->e:Ladds;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-interface {v0, v1}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 7
    .line 8
    .line 9
    :cond_0
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->e:Ladds;

    .line 10
    .line 11
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->g:Ladds;

    .line 12
    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    invoke-interface {v0, v1}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 16
    .line 17
    .line 18
    :cond_1
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->g:Ladds;

    .line 19
    .line 20
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->i:Ladds;

    .line 21
    .line 22
    if-eqz v0, :cond_2

    .line 23
    .line 24
    invoke-interface {v0, v1}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 25
    .line 26
    .line 27
    :cond_2
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->i:Ladds;

    .line 28
    .line 29
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->m()V

    .line 30
    .line 31
    .line 32
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->l:Landroid/view/VelocityTracker;

    .line 33
    .line 34
    if-eqz v0, :cond_3

    .line 35
    .line 36
    invoke-virtual {v0}, Landroid/view/VelocityTracker;->recycle()V

    .line 37
    .line 38
    .line 39
    :cond_3
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->l:Landroid/view/VelocityTracker;

    .line 40
    .line 41
    return-void
.end method

.method private static final w(I)Ladba;
    .locals 4

    .line 1
    const/16 v0, 0x13

    .line 2
    .line 3
    if-eq p0, v0, :cond_0

    .line 4
    .line 5
    const/16 v0, 0x14

    .line 6
    .line 7
    if-eq p0, v0, :cond_0

    .line 8
    .line 9
    sget-object p0, Loou;->x:Lomh;

    .line 10
    .line 11
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Ljava/lang/Long;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    sget-object p0, Loou;->w:Lomh;

    .line 19
    .line 20
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    check-cast p0, Ljava/lang/Long;

    .line 25
    .line 26
    :goto_0
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {p0}, Ljava/lang/Number;->longValue()J

    .line 30
    .line 31
    .line 32
    move-result-wide v0

    .line 33
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    invoke-virtual {p0}, Ljava/lang/Number;->longValue()J

    .line 38
    .line 39
    .line 40
    move-result-wide v0

    .line 41
    const-wide/16 v2, 0x0

    .line 42
    .line 43
    cmp-long v0, v0, v2

    .line 44
    .line 45
    const/4 v1, 0x0

    .line 46
    if-gtz v0, :cond_1

    .line 47
    .line 48
    move-object p0, v1

    .line 49
    :cond_1
    if-eqz p0, :cond_2

    .line 50
    .line 51
    sget v0, Ladba;->b:I

    .line 52
    .line 53
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 54
    .line 55
    .line 56
    move-result-wide v0

    .line 57
    sget-object p0, Ladbc;->c:Ladbc;

    .line 58
    .line 59
    invoke-static {v0, v1, p0}, Lacyo;->N(JLadbc;)J

    .line 60
    .line 61
    .line 62
    move-result-wide v0

    .line 63
    new-instance p0, Ladba;

    .line 64
    .line 65
    invoke-direct {p0, v0, v1}, Ladba;-><init>(J)V

    .line 66
    .line 67
    .line 68
    move-object v1, p0

    .line 69
    :cond_2
    return-object v1
.end method


# virtual methods
.method public final b(Landroid/view/MotionEvent;JZZ)Lopu;
    .locals 9

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->h:Z

    .line 3
    .line 4
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->l()V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->l:Landroid/view/VelocityTracker;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {v0}, Landroid/view/VelocityTracker;->clear()V

    .line 12
    .line 13
    .line 14
    :cond_0
    invoke-virtual {p0, p2, p3}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->s(J)V

    .line 15
    .line 16
    .line 17
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->p:Lqml;

    .line 18
    .line 19
    const/16 p3, -0x27e7

    .line 20
    .line 21
    sget-object v0, Loqg;->a:Loqg;

    .line 22
    .line 23
    invoke-static {p3, v0}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 24
    .line 25
    .line 26
    move-result-object p3

    .line 27
    invoke-interface {p2, p3}, Lqml;->o(Lojj;)V

    .line 28
    .line 29
    .line 30
    new-instance v0, Lopu;

    .line 31
    .line 32
    invoke-static {p1}, Landroid/view/MotionEvent;->obtainNoHistory(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    const-string p1, "obtainNoHistory(...)"

    .line 37
    .line 38
    invoke-static {v2, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    const/4 v5, 0x0

    .line 42
    const/4 v8, 0x0

    .line 43
    const/4 v3, 0x0

    .line 44
    const/4 v4, 0x0

    .line 45
    move-object v1, p0

    .line 46
    move v6, p4

    .line 47
    move v7, p5

    .line 48
    invoke-direct/range {v0 .. v8}, Lopu;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;Landroid/view/MotionEvent;FFZZZLandroid/graphics/PointF;)V

    .line 49
    .line 50
    .line 51
    return-object v0
.end method

.method public final c(Landroid/view/MotionEvent;Ljava/lang/Integer;Ljava/lang/Integer;)Lopx;
    .locals 22

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->f:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 6
    .line 7
    if-eqz v2, :cond_d

    .line 8
    .line 9
    const/4 v3, 0x2

    .line 10
    new-array v4, v3, [I

    .line 11
    .line 12
    invoke-virtual {v2, v4}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getLocationOnScreen([I)V

    .line 13
    .line 14
    .line 15
    const/4 v5, 0x0

    .line 16
    aget v6, v4, v5

    .line 17
    .line 18
    const/4 v7, 0x1

    .line 19
    aget v4, v4, v7

    .line 20
    .line 21
    sget-object v8, Loou;->v:Lomh;

    .line 22
    .line 23
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v8

    .line 27
    const-string v9, "getValue(...)"

    .line 28
    .line 29
    invoke-static {v8, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    check-cast v8, Ljava/lang/Number;

    .line 33
    .line 34
    invoke-virtual {v8}, Ljava/lang/Number;->doubleValue()D

    .line 35
    .line 36
    .line 37
    move-result-wide v10

    .line 38
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->o:Landroid/content/Context;

    .line 39
    .line 40
    const-string v8, "context"

    .line 41
    .line 42
    invoke-static {v0, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    invoke-static {v10, v11, v0}, Loqe;->b(DLandroid/content/Context;)D

    .line 46
    .line 47
    .line 48
    move-result-wide v10

    .line 49
    const/16 v8, 0x15

    .line 50
    .line 51
    invoke-static {v8}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->w(I)Ladba;

    .line 52
    .line 53
    .line 54
    move-result-object v8

    .line 55
    const/16 v12, 0x13

    .line 56
    .line 57
    invoke-static {v12}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->w(I)Ladba;

    .line 58
    .line 59
    .line 60
    move-result-object v12

    .line 61
    sget-object v13, Loqq;->a:Loqq;

    .line 62
    .line 63
    sget-object v13, Loou;->aG:Lomh;

    .line 64
    .line 65
    invoke-interface {v13}, Lomh;->g()Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v13

    .line 69
    invoke-static {v13, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    check-cast v13, Ljava/lang/Number;

    .line 73
    .line 74
    invoke-virtual {v13}, Ljava/lang/Number;->longValue()J

    .line 75
    .line 76
    .line 77
    move-result-wide v13

    .line 78
    invoke-static {v13, v14}, Lpjh;->E(J)Loqq;

    .line 79
    .line 80
    .line 81
    move-result-object v9

    .line 82
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getPointerCount()I

    .line 83
    .line 84
    .line 85
    move-result v13

    .line 86
    :goto_0
    if-ge v5, v13, :cond_d

    .line 87
    .line 88
    invoke-virtual {v1, v5}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 89
    .line 90
    .line 91
    move-result v14

    .line 92
    if-eqz p2, :cond_0

    .line 93
    .line 94
    invoke-virtual/range {p2 .. p2}, Ljava/lang/Integer;->intValue()I

    .line 95
    .line 96
    .line 97
    move-result v15

    .line 98
    if-eq v14, v15, :cond_a

    .line 99
    .line 100
    :cond_0
    if-eqz p3, :cond_1

    .line 101
    .line 102
    invoke-virtual/range {p3 .. p3}, Ljava/lang/Integer;->intValue()I

    .line 103
    .line 104
    .line 105
    move-result v15

    .line 106
    if-ne v14, v15, :cond_a

    .line 107
    .line 108
    :cond_1
    int-to-float v15, v6

    .line 109
    invoke-virtual {v1, v5}, Landroid/view/MotionEvent;->getX(I)F

    .line 110
    .line 111
    .line 112
    move-result v16

    .line 113
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getScaleX()F

    .line 114
    .line 115
    .line 116
    move-result v17

    .line 117
    mul-float v16, v16, v17

    .line 118
    .line 119
    int-to-float v3, v4

    .line 120
    invoke-virtual {v1, v5}, Landroid/view/MotionEvent;->getY(I)F

    .line 121
    .line 122
    .line 123
    move-result v18

    .line 124
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getScaleY()F

    .line 125
    .line 126
    .line 127
    move-result v19

    .line 128
    mul-float v18, v18, v19

    .line 129
    .line 130
    add-float v15, v15, v16

    .line 131
    .line 132
    add-float v7, v3, v18

    .line 133
    .line 134
    move-object/from16 v18, v0

    .line 135
    .line 136
    if-eqz v8, :cond_4

    .line 137
    .line 138
    float-to-double v0, v15

    .line 139
    cmpg-double v0, v0, v10

    .line 140
    .line 141
    if-gez v0, :cond_2

    .line 142
    .line 143
    iget-wide v0, v8, Ladba;->a:J

    .line 144
    .line 145
    move/from16 v16, v14

    .line 146
    .line 147
    new-instance v14, Lopx;

    .line 148
    .line 149
    new-instance v2, Landroid/graphics/PointF;

    .line 150
    .line 151
    invoke-direct {v2, v15, v7}, Landroid/graphics/PointF;-><init>(FF)V

    .line 152
    .line 153
    .line 154
    const/16 v20, 0x0

    .line 155
    .line 156
    const/16 v15, 0x15

    .line 157
    .line 158
    move-wide/from16 v17, v0

    .line 159
    .line 160
    move-object/from16 v19, v2

    .line 161
    .line 162
    invoke-direct/range {v14 .. v20}, Lopx;-><init>(IIJLandroid/graphics/PointF;Z)V

    .line 163
    .line 164
    .line 165
    return-object v14

    .line 166
    :cond_2
    move v0, v14

    .line 167
    invoke-virtual/range {v18 .. v18}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 168
    .line 169
    .line 170
    move-result-object v1

    .line 171
    invoke-virtual {v1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 172
    .line 173
    .line 174
    move-result-object v1

    .line 175
    iget v1, v1, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 176
    .line 177
    int-to-float v1, v1

    .line 178
    sub-float/2addr v1, v15

    .line 179
    move/from16 p0, v0

    .line 180
    .line 181
    float-to-double v0, v1

    .line 182
    cmpg-double v0, v0, v10

    .line 183
    .line 184
    if-gez v0, :cond_3

    .line 185
    .line 186
    new-instance v14, Lopx;

    .line 187
    .line 188
    new-instance v0, Landroid/graphics/PointF;

    .line 189
    .line 190
    invoke-direct {v0, v15, v7}, Landroid/graphics/PointF;-><init>(FF)V

    .line 191
    .line 192
    .line 193
    iget-wide v1, v8, Ladba;->a:J

    .line 194
    .line 195
    const/16 v20, 0x0

    .line 196
    .line 197
    const/16 v15, 0x16

    .line 198
    .line 199
    move/from16 v16, p0

    .line 200
    .line 201
    move-object/from16 v19, v0

    .line 202
    .line 203
    move-wide/from16 v17, v1

    .line 204
    .line 205
    invoke-direct/range {v14 .. v20}, Lopx;-><init>(IIJLandroid/graphics/PointF;Z)V

    .line 206
    .line 207
    .line 208
    return-object v14

    .line 209
    :cond_3
    move/from16 v0, p0

    .line 210
    .line 211
    goto :goto_1

    .line 212
    :cond_4
    move v0, v14

    .line 213
    :goto_1
    if-eqz v12, :cond_b

    .line 214
    .line 215
    invoke-virtual {v9}, Loqq;->ordinal()I

    .line 216
    .line 217
    .line 218
    move-result v1

    .line 219
    if-eqz v1, :cond_8

    .line 220
    .line 221
    const/4 v14, 0x1

    .line 222
    if-eq v1, v14, :cond_7

    .line 223
    .line 224
    const/4 v14, 0x2

    .line 225
    if-ne v1, v14, :cond_6

    .line 226
    .line 227
    move/from16 p0, v15

    .line 228
    .line 229
    float-to-double v14, v7

    .line 230
    cmpg-double v1, v14, v10

    .line 231
    .line 232
    if-gez v1, :cond_5

    .line 233
    .line 234
    iget-wide v1, v12, Ladba;->a:J

    .line 235
    .line 236
    new-instance v14, Lopx;

    .line 237
    .line 238
    new-instance v3, Landroid/graphics/PointF;

    .line 239
    .line 240
    move/from16 v4, p0

    .line 241
    .line 242
    invoke-direct {v3, v4, v7}, Landroid/graphics/PointF;-><init>(FF)V

    .line 243
    .line 244
    .line 245
    const/16 v20, 0x0

    .line 246
    .line 247
    const/16 v15, 0x13

    .line 248
    .line 249
    move/from16 v16, v0

    .line 250
    .line 251
    move-wide/from16 v17, v1

    .line 252
    .line 253
    move-object/from16 v19, v3

    .line 254
    .line 255
    invoke-direct/range {v14 .. v20}, Lopx;-><init>(IIJLandroid/graphics/PointF;Z)V

    .line 256
    .line 257
    .line 258
    return-object v14

    .line 259
    :cond_5
    move/from16 v1, p0

    .line 260
    .line 261
    move-object/from16 v19, v2

    .line 262
    .line 263
    int-to-double v2, v4

    .line 264
    sub-double v20, v2, v10

    .line 265
    .line 266
    cmpl-double v20, v14, v20

    .line 267
    .line 268
    if-ltz v20, :cond_9

    .line 269
    .line 270
    add-double/2addr v2, v10

    .line 271
    cmpg-double v2, v14, v2

    .line 272
    .line 273
    if-gez v2, :cond_9

    .line 274
    .line 275
    iget-wide v2, v12, Ladba;->a:J

    .line 276
    .line 277
    new-instance v14, Lopx;

    .line 278
    .line 279
    new-instance v4, Landroid/graphics/PointF;

    .line 280
    .line 281
    invoke-direct {v4, v1, v7}, Landroid/graphics/PointF;-><init>(FF)V

    .line 282
    .line 283
    .line 284
    const/16 v20, 0x1

    .line 285
    .line 286
    const/16 v15, 0x13

    .line 287
    .line 288
    move/from16 v16, v0

    .line 289
    .line 290
    move-wide/from16 v17, v2

    .line 291
    .line 292
    move-object/from16 v19, v4

    .line 293
    .line 294
    invoke-direct/range {v14 .. v20}, Lopx;-><init>(IIJLandroid/graphics/PointF;Z)V

    .line 295
    .line 296
    .line 297
    return-object v14

    .line 298
    :cond_6
    new-instance v0, Lacti;

    .line 299
    .line 300
    invoke-direct {v0}, Lacti;-><init>()V

    .line 301
    .line 302
    .line 303
    throw v0

    .line 304
    :cond_7
    move-object/from16 v19, v2

    .line 305
    .line 306
    move v1, v15

    .line 307
    int-to-double v14, v4

    .line 308
    move/from16 v20, v3

    .line 309
    .line 310
    float-to-double v2, v7

    .line 311
    add-double/2addr v14, v10

    .line 312
    cmpg-double v2, v2, v14

    .line 313
    .line 314
    if-gez v2, :cond_9

    .line 315
    .line 316
    iget-wide v2, v12, Ladba;->a:J

    .line 317
    .line 318
    new-instance v14, Lopx;

    .line 319
    .line 320
    new-instance v4, Landroid/graphics/PointF;

    .line 321
    .line 322
    invoke-direct {v4, v1, v7}, Landroid/graphics/PointF;-><init>(FF)V

    .line 323
    .line 324
    .line 325
    cmpl-float v1, v7, v20

    .line 326
    .line 327
    not-int v1, v1

    .line 328
    ushr-int/lit8 v20, v1, 0x1f

    .line 329
    .line 330
    const/16 v15, 0x13

    .line 331
    .line 332
    move/from16 v16, v0

    .line 333
    .line 334
    move-wide/from16 v17, v2

    .line 335
    .line 336
    move-object/from16 v19, v4

    .line 337
    .line 338
    invoke-direct/range {v14 .. v20}, Lopx;-><init>(IIJLandroid/graphics/PointF;Z)V

    .line 339
    .line 340
    .line 341
    goto :goto_2

    .line 342
    :cond_8
    move-object/from16 v19, v2

    .line 343
    .line 344
    move v1, v15

    .line 345
    float-to-double v2, v7

    .line 346
    cmpg-double v2, v2, v10

    .line 347
    .line 348
    if-gez v2, :cond_9

    .line 349
    .line 350
    iget-wide v2, v12, Ladba;->a:J

    .line 351
    .line 352
    new-instance v14, Lopx;

    .line 353
    .line 354
    new-instance v4, Landroid/graphics/PointF;

    .line 355
    .line 356
    invoke-direct {v4, v1, v7}, Landroid/graphics/PointF;-><init>(FF)V

    .line 357
    .line 358
    .line 359
    const/16 v20, 0x0

    .line 360
    .line 361
    const/16 v15, 0x13

    .line 362
    .line 363
    move/from16 v16, v0

    .line 364
    .line 365
    move-wide/from16 v17, v2

    .line 366
    .line 367
    move-object/from16 v19, v4

    .line 368
    .line 369
    invoke-direct/range {v14 .. v20}, Lopx;-><init>(IIJLandroid/graphics/PointF;Z)V

    .line 370
    .line 371
    .line 372
    goto :goto_2

    .line 373
    :cond_9
    invoke-virtual/range {v18 .. v18}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 374
    .line 375
    .line 376
    move-result-object v2

    .line 377
    invoke-virtual {v2}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 378
    .line 379
    .line 380
    move-result-object v2

    .line 381
    iget v2, v2, Landroid/util/DisplayMetrics;->heightPixels:I

    .line 382
    .line 383
    int-to-float v2, v2

    .line 384
    sub-float/2addr v2, v7

    .line 385
    float-to-double v2, v2

    .line 386
    cmpg-double v2, v2, v10

    .line 387
    .line 388
    if-gez v2, :cond_c

    .line 389
    .line 390
    iget-wide v2, v12, Ladba;->a:J

    .line 391
    .line 392
    new-instance v14, Lopx;

    .line 393
    .line 394
    new-instance v4, Landroid/graphics/PointF;

    .line 395
    .line 396
    invoke-direct {v4, v1, v7}, Landroid/graphics/PointF;-><init>(FF)V

    .line 397
    .line 398
    .line 399
    const/16 v20, 0x0

    .line 400
    .line 401
    const/16 v15, 0x14

    .line 402
    .line 403
    move/from16 v16, v0

    .line 404
    .line 405
    move-wide/from16 v17, v2

    .line 406
    .line 407
    move-object/from16 v19, v4

    .line 408
    .line 409
    invoke-direct/range {v14 .. v20}, Lopx;-><init>(IIJLandroid/graphics/PointF;Z)V

    .line 410
    .line 411
    .line 412
    goto :goto_2

    .line 413
    :cond_a
    move-object/from16 v18, v0

    .line 414
    .line 415
    :cond_b
    move-object/from16 v19, v2

    .line 416
    .line 417
    :cond_c
    add-int/lit8 v5, v5, 0x1

    .line 418
    .line 419
    move-object/from16 v1, p1

    .line 420
    .line 421
    move-object/from16 v0, v18

    .line 422
    .line 423
    move-object/from16 v2, v19

    .line 424
    .line 425
    goto/16 :goto_0

    .line 426
    .line 427
    :cond_d
    const/4 v14, 0x0

    .line 428
    :goto_2
    return-object v14
.end method

.method public final close()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/motioneventhandler/AbstractMotionEventHandler;->n()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->f:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 6
    .line 7
    return-void
.end method

.method public final f()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/motioneventhandler/AbstractMotionEventHandler;->n()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final g(Landroid/view/MotionEvent;)V
    .locals 1

    .line 1
    const-string v0, "event"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->d:Lopy;

    .line 7
    .line 8
    invoke-interface {v0, p1}, Lopy;->a(Landroid/view/MotionEvent;)Lopy;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->d:Lopy;

    .line 13
    .line 14
    invoke-static {v0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final gE(Landroid/view/inputmethod/EditorInfo;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->c:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    return-void
.end method

.method public final gF(Landroid/view/MotionEvent;)V
    .locals 1

    .line 1
    const-string v0, "event"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->d:Lopy;

    .line 7
    .line 8
    invoke-interface {v0, p1}, Lopy;->a(Landroid/view/MotionEvent;)Lopy;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->d:Lopy;

    .line 13
    .line 14
    return-void
.end method

.method public final gG(Landroid/view/MotionEvent;)Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final h()Ladba;
    .locals 6

    .line 1
    sget-object v0, Loou;->aB:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const/4 v1, 0x0

    .line 14
    if-eqz v0, :cond_2

    .line 15
    .line 16
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->p:Lqml;

    .line 17
    .line 18
    invoke-interface {v0}, Lqml;->b()J

    .line 19
    .line 20
    .line 21
    move-result-wide v2

    .line 22
    invoke-static {v2, v3}, Lqev;->t(J)J

    .line 23
    .line 24
    .line 25
    move-result-wide v2

    .line 26
    sget-wide v4, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->c:J

    .line 27
    .line 28
    cmp-long v0, v2, v4

    .line 29
    .line 30
    if-eqz v0, :cond_2

    .line 31
    .line 32
    iget-boolean p0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->h:Z

    .line 33
    .line 34
    if-nez p0, :cond_0

    .line 35
    .line 36
    sget-object p0, Loou;->aC:Lomh;

    .line 37
    .line 38
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    check-cast p0, Ljava/lang/Long;

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_0
    sget-object p0, Loou;->aD:Lomh;

    .line 46
    .line 47
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    check-cast p0, Ljava/lang/Long;

    .line 52
    .line 53
    :goto_0
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {p0}, Ljava/lang/Number;->longValue()J

    .line 57
    .line 58
    .line 59
    move-result-wide v2

    .line 60
    invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    invoke-virtual {p0}, Ljava/lang/Number;->longValue()J

    .line 65
    .line 66
    .line 67
    move-result-wide v2

    .line 68
    const-wide/16 v4, 0x0

    .line 69
    .line 70
    cmp-long v0, v2, v4

    .line 71
    .line 72
    if-gtz v0, :cond_1

    .line 73
    .line 74
    move-object p0, v1

    .line 75
    :cond_1
    if-eqz p0, :cond_2

    .line 76
    .line 77
    sget v0, Ladba;->b:I

    .line 78
    .line 79
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 80
    .line 81
    .line 82
    move-result-wide v0

    .line 83
    sget-object p0, Ladbc;->c:Ladbc;

    .line 84
    .line 85
    invoke-static {v0, v1, p0}, Lacyo;->N(JLadbc;)J

    .line 86
    .line 87
    .line 88
    move-result-wide v0

    .line 89
    new-instance p0, Ladba;

    .line 90
    .line 91
    invoke-direct {p0, v0, v1}, Ladba;-><init>(J)V

    .line 92
    .line 93
    .line 94
    move-object v1, p0

    .line 95
    :cond_2
    return-object v1
.end method

.method public final i()V
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->i:Ladds;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-interface {v0, v1}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 7
    .line 8
    .line 9
    :cond_0
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->i:Ladds;

    .line 10
    .line 11
    return-void
.end method

.method public final l()V
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->g:Ladds;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 7
    .line 8
    .line 9
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->g:Ladds;

    .line 10
    .line 11
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->p:Lqml;

    .line 12
    .line 13
    const/16 v0, -0x27e7

    .line 14
    .line 15
    sget-object v1, Loqi;->a:Loqi;

    .line 16
    .line 17
    invoke-static {v0, v1}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    invoke-interface {p0, v0}, Lqml;->o(Lojj;)V

    .line 22
    .line 23
    .line 24
    :cond_0
    return-void
.end method

.method public final m()V
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->k:Ladds;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-interface {v0, v1}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 7
    .line 8
    .line 9
    :cond_0
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->k:Ladds;

    .line 10
    .line 11
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->j:Ladba;

    .line 12
    .line 13
    return-void
.end method

.method public final n()V
    .locals 2

    .line 1
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->v()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->h:Z

    .line 6
    .line 7
    new-instance v0, Lopz;

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    invoke-direct {v0, p0, v1}, Lopz;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;I)V

    .line 11
    .line 12
    .line 13
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->d:Lopy;

    .line 14
    .line 15
    return-void
.end method

.method public final o(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->f:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->f:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 10
    .line 11
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/motioneventhandler/AbstractMotionEventHandler;->n()V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final p(ILjava/lang/Long;ILjava/lang/Double;)V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    if-ge v0, p3, :cond_1

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    invoke-static {p1, v1}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    new-instance v2, Loqd;

    .line 10
    .line 11
    invoke-direct {v2, p4}, Loqd;-><init>(Ljava/lang/Double;)V

    .line 12
    .line 13
    .line 14
    iput-object v2, v1, Lojj;->l:Ljava/lang/Object;

    .line 15
    .line 16
    invoke-virtual {v1}, Lojj;->r()V

    .line 17
    .line 18
    .line 19
    if-eqz p2, :cond_0

    .line 20
    .line 21
    invoke-virtual {p2}, Ljava/lang/Long;->longValue()J

    .line 22
    .line 23
    .line 24
    move-result-wide v2

    .line 25
    goto :goto_1

    .line 26
    :cond_0
    iget-wide v2, v1, Lojj;->i:J

    .line 27
    .line 28
    :goto_1
    iput-wide v2, v1, Lojj;->j:J

    .line 29
    .line 30
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->p:Lqml;

    .line 31
    .line 32
    invoke-interface {v2, v1}, Lqml;->o(Lojj;)V

    .line 33
    .line 34
    .line 35
    add-int/lit8 v0, v0, 0x1

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_1
    return-void
.end method

.method public final s(J)V
    .locals 8

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->i:Ladds;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-interface {v0, v1}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 7
    .line 8
    .line 9
    :cond_0
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->b:Ladci;

    .line 10
    .line 11
    new-instance v2, Lvf;

    .line 12
    .line 13
    const/4 v6, 0x0

    .line 14
    const/4 v7, 0x7

    .line 15
    move-object v5, p0

    .line 16
    move-wide v3, p1

    .line 17
    invoke-direct/range {v2 .. v7}, Lvf;-><init>(JLcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;Lacvx;I)V

    .line 18
    .line 19
    .line 20
    const/4 p0, 0x3

    .line 21
    const/4 p1, 0x0

    .line 22
    invoke-static {v0, v1, p1, v2, p0}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    iput-object p0, v5, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->i:Ladds;

    .line 27
    .line 28
    return-void
.end method

.method public final u()Lopy;
    .locals 2

    .line 1
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->v()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->h:Z

    .line 6
    .line 7
    const/16 v0, -0x27e7

    .line 8
    .line 9
    sget-object v1, Loqj;->a:Loqj;

    .line 10
    .line 11
    invoke-static {v0, v1}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;->p:Lqml;

    .line 16
    .line 17
    invoke-interface {v1, v0}, Lqml;->o(Lojj;)V

    .line 18
    .line 19
    .line 20
    new-instance v0, Lopz;

    .line 21
    .line 22
    const/4 v1, 0x1

    .line 23
    invoke-direct {v0, p0, v1}, Lopz;-><init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;I)V

    .line 24
    .line 25
    .line 26
    return-object v0
.end method
