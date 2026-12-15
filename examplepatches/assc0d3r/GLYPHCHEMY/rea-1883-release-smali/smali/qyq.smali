.class public final Lqyq;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:[I


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/preferences/DefaultPreferenceValueParser"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lqyq;->a:Lxhg;

    .line 8
    .line 9
    const v0, 0x7f0b0720

    .line 10
    .line 11
    .line 12
    const v1, 0x7f0b071f

    .line 13
    .line 14
    .line 15
    const v2, 0x7f0b071c

    .line 16
    .line 17
    .line 18
    const v3, 0x7f0b071e

    .line 19
    .line 20
    .line 21
    const v4, 0x7f0b071d

    .line 22
    .line 23
    .line 24
    filled-new-array {v2, v3, v4, v0, v1}, [I

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    sput-object v0, Lqyq;->b:[I

    .line 29
    .line 30
    return-void
.end method

.method public static a(Ljava/lang/String;)I
    .locals 2

    .line 1
    invoke-virtual {p0}, Ljava/lang/String;->hashCode()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    sparse-switch v0, :sswitch_data_0

    .line 6
    .line 7
    .line 8
    goto :goto_1

    .line 9
    :sswitch_0
    const-string v0, "integer"

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    const p0, 0x7f0b071e

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :sswitch_1
    const-string v0, "array"

    .line 22
    .line 23
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-eqz v0, :cond_0

    .line 28
    .line 29
    const p0, 0x7f0b0721

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :sswitch_2
    const-string v0, "bool"

    .line 34
    .line 35
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    if-eqz v0, :cond_0

    .line 40
    .line 41
    const p0, 0x7f0b071c

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :sswitch_3
    const-string v0, "string"

    .line 46
    .line 47
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    if-eqz v0, :cond_0

    .line 52
    .line 53
    const p0, 0x7f0b0720

    .line 54
    .line 55
    .line 56
    goto :goto_0

    .line 57
    :sswitch_4
    const-string v0, "fraction"

    .line 58
    .line 59
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 60
    .line 61
    .line 62
    move-result v0

    .line 63
    if-eqz v0, :cond_0

    .line 64
    .line 65
    const p0, 0x7f0b071d

    .line 66
    .line 67
    .line 68
    :goto_0
    return p0

    .line 69
    :cond_0
    :goto_1
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 74
    .line 75
    const-string v1, "Illegal value type: "

    .line 76
    .line 77
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    throw v0

    .line 85
    :sswitch_data_0
    .sparse-switch
        -0x62923dfe -> :sswitch_4
        -0x352a9fef -> :sswitch_3
        0x2e3aea -> :sswitch_2
        0x58c7259 -> :sswitch_1
        0x74b5813e -> :sswitch_0
    .end sparse-switch
.end method

.method public static final b(Lqyr;IIIILandroid/content/res/Resources;)V
    .locals 4

    .line 1
    invoke-virtual {p0, p1}, Lqyr;->l(I)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_7

    .line 6
    .line 7
    const v0, 0x7f0b071f

    .line 8
    .line 9
    .line 10
    if-ne p3, v0, :cond_0

    .line 11
    .line 12
    invoke-static {p5, p2, p4}, Lrod;->a(Landroid/content/res/Resources;II)I

    .line 13
    .line 14
    .line 15
    move-result p2

    .line 16
    invoke-virtual {p0, p1, p2}, Lqyr;->f(II)V

    .line 17
    .line 18
    .line 19
    return-void

    .line 20
    :cond_0
    const v0, 0x7f0b071c

    .line 21
    .line 22
    .line 23
    if-ne p3, v0, :cond_1

    .line 24
    .line 25
    invoke-virtual {p5, p4}, Landroid/content/res/Resources;->getBoolean(I)Z

    .line 26
    .line 27
    .line 28
    move-result p3

    .line 29
    sget-object p4, Lrod;->a:Lxhg;

    .line 30
    .line 31
    invoke-virtual {p5, p2}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object p2

    .line 35
    sget-object p4, Lrod;->b:Lrod;

    .line 36
    .line 37
    invoke-virtual {p4, p2, p3}, Lrod;->d(Ljava/lang/String;Z)Z

    .line 38
    .line 39
    .line 40
    move-result p2

    .line 41
    invoke-virtual {p0, p1, p2}, Lqyr;->d(IZ)V

    .line 42
    .line 43
    .line 44
    return-void

    .line 45
    :cond_1
    const v0, 0x7f0b071e

    .line 46
    .line 47
    .line 48
    if-ne p3, v0, :cond_2

    .line 49
    .line 50
    invoke-virtual {p5, p4}, Landroid/content/res/Resources;->getInteger(I)I

    .line 51
    .line 52
    .line 53
    move-result p3

    .line 54
    invoke-static {p5, p2, p3}, Lrod;->a(Landroid/content/res/Resources;II)I

    .line 55
    .line 56
    .line 57
    move-result p2

    .line 58
    invoke-virtual {p0, p1, p2}, Lqyr;->f(II)V

    .line 59
    .line 60
    .line 61
    return-void

    .line 62
    :cond_2
    const v0, 0x7f0b071d

    .line 63
    .line 64
    .line 65
    if-ne p3, v0, :cond_4

    .line 66
    .line 67
    const/4 p3, 0x1

    .line 68
    invoke-virtual {p5, p4, p3, p3}, Landroid/content/res/Resources;->getFraction(III)F

    .line 69
    .line 70
    .line 71
    move-result p3

    .line 72
    sget-object p4, Lrod;->a:Lxhg;

    .line 73
    .line 74
    invoke-virtual {p5, p2}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object p2

    .line 78
    sget-object p4, Lrod;->b:Lrod;

    .line 79
    .line 80
    invoke-virtual {p4, p2}, Lrod;->c(Ljava/lang/String;)Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object p4

    .line 84
    invoke-static {p4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 85
    .line 86
    .line 87
    move-result p5

    .line 88
    if-nez p5, :cond_3

    .line 89
    .line 90
    :try_start_0
    invoke-static {p4}, Ljava/lang/Float;->parseFloat(Ljava/lang/String;)F

    .line 91
    .line 92
    .line 93
    move-result p3
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 94
    goto :goto_0

    .line 95
    :catch_0
    move-exception p5

    .line 96
    sget-object v0, Lrod;->a:Lxhg;

    .line 97
    .line 98
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    check-cast v0, Lxhd;

    .line 103
    .line 104
    invoke-interface {v0, p5}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 105
    .line 106
    .line 107
    move-result-object p5

    .line 108
    check-cast p5, Lxhd;

    .line 109
    .line 110
    const/16 v0, 0xbc

    .line 111
    .line 112
    const-string v1, "SystemProperties.java"

    .line 113
    .line 114
    const-string v2, "com/google/android/libraries/inputmethod/systemproperty/SystemProperties"

    .line 115
    .line 116
    const-string v3, "getFloatInternal"

    .line 117
    .line 118
    invoke-interface {p5, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 119
    .line 120
    .line 121
    move-result-object p5

    .line 122
    check-cast p5, Lxhd;

    .line 123
    .line 124
    const-string v0, "Fail to parse float for %s: %s"

    .line 125
    .line 126
    invoke-interface {p5, v0, p2, p4}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 127
    .line 128
    .line 129
    :cond_3
    :goto_0
    invoke-virtual {p0, p1, p3}, Lqyr;->e(IF)V

    .line 130
    .line 131
    .line 132
    goto :goto_1

    .line 133
    :cond_4
    const v0, 0x7f0b0720

    .line 134
    .line 135
    .line 136
    if-ne p3, v0, :cond_6

    .line 137
    .line 138
    sget-object p3, Lrod;->a:Lxhg;

    .line 139
    .line 140
    invoke-virtual {p5, p2}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 141
    .line 142
    .line 143
    move-result-object p2

    .line 144
    sget-object p3, Lrod;->b:Lrod;

    .line 145
    .line 146
    invoke-virtual {p3, p2}, Lrod;->c(Ljava/lang/String;)Ljava/lang/String;

    .line 147
    .line 148
    .line 149
    move-result-object p2

    .line 150
    if-nez p2, :cond_5

    .line 151
    .line 152
    invoke-virtual {p5, p4}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 153
    .line 154
    .line 155
    move-result-object p2

    .line 156
    :cond_5
    invoke-virtual {p0, p1, p2}, Lqyr;->g(ILjava/lang/String;)V

    .line 157
    .line 158
    .line 159
    goto :goto_1

    .line 160
    :cond_6
    sget-object p0, Lqyq;->a:Lxhg;

    .line 161
    .line 162
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 163
    .line 164
    .line 165
    move-result-object p0

    .line 166
    check-cast p0, Lxhd;

    .line 167
    .line 168
    const/16 p1, 0xca

    .line 169
    .line 170
    const-string p2, "DefaultPreferenceValueParser.java"

    .line 171
    .line 172
    const-string p3, "com/google/android/libraries/inputmethod/preferences/DefaultPreferenceValueParser"

    .line 173
    .line 174
    const-string v0, "putValueFromSystemProperty"

    .line 175
    .line 176
    invoke-interface {p0, p3, v0, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 177
    .line 178
    .line 179
    move-result-object p0

    .line 180
    check-cast p0, Lxhd;

    .line 181
    .line 182
    invoke-virtual {p5, p4}, Landroid/content/res/Resources;->getResourceTypeName(I)Ljava/lang/String;

    .line 183
    .line 184
    .line 185
    move-result-object p1

    .line 186
    const-string p2, "Unsupported preference value type from system property: %s"

    .line 187
    .line 188
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 189
    .line 190
    .line 191
    :cond_7
    :goto_1
    return-void
.end method

.method public static final c(Lqyr;IIILandroid/content/res/Resources;)V
    .locals 7

    .line 1
    invoke-virtual {p0, p1}, Lqyr;->l(I)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_c

    .line 6
    .line 7
    const v0, 0x7f0b071f

    .line 8
    .line 9
    .line 10
    if-ne p2, v0, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0, p1, p3}, Lqyr;->f(II)V

    .line 13
    .line 14
    .line 15
    return-void

    .line 16
    :cond_0
    invoke-virtual {p4, p3}, Landroid/content/res/Resources;->getResourceTypeName(I)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    const-string v1, "array"

    .line 21
    .line 22
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    const v3, 0x7f0b0721

    .line 27
    .line 28
    .line 29
    if-eqz v2, :cond_1

    .line 30
    .line 31
    if-ne p2, v3, :cond_1

    .line 32
    .line 33
    invoke-virtual {p4, p3}, Landroid/content/res/Resources;->getStringArray(I)[Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object p2

    .line 37
    invoke-static {p2}, Lxaf;->o([Ljava/lang/Object;)Lxaf;

    .line 38
    .line 39
    .line 40
    move-result-object p2

    .line 41
    invoke-virtual {p0, p1, p2}, Lqyr;->h(ILjava/util/Set;)V

    .line 42
    .line 43
    .line 44
    return-void

    .line 45
    :cond_1
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    const v2, 0x7f0b0720

    .line 50
    .line 51
    .line 52
    const v4, 0x7f0b071d

    .line 53
    .line 54
    .line 55
    const v5, 0x7f0b071e

    .line 56
    .line 57
    .line 58
    const v6, 0x7f0b071c

    .line 59
    .line 60
    .line 61
    if-eqz v1, :cond_7

    .line 62
    .line 63
    const/4 v0, 0x0

    .line 64
    invoke-static {p4, p3, v0}, Lslj;->h(Landroid/content/res/Resources;ILjava/lang/String;)Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object p3

    .line 68
    invoke-static {p3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 69
    .line 70
    .line 71
    move-result v0

    .line 72
    if-nez v0, :cond_c

    .line 73
    .line 74
    if-ne p2, v6, :cond_2

    .line 75
    .line 76
    invoke-static {p3}, Ljava/lang/Boolean;->parseBoolean(Ljava/lang/String;)Z

    .line 77
    .line 78
    .line 79
    move-result p2

    .line 80
    invoke-virtual {p0, p1, p2}, Lqyr;->d(IZ)V

    .line 81
    .line 82
    .line 83
    goto :goto_0

    .line 84
    :cond_2
    if-ne p2, v5, :cond_3

    .line 85
    .line 86
    invoke-static {p3}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 87
    .line 88
    .line 89
    move-result p2

    .line 90
    invoke-virtual {p0, p1, p2}, Lqyr;->f(II)V

    .line 91
    .line 92
    .line 93
    goto :goto_0

    .line 94
    :cond_3
    if-ne p2, v4, :cond_4

    .line 95
    .line 96
    invoke-static {p3}, Ljava/lang/Float;->parseFloat(Ljava/lang/String;)F

    .line 97
    .line 98
    .line 99
    move-result p2

    .line 100
    invoke-virtual {p0, p1, p2}, Lqyr;->e(IF)V

    .line 101
    .line 102
    .line 103
    goto :goto_0

    .line 104
    :cond_4
    if-ne p2, v2, :cond_5

    .line 105
    .line 106
    invoke-virtual {p0, p1, p3}, Lqyr;->g(ILjava/lang/String;)V

    .line 107
    .line 108
    .line 109
    goto :goto_0

    .line 110
    :cond_5
    if-ne p2, v3, :cond_6

    .line 111
    .line 112
    new-instance p2, Lxev;

    .line 113
    .line 114
    invoke-direct {p2, p3}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 115
    .line 116
    .line 117
    invoke-virtual {p0, p1, p2}, Lqyr;->h(ILjava/util/Set;)V

    .line 118
    .line 119
    .line 120
    goto :goto_0

    .line 121
    :cond_6
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 122
    .line 123
    invoke-virtual {p4, p2}, Landroid/content/res/Resources;->getResourceName(I)Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object p1

    .line 127
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 128
    .line 129
    .line 130
    move-result-object p1

    .line 131
    const-string p2, "Unsupported value type "

    .line 132
    .line 133
    invoke-virtual {p2, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 134
    .line 135
    .line 136
    move-result-object p1

    .line 137
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 138
    .line 139
    .line 140
    throw p0

    .line 141
    :cond_7
    if-ne p2, v6, :cond_8

    .line 142
    .line 143
    invoke-virtual {p4, p3}, Landroid/content/res/Resources;->getBoolean(I)Z

    .line 144
    .line 145
    .line 146
    move-result p2

    .line 147
    invoke-virtual {p0, p1, p2}, Lqyr;->d(IZ)V

    .line 148
    .line 149
    .line 150
    goto :goto_0

    .line 151
    :cond_8
    if-ne p2, v5, :cond_9

    .line 152
    .line 153
    invoke-virtual {p4, p3}, Landroid/content/res/Resources;->getInteger(I)I

    .line 154
    .line 155
    .line 156
    move-result p2

    .line 157
    invoke-virtual {p0, p1, p2}, Lqyr;->f(II)V

    .line 158
    .line 159
    .line 160
    goto :goto_0

    .line 161
    :cond_9
    if-ne p2, v4, :cond_a

    .line 162
    .line 163
    const/4 p2, 0x1

    .line 164
    invoke-virtual {p4, p3, p2, p2}, Landroid/content/res/Resources;->getFraction(III)F

    .line 165
    .line 166
    .line 167
    move-result p2

    .line 168
    invoke-virtual {p0, p1, p2}, Lqyr;->e(IF)V

    .line 169
    .line 170
    .line 171
    goto :goto_0

    .line 172
    :cond_a
    if-ne p2, v2, :cond_b

    .line 173
    .line 174
    invoke-virtual {p4, p3}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 175
    .line 176
    .line 177
    move-result-object p2

    .line 178
    invoke-virtual {p0, p1, p2}, Lqyr;->g(ILjava/lang/String;)V

    .line 179
    .line 180
    .line 181
    goto :goto_0

    .line 182
    :cond_b
    sget-object p0, Lqyq;->a:Lxhg;

    .line 183
    .line 184
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 185
    .line 186
    .line 187
    move-result-object p0

    .line 188
    check-cast p0, Lxhd;

    .line 189
    .line 190
    const/16 p1, 0x105

    .line 191
    .line 192
    const-string p2, "DefaultPreferenceValueParser.java"

    .line 193
    .line 194
    const-string p3, "com/google/android/libraries/inputmethod/preferences/DefaultPreferenceValueParser"

    .line 195
    .line 196
    const-string p4, "writeValue"

    .line 197
    .line 198
    invoke-interface {p0, p3, p4, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 199
    .line 200
    .line 201
    move-result-object p0

    .line 202
    check-cast p0, Lxhd;

    .line 203
    .line 204
    const-string p1, "Unsupported preference value type: %s"

    .line 205
    .line 206
    invoke-interface {p0, p1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 207
    .line 208
    .line 209
    :cond_c
    :goto_0
    return-void
.end method
