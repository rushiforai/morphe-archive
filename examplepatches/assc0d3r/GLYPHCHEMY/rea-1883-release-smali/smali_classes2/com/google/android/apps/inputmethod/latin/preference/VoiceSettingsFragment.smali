.class public final Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;
.super Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;
.source "PG"


# static fields
.field private static final ak:Lxhg;


# instance fields
.field private al:Lfdf;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;->ak:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static aF(ZLqzm;Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;)V
    .locals 1

    .line 1
    const v0, 0x7f140956

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1, v0, p0}, Lcgm;->q(IZ)V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p2, p0}, Landroidx/preference/TwoStatePreference;->k(Z)V

    .line 8
    .line 9
    .line 10
    xor-int/lit8 p0, p0, 0x1

    .line 11
    .line 12
    invoke-virtual {p3, p0}, Landroidx/preference/TwoStatePreference;->k(Z)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method private final aK()V
    .locals 11

    .line 1
    const v0, 0x7f14091f

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->aX(I)Landroidx/preference/Preference;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    move-object v3, v0

    .line 9
    check-cast v3, Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;

    .line 10
    .line 11
    const v0, 0x7f140920

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->aX(I)Landroidx/preference/Preference;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    move-object v4, v0

    .line 19
    check-cast v4, Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;

    .line 20
    .line 21
    if-eqz v3, :cond_7

    .line 22
    .line 23
    if-eqz v4, :cond_7

    .line 24
    .line 25
    sget-object v0, Lndf;->a:Lomh;

    .line 26
    .line 27
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    check-cast v0, Ljava/lang/Boolean;

    .line 32
    .line 33
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    const/4 v6, 0x1

    .line 38
    const/4 v7, 0x0

    .line 39
    if-eqz v0, :cond_0

    .line 40
    .line 41
    sget-object v0, Lndf;->c:Lomh;

    .line 42
    .line 43
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    check-cast v0, Ljava/lang/Boolean;

    .line 48
    .line 49
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 50
    .line 51
    .line 52
    move-result v0

    .line 53
    if-eqz v0, :cond_0

    .line 54
    .line 55
    move v0, v6

    .line 56
    goto :goto_0

    .line 57
    :cond_0
    move v0, v7

    .line 58
    :goto_0
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    invoke-static {v1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 63
    .line 64
    .line 65
    move-result-object v2

    .line 66
    if-eqz v0, :cond_1

    .line 67
    .line 68
    const v1, 0x7f140956

    .line 69
    .line 70
    .line 71
    invoke-virtual {v2, v1, v7}, Lcgm;->x(IZ)Z

    .line 72
    .line 73
    .line 74
    move-result v1

    .line 75
    if-eqz v1, :cond_1

    .line 76
    .line 77
    move v1, v6

    .line 78
    goto :goto_1

    .line 79
    :cond_1
    move v1, v7

    .line 80
    :goto_1
    invoke-virtual {v3, v1}, Landroidx/preference/TwoStatePreference;->k(Z)V

    .line 81
    .line 82
    .line 83
    xor-int/2addr v1, v6

    .line 84
    invoke-virtual {v4, v1}, Landroidx/preference/TwoStatePreference;->k(Z)V

    .line 85
    .line 86
    .line 87
    if-eqz v0, :cond_2

    .line 88
    .line 89
    new-instance v1, Lfdm;

    .line 90
    .line 91
    invoke-direct {v1, v2, v3, v4, v6}, Lfdm;-><init>(Lqzm;Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;I)V

    .line 92
    .line 93
    .line 94
    iput-object v1, v3, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->c:Ldsq;

    .line 95
    .line 96
    :cond_2
    new-instance v1, Lfdm;

    .line 97
    .line 98
    invoke-direct {v1, v2, v3, v4, v7}, Lfdm;-><init>(Lqzm;Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;I)V

    .line 99
    .line 100
    .line 101
    iput-object v1, v4, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->c:Ldsq;

    .line 102
    .line 103
    sget-object v1, Lndf;->s:Lomh;

    .line 104
    .line 105
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    move-result-object v1

    .line 109
    check-cast v1, Ljava/lang/Boolean;

    .line 110
    .line 111
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 112
    .line 113
    .line 114
    move-result v8

    .line 115
    invoke-static {v8}, Lcom/google/android/apps/inputmethod/latin/preference/JetsonVoiceSettingsFragment;->aF(Z)I

    .line 116
    .line 117
    .line 118
    move-result v1

    .line 119
    invoke-direct {p0, v1}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;->aM(I)Z

    .line 120
    .line 121
    .line 122
    move-result v1

    .line 123
    const v5, 0x7f170eec

    .line 124
    .line 125
    .line 126
    invoke-direct {p0, v5}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;->aM(I)Z

    .line 127
    .line 128
    .line 129
    move-result v9

    .line 130
    const/4 v10, 0x0

    .line 131
    if-eqz v0, :cond_3

    .line 132
    .line 133
    if-eqz v1, :cond_3

    .line 134
    .line 135
    new-instance v0, Lfdn;

    .line 136
    .line 137
    const/4 v5, 0x1

    .line 138
    move-object v1, p0

    .line 139
    invoke-direct/range {v0 .. v5}, Lfdn;-><init>(Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;Lqzm;Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;I)V

    .line 140
    .line 141
    .line 142
    invoke-virtual {v3, v0}, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->an(Landroid/view/View$OnClickListener;)V

    .line 143
    .line 144
    .line 145
    goto :goto_2

    .line 146
    :cond_3
    move-object v1, p0

    .line 147
    invoke-virtual {v3, v10}, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->an(Landroid/view/View$OnClickListener;)V

    .line 148
    .line 149
    .line 150
    iput-object v10, v3, Landroidx/preference/Preference;->t:Ljava/lang/String;

    .line 151
    .line 152
    :goto_2
    if-eqz v9, :cond_4

    .line 153
    .line 154
    new-instance v0, Lfdn;

    .line 155
    .line 156
    const/4 v5, 0x0

    .line 157
    invoke-direct/range {v0 .. v5}, Lfdn;-><init>(Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;Lqzm;Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;I)V

    .line 158
    .line 159
    .line 160
    invoke-virtual {v4, v0}, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->an(Landroid/view/View$OnClickListener;)V

    .line 161
    .line 162
    .line 163
    goto :goto_3

    .line 164
    :cond_4
    invoke-virtual {v4, v10}, Lcom/android/settingslib/widget/SelectorWithWidgetPreference;->an(Landroid/view/View$OnClickListener;)V

    .line 165
    .line 166
    .line 167
    iput-object v10, v4, Landroidx/preference/Preference;->t:Ljava/lang/String;

    .line 168
    .line 169
    :goto_3
    if-eq v6, v8, :cond_5

    .line 170
    .line 171
    const p0, 0x7f140b92

    .line 172
    .line 173
    .line 174
    goto :goto_4

    .line 175
    :cond_5
    const p0, 0x7f140b95

    .line 176
    .line 177
    .line 178
    :goto_4
    sget-object v0, Lndf;->b:Lomh;

    .line 179
    .line 180
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 181
    .line 182
    .line 183
    move-result-object v0

    .line 184
    check-cast v0, Ljava/lang/String;

    .line 185
    .line 186
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 187
    .line 188
    .line 189
    move-result v2

    .line 190
    if-nez v2, :cond_6

    .line 191
    .line 192
    invoke-virtual {v1}, Lac;->y()Landroid/content/res/Resources;

    .line 193
    .line 194
    .line 195
    move-result-object v2

    .line 196
    invoke-virtual {v2, p0}, Landroid/content/res/Resources;->getText(I)Ljava/lang/CharSequence;

    .line 197
    .line 198
    .line 199
    move-result-object p0

    .line 200
    invoke-interface {p0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 201
    .line 202
    .line 203
    move-result-object p0

    .line 204
    invoke-static {p0}, Landroid/text/TextUtils;->htmlEncode(Ljava/lang/String;)Ljava/lang/String;

    .line 205
    .line 206
    .line 207
    move-result-object p0

    .line 208
    const/4 v2, 0x2

    .line 209
    new-array v2, v2, [Ljava/lang/Object;

    .line 210
    .line 211
    aput-object p0, v2, v7

    .line 212
    .line 213
    invoke-static {v0}, Landroid/text/TextUtils;->htmlEncode(Ljava/lang/String;)Ljava/lang/String;

    .line 214
    .line 215
    .line 216
    move-result-object p0

    .line 217
    aput-object p0, v2, v6

    .line 218
    .line 219
    const p0, 0x7f140b93

    .line 220
    .line 221
    .line 222
    invoke-virtual {v1, p0, v2}, Lac;->T(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 223
    .line 224
    .line 225
    move-result-object p0

    .line 226
    invoke-static {p0}, Lbon;->o(Ljava/lang/String;)Landroid/text/Spanned;

    .line 227
    .line 228
    .line 229
    move-result-object p0

    .line 230
    invoke-virtual {v1}, Lac;->x()Landroid/content/Context;

    .line 231
    .line 232
    .line 233
    move-result-object v0

    .line 234
    invoke-static {v0, p0, v7, v10}, Lslt;->h(Landroid/content/Context;Ljava/lang/CharSequence;ZLjava/lang/Runnable;)Ljava/lang/CharSequence;

    .line 235
    .line 236
    .line 237
    move-result-object p0

    .line 238
    invoke-virtual {v3, p0}, Landroidx/preference/Preference;->n(Ljava/lang/CharSequence;)V

    .line 239
    .line 240
    .line 241
    goto :goto_5

    .line 242
    :cond_6
    invoke-virtual {v3, p0}, Landroidx/preference/Preference;->S(I)V

    .line 243
    .line 244
    .line 245
    goto :goto_5

    .line 246
    :cond_7
    sget-object p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;->ak:Lxhg;

    .line 247
    .line 248
    sget-object v0, Lood;->a:Lood;

    .line 249
    .line 250
    invoke-virtual {p0, v0}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 251
    .line 252
    .line 253
    move-result-object p0

    .line 254
    const/16 v0, 0x61

    .line 255
    .line 256
    const-string v1, "VoiceSettingsFragment.java"

    .line 257
    .line 258
    const-string v2, "com/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment"

    .line 259
    .line 260
    const-string v3, "setupUnifiedLayout"

    .line 261
    .line 262
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 263
    .line 264
    .line 265
    move-result-object p0

    .line 266
    check-cast p0, Lxhd;

    .line 267
    .line 268
    const-string v0, "Jetson or Traditional preference is null when Jetson layout is enabled."

    .line 269
    .line 270
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 271
    .line 272
    .line 273
    :goto_5
    return-void
.end method

.method private static aL(Landroidx/preference/PreferenceGroup;)Z
    .locals 7

    .line 1
    iget-object v0, p0, Landroidx/preference/Preference;->j:Landroid/content/Context;

    .line 2
    .line 3
    const v1, 0x7f140979

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    invoke-virtual {p0}, Landroidx/preference/PreferenceGroup;->k()I

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    const/4 v2, 0x0

    .line 15
    move v3, v2

    .line 16
    :goto_0
    if-ge v3, v1, :cond_2

    .line 17
    .line 18
    invoke-virtual {p0, v3}, Landroidx/preference/PreferenceGroup;->o(I)Landroidx/preference/Preference;

    .line 19
    .line 20
    .line 21
    move-result-object v4

    .line 22
    iget-object v5, v4, Landroidx/preference/Preference;->r:Ljava/lang/String;

    .line 23
    .line 24
    invoke-virtual {v0, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    move-result v5

    .line 28
    if-nez v5, :cond_1

    .line 29
    .line 30
    iget-boolean v5, v4, Landroidx/preference/Preference;->z:Z

    .line 31
    .line 32
    if-eqz v5, :cond_1

    .line 33
    .line 34
    instance-of v5, v4, Landroidx/preference/PreferenceGroup;

    .line 35
    .line 36
    const/4 v6, 0x1

    .line 37
    if-eqz v5, :cond_0

    .line 38
    .line 39
    check-cast v4, Landroidx/preference/PreferenceGroup;

    .line 40
    .line 41
    invoke-static {v4}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;->aL(Landroidx/preference/PreferenceGroup;)Z

    .line 42
    .line 43
    .line 44
    move-result v4

    .line 45
    if-eqz v4, :cond_1

    .line 46
    .line 47
    :cond_0
    move v2, v6

    .line 48
    goto :goto_1

    .line 49
    :cond_1
    add-int/lit8 v3, v3, 0x1

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_2
    :goto_1
    return v2
.end method

.method private final aM(I)Z
    .locals 6

    .line 1
    invoke-virtual {p0}, Lac;->w()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const/4 v0, 0x0

    .line 6
    if-eqz p0, :cond_2

    .line 7
    .line 8
    new-instance v1, Lcgx;

    .line 9
    .line 10
    invoke-direct {v1, p0}, Lcgx;-><init>(Landroid/content/Context;)V

    .line 11
    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    invoke-virtual {v1, p0, p1, v2}, Lcgx;->e(Landroid/content/Context;ILandroidx/preference/PreferenceScreen;)Landroidx/preference/PreferenceScreen;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    invoke-virtual {v1, p1}, Lcgx;->f(Landroidx/preference/PreferenceScreen;)Z

    .line 19
    .line 20
    .line 21
    new-instance v1, Lrfs;

    .line 22
    .line 23
    invoke-direct {v1, p1}, Lrfs;-><init>(Landroidx/preference/PreferenceScreen;)V

    .line 24
    .line 25
    .line 26
    new-instance v2, Ljava/util/ArrayList;

    .line 27
    .line 28
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 29
    .line 30
    .line 31
    invoke-static {p0, v2}, Lfcn;->d(Landroid/content/Context;Ljava/util/Collection;)V

    .line 32
    .line 33
    .line 34
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    move v4, v0

    .line 39
    :goto_0
    if-ge v4, v3, :cond_0

    .line 40
    .line 41
    invoke-interface {v2, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v5

    .line 45
    check-cast v5, Lrft;

    .line 46
    .line 47
    invoke-interface {v5, p0, v1}, Lrft;->b(Landroid/content/Context;Lrfs;)V

    .line 48
    .line 49
    .line 50
    add-int/lit8 v4, v4, 0x1

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_0
    invoke-static {p1}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;->aL(Landroidx/preference/PreferenceGroup;)Z

    .line 54
    .line 55
    .line 56
    move-result p0

    .line 57
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 58
    .line 59
    .line 60
    move-result p1

    .line 61
    :goto_1
    if-ge v0, p1, :cond_1

    .line 62
    .line 63
    invoke-interface {v2, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object v3

    .line 67
    check-cast v3, Lrft;

    .line 68
    .line 69
    invoke-interface {v3, v1}, Lrft;->a(Lrfs;)V

    .line 70
    .line 71
    .line 72
    add-int/lit8 v0, v0, 0x1

    .line 73
    .line 74
    goto :goto_1

    .line 75
    :cond_1
    move v0, p0

    .line 76
    :cond_2
    return v0
.end method

.method private static aN()Z
    .locals 4

    .line 1
    sget-object v0, Lndf;->a:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const/4 v1, 0x0

    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    sget-object v0, Lndf;->c:Lomh;

    .line 17
    .line 18
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    check-cast v2, Ljava/lang/Boolean;

    .line 23
    .line 24
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 25
    .line 26
    .line 27
    move-result v2

    .line 28
    const/4 v3, 0x1

    .line 29
    if-nez v2, :cond_0

    .line 30
    .line 31
    invoke-interface {v0}, Lomh;->a()I

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    const/4 v2, 0x2

    .line 36
    if-ne v0, v2, :cond_1

    .line 37
    .line 38
    :cond_0
    move v1, v3

    .line 39
    :cond_1
    return v1
.end method


# virtual methods
.method public final aD()I
    .locals 0

    .line 1
    invoke-static {}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;->aN()Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    const p0, 0x7f170ef0

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const p0, 0x7f170eee

    .line 12
    .line 13
    .line 14
    :goto_0
    return p0
.end method

.method protected final aE()V
    .locals 4

    .line 1
    invoke-static {}, La;->I()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const v0, 0x7f140979

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->aX(I)Landroidx/preference/Preference;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    iget-boolean v1, v0, Landroidx/preference/Preference;->z:Z

    .line 17
    .line 18
    if-eqz v1, :cond_0

    .line 19
    .line 20
    new-instance v1, Lcom/android/settingslib/widget/MainSwitchPreference;

    .line 21
    .line 22
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    const/4 v3, 0x0

    .line 27
    invoke-direct {v1, v2, v3}, Lcom/android/settingslib/widget/MainSwitchPreference;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    .line 28
    .line 29
    .line 30
    invoke-static {v0, v1}, Lrai;->a(Landroidx/preference/Preference;Landroidx/preference/Preference;)V

    .line 31
    .line 32
    .line 33
    :cond_0
    invoke-static {}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;->aN()Z

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    if-eqz v0, :cond_1

    .line 38
    .line 39
    invoke-direct {p0}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;->aK()V

    .line 40
    .line 41
    .line 42
    :cond_1
    return-void
.end method

.method public final ab()V
    .locals 1

    .line 1
    invoke-super {p0}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->ab()V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;->aN()Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-direct {p0}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;->aK()V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method public final e(Landroid/os/Bundle;)V
    .locals 0

    .line 1
    invoke-super {p0, p1}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->e(Landroid/os/Bundle;)V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;->aN()Z

    .line 5
    .line 6
    .line 7
    move-result p1

    .line 8
    if-nez p1, :cond_0

    .line 9
    .line 10
    new-instance p1, Lfdf;

    .line 11
    .line 12
    invoke-direct {p1, p0}, Lfdf;-><init>(Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;)V

    .line 13
    .line 14
    .line 15
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;->al:Lfdf;

    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final f()V
    .locals 1

    .line 1
    const v0, 0x7f14091f

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->aX(I)Landroidx/preference/Preference;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;->ao()V

    .line 13
    .line 14
    .line 15
    :cond_0
    const v0, 0x7f140920

    .line 16
    .line 17
    .line 18
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->aX(I)Landroidx/preference/Preference;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;

    .line 23
    .line 24
    if-eqz v0, :cond_1

    .line 25
    .line 26
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;->ao()V

    .line 27
    .line 28
    .line 29
    :cond_1
    invoke-super {p0}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->f()V

    .line 30
    .line 31
    .line 32
    return-void
.end method
