.class public final Ltdz;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;

.field public final b:Ljava/lang/Object;

.field public final c:Ljava/lang/Object;

.field public final d:Ljava/lang/Object;

.field public final e:Ljava/lang/Object;

.field public final f:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lqhw;Lreb;)V
    .locals 1

    .line 92
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Lpjr;

    invoke-direct {v0}, Lpjq;-><init>()V

    iput-object v0, p0, Ltdz;->d:Ljava/lang/Object;

    iput-object p1, p0, Ltdz;->b:Ljava/lang/Object;

    iput-object p2, p0, Ltdz;->f:Ljava/lang/Object;

    iput-object p3, p0, Ltdz;->c:Ljava/lang/Object;

    new-instance p1, Lred;

    .line 93
    invoke-direct {p1, p0}, Lred;-><init>(Ltdz;)V

    iput-object p1, p0, Ltdz;->a:Ljava/lang/Object;

    new-instance p1, Lree;

    .line 94
    invoke-direct {p1, p0}, Lree;-><init>(Ltdz;)V

    iput-object p1, p0, Ltdz;->e:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/util/concurrent/ScheduledExecutorService;Limy;Landroid/app/Application;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lpvb;

    .line 5
    .line 6
    const/16 v1, 0xa

    .line 7
    .line 8
    invoke-direct {v0, p0, v1}, Lpvb;-><init>(Ljava/lang/Object;I)V

    .line 9
    .line 10
    .line 11
    invoke-static {v0}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iput-object v0, p0, Ltdz;->c:Ljava/lang/Object;

    .line 16
    .line 17
    new-instance v0, Lpvb;

    .line 18
    .line 19
    const/16 v1, 0xb

    .line 20
    .line 21
    invoke-direct {v0, p0, v1}, Lpvb;-><init>(Ljava/lang/Object;I)V

    .line 22
    .line 23
    .line 24
    invoke-static {v0}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    iput-object v0, p0, Ltdz;->d:Ljava/lang/Object;

    .line 29
    .line 30
    new-instance v0, Lpvb;

    .line 31
    .line 32
    const/16 v1, 0xc

    .line 33
    .line 34
    invoke-direct {v0, p0, v1}, Lpvb;-><init>(Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    invoke-static {v0}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    iput-object v0, p0, Ltdz;->e:Ljava/lang/Object;

    .line 42
    .line 43
    new-instance v0, Lpvb;

    .line 44
    .line 45
    const/16 v1, 0xd

    .line 46
    .line 47
    invoke-direct {v0, p0, v1}, Lpvb;-><init>(Ljava/lang/Object;I)V

    .line 48
    .line 49
    .line 50
    invoke-static {v0}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    iput-object v0, p0, Ltdz;->f:Ljava/lang/Object;

    .line 55
    .line 56
    invoke-static {}, Lvqe;->b()Lvqe;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    iput-object v0, p0, Ltdz;->a:Ljava/lang/Object;

    .line 61
    .line 62
    move-object v1, v0

    .line 63
    check-cast v1, Lvqe;

    .line 64
    .line 65
    iget-object v1, v0, Lvqe;->c:Lvqd;

    .line 66
    .line 67
    if-nez v1, :cond_0

    .line 68
    .line 69
    new-instance v1, Lvqg;

    .line 70
    .line 71
    move-object v2, v0

    .line 72
    check-cast v2, Lvqe;

    .line 73
    .line 74
    invoke-direct {v1, p2, p1, v0}, Lvqg;-><init>(Limy;Ljava/util/concurrent/ScheduledExecutorService;Lvqe;)V

    .line 75
    .line 76
    .line 77
    invoke-virtual {p3, v1}, Landroid/app/Application;->registerActivityLifecycleCallbacks(Landroid/app/Application$ActivityLifecycleCallbacks;)V

    .line 78
    .line 79
    .line 80
    iput-object v1, v0, Lvqe;->c:Lvqd;

    .line 81
    .line 82
    iput-object v1, p0, Ltdz;->b:Ljava/lang/Object;

    .line 83
    .line 84
    goto :goto_0

    .line 85
    :cond_0
    iput-object v1, p0, Ltdz;->b:Ljava/lang/Object;

    .line 86
    .line 87
    check-cast v1, Lvqg;

    .line 88
    .line 89
    iput-object p2, v1, Lvqg;->g:Limy;

    .line 90
    .line 91
    :goto_0
    return-void
.end method

.method public constructor <init>(Lscn;Lj$/util/Optional;Lwsj;Lppj;Lotv;Landroid/view/inputmethod/EditorInfo;)V
    .locals 0

    .line 95
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ltdz;->d:Ljava/lang/Object;

    iput-object p2, p0, Ltdz;->c:Ljava/lang/Object;

    iput-object p3, p0, Ltdz;->f:Ljava/lang/Object;

    iput-object p4, p0, Ltdz;->e:Ljava/lang/Object;

    iput-object p5, p0, Ltdz;->a:Ljava/lang/Object;

    iput-object p6, p0, Ltdz;->b:Ljava/lang/Object;

    return-void
.end method

.method public static a(Landroid/app/Dialog;)V
    .locals 1

    .line 1
    const/4 v0, -0x1

    .line 2
    invoke-static {p0, v0}, Ltdz;->c(Landroid/app/Dialog;I)V

    .line 3
    .line 4
    .line 5
    const/4 v0, -0x2

    .line 6
    invoke-static {p0, v0}, Ltdz;->c(Landroid/app/Dialog;I)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method private static c(Landroid/app/Dialog;I)V
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lppj;->u(Landroid/app/Dialog;I)Landroid/widget/Button;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    const/4 p1, 0x0

    .line 8
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setAllCaps(Z)V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method


# virtual methods
.method public final b()V
    .locals 6

    .line 1
    sget-object v0, Lrec;->a:Lrec;

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    const/4 v2, 0x2

    .line 9
    new-array v2, v2, [Ljava/lang/Object;

    .line 10
    .line 11
    const/4 v3, 0x0

    .line 12
    aput-object v1, v2, v3

    .line 13
    .line 14
    iget-object v1, p0, Ltdz;->c:Ljava/lang/Object;

    .line 15
    .line 16
    const/4 v3, 0x1

    .line 17
    aput-object v1, v2, v3

    .line 18
    .line 19
    iget-object v1, p0, Ltdz;->f:Ljava/lang/Object;

    .line 20
    .line 21
    invoke-interface {v1, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    iget-object v0, p0, Ltdz;->b:Ljava/lang/Object;

    .line 25
    .line 26
    move-object v1, v0

    .line 27
    check-cast v1, Landroid/content/Context;

    .line 28
    .line 29
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    const v2, 0x7f14042b

    .line 34
    .line 35
    .line 36
    invoke-virtual {v1, v2}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object v2

    .line 40
    invoke-static {v2}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    new-instance v3, Landroid/content/Intent;

    .line 45
    .line 46
    const-string v4, "android.intent.action.VIEW"

    .line 47
    .line 48
    invoke-direct {v3, v4, v2}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    .line 49
    .line 50
    .line 51
    iget-object v2, p0, Ltdz;->d:Ljava/lang/Object;

    .line 52
    .line 53
    check-cast v2, Lpjq;

    .line 54
    .line 55
    invoke-virtual {v2}, Lpjq;->b()Landroid/os/IBinder;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    if-nez v2, :cond_0

    .line 60
    .line 61
    const/high16 v2, 0x80000

    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_0
    const/high16 v2, 0x10000000

    .line 65
    .line 66
    :goto_0
    const/high16 v5, 0x48000000    # 131072.0f

    .line 67
    .line 68
    or-int/2addr v2, v5

    .line 69
    invoke-virtual {v3, v2}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 70
    .line 71
    .line 72
    const-string v5, "com.android.vending"

    .line 73
    .line 74
    invoke-virtual {v3, v5}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;

    .line 75
    .line 76
    .line 77
    :try_start_0
    check-cast v0, Landroid/content/Context;

    .line 78
    .line 79
    invoke-virtual {v0, v3}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Landroid/content/ActivityNotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 80
    .line 81
    .line 82
    goto :goto_1

    .line 83
    :catch_0
    new-instance v0, Landroid/content/Intent;

    .line 84
    .line 85
    const v3, 0x7f14042c

    .line 86
    .line 87
    .line 88
    invoke-virtual {v1, v3}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 89
    .line 90
    .line 91
    move-result-object v1

    .line 92
    invoke-static {v1}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 93
    .line 94
    .line 95
    move-result-object v1

    .line 96
    invoke-direct {v0, v4, v1}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {v0, v2}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 100
    .line 101
    .line 102
    iget-object p0, p0, Ltdz;->b:Ljava/lang/Object;

    .line 103
    .line 104
    check-cast p0, Landroid/content/Context;

    .line 105
    .line 106
    invoke-virtual {p0, v0}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V

    .line 107
    .line 108
    .line 109
    :goto_1
    return-void
.end method
