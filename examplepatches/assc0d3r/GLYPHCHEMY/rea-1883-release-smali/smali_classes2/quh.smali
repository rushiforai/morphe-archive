.class public final Lquh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnTouchListener;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/personaldictionary/preference/AbstractPersonalDictionaryWordEditFragment;I)V
    .locals 0

    .line 12
    iput p2, p0, Lquh;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lquh;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Ljok;I)V
    .locals 0

    .line 1
    iput p2, p0, Lquh;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lquh;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final onTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z
    .locals 9

    .line 1
    iget v0, p0, Lquh;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Lquh;->a:Ljava/lang/Object;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_9

    .line 7
    .line 8
    check-cast p0, Ljok;

    .line 9
    .line 10
    iget-object p1, p0, Ljok;->r:Ljov;

    .line 11
    .line 12
    if-eqz p1, :cond_a

    .line 13
    .line 14
    iget-object p1, p1, Ljov;->a:Landroid/util/SparseArray;

    .line 15
    .line 16
    invoke-virtual {p1}, Landroid/util/SparseArray;->size()I

    .line 17
    .line 18
    .line 19
    move-result p1

    .line 20
    if-eqz p1, :cond_a

    .line 21
    .line 22
    iget-object p0, p0, Ljok;->k:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 23
    .line 24
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->a()Lpzs;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getX()F

    .line 29
    .line 30
    .line 31
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getY()F

    .line 32
    .line 33
    .line 34
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getRawX()F

    .line 35
    .line 36
    .line 37
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getRawY()F

    .line 38
    .line 39
    .line 40
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getPointerCount()I

    .line 41
    .line 42
    .line 43
    move-result p1

    .line 44
    const/4 v0, 0x3

    .line 45
    const/4 v2, 0x1

    .line 46
    if-le p1, v2, :cond_0

    .line 47
    .line 48
    invoke-virtual {p0}, Lpzs;->b()Z

    .line 49
    .line 50
    .line 51
    invoke-static {p2}, Landroid/view/MotionEvent;->obtain(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->setAction(I)V

    .line 56
    .line 57
    .line 58
    iget-object p0, p0, Lpzs;->a:Landroid/view/GestureDetector;

    .line 59
    .line 60
    invoke-virtual {p0, p1}, Landroid/view/GestureDetector;->onTouchEvent(Landroid/view/MotionEvent;)Z

    .line 61
    .line 62
    .line 63
    return v1

    .line 64
    :cond_0
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 65
    .line 66
    .line 67
    move-result p1

    .line 68
    const/4 v3, 0x2

    .line 69
    if-nez p1, :cond_6

    .line 70
    .line 71
    iget-object p1, p0, Lpzs;->d:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 72
    .line 73
    iget-object v4, p1, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->m:Lpzr;

    .line 74
    .line 75
    if-eqz v4, :cond_5

    .line 76
    .line 77
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getX()F

    .line 78
    .line 79
    .line 80
    move-result v4

    .line 81
    float-to-int v4, v4

    .line 82
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getY()F

    .line 83
    .line 84
    .line 85
    move-result v5

    .line 86
    float-to-int v5, v5

    .line 87
    iget-object v6, p0, Lpzs;->c:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 88
    .line 89
    iget-object v7, v6, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->g:Lpzo;

    .line 90
    .line 91
    invoke-virtual {v7, v4, v5}, Lpzo;->g(II)Z

    .line 92
    .line 93
    .line 94
    move-result v7

    .line 95
    if-eqz v7, :cond_2

    .line 96
    .line 97
    iget-boolean v0, p1, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->j:Z

    .line 98
    .line 99
    if-eqz v0, :cond_1

    .line 100
    .line 101
    iget-object v0, v6, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->g:Lpzo;

    .line 102
    .line 103
    invoke-virtual {v0, v1}, Lpzo;->f(Z)V

    .line 104
    .line 105
    .line 106
    :cond_1
    new-instance v0, Landroid/graphics/Point;

    .line 107
    .line 108
    invoke-direct {v0}, Landroid/graphics/Point;-><init>()V

    .line 109
    .line 110
    .line 111
    iget-object v7, v6, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->g:Lpzo;

    .line 112
    .line 113
    invoke-virtual {v7, v0}, Lpzo;->d(Landroid/graphics/Point;)V

    .line 114
    .line 115
    .line 116
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->m:Lpzr;

    .line 117
    .line 118
    iget v7, v0, Landroid/graphics/Point;->x:I

    .line 119
    .line 120
    iget v8, v0, Landroid/graphics/Point;->y:I

    .line 121
    .line 122
    invoke-virtual {p1, v7, v8, v3}, Lpzr;->c(III)Z

    .line 123
    .line 124
    .line 125
    move-result p1

    .line 126
    if-eqz p1, :cond_4

    .line 127
    .line 128
    iget-object p1, v6, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->g:Lpzo;

    .line 129
    .line 130
    invoke-virtual {p1, v4, v5}, Lpzo;->a(II)Landroid/graphics/Point;

    .line 131
    .line 132
    .line 133
    move-result-object p1

    .line 134
    invoke-virtual {p0, p1}, Lpzs;->a(Landroid/graphics/Point;)V

    .line 135
    .line 136
    .line 137
    iget-object p1, v6, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->i:Lpzk;

    .line 138
    .line 139
    invoke-virtual {p1, v4, v5, v0}, Lpzk;->a(IILandroid/graphics/Point;)V

    .line 140
    .line 141
    .line 142
    invoke-virtual {p0, v3}, Lpzs;->c(I)V

    .line 143
    .line 144
    .line 145
    goto :goto_0

    .line 146
    :cond_2
    iget-object v3, v6, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->h:Lpzo;

    .line 147
    .line 148
    invoke-virtual {v3, v4, v5}, Lpzo;->g(II)Z

    .line 149
    .line 150
    .line 151
    move-result v3

    .line 152
    if-eqz v3, :cond_5

    .line 153
    .line 154
    iget-boolean v3, p1, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->j:Z

    .line 155
    .line 156
    if-eqz v3, :cond_3

    .line 157
    .line 158
    iget-object v3, v6, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->h:Lpzo;

    .line 159
    .line 160
    invoke-virtual {v3, v1}, Lpzo;->f(Z)V

    .line 161
    .line 162
    .line 163
    :cond_3
    new-instance v3, Landroid/graphics/Point;

    .line 164
    .line 165
    invoke-direct {v3}, Landroid/graphics/Point;-><init>()V

    .line 166
    .line 167
    .line 168
    iget-object v7, v6, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->h:Lpzo;

    .line 169
    .line 170
    invoke-virtual {v7, v3}, Lpzo;->d(Landroid/graphics/Point;)V

    .line 171
    .line 172
    .line 173
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->m:Lpzr;

    .line 174
    .line 175
    iget v7, v3, Landroid/graphics/Point;->x:I

    .line 176
    .line 177
    iget v8, v3, Landroid/graphics/Point;->y:I

    .line 178
    .line 179
    invoke-virtual {p1, v7, v8, v0}, Lpzr;->c(III)Z

    .line 180
    .line 181
    .line 182
    move-result p1

    .line 183
    if-eqz p1, :cond_4

    .line 184
    .line 185
    iget-object p1, v6, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->h:Lpzo;

    .line 186
    .line 187
    invoke-virtual {p1, v4, v5}, Lpzo;->a(II)Landroid/graphics/Point;

    .line 188
    .line 189
    .line 190
    move-result-object p1

    .line 191
    invoke-virtual {p0, p1}, Lpzs;->a(Landroid/graphics/Point;)V

    .line 192
    .line 193
    .line 194
    iget-object p1, v6, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->i:Lpzk;

    .line 195
    .line 196
    invoke-virtual {p1, v4, v5, v3}, Lpzk;->a(IILandroid/graphics/Point;)V

    .line 197
    .line 198
    .line 199
    invoke-virtual {p0, v0}, Lpzs;->c(I)V

    .line 200
    .line 201
    .line 202
    :cond_4
    :goto_0
    move p1, v2

    .line 203
    goto :goto_1

    .line 204
    :cond_5
    move p1, v1

    .line 205
    :goto_1
    iget-object p0, p0, Lpzs;->a:Landroid/view/GestureDetector;

    .line 206
    .line 207
    invoke-virtual {p0, p2}, Landroid/view/GestureDetector;->onTouchEvent(Landroid/view/MotionEvent;)Z

    .line 208
    .line 209
    .line 210
    move-result p0

    .line 211
    if-nez p1, :cond_8

    .line 212
    .line 213
    if-eqz p0, :cond_a

    .line 214
    .line 215
    goto :goto_2

    .line 216
    :cond_6
    if-ne p1, v3, :cond_7

    .line 217
    .line 218
    iget-object p1, p0, Lpzs;->a:Landroid/view/GestureDetector;

    .line 219
    .line 220
    invoke-virtual {p1, p2}, Landroid/view/GestureDetector;->onTouchEvent(Landroid/view/MotionEvent;)Z

    .line 221
    .line 222
    .line 223
    move-result p1

    .line 224
    if-nez p1, :cond_8

    .line 225
    .line 226
    const/4 p1, 0x0

    .line 227
    invoke-virtual {p0, p2, p2, p1, p1}, Lpzs;->onScroll(Landroid/view/MotionEvent;Landroid/view/MotionEvent;FF)Z

    .line 228
    .line 229
    .line 230
    iget-boolean p0, p0, Lpzs;->b:Z

    .line 231
    .line 232
    if-eqz p0, :cond_a

    .line 233
    .line 234
    goto :goto_2

    .line 235
    :cond_7
    if-ne p1, v2, :cond_a

    .line 236
    .line 237
    iget-object p1, p0, Lpzs;->a:Landroid/view/GestureDetector;

    .line 238
    .line 239
    invoke-virtual {p1, p2}, Landroid/view/GestureDetector;->onTouchEvent(Landroid/view/MotionEvent;)Z

    .line 240
    .line 241
    .line 242
    move-result p1

    .line 243
    invoke-virtual {p0}, Lpzs;->b()Z

    .line 244
    .line 245
    .line 246
    move-result p0

    .line 247
    if-nez p1, :cond_8

    .line 248
    .line 249
    if-eqz p0, :cond_a

    .line 250
    .line 251
    :cond_8
    :goto_2
    move v1, v2

    .line 252
    goto :goto_3

    .line 253
    :cond_9
    check-cast p0, Lac;

    .line 254
    .line 255
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 256
    .line 257
    .line 258
    move-result-object p0

    .line 259
    const-class p2, Landroid/view/inputmethod/InputMethodManager;

    .line 260
    .line 261
    invoke-virtual {p0, p2}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    .line 262
    .line 263
    .line 264
    move-result-object p0

    .line 265
    instance-of p2, p0, Landroid/view/inputmethod/InputMethodManager;

    .line 266
    .line 267
    if-eqz p2, :cond_a

    .line 268
    .line 269
    check-cast p0, Landroid/view/inputmethod/InputMethodManager;

    .line 270
    .line 271
    invoke-virtual {p1}, Landroid/view/View;->getWindowToken()Landroid/os/IBinder;

    .line 272
    .line 273
    .line 274
    move-result-object p1

    .line 275
    invoke-virtual {p0, p1, v1}, Landroid/view/inputmethod/InputMethodManager;->hideSoftInputFromWindow(Landroid/os/IBinder;I)Z

    .line 276
    .line 277
    .line 278
    :cond_a
    :goto_3
    return v1
.end method
