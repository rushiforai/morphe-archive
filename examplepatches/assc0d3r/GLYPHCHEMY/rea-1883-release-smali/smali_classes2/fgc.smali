.class public final Lfgc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ltpa;


# instance fields
.field final synthetic a:F

.field final synthetic b:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;


# direct methods
.method public constructor <init>(Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;F)V
    .locals 0

    .line 1
    iput p2, p0, Lfgc;->a:F

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfgc;->b:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(Landroid/graphics/Canvas;Landroid/graphics/Path;)V
    .locals 9

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x21

    .line 4
    .line 5
    if-lt v0, v1, :cond_7

    .line 6
    .line 7
    iget-object v0, p0, Lfgc;->b:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 8
    .line 9
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->d:Lhwv;

    .line 10
    .line 11
    const/4 v2, 0x1

    .line 12
    const/4 v3, 0x0

    .line 13
    if-nez v1, :cond_0

    .line 14
    .line 15
    iget-object v4, v0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->e:Lhwv;

    .line 16
    .line 17
    if-eqz v4, :cond_7

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    iget p2, v1, Lhwv;->c:I

    .line 21
    .line 22
    if-lez p2, :cond_1

    .line 23
    .line 24
    move p2, v2

    .line 25
    goto :goto_1

    .line 26
    :cond_1
    :goto_0
    move p2, v3

    .line 27
    :goto_1
    iget-object v4, v0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->e:Lhwv;

    .line 28
    .line 29
    if-eqz v4, :cond_2

    .line 30
    .line 31
    iget v5, v4, Lhwv;->c:I

    .line 32
    .line 33
    if-lez v5, :cond_2

    .line 34
    .line 35
    move v5, v2

    .line 36
    goto :goto_2

    .line 37
    :cond_2
    move v5, v3

    .line 38
    :goto_2
    if-nez p2, :cond_3

    .line 39
    .line 40
    if-eqz v5, :cond_8

    .line 41
    .line 42
    goto :goto_3

    .line 43
    :cond_3
    move v2, v5

    .line 44
    :goto_3
    iget p0, p0, Lfgc;->a:F

    .line 45
    .line 46
    iget-object v5, v0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->n:Landroid/graphics/RectF;

    .line 47
    .line 48
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->getWidth()I

    .line 49
    .line 50
    .line 51
    move-result v6

    .line 52
    int-to-float v6, v6

    .line 53
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->getHeight()I

    .line 54
    .line 55
    .line 56
    move-result v7

    .line 57
    int-to-float v7, v7

    .line 58
    const/high16 v8, 0x42000000    # 32.0f

    .line 59
    .line 60
    mul-float/2addr v8, p0

    .line 61
    add-float/2addr v6, v8

    .line 62
    add-float/2addr v7, v8

    .line 63
    neg-float v8, v8

    .line 64
    invoke-virtual {v5, v8, v8, v6, v7}, Landroid/graphics/RectF;->set(FFFF)V

    .line 65
    .line 66
    .line 67
    if-eqz v2, :cond_5

    .line 68
    .line 69
    invoke-virtual {v4}, Lhwv;->getBounds()Landroid/graphics/Rect;

    .line 70
    .line 71
    .line 72
    move-result-object v2

    .line 73
    invoke-virtual {v2}, Landroid/graphics/Rect;->isEmpty()Z

    .line 74
    .line 75
    .line 76
    move-result v2

    .line 77
    if-eqz v2, :cond_4

    .line 78
    .line 79
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->getWidth()I

    .line 80
    .line 81
    .line 82
    move-result v2

    .line 83
    if-lez v2, :cond_4

    .line 84
    .line 85
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->getHeight()I

    .line 86
    .line 87
    .line 88
    move-result v2

    .line 89
    if-lez v2, :cond_4

    .line 90
    .line 91
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->getWidth()I

    .line 92
    .line 93
    .line 94
    move-result v2

    .line 95
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->getHeight()I

    .line 96
    .line 97
    .line 98
    move-result v6

    .line 99
    invoke-virtual {v4, v3, v3, v2, v6}, Lhwv;->setBounds(IIII)V

    .line 100
    .line 101
    .line 102
    iget-object v2, v0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->r:Lywd;

    .line 103
    .line 104
    iget v2, v2, Lywd;->b:I

    .line 105
    .line 106
    invoke-virtual {v4, v2}, Lhwv;->c(I)V

    .line 107
    .line 108
    .line 109
    const/high16 v2, 0x41400000    # 12.0f

    .line 110
    .line 111
    mul-float/2addr v2, p0

    .line 112
    float-to-int v2, v2

    .line 113
    invoke-virtual {v4, v2}, Lhwv;->d(I)V

    .line 114
    .line 115
    .line 116
    iget v2, v0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->h:I

    .line 117
    .line 118
    invoke-virtual {v4, v2}, Lhwv;->g(I)V

    .line 119
    .line 120
    .line 121
    :cond_4
    invoke-virtual {v4, p1, v5}, Lhwv;->a(Landroid/graphics/Canvas;Landroid/graphics/RectF;)V

    .line 122
    .line 123
    .line 124
    :cond_5
    if-eqz p2, :cond_8

    .line 125
    .line 126
    invoke-virtual {v1}, Lhwv;->getBounds()Landroid/graphics/Rect;

    .line 127
    .line 128
    .line 129
    move-result-object p2

    .line 130
    invoke-virtual {p2}, Landroid/graphics/Rect;->isEmpty()Z

    .line 131
    .line 132
    .line 133
    move-result p2

    .line 134
    if-eqz p2, :cond_6

    .line 135
    .line 136
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->getWidth()I

    .line 137
    .line 138
    .line 139
    move-result p2

    .line 140
    if-lez p2, :cond_6

    .line 141
    .line 142
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->getHeight()I

    .line 143
    .line 144
    .line 145
    move-result p2

    .line 146
    if-lez p2, :cond_6

    .line 147
    .line 148
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->getWidth()I

    .line 149
    .line 150
    .line 151
    move-result p2

    .line 152
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->getHeight()I

    .line 153
    .line 154
    .line 155
    move-result v2

    .line 156
    invoke-virtual {v1, v3, v3, p2, v2}, Lhwv;->setBounds(IIII)V

    .line 157
    .line 158
    .line 159
    iget-object p2, v0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->r:Lywd;

    .line 160
    .line 161
    iget p2, p2, Lywd;->b:I

    .line 162
    .line 163
    invoke-virtual {v1, p2}, Lhwv;->c(I)V

    .line 164
    .line 165
    .line 166
    const/high16 p2, 0x40c00000    # 6.0f

    .line 167
    .line 168
    mul-float/2addr p0, p2

    .line 169
    float-to-int p0, p0

    .line 170
    invoke-virtual {v1, p0}, Lhwv;->d(I)V

    .line 171
    .line 172
    .line 173
    :cond_6
    invoke-virtual {v1, p1, v5}, Lhwv;->a(Landroid/graphics/Canvas;Landroid/graphics/RectF;)V

    .line 174
    .line 175
    .line 176
    goto :goto_4

    .line 177
    :cond_7
    iget-object p0, p0, Lfgc;->b:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 178
    .line 179
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->b:Landroid/graphics/Paint;

    .line 180
    .line 181
    invoke-virtual {p1, p2, p0}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 182
    .line 183
    .line 184
    invoke-virtual {p1, p2, p0}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 185
    .line 186
    .line 187
    :cond_8
    :goto_4
    return-void
.end method
