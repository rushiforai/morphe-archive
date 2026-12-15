.class public final Ltsa;
.super Ltrx;
.source "PG"

# interfaces
.implements Lqkl;


# static fields
.field public static final a:Lvki;

.field private static final b:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lvki;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ltsa;->a:Lvki;

    .line 7
    .line 8
    const-string v0, "support_tracking_folding_feature"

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
    sput-object v0, Ltsa;->b:Lomh;

    .line 16
    .line 17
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
    const-class p0, Ltrz;

    .line 9
    .line 10
    sget-object p1, Lqku;->b:Lqku;

    .line 11
    .line 12
    new-instance v0, Lqkt;

    .line 13
    .line 14
    const/16 v1, 0xfa

    .line 15
    .line 16
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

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
    const/4 p1, 0x1

    .line 27
    new-array p1, p1, [Lqpc;

    .line 28
    .line 29
    const/4 v1, 0x0

    .line 30
    sget-object v2, Lpmd;->a:Lqpc;

    .line 31
    .line 32
    aput-object v2, p1, v1

    .line 33
    .line 34
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 35
    .line 36
    .line 37
    sget-object p1, Loam;->f:Loam;

    .line 38
    .line 39
    invoke-virtual {p0, p1}, Lqkn;->a(Loam;)V

    .line 40
    .line 41
    .line 42
    sget-object p1, Ltsa;->b:Lomh;

    .line 43
    .line 44
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 45
    .line 46
    .line 47
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 48
    .line 49
    new-instance p0, Lqkv;

    .line 50
    .line 51
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 52
    .line 53
    .line 54
    return-object p0
.end method
