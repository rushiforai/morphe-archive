.class public final Lkof;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lsmm;


# static fields
.field private static final a:Lwze;


# instance fields
.field private final b:Landroid/content/Context;

.field private final c:Lkny;

.field private final d:Z

.field private e:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    const-string v4, "ZZ"

    .line 2
    .line 3
    const-string v5, "EN"

    .line 4
    .line 5
    const-string v0, "ZH"

    .line 6
    .line 7
    const-string v1, "\u4e2d"

    .line 8
    .line 9
    const-string v2, "JA"

    .line 10
    .line 11
    const-string v3, "\u65e5"

    .line 12
    .line 13
    invoke-static/range {v0 .. v5}, Lwze;->m(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Lkof;->a:Lwze;

    .line 18
    .line 19
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lkny;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkof;->b:Landroid/content/Context;

    .line 5
    .line 6
    iput-boolean p3, p0, Lkof;->d:Z

    .line 7
    .line 8
    iput-object p2, p0, Lkof;->c:Lkny;

    .line 9
    .line 10
    return-void
.end method

.method private static a(Lskw;)Ljava/lang/String;
    .locals 1

    .line 1
    iget-object p0, p0, Lskw;->g:Ljava/lang/String;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-static {p0}, Lskw;->r(Ljava/lang/String;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object v0, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Ljava/lang/String;->toUpperCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    sget-object v0, Lkof;->a:Lwze;

    .line 16
    .line 17
    invoke-virtual {v0, p0, p0}, Lwze;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    check-cast p0, Ljava/lang/String;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    const/4 p0, 0x0

    .line 25
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final l()V
    .locals 1

    .line 1
    iget-object p0, p0, Lkof;->c:Lkny;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-virtual {p0, v0, v0}, Lkny;->c(ZZ)V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0}, Lkny;->j()V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final m(Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lkof;->c:Lkny;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lkny;->a(Lqgi;)Lkno;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    check-cast p2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 10
    .line 11
    invoke-interface {p0, p2}, Lkno;->h(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final o(Lsna;)V
    .locals 0

    .line 1
    invoke-virtual {p1}, Lsna;->a()Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lkof;->c:Lkny;

    .line 8
    .line 9
    const/4 p1, 0x0

    .line 10
    invoke-virtual {p0, p1, p1}, Lkny;->c(ZZ)V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method public final p()V
    .locals 1

    .line 1
    iget-object p0, p0, Lkof;->c:Lkny;

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    invoke-virtual {p0, v0}, Lkny;->p(I)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final q()V
    .locals 1

    .line 1
    iget-object p0, p0, Lkof;->c:Lkny;

    .line 2
    .line 3
    const/4 v0, 0x2

    .line 4
    invoke-virtual {p0, v0}, Lkny;->p(I)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final r()V
    .locals 2

    .line 1
    iget-object v0, p0, Lkof;->b:Landroid/content/Context;

    .line 2
    .line 3
    iget-object p0, p0, Lkof;->c:Lkny;

    .line 4
    .line 5
    const v1, 0x7f1416b5

    .line 6
    .line 7
    .line 8
    invoke-virtual {v0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-virtual {p0, v0}, Lkny;->n(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final s()V
    .locals 3

    .line 1
    iget-object v0, p0, Lkof;->b:Landroid/content/Context;

    .line 2
    .line 3
    iget-object v1, p0, Lkof;->c:Lkny;

    .line 4
    .line 5
    const v2, 0x7f1416b4

    .line 6
    .line 7
    .line 8
    invoke-virtual {v0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-virtual {v1, v0}, Lkny;->n(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    iget-boolean v0, p0, Lkof;->d:Z

    .line 16
    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    iget-object p0, p0, Lkof;->e:Ljava/lang/String;

    .line 20
    .line 21
    if-eqz p0, :cond_0

    .line 22
    .line 23
    const/4 v0, 0x1

    .line 24
    invoke-virtual {v1, v0, p0, v0}, Lkny;->g(ZLjava/lang/String;Z)V

    .line 25
    .line 26
    .line 27
    :cond_0
    return-void
.end method

.method public final w(Z)V
    .locals 5

    .line 1
    iget-object v0, p0, Lkof;->c:Lkny;

    .line 2
    .line 3
    invoke-virtual {v0}, Lkny;->f()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lkof;->b:Landroid/content/Context;

    .line 7
    .line 8
    const/4 v2, 0x2

    .line 9
    const/4 v3, 0x0

    .line 10
    const/4 v4, 0x0

    .line 11
    invoke-virtual {v0, v1, v2, v3, v4}, Lkny;->q(Landroid/content/Context;IZLjava/lang/Runnable;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v0, v4, v4, p1}, Lkny;->d(Ljava/lang/Runnable;Ljava/lang/Runnable;Z)V

    .line 15
    .line 16
    .line 17
    const p1, 0x7f1416b3

    .line 18
    .line 19
    .line 20
    invoke-virtual {v1, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    sget-object v1, Lpvy;->c:Lpvy;

    .line 25
    .line 26
    const/4 v3, 0x1

    .line 27
    invoke-virtual {v0, p1, v1, v3}, Lkny;->h(Ljava/lang/String;Lpvy;Z)V

    .line 28
    .line 29
    .line 30
    invoke-static {}, Lphn;->a()Lwyx;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    invoke-virtual {p1}, Lwyx;->size()I

    .line 35
    .line 36
    .line 37
    move-result p1

    .line 38
    if-lt p1, v2, :cond_0

    .line 39
    .line 40
    invoke-static {}, Laakf;->l()Lpho;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    if-eqz p1, :cond_0

    .line 45
    .line 46
    invoke-interface {p1}, Lpho;->i()Lskw;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    invoke-static {p1}, Lkof;->a(Lskw;)Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    if-eqz p1, :cond_0

    .line 55
    .line 56
    iput-object p1, p0, Lkof;->e:Ljava/lang/String;

    .line 57
    .line 58
    iget-boolean p0, p0, Lkof;->d:Z

    .line 59
    .line 60
    invoke-virtual {v0, p0, p1, p0}, Lkny;->g(ZLjava/lang/String;Z)V

    .line 61
    .line 62
    .line 63
    :cond_0
    return-void
.end method

.method public final x(Lqgi;Landroid/view/View;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lkof;->c:Lkny;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lkny;->a(Lqgi;)Lkno;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    const-class v0, Lphf;

    .line 12
    .line 13
    invoke-virtual {p1, v0}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    check-cast p1, Lphf;

    .line 18
    .line 19
    const/4 v0, 0x0

    .line 20
    if-eqz p1, :cond_0

    .line 21
    .line 22
    iget-object p1, p1, Lphf;->a:Lpho;

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    move-object p1, v0

    .line 26
    :goto_0
    if-eqz p1, :cond_1

    .line 27
    .line 28
    invoke-interface {p1}, Lpho;->a()Landroid/content/Context;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    :cond_1
    if-eqz p0, :cond_2

    .line 33
    .line 34
    if-eqz v0, :cond_2

    .line 35
    .line 36
    check-cast p2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 37
    .line 38
    const/4 p1, 0x0

    .line 39
    invoke-interface {p0, v0, p2, p1}, Lkno;->i(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Z)V

    .line 40
    .line 41
    .line 42
    :cond_2
    return-void
.end method

.method public final y(Ljava/lang/String;)V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lkof;->d:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    invoke-static {p1}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    invoke-static {p1}, Lkof;->a(Lskw;)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    if-eqz p1, :cond_0

    .line 20
    .line 21
    iput-object p1, p0, Lkof;->e:Ljava/lang/String;

    .line 22
    .line 23
    iget-object p0, p0, Lkof;->c:Lkny;

    .line 24
    .line 25
    const/4 v0, 0x1

    .line 26
    const/4 v1, 0x0

    .line 27
    invoke-virtual {p0, v0, p1, v1}, Lkny;->g(ZLjava/lang/String;Z)V

    .line 28
    .line 29
    .line 30
    :cond_0
    return-void
.end method

.method public final z(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Lkof;->c:Lkny;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lkny;->m(I)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
