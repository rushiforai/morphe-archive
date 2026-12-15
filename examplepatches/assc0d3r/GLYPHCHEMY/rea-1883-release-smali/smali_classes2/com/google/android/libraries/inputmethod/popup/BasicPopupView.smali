.class public Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;
.super Lqvz;
.source "PG"


# instance fields
.field private c:Lqey;

.field private d:Landroid/widget/TextView;

.field private e:Landroid/widget/ImageView;

.field private f:Z

.field private g:Z

.field private h:Z

.field private i:Landroid/view/View;


# direct methods
.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Lqvz;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    .line 2
    .line 3
    .line 4
    const/4 p1, 0x1

    .line 5
    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->f:Z

    .line 6
    .line 7
    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->g:Z

    .line 8
    .line 9
    const/4 p1, 0x0

    .line 10
    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->h:Z

    .line 11
    .line 12
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V
    .locals 0

    .line 13
    invoke-direct {p0, p1, p2, p3}, Lqvz;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    const/4 p1, 0x1

    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->f:Z

    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->g:Z

    const/4 p1, 0x0

    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->h:Z

    return-void
.end method


# virtual methods
.method public final a(FFZ)Lqey;
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->c:Lqey;

    .line 2
    .line 3
    return-object p0
.end method

.method public b(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Landroid/view/View;FFLcom/google/android/libraries/inputmethod/metadata/ActionDef;[IZ)Lqey;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lqvz;->e()V

    .line 2
    .line 3
    .line 4
    const/4 p1, 0x0

    .line 5
    if-eqz p5, :cond_9

    .line 6
    .line 7
    invoke-virtual {p5}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->d()Z

    .line 8
    .line 9
    .line 10
    move-result p2

    .line 11
    if-eqz p2, :cond_9

    .line 12
    .line 13
    iget-object p2, p5, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->d:Lwyx;

    .line 14
    .line 15
    const/4 p3, 0x0

    .line 16
    invoke-virtual {p2, p3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object p2

    .line 20
    check-cast p2, Lqey;

    .line 21
    .line 22
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->c:Lqey;

    .line 23
    .line 24
    invoke-virtual {p5, p3}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->a(I)I

    .line 25
    .line 26
    .line 27
    move-result p2

    .line 28
    invoke-virtual {p5, p3}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c(I)Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object p4

    .line 32
    iget-object p5, p5, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 33
    .line 34
    sget-object v0, Lqdz;->b:Lqdz;

    .line 35
    .line 36
    const/4 v1, 0x1

    .line 37
    if-ne p5, v0, :cond_0

    .line 38
    .line 39
    move p5, v1

    .line 40
    goto :goto_0

    .line 41
    :cond_0
    move p5, p3

    .line 42
    :goto_0
    iput-boolean p5, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->h:Z

    .line 43
    .line 44
    const/16 p5, 0x8

    .line 45
    .line 46
    if-eqz p2, :cond_3

    .line 47
    .line 48
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->d:Landroid/widget/TextView;

    .line 49
    .line 50
    if-eqz p1, :cond_1

    .line 51
    .line 52
    iget-boolean p4, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->f:Z

    .line 53
    .line 54
    if-nez p4, :cond_1

    .line 55
    .line 56
    invoke-virtual {p1, p5}, Landroid/widget/TextView;->setVisibility(I)V

    .line 57
    .line 58
    .line 59
    iput-boolean v1, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->f:Z

    .line 60
    .line 61
    :cond_1
    iget-boolean p1, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->h:Z

    .line 62
    .line 63
    iget-object p4, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->e:Landroid/widget/ImageView;

    .line 64
    .line 65
    if-eqz p4, :cond_6

    .line 66
    .line 67
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->isPressed()Z

    .line 68
    .line 69
    .line 70
    move-result p4

    .line 71
    if-eq p1, p4, :cond_2

    .line 72
    .line 73
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->setPressed(Z)V

    .line 74
    .line 75
    .line 76
    :cond_2
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->getContext()Landroid/content/Context;

    .line 77
    .line 78
    .line 79
    move-result-object p1

    .line 80
    iget-object p4, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->e:Landroid/widget/ImageView;

    .line 81
    .line 82
    invoke-static {p1}, Lpjh;->aD(Landroid/content/Context;)Lnin;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    invoke-static {p1, p2}, Lslx;->g(Landroid/content/Context;I)I

    .line 87
    .line 88
    .line 89
    move-result p1

    .line 90
    invoke-interface {v0, p1}, Lnin;->g(I)Landroid/graphics/drawable/Drawable;

    .line 91
    .line 92
    .line 93
    move-result-object p1

    .line 94
    invoke-virtual {p4, p1}, Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 95
    .line 96
    .line 97
    iget-boolean p1, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->g:Z

    .line 98
    .line 99
    if-eqz p1, :cond_6

    .line 100
    .line 101
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->e:Landroid/widget/ImageView;

    .line 102
    .line 103
    invoke-virtual {p1, p3}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 104
    .line 105
    .line 106
    iput-boolean p3, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->g:Z

    .line 107
    .line 108
    goto :goto_1

    .line 109
    :cond_3
    if-eqz p4, :cond_6

    .line 110
    .line 111
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->e:Landroid/widget/ImageView;

    .line 112
    .line 113
    if-eqz p2, :cond_4

    .line 114
    .line 115
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->g:Z

    .line 116
    .line 117
    if-nez v0, :cond_4

    .line 118
    .line 119
    invoke-virtual {p2, p1}, Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 120
    .line 121
    .line 122
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->e:Landroid/widget/ImageView;

    .line 123
    .line 124
    invoke-virtual {p1, p5}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 125
    .line 126
    .line 127
    iput-boolean v1, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->g:Z

    .line 128
    .line 129
    :cond_4
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->a:Lqwt;

    .line 130
    .line 131
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->c:Lqey;

    .line 132
    .line 133
    iget-object p2, p2, Lqey;->d:Lqex;

    .line 134
    .line 135
    invoke-virtual {p1, p4, p2}, Lqwt;->a(Ljava/lang/String;Lqex;)Ljava/lang/CharSequence;

    .line 136
    .line 137
    .line 138
    move-result-object p1

    .line 139
    iget-boolean p2, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->h:Z

    .line 140
    .line 141
    iget-object p4, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->d:Landroid/widget/TextView;

    .line 142
    .line 143
    if-eqz p4, :cond_6

    .line 144
    .line 145
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->isPressed()Z

    .line 146
    .line 147
    .line 148
    move-result p4

    .line 149
    if-eq p2, p4, :cond_5

    .line 150
    .line 151
    invoke-virtual {p0, p2}, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->setPressed(Z)V

    .line 152
    .line 153
    .line 154
    :cond_5
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->d:Landroid/widget/TextView;

    .line 155
    .line 156
    invoke-virtual {p2, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 157
    .line 158
    .line 159
    iget-boolean p1, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->f:Z

    .line 160
    .line 161
    if-eqz p1, :cond_6

    .line 162
    .line 163
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->d:Landroid/widget/TextView;

    .line 164
    .line 165
    invoke-virtual {p1, p3}, Landroid/widget/TextView;->setVisibility(I)V

    .line 166
    .line 167
    .line 168
    iput-boolean p3, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->f:Z

    .line 169
    .line 170
    :cond_6
    :goto_1
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->i:Landroid/view/View;

    .line 171
    .line 172
    if-eqz p1, :cond_8

    .line 173
    .line 174
    if-ne v1, p7, :cond_7

    .line 175
    .line 176
    move p5, p3

    .line 177
    :cond_7
    invoke-virtual {p1, p5}, Landroid/view/View;->setVisibility(I)V

    .line 178
    .line 179
    .line 180
    :cond_8
    const/4 p1, 0x2

    .line 181
    const/16 p2, 0x1013

    .line 182
    .line 183
    aput p2, p6, p1

    .line 184
    .line 185
    aput p3, p6, p3

    .line 186
    .line 187
    aput p3, p6, v1

    .line 188
    .line 189
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->c:Lqey;

    .line 190
    .line 191
    :cond_9
    return-object p1
.end method

.method public final g()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->h:Z

    .line 2
    .line 3
    return p0
.end method

.method protected onFinishInflate()V
    .locals 1

    .line 1
    invoke-super {p0}, Lqvz;->onFinishInflate()V

    .line 2
    .line 3
    .line 4
    const v0, 0x7f0b070f

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->findViewById(I)Landroid/view/View;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Landroid/widget/TextView;

    .line 12
    .line 13
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->d:Landroid/widget/TextView;

    .line 14
    .line 15
    const v0, 0x7f0b070e

    .line 16
    .line 17
    .line 18
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->findViewById(I)Landroid/view/View;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Landroid/widget/ImageView;

    .line 23
    .line 24
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->e:Landroid/widget/ImageView;

    .line 25
    .line 26
    const v0, 0x7f0b070b

    .line 27
    .line 28
    .line 29
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->findViewById(I)Landroid/view/View;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/popup/BasicPopupView;->i:Landroid/view/View;

    .line 34
    .line 35
    return-void
.end method
