.class final enum Lacfh;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lacfh;

.field public static final enum b:Lacfh;

.field public static final enum c:Lacfh;

.field private static final synthetic e:[Lacfh;


# instance fields
.field public final d:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lacfh;

    .line 2
    .line 3
    const-string v1, "BIND_SERVICE"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "bindService"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Lacfh;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lacfh;->a:Lacfh;

    .line 12
    .line 13
    const/4 v1, 0x3

    .line 14
    new-array v1, v1, [Lacfh;

    .line 15
    .line 16
    aput-object v0, v1, v2

    .line 17
    .line 18
    new-instance v0, Lacfh;

    .line 19
    .line 20
    const-string v2, "BIND_SERVICE_AS_USER"

    .line 21
    .line 22
    const/4 v3, 0x1

    .line 23
    const-string v4, "bindServiceAsUser"

    .line 24
    .line 25
    invoke-direct {v0, v2, v3, v4}, Lacfh;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Lacfh;->b:Lacfh;

    .line 29
    .line 30
    aput-object v0, v1, v3

    .line 31
    .line 32
    new-instance v0, Lacfh;

    .line 33
    .line 34
    const-string v2, "DEVICE_POLICY_BIND_SEVICE_ADMIN"

    .line 35
    .line 36
    const/4 v3, 0x2

    .line 37
    const-string v4, "DevicePolicyManager.bindDeviceAdminServiceAsUser"

    .line 38
    .line 39
    invoke-direct {v0, v2, v3, v4}, Lacfh;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 40
    .line 41
    .line 42
    sput-object v0, Lacfh;->c:Lacfh;

    .line 43
    .line 44
    aput-object v0, v1, v3

    .line 45
    .line 46
    sput-object v1, Lacfh;->e:[Lacfh;

    .line 47
    .line 48
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lacfh;->d:Ljava/lang/String;

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lacfh;
    .locals 1

    .line 1
    sget-object v0, Lacfh;->e:[Lacfh;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lacfh;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lacfh;

    .line 8
    .line 9
    return-object v0
.end method
