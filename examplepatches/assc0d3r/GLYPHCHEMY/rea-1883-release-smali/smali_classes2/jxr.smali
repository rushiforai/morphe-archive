.class public final synthetic Ljxr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loaf;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ljxr;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljxr;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/util/List;I)V
    .locals 7

    .line 1
    iget v0, p0, Ljxr;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    sget-object v0, Ljyd;->d:Ljyd;

    .line 7
    .line 8
    sget-object v2, Lxvc;->b:Lxvc;

    .line 9
    .line 10
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 11
    .line 12
    .line 13
    move-result-object p2

    .line 14
    const/4 v3, 0x3

    .line 15
    new-array v3, v3, [Ljava/lang/Object;

    .line 16
    .line 17
    aput-object v2, v3, v1

    .line 18
    .line 19
    const/4 v4, 0x1

    .line 20
    aput-object p1, v3, v4

    .line 21
    .line 22
    const/4 v5, 0x2

    .line 23
    aput-object p2, v3, v5

    .line 24
    .line 25
    iget-object p0, p0, Ljxr;->a:Ljava/lang/Object;

    .line 26
    .line 27
    move-object p2, p0

    .line 28
    check-cast p2, Lcom/google/android/apps/inputmethod/libs/sharing/SharingLinkReceiveActivity;

    .line 29
    .line 30
    iget-object v6, p2, Lcom/google/android/apps/inputmethod/libs/sharing/SharingLinkReceiveActivity;->p:Lqhw;

    .line 31
    .line 32
    invoke-interface {v6, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    invoke-static {p1}, Ljxi;->m(Ljava/util/List;)Lwyx;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 40
    .line 41
    .line 42
    move-result v3

    .line 43
    if-nez v3, :cond_0

    .line 44
    .line 45
    sget-object p1, Ljyd;->c:Ljyd;

    .line 46
    .line 47
    new-array v3, v5, [Ljava/lang/Object;

    .line 48
    .line 49
    aput-object v2, v3, v1

    .line 50
    .line 51
    sget-object v2, Lxvb;->b:Lxvb;

    .line 52
    .line 53
    aput-object v2, v3, v4

    .line 54
    .line 55
    invoke-interface {v6, p1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    new-instance p1, Ljxm;

    .line 59
    .line 60
    invoke-direct {p1, v0, v1}, Ljxm;-><init>(Lwyx;Z)V

    .line 61
    .line 62
    .line 63
    move-object v0, p0

    .line 64
    check-cast v0, Lck;

    .line 65
    .line 66
    const v1, 0x7f0b0378

    .line 67
    .line 68
    .line 69
    invoke-virtual {v0, v1}, Lck;->findViewById(I)Landroid/view/View;

    .line 70
    .line 71
    .line 72
    move-result-object v1

    .line 73
    check-cast v1, Landroid/support/v7/widget/RecyclerView;

    .line 74
    .line 75
    invoke-static {v1, p1}, Ljxi;->g(Landroid/support/v7/widget/RecyclerView;Ljxm;)V

    .line 76
    .line 77
    .line 78
    iget-object p2, p2, Lcom/google/android/apps/inputmethod/libs/sharing/SharingLinkReceiveActivity;->o:Ljxi;

    .line 79
    .line 80
    const v1, 0x7f0b037b

    .line 81
    .line 82
    .line 83
    invoke-virtual {v0, v1}, Lck;->findViewById(I)Landroid/view/View;

    .line 84
    .line 85
    .line 86
    move-result-object v1

    .line 87
    check-cast v1, Lcom/google/android/libraries/inputmethod/widgets/text/LinkableTextView;

    .line 88
    .line 89
    invoke-virtual {p2, v1}, Loag;->l(Lcom/google/android/libraries/inputmethod/widgets/text/LinkableTextView;)V

    .line 90
    .line 91
    .line 92
    const p2, 0x7f0b037a

    .line 93
    .line 94
    .line 95
    invoke-virtual {v0, p2}, Lck;->findViewById(I)Landroid/view/View;

    .line 96
    .line 97
    .line 98
    move-result-object p2

    .line 99
    new-instance v0, Ljdi;

    .line 100
    .line 101
    const/16 v1, 0x14

    .line 102
    .line 103
    invoke-direct {v0, p0, p1, v1}, Ljdi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 104
    .line 105
    .line 106
    invoke-virtual {p2, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 107
    .line 108
    .line 109
    goto :goto_0

    .line 110
    :cond_0
    sget-object v0, Lxvf;->b:Lxvf;

    .line 111
    .line 112
    invoke-virtual {p2, v0}, Lcom/google/android/apps/inputmethod/libs/sharing/SharingLinkReceiveActivity;->t(Lxvf;)V

    .line 113
    .line 114
    .line 115
    move-object v0, p0

    .line 116
    check-cast v0, Lck;

    .line 117
    .line 118
    const v2, 0x7f0b0381

    .line 119
    .line 120
    .line 121
    invoke-virtual {v0, v2}, Lck;->findViewById(I)Landroid/view/View;

    .line 122
    .line 123
    .line 124
    move-result-object v2

    .line 125
    check-cast v2, Landroid/widget/TextView;

    .line 126
    .line 127
    iget-object p2, p2, Lcom/google/android/apps/inputmethod/libs/sharing/SharingLinkReceiveActivity;->o:Ljxi;

    .line 128
    .line 129
    const v3, 0x7f140ce7

    .line 130
    .line 131
    .line 132
    const v4, 0x7f140ce8

    .line 133
    .line 134
    .line 135
    const v5, 0x7f140ce6

    .line 136
    .line 137
    .line 138
    invoke-virtual {p2, p1, v5, v3, v4}, Ljxi;->a(Ljava/util/List;III)Ljava/lang/String;

    .line 139
    .line 140
    .line 141
    move-result-object p1

    .line 142
    invoke-virtual {v2, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 143
    .line 144
    .line 145
    invoke-static {}, Landroid/text/method/ScrollingMovementMethod;->getInstance()Landroid/text/method/MovementMethod;

    .line 146
    .line 147
    .line 148
    move-result-object p1

    .line 149
    invoke-virtual {v2, p1}, Landroid/widget/TextView;->setMovementMethod(Landroid/text/method/MovementMethod;)V

    .line 150
    .line 151
    .line 152
    const p1, 0x7f0b037f

    .line 153
    .line 154
    .line 155
    invoke-virtual {v0, p1}, Lck;->findViewById(I)Landroid/view/View;

    .line 156
    .line 157
    .line 158
    move-result-object p1

    .line 159
    invoke-virtual {p1, v1}, Landroid/view/View;->setVisibility(I)V

    .line 160
    .line 161
    .line 162
    const p1, 0x7f0b0374

    .line 163
    .line 164
    .line 165
    invoke-virtual {v0, p1}, Lck;->findViewById(I)Landroid/view/View;

    .line 166
    .line 167
    .line 168
    move-result-object p1

    .line 169
    const/16 p2, 0x8

    .line 170
    .line 171
    invoke-virtual {p1, p2}, Landroid/view/View;->setVisibility(I)V

    .line 172
    .line 173
    .line 174
    const p1, 0x7f0b0385

    .line 175
    .line 176
    .line 177
    invoke-virtual {v0, p1}, Lck;->findViewById(I)Landroid/view/View;

    .line 178
    .line 179
    .line 180
    move-result-object p1

    .line 181
    new-instance p2, Ljxe;

    .line 182
    .line 183
    const/4 v1, 0x4

    .line 184
    invoke-direct {p2, p0, v1}, Ljxe;-><init>(Ljava/lang/Object;I)V

    .line 185
    .line 186
    .line 187
    invoke-virtual {p1, p2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 188
    .line 189
    .line 190
    const p1, 0x7f0b0386

    .line 191
    .line 192
    .line 193
    invoke-virtual {v0, p1}, Lck;->findViewById(I)Landroid/view/View;

    .line 194
    .line 195
    .line 196
    move-result-object p1

    .line 197
    new-instance p2, Ljxe;

    .line 198
    .line 199
    const/4 v0, 0x5

    .line 200
    invoke-direct {p2, p0, v0}, Ljxe;-><init>(Ljava/lang/Object;I)V

    .line 201
    .line 202
    .line 203
    invoke-virtual {p1, p2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 204
    .line 205
    .line 206
    goto :goto_0

    .line 207
    :cond_1
    iget-object p0, p0, Ljxr;->a:Ljava/lang/Object;

    .line 208
    .line 209
    move-object v0, p0

    .line 210
    check-cast v0, Ljxu;

    .line 211
    .line 212
    check-cast p0, Landroid/app/Dialog;

    .line 213
    .line 214
    invoke-virtual {v0, p0, p1, p2, v1}, Ljxu;->b(Landroid/app/Dialog;Ljava/util/List;IZ)V

    .line 215
    .line 216
    .line 217
    :goto_0
    return-void
.end method
