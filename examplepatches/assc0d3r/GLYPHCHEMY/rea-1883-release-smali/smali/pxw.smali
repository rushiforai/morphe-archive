.class public final Lpxw;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, ""

    .line 2
    .line 3
    const-string v1, "ro.com.google.ime.system_lm_dir"

    .line 4
    .line 5
    const-string v2, "config_system_lm_dir"

    .line 6
    .line 7
    invoke-static {v2, v0, v1}, Lomk;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    sput-object v0, Lpxw;->a:Lomh;

    .line 12
    .line 13
    return-void
.end method

.method public static a(Ljava/lang/String;)Ljava/lang/String;
    .locals 2

    .line 1
    sget-object v0, Lpxw;->a:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/String;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-nez v1, :cond_0

    .line 14
    .line 15
    move-object p0, v0

    .line 16
    :cond_0
    return-object p0
.end method
