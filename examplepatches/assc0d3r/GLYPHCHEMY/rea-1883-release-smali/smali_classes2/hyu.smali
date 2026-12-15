.class public final Lhyu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lhyv;


# static fields
.field public static final a:Lxhg;


# instance fields
.field private final b:Landroid/content/Context;

.field private final c:Ljava/util/concurrent/Executor;

.field private final d:Lluk;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptComplianceStateProtoStore"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhyu;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lluk;Ljava/util/concurrent/Executor;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    iput-object p1, p0, Lhyu;->b:Landroid/content/Context;

    .line 9
    .line 10
    iput-object p2, p0, Lhyu;->d:Lluk;

    .line 11
    .line 12
    iput-object p3, p0, Lhyu;->c:Ljava/util/concurrent/Executor;

    .line 13
    .line 14
    return-void
.end method

.method public static a(Landroid/content/Context;Ljava/util/concurrent/Executor;)Lhyv;
    .locals 4

    .line 1
    new-instance v0, Lhyu;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    const-string v2, "shared/JarvisPromptComplianceState.pb"

    .line 8
    .line 9
    sget-object v3, Loul;->a:Loul;

    .line 10
    .line 11
    invoke-static {v1, v2, v3, p1}, Lnzx;->b(Landroid/content/Context;Ljava/lang/String;Laayi;Ljava/util/concurrent/Executor;)Lluk;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-direct {v0, p0, v1, p1}, Lhyu;-><init>(Landroid/content/Context;Lluk;Ljava/util/concurrent/Executor;)V

    .line 16
    .line 17
    .line 18
    return-object v0
.end method


# virtual methods
.method public final b(I)Lycb;
    .locals 3

    .line 1
    sget-object v0, Lrme;->a:Lomd;

    .line 2
    .line 3
    iget-object v1, p0, Lhyu;->b:Landroid/content/Context;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Lomd;->d(Landroid/content/Context;)Lomh;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Ljava/lang/Boolean;

    .line 14
    .line 15
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-nez v0, :cond_1

    .line 20
    .line 21
    invoke-static {}, Loum;->c()Louy;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    sget-object v1, Louy;->c:Louy;

    .line 26
    .line 27
    if-eq v0, v1, :cond_0

    .line 28
    .line 29
    sget-object v1, Louy;->d:Louy;

    .line 30
    .line 31
    if-eq v0, v1, :cond_0

    .line 32
    .line 33
    sget-object v1, Louy;->e:Louy;

    .line 34
    .line 35
    if-ne v0, v1, :cond_1

    .line 36
    .line 37
    :cond_0
    iget-object v0, p0, Lhyu;->d:Lluk;

    .line 38
    .line 39
    invoke-virtual {v0}, Lluk;->h()Lycb;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    new-instance v1, Lfhw;

    .line 44
    .line 45
    const/4 v2, 0x2

    .line 46
    invoke-direct {v1, p1, v2}, Lfhw;-><init>(II)V

    .line 47
    .line 48
    .line 49
    iget-object p0, p0, Lhyu;->c:Ljava/util/concurrent/Executor;

    .line 50
    .line 51
    invoke-static {v0, v1, p0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    goto :goto_0

    .line 56
    :cond_1
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 57
    .line 58
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    :goto_0
    return-object p0
.end method

.method public final c(I)V
    .locals 2

    .line 1
    new-instance v0, Lfhu;

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    invoke-direct {v0, p1, v1}, Lfhu;-><init>(II)V

    .line 5
    .line 6
    .line 7
    iget-object p1, p0, Lhyu;->d:Lluk;

    .line 8
    .line 9
    invoke-virtual {p1, v0}, Lluk;->i(Lbms;)Lycb;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    new-instance v0, Lhyt;

    .line 14
    .line 15
    const/4 v1, 0x3

    .line 16
    invoke-direct {v0, v1}, Lhyt;-><init>(I)V

    .line 17
    .line 18
    .line 19
    iget-object p0, p0, Lhyu;->c:Ljava/util/concurrent/Executor;

    .line 20
    .line 21
    invoke-static {p1, v0, p0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public final d(I)V
    .locals 2

    .line 1
    new-instance v0, Lfhu;

    .line 2
    .line 3
    const/4 v1, 0x7

    .line 4
    invoke-direct {v0, p1, v1}, Lfhu;-><init>(II)V

    .line 5
    .line 6
    .line 7
    iget-object p1, p0, Lhyu;->d:Lluk;

    .line 8
    .line 9
    invoke-virtual {p1, v0}, Lluk;->i(Lbms;)Lycb;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    new-instance v0, Lhyt;

    .line 14
    .line 15
    const/4 v1, 0x4

    .line 16
    invoke-direct {v0, v1}, Lhyt;-><init>(I)V

    .line 17
    .line 18
    .line 19
    iget-object p0, p0, Lhyu;->c:Ljava/util/concurrent/Executor;

    .line 20
    .line 21
    invoke-static {p1, v0, p0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 22
    .line 23
    .line 24
    return-void
.end method
