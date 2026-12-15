.class public final synthetic Lgsn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lorf;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lgsn;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 4

    .line 1
    iget p0, p0, Lgsn;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x2

    .line 4
    if-eqz p0, :cond_5

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    const/4 v2, 0x1

    .line 8
    if-eq p0, v2, :cond_4

    .line 9
    .line 10
    const/4 v3, 0x5

    .line 11
    if-eq p0, v0, :cond_3

    .line 12
    .line 13
    const/4 v0, 0x3

    .line 14
    if-eq p0, v0, :cond_2

    .line 15
    .line 16
    const/4 v0, 0x4

    .line 17
    if-eq p0, v0, :cond_1

    .line 18
    .line 19
    check-cast p1, Lqnx;

    .line 20
    .line 21
    iget-boolean p0, p1, Lqnx;->c:Z

    .line 22
    .line 23
    if-eqz p0, :cond_0

    .line 24
    .line 25
    iget-object p0, p1, Lqnx;->d:Ljava/lang/Exception;

    .line 26
    .line 27
    if-nez p0, :cond_0

    .line 28
    .line 29
    iget-object p0, p1, Lqnx;->e:Laawg;

    .line 30
    .line 31
    invoke-virtual {p0}, Laawg;->A()[B

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :cond_0
    iget p0, p1, Lqnx;->b:I

    .line 37
    .line 38
    new-instance v0, Lhbf;

    .line 39
    .line 40
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    new-array v2, v2, [Ljava/lang/Object;

    .line 45
    .line 46
    aput-object p0, v2, v1

    .line 47
    .line 48
    sget-object p0, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 49
    .line 50
    const-string v1, "List sticker packs failed with code: %d"

    .line 51
    .line 52
    invoke-static {p0, v1, v2}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    iget-object p1, p1, Lqnx;->d:Ljava/lang/Exception;

    .line 57
    .line 58
    invoke-direct {v0, p0, p1}, Lhbf;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 59
    .line 60
    .line 61
    throw v0

    .line 62
    :cond_1
    check-cast p1, Lrin;

    .line 63
    .line 64
    new-instance p0, Lgsh;

    .line 65
    .line 66
    invoke-direct {p0, v0}, Lgsh;-><init>(I)V

    .line 67
    .line 68
    .line 69
    new-instance v0, Lgsh;

    .line 70
    .line 71
    invoke-direct {v0, v3}, Lgsh;-><init>(I)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {p1, p0, v0}, Lrin;->b(Lwqz;Lwqz;)Lwze;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    goto :goto_0

    .line 79
    :cond_2
    check-cast p1, Lrin;

    .line 80
    .line 81
    new-instance p0, Lgsh;

    .line 82
    .line 83
    const/4 v0, 0x6

    .line 84
    invoke-direct {p0, v0}, Lgsh;-><init>(I)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {p1, p0}, Lrin;->a(Lwqz;)Lwyx;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    goto :goto_0

    .line 92
    :cond_3
    check-cast p1, Lrin;

    .line 93
    .line 94
    new-instance p0, Lgev;

    .line 95
    .line 96
    invoke-direct {p0, v3}, Lgev;-><init>(I)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {p1, p0}, Lrin;->a(Lwqz;)Lwyx;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    goto :goto_0

    .line 104
    :cond_4
    check-cast p1, Lrin;

    .line 105
    .line 106
    new-instance p0, Lgsh;

    .line 107
    .line 108
    invoke-direct {p0, v1}, Lgsh;-><init>(I)V

    .line 109
    .line 110
    .line 111
    invoke-virtual {p1, p0}, Lrin;->a(Lwqz;)Lwyx;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    goto :goto_0

    .line 116
    :cond_5
    check-cast p1, Lrin;

    .line 117
    .line 118
    new-instance p0, Lgsh;

    .line 119
    .line 120
    invoke-direct {p0, v0}, Lgsh;-><init>(I)V

    .line 121
    .line 122
    .line 123
    invoke-virtual {p1, p0}, Lrin;->a(Lwqz;)Lwyx;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    :goto_0
    return-object p0
.end method
