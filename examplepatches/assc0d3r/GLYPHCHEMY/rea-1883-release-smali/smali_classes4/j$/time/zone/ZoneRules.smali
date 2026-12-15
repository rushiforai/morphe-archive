.class public final Lj$/time/zone/ZoneRules;
.super Ljava/lang/Object;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Ljava/io/Serializable;


# static fields
.field public static final i:[J

.field public static final j:[Lj$/time/zone/d;

.field public static final k:[Lj$/time/LocalDateTime;

.field public static final l:[Lj$/time/zone/b;

.field private static final serialVersionUID:J = 0x2a3f985312278703L


# instance fields
.field public final a:[J

.field public final b:[Lj$/time/ZoneOffset;

.field public final c:[J

.field public final d:[Lj$/time/LocalDateTime;

.field public final e:[Lj$/time/ZoneOffset;

.field public final f:[Lj$/time/zone/d;

.field public final g:Ljava/util/TimeZone;

.field public final transient h:Lj$/util/concurrent/ConcurrentHashMap;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    new-array v1, v0, [J

    .line 3
    .line 4
    sput-object v1, Lj$/time/zone/ZoneRules;->i:[J

    .line 5
    .line 6
    new-array v1, v0, [Lj$/time/zone/d;

    .line 7
    .line 8
    sput-object v1, Lj$/time/zone/ZoneRules;->j:[Lj$/time/zone/d;

    .line 9
    .line 10
    new-array v1, v0, [Lj$/time/LocalDateTime;

    .line 11
    .line 12
    sput-object v1, Lj$/time/zone/ZoneRules;->k:[Lj$/time/LocalDateTime;

    .line 13
    .line 14
    new-array v0, v0, [Lj$/time/zone/b;

    .line 15
    .line 16
    sput-object v0, Lj$/time/zone/ZoneRules;->l:[Lj$/time/zone/b;

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>(Lj$/time/ZoneOffset;)V
    .locals 2

    .line 121
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 122
    new-instance v0, Lj$/util/concurrent/ConcurrentHashMap;

    invoke-direct {v0}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    iput-object v0, p0, Lj$/time/zone/ZoneRules;->h:Lj$/util/concurrent/ConcurrentHashMap;

    const/4 v0, 0x1

    .line 123
    new-array v0, v0, [Lj$/time/ZoneOffset;

    iput-object v0, p0, Lj$/time/zone/ZoneRules;->b:[Lj$/time/ZoneOffset;

    const/4 v1, 0x0

    .line 124
    aput-object p1, v0, v1

    .line 125
    sget-object p1, Lj$/time/zone/ZoneRules;->i:[J

    iput-object p1, p0, Lj$/time/zone/ZoneRules;->a:[J

    .line 126
    iput-object p1, p0, Lj$/time/zone/ZoneRules;->c:[J

    .line 127
    sget-object p1, Lj$/time/zone/ZoneRules;->k:[Lj$/time/LocalDateTime;

    iput-object p1, p0, Lj$/time/zone/ZoneRules;->d:[Lj$/time/LocalDateTime;

    .line 128
    iput-object v0, p0, Lj$/time/zone/ZoneRules;->e:[Lj$/time/ZoneOffset;

    .line 129
    sget-object p1, Lj$/time/zone/ZoneRules;->j:[Lj$/time/zone/d;

    iput-object p1, p0, Lj$/time/zone/ZoneRules;->f:[Lj$/time/zone/d;

    const/4 p1, 0x0

    .line 130
    iput-object p1, p0, Lj$/time/zone/ZoneRules;->g:Ljava/util/TimeZone;

    return-void
.end method

.method public constructor <init>(Ljava/util/TimeZone;)V
    .locals 3

    .line 131
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 132
    new-instance v0, Lj$/util/concurrent/ConcurrentHashMap;

    invoke-direct {v0}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    iput-object v0, p0, Lj$/time/zone/ZoneRules;->h:Lj$/util/concurrent/ConcurrentHashMap;

    const/4 v0, 0x1

    .line 133
    new-array v0, v0, [Lj$/time/ZoneOffset;

    iput-object v0, p0, Lj$/time/zone/ZoneRules;->b:[Lj$/time/ZoneOffset;

    .line 134
    invoke-virtual {p1}, Ljava/util/TimeZone;->getRawOffset()I

    move-result v1

    invoke-static {v1}, Lj$/time/zone/ZoneRules;->i(I)Lj$/time/ZoneOffset;

    move-result-object v1

    const/4 v2, 0x0

    aput-object v1, v0, v2

    .line 135
    sget-object v1, Lj$/time/zone/ZoneRules;->i:[J

    iput-object v1, p0, Lj$/time/zone/ZoneRules;->a:[J

    .line 136
    iput-object v1, p0, Lj$/time/zone/ZoneRules;->c:[J

    .line 137
    sget-object v1, Lj$/time/zone/ZoneRules;->k:[Lj$/time/LocalDateTime;

    iput-object v1, p0, Lj$/time/zone/ZoneRules;->d:[Lj$/time/LocalDateTime;

    .line 138
    iput-object v0, p0, Lj$/time/zone/ZoneRules;->e:[Lj$/time/ZoneOffset;

    .line 139
    sget-object v0, Lj$/time/zone/ZoneRules;->j:[Lj$/time/zone/d;

    iput-object v0, p0, Lj$/time/zone/ZoneRules;->f:[Lj$/time/zone/d;

    .line 140
    iput-object p1, p0, Lj$/time/zone/ZoneRules;->g:Ljava/util/TimeZone;

    return-void
.end method

.method public constructor <init>([J[Lj$/time/ZoneOffset;[J[Lj$/time/ZoneOffset;[Lj$/time/zone/d;)V
    .locals 6

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lj$/util/concurrent/ConcurrentHashMap;

    .line 5
    .line 6
    invoke-direct {v0}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lj$/time/zone/ZoneRules;->h:Lj$/util/concurrent/ConcurrentHashMap;

    .line 10
    .line 11
    iput-object p1, p0, Lj$/time/zone/ZoneRules;->a:[J

    .line 12
    .line 13
    iput-object p2, p0, Lj$/time/zone/ZoneRules;->b:[Lj$/time/ZoneOffset;

    .line 14
    .line 15
    iput-object p3, p0, Lj$/time/zone/ZoneRules;->c:[J

    .line 16
    .line 17
    iput-object p4, p0, Lj$/time/zone/ZoneRules;->e:[Lj$/time/ZoneOffset;

    .line 18
    .line 19
    iput-object p5, p0, Lj$/time/zone/ZoneRules;->f:[Lj$/time/zone/d;

    .line 20
    .line 21
    array-length p1, p3

    .line 22
    if-nez p1, :cond_0

    .line 23
    .line 24
    sget-object p1, Lj$/time/zone/ZoneRules;->k:[Lj$/time/LocalDateTime;

    .line 25
    .line 26
    iput-object p1, p0, Lj$/time/zone/ZoneRules;->d:[Lj$/time/LocalDateTime;

    .line 27
    .line 28
    goto :goto_2

    .line 29
    :cond_0
    new-instance p2, Ljava/util/ArrayList;

    .line 30
    .line 31
    invoke-direct {p2}, Ljava/util/ArrayList;-><init>()V

    .line 32
    .line 33
    .line 34
    const/4 p5, 0x0

    .line 35
    move v0, p5

    .line 36
    :goto_0
    if-ge v0, p1, :cond_2

    .line 37
    .line 38
    aget-object v1, p4, v0

    .line 39
    .line 40
    add-int/lit8 v2, v0, 0x1

    .line 41
    .line 42
    aget-object v3, p4, v2

    .line 43
    .line 44
    aget-wide v4, p3, v0

    .line 45
    .line 46
    invoke-static {v4, v5, p5, v1}, Lj$/time/LocalDateTime;->G(JILj$/time/ZoneOffset;)Lj$/time/LocalDateTime;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    invoke-virtual {v3}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    .line 51
    .line 52
    .line 53
    move-result v4

    .line 54
    invoke-virtual {v1}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    .line 55
    .line 56
    .line 57
    move-result v5

    .line 58
    if-le v4, v5, :cond_1

    .line 59
    .line 60
    invoke-virtual {p2, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 61
    .line 62
    .line 63
    invoke-virtual {v3}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    .line 64
    .line 65
    .line 66
    move-result v3

    .line 67
    invoke-virtual {v1}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    .line 68
    .line 69
    .line 70
    move-result v1

    .line 71
    sub-int/2addr v3, v1

    .line 72
    int-to-long v3, v3

    .line 73
    invoke-virtual {v0, v3, v4}, Lj$/time/LocalDateTime;->J(J)Lj$/time/LocalDateTime;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    invoke-virtual {p2, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 78
    .line 79
    .line 80
    goto :goto_1

    .line 81
    :cond_1
    invoke-virtual {v3}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    .line 82
    .line 83
    .line 84
    move-result v3

    .line 85
    invoke-virtual {v1}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    .line 86
    .line 87
    .line 88
    move-result v1

    .line 89
    sub-int/2addr v3, v1

    .line 90
    int-to-long v3, v3

    .line 91
    invoke-virtual {v0, v3, v4}, Lj$/time/LocalDateTime;->J(J)Lj$/time/LocalDateTime;

    .line 92
    .line 93
    .line 94
    move-result-object v1

    .line 95
    invoke-virtual {p2, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 96
    .line 97
    .line 98
    invoke-virtual {p2, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 99
    .line 100
    .line 101
    :goto_1
    move v0, v2

    .line 102
    goto :goto_0

    .line 103
    :cond_2
    invoke-virtual {p2}, Ljava/util/ArrayList;->size()I

    .line 104
    .line 105
    .line 106
    move-result p1

    .line 107
    new-array p1, p1, [Lj$/time/LocalDateTime;

    .line 108
    .line 109
    invoke-virtual {p2, p1}, Ljava/util/ArrayList;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    move-result-object p1

    .line 113
    check-cast p1, [Lj$/time/LocalDateTime;

    .line 114
    .line 115
    iput-object p1, p0, Lj$/time/zone/ZoneRules;->d:[Lj$/time/LocalDateTime;

    .line 116
    .line 117
    :goto_2
    const/4 p1, 0x0

    .line 118
    iput-object p1, p0, Lj$/time/zone/ZoneRules;->g:Ljava/util/TimeZone;

    .line 119
    .line 120
    return-void
.end method

.method public static a(Lj$/time/LocalDateTime;Lj$/time/zone/b;)Ljava/lang/Object;
    .locals 6

    .line 1
    iget-object v0, p1, Lj$/time/zone/b;->b:Lj$/time/LocalDateTime;

    .line 2
    .line 3
    iget-object v1, p1, Lj$/time/zone/b;->b:Lj$/time/LocalDateTime;

    .line 4
    .line 5
    iget-object v2, p1, Lj$/time/zone/b;->d:Lj$/time/ZoneOffset;

    .line 6
    .line 7
    iget-object v3, p1, Lj$/time/zone/b;->c:Lj$/time/ZoneOffset;

    .line 8
    .line 9
    invoke-virtual {v2}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    .line 10
    .line 11
    .line 12
    move-result v4

    .line 13
    invoke-virtual {v3}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    .line 14
    .line 15
    .line 16
    move-result v5

    .line 17
    if-le v4, v5, :cond_0

    .line 18
    .line 19
    invoke-virtual {p0, v0}, Lj$/time/LocalDateTime;->E(Lj$/time/chrono/e;)Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-nez v0, :cond_3

    .line 24
    .line 25
    invoke-virtual {v2}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    invoke-virtual {v3}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    .line 30
    .line 31
    .line 32
    move-result v3

    .line 33
    sub-int/2addr v0, v3

    .line 34
    int-to-long v3, v0

    .line 35
    invoke-virtual {v1, v3, v4}, Lj$/time/LocalDateTime;->J(J)Lj$/time/LocalDateTime;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    invoke-virtual {p0, v0}, Lj$/time/LocalDateTime;->E(Lj$/time/chrono/e;)Z

    .line 40
    .line 41
    .line 42
    move-result p0

    .line 43
    if-eqz p0, :cond_1

    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_0
    invoke-virtual {p0, v0}, Lj$/time/LocalDateTime;->E(Lj$/time/chrono/e;)Z

    .line 47
    .line 48
    .line 49
    move-result v0

    .line 50
    if-nez v0, :cond_2

    .line 51
    .line 52
    :cond_1
    move-object p1, v2

    .line 53
    goto :goto_0

    .line 54
    :cond_2
    invoke-virtual {v2}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    .line 55
    .line 56
    .line 57
    move-result v0

    .line 58
    invoke-virtual {v3}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    .line 59
    .line 60
    .line 61
    move-result v2

    .line 62
    sub-int/2addr v0, v2

    .line 63
    int-to-long v4, v0

    .line 64
    invoke-virtual {v1, v4, v5}, Lj$/time/LocalDateTime;->J(J)Lj$/time/LocalDateTime;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    invoke-virtual {p0, v0}, Lj$/time/LocalDateTime;->E(Lj$/time/chrono/e;)Z

    .line 69
    .line 70
    .line 71
    move-result p0

    .line 72
    if-eqz p0, :cond_4

    .line 73
    .line 74
    :cond_3
    move-object p1, v3

    .line 75
    :cond_4
    :goto_0
    return-object p1
.end method

.method public static c(JLj$/time/ZoneOffset;)I
    .locals 2

    .line 1
    invoke-virtual {p2}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    .line 2
    .line 3
    .line 4
    move-result p2

    .line 5
    int-to-long v0, p2

    .line 6
    add-long/2addr p0, v0

    .line 7
    const-wide/32 v0, 0x15180

    .line 8
    .line 9
    .line 10
    invoke-static {p0, p1, v0, v1}, Lj$/com/android/tools/r8/c;->C(JJ)J

    .line 11
    .line 12
    .line 13
    move-result-wide p0

    .line 14
    invoke-static {p0, p1}, Lj$/time/LocalDate;->Q(J)Lj$/time/LocalDate;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    iget p0, p0, Lj$/time/LocalDate;->a:I

    .line 19
    .line 20
    return p0
.end method

.method public static i(I)Lj$/time/ZoneOffset;
    .locals 0

    .line 1
    div-int/lit16 p0, p0, 0x3e8

    .line 2
    .line 3
    invoke-static {p0}, Lj$/time/ZoneOffset;->ofTotalSeconds(I)Lj$/time/ZoneOffset;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method private readObject(Ljava/io/ObjectInputStream;)V
    .locals 0

    .line 1
    new-instance p0, Ljava/io/InvalidObjectException;

    .line 2
    .line 3
    const-string p1, "Deserialization via serialization delegate"

    .line 4
    .line 5
    invoke-direct {p0, p1}, Ljava/io/InvalidObjectException;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    throw p0
.end method

.method private writeReplace()Ljava/lang/Object;
    .locals 2

    .line 1
    new-instance v0, Lj$/time/zone/a;

    .line 2
    .line 3
    iget-object v1, p0, Lj$/time/zone/ZoneRules;->g:Ljava/util/TimeZone;

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    const/16 v1, 0x64

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 v1, 0x1

    .line 11
    :goto_0
    invoke-direct {v0, v1, p0}, Lj$/time/zone/a;-><init>(BLjava/io/Serializable;)V

    .line 12
    .line 13
    .line 14
    return-object v0
.end method


# virtual methods
.method public final b(I)[Lj$/time/zone/b;
    .locals 23

    move-object/from16 v0, p0

    move/from16 v1, p1

    .line 1
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    .line 2
    iget-object v3, v0, Lj$/time/zone/ZoneRules;->h:Lj$/util/concurrent/ConcurrentHashMap;

    invoke-interface {v3, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, [Lj$/time/zone/b;

    if-eqz v4, :cond_0

    return-object v4

    :cond_0
    const/16 v4, 0x834

    const/4 v7, 0x0

    .line 3
    iget-object v9, v0, Lj$/time/zone/ZoneRules;->g:Ljava/util/TimeZone;

    if-eqz v9, :cond_9

    const/16 v10, 0x708

    .line 4
    sget-object v11, Lj$/time/zone/ZoneRules;->l:[Lj$/time/zone/b;

    if-ge v1, v10, :cond_1

    return-object v11

    :cond_1
    add-int/lit8 v10, v1, -0x1

    .line 5
    sget-object v12, Lj$/time/LocalDateTime;->c:Lj$/time/LocalDateTime;

    const/16 v12, 0xc

    const/16 v13, 0x1f

    .line 6
    invoke-static {v10, v12, v13}, Lj$/time/LocalDate;->P(III)Lj$/time/LocalDate;

    move-result-object v10

    .line 7
    sget-object v12, Lj$/time/temporal/a;->HOUR_OF_DAY:Lj$/time/temporal/a;

    const-wide/16 v13, 0x0

    invoke-virtual {v12, v13, v14}, Lj$/time/temporal/a;->v(J)V

    .line 8
    sget-object v12, Lj$/time/i;->h:[Lj$/time/i;

    aget-object v12, v12, v7

    .line 9
    new-instance v13, Lj$/time/LocalDateTime;

    invoke-direct {v13, v10, v12}, Lj$/time/LocalDateTime;-><init>(Lj$/time/LocalDate;Lj$/time/i;)V

    .line 10
    iget-object v0, v0, Lj$/time/zone/ZoneRules;->b:[Lj$/time/ZoneOffset;

    aget-object v0, v0, v7

    .line 11
    invoke-static {v13, v0}, Lj$/com/android/tools/r8/c;->q(Lj$/time/chrono/e;Lj$/time/ZoneOffset;)J

    move-result-wide v12

    const-wide/16 v16, 0x3e8

    mul-long v14, v12, v16

    .line 12
    invoke-virtual {v9, v14, v15}, Ljava/util/TimeZone;->getOffset(J)I

    move-result v0

    const-wide/32 v14, 0x1e7cb00

    add-long/2addr v14, v12

    :goto_0
    cmp-long v7, v12, v14

    if-gez v7, :cond_7

    const-wide/32 v18, 0x76a700

    add-long v18, v12, v18

    const-wide/16 v20, 0x1

    mul-long v5, v18, v16

    .line 13
    invoke-virtual {v9, v5, v6}, Ljava/util/TimeZone;->getOffset(J)I

    move-result v5

    if-eq v0, v5, :cond_6

    :goto_1
    sub-long v5, v18, v12

    cmp-long v5, v5, v20

    if-lez v5, :cond_3

    add-long v5, v18, v12

    move-object/from16 v22, v9

    const-wide/16 v8, 0x2

    .line 14
    invoke-static {v5, v6, v8, v9}, Lj$/com/android/tools/r8/c;->C(JJ)J

    move-result-wide v5

    mul-long v7, v5, v16

    move-object/from16 v9, v22

    .line 15
    invoke-virtual {v9, v7, v8}, Ljava/util/TimeZone;->getOffset(J)I

    move-result v7

    if-ne v7, v0, :cond_2

    move-wide v12, v5

    goto :goto_2

    :cond_2
    move-wide/from16 v18, v5

    :goto_2
    goto :goto_1

    :cond_3
    const/4 v10, 0x1

    mul-long v5, v12, v16

    .line 16
    invoke-virtual {v9, v5, v6}, Ljava/util/TimeZone;->getOffset(J)I

    move-result v5

    if-ne v5, v0, :cond_4

    move-wide/from16 v12, v18

    .line 17
    :cond_4
    invoke-static {v0}, Lj$/time/zone/ZoneRules;->i(I)Lj$/time/ZoneOffset;

    move-result-object v0

    mul-long v5, v12, v16

    .line 18
    invoke-virtual {v9, v5, v6}, Ljava/util/TimeZone;->getOffset(J)I

    move-result v5

    .line 19
    invoke-static {v5}, Lj$/time/zone/ZoneRules;->i(I)Lj$/time/ZoneOffset;

    move-result-object v6

    .line 20
    invoke-static {v12, v13, v6}, Lj$/time/zone/ZoneRules;->c(JLj$/time/ZoneOffset;)I

    move-result v7

    if-ne v7, v1, :cond_5

    .line 21
    array-length v7, v11

    add-int/2addr v7, v10

    invoke-static {v11, v7}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    move-result-object v7

    check-cast v7, [Lj$/time/zone/b;

    .line 22
    array-length v8, v7

    sub-int/2addr v8, v10

    new-instance v11, Lj$/time/zone/b;

    invoke-direct {v11, v12, v13, v0, v6}, Lj$/time/zone/b;-><init>(JLj$/time/ZoneOffset;Lj$/time/ZoneOffset;)V

    aput-object v11, v7, v8

    move v0, v5

    move-object v11, v7

    goto :goto_3

    :cond_5
    move v0, v5

    goto :goto_3

    :cond_6
    move-wide/from16 v12, v18

    :goto_3
    goto :goto_0

    :cond_7
    const/16 v0, 0x77c

    if-gt v0, v1, :cond_8

    if-ge v1, v4, :cond_8

    .line 23
    invoke-interface {v3, v2, v11}, Ljava/util/concurrent/ConcurrentMap;->putIfAbsent(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    :cond_8
    return-object v11

    :cond_9
    const/4 v10, 0x1

    const-wide/16 v20, 0x1

    .line 24
    iget-object v0, v0, Lj$/time/zone/ZoneRules;->f:[Lj$/time/zone/d;

    array-length v5, v0

    new-array v6, v5, [Lj$/time/zone/b;

    move v8, v7

    :goto_4
    if-ge v8, v5, :cond_10

    .line 25
    aget-object v9, v0, v8

    .line 26
    iget-object v11, v9, Lj$/time/zone/d;->h:Lj$/time/ZoneOffset;

    .line 27
    iget-object v12, v9, Lj$/time/zone/d;->c:Lj$/time/DayOfWeek;

    iget-byte v13, v9, Lj$/time/zone/d;->b:B

    .line 28
    iget-object v14, v9, Lj$/time/zone/d;->a:Lj$/time/j;

    .line 29
    const-string v15, "month"

    if-gez v13, :cond_b

    move/from16 v16, v10

    .line 30
    sget-object v10, Lj$/time/chrono/r;->c:Lj$/time/chrono/r;

    move/from16 v18, v5

    int-to-long v4, v1

    invoke-virtual {v10, v4, v5}, Lj$/time/chrono/a;->G(J)Z

    move-result v10

    invoke-virtual {v14, v10}, Lj$/time/j;->E(Z)I

    move-result v10

    add-int/lit8 v10, v10, 0x1

    add-int/2addr v10, v13

    sget-object v13, Lj$/time/LocalDate;->d:Lj$/time/LocalDate;

    .line 31
    sget-object v13, Lj$/time/temporal/a;->YEAR:Lj$/time/temporal/a;

    invoke-virtual {v13, v4, v5}, Lj$/time/temporal/a;->v(J)V

    .line 32
    invoke-static {v14, v15}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 33
    sget-object v4, Lj$/time/temporal/a;->DAY_OF_MONTH:Lj$/time/temporal/a;

    move/from16 v19, v8

    int-to-long v7, v10

    invoke-virtual {v4, v7, v8}, Lj$/time/temporal/a;->v(J)V

    .line 34
    invoke-virtual {v14}, Lj$/time/j;->getValue()I

    move-result v4

    invoke-static {v1, v4, v10}, Lj$/time/LocalDate;->E(III)Lj$/time/LocalDate;

    move-result-object v4

    if-eqz v12, :cond_a

    .line 35
    invoke-virtual {v12}, Lj$/time/DayOfWeek;->getValue()I

    move-result v7

    .line 36
    new-instance v8, Lj$/time/temporal/l;

    move/from16 v10, v16

    invoke-direct {v8, v7, v10}, Lj$/time/temporal/l;-><init>(IB)V

    .line 37
    invoke-virtual {v4, v8}, Lj$/time/LocalDate;->Z(Lj$/time/temporal/k;)Lj$/time/LocalDate;

    move-result-object v4

    goto :goto_5

    :cond_a
    move/from16 v10, v16

    goto :goto_5

    :cond_b
    move/from16 v18, v5

    move/from16 v19, v8

    .line 38
    sget-object v4, Lj$/time/LocalDate;->d:Lj$/time/LocalDate;

    .line 39
    sget-object v4, Lj$/time/temporal/a;->YEAR:Lj$/time/temporal/a;

    int-to-long v7, v1

    invoke-virtual {v4, v7, v8}, Lj$/time/temporal/a;->v(J)V

    .line 40
    invoke-static {v14, v15}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 41
    sget-object v4, Lj$/time/temporal/a;->DAY_OF_MONTH:Lj$/time/temporal/a;

    int-to-long v7, v13

    invoke-virtual {v4, v7, v8}, Lj$/time/temporal/a;->v(J)V

    .line 42
    invoke-virtual {v14}, Lj$/time/j;->getValue()I

    move-result v4

    invoke-static {v1, v4, v13}, Lj$/time/LocalDate;->E(III)Lj$/time/LocalDate;

    move-result-object v4

    if-eqz v12, :cond_c

    .line 43
    invoke-virtual {v12}, Lj$/time/DayOfWeek;->getValue()I

    move-result v7

    .line 44
    new-instance v8, Lj$/time/temporal/l;

    const/4 v5, 0x0

    invoke-direct {v8, v7, v5}, Lj$/time/temporal/l;-><init>(IB)V

    .line 45
    invoke-virtual {v4, v8}, Lj$/time/LocalDate;->Z(Lj$/time/temporal/k;)Lj$/time/LocalDate;

    move-result-object v4

    .line 46
    :cond_c
    :goto_5
    iget-boolean v7, v9, Lj$/time/zone/d;->e:Z

    if-eqz v7, :cond_d

    move-wide/from16 v7, v20

    .line 47
    invoke-virtual {v4, v7, v8}, Lj$/time/LocalDate;->T(J)Lj$/time/LocalDate;

    move-result-object v4

    goto :goto_6

    :cond_d
    move-wide/from16 v7, v20

    .line 48
    :goto_6
    iget-object v12, v9, Lj$/time/zone/d;->d:Lj$/time/i;

    invoke-static {v4, v12}, Lj$/time/LocalDateTime;->F(Lj$/time/LocalDate;Lj$/time/i;)Lj$/time/LocalDateTime;

    move-result-object v4

    .line 49
    iget-object v12, v9, Lj$/time/zone/d;->f:Lj$/time/zone/c;

    iget-object v13, v9, Lj$/time/zone/d;->g:Lj$/time/ZoneOffset;

    .line 50
    invoke-virtual {v12}, Ljava/lang/Enum;->ordinal()I

    move-result v12

    if-eqz v12, :cond_e

    const/4 v14, 0x2

    if-ne v12, v14, :cond_f

    .line 51
    invoke-virtual {v11}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    move-result v12

    invoke-virtual {v13}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    move-result v13

    sub-int/2addr v12, v13

    int-to-long v12, v12

    .line 52
    invoke-virtual {v4, v12, v13}, Lj$/time/LocalDateTime;->J(J)Lj$/time/LocalDateTime;

    move-result-object v4

    goto :goto_7

    .line 53
    :cond_e
    invoke-virtual {v11}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    move-result v12

    sget-object v13, Lj$/time/ZoneOffset;->UTC:Lj$/time/ZoneOffset;

    invoke-virtual {v13}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    move-result v13

    sub-int/2addr v12, v13

    int-to-long v12, v12

    .line 54
    invoke-virtual {v4, v12, v13}, Lj$/time/LocalDateTime;->J(J)Lj$/time/LocalDateTime;

    move-result-object v4

    .line 55
    :cond_f
    :goto_7
    new-instance v12, Lj$/time/zone/b;

    iget-object v9, v9, Lj$/time/zone/d;->i:Lj$/time/ZoneOffset;

    invoke-direct {v12, v4, v11, v9}, Lj$/time/zone/b;-><init>(Lj$/time/LocalDateTime;Lj$/time/ZoneOffset;Lj$/time/ZoneOffset;)V

    .line 56
    aput-object v12, v6, v19

    add-int/lit8 v4, v19, 0x1

    move-wide/from16 v20, v7

    move v8, v4

    move/from16 v5, v18

    const/16 v4, 0x834

    goto/16 :goto_4

    :cond_10
    if-ge v1, v4, :cond_11

    .line 57
    invoke-interface {v3, v2, v6}, Ljava/util/concurrent/ConcurrentMap;->putIfAbsent(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    :cond_11
    return-object v6
.end method

.method public final d(Lj$/time/LocalDateTime;)Ljava/lang/Object;
    .locals 9

    .line 1
    const/4 v0, 0x0

    .line 2
    iget-object v1, p0, Lj$/time/zone/ZoneRules;->b:[Lj$/time/ZoneOffset;

    .line 3
    .line 4
    const/4 v2, 0x0

    .line 5
    iget-object v3, p0, Lj$/time/zone/ZoneRules;->g:Ljava/util/TimeZone;

    .line 6
    .line 7
    if-eqz v3, :cond_2

    .line 8
    .line 9
    iget-object v4, p1, Lj$/time/LocalDateTime;->a:Lj$/time/LocalDate;

    .line 10
    .line 11
    iget v4, v4, Lj$/time/LocalDate;->a:I

    .line 12
    .line 13
    invoke-virtual {p0, v4}, Lj$/time/zone/ZoneRules;->b(I)[Lj$/time/zone/b;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    array-length v4, p0

    .line 18
    if-nez v4, :cond_0

    .line 19
    .line 20
    aget-object p0, v1, v2

    .line 21
    .line 22
    invoke-static {p1, p0}, Lj$/com/android/tools/r8/c;->q(Lj$/time/chrono/e;Lj$/time/ZoneOffset;)J

    .line 23
    .line 24
    .line 25
    move-result-wide p0

    .line 26
    const-wide/16 v0, 0x3e8

    .line 27
    .line 28
    mul-long/2addr p0, v0

    .line 29
    invoke-virtual {v3, p0, p1}, Ljava/util/TimeZone;->getOffset(J)I

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    invoke-static {p0}, Lj$/time/zone/ZoneRules;->i(I)Lj$/time/ZoneOffset;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    return-object p0

    .line 38
    :cond_0
    :goto_0
    if-ge v2, v4, :cond_8

    .line 39
    .line 40
    aget-object v0, p0, v2

    .line 41
    .line 42
    invoke-static {p1, v0}, Lj$/time/zone/ZoneRules;->a(Lj$/time/LocalDateTime;Lj$/time/zone/b;)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    instance-of v3, v1, Lj$/time/zone/b;

    .line 47
    .line 48
    if-nez v3, :cond_1

    .line 49
    .line 50
    iget-object v0, v0, Lj$/time/zone/b;->c:Lj$/time/ZoneOffset;

    .line 51
    .line 52
    invoke-virtual {v1, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    if-nez v0, :cond_1

    .line 57
    .line 58
    add-int/lit8 v2, v2, 0x1

    .line 59
    .line 60
    move-object v0, v1

    .line 61
    goto :goto_0

    .line 62
    :cond_1
    move-object p0, v1

    .line 63
    return-object p0

    .line 64
    :cond_2
    iget-object v3, p0, Lj$/time/zone/ZoneRules;->c:[J

    .line 65
    .line 66
    array-length v3, v3

    .line 67
    if-nez v3, :cond_3

    .line 68
    .line 69
    aget-object p0, v1, v2

    .line 70
    .line 71
    return-object p0

    .line 72
    :cond_3
    iget-object v1, p0, Lj$/time/zone/ZoneRules;->f:[Lj$/time/zone/d;

    .line 73
    .line 74
    array-length v1, v1

    .line 75
    iget-object v3, p0, Lj$/time/zone/ZoneRules;->d:[Lj$/time/LocalDateTime;

    .line 76
    .line 77
    const/4 v4, 0x1

    .line 78
    if-lez v1, :cond_9

    .line 79
    .line 80
    array-length v1, v3

    .line 81
    sub-int/2addr v1, v4

    .line 82
    aget-object v1, v3, v1

    .line 83
    .line 84
    if-eqz v1, :cond_4

    .line 85
    .line 86
    invoke-virtual {p1, v1}, Lj$/time/LocalDateTime;->D(Lj$/time/LocalDateTime;)I

    .line 87
    .line 88
    .line 89
    move-result v1

    .line 90
    if-lez v1, :cond_5

    .line 91
    .line 92
    goto :goto_1

    .line 93
    :cond_4
    iget-object v5, p1, Lj$/time/LocalDateTime;->a:Lj$/time/LocalDate;

    .line 94
    .line 95
    invoke-interface {v5}, Lj$/time/chrono/b;->toEpochDay()J

    .line 96
    .line 97
    .line 98
    move-result-wide v5

    .line 99
    iget-object v7, v1, Lj$/time/LocalDateTime;->a:Lj$/time/LocalDate;

    .line 100
    .line 101
    invoke-interface {v7}, Lj$/time/chrono/b;->toEpochDay()J

    .line 102
    .line 103
    .line 104
    move-result-wide v7

    .line 105
    cmp-long v5, v5, v7

    .line 106
    .line 107
    if-gtz v5, :cond_6

    .line 108
    .line 109
    if-nez v5, :cond_5

    .line 110
    .line 111
    iget-object v5, p1, Lj$/time/LocalDateTime;->b:Lj$/time/i;

    .line 112
    .line 113
    invoke-virtual {v5}, Lj$/time/i;->P()J

    .line 114
    .line 115
    .line 116
    move-result-wide v5

    .line 117
    iget-object v1, v1, Lj$/time/LocalDateTime;->b:Lj$/time/i;

    .line 118
    .line 119
    invoke-virtual {v1}, Lj$/time/i;->P()J

    .line 120
    .line 121
    .line 122
    move-result-wide v7

    .line 123
    cmp-long v1, v5, v7

    .line 124
    .line 125
    if-gtz v1, :cond_6

    .line 126
    .line 127
    :cond_5
    move v1, v2

    .line 128
    goto :goto_2

    .line 129
    :cond_6
    :goto_1
    move v1, v4

    .line 130
    :goto_2
    if-eqz v1, :cond_9

    .line 131
    .line 132
    iget-object v1, p1, Lj$/time/LocalDateTime;->a:Lj$/time/LocalDate;

    .line 133
    .line 134
    iget v1, v1, Lj$/time/LocalDate;->a:I

    .line 135
    .line 136
    invoke-virtual {p0, v1}, Lj$/time/zone/ZoneRules;->b(I)[Lj$/time/zone/b;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    array-length v1, p0

    .line 141
    :goto_3
    if-ge v2, v1, :cond_8

    .line 142
    .line 143
    aget-object v0, p0, v2

    .line 144
    .line 145
    invoke-static {p1, v0}, Lj$/time/zone/ZoneRules;->a(Lj$/time/LocalDateTime;Lj$/time/zone/b;)Ljava/lang/Object;

    .line 146
    .line 147
    .line 148
    move-result-object v3

    .line 149
    instance-of v4, v3, Lj$/time/zone/b;

    .line 150
    .line 151
    if-nez v4, :cond_7

    .line 152
    .line 153
    iget-object v0, v0, Lj$/time/zone/b;->c:Lj$/time/ZoneOffset;

    .line 154
    .line 155
    invoke-virtual {v3, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 156
    .line 157
    .line 158
    move-result v0

    .line 159
    if-nez v0, :cond_7

    .line 160
    .line 161
    add-int/lit8 v2, v2, 0x1

    .line 162
    .line 163
    move-object v0, v3

    .line 164
    goto :goto_3

    .line 165
    :cond_7
    move-object p0, v3

    .line 166
    goto :goto_6

    .line 167
    :cond_8
    move-object p0, v0

    .line 168
    goto :goto_6

    .line 169
    :cond_9
    invoke-static {v3, p1}, Ljava/util/Arrays;->binarySearch([Ljava/lang/Object;Ljava/lang/Object;)I

    .line 170
    .line 171
    .line 172
    move-result p1

    .line 173
    const/4 v0, -0x1

    .line 174
    iget-object p0, p0, Lj$/time/zone/ZoneRules;->e:[Lj$/time/ZoneOffset;

    .line 175
    .line 176
    if-ne p1, v0, :cond_a

    .line 177
    .line 178
    aget-object p0, p0, v2

    .line 179
    .line 180
    goto :goto_6

    .line 181
    :cond_a
    if-gez p1, :cond_b

    .line 182
    .line 183
    neg-int p1, p1

    .line 184
    add-int/lit8 p1, p1, -0x2

    .line 185
    .line 186
    goto :goto_4

    .line 187
    :cond_b
    array-length v0, v3

    .line 188
    sub-int/2addr v0, v4

    .line 189
    if-ge p1, v0, :cond_c

    .line 190
    .line 191
    aget-object v0, v3, p1

    .line 192
    .line 193
    add-int/lit8 v1, p1, 0x1

    .line 194
    .line 195
    aget-object v2, v3, v1

    .line 196
    .line 197
    invoke-virtual {v0, v2}, Lj$/time/LocalDateTime;->equals(Ljava/lang/Object;)Z

    .line 198
    .line 199
    .line 200
    move-result v0

    .line 201
    if-eqz v0, :cond_c

    .line 202
    .line 203
    move p1, v1

    .line 204
    :cond_c
    :goto_4
    and-int/lit8 v0, p1, 0x1

    .line 205
    .line 206
    if-nez v0, :cond_e

    .line 207
    .line 208
    aget-object v0, v3, p1

    .line 209
    .line 210
    add-int/lit8 v1, p1, 0x1

    .line 211
    .line 212
    aget-object v1, v3, v1

    .line 213
    .line 214
    div-int/lit8 p1, p1, 0x2

    .line 215
    .line 216
    aget-object v2, p0, p1

    .line 217
    .line 218
    add-int/2addr p1, v4

    .line 219
    aget-object p0, p0, p1

    .line 220
    .line 221
    invoke-virtual {p0}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    .line 222
    .line 223
    .line 224
    move-result p1

    .line 225
    invoke-virtual {v2}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    .line 226
    .line 227
    .line 228
    move-result v3

    .line 229
    if-le p1, v3, :cond_d

    .line 230
    .line 231
    new-instance p1, Lj$/time/zone/b;

    .line 232
    .line 233
    invoke-direct {p1, v0, v2, p0}, Lj$/time/zone/b;-><init>(Lj$/time/LocalDateTime;Lj$/time/ZoneOffset;Lj$/time/ZoneOffset;)V

    .line 234
    .line 235
    .line 236
    goto :goto_5

    .line 237
    :cond_d
    new-instance p1, Lj$/time/zone/b;

    .line 238
    .line 239
    invoke-direct {p1, v1, v2, p0}, Lj$/time/zone/b;-><init>(Lj$/time/LocalDateTime;Lj$/time/ZoneOffset;Lj$/time/ZoneOffset;)V

    .line 240
    .line 241
    .line 242
    :goto_5
    move-object p0, p1

    .line 243
    goto :goto_6

    .line 244
    :cond_e
    div-int/lit8 p1, p1, 0x2

    .line 245
    .line 246
    add-int/2addr p1, v4

    .line 247
    aget-object p0, p0, p1

    .line 248
    .line 249
    :goto_6
    return-object p0
.end method

.method public final e(Lj$/time/LocalDateTime;)Lj$/time/zone/b;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lj$/time/zone/ZoneRules;->d(Lj$/time/LocalDateTime;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    instance-of p1, p0, Lj$/time/zone/b;

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    check-cast p0, Lj$/time/zone/b;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    return-object p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Lj$/time/zone/ZoneRules;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Lj$/time/zone/ZoneRules;

    .line 10
    .line 11
    iget-object v1, p0, Lj$/time/zone/ZoneRules;->g:Ljava/util/TimeZone;

    .line 12
    .line 13
    iget-object v3, p1, Lj$/time/zone/ZoneRules;->g:Ljava/util/TimeZone;

    .line 14
    .line 15
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    iget-object v1, p0, Lj$/time/zone/ZoneRules;->a:[J

    .line 22
    .line 23
    iget-object v3, p1, Lj$/time/zone/ZoneRules;->a:[J

    .line 24
    .line 25
    invoke-static {v1, v3}, Ljava/util/Arrays;->equals([J[J)Z

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    if-eqz v1, :cond_0

    .line 30
    .line 31
    iget-object v1, p0, Lj$/time/zone/ZoneRules;->b:[Lj$/time/ZoneOffset;

    .line 32
    .line 33
    iget-object v3, p1, Lj$/time/zone/ZoneRules;->b:[Lj$/time/ZoneOffset;

    .line 34
    .line 35
    invoke-static {v1, v3}, Ljava/util/Arrays;->equals([Ljava/lang/Object;[Ljava/lang/Object;)Z

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    if-eqz v1, :cond_0

    .line 40
    .line 41
    iget-object v1, p0, Lj$/time/zone/ZoneRules;->c:[J

    .line 42
    .line 43
    iget-object v3, p1, Lj$/time/zone/ZoneRules;->c:[J

    .line 44
    .line 45
    invoke-static {v1, v3}, Ljava/util/Arrays;->equals([J[J)Z

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    if-eqz v1, :cond_0

    .line 50
    .line 51
    iget-object v1, p0, Lj$/time/zone/ZoneRules;->e:[Lj$/time/ZoneOffset;

    .line 52
    .line 53
    iget-object v3, p1, Lj$/time/zone/ZoneRules;->e:[Lj$/time/ZoneOffset;

    .line 54
    .line 55
    invoke-static {v1, v3}, Ljava/util/Arrays;->equals([Ljava/lang/Object;[Ljava/lang/Object;)Z

    .line 56
    .line 57
    .line 58
    move-result v1

    .line 59
    if-eqz v1, :cond_0

    .line 60
    .line 61
    iget-object p0, p0, Lj$/time/zone/ZoneRules;->f:[Lj$/time/zone/d;

    .line 62
    .line 63
    iget-object p1, p1, Lj$/time/zone/ZoneRules;->f:[Lj$/time/zone/d;

    .line 64
    .line 65
    invoke-static {p0, p1}, Ljava/util/Arrays;->equals([Ljava/lang/Object;[Ljava/lang/Object;)Z

    .line 66
    .line 67
    .line 68
    move-result p0

    .line 69
    if-nez p0, :cond_1

    .line 70
    .line 71
    :cond_0
    move v0, v2

    .line 72
    :cond_1
    return v0
.end method

.method public final f(Lj$/time/LocalDateTime;)Ljava/util/List;
    .locals 2

    .line 1
    invoke-virtual {p0, p1}, Lj$/time/zone/ZoneRules;->d(Lj$/time/LocalDateTime;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    instance-of p1, p0, Lj$/time/zone/b;

    .line 6
    .line 7
    if-eqz p1, :cond_1

    .line 8
    .line 9
    check-cast p0, Lj$/time/zone/b;

    .line 10
    .line 11
    iget-object p1, p0, Lj$/time/zone/b;->c:Lj$/time/ZoneOffset;

    .line 12
    .line 13
    iget-object p0, p0, Lj$/time/zone/b;->d:Lj$/time/ZoneOffset;

    .line 14
    .line 15
    invoke-virtual {p0}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    invoke-virtual {p1}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    if-le v0, v1, :cond_0

    .line 24
    .line 25
    sget-object p0, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    const/4 v0, 0x2

    .line 29
    new-array v0, v0, [Ljava/lang/Object;

    .line 30
    .line 31
    const/4 v1, 0x0

    .line 32
    aput-object p1, v0, v1

    .line 33
    .line 34
    const/4 p1, 0x1

    .line 35
    aput-object p0, v0, p1

    .line 36
    .line 37
    invoke-static {v0}, Lj$/com/android/tools/r8/c;->F([Ljava/lang/Object;)Ljava/util/List;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    goto :goto_0

    .line 42
    :cond_1
    check-cast p0, Lj$/time/ZoneOffset;

    .line 43
    .line 44
    invoke-static {p0}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    :goto_0
    return-object p0
.end method

.method public final g(Lj$/time/Instant;)Z
    .locals 4

    .line 1
    iget-object v0, p0, Lj$/time/zone/ZoneRules;->g:Ljava/util/TimeZone;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Ljava/util/TimeZone;->getRawOffset()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    invoke-static {v0}, Lj$/time/zone/ZoneRules;->i(I)Lj$/time/ZoneOffset;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iget-object v0, p0, Lj$/time/zone/ZoneRules;->c:[J

    .line 15
    .line 16
    array-length v0, v0

    .line 17
    iget-object v1, p0, Lj$/time/zone/ZoneRules;->b:[Lj$/time/ZoneOffset;

    .line 18
    .line 19
    if-nez v0, :cond_1

    .line 20
    .line 21
    const/4 v0, 0x0

    .line 22
    aget-object v0, v1, v0

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_1
    invoke-virtual {p1}, Lj$/time/Instant;->getEpochSecond()J

    .line 26
    .line 27
    .line 28
    move-result-wide v2

    .line 29
    iget-object v0, p0, Lj$/time/zone/ZoneRules;->a:[J

    .line 30
    .line 31
    invoke-static {v0, v2, v3}, Ljava/util/Arrays;->binarySearch([JJ)I

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    if-gez v0, :cond_2

    .line 36
    .line 37
    neg-int v0, v0

    .line 38
    add-int/lit8 v0, v0, -0x2

    .line 39
    .line 40
    :cond_2
    add-int/lit8 v0, v0, 0x1

    .line 41
    .line 42
    aget-object v0, v1, v0

    .line 43
    .line 44
    :goto_0
    invoke-virtual {p0, p1}, Lj$/time/zone/ZoneRules;->getOffset(Lj$/time/Instant;)Lj$/time/ZoneOffset;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    invoke-virtual {v0, p0}, Lj$/time/ZoneOffset;->equals(Ljava/lang/Object;)Z

    .line 49
    .line 50
    .line 51
    move-result p0

    .line 52
    xor-int/lit8 p0, p0, 0x1

    .line 53
    .line 54
    return p0
.end method

.method public getOffset(Lj$/time/Instant;)Lj$/time/ZoneOffset;
    .locals 8

    .line 1
    iget-object v0, p0, Lj$/time/zone/ZoneRules;->g:Ljava/util/TimeZone;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p1}, Lj$/time/Instant;->toEpochMilli()J

    .line 6
    .line 7
    .line 8
    move-result-wide p0

    .line 9
    invoke-virtual {v0, p0, p1}, Ljava/util/TimeZone;->getOffset(J)I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    invoke-static {p0}, Lj$/time/zone/ZoneRules;->i(I)Lj$/time/ZoneOffset;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    goto :goto_1

    .line 18
    :cond_0
    iget-object v0, p0, Lj$/time/zone/ZoneRules;->c:[J

    .line 19
    .line 20
    array-length v1, v0

    .line 21
    const/4 v2, 0x0

    .line 22
    if-nez v1, :cond_1

    .line 23
    .line 24
    iget-object p0, p0, Lj$/time/zone/ZoneRules;->b:[Lj$/time/ZoneOffset;

    .line 25
    .line 26
    aget-object p0, p0, v2

    .line 27
    .line 28
    goto :goto_1

    .line 29
    :cond_1
    invoke-virtual {p1}, Lj$/time/Instant;->getEpochSecond()J

    .line 30
    .line 31
    .line 32
    move-result-wide v3

    .line 33
    iget-object p1, p0, Lj$/time/zone/ZoneRules;->f:[Lj$/time/zone/d;

    .line 34
    .line 35
    array-length p1, p1

    .line 36
    iget-object v5, p0, Lj$/time/zone/ZoneRules;->e:[Lj$/time/ZoneOffset;

    .line 37
    .line 38
    if-lez p1, :cond_4

    .line 39
    .line 40
    add-int/lit8 v1, v1, -0x1

    .line 41
    .line 42
    aget-wide v6, v0, v1

    .line 43
    .line 44
    cmp-long p1, v3, v6

    .line 45
    .line 46
    if-lez p1, :cond_4

    .line 47
    .line 48
    array-length p1, v5

    .line 49
    add-int/lit8 p1, p1, -0x1

    .line 50
    .line 51
    aget-object p1, v5, p1

    .line 52
    .line 53
    invoke-static {v3, v4, p1}, Lj$/time/zone/ZoneRules;->c(JLj$/time/ZoneOffset;)I

    .line 54
    .line 55
    .line 56
    move-result p1

    .line 57
    invoke-virtual {p0, p1}, Lj$/time/zone/ZoneRules;->b(I)[Lj$/time/zone/b;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    const/4 p1, 0x0

    .line 62
    :goto_0
    array-length v0, p0

    .line 63
    if-ge v2, v0, :cond_3

    .line 64
    .line 65
    aget-object p1, p0, v2

    .line 66
    .line 67
    iget-wide v0, p1, Lj$/time/zone/b;->a:J

    .line 68
    .line 69
    cmp-long v0, v3, v0

    .line 70
    .line 71
    if-gez v0, :cond_2

    .line 72
    .line 73
    iget-object p0, p1, Lj$/time/zone/b;->c:Lj$/time/ZoneOffset;

    .line 74
    .line 75
    goto :goto_1

    .line 76
    :cond_2
    add-int/lit8 v2, v2, 0x1

    .line 77
    .line 78
    goto :goto_0

    .line 79
    :cond_3
    iget-object p0, p1, Lj$/time/zone/b;->d:Lj$/time/ZoneOffset;

    .line 80
    .line 81
    goto :goto_1

    .line 82
    :cond_4
    invoke-static {v0, v3, v4}, Ljava/util/Arrays;->binarySearch([JJ)I

    .line 83
    .line 84
    .line 85
    move-result p0

    .line 86
    if-gez p0, :cond_5

    .line 87
    .line 88
    neg-int p0, p0

    .line 89
    add-int/lit8 p0, p0, -0x2

    .line 90
    .line 91
    :cond_5
    add-int/lit8 p0, p0, 0x1

    .line 92
    .line 93
    aget-object p0, v5, p0

    .line 94
    .line 95
    :goto_1
    return-object p0
.end method

.method public final h()Z
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    iget-object v3, v0, Lj$/time/zone/ZoneRules;->g:Ljava/util/TimeZone;

    .line 6
    .line 7
    if-eqz v3, :cond_7

    .line 8
    .line 9
    invoke-virtual {v3}, Ljava/util/TimeZone;->useDaylightTime()Z

    .line 10
    .line 11
    .line 12
    move-result v4

    .line 13
    if-nez v4, :cond_8

    .line 14
    .line 15
    invoke-virtual {v3}, Ljava/util/TimeZone;->getDSTSavings()I

    .line 16
    .line 17
    .line 18
    move-result v4

    .line 19
    if-nez v4, :cond_8

    .line 20
    .line 21
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 22
    .line 23
    .line 24
    move-result-object v4

    .line 25
    invoke-virtual {v4}, Lj$/time/Instant;->getEpochSecond()J

    .line 26
    .line 27
    .line 28
    move-result-wide v5

    .line 29
    invoke-virtual {v4}, Lj$/time/Instant;->getNano()I

    .line 30
    .line 31
    .line 32
    move-result v7

    .line 33
    const-wide/16 v8, 0x1

    .line 34
    .line 35
    if-lez v7, :cond_0

    .line 36
    .line 37
    const-wide v10, 0x7fffffffffffffffL

    .line 38
    .line 39
    .line 40
    .line 41
    .line 42
    cmp-long v7, v5, v10

    .line 43
    .line 44
    if-gez v7, :cond_0

    .line 45
    .line 46
    add-long/2addr v5, v8

    .line 47
    :cond_0
    invoke-virtual {v0, v4}, Lj$/time/zone/ZoneRules;->getOffset(Lj$/time/Instant;)Lj$/time/ZoneOffset;

    .line 48
    .line 49
    .line 50
    move-result-object v4

    .line 51
    invoke-static {v5, v6, v4}, Lj$/time/zone/ZoneRules;->c(JLj$/time/ZoneOffset;)I

    .line 52
    .line 53
    .line 54
    move-result v4

    .line 55
    invoke-virtual {v0, v4}, Lj$/time/zone/ZoneRules;->b(I)[Lj$/time/zone/b;

    .line 56
    .line 57
    .line 58
    move-result-object v7

    .line 59
    array-length v10, v7

    .line 60
    sub-int/2addr v10, v2

    .line 61
    :goto_0
    if-ltz v10, :cond_1

    .line 62
    .line 63
    aget-object v11, v7, v10

    .line 64
    .line 65
    iget-wide v12, v11, Lj$/time/zone/b;->a:J

    .line 66
    .line 67
    cmp-long v12, v5, v12

    .line 68
    .line 69
    if-gtz v12, :cond_6

    .line 70
    .line 71
    add-int/lit8 v10, v10, -0x1

    .line 72
    .line 73
    goto :goto_0

    .line 74
    :cond_1
    const/16 v7, 0x708

    .line 75
    .line 76
    const/4 v11, 0x0

    .line 77
    if-le v4, v7, :cond_6

    .line 78
    .line 79
    sub-int/2addr v4, v2

    .line 80
    invoke-virtual {v0, v4}, Lj$/time/zone/ZoneRules;->b(I)[Lj$/time/zone/b;

    .line 81
    .line 82
    .line 83
    move-result-object v4

    .line 84
    array-length v10, v4

    .line 85
    sub-int/2addr v10, v2

    .line 86
    :goto_1
    if-ltz v10, :cond_3

    .line 87
    .line 88
    aget-object v12, v4, v10

    .line 89
    .line 90
    iget-wide v13, v12, Lj$/time/zone/b;->a:J

    .line 91
    .line 92
    cmp-long v13, v5, v13

    .line 93
    .line 94
    if-lez v13, :cond_2

    .line 95
    .line 96
    move-object v11, v12

    .line 97
    goto :goto_4

    .line 98
    :cond_2
    add-int/lit8 v10, v10, -0x1

    .line 99
    .line 100
    goto :goto_1

    .line 101
    :cond_3
    const-wide/32 v12, 0x1da9c00

    .line 102
    .line 103
    .line 104
    sub-long v12, v5, v12

    .line 105
    .line 106
    sget-boolean v4, Lj$/time/b;->a:Z

    .line 107
    .line 108
    sget-object v4, Lj$/time/a;->c:Lj$/time/a;

    .line 109
    .line 110
    invoke-virtual {v4}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 111
    .line 112
    .line 113
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 114
    .line 115
    .line 116
    move-result-wide v14

    .line 117
    const-wide/16 v16, 0x3e8

    .line 118
    .line 119
    div-long v14, v14, v16

    .line 120
    .line 121
    const-wide/32 v18, 0x1e7cb00

    .line 122
    .line 123
    .line 124
    add-long v14, v14, v18

    .line 125
    .line 126
    invoke-static {v12, v13, v14, v15}, Ljava/lang/Math;->min(JJ)J

    .line 127
    .line 128
    .line 129
    move-result-wide v12

    .line 130
    sub-long v8, v5, v8

    .line 131
    .line 132
    mul-long v8, v8, v16

    .line 133
    .line 134
    invoke-virtual {v3, v8, v9}, Ljava/util/TimeZone;->getOffset(J)I

    .line 135
    .line 136
    .line 137
    move-result v4

    .line 138
    invoke-static {v7, v2, v2}, Lj$/time/LocalDate;->P(III)Lj$/time/LocalDate;

    .line 139
    .line 140
    .line 141
    move-result-object v7

    .line 142
    invoke-virtual {v7}, Lj$/time/LocalDate;->toEpochDay()J

    .line 143
    .line 144
    .line 145
    move-result-wide v7

    .line 146
    const-wide/32 v9, 0x15180

    .line 147
    .line 148
    .line 149
    mul-long/2addr v7, v9

    .line 150
    :goto_2
    cmp-long v9, v7, v12

    .line 151
    .line 152
    if-gtz v9, :cond_6

    .line 153
    .line 154
    mul-long v9, v12, v16

    .line 155
    .line 156
    invoke-virtual {v3, v9, v10}, Ljava/util/TimeZone;->getOffset(J)I

    .line 157
    .line 158
    .line 159
    move-result v9

    .line 160
    if-eq v4, v9, :cond_5

    .line 161
    .line 162
    invoke-static {v9}, Lj$/time/zone/ZoneRules;->i(I)Lj$/time/ZoneOffset;

    .line 163
    .line 164
    .line 165
    move-result-object v3

    .line 166
    invoke-static {v12, v13, v3}, Lj$/time/zone/ZoneRules;->c(JLj$/time/ZoneOffset;)I

    .line 167
    .line 168
    .line 169
    move-result v3

    .line 170
    add-int/lit8 v4, v3, 0x1

    .line 171
    .line 172
    invoke-virtual {v0, v4}, Lj$/time/zone/ZoneRules;->b(I)[Lj$/time/zone/b;

    .line 173
    .line 174
    .line 175
    move-result-object v4

    .line 176
    array-length v7, v4

    .line 177
    sub-int/2addr v7, v2

    .line 178
    :goto_3
    if-ltz v7, :cond_4

    .line 179
    .line 180
    aget-object v11, v4, v7

    .line 181
    .line 182
    iget-wide v8, v11, Lj$/time/zone/b;->a:J

    .line 183
    .line 184
    cmp-long v8, v5, v8

    .line 185
    .line 186
    if-gtz v8, :cond_6

    .line 187
    .line 188
    add-int/lit8 v7, v7, -0x1

    .line 189
    .line 190
    goto :goto_3

    .line 191
    :cond_4
    invoke-virtual {v0, v3}, Lj$/time/zone/ZoneRules;->b(I)[Lj$/time/zone/b;

    .line 192
    .line 193
    .line 194
    move-result-object v0

    .line 195
    array-length v3, v0

    .line 196
    sub-int/2addr v3, v2

    .line 197
    aget-object v11, v0, v3

    .line 198
    .line 199
    goto :goto_4

    .line 200
    :cond_5
    const-wide/32 v9, 0x76a700

    .line 201
    .line 202
    .line 203
    sub-long/2addr v12, v9

    .line 204
    goto :goto_2

    .line 205
    :cond_6
    :goto_4
    if-nez v11, :cond_8

    .line 206
    .line 207
    goto :goto_5

    .line 208
    :cond_7
    iget-object v0, v0, Lj$/time/zone/ZoneRules;->c:[J

    .line 209
    .line 210
    array-length v0, v0

    .line 211
    if-nez v0, :cond_8

    .line 212
    .line 213
    :goto_5
    move v1, v2

    .line 214
    :cond_8
    return v1
.end method

.method public final hashCode()I
    .locals 2

    .line 1
    iget-object v0, p0, Lj$/time/zone/ZoneRules;->g:Ljava/util/TimeZone;

    .line 2
    .line 3
    invoke-static {v0}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-object v1, p0, Lj$/time/zone/ZoneRules;->a:[J

    .line 8
    .line 9
    invoke-static {v1}, Ljava/util/Arrays;->hashCode([J)I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    xor-int/2addr v0, v1

    .line 14
    iget-object v1, p0, Lj$/time/zone/ZoneRules;->b:[Lj$/time/ZoneOffset;

    .line 15
    .line 16
    invoke-static {v1}, Ljava/util/Arrays;->hashCode([Ljava/lang/Object;)I

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    xor-int/2addr v0, v1

    .line 21
    iget-object v1, p0, Lj$/time/zone/ZoneRules;->c:[J

    .line 22
    .line 23
    invoke-static {v1}, Ljava/util/Arrays;->hashCode([J)I

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    xor-int/2addr v0, v1

    .line 28
    iget-object v1, p0, Lj$/time/zone/ZoneRules;->e:[Lj$/time/ZoneOffset;

    .line 29
    .line 30
    invoke-static {v1}, Ljava/util/Arrays;->hashCode([Ljava/lang/Object;)I

    .line 31
    .line 32
    .line 33
    move-result v1

    .line 34
    xor-int/2addr v0, v1

    .line 35
    iget-object p0, p0, Lj$/time/zone/ZoneRules;->f:[Lj$/time/zone/d;

    .line 36
    .line 37
    invoke-static {p0}, Ljava/util/Arrays;->hashCode([Ljava/lang/Object;)I

    .line 38
    .line 39
    .line 40
    move-result p0

    .line 41
    xor-int/2addr v0, p0

    .line 42
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    const-string v0, "]"

    .line 2
    .line 3
    iget-object v1, p0, Lj$/time/zone/ZoneRules;->g:Ljava/util/TimeZone;

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    invoke-virtual {v1}, Ljava/util/TimeZone;->getID()Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    const-string v1, "ZoneRules[timeZone="

    .line 12
    .line 13
    invoke-static {v1, p0, v0}, Lj$/desugar/sun/nio/fs/h;->a(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    iget-object p0, p0, Lj$/time/zone/ZoneRules;->b:[Lj$/time/ZoneOffset;

    .line 19
    .line 20
    array-length v1, p0

    .line 21
    add-int/lit8 v1, v1, -0x1

    .line 22
    .line 23
    aget-object p0, p0, v1

    .line 24
    .line 25
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    const-string v1, "ZoneRules[currentStandardOffset="

    .line 30
    .line 31
    invoke-static {v1, p0, v0}, Lj$/desugar/sun/nio/fs/h;->a(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    :goto_0
    return-object p0
.end method
