.class public final Lola;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkl;


# instance fields
.field private final a:Lacxs;


# direct methods
.method public constructor <init>(Lacxs;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lola;->a:Lacxs;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)Lqkk;
    .locals 0

    .line 1
    iget-object p0, p0, Lola;->a:Lacxs;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final getModuleDef(Landroid/content/Context;)Lqkv;
    .locals 3

    .line 1
    const-string p0, "applicationContext"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-class p0, Lokz;

    .line 7
    .line 8
    sget-object p1, Lqku;->a:Lqku;

    .line 9
    .line 10
    new-instance v0, Lqkt;

    .line 11
    .line 12
    const/16 v1, 0x131

    .line 13
    .line 14
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 15
    .line 16
    .line 17
    sget-object p0, Lqkq;->a:Lxhg;

    .line 18
    .line 19
    new-instance p0, Lqkn;

    .line 20
    .line 21
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 22
    .line 23
    .line 24
    const/4 p1, 0x1

    .line 25
    new-array p1, p1, [Lqpc;

    .line 26
    .line 27
    const/4 v1, 0x0

    .line 28
    sget-object v2, Lnfk;->b:Lnfj;

    .line 29
    .line 30
    aput-object v2, p1, v1

    .line 31
    .line 32
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 33
    .line 34
    .line 35
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 36
    .line 37
    new-instance p0, Lqkv;

    .line 38
    .line 39
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 40
    .line 41
    .line 42
    return-object p0
.end method
