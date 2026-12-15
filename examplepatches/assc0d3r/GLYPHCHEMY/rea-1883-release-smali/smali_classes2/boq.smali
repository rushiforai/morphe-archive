.class public final Lboq;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method private static final A(Ljava/io/File;Ljava/io/IOException;)Ljava/io/IOException;
    .locals 5

    .line 1
    const-string v0, " canonical["

    .line 2
    .line 3
    new-instance v1, Ljava/lang/StringBuilder;

    .line 4
    .line 5
    const-string v2, "Inoperable file:"

    .line 6
    .line 7
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    :try_start_0
    invoke-virtual {p0}, Ljava/io/File;->getCanonicalPath()Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    invoke-virtual {p0}, Ljava/io/File;->getFreeSpace()J

    .line 15
    .line 16
    .line 17
    move-result-wide v3

    .line 18
    new-instance p0, Ljava/lang/StringBuilder;

    .line 19
    .line 20
    invoke-direct {p0, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {p0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 24
    .line 25
    .line 26
    const-string v0, "] freeSpace["

    .line 27
    .line 28
    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 29
    .line 30
    .line 31
    invoke-virtual {p0, v3, v4}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 32
    .line 33
    .line 34
    const/16 v0, 0x5d

    .line 35
    .line 36
    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 37
    .line 38
    .line 39
    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 44
    .line 45
    .line 46
    goto :goto_0

    .line 47
    :catch_0
    const-string p0, " failed to attach additional metadata"

    .line 48
    .line 49
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 50
    .line 51
    .line 52
    :goto_0
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    new-instance v0, Ljava/io/IOException;

    .line 57
    .line 58
    invoke-direct {v0, p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 59
    .line 60
    .line 61
    return-object v0
.end method

.method public static a(Landroid/view/View;)Lbqj;
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroid/view/View;->getRootWindowInsets()Landroid/view/WindowInsets;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-static {v0, v1}, Lbqj;->n(Landroid/view/WindowInsets;Landroid/view/View;)Lbqj;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    invoke-virtual {v1, v1}, Lbqj;->q(Lbqj;)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0}, Landroid/view/View;->getRootView()Landroid/view/View;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-virtual {v1, p0}, Lbqj;->o(Landroid/view/View;)V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-object v1
.end method

.method public static b(Landroid/view/ViewParent;Landroid/view/View;II[II)V
    .locals 1

    .line 1
    instance-of v0, p0, Lbnt;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, Lbnt;

    .line 6
    .line 7
    invoke-interface/range {p0 .. p5}, Lbnt;->d(Landroid/view/View;II[II)V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    if-nez p5, :cond_1

    .line 12
    .line 13
    :try_start_0
    invoke-interface {p0, p1, p2, p3, p4}, Landroid/view/ViewParent;->onNestedPreScroll(Landroid/view/View;II[I)V
    :try_end_0
    .catch Ljava/lang/AbstractMethodError; {:try_start_0 .. :try_end_0} :catch_0

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :catch_0
    move-exception v0

    .line 18
    move-object p1, v0

    .line 19
    const-string p2, "ViewParent "

    .line 20
    .line 21
    const-string p3, " does not implement interface method onNestedPreScroll"

    .line 22
    .line 23
    invoke-static {p0, p2, p3}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    const-string p2, "ViewParentCompat"

    .line 28
    .line 29
    invoke-static {p2, p0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 30
    .line 31
    .line 32
    :cond_1
    :goto_0
    return-void
.end method

.method public static c(Landroid/view/ViewParent;Landroid/view/View;IIIII[I)V
    .locals 2

    .line 1
    instance-of v0, p0, Lbnu;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, Lbnu;

    .line 6
    .line 7
    invoke-interface/range {p0 .. p7}, Lbnu;->f(Landroid/view/View;IIIII[I)V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 v0, 0x0

    .line 12
    aget v1, p7, v0

    .line 13
    .line 14
    add-int/2addr v1, p4

    .line 15
    aput v1, p7, v0

    .line 16
    .line 17
    const/4 v0, 0x1

    .line 18
    aget v1, p7, v0

    .line 19
    .line 20
    add-int/2addr v1, p5

    .line 21
    aput v1, p7, v0

    .line 22
    .line 23
    instance-of p7, p0, Lbnt;

    .line 24
    .line 25
    if-eqz p7, :cond_1

    .line 26
    .line 27
    check-cast p0, Lbnt;

    .line 28
    .line 29
    invoke-interface/range {p0 .. p6}, Lbnt;->e(Landroid/view/View;IIIII)V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_1
    if-nez p6, :cond_2

    .line 34
    .line 35
    :try_start_0
    invoke-interface/range {p0 .. p5}, Landroid/view/ViewParent;->onNestedScroll(Landroid/view/View;IIII)V
    :try_end_0
    .catch Ljava/lang/AbstractMethodError; {:try_start_0 .. :try_end_0} :catch_0

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :catch_0
    move-exception v0

    .line 40
    move-object p1, v0

    .line 41
    const-string p2, "ViewParent "

    .line 42
    .line 43
    const-string p3, " does not implement interface method onNestedScroll"

    .line 44
    .line 45
    invoke-static {p0, p2, p3}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    const-string p2, "ViewParentCompat"

    .line 50
    .line 51
    invoke-static {p2, p0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 52
    .line 53
    .line 54
    :cond_2
    :goto_0
    return-void
.end method

.method public static d(Landroid/view/ViewParent;Landroid/view/View;Landroid/view/View;II)V
    .locals 1

    .line 1
    instance-of v0, p0, Lbnt;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, Lbnt;

    .line 6
    .line 7
    invoke-interface {p0, p1, p2, p3, p4}, Lbnt;->g(Landroid/view/View;Landroid/view/View;II)V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    if-nez p4, :cond_1

    .line 12
    .line 13
    :try_start_0
    invoke-interface {p0, p1, p2, p3}, Landroid/view/ViewParent;->onNestedScrollAccepted(Landroid/view/View;Landroid/view/View;I)V
    :try_end_0
    .catch Ljava/lang/AbstractMethodError; {:try_start_0 .. :try_end_0} :catch_0

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :catch_0
    move-exception p1

    .line 18
    const-string p2, "ViewParent "

    .line 19
    .line 20
    const-string p3, " does not implement interface method onNestedScrollAccepted"

    .line 21
    .line 22
    invoke-static {p0, p2, p3}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    const-string p2, "ViewParentCompat"

    .line 27
    .line 28
    invoke-static {p2, p0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 29
    .line 30
    .line 31
    :cond_1
    :goto_0
    return-void
.end method

.method public static e(Landroid/view/ViewParent;Landroid/view/View;I)V
    .locals 1

    .line 1
    instance-of v0, p0, Lbnt;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, Lbnt;

    .line 6
    .line 7
    invoke-interface {p0, p1, p2}, Lbnt;->h(Landroid/view/View;I)V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    if-nez p2, :cond_1

    .line 12
    .line 13
    :try_start_0
    invoke-interface {p0, p1}, Landroid/view/ViewParent;->onStopNestedScroll(Landroid/view/View;)V
    :try_end_0
    .catch Ljava/lang/AbstractMethodError; {:try_start_0 .. :try_end_0} :catch_0

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :catch_0
    move-exception p1

    .line 18
    const-string p2, "ViewParent "

    .line 19
    .line 20
    const-string v0, " does not implement interface method onStopNestedScroll"

    .line 21
    .line 22
    invoke-static {p0, p2, v0}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    const-string p2, "ViewParentCompat"

    .line 27
    .line 28
    invoke-static {p2, p0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 29
    .line 30
    .line 31
    :cond_1
    :goto_0
    return-void
.end method

.method public static f(Landroid/view/ViewParent;Landroid/view/View;FFZ)Z
    .locals 0

    .line 1
    :try_start_0
    invoke-interface {p0, p1, p2, p3, p4}, Landroid/view/ViewParent;->onNestedFling(Landroid/view/View;FFZ)Z

    .line 2
    .line 3
    .line 4
    move-result p0
    :try_end_0
    .catch Ljava/lang/AbstractMethodError; {:try_start_0 .. :try_end_0} :catch_0

    .line 5
    goto :goto_0

    .line 6
    :catch_0
    move-exception p1

    .line 7
    const-string p2, "ViewParent "

    .line 8
    .line 9
    const-string p3, " does not implement interface method onNestedFling"

    .line 10
    .line 11
    invoke-static {p0, p2, p3}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    const-string p2, "ViewParentCompat"

    .line 16
    .line 17
    invoke-static {p2, p0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 18
    .line 19
    .line 20
    const/4 p0, 0x0

    .line 21
    :goto_0
    return p0
.end method

.method public static g(Landroid/view/ViewParent;Landroid/view/View;FF)Z
    .locals 0

    .line 1
    :try_start_0
    invoke-interface {p0, p1, p2, p3}, Landroid/view/ViewParent;->onNestedPreFling(Landroid/view/View;FF)Z

    .line 2
    .line 3
    .line 4
    move-result p0
    :try_end_0
    .catch Ljava/lang/AbstractMethodError; {:try_start_0 .. :try_end_0} :catch_0

    .line 5
    goto :goto_0

    .line 6
    :catch_0
    move-exception p1

    .line 7
    const-string p2, "ViewParent "

    .line 8
    .line 9
    const-string p3, " does not implement interface method onNestedPreFling"

    .line 10
    .line 11
    invoke-static {p0, p2, p3}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    const-string p2, "ViewParentCompat"

    .line 16
    .line 17
    invoke-static {p2, p0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 18
    .line 19
    .line 20
    const/4 p0, 0x0

    .line 21
    :goto_0
    return p0
.end method

.method public static h(Landroid/view/ViewParent;Landroid/view/View;Landroid/view/View;II)Z
    .locals 1

    .line 1
    instance-of v0, p0, Lbnt;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, Lbnt;

    .line 6
    .line 7
    invoke-interface {p0, p1, p2, p3, p4}, Lbnt;->t(Landroid/view/View;Landroid/view/View;II)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    if-nez p4, :cond_1

    .line 13
    .line 14
    :try_start_0
    invoke-interface {p0, p1, p2, p3}, Landroid/view/ViewParent;->onStartNestedScroll(Landroid/view/View;Landroid/view/View;I)Z

    .line 15
    .line 16
    .line 17
    move-result p0
    :try_end_0
    .catch Ljava/lang/AbstractMethodError; {:try_start_0 .. :try_end_0} :catch_0

    .line 18
    goto :goto_0

    .line 19
    :catch_0
    move-exception p1

    .line 20
    const-string p2, "ViewParent "

    .line 21
    .line 22
    const-string p3, " does not implement interface method onStartNestedScroll"

    .line 23
    .line 24
    invoke-static {p0, p2, p3}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    const-string p2, "ViewParentCompat"

    .line 29
    .line 30
    invoke-static {p2, p0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 31
    .line 32
    .line 33
    :cond_1
    const/4 p0, 0x0

    .line 34
    :goto_0
    return p0
.end method

.method public static final i(Ljava/io/File;Ljava/io/IOException;)Ljava/io/IOException;
    .locals 2

    .line 1
    invoke-virtual {p0}, Ljava/io/File;->getParentFile()Ljava/io/File;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-static {p0, p1}, Lboq;->A(Ljava/io/File;Ljava/io/IOException;)Ljava/io/IOException;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-virtual {v0}, Ljava/io/File;->exists()Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-eqz v1, :cond_8

    .line 17
    .line 18
    invoke-virtual {v0}, Ljava/io/File;->isFile()Z

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    if-eqz v1, :cond_4

    .line 23
    .line 24
    invoke-virtual {v0}, Ljava/io/File;->canRead()Z

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    if-eqz v1, :cond_2

    .line 29
    .line 30
    invoke-virtual {v0}, Ljava/io/File;->canWrite()Z

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    if-eqz v0, :cond_1

    .line 35
    .line 36
    invoke-static {p0, p1}, Lboq;->A(Ljava/io/File;Ljava/io/IOException;)Ljava/io/IOException;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :cond_1
    invoke-static {p0, p1}, Lboq;->A(Ljava/io/File;Ljava/io/IOException;)Ljava/io/IOException;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :cond_2
    invoke-virtual {v0}, Ljava/io/File;->canWrite()Z

    .line 47
    .line 48
    .line 49
    move-result v0

    .line 50
    if-eqz v0, :cond_3

    .line 51
    .line 52
    invoke-static {p0, p1}, Lboq;->A(Ljava/io/File;Ljava/io/IOException;)Ljava/io/IOException;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    goto :goto_0

    .line 57
    :cond_3
    invoke-static {p0, p1}, Lboq;->A(Ljava/io/File;Ljava/io/IOException;)Ljava/io/IOException;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    goto :goto_0

    .line 62
    :cond_4
    invoke-virtual {v0}, Ljava/io/File;->canRead()Z

    .line 63
    .line 64
    .line 65
    move-result v1

    .line 66
    if-eqz v1, :cond_6

    .line 67
    .line 68
    invoke-virtual {v0}, Ljava/io/File;->canWrite()Z

    .line 69
    .line 70
    .line 71
    move-result v0

    .line 72
    if-eqz v0, :cond_5

    .line 73
    .line 74
    invoke-static {p0, p1}, Lboq;->A(Ljava/io/File;Ljava/io/IOException;)Ljava/io/IOException;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    goto :goto_0

    .line 79
    :cond_5
    invoke-static {p0, p1}, Lboq;->A(Ljava/io/File;Ljava/io/IOException;)Ljava/io/IOException;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    goto :goto_0

    .line 84
    :cond_6
    invoke-virtual {v0}, Ljava/io/File;->canWrite()Z

    .line 85
    .line 86
    .line 87
    move-result v0

    .line 88
    if-eqz v0, :cond_7

    .line 89
    .line 90
    invoke-static {p0, p1}, Lboq;->A(Ljava/io/File;Ljava/io/IOException;)Ljava/io/IOException;

    .line 91
    .line 92
    .line 93
    move-result-object p0

    .line 94
    goto :goto_0

    .line 95
    :cond_7
    invoke-static {p0, p1}, Lboq;->A(Ljava/io/File;Ljava/io/IOException;)Ljava/io/IOException;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    goto :goto_0

    .line 100
    :cond_8
    invoke-static {p0, p1}, Lboq;->A(Ljava/io/File;Ljava/io/IOException;)Ljava/io/IOException;

    .line 101
    .line 102
    .line 103
    move-result-object p0

    .line 104
    :goto_0
    return-object p0
.end method

.method public static final j(Ljava/lang/String;Ljava/lang/Exception;)Ljava/lang/Exception;
    .locals 7

    .line 1
    :try_start_0
    const-string v0, "android.os.SystemProperties"

    .line 2
    .line 3
    invoke-static {v0}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const-string v1, "get"

    .line 8
    .line 9
    const/4 v2, 0x2

    .line 10
    new-array v3, v2, [Ljava/lang/Class;

    .line 11
    .line 12
    const-class v4, Ljava/lang/String;

    .line 13
    .line 14
    const/4 v5, 0x0

    .line 15
    aput-object v4, v3, v5

    .line 16
    .line 17
    const/4 v6, 0x1

    .line 18
    aput-object v4, v3, v6

    .line 19
    .line 20
    invoke-virtual {v0, v1, v3}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    const-string v1, "getMethod(...)"

    .line 25
    .line 26
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 27
    .line 28
    .line 29
    :try_start_1
    invoke-static {}, Landroid/os/Parcel;->obtain()Landroid/os/Parcel;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    const-string v3, "obtain(...)"

    .line 34
    .line 35
    invoke-static {v1, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    invoke-static {}, Landroid/os/Process;->myUserHandle()Landroid/os/UserHandle;

    .line 39
    .line 40
    .line 41
    move-result-object v3

    .line 42
    invoke-virtual {v3, v1, v5}, Landroid/os/UserHandle;->writeToParcel(Landroid/os/Parcel;I)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {v1, v5}, Landroid/os/Parcel;->setDataPosition(I)V

    .line 46
    .line 47
    .line 48
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 49
    .line 50
    .line 51
    move-result v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 52
    goto :goto_0

    .line 53
    :catchall_0
    move v1, v5

    .line 54
    :goto_0
    :try_start_2
    const-string v3, "sys.user."

    .line 55
    .line 56
    const-string v4, ".ce_available"

    .line 57
    .line 58
    invoke-static {v1, v3, v4}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    new-array v2, v2, [Ljava/lang/Object;

    .line 63
    .line 64
    aput-object v1, v2, v5

    .line 65
    .line 66
    const-string v1, "false"

    .line 67
    .line 68
    aput-object v1, v2, v6

    .line 69
    .line 70
    const/4 v1, 0x0

    .line 71
    invoke-virtual {v0, v1, v2}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    const-string v1, "null cannot be cast to non-null type kotlin.String"

    .line 76
    .line 77
    invoke-static {v0, v1}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    check-cast v0, Ljava/lang/String;

    .line 81
    .line 82
    const-string v1, "true"

    .line 83
    .line 84
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 85
    .line 86
    .line 87
    move-result v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 88
    if-eqz v0, :cond_0

    .line 89
    .line 90
    goto :goto_2

    .line 91
    :catchall_1
    move-exception v0

    .line 92
    invoke-static {p1, v0}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 93
    .line 94
    .line 95
    :cond_0
    if-eqz p0, :cond_2

    .line 96
    .line 97
    new-instance v0, Ljava/io/File;

    .line 98
    .line 99
    const-string v1, "siblingTestFile.txt"

    .line 100
    .line 101
    invoke-direct {v0, p0, v1}, Ljava/io/File;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 102
    .line 103
    .line 104
    invoke-virtual {v0}, Ljava/io/File;->exists()Z

    .line 105
    .line 106
    .line 107
    move-result p0

    .line 108
    if-eqz p0, :cond_1

    .line 109
    .line 110
    invoke-virtual {v0}, Ljava/io/File;->delete()Z

    .line 111
    .line 112
    .line 113
    :cond_1
    :try_start_3
    invoke-virtual {v0}, Ljava/io/File;->createNewFile()Z
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_0
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 114
    .line 115
    .line 116
    goto :goto_1

    .line 117
    :catch_0
    :try_start_4
    new-instance p0, Lbuc;

    .line 118
    .line 119
    invoke-direct {p0, p1}, Lbuc;-><init>(Ljava/lang/Exception;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 120
    .line 121
    .line 122
    move-object p1, p0

    .line 123
    :goto_1
    invoke-virtual {v0}, Ljava/io/File;->delete()Z

    .line 124
    .line 125
    .line 126
    goto :goto_2

    .line 127
    :catchall_2
    move-exception p0

    .line 128
    invoke-virtual {v0}, Ljava/io/File;->delete()Z

    .line 129
    .line 130
    .line 131
    throw p0

    .line 132
    :cond_2
    :goto_2
    return-object p1
.end method

.method public static final k(Lcbd;Landroid/graphics/Matrix;)Lcbd;
    .locals 8

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x2

    .line 7
    new-array v0, v0, [F

    .line 8
    .line 9
    new-instance v1, Lcbe;

    .line 10
    .line 11
    invoke-direct {v1, v0, p1}, Lcbe;-><init>([FLandroid/graphics/Matrix;)V

    .line 12
    .line 13
    .line 14
    iget-wide v2, p0, Lcbd;->b:J

    .line 15
    .line 16
    invoke-static {v2, v3}, Lboq;->t(J)F

    .line 17
    .line 18
    .line 19
    move-result p1

    .line 20
    invoke-static {v2, v3}, Lboq;->u(J)F

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    invoke-virtual {v1, p1, v0}, Lcbe;->a(FF)J

    .line 25
    .line 26
    .line 27
    move-result-wide v2

    .line 28
    const/16 p1, 0x20

    .line 29
    .line 30
    shr-long v4, v2, p1

    .line 31
    .line 32
    const-wide v6, 0xffffffffL

    .line 33
    .line 34
    .line 35
    .line 36
    .line 37
    and-long/2addr v2, v6

    .line 38
    long-to-int p1, v2

    .line 39
    long-to-int v0, v4

    .line 40
    invoke-static {v0}, Ljava/lang/Float;->intBitsToFloat(I)F

    .line 41
    .line 42
    .line 43
    move-result v0

    .line 44
    invoke-static {p1}, Ljava/lang/Float;->intBitsToFloat(I)F

    .line 45
    .line 46
    .line 47
    move-result p1

    .line 48
    invoke-static {v0, p1}, Lazs;->a(FF)J

    .line 49
    .line 50
    .line 51
    move-result-wide v2

    .line 52
    new-instance p1, Lacvd;

    .line 53
    .line 54
    const/16 v0, 0xa

    .line 55
    .line 56
    invoke-direct {p1, v0}, Lacvd;-><init>(I)V

    .line 57
    .line 58
    .line 59
    iget-object p0, p0, Lcbd;->a:Ljava/util/List;

    .line 60
    .line 61
    invoke-interface {p0}, Ljava/util/Collection;->size()I

    .line 62
    .line 63
    .line 64
    move-result v0

    .line 65
    const/4 v4, 0x0

    .line 66
    :goto_0
    if-ge v4, v0, :cond_0

    .line 67
    .line 68
    invoke-interface {p0, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v5

    .line 72
    check-cast v5, Lcax;

    .line 73
    .line 74
    invoke-virtual {v5, v1}, Lcax;->a(Lcbe;)Lcax;

    .line 75
    .line 76
    .line 77
    move-result-object v5

    .line 78
    invoke-interface {p1, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 79
    .line 80
    .line 81
    add-int/lit8 v4, v4, 0x1

    .line 82
    .line 83
    goto :goto_0

    .line 84
    :cond_0
    invoke-virtual {p1}, Lacvd;->f()Ljava/util/List;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    new-instance p1, Lcbd;

    .line 89
    .line 90
    invoke-direct {p1, p0, v2, v3}, Lcbd;-><init>(Ljava/util/List;J)V

    .line 91
    .line 92
    .line 93
    return-object p1
.end method

.method public static final l(I)Lcbd;
    .locals 4

    .line 1
    sget v0, Lcbf;->a:F

    .line 2
    .line 3
    int-to-float v1, p0

    .line 4
    div-float/2addr v0, v1

    .line 5
    float-to-double v0, v0

    .line 6
    invoke-static {v0, v1}, Ljava/lang/Math;->cos(D)D

    .line 7
    .line 8
    .line 9
    move-result-wide v0

    .line 10
    double-to-float v0, v0

    .line 11
    new-instance v1, Lcar;

    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    const/high16 v3, 0x3f800000    # 1.0f

    .line 15
    .line 16
    invoke-direct {v1, v3, v2}, Lcar;-><init>(FF)V

    .line 17
    .line 18
    .line 19
    div-float/2addr v3, v0

    .line 20
    const/4 v0, 0x0

    .line 21
    invoke-static {p0, v3, v1, v0}, Lboq;->q(IFLcar;Ljava/util/List;)Lcbd;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    return-object p0
.end method

.method public static final m(FLcar;Ljava/util/List;)Lcbd;
    .locals 5

    .line 1
    const/high16 v0, 0x40000000    # 2.0f

    .line 2
    .line 3
    div-float/2addr p0, v0

    .line 4
    const/4 v0, 0x0

    .line 5
    add-float v1, p0, v0

    .line 6
    .line 7
    neg-float p0, p0

    .line 8
    const/16 v2, 0x8

    .line 9
    .line 10
    new-array v2, v2, [F

    .line 11
    .line 12
    const/4 v3, 0x0

    .line 13
    aput v1, v2, v3

    .line 14
    .line 15
    const/4 v3, 0x1

    .line 16
    const/high16 v4, 0x3f000000    # 0.5f

    .line 17
    .line 18
    aput v4, v2, v3

    .line 19
    .line 20
    const/4 v3, 0x2

    .line 21
    aput p0, v2, v3

    .line 22
    .line 23
    const/4 v3, 0x3

    .line 24
    aput v4, v2, v3

    .line 25
    .line 26
    const/4 v3, 0x4

    .line 27
    aput p0, v2, v3

    .line 28
    .line 29
    const/4 p0, 0x5

    .line 30
    const/high16 v3, -0x41000000    # -0.5f

    .line 31
    .line 32
    aput v3, v2, p0

    .line 33
    .line 34
    const/4 p0, 0x6

    .line 35
    aput v1, v2, p0

    .line 36
    .line 37
    const/4 p0, 0x7

    .line 38
    aput v3, v2, p0

    .line 39
    .line 40
    invoke-static {v2, p1, p2, v0, v0}, Lboq;->p([FLcar;Ljava/util/List;FF)Lcbd;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    return-object p0
.end method

.method public static final n(IFLcar;)Lcbd;
    .locals 10

    .line 1
    const/4 v0, 0x0

    .line 2
    cmpg-float v1, p1, v0

    .line 3
    .line 4
    if-lez v1, :cond_2

    .line 5
    .line 6
    const/high16 v1, 0x3f800000    # 1.0f

    .line 7
    .line 8
    cmpl-float v2, p1, v1

    .line 9
    .line 10
    if-gez v2, :cond_1

    .line 11
    .line 12
    shl-int/lit8 v2, p0, 0x2

    .line 13
    .line 14
    new-array v2, v2, [F

    .line 15
    .line 16
    const/4 v3, 0x0

    .line 17
    move v4, v3

    .line 18
    :goto_0
    if-ge v3, p0, :cond_0

    .line 19
    .line 20
    sget v5, Lcbf;->a:F

    .line 21
    .line 22
    int-to-float v6, p0

    .line 23
    div-float/2addr v5, v6

    .line 24
    add-float v6, v5, v5

    .line 25
    .line 26
    int-to-float v7, v3

    .line 27
    mul-float/2addr v6, v7

    .line 28
    invoke-static {v1, v6}, Lcbf;->d(FF)J

    .line 29
    .line 30
    .line 31
    move-result-wide v6

    .line 32
    add-int/lit8 v8, v4, 0x1

    .line 33
    .line 34
    invoke-static {v6, v7}, Lboq;->t(J)F

    .line 35
    .line 36
    .line 37
    move-result v9

    .line 38
    add-float/2addr v9, v0

    .line 39
    aput v9, v2, v4

    .line 40
    .line 41
    invoke-static {v6, v7}, Lboq;->u(J)F

    .line 42
    .line 43
    .line 44
    move-result v6

    .line 45
    add-float/2addr v6, v0

    .line 46
    aput v6, v2, v8

    .line 47
    .line 48
    shl-int/lit8 v6, v3, 0x1

    .line 49
    .line 50
    add-int/lit8 v6, v6, 0x1

    .line 51
    .line 52
    int-to-float v6, v6

    .line 53
    mul-float/2addr v5, v6

    .line 54
    invoke-static {p1, v5}, Lcbf;->d(FF)J

    .line 55
    .line 56
    .line 57
    move-result-wide v5

    .line 58
    invoke-static {v5, v6}, Lboq;->t(J)F

    .line 59
    .line 60
    .line 61
    move-result v7

    .line 62
    add-int/lit8 v8, v4, 0x2

    .line 63
    .line 64
    add-float/2addr v7, v0

    .line 65
    aput v7, v2, v8

    .line 66
    .line 67
    invoke-static {v5, v6}, Lboq;->u(J)F

    .line 68
    .line 69
    .line 70
    move-result v5

    .line 71
    add-int/lit8 v6, v4, 0x3

    .line 72
    .line 73
    add-float/2addr v5, v0

    .line 74
    aput v5, v2, v6

    .line 75
    .line 76
    add-int/lit8 v4, v4, 0x4

    .line 77
    .line 78
    add-int/lit8 v3, v3, 0x1

    .line 79
    .line 80
    goto :goto_0

    .line 81
    :cond_0
    const/4 p0, 0x0

    .line 82
    invoke-static {v2, p2, p0, v0, v0}, Lboq;->p([FLcar;Ljava/util/List;FF)Lcbd;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    return-object p0

    .line 87
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 88
    .line 89
    const-string p1, "innerRadius must be less than radius"

    .line 90
    .line 91
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    throw p0

    .line 95
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 96
    .line 97
    const-string p1, "Star radii must both be greater than 0"

    .line 98
    .line 99
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    throw p0
.end method

.method public static final o([F)J
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    const/4 v1, 0x0

    .line 3
    move v2, v1

    .line 4
    :goto_0
    array-length v3, p0

    .line 5
    if-ge v0, v3, :cond_0

    .line 6
    .line 7
    add-int/lit8 v3, v0, 0x1

    .line 8
    .line 9
    aget v4, p0, v0

    .line 10
    .line 11
    add-float/2addr v1, v4

    .line 12
    add-int/lit8 v0, v0, 0x2

    .line 13
    .line 14
    aget v3, p0, v3

    .line 15
    .line 16
    add-float/2addr v2, v3

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    shr-int/lit8 v3, v3, 0x1

    .line 19
    .line 20
    int-to-float p0, v3

    .line 21
    div-float/2addr v1, p0

    .line 22
    div-float/2addr v2, p0

    .line 23
    invoke-static {v1, v2}, Lazs;->a(FF)J

    .line 24
    .line 25
    .line 26
    move-result-wide v0

    .line 27
    return-wide v0
.end method

.method public static final p([FLcar;Ljava/util/List;FF)Lcbd;
    .locals 33

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    array-length v2, v0

    .line 6
    const/4 v3, 0x6

    .line 7
    if-lt v2, v3, :cond_16

    .line 8
    .line 9
    and-int/lit8 v3, v2, 0x1

    .line 10
    .line 11
    const/4 v4, 0x1

    .line 12
    if-eq v3, v4, :cond_15

    .line 13
    .line 14
    if-eqz v1, :cond_0

    .line 15
    .line 16
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 17
    .line 18
    .line 19
    move-result v3

    .line 20
    shl-int/2addr v3, v4

    .line 21
    if-eq v3, v2, :cond_0

    .line 22
    .line 23
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 24
    .line 25
    const-string v1, "perVertexRounding list should be either null or the same size as the number of vertices (vertices.size / 2)"

    .line 26
    .line 27
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    throw v0

    .line 31
    :cond_0
    new-instance v3, Ljava/util/ArrayList;

    .line 32
    .line 33
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 34
    .line 35
    .line 36
    shr-int/2addr v2, v4

    .line 37
    new-instance v5, Ljava/util/ArrayList;

    .line 38
    .line 39
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 40
    .line 41
    .line 42
    const/4 v6, 0x0

    .line 43
    move v7, v6

    .line 44
    :goto_0
    if-ge v7, v2, :cond_2

    .line 45
    .line 46
    if-eqz v1, :cond_1

    .line 47
    .line 48
    invoke-interface {v1, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v8

    .line 52
    check-cast v8, Lcar;

    .line 53
    .line 54
    if-eqz v8, :cond_1

    .line 55
    .line 56
    move-object v15, v8

    .line 57
    goto :goto_1

    .line 58
    :cond_1
    move-object/from16 v15, p1

    .line 59
    .line 60
    :goto_1
    add-int v8, v7, v2

    .line 61
    .line 62
    add-int/lit8 v8, v8, -0x1

    .line 63
    .line 64
    rem-int/2addr v8, v2

    .line 65
    add-int/lit8 v16, v7, 0x1

    .line 66
    .line 67
    rem-int v9, v16, v2

    .line 68
    .line 69
    shl-int/2addr v8, v4

    .line 70
    move v10, v8

    .line 71
    new-instance v8, Lcbc;

    .line 72
    .line 73
    aget v11, v0, v10

    .line 74
    .line 75
    add-int/2addr v10, v4

    .line 76
    aget v10, v0, v10

    .line 77
    .line 78
    invoke-static {v11, v10}, Lazs;->a(FF)J

    .line 79
    .line 80
    .line 81
    move-result-wide v10

    .line 82
    shl-int/lit8 v7, v7, 0x1

    .line 83
    .line 84
    aget v12, v0, v7

    .line 85
    .line 86
    add-int/2addr v7, v4

    .line 87
    aget v7, v0, v7

    .line 88
    .line 89
    invoke-static {v12, v7}, Lazs;->a(FF)J

    .line 90
    .line 91
    .line 92
    move-result-wide v12

    .line 93
    shl-int/2addr v9, v4

    .line 94
    aget v7, v0, v9

    .line 95
    .line 96
    add-int/2addr v9, v4

    .line 97
    aget v9, v0, v9

    .line 98
    .line 99
    invoke-static {v7, v9}, Lazs;->a(FF)J

    .line 100
    .line 101
    .line 102
    move-result-wide v17

    .line 103
    move-wide v9, v10

    .line 104
    move-wide v11, v12

    .line 105
    move-wide/from16 v13, v17

    .line 106
    .line 107
    invoke-direct/range {v8 .. v15}, Lcbc;-><init>(JJJLcar;)V

    .line 108
    .line 109
    .line 110
    invoke-interface {v5, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 111
    .line 112
    .line 113
    move/from16 v7, v16

    .line 114
    .line 115
    goto :goto_0

    .line 116
    :cond_2
    invoke-static {v6, v2}, Lacyo;->A(II)Laczp;

    .line 117
    .line 118
    .line 119
    move-result-object v1

    .line 120
    new-instance v7, Ljava/util/ArrayList;

    .line 121
    .line 122
    const/16 v8, 0xa

    .line 123
    .line 124
    invoke-static {v1, v8}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 125
    .line 126
    .line 127
    move-result v9

    .line 128
    invoke-direct {v7, v9}, Ljava/util/ArrayList;-><init>(I)V

    .line 129
    .line 130
    .line 131
    invoke-virtual {v1}, Laczn;->b()Lacuu;

    .line 132
    .line 133
    .line 134
    move-result-object v1

    .line 135
    :goto_2
    move-object v9, v1

    .line 136
    check-cast v9, Laczo;

    .line 137
    .line 138
    iget-boolean v9, v9, Laczo;->a:Z

    .line 139
    .line 140
    const/4 v10, 0x0

    .line 141
    const/high16 v11, 0x3f800000    # 1.0f

    .line 142
    .line 143
    if-eqz v9, :cond_5

    .line 144
    .line 145
    invoke-virtual {v1}, Lacuu;->a()I

    .line 146
    .line 147
    .line 148
    move-result v9

    .line 149
    invoke-interface {v5, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object v12

    .line 153
    check-cast v12, Lcbc;

    .line 154
    .line 155
    iget v12, v12, Lcbc;->g:F

    .line 156
    .line 157
    add-int/lit8 v13, v9, 0x1

    .line 158
    .line 159
    rem-int/2addr v13, v2

    .line 160
    invoke-interface {v5, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 161
    .line 162
    .line 163
    move-result-object v14

    .line 164
    check-cast v14, Lcbc;

    .line 165
    .line 166
    iget v14, v14, Lcbc;->g:F

    .line 167
    .line 168
    add-float/2addr v12, v14

    .line 169
    invoke-interface {v5, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 170
    .line 171
    .line 172
    move-result-object v14

    .line 173
    check-cast v14, Lcbc;

    .line 174
    .line 175
    invoke-virtual {v14}, Lcbc;->b()F

    .line 176
    .line 177
    .line 178
    move-result v14

    .line 179
    invoke-interface {v5, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 180
    .line 181
    .line 182
    move-result-object v15

    .line 183
    check-cast v15, Lcbc;

    .line 184
    .line 185
    invoke-virtual {v15}, Lcbc;->b()F

    .line 186
    .line 187
    .line 188
    move-result v15

    .line 189
    add-float/2addr v14, v15

    .line 190
    shl-int/2addr v9, v4

    .line 191
    aget v15, v0, v9

    .line 192
    .line 193
    add-int/2addr v9, v4

    .line 194
    aget v9, v0, v9

    .line 195
    .line 196
    shl-int/2addr v13, v4

    .line 197
    aget v16, v0, v13

    .line 198
    .line 199
    add-int/2addr v13, v4

    .line 200
    aget v13, v0, v13

    .line 201
    .line 202
    sub-float v15, v15, v16

    .line 203
    .line 204
    sub-float/2addr v9, v13

    .line 205
    invoke-static {v15, v9}, Lcbf;->a(FF)F

    .line 206
    .line 207
    .line 208
    move-result v9

    .line 209
    cmpl-float v13, v12, v9

    .line 210
    .line 211
    if-lez v13, :cond_3

    .line 212
    .line 213
    div-float/2addr v9, v12

    .line 214
    invoke-static {v9}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 215
    .line 216
    .line 217
    move-result-object v9

    .line 218
    invoke-static {v10}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 219
    .line 220
    .line 221
    move-result-object v10

    .line 222
    new-instance v11, Lactk;

    .line 223
    .line 224
    invoke-direct {v11, v9, v10}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 225
    .line 226
    .line 227
    goto :goto_3

    .line 228
    :cond_3
    cmpl-float v10, v14, v9

    .line 229
    .line 230
    if-lez v10, :cond_4

    .line 231
    .line 232
    invoke-static {v11}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 233
    .line 234
    .line 235
    move-result-object v10

    .line 236
    sub-float/2addr v9, v12

    .line 237
    sub-float/2addr v14, v12

    .line 238
    div-float/2addr v9, v14

    .line 239
    invoke-static {v9}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 240
    .line 241
    .line 242
    move-result-object v9

    .line 243
    new-instance v11, Lactk;

    .line 244
    .line 245
    invoke-direct {v11, v10, v9}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 246
    .line 247
    .line 248
    goto :goto_3

    .line 249
    :cond_4
    invoke-static {v11}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 250
    .line 251
    .line 252
    move-result-object v9

    .line 253
    new-instance v11, Lactk;

    .line 254
    .line 255
    invoke-direct {v11, v9, v9}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 256
    .line 257
    .line 258
    :goto_3
    invoke-interface {v7, v11}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 259
    .line 260
    .line 261
    goto :goto_2

    .line 262
    :cond_5
    move v1, v6

    .line 263
    :goto_4
    const/4 v9, 0x2

    .line 264
    if-ge v1, v2, :cond_b

    .line 265
    .line 266
    new-instance v12, Lazt;

    .line 267
    .line 268
    invoke-direct {v12, v9}, Lazt;-><init>(I)V

    .line 269
    .line 270
    .line 271
    move v13, v6

    .line 272
    :goto_5
    if-ge v13, v9, :cond_6

    .line 273
    .line 274
    add-int v14, v1, v2

    .line 275
    .line 276
    add-int/lit8 v14, v14, -0x1

    .line 277
    .line 278
    add-int/2addr v14, v13

    .line 279
    rem-int/2addr v14, v2

    .line 280
    invoke-interface {v7, v14}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 281
    .line 282
    .line 283
    move-result-object v14

    .line 284
    check-cast v14, Lactk;

    .line 285
    .line 286
    iget-object v15, v14, Lactk;->a:Ljava/lang/Object;

    .line 287
    .line 288
    check-cast v15, Ljava/lang/Number;

    .line 289
    .line 290
    invoke-virtual {v15}, Ljava/lang/Number;->floatValue()F

    .line 291
    .line 292
    .line 293
    move-result v15

    .line 294
    iget-object v14, v14, Lactk;->b:Ljava/lang/Object;

    .line 295
    .line 296
    check-cast v14, Ljava/lang/Number;

    .line 297
    .line 298
    invoke-virtual {v14}, Ljava/lang/Number;->floatValue()F

    .line 299
    .line 300
    .line 301
    move-result v14

    .line 302
    invoke-interface {v5, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 303
    .line 304
    .line 305
    move-result-object v16

    .line 306
    move/from16 p1, v10

    .line 307
    .line 308
    move-object/from16 v10, v16

    .line 309
    .line 310
    check-cast v10, Lcbc;

    .line 311
    .line 312
    iget v10, v10, Lcbc;->g:F

    .line 313
    .line 314
    mul-float/2addr v10, v15

    .line 315
    invoke-interface {v5, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 316
    .line 317
    .line 318
    move-result-object v15

    .line 319
    check-cast v15, Lcbc;

    .line 320
    .line 321
    invoke-virtual {v15}, Lcbc;->b()F

    .line 322
    .line 323
    .line 324
    move-result v15

    .line 325
    invoke-interface {v5, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 326
    .line 327
    .line 328
    move-result-object v16

    .line 329
    move/from16 p2, v11

    .line 330
    .line 331
    move-object/from16 v11, v16

    .line 332
    .line 333
    check-cast v11, Lcbc;

    .line 334
    .line 335
    iget v11, v11, Lcbc;->g:F

    .line 336
    .line 337
    sub-float/2addr v15, v11

    .line 338
    mul-float/2addr v15, v14

    .line 339
    add-float/2addr v10, v15

    .line 340
    invoke-virtual {v12, v10}, Lazt;->c(F)V

    .line 341
    .line 342
    .line 343
    add-int/lit8 v13, v13, 0x1

    .line 344
    .line 345
    move/from16 v10, p1

    .line 346
    .line 347
    move/from16 v11, p2

    .line 348
    .line 349
    goto :goto_5

    .line 350
    :cond_6
    move/from16 p1, v10

    .line 351
    .line 352
    move/from16 p2, v11

    .line 353
    .line 354
    invoke-interface {v5, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 355
    .line 356
    .line 357
    move-result-object v10

    .line 358
    check-cast v10, Lcbc;

    .line 359
    .line 360
    invoke-virtual {v12, v6}, Lazt;->a(I)F

    .line 361
    .line 362
    .line 363
    move-result v11

    .line 364
    invoke-virtual {v12, v4}, Lazt;->a(I)F

    .line 365
    .line 366
    .line 367
    move-result v12

    .line 368
    invoke-static {v11, v12}, Ljava/lang/Math;->min(FF)F

    .line 369
    .line 370
    .line 371
    move-result v13

    .line 372
    iget v14, v10, Lcbc;->g:F

    .line 373
    .line 374
    const v15, 0x38d1b717    # 1.0E-4f

    .line 375
    .line 376
    .line 377
    cmpg-float v16, v14, v15

    .line 378
    .line 379
    if-ltz v16, :cond_9

    .line 380
    .line 381
    cmpg-float v16, v13, v15

    .line 382
    .line 383
    if-ltz v16, :cond_9

    .line 384
    .line 385
    move/from16 v16, v4

    .line 386
    .line 387
    iget v4, v10, Lcbc;->f:F

    .line 388
    .line 389
    cmpg-float v15, v4, v15

    .line 390
    .line 391
    if-ltz v15, :cond_a

    .line 392
    .line 393
    invoke-static {v13, v14}, Ljava/lang/Math;->min(FF)F

    .line 394
    .line 395
    .line 396
    move-result v13

    .line 397
    invoke-virtual {v10, v11}, Lcbc;->a(F)F

    .line 398
    .line 399
    .line 400
    move-result v18

    .line 401
    invoke-virtual {v10, v12}, Lcbc;->a(F)F

    .line 402
    .line 403
    .line 404
    move-result v11

    .line 405
    mul-float/2addr v4, v13

    .line 406
    div-float v29, v4, v14

    .line 407
    .line 408
    mul-float v4, v13, v13

    .line 409
    .line 410
    sget v12, Lcbf;->a:F

    .line 411
    .line 412
    mul-float v12, v29, v29

    .line 413
    .line 414
    add-float/2addr v12, v4

    .line 415
    float-to-double v14, v12

    .line 416
    invoke-static {v14, v15}, Ljava/lang/Math;->sqrt(D)D

    .line 417
    .line 418
    .line 419
    move-result-wide v14

    .line 420
    double-to-float v4, v14

    .line 421
    iget-wide v14, v10, Lcbc;->b:J

    .line 422
    .line 423
    move v12, v6

    .line 424
    move-object/from16 v30, v7

    .line 425
    .line 426
    iget-wide v6, v10, Lcbc;->d:J

    .line 427
    .line 428
    move/from16 v31, v9

    .line 429
    .line 430
    iget-wide v8, v10, Lcbc;->e:J

    .line 431
    .line 432
    move/from16 v32, v12

    .line 433
    .line 434
    move/from16 v17, v13

    .line 435
    .line 436
    invoke-static {v6, v7, v8, v9}, Lboq;->y(JJ)J

    .line 437
    .line 438
    .line 439
    move-result-wide v12

    .line 440
    const/high16 v0, 0x40000000    # 2.0f

    .line 441
    .line 442
    invoke-static {v12, v13, v0}, Lboq;->v(JF)J

    .line 443
    .line 444
    .line 445
    move-result-wide v12

    .line 446
    invoke-static {v12, v13}, Lboq;->w(J)J

    .line 447
    .line 448
    .line 449
    move-result-wide v12

    .line 450
    invoke-static {v12, v13, v4}, Lboq;->z(JF)J

    .line 451
    .line 452
    .line 453
    move-result-wide v12

    .line 454
    invoke-static {v14, v15, v12, v13}, Lboq;->y(JJ)J

    .line 455
    .line 456
    .line 457
    move-result-wide v12

    .line 458
    iput-wide v12, v10, Lcbc;->h:J

    .line 459
    .line 460
    move/from16 v0, v17

    .line 461
    .line 462
    invoke-static {v6, v7, v0}, Lboq;->z(JF)J

    .line 463
    .line 464
    .line 465
    move-result-wide v6

    .line 466
    invoke-static {v14, v15, v6, v7}, Lboq;->y(JJ)J

    .line 467
    .line 468
    .line 469
    move-result-wide v23

    .line 470
    invoke-static {v8, v9, v0}, Lboq;->z(JF)J

    .line 471
    .line 472
    .line 473
    move-result-wide v6

    .line 474
    invoke-static {v14, v15, v6, v7}, Lboq;->y(JJ)J

    .line 475
    .line 476
    .line 477
    move-result-wide v25

    .line 478
    iget-wide v6, v10, Lcbc;->a:J

    .line 479
    .line 480
    iget-wide v8, v10, Lcbc;->h:J

    .line 481
    .line 482
    move-wide/from16 v21, v6

    .line 483
    .line 484
    move-wide/from16 v27, v8

    .line 485
    .line 486
    move-wide/from16 v19, v14

    .line 487
    .line 488
    invoke-static/range {v17 .. v29}, Lcbc;->c(FFJJJJJF)Lcas;

    .line 489
    .line 490
    .line 491
    move-result-object v0

    .line 492
    iget-wide v6, v10, Lcbc;->c:J

    .line 493
    .line 494
    iget-wide v8, v10, Lcbc;->h:J

    .line 495
    .line 496
    move-wide/from16 v21, v25

    .line 497
    .line 498
    move-wide/from16 v25, v23

    .line 499
    .line 500
    move-wide/from16 v23, v21

    .line 501
    .line 502
    move-wide/from16 v21, v6

    .line 503
    .line 504
    move-wide/from16 v27, v8

    .line 505
    .line 506
    move/from16 v18, v11

    .line 507
    .line 508
    invoke-static/range {v17 .. v29}, Lcbc;->c(FFJJJJJF)Lcas;

    .line 509
    .line 510
    .line 511
    move-result-object v4

    .line 512
    invoke-virtual {v4}, Lcas;->c()F

    .line 513
    .line 514
    .line 515
    move-result v17

    .line 516
    invoke-virtual {v4}, Lcas;->d()F

    .line 517
    .line 518
    .line 519
    move-result v18

    .line 520
    invoke-virtual {v4}, Lcas;->g()F

    .line 521
    .line 522
    .line 523
    move-result v19

    .line 524
    invoke-virtual {v4}, Lcas;->h()F

    .line 525
    .line 526
    .line 527
    move-result v20

    .line 528
    invoke-virtual {v4}, Lcas;->e()F

    .line 529
    .line 530
    .line 531
    move-result v21

    .line 532
    invoke-virtual {v4}, Lcas;->f()F

    .line 533
    .line 534
    .line 535
    move-result v22

    .line 536
    invoke-virtual {v4}, Lcas;->a()F

    .line 537
    .line 538
    .line 539
    move-result v23

    .line 540
    invoke-virtual {v4}, Lcas;->b()F

    .line 541
    .line 542
    .line 543
    move-result v24

    .line 544
    invoke-static/range {v17 .. v24}, Lbrq;->n(FFFFFFFF)Lcas;

    .line 545
    .line 546
    .line 547
    move-result-object v4

    .line 548
    const/4 v6, 0x3

    .line 549
    new-array v6, v6, [Lcas;

    .line 550
    .line 551
    aput-object v0, v6, v32

    .line 552
    .line 553
    iget-wide v7, v10, Lcbc;->h:J

    .line 554
    .line 555
    invoke-static {v7, v8}, Lboq;->t(J)F

    .line 556
    .line 557
    .line 558
    move-result v7

    .line 559
    iget-wide v8, v10, Lcbc;->h:J

    .line 560
    .line 561
    invoke-static {v8, v9}, Lboq;->u(J)F

    .line 562
    .line 563
    .line 564
    move-result v8

    .line 565
    invoke-virtual {v0}, Lcas;->c()F

    .line 566
    .line 567
    .line 568
    move-result v9

    .line 569
    invoke-virtual {v0}, Lcas;->d()F

    .line 570
    .line 571
    .line 572
    move-result v0

    .line 573
    invoke-virtual {v4}, Lcas;->a()F

    .line 574
    .line 575
    .line 576
    move-result v10

    .line 577
    invoke-virtual {v4}, Lcas;->b()F

    .line 578
    .line 579
    .line 580
    move-result v11

    .line 581
    sub-float v12, v9, v7

    .line 582
    .line 583
    sub-float v13, v0, v8

    .line 584
    .line 585
    sub-float v7, v10, v7

    .line 586
    .line 587
    sub-float v8, v11, v8

    .line 588
    .line 589
    invoke-static {v12, v13}, Lcbf;->b(FF)J

    .line 590
    .line 591
    .line 592
    move-result-wide v14

    .line 593
    move-object/from16 v26, v4

    .line 594
    .line 595
    move-object/from16 v25, v5

    .line 596
    .line 597
    invoke-static {v7, v8}, Lcbf;->b(FF)J

    .line 598
    .line 599
    .line 600
    move-result-wide v4

    .line 601
    invoke-static {v14, v15}, Lcbf;->c(J)J

    .line 602
    .line 603
    .line 604
    move-result-wide v17

    .line 605
    invoke-static {v4, v5}, Lcbf;->c(J)J

    .line 606
    .line 607
    .line 608
    move-result-wide v19

    .line 609
    invoke-static/range {v17 .. v18}, Lboq;->t(J)F

    .line 610
    .line 611
    .line 612
    move-result v21

    .line 613
    mul-float v21, v21, v7

    .line 614
    .line 615
    invoke-static/range {v17 .. v18}, Lboq;->u(J)F

    .line 616
    .line 617
    .line 618
    move-result v7

    .line 619
    mul-float/2addr v7, v8

    .line 620
    invoke-static {v14, v15, v4, v5}, Lboq;->r(JJ)F

    .line 621
    .line 622
    .line 623
    move-result v4

    .line 624
    const v5, 0x3f7fbe77    # 0.999f

    .line 625
    .line 626
    .line 627
    cmpl-float v5, v4, v5

    .line 628
    .line 629
    if-lez v5, :cond_7

    .line 630
    .line 631
    invoke-static {v9, v0, v10, v11}, Lbqi;->c(FFFF)Lcas;

    .line 632
    .line 633
    .line 634
    move-result-object v0

    .line 635
    goto :goto_7

    .line 636
    :cond_7
    add-float v21, v21, v7

    .line 637
    .line 638
    invoke-static {v12, v13}, Lcbf;->a(FF)F

    .line 639
    .line 640
    .line 641
    move-result v5

    .line 642
    const/high16 v7, 0x40800000    # 4.0f

    .line 643
    .line 644
    mul-float/2addr v5, v7

    .line 645
    sub-float v7, p2, v4

    .line 646
    .line 647
    add-float v8, v7, v7

    .line 648
    .line 649
    float-to-double v12, v8

    .line 650
    invoke-static {v12, v13}, Ljava/lang/Math;->sqrt(D)D

    .line 651
    .line 652
    .line 653
    move-result-wide v12

    .line 654
    double-to-float v8, v12

    .line 655
    mul-float/2addr v4, v4

    .line 656
    sub-float v4, p2, v4

    .line 657
    .line 658
    float-to-double v12, v4

    .line 659
    invoke-static {v12, v13}, Ljava/lang/Math;->sqrt(D)D

    .line 660
    .line 661
    .line 662
    move-result-wide v12

    .line 663
    double-to-float v4, v12

    .line 664
    cmpl-float v12, v21, p1

    .line 665
    .line 666
    if-ltz v12, :cond_8

    .line 667
    .line 668
    move/from16 v12, p2

    .line 669
    .line 670
    goto :goto_6

    .line 671
    :cond_8
    const/high16 v12, -0x40800000    # -1.0f

    .line 672
    .line 673
    :goto_6
    const/high16 v13, 0x40400000    # 3.0f

    .line 674
    .line 675
    div-float/2addr v5, v13

    .line 676
    invoke-static/range {v17 .. v18}, Lboq;->t(J)F

    .line 677
    .line 678
    .line 679
    move-result v13

    .line 680
    sub-float/2addr v8, v4

    .line 681
    mul-float/2addr v5, v8

    .line 682
    div-float/2addr v5, v7

    .line 683
    mul-float/2addr v5, v12

    .line 684
    mul-float/2addr v13, v5

    .line 685
    add-float/2addr v13, v9

    .line 686
    invoke-static/range {v17 .. v18}, Lboq;->u(J)F

    .line 687
    .line 688
    .line 689
    move-result v4

    .line 690
    mul-float/2addr v4, v5

    .line 691
    add-float/2addr v4, v0

    .line 692
    invoke-static/range {v19 .. v20}, Lboq;->t(J)F

    .line 693
    .line 694
    .line 695
    move-result v7

    .line 696
    mul-float/2addr v7, v5

    .line 697
    sub-float v21, v10, v7

    .line 698
    .line 699
    invoke-static/range {v19 .. v20}, Lboq;->u(J)F

    .line 700
    .line 701
    .line 702
    move-result v7

    .line 703
    mul-float/2addr v7, v5

    .line 704
    sub-float v22, v11, v7

    .line 705
    .line 706
    move/from16 v18, v0

    .line 707
    .line 708
    move/from16 v20, v4

    .line 709
    .line 710
    move/from16 v17, v9

    .line 711
    .line 712
    move/from16 v23, v10

    .line 713
    .line 714
    move/from16 v24, v11

    .line 715
    .line 716
    move/from16 v19, v13

    .line 717
    .line 718
    invoke-static/range {v17 .. v24}, Lbrq;->n(FFFFFFFF)Lcas;

    .line 719
    .line 720
    .line 721
    move-result-object v0

    .line 722
    :goto_7
    aput-object v0, v6, v16

    .line 723
    .line 724
    aput-object v26, v6, v31

    .line 725
    .line 726
    invoke-static {v6}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 727
    .line 728
    .line 729
    move-result-object v0

    .line 730
    goto :goto_8

    .line 731
    :cond_9
    move/from16 v16, v4

    .line 732
    .line 733
    :cond_a
    move-object/from16 v25, v5

    .line 734
    .line 735
    move/from16 v32, v6

    .line 736
    .line 737
    move-object/from16 v30, v7

    .line 738
    .line 739
    iget-wide v4, v10, Lcbc;->b:J

    .line 740
    .line 741
    iput-wide v4, v10, Lcbc;->h:J

    .line 742
    .line 743
    invoke-static {v4, v5}, Lboq;->t(J)F

    .line 744
    .line 745
    .line 746
    move-result v0

    .line 747
    invoke-static {v4, v5}, Lboq;->u(J)F

    .line 748
    .line 749
    .line 750
    move-result v6

    .line 751
    invoke-static {v4, v5}, Lboq;->t(J)F

    .line 752
    .line 753
    .line 754
    move-result v7

    .line 755
    invoke-static {v4, v5}, Lboq;->u(J)F

    .line 756
    .line 757
    .line 758
    move-result v4

    .line 759
    invoke-static {v0, v6, v7, v4}, Lbqi;->c(FFFF)Lcas;

    .line 760
    .line 761
    .line 762
    move-result-object v0

    .line 763
    invoke-static {v0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 764
    .line 765
    .line 766
    move-result-object v0

    .line 767
    :goto_8
    invoke-interface {v3, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 768
    .line 769
    .line 770
    add-int/lit8 v1, v1, 0x1

    .line 771
    .line 772
    move/from16 v10, p1

    .line 773
    .line 774
    move/from16 v11, p2

    .line 775
    .line 776
    move/from16 v4, v16

    .line 777
    .line 778
    move-object/from16 v5, v25

    .line 779
    .line 780
    move-object/from16 v7, v30

    .line 781
    .line 782
    move/from16 v6, v32

    .line 783
    .line 784
    goto/16 :goto_4

    .line 785
    .line 786
    :cond_b
    move/from16 v16, v4

    .line 787
    .line 788
    move/from16 v32, v6

    .line 789
    .line 790
    move/from16 v31, v9

    .line 791
    .line 792
    move/from16 p1, v10

    .line 793
    .line 794
    new-instance v0, Ljava/util/ArrayList;

    .line 795
    .line 796
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 797
    .line 798
    .line 799
    move/from16 v1, v32

    .line 800
    .line 801
    :goto_9
    if-ge v1, v2, :cond_d

    .line 802
    .line 803
    add-int v4, v1, v2

    .line 804
    .line 805
    add-int/lit8 v4, v4, -0x1

    .line 806
    .line 807
    add-int/lit8 v5, v1, 0x1

    .line 808
    .line 809
    shl-int/lit8 v6, v1, 0x1

    .line 810
    .line 811
    aget v7, p0, v6

    .line 812
    .line 813
    add-int/lit8 v6, v6, 0x1

    .line 814
    .line 815
    aget v6, p0, v6

    .line 816
    .line 817
    invoke-static {v7, v6}, Lazs;->a(FF)J

    .line 818
    .line 819
    .line 820
    move-result-wide v6

    .line 821
    rem-int/2addr v4, v2

    .line 822
    shl-int/lit8 v4, v4, 0x1

    .line 823
    .line 824
    aget v8, p0, v4

    .line 825
    .line 826
    add-int/lit8 v4, v4, 0x1

    .line 827
    .line 828
    aget v4, p0, v4

    .line 829
    .line 830
    invoke-static {v8, v4}, Lazs;->a(FF)J

    .line 831
    .line 832
    .line 833
    move-result-wide v8

    .line 834
    rem-int v4, v5, v2

    .line 835
    .line 836
    shl-int/lit8 v10, v4, 0x1

    .line 837
    .line 838
    aget v11, p0, v10

    .line 839
    .line 840
    add-int/lit8 v10, v10, 0x1

    .line 841
    .line 842
    aget v10, p0, v10

    .line 843
    .line 844
    invoke-static {v11, v10}, Lazs;->a(FF)J

    .line 845
    .line 846
    .line 847
    move-result-wide v10

    .line 848
    sget v12, Lcbf;->a:F

    .line 849
    .line 850
    invoke-static {v6, v7, v8, v9}, Lboq;->x(JJ)J

    .line 851
    .line 852
    .line 853
    move-result-wide v8

    .line 854
    invoke-static {v10, v11, v6, v7}, Lboq;->x(JJ)J

    .line 855
    .line 856
    .line 857
    move-result-wide v6

    .line 858
    invoke-static {v8, v9}, Lboq;->t(J)F

    .line 859
    .line 860
    .line 861
    move-result v10

    .line 862
    invoke-static {v6, v7}, Lboq;->u(J)F

    .line 863
    .line 864
    .line 865
    move-result v11

    .line 866
    mul-float/2addr v10, v11

    .line 867
    invoke-static {v8, v9}, Lboq;->u(J)F

    .line 868
    .line 869
    .line 870
    move-result v8

    .line 871
    invoke-static {v6, v7}, Lboq;->t(J)F

    .line 872
    .line 873
    .line 874
    move-result v6

    .line 875
    mul-float/2addr v8, v6

    .line 876
    sub-float/2addr v10, v8

    .line 877
    cmpl-float v6, v10, p1

    .line 878
    .line 879
    if-lez v6, :cond_c

    .line 880
    .line 881
    move/from16 v6, v16

    .line 882
    .line 883
    goto :goto_a

    .line 884
    :cond_c
    move/from16 v6, v32

    .line 885
    .line 886
    :goto_a
    new-instance v7, Lcav;

    .line 887
    .line 888
    invoke-interface {v3, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 889
    .line 890
    .line 891
    move-result-object v8

    .line 892
    check-cast v8, Ljava/util/List;

    .line 893
    .line 894
    invoke-direct {v7, v8, v6}, Lcav;-><init>(Ljava/util/List;Z)V

    .line 895
    .line 896
    .line 897
    invoke-interface {v0, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 898
    .line 899
    .line 900
    new-instance v6, Lcaw;

    .line 901
    .line 902
    invoke-interface {v3, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 903
    .line 904
    .line 905
    move-result-object v7

    .line 906
    check-cast v7, Ljava/util/List;

    .line 907
    .line 908
    invoke-static {v7}, Lzws;->aQ(Ljava/util/List;)Ljava/lang/Object;

    .line 909
    .line 910
    .line 911
    move-result-object v7

    .line 912
    check-cast v7, Lcas;

    .line 913
    .line 914
    invoke-virtual {v7}, Lcas;->c()F

    .line 915
    .line 916
    .line 917
    move-result v7

    .line 918
    invoke-interface {v3, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 919
    .line 920
    .line 921
    move-result-object v1

    .line 922
    check-cast v1, Ljava/util/List;

    .line 923
    .line 924
    invoke-static {v1}, Lzws;->aQ(Ljava/util/List;)Ljava/lang/Object;

    .line 925
    .line 926
    .line 927
    move-result-object v1

    .line 928
    check-cast v1, Lcas;

    .line 929
    .line 930
    invoke-virtual {v1}, Lcas;->d()F

    .line 931
    .line 932
    .line 933
    move-result v1

    .line 934
    invoke-interface {v3, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 935
    .line 936
    .line 937
    move-result-object v8

    .line 938
    check-cast v8, Ljava/util/List;

    .line 939
    .line 940
    invoke-static {v8}, Lzws;->aM(Ljava/util/List;)Ljava/lang/Object;

    .line 941
    .line 942
    .line 943
    move-result-object v8

    .line 944
    check-cast v8, Lcas;

    .line 945
    .line 946
    invoke-virtual {v8}, Lcas;->a()F

    .line 947
    .line 948
    .line 949
    move-result v8

    .line 950
    invoke-interface {v3, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 951
    .line 952
    .line 953
    move-result-object v4

    .line 954
    check-cast v4, Ljava/util/List;

    .line 955
    .line 956
    invoke-static {v4}, Lzws;->aM(Ljava/util/List;)Ljava/lang/Object;

    .line 957
    .line 958
    .line 959
    move-result-object v4

    .line 960
    check-cast v4, Lcas;

    .line 961
    .line 962
    invoke-virtual {v4}, Lcas;->b()F

    .line 963
    .line 964
    .line 965
    move-result v4

    .line 966
    invoke-static {v7, v1, v8, v4}, Lbqi;->c(FFFF)Lcas;

    .line 967
    .line 968
    .line 969
    move-result-object v1

    .line 970
    invoke-static {v1}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 971
    .line 972
    .line 973
    move-result-object v1

    .line 974
    invoke-direct {v6, v1}, Lcaw;-><init>(Ljava/util/List;)V

    .line 975
    .line 976
    .line 977
    invoke-interface {v0, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 978
    .line 979
    .line 980
    move v1, v5

    .line 981
    goto/16 :goto_9

    .line 982
    .line 983
    :cond_d
    const/4 v1, 0x1

    .line 984
    cmpg-float v2, p3, v1

    .line 985
    .line 986
    if-eqz v2, :cond_e

    .line 987
    .line 988
    cmpg-float v1, p4, v1

    .line 989
    .line 990
    if-nez v1, :cond_f

    .line 991
    .line 992
    :cond_e
    invoke-static/range {p0 .. p0}, Lboq;->o([F)J

    .line 993
    .line 994
    .line 995
    move-result-wide v1

    .line 996
    goto :goto_b

    .line 997
    :cond_f
    invoke-static/range {p3 .. p4}, Lazs;->a(FF)J

    .line 998
    .line 999
    .line 1000
    move-result-wide v1

    .line 1001
    :goto_b
    const-wide v3, 0xffffffffL

    .line 1002
    .line 1003
    .line 1004
    .line 1005
    .line 1006
    and-long v5, v1, v3

    .line 1007
    .line 1008
    long-to-int v5, v5

    .line 1009
    const/16 v6, 0x20

    .line 1010
    .line 1011
    shr-long/2addr v1, v6

    .line 1012
    long-to-int v1, v1

    .line 1013
    invoke-static {v1}, Ljava/lang/Float;->intBitsToFloat(I)F

    .line 1014
    .line 1015
    .line 1016
    move-result v1

    .line 1017
    invoke-static {v5}, Ljava/lang/Float;->intBitsToFloat(I)F

    .line 1018
    .line 1019
    .line 1020
    move-result v2

    .line 1021
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 1022
    .line 1023
    .line 1024
    move-result v5

    .line 1025
    move/from16 v7, v31

    .line 1026
    .line 1027
    if-lt v5, v7, :cond_14

    .line 1028
    .line 1029
    new-instance v5, Lacvd;

    .line 1030
    .line 1031
    const/16 v7, 0xa

    .line 1032
    .line 1033
    invoke-direct {v5, v7}, Lacvd;-><init>(I)V

    .line 1034
    .line 1035
    .line 1036
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1037
    .line 1038
    .line 1039
    move-result-object v7

    .line 1040
    :goto_c
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 1041
    .line 1042
    .line 1043
    move-result v8

    .line 1044
    if-eqz v8, :cond_11

    .line 1045
    .line 1046
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1047
    .line 1048
    .line 1049
    move-result-object v8

    .line 1050
    check-cast v8, Lcax;

    .line 1051
    .line 1052
    iget-object v8, v8, Lcax;->b:Ljava/util/List;

    .line 1053
    .line 1054
    invoke-interface {v8}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1055
    .line 1056
    .line 1057
    move-result-object v8

    .line 1058
    :goto_d
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 1059
    .line 1060
    .line 1061
    move-result v9

    .line 1062
    if-eqz v9, :cond_10

    .line 1063
    .line 1064
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1065
    .line 1066
    .line 1067
    move-result-object v9

    .line 1068
    check-cast v9, Lcas;

    .line 1069
    .line 1070
    invoke-virtual {v9}, Lcas;->a()F

    .line 1071
    .line 1072
    .line 1073
    move-result v10

    .line 1074
    invoke-static {v10}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 1075
    .line 1076
    .line 1077
    move-result-object v10

    .line 1078
    invoke-interface {v5, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1079
    .line 1080
    .line 1081
    invoke-virtual {v9}, Lcas;->b()F

    .line 1082
    .line 1083
    .line 1084
    move-result v9

    .line 1085
    invoke-static {v9}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 1086
    .line 1087
    .line 1088
    move-result-object v9

    .line 1089
    invoke-interface {v5, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1090
    .line 1091
    .line 1092
    goto :goto_d

    .line 1093
    :cond_10
    goto :goto_c

    .line 1094
    :cond_11
    invoke-virtual {v5}, Lacvd;->f()Ljava/util/List;

    .line 1095
    .line 1096
    .line 1097
    move-result-object v5

    .line 1098
    invoke-static {v5}, Lzws;->bm(Ljava/util/Collection;)[F

    .line 1099
    .line 1100
    .line 1101
    move-result-object v5

    .line 1102
    invoke-static {v1}, Ljava/lang/Float;->isNaN(F)Z

    .line 1103
    .line 1104
    .line 1105
    move-result v7

    .line 1106
    if-eqz v7, :cond_12

    .line 1107
    .line 1108
    invoke-static {v5}, Lboq;->o([F)J

    .line 1109
    .line 1110
    .line 1111
    move-result-wide v7

    .line 1112
    shr-long/2addr v7, v6

    .line 1113
    long-to-int v1, v7

    .line 1114
    invoke-static {v1}, Ljava/lang/Float;->intBitsToFloat(I)F

    .line 1115
    .line 1116
    .line 1117
    move-result v1

    .line 1118
    :cond_12
    invoke-static {v2}, Ljava/lang/Float;->isNaN(F)Z

    .line 1119
    .line 1120
    .line 1121
    move-result v6

    .line 1122
    if-eqz v6, :cond_13

    .line 1123
    .line 1124
    invoke-static {v5}, Lboq;->o([F)J

    .line 1125
    .line 1126
    .line 1127
    move-result-wide v5

    .line 1128
    and-long/2addr v5, v3

    .line 1129
    long-to-int v2, v5

    .line 1130
    invoke-static {v2}, Ljava/lang/Float;->intBitsToFloat(I)F

    .line 1131
    .line 1132
    .line 1133
    move-result v2

    .line 1134
    :cond_13
    new-instance v3, Lcbd;

    .line 1135
    .line 1136
    invoke-static {v1, v2}, Lazs;->a(FF)J

    .line 1137
    .line 1138
    .line 1139
    move-result-wide v1

    .line 1140
    invoke-direct {v3, v0, v1, v2}, Lcbd;-><init>(Ljava/util/List;J)V

    .line 1141
    .line 1142
    .line 1143
    return-object v3

    .line 1144
    :cond_14
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 1145
    .line 1146
    const-string v1, "Polygons must have at least 2 features"

    .line 1147
    .line 1148
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 1149
    .line 1150
    .line 1151
    throw v0

    .line 1152
    :cond_15
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 1153
    .line 1154
    const-string v1, "The vertices array should have even size"

    .line 1155
    .line 1156
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 1157
    .line 1158
    .line 1159
    throw v0

    .line 1160
    :cond_16
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 1161
    .line 1162
    const-string v1, "Polygons must have at least 3 vertices"

    .line 1163
    .line 1164
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 1165
    .line 1166
    .line 1167
    throw v0
.end method

.method public static final q(IFLcar;Ljava/util/List;)Lcbd;
    .locals 8

    .line 1
    shl-int/lit8 v0, p0, 0x1

    .line 2
    .line 3
    new-array v0, v0, [F

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    move v2, v1

    .line 7
    :goto_0
    const/4 v3, 0x0

    .line 8
    if-ge v1, p0, :cond_0

    .line 9
    .line 10
    sget v4, Lcbf;->a:F

    .line 11
    .line 12
    int-to-float v5, p0

    .line 13
    div-float/2addr v4, v5

    .line 14
    add-float/2addr v4, v4

    .line 15
    int-to-float v5, v1

    .line 16
    mul-float/2addr v4, v5

    .line 17
    invoke-static {p1, v4}, Lcbf;->d(FF)J

    .line 18
    .line 19
    .line 20
    move-result-wide v4

    .line 21
    invoke-static {v3, v3}, Lazs;->a(FF)J

    .line 22
    .line 23
    .line 24
    move-result-wide v6

    .line 25
    invoke-static {v4, v5, v6, v7}, Lboq;->y(JJ)J

    .line 26
    .line 27
    .line 28
    move-result-wide v3

    .line 29
    add-int/lit8 v5, v2, 0x1

    .line 30
    .line 31
    invoke-static {v3, v4}, Lboq;->t(J)F

    .line 32
    .line 33
    .line 34
    move-result v6

    .line 35
    aput v6, v0, v2

    .line 36
    .line 37
    invoke-static {v3, v4}, Lboq;->u(J)F

    .line 38
    .line 39
    .line 40
    move-result v3

    .line 41
    aput v3, v0, v5

    .line 42
    .line 43
    add-int/lit8 v2, v2, 0x2

    .line 44
    .line 45
    add-int/lit8 v1, v1, 0x1

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_0
    invoke-static {v0, p2, p3, v3, v3}, Lboq;->p([FLcar;Ljava/util/List;FF)Lcbd;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    return-object p0
.end method

.method public static final r(JJ)F
    .locals 2

    .line 1
    invoke-static {p0, p1}, Lboq;->t(J)F

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-static {p2, p3}, Lboq;->t(J)F

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    mul-float/2addr v0, v1

    .line 10
    invoke-static {p0, p1}, Lboq;->u(J)F

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    invoke-static {p2, p3}, Lboq;->u(J)F

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    mul-float/2addr p0, p1

    .line 19
    add-float/2addr v0, p0

    .line 20
    return v0
.end method

.method public static final s(J)F
    .locals 2

    .line 1
    invoke-static {p0, p1}, Lboq;->t(J)F

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-static {p0, p1}, Lboq;->t(J)F

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    mul-float/2addr v0, v1

    .line 10
    invoke-static {p0, p1}, Lboq;->u(J)F

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    invoke-static {p0, p1}, Lboq;->u(J)F

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    mul-float/2addr v1, p0

    .line 19
    add-float/2addr v0, v1

    .line 20
    float-to-double p0, v0

    .line 21
    invoke-static {p0, p1}, Ljava/lang/Math;->sqrt(D)D

    .line 22
    .line 23
    .line 24
    move-result-wide p0

    .line 25
    double-to-float p0, p0

    .line 26
    return p0
.end method

.method public static final t(J)F
    .locals 1

    .line 1
    const/16 v0, 0x20

    .line 2
    .line 3
    shr-long/2addr p0, v0

    .line 4
    long-to-int p0, p0

    .line 5
    invoke-static {p0}, Ljava/lang/Float;->intBitsToFloat(I)F

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public static final u(J)F
    .locals 2

    .line 1
    const-wide v0, 0xffffffffL

    .line 2
    .line 3
    .line 4
    .line 5
    .line 6
    and-long/2addr p0, v0

    .line 7
    long-to-int p0, p0

    .line 8
    invoke-static {p0}, Ljava/lang/Float;->intBitsToFloat(I)F

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    return p0
.end method

.method public static final v(JF)J
    .locals 1

    .line 1
    invoke-static {p0, p1}, Lboq;->t(J)F

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    div-float/2addr v0, p2

    .line 6
    invoke-static {p0, p1}, Lboq;->u(J)F

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    div-float/2addr p0, p2

    .line 11
    invoke-static {v0, p0}, Lazs;->a(FF)J

    .line 12
    .line 13
    .line 14
    move-result-wide p0

    .line 15
    return-wide p0
.end method

.method public static final w(J)J
    .locals 2

    .line 1
    invoke-static {p0, p1}, Lboq;->s(J)F

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    cmpl-float v1, v0, v1

    .line 7
    .line 8
    if-lez v1, :cond_0

    .line 9
    .line 10
    invoke-static {p0, p1, v0}, Lboq;->v(JF)J

    .line 11
    .line 12
    .line 13
    move-result-wide p0

    .line 14
    return-wide p0

    .line 15
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 16
    .line 17
    const-string p1, "Can\'t get the direction of a 0-length vector"

    .line 18
    .line 19
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    throw p0
.end method

.method public static final x(JJ)J
    .locals 2

    .line 1
    invoke-static {p0, p1}, Lboq;->t(J)F

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-static {p2, p3}, Lboq;->t(J)F

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    sub-float/2addr v0, v1

    .line 10
    invoke-static {p0, p1}, Lboq;->u(J)F

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    invoke-static {p2, p3}, Lboq;->u(J)F

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    sub-float/2addr p0, p1

    .line 19
    invoke-static {v0, p0}, Lazs;->a(FF)J

    .line 20
    .line 21
    .line 22
    move-result-wide p0

    .line 23
    return-wide p0
.end method

.method public static final y(JJ)J
    .locals 2

    .line 1
    invoke-static {p0, p1}, Lboq;->t(J)F

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-static {p2, p3}, Lboq;->t(J)F

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    add-float/2addr v0, v1

    .line 10
    invoke-static {p0, p1}, Lboq;->u(J)F

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    invoke-static {p2, p3}, Lboq;->u(J)F

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    add-float/2addr p0, p1

    .line 19
    invoke-static {v0, p0}, Lazs;->a(FF)J

    .line 20
    .line 21
    .line 22
    move-result-wide p0

    .line 23
    return-wide p0
.end method

.method public static final z(JF)J
    .locals 1

    .line 1
    invoke-static {p0, p1}, Lboq;->t(J)F

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    mul-float/2addr v0, p2

    .line 6
    invoke-static {p0, p1}, Lboq;->u(J)F

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    mul-float/2addr p0, p2

    .line 11
    invoke-static {v0, p0}, Lazs;->a(FF)J

    .line 12
    .line 13
    .line 14
    move-result-wide p0

    .line 15
    return-wide p0
.end method
