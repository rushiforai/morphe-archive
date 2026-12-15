.class public final Ladvq;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ladvp;

.field private static final b:[Ljava/lang/String;

.field private static final c:[Ljava/text/DateFormat;


# direct methods
.method static constructor <clinit>()V
    .locals 15

    .line 1
    new-instance v0, Ladvp;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/ThreadLocal;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ladvq;->a:Ladvp;

    .line 7
    .line 8
    const-string v13, "EEE, dd-MM-yyyy HH:mm:ss z"

    .line 9
    .line 10
    const-string v14, "EEE MMM d yyyy HH:mm:ss z"

    .line 11
    .line 12
    const-string v0, "EEE, dd MMM yyyy HH:mm:ss zzz"

    .line 13
    .line 14
    const-string v1, "EEEE, dd-MMM-yy HH:mm:ss zzz"

    .line 15
    .line 16
    const-string v2, "EEE MMM d HH:mm:ss yyyy"

    .line 17
    .line 18
    const-string v3, "EEE, dd-MMM-yyyy HH:mm:ss z"

    .line 19
    .line 20
    const-string v4, "EEE, dd-MMM-yyyy HH-mm-ss z"

    .line 21
    .line 22
    const-string v5, "EEE, dd MMM yy HH:mm:ss z"

    .line 23
    .line 24
    const-string v6, "EEE dd-MMM-yyyy HH:mm:ss z"

    .line 25
    .line 26
    const-string v7, "EEE dd MMM yyyy HH:mm:ss z"

    .line 27
    .line 28
    const-string v8, "EEE dd-MMM-yyyy HH-mm-ss z"

    .line 29
    .line 30
    const-string v9, "EEE dd-MMM-yy HH:mm:ss z"

    .line 31
    .line 32
    const-string v10, "EEE dd MMM yy HH:mm:ss z"

    .line 33
    .line 34
    const-string v11, "EEE,dd-MMM-yy HH:mm:ss z"

    .line 35
    .line 36
    const-string v12, "EEE,dd-MMM-yyyy HH:mm:ss z"

    .line 37
    .line 38
    filled-new-array/range {v0 .. v14}, [Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    sput-object v0, Ladvq;->b:[Ljava/lang/String;

    .line 43
    .line 44
    const/16 v0, 0xf

    .line 45
    .line 46
    new-array v0, v0, [Ljava/text/DateFormat;

    .line 47
    .line 48
    sput-object v0, Ladvq;->c:[Ljava/text/DateFormat;

    .line 49
    .line 50
    return-void
.end method

.method public static final a(Ljava/lang/String;)Ljava/util/Date;
    .locals 9

    .line 1
    invoke-interface {p0}, Ljava/lang/CharSequence;->length()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_4

    .line 7
    .line 8
    new-instance v0, Ljava/text/ParsePosition;

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    invoke-direct {v0, v2}, Ljava/text/ParsePosition;-><init>(I)V

    .line 12
    .line 13
    .line 14
    sget-object v3, Ladvq;->a:Ladvp;

    .line 15
    .line 16
    invoke-virtual {v3}, Ladvp;->get()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v3

    .line 20
    check-cast v3, Ljava/text/DateFormat;

    .line 21
    .line 22
    invoke-virtual {v3, p0, v0}, Ljava/text/DateFormat;->parse(Ljava/lang/String;Ljava/text/ParsePosition;)Ljava/util/Date;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    invoke-virtual {v0}, Ljava/text/ParsePosition;->getIndex()I

    .line 27
    .line 28
    .line 29
    move-result v4

    .line 30
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 31
    .line 32
    .line 33
    move-result v5

    .line 34
    if-ne v4, v5, :cond_0

    .line 35
    .line 36
    move-object v1, v3

    .line 37
    goto :goto_1

    .line 38
    :cond_0
    sget-object v3, Ladvq;->b:[Ljava/lang/String;

    .line 39
    .line 40
    monitor-enter v3

    .line 41
    :try_start_0
    array-length v4, v3

    .line 42
    move v4, v2

    .line 43
    :goto_0
    const/16 v5, 0xf

    .line 44
    .line 45
    if-ge v4, v5, :cond_3

    .line 46
    .line 47
    sget-object v5, Ladvq;->c:[Ljava/text/DateFormat;

    .line 48
    .line 49
    aget-object v6, v5, v4

    .line 50
    .line 51
    if-nez v6, :cond_1

    .line 52
    .line 53
    new-instance v6, Ljava/text/SimpleDateFormat;

    .line 54
    .line 55
    aget-object v7, v3, v4

    .line 56
    .line 57
    sget-object v8, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 58
    .line 59
    invoke-direct {v6, v7, v8}, Ljava/text/SimpleDateFormat;-><init>(Ljava/lang/String;Ljava/util/Locale;)V

    .line 60
    .line 61
    .line 62
    sget-object v7, Ladtq;->a:Ljava/util/TimeZone;

    .line 63
    .line 64
    invoke-virtual {v6, v7}, Ljava/text/SimpleDateFormat;->setTimeZone(Ljava/util/TimeZone;)V

    .line 65
    .line 66
    .line 67
    aput-object v6, v5, v4

    .line 68
    .line 69
    :cond_1
    invoke-virtual {v0, v2}, Ljava/text/ParsePosition;->setIndex(I)V

    .line 70
    .line 71
    .line 72
    invoke-virtual {v6, p0, v0}, Ljava/text/DateFormat;->parse(Ljava/lang/String;Ljava/text/ParsePosition;)Ljava/util/Date;

    .line 73
    .line 74
    .line 75
    move-result-object v5

    .line 76
    invoke-virtual {v0}, Ljava/text/ParsePosition;->getIndex()I

    .line 77
    .line 78
    .line 79
    move-result v6
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 80
    if-eqz v6, :cond_2

    .line 81
    .line 82
    monitor-exit v3

    .line 83
    move-object v1, v5

    .line 84
    goto :goto_1

    .line 85
    :cond_2
    add-int/lit8 v4, v4, 0x1

    .line 86
    .line 87
    goto :goto_0

    .line 88
    :cond_3
    monitor-exit v3

    .line 89
    :cond_4
    :goto_1
    return-object v1

    .line 90
    :catchall_0
    move-exception p0

    .line 91
    monitor-exit v3

    .line 92
    throw p0
.end method
