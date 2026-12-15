.class public final Labyi;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lveg;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    sget-object v0, Labxg;->b:Luci;

    .line 2
    .line 3
    const-string v1, "14"

    .line 4
    .line 5
    const/4 v2, 0x1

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
    sput-object v1, Labyi;->a:Lveg;

    .line 13
    .line 14
    const-string v1, "15"

    .line 15
    .line 16
    const-string v2, "com.google.android.surveys.testapp,com.google.android.projection.gearhead,com.google.android.tvrecommendations,com.google.android.apps.tv.launcherx,com.google.android.gms,com.google.android.apps.walletnfcrel"

    .line 17
    .line 18
    invoke-virtual {v0, v1, v2}, Luci;->h(Ljava/lang/String;Ljava/lang/String;)Lveu;

    .line 19
    .line 20
    .line 21
    return-void
.end method
