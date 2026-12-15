.class public final Ligb;
.super Lojv;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lphq;

.field public final c:Lycf;

.field public final d:Lqzm;

.field public e:Lwyx;

.field public f:Lxaf;

.field public g:Lj$/util/Optional;

.field public h:Lycb;

.field private final i:Lpvx;

.field private final j:Lojl;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/languagepromo/NewLanguagePromptExtension"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ligb;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lphq;Lqhw;Lycf;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lifz;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, p0, v1}, Lifz;-><init>(Ljava/lang/Object;I)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Ligb;->j:Lojl;

    .line 11
    .line 12
    iput-object p2, p0, Ligb;->b:Lphq;

    .line 13
    .line 14
    iput-object p4, p0, Ligb;->c:Lycf;

    .line 15
    .line 16
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    iput-object p1, p0, Ligb;->d:Lqzm;

    .line 21
    .line 22
    new-instance p1, Liga;

    .line 23
    .line 24
    invoke-direct {p1, p0, p3}, Liga;-><init>(Ligb;Lqhw;)V

    .line 25
    .line 26
    .line 27
    iput-object p1, p0, Ligb;->i:Lpvx;

    .line 28
    .line 29
    return-void
.end method


# virtual methods
.method public final c()V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, p0, Ligb;->j:Lojl;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Loki;->ak(Lojl;)V

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Ligb;->g:Lj$/util/Optional;

    .line 11
    .line 12
    const/4 v1, 0x1

    .line 13
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    if-ne v1, v2, :cond_0

    .line 18
    .line 19
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    check-cast v0, Lify;

    .line 24
    .line 25
    const/4 v1, 0x0

    .line 26
    invoke-virtual {v0, v1}, Lify;->a(Z)V

    .line 27
    .line 28
    .line 29
    :cond_0
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    invoke-virtual {v0}, Loki;->A()Lpvz;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    iget-object p0, p0, Ligb;->i:Lpvx;

    .line 38
    .line 39
    sget-object v1, Lqgi;->b:Lqgi;

    .line 40
    .line 41
    check-cast v0, Lpwo;

    .line 42
    .line 43
    const/4 v2, 0x0

    .line 44
    invoke-virtual {v0, v2, v1, p0}, Lpwo;->C(Lqge;Lqgi;Lpvx;)V

    .line 45
    .line 46
    .line 47
    return-void
.end method

.method public final e(Lwyx;)Lxaf;
    .locals 5

    .line 1
    new-instance v0, Lxad;

    .line 2
    .line 3
    invoke-direct {v0}, Lxad;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    const/4 v2, 0x0

    .line 11
    :goto_0
    if-ge v2, v1, :cond_1

    .line 12
    .line 13
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    check-cast v3, Lpho;

    .line 18
    .line 19
    iget-object v4, p0, Ligb;->b:Lphq;

    .line 20
    .line 21
    invoke-interface {v4, v3}, Lphq;->t(Lpho;)Z

    .line 22
    .line 23
    .line 24
    move-result v4

    .line 25
    if-nez v4, :cond_0

    .line 26
    .line 27
    invoke-interface {v3}, Lpho;->i()Lskw;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    invoke-virtual {v0, v3}, Lxad;->h(Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_1
    invoke-virtual {v0}, Lxad;->g()Lxaf;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    return-object p0
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 7

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Ligb;->h:Lycb;

    .line 3
    .line 4
    sget-object v0, Lrjb;->b:Lqpc;

    .line 5
    .line 6
    invoke-static {v0}, Lqpg;->f(Lqpc;)Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    const/4 v1, 0x0

    .line 11
    const-string v2, "onActivate"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/languagepromo/NewLanguagePromptExtension"

    .line 14
    .line 15
    const-string v4, "NewLanguagePromptExtension.java"

    .line 16
    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    sget-object p0, Ligb;->a:Lxhg;

    .line 20
    .line 21
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const/16 p1, 0xb9

    .line 28
    .line 29
    invoke-interface {p0, v3, v2, p1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    check-cast p0, Lxhd;

    .line 34
    .line 35
    const-string p1, "Not activated NewLanguagePromptExtension: device locked."

    .line 36
    .line 37
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_0
    invoke-static {p2}, Lodi;->L(Landroid/view/inputmethod/EditorInfo;)Z

    .line 42
    .line 43
    .line 44
    move-result v0

    .line 45
    if-nez v0, :cond_1

    .line 46
    .line 47
    sget-object p0, Ligb;->a:Lxhg;

    .line 48
    .line 49
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    check-cast p0, Lxhd;

    .line 54
    .line 55
    const/16 p1, 0xbd

    .line 56
    .line 57
    invoke-interface {p0, v3, v2, p1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    check-cast p0, Lxhd;

    .line 62
    .line 63
    const-string p1, "Not activated NewLanguagePromptExtension: not a normal text input box."

    .line 64
    .line 65
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    goto :goto_0

    .line 69
    :cond_1
    iget-object v0, p0, Ligb;->d:Lqzm;

    .line 70
    .line 71
    const v5, 0x7f140a82

    .line 72
    .line 73
    .line 74
    const/4 v6, 0x1

    .line 75
    invoke-virtual {v0, v5, v6}, Lcgm;->x(IZ)Z

    .line 76
    .line 77
    .line 78
    move-result v0

    .line 79
    if-nez v0, :cond_2

    .line 80
    .line 81
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    invoke-static {v0}, Lroc;->a(Landroid/content/Context;)Z

    .line 86
    .line 87
    .line 88
    move-result v0

    .line 89
    if-nez v0, :cond_2

    .line 90
    .line 91
    sget-object p0, Ligb;->a:Lxhg;

    .line 92
    .line 93
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    check-cast p0, Lxhd;

    .line 98
    .line 99
    const/16 p1, 0xc2

    .line 100
    .line 101
    invoke-interface {p0, v3, v2, p1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    check-cast p0, Lxhd;

    .line 106
    .line 107
    const-string p1, "Not activated NewLanguagePromptExtension: both the Gboard globe key and the system globe key are disabled."

    .line 108
    .line 109
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    goto :goto_0

    .line 113
    :cond_2
    invoke-super/range {p0 .. p5}, Lojv;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z

    .line 114
    .line 115
    .line 116
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 117
    .line 118
    .line 119
    move-result-object p1

    .line 120
    iget-object p0, p0, Ligb;->j:Lojl;

    .line 121
    .line 122
    const/16 p2, 0x63

    .line 123
    .line 124
    invoke-virtual {p1, p0, p2}, Loki;->Y(Lojl;I)V

    .line 125
    .line 126
    .line 127
    move v1, v6

    .line 128
    :goto_0
    return v1
.end method

.method public final hp()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, p0, Ligb;->j:Lojl;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Loki;->ak(Lojl;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0}, Ligb;->t()V

    .line 11
    .line 12
    .line 13
    invoke-super {p0}, Lojv;->hp()V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final if()V
    .locals 2

    .line 1
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iput-object v0, p0, Ligb;->g:Lj$/util/Optional;

    .line 6
    .line 7
    invoke-static {}, Lphn;->a()Lwyx;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    iput-object v0, p0, Ligb;->e:Lwyx;

    .line 12
    .line 13
    invoke-virtual {p0, v0}, Ligb;->e(Lwyx;)Lxaf;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    iput-object v0, p0, Ligb;->f:Lxaf;

    .line 18
    .line 19
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    invoke-virtual {v0}, Loki;->A()Lpvz;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sget-object v1, Lqgi;->b:Lqgi;

    .line 28
    .line 29
    iget-object p0, p0, Ligb;->i:Lpvx;

    .line 30
    .line 31
    invoke-interface {v0, v1, p0}, Lpvz;->h(Lqgi;Lpvx;)Z

    .line 32
    .line 33
    .line 34
    return-void
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final t()V
    .locals 2

    .line 1
    iget-object v0, p0, Ligb;->h:Lycb;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Ligb;->h:Lycb;

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 15
    .line 16
    .line 17
    :cond_0
    const/4 v0, 0x0

    .line 18
    iput-object v0, p0, Ligb;->h:Lycb;

    .line 19
    .line 20
    :cond_1
    return-void
.end method
