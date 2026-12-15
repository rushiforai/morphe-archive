.class public final enum Lsny;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lsny;

.field public static final enum b:Lsny;

.field public static final enum c:Lsny;

.field public static final enum d:Lsny;

.field private static final synthetic e:[Lsny;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lsny;

    .line 2
    .line 3
    const-string v1, "GENERIC_PHRASE_BIASING"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lsny;->a:Lsny;

    .line 10
    .line 11
    const/4 v1, 0x4

    .line 12
    new-array v1, v1, [Lsny;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Lsny;

    .line 17
    .line 18
    const-string v2, "GENERIC_PHRASE_BIASING_HIGH_BOOST"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lsny;->b:Lsny;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    new-instance v0, Lsny;

    .line 29
    .line 30
    const-string v2, "CONTACTS_BIASING"

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Lsny;->c:Lsny;

    .line 37
    .line 38
    aput-object v0, v1, v3

    .line 39
    .line 40
    new-instance v0, Lsny;

    .line 41
    .line 42
    const-string v2, "COMMAND_EMERGENCY_FIX"

    .line 43
    .line 44
    const/4 v3, 0x3

    .line 45
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 46
    .line 47
    .line 48
    sput-object v0, Lsny;->d:Lsny;

    .line 49
    .line 50
    aput-object v0, v1, v3

    .line 51
    .line 52
    sput-object v1, Lsny;->e:[Lsny;

    .line 53
    .line 54
    return-void
.end method

.method public static values()[Lsny;
    .locals 1

    .line 1
    sget-object v0, Lsny;->e:[Lsny;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lsny;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lsny;

    .line 8
    .line 9
    return-object v0
.end method
