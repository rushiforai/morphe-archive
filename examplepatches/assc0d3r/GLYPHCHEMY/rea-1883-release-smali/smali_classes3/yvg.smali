.class public final Lyvg;
.super Lacec;
.source "PG"


# instance fields
.field final synthetic a:Landroid/content/pm/PackageManager;

.field final synthetic b:Lxaf;

.field final synthetic c:Lliv;


# direct methods
.method public constructor <init>(Landroid/content/pm/PackageManager;Lxaf;Lliv;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lyvg;->a:Landroid/content/pm/PackageManager;

    .line 2
    .line 3
    iput-object p2, p0, Lyvg;->b:Lxaf;

    .line 4
    .line 5
    iput-object p3, p0, Lyvg;->c:Lliv;

    .line 6
    .line 7
    invoke-direct {p0}, Lacec;-><init>()V

    .line 8
    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(I)Lacdg;
    .locals 5

    .line 1
    iget-object v0, p0, Lyvg;->a:Landroid/content/pm/PackageManager;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Landroid/content/pm/PackageManager;->getPackagesForUid(I)[Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-eqz v0, :cond_5

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    move v2, v1

    .line 11
    :goto_0
    array-length v3, v0

    .line 12
    if-ge v2, v3, :cond_5

    .line 13
    .line 14
    iget-object v3, p0, Lyvg;->b:Lxaf;

    .line 15
    .line 16
    aget-object v4, v0, v2

    .line 17
    .line 18
    invoke-virtual {v3, v4}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 19
    .line 20
    .line 21
    move-result v3

    .line 22
    if-eqz v3, :cond_4

    .line 23
    .line 24
    iget-object p0, p0, Lyvg;->c:Lliv;

    .line 25
    .line 26
    sget-object v0, Lliv;->a:Ljava/util/HashSet;

    .line 27
    .line 28
    sget-object v0, Lliv;->b:Ljava/util/HashSet;

    .line 29
    .line 30
    iget-object v0, p0, Lliv;->c:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast v0, Landroid/content/Context;

    .line 33
    .line 34
    invoke-virtual {v0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-virtual {v0, p1}, Landroid/content/pm/PackageManager;->getPackagesForUid(I)[Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    if-eqz p1, :cond_1

    .line 43
    .line 44
    array-length v0, p1

    .line 45
    if-eqz v0, :cond_1

    .line 46
    .line 47
    const/4 v2, 0x0

    .line 48
    :goto_1
    if-ge v1, v0, :cond_0

    .line 49
    .line 50
    aget-object v2, p1, v1

    .line 51
    .line 52
    invoke-virtual {p0, v2}, Lliv;->d(Ljava/lang/String;)Llir;

    .line 53
    .line 54
    .line 55
    move-result-object v2

    .line 56
    iget-boolean v3, v2, Llir;->b:Z

    .line 57
    .line 58
    if-nez v3, :cond_2

    .line 59
    .line 60
    add-int/lit8 v1, v1, 0x1

    .line 61
    .line 62
    goto :goto_1

    .line 63
    :cond_0
    invoke-static {v2}, Llqe;->av(Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    goto :goto_2

    .line 67
    :cond_1
    new-instance v2, Llir;

    .line 68
    .line 69
    invoke-direct {v2, v1}, Llir;-><init>(Z)V

    .line 70
    .line 71
    .line 72
    :cond_2
    :goto_2
    iget-boolean p0, v2, Llir;->b:Z

    .line 73
    .line 74
    if-nez p0, :cond_3

    .line 75
    .line 76
    sget-object p0, Lacdg;->f:Lacdg;

    .line 77
    .line 78
    const-string p1, "Rejected by (1st-party only Allowlist) security policy. Not google-signed."

    .line 79
    .line 80
    invoke-virtual {p0, p1}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    goto :goto_3

    .line 85
    :cond_3
    sget-object p0, Lacdg;->b:Lacdg;

    .line 86
    .line 87
    goto :goto_3

    .line 88
    :cond_4
    add-int/lit8 v2, v2, 0x1

    .line 89
    .line 90
    goto :goto_0

    .line 91
    :cond_5
    sget-object p0, Lacdg;->f:Lacdg;

    .line 92
    .line 93
    const-string p1, "Rejected by (1st-party only Allowlist) security policy. Package not allowed."

    .line 94
    .line 95
    invoke-virtual {p0, p1}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    :goto_3
    return-object p0
.end method
