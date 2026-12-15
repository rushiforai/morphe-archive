.class public final Lofo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loiq;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljvq;I)V
    .locals 0

    .line 1
    iput p2, p0, Lofo;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lofo;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lofs;I)V
    .locals 0

    .line 12
    iput p2, p0, Lofo;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lofo;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Loge;I)V
    .locals 0

    .line 13
    iput p2, p0, Lofo;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lofo;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Loiv;I)V
    .locals 0

    .line 14
    iput p2, p0, Lofo;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lofo;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 5

    .line 1
    iget v0, p0, Lofo;->$cid:I

    .line 2
    .line 3
    const-string v1, "Clicked view is not EmojiView: %s"

    .line 4
    .line 5
    const-string v2, "onClick"

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    if-eqz v0, :cond_4

    .line 9
    .line 10
    const/4 v4, 0x1

    .line 11
    if-eq v0, v4, :cond_3

    .line 12
    .line 13
    const/4 v4, 0x2

    .line 14
    if-eq v0, v4, :cond_1

    .line 15
    .line 16
    instance-of v0, p1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 17
    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    move-object v0, p1

    .line 21
    check-cast v0, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 22
    .line 23
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    invoke-interface {v1, p1, v3}, Lpxm;->d(Landroid/view/View;I)V

    .line 28
    .line 29
    .line 30
    iget-object p0, p0, Lofo;->a:Ljava/lang/Object;

    .line 31
    .line 32
    iget-object p1, v0, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->c:Loip;

    .line 33
    .line 34
    check-cast p0, Loiv;

    .line 35
    .line 36
    iget-object p0, p0, Loiv;->b:Loiw;

    .line 37
    .line 38
    invoke-interface {p0, p1}, Loiw;->w(Loip;)V

    .line 39
    .line 40
    .line 41
    return-void

    .line 42
    :cond_0
    sget-object p0, Loiv;->a:Lxhg;

    .line 43
    .line 44
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    check-cast p0, Lxhd;

    .line 49
    .line 50
    const/16 v0, 0x4c

    .line 51
    .line 52
    const-string v3, "EmojiListHolderController.java"

    .line 53
    .line 54
    const-string v4, "com/google/android/libraries/inputmethod/emoji/widget/EmojiListHolderController$1"

    .line 55
    .line 56
    invoke-interface {p0, v4, v2, v0, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    check-cast p0, Lxhd;

    .line 61
    .line 62
    invoke-interface {p0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    return-void

    .line 66
    :cond_1
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    invoke-interface {v0, p1, v3}, Lpxm;->d(Landroid/view/View;I)V

    .line 71
    .line 72
    .line 73
    instance-of v0, p1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 74
    .line 75
    if-eqz v0, :cond_2

    .line 76
    .line 77
    check-cast p1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 78
    .line 79
    iget-object p0, p0, Lofo;->a:Ljava/lang/Object;

    .line 80
    .line 81
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->c:Loip;

    .line 82
    .line 83
    check-cast p0, Loge;

    .line 84
    .line 85
    iget-object p0, p0, Loge;->y:Logd;

    .line 86
    .line 87
    invoke-interface {p0, p1}, Logd;->F(Loip;)V

    .line 88
    .line 89
    .line 90
    goto :goto_0

    .line 91
    :cond_2
    sget-object p0, Loge;->a:Lxhg;

    .line 92
    .line 93
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    check-cast p0, Lxhd;

    .line 98
    .line 99
    const/16 v0, 0x114

    .line 100
    .line 101
    const-string v3, "EmojiPickerController.java"

    .line 102
    .line 103
    const-string v4, "com/google/android/libraries/inputmethod/emoji/picker/EmojiPickerController$2"

    .line 104
    .line 105
    invoke-interface {p0, v4, v2, v0, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    check-cast p0, Lxhd;

    .line 110
    .line 111
    invoke-interface {p0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 112
    .line 113
    .line 114
    goto :goto_0

    .line 115
    :cond_3
    instance-of v0, p1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 116
    .line 117
    if-eqz v0, :cond_6

    .line 118
    .line 119
    check-cast p1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 120
    .line 121
    iget-object p0, p0, Lofo;->a:Ljava/lang/Object;

    .line 122
    .line 123
    check-cast p0, Ljvq;

    .line 124
    .line 125
    iget-object v0, p0, Ljvq;->s:Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 126
    .line 127
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 128
    .line 129
    .line 130
    move-result-object v1

    .line 131
    invoke-interface {v1, v0, v3}, Lpxm;->d(Landroid/view/View;I)V

    .line 132
    .line 133
    .line 134
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->c:Loip;

    .line 135
    .line 136
    iget-object p1, p1, Loip;->b:Ljava/lang/String;

    .line 137
    .line 138
    iget-object p0, p0, Ljvq;->t:Ljvv;

    .line 139
    .line 140
    iget-object p0, p0, Ljvv;->f:Ljwb;

    .line 141
    .line 142
    invoke-virtual {p0, p1, v3}, Ljwb;->a(Ljava/lang/String;Z)V

    .line 143
    .line 144
    .line 145
    goto :goto_0

    .line 146
    :cond_4
    instance-of v0, p1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 147
    .line 148
    if-eqz v0, :cond_5

    .line 149
    .line 150
    move-object v0, p1

    .line 151
    check-cast v0, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 152
    .line 153
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 154
    .line 155
    .line 156
    move-result-object v1

    .line 157
    invoke-interface {v1, p1, v3}, Lpxm;->d(Landroid/view/View;I)V

    .line 158
    .line 159
    .line 160
    iget-object p0, p0, Lofo;->a:Ljava/lang/Object;

    .line 161
    .line 162
    iget-object p1, v0, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->c:Loip;

    .line 163
    .line 164
    iget-object p1, p1, Loip;->b:Ljava/lang/String;

    .line 165
    .line 166
    invoke-static {p1}, Lnrp;->m(Ljava/lang/String;)Loit;

    .line 167
    .line 168
    .line 169
    move-result-object p1

    .line 170
    check-cast p0, Lofs;

    .line 171
    .line 172
    iget-object v1, p0, Lofs;->h:Loew;

    .line 173
    .line 174
    invoke-static {v1, p1}, Lrfl;->w(Loev;Loit;)V

    .line 175
    .line 176
    .line 177
    iget-object p1, v0, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->c:Loip;

    .line 178
    .line 179
    iget-object p0, p0, Lofs;->e:Lofq;

    .line 180
    .line 181
    invoke-interface {p0, p1}, Lofq;->F(Loip;)V

    .line 182
    .line 183
    .line 184
    goto :goto_0

    .line 185
    :cond_5
    sget-object p0, Lofs;->a:Lxhg;

    .line 186
    .line 187
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 188
    .line 189
    .line 190
    move-result-object p0

    .line 191
    check-cast p0, Lxhd;

    .line 192
    .line 193
    const/16 v0, 0x4a

    .line 194
    .line 195
    const-string v3, "EmojiListController.java"

    .line 196
    .line 197
    const-string v4, "com/google/android/libraries/inputmethod/emoji/picker/EmojiListController$1"

    .line 198
    .line 199
    invoke-interface {p0, v4, v2, v0, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 200
    .line 201
    .line 202
    move-result-object p0

    .line 203
    check-cast p0, Lxhd;

    .line 204
    .line 205
    invoke-interface {p0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 206
    .line 207
    .line 208
    :cond_6
    :goto_0
    return-void
.end method

.method public final onHover(Landroid/view/View;Landroid/view/MotionEvent;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final onLongClick(Landroid/view/View;)Z
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget v2, v0, Lofo;->$cid:I

    .line 6
    .line 7
    const-string v3, "onLongClick"

    .line 8
    .line 9
    const/4 v4, 0x2

    .line 10
    const/4 v5, 0x0

    .line 11
    const/4 v6, 0x1

    .line 12
    if-eqz v2, :cond_5

    .line 13
    .line 14
    if-eq v2, v6, :cond_4

    .line 15
    .line 16
    if-eq v2, v4, :cond_3

    .line 17
    .line 18
    instance-of v2, v1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 19
    .line 20
    if-eqz v2, :cond_2

    .line 21
    .line 22
    move-object v8, v1

    .line 23
    check-cast v8, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 24
    .line 25
    iget-object v1, v8, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->c:Loip;

    .line 26
    .line 27
    iget-object v10, v1, Loip;->f:Lwyx;

    .line 28
    .line 29
    move-object v2, v10

    .line 30
    check-cast v2, Lxed;

    .line 31
    .line 32
    iget v2, v2, Lxed;->d:I

    .line 33
    .line 34
    if-le v2, v6, :cond_b

    .line 35
    .line 36
    iget-boolean v1, v1, Loip;->g:Z

    .line 37
    .line 38
    if-nez v1, :cond_b

    .line 39
    .line 40
    iget-object v0, v0, Lofo;->a:Ljava/lang/Object;

    .line 41
    .line 42
    move-object v1, v0

    .line 43
    check-cast v1, Loiv;

    .line 44
    .line 45
    iget-object v2, v1, Loiv;->d:Landroid/view/View;

    .line 46
    .line 47
    const/high16 v3, 0x3f800000    # 1.0f

    .line 48
    .line 49
    if-eqz v2, :cond_0

    .line 50
    .line 51
    invoke-virtual {v2}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 52
    .line 53
    .line 54
    move-result-object v7

    .line 55
    iget v7, v7, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 56
    .line 57
    if-lez v7, :cond_0

    .line 58
    .line 59
    invoke-virtual {v2}, Landroid/view/View;->getWidth()I

    .line 60
    .line 61
    .line 62
    move-result v3

    .line 63
    int-to-float v3, v3

    .line 64
    invoke-virtual {v2}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 65
    .line 66
    .line 67
    move-result-object v7

    .line 68
    iget v7, v7, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 69
    .line 70
    int-to-float v7, v7

    .line 71
    div-float/2addr v3, v7

    .line 72
    :cond_0
    move v12, v3

    .line 73
    invoke-virtual {v1}, Loiv;->b()V

    .line 74
    .line 75
    .line 76
    iget-object v7, v1, Loiv;->f:Logv;

    .line 77
    .line 78
    invoke-virtual {v7}, Logv;->b()V

    .line 79
    .line 80
    .line 81
    new-array v3, v4, [I

    .line 82
    .line 83
    if-eqz v2, :cond_1

    .line 84
    .line 85
    invoke-virtual {v2, v3}, Landroid/view/View;->getLocationInWindow([I)V

    .line 86
    .line 87
    .line 88
    aget v1, v3, v5

    .line 89
    .line 90
    invoke-virtual {v2}, Landroid/view/View;->getWidth()I

    .line 91
    .line 92
    .line 93
    move-result v2

    .line 94
    add-int/2addr v1, v2

    .line 95
    aput v1, v3, v6

    .line 96
    .line 97
    goto :goto_0

    .line 98
    :cond_1
    aput v5, v3, v5

    .line 99
    .line 100
    iget-object v1, v1, Loiv;->c:Landroid/content/Context;

    .line 101
    .line 102
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 103
    .line 104
    .line 105
    move-result-object v1

    .line 106
    invoke-virtual {v1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 107
    .line 108
    .line 109
    move-result-object v1

    .line 110
    iget v1, v1, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 111
    .line 112
    aput v1, v3, v6

    .line 113
    .line 114
    :goto_0
    invoke-virtual {v8}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->getWidth()I

    .line 115
    .line 116
    .line 117
    move-result v13

    .line 118
    invoke-virtual {v8}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->getHeight()I

    .line 119
    .line 120
    .line 121
    move-result v14

    .line 122
    invoke-virtual {v8}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->getParent()Landroid/view/ViewParent;

    .line 123
    .line 124
    .line 125
    move-result-object v1

    .line 126
    if-eqz v1, :cond_9

    .line 127
    .line 128
    invoke-virtual {v8}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->getParent()Landroid/view/ViewParent;

    .line 129
    .line 130
    .line 131
    move-result-object v1

    .line 132
    move-object v9, v1

    .line 133
    check-cast v9, Landroid/view/View;

    .line 134
    .line 135
    new-instance v11, Ljkq;

    .line 136
    .line 137
    const/4 v1, 0x5

    .line 138
    invoke-direct {v11, v0, v1}, Ljkq;-><init>(Ljava/lang/Object;I)V

    .line 139
    .line 140
    .line 141
    iget v15, v8, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->a:F

    .line 142
    .line 143
    aget v16, v3, v5

    .line 144
    .line 145
    aget v17, v3, v6

    .line 146
    .line 147
    iget-object v0, v8, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->c:Loip;

    .line 148
    .line 149
    const/16 v19, 0x0

    .line 150
    .line 151
    move-object/from16 v18, v0

    .line 152
    .line 153
    invoke-virtual/range {v7 .. v19}, Logv;->f(Landroid/view/View;Landroid/view/View;Lwyx;Landroid/widget/PopupWindow$OnDismissListener;FIIFIILoip;Ljava/lang/CharSequence;)V

    .line 154
    .line 155
    .line 156
    goto/16 :goto_1

    .line 157
    .line 158
    :cond_2
    sget-object v0, Loiv;->a:Lxhg;

    .line 159
    .line 160
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 161
    .line 162
    .line 163
    move-result-object v0

    .line 164
    check-cast v0, Lxhd;

    .line 165
    .line 166
    const/16 v2, 0x63

    .line 167
    .line 168
    const-string v4, "EmojiListHolderController.java"

    .line 169
    .line 170
    const-string v6, "com/google/android/libraries/inputmethod/emoji/widget/EmojiListHolderController$1"

    .line 171
    .line 172
    invoke-interface {v0, v6, v3, v2, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    check-cast v0, Lxhd;

    .line 177
    .line 178
    const-string v2, "Clicked view is not EmojiView: %s"

    .line 179
    .line 180
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 181
    .line 182
    .line 183
    return v5

    .line 184
    :cond_3
    iget-object v0, v0, Lofo;->a:Ljava/lang/Object;

    .line 185
    .line 186
    check-cast v0, Loge;

    .line 187
    .line 188
    iget-object v0, v0, Loge;->y:Logd;

    .line 189
    .line 190
    invoke-interface {v0, v1}, Logd;->I(Landroid/view/View;)Z

    .line 191
    .line 192
    .line 193
    move-result v5

    .line 194
    return v5

    .line 195
    :cond_4
    iget-object v0, v0, Lofo;->a:Ljava/lang/Object;

    .line 196
    .line 197
    check-cast v0, Ljvq;

    .line 198
    .line 199
    invoke-virtual {v0, v1}, Ljvq;->J(Landroid/view/View;)Z

    .line 200
    .line 201
    .line 202
    move-result v5

    .line 203
    return v5

    .line 204
    :cond_5
    instance-of v2, v1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 205
    .line 206
    if-eqz v2, :cond_8

    .line 207
    .line 208
    move-object v8, v1

    .line 209
    check-cast v8, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 210
    .line 211
    iget-object v10, v8, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->b:Lwyx;

    .line 212
    .line 213
    invoke-virtual {v10}, Lwyx;->isEmpty()Z

    .line 214
    .line 215
    .line 216
    move-result v2

    .line 217
    iget-object v0, v0, Lofo;->a:Ljava/lang/Object;

    .line 218
    .line 219
    if-eqz v2, :cond_6

    .line 220
    .line 221
    check-cast v0, Lofs;

    .line 222
    .line 223
    iget-object v0, v0, Lofs;->e:Lofq;

    .line 224
    .line 225
    invoke-interface {v0, v1}, Lofq;->I(Landroid/view/View;)Z

    .line 226
    .line 227
    .line 228
    move-result v5

    .line 229
    return v5

    .line 230
    :cond_6
    invoke-virtual {v8}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->getParent()Landroid/view/ViewParent;

    .line 231
    .line 232
    .line 233
    move-result-object v2

    .line 234
    if-eqz v2, :cond_7

    .line 235
    .line 236
    move-object v2, v0

    .line 237
    check-cast v2, Lofs;

    .line 238
    .line 239
    iget-object v3, v2, Lofs;->b:Landroid/content/Context;

    .line 240
    .line 241
    invoke-static {v3}, Lmrb;->b(Landroid/content/Context;)Lmrb;

    .line 242
    .line 243
    .line 244
    move-result-object v7

    .line 245
    const v9, 0x7f140859

    .line 246
    .line 247
    .line 248
    invoke-virtual {v7, v3, v9}, Lmrb;->e(Landroid/content/Context;I)V

    .line 249
    .line 250
    .line 251
    iget-object v7, v2, Lofs;->i:Logv;

    .line 252
    .line 253
    invoke-virtual {v7}, Logv;->b()V

    .line 254
    .line 255
    .line 256
    new-array v3, v4, [I

    .line 257
    .line 258
    iget-object v4, v2, Lofs;->d:Landroid/support/v7/widget/RecyclerView;

    .line 259
    .line 260
    invoke-virtual {v4, v3}, Landroid/support/v7/widget/RecyclerView;->getLocationInWindow([I)V

    .line 261
    .line 262
    .line 263
    aget v9, v3, v5

    .line 264
    .line 265
    invoke-virtual {v4}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 266
    .line 267
    .line 268
    move-result v4

    .line 269
    add-int/2addr v9, v4

    .line 270
    aput v9, v3, v6

    .line 271
    .line 272
    invoke-virtual {v8}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->getWidth()I

    .line 273
    .line 274
    .line 275
    move-result v13

    .line 276
    invoke-virtual {v8}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->getHeight()I

    .line 277
    .line 278
    .line 279
    move-result v14

    .line 280
    invoke-virtual {v8}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->getParent()Landroid/view/ViewParent;

    .line 281
    .line 282
    .line 283
    move-result-object v4

    .line 284
    move-object v9, v4

    .line 285
    check-cast v9, Landroid/view/View;

    .line 286
    .line 287
    new-instance v11, Ljkq;

    .line 288
    .line 289
    const/4 v4, 0x3

    .line 290
    invoke-direct {v11, v0, v4}, Ljkq;-><init>(Ljava/lang/Object;I)V

    .line 291
    .line 292
    .line 293
    iget v12, v2, Lofs;->g:F

    .line 294
    .line 295
    iget v15, v8, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->a:F

    .line 296
    .line 297
    aget v16, v3, v5

    .line 298
    .line 299
    aget v17, v3, v6

    .line 300
    .line 301
    iget-object v2, v8, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->c:Loip;

    .line 302
    .line 303
    const/16 v19, 0x0

    .line 304
    .line 305
    move-object/from16 v18, v2

    .line 306
    .line 307
    invoke-virtual/range {v7 .. v19}, Logv;->f(Landroid/view/View;Landroid/view/View;Lwyx;Landroid/widget/PopupWindow$OnDismissListener;FIIFIILoip;Ljava/lang/CharSequence;)V

    .line 308
    .line 309
    .line 310
    :cond_7
    check-cast v0, Lofs;

    .line 311
    .line 312
    iget-object v0, v0, Lofs;->e:Lofq;

    .line 313
    .line 314
    invoke-interface {v0, v1}, Lofq;->I(Landroid/view/View;)Z

    .line 315
    .line 316
    .line 317
    goto :goto_1

    .line 318
    :cond_8
    instance-of v2, v1, Lcom/google/android/libraries/inputmethod/emoji/view/CustomImageView;

    .line 319
    .line 320
    if-eqz v2, :cond_a

    .line 321
    .line 322
    iget-object v0, v0, Lofo;->a:Ljava/lang/Object;

    .line 323
    .line 324
    check-cast v0, Lofs;

    .line 325
    .line 326
    iget-object v0, v0, Lofs;->e:Lofq;

    .line 327
    .line 328
    invoke-interface {v0, v1}, Lofq;->I(Landroid/view/View;)Z

    .line 329
    .line 330
    .line 331
    :cond_9
    :goto_1
    move v5, v6

    .line 332
    goto :goto_2

    .line 333
    :cond_a
    sget-object v0, Lofs;->a:Lxhg;

    .line 334
    .line 335
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 336
    .line 337
    .line 338
    move-result-object v0

    .line 339
    check-cast v0, Lxhd;

    .line 340
    .line 341
    const/16 v2, 0x62

    .line 342
    .line 343
    const-string v4, "EmojiListController.java"

    .line 344
    .line 345
    const-string v6, "com/google/android/libraries/inputmethod/emoji/picker/EmojiListController$1"

    .line 346
    .line 347
    invoke-interface {v0, v6, v3, v2, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 348
    .line 349
    .line 350
    move-result-object v0

    .line 351
    check-cast v0, Lxhd;

    .line 352
    .line 353
    const-string v2, "Long Clicked view is not EmojiView or CustomImageView: %s"

    .line 354
    .line 355
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 356
    .line 357
    .line 358
    :cond_b
    :goto_2
    return v5
.end method

.method public final onTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
