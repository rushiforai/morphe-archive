.class public final synthetic Lhsb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnLayoutChangeListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Landroid/view/View;I)V
    .locals 0

    .line 1
    iput p3, p0, Lhsb;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhsb;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lhsb;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 11
    iput p3, p0, Lhsb;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lhsb;->a:Ljava/lang/Object;

    iput-object p2, p0, Lhsb;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onLayoutChange(Landroid/view/View;IIIIIIII)V
    .locals 3

    .line 1
    iget v0, p0, Lhsb;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    if-eqz v0, :cond_6

    .line 5
    .line 6
    const/4 v2, 0x1

    .line 7
    if-eq v0, v2, :cond_4

    .line 8
    .line 9
    if-eq v0, v1, :cond_3

    .line 10
    .line 11
    const/4 p1, 0x3

    .line 12
    if-eq v0, p1, :cond_2

    .line 13
    .line 14
    const/4 v1, 0x4

    .line 15
    if-eq v0, v1, :cond_0

    .line 16
    .line 17
    iget-object p1, p0, Lhsb;->b:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast p1, Lnmw;

    .line 20
    .line 21
    iget p2, p1, Lnmw;->a:F

    .line 22
    .line 23
    iget p1, p1, Lnmw;->b:F

    .line 24
    .line 25
    iget-object p0, p0, Lhsb;->a:Ljava/lang/Object;

    .line 26
    .line 27
    check-cast p0, Landroid/view/View;

    .line 28
    .line 29
    invoke-static {p0, p2, p1}, Lnne;->e(Landroid/view/View;FF)V

    .line 30
    .line 31
    .line 32
    return-void

    .line 33
    :cond_0
    sub-int/2addr p8, p6

    .line 34
    sub-int/2addr p4, p2

    .line 35
    if-ne p8, p4, :cond_1

    .line 36
    .line 37
    sub-int/2addr p9, p7

    .line 38
    sub-int/2addr p5, p3

    .line 39
    if-eq p9, p5, :cond_a

    .line 40
    .line 41
    :cond_1
    iget-object p2, p0, Lhsb;->a:Ljava/lang/Object;

    .line 42
    .line 43
    iget-object p0, p0, Lhsb;->b:Ljava/lang/Object;

    .line 44
    .line 45
    new-instance p3, Lnle;

    .line 46
    .line 47
    invoke-direct {p3, p0, p2, p1}, Lnle;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 48
    .line 49
    .line 50
    check-cast p2, Landroid/view/View;

    .line 51
    .line 52
    invoke-virtual {p2, p3}, Landroid/view/View;->post(Ljava/lang/Runnable;)Z

    .line 53
    .line 54
    .line 55
    return-void

    .line 56
    :cond_2
    iget-object p1, p0, Lhsb;->b:Ljava/lang/Object;

    .line 57
    .line 58
    check-cast p1, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointCustomizeHintView;

    .line 59
    .line 60
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointCustomizeHintView;->getHeight()I

    .line 61
    .line 62
    .line 63
    move-result p1

    .line 64
    int-to-float p1, p1

    .line 65
    iget-object p0, p0, Lhsb;->a:Ljava/lang/Object;

    .line 66
    .line 67
    check-cast p0, Landroid/view/View;

    .line 68
    .line 69
    invoke-virtual {p0, p1}, Landroid/view/View;->setTranslationY(F)V

    .line 70
    .line 71
    .line 72
    goto :goto_0

    .line 73
    :cond_3
    invoke-virtual {p1}, Landroid/view/View;->getWidth()I

    .line 74
    .line 75
    .line 76
    move-result p1

    .line 77
    if-eqz p1, :cond_a

    .line 78
    .line 79
    iget-object p1, p0, Lhsb;->b:Ljava/lang/Object;

    .line 80
    .line 81
    iget-object p0, p0, Lhsb;->a:Ljava/lang/Object;

    .line 82
    .line 83
    check-cast p0, Lkov;

    .line 84
    .line 85
    invoke-virtual {p0}, Lkov;->i()V

    .line 86
    .line 87
    .line 88
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 89
    .line 90
    .line 91
    goto :goto_0

    .line 92
    :cond_4
    if-ne p2, p6, :cond_5

    .line 93
    .line 94
    if-eq p4, p8, :cond_a

    .line 95
    .line 96
    :cond_5
    iget-object p1, p0, Lhsb;->b:Ljava/lang/Object;

    .line 97
    .line 98
    iget-object p0, p0, Lhsb;->a:Ljava/lang/Object;

    .line 99
    .line 100
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;

    .line 101
    .line 102
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->c:Landroid/support/v7/widget/RecyclerView;

    .line 103
    .line 104
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/RecyclerView;->post(Ljava/lang/Runnable;)Z

    .line 105
    .line 106
    .line 107
    goto :goto_0

    .line 108
    :cond_6
    sub-int/2addr p4, p2

    .line 109
    if-lez p4, :cond_a

    .line 110
    .line 111
    iget-object p1, p0, Lhsb;->b:Ljava/lang/Object;

    .line 112
    .line 113
    iget-object p0, p0, Lhsb;->a:Ljava/lang/Object;

    .line 114
    .line 115
    check-cast p0, Lhsn;

    .line 116
    .line 117
    invoke-virtual {p0}, Lhsn;->H()Z

    .line 118
    .line 119
    .line 120
    move-result p2

    .line 121
    check-cast p1, Lcom/google/android/material/button/MaterialButton;

    .line 122
    .line 123
    invoke-static {p1, p2}, Lhsn;->C(Lcom/google/android/material/button/MaterialButton;Z)V

    .line 124
    .line 125
    .line 126
    invoke-virtual {p1}, Lcom/google/android/material/button/MaterialButton;->getText()Ljava/lang/CharSequence;

    .line 127
    .line 128
    .line 129
    move-result-object p2

    .line 130
    const/4 p3, 0x0

    .line 131
    if-eqz p2, :cond_7

    .line 132
    .line 133
    invoke-virtual {p1}, Lcom/google/android/material/button/MaterialButton;->getPaint()Landroid/text/TextPaint;

    .line 134
    .line 135
    .line 136
    move-result-object p5

    .line 137
    invoke-interface {p2}, Ljava/lang/CharSequence;->length()I

    .line 138
    .line 139
    .line 140
    move-result p6

    .line 141
    invoke-virtual {p5, p2, p3, p6}, Landroid/text/TextPaint;->measureText(Ljava/lang/CharSequence;II)F

    .line 142
    .line 143
    .line 144
    move-result p2

    .line 145
    float-to-int p3, p2

    .line 146
    :cond_7
    iget p2, p1, Lcom/google/android/material/button/MaterialButton;->f:I

    .line 147
    .line 148
    if-gtz p2, :cond_8

    .line 149
    .line 150
    iget-object p5, p1, Lcom/google/android/material/button/MaterialButton;->d:Landroid/graphics/drawable/Drawable;

    .line 151
    .line 152
    if-eqz p5, :cond_8

    .line 153
    .line 154
    invoke-virtual {p5}, Landroid/graphics/drawable/Drawable;->getIntrinsicWidth()I

    .line 155
    .line 156
    .line 157
    move-result p2

    .line 158
    :cond_8
    add-int/2addr p3, p2

    .line 159
    iget p2, p1, Lcom/google/android/material/button/MaterialButton;->g:I

    .line 160
    .line 161
    add-int/2addr p3, p2

    .line 162
    sub-int/2addr p4, p3

    .line 163
    iget p2, p0, Lhsn;->i:I

    .line 164
    .line 165
    iget p0, p0, Lhsn;->j:I

    .line 166
    .line 167
    div-int/2addr p4, v1

    .line 168
    invoke-static {p2, p4}, Ljava/lang/Math;->max(II)I

    .line 169
    .line 170
    .line 171
    move-result p2

    .line 172
    invoke-static {p0, p4}, Ljava/lang/Math;->max(II)I

    .line 173
    .line 174
    .line 175
    move-result p0

    .line 176
    invoke-virtual {p1}, Lcom/google/android/material/button/MaterialButton;->getPaddingStart()I

    .line 177
    .line 178
    .line 179
    move-result p3

    .line 180
    if-ne p3, p2, :cond_9

    .line 181
    .line 182
    invoke-virtual {p1}, Lcom/google/android/material/button/MaterialButton;->getPaddingEnd()I

    .line 183
    .line 184
    .line 185
    move-result p3

    .line 186
    if-eq p3, p0, :cond_a

    .line 187
    .line 188
    :cond_9
    invoke-virtual {p1}, Lcom/google/android/material/button/MaterialButton;->getPaddingTop()I

    .line 189
    .line 190
    .line 191
    move-result p3

    .line 192
    invoke-virtual {p1}, Lcom/google/android/material/button/MaterialButton;->getPaddingBottom()I

    .line 193
    .line 194
    .line 195
    move-result p4

    .line 196
    invoke-virtual {p1, p2, p3, p0, p4}, Lcom/google/android/material/button/MaterialButton;->setPaddingRelative(IIII)V

    .line 197
    .line 198
    .line 199
    :cond_a
    :goto_0
    return-void
.end method
