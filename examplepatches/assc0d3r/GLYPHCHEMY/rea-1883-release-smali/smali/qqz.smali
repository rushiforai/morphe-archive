.class public final Lqqz;
.super Lqqv;
.source "PG"

# interfaces
.implements Lqkl;


# static fields
.field public static final a:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    sget-object v0, Lqqx;->a:Lomh;

    .line 2
    .line 3
    sput-object v0, Lqqz;->a:Lomh;

    .line 4
    .line 5
    return-void
.end method


# virtual methods
.method public final getModuleDef(Landroid/content/Context;)Lqkv;
    .locals 3

    .line 1
    const-class p0, Lqqw;

    .line 2
    .line 3
    const-class p1, Lqra;

    .line 4
    .line 5
    sget-object v0, Lqku;->b:Lqku;

    .line 6
    .line 7
    new-instance v1, Lqkt;

    .line 8
    .line 9
    const/16 v2, 0x9e

    .line 10
    .line 11
    invoke-direct {v1, v2, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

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
    const/4 p1, 0x1

    .line 22
    new-array p1, p1, [Lqpc;

    .line 23
    .line 24
    const/4 v0, 0x0

    .line 25
    sget-object v2, Lnfk;->b:Lnfj;

    .line 26
    .line 27
    aput-object v2, p1, v0

    .line 28
    .line 29
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 30
    .line 31
    .line 32
    sget-object p1, Lqqz;->a:Lomh;

    .line 33
    .line 34
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 35
    .line 36
    .line 37
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 38
    .line 39
    new-instance p0, Lqkv;

    .line 40
    .line 41
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 42
    .line 43
    .line 44
    return-object p0
.end method
