.class public final Lkoe;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lkno;


# static fields
.field public static final a:[I

.field private static final h:[I


# instance fields
.field public final b:Lkoi;

.field public final c:Lknp;

.field public final d:Lknt;

.field public e:Z

.field public f:Lpvy;

.field public final g:Lnok;

.field private final i:Lkns;

.field private j:Landroid/content/Context;

.field private k:Z

.field private l:Lpvv;

.field private m:Lpmi;

.field private n:Lpvw;

.field private final o:Loki;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const/4 v0, 0x7

    .line 2
    new-array v0, v0, [I

    .line 3
    .line 4
    fill-array-data v0, :array_0

    .line 5
    .line 6
    .line 7
    sput-object v0, Lkoe;->h:[I

    .line 8
    .line 9
    const v0, 0x7f0b008f

    .line 10
    .line 11
    .line 12
    const v1, 0x7f0b14cf

    .line 13
    .line 14
    .line 15
    const v2, 0x7f0b04fe

    .line 16
    .line 17
    .line 18
    const v3, 0x7f0b14d2

    .line 19
    .line 20
    .line 21
    filled-new-array {v0, v1, v2, v3}, [I

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    sput-object v0, Lkoe;->a:[I

    .line 26
    .line 27
    return-void

    .line 28
    nop

    .line 29
    :array_0
    .array-data 4
        0x7f0b008f
        0x7f0b14cf
        0x7f0b0791
        0x7f0b04fe
        0x7f0b14d2
        0x7f0b057c
        0x7f0b2a43
    .end array-data
.end method

.method public constructor <init>(Landroid/content/Context;Loki;Lkpa;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lpvy;->a:Lpvy;

    .line 5
    .line 6
    iput-object v0, p0, Lkoe;->f:Lpvy;

    .line 7
    .line 8
    iput-object p2, p0, Lkoe;->o:Loki;

    .line 9
    .line 10
    new-instance v0, Lkns;

    .line 11
    .line 12
    invoke-direct {v0}, Lkns;-><init>()V

    .line 13
    .line 14
    .line 15
    iput-object v0, p0, Lkoe;->i:Lkns;

    .line 16
    .line 17
    new-instance v0, Lknt;

    .line 18
    .line 19
    invoke-virtual {p2}, Loki;->A()Lpvz;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    sget-object v2, Lqgi;->a:Lqgi;

    .line 24
    .line 25
    invoke-direct {v0, v1, v2, p3}, Lknt;-><init>(Lpvz;Lqgi;Lkpa;)V

    .line 26
    .line 27
    .line 28
    iput-object v0, p0, Lkoe;->d:Lknt;

    .line 29
    .line 30
    new-instance p3, Lknp;

    .line 31
    .line 32
    const v0, 0x7f1404c4

    .line 33
    .line 34
    .line 35
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    invoke-direct {p3, v0}, Lknp;-><init>(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    iput-object p3, p0, Lkoe;->c:Lknp;

    .line 43
    .line 44
    new-instance p3, Lnok;

    .line 45
    .line 46
    invoke-direct {p3}, Lnok;-><init>()V

    .line 47
    .line 48
    .line 49
    iput-object p3, p0, Lkoe;->g:Lnok;

    .line 50
    .line 51
    new-instance p3, Lkoi;

    .line 52
    .line 53
    invoke-direct {p3, p1, p2}, Lkoi;-><init>(Landroid/content/Context;Loki;)V

    .line 54
    .line 55
    .line 56
    iput-object p3, p0, Lkoe;->b:Lkoi;

    .line 57
    .line 58
    return-void
.end method

.method public static y(Z)I
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    const p0, 0x7f0e006c

    .line 4
    .line 5
    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const p0, 0x7f0e05b6

    .line 8
    .line 9
    .line 10
    :goto_0
    return p0
.end method


# virtual methods
.method public final A(Z)V
    .locals 6

    .line 1
    iget-object v0, p0, Lkoe;->j:Landroid/content/Context;

    .line 2
    .line 3
    if-eqz v0, :cond_5

    .line 4
    .line 5
    iget-object p0, p0, Lkoe;->g:Lnok;

    .line 6
    .line 7
    sget-object v1, Lsms;->a:Lomd;

    .line 8
    .line 9
    invoke-virtual {v1, v0}, Lomd;->d(Landroid/content/Context;)Lomh;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    check-cast v1, Ljava/lang/Boolean;

    .line 18
    .line 19
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    if-eqz v1, :cond_4

    .line 24
    .line 25
    invoke-static {}, Lpmj;->d()Landroid/view/inputmethod/EditorInfo;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    if-nez v1, :cond_4

    .line 30
    .line 31
    iget-object v1, p0, Lnok;->c:Ljava/lang/Object;

    .line 32
    .line 33
    if-nez v1, :cond_1

    .line 34
    .line 35
    invoke-static {v0}, Lrrg;->u(Landroid/content/Context;)Z

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    const v2, 0x7f04031d

    .line 40
    .line 41
    .line 42
    invoke-static {v0, v2}, Lslw;->k(Landroid/content/Context;I)I

    .line 43
    .line 44
    .line 45
    move-result v2

    .line 46
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 47
    .line 48
    .line 49
    move-result-object v3

    .line 50
    const-string v4, "collapse_keyboard"

    .line 51
    .line 52
    invoke-virtual {v3, v4}, Lmuy;->l(Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    const v4, 0x7f0e056e

    .line 56
    .line 57
    .line 58
    if-ne v2, v4, :cond_0

    .line 59
    .line 60
    const v2, 0x7f1416bc

    .line 61
    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_0
    const v4, 0x7f141699

    .line 65
    .line 66
    .line 67
    move v5, v4

    .line 68
    move v4, v2

    .line 69
    move v2, v5

    .line 70
    :goto_0
    invoke-virtual {v3, v2}, Lmuy;->h(I)V

    .line 71
    .line 72
    .line 73
    const-string v2, "layout"

    .line 74
    .line 75
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 76
    .line 77
    .line 78
    move-result-object v4

    .line 79
    invoke-virtual {v3, v2, v4}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    new-instance v2, Lfjf;

    .line 83
    .line 84
    const/4 v4, 0x6

    .line 85
    invoke-direct {v2, p0, v1, v0, v4}, Lfjf;-><init>(Ljava/lang/Object;ZLjava/lang/Object;I)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {v3, v2}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 89
    .line 90
    .line 91
    new-instance v2, Lknl;

    .line 92
    .line 93
    invoke-direct {v2, p0, v0, v1}, Lknl;-><init>(Lnok;Landroid/content/Context;Z)V

    .line 94
    .line 95
    .line 96
    iput-object v2, v3, Lmuy;->i:Lmvc;

    .line 97
    .line 98
    new-instance v2, Lknm;

    .line 99
    .line 100
    invoke-direct {v2, p0, v1}, Lknm;-><init>(Lnok;Z)V

    .line 101
    .line 102
    .line 103
    iput-object v2, v3, Lmuy;->j:Lmuz;

    .line 104
    .line 105
    invoke-virtual {v3}, Lmuy;->a()Lmvd;

    .line 106
    .line 107
    .line 108
    move-result-object v1

    .line 109
    iput-object v1, p0, Lnok;->c:Ljava/lang/Object;

    .line 110
    .line 111
    :cond_1
    iget-object p0, p0, Lnok;->c:Ljava/lang/Object;

    .line 112
    .line 113
    if-eqz p0, :cond_2

    .line 114
    .line 115
    const v1, 0x7f0b04fd

    .line 116
    .line 117
    .line 118
    check-cast p0, Lmvd;

    .line 119
    .line 120
    invoke-static {v1, p0}, Lmvp;->a(ILmvd;)V

    .line 121
    .line 122
    .line 123
    :cond_2
    invoke-static {}, Lpmj;->a()Landroid/view/inputmethod/EditorInfo;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    if-nez p1, :cond_5

    .line 128
    .line 129
    sget-object p1, Lsms;->d:Lomh;

    .line 130
    .line 131
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object p1

    .line 135
    check-cast p1, Ljava/lang/Boolean;

    .line 136
    .line 137
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 138
    .line 139
    .line 140
    move-result p1

    .line 141
    if-eqz p1, :cond_5

    .line 142
    .line 143
    invoke-static {p0}, Lodi;->v(Landroid/view/inputmethod/EditorInfo;)Z

    .line 144
    .line 145
    .line 146
    move-result p1

    .line 147
    if-nez p1, :cond_5

    .line 148
    .line 149
    invoke-static {p0}, Lodi;->A(Landroid/view/inputmethod/EditorInfo;)Z

    .line 150
    .line 151
    .line 152
    move-result p0

    .line 153
    if-nez p0, :cond_5

    .line 154
    .line 155
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 156
    .line 157
    .line 158
    move-result-object p0

    .line 159
    const p1, 0x7f1409a0

    .line 160
    .line 161
    .line 162
    const/4 v1, 0x0

    .line 163
    invoke-virtual {p0, p1, v1}, Lcgm;->x(IZ)Z

    .line 164
    .line 165
    .line 166
    move-result p0

    .line 167
    if-eqz p0, :cond_3

    .line 168
    .line 169
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 170
    .line 171
    .line 172
    move-result-object p0

    .line 173
    const p1, 0x7f140aaf

    .line 174
    .line 175
    .line 176
    invoke-virtual {p0, p1, v1}, Lcgm;->l(II)I

    .line 177
    .line 178
    .line 179
    move-result p0

    .line 180
    if-gtz p0, :cond_5

    .line 181
    .line 182
    :cond_3
    invoke-static {}, Lmtq;->p()V

    .line 183
    .line 184
    .line 185
    goto :goto_1

    .line 186
    :cond_4
    invoke-virtual {p0}, Lnok;->b()V

    .line 187
    .line 188
    .line 189
    :cond_5
    :goto_1
    return-void
.end method

.method public final a(ZZ)V
    .locals 7

    .line 1
    iget-object p2, p0, Lkoe;->l:Lpvv;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p2, :cond_0

    .line 5
    .line 6
    iget-object p2, p0, Lkoe;->o:Loki;

    .line 7
    .line 8
    invoke-virtual {p2}, Loki;->A()Lpvz;

    .line 9
    .line 10
    .line 11
    move-result-object p2

    .line 12
    sget-object v1, Lqgi;->a:Lqgi;

    .line 13
    .line 14
    check-cast p2, Lpwo;

    .line 15
    .line 16
    const v2, 0x7f0b2a43

    .line 17
    .line 18
    .line 19
    invoke-virtual {p2, v0, v1, v2}, Lpwo;->A(Lqge;Lqgi;I)V

    .line 20
    .line 21
    .line 22
    iput-object v0, p0, Lkoe;->l:Lpvv;

    .line 23
    .line 24
    :cond_0
    iget-object p2, p0, Lkoe;->m:Lpmi;

    .line 25
    .line 26
    if-eqz p2, :cond_1

    .line 27
    .line 28
    invoke-virtual {p2}, Lpmi;->g()V

    .line 29
    .line 30
    .line 31
    iput-object v0, p0, Lkoe;->m:Lpmi;

    .line 32
    .line 33
    :cond_1
    iget-object p2, p0, Lkoe;->n:Lpvw;

    .line 34
    .line 35
    const/4 v1, 0x0

    .line 36
    if-eqz p2, :cond_3

    .line 37
    .line 38
    sget-object v2, Lkoe;->h:[I

    .line 39
    .line 40
    move v3, v1

    .line 41
    :goto_0
    const/4 v4, 0x7

    .line 42
    if-ge v3, v4, :cond_2

    .line 43
    .line 44
    aget v4, v2, v3

    .line 45
    .line 46
    iget-object v5, p0, Lkoe;->o:Loki;

    .line 47
    .line 48
    invoke-virtual {v5}, Loki;->A()Lpvz;

    .line 49
    .line 50
    .line 51
    move-result-object v5

    .line 52
    sget-object v6, Lqgi;->a:Lqgi;

    .line 53
    .line 54
    check-cast v5, Lpwo;

    .line 55
    .line 56
    invoke-virtual {v5, v0, v6, v4, p2}, Lpwo;->D(Lqge;Lqgi;ILpvw;)V

    .line 57
    .line 58
    .line 59
    add-int/lit8 v3, v3, 0x1

    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_2
    iput-object v0, p0, Lkoe;->n:Lpvw;

    .line 63
    .line 64
    :cond_3
    const p2, 0x7f0b04f8

    .line 65
    .line 66
    .line 67
    const-string v2, "exit_dictation_mode"

    .line 68
    .line 69
    invoke-static {p2, v2}, Lmvr;->a(ILjava/lang/String;)V

    .line 70
    .line 71
    .line 72
    iget-object p2, p0, Lkoe;->g:Lnok;

    .line 73
    .line 74
    invoke-virtual {p2}, Lnok;->b()V

    .line 75
    .line 76
    .line 77
    iget-object p2, p0, Lkoe;->c:Lknp;

    .line 78
    .line 79
    const v2, 0x7f0b0502

    .line 80
    .line 81
    .line 82
    invoke-virtual {p2, v2}, Lknp;->b(I)V

    .line 83
    .line 84
    .line 85
    iget-object v2, p0, Lkoe;->i:Lkns;

    .line 86
    .line 87
    const v3, 0x7f0b04ff

    .line 88
    .line 89
    .line 90
    invoke-virtual {v2, v3, p1}, Lkns;->a(IZ)V

    .line 91
    .line 92
    .line 93
    iget-object p1, p0, Lkoe;->f:Lpvy;

    .line 94
    .line 95
    sget-object v2, Lpvy;->c:Lpvy;

    .line 96
    .line 97
    if-ne p1, v2, :cond_4

    .line 98
    .line 99
    iget-object p1, p0, Lkoe;->d:Lknt;

    .line 100
    .line 101
    sget-object v2, Lpvy;->b:Lpvy;

    .line 102
    .line 103
    invoke-virtual {p1, v2}, Lknt;->e(Lpvy;)V

    .line 104
    .line 105
    .line 106
    :cond_4
    iget-object p1, p0, Lkoe;->d:Lknt;

    .line 107
    .line 108
    invoke-virtual {p1, v1}, Lknt;->g(I)V

    .line 109
    .line 110
    .line 111
    const/4 v2, 0x1

    .line 112
    invoke-virtual {p1, v2}, Lknt;->a(Z)V

    .line 113
    .line 114
    .line 115
    sget-object p1, Lpvy;->a:Lpvy;

    .line 116
    .line 117
    iput-object p1, p0, Lkoe;->f:Lpvy;

    .line 118
    .line 119
    iput-boolean v1, p0, Lkoe;->k:Z

    .line 120
    .line 121
    invoke-virtual {p2, v0, v0}, Lknp;->c(Ljava/lang/Runnable;Ljava/lang/Runnable;)V

    .line 122
    .line 123
    .line 124
    return-void
.end method

.method public final b(Ljava/lang/Runnable;Ljava/lang/Runnable;Z)V
    .locals 1

    .line 1
    iget-object v0, p0, Lkoe;->c:Lknp;

    .line 2
    .line 3
    invoke-virtual {v0, p1, p2}, Lknp;->c(Ljava/lang/Runnable;Ljava/lang/Runnable;)V

    .line 4
    .line 5
    .line 6
    if-eqz p1, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0, p3}, Lkoe;->z(Z)V

    .line 9
    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-virtual {p0, p3}, Lkoe;->A(Z)V

    .line 13
    .line 14
    .line 15
    :goto_0
    return-void
.end method

.method public final c()V
    .locals 0

    .line 1
    iget-object p0, p0, Lkoe;->i:Lkns;

    .line 2
    .line 3
    invoke-virtual {p0}, Lkns;->c()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final d()V
    .locals 0

    .line 1
    iget-object p0, p0, Lkoe;->d:Lknt;

    .line 2
    .line 3
    invoke-virtual {p0}, Lknt;->c()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final e(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lkoe;->j:Landroid/content/Context;

    .line 2
    .line 3
    iget-object p0, p0, Lkoe;->d:Lknt;

    .line 4
    .line 5
    invoke-virtual {p0, p2}, Lknt;->h(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final f(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lkoe;->d:Lknt;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lknt;->j(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)Z

    .line 4
    .line 5
    .line 6
    move-result p1

    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    const/4 p1, 0x0

    .line 10
    iput-object p1, p0, Lkoe;->j:Landroid/content/Context;

    .line 11
    .line 12
    invoke-virtual {v0, p1}, Lknt;->h(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method public final synthetic g(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final h(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lkoe;->d:Lknt;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lknt;->j(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)Z

    .line 4
    .line 5
    .line 6
    move-result p1

    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    const/4 p1, 0x0

    .line 10
    invoke-virtual {p0, p1}, Lknt;->a(Z)V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method public final synthetic i(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic j()V
    .locals 0

    .line 1
    return-void
.end method

.method public final k(Z)V
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Lkoe;->b:Lkoi;

    .line 4
    .line 5
    invoke-virtual {p0}, Lkoi;->f()V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    invoke-static {}, Lipw;->a()Lipu;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    iget-object p1, p1, Lipu;->b:Lips;

    .line 14
    .line 15
    sget-object v0, Lips;->i:Lips;

    .line 16
    .line 17
    if-ne p1, v0, :cond_1

    .line 18
    .line 19
    iget-boolean p1, p0, Lkoe;->e:Z

    .line 20
    .line 21
    if-nez p1, :cond_1

    .line 22
    .line 23
    iget-object p0, p0, Lkoe;->b:Lkoi;

    .line 24
    .line 25
    invoke-virtual {p0}, Lkoi;->g()V

    .line 26
    .line 27
    .line 28
    :cond_1
    :goto_0
    return-void
.end method

.method public final l(ZLjava/lang/String;Z)V
    .locals 6

    .line 1
    iget-object v1, p0, Lkoe;->j:Landroid/content/Context;

    .line 2
    .line 3
    if-eqz v1, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lkoe;->i:Lkns;

    .line 6
    .line 7
    iget-object p0, p0, Lkoe;->o:Loki;

    .line 8
    .line 9
    invoke-virtual {p0}, Loki;->E()Lqxf;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    move v3, p1

    .line 14
    move-object v4, p2

    .line 15
    move v5, p3

    .line 16
    invoke-virtual/range {v0 .. v5}, Lkns;->d(Landroid/content/Context;Lqxf;ZLjava/lang/String;Z)V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method public final m(Ljava/lang/String;Lpvy;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lkoe;->d:Lknt;

    .line 2
    .line 3
    invoke-virtual {v0, p1, p2}, Lknt;->d(Ljava/lang/String;Lpvy;)V

    .line 4
    .line 5
    .line 6
    iput-object p2, p0, Lkoe;->f:Lpvy;

    .line 7
    .line 8
    return-void
.end method

.method public final n(Lwyx;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lkoe;->j:Landroid/content/Context;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lkoe;->d:Lknt;

    .line 6
    .line 7
    invoke-virtual {p0, v0, p1}, Lknt;->f(Landroid/content/Context;Lwyx;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final o(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lkoe;->i:Lkns;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lkns;->e(Z)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final p(Z)V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lkoe;->k:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object p0, p0, Lkoe;->c:Lknp;

    .line 6
    .line 7
    new-instance v0, Lkob;

    .line 8
    .line 9
    invoke-direct {v0, p1}, Lkob;-><init>(Z)V

    .line 10
    .line 11
    .line 12
    const/4 v1, 0x1

    .line 13
    if-ne v1, p1, :cond_0

    .line 14
    .line 15
    const/4 v1, 0x2

    .line 16
    :cond_0
    const p1, 0x7f0b0502

    .line 17
    .line 18
    .line 19
    invoke-virtual {p0, p1, v0, v1}, Lknp;->d(ILjava/util/function/BiFunction;I)V

    .line 20
    .line 21
    .line 22
    :cond_1
    return-void
.end method

.method public final q(Z)V
    .locals 0

    .line 1
    const/16 p0, 0x20

    .line 2
    .line 3
    invoke-static {p0, p1}, Lsmq;->a(IZ)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final r(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lkoe;->i:Lkns;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lkns;->f(Z)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final s(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Lkoe;->i:Lkns;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lkns;->g(I)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final t(Ljava/lang/String;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lkoe;->d:Lknt;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lknt;->i(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final u()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lkoe;->k:Z

    .line 2
    .line 3
    return p0
.end method

.method public final v()V
    .locals 0

    .line 1
    iget-object p0, p0, Lkoe;->d:Lknt;

    .line 2
    .line 3
    invoke-virtual {p0}, Lknt;->k()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final w()V
    .locals 1

    .line 1
    iget-object p0, p0, Lkoe;->d:Lknt;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-virtual {p0, v0}, Lknt;->b(Z)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final x(Landroid/content/Context;IZ)V
    .locals 5

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lkoe;->k:Z

    .line 3
    .line 4
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    const-string v2, "exit_dictation_mode"

    .line 9
    .line 10
    invoke-virtual {v1, v2}, Lmuy;->l(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    sget-object v2, Lqna;->a:Lqpc;

    .line 14
    .line 15
    invoke-static {v2}, Lqpg;->f(Lqpc;)Z

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    if-eq v0, v2, :cond_0

    .line 20
    .line 21
    const v0, 0x7f0806aa

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    const v0, 0x7f0806b8

    .line 26
    .line 27
    .line 28
    :goto_0
    invoke-virtual {v1, v0}, Lmuy;->i(I)V

    .line 29
    .line 30
    .line 31
    const v0, 0x7f141695

    .line 32
    .line 33
    .line 34
    invoke-virtual {v1, v0}, Lmuy;->h(I)V

    .line 35
    .line 36
    .line 37
    const v0, 0x7f0e06ff

    .line 38
    .line 39
    .line 40
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    const-string v2, "layout"

    .line 45
    .line 46
    invoke-virtual {v1, v2, v0}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    new-instance v0, Lqey;

    .line 50
    .line 51
    const/16 v2, -0x2752

    .line 52
    .line 53
    const v3, 0x7fffffff

    .line 54
    .line 55
    .line 56
    const/4 v4, 0x0

    .line 57
    invoke-direct {v0, v2, v4, v4, v3}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {v1, v0}, Lmuy;->o(Lqey;)V

    .line 61
    .line 62
    .line 63
    const v0, 0x7f0b04f8

    .line 64
    .line 65
    .line 66
    invoke-virtual {v1}, Lmuy;->a()Lmvd;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    invoke-static {v0, v1}, Lmvp;->a(ILmvd;)V

    .line 71
    .line 72
    .line 73
    iget-object v0, p0, Lkoe;->i:Lkns;

    .line 74
    .line 75
    iput-boolean p3, v0, Lkns;->b:Z

    .line 76
    .line 77
    const p3, 0x7f0b04ff

    .line 78
    .line 79
    .line 80
    const v1, 0x7f140daf

    .line 81
    .line 82
    .line 83
    invoke-virtual {v0, p1, p2, p3, v1}, Lkns;->i(Landroid/content/Context;III)V

    .line 84
    .line 85
    .line 86
    iget-object p1, p0, Lkoe;->d:Lknt;

    .line 87
    .line 88
    const/4 p2, 0x4

    .line 89
    invoke-virtual {p1, p2}, Lknt;->g(I)V

    .line 90
    .line 91
    .line 92
    iget-object p1, p0, Lkoe;->l:Lpvv;

    .line 93
    .line 94
    if-nez p1, :cond_1

    .line 95
    .line 96
    new-instance p1, Lkoc;

    .line 97
    .line 98
    const/4 p2, 0x0

    .line 99
    invoke-direct {p1, p0, p2}, Lkoc;-><init>(Lkoe;I)V

    .line 100
    .line 101
    .line 102
    iput-object p1, p0, Lkoe;->l:Lpvv;

    .line 103
    .line 104
    iget-object p2, p0, Lkoe;->o:Loki;

    .line 105
    .line 106
    invoke-virtual {p2}, Loki;->A()Lpvz;

    .line 107
    .line 108
    .line 109
    move-result-object p2

    .line 110
    sget-object p3, Lqgi;->a:Lqgi;

    .line 111
    .line 112
    check-cast p2, Lpwo;

    .line 113
    .line 114
    const v0, 0x7f0b2a43

    .line 115
    .line 116
    .line 117
    invoke-virtual {p2, v4, p3, v0, p1}, Lpwo;->z(Lqge;Lqgi;ILpvv;)Z

    .line 118
    .line 119
    .line 120
    :cond_1
    iget-object p1, p0, Lkoe;->m:Lpmi;

    .line 121
    .line 122
    if-nez p1, :cond_2

    .line 123
    .line 124
    new-instance p1, Lkod;

    .line 125
    .line 126
    invoke-direct {p1, p0}, Lkod;-><init>(Lkoe;)V

    .line 127
    .line 128
    .line 129
    iput-object p1, p0, Lkoe;->m:Lpmi;

    .line 130
    .line 131
    sget-object p0, Lyav;->a:Lyav;

    .line 132
    .line 133
    invoke-virtual {p1, p0}, Lpmi;->e(Ljava/util/concurrent/Executor;)V

    .line 134
    .line 135
    .line 136
    :cond_2
    return-void
.end method

.method public final z(Z)V
    .locals 6

    .line 1
    iget-object v0, p0, Lkoe;->n:Lpvw;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-boolean v0, p0, Lkoe;->e:Z

    .line 6
    .line 7
    if-nez v0, :cond_2

    .line 8
    .line 9
    :cond_0
    iget-object v0, p0, Lkoe;->c:Lknp;

    .line 10
    .line 11
    new-instance v1, Lhch;

    .line 12
    .line 13
    const/4 v2, 0x5

    .line 14
    invoke-direct {v1, v2}, Lhch;-><init>(I)V

    .line 15
    .line 16
    .line 17
    const v2, 0x7f0b0502

    .line 18
    .line 19
    .line 20
    invoke-virtual {v0, v2, v1}, Lknp;->a(ILjava/util/function/BiFunction;)V

    .line 21
    .line 22
    .line 23
    invoke-static {}, Lipw;->a()Lipu;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    iget-object v0, v0, Lipu;->b:Lips;

    .line 28
    .line 29
    sget-object v1, Lips;->i:Lips;

    .line 30
    .line 31
    if-ne v0, v1, :cond_1

    .line 32
    .line 33
    iget-object p1, p0, Lkoe;->b:Lkoi;

    .line 34
    .line 35
    invoke-virtual {p1}, Lkoi;->g()V

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_1
    invoke-virtual {p0, p1}, Lkoe;->A(Z)V

    .line 40
    .line 41
    .line 42
    :cond_2
    :goto_0
    iget-object p1, p0, Lkoe;->n:Lpvw;

    .line 43
    .line 44
    if-nez p1, :cond_3

    .line 45
    .line 46
    new-instance p1, Lhuh;

    .line 47
    .line 48
    const/4 v0, 0x4

    .line 49
    invoke-direct {p1, p0, v0}, Lhuh;-><init>(Ljava/lang/Object;I)V

    .line 50
    .line 51
    .line 52
    iput-object p1, p0, Lkoe;->n:Lpvw;

    .line 53
    .line 54
    sget-object v0, Lkoe;->h:[I

    .line 55
    .line 56
    const/4 v1, 0x0

    .line 57
    :goto_1
    const/4 v2, 0x7

    .line 58
    if-ge v1, v2, :cond_3

    .line 59
    .line 60
    aget v2, v0, v1

    .line 61
    .line 62
    iget-object v3, p0, Lkoe;->o:Loki;

    .line 63
    .line 64
    invoke-virtual {v3}, Loki;->A()Lpvz;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    sget-object v4, Lqgi;->a:Lqgi;

    .line 69
    .line 70
    check-cast v3, Lpwo;

    .line 71
    .line 72
    const/4 v5, 0x0

    .line 73
    invoke-virtual {v3, v5, v4, v2, p1}, Lpwo;->B(Lqge;Lqgi;ILpvw;)V

    .line 74
    .line 75
    .line 76
    add-int/lit8 v1, v1, 0x1

    .line 77
    .line 78
    goto :goto_1

    .line 79
    :cond_3
    return-void
.end method
