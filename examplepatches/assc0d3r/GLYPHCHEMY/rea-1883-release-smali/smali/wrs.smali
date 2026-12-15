.class public final enum Lwrs;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lwrm;


# static fields
.field public static final enum a:Lwrs;

.field public static final enum b:Lwrs;

.field public static final enum c:Lwrs;

.field public static final enum d:Lwrs;

.field private static final synthetic e:[Lwrs;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lwrs;

    .line 2
    .line 3
    const-string v1, "ALWAYS_TRUE"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lwrs;->a:Lwrs;

    .line 10
    .line 11
    const/4 v1, 0x4

    .line 12
    new-array v1, v1, [Lwrs;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Lwrs;

    .line 17
    .line 18
    const-string v2, "ALWAYS_FALSE"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lwrs;->b:Lwrs;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    new-instance v0, Lwrs;

    .line 29
    .line 30
    const-string v2, "IS_NULL"

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Lwrs;->c:Lwrs;

    .line 37
    .line 38
    aput-object v0, v1, v3

    .line 39
    .line 40
    new-instance v0, Lwrs;

    .line 41
    .line 42
    const-string v2, "NOT_NULL"

    .line 43
    .line 44
    const/4 v3, 0x3

    .line 45
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 46
    .line 47
    .line 48
    sput-object v0, Lwrs;->d:Lwrs;

    .line 49
    .line 50
    aput-object v0, v1, v3

    .line 51
    .line 52
    sput-object v1, Lwrs;->e:[Lwrs;

    .line 53
    .line 54
    return-void
.end method

.method public static values()[Lwrs;
    .locals 1

    .line 1
    sget-object v0, Lwrs;->e:[Lwrs;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lwrs;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lwrs;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    invoke-virtual {p0}, Ljava/lang/Enum;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/4 v0, 0x1

    .line 6
    if-eqz p0, :cond_3

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    if-eq p0, v0, :cond_2

    .line 10
    .line 11
    const/4 v2, 0x2

    .line 12
    if-eq p0, v2, :cond_1

    .line 13
    .line 14
    const/4 v2, 0x3

    .line 15
    if-ne p0, v2, :cond_0

    .line 16
    .line 17
    if-eqz p1, :cond_2

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const/4 p0, 0x0

    .line 21
    throw p0

    .line 22
    :cond_1
    if-eqz p1, :cond_3

    .line 23
    .line 24
    :cond_2
    move v0, v1

    .line 25
    :cond_3
    :goto_0
    return v0
.end method

.method public final synthetic toString()Ljava/lang/String;
    .locals 2

    .line 1
    invoke-virtual {p0}, Ljava/lang/Enum;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    if-eq v0, v1, :cond_2

    .line 9
    .line 10
    const/4 v1, 0x2

    .line 11
    if-eq v0, v1, :cond_1

    .line 12
    .line 13
    const/4 v1, 0x3

    .line 14
    if-eq v0, v1, :cond_0

    .line 15
    .line 16
    invoke-super {p0}, Ljava/lang/Enum;->toString()Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const-string p0, "Predicates.notNull()"

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_1
    const-string p0, "Predicates.isNull()"

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_2
    const-string p0, "Predicates.alwaysFalse()"

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_3
    const-string p0, "Predicates.alwaysTrue()"

    .line 31
    .line 32
    :goto_0
    return-object p0
.end method
