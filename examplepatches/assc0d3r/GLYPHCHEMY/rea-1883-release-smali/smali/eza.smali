.class public final Leza;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lojl;


# static fields
.field public static final a:Lwze;

.field private static final c:Lxhg;


# instance fields
.field public b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

.field private final d:Landroid/content/Context;

.field private final e:Lpnq;

.field private final f:Lphq;

.field private g:Ljava/lang/CharSequence;

.field private final h:Ljava/lang/CharSequence;

.field private final i:Z

.field private final j:Ltqh;


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/latin/keyboard/LatinKeyboardSpacebarDecorator"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Leza;->c:Lxhg;

    .line 8
    .line 9
    const-string v4, "sr_XA"

    .line 10
    .line 11
    const-string v5, "ME"

    .line 12
    .line 13
    const-string v0, "hi_XA"

    .line 14
    .line 15
    const-string v1, "HG"

    .line 16
    .line 17
    const-string v2, "hi_XT"

    .line 18
    .line 19
    const-string v3, "HT"

    .line 20
    .line 21
    invoke-static/range {v0 .. v5}, Lwze;->m(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    sput-object v0, Leza;->a:Lwze;

    .line 26
    .line 27
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lpnq;Lskw;Ljava/lang/CharSequence;Z)V
    .locals 6

    .line 1
    invoke-static {p1}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    new-instance v1, Leyz;

    .line 9
    .line 10
    invoke-direct {v1, p0}, Leyz;-><init>(Leza;)V

    .line 11
    .line 12
    .line 13
    iput-object v1, p0, Leza;->j:Ltqh;

    .line 14
    .line 15
    iput-object p1, p0, Leza;->d:Landroid/content/Context;

    .line 16
    .line 17
    iput-object p3, p0, Leza;->e:Lpnq;

    .line 18
    .line 19
    iput-object v0, p0, Leza;->f:Lphq;

    .line 20
    .line 21
    if-eqz p5, :cond_5

    .line 22
    .line 23
    const v0, 0x7f140689

    .line 24
    .line 25
    .line 26
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    invoke-virtual {v0, p5}, Ljava/lang/String;->contentEquals(Ljava/lang/CharSequence;)Z

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    if-eqz v0, :cond_5

    .line 35
    .line 36
    iget-object p2, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 37
    .line 38
    iget p5, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->d:I

    .line 39
    .line 40
    if-eqz p5, :cond_0

    .line 41
    .line 42
    invoke-virtual {p1, p5}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object p2

    .line 46
    goto :goto_1

    .line 47
    :cond_0
    iget-object p2, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->c:Ljava/lang/String;

    .line 48
    .line 49
    invoke-static {p2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 50
    .line 51
    .line 52
    move-result p5

    .line 53
    if-eqz p5, :cond_1

    .line 54
    .line 55
    const/4 p2, 0x0

    .line 56
    goto :goto_1

    .line 57
    :cond_1
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 58
    .line 59
    .line 60
    move-result-object p5

    .line 61
    const v0, 0x7f030021

    .line 62
    .line 63
    .line 64
    invoke-virtual {p5, v0}, Landroid/content/res/Resources;->obtainTypedArray(I)Landroid/content/res/TypedArray;

    .line 65
    .line 66
    .line 67
    move-result-object p5

    .line 68
    new-instance v0, Lazo;

    .line 69
    .line 70
    invoke-direct {v0}, Lazo;-><init>()V

    .line 71
    .line 72
    .line 73
    :try_start_0
    invoke-virtual {p5}, Landroid/content/res/TypedArray;->length()I

    .line 74
    .line 75
    .line 76
    move-result v1

    .line 77
    const/4 v2, 0x0

    .line 78
    move v3, v2

    .line 79
    :goto_0
    if-ge v3, v1, :cond_3

    .line 80
    .line 81
    invoke-virtual {p5, v3}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 82
    .line 83
    .line 84
    move-result-object v4

    .line 85
    add-int/lit8 v5, v3, 0x1

    .line 86
    .line 87
    invoke-virtual {p5, v5, v2}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 88
    .line 89
    .line 90
    move-result v5

    .line 91
    if-eqz v4, :cond_2

    .line 92
    .line 93
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 94
    .line 95
    .line 96
    move-result-object v5

    .line 97
    invoke-interface {v0, v4, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 98
    .line 99
    .line 100
    :cond_2
    add-int/lit8 v3, v3, 0x2

    .line 101
    .line 102
    goto :goto_0

    .line 103
    :cond_3
    invoke-virtual {p5}, Landroid/content/res/TypedArray;->recycle()V

    .line 104
    .line 105
    .line 106
    invoke-interface {v0, p2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object p5

    .line 110
    check-cast p5, Ljava/lang/Integer;

    .line 111
    .line 112
    if-eqz p5, :cond_4

    .line 113
    .line 114
    invoke-virtual {p5}, Ljava/lang/Integer;->intValue()I

    .line 115
    .line 116
    .line 117
    move-result p2

    .line 118
    invoke-virtual {p1, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 119
    .line 120
    .line 121
    move-result-object p2

    .line 122
    goto :goto_1

    .line 123
    :cond_4
    sget-object p5, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 124
    .line 125
    invoke-virtual {p2, p5}, Ljava/lang/String;->toUpperCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 126
    .line 127
    .line 128
    move-result-object p2

    .line 129
    :goto_1
    move-object p5, p2

    .line 130
    goto :goto_2

    .line 131
    :catchall_0
    move-exception p0

    .line 132
    invoke-virtual {p5}, Landroid/content/res/TypedArray;->recycle()V

    .line 133
    .line 134
    .line 135
    throw p0

    .line 136
    :cond_5
    :goto_2
    iput-object p5, p0, Leza;->h:Ljava/lang/CharSequence;

    .line 137
    .line 138
    iput-boolean p6, p0, Leza;->i:Z

    .line 139
    .line 140
    invoke-interface {p3}, Lpnq;->y()Lpho;

    .line 141
    .line 142
    .line 143
    move-result-object p2

    .line 144
    if-nez p2, :cond_6

    .line 145
    .line 146
    const-string p1, ""

    .line 147
    .line 148
    iput-object p1, p0, Leza;->g:Ljava/lang/CharSequence;

    .line 149
    .line 150
    goto :goto_5

    .line 151
    :cond_6
    invoke-interface {p2}, Lpho;->h()Lskw;

    .line 152
    .line 153
    .line 154
    move-result-object p2

    .line 155
    sget-object p3, Lski;->d:Lskw;

    .line 156
    .line 157
    invoke-static {p4, p3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 158
    .line 159
    .line 160
    move-result p3

    .line 161
    if-eqz p3, :cond_8

    .line 162
    .line 163
    const-string p2, "zz"

    .line 164
    .line 165
    invoke-static {p2}, Lskw;->h(Ljava/lang/String;)Lskw;

    .line 166
    .line 167
    .line 168
    move-result-object p3

    .line 169
    if-eqz p3, :cond_7

    .line 170
    .line 171
    move-object p4, p3

    .line 172
    goto :goto_4

    .line 173
    :cond_7
    new-instance p3, Lsku;

    .line 174
    .line 175
    invoke-direct {p3}, Lsku;-><init>()V

    .line 176
    .line 177
    .line 178
    invoke-virtual {p3, p2}, Lsku;->b(Ljava/lang/String;)Lskw;

    .line 179
    .line 180
    .line 181
    move-result-object p2

    .line 182
    goto :goto_3

    .line 183
    :cond_8
    sget-object p3, Lski;->c:Lskw;

    .line 184
    .line 185
    invoke-static {p4, p3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 186
    .line 187
    .line 188
    move-result p3

    .line 189
    if-eqz p3, :cond_9

    .line 190
    .line 191
    :goto_3
    move-object p4, p2

    .line 192
    :cond_9
    :goto_4
    invoke-virtual {p4}, Lskw;->t()Ljava/util/Locale;

    .line 193
    .line 194
    .line 195
    move-result-object p2

    .line 196
    invoke-static {p1, p2}, Leza;->a(Landroid/content/Context;Ljava/util/Locale;)Ljava/lang/String;

    .line 197
    .line 198
    .line 199
    move-result-object p1

    .line 200
    iput-object p1, p0, Leza;->g:Ljava/lang/CharSequence;

    .line 201
    .line 202
    :goto_5
    return-void
.end method

.method static a(Landroid/content/Context;Ljava/util/Locale;)Ljava/lang/String;
    .locals 3

    .line 1
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const v0, 0x7f03008e

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0, v0}, Landroid/content/res/Resources;->getStringArray(I)[Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-virtual {p1}, Ljava/util/Locale;->toString()Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-static {v0, v1}, Ljava/util/Arrays;->binarySearch([Ljava/lang/Object;Ljava/lang/Object;)I

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    if-ltz v1, :cond_1

    .line 21
    .line 22
    const p1, 0x7f03008f

    .line 23
    .line 24
    .line 25
    invoke-virtual {p0, p1}, Landroid/content/res/Resources;->getStringArray(I)[Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    array-length p1, p0

    .line 30
    array-length v0, v0

    .line 31
    if-eq p1, v0, :cond_0

    .line 32
    .line 33
    sget-object p0, Leza;->c:Lxhg;

    .line 34
    .line 35
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    check-cast p0, Lxhd;

    .line 40
    .line 41
    const/16 p1, 0x12c

    .line 42
    .line 43
    const-string v0, "LatinKeyboardSpacebarDecorator.java"

    .line 44
    .line 45
    const-string v1, "com/google/android/apps/inputmethod/latin/keyboard/LatinKeyboardSpacebarDecorator"

    .line 46
    .line 47
    const-string v2, "getFirstCapitalizedLocaleLanguage"

    .line 48
    .line 49
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    check-cast p0, Lxhd;

    .line 54
    .line 55
    const-string p1, "Wrong length of localized_customized_locale_names!"

    .line 56
    .line 57
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    const-string p0, ""

    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_0
    aget-object p0, p0, v1

    .line 64
    .line 65
    invoke-static {p0}, Lslx;->i(Ljava/lang/String;)Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    goto :goto_0

    .line 70
    :cond_1
    invoke-virtual {p1, p1}, Ljava/util/Locale;->getDisplayLanguage(Ljava/util/Locale;)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    invoke-static {p0, p1}, Lslv;->n(Ljava/lang/String;Ljava/util/Locale;)Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final b(Landroid/view/View;)V
    .locals 1

    .line 1
    if-eqz p1, :cond_1

    .line 2
    .line 3
    const v0, 0x7f0b05ab

    .line 4
    .line 5
    .line 6
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    check-cast p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 11
    .line 12
    iput-object p1, p0, Leza;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 13
    .line 14
    if-eqz p1, :cond_0

    .line 15
    .line 16
    iget-object v0, p0, Leza;->j:Ltqh;

    .line 17
    .line 18
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->i(Ltqh;)V

    .line 19
    .line 20
    .line 21
    :cond_0
    invoke-virtual {p0}, Leza;->d()V

    .line 22
    .line 23
    .line 24
    :cond_1
    return-void
.end method

.method public final c()V
    .locals 2

    .line 1
    iget-object v0, p0, Leza;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Leza;->j:Ltqh;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->j(Ltqh;)V

    .line 8
    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    iput-object v0, p0, Leza;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method public final d()V
    .locals 5

    .line 1
    iget-object v0, p0, Leza;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    iget-boolean v1, p0, Leza;->i:Z

    .line 6
    .line 7
    if-eqz v1, :cond_3

    .line 8
    .line 9
    iget-object v1, p0, Leza;->h:Ljava/lang/CharSequence;

    .line 10
    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    iget-object v1, p0, Leza;->g:Ljava/lang/CharSequence;

    .line 14
    .line 15
    :cond_0
    iput-object v1, p0, Leza;->g:Ljava/lang/CharSequence;

    .line 16
    .line 17
    iget-object v1, p0, Leza;->e:Lpnq;

    .line 18
    .line 19
    invoke-interface {v1}, Lpnq;->y()Lpho;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    if-eqz v2, :cond_1

    .line 24
    .line 25
    iget-object v2, p0, Leza;->d:Landroid/content/Context;

    .line 26
    .line 27
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    const v3, 0x7f050002

    .line 32
    .line 33
    .line 34
    invoke-virtual {v2, v3}, Landroid/content/res/Resources;->getBoolean(I)Z

    .line 35
    .line 36
    .line 37
    move-result v2

    .line 38
    if-nez v2, :cond_2

    .line 39
    .line 40
    iget-object v2, p0, Leza;->f:Lphq;

    .line 41
    .line 42
    invoke-interface {v2}, Lphq;->o()Z

    .line 43
    .line 44
    .line 45
    move-result v2

    .line 46
    if-nez v2, :cond_2

    .line 47
    .line 48
    invoke-interface {v1}, Lpnq;->y()Lpho;

    .line 49
    .line 50
    .line 51
    move-result-object v1

    .line 52
    if-eqz v1, :cond_2

    .line 53
    .line 54
    invoke-interface {v1}, Lpho;->i()Lskw;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    invoke-static {}, Lskw;->J()[Lskw;

    .line 59
    .line 60
    .line 61
    move-result-object v2

    .line 62
    const/4 v3, 0x0

    .line 63
    aget-object v2, v2, v3

    .line 64
    .line 65
    iget-object v3, v2, Lskw;->g:Ljava/lang/String;

    .line 66
    .line 67
    iget-object v4, v1, Lskw;->g:Ljava/lang/String;

    .line 68
    .line 69
    invoke-static {v3, v4}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 70
    .line 71
    .line 72
    move-result v3

    .line 73
    if-eqz v3, :cond_2

    .line 74
    .line 75
    iget-object v1, v1, Lskw;->j:Ljava/lang/String;

    .line 76
    .line 77
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 78
    .line 79
    .line 80
    move-result v3

    .line 81
    if-nez v3, :cond_1

    .line 82
    .line 83
    iget-object v2, v2, Lskw;->j:Ljava/lang/String;

    .line 84
    .line 85
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 86
    .line 87
    .line 88
    move-result v3

    .line 89
    if-nez v3, :cond_1

    .line 90
    .line 91
    invoke-static {v2, v1}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 92
    .line 93
    .line 94
    move-result v1

    .line 95
    if-eqz v1, :cond_2

    .line 96
    .line 97
    :cond_1
    const-string p0, ""

    .line 98
    .line 99
    goto :goto_0

    .line 100
    :cond_2
    iget-object p0, p0, Leza;->g:Ljava/lang/CharSequence;

    .line 101
    .line 102
    :goto_0
    const v1, 0x7f0b05e9

    .line 103
    .line 104
    .line 105
    invoke-virtual {v0, v1, p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->q(ILjava/lang/CharSequence;)V

    .line 106
    .line 107
    .line 108
    :cond_3
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 7

    .line 1
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_4

    .line 7
    .line 8
    iget v0, v0, Lqey;->c:I

    .line 9
    .line 10
    const/16 v2, -0x2751

    .line 11
    .line 12
    if-ne v0, v2, :cond_4

    .line 13
    .line 14
    iget-object p1, p1, Lojj;->b:[Lqey;

    .line 15
    .line 16
    aget-object p1, p1, v1

    .line 17
    .line 18
    iget-object p1, p1, Lqey;->e:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast p1, Ljava/util/List;

    .line 21
    .line 22
    const-string v0, "LatinKeyboardSpacebarDecorator.java"

    .line 23
    .line 24
    const-string v2, "com/google/android/apps/inputmethod/latin/keyboard/LatinKeyboardSpacebarDecorator"

    .line 25
    .line 26
    const/4 v3, 0x1

    .line 27
    const-string v4, ""

    .line 28
    .line 29
    if-nez p1, :cond_0

    .line 30
    .line 31
    sget-object p1, Leza;->c:Lxhg;

    .line 32
    .line 33
    sget-object v1, Lood;->a:Lood;

    .line 34
    .line 35
    invoke-virtual {p1, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    const-string v1, "consumeEvent"

    .line 40
    .line 41
    const/16 v5, 0x13f

    .line 42
    .line 43
    invoke-interface {p1, v2, v1, v5, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    check-cast p1, Lxhd;

    .line 48
    .line 49
    const-string v0, "consumeEvent: Illegal argument: locales is null"

    .line 50
    .line 51
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    iput-object v4, p0, Leza;->g:Ljava/lang/CharSequence;

    .line 55
    .line 56
    goto :goto_1

    .line 57
    :cond_0
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 58
    .line 59
    .line 60
    move-result v5

    .line 61
    if-eqz v5, :cond_1

    .line 62
    .line 63
    iput-object v4, p0, Leza;->g:Ljava/lang/CharSequence;

    .line 64
    .line 65
    goto :goto_1

    .line 66
    :cond_1
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 67
    .line 68
    .line 69
    move-result v5

    .line 70
    if-ne v5, v3, :cond_2

    .line 71
    .line 72
    iget-object v0, p0, Leza;->d:Landroid/content/Context;

    .line 73
    .line 74
    invoke-interface {p1, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    check-cast p1, Ljava/util/Locale;

    .line 79
    .line 80
    invoke-static {v0, p1}, Leza;->a(Landroid/content/Context;Ljava/util/Locale;)Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    iput-object p1, p0, Leza;->g:Ljava/lang/CharSequence;

    .line 85
    .line 86
    goto :goto_1

    .line 87
    :cond_2
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 88
    .line 89
    .line 90
    move-result v1

    .line 91
    if-gt v1, v3, :cond_3

    .line 92
    .line 93
    sget-object v1, Leza;->c:Lxhg;

    .line 94
    .line 95
    sget-object v5, Lood;->a:Lood;

    .line 96
    .line 97
    invoke-virtual {v1, v5}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 98
    .line 99
    .line 100
    move-result-object v1

    .line 101
    const-string v5, "getMultiLanguageLabel"

    .line 102
    .line 103
    const/16 v6, 0x159

    .line 104
    .line 105
    invoke-interface {v1, v2, v5, v6, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 106
    .line 107
    .line 108
    move-result-object v0

    .line 109
    check-cast v0, Lxhd;

    .line 110
    .line 111
    const-string v1, "getMultiLanguageLabel: Illegal argument: %s"

    .line 112
    .line 113
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 114
    .line 115
    .line 116
    goto :goto_0

    .line 117
    :cond_3
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 118
    .line 119
    .line 120
    move-result-object p1

    .line 121
    new-instance v0, Leqt;

    .line 122
    .line 123
    const/16 v1, 0x10

    .line 124
    .line 125
    invoke-direct {v0, v1}, Leqt;-><init>(I)V

    .line 126
    .line 127
    .line 128
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 129
    .line 130
    .line 131
    move-result-object p1

    .line 132
    const-string v0, " \u2022 "

    .line 133
    .line 134
    invoke-static {v0}, Lj$/util/stream/Collectors;->joining(Ljava/lang/CharSequence;)Lj$/util/stream/Collector;

    .line 135
    .line 136
    .line 137
    move-result-object v0

    .line 138
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    move-result-object p1

    .line 142
    move-object v4, p1

    .line 143
    check-cast v4, Ljava/lang/String;

    .line 144
    .line 145
    :goto_0
    iput-object v4, p0, Leza;->g:Ljava/lang/CharSequence;

    .line 146
    .line 147
    :goto_1
    invoke-virtual {p0}, Leza;->d()V

    .line 148
    .line 149
    .line 150
    move v1, v3

    .line 151
    :cond_4
    return v1
.end method
