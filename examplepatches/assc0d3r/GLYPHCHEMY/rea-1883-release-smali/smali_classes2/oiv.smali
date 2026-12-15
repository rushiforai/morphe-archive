.class public Loiv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Loiw;

.field public final c:Landroid/content/Context;

.field public final d:Landroid/view/View;

.field public e:Loiy;

.field public final f:Logv;

.field private final g:Loiz;

.field private final h:Lodu;

.field private final i:Loia;

.field private final j:Lohs;

.field private final k:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/emoji/widget/EmojiListHolderController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Loiv;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Loiz;Landroid/view/View;Loiw;ILjava/util/function/Supplier;ZZLoix;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/view/ContextThemeWrapper;

    .line 5
    .line 6
    invoke-interface {p1}, Loiz;->getContext()Landroid/content/Context;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-direct {v0, v1, p4}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    .line 11
    .line 12
    .line 13
    iput-object v0, p0, Loiv;->c:Landroid/content/Context;

    .line 14
    .line 15
    iput-object p1, p0, Loiv;->g:Loiz;

    .line 16
    .line 17
    iput-object p2, p0, Loiv;->d:Landroid/view/View;

    .line 18
    .line 19
    iput-object p3, p0, Loiv;->b:Loiw;

    .line 20
    .line 21
    const/4 p2, 0x1

    .line 22
    invoke-interface {p1, p2, p5}, Loiz;->e(ZLjava/util/function/Supplier;)V

    .line 23
    .line 24
    .line 25
    iput-boolean p6, p0, Loiv;->k:Z

    .line 26
    .line 27
    const/4 p4, 0x0

    .line 28
    if-eqz p6, :cond_0

    .line 29
    .line 30
    if-eqz p7, :cond_0

    .line 31
    .line 32
    move p4, p2

    .line 33
    :cond_0
    invoke-interface {p1, p4}, Loiz;->g(Z)V

    .line 34
    .line 35
    .line 36
    invoke-static {}, Loia;->a()Loia;

    .line 37
    .line 38
    .line 39
    move-result-object p4

    .line 40
    iput-object p4, p0, Loiv;->i:Loia;

    .line 41
    .line 42
    new-instance p4, Lodu;

    .line 43
    .line 44
    invoke-direct {p4, v0}, Lodu;-><init>(Landroid/content/Context;)V

    .line 45
    .line 46
    .line 47
    iput-object p4, p0, Loiv;->h:Lodu;

    .line 48
    .line 49
    sget-object p4, Lohu;->instance:Lohu;

    .line 50
    .line 51
    iget-object p4, p4, Lohu;->i:Lohs;

    .line 52
    .line 53
    iput-object p4, p0, Loiv;->j:Lohs;

    .line 54
    .line 55
    new-instance p4, Lnwq;

    .line 56
    .line 57
    const/16 p5, 0xb

    .line 58
    .line 59
    invoke-direct {p4, p3, p5}, Lnwq;-><init>(Ljava/lang/Object;I)V

    .line 60
    .line 61
    .line 62
    iget-object p3, p8, Loix;->a:Logv;

    .line 63
    .line 64
    iput-object p3, p0, Loiv;->f:Logv;

    .line 65
    .line 66
    iput-boolean p2, p3, Logv;->d:Z

    .line 67
    .line 68
    iput-object p4, p3, Logv;->c:Landroid/view/View$OnClickListener;

    .line 69
    .line 70
    new-instance p2, Lofo;

    .line 71
    .line 72
    const/4 p3, 0x3

    .line 73
    invoke-direct {p2, p0, p3}, Lofo;-><init>(Loiv;I)V

    .line 74
    .line 75
    .line 76
    invoke-interface {p1, p2}, Loiz;->f(Loiq;)V

    .line 77
    .line 78
    .line 79
    invoke-static {v0}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    invoke-interface {p1, p0}, Loiz;->h(Landroid/view/LayoutInflater;)V

    .line 84
    .line 85
    .line 86
    return-void
.end method


# virtual methods
.method public a()V
    .locals 2

    .line 1
    iget-object p0, p0, Loiv;->c:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {p0}, Lmrb;->b(Landroid/content/Context;)Lmrb;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const v1, 0x7f1401ae

    .line 8
    .line 9
    .line 10
    invoke-virtual {v0, p0, v1}, Lmrb;->e(Landroid/content/Context;I)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public b()V
    .locals 2

    .line 1
    iget-object p0, p0, Loiv;->c:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {p0}, Lmrb;->b(Landroid/content/Context;)Lmrb;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const v1, 0x7f140859

    .line 8
    .line 9
    .line 10
    invoke-virtual {v0, p0, v1}, Lmrb;->e(Landroid/content/Context;I)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final c()V
    .locals 1

    .line 1
    iget-object v0, p0, Loiv;->f:Logv;

    .line 2
    .line 3
    invoke-virtual {v0}, Logv;->b()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Loiv;->a()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final close()V
    .locals 0

    .line 1
    iget-object p0, p0, Loiv;->f:Logv;

    .line 2
    .line 3
    invoke-virtual {p0}, Logv;->a()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final d(Ljava/util/List;)V
    .locals 8

    .line 1
    iget-object v0, p0, Loiv;->f:Logv;

    .line 2
    .line 3
    invoke-virtual {v0}, Logv;->b()V

    .line 4
    .line 5
    .line 6
    if-eqz p1, :cond_5

    .line 7
    .line 8
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-nez v0, :cond_5

    .line 13
    .line 14
    new-instance v0, Lwys;

    .line 15
    .line 16
    const/4 v1, 0x4

    .line 17
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 18
    .line 19
    .line 20
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    const/4 v1, 0x0

    .line 25
    move v2, v1

    .line 26
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 27
    .line 28
    .line 29
    move-result v3

    .line 30
    if-eqz v3, :cond_4

    .line 31
    .line 32
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    check-cast v3, Ljava/lang/String;

    .line 37
    .line 38
    iget-object v4, p0, Loiv;->j:Lohs;

    .line 39
    .line 40
    invoke-static {v3, v4}, Loia;->d(Ljava/lang/String;Lohs;)Z

    .line 41
    .line 42
    .line 43
    move-result v5

    .line 44
    if-eqz v5, :cond_3

    .line 45
    .line 46
    iget-boolean v5, p0, Loiv;->k:Z

    .line 47
    .line 48
    if-eqz v5, :cond_0

    .line 49
    .line 50
    iget-object v5, p0, Loiv;->h:Lodu;

    .line 51
    .line 52
    iget-object v5, v5, Lodu;->a:Loee;

    .line 53
    .line 54
    invoke-virtual {v5, v3}, Loee;->h(Ljava/lang/String;)Lwyx;

    .line 55
    .line 56
    .line 57
    move-result-object v5

    .line 58
    invoke-static {v5, v4}, Loia;->c(Lwyx;Lohs;)Lwyx;

    .line 59
    .line 60
    .line 61
    move-result-object v4

    .line 62
    goto :goto_1

    .line 63
    :cond_0
    sget-object v4, Lxed;->a:Lwyx;

    .line 64
    .line 65
    :goto_1
    invoke-static {}, Loip;->a()Loio;

    .line 66
    .line 67
    .line 68
    move-result-object v5

    .line 69
    invoke-virtual {v5, v3}, Loio;->d(Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    invoke-virtual {v5, v2}, Loio;->h(I)V

    .line 73
    .line 74
    .line 75
    const/4 v6, -0x1

    .line 76
    invoke-virtual {v5, v6}, Loio;->b(I)V

    .line 77
    .line 78
    .line 79
    invoke-virtual {v5, v6}, Loio;->c(I)V

    .line 80
    .line 81
    .line 82
    move-object v6, v4

    .line 83
    check-cast v6, Lxed;

    .line 84
    .line 85
    iget v6, v6, Lxed;->d:I

    .line 86
    .line 87
    const/4 v7, 0x1

    .line 88
    if-gt v6, v7, :cond_1

    .line 89
    .line 90
    sget-object v4, Lxed;->a:Lwyx;

    .line 91
    .line 92
    :cond_1
    invoke-virtual {v5, v4}, Loio;->i(Lwyx;)V

    .line 93
    .line 94
    .line 95
    invoke-virtual {v5, v1}, Loio;->e(Z)V

    .line 96
    .line 97
    .line 98
    const/4 v4, 0x0

    .line 99
    invoke-static {v3, v4}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 100
    .line 101
    .line 102
    move-result v3

    .line 103
    if-eqz v3, :cond_2

    .line 104
    .line 105
    invoke-virtual {v5, v7}, Loio;->g(Z)V

    .line 106
    .line 107
    .line 108
    invoke-virtual {v5, v7}, Loio;->f(Z)V

    .line 109
    .line 110
    .line 111
    :cond_2
    invoke-virtual {v5}, Loio;->a()Loip;

    .line 112
    .line 113
    .line 114
    move-result-object v3

    .line 115
    invoke-virtual {v0, v3}, Lwys;->h(Ljava/lang/Object;)V

    .line 116
    .line 117
    .line 118
    add-int/lit8 v2, v2, 0x1

    .line 119
    .line 120
    :cond_3
    goto :goto_0

    .line 121
    :cond_4
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 122
    .line 123
    .line 124
    move-result-object p1

    .line 125
    goto :goto_2

    .line 126
    :cond_5
    sget-object p1, Lxed;->a:Lwyx;

    .line 127
    .line 128
    :goto_2
    iget-object v0, p0, Loiv;->e:Loiy;

    .line 129
    .line 130
    if-eqz v0, :cond_6

    .line 131
    .line 132
    move-object v1, p1

    .line 133
    check-cast v1, Lxed;

    .line 134
    .line 135
    iget v1, v1, Lxed;->d:I

    .line 136
    .line 137
    invoke-interface {v0, v1}, Loiy;->H(I)V

    .line 138
    .line 139
    .line 140
    :cond_6
    iget-object p0, p0, Loiv;->g:Loiz;

    .line 141
    .line 142
    invoke-interface {p0, p1}, Loiz;->j(Ljava/util/List;)V

    .line 143
    .line 144
    .line 145
    return-void
.end method
