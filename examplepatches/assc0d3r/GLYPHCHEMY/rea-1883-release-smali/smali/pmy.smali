.class public Lpmy;
.super Landroid/app/Application;
.source "PG"


# static fields
.field public static final f:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/intent/IntentSafeguardApplication"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lpmy;->f:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Landroid/app/Application;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method protected attachBaseContext(Landroid/content/Context;)V
    .locals 1

    .line 1
    new-instance v0, Lpmz;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Landroid/content/ContextWrapper;-><init>(Landroid/content/Context;)V

    .line 4
    .line 5
    .line 6
    invoke-super {p0, v0}, Landroid/app/Application;->attachBaseContext(Landroid/content/Context;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public c()Lcvf;
    .locals 5

    .line 1
    sget-object v0, Lpmy;->f:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x22

    .line 10
    .line 11
    const-string v2, "IntentSafeguardApplication.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/intent/IntentSafeguardApplication"

    .line 14
    .line 15
    const-string v4, "getWorkManagerConfiguration"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "Customized configuration for WorkManager"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    new-instance v0, Lcve;

    .line 29
    .line 30
    invoke-direct {v0}, Lcve;-><init>()V

    .line 31
    .line 32
    .line 33
    invoke-virtual {v0}, Lcve;->d()V

    .line 34
    .line 35
    .line 36
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    iget-object v1, v1, Lnqa;->c:Lycf;

    .line 41
    .line 42
    iput-object v1, v0, Lcve;->a:Ljava/util/concurrent/Executor;

    .line 43
    .line 44
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    iget-object v1, v1, Lnqa;->c:Lycf;

    .line 49
    .line 50
    iput-object v1, v0, Lcve;->d:Ljava/util/concurrent/Executor;

    .line 51
    .line 52
    new-instance v1, Lpmx;

    .line 53
    .line 54
    const/4 v2, 0x0

    .line 55
    invoke-direct {v1, v2}, Lpmx;-><init>(I)V

    .line 56
    .line 57
    .line 58
    iput-object v1, v0, Lcve;->e:Lbmr;

    .line 59
    .line 60
    new-instance v1, Lpmx;

    .line 61
    .line 62
    invoke-direct {v1, v2}, Lpmx;-><init>(I)V

    .line 63
    .line 64
    .line 65
    iput-object v1, v0, Lcve;->f:Lbmr;

    .line 66
    .line 67
    invoke-virtual {p0}, Lpmy;->getPackageName()Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    invoke-virtual {v0, p0}, Lcve;->b(Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v0}, Lcve;->c()V

    .line 75
    .line 76
    .line 77
    new-instance p0, Lcvf;

    .line 78
    .line 79
    invoke-direct {p0, v0}, Lcvf;-><init>(Lcve;)V

    .line 80
    .line 81
    .line 82
    return-object p0
.end method

.method public final getBaseContext()Landroid/content/Context;
    .locals 0

    .line 1
    invoke-super {p0}, Landroid/app/Application;->getBaseContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    check-cast p0, Landroid/content/ContextWrapper;

    .line 6
    .line 7
    invoke-virtual {p0}, Landroid/content/ContextWrapper;->getBaseContext()Landroid/content/Context;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method
