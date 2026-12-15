.class public Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;
.super Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;
.source "PG"

# interfaces
.implements Lpnj;
.implements Lpni;


# static fields
.field private static final a:Lomh;

.field public static final c:Lxhg;


# instance fields
.field private final b:Leyh;

.field public final d:Ljava/util/Map;

.field public e:Lpnk;

.field public f:Lezj;

.field public g:Landroid/view/View;

.field public final h:Ladxy;

.field private final i:Ljava/util/List;

.field private j:Z

.field private k:Lpdb;

.field private final l:Leza;

.field private m:Lcom/google/android/apps/inputmethod/libs/latin5/DebugOverlayView;

.field private final n:Z

.field private final o:Lfar;

.field private final p:Lfap;

.field private final q:Lpvx;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->c:Lxhg;

    .line 8
    .line 9
    const-string v0, "prime_expression_animation"

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    invoke-static {v0}, Lply;->c(Lomh;)V

    .line 17
    .line 18
    .line 19
    sput-object v0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->a:Lomh;

    .line 20
    .line 21
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;)V
    .locals 9

    .line 1
    invoke-direct/range {p0 .. p5}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;-><init>(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;)V

    .line 2
    .line 3
    .line 4
    new-instance p3, Ljava/util/ArrayList;

    .line 5
    .line 6
    const/4 p5, 0x3

    .line 7
    invoke-direct {p3, p5}, Ljava/util/ArrayList;-><init>(I)V

    .line 8
    .line 9
    .line 10
    iput-object p3, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->i:Ljava/util/List;

    .line 11
    .line 12
    new-instance p3, Lazo;

    .line 13
    .line 14
    invoke-direct {p3}, Lazo;-><init>()V

    .line 15
    .line 16
    .line 17
    iput-object p3, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->d:Ljava/util/Map;

    .line 18
    .line 19
    const/4 p3, 0x0

    .line 20
    iput-boolean p3, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->j:Z

    .line 21
    .line 22
    new-instance p3, Ladxy;

    .line 23
    .line 24
    invoke-direct {p3, p0}, Ladxy;-><init>(Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    iput-object p3, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->h:Ladxy;

    .line 28
    .line 29
    new-instance p3, Lezh;

    .line 30
    .line 31
    invoke-direct {p3, p0}, Lezh;-><init>(Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;)V

    .line 32
    .line 33
    .line 34
    iput-object p3, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->q:Lpvx;

    .line 35
    .line 36
    new-instance v0, Leza;

    .line 37
    .line 38
    iget-object v4, p4, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->f:Lskw;

    .line 39
    .line 40
    iget-object p3, p4, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->q:Lqel;

    .line 41
    .line 42
    const p5, 0x7f0b0305

    .line 43
    .line 44
    .line 45
    const/4 v7, 0x0

    .line 46
    invoke-virtual {p3, p5, v7}, Lqel;->c(ILjava/lang/String;)Ljava/lang/CharSequence;

    .line 47
    .line 48
    .line 49
    move-result-object v5

    .line 50
    iget-object p3, p4, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->q:Lqel;

    .line 51
    .line 52
    const p5, 0x7f0b0300

    .line 53
    .line 54
    .line 55
    const/4 v8, 0x1

    .line 56
    invoke-virtual {p3, p5, v8}, Lqel;->d(IZ)Z

    .line 57
    .line 58
    .line 59
    move-result v6

    .line 60
    move-object v1, p1

    .line 61
    move-object v3, p2

    .line 62
    move-object v2, p4

    .line 63
    invoke-direct/range {v0 .. v6}, Leza;-><init>(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lpnq;Lskw;Ljava/lang/CharSequence;Z)V

    .line 64
    .line 65
    .line 66
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->l:Leza;

    .line 67
    .line 68
    invoke-direct {p0, p1}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->H(Landroid/content/Context;)V

    .line 69
    .line 70
    .line 71
    new-instance p1, Leyh;

    .line 72
    .line 73
    invoke-direct {p1}, Leyh;-><init>()V

    .line 74
    .line 75
    .line 76
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->b:Leyh;

    .line 77
    .line 78
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->B:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 79
    .line 80
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->q:Lqel;

    .line 81
    .line 82
    const p3, 0x7f0b0302

    .line 83
    .line 84
    .line 85
    invoke-virtual {p1, p3, v8}, Lqel;->d(IZ)Z

    .line 86
    .line 87
    .line 88
    move-result p1

    .line 89
    iput-boolean p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->n:Z

    .line 90
    .line 91
    sget-object p1, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->a:Lomh;

    .line 92
    .line 93
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object p1

    .line 97
    check-cast p1, Ljava/lang/Boolean;

    .line 98
    .line 99
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 100
    .line 101
    .line 102
    move-result p1

    .line 103
    if-eqz p1, :cond_0

    .line 104
    .line 105
    new-instance p1, Lfar;

    .line 106
    .line 107
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 108
    .line 109
    .line 110
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->o:Lfar;

    .line 111
    .line 112
    new-instance p3, Lfap;

    .line 113
    .line 114
    invoke-direct {p3, p2}, Lfap;-><init>(Lpnq;)V

    .line 115
    .line 116
    .line 117
    iput-object p3, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->p:Lfap;

    .line 118
    .line 119
    sget-object p0, Lqgi;->a:Lqgi;

    .line 120
    .line 121
    invoke-interface {p2, p0, p1}, Lpnq;->K(Lqgi;Lpnu;)V

    .line 122
    .line 123
    .line 124
    sget-object p0, Lqgi;->b:Lqgi;

    .line 125
    .line 126
    invoke-interface {p2, p0, p3}, Lpnq;->K(Lqgi;Lpnu;)V

    .line 127
    .line 128
    .line 129
    goto :goto_0

    .line 130
    :cond_0
    iput-object v7, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->o:Lfar;

    .line 131
    .line 132
    iput-object v7, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->p:Lfap;

    .line 133
    .line 134
    :goto_0
    return-void
.end method

.method private final G()V
    .locals 3

    .line 1
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->f:Lezj;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0}, Lezj;->a()V

    .line 7
    .line 8
    .line 9
    iput-object v1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->f:Lezj;

    .line 10
    .line 11
    :cond_0
    sget-object v0, Lqgi;->b:Lqgi;

    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    invoke-virtual {p0, v0, v2}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->ag(Lqgi;Z)Lpou;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    if-eqz p0, :cond_1

    .line 19
    .line 20
    invoke-virtual {p0, v1}, Lpou;->h(Ljava/util/List;)V

    .line 21
    .line 22
    .line 23
    :cond_1
    return-void
.end method

.method private final H(Landroid/content/Context;)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->w()Lpnk;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->e:Lpnk;

    .line 6
    .line 7
    new-instance v0, Lpdb;

    .line 8
    .line 9
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->z:Lpnq;

    .line 10
    .line 11
    invoke-direct {v0, v1}, Lpdb;-><init>(Lpnq;)V

    .line 12
    .line 13
    .line 14
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->k:Lpdb;

    .line 15
    .line 16
    invoke-virtual {v0, p1}, Lpdb;->b(Landroid/content/Context;)V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method private final I()Z
    .locals 2

    .line 1
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->B:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 2
    .line 3
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->q:Lqel;

    .line 4
    .line 5
    const v0, 0x7f0b02ed

    .line 6
    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    invoke-virtual {p0, v0, v1}, Lqel;->d(IZ)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method


# virtual methods
.method protected A()V
    .locals 0

    .line 1
    return-void
.end method

.method protected final B()V
    .locals 1

    .line 1
    sget-object v0, Lqgi;->b:Lqgi;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eW(Lqgi;)Landroid/view/View;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->l:Leza;

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Leza;->b(Landroid/view/View;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final synthetic b()Lqec;
    .locals 0

    .line 1
    sget-object p0, Lqec;->b:Lqec;

    .line 2
    .line 3
    return-object p0
.end method

.method public c(Ljava/util/List;Lozm;Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->e:Lpnk;

    .line 2
    .line 3
    invoke-interface {p0, p1, p2, p3}, Lpnk;->b(Ljava/util/List;Lozm;Z)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public e(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Object;)V
    .locals 2

    .line 1
    invoke-super {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->e(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->eO()Lpvz;

    .line 5
    .line 6
    .line 7
    move-result-object p2

    .line 8
    sget-object v0, Lqgi;->a:Lqgi;

    .line 9
    .line 10
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->q:Lpvx;

    .line 11
    .line 12
    invoke-interface {p2, v0, v1}, Lpvz;->h(Lqgi;Lpvx;)Z

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->B()V

    .line 16
    .line 17
    .line 18
    iget-boolean p2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->j:Z

    .line 19
    .line 20
    invoke-direct {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->I()Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-eq p2, v0, :cond_0

    .line 25
    .line 26
    iget-object p2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->y:Landroid/content/Context;

    .line 27
    .line 28
    invoke-direct {p0, p2}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->H(Landroid/content/Context;)V

    .line 29
    .line 30
    .line 31
    :cond_0
    iget-object p2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->e:Lpnk;

    .line 32
    .line 33
    invoke-interface {p2}, Lpnk;->q()V

    .line 34
    .line 35
    .line 36
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->k:Lpdb;

    .line 37
    .line 38
    invoke-virtual {p0, p1}, Lpdb;->g(Landroid/view/inputmethod/EditorInfo;)V

    .line 39
    .line 40
    .line 41
    return-void
.end method

.method public final eB()Ljava/lang/String;
    .locals 4

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->ah()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-nez v1, :cond_1

    .line 10
    .line 11
    invoke-super {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eN()Lmrd;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-interface {v1}, Lmrd;->u()Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->y:Landroid/content/Context;

    .line 20
    .line 21
    const/4 v2, 0x0

    .line 22
    const/4 v3, 0x1

    .line 23
    if-eqz v1, :cond_0

    .line 24
    .line 25
    new-array v1, v3, [Ljava/lang/Object;

    .line 26
    .line 27
    aput-object v0, v1, v2

    .line 28
    .line 29
    const v0, 0x7f1405bc

    .line 30
    .line 31
    .line 32
    invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    goto :goto_0

    .line 37
    :cond_0
    new-array v1, v3, [Ljava/lang/Object;

    .line 38
    .line 39
    aput-object v0, v1, v2

    .line 40
    .line 41
    const v0, 0x7f1405bd

    .line 42
    .line 43
    .line 44
    invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    goto :goto_0

    .line 49
    :cond_1
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->y:Landroid/content/Context;

    .line 50
    .line 51
    const v0, 0x7f141167

    .line 52
    .line 53
    .line 54
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    :goto_0
    return-object p0
.end method

.method protected eH(JJ)V
    .locals 5

    .line 1
    invoke-super {p0, p1, p2, p3, p4}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eH(JJ)V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->e:Lpnk;

    .line 5
    .line 6
    invoke-interface {v0, p1, p2, p3, p4}, Lpnk;->e(JJ)V

    .line 7
    .line 8
    .line 9
    sget-boolean v0, Lmqs;->a:Z

    .line 10
    .line 11
    if-nez v0, :cond_5

    .line 12
    .line 13
    invoke-virtual {p0, p1, p2, p3, p4}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->eU(JJ)I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    xor-long/2addr p1, p3

    .line 18
    sget-wide v1, Lqgd;->N:J

    .line 19
    .line 20
    and-long/2addr p1, v1

    .line 21
    const-wide/16 v3, 0x0

    .line 22
    .line 23
    cmp-long p1, p1, v3

    .line 24
    .line 25
    const/4 p2, 0x0

    .line 26
    if-eqz p1, :cond_3

    .line 27
    .line 28
    and-long/2addr p3, v1

    .line 29
    sget-wide v1, Lqgd;->t:J

    .line 30
    .line 31
    cmp-long p1, p3, v1

    .line 32
    .line 33
    if-nez p1, :cond_0

    .line 34
    .line 35
    const p2, 0x7f14084b

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    sget-wide v1, Lqgd;->u:J

    .line 40
    .line 41
    cmp-long p1, p3, v1

    .line 42
    .line 43
    if-nez p1, :cond_1

    .line 44
    .line 45
    const p2, 0x7f14084c

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_1
    sget-wide v1, Lqgd;->v:J

    .line 50
    .line 51
    cmp-long p1, p3, v1

    .line 52
    .line 53
    if-nez p1, :cond_2

    .line 54
    .line 55
    const p2, 0x7f14084d

    .line 56
    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_2
    sget-wide v1, Lqgd;->w:J

    .line 60
    .line 61
    cmp-long p1, p3, v1

    .line 62
    .line 63
    if-nez p1, :cond_3

    .line 64
    .line 65
    const p2, 0x7f14084e

    .line 66
    .line 67
    .line 68
    :cond_3
    :goto_0
    if-eqz v0, :cond_4

    .line 69
    .line 70
    invoke-super {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eN()Lmrd;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    invoke-interface {p0, v0}, Lmrd;->a(I)Lycb;

    .line 75
    .line 76
    .line 77
    goto :goto_1

    .line 78
    :cond_4
    if-eqz p2, :cond_5

    .line 79
    .line 80
    invoke-super {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eN()Lmrd;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    invoke-interface {p0, p2}, Lmrd;->a(I)Lycb;

    .line 85
    .line 86
    .line 87
    :cond_5
    :goto_1
    return-void
.end method

.method public final eI(ILcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)Z
    .locals 2

    .line 1
    sget-object v0, Lqge;->b:Lqge;

    .line 2
    .line 3
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->w:Lqge;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_1

    .line 10
    .line 11
    iget-boolean p0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->F:Z

    .line 12
    .line 13
    if-nez p0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x0

    .line 18
    goto :goto_0

    .line 19
    :cond_1
    invoke-super {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eI(ILcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)Z

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    :goto_0
    return p0
.end method

.method public final eO()Lpvz;
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->z:Lpnq;

    .line 2
    .line 3
    invoke-interface {p0}, Lpnq;->A()Lpvz;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method protected eU(JJ)I
    .locals 0

    .line 1
    invoke-static {p1, p2, p3, p4}, Lqev;->s(JJ)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public f()V
    .locals 3

    .line 1
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->e:Lpnk;

    .line 2
    .line 3
    invoke-interface {v0}, Lpnk;->eP()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->k:Lpdb;

    .line 7
    .line 8
    invoke-virtual {v0}, Lpdb;->h()V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->l:Leza;

    .line 12
    .line 13
    invoke-virtual {v0}, Leza;->c()V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->eO()Lpvz;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    sget-object v1, Lqgi;->a:Lqgi;

    .line 21
    .line 22
    iget-object v2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->q:Lpvx;

    .line 23
    .line 24
    invoke-interface {v0, v1, v2}, Lpvz;->r(Lqgi;Lpvx;)V

    .line 25
    .line 26
    .line 27
    const/4 v0, 0x0

    .line 28
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->g:Landroid/view/View;

    .line 29
    .line 30
    invoke-super {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->f()V

    .line 31
    .line 32
    .line 33
    return-void
.end method

.method public final fa(Lojj;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->z:Lpnq;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lpnq;->O(Lojj;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public fb(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)V
    .locals 2

    .line 1
    iget-object v0, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->b:Lqgi;

    .line 2
    .line 3
    sget-object v1, Lqgi;->b:Lqgi;

    .line 4
    .line 5
    if-ne v0, v1, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->z(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->e:Lpnk;

    .line 11
    .line 12
    invoke-interface {v1, p1, p2}, Lpnk;->fb(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)V

    .line 13
    .line 14
    .line 15
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->k:Lpdb;

    .line 16
    .line 17
    invoke-virtual {p0, p1, v0}, Lpdb;->i(Landroid/view/View;Lqgi;)V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public fc(Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)V
    .locals 2

    .line 1
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->b:Lqgi;

    .line 2
    .line 3
    sget-object v1, Lqgi;->b:Lqgi;

    .line 4
    .line 5
    if-ne v0, v1, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->A()V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    sget-object v1, Lqgi;->a:Lqgi;

    .line 12
    .line 13
    if-ne v0, v1, :cond_1

    .line 14
    .line 15
    const/4 v1, 0x0

    .line 16
    iput-object v1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->g:Landroid/view/View;

    .line 17
    .line 18
    :cond_1
    :goto_0
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->e:Lpnk;

    .line 19
    .line 20
    invoke-interface {v1, p1}, Lpnk;->fc(Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)V

    .line 21
    .line 22
    .line 23
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->k:Lpdb;

    .line 24
    .line 25
    invoke-virtual {p0, v0}, Lpdb;->j(Lqgi;)V

    .line 26
    .line 27
    .line 28
    return-void
.end method

.method public final i(IZ)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->z:Lpnq;

    .line 2
    .line 3
    const/4 p2, 0x0

    .line 4
    invoke-interface {p0, p1, p2}, Lpnq;->ab(IZ)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final j(Lozm;Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->z:Lpnq;

    .line 2
    .line 3
    invoke-interface {p0, p1, p2}, Lpnq;->ad(Lozm;Z)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final k(Ljava/util/List;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->I()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->e:Lpnk;

    .line 8
    .line 9
    instance-of v0, p0, Leyo;

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    check-cast p0, Leyo;

    .line 14
    .line 15
    invoke-virtual {p0, p1}, Lpol;->c(Ljava/util/List;)V

    .line 16
    .line 17
    .line 18
    :cond_0
    return-void
.end method

.method public final l(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->e:Lpnk;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lpnk;->a(Z)I

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public m(Lojj;)Z
    .locals 36

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v6, p1

    .line 4
    .line 5
    const-string v0, "LatinPrimeKeyboard.consumeEvent"

    .line 6
    .line 7
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    :try_start_0
    invoke-virtual {v6}, Lojj;->g()Lqey;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    const/4 v7, 0x0

    .line 15
    if-eqz v0, :cond_2b

    .line 16
    .line 17
    iget-boolean v2, v1, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->n:Z

    .line 18
    .line 19
    const-wide/16 v3, 0x0

    .line 20
    .line 21
    const/4 v8, 0x0

    .line 22
    const/4 v9, 0x1

    .line 23
    if-eqz v2, :cond_1

    .line 24
    .line 25
    iget v2, v0, Lqey;->c:I

    .line 26
    .line 27
    const/16 v5, -0x273b

    .line 28
    .line 29
    if-ne v2, v5, :cond_1

    .line 30
    .line 31
    iget-wide v10, v1, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->E:J

    .line 32
    .line 33
    sget-wide v12, Lqgd;->s:J

    .line 34
    .line 35
    and-long/2addr v12, v10

    .line 36
    cmp-long v2, v12, v3

    .line 37
    .line 38
    if-eqz v2, :cond_0

    .line 39
    .line 40
    sget-wide v14, Lqgd;->t:J

    .line 41
    .line 42
    cmp-long v2, v12, v14

    .line 43
    .line 44
    if-eqz v2, :cond_0

    .line 45
    .line 46
    invoke-virtual {v1, v10, v11, v14, v15}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->ak(JJ)V

    .line 47
    .line 48
    .line 49
    new-instance v2, Lojj;

    .line 50
    .line 51
    invoke-direct {v2}, Lojj;-><init>()V

    .line 52
    .line 53
    .line 54
    sget-object v5, Lqdz;->a:Lqdz;

    .line 55
    .line 56
    iput-object v5, v2, Lojj;->a:Lqdz;

    .line 57
    .line 58
    invoke-virtual {v2}, Lojj;->r()V

    .line 59
    .line 60
    .line 61
    new-instance v5, Lqey;

    .line 62
    .line 63
    const/16 v10, -0x2739

    .line 64
    .line 65
    const v11, 0x7fffffff

    .line 66
    .line 67
    .line 68
    invoke-direct {v5, v10, v8, v8, v11}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 69
    .line 70
    .line 71
    invoke-virtual {v2, v5}, Lojj;->o(Lqey;)V

    .line 72
    .line 73
    .line 74
    invoke-super {v1, v2}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->m(Lojj;)Z

    .line 75
    .line 76
    .line 77
    :cond_0
    iget-object v2, v1, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->z:Lpnq;

    .line 78
    .line 79
    invoke-interface {v2}, Lpnq;->D()Lqhw;

    .line 80
    .line 81
    .line 82
    move-result-object v2

    .line 83
    sget-object v5, Lqit;->h:Lqit;

    .line 84
    .line 85
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 86
    .line 87
    .line 88
    move-result-object v10

    .line 89
    new-array v11, v9, [Ljava/lang/Object;

    .line 90
    .line 91
    aput-object v10, v11, v7

    .line 92
    .line 93
    invoke-interface {v2, v5, v11}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 94
    .line 95
    .line 96
    :cond_1
    iget v0, v0, Lqey;->c:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 97
    .line 98
    const/16 v2, -0x2753

    .line 99
    .line 100
    const-string v5, "com/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard"

    .line 101
    .line 102
    const-string v10, "LatinPrimeKeyboard.java"

    .line 103
    .line 104
    if-ne v0, v2, :cond_1f

    .line 105
    .line 106
    :try_start_1
    iget-object v0, v1, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->B:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 107
    .line 108
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 109
    .line 110
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->g:Ljava/lang/String;

    .line 111
    .line 112
    if-nez v0, :cond_2

    .line 113
    .line 114
    sget-object v0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->c:Lxhg;

    .line 115
    .line 116
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 117
    .line 118
    .line 119
    move-result-object v0

    .line 120
    check-cast v0, Lxhd;

    .line 121
    .line 122
    const-string v1, "consumeEvent"

    .line 123
    .line 124
    const/16 v2, 0x15c

    .line 125
    .line 126
    invoke-interface {v0, v5, v1, v2, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 127
    .line 128
    .line 129
    move-result-object v0

    .line 130
    check-cast v0, Lxhd;

    .line 131
    .line 132
    const-string v1, "consumeEvent() : UPDATE_DYNAMIC_KEYS, no dynamic layout"

    .line 133
    .line 134
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 135
    .line 136
    .line 137
    goto/16 :goto_10

    .line 138
    .line 139
    :cond_2
    iget-object v0, v6, Lojj;->b:[Lqey;

    .line 140
    .line 141
    aget-object v0, v0, v7

    .line 142
    .line 143
    iget-object v0, v0, Lqey;->e:Ljava/lang/Object;

    .line 144
    .line 145
    check-cast v0, Ljava/util/List;

    .line 146
    .line 147
    sget-object v2, Lqgi;->b:Lqgi;

    .line 148
    .line 149
    invoke-virtual {v1, v2, v9}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->ag(Lqgi;Z)Lpou;

    .line 150
    .line 151
    .line 152
    move-result-object v2

    .line 153
    if-eqz v2, :cond_1e

    .line 154
    .line 155
    if-eqz v0, :cond_1d

    .line 156
    .line 157
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 158
    .line 159
    .line 160
    move-result v5

    .line 161
    if-nez v5, :cond_1d

    .line 162
    .line 163
    iget-object v1, v1, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->b:Leyh;

    .line 164
    .line 165
    iget-object v5, v1, Leyh;->d:Lqfe;

    .line 166
    .line 167
    invoke-virtual {v5}, Lqfe;->g()V

    .line 168
    .line 169
    .line 170
    iget-object v6, v1, Leyh;->e:Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;

    .line 171
    .line 172
    if-nez v6, :cond_3

    .line 173
    .line 174
    iget-object v6, v2, Lpou;->a:Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 175
    .line 176
    iget-object v6, v6, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;

    .line 177
    .line 178
    iput-object v6, v1, Leyh;->e:Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;

    .line 179
    .line 180
    :cond_3
    iget-object v6, v1, Leyh;->e:Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;

    .line 181
    .line 182
    iget-object v6, v6, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->b:Landroid/util/SparseArray;

    .line 183
    .line 184
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 185
    .line 186
    .line 187
    move-result-object v0

    .line 188
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 189
    .line 190
    .line 191
    move-result v10

    .line 192
    if-eqz v10, :cond_1c

    .line 193
    .line 194
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 195
    .line 196
    .line 197
    move-result-object v10

    .line 198
    check-cast v10, Lzbp;

    .line 199
    .line 200
    iget v11, v10, Lzbp;->c:I

    .line 201
    .line 202
    iget-boolean v12, v10, Lzbp;->d:Z

    .line 203
    .line 204
    if-eq v9, v12, :cond_4

    .line 205
    .line 206
    move-wide v15, v3

    .line 207
    goto :goto_1

    .line 208
    :cond_4
    const-wide/16 v15, 0x1

    .line 209
    .line 210
    :goto_1
    invoke-virtual {v6, v11}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 211
    .line 212
    .line 213
    move-result-object v12

    .line 214
    check-cast v12, Lqhc;

    .line 215
    .line 216
    if-eqz v12, :cond_1a

    .line 217
    .line 218
    move-wide/from16 v17, v3

    .line 219
    .line 220
    iget-object v3, v12, Lqhc;->a:[J

    .line 221
    .line 222
    array-length v4, v3

    .line 223
    move v13, v7

    .line 224
    const-wide/16 p0, 0x1

    .line 225
    .line 226
    :goto_2
    if-ge v13, v4, :cond_1b

    .line 227
    .line 228
    move v14, v7

    .line 229
    aget-wide v7, v3, v13

    .line 230
    .line 231
    and-long v19, v7, p0

    .line 232
    .line 233
    cmp-long v19, v19, v15

    .line 234
    .line 235
    if-nez v19, :cond_18

    .line 236
    .line 237
    move/from16 v19, v14

    .line 238
    .line 239
    iget v14, v10, Lzbp;->b:I

    .line 240
    .line 241
    const/4 v9, 0x4

    .line 242
    and-int/2addr v14, v9

    .line 243
    if-eqz v14, :cond_18

    .line 244
    .line 245
    invoke-virtual {v12, v7, v8}, Lqhc;->b(J)Ljava/lang/Object;

    .line 246
    .line 247
    .line 248
    move-result-object v14

    .line 249
    check-cast v14, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 250
    .line 251
    sget-wide v21, Lqgd;->N:J

    .line 252
    .line 253
    and-long v21, v7, v21

    .line 254
    .line 255
    cmp-long v23, v21, v17

    .line 256
    .line 257
    if-lez v23, :cond_5

    .line 258
    .line 259
    sget-wide v23, Lqgd;->t:J

    .line 260
    .line 261
    cmp-long v21, v21, v23

    .line 262
    .line 263
    if-eqz v21, :cond_5

    .line 264
    .line 265
    move-object/from16 v22, v0

    .line 266
    .line 267
    const/4 v9, 0x1

    .line 268
    new-array v0, v9, [J

    .line 269
    .line 270
    aput-wide v7, v0, v19

    .line 271
    .line 272
    invoke-virtual {v5, v11, v14, v0}, Lqfe;->e(ILcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;[J)V

    .line 273
    .line 274
    .line 275
    goto/16 :goto_9

    .line 276
    .line 277
    :cond_5
    move-object/from16 v22, v0

    .line 278
    .line 279
    if-eqz v14, :cond_19

    .line 280
    .line 281
    iget-object v0, v10, Lzbp;->e:Lzde;

    .line 282
    .line 283
    if-nez v0, :cond_6

    .line 284
    .line 285
    sget-object v0, Lzde;->a:Lzde;

    .line 286
    .line 287
    :cond_6
    const-string v9, "DynamicKeyMappingManager.java"

    .line 288
    .line 289
    move-object/from16 v23, v3

    .line 290
    .line 291
    iget-object v3, v1, Leyh;->b:Lqgs;

    .line 292
    .line 293
    invoke-virtual {v3}, Lqgs;->s()V

    .line 294
    .line 295
    .line 296
    invoke-virtual {v3, v14}, Lqgs;->m(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 297
    .line 298
    .line 299
    invoke-virtual {v3}, Lqgs;->k()V

    .line 300
    .line 301
    .line 302
    invoke-virtual {v3}, Lqgs;->l()V

    .line 303
    .line 304
    .line 305
    invoke-static {}, Leyg;->values()[Leyg;

    .line 306
    .line 307
    .line 308
    move-result-object v24

    .line 309
    move/from16 v25, v4

    .line 310
    .line 311
    invoke-static/range {v24 .. v24}, Lj$/util/DesugarArrays;->stream([Ljava/lang/Object;)Lj$/util/stream/Stream;

    .line 312
    .line 313
    .line 314
    move-result-object v4

    .line 315
    move-object/from16 v24, v6

    .line 316
    .line 317
    iget-object v6, v14, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->g:Lwyx;

    .line 318
    .line 319
    move-wide/from16 v26, v7

    .line 320
    .line 321
    invoke-virtual {v6}, Lwyx;->size()I

    .line 322
    .line 323
    .line 324
    move-result v7

    .line 325
    int-to-long v7, v7

    .line 326
    invoke-interface {v4, v7, v8}, Lj$/util/stream/Stream;->limit(J)Lj$/util/stream/Stream;

    .line 327
    .line 328
    .line 329
    move-result-object v4

    .line 330
    sget-object v7, Lwwd;->a:Lj$/util/stream/Collector;

    .line 331
    .line 332
    invoke-interface {v4, v7}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 333
    .line 334
    .line 335
    move-result-object v4

    .line 336
    check-cast v4, Lwyx;

    .line 337
    .line 338
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 339
    .line 340
    .line 341
    move-result v7

    .line 342
    move/from16 v8, v19

    .line 343
    .line 344
    :goto_3
    if-ge v8, v7, :cond_14

    .line 345
    .line 346
    invoke-interface {v4, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 347
    .line 348
    .line 349
    move-result-object v28

    .line 350
    check-cast v28, Leyg;

    .line 351
    .line 352
    move-object/from16 v29, v4

    .line 353
    .line 354
    invoke-virtual/range {v28 .. v28}, Leyg;->ordinal()I

    .line 355
    .line 356
    .line 357
    move-result v4

    .line 358
    move/from16 v30, v7

    .line 359
    .line 360
    invoke-virtual/range {v28 .. v28}, Leyg;->ordinal()I

    .line 361
    .line 362
    .line 363
    move-result v7

    .line 364
    move/from16 v31, v8

    .line 365
    .line 366
    const/4 v8, 0x2

    .line 367
    if-eqz v7, :cond_b

    .line 368
    .line 369
    move-object/from16 v33, v12

    .line 370
    .line 371
    const/4 v12, 0x1

    .line 372
    if-eq v7, v12, :cond_a

    .line 373
    .line 374
    if-eq v7, v8, :cond_9

    .line 375
    .line 376
    const/4 v12, 0x3

    .line 377
    if-eq v7, v12, :cond_8

    .line 378
    .line 379
    const/4 v12, 0x4

    .line 380
    if-ne v7, v12, :cond_7

    .line 381
    .line 382
    iget-object v7, v0, Lzde;->f:Ljava/lang/String;

    .line 383
    .line 384
    goto :goto_4

    .line 385
    :cond_7
    new-instance v0, Ljava/lang/RuntimeException;

    .line 386
    .line 387
    const/4 v1, 0x0

    .line 388
    invoke-direct {v0, v1, v1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 389
    .line 390
    .line 391
    throw v0

    .line 392
    :cond_8
    iget-object v7, v0, Lzde;->e:Ljava/lang/String;

    .line 393
    .line 394
    goto :goto_4

    .line 395
    :cond_9
    iget-object v7, v0, Lzde;->d:Ljava/lang/String;

    .line 396
    .line 397
    goto :goto_4

    .line 398
    :cond_a
    iget-object v7, v0, Lzde;->c:Ljava/lang/String;

    .line 399
    .line 400
    goto :goto_4

    .line 401
    :cond_b
    move-object/from16 v33, v12

    .line 402
    .line 403
    iget-object v7, v0, Lzde;->b:Ljava/lang/String;

    .line 404
    .line 405
    :goto_4
    invoke-virtual/range {v28 .. v28}, Leyg;->ordinal()I

    .line 406
    .line 407
    .line 408
    move-result v12

    .line 409
    if-eqz v12, :cond_10

    .line 410
    .line 411
    move/from16 v28, v13

    .line 412
    .line 413
    const/4 v13, 0x1

    .line 414
    if-eq v12, v13, :cond_f

    .line 415
    .line 416
    if-eq v12, v8, :cond_e

    .line 417
    .line 418
    const/4 v8, 0x3

    .line 419
    if-eq v12, v8, :cond_d

    .line 420
    .line 421
    const/4 v8, 0x4

    .line 422
    if-ne v12, v8, :cond_c

    .line 423
    .line 424
    sget-object v12, Lqdz;->f:Lqdz;

    .line 425
    .line 426
    move-object v13, v12

    .line 427
    goto :goto_5

    .line 428
    :cond_c
    new-instance v0, Ljava/lang/RuntimeException;

    .line 429
    .line 430
    const/4 v12, 0x0

    .line 431
    invoke-direct {v0, v12, v12}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 432
    .line 433
    .line 434
    throw v0

    .line 435
    :cond_d
    sget-object v13, Lqdz;->e:Lqdz;

    .line 436
    .line 437
    goto :goto_5

    .line 438
    :cond_e
    sget-object v13, Lqdz;->d:Lqdz;

    .line 439
    .line 440
    goto :goto_5

    .line 441
    :cond_f
    sget-object v13, Lqdz;->c:Lqdz;

    .line 442
    .line 443
    goto :goto_5

    .line 444
    :cond_10
    move/from16 v28, v13

    .line 445
    .line 446
    sget-object v13, Lqdz;->a:Lqdz;

    .line 447
    .line 448
    :goto_5
    invoke-virtual {v14, v13}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->a(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 449
    .line 450
    .line 451
    move-result-object v8
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 452
    const-string v12, "No action def found: %s for label: \'%s\' for key: %s"

    .line 453
    .line 454
    move-wide/from16 v34, v15

    .line 455
    .line 456
    const-string v15, "transformSoftKeyDef"

    .line 457
    .line 458
    move-object/from16 v16, v2

    .line 459
    .line 460
    const-string v2, "com/google/android/apps/inputmethod/latin/keyboard/DynamicKeyMappingManager"

    .line 461
    .line 462
    if-nez v8, :cond_11

    .line 463
    .line 464
    :try_start_2
    iget-object v8, v14, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->h:[I

    .line 465
    .line 466
    aget v8, v8, v4

    .line 467
    .line 468
    invoke-virtual {v6, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 469
    .line 470
    .line 471
    move-result-object v4

    .line 472
    check-cast v4, Ljava/lang/CharSequence;

    .line 473
    .line 474
    invoke-virtual {v3, v8, v4}, Lqgs;->j(ILjava/lang/CharSequence;)V

    .line 475
    .line 476
    .line 477
    sget-object v4, Leyh;->a:Lxhg;

    .line 478
    .line 479
    invoke-virtual {v4}, Lxgw;->c()Lxhu;

    .line 480
    .line 481
    .line 482
    move-result-object v4

    .line 483
    check-cast v4, Lxhd;

    .line 484
    .line 485
    const/16 v8, 0xac

    .line 486
    .line 487
    invoke-interface {v4, v2, v15, v8, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 488
    .line 489
    .line 490
    move-result-object v2

    .line 491
    check-cast v2, Lxhd;

    .line 492
    .line 493
    invoke-interface {v2, v12, v13, v7, v14}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 494
    .line 495
    .line 496
    move-object/from16 v32, v5

    .line 497
    .line 498
    goto :goto_6

    .line 499
    :cond_11
    invoke-virtual {v7}, Ljava/lang/String;->length()I

    .line 500
    .line 501
    .line 502
    move-result v32

    .line 503
    if-lez v32, :cond_13

    .line 504
    .line 505
    move-object/from16 v32, v5

    .line 506
    .line 507
    iget-object v5, v14, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->h:[I

    .line 508
    .line 509
    aget v4, v5, v4

    .line 510
    .line 511
    invoke-virtual {v3, v4, v7}, Lqgs;->j(ILjava/lang/CharSequence;)V

    .line 512
    .line 513
    .line 514
    iget-object v4, v1, Leyh;->c:Lqea;

    .line 515
    .line 516
    invoke-virtual {v4}, Lqea;->m()V

    .line 517
    .line 518
    .line 519
    invoke-virtual {v4, v8}, Lqea;->k(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V

    .line 520
    .line 521
    .line 522
    filled-new-array {v7}, [Ljava/lang/String;

    .line 523
    .line 524
    .line 525
    move-result-object v5

    .line 526
    invoke-virtual {v4, v5}, Lqea;->v([Ljava/lang/String;)V

    .line 527
    .line 528
    .line 529
    invoke-virtual {v4}, Lqea;->b()Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 530
    .line 531
    .line 532
    move-result-object v4

    .line 533
    if-eqz v4, :cond_12

    .line 534
    .line 535
    invoke-virtual {v3, v4}, Lqgs;->q(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V

    .line 536
    .line 537
    .line 538
    goto :goto_6

    .line 539
    :cond_12
    sget-object v4, Leyh;->a:Lxhg;

    .line 540
    .line 541
    invoke-virtual {v4}, Lxgw;->c()Lxhu;

    .line 542
    .line 543
    .line 544
    move-result-object v4

    .line 545
    check-cast v4, Lxhd;

    .line 546
    .line 547
    const/16 v5, 0xc2

    .line 548
    .line 549
    invoke-interface {v4, v2, v15, v5, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 550
    .line 551
    .line 552
    move-result-object v2

    .line 553
    check-cast v2, Lxhd;

    .line 554
    .line 555
    invoke-interface {v2, v12, v13, v7, v14}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 556
    .line 557
    .line 558
    goto :goto_6

    .line 559
    :cond_13
    move-object/from16 v32, v5

    .line 560
    .line 561
    iget-object v2, v14, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->h:[I

    .line 562
    .line 563
    aget v2, v2, v4

    .line 564
    .line 565
    invoke-virtual {v6, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 566
    .line 567
    .line 568
    move-result-object v4

    .line 569
    check-cast v4, Ljava/lang/CharSequence;

    .line 570
    .line 571
    invoke-virtual {v3, v2, v4}, Lqgs;->j(ILjava/lang/CharSequence;)V

    .line 572
    .line 573
    .line 574
    invoke-virtual {v3, v8}, Lqgs;->q(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V

    .line 575
    .line 576
    .line 577
    :goto_6
    add-int/lit8 v8, v31, 0x1

    .line 578
    .line 579
    move-object/from16 v2, v16

    .line 580
    .line 581
    move/from16 v13, v28

    .line 582
    .line 583
    move-object/from16 v4, v29

    .line 584
    .line 585
    move/from16 v7, v30

    .line 586
    .line 587
    move-object/from16 v5, v32

    .line 588
    .line 589
    move-object/from16 v12, v33

    .line 590
    .line 591
    move-wide/from16 v15, v34

    .line 592
    .line 593
    goto/16 :goto_3

    .line 594
    .line 595
    :cond_14
    move-object/from16 v32, v5

    .line 596
    .line 597
    move-object/from16 v33, v12

    .line 598
    .line 599
    move/from16 v28, v13

    .line 600
    .line 601
    move-wide/from16 v34, v15

    .line 602
    .line 603
    move-object/from16 v16, v2

    .line 604
    .line 605
    iget-object v0, v0, Lzde;->g:Laaxu;

    .line 606
    .line 607
    sget-object v2, Lqdz;->b:Lqdz;

    .line 608
    .line 609
    invoke-virtual {v14, v2}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->a(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 610
    .line 611
    .line 612
    move-result-object v2

    .line 613
    if-eqz v2, :cond_17

    .line 614
    .line 615
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 616
    .line 617
    .line 618
    move-result v4

    .line 619
    iget-object v5, v2, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->d:Lwyx;

    .line 620
    .line 621
    invoke-virtual {v5}, Lwyx;->size()I

    .line 622
    .line 623
    .line 624
    move-result v5

    .line 625
    if-ne v4, v5, :cond_17

    .line 626
    .line 627
    new-instance v4, Ljava/util/ArrayList;

    .line 628
    .line 629
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 630
    .line 631
    .line 632
    move-result v5

    .line 633
    invoke-direct {v4, v5}, Ljava/util/ArrayList;-><init>(I)V

    .line 634
    .line 635
    .line 636
    move/from16 v14, v19

    .line 637
    .line 638
    :goto_7
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 639
    .line 640
    .line 641
    move-result v5

    .line 642
    if-ge v14, v5, :cond_16

    .line 643
    .line 644
    invoke-interface {v0, v14}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 645
    .line 646
    .line 647
    move-result-object v5

    .line 648
    check-cast v5, Ljava/lang/String;

    .line 649
    .line 650
    invoke-virtual {v5}, Ljava/lang/String;->length()I

    .line 651
    .line 652
    .line 653
    move-result v5

    .line 654
    if-lez v5, :cond_15

    .line 655
    .line 656
    invoke-interface {v0, v14}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 657
    .line 658
    .line 659
    move-result-object v5

    .line 660
    check-cast v5, Ljava/lang/String;

    .line 661
    .line 662
    invoke-interface {v4, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 663
    .line 664
    .line 665
    goto :goto_8

    .line 666
    :cond_15
    invoke-virtual {v2, v14}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c(I)Ljava/lang/String;

    .line 667
    .line 668
    .line 669
    move-result-object v5

    .line 670
    invoke-interface {v4, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 671
    .line 672
    .line 673
    :goto_8
    add-int/lit8 v14, v14, 0x1

    .line 674
    .line 675
    goto :goto_7

    .line 676
    :cond_16
    iget-object v0, v1, Leyh;->c:Lqea;

    .line 677
    .line 678
    invoke-virtual {v0}, Lqea;->m()V

    .line 679
    .line 680
    .line 681
    invoke-virtual {v0, v2}, Lqea;->k(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V

    .line 682
    .line 683
    .line 684
    invoke-virtual {v0, v4}, Lqea;->s(Ljava/util/List;)V

    .line 685
    .line 686
    .line 687
    invoke-virtual {v0}, Lqea;->b()Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 688
    .line 689
    .line 690
    move-result-object v0

    .line 691
    if-eqz v0, :cond_17

    .line 692
    .line 693
    invoke-virtual {v3, v0}, Lqgs;->q(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V

    .line 694
    .line 695
    .line 696
    :cond_17
    invoke-virtual {v3}, Lqgs;->b()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 697
    .line 698
    .line 699
    move-result-object v0

    .line 700
    iget-boolean v2, v10, Lzbp;->d:Z

    .line 701
    .line 702
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->g:Lwyx;

    .line 703
    .line 704
    move/from16 v14, v19

    .line 705
    .line 706
    invoke-virtual {v2, v14}, Lwyx;->get(I)Ljava/lang/Object;

    .line 707
    .line 708
    .line 709
    iget-object v2, v0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->f:Lwyx;

    .line 710
    .line 711
    invoke-virtual {v2, v14}, Lwyx;->get(I)Ljava/lang/Object;

    .line 712
    .line 713
    .line 714
    move-result-object v2

    .line 715
    check-cast v2, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 716
    .line 717
    invoke-virtual {v2, v14}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c(I)Ljava/lang/String;

    .line 718
    .line 719
    .line 720
    const/4 v9, 0x1

    .line 721
    new-array v2, v9, [J

    .line 722
    .line 723
    aput-wide v26, v2, v14

    .line 724
    .line 725
    move-object/from16 v3, v32

    .line 726
    .line 727
    invoke-virtual {v3, v11, v0, v2}, Lqfe;->e(ILcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;[J)V

    .line 728
    .line 729
    .line 730
    goto :goto_a

    .line 731
    :cond_18
    move-object/from16 v22, v0

    .line 732
    .line 733
    :cond_19
    :goto_9
    move-object/from16 v23, v3

    .line 734
    .line 735
    move/from16 v25, v4

    .line 736
    .line 737
    move-object v3, v5

    .line 738
    move-object/from16 v24, v6

    .line 739
    .line 740
    move-object/from16 v33, v12

    .line 741
    .line 742
    move/from16 v28, v13

    .line 743
    .line 744
    move-wide/from16 v34, v15

    .line 745
    .line 746
    move-object/from16 v16, v2

    .line 747
    .line 748
    :goto_a
    add-int/lit8 v13, v28, 0x1

    .line 749
    .line 750
    move-object v5, v3

    .line 751
    move-object/from16 v2, v16

    .line 752
    .line 753
    move-object/from16 v0, v22

    .line 754
    .line 755
    move-object/from16 v3, v23

    .line 756
    .line 757
    move-object/from16 v6, v24

    .line 758
    .line 759
    move/from16 v4, v25

    .line 760
    .line 761
    move-object/from16 v12, v33

    .line 762
    .line 763
    move-wide/from16 v15, v34

    .line 764
    .line 765
    const/4 v7, 0x0

    .line 766
    goto/16 :goto_2

    .line 767
    .line 768
    :cond_1a
    move-wide/from16 v17, v3

    .line 769
    .line 770
    :cond_1b
    move-object/from16 v22, v0

    .line 771
    .line 772
    move-object/from16 v16, v2

    .line 773
    .line 774
    move-object v3, v5

    .line 775
    move-object/from16 v24, v6

    .line 776
    .line 777
    move-object v5, v3

    .line 778
    move-object/from16 v2, v16

    .line 779
    .line 780
    move-wide/from16 v3, v17

    .line 781
    .line 782
    move-object/from16 v0, v22

    .line 783
    .line 784
    move-object/from16 v6, v24

    .line 785
    .line 786
    const/4 v7, 0x0

    .line 787
    const/4 v9, 0x1

    .line 788
    goto/16 :goto_0

    .line 789
    .line 790
    :cond_1c
    move-object v3, v5

    .line 791
    invoke-virtual {v3}, Lqfe;->a()Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;

    .line 792
    .line 793
    .line 794
    move-result-object v0

    .line 795
    invoke-virtual {v2, v0}, Lpou;->g(Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;)V

    .line 796
    .line 797
    .line 798
    goto :goto_b

    .line 799
    :cond_1d
    iget-object v0, v1, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->b:Leyh;

    .line 800
    .line 801
    iget-object v0, v0, Leyh;->e:Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;

    .line 802
    .line 803
    invoke-virtual {v2, v0}, Lpou;->g(Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;)V

    .line 804
    .line 805
    .line 806
    :cond_1e
    :goto_b
    const/4 v7, 0x1

    .line 807
    goto/16 :goto_11

    .line 808
    .line 809
    :cond_1f
    const/16 v2, -0x2751

    .line 810
    .line 811
    if-ne v0, v2, :cond_27

    .line 812
    .line 813
    iget-object v0, v6, Lojj;->b:[Lqey;

    .line 814
    .line 815
    const/4 v14, 0x0

    .line 816
    aget-object v0, v0, v14

    .line 817
    .line 818
    iget-object v0, v0, Lqey;->e:Ljava/lang/Object;

    .line 819
    .line 820
    instance-of v2, v0, Ljava/util/List;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 821
    .line 822
    const-string v3, "consumeEvent: UPDATE_CURRENT_IME_LOCALES, Illegal argument"

    .line 823
    .line 824
    const-string v4, "updateCurrentImeLocales"

    .line 825
    .line 826
    if-nez v2, :cond_20

    .line 827
    .line 828
    :try_start_3
    sget-object v0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->c:Lxhg;

    .line 829
    .line 830
    sget-object v2, Lood;->a:Lood;

    .line 831
    .line 832
    invoke-virtual {v0, v2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 833
    .line 834
    .line 835
    move-result-object v0

    .line 836
    const/16 v2, 0x193

    .line 837
    .line 838
    invoke-interface {v0, v5, v4, v2, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 839
    .line 840
    .line 841
    move-result-object v0

    .line 842
    check-cast v0, Lxhd;

    .line 843
    .line 844
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 845
    .line 846
    .line 847
    goto/16 :goto_e

    .line 848
    .line 849
    :cond_20
    move-object v7, v0

    .line 850
    check-cast v7, Ljava/util/List;

    .line 851
    .line 852
    if-eqz v7, :cond_26

    .line 853
    .line 854
    invoke-interface {v7}, Ljava/util/List;->isEmpty()Z

    .line 855
    .line 856
    .line 857
    move-result v0

    .line 858
    if-nez v0, :cond_26

    .line 859
    .line 860
    iget-object v0, v1, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->i:Ljava/util/List;

    .line 861
    .line 862
    invoke-interface {v7, v0}, Ljava/util/List;->equals(Ljava/lang/Object;)Z

    .line 863
    .line 864
    .line 865
    move-result v2

    .line 866
    if-nez v2, :cond_27

    .line 867
    .line 868
    invoke-direct {v1}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->G()V

    .line 869
    .line 870
    .line 871
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 872
    .line 873
    .line 874
    invoke-interface {v0, v7}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 875
    .line 876
    .line 877
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 878
    .line 879
    .line 880
    move-result v8

    .line 881
    const/4 v9, 0x1

    .line 882
    if-eq v8, v9, :cond_28

    .line 883
    .line 884
    iget-object v0, v1, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->z:Lpnq;

    .line 885
    .line 886
    invoke-interface {v0}, Lpnq;->y()Lpho;

    .line 887
    .line 888
    .line 889
    move-result-object v2

    .line 890
    if-eqz v2, :cond_24

    .line 891
    .line 892
    invoke-interface {v2}, Lpho;->h()Lskw;

    .line 893
    .line 894
    .line 895
    move-result-object v11

    .line 896
    const/4 v14, 0x0

    .line 897
    invoke-interface {v7, v14}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 898
    .line 899
    .line 900
    move-result-object v12

    .line 901
    check-cast v12, Ljava/util/Locale;

    .line 902
    .line 903
    invoke-static {v12}, Lskw;->e(Ljava/util/Locale;)Lskw;

    .line 904
    .line 905
    .line 906
    move-result-object v12

    .line 907
    invoke-virtual {v11, v12}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 908
    .line 909
    .line 910
    move-result v11

    .line 911
    if-eqz v11, :cond_25

    .line 912
    .line 913
    invoke-interface {v2}, Lpho;->q()Ljava/lang/String;

    .line 914
    .line 915
    .line 916
    move-result-object v4

    .line 917
    new-instance v2, Lezj;

    .line 918
    .line 919
    add-int/lit8 v3, v8, -0x1

    .line 920
    .line 921
    invoke-direct {v2, v3, v1}, Lezj;-><init>(ILcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;)V

    .line 922
    .line 923
    .line 924
    iput-object v2, v1, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->f:Lezj;

    .line 925
    .line 926
    invoke-interface {v0}, Lpnq;->I()Ljava/util/List;

    .line 927
    .line 928
    .line 929
    move-result-object v10

    .line 930
    iget-object v11, v1, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->d:Ljava/util/Map;

    .line 931
    .line 932
    invoke-interface {v11}, Ljava/util/Map;->clear()V

    .line 933
    .line 934
    .line 935
    move v12, v9

    .line 936
    :goto_c
    if-ge v12, v8, :cond_29

    .line 937
    .line 938
    invoke-interface {v7, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 939
    .line 940
    .line 941
    move-result-object v0

    .line 942
    check-cast v0, Ljava/util/Locale;

    .line 943
    .line 944
    invoke-static {v0}, Lskw;->e(Ljava/util/Locale;)Lskw;

    .line 945
    .line 946
    .line 947
    move-result-object v0

    .line 948
    invoke-interface {v10}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 949
    .line 950
    .line 951
    move-result-object v2

    .line 952
    :goto_d
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 953
    .line 954
    .line 955
    move-result v3

    .line 956
    if-eqz v3, :cond_21

    .line 957
    .line 958
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 959
    .line 960
    .line 961
    move-result-object v3

    .line 962
    check-cast v3, Lpho;

    .line 963
    .line 964
    invoke-interface {v3}, Lpho;->h()Lskw;

    .line 965
    .line 966
    .line 967
    move-result-object v5

    .line 968
    invoke-virtual {v5, v0}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 969
    .line 970
    .line 971
    move-result v5

    .line 972
    if-nez v5, :cond_22

    .line 973
    .line 974
    goto :goto_d

    .line 975
    :cond_21
    const/4 v3, 0x0

    .line 976
    :cond_22
    if-eqz v3, :cond_23

    .line 977
    .line 978
    invoke-interface {v3, v4}, Lpho;->m(Ljava/lang/String;)Lycb;

    .line 979
    .line 980
    .line 981
    move-result-object v2

    .line 982
    invoke-interface {v3}, Lpho;->i()Lskw;

    .line 983
    .line 984
    .line 985
    move-result-object v0

    .line 986
    invoke-interface {v11, v0, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 987
    .line 988
    .line 989
    new-instance v0, Lezi;

    .line 990
    .line 991
    const/4 v5, 0x0

    .line 992
    invoke-direct/range {v0 .. v5}, Lezi;-><init>(Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;Lycb;Lpho;Ljava/lang/String;I)V

    .line 993
    .line 994
    .line 995
    sget-object v3, Lnqi;->a:Lnqi;

    .line 996
    .line 997
    new-instance v5, Lybp;

    .line 998
    .line 999
    invoke-direct {v5, v2, v0}, Lybp;-><init>(Lycb;Lybn;)V

    .line 1000
    .line 1001
    .line 1002
    invoke-interface {v2, v5, v3}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 1003
    .line 1004
    .line 1005
    :cond_23
    add-int/lit8 v12, v12, 0x1

    .line 1006
    .line 1007
    goto :goto_c

    .line 1008
    :cond_24
    const/4 v14, 0x0

    .line 1009
    :cond_25
    sget-object v0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->c:Lxhg;

    .line 1010
    .line 1011
    sget-object v2, Lood;->a:Lood;

    .line 1012
    .line 1013
    invoke-virtual {v0, v2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1014
    .line 1015
    .line 1016
    move-result-object v0

    .line 1017
    const/16 v2, 0x1ab

    .line 1018
    .line 1019
    invoke-interface {v0, v5, v4, v2, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1020
    .line 1021
    .line 1022
    move-result-object v0

    .line 1023
    check-cast v0, Lxhd;

    .line 1024
    .line 1025
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 1026
    .line 1027
    .line 1028
    goto :goto_f

    .line 1029
    :cond_26
    const/4 v9, 0x1

    .line 1030
    const/4 v14, 0x0

    .line 1031
    sget-object v0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->c:Lxhg;

    .line 1032
    .line 1033
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 1034
    .line 1035
    .line 1036
    move-result-object v0

    .line 1037
    check-cast v0, Lxhd;

    .line 1038
    .line 1039
    const/16 v2, 0x198

    .line 1040
    .line 1041
    invoke-interface {v0, v5, v4, v2, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1042
    .line 1043
    .line 1044
    move-result-object v0

    .line 1045
    check-cast v0, Lxhd;

    .line 1046
    .line 1047
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 1048
    .line 1049
    .line 1050
    goto :goto_f

    .line 1051
    :cond_27
    :goto_e
    const/4 v9, 0x1

    .line 1052
    :cond_28
    const/4 v14, 0x0

    .line 1053
    :cond_29
    :goto_f
    invoke-super/range {p0 .. p1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->m(Lojj;)Z

    .line 1054
    .line 1055
    .line 1056
    move-result v0

    .line 1057
    if-nez v0, :cond_2a

    .line 1058
    .line 1059
    iget-object v0, v1, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->e:Lpnk;

    .line 1060
    .line 1061
    invoke-interface {v0, v6}, Lpnk;->j(Lojj;)Z

    .line 1062
    .line 1063
    .line 1064
    move-result v0

    .line 1065
    if-nez v0, :cond_2a

    .line 1066
    .line 1067
    iget-object v0, v1, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->l:Leza;

    .line 1068
    .line 1069
    invoke-virtual {v0, v6}, Leza;->m(Lojj;)Z

    .line 1070
    .line 1071
    .line 1072
    move-result v0

    .line 1073
    if-nez v0, :cond_2a

    .line 1074
    .line 1075
    iget-object v0, v1, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->k:Lpdb;

    .line 1076
    .line 1077
    invoke-virtual {v0, v6}, Lpdb;->m(Lojj;)Z

    .line 1078
    .line 1079
    .line 1080
    move-result v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 1081
    if-nez v0, :cond_2a

    .line 1082
    .line 1083
    move v7, v14

    .line 1084
    goto :goto_11

    .line 1085
    :cond_2a
    :goto_10
    move v7, v9

    .line 1086
    :cond_2b
    :goto_11
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 1087
    .line 1088
    .line 1089
    return v7

    .line 1090
    :catchall_0
    move-exception v0

    .line 1091
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 1092
    .line 1093
    .line 1094
    throw v0
.end method

.method public final o(Lozm;Z)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->k:Lpdb;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Lpdb;->r(Lozm;Z)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final onClosing()V
    .locals 3

    .line 1
    invoke-super {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->onClosing()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->d:Ljava/util/Map;

    .line 5
    .line 6
    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 7
    .line 8
    .line 9
    invoke-direct {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->G()V

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->e:Lpnk;

    .line 13
    .line 14
    invoke-interface {v0}, Lpnk;->close()V

    .line 15
    .line 16
    .line 17
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->k:Lpdb;

    .line 18
    .line 19
    invoke-virtual {v0}, Lpdb;->close()V

    .line 20
    .line 21
    .line 22
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->p:Lfap;

    .line 23
    .line 24
    if-eqz v0, :cond_0

    .line 25
    .line 26
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->o:Lfar;

    .line 27
    .line 28
    if-eqz v1, :cond_0

    .line 29
    .line 30
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->z:Lpnq;

    .line 31
    .line 32
    sget-object v2, Lqgi;->a:Lqgi;

    .line 33
    .line 34
    invoke-interface {p0, v2, v1}, Lpnq;->aa(Lqgi;Lpnu;)V

    .line 35
    .line 36
    .line 37
    sget-object v1, Lqgi;->b:Lqgi;

    .line 38
    .line 39
    invoke-interface {p0, v1, v0}, Lpnq;->aa(Lqgi;Lpnu;)V

    .line 40
    .line 41
    .line 42
    :cond_0
    return-void
.end method

.method public final synthetic p()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final q(Lqgi;)Z
    .locals 1

    .line 1
    sget-object v0, Lqgi;->a:Lqgi;

    .line 2
    .line 3
    if-ne p1, v0, :cond_0

    .line 4
    .line 5
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->y:Landroid/content/Context;

    .line 6
    .line 7
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->B:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 8
    .line 9
    invoke-static {p1, p0}, Lpjh;->l(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eZ(Lqgi;)Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    :goto_0
    return p0
.end method

.method public u(Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->k:Lpdb;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lpdb;->s(Lqgi;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method protected w()Lpnk;
    .locals 8

    .line 1
    invoke-direct {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->I()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iput-boolean v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->j:Z

    .line 6
    .line 7
    iget-object v2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->y:Landroid/content/Context;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object v3, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->A:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 12
    .line 13
    iget-object v4, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->B:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 14
    .line 15
    iget-object v7, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->z:Lpnq;

    .line 16
    .line 17
    new-instance v1, Leyo;

    .line 18
    .line 19
    move-object v6, p0

    .line 20
    move-object v5, p0

    .line 21
    invoke-direct/range {v1 .. v7}, Leyo;-><init>(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lpnj;Lpnp;Lpnq;)V

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    move-object v5, p0

    .line 26
    iget-object p0, v5, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->A:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 27
    .line 28
    invoke-virtual {v5}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    new-instance v1, Leyj;

    .line 33
    .line 34
    invoke-virtual {v0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    const/4 v0, 0x0

    .line 38
    invoke-direct {v1, v5, v2, p0, v0}, Leyj;-><init>(Lpnj;Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Z)V

    .line 39
    .line 40
    .line 41
    :goto_0
    return-object v1
.end method

.method protected final x()Ljava/lang/String;
    .locals 3

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->ah()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->y:Landroid/content/Context;

    .line 10
    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    const/4 v1, 0x1

    .line 14
    new-array v1, v1, [Ljava/lang/Object;

    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    aput-object v0, v1, v2

    .line 18
    .line 19
    const v0, 0x7f1405be

    .line 20
    .line 21
    .line 22
    invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    const v0, 0x7f141168

    .line 28
    .line 29
    .line 30
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    :goto_0
    return-object p0
.end method

.method protected final y()Ljava/lang/String;
    .locals 3

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->ah()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinPrimeKeyboard;->y:Landroid/content/Context;

    .line 10
    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    const/4 v1, 0x1

    .line 14
    new-array v1, v1, [Ljava/lang/Object;

    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    aput-object v0, v1, v2

    .line 18
    .line 19
    const v0, 0x7f140d0e

    .line 20
    .line 21
    .line 22
    invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    const v0, 0x7f140d12

    .line 28
    .line 29
    .line 30
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    :goto_0
    return-object p0
.end method

.method protected z(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V
    .locals 0

    .line 1
    return-void
.end method
