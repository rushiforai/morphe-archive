.class public final Lpue;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnTouchListener;


# instance fields
.field private final a:Lpud;

.field private b:F

.field private c:F

.field private d:F

.field private e:F

.field private f:I

.field private g:Z


# direct methods
.method public constructor <init>(Lpud;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, -0x1

    .line 5
    iput v0, p0, Lpue;->f:I

    .line 6
    .line 7
    iput-object p1, p0, Lpue;->a:Lpud;

    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final onTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z
    .locals 6

    .line 1
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    invoke-virtual {p2, v1}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    const/4 v2, -0x1

    .line 14
    const/4 v3, 0x1

    .line 15
    if-eqz v0, :cond_9

    .line 16
    .line 17
    const/4 v4, 0x0

    .line 18
    if-eq v0, v3, :cond_6

    .line 19
    .line 20
    const/4 v5, 0x2

    .line 21
    if-eq v0, v5, :cond_1

    .line 22
    .line 23
    const/4 v5, 0x3

    .line 24
    if-eq v0, v5, :cond_0

    .line 25
    .line 26
    const/4 v5, 0x5

    .line 27
    if-eq v0, v5, :cond_9

    .line 28
    .line 29
    const/4 p2, 0x6

    .line 30
    if-eq v0, p2, :cond_6

    .line 31
    .line 32
    return v3

    .line 33
    :cond_0
    iget p2, p0, Lpue;->f:I

    .line 34
    .line 35
    if-ne v1, p2, :cond_a

    .line 36
    .line 37
    iput v2, p0, Lpue;->f:I

    .line 38
    .line 39
    invoke-virtual {p1, v4}, Landroid/view/View;->setPressed(Z)V

    .line 40
    .line 41
    .line 42
    iget-object p1, p0, Lpue;->a:Lpud;

    .line 43
    .line 44
    invoke-interface {p1}, Lpud;->a()V

    .line 45
    .line 46
    .line 47
    iput-boolean v4, p0, Lpue;->g:Z

    .line 48
    .line 49
    return v3

    .line 50
    :cond_1
    iget p1, p0, Lpue;->f:I

    .line 51
    .line 52
    if-ne v1, p1, :cond_a

    .line 53
    .line 54
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getRawX()F

    .line 55
    .line 56
    .line 57
    move-result p1

    .line 58
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getRawY()F

    .line 59
    .line 60
    .line 61
    move-result p2

    .line 62
    iget-boolean v0, p0, Lpue;->g:Z

    .line 63
    .line 64
    if-nez v0, :cond_3

    .line 65
    .line 66
    iget v0, p0, Lpue;->b:F

    .line 67
    .line 68
    iget v1, p0, Lpue;->c:F

    .line 69
    .line 70
    sub-float/2addr v0, p1

    .line 71
    sub-float/2addr v1, p2

    .line 72
    invoke-static {v0}, Ljava/lang/Math;->abs(F)F

    .line 73
    .line 74
    .line 75
    move-result v0

    .line 76
    const/high16 v2, 0x41200000    # 10.0f

    .line 77
    .line 78
    cmpl-float v0, v0, v2

    .line 79
    .line 80
    invoke-static {v1}, Ljava/lang/Math;->abs(F)F

    .line 81
    .line 82
    .line 83
    move-result v1

    .line 84
    if-gtz v0, :cond_2

    .line 85
    .line 86
    cmpl-float v0, v1, v2

    .line 87
    .line 88
    if-lez v0, :cond_3

    .line 89
    .line 90
    :cond_2
    iget-object v0, p0, Lpue;->a:Lpud;

    .line 91
    .line 92
    invoke-interface {v0}, Lpud;->e()V

    .line 93
    .line 94
    .line 95
    iput-boolean v3, p0, Lpue;->g:Z

    .line 96
    .line 97
    :cond_3
    const/4 v0, 0x0

    .line 98
    cmpg-float v1, p2, v0

    .line 99
    .line 100
    if-gez v1, :cond_4

    .line 101
    .line 102
    iget p2, p0, Lpue;->e:F

    .line 103
    .line 104
    :cond_4
    cmpg-float v0, p1, v0

    .line 105
    .line 106
    if-gez v0, :cond_5

    .line 107
    .line 108
    iget p1, p0, Lpue;->d:F

    .line 109
    .line 110
    :cond_5
    iget-boolean v0, p0, Lpue;->g:Z

    .line 111
    .line 112
    if-eqz v0, :cond_a

    .line 113
    .line 114
    iget v0, p0, Lpue;->d:F

    .line 115
    .line 116
    sub-float v0, p1, v0

    .line 117
    .line 118
    iget v1, p0, Lpue;->e:F

    .line 119
    .line 120
    sub-float v1, p2, v1

    .line 121
    .line 122
    iget-object v2, p0, Lpue;->a:Lpud;

    .line 123
    .line 124
    float-to-int v0, v0

    .line 125
    float-to-int v1, v1

    .line 126
    invoke-interface {v2, v0, v1}, Lpud;->d(II)V

    .line 127
    .line 128
    .line 129
    iput p1, p0, Lpue;->d:F

    .line 130
    .line 131
    iput p2, p0, Lpue;->e:F

    .line 132
    .line 133
    goto :goto_1

    .line 134
    :cond_6
    iget p2, p0, Lpue;->f:I

    .line 135
    .line 136
    if-ne v1, p2, :cond_a

    .line 137
    .line 138
    iput v2, p0, Lpue;->f:I

    .line 139
    .line 140
    invoke-virtual {p1, v4}, Landroid/view/View;->setPressed(Z)V

    .line 141
    .line 142
    .line 143
    iget-boolean p2, p0, Lpue;->g:Z

    .line 144
    .line 145
    iget-object v0, p0, Lpue;->a:Lpud;

    .line 146
    .line 147
    if-eqz p2, :cond_7

    .line 148
    .line 149
    invoke-interface {v0}, Lpud;->c()V

    .line 150
    .line 151
    .line 152
    goto :goto_0

    .line 153
    :cond_7
    invoke-interface {v0}, Lpud;->f()Z

    .line 154
    .line 155
    .line 156
    move-result p2

    .line 157
    if-nez p2, :cond_8

    .line 158
    .line 159
    invoke-virtual {p1}, Landroid/view/View;->performClick()Z

    .line 160
    .line 161
    .line 162
    :cond_8
    :goto_0
    iput-boolean v4, p0, Lpue;->g:Z

    .line 163
    .line 164
    goto :goto_1

    .line 165
    :cond_9
    iget v0, p0, Lpue;->f:I

    .line 166
    .line 167
    if-ne v0, v2, :cond_a

    .line 168
    .line 169
    invoke-virtual {p1, v3}, Landroid/view/View;->setPressed(Z)V

    .line 170
    .line 171
    .line 172
    iget-object p1, p0, Lpue;->a:Lpud;

    .line 173
    .line 174
    invoke-interface {p1}, Lpud;->b()V

    .line 175
    .line 176
    .line 177
    iput v1, p0, Lpue;->f:I

    .line 178
    .line 179
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getRawX()F

    .line 180
    .line 181
    .line 182
    move-result p1

    .line 183
    iput p1, p0, Lpue;->b:F

    .line 184
    .line 185
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getRawY()F

    .line 186
    .line 187
    .line 188
    move-result p1

    .line 189
    iput p1, p0, Lpue;->c:F

    .line 190
    .line 191
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getRawX()F

    .line 192
    .line 193
    .line 194
    move-result p1

    .line 195
    iput p1, p0, Lpue;->d:F

    .line 196
    .line 197
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getRawY()F

    .line 198
    .line 199
    .line 200
    move-result p1

    .line 201
    iput p1, p0, Lpue;->e:F

    .line 202
    .line 203
    :cond_a
    :goto_1
    return v3
.end method
