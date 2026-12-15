.class public final Lnyi;
.super Lnyl;
.source "PG"

# interfaces
.implements Lqkl;


# static fields
.field public static final a:Lomh;

.field public static final b:Lpjh;

.field private static final c:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lpjh;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lnyi;->b:Lpjh;

    .line 7
    .line 8
    const-string v0, "enable_conversation_id_module"

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lnyi;->c:Lomh;

    .line 16
    .line 17
    const-string v0, "enable_use_broadcast_for_conversation_id"

    .line 18
    .line 19
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lnyi;->a:Lomh;

    .line 24
    .line 25
    return-void
.end method


# virtual methods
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
    sget-object p0, Lqkq;->a:Lxhg;

    .line 9
    .line 10
    new-instance p0, Lqkn;

    .line 11
    .line 12
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 13
    .line 14
    .line 15
    sget-object p1, Lnyi;->c:Lomh;

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 18
    .line 19
    .line 20
    const/4 p1, 0x2

    .line 21
    new-array p1, p1, [Lqpc;

    .line 22
    .line 23
    const/4 v0, 0x0

    .line 24
    sget-object v1, Lrjp;->a:Lrjp;

    .line 25
    .line 26
    aput-object v1, p1, v0

    .line 27
    .line 28
    const/4 v0, 0x1

    .line 29
    sget-object v1, Lpiq;->c:Lqpc;

    .line 30
    .line 31
    aput-object v1, p1, v0

    .line 32
    .line 33
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 34
    .line 35
    .line 36
    const/16 p1, 0x24

    .line 37
    .line 38
    iput p1, p0, Lqkn;->d:I

    .line 39
    .line 40
    const-class p1, Lnyh;

    .line 41
    .line 42
    sget-object v0, Lqku;->c:Lqku;

    .line 43
    .line 44
    new-instance v1, Lqkt;

    .line 45
    .line 46
    const/16 v2, 0x1e

    .line 47
    .line 48
    invoke-direct {v1, v2, p1, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 49
    .line 50
    .line 51
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 52
    .line 53
    new-instance p0, Lqkv;

    .line 54
    .line 55
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 56
    .line 57
    .line 58
    return-object p0
.end method
