.class public final enum Lkym;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lkym;

.field public static final enum b:Lkym;

.field public static final enum c:Lkym;

.field private static final synthetic d:[Lkym;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lkym;

    .line 2
    .line 3
    const-string v1, "KEYBOARD_OPENED"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lkym;->a:Lkym;

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    new-array v1, v1, [Lkym;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Lkym;

    .line 17
    .line 18
    const-string v2, "KEYBOARD_CLOSED"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lkym;->b:Lkym;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    new-instance v0, Lkym;

    .line 29
    .line 30
    const-string v2, "VISIBILITY_NOT_SET"

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Lkym;->c:Lkym;

    .line 37
    .line 38
    aput-object v0, v1, v3

    .line 39
    .line 40
    sput-object v1, Lkym;->d:[Lkym;

    .line 41
    .line 42
    return-void
.end method

.method public static a(I)Lkym;
    .locals 1

    .line 1
    if-eqz p0, :cond_2

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eq p0, v0, :cond_1

    .line 5
    .line 6
    const/4 v0, 0x2

    .line 7
    if-eq p0, v0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    sget-object p0, Lkym;->b:Lkym;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_1
    sget-object p0, Lkym;->a:Lkym;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_2
    sget-object p0, Lkym;->c:Lkym;

    .line 18
    .line 19
    :goto_0
    return-object p0
.end method

.method public static values()[Lkym;
    .locals 1

    .line 1
    sget-object v0, Lkym;->d:[Lkym;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lkym;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lkym;

    .line 8
    .line 9
    return-object v0
.end method
