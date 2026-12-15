.class public final synthetic Lpjz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lpjz;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lpjz;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 3

    .line 1
    iget v0, p0, Lpjz;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lpjz;->a:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast p1, Ljava/lang/Exception;

    .line 9
    .line 10
    invoke-interface {p0, p1}, Lacsc;->b(Ljava/lang/Throwable;)V

    .line 11
    .line 12
    .line 13
    return-void

    .line 14
    :pswitch_0
    iget-object p0, p0, Lpjz;->a:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast p0, Lqxy;

    .line 17
    .line 18
    iget-object p0, p0, Lqxy;->a:Lqyc;

    .line 19
    .line 20
    check-cast p1, Lqxf;

    .line 21
    .line 22
    iget-object p0, p0, Lqyc;->h:Landroid/graphics/Rect;

    .line 23
    .line 24
    invoke-interface {p1, p0}, Lqxf;->u(Landroid/graphics/Rect;)V

    .line 25
    .line 26
    .line 27
    return-void

    .line 28
    :pswitch_1
    check-cast p1, Lqxf;

    .line 29
    .line 30
    iget-object p0, p0, Lpjz;->a:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast p0, Landroid/view/View;

    .line 33
    .line 34
    invoke-interface {p1, p0}, Lqxf;->r(Landroid/view/View;)V

    .line 35
    .line 36
    .line 37
    return-void

    .line 38
    :pswitch_2
    check-cast p1, Lqxf;

    .line 39
    .line 40
    iget-object p0, p0, Lpjz;->a:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast p0, Lkar;

    .line 43
    .line 44
    invoke-interface {p1, p0}, Lqxf;->D(Lkar;)V

    .line 45
    .line 46
    .line 47
    return-void

    .line 48
    :pswitch_3
    check-cast p1, Lqxf;

    .line 49
    .line 50
    iget-object p0, p0, Lpjz;->a:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast p0, Lqyc;

    .line 53
    .line 54
    iget-object p0, p0, Lqyc;->n:Lqxc;

    .line 55
    .line 56
    invoke-interface {p1, p0}, Lqxf;->f(Lqxc;)V

    .line 57
    .line 58
    .line 59
    return-void

    .line 60
    :pswitch_4
    check-cast p1, Lqxf;

    .line 61
    .line 62
    iget-object p0, p0, Lpjz;->a:Ljava/lang/Object;

    .line 63
    .line 64
    check-cast p0, Lqyc;

    .line 65
    .line 66
    iget-object p0, p0, Lqyc;->g:Landroid/view/View;

    .line 67
    .line 68
    invoke-interface {p1, p0}, Lqxf;->t(Landroid/view/View;)V

    .line 69
    .line 70
    .line 71
    return-void

    .line 72
    :pswitch_5
    check-cast p1, Lqhs;

    .line 73
    .line 74
    iget-object p0, p0, Lpjz;->a:Ljava/lang/Object;

    .line 75
    .line 76
    invoke-interface {p1, p0}, Lqhs;->g(Laayi;)V

    .line 77
    .line 78
    .line 79
    return-void

    .line 80
    :pswitch_6
    check-cast p1, Lqhs;

    .line 81
    .line 82
    iget-object p0, p0, Lpjz;->a:Ljava/lang/Object;

    .line 83
    .line 84
    check-cast p0, Ljava/lang/String;

    .line 85
    .line 86
    invoke-interface {p1, p0}, Lqhs;->c(Ljava/lang/String;)V

    .line 87
    .line 88
    .line 89
    return-void

    .line 90
    :pswitch_7
    check-cast p1, Ltwi;

    .line 91
    .line 92
    sget-object v0, Lqbo;->a:Lxhg;

    .line 93
    .line 94
    iget-object v0, p1, Ltwi;->c:Ljava/lang/String;

    .line 95
    .line 96
    iget-object p0, p0, Lpjz;->a:Ljava/lang/Object;

    .line 97
    .line 98
    invoke-interface {p0, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 99
    .line 100
    .line 101
    iget-object p1, p1, Ltwi;->h:Laaxu;

    .line 102
    .line 103
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 104
    .line 105
    .line 106
    move-result-object p1

    .line 107
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 108
    .line 109
    .line 110
    move-result v0

    .line 111
    if-eqz v0, :cond_0

    .line 112
    .line 113
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object v0

    .line 117
    check-cast v0, Ltwh;

    .line 118
    .line 119
    iget-object v1, v0, Ltwh;->c:Ljava/lang/String;

    .line 120
    .line 121
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 122
    .line 123
    .line 124
    move-result-object v1

    .line 125
    const-string v2, "id: "

    .line 126
    .line 127
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 128
    .line 129
    .line 130
    move-result-object v1

    .line 131
    invoke-interface {p0, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 132
    .line 133
    .line 134
    iget-object v1, v0, Ltwh;->i:Ljava/lang/String;

    .line 135
    .line 136
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 137
    .line 138
    .line 139
    move-result-object v1

    .line 140
    const-string v2, "checksum: "

    .line 141
    .line 142
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 143
    .line 144
    .line 145
    move-result-object v1

    .line 146
    invoke-interface {p0, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 147
    .line 148
    .line 149
    iget-object v0, v0, Ltwh;->d:Ljava/lang/String;

    .line 150
    .line 151
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 152
    .line 153
    .line 154
    move-result-object v0

    .line 155
    const-string v1, "uri:"

    .line 156
    .line 157
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 158
    .line 159
    .line 160
    move-result-object v0

    .line 161
    invoke-interface {p0, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 162
    .line 163
    .line 164
    goto :goto_0

    .line 165
    :pswitch_8
    check-cast p1, Ljava/lang/Boolean;

    .line 166
    .line 167
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 168
    .line 169
    .line 170
    move-result v0

    .line 171
    iget-object p0, p0, Lpjz;->a:Ljava/lang/Object;

    .line 172
    .line 173
    check-cast p0, Lptv;

    .line 174
    .line 175
    iput-boolean v0, p0, Lptv;->j:Z

    .line 176
    .line 177
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 178
    .line 179
    .line 180
    move-result p1

    .line 181
    const-wide/16 v0, 0x1

    .line 182
    .line 183
    invoke-virtual {p0, v0, v1, p1}, Lptv;->O(JZ)V

    .line 184
    .line 185
    .line 186
    invoke-virtual {p0}, Lptv;->S()V

    .line 187
    .line 188
    .line 189
    goto :goto_1

    .line 190
    :pswitch_9
    check-cast p1, Lpnp;

    .line 191
    .line 192
    iget-object p0, p0, Lpjz;->a:Ljava/lang/Object;

    .line 193
    .line 194
    check-cast p0, Lpep;

    .line 195
    .line 196
    iget-object v0, p0, Lpep;->d:Lpnp;

    .line 197
    .line 198
    if-ne v0, p1, :cond_0

    .line 199
    .line 200
    const/4 p1, 0x0

    .line 201
    iput-object p1, p0, Lpep;->d:Lpnp;

    .line 202
    .line 203
    iput-object p1, p0, Lpep;->f:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 204
    .line 205
    iput-object p1, p0, Lpep;->e:Lqgf;

    .line 206
    .line 207
    goto :goto_1

    .line 208
    :pswitch_a
    iget-object p0, p0, Lpjz;->a:Ljava/lang/Object;

    .line 209
    .line 210
    check-cast p0, Lpki;

    .line 211
    .line 212
    iget-object v0, p0, Lpki;->v:Lpfw;

    .line 213
    .line 214
    iget-object p0, p0, Lpki;->U:Lpjf;

    .line 215
    .line 216
    check-cast p1, Landroid/view/inputmethod/CursorAnchorInfo;

    .line 217
    .line 218
    invoke-virtual {p0, p1, v0}, Lpjf;->k(Landroid/view/inputmethod/CursorAnchorInfo;Lpfw;)V

    .line 219
    .line 220
    .line 221
    :cond_0
    :goto_1
    return-void

    .line 222
    nop

    .line 223
    :pswitch_data_0
    .packed-switch 0x0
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

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 1

    .line 1
    iget v0, p0, Lpjz;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :pswitch_1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :pswitch_3
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :pswitch_5
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :pswitch_6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :pswitch_7
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    goto :goto_0

    .line 51
    :pswitch_8
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    goto :goto_0

    .line 56
    :pswitch_9
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    goto :goto_0

    .line 61
    :pswitch_a
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    :goto_0
    return-object p0

    .line 66
    nop

    .line 67
    :pswitch_data_0
    .packed-switch 0x0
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
