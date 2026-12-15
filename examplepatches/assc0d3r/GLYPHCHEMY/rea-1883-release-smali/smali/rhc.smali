.class public final Lrhc;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/sharing/SharingLinkUtil"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lrhc;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public static a(Landroid/content/Context;)Ljava/lang/String;
    .locals 2

    .line 1
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const-string v0, "sharing_info"

    .line 6
    .line 7
    const-string v1, ""

    .line 8
    .line 9
    invoke-virtual {p0, v0, v1}, Lcgm;->d(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public static b(Landroid/content/Context;Landroid/net/Uri;)V
    .locals 5

    .line 1
    const-string v0, "deeplinkInfo"

    .line 2
    .line 3
    invoke-virtual {p1, v0}, Landroid/net/Uri;->getQueryParameter(Ljava/lang/String;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-static {p1}, Loaj;->a(Ljava/lang/String;)Loab;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-static {p0}, Lrhc;->d(Landroid/content/Context;)V

    .line 12
    .line 13
    .line 14
    invoke-static {p0}, Lrhc;->c(Landroid/content/Context;)V

    .line 15
    .line 16
    .line 17
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    const-string v2, "link_type"

    .line 22
    .line 23
    invoke-virtual {v1, v2}, Lqzm;->w(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    if-eqz v0, :cond_3

    .line 27
    .line 28
    iget v1, v0, Loab;->b:I

    .line 29
    .line 30
    and-int/lit8 v1, v1, 0x2

    .line 31
    .line 32
    iget-object v3, v0, Loab;->f:Ljava/lang/String;

    .line 33
    .line 34
    if-eqz v1, :cond_0

    .line 35
    .line 36
    invoke-static {}, Lrfe;->f()Lrfe;

    .line 37
    .line 38
    .line 39
    move-result-object v4

    .line 40
    invoke-virtual {v4, v3}, Lrfh;->k(Ljava/lang/Object;)Z

    .line 41
    .line 42
    .line 43
    move-result v4

    .line 44
    if-nez v4, :cond_0

    .line 45
    .line 46
    sget-object p0, Lrhc;->a:Lxhg;

    .line 47
    .line 48
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    check-cast p0, Lxhd;

    .line 53
    .line 54
    const/16 p1, 0x50

    .line 55
    .line 56
    const-string v0, "SharingLinkUtil.java"

    .line 57
    .line 58
    const-string v1, "com/google/android/libraries/inputmethod/sharing/SharingLinkUtil"

    .line 59
    .line 60
    const-string v2, "putDeeplinkInfo"

    .line 61
    .line 62
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    check-cast p0, Lxhd;

    .line 67
    .line 68
    const-string p1, "com.google.android.apps.handwriting.ime,com.google.android.apps.inputmethod.hindi*,com.google.android.inputmethod.japanese*"

    .line 69
    .line 70
    const-string v0, "%s is not allowed (%s)"

    .line 71
    .line 72
    invoke-interface {p0, v0, v3, p1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    goto :goto_1

    .line 76
    :cond_0
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 77
    .line 78
    .line 79
    move-result-object v3

    .line 80
    if-eqz v1, :cond_1

    .line 81
    .line 82
    const-string v1, "migration_info"

    .line 83
    .line 84
    goto :goto_0

    .line 85
    :cond_1
    const-string v1, "sharing_info"

    .line 86
    .line 87
    :goto_0
    invoke-virtual {v3, v1, p1}, Lcgm;->i(Ljava/lang/String;Ljava/lang/String;)V

    .line 88
    .line 89
    .line 90
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 91
    .line 92
    .line 93
    move-result-object p0

    .line 94
    iget p1, v0, Loab;->g:I

    .line 95
    .line 96
    invoke-static {p1}, La;->aH(I)I

    .line 97
    .line 98
    .line 99
    move-result p1

    .line 100
    if-nez p1, :cond_2

    .line 101
    .line 102
    const/4 p1, 0x1

    .line 103
    :cond_2
    add-int/lit8 p1, p1, -0x1

    .line 104
    .line 105
    invoke-virtual {p0, v2, p1}, Lcgm;->g(Ljava/lang/String;I)V

    .line 106
    .line 107
    .line 108
    :cond_3
    :goto_1
    return-void
.end method

.method public static c(Landroid/content/Context;)V
    .locals 1

    .line 1
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const-string v0, "migration_info"

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Lqzm;->w(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public static d(Landroid/content/Context;)V
    .locals 1

    .line 1
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const-string v0, "sharing_info"

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Lqzm;->w(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public static e(Landroid/content/Context;)Z
    .locals 1

    .line 1
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const-string v0, "migration_info"

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Lqzm;->al(Ljava/lang/String;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public static f(Landroid/content/Context;)Z
    .locals 1

    .line 1
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const-string v0, "sharing_info"

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Lqzm;->al(Ljava/lang/String;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method
