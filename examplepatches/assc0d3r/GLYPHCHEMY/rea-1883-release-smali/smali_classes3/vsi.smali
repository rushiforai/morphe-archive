.class public final Lvsi;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static a:Lwze;


# instance fields
.field public final b:Lvsh;

.field public c:Lvqt;

.field public d:Landroid/content/Context;

.field public e:Landroid/app/Activity;

.field public f:Labfp;

.field public g:Lvqu;

.field public h:Labge;

.field public i:Lvrq;

.field public j:Z

.field public k:Ljava/lang/String;

.field public l:Ljava/lang/String;

.field public m:I

.field public n:Lni;

.field public o:Lylb;

.field private p:Landroid/view/View;

.field private q:Landroid/view/ViewGroup;

.field private r:Z

.field private s:I

.field private t:Ljava/lang/Integer;

.field private u:Lvqh;

.field private v:Ljava/lang/String;

.field private w:Z

.field private x:Z

.field private y:Z


# direct methods
.method public constructor <init>(Lvsh;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lvsi;->r:Z

    .line 6
    .line 7
    iput-boolean v0, p0, Lvsi;->w:Z

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    iput-boolean v1, p0, Lvsi;->x:Z

    .line 11
    .line 12
    iput-boolean v1, p0, Lvsi;->y:Z

    .line 13
    .line 14
    iput v0, p0, Lvsi;->m:I

    .line 15
    .line 16
    iput-object p1, p0, Lvsi;->b:Lvsh;

    .line 17
    .line 18
    return-void
.end method

.method private final m(Landroid/view/View$OnClickListener;Ljava/lang/String;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lvsi;->q:Landroid/view/ViewGroup;

    .line 2
    .line 3
    const v1, 0x7f0b293b

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0, v1}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    check-cast v0, Lcom/google/android/material/button/MaterialButton;

    .line 11
    .line 12
    new-instance v1, Lnkz;

    .line 13
    .line 14
    const/4 v2, 0x6

    .line 15
    invoke-direct {v1, p0, p1, p2, v2}, Lnkz;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {v0, v1}, Lcom/google/android/material/button/MaterialButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method private final n()V
    .locals 6

    .line 1
    iget-object v0, p0, Lvsi;->d:Landroid/content/Context;

    .line 2
    .line 3
    const-string v1, "layout_inflater"

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Landroid/view/LayoutInflater;

    .line 10
    .line 11
    const v1, 0x7f0e07c0

    .line 12
    .line 13
    .line 14
    iget-object v2, p0, Lvsi;->q:Landroid/view/ViewGroup;

    .line 15
    .line 16
    invoke-virtual {v0, v1, v2}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 17
    .line 18
    .line 19
    iget-object v0, p0, Lvsi;->f:Labfp;

    .line 20
    .line 21
    invoke-static {v0}, Lvrk;->n(Labfp;)Z

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    const/16 v1, 0x8

    .line 26
    .line 27
    const v2, 0x7f0b293b

    .line 28
    .line 29
    .line 30
    if-nez v0, :cond_0

    .line 31
    .line 32
    iget-object v0, p0, Lvsi;->q:Landroid/view/ViewGroup;

    .line 33
    .line 34
    invoke-virtual {v0, v2}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    const/4 v0, 0x0

    .line 43
    invoke-virtual {p0, v0}, Lvsi;->f(Z)V

    .line 44
    .line 45
    .line 46
    iget-object v3, p0, Lvsi;->q:Landroid/view/ViewGroup;

    .line 47
    .line 48
    invoke-virtual {v3, v2}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 49
    .line 50
    .line 51
    move-result-object v3

    .line 52
    check-cast v3, Lcom/google/android/material/button/MaterialButton;

    .line 53
    .line 54
    if-eqz v3, :cond_1

    .line 55
    .line 56
    iget-object v4, p0, Lvsi;->f:Labfp;

    .line 57
    .line 58
    iget-object v4, v4, Labfp;->g:Laaxu;

    .line 59
    .line 60
    invoke-interface {v4}, Laaxu;->size()I

    .line 61
    .line 62
    .line 63
    move-result v4

    .line 64
    const/4 v5, 0x1

    .line 65
    if-ne v4, v5, :cond_1

    .line 66
    .line 67
    iget-boolean v4, p0, Lvsi;->w:Z

    .line 68
    .line 69
    if-nez v4, :cond_1

    .line 70
    .line 71
    const v4, 0x7f1410ef

    .line 72
    .line 73
    .line 74
    invoke-virtual {v3, v4}, Lcom/google/android/material/button/MaterialButton;->setText(I)V

    .line 75
    .line 76
    .line 77
    :cond_1
    iget-object v3, p0, Lvsi;->q:Landroid/view/ViewGroup;

    .line 78
    .line 79
    const v4, 0x7f0b2932

    .line 80
    .line 81
    .line 82
    invoke-virtual {v3, v4}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 83
    .line 84
    .line 85
    move-result-object v3

    .line 86
    iget-object v4, p0, Lvsi;->q:Landroid/view/ViewGroup;

    .line 87
    .line 88
    invoke-virtual {v4, v2}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 89
    .line 90
    .line 91
    move-result-object v2

    .line 92
    const v4, 0x7f070949

    .line 93
    .line 94
    .line 95
    invoke-static {v3, v2, v4, v0}, Lvrc;->e(Landroid/view/View;Landroid/view/View;II)V

    .line 96
    .line 97
    .line 98
    :goto_0
    iget-object v0, p0, Lvsi;->q:Landroid/view/ViewGroup;

    .line 99
    .line 100
    const v2, 0x7f0b2933

    .line 101
    .line 102
    .line 103
    invoke-virtual {v0, v2}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 104
    .line 105
    .line 106
    move-result-object v0

    .line 107
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 108
    .line 109
    .line 110
    iget-object p0, p0, Lvsi;->q:Landroid/view/ViewGroup;

    .line 111
    .line 112
    const v0, 0x7f0b2934

    .line 113
    .line 114
    .line 115
    invoke-virtual {p0, v0}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    invoke-virtual {p0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 120
    .line 121
    .line 122
    return-void
.end method

.method private final o(Landroid/content/Context;Ljava/lang/String;Labge;Z)V
    .locals 1

    .line 1
    iget-object p0, p0, Lvsi;->c:Lvqt;

    .line 2
    .line 3
    const/4 v0, 0x3

    .line 4
    iput v0, p0, Lvqt;->g:I

    .line 5
    .line 6
    new-instance v0, Limy;

    .line 7
    .line 8
    invoke-direct {v0, p1, p2, p3}, Limy;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0, p0, p4}, Limy;->e(Lvqt;Z)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method private final p()Z
    .locals 3

    .line 1
    iget-boolean v0, p0, Lvsi;->r:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_1

    .line 5
    .line 6
    sget-object v0, Lvri;->c:Lswj;

    .line 7
    .line 8
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 9
    .line 10
    const/4 v0, 0x1

    .line 11
    invoke-static {v0}, Lvri;->b(Z)Z

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    if-eqz v2, :cond_0

    .line 16
    .line 17
    iget-object p0, p0, Lvsi;->b:Lvsh;

    .line 18
    .line 19
    invoke-interface {p0}, Lvsh;->getActivity()Landroid/app/Activity;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    if-eqz p0, :cond_0

    .line 24
    .line 25
    invoke-virtual {p0}, Landroid/app/Activity;->isChangingConfigurations()Z

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    if-nez p0, :cond_1

    .line 30
    .line 31
    :cond_0
    move v1, v0

    .line 32
    :cond_1
    return v1
.end method

.method private static final q(Landroid/view/View;Ljava/lang/String;)V
    .locals 1

    .line 1
    const v0, 0x7f0b294c

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    check-cast p0, Landroid/widget/TextView;

    .line 9
    .line 10
    invoke-static {p1}, Lbon;->o(Ljava/lang/String;)Landroid/text/Spanned;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->announceForAccessibility(Ljava/lang/CharSequence;)V

    .line 22
    .line 23
    .line 24
    return-void
.end method


# virtual methods
.method public final a()Lvqs;
    .locals 4

    .line 1
    iget-object v0, p0, Lvsi;->h:Labge;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-object v2, p0, Lvsi;->k:Ljava/lang/String;

    .line 7
    .line 8
    if-eqz v2, :cond_0

    .line 9
    .line 10
    new-instance v2, Laavh;

    .line 11
    .line 12
    invoke-direct {v2, v1}, Laavh;-><init>([B)V

    .line 13
    .line 14
    .line 15
    iget-object v0, v0, Labge;->b:Ljava/lang/String;

    .line 16
    .line 17
    invoke-virtual {v2, v0}, Laavh;->g(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    iget-object p0, p0, Lvsi;->k:Ljava/lang/String;

    .line 21
    .line 22
    invoke-virtual {v2, p0}, Laavh;->i(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    sget-object p0, Lvqw;->b:Lvqw;

    .line 26
    .line 27
    invoke-virtual {v2, p0}, Laavh;->h(Lvqw;)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {v2}, Laavh;->f()Lvqs;

    .line 31
    .line 32
    .line 33
    move-result-object v1

    .line 34
    goto :goto_0

    .line 35
    :cond_0
    sget-wide v2, Lvrk;->a:J

    .line 36
    .line 37
    :goto_0
    return-object v1
.end method

.method public final b(Labfv;)V
    .locals 2

    .line 1
    invoke-static {}, Lvri;->a()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x1

    .line 6
    if-eqz v0, :cond_4

    .line 7
    .line 8
    iget-object v0, p1, Labfv;->k:Labfu;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    sget-object v0, Labfu;->a:Labfu;

    .line 13
    .line 14
    :cond_0
    iget v0, v0, Labfu;->b:I

    .line 15
    .line 16
    and-int/2addr v0, v1

    .line 17
    if-eqz v0, :cond_4

    .line 18
    .line 19
    iget-object p1, p1, Labfv;->k:Labfu;

    .line 20
    .line 21
    if-nez p1, :cond_1

    .line 22
    .line 23
    sget-object p1, Labfu;->a:Labfu;

    .line 24
    .line 25
    :cond_1
    iget-object p1, p1, Labfu;->d:Labeo;

    .line 26
    .line 27
    if-nez p1, :cond_2

    .line 28
    .line 29
    sget-object p1, Labeo;->a:Labeo;

    .line 30
    .line 31
    :cond_2
    iget p1, p1, Labeo;->b:I

    .line 32
    .line 33
    invoke-static {p1}, La;->aw(I)I

    .line 34
    .line 35
    .line 36
    move-result p1

    .line 37
    if-nez p1, :cond_3

    .line 38
    .line 39
    move p1, v1

    .line 40
    :cond_3
    add-int/lit8 p1, p1, -0x2

    .line 41
    .line 42
    const/4 v0, 0x3

    .line 43
    if-ne p1, v0, :cond_4

    .line 44
    .line 45
    iget-object p1, p0, Lvsi;->f:Labfp;

    .line 46
    .line 47
    iget-object p1, p1, Labfp;->g:Laaxu;

    .line 48
    .line 49
    invoke-interface {p1}, Laaxu;->size()I

    .line 50
    .line 51
    .line 52
    move-result v1

    .line 53
    :cond_4
    iput v1, p0, Lvsi;->m:I

    .line 54
    .line 55
    return-void
.end method

.method public final c()V
    .locals 6

    .line 1
    iget-object v0, p0, Lvsi;->g:Lvqu;

    .line 2
    .line 3
    invoke-virtual {v0}, Lvqu;->a()V

    .line 4
    .line 5
    .line 6
    sget-object v0, Lvri;->c:Lswj;

    .line 7
    .line 8
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 9
    .line 10
    invoke-static {v0}, Labyf;->a(Landroid/content/Context;)Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    invoke-static {v0}, Lvri;->c(Z)Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-eqz v0, :cond_4

    .line 19
    .line 20
    iget-object v0, p0, Lvsi;->u:Lvqh;

    .line 21
    .line 22
    sget-object v1, Lvqh;->b:Lvqh;

    .line 23
    .line 24
    if-eq v0, v1, :cond_0

    .line 25
    .line 26
    sget-object v2, Lvqh;->c:Lvqh;

    .line 27
    .line 28
    if-ne v0, v2, :cond_4

    .line 29
    .line 30
    :cond_0
    iget-object v0, p0, Lvsi;->f:Labfp;

    .line 31
    .line 32
    iget-object v0, v0, Labfp;->g:Laaxu;

    .line 33
    .line 34
    invoke-interface {v0}, Laaxu;->size()I

    .line 35
    .line 36
    .line 37
    move-result v0

    .line 38
    const/4 v2, 0x1

    .line 39
    if-eq v0, v2, :cond_1

    .line 40
    .line 41
    iget-boolean v0, p0, Lvsi;->j:Z

    .line 42
    .line 43
    iget-object v2, p0, Lvsi;->f:Labfp;

    .line 44
    .line 45
    iget-object v3, p0, Lvsi;->c:Lvqt;

    .line 46
    .line 47
    invoke-static {v0, v2, v3}, Lvxv;->o(ZLabfp;Lvqt;)Z

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    if-nez v0, :cond_1

    .line 52
    .line 53
    iget v0, p0, Lvsi;->m:I

    .line 54
    .line 55
    iget-object v2, p0, Lvsi;->f:Labfp;

    .line 56
    .line 57
    iget-object v2, v2, Labfp;->g:Laaxu;

    .line 58
    .line 59
    invoke-interface {v2}, Laaxu;->size()I

    .line 60
    .line 61
    .line 62
    move-result v2

    .line 63
    if-ne v0, v2, :cond_4

    .line 64
    .line 65
    :cond_1
    iget-object v0, p0, Lvsi;->u:Lvqh;

    .line 66
    .line 67
    if-ne v0, v1, :cond_3

    .line 68
    .line 69
    iget-object v0, p0, Lvsi;->p:Landroid/view/View;

    .line 70
    .line 71
    iget-object v1, p0, Lvsi;->f:Labfp;

    .line 72
    .line 73
    iget-object v1, v1, Labfp;->d:Labew;

    .line 74
    .line 75
    if-nez v1, :cond_2

    .line 76
    .line 77
    sget-object v1, Labew;->b:Labew;

    .line 78
    .line 79
    :cond_2
    iget-object v1, v1, Labew;->c:Ljava/lang/String;

    .line 80
    .line 81
    const/4 v2, -0x1

    .line 82
    const/4 v3, 0x0

    .line 83
    invoke-static {v3, v0, v1, v2}, Lweu;->k(Landroid/content/Context;Landroid/view/View;Ljava/lang/CharSequence;I)Lweu;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    invoke-virtual {v0}, Lwes;->f()V

    .line 88
    .line 89
    .line 90
    :cond_3
    iget-object v0, p0, Lvsi;->d:Landroid/content/Context;

    .line 91
    .line 92
    iget-object v1, p0, Lvsi;->k:Ljava/lang/String;

    .line 93
    .line 94
    iget-object v2, p0, Lvsi;->h:Labge;

    .line 95
    .line 96
    iget-object v3, p0, Lvsi;->f:Labfp;

    .line 97
    .line 98
    invoke-static {v3}, Lvrk;->l(Labfp;)Z

    .line 99
    .line 100
    .line 101
    move-result v3

    .line 102
    iget-object v4, p0, Lvsi;->c:Lvqt;

    .line 103
    .line 104
    const/4 v5, 0x5

    .line 105
    iput v5, v4, Lvqt;->g:I

    .line 106
    .line 107
    new-instance v5, Limy;

    .line 108
    .line 109
    invoke-direct {v5, v0, v1, v2}, Limy;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 110
    .line 111
    .line 112
    invoke-virtual {v5, v4, v3}, Limy;->e(Lvqt;Z)V

    .line 113
    .line 114
    .line 115
    iget-object v0, p0, Lvsi;->d:Landroid/content/Context;

    .line 116
    .line 117
    iget-object v1, p0, Lvsi;->k:Ljava/lang/String;

    .line 118
    .line 119
    iget-object v2, p0, Lvsi;->h:Labge;

    .line 120
    .line 121
    iget-object v3, p0, Lvsi;->f:Labfp;

    .line 122
    .line 123
    invoke-static {v3}, Lvrk;->l(Labfp;)Z

    .line 124
    .line 125
    .line 126
    move-result v3

    .line 127
    invoke-direct {p0, v0, v1, v2, v3}, Lvsi;->o(Landroid/content/Context;Ljava/lang/String;Labge;Z)V

    .line 128
    .line 129
    .line 130
    iget-object p0, p0, Lvsi;->b:Lvsh;

    .line 131
    .line 132
    invoke-interface {p0}, Lvsh;->dismissAllowingStateLoss()V

    .line 133
    .line 134
    .line 135
    goto :goto_0

    .line 136
    :cond_4
    invoke-virtual {p0}, Lvsi;->h()V

    .line 137
    .line 138
    .line 139
    :goto_0
    return-void
.end method

.method public final d()V
    .locals 1

    .line 1
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-static {}, Lvri;->d()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0}, Lvsi;->a()Lvqs;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-direct {p0}, Lvsi;->p()Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-eqz p0, :cond_1

    .line 20
    .line 21
    if-eqz v0, :cond_1

    .line 22
    .line 23
    sget-object p0, Lswj;->a:Lacjv;

    .line 24
    .line 25
    invoke-virtual {p0, v0}, Lacjv;->i(Lvqs;)V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    invoke-direct {p0}, Lvsi;->p()Z

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    if-eqz p0, :cond_1

    .line 34
    .line 35
    sget-object p0, Lswj;->a:Lacjv;

    .line 36
    .line 37
    invoke-virtual {p0}, Lacjv;->h()V

    .line 38
    .line 39
    .line 40
    :cond_1
    :goto_0
    return-void
.end method

.method public final e(Landroid/view/View;)V
    .locals 2

    .line 1
    iget-object p0, p0, Lvsi;->d:Landroid/content/Context;

    .line 2
    .line 3
    const-string v0, "accessibility"

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Landroid/view/accessibility/AccessibilityManager;

    .line 10
    .line 11
    const v0, 0x7f0b294c

    .line 12
    .line 13
    .line 14
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    sget-object v0, Lvri;->c:Lswj;

    .line 19
    .line 20
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 21
    .line 22
    sget-object v1, Labxp;->a:Labxp;

    .line 23
    .line 24
    iget-object v1, v1, Labxp;->b:Labxq;

    .line 25
    .line 26
    sget-object v1, Labxq;->a:Lveg;

    .line 27
    .line 28
    invoke-virtual {v1, v0}, Lveg;->k(Landroid/content/Context;)Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    invoke-static {v0}, Lvri;->b(Z)Z

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    if-eqz v0, :cond_0

    .line 37
    .line 38
    invoke-virtual {p0}, Landroid/view/accessibility/AccessibilityManager;->isTouchExplorationEnabled()Z

    .line 39
    .line 40
    .line 41
    move-result p0

    .line 42
    if-eqz p0, :cond_0

    .line 43
    .line 44
    if-eqz p1, :cond_0

    .line 45
    .line 46
    invoke-virtual {p1}, Landroid/view/View;->isAccessibilityFocused()Z

    .line 47
    .line 48
    .line 49
    move-result p0

    .line 50
    if-nez p0, :cond_0

    .line 51
    .line 52
    const/16 p0, 0x40

    .line 53
    .line 54
    const/4 v0, 0x0

    .line 55
    invoke-virtual {p1, p0, v0}, Landroid/view/View;->performAccessibilityAction(ILandroid/os/Bundle;)Z

    .line 56
    .line 57
    .line 58
    :cond_0
    return-void
.end method

.method public final f(Z)V
    .locals 1

    .line 1
    iget-object p0, p0, Lvsi;->q:Landroid/view/ViewGroup;

    .line 2
    .line 3
    const v0, 0x7f0b293b

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    check-cast p0, Lcom/google/android/material/button/MaterialButton;

    .line 11
    .line 12
    if-eqz p0, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0}, Lcom/google/android/material/button/MaterialButton;->isEnabled()Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-eq v0, p1, :cond_0

    .line 19
    .line 20
    invoke-virtual {p0, p1}, Lcom/google/android/material/button/MaterialButton;->setEnabled(Z)V

    .line 21
    .line 22
    .line 23
    :cond_0
    return-void
.end method

.method public final g(Labfv;)V
    .locals 8

    .line 1
    iget-object v0, p0, Lvsi;->n:Lni;

    .line 2
    .line 3
    sget-object v1, Labfg;->a:Labfg;

    .line 4
    .line 5
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    iget-object v2, p0, Lvsi;->g:Lvqu;

    .line 10
    .line 11
    invoke-virtual {v2}, Lvqu;->c()Z

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    const/4 v3, 0x2

    .line 16
    const/4 v4, 0x1

    .line 17
    if-eqz v2, :cond_0

    .line 18
    .line 19
    iget-object v2, v0, Lni;->c:Ljava/lang/Object;

    .line 20
    .line 21
    if-eqz v2, :cond_0

    .line 22
    .line 23
    sget-object v5, Labfe;->a:Labfe;

    .line 24
    .line 25
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 26
    .line 27
    .line 28
    move-result-object v5

    .line 29
    iget v6, v0, Lni;->a:I

    .line 30
    .line 31
    invoke-virtual {v5}, Laawz;->O()V

    .line 32
    .line 33
    .line 34
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 35
    .line 36
    check-cast v7, Labfe;

    .line 37
    .line 38
    iput v6, v7, Labfe;->c:I

    .line 39
    .line 40
    iget v0, v0, Lni;->b:I

    .line 41
    .line 42
    invoke-virtual {v5}, Laawz;->O()V

    .line 43
    .line 44
    .line 45
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 46
    .line 47
    check-cast v6, Labfe;

    .line 48
    .line 49
    invoke-static {v0}, La;->am(I)I

    .line 50
    .line 51
    .line 52
    move-result v0

    .line 53
    iput v0, v6, Labfe;->b:I

    .line 54
    .line 55
    invoke-virtual {v5}, Laawz;->O()V

    .line 56
    .line 57
    .line 58
    iget-object v0, v5, Laawz;->b:Laaxe;

    .line 59
    .line 60
    check-cast v0, Labfe;

    .line 61
    .line 62
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    check-cast v2, Ljava/lang/String;

    .line 66
    .line 67
    iput-object v2, v0, Labfe;->d:Ljava/lang/String;

    .line 68
    .line 69
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    check-cast v0, Labfe;

    .line 74
    .line 75
    sget-object v2, Labff;->a:Labff;

    .line 76
    .line 77
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 78
    .line 79
    .line 80
    move-result-object v2

    .line 81
    invoke-virtual {v2}, Laawz;->O()V

    .line 82
    .line 83
    .line 84
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 85
    .line 86
    check-cast v5, Labff;

    .line 87
    .line 88
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    iput-object v0, v5, Labff;->c:Labfe;

    .line 92
    .line 93
    iget v0, v5, Labff;->b:I

    .line 94
    .line 95
    or-int/2addr v0, v4

    .line 96
    iput v0, v5, Labff;->b:I

    .line 97
    .line 98
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    check-cast v0, Labff;

    .line 103
    .line 104
    invoke-virtual {v1}, Laawz;->O()V

    .line 105
    .line 106
    .line 107
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 108
    .line 109
    check-cast v2, Labfg;

    .line 110
    .line 111
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    iput-object v0, v2, Labfg;->c:Ljava/lang/Object;

    .line 115
    .line 116
    iput v3, v2, Labfg;->b:I

    .line 117
    .line 118
    iget v0, p1, Labfv;->e:I

    .line 119
    .line 120
    invoke-virtual {v1}, Laawz;->O()V

    .line 121
    .line 122
    .line 123
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 124
    .line 125
    check-cast v2, Labfg;

    .line 126
    .line 127
    iput v0, v2, Labfg;->d:I

    .line 128
    .line 129
    :cond_0
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 130
    .line 131
    .line 132
    move-result-object v0

    .line 133
    check-cast v0, Labfg;

    .line 134
    .line 135
    if-eqz v0, :cond_1

    .line 136
    .line 137
    iget-object v1, p0, Lvsi;->c:Lvqt;

    .line 138
    .line 139
    iput-object v0, v1, Lvqt;->a:Labfg;

    .line 140
    .line 141
    :cond_1
    invoke-virtual {p0, p1}, Lvsi;->b(Labfv;)V

    .line 142
    .line 143
    .line 144
    iget-object v0, p0, Lvsi;->n:Lni;

    .line 145
    .line 146
    sget-object v1, Lvri;->c:Lswj;

    .line 147
    .line 148
    sget-object v1, Lvri;->b:Landroid/content/Context;

    .line 149
    .line 150
    invoke-static {v1}, Labxn;->a(Landroid/content/Context;)Z

    .line 151
    .line 152
    .line 153
    move-result v1

    .line 154
    invoke-static {v1}, Lvri;->c(Z)Z

    .line 155
    .line 156
    .line 157
    move-result v1

    .line 158
    if-nez v1, :cond_2

    .line 159
    .line 160
    iput v4, p0, Lvsi;->m:I

    .line 161
    .line 162
    goto/16 :goto_4

    .line 163
    .line 164
    :cond_2
    sget-object v1, Labem;->a:Labem;

    .line 165
    .line 166
    iget v2, p1, Labfv;->c:I

    .line 167
    .line 168
    const/4 v5, 0x4

    .line 169
    if-ne v2, v5, :cond_3

    .line 170
    .line 171
    iget-object p1, p1, Labfv;->d:Ljava/lang/Object;

    .line 172
    .line 173
    check-cast p1, Labgf;

    .line 174
    .line 175
    goto :goto_0

    .line 176
    :cond_3
    sget-object p1, Labgf;->a:Labgf;

    .line 177
    .line 178
    :goto_0
    iget-object p1, p1, Labgf;->c:Laben;

    .line 179
    .line 180
    if-nez p1, :cond_4

    .line 181
    .line 182
    sget-object p1, Laben;->a:Laben;

    .line 183
    .line 184
    :cond_4
    iget-object p1, p1, Laben;->b:Laaxu;

    .line 185
    .line 186
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 187
    .line 188
    .line 189
    move-result-object p1

    .line 190
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 191
    .line 192
    .line 193
    move-result v2

    .line 194
    if-eqz v2, :cond_6

    .line 195
    .line 196
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 197
    .line 198
    .line 199
    move-result-object v2

    .line 200
    check-cast v2, Labem;

    .line 201
    .line 202
    iget v5, v2, Labem;->d:I

    .line 203
    .line 204
    iget v6, v0, Lni;->a:I

    .line 205
    .line 206
    if-ne v5, v6, :cond_5

    .line 207
    .line 208
    move-object v1, v2

    .line 209
    goto :goto_2

    .line 210
    :cond_5
    goto :goto_1

    .line 211
    :cond_6
    :goto_2
    iget p1, v1, Labem;->b:I

    .line 212
    .line 213
    and-int/2addr p1, v4

    .line 214
    if-eqz p1, :cond_d

    .line 215
    .line 216
    iget-object p1, v1, Labem;->g:Labeo;

    .line 217
    .line 218
    if-nez p1, :cond_7

    .line 219
    .line 220
    sget-object p1, Labeo;->a:Labeo;

    .line 221
    .line 222
    :cond_7
    iget p1, p1, Labeo;->b:I

    .line 223
    .line 224
    invoke-static {p1}, La;->aw(I)I

    .line 225
    .line 226
    .line 227
    move-result p1

    .line 228
    if-nez p1, :cond_8

    .line 229
    .line 230
    move p1, v4

    .line 231
    :cond_8
    add-int/lit8 p1, p1, -0x2

    .line 232
    .line 233
    if-eq p1, v3, :cond_9

    .line 234
    .line 235
    const/4 v0, 0x3

    .line 236
    if-ne p1, v0, :cond_c

    .line 237
    .line 238
    iget-object p1, p0, Lvsi;->f:Labfp;

    .line 239
    .line 240
    iget-object p1, p1, Labfp;->g:Laaxu;

    .line 241
    .line 242
    invoke-interface {p1}, Laaxu;->size()I

    .line 243
    .line 244
    .line 245
    move-result v4

    .line 246
    goto :goto_3

    .line 247
    :cond_9
    iget-object p1, v1, Labem;->g:Labeo;

    .line 248
    .line 249
    if-nez p1, :cond_a

    .line 250
    .line 251
    sget-object p1, Labeo;->a:Labeo;

    .line 252
    .line 253
    :cond_a
    iget-object p1, p1, Labeo;->c:Ljava/lang/String;

    .line 254
    .line 255
    sget-object v0, Lvsi;->a:Lwze;

    .line 256
    .line 257
    invoke-virtual {v0, p1}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 258
    .line 259
    .line 260
    move-result v0

    .line 261
    if-eqz v0, :cond_b

    .line 262
    .line 263
    sget-object v0, Lvsi;->a:Lwze;

    .line 264
    .line 265
    invoke-virtual {v0, p1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 266
    .line 267
    .line 268
    move-result-object p1

    .line 269
    check-cast p1, Ljava/lang/Integer;

    .line 270
    .line 271
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 272
    .line 273
    .line 274
    move-result v4

    .line 275
    goto :goto_3

    .line 276
    :cond_b
    const/4 v4, 0x0

    .line 277
    :cond_c
    :goto_3
    iput v4, p0, Lvsi;->m:I

    .line 278
    .line 279
    :cond_d
    :goto_4
    invoke-virtual {p0}, Lvsi;->c()V

    .line 280
    .line 281
    .line 282
    return-void
.end method

.method public final h()V
    .locals 22

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lvsi;->b:Lvsh;

    .line 4
    .line 5
    invoke-interface {v1}, Lvsh;->getActivity()Landroid/app/Activity;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    iget-object v3, v0, Lvsi;->k:Ljava/lang/String;

    .line 10
    .line 11
    iget-object v4, v0, Lvsi;->f:Labfp;

    .line 12
    .line 13
    iget-object v5, v0, Lvsi;->h:Labge;

    .line 14
    .line 15
    iget-object v6, v0, Lvsi;->c:Lvqt;

    .line 16
    .line 17
    iget v7, v0, Lvsi;->s:I

    .line 18
    .line 19
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 20
    .line 21
    .line 22
    move-result-object v8

    .line 23
    iget-boolean v9, v0, Lvsi;->j:Z

    .line 24
    .line 25
    iget-object v10, v0, Lvsi;->t:Ljava/lang/Integer;

    .line 26
    .line 27
    iget-object v11, v0, Lvsi;->u:Lvqh;

    .line 28
    .line 29
    iget-object v12, v0, Lvsi;->v:Ljava/lang/String;

    .line 30
    .line 31
    iget v13, v0, Lvsi;->m:I

    .line 32
    .line 33
    iget-boolean v14, v0, Lvsi;->w:Z

    .line 34
    .line 35
    iget-boolean v15, v0, Lvsi;->x:Z

    .line 36
    .line 37
    move-object/from16 v16, v1

    .line 38
    .line 39
    iget-boolean v1, v0, Lvsi;->y:Z

    .line 40
    .line 41
    move-object/from16 v17, v5

    .line 42
    .line 43
    new-instance v5, Ljava/util/HashMap;

    .line 44
    .line 45
    invoke-direct {v5}, Ljava/util/HashMap;-><init>()V

    .line 46
    .line 47
    .line 48
    move-object/from16 v18, v8

    .line 49
    .line 50
    iget-object v8, v4, Labfp;->g:Laaxu;

    .line 51
    .line 52
    invoke-interface {v8}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 53
    .line 54
    .line 55
    move-result-object v8

    .line 56
    :goto_0
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 57
    .line 58
    .line 59
    move-result v19

    .line 60
    move-object/from16 v20, v4

    .line 61
    .line 62
    if-eqz v19, :cond_3

    .line 63
    .line 64
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v19

    .line 68
    const/16 v21, 0x1

    .line 69
    .line 70
    move-object/from16 v4, v19

    .line 71
    .line 72
    check-cast v4, Labfv;

    .line 73
    .line 74
    move-object/from16 v19, v8

    .line 75
    .line 76
    iget v8, v4, Labfv;->b:I

    .line 77
    .line 78
    and-int/lit8 v8, v8, 0x1

    .line 79
    .line 80
    if-eqz v8, :cond_2

    .line 81
    .line 82
    iget-object v8, v4, Labfv;->k:Labfu;

    .line 83
    .line 84
    if-nez v8, :cond_0

    .line 85
    .line 86
    sget-object v8, Labfu;->a:Labfu;

    .line 87
    .line 88
    :cond_0
    iget-object v8, v8, Labfu;->c:Ljava/lang/String;

    .line 89
    .line 90
    invoke-interface {v5, v8}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 91
    .line 92
    .line 93
    move-result v8

    .line 94
    if-nez v8, :cond_2

    .line 95
    .line 96
    iget-object v8, v4, Labfv;->k:Labfu;

    .line 97
    .line 98
    if-nez v8, :cond_1

    .line 99
    .line 100
    sget-object v8, Labfu;->a:Labfu;

    .line 101
    .line 102
    :cond_1
    iget-object v8, v8, Labfu;->c:Ljava/lang/String;

    .line 103
    .line 104
    iget v4, v4, Labfv;->e:I

    .line 105
    .line 106
    add-int/lit8 v4, v4, -0x1

    .line 107
    .line 108
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 109
    .line 110
    .line 111
    move-result-object v4

    .line 112
    invoke-interface {v5, v8, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    :cond_2
    move-object/from16 v8, v19

    .line 116
    .line 117
    move-object/from16 v4, v20

    .line 118
    .line 119
    goto :goto_0

    .line 120
    :cond_3
    const/16 v21, 0x1

    .line 121
    .line 122
    invoke-static {v5}, Lwze;->i(Ljava/util/Map;)Lwze;

    .line 123
    .line 124
    .line 125
    move-result-object v4

    .line 126
    sput-object v4, Lvte;->a:Lwze;

    .line 127
    .line 128
    const-class v4, Lvte;

    .line 129
    .line 130
    new-instance v5, Landroid/content/Intent;

    .line 131
    .line 132
    invoke-direct {v5, v2, v4}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 133
    .line 134
    .line 135
    invoke-virtual {v5, v2, v12}, Landroid/content/Intent;->setClassName(Landroid/content/Context;Ljava/lang/String;)Landroid/content/Intent;

    .line 136
    .line 137
    .line 138
    const-string v4, "TriggerId"

    .line 139
    .line 140
    invoke-virtual {v5, v4, v3}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 141
    .line 142
    .line 143
    invoke-virtual/range {v20 .. v20}, Laavp;->j()[B

    .line 144
    .line 145
    .line 146
    move-result-object v3

    .line 147
    const-string v4, "SurveyPayload"

    .line 148
    .line 149
    invoke-virtual {v5, v4, v3}, Landroid/content/Intent;->putExtra(Ljava/lang/String;[B)Landroid/content/Intent;

    .line 150
    .line 151
    .line 152
    invoke-virtual/range {v17 .. v17}, Laavp;->j()[B

    .line 153
    .line 154
    .line 155
    move-result-object v3

    .line 156
    const-string v4, "SurveySession"

    .line 157
    .line 158
    invoke-virtual {v5, v4, v3}, Landroid/content/Intent;->putExtra(Ljava/lang/String;[B)Landroid/content/Intent;

    .line 159
    .line 160
    .line 161
    const-string v3, "Answer"

    .line 162
    .line 163
    invoke-virtual {v5, v3, v6}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Landroid/os/Parcelable;)Landroid/content/Intent;

    .line 164
    .line 165
    .line 166
    const-string v3, "IsFullWidth"

    .line 167
    .line 168
    const/4 v4, 0x0

    .line 169
    invoke-virtual {v5, v3, v4}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Z)Landroid/content/Intent;

    .line 170
    .line 171
    .line 172
    const-string v3, "IgnoreFirstQuestion"

    .line 173
    .line 174
    invoke-virtual {v5, v3, v9}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Z)Landroid/content/Intent;

    .line 175
    .line 176
    .line 177
    if-eqz v10, :cond_4

    .line 178
    .line 179
    const-string v3, "LogoResId"

    .line 180
    .line 181
    invoke-virtual {v5, v3, v10}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/io/Serializable;)Landroid/content/Intent;

    .line 182
    .line 183
    .line 184
    :cond_4
    const-string v3, "IsSubmitting"

    .line 185
    .line 186
    invoke-virtual {v5, v3, v4}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Z)Landroid/content/Intent;

    .line 187
    .line 188
    .line 189
    const-string v3, "SurveyCompletionStyle"

    .line 190
    .line 191
    invoke-virtual {v5, v3, v11}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/io/Serializable;)Landroid/content/Intent;

    .line 192
    .line 193
    .line 194
    const-string v3, "StartingQuestionIndex"

    .line 195
    .line 196
    invoke-virtual {v5, v3, v13}, Landroid/content/Intent;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    .line 197
    .line 198
    .line 199
    const-string v3, "keepNextButtonForLastQuestion"

    .line 200
    .line 201
    invoke-virtual {v5, v3, v14}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Z)Landroid/content/Intent;

    .line 202
    .line 203
    .line 204
    const-string v3, "isCarDisplayFullyReachable"

    .line 205
    .line 206
    invoke-virtual {v5, v3, v15}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Z)Landroid/content/Intent;

    .line 207
    .line 208
    .line 209
    const-string v3, "isCarDisplayRightOfUser"

    .line 210
    .line 211
    invoke-virtual {v5, v3, v1}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Z)Landroid/content/Intent;

    .line 212
    .line 213
    .line 214
    sget-wide v3, Lvrk;->a:J

    .line 215
    .line 216
    invoke-virtual/range {v18 .. v18}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 217
    .line 218
    .line 219
    invoke-virtual {v2, v5, v7}, Landroid/app/Activity;->startActivityForResult(Landroid/content/Intent;I)V

    .line 220
    .line 221
    .line 222
    move/from16 v1, v21

    .line 223
    .line 224
    iput-boolean v1, v0, Lvsi;->r:Z

    .line 225
    .line 226
    iget-object v1, v0, Lvsi;->d:Landroid/content/Context;

    .line 227
    .line 228
    iget-object v2, v0, Lvsi;->k:Ljava/lang/String;

    .line 229
    .line 230
    iget-object v3, v0, Lvsi;->h:Labge;

    .line 231
    .line 232
    iget-object v4, v0, Lvsi;->f:Labfp;

    .line 233
    .line 234
    invoke-static {v4}, Lvrk;->l(Labfp;)Z

    .line 235
    .line 236
    .line 237
    move-result v4

    .line 238
    invoke-direct {v0, v1, v2, v3, v4}, Lvsi;->o(Landroid/content/Context;Ljava/lang/String;Labge;Z)V

    .line 239
    .line 240
    .line 241
    invoke-interface/range {v16 .. v16}, Lvsh;->dismissAllowingStateLoss()V

    .line 242
    .line 243
    .line 244
    return-void
.end method

.method public final i(Landroid/content/Context;Ljava/lang/String;Labge;Z)V
    .locals 1

    .line 1
    iget-object p0, p0, Lvsi;->c:Lvqt;

    .line 2
    .line 3
    const/4 v0, 0x4

    .line 4
    iput v0, p0, Lvqt;->g:I

    .line 5
    .line 6
    new-instance v0, Limy;

    .line 7
    .line 8
    invoke-direct {v0, p1, p2, p3}, Limy;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0, p0, p4}, Limy;->e(Lvqt;Z)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final j(Landroid/content/Context;Ljava/lang/String;Labge;Z)V
    .locals 1

    .line 1
    iget-object p0, p0, Lvsi;->c:Lvqt;

    .line 2
    .line 3
    const/4 v0, 0x6

    .line 4
    iput v0, p0, Lvqt;->g:I

    .line 5
    .line 6
    new-instance v0, Limy;

    .line 7
    .line 8
    invoke-direct {v0, p1, p2, p3}, Limy;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0, p0, p4}, Limy;->e(Lvqt;Z)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final k()V
    .locals 1

    .line 1
    sget-object v0, Lvri;->b:Landroid/content/Context;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lvsi;->b:Lvsh;

    .line 6
    .line 7
    invoke-interface {p0}, Lvsh;->dismissAllowingStateLoss()V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final l(Landroid/view/ViewGroup;)Landroid/view/View;
    .locals 21

    move-object/from16 v0, p0

    .line 1
    iget-object v1, v0, Lvsi;->b:Lvsh;

    invoke-interface {v1}, Lvsh;->getActivity()Landroid/app/Activity;

    move-result-object v2

    iput-object v2, v0, Lvsi;->e:Landroid/app/Activity;

    new-instance v2, Landroid/view/ContextThemeWrapper;

    iget-object v3, v0, Lvsi;->e:Landroid/app/Activity;

    const v4, 0x7f1507cc

    .line 2
    invoke-direct {v2, v3, v4}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    iput-object v2, v0, Lvsi;->d:Landroid/content/Context;

    .line 3
    invoke-virtual {v2}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    move-result-object v2

    const v3, 0x7f150cf9

    const/4 v4, 0x0

    invoke-virtual {v2, v3, v4}, Landroid/content/res/Resources$Theme;->applyStyle(IZ)V

    iget-object v2, v0, Lvsi;->d:Landroid/content/Context;

    const-string v3, "layout_inflater"

    .line 4
    invoke-virtual {v2, v3}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Landroid/view/LayoutInflater;

    .line 5
    invoke-interface {v1}, Lvsh;->getArguments()Landroid/os/Bundle;

    move-result-object v3

    const-string v5, "TriggerId"

    .line 6
    invoke-virtual {v3, v5}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v5

    iput-object v5, v0, Lvsi;->k:Ljava/lang/String;

    .line 7
    const-string v5, "RequestCode"

    const/4 v6, -0x1

    invoke-virtual {v3, v5, v6}, Landroid/os/Bundle;->getInt(Ljava/lang/String;I)I

    move-result v5

    iput v5, v0, Lvsi;->s:I

    const-string v5, "Answer"

    .line 8
    invoke-virtual {v3, v5}, Landroid/os/Bundle;->getParcelable(Ljava/lang/String;)Landroid/os/Parcelable;

    move-result-object v5

    check-cast v5, Lvqt;

    iput-object v5, v0, Lvsi;->c:Lvqt;

    const-string v5, "SurveyActivityClassName"

    .line 9
    invoke-virtual {v3, v5}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v5

    iput-object v5, v0, Lvsi;->v:Ljava/lang/String;

    const-string v5, "SurveyCompletionCode"

    const-class v7, Lvqh;

    .line 10
    invoke-static {v3, v5, v7}, Lbon;->s(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Class;)Ljava/io/Serializable;

    move-result-object v5

    check-cast v5, Lvqh;

    iput-object v5, v0, Lvsi;->u:Lvqh;

    const-string v5, "SurveyPromptCode"

    const-class v7, Lvqi;

    .line 11
    invoke-static {v3, v5, v7}, Lbon;->s(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Class;)Ljava/io/Serializable;

    move-result-object v5

    check-cast v5, Lvqi;

    const-string v7, "keepNextButtonForLastQuestion"

    .line 12
    invoke-virtual {v3, v7}, Landroid/os/Bundle;->getBoolean(Ljava/lang/String;)Z

    move-result v7

    iput-boolean v7, v0, Lvsi;->w:Z

    const-string v7, "isCarDisplayFullyReachable"

    .line 13
    invoke-virtual {v3, v7}, Landroid/os/Bundle;->getBoolean(Ljava/lang/String;)Z

    move-result v7

    iput-boolean v7, v0, Lvsi;->x:Z

    const-string v7, "isCarDisplayRightOfUser"

    .line 14
    invoke-virtual {v3, v7}, Landroid/os/Bundle;->getBoolean(Ljava/lang/String;)Z

    move-result v7

    iput-boolean v7, v0, Lvsi;->y:Z

    sget-object v7, Lvri;->c:Lswj;

    sget-object v7, Lvri;->b:Landroid/content/Context;

    .line 15
    invoke-static {v7}, Labyb;->a(Landroid/content/Context;)Z

    move-result v7

    .line 16
    invoke-static {v7}, Lvri;->b(Z)Z

    move-result v7

    const-string v8, "SurveyPromptDialogDel"

    const-string v9, "SurveySession"

    const-string v10, "SurveyPayload"

    const/4 v11, 0x0

    if-eqz v7, :cond_3

    iput-object v11, v0, Lvsi;->f:Labfp;

    .line 17
    invoke-virtual {v3, v10}, Landroid/os/Bundle;->getByteArray(Ljava/lang/String;)[B

    move-result-object v7

    if-eqz v7, :cond_0

    .line 18
    sget-object v10, Labfp;->a:Labfp;

    invoke-static {v10, v7}, Lvrk;->c(Laayi;[B)Laayi;

    move-result-object v7

    check-cast v7, Labfp;

    iput-object v7, v0, Lvsi;->f:Labfp;

    :cond_0
    iput-object v11, v0, Lvsi;->h:Labge;

    .line 19
    invoke-virtual {v3, v9}, Landroid/os/Bundle;->getByteArray(Ljava/lang/String;)[B

    move-result-object v7

    if-eqz v7, :cond_1

    .line 20
    sget-object v9, Labge;->a:Labge;

    invoke-static {v9, v7}, Lvrk;->c(Laayi;[B)Laayi;

    move-result-object v7

    check-cast v7, Labge;

    iput-object v7, v0, Lvsi;->h:Labge;

    :cond_1
    iget-object v7, v0, Lvsi;->k:Ljava/lang/String;

    if-eqz v7, :cond_2

    iget-object v7, v0, Lvsi;->f:Labfp;

    if-eqz v7, :cond_2

    iget-object v7, v7, Labfp;->g:Laaxu;

    .line 21
    invoke-interface {v7}, Laaxu;->size()I

    move-result v7

    if-eqz v7, :cond_2

    iget-object v7, v0, Lvsi;->c:Lvqt;

    if-eqz v7, :cond_2

    iget-object v7, v0, Lvsi;->h:Labge;

    if-nez v7, :cond_4

    .line 22
    :cond_2
    const-string v0, "Required EXTRAS not found in the intent, bailing out."

    .line 23
    invoke-static {v8, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    return-object v11

    .line 24
    :cond_3
    sget-object v7, Labfp;->a:Labfp;

    invoke-virtual {v3, v10}, Landroid/os/Bundle;->getByteArray(Ljava/lang/String;)[B

    move-result-object v10

    .line 25
    invoke-static {v7, v10}, Lvrk;->c(Laayi;[B)Laayi;

    move-result-object v7

    check-cast v7, Labfp;

    iput-object v7, v0, Lvsi;->f:Labfp;

    .line 26
    sget-object v7, Labge;->a:Labge;

    invoke-virtual {v3, v9}, Landroid/os/Bundle;->getByteArray(Ljava/lang/String;)[B

    move-result-object v9

    .line 27
    invoke-static {v7, v9}, Lvrk;->c(Laayi;[B)Laayi;

    move-result-object v7

    check-cast v7, Labge;

    iput-object v7, v0, Lvsi;->h:Labge;

    .line 28
    :cond_4
    iget-object v7, v0, Lvsi;->f:Labfp;

    const-string v9, "LogoResId"

    .line 29
    invoke-virtual {v3, v9}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    move-result v3

    iget-object v7, v7, Labfp;->e:Labez;

    if-nez v7, :cond_5

    .line 30
    sget-object v7, Labez;->b:Labez;

    :cond_5
    iget v7, v7, Labez;->e:I

    invoke-static {v7}, La;->aw(I)I

    move-result v7

    const/4 v9, 0x1

    if-nez v7, :cond_6

    move v7, v9

    :cond_6
    add-int/lit8 v7, v7, -0x2

    const v10, 0x7f0803ee

    const/4 v12, 0x3

    const/4 v13, 0x2

    if-eq v7, v13, :cond_9

    if-eq v7, v12, :cond_7

    move-object v3, v11

    goto :goto_0

    :cond_7
    if-nez v3, :cond_8

    move v3, v10

    .line 31
    :cond_8
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v3

    goto :goto_0

    .line 32
    :cond_9
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v3

    .line 33
    :goto_0
    iput-object v3, v0, Lvsi;->t:Ljava/lang/Integer;

    iget-object v3, v0, Lvsi;->f:Labfp;

    new-instance v7, Ljava/util/HashMap;

    .line 34
    invoke-direct {v7}, Ljava/util/HashMap;-><init>()V

    iget-object v3, v3, Labfp;->g:Laaxu;

    .line 35
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v3

    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    move-result v10

    if-eqz v10, :cond_d

    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Labfv;

    iget v14, v10, Labfv;->b:I

    and-int/2addr v14, v9

    if-eqz v14, :cond_c

    iget-object v14, v10, Labfv;->k:Labfu;

    if-nez v14, :cond_a

    .line 36
    sget-object v14, Labfu;->a:Labfu;

    :cond_a
    iget-object v14, v14, Labfu;->c:Ljava/lang/String;

    .line 37
    invoke-interface {v7, v14}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    move-result v14

    if-nez v14, :cond_c

    iget-object v14, v10, Labfv;->k:Labfu;

    if-nez v14, :cond_b

    sget-object v14, Labfu;->a:Labfu;

    :cond_b
    iget-object v14, v14, Labfu;->c:Ljava/lang/String;

    iget v10, v10, Labfv;->e:I

    add-int/2addr v10, v6

    .line 38
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v10

    .line 39
    invoke-interface {v7, v14, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    :cond_c
    goto :goto_1

    .line 40
    :cond_d
    invoke-static {v7}, Lwze;->i(Ljava/util/Map;)Lwze;

    move-result-object v3

    sput-object v3, Lvsi;->a:Lwze;

    .line 41
    invoke-interface {v1}, Lvsh;->getShowsDialog()Z

    move-result v3

    if-eqz v3, :cond_e

    .line 42
    invoke-interface {v1}, Lvsh;->getDialog()Landroid/app/Dialog;

    move-result-object v3

    invoke-virtual {v3, v9}, Landroid/app/Dialog;->requestWindowFeature(I)Z

    :cond_e
    iget-object v3, v0, Lvsi;->d:Landroid/content/Context;

    iget-object v6, v0, Lvsi;->k:Ljava/lang/String;

    iget-object v7, v0, Lvsi;->h:Labge;

    iget-object v10, v0, Lvsi;->f:Labfp;

    .line 43
    invoke-static {v10}, Lvrk;->l(Labfp;)Z

    move-result v10

    iget-object v14, v0, Lvsi;->c:Lvqt;

    iput v13, v14, Lvqt;->g:I

    new-instance v15, Limy;

    invoke-direct {v15, v3, v6, v7}, Limy;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 44
    invoke-virtual {v15, v14, v10}, Limy;->e(Lvqt;Z)V

    const v3, 0x7f0e07c6

    move-object/from16 v6, p1

    .line 45
    invoke-virtual {v2, v3, v6, v4}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    move-result-object v2

    iput-object v2, v0, Lvsi;->p:Landroid/view/View;

    const v3, 0x7f0b2947

    .line 46
    invoke-virtual {v2, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v2

    check-cast v2, Lcom/google/android/material/card/MaterialCardView;

    .line 47
    invoke-virtual {v2}, Lcom/google/android/material/card/MaterialCardView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v3

    .line 48
    invoke-virtual {v2}, Lcom/google/android/material/card/MaterialCardView;->getContext()Landroid/content/Context;

    move-result-object v6

    invoke-static {v6}, Lvrc;->a(Landroid/content/Context;)I

    move-result v6

    iput v6, v3, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 49
    invoke-virtual {v2, v3}, Lcom/google/android/material/card/MaterialCardView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    iget-object v2, v0, Lvsi;->p:Landroid/view/View;

    const v3, 0x7f0b2948

    .line 50
    invoke-virtual {v2, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v2

    check-cast v2, Landroidx/core/widget/NestedScrollView;

    .line 51
    invoke-virtual {v2}, Landroidx/core/widget/NestedScrollView;->getContext()Landroid/content/Context;

    move-result-object v3

    invoke-static {v3}, Lvrc;->d(Landroid/content/Context;)Z

    move-result v3

    if-eqz v3, :cond_10

    .line 52
    invoke-virtual {v2}, Landroidx/core/widget/NestedScrollView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v3

    check-cast v3, Landroid/widget/FrameLayout$LayoutParams;

    iget-boolean v6, v0, Lvsi;->y:Z

    if-eq v9, v6, :cond_f

    const/16 v6, 0x55

    goto :goto_2

    :cond_f
    const/16 v6, 0x53

    .line 53
    :goto_2
    iput v6, v3, Landroid/widget/FrameLayout$LayoutParams;->gravity:I

    .line 54
    invoke-virtual {v2, v3}, Landroidx/core/widget/NestedScrollView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 55
    :cond_10
    iget-object v2, v0, Lvsi;->p:Landroid/view/View;

    const v3, 0x7f0b2943

    .line 56
    invoke-virtual {v2, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v2

    check-cast v2, Landroid/view/ViewGroup;

    iput-object v2, v0, Lvsi;->q:Landroid/view/ViewGroup;

    iget-object v2, v0, Lvsi;->t:Ljava/lang/Integer;

    iget-object v3, v0, Lvsi;->p:Landroid/view/View;

    const v6, 0x7f0b2944

    .line 57
    invoke-virtual {v3, v6}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v3

    check-cast v3, Landroid/widget/ImageView;

    .line 58
    invoke-static {v3, v2}, Lvrc;->c(Landroid/widget/ImageView;Ljava/lang/Integer;)V

    iget-object v2, v0, Lvsi;->c:Lvqt;

    if-eqz v2, :cond_11

    iget-object v2, v2, Lvqt;->b:Ljava/lang/String;

    .line 59
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v2

    if-nez v2, :cond_11

    .line 60
    iget-object v2, v0, Lvsi;->c:Lvqt;

    iget-object v2, v2, Lvqt;->b:Ljava/lang/String;

    goto :goto_3

    :cond_11
    move-object v2, v11

    .line 61
    :goto_3
    sget-object v3, Lvri;->c:Lswj;

    sget-object v3, Lvri;->b:Landroid/content/Context;

    .line 62
    invoke-static {v3}, Labyf;->a(Landroid/content/Context;)Z

    move-result v3

    .line 63
    invoke-static {v3}, Lvri;->c(Z)Z

    move-result v3

    if-eqz v3, :cond_12

    sget-object v3, Lvqi;->a:Lvqi;

    if-ne v5, v3, :cond_12

    .line 64
    invoke-virtual {v0}, Lvsi;->h()V

    iget-object v11, v0, Lvsi;->p:Landroid/view/View;

    return-object v11

    .line 65
    :cond_12
    invoke-static {}, Lvri;->d()Z

    move-result v3

    if-eqz v3, :cond_13

    .line 66
    invoke-virtual {v0}, Lvsi;->a()Lvqs;

    move-result-object v3

    if-eqz v3, :cond_14

    sget-object v5, Lswj;->a:Lacjv;

    .line 67
    invoke-virtual {v5, v3}, Lacjv;->k(Lvqs;)V

    goto :goto_4

    .line 68
    :cond_13
    sget-object v3, Lswj;->a:Lacjv;

    .line 69
    invoke-virtual {v3}, Lacjv;->j()V

    .line 70
    :cond_14
    :goto_4
    iget-object v3, v0, Lvsi;->f:Labfp;

    iget-object v3, v3, Labfp;->c:Labfl;

    if-nez v3, :cond_15

    .line 71
    sget-object v3, Labfl;->a:Labfl;

    :cond_15
    iget-boolean v3, v3, Labfl;->b:Z

    const/16 v5, 0xf

    const/16 v6, 0xe

    const/4 v7, 0x4

    const v10, 0x7f0b2930

    if-eqz v3, :cond_17

    iput-boolean v4, v0, Lvsi;->j:Z

    iget-object v3, v0, Lvsi;->p:Landroid/view/View;

    iget-object v4, v0, Lvsi;->f:Labfp;

    iget-object v4, v4, Labfp;->c:Labfl;

    if-nez v4, :cond_16

    sget-object v4, Labfl;->a:Labfl;

    :cond_16
    iget-object v4, v4, Labfl;->c:Ljava/lang/String;

    .line 72
    invoke-static {v3, v4}, Lvsi;->q(Landroid/view/View;Ljava/lang/String;)V

    new-instance v3, Lvrq;

    iget-object v4, v0, Lvsi;->d:Landroid/content/Context;

    .line 73
    invoke-direct {v3, v4}, Lvrq;-><init>(Landroid/content/Context;)V

    iput-object v3, v0, Lvsi;->i:Lvrq;

    new-instance v4, Lrao;

    invoke-direct {v4, v0, v6}, Lrao;-><init>(Ljava/lang/Object;I)V

    iget-object v3, v3, Lvrq;->a:Landroid/widget/Button;

    .line 74
    invoke-virtual {v3, v4}, Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    iget-object v3, v0, Lvsi;->i:Lvrq;

    new-instance v4, Lrao;

    invoke-direct {v4, v0, v5}, Lrao;-><init>(Ljava/lang/Object;I)V

    iget-object v3, v3, Lvrq;->b:Landroid/widget/Button;

    .line 75
    invoke-virtual {v3, v4}, Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    iget-object v3, v0, Lvsi;->q:Landroid/view/ViewGroup;

    iget-object v4, v0, Lvsi;->i:Lvrq;

    .line 76
    invoke-virtual {v3, v4}, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V

    iget-object v3, v0, Lvsi;->p:Landroid/view/View;

    .line 77
    invoke-virtual {v3, v10}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v3

    check-cast v3, Landroid/widget/ImageButton;

    iget-object v4, v0, Lvsi;->d:Landroid/content/Context;

    .line 78
    invoke-static {v4}, Lswj;->v(Landroid/content/Context;)Landroid/graphics/drawable/Drawable;

    move-result-object v4

    .line 79
    invoke-virtual {v3, v4}, Landroid/widget/ImageButton;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    new-instance v4, Looy;

    const/16 v5, 0xd

    invoke-direct {v4, v0, v2, v5, v11}, Looy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 80
    invoke-virtual {v3, v4}, Landroid/widget/ImageButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    goto/16 :goto_a

    .line 81
    :cond_17
    iput-boolean v9, v0, Lvsi;->j:Z

    iget-object v3, v0, Lvsi;->f:Labfp;

    iget-object v3, v3, Labfp;->g:Laaxu;

    .line 82
    invoke-interface {v3, v4}, Laaxu;->get(I)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Labfv;

    iget-object v14, v0, Lvsi;->p:Landroid/view/View;

    iget-object v15, v3, Labfv;->g:Ljava/lang/String;

    .line 83
    invoke-virtual {v15}, Ljava/lang/String;->isEmpty()Z

    move-result v15

    if-eqz v15, :cond_18

    iget-object v15, v3, Labfv;->f:Ljava/lang/String;

    goto :goto_5

    .line 84
    :cond_18
    iget-object v15, v3, Labfv;->g:Ljava/lang/String;

    .line 85
    :goto_5
    invoke-static {v14, v15}, Lvsi;->q(Landroid/view/View;Ljava/lang/String;)V

    iget v3, v3, Labfv;->i:I

    invoke-static {v3}, La;->aD(I)I

    move-result v3

    if-nez v3, :cond_19

    move v3, v9

    :cond_19
    add-int/lit8 v3, v3, -0x2

    if-eq v3, v9, :cond_20

    const/4 v6, 0x7

    const/4 v14, 0x5

    if-eq v3, v13, :cond_1e

    if-eq v3, v12, :cond_1c

    if-eq v3, v7, :cond_1a

    const-string v3, "Error, unknown question type encountered."

    .line 86
    invoke-static {v8, v3}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    goto/16 :goto_a

    .line 87
    :cond_1a
    new-instance v3, Lvqu;

    invoke-direct {v3}, Lvqu;-><init>()V

    iput-object v3, v0, Lvsi;->g:Lvqu;

    .line 88
    invoke-virtual {v3}, Lvqu;->b()V

    iget-object v3, v0, Lvsi;->f:Labfp;

    iget-object v3, v3, Labfp;->g:Laaxu;

    .line 89
    invoke-interface {v3, v4}, Laaxu;->get(I)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Labfv;

    new-instance v8, Lvsb;

    iget-object v14, v0, Lvsi;->d:Landroid/content/Context;

    .line 90
    invoke-direct {v8, v14}, Lvsb;-><init>(Landroid/content/Context;)V

    iget v14, v3, Labfv;->c:I

    if-ne v14, v6, :cond_1b

    iget-object v6, v3, Labfv;->d:Ljava/lang/Object;

    .line 91
    check-cast v6, Labfo;

    goto :goto_6

    .line 92
    :cond_1b
    sget-object v6, Labfo;->a:Labfo;

    .line 93
    :goto_6
    invoke-virtual {v8, v6}, Lvsb;->a(Labfo;)V

    new-instance v6, Lvsf;

    invoke-direct {v6, v0, v4}, Lvsf;-><init>(Ljava/lang/Object;I)V

    iput-object v6, v8, Lvsb;->a:Lvsa;

    iget-object v4, v0, Lvsi;->q:Landroid/view/ViewGroup;

    .line 94
    invoke-virtual {v4, v8}, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V

    .line 95
    invoke-direct {v0}, Lvsi;->n()V

    .line 96
    invoke-virtual {v0, v9}, Lvsi;->f(Z)V

    new-instance v4, Looy;

    invoke-direct {v4, v0, v3, v5, v11}, Looy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 97
    invoke-direct {v0, v4, v2}, Lvsi;->m(Landroid/view/View$OnClickListener;Ljava/lang/String;)V

    iget-object v3, v0, Lvsi;->p:Landroid/view/View;

    .line 98
    invoke-virtual {v3, v10}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v3

    check-cast v3, Landroid/widget/ImageButton;

    iget-object v4, v0, Lvsi;->d:Landroid/content/Context;

    .line 99
    invoke-static {v4}, Lswj;->v(Landroid/content/Context;)Landroid/graphics/drawable/Drawable;

    move-result-object v4

    .line 100
    invoke-virtual {v3, v4}, Landroid/widget/ImageButton;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    new-instance v4, Looy;

    const/16 v5, 0x10

    invoke-direct {v4, v0, v2, v5, v11}, Looy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 101
    invoke-virtual {v3, v4}, Landroid/widget/ImageButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    goto/16 :goto_a

    .line 102
    :cond_1c
    new-instance v3, Lvqu;

    invoke-direct {v3}, Lvqu;-><init>()V

    iput-object v3, v0, Lvsi;->g:Lvqu;

    .line 103
    invoke-virtual {v3}, Lvqu;->b()V

    iget-object v3, v0, Lvsi;->f:Labfp;

    iget-object v3, v3, Labfp;->g:Laaxu;

    .line 104
    invoke-interface {v3, v4}, Laaxu;->get(I)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Labfv;

    .line 105
    new-instance v4, Lvsq;

    iget-object v5, v0, Lvsi;->d:Landroid/content/Context;

    invoke-direct {v4, v5}, Lvsq;-><init>(Landroid/content/Context;)V

    iget v5, v3, Labfv;->c:I

    const/4 v6, 0x6

    if-ne v5, v6, :cond_1d

    iget-object v5, v3, Labfv;->d:Ljava/lang/Object;

    .line 106
    check-cast v5, Labfx;

    goto :goto_7

    .line 107
    :cond_1d
    sget-object v5, Labfx;->a:Labfx;

    .line 108
    :goto_7
    invoke-virtual {v4, v5}, Lvsq;->e(Labfx;)V

    new-instance v5, Lvsd;

    invoke-direct {v5, v0, v3}, Lvsd;-><init>(Lvsi;Labfv;)V

    iput-object v5, v4, Lvsq;->a:Lvsp;

    iget-object v3, v0, Lvsi;->q:Landroid/view/ViewGroup;

    .line 109
    invoke-virtual {v3, v4}, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V

    .line 110
    invoke-direct {v0}, Lvsi;->n()V

    iget-object v3, v0, Lvsi;->q:Landroid/view/ViewGroup;

    const v5, 0x7f0b293b

    .line 111
    invoke-virtual {v3, v5}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    move-result-object v3

    const/16 v5, 0x8

    invoke-virtual {v3, v5}, Landroid/view/View;->setVisibility(I)V

    iget-object v3, v0, Lvsi;->p:Landroid/view/View;

    .line 112
    invoke-virtual {v3, v10}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v3

    check-cast v3, Landroid/widget/ImageButton;

    iget-object v5, v0, Lvsi;->d:Landroid/content/Context;

    .line 113
    invoke-static {v5}, Lswj;->v(Landroid/content/Context;)Landroid/graphics/drawable/Drawable;

    move-result-object v5

    .line 114
    invoke-virtual {v3, v5}, Landroid/widget/ImageButton;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    new-instance v5, Lnkz;

    invoke-direct {v5, v0, v4, v2, v14}, Lnkz;-><init>(Lvsi;Landroid/widget/LinearLayout;Ljava/lang/String;I)V

    .line 115
    invoke-virtual {v3, v5}, Landroid/widget/ImageButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    goto/16 :goto_a

    .line 116
    :cond_1e
    new-instance v3, Lvqu;

    invoke-direct {v3}, Lvqu;-><init>()V

    iput-object v3, v0, Lvsi;->g:Lvqu;

    .line 117
    invoke-virtual {v3}, Lvqu;->b()V

    iget-object v3, v0, Lvsi;->f:Labfp;

    iget-object v3, v3, Labfp;->g:Laaxu;

    .line 118
    invoke-interface {v3, v4}, Laaxu;->get(I)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Labfv;

    new-instance v5, Lvrv;

    iget-object v8, v0, Lvsi;->d:Landroid/content/Context;

    .line 119
    invoke-direct {v5, v8}, Lvrv;-><init>(Landroid/content/Context;)V

    new-instance v8, Lvsg;

    invoke-direct {v8, v0, v4}, Lvsg;-><init>(Ljava/lang/Object;I)V

    iput-object v8, v5, Lvrv;->c:Lvru;

    iget v4, v3, Labfv;->c:I

    if-ne v4, v14, :cond_1f

    iget-object v4, v3, Labfv;->d:Ljava/lang/Object;

    .line 120
    check-cast v4, Labfn;

    goto :goto_8

    .line 121
    :cond_1f
    sget-object v4, Labfn;->a:Labfn;

    .line 122
    :goto_8
    invoke-virtual {v5, v4, v11}, Lvrv;->a(Labfn;[Z)V

    iget-object v4, v0, Lvsi;->q:Landroid/view/ViewGroup;

    .line 123
    invoke-virtual {v4, v5}, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V

    .line 124
    invoke-direct {v0}, Lvsi;->n()V

    new-instance v4, Looy;

    const/16 v8, 0x11

    invoke-direct {v4, v0, v3, v8, v11}, Looy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 125
    invoke-direct {v0, v4, v2}, Lvsi;->m(Landroid/view/View$OnClickListener;Ljava/lang/String;)V

    iget-object v3, v0, Lvsi;->p:Landroid/view/View;

    .line 126
    invoke-virtual {v3, v10}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v3

    check-cast v3, Landroid/widget/ImageButton;

    iget-object v4, v0, Lvsi;->d:Landroid/content/Context;

    .line 127
    invoke-static {v4}, Lswj;->v(Landroid/content/Context;)Landroid/graphics/drawable/Drawable;

    move-result-object v4

    .line 128
    invoke-virtual {v3, v4}, Landroid/widget/ImageButton;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    new-instance v4, Lnkz;

    invoke-direct {v4, v0, v5, v2, v6}, Lnkz;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 129
    invoke-virtual {v3, v4}, Landroid/widget/ImageButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    goto :goto_a

    .line 130
    :cond_20
    new-instance v3, Lvqu;

    invoke-direct {v3}, Lvqu;-><init>()V

    iput-object v3, v0, Lvsi;->g:Lvqu;

    .line 131
    invoke-virtual {v3}, Lvqu;->b()V

    iget-object v3, v0, Lvsi;->f:Labfp;

    iget-object v3, v3, Labfp;->g:Laaxu;

    .line 132
    invoke-interface {v3, v4}, Laaxu;->get(I)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Labfv;

    .line 133
    new-instance v4, Lvta;

    iget-object v5, v0, Lvsi;->d:Landroid/content/Context;

    invoke-direct {v4, v5}, Lvta;-><init>(Landroid/content/Context;)V

    new-instance v5, Lvse;

    invoke-direct {v5, v0, v3}, Lvse;-><init>(Lvsi;Labfv;)V

    iput-object v5, v4, Lvta;->a:Lvsz;

    iget v5, v3, Labfv;->c:I

    if-ne v5, v7, :cond_21

    iget-object v5, v3, Labfv;->d:Ljava/lang/Object;

    .line 134
    check-cast v5, Labgf;

    goto :goto_9

    .line 135
    :cond_21
    sget-object v5, Labgf;->a:Labgf;

    .line 136
    :goto_9
    invoke-virtual {v4, v5}, Lvta;->a(Labgf;)V

    iget-object v5, v0, Lvsi;->q:Landroid/view/ViewGroup;

    .line 137
    invoke-virtual {v5, v4}, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V

    .line 138
    invoke-direct {v0}, Lvsi;->n()V

    new-instance v5, Looy;

    invoke-direct {v5, v0, v3, v6, v11}, Looy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 139
    invoke-direct {v0, v5, v2}, Lvsi;->m(Landroid/view/View$OnClickListener;Ljava/lang/String;)V

    iget-object v3, v0, Lvsi;->p:Landroid/view/View;

    .line 140
    invoke-virtual {v3, v10}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v3

    check-cast v3, Landroid/widget/ImageButton;

    iget-object v5, v0, Lvsi;->d:Landroid/content/Context;

    .line 141
    invoke-static {v5}, Lswj;->v(Landroid/content/Context;)Landroid/graphics/drawable/Drawable;

    move-result-object v5

    .line 142
    invoke-virtual {v3, v5}, Landroid/widget/ImageButton;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    new-instance v5, Lnkz;

    invoke-direct {v5, v0, v4, v2, v7}, Lnkz;-><init>(Lvsi;Landroid/widget/LinearLayout;Ljava/lang/String;I)V

    .line 143
    invoke-virtual {v3, v5}, Landroid/widget/ImageButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 144
    :goto_a
    new-instance v3, Lvtd;

    invoke-direct {v3, v0, v2, v9}, Lvtd;-><init>(Ljava/lang/Object;Ljava/lang/String;I)V

    iget-object v4, v0, Lvsi;->f:Labfp;

    iget-object v4, v4, Labfp;->i:Labfm;

    if-nez v4, :cond_22

    .line 145
    sget-object v4, Labfm;->a:Labfm;

    :cond_22
    iget v4, v4, Labfm;->b:I

    and-int/2addr v4, v9

    if-eqz v4, :cond_25

    iget-object v4, v0, Lvsi;->f:Labfp;

    iget-object v4, v4, Labfp;->i:Labfm;

    if-nez v4, :cond_23

    sget-object v4, Labfm;->a:Labfm;

    :cond_23
    iget-object v4, v4, Labfm;->c:Ljava/lang/String;

    .line 146
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    move-result v4

    if-lez v4, :cond_25

    iget-object v4, v0, Lvsi;->f:Labfp;

    iget-object v4, v4, Labfp;->i:Labfm;

    if-nez v4, :cond_24

    sget-object v4, Labfm;->a:Labfm;

    :cond_24
    iget-object v4, v4, Labfm;->c:Ljava/lang/String;

    move-object/from16 v17, v4

    goto :goto_b

    :cond_25
    move-object/from16 v17, v11

    :goto_b
    iget-object v4, v0, Lvsi;->f:Labfp;

    iget-object v4, v4, Labfp;->i:Labfm;

    if-nez v4, :cond_26

    sget-object v5, Labfm;->a:Labfm;

    goto :goto_c

    :cond_26
    move-object v5, v4

    :goto_c
    iget v5, v5, Labfm;->b:I

    and-int/2addr v5, v13

    if-eqz v5, :cond_29

    if-nez v4, :cond_27

    sget-object v4, Labfm;->a:Labfm;

    :cond_27
    iget-object v4, v4, Labfm;->d:Ljava/lang/String;

    .line 147
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    move-result v4

    if-lez v4, :cond_29

    iget-object v4, v0, Lvsi;->f:Labfp;

    iget-object v4, v4, Labfp;->i:Labfm;

    if-nez v4, :cond_28

    sget-object v4, Labfm;->a:Labfm;

    :cond_28
    iget-object v4, v4, Labfm;->d:Ljava/lang/String;

    move-object/from16 v18, v4

    goto :goto_d

    :cond_29
    move-object/from16 v18, v11

    :goto_d
    iget-object v4, v0, Lvsi;->f:Labfp;

    iget-object v4, v4, Labfp;->i:Labfm;

    if-nez v4, :cond_2a

    sget-object v5, Labfm;->a:Labfm;

    goto :goto_e

    :cond_2a
    move-object v5, v4

    :goto_e
    iget v5, v5, Labfm;->b:I

    and-int/2addr v5, v7

    if-eqz v5, :cond_2d

    if-nez v4, :cond_2b

    sget-object v4, Labfm;->a:Labfm;

    :cond_2b
    iget-object v4, v4, Labfm;->e:Ljava/lang/String;

    .line 148
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    move-result v4

    if-lez v4, :cond_2d

    iget-object v4, v0, Lvsi;->f:Labfp;

    iget-object v4, v4, Labfp;->i:Labfm;

    if-nez v4, :cond_2c

    sget-object v4, Labfm;->a:Labfm;

    :cond_2c
    iget-object v11, v4, Labfm;->e:Ljava/lang/String;

    :cond_2d
    move-object/from16 v19, v11

    .line 149
    invoke-interface {v1}, Lvsh;->getActivity()Landroid/app/Activity;

    move-result-object v14

    iget-object v1, v0, Lvsi;->p:Landroid/view/View;

    const v4, 0x7f0b2936

    .line 150
    invoke-virtual {v1, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    move-result-object v1

    move-object v15, v1

    check-cast v15, Landroid/widget/TextView;

    move-object/from16 v16, v2

    move-object/from16 v20, v3

    .line 151
    invoke-static/range {v14 .. v20}, Lswj;->s(Landroid/app/Activity;Landroid/widget/TextView;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lvrg;)V

    iget-object v1, v0, Lvsi;->p:Landroid/view/View;

    new-instance v2, Liww;

    invoke-direct {v2, v0, v12}, Liww;-><init>(Ljava/lang/Object;I)V

    .line 152
    invoke-virtual {v1, v2}, Landroid/view/View;->setOnKeyListener(Landroid/view/View$OnKeyListener;)V

    iget-object v1, v0, Lvsi;->p:Landroid/view/View;

    new-instance v2, Ldtb;

    const/16 v3, 0xb

    invoke-direct {v2, v3}, Ldtb;-><init>(I)V

    .line 153
    invoke-virtual {v1, v2}, Landroid/view/View;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    iget-object v11, v0, Lvsi;->p:Landroid/view/View;

    return-object v11
.end method
