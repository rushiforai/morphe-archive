.class final Lxlr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lxlp;


# direct methods
.method private static final c([Ljava/lang/StackTraceElement;Ljava/lang/Class;I)I
    .locals 2

    .line 1
    invoke-virtual {p1}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    const/4 v0, 0x0

    .line 6
    :goto_0
    array-length v1, p0

    .line 7
    if-ge p2, v1, :cond_1

    .line 8
    .line 9
    aget-object v1, p0, p2

    .line 10
    .line 11
    invoke-virtual {v1}, Ljava/lang/StackTraceElement;->getClassName()Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-virtual {v1, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    const/4 v0, 0x1

    .line 22
    goto :goto_1

    .line 23
    :cond_0
    if-nez v0, :cond_2

    .line 24
    .line 25
    :goto_1
    add-int/lit8 p2, p2, 0x1

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_1
    const/4 p2, -0x1

    .line 29
    :cond_2
    return p2
.end method


# virtual methods
.method public final a(Ljava/lang/Class;I)Ljava/lang/StackTraceElement;
    .locals 1

    .line 1
    not-int p0, p2

    .line 2
    ushr-int/lit8 p0, p0, 0x1f

    .line 3
    .line 4
    const-string v0, "skipFrames must be >= 0"

    .line 5
    .line 6
    invoke-static {p0, v0}, Lxku;->e(ZLjava/lang/String;)V

    .line 7
    .line 8
    .line 9
    new-instance p0, Ljava/lang/Throwable;

    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Throwable;-><init>()V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0}, Ljava/lang/Throwable;->getStackTrace()[Ljava/lang/StackTraceElement;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    add-int/lit8 p2, p2, 0x1

    .line 19
    .line 20
    invoke-static {p0, p1, p2}, Lxlr;->c([Ljava/lang/StackTraceElement;Ljava/lang/Class;I)I

    .line 21
    .line 22
    .line 23
    move-result p1

    .line 24
    const/4 p2, -0x1

    .line 25
    if-eq p1, p2, :cond_0

    .line 26
    .line 27
    aget-object p0, p0, p1

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    const/4 p0, 0x0

    .line 31
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Class;I)[Ljava/lang/StackTraceElement;
    .locals 3

    .line 1
    const/4 p0, 0x1

    .line 2
    const/4 v0, 0x0

    .line 3
    const/4 v1, -0x1

    .line 4
    if-eq p2, v1, :cond_0

    .line 5
    .line 6
    if-gtz p2, :cond_0

    .line 7
    .line 8
    move p0, v0

    .line 9
    :cond_0
    const-string v2, "maxDepth must be > 0 or -1"

    .line 10
    .line 11
    invoke-static {p0, v2}, Lxku;->e(ZLjava/lang/String;)V

    .line 12
    .line 13
    .line 14
    new-instance p0, Ljava/lang/Throwable;

    .line 15
    .line 16
    invoke-direct {p0}, Ljava/lang/Throwable;-><init>()V

    .line 17
    .line 18
    .line 19
    invoke-virtual {p0}, Ljava/lang/Throwable;->getStackTrace()[Ljava/lang/StackTraceElement;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    const/4 v2, 0x3

    .line 24
    invoke-static {p0, p1, v2}, Lxlr;->c([Ljava/lang/StackTraceElement;Ljava/lang/Class;I)I

    .line 25
    .line 26
    .line 27
    move-result p1

    .line 28
    if-ne p1, v1, :cond_1

    .line 29
    .line 30
    new-array p0, v0, [Ljava/lang/StackTraceElement;

    .line 31
    .line 32
    return-object p0

    .line 33
    :cond_1
    array-length v1, p0

    .line 34
    sub-int/2addr v1, p1

    .line 35
    if-lez p2, :cond_2

    .line 36
    .line 37
    if-lt p2, v1, :cond_3

    .line 38
    .line 39
    :cond_2
    move p2, v1

    .line 40
    :cond_3
    new-array v1, p2, [Ljava/lang/StackTraceElement;

    .line 41
    .line 42
    invoke-static {p0, p1, v1, v0, p2}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 43
    .line 44
    .line 45
    return-object v1
.end method
