.class public final synthetic Lprt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnLayoutChangeListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Lprt;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lprt;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lpta;I)V
    .locals 0

    .line 1
    iput p2, p0, Lprt;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lprt;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lwgg;I)V
    .locals 0

    .line 13
    iput p2, p0, Lprt;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lprt;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final onLayoutChange(Landroid/view/View;IIIIIIII)V
    .locals 5

    .line 1
    iget v0, p0, Lprt;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_8

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    const/4 v2, 0x2

    .line 7
    if-eq v0, v1, :cond_7

    .line 8
    .line 9
    if-eq v0, v2, :cond_6

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_4

    .line 13
    .line 14
    const/4 v1, 0x4

    .line 15
    if-eq v0, v1, :cond_0

    .line 16
    .line 17
    iget-object p0, p0, Lprt;->a:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast p0, Lwgg;

    .line 20
    .line 21
    invoke-virtual {p0, p1}, Lwgg;->c(Landroid/view/View;)V

    .line 22
    .line 23
    .line 24
    return-void

    .line 25
    :cond_0
    invoke-virtual {p1}, Landroid/view/View;->isShown()Z

    .line 26
    .line 27
    .line 28
    iget-object p0, p0, Lprt;->a:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast p0, Lrmo;

    .line 31
    .line 32
    iget v0, p0, Lrmo;->j:I

    .line 33
    .line 34
    if-gtz v0, :cond_a

    .line 35
    .line 36
    sub-int v0, p5, p3

    .line 37
    .line 38
    sub-int v1, p4, p2

    .line 39
    .line 40
    sub-int v2, p9, p7

    .line 41
    .line 42
    sub-int v3, p8, p6

    .line 43
    .line 44
    sget-object v4, Lrme;->p:Lomh;

    .line 45
    .line 46
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v4

    .line 50
    check-cast v4, Ljava/lang/Boolean;

    .line 51
    .line 52
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 53
    .line 54
    .line 55
    move-result v4

    .line 56
    if-eqz v4, :cond_1

    .line 57
    .line 58
    if-ne p2, p6, :cond_3

    .line 59
    .line 60
    if-ne p4, p8, :cond_3

    .line 61
    .line 62
    if-ne p3, p7, :cond_3

    .line 63
    .line 64
    if-ne p5, p9, :cond_3

    .line 65
    .line 66
    iget p2, p0, Lrmo;->n:I

    .line 67
    .line 68
    if-ne v1, p2, :cond_3

    .line 69
    .line 70
    iget p2, p0, Lrmo;->o:I

    .line 71
    .line 72
    if-eq v0, p2, :cond_a

    .line 73
    .line 74
    goto :goto_0

    .line 75
    :cond_1
    if-ne p2, p6, :cond_2

    .line 76
    .line 77
    if-ne p4, p8, :cond_2

    .line 78
    .line 79
    if-ne p3, p7, :cond_2

    .line 80
    .line 81
    if-eq p5, p9, :cond_a

    .line 82
    .line 83
    :cond_2
    if-ne v1, v3, :cond_3

    .line 84
    .line 85
    if-eq v0, v2, :cond_a

    .line 86
    .line 87
    :cond_3
    :goto_0
    if-eqz v1, :cond_a

    .line 88
    .line 89
    if-eqz v0, :cond_a

    .line 90
    .line 91
    invoke-virtual {p1}, Landroid/view/View;->isAttachedToWindow()Z

    .line 92
    .line 93
    .line 94
    move-result p2

    .line 95
    if-eqz p2, :cond_a

    .line 96
    .line 97
    invoke-static {p1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    invoke-virtual {p0, p1}, Lrmo;->h(Landroid/view/View;)V

    .line 101
    .line 102
    .line 103
    goto :goto_1

    .line 104
    :cond_4
    invoke-virtual {p1}, Landroid/view/View;->isShown()Z

    .line 105
    .line 106
    .line 107
    if-ne p2, p6, :cond_5

    .line 108
    .line 109
    if-ne p4, p8, :cond_5

    .line 110
    .line 111
    if-ne p3, p7, :cond_5

    .line 112
    .line 113
    if-eq p5, p9, :cond_a

    .line 114
    .line 115
    :cond_5
    iget-object p0, p0, Lprt;->a:Ljava/lang/Object;

    .line 116
    .line 117
    invoke-virtual {p1}, Landroid/view/View;->getWidth()I

    .line 118
    .line 119
    .line 120
    invoke-virtual {p1}, Landroid/view/View;->getHeight()I

    .line 121
    .line 122
    .line 123
    check-cast p0, Lrhx;

    .line 124
    .line 125
    invoke-virtual {p0, p1}, Lrhx;->t(Landroid/view/View;)V

    .line 126
    .line 127
    .line 128
    goto :goto_1

    .line 129
    :cond_6
    iget-object p0, p0, Lprt;->a:Ljava/lang/Object;

    .line 130
    .line 131
    check-cast p0, Lpta;

    .line 132
    .line 133
    iget-object p2, p0, Lpta;->z:Landroid/view/View;

    .line 134
    .line 135
    if-ne p1, p2, :cond_a

    .line 136
    .line 137
    invoke-virtual {p0}, Lpta;->o()V

    .line 138
    .line 139
    .line 140
    iget-object p1, p0, Lpta;->H:Landroid/view/View;

    .line 141
    .line 142
    if-eqz p1, :cond_a

    .line 143
    .line 144
    iget-object p0, p0, Lpta;->I:[I

    .line 145
    .line 146
    invoke-virtual {p1, p0}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 147
    .line 148
    .line 149
    goto :goto_1

    .line 150
    :cond_7
    iget-object p0, p0, Lprt;->a:Ljava/lang/Object;

    .line 151
    .line 152
    check-cast p0, Lpop;

    .line 153
    .line 154
    iget p1, p0, Lpop;->e:I

    .line 155
    .line 156
    if-ne p1, v2, :cond_a

    .line 157
    .line 158
    iget-boolean p1, p0, Lpop;->j:Z

    .line 159
    .line 160
    const/4 p2, 0x0

    .line 161
    invoke-virtual {p0, p2, p1}, Lpop;->g(Landroid/view/inputmethod/CursorAnchorInfo;Z)V

    .line 162
    .line 163
    .line 164
    goto :goto_1

    .line 165
    :cond_8
    if-ne p2, p6, :cond_9

    .line 166
    .line 167
    if-ne p3, p7, :cond_9

    .line 168
    .line 169
    if-ne p4, p8, :cond_9

    .line 170
    .line 171
    if-eq p5, p9, :cond_a

    .line 172
    .line 173
    :cond_9
    iget-object p0, p0, Lprt;->a:Ljava/lang/Object;

    .line 174
    .line 175
    check-cast p0, Lpry;

    .line 176
    .line 177
    iget-object p2, p0, Lpry;->M:Landroid/view/View;

    .line 178
    .line 179
    if-ne p1, p2, :cond_a

    .line 180
    .line 181
    if-eqz p2, :cond_a

    .line 182
    .line 183
    iget-object p0, p0, Lpry;->ab:Ljava/lang/Runnable;

    .line 184
    .line 185
    if-eqz p0, :cond_a

    .line 186
    .line 187
    invoke-virtual {p2, p0}, Landroid/view/View;->post(Ljava/lang/Runnable;)Z

    .line 188
    .line 189
    .line 190
    :cond_a
    :goto_1
    return-void
.end method
