.class public final Lghw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkl;


# static fields
.field public static final a:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "enable_emoji_mistap"

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Lghw;->a:Lomh;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)Lqkk;
    .locals 2

    .line 1
    new-instance p0, Lghv;

    .line 2
    .line 3
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    const-class v1, Lsgi;

    .line 12
    .line 13
    invoke-static {p1, v1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    check-cast p1, Lsgi;

    .line 18
    .line 19
    invoke-interface {p1}, Lsgi;->bh()Lsgf;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    invoke-direct {p0, v0, p1}, Lghv;-><init>(Lqhw;Lsgf;)V

    .line 24
    .line 25
    .line 26
    return-object p0
.end method

.method public final getModuleDef(Landroid/content/Context;)Lqkv;
    .locals 5

    .line 1
    const-class p0, Lghx;

    .line 2
    .line 3
    const-class v0, Lghv;

    .line 4
    .line 5
    sget-object v1, Lqku;->b:Lqku;

    .line 6
    .line 7
    new-instance v2, Lqkt;

    .line 8
    .line 9
    const/16 v3, 0x3b

    .line 10
    .line 11
    invoke-direct {v2, v3, p0, v0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 12
    .line 13
    .line 14
    sget-object p0, Lqkq;->a:Lxhg;

    .line 15
    .line 16
    new-instance p0, Lqkn;

    .line 17
    .line 18
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 19
    .line 20
    .line 21
    sget-object v0, Lghw;->a:Lomh;

    .line 22
    .line 23
    invoke-virtual {p0, v0}, Lqkn;->k(Lomh;)V

    .line 24
    .line 25
    .line 26
    const/4 v0, 0x2

    .line 27
    new-array v0, v0, [Lqpc;

    .line 28
    .line 29
    sget-object v1, Lpmd;->b:Lqpc;

    .line 30
    .line 31
    const/4 v3, 0x0

    .line 32
    aput-object v1, v0, v3

    .line 33
    .line 34
    sget-object v1, Lmvj;->a:Lqpc;

    .line 35
    .line 36
    const/4 v4, 0x1

    .line 37
    aput-object v1, v0, v4

    .line 38
    .line 39
    invoke-virtual {p0, v0}, Lqkn;->h([Lqpc;)V

    .line 40
    .line 41
    .line 42
    new-array v0, v4, [Ljava/lang/Class;

    .line 43
    .line 44
    const-class v1, Lsjz;

    .line 45
    .line 46
    aput-object v1, v0, v3

    .line 47
    .line 48
    invoke-virtual {p0, v0}, Lqkn;->g([Ljava/lang/Class;)V

    .line 49
    .line 50
    .line 51
    sget-object v0, Loam;->a:Loam;

    .line 52
    .line 53
    invoke-virtual {p0, v0}, Lqkn;->a(Loam;)V

    .line 54
    .line 55
    .line 56
    sget-object v0, Loam;->f:Loam;

    .line 57
    .line 58
    invoke-virtual {p0, v0}, Lqkn;->a(Loam;)V

    .line 59
    .line 60
    .line 61
    const v0, 0x7f140a7f

    .line 62
    .line 63
    .line 64
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object p1

    .line 68
    invoke-virtual {p0, p1}, Lqkn;->f(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    iput-object p0, v2, Lqkt;->f:Lqkn;

    .line 72
    .line 73
    new-instance p0, Lqkv;

    .line 74
    .line 75
    invoke-direct {p0, v2}, Lqkv;-><init>(Lqkt;)V

    .line 76
    .line 77
    .line 78
    return-object p0
.end method
