.class public Lkmb;
.super Lhdy;
.source "PG"

# interfaces
.implements Lcom/google/android/apps/inputmethod/libs/translate/ITranslateUiExtension;
.implements Landroid/view/View$OnTouchListener;
.implements Lkkx;


# static fields
.field private static final C:Lomh;

.field private static final D:Locc;

.field public static final l:Lxhg;

.field public static final m:Landroid/text/style/UnderlineSpan;

.field public static n:J


# instance fields
.field public A:Lmsa;

.field public final B:Luyw;

.field private E:J

.field private F:Ljava/lang/Runnable;

.field private G:Lkko;

.field private H:Lphq;

.field private I:Ljava/lang/String;

.field private J:Z

.field private K:Z

.field private L:Z

.field private M:I

.field private N:Z

.field private final O:Lpmi;

.field private final P:Lmtp;

.field private final Q:Lmhr;

.field public o:I

.field public p:Lkkq;

.field public q:Lklq;

.field public r:Lkku;

.field public s:Ljava/lang/CharSequence;

.field t:Lkkt;

.field u:Lkkt;

.field public v:Lklb;

.field public w:Ljava/lang/String;

.field public x:Ljava/lang/String;

.field public y:Z

.field public z:Z


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/translate/TranslateUiExtension"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkmb;->l:Lxhg;

    .line 8
    .line 9
    const-string v0, "offline_translate"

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
    sput-object v0, Lkmb;->C:Lomh;

    .line 17
    .line 18
    new-instance v0, Locc;

    .line 19
    .line 20
    const-string v1, "Translate"

    .line 21
    .line 22
    invoke-direct {v0, v1}, Locc;-><init>(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lkmb;->D:Locc;

    .line 26
    .line 27
    new-instance v0, Landroid/text/style/UnderlineSpan;

    .line 28
    .line 29
    invoke-direct {v0}, Landroid/text/style/UnderlineSpan;-><init>()V

    .line 30
    .line 31
    .line 32
    sput-object v0, Lkmb;->m:Landroid/text/style/UnderlineSpan;

    .line 33
    .line 34
    return-void
.end method

.method public constructor <init>(Lqhw;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Lhdy;-><init>()V

    .line 2
    .line 3
    .line 4
    const-wide/16 v0, 0x0

    .line 5
    .line 6
    iput-wide v0, p0, Lkmb;->E:J

    .line 7
    .line 8
    new-instance v0, Luyw;

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-direct {v0, v1}, Luyw;-><init>([B)V

    .line 12
    .line 13
    .line 14
    iput-object v0, p0, Lkmb;->B:Luyw;

    .line 15
    .line 16
    const-string v0, ""

    .line 17
    .line 18
    iput-object v0, p0, Lkmb;->s:Ljava/lang/CharSequence;

    .line 19
    .line 20
    const/4 v0, 0x0

    .line 21
    iput v0, p0, Lkmb;->M:I

    .line 22
    .line 23
    new-instance v0, Lmhr;

    .line 24
    .line 25
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 26
    .line 27
    .line 28
    iput-object v0, p0, Lkmb;->Q:Lmhr;

    .line 29
    .line 30
    new-instance v0, Lklz;

    .line 31
    .line 32
    invoke-direct {v0, p0}, Lklz;-><init>(Lkmb;)V

    .line 33
    .line 34
    .line 35
    iput-object v0, p0, Lkmb;->O:Lpmi;

    .line 36
    .line 37
    new-instance v0, Lkma;

    .line 38
    .line 39
    invoke-direct {v0, p0}, Lkma;-><init>(Lkmb;)V

    .line 40
    .line 41
    .line 42
    iput-object v0, p0, Lkmb;->P:Lmtp;

    .line 43
    .line 44
    iput-object p1, p0, Lkmb;->j:Lqhw;

    .line 45
    .line 46
    return-void
.end method

.method private final aA()V
    .locals 3

    .line 1
    iget-object v0, p0, Lkmb;->p:Lkkq;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lkmb;->v:Lklb;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lkmb;->q:Lklq;

    .line 10
    .line 11
    iget-object v2, p0, Lklq;->b:Lklo;

    .line 12
    .line 13
    iget-object v2, v2, Lkln;->d:Ljava/lang/String;

    .line 14
    .line 15
    iget-object p0, p0, Lklq;->c:Lklp;

    .line 16
    .line 17
    iget-object p0, p0, Lkln;->d:Ljava/lang/String;

    .line 18
    .line 19
    invoke-interface {v0, v2, p0}, Lkkq;->f(Ljava/lang/String;Ljava/lang/String;)Z

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    iget-boolean v0, v1, Lklb;->i:Z

    .line 24
    .line 25
    if-eq v0, p0, :cond_0

    .line 26
    .line 27
    iput-boolean p0, v1, Lklb;->i:Z

    .line 28
    .line 29
    invoke-virtual {v1}, Lklb;->b()I

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    invoke-virtual {v1, p0}, Lklb;->d(I)V

    .line 34
    .line 35
    .line 36
    :cond_0
    return-void
.end method

.method private static aB(I)Z
    .locals 1

    .line 1
    const/4 v0, 0x4

    .line 2
    if-eq p0, v0, :cond_0

    .line 3
    .line 4
    if-eqz p0, :cond_0

    .line 5
    .line 6
    const/4 p0, 0x0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x1

    .line 9
    :goto_0
    return p0
.end method

.method public static aq(I)Z
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, v0, :cond_0

    .line 3
    .line 4
    const/4 v1, 0x2

    .line 5
    if-eq p0, v1, :cond_0

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    :cond_0
    return v0
.end method

.method private final as()Lkkq;
    .locals 2

    .line 1
    new-instance v0, Lkkk;

    .line 2
    .line 3
    iget-object v1, p0, Lkmb;->c:Landroid/content/Context;

    .line 4
    .line 5
    iget-object p0, p0, Lkmb;->j:Lqhw;

    .line 6
    .line 7
    invoke-direct {v0, v1, p0}, Lkkk;-><init>(Landroid/content/Context;Lqhw;)V

    .line 8
    .line 9
    .line 10
    return-object v0
.end method

.method private final at()Lphq;
    .locals 0

    .line 1
    iget-object p0, p0, Lkmb;->c:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {p0}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method private static au(Ljava/util/Map;Ljava/lang/String;)Ljava/lang/String;
    .locals 0

    .line 1
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    instance-of p1, p0, Ljava/lang/String;

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    check-cast p0, Ljava/lang/String;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    return-object p0
.end method

.method private final av()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lhdy;->a:Ljava/lang/String;

    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput-boolean v0, p0, Lkmb;->L:Z

    .line 6
    .line 7
    invoke-virtual {p0}, Lkmb;->H()V

    .line 8
    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    iput-boolean v0, p0, Lkmb;->L:Z

    .line 12
    .line 13
    return-void
.end method

.method private final aw(Z)V
    .locals 2

    .line 1
    iget-object v0, p0, Lkmb;->q:Lklq;

    .line 2
    .line 3
    iget-object v1, v0, Lklq;->b:Lklo;

    .line 4
    .line 5
    invoke-virtual {v1}, Lkln;->n()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    iget-object v0, v0, Lklq;->c:Lklp;

    .line 12
    .line 13
    invoke-virtual {v0}, Lkln;->n()Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-nez v0, :cond_0

    .line 18
    .line 19
    if-eqz p1, :cond_1

    .line 20
    .line 21
    :cond_0
    iget-object p1, p0, Lkmb;->p:Lkkq;

    .line 22
    .line 23
    if-eqz p1, :cond_1

    .line 24
    .line 25
    iget-object v0, p0, Lkmb;->q:Lklq;

    .line 26
    .line 27
    invoke-virtual {v0}, Lklq;->a()Ljava/util/Locale;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    iget-object p0, p0, Lkmb;->G:Lkko;

    .line 32
    .line 33
    invoke-interface {p1, v0, p0}, Lkkq;->b(Ljava/util/Locale;Lkko;)V

    .line 34
    .line 35
    .line 36
    :cond_1
    return-void
.end method

.method private final ax(Z)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {p0}, Lpjh;->G(Loki;)Lpfg;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-static {p0}, Lpjh;->H(Loki;)Lpfg;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    :goto_0
    invoke-interface {p0}, Lpfg;->b()V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method private final ay()V
    .locals 7

    .line 1
    iget-object v0, p0, Lhdy;->a:Ljava/lang/String;

    .line 2
    .line 3
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_3

    .line 8
    .line 9
    const/4 v0, 0x1

    .line 10
    iput v0, p0, Lkmb;->o:I

    .line 11
    .line 12
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-static {v1}, Lpjh;->G(Loki;)Lpfg;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    invoke-interface {v1}, Lpfg;->J()Ljava/lang/CharSequence;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    if-eqz v1, :cond_0

    .line 25
    .line 26
    invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    const/4 v1, 0x0

    .line 32
    :goto_0
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 33
    .line 34
    .line 35
    move-result v2

    .line 36
    iget-object v3, p0, Lkmb;->j:Lqhw;

    .line 37
    .line 38
    const/4 v4, 0x0

    .line 39
    if-nez v2, :cond_2

    .line 40
    .line 41
    sget-object v2, Lklr;->a:Lklr;

    .line 42
    .line 43
    const/4 v5, 0x2

    .line 44
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 45
    .line 46
    .line 47
    move-result-object v6

    .line 48
    new-array v0, v0, [Ljava/lang/Object;

    .line 49
    .line 50
    aput-object v6, v0, v4

    .line 51
    .line 52
    invoke-interface {v3, v2, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    iput-object v1, p0, Lhdy;->a:Ljava/lang/String;

    .line 56
    .line 57
    iget-object v0, p0, Lkmb;->e:Lpnp;

    .line 58
    .line 59
    instance-of v2, v0, Lpnl;

    .line 60
    .line 61
    if-eqz v2, :cond_1

    .line 62
    .line 63
    check-cast v0, Lpnl;

    .line 64
    .line 65
    invoke-interface {v0, v1}, Lpnl;->w(Ljava/lang/CharSequence;)Z

    .line 66
    .line 67
    .line 68
    :cond_1
    iput v5, p0, Lkmb;->o:I

    .line 69
    .line 70
    goto :goto_1

    .line 71
    :cond_2
    sget-object p0, Lklr;->a:Lklr;

    .line 72
    .line 73
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 74
    .line 75
    .line 76
    move-result-object v1

    .line 77
    new-array v0, v0, [Ljava/lang/Object;

    .line 78
    .line 79
    aput-object v1, v0, v4

    .line 80
    .line 81
    invoke-interface {v3, p0, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 82
    .line 83
    .line 84
    :cond_3
    :goto_1
    return-void
.end method

.method private final az(Lkku;)V
    .locals 1

    .line 1
    iput-object p1, p0, Lkmb;->r:Lkku;

    .line 2
    .line 3
    invoke-virtual {p0}, Lhec;->B()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-virtual {p1}, Lndy;->g()V

    .line 8
    .line 9
    .line 10
    sget-object v0, Lnds;->a:Lndt;

    .line 11
    .line 12
    iget-object p1, p1, Lkku;->f:Ljava/lang/String;

    .line 13
    .line 14
    invoke-interface {v0, p0, p1}, Lndt;->a(Landroid/content/Context;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final G()Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;
    .locals 1

    .line 1
    iget-object p0, p0, Lkmb;->e:Lpnp;

    .line 2
    .line 3
    instance-of v0, p0, Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return-object p0
.end method

.method public final H()V
    .locals 1

    .line 1
    iget-object v0, p0, Lkmb;->B:Luyw;

    .line 2
    .line 3
    invoke-virtual {v0}, Luyw;->b()V

    .line 4
    .line 5
    .line 6
    const-string v0, ""

    .line 7
    .line 8
    invoke-virtual {p0, v0}, Lkmb;->al(Ljava/lang/CharSequence;)V

    .line 9
    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    invoke-virtual {p0, v0}, Lkmb;->ah(Z)V

    .line 13
    .line 14
    .line 15
    iget-boolean v0, p0, Lkmb;->L:Z

    .line 16
    .line 17
    if-nez v0, :cond_0

    .line 18
    .line 19
    const/4 v0, 0x1

    .line 20
    iput-boolean v0, p0, Lkmb;->K:Z

    .line 21
    .line 22
    :cond_0
    return-void
.end method

.method public final J()V
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lkmb;->L:Z

    .line 3
    .line 4
    invoke-virtual {p0}, Lkmb;->G()Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    const-string v1, ""

    .line 11
    .line 12
    invoke-virtual {v0, v1}, Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;->D(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    const/4 v0, 0x0

    .line 16
    iput-boolean v0, p0, Lkmb;->L:Z

    .line 17
    .line 18
    :cond_0
    return-void
.end method

.method public final K(Ljava/lang/CharSequence;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lpjh;->G(Loki;)Lpfg;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-interface {p0, p1}, Lpfg;->a(Ljava/lang/CharSequence;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method protected final M()Lycb;
    .locals 5

    .line 1
    sget-object v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->a:Lxhg;

    .line 2
    .line 3
    new-instance v0, Lqfz;

    .line 4
    .line 5
    invoke-direct {v0}, Lqfz;-><init>()V

    .line 6
    .line 7
    .line 8
    sget-object v1, Lqge;->b:Lqge;

    .line 9
    .line 10
    const v2, 0x7f1708e7

    .line 11
    .line 12
    .line 13
    filled-new-array {v2}, [I

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    new-instance v3, Ljava/util/ArrayList;

    .line 18
    .line 19
    const/4 v4, 0x1

    .line 20
    invoke-direct {v3, v4}, Ljava/util/ArrayList;-><init>(I)V

    .line 21
    .line 22
    .line 23
    const/4 v4, 0x0

    .line 24
    aget v2, v2, v4

    .line 25
    .line 26
    new-instance v4, Lcom/google/android/libraries/inputmethod/metadata/KeyboardSource$Xml;

    .line 27
    .line 28
    invoke-direct {v4, v2}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardSource$Xml;-><init>(I)V

    .line 29
    .line 30
    .line 31
    invoke-interface {v3, v4}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    invoke-virtual {v0, v1, v3}, Lqfz;->c(Lqge;Ljava/util/List;)V

    .line 35
    .line 36
    .line 37
    new-instance v1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 38
    .line 39
    invoke-direct {v1, v0}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;-><init>(Lqfz;)V

    .line 40
    .line 41
    .line 42
    new-instance v0, Lheh;

    .line 43
    .line 44
    iget-object v2, p0, Lkmb;->c:Landroid/content/Context;

    .line 45
    .line 46
    invoke-static {v1}, Lkmb;->F(Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;)Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 47
    .line 48
    .line 49
    move-result-object v3

    .line 50
    invoke-direct {v0, v2, p0, v1, v3}, Lheh;-><init>(Landroid/content/Context;Lheg;Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)V

    .line 51
    .line 52
    .line 53
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    return-object p0
.end method

.method public final declared-synchronized P()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    const/4 v0, 0x1

    .line 3
    :try_start_0
    invoke-virtual {p0, v0}, Lkmb;->ag(I)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput v0, p0, Lkmb;->o:I

    .line 8
    .line 9
    invoke-super {p0}, Lhdy;->P()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 10
    .line 11
    .line 12
    monitor-exit p0

    .line 13
    return-void

    .line 14
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 15
    throw v0

    .line 16
    :catchall_0
    move-exception v0

    .line 17
    goto :goto_0
.end method

.method protected final T()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lkmb;->av()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final Z(Z)Z
    .locals 10

    .line 1
    iget-object v0, p0, Lkmb;->A:Lmsa;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    invoke-static {}, Lmtq;->a()Lmsa;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    if-nez v0, :cond_3

    .line 11
    .line 12
    :cond_0
    const/4 v0, 0x1

    .line 13
    if-nez p1, :cond_2

    .line 14
    .line 15
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    invoke-virtual {p1}, Lj$/time/Instant;->toEpochMilli()J

    .line 20
    .line 21
    .line 22
    move-result-wide v2

    .line 23
    sget-wide v4, Lkmb;->n:J

    .line 24
    .line 25
    sub-long v4, v2, v4

    .line 26
    .line 27
    const-wide/16 v6, 0x3e8

    .line 28
    .line 29
    cmp-long p1, v4, v6

    .line 30
    .line 31
    if-ltz p1, :cond_1

    .line 32
    .line 33
    sget-object p1, Lkmb;->l:Lxhg;

    .line 34
    .line 35
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    check-cast p1, Lxhd;

    .line 40
    .line 41
    const/16 v4, 0x2e9

    .line 42
    .line 43
    const-string v5, "TranslateUiExtension.java"

    .line 44
    .line 45
    const-string v8, "com/google/android/apps/inputmethod/libs/translate/TranslateUiExtension"

    .line 46
    .line 47
    const-string v9, "shouldRestore"

    .line 48
    .line 49
    invoke-interface {p1, v8, v9, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    check-cast p1, Lxhd;

    .line 54
    .line 55
    sget-wide v4, Lkmb;->n:J

    .line 56
    .line 57
    sub-long v4, v2, v4

    .line 58
    .line 59
    const-string v8, "Last seen dialog dismiss time in (%d) ms"

    .line 60
    .line 61
    invoke-interface {p1, v8, v4, v5}, Lxhd;->v(Ljava/lang/String;J)V

    .line 62
    .line 63
    .line 64
    iget-wide v4, p0, Lkmb;->E:J

    .line 65
    .line 66
    sub-long/2addr v2, v4

    .line 67
    cmp-long p1, v2, v6

    .line 68
    .line 69
    if-gez p1, :cond_3

    .line 70
    .line 71
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 72
    .line 73
    .line 74
    move-result-object p1

    .line 75
    invoke-virtual {p1}, Loki;->n()Landroid/view/inputmethod/EditorInfo;

    .line 76
    .line 77
    .line 78
    move-result-object p1

    .line 79
    invoke-static {p1}, Lodi;->ab(Landroid/view/inputmethod/EditorInfo;)Z

    .line 80
    .line 81
    .line 82
    move-result p1

    .line 83
    if-eqz p1, :cond_3

    .line 84
    .line 85
    :cond_1
    iput-boolean v0, p0, Lkmb;->J:Z

    .line 86
    .line 87
    :cond_2
    move v1, v0

    .line 88
    :cond_3
    return v1
.end method

.method public final aa(I)Lqif;
    .locals 0

    .line 1
    sget-object p0, Lqhr;->a:Lqhr;

    .line 2
    .line 3
    return-object p0
.end method

.method public final ae(IIII)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lkmb;->G()Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;

    .line 2
    .line 3
    .line 4
    move-result-object p3

    .line 5
    if-eqz p3, :cond_4

    .line 6
    .line 7
    iget p3, p0, Lkmb;->o:I

    .line 8
    .line 9
    invoke-static {p3}, Lkmb;->aq(I)Z

    .line 10
    .line 11
    .line 12
    move-result p3

    .line 13
    if-eqz p3, :cond_4

    .line 14
    .line 15
    if-nez p1, :cond_0

    .line 16
    .line 17
    if-eqz p2, :cond_1

    .line 18
    .line 19
    :cond_0
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 20
    .line 21
    const/16 p2, 0x1f

    .line 22
    .line 23
    if-lt p1, p2, :cond_4

    .line 24
    .line 25
    :cond_1
    invoke-static {}, Lpgm;->a()Lpfx;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    if-eqz p1, :cond_2

    .line 30
    .line 31
    invoke-virtual {p1}, Lpfx;->n()Z

    .line 32
    .line 33
    .line 34
    move-result p1

    .line 35
    if-eqz p1, :cond_4

    .line 36
    .line 37
    :cond_2
    iget-boolean p1, p0, Lkmb;->K:Z

    .line 38
    .line 39
    const/4 p2, 0x0

    .line 40
    if-eqz p1, :cond_3

    .line 41
    .line 42
    iput-boolean p2, p0, Lkmb;->K:Z

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_3
    sget-object p1, Lkmb;->D:Locc;

    .line 46
    .line 47
    const-string p3, "clear translate because app."

    .line 48
    .line 49
    invoke-virtual {p1, p3}, Locc;->a(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    invoke-direct {p0, p2}, Lkmb;->ax(Z)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {p0}, Lkmb;->J()V

    .line 56
    .line 57
    .line 58
    invoke-virtual {p0}, Lkmb;->ai()V

    .line 59
    .line 60
    .line 61
    const-string p1, ""

    .line 62
    .line 63
    iput-object p1, p0, Lkmb;->s:Ljava/lang/CharSequence;

    .line 64
    .line 65
    :cond_4
    :goto_0
    return-void
.end method

.method public final ag(I)V
    .locals 6

    .line 1
    iget v0, p0, Lkmb;->o:I

    .line 2
    .line 3
    invoke-static {v0}, Lkmb;->aq(I)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_2

    .line 8
    .line 9
    invoke-virtual {p0}, Lkmb;->ar()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_2

    .line 14
    .line 15
    const/4 v0, 0x3

    .line 16
    iput v0, p0, Lkmb;->o:I

    .line 17
    .line 18
    iget-object v1, p0, Lhdy;->a:Ljava/lang/String;

    .line 19
    .line 20
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    iget-object v2, p0, Lkmb;->j:Lqhw;

    .line 25
    .line 26
    const/4 v3, 0x0

    .line 27
    const/4 v4, 0x1

    .line 28
    if-nez v1, :cond_1

    .line 29
    .line 30
    sget-object v0, Lklr;->h:Lklr;

    .line 31
    .line 32
    iget-object v1, p0, Lhdy;->a:Ljava/lang/String;

    .line 33
    .line 34
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 35
    .line 36
    .line 37
    move-result v1

    .line 38
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    new-array v5, v4, [Ljava/lang/Object;

    .line 43
    .line 44
    aput-object v1, v5, v3

    .line 45
    .line 46
    invoke-interface {v2, v0, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    iget-object v0, p0, Lkmb;->j:Lqhw;

    .line 50
    .line 51
    sget-object v1, Lklr;->d:Lklr;

    .line 52
    .line 53
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 54
    .line 55
    .line 56
    move-result-object v2

    .line 57
    new-array v5, v4, [Ljava/lang/Object;

    .line 58
    .line 59
    aput-object v2, v5, v3

    .line 60
    .line 61
    invoke-interface {v0, v1, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 62
    .line 63
    .line 64
    iget v0, p0, Lkmb;->M:I

    .line 65
    .line 66
    add-int/2addr v0, v4

    .line 67
    iput v0, p0, Lkmb;->M:I

    .line 68
    .line 69
    iget-object v0, p0, Lkmb;->B:Luyw;

    .line 70
    .line 71
    invoke-virtual {v0}, Luyw;->b()V

    .line 72
    .line 73
    .line 74
    const/4 v0, 0x5

    .line 75
    if-eq p1, v0, :cond_0

    .line 76
    .line 77
    invoke-direct {p0, v3}, Lkmb;->ax(Z)V

    .line 78
    .line 79
    .line 80
    invoke-virtual {p0, v4}, Lkmb;->ah(Z)V

    .line 81
    .line 82
    .line 83
    const/4 p1, 0x0

    .line 84
    invoke-virtual {p0, p1}, Lkmb;->aj(Ljava/lang/String;)V

    .line 85
    .line 86
    .line 87
    :cond_0
    const-string p1, ""

    .line 88
    .line 89
    iput-object p1, p0, Lhdy;->a:Ljava/lang/String;

    .line 90
    .line 91
    goto :goto_0

    .line 92
    :cond_1
    sget-object p1, Lklr;->d:Lklr;

    .line 93
    .line 94
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    new-array v1, v4, [Ljava/lang/Object;

    .line 99
    .line 100
    aput-object v0, v1, v3

    .line 101
    .line 102
    invoke-interface {v2, p1, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 103
    .line 104
    .line 105
    :goto_0
    iput v4, p0, Lkmb;->o:I

    .line 106
    .line 107
    :cond_2
    return-void
.end method

.method public final ah(Z)V
    .locals 6

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const/4 p1, 0x1

    .line 4
    invoke-direct {p0, p1}, Lkmb;->ax(Z)V

    .line 5
    .line 6
    .line 7
    goto :goto_2

    .line 8
    :cond_0
    iget-object p1, p0, Lkmb;->s:Ljava/lang/CharSequence;

    .line 9
    .line 10
    instance-of v0, p1, Landroid/text/Spannable;

    .line 11
    .line 12
    if-eqz v0, :cond_3

    .line 13
    .line 14
    move-object v0, p1

    .line 15
    check-cast v0, Landroid/text/Spannable;

    .line 16
    .line 17
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    const-class v1, Ljava/lang/Object;

    .line 22
    .line 23
    const/4 v2, 0x0

    .line 24
    invoke-interface {v0, v2, p1, v1}, Landroid/text/Spannable;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    if-eqz p1, :cond_3

    .line 29
    .line 30
    new-instance v1, Ljava/util/ArrayList;

    .line 31
    .line 32
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 33
    .line 34
    .line 35
    move v3, v2

    .line 36
    :goto_0
    array-length v4, p1

    .line 37
    if-ge v3, v4, :cond_2

    .line 38
    .line 39
    aget-object v4, p1, v3

    .line 40
    .line 41
    invoke-interface {v0, v4}, Landroid/text/Spannable;->getSpanFlags(Ljava/lang/Object;)I

    .line 42
    .line 43
    .line 44
    move-result v5

    .line 45
    and-int/lit16 v5, v5, 0x100

    .line 46
    .line 47
    if-eqz v5, :cond_1

    .line 48
    .line 49
    invoke-interface {v1, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 50
    .line 51
    .line 52
    :cond_1
    add-int/lit8 v3, v3, 0x1

    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_2
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 56
    .line 57
    .line 58
    move-result p1

    .line 59
    :goto_1
    if-ge v2, p1, :cond_3

    .line 60
    .line 61
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object v3

    .line 65
    invoke-interface {v0, v3}, Landroid/text/Spannable;->removeSpan(Ljava/lang/Object;)V

    .line 66
    .line 67
    .line 68
    add-int/lit8 v2, v2, 0x1

    .line 69
    .line 70
    goto :goto_1

    .line 71
    :cond_3
    iget-object p1, p0, Lkmb;->s:Ljava/lang/CharSequence;

    .line 72
    .line 73
    invoke-virtual {p0, p1}, Lkmb;->K(Ljava/lang/CharSequence;)V

    .line 74
    .line 75
    .line 76
    :goto_2
    const-string p1, ""

    .line 77
    .line 78
    iput-object p1, p0, Lkmb;->s:Ljava/lang/CharSequence;

    .line 79
    .line 80
    return-void
.end method

.method public final ai()V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lhec;->X()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    invoke-virtual {p0}, Lkmb;->G()Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const/4 v1, 0x0

    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0}, Lkmb;->ar()Z

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    if-eqz v2, :cond_0

    .line 19
    .line 20
    iget v2, p0, Lkmb;->o:I

    .line 21
    .line 22
    invoke-static {v2}, Lkmb;->aB(I)Z

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    if-nez v2, :cond_0

    .line 27
    .line 28
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    invoke-virtual {p0}, Loki;->n()Landroid/view/inputmethod/EditorInfo;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    invoke-virtual {v0, p0}, Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;->hk(Landroid/view/inputmethod/EditorInfo;)Lpfs;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    invoke-virtual {v2, p0, v1}, Loki;->an(Lpfs;Z)V

    .line 45
    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_0
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    const/4 v0, 0x0

    .line 53
    invoke-virtual {p0, v0, v1}, Loki;->an(Lpfs;Z)V

    .line 54
    .line 55
    .line 56
    :cond_1
    :goto_0
    return-void
.end method

.method public final aj(Ljava/lang/String;)V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lkmb;->G()Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    if-eqz p1, :cond_1

    .line 8
    .line 9
    iget-object v1, p0, Lkmb;->q:Lklq;

    .line 10
    .line 11
    invoke-virtual {v1}, Lklq;->e()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_1

    .line 16
    .line 17
    invoke-static {p1}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-virtual {v1}, Lskw;->H()Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-nez v1, :cond_1

    .line 26
    .line 27
    iget-object p0, p0, Lkmb;->q:Lklq;

    .line 28
    .line 29
    iget-object p0, p0, Lklq;->b:Lklo;

    .line 30
    .line 31
    iget-object v1, p0, Lklo;->d:Ljava/lang/String;

    .line 32
    .line 33
    const-string v2, "auto"

    .line 34
    .line 35
    invoke-virtual {v2, v1}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    if-eqz v1, :cond_0

    .line 40
    .line 41
    iput-object p1, p0, Lklo;->i:Ljava/lang/String;

    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_0
    sget-object p0, Lklq;->a:Lxhg;

    .line 45
    .line 46
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    check-cast p0, Lxhd;

    .line 51
    .line 52
    const/16 p1, 0x23c

    .line 53
    .line 54
    const-string v1, "TranslateLanguage.java"

    .line 55
    .line 56
    const-string v2, "com/google/android/apps/inputmethod/libs/translate/TranslateLanguage$SourceLanguage"

    .line 57
    .line 58
    const-string v3, "updateDetectedLanguage"

    .line 59
    .line 60
    invoke-interface {p0, v2, v3, p1, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    check-cast p0, Lxhd;

    .line 65
    .line 66
    const-string p1, "Update detected language when source is not \'auto\'"

    .line 67
    .line 68
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    :goto_0
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;->l()V

    .line 72
    .line 73
    .line 74
    :cond_1
    return-void
.end method

.method public final ak(Z)V
    .locals 10

    .line 1
    invoke-direct {p0}, Lkmb;->aA()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lkmb;->B:Luyw;

    .line 5
    .line 6
    invoke-virtual {v0}, Luyw;->b()V

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Lkmb;->q:Lklq;

    .line 10
    .line 11
    invoke-virtual {v0}, Lklq;->b()V

    .line 12
    .line 13
    .line 14
    iget-object v0, p0, Lkmb;->q:Lklq;

    .line 15
    .line 16
    iget-object v0, v0, Lklq;->b:Lklo;

    .line 17
    .line 18
    iget-object v0, v0, Lkln;->d:Ljava/lang/String;

    .line 19
    .line 20
    invoke-virtual {p0}, Lkmb;->G()Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    if-eqz v1, :cond_0

    .line 25
    .line 26
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;->l()V

    .line 27
    .line 28
    .line 29
    iget-object v2, p0, Lhdy;->a:Ljava/lang/String;

    .line 30
    .line 31
    invoke-virtual {p0, v2}, Lkmb;->an(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    :cond_0
    const/4 v2, 0x0

    .line 35
    const/4 v3, 0x0

    .line 36
    const/4 v4, 0x1

    .line 37
    if-eqz p1, :cond_5

    .line 38
    .line 39
    iget-object p1, p0, Lkmb;->q:Lklq;

    .line 40
    .line 41
    iget-object p1, p1, Lklq;->b:Lklo;

    .line 42
    .line 43
    iget-object p1, p1, Lkln;->d:Ljava/lang/String;

    .line 44
    .line 45
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 46
    .line 47
    .line 48
    move-result v5

    .line 49
    if-nez v5, :cond_4

    .line 50
    .line 51
    iget-object v5, p0, Lkmb;->q:Lklq;

    .line 52
    .line 53
    invoke-virtual {v5}, Lklq;->e()Z

    .line 54
    .line 55
    .line 56
    move-result v5

    .line 57
    if-nez v5, :cond_4

    .line 58
    .line 59
    invoke-direct {p0}, Lkmb;->at()Lphq;

    .line 60
    .line 61
    .line 62
    move-result-object v5

    .line 63
    iget-object v6, p0, Lkmb;->q:Lklq;

    .line 64
    .line 65
    iget-object v6, v6, Lklq;->b:Lklo;

    .line 66
    .line 67
    iget-object v6, v6, Lkln;->e:Ljava/lang/String;

    .line 68
    .line 69
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 70
    .line 71
    .line 72
    move-result v7

    .line 73
    if-nez v7, :cond_1

    .line 74
    .line 75
    invoke-static {v6}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 76
    .line 77
    .line 78
    move-result-object v6

    .line 79
    invoke-interface {v5, v6}, Lphq;->a(Lskw;)Lpho;

    .line 80
    .line 81
    .line 82
    move-result-object v6

    .line 83
    goto :goto_0

    .line 84
    :cond_1
    move-object v6, v2

    .line 85
    :goto_0
    if-nez v6, :cond_2

    .line 86
    .line 87
    invoke-static {p1}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 88
    .line 89
    .line 90
    move-result-object p1

    .line 91
    invoke-interface {v5, p1}, Lphq;->a(Lskw;)Lpho;

    .line 92
    .line 93
    .line 94
    move-result-object v6

    .line 95
    :cond_2
    iget-object p1, p0, Lkmb;->j:Lqhw;

    .line 96
    .line 97
    if-eqz v6, :cond_3

    .line 98
    .line 99
    sget-object v7, Lklr;->f:Lklr;

    .line 100
    .line 101
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 102
    .line 103
    .line 104
    move-result-object v8

    .line 105
    new-array v9, v4, [Ljava/lang/Object;

    .line 106
    .line 107
    aput-object v8, v9, v3

    .line 108
    .line 109
    invoke-interface {p1, v7, v9}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 110
    .line 111
    .line 112
    invoke-static {v5, v6}, Lppj;->h(Lphq;Lpho;)V

    .line 113
    .line 114
    .line 115
    goto :goto_1

    .line 116
    :cond_3
    sget-object v5, Lklr;->f:Lklr;

    .line 117
    .line 118
    const/4 v6, 0x2

    .line 119
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 120
    .line 121
    .line 122
    move-result-object v6

    .line 123
    new-array v7, v4, [Ljava/lang/Object;

    .line 124
    .line 125
    aput-object v6, v7, v3

    .line 126
    .line 127
    invoke-interface {p1, v5, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 128
    .line 129
    .line 130
    goto :goto_1

    .line 131
    :cond_4
    iget-object p1, p0, Lkmb;->j:Lqhw;

    .line 132
    .line 133
    sget-object v5, Lklr;->f:Lklr;

    .line 134
    .line 135
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 136
    .line 137
    .line 138
    move-result-object v6

    .line 139
    new-array v7, v4, [Ljava/lang/Object;

    .line 140
    .line 141
    aput-object v6, v7, v3

    .line 142
    .line 143
    invoke-interface {p1, v5, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 144
    .line 145
    .line 146
    :cond_5
    :goto_1
    if-eqz v1, :cond_c

    .line 147
    .line 148
    iget-boolean p1, p0, Lkmb;->N:Z

    .line 149
    .line 150
    if-nez p1, :cond_7

    .line 151
    .line 152
    iget-object p1, p0, Lkmb;->q:Lklq;

    .line 153
    .line 154
    invoke-virtual {p1}, Lklq;->e()Z

    .line 155
    .line 156
    .line 157
    move-result p1

    .line 158
    if-nez p1, :cond_7

    .line 159
    .line 160
    iget-object p1, p0, Lkmb;->q:Lklq;

    .line 161
    .line 162
    iget-object p1, p1, Lklq;->b:Lklo;

    .line 163
    .line 164
    iget-object p1, p1, Lkln;->d:Ljava/lang/String;

    .line 165
    .line 166
    invoke-direct {p0}, Lkmb;->at()Lphq;

    .line 167
    .line 168
    .line 169
    invoke-static {}, Laakf;->l()Lpho;

    .line 170
    .line 171
    .line 172
    move-result-object v5

    .line 173
    if-eqz v5, :cond_6

    .line 174
    .line 175
    invoke-interface {v5}, Lpho;->i()Lskw;

    .line 176
    .line 177
    .line 178
    move-result-object v2

    .line 179
    invoke-virtual {v2}, Lskw;->t()Ljava/util/Locale;

    .line 180
    .line 181
    .line 182
    move-result-object v2

    .line 183
    :cond_6
    if-eqz v2, :cond_8

    .line 184
    .line 185
    invoke-static {v2}, Lkmd;->a(Ljava/util/Locale;)Ljava/lang/String;

    .line 186
    .line 187
    .line 188
    move-result-object v2

    .line 189
    invoke-virtual {p1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 190
    .line 191
    .line 192
    move-result p1

    .line 193
    if-eqz p1, :cond_8

    .line 194
    .line 195
    :cond_7
    move v3, v4

    .line 196
    :cond_8
    iget-object p1, v1, Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;->a:Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;

    .line 197
    .line 198
    if-eqz p1, :cond_b

    .line 199
    .line 200
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->getInputType()I

    .line 201
    .line 202
    .line 203
    move-result v2

    .line 204
    if-eqz v3, :cond_9

    .line 205
    .line 206
    const v3, 0x8000

    .line 207
    .line 208
    .line 209
    or-int/2addr v2, v3

    .line 210
    iget-object v3, v1, Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;->e:Ljava/lang/String;

    .line 211
    .line 212
    invoke-virtual {p1, v3}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->setPrivateImeOptions(Ljava/lang/String;)V

    .line 213
    .line 214
    .line 215
    const v3, -0x80001

    .line 216
    .line 217
    .line 218
    and-int/2addr v2, v3

    .line 219
    goto :goto_2

    .line 220
    :cond_9
    const v3, -0x8001

    .line 221
    .line 222
    .line 223
    and-int/2addr v2, v3

    .line 224
    iget-object v3, v1, Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;->y:Landroid/content/Context;

    .line 225
    .line 226
    invoke-virtual {v3}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 227
    .line 228
    .line 229
    move-result-object v3

    .line 230
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->getPrivateImeOptions()Ljava/lang/String;

    .line 231
    .line 232
    .line 233
    move-result-object v5

    .line 234
    sget-object v6, Lodi;->a:Landroid/view/inputmethod/EditorInfo;

    .line 235
    .line 236
    new-instance v6, Ljava/lang/StringBuilder;

    .line 237
    .line 238
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    .line 239
    .line 240
    .line 241
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 242
    .line 243
    .line 244
    move-result v7

    .line 245
    if-nez v7, :cond_a

    .line 246
    .line 247
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 248
    .line 249
    .line 250
    const/16 v5, 0x2c

    .line 251
    .line 252
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 253
    .line 254
    .line 255
    :cond_a
    const/high16 v5, 0x80000

    .line 256
    .line 257
    or-int/2addr v2, v5

    .line 258
    const-string v5, "noDecoding"

    .line 259
    .line 260
    invoke-static {v3, v5}, Lodi;->h(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 261
    .line 262
    .line 263
    move-result-object v3

    .line 264
    invoke-virtual {v6, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 265
    .line 266
    .line 267
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 268
    .line 269
    .line 270
    move-result-object v3

    .line 271
    invoke-virtual {p1, v3}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->setPrivateImeOptions(Ljava/lang/String;)V

    .line 272
    .line 273
    .line 274
    :goto_2
    invoke-virtual {p1, v2}, Lcom/google/android/libraries/inputmethod/widgets/EditTextOnKeyboard;->setInputType(I)V

    .line 275
    .line 276
    .line 277
    :cond_b
    iget-object p1, p0, Lkmb;->I:Ljava/lang/String;

    .line 278
    .line 279
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 280
    .line 281
    .line 282
    move-result p1

    .line 283
    if-nez p1, :cond_c

    .line 284
    .line 285
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 286
    .line 287
    .line 288
    move-result-object p1

    .line 289
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 290
    .line 291
    .line 292
    move-result-object v2

    .line 293
    invoke-virtual {v2}, Loki;->n()Landroid/view/inputmethod/EditorInfo;

    .line 294
    .line 295
    .line 296
    move-result-object v2

    .line 297
    invoke-virtual {v1, v2}, Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;->hk(Landroid/view/inputmethod/EditorInfo;)Lpfs;

    .line 298
    .line 299
    .line 300
    move-result-object v1

    .line 301
    invoke-virtual {p1, v1, v4}, Loki;->an(Lpfs;Z)V

    .line 302
    .line 303
    .line 304
    iput-object v0, p0, Lkmb;->I:Ljava/lang/String;

    .line 305
    .line 306
    :cond_c
    return-void
.end method

.method public final al(Ljava/lang/CharSequence;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lpjh;->G(Loki;)Lpfg;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-interface {p0, p1}, Lpfg;->d(Ljava/lang/CharSequence;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final am(Ljava/lang/String;Z)V
    .locals 4

    .line 1
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_4

    .line 6
    .line 7
    iget-object v0, p0, Lkmb;->q:Lklq;

    .line 8
    .line 9
    iget-object v0, v0, Lklq;->b:Lklo;

    .line 10
    .line 11
    invoke-interface {v0, p1}, Lklm;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-nez v1, :cond_4

    .line 20
    .line 21
    iget-object v1, p0, Lkmb;->q:Lklq;

    .line 22
    .line 23
    invoke-virtual {v1}, Lklq;->e()Z

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    if-nez p2, :cond_0

    .line 28
    .line 29
    if-nez v1, :cond_4

    .line 30
    .line 31
    const/4 v1, 0x0

    .line 32
    :cond_0
    iget-object p2, p0, Lkmb;->q:Lklq;

    .line 33
    .line 34
    iget-object p2, p2, Lklq;->b:Lklo;

    .line 35
    .line 36
    iget-object p2, p2, Lkln;->d:Ljava/lang/String;

    .line 37
    .line 38
    invoke-virtual {p2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 39
    .line 40
    .line 41
    move-result v2

    .line 42
    if-eqz v2, :cond_1

    .line 43
    .line 44
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 45
    .line 46
    .line 47
    move-result p2

    .line 48
    if-nez p2, :cond_4

    .line 49
    .line 50
    iget-object p0, p0, Lkmb;->q:Lklq;

    .line 51
    .line 52
    iget-object p0, p0, Lklq;->b:Lklo;

    .line 53
    .line 54
    invoke-interface {p0, p1}, Lklm;->h(Ljava/lang/String;)Z

    .line 55
    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_1
    iget-object v2, p0, Lkmb;->q:Lklq;

    .line 59
    .line 60
    iget-object v3, v2, Lklq;->b:Lklo;

    .line 61
    .line 62
    iget-object v3, v3, Lkln;->e:Ljava/lang/String;

    .line 63
    .line 64
    iget-object v2, v2, Lklq;->c:Lklp;

    .line 65
    .line 66
    iget-object v2, v2, Lkln;->d:Ljava/lang/String;

    .line 67
    .line 68
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 69
    .line 70
    .line 71
    move-result v0

    .line 72
    if-eqz v0, :cond_2

    .line 73
    .line 74
    invoke-static {p1, v2}, Lkmd;->d(Ljava/lang/String;Ljava/lang/String;)Z

    .line 75
    .line 76
    .line 77
    move-result v0

    .line 78
    if-eqz v0, :cond_2

    .line 79
    .line 80
    move-object p1, v2

    .line 81
    :cond_2
    iget-object v0, p0, Lkmb;->q:Lklq;

    .line 82
    .line 83
    iget-object v0, v0, Lklq;->b:Lklo;

    .line 84
    .line 85
    invoke-interface {v0, p1}, Lklm;->h(Ljava/lang/String;)Z

    .line 86
    .line 87
    .line 88
    iget-object p1, p0, Lkmb;->q:Lklq;

    .line 89
    .line 90
    invoke-virtual {p1}, Lklq;->d()Z

    .line 91
    .line 92
    .line 93
    move-result p1

    .line 94
    if-nez p1, :cond_4

    .line 95
    .line 96
    if-nez v1, :cond_4

    .line 97
    .line 98
    if-eqz v3, :cond_3

    .line 99
    .line 100
    move-object p2, v3

    .line 101
    :cond_3
    iget-object p0, p0, Lkmb;->q:Lklq;

    .line 102
    .line 103
    iget-object p0, p0, Lklq;->c:Lklp;

    .line 104
    .line 105
    invoke-interface {p0, p2}, Lklm;->h(Ljava/lang/String;)Z

    .line 106
    .line 107
    .line 108
    move-result p0

    .line 109
    if-nez p0, :cond_4

    .line 110
    .line 111
    sget-object p0, Lkmb;->l:Lxhg;

    .line 112
    .line 113
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 114
    .line 115
    .line 116
    move-result-object p0

    .line 117
    check-cast p0, Lxhd;

    .line 118
    .line 119
    const/16 p1, 0x22d

    .line 120
    .line 121
    const-string v0, "TranslateUiExtension.java"

    .line 122
    .line 123
    const-string v1, "com/google/android/apps/inputmethod/libs/translate/TranslateUiExtension"

    .line 124
    .line 125
    const-string v2, "setSource"

    .line 126
    .line 127
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 128
    .line 129
    .line 130
    move-result-object p0

    .line 131
    check-cast p0, Lxhd;

    .line 132
    .line 133
    const-string p1, "Failed to set last source(%s) as target language"

    .line 134
    .line 135
    invoke-interface {p0, p1, p2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 136
    .line 137
    .line 138
    :cond_4
    :goto_0
    return-void
.end method

.method public final an(Ljava/lang/String;)V
    .locals 8

    .line 1
    iget v0, p0, Lkmb;->o:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    if-ne v0, v1, :cond_3

    .line 5
    .line 6
    iget-object v0, p0, Lkmb;->p:Lkkq;

    .line 7
    .line 8
    if-eqz v0, :cond_3

    .line 9
    .line 10
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-nez v0, :cond_3

    .line 15
    .line 16
    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object v5

    .line 20
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-eqz v0, :cond_0

    .line 25
    .line 26
    iget-object v0, p0, Lkmb;->B:Luyw;

    .line 27
    .line 28
    invoke-virtual {v0}, Luyw;->b()V

    .line 29
    .line 30
    .line 31
    iput-object p1, p0, Lkmb;->s:Ljava/lang/CharSequence;

    .line 32
    .line 33
    invoke-virtual {p0, p1}, Lkmb;->al(Ljava/lang/CharSequence;)V

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    const/16 v1, 0x2000

    .line 42
    .line 43
    const-string v2, "translateAsync"

    .line 44
    .line 45
    const-string v3, "com/google/android/apps/inputmethod/libs/translate/TranslateUiExtension"

    .line 46
    .line 47
    const-string v4, "TranslateUiExtension.java"

    .line 48
    .line 49
    if-le v0, v1, :cond_1

    .line 50
    .line 51
    sget-object p0, Lkmb;->l:Lxhg;

    .line 52
    .line 53
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    check-cast p0, Lxhd;

    .line 58
    .line 59
    const/16 v0, 0x3b5

    .line 60
    .line 61
    invoke-interface {p0, v3, v2, v0, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    check-cast p0, Lxhd;

    .line 66
    .line 67
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 68
    .line 69
    .line 70
    move-result p1

    .line 71
    const-string v0, "Query ignored, length exceeds %d."

    .line 72
    .line 73
    invoke-interface {p0, v0, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 74
    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_1
    invoke-virtual {p0}, Lkmb;->ar()Z

    .line 78
    .line 79
    .line 80
    move-result v0

    .line 81
    if-eqz v0, :cond_2

    .line 82
    .line 83
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 88
    .line 89
    .line 90
    move-result-wide v2

    .line 91
    iget-object v6, p0, Lkmb;->p:Lkkq;

    .line 92
    .line 93
    if-eqz v6, :cond_3

    .line 94
    .line 95
    new-instance v0, Lkls;

    .line 96
    .line 97
    invoke-direct {v0}, Lkls;-><init>()V

    .line 98
    .line 99
    .line 100
    iget-object v1, p0, Lkmb;->q:Lklq;

    .line 101
    .line 102
    iget-object v1, v1, Lklq;->b:Lklo;

    .line 103
    .line 104
    iget-object v1, v1, Lkln;->d:Ljava/lang/String;

    .line 105
    .line 106
    invoke-virtual {v0, v1}, Lkls;->a(Ljava/lang/String;)V

    .line 107
    .line 108
    .line 109
    iget-object v1, p0, Lkmb;->q:Lklq;

    .line 110
    .line 111
    iget-object v1, v1, Lklq;->c:Lklp;

    .line 112
    .line 113
    iget-object v1, v1, Lkln;->d:Ljava/lang/String;

    .line 114
    .line 115
    invoke-virtual {v0, v1}, Lkls;->b(Ljava/lang/String;)V

    .line 116
    .line 117
    .line 118
    iput-object v5, v0, Lkls;->a:Ljava/lang/String;

    .line 119
    .line 120
    const/4 v1, 0x1

    .line 121
    iput-boolean v1, v0, Lkls;->d:Z

    .line 122
    .line 123
    new-instance v7, Lklt;

    .line 124
    .line 125
    invoke-direct {v7, v0}, Lklt;-><init>(Lkls;)V

    .line 126
    .line 127
    .line 128
    new-instance v0, Lklv;

    .line 129
    .line 130
    move-object v1, p0

    .line 131
    move-object v4, p1

    .line 132
    invoke-direct/range {v0 .. v5}, Lklv;-><init>(Lkmb;JLjava/lang/String;Ljava/lang/String;)V

    .line 133
    .line 134
    .line 135
    invoke-interface {v6, v7, v0}, Lkkq;->d(Lklt;Lkkp;)V

    .line 136
    .line 137
    .line 138
    goto :goto_0

    .line 139
    :cond_2
    sget-object p0, Lkmb;->l:Lxhg;

    .line 140
    .line 141
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 142
    .line 143
    .line 144
    move-result-object p0

    .line 145
    check-cast p0, Lxhd;

    .line 146
    .line 147
    const/16 p1, 0x3b9

    .line 148
    .line 149
    invoke-interface {p0, v3, v2, p1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 150
    .line 151
    .line 152
    move-result-object p0

    .line 153
    check-cast p0, Lxhd;

    .line 154
    .line 155
    const-string p1, "Query should not be triggered after network is off."

    .line 156
    .line 157
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 158
    .line 159
    .line 160
    :cond_3
    :goto_0
    return-void
.end method

.method public final ao(Z)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lkmb;->G()Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    if-nez p1, :cond_0

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    invoke-virtual {p0, v1}, Lkmb;->ag(I)V

    .line 11
    .line 12
    .line 13
    :cond_0
    iget-object p0, v0, Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;->b:Lkll;

    .line 14
    .line 15
    iput-boolean p1, p0, Lkll;->b:Z

    .line 16
    .line 17
    invoke-virtual {p0}, Lkll;->b()V

    .line 18
    .line 19
    .line 20
    :cond_1
    return-void
.end method

.method public final ap(ZLjava/lang/String;)Z
    .locals 5

    .line 1
    iget-object v0, p0, Lkmb;->q:Lklq;

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    iget-object p1, v0, Lklq;->c:Lklp;

    .line 6
    .line 7
    iget-object p1, p1, Lkln;->d:Ljava/lang/String;

    .line 8
    .line 9
    iget-object v0, p0, Lkmb;->t:Lkkt;

    .line 10
    .line 11
    move-object v1, v0

    .line 12
    move-object v0, p2

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iget-object p1, v0, Lklq;->b:Lklo;

    .line 15
    .line 16
    iget-object p1, p1, Lkln;->d:Ljava/lang/String;

    .line 17
    .line 18
    iget-object v0, p0, Lkmb;->u:Lkkt;

    .line 19
    .line 20
    move-object v1, v0

    .line 21
    move-object v0, p1

    .line 22
    move-object p1, p2

    .line 23
    :goto_0
    iget-object v2, p0, Lkmb;->p:Lkkq;

    .line 24
    .line 25
    const/4 v3, 0x1

    .line 26
    if-eqz v2, :cond_1

    .line 27
    .line 28
    invoke-interface {v2, v0, p1}, Lkkq;->f(Ljava/lang/String;Ljava/lang/String;)Z

    .line 29
    .line 30
    .line 31
    move-result p1

    .line 32
    if-nez p1, :cond_3

    .line 33
    .line 34
    :cond_1
    invoke-virtual {p0}, Lhec;->C()Lpho;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    iget-boolean v0, p0, Lkmb;->N:Z

    .line 39
    .line 40
    if-nez v0, :cond_3

    .line 41
    .line 42
    const/4 v0, 0x0

    .line 43
    if-eqz p1, :cond_2

    .line 44
    .line 45
    iget-object p0, p0, Lkmb;->Q:Lmhr;

    .line 46
    .line 47
    invoke-interface {p1}, Lpho;->a()Landroid/content/Context;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    new-instance v2, Ljxh;

    .line 52
    .line 53
    const/16 v4, 0xd

    .line 54
    .line 55
    invoke-direct {v2, v1, p2, v4}, Ljxh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {p0, p1, v2}, Lmhr;->b(Landroid/content/Context;Ljava/lang/Runnable;)Z

    .line 59
    .line 60
    .line 61
    move-result p0

    .line 62
    if-nez p0, :cond_3

    .line 63
    .line 64
    :cond_2
    move v3, v0

    .line 65
    :cond_3
    return v3
.end method

.method final ar()Z
    .locals 4

    .line 1
    iget-object p0, p0, Lkmb;->v:Lklb;

    .line 2
    .line 3
    if-eqz p0, :cond_2

    .line 4
    .line 5
    iget-boolean v0, p0, Lklb;->i:Z

    .line 6
    .line 7
    if-nez v0, :cond_1

    .line 8
    .line 9
    iget-boolean v0, p0, Lklb;->c:Z

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    sget-object p0, Lklb;->a:Lxhg;

    .line 14
    .line 15
    sget-object v0, Lood;->a:Lood;

    .line 16
    .line 17
    invoke-virtual {p0, v0}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    const/16 v0, 0xb2

    .line 22
    .line 23
    const-string v1, "ServerStatusMonitor.java"

    .line 24
    .line 25
    const-string v2, "com/google/android/apps/inputmethod/libs/translate/ServerStatusMonitor"

    .line 26
    .line 27
    const-string v3, "isServiceAvailable"

    .line 28
    .line 29
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    check-cast p0, Lxhd;

    .line 34
    .line 35
    const-string v0, "Network status should only be read when activated"

    .line 36
    .line 37
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_0
    iget p0, p0, Lklb;->b:I

    .line 42
    .line 43
    invoke-static {p0}, Lklb;->a(I)I

    .line 44
    .line 45
    .line 46
    move-result p0

    .line 47
    invoke-static {p0}, Lkvl;->C(I)Z

    .line 48
    .line 49
    .line 50
    move-result p0

    .line 51
    if-eqz p0, :cond_2

    .line 52
    .line 53
    :cond_1
    const/4 p0, 0x1

    .line 54
    goto :goto_1

    .line 55
    :cond_2
    :goto_0
    const/4 p0, 0x0

    .line 56
    :goto_1
    return p0
.end method

.method protected final b()I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final c(I)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lkmb;->G()Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    invoke-virtual {p0}, Lkmb;->ar()Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    const/4 v1, 0x1

    .line 14
    invoke-virtual {p0, v1}, Lkmb;->ag(I)V

    .line 15
    .line 16
    .line 17
    :cond_0
    invoke-virtual {v0, p1}, Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;->c(I)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0}, Lkmb;->ai()V

    .line 21
    .line 22
    .line 23
    invoke-virtual {p0}, Lkmb;->ar()Z

    .line 24
    .line 25
    .line 26
    move-result p1

    .line 27
    if-eqz p1, :cond_1

    .line 28
    .line 29
    iget-object p1, p0, Lhdy;->a:Ljava/lang/String;

    .line 30
    .line 31
    invoke-virtual {p0, p1}, Lkmb;->an(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    :cond_1
    return-void
.end method

.method public final declared-synchronized fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 7

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object p3, p0, Lkmb;->Q:Lmhr;

    .line 3
    .line 4
    iget-object v0, p0, Lkmb;->j:Lqhw;

    .line 5
    .line 6
    iget-object v1, p3, Lmhr;->b:Ljava/lang/Object;

    .line 7
    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    new-instance v1, Lkkv;

    .line 11
    .line 12
    invoke-direct {v1, p3, v0}, Lkkv;-><init>(Lmhr;Lqhw;)V

    .line 13
    .line 14
    .line 15
    iput-object v1, p3, Lmhr;->b:Ljava/lang/Object;

    .line 16
    .line 17
    iget-object v0, p3, Lmhr;->b:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast v0, Lndy;

    .line 20
    .line 21
    invoke-virtual {v0}, Lndy;->g()V

    .line 22
    .line 23
    .line 24
    :cond_0
    sget-object v0, Lojw;->h:Lojw;

    .line 25
    .line 26
    const/4 v1, 0x0

    .line 27
    const/4 v2, 0x1

    .line 28
    if-ne p5, v0, :cond_1

    .line 29
    .line 30
    move v0, v2

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    move v0, v1

    .line 33
    :goto_0
    iput-boolean v0, p0, Lkmb;->N:Z

    .line 34
    .line 35
    invoke-static {}, Lmtq;->a()Lmsa;

    .line 36
    .line 37
    .line 38
    move-result-object v3

    .line 39
    iput-object v3, p0, Lkmb;->A:Lmsa;

    .line 40
    .line 41
    iget-object v3, p0, Lkmb;->P:Lmtp;

    .line 42
    .line 43
    sget-object v4, Lnqi;->a:Lnqi;

    .line 44
    .line 45
    invoke-virtual {v3, v4}, Lmtp;->d(Ljava/util/concurrent/Executor;)V

    .line 46
    .line 47
    .line 48
    iput-boolean v1, p0, Lkmb;->z:Z

    .line 49
    .line 50
    iget-boolean v3, p0, Lkmb;->N:Z

    .line 51
    .line 52
    if-nez v3, :cond_2

    .line 53
    .line 54
    invoke-interface {p1}, Lpho;->a()Landroid/content/Context;

    .line 55
    .line 56
    .line 57
    move-result-object v3

    .line 58
    new-instance v4, Lkfa;

    .line 59
    .line 60
    const/16 v5, 0xb

    .line 61
    .line 62
    invoke-direct {v4, p0, v5}, Lkfa;-><init>(Ljava/lang/Object;I)V

    .line 63
    .line 64
    .line 65
    invoke-virtual {p3, v3, v4}, Lmhr;->b(Landroid/content/Context;Ljava/lang/Runnable;)Z

    .line 66
    .line 67
    .line 68
    move-result p3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 69
    if-nez p3, :cond_2

    .line 70
    .line 71
    monitor-exit p0

    .line 72
    return v1

    .line 73
    :cond_2
    :try_start_1
    invoke-interface {p1}, Lpho;->i()Lskw;

    .line 74
    .line 75
    .line 76
    move-result-object p3

    .line 77
    invoke-virtual {p3}, Lskw;->t()Ljava/util/Locale;

    .line 78
    .line 79
    .line 80
    move-result-object p3

    .line 81
    iget-object v3, p0, Lkmb;->q:Lklq;

    .line 82
    .line 83
    iget-object v4, v3, Lklq;->b:Lklo;

    .line 84
    .line 85
    iput-object p3, v4, Lkln;->c:Ljava/util/Locale;

    .line 86
    .line 87
    iget-object v4, v3, Lklq;->c:Lklp;

    .line 88
    .line 89
    iput-object p3, v4, Lkln;->c:Ljava/util/Locale;

    .line 90
    .line 91
    invoke-virtual {v3, p3}, Lklq;->c(Ljava/util/Locale;)V

    .line 92
    .line 93
    .line 94
    iput-boolean v0, p0, Lkmb;->N:Z

    .line 95
    .line 96
    if-eqz v0, :cond_4

    .line 97
    .line 98
    if-eqz p4, :cond_4

    .line 99
    .line 100
    const-string p3, "source"

    .line 101
    .line 102
    invoke-static {p4, p3}, Lkmb;->au(Ljava/util/Map;Ljava/lang/String;)Ljava/lang/String;

    .line 103
    .line 104
    .line 105
    move-result-object p3

    .line 106
    iput-object p3, p0, Lkmb;->w:Ljava/lang/String;

    .line 107
    .line 108
    const-string p3, "target"

    .line 109
    .line 110
    invoke-static {p4, p3}, Lkmb;->au(Ljava/util/Map;Ljava/lang/String;)Ljava/lang/String;

    .line 111
    .line 112
    .line 113
    move-result-object p3

    .line 114
    iput-object p3, p0, Lkmb;->x:Ljava/lang/String;

    .line 115
    .line 116
    const-string p3, "force_language"

    .line 117
    .line 118
    invoke-interface {p4, p3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object p3

    .line 122
    instance-of v0, p3, Ljava/lang/Boolean;

    .line 123
    .line 124
    if-eqz v0, :cond_3

    .line 125
    .line 126
    check-cast p3, Ljava/lang/Boolean;

    .line 127
    .line 128
    invoke-virtual {p3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 129
    .line 130
    .line 131
    move-result p3

    .line 132
    if-eqz p3, :cond_3

    .line 133
    .line 134
    move p3, v2

    .line 135
    goto :goto_1

    .line 136
    :cond_3
    move p3, v1

    .line 137
    :goto_1
    iput-boolean p3, p0, Lkmb;->y:Z

    .line 138
    .line 139
    iput-boolean p3, p0, Lkmb;->J:Z

    .line 140
    .line 141
    goto :goto_2

    .line 142
    :cond_4
    const/4 p3, 0x0

    .line 143
    iput-object p3, p0, Lkmb;->x:Ljava/lang/String;

    .line 144
    .line 145
    iput-object p3, p0, Lkmb;->w:Ljava/lang/String;

    .line 146
    .line 147
    :goto_2
    iget-object p3, p0, Lkmb;->p:Lkkq;

    .line 148
    .line 149
    if-nez p3, :cond_6

    .line 150
    .line 151
    sget p3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 152
    .line 153
    const/16 v0, 0x1f

    .line 154
    .line 155
    if-lt p3, v0, :cond_5

    .line 156
    .line 157
    sget-object p3, Lkmb;->C:Lomh;

    .line 158
    .line 159
    invoke-interface {p3}, Lomh;->g()Ljava/lang/Object;

    .line 160
    .line 161
    .line 162
    move-result-object p3

    .line 163
    check-cast p3, Ljava/lang/Boolean;

    .line 164
    .line 165
    invoke-virtual {p3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 166
    .line 167
    .line 168
    move-result p3

    .line 169
    if-eqz p3, :cond_5

    .line 170
    .line 171
    new-instance p3, Lkkn;

    .line 172
    .line 173
    new-instance v0, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;

    .line 174
    .line 175
    iget-object v3, p0, Lkmb;->c:Landroid/content/Context;

    .line 176
    .line 177
    invoke-direct {v0, v3}, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;-><init>(Landroid/content/Context;)V

    .line 178
    .line 179
    .line 180
    invoke-direct {p0}, Lkmb;->as()Lkkq;

    .line 181
    .line 182
    .line 183
    move-result-object v3

    .line 184
    invoke-direct {p3, v0, v3}, Lkkn;-><init>(Lkkq;Lkkq;)V

    .line 185
    .line 186
    .line 187
    iput-object p3, p0, Lkmb;->p:Lkkq;

    .line 188
    .line 189
    goto :goto_3

    .line 190
    :cond_5
    invoke-direct {p0}, Lkmb;->as()Lkkq;

    .line 191
    .line 192
    .line 193
    move-result-object p3

    .line 194
    iput-object p3, p0, Lkmb;->p:Lkkq;

    .line 195
    .line 196
    :cond_6
    :goto_3
    invoke-direct {p0, v2}, Lkmb;->aw(Z)V

    .line 197
    .line 198
    .line 199
    iget-object p3, p0, Lkmb;->p:Lkkq;

    .line 200
    .line 201
    if-eqz p3, :cond_7

    .line 202
    .line 203
    invoke-interface {p3}, Lkkq;->hu()V

    .line 204
    .line 205
    .line 206
    :cond_7
    iget-object p3, p0, Lkmb;->v:Lklb;

    .line 207
    .line 208
    if-nez p3, :cond_8

    .line 209
    .line 210
    new-instance p3, Lklb;

    .line 211
    .line 212
    iget-object v0, p0, Lkmb;->j:Lqhw;

    .line 213
    .line 214
    iget-object v3, p0, Lkmb;->p:Lkkq;

    .line 215
    .line 216
    invoke-direct {p3, v0, p0, v3}, Lklb;-><init>(Lqhw;Lkkx;Lkkq;)V

    .line 217
    .line 218
    .line 219
    iput-object p3, p0, Lkmb;->v:Lklb;

    .line 220
    .line 221
    :cond_8
    iget-boolean v0, p3, Lklb;->c:Z

    .line 222
    .line 223
    if-nez v0, :cond_c

    .line 224
    .line 225
    iput-boolean v2, p3, Lklb;->c:Z

    .line 226
    .line 227
    new-instance v0, Lkkz;

    .line 228
    .line 229
    invoke-direct {v0, p3}, Lkkz;-><init>(Lklb;)V

    .line 230
    .line 231
    .line 232
    iput-object v0, p3, Lklb;->j:Lkkp;

    .line 233
    .line 234
    iget-object v0, p3, Lklb;->f:Lrjg;

    .line 235
    .line 236
    iget-object v3, p3, Lklb;->g:Lycf;

    .line 237
    .line 238
    invoke-virtual {v0, v3}, Lrjg;->e(Ljava/util/concurrent/Executor;)V

    .line 239
    .line 240
    .line 241
    iget v0, p3, Lklb;->b:I

    .line 242
    .line 243
    invoke-static {}, Lrji;->c()Z

    .line 244
    .line 245
    .line 246
    move-result v3

    .line 247
    if-nez v3, :cond_9

    .line 248
    .line 249
    const/4 v1, 0x3

    .line 250
    goto :goto_4

    .line 251
    :cond_9
    iget v3, p3, Lklb;->b:I

    .line 252
    .line 253
    if-ne v3, v2, :cond_a

    .line 254
    .line 255
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 256
    .line 257
    .line 258
    move-result-object v3

    .line 259
    invoke-virtual {v3}, Lj$/time/Instant;->toEpochMilli()J

    .line 260
    .line 261
    .line 262
    move-result-wide v3

    .line 263
    iget-wide v5, p3, Lklb;->h:J

    .line 264
    .line 265
    sub-long/2addr v3, v5

    .line 266
    const-wide/16 v5, 0x7530

    .line 267
    .line 268
    cmp-long v3, v3, v5

    .line 269
    .line 270
    if-gtz v3, :cond_b

    .line 271
    .line 272
    :cond_a
    move v1, v0

    .line 273
    :cond_b
    :goto_4
    invoke-static {v1}, Lklb;->a(I)I

    .line 274
    .line 275
    .line 276
    move-result v0

    .line 277
    invoke-static {v0}, Lkvl;->A(I)Z

    .line 278
    .line 279
    .line 280
    move-result v0

    .line 281
    invoke-virtual {p3, v1, v0}, Lklb;->f(IZ)V

    .line 282
    .line 283
    .line 284
    :cond_c
    invoke-direct {p0}, Lkmb;->aA()V

    .line 285
    .line 286
    .line 287
    iput v2, p0, Lkmb;->o:I

    .line 288
    .line 289
    const/4 p3, 0x1

    .line 290
    invoke-super/range {p0 .. p5}, Lhdy;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 291
    .line 292
    .line 293
    monitor-exit p0

    .line 294
    move v1, v2

    .line 295
    return v1

    .line 296
    :goto_5
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 297
    throw p1

    .line 298
    :catchall_0
    move-exception v0

    .line 299
    move-object p1, v0

    .line 300
    goto :goto_5
.end method

.method public final ga()V
    .locals 2

    .line 1
    const/4 v0, 0x5

    .line 2
    invoke-virtual {p0, v0}, Lkmb;->ag(I)V

    .line 3
    .line 4
    .line 5
    invoke-virtual {p0}, Lkmb;->J()V

    .line 6
    .line 7
    .line 8
    sget-object v0, Lkmb;->D:Locc;

    .line 9
    .line 10
    const-string v1, "clear translate because input started."

    .line 11
    .line 12
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0}, Lkmb;->ai()V

    .line 16
    .line 17
    .line 18
    const-string v0, ""

    .line 19
    .line 20
    iput-object v0, p0, Lkmb;->s:Ljava/lang/CharSequence;

    .line 21
    .line 22
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 9

    .line 1
    const-string v0, "TranslateUiExtension.onCreate"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-super {p0, p1, p2}, Lhdy;->gb(Landroid/content/Context;Lqkv;)V

    .line 7
    .line 8
    .line 9
    new-instance p2, Lklq;

    .line 10
    .line 11
    invoke-direct {p2, p1}, Lklq;-><init>(Landroid/content/Context;)V

    .line 12
    .line 13
    .line 14
    iput-object p2, p0, Lkmb;->q:Lklq;

    .line 15
    .line 16
    iget-object v0, p2, Lklq;->b:Lklo;

    .line 17
    .line 18
    const v1, 0x7f140aa3

    .line 19
    .line 20
    .line 21
    const v2, 0x7f140aa1

    .line 22
    .line 23
    .line 24
    const v3, 0x7f140aa5

    .line 25
    .line 26
    .line 27
    invoke-virtual {v0, v3, v1, v2}, Lkln;->k(III)V

    .line 28
    .line 29
    .line 30
    iget-object v1, v0, Lklo;->f:Lkkw;

    .line 31
    .line 32
    invoke-virtual {v1}, Lkkw;->d()Z

    .line 33
    .line 34
    .line 35
    move-result v2

    .line 36
    const/4 v3, 0x0

    .line 37
    if-eqz v2, :cond_3

    .line 38
    .line 39
    iget-object v2, v0, Lklo;->a:Landroid/content/Context;

    .line 40
    .line 41
    invoke-static {v2}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 42
    .line 43
    .line 44
    invoke-static {}, Lphn;->a()Lwyx;

    .line 45
    .line 46
    .line 47
    move-result-object v2

    .line 48
    invoke-virtual {v2}, Lwyx;->isEmpty()Z

    .line 49
    .line 50
    .line 51
    move-result v4

    .line 52
    if-nez v4, :cond_3

    .line 53
    .line 54
    new-instance v4, Ljava/util/ArrayList;

    .line 55
    .line 56
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 57
    .line 58
    .line 59
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 60
    .line 61
    .line 62
    move-result v5

    .line 63
    move v6, v3

    .line 64
    :goto_0
    if-ge v6, v5, :cond_1

    .line 65
    .line 66
    invoke-interface {v2, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v7

    .line 70
    check-cast v7, Lpho;

    .line 71
    .line 72
    invoke-interface {v7}, Lpho;->i()Lskw;

    .line 73
    .line 74
    .line 75
    move-result-object v7

    .line 76
    iget-object v7, v7, Lskw;->n:Ljava/lang/String;

    .line 77
    .line 78
    invoke-virtual {v0, v7}, Lkln;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object v8

    .line 82
    invoke-static {v8}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 83
    .line 84
    .line 85
    move-result v8

    .line 86
    if-nez v8, :cond_0

    .line 87
    .line 88
    invoke-interface {v4, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 89
    .line 90
    .line 91
    :cond_0
    add-int/lit8 v6, v6, 0x1

    .line 92
    .line 93
    goto :goto_0

    .line 94
    :cond_1
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 95
    .line 96
    .line 97
    move-result v0

    .line 98
    if-nez v0, :cond_3

    .line 99
    .line 100
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 101
    .line 102
    .line 103
    move-result v0

    .line 104
    move v2, v3

    .line 105
    :goto_1
    if-ge v2, v0, :cond_2

    .line 106
    .line 107
    invoke-interface {v4, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v5

    .line 111
    check-cast v5, Ljava/lang/String;

    .line 112
    .line 113
    invoke-virtual {v1, v5}, Lkkw;->c(Ljava/lang/Object;)V

    .line 114
    .line 115
    .line 116
    add-int/lit8 v2, v2, 0x1

    .line 117
    .line 118
    goto :goto_1

    .line 119
    :cond_2
    invoke-virtual {v1}, Lkkw;->e()V

    .line 120
    .line 121
    .line 122
    :cond_3
    iget-object p2, p2, Lklq;->c:Lklp;

    .line 123
    .line 124
    const v0, 0x7f140aa4

    .line 125
    .line 126
    .line 127
    const v1, 0x7f140aa2

    .line 128
    .line 129
    .line 130
    const v2, 0x7f140aa6

    .line 131
    .line 132
    .line 133
    invoke-virtual {p2, v2, v0, v1}, Lkln;->k(III)V

    .line 134
    .line 135
    .line 136
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 137
    .line 138
    .line 139
    move-result-object p1

    .line 140
    invoke-virtual {p1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 141
    .line 142
    .line 143
    move-result-object p1

    .line 144
    iget-object p1, p1, Landroid/content/res/Configuration;->locale:Ljava/util/Locale;

    .line 145
    .line 146
    iget-object p2, p0, Lkmb;->q:Lklq;

    .line 147
    .line 148
    if-nez p1, :cond_4

    .line 149
    .line 150
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    .line 151
    .line 152
    .line 153
    move-result-object p1

    .line 154
    :cond_4
    invoke-virtual {p2, p1}, Lklq;->c(Ljava/util/Locale;)V

    .line 155
    .line 156
    .line 157
    iput v3, p0, Lkmb;->o:I

    .line 158
    .line 159
    new-instance p1, Lkfa;

    .line 160
    .line 161
    const/16 p2, 0xa

    .line 162
    .line 163
    invoke-direct {p1, p0, p2}, Lkfa;-><init>(Ljava/lang/Object;I)V

    .line 164
    .line 165
    .line 166
    iput-object p1, p0, Lkmb;->F:Ljava/lang/Runnable;

    .line 167
    .line 168
    new-instance p1, Lklx;

    .line 169
    .line 170
    const/4 p2, 0x1

    .line 171
    invoke-direct {p1, p0, p2}, Lklx;-><init>(Lkmb;I)V

    .line 172
    .line 173
    .line 174
    iput-object p1, p0, Lkmb;->t:Lkkt;

    .line 175
    .line 176
    new-instance p1, Lklx;

    .line 177
    .line 178
    invoke-direct {p1, p0, v3}, Lklx;-><init>(Lkmb;I)V

    .line 179
    .line 180
    .line 181
    iput-object p1, p0, Lkmb;->u:Lkkt;

    .line 182
    .line 183
    new-instance p1, Lkly;

    .line 184
    .line 185
    invoke-direct {p1, p0}, Lkly;-><init>(Lkmb;)V

    .line 186
    .line 187
    .line 188
    iput-object p1, p0, Lkmb;->G:Lkko;

    .line 189
    .line 190
    iget-object p0, p0, Lkmb;->O:Lpmi;

    .line 191
    .line 192
    sget-object p1, Lnqi;->a:Lnqi;

    .line 193
    .line 194
    invoke-virtual {p0, p1}, Lpmi;->e(Ljava/util/concurrent/Executor;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 195
    .line 196
    .line 197
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 198
    .line 199
    .line 200
    return-void

    .line 201
    :catchall_0
    move-exception p0

    .line 202
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 203
    .line 204
    .line 205
    throw p0
.end method

.method public final gc()V
    .locals 1

    .line 1
    const-string v0, "TranslateUiExtension.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lkmb;->O:Lpmi;

    .line 7
    .line 8
    invoke-virtual {v0}, Lpmi;->g()V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lkmb;->p:Lkkq;

    .line 12
    .line 13
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 14
    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    iput-object v0, p0, Lkmb;->p:Lkkq;

    .line 18
    .line 19
    iput-object v0, p0, Lkmb;->v:Lklb;

    .line 20
    .line 21
    iget-object v0, p0, Lkmb;->q:Lklq;

    .line 22
    .line 23
    invoke-virtual {v0}, Lklq;->b()V

    .line 24
    .line 25
    .line 26
    invoke-super {p0}, Lhdy;->gc()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 27
    .line 28
    .line 29
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 30
    .line 31
    .line 32
    return-void

    .line 33
    :catchall_0
    move-exception p0

    .line 34
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 35
    .line 36
    .line 37
    throw p0
.end method

.method public final hF()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final hH()V
    .locals 4

    .line 1
    iget-object v0, p0, Lkmb;->e:Lpnp;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget v0, p0, Lkmb;->o:I

    .line 6
    .line 7
    invoke-static {v0}, Lkmb;->aB(I)Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    invoke-static {v0}, Lkmb;->aq(I)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    sget-object v0, Lnqi;->b:Lnqi;

    .line 20
    .line 21
    iget-object p0, p0, Lkmb;->F:Ljava/lang/Runnable;

    .line 22
    .line 23
    const-wide/16 v1, 0xc8

    .line 24
    .line 25
    sget-object v3, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 26
    .line 27
    invoke-interface {v0, p0, v1, v2, v3}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 28
    .line 29
    .line 30
    :cond_0
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 10

    .line 1
    iget v0, p0, Lkmb;->o:I

    .line 2
    .line 3
    invoke-static {v0}, Lkmb;->aB(I)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-super {p0, p1}, Lhdy;->m(Lojj;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0

    .line 14
    :cond_0
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    if-eqz v0, :cond_8

    .line 19
    .line 20
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    iget v1, v0, Lqey;->c:I

    .line 25
    .line 26
    const/16 v2, -0x275f

    .line 27
    .line 28
    const/4 v3, 0x2

    .line 29
    if-ne v1, v2, :cond_7

    .line 30
    .line 31
    iget-object p1, v0, Lqey;->e:Ljava/lang/Object;

    .line 32
    .line 33
    instance-of v0, p1, Ljava/lang/String;

    .line 34
    .line 35
    const/4 v1, 0x1

    .line 36
    if-eqz v0, :cond_6

    .line 37
    .line 38
    check-cast p1, Ljava/lang/String;

    .line 39
    .line 40
    const-string v0, "source"

    .line 41
    .line 42
    invoke-virtual {p1, v0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    const/16 v2, 0x9

    .line 47
    .line 48
    if-eqz v0, :cond_1

    .line 49
    .line 50
    iget-object p1, p0, Lkmb;->r:Lkku;

    .line 51
    .line 52
    if-nez p1, :cond_5

    .line 53
    .line 54
    new-instance v3, Lkku;

    .line 55
    .line 56
    iget-object v5, p0, Lkmb;->q:Lklq;

    .line 57
    .line 58
    iget-object v6, v5, Lklq;->b:Lklo;

    .line 59
    .line 60
    new-instance v7, Ljzj;

    .line 61
    .line 62
    const/4 p1, 0x7

    .line 63
    invoke-direct {v7, p0, p1}, Ljzj;-><init>(Ljava/lang/Object;I)V

    .line 64
    .line 65
    .line 66
    iget-object v8, p0, Lkmb;->t:Lkkt;

    .line 67
    .line 68
    new-instance v9, Lkfa;

    .line 69
    .line 70
    invoke-direct {v9, p0, v2}, Lkfa;-><init>(Ljava/lang/Object;I)V

    .line 71
    .line 72
    .line 73
    const v4, 0x7f141202

    .line 74
    .line 75
    .line 76
    invoke-direct/range {v3 .. v9}, Lkku;-><init>(ILklq;Lklm;Lwqz;Lkkt;Ljava/lang/Runnable;)V

    .line 77
    .line 78
    .line 79
    invoke-direct {p0, v3}, Lkmb;->az(Lkku;)V

    .line 80
    .line 81
    .line 82
    goto/16 :goto_1

    .line 83
    .line 84
    :cond_1
    const-string v0, "target"

    .line 85
    .line 86
    invoke-virtual {p1, v0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 87
    .line 88
    .line 89
    move-result v0

    .line 90
    if-eqz v0, :cond_2

    .line 91
    .line 92
    iget-object p1, p0, Lkmb;->r:Lkku;

    .line 93
    .line 94
    if-nez p1, :cond_5

    .line 95
    .line 96
    new-instance v3, Lkku;

    .line 97
    .line 98
    iget-object v5, p0, Lkmb;->q:Lklq;

    .line 99
    .line 100
    iget-object v6, v5, Lklq;->c:Lklp;

    .line 101
    .line 102
    new-instance v7, Ljzj;

    .line 103
    .line 104
    const/16 p1, 0x8

    .line 105
    .line 106
    invoke-direct {v7, p0, p1}, Ljzj;-><init>(Ljava/lang/Object;I)V

    .line 107
    .line 108
    .line 109
    iget-object v8, p0, Lkmb;->u:Lkkt;

    .line 110
    .line 111
    new-instance v9, Lkfa;

    .line 112
    .line 113
    invoke-direct {v9, p0, v2}, Lkfa;-><init>(Ljava/lang/Object;I)V

    .line 114
    .line 115
    .line 116
    const v4, 0x7f141203

    .line 117
    .line 118
    .line 119
    invoke-direct/range {v3 .. v9}, Lkku;-><init>(ILklq;Lklm;Lwqz;Lkkt;Ljava/lang/Runnable;)V

    .line 120
    .line 121
    .line 122
    invoke-direct {p0, v3}, Lkmb;->az(Lkku;)V

    .line 123
    .line 124
    .line 125
    goto/16 :goto_1

    .line 126
    .line 127
    :cond_2
    const-string v0, "swap"

    .line 128
    .line 129
    invoke-virtual {p1, v0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 130
    .line 131
    .line 132
    move-result p1

    .line 133
    if-eqz p1, :cond_5

    .line 134
    .line 135
    iget-object p1, p0, Lkmb;->j:Lqhw;

    .line 136
    .line 137
    sget-object v0, Lklr;->e:Lklr;

    .line 138
    .line 139
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 140
    .line 141
    .line 142
    move-result-object v2

    .line 143
    new-array v3, v1, [Ljava/lang/Object;

    .line 144
    .line 145
    const/4 v4, 0x0

    .line 146
    aput-object v2, v3, v4

    .line 147
    .line 148
    invoke-interface {p1, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 149
    .line 150
    .line 151
    iget-object p1, p0, Lkmb;->q:Lklq;

    .line 152
    .line 153
    invoke-virtual {p1}, Lklq;->d()Z

    .line 154
    .line 155
    .line 156
    move-result v0

    .line 157
    if-eqz v0, :cond_4

    .line 158
    .line 159
    iget-object v0, p1, Lklq;->b:Lklo;

    .line 160
    .line 161
    iget-object v2, p1, Lklq;->c:Lklp;

    .line 162
    .line 163
    iget-object v3, v2, Lkln;->d:Ljava/lang/String;

    .line 164
    .line 165
    invoke-virtual {v0, v3}, Lkln;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 166
    .line 167
    .line 168
    move-result-object v3

    .line 169
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 170
    .line 171
    .line 172
    move-result v3

    .line 173
    if-nez v3, :cond_4

    .line 174
    .line 175
    invoke-virtual {v0}, Lklo;->o()Ljava/lang/String;

    .line 176
    .line 177
    .line 178
    move-result-object v3

    .line 179
    invoke-virtual {v2, v3}, Lkln;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 180
    .line 181
    .line 182
    move-result-object v3

    .line 183
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 184
    .line 185
    .line 186
    move-result v3

    .line 187
    if-nez v3, :cond_4

    .line 188
    .line 189
    iget-object p1, v0, Lklo;->e:Ljava/lang/String;

    .line 190
    .line 191
    if-nez p1, :cond_3

    .line 192
    .line 193
    invoke-virtual {v0}, Lklo;->o()Ljava/lang/String;

    .line 194
    .line 195
    .line 196
    move-result-object p1

    .line 197
    :cond_3
    iget-object v3, v2, Lkln;->d:Ljava/lang/String;

    .line 198
    .line 199
    invoke-virtual {v0, v3}, Lkln;->h(Ljava/lang/String;)Z

    .line 200
    .line 201
    .line 202
    invoke-virtual {v2, p1}, Lkln;->h(Ljava/lang/String;)Z

    .line 203
    .line 204
    .line 205
    goto :goto_0

    .line 206
    :cond_4
    sget-object v0, Lklq;->a:Lxhg;

    .line 207
    .line 208
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 209
    .line 210
    .line 211
    move-result-object v0

    .line 212
    check-cast v0, Lxhd;

    .line 213
    .line 214
    const/16 v2, 0xdb

    .line 215
    .line 216
    const-string v3, "TranslateLanguage.java"

    .line 217
    .line 218
    const-string v4, "com/google/android/apps/inputmethod/libs/translate/TranslateLanguage"

    .line 219
    .line 220
    const-string v5, "swapLanguage"

    .line 221
    .line 222
    invoke-interface {v0, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 223
    .line 224
    .line 225
    move-result-object v0

    .line 226
    check-cast v0, Lxhd;

    .line 227
    .line 228
    iget-object v2, p1, Lklq;->b:Lklo;

    .line 229
    .line 230
    invoke-virtual {v2}, Lklo;->o()Ljava/lang/String;

    .line 231
    .line 232
    .line 233
    move-result-object v2

    .line 234
    iget-object p1, p1, Lklq;->c:Lklp;

    .line 235
    .line 236
    iget-object p1, p1, Lkln;->d:Ljava/lang/String;

    .line 237
    .line 238
    const-string v3, "Language pair is not swappable(%s, %s)"

    .line 239
    .line 240
    invoke-interface {v0, v3, v2, p1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 241
    .line 242
    .line 243
    :goto_0
    invoke-virtual {p0, v1}, Lkmb;->ak(Z)V

    .line 244
    .line 245
    .line 246
    :cond_5
    :goto_1
    iput-boolean v1, p0, Lkmb;->z:Z

    .line 247
    .line 248
    :cond_6
    move p0, v1

    .line 249
    goto :goto_2

    .line 250
    :cond_7
    iget-object v0, p0, Lkmb;->e:Lpnp;

    .line 251
    .line 252
    if-eqz v0, :cond_8

    .line 253
    .line 254
    sget-object v0, Lqfa;->a:Lqez;

    .line 255
    .line 256
    invoke-static {v1}, Lqez;->e(I)Z

    .line 257
    .line 258
    .line 259
    move-result v0

    .line 260
    if-eqz v0, :cond_8

    .line 261
    .line 262
    iput v3, p0, Lkmb;->o:I

    .line 263
    .line 264
    :cond_8
    invoke-super {p0, p1}, Lhdy;->m(Lojj;)Z

    .line 265
    .line 266
    .line 267
    move-result p0

    .line 268
    :goto_2
    return p0
.end method

.method public final onTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Lkmb;->G()Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    if-eqz p1, :cond_1

    .line 6
    .line 7
    iget p2, p0, Lkmb;->o:I

    .line 8
    .line 9
    invoke-static {p2}, Lkmb;->aB(I)Z

    .line 10
    .line 11
    .line 12
    move-result p2

    .line 13
    if-eqz p2, :cond_1

    .line 14
    .line 15
    iget-object p2, p0, Lhdy;->a:Ljava/lang/String;

    .line 16
    .line 17
    invoke-static {p2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 18
    .line 19
    .line 20
    move-result p2

    .line 21
    const/4 v0, 0x1

    .line 22
    if-eq v0, p2, :cond_0

    .line 23
    .line 24
    const/4 p2, 0x2

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    move p2, v0

    .line 27
    :goto_0
    iput p2, p0, Lkmb;->o:I

    .line 28
    .line 29
    invoke-virtual {p0, v0}, Lkmb;->ao(Z)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {p0}, Lkmb;->ai()V

    .line 33
    .line 34
    .line 35
    invoke-virtual {p0}, Lkmb;->ar()Z

    .line 36
    .line 37
    .line 38
    move-result p2

    .line 39
    if-eqz p2, :cond_1

    .line 40
    .line 41
    invoke-direct {p0}, Lkmb;->ay()V

    .line 42
    .line 43
    .line 44
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    invoke-virtual {p0}, Loki;->n()Landroid/view/inputmethod/EditorInfo;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    invoke-virtual {p1, p0}, Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;->E(Landroid/view/inputmethod/EditorInfo;)V

    .line 53
    .line 54
    .line 55
    :cond_1
    const/4 p0, 0x0

    .line 56
    return p0
.end method

.method protected final t()Ljava/lang/CharSequence;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lhec;->B()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0}, Lhec;->ab()Loki;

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
    const/4 v1, 0x1

    .line 14
    if-eq v1, p0, :cond_0

    .line 15
    .line 16
    const p0, 0x7f141205

    .line 17
    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const p0, 0x7f141206

    .line 21
    .line 22
    .line 23
    :goto_0
    if-eqz v0, :cond_1

    .line 24
    .line 25
    invoke-virtual {v0, p0}, Landroid/content/Context;->getText(I)Ljava/lang/CharSequence;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    goto :goto_1

    .line 30
    :cond_1
    const-string p0, ""

    .line 31
    .line 32
    :goto_1
    return-object p0
.end method

.method protected final u(Ljava/util/Map;Lojw;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lkmb;->B:Luyw;

    .line 2
    .line 3
    invoke-virtual {v0}, Luyw;->b()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Lkmb;->G()Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    iget-object v1, p0, Lkmb;->q:Lklq;

    .line 13
    .line 14
    iget-object v2, v0, Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;->b:Lkll;

    .line 15
    .line 16
    iput-object v1, v2, Lkll;->a:Lklq;

    .line 17
    .line 18
    iget-object v1, p0, Lkmb;->v:Lklb;

    .line 19
    .line 20
    if-eqz v1, :cond_0

    .line 21
    .line 22
    invoke-virtual {v1}, Lklb;->b()I

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    invoke-virtual {v0, v1}, Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;->c(I)V

    .line 27
    .line 28
    .line 29
    :cond_0
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    invoke-virtual {v1}, Loki;->n()Landroid/view/inputmethod/EditorInfo;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    invoke-virtual {v0, v1}, Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;->E(Landroid/view/inputmethod/EditorInfo;)V

    .line 38
    .line 39
    .line 40
    :cond_1
    invoke-super {p0, p1, p2}, Lhdy;->u(Ljava/util/Map;Lojw;)V

    .line 41
    .line 42
    .line 43
    if-eqz v0, :cond_6

    .line 44
    .line 45
    new-instance p1, Lklw;

    .line 46
    .line 47
    invoke-direct {p1, p0, v0}, Lklw;-><init>(Lkmb;Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;)V

    .line 48
    .line 49
    .line 50
    iput-object p1, v0, Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;->f:Landroid/widget/TextView$OnEditorActionListener;

    .line 51
    .line 52
    new-instance p1, Lkak;

    .line 53
    .line 54
    const/16 p2, 0xd

    .line 55
    .line 56
    invoke-direct {p1, p0, p2}, Lkak;-><init>(Ljava/lang/Object;I)V

    .line 57
    .line 58
    .line 59
    iget-object p2, v0, Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;->c:Ljava/util/function/Consumer;

    .line 60
    .line 61
    if-eq p1, p2, :cond_2

    .line 62
    .line 63
    iput-object p1, v0, Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;->c:Ljava/util/function/Consumer;

    .line 64
    .line 65
    :cond_2
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;->k()V

    .line 66
    .line 67
    .line 68
    invoke-virtual {v0, p0}, Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;->o(Landroid/view/View$OnTouchListener;)V

    .line 69
    .line 70
    .line 71
    invoke-virtual {p0}, Lkmb;->ar()Z

    .line 72
    .line 73
    .line 74
    move-result p1

    .line 75
    const/4 p2, 0x0

    .line 76
    if-nez p1, :cond_4

    .line 77
    .line 78
    iget-object p1, p0, Lkmb;->j:Lqhw;

    .line 79
    .line 80
    sget-object v0, Lklr;->a:Lklr;

    .line 81
    .line 82
    const/4 v1, 0x3

    .line 83
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 84
    .line 85
    .line 86
    move-result-object v1

    .line 87
    const/4 v2, 0x1

    .line 88
    new-array v2, v2, [Ljava/lang/Object;

    .line 89
    .line 90
    aput-object v1, v2, p2

    .line 91
    .line 92
    invoke-interface {p1, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    iget-object p1, p0, Lkmb;->v:Lklb;

    .line 96
    .line 97
    if-eqz p1, :cond_3

    .line 98
    .line 99
    invoke-virtual {p1}, Lklb;->c()V

    .line 100
    .line 101
    .line 102
    :cond_3
    invoke-virtual {p0}, Lkmb;->ai()V

    .line 103
    .line 104
    .line 105
    goto :goto_1

    .line 106
    :cond_4
    invoke-direct {p0, p2}, Lkmb;->aw(Z)V

    .line 107
    .line 108
    .line 109
    invoke-direct {p0}, Lkmb;->ay()V

    .line 110
    .line 111
    .line 112
    invoke-virtual {p0}, Lhec;->C()Lpho;

    .line 113
    .line 114
    .line 115
    move-result-object p1

    .line 116
    iget-boolean v0, p0, Lkmb;->J:Z

    .line 117
    .line 118
    if-nez v0, :cond_5

    .line 119
    .line 120
    if-eqz p1, :cond_5

    .line 121
    .line 122
    invoke-interface {p1}, Lpho;->i()Lskw;

    .line 123
    .line 124
    .line 125
    move-result-object p1

    .line 126
    iget-object p1, p1, Lskw;->n:Ljava/lang/String;

    .line 127
    .line 128
    invoke-virtual {p0, p1, p2}, Lkmb;->am(Ljava/lang/String;Z)V

    .line 129
    .line 130
    .line 131
    goto :goto_0

    .line 132
    :cond_5
    iput-boolean p2, p0, Lkmb;->J:Z

    .line 133
    .line 134
    :goto_0
    invoke-virtual {p0, p2}, Lkmb;->ak(Z)V

    .line 135
    .line 136
    .line 137
    :cond_6
    :goto_1
    return-void
.end method

.method protected final v()V
    .locals 6

    .line 1
    iget-object v0, p0, Lkmb;->j:Lqhw;

    .line 2
    .line 3
    sget-object v1, Lklr;->b:Lklr;

    .line 4
    .line 5
    iget-boolean v2, p0, Lkmb;->z:Z

    .line 6
    .line 7
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    const/4 v3, 0x1

    .line 12
    new-array v4, v3, [Ljava/lang/Object;

    .line 13
    .line 14
    const/4 v5, 0x0

    .line 15
    aput-object v2, v4, v5

    .line 16
    .line 17
    invoke-interface {v0, v1, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    iput-boolean v5, p0, Lkmb;->z:Z

    .line 21
    .line 22
    invoke-virtual {p0, v3}, Lkmb;->ag(I)V

    .line 23
    .line 24
    .line 25
    iget-object v0, p0, Lkmb;->j:Lqhw;

    .line 26
    .line 27
    sget-object v1, Lklr;->c:Lklr;

    .line 28
    .line 29
    iget v2, p0, Lkmb;->M:I

    .line 30
    .line 31
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    new-array v3, v3, [Ljava/lang/Object;

    .line 36
    .line 37
    aput-object v2, v3, v5

    .line 38
    .line 39
    invoke-interface {v0, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    iput v5, p0, Lkmb;->M:I

    .line 43
    .line 44
    iget-object v0, p0, Lkmb;->B:Luyw;

    .line 45
    .line 46
    invoke-virtual {v0}, Luyw;->b()V

    .line 47
    .line 48
    .line 49
    iget-object v0, p0, Lkmb;->q:Lklq;

    .line 50
    .line 51
    invoke-virtual {v0}, Lklq;->b()V

    .line 52
    .line 53
    .line 54
    iget-object v0, p0, Lkmb;->v:Lklb;

    .line 55
    .line 56
    if-eqz v0, :cond_0

    .line 57
    .line 58
    iget-boolean v1, v0, Lklb;->c:Z

    .line 59
    .line 60
    if-eqz v1, :cond_0

    .line 61
    .line 62
    iput-boolean v5, v0, Lklb;->c:Z

    .line 63
    .line 64
    iget-object v0, v0, Lklb;->f:Lrjg;

    .line 65
    .line 66
    invoke-virtual {v0}, Lrjg;->h()V

    .line 67
    .line 68
    .line 69
    :cond_0
    iget-object v0, p0, Lkmb;->r:Lkku;

    .line 70
    .line 71
    const/4 v1, 0x0

    .line 72
    if-eqz v0, :cond_1

    .line 73
    .line 74
    invoke-virtual {v0}, Lkku;->d()V

    .line 75
    .line 76
    .line 77
    iput-object v1, p0, Lkmb;->r:Lkku;

    .line 78
    .line 79
    :cond_1
    iget-object v0, p0, Lkmb;->Q:Lmhr;

    .line 80
    .line 81
    iget-object v2, v0, Lmhr;->b:Ljava/lang/Object;

    .line 82
    .line 83
    if-eqz v2, :cond_2

    .line 84
    .line 85
    check-cast v2, Lndy;

    .line 86
    .line 87
    invoke-virtual {v2}, Lndy;->h()V

    .line 88
    .line 89
    .line 90
    iput-object v1, v0, Lmhr;->b:Ljava/lang/Object;

    .line 91
    .line 92
    :cond_2
    iput-object v1, v0, Lmhr;->a:Ljava/lang/Object;

    .line 93
    .line 94
    iget-object v0, p0, Lkmb;->p:Lkkq;

    .line 95
    .line 96
    if-eqz v0, :cond_3

    .line 97
    .line 98
    invoke-interface {v0}, Lkkq;->c()V

    .line 99
    .line 100
    .line 101
    :cond_3
    iget-object v0, p0, Lkmb;->P:Lmtp;

    .line 102
    .line 103
    invoke-virtual {v0}, Lmtp;->g()V

    .line 104
    .line 105
    .line 106
    iput v5, p0, Lkmb;->o:I

    .line 107
    .line 108
    invoke-super {p0}, Lhdy;->v()V

    .line 109
    .line 110
    .line 111
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 116
    .line 117
    .line 118
    move-result-wide v0

    .line 119
    iput-wide v0, p0, Lkmb;->E:J

    .line 120
    .line 121
    return-void
.end method

.method protected final w()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final y()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-virtual {p0, v0}, Lkmb;->ah(Z)V

    .line 3
    .line 4
    .line 5
    invoke-direct {p0}, Lkmb;->av()V

    .line 6
    .line 7
    .line 8
    invoke-super {p0}, Lhdy;->y()V

    .line 9
    .line 10
    .line 11
    return-void
.end method
