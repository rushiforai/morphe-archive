.class final Ljxo;
.super Lmvt;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lpjq;

.field public final c:Lqhw;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/sharing/SharingAccessPointProviderModuleProvider$AccessPointProviderModule"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljxo;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lqhw;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lmvt;-><init>()V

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
    iput-object v0, p0, Ljxo;->b:Lpjq;

    .line 10
    .line 11
    iput-object p1, p0, Ljxo;->c:Lqhw;

    .line 12
    .line 13
    return-void
.end method

.method private static d(Ljava/lang/String;)Lmuy;
    .locals 1

    .line 1
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0, p0}, Lmuy;->l(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const p0, 0x7f08052b

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0, p0}, Lmuy;->i(I)V

    .line 12
    .line 13
    .line 14
    const p0, 0x7f140678

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0, p0}, Lmuy;->j(I)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v0, p0}, Lmuy;->h(I)V

    .line 21
    .line 22
    .line 23
    return-object v0
.end method


# virtual methods
.method protected final a(Landroid/content/Context;)Lmvh;
    .locals 6

    .line 1
    const v0, 0x7f1404b2

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    invoke-static {p1}, Ljxo;->d(Ljava/lang/String;)Lmuy;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    new-instance v1, Ljxn;

    .line 13
    .line 14
    invoke-direct {v1, p0}, Ljxn;-><init>(Ljxo;)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0, v1}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v0}, Lmuy;->a()Lmvd;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    invoke-static {p1}, Ljxo;->d(Ljava/lang/String;)Lmuy;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    const-string v1, "disabled"

    .line 29
    .line 30
    sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 31
    .line 32
    invoke-virtual {v0, v1, v2}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    const v1, 0x7f140ce3

    .line 36
    .line 37
    .line 38
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    const/16 v3, -0x275b

    .line 43
    .line 44
    invoke-virtual {v0, v3, v2}, Lmuy;->p(ILjava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {v0, v1}, Lmuy;->g(I)V

    .line 48
    .line 49
    .line 50
    invoke-virtual {v0}, Lmuy;->a()Lmvd;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    invoke-static {p1}, Ljxo;->d(Ljava/lang/String;)Lmuy;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    const v2, 0x7f140678

    .line 59
    .line 60
    .line 61
    invoke-virtual {v1, v2}, Lmuy;->k(I)V

    .line 62
    .line 63
    .line 64
    invoke-virtual {v1}, Lmuy;->a()Lmvd;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    new-instance v2, Lmvh;

    .line 69
    .line 70
    const/4 v3, 0x0

    .line 71
    filled-new-array {v3}, [I

    .line 72
    .line 73
    .line 74
    move-result-object v3

    .line 75
    new-instance v4, Llhc;

    .line 76
    .line 77
    const/4 v5, 0x0

    .line 78
    invoke-direct {v4, v5}, Llhc;-><init>([B)V

    .line 79
    .line 80
    .line 81
    const/4 v5, 0x2

    .line 82
    invoke-virtual {v4, v5, p0}, Llhc;->i(ILmvd;)V

    .line 83
    .line 84
    .line 85
    const/4 p0, 0x4

    .line 86
    invoke-virtual {v4, p0, v0}, Llhc;->i(ILmvd;)V

    .line 87
    .line 88
    .line 89
    const/4 p0, 0x6

    .line 90
    invoke-virtual {v4, p0, v1}, Llhc;->i(ILmvd;)V

    .line 91
    .line 92
    .line 93
    invoke-direct {v2, v3, p1, v4}, Lmvh;-><init>([ILjava/lang/String;Llhc;)V

    .line 94
    .line 95
    .line 96
    return-object v2
.end method

.method protected final c()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method protected final l(Landroid/content/Context;)Z
    .locals 0

    .line 1
    sget-object p0, Ljxp;->b:Lomh;

    .line 2
    .line 3
    invoke-static {p0}, Ljxo;->w(Lomh;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method
