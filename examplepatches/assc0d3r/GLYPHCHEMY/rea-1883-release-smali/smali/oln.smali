.class public final Loln;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkl;


# instance fields
.field private final a:Loll;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 7
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>(Loll;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Loln;->a:Loll;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)Lqkk;
    .locals 0

    .line 1
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const-class p1, Lolm;

    .line 6
    .line 7
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lolm;

    .line 12
    .line 13
    invoke-interface {p0}, Lolm;->ac()Loll;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final getModuleDef(Landroid/content/Context;)Lqkv;
    .locals 3

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string p0, "applicationContext"

    .line 4
    .line 5
    invoke-static {p0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    const-class p0, Loll;

    .line 9
    .line 10
    sget-object v0, Lqku;->c:Lqku;

    .line 11
    .line 12
    new-instance v1, Lqkt;

    .line 13
    .line 14
    const/16 v2, 0x4c

    .line 15
    .line 16
    invoke-direct {v1, v2, p0, p0, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 17
    .line 18
    .line 19
    sget-object p0, Lqkq;->a:Lxhg;

    .line 20
    .line 21
    new-instance p0, Lqkn;

    .line 22
    .line 23
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 24
    .line 25
    .line 26
    const v0, 0x7f140976

    .line 27
    .line 28
    .line 29
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    invoke-virtual {p0, p1}, Lqkn;->f(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 37
    .line 38
    new-instance p0, Lqkv;

    .line 39
    .line 40
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 41
    .line 42
    .line 43
    return-object p0
.end method
