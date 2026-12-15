.class public final Lfcn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrft;


# static fields
.field private static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/latin/preference/LatinPreferenceInitializer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfcn;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public static d(Landroid/content/Context;Ljava/util/Collection;)V
    .locals 9

    .line 1
    const/16 v0, 0x16

    .line 2
    .line 3
    new-array v0, v0, [Lrft;

    .line 4
    .line 5
    new-instance v1, Lrgb;

    .line 6
    .line 7
    invoke-direct {v1}, Lrgb;-><init>()V

    .line 8
    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    aput-object v1, v0, v2

    .line 12
    .line 13
    new-instance v1, Lrgh;

    .line 14
    .line 15
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 16
    .line 17
    .line 18
    const/4 v3, 0x1

    .line 19
    aput-object v1, v0, v3

    .line 20
    .line 21
    new-instance v1, Lpyx;

    .line 22
    .line 23
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 24
    .line 25
    .line 26
    const/4 v4, 0x2

    .line 27
    aput-object v1, v0, v4

    .line 28
    .line 29
    new-instance v1, Lfbu;

    .line 30
    .line 31
    const/4 v5, 0x7

    .line 32
    invoke-direct {v1, v5}, Lfbu;-><init>(I)V

    .line 33
    .line 34
    .line 35
    const/4 v6, 0x3

    .line 36
    aput-object v1, v0, v6

    .line 37
    .line 38
    new-instance v1, Lfbu;

    .line 39
    .line 40
    invoke-direct {v1, v3}, Lfbu;-><init>(I)V

    .line 41
    .line 42
    .line 43
    const/4 v7, 0x4

    .line 44
    aput-object v1, v0, v7

    .line 45
    .line 46
    new-instance v1, Lfbu;

    .line 47
    .line 48
    const/4 v8, 0x5

    .line 49
    invoke-direct {v1, v8}, Lfbu;-><init>(I)V

    .line 50
    .line 51
    .line 52
    aput-object v1, v0, v8

    .line 53
    .line 54
    new-instance v1, Lfcl;

    .line 55
    .line 56
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 57
    .line 58
    .line 59
    const/4 v8, 0x6

    .line 60
    aput-object v1, v0, v8

    .line 61
    .line 62
    new-instance v1, Lfcq;

    .line 63
    .line 64
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 65
    .line 66
    .line 67
    aput-object v1, v0, v5

    .line 68
    .line 69
    new-instance v1, Lfbu;

    .line 70
    .line 71
    invoke-direct {v1, v6}, Lfbu;-><init>(I)V

    .line 72
    .line 73
    .line 74
    const/16 v5, 0x8

    .line 75
    .line 76
    aput-object v1, v0, v5

    .line 77
    .line 78
    new-instance v1, Lfbu;

    .line 79
    .line 80
    invoke-direct {v1, v7}, Lfbu;-><init>(I)V

    .line 81
    .line 82
    .line 83
    const/16 v6, 0x9

    .line 84
    .line 85
    aput-object v1, v0, v6

    .line 86
    .line 87
    new-instance v1, Lfbu;

    .line 88
    .line 89
    invoke-direct {v1, v5}, Lfbu;-><init>(I)V

    .line 90
    .line 91
    .line 92
    const/16 v5, 0xa

    .line 93
    .line 94
    aput-object v1, v0, v5

    .line 95
    .line 96
    new-instance v1, Lgog;

    .line 97
    .line 98
    invoke-direct {v1}, Lgog;-><init>()V

    .line 99
    .line 100
    .line 101
    const/16 v5, 0xb

    .line 102
    .line 103
    aput-object v1, v0, v5

    .line 104
    .line 105
    new-instance v1, Lfdc;

    .line 106
    .line 107
    invoke-direct {v1, p0}, Lfdc;-><init>(Landroid/content/Context;)V

    .line 108
    .line 109
    .line 110
    const/16 v5, 0xc

    .line 111
    .line 112
    aput-object v1, v0, v5

    .line 113
    .line 114
    new-instance v1, Lrgg;

    .line 115
    .line 116
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 117
    .line 118
    .line 119
    const/16 v5, 0xd

    .line 120
    .line 121
    aput-object v1, v0, v5

    .line 122
    .line 123
    new-instance v1, Lfbu;

    .line 124
    .line 125
    invoke-direct {v1, v2}, Lfbu;-><init>(I)V

    .line 126
    .line 127
    .line 128
    const/16 v5, 0xe

    .line 129
    .line 130
    aput-object v1, v0, v5

    .line 131
    .line 132
    new-instance v1, Lfbu;

    .line 133
    .line 134
    invoke-direct {v1, v8}, Lfbu;-><init>(I)V

    .line 135
    .line 136
    .line 137
    const/16 v5, 0xf

    .line 138
    .line 139
    aput-object v1, v0, v5

    .line 140
    .line 141
    new-instance v1, Lfbu;

    .line 142
    .line 143
    invoke-direct {v1, v4}, Lfbu;-><init>(I)V

    .line 144
    .line 145
    .line 146
    const/16 v5, 0x10

    .line 147
    .line 148
    aput-object v1, v0, v5

    .line 149
    .line 150
    new-instance v1, Lrge;

    .line 151
    .line 152
    new-instance v5, Lfcm;

    .line 153
    .line 154
    invoke-direct {v5, v3}, Lfcm;-><init>(I)V

    .line 155
    .line 156
    .line 157
    new-instance v6, Lfcm;

    .line 158
    .line 159
    invoke-direct {v6, v2}, Lfcm;-><init>(I)V

    .line 160
    .line 161
    .line 162
    invoke-static {v5, v6}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 163
    .line 164
    .line 165
    move-result-object v5

    .line 166
    invoke-direct {v1, v5}, Lrge;-><init>(Lwyx;)V

    .line 167
    .line 168
    .line 169
    const/16 v5, 0x11

    .line 170
    .line 171
    aput-object v1, v0, v5

    .line 172
    .line 173
    new-instance v1, Lfcn;

    .line 174
    .line 175
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 176
    .line 177
    .line 178
    const/16 v5, 0x12

    .line 179
    .line 180
    aput-object v1, v0, v5

    .line 181
    .line 182
    new-instance v1, Lqqg;

    .line 183
    .line 184
    invoke-direct {v1, p0, v2}, Lqqg;-><init>(Landroid/content/Context;I)V

    .line 185
    .line 186
    .line 187
    const/16 v2, 0x13

    .line 188
    .line 189
    aput-object v1, v0, v2

    .line 190
    .line 191
    new-instance v1, Lqqg;

    .line 192
    .line 193
    const/4 v2, 0x0

    .line 194
    invoke-direct {v1, p0, v3, v2}, Lqqg;-><init>(Landroid/content/Context;I[B)V

    .line 195
    .line 196
    .line 197
    const/16 p0, 0x14

    .line 198
    .line 199
    aput-object v1, v0, p0

    .line 200
    .line 201
    new-instance p0, Lqqg;

    .line 202
    .line 203
    invoke-direct {p0, v4}, Lqqg;-><init>(I)V

    .line 204
    .line 205
    .line 206
    const/16 v1, 0x15

    .line 207
    .line 208
    aput-object p0, v0, v1

    .line 209
    .line 210
    invoke-static {p1, v0}, Ljava/util/Collections;->addAll(Ljava/util/Collection;[Ljava/lang/Object;)Z

    .line 211
    .line 212
    .line 213
    return-void
.end method

.method private static e(Landroid/content/Context;)Z
    .locals 12

    .line 1
    new-instance v0, Lohx;

    .line 2
    .line 3
    invoke-direct {v0}, Lohx;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v1, Lohx;

    .line 7
    .line 8
    invoke-direct {v1}, Lohx;-><init>()V

    .line 9
    .line 10
    .line 11
    const/4 v2, 0x1

    .line 12
    :try_start_0
    invoke-static {}, Lrrh;->e()Z

    .line 13
    .line 14
    .line 15
    move-result v3

    .line 16
    const/4 v4, 0x0

    .line 17
    if-eqz v3, :cond_0

    .line 18
    .line 19
    const v3, 0x7f1403e9

    .line 20
    .line 21
    .line 22
    invoke-virtual {p0, v3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    const/4 v3, 0x0

    .line 27
    invoke-static {p0, v3}, Landroid/graphics/Typeface;->create(Ljava/lang/String;I)Landroid/graphics/Typeface;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    goto :goto_0

    .line 32
    :cond_0
    sget-object v3, Lbkw;->a:Ljava/util/WeakHashMap;

    .line 33
    .line 34
    invoke-virtual {p0}, Landroid/content/Context;->isRestricted()Z

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    if-eqz v3, :cond_1

    .line 39
    .line 40
    move-object p0, v4

    .line 41
    goto :goto_0

    .line 42
    :cond_1
    new-instance v7, Landroid/util/TypedValue;

    .line 43
    .line 44
    invoke-direct {v7}, Landroid/util/TypedValue;-><init>()V

    .line 45
    .line 46
    .line 47
    const/4 v10, 0x0

    .line 48
    const/4 v11, 0x0

    .line 49
    const v6, 0x7f090041

    .line 50
    .line 51
    .line 52
    const/4 v8, 0x0

    .line 53
    const/4 v9, 0x0

    .line 54
    move-object v5, p0

    .line 55
    invoke-static/range {v5 .. v11}, Lbkw;->b(Landroid/content/Context;ILandroid/util/TypedValue;ILbku;ZZ)Landroid/graphics/Typeface;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    :goto_0
    if-eqz p0, :cond_2

    .line 60
    .line 61
    iget-object v3, v1, Lohx;->a:Landroid/text/TextPaint;

    .line 62
    .line 63
    invoke-virtual {v3, p0}, Landroid/text/TextPaint;->setTypeface(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;
    :try_end_0
    .catch Landroid/content/res/Resources$NotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 64
    .line 65
    .line 66
    :cond_2
    const/16 p0, 0x41

    .line 67
    .line 68
    const/16 v3, 0x5a

    .line 69
    .line 70
    invoke-static {p0, v3}, Lj$/util/stream/IntStream$-CC;->rangeClosed(II)Lj$/util/stream/IntStream;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    new-instance v3, Lhww;

    .line 75
    .line 76
    invoke-direct {v3, v2}, Lhww;-><init>(I)V

    .line 77
    .line 78
    .line 79
    invoke-interface {p0, v3}, Lj$/util/stream/IntStream;->mapToObj(Ljava/util/function/IntFunction;)Lj$/util/stream/Stream;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    new-instance v3, Lfqu;

    .line 84
    .line 85
    invoke-direct {v3, v0, v1, v2, v4}, Lfqu;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 86
    .line 87
    .line 88
    invoke-interface {p0, v3}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    new-instance v0, Lequ;

    .line 93
    .line 94
    const/4 v1, 0x5

    .line 95
    invoke-direct {v0, v1}, Lequ;-><init>(I)V

    .line 96
    .line 97
    .line 98
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->allMatch(Ljava/util/function/Predicate;)Z

    .line 99
    .line 100
    .line 101
    move-result v2

    .line 102
    goto :goto_1

    .line 103
    :catch_0
    sget-object p0, Lfcn;->a:Lxhg;

    .line 104
    .line 105
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    check-cast p0, Lxhd;

    .line 110
    .line 111
    const/16 v0, 0x111

    .line 112
    .line 113
    const-string v1, "LatinPreferenceInitializer.java"

    .line 114
    .line 115
    const-string v3, "com/google/android/apps/inputmethod/latin/preference/LatinPreferenceInitializer"

    .line 116
    .line 117
    const-string v4, "isSystemFontSameAsGboardFont"

    .line 118
    .line 119
    invoke-interface {p0, v3, v4, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 120
    .line 121
    .line 122
    move-result-object p0

    .line 123
    check-cast p0, Lxhd;

    .line 124
    .line 125
    const-string v0, "No Gboard font available. Hide the preference."

    .line 126
    .line 127
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 128
    .line 129
    .line 130
    :goto_1
    return v2
.end method


# virtual methods
.method public final synthetic a(Lrfs;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final b(Landroid/content/Context;Lrfs;)V
    .locals 4

    .line 1
    sget-boolean p0, Lrrh;->c:Z

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-static {p1}, Lfcn;->e(Landroid/content/Context;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_1

    .line 10
    .line 11
    :cond_0
    const p0, 0x7f140aa8

    .line 12
    .line 13
    .line 14
    invoke-virtual {p2, p0}, Lrfs;->g(I)V

    .line 15
    .line 16
    .line 17
    :cond_1
    sget-object p0, Lnvz;->a:Lomh;

    .line 18
    .line 19
    invoke-static {p1}, Lojp;->c(Landroid/content/Context;)Z

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    if-nez p0, :cond_2

    .line 24
    .line 25
    const p0, 0x7f14093a

    .line 26
    .line 27
    .line 28
    invoke-virtual {p2, p0}, Lrfs;->g(I)V

    .line 29
    .line 30
    .line 31
    :cond_2
    invoke-static {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    const-class v0, Lcom/google/android/apps/inputmethod/libs/search/fastaccessbar/FastAccessBarExtension;

    .line 36
    .line 37
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->m(Ljava/lang/Class;)Z

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    if-nez v0, :cond_3

    .line 42
    .line 43
    const v0, 0x7f140941

    .line 44
    .line 45
    .line 46
    invoke-virtual {p2, v0}, Lrfs;->g(I)V

    .line 47
    .line 48
    .line 49
    :cond_3
    const-class v0, Lgng;

    .line 50
    .line 51
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->m(Ljava/lang/Class;)Z

    .line 52
    .line 53
    .line 54
    move-result v0

    .line 55
    if-nez v0, :cond_4

    .line 56
    .line 57
    const v0, 0x7f14093b

    .line 58
    .line 59
    .line 60
    invoke-virtual {p2, v0}, Lrfs;->g(I)V

    .line 61
    .line 62
    .line 63
    :cond_4
    const-class v0, Lrqy;

    .line 64
    .line 65
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->m(Ljava/lang/Class;)Z

    .line 66
    .line 67
    .line 68
    move-result p0

    .line 69
    if-nez p0, :cond_5

    .line 70
    .line 71
    const p0, 0x7f14092a

    .line 72
    .line 73
    .line 74
    invoke-virtual {p2, p0}, Lrfs;->g(I)V

    .line 75
    .line 76
    .line 77
    :cond_5
    invoke-static {p1}, Lskm;->i(Landroid/content/Context;)Z

    .line 78
    .line 79
    .line 80
    move-result p0

    .line 81
    if-eqz p0, :cond_6

    .line 82
    .line 83
    const p0, 0x7f140bd9

    .line 84
    .line 85
    .line 86
    invoke-virtual {p2, p0}, Lrfs;->g(I)V

    .line 87
    .line 88
    .line 89
    :cond_6
    new-instance p0, Landroid/content/Intent;

    .line 90
    .line 91
    const-string v0, "com.google.android.googlequicksearchbox.action.VOICE_IME_SETTINGS"

    .line 92
    .line 93
    invoke-direct {p0, v0}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    invoke-static {p1, p0}, Lpna;->c(Landroid/content/Context;Landroid/content/Intent;)Z

    .line 97
    .line 98
    .line 99
    move-result p0

    .line 100
    if-nez p0, :cond_7

    .line 101
    .line 102
    const p0, 0x7f140a7b

    .line 103
    .line 104
    .line 105
    invoke-virtual {p2, p0}, Lrfs;->g(I)V

    .line 106
    .line 107
    .line 108
    :cond_7
    invoke-static {}, Lpvr;->w()Z

    .line 109
    .line 110
    .line 111
    move-result p0

    .line 112
    const v0, 0x7f140a96

    .line 113
    .line 114
    .line 115
    if-nez p0, :cond_8

    .line 116
    .line 117
    invoke-virtual {p2, v0}, Lrfs;->g(I)V

    .line 118
    .line 119
    .line 120
    goto :goto_0

    .line 121
    :cond_8
    invoke-static {p1}, Lpvr;->s(Landroid/content/Context;)Z

    .line 122
    .line 123
    .line 124
    move-result p0

    .line 125
    if-eqz p0, :cond_9

    .line 126
    .line 127
    invoke-virtual {p2, v0}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 128
    .line 129
    .line 130
    move-result-object p0

    .line 131
    if-eqz p0, :cond_9

    .line 132
    .line 133
    invoke-static {p0}, Lnrp;->u(Landroidx/preference/Preference;)V

    .line 134
    .line 135
    .line 136
    :cond_9
    :goto_0
    invoke-static {}, Lphn;->a()Lwyx;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 141
    .line 142
    .line 143
    move-result-object p0

    .line 144
    new-instance v0, Lequ;

    .line 145
    .line 146
    const/4 v1, 0x4

    .line 147
    invoke-direct {v0, v1}, Lequ;-><init>(I)V

    .line 148
    .line 149
    .line 150
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 151
    .line 152
    .line 153
    move-result p0

    .line 154
    if-nez p0, :cond_a

    .line 155
    .line 156
    const p0, 0x7f140a34

    .line 157
    .line 158
    .line 159
    invoke-virtual {p2, p0}, Lrfs;->g(I)V

    .line 160
    .line 161
    .line 162
    :cond_a
    invoke-static {p1}, Lttq;->c(Landroid/content/Context;)Z

    .line 163
    .line 164
    .line 165
    move-result p0

    .line 166
    if-nez p0, :cond_c

    .line 167
    .line 168
    const p0, 0x7f140a7a

    .line 169
    .line 170
    .line 171
    invoke-virtual {p2, p0}, Lrfs;->g(I)V

    .line 172
    .line 173
    .line 174
    const-string p0, "user"

    .line 175
    .line 176
    invoke-virtual {p1, p0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    move-result-object p0

    .line 180
    check-cast p0, Landroid/os/UserManager;

    .line 181
    .line 182
    if-eqz p0, :cond_c

    .line 183
    .line 184
    invoke-virtual {p0}, Landroid/os/UserManager;->getUserProfiles()Ljava/util/List;

    .line 185
    .line 186
    .line 187
    move-result-object p0

    .line 188
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 189
    .line 190
    .line 191
    move-result p0

    .line 192
    const/4 v0, 0x1

    .line 193
    if-gt p0, v0, :cond_c

    .line 194
    .line 195
    const p0, 0x7f140a67

    .line 196
    .line 197
    .line 198
    invoke-virtual {p2, p0}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 199
    .line 200
    .line 201
    move-result-object p0

    .line 202
    if-eqz p0, :cond_c

    .line 203
    .line 204
    invoke-static {p1}, Lttq;->f(Landroid/content/Context;)Z

    .line 205
    .line 206
    .line 207
    move-result v1

    .line 208
    if-eq v0, v1, :cond_b

    .line 209
    .line 210
    const v0, 0x7f140c33

    .line 211
    .line 212
    .line 213
    goto :goto_1

    .line 214
    :cond_b
    const v0, 0x7f140cc8

    .line 215
    .line 216
    .line 217
    :goto_1
    const-class v1, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryFragment;

    .line 218
    .line 219
    invoke-virtual {v1}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 220
    .line 221
    .line 222
    move-result-object v1

    .line 223
    iput-object v1, p0, Landroidx/preference/Preference;->t:Ljava/lang/String;

    .line 224
    .line 225
    invoke-virtual {p0}, Landroidx/preference/Preference;->s()Landroid/os/Bundle;

    .line 226
    .line 227
    .line 228
    move-result-object p0

    .line 229
    const-string v1, "ARG_KEY_TITLE_RES_ID"

    .line 230
    .line 231
    invoke-virtual {p0, v1, v0}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 232
    .line 233
    .line 234
    const-string v0, "ARG_KEY_LANGUAGE_TAG_LIST"

    .line 235
    .line 236
    invoke-static {}, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryPreference;->l()Ljava/util/ArrayList;

    .line 237
    .line 238
    .line 239
    move-result-object v1

    .line 240
    invoke-virtual {p0, v0, v1}, Landroid/os/Bundle;->putParcelableArrayList(Ljava/lang/String;Ljava/util/ArrayList;)V

    .line 241
    .line 242
    .line 243
    :cond_c
    invoke-static {p1}, Lmrb;->s(Landroid/content/Context;)Z

    .line 244
    .line 245
    .line 246
    move-result p0

    .line 247
    const v0, 0x7f1409b7

    .line 248
    .line 249
    .line 250
    const v1, 0x7f140960

    .line 251
    .line 252
    .line 253
    if-eqz p0, :cond_d

    .line 254
    .line 255
    invoke-virtual {p2, v1}, Lrfs;->g(I)V

    .line 256
    .line 257
    .line 258
    invoke-virtual {p2, v0}, Lrfs;->j(I)V

    .line 259
    .line 260
    .line 261
    goto :goto_2

    .line 262
    :cond_d
    invoke-virtual {p2, v1}, Lrfs;->j(I)V

    .line 263
    .line 264
    .line 265
    invoke-virtual {p2, v0}, Lrfs;->g(I)V

    .line 266
    .line 267
    .line 268
    :goto_2
    invoke-static {}, Losa;->a()Z

    .line 269
    .line 270
    .line 271
    move-result p0

    .line 272
    const v0, 0x7f140a6b

    .line 273
    .line 274
    .line 275
    if-eqz p0, :cond_e

    .line 276
    .line 277
    invoke-virtual {p2, v0}, Lrfs;->j(I)V

    .line 278
    .line 279
    .line 280
    goto :goto_3

    .line 281
    :cond_e
    invoke-virtual {p2, v0}, Lrfs;->g(I)V

    .line 282
    .line 283
    .line 284
    :goto_3
    const p0, 0x7f140a76

    .line 285
    .line 286
    .line 287
    invoke-virtual {p2, p0}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 288
    .line 289
    .line 290
    move-result-object v0

    .line 291
    if-eqz v0, :cond_10

    .line 292
    .line 293
    sget-object v1, Lrra;->a:Lomh;

    .line 294
    .line 295
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 296
    .line 297
    .line 298
    move-result-object v1

    .line 299
    const v2, 0x7f140915

    .line 300
    .line 301
    .line 302
    invoke-virtual {p1, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 303
    .line 304
    .line 305
    move-result-object v3

    .line 306
    invoke-virtual {v1, v3}, Lqzm;->aq(Ljava/lang/String;)Z

    .line 307
    .line 308
    .line 309
    move-result v1

    .line 310
    if-eqz v1, :cond_f

    .line 311
    .line 312
    invoke-virtual {p2, p0}, Lrfs;->g(I)V

    .line 313
    .line 314
    .line 315
    goto :goto_4

    .line 316
    :cond_f
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 317
    .line 318
    .line 319
    move-result-object p0

    .line 320
    invoke-virtual {p1, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 321
    .line 322
    .line 323
    move-result-object p1

    .line 324
    invoke-virtual {p0, p1}, Lqzm;->ao(Ljava/lang/String;)Z

    .line 325
    .line 326
    .line 327
    move-result p0

    .line 328
    if-eqz p0, :cond_10

    .line 329
    .line 330
    invoke-static {v0}, Lnrp;->u(Landroidx/preference/Preference;)V

    .line 331
    .line 332
    .line 333
    :cond_10
    :goto_4
    const p0, 0x7f140a6a

    .line 334
    .line 335
    .line 336
    sget-object p1, Lqlr;->a:Lomh;

    .line 337
    .line 338
    invoke-static {p2, p0, p1}, Lnrp;->v(Lrfs;ILomh;)V

    .line 339
    .line 340
    .line 341
    const p0, 0x7f140a79

    .line 342
    .line 343
    .line 344
    sget-object p1, Ltly;->a:Lomh;

    .line 345
    .line 346
    invoke-static {p2, p0, p1}, Lnrp;->v(Lrfs;ILomh;)V

    .line 347
    .line 348
    .line 349
    const p0, 0x7f140a64

    .line 350
    .line 351
    .line 352
    sget-object p1, Lftu;->a:Lomh;

    .line 353
    .line 354
    invoke-static {p2, p0, p1}, Lnrp;->v(Lrfs;ILomh;)V

    .line 355
    .line 356
    .line 357
    const p0, 0x7f140a68

    .line 358
    .line 359
    .line 360
    sget-object p1, Lojp;->c:Lomh;

    .line 361
    .line 362
    invoke-static {p2, p0, p1}, Lnrp;->v(Lrfs;ILomh;)V

    .line 363
    .line 364
    .line 365
    const p0, 0x7f140a74

    .line 366
    .line 367
    .line 368
    sget-object p1, Ljxp;->b:Lomh;

    .line 369
    .line 370
    invoke-static {p2, p0, p1}, Lnrp;->v(Lrfs;ILomh;)V

    .line 371
    .line 372
    .line 373
    return-void
.end method

.method public final synthetic c(Lrfs;)V
    .locals 0

    .line 1
    return-void
.end method
