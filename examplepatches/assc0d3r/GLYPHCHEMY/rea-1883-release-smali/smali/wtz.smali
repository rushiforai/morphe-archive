.class final enum Lwtz;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lwtz;

.field public static final enum b:Lwtz;

.field public static final enum c:Lwtz;

.field private static final synthetic d:[Lwtz;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lwtz;

    .line 2
    .line 3
    const-string v1, "STRONG"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lwtz;->a:Lwtz;

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    new-array v1, v1, [Lwtz;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Lwtz;

    .line 17
    .line 18
    const-string v2, "SOFT"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lwtz;->b:Lwtz;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    new-instance v0, Lwtz;

    .line 29
    .line 30
    const-string v2, "WEAK"

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Lwtz;->c:Lwtz;

    .line 37
    .line 38
    aput-object v0, v1, v3

    .line 39
    .line 40
    sput-object v1, Lwtz;->d:[Lwtz;

    .line 41
    .line 42
    return-void
.end method

.method public static values()[Lwtz;
    .locals 1

    .line 1
    sget-object v0, Lwtz;->d:[Lwtz;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lwtz;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lwtz;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method final a()Lwqq;
    .locals 1

    .line 1
    invoke-virtual {p0}, Ljava/lang/Enum;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-eqz p0, :cond_1

    .line 6
    .line 7
    const/4 v0, 0x1

    .line 8
    if-eq p0, v0, :cond_0

    .line 9
    .line 10
    const/4 v0, 0x2

    .line 11
    if-eq p0, v0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    throw p0

    .line 15
    :cond_0
    sget-object p0, Lwqp;->a:Lwqp;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_1
    sget-object p0, Lwqo;->a:Lwqo;

    .line 19
    .line 20
    :goto_0
    return-object p0
.end method
