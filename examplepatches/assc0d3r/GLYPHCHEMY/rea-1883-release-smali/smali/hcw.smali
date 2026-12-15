.class public final Lhcw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkl;


# static fields
.field public static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/trainingcache/materializer/ExpressionMaterializerProvider"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhcw;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)Lqkk;
    .locals 0

    .line 1
    new-instance p0, Lhcv;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-object p0
.end method

.method public final getModuleDef(Landroid/content/Context;)Lqkv;
    .locals 3

    .line 1
    const-class p0, Lhcv;

    .line 2
    .line 3
    sget-object p1, Lqku;->a:Lqku;

    .line 4
    .line 5
    new-instance v0, Lqkt;

    .line 6
    .line 7
    const/16 v1, 0x179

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
    new-array p1, p1, [Lqpc;

    .line 21
    .line 22
    const/4 v1, 0x0

    .line 23
    sget-object v2, Lnfk;->b:Lnfj;

    .line 24
    .line 25
    aput-object v2, p1, v1

    .line 26
    .line 27
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 28
    .line 29
    .line 30
    new-instance p1, Lgdd;

    .line 31
    .line 32
    const/4 v1, 0x4

    .line 33
    invoke-direct {p1, v1}, Lgdd;-><init>(I)V

    .line 34
    .line 35
    .line 36
    iput-object p1, p0, Lqkn;->n:Ljava/util/function/Predicate;

    .line 37
    .line 38
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 39
    .line 40
    new-instance p0, Lqkv;

    .line 41
    .line 42
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 43
    .line 44
    .line 45
    return-object p0
.end method
