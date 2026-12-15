.class public final Lqwy;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Lqyi;

.field b:Lqwz;

.field c:I

.field d:I

.field e:Ljava/lang/Runnable;

.field final f:Landroid/graphics/Rect;

.field final synthetic g:Lqxa;

.field private h:Z


# direct methods
.method public constructor <init>(Lqxa;Lqyi;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqwy;->g:Lqxa;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    new-instance p1, Landroid/graphics/Rect;

    .line 10
    .line 11
    invoke-direct {p1}, Landroid/graphics/Rect;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Lqwy;->f:Landroid/graphics/Rect;

    .line 15
    .line 16
    iput-object p2, p0, Lqwy;->a:Lqyi;

    .line 17
    .line 18
    sget-object p1, Lqwz;->a:Lqwz;

    .line 19
    .line 20
    iput-object p1, p0, Lqwy;->b:Lqwz;

    .line 21
    .line 22
    return-void
.end method


# virtual methods
.method final a()V
    .locals 1

    .line 1
    iget-object v0, p0, Lqwy;->e:Ljava/lang/Runnable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {v0}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lqwy;->e:Ljava/lang/Runnable;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final b(Lqwz;)V
    .locals 10

    .line 1
    iget-object v0, p0, Lqwy;->b:Lqwz;

    .line 2
    .line 3
    if-eq v0, p1, :cond_f

    .line 4
    .line 5
    sget-object v1, Lqwz;->e:Lqwz;

    .line 6
    .line 7
    if-ne v0, v1, :cond_0

    .line 8
    .line 9
    sget-object v2, Lqwz;->d:Lqwz;

    .line 10
    .line 11
    if-eq p1, v2, :cond_f

    .line 12
    .line 13
    :cond_0
    sget-object v2, Lqwz;->c:Lqwz;

    .line 14
    .line 15
    if-ne v0, v2, :cond_1

    .line 16
    .line 17
    sget-object v3, Lqwz;->b:Lqwz;

    .line 18
    .line 19
    if-eq p1, v3, :cond_f

    .line 20
    .line 21
    :cond_1
    invoke-virtual {p1}, Lqwz;->ordinal()I

    .line 22
    .line 23
    .line 24
    move-result v3

    .line 25
    if-eqz v3, :cond_e

    .line 26
    .line 27
    const/4 v4, 0x5

    .line 28
    const/4 v5, 0x4

    .line 29
    const/4 v6, 0x3

    .line 30
    const/4 v7, 0x2

    .line 31
    const/4 v8, 0x1

    .line 32
    const/4 v9, 0x0

    .line 33
    if-eq v3, v8, :cond_6

    .line 34
    .line 35
    if-eq v3, v7, :cond_5

    .line 36
    .line 37
    if-eq v3, v6, :cond_4

    .line 38
    .line 39
    if-eq v3, v5, :cond_3

    .line 40
    .line 41
    if-ne v3, v4, :cond_2

    .line 42
    .line 43
    if-ne v0, v1, :cond_e

    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_2
    new-instance p0, Ljava/lang/RuntimeException;

    .line 47
    .line 48
    invoke-direct {p0, v9, v9}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 49
    .line 50
    .line 51
    throw p0

    .line 52
    :cond_3
    sget-object v1, Lqwz;->d:Lqwz;

    .line 53
    .line 54
    if-ne v0, v1, :cond_e

    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_4
    sget-object v1, Lqwz;->b:Lqwz;

    .line 58
    .line 59
    if-eq v0, v1, :cond_7

    .line 60
    .line 61
    if-ne v0, v2, :cond_e

    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_5
    sget-object v1, Lqwz;->b:Lqwz;

    .line 65
    .line 66
    if-ne v0, v1, :cond_e

    .line 67
    .line 68
    goto :goto_0

    .line 69
    :cond_6
    sget-object v2, Lqwz;->a:Lqwz;

    .line 70
    .line 71
    if-eq v0, v2, :cond_7

    .line 72
    .line 73
    if-eq v0, v1, :cond_7

    .line 74
    .line 75
    sget-object v1, Lqwz;->d:Lqwz;

    .line 76
    .line 77
    if-ne v0, v1, :cond_e

    .line 78
    .line 79
    :cond_7
    :goto_0
    invoke-virtual {p0}, Lqwy;->a()V

    .line 80
    .line 81
    .line 82
    iput-object p1, p0, Lqwy;->b:Lqwz;

    .line 83
    .line 84
    invoke-virtual {p0}, Lqwy;->d()V

    .line 85
    .line 86
    .line 87
    iget-object p1, p0, Lqwy;->g:Lqxa;

    .line 88
    .line 89
    invoke-virtual {p1}, Lqxa;->N()V

    .line 90
    .line 91
    .line 92
    iget-object v0, p0, Lqwy;->b:Lqwz;

    .line 93
    .line 94
    invoke-virtual {v0}, Lqwz;->ordinal()I

    .line 95
    .line 96
    .line 97
    move-result v0

    .line 98
    if-eq v0, v8, :cond_b

    .line 99
    .line 100
    if-eq v0, v7, :cond_a

    .line 101
    .line 102
    if-eq v0, v6, :cond_9

    .line 103
    .line 104
    if-eq v0, v5, :cond_8

    .line 105
    .line 106
    if-ne v0, v4, :cond_c

    .line 107
    .line 108
    new-instance v9, Louh;

    .line 109
    .line 110
    const/16 v0, 0xe

    .line 111
    .line 112
    invoke-direct {v9, p0, v0}, Louh;-><init>(Ljava/lang/Object;I)V

    .line 113
    .line 114
    .line 115
    goto :goto_1

    .line 116
    :cond_8
    new-instance v9, Louh;

    .line 117
    .line 118
    const/16 v0, 0xd

    .line 119
    .line 120
    invoke-direct {v9, p0, v0}, Louh;-><init>(Ljava/lang/Object;I)V

    .line 121
    .line 122
    .line 123
    goto :goto_1

    .line 124
    :cond_9
    new-instance v9, Louh;

    .line 125
    .line 126
    const/16 v0, 0xc

    .line 127
    .line 128
    invoke-direct {v9, p0, v0}, Louh;-><init>(Ljava/lang/Object;I)V

    .line 129
    .line 130
    .line 131
    goto :goto_1

    .line 132
    :cond_a
    new-instance v9, Louh;

    .line 133
    .line 134
    const/16 v0, 0xb

    .line 135
    .line 136
    invoke-direct {v9, p0, v0}, Louh;-><init>(Ljava/lang/Object;I)V

    .line 137
    .line 138
    .line 139
    goto :goto_1

    .line 140
    :cond_b
    new-instance v9, Louh;

    .line 141
    .line 142
    const/16 v0, 0xa

    .line 143
    .line 144
    invoke-direct {v9, p0, v0}, Louh;-><init>(Ljava/lang/Object;I)V

    .line 145
    .line 146
    .line 147
    :cond_c
    :goto_1
    if-eqz v9, :cond_f

    .line 148
    .line 149
    iget-object p0, p0, Lqwy;->a:Lqyi;

    .line 150
    .line 151
    iget-object p0, p0, Lqyi;->p:Lqxc;

    .line 152
    .line 153
    if-eqz p0, :cond_d

    .line 154
    .line 155
    invoke-static {v9, p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 156
    .line 157
    .line 158
    :cond_d
    invoke-virtual {p1}, Lqxa;->H()Ljava/util/List;

    .line 159
    .line 160
    .line 161
    move-result-object p0

    .line 162
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 163
    .line 164
    .line 165
    move-result-object p0

    .line 166
    :goto_2
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 167
    .line 168
    .line 169
    move-result p1

    .line 170
    if-eqz p1, :cond_f

    .line 171
    .line 172
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    move-result-object p1

    .line 176
    check-cast p1, Lqxc;

    .line 177
    .line 178
    invoke-static {v9, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 179
    .line 180
    .line 181
    goto :goto_2

    .line 182
    :cond_e
    sget-object v0, Lqxa;->a:Lxhg;

    .line 183
    .line 184
    sget-object v1, Lood;->a:Lood;

    .line 185
    .line 186
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 187
    .line 188
    .line 189
    move-result-object v0

    .line 190
    const/16 v1, 0x539

    .line 191
    .line 192
    const-string v2, "AbstractPopupViewManager.java"

    .line 193
    .line 194
    const-string v3, "com/google/android/libraries/inputmethod/popupviewmanager/AbstractPopupViewManager$PopupViewInfo"

    .line 195
    .line 196
    const-string v4, "changeStatus"

    .line 197
    .line 198
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 199
    .line 200
    .line 201
    move-result-object v0

    .line 202
    check-cast v0, Lxhd;

    .line 203
    .line 204
    iget-object p0, p0, Lqwy;->b:Lqwz;

    .line 205
    .line 206
    const-string v1, "invalid popup state change %s-> %s"

    .line 207
    .line 208
    invoke-interface {v0, v1, p0, p1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 209
    .line 210
    .line 211
    :cond_f
    return-void
.end method

.method final c(Lqyi;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lqwy;->a:Lqyi;

    .line 2
    .line 3
    invoke-virtual {p0}, Lqwy;->d()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lqwy;->g:Lqxa;

    .line 7
    .line 8
    invoke-virtual {p0}, Lqxa;->N()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method final d()V
    .locals 4

    .line 1
    iget-object v0, p0, Lqwy;->a:Lqyi;

    .line 2
    .line 3
    iget-boolean v0, v0, Lqyi;->w:Z

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_1

    .line 7
    .line 8
    iget-object v0, p0, Lqwy;->b:Lqwz;

    .line 9
    .line 10
    sget-object v2, Lqwz;->b:Lqwz;

    .line 11
    .line 12
    const/4 v3, 0x1

    .line 13
    if-eq v0, v2, :cond_0

    .line 14
    .line 15
    sget-object v2, Lqwz;->c:Lqwz;

    .line 16
    .line 17
    if-ne v0, v2, :cond_1

    .line 18
    .line 19
    :cond_0
    move v1, v3

    .line 20
    :cond_1
    iget-boolean v0, p0, Lqwy;->h:Z

    .line 21
    .line 22
    if-eq v0, v1, :cond_2

    .line 23
    .line 24
    iput-boolean v1, p0, Lqwy;->h:Z

    .line 25
    .line 26
    invoke-static {v1}, Lplr;->a(Z)V

    .line 27
    .line 28
    .line 29
    :cond_2
    return-void
.end method
