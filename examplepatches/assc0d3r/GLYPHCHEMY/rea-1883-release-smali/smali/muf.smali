.class public Lmuf;
.super Lmtx;
.source "PG"


# instance fields
.field public final c:Lmvg;

.field public d:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

.field public final e:Ljava/util/List;

.field public f:Lmvd;

.field public g:Z

.field public final h:Lrrg;

.field private final i:Landroid/content/Context;

.field private j:Landroid/content/Context;

.field private final k:Lqgi;

.field private final l:I

.field private final m:Z

.field private final n:Z

.field private final o:Ltqh;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lqgi;Lmvg;IZZZ)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lmtx;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lmuf;->e:Ljava/util/List;

    .line 10
    .line 11
    new-instance v0, Lmue;

    .line 12
    .line 13
    invoke-direct {v0, p0}, Lmue;-><init>(Lmuf;)V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lmuf;->o:Ltqh;

    .line 17
    .line 18
    iput-object p1, p0, Lmuf;->i:Landroid/content/Context;

    .line 19
    .line 20
    iput-object p2, p0, Lmuf;->k:Lqgi;

    .line 21
    .line 22
    iput-object p3, p0, Lmuf;->c:Lmvg;

    .line 23
    .line 24
    iput p4, p0, Lmuf;->l:I

    .line 25
    .line 26
    iput-boolean p5, p0, Lmuf;->m:Z

    .line 27
    .line 28
    if-eqz p6, :cond_0

    .line 29
    .line 30
    new-instance p1, Lrrg;

    .line 31
    .line 32
    invoke-direct {p1}, Lrrg;-><init>()V

    .line 33
    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    const/4 p1, 0x0

    .line 37
    :goto_0
    iput-object p1, p0, Lmuf;->h:Lrrg;

    .line 38
    .line 39
    iput-boolean p7, p0, Lmuf;->n:Z

    .line 40
    .line 41
    return-void
.end method

.method private final H(Ljava/lang/String;)I
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    iget-object v1, p0, Lmuf;->e:Ljava/util/List;

    .line 3
    .line 4
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 5
    .line 6
    .line 7
    move-result v2

    .line 8
    if-ge v0, v2, :cond_0

    .line 9
    .line 10
    invoke-interface {v1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    check-cast v1, Lmvd;

    .line 15
    .line 16
    iget-object v1, v1, Lmvd;->b:Ljava/lang/String;

    .line 17
    .line 18
    invoke-virtual {p1, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    if-nez v1, :cond_0

    .line 23
    .line 24
    add-int/lit8 v0, v0, 0x1

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    return v0
.end method

.method private final I(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Lmvd;)V
    .locals 13

    .line 1
    iget-object v2, p0, Lmuf;->f:Lmvd;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    iput-object v0, p0, Lmuf;->f:Lmvd;

    .line 5
    .line 6
    const/4 v6, 0x0

    .line 7
    if-nez p2, :cond_0

    .line 8
    .line 9
    iget-boolean v4, p0, Lmuf;->g:Z

    .line 10
    .line 11
    new-instance v0, Lmud;

    .line 12
    .line 13
    const/4 v5, 0x0

    .line 14
    move-object v1, p0

    .line 15
    move-object v3, p1

    .line 16
    invoke-direct/range {v0 .. v5}, Lmud;-><init>(Lmuf;Lmvd;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;ZI)V

    .line 17
    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    move-object v1, p0

    .line 21
    move-object v3, p1

    .line 22
    iget-object p0, v1, Lmuf;->h:Lrrg;

    .line 23
    .line 24
    if-eqz p0, :cond_1

    .line 25
    .line 26
    iget-object p1, p0, Lrrg;->a:Ljava/lang/Object;

    .line 27
    .line 28
    if-eqz p1, :cond_1

    .line 29
    .line 30
    check-cast p1, Lmuc;

    .line 31
    .line 32
    invoke-virtual {p1, p2, v3}, Lmuc;->b(Lmvd;Landroid/view/View;)Z

    .line 33
    .line 34
    .line 35
    move-result p1

    .line 36
    if-nez p1, :cond_1

    .line 37
    .line 38
    invoke-virtual {p0}, Lrrg;->e()V

    .line 39
    .line 40
    .line 41
    :cond_1
    if-eqz v2, :cond_2

    .line 42
    .line 43
    if-eq v2, p2, :cond_2

    .line 44
    .line 45
    iget-boolean p0, v1, Lmuf;->g:Z

    .line 46
    .line 47
    invoke-virtual {v2, v3, p0}, Lmvd;->k(Landroid/view/View;Z)V

    .line 48
    .line 49
    .line 50
    :cond_2
    invoke-virtual {v1, v3, p2}, Lmuf;->w(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Lmvd;)Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    invoke-static {v3, p2, p0}, Lmug;->g(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Lmvd;Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 55
    .line 56
    .line 57
    iput-object p2, v1, Lmuf;->f:Lmvd;

    .line 58
    .line 59
    iget-object p0, v1, Lmuf;->c:Lmvg;

    .line 60
    .line 61
    invoke-virtual {p2, p0, v3, v6}, Lmvd;->l(Lmvg;Landroid/view/View;Z)V

    .line 62
    .line 63
    .line 64
    new-instance v7, Lcyc;

    .line 65
    .line 66
    const/16 v11, 0x8

    .line 67
    .line 68
    const/4 v12, 0x0

    .line 69
    move-object v9, p2

    .line 70
    move-object v8, v1

    .line 71
    move-object v10, v3

    .line 72
    invoke-direct/range {v7 .. v12}, Lcyc;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 73
    .line 74
    .line 75
    move-object v0, v7

    .line 76
    :goto_0
    iget-object p0, v1, Lmuf;->h:Lrrg;

    .line 77
    .line 78
    if-eqz p0, :cond_8

    .line 79
    .line 80
    iget-object p1, v1, Lmuf;->f:Lmvd;

    .line 81
    .line 82
    iget-boolean p2, v1, Lmuf;->g:Z

    .line 83
    .line 84
    if-nez p2, :cond_3

    .line 85
    .line 86
    invoke-virtual {p0}, Lrrg;->e()V

    .line 87
    .line 88
    .line 89
    goto :goto_1

    .line 90
    :cond_3
    if-eqz p1, :cond_5

    .line 91
    .line 92
    iget-object p2, p0, Lrrg;->a:Ljava/lang/Object;

    .line 93
    .line 94
    if-eqz p2, :cond_4

    .line 95
    .line 96
    check-cast p2, Lmuc;

    .line 97
    .line 98
    invoke-virtual {p2, p1, v3}, Lmuc;->b(Lmvd;Landroid/view/View;)Z

    .line 99
    .line 100
    .line 101
    move-result p2

    .line 102
    if-nez p2, :cond_9

    .line 103
    .line 104
    :cond_4
    invoke-virtual {p0}, Lrrg;->e()V

    .line 105
    .line 106
    .line 107
    if-nez v2, :cond_8

    .line 108
    .line 109
    invoke-virtual {p0, p1, v3, v0, v6}, Lrrg;->f(Lmvd;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Ljava/lang/Runnable;Z)Z

    .line 110
    .line 111
    .line 112
    move-result p0

    .line 113
    if-nez p0, :cond_9

    .line 114
    .line 115
    goto :goto_1

    .line 116
    :cond_5
    if-eqz v2, :cond_7

    .line 117
    .line 118
    iget-object p1, p0, Lrrg;->a:Ljava/lang/Object;

    .line 119
    .line 120
    if-eqz p1, :cond_6

    .line 121
    .line 122
    check-cast p1, Lmuc;

    .line 123
    .line 124
    iget-boolean p2, p1, Lmuc;->d:Z

    .line 125
    .line 126
    if-eqz p2, :cond_6

    .line 127
    .line 128
    iget-object p2, p1, Lmuc;->c:Lmvd;

    .line 129
    .line 130
    invoke-virtual {p2, v2}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 131
    .line 132
    .line 133
    move-result p2

    .line 134
    if-eqz p2, :cond_6

    .line 135
    .line 136
    iget-object p1, p1, Lmuc;->a:Landroid/view/View;

    .line 137
    .line 138
    invoke-virtual {p1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 139
    .line 140
    .line 141
    move-result p1

    .line 142
    if-nez p1, :cond_9

    .line 143
    .line 144
    :cond_6
    invoke-virtual {p0}, Lrrg;->e()V

    .line 145
    .line 146
    .line 147
    const/4 p1, 0x1

    .line 148
    invoke-virtual {p0, v2, v3, v0, p1}, Lrrg;->f(Lmvd;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Ljava/lang/Runnable;Z)Z

    .line 149
    .line 150
    .line 151
    move-result p0

    .line 152
    if-nez p0, :cond_9

    .line 153
    .line 154
    goto :goto_1

    .line 155
    :cond_7
    invoke-virtual {p0}, Lrrg;->e()V

    .line 156
    .line 157
    .line 158
    :cond_8
    :goto_1
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 159
    .line 160
    .line 161
    :cond_9
    invoke-virtual {v1, v3}, Lmuf;->G(Landroid/view/View;)V

    .line 162
    .line 163
    .line 164
    return-void
.end method


# virtual methods
.method public final A(Z)V
    .locals 2

    .line 1
    iget-object v0, p0, Lmuf;->d:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object p1, p0, Lmuf;->f:Lmvd;

    .line 6
    .line 7
    if-eqz p1, :cond_2

    .line 8
    .line 9
    iget-boolean v0, p0, Lmuf;->g:Z

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-virtual {p1, v1, v0}, Lmvd;->k(Landroid/view/View;Z)V

    .line 13
    .line 14
    .line 15
    iput-object v1, p0, Lmuf;->f:Lmvd;

    .line 16
    .line 17
    invoke-virtual {p0, v1}, Lmuf;->G(Landroid/view/View;)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    invoke-virtual {p0}, Lmuf;->v()Lmvd;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    if-nez p1, :cond_1

    .line 26
    .line 27
    iget-object p1, p0, Lmuf;->f:Lmvd;

    .line 28
    .line 29
    invoke-static {v1, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 30
    .line 31
    .line 32
    move-result p1

    .line 33
    if-nez p1, :cond_2

    .line 34
    .line 35
    :cond_1
    invoke-direct {p0, v0, v1}, Lmuf;->I(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Lmvd;)V

    .line 36
    .line 37
    .line 38
    :cond_2
    :goto_0
    return-void
.end method

.method protected B(Lmvd;Z)Z
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eqz p2, :cond_0

    .line 3
    .line 4
    invoke-virtual {p0}, Lmuf;->v()Lmvd;

    .line 5
    .line 6
    .line 7
    move-result-object p2

    .line 8
    if-eqz p2, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0, p2}, Lmuf;->E(Lmvd;)Z

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    if-nez p0, :cond_0

    .line 15
    .line 16
    iget-object p0, p2, Lmvd;->b:Ljava/lang/String;

    .line 17
    .line 18
    iget-object p1, p1, Lmvd;->b:Ljava/lang/String;

    .line 19
    .line 20
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    if-nez p0, :cond_0

    .line 25
    .line 26
    const/4 v0, 0x0

    .line 27
    :cond_0
    return v0
.end method

.method protected C(Lmvd;)Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method protected D(Lmvd;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method protected E(Lmvd;)Z
    .locals 0

    .line 1
    invoke-virtual {p1}, Lmvd;->o()Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method protected F()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method protected G(Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final c(Ljava/lang/String;)Lmvd;
    .locals 3

    .line 1
    iget-object v0, p0, Lmuf;->e:Ljava/util/List;

    .line 2
    .line 3
    invoke-direct {p0, p1}, Lmuf;->H(Ljava/lang/String;)I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    if-ge v1, v2, :cond_0

    .line 12
    .line 13
    invoke-interface {v0, v1}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Lmvd;

    .line 18
    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    invoke-virtual {p0, v0}, Lmuf;->y(Lmvd;)V

    .line 22
    .line 23
    .line 24
    iget-object p0, p0, Lmuf;->h:Lrrg;

    .line 25
    .line 26
    if-eqz p0, :cond_1

    .line 27
    .line 28
    iget-object p0, p0, Lrrg;->b:Ljava/lang/Object;

    .line 29
    .line 30
    invoke-interface {p0, p1}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    const/4 v0, 0x0

    .line 35
    :cond_1
    :goto_0
    return-object v0
.end method

.method public final d()Lwyx;
    .locals 0

    .line 1
    iget-object p0, p0, Lmuf;->e:Ljava/util/List;

    .line 2
    .line 3
    invoke-static {p0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 4

    .line 1
    new-instance p2, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    invoke-direct {p2}, Ljava/lang/StringBuilder;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lmuf;->e:Ljava/util/List;

    .line 7
    .line 8
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    const/4 v2, 0x0

    .line 13
    :goto_0
    if-ge v2, v1, :cond_1

    .line 14
    .line 15
    if-nez v2, :cond_0

    .line 16
    .line 17
    const-string v3, ""

    .line 18
    .line 19
    goto :goto_1

    .line 20
    :cond_0
    const-string v3, ", "

    .line 21
    .line 22
    :goto_1
    invoke-virtual {p2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 23
    .line 24
    .line 25
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    invoke-virtual {p2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 30
    .line 31
    .line 32
    add-int/lit8 v2, v2, 0x1

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_1
    invoke-virtual {p2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object p2

    .line 39
    const-string v0, "AccessPointDefs = "

    .line 40
    .line 41
    invoke-virtual {v0, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object p2

    .line 45
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    iget-object p0, p0, Lmuf;->f:Lmvd;

    .line 49
    .line 50
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    const-string p2, "CurrentAccessPoint = "

    .line 59
    .line 60
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    return-void
.end method

.method public final e(Lmvg;)Lwyx;
    .locals 1

    .line 1
    iget-object v0, p0, Lmuf;->c:Lmvg;

    .line 2
    .line 3
    if-eq p1, v0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    invoke-virtual {p0}, Lmuf;->v()Lmvd;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    if-eqz p0, :cond_1

    .line 12
    .line 13
    iget-object p0, p0, Lmvd;->b:Ljava/lang/String;

    .line 14
    .line 15
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    goto :goto_0

    .line 20
    :cond_1
    sget-object p0, Lxed;->a:Lwyx;

    .line 21
    .line 22
    :goto_0
    return-object p0
.end method

.method public final g(Lmvd;Z)V
    .locals 3

    .line 1
    invoke-virtual {p0, p1, p2}, Lmuf;->B(Lmvd;Z)Z

    .line 2
    .line 3
    .line 4
    move-result p2

    .line 5
    const/4 v0, 0x0

    .line 6
    if-nez p2, :cond_1

    .line 7
    .line 8
    iget-object p2, p1, Lmvd;->b:Ljava/lang/String;

    .line 9
    .line 10
    invoke-direct {p0, p2}, Lmuf;->H(Ljava/lang/String;)I

    .line 11
    .line 12
    .line 13
    move-result p2

    .line 14
    iget-object v1, p0, Lmuf;->e:Ljava/util/List;

    .line 15
    .line 16
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    if-ge p2, v2, :cond_0

    .line 21
    .line 22
    invoke-interface {v1, p2}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    invoke-virtual {p0, p1}, Lmtx;->hA(Lmvd;)V

    .line 26
    .line 27
    .line 28
    :cond_0
    invoke-virtual {p1, v0}, Lmvd;->i(Z)V

    .line 29
    .line 30
    .line 31
    goto :goto_1

    .line 32
    :cond_1
    iget-object p2, p1, Lmvd;->b:Ljava/lang/String;

    .line 33
    .line 34
    invoke-direct {p0, p2}, Lmuf;->H(Ljava/lang/String;)I

    .line 35
    .line 36
    .line 37
    move-result p2

    .line 38
    iget-object v1, p0, Lmuf;->e:Ljava/util/List;

    .line 39
    .line 40
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 41
    .line 42
    .line 43
    move-result v2

    .line 44
    if-ge p2, v2, :cond_2

    .line 45
    .line 46
    invoke-interface {v1, p2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    check-cast v0, Lmvd;

    .line 51
    .line 52
    invoke-virtual {v0, p1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 53
    .line 54
    .line 55
    move-result v2

    .line 56
    if-nez v2, :cond_4

    .line 57
    .line 58
    invoke-interface {v1, p2, p1}, Ljava/util/List;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    invoke-virtual {p0, v0}, Lmtx;->hA(Lmvd;)V

    .line 62
    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_2
    invoke-virtual {p0, p1}, Lmuf;->E(Lmvd;)Z

    .line 66
    .line 67
    .line 68
    move-result p2

    .line 69
    if-eqz p2, :cond_3

    .line 70
    .line 71
    invoke-interface {v1, v0, p1}, Ljava/util/List;->add(ILjava/lang/Object;)V

    .line 72
    .line 73
    .line 74
    goto :goto_0

    .line 75
    :cond_3
    invoke-interface {v1, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 76
    .line 77
    .line 78
    :goto_0
    invoke-virtual {p0, p1}, Lmuf;->x(Lmvd;)V

    .line 79
    .line 80
    .line 81
    :cond_4
    :goto_1
    return-void
.end method

.method public i(Lqgi;Landroid/view/View;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lmuf;->k:Lqgi;

    .line 2
    .line 3
    if-ne v0, p1, :cond_0

    .line 4
    .line 5
    iget p1, p0, Lmuf;->l:I

    .line 6
    .line 7
    invoke-virtual {p2, p1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    if-eqz p1, :cond_0

    .line 12
    .line 13
    iget-object p2, p0, Lmuf;->d:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 14
    .line 15
    if-ne p1, p2, :cond_0

    .line 16
    .line 17
    const/4 p1, 0x0

    .line 18
    invoke-virtual {p0, p1}, Lmuf;->z(Landroid/view/View;)V

    .line 19
    .line 20
    .line 21
    :cond_0
    return-void
.end method

.method public final m(Landroid/content/Context;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lmuf;->j:Landroid/content/Context;

    .line 2
    .line 3
    return-void
.end method

.method public n(Lqgi;Landroid/view/View;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lmuf;->k:Lqgi;

    .line 2
    .line 3
    if-ne v0, p1, :cond_0

    .line 4
    .line 5
    iget p1, p0, Lmuf;->l:I

    .line 6
    .line 7
    invoke-virtual {p2, p1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    invoke-virtual {p0, p1}, Lmuf;->z(Landroid/view/View;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final s(Lmvd;)Z
    .locals 2

    .line 1
    invoke-virtual {p0}, Lmuf;->v()Lmvd;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p1, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    const/4 v0, 0x0

    .line 10
    if-eqz p1, :cond_1

    .line 11
    .line 12
    iget-boolean p0, p0, Lmuf;->m:Z

    .line 13
    .line 14
    invoke-static {}, Lmtq;->a()Lmsa;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    const/4 v1, 0x1

    .line 19
    if-eqz p0, :cond_0

    .line 20
    .line 21
    if-nez p1, :cond_1

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    if-eqz p1, :cond_1

    .line 25
    .line 26
    :goto_0
    move v0, v1

    .line 27
    :cond_1
    return v0
.end method

.method protected t(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)I
    .locals 0

    .line 1
    const p0, 0x7f0e06eb

    .line 2
    .line 3
    .line 4
    return p0
.end method

.method public final u()Landroid/content/Context;
    .locals 1

    .line 1
    iget-object v0, p0, Lmuf;->d:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getContext()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object v0, p0, Lmuf;->j:Landroid/content/Context;

    .line 11
    .line 12
    if-eqz v0, :cond_1

    .line 13
    .line 14
    move-object p0, v0

    .line 15
    goto :goto_0

    .line 16
    :cond_1
    iget-object p0, p0, Lmuf;->i:Landroid/content/Context;

    .line 17
    .line 18
    :goto_0
    return-object p0
.end method

.method protected v()Lmvd;
    .locals 4

    .line 1
    iget-object v0, p0, Lmuf;->e:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    add-int/lit8 v1, v1, -0x1

    .line 8
    .line 9
    :goto_0
    if-ltz v1, :cond_0

    .line 10
    .line 11
    invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    check-cast v2, Lmvd;

    .line 16
    .line 17
    invoke-virtual {p0, v2}, Lmuf;->C(Lmvd;)Z

    .line 18
    .line 19
    .line 20
    move-result v3

    .line 21
    if-nez v3, :cond_1

    .line 22
    .line 23
    add-int/lit8 v1, v1, -0x1

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    const/4 v2, 0x0

    .line 27
    :cond_1
    return-object v2
.end method

.method public final w(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Lmvd;)Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;
    .locals 8

    .line 1
    invoke-virtual {p0}, Lmuf;->u()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0, p1}, Lmuf;->t(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    invoke-virtual {p0, p2}, Lmuf;->D(Lmvd;)Z

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    iget-boolean p1, p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->d:Z

    .line 14
    .line 15
    invoke-virtual {p0, p2}, Lmtx;->hC(Lmvd;)Z

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    invoke-virtual {p0}, Lmuf;->F()Z

    .line 20
    .line 21
    .line 22
    move-result v4

    .line 23
    new-instance v5, Lqgs;

    .line 24
    .line 25
    invoke-direct {v5}, Lqgs;-><init>()V

    .line 26
    .line 27
    .line 28
    invoke-virtual {v5}, Lqgs;->s()V

    .line 29
    .line 30
    .line 31
    const/4 v6, 0x1

    .line 32
    iput-boolean v6, v5, Lqgs;->r:Z

    .line 33
    .line 34
    invoke-static {v0, v5, p2}, Lmug;->i(Landroid/content/Context;Lqgs;Lmvd;)V

    .line 35
    .line 36
    .line 37
    iget-boolean v6, p0, Lmuf;->n:Z

    .line 38
    .line 39
    if-nez v6, :cond_0

    .line 40
    .line 41
    invoke-virtual {p2, v0}, Lmvd;->h(Landroid/content/Context;)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v6

    .line 45
    if-eqz v6, :cond_0

    .line 46
    .line 47
    const v7, 0x7f0b05e9

    .line 48
    .line 49
    .line 50
    invoke-virtual {v5, v7, v6}, Lqgs;->j(ILjava/lang/CharSequence;)V

    .line 51
    .line 52
    .line 53
    :cond_0
    iget v6, p2, Lmvd;->g:I

    .line 54
    .line 55
    if-eqz v6, :cond_1

    .line 56
    .line 57
    invoke-virtual {v0, v6}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object v6

    .line 61
    iput-object v6, v5, Lqgs;->b:Ljava/lang/String;

    .line 62
    .line 63
    :cond_1
    iget v6, p2, Lmvd;->h:I

    .line 64
    .line 65
    if-eqz v6, :cond_2

    .line 66
    .line 67
    invoke-virtual {v0, v6}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    move-result-object v6

    .line 71
    iput-object v6, v5, Lqgs;->c:Ljava/lang/String;

    .line 72
    .line 73
    :cond_2
    iget-object p0, p0, Lmuf;->c:Lmvg;

    .line 74
    .line 75
    iget v6, p2, Lmvd;->i:I

    .line 76
    .line 77
    iput v6, v5, Lqgs;->d:I

    .line 78
    .line 79
    invoke-virtual {p2, p0}, Lmvd;->a(Lmvg;)I

    .line 80
    .line 81
    .line 82
    move-result v6

    .line 83
    if-eqz v6, :cond_3

    .line 84
    .line 85
    move v1, v6

    .line 86
    :cond_3
    iput v1, v5, Lqgs;->h:I

    .line 87
    .line 88
    if-nez v4, :cond_4

    .line 89
    .line 90
    invoke-static {v5, p2, p0, v2}, Lmug;->e(Lqgs;Lmvd;Lmvg;Z)V

    .line 91
    .line 92
    .line 93
    goto :goto_0

    .line 94
    :cond_4
    if-eqz v2, :cond_5

    .line 95
    .line 96
    invoke-static {v5, p2}, Lmug;->f(Lqgs;Lmvd;)V

    .line 97
    .line 98
    .line 99
    :cond_5
    :goto_0
    if-eqz p1, :cond_6

    .line 100
    .line 101
    invoke-static {v0, p2, v3}, Lmug;->c(Landroid/content/Context;Lmvd;Z)Ljava/lang/String;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    iput-object p0, v5, Lqgs;->t:Ljava/lang/String;

    .line 106
    .line 107
    :cond_6
    invoke-virtual {v5}, Lqgs;->b()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 108
    .line 109
    .line 110
    move-result-object p0

    .line 111
    return-object p0
.end method

.method protected x(Lmvd;)V
    .locals 1

    .line 1
    invoke-virtual {p0, p1}, Lmtx;->hz(Lmvd;)V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    invoke-virtual {p0, v0}, Lmuf;->A(Z)V

    .line 6
    .line 7
    .line 8
    const/4 p0, 0x1

    .line 9
    invoke-virtual {p1, p0}, Lmvd;->i(Z)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method protected y(Lmvd;)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lmtx;->hA(Lmvd;)V

    .line 2
    .line 3
    .line 4
    const/4 p1, 0x0

    .line 5
    invoke-virtual {p0, p1}, Lmuf;->A(Z)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method protected final z(Landroid/view/View;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lmuf;->d:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 2
    .line 3
    iget-boolean v1, p0, Lmuf;->g:Z

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-eq v0, p1, :cond_4

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    iget-object v3, p0, Lmuf;->o:Ltqh;

    .line 11
    .line 12
    invoke-virtual {v0, v3}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->j(Ltqh;)V

    .line 13
    .line 14
    .line 15
    :cond_0
    if-eqz p1, :cond_1

    .line 16
    .line 17
    instance-of v3, p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 18
    .line 19
    if-nez v3, :cond_1

    .line 20
    .line 21
    iput-object v2, p0, Lmuf;->d:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_1
    check-cast p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 25
    .line 26
    iput-object p1, p0, Lmuf;->d:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 27
    .line 28
    if-eqz p1, :cond_2

    .line 29
    .line 30
    iget-object v3, p0, Lmuf;->o:Ltqh;

    .line 31
    .line 32
    invoke-virtual {p1, v3}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->i(Ltqh;)V

    .line 33
    .line 34
    .line 35
    :cond_2
    :goto_0
    iget-object p1, p0, Lmuf;->d:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 36
    .line 37
    const/4 v3, 0x0

    .line 38
    if-eqz p1, :cond_3

    .line 39
    .line 40
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->isShown()Z

    .line 41
    .line 42
    .line 43
    move-result p1

    .line 44
    if-eqz p1, :cond_3

    .line 45
    .line 46
    const/4 v3, 0x1

    .line 47
    :cond_3
    iput-boolean v3, p0, Lmuf;->g:Z

    .line 48
    .line 49
    :cond_4
    iget-object p1, p0, Lmuf;->d:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 50
    .line 51
    iget-object v3, p0, Lmuf;->f:Lmvd;

    .line 52
    .line 53
    if-eqz p1, :cond_6

    .line 54
    .line 55
    if-nez v3, :cond_5

    .line 56
    .line 57
    invoke-virtual {p0}, Lmuf;->v()Lmvd;

    .line 58
    .line 59
    .line 60
    move-result-object v3

    .line 61
    :cond_5
    invoke-direct {p0, p1, v3}, Lmuf;->I(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Lmvd;)V

    .line 62
    .line 63
    .line 64
    goto :goto_1

    .line 65
    :cond_6
    if-eqz v3, :cond_8

    .line 66
    .line 67
    invoke-virtual {v3, v0, v1}, Lmvd;->k(Landroid/view/View;Z)V

    .line 68
    .line 69
    .line 70
    iput-object v2, p0, Lmuf;->f:Lmvd;

    .line 71
    .line 72
    iget-object p1, p0, Lmuf;->h:Lrrg;

    .line 73
    .line 74
    if-eqz p1, :cond_7

    .line 75
    .line 76
    invoke-virtual {p1}, Lrrg;->e()V

    .line 77
    .line 78
    .line 79
    :cond_7
    invoke-virtual {p0, v2}, Lmuf;->G(Landroid/view/View;)V

    .line 80
    .line 81
    .line 82
    goto :goto_1

    .line 83
    :cond_8
    iget-object p0, p0, Lmuf;->h:Lrrg;

    .line 84
    .line 85
    if-eqz p0, :cond_9

    .line 86
    .line 87
    invoke-virtual {p0}, Lrrg;->e()V

    .line 88
    .line 89
    .line 90
    :cond_9
    :goto_1
    return-void
.end method
