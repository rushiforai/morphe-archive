.class public final Ldpm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldpj;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Ldpm;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final synthetic a(Landroid/os/Bundle;)Ldpk;
    .locals 8

    .line 1
    iget p0, p0, Ldpm;->$cid:I

    .line 2
    .line 3
    const-string v0, ""

    .line 4
    .line 5
    packed-switch p0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    new-instance p0, Ldpv;

    .line 9
    .line 10
    const-string v1, "TEXT_PASTE_PARAMS__TEXT"

    .line 11
    .line 12
    invoke-virtual {p1, v1}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    if-nez p1, :cond_b

    .line 17
    .line 18
    goto/16 :goto_3

    .line 19
    .line 20
    :pswitch_0
    new-instance p0, Ldpu;

    .line 21
    .line 22
    const-string v1, "SHOW_CARDS_PARAMS__CLIENT_SESSION_ID"

    .line 23
    .line 24
    invoke-virtual {p1, v1}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    if-eqz v1, :cond_0

    .line 29
    .line 30
    move-object v0, v1

    .line 31
    :cond_0
    const-string v1, "SHOW_CARDS_PARAMS__SELECTED_CARD_IDS"

    .line 32
    .line 33
    invoke-virtual {p1, v1}, Landroid/os/Bundle;->getStringArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    if-nez v1, :cond_1

    .line 38
    .line 39
    sget-object v1, Lacuo;->a:Lacuo;

    .line 40
    .line 41
    :cond_1
    const-string v2, "SHOW_CARDS_PARAMS__LIVE_DATA_QUERY_BUNDLE"

    .line 42
    .line 43
    invoke-virtual {p1, v2}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 44
    .line 45
    .line 46
    move-result-object v2

    .line 47
    const-string v3, "SHOW_CARDS_PARAMS__LIVE_DATA_QUERY_INTENT"

    .line 48
    .line 49
    const-class v4, Landroid/app/PendingIntent;

    .line 50
    .line 51
    invoke-static {p1, v3, v4}, Lbon;->t(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    check-cast p1, Landroid/app/PendingIntent;

    .line 56
    .line 57
    invoke-direct {p0, v0, v1, v2, p1}, Ldpu;-><init>(Ljava/lang/String;Ljava/util/List;Landroid/os/Bundle;Landroid/app/PendingIntent;)V

    .line 58
    .line 59
    .line 60
    return-object p0

    .line 61
    :pswitch_1
    new-instance p0, Ldpt;

    .line 62
    .line 63
    const-string v1, "SHARE_PHOTO_PARAMS__QUERY"

    .line 64
    .line 65
    invoke-virtual {p1, v1}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    if-eqz p1, :cond_2

    .line 70
    .line 71
    move-object v0, p1

    .line 72
    :cond_2
    invoke-direct {p0, v0}, Ldpt;-><init>(Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    return-object p0

    .line 76
    :pswitch_2
    new-instance p0, Ldps;

    .line 77
    .line 78
    invoke-direct {p0}, Ldps;-><init>()V

    .line 79
    .line 80
    .line 81
    return-object p0

    .line 82
    :pswitch_3
    new-instance p0, Ldpr;

    .line 83
    .line 84
    invoke-direct {p0}, Ldpr;-><init>()V

    .line 85
    .line 86
    .line 87
    return-object p0

    .line 88
    :pswitch_4
    new-instance p0, Ldpq;

    .line 89
    .line 90
    invoke-direct {p0}, Ldpq;-><init>()V

    .line 91
    .line 92
    .line 93
    return-object p0

    .line 94
    :pswitch_5
    new-instance v1, Ldpp;

    .line 95
    .line 96
    const-string p0, "uuid"

    .line 97
    .line 98
    invoke-virtual {p1, p0}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    if-nez p0, :cond_3

    .line 103
    .line 104
    move-object v2, v0

    .line 105
    goto :goto_0

    .line 106
    :cond_3
    move-object v2, p0

    .line 107
    :goto_0
    const-string p0, "remote_action"

    .line 108
    .line 109
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m$2()Ljava/lang/Class;

    .line 110
    .line 111
    .line 112
    move-result-object v3

    .line 113
    invoke-static {p1, p0, v3}, Lbon;->t(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object p0

    .line 117
    invoke-static {p0}, Lck$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Landroid/app/RemoteAction;

    .line 118
    .line 119
    .line 120
    move-result-object v3

    .line 121
    const-string p0, "overwrite_subtitle"

    .line 122
    .line 123
    invoke-virtual {p1, p0}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    if-nez p0, :cond_4

    .line 128
    .line 129
    move-object v4, v0

    .line 130
    goto :goto_1

    .line 131
    :cond_4
    move-object v4, p0

    .line 132
    :goto_1
    sget-object p0, Ldpo;->a:Ldpo;

    .line 133
    .line 134
    const-string p0, "action_type"

    .line 135
    .line 136
    invoke-virtual {p1, p0}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    sget-object v0, Ldpo;->f:Lacwt;

    .line 141
    .line 142
    new-instance v5, Lacub;

    .line 143
    .line 144
    check-cast v0, Lacue;

    .line 145
    .line 146
    invoke-direct {v5, v0}, Lacub;-><init>(Lacue;)V

    .line 147
    .line 148
    .line 149
    :goto_2
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 150
    .line 151
    .line 152
    move-result v0

    .line 153
    if-eqz v0, :cond_5

    .line 154
    .line 155
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 156
    .line 157
    .line 158
    move-result-object v0

    .line 159
    move-object v6, v0

    .line 160
    check-cast v6, Ldpo;

    .line 161
    .line 162
    iget-object v6, v6, Ldpo;->g:Ljava/lang/String;

    .line 163
    .line 164
    invoke-static {v6, p0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 165
    .line 166
    .line 167
    move-result v6

    .line 168
    if-nez v6, :cond_6

    .line 169
    .line 170
    goto :goto_2

    .line 171
    :cond_5
    const/4 v0, 0x0

    .line 172
    :cond_6
    check-cast v0, Ldpo;

    .line 173
    .line 174
    if-nez v0, :cond_7

    .line 175
    .line 176
    sget-object v0, Ldpo;->a:Ldpo;

    .line 177
    .line 178
    :cond_7
    move-object v5, v0

    .line 179
    const-string p0, "close_content_description"

    .line 180
    .line 181
    invoke-virtual {p1, p0}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 182
    .line 183
    .line 184
    move-result-object p0

    .line 185
    if-nez p0, :cond_8

    .line 186
    .line 187
    const-string p0, "Close"

    .line 188
    .line 189
    :cond_8
    move-object v6, p0

    .line 190
    const-string p0, "override_icon"

    .line 191
    .line 192
    const-class v0, Landroid/graphics/drawable/Icon;

    .line 193
    .line 194
    invoke-static {p1, p0, v0}, Lbon;->t(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 195
    .line 196
    .line 197
    move-result-object p0

    .line 198
    move-object v7, p0

    .line 199
    check-cast v7, Landroid/graphics/drawable/Icon;

    .line 200
    .line 201
    invoke-direct/range {v1 .. v7}, Ldpp;-><init>(Ljava/lang/String;Landroid/app/RemoteAction;Ljava/lang/String;Ldpo;Ljava/lang/String;Landroid/graphics/drawable/Icon;)V

    .line 202
    .line 203
    .line 204
    move-object p0, v1

    .line 205
    goto :goto_4

    .line 206
    :pswitch_6
    new-instance p0, Ldpl;

    .line 207
    .line 208
    invoke-direct {p0}, Ldpl;-><init>()V

    .line 209
    .line 210
    .line 211
    goto :goto_4

    .line 212
    :pswitch_7
    new-instance p0, Ldpn;

    .line 213
    .line 214
    const-string v1, "ADD_TO_LIST_PARAMS__TITLE"

    .line 215
    .line 216
    invoke-virtual {p1, v1}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 217
    .line 218
    .line 219
    move-result-object v1

    .line 220
    if-eqz v1, :cond_9

    .line 221
    .line 222
    move-object v0, v1

    .line 223
    :cond_9
    const-string v1, "ADD_TO_LIST_PARAMS__ITEMS"

    .line 224
    .line 225
    invoke-virtual {p1, v1}, Landroid/os/Bundle;->getStringArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 226
    .line 227
    .line 228
    move-result-object p1

    .line 229
    if-nez p1, :cond_a

    .line 230
    .line 231
    sget-object p1, Lacuo;->a:Lacuo;

    .line 232
    .line 233
    :cond_a
    invoke-direct {p0, v0, p1}, Ldpn;-><init>(Ljava/lang/String;Ljava/util/List;)V

    .line 234
    .line 235
    .line 236
    goto :goto_4

    .line 237
    :cond_b
    move-object v0, p1

    .line 238
    :goto_3
    invoke-direct {p0, v0}, Ldpv;-><init>(Ljava/lang/String;)V

    .line 239
    .line 240
    .line 241
    :goto_4
    return-object p0

    .line 242
    nop

    .line 243
    :pswitch_data_0
    .packed-switch 0x0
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
