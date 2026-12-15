.class public final Lgej;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lwze;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    const-string v0, "SuperDelight"

    .line 2
    .line 3
    invoke-static {v0}, Lxin;->i(Ljava/lang/String;)Lxin;

    .line 4
    .line 5
    .line 6
    new-instance v0, Lwza;

    .line 7
    .line 8
    const/4 v1, 0x4

    .line 9
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    .line 10
    .line 11
    .line 12
    sget-object v1, Ljava/util/Locale;->GERMAN:Ljava/util/Locale;

    .line 13
    .line 14
    sget-object v2, Ljava/util/Locale;->GERMANY:Ljava/util/Locale;

    .line 15
    .line 16
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    sget-object v1, Ljava/util/Locale;->GERMANY:Ljava/util/Locale;

    .line 20
    .line 21
    sget-object v2, Ljava/util/Locale;->GERMAN:Ljava/util/Locale;

    .line 22
    .line 23
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 24
    .line 25
    .line 26
    sget-object v1, Ljava/util/Locale;->FRENCH:Ljava/util/Locale;

    .line 27
    .line 28
    sget-object v2, Ljava/util/Locale;->FRANCE:Ljava/util/Locale;

    .line 29
    .line 30
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    sget-object v1, Ljava/util/Locale;->FRANCE:Ljava/util/Locale;

    .line 34
    .line 35
    sget-object v2, Ljava/util/Locale;->FRENCH:Ljava/util/Locale;

    .line 36
    .line 37
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    sget-object v1, Ljava/util/Locale;->ITALIAN:Ljava/util/Locale;

    .line 41
    .line 42
    sget-object v2, Ljava/util/Locale;->ITALY:Ljava/util/Locale;

    .line 43
    .line 44
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    sget-object v1, Ljava/util/Locale;->ITALY:Ljava/util/Locale;

    .line 48
    .line 49
    sget-object v2, Ljava/util/Locale;->ITALIAN:Ljava/util/Locale;

    .line 50
    .line 51
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    const-string v1, "ru"

    .line 55
    .line 56
    invoke-static {v1}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    const-string v3, "ru-RU"

    .line 61
    .line 62
    invoke-static {v3}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 63
    .line 64
    .line 65
    move-result-object v4

    .line 66
    invoke-virtual {v0, v2, v4}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 67
    .line 68
    .line 69
    invoke-static {v3}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 70
    .line 71
    .line 72
    move-result-object v2

    .line 73
    invoke-static {v1}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 74
    .line 75
    .line 76
    move-result-object v1

    .line 77
    invoke-virtual {v0, v2, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 78
    .line 79
    .line 80
    const/4 v1, 0x1

    .line 81
    invoke-virtual {v0, v1}, Lwza;->f(Z)Lwze;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    sput-object v0, Lgej;->a:Lwze;

    .line 86
    .line 87
    return-void
.end method

.method public static a(Landroid/content/Context;Ljava/util/Locale;Ljava/util/Collection;)Lulo;
    .locals 2

    .line 1
    invoke-static {p0, p1}, Lsla;->a(Landroid/content/Context;Ljava/util/Locale;)Ljava/util/List;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result p1

    .line 13
    const/4 v0, 0x0

    .line 14
    if-eqz p1, :cond_3

    .line 15
    .line 16
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    check-cast p1, Ljava/util/Locale;

    .line 21
    .line 22
    sget-object v1, Lgea;->a:Lgea;

    .line 23
    .line 24
    if-nez v1, :cond_0

    .line 25
    .line 26
    move-object v1, v0

    .line 27
    goto :goto_1

    .line 28
    :cond_0
    invoke-virtual {v1, p1}, Lgea;->b(Ljava/util/Locale;)Ljava/util/Locale;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    :goto_1
    if-eqz v1, :cond_1

    .line 33
    .line 34
    invoke-static {v1, p2}, Lgej;->c(Ljava/util/Locale;Ljava/util/Collection;)Lulo;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    :cond_1
    if-nez v0, :cond_2

    .line 39
    .line 40
    invoke-virtual {p1, v1}, Ljava/util/Locale;->equals(Ljava/lang/Object;)Z

    .line 41
    .line 42
    .line 43
    move-result v1

    .line 44
    if-nez v1, :cond_2

    .line 45
    .line 46
    invoke-static {p1, p2}, Lgej;->c(Ljava/util/Locale;Ljava/util/Collection;)Lulo;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    move-object v0, p1

    .line 51
    :cond_2
    if-nez v0, :cond_3

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_3
    return-object v0
.end method

.method public static b(Ljava/util/Locale;Ljava/util/Collection;Z)Lulo;
    .locals 1

    .line 1
    if-eqz p2, :cond_1

    .line 2
    .line 3
    sget-object p2, Lgea;->a:Lgea;

    .line 4
    .line 5
    if-nez p2, :cond_0

    .line 6
    .line 7
    const/4 p2, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    invoke-virtual {p2, p0}, Lgea;->b(Ljava/util/Locale;)Ljava/util/Locale;

    .line 10
    .line 11
    .line 12
    move-result-object p2

    .line 13
    :goto_0
    if-eqz p2, :cond_1

    .line 14
    .line 15
    invoke-static {p2, p1}, Lgej;->d(Ljava/util/Locale;Ljava/util/Collection;)Lulo;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    if-nez v0, :cond_2

    .line 20
    .line 21
    invoke-virtual {p0, p2}, Ljava/util/Locale;->equals(Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result p2

    .line 25
    if-nez p2, :cond_2

    .line 26
    .line 27
    :cond_1
    invoke-static {p0, p1}, Lgej;->d(Ljava/util/Locale;Ljava/util/Collection;)Lulo;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    :cond_2
    return-object v0
.end method

.method private static c(Ljava/util/Locale;Ljava/util/Collection;)Lulo;
    .locals 7

    .line 1
    invoke-interface {p1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    const-wide/16 v0, 0x0

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 9
    .line 10
    .line 11
    move-result v3

    .line 12
    if-eqz v3, :cond_1

    .line 13
    .line 14
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v3

    .line 18
    check-cast v3, Lulo;

    .line 19
    .line 20
    invoke-static {v3}, Lgei;->b(Lulo;)Ljava/util/Locale;

    .line 21
    .line 22
    .line 23
    move-result-object v4

    .line 24
    if-eqz v4, :cond_0

    .line 25
    .line 26
    invoke-virtual {v4, p0}, Ljava/util/Locale;->equals(Ljava/lang/Object;)Z

    .line 27
    .line 28
    .line 29
    move-result v4

    .line 30
    if-eqz v4, :cond_0

    .line 31
    .line 32
    invoke-static {v3}, Lgei;->a(Lulo;)Ljava/lang/Long;

    .line 33
    .line 34
    .line 35
    move-result-object v4

    .line 36
    invoke-virtual {v4}, Ljava/lang/Long;->longValue()J

    .line 37
    .line 38
    .line 39
    move-result-wide v4

    .line 40
    cmp-long v6, v4, v0

    .line 41
    .line 42
    if-ltz v6, :cond_0

    .line 43
    .line 44
    move-object v2, v3

    .line 45
    move-wide v0, v4

    .line 46
    :cond_0
    goto :goto_0

    .line 47
    :cond_1
    return-object v2
.end method

.method private static d(Ljava/util/Locale;Ljava/util/Collection;)Lulo;
    .locals 2

    .line 1
    invoke-static {p0, p1}, Lgej;->c(Ljava/util/Locale;Ljava/util/Collection;)Lulo;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object v1, Lgej;->a:Lwze;

    .line 8
    .line 9
    invoke-virtual {v1, p0}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Ljava/util/Locale;

    .line 14
    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    invoke-static {p0, p1}, Lgej;->c(Ljava/util/Locale;Ljava/util/Collection;)Lulo;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    :cond_0
    return-object v0
.end method
