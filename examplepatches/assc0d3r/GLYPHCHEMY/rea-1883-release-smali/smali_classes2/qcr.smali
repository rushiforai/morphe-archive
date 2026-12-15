.class public final enum Lqcr;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final a:Ljava/util/Map;

.field public static final enum b:Lqcr;

.field public static final enum c:Lqcr;

.field public static final enum d:Lqcr;

.field public static final enum e:Lqcr;

.field private static final synthetic f:[Lqcr;

.field private static final synthetic g:Lacwt;


# instance fields
.field private final h:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lqcr;

    .line 2
    .line 3
    const-string v1, "UNKNOWN"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "unknown"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Lqcr;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lqcr;->b:Lqcr;

    .line 12
    .line 13
    const/4 v1, 0x4

    .line 14
    new-array v1, v1, [Lqcr;

    .line 15
    .line 16
    aput-object v0, v1, v2

    .line 17
    .line 18
    new-instance v0, Lqcr;

    .line 19
    .line 20
    const-string v2, "DEFAULT"

    .line 21
    .line 22
    const/4 v3, 0x1

    .line 23
    const-string v4, "default"

    .line 24
    .line 25
    invoke-direct {v0, v2, v3, v4}, Lqcr;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Lqcr;->c:Lqcr;

    .line 29
    .line 30
    aput-object v0, v1, v3

    .line 31
    .line 32
    new-instance v0, Lqcr;

    .line 33
    .line 34
    const-string v2, "DEFAULT_VISIBLE"

    .line 35
    .line 36
    const/4 v3, 0x2

    .line 37
    const-string v4, "default_visible"

    .line 38
    .line 39
    invoke-direct {v0, v2, v3, v4}, Lqcr;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 40
    .line 41
    .line 42
    sput-object v0, Lqcr;->d:Lqcr;

    .line 43
    .line 44
    aput-object v0, v1, v3

    .line 45
    .line 46
    new-instance v0, Lqcr;

    .line 47
    .line 48
    const-string v2, "DEFAULT_INVISIBLE"

    .line 49
    .line 50
    const/4 v3, 0x3

    .line 51
    const-string v4, "default_invisible"

    .line 52
    .line 53
    invoke-direct {v0, v2, v3, v4}, Lqcr;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 54
    .line 55
    .line 56
    sput-object v0, Lqcr;->e:Lqcr;

    .line 57
    .line 58
    aput-object v0, v1, v3

    .line 59
    .line 60
    sput-object v1, Lqcr;->f:[Lqcr;

    .line 61
    .line 62
    invoke-static {v1}, Lzws;->z([Ljava/lang/Enum;)Lacwt;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    sput-object v0, Lqcr;->g:Lacwt;

    .line 67
    .line 68
    new-instance v1, Ljava/util/ArrayList;

    .line 69
    .line 70
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 71
    .line 72
    .line 73
    new-instance v2, Lacub;

    .line 74
    .line 75
    check-cast v0, Lacue;

    .line 76
    .line 77
    invoke-direct {v2, v0}, Lacub;-><init>(Lacue;)V

    .line 78
    .line 79
    .line 80
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 81
    .line 82
    .line 83
    move-result v0

    .line 84
    if-eqz v0, :cond_1

    .line 85
    .line 86
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    move-object v3, v0

    .line 91
    check-cast v3, Lqcr;

    .line 92
    .line 93
    sget-object v4, Lqcr;->b:Lqcr;

    .line 94
    .line 95
    if-eq v3, v4, :cond_0

    .line 96
    .line 97
    invoke-interface {v1, v0}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 98
    .line 99
    .line 100
    :cond_0
    goto :goto_0

    .line 101
    :cond_1
    const/16 v0, 0xa

    .line 102
    .line 103
    invoke-static {v1, v0}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 104
    .line 105
    .line 106
    move-result v0

    .line 107
    invoke-static {v0}, Lzws;->Y(I)I

    .line 108
    .line 109
    .line 110
    move-result v0

    .line 111
    new-instance v2, Ljava/util/LinkedHashMap;

    .line 112
    .line 113
    const/16 v3, 0x10

    .line 114
    .line 115
    invoke-static {v0, v3}, Lacyo;->r(II)I

    .line 116
    .line 117
    .line 118
    move-result v0

    .line 119
    invoke-direct {v2, v0}, Ljava/util/LinkedHashMap;-><init>(I)V

    .line 120
    .line 121
    .line 122
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 123
    .line 124
    .line 125
    move-result-object v0

    .line 126
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 127
    .line 128
    .line 129
    move-result v1

    .line 130
    if-eqz v1, :cond_2

    .line 131
    .line 132
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object v1

    .line 136
    move-object v3, v1

    .line 137
    check-cast v3, Lqcr;

    .line 138
    .line 139
    iget-object v3, v3, Lqcr;->h:Ljava/lang/String;

    .line 140
    .line 141
    invoke-interface {v2, v3, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    goto :goto_1

    .line 145
    :cond_2
    sput-object v2, Lqcr;->a:Ljava/util/Map;

    .line 146
    .line 147
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lqcr;->h:Ljava/lang/String;

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lqcr;
    .locals 1

    .line 1
    sget-object v0, Lqcr;->f:[Lqcr;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lqcr;

    .line 8
    .line 9
    return-object v0
.end method
