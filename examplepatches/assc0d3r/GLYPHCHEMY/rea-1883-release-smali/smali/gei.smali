.class public final Lgei;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxin;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "SuperDelight"

    .line 2
    .line 3
    invoke-static {v0}, Lxin;->i(Ljava/lang/String;)Lxin;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgei;->a:Lxin;

    .line 8
    .line 9
    return-void
.end method

.method public static a(Lulo;)Ljava/lang/Long;
    .locals 7

    .line 1
    const-wide/16 v0, -0x1

    .line 2
    .line 3
    :try_start_0
    invoke-virtual {p0}, Lulo;->n()Lukc;

    .line 4
    .line 5
    .line 6
    move-result-object v2

    .line 7
    const-string v3, "version"

    .line 8
    .line 9
    invoke-virtual {v2, v3}, Lukc;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    check-cast v2, Ljava/lang/Long;
    :try_end_0
    .catch Ljava/lang/ClassCastException; {:try_start_0 .. :try_end_0} :catch_0

    .line 14
    .line 15
    if-nez v2, :cond_0

    .line 16
    .line 17
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    goto :goto_0

    .line 22
    :catch_0
    move-exception v2

    .line 23
    sget-object v3, Lgei;->a:Lxin;

    .line 24
    .line 25
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    check-cast v3, Lxij;

    .line 30
    .line 31
    invoke-interface {v3, v2}, Lxij;->i(Ljava/lang/Throwable;)Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    check-cast v2, Lxij;

    .line 36
    .line 37
    const/16 v3, 0x81

    .line 38
    .line 39
    const-string v4, "DelightPackUtils.java"

    .line 40
    .line 41
    const-string v5, "com/google/android/apps/inputmethod/libs/delight5/superpacks/DelightPackUtils"

    .line 42
    .line 43
    const-string v6, "getVersion"

    .line 44
    .line 45
    invoke-interface {v2, v5, v6, v3, v4}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    check-cast v2, Lxij;

    .line 50
    .line 51
    const-string v3, "DelightPackUtils#getVersion() failed for %s"

    .line 52
    .line 53
    invoke-interface {v2, v3, p0}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    :cond_0
    :goto_0
    return-object v2
.end method

.method public static b(Lulo;)Ljava/util/Locale;
    .locals 3

    .line 1
    invoke-virtual {p0}, Lulo;->n()Lukc;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "language"

    .line 6
    .line 7
    const-string v2, ""

    .line 8
    .line 9
    invoke-virtual {v0, v1, v2}, Lukc;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    const/4 p0, 0x0

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    invoke-virtual {p0}, Lulo;->n()Lukc;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    const-string v1, "country"

    .line 26
    .line 27
    invoke-virtual {p0, v1, v2}, Lukc;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-static {v0, p0}, Lsla;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/util/Locale;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    :goto_0
    return-object p0
.end method
