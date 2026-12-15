.class final Lxfw;
.super Lxfz;
.source "PG"


# static fields
.field static final a:Lxfw;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lxfw;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lxfw;->a:Lxfw;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Iterable;)Lxgo;
    .locals 8

    .line 1
    check-cast p1, Lwyx;

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    invoke-virtual {p1, p0}, Lwyx;->E(I)Lxfp;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    if-eqz v1, :cond_8

    .line 13
    .line 14
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    check-cast v1, Ljava/lang/CharSequence;

    .line 19
    .line 20
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    move v3, p0

    .line 25
    :goto_1
    if-ge v3, v2, :cond_7

    .line 26
    .line 27
    invoke-interface {v1, v3}, Ljava/lang/CharSequence;->charAt(I)C

    .line 28
    .line 29
    .line 30
    move-result v4

    .line 31
    and-int/lit8 v4, v4, -0x80

    .line 32
    .line 33
    if-eqz v4, :cond_6

    .line 34
    .line 35
    const/16 v0, 0x100

    .line 36
    .line 37
    new-array v0, v0, [I

    .line 38
    .line 39
    const/4 v1, 0x1

    .line 40
    aput v1, v0, p0

    .line 41
    .line 42
    invoke-virtual {p1, p0}, Lwyx;->E(I)Lxfp;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    :goto_2
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 47
    .line 48
    .line 49
    move-result v2

    .line 50
    if-eqz v2, :cond_3

    .line 51
    .line 52
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object v2

    .line 56
    check-cast v2, Ljava/lang/CharSequence;

    .line 57
    .line 58
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 59
    .line 60
    .line 61
    move-result v3

    .line 62
    move v4, p0

    .line 63
    :goto_3
    if-ge v4, v3, :cond_2

    .line 64
    .line 65
    invoke-interface {v2, v4}, Ljava/lang/CharSequence;->charAt(I)C

    .line 66
    .line 67
    .line 68
    move-result v5

    .line 69
    and-int/lit16 v6, v5, 0xff

    .line 70
    .line 71
    aget v7, v0, v6

    .line 72
    .line 73
    if-eq v7, v5, :cond_1

    .line 74
    .line 75
    and-int/lit16 v7, v7, 0xff

    .line 76
    .line 77
    if-ne v7, v6, :cond_0

    .line 78
    .line 79
    const/4 v0, 0x0

    .line 80
    goto :goto_4

    .line 81
    :cond_0
    aput v5, v0, v6

    .line 82
    .line 83
    :cond_1
    add-int/lit8 v4, v4, 0x1

    .line 84
    .line 85
    goto :goto_3

    .line 86
    :cond_2
    goto :goto_2

    .line 87
    :cond_3
    :goto_4
    if-eqz v0, :cond_4

    .line 88
    .line 89
    new-instance p0, Lxgi;

    .line 90
    .line 91
    invoke-direct {p0, v0}, Lxgi;-><init>([I)V

    .line 92
    .line 93
    .line 94
    goto :goto_6

    .line 95
    :cond_4
    new-instance v0, Lwys;

    .line 96
    .line 97
    const/4 v1, 0x4

    .line 98
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 99
    .line 100
    .line 101
    invoke-virtual {p1, p0}, Lwyx;->E(I)Lxfp;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    :goto_5
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 106
    .line 107
    .line 108
    move-result p1

    .line 109
    if-eqz p1, :cond_5

    .line 110
    .line 111
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    move-result-object p1

    .line 115
    check-cast p1, Ljava/lang/CharSequence;

    .line 116
    .line 117
    sget-object v1, Lxgo;->d:Lwqz;

    .line 118
    .line 119
    invoke-interface {v1, p1}, Lwqz;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    move-result-object p1

    .line 123
    invoke-virtual {v0, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 124
    .line 125
    .line 126
    goto :goto_5

    .line 127
    :cond_5
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 128
    .line 129
    .line 130
    move-result-object p0

    .line 131
    sget-object p1, Lxgo;->d:Lwqz;

    .line 132
    .line 133
    invoke-static {p0, p1}, Lxgo;->e(Ljava/lang/Iterable;Lwqz;)Lxgo;

    .line 134
    .line 135
    .line 136
    move-result-object p0

    .line 137
    goto :goto_6

    .line 138
    :cond_6
    add-int/lit8 v3, v3, 0x1

    .line 139
    .line 140
    goto :goto_1

    .line 141
    :cond_7
    goto/16 :goto_0

    .line 142
    .line 143
    :cond_8
    sget-object p0, Lxgh;->a:Lxgh;

    .line 144
    .line 145
    :goto_6
    return-object p0
.end method
