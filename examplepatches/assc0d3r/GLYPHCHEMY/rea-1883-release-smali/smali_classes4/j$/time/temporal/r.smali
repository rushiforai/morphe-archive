.class public final Lj$/time/temporal/r;
.super Ljava/lang/Object;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Ljava/io/Serializable;


# static fields
.field public static final g:Lj$/util/concurrent/ConcurrentHashMap;

.field public static final h:Lj$/time/temporal/g;

.field private static final serialVersionUID:J = -0x1056d36d74f0f639L


# instance fields
.field public final a:Lj$/time/DayOfWeek;

.field public final b:I

.field public final transient c:Lj$/time/temporal/q;

.field public final transient d:Lj$/time/temporal/q;

.field public final transient e:Lj$/time/temporal/q;

.field public final transient f:Lj$/time/temporal/q;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lj$/util/concurrent/ConcurrentHashMap;

    .line 2
    .line 3
    const/high16 v1, 0x3f400000    # 0.75f

    .line 4
    .line 5
    const/4 v2, 0x2

    .line 6
    const/4 v3, 0x4

    .line 7
    invoke-direct {v0, v3, v1, v2}, Lj$/util/concurrent/ConcurrentHashMap;-><init>(IFI)V

    .line 8
    .line 9
    .line 10
    sput-object v0, Lj$/time/temporal/r;->g:Lj$/util/concurrent/ConcurrentHashMap;

    .line 11
    .line 12
    new-instance v0, Lj$/time/temporal/r;

    .line 13
    .line 14
    sget-object v1, Lj$/time/DayOfWeek;->MONDAY:Lj$/time/DayOfWeek;

    .line 15
    .line 16
    invoke-direct {v0, v1, v3}, Lj$/time/temporal/r;-><init>(Lj$/time/DayOfWeek;I)V

    .line 17
    .line 18
    .line 19
    sget-object v0, Lj$/time/DayOfWeek;->SUNDAY:Lj$/time/DayOfWeek;

    .line 20
    .line 21
    const/4 v1, 0x1

    .line 22
    invoke-static {v0, v1}, Lj$/time/temporal/r;->a(Lj$/time/DayOfWeek;I)Lj$/time/temporal/r;

    .line 23
    .line 24
    .line 25
    sget-object v0, Lj$/time/temporal/h;->d:Lj$/time/temporal/g;

    .line 26
    .line 27
    sput-object v0, Lj$/time/temporal/r;->h:Lj$/time/temporal/g;

    .line 28
    .line 29
    return-void
.end method

.method public constructor <init>(Lj$/time/DayOfWeek;I)V
    .locals 10

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lj$/time/temporal/q;

    .line 5
    .line 6
    sget-object v3, Lj$/time/temporal/ChronoUnit;->DAYS:Lj$/time/temporal/ChronoUnit;

    .line 7
    .line 8
    sget-object v7, Lj$/time/temporal/ChronoUnit;->WEEKS:Lj$/time/temporal/ChronoUnit;

    .line 9
    .line 10
    sget-object v5, Lj$/time/temporal/q;->f:Lj$/time/temporal/p;

    .line 11
    .line 12
    const-string v1, "DayOfWeek"

    .line 13
    .line 14
    move-object v2, p0

    .line 15
    move-object v4, v7

    .line 16
    invoke-direct/range {v0 .. v5}, Lj$/time/temporal/q;-><init>(Ljava/lang/String;Lj$/time/temporal/r;Lj$/time/temporal/TemporalUnit;Lj$/time/temporal/TemporalUnit;Lj$/time/temporal/p;)V

    .line 17
    .line 18
    .line 19
    iput-object v0, v2, Lj$/time/temporal/r;->c:Lj$/time/temporal/q;

    .line 20
    .line 21
    new-instance v4, Lj$/time/temporal/q;

    .line 22
    .line 23
    sget-object v8, Lj$/time/temporal/ChronoUnit;->MONTHS:Lj$/time/temporal/ChronoUnit;

    .line 24
    .line 25
    sget-object v9, Lj$/time/temporal/q;->g:Lj$/time/temporal/p;

    .line 26
    .line 27
    const-string v5, "WeekOfMonth"

    .line 28
    .line 29
    move-object v6, v2

    .line 30
    invoke-direct/range {v4 .. v9}, Lj$/time/temporal/q;-><init>(Ljava/lang/String;Lj$/time/temporal/r;Lj$/time/temporal/TemporalUnit;Lj$/time/temporal/TemporalUnit;Lj$/time/temporal/p;)V

    .line 31
    .line 32
    .line 33
    iput-object v4, v2, Lj$/time/temporal/r;->d:Lj$/time/temporal/q;

    .line 34
    .line 35
    new-instance p0, Lj$/time/temporal/q;

    .line 36
    .line 37
    new-instance v4, Lj$/time/temporal/q;

    .line 38
    .line 39
    sget-object v3, Lj$/time/temporal/h;->d:Lj$/time/temporal/g;

    .line 40
    .line 41
    sget-object v9, Lj$/time/temporal/q;->i:Lj$/time/temporal/p;

    .line 42
    .line 43
    const-string v5, "WeekOfWeekBasedYear"

    .line 44
    .line 45
    move-object v8, v3

    .line 46
    invoke-direct/range {v4 .. v9}, Lj$/time/temporal/q;-><init>(Ljava/lang/String;Lj$/time/temporal/r;Lj$/time/temporal/TemporalUnit;Lj$/time/temporal/TemporalUnit;Lj$/time/temporal/p;)V

    .line 47
    .line 48
    .line 49
    iput-object v4, v2, Lj$/time/temporal/r;->e:Lj$/time/temporal/q;

    .line 50
    .line 51
    new-instance v0, Lj$/time/temporal/q;

    .line 52
    .line 53
    sget-object v4, Lj$/time/temporal/ChronoUnit;->FOREVER:Lj$/time/temporal/ChronoUnit;

    .line 54
    .line 55
    sget-object p0, Lj$/time/temporal/a;->YEAR:Lj$/time/temporal/a;

    .line 56
    .line 57
    iget-object v5, p0, Lj$/time/temporal/a;->b:Lj$/time/temporal/p;

    .line 58
    .line 59
    const-string v1, "WeekBasedYear"

    .line 60
    .line 61
    invoke-direct/range {v0 .. v5}, Lj$/time/temporal/q;-><init>(Ljava/lang/String;Lj$/time/temporal/r;Lj$/time/temporal/TemporalUnit;Lj$/time/temporal/TemporalUnit;Lj$/time/temporal/p;)V

    .line 62
    .line 63
    .line 64
    iput-object v0, v2, Lj$/time/temporal/r;->f:Lj$/time/temporal/q;

    .line 65
    .line 66
    const-string p0, "firstDayOfWeek"

    .line 67
    .line 68
    invoke-static {p1, p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    const/4 p0, 0x1

    .line 72
    if-lt p2, p0, :cond_0

    .line 73
    .line 74
    const/4 p0, 0x7

    .line 75
    if-gt p2, p0, :cond_0

    .line 76
    .line 77
    iput-object p1, v2, Lj$/time/temporal/r;->a:Lj$/time/DayOfWeek;

    .line 78
    .line 79
    iput p2, v2, Lj$/time/temporal/r;->b:I

    .line 80
    .line 81
    return-void

    .line 82
    :cond_0
    const-string p0, "Minimal number of days is invalid"

    .line 83
    .line 84
    invoke-static {p0}, Lj$/time/f;->b(Ljava/lang/String;)V

    .line 85
    .line 86
    .line 87
    const/4 p0, 0x0

    .line 88
    throw p0
.end method

.method public static a(Lj$/time/DayOfWeek;I)Lj$/time/temporal/r;
    .locals 3

    .line 1
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Ljava/lang/StringBuilder;

    .line 6
    .line 7
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 8
    .line 9
    .line 10
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 14
    .line 15
    .line 16
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    sget-object v1, Lj$/time/temporal/r;->g:Lj$/util/concurrent/ConcurrentHashMap;

    .line 21
    .line 22
    invoke-interface {v1, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    check-cast v2, Lj$/time/temporal/r;

    .line 27
    .line 28
    if-nez v2, :cond_0

    .line 29
    .line 30
    new-instance v2, Lj$/time/temporal/r;

    .line 31
    .line 32
    invoke-direct {v2, p0, p1}, Lj$/time/temporal/r;-><init>(Lj$/time/DayOfWeek;I)V

    .line 33
    .line 34
    .line 35
    invoke-interface {v1, v0, v2}, Ljava/util/concurrent/ConcurrentMap;->putIfAbsent(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    invoke-interface {v1, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    move-object v2, p0

    .line 43
    check-cast v2, Lj$/time/temporal/r;

    .line 44
    .line 45
    :cond_0
    return-object v2
.end method

.method private readObject(Ljava/io/ObjectInputStream;)V
    .locals 0

    .line 1
    invoke-virtual {p1}, Ljava/io/ObjectInputStream;->defaultReadObject()V

    .line 2
    .line 3
    .line 4
    iget-object p1, p0, Lj$/time/temporal/r;->a:Lj$/time/DayOfWeek;

    .line 5
    .line 6
    if-eqz p1, :cond_1

    .line 7
    .line 8
    const/4 p1, 0x1

    .line 9
    iget p0, p0, Lj$/time/temporal/r;->b:I

    .line 10
    .line 11
    if-lt p0, p1, :cond_0

    .line 12
    .line 13
    const/4 p1, 0x7

    .line 14
    if-gt p0, p1, :cond_0

    .line 15
    .line 16
    return-void

    .line 17
    :cond_0
    new-instance p0, Ljava/io/InvalidObjectException;

    .line 18
    .line 19
    const-string p1, "Minimal number of days is invalid"

    .line 20
    .line 21
    invoke-direct {p0, p1}, Ljava/io/InvalidObjectException;-><init>(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    throw p0

    .line 25
    :cond_1
    new-instance p0, Ljava/io/InvalidObjectException;

    .line 26
    .line 27
    const-string p1, "firstDayOfWeek is null"

    .line 28
    .line 29
    invoke-direct {p0, p1}, Ljava/io/InvalidObjectException;-><init>(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    throw p0
.end method

.method private readResolve()Ljava/lang/Object;
    .locals 3

    .line 1
    :try_start_0
    iget-object v0, p0, Lj$/time/temporal/r;->a:Lj$/time/DayOfWeek;

    .line 2
    .line 3
    iget p0, p0, Lj$/time/temporal/r;->b:I

    .line 4
    .line 5
    invoke-static {v0, p0}, Lj$/time/temporal/r;->a(Lj$/time/DayOfWeek;I)Lj$/time/temporal/r;

    .line 6
    .line 7
    .line 8
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 9
    return-object p0

    .line 10
    :catch_0
    move-exception p0

    .line 11
    new-instance v0, Ljava/io/InvalidObjectException;

    .line 12
    .line 13
    invoke-virtual {p0}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    new-instance v1, Ljava/lang/StringBuilder;

    .line 18
    .line 19
    const-string v2, "Invalid serialized WeekFields: "

    .line 20
    .line 21
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 25
    .line 26
    .line 27
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-direct {v0, p0}, Ljava/io/InvalidObjectException;-><init>(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    throw v0
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Lj$/time/temporal/r;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lj$/time/temporal/r;->hashCode()I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    invoke-virtual {p1}, Ljava/lang/Object;->hashCode()I

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    if-eq p0, p1, :cond_1

    .line 18
    .line 19
    :cond_0
    move v0, v2

    .line 20
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 1

    .line 1
    iget-object v0, p0, Lj$/time/temporal/r;->a:Lj$/time/DayOfWeek;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Enum;->ordinal()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    mul-int/lit8 v0, v0, 0x7

    .line 8
    .line 9
    iget p0, p0, Lj$/time/temporal/r;->b:I

    .line 10
    .line 11
    add-int/2addr v0, p0

    .line 12
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    iget-object v0, p0, Lj$/time/temporal/r;->a:Lj$/time/DayOfWeek;

    .line 2
    .line 3
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Ljava/lang/StringBuilder;

    .line 8
    .line 9
    const-string v2, "WeekFields["

    .line 10
    .line 11
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 15
    .line 16
    .line 17
    const-string v0, ","

    .line 18
    .line 19
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 20
    .line 21
    .line 22
    iget p0, p0, Lj$/time/temporal/r;->b:I

    .line 23
    .line 24
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 25
    .line 26
    .line 27
    const-string p0, "]"

    .line 28
    .line 29
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 30
    .line 31
    .line 32
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    return-object p0
.end method
