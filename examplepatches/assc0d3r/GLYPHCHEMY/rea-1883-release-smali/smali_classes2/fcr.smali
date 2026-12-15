.class public final synthetic Lfcr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ltrk;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lfcr;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfcr;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(I)V
    .locals 7

    .line 1
    iget v0, p0, Lfcr;->$cid:I

    .line 2
    .line 3
    const-string v1, "https://policies.google.com/privacy"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "https://support.google.com/gboard/answer/9334583"

    .line 7
    .line 8
    const/4 v4, -0x1

    .line 9
    const/high16 v5, 0x10000000

    .line 10
    .line 11
    const-string v6, "android.intent.action.VIEW"

    .line 12
    .line 13
    packed-switch v0, :pswitch_data_0

    .line 14
    .line 15
    .line 16
    iget-object p0, p0, Lfcr;->a:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/text/LinkableTextView;

    .line 19
    .line 20
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/text/LinkableTextView;->a:Ltrk;

    .line 21
    .line 22
    if-eqz p0, :cond_2

    .line 23
    .line 24
    invoke-interface {p0, p1}, Ltrk;->a(I)V

    .line 25
    .line 26
    .line 27
    return-void

    .line 28
    :pswitch_0
    invoke-static {}, Lqht;->b()Lqhw;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    sget-object v0, Lqit;->v:Lqit;

    .line 33
    .line 34
    new-array v1, v2, [Ljava/lang/Object;

    .line 35
    .line 36
    invoke-interface {p1, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    iget-object p0, p0, Lfcr;->a:Ljava/lang/Object;

    .line 40
    .line 41
    check-cast p0, Lpzd;

    .line 42
    .line 43
    invoke-virtual {p0}, Lpzd;->getContext()Landroid/content/Context;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    invoke-static {p0}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    invoke-virtual {p1, p0, v4}, Lpiq;->v(Landroid/content/Context;I)V

    .line 52
    .line 53
    .line 54
    return-void

    .line 55
    :pswitch_1
    iget-object p0, p0, Lfcr;->a:Ljava/lang/Object;

    .line 56
    .line 57
    check-cast p0, Loag;

    .line 58
    .line 59
    iget-object p1, p0, Loag;->d:Landroid/content/Context;

    .line 60
    .line 61
    iget-object p0, p0, Loag;->f:Lphq;

    .line 62
    .line 63
    invoke-interface {p0, p1, v4}, Lphq;->v(Landroid/content/Context;I)V

    .line 64
    .line 65
    .line 66
    return-void

    .line 67
    :pswitch_2
    new-instance p1, Landroid/content/Intent;

    .line 68
    .line 69
    invoke-static {v1}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    invoke-direct {p1, v6, v0}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    .line 74
    .line 75
    .line 76
    invoke-virtual {p1, v5}, Landroid/content/Intent;->setFlags(I)Landroid/content/Intent;

    .line 77
    .line 78
    .line 79
    iget-object p0, p0, Lfcr;->a:Ljava/lang/Object;

    .line 80
    .line 81
    check-cast p0, Lkra;

    .line 82
    .line 83
    iget-object p0, p0, Lkra;->b:Landroid/content/Context;

    .line 84
    .line 85
    invoke-virtual {p0, p1}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V

    .line 86
    .line 87
    .line 88
    return-void

    .line 89
    :pswitch_3
    iget-object p0, p0, Lfcr;->a:Ljava/lang/Object;

    .line 90
    .line 91
    sget-object p1, Lnds;->a:Lndt;

    .line 92
    .line 93
    check-cast p0, Landroid/content/Context;

    .line 94
    .line 95
    const-string v0, "StateReportIntro"

    .line 96
    .line 97
    invoke-interface {p1, p0, v0}, Lndt;->a(Landroid/content/Context;Ljava/lang/String;)V

    .line 98
    .line 99
    .line 100
    goto :goto_1

    .line 101
    :pswitch_4
    iget-object p0, p0, Lfcr;->a:Ljava/lang/Object;

    .line 102
    .line 103
    sget-object p1, Lqit;->v:Lqit;

    .line 104
    .line 105
    new-array v0, v2, [Ljava/lang/Object;

    .line 106
    .line 107
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/sharing/GboardSharingSetupDonePage;

    .line 108
    .line 109
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/libs/sharing/GboardSharingSetupDonePage;->c:Lqhw;

    .line 110
    .line 111
    invoke-interface {v1, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 112
    .line 113
    .line 114
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/sharing/GboardSharingSetupDonePage;->b:Landroid/content/Context;

    .line 115
    .line 116
    invoke-static {p0}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 117
    .line 118
    .line 119
    move-result-object p1

    .line 120
    invoke-virtual {p1, p0, v4}, Lpiq;->v(Landroid/content/Context;I)V

    .line 121
    .line 122
    .line 123
    goto :goto_1

    .line 124
    :pswitch_5
    iget-object p0, p0, Lfcr;->a:Ljava/lang/Object;

    .line 125
    .line 126
    move-object p1, p0

    .line 127
    check-cast p1, Lijw;

    .line 128
    .line 129
    invoke-virtual {p1}, Lijw;->getContext()Landroid/content/Context;

    .line 130
    .line 131
    .line 132
    move-result-object p1

    .line 133
    invoke-static {p1}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 134
    .line 135
    .line 136
    move-result-object v0

    .line 137
    invoke-virtual {v0, p1, v4}, Lpiq;->v(Landroid/content/Context;I)V

    .line 138
    .line 139
    .line 140
    check-cast p0, Ldc;

    .line 141
    .line 142
    invoke-virtual {p0}, Ldc;->dismiss()V

    .line 143
    .line 144
    .line 145
    goto :goto_1

    .line 146
    :pswitch_6
    if-eqz p1, :cond_0

    .line 147
    .line 148
    const/4 v0, 0x1

    .line 149
    if-ne p1, v0, :cond_1

    .line 150
    .line 151
    const-string v1, "https://policies.google.com/terms/generative-ai/use-policy"

    .line 152
    .line 153
    goto :goto_0

    .line 154
    :cond_0
    const-string v1, "https://policies.google.com/terms"

    .line 155
    .line 156
    :cond_1
    :goto_0
    iget-object p0, p0, Lfcr;->a:Ljava/lang/Object;

    .line 157
    .line 158
    new-instance p1, Landroid/content/Intent;

    .line 159
    .line 160
    invoke-static {v1}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 161
    .line 162
    .line 163
    move-result-object v0

    .line 164
    invoke-direct {p1, v6, v0}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    .line 165
    .line 166
    .line 167
    invoke-virtual {p1, v5}, Landroid/content/Intent;->setFlags(I)Landroid/content/Intent;

    .line 168
    .line 169
    .line 170
    check-cast p0, Landroid/content/Context;

    .line 171
    .line 172
    invoke-virtual {p0, p1}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V

    .line 173
    .line 174
    .line 175
    goto :goto_1

    .line 176
    :pswitch_7
    new-instance p1, Landroid/content/Intent;

    .line 177
    .line 178
    invoke-direct {p1, v6}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 179
    .line 180
    .line 181
    invoke-virtual {p1, v5}, Landroid/content/Intent;->setFlags(I)Landroid/content/Intent;

    .line 182
    .line 183
    .line 184
    invoke-static {v3}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 185
    .line 186
    .line 187
    move-result-object v0

    .line 188
    invoke-virtual {p1, v0}, Landroid/content/Intent;->setData(Landroid/net/Uri;)Landroid/content/Intent;

    .line 189
    .line 190
    .line 191
    iget-object p0, p0, Lfcr;->a:Ljava/lang/Object;

    .line 192
    .line 193
    check-cast p0, Landroid/content/Context;

    .line 194
    .line 195
    invoke-virtual {p0, p1}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V

    .line 196
    .line 197
    .line 198
    goto :goto_1

    .line 199
    :pswitch_8
    new-instance p1, Landroid/content/Intent;

    .line 200
    .line 201
    invoke-direct {p1, v6}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 202
    .line 203
    .line 204
    invoke-virtual {p1, v5}, Landroid/content/Intent;->setFlags(I)Landroid/content/Intent;

    .line 205
    .line 206
    .line 207
    invoke-static {v3}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 208
    .line 209
    .line 210
    move-result-object v0

    .line 211
    invoke-virtual {p1, v0}, Landroid/content/Intent;->setData(Landroid/net/Uri;)Landroid/content/Intent;

    .line 212
    .line 213
    .line 214
    iget-object p0, p0, Lfcr;->a:Ljava/lang/Object;

    .line 215
    .line 216
    check-cast p0, Landroid/content/Context;

    .line 217
    .line 218
    invoke-virtual {p0, p1}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V

    .line 219
    .line 220
    .line 221
    :cond_2
    :goto_1
    return-void

    .line 222
    nop

    .line 223
    :pswitch_data_0
    .packed-switch 0x0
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
