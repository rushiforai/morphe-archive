.class public final synthetic Lfgb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/animation/ValueAnimator$AnimatorUpdateListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:F

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;FI)V
    .locals 0

    .line 1
    iput p3, p0, Lfgb;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfgb;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput p2, p0, Lfgb;->a:F

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final onAnimationUpdate(Landroid/animation/ValueAnimator;)V
    .locals 4

    .line 1
    iget v0, p0, Lfgb;->$cid:I

    .line 2
    .line 3
    const/high16 v1, -0x3ee00000    # -10.0f

    .line 4
    .line 5
    const/16 v2, 0x21

    .line 6
    .line 7
    if-eqz v0, :cond_4

    .line 8
    .line 9
    const/4 v3, 0x1

    .line 10
    if-eq v0, v3, :cond_2

    .line 11
    .line 12
    const/4 v1, 0x2

    .line 13
    if-eq v0, v1, :cond_0

    .line 14
    .line 15
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedFraction()F

    .line 16
    .line 17
    .line 18
    move-result p1

    .line 19
    iget v0, p0, Lfgb;->a:F

    .line 20
    .line 21
    iget-object p0, p0, Lfgb;->b:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast p0, Lhhw;

    .line 24
    .line 25
    invoke-virtual {p0, v0, p1}, Lhhw;->h(FF)F

    .line 26
    .line 27
    .line 28
    move-result p1

    .line 29
    iget-object p0, p0, Lhhw;->h:Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingOverlayView;

    .line 30
    .line 31
    if-eqz p0, :cond_6

    .line 32
    .line 33
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/handwriting/keyboard/HandwritingOverlayView;->b:Landroid/widget/ImageView;

    .line 34
    .line 35
    if-eqz p0, :cond_6

    .line 36
    .line 37
    invoke-virtual {p0, p1}, Landroid/widget/ImageView;->setTranslationX(F)V

    .line 38
    .line 39
    .line 40
    return-void

    .line 41
    :cond_0
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    check-cast p1, Ljava/lang/Float;

    .line 46
    .line 47
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 48
    .line 49
    .line 50
    move-result p1

    .line 51
    iget v0, p0, Lfgb;->a:F

    .line 52
    .line 53
    const/high16 v1, -0x3f200000    # -7.0f

    .line 54
    .line 55
    mul-float/2addr v0, v1

    .line 56
    mul-float/2addr p1, v0

    .line 57
    iget-object p0, p0, Lfgb;->b:Ljava/lang/Object;

    .line 58
    .line 59
    check-cast p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 60
    .line 61
    float-to-int p1, p1

    .line 62
    iput p1, p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->p:I

    .line 63
    .line 64
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 65
    .line 66
    if-lt p1, v2, :cond_1

    .line 67
    .line 68
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->d:Lhwv;

    .line 69
    .line 70
    if-eqz p1, :cond_1

    .line 71
    .line 72
    iget v0, p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->p:I

    .line 73
    .line 74
    invoke-virtual {p1, v0}, Lhwv;->g(I)V

    .line 75
    .line 76
    .line 77
    :cond_1
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->invalidate()V

    .line 78
    .line 79
    .line 80
    goto :goto_0

    .line 81
    :cond_2
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object p1

    .line 85
    check-cast p1, Ljava/lang/Float;

    .line 86
    .line 87
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 88
    .line 89
    .line 90
    move-result p1

    .line 91
    iget v0, p0, Lfgb;->a:F

    .line 92
    .line 93
    mul-float/2addr v0, v1

    .line 94
    mul-float/2addr v0, p1

    .line 95
    const/high16 v1, 0x43480000    # 200.0f

    .line 96
    .line 97
    mul-float/2addr p1, v1

    .line 98
    iget-object p0, p0, Lfgb;->b:Ljava/lang/Object;

    .line 99
    .line 100
    invoke-static {p1}, Ljava/lang/Math;->round(F)I

    .line 101
    .line 102
    .line 103
    move-result p1

    .line 104
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 105
    .line 106
    if-lt v1, v2, :cond_3

    .line 107
    .line 108
    move-object v1, p0

    .line 109
    check-cast v1, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 110
    .line 111
    iget-object v1, v1, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->d:Lhwv;

    .line 112
    .line 113
    if-eqz v1, :cond_3

    .line 114
    .line 115
    float-to-int v0, v0

    .line 116
    invoke-virtual {v1, v0}, Lhwv;->g(I)V

    .line 117
    .line 118
    .line 119
    invoke-virtual {v1, p1}, Lhwv;->setAlpha(I)V

    .line 120
    .line 121
    .line 122
    :cond_3
    check-cast p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 123
    .line 124
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->invalidate()V

    .line 125
    .line 126
    .line 127
    goto :goto_0

    .line 128
    :cond_4
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object p1

    .line 132
    check-cast p1, Ljava/lang/Float;

    .line 133
    .line 134
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 135
    .line 136
    .line 137
    move-result p1

    .line 138
    const/high16 v0, 0x40e00000    # 7.0f

    .line 139
    .line 140
    mul-float/2addr p1, v0

    .line 141
    iget-object v0, p0, Lfgb;->b:Ljava/lang/Object;

    .line 142
    .line 143
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 144
    .line 145
    if-lt v3, v2, :cond_5

    .line 146
    .line 147
    move-object v2, v0

    .line 148
    check-cast v2, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 149
    .line 150
    iget-object v2, v2, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->d:Lhwv;

    .line 151
    .line 152
    if-eqz v2, :cond_5

    .line 153
    .line 154
    add-float/2addr p1, v1

    .line 155
    iget p0, p0, Lfgb;->a:F

    .line 156
    .line 157
    mul-float/2addr p1, p0

    .line 158
    float-to-int p0, p1

    .line 159
    invoke-virtual {v2, p0}, Lhwv;->g(I)V

    .line 160
    .line 161
    .line 162
    const/16 p0, 0xff

    .line 163
    .line 164
    invoke-virtual {v2, p0}, Lhwv;->setAlpha(I)V

    .line 165
    .line 166
    .line 167
    :cond_5
    check-cast v0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 168
    .line 169
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->invalidate()V

    .line 170
    .line 171
    .line 172
    :cond_6
    :goto_0
    return-void
.end method
