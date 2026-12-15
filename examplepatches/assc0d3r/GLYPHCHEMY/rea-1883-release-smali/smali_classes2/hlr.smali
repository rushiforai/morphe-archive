.class public final enum Lhlr;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lhlr;

.field public static final enum b:Lhlr;

.field public static final enum c:Lhlr;

.field private static final synthetic d:[Lhlr;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lhlr;

    .line 2
    .line 3
    const-string v1, "NO_SEPARATOR"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lhlr;->a:Lhlr;

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    new-array v1, v1, [Lhlr;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Lhlr;

    .line 17
    .line 18
    const-string v2, "TOKEN_SEPARATOR"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lhlr;->b:Lhlr;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    new-instance v0, Lhlr;

    .line 29
    .line 30
    const-string v2, "SEGMENT_SEPARATOR"

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Lhlr;->c:Lhlr;

    .line 37
    .line 38
    aput-object v0, v1, v3

    .line 39
    .line 40
    sput-object v1, Lhlr;->d:[Lhlr;

    .line 41
    .line 42
    return-void
.end method

.method public static values()[Lhlr;
    .locals 1

    .line 1
    sget-object v0, Lhlr;->d:[Lhlr;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lhlr;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lhlr;

    .line 8
    .line 9
    return-object v0
.end method
