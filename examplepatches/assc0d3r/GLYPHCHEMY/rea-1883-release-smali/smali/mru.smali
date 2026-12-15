.class public final Lmru;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkl;


# static fields
.field public static final a:Lqge;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    sget-object v0, Lqge;->a:Lxhg;

    .line 2
    .line 3
    const-string v0, "accessory_candidates_consumer"

    .line 4
    .line 5
    invoke-static {v0}, Lqev;->p(Ljava/lang/String;)Lqge;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Lmru;->a:Lqge;

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)Lqkk;
    .locals 0

    .line 1
    new-instance p0, Lmrt;

    .line 2
    .line 3
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-direct {p0, p1}, Lmrt;-><init>(Landroid/content/Context;)V

    .line 8
    .line 9
    .line 10
    return-object p0
.end method

.method public final getModuleDef(Landroid/content/Context;)Lqkv;
    .locals 3

    .line 1
    const-class p0, Lmrt;

    .line 2
    .line 3
    sget-object p1, Lqku;->b:Lqku;

    .line 4
    .line 5
    new-instance v0, Lqkt;

    .line 6
    .line 7
    const/4 v1, 0x4

    .line 8
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 9
    .line 10
    .line 11
    sget-object p0, Lqkq;->a:Lxhg;

    .line 12
    .line 13
    new-instance p0, Lqkn;

    .line 14
    .line 15
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 16
    .line 17
    .line 18
    const/4 p1, 0x1

    .line 19
    new-array p1, p1, [Lqpc;

    .line 20
    .line 21
    const/4 v1, 0x0

    .line 22
    sget-object v2, Lpmd;->a:Lqpc;

    .line 23
    .line 24
    aput-object v2, p1, v1

    .line 25
    .line 26
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 27
    .line 28
    .line 29
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 30
    .line 31
    sget-object p0, Lqge;->j:Lqge;

    .line 32
    .line 33
    invoke-virtual {v0, p0}, Lqkt;->a(Lqge;)V

    .line 34
    .line 35
    .line 36
    sget-object p0, Lmru;->a:Lqge;

    .line 37
    .line 38
    invoke-virtual {v0, p0}, Lqkt;->a(Lqge;)V

    .line 39
    .line 40
    .line 41
    new-instance p0, Lqkv;

    .line 42
    .line 43
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 44
    .line 45
    .line 46
    return-object p0
.end method
