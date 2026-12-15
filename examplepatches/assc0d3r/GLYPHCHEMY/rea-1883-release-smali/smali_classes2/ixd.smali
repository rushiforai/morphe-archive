.class final Lixd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lkbk;


# instance fields
.field public final a:Lkbf;

.field private final b:Ljava/lang/String;

.field private final c:Ljava/lang/String;

.field private final d:I

.field private final e:I


# direct methods
.method public constructor <init>(Lkbf;Ljava/lang/String;Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lixd;->a:Lkbf;

    .line 5
    .line 6
    iput-object p2, p0, Lixd;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput-object p3, p0, Lixd;->c:Ljava/lang/String;

    .line 9
    .line 10
    iput p4, p0, Lixd;->d:I

    .line 11
    .line 12
    iput p5, p0, Lixd;->e:I

    .line 13
    .line 14
    return-void
.end method

.method private final i(Ldmy;Landroid/os/Bundle;FILjava/lang/Runnable;)V
    .locals 10

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p1, v0}, Ldmy;->l(I)V

    .line 3
    .line 4
    .line 5
    invoke-static {p1, p3, p4}, Lixh;->b(Landroid/view/View;FI)V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Lixd;->a:Lkbf;

    .line 9
    .line 10
    invoke-interface {v1}, Lkbf;->E()Lpnq;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    invoke-interface {v1}, Lpnq;->E()Lqxf;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    invoke-static {p1, v1}, Lixj;->e(Ldmy;Lqxf;)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {p1}, Ldmy;->getContext()Landroid/content/Context;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-static {v1, v0}, Lixf;->a(Landroid/content/Context;Z)I

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    invoke-virtual {p1, v0}, Ldmy;->n(I)V

    .line 30
    .line 31
    .line 32
    new-instance v0, Lgqj;

    .line 33
    .line 34
    const/4 v1, 0x3

    .line 35
    invoke-direct {v0, p1, v1}, Lgqj;-><init>(Ljava/lang/Object;I)V

    .line 36
    .line 37
    .line 38
    const v1, 0x7f0b0359

    .line 39
    .line 40
    .line 41
    invoke-virtual {p1, v1, v0}, Ldmy;->setTag(ILjava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    new-instance v0, Ldqu;

    .line 45
    .line 46
    iget-object v1, p0, Lixd;->c:Ljava/lang/String;

    .line 47
    .line 48
    iget-object v2, p0, Lixd;->b:Ljava/lang/String;

    .line 49
    .line 50
    sget-object v3, Ldqt;->c:Ldqt;

    .line 51
    .line 52
    const/4 v4, 0x0

    .line 53
    move-object v5, p2

    .line 54
    invoke-direct/range {v0 .. v5}, Ldqu;-><init>(Ljava/lang/String;Ljava/lang/String;Ldqt;Landroid/os/Bundle;Landroid/os/Bundle;)V

    .line 55
    .line 56
    .line 57
    invoke-static {v0}, Lfhf;->ad(Ldop;)Landroid/service/personalcontext/hint/ContextHint;

    .line 58
    .line 59
    .line 60
    move-result-object p2

    .line 61
    sget-object v3, Lixf;->a:Lxhg;

    .line 62
    .line 63
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 64
    .line 65
    .line 66
    move-result-object v3

    .line 67
    check-cast v3, Lxhd;

    .line 68
    .line 69
    const/16 v4, 0x1c4

    .line 70
    .line 71
    const-string v5, "NestaSuperInsertItemProvider.java"

    .line 72
    .line 73
    const-string v6, "com/google/android/apps/inputmethod/libs/personalcontext/NestaSuperInsertItemProvider$DuiViewAdapter"

    .line 74
    .line 75
    const-string v7, "bindSurfaceView"

    .line 76
    .line 77
    invoke-interface {v3, v6, v7, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 78
    .line 79
    .line 80
    move-result-object v3

    .line 81
    check-cast v3, Lxhd;

    .line 82
    .line 83
    iget-object v0, v0, Ldqu;->b:Landroid/os/Bundle;

    .line 84
    .line 85
    sget-object v4, Ldqs;->a:Ldqs;

    .line 86
    .line 87
    const/4 v4, 0x0

    .line 88
    if-eqz v0, :cond_0

    .line 89
    .line 90
    const-string v5, "positional_state"

    .line 91
    .line 92
    invoke-virtual {v0, v5}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object v5

    .line 96
    goto :goto_0

    .line 97
    :cond_0
    move-object v5, v4

    .line 98
    :goto_0
    sget-object v6, Ldqs;->e:Lacwt;

    .line 99
    .line 100
    new-instance v7, Lacub;

    .line 101
    .line 102
    check-cast v6, Lacue;

    .line 103
    .line 104
    invoke-direct {v7, v6}, Lacub;-><init>(Lacue;)V

    .line 105
    .line 106
    .line 107
    :goto_1
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 108
    .line 109
    .line 110
    move-result v6

    .line 111
    if-eqz v6, :cond_1

    .line 112
    .line 113
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object v6

    .line 117
    move-object v8, v6

    .line 118
    check-cast v8, Ldqs;

    .line 119
    .line 120
    iget-object v8, v8, Ldqs;->f:Ljava/lang/String;

    .line 121
    .line 122
    invoke-static {v8, v5}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 123
    .line 124
    .line 125
    move-result v8

    .line 126
    if-nez v8, :cond_2

    .line 127
    .line 128
    goto :goto_1

    .line 129
    :cond_1
    move-object v6, v4

    .line 130
    :cond_2
    move-object v5, v6

    .line 131
    check-cast v5, Ldqs;

    .line 132
    .line 133
    if-eqz v0, :cond_3

    .line 134
    .line 135
    const-string v4, "max_count"

    .line 136
    .line 137
    invoke-static {v0, v4}, Lfhf;->aa(Landroid/os/Bundle;Ljava/lang/String;)Ljava/lang/Integer;

    .line 138
    .line 139
    .line 140
    move-result-object v4

    .line 141
    const-string v6, "item_index"

    .line 142
    .line 143
    invoke-static {v0, v6}, Lfhf;->aa(Landroid/os/Bundle;Ljava/lang/String;)Ljava/lang/Integer;

    .line 144
    .line 145
    .line 146
    move-result-object v6

    .line 147
    const-string v7, "parent_item_index"

    .line 148
    .line 149
    invoke-static {v0, v7}, Lfhf;->aa(Landroid/os/Bundle;Ljava/lang/String;)Ljava/lang/Integer;

    .line 150
    .line 151
    .line 152
    move-result-object v0

    .line 153
    move-object v8, v0

    .line 154
    move-object v7, v6

    .line 155
    move-object v6, v4

    .line 156
    goto :goto_2

    .line 157
    :cond_3
    move-object v6, v4

    .line 158
    move-object v7, v6

    .line 159
    move-object v8, v7

    .line 160
    :goto_2
    move-object v4, v2

    .line 161
    const-string v2, "Publishing GboardHint on AceEmbeddedSurfaceViewCompat: contextText=\'%s\', queryText=\'%s\', positionalState=\'%s\', maxCount=%s, itemIndex=%s, parentItemIndex=%s"

    .line 162
    .line 163
    move-object v9, v3

    .line 164
    move-object v3, v1

    .line 165
    move-object v1, v9

    .line 166
    invoke-interface/range {v1 .. v8}, Lxhd;->R(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 167
    .line 168
    .line 169
    new-instance v1, Lrxm;

    .line 170
    .line 171
    const-string v0, "NestaSuperInsertItemProvider.setHints"

    .line 172
    .line 173
    invoke-direct {v1, v0}, Lrxm;-><init>(Ljava/lang/String;)V

    .line 174
    .line 175
    .line 176
    :try_start_0
    new-instance v0, Lxev;

    .line 177
    .line 178
    invoke-direct {v0, p2}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 179
    .line 180
    .line 181
    invoke-virtual {p1, v0}, Ldmy;->m(Ljava/util/Set;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 182
    .line 183
    .line 184
    invoke-virtual {v1}, Lrxm;->close()V

    .line 185
    .line 186
    .line 187
    new-instance v0, Liww;

    .line 188
    .line 189
    const/4 v1, 0x2

    .line 190
    invoke-direct {v0, p2, v1}, Liww;-><init>(Ljava/lang/Object;I)V

    .line 191
    .line 192
    .line 193
    const p2, 0x7f0b0294

    .line 194
    .line 195
    .line 196
    invoke-virtual {p1, p2, v0}, Ldmy;->setTag(ILjava/lang/Object;)V

    .line 197
    .line 198
    .line 199
    move-object p2, p1

    .line 200
    move-object p1, p0

    .line 201
    new-instance p0, Lixc;

    .line 202
    .line 203
    invoke-direct/range {p0 .. p5}, Lixc;-><init>(Lixd;Ldmy;FILjava/lang/Runnable;)V

    .line 204
    .line 205
    .line 206
    iput-object p0, p2, Ldmy;->h:Ldmv;

    .line 207
    .line 208
    return-void

    .line 209
    :catchall_0
    move-exception v0

    .line 210
    move-object p0, v0

    .line 211
    :try_start_1
    invoke-virtual {v1}, Lrxm;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 212
    .line 213
    .line 214
    goto :goto_3

    .line 215
    :catchall_1
    move-exception v0

    .line 216
    move-object p1, v0

    .line 217
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 218
    .line 219
    .line 220
    :goto_3
    throw p0
.end method

.method private static j(Landroid/view/ViewGroup;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Landroid/view/ViewGroup;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 3
    .line 4
    .line 5
    invoke-virtual {p0, v0}, Landroid/view/ViewGroup;->setForeground(Landroid/graphics/drawable/Drawable;)V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    invoke-virtual {p0, v0}, Landroid/view/ViewGroup;->setClipToOutline(Z)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p0, v0}, Landroid/view/ViewGroup;->setFocusable(Z)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0, v0}, Landroid/view/ViewGroup;->setClickable(Z)V

    .line 16
    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/ViewGroup;)Landroid/view/View;
    .locals 14

    .line 1
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    new-instance v0, Landroid/widget/LinearLayout;

    .line 6
    .line 7
    invoke-direct {v0, p1}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 8
    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setOrientation(I)V

    .line 12
    .line 13
    .line 14
    new-instance v2, Landroid/view/ViewGroup$LayoutParams;

    .line 15
    .line 16
    const/4 v3, -0x2

    .line 17
    const/4 v4, -0x1

    .line 18
    invoke-direct {v2, v4, v3}, Landroid/view/ViewGroup$LayoutParams;-><init>(II)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {v0, v2}, Landroid/widget/LinearLayout;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 22
    .line 23
    .line 24
    const/high16 v2, 0x41400000    # 12.0f

    .line 25
    .line 26
    invoke-static {p1, v2}, Lpjh;->aJ(Landroid/content/Context;F)I

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    const/4 v3, 0x0

    .line 31
    invoke-virtual {v0, v3, v2, v3, v2}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 32
    .line 33
    .line 34
    sget-object v2, Lkbm;->q:Lomh;

    .line 35
    .line 36
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v2

    .line 40
    check-cast v2, Ljava/lang/Long;

    .line 41
    .line 42
    invoke-virtual {v2}, Ljava/lang/Long;->intValue()I

    .line 43
    .line 44
    .line 45
    move-result v2

    .line 46
    invoke-static {v1, v2}, Ljava/lang/Math;->max(II)I

    .line 47
    .line 48
    .line 49
    move-result v2

    .line 50
    const/high16 v5, 0x42500000    # 52.0f

    .line 51
    .line 52
    invoke-static {p1, v5}, Lpjh;->aJ(Landroid/content/Context;F)I

    .line 53
    .line 54
    .line 55
    move-result v5

    .line 56
    const/high16 v6, 0x40000000    # 2.0f

    .line 57
    .line 58
    invoke-static {p1, v6}, Lpjh;->aJ(Landroid/content/Context;F)I

    .line 59
    .line 60
    .line 61
    move-result v6

    .line 62
    new-instance v12, Lagi;

    .line 63
    .line 64
    const/16 v7, 0xa

    .line 65
    .line 66
    invoke-direct {v12, v0, v6, v7}, Lagi;-><init>(Ljava/lang/Object;II)V

    .line 67
    .line 68
    .line 69
    move v13, v3

    .line 70
    :goto_0
    if-ge v13, v2, :cond_1

    .line 71
    .line 72
    new-instance v8, Ldmy;

    .line 73
    .line 74
    invoke-direct {v8, p1}, Ldmy;-><init>(Landroid/content/Context;)V

    .line 75
    .line 76
    .line 77
    if-lez v13, :cond_0

    .line 78
    .line 79
    move v11, v6

    .line 80
    goto :goto_1

    .line 81
    :cond_0
    move v11, v3

    .line 82
    :goto_1
    new-instance v7, Landroid/widget/LinearLayout$LayoutParams;

    .line 83
    .line 84
    invoke-direct {v7, v4, v5}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    .line 85
    .line 86
    .line 87
    iput v11, v7, Landroid/widget/LinearLayout$LayoutParams;->topMargin:I

    .line 88
    .line 89
    invoke-virtual {v8, v7}, Ldmy;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 90
    .line 91
    .line 92
    new-instance v7, Lixe;

    .line 93
    .line 94
    invoke-direct {v7, v3}, Lixe;-><init>(I)V

    .line 95
    .line 96
    .line 97
    invoke-static {v8, v7}, Lbos;->g(Landroid/view/View;Lcdh;)V

    .line 98
    .line 99
    .line 100
    invoke-virtual {v8, v1}, Ldmy;->setClickable(Z)V

    .line 101
    .line 102
    .line 103
    invoke-virtual {v8, v1}, Ldmy;->setFocusable(Z)V

    .line 104
    .line 105
    .line 106
    new-instance v9, Landroid/os/Bundle;

    .line 107
    .line 108
    invoke-direct {v9}, Landroid/os/Bundle;-><init>()V

    .line 109
    .line 110
    .line 111
    sget-object v7, Ldqs;->a:Ldqs;

    .line 112
    .line 113
    iget-object v7, v7, Ldqs;->f:Ljava/lang/String;

    .line 114
    .line 115
    const-string v10, "positional_state"

    .line 116
    .line 117
    invoke-virtual {v9, v10, v7}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 118
    .line 119
    .line 120
    const-string v7, "max_count"

    .line 121
    .line 122
    invoke-virtual {v9, v7, v2}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 123
    .line 124
    .line 125
    const-string v7, "item_index"

    .line 126
    .line 127
    invoke-virtual {v9, v7, v13}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 128
    .line 129
    .line 130
    iget v7, p0, Lixd;->e:I

    .line 131
    .line 132
    const-string v10, "parent_item_index"

    .line 133
    .line 134
    invoke-virtual {v9, v10, v7}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 135
    .line 136
    .line 137
    const/high16 v10, 0x42500000    # 52.0f

    .line 138
    .line 139
    move-object v7, p0

    .line 140
    invoke-direct/range {v7 .. v12}, Lixd;->i(Ldmy;Landroid/os/Bundle;FILjava/lang/Runnable;)V

    .line 141
    .line 142
    .line 143
    invoke-virtual {v0, v8}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 144
    .line 145
    .line 146
    add-int/lit8 v13, v13, 0x1

    .line 147
    .line 148
    goto :goto_0

    .line 149
    :cond_1
    return-object v0
.end method

.method public final b()Ljava/util/function/Function;
    .locals 0

    .line 1
    sget-object p0, Lixf;->b:Ljava/util/function/Function;

    .line 2
    .line 3
    return-object p0
.end method

.method public final c(Landroid/view/View;)V
    .locals 11

    .line 1
    new-instance v1, Lrxm;

    .line 2
    .line 3
    const-string v0, "NestaSuperInsertItemProvider.onBindView"

    .line 4
    .line 5
    invoke-direct {v1, v0}, Lrxm;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :try_start_0
    invoke-virtual {p0}, Lixd;->f()Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    invoke-virtual {p1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    instance-of v3, v2, Landroid/view/View;

    .line 17
    .line 18
    const/4 v4, 0x0

    .line 19
    if-eqz v3, :cond_3

    .line 20
    .line 21
    check-cast v2, Landroid/view/View;

    .line 22
    .line 23
    invoke-virtual {v2, v4}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 24
    .line 25
    .line 26
    const/4 v3, 0x0

    .line 27
    invoke-virtual {v2, v3}, Landroid/view/View;->setClipToOutline(Z)V

    .line 28
    .line 29
    .line 30
    if-eqz v0, :cond_3

    .line 31
    .line 32
    invoke-virtual {v2}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 33
    .line 34
    .line 35
    move-result-object v5

    .line 36
    instance-of v6, v5, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 37
    .line 38
    if-eqz v6, :cond_0

    .line 39
    .line 40
    check-cast v5, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 41
    .line 42
    invoke-virtual {v5, v3}, Landroid/view/ViewGroup$MarginLayoutParams;->setMarginEnd(I)V

    .line 43
    .line 44
    .line 45
    :cond_0
    invoke-virtual {v2}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    instance-of v5, v2, Landroid/view/ViewGroup;

    .line 50
    .line 51
    if-eqz v5, :cond_3

    .line 52
    .line 53
    check-cast v2, Landroid/view/ViewGroup;

    .line 54
    .line 55
    invoke-static {v2}, Lixd;->j(Landroid/view/ViewGroup;)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {v2}, Landroid/view/ViewGroup;->getParent()Landroid/view/ViewParent;

    .line 59
    .line 60
    .line 61
    move-result-object v5

    .line 62
    instance-of v6, v5, Landroid/view/ViewGroup;

    .line 63
    .line 64
    if-eqz v6, :cond_1

    .line 65
    .line 66
    check-cast v5, Landroid/view/ViewGroup;

    .line 67
    .line 68
    instance-of v6, v5, Ltqp;

    .line 69
    .line 70
    if-eqz v6, :cond_1

    .line 71
    .line 72
    invoke-static {v5}, Lixd;->j(Landroid/view/ViewGroup;)V

    .line 73
    .line 74
    .line 75
    :cond_1
    :goto_0
    invoke-virtual {v2}, Landroid/view/ViewGroup;->getChildCount()I

    .line 76
    .line 77
    .line 78
    move-result v5

    .line 79
    if-ge v3, v5, :cond_3

    .line 80
    .line 81
    invoke-virtual {v2, v3}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 82
    .line 83
    .line 84
    move-result-object v5

    .line 85
    instance-of v6, v5, Landroid/view/ViewGroup;

    .line 86
    .line 87
    if-nez v6, :cond_2

    .line 88
    .line 89
    const/16 v6, 0x8

    .line 90
    .line 91
    invoke-virtual {v5, v6}, Landroid/view/View;->setVisibility(I)V

    .line 92
    .line 93
    .line 94
    :cond_2
    add-int/lit8 v3, v3, 0x1

    .line 95
    .line 96
    goto :goto_0

    .line 97
    :cond_3
    instance-of v2, p1, Ldmy;

    .line 98
    .line 99
    if-eqz v2, :cond_d

    .line 100
    .line 101
    move-object v6, p1

    .line 102
    check-cast v6, Ldmy;

    .line 103
    .line 104
    invoke-static {p1}, Lrfl;->N(Landroid/view/View;)Ltqp;

    .line 105
    .line 106
    .line 107
    move-result-object p1

    .line 108
    const/4 v2, 0x1

    .line 109
    if-eqz p1, :cond_7

    .line 110
    .line 111
    invoke-interface {p1}, Ltqp;->c()I

    .line 112
    .line 113
    .line 114
    move-result p1

    .line 115
    add-int/lit8 v3, p1, -0x1

    .line 116
    .line 117
    if-eqz p1, :cond_c

    .line 118
    .line 119
    if-eq v3, v2, :cond_6

    .line 120
    .line 121
    const/4 p1, 0x2

    .line 122
    if-eq v3, p1, :cond_5

    .line 123
    .line 124
    const/4 p1, 0x3

    .line 125
    if-eq v3, p1, :cond_4

    .line 126
    .line 127
    const/4 p1, 0x4

    .line 128
    if-ne v3, p1, :cond_7

    .line 129
    .line 130
    sget-object v4, Ldqs;->a:Ldqs;

    .line 131
    .line 132
    goto :goto_1

    .line 133
    :cond_4
    sget-object v4, Ldqs;->c:Ldqs;

    .line 134
    .line 135
    goto :goto_1

    .line 136
    :cond_5
    sget-object v4, Ldqs;->d:Ldqs;

    .line 137
    .line 138
    goto :goto_1

    .line 139
    :cond_6
    sget-object v4, Ldqs;->b:Ldqs;

    .line 140
    .line 141
    :cond_7
    :goto_1
    new-instance v7, Landroid/os/Bundle;

    .line 142
    .line 143
    invoke-direct {v7}, Landroid/os/Bundle;-><init>()V

    .line 144
    .line 145
    .line 146
    if-eqz v4, :cond_8

    .line 147
    .line 148
    const-string p1, "positional_state"

    .line 149
    .line 150
    iget-object v3, v4, Ldqs;->f:Ljava/lang/String;

    .line 151
    .line 152
    invoke-virtual {v7, p1, v3}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 153
    .line 154
    .line 155
    :cond_8
    iget p1, p0, Lixd;->d:I

    .line 156
    .line 157
    if-gt p1, v2, :cond_9

    .line 158
    .line 159
    if-eqz v0, :cond_a

    .line 160
    .line 161
    :cond_9
    const-string v3, "max_count"

    .line 162
    .line 163
    invoke-virtual {v7, v3, p1}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 164
    .line 165
    .line 166
    const-string p1, "item_index"

    .line 167
    .line 168
    iget v3, p0, Lixd;->e:I

    .line 169
    .line 170
    invoke-virtual {v7, p1, v3}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 171
    .line 172
    .line 173
    :cond_a
    if-eqz v0, :cond_b

    .line 174
    .line 175
    const-string p1, "show_trailing_chevron"

    .line 176
    .line 177
    invoke-virtual {v7, p1, v2}, Landroid/os/Bundle;->putBoolean(Ljava/lang/String;Z)V

    .line 178
    .line 179
    .line 180
    :cond_b
    const/4 v9, 0x0

    .line 181
    const/4 v10, 0x0

    .line 182
    const/high16 v8, 0x42400000    # 48.0f

    .line 183
    .line 184
    move-object v5, p0

    .line 185
    invoke-direct/range {v5 .. v10}, Lixd;->i(Ldmy;Landroid/os/Bundle;FILjava/lang/Runnable;)V

    .line 186
    .line 187
    .line 188
    goto :goto_2

    .line 189
    :cond_c
    throw v4
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 190
    :cond_d
    :goto_2
    invoke-virtual {v1}, Lrxm;->close()V

    .line 191
    .line 192
    .line 193
    return-void

    .line 194
    :catchall_0
    move-exception v0

    .line 195
    move-object p0, v0

    .line 196
    :try_start_1
    invoke-virtual {v1}, Lrxm;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 197
    .line 198
    .line 199
    goto :goto_3

    .line 200
    :catchall_1
    move-exception v0

    .line 201
    move-object p1, v0

    .line 202
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 203
    .line 204
    .line 205
    :goto_3
    throw p0
.end method

.method public final d(Landroid/view/View;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lfhf;->bc(Landroid/view/View;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final synthetic e()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final f()Z
    .locals 8

    .line 1
    iget-object p0, p0, Lixd;->a:Lkbf;

    .line 2
    .line 3
    invoke-interface {p0}, Lkbf;->a()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object v0, Lkbm;->p:Lomh;

    .line 8
    .line 9
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Ljava/lang/Boolean;

    .line 14
    .line 15
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    const/4 v1, 0x0

    .line 20
    if-eqz v0, :cond_2

    .line 21
    .line 22
    sget-object v0, Lkbm;->r:Lomh;

    .line 23
    .line 24
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    check-cast v0, Ljava/lang/Long;

    .line 29
    .line 30
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 31
    .line 32
    .line 33
    move-result-wide v2

    .line 34
    const-wide/16 v4, 0x0

    .line 35
    .line 36
    cmp-long v0, v2, v4

    .line 37
    .line 38
    if-lez v0, :cond_0

    .line 39
    .line 40
    const-string v0, "com.google.android.apps.pixel.psi"

    .line 41
    .line 42
    invoke-static {p0, v0}, Lsle;->a(Landroid/content/Context;Ljava/lang/String;)J

    .line 43
    .line 44
    .line 45
    move-result-wide v6

    .line 46
    cmp-long v0, v6, v2

    .line 47
    .line 48
    if-ltz v0, :cond_2

    .line 49
    .line 50
    :cond_0
    sget-object v0, Lkbm;->s:Lomh;

    .line 51
    .line 52
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    check-cast v0, Ljava/lang/Long;

    .line 57
    .line 58
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 59
    .line 60
    .line 61
    move-result-wide v2

    .line 62
    cmp-long v0, v2, v4

    .line 63
    .line 64
    const/4 v4, 0x1

    .line 65
    if-lez v0, :cond_1

    .line 66
    .line 67
    const-string v0, "com.google.android.as.oss"

    .line 68
    .line 69
    invoke-static {p0, v0}, Lsle;->a(Landroid/content/Context;Ljava/lang/String;)J

    .line 70
    .line 71
    .line 72
    move-result-wide v5

    .line 73
    cmp-long p0, v5, v2

    .line 74
    .line 75
    if-ltz p0, :cond_2

    .line 76
    .line 77
    :cond_1
    move v1, v4

    .line 78
    :cond_2
    return v1
.end method

.method public final synthetic g()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic h()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
