.class public Lfsp;
.super Lojv;
.source "PG"

# interfaces
.implements Lfth;
.implements Lpns;
.implements Lfri;
.implements Lfsv;
.implements Lfsd;


# static fields
.field static final a:Lpgc;


# instance fields
.field public b:Lfrj;

.field public c:Lqge;

.field public d:Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

.field public e:Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardAddEntryKeyboard;

.field private final f:Lfsl;

.field private g:Lpoa;

.field private h:Lfqz;

.field private final i:Lqhw;

.field private final j:Lqhs;

.field private k:Lqhz;

.field private final l:Lpjq;

.field private final m:Lpvo;

.field private final n:Lngt;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    sget-object v0, Lpgb;->h:Lpgb;

    .line 2
    .line 3
    new-instance v1, Lwza;

    .line 4
    .line 5
    const/4 v2, 0x4

    .line 6
    invoke-direct {v1, v2}, Lwza;-><init>(I)V

    .line 7
    .line 8
    .line 9
    const-string v2, "model_interface"

    .line 10
    .line 11
    const-class v3, Lfth;

    .line 12
    .line 13
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    invoke-static {v0, v1}, Lpjh;->k(Lpgb;Lwza;)Lpgc;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    sput-object v0, Lfsp;->a:Lpgc;

    .line 21
    .line 22
    return-void
.end method

.method public constructor <init>(Lqhw;Lqhs;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lpjr;

    .line 5
    .line 6
    invoke-direct {v0}, Lpjq;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lfsp;->l:Lpjq;

    .line 10
    .line 11
    new-instance v0, Lfsn;

    .line 12
    .line 13
    invoke-direct {v0, p0}, Lfsn;-><init>(Lfsp;)V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lfsp;->m:Lpvo;

    .line 17
    .line 18
    new-instance v0, Lnld;

    .line 19
    .line 20
    const/4 v1, 0x1

    .line 21
    invoke-direct {v0, p0, v1}, Lnld;-><init>(Ljava/lang/Object;I)V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Lfsp;->n:Lngt;

    .line 25
    .line 26
    iput-object p1, p0, Lfsp;->i:Lqhw;

    .line 27
    .line 28
    iput-object p2, p0, Lfsp;->j:Lqhs;

    .line 29
    .line 30
    new-instance p2, Lfsl;

    .line 31
    .line 32
    invoke-direct {p2, p1}, Lfsl;-><init>(Lqhw;)V

    .line 33
    .line 34
    .line 35
    iput-object p2, p0, Lfsp;->f:Lfsl;

    .line 36
    .line 37
    return-void
.end method

.method private final L()Z
    .locals 1

    .line 1
    iget-object p0, p0, Lojv;->O:Lpho;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Lpho;->q()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const-string v0, "handwriting"

    .line 10
    .line 11
    invoke-static {p0, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    invoke-static {}, Lmtq;->t()Z

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    if-eqz p0, :cond_0

    .line 22
    .line 23
    const/4 p0, 0x1

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    const/4 p0, 0x0

    .line 26
    :goto_0
    return p0
.end method


# virtual methods
.method public final A(Ljava/util/Collection;)V
    .locals 3

    .line 1
    invoke-interface {p1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lfqz;

    .line 16
    .line 17
    invoke-virtual {v0}, Lfqz;->j()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-nez v1, :cond_0

    .line 26
    .line 27
    iget-object v1, p0, Lfsp;->f:Lfsl;

    .line 28
    .line 29
    iget-object v2, v1, Lfsl;->b:Landroid/content/Context;

    .line 30
    .line 31
    invoke-static {v2, v0}, Lfsr;->l(Landroid/content/Context;Ljava/lang/String;)Z

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    if-eqz v2, :cond_0

    .line 36
    .line 37
    invoke-virtual {v1}, Lfsl;->e()Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v2

    .line 41
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    move-result v2

    .line 45
    if-nez v2, :cond_0

    .line 46
    .line 47
    invoke-virtual {v1, v0}, Lfsl;->i(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    :cond_0
    goto :goto_0

    .line 51
    :cond_1
    return-void
.end method

.method public final B(Lftg;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lfsp;->f:Lfsl;

    .line 2
    .line 3
    iget-object p0, p0, Lfsl;->t:Ljava/util/Set;

    .line 4
    .line 5
    invoke-interface {p0, p1}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final C(Z)V
    .locals 2

    .line 1
    iget-object p0, p0, Lfsp;->f:Lfsl;

    .line 2
    .line 3
    iput-boolean p1, p0, Lfsl;->e:Z

    .line 4
    .line 5
    if-nez p1, :cond_0

    .line 6
    .line 7
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    iget-object p1, p1, Lnqa;->c:Lycf;

    .line 12
    .line 13
    new-instance v0, Lfss;

    .line 14
    .line 15
    const/4 v1, 0x1

    .line 16
    invoke-direct {v0, p0, v1}, Lfss;-><init>(Ljava/lang/Object;I)V

    .line 17
    .line 18
    .line 19
    invoke-interface {p1, v0}, Lycf;->hV(Ljava/lang/Runnable;)Lycb;

    .line 20
    .line 21
    .line 22
    invoke-virtual {p0}, Lfsl;->w()V

    .line 23
    .line 24
    .line 25
    :cond_0
    return-void
.end method

.method public final D(Landroid/content/Context;Lqxf;Landroid/view/View;Lfqz;)V
    .locals 8

    .line 1
    iget-object v0, p0, Lfsp;->b:Lfrj;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    invoke-virtual {v0, v2}, Lfrj;->c(Z)V

    .line 8
    .line 9
    .line 10
    iput-object v1, p0, Lfsp;->b:Lfrj;

    .line 11
    .line 12
    :cond_0
    iget-object v0, p0, Lfsp;->f:Lfsl;

    .line 13
    .line 14
    iget-boolean v0, v0, Lfsl;->r:Z

    .line 15
    .line 16
    if-nez v0, :cond_1

    .line 17
    .line 18
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    new-instance v2, Lqey;

    .line 23
    .line 24
    const/16 v3, -0x274c

    .line 25
    .line 26
    const v4, 0x7fffffff

    .line 27
    .line 28
    .line 29
    invoke-direct {v2, v3, v1, v1, v4}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 30
    .line 31
    .line 32
    invoke-static {v2}, Lojj;->d(Lqey;)Lojj;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    invoke-virtual {v0, v1}, Loki;->O(Lojj;)V

    .line 37
    .line 38
    .line 39
    sget-object v0, Lnqi;->b:Lnqi;

    .line 40
    .line 41
    new-instance v1, Lfkg;

    .line 42
    .line 43
    const/4 v7, 0x2

    .line 44
    move-object v2, p0

    .line 45
    move-object v3, p1

    .line 46
    move-object v4, p2

    .line 47
    move-object v5, p3

    .line 48
    move-object v6, p4

    .line 49
    invoke-direct/range {v1 .. v7}, Lfkg;-><init>(Lfsp;Landroid/content/Context;Lqxf;Landroid/view/View;Lfqz;I)V

    .line 50
    .line 51
    .line 52
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 53
    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_1
    move-object v2, p0

    .line 57
    move-object v3, p1

    .line 58
    move-object v4, p2

    .line 59
    move-object v5, p3

    .line 60
    move-object v6, p4

    .line 61
    invoke-virtual {v2, v3, v4, v5, v6}, Lfsp;->E(Landroid/content/Context;Lqxf;Landroid/view/View;Lfqz;)V

    .line 62
    .line 63
    .line 64
    :goto_0
    return-void
.end method

.method public final E(Landroid/content/Context;Lqxf;Landroid/view/View;Lfqz;)V
    .locals 7

    .line 1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Loki;->ay()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-direct {p0}, Lfsp;->L()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-nez v0, :cond_0

    .line 16
    .line 17
    new-instance p1, Landroid/view/inputmethod/EditorInfo;

    .line 18
    .line 19
    invoke-direct {p1}, Landroid/view/inputmethod/EditorInfo;-><init>()V

    .line 20
    .line 21
    .line 22
    const/4 p2, 0x1

    .line 23
    iput p2, p1, Landroid/view/inputmethod/EditorInfo;->inputType:I

    .line 24
    .line 25
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    new-instance p2, Lqgf;

    .line 30
    .line 31
    sget-object p3, Lftv;->b:Lqge;

    .line 32
    .line 33
    new-instance v0, Lpnm;

    .line 34
    .line 35
    invoke-direct {v0, p1, p4}, Lpnm;-><init>(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    invoke-direct {p2, p3, v0}, Lqgf;-><init>(Lqge;Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    const/16 p1, -0x27e2

    .line 42
    .line 43
    invoke-static {p1, p2}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_0
    iget-object v0, p0, Lfsp;->b:Lfrj;

    .line 52
    .line 53
    if-nez v0, :cond_2

    .line 54
    .line 55
    new-instance v4, Landroid/graphics/Rect;

    .line 56
    .line 57
    invoke-direct {v4}, Landroid/graphics/Rect;-><init>()V

    .line 58
    .line 59
    .line 60
    iget-object v0, p0, Lfsp;->l:Lpjq;

    .line 61
    .line 62
    const v1, 0x1020002

    .line 63
    .line 64
    .line 65
    invoke-virtual {v0, v1}, Lpjq;->c(I)Landroid/view/View;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    if-eqz v0, :cond_1

    .line 70
    .line 71
    invoke-static {v0, v4}, Ltrw;->H(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 72
    .line 73
    .line 74
    :cond_1
    new-instance v0, Lfrj;

    .line 75
    .line 76
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 77
    .line 78
    .line 79
    move-result-object v1

    .line 80
    invoke-virtual {v1}, Loki;->dB()Lmrd;

    .line 81
    .line 82
    .line 83
    move-result-object v6

    .line 84
    move-object v3, p0

    .line 85
    move-object v1, p1

    .line 86
    move-object v2, p2

    .line 87
    move-object v5, p4

    .line 88
    invoke-direct/range {v0 .. v6}, Lfrj;-><init>(Landroid/content/Context;Lqxf;Lfri;Landroid/graphics/Rect;Lfqz;Lmrd;)V

    .line 89
    .line 90
    .line 91
    iput-object v0, v3, Lfsp;->b:Lfrj;

    .line 92
    .line 93
    invoke-virtual {v0, p3}, Lqxi;->k(Landroid/view/View;)V

    .line 94
    .line 95
    .line 96
    iget-object p0, v3, Lfsp;->b:Lfrj;

    .line 97
    .line 98
    invoke-virtual {p0, p3}, Lqxi;->f(Landroid/view/View;)V

    .line 99
    .line 100
    .line 101
    invoke-virtual {v3}, Lojv;->aj()Loki;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    iget-object p1, v3, Lfsp;->n:Lngt;

    .line 106
    .line 107
    invoke-virtual {p0, p1}, Loki;->eh(Lngt;)V

    .line 108
    .line 109
    .line 110
    :cond_2
    :goto_0
    return-void
.end method

.method public final F()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lfsp;->b:Lfrj;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final synthetic H(Lqge;)Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final I()Lfqz;
    .locals 4

    .line 1
    iget-object p0, p0, Lfsp;->f:Lfsl;

    .line 2
    .line 3
    iget-object v0, p0, Lfsl;->b:Landroid/content/Context;

    .line 4
    .line 5
    invoke-static {}, Lpjh;->aA()Landroid/content/ClipData;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    const-class v3, Lnjn;

    .line 14
    .line 15
    invoke-virtual {v2, v3}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    check-cast v2, Lnjn;

    .line 20
    .line 21
    if-eqz v2, :cond_0

    .line 22
    .line 23
    iget-object v2, v2, Lnjn;->b:Landroid/content/ClipDescription;

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    const/4 v2, 0x0

    .line 27
    :goto_0
    const/4 v3, 0x0

    .line 28
    invoke-virtual {p0, v0, v1, v2, v3}, Lfsl;->b(Landroid/content/Context;Landroid/content/ClipData;Landroid/content/ClipDescription;Z)Lfqz;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    return-object p0
.end method

.method public final J(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V
    .locals 2

    .line 1
    move-object v0, p0

    .line 2
    iget-object p0, v0, Lfsp;->g:Lpoa;

    .line 3
    .line 4
    move-object v1, p7

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    new-instance p7, Lfso;

    .line 8
    .line 9
    invoke-direct {p7, v0, v1}, Lfso;-><init>(Lfsp;Lpnr;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual/range {p0 .. p7}, Lpoa;->a(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 p0, 0x0

    .line 17
    invoke-interface {v1, p4, p0, p0}, Lpnr;->a(Lqge;Lpnp;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;)V

    .line 18
    .line 19
    .line 20
    :goto_0
    return-void
.end method

.method public final synthetic K(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final a(Z)V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lfsp;->b:Lfrj;

    .line 3
    .line 4
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    iget-object v2, p0, Lfsp;->n:Lngt;

    .line 9
    .line 10
    invoke-virtual {v1, v2}, Loki;->ea(Lngt;)V

    .line 11
    .line 12
    .line 13
    if-eqz p1, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    const/4 p1, 0x0

    .line 20
    invoke-virtual {p0, v0, p1}, Loki;->an(Lpfs;Z)V

    .line 21
    .line 22
    .line 23
    :cond_0
    return-void
.end method

.method public final c()V
    .locals 8

    .line 1
    invoke-virtual {p0}, Lojv;->ai()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lojv;->hp()V

    .line 8
    .line 9
    .line 10
    :cond_0
    iget-object v0, p0, Lfsp;->k:Lqhz;

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    iget-object v2, p0, Lfsp;->i:Lqhw;

    .line 16
    .line 17
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    invoke-interface {v2, v0}, Lqhw;->d(Ljava/util/Collection;)Lqhw;

    .line 26
    .line 27
    .line 28
    iput-object v1, p0, Lfsp;->k:Lqhz;

    .line 29
    .line 30
    :cond_1
    iget-object v0, p0, Lfsp;->f:Lfsl;

    .line 31
    .line 32
    iget-object v2, v0, Lfsl;->b:Landroid/content/Context;

    .line 33
    .line 34
    const-string v3, "clipboard"

    .line 35
    .line 36
    invoke-virtual {v2, v3}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v2

    .line 40
    check-cast v2, Landroid/content/ClipboardManager;

    .line 41
    .line 42
    iput-object v2, v0, Lfsl;->c:Landroid/content/ClipboardManager;

    .line 43
    .line 44
    iget-object v2, v0, Lfsl;->c:Landroid/content/ClipboardManager;

    .line 45
    .line 46
    invoke-virtual {v2, v0}, Landroid/content/ClipboardManager;->removePrimaryClipChangedListener(Landroid/content/ClipboardManager$OnPrimaryClipChangedListener;)V

    .line 47
    .line 48
    .line 49
    iput-object v1, v0, Lfsl;->k:Lfqx;

    .line 50
    .line 51
    iput-object v1, v0, Lfsl;->l:Lfrk;

    .line 52
    .line 53
    iput-object v1, v0, Lfsl;->n:Landroid/view/inputmethod/EditorInfo;

    .line 54
    .line 55
    iput-object v1, v0, Lfsl;->m:Lpho;

    .line 56
    .line 57
    iget-object v2, v0, Lfsl;->h:Lqzl;

    .line 58
    .line 59
    if-eqz v2, :cond_2

    .line 60
    .line 61
    iget-object v3, v0, Lfsl;->s:Lqzm;

    .line 62
    .line 63
    const v4, 0x7f140923

    .line 64
    .line 65
    .line 66
    invoke-virtual {v3, v2, v4}, Lqzm;->ah(Lqzl;I)V

    .line 67
    .line 68
    .line 69
    iput-object v1, v0, Lfsl;->h:Lqzl;

    .line 70
    .line 71
    :cond_2
    iget-object v2, v0, Lfsl;->i:Lqzl;

    .line 72
    .line 73
    if-eqz v2, :cond_3

    .line 74
    .line 75
    iget-object v3, v0, Lfsl;->s:Lqzm;

    .line 76
    .line 77
    const v4, 0x7f140940

    .line 78
    .line 79
    .line 80
    invoke-virtual {v3, v2, v4}, Lqzm;->ah(Lqzl;I)V

    .line 81
    .line 82
    .line 83
    iput-object v1, v0, Lfsl;->i:Lqzl;

    .line 84
    .line 85
    :cond_3
    iget-object v2, v0, Lfsl;->j:Lqzl;

    .line 86
    .line 87
    if-eqz v2, :cond_4

    .line 88
    .line 89
    iget-object v3, v0, Lfsl;->s:Lqzm;

    .line 90
    .line 91
    const v4, 0x7f14090f

    .line 92
    .line 93
    .line 94
    invoke-virtual {v3, v2, v4}, Lqzm;->ah(Lqzl;I)V

    .line 95
    .line 96
    .line 97
    iput-object v1, v0, Lfsl;->j:Lqzl;

    .line 98
    .line 99
    :cond_4
    iget-object v2, v0, Lfsl;->d:Lomf;

    .line 100
    .line 101
    if-eqz v2, :cond_5

    .line 102
    .line 103
    sget-object v2, Lftu;->c:Lomh;

    .line 104
    .line 105
    iget-object v3, v0, Lfsl;->d:Lomf;

    .line 106
    .line 107
    invoke-interface {v2, v3}, Lomh;->k(Lomf;)V

    .line 108
    .line 109
    .line 110
    iget-object v2, v0, Lfsl;->u:Lqki;

    .line 111
    .line 112
    invoke-virtual {v2}, Lqki;->d()V

    .line 113
    .line 114
    .line 115
    iput-object v1, v0, Lfsl;->d:Lomf;

    .line 116
    .line 117
    iget-object v2, v0, Lfsl;->v:Ljava/util/ArrayList;

    .line 118
    .line 119
    invoke-virtual {v2}, Ljava/util/ArrayList;->clear()V

    .line 120
    .line 121
    .line 122
    :cond_5
    iget-object v2, v0, Lfsl;->o:Lqta;

    .line 123
    .line 124
    if-eqz v2, :cond_7

    .line 125
    .line 126
    iget-object v2, v0, Lfsl;->b:Landroid/content/Context;

    .line 127
    .line 128
    invoke-static {v2}, Lqte;->e(Landroid/content/Context;)Lqte;

    .line 129
    .line 130
    .line 131
    move-result-object v2

    .line 132
    iget-object v3, v2, Lqte;->c:Lqzm;

    .line 133
    .line 134
    const v4, 0x7f140966

    .line 135
    .line 136
    .line 137
    invoke-virtual {v3, v4}, Lqzm;->n(I)Ljava/lang/String;

    .line 138
    .line 139
    .line 140
    move-result-object v3

    .line 141
    iget-object v2, v2, Lqte;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 142
    .line 143
    invoke-virtual {v2, v3}, Lj$/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object v2

    .line 147
    if-nez v2, :cond_6

    .line 148
    .line 149
    sget-object v2, Lqte;->a:Lxhg;

    .line 150
    .line 151
    sget-object v4, Lood;->a:Lood;

    .line 152
    .line 153
    invoke-virtual {v2, v4}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 154
    .line 155
    .line 156
    move-result-object v2

    .line 157
    const/16 v4, 0x1f4

    .line 158
    .line 159
    const-string v5, "FeaturePermissionsManager.java"

    .line 160
    .line 161
    const-string v6, "com/google/android/libraries/inputmethod/permissions/FeaturePermissionsManager"

    .line 162
    .line 163
    const-string v7, "removeFeature"

    .line 164
    .line 165
    invoke-interface {v2, v6, v7, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 166
    .line 167
    .line 168
    move-result-object v2

    .line 169
    check-cast v2, Lxhd;

    .line 170
    .line 171
    const-string v4, "Cannot remove unregistered feature [%s]"

    .line 172
    .line 173
    invoke-interface {v2, v4, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 174
    .line 175
    .line 176
    :cond_6
    iput-object v1, v0, Lfsl;->o:Lqta;

    .line 177
    .line 178
    :cond_7
    invoke-virtual {v0}, Lfsl;->s()V

    .line 179
    .line 180
    .line 181
    iget-object v0, p0, Lfsp;->d:Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 182
    .line 183
    if-eqz v0, :cond_8

    .line 184
    .line 185
    invoke-virtual {v0, v1}, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->P(Lfsv;)V

    .line 186
    .line 187
    .line 188
    iput-object v1, p0, Lfsp;->d:Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 189
    .line 190
    :cond_8
    iget-object v0, p0, Lfsp;->e:Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardAddEntryKeyboard;

    .line 191
    .line 192
    if-eqz v0, :cond_9

    .line 193
    .line 194
    iput-object v1, v0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardAddEntryKeyboard;->b:Lfsd;

    .line 195
    .line 196
    iput-object v1, p0, Lfsp;->e:Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardAddEntryKeyboard;

    .line 197
    .line 198
    :cond_9
    iput-object v1, p0, Lfsp;->g:Lpoa;

    .line 199
    .line 200
    return-void
.end method

.method public final d(Lpfs;)V
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const/4 v0, 0x0

    .line 8
    invoke-virtual {p0, p1, v0}, Loki;->an(Lpfs;Z)V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 1

    .line 1
    iget-object p2, p0, Lfsp;->c:Lqge;

    .line 2
    .line 3
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p2

    .line 11
    const-string v0, "currentKeyboardType = "

    .line 12
    .line 13
    invoke-virtual {v0, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    iget-object p0, p0, Lfsp;->f:Lfsl;

    .line 21
    .line 22
    iget-object p0, p0, Lfsl;->k:Lfqx;

    .line 23
    .line 24
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    const-string p2, "autoPasteSuggestionHelper: "

    .line 33
    .line 34
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    return-void
.end method

.method public final e(Landroid/content/Context;Lfqz;Ljava/lang/CharSequence;)V
    .locals 5

    .line 1
    invoke-static {p3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_2

    .line 6
    .line 7
    const/4 v0, 0x1

    .line 8
    if-eqz p2, :cond_0

    .line 9
    .line 10
    iget-wide v1, p2, Lfqz;->d:J

    .line 11
    .line 12
    const-wide/16 v3, -0x1

    .line 13
    .line 14
    cmp-long v3, v1, v3

    .line 15
    .line 16
    if-eqz v3, :cond_0

    .line 17
    .line 18
    invoke-interface {p3}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p3

    .line 22
    invoke-virtual {p2, p3}, Lfqz;->l(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    invoke-static {p1, v0, v1, v2}, Lfsg;->d(Landroid/content/Context;IJ)Landroid/net/Uri;

    .line 26
    .line 27
    .line 28
    move-result-object p3

    .line 29
    invoke-static {p2}, Lfsg;->c(Lfqz;)Landroid/content/ContentValues;

    .line 30
    .line 31
    .line 32
    move-result-object p2

    .line 33
    invoke-virtual {p1}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    const/4 v1, 0x0

    .line 38
    invoke-virtual {p1, p3, p2, v1, v1}, Landroid/content/ContentResolver;->update(Landroid/net/Uri;Landroid/content/ContentValues;Ljava/lang/String;[Ljava/lang/String;)I

    .line 39
    .line 40
    .line 41
    iget-object p0, p0, Lfsp;->i:Lqhw;

    .line 42
    .line 43
    sget-object p1, Lfty;->c:Lfty;

    .line 44
    .line 45
    const/16 p2, 0xd

    .line 46
    .line 47
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 48
    .line 49
    .line 50
    move-result-object p2

    .line 51
    new-array p3, v0, [Ljava/lang/Object;

    .line 52
    .line 53
    const/4 v0, 0x0

    .line 54
    aput-object p2, p3, v0

    .line 55
    .line 56
    invoke-interface {p0, p1, p3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_0
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    invoke-virtual {p1}, Lj$/time/Instant;->toEpochMilli()J

    .line 65
    .line 66
    .line 67
    move-result-wide p1

    .line 68
    sget-object v1, Lfqz;->a:Lfqz;

    .line 69
    .line 70
    new-instance v1, Lfqy;

    .line 71
    .line 72
    invoke-direct {v1}, Lfqy;-><init>()V

    .line 73
    .line 74
    .line 75
    iput-wide p1, v1, Lfqy;->a:J

    .line 76
    .line 77
    invoke-interface {p3}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object p3

    .line 81
    invoke-virtual {v1, p3}, Lfqy;->f(Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    invoke-virtual {v1, v0}, Lfqy;->d(I)V

    .line 85
    .line 86
    .line 87
    invoke-static {p1, p2}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 88
    .line 89
    .line 90
    move-result-object p1

    .line 91
    iput-object p1, v1, Lfqy;->b:Lj$/time/Instant;

    .line 92
    .line 93
    new-instance p1, Lfqz;

    .line 94
    .line 95
    invoke-direct {p1, v1}, Lfqz;-><init>(Lfqy;)V

    .line 96
    .line 97
    .line 98
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 99
    .line 100
    .line 101
    move-result-object p2

    .line 102
    invoke-virtual {p2}, Loki;->ay()Z

    .line 103
    .line 104
    .line 105
    move-result p2

    .line 106
    if-eqz p2, :cond_1

    .line 107
    .line 108
    iget-object p0, p0, Lfsp;->f:Lfsl;

    .line 109
    .line 110
    invoke-static {p1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 111
    .line 112
    .line 113
    move-result-object p1

    .line 114
    invoke-virtual {p0, p1}, Lfsl;->l(Ljava/util/List;)V

    .line 115
    .line 116
    .line 117
    goto :goto_0

    .line 118
    :cond_1
    iput-object p1, p0, Lfsp;->h:Lfqz;

    .line 119
    .line 120
    :cond_2
    :goto_0
    return-void
.end method

.method public final f()V
    .locals 5

    .line 1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Lqey;

    .line 6
    .line 7
    new-instance v1, Lqgf;

    .line 8
    .line 9
    sget-object v2, Lftv;->a:Lqge;

    .line 10
    .line 11
    const-string v3, "activation_source"

    .line 12
    .line 13
    sget-object v4, Lojw;->a:Lojw;

    .line 14
    .line 15
    invoke-static {v3, v4}, Lwze;->k(Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 16
    .line 17
    .line 18
    move-result-object v3

    .line 19
    invoke-direct {v1, v2, v3}, Lqgf;-><init>(Lqge;Ljava/lang/Object;)V

    .line 20
    .line 21
    .line 22
    const v2, 0x7fffffff

    .line 23
    .line 24
    .line 25
    const/16 v3, -0x2778

    .line 26
    .line 27
    const/4 v4, 0x0

    .line 28
    invoke-direct {v0, v3, v4, v1, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 29
    .line 30
    .line 31
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    invoke-virtual {p0, v0}, Loki;->O(Lojj;)V

    .line 36
    .line 37
    .line 38
    return-void
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 1

    .line 1
    invoke-super/range {p0 .. p5}, Lojv;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z

    .line 2
    .line 3
    .line 4
    iget-object p4, p0, Lfsp;->f:Lfsl;

    .line 5
    .line 6
    iput-object p1, p4, Lfsl;->m:Lpho;

    .line 7
    .line 8
    iput-object p2, p4, Lfsl;->n:Landroid/view/inputmethod/EditorInfo;

    .line 9
    .line 10
    iput-boolean p3, p4, Lfsl;->r:Z

    .line 11
    .line 12
    iget-object p5, p4, Lfsl;->k:Lfqx;

    .line 13
    .line 14
    if-eqz p5, :cond_0

    .line 15
    .line 16
    iget-object v0, p4, Lfsl;->A:Loki;

    .line 17
    .line 18
    invoke-virtual {p5, v0, p1, p2, p3}, Lfqx;->s(Loki;Lpho;Landroid/view/inputmethod/EditorInfo;Z)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {p4}, Lfsl;->w()V

    .line 22
    .line 23
    .line 24
    :cond_0
    iget-object p2, p4, Lfsl;->l:Lfrk;

    .line 25
    .line 26
    if-eqz p2, :cond_1

    .line 27
    .line 28
    invoke-virtual {p2}, Lfrk;->b()V

    .line 29
    .line 30
    .line 31
    :cond_1
    iget-object p2, p0, Lfsp;->m:Lpvo;

    .line 32
    .line 33
    sget-object p3, Lnqi;->b:Lnqi;

    .line 34
    .line 35
    invoke-virtual {p2, p3}, Lpvo;->c(Ljava/util/concurrent/Executor;)V

    .line 36
    .line 37
    .line 38
    iget-object p0, p0, Lfsp;->b:Lfrj;

    .line 39
    .line 40
    if-eqz p0, :cond_2

    .line 41
    .line 42
    invoke-virtual {p0, p1}, Lfrj;->h(Lpho;)V

    .line 43
    .line 44
    .line 45
    :cond_2
    const/4 p0, 0x1

    .line 46
    return p0
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "ClipboardExtension"

    .line 2
    .line 3
    return-object p0
.end method

.method public final hD(Lpho;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lojv;->O:Lpho;

    .line 2
    .line 3
    iput-object p1, p0, Lojv;->O:Lpho;

    .line 4
    .line 5
    invoke-virtual {p1, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_3

    .line 10
    .line 11
    iget-object v0, p0, Lfsp;->f:Lfsl;

    .line 12
    .line 13
    iput-object p1, v0, Lfsl;->m:Lpho;

    .line 14
    .line 15
    iget-object v0, v0, Lfsl;->k:Lfqx;

    .line 16
    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    iput-object p1, v0, Lfqx;->l:Lpho;

    .line 20
    .line 21
    invoke-virtual {v0}, Lfqx;->j()V

    .line 22
    .line 23
    .line 24
    :cond_0
    iget-object v0, p0, Lfsp;->b:Lfrj;

    .line 25
    .line 26
    if-eqz v0, :cond_1

    .line 27
    .line 28
    invoke-virtual {v0, p1}, Lfrj;->h(Lpho;)V

    .line 29
    .line 30
    .line 31
    :cond_1
    iget-object v0, p0, Lfsp;->c:Lqge;

    .line 32
    .line 33
    sget-object v1, Lftv;->b:Lqge;

    .line 34
    .line 35
    if-ne v0, v1, :cond_3

    .line 36
    .line 37
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    invoke-virtual {v0}, Loki;->ay()Z

    .line 42
    .line 43
    .line 44
    move-result v0

    .line 45
    if-eqz v0, :cond_3

    .line 46
    .line 47
    invoke-direct {p0}, Lfsp;->L()Z

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    if-eqz v0, :cond_3

    .line 52
    .line 53
    iget-object v0, p0, Lfsp;->e:Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardAddEntryKeyboard;

    .line 54
    .line 55
    if-eqz v0, :cond_3

    .line 56
    .line 57
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;->eA()Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    const/4 v1, 0x1

    .line 62
    instance-of v2, v0, Lfqz;

    .line 63
    .line 64
    if-eq v1, v2, :cond_2

    .line 65
    .line 66
    const/4 v0, 0x0

    .line 67
    :cond_2
    sget-object v1, Lnqi;->b:Lnqi;

    .line 68
    .line 69
    new-instance v2, Lfeu;

    .line 70
    .line 71
    const/16 v3, 0x9

    .line 72
    .line 73
    invoke-direct {v2, p0, p1, v0, v3}, Lfeu;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 74
    .line 75
    .line 76
    invoke-interface {v1, v2}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 77
    .line 78
    .line 79
    :cond_3
    return-void
.end method

.method public final hE()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final hF()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final hi(Lqge;)Z
    .locals 1

    .line 1
    sget-object v0, Lftv;->b:Lqge;

    .line 2
    .line 3
    if-ne p1, v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0}, Loki;->ay()Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x0

    .line 18
    :goto_0
    return p0
.end method

.method public final hp()V
    .locals 3

    .line 1
    iget-object v0, p0, Lfsp;->b:Lfrj;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0, v1}, Lfrj;->c(Z)V

    .line 7
    .line 8
    .line 9
    :cond_0
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lfsp;->c:Lqge;

    .line 11
    .line 12
    iget-object v2, p0, Lfsp;->f:Lfsl;

    .line 13
    .line 14
    iput-object v0, v2, Lfsl;->m:Lpho;

    .line 15
    .line 16
    iput-object v0, v2, Lfsl;->n:Landroid/view/inputmethod/EditorInfo;

    .line 17
    .line 18
    iput-boolean v1, v2, Lfsl;->r:Z

    .line 19
    .line 20
    iget-object v0, v2, Lfsl;->k:Lfqx;

    .line 21
    .line 22
    if-eqz v0, :cond_1

    .line 23
    .line 24
    invoke-virtual {v0}, Lfqx;->k()V

    .line 25
    .line 26
    .line 27
    :cond_1
    iget-object v0, v2, Lfsl;->l:Lfrk;

    .line 28
    .line 29
    if-eqz v0, :cond_2

    .line 30
    .line 31
    sget-object v1, Lomk;->a:Lomh;

    .line 32
    .line 33
    sget-object v1, Lomq;->a:Lomq;

    .line 34
    .line 35
    invoke-virtual {v1, v0}, Lomq;->r(Lomj;)V

    .line 36
    .line 37
    .line 38
    :cond_2
    iget-object v0, p0, Lfsp;->m:Lpvo;

    .line 39
    .line 40
    invoke-virtual {v0}, Lpvo;->d()V

    .line 41
    .line 42
    .line 43
    invoke-super {p0}, Lojv;->hp()V

    .line 44
    .line 45
    .line 46
    return-void
.end method

.method public final if()V
    .locals 8

    .line 1
    iget-object v0, p0, Lfsp;->f:Lfsl;

    .line 2
    .line 3
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    iput-object v1, v0, Lfsl;->b:Landroid/content/Context;

    .line 12
    .line 13
    iput-object v2, v0, Lfsl;->A:Loki;

    .line 14
    .line 15
    invoke-static {v1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    iput-object v2, v0, Lfsl;->s:Lqzm;

    .line 20
    .line 21
    new-instance v2, Lfio;

    .line 22
    .line 23
    const/4 v3, 0x5

    .line 24
    invoke-direct {v2, v0, v3}, Lfio;-><init>(Ljava/lang/Object;I)V

    .line 25
    .line 26
    .line 27
    iput-object v2, v0, Lfsl;->h:Lqzl;

    .line 28
    .line 29
    iget-object v2, v0, Lfsl;->s:Lqzm;

    .line 30
    .line 31
    iget-object v3, v0, Lfsl;->h:Lqzl;

    .line 32
    .line 33
    const v4, 0x7f140923

    .line 34
    .line 35
    .line 36
    invoke-virtual {v2, v3, v4}, Lqzm;->Z(Lqzl;I)V

    .line 37
    .line 38
    .line 39
    invoke-virtual {v0}, Lfsl;->t()V

    .line 40
    .line 41
    .line 42
    new-instance v2, Lfio;

    .line 43
    .line 44
    const/4 v3, 0x6

    .line 45
    invoke-direct {v2, v0, v3}, Lfio;-><init>(Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    iput-object v2, v0, Lfsl;->i:Lqzl;

    .line 49
    .line 50
    iget-object v2, v0, Lfsl;->s:Lqzm;

    .line 51
    .line 52
    iget-object v3, v0, Lfsl;->i:Lqzl;

    .line 53
    .line 54
    const v4, 0x7f140940

    .line 55
    .line 56
    .line 57
    invoke-virtual {v2, v3, v4}, Lqzm;->Z(Lqzl;I)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {v0}, Lfsl;->u()V

    .line 61
    .line 62
    .line 63
    iget-object v2, v0, Lfsl;->j:Lqzl;

    .line 64
    .line 65
    const/4 v3, 0x2

    .line 66
    if-nez v2, :cond_0

    .line 67
    .line 68
    new-instance v2, Lfhm;

    .line 69
    .line 70
    invoke-direct {v2, v0, v3}, Lfhm;-><init>(Ljava/lang/Object;I)V

    .line 71
    .line 72
    .line 73
    iput-object v2, v0, Lfsl;->j:Lqzl;

    .line 74
    .line 75
    iget-object v2, v0, Lfsl;->s:Lqzm;

    .line 76
    .line 77
    iget-object v4, v0, Lfsl;->j:Lqzl;

    .line 78
    .line 79
    const v5, 0x7f14090f

    .line 80
    .line 81
    .line 82
    invoke-virtual {v2, v4, v5}, Lqzm;->Z(Lqzl;I)V

    .line 83
    .line 84
    .line 85
    :cond_0
    iget-object v2, v0, Lfsl;->b:Landroid/content/Context;

    .line 86
    .line 87
    invoke-static {v2}, Lqte;->e(Landroid/content/Context;)Lqte;

    .line 88
    .line 89
    .line 90
    move-result-object v2

    .line 91
    invoke-static {}, Lqtj;->b()Ljava/lang/String;

    .line 92
    .line 93
    .line 94
    move-result-object v4

    .line 95
    filled-new-array {v4}, [Ljava/lang/String;

    .line 96
    .line 97
    .line 98
    move-result-object v4

    .line 99
    const v5, 0x7f140966

    .line 100
    .line 101
    .line 102
    const v6, 0x7f050063

    .line 103
    .line 104
    .line 105
    const v7, 0x7f140b9f

    .line 106
    .line 107
    .line 108
    invoke-virtual {v2, v5, v6, v7, v4}, Lqte;->h(III[Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    new-instance v4, Lfsj;

    .line 112
    .line 113
    invoke-direct {v4, v0}, Lfsj;-><init>(Lfsl;)V

    .line 114
    .line 115
    .line 116
    iput-object v4, v0, Lfsl;->o:Lqta;

    .line 117
    .line 118
    iget-object v4, v0, Lfsl;->o:Lqta;

    .line 119
    .line 120
    invoke-virtual {v2, v5, v4}, Lqte;->i(ILqta;)V

    .line 121
    .line 122
    .line 123
    invoke-virtual {v2, v5}, Lqte;->p(I)Z

    .line 124
    .line 125
    .line 126
    move-result v2

    .line 127
    invoke-virtual {v0, v2}, Lfsl;->v(Z)V

    .line 128
    .line 129
    .line 130
    new-instance v2, Lfga;

    .line 131
    .line 132
    invoke-direct {v2, v0, v3}, Lfga;-><init>(Ljava/lang/Object;I)V

    .line 133
    .line 134
    .line 135
    iput-object v2, v0, Lfsl;->d:Lomf;

    .line 136
    .line 137
    sget-object v2, Lftu;->c:Lomh;

    .line 138
    .line 139
    iget-object v3, v0, Lfsl;->d:Lomf;

    .line 140
    .line 141
    invoke-interface {v2, v3}, Lomh;->i(Lomf;)V

    .line 142
    .line 143
    .line 144
    invoke-virtual {v0, v2}, Lfsl;->p(Lomh;)V

    .line 145
    .line 146
    .line 147
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 148
    .line 149
    const/16 v3, 0x1b

    .line 150
    .line 151
    if-gt v2, v3, :cond_1

    .line 152
    .line 153
    const-string v2, "clipboard"

    .line 154
    .line 155
    invoke-virtual {v1, v2}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 156
    .line 157
    .line 158
    move-result-object v2

    .line 159
    check-cast v2, Landroid/content/ClipboardManager;

    .line 160
    .line 161
    iput-object v2, v0, Lfsl;->c:Landroid/content/ClipboardManager;

    .line 162
    .line 163
    :cond_1
    iget-object v2, v0, Lfsl;->y:Lyce;

    .line 164
    .line 165
    new-instance v3, Lmi;

    .line 166
    .line 167
    const/16 v4, 0xf

    .line 168
    .line 169
    invoke-direct {v3, v0, v4}, Lmi;-><init>(Ljava/lang/Object;I)V

    .line 170
    .line 171
    .line 172
    invoke-interface {v2, v3}, Lyce;->execute(Ljava/lang/Runnable;)V

    .line 173
    .line 174
    .line 175
    invoke-virtual {v0}, Lfsl;->g()V

    .line 176
    .line 177
    .line 178
    new-instance v0, Lpoa;

    .line 179
    .line 180
    const v2, 0x7f170048

    .line 181
    .line 182
    .line 183
    invoke-direct {v0, p0, v1, v2}, Lpoa;-><init>(Ljava/lang/Object;Landroid/content/Context;I)V

    .line 184
    .line 185
    .line 186
    iput-object v0, p0, Lfsp;->g:Lpoa;

    .line 187
    .line 188
    iget-object v0, p0, Lfsp;->j:Lqhs;

    .line 189
    .line 190
    new-instance v2, Lftw;

    .line 191
    .line 192
    invoke-direct {v2, v1, v0}, Lftw;-><init>(Landroid/content/Context;Lqhs;)V

    .line 193
    .line 194
    .line 195
    iput-object v2, p0, Lfsp;->k:Lqhz;

    .line 196
    .line 197
    const/4 v0, 0x1

    .line 198
    new-array v1, v0, [Ljava/lang/Object;

    .line 199
    .line 200
    const/4 v3, 0x0

    .line 201
    aput-object v2, v1, v3

    .line 202
    .line 203
    iget-object p0, p0, Lfsp;->i:Lqhw;

    .line 204
    .line 205
    invoke-static {v1, v0}, Lxku;->y([Ljava/lang/Object;I)V

    .line 206
    .line 207
    .line 208
    new-instance v2, Lxed;

    .line 209
    .line 210
    invoke-direct {v2, v1, v0}, Lxed;-><init>([Ljava/lang/Object;I)V

    .line 211
    .line 212
    .line 213
    invoke-interface {p0, v2}, Lqhw;->b(Ljava/util/Collection;)Lqhw;

    .line 214
    .line 215
    .line 216
    return-void
.end method

.method public final k(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 0

    .line 1
    iput-object p1, p0, Lojv;->P:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    iget-object p0, p0, Lfsp;->f:Lfsl;

    .line 4
    .line 5
    iput-object p1, p0, Lfsl;->n:Landroid/view/inputmethod/EditorInfo;

    .line 6
    .line 7
    iput-boolean p2, p0, Lfsl;->r:Z

    .line 8
    .line 9
    iget-object p0, p0, Lfsl;->k:Lfqx;

    .line 10
    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    iput-object p1, p0, Lfqx;->m:Landroid/view/inputmethod/EditorInfo;

    .line 14
    .line 15
    iput-boolean p2, p0, Lfqx;->o:Z

    .line 16
    .line 17
    invoke-virtual {p0}, Lfqx;->j()V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 5

    .line 1
    invoke-virtual {p1}, Lojj;->j()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {p1}, Lojj;->a()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    iget-object p1, p1, Lojj;->a:Lqdz;

    .line 13
    .line 14
    sget-object v2, Lqdz;->a:Lqdz;

    .line 15
    .line 16
    if-ne p1, v2, :cond_8

    .line 17
    .line 18
    iget-object p0, p0, Lfsp;->f:Lfsl;

    .line 19
    .line 20
    iget-object p0, p0, Lfsl;->k:Lfqx;

    .line 21
    .line 22
    if-eqz p0, :cond_8

    .line 23
    .line 24
    const/16 p1, 0x15

    .line 25
    .line 26
    if-eq v0, p1, :cond_8

    .line 27
    .line 28
    const/16 p1, 0x16

    .line 29
    .line 30
    if-eq v0, p1, :cond_8

    .line 31
    .line 32
    const/16 p1, 0x13

    .line 33
    .line 34
    if-eq v0, p1, :cond_8

    .line 35
    .line 36
    const/16 p1, 0x14

    .line 37
    .line 38
    if-eq v0, p1, :cond_8

    .line 39
    .line 40
    const/4 p1, 0x4

    .line 41
    if-eq v0, p1, :cond_8

    .line 42
    .line 43
    invoke-virtual {p0}, Lfqx;->h()V

    .line 44
    .line 45
    .line 46
    return v1

    .line 47
    :cond_0
    invoke-virtual {p1}, Lojj;->a()I

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    const/16 v2, -0x2714

    .line 52
    .line 53
    if-eq v0, v2, :cond_1

    .line 54
    .line 55
    const/16 v2, -0x2778

    .line 56
    .line 57
    if-eq v0, v2, :cond_1

    .line 58
    .line 59
    const/16 v2, -0x27a7

    .line 60
    .line 61
    if-eq v0, v2, :cond_1

    .line 62
    .line 63
    const/16 v2, -0x27e2

    .line 64
    .line 65
    if-eq v0, v2, :cond_1

    .line 66
    .line 67
    const/16 v2, -0x272e

    .line 68
    .line 69
    if-ne v0, v2, :cond_2

    .line 70
    .line 71
    :cond_1
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    if-eqz v0, :cond_2

    .line 76
    .line 77
    iget-object v0, v0, Lqey;->e:Ljava/lang/Object;

    .line 78
    .line 79
    instance-of v2, v0, Lqge;

    .line 80
    .line 81
    if-eqz v2, :cond_2

    .line 82
    .line 83
    check-cast v0, Lqge;

    .line 84
    .line 85
    iput-object v0, p0, Lfsp;->c:Lqge;

    .line 86
    .line 87
    :cond_2
    invoke-virtual {p1}, Lojj;->k()Z

    .line 88
    .line 89
    .line 90
    move-result v0

    .line 91
    if-nez v0, :cond_8

    .line 92
    .line 93
    iget-object p0, p0, Lfsp;->f:Lfsl;

    .line 94
    .line 95
    iget-object p0, p0, Lfsl;->k:Lfqx;

    .line 96
    .line 97
    if-eqz p0, :cond_8

    .line 98
    .line 99
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    if-eqz v0, :cond_3

    .line 104
    .line 105
    iget v2, v0, Lqey;->c:I

    .line 106
    .line 107
    goto :goto_0

    .line 108
    :cond_3
    move v2, v1

    .line 109
    :goto_0
    const/16 v3, -0x27b2

    .line 110
    .line 111
    const/4 v4, 0x1

    .line 112
    if-ne v2, v3, :cond_7

    .line 113
    .line 114
    iget-object p1, v0, Lqey;->e:Ljava/lang/Object;

    .line 115
    .line 116
    instance-of v0, p1, Landroid/view/View;

    .line 117
    .line 118
    if-nez v0, :cond_4

    .line 119
    .line 120
    sget-object p0, Lfqx;->a:Lxhg;

    .line 121
    .line 122
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 123
    .line 124
    .line 125
    move-result-object p0

    .line 126
    check-cast p0, Lxhd;

    .line 127
    .line 128
    const/16 p1, 0x119

    .line 129
    .line 130
    const-string v0, "AutoPasteSuggestionHelper.java"

    .line 131
    .line 132
    const-string v2, "com/google/android/apps/inputmethod/libs/clipboard/AutoPasteSuggestionHelper"

    .line 133
    .line 134
    const-string v3, "consumeEvent"

    .line 135
    .line 136
    invoke-interface {p0, v2, v3, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    check-cast p0, Lxhd;

    .line 141
    .line 142
    const-string p1, "CLIPBOARD_SUGGESTION_SELECT_VIEW_BY_PK_ENTER received with bad key data."

    .line 143
    .line 144
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 145
    .line 146
    .line 147
    goto :goto_2

    .line 148
    :cond_4
    check-cast p1, Landroid/view/View;

    .line 149
    .line 150
    iget-object v0, p0, Lfqx;->u:Ljava/util/Map;

    .line 151
    .line 152
    invoke-interface {v0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 153
    .line 154
    .line 155
    move-result-object v0

    .line 156
    check-cast v0, Lfqz;

    .line 157
    .line 158
    sget-object v1, Lrbh;->d:Lrbh;

    .line 159
    .line 160
    if-eqz v0, :cond_6

    .line 161
    .line 162
    invoke-static {v0}, Lfqx;->n(Lfqz;)Z

    .line 163
    .line 164
    .line 165
    move-result v2

    .line 166
    if-eqz v2, :cond_5

    .line 167
    .line 168
    iget-object v2, p0, Lfqx;->v:Ljava/util/Set;

    .line 169
    .line 170
    invoke-interface {v2, p1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 171
    .line 172
    .line 173
    move-result v2

    .line 174
    invoke-virtual {p0, p1, v0, v1, v2}, Lfqx;->g(Landroid/view/View;Lfqz;Lrbh;Z)V

    .line 175
    .line 176
    .line 177
    goto :goto_1

    .line 178
    :cond_5
    invoke-virtual {p0, p1, v0, v1}, Lfqx;->f(Landroid/view/View;Lfqz;Lrbh;)V

    .line 179
    .line 180
    .line 181
    :cond_6
    :goto_1
    move v1, v4

    .line 182
    goto :goto_2

    .line 183
    :cond_7
    iget-object v0, p0, Lfqx;->k:Lwyx;

    .line 184
    .line 185
    if-eqz v0, :cond_8

    .line 186
    .line 187
    iget-object v0, p0, Lfqx;->i:Lrbk;

    .line 188
    .line 189
    if-eqz v0, :cond_8

    .line 190
    .line 191
    iget v0, p1, Lojj;->w:I

    .line 192
    .line 193
    if-eq v0, v4, :cond_8

    .line 194
    .line 195
    iget-object p1, p1, Lojj;->a:Lqdz;

    .line 196
    .line 197
    sget-object v0, Lqdz;->h:Lqdz;

    .line 198
    .line 199
    if-eq p1, v0, :cond_8

    .line 200
    .line 201
    sget-object v0, Lqdz;->i:Lqdz;

    .line 202
    .line 203
    if-eq p1, v0, :cond_8

    .line 204
    .line 205
    sget-object v0, Lqdz;->j:Lqdz;

    .line 206
    .line 207
    if-eq p1, v0, :cond_8

    .line 208
    .line 209
    invoke-static {v2}, Lkvl;->z(I)Z

    .line 210
    .line 211
    .line 212
    move-result p1

    .line 213
    if-nez p1, :cond_8

    .line 214
    .line 215
    invoke-virtual {p0}, Lfqx;->h()V

    .line 216
    .line 217
    .line 218
    :cond_8
    :goto_2
    return v1
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final t()Lfqz;
    .locals 2

    .line 1
    iget-object v0, p0, Lfsp;->h:Lfqz;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    iput-object v1, p0, Lfsp;->h:Lfqz;

    .line 5
    .line 6
    return-object v0
.end method

.method public final u()Lpfg;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    sget-object v0, Lfsp;->a:Lpgc;

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Loki;->x(Lpgc;)Lpfg;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public final v(Lfqz;Lyce;)Lycb;
    .locals 0

    .line 1
    iget-object p0, p0, Lfsp;->f:Lfsl;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Lfsl;->c(Lfqz;Lyce;)Lycb;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final w(Lftg;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lfsp;->f:Lfsl;

    .line 2
    .line 3
    iget-object p0, p0, Lfsl;->t:Ljava/util/Set;

    .line 4
    .line 5
    invoke-interface {p0, p1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final x()V
    .locals 0

    .line 1
    iget-object p0, p0, Lfsp;->f:Lfsl;

    .line 2
    .line 3
    invoke-virtual {p0}, Lfsl;->f()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final y(Lfqz;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lfsp;->f:Lfsl;

    .line 2
    .line 3
    iget-object p0, p0, Lfsl;->k:Lfqx;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lfqx;->k:Lwyx;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {v0, p1}, Lwyx;->contains(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    if-eqz p1, :cond_0

    .line 16
    .line 17
    const/4 p1, 0x7

    .line 18
    invoke-virtual {p0, p1}, Lfqx;->d(I)V

    .line 19
    .line 20
    .line 21
    :cond_0
    return-void
.end method

.method public final z(Ljava/util/Collection;)V
    .locals 2

    .line 1
    iget-object p0, p0, Lfsp;->f:Lfsl;

    .line 2
    .line 3
    iget-object p0, p0, Lfsl;->k:Lfqx;

    .line 4
    .line 5
    if-eqz p0, :cond_1

    .line 6
    .line 7
    iget-object v0, p0, Lfqx;->k:Lwyx;

    .line 8
    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    invoke-interface {p1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    check-cast v0, Lfqz;

    .line 26
    .line 27
    iget-object v1, p0, Lfqx;->k:Lwyx;

    .line 28
    .line 29
    if-eqz v1, :cond_0

    .line 30
    .line 31
    invoke-virtual {v1, v0}, Lwyx;->contains(Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    if-eqz v0, :cond_0

    .line 36
    .line 37
    const/16 p1, 0xa

    .line 38
    .line 39
    invoke-virtual {p0, p1}, Lfqx;->d(I)V

    .line 40
    .line 41
    .line 42
    goto :goto_1

    .line 43
    :cond_0
    goto :goto_0

    .line 44
    :cond_1
    :goto_1
    return-void
.end method
