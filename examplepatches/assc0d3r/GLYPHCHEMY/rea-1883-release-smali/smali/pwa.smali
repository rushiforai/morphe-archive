.class public final synthetic Lpwa;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwrm;


# instance fields
.field public final synthetic a:Lpvy;

.field public final synthetic b:Z

.field public final synthetic c:Landroid/util/SparseArray;

.field public final synthetic d:Ljava/util/ArrayList;

.field public final synthetic e:Z


# direct methods
.method public synthetic constructor <init>(Lpvy;ZLandroid/util/SparseArray;Ljava/util/ArrayList;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpwa;->a:Lpvy;

    .line 5
    .line 6
    iput-boolean p2, p0, Lpwa;->b:Z

    .line 7
    .line 8
    iput-object p3, p0, Lpwa;->c:Landroid/util/SparseArray;

    .line 9
    .line 10
    iput-object p4, p0, Lpwa;->d:Ljava/util/ArrayList;

    .line 11
    .line 12
    iput-boolean p5, p0, Lpwa;->e:Z

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Z
    .locals 13

    .line 1
    check-cast p1, Landroid/view/View;

    .line 2
    .line 3
    invoke-virtual {p1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Landroid/view/ViewGroup;

    .line 8
    .line 9
    invoke-virtual {v0, p1}, Landroid/view/ViewGroup;->indexOfChild(Landroid/view/View;)I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    iget-boolean v2, p0, Lpwa;->b:Z

    .line 14
    .line 15
    if-eqz v2, :cond_8

    .line 16
    .line 17
    iget-object v2, p0, Lpwa;->c:Landroid/util/SparseArray;

    .line 18
    .line 19
    iget-object v3, p0, Lpwa;->a:Lpvy;

    .line 20
    .line 21
    sget-object v4, Lpvy;->b:Lpvy;

    .line 22
    .line 23
    const-string v5, "viewIndex %d is out of children array size %d"

    .line 24
    .line 25
    const-string v6, "KeyboardViewController.java"

    .line 26
    .line 27
    const-string v7, "com/google/android/libraries/inputmethod/keyboardviewcontroller/KeyboardViewController"

    .line 28
    .line 29
    const/4 v8, 0x0

    .line 30
    if-eq v3, v4, :cond_2

    .line 31
    .line 32
    sget-object v9, Lpvy;->c:Lpvy;

    .line 33
    .line 34
    if-eq v3, v9, :cond_2

    .line 35
    .line 36
    sget-object v10, Lpvy;->d:Lpvy;

    .line 37
    .line 38
    if-eq v3, v10, :cond_2

    .line 39
    .line 40
    sget-object v11, Lpvy;->a:Lpvy;

    .line 41
    .line 42
    if-ne v3, v11, :cond_8

    .line 43
    .line 44
    instance-of v11, v0, Lcom/google/android/libraries/inputmethod/widgets/ManagedFrameLayout;

    .line 45
    .line 46
    if-eqz v11, :cond_8

    .line 47
    .line 48
    invoke-virtual {v0}, Landroid/view/ViewGroup;->getChildCount()I

    .line 49
    .line 50
    .line 51
    move-result v11

    .line 52
    if-lt v1, v11, :cond_0

    .line 53
    .line 54
    sget-object v0, Lpwo;->b:Lxhg;

    .line 55
    .line 56
    sget-object v2, Lood;->a:Lood;

    .line 57
    .line 58
    invoke-virtual {v0, v2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    const-string v2, "hasSiblingVisibleWithHigherPriority"

    .line 63
    .line 64
    const/16 v3, 0x311

    .line 65
    .line 66
    invoke-interface {v0, v7, v2, v3, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    check-cast v0, Lxhd;

    .line 71
    .line 72
    invoke-interface {v0, v5, v1, v11}, Lxhd;->z(Ljava/lang/String;II)V

    .line 73
    .line 74
    .line 75
    goto/16 :goto_4

    .line 76
    .line 77
    :cond_0
    :goto_0
    if-ge v8, v11, :cond_8

    .line 78
    .line 79
    if-eq v8, v1, :cond_1

    .line 80
    .line 81
    invoke-virtual {v0, v8}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 82
    .line 83
    .line 84
    move-result-object v5

    .line 85
    if-eqz v5, :cond_1

    .line 86
    .line 87
    invoke-static {v5}, Lcom/google/android/libraries/inputmethod/widgets/ManagedFrameLayout;->g(Landroid/view/View;)Z

    .line 88
    .line 89
    .line 90
    move-result v12

    .line 91
    if-eqz v12, :cond_1

    .line 92
    .line 93
    invoke-virtual {v5}, Landroid/view/View;->getId()I

    .line 94
    .line 95
    .line 96
    move-result v5

    .line 97
    invoke-virtual {v2, v5}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v5

    .line 101
    check-cast v5, Lpwm;

    .line 102
    .line 103
    if-eqz v5, :cond_1

    .line 104
    .line 105
    if-gt v8, v1, :cond_6

    .line 106
    .line 107
    iget-object v5, v5, Lpwm;->a:Lpvy;

    .line 108
    .line 109
    if-eq v5, v4, :cond_6

    .line 110
    .line 111
    if-eq v5, v9, :cond_6

    .line 112
    .line 113
    if-eq v5, v10, :cond_6

    .line 114
    .line 115
    :cond_1
    add-int/lit8 v8, v8, 0x1

    .line 116
    .line 117
    goto :goto_0

    .line 118
    :cond_2
    invoke-virtual {p1}, Landroid/view/View;->getId()I

    .line 119
    .line 120
    .line 121
    move-result v4

    .line 122
    invoke-virtual {v0}, Landroid/view/ViewGroup;->getChildCount()I

    .line 123
    .line 124
    .line 125
    move-result v9

    .line 126
    if-lt v1, v9, :cond_3

    .line 127
    .line 128
    sget-object v0, Lpwo;->b:Lxhg;

    .line 129
    .line 130
    sget-object v2, Lood;->a:Lood;

    .line 131
    .line 132
    invoke-virtual {v0, v2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 133
    .line 134
    .line 135
    move-result-object v0

    .line 136
    const-string v2, "isSuppressedBySibling"

    .line 137
    .line 138
    const/16 v3, 0x2cd

    .line 139
    .line 140
    invoke-interface {v0, v7, v2, v3, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    check-cast v0, Lxhd;

    .line 145
    .line 146
    invoke-interface {v0, v5, v1, v9}, Lxhd;->z(Ljava/lang/String;II)V

    .line 147
    .line 148
    .line 149
    goto/16 :goto_4

    .line 150
    .line 151
    :cond_3
    move v5, v8

    .line 152
    :goto_1
    if-ge v5, v9, :cond_8

    .line 153
    .line 154
    if-eq v5, v1, :cond_7

    .line 155
    .line 156
    invoke-virtual {v0, v5}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 157
    .line 158
    .line 159
    move-result-object v10

    .line 160
    if-eqz v10, :cond_7

    .line 161
    .line 162
    invoke-static {v10}, Lcom/google/android/libraries/inputmethod/widgets/ManagedFrameLayout;->g(Landroid/view/View;)Z

    .line 163
    .line 164
    .line 165
    move-result v11

    .line 166
    if-eqz v11, :cond_7

    .line 167
    .line 168
    invoke-virtual {v10}, Landroid/view/View;->getId()I

    .line 169
    .line 170
    .line 171
    move-result v11

    .line 172
    invoke-virtual {v2, v11}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    move-result-object v11

    .line 176
    check-cast v11, Lpwm;

    .line 177
    .line 178
    if-eqz v11, :cond_7

    .line 179
    .line 180
    iget-object v11, v11, Lpwm;->a:Lpvy;

    .line 181
    .line 182
    sget-object v12, Lpvy;->c:Lpvy;

    .line 183
    .line 184
    if-ne v11, v12, :cond_5

    .line 185
    .line 186
    invoke-virtual {v10}, Landroid/view/View;->getId()I

    .line 187
    .line 188
    .line 189
    move-result v11

    .line 190
    const/4 v12, -0x1

    .line 191
    if-eq v11, v12, :cond_4

    .line 192
    .line 193
    invoke-virtual {v10}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 194
    .line 195
    .line 196
    move-result-object v11

    .line 197
    instance-of v11, v11, Lcom/google/android/libraries/inputmethod/widgets/ManagedFrameLayout;

    .line 198
    .line 199
    if-eqz v11, :cond_4

    .line 200
    .line 201
    invoke-virtual {v10}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 202
    .line 203
    .line 204
    move-result-object v10

    .line 205
    instance-of v11, v10, Ltpl;

    .line 206
    .line 207
    if-eqz v11, :cond_4

    .line 208
    .line 209
    check-cast v10, Ltpl;

    .line 210
    .line 211
    iget-boolean v11, v10, Ltpl;->a:Z

    .line 212
    .line 213
    if-eqz v11, :cond_4

    .line 214
    .line 215
    iget v10, v10, Ltpl;->b:I

    .line 216
    .line 217
    goto :goto_2

    .line 218
    :cond_4
    move v10, v8

    .line 219
    :goto_2
    if-eqz v10, :cond_7

    .line 220
    .line 221
    if-ne v10, v4, :cond_7

    .line 222
    .line 223
    goto :goto_3

    .line 224
    :cond_5
    sget-object v10, Lpvy;->d:Lpvy;

    .line 225
    .line 226
    if-ne v11, v10, :cond_7

    .line 227
    .line 228
    :cond_6
    :goto_3
    sget-object p0, Lpwo;->b:Lxhg;

    .line 229
    .line 230
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 231
    .line 232
    .line 233
    move-result-object p0

    .line 234
    check-cast p0, Lxhd;

    .line 235
    .line 236
    const-string v0, "showSelfAndAncestors"

    .line 237
    .line 238
    const/16 v1, 0x28b

    .line 239
    .line 240
    invoke-interface {p0, v7, v0, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 241
    .line 242
    .line 243
    move-result-object p0

    .line 244
    check-cast p0, Lxhd;

    .line 245
    .line 246
    const-string v0, "current view doesn\'t has the priority %s to show itself, %s"

    .line 247
    .line 248
    invoke-interface {p0, v0, p1, v3}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 249
    .line 250
    .line 251
    const/4 p0, 0x1

    .line 252
    goto :goto_5

    .line 253
    :cond_7
    add-int/lit8 v5, v5, 0x1

    .line 254
    .line 255
    goto :goto_1

    .line 256
    :cond_8
    :goto_4
    iget-boolean v0, p0, Lpwa;->e:Z

    .line 257
    .line 258
    iget-object p0, p0, Lpwa;->d:Ljava/util/ArrayList;

    .line 259
    .line 260
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 261
    .line 262
    .line 263
    move p0, v0

    .line 264
    :goto_5
    return p0
.end method
