.class public final Likq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Likr;


# static fields
.field public static final a:Lxhg;

.field public static final b:Lwsg;


# instance fields
.field public c:Z

.field public d:Lycb;

.field private e:Lotg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/mozc/ime/GenAiEmojiHelper"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Likq;->a:Lxhg;

    .line 8
    .line 9
    sget-object v0, Lwqj;->b:Lwqk;

    .line 10
    .line 11
    invoke-static {v0}, Lwsg;->c(Lwqk;)Lwsg;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {v0}, Lwsg;->a()Lwsg;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    sput-object v0, Likq;->b:Lwsg;

    .line 20
    .line 21
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Likq;->c:Z

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    iput-object v0, p0, Likq;->d:Lycb;

    .line 9
    .line 10
    iput-object v0, p0, Likq;->e:Lotg;

    .line 11
    .line 12
    return-void
.end method

.method public static bridge synthetic d(Likq;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Likq;->d:Lycb;

    .line 3
    .line 4
    return-void
.end method

.method private static e()Z
    .locals 1

    .line 1
    sget-object v0, Lhnl;->m:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    return v0
.end method


# virtual methods
.method public final a(Landroid/content/Context;)Lotg;
    .locals 7

    .line 1
    iget-object v0, p0, Likq;->e:Lotg;

    .line 2
    .line 3
    if-nez v0, :cond_3

    .line 4
    .line 5
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    sget-object v0, Lotn;->b:Lotn;

    .line 10
    .line 11
    invoke-virtual {v0, p1}, Lotn;->e(Landroid/content/Context;)V

    .line 12
    .line 13
    .line 14
    invoke-static {}, Lqht;->b()Lqhw;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    invoke-static {}, Loum;->c()Louy;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    invoke-virtual {v1}, Louy;->ordinal()I

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    const/4 v3, 0x2

    .line 27
    if-eq v2, v3, :cond_2

    .line 28
    .line 29
    const/4 v3, 0x3

    .line 30
    if-eq v2, v3, :cond_1

    .line 31
    .line 32
    const/4 v3, 0x4

    .line 33
    if-eq v2, v3, :cond_0

    .line 34
    .line 35
    sget-object v2, Likq;->a:Lxhg;

    .line 36
    .line 37
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object v2

    .line 41
    check-cast v2, Lxhd;

    .line 42
    .line 43
    const/16 v3, 0x68

    .line 44
    .line 45
    const-string v4, "GenAiEmojiHelper.java"

    .line 46
    .line 47
    const-string v5, "com/google/android/apps/inputmethod/libs/mozc/ime/GenAiEmojiHelper"

    .line 48
    .line 49
    const-string v6, "getHandler"

    .line 50
    .line 51
    invoke-interface {v2, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 52
    .line 53
    .line 54
    move-result-object v2

    .line 55
    check-cast v2, Lxhd;

    .line 56
    .line 57
    invoke-virtual {v1}, Louy;->name()Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object v1

    .line 61
    const-string v3, "Unsupported backend type: %s, fallback to AiCore"

    .line 62
    .line 63
    invoke-interface {v2, v3, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    new-instance v1, Losv;

    .line 67
    .line 68
    invoke-direct {v1, p1, v0}, Losv;-><init>(Landroid/content/Context;Lqhw;)V

    .line 69
    .line 70
    .line 71
    goto :goto_0

    .line 72
    :cond_0
    new-instance v1, Losk;

    .line 73
    .line 74
    invoke-static {p1, v0}, Losz;->h(Landroid/content/Context;Lqhw;)Losz;

    .line 75
    .line 76
    .line 77
    move-result-object v2

    .line 78
    new-instance v3, Losv;

    .line 79
    .line 80
    invoke-direct {v3, p1, v0}, Losv;-><init>(Landroid/content/Context;Lqhw;)V

    .line 81
    .line 82
    .line 83
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 84
    .line 85
    .line 86
    move-result-object p1

    .line 87
    iget-object p1, p1, Lnqa;->c:Lycf;

    .line 88
    .line 89
    invoke-direct {v1, v2, v3, p1, v0}, Losk;-><init>(Lotg;Lotg;Ljava/util/concurrent/Executor;Lqhw;)V

    .line 90
    .line 91
    .line 92
    goto :goto_0

    .line 93
    :cond_1
    invoke-static {p1, v0}, Losz;->h(Landroid/content/Context;Lqhw;)Losz;

    .line 94
    .line 95
    .line 96
    move-result-object p1

    .line 97
    move-object v0, p1

    .line 98
    goto :goto_1

    .line 99
    :cond_2
    new-instance v1, Losv;

    .line 100
    .line 101
    invoke-direct {v1, p1, v0}, Losv;-><init>(Landroid/content/Context;Lqhw;)V

    .line 102
    .line 103
    .line 104
    :goto_0
    move-object v0, v1

    .line 105
    :goto_1
    iput-object v0, p0, Likq;->e:Lotg;

    .line 106
    .line 107
    :cond_3
    return-object v0
.end method

.method public final b(Landroid/content/Context;)V
    .locals 2

    .line 1
    invoke-static {}, Likq;->e()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    const/4 p1, 0x0

    .line 8
    iput-boolean p1, p0, Likq;->c:Z

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    iget-object v0, p0, Likq;->d:Lycb;

    .line 12
    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_2

    .line 20
    .line 21
    :cond_1
    invoke-virtual {p0, p1}, Likq;->a(Landroid/content/Context;)Lotg;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    invoke-interface {v0, p1}, Lotf;->b(Landroid/content/Context;)Lycb;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    iput-object p1, p0, Likq;->d:Lycb;

    .line 30
    .line 31
    new-instance v0, Lfkj;

    .line 32
    .line 33
    const/16 v1, 0x10

    .line 34
    .line 35
    invoke-direct {v0, p0, p1, v1}, Lfkj;-><init>(Likq;Lycb;I)V

    .line 36
    .line 37
    .line 38
    sget-object p0, Lnqi;->a:Lnqi;

    .line 39
    .line 40
    invoke-static {p1, v0, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 41
    .line 42
    .line 43
    :cond_2
    :goto_0
    return-void
.end method

.method public final c(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Ljava/lang/String;)Z
    .locals 1

    .line 1
    invoke-static {}, Likq;->e()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-boolean p0, p0, Likq;->c:Z

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-static {p3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-nez p0, :cond_0

    .line 16
    .line 17
    if-eqz p2, :cond_0

    .line 18
    .line 19
    invoke-static {p2}, Lodi;->L(Landroid/view/inputmethod/EditorInfo;)Z

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    if-eqz p0, :cond_0

    .line 24
    .line 25
    invoke-static {p2}, Lodi;->E(Landroid/view/inputmethod/EditorInfo;)Z

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    if-nez p0, :cond_0

    .line 30
    .line 31
    invoke-static {p2}, Lodi;->Z(Landroid/view/inputmethod/EditorInfo;)Z

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    if-nez p0, :cond_0

    .line 36
    .line 37
    const-string p0, "disallowEmojiKeyboard"

    .line 38
    .line 39
    invoke-static {p1, p0, p2}, Lodi;->w(Landroid/content/Context;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;)Z

    .line 40
    .line 41
    .line 42
    move-result p0

    .line 43
    if-nez p0, :cond_0

    .line 44
    .line 45
    const-string p0, "disallowEmojiBar"

    .line 46
    .line 47
    invoke-static {p1, p0, p2}, Lodi;->w(Landroid/content/Context;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;)Z

    .line 48
    .line 49
    .line 50
    move-result p0

    .line 51
    if-nez p0, :cond_0

    .line 52
    .line 53
    invoke-static {p1, p2}, Lodi;->I(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 54
    .line 55
    .line 56
    move-result p0

    .line 57
    if-nez p0, :cond_0

    .line 58
    .line 59
    invoke-static {p2}, Lodi;->K(Landroid/view/inputmethod/EditorInfo;)Z

    .line 60
    .line 61
    .line 62
    move-result p0

    .line 63
    if-nez p0, :cond_0

    .line 64
    .line 65
    const/4 p0, 0x1

    .line 66
    goto :goto_0

    .line 67
    :cond_0
    const/4 p0, 0x0

    .line 68
    :goto_0
    return p0
.end method

.method public final close()V
    .locals 9

    .line 1
    iget-object v0, p0, Likq;->e:Lotg;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    :try_start_0
    invoke-interface {v0}, Ljava/lang/AutoCloseable;->close()V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 7
    .line 8
    .line 9
    goto :goto_0

    .line 10
    :catch_0
    move-exception v0

    .line 11
    move-object v8, v0

    .line 12
    sget-object v0, Likq;->a:Lxhg;

    .line 13
    .line 14
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    const/16 v6, 0x15d

    .line 19
    .line 20
    const-string v7, "GenAiEmojiHelper.java"

    .line 21
    .line 22
    const-string v3, "Failed to close GenAI handler"

    .line 23
    .line 24
    const-string v4, "com/google/android/apps/inputmethod/libs/mozc/ime/GenAiEmojiHelper"

    .line 25
    .line 26
    const-string v5, "close"

    .line 27
    .line 28
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 29
    .line 30
    .line 31
    :goto_0
    iput-object v1, p0, Likq;->e:Lotg;

    .line 32
    .line 33
    :cond_0
    iget-object v0, p0, Likq;->d:Lycb;

    .line 34
    .line 35
    if-eqz v0, :cond_1

    .line 36
    .line 37
    const/4 v2, 0x0

    .line 38
    invoke-interface {v0, v2}, Lycb;->cancel(Z)Z

    .line 39
    .line 40
    .line 41
    iput-object v1, p0, Likq;->d:Lycb;

    .line 42
    .line 43
    :cond_1
    return-void
.end method
