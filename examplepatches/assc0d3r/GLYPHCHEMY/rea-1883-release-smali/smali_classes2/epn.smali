.class public final synthetic Lepn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwsj;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lepn;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 6

    .line 1
    iget p0, p0, Lepn;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    packed-switch p0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 8
    .line 9
    return-object p0

    .line 10
    :pswitch_0
    sget-object p0, Lmrd;->c:Lmrd;

    .line 11
    .line 12
    return-object p0

    .line 13
    :pswitch_1
    sget p0, Lcom/google/android/libraries/inputmethod/keyboard/widget/ScrollableCandidatesHolderView;->al:I

    .line 14
    .line 15
    :pswitch_2
    sget-object p0, Lmrd;->c:Lmrd;

    .line 16
    .line 17
    return-object p0

    .line 18
    :pswitch_3
    sget-object p0, Loua;->a:Lxhg;

    .line 19
    .line 20
    new-instance p0, Louc;

    .line 21
    .line 22
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 23
    .line 24
    .line 25
    return-object p0

    .line 26
    :pswitch_4
    sget-object p0, Loso;->a:Locc;

    .line 27
    .line 28
    sget-object p0, Losl;->e:Lomh;

    .line 29
    .line 30
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    check-cast p0, Ljava/lang/Boolean;

    .line 35
    .line 36
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 37
    .line 38
    .line 39
    move-result p0

    .line 40
    sget-object v0, Lotb;->a:Lj$/time/Duration;

    .line 41
    .line 42
    const/4 v0, 0x1

    .line 43
    if-eq v0, p0, :cond_0

    .line 44
    .line 45
    const-string p0, "AIzaSyD-poDr5iMuayELg7n0nj018NXJkd_Qxm4"

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_0
    const-string p0, "AIzaSyBG6KCqLY4i0D1-SoeSyxdPaWrR9mTHi1A"

    .line 49
    .line 50
    :goto_0
    invoke-static {p0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    return-object p0

    .line 55
    :pswitch_5
    sget-object p0, Lnvo;->a:Lnvo;

    .line 56
    .line 57
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 58
    .line 59
    return-object p0

    .line 60
    :pswitch_6
    sget-object p0, Lmrd;->c:Lmrd;

    .line 61
    .line 62
    return-object p0

    .line 63
    :pswitch_7
    sget p0, Lner;->y:I

    .line 64
    .line 65
    sget-object p0, Lnev;->a:Lnev;

    .line 66
    .line 67
    goto :goto_2

    .line 68
    :pswitch_8
    sget-object p0, Labvv;->a:Labvv;

    .line 69
    .line 70
    iget-object p0, p0, Labvv;->b:Labvw;

    .line 71
    .line 72
    sget-object p0, Labvw;->a:Lvem;

    .line 73
    .line 74
    const/4 v0, 0x0

    .line 75
    invoke-virtual {p0, v0}, Lvem;->k(Landroid/content/Context;)J

    .line 76
    .line 77
    .line 78
    move-result-wide v0

    .line 79
    long-to-int p0, v0

    .line 80
    new-instance v0, Lwxm;

    .line 81
    .line 82
    invoke-direct {v0, p0}, Lwxm;-><init>(I)V

    .line 83
    .line 84
    .line 85
    goto :goto_1

    .line 86
    :pswitch_9
    sget-object p0, Labvb;->a:Labvb;

    .line 87
    .line 88
    iget-object p0, p0, Labvb;->b:Labvc;

    .line 89
    .line 90
    sget-object p0, Labvc;->a:Lvek;

    .line 91
    .line 92
    invoke-virtual {p0}, Lvek;->k()D

    .line 93
    .line 94
    .line 95
    move-result-wide v0

    .line 96
    invoke-static {v0, v1}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    goto :goto_2

    .line 101
    :pswitch_a
    sget p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerKeyboard;->d:I

    .line 102
    .line 103
    const-string p0, ""

    .line 104
    .line 105
    goto :goto_2

    .line 106
    :pswitch_b
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/nga/impl/corrections/CorrectionsControllerNative;->a:Lxhg;

    .line 107
    .line 108
    const-string p0, "correction_learning_jni"

    .line 109
    .line 110
    invoke-static {p0, v0}, Lcom/google/android/libraries/inputmethod/nativelib/NativeLibHelper;->c(Ljava/lang/String;Z)Z

    .line 111
    .line 112
    .line 113
    move-result p0

    .line 114
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 115
    .line 116
    .line 117
    move-result-object p0

    .line 118
    goto :goto_2

    .line 119
    :pswitch_c
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 120
    .line 121
    goto :goto_2

    .line 122
    :pswitch_d
    new-instance p0, Lfxd;

    .line 123
    .line 124
    invoke-direct {p0}, Lfxd;-><init>()V

    .line 125
    .line 126
    .line 127
    goto :goto_2

    .line 128
    :pswitch_e
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/expression/tenoranimation/TenorAnimationJni;->a:Lxhg;

    .line 129
    .line 130
    const-string p0, "tenoranimation_jni"

    .line 131
    .line 132
    invoke-static {p0, v0}, Lcom/google/android/libraries/inputmethod/nativelib/NativeLibHelper;->c(Ljava/lang/String;Z)Z

    .line 133
    .line 134
    .line 135
    move-result p0

    .line 136
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    goto :goto_2

    .line 141
    :pswitch_f
    invoke-static {}, Lqht;->b()Lqhw;

    .line 142
    .line 143
    .line 144
    move-result-object p0

    .line 145
    goto :goto_2

    .line 146
    :pswitch_10
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 147
    .line 148
    goto :goto_2

    .line 149
    :pswitch_11
    sget-object p0, Leqb;->a:Ljava/lang/String;

    .line 150
    .line 151
    new-instance v0, Lepg;

    .line 152
    .line 153
    const/4 v4, 0x0

    .line 154
    const/4 v5, 0x0

    .line 155
    const/4 v1, 0x1

    .line 156
    const/4 v2, 0x6

    .line 157
    const-string v3, "AICore service disconnected"

    .line 158
    .line 159
    invoke-direct/range {v0 .. v5}, Lepg;-><init>(IILjava/lang/String;Ljava/lang/Throwable;Lenu;)V

    .line 160
    .line 161
    .line 162
    goto :goto_1

    .line 163
    :pswitch_12
    sget-object p0, Leps;->a:Ljava/lang/String;

    .line 164
    .line 165
    new-instance v0, Lepg;

    .line 166
    .line 167
    const/4 v4, 0x0

    .line 168
    const/4 v5, 0x0

    .line 169
    const/4 v1, 0x3

    .line 170
    const/4 v2, 0x6

    .line 171
    const-string v3, "AICore service disconnected"

    .line 172
    .line 173
    invoke-direct/range {v0 .. v5}, Lepg;-><init>(IILjava/lang/String;Ljava/lang/Throwable;Lenu;)V

    .line 174
    .line 175
    .line 176
    goto :goto_1

    .line 177
    :pswitch_13
    sget-object p0, Leps;->a:Ljava/lang/String;

    .line 178
    .line 179
    new-instance v0, Lepg;

    .line 180
    .line 181
    const/4 v4, 0x0

    .line 182
    const/4 v5, 0x0

    .line 183
    const/4 v1, 0x3

    .line 184
    const/4 v2, 0x6

    .line 185
    const-string v3, "AICore service disconnected"

    .line 186
    .line 187
    invoke-direct/range {v0 .. v5}, Lepg;-><init>(IILjava/lang/String;Ljava/lang/Throwable;Lenu;)V

    .line 188
    .line 189
    .line 190
    :goto_1
    move-object p0, v0

    .line 191
    :goto_2
    return-object p0

    .line 192
    nop

    .line 193
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
