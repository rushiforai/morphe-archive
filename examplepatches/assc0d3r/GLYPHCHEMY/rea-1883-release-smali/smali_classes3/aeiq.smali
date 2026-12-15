.class public final enum Laeiq;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Laeiq;

.field public static final enum b:Laeiq;

.field public static final enum c:Laeiq;

.field public static final enum d:Laeiq;

.field private static final synthetic e:[Laeiq;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Laeiq;

    .line 2
    .line 3
    const-string v1, "BYTES_LIST"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Laeiq;->a:Laeiq;

    .line 10
    .line 11
    const/4 v1, 0x4

    .line 12
    new-array v1, v1, [Laeiq;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Laeiq;

    .line 17
    .line 18
    const-string v2, "FLOAT_LIST"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Laeiq;->b:Laeiq;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    new-instance v0, Laeiq;

    .line 29
    .line 30
    const-string v2, "INT64_LIST"

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Laeiq;->c:Laeiq;

    .line 37
    .line 38
    aput-object v0, v1, v3

    .line 39
    .line 40
    new-instance v0, Laeiq;

    .line 41
    .line 42
    const-string v2, "KIND_NOT_SET"

    .line 43
    .line 44
    const/4 v3, 0x3

    .line 45
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 46
    .line 47
    .line 48
    sput-object v0, Laeiq;->d:Laeiq;

    .line 49
    .line 50
    aput-object v0, v1, v3

    .line 51
    .line 52
    sput-object v1, Laeiq;->e:[Laeiq;

    .line 53
    .line 54
    return-void
.end method

.method public static a(I)Laeiq;
    .locals 1

    .line 1
    if-eqz p0, :cond_3

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eq p0, v0, :cond_2

    .line 5
    .line 6
    const/4 v0, 0x2

    .line 7
    if-eq p0, v0, :cond_1

    .line 8
    .line 9
    const/4 v0, 0x3

    .line 10
    if-eq p0, v0, :cond_0

    .line 11
    .line 12
    const/4 p0, 0x0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    sget-object p0, Laeiq;->c:Laeiq;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_1
    sget-object p0, Laeiq;->b:Laeiq;

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_2
    sget-object p0, Laeiq;->a:Laeiq;

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_3
    sget-object p0, Laeiq;->d:Laeiq;

    .line 24
    .line 25
    :goto_0
    return-object p0
.end method

.method public static values()[Laeiq;
    .locals 1

    .line 1
    sget-object v0, Laeiq;->e:[Laeiq;

    .line 2
    .line 3
    invoke-virtual {v0}, [Laeiq;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Laeiq;

    .line 8
    .line 9
    return-object v0
.end method
