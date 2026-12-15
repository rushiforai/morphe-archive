.class public final Lkhe;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Lqzm;

.field public final d:Lqhw;

.field public final e:Landroid/os/Bundle;

.field public final f:Ljava/lang/String;

.field public final g:I

.field public h:Lkih;

.field public final i:Lkhh;

.field public j:I

.field public k:Landroid/view/View;

.field public final l:Lndy;

.field public final m:Lkhk;

.field public final n:Lnyp;

.field private final o:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/theme/listing/ThemeDetailsFragmentPeer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkhe;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/os/Bundle;Lnyp;Lqhw;Lkhk;Landroid/os/Bundle;Landroid/graphics/drawable/Drawable;Lkgx;)V
    .locals 14

    .line 1
    move-object/from16 v0, p2

    .line 2
    .line 3
    move-object/from16 v7, p4

    .line 4
    .line 5
    move-object/from16 v2, p6

    .line 6
    .line 7
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    new-instance v3, Lkhc;

    .line 11
    .line 12
    invoke-direct {v3, p0}, Lkhc;-><init>(Lkhe;)V

    .line 13
    .line 14
    .line 15
    iput-object v3, p0, Lkhe;->l:Lndy;

    .line 16
    .line 17
    iput-object p1, p0, Lkhe;->b:Landroid/content/Context;

    .line 18
    .line 19
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    iput-object v3, p0, Lkhe;->c:Lqzm;

    .line 24
    .line 25
    move-object/from16 v3, p3

    .line 26
    .line 27
    iput-object v3, p0, Lkhe;->n:Lnyp;

    .line 28
    .line 29
    iput-object v7, p0, Lkhe;->d:Lqhw;

    .line 30
    .line 31
    move-object/from16 v3, p5

    .line 32
    .line 33
    iput-object v3, p0, Lkhe;->m:Lkhk;

    .line 34
    .line 35
    iput-object v2, p0, Lkhe;->e:Landroid/os/Bundle;

    .line 36
    .line 37
    const-string v3, "arg_title"

    .line 38
    .line 39
    invoke-virtual {v2, v3}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object v3

    .line 43
    if-nez v3, :cond_0

    .line 44
    .line 45
    sget-object v3, Lkhe;->a:Lxhg;

    .line 46
    .line 47
    sget-object v4, Lood;->a:Lood;

    .line 48
    .line 49
    invoke-virtual {v3, v4}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 50
    .line 51
    .line 52
    move-result-object v3

    .line 53
    const/16 v4, 0x1fd

    .line 54
    .line 55
    const-string v5, "ThemeDetailsFragmentPeer.java"

    .line 56
    .line 57
    const-string v6, "com/google/android/apps/inputmethod/libs/theme/listing/ThemeDetailsFragmentPeer"

    .line 58
    .line 59
    const-string v8, "getTitle"

    .line 60
    .line 61
    invoke-interface {v3, v6, v8, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 62
    .line 63
    .line 64
    move-result-object v3

    .line 65
    check-cast v3, Lxhd;

    .line 66
    .line 67
    const-string v4, "Title is null."

    .line 68
    .line 69
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    const-string v3, ""

    .line 73
    .line 74
    :cond_0
    iput-object v3, p0, Lkhe;->f:Ljava/lang/String;

    .line 75
    .line 76
    const-string v4, "arg_category_type"

    .line 77
    .line 78
    const/4 v8, 0x0

    .line 79
    invoke-virtual {v2, v4, v8}, Landroid/os/Bundle;->getInt(Ljava/lang/String;I)I

    .line 80
    .line 81
    .line 82
    move-result v9

    .line 83
    iput v9, p0, Lkhe;->g:I

    .line 84
    .line 85
    const-string v4, "arg_theme_spec_provider_type"

    .line 86
    .line 87
    const/4 v10, 0x1

    .line 88
    invoke-virtual {v2, v4, v10}, Landroid/os/Bundle;->getInt(Ljava/lang/String;I)I

    .line 89
    .line 90
    .line 91
    move-result v4

    .line 92
    if-eq v4, v10, :cond_4

    .line 93
    .line 94
    const/4 v5, 0x2

    .line 95
    if-eq v4, v5, :cond_3

    .line 96
    .line 97
    const/4 v5, 0x3

    .line 98
    if-eq v4, v5, :cond_2

    .line 99
    .line 100
    const/4 v5, 0x4

    .line 101
    if-eq v4, v5, :cond_1

    .line 102
    .line 103
    sget-object v5, Lkih;->a:Lxhg;

    .line 104
    .line 105
    invoke-virtual {v5}, Lxgw;->c()Lxhu;

    .line 106
    .line 107
    .line 108
    move-result-object v5

    .line 109
    check-cast v5, Lxhd;

    .line 110
    .line 111
    const/16 v6, 0x1de

    .line 112
    .line 113
    const-string v11, "ThemeItemSpec.java"

    .line 114
    .line 115
    const-string v12, "com/google/android/apps/inputmethod/libs/theme/themeitem/ThemeItemSpec"

    .line 116
    .line 117
    const-string v13, "createFromBundle"

    .line 118
    .line 119
    invoke-interface {v5, v12, v13, v6, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 120
    .line 121
    .line 122
    move-result-object v5

    .line 123
    check-cast v5, Lxhd;

    .line 124
    .line 125
    const-string v6, "Unknown theme spec provider type: %d"

    .line 126
    .line 127
    invoke-interface {v5, v6, v4}, Lxhd;->u(Ljava/lang/String;I)V

    .line 128
    .line 129
    .line 130
    invoke-static {p1, v2}, Lkif;->h(Landroid/content/Context;Landroid/os/Bundle;)Lkie;

    .line 131
    .line 132
    .line 133
    move-result-object v2

    .line 134
    goto :goto_0

    .line 135
    :cond_1
    new-instance v2, Lkid;

    .line 136
    .line 137
    invoke-direct {v2, p1}, Lkid;-><init>(Landroid/content/Context;)V

    .line 138
    .line 139
    .line 140
    goto :goto_0

    .line 141
    :cond_2
    new-instance v4, Lkic;

    .line 142
    .line 143
    const-string v5, "arg_dark_mode_locked_is_light_mode"

    .line 144
    .line 145
    invoke-virtual {v2, v5}, Landroid/os/Bundle;->getBoolean(Ljava/lang/String;)Z

    .line 146
    .line 147
    .line 148
    move-result v2

    .line 149
    invoke-direct {v4, p1, v2}, Lkic;-><init>(Landroid/content/Context;Z)V

    .line 150
    .line 151
    .line 152
    move-object v2, v4

    .line 153
    goto :goto_0

    .line 154
    :cond_3
    new-instance v2, Lkig;

    .line 155
    .line 156
    invoke-direct {v2, p1}, Lkig;-><init>(Landroid/content/Context;)V

    .line 157
    .line 158
    .line 159
    goto :goto_0

    .line 160
    :cond_4
    invoke-static {p1, v2}, Lkif;->h(Landroid/content/Context;Landroid/os/Bundle;)Lkie;

    .line 161
    .line 162
    .line 163
    move-result-object v2

    .line 164
    :goto_0
    new-instance v4, Lkih;

    .line 165
    .line 166
    invoke-direct {v4, v2}, Lkih;-><init>(Lkie;)V

    .line 167
    .line 168
    .line 169
    iput-object v4, p0, Lkhe;->h:Lkih;

    .line 170
    .line 171
    invoke-virtual {v4, p1}, Lkih;->a(Landroid/content/Context;)I

    .line 172
    .line 173
    .line 174
    move-result v2

    .line 175
    if-eqz v0, :cond_5

    .line 176
    .line 177
    const-string v4, "saved_key_border_shape"

    .line 178
    .line 179
    invoke-virtual {v0, v4, v2}, Landroid/os/Bundle;->getInt(Ljava/lang/String;I)I

    .line 180
    .line 181
    .line 182
    move-result v2

    .line 183
    :cond_5
    iput v2, p0, Lkhe;->j:I

    .line 184
    .line 185
    iget-object v0, p0, Lkhe;->h:Lkih;

    .line 186
    .line 187
    iget-object v0, v0, Lkih;->b:Lkie;

    .line 188
    .line 189
    invoke-interface {v0}, Lkie;->b()Lrrp;

    .line 190
    .line 191
    .line 192
    move-result-object v0

    .line 193
    invoke-static {p1, v0}, Lrsp;->a(Landroid/content/Context;Lrrp;)Lrri;

    .line 194
    .line 195
    .line 196
    move-result-object v0

    .line 197
    if-eqz v0, :cond_6

    .line 198
    .line 199
    invoke-interface {v0}, Lrri;->c()Lrxd;

    .line 200
    .line 201
    .line 202
    move-result-object v0

    .line 203
    iget-boolean v0, v0, Lrxd;->k:Z

    .line 204
    .line 205
    if-eqz v0, :cond_6

    .line 206
    .line 207
    move v0, v10

    .line 208
    goto :goto_1

    .line 209
    :cond_6
    move v0, v8

    .line 210
    :goto_1
    iput-boolean v0, p0, Lkhe;->o:Z

    .line 211
    .line 212
    new-instance v0, Lkhh;

    .line 213
    .line 214
    move-object v2, v3

    .line 215
    iget-object v3, p0, Lkhe;->h:Lkih;

    .line 216
    .line 217
    iget v4, p0, Lkhe;->j:I

    .line 218
    .line 219
    move-object v1, p1

    .line 220
    move-object/from16 v5, p7

    .line 221
    .line 222
    move-object/from16 v6, p8

    .line 223
    .line 224
    invoke-direct/range {v0 .. v6}, Lkhh;-><init>(Landroid/content/Context;Ljava/lang/String;Lkih;ILandroid/graphics/drawable/Drawable;Lkgx;)V

    .line 225
    .line 226
    .line 227
    iput-object v0, p0, Lkhe;->i:Lkhh;

    .line 228
    .line 229
    sget-object v0, Lrvs;->m:Lrvs;

    .line 230
    .line 231
    iget-object p0, p0, Lkhe;->h:Lkih;

    .line 232
    .line 233
    invoke-virtual {p0, p1}, Lkih;->k(Landroid/content/Context;)Lrvt;

    .line 234
    .line 235
    .line 236
    move-result-object p0

    .line 237
    new-array v1, v10, [Ljava/lang/Object;

    .line 238
    .line 239
    aput-object p0, v1, v8

    .line 240
    .line 241
    invoke-interface {v7, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 242
    .line 243
    .line 244
    sget-object p0, Lrvs;->a:Lrvs;

    .line 245
    .line 246
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 247
    .line 248
    .line 249
    move-result-object v0

    .line 250
    new-array v1, v10, [Ljava/lang/Object;

    .line 251
    .line 252
    aput-object v0, v1, v8

    .line 253
    .line 254
    invoke-interface {v7, p0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 255
    .line 256
    .line 257
    return-void
.end method

.method public static b(Landroid/content/Context;Lkih;)Z
    .locals 0

    .line 1
    invoke-static {p0}, Lkih;->c(Landroid/content/Context;)Lkih;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0, p1}, Lkih;->equals(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method


# virtual methods
.method public final a()V
    .locals 13

    .line 1
    iget-object v0, p0, Lkhe;->k:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_7

    .line 4
    .line 5
    const v1, 0x7f0b29b2

    .line 6
    .line 7
    .line 8
    invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    instance-of v1, v0, Landroid/widget/CompoundButton;

    .line 13
    .line 14
    const v2, 0x3ecccccd    # 0.4f

    .line 15
    .line 16
    .line 17
    const/16 v3, 0x8

    .line 18
    .line 19
    const/16 v4, 0xb

    .line 20
    .line 21
    const v5, 0x7f140958

    .line 22
    .line 23
    .line 24
    const/4 v6, 0x0

    .line 25
    if-eqz v1, :cond_2

    .line 26
    .line 27
    check-cast v0, Landroid/widget/CompoundButton;

    .line 28
    .line 29
    iget-object v1, p0, Lkhe;->b:Landroid/content/Context;

    .line 30
    .line 31
    iget-boolean v7, p0, Lkhe;->o:Z

    .line 32
    .line 33
    invoke-virtual {v1, v5}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    if-nez v7, :cond_1

    .line 38
    .line 39
    iget-object v7, p0, Lkhe;->c:Lqzm;

    .line 40
    .line 41
    invoke-virtual {v7, v1}, Lqzm;->aq(Ljava/lang/String;)Z

    .line 42
    .line 43
    .line 44
    move-result v8

    .line 45
    if-nez v8, :cond_1

    .line 46
    .line 47
    invoke-virtual {v7, v1}, Lqzm;->ao(Ljava/lang/String;)Z

    .line 48
    .line 49
    .line 50
    move-result v1

    .line 51
    if-eqz v1, :cond_0

    .line 52
    .line 53
    invoke-virtual {v0, v2}, Landroid/view/View;->setAlpha(F)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {v7, v5, v6}, Lcgm;->x(IZ)Z

    .line 57
    .line 58
    .line 59
    move-result v1

    .line 60
    invoke-virtual {v0, v1}, Landroid/widget/CompoundButton;->setChecked(Z)V

    .line 61
    .line 62
    .line 63
    invoke-virtual {v0, v6}, Landroid/widget/CompoundButton;->setClickable(Z)V

    .line 64
    .line 65
    .line 66
    invoke-virtual {v0, v6}, Landroid/widget/CompoundButton;->setVisibility(I)V

    .line 67
    .line 68
    .line 69
    new-instance v1, Leyp;

    .line 70
    .line 71
    invoke-direct {v1, p0, v4}, Leyp;-><init>(Ljava/lang/Object;I)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v0, v1}, Landroid/widget/CompoundButton;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 75
    .line 76
    .line 77
    return-void

    .line 78
    :cond_0
    iget v1, p0, Lkhe;->j:I

    .line 79
    .line 80
    invoke-static {v1}, Lpjh;->bK(I)Z

    .line 81
    .line 82
    .line 83
    move-result v1

    .line 84
    invoke-virtual {v0, v1}, Landroid/widget/CompoundButton;->setChecked(Z)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {v0, v6}, Landroid/widget/CompoundButton;->setVisibility(I)V

    .line 88
    .line 89
    .line 90
    new-instance v1, Lche;

    .line 91
    .line 92
    const/4 v2, 0x5

    .line 93
    invoke-direct {v1, p0, v2}, Lche;-><init>(Ljava/lang/Object;I)V

    .line 94
    .line 95
    .line 96
    invoke-virtual {v0, v1}, Landroid/widget/CompoundButton;->setOnCheckedChangeListener(Landroid/widget/CompoundButton$OnCheckedChangeListener;)V

    .line 97
    .line 98
    .line 99
    return-void

    .line 100
    :cond_1
    invoke-virtual {v0, v3}, Landroid/widget/CompoundButton;->setVisibility(I)V

    .line 101
    .line 102
    .line 103
    return-void

    .line 104
    :cond_2
    iget-object v0, p0, Lkhe;->k:Landroid/view/View;

    .line 105
    .line 106
    const v1, 0x7f0b29ae

    .line 107
    .line 108
    .line 109
    invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 110
    .line 111
    .line 112
    move-result-object v0

    .line 113
    instance-of v1, v0, Landroid/view/ViewGroup;

    .line 114
    .line 115
    if-eqz v1, :cond_7

    .line 116
    .line 117
    check-cast v0, Landroid/view/ViewGroup;

    .line 118
    .line 119
    iget-object v1, p0, Lkhe;->k:Landroid/view/View;

    .line 120
    .line 121
    const v7, 0x7f0b29ad

    .line 122
    .line 123
    .line 124
    invoke-virtual {v1, v7}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 125
    .line 126
    .line 127
    move-result-object v1

    .line 128
    instance-of v7, v1, Landroid/widget/AutoCompleteTextView;

    .line 129
    .line 130
    if-eqz v7, :cond_7

    .line 131
    .line 132
    check-cast v1, Landroid/widget/AutoCompleteTextView;

    .line 133
    .line 134
    iget-object v7, p0, Lkhe;->b:Landroid/content/Context;

    .line 135
    .line 136
    invoke-virtual {v7, v5}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 137
    .line 138
    .line 139
    move-result-object v5

    .line 140
    iget v8, p0, Lkhe;->j:I

    .line 141
    .line 142
    invoke-static {v8}, Lpjh;->bK(I)Z

    .line 143
    .line 144
    .line 145
    move-result v8

    .line 146
    iget-boolean v9, p0, Lkhe;->o:Z

    .line 147
    .line 148
    const/4 v10, 0x1

    .line 149
    if-nez v9, :cond_4

    .line 150
    .line 151
    iget-object v9, p0, Lkhe;->c:Lqzm;

    .line 152
    .line 153
    invoke-virtual {v9, v5}, Lqzm;->aq(Ljava/lang/String;)Z

    .line 154
    .line 155
    .line 156
    move-result v11

    .line 157
    if-nez v11, :cond_4

    .line 158
    .line 159
    invoke-virtual {v9, v5}, Lqzm;->ao(Ljava/lang/String;)Z

    .line 160
    .line 161
    .line 162
    move-result v5

    .line 163
    if-eqz v5, :cond_3

    .line 164
    .line 165
    xor-int/lit8 v5, v8, 0x1

    .line 166
    .line 167
    move v9, v10

    .line 168
    goto :goto_0

    .line 169
    :cond_3
    move v9, v6

    .line 170
    move v5, v10

    .line 171
    move v8, v5

    .line 172
    goto :goto_0

    .line 173
    :cond_4
    xor-int/lit8 v5, v8, 0x1

    .line 174
    .line 175
    move v9, v6

    .line 176
    :goto_0
    if-nez v8, :cond_5

    .line 177
    .line 178
    if-nez v9, :cond_5

    .line 179
    .line 180
    invoke-virtual {v0, v3}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 181
    .line 182
    .line 183
    return-void

    .line 184
    :cond_5
    const v3, 0x7f1411c2

    .line 185
    .line 186
    .line 187
    invoke-virtual {v7, v3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 188
    .line 189
    .line 190
    move-result-object v3

    .line 191
    const v8, 0x7f1411c1

    .line 192
    .line 193
    .line 194
    invoke-virtual {v7, v8}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 195
    .line 196
    .line 197
    move-result-object v8

    .line 198
    const v11, 0x7f1411c0

    .line 199
    .line 200
    .line 201
    invoke-virtual {v7, v11}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 202
    .line 203
    .line 204
    move-result-object v11

    .line 205
    const/4 v12, 0x2

    .line 206
    if-eqz v5, :cond_6

    .line 207
    .line 208
    new-instance v5, Lkhd;

    .line 209
    .line 210
    invoke-direct {v5, v3, v12}, Lkhd;-><init>(Ljava/lang/String;I)V

    .line 211
    .line 212
    .line 213
    new-instance v3, Lkhd;

    .line 214
    .line 215
    invoke-direct {v3, v8, v10}, Lkhd;-><init>(Ljava/lang/String;I)V

    .line 216
    .line 217
    .line 218
    new-instance v8, Lkhd;

    .line 219
    .line 220
    invoke-direct {v8, v11, v6}, Lkhd;-><init>(Ljava/lang/String;I)V

    .line 221
    .line 222
    .line 223
    invoke-static {v5, v3, v8}, Lwyx;->s(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 224
    .line 225
    .line 226
    move-result-object v3

    .line 227
    goto :goto_1

    .line 228
    :cond_6
    new-instance v5, Lkhd;

    .line 229
    .line 230
    invoke-direct {v5, v3, v12}, Lkhd;-><init>(Ljava/lang/String;I)V

    .line 231
    .line 232
    .line 233
    new-instance v3, Lkhd;

    .line 234
    .line 235
    invoke-direct {v3, v8, v10}, Lkhd;-><init>(Ljava/lang/String;I)V

    .line 236
    .line 237
    .line 238
    invoke-static {v5, v3}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 239
    .line 240
    .line 241
    move-result-object v3

    .line 242
    :goto_1
    invoke-static {v3}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 243
    .line 244
    .line 245
    move-result-object v5

    .line 246
    new-instance v8, Lkdb;

    .line 247
    .line 248
    const/16 v10, 0xe

    .line 249
    .line 250
    invoke-direct {v8, v10}, Lkdb;-><init>(I)V

    .line 251
    .line 252
    .line 253
    invoke-interface {v5, v8}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 254
    .line 255
    .line 256
    move-result-object v5

    .line 257
    new-instance v8, Lhww;

    .line 258
    .line 259
    invoke-direct {v8, v12}, Lhww;-><init>(I)V

    .line 260
    .line 261
    .line 262
    invoke-interface {v5, v8}, Lj$/util/stream/Stream;->toArray(Ljava/util/function/IntFunction;)[Ljava/lang/Object;

    .line 263
    .line 264
    .line 265
    move-result-object v5

    .line 266
    check-cast v5, [Ljava/lang/String;

    .line 267
    .line 268
    new-instance v8, Landroid/widget/ArrayAdapter;

    .line 269
    .line 270
    const v10, 0x109000a

    .line 271
    .line 272
    .line 273
    invoke-direct {v8, v7, v10, v5}, Landroid/widget/ArrayAdapter;-><init>(Landroid/content/Context;I[Ljava/lang/Object;)V

    .line 274
    .line 275
    .line 276
    invoke-virtual {v1, v8}, Landroid/widget/AutoCompleteTextView;->setAdapter(Landroid/widget/ListAdapter;)V

    .line 277
    .line 278
    .line 279
    invoke-static {v3}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 280
    .line 281
    .line 282
    move-result-object v5

    .line 283
    new-instance v7, Ljhj;

    .line 284
    .line 285
    invoke-direct {v7, p0, v4}, Ljhj;-><init>(Ljava/lang/Object;I)V

    .line 286
    .line 287
    .line 288
    invoke-interface {v5, v7}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 289
    .line 290
    .line 291
    move-result-object v5

    .line 292
    new-instance v7, Lkdb;

    .line 293
    .line 294
    const/16 v8, 0xf

    .line 295
    .line 296
    invoke-direct {v7, v8}, Lkdb;-><init>(I)V

    .line 297
    .line 298
    .line 299
    invoke-interface {v5, v7}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 300
    .line 301
    .line 302
    move-result-object v5

    .line 303
    invoke-interface {v5}, Lj$/util/stream/Stream;->findFirst()Lj$/util/Optional;

    .line 304
    .line 305
    .line 306
    move-result-object v5

    .line 307
    const-string v7, ""

    .line 308
    .line 309
    invoke-virtual {v5, v7}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 310
    .line 311
    .line 312
    move-result-object v5

    .line 313
    check-cast v5, Ljava/lang/String;

    .line 314
    .line 315
    invoke-virtual {v1, v5, v6}, Landroid/widget/AutoCompleteTextView;->setText(Ljava/lang/CharSequence;Z)V

    .line 316
    .line 317
    .line 318
    new-instance v5, Lkha;

    .line 319
    .line 320
    invoke-direct {v5, p0, v3, v6}, Lkha;-><init>(Lkhe;Lwyx;I)V

    .line 321
    .line 322
    .line 323
    invoke-virtual {v1, v5}, Landroid/widget/AutoCompleteTextView;->setOnItemClickListener(Landroid/widget/AdapterView$OnItemClickListener;)V

    .line 324
    .line 325
    .line 326
    if-eqz v9, :cond_7

    .line 327
    .line 328
    invoke-virtual {v0, v2}, Landroid/view/View;->setAlpha(F)V

    .line 329
    .line 330
    .line 331
    invoke-virtual {v1, v6}, Landroid/widget/AutoCompleteTextView;->setClickable(Z)V

    .line 332
    .line 333
    .line 334
    invoke-virtual {v1, v6}, Landroid/widget/AutoCompleteTextView;->setVisibility(I)V

    .line 335
    .line 336
    .line 337
    new-instance v0, Leyp;

    .line 338
    .line 339
    invoke-direct {v0, p0, v4}, Leyp;-><init>(Ljava/lang/Object;I)V

    .line 340
    .line 341
    .line 342
    invoke-virtual {v1, v0}, Landroid/widget/AutoCompleteTextView;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 343
    .line 344
    .line 345
    :cond_7
    return-void
.end method
