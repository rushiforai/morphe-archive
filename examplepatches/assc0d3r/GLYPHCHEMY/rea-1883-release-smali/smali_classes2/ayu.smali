.class public abstract Layu;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field a:Landroid/util/Size;

.field public final b:Landroid/widget/FrameLayout;

.field public final c:Layp;

.field private d:Z


# direct methods
.method public constructor <init>(Landroid/widget/FrameLayout;Layp;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Layu;->d:Z

    .line 6
    .line 7
    iput-object p1, p0, Layu;->b:Landroid/widget/FrameLayout;

    .line 8
    .line 9
    iput-object p2, p0, Layu;->c:Layp;

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public abstract a()Landroid/graphics/Bitmap;
.end method

.method public abstract b()Landroid/view/View;
.end method

.method public abstract c()Lycb;
.end method

.method public abstract d()V
.end method

.method public abstract e()V
.end method

.method final f()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Layu;->d:Z

    .line 3
    .line 4
    invoke-virtual {p0}, Layu;->g()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public g()V
    .locals 6

    .line 1
    invoke-virtual {p0}, Layu;->b()Landroid/view/View;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    iget-boolean v1, p0, Layu;->d:Z

    .line 8
    .line 9
    if-eqz v1, :cond_3

    .line 10
    .line 11
    iget-object v1, p0, Layu;->c:Layp;

    .line 12
    .line 13
    iget-object p0, p0, Layu;->b:Landroid/widget/FrameLayout;

    .line 14
    .line 15
    new-instance v2, Landroid/util/Size;

    .line 16
    .line 17
    invoke-virtual {p0}, Landroid/widget/FrameLayout;->getWidth()I

    .line 18
    .line 19
    .line 20
    move-result v3

    .line 21
    invoke-virtual {p0}, Landroid/widget/FrameLayout;->getHeight()I

    .line 22
    .line 23
    .line 24
    move-result v4

    .line 25
    invoke-direct {v2, v3, v4}, Landroid/util/Size;-><init>(II)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {p0}, Landroid/widget/FrameLayout;->getLayoutDirection()I

    .line 29
    .line 30
    .line 31
    move-result p0

    .line 32
    invoke-virtual {v2}, Landroid/util/Size;->getHeight()I

    .line 33
    .line 34
    .line 35
    move-result v3

    .line 36
    const-string v4, "PreviewTransform"

    .line 37
    .line 38
    if-eqz v3, :cond_2

    .line 39
    .line 40
    invoke-virtual {v2}, Landroid/util/Size;->getWidth()I

    .line 41
    .line 42
    .line 43
    move-result v3

    .line 44
    if-eqz v3, :cond_2

    .line 45
    .line 46
    invoke-virtual {v1}, Layp;->e()Z

    .line 47
    .line 48
    .line 49
    move-result v3

    .line 50
    if-eqz v3, :cond_3

    .line 51
    .line 52
    instance-of v3, v0, Landroid/view/TextureView;

    .line 53
    .line 54
    if-eqz v3, :cond_0

    .line 55
    .line 56
    move-object v3, v0

    .line 57
    check-cast v3, Landroid/view/TextureView;

    .line 58
    .line 59
    invoke-virtual {v1}, Layp;->c()Landroid/graphics/Matrix;

    .line 60
    .line 61
    .line 62
    move-result-object v4

    .line 63
    const/4 v5, 0x0

    .line 64
    invoke-virtual {v3, v5}, Landroid/view/TextureView;->getTransform(Landroid/graphics/Matrix;)Landroid/graphics/Matrix;

    .line 65
    .line 66
    .line 67
    move-result-object v5

    .line 68
    invoke-virtual {v4, v5}, Landroid/graphics/Matrix;->equals(Ljava/lang/Object;)Z

    .line 69
    .line 70
    .line 71
    move-result v5

    .line 72
    if-nez v5, :cond_1

    .line 73
    .line 74
    invoke-virtual {v3, v4}, Landroid/view/TextureView;->setTransform(Landroid/graphics/Matrix;)V

    .line 75
    .line 76
    .line 77
    invoke-virtual {v3}, Landroid/view/TextureView;->invalidate()V

    .line 78
    .line 79
    .line 80
    goto :goto_0

    .line 81
    :cond_0
    invoke-virtual {v0}, Landroid/view/View;->getDisplay()Landroid/view/Display;

    .line 82
    .line 83
    .line 84
    move-result-object v3

    .line 85
    iget-boolean v5, v1, Layp;->h:Z

    .line 86
    .line 87
    if-eqz v5, :cond_1

    .line 88
    .line 89
    iget-boolean v5, v1, Layp;->i:Z

    .line 90
    .line 91
    if-nez v5, :cond_1

    .line 92
    .line 93
    if-eqz v3, :cond_1

    .line 94
    .line 95
    invoke-virtual {v3}, Landroid/view/Display;->getRotation()I

    .line 96
    .line 97
    .line 98
    move-result v3

    .line 99
    iget v5, v1, Layp;->e:I

    .line 100
    .line 101
    if-eq v3, v5, :cond_1

    .line 102
    .line 103
    const-string v3, "Custom rotation not supported with SurfaceView/PERFORMANCE mode."

    .line 104
    .line 105
    invoke-static {v4, v3}, Lamq;->a(Ljava/lang/String;Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    :cond_1
    :goto_0
    invoke-virtual {v1, v2, p0}, Layp;->d(Landroid/util/Size;I)Landroid/graphics/RectF;

    .line 109
    .line 110
    .line 111
    move-result-object p0

    .line 112
    const/4 v2, 0x0

    .line 113
    invoke-virtual {v0, v2}, Landroid/view/View;->setPivotX(F)V

    .line 114
    .line 115
    .line 116
    invoke-virtual {v0, v2}, Landroid/view/View;->setPivotY(F)V

    .line 117
    .line 118
    .line 119
    invoke-virtual {p0}, Landroid/graphics/RectF;->width()F

    .line 120
    .line 121
    .line 122
    move-result v2

    .line 123
    iget-object v3, v1, Layp;->a:Landroid/util/Size;

    .line 124
    .line 125
    invoke-virtual {v3}, Landroid/util/Size;->getWidth()I

    .line 126
    .line 127
    .line 128
    move-result v3

    .line 129
    int-to-float v3, v3

    .line 130
    div-float/2addr v2, v3

    .line 131
    invoke-virtual {v0, v2}, Landroid/view/View;->setScaleX(F)V

    .line 132
    .line 133
    .line 134
    invoke-virtual {p0}, Landroid/graphics/RectF;->height()F

    .line 135
    .line 136
    .line 137
    move-result v2

    .line 138
    iget-object v1, v1, Layp;->a:Landroid/util/Size;

    .line 139
    .line 140
    invoke-virtual {v1}, Landroid/util/Size;->getHeight()I

    .line 141
    .line 142
    .line 143
    move-result v1

    .line 144
    int-to-float v1, v1

    .line 145
    div-float/2addr v2, v1

    .line 146
    invoke-virtual {v0, v2}, Landroid/view/View;->setScaleY(F)V

    .line 147
    .line 148
    .line 149
    iget v1, p0, Landroid/graphics/RectF;->left:F

    .line 150
    .line 151
    invoke-virtual {v0}, Landroid/view/View;->getLeft()I

    .line 152
    .line 153
    .line 154
    move-result v2

    .line 155
    int-to-float v2, v2

    .line 156
    sub-float/2addr v1, v2

    .line 157
    invoke-virtual {v0, v1}, Landroid/view/View;->setTranslationX(F)V

    .line 158
    .line 159
    .line 160
    iget p0, p0, Landroid/graphics/RectF;->top:F

    .line 161
    .line 162
    invoke-virtual {v0}, Landroid/view/View;->getTop()I

    .line 163
    .line 164
    .line 165
    move-result v1

    .line 166
    int-to-float v1, v1

    .line 167
    sub-float/2addr p0, v1

    .line 168
    invoke-virtual {v0, p0}, Landroid/view/View;->setTranslationY(F)V

    .line 169
    .line 170
    .line 171
    goto :goto_1

    .line 172
    :cond_2
    invoke-virtual {v2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 173
    .line 174
    .line 175
    invoke-virtual {v2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 176
    .line 177
    .line 178
    move-result-object p0

    .line 179
    const-string v0, "Transform not applied due to PreviewView size: "

    .line 180
    .line 181
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 182
    .line 183
    .line 184
    move-result-object p0

    .line 185
    invoke-static {v4, p0}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 186
    .line 187
    .line 188
    :cond_3
    :goto_1
    return-void
.end method

.method public abstract h(Lanq;Lvqp;)V
.end method
