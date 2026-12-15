.class public final Lgn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lfc;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lgn;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lgn;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final F(Lfe;)V
    .locals 3

    .line 1
    iget v0, p0, Lgn;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_4

    .line 10
    .line 11
    iget-object p0, p0, Lgn;->a:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p0, Landroid/support/v7/widget/Toolbar;

    .line 14
    .line 15
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->a:Landroid/support/v7/widget/ActionMenuView;

    .line 16
    .line 17
    invoke-virtual {v0}, Landroid/support/v7/widget/ActionMenuView;->m()Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-nez v0, :cond_0

    .line 22
    .line 23
    iget-object v0, p0, Landroid/support/v7/widget/Toolbar;->C:Lluk;

    .line 24
    .line 25
    invoke-virtual {v0, p1}, Lluk;->n(Landroid/view/Menu;)V

    .line 26
    .line 27
    .line 28
    :cond_0
    iget-object p0, p0, Landroid/support/v7/widget/Toolbar;->A:Lfc;

    .line 29
    .line 30
    if-eqz p0, :cond_4

    .line 31
    .line 32
    invoke-interface {p0, p1}, Lfc;->F(Lfe;)V

    .line 33
    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_1
    iget-object p0, p0, Lgn;->a:Ljava/lang/Object;

    .line 37
    .line 38
    check-cast p0, Ldh;

    .line 39
    .line 40
    iget-object v0, p0, Ldh;->c:Llu;

    .line 41
    .line 42
    invoke-virtual {v0}, Llu;->m()Z

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    const/16 v1, 0x6c

    .line 47
    .line 48
    if-eqz v0, :cond_2

    .line 49
    .line 50
    iget-object p0, p0, Ldh;->a:Landroid/view/Window$Callback;

    .line 51
    .line 52
    invoke-interface {p0, v1, p1}, Landroid/view/Window$Callback;->onPanelClosed(ILandroid/view/Menu;)V

    .line 53
    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_2
    iget-object p0, p0, Ldh;->a:Landroid/view/Window$Callback;

    .line 57
    .line 58
    const/4 v0, 0x0

    .line 59
    const/4 v2, 0x0

    .line 60
    invoke-interface {p0, v0, v2, p1}, Landroid/view/Window$Callback;->onPreparePanel(ILandroid/view/View;Landroid/view/Menu;)Z

    .line 61
    .line 62
    .line 63
    move-result v0

    .line 64
    if-eqz v0, :cond_4

    .line 65
    .line 66
    invoke-interface {p0, v1, p1}, Landroid/view/Window$Callback;->onMenuOpened(ILandroid/view/Menu;)Z

    .line 67
    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_3
    iget-object p0, p0, Lgn;->a:Ljava/lang/Object;

    .line 71
    .line 72
    check-cast p0, Landroid/support/v7/widget/ActionMenuView;

    .line 73
    .line 74
    iget-object p0, p0, Landroid/support/v7/widget/ActionMenuView;->d:Lfc;

    .line 75
    .line 76
    if-eqz p0, :cond_4

    .line 77
    .line 78
    invoke-interface {p0, p1}, Lfc;->F(Lfe;)V

    .line 79
    .line 80
    .line 81
    :cond_4
    :goto_0
    return-void
.end method

.method public final J(Lfe;Landroid/view/MenuItem;)Z
    .locals 6

    .line 1
    iget p1, p0, Lgn;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    const/4 v1, 0x0

    .line 5
    if-eqz p1, :cond_4

    .line 6
    .line 7
    const/4 v2, 0x2

    .line 8
    if-ne p1, v2, :cond_5

    .line 9
    .line 10
    iget-object p0, p0, Lgn;->a:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast p0, Ljw;

    .line 13
    .line 14
    iget-object p0, p0, Ljw;->d:Lvqp;

    .line 15
    .line 16
    if-eqz p0, :cond_5

    .line 17
    .line 18
    iget-object p1, p0, Lvqp;->c:Ljava/lang/Object;

    .line 19
    .line 20
    move-object v2, p1

    .line 21
    check-cast v2, Ligk;

    .line 22
    .line 23
    invoke-virtual {v2}, Ligk;->gJ()I

    .line 24
    .line 25
    .line 26
    move-result v3

    .line 27
    if-le v3, v0, :cond_5

    .line 28
    .line 29
    iget-object v3, p0, Lvqp;->b:Ljava/lang/Object;

    .line 30
    .line 31
    move-object v4, v3

    .line 32
    check-cast v4, Lku;

    .line 33
    .line 34
    invoke-virtual {v4}, Lku;->b()I

    .line 35
    .line 36
    .line 37
    move-result v4

    .line 38
    const/4 v5, -0x1

    .line 39
    if-eq v4, v5, :cond_5

    .line 40
    .line 41
    if-ltz v4, :cond_5

    .line 42
    .line 43
    iget-object v5, v2, Ligk;->j:Ljava/util/List;

    .line 44
    .line 45
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 46
    .line 47
    .line 48
    move-result v5

    .line 49
    if-ge v4, v5, :cond_5

    .line 50
    .line 51
    check-cast p2, Lfg;

    .line 52
    .line 53
    iget p2, p2, Lfg;->a:I

    .line 54
    .line 55
    const v5, 0x7f0b0663

    .line 56
    .line 57
    .line 58
    if-ne p2, v5, :cond_0

    .line 59
    .line 60
    move-object p0, p1

    .line 61
    check-cast p0, Ligi;

    .line 62
    .line 63
    invoke-virtual {p0, v4, v1}, Ligi;->y(II)Z

    .line 64
    .line 65
    .line 66
    move-result p0

    .line 67
    if-eqz p0, :cond_5

    .line 68
    .line 69
    invoke-virtual {v2}, Ligk;->gJ()I

    .line 70
    .line 71
    .line 72
    move-result p0

    .line 73
    check-cast p1, Ljx;

    .line 74
    .line 75
    invoke-virtual {p1, v1, p0}, Ljx;->gT(II)V

    .line 76
    .line 77
    .line 78
    goto :goto_0

    .line 79
    :cond_0
    const v5, 0x7f0b0664

    .line 80
    .line 81
    .line 82
    if-ne p2, v5, :cond_1

    .line 83
    .line 84
    add-int/lit8 p0, v4, -0x1

    .line 85
    .line 86
    move-object p2, p1

    .line 87
    check-cast p2, Ligi;

    .line 88
    .line 89
    invoke-virtual {p2, v4, p0}, Ligi;->y(II)Z

    .line 90
    .line 91
    .line 92
    move-result p0

    .line 93
    if-eqz p0, :cond_5

    .line 94
    .line 95
    invoke-virtual {v2}, Ligk;->gJ()I

    .line 96
    .line 97
    .line 98
    move-result p0

    .line 99
    check-cast p1, Ljx;

    .line 100
    .line 101
    invoke-virtual {p1, v1, p0}, Ljx;->gT(II)V

    .line 102
    .line 103
    .line 104
    goto :goto_0

    .line 105
    :cond_1
    const v5, 0x7f0b0661

    .line 106
    .line 107
    .line 108
    if-ne p2, v5, :cond_2

    .line 109
    .line 110
    add-int/lit8 p0, v4, 0x1

    .line 111
    .line 112
    move-object p2, p1

    .line 113
    check-cast p2, Ligi;

    .line 114
    .line 115
    invoke-virtual {p2, v4, p0}, Ligi;->y(II)Z

    .line 116
    .line 117
    .line 118
    move-result p0

    .line 119
    if-eqz p0, :cond_5

    .line 120
    .line 121
    invoke-virtual {v2}, Ligk;->gJ()I

    .line 122
    .line 123
    .line 124
    move-result p0

    .line 125
    check-cast p1, Ljx;

    .line 126
    .line 127
    invoke-virtual {p1, v1, p0}, Ljx;->gT(II)V

    .line 128
    .line 129
    .line 130
    goto :goto_0

    .line 131
    :cond_2
    const v5, 0x7f0b075b

    .line 132
    .line 133
    .line 134
    if-ne p2, v5, :cond_5

    .line 135
    .line 136
    iget-object p0, p0, Lvqp;->a:Ljava/lang/Object;

    .line 137
    .line 138
    move-object p2, v3

    .line 139
    check-cast p2, Ligl;

    .line 140
    .line 141
    iget-object p2, p2, Ligl;->a:Landroid/view/View;

    .line 142
    .line 143
    invoke-virtual {p2}, Landroid/view/View;->clearFocus()V

    .line 144
    .line 145
    .line 146
    check-cast p0, Landroid/view/View;

    .line 147
    .line 148
    invoke-virtual {p0}, Landroid/view/View;->clearFocus()V

    .line 149
    .line 150
    .line 151
    iget-object p0, v2, Ligk;->e:Landroid/support/v7/widget/RecyclerView;

    .line 152
    .line 153
    if-eqz p0, :cond_3

    .line 154
    .line 155
    new-instance p2, Lhyj;

    .line 156
    .line 157
    const/4 v1, 0x7

    .line 158
    const/4 v2, 0x0

    .line 159
    invoke-direct {p2, p1, v3, v1, v2}, Lhyj;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 160
    .line 161
    .line 162
    invoke-virtual {p0, p2}, Landroid/support/v7/widget/RecyclerView;->post(Ljava/lang/Runnable;)Z

    .line 163
    .line 164
    .line 165
    goto :goto_0

    .line 166
    :cond_3
    check-cast p1, Ligi;

    .line 167
    .line 168
    invoke-virtual {p1, v4}, Ligi;->z(I)Z

    .line 169
    .line 170
    .line 171
    goto :goto_0

    .line 172
    :cond_4
    iget-object p0, p0, Lgn;->a:Ljava/lang/Object;

    .line 173
    .line 174
    check-cast p0, Landroid/support/v7/widget/ActionMenuView;

    .line 175
    .line 176
    iget-object p0, p0, Landroid/support/v7/widget/ActionMenuView;->e:Lacjv;

    .line 177
    .line 178
    if-eqz p0, :cond_5

    .line 179
    .line 180
    iget-object p0, p0, Lacjv;->a:Ljava/lang/Object;

    .line 181
    .line 182
    check-cast p0, Landroid/support/v7/widget/Toolbar;

    .line 183
    .line 184
    iget-object p1, p0, Landroid/support/v7/widget/Toolbar;->C:Lluk;

    .line 185
    .line 186
    invoke-virtual {p1, p2}, Lluk;->o(Landroid/view/MenuItem;)Z

    .line 187
    .line 188
    .line 189
    move-result p1

    .line 190
    if-nez p1, :cond_6

    .line 191
    .line 192
    iget-object p0, p0, Landroid/support/v7/widget/Toolbar;->w:Llp;

    .line 193
    .line 194
    if-eqz p0, :cond_5

    .line 195
    .line 196
    invoke-interface {p0, p2}, Llp;->a(Landroid/view/MenuItem;)Z

    .line 197
    .line 198
    .line 199
    move-result p0

    .line 200
    if-nez p0, :cond_6

    .line 201
    .line 202
    :cond_5
    move v0, v1

    .line 203
    :cond_6
    :goto_0
    return v0
.end method
