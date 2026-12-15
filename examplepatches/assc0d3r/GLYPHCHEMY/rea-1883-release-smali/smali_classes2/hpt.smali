.class public final synthetic Lhpt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Supplier;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lhpt;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhpt;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 3

    .line 1
    iget v0, p0, Lhpt;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const v2, 0x7f0b05e0

    .line 5
    .line 6
    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    iget-object p0, p0, Lhpt;->a:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast p0, Lqzm;

    .line 13
    .line 14
    const-string v0, "pref_key_gif_simplified_header_state"

    .line 15
    .line 16
    invoke-static {p0, v0}, Lgpk;->a(Lqzm;Ljava/lang/String;)Lgpk;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    return-object v1

    .line 21
    :pswitch_0
    iget-object p0, p0, Lhpt;->a:Ljava/lang/Object;

    .line 22
    .line 23
    invoke-interface {p0}, Lpnq;->dB()Lmrd;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    return-object v1

    .line 28
    :pswitch_1
    iget-object p0, p0, Lhpt;->a:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast p0, Ljmo;

    .line 31
    .line 32
    iget-object v1, p0, Ljmo;->u:Ljava/lang/String;

    .line 33
    .line 34
    return-object v1

    .line 35
    :pswitch_2
    iget-object p0, p0, Lhpt;->a:Ljava/lang/Object;

    .line 36
    .line 37
    check-cast p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;

    .line 38
    .line 39
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;->eN()Lmrd;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    return-object v1

    .line 44
    :pswitch_3
    iget-object p0, p0, Lhpt;->a:Ljava/lang/Object;

    .line 45
    .line 46
    invoke-interface {p0}, Lpnq;->dB()Lmrd;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    return-object v1

    .line 51
    :pswitch_4
    iget-object p0, p0, Lhpt;->a:Ljava/lang/Object;

    .line 52
    .line 53
    check-cast p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;

    .line 54
    .line 55
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;->eN()Lmrd;

    .line 56
    .line 57
    .line 58
    move-result-object v1

    .line 59
    return-object v1

    .line 60
    :pswitch_5
    iget-object p0, p0, Lhpt;->a:Ljava/lang/Object;

    .line 61
    .line 62
    check-cast p0, Ljhq;

    .line 63
    .line 64
    iget-object v1, p0, Ljhq;->i:Ljqw;

    .line 65
    .line 66
    return-object v1

    .line 67
    :pswitch_6
    iget-object p0, p0, Lhpt;->a:Ljava/lang/Object;

    .line 68
    .line 69
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard;

    .line 70
    .line 71
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard;->g:Ljqw;

    .line 72
    .line 73
    return-object v1

    .line 74
    :pswitch_7
    iget-object p0, p0, Lhpt;->a:Ljava/lang/Object;

    .line 75
    .line 76
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;

    .line 77
    .line 78
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;->R()Z

    .line 79
    .line 80
    .line 81
    move-result p0

    .line 82
    if-eqz p0, :cond_0

    .line 83
    .line 84
    invoke-static {}, Ljas;->b()Lj$/time/Duration;

    .line 85
    .line 86
    .line 87
    move-result-object v1

    .line 88
    return-object v1

    .line 89
    :cond_0
    invoke-static {}, Ljas;->a()Lj$/time/Duration;

    .line 90
    .line 91
    .line 92
    move-result-object v1

    .line 93
    return-object v1

    .line 94
    :pswitch_8
    iget-object p0, p0, Lhpt;->a:Ljava/lang/Object;

    .line 95
    .line 96
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;

    .line 97
    .line 98
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerTabletKeyboard;->f:Ljava/lang/String;

    .line 99
    .line 100
    return-object v1

    .line 101
    :pswitch_9
    iget-object p0, p0, Lhpt;->a:Ljava/lang/Object;

    .line 102
    .line 103
    invoke-interface {p0}, Lpnq;->dB()Lmrd;

    .line 104
    .line 105
    .line 106
    move-result-object v1

    .line 107
    return-object v1

    .line 108
    :pswitch_a
    iget-object p0, p0, Lhpt;->a:Ljava/lang/Object;

    .line 109
    .line 110
    invoke-static {p0}, Lccz;->L(Ljava/lang/Object;)Ljava/lang/String;

    .line 111
    .line 112
    .line 113
    move-result-object v1

    .line 114
    return-object v1

    .line 115
    :pswitch_b
    iget-object p0, p0, Lhpt;->a:Ljava/lang/Object;

    .line 116
    .line 117
    check-cast p0, Ljcu;

    .line 118
    .line 119
    iget-object v1, p0, Ljcu;->l:Landroid/view/inputmethod/EditorInfo;

    .line 120
    .line 121
    return-object v1

    .line 122
    :pswitch_c
    iget-object p0, p0, Lhpt;->a:Ljava/lang/Object;

    .line 123
    .line 124
    const-string v0, "<this>"

    .line 125
    .line 126
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    invoke-interface {p0}, Lpnq;->dB()Lmrd;

    .line 130
    .line 131
    .line 132
    move-result-object v1

    .line 133
    goto :goto_0

    .line 134
    :pswitch_d
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 135
    .line 136
    new-instance v0, Ljava/lang/StringBuilder;

    .line 137
    .line 138
    const-string v2, "Image attributes at "

    .line 139
    .line 140
    invoke-direct {v0, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 141
    .line 142
    .line 143
    iget-object p0, p0, Lhpt;->a:Ljava/lang/Object;

    .line 144
    .line 145
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 146
    .line 147
    .line 148
    const-string p0, " are not decodable"

    .line 149
    .line 150
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 151
    .line 152
    .line 153
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 154
    .line 155
    .line 156
    move-result-object p0

    .line 157
    invoke-direct {v1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 158
    .line 159
    .line 160
    goto :goto_0

    .line 161
    :pswitch_e
    iget-object p0, p0, Lhpt;->a:Ljava/lang/Object;

    .line 162
    .line 163
    invoke-static {p0}, Lccz;->L(Ljava/lang/Object;)Ljava/lang/String;

    .line 164
    .line 165
    .line 166
    move-result-object v1

    .line 167
    goto :goto_0

    .line 168
    :pswitch_f
    iget-object p0, p0, Lhpt;->a:Ljava/lang/Object;

    .line 169
    .line 170
    check-cast p0, Lijk;

    .line 171
    .line 172
    iget-object v1, p0, Lijk;->a:Landroid/net/Uri;

    .line 173
    .line 174
    goto :goto_0

    .line 175
    :pswitch_10
    iget-object p0, p0, Lhpt;->a:Ljava/lang/Object;

    .line 176
    .line 177
    check-cast p0, Lniv;

    .line 178
    .line 179
    invoke-virtual {p0}, Lniv;->a()Lniy;

    .line 180
    .line 181
    .line 182
    move-result-object v1

    .line 183
    goto :goto_0

    .line 184
    :pswitch_11
    iget-object p0, p0, Lhpt;->a:Ljava/lang/Object;

    .line 185
    .line 186
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/jarvis/JarvisKeyboard;

    .line 187
    .line 188
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/jarvis/JarvisKeyboard;->z:Lpnq;

    .line 189
    .line 190
    invoke-interface {p0}, Lpnq;->k()Landroid/view/View;

    .line 191
    .line 192
    .line 193
    move-result-object p0

    .line 194
    if-eqz p0, :cond_2

    .line 195
    .line 196
    invoke-virtual {p0, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 197
    .line 198
    .line 199
    move-result-object v1

    .line 200
    goto :goto_0

    .line 201
    :pswitch_12
    iget-object p0, p0, Lhpt;->a:Ljava/lang/Object;

    .line 202
    .line 203
    check-cast p0, Lhpn;

    .line 204
    .line 205
    iget-object p0, p0, Lhpn;->c:Lotc;

    .line 206
    .line 207
    invoke-interface {p0}, Lotc;->j()Z

    .line 208
    .line 209
    .line 210
    move-result p0

    .line 211
    const/4 v0, 0x1

    .line 212
    if-nez p0, :cond_1

    .line 213
    .line 214
    sget-object p0, Lhwk;->g:Lomh;

    .line 215
    .line 216
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 217
    .line 218
    .line 219
    move-result-object p0

    .line 220
    check-cast p0, Ljava/lang/Boolean;

    .line 221
    .line 222
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 223
    .line 224
    .line 225
    move-result p0

    .line 226
    if-nez p0, :cond_1

    .line 227
    .line 228
    const/4 v0, 0x0

    .line 229
    :cond_1
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 230
    .line 231
    .line 232
    move-result-object v1

    .line 233
    goto :goto_0

    .line 234
    :pswitch_13
    iget-object p0, p0, Lhpt;->a:Ljava/lang/Object;

    .line 235
    .line 236
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/jarvis/JarvisKeyboard;

    .line 237
    .line 238
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/jarvis/JarvisKeyboard;->z:Lpnq;

    .line 239
    .line 240
    invoke-interface {p0}, Lpnq;->k()Landroid/view/View;

    .line 241
    .line 242
    .line 243
    move-result-object p0

    .line 244
    if-eqz p0, :cond_2

    .line 245
    .line 246
    invoke-virtual {p0, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 247
    .line 248
    .line 249
    move-result-object v1

    .line 250
    :cond_2
    :goto_0
    return-object v1

    .line 251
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
