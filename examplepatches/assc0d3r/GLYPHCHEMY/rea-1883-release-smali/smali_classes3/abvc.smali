.class public final Labvc;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lvek;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    sget-object v0, Labuy;->b:Luci;

    .line 2
    .line 3
    const-string v1, "45687057"

    .line 4
    .line 5
    const-wide v2, 0x3f1a36e2eb1c432dL    # 1.0E-4

    .line 6
    .line 7
    .line 8
    .line 9
    .line 10
    invoke-virtual {v0, v1, v2, v3}, Luci;->f(Ljava/lang/String;D)Lveu;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    check-cast v0, Lvek;

    .line 15
    .line 16
    sput-object v0, Labvc;->a:Lvek;

    .line 17
    .line 18
    return-void
.end method
