.class public final enum Lyqc;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Laaxi;


# static fields
.field public static final enum a:Lyqc;

.field public static final enum b:Lyqc;

.field public static final enum c:Lyqc;

.field public static final enum d:Lyqc;

.field public static final enum e:Lyqc;

.field public static final enum f:Lyqc;

.field public static final enum g:Lyqc;
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation
.end field

.field private static final synthetic i:[Lyqc;


# instance fields
.field public final h:I


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lyqc;

    .line 2
    .line 3
    const-string v1, "UNKNOWN"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2, v2}, Lyqc;-><init>(Ljava/lang/String;II)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lyqc;->a:Lyqc;

    .line 10
    .line 11
    const/4 v1, 0x7

    .line 12
    new-array v1, v1, [Lyqc;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Lyqc;

    .line 17
    .line 18
    const-string v2, "SHARED_PREFS"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3, v3}, Lyqc;-><init>(Ljava/lang/String;II)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lyqc;->b:Lyqc;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    new-instance v0, Lyqc;

    .line 29
    .line 30
    const-string v2, "CONTENT_PROVIDER"

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    invoke-direct {v0, v2, v3, v3}, Lyqc;-><init>(Ljava/lang/String;II)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Lyqc;->c:Lyqc;

    .line 37
    .line 38
    aput-object v0, v1, v3

    .line 39
    .line 40
    new-instance v0, Lyqc;

    .line 41
    .line 42
    const-string v2, "FILE"

    .line 43
    .line 44
    const/4 v3, 0x3

    .line 45
    const/4 v4, 0x6

    .line 46
    invoke-direct {v0, v2, v3, v4}, Lyqc;-><init>(Ljava/lang/String;II)V

    .line 47
    .line 48
    .line 49
    sput-object v0, Lyqc;->d:Lyqc;

    .line 50
    .line 51
    aput-object v0, v1, v3

    .line 52
    .line 53
    new-instance v0, Lyqc;

    .line 54
    .line 55
    const-string v2, "TIKTOK"

    .line 56
    .line 57
    const/4 v5, 0x4

    .line 58
    invoke-direct {v0, v2, v5, v5}, Lyqc;-><init>(Ljava/lang/String;II)V

    .line 59
    .line 60
    .line 61
    sput-object v0, Lyqc;->e:Lyqc;

    .line 62
    .line 63
    aput-object v0, v1, v5

    .line 64
    .line 65
    new-instance v0, Lyqc;

    .line 66
    .line 67
    const-string v2, "DEVICE_CONFIG"

    .line 68
    .line 69
    const/4 v5, 0x5

    .line 70
    invoke-direct {v0, v2, v5, v5}, Lyqc;-><init>(Ljava/lang/String;II)V

    .line 71
    .line 72
    .line 73
    sput-object v0, Lyqc;->f:Lyqc;

    .line 74
    .line 75
    aput-object v0, v1, v5

    .line 76
    .line 77
    new-instance v0, Lyqc;

    .line 78
    .line 79
    const-string v2, "PROCESS_STABLE_CONTENT_PROVIDER"

    .line 80
    .line 81
    invoke-direct {v0, v2, v4, v3}, Lyqc;-><init>(Ljava/lang/String;II)V

    .line 82
    .line 83
    .line 84
    sput-object v0, Lyqc;->g:Lyqc;

    .line 85
    .line 86
    aput-object v0, v1, v4

    .line 87
    .line 88
    sput-object v1, Lyqc;->i:[Lyqc;

    .line 89
    .line 90
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lyqc;->h:I

    .line 5
    .line 6
    return-void
.end method

.method public static b(I)Lyqc;
    .locals 0

    .line 1
    packed-switch p0, :pswitch_data_0

    .line 2
    .line 3
    .line 4
    const/4 p0, 0x0

    .line 5
    goto :goto_0

    .line 6
    :pswitch_0
    sget-object p0, Lyqc;->d:Lyqc;

    .line 7
    .line 8
    goto :goto_0

    .line 9
    :pswitch_1
    sget-object p0, Lyqc;->f:Lyqc;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :pswitch_2
    sget-object p0, Lyqc;->e:Lyqc;

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :pswitch_3
    sget-object p0, Lyqc;->g:Lyqc;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :pswitch_4
    sget-object p0, Lyqc;->c:Lyqc;

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :pswitch_5
    sget-object p0, Lyqc;->b:Lyqc;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :pswitch_6
    sget-object p0, Lyqc;->a:Lyqc;

    .line 25
    .line 26
    :goto_0
    return-object p0

    .line 27
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public static values()[Lyqc;
    .locals 1

    .line 1
    sget-object v0, Lyqc;->i:[Lyqc;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lyqc;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lyqc;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Lyqc;->h:I

    .line 2
    .line 3
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget p0, p0, Lyqc;->h:I

    .line 2
    .line 3
    invoke-static {p0}, Ljava/lang/Integer;->toString(I)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
