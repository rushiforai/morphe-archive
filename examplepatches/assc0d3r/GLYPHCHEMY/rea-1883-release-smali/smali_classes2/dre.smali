.class public final enum Ldre;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Ldre;

.field public static final enum b:Ldre;

.field public static final synthetic c:Lacwt;

.field private static final synthetic d:[Ldre;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Ldre;

    .line 2
    .line 3
    const-string v1, "NORMAL"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Ldre;->a:Ldre;

    .line 10
    .line 11
    const/4 v1, 0x2

    .line 12
    new-array v1, v1, [Ldre;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Ldre;

    .line 17
    .line 18
    const-string v2, "VARIANT"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Ldre;->b:Ldre;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    sput-object v1, Ldre;->d:[Ldre;

    .line 29
    .line 30
    invoke-static {v1}, Lzws;->z([Ljava/lang/Enum;)Lacwt;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    sput-object v0, Ldre;->c:Lacwt;

    .line 35
    .line 36
    return-void
.end method

.method public static values()[Ldre;
    .locals 1

    .line 1
    sget-object v0, Ldre;->d:[Ldre;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Ldre;

    .line 8
    .line 9
    return-object v0
.end method
