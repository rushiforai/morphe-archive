.class public final Lzqh;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Luey;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "FedSqlQueryHandler"

    .line 2
    .line 3
    invoke-static {v0}, Lues;->a(Ljava/lang/String;)Luey;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lzqh;->a:Luey;

    .line 8
    .line 9
    return-void
.end method

.method public static a([B)Lzrr;
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 3
    .line 4
    .line 5
    move-result-object v1

    .line 6
    sget-object v2, Laavs;->a:Laavs;

    .line 7
    .line 8
    invoke-static {v2, p0, v1}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Laavs;

    .line 13
    .line 14
    iget-object v1, p0, Laavs;->b:Ljava/lang/String;

    .line 15
    .line 16
    const-string v2, "type.googleapis.com/fedsql.SelectionCriteria"

    .line 17
    .line 18
    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    if-eqz v1, :cond_0

    .line 23
    .line 24
    iget-object p0, p0, Laavs;->c:Laawg;

    .line 25
    .line 26
    invoke-static {}, Laawt;->a()Laawt;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    sget-object v2, Lzrr;->a:Lzrr;

    .line 31
    .line 32
    invoke-static {v2, p0, v1}, Laaxe;->v(Laaxe;Laawg;Laawt;)Laaxe;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    check-cast p0, Lzrr;

    .line 37
    .line 38
    sget-object v1, Lzqh;->a:Luey;

    .line 39
    .line 40
    const-string v2, "Parsed selection criteria: %s"

    .line 41
    .line 42
    const/4 v3, 0x1

    .line 43
    new-array v3, v3, [Ljava/lang/Object;

    .line 44
    .line 45
    const/4 v4, 0x0

    .line 46
    aput-object p0, v3, v4

    .line 47
    .line 48
    invoke-virtual {v1, v2, v3}, Luey;->g(Ljava/lang/String;[Ljava/lang/Object;)V
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 49
    .line 50
    .line 51
    move-object v0, p0

    .line 52
    goto :goto_0

    .line 53
    :catch_0
    move-exception p0

    .line 54
    const-string v1, "Could not parse SQL selection criteria."

    .line 55
    .line 56
    sget-object v2, Lzqh;->a:Luey;

    .line 57
    .line 58
    invoke-virtual {v2, p0, v1}, Luey;->j(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    :cond_0
    :goto_0
    return-object v0
.end method

.method public static b([B)Laavs;
    .locals 0

    .line 1
    invoke-static {p0}, Lzqh;->a([B)Lzrr;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object p0, p0, Lzrr;->d:Laavs;

    .line 10
    .line 11
    if-nez p0, :cond_1

    .line 12
    .line 13
    sget-object p0, Laavs;->a:Laavs;

    .line 14
    .line 15
    :cond_1
    :goto_0
    return-object p0
.end method
