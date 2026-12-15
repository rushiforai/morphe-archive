.class public final Lvqn;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Landroid/view/View;

.field public final b:Ljava/util/Set;

.field public final c:Labfp;

.field public final d:Landroid/view/LayoutInflater;

.field public e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

.field public final f:Lvqt;

.field public final g:Landroid/os/Bundle;

.field public final h:Lcom/google/android/material/card/MaterialCardView;

.field public final i:Landroid/widget/LinearLayout;

.field public j:Z

.field public final k:Lvtj;

.field public final l:Lvtf;

.field public final m:Laz;

.field private n:Lwze;

.field private final o:Limy;


# direct methods
.method public constructor <init>(Landroid/view/LayoutInflater;Laz;Lvtf;Lvtj;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/HashSet;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lvqn;->b:Ljava/util/Set;

    .line 10
    .line 11
    new-instance v0, Landroid/view/ContextThemeWrapper;

    .line 12
    .line 13
    invoke-virtual {p1}, Landroid/view/LayoutInflater;->getContext()Landroid/content/Context;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    const v2, 0x7f150cf9

    .line 18
    .line 19
    .line 20
    invoke-direct {v0, v1, v2}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    .line 21
    .line 22
    .line 23
    iget v1, p4, Lvtj;->n:I

    .line 24
    .line 25
    const/4 v2, 0x1

    .line 26
    if-eqz v1, :cond_0

    .line 27
    .line 28
    invoke-virtual {v0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    iget v3, p4, Lvtj;->n:I

    .line 33
    .line 34
    invoke-virtual {v1, v3, v2}, Landroid/content/res/Resources$Theme;->applyStyle(IZ)V

    .line 35
    .line 36
    .line 37
    :cond_0
    invoke-virtual {p1, v0}, Landroid/view/LayoutInflater;->cloneInContext(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    iput-object p1, p0, Lvqn;->d:Landroid/view/LayoutInflater;

    .line 42
    .line 43
    const/4 v0, 0x0

    .line 44
    const/4 v1, 0x0

    .line 45
    const v3, 0x7f0e07bf

    .line 46
    .line 47
    .line 48
    invoke-virtual {p1, v3, v0, v1}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    iput-object p1, p0, Lvqn;->a:Landroid/view/View;

    .line 53
    .line 54
    iput-object p2, p0, Lvqn;->m:Laz;

    .line 55
    .line 56
    iget-object p1, p4, Lvtj;->a:Labfp;

    .line 57
    .line 58
    iput-object p1, p0, Lvqn;->c:Labfp;

    .line 59
    .line 60
    iget-object p2, p4, Lvtj;->b:Lvqt;

    .line 61
    .line 62
    iput-object p2, p0, Lvqn;->f:Lvqt;

    .line 63
    .line 64
    iget-boolean p2, p4, Lvtj;->c:Z

    .line 65
    .line 66
    iput-boolean p2, p0, Lvqn;->j:Z

    .line 67
    .line 68
    iput-object p4, p0, Lvqn;->k:Lvtj;

    .line 69
    .line 70
    iput-object p3, p0, Lvqn;->l:Lvtf;

    .line 71
    .line 72
    iget-object p2, p4, Lvtj;->m:Landroid/os/Bundle;

    .line 73
    .line 74
    iput-object p2, p0, Lvqn;->g:Landroid/os/Bundle;

    .line 75
    .line 76
    new-instance p2, Ljava/util/HashMap;

    .line 77
    .line 78
    invoke-direct {p2}, Ljava/util/HashMap;-><init>()V

    .line 79
    .line 80
    .line 81
    iget-object p1, p1, Labfp;->g:Laaxu;

    .line 82
    .line 83
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 84
    .line 85
    .line 86
    move-result-object p1

    .line 87
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 88
    .line 89
    .line 90
    move-result p3

    .line 91
    if-eqz p3, :cond_4

    .line 92
    .line 93
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object p3

    .line 97
    check-cast p3, Labfv;

    .line 98
    .line 99
    iget v0, p3, Labfv;->b:I

    .line 100
    .line 101
    and-int/2addr v0, v2

    .line 102
    if-eqz v0, :cond_3

    .line 103
    .line 104
    iget-object v0, p3, Labfv;->k:Labfu;

    .line 105
    .line 106
    if-nez v0, :cond_1

    .line 107
    .line 108
    sget-object v0, Labfu;->a:Labfu;

    .line 109
    .line 110
    :cond_1
    iget-object v0, v0, Labfu;->c:Ljava/lang/String;

    .line 111
    .line 112
    invoke-interface {p2, v0}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 113
    .line 114
    .line 115
    move-result v0

    .line 116
    if-nez v0, :cond_3

    .line 117
    .line 118
    iget-object v0, p3, Labfv;->k:Labfu;

    .line 119
    .line 120
    if-nez v0, :cond_2

    .line 121
    .line 122
    sget-object v0, Labfu;->a:Labfu;

    .line 123
    .line 124
    :cond_2
    iget-object v0, v0, Labfu;->c:Ljava/lang/String;

    .line 125
    .line 126
    iget p3, p3, Labfv;->e:I

    .line 127
    .line 128
    add-int/lit8 p3, p3, -0x1

    .line 129
    .line 130
    invoke-static {p3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 131
    .line 132
    .line 133
    move-result-object p3

    .line 134
    invoke-interface {p2, v0, p3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 135
    .line 136
    .line 137
    :cond_3
    goto :goto_0

    .line 138
    :cond_4
    invoke-static {p2}, Lwze;->i(Ljava/util/Map;)Lwze;

    .line 139
    .line 140
    .line 141
    move-result-object p1

    .line 142
    iput-object p1, p0, Lvqn;->n:Lwze;

    .line 143
    .line 144
    new-instance p1, Limy;

    .line 145
    .line 146
    invoke-virtual {p0}, Lvqn;->a()Landroid/content/Context;

    .line 147
    .line 148
    .line 149
    move-result-object p2

    .line 150
    iget-object p3, p4, Lvtj;->e:Ljava/lang/String;

    .line 151
    .line 152
    iget-object p4, p4, Lvtj;->f:Labge;

    .line 153
    .line 154
    invoke-direct {p1, p2, p3, p4}, Limy;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 155
    .line 156
    .line 157
    iput-object p1, p0, Lvqn;->o:Limy;

    .line 158
    .line 159
    const p1, 0x7f0b2931

    .line 160
    .line 161
    .line 162
    invoke-virtual {p0, p1}, Lvqn;->b(I)Landroid/view/View;

    .line 163
    .line 164
    .line 165
    move-result-object p1

    .line 166
    check-cast p1, Landroid/widget/LinearLayout;

    .line 167
    .line 168
    iput-object p1, p0, Lvqn;->i:Landroid/widget/LinearLayout;

    .line 169
    .line 170
    const p1, 0x7f0b2941

    .line 171
    .line 172
    .line 173
    invoke-virtual {p0, p1}, Lvqn;->b(I)Landroid/view/View;

    .line 174
    .line 175
    .line 176
    move-result-object p1

    .line 177
    check-cast p1, Lcom/google/android/material/card/MaterialCardView;

    .line 178
    .line 179
    iput-object p1, p0, Lvqn;->h:Lcom/google/android/material/card/MaterialCardView;

    .line 180
    .line 181
    return-void
.end method

.method private final o()V
    .locals 3

    .line 1
    iget-object v0, p0, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 2
    .line 3
    invoke-virtual {v0}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->A()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lvqn;->d()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    iget-object v1, p0, Lvqn;->c:Labfp;

    .line 14
    .line 15
    iget-object v2, p0, Lvqn;->f:Lvqt;

    .line 16
    .line 17
    invoke-static {v0, v1, v2}, Lvxv;->n(ILabfp;Lvqt;)Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-eqz v0, :cond_0

    .line 22
    .line 23
    iget-object v0, p0, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 24
    .line 25
    invoke-virtual {v0}, Lcql;->a()I

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    add-int/lit8 v0, v0, 0x1

    .line 30
    .line 31
    invoke-direct {p0, v0}, Lvqn;->p(I)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    invoke-direct {p0}, Lvqn;->q()V

    .line 36
    .line 37
    .line 38
    :goto_0
    return-void
.end method

.method private final p(I)V
    .locals 10

    .line 1
    sget-object v0, Lvri;->c:Lswj;

    .line 2
    .line 3
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 4
    .line 5
    invoke-static {v0}, Labyd;->b(Landroid/content/Context;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    invoke-static {v0}, Lvri;->b(Z)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0}, Lvqn;->l()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    invoke-virtual {p0, v0}, Lvqn;->j(Z)V

    .line 20
    .line 21
    .line 22
    :cond_0
    invoke-virtual {p0}, Lvqn;->f()Labfg;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    iget v0, v0, Labfg;->b:I

    .line 27
    .line 28
    invoke-static {v0}, Lzzh;->a(I)I

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    if-eqz v0, :cond_b

    .line 33
    .line 34
    const/4 v1, 0x2

    .line 35
    const/4 v2, 0x1

    .line 36
    if-ne v0, v2, :cond_3

    .line 37
    .line 38
    iget-object v0, p0, Lvqn;->g:Landroid/os/Bundle;

    .line 39
    .line 40
    invoke-virtual {p0}, Lvqn;->f()Labfg;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    iget v2, v2, Labfg;->d:I

    .line 45
    .line 46
    invoke-static {v2}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v2

    .line 50
    invoke-virtual {p0}, Lvqn;->f()Labfg;

    .line 51
    .line 52
    .line 53
    move-result-object v3

    .line 54
    iget v4, v3, Labfg;->b:I

    .line 55
    .line 56
    if-ne v4, v1, :cond_1

    .line 57
    .line 58
    iget-object v3, v3, Labfg;->c:Ljava/lang/Object;

    .line 59
    .line 60
    check-cast v3, Labff;

    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_1
    sget-object v3, Labff;->a:Labff;

    .line 64
    .line 65
    :goto_0
    iget-object v3, v3, Labff;->c:Labfe;

    .line 66
    .line 67
    if-nez v3, :cond_2

    .line 68
    .line 69
    sget-object v3, Labfe;->a:Labfe;

    .line 70
    .line 71
    :cond_2
    iget-object v3, v3, Labfe;->d:Ljava/lang/String;

    .line 72
    .line 73
    invoke-virtual {v0, v2, v3}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    :cond_3
    const/4 v0, 0x5

    .line 77
    invoke-virtual {p0, v0}, Lvqn;->m(I)V

    .line 78
    .line 79
    .line 80
    iget-object v0, p0, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 81
    .line 82
    invoke-virtual {v0, p1}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->x(I)V

    .line 83
    .line 84
    .line 85
    iget-object p1, p0, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 86
    .line 87
    if-eqz p1, :cond_4

    .line 88
    .line 89
    invoke-virtual {p1}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->B()Z

    .line 90
    .line 91
    .line 92
    move-result p1

    .line 93
    if-nez p1, :cond_a

    .line 94
    .line 95
    :cond_4
    iget-object p1, p0, Lvqn;->c:Labfp;

    .line 96
    .line 97
    invoke-virtual {p0}, Lvqn;->d()I

    .line 98
    .line 99
    .line 100
    move-result v0

    .line 101
    iget-object p1, p1, Labfp;->g:Laaxu;

    .line 102
    .line 103
    invoke-interface {p1, v0}, Laaxu;->get(I)Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    move-result-object p1

    .line 107
    check-cast p1, Labfv;

    .line 108
    .line 109
    iget-object v0, p1, Labfv;->g:Ljava/lang/String;

    .line 110
    .line 111
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 112
    .line 113
    .line 114
    move-result v0

    .line 115
    if-eqz v0, :cond_5

    .line 116
    .line 117
    iget-object v0, p1, Labfv;->f:Ljava/lang/String;

    .line 118
    .line 119
    goto :goto_1

    .line 120
    :cond_5
    iget-object v0, p1, Labfv;->g:Ljava/lang/String;

    .line 121
    .line 122
    :goto_1
    iget-object v2, p1, Labfv;->h:Laaxu;

    .line 123
    .line 124
    invoke-interface {v2}, Laaxu;->size()I

    .line 125
    .line 126
    .line 127
    move-result v2

    .line 128
    new-array v3, v2, [Ljava/lang/String;

    .line 129
    .line 130
    new-array v4, v2, [Ljava/lang/String;

    .line 131
    .line 132
    const/4 v5, 0x0

    .line 133
    :goto_2
    if-ge v5, v2, :cond_9

    .line 134
    .line 135
    iget-object v6, p1, Labfv;->h:Laaxu;

    .line 136
    .line 137
    invoke-interface {v6, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 138
    .line 139
    .line 140
    move-result-object v6

    .line 141
    check-cast v6, Labgh;

    .line 142
    .line 143
    iget v7, v6, Labgh;->b:I

    .line 144
    .line 145
    invoke-static {v7}, Lzzj;->a(I)I

    .line 146
    .line 147
    .line 148
    move-result v8

    .line 149
    const/4 v9, 0x3

    .line 150
    if-ne v8, v9, :cond_8

    .line 151
    .line 152
    if-ne v7, v1, :cond_6

    .line 153
    .line 154
    iget-object v7, v6, Labgh;->c:Ljava/lang/Object;

    .line 155
    .line 156
    check-cast v7, Labgg;

    .line 157
    .line 158
    goto :goto_3

    .line 159
    :cond_6
    sget-object v7, Labgg;->a:Labgg;

    .line 160
    .line 161
    :goto_3
    iget-object v8, p0, Lvqn;->g:Landroid/os/Bundle;

    .line 162
    .line 163
    iget v7, v7, Labgg;->b:I

    .line 164
    .line 165
    invoke-static {v7}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 166
    .line 167
    .line 168
    move-result-object v9

    .line 169
    invoke-virtual {v8, v9}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 170
    .line 171
    .line 172
    move-result-object v8

    .line 173
    if-eqz v8, :cond_7

    .line 174
    .line 175
    iget-object v6, v6, Labgh;->d:Ljava/lang/String;

    .line 176
    .line 177
    aput-object v6, v3, v5

    .line 178
    .line 179
    aput-object v8, v4, v5

    .line 180
    .line 181
    goto :goto_4

    .line 182
    :cond_7
    const-string v6, "No single-select question with ordinal "

    .line 183
    .line 184
    const-string v8, " was found."

    .line 185
    .line 186
    invoke-static {v7, v6, v8}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 187
    .line 188
    .line 189
    move-result-object v6

    .line 190
    const-string v7, "SurveyContainer"

    .line 191
    .line 192
    invoke-static {v7, v6}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 193
    .line 194
    .line 195
    :cond_8
    :goto_4
    add-int/lit8 v5, v5, 0x1

    .line 196
    .line 197
    goto :goto_2

    .line 198
    :cond_9
    invoke-static {v0, v3, v4}, Landroid/text/TextUtils;->replace(Ljava/lang/CharSequence;[Ljava/lang/String;[Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 199
    .line 200
    .line 201
    move-result-object p1

    .line 202
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 203
    .line 204
    .line 205
    move-result-object p1

    .line 206
    iget-object v0, p0, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 207
    .line 208
    invoke-virtual {v0, p1}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->y(Ljava/lang/String;)V

    .line 209
    .line 210
    .line 211
    :cond_a
    invoke-virtual {p0}, Lvqn;->k()V

    .line 212
    .line 213
    .line 214
    iget-object p0, p0, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 215
    .line 216
    invoke-virtual {p0}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->u()Lvrp;

    .line 217
    .line 218
    .line 219
    move-result-object p0

    .line 220
    iget-object p0, p0, Lac;->R:Landroid/view/View;

    .line 221
    .line 222
    const/16 p1, 0x20

    .line 223
    .line 224
    invoke-virtual {p0, p1}, Landroid/view/View;->sendAccessibilityEvent(I)V

    .line 225
    .line 226
    .line 227
    sget-wide p0, Lvrk;->a:J

    .line 228
    .line 229
    return-void

    .line 230
    :cond_b
    const/4 p0, 0x0

    .line 231
    throw p0
.end method

.method private final q()V
    .locals 3

    .line 1
    sget-wide v0, Lvrk;->a:J

    .line 2
    .line 3
    const/4 v0, 0x5

    .line 4
    invoke-virtual {p0, v0}, Lvqn;->m(I)V

    .line 5
    .line 6
    .line 7
    const/4 v0, 0x1

    .line 8
    iput-boolean v0, p0, Lvqn;->j:Z

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    invoke-virtual {p0, v0}, Lvqn;->h(Z)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0}, Lvqn;->c()Ljava/util/Set;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    if-eqz v1, :cond_0

    .line 27
    .line 28
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    check-cast v1, Lvth;

    .line 33
    .line 34
    invoke-interface {v1}, Lvth;->aA()V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    sget-object v0, Lvri;->c:Lswj;

    .line 39
    .line 40
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 41
    .line 42
    invoke-static {v0}, Labyf;->a(Landroid/content/Context;)Z

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    invoke-static {v0}, Lvri;->c(Z)Z

    .line 47
    .line 48
    .line 49
    move-result v0

    .line 50
    if-eqz v0, :cond_3

    .line 51
    .line 52
    iget-object v0, p0, Lvqn;->k:Lvtj;

    .line 53
    .line 54
    iget-object v0, v0, Lvtj;->i:Lvqh;

    .line 55
    .line 56
    sget-object v1, Lvqh;->a:Lvqh;

    .line 57
    .line 58
    if-ne v0, v1, :cond_1

    .line 59
    .line 60
    iget-object p0, p0, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 61
    .line 62
    invoke-virtual {p0}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->w()V

    .line 63
    .line 64
    .line 65
    goto :goto_2

    .line 66
    :cond_1
    const v0, 0x7f0b2937

    .line 67
    .line 68
    .line 69
    invoke-virtual {p0, v0}, Lvqn;->b(I)Landroid/view/View;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    const/16 v1, 0x8

    .line 74
    .line 75
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {p0}, Lvqn;->c()Ljava/util/Set;

    .line 79
    .line 80
    .line 81
    move-result-object v0

    .line 82
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 87
    .line 88
    .line 89
    move-result v1

    .line 90
    if-eqz v1, :cond_4

    .line 91
    .line 92
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object v1

    .line 96
    check-cast v1, Lvth;

    .line 97
    .line 98
    iget-object v2, p0, Lvqn;->c:Labfp;

    .line 99
    .line 100
    iget-object v2, v2, Labfp;->d:Labew;

    .line 101
    .line 102
    if-nez v2, :cond_2

    .line 103
    .line 104
    sget-object v2, Labew;->b:Labew;

    .line 105
    .line 106
    :cond_2
    iget-object v2, v2, Labew;->c:Ljava/lang/String;

    .line 107
    .line 108
    invoke-interface {v1, v2}, Lvth;->aC(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    goto :goto_1

    .line 112
    :cond_3
    iget-object p0, p0, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 113
    .line 114
    invoke-virtual {p0}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->w()V

    .line 115
    .line 116
    .line 117
    :cond_4
    :goto_2
    return-void
.end method


# virtual methods
.method public final a()Landroid/content/Context;
    .locals 0

    .line 1
    iget-object p0, p0, Lvqn;->a:Landroid/view/View;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final b(I)Landroid/view/View;
    .locals 0

    .line 1
    iget-object p0, p0, Lvqn;->a:Landroid/view/View;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final c()Ljava/util/Set;
    .locals 0

    .line 1
    iget-object p0, p0, Lvqn;->b:Ljava/util/Set;

    .line 2
    .line 3
    invoke-static {p0}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final d()I
    .locals 2

    .line 1
    iget-object v0, p0, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lcql;->a()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    invoke-static {}, Lvri;->a()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-eqz v1, :cond_1

    .line 14
    .line 15
    iget-object p0, p0, Lvqn;->k:Lvtj;

    .line 16
    .line 17
    iget p0, p0, Lvtj;->g:I

    .line 18
    .line 19
    add-int/2addr v0, p0

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 v0, 0x0

    .line 22
    :cond_1
    :goto_0
    return v0
.end method

.method public final e()Lvqs;
    .locals 2

    .line 1
    new-instance v0, Laavh;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Laavh;-><init>([B)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lvqn;->k:Lvtj;

    .line 8
    .line 9
    iget-object v1, p0, Lvtj;->f:Labge;

    .line 10
    .line 11
    iget-object v1, v1, Labge;->b:Ljava/lang/String;

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Laavh;->g(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    iget-object v1, p0, Lvtj;->e:Ljava/lang/String;

    .line 17
    .line 18
    invoke-virtual {v0, v1}, Laavh;->i(Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    iget-object p0, p0, Lvtj;->l:Lvqw;

    .line 22
    .line 23
    invoke-virtual {v0, p0}, Laavh;->h(Lvqw;)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {v0}, Laavh;->f()Lvqs;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    return-object p0
.end method

.method public final f()Labfg;
    .locals 0

    .line 1
    iget-object p0, p0, Lvqn;->f:Lvqt;

    .line 2
    .line 3
    iget-object p0, p0, Lvqt;->a:Labfg;

    .line 4
    .line 5
    return-object p0
.end method

.method public final g()V
    .locals 12

    .line 1
    iget-object v0, p0, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    invoke-virtual {v0}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->z()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    iget-object v0, p0, Lvqn;->c:Labfp;

    .line 13
    .line 14
    iget-object v0, v0, Labfp;->c:Labfl;

    .line 15
    .line 16
    if-nez v0, :cond_0

    .line 17
    .line 18
    sget-object v0, Labfl;->a:Labfl;

    .line 19
    .line 20
    :cond_0
    iget-boolean v0, v0, Labfl;->b:Z

    .line 21
    .line 22
    if-nez v0, :cond_1

    .line 23
    .line 24
    invoke-virtual {p0, v1}, Lvqn;->m(I)V

    .line 25
    .line 26
    .line 27
    :cond_1
    iget-object v0, p0, Lvqn;->i:Landroid/widget/LinearLayout;

    .line 28
    .line 29
    invoke-static {v0}, Lvrk;->h(Landroid/view/View;)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {p0}, Lvqn;->n()V

    .line 33
    .line 34
    .line 35
    invoke-virtual {p0}, Lvqn;->e()Lvqs;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    iget-object v2, p0, Lvqn;->c:Labfp;

    .line 40
    .line 41
    invoke-virtual {p0}, Lvqn;->d()I

    .line 42
    .line 43
    .line 44
    move-result v3

    .line 45
    iget-object v4, v2, Labfp;->g:Laaxu;

    .line 46
    .line 47
    invoke-interface {v4, v3}, Laaxu;->get(I)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v3

    .line 51
    check-cast v3, Labfv;

    .line 52
    .line 53
    iget v3, v3, Labfv;->i:I

    .line 54
    .line 55
    invoke-static {v3}, La;->aD(I)I

    .line 56
    .line 57
    .line 58
    move-result v3

    .line 59
    const/4 v4, 0x1

    .line 60
    if-nez v3, :cond_2

    .line 61
    .line 62
    move v3, v4

    .line 63
    :cond_2
    add-int/lit8 v3, v3, -0x2

    .line 64
    .line 65
    const/4 v5, -0x1

    .line 66
    const/4 v6, 0x2

    .line 67
    const/4 v7, 0x4

    .line 68
    if-eq v3, v4, :cond_9

    .line 69
    .line 70
    if-eq v3, v6, :cond_6

    .line 71
    .line 72
    if-eq v3, v1, :cond_3

    .line 73
    .line 74
    if-ne v3, v7, :cond_c

    .line 75
    .line 76
    sget-object v3, Lswj;->a:Lacjv;

    .line 77
    .line 78
    invoke-static {v3, v0}, Lacjv;->m(Lacjv;Lvqs;)V

    .line 79
    .line 80
    .line 81
    goto/16 :goto_4

    .line 82
    .line 83
    :cond_3
    iget-object v3, p0, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 84
    .line 85
    invoke-virtual {v3}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->v()Labfg;

    .line 86
    .line 87
    .line 88
    move-result-object v3

    .line 89
    iget v8, v3, Labfg;->b:I

    .line 90
    .line 91
    if-ne v8, v7, :cond_4

    .line 92
    .line 93
    iget-object v3, v3, Labfg;->c:Ljava/lang/Object;

    .line 94
    .line 95
    check-cast v3, Labfd;

    .line 96
    .line 97
    goto :goto_0

    .line 98
    :cond_4
    sget-object v3, Labfd;->a:Labfd;

    .line 99
    .line 100
    :goto_0
    iget-object v3, v3, Labfd;->c:Labfe;

    .line 101
    .line 102
    if-nez v3, :cond_5

    .line 103
    .line 104
    sget-object v3, Labfe;->a:Labfe;

    .line 105
    .line 106
    :cond_5
    iget v3, v3, Labfe;->c:I

    .line 107
    .line 108
    sget-object v3, Lswj;->a:Lacjv;

    .line 109
    .line 110
    invoke-static {v3, v0}, Lacjv;->m(Lacjv;Lvqs;)V

    .line 111
    .line 112
    .line 113
    goto :goto_4

    .line 114
    :cond_6
    new-instance v3, Ljava/util/ArrayList;

    .line 115
    .line 116
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 117
    .line 118
    .line 119
    iget-object v8, p0, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 120
    .line 121
    invoke-virtual {v8}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->v()Labfg;

    .line 122
    .line 123
    .line 124
    move-result-object v8

    .line 125
    iget v9, v8, Labfg;->b:I

    .line 126
    .line 127
    if-ne v9, v1, :cond_7

    .line 128
    .line 129
    iget-object v8, v8, Labfg;->c:Ljava/lang/Object;

    .line 130
    .line 131
    check-cast v8, Labfb;

    .line 132
    .line 133
    goto :goto_1

    .line 134
    :cond_7
    sget-object v8, Labfb;->a:Labfb;

    .line 135
    .line 136
    :goto_1
    iget-object v8, v8, Labfb;->b:Laaxu;

    .line 137
    .line 138
    invoke-interface {v8}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 139
    .line 140
    .line 141
    move-result-object v8

    .line 142
    :goto_2
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 143
    .line 144
    .line 145
    move-result v9

    .line 146
    if-eqz v9, :cond_8

    .line 147
    .line 148
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 149
    .line 150
    .line 151
    move-result-object v9

    .line 152
    check-cast v9, Labfe;

    .line 153
    .line 154
    iget v9, v9, Labfe;->c:I

    .line 155
    .line 156
    add-int/2addr v9, v5

    .line 157
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 158
    .line 159
    .line 160
    move-result-object v9

    .line 161
    invoke-interface {v3, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 162
    .line 163
    .line 164
    goto :goto_2

    .line 165
    :cond_8
    sget-object v8, Lswj;->a:Lacjv;

    .line 166
    .line 167
    invoke-static {v3}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 168
    .line 169
    .line 170
    invoke-static {v8, v0}, Lacjv;->m(Lacjv;Lvqs;)V

    .line 171
    .line 172
    .line 173
    goto :goto_4

    .line 174
    :cond_9
    iget-object v3, p0, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 175
    .line 176
    invoke-virtual {v3}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->v()Labfg;

    .line 177
    .line 178
    .line 179
    move-result-object v3

    .line 180
    iget v8, v3, Labfg;->b:I

    .line 181
    .line 182
    if-ne v8, v6, :cond_a

    .line 183
    .line 184
    iget-object v3, v3, Labfg;->c:Ljava/lang/Object;

    .line 185
    .line 186
    check-cast v3, Labff;

    .line 187
    .line 188
    goto :goto_3

    .line 189
    :cond_a
    sget-object v3, Labff;->a:Labff;

    .line 190
    .line 191
    :goto_3
    iget-object v3, v3, Labff;->c:Labfe;

    .line 192
    .line 193
    if-nez v3, :cond_b

    .line 194
    .line 195
    sget-object v3, Labfe;->a:Labfe;

    .line 196
    .line 197
    :cond_b
    iget v3, v3, Labfe;->c:I

    .line 198
    .line 199
    sget-object v3, Lswj;->a:Lacjv;

    .line 200
    .line 201
    invoke-static {v3, v0}, Lacjv;->m(Lacjv;Lvqs;)V

    .line 202
    .line 203
    .line 204
    :cond_c
    :goto_4
    sget-object v0, Lvri;->c:Lswj;

    .line 205
    .line 206
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 207
    .line 208
    invoke-static {v0}, Labyd;->b(Landroid/content/Context;)Z

    .line 209
    .line 210
    .line 211
    move-result v0

    .line 212
    invoke-static {v0}, Lvri;->b(Z)Z

    .line 213
    .line 214
    .line 215
    move-result v0

    .line 216
    const/4 v3, 0x5

    .line 217
    if-nez v0, :cond_d

    .line 218
    .line 219
    invoke-virtual {p0}, Lvqn;->d()I

    .line 220
    .line 221
    .line 222
    move-result v0

    .line 223
    iget-object v8, v2, Labfp;->g:Laaxu;

    .line 224
    .line 225
    invoke-interface {v8, v0}, Laaxu;->get(I)Ljava/lang/Object;

    .line 226
    .line 227
    .line 228
    move-result-object v0

    .line 229
    check-cast v0, Labfv;

    .line 230
    .line 231
    invoke-virtual {p0}, Lvqn;->l()Z

    .line 232
    .line 233
    .line 234
    move-result v8

    .line 235
    if-eqz v8, :cond_d

    .line 236
    .line 237
    iget v0, v0, Labfv;->i:I

    .line 238
    .line 239
    invoke-static {v0}, La;->aD(I)I

    .line 240
    .line 241
    .line 242
    move-result v0

    .line 243
    if-eqz v0, :cond_d

    .line 244
    .line 245
    if-ne v0, v3, :cond_d

    .line 246
    .line 247
    invoke-virtual {p0, v4}, Lvqn;->j(Z)V

    .line 248
    .line 249
    .line 250
    :cond_d
    iget-object v0, p0, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 251
    .line 252
    invoke-virtual {v0}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->v()Labfg;

    .line 253
    .line 254
    .line 255
    move-result-object v0

    .line 256
    if-eqz v0, :cond_e

    .line 257
    .line 258
    iget-object v8, p0, Lvqn;->f:Lvqt;

    .line 259
    .line 260
    iput-object v0, v8, Lvqt;->a:Labfg;

    .line 261
    .line 262
    :cond_e
    invoke-static {}, Lvri;->a()Z

    .line 263
    .line 264
    .line 265
    move-result v0

    .line 266
    if-eqz v0, :cond_29

    .line 267
    .line 268
    iget-object v0, p0, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 269
    .line 270
    if-nez v0, :cond_f

    .line 271
    .line 272
    invoke-direct {p0}, Lvqn;->o()V

    .line 273
    .line 274
    .line 275
    return-void

    .line 276
    :cond_f
    invoke-virtual {v0}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->u()Lvrp;

    .line 277
    .line 278
    .line 279
    move-result-object v0

    .line 280
    iget-object v0, v0, Lvrp;->a:Labfv;

    .line 281
    .line 282
    iget-object v8, v0, Labfv;->k:Labfu;

    .line 283
    .line 284
    if-nez v8, :cond_10

    .line 285
    .line 286
    sget-object v8, Labfu;->a:Labfu;

    .line 287
    .line 288
    :cond_10
    iget v8, v8, Labfu;->b:I

    .line 289
    .line 290
    and-int/2addr v8, v4

    .line 291
    if-eqz v8, :cond_13

    .line 292
    .line 293
    iget-object v8, v0, Labfv;->k:Labfu;

    .line 294
    .line 295
    if-nez v8, :cond_11

    .line 296
    .line 297
    sget-object v8, Labfu;->a:Labfu;

    .line 298
    .line 299
    :cond_11
    iget-object v8, v8, Labfu;->d:Labeo;

    .line 300
    .line 301
    if-nez v8, :cond_12

    .line 302
    .line 303
    sget-object v8, Labeo;->a:Labeo;

    .line 304
    .line 305
    :cond_12
    iget v8, v8, Labeo;->b:I

    .line 306
    .line 307
    invoke-static {v8}, La;->aw(I)I

    .line 308
    .line 309
    .line 310
    move-result v8

    .line 311
    if-eqz v8, :cond_13

    .line 312
    .line 313
    if-ne v8, v3, :cond_13

    .line 314
    .line 315
    invoke-direct {p0}, Lvqn;->q()V

    .line 316
    .line 317
    .line 318
    return-void

    .line 319
    :cond_13
    sget-object v8, Lvri;->c:Lswj;

    .line 320
    .line 321
    sget-object v8, Lvri;->b:Landroid/content/Context;

    .line 322
    .line 323
    invoke-static {v8}, Labxn;->b(Landroid/content/Context;)Z

    .line 324
    .line 325
    .line 326
    move-result v8

    .line 327
    invoke-static {v8}, Lvri;->c(Z)Z

    .line 328
    .line 329
    .line 330
    move-result v8

    .line 331
    const/4 v9, 0x0

    .line 332
    if-eqz v8, :cond_19

    .line 333
    .line 334
    iget v8, v0, Labfv;->i:I

    .line 335
    .line 336
    invoke-static {v8}, La;->aD(I)I

    .line 337
    .line 338
    .line 339
    move-result v8

    .line 340
    if-eqz v8, :cond_19

    .line 341
    .line 342
    if-ne v8, v3, :cond_19

    .line 343
    .line 344
    iget-object v1, p0, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 345
    .line 346
    invoke-virtual {v1}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->v()Labfg;

    .line 347
    .line 348
    .line 349
    move-result-object v1

    .line 350
    iget v3, v1, Labfg;->b:I

    .line 351
    .line 352
    if-ne v3, v7, :cond_14

    .line 353
    .line 354
    iget-object v1, v1, Labfg;->c:Ljava/lang/Object;

    .line 355
    .line 356
    check-cast v1, Labfd;

    .line 357
    .line 358
    goto :goto_5

    .line 359
    :cond_14
    sget-object v1, Labfd;->a:Labfd;

    .line 360
    .line 361
    :goto_5
    iget-object v1, v1, Labfd;->c:Labfe;

    .line 362
    .line 363
    if-nez v1, :cond_15

    .line 364
    .line 365
    sget-object v1, Labfe;->a:Labfe;

    .line 366
    .line 367
    :cond_15
    iget v1, v1, Labfe;->c:I

    .line 368
    .line 369
    new-instance v3, Laeku;

    .line 370
    .line 371
    const/4 v4, 0x0

    .line 372
    invoke-direct {v3, v4, v4}, Laeku;-><init>([B[B)V

    .line 373
    .line 374
    .line 375
    iget-object v4, p0, Lvqn;->n:Lwze;

    .line 376
    .line 377
    iget-object v6, v2, Labfp;->g:Laaxu;

    .line 378
    .line 379
    invoke-interface {v6}, Laaxu;->size()I

    .line 380
    .line 381
    .line 382
    move-result v6

    .line 383
    invoke-virtual {v3, v4, v6, v1, v0}, Laeku;->b(Lwze;IILabfv;)I

    .line 384
    .line 385
    .line 386
    move-result v0

    .line 387
    if-ne v0, v5, :cond_16

    .line 388
    .line 389
    invoke-direct {p0}, Lvqn;->o()V

    .line 390
    .line 391
    .line 392
    return-void

    .line 393
    :cond_16
    add-int/lit8 v1, v0, -0x1

    .line 394
    .line 395
    iget-object v2, v2, Labfp;->g:Laaxu;

    .line 396
    .line 397
    invoke-interface {v2}, Laaxu;->size()I

    .line 398
    .line 399
    .line 400
    move-result v2

    .line 401
    if-eq v1, v2, :cond_18

    .line 402
    .line 403
    iget-object v1, p0, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 404
    .line 405
    iget-object v1, v1, Lcql;->b:Lcqb;

    .line 406
    .line 407
    check-cast v1, Lvtm;

    .line 408
    .line 409
    if-eqz v1, :cond_17

    .line 410
    .line 411
    invoke-virtual {v1, v0}, Lvtm;->n(I)I

    .line 412
    .line 413
    .line 414
    move-result v9

    .line 415
    :cond_17
    invoke-direct {p0, v9}, Lvqn;->p(I)V

    .line 416
    .line 417
    .line 418
    return-void

    .line 419
    :cond_18
    invoke-direct {p0}, Lvqn;->q()V

    .line 420
    .line 421
    .line 422
    return-void

    .line 423
    :cond_19
    sget-object v2, Lvri;->c:Lswj;

    .line 424
    .line 425
    sget-object v2, Lvri;->b:Landroid/content/Context;

    .line 426
    .line 427
    invoke-static {v2}, Labxn;->a(Landroid/content/Context;)Z

    .line 428
    .line 429
    .line 430
    move-result v2

    .line 431
    invoke-static {v2}, Lvri;->c(Z)Z

    .line 432
    .line 433
    .line 434
    move-result v2

    .line 435
    if-eqz v2, :cond_28

    .line 436
    .line 437
    iget v2, v0, Labfv;->i:I

    .line 438
    .line 439
    invoke-static {v2}, La;->aD(I)I

    .line 440
    .line 441
    .line 442
    move-result v2

    .line 443
    if-eqz v2, :cond_28

    .line 444
    .line 445
    if-ne v2, v1, :cond_28

    .line 446
    .line 447
    sget-object v2, Labem;->a:Labem;

    .line 448
    .line 449
    iget v3, v0, Labfv;->c:I

    .line 450
    .line 451
    if-ne v3, v7, :cond_1a

    .line 452
    .line 453
    iget-object v3, v0, Labfv;->d:Ljava/lang/Object;

    .line 454
    .line 455
    check-cast v3, Labgf;

    .line 456
    .line 457
    goto :goto_6

    .line 458
    :cond_1a
    sget-object v3, Labgf;->a:Labgf;

    .line 459
    .line 460
    :goto_6
    iget-object v3, v3, Labgf;->c:Laben;

    .line 461
    .line 462
    if-nez v3, :cond_1b

    .line 463
    .line 464
    sget-object v3, Laben;->a:Laben;

    .line 465
    .line 466
    :cond_1b
    iget-object v3, v3, Laben;->b:Laaxu;

    .line 467
    .line 468
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 469
    .line 470
    .line 471
    move-result-object v3

    .line 472
    :goto_7
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 473
    .line 474
    .line 475
    move-result v5

    .line 476
    if-eqz v5, :cond_1f

    .line 477
    .line 478
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 479
    .line 480
    .line 481
    move-result-object v5

    .line 482
    check-cast v5, Labem;

    .line 483
    .line 484
    iget v8, v5, Labem;->d:I

    .line 485
    .line 486
    iget-object v10, p0, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 487
    .line 488
    invoke-virtual {v10}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->v()Labfg;

    .line 489
    .line 490
    .line 491
    move-result-object v10

    .line 492
    iget v11, v10, Labfg;->b:I

    .line 493
    .line 494
    if-ne v11, v6, :cond_1c

    .line 495
    .line 496
    iget-object v10, v10, Labfg;->c:Ljava/lang/Object;

    .line 497
    .line 498
    check-cast v10, Labff;

    .line 499
    .line 500
    goto :goto_8

    .line 501
    :cond_1c
    sget-object v10, Labff;->a:Labff;

    .line 502
    .line 503
    :goto_8
    iget-object v10, v10, Labff;->c:Labfe;

    .line 504
    .line 505
    if-nez v10, :cond_1d

    .line 506
    .line 507
    sget-object v10, Labfe;->a:Labfe;

    .line 508
    .line 509
    :cond_1d
    iget v10, v10, Labfe;->c:I

    .line 510
    .line 511
    if-ne v8, v10, :cond_1e

    .line 512
    .line 513
    move-object v2, v5

    .line 514
    goto :goto_9

    .line 515
    :cond_1e
    goto :goto_7

    .line 516
    :cond_1f
    :goto_9
    iget v3, v0, Labfv;->c:I

    .line 517
    .line 518
    if-ne v3, v7, :cond_20

    .line 519
    .line 520
    iget-object v0, v0, Labfv;->d:Ljava/lang/Object;

    .line 521
    .line 522
    check-cast v0, Labgf;

    .line 523
    .line 524
    goto :goto_a

    .line 525
    :cond_20
    sget-object v0, Labgf;->a:Labgf;

    .line 526
    .line 527
    :goto_a
    iget v0, v0, Labgf;->b:I

    .line 528
    .line 529
    and-int/2addr v0, v4

    .line 530
    if-eqz v0, :cond_27

    .line 531
    .line 532
    iget v0, v2, Labem;->b:I

    .line 533
    .line 534
    and-int/2addr v0, v4

    .line 535
    if-eqz v0, :cond_27

    .line 536
    .line 537
    iget-object v0, v2, Labem;->g:Labeo;

    .line 538
    .line 539
    if-nez v0, :cond_21

    .line 540
    .line 541
    sget-object v0, Labeo;->a:Labeo;

    .line 542
    .line 543
    :cond_21
    iget v0, v0, Labeo;->b:I

    .line 544
    .line 545
    invoke-static {v0}, La;->aw(I)I

    .line 546
    .line 547
    .line 548
    move-result v0

    .line 549
    if-eqz v0, :cond_22

    .line 550
    .line 551
    move v4, v0

    .line 552
    :cond_22
    add-int/lit8 v4, v4, -0x2

    .line 553
    .line 554
    if-eq v4, v6, :cond_24

    .line 555
    .line 556
    if-eq v4, v1, :cond_23

    .line 557
    .line 558
    invoke-direct {p0}, Lvqn;->o()V

    .line 559
    .line 560
    .line 561
    goto :goto_b

    .line 562
    :cond_23
    invoke-direct {p0}, Lvqn;->q()V

    .line 563
    .line 564
    .line 565
    goto :goto_b

    .line 566
    :cond_24
    iget-object v0, v2, Labem;->g:Labeo;

    .line 567
    .line 568
    if-nez v0, :cond_25

    .line 569
    .line 570
    sget-object v0, Labeo;->a:Labeo;

    .line 571
    .line 572
    :cond_25
    iget-object v0, v0, Labeo;->c:Ljava/lang/String;

    .line 573
    .line 574
    iget-object v1, p0, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 575
    .line 576
    iget-object v1, v1, Lcql;->b:Lcqb;

    .line 577
    .line 578
    check-cast v1, Lvtm;

    .line 579
    .line 580
    if-eqz v1, :cond_26

    .line 581
    .line 582
    iget-object v2, p0, Lvqn;->n:Lwze;

    .line 583
    .line 584
    invoke-virtual {v2, v0}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 585
    .line 586
    .line 587
    move-result v2

    .line 588
    if-eqz v2, :cond_26

    .line 589
    .line 590
    iget-object v2, p0, Lvqn;->n:Lwze;

    .line 591
    .line 592
    invoke-virtual {v2, v0}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 593
    .line 594
    .line 595
    move-result-object v0

    .line 596
    check-cast v0, Ljava/lang/Integer;

    .line 597
    .line 598
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 599
    .line 600
    .line 601
    move-result v0

    .line 602
    invoke-virtual {v1, v0}, Lvtm;->n(I)I

    .line 603
    .line 604
    .line 605
    move-result v9

    .line 606
    :cond_26
    invoke-direct {p0, v9}, Lvqn;->p(I)V

    .line 607
    .line 608
    .line 609
    goto :goto_b

    .line 610
    :cond_27
    invoke-direct {p0}, Lvqn;->o()V

    .line 611
    .line 612
    .line 613
    goto :goto_b

    .line 614
    :cond_28
    invoke-direct {p0}, Lvqn;->o()V

    .line 615
    .line 616
    .line 617
    goto :goto_b

    .line 618
    :cond_29
    invoke-direct {p0}, Lvqn;->o()V

    .line 619
    .line 620
    .line 621
    :goto_b
    return-void
.end method

.method public final h(Z)V
    .locals 1

    .line 1
    const v0, 0x7f0b293b

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Lvqn;->b(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    check-cast p0, Lcom/google/android/material/button/MaterialButton;

    .line 9
    .line 10
    if-eqz p0, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0}, Lcom/google/android/material/button/MaterialButton;->isEnabled()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eq v0, p1, :cond_0

    .line 17
    .line 18
    invoke-virtual {p0, p1}, Lcom/google/android/material/button/MaterialButton;->setEnabled(Z)V

    .line 19
    .line 20
    .line 21
    :cond_0
    return-void
.end method

.method public final i(Ljava/lang/String;)V
    .locals 7

    .line 1
    new-instance v6, Lvtd;

    .line 2
    .line 3
    const/4 v0, 0x2

    .line 4
    invoke-direct {v6, p0, p1, v0}, Lvtd;-><init>(Ljava/lang/Object;Ljava/lang/String;I)V

    .line 5
    .line 6
    .line 7
    iget-object v1, p0, Lvqn;->c:Labfp;

    .line 8
    .line 9
    iget-object v2, v1, Labfp;->i:Labfm;

    .line 10
    .line 11
    if-nez v2, :cond_0

    .line 12
    .line 13
    sget-object v2, Labfm;->a:Labfm;

    .line 14
    .line 15
    :cond_0
    iget v2, v2, Labfm;->b:I

    .line 16
    .line 17
    and-int/lit8 v2, v2, 0x1

    .line 18
    .line 19
    const/4 v3, 0x0

    .line 20
    if-eqz v2, :cond_3

    .line 21
    .line 22
    iget-object v2, v1, Labfp;->i:Labfm;

    .line 23
    .line 24
    if-nez v2, :cond_1

    .line 25
    .line 26
    sget-object v2, Labfm;->a:Labfm;

    .line 27
    .line 28
    :cond_1
    iget-object v2, v2, Labfm;->c:Ljava/lang/String;

    .line 29
    .line 30
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 31
    .line 32
    .line 33
    move-result v2

    .line 34
    if-lez v2, :cond_3

    .line 35
    .line 36
    iget-object v2, v1, Labfp;->i:Labfm;

    .line 37
    .line 38
    if-nez v2, :cond_2

    .line 39
    .line 40
    sget-object v2, Labfm;->a:Labfm;

    .line 41
    .line 42
    :cond_2
    iget-object v2, v2, Labfm;->c:Ljava/lang/String;

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_3
    move-object v2, v3

    .line 46
    :goto_0
    iget-object v4, v1, Labfp;->i:Labfm;

    .line 47
    .line 48
    if-nez v4, :cond_4

    .line 49
    .line 50
    sget-object v5, Labfm;->a:Labfm;

    .line 51
    .line 52
    goto :goto_1

    .line 53
    :cond_4
    move-object v5, v4

    .line 54
    :goto_1
    iget v5, v5, Labfm;->b:I

    .line 55
    .line 56
    and-int/2addr v5, v0

    .line 57
    if-eqz v5, :cond_7

    .line 58
    .line 59
    if-nez v4, :cond_5

    .line 60
    .line 61
    sget-object v4, Labfm;->a:Labfm;

    .line 62
    .line 63
    :cond_5
    iget-object v0, v4, Labfm;->d:Ljava/lang/String;

    .line 64
    .line 65
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 66
    .line 67
    .line 68
    move-result v0

    .line 69
    if-lez v0, :cond_7

    .line 70
    .line 71
    iget-object v0, v1, Labfp;->i:Labfm;

    .line 72
    .line 73
    if-nez v0, :cond_6

    .line 74
    .line 75
    sget-object v0, Labfm;->a:Labfm;

    .line 76
    .line 77
    :cond_6
    iget-object v0, v0, Labfm;->d:Ljava/lang/String;

    .line 78
    .line 79
    move-object v4, v0

    .line 80
    goto :goto_2

    .line 81
    :cond_7
    move-object v4, v3

    .line 82
    :goto_2
    iget-object v0, v1, Labfp;->i:Labfm;

    .line 83
    .line 84
    if-nez v0, :cond_8

    .line 85
    .line 86
    sget-object v5, Labfm;->a:Labfm;

    .line 87
    .line 88
    goto :goto_3

    .line 89
    :cond_8
    move-object v5, v0

    .line 90
    :goto_3
    iget v5, v5, Labfm;->b:I

    .line 91
    .line 92
    and-int/lit8 v5, v5, 0x4

    .line 93
    .line 94
    if-eqz v5, :cond_b

    .line 95
    .line 96
    if-nez v0, :cond_9

    .line 97
    .line 98
    sget-object v0, Labfm;->a:Labfm;

    .line 99
    .line 100
    :cond_9
    iget-object v0, v0, Labfm;->e:Ljava/lang/String;

    .line 101
    .line 102
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 103
    .line 104
    .line 105
    move-result v0

    .line 106
    if-lez v0, :cond_b

    .line 107
    .line 108
    iget-object v0, v1, Labfp;->i:Labfm;

    .line 109
    .line 110
    if-nez v0, :cond_a

    .line 111
    .line 112
    sget-object v0, Labfm;->a:Labfm;

    .line 113
    .line 114
    :cond_a
    iget-object v3, v0, Labfm;->e:Ljava/lang/String;

    .line 115
    .line 116
    :cond_b
    move-object v5, v3

    .line 117
    iget-object v0, p0, Lvqn;->l:Lvtf;

    .line 118
    .line 119
    invoke-interface {v0}, Lvtf;->m()Landroid/app/Activity;

    .line 120
    .line 121
    .line 122
    move-result-object v0

    .line 123
    const v1, 0x7f0b2934

    .line 124
    .line 125
    .line 126
    invoke-virtual {p0, v1}, Lvqn;->b(I)Landroid/view/View;

    .line 127
    .line 128
    .line 129
    move-result-object p0

    .line 130
    move-object v1, p0

    .line 131
    check-cast v1, Landroid/widget/TextView;

    .line 132
    .line 133
    move-object v3, v2

    .line 134
    move-object v2, p1

    .line 135
    invoke-static/range {v0 .. v6}, Lswj;->s(Landroid/app/Activity;Landroid/widget/TextView;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lvrg;)V

    .line 136
    .line 137
    .line 138
    return-void
.end method

.method public final j(Z)V
    .locals 1

    .line 1
    const v0, 0x7f0b293b

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Lvqn;->b(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    check-cast p0, Lcom/google/android/material/button/MaterialButton;

    .line 9
    .line 10
    if-eqz p0, :cond_1

    .line 11
    .line 12
    const/4 v0, 0x1

    .line 13
    if-eq v0, p1, :cond_0

    .line 14
    .line 15
    const/16 p1, 0x8

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 p1, 0x0

    .line 19
    :goto_0
    invoke-virtual {p0, p1}, Lcom/google/android/material/button/MaterialButton;->setVisibility(I)V

    .line 20
    .line 21
    .line 22
    :cond_1
    return-void
.end method

.method public final k()V
    .locals 1

    .line 1
    const v0, 0x7f0b293b

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Lvqn;->b(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Lcom/google/android/material/button/MaterialButton;

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget-object p0, p0, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 13
    .line 14
    invoke-virtual {p0}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->A()Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    if-eqz p0, :cond_0

    .line 19
    .line 20
    const p0, 0x7f1410ef

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0, p0}, Lcom/google/android/material/button/MaterialButton;->setText(I)V

    .line 24
    .line 25
    .line 26
    :cond_0
    return-void
.end method

.method public final l()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lvqn;->c:Labfp;

    .line 2
    .line 3
    invoke-static {p0}, Lvrk;->n(Labfp;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final m(I)V
    .locals 1

    .line 1
    iget-object v0, p0, Lvqn;->f:Lvqt;

    .line 2
    .line 3
    iput p1, v0, Lvqt;->g:I

    .line 4
    .line 5
    iget-object p1, p0, Lvqn;->o:Limy;

    .line 6
    .line 7
    iget-object p0, p0, Lvqn;->c:Labfp;

    .line 8
    .line 9
    invoke-static {p0}, Lvrk;->l(Labfp;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    invoke-virtual {p1, v0, p0}, Limy;->e(Lvqt;Z)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final n()V
    .locals 2

    .line 1
    const v0, 0x7f0b2933

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Lvqn;->b(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    const/16 v1, 0x8

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 11
    .line 12
    .line 13
    const v0, 0x7f0b2934

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0, v0}, Lvqn;->b(I)Landroid/view/View;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-virtual {p0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 21
    .line 22
    .line 23
    return-void
.end method
