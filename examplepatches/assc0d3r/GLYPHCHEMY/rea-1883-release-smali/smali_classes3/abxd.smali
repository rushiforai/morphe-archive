.class public final Labxd;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lveu;

.field public static final b:Lveg;

.field public static final c:Lveg;

.field public static final d:Lveu;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    sget-object v0, Labwb;->b:Luci;

    .line 2
    .line 3
    new-instance v1, Labvk;

    .line 4
    .line 5
    const/16 v2, 0xf

    .line 6
    .line 7
    invoke-direct {v1, v2}, Labvk;-><init>(I)V

    .line 8
    .line 9
    .line 10
    const-string v3, "45800021"

    .line 11
    .line 12
    const-string v4, "EOgHGAQ"

    .line 13
    .line 14
    invoke-virtual {v0, v3, v1, v4}, Luci;->j(Ljava/lang/String;Lvef;Ljava/lang/String;)Lveu;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    sput-object v1, Labxd;->a:Lveu;

    .line 19
    .line 20
    const-string v1, "45800022"

    .line 21
    .line 22
    const/4 v3, 0x0

    .line 23
    invoke-virtual {v0, v1, v3}, Luci;->i(Ljava/lang/String;Z)Lveu;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    check-cast v1, Lveg;

    .line 28
    .line 29
    sput-object v1, Labxd;->b:Lveg;

    .line 30
    .line 31
    const-string v1, "45776518"

    .line 32
    .line 33
    const/4 v3, 0x1

    .line 34
    invoke-virtual {v0, v1, v3}, Luci;->i(Ljava/lang/String;Z)Lveu;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    check-cast v1, Lveg;

    .line 39
    .line 40
    sput-object v1, Labxd;->c:Lveg;

    .line 41
    .line 42
    new-instance v1, Labvk;

    .line 43
    .line 44
    invoke-direct {v1, v2}, Labvk;-><init>(I)V

    .line 45
    .line 46
    .line 47
    const-string v2, "10"

    .line 48
    .line 49
    invoke-virtual {v0, v2, v1, v4}, Luci;->j(Ljava/lang/String;Lvef;Ljava/lang/String;)Lveu;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    sput-object v0, Labxd;->d:Lveu;

    .line 54
    .line 55
    return-void
.end method
