.class public final enum Layt;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Layt;

.field public static final enum b:Layt;

.field private static final synthetic c:[Layt;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Layt;

    .line 2
    .line 3
    const-string v1, "IDLE"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Layt;->a:Layt;

    .line 10
    .line 11
    const/4 v1, 0x2

    .line 12
    new-array v1, v1, [Layt;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Layt;

    .line 17
    .line 18
    const-string v2, "STREAMING"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Layt;->b:Layt;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    sput-object v1, Layt;->c:[Layt;

    .line 29
    .line 30
    return-void
.end method

.method public static values()[Layt;
    .locals 1

    .line 1
    sget-object v0, Layt;->c:[Layt;

    .line 2
    .line 3
    invoke-virtual {v0}, [Layt;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Layt;

    .line 8
    .line 9
    return-object v0
.end method
