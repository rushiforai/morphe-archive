.class public final Lxzf;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "^/+"

    .line 2
    .line 3
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 4
    .line 5
    .line 6
    const-string v0, "/+$"

    .line 7
    .line 8
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 9
    .line 10
    .line 11
    const-string v0, "/{2,}"

    .line 12
    .line 13
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 14
    .line 15
    .line 16
    const-string v0, "(.*[^/])/+$"

    .line 17
    .line 18
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public static varargs a([Ljava/lang/String;)Ljava/lang/String;
    .locals 11

    .line 1
    array-length v0, p0

    .line 2
    add-int/lit8 v1, v0, -0x1

    .line 3
    .line 4
    const/4 v2, -0x1

    .line 5
    if-eq v1, v2, :cond_7

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    move v3, v2

    .line 9
    :goto_0
    if-ge v3, v0, :cond_0

    .line 10
    .line 11
    aget-object v4, p0, v3

    .line 12
    .line 13
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 14
    .line 15
    .line 16
    move-result v4

    .line 17
    add-int/2addr v1, v4

    .line 18
    add-int/lit8 v3, v3, 0x1

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    new-array v1, v1, [C

    .line 22
    .line 23
    move v3, v2

    .line 24
    move v4, v3

    .line 25
    :goto_1
    if-ge v3, v0, :cond_6

    .line 26
    .line 27
    aget-object v5, p0, v3

    .line 28
    .line 29
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    .line 30
    .line 31
    .line 32
    move-result v6

    .line 33
    if-nez v6, :cond_5

    .line 34
    .line 35
    const/16 v6, 0x2f

    .line 36
    .line 37
    if-lez v4, :cond_1

    .line 38
    .line 39
    add-int/lit8 v7, v4, -0x1

    .line 40
    .line 41
    aget-char v7, v1, v7

    .line 42
    .line 43
    if-eq v7, v6, :cond_1

    .line 44
    .line 45
    add-int/lit8 v7, v4, 0x1

    .line 46
    .line 47
    aput-char v6, v1, v4

    .line 48
    .line 49
    move v4, v7

    .line 50
    :cond_1
    invoke-virtual {v5}, Ljava/lang/String;->length()I

    .line 51
    .line 52
    .line 53
    move-result v7

    .line 54
    move v8, v2

    .line 55
    :goto_2
    if-ge v8, v7, :cond_5

    .line 56
    .line 57
    invoke-virtual {v5, v8}, Ljava/lang/String;->charAt(I)C

    .line 58
    .line 59
    .line 60
    move-result v9

    .line 61
    if-ne v9, v6, :cond_3

    .line 62
    .line 63
    if-lez v4, :cond_2

    .line 64
    .line 65
    add-int/lit8 v9, v4, -0x1

    .line 66
    .line 67
    aget-char v9, v1, v9

    .line 68
    .line 69
    if-eq v9, v6, :cond_4

    .line 70
    .line 71
    :cond_2
    move v9, v6

    .line 72
    :cond_3
    add-int/lit8 v10, v4, 0x1

    .line 73
    .line 74
    aput-char v9, v1, v4

    .line 75
    .line 76
    move v4, v10

    .line 77
    :cond_4
    add-int/lit8 v8, v8, 0x1

    .line 78
    .line 79
    goto :goto_2

    .line 80
    :cond_5
    add-int/lit8 v3, v3, 0x1

    .line 81
    .line 82
    goto :goto_1

    .line 83
    :cond_6
    new-instance p0, Ljava/lang/String;

    .line 84
    .line 85
    invoke-direct {p0, v1, v2, v4}, Ljava/lang/String;-><init>([CII)V

    .line 86
    .line 87
    .line 88
    goto :goto_3

    .line 89
    :cond_7
    const-string p0, ""

    .line 90
    .line 91
    :goto_3
    return-object p0
.end method
