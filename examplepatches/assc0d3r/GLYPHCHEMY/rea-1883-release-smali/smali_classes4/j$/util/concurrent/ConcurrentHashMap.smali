.class public Lj$/util/concurrent/ConcurrentHashMap;
.super Ljava/util/AbstractMap;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Ljava/util/concurrent/ConcurrentMap;
.implements Ljava/io/Serializable;
.implements Lj$/util/concurrent/ConcurrentMap;


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Lj$/util/concurrent/ConcurrentHashMap$KeySetView;
    }
.end annotation

.annotation system Ldalvik/annotation/Signature;
    value = {
        "<K:",
        "Ljava/lang/Object;",
        "V:",
        "Ljava/lang/Object;",
        ">",
        "Ljava/util/AbstractMap<",
        "TK;TV;>;",
        "Ljava/util/concurrent/ConcurrentMap<",
        "TK;TV;>;",
        "Ljava/io/Serializable;",
        "Lj$/util/concurrent/ConcurrentMap<",
        "TK;TV;>;"
    }
.end annotation


# static fields
.field public static final g:I

.field public static final h:Lj$/sun/misc/a;

.field public static final i:J

.field public static final j:J

.field public static final k:J

.field public static final l:J

.field public static final m:J

.field public static final n:I

.field public static final o:I

.field private static final serialPersistentFields:[Ljava/io/ObjectStreamField;

.field private static final serialVersionUID:J = 0x6499de129d87293dL


# instance fields
.field public volatile transient a:[Lj$/util/concurrent/k;

.field public volatile transient b:[Lj$/util/concurrent/k;

.field private volatile transient baseCount:J

.field public volatile transient c:[Lj$/util/concurrent/c;

.field private volatile transient cellsBusy:I

.field public transient d:Lj$/util/concurrent/ConcurrentHashMap$KeySetView;

.field public transient e:Lj$/util/concurrent/r;

.field public transient f:Lj$/util/concurrent/e;

.field private volatile transient sizeCtl:I

.field private volatile transient transferIndex:I


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    invoke-static {}, Ljava/lang/Runtime;->getRuntime()Ljava/lang/Runtime;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Ljava/lang/Runtime;->availableProcessors()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    sput v0, Lj$/util/concurrent/ConcurrentHashMap;->g:I

    .line 10
    .line 11
    new-instance v0, Ljava/io/ObjectStreamField;

    .line 12
    .line 13
    const-string v1, "segments"

    .line 14
    .line 15
    const-class v2, [Lj$/util/concurrent/m;

    .line 16
    .line 17
    invoke-direct {v0, v1, v2}, Ljava/io/ObjectStreamField;-><init>(Ljava/lang/String;Ljava/lang/Class;)V

    .line 18
    .line 19
    .line 20
    const/4 v1, 0x3

    .line 21
    new-array v1, v1, [Ljava/io/ObjectStreamField;

    .line 22
    .line 23
    const/4 v2, 0x0

    .line 24
    aput-object v0, v1, v2

    .line 25
    .line 26
    new-instance v0, Ljava/io/ObjectStreamField;

    .line 27
    .line 28
    const-string v2, "segmentMask"

    .line 29
    .line 30
    sget-object v3, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 31
    .line 32
    invoke-direct {v0, v2, v3}, Ljava/io/ObjectStreamField;-><init>(Ljava/lang/String;Ljava/lang/Class;)V

    .line 33
    .line 34
    .line 35
    const/4 v2, 0x1

    .line 36
    aput-object v0, v1, v2

    .line 37
    .line 38
    new-instance v0, Ljava/io/ObjectStreamField;

    .line 39
    .line 40
    const-string v2, "segmentShift"

    .line 41
    .line 42
    invoke-direct {v0, v2, v3}, Ljava/io/ObjectStreamField;-><init>(Ljava/lang/String;Ljava/lang/Class;)V

    .line 43
    .line 44
    .line 45
    const/4 v2, 0x2

    .line 46
    aput-object v0, v1, v2

    .line 47
    .line 48
    sput-object v1, Lj$/util/concurrent/ConcurrentHashMap;->serialPersistentFields:[Ljava/io/ObjectStreamField;

    .line 49
    .line 50
    sget-object v0, Lj$/sun/misc/a;->b:Lj$/sun/misc/a;

    .line 51
    .line 52
    sput-object v0, Lj$/util/concurrent/ConcurrentHashMap;->h:Lj$/sun/misc/a;

    .line 53
    .line 54
    const-string v1, "sizeCtl"

    .line 55
    .line 56
    const-class v2, Lj$/util/concurrent/ConcurrentHashMap;

    .line 57
    .line 58
    invoke-virtual {v0, v2, v1}, Lj$/sun/misc/a;->a(Ljava/lang/Class;Ljava/lang/String;)J

    .line 59
    .line 60
    .line 61
    move-result-wide v3

    .line 62
    sput-wide v3, Lj$/util/concurrent/ConcurrentHashMap;->i:J

    .line 63
    .line 64
    const-string v1, "transferIndex"

    .line 65
    .line 66
    invoke-virtual {v0, v2, v1}, Lj$/sun/misc/a;->a(Ljava/lang/Class;Ljava/lang/String;)J

    .line 67
    .line 68
    .line 69
    move-result-wide v3

    .line 70
    sput-wide v3, Lj$/util/concurrent/ConcurrentHashMap;->j:J

    .line 71
    .line 72
    const-string v1, "baseCount"

    .line 73
    .line 74
    invoke-virtual {v0, v2, v1}, Lj$/sun/misc/a;->a(Ljava/lang/Class;Ljava/lang/String;)J

    .line 75
    .line 76
    .line 77
    move-result-wide v3

    .line 78
    sput-wide v3, Lj$/util/concurrent/ConcurrentHashMap;->k:J

    .line 79
    .line 80
    const-string v1, "cellsBusy"

    .line 81
    .line 82
    invoke-virtual {v0, v2, v1}, Lj$/sun/misc/a;->a(Ljava/lang/Class;Ljava/lang/String;)J

    .line 83
    .line 84
    .line 85
    move-result-wide v1

    .line 86
    sput-wide v1, Lj$/util/concurrent/ConcurrentHashMap;->l:J

    .line 87
    .line 88
    const-class v1, Lj$/util/concurrent/c;

    .line 89
    .line 90
    const-string v2, "value"

    .line 91
    .line 92
    invoke-virtual {v0, v1, v2}, Lj$/sun/misc/a;->a(Ljava/lang/Class;Ljava/lang/String;)J

    .line 93
    .line 94
    .line 95
    move-result-wide v1

    .line 96
    sput-wide v1, Lj$/util/concurrent/ConcurrentHashMap;->m:J

    .line 97
    .line 98
    iget-object v1, v0, Lj$/sun/misc/a;->a:Lsun/misc/Unsafe;

    .line 99
    .line 100
    const-class v2, [Lj$/util/concurrent/k;

    .line 101
    .line 102
    invoke-virtual {v1, v2}, Lsun/misc/Unsafe;->arrayBaseOffset(Ljava/lang/Class;)I

    .line 103
    .line 104
    .line 105
    move-result v1

    .line 106
    sput v1, Lj$/util/concurrent/ConcurrentHashMap;->n:I

    .line 107
    .line 108
    iget-object v0, v0, Lj$/sun/misc/a;->a:Lsun/misc/Unsafe;

    .line 109
    .line 110
    invoke-virtual {v0, v2}, Lsun/misc/Unsafe;->arrayIndexScale(Ljava/lang/Class;)I

    .line 111
    .line 112
    .line 113
    move-result v0

    .line 114
    add-int/lit8 v1, v0, -0x1

    .line 115
    .line 116
    and-int/2addr v1, v0

    .line 117
    if-nez v1, :cond_0

    .line 118
    .line 119
    invoke-static {v0}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 120
    .line 121
    .line 122
    move-result v0

    .line 123
    rsub-int/lit8 v0, v0, 0x1f

    .line 124
    .line 125
    sput v0, Lj$/util/concurrent/ConcurrentHashMap;->o:I

    .line 126
    .line 127
    return-void

    .line 128
    :cond_0
    new-instance v0, Ljava/lang/ExceptionInInitializerError;

    .line 129
    .line 130
    const-string v1, "array index scale not a power of two"

    .line 131
    .line 132
    invoke-direct {v0, v1}, Ljava/lang/ExceptionInInitializerError;-><init>(Ljava/lang/String;)V

    .line 133
    .line 134
    .line 135
    throw v0
.end method

.method public constructor <init>()V
    .locals 0

    .line 49
    invoke-direct {p0}, Ljava/util/AbstractMap;-><init>()V

    return-void
.end method

.method public constructor <init>(I)V
    .locals 2

    const/high16 v0, 0x3f400000    # 0.75f

    const/4 v1, 0x1

    .line 48
    invoke-direct {p0, p1, v0, v1}, Lj$/util/concurrent/ConcurrentHashMap;-><init>(IFI)V

    return-void
.end method

.method public constructor <init>(IFI)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/util/AbstractMap;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    cmpl-float v0, p2, v0

    .line 6
    .line 7
    if-lez v0, :cond_2

    .line 8
    .line 9
    if-ltz p1, :cond_2

    .line 10
    .line 11
    if-lez p3, :cond_2

    .line 12
    .line 13
    if-ge p1, p3, :cond_0

    .line 14
    .line 15
    move p1, p3

    .line 16
    :cond_0
    int-to-long v0, p1

    .line 17
    long-to-float p1, v0

    .line 18
    div-float/2addr p1, p2

    .line 19
    float-to-double p1, p1

    .line 20
    const-wide/high16 v0, 0x3ff0000000000000L    # 1.0

    .line 21
    .line 22
    add-double/2addr p1, v0

    .line 23
    double-to-long p1, p1

    .line 24
    const-wide/32 v0, 0x40000000

    .line 25
    .line 26
    .line 27
    cmp-long p3, p1, v0

    .line 28
    .line 29
    if-ltz p3, :cond_1

    .line 30
    .line 31
    const/high16 p1, 0x40000000    # 2.0f

    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_1
    long-to-int p1, p1

    .line 35
    invoke-static {p1}, Lj$/util/concurrent/ConcurrentHashMap;->l(I)I

    .line 36
    .line 37
    .line 38
    move-result p1

    .line 39
    :goto_0
    iput p1, p0, Lj$/util/concurrent/ConcurrentHashMap;->sizeCtl:I

    .line 40
    .line 41
    return-void

    .line 42
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 43
    .line 44
    invoke-direct {p0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 45
    .line 46
    .line 47
    throw p0
.end method

.method public static final b([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)Z
    .locals 6

    .line 1
    int-to-long v0, p1

    .line 2
    sget p1, Lj$/util/concurrent/ConcurrentHashMap;->o:I

    .line 3
    .line 4
    shl-long/2addr v0, p1

    .line 5
    sget p1, Lj$/util/concurrent/ConcurrentHashMap;->n:I

    .line 6
    .line 7
    int-to-long v2, p1

    .line 8
    add-long/2addr v2, v0

    .line 9
    sget-object p1, Lj$/util/concurrent/ConcurrentHashMap;->h:Lj$/sun/misc/a;

    .line 10
    .line 11
    iget-object v0, p1, Lj$/sun/misc/a;->a:Lsun/misc/Unsafe;

    .line 12
    .line 13
    const/4 v4, 0x0

    .line 14
    move-object v1, p0

    .line 15
    move-object v5, p2

    .line 16
    invoke-static/range {v0 .. v5}, Lj$/com/android/tools/r8/c;->I(Lsun/misc/Unsafe;Ljava/lang/Object;JLjava/lang/Object;Ljava/lang/Object;)Z

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    return p0
.end method

.method public static c(Ljava/lang/Object;)Ljava/lang/Class;
    .locals 7

    .line 1
    instance-of v0, p0, Ljava/lang/Comparable;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const-class v0, Ljava/lang/String;

    .line 10
    .line 11
    if-eq p0, v0, :cond_2

    .line 12
    .line 13
    invoke-virtual {p0}, Ljava/lang/Class;->getGenericInterfaces()[Ljava/lang/reflect/Type;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    array-length v1, v0

    .line 20
    const/4 v2, 0x0

    .line 21
    move v3, v2

    .line 22
    :goto_0
    if-ge v3, v1, :cond_1

    .line 23
    .line 24
    aget-object v4, v0, v3

    .line 25
    .line 26
    instance-of v5, v4, Ljava/lang/reflect/ParameterizedType;

    .line 27
    .line 28
    if-eqz v5, :cond_0

    .line 29
    .line 30
    check-cast v4, Ljava/lang/reflect/ParameterizedType;

    .line 31
    .line 32
    invoke-interface {v4}, Ljava/lang/reflect/ParameterizedType;->getRawType()Ljava/lang/reflect/Type;

    .line 33
    .line 34
    .line 35
    move-result-object v5

    .line 36
    const-class v6, Ljava/lang/Comparable;

    .line 37
    .line 38
    if-ne v5, v6, :cond_0

    .line 39
    .line 40
    invoke-interface {v4}, Ljava/lang/reflect/ParameterizedType;->getActualTypeArguments()[Ljava/lang/reflect/Type;

    .line 41
    .line 42
    .line 43
    move-result-object v4

    .line 44
    if-eqz v4, :cond_0

    .line 45
    .line 46
    array-length v5, v4

    .line 47
    const/4 v6, 0x1

    .line 48
    if-ne v5, v6, :cond_0

    .line 49
    .line 50
    aget-object v4, v4, v2

    .line 51
    .line 52
    if-eq v4, p0, :cond_2

    .line 53
    .line 54
    :cond_0
    add-int/lit8 v3, v3, 0x1

    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_1
    const/4 p0, 0x0

    .line 58
    :cond_2
    return-object p0
.end method

.method public static final h([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)V
    .locals 4

    .line 1
    int-to-long v0, p1

    .line 2
    sget p1, Lj$/util/concurrent/ConcurrentHashMap;->o:I

    .line 3
    .line 4
    shl-long/2addr v0, p1

    .line 5
    sget p1, Lj$/util/concurrent/ConcurrentHashMap;->n:I

    .line 6
    .line 7
    int-to-long v2, p1

    .line 8
    add-long/2addr v0, v2

    .line 9
    sget-object p1, Lj$/util/concurrent/ConcurrentHashMap;->h:Lj$/sun/misc/a;

    .line 10
    .line 11
    iget-object p1, p1, Lj$/sun/misc/a;->a:Lsun/misc/Unsafe;

    .line 12
    .line 13
    invoke-virtual {p1, p0, v0, v1, p2}, Lsun/misc/Unsafe;->putObjectVolatile(Ljava/lang/Object;JLjava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public static final i(I)I
    .locals 1

    .line 1
    ushr-int/lit8 v0, p0, 0x10

    .line 2
    .line 3
    xor-int/2addr p0, v0

    .line 4
    const v0, 0x7fffffff

    .line 5
    .line 6
    .line 7
    and-int/2addr p0, v0

    .line 8
    return p0
.end method

.method public static final k([Lj$/util/concurrent/k;I)Lj$/util/concurrent/k;
    .locals 4

    .line 1
    int-to-long v0, p1

    .line 2
    sget p1, Lj$/util/concurrent/ConcurrentHashMap;->o:I

    .line 3
    .line 4
    shl-long/2addr v0, p1

    .line 5
    sget p1, Lj$/util/concurrent/ConcurrentHashMap;->n:I

    .line 6
    .line 7
    int-to-long v2, p1

    .line 8
    add-long/2addr v0, v2

    .line 9
    sget-object p1, Lj$/util/concurrent/ConcurrentHashMap;->h:Lj$/sun/misc/a;

    .line 10
    .line 11
    iget-object p1, p1, Lj$/sun/misc/a;->a:Lsun/misc/Unsafe;

    .line 12
    .line 13
    invoke-virtual {p1, p0, v0, v1}, Lsun/misc/Unsafe;->getObjectVolatile(Ljava/lang/Object;J)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    check-cast p0, Lj$/util/concurrent/k;

    .line 18
    .line 19
    return-object p0
.end method

.method public static final l(I)I
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    sub-int/2addr p0, v0

    .line 3
    invoke-static {p0}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    const/4 v1, -0x1

    .line 8
    ushr-int/2addr v1, p0

    .line 9
    if-ltz v1, :cond_1

    .line 10
    .line 11
    const/high16 p0, 0x40000000    # 2.0f

    .line 12
    .line 13
    if-lt v1, p0, :cond_0

    .line 14
    .line 15
    move v0, p0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    add-int/2addr v0, v1

    .line 18
    :cond_1
    :goto_0
    return v0
.end method

.method public static newKeySet()Lj$/util/concurrent/ConcurrentHashMap$KeySetView;
    .locals 3
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "<K:",
            "Ljava/lang/Object;",
            ">()",
            "Lj$/util/concurrent/ConcurrentHashMap$KeySetView<",
            "TK;",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation

    .line 1
    new-instance v0, Lj$/util/concurrent/ConcurrentHashMap$KeySetView;

    .line 2
    .line 3
    new-instance v1, Lj$/util/concurrent/ConcurrentHashMap;

    .line 4
    .line 5
    invoke-direct {v1}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 6
    .line 7
    .line 8
    sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 9
    .line 10
    invoke-direct {v0, v1, v2}, Lj$/util/concurrent/ConcurrentHashMap$KeySetView;-><init>(Lj$/util/concurrent/ConcurrentHashMap;Ljava/lang/Boolean;)V

    .line 11
    .line 12
    .line 13
    return-object v0
.end method

.method public static p(Lj$/util/concurrent/q;)Lj$/util/concurrent/k;
    .locals 6

    .line 1
    const/4 v0, 0x0

    .line 2
    move-object v1, v0

    .line 3
    :goto_0
    if-eqz p0, :cond_1

    .line 4
    .line 5
    new-instance v2, Lj$/util/concurrent/k;

    .line 6
    .line 7
    iget v3, p0, Lj$/util/concurrent/k;->a:I

    .line 8
    .line 9
    iget-object v4, p0, Lj$/util/concurrent/k;->b:Ljava/lang/Object;

    .line 10
    .line 11
    iget-object v5, p0, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 12
    .line 13
    invoke-direct {v2, v3, v4, v5}, Lj$/util/concurrent/k;-><init>(ILjava/lang/Object;Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    if-nez v1, :cond_0

    .line 17
    .line 18
    move-object v0, v2

    .line 19
    goto :goto_1

    .line 20
    :cond_0
    iput-object v2, v1, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 21
    .line 22
    :goto_1
    iget-object p0, p0, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 23
    .line 24
    move-object v1, v2

    .line 25
    goto :goto_0

    .line 26
    :cond_1
    return-object v0
.end method

.method private readObject(Ljava/io/ObjectInputStream;)V
    .locals 24

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const/4 v1, -0x1

    .line 4
    iput v1, v0, Lj$/util/concurrent/ConcurrentHashMap;->sizeCtl:I

    .line 5
    .line 6
    invoke-virtual/range {p1 .. p1}, Ljava/io/ObjectInputStream;->defaultReadObject()V

    .line 7
    .line 8
    .line 9
    const-wide/16 v1, 0x0

    .line 10
    .line 11
    move-wide v4, v1

    .line 12
    const/4 v6, 0x0

    .line 13
    :goto_0
    invoke-virtual/range {p1 .. p1}, Ljava/io/ObjectInputStream;->readObject()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v7

    .line 17
    invoke-virtual/range {p1 .. p1}, Ljava/io/ObjectInputStream;->readObject()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v8

    .line 21
    const-wide/16 v9, 0x1

    .line 22
    .line 23
    if-eqz v7, :cond_0

    .line 24
    .line 25
    if-eqz v8, :cond_0

    .line 26
    .line 27
    new-instance v11, Lj$/util/concurrent/k;

    .line 28
    .line 29
    invoke-virtual {v7}, Ljava/lang/Object;->hashCode()I

    .line 30
    .line 31
    .line 32
    move-result v12

    .line 33
    invoke-static {v12}, Lj$/util/concurrent/ConcurrentHashMap;->i(I)I

    .line 34
    .line 35
    .line 36
    move-result v12

    .line 37
    invoke-direct {v11, v12, v7, v8, v6}, Lj$/util/concurrent/k;-><init>(ILjava/lang/Object;Ljava/lang/Object;Lj$/util/concurrent/k;)V

    .line 38
    .line 39
    .line 40
    add-long/2addr v4, v9

    .line 41
    move-object v6, v11

    .line 42
    goto :goto_0

    .line 43
    :cond_0
    cmp-long v7, v4, v1

    .line 44
    .line 45
    const/4 v8, 0x0

    .line 46
    if-nez v7, :cond_1

    .line 47
    .line 48
    iput v8, v0, Lj$/util/concurrent/ConcurrentHashMap;->sizeCtl:I

    .line 49
    .line 50
    return-void

    .line 51
    :cond_1
    long-to-float v4, v4

    .line 52
    const/high16 v5, 0x3f400000    # 0.75f

    .line 53
    .line 54
    div-float/2addr v4, v5

    .line 55
    float-to-double v4, v4

    .line 56
    const-wide/high16 v11, 0x3ff0000000000000L    # 1.0

    .line 57
    .line 58
    add-double/2addr v4, v11

    .line 59
    double-to-long v4, v4

    .line 60
    const-wide/32 v11, 0x40000000

    .line 61
    .line 62
    .line 63
    cmp-long v7, v4, v11

    .line 64
    .line 65
    if-ltz v7, :cond_2

    .line 66
    .line 67
    const/high16 v4, 0x40000000    # 2.0f

    .line 68
    .line 69
    goto :goto_1

    .line 70
    :cond_2
    long-to-int v4, v4

    .line 71
    invoke-static {v4}, Lj$/util/concurrent/ConcurrentHashMap;->l(I)I

    .line 72
    .line 73
    .line 74
    move-result v4

    .line 75
    :goto_1
    new-array v5, v4, [Lj$/util/concurrent/k;

    .line 76
    .line 77
    add-int/lit8 v7, v4, -0x1

    .line 78
    .line 79
    :goto_2
    if-eqz v6, :cond_d

    .line 80
    .line 81
    iget-object v11, v6, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 82
    .line 83
    iget v12, v6, Lj$/util/concurrent/k;->a:I

    .line 84
    .line 85
    and-int v13, v12, v7

    .line 86
    .line 87
    invoke-static {v5, v13}, Lj$/util/concurrent/ConcurrentHashMap;->k([Lj$/util/concurrent/k;I)Lj$/util/concurrent/k;

    .line 88
    .line 89
    .line 90
    move-result-object v14

    .line 91
    const/4 v15, 0x1

    .line 92
    if-nez v14, :cond_3

    .line 93
    .line 94
    move-wide/from16 v16, v9

    .line 95
    .line 96
    goto/16 :goto_8

    .line 97
    .line 98
    :cond_3
    iget-object v3, v6, Lj$/util/concurrent/k;->b:Ljava/lang/Object;

    .line 99
    .line 100
    iget v8, v14, Lj$/util/concurrent/k;->a:I

    .line 101
    .line 102
    if-gez v8, :cond_5

    .line 103
    .line 104
    move-object v8, v14

    .line 105
    check-cast v8, Lj$/util/concurrent/p;

    .line 106
    .line 107
    iget-object v15, v6, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 108
    .line 109
    invoke-virtual {v8, v12, v3, v15}, Lj$/util/concurrent/p;->e(ILjava/lang/Object;Ljava/lang/Object;)Lj$/util/concurrent/q;

    .line 110
    .line 111
    .line 112
    move-result-object v3

    .line 113
    if-nez v3, :cond_4

    .line 114
    .line 115
    add-long/2addr v1, v9

    .line 116
    :cond_4
    move-wide/from16 v16, v9

    .line 117
    .line 118
    goto :goto_7

    .line 119
    :cond_5
    move-wide/from16 v16, v9

    .line 120
    .line 121
    move-object v8, v14

    .line 122
    const/4 v9, 0x0

    .line 123
    :goto_3
    if-eqz v8, :cond_8

    .line 124
    .line 125
    iget v10, v8, Lj$/util/concurrent/k;->a:I

    .line 126
    .line 127
    if-ne v10, v12, :cond_7

    .line 128
    .line 129
    iget-object v10, v8, Lj$/util/concurrent/k;->b:Ljava/lang/Object;

    .line 130
    .line 131
    if-eq v10, v3, :cond_6

    .line 132
    .line 133
    if-eqz v10, :cond_7

    .line 134
    .line 135
    invoke-virtual {v3, v10}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 136
    .line 137
    .line 138
    move-result v10

    .line 139
    if-eqz v10, :cond_7

    .line 140
    .line 141
    :cond_6
    const/4 v15, 0x0

    .line 142
    goto :goto_4

    .line 143
    :cond_7
    add-int/lit8 v9, v9, 0x1

    .line 144
    .line 145
    iget-object v8, v8, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 146
    .line 147
    goto :goto_3

    .line 148
    :cond_8
    :goto_4
    if-eqz v15, :cond_b

    .line 149
    .line 150
    const/16 v3, 0x8

    .line 151
    .line 152
    if-lt v9, v3, :cond_b

    .line 153
    .line 154
    add-long v1, v1, v16

    .line 155
    .line 156
    iput-object v14, v6, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 157
    .line 158
    move-object v3, v6

    .line 159
    const/4 v8, 0x0

    .line 160
    const/4 v9, 0x0

    .line 161
    :goto_5
    if-eqz v3, :cond_a

    .line 162
    .line 163
    new-instance v18, Lj$/util/concurrent/q;

    .line 164
    .line 165
    iget v10, v3, Lj$/util/concurrent/k;->a:I

    .line 166
    .line 167
    iget-object v12, v3, Lj$/util/concurrent/k;->b:Ljava/lang/Object;

    .line 168
    .line 169
    iget-object v15, v3, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 170
    .line 171
    const/16 v22, 0x0

    .line 172
    .line 173
    const/16 v23, 0x0

    .line 174
    .line 175
    move/from16 v19, v10

    .line 176
    .line 177
    move-object/from16 v20, v12

    .line 178
    .line 179
    move-object/from16 v21, v15

    .line 180
    .line 181
    invoke-direct/range {v18 .. v23}, Lj$/util/concurrent/q;-><init>(ILjava/lang/Object;Ljava/lang/Object;Lj$/util/concurrent/k;Lj$/util/concurrent/q;)V

    .line 182
    .line 183
    .line 184
    move-object/from16 v10, v18

    .line 185
    .line 186
    iput-object v9, v10, Lj$/util/concurrent/q;->h:Lj$/util/concurrent/q;

    .line 187
    .line 188
    if-nez v9, :cond_9

    .line 189
    .line 190
    move-object v8, v10

    .line 191
    goto :goto_6

    .line 192
    :cond_9
    iput-object v10, v9, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 193
    .line 194
    :goto_6
    iget-object v3, v3, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 195
    .line 196
    move-object v9, v10

    .line 197
    goto :goto_5

    .line 198
    :cond_a
    new-instance v3, Lj$/util/concurrent/p;

    .line 199
    .line 200
    invoke-direct {v3, v8}, Lj$/util/concurrent/p;-><init>(Lj$/util/concurrent/q;)V

    .line 201
    .line 202
    .line 203
    invoke-static {v5, v13, v3}, Lj$/util/concurrent/ConcurrentHashMap;->h([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)V

    .line 204
    .line 205
    .line 206
    :goto_7
    const/4 v15, 0x0

    .line 207
    :cond_b
    :goto_8
    if-eqz v15, :cond_c

    .line 208
    .line 209
    add-long v1, v1, v16

    .line 210
    .line 211
    iput-object v14, v6, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 212
    .line 213
    invoke-static {v5, v13, v6}, Lj$/util/concurrent/ConcurrentHashMap;->h([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)V

    .line 214
    .line 215
    .line 216
    :cond_c
    move-object v6, v11

    .line 217
    move-wide/from16 v9, v16

    .line 218
    .line 219
    goto/16 :goto_2

    .line 220
    .line 221
    :cond_d
    iput-object v5, v0, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;

    .line 222
    .line 223
    ushr-int/lit8 v3, v4, 0x2

    .line 224
    .line 225
    sub-int/2addr v4, v3

    .line 226
    iput v4, v0, Lj$/util/concurrent/ConcurrentHashMap;->sizeCtl:I

    .line 227
    .line 228
    iput-wide v1, v0, Lj$/util/concurrent/ConcurrentHashMap;->baseCount:J

    .line 229
    .line 230
    return-void
.end method

.method private writeObject(Ljava/io/ObjectOutputStream;)V
    .locals 7

    .line 1
    const/4 v0, 0x0

    .line 2
    const/4 v1, 0x1

    .line 3
    move v3, v0

    .line 4
    move v2, v1

    .line 5
    :goto_0
    const/16 v4, 0x10

    .line 6
    .line 7
    if-ge v2, v4, :cond_0

    .line 8
    .line 9
    add-int/lit8 v3, v3, 0x1

    .line 10
    .line 11
    shl-int/lit8 v2, v2, 0x1

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    rsub-int/lit8 v3, v3, 0x20

    .line 15
    .line 16
    sub-int/2addr v2, v1

    .line 17
    new-array v1, v4, [Lj$/util/concurrent/m;

    .line 18
    .line 19
    move v5, v0

    .line 20
    :goto_1
    if-ge v5, v4, :cond_1

    .line 21
    .line 22
    new-instance v6, Lj$/util/concurrent/m;

    .line 23
    .line 24
    invoke-direct {v6}, Ljava/util/concurrent/locks/ReentrantLock;-><init>()V

    .line 25
    .line 26
    .line 27
    aput-object v6, v1, v5

    .line 28
    .line 29
    add-int/lit8 v5, v5, 0x1

    .line 30
    .line 31
    goto :goto_1

    .line 32
    :cond_1
    invoke-virtual {p1}, Ljava/io/ObjectOutputStream;->putFields()Ljava/io/ObjectOutputStream$PutField;

    .line 33
    .line 34
    .line 35
    move-result-object v4

    .line 36
    const-string v5, "segments"

    .line 37
    .line 38
    invoke-virtual {v4, v5, v1}, Ljava/io/ObjectOutputStream$PutField;->put(Ljava/lang/String;Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    const-string v1, "segmentShift"

    .line 42
    .line 43
    invoke-virtual {v4, v1, v3}, Ljava/io/ObjectOutputStream$PutField;->put(Ljava/lang/String;I)V

    .line 44
    .line 45
    .line 46
    const-string v1, "segmentMask"

    .line 47
    .line 48
    invoke-virtual {v4, v1, v2}, Ljava/io/ObjectOutputStream$PutField;->put(Ljava/lang/String;I)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {p1}, Ljava/io/ObjectOutputStream;->writeFields()V

    .line 52
    .line 53
    .line 54
    iget-object p0, p0, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;

    .line 55
    .line 56
    if-eqz p0, :cond_2

    .line 57
    .line 58
    new-instance v1, Lj$/util/concurrent/o;

    .line 59
    .line 60
    array-length v2, p0

    .line 61
    invoke-direct {v1, p0, v2, v0, v2}, Lj$/util/concurrent/o;-><init>([Lj$/util/concurrent/k;III)V

    .line 62
    .line 63
    .line 64
    :goto_2
    invoke-virtual {v1}, Lj$/util/concurrent/o;->a()Lj$/util/concurrent/k;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    if-eqz p0, :cond_2

    .line 69
    .line 70
    iget-object v0, p0, Lj$/util/concurrent/k;->b:Ljava/lang/Object;

    .line 71
    .line 72
    invoke-virtual {p1, v0}, Ljava/io/ObjectOutputStream;->writeObject(Ljava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    iget-object p0, p0, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 76
    .line 77
    invoke-virtual {p1, p0}, Ljava/io/ObjectOutputStream;->writeObject(Ljava/lang/Object;)V

    .line 78
    .line 79
    .line 80
    goto :goto_2

    .line 81
    :cond_2
    const/4 p0, 0x0

    .line 82
    invoke-virtual {p1, p0}, Ljava/io/ObjectOutputStream;->writeObject(Ljava/lang/Object;)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {p1, p0}, Ljava/io/ObjectOutputStream;->writeObject(Ljava/lang/Object;)V

    .line 86
    .line 87
    .line 88
    return-void
.end method


# virtual methods
.method public final a(JI)V
    .locals 24

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-wide/from16 v8, p1

    .line 4
    .line 5
    move/from16 v10, p3

    .line 6
    .line 7
    iget-object v0, v1, Lj$/util/concurrent/ConcurrentHashMap;->c:[Lj$/util/concurrent/c;

    .line 8
    .line 9
    const/4 v11, 0x2

    .line 10
    const/4 v12, 0x1

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    sget-object v0, Lj$/util/concurrent/ConcurrentHashMap;->h:Lj$/sun/misc/a;

    .line 14
    .line 15
    sget-wide v2, Lj$/util/concurrent/ConcurrentHashMap;->k:J

    .line 16
    .line 17
    iget-wide v4, v1, Lj$/util/concurrent/ConcurrentHashMap;->baseCount:J

    .line 18
    .line 19
    add-long v6, v4, v8

    .line 20
    .line 21
    iget-object v0, v0, Lj$/sun/misc/a;->a:Lsun/misc/Unsafe;

    .line 22
    .line 23
    invoke-virtual/range {v0 .. v7}, Lsun/misc/Unsafe;->compareAndSwapLong(Ljava/lang/Object;JJJ)Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-nez v0, :cond_1

    .line 28
    .line 29
    goto/16 :goto_2

    .line 30
    .line 31
    :cond_0
    array-length v2, v0

    .line 32
    sub-int/2addr v2, v12

    .line 33
    if-ltz v2, :cond_4

    .line 34
    .line 35
    sget-object v3, Lj$/util/concurrent/ThreadLocalRandom;->f:Lj$/util/concurrent/w;

    .line 36
    .line 37
    invoke-virtual {v3}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    check-cast v3, Lj$/util/concurrent/ThreadLocalRandom;

    .line 42
    .line 43
    iget v3, v3, Lj$/util/concurrent/ThreadLocalRandom;->b:I

    .line 44
    .line 45
    and-int/2addr v3, v2

    .line 46
    aget-object v14, v0, v3

    .line 47
    .line 48
    if-eqz v14, :cond_4

    .line 49
    .line 50
    sget-object v0, Lj$/util/concurrent/ConcurrentHashMap;->h:Lj$/sun/misc/a;

    .line 51
    .line 52
    sget-wide v15, Lj$/util/concurrent/ConcurrentHashMap;->m:J

    .line 53
    .line 54
    iget-wide v2, v14, Lj$/util/concurrent/c;->value:J

    .line 55
    .line 56
    add-long v19, v2, v8

    .line 57
    .line 58
    iget-object v13, v0, Lj$/sun/misc/a;->a:Lsun/misc/Unsafe;

    .line 59
    .line 60
    move-wide/from16 v17, v2

    .line 61
    .line 62
    invoke-virtual/range {v13 .. v20}, Lsun/misc/Unsafe;->compareAndSwapLong(Ljava/lang/Object;JJJ)Z

    .line 63
    .line 64
    .line 65
    move-result v0

    .line 66
    if-eqz v0, :cond_5

    .line 67
    .line 68
    if-le v10, v12, :cond_11

    .line 69
    .line 70
    invoke-virtual {v1}, Lj$/util/concurrent/ConcurrentHashMap;->j()J

    .line 71
    .line 72
    .line 73
    move-result-wide v6

    .line 74
    :cond_1
    if-ltz v10, :cond_11

    .line 75
    .line 76
    :goto_0
    iget v4, v1, Lj$/util/concurrent/ConcurrentHashMap;->sizeCtl:I

    .line 77
    .line 78
    int-to-long v2, v4

    .line 79
    cmp-long v0, v6, v2

    .line 80
    .line 81
    if-ltz v0, :cond_11

    .line 82
    .line 83
    iget-object v6, v1, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;

    .line 84
    .line 85
    if-eqz v6, :cond_11

    .line 86
    .line 87
    array-length v0, v6

    .line 88
    const/high16 v2, 0x40000000    # 2.0f

    .line 89
    .line 90
    if-ge v0, v2, :cond_11

    .line 91
    .line 92
    invoke-static {v0}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 93
    .line 94
    .line 95
    move-result v0

    .line 96
    const v2, 0x8000

    .line 97
    .line 98
    .line 99
    or-int/2addr v0, v2

    .line 100
    if-gez v4, :cond_2

    .line 101
    .line 102
    ushr-int/lit8 v2, v4, 0x10

    .line 103
    .line 104
    if-ne v2, v0, :cond_11

    .line 105
    .line 106
    add-int/lit8 v2, v0, 0x1

    .line 107
    .line 108
    if-eq v4, v2, :cond_11

    .line 109
    .line 110
    const v2, 0xffff

    .line 111
    .line 112
    .line 113
    add-int/2addr v0, v2

    .line 114
    if-eq v4, v0, :cond_11

    .line 115
    .line 116
    iget-object v7, v1, Lj$/util/concurrent/ConcurrentHashMap;->b:[Lj$/util/concurrent/k;

    .line 117
    .line 118
    if-eqz v7, :cond_11

    .line 119
    .line 120
    iget v0, v1, Lj$/util/concurrent/ConcurrentHashMap;->transferIndex:I

    .line 121
    .line 122
    if-lez v0, :cond_11

    .line 123
    .line 124
    sget-object v0, Lj$/util/concurrent/ConcurrentHashMap;->h:Lj$/sun/misc/a;

    .line 125
    .line 126
    sget-wide v2, Lj$/util/concurrent/ConcurrentHashMap;->i:J

    .line 127
    .line 128
    add-int/lit8 v5, v4, 0x1

    .line 129
    .line 130
    iget-object v0, v0, Lj$/sun/misc/a;->a:Lsun/misc/Unsafe;

    .line 131
    .line 132
    invoke-virtual/range {v0 .. v5}, Lsun/misc/Unsafe;->compareAndSwapInt(Ljava/lang/Object;JII)Z

    .line 133
    .line 134
    .line 135
    move-result v0

    .line 136
    if-eqz v0, :cond_3

    .line 137
    .line 138
    invoke-virtual {v1, v6, v7}, Lj$/util/concurrent/ConcurrentHashMap;->m([Lj$/util/concurrent/k;[Lj$/util/concurrent/k;)V

    .line 139
    .line 140
    .line 141
    goto :goto_1

    .line 142
    :cond_2
    sget-object v2, Lj$/util/concurrent/ConcurrentHashMap;->h:Lj$/sun/misc/a;

    .line 143
    .line 144
    sget-wide v7, Lj$/util/concurrent/ConcurrentHashMap;->i:J

    .line 145
    .line 146
    shl-int/lit8 v0, v0, 0x10

    .line 147
    .line 148
    add-int/lit8 v5, v0, 0x2

    .line 149
    .line 150
    iget-object v0, v2, Lj$/sun/misc/a;->a:Lsun/misc/Unsafe;

    .line 151
    .line 152
    move-wide v2, v7

    .line 153
    invoke-virtual/range {v0 .. v5}, Lsun/misc/Unsafe;->compareAndSwapInt(Ljava/lang/Object;JII)Z

    .line 154
    .line 155
    .line 156
    move-result v0

    .line 157
    if-eqz v0, :cond_3

    .line 158
    .line 159
    const/4 v0, 0x0

    .line 160
    invoke-virtual {v1, v6, v0}, Lj$/util/concurrent/ConcurrentHashMap;->m([Lj$/util/concurrent/k;[Lj$/util/concurrent/k;)V

    .line 161
    .line 162
    .line 163
    :cond_3
    :goto_1
    invoke-virtual {v1}, Lj$/util/concurrent/ConcurrentHashMap;->j()J

    .line 164
    .line 165
    .line 166
    move-result-wide v6

    .line 167
    goto :goto_0

    .line 168
    :cond_4
    :goto_2
    move v0, v12

    .line 169
    :cond_5
    sget-object v2, Lj$/util/concurrent/ThreadLocalRandom;->f:Lj$/util/concurrent/w;

    .line 170
    .line 171
    invoke-virtual {v2}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 172
    .line 173
    .line 174
    move-result-object v3

    .line 175
    check-cast v3, Lj$/util/concurrent/ThreadLocalRandom;

    .line 176
    .line 177
    iget v3, v3, Lj$/util/concurrent/ThreadLocalRandom;->b:I

    .line 178
    .line 179
    if-nez v3, :cond_6

    .line 180
    .line 181
    invoke-static {}, Lj$/util/concurrent/ThreadLocalRandom;->a()V

    .line 182
    .line 183
    .line 184
    invoke-virtual {v2}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 185
    .line 186
    .line 187
    move-result-object v0

    .line 188
    check-cast v0, Lj$/util/concurrent/ThreadLocalRandom;

    .line 189
    .line 190
    iget v3, v0, Lj$/util/concurrent/ThreadLocalRandom;->b:I

    .line 191
    .line 192
    move v0, v12

    .line 193
    :cond_6
    const/4 v10, 0x0

    .line 194
    move v13, v0

    .line 195
    move v14, v3

    .line 196
    move v15, v10

    .line 197
    :goto_3
    iget-object v6, v1, Lj$/util/concurrent/ConcurrentHashMap;->c:[Lj$/util/concurrent/c;

    .line 198
    .line 199
    if-eqz v6, :cond_e

    .line 200
    .line 201
    array-length v7, v6

    .line 202
    if-lez v7, :cond_e

    .line 203
    .line 204
    add-int/lit8 v0, v7, -0x1

    .line 205
    .line 206
    and-int/2addr v0, v14

    .line 207
    aget-object v0, v6, v0

    .line 208
    .line 209
    if-nez v0, :cond_8

    .line 210
    .line 211
    iget v0, v1, Lj$/util/concurrent/ConcurrentHashMap;->cellsBusy:I

    .line 212
    .line 213
    if-nez v0, :cond_c

    .line 214
    .line 215
    new-instance v6, Lj$/util/concurrent/c;

    .line 216
    .line 217
    invoke-direct {v6, v8, v9}, Lj$/util/concurrent/c;-><init>(J)V

    .line 218
    .line 219
    .line 220
    iget v0, v1, Lj$/util/concurrent/ConcurrentHashMap;->cellsBusy:I

    .line 221
    .line 222
    if-nez v0, :cond_c

    .line 223
    .line 224
    sget-object v0, Lj$/util/concurrent/ConcurrentHashMap;->h:Lj$/sun/misc/a;

    .line 225
    .line 226
    sget-wide v2, Lj$/util/concurrent/ConcurrentHashMap;->l:J

    .line 227
    .line 228
    const/4 v5, 0x1

    .line 229
    iget-object v0, v0, Lj$/sun/misc/a;->a:Lsun/misc/Unsafe;

    .line 230
    .line 231
    const/4 v4, 0x0

    .line 232
    invoke-virtual/range {v0 .. v5}, Lsun/misc/Unsafe;->compareAndSwapInt(Ljava/lang/Object;JII)Z

    .line 233
    .line 234
    .line 235
    move-result v0

    .line 236
    if-eqz v0, :cond_c

    .line 237
    .line 238
    :try_start_0
    iget-object v0, v1, Lj$/util/concurrent/ConcurrentHashMap;->c:[Lj$/util/concurrent/c;

    .line 239
    .line 240
    if-eqz v0, :cond_7

    .line 241
    .line 242
    array-length v2, v0

    .line 243
    if-lez v2, :cond_7

    .line 244
    .line 245
    add-int/lit8 v2, v2, -0x1

    .line 246
    .line 247
    and-int/2addr v2, v14

    .line 248
    aget-object v3, v0, v2

    .line 249
    .line 250
    if-nez v3, :cond_7

    .line 251
    .line 252
    aput-object v6, v0, v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 253
    .line 254
    move v0, v12

    .line 255
    goto :goto_4

    .line 256
    :cond_7
    move v0, v10

    .line 257
    :goto_4
    iput v10, v1, Lj$/util/concurrent/ConcurrentHashMap;->cellsBusy:I

    .line 258
    .line 259
    if-eqz v0, :cond_12

    .line 260
    .line 261
    return-void

    .line 262
    :catchall_0
    move-exception v0

    .line 263
    iput v10, v1, Lj$/util/concurrent/ConcurrentHashMap;->cellsBusy:I

    .line 264
    .line 265
    throw v0

    .line 266
    :cond_8
    if-nez v13, :cond_9

    .line 267
    .line 268
    move v13, v12

    .line 269
    goto :goto_5

    .line 270
    :cond_9
    sget-object v2, Lj$/util/concurrent/ConcurrentHashMap;->h:Lj$/sun/misc/a;

    .line 271
    .line 272
    sget-wide v18, Lj$/util/concurrent/ConcurrentHashMap;->m:J

    .line 273
    .line 274
    iget-wide v3, v0, Lj$/util/concurrent/c;->value:J

    .line 275
    .line 276
    add-long v22, v3, v8

    .line 277
    .line 278
    iget-object v5, v2, Lj$/sun/misc/a;->a:Lsun/misc/Unsafe;

    .line 279
    .line 280
    move-object/from16 v17, v0

    .line 281
    .line 282
    move-wide/from16 v20, v3

    .line 283
    .line 284
    move-object/from16 v16, v5

    .line 285
    .line 286
    invoke-virtual/range {v16 .. v23}, Lsun/misc/Unsafe;->compareAndSwapLong(Ljava/lang/Object;JJJ)Z

    .line 287
    .line 288
    .line 289
    move-result v0

    .line 290
    if-nez v0, :cond_11

    .line 291
    .line 292
    iget-object v0, v1, Lj$/util/concurrent/ConcurrentHashMap;->c:[Lj$/util/concurrent/c;

    .line 293
    .line 294
    if-ne v0, v6, :cond_c

    .line 295
    .line 296
    sget v0, Lj$/util/concurrent/ConcurrentHashMap;->g:I

    .line 297
    .line 298
    if-ge v7, v0, :cond_c

    .line 299
    .line 300
    if-nez v15, :cond_a

    .line 301
    .line 302
    move v15, v12

    .line 303
    goto :goto_5

    .line 304
    :cond_a
    iget v0, v1, Lj$/util/concurrent/ConcurrentHashMap;->cellsBusy:I

    .line 305
    .line 306
    if-nez v0, :cond_d

    .line 307
    .line 308
    sget-wide v3, Lj$/util/concurrent/ConcurrentHashMap;->l:J

    .line 309
    .line 310
    const/4 v5, 0x1

    .line 311
    iget-object v0, v2, Lj$/sun/misc/a;->a:Lsun/misc/Unsafe;

    .line 312
    .line 313
    move-wide v2, v3

    .line 314
    const/4 v4, 0x0

    .line 315
    invoke-virtual/range {v0 .. v5}, Lsun/misc/Unsafe;->compareAndSwapInt(Ljava/lang/Object;JII)Z

    .line 316
    .line 317
    .line 318
    move-result v0

    .line 319
    if-eqz v0, :cond_d

    .line 320
    .line 321
    :try_start_1
    iget-object v0, v1, Lj$/util/concurrent/ConcurrentHashMap;->c:[Lj$/util/concurrent/c;

    .line 322
    .line 323
    if-ne v0, v6, :cond_b

    .line 324
    .line 325
    shl-int/lit8 v7, v7, 0x1

    .line 326
    .line 327
    invoke-static {v6, v7}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 328
    .line 329
    .line 330
    move-result-object v0

    .line 331
    check-cast v0, [Lj$/util/concurrent/c;

    .line 332
    .line 333
    iput-object v0, v1, Lj$/util/concurrent/ConcurrentHashMap;->c:[Lj$/util/concurrent/c;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 334
    .line 335
    :cond_b
    iput v10, v1, Lj$/util/concurrent/ConcurrentHashMap;->cellsBusy:I

    .line 336
    .line 337
    move v15, v10

    .line 338
    goto :goto_8

    .line 339
    :catchall_1
    move-exception v0

    .line 340
    iput v10, v1, Lj$/util/concurrent/ConcurrentHashMap;->cellsBusy:I

    .line 341
    .line 342
    throw v0

    .line 343
    :cond_c
    move v15, v10

    .line 344
    :cond_d
    :goto_5
    shl-int/lit8 v0, v14, 0xd

    .line 345
    .line 346
    xor-int/2addr v14, v0

    .line 347
    ushr-int/lit8 v0, v14, 0x11

    .line 348
    .line 349
    xor-int/2addr v14, v0

    .line 350
    shl-int/lit8 v0, v14, 0x5

    .line 351
    .line 352
    xor-int/2addr v14, v0

    .line 353
    sget-object v0, Lj$/util/concurrent/ThreadLocalRandom;->f:Lj$/util/concurrent/w;

    .line 354
    .line 355
    invoke-virtual {v0}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 356
    .line 357
    .line 358
    move-result-object v0

    .line 359
    check-cast v0, Lj$/util/concurrent/ThreadLocalRandom;

    .line 360
    .line 361
    iput v14, v0, Lj$/util/concurrent/ThreadLocalRandom;->b:I

    .line 362
    .line 363
    goto :goto_8

    .line 364
    :cond_e
    iget v0, v1, Lj$/util/concurrent/ConcurrentHashMap;->cellsBusy:I

    .line 365
    .line 366
    if-nez v0, :cond_10

    .line 367
    .line 368
    iget-object v0, v1, Lj$/util/concurrent/ConcurrentHashMap;->c:[Lj$/util/concurrent/c;

    .line 369
    .line 370
    if-ne v0, v6, :cond_10

    .line 371
    .line 372
    sget-object v0, Lj$/util/concurrent/ConcurrentHashMap;->h:Lj$/sun/misc/a;

    .line 373
    .line 374
    sget-wide v2, Lj$/util/concurrent/ConcurrentHashMap;->l:J

    .line 375
    .line 376
    const/4 v5, 0x1

    .line 377
    iget-object v0, v0, Lj$/sun/misc/a;->a:Lsun/misc/Unsafe;

    .line 378
    .line 379
    const/4 v4, 0x0

    .line 380
    invoke-virtual/range {v0 .. v5}, Lsun/misc/Unsafe;->compareAndSwapInt(Ljava/lang/Object;JII)Z

    .line 381
    .line 382
    .line 383
    move-result v0

    .line 384
    if-eqz v0, :cond_10

    .line 385
    .line 386
    :try_start_2
    iget-object v0, v1, Lj$/util/concurrent/ConcurrentHashMap;->c:[Lj$/util/concurrent/c;

    .line 387
    .line 388
    if-ne v0, v6, :cond_f

    .line 389
    .line 390
    new-array v0, v11, [Lj$/util/concurrent/c;

    .line 391
    .line 392
    and-int/lit8 v2, v14, 0x1

    .line 393
    .line 394
    new-instance v3, Lj$/util/concurrent/c;

    .line 395
    .line 396
    invoke-direct {v3, v8, v9}, Lj$/util/concurrent/c;-><init>(J)V

    .line 397
    .line 398
    .line 399
    aput-object v3, v0, v2

    .line 400
    .line 401
    iput-object v0, v1, Lj$/util/concurrent/ConcurrentHashMap;->c:[Lj$/util/concurrent/c;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 402
    .line 403
    move v0, v12

    .line 404
    goto :goto_6

    .line 405
    :cond_f
    move v0, v10

    .line 406
    :goto_6
    iput v10, v1, Lj$/util/concurrent/ConcurrentHashMap;->cellsBusy:I

    .line 407
    .line 408
    if-eqz v0, :cond_12

    .line 409
    .line 410
    goto :goto_7

    .line 411
    :catchall_2
    move-exception v0

    .line 412
    iput v10, v1, Lj$/util/concurrent/ConcurrentHashMap;->cellsBusy:I

    .line 413
    .line 414
    throw v0

    .line 415
    :cond_10
    sget-object v0, Lj$/util/concurrent/ConcurrentHashMap;->h:Lj$/sun/misc/a;

    .line 416
    .line 417
    sget-wide v2, Lj$/util/concurrent/ConcurrentHashMap;->k:J

    .line 418
    .line 419
    iget-wide v4, v1, Lj$/util/concurrent/ConcurrentHashMap;->baseCount:J

    .line 420
    .line 421
    add-long v6, v4, v8

    .line 422
    .line 423
    iget-object v0, v0, Lj$/sun/misc/a;->a:Lsun/misc/Unsafe;

    .line 424
    .line 425
    invoke-virtual/range {v0 .. v7}, Lsun/misc/Unsafe;->compareAndSwapLong(Ljava/lang/Object;JJJ)Z

    .line 426
    .line 427
    .line 428
    move-result v0

    .line 429
    if-eqz v0, :cond_12

    .line 430
    .line 431
    :cond_11
    :goto_7
    return-void

    .line 432
    :cond_12
    :goto_8
    move-object/from16 v1, p0

    .line 433
    .line 434
    goto/16 :goto_3
.end method

.method public clear()V
    .locals 12

    .line 1
    iget-object v0, p0, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;

    .line 2
    .line 3
    const-wide/16 v1, 0x0

    .line 4
    .line 5
    const/4 v3, 0x0

    .line 6
    move-wide v5, v1

    .line 7
    move v4, v3

    .line 8
    :goto_0
    const/4 v7, -0x1

    .line 9
    if-eqz v0, :cond_6

    .line 10
    .line 11
    array-length v8, v0

    .line 12
    if-ge v4, v8, :cond_6

    .line 13
    .line 14
    invoke-static {v0, v4}, Lj$/util/concurrent/ConcurrentHashMap;->k([Lj$/util/concurrent/k;I)Lj$/util/concurrent/k;

    .line 15
    .line 16
    .line 17
    move-result-object v8

    .line 18
    if-nez v8, :cond_0

    .line 19
    .line 20
    add-int/lit8 v4, v4, 0x1

    .line 21
    .line 22
    goto :goto_2

    .line 23
    :cond_0
    iget v9, v8, Lj$/util/concurrent/k;->a:I

    .line 24
    .line 25
    if-ne v9, v7, :cond_1

    .line 26
    .line 27
    invoke-virtual {p0, v0, v8}, Lj$/util/concurrent/ConcurrentHashMap;->d([Lj$/util/concurrent/k;Lj$/util/concurrent/k;)[Lj$/util/concurrent/k;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    move v4, v3

    .line 32
    goto :goto_2

    .line 33
    :cond_1
    monitor-enter v8

    .line 34
    :try_start_0
    invoke-static {v0, v4}, Lj$/util/concurrent/ConcurrentHashMap;->k([Lj$/util/concurrent/k;I)Lj$/util/concurrent/k;

    .line 35
    .line 36
    .line 37
    move-result-object v7

    .line 38
    if-ne v7, v8, :cond_5

    .line 39
    .line 40
    const/4 v7, 0x0

    .line 41
    if-ltz v9, :cond_2

    .line 42
    .line 43
    move-object v9, v8

    .line 44
    goto :goto_1

    .line 45
    :cond_2
    instance-of v9, v8, Lj$/util/concurrent/p;

    .line 46
    .line 47
    if-eqz v9, :cond_3

    .line 48
    .line 49
    move-object v9, v8

    .line 50
    check-cast v9, Lj$/util/concurrent/p;

    .line 51
    .line 52
    iget-object v9, v9, Lj$/util/concurrent/p;->f:Lj$/util/concurrent/q;

    .line 53
    .line 54
    goto :goto_1

    .line 55
    :cond_3
    move-object v9, v7

    .line 56
    :goto_1
    if-eqz v9, :cond_4

    .line 57
    .line 58
    const-wide/16 v10, 0x1

    .line 59
    .line 60
    sub-long/2addr v5, v10

    .line 61
    iget-object v9, v9, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 62
    .line 63
    goto :goto_1

    .line 64
    :cond_4
    add-int/lit8 v9, v4, 0x1

    .line 65
    .line 66
    invoke-static {v0, v4, v7}, Lj$/util/concurrent/ConcurrentHashMap;->h([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)V

    .line 67
    .line 68
    .line 69
    move v4, v9

    .line 70
    :cond_5
    monitor-exit v8

    .line 71
    :goto_2
    goto :goto_0

    .line 72
    :goto_3
    monitor-exit v8
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 73
    throw p0

    .line 74
    :catchall_0
    move-exception p0

    .line 75
    goto :goto_3

    .line 76
    :cond_6
    cmp-long v0, v5, v1

    .line 77
    .line 78
    if-eqz v0, :cond_7

    .line 79
    .line 80
    invoke-virtual {p0, v5, v6, v7}, Lj$/util/concurrent/ConcurrentHashMap;->a(JI)V

    .line 81
    .line 82
    .line 83
    :cond_7
    return-void
.end method

.method public final compute(Ljava/lang/Object;Ljava/util/function/BiFunction;)Ljava/lang/Object;
    .locals 13

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_18

    .line 3
    .line 4
    if-eqz p2, :cond_18

    .line 5
    .line 6
    invoke-virtual {p1}, Ljava/lang/Object;->hashCode()I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    invoke-static {v1}, Lj$/util/concurrent/ConcurrentHashMap;->i(I)I

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    iget-object v2, p0, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;

    .line 15
    .line 16
    const/4 v3, 0x0

    .line 17
    move-object v5, v0

    .line 18
    move v4, v3

    .line 19
    :goto_0
    if-eqz v2, :cond_16

    .line 20
    .line 21
    array-length v6, v2

    .line 22
    if-eqz v6, :cond_16

    .line 23
    .line 24
    add-int/lit8 v6, v6, -0x1

    .line 25
    .line 26
    and-int/2addr v6, v1

    .line 27
    invoke-static {v2, v6}, Lj$/util/concurrent/ConcurrentHashMap;->k([Lj$/util/concurrent/k;I)Lj$/util/concurrent/k;

    .line 28
    .line 29
    .line 30
    move-result-object v7

    .line 31
    const/4 v8, 0x1

    .line 32
    if-nez v7, :cond_2

    .line 33
    .line 34
    new-instance v9, Lj$/util/concurrent/l;

    .line 35
    .line 36
    invoke-direct {v9}, Lj$/util/concurrent/l;-><init>()V

    .line 37
    .line 38
    .line 39
    monitor-enter v9

    .line 40
    :try_start_0
    invoke-static {v2, v6, v9}, Lj$/util/concurrent/ConcurrentHashMap;->b([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)Z

    .line 41
    .line 42
    .line 43
    move-result v7
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 44
    if-eqz v7, :cond_1

    .line 45
    .line 46
    :try_start_1
    invoke-interface {p2, p1, v0}, Ljava/util/function/BiFunction;->apply(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v5

    .line 50
    if-eqz v5, :cond_0

    .line 51
    .line 52
    new-instance v3, Lj$/util/concurrent/k;

    .line 53
    .line 54
    invoke-direct {v3, v1, p1, v5}, Lj$/util/concurrent/k;-><init>(ILjava/lang/Object;Ljava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 55
    .line 56
    .line 57
    move v4, v8

    .line 58
    goto :goto_1

    .line 59
    :cond_0
    move-object v3, v0

    .line 60
    :goto_1
    :try_start_2
    invoke-static {v2, v6, v3}, Lj$/util/concurrent/ConcurrentHashMap;->h([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)V

    .line 61
    .line 62
    .line 63
    move v3, v8

    .line 64
    goto :goto_2

    .line 65
    :catchall_0
    move-exception p0

    .line 66
    invoke-static {v2, v6, v0}, Lj$/util/concurrent/ConcurrentHashMap;->h([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)V

    .line 67
    .line 68
    .line 69
    throw p0

    .line 70
    :cond_1
    :goto_2
    monitor-exit v9

    .line 71
    if-eqz v3, :cond_17

    .line 72
    .line 73
    goto/16 :goto_b

    .line 74
    .line 75
    :goto_3
    monitor-exit v9
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 76
    throw p0

    .line 77
    :catchall_1
    move-exception p0

    .line 78
    goto :goto_3

    .line 79
    :cond_2
    iget v9, v7, Lj$/util/concurrent/k;->a:I

    .line 80
    .line 81
    const/4 v10, -0x1

    .line 82
    if-ne v9, v10, :cond_3

    .line 83
    .line 84
    invoke-virtual {p0, v2, v7}, Lj$/util/concurrent/ConcurrentHashMap;->d([Lj$/util/concurrent/k;Lj$/util/concurrent/k;)[Lj$/util/concurrent/k;

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    goto/16 :goto_d

    .line 89
    .line 90
    :cond_3
    monitor-enter v7

    .line 91
    :try_start_3
    invoke-static {v2, v6}, Lj$/util/concurrent/ConcurrentHashMap;->k([Lj$/util/concurrent/k;I)Lj$/util/concurrent/k;

    .line 92
    .line 93
    .line 94
    move-result-object v11

    .line 95
    if-ne v11, v7, :cond_13

    .line 96
    .line 97
    if-ltz v9, :cond_a

    .line 98
    .line 99
    move-object v9, v0

    .line 100
    move-object v5, v7

    .line 101
    move v3, v8

    .line 102
    :goto_4
    iget v11, v5, Lj$/util/concurrent/k;->a:I

    .line 103
    .line 104
    if-ne v11, v1, :cond_7

    .line 105
    .line 106
    iget-object v11, v5, Lj$/util/concurrent/k;->b:Ljava/lang/Object;

    .line 107
    .line 108
    if-eq v11, p1, :cond_4

    .line 109
    .line 110
    if-eqz v11, :cond_7

    .line 111
    .line 112
    invoke-virtual {p1, v11}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 113
    .line 114
    .line 115
    move-result v11

    .line 116
    if-eqz v11, :cond_7

    .line 117
    .line 118
    :cond_4
    iget-object v8, v5, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 119
    .line 120
    invoke-interface {p2, p1, v8}, Ljava/util/function/BiFunction;->apply(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object v8

    .line 124
    if-eqz v8, :cond_5

    .line 125
    .line 126
    iput-object v8, v5, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 127
    .line 128
    move-object v5, v8

    .line 129
    goto/16 :goto_a

    .line 130
    .line 131
    :cond_5
    iget-object v4, v5, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 132
    .line 133
    if-eqz v9, :cond_6

    .line 134
    .line 135
    iput-object v4, v9, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 136
    .line 137
    goto :goto_5

    .line 138
    :cond_6
    invoke-static {v2, v6, v4}, Lj$/util/concurrent/ConcurrentHashMap;->h([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)V

    .line 139
    .line 140
    .line 141
    :goto_5
    move-object v5, v8

    .line 142
    move v4, v10

    .line 143
    goto/16 :goto_a

    .line 144
    .line 145
    :cond_7
    iget-object v9, v5, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 146
    .line 147
    if-nez v9, :cond_9

    .line 148
    .line 149
    invoke-interface {p2, p1, v0}, Ljava/util/function/BiFunction;->apply(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object v9

    .line 153
    if-eqz v9, :cond_11

    .line 154
    .line 155
    iget-object v4, v5, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 156
    .line 157
    if-nez v4, :cond_8

    .line 158
    .line 159
    new-instance v4, Lj$/util/concurrent/k;

    .line 160
    .line 161
    invoke-direct {v4, v1, p1, v9}, Lj$/util/concurrent/k;-><init>(ILjava/lang/Object;Ljava/lang/Object;)V

    .line 162
    .line 163
    .line 164
    iput-object v4, v5, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 165
    .line 166
    move v4, v8

    .line 167
    goto :goto_9

    .line 168
    :cond_8
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 169
    .line 170
    const-string p1, "Recursive update"

    .line 171
    .line 172
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 173
    .line 174
    .line 175
    throw p0

    .line 176
    :cond_9
    add-int/lit8 v3, v3, 0x1

    .line 177
    .line 178
    move-object v12, v9

    .line 179
    move-object v9, v5

    .line 180
    move-object v5, v12

    .line 181
    goto :goto_4

    .line 182
    :cond_a
    instance-of v9, v7, Lj$/util/concurrent/p;

    .line 183
    .line 184
    if-eqz v9, :cond_12

    .line 185
    .line 186
    move-object v3, v7

    .line 187
    check-cast v3, Lj$/util/concurrent/p;

    .line 188
    .line 189
    iget-object v5, v3, Lj$/util/concurrent/p;->e:Lj$/util/concurrent/q;

    .line 190
    .line 191
    if-eqz v5, :cond_b

    .line 192
    .line 193
    invoke-virtual {v5, v1, p1, v0}, Lj$/util/concurrent/q;->b(ILjava/lang/Object;Ljava/lang/Class;)Lj$/util/concurrent/q;

    .line 194
    .line 195
    .line 196
    move-result-object v5

    .line 197
    goto :goto_6

    .line 198
    :cond_b
    move-object v5, v0

    .line 199
    :goto_6
    if-nez v5, :cond_c

    .line 200
    .line 201
    move-object v9, v0

    .line 202
    goto :goto_7

    .line 203
    :cond_c
    iget-object v9, v5, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 204
    .line 205
    :goto_7
    invoke-interface {p2, p1, v9}, Ljava/util/function/BiFunction;->apply(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 206
    .line 207
    .line 208
    move-result-object v9

    .line 209
    if-eqz v9, :cond_e

    .line 210
    .line 211
    if-eqz v5, :cond_d

    .line 212
    .line 213
    iput-object v9, v5, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 214
    .line 215
    goto :goto_8

    .line 216
    :cond_d
    invoke-virtual {v3, v1, p1, v9}, Lj$/util/concurrent/p;->e(ILjava/lang/Object;Ljava/lang/Object;)Lj$/util/concurrent/q;

    .line 217
    .line 218
    .line 219
    move v4, v8

    .line 220
    goto :goto_8

    .line 221
    :cond_e
    if-eqz v5, :cond_10

    .line 222
    .line 223
    invoke-virtual {v3, v5}, Lj$/util/concurrent/p;->f(Lj$/util/concurrent/q;)Z

    .line 224
    .line 225
    .line 226
    move-result v4

    .line 227
    if-eqz v4, :cond_f

    .line 228
    .line 229
    iget-object v3, v3, Lj$/util/concurrent/p;->f:Lj$/util/concurrent/q;

    .line 230
    .line 231
    invoke-static {v3}, Lj$/util/concurrent/ConcurrentHashMap;->p(Lj$/util/concurrent/q;)Lj$/util/concurrent/k;

    .line 232
    .line 233
    .line 234
    move-result-object v3

    .line 235
    invoke-static {v2, v6, v3}, Lj$/util/concurrent/ConcurrentHashMap;->h([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)V

    .line 236
    .line 237
    .line 238
    :cond_f
    move v4, v10

    .line 239
    :cond_10
    :goto_8
    move v3, v8

    .line 240
    :cond_11
    :goto_9
    move-object v5, v9

    .line 241
    goto :goto_a

    .line 242
    :cond_12
    instance-of v8, v7, Lj$/util/concurrent/l;

    .line 243
    .line 244
    if-eqz v8, :cond_13

    .line 245
    .line 246
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 247
    .line 248
    const-string p1, "Recursive update"

    .line 249
    .line 250
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 251
    .line 252
    .line 253
    throw p0

    .line 254
    :cond_13
    :goto_a
    monitor-exit v7
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 255
    if-eqz v3, :cond_17

    .line 256
    .line 257
    const/16 p1, 0x8

    .line 258
    .line 259
    if-lt v3, p1, :cond_14

    .line 260
    .line 261
    invoke-virtual {p0, v2, v6}, Lj$/util/concurrent/ConcurrentHashMap;->n([Lj$/util/concurrent/k;I)V

    .line 262
    .line 263
    .line 264
    :cond_14
    :goto_b
    if-eqz v4, :cond_15

    .line 265
    .line 266
    int-to-long p1, v4

    .line 267
    invoke-virtual {p0, p1, p2, v3}, Lj$/util/concurrent/ConcurrentHashMap;->a(JI)V

    .line 268
    .line 269
    .line 270
    :cond_15
    return-object v5

    .line 271
    :goto_c
    :try_start_4
    monitor-exit v7
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 272
    throw p0

    .line 273
    :catchall_2
    move-exception p0

    .line 274
    goto :goto_c

    .line 275
    :cond_16
    invoke-virtual {p0}, Lj$/util/concurrent/ConcurrentHashMap;->e()[Lj$/util/concurrent/k;

    .line 276
    .line 277
    .line 278
    move-result-object v2

    .line 279
    :cond_17
    :goto_d
    goto/16 :goto_0

    .line 280
    .line 281
    :cond_18
    throw v0
.end method

.method public final computeIfAbsent(Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;
    .locals 11

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_15

    .line 3
    .line 4
    if-eqz p2, :cond_15

    .line 5
    .line 6
    invoke-virtual {p1}, Ljava/lang/Object;->hashCode()I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    invoke-static {v1}, Lj$/util/concurrent/ConcurrentHashMap;->i(I)I

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    iget-object v2, p0, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;

    .line 15
    .line 16
    const/4 v3, 0x0

    .line 17
    move-object v5, v0

    .line 18
    move v4, v3

    .line 19
    :goto_0
    if-eqz v2, :cond_13

    .line 20
    .line 21
    array-length v6, v2

    .line 22
    if-eqz v6, :cond_13

    .line 23
    .line 24
    add-int/lit8 v6, v6, -0x1

    .line 25
    .line 26
    and-int/2addr v6, v1

    .line 27
    invoke-static {v2, v6}, Lj$/util/concurrent/ConcurrentHashMap;->k([Lj$/util/concurrent/k;I)Lj$/util/concurrent/k;

    .line 28
    .line 29
    .line 30
    move-result-object v7

    .line 31
    const/4 v8, 0x1

    .line 32
    if-nez v7, :cond_2

    .line 33
    .line 34
    new-instance v9, Lj$/util/concurrent/l;

    .line 35
    .line 36
    invoke-direct {v9}, Lj$/util/concurrent/l;-><init>()V

    .line 37
    .line 38
    .line 39
    monitor-enter v9

    .line 40
    :try_start_0
    invoke-static {v2, v6, v9}, Lj$/util/concurrent/ConcurrentHashMap;->b([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)Z

    .line 41
    .line 42
    .line 43
    move-result v7
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 44
    if-eqz v7, :cond_1

    .line 45
    .line 46
    :try_start_1
    invoke-interface {p2, p1}, Ljava/util/function/Function;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v5

    .line 50
    if-eqz v5, :cond_0

    .line 51
    .line 52
    new-instance v4, Lj$/util/concurrent/k;

    .line 53
    .line 54
    invoke-direct {v4, v1, p1, v5}, Lj$/util/concurrent/k;-><init>(ILjava/lang/Object;Ljava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 55
    .line 56
    .line 57
    goto :goto_1

    .line 58
    :cond_0
    move-object v4, v0

    .line 59
    :goto_1
    :try_start_2
    invoke-static {v2, v6, v4}, Lj$/util/concurrent/ConcurrentHashMap;->h([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)V

    .line 60
    .line 61
    .line 62
    move v4, v8

    .line 63
    goto :goto_2

    .line 64
    :catchall_0
    move-exception p0

    .line 65
    invoke-static {v2, v6, v0}, Lj$/util/concurrent/ConcurrentHashMap;->h([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)V

    .line 66
    .line 67
    .line 68
    throw p0

    .line 69
    :cond_1
    :goto_2
    monitor-exit v9

    .line 70
    if-eqz v4, :cond_14

    .line 71
    .line 72
    goto/16 :goto_9

    .line 73
    .line 74
    :goto_3
    monitor-exit v9
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 75
    throw p0

    .line 76
    :catchall_1
    move-exception p0

    .line 77
    goto :goto_3

    .line 78
    :cond_2
    iget v9, v7, Lj$/util/concurrent/k;->a:I

    .line 79
    .line 80
    const/4 v10, -0x1

    .line 81
    if-ne v9, v10, :cond_3

    .line 82
    .line 83
    invoke-virtual {p0, v2, v7}, Lj$/util/concurrent/ConcurrentHashMap;->d([Lj$/util/concurrent/k;Lj$/util/concurrent/k;)[Lj$/util/concurrent/k;

    .line 84
    .line 85
    .line 86
    move-result-object v2

    .line 87
    goto/16 :goto_b

    .line 88
    .line 89
    :cond_3
    if-ne v9, v1, :cond_5

    .line 90
    .line 91
    iget-object v10, v7, Lj$/util/concurrent/k;->b:Ljava/lang/Object;

    .line 92
    .line 93
    if-eq v10, p1, :cond_4

    .line 94
    .line 95
    if-eqz v10, :cond_5

    .line 96
    .line 97
    invoke-virtual {p1, v10}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 98
    .line 99
    .line 100
    move-result v10

    .line 101
    if-eqz v10, :cond_5

    .line 102
    .line 103
    :cond_4
    iget-object v10, v7, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 104
    .line 105
    if-nez v10, :cond_12

    .line 106
    .line 107
    :cond_5
    monitor-enter v7

    .line 108
    :try_start_3
    invoke-static {v2, v6}, Lj$/util/concurrent/ConcurrentHashMap;->k([Lj$/util/concurrent/k;I)Lj$/util/concurrent/k;

    .line 109
    .line 110
    .line 111
    move-result-object v10

    .line 112
    if-ne v10, v7, :cond_f

    .line 113
    .line 114
    if-ltz v9, :cond_b

    .line 115
    .line 116
    move-object v5, v7

    .line 117
    move v4, v8

    .line 118
    :goto_4
    iget v9, v5, Lj$/util/concurrent/k;->a:I

    .line 119
    .line 120
    if-ne v9, v1, :cond_7

    .line 121
    .line 122
    iget-object v9, v5, Lj$/util/concurrent/k;->b:Ljava/lang/Object;

    .line 123
    .line 124
    if-eq v9, p1, :cond_6

    .line 125
    .line 126
    if-eqz v9, :cond_7

    .line 127
    .line 128
    invoke-virtual {p1, v9}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 129
    .line 130
    .line 131
    move-result v9

    .line 132
    if-eqz v9, :cond_7

    .line 133
    .line 134
    :cond_6
    iget-object v5, v5, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 135
    .line 136
    goto :goto_7

    .line 137
    :cond_7
    iget-object v9, v5, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 138
    .line 139
    if-nez v9, :cond_a

    .line 140
    .line 141
    invoke-interface {p2, p1}, Ljava/util/function/Function;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    move-result-object v9

    .line 145
    if-eqz v9, :cond_9

    .line 146
    .line 147
    iget-object v10, v5, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 148
    .line 149
    if-nez v10, :cond_8

    .line 150
    .line 151
    new-instance v10, Lj$/util/concurrent/k;

    .line 152
    .line 153
    invoke-direct {v10, v1, p1, v9}, Lj$/util/concurrent/k;-><init>(ILjava/lang/Object;Ljava/lang/Object;)V

    .line 154
    .line 155
    .line 156
    iput-object v10, v5, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 157
    .line 158
    goto :goto_5

    .line 159
    :cond_8
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 160
    .line 161
    const-string p1, "Recursive update"

    .line 162
    .line 163
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 164
    .line 165
    .line 166
    throw p0

    .line 167
    :cond_9
    move v8, v3

    .line 168
    :goto_5
    move-object v5, v9

    .line 169
    goto :goto_8

    .line 170
    :cond_a
    add-int/lit8 v4, v4, 0x1

    .line 171
    .line 172
    move-object v5, v9

    .line 173
    goto :goto_4

    .line 174
    :cond_b
    instance-of v9, v7, Lj$/util/concurrent/p;

    .line 175
    .line 176
    if-eqz v9, :cond_e

    .line 177
    .line 178
    move-object v4, v7

    .line 179
    check-cast v4, Lj$/util/concurrent/p;

    .line 180
    .line 181
    iget-object v5, v4, Lj$/util/concurrent/p;->e:Lj$/util/concurrent/q;

    .line 182
    .line 183
    if-eqz v5, :cond_c

    .line 184
    .line 185
    invoke-virtual {v5, v1, p1, v0}, Lj$/util/concurrent/q;->b(ILjava/lang/Object;Ljava/lang/Class;)Lj$/util/concurrent/q;

    .line 186
    .line 187
    .line 188
    move-result-object v5

    .line 189
    if-eqz v5, :cond_c

    .line 190
    .line 191
    iget-object v4, v5, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 192
    .line 193
    move v8, v3

    .line 194
    move-object v5, v4

    .line 195
    goto :goto_6

    .line 196
    :cond_c
    invoke-interface {p2, p1}, Ljava/util/function/Function;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 197
    .line 198
    .line 199
    move-result-object v5

    .line 200
    if-eqz v5, :cond_d

    .line 201
    .line 202
    invoke-virtual {v4, v1, p1, v5}, Lj$/util/concurrent/p;->e(ILjava/lang/Object;Ljava/lang/Object;)Lj$/util/concurrent/q;

    .line 203
    .line 204
    .line 205
    goto :goto_6

    .line 206
    :cond_d
    move v8, v3

    .line 207
    :goto_6
    const/4 v4, 0x2

    .line 208
    goto :goto_8

    .line 209
    :cond_e
    instance-of v8, v7, Lj$/util/concurrent/l;

    .line 210
    .line 211
    if-eqz v8, :cond_f

    .line 212
    .line 213
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 214
    .line 215
    const-string p1, "Recursive update"

    .line 216
    .line 217
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 218
    .line 219
    .line 220
    throw p0

    .line 221
    :cond_f
    :goto_7
    move v8, v3

    .line 222
    :goto_8
    monitor-exit v7
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 223
    if-eqz v4, :cond_14

    .line 224
    .line 225
    const/16 p1, 0x8

    .line 226
    .line 227
    if-lt v4, p1, :cond_10

    .line 228
    .line 229
    invoke-virtual {p0, v2, v6}, Lj$/util/concurrent/ConcurrentHashMap;->n([Lj$/util/concurrent/k;I)V

    .line 230
    .line 231
    .line 232
    :cond_10
    if-eqz v8, :cond_11

    .line 233
    .line 234
    :goto_9
    if-eqz v5, :cond_11

    .line 235
    .line 236
    const-wide/16 p1, 0x1

    .line 237
    .line 238
    invoke-virtual {p0, p1, p2, v4}, Lj$/util/concurrent/ConcurrentHashMap;->a(JI)V

    .line 239
    .line 240
    .line 241
    :cond_11
    move-object v10, v5

    .line 242
    :cond_12
    return-object v10

    .line 243
    :goto_a
    :try_start_4
    monitor-exit v7
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 244
    throw p0

    .line 245
    :catchall_2
    move-exception p0

    .line 246
    goto :goto_a

    .line 247
    :cond_13
    invoke-virtual {p0}, Lj$/util/concurrent/ConcurrentHashMap;->e()[Lj$/util/concurrent/k;

    .line 248
    .line 249
    .line 250
    move-result-object v2

    .line 251
    :cond_14
    :goto_b
    goto/16 :goto_0

    .line 252
    .line 253
    :cond_15
    throw v0
.end method

.method public final computeIfPresent(Ljava/lang/Object;Ljava/util/function/BiFunction;)Ljava/lang/Object;
    .locals 13

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_f

    .line 3
    .line 4
    if-eqz p2, :cond_f

    .line 5
    .line 6
    invoke-virtual {p1}, Ljava/lang/Object;->hashCode()I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    invoke-static {v1}, Lj$/util/concurrent/ConcurrentHashMap;->i(I)I

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    iget-object v2, p0, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;

    .line 15
    .line 16
    const/4 v3, 0x0

    .line 17
    move-object v5, v0

    .line 18
    move v4, v3

    .line 19
    :goto_0
    if-eqz v2, :cond_d

    .line 20
    .line 21
    array-length v6, v2

    .line 22
    if-eqz v6, :cond_d

    .line 23
    .line 24
    add-int/lit8 v6, v6, -0x1

    .line 25
    .line 26
    and-int/2addr v6, v1

    .line 27
    invoke-static {v2, v6}, Lj$/util/concurrent/ConcurrentHashMap;->k([Lj$/util/concurrent/k;I)Lj$/util/concurrent/k;

    .line 28
    .line 29
    .line 30
    move-result-object v7

    .line 31
    if-eqz v7, :cond_b

    .line 32
    .line 33
    iget v8, v7, Lj$/util/concurrent/k;->a:I

    .line 34
    .line 35
    const/4 v9, -0x1

    .line 36
    if-ne v8, v9, :cond_0

    .line 37
    .line 38
    invoke-virtual {p0, v2, v7}, Lj$/util/concurrent/ConcurrentHashMap;->d([Lj$/util/concurrent/k;Lj$/util/concurrent/k;)[Lj$/util/concurrent/k;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    goto/16 :goto_6

    .line 43
    .line 44
    :cond_0
    monitor-enter v7

    .line 45
    :try_start_0
    invoke-static {v2, v6}, Lj$/util/concurrent/ConcurrentHashMap;->k([Lj$/util/concurrent/k;I)Lj$/util/concurrent/k;

    .line 46
    .line 47
    .line 48
    move-result-object v10

    .line 49
    if-ne v10, v7, :cond_a

    .line 50
    .line 51
    if-ltz v8, :cond_5

    .line 52
    .line 53
    const/4 v4, 0x1

    .line 54
    move-object v10, v0

    .line 55
    move-object v8, v7

    .line 56
    :goto_1
    iget v11, v8, Lj$/util/concurrent/k;->a:I

    .line 57
    .line 58
    if-ne v11, v1, :cond_4

    .line 59
    .line 60
    iget-object v11, v8, Lj$/util/concurrent/k;->b:Ljava/lang/Object;

    .line 61
    .line 62
    if-eq v11, p1, :cond_1

    .line 63
    .line 64
    if-eqz v11, :cond_4

    .line 65
    .line 66
    invoke-virtual {p1, v11}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 67
    .line 68
    .line 69
    move-result v11

    .line 70
    if-eqz v11, :cond_4

    .line 71
    .line 72
    :cond_1
    iget-object v5, v8, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 73
    .line 74
    invoke-interface {p2, p1, v5}, Ljava/util/function/BiFunction;->apply(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object v5

    .line 78
    if-eqz v5, :cond_2

    .line 79
    .line 80
    iput-object v5, v8, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 81
    .line 82
    goto :goto_4

    .line 83
    :cond_2
    iget-object v3, v8, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 84
    .line 85
    if-eqz v10, :cond_3

    .line 86
    .line 87
    iput-object v3, v10, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 88
    .line 89
    goto :goto_2

    .line 90
    :cond_3
    invoke-static {v2, v6, v3}, Lj$/util/concurrent/ConcurrentHashMap;->h([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)V

    .line 91
    .line 92
    .line 93
    :goto_2
    move v3, v9

    .line 94
    goto :goto_4

    .line 95
    :cond_4
    iget-object v10, v8, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 96
    .line 97
    if-eqz v10, :cond_a

    .line 98
    .line 99
    add-int/lit8 v4, v4, 0x1

    .line 100
    .line 101
    move-object v12, v10

    .line 102
    move-object v10, v8

    .line 103
    move-object v8, v12

    .line 104
    goto :goto_1

    .line 105
    :cond_5
    instance-of v8, v7, Lj$/util/concurrent/p;

    .line 106
    .line 107
    if-eqz v8, :cond_9

    .line 108
    .line 109
    move-object v4, v7

    .line 110
    check-cast v4, Lj$/util/concurrent/p;

    .line 111
    .line 112
    iget-object v8, v4, Lj$/util/concurrent/p;->e:Lj$/util/concurrent/q;

    .line 113
    .line 114
    if-eqz v8, :cond_8

    .line 115
    .line 116
    invoke-virtual {v8, v1, p1, v0}, Lj$/util/concurrent/q;->b(ILjava/lang/Object;Ljava/lang/Class;)Lj$/util/concurrent/q;

    .line 117
    .line 118
    .line 119
    move-result-object v8

    .line 120
    if-eqz v8, :cond_8

    .line 121
    .line 122
    iget-object v5, v8, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 123
    .line 124
    invoke-interface {p2, p1, v5}, Ljava/util/function/BiFunction;->apply(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    move-result-object v5

    .line 128
    if-eqz v5, :cond_6

    .line 129
    .line 130
    iput-object v5, v8, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 131
    .line 132
    goto :goto_3

    .line 133
    :cond_6
    invoke-virtual {v4, v8}, Lj$/util/concurrent/p;->f(Lj$/util/concurrent/q;)Z

    .line 134
    .line 135
    .line 136
    move-result v3

    .line 137
    if-eqz v3, :cond_7

    .line 138
    .line 139
    iget-object v3, v4, Lj$/util/concurrent/p;->f:Lj$/util/concurrent/q;

    .line 140
    .line 141
    invoke-static {v3}, Lj$/util/concurrent/ConcurrentHashMap;->p(Lj$/util/concurrent/q;)Lj$/util/concurrent/k;

    .line 142
    .line 143
    .line 144
    move-result-object v3

    .line 145
    invoke-static {v2, v6, v3}, Lj$/util/concurrent/ConcurrentHashMap;->h([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)V

    .line 146
    .line 147
    .line 148
    :cond_7
    move v3, v9

    .line 149
    :cond_8
    :goto_3
    const/4 v4, 0x2

    .line 150
    goto :goto_4

    .line 151
    :cond_9
    instance-of v6, v7, Lj$/util/concurrent/l;

    .line 152
    .line 153
    if-eqz v6, :cond_a

    .line 154
    .line 155
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 156
    .line 157
    const-string p1, "Recursive update"

    .line 158
    .line 159
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 160
    .line 161
    .line 162
    throw p0

    .line 163
    :cond_a
    :goto_4
    monitor-exit v7
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 164
    if-eqz v4, :cond_e

    .line 165
    .line 166
    :cond_b
    if-eqz v3, :cond_c

    .line 167
    .line 168
    int-to-long p1, v3

    .line 169
    invoke-virtual {p0, p1, p2, v4}, Lj$/util/concurrent/ConcurrentHashMap;->a(JI)V

    .line 170
    .line 171
    .line 172
    :cond_c
    return-object v5

    .line 173
    :goto_5
    :try_start_1
    monitor-exit v7
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 174
    throw p0

    .line 175
    :catchall_0
    move-exception p0

    .line 176
    goto :goto_5

    .line 177
    :cond_d
    invoke-virtual {p0}, Lj$/util/concurrent/ConcurrentHashMap;->e()[Lj$/util/concurrent/k;

    .line 178
    .line 179
    .line 180
    move-result-object v2

    .line 181
    :cond_e
    :goto_6
    goto/16 :goto_0

    .line 182
    .line 183
    :cond_f
    throw v0
.end method

.method public containsKey(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method

.method public containsValue(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    if-eqz p0, :cond_2

    .line 8
    .line 9
    new-instance v1, Lj$/util/concurrent/o;

    .line 10
    .line 11
    array-length v2, p0

    .line 12
    invoke-direct {v1, p0, v2, v0, v2}, Lj$/util/concurrent/o;-><init>([Lj$/util/concurrent/k;III)V

    .line 13
    .line 14
    .line 15
    :goto_0
    invoke-virtual {v1}, Lj$/util/concurrent/o;->a()Lj$/util/concurrent/k;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    if-eqz p0, :cond_2

    .line 20
    .line 21
    iget-object p0, p0, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 22
    .line 23
    if-eq p0, p1, :cond_1

    .line 24
    .line 25
    if-eqz p0, :cond_0

    .line 26
    .line 27
    invoke-virtual {p1, p0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 28
    .line 29
    .line 30
    move-result p0

    .line 31
    if-nez p0, :cond_1

    .line 32
    .line 33
    :cond_0
    goto :goto_0

    .line 34
    :cond_1
    const/4 v0, 0x1

    .line 35
    :cond_2
    return v0
.end method

.method public final d([Lj$/util/concurrent/k;Lj$/util/concurrent/k;)[Lj$/util/concurrent/k;
    .locals 7

    .line 1
    instance-of v0, p2, Lj$/util/concurrent/g;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    check-cast p2, Lj$/util/concurrent/g;

    .line 6
    .line 7
    iget-object p2, p2, Lj$/util/concurrent/g;->e:[Lj$/util/concurrent/k;

    .line 8
    .line 9
    if-eqz p2, :cond_2

    .line 10
    .line 11
    array-length v0, p1

    .line 12
    invoke-static {v0}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    const v1, 0x8000

    .line 17
    .line 18
    .line 19
    or-int/2addr v0, v1

    .line 20
    :goto_0
    iget-object v1, p0, Lj$/util/concurrent/ConcurrentHashMap;->b:[Lj$/util/concurrent/k;

    .line 21
    .line 22
    if-ne p2, v1, :cond_1

    .line 23
    .line 24
    iget-object v1, p0, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;

    .line 25
    .line 26
    if-ne v1, p1, :cond_1

    .line 27
    .line 28
    iget v5, p0, Lj$/util/concurrent/ConcurrentHashMap;->sizeCtl:I

    .line 29
    .line 30
    if-gez v5, :cond_1

    .line 31
    .line 32
    ushr-int/lit8 v1, v5, 0x10

    .line 33
    .line 34
    if-ne v1, v0, :cond_1

    .line 35
    .line 36
    add-int/lit8 v1, v0, 0x1

    .line 37
    .line 38
    if-eq v5, v1, :cond_1

    .line 39
    .line 40
    const v1, 0xffff

    .line 41
    .line 42
    .line 43
    add-int/2addr v1, v0

    .line 44
    if-eq v5, v1, :cond_1

    .line 45
    .line 46
    iget v1, p0, Lj$/util/concurrent/ConcurrentHashMap;->transferIndex:I

    .line 47
    .line 48
    if-lez v1, :cond_1

    .line 49
    .line 50
    sget-object v1, Lj$/util/concurrent/ConcurrentHashMap;->h:Lj$/sun/misc/a;

    .line 51
    .line 52
    sget-wide v3, Lj$/util/concurrent/ConcurrentHashMap;->i:J

    .line 53
    .line 54
    add-int/lit8 v6, v5, 0x1

    .line 55
    .line 56
    iget-object v1, v1, Lj$/sun/misc/a;->a:Lsun/misc/Unsafe;

    .line 57
    .line 58
    move-object v2, p0

    .line 59
    invoke-virtual/range {v1 .. v6}, Lsun/misc/Unsafe;->compareAndSwapInt(Ljava/lang/Object;JII)Z

    .line 60
    .line 61
    .line 62
    move-result p0

    .line 63
    if-eqz p0, :cond_0

    .line 64
    .line 65
    invoke-virtual {v2, p1, p2}, Lj$/util/concurrent/ConcurrentHashMap;->m([Lj$/util/concurrent/k;[Lj$/util/concurrent/k;)V

    .line 66
    .line 67
    .line 68
    goto :goto_1

    .line 69
    :cond_0
    move-object p0, v2

    .line 70
    goto :goto_0

    .line 71
    :cond_1
    :goto_1
    return-object p2

    .line 72
    :cond_2
    move-object v2, p0

    .line 73
    iget-object p0, v2, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;

    .line 74
    .line 75
    return-object p0
.end method

.method public final e()[Lj$/util/concurrent/k;
    .locals 6

    .line 1
    :goto_0
    iget-object v0, p0, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    array-length v1, v0

    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    return-object v0

    .line 9
    :cond_0
    iget v4, p0, Lj$/util/concurrent/ConcurrentHashMap;->sizeCtl:I

    .line 10
    .line 11
    if-gez v4, :cond_1

    .line 12
    .line 13
    invoke-static {}, Ljava/lang/Thread;->yield()V

    .line 14
    .line 15
    .line 16
    move-object v1, p0

    .line 17
    goto :goto_2

    .line 18
    :cond_1
    sget-object v0, Lj$/util/concurrent/ConcurrentHashMap;->h:Lj$/sun/misc/a;

    .line 19
    .line 20
    sget-wide v2, Lj$/util/concurrent/ConcurrentHashMap;->i:J

    .line 21
    .line 22
    const/4 v5, -0x1

    .line 23
    iget-object v0, v0, Lj$/sun/misc/a;->a:Lsun/misc/Unsafe;

    .line 24
    .line 25
    move-object v1, p0

    .line 26
    invoke-virtual/range {v0 .. v5}, Lsun/misc/Unsafe;->compareAndSwapInt(Ljava/lang/Object;JII)Z

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    if-eqz p0, :cond_5

    .line 31
    .line 32
    :try_start_0
    iget-object p0, v1, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;

    .line 33
    .line 34
    if-eqz p0, :cond_2

    .line 35
    .line 36
    array-length v0, p0

    .line 37
    if-nez v0, :cond_4

    .line 38
    .line 39
    :cond_2
    if-lez v4, :cond_3

    .line 40
    .line 41
    move p0, v4

    .line 42
    goto :goto_1

    .line 43
    :cond_3
    const/16 p0, 0x10

    .line 44
    .line 45
    :goto_1
    new-array v0, p0, [Lj$/util/concurrent/k;

    .line 46
    .line 47
    iput-object v0, v1, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 48
    .line 49
    ushr-int/lit8 v2, p0, 0x2

    .line 50
    .line 51
    sub-int v4, p0, v2

    .line 52
    .line 53
    move-object p0, v0

    .line 54
    :cond_4
    iput v4, v1, Lj$/util/concurrent/ConcurrentHashMap;->sizeCtl:I

    .line 55
    .line 56
    return-object p0

    .line 57
    :catchall_0
    move-exception v0

    .line 58
    move-object p0, v0

    .line 59
    iput v4, v1, Lj$/util/concurrent/ConcurrentHashMap;->sizeCtl:I

    .line 60
    .line 61
    throw p0

    .line 62
    :cond_5
    :goto_2
    move-object p0, v1

    .line 63
    goto :goto_0
.end method

.method public entrySet()Ljava/util/Set;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Ljava/util/Set<",
            "Ljava/util/Map$Entry<",
            "TK;TV;>;>;"
        }
    .end annotation

    .line 1
    iget-object v0, p0, Lj$/util/concurrent/ConcurrentHashMap;->f:Lj$/util/concurrent/e;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lj$/util/concurrent/e;

    .line 6
    .line 7
    invoke-direct {v0, p0}, Lj$/util/concurrent/b;-><init>(Lj$/util/concurrent/ConcurrentHashMap;)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lj$/util/concurrent/ConcurrentHashMap;->f:Lj$/util/concurrent/e;

    .line 11
    .line 12
    :cond_0
    return-object v0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    if-eq p1, p0, :cond_4

    .line 2
    .line 3
    instance-of v0, p1, Ljava/util/Map;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_5

    .line 7
    .line 8
    check-cast p1, Ljava/util/Map;

    .line 9
    .line 10
    iget-object v0, p0, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;

    .line 11
    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    move v2, v1

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    array-length v2, v0

    .line 17
    :goto_0
    new-instance v3, Lj$/util/concurrent/o;

    .line 18
    .line 19
    invoke-direct {v3, v0, v2, v1, v2}, Lj$/util/concurrent/o;-><init>([Lj$/util/concurrent/k;III)V

    .line 20
    .line 21
    .line 22
    :goto_1
    invoke-virtual {v3}, Lj$/util/concurrent/o;->a()Lj$/util/concurrent/k;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    if-eqz v0, :cond_2

    .line 27
    .line 28
    iget-object v2, v0, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 29
    .line 30
    iget-object v0, v0, Lj$/util/concurrent/k;->b:Ljava/lang/Object;

    .line 31
    .line 32
    invoke-interface {p1, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    if-eqz v0, :cond_5

    .line 37
    .line 38
    if-eq v0, v2, :cond_1

    .line 39
    .line 40
    invoke-virtual {v0, v2}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 41
    .line 42
    .line 43
    move-result v0

    .line 44
    if-eqz v0, :cond_5

    .line 45
    .line 46
    :cond_1
    goto :goto_1

    .line 47
    :cond_2
    invoke-interface {p1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    :goto_2
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 56
    .line 57
    .line 58
    move-result v0

    .line 59
    if-eqz v0, :cond_4

    .line 60
    .line 61
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    check-cast v0, Ljava/util/Map$Entry;

    .line 66
    .line 67
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object v2

    .line 71
    if-eqz v2, :cond_5

    .line 72
    .line 73
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    if-eqz v0, :cond_5

    .line 78
    .line 79
    invoke-virtual {p0, v2}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object v2

    .line 83
    if-eqz v2, :cond_5

    .line 84
    .line 85
    if-eq v0, v2, :cond_3

    .line 86
    .line 87
    invoke-virtual {v0, v2}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 88
    .line 89
    .line 90
    move-result v0

    .line 91
    if-eqz v0, :cond_5

    .line 92
    .line 93
    :cond_3
    goto :goto_2

    .line 94
    :cond_4
    const/4 v1, 0x1

    .line 95
    :cond_5
    return v1
.end method

.method public final f(Ljava/lang/Object;Ljava/lang/Object;Z)Ljava/lang/Object;
    .locals 8

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_12

    .line 3
    .line 4
    if-eqz p2, :cond_12

    .line 5
    .line 6
    invoke-virtual {p1}, Ljava/lang/Object;->hashCode()I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    invoke-static {v1}, Lj$/util/concurrent/ConcurrentHashMap;->i(I)I

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    iget-object v2, p0, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;

    .line 15
    .line 16
    const/4 v3, 0x0

    .line 17
    :goto_0
    if-eqz v2, :cond_10

    .line 18
    .line 19
    array-length v4, v2

    .line 20
    if-eqz v4, :cond_10

    .line 21
    .line 22
    add-int/lit8 v4, v4, -0x1

    .line 23
    .line 24
    and-int/2addr v4, v1

    .line 25
    invoke-static {v2, v4}, Lj$/util/concurrent/ConcurrentHashMap;->k([Lj$/util/concurrent/k;I)Lj$/util/concurrent/k;

    .line 26
    .line 27
    .line 28
    move-result-object v5

    .line 29
    if-nez v5, :cond_0

    .line 30
    .line 31
    new-instance v5, Lj$/util/concurrent/k;

    .line 32
    .line 33
    invoke-direct {v5, v1, p1, p2}, Lj$/util/concurrent/k;-><init>(ILjava/lang/Object;Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    invoke-static {v2, v4, v5}, Lj$/util/concurrent/ConcurrentHashMap;->b([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)Z

    .line 37
    .line 38
    .line 39
    move-result v4

    .line 40
    if-eqz v4, :cond_11

    .line 41
    .line 42
    goto/16 :goto_5

    .line 43
    .line 44
    :cond_0
    iget v6, v5, Lj$/util/concurrent/k;->a:I

    .line 45
    .line 46
    const/4 v7, -0x1

    .line 47
    if-ne v6, v7, :cond_1

    .line 48
    .line 49
    invoke-virtual {p0, v2, v5}, Lj$/util/concurrent/ConcurrentHashMap;->d([Lj$/util/concurrent/k;Lj$/util/concurrent/k;)[Lj$/util/concurrent/k;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    goto/16 :goto_8

    .line 54
    .line 55
    :cond_1
    if-eqz p3, :cond_3

    .line 56
    .line 57
    if-ne v6, v1, :cond_3

    .line 58
    .line 59
    iget-object v7, v5, Lj$/util/concurrent/k;->b:Ljava/lang/Object;

    .line 60
    .line 61
    if-eq v7, p1, :cond_2

    .line 62
    .line 63
    if-eqz v7, :cond_3

    .line 64
    .line 65
    invoke-virtual {p1, v7}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 66
    .line 67
    .line 68
    move-result v7

    .line 69
    if-eqz v7, :cond_3

    .line 70
    .line 71
    :cond_2
    iget-object v7, v5, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 72
    .line 73
    if-nez v7, :cond_e

    .line 74
    .line 75
    :cond_3
    monitor-enter v5

    .line 76
    :try_start_0
    invoke-static {v2, v4}, Lj$/util/concurrent/ConcurrentHashMap;->k([Lj$/util/concurrent/k;I)Lj$/util/concurrent/k;

    .line 77
    .line 78
    .line 79
    move-result-object v7

    .line 80
    if-ne v7, v5, :cond_b

    .line 81
    .line 82
    if-ltz v6, :cond_7

    .line 83
    .line 84
    const/4 v3, 0x1

    .line 85
    move-object v6, v5

    .line 86
    :goto_1
    iget v7, v6, Lj$/util/concurrent/k;->a:I

    .line 87
    .line 88
    if-ne v7, v1, :cond_5

    .line 89
    .line 90
    iget-object v7, v6, Lj$/util/concurrent/k;->b:Ljava/lang/Object;

    .line 91
    .line 92
    if-eq v7, p1, :cond_4

    .line 93
    .line 94
    if-eqz v7, :cond_5

    .line 95
    .line 96
    invoke-virtual {p1, v7}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 97
    .line 98
    .line 99
    move-result v7

    .line 100
    if-eqz v7, :cond_5

    .line 101
    .line 102
    :cond_4
    iget-object v7, v6, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 103
    .line 104
    if-nez p3, :cond_c

    .line 105
    .line 106
    iput-object p2, v6, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 107
    .line 108
    goto :goto_4

    .line 109
    :cond_5
    iget-object v7, v6, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 110
    .line 111
    if-nez v7, :cond_6

    .line 112
    .line 113
    new-instance v7, Lj$/util/concurrent/k;

    .line 114
    .line 115
    invoke-direct {v7, v1, p1, p2}, Lj$/util/concurrent/k;-><init>(ILjava/lang/Object;Ljava/lang/Object;)V

    .line 116
    .line 117
    .line 118
    iput-object v7, v6, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 119
    .line 120
    goto :goto_3

    .line 121
    :cond_6
    add-int/lit8 v3, v3, 0x1

    .line 122
    .line 123
    move-object v6, v7

    .line 124
    goto :goto_1

    .line 125
    :cond_7
    instance-of v6, v5, Lj$/util/concurrent/p;

    .line 126
    .line 127
    if-eqz v6, :cond_a

    .line 128
    .line 129
    move-object v3, v5

    .line 130
    check-cast v3, Lj$/util/concurrent/p;

    .line 131
    .line 132
    invoke-virtual {v3, v1, p1, p2}, Lj$/util/concurrent/p;->e(ILjava/lang/Object;Ljava/lang/Object;)Lj$/util/concurrent/q;

    .line 133
    .line 134
    .line 135
    move-result-object v3

    .line 136
    if-eqz v3, :cond_9

    .line 137
    .line 138
    iget-object v6, v3, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 139
    .line 140
    if-nez p3, :cond_8

    .line 141
    .line 142
    iput-object p2, v3, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 143
    .line 144
    :cond_8
    move-object v7, v6

    .line 145
    goto :goto_2

    .line 146
    :cond_9
    move-object v7, v0

    .line 147
    :goto_2
    const/4 v3, 0x2

    .line 148
    goto :goto_4

    .line 149
    :cond_a
    instance-of v6, v5, Lj$/util/concurrent/l;

    .line 150
    .line 151
    if-eqz v6, :cond_b

    .line 152
    .line 153
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 154
    .line 155
    const-string p1, "Recursive update"

    .line 156
    .line 157
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 158
    .line 159
    .line 160
    throw p0

    .line 161
    :cond_b
    :goto_3
    move-object v7, v0

    .line 162
    :cond_c
    :goto_4
    monitor-exit v5
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 163
    if-eqz v3, :cond_11

    .line 164
    .line 165
    const/16 p1, 0x8

    .line 166
    .line 167
    if-lt v3, p1, :cond_d

    .line 168
    .line 169
    invoke-virtual {p0, v2, v4}, Lj$/util/concurrent/ConcurrentHashMap;->n([Lj$/util/concurrent/k;I)V

    .line 170
    .line 171
    .line 172
    :cond_d
    if-eqz v7, :cond_f

    .line 173
    .line 174
    :cond_e
    move-object v0, v7

    .line 175
    goto :goto_6

    .line 176
    :cond_f
    :goto_5
    const-wide/16 p1, 0x1

    .line 177
    .line 178
    invoke-virtual {p0, p1, p2, v3}, Lj$/util/concurrent/ConcurrentHashMap;->a(JI)V

    .line 179
    .line 180
    .line 181
    :goto_6
    return-object v0

    .line 182
    :goto_7
    :try_start_1
    monitor-exit v5
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 183
    throw p0

    .line 184
    :catchall_0
    move-exception p0

    .line 185
    goto :goto_7

    .line 186
    :cond_10
    invoke-virtual {p0}, Lj$/util/concurrent/ConcurrentHashMap;->e()[Lj$/util/concurrent/k;

    .line 187
    .line 188
    .line 189
    move-result-object v2

    .line 190
    :cond_11
    :goto_8
    goto/16 :goto_0

    .line 191
    .line 192
    :cond_12
    throw v0
.end method

.method public final forEach(Ljava/util/function/BiConsumer;)V
    .locals 3

    .line 1
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;

    .line 5
    .line 6
    if-eqz p0, :cond_0

    .line 7
    .line 8
    new-instance v0, Lj$/util/concurrent/o;

    .line 9
    .line 10
    array-length v1, p0

    .line 11
    const/4 v2, 0x0

    .line 12
    invoke-direct {v0, p0, v1, v2, v1}, Lj$/util/concurrent/o;-><init>([Lj$/util/concurrent/k;III)V

    .line 13
    .line 14
    .line 15
    :goto_0
    invoke-virtual {v0}, Lj$/util/concurrent/o;->a()Lj$/util/concurrent/k;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    if-eqz p0, :cond_0

    .line 20
    .line 21
    iget-object v1, p0, Lj$/util/concurrent/k;->b:Ljava/lang/Object;

    .line 22
    .line 23
    iget-object p0, p0, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 24
    .line 25
    invoke-interface {p1, v1, p0}, Ljava/util/function/BiConsumer;->accept(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    return-void
.end method

.method public final g(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 12

    .line 1
    invoke-virtual {p1}, Ljava/lang/Object;->hashCode()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-static {v0}, Lj$/util/concurrent/ConcurrentHashMap;->i(I)I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    iget-object v1, p0, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;

    .line 10
    .line 11
    :goto_0
    const/4 v2, 0x0

    .line 12
    if-eqz v1, :cond_f

    .line 13
    .line 14
    array-length v3, v1

    .line 15
    if-eqz v3, :cond_f

    .line 16
    .line 17
    add-int/lit8 v3, v3, -0x1

    .line 18
    .line 19
    and-int/2addr v3, v0

    .line 20
    invoke-static {v1, v3}, Lj$/util/concurrent/ConcurrentHashMap;->k([Lj$/util/concurrent/k;I)Lj$/util/concurrent/k;

    .line 21
    .line 22
    .line 23
    move-result-object v4

    .line 24
    if-eqz v4, :cond_f

    .line 25
    .line 26
    iget v5, v4, Lj$/util/concurrent/k;->a:I

    .line 27
    .line 28
    const/4 v6, -0x1

    .line 29
    if-ne v5, v6, :cond_0

    .line 30
    .line 31
    invoke-virtual {p0, v1, v4}, Lj$/util/concurrent/ConcurrentHashMap;->d([Lj$/util/concurrent/k;Lj$/util/concurrent/k;)[Lj$/util/concurrent/k;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    goto/16 :goto_3

    .line 36
    .line 37
    :cond_0
    monitor-enter v4

    .line 38
    :try_start_0
    invoke-static {v1, v3}, Lj$/util/concurrent/ConcurrentHashMap;->k([Lj$/util/concurrent/k;I)Lj$/util/concurrent/k;

    .line 39
    .line 40
    .line 41
    move-result-object v7

    .line 42
    if-ne v7, v4, :cond_a

    .line 43
    .line 44
    const/4 v7, 0x1

    .line 45
    if-ltz v5, :cond_6

    .line 46
    .line 47
    move-object v8, v2

    .line 48
    move-object v5, v4

    .line 49
    :goto_1
    iget v9, v5, Lj$/util/concurrent/k;->a:I

    .line 50
    .line 51
    if-ne v9, v0, :cond_5

    .line 52
    .line 53
    iget-object v9, v5, Lj$/util/concurrent/k;->b:Ljava/lang/Object;

    .line 54
    .line 55
    if-eq v9, p1, :cond_1

    .line 56
    .line 57
    if-eqz v9, :cond_5

    .line 58
    .line 59
    invoke-virtual {p1, v9}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 60
    .line 61
    .line 62
    move-result v9

    .line 63
    if-eqz v9, :cond_5

    .line 64
    .line 65
    :cond_1
    iget-object v9, v5, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 66
    .line 67
    if-eqz p3, :cond_2

    .line 68
    .line 69
    if-eq p3, v9, :cond_2

    .line 70
    .line 71
    if-eqz v9, :cond_b

    .line 72
    .line 73
    invoke-virtual {p3, v9}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 74
    .line 75
    .line 76
    move-result v10

    .line 77
    if-eqz v10, :cond_b

    .line 78
    .line 79
    :cond_2
    if-eqz p2, :cond_3

    .line 80
    .line 81
    iput-object p2, v5, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 82
    .line 83
    goto :goto_2

    .line 84
    :cond_3
    iget-object v5, v5, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 85
    .line 86
    if-eqz v8, :cond_4

    .line 87
    .line 88
    iput-object v5, v8, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 89
    .line 90
    goto :goto_2

    .line 91
    :cond_4
    invoke-static {v1, v3, v5}, Lj$/util/concurrent/ConcurrentHashMap;->h([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)V

    .line 92
    .line 93
    .line 94
    goto :goto_2

    .line 95
    :cond_5
    iget-object v8, v5, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 96
    .line 97
    if-eqz v8, :cond_b

    .line 98
    .line 99
    move-object v11, v8

    .line 100
    move-object v8, v5

    .line 101
    move-object v5, v11

    .line 102
    goto :goto_1

    .line 103
    :cond_6
    instance-of v5, v4, Lj$/util/concurrent/p;

    .line 104
    .line 105
    if-eqz v5, :cond_9

    .line 106
    .line 107
    move-object v5, v4

    .line 108
    check-cast v5, Lj$/util/concurrent/p;

    .line 109
    .line 110
    iget-object v8, v5, Lj$/util/concurrent/p;->e:Lj$/util/concurrent/q;

    .line 111
    .line 112
    if-eqz v8, :cond_b

    .line 113
    .line 114
    invoke-virtual {v8, v0, p1, v2}, Lj$/util/concurrent/q;->b(ILjava/lang/Object;Ljava/lang/Class;)Lj$/util/concurrent/q;

    .line 115
    .line 116
    .line 117
    move-result-object v8

    .line 118
    if-eqz v8, :cond_b

    .line 119
    .line 120
    iget-object v9, v8, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 121
    .line 122
    if-eqz p3, :cond_7

    .line 123
    .line 124
    if-eq p3, v9, :cond_7

    .line 125
    .line 126
    if-eqz v9, :cond_b

    .line 127
    .line 128
    invoke-virtual {p3, v9}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 129
    .line 130
    .line 131
    move-result v10

    .line 132
    if-eqz v10, :cond_b

    .line 133
    .line 134
    :cond_7
    if-eqz p2, :cond_8

    .line 135
    .line 136
    iput-object p2, v8, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 137
    .line 138
    goto :goto_2

    .line 139
    :cond_8
    invoke-virtual {v5, v8}, Lj$/util/concurrent/p;->f(Lj$/util/concurrent/q;)Z

    .line 140
    .line 141
    .line 142
    move-result v8

    .line 143
    if-eqz v8, :cond_c

    .line 144
    .line 145
    iget-object v5, v5, Lj$/util/concurrent/p;->f:Lj$/util/concurrent/q;

    .line 146
    .line 147
    invoke-static {v5}, Lj$/util/concurrent/ConcurrentHashMap;->p(Lj$/util/concurrent/q;)Lj$/util/concurrent/k;

    .line 148
    .line 149
    .line 150
    move-result-object v5

    .line 151
    invoke-static {v1, v3, v5}, Lj$/util/concurrent/ConcurrentHashMap;->h([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)V

    .line 152
    .line 153
    .line 154
    goto :goto_2

    .line 155
    :cond_9
    instance-of v3, v4, Lj$/util/concurrent/l;

    .line 156
    .line 157
    if-eqz v3, :cond_a

    .line 158
    .line 159
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 160
    .line 161
    const-string p1, "Recursive update"

    .line 162
    .line 163
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 164
    .line 165
    .line 166
    throw p0

    .line 167
    :cond_a
    const/4 v7, 0x0

    .line 168
    :cond_b
    move-object v9, v2

    .line 169
    :cond_c
    :goto_2
    monitor-exit v4
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 170
    if-eqz v7, :cond_e

    .line 171
    .line 172
    if-eqz v9, :cond_f

    .line 173
    .line 174
    if-nez p2, :cond_d

    .line 175
    .line 176
    const-wide/16 p1, -0x1

    .line 177
    .line 178
    invoke-virtual {p0, p1, p2, v6}, Lj$/util/concurrent/ConcurrentHashMap;->a(JI)V

    .line 179
    .line 180
    .line 181
    :cond_d
    move-object v2, v9

    .line 182
    goto :goto_5

    .line 183
    :cond_e
    :goto_3
    goto/16 :goto_0

    .line 184
    .line 185
    :goto_4
    :try_start_1
    monitor-exit v4
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 186
    throw p0

    .line 187
    :catchall_0
    move-exception p0

    .line 188
    goto :goto_4

    .line 189
    :cond_f
    :goto_5
    return-object v2
.end method

.method public get(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 3
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/lang/Object;",
            ")TV;"
        }
    .end annotation

    .line 1
    invoke-virtual {p1}, Ljava/lang/Object;->hashCode()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-static {v0}, Lj$/util/concurrent/ConcurrentHashMap;->i(I)I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    iget-object p0, p0, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    if-eqz p0, :cond_5

    .line 13
    .line 14
    array-length v2, p0

    .line 15
    if-lez v2, :cond_5

    .line 16
    .line 17
    add-int/lit8 v2, v2, -0x1

    .line 18
    .line 19
    and-int/2addr v2, v0

    .line 20
    invoke-static {p0, v2}, Lj$/util/concurrent/ConcurrentHashMap;->k([Lj$/util/concurrent/k;I)Lj$/util/concurrent/k;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    if-eqz p0, :cond_5

    .line 25
    .line 26
    iget v2, p0, Lj$/util/concurrent/k;->a:I

    .line 27
    .line 28
    if-ne v2, v0, :cond_1

    .line 29
    .line 30
    iget-object v2, p0, Lj$/util/concurrent/k;->b:Ljava/lang/Object;

    .line 31
    .line 32
    if-eq v2, p1, :cond_0

    .line 33
    .line 34
    if-eqz v2, :cond_2

    .line 35
    .line 36
    invoke-virtual {p1, v2}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    move-result v2

    .line 40
    if-eqz v2, :cond_2

    .line 41
    .line 42
    :cond_0
    iget-object v1, p0, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 43
    .line 44
    goto :goto_1

    .line 45
    :cond_1
    if-gez v2, :cond_2

    .line 46
    .line 47
    invoke-virtual {p0, v0, p1}, Lj$/util/concurrent/k;->a(ILjava/lang/Object;)Lj$/util/concurrent/k;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    if-eqz p0, :cond_5

    .line 52
    .line 53
    iget-object v1, p0, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 54
    .line 55
    goto :goto_1

    .line 56
    :cond_2
    :goto_0
    iget-object p0, p0, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 57
    .line 58
    if-eqz p0, :cond_5

    .line 59
    .line 60
    iget v2, p0, Lj$/util/concurrent/k;->a:I

    .line 61
    .line 62
    if-ne v2, v0, :cond_4

    .line 63
    .line 64
    iget-object v2, p0, Lj$/util/concurrent/k;->b:Ljava/lang/Object;

    .line 65
    .line 66
    if-eq v2, p1, :cond_3

    .line 67
    .line 68
    if-eqz v2, :cond_4

    .line 69
    .line 70
    invoke-virtual {p1, v2}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 71
    .line 72
    .line 73
    move-result v2

    .line 74
    if-eqz v2, :cond_4

    .line 75
    .line 76
    :cond_3
    iget-object v1, p0, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 77
    .line 78
    goto :goto_1

    .line 79
    :cond_4
    goto :goto_0

    .line 80
    :cond_5
    :goto_1
    return-object v1
.end method

.method public final getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    move-object p2, p0

    .line 8
    :cond_0
    return-object p2
.end method

.method public final hashCode()I
    .locals 3

    .line 1
    iget-object p0, p0, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p0, :cond_0

    .line 5
    .line 6
    new-instance v1, Lj$/util/concurrent/o;

    .line 7
    .line 8
    array-length v2, p0

    .line 9
    invoke-direct {v1, p0, v2, v0, v2}, Lj$/util/concurrent/o;-><init>([Lj$/util/concurrent/k;III)V

    .line 10
    .line 11
    .line 12
    :goto_0
    invoke-virtual {v1}, Lj$/util/concurrent/o;->a()Lj$/util/concurrent/k;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    if-eqz p0, :cond_0

    .line 17
    .line 18
    iget-object v2, p0, Lj$/util/concurrent/k;->b:Ljava/lang/Object;

    .line 19
    .line 20
    invoke-virtual {v2}, Ljava/lang/Object;->hashCode()I

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    iget-object p0, p0, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 25
    .line 26
    invoke-virtual {p0}, Ljava/lang/Object;->hashCode()I

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    xor-int/2addr v2, p0

    .line 31
    add-int/2addr v0, v2

    .line 32
    goto :goto_0

    .line 33
    :cond_0
    return v0
.end method

.method public isEmpty()Z
    .locals 4

    .line 1
    invoke-virtual {p0}, Lj$/util/concurrent/ConcurrentHashMap;->j()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    const-wide/16 v2, 0x0

    .line 6
    .line 7
    cmp-long p0, v0, v2

    .line 8
    .line 9
    if-gtz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method public final j()J
    .locals 6

    .line 1
    iget-object v0, p0, Lj$/util/concurrent/ConcurrentHashMap;->c:[Lj$/util/concurrent/c;

    .line 2
    .line 3
    iget-wide v1, p0, Lj$/util/concurrent/ConcurrentHashMap;->baseCount:J

    .line 4
    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    array-length p0, v0

    .line 8
    const/4 v3, 0x0

    .line 9
    :goto_0
    if-ge v3, p0, :cond_1

    .line 10
    .line 11
    aget-object v4, v0, v3

    .line 12
    .line 13
    if-eqz v4, :cond_0

    .line 14
    .line 15
    iget-wide v4, v4, Lj$/util/concurrent/c;->value:J

    .line 16
    .line 17
    add-long/2addr v1, v4

    .line 18
    :cond_0
    add-int/lit8 v3, v3, 0x1

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_1
    return-wide v1
.end method

.method public keySet()Ljava/util/Set;
    .locals 2
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Ljava/util/Set<",
            "TK;>;"
        }
    .end annotation

    .line 1
    iget-object v0, p0, Lj$/util/concurrent/ConcurrentHashMap;->d:Lj$/util/concurrent/ConcurrentHashMap$KeySetView;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lj$/util/concurrent/ConcurrentHashMap$KeySetView;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    invoke-direct {v0, p0, v1}, Lj$/util/concurrent/ConcurrentHashMap$KeySetView;-><init>(Lj$/util/concurrent/ConcurrentHashMap;Ljava/lang/Boolean;)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Lj$/util/concurrent/ConcurrentHashMap;->d:Lj$/util/concurrent/ConcurrentHashMap$KeySetView;

    .line 12
    .line 13
    :cond_0
    return-object v0
.end method

.method public final m([Lj$/util/concurrent/k;[Lj$/util/concurrent/k;)V
    .locals 31

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v6, p1

    .line 4
    .line 5
    array-length v7, v6

    .line 6
    sget v0, Lj$/util/concurrent/ConcurrentHashMap;->g:I

    .line 7
    .line 8
    const/4 v8, 0x1

    .line 9
    if-le v0, v8, :cond_0

    .line 10
    .line 11
    ushr-int/lit8 v2, v7, 0x3

    .line 12
    .line 13
    div-int/2addr v2, v0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    move v2, v7

    .line 16
    :goto_0
    const/16 v9, 0x10

    .line 17
    .line 18
    if-ge v2, v9, :cond_1

    .line 19
    .line 20
    move v10, v9

    .line 21
    goto :goto_1

    .line 22
    :cond_1
    move v10, v2

    .line 23
    :goto_1
    if-nez p2, :cond_2

    .line 24
    .line 25
    shl-int/lit8 v0, v7, 0x1

    .line 26
    .line 27
    :try_start_0
    new-array v0, v0, [Lj$/util/concurrent/k;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 28
    .line 29
    iput-object v0, v1, Lj$/util/concurrent/ConcurrentHashMap;->b:[Lj$/util/concurrent/k;

    .line 30
    .line 31
    iput v7, v1, Lj$/util/concurrent/ConcurrentHashMap;->transferIndex:I

    .line 32
    .line 33
    move-object v11, v0

    .line 34
    goto :goto_2

    .line 35
    :catchall_0
    const v0, 0x7fffffff

    .line 36
    .line 37
    .line 38
    iput v0, v1, Lj$/util/concurrent/ConcurrentHashMap;->sizeCtl:I

    .line 39
    .line 40
    return-void

    .line 41
    :cond_2
    move-object/from16 v11, p2

    .line 42
    .line 43
    :goto_2
    array-length v12, v11

    .line 44
    new-instance v13, Lj$/util/concurrent/g;

    .line 45
    .line 46
    invoke-direct {v13, v11}, Lj$/util/concurrent/g;-><init>([Lj$/util/concurrent/k;)V

    .line 47
    .line 48
    .line 49
    move v15, v8

    .line 50
    const/4 v0, 0x0

    .line 51
    const/4 v2, 0x0

    .line 52
    const/16 v16, 0x0

    .line 53
    .line 54
    :goto_3
    const/4 v3, -0x1

    .line 55
    if-eqz v15, :cond_7

    .line 56
    .line 57
    add-int/lit8 v0, v0, -0x1

    .line 58
    .line 59
    if-ge v0, v2, :cond_5

    .line 60
    .line 61
    if-nez v16, :cond_5

    .line 62
    .line 63
    iget v4, v1, Lj$/util/concurrent/ConcurrentHashMap;->transferIndex:I

    .line 64
    .line 65
    if-lez v4, :cond_6

    .line 66
    .line 67
    sget-object v3, Lj$/util/concurrent/ConcurrentHashMap;->h:Lj$/sun/misc/a;

    .line 68
    .line 69
    sget-wide v17, Lj$/util/concurrent/ConcurrentHashMap;->j:J

    .line 70
    .line 71
    if-le v4, v10, :cond_3

    .line 72
    .line 73
    sub-int v5, v4, v10

    .line 74
    .line 75
    goto :goto_4

    .line 76
    :cond_3
    const/4 v5, 0x0

    .line 77
    :goto_4
    iget-object v3, v3, Lj$/sun/misc/a;->a:Lsun/misc/Unsafe;

    .line 78
    .line 79
    move-wide/from16 v29, v17

    .line 80
    .line 81
    move/from16 v18, v0

    .line 82
    .line 83
    move/from16 v17, v2

    .line 84
    .line 85
    move-object v0, v3

    .line 86
    move-wide/from16 v2, v29

    .line 87
    .line 88
    invoke-virtual/range {v0 .. v5}, Lsun/misc/Unsafe;->compareAndSwapInt(Ljava/lang/Object;JII)Z

    .line 89
    .line 90
    .line 91
    move-result v0

    .line 92
    if-eqz v0, :cond_4

    .line 93
    .line 94
    add-int/lit8 v3, v4, -0x1

    .line 95
    .line 96
    move v2, v5

    .line 97
    goto :goto_5

    .line 98
    :cond_4
    move/from16 v2, v17

    .line 99
    .line 100
    move/from16 v3, v18

    .line 101
    .line 102
    goto :goto_6

    .line 103
    :cond_5
    move/from16 v18, v0

    .line 104
    .line 105
    move/from16 v17, v2

    .line 106
    .line 107
    move/from16 v2, v17

    .line 108
    .line 109
    move/from16 v3, v18

    .line 110
    .line 111
    :cond_6
    :goto_5
    const/4 v15, 0x0

    .line 112
    :goto_6
    move v0, v3

    .line 113
    move/from16 v21, v7

    .line 114
    .line 115
    move/from16 v18, v8

    .line 116
    .line 117
    move/from16 v19, v9

    .line 118
    .line 119
    move/from16 v28, v10

    .line 120
    .line 121
    goto/16 :goto_17

    .line 122
    .line 123
    :cond_7
    move/from16 v17, v2

    .line 124
    .line 125
    const/4 v2, 0x0

    .line 126
    if-ltz v0, :cond_1a

    .line 127
    .line 128
    if-ge v0, v7, :cond_1a

    .line 129
    .line 130
    add-int v4, v0, v7

    .line 131
    .line 132
    if-ge v4, v12, :cond_1a

    .line 133
    .line 134
    invoke-static {v6, v0}, Lj$/util/concurrent/ConcurrentHashMap;->k([Lj$/util/concurrent/k;I)Lj$/util/concurrent/k;

    .line 135
    .line 136
    .line 137
    move-result-object v5

    .line 138
    if-nez v5, :cond_8

    .line 139
    .line 140
    invoke-static {v6, v0, v13}, Lj$/util/concurrent/ConcurrentHashMap;->b([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)Z

    .line 141
    .line 142
    .line 143
    move-result v2

    .line 144
    move/from16 v21, v7

    .line 145
    .line 146
    move/from16 v18, v8

    .line 147
    .line 148
    move/from16 v19, v9

    .line 149
    .line 150
    move/from16 v28, v10

    .line 151
    .line 152
    goto/16 :goto_16

    .line 153
    .line 154
    :cond_8
    move/from16 v18, v8

    .line 155
    .line 156
    iget v8, v5, Lj$/util/concurrent/k;->a:I

    .line 157
    .line 158
    if-ne v8, v3, :cond_9

    .line 159
    .line 160
    move/from16 v21, v7

    .line 161
    .line 162
    move/from16 v19, v9

    .line 163
    .line 164
    move/from16 v28, v10

    .line 165
    .line 166
    move/from16 v2, v18

    .line 167
    .line 168
    goto/16 :goto_16

    .line 169
    .line 170
    :cond_9
    monitor-enter v5

    .line 171
    :try_start_1
    invoke-static {v6, v0}, Lj$/util/concurrent/ConcurrentHashMap;->k([Lj$/util/concurrent/k;I)Lj$/util/concurrent/k;

    .line 172
    .line 173
    .line 174
    move-result-object v3

    .line 175
    if-ne v3, v5, :cond_18

    .line 176
    .line 177
    if-ltz v8, :cond_f

    .line 178
    .line 179
    and-int/2addr v8, v7

    .line 180
    move-object v3, v5

    .line 181
    move-object v15, v3

    .line 182
    :goto_7
    iget-object v15, v15, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 183
    .line 184
    if-eqz v15, :cond_b

    .line 185
    .line 186
    move/from16 v19, v9

    .line 187
    .line 188
    iget v9, v15, Lj$/util/concurrent/k;->a:I

    .line 189
    .line 190
    and-int/2addr v9, v7

    .line 191
    if-eq v9, v8, :cond_a

    .line 192
    .line 193
    move v8, v9

    .line 194
    move-object v3, v15

    .line 195
    :cond_a
    move/from16 v9, v19

    .line 196
    .line 197
    goto :goto_7

    .line 198
    :cond_b
    move/from16 v19, v9

    .line 199
    .line 200
    if-nez v8, :cond_c

    .line 201
    .line 202
    move-object v8, v2

    .line 203
    move-object v2, v3

    .line 204
    goto :goto_8

    .line 205
    :cond_c
    move-object v8, v3

    .line 206
    :goto_8
    move-object v9, v5

    .line 207
    :goto_9
    if-eq v9, v3, :cond_e

    .line 208
    .line 209
    iget v15, v9, Lj$/util/concurrent/k;->a:I

    .line 210
    .line 211
    iget-object v14, v9, Lj$/util/concurrent/k;->b:Ljava/lang/Object;

    .line 212
    .line 213
    move-object/from16 v20, v3

    .line 214
    .line 215
    iget-object v3, v9, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 216
    .line 217
    and-int v21, v15, v7

    .line 218
    .line 219
    if-nez v21, :cond_d

    .line 220
    .line 221
    move/from16 v21, v7

    .line 222
    .line 223
    new-instance v7, Lj$/util/concurrent/k;

    .line 224
    .line 225
    invoke-direct {v7, v15, v14, v3, v2}, Lj$/util/concurrent/k;-><init>(ILjava/lang/Object;Ljava/lang/Object;Lj$/util/concurrent/k;)V

    .line 226
    .line 227
    .line 228
    move-object v2, v7

    .line 229
    goto :goto_a

    .line 230
    :cond_d
    move/from16 v21, v7

    .line 231
    .line 232
    new-instance v7, Lj$/util/concurrent/k;

    .line 233
    .line 234
    invoke-direct {v7, v15, v14, v3, v8}, Lj$/util/concurrent/k;-><init>(ILjava/lang/Object;Ljava/lang/Object;Lj$/util/concurrent/k;)V

    .line 235
    .line 236
    .line 237
    move-object v8, v7

    .line 238
    :goto_a
    iget-object v9, v9, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 239
    .line 240
    move-object/from16 v3, v20

    .line 241
    .line 242
    move/from16 v7, v21

    .line 243
    .line 244
    goto :goto_9

    .line 245
    :cond_e
    move/from16 v21, v7

    .line 246
    .line 247
    invoke-static {v11, v0, v2}, Lj$/util/concurrent/ConcurrentHashMap;->h([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)V

    .line 248
    .line 249
    .line 250
    invoke-static {v11, v4, v8}, Lj$/util/concurrent/ConcurrentHashMap;->h([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)V

    .line 251
    .line 252
    .line 253
    invoke-static {v6, v0, v13}, Lj$/util/concurrent/ConcurrentHashMap;->h([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)V

    .line 254
    .line 255
    .line 256
    move/from16 v28, v10

    .line 257
    .line 258
    goto/16 :goto_11

    .line 259
    .line 260
    :cond_f
    move/from16 v21, v7

    .line 261
    .line 262
    move/from16 v19, v9

    .line 263
    .line 264
    instance-of v3, v5, Lj$/util/concurrent/p;

    .line 265
    .line 266
    if-eqz v3, :cond_19

    .line 267
    .line 268
    move-object v3, v5

    .line 269
    check-cast v3, Lj$/util/concurrent/p;

    .line 270
    .line 271
    iget-object v7, v3, Lj$/util/concurrent/p;->f:Lj$/util/concurrent/q;

    .line 272
    .line 273
    move-object v8, v2

    .line 274
    move-object v9, v8

    .line 275
    move-object/from16 v20, v3

    .line 276
    .line 277
    move-object v14, v7

    .line 278
    const/4 v3, 0x0

    .line 279
    const/4 v15, 0x0

    .line 280
    move-object v7, v9

    .line 281
    :goto_b
    if-eqz v14, :cond_13

    .line 282
    .line 283
    move/from16 v28, v10

    .line 284
    .line 285
    iget v10, v14, Lj$/util/concurrent/k;->a:I

    .line 286
    .line 287
    new-instance v22, Lj$/util/concurrent/q;

    .line 288
    .line 289
    move/from16 v23, v10

    .line 290
    .line 291
    iget-object v10, v14, Lj$/util/concurrent/k;->b:Ljava/lang/Object;

    .line 292
    .line 293
    move-object/from16 v24, v10

    .line 294
    .line 295
    iget-object v10, v14, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 296
    .line 297
    const/16 v26, 0x0

    .line 298
    .line 299
    const/16 v27, 0x0

    .line 300
    .line 301
    move-object/from16 v25, v10

    .line 302
    .line 303
    invoke-direct/range {v22 .. v27}, Lj$/util/concurrent/q;-><init>(ILjava/lang/Object;Ljava/lang/Object;Lj$/util/concurrent/k;Lj$/util/concurrent/q;)V

    .line 304
    .line 305
    .line 306
    move-object/from16 v10, v22

    .line 307
    .line 308
    and-int v22, v23, v21

    .line 309
    .line 310
    if-nez v22, :cond_11

    .line 311
    .line 312
    iput-object v9, v10, Lj$/util/concurrent/q;->h:Lj$/util/concurrent/q;

    .line 313
    .line 314
    if-nez v9, :cond_10

    .line 315
    .line 316
    move-object v2, v10

    .line 317
    goto :goto_c

    .line 318
    :cond_10
    iput-object v10, v9, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 319
    .line 320
    :goto_c
    add-int/lit8 v15, v15, 0x1

    .line 321
    .line 322
    move-object v9, v10

    .line 323
    goto :goto_e

    .line 324
    :cond_11
    iput-object v8, v10, Lj$/util/concurrent/q;->h:Lj$/util/concurrent/q;

    .line 325
    .line 326
    if-nez v8, :cond_12

    .line 327
    .line 328
    move-object v7, v10

    .line 329
    goto :goto_d

    .line 330
    :cond_12
    iput-object v10, v8, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 331
    .line 332
    :goto_d
    add-int/lit8 v3, v3, 0x1

    .line 333
    .line 334
    move-object v8, v10

    .line 335
    :goto_e
    iget-object v14, v14, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 336
    .line 337
    move/from16 v10, v28

    .line 338
    .line 339
    goto :goto_b

    .line 340
    :cond_13
    move/from16 v28, v10

    .line 341
    .line 342
    const/4 v8, 0x6

    .line 343
    if-gt v15, v8, :cond_14

    .line 344
    .line 345
    invoke-static {v2}, Lj$/util/concurrent/ConcurrentHashMap;->p(Lj$/util/concurrent/q;)Lj$/util/concurrent/k;

    .line 346
    .line 347
    .line 348
    move-result-object v2

    .line 349
    goto :goto_f

    .line 350
    :cond_14
    if-eqz v3, :cond_15

    .line 351
    .line 352
    new-instance v9, Lj$/util/concurrent/p;

    .line 353
    .line 354
    invoke-direct {v9, v2}, Lj$/util/concurrent/p;-><init>(Lj$/util/concurrent/q;)V

    .line 355
    .line 356
    .line 357
    move-object v2, v9

    .line 358
    goto :goto_f

    .line 359
    :cond_15
    move-object/from16 v2, v20

    .line 360
    .line 361
    :goto_f
    if-gt v3, v8, :cond_16

    .line 362
    .line 363
    invoke-static {v7}, Lj$/util/concurrent/ConcurrentHashMap;->p(Lj$/util/concurrent/q;)Lj$/util/concurrent/k;

    .line 364
    .line 365
    .line 366
    move-result-object v3

    .line 367
    goto :goto_10

    .line 368
    :cond_16
    if-eqz v15, :cond_17

    .line 369
    .line 370
    new-instance v3, Lj$/util/concurrent/p;

    .line 371
    .line 372
    invoke-direct {v3, v7}, Lj$/util/concurrent/p;-><init>(Lj$/util/concurrent/q;)V

    .line 373
    .line 374
    .line 375
    goto :goto_10

    .line 376
    :cond_17
    move-object/from16 v3, v20

    .line 377
    .line 378
    :goto_10
    invoke-static {v11, v0, v2}, Lj$/util/concurrent/ConcurrentHashMap;->h([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)V

    .line 379
    .line 380
    .line 381
    invoke-static {v11, v4, v3}, Lj$/util/concurrent/ConcurrentHashMap;->h([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)V

    .line 382
    .line 383
    .line 384
    invoke-static {v6, v0, v13}, Lj$/util/concurrent/ConcurrentHashMap;->h([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)V

    .line 385
    .line 386
    .line 387
    :goto_11
    move/from16 v15, v18

    .line 388
    .line 389
    goto :goto_12

    .line 390
    :cond_18
    move/from16 v21, v7

    .line 391
    .line 392
    move/from16 v19, v9

    .line 393
    .line 394
    :cond_19
    move/from16 v28, v10

    .line 395
    .line 396
    :goto_12
    monitor-exit v5

    .line 397
    goto :goto_15

    .line 398
    :goto_13
    monitor-exit v5
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 399
    throw v0

    .line 400
    :catchall_1
    move-exception v0

    .line 401
    goto :goto_13

    .line 402
    :cond_1a
    move/from16 v21, v7

    .line 403
    .line 404
    move/from16 v18, v8

    .line 405
    .line 406
    move/from16 v19, v9

    .line 407
    .line 408
    move/from16 v28, v10

    .line 409
    .line 410
    if-eqz v16, :cond_1b

    .line 411
    .line 412
    iput-object v2, v1, Lj$/util/concurrent/ConcurrentHashMap;->b:[Lj$/util/concurrent/k;

    .line 413
    .line 414
    iput-object v11, v1, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;

    .line 415
    .line 416
    shl-int/lit8 v7, v21, 0x1

    .line 417
    .line 418
    ushr-int/lit8 v0, v21, 0x1

    .line 419
    .line 420
    sub-int/2addr v7, v0

    .line 421
    iput v7, v1, Lj$/util/concurrent/ConcurrentHashMap;->sizeCtl:I

    .line 422
    .line 423
    goto :goto_14

    .line 424
    :cond_1b
    sget-object v2, Lj$/util/concurrent/ConcurrentHashMap;->h:Lj$/sun/misc/a;

    .line 425
    .line 426
    sget-wide v3, Lj$/util/concurrent/ConcurrentHashMap;->i:J

    .line 427
    .line 428
    move-wide v7, v3

    .line 429
    iget v4, v1, Lj$/util/concurrent/ConcurrentHashMap;->sizeCtl:I

    .line 430
    .line 431
    add-int/lit8 v5, v4, -0x1

    .line 432
    .line 433
    iget-object v2, v2, Lj$/sun/misc/a;->a:Lsun/misc/Unsafe;

    .line 434
    .line 435
    move v14, v0

    .line 436
    move-object v0, v2

    .line 437
    move-wide v2, v7

    .line 438
    invoke-virtual/range {v0 .. v5}, Lsun/misc/Unsafe;->compareAndSwapInt(Ljava/lang/Object;JII)Z

    .line 439
    .line 440
    .line 441
    move-result v0

    .line 442
    if-eqz v0, :cond_1d

    .line 443
    .line 444
    add-int/lit8 v4, v4, -0x2

    .line 445
    .line 446
    invoke-static/range {v21 .. v21}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 447
    .line 448
    .line 449
    move-result v0

    .line 450
    const v1, 0x8000

    .line 451
    .line 452
    .line 453
    or-int/2addr v0, v1

    .line 454
    shl-int/lit8 v0, v0, 0x10

    .line 455
    .line 456
    if-eq v4, v0, :cond_1c

    .line 457
    .line 458
    :goto_14
    return-void

    .line 459
    :cond_1c
    move/from16 v15, v18

    .line 460
    .line 461
    move/from16 v16, v15

    .line 462
    .line 463
    move/from16 v0, v21

    .line 464
    .line 465
    goto :goto_15

    .line 466
    :cond_1d
    move v0, v14

    .line 467
    :goto_15
    move v2, v15

    .line 468
    :goto_16
    move v15, v2

    .line 469
    move/from16 v2, v17

    .line 470
    .line 471
    :goto_17
    move-object/from16 v1, p0

    .line 472
    .line 473
    move/from16 v8, v18

    .line 474
    .line 475
    move/from16 v9, v19

    .line 476
    .line 477
    move/from16 v7, v21

    .line 478
    .line 479
    move/from16 v10, v28

    .line 480
    .line 481
    goto/16 :goto_3
.end method

.method public final merge(Ljava/lang/Object;Ljava/lang/Object;Ljava/util/function/BiFunction;)Ljava/lang/Object;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    move-object/from16 v3, p3

    .line 8
    .line 9
    const/4 v4, 0x0

    .line 10
    if-eqz v1, :cond_14

    .line 11
    .line 12
    if-eqz v2, :cond_14

    .line 13
    .line 14
    if-eqz v3, :cond_14

    .line 15
    .line 16
    invoke-virtual {v1}, Ljava/lang/Object;->hashCode()I

    .line 17
    .line 18
    .line 19
    move-result v5

    .line 20
    invoke-static {v5}, Lj$/util/concurrent/ConcurrentHashMap;->i(I)I

    .line 21
    .line 22
    .line 23
    move-result v5

    .line 24
    iget-object v6, v0, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;

    .line 25
    .line 26
    const/4 v7, 0x0

    .line 27
    move-object v9, v4

    .line 28
    move v8, v7

    .line 29
    :goto_0
    if-eqz v6, :cond_12

    .line 30
    .line 31
    array-length v10, v6

    .line 32
    if-eqz v10, :cond_12

    .line 33
    .line 34
    add-int/lit8 v10, v10, -0x1

    .line 35
    .line 36
    and-int/2addr v10, v5

    .line 37
    invoke-static {v6, v10}, Lj$/util/concurrent/ConcurrentHashMap;->k([Lj$/util/concurrent/k;I)Lj$/util/concurrent/k;

    .line 38
    .line 39
    .line 40
    move-result-object v11

    .line 41
    const/4 v12, 0x1

    .line 42
    if-nez v11, :cond_0

    .line 43
    .line 44
    new-instance v11, Lj$/util/concurrent/k;

    .line 45
    .line 46
    invoke-direct {v11, v5, v1, v2}, Lj$/util/concurrent/k;-><init>(ILjava/lang/Object;Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    invoke-static {v6, v10, v11}, Lj$/util/concurrent/ConcurrentHashMap;->b([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)Z

    .line 50
    .line 51
    .line 52
    move-result v10

    .line 53
    if-eqz v10, :cond_13

    .line 54
    .line 55
    goto/16 :goto_7

    .line 56
    .line 57
    :cond_0
    iget v13, v11, Lj$/util/concurrent/k;->a:I

    .line 58
    .line 59
    const/4 v14, -0x1

    .line 60
    if-ne v13, v14, :cond_1

    .line 61
    .line 62
    invoke-virtual {v0, v6, v11}, Lj$/util/concurrent/ConcurrentHashMap;->d([Lj$/util/concurrent/k;Lj$/util/concurrent/k;)[Lj$/util/concurrent/k;

    .line 63
    .line 64
    .line 65
    move-result-object v6

    .line 66
    goto/16 :goto_9

    .line 67
    .line 68
    :cond_1
    monitor-enter v11

    .line 69
    :try_start_0
    invoke-static {v6, v10}, Lj$/util/concurrent/ConcurrentHashMap;->k([Lj$/util/concurrent/k;I)Lj$/util/concurrent/k;

    .line 70
    .line 71
    .line 72
    move-result-object v15

    .line 73
    if-ne v15, v11, :cond_f

    .line 74
    .line 75
    if-ltz v13, :cond_7

    .line 76
    .line 77
    move-object v13, v4

    .line 78
    move-object v9, v11

    .line 79
    move v7, v12

    .line 80
    :goto_1
    iget v15, v9, Lj$/util/concurrent/k;->a:I

    .line 81
    .line 82
    if-ne v15, v5, :cond_5

    .line 83
    .line 84
    iget-object v15, v9, Lj$/util/concurrent/k;->b:Ljava/lang/Object;

    .line 85
    .line 86
    if-eq v15, v1, :cond_2

    .line 87
    .line 88
    if-eqz v15, :cond_5

    .line 89
    .line 90
    invoke-virtual {v1, v15}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 91
    .line 92
    .line 93
    move-result v15

    .line 94
    if-eqz v15, :cond_5

    .line 95
    .line 96
    :cond_2
    iget-object v12, v9, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 97
    .line 98
    invoke-interface {v3, v12, v2}, Ljava/util/function/BiFunction;->apply(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object v12

    .line 102
    if-eqz v12, :cond_3

    .line 103
    .line 104
    iput-object v12, v9, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 105
    .line 106
    move-object v9, v12

    .line 107
    goto/16 :goto_6

    .line 108
    .line 109
    :cond_3
    iget-object v8, v9, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 110
    .line 111
    if-eqz v13, :cond_4

    .line 112
    .line 113
    iput-object v8, v13, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 114
    .line 115
    goto :goto_2

    .line 116
    :cond_4
    invoke-static {v6, v10, v8}, Lj$/util/concurrent/ConcurrentHashMap;->h([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)V

    .line 117
    .line 118
    .line 119
    :goto_2
    move-object v9, v12

    .line 120
    move v8, v14

    .line 121
    goto/16 :goto_6

    .line 122
    .line 123
    :cond_5
    iget-object v13, v9, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 124
    .line 125
    if-nez v13, :cond_6

    .line 126
    .line 127
    new-instance v8, Lj$/util/concurrent/k;

    .line 128
    .line 129
    invoke-direct {v8, v5, v1, v2}, Lj$/util/concurrent/k;-><init>(ILjava/lang/Object;Ljava/lang/Object;)V

    .line 130
    .line 131
    .line 132
    iput-object v8, v9, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 133
    .line 134
    move-object v9, v2

    .line 135
    move v8, v12

    .line 136
    goto :goto_6

    .line 137
    :cond_6
    add-int/lit8 v7, v7, 0x1

    .line 138
    .line 139
    move-object/from16 v16, v13

    .line 140
    .line 141
    move-object v13, v9

    .line 142
    move-object/from16 v9, v16

    .line 143
    .line 144
    goto :goto_1

    .line 145
    :cond_7
    instance-of v13, v11, Lj$/util/concurrent/p;

    .line 146
    .line 147
    if-eqz v13, :cond_e

    .line 148
    .line 149
    move-object v7, v11

    .line 150
    check-cast v7, Lj$/util/concurrent/p;

    .line 151
    .line 152
    iget-object v9, v7, Lj$/util/concurrent/p;->e:Lj$/util/concurrent/q;

    .line 153
    .line 154
    if-nez v9, :cond_8

    .line 155
    .line 156
    move-object v9, v4

    .line 157
    goto :goto_3

    .line 158
    :cond_8
    invoke-virtual {v9, v5, v1, v4}, Lj$/util/concurrent/q;->b(ILjava/lang/Object;Ljava/lang/Class;)Lj$/util/concurrent/q;

    .line 159
    .line 160
    .line 161
    move-result-object v9

    .line 162
    :goto_3
    if-nez v9, :cond_9

    .line 163
    .line 164
    move-object v13, v2

    .line 165
    goto :goto_4

    .line 166
    :cond_9
    iget-object v13, v9, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 167
    .line 168
    invoke-interface {v3, v13, v2}, Ljava/util/function/BiFunction;->apply(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    move-result-object v13

    .line 172
    :goto_4
    if-eqz v13, :cond_b

    .line 173
    .line 174
    if-eqz v9, :cond_a

    .line 175
    .line 176
    iput-object v13, v9, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 177
    .line 178
    goto :goto_5

    .line 179
    :cond_a
    invoke-virtual {v7, v5, v1, v13}, Lj$/util/concurrent/p;->e(ILjava/lang/Object;Ljava/lang/Object;)Lj$/util/concurrent/q;

    .line 180
    .line 181
    .line 182
    move v8, v12

    .line 183
    goto :goto_5

    .line 184
    :cond_b
    if-eqz v9, :cond_d

    .line 185
    .line 186
    invoke-virtual {v7, v9}, Lj$/util/concurrent/p;->f(Lj$/util/concurrent/q;)Z

    .line 187
    .line 188
    .line 189
    move-result v8

    .line 190
    if-eqz v8, :cond_c

    .line 191
    .line 192
    iget-object v7, v7, Lj$/util/concurrent/p;->f:Lj$/util/concurrent/q;

    .line 193
    .line 194
    invoke-static {v7}, Lj$/util/concurrent/ConcurrentHashMap;->p(Lj$/util/concurrent/q;)Lj$/util/concurrent/k;

    .line 195
    .line 196
    .line 197
    move-result-object v7

    .line 198
    invoke-static {v6, v10, v7}, Lj$/util/concurrent/ConcurrentHashMap;->h([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)V

    .line 199
    .line 200
    .line 201
    :cond_c
    move v8, v14

    .line 202
    :cond_d
    :goto_5
    const/4 v7, 0x2

    .line 203
    move-object v9, v13

    .line 204
    goto :goto_6

    .line 205
    :cond_e
    instance-of v12, v11, Lj$/util/concurrent/l;

    .line 206
    .line 207
    if-eqz v12, :cond_f

    .line 208
    .line 209
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 210
    .line 211
    const-string v1, "Recursive update"

    .line 212
    .line 213
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 214
    .line 215
    .line 216
    throw v0

    .line 217
    :cond_f
    :goto_6
    monitor-exit v11
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 218
    if-eqz v7, :cond_13

    .line 219
    .line 220
    const/16 v1, 0x8

    .line 221
    .line 222
    if-lt v7, v1, :cond_10

    .line 223
    .line 224
    invoke-virtual {v0, v6, v10}, Lj$/util/concurrent/ConcurrentHashMap;->n([Lj$/util/concurrent/k;I)V

    .line 225
    .line 226
    .line 227
    :cond_10
    move v12, v8

    .line 228
    move-object v2, v9

    .line 229
    :goto_7
    if-eqz v12, :cond_11

    .line 230
    .line 231
    int-to-long v3, v12

    .line 232
    invoke-virtual {v0, v3, v4, v7}, Lj$/util/concurrent/ConcurrentHashMap;->a(JI)V

    .line 233
    .line 234
    .line 235
    :cond_11
    return-object v2

    .line 236
    :goto_8
    :try_start_1
    monitor-exit v11
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 237
    throw v0

    .line 238
    :catchall_0
    move-exception v0

    .line 239
    goto :goto_8

    .line 240
    :cond_12
    invoke-virtual {v0}, Lj$/util/concurrent/ConcurrentHashMap;->e()[Lj$/util/concurrent/k;

    .line 241
    .line 242
    .line 243
    move-result-object v6

    .line 244
    :cond_13
    :goto_9
    goto/16 :goto_0

    .line 245
    .line 246
    :cond_14
    throw v4
.end method

.method public final n([Lj$/util/concurrent/k;I)V
    .locals 9

    .line 1
    array-length v0, p1

    .line 2
    const/16 v1, 0x40

    .line 3
    .line 4
    if-ge v0, v1, :cond_0

    .line 5
    .line 6
    shl-int/lit8 v0, v0, 0x1

    .line 7
    .line 8
    invoke-virtual {p0, v0}, Lj$/util/concurrent/ConcurrentHashMap;->o(I)V

    .line 9
    .line 10
    .line 11
    goto :goto_3

    .line 12
    :cond_0
    invoke-static {p1, p2}, Lj$/util/concurrent/ConcurrentHashMap;->k([Lj$/util/concurrent/k;I)Lj$/util/concurrent/k;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    if-eqz p0, :cond_4

    .line 17
    .line 18
    iget v0, p0, Lj$/util/concurrent/k;->a:I

    .line 19
    .line 20
    if-ltz v0, :cond_4

    .line 21
    .line 22
    monitor-enter p0

    .line 23
    :try_start_0
    invoke-static {p1, p2}, Lj$/util/concurrent/ConcurrentHashMap;->k([Lj$/util/concurrent/k;I)Lj$/util/concurrent/k;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    if-ne v0, p0, :cond_3

    .line 28
    .line 29
    const/4 v0, 0x0

    .line 30
    move-object v2, p0

    .line 31
    move-object v1, v0

    .line 32
    :goto_0
    if-eqz v2, :cond_2

    .line 33
    .line 34
    new-instance v3, Lj$/util/concurrent/q;

    .line 35
    .line 36
    iget v4, v2, Lj$/util/concurrent/k;->a:I

    .line 37
    .line 38
    iget-object v5, v2, Lj$/util/concurrent/k;->b:Ljava/lang/Object;

    .line 39
    .line 40
    iget-object v6, v2, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 41
    .line 42
    const/4 v7, 0x0

    .line 43
    const/4 v8, 0x0

    .line 44
    invoke-direct/range {v3 .. v8}, Lj$/util/concurrent/q;-><init>(ILjava/lang/Object;Ljava/lang/Object;Lj$/util/concurrent/k;Lj$/util/concurrent/q;)V

    .line 45
    .line 46
    .line 47
    iput-object v1, v3, Lj$/util/concurrent/q;->h:Lj$/util/concurrent/q;

    .line 48
    .line 49
    if-nez v1, :cond_1

    .line 50
    .line 51
    move-object v0, v3

    .line 52
    goto :goto_1

    .line 53
    :cond_1
    iput-object v3, v1, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 54
    .line 55
    :goto_1
    iget-object v2, v2, Lj$/util/concurrent/k;->d:Lj$/util/concurrent/k;

    .line 56
    .line 57
    move-object v1, v3

    .line 58
    goto :goto_0

    .line 59
    :cond_2
    new-instance v1, Lj$/util/concurrent/p;

    .line 60
    .line 61
    invoke-direct {v1, v0}, Lj$/util/concurrent/p;-><init>(Lj$/util/concurrent/q;)V

    .line 62
    .line 63
    .line 64
    invoke-static {p1, p2, v1}, Lj$/util/concurrent/ConcurrentHashMap;->h([Lj$/util/concurrent/k;ILj$/util/concurrent/k;)V

    .line 65
    .line 66
    .line 67
    :cond_3
    monitor-exit p0

    .line 68
    goto :goto_3

    .line 69
    :goto_2
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 70
    throw p1

    .line 71
    :catchall_0
    move-exception v0

    .line 72
    move-object p1, v0

    .line 73
    goto :goto_2

    .line 74
    :cond_4
    :goto_3
    return-void
.end method

.method public final o(I)V
    .locals 8

    .line 1
    const/high16 v0, 0x20000000

    .line 2
    .line 3
    const/high16 v1, 0x40000000    # 2.0f

    .line 4
    .line 5
    if-lt p1, v0, :cond_0

    .line 6
    .line 7
    move p1, v1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    ushr-int/lit8 v0, p1, 0x1

    .line 10
    .line 11
    add-int/2addr p1, v0

    .line 12
    add-int/lit8 p1, p1, 0x1

    .line 13
    .line 14
    invoke-static {p1}, Lj$/util/concurrent/ConcurrentHashMap;->l(I)I

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    :goto_0
    iget v6, p0, Lj$/util/concurrent/ConcurrentHashMap;->sizeCtl:I

    .line 19
    .line 20
    if-ltz v6, :cond_6

    .line 21
    .line 22
    iget-object v0, p0, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;

    .line 23
    .line 24
    if-eqz v0, :cond_2

    .line 25
    .line 26
    array-length v2, v0

    .line 27
    if-eqz v2, :cond_2

    .line 28
    .line 29
    if-le p1, v6, :cond_6

    .line 30
    .line 31
    if-ge v2, v1, :cond_6

    .line 32
    .line 33
    iget-object v3, p0, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;

    .line 34
    .line 35
    if-ne v0, v3, :cond_1

    .line 36
    .line 37
    invoke-static {v2}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 38
    .line 39
    .line 40
    move-result v2

    .line 41
    const v3, 0x8000

    .line 42
    .line 43
    .line 44
    or-int/2addr v2, v3

    .line 45
    sget-object v3, Lj$/util/concurrent/ConcurrentHashMap;->h:Lj$/sun/misc/a;

    .line 46
    .line 47
    sget-wide v4, Lj$/util/concurrent/ConcurrentHashMap;->i:J

    .line 48
    .line 49
    shl-int/lit8 v2, v2, 0x10

    .line 50
    .line 51
    add-int/lit8 v7, v2, 0x2

    .line 52
    .line 53
    iget-object v2, v3, Lj$/sun/misc/a;->a:Lsun/misc/Unsafe;

    .line 54
    .line 55
    move-object v3, p0

    .line 56
    invoke-virtual/range {v2 .. v7}, Lsun/misc/Unsafe;->compareAndSwapInt(Ljava/lang/Object;JII)Z

    .line 57
    .line 58
    .line 59
    move-result p0

    .line 60
    if-eqz p0, :cond_5

    .line 61
    .line 62
    const/4 p0, 0x0

    .line 63
    invoke-virtual {v3, v0, p0}, Lj$/util/concurrent/ConcurrentHashMap;->m([Lj$/util/concurrent/k;[Lj$/util/concurrent/k;)V

    .line 64
    .line 65
    .line 66
    goto :goto_2

    .line 67
    :cond_1
    move-object v3, p0

    .line 68
    goto :goto_2

    .line 69
    :cond_2
    move-object v3, p0

    .line 70
    if-le v6, p1, :cond_3

    .line 71
    .line 72
    move p0, v6

    .line 73
    goto :goto_1

    .line 74
    :cond_3
    move p0, p1

    .line 75
    :goto_1
    sget-object v2, Lj$/util/concurrent/ConcurrentHashMap;->h:Lj$/sun/misc/a;

    .line 76
    .line 77
    sget-wide v4, Lj$/util/concurrent/ConcurrentHashMap;->i:J

    .line 78
    .line 79
    const/4 v7, -0x1

    .line 80
    iget-object v2, v2, Lj$/sun/misc/a;->a:Lsun/misc/Unsafe;

    .line 81
    .line 82
    invoke-virtual/range {v2 .. v7}, Lsun/misc/Unsafe;->compareAndSwapInt(Ljava/lang/Object;JII)Z

    .line 83
    .line 84
    .line 85
    move-result v2

    .line 86
    if-eqz v2, :cond_5

    .line 87
    .line 88
    :try_start_0
    iget-object v2, v3, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;

    .line 89
    .line 90
    if-ne v2, v0, :cond_4

    .line 91
    .line 92
    new-array v0, p0, [Lj$/util/concurrent/k;

    .line 93
    .line 94
    iput-object v0, v3, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 95
    .line 96
    ushr-int/lit8 v0, p0, 0x2

    .line 97
    .line 98
    sub-int v6, p0, v0

    .line 99
    .line 100
    :cond_4
    iput v6, v3, Lj$/util/concurrent/ConcurrentHashMap;->sizeCtl:I

    .line 101
    .line 102
    goto :goto_2

    .line 103
    :catchall_0
    move-exception v0

    .line 104
    move-object p0, v0

    .line 105
    iput v6, v3, Lj$/util/concurrent/ConcurrentHashMap;->sizeCtl:I

    .line 106
    .line 107
    throw p0

    .line 108
    :cond_5
    :goto_2
    move-object p0, v3

    .line 109
    goto :goto_0

    .line 110
    :cond_6
    return-void
.end method

.method public put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(TK;TV;)TV;"
        }
    .end annotation

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, p1, p2, v0}, Lj$/util/concurrent/ConcurrentHashMap;->f(Ljava/lang/Object;Ljava/lang/Object;Z)Ljava/lang/Object;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    return-object p0
.end method

.method public putAll(Ljava/util/Map;)V
    .locals 3
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/Map<",
            "+TK;+TV;>;)V"
        }
    .end annotation

    .line 1
    invoke-interface {p1}, Ljava/util/Map;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0, v0}, Lj$/util/concurrent/ConcurrentHashMap;->o(I)V

    .line 6
    .line 7
    .line 8
    invoke-interface {p1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-eqz v0, :cond_0

    .line 21
    .line 22
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast v0, Ljava/util/Map$Entry;

    .line 27
    .line 28
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    const/4 v2, 0x0

    .line 37
    invoke-virtual {p0, v1, v0, v2}, Lj$/util/concurrent/ConcurrentHashMap;->f(Ljava/lang/Object;Ljava/lang/Object;Z)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_0
    return-void
.end method

.method public putIfAbsent(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(TK;TV;)TV;"
        }
    .end annotation

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-virtual {p0, p1, p2, v0}, Lj$/util/concurrent/ConcurrentHashMap;->f(Ljava/lang/Object;Ljava/lang/Object;Z)Ljava/lang/Object;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    return-object p0
.end method

.method public remove(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/lang/Object;",
            ")TV;"
        }
    .end annotation

    const/4 v0, 0x0

    .line 17
    invoke-virtual {p0, p1, v0, v0}, Lj$/util/concurrent/ConcurrentHashMap;->g(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p0

    return-object p0
.end method

.method public remove(Ljava/lang/Object;Ljava/lang/Object;)Z
    .locals 1

    .line 1
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 2
    .line 3
    .line 4
    if-eqz p2, :cond_0

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    invoke-virtual {p0, p1, v0, p2}, Lj$/util/concurrent/ConcurrentHashMap;->g(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x0

    .line 16
    :goto_0
    return p0
.end method

.method public final replace(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    const/4 v0, 0x0

    if-eqz p1, :cond_0

    if-eqz p2, :cond_0

    .line 19
    invoke-virtual {p0, p1, p2, v0}, Lj$/util/concurrent/ConcurrentHashMap;->g(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p0

    return-object p0

    .line 20
    :cond_0
    throw v0
.end method

.method public final replace(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z
    .locals 0

    .line 1
    if-eqz p1, :cond_1

    .line 2
    .line 3
    if-eqz p2, :cond_1

    .line 4
    .line 5
    if-eqz p3, :cond_1

    .line 6
    .line 7
    invoke-virtual {p0, p1, p3, p2}, Lj$/util/concurrent/ConcurrentHashMap;->g(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x0

    .line 16
    :goto_0
    return p0

    .line 17
    :cond_1
    const/4 p0, 0x0

    .line 18
    throw p0
.end method

.method public final replaceAll(Ljava/util/function/BiFunction;)V
    .locals 4

    .line 1
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;

    .line 5
    .line 6
    if-eqz v0, :cond_1

    .line 7
    .line 8
    new-instance v1, Lj$/util/concurrent/o;

    .line 9
    .line 10
    array-length v2, v0

    .line 11
    const/4 v3, 0x0

    .line 12
    invoke-direct {v1, v0, v2, v3, v2}, Lj$/util/concurrent/o;-><init>([Lj$/util/concurrent/k;III)V

    .line 13
    .line 14
    .line 15
    :goto_0
    invoke-virtual {v1}, Lj$/util/concurrent/o;->a()Lj$/util/concurrent/k;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    iget-object v2, v0, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 22
    .line 23
    iget-object v0, v0, Lj$/util/concurrent/k;->b:Ljava/lang/Object;

    .line 24
    .line 25
    :goto_1
    invoke-interface {p1, v0, v2}, Ljava/util/function/BiFunction;->apply(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    invoke-virtual {v3}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 30
    .line 31
    .line 32
    invoke-virtual {p0, v0, v3, v2}, Lj$/util/concurrent/ConcurrentHashMap;->g(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    if-nez v2, :cond_0

    .line 37
    .line 38
    invoke-virtual {p0, v0}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    if-eqz v2, :cond_0

    .line 43
    .line 44
    goto :goto_1

    .line 45
    :cond_0
    goto :goto_0

    .line 46
    :cond_1
    return-void
.end method

.method public size()I
    .locals 4

    .line 1
    invoke-virtual {p0}, Lj$/util/concurrent/ConcurrentHashMap;->j()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    const-wide/16 v2, 0x0

    .line 6
    .line 7
    cmp-long p0, v0, v2

    .line 8
    .line 9
    if-gez p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const-wide/32 v2, 0x7fffffff

    .line 14
    .line 15
    .line 16
    cmp-long p0, v0, v2

    .line 17
    .line 18
    if-lez p0, :cond_1

    .line 19
    .line 20
    const p0, 0x7fffffff

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_1
    long-to-int p0, v0

    .line 25
    :goto_0
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 5

    .line 1
    iget-object v0, p0, Lj$/util/concurrent/ConcurrentHashMap;->a:[Lj$/util/concurrent/k;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    move v2, v1

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    array-length v2, v0

    .line 9
    :goto_0
    new-instance v3, Lj$/util/concurrent/o;

    .line 10
    .line 11
    invoke-direct {v3, v0, v2, v1, v2}, Lj$/util/concurrent/o;-><init>([Lj$/util/concurrent/k;III)V

    .line 12
    .line 13
    .line 14
    new-instance v0, Ljava/lang/StringBuilder;

    .line 15
    .line 16
    const-string v1, "{"

    .line 17
    .line 18
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {v3}, Lj$/util/concurrent/o;->a()Lj$/util/concurrent/k;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    if-eqz v1, :cond_3

    .line 26
    .line 27
    :goto_1
    iget-object v2, v1, Lj$/util/concurrent/k;->b:Ljava/lang/Object;

    .line 28
    .line 29
    iget-object v1, v1, Lj$/util/concurrent/k;->c:Ljava/lang/Object;

    .line 30
    .line 31
    const-string v4, "(this Map)"

    .line 32
    .line 33
    if-ne v2, p0, :cond_1

    .line 34
    .line 35
    move-object v2, v4

    .line 36
    :cond_1
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 37
    .line 38
    .line 39
    const/16 v2, 0x3d

    .line 40
    .line 41
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 42
    .line 43
    .line 44
    if-ne v1, p0, :cond_2

    .line 45
    .line 46
    move-object v1, v4

    .line 47
    :cond_2
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 48
    .line 49
    .line 50
    invoke-virtual {v3}, Lj$/util/concurrent/o;->a()Lj$/util/concurrent/k;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    if-eqz v1, :cond_3

    .line 55
    .line 56
    const-string v2, ", "

    .line 57
    .line 58
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 59
    .line 60
    .line 61
    goto :goto_1

    .line 62
    :cond_3
    const/16 p0, 0x7d

    .line 63
    .line 64
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 65
    .line 66
    .line 67
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    return-object p0
.end method

.method public values()Ljava/util/Collection;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Ljava/util/Collection<",
            "TV;>;"
        }
    .end annotation

    .line 1
    iget-object v0, p0, Lj$/util/concurrent/ConcurrentHashMap;->e:Lj$/util/concurrent/r;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lj$/util/concurrent/r;

    .line 6
    .line 7
    invoke-direct {v0, p0}, Lj$/util/concurrent/b;-><init>(Lj$/util/concurrent/ConcurrentHashMap;)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lj$/util/concurrent/ConcurrentHashMap;->e:Lj$/util/concurrent/r;

    .line 11
    .line 12
    :cond_0
    return-object v0
.end method
