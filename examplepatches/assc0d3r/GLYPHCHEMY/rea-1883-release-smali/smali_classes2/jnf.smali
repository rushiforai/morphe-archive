.class public final enum Ljnf;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Ljnf;

.field public static final enum b:Ljnf;

.field private static final synthetic c:[Ljnf;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Ljnf;

    .line 2
    .line 3
    const-string v1, "CATEGORY"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Ljnf;->a:Ljnf;

    .line 10
    .line 11
    const/4 v1, 0x2

    .line 12
    new-array v1, v1, [Ljnf;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Ljnf;

    .line 17
    .line 18
    const-string v2, "RECENTS"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Ljnf;->b:Ljnf;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    sput-object v1, Ljnf;->c:[Ljnf;

    .line 29
    .line 30
    return-void
.end method

.method public static values()[Ljnf;
    .locals 1

    .line 1
    sget-object v0, Ljnf;->c:[Ljnf;

    .line 2
    .line 3
    invoke-virtual {v0}, [Ljnf;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Ljnf;

    .line 8
    .line 9
    return-object v0
.end method
