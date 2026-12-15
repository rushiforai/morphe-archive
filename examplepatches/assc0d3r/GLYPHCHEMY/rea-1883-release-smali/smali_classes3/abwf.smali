.class public final Labwf;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lveu;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    sget-object v0, Labwb;->b:Luci;

    .line 2
    .line 3
    new-instance v1, Labvk;

    .line 4
    .line 5
    const/4 v2, 0x3

    .line 6
    invoke-direct {v1, v2}, Labvk;-><init>(I)V

    .line 7
    .line 8
    .line 9
    const-string v2, "EAAYAg"

    .line 10
    .line 11
    const-string v3, "16"

    .line 12
    .line 13
    invoke-virtual {v0, v3, v1, v2}, Luci;->j(Ljava/lang/String;Lvef;Ljava/lang/String;)Lveu;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Labwf;->a:Lveu;

    .line 18
    .line 19
    return-void
.end method
