.class final Lrkt;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:I

.field final synthetic b:Lrku;


# direct methods
.method public constructor <init>(Lrku;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lrkt;->b:Lrku;

    .line 2
    .line 3
    const/4 p1, 0x2

    .line 4
    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladci;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Lrkt;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lrkt;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 12

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lrkt;->a:I

    .line 4
    .line 5
    const-wide/16 v2, 0x64

    .line 6
    .line 7
    const/4 v4, 0x0

    .line 8
    const-string v5, "spannedText"

    .line 9
    .line 10
    const/4 v6, 0x4

    .line 11
    const/4 v7, 0x3

    .line 12
    const/4 v8, 0x2

    .line 13
    const/4 v9, 0x1

    .line 14
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    if-eq v1, v9, :cond_2

    .line 20
    .line 21
    if-eq v1, v8, :cond_3

    .line 22
    .line 23
    if-eq v1, v7, :cond_4

    .line 24
    .line 25
    if-eq v1, v6, :cond_5

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    iget-object p1, p0, Lrkt;->b:Lrku;

    .line 29
    .line 30
    iget-object v1, p1, Lrkr;->a:Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

    .line 31
    .line 32
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->b()V

    .line 33
    .line 34
    .line 35
    iget-object v1, p1, Lrkr;->b:Landroid/widget/EditText;

    .line 36
    .line 37
    const/4 v10, 0x0

    .line 38
    invoke-virtual {p1, v1, v10}, Lrkr;->h(Landroid/widget/TextView;Z)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v1, v10}, Landroid/widget/EditText;->setCursorVisible(Z)V

    .line 42
    .line 43
    .line 44
    iget-object p1, p1, Lrku;->g:Landroid/text/Spanned;

    .line 45
    .line 46
    if-nez p1, :cond_1

    .line 47
    .line 48
    invoke-static {v5}, Lacyo;->j(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    move-object p1, v4

    .line 52
    :cond_1
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    invoke-virtual {v1, p1}, Landroid/widget/EditText;->setText(Ljava/lang/CharSequence;)V

    .line 57
    .line 58
    .line 59
    iput v9, p0, Lrkt;->a:I

    .line 60
    .line 61
    const-wide/16 v10, 0xc8

    .line 62
    .line 63
    invoke-static {v10, v11, p0}, Lacyo;->aT(JLacvx;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    if-eq p1, v0, :cond_7

    .line 68
    .line 69
    :cond_2
    iget-object p1, p0, Lrkt;->b:Lrku;

    .line 70
    .line 71
    invoke-virtual {p1}, Lrkr;->e()Landroid/view/inputmethod/InputConnection;

    .line 72
    .line 73
    .line 74
    move-result-object v1

    .line 75
    new-instance v10, Lrks;

    .line 76
    .line 77
    invoke-direct {v10, p1, v1}, Lrks;-><init>(Lrku;Landroid/view/inputmethod/InputConnection;)V

    .line 78
    .line 79
    .line 80
    iput v8, p0, Lrkt;->a:I

    .line 81
    .line 82
    iget-object p1, p1, Lrkr;->a:Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

    .line 83
    .line 84
    invoke-virtual {p1, v10, p0}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->a(Loxg;Lacvx;)Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    if-eq p1, v0, :cond_7

    .line 89
    .line 90
    :cond_3
    iput v7, p0, Lrkt;->a:I

    .line 91
    .line 92
    invoke-static {v2, v3, p0}, Lacyo;->aT(JLacvx;)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object p1

    .line 96
    if-eq p1, v0, :cond_7

    .line 97
    .line 98
    :cond_4
    iget-object p1, p0, Lrkt;->b:Lrku;

    .line 99
    .line 100
    iget-object p1, p1, Lrkr;->a:Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

    .line 101
    .line 102
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->b()V

    .line 103
    .line 104
    .line 105
    iput v6, p0, Lrkt;->a:I

    .line 106
    .line 107
    invoke-static {v2, v3, p0}, Lacyo;->aT(JLacvx;)Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object p1

    .line 111
    if-eq p1, v0, :cond_7

    .line 112
    .line 113
    :cond_5
    iget-object p1, p0, Lrkt;->b:Lrku;

    .line 114
    .line 115
    iget-object v1, p1, Lrkr;->b:Landroid/widget/EditText;

    .line 116
    .line 117
    invoke-virtual {v1}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    .line 118
    .line 119
    .line 120
    move-result-object v1

    .line 121
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 122
    .line 123
    .line 124
    iget v2, p1, Lrku;->h:I

    .line 125
    .line 126
    iget p1, p1, Lrku;->i:I

    .line 127
    .line 128
    invoke-interface {v1, v2, p1}, Landroid/text/Editable;->delete(II)Landroid/text/Editable;

    .line 129
    .line 130
    .line 131
    const/4 p1, 0x5

    .line 132
    iput p1, p0, Lrkt;->a:I

    .line 133
    .line 134
    const-wide/16 v1, 0x7d0

    .line 135
    .line 136
    invoke-static {v1, v2, p0}, Lacyo;->aT(JLacvx;)Ljava/lang/Object;

    .line 137
    .line 138
    .line 139
    move-result-object p1

    .line 140
    if-eq p1, v0, :cond_7

    .line 141
    .line 142
    :goto_0
    iget-object p0, p0, Lrkt;->b:Lrku;

    .line 143
    .line 144
    iget-object p1, p0, Lrku;->g:Landroid/text/Spanned;

    .line 145
    .line 146
    if-nez p1, :cond_6

    .line 147
    .line 148
    invoke-static {v5}, Lacyo;->j(Ljava/lang/String;)V

    .line 149
    .line 150
    .line 151
    goto :goto_1

    .line 152
    :cond_6
    move-object v4, p1

    .line 153
    :goto_1
    iget-object p1, p0, Lrkr;->b:Landroid/widget/EditText;

    .line 154
    .line 155
    invoke-virtual {v4}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 156
    .line 157
    .line 158
    move-result-object v0

    .line 159
    invoke-virtual {p1, v0}, Landroid/widget/EditText;->setText(Ljava/lang/CharSequence;)V

    .line 160
    .line 161
    .line 162
    invoke-static {p1}, Lkwf;->R(Landroid/widget/EditText;)V

    .line 163
    .line 164
    .line 165
    invoke-virtual {p1, v9}, Landroid/widget/EditText;->setCursorVisible(Z)V

    .line 166
    .line 167
    .line 168
    invoke-virtual {p0, p1, v9}, Lrkr;->h(Landroid/widget/TextView;Z)V

    .line 169
    .line 170
    .line 171
    sget-object v0, Lactx;->a:Lactx;

    .line 172
    .line 173
    :cond_7
    return-object v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 0

    .line 1
    new-instance p1, Lrkt;

    .line 2
    .line 3
    iget-object p0, p0, Lrkt;->b:Lrku;

    .line 4
    .line 5
    invoke-direct {p1, p0, p2}, Lrkt;-><init>(Lrku;Lacvx;)V

    .line 6
    .line 7
    .line 8
    return-object p1
.end method
