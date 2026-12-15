.class public final Lkpz;
.super Lojv;
.source "PG"

# interfaces
.implements Lojl;


# static fields
.field public static final a:Lxhg;

.field public static final b:Lxaf;


# instance fields
.field public final c:Lqzm;

.field public d:Lpvz;

.field public e:Lkqa;

.field public f:Lskw;

.field public g:Ljava/lang/String;

.field public h:Lskw;

.field public i:Ljava/lang/String;

.field public j:I

.field private final k:Landroid/content/Context;

.field private final l:Lqhw;

.field private final m:Lpvx;

.field private final n:Lpgx;

.field private o:Lphe;


# direct methods
.method static constructor <clinit>()V
    .locals 7

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/vkpkmismatch/VkPkMismatchExtension"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkpz;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "turkish_f"

    .line 10
    .line 11
    const-string v1, "extended"

    .line 12
    .line 13
    const-string v2, "turkish_q"

    .line 14
    .line 15
    filled-new-array {v2, v0, v1}, [Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object v6

    .line 19
    const-string v4, "dvorak"

    .line 20
    .line 21
    const-string v5, "workman"

    .line 22
    .line 23
    const-string v0, "qwerty"

    .line 24
    .line 25
    const-string v1, "qwertz"

    .line 26
    .line 27
    const-string v2, "azerty"

    .line 28
    .line 29
    const-string v3, "colemak"

    .line 30
    .line 31
    invoke-static/range {v0 .. v6}, Lxaf;->u(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)Lxaf;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    sput-object v0, Lkpz;->b:Lxaf;

    .line 36
    .line 37
    return-void
.end method

.method public constructor <init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lkpw;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lkpw;-><init>(Lkpz;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lkpz;->o:Lphe;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput v0, p0, Lkpz;->j:I

    .line 13
    .line 14
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    iput-object v0, p0, Lkpz;->k:Landroid/content/Context;

    .line 19
    .line 20
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    iput-object p1, p0, Lkpz;->l:Lqhw;

    .line 25
    .line 26
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    iput-object p1, p0, Lkpz;->c:Lqzm;

    .line 31
    .line 32
    new-instance p1, Lkpx;

    .line 33
    .line 34
    invoke-direct {p1, p0}, Lkpx;-><init>(Lkpz;)V

    .line 35
    .line 36
    .line 37
    iput-object p1, p0, Lkpz;->m:Lpvx;

    .line 38
    .line 39
    new-instance p1, Lkpy;

    .line 40
    .line 41
    invoke-direct {p1, p0}, Lkpy;-><init>(Lkpz;)V

    .line 42
    .line 43
    .line 44
    iput-object p1, p0, Lkpz;->n:Lpgx;

    .line 45
    .line 46
    return-void
.end method

.method public static e(Landroid/view/InputDevice;Lskw;Ljava/lang/String;)Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p1, p1, Lskw;->n:Ljava/lang/String;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/view/InputDevice;->getName()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {p1, p2}, Lpix;->d(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    new-instance p2, Ljava/lang/StringBuilder;

    .line 12
    .line 13
    invoke-direct {p2}, Ljava/lang/StringBuilder;-><init>()V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 17
    .line 18
    .line 19
    const/16 p0, 0x3a

    .line 20
    .line 21
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 22
    .line 23
    .line 24
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 25
    .line 26
    .line 27
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    return-object p0
.end method

.method public static v(Lskw;Ljava/lang/String;Lwyx;Ljava/lang/String;)Z
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p0, :cond_6

    .line 3
    .line 4
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    const/4 v2, 0x1

    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    invoke-static {p3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-nez v1, :cond_0

    .line 16
    .line 17
    invoke-static {p1, p3}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    if-eqz p1, :cond_5

    .line 22
    .line 23
    :cond_0
    iget-object p1, p0, Lskw;->g:Ljava/lang/String;

    .line 24
    .line 25
    const-string p3, "und"

    .line 26
    .line 27
    invoke-static {p1, p3}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    if-eqz p1, :cond_1

    .line 32
    .line 33
    new-instance p1, Lsku;

    .line 34
    .line 35
    invoke-direct {p1, p0}, Lsku;-><init>(Lskw;)V

    .line 36
    .line 37
    .line 38
    const-string p0, "en"

    .line 39
    .line 40
    invoke-virtual {p1, p0}, Lsku;->f(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {p1}, Lsku;->a()Lskw;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    :cond_1
    invoke-interface {p2}, Ljava/util/List;->size()I

    .line 48
    .line 49
    .line 50
    move-result p1

    .line 51
    move p3, v0

    .line 52
    :goto_0
    if-ge p3, p1, :cond_5

    .line 53
    .line 54
    invoke-interface {p2, p3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    check-cast v1, Lskw;

    .line 59
    .line 60
    invoke-virtual {v1, p0}, Lskw;->u(Lskw;)Z

    .line 61
    .line 62
    .line 63
    move-result v3

    .line 64
    if-nez v3, :cond_4

    .line 65
    .line 66
    iget-object v3, p0, Lskw;->g:Ljava/lang/String;

    .line 67
    .line 68
    iget-object v4, v1, Lskw;->g:Ljava/lang/String;

    .line 69
    .line 70
    invoke-static {v3, v4}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 71
    .line 72
    .line 73
    move-result v3

    .line 74
    if-eqz v3, :cond_3

    .line 75
    .line 76
    iget-object v3, p0, Lskw;->i:Ljava/lang/String;

    .line 77
    .line 78
    if-eqz v3, :cond_2

    .line 79
    .line 80
    iget-object v4, v1, Lskw;->i:Ljava/lang/String;

    .line 81
    .line 82
    if-eqz v4, :cond_2

    .line 83
    .line 84
    invoke-static {v3, v4}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 85
    .line 86
    .line 87
    move-result v3

    .line 88
    if-eqz v3, :cond_3

    .line 89
    .line 90
    :cond_2
    iget-object v3, p0, Lskw;->j:Ljava/lang/String;

    .line 91
    .line 92
    if-eqz v3, :cond_4

    .line 93
    .line 94
    iget-object v1, v1, Lskw;->j:Ljava/lang/String;

    .line 95
    .line 96
    if-eqz v1, :cond_4

    .line 97
    .line 98
    invoke-static {v3, v1}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 99
    .line 100
    .line 101
    move-result v1

    .line 102
    if-nez v1, :cond_4

    .line 103
    .line 104
    :cond_3
    move v1, v0

    .line 105
    goto :goto_1

    .line 106
    :cond_4
    move v1, v2

    .line 107
    :goto_1
    add-int/lit8 p3, p3, 0x1

    .line 108
    .line 109
    if-nez v1, :cond_6

    .line 110
    .line 111
    goto :goto_0

    .line 112
    :cond_5
    move v0, v2

    .line 113
    :cond_6
    return v0
.end method


# virtual methods
.method public final c()V
    .locals 5

    .line 1
    iget-object v0, p0, Lkpz;->d:Lpvz;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-object v2, p0, Lkpz;->m:Lpvx;

    .line 7
    .line 8
    sget-object v3, Lqge;->j:Lqge;

    .line 9
    .line 10
    sget-object v4, Lqgi;->d:Lqgi;

    .line 11
    .line 12
    check-cast v0, Lpwo;

    .line 13
    .line 14
    invoke-virtual {v0, v3, v4, v2}, Lpwo;->C(Lqge;Lqgi;Lpvx;)V

    .line 15
    .line 16
    .line 17
    iput-object v1, p0, Lkpz;->d:Lpvz;

    .line 18
    .line 19
    :cond_0
    iget-object v0, p0, Lkpz;->o:Lphe;

    .line 20
    .line 21
    if-eqz v0, :cond_1

    .line 22
    .line 23
    invoke-virtual {v0}, Lphe;->h()V

    .line 24
    .line 25
    .line 26
    iput-object v1, p0, Lkpz;->o:Lphe;

    .line 27
    .line 28
    :cond_1
    iget-object p0, p0, Lkpz;->n:Lpgx;

    .line 29
    .line 30
    invoke-virtual {p0}, Lpgx;->f()V

    .line 31
    .line 32
    .line 33
    return-void
.end method

.method public final if()V
    .locals 4

    .line 1
    new-instance v0, Lfzb;

    .line 2
    .line 3
    const/16 v1, 0xb

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lfzb;-><init>(I)V

    .line 6
    .line 7
    .line 8
    invoke-static {v0}, Lpgy;->a(Lwrm;)Lxaf;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-virtual {v0}, Lxaf;->size()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    iput v0, p0, Lkpz;->j:I

    .line 17
    .line 18
    iget-object v0, p0, Lkpz;->n:Lpgx;

    .line 19
    .line 20
    sget-object v1, Lnqi;->b:Lnqi;

    .line 21
    .line 22
    invoke-virtual {v0, v1}, Lpgx;->d(Ljava/util/concurrent/Executor;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    invoke-virtual {v0}, Loki;->A()Lpvz;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    iput-object v0, p0, Lkpz;->d:Lpvz;

    .line 34
    .line 35
    sget-object v1, Lqge;->j:Lqge;

    .line 36
    .line 37
    sget-object v2, Lqgi;->d:Lqgi;

    .line 38
    .line 39
    iget-object v3, p0, Lkpz;->m:Lpvx;

    .line 40
    .line 41
    invoke-interface {v0, v1, v2, v3}, Lpvz;->m(Lqge;Lqgi;Lpvx;)V

    .line 42
    .line 43
    .line 44
    iget-object p0, p0, Lkpz;->o:Lphe;

    .line 45
    .line 46
    if-eqz p0, :cond_0

    .line 47
    .line 48
    sget-object v0, Lyav;->a:Lyav;

    .line 49
    .line 50
    invoke-virtual {p0, v0}, Lphe;->g(Ljava/util/concurrent/Executor;)V

    .line 51
    .line 52
    .line 53
    :cond_0
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 2

    .line 1
    invoke-virtual {p1}, Lojj;->k()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    iget-object p1, p1, Lojj;->u:Landroid/view/KeyEvent;

    .line 8
    .line 9
    iget v0, p0, Lkpz;->j:I

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    if-le v0, v1, :cond_1

    .line 13
    .line 14
    if-eqz p1, :cond_1

    .line 15
    .line 16
    iget-object v0, p0, Lkpz;->d:Lpvz;

    .line 17
    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    sget-object v1, Lqgi;->d:Lqgi;

    .line 21
    .line 22
    invoke-interface {v0, v1}, Lpvz;->a(Lqgi;)Landroid/view/View;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    invoke-virtual {p1}, Landroid/view/KeyEvent;->getDevice()Landroid/view/InputDevice;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    invoke-virtual {p0, v1}, Lkpz;->u(Landroid/view/InputDevice;)Z

    .line 31
    .line 32
    .line 33
    move-result v1

    .line 34
    if-eqz v1, :cond_0

    .line 35
    .line 36
    invoke-virtual {p1}, Landroid/view/KeyEvent;->getDevice()Landroid/view/InputDevice;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    invoke-virtual {p0, p1, v0}, Lkpz;->t(Landroid/view/InputDevice;Landroid/view/View;)V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_0
    iget-object p0, p0, Lkpz;->e:Lkqa;

    .line 45
    .line 46
    if-eqz p0, :cond_1

    .line 47
    .line 48
    invoke-virtual {p0}, Lkqa;->a()V

    .line 49
    .line 50
    .line 51
    :cond_1
    :goto_0
    const/4 p0, 0x0

    .line 52
    return p0
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final t(Landroid/view/InputDevice;Landroid/view/View;)V
    .locals 5

    .line 1
    if-eqz p2, :cond_2

    .line 2
    .line 3
    if-eqz p1, :cond_2

    .line 4
    .line 5
    iget-object v0, p0, Lkpz;->f:Lskw;

    .line 6
    .line 7
    if-eqz v0, :cond_2

    .line 8
    .line 9
    iget-object v0, p0, Lkpz;->h:Lskw;

    .line 10
    .line 11
    if-eqz v0, :cond_2

    .line 12
    .line 13
    invoke-static {}, Lmtq;->y()Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-nez v0, :cond_2

    .line 18
    .line 19
    iget-object v0, p0, Lkpz;->c:Lqzm;

    .line 20
    .line 21
    const-string v1, "vk_pk_mismatch_tooltip_shown"

    .line 22
    .line 23
    invoke-virtual {v0, v1}, Lqzm;->P(Ljava/lang/String;)Ljava/util/Set;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    if-eqz v0, :cond_0

    .line 28
    .line 29
    iget-object v1, p0, Lkpz;->h:Lskw;

    .line 30
    .line 31
    iget-object v2, p0, Lkpz;->i:Ljava/lang/String;

    .line 32
    .line 33
    invoke-static {p1, v1, v2}, Lkpz;->e(Landroid/view/InputDevice;Lskw;Ljava/lang/String;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    invoke-interface {v0, v1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    if-nez v0, :cond_2

    .line 42
    .line 43
    :cond_0
    invoke-virtual {p0, p1}, Lkpz;->u(Landroid/view/InputDevice;)Z

    .line 44
    .line 45
    .line 46
    move-result v0

    .line 47
    if-eqz v0, :cond_2

    .line 48
    .line 49
    invoke-static {}, Lpwr;->values()[Lpwr;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    invoke-static {v0}, Lj$/util/DesugarArrays;->stream([Ljava/lang/Object;)Lj$/util/stream/Stream;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    new-instance v1, Ljhj;

    .line 58
    .line 59
    const/16 v2, 0xe

    .line 60
    .line 61
    invoke-direct {v1, p0, v2}, Ljhj;-><init>(Ljava/lang/Object;I)V

    .line 62
    .line 63
    .line 64
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 65
    .line 66
    .line 67
    move-result v0

    .line 68
    if-eqz v0, :cond_2

    .line 69
    .line 70
    iget-object v0, p0, Lkpz;->e:Lkqa;

    .line 71
    .line 72
    if-nez v0, :cond_1

    .line 73
    .line 74
    iget-object v0, p0, Lkpz;->k:Landroid/content/Context;

    .line 75
    .line 76
    iget-object v1, p0, Lkpz;->l:Lqhw;

    .line 77
    .line 78
    new-instance v2, Lkqa;

    .line 79
    .line 80
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 81
    .line 82
    .line 83
    move-result-object v3

    .line 84
    invoke-virtual {v3}, Loki;->E()Lqxf;

    .line 85
    .line 86
    .line 87
    move-result-object v3

    .line 88
    invoke-direct {v2, v0, v1, v3}, Lkqa;-><init>(Landroid/content/Context;Lqhw;Lqxf;)V

    .line 89
    .line 90
    .line 91
    iput-object v2, p0, Lkpz;->e:Lkqa;

    .line 92
    .line 93
    move-object v0, v2

    .line 94
    :cond_1
    const v1, 0x7f0b2a71

    .line 95
    .line 96
    .line 97
    invoke-virtual {p2, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 98
    .line 99
    .line 100
    move-result-object p2

    .line 101
    new-instance v1, Ljxh;

    .line 102
    .line 103
    const/16 v2, 0xf

    .line 104
    .line 105
    const/4 v3, 0x0

    .line 106
    invoke-direct {v1, p0, p1, v2, v3}, Ljxh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 107
    .line 108
    .line 109
    if-eqz p2, :cond_2

    .line 110
    .line 111
    invoke-static {}, Lnod;->a()Lnob;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    invoke-virtual {p0, p2}, Lnob;->b(Landroid/view/View;)V

    .line 116
    .line 117
    .line 118
    const-string v2, "vk_pk_mismatch_tooltip"

    .line 119
    .line 120
    iput-object v2, p0, Lnob;->a:Ljava/lang/String;

    .line 121
    .line 122
    const v2, 0x7f0e0842

    .line 123
    .line 124
    .line 125
    invoke-virtual {p0, v2}, Lnob;->m(I)V

    .line 126
    .line 127
    .line 128
    const v2, 0x7f0804d6

    .line 129
    .line 130
    .line 131
    invoke-virtual {p0, v2}, Lnob;->k(I)V

    .line 132
    .line 133
    .line 134
    const v2, 0x7f1416e9

    .line 135
    .line 136
    .line 137
    invoke-virtual {p0, v2}, Lnob;->l(I)V

    .line 138
    .line 139
    .line 140
    new-instance v2, Lkcu;

    .line 141
    .line 142
    const/16 v4, 0x9

    .line 143
    .line 144
    invoke-direct {v2, v0, p2, v1, v4}, Lkcu;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 145
    .line 146
    .line 147
    iput-object v2, p0, Lnob;->e:Ljava/lang/Runnable;

    .line 148
    .line 149
    new-instance p2, Lkpi;

    .line 150
    .line 151
    const/4 v1, 0x3

    .line 152
    invoke-direct {p2, v0, v1}, Lkpi;-><init>(Ljava/lang/Object;I)V

    .line 153
    .line 154
    .line 155
    iput-object p2, p0, Lnob;->f:Ljava/lang/Runnable;

    .line 156
    .line 157
    const p2, 0x7f1416ea    # 1.9684472E38f

    .line 158
    .line 159
    .line 160
    invoke-virtual {p0, p2}, Lnob;->g(I)V

    .line 161
    .line 162
    .line 163
    const/4 p2, 0x1

    .line 164
    invoke-virtual {p0, p2}, Lnob;->h(Z)V

    .line 165
    .line 166
    .line 167
    new-instance v1, Lkpi;

    .line 168
    .line 169
    const/4 v2, 0x4

    .line 170
    invoke-direct {v1, v0, v2}, Lkpi;-><init>(Ljava/lang/Object;I)V

    .line 171
    .line 172
    .line 173
    iput-object v1, p0, Lnob;->c:Ljava/lang/Runnable;

    .line 174
    .line 175
    const v1, 0x7f1416eb

    .line 176
    .line 177
    .line 178
    invoke-virtual {p0, v1}, Lnob;->i(I)V

    .line 179
    .line 180
    .line 181
    invoke-virtual {p0, p2}, Lnob;->j(Z)V

    .line 182
    .line 183
    .line 184
    new-instance p2, Ljxh;

    .line 185
    .line 186
    const/16 v1, 0x10

    .line 187
    .line 188
    invoke-direct {p2, v0, p1, v1, v3}, Ljxh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 189
    .line 190
    .line 191
    iput-object p2, p0, Lnob;->b:Ljava/lang/Runnable;

    .line 192
    .line 193
    const p1, 0x7f0b2a7d

    .line 194
    .line 195
    .line 196
    invoke-virtual {p0, p1}, Lnob;->e(I)V

    .line 197
    .line 198
    .line 199
    invoke-virtual {p0}, Lnob;->a()Lnod;

    .line 200
    .line 201
    .line 202
    move-result-object p0

    .line 203
    iput-object p0, v0, Lkqa;->c:Lnod;

    .line 204
    .line 205
    iget-object p0, v0, Lkqa;->c:Lnod;

    .line 206
    .line 207
    invoke-static {p0}, Lnny;->a(Lnod;)V

    .line 208
    .line 209
    .line 210
    :cond_2
    return-void
.end method

.method public final u(Landroid/view/InputDevice;)Z
    .locals 6

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    invoke-static {p1}, Lnrp;->E(Landroid/view/InputDevice;)Lpwr;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-static {v0}, Lnrp;->F(Lpwr;)Lpws;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    :goto_0
    const/4 v1, 0x0

    .line 14
    if-eqz v0, :cond_3

    .line 15
    .line 16
    iget-object v2, p0, Lkpz;->f:Lskw;

    .line 17
    .line 18
    if-eqz v2, :cond_2

    .line 19
    .line 20
    invoke-static {p1}, Lnrp;->E(Landroid/view/InputDevice;)Lpwr;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    sget-object v2, Lpwr;->v:Lpwr;

    .line 25
    .line 26
    const-string v3, "qwerty"

    .line 27
    .line 28
    const-string v4, "en"

    .line 29
    .line 30
    if-ne p1, v2, :cond_1

    .line 31
    .line 32
    iget-object v2, p0, Lkpz;->f:Lskw;

    .line 33
    .line 34
    iget-object v2, v2, Lskw;->g:Ljava/lang/String;

    .line 35
    .line 36
    invoke-static {v2, v4}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 37
    .line 38
    .line 39
    move-result v2

    .line 40
    if-eqz v2, :cond_1

    .line 41
    .line 42
    iget-object v2, p0, Lkpz;->f:Lskw;

    .line 43
    .line 44
    iget-object v2, v2, Lskw;->j:Ljava/lang/String;

    .line 45
    .line 46
    const-string v5, "IN"

    .line 47
    .line 48
    invoke-static {v2, v5}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 49
    .line 50
    .line 51
    move-result v2

    .line 52
    if-nez v2, :cond_1

    .line 53
    .line 54
    iget-object v2, p0, Lkpz;->g:Ljava/lang/String;

    .line 55
    .line 56
    invoke-static {v2, v3}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 57
    .line 58
    .line 59
    move-result v2

    .line 60
    if-nez v2, :cond_3

    .line 61
    .line 62
    :cond_1
    sget-object v2, Lpwr;->b:Lpwr;

    .line 63
    .line 64
    if-ne p1, v2, :cond_2

    .line 65
    .line 66
    iget-object p1, p0, Lkpz;->f:Lskw;

    .line 67
    .line 68
    iget-object p1, p1, Lskw;->g:Ljava/lang/String;

    .line 69
    .line 70
    invoke-static {p1, v4}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 71
    .line 72
    .line 73
    move-result p1

    .line 74
    if-eqz p1, :cond_2

    .line 75
    .line 76
    iget-object p1, p0, Lkpz;->f:Lskw;

    .line 77
    .line 78
    iget-object p1, p1, Lskw;->j:Ljava/lang/String;

    .line 79
    .line 80
    const-string v2, "US"

    .line 81
    .line 82
    invoke-static {p1, v2}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 83
    .line 84
    .line 85
    move-result p1

    .line 86
    if-eqz p1, :cond_2

    .line 87
    .line 88
    iget-object p1, p0, Lkpz;->g:Ljava/lang/String;

    .line 89
    .line 90
    invoke-static {p1, v3}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 91
    .line 92
    .line 93
    move-result p1

    .line 94
    if-nez p1, :cond_3

    .line 95
    .line 96
    :cond_2
    iget-object p1, v0, Lpws;->b:Ljava/lang/String;

    .line 97
    .line 98
    iget-object v0, v0, Lpws;->a:Lwyx;

    .line 99
    .line 100
    iget-object v2, p0, Lkpz;->f:Lskw;

    .line 101
    .line 102
    iget-object p0, p0, Lkpz;->g:Ljava/lang/String;

    .line 103
    .line 104
    invoke-static {v2, p0, v0, p1}, Lkpz;->v(Lskw;Ljava/lang/String;Lwyx;Ljava/lang/String;)Z

    .line 105
    .line 106
    .line 107
    move-result p0

    .line 108
    if-eqz p0, :cond_3

    .line 109
    .line 110
    const/4 v1, 0x1

    .line 111
    :cond_3
    return v1
.end method
