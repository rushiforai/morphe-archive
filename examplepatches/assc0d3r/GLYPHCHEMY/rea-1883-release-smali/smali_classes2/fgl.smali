.class final Lfgl;
.super Lbnb;
.source "PG"


# instance fields
.field final synthetic a:Lfgp;


# direct methods
.method public constructor <init>(Lfgp;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfgl;->a:Lfgp;

    .line 5
    .line 6
    invoke-direct {p0}, Lbnb;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final c(Landroid/view/View;Lbqr;)V
    .locals 6

    .line 1
    invoke-super {p0, p1, p2}, Lbnb;->c(Landroid/view/View;Lbqr;)V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lbqq;

    .line 5
    .line 6
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    const v1, 0x7f140d1e

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    const/4 v4, 0x0

    .line 18
    const/4 v5, 0x0

    .line 19
    const/4 v1, 0x0

    .line 20
    const v2, 0x7f0b0097

    .line 21
    .line 22
    .line 23
    invoke-direct/range {v0 .. v5}, Lbqq;-><init>(Ljava/lang/Object;ILjava/lang/CharSequence;Lbrc;Ljava/lang/Class;)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {p2, v0}, Lbqr;->h(Lbqq;)V

    .line 27
    .line 28
    .line 29
    new-instance v0, Lbqq;

    .line 30
    .line 31
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    const v1, 0x7f140d1f

    .line 36
    .line 37
    .line 38
    invoke-virtual {p0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v3

    .line 42
    const/4 v1, 0x0

    .line 43
    const v2, 0x7f0b0098

    .line 44
    .line 45
    .line 46
    invoke-direct/range {v0 .. v5}, Lbqq;-><init>(Ljava/lang/Object;ILjava/lang/CharSequence;Lbrc;Ljava/lang/Class;)V

    .line 47
    .line 48
    .line 49
    invoke-virtual {p2, v0}, Lbqr;->h(Lbqq;)V

    .line 50
    .line 51
    .line 52
    const/4 p0, 0x1

    .line 53
    invoke-static {}, Lmtq;->v()Z

    .line 54
    .line 55
    .line 56
    move-result v0

    .line 57
    if-eq p0, v0, :cond_0

    .line 58
    .line 59
    const p0, 0x7f140d1d

    .line 60
    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_0
    const p0, 0x7f140d20

    .line 64
    .line 65
    .line 66
    :goto_0
    new-instance v0, Lbqq;

    .line 67
    .line 68
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 69
    .line 70
    .line 71
    move-result-object p1

    .line 72
    invoke-virtual {p1, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 73
    .line 74
    .line 75
    move-result-object v3

    .line 76
    const/4 v4, 0x0

    .line 77
    const/4 v5, 0x0

    .line 78
    const/4 v1, 0x0

    .line 79
    const v2, 0x7f0b0099

    .line 80
    .line 81
    .line 82
    invoke-direct/range {v0 .. v5}, Lbqq;-><init>(Ljava/lang/Object;ILjava/lang/CharSequence;Lbrc;Ljava/lang/Class;)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {p2, v0}, Lbqr;->h(Lbqq;)V

    .line 86
    .line 87
    .line 88
    return-void
.end method

.method public final i(Landroid/view/View;ILandroid/os/Bundle;)Z
    .locals 11

    .line 1
    const v0, 0x7f0b0097

    .line 2
    .line 3
    .line 4
    const/4 v1, 0x1

    .line 5
    if-ne p2, v0, :cond_3

    .line 6
    .line 7
    iget-object p0, p0, Lfgl;->a:Lfgp;

    .line 8
    .line 9
    iget-boolean p1, p0, Lfgp;->T:Z

    .line 10
    .line 11
    if-nez p1, :cond_7

    .line 12
    .line 13
    iget-object p1, p0, Lfgp;->e:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 14
    .line 15
    if-eqz p1, :cond_7

    .line 16
    .line 17
    invoke-static {}, Ltsh;->w()I

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    invoke-static {}, Ltsh;->u()I

    .line 22
    .line 23
    .line 24
    move-result p2

    .line 25
    invoke-virtual {p0}, Lfgp;->b()I

    .line 26
    .line 27
    .line 28
    move-result p3

    .line 29
    invoke-virtual {p0}, Lfgp;->a()I

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    iget v2, p0, Lfgp;->y:I

    .line 34
    .line 35
    sub-int v3, p1, p3

    .line 36
    .line 37
    sub-int/2addr v3, v2

    .line 38
    invoke-static {v2, v3}, Ljava/lang/Math;->max(II)I

    .line 39
    .line 40
    .line 41
    move-result v3

    .line 42
    iget v4, p0, Lfgp;->y:I

    .line 43
    .line 44
    sub-int v5, p2, v0

    .line 45
    .line 46
    sub-int/2addr v5, v4

    .line 47
    invoke-static {v4, v5}, Ljava/lang/Math;->max(II)I

    .line 48
    .line 49
    .line 50
    move-result v5

    .line 51
    iget v6, p0, Lfgp;->r:I

    .line 52
    .line 53
    div-int/lit8 p3, p3, 0x2

    .line 54
    .line 55
    add-int/2addr v6, p3

    .line 56
    iget p3, p0, Lfgp;->s:I

    .line 57
    .line 58
    div-int/lit8 v0, v0, 0x2

    .line 59
    .line 60
    add-int/2addr p3, v0

    .line 61
    iget v0, p0, Lfgp;->y:I

    .line 62
    .line 63
    shl-int/2addr v0, v1

    .line 64
    sub-int v7, v5, v4

    .line 65
    .line 66
    div-int/lit8 p1, p1, 0x2

    .line 67
    .line 68
    div-int/lit8 v7, v7, 0x4

    .line 69
    .line 70
    invoke-static {v0, v7}, Ljava/lang/Math;->max(II)I

    .line 71
    .line 72
    .line 73
    move-result v0

    .line 74
    if-le v6, p1, :cond_1

    .line 75
    .line 76
    iget p1, p0, Lfgp;->s:I

    .line 77
    .line 78
    sub-int p2, v5, v0

    .line 79
    .line 80
    if-lt p1, p2, :cond_0

    .line 81
    .line 82
    move v7, v2

    .line 83
    goto :goto_0

    .line 84
    :cond_0
    move v7, v3

    .line 85
    :goto_0
    move v9, v5

    .line 86
    goto :goto_2

    .line 87
    :cond_1
    div-int/lit8 p2, p2, 0x2

    .line 88
    .line 89
    if-le p3, p2, :cond_2

    .line 90
    .line 91
    move v7, v2

    .line 92
    goto :goto_1

    .line 93
    :cond_2
    move v7, v3

    .line 94
    :goto_1
    move v9, v4

    .line 95
    :goto_2
    const/4 p1, -0x1

    .line 96
    iput p1, p0, Lfgp;->W:I

    .line 97
    .line 98
    iget-object v2, p0, Lfgp;->D:Lfeg;

    .line 99
    .line 100
    iget v3, p0, Lfgp;->r:I

    .line 101
    .line 102
    iget v4, p0, Lfgp;->s:I

    .line 103
    .line 104
    const/4 v5, 0x0

    .line 105
    const/4 v6, 0x0

    .line 106
    move v8, v7

    .line 107
    move v10, v9

    .line 108
    invoke-virtual/range {v2 .. v10}, Lfeg;->b(IIFFIIII)V

    .line 109
    .line 110
    .line 111
    goto :goto_3

    .line 112
    :cond_3
    const v0, 0x7f0b0098

    .line 113
    .line 114
    .line 115
    if-ne p2, v0, :cond_4

    .line 116
    .line 117
    iget-object p0, p0, Lfgl;->a:Lfgp;

    .line 118
    .line 119
    invoke-virtual {p0}, Lfgp;->s()V

    .line 120
    .line 121
    .line 122
    goto :goto_3

    .line 123
    :cond_4
    const v0, 0x7f0b0099

    .line 124
    .line 125
    .line 126
    if-ne p2, v0, :cond_6

    .line 127
    .line 128
    invoke-static {}, Lmtq;->v()Z

    .line 129
    .line 130
    .line 131
    move-result p0

    .line 132
    if-eqz p0, :cond_5

    .line 133
    .line 134
    invoke-static {}, Lmtq;->h()V

    .line 135
    .line 136
    .line 137
    goto :goto_3

    .line 138
    :cond_5
    invoke-static {}, Lmtq;->n()V

    .line 139
    .line 140
    .line 141
    goto :goto_3

    .line 142
    :cond_6
    invoke-super {p0, p1, p2, p3}, Lbnb;->i(Landroid/view/View;ILandroid/os/Bundle;)Z

    .line 143
    .line 144
    .line 145
    move-result v1

    .line 146
    :cond_7
    :goto_3
    return v1
.end method
