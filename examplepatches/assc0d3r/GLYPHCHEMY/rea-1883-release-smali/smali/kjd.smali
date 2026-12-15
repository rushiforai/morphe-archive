.class public final Lkjd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkl;


# static fields
.field private static final a:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "enable_rambler_training_cache_logging"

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
    sput-object v0, Lkjd;->a:Lomh;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)Lqkk;
    .locals 0

    .line 1
    new-instance p0, Lkjc;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-object p0
.end method

.method public final getModuleDef(Landroid/content/Context;)Lqkv;
    .locals 4

    .line 1
    const-class p0, Lkjc;

    .line 2
    .line 3
    sget-object p1, Lqku;->a:Lqku;

    .line 4
    .line 5
    new-instance v0, Lqkt;

    .line 6
    .line 7
    const/16 v1, 0x194

    .line 8
    .line 9
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 10
    .line 11
    .line 12
    sget-object p0, Lqkq;->a:Lxhg;

    .line 13
    .line 14
    new-instance p0, Lqkn;

    .line 15
    .line 16
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 17
    .line 18
    .line 19
    const/4 p1, 0x1

    .line 20
    new-array v1, p1, [Lqpc;

    .line 21
    .line 22
    sget-object v2, Lpmd;->b:Lqpc;

    .line 23
    .line 24
    const/4 v3, 0x0

    .line 25
    aput-object v2, v1, v3

    .line 26
    .line 27
    invoke-virtual {p0, v1}, Lqkn;->h([Lqpc;)V

    .line 28
    .line 29
    .line 30
    sget-object v1, Lkjd;->a:Lomh;

    .line 31
    .line 32
    invoke-virtual {p0, v1}, Lqkn;->k(Lomh;)V

    .line 33
    .line 34
    .line 35
    new-array p1, p1, [Ljava/lang/Class;

    .line 36
    .line 37
    const-class v1, Lsbz;

    .line 38
    .line 39
    aput-object v1, p1, v3

    .line 40
    .line 41
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 42
    .line 43
    .line 44
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 45
    .line 46
    new-instance p0, Lqkv;

    .line 47
    .line 48
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 49
    .line 50
    .line 51
    return-object p0
.end method
