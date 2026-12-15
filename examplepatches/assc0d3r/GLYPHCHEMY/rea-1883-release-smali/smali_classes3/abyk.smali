.class public final Labyk;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lveu;

.field public static final b:Lveg;

.field public static final c:Lveg;

.field public static final d:Lveg;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    sget-object v0, Labxg;->b:Luci;

    .line 2
    .line 3
    const-string v1, "20"

    .line 4
    .line 5
    const-string v2, "com.google.android.surveys.testapp,com.google.android.tvrecommendations,com.google.android.apps.tv.launcherx"

    .line 6
    .line 7
    invoke-virtual {v0, v1, v2}, Luci;->h(Ljava/lang/String;Ljava/lang/String;)Lveu;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    sput-object v1, Labyk;->a:Lveu;

    .line 12
    .line 13
    const-string v1, "18"

    .line 14
    .line 15
    const/4 v2, 0x0

    .line 16
    invoke-virtual {v0, v1, v2}, Luci;->i(Ljava/lang/String;Z)Lveu;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    check-cast v1, Lveg;

    .line 21
    .line 22
    sput-object v1, Labyk;->b:Lveg;

    .line 23
    .line 24
    const-string v1, "22"

    .line 25
    .line 26
    const/4 v3, 0x1

    .line 27
    invoke-virtual {v0, v1, v3}, Luci;->i(Ljava/lang/String;Z)Lveu;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    check-cast v1, Lveg;

    .line 32
    .line 33
    sput-object v1, Labyk;->c:Lveg;

    .line 34
    .line 35
    const-string v1, "21"

    .line 36
    .line 37
    invoke-virtual {v0, v1, v2}, Luci;->i(Ljava/lang/String;Z)Lveu;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    check-cast v0, Lveg;

    .line 42
    .line 43
    sput-object v0, Labyk;->d:Lveg;

    .line 44
    .line 45
    return-void
.end method
