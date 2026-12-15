.class public final Lsyz;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardstate/EligibilityUtilKt"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lsyz;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public static final a(Lkzh;Ljava/util/Locale;Z)Lkxh;
    .locals 1

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "sbgAvailability"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    if-nez p1, :cond_1

    .line 9
    .line 10
    const-string v0, "dictationLocale"

    .line 11
    .line 12
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :cond_1
    invoke-virtual {p0}, Lkzh;->ordinal()I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    packed-switch p0, :pswitch_data_0

    .line 20
    .line 21
    .line 22
    new-instance p0, Lacti;

    .line 23
    .line 24
    invoke-direct {p0}, Lacti;-><init>()V

    .line 25
    .line 26
    .line 27
    throw p0

    .line 28
    :pswitch_0
    const-string p0, "Dictation is not enabled because the language pack is being downloaded."

    .line 29
    .line 30
    invoke-static {p0, p1, p2}, Lsyz;->c(Ljava/lang/String;Ljava/util/Locale;Z)V

    .line 31
    .line 32
    .line 33
    sget-object p0, Lkxh;->E:Lkxh;

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :pswitch_1
    const-string p0, "Dictation is not enabled because the Sbg is busy."

    .line 37
    .line 38
    invoke-static {p0, p1, p2}, Lsyz;->c(Ljava/lang/String;Ljava/util/Locale;Z)V

    .line 39
    .line 40
    .line 41
    sget-object p0, Lkxh;->O:Lkxh;

    .line 42
    .line 43
    goto :goto_0

    .line 44
    :pswitch_2
    const-string p0, "Dictation is not enabled because the Sbg availability check timed out."

    .line 45
    .line 46
    invoke-static {p0, p1, p2}, Lsyz;->c(Ljava/lang/String;Ljava/util/Locale;Z)V

    .line 47
    .line 48
    .line 49
    sget-object p0, Lkxh;->N:Lkxh;

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :pswitch_3
    const-string p0, "Dictation is not enabled because the language is not supported in Sbg."

    .line 53
    .line 54
    invoke-static {p0, p1, p2}, Lsyz;->c(Ljava/lang/String;Ljava/util/Locale;Z)V

    .line 55
    .line 56
    .line 57
    sget-object p0, Lkxh;->P:Lkxh;

    .line 58
    .line 59
    goto :goto_0

    .line 60
    :pswitch_4
    const-string p0, "Dictation is not enabled because the language pack is not installed in Sbg."

    .line 61
    .line 62
    invoke-static {p0, p1, p2}, Lsyz;->c(Ljava/lang/String;Ljava/util/Locale;Z)V

    .line 63
    .line 64
    .line 65
    sget-object p0, Lkxh;->D:Lkxh;

    .line 66
    .line 67
    goto :goto_0

    .line 68
    :pswitch_5
    sget-object p0, Lkxh;->b:Lkxh;

    .line 69
    .line 70
    goto :goto_0

    .line 71
    :pswitch_6
    const-string p0, "Dictation is not enabled because of unknown/unrecognized error."

    .line 72
    .line 73
    invoke-static {p0, p1, p2}, Lsyz;->c(Ljava/lang/String;Ljava/util/Locale;Z)V

    .line 74
    .line 75
    .line 76
    sget-object p0, Lkxh;->M:Lkxh;

    .line 77
    .line 78
    :goto_0
    return-object p0

    .line 79
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_6
        :pswitch_0
        :pswitch_6
    .end packed-switch
.end method

.method public static final b(Lesx;ZZ)Lkxh;
    .locals 6

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "configurationData"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    new-instance v0, Luuh;

    .line 9
    .line 10
    invoke-direct {v0, p1}, Luuh;-><init>(Z)V

    .line 11
    .line 12
    .line 13
    iget-boolean p1, p0, Lesx;->j:Z

    .line 14
    .line 15
    const-string v1, "isDictationSupportedInInputField"

    .line 16
    .line 17
    const-string v2, "EligibilityUtil.kt"

    .line 18
    .line 19
    const-string v3, "getDictationInputFieldEligibility"

    .line 20
    .line 21
    const-string v4, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardstate/EligibilityUtilKt"

    .line 22
    .line 23
    if-eqz p1, :cond_1

    .line 24
    .line 25
    sget-object p1, Lsyz;->a:Lxhg;

    .line 26
    .line 27
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    const/16 p2, 0x4b

    .line 32
    .line 33
    invoke-interface {p1, v4, v1, p2, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    check-cast p1, Lxhd;

    .line 38
    .line 39
    const-string p2, "Input field requests no microphone support. [SD]"

    .line 40
    .line 41
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    goto/16 :goto_0

    .line 45
    .line 46
    :cond_1
    iget p1, p0, Lesx;->g:I

    .line 47
    .line 48
    if-nez p1, :cond_2

    .line 49
    .line 50
    sget-object p1, Lsyz;->a:Lxhg;

    .line 51
    .line 52
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    const/16 p2, 0x4f

    .line 57
    .line 58
    invoke-interface {p1, v4, v1, p2, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    check-cast p1, Lxhd;

    .line 63
    .line 64
    const-string p2, "Field type is not set or TYPE_NULL. [SD]"

    .line 65
    .line 66
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    goto/16 :goto_0

    .line 70
    .line 71
    :cond_2
    invoke-static {p1}, Lvki;->aX(I)I

    .line 72
    .line 73
    .line 74
    move-result v1

    .line 75
    const/4 v5, 0x1

    .line 76
    if-ne v1, v5, :cond_7

    .line 77
    .line 78
    invoke-static {p1}, Lvki;->aX(I)I

    .line 79
    .line 80
    .line 81
    move-result v1

    .line 82
    if-ne v1, v5, :cond_3

    .line 83
    .line 84
    and-int/lit16 p1, p1, 0xff0

    .line 85
    .line 86
    const/16 v1, 0x80

    .line 87
    .line 88
    if-eq p1, v1, :cond_7

    .line 89
    .line 90
    const/16 v1, 0x90

    .line 91
    .line 92
    if-eq p1, v1, :cond_7

    .line 93
    .line 94
    const/16 v1, 0xe0

    .line 95
    .line 96
    if-eq p1, v1, :cond_7

    .line 97
    .line 98
    :cond_3
    iget-boolean p1, p0, Lesx;->v:Z

    .line 99
    .line 100
    if-nez p1, :cond_6

    .line 101
    .line 102
    iget-boolean p1, p0, Lesx;->x:Z

    .line 103
    .line 104
    if-eqz p1, :cond_4

    .line 105
    .line 106
    if-nez p2, :cond_4

    .line 107
    .line 108
    sget-object p0, Lsyz;->a:Lxhg;

    .line 109
    .line 110
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    const/16 p1, 0x31

    .line 115
    .line 116
    invoke-interface {p0, v4, v3, p1, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    check-cast p0, Lxhd;

    .line 121
    .line 122
    const-string p1, "Dictation is not enabled - keyboard IME unsupported. workprofile=%s [SD]"

    .line 123
    .line 124
    invoke-interface {p0, p1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 125
    .line 126
    .line 127
    sget-object p0, Lkxh;->u:Lkxh;

    .line 128
    .line 129
    goto :goto_1

    .line 130
    :cond_4
    iget-boolean p0, p0, Lesx;->G:Z

    .line 131
    .line 132
    if-eqz p0, :cond_5

    .line 133
    .line 134
    sget-object p0, Lsyz;->a:Lxhg;

    .line 135
    .line 136
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    const/16 p1, 0x3a

    .line 141
    .line 142
    invoke-interface {p0, v4, v3, p1, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    check-cast p0, Lxhd;

    .line 147
    .line 148
    const-string p1, "Dictation is not enabled - mic is disabled on the morse keyboard. workprofile=%s [SD]"

    .line 149
    .line 150
    invoke-interface {p0, p1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 151
    .line 152
    .line 153
    sget-object p0, Lkxh;->R:Lkxh;

    .line 154
    .line 155
    goto :goto_1

    .line 156
    :cond_5
    sget-object p0, Lkxh;->b:Lkxh;

    .line 157
    .line 158
    goto :goto_1

    .line 159
    :cond_6
    sget-object p0, Lsyz;->a:Lxhg;

    .line 160
    .line 161
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 162
    .line 163
    .line 164
    move-result-object p0

    .line 165
    const/16 p1, 0x28

    .line 166
    .line 167
    invoke-interface {p0, v4, v3, p1, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 168
    .line 169
    .line 170
    move-result-object p0

    .line 171
    check-cast p0, Lxhd;

    .line 172
    .line 173
    const-string p1, "Dictation is not enabled in incognito mode input session. workprofile=%s [SD]"

    .line 174
    .line 175
    invoke-interface {p0, p1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 176
    .line 177
    .line 178
    sget-object p0, Lkxh;->l:Lkxh;

    .line 179
    .line 180
    goto :goto_1

    .line 181
    :cond_7
    :goto_0
    sget-object p1, Lsyz;->a:Lxhg;

    .line 182
    .line 183
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 184
    .line 185
    .line 186
    move-result-object p1

    .line 187
    const/16 p2, 0x1c

    .line 188
    .line 189
    invoke-interface {p1, v4, v3, p2, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 190
    .line 191
    .line 192
    move-result-object p1

    .line 193
    check-cast p1, Lxhd;

    .line 194
    .line 195
    iget p0, p0, Lesx;->g:I

    .line 196
    .line 197
    int-to-double v1, p0

    .line 198
    new-instance p0, Luud;

    .line 199
    .line 200
    invoke-direct {p0, v1, v2}, Luud;-><init>(D)V

    .line 201
    .line 202
    .line 203
    const-string p2, "Dictation is not enabled in the currently focused input field: %s workprofile=%s [SD]"

    .line 204
    .line 205
    invoke-interface {p1, p2, p0, v0}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 206
    .line 207
    .line 208
    sget-object p0, Lkxh;->g:Lkxh;

    .line 209
    .line 210
    :goto_1
    return-object p0
.end method

.method private static final c(Ljava/lang/String;Ljava/util/Locale;Z)V
    .locals 5

    .line 1
    sget-object v0, Lsyz;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v1, 0xa1

    .line 8
    .line 9
    const-string v2, "EligibilityUtil.kt"

    .line 10
    .line 11
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardstate/EligibilityUtilKt"

    .line 12
    .line 13
    const-string v4, "logSbgAvailabilityError"

    .line 14
    .line 15
    invoke-interface {v0, v3, v4, v1, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lxhd;

    .line 20
    .line 21
    new-instance v1, Luuh;

    .line 22
    .line 23
    invoke-direct {v1, p2}, Luuh;-><init>(Z)V

    .line 24
    .line 25
    .line 26
    const-string p2, "%s locale=%s workprofile=%s [SD]"

    .line 27
    .line 28
    invoke-interface {v0, p2, p0, p1, v1}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    return-void
.end method
