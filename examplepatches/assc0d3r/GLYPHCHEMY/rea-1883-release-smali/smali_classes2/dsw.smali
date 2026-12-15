.class public final synthetic Ldsw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcom/google/android/apps/inputmethod/latin/keyboard/LatinHandwritingPrimeKeyboard;I)V
    .locals 0

    .line 14
    iput p2, p0, Ldsw;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Ldsw;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lduw;I)V
    .locals 0

    .line 1
    iput p2, p0, Ldsw;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ldsw;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Leyr;I)V
    .locals 0

    .line 13
    iput p2, p0, Ldsw;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Ldsw;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lezu;I)V
    .locals 0

    .line 15
    iput p2, p0, Ldsw;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Ldsw;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Ldsw;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ldsw;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 5

    .line 1
    iget v0, p0, Ldsw;->$cid:I

    .line 2
    .line 3
    const v1, 0x7f140a75

    .line 4
    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    const/4 v3, 0x1

    .line 8
    const/4 v4, 0x0

    .line 9
    packed-switch v0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Ldsw;->a:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast p0, Lcom/google/android/apps/inputmethod/latin/preference/PrivacySettingsFragment;

    .line 15
    .line 16
    invoke-virtual {p0, v3}, Lcom/google/android/apps/inputmethod/latin/preference/PrivacySettingsFragment;->aF(Z)V

    .line 17
    .line 18
    .line 19
    return-void

    .line 20
    :pswitch_0
    iget-object p0, p0, Ldsw;->a:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast p0, Lrfs;

    .line 23
    .line 24
    invoke-static {p0}, Lfcf;->e(Lrfs;)V

    .line 25
    .line 26
    .line 27
    return-void

    .line 28
    :pswitch_1
    iget-object p0, p0, Ldsw;->a:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast p0, Lrfs;

    .line 31
    .line 32
    invoke-static {p0}, Lfcf;->e(Lrfs;)V

    .line 33
    .line 34
    .line 35
    return-void

    .line 36
    :pswitch_2
    iget-object p0, p0, Ldsw;->a:Ljava/lang/Object;

    .line 37
    .line 38
    check-cast p0, Lrfs;

    .line 39
    .line 40
    invoke-virtual {p0, v1}, Lrfs;->g(I)V

    .line 41
    .line 42
    .line 43
    return-void

    .line 44
    :pswitch_3
    iget-object p0, p0, Ldsw;->a:Ljava/lang/Object;

    .line 45
    .line 46
    check-cast p0, Lrfs;

    .line 47
    .line 48
    invoke-virtual {p0, v1}, Lrfs;->j(I)V

    .line 49
    .line 50
    .line 51
    return-void

    .line 52
    :pswitch_4
    iget-object p0, p0, Ldsw;->a:Ljava/lang/Object;

    .line 53
    .line 54
    check-cast p0, Lfbs;

    .line 55
    .line 56
    invoke-virtual {p0}, Lfbs;->az()V

    .line 57
    .line 58
    .line 59
    return-void

    .line 60
    :pswitch_5
    iget-object p0, p0, Ldsw;->a:Ljava/lang/Object;

    .line 61
    .line 62
    check-cast p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinPageableCandidatesHolderView;

    .line 63
    .line 64
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinPageableCandidatesHolderView;->G()V

    .line 65
    .line 66
    .line 67
    return-void

    .line 68
    :pswitch_6
    iget-object p0, p0, Ldsw;->a:Ljava/lang/Object;

    .line 69
    .line 70
    check-cast p0, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinPageableCandidatesHolderView;

    .line 71
    .line 72
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinPageableCandidatesHolderView;->B()V

    .line 73
    .line 74
    .line 75
    return-void

    .line 76
    :pswitch_7
    iget-object p0, p0, Ldsw;->a:Ljava/lang/Object;

    .line 77
    .line 78
    check-cast p0, Lezu;

    .line 79
    .line 80
    iget-object p0, p0, Lezu;->n:Lezt;

    .line 81
    .line 82
    if-eqz p0, :cond_2

    .line 83
    .line 84
    const/16 v0, 0x3e

    .line 85
    .line 86
    const-string v1, " "

    .line 87
    .line 88
    invoke-interface {p0, v0, v4, v1, v4}, Lezt;->g(ILqex;Ljava/lang/Object;Lqdz;)V

    .line 89
    .line 90
    .line 91
    return-void

    .line 92
    :pswitch_8
    iget-object p0, p0, Ldsw;->a:Ljava/lang/Object;

    .line 93
    .line 94
    check-cast p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinHandwritingPrimeKeyboard;

    .line 95
    .line 96
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinHandwritingPrimeKeyboard;->a:Leyr;

    .line 97
    .line 98
    if-eqz v0, :cond_0

    .line 99
    .line 100
    invoke-virtual {v0}, Leyr;->close()V

    .line 101
    .line 102
    .line 103
    iput-object v4, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinHandwritingPrimeKeyboard;->a:Leyr;

    .line 104
    .line 105
    :cond_0
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinHandwritingPrimeKeyboard;->b:Leyu;

    .line 106
    .line 107
    if-eqz p0, :cond_2

    .line 108
    .line 109
    iput-object v4, p0, Leyu;->g:Leyr;

    .line 110
    .line 111
    return-void

    .line 112
    :pswitch_9
    iget-object p0, p0, Ldsw;->a:Ljava/lang/Object;

    .line 113
    .line 114
    check-cast p0, Leyr;

    .line 115
    .line 116
    iget-boolean v0, p0, Leyr;->j:Z

    .line 117
    .line 118
    if-eqz v0, :cond_1

    .line 119
    .line 120
    invoke-virtual {p0}, Leyr;->k()V

    .line 121
    .line 122
    .line 123
    return-void

    .line 124
    :cond_1
    invoke-virtual {p0}, Leyr;->e()V

    .line 125
    .line 126
    .line 127
    iget-object v0, p0, Leyr;->b:Lqxf;

    .line 128
    .line 129
    iget-object v1, p0, Leyr;->g:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 130
    .line 131
    invoke-interface {v0, v1, v4, v3}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 132
    .line 133
    .line 134
    invoke-virtual {p0}, Leyr;->i()V

    .line 135
    .line 136
    .line 137
    goto :goto_0

    .line 138
    :pswitch_a
    iget-object p0, p0, Ldsw;->a:Ljava/lang/Object;

    .line 139
    .line 140
    check-cast p0, Leyj;

    .line 141
    .line 142
    iget-object p0, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 143
    .line 144
    if-eqz p0, :cond_2

    .line 145
    .line 146
    invoke-virtual {p0, v2}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->J(Z)V

    .line 147
    .line 148
    .line 149
    goto :goto_0

    .line 150
    :pswitch_b
    iget-object p0, p0, Ldsw;->a:Ljava/lang/Object;

    .line 151
    .line 152
    check-cast p0, Leyj;

    .line 153
    .line 154
    iget-object p0, p0, Leyj;->c:Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;

    .line 155
    .line 156
    if-eqz p0, :cond_2

    .line 157
    .line 158
    invoke-virtual {p0, v3}, Lcom/google/android/apps/inputmethod/latin/keyboard/widget/LatinFixedCountCandidatesHolderView;->J(Z)V

    .line 159
    .line 160
    .line 161
    goto :goto_0

    .line 162
    :pswitch_c
    iget-object p0, p0, Ldsw;->a:Ljava/lang/Object;

    .line 163
    .line 164
    check-cast p0, Leqg;

    .line 165
    .line 166
    iget-object v0, p0, Leqg;->a:Lepi;

    .line 167
    .line 168
    iget-object p0, p0, Leqg;->b:Lepj;

    .line 169
    .line 170
    invoke-interface {p0, v0}, Lepj;->a(Lepi;)V

    .line 171
    .line 172
    .line 173
    goto :goto_0

    .line 174
    :pswitch_d
    iget-object p0, p0, Ldsw;->a:Ljava/lang/Object;

    .line 175
    .line 176
    invoke-interface {p0, v2}, Lycb;->cancel(Z)Z

    .line 177
    .line 178
    .line 179
    goto :goto_0

    .line 180
    :pswitch_e
    sget-object v0, Leqb;->a:Ljava/lang/String;

    .line 181
    .line 182
    const-string v1, "Cleaning up due to autoUnbind."

    .line 183
    .line 184
    invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 185
    .line 186
    .line 187
    iget-object p0, p0, Ldsw;->a:Ljava/lang/Object;

    .line 188
    .line 189
    check-cast p0, Leqb;

    .line 190
    .line 191
    invoke-virtual {p0}, Leqb;->f()V

    .line 192
    .line 193
    .line 194
    goto :goto_0

    .line 195
    :pswitch_f
    sget-object v0, Leps;->a:Ljava/lang/String;

    .line 196
    .line 197
    iget-object p0, p0, Ldsw;->a:Ljava/lang/Object;

    .line 198
    .line 199
    if-eqz p0, :cond_2

    .line 200
    .line 201
    :try_start_0
    invoke-interface {p0}, Lene;->e()V
    :try_end_0
    .catch Landroid/os/RemoteException; {:try_start_0 .. :try_end_0} :catch_0

    .line 202
    .line 203
    .line 204
    goto :goto_0

    .line 205
    :catch_0
    move-exception p0

    .line 206
    sget-object v0, Leps;->a:Ljava/lang/String;

    .line 207
    .line 208
    const-string v1, "Failed to cancel preparation of inference engine"

    .line 209
    .line 210
    invoke-static {v0, v1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 211
    .line 212
    .line 213
    goto :goto_0

    .line 214
    :pswitch_10
    sget-object v0, Leps;->a:Ljava/lang/String;

    .line 215
    .line 216
    iget-object p0, p0, Ldsw;->a:Ljava/lang/Object;

    .line 217
    .line 218
    if-eqz p0, :cond_2

    .line 219
    .line 220
    :try_start_1
    invoke-interface {p0}, Lene;->e()V
    :try_end_1
    .catch Landroid/os/RemoteException; {:try_start_1 .. :try_end_1} :catch_1

    .line 221
    .line 222
    .line 223
    goto :goto_0

    .line 224
    :catch_1
    move-exception p0

    .line 225
    sget-object v0, Leps;->a:Ljava/lang/String;

    .line 226
    .line 227
    const-string v1, "Failed to cancel inference"

    .line 228
    .line 229
    invoke-static {v0, v1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 230
    .line 231
    .line 232
    goto :goto_0

    .line 233
    :pswitch_11
    iget-object p0, p0, Ldsw;->a:Ljava/lang/Object;

    .line 234
    .line 235
    move-object v0, p0

    .line 236
    check-cast v0, Lduw;

    .line 237
    .line 238
    iget-object v0, v0, Lduw;->c:Leex;

    .line 239
    .line 240
    invoke-interface {v0, p0}, Leex;->a(Leey;)V

    .line 241
    .line 242
    .line 243
    goto :goto_0

    .line 244
    :pswitch_12
    iget-object p0, p0, Ldsw;->a:Ljava/lang/Object;

    .line 245
    .line 246
    check-cast p0, Ldst;

    .line 247
    .line 248
    invoke-virtual {p0}, Ldst;->C()V

    .line 249
    .line 250
    .line 251
    goto :goto_0

    .line 252
    :pswitch_13
    iget-object p0, p0, Ldsw;->a:Ljava/lang/Object;

    .line 253
    .line 254
    check-cast p0, Ldsx;

    .line 255
    .line 256
    iget-object p0, p0, Ldsx;->a:Lcom/android/settingslib/widget/SliderPreference;

    .line 257
    .line 258
    invoke-virtual {p0}, Landroidx/preference/Preference;->d()V

    .line 259
    .line 260
    .line 261
    :cond_2
    :goto_0
    return-void

    .line 262
    nop

    .line 263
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
