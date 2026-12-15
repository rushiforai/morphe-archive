.class public final Lpkt;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final b:Lxhg;


# instance fields
.field public a:Ljava/lang/Object;

.field private c:Lqkr;

.field private d:Lqkx;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/inputservice/impl/ModuleInterfaceHelper"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lpkt;->b:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final a(Landroid/content/Context;Ljava/lang/Class;)V
    .locals 4

    .line 1
    new-instance v0, Liqn;

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Liqn;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    new-instance v1, Lqkr;

    .line 9
    .line 10
    invoke-direct {v1, p2, v0}, Lqkr;-><init>(Ljava/lang/Class;Ljava/util/function/BiConsumer;)V

    .line 11
    .line 12
    .line 13
    iput-object v1, p0, Lpkt;->c:Lqkr;

    .line 14
    .line 15
    sget-object v0, Lnqi;->a:Lnqi;

    .line 16
    .line 17
    invoke-virtual {v1, v0}, Lqkr;->d(Ljava/util/concurrent/Executor;)V

    .line 18
    .line 19
    .line 20
    new-instance v1, Liqn;

    .line 21
    .line 22
    const/16 v2, 0x9

    .line 23
    .line 24
    invoke-direct {v1, p0, v2}, Liqn;-><init>(Ljava/lang/Object;I)V

    .line 25
    .line 26
    .line 27
    new-instance v2, Lqkx;

    .line 28
    .line 29
    new-instance v3, Lqkw;

    .line 30
    .line 31
    invoke-direct {v3, v1}, Lqkw;-><init>(Ljava/util/function/BiConsumer;)V

    .line 32
    .line 33
    .line 34
    invoke-direct {v2, p2, v3}, Lqkx;-><init>(Ljava/lang/Class;Lqkw;)V

    .line 35
    .line 36
    .line 37
    iput-object v2, p0, Lpkt;->d:Lqkx;

    .line 38
    .line 39
    invoke-virtual {v2, v0}, Lqkx;->d(Ljava/util/concurrent/Executor;)V

    .line 40
    .line 41
    .line 42
    invoke-static {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    new-instance v0, Liqn;

    .line 47
    .line 48
    const/16 v1, 0xa

    .line 49
    .line 50
    invoke-direct {v0, p0, v1}, Liqn;-><init>(Ljava/lang/Object;I)V

    .line 51
    .line 52
    .line 53
    invoke-virtual {p1, p2, v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->e(Ljava/lang/Class;Ljava/util/function/BiConsumer;)Lxaf;

    .line 54
    .line 55
    .line 56
    return-void
.end method

.method final b()V
    .locals 2

    .line 1
    iget-object v0, p0, Lpkt;->c:Lqkr;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0}, Lqkr;->c()V

    .line 7
    .line 8
    .line 9
    iput-object v1, p0, Lpkt;->c:Lqkr;

    .line 10
    .line 11
    :cond_0
    iget-object v0, p0, Lpkt;->d:Lqkx;

    .line 12
    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    invoke-virtual {v0}, Lqkx;->c()V

    .line 16
    .line 17
    .line 18
    iput-object v1, p0, Lpkt;->d:Lqkx;

    .line 19
    .line 20
    :cond_1
    iput-object v1, p0, Lpkt;->a:Ljava/lang/Object;

    .line 21
    .line 22
    return-void
.end method

.method public final c(Ljava/lang/Object;)V
    .locals 5

    .line 1
    iget-object v0, p0, Lpkt;->a:Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    if-eq v0, p1, :cond_0

    .line 8
    .line 9
    sget-object v0, Lpkt;->b:Lxhg;

    .line 10
    .line 11
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lxhd;

    .line 16
    .line 17
    const/16 v1, 0x29

    .line 18
    .line 19
    const-string v2, "ModuleInterfaceHelper.java"

    .line 20
    .line 21
    const-string v3, "com/google/android/libraries/inputmethod/inputservice/impl/ModuleInterfaceHelper"

    .line 22
    .line 23
    const-string v4, "setModuleInterface"

    .line 24
    .line 25
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    check-cast v0, Lxhd;

    .line 30
    .line 31
    iget-object v1, p0, Lpkt;->a:Ljava/lang/Object;

    .line 32
    .line 33
    const-string v2, "Sets a different module interface %s to override previous one %s is not allowed"

    .line 34
    .line 35
    invoke-interface {v0, v2, p1, v1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    :cond_0
    iput-object p1, p0, Lpkt;->a:Ljava/lang/Object;

    .line 39
    .line 40
    return-void
.end method
