.class public final Labwl;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lveg;

.field public static final b:Lveg;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    sget-object v0, Labwb;->b:Luci;

    .line 2
    .line 3
    const-string v1, "45647279"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-virtual {v0, v1, v2}, Luci;->i(Ljava/lang/String;Z)Lveu;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    check-cast v1, Lveg;

    .line 11
    .line 12
    sput-object v1, Labwl;->a:Lveg;

    .line 13
    .line 14
    const-string v1, "45647278"

    .line 15
    .line 16
    invoke-virtual {v0, v1, v2}, Luci;->i(Ljava/lang/String;Z)Lveu;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    check-cast v0, Lveg;

    .line 21
    .line 22
    sput-object v0, Labwl;->b:Lveg;

    .line 23
    .line 24
    return-void
.end method
