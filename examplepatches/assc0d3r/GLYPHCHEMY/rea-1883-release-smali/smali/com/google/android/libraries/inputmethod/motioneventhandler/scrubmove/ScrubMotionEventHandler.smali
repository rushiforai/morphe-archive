.class public abstract Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;
.super Lcom/google/android/libraries/inputmethod/motioneventhandler/AbstractMotionEventHandler;
.source "PG"

# interfaces
.implements Lojl;


# instance fields
.field a:I

.field private final b:Lqmo;

.field private c:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

.field private d:Landroid/view/inputmethod/EditorInfo;

.field private e:Z

.field private final f:Lqmp;

.field private final g:Landroid/graphics/Rect;

.field private final h:Landroid/graphics/Rect;

.field private i:Z

.field private j:F

.field private k:J

.field private l:Landroid/view/View;

.field private m:I

.field private n:Z

.field private q:I


# direct methods
.method public constructor <init>(Landroid/content/Context;Lqml;Lqmp;)V
    .locals 6

    .line 131
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v0

    const v1, 0x7f0c00de

    invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getInteger(I)I

    move-result v0

    int-to-long v4, v0

    move-object v0, p0

    move-object v1, p1

    move-object v2, p2

    move-object v3, p3

    .line 132
    invoke-direct/range {v0 .. v5}, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;-><init>(Landroid/content/Context;Lqml;Lqmp;J)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqml;Lqmp;J)V
    .locals 11

    .line 1
    invoke-direct/range {p0 .. p2}, Lcom/google/android/libraries/inputmethod/motioneventhandler/AbstractMotionEventHandler;-><init>(Landroid/content/Context;Lqml;)V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/graphics/Rect;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->g:Landroid/graphics/Rect;

    .line 10
    .line 11
    new-instance v0, Landroid/graphics/Rect;

    .line 12
    .line 13
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->h:Landroid/graphics/Rect;

    .line 17
    .line 18
    iput-object p3, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->f:Lqmp;

    .line 19
    .line 20
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    new-instance v0, Lqmo;

    .line 25
    .line 26
    const v1, 0x7f0c00dd

    .line 27
    .line 28
    .line 29
    invoke-virtual {p1, v1}, Landroid/content/res/Resources;->getInteger(I)I

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    int-to-long v1, v1

    .line 34
    const v3, 0x7f070872

    .line 35
    .line 36
    .line 37
    invoke-virtual {p1, v3}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 38
    .line 39
    .line 40
    move-result v3

    .line 41
    int-to-float v5, v3

    .line 42
    const v3, 0x7f070873

    .line 43
    .line 44
    .line 45
    invoke-virtual {p1, v3}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 46
    .line 47
    .line 48
    move-result v3

    .line 49
    int-to-float v6, v3

    .line 50
    const v3, 0x7f070871

    .line 51
    .line 52
    .line 53
    invoke-virtual {p1, v3}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 54
    .line 55
    .line 56
    move-result v3

    .line 57
    int-to-float v7, v3

    .line 58
    const v3, 0x7f0c00dc

    .line 59
    .line 60
    .line 61
    invoke-virtual {p1, v3}, Landroid/content/res/Resources;->getInteger(I)I

    .line 62
    .line 63
    .line 64
    move-result v3

    .line 65
    int-to-long v8, v3

    .line 66
    const v3, 0x7f070870

    .line 67
    .line 68
    .line 69
    invoke-virtual {p1, v3}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 70
    .line 71
    .line 72
    move-result v3

    .line 73
    int-to-float v10, v3

    .line 74
    move-wide v3, p4

    .line 75
    invoke-direct/range {v0 .. v10}, Lqmo;-><init>(JJFFFJF)V

    .line 76
    .line 77
    .line 78
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->b:Lqmo;

    .line 79
    .line 80
    iget p0, p3, Lqmp;->i:I

    .line 81
    .line 82
    invoke-virtual {p1, p0}, Landroid/content/res/Resources;->obtainTypedArray(I)Landroid/content/res/TypedArray;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    invoke-virtual {p0}, Landroid/content/res/TypedArray;->length()I

    .line 87
    .line 88
    .line 89
    move-result p1

    .line 90
    new-array v0, p1, [F

    .line 91
    .line 92
    const/4 v1, 0x0

    .line 93
    move v2, v1

    .line 94
    :goto_0
    if-ge v2, p1, :cond_1

    .line 95
    .line 96
    invoke-virtual {p0, v2, v1}, Landroid/content/res/TypedArray;->getDimensionPixelOffset(II)I

    .line 97
    .line 98
    .line 99
    move-result v3

    .line 100
    int-to-float v3, v3

    .line 101
    aput v3, v0, v2

    .line 102
    .line 103
    if-lez v2, :cond_0

    .line 104
    .line 105
    add-int/lit8 v4, v2, -0x1

    .line 106
    .line 107
    aget v4, v0, v4

    .line 108
    .line 109
    cmpg-float v3, v3, v4

    .line 110
    .line 111
    if-gtz v3, :cond_0

    .line 112
    .line 113
    const/4 p1, 0x1

    .line 114
    iput-boolean p1, p3, Lqmp;->g:Z

    .line 115
    .line 116
    invoke-virtual {p0}, Landroid/content/res/TypedArray;->recycle()V

    .line 117
    .line 118
    .line 119
    sget-object v0, Lnih;->c:[F

    .line 120
    .line 121
    goto :goto_1

    .line 122
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 123
    .line 124
    goto :goto_0

    .line 125
    :cond_1
    invoke-virtual {p0}, Landroid/content/res/TypedArray;->recycle()V

    .line 126
    .line 127
    .line 128
    :goto_1
    iput-object v0, p3, Lqmp;->h:[F

    .line 129
    .line 130
    return-void
.end method

.method private final i()F
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->b:Lqmo;

    .line 2
    .line 3
    iget p0, p0, Lqmo;->c:F

    .line 4
    .line 5
    return p0
.end method

.method private final l(Lqey;J)V
    .locals 2

    .line 1
    invoke-static {}, Lojj;->b()Lojj;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/motioneventhandler/AbstractMotionEventHandler;->z()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    iput v1, v0, Lojj;->h:I

    .line 10
    .line 11
    sget-object v1, Lqdz;->a:Lqdz;

    .line 12
    .line 13
    iput-object v1, v0, Lojj;->a:Lqdz;

    .line 14
    .line 15
    invoke-virtual {v0, p1}, Lojj;->o(Lqey;)V

    .line 16
    .line 17
    .line 18
    iput-wide p2, v0, Lojj;->j:J

    .line 19
    .line 20
    const/4 p1, 0x6

    .line 21
    iput p1, v0, Lojj;->w:I

    .line 22
    .line 23
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->p:Lqml;

    .line 24
    .line 25
    invoke-interface {p0, v0}, Lqml;->o(Lojj;)V

    .line 26
    .line 27
    .line 28
    return-void
.end method

.method private final p(Landroid/view/MotionEvent;Z)V
    .locals 10

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->o:Landroid/content/Context;

    .line 2
    .line 3
    const-string v1, "noScrubbing"

    .line 4
    .line 5
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->d:Landroid/view/inputmethod/EditorInfo;

    .line 6
    .line 7
    invoke-static {v0, v1, v2}, Lodi;->w(Landroid/content/Context;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;)Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    const/4 v2, 0x1

    .line 12
    const/4 v3, 0x0

    .line 13
    if-nez v1, :cond_8

    .line 14
    .line 15
    iget v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->m:I

    .line 16
    .line 17
    const v1, 0x7fffffff

    .line 18
    .line 19
    .line 20
    const/4 v4, 0x0

    .line 21
    const/4 v5, -0x1

    .line 22
    if-eq v0, v5, :cond_7

    .line 23
    .line 24
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->findPointerIndex(I)I

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-ltz v0, :cond_7

    .line 29
    .line 30
    iget-object v6, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->g:Landroid/graphics/Rect;

    .line 31
    .line 32
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getX(I)F

    .line 33
    .line 34
    .line 35
    move-result v7

    .line 36
    float-to-int v7, v7

    .line 37
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getY(I)F

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    float-to-int v0, v0

    .line 42
    invoke-virtual {v6, v7, v0}, Landroid/graphics/Rect;->contains(II)Z

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    if-eqz v0, :cond_7

    .line 47
    .line 48
    iget v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->m:I

    .line 49
    .line 50
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->findPointerIndex(I)I

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getX(I)F

    .line 55
    .line 56
    .line 57
    move-result v0

    .line 58
    iget v6, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->j:F

    .line 59
    .line 60
    sub-float/2addr v0, v6

    .line 61
    float-to-double v6, v0

    .line 62
    const-wide/16 v8, 0x0

    .line 63
    .line 64
    cmpl-double v6, v6, v8

    .line 65
    .line 66
    if-eqz v6, :cond_3

    .line 67
    .line 68
    iget-object v6, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->f:Lqmp;

    .line 69
    .line 70
    iget-object v6, v6, Lqmp;->h:[F

    .line 71
    .line 72
    if-eqz v6, :cond_3

    .line 73
    .line 74
    const/4 v3, 0x0

    .line 75
    cmpl-float v7, v0, v3

    .line 76
    .line 77
    if-lez v7, :cond_0

    .line 78
    .line 79
    move v7, v2

    .line 80
    goto :goto_0

    .line 81
    :cond_0
    move v7, v5

    .line 82
    :goto_0
    invoke-static {v0}, Ljava/lang/Math;->abs(F)F

    .line 83
    .line 84
    .line 85
    move-result v0

    .line 86
    :goto_1
    array-length v8, v6

    .line 87
    if-gt v2, v8, :cond_2

    .line 88
    .line 89
    add-int/lit8 v3, v2, -0x1

    .line 90
    .line 91
    aget v8, v6, v3

    .line 92
    .line 93
    cmpg-float v9, v0, v8

    .line 94
    .line 95
    if-gez v9, :cond_1

    .line 96
    .line 97
    mul-int/2addr v3, v7

    .line 98
    goto :goto_2

    .line 99
    :cond_1
    add-int/lit8 v2, v2, 0x1

    .line 100
    .line 101
    move v3, v8

    .line 102
    goto :goto_1

    .line 103
    :cond_2
    add-int/2addr v2, v5

    .line 104
    sub-float/2addr v0, v3

    .line 105
    iget v3, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->a:I

    .line 106
    .line 107
    int-to-float v3, v3

    .line 108
    int-to-float v2, v2

    .line 109
    div-float/2addr v0, v3

    .line 110
    add-float/2addr v2, v0

    .line 111
    float-to-int v0, v2

    .line 112
    mul-int v3, v7, v0

    .line 113
    .line 114
    :cond_3
    :goto_2
    if-nez p2, :cond_4

    .line 115
    .line 116
    iget v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->q:I

    .line 117
    .line 118
    if-ne v0, v3, :cond_4

    .line 119
    .line 120
    invoke-direct {p0, p1}, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->u(Landroid/view/MotionEvent;)Z

    .line 121
    .line 122
    .line 123
    move-result v0

    .line 124
    if-eqz v0, :cond_9

    .line 125
    .line 126
    :cond_4
    new-instance v0, Lqey;

    .line 127
    .line 128
    if-eqz p2, :cond_5

    .line 129
    .line 130
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->f:Lqmp;

    .line 131
    .line 132
    iget p2, p2, Lqmp;->c:I

    .line 133
    .line 134
    goto :goto_3

    .line 135
    :cond_5
    invoke-direct {p0, p1}, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->u(Landroid/view/MotionEvent;)Z

    .line 136
    .line 137
    .line 138
    move-result p2

    .line 139
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->f:Lqmp;

    .line 140
    .line 141
    if-eqz p2, :cond_6

    .line 142
    .line 143
    iget p2, v2, Lqmp;->e:I

    .line 144
    .line 145
    goto :goto_3

    .line 146
    :cond_6
    iget p2, v2, Lqmp;->d:I

    .line 147
    .line 148
    :goto_3
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 149
    .line 150
    .line 151
    move-result-object v2

    .line 152
    invoke-direct {v0, p2, v4, v2, v1}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 153
    .line 154
    .line 155
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 156
    .line 157
    .line 158
    move-result-wide p1

    .line 159
    invoke-direct {p0, v0, p1, p2}, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->l(Lqey;J)V

    .line 160
    .line 161
    .line 162
    iput v3, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->q:I

    .line 163
    .line 164
    goto :goto_4

    .line 165
    :cond_7
    iput-boolean v3, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->e:Z

    .line 166
    .line 167
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->f:Lqmp;

    .line 168
    .line 169
    new-instance v0, Lqey;

    .line 170
    .line 171
    iget p2, p2, Lqmp;->f:I

    .line 172
    .line 173
    invoke-direct {v0, p2, v4, v4, v1}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 174
    .line 175
    .line 176
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 177
    .line 178
    .line 179
    move-result-wide p1

    .line 180
    invoke-direct {p0, v0, p1, p2}, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->l(Lqey;J)V

    .line 181
    .line 182
    .line 183
    goto :goto_4

    .line 184
    :cond_8
    iget-boolean p2, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->i:Z

    .line 185
    .line 186
    if-nez p2, :cond_9

    .line 187
    .line 188
    iget-wide v4, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->k:J

    .line 189
    .line 190
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->b:Lqmo;

    .line 191
    .line 192
    iget-wide v6, p2, Lqmo;->f:J

    .line 193
    .line 194
    add-long/2addr v4, v6

    .line 195
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 196
    .line 197
    .line 198
    move-result-wide p1

    .line 199
    cmp-long p1, v4, p1

    .line 200
    .line 201
    if-gtz p1, :cond_9

    .line 202
    .line 203
    const p1, 0x7f1411ef

    .line 204
    .line 205
    .line 206
    new-array p2, v3, [Ljava/lang/Object;

    .line 207
    .line 208
    invoke-static {v0, v3, p1, p2}, Lnrp;->aj(Landroid/content/Context;II[Ljava/lang/Object;)V

    .line 209
    .line 210
    .line 211
    iput-boolean v2, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->i:Z

    .line 212
    .line 213
    :cond_9
    :goto_4
    return-void
.end method

.method private final s(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->l:Landroid/view/View;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Landroid/view/View;->setPressed(Z)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method private final u(Landroid/view/MotionEvent;)Z
    .locals 4

    .line 1
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget p0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->m:I

    .line 6
    .line 7
    invoke-virtual {p1, p0}, Landroid/view/MotionEvent;->findPointerIndex(I)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    const/4 v1, 0x1

    .line 12
    if-eq v0, v1, :cond_1

    .line 13
    .line 14
    const/4 v2, 0x3

    .line 15
    if-eq v0, v2, :cond_1

    .line 16
    .line 17
    const/4 v2, 0x6

    .line 18
    const/4 v3, 0x0

    .line 19
    if-ne v0, v2, :cond_0

    .line 20
    .line 21
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    if-eq p0, p1, :cond_1

    .line 26
    .line 27
    :cond_0
    move v1, v3

    .line 28
    :cond_1
    return v1
.end method


# virtual methods
.method protected b(Landroid/view/MotionEvent;)Z
    .locals 1

    .line 1
    const/4 v0, 0x3

    .line 2
    invoke-virtual {p0, p1, v0}, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->h(Landroid/view/MotionEvent;I)Z

    .line 3
    .line 4
    .line 5
    move-result p0

    .line 6
    return p0
.end method

.method protected final c(IFF)Z
    .locals 3

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->f:Lqmp;

    .line 2
    .line 3
    iget-boolean v0, v0, Lqmp;->b:Z

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->h:Landroid/graphics/Rect;

    .line 9
    .line 10
    float-to-int v2, p2

    .line 11
    float-to-int p3, p3

    .line 12
    invoke-virtual {v0, v2, p3}, Landroid/graphics/Rect;->contains(II)Z

    .line 13
    .line 14
    .line 15
    move-result p3

    .line 16
    if-nez p3, :cond_3

    .line 17
    .line 18
    :cond_0
    add-int/lit8 p1, p1, -0x1

    .line 19
    .line 20
    const/4 p3, 0x1

    .line 21
    if-eqz p1, :cond_2

    .line 22
    .line 23
    iget v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->j:F

    .line 24
    .line 25
    sub-float/2addr p2, v0

    .line 26
    if-eq p1, p3, :cond_1

    .line 27
    .line 28
    invoke-static {p2}, Ljava/lang/Math;->abs(F)F

    .line 29
    .line 30
    .line 31
    move-result p1

    .line 32
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->i()F

    .line 33
    .line 34
    .line 35
    move-result p0

    .line 36
    cmpl-float p0, p1, p0

    .line 37
    .line 38
    if-ltz p0, :cond_3

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_1
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->i()F

    .line 42
    .line 43
    .line 44
    move-result p0

    .line 45
    cmpl-float p0, p2, p0

    .line 46
    .line 47
    if-ltz p0, :cond_3

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_2
    iget p1, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->j:F

    .line 51
    .line 52
    sub-float/2addr p1, p2

    .line 53
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->i()F

    .line 54
    .line 55
    .line 56
    move-result p0

    .line 57
    cmpl-float p0, p1, p0

    .line 58
    .line 59
    if-ltz p0, :cond_3

    .line 60
    .line 61
    :goto_0
    move v1, p3

    .line 62
    :cond_3
    return v1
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
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->c:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 6
    .line 7
    return-void
.end method

.method public final d()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/motioneventhandler/AbstractMotionEventHandler;->n()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->p:Lqml;

    .line 5
    .line 6
    invoke-interface {v0, p0}, Lqml;->m(Lojl;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final f()V
    .locals 1

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->p:Lqml;

    .line 2
    .line 3
    invoke-interface {v0, p0}, Lqml;->p(Lojl;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final g(Landroid/view/MotionEvent;)V
    .locals 11

    .line 1
    const-string v0, "ScrubMotionEventHandler.handle"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->p:Lqml;

    .line 7
    .line 8
    invoke-interface {v0}, Lqml;->dB()Lmrd;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    invoke-interface {v1}, Lmrd;->v()Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->n:Z

    .line 19
    .line 20
    if-eqz v1, :cond_8

    .line 21
    .line 22
    :cond_0
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->f:Lqmp;

    .line 23
    .line 24
    iget-boolean v2, v1, Lqmp;->g:Z

    .line 25
    .line 26
    if-nez v2, :cond_8

    .line 27
    .line 28
    iget-boolean v2, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->e:Z

    .line 29
    .line 30
    if-eqz v2, :cond_7

    .line 31
    .line 32
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 33
    .line 34
    .line 35
    move-result v2

    .line 36
    const/4 v3, 0x1

    .line 37
    const/4 v4, 0x0

    .line 38
    if-nez v2, :cond_5

    .line 39
    .line 40
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 41
    .line 42
    .line 43
    move-result-wide v5

    .line 44
    invoke-interface {v0}, Lqml;->c()J

    .line 45
    .line 46
    .line 47
    move-result-wide v7

    .line 48
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->b:Lqmo;

    .line 49
    .line 50
    iget-wide v9, v0, Lqmo;->a:J

    .line 51
    .line 52
    add-long/2addr v7, v9

    .line 53
    cmp-long v2, v5, v7

    .line 54
    .line 55
    if-ltz v2, :cond_4

    .line 56
    .line 57
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->c:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 58
    .line 59
    if-nez v2, :cond_1

    .line 60
    .line 61
    const/4 v2, 0x0

    .line 62
    goto :goto_0

    .line 63
    :cond_1
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 64
    .line 65
    .line 66
    move-result v5

    .line 67
    invoke-virtual {v2, p1, v5}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->A(Landroid/view/MotionEvent;I)Landroid/view/View;

    .line 68
    .line 69
    .line 70
    move-result-object v2

    .line 71
    :goto_0
    if-eqz v2, :cond_4

    .line 72
    .line 73
    instance-of v5, v2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 74
    .line 75
    if-eqz v5, :cond_4

    .line 76
    .line 77
    move-object v5, v2

    .line 78
    check-cast v5, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 79
    .line 80
    sget-object v6, Lqdz;->a:Lqdz;

    .line 81
    .line 82
    invoke-virtual {v5, v6}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->f(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 83
    .line 84
    .line 85
    move-result-object v6

    .line 86
    if-eqz v6, :cond_4

    .line 87
    .line 88
    sget-object v7, Lqdz;->e:Lqdz;

    .line 89
    .line 90
    invoke-virtual {v5, v7}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->f(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 91
    .line 92
    .line 93
    move-result-object v5

    .line 94
    if-nez v5, :cond_4

    .line 95
    .line 96
    invoke-virtual {v6}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 97
    .line 98
    .line 99
    move-result-object v5

    .line 100
    iget v5, v5, Lqey;->c:I

    .line 101
    .line 102
    iget v6, v1, Lqmp;->a:I

    .line 103
    .line 104
    if-ne v5, v6, :cond_4

    .line 105
    .line 106
    iget-object v5, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->c:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 107
    .line 108
    if-eqz v5, :cond_2

    .line 109
    .line 110
    iget-object v6, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->g:Landroid/graphics/Rect;

    .line 111
    .line 112
    invoke-static {v2, v5, v6}, Ltrw;->G(Landroid/view/View;Landroid/view/View;Landroid/graphics/Rect;)V

    .line 113
    .line 114
    .line 115
    iput v4, v6, Landroid/graphics/Rect;->left:I

    .line 116
    .line 117
    invoke-virtual {v5}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getWidth()I

    .line 118
    .line 119
    .line 120
    move-result v7

    .line 121
    iput v7, v6, Landroid/graphics/Rect;->right:I

    .line 122
    .line 123
    iget v7, v6, Landroid/graphics/Rect;->top:I

    .line 124
    .line 125
    int-to-float v7, v7

    .line 126
    iget v8, v0, Lqmo;->g:F

    .line 127
    .line 128
    sub-float/2addr v7, v8

    .line 129
    float-to-int v7, v7

    .line 130
    iput v7, v6, Landroid/graphics/Rect;->top:I

    .line 131
    .line 132
    iget v7, v6, Landroid/graphics/Rect;->bottom:I

    .line 133
    .line 134
    int-to-float v7, v7

    .line 135
    add-float/2addr v7, v8

    .line 136
    float-to-int v7, v7

    .line 137
    iput v7, v6, Landroid/graphics/Rect;->bottom:I

    .line 138
    .line 139
    iget-object v6, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->h:Landroid/graphics/Rect;

    .line 140
    .line 141
    invoke-static {v2, v5, v6}, Ltrw;->G(Landroid/view/View;Landroid/view/View;Landroid/graphics/Rect;)V

    .line 142
    .line 143
    .line 144
    :cond_2
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 145
    .line 146
    .line 147
    move-result v5

    .line 148
    invoke-virtual {p1, v5}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 149
    .line 150
    .line 151
    move-result v6

    .line 152
    iput v6, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->m:I

    .line 153
    .line 154
    invoke-virtual {p1, v5}, Landroid/view/MotionEvent;->getX(I)F

    .line 155
    .line 156
    .line 157
    move-result v5

    .line 158
    iput v5, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->j:F

    .line 159
    .line 160
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 161
    .line 162
    .line 163
    move-result-wide v5

    .line 164
    iput-wide v5, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->k:J

    .line 165
    .line 166
    iput-boolean v4, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->i:Z

    .line 167
    .line 168
    iget v1, v1, Lqmp;->j:I

    .line 169
    .line 170
    if-ne v1, v3, :cond_3

    .line 171
    .line 172
    iget v0, v0, Lqmo;->d:F

    .line 173
    .line 174
    goto :goto_1

    .line 175
    :cond_3
    iget v0, v0, Lqmo;->e:F

    .line 176
    .line 177
    :goto_1
    float-to-int v0, v0

    .line 178
    iput v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->a:I

    .line 179
    .line 180
    iput-object v2, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->l:Landroid/view/View;

    .line 181
    .line 182
    goto :goto_2

    .line 183
    :cond_4
    iput-boolean v4, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->e:Z

    .line 184
    .line 185
    goto :goto_2

    .line 186
    :cond_5
    iget v1, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->m:I

    .line 187
    .line 188
    const/4 v2, -0x1

    .line 189
    if-eq v1, v2, :cond_7

    .line 190
    .line 191
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->n:Z

    .line 192
    .line 193
    if-nez v1, :cond_6

    .line 194
    .line 195
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->b(Landroid/view/MotionEvent;)Z

    .line 196
    .line 197
    .line 198
    move-result v1

    .line 199
    if-eqz v1, :cond_6

    .line 200
    .line 201
    sget-object v1, Lqlr;->a:Lomh;

    .line 202
    .line 203
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 204
    .line 205
    .line 206
    move-result-object v1

    .line 207
    check-cast v1, Ljava/lang/Boolean;

    .line 208
    .line 209
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 210
    .line 211
    .line 212
    move-result v1

    .line 213
    if-eqz v1, :cond_6

    .line 214
    .line 215
    iput-boolean v3, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->n:Z

    .line 216
    .line 217
    invoke-interface {v0}, Lqml;->n()V

    .line 218
    .line 219
    .line 220
    iput v4, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->q:I

    .line 221
    .line 222
    invoke-direct {p0, v3}, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->s(Z)V

    .line 223
    .line 224
    .line 225
    invoke-direct {p0, p1, v3}, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->p(Landroid/view/MotionEvent;Z)V

    .line 226
    .line 227
    .line 228
    goto :goto_2

    .line 229
    :cond_6
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->n:Z

    .line 230
    .line 231
    if-eqz v0, :cond_7

    .line 232
    .line 233
    invoke-direct {p0, p1, v4}, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->p(Landroid/view/MotionEvent;Z)V

    .line 234
    .line 235
    .line 236
    :cond_7
    :goto_2
    invoke-direct {p0, p1}, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->u(Landroid/view/MotionEvent;)Z

    .line 237
    .line 238
    .line 239
    move-result p1

    .line 240
    if-eqz p1, :cond_8

    .line 241
    .line 242
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/motioneventhandler/AbstractMotionEventHandler;->n()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 243
    .line 244
    .line 245
    :cond_8
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 246
    .line 247
    .line 248
    return-void

    .line 249
    :catchall_0
    move-exception p0

    .line 250
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 251
    .line 252
    .line 253
    throw p0
.end method

.method public final gE(Landroid/view/inputmethod/EditorInfo;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->d:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    return-void
.end method

.method protected final h(Landroid/view/MotionEvent;I)Z
    .locals 7

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->b:Lqmo;

    .line 2
    .line 3
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 4
    .line 5
    .line 6
    move-result-wide v1

    .line 7
    iget-wide v3, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->k:J

    .line 8
    .line 9
    iget-wide v5, v0, Lqmo;->b:J

    .line 10
    .line 11
    add-long/2addr v3, v5

    .line 12
    cmp-long v0, v1, v3

    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    if-ltz v0, :cond_2

    .line 16
    .line 17
    iget v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->m:I

    .line 18
    .line 19
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->findPointerIndex(I)I

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    const/4 v2, -0x1

    .line 24
    if-eq v0, v2, :cond_2

    .line 25
    .line 26
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getHistorySize()I

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    :goto_0
    if-ge v1, v2, :cond_1

    .line 31
    .line 32
    invoke-virtual {p1, v0, v1}, Landroid/view/MotionEvent;->getHistoricalX(II)F

    .line 33
    .line 34
    .line 35
    move-result v3

    .line 36
    invoke-virtual {p1, v0, v1}, Landroid/view/MotionEvent;->getHistoricalY(II)F

    .line 37
    .line 38
    .line 39
    move-result v4

    .line 40
    invoke-virtual {p0, p2, v3, v4}, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->c(IFF)Z

    .line 41
    .line 42
    .line 43
    move-result v3

    .line 44
    if-eqz v3, :cond_0

    .line 45
    .line 46
    const/4 v1, 0x1

    .line 47
    goto :goto_1

    .line 48
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_1
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getX(I)F

    .line 52
    .line 53
    .line 54
    move-result v1

    .line 55
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getY(I)F

    .line 56
    .line 57
    .line 58
    move-result p1

    .line 59
    invoke-virtual {p0, p2, v1, p1}, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->c(IFF)Z

    .line 60
    .line 61
    .line 62
    move-result v1

    .line 63
    :cond_2
    :goto_1
    return v1
.end method

.method public final m(Lojj;)Z
    .locals 1

    .line 1
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    iget p1, p1, Lqey;->c:I

    .line 8
    .line 9
    const/16 v0, -0x276b

    .line 10
    .line 11
    if-ne p1, v0, :cond_0

    .line 12
    .line 13
    sget p1, Lpxk;->a:I

    .line 14
    .line 15
    sget-object p1, Lpxm;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 16
    .line 17
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    check-cast p1, Lpxm;

    .line 22
    .line 23
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->c:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 24
    .line 25
    const/4 v0, 0x3

    .line 26
    invoke-interface {p1, p0, v0}, Lpxm;->d(Landroid/view/View;I)V

    .line 27
    .line 28
    .line 29
    const/4 p0, 0x1

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    const/4 p0, 0x0

    .line 32
    :goto_0
    return p0
.end method

.method public final n()V
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->e:Z

    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->a:I

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    iput v1, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->j:F

    .line 9
    .line 10
    const/4 v1, -0x1

    .line 11
    iput v1, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->m:I

    .line 12
    .line 13
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->n:Z

    .line 14
    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    invoke-direct {p0, v0}, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->s(Z)V

    .line 18
    .line 19
    .line 20
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->n:Z

    .line 21
    .line 22
    :cond_0
    iput v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->q:I

    .line 23
    .line 24
    const/4 v0, 0x0

    .line 25
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->l:Landroid/view/View;

    .line 26
    .line 27
    return-void
.end method

.method public final o(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->c:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 2
    .line 3
    if-eq p1, v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/motioneventhandler/AbstractMotionEventHandler;->close()V

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMotionEventHandler;->c:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 9
    .line 10
    :cond_0
    return-void
.end method
