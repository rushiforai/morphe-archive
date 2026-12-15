.class public final enum Lonp;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Laaxi;


# static fields
.field public static final enum a:Lonp;

.field public static final enum b:Lonp;

.field public static final enum c:Lonp;

.field public static final enum d:Lonp;

.field public static final enum e:Lonp;

.field public static final enum f:Lonp;

.field public static final enum g:Lonp;

.field private static final synthetic i:[Lonp;


# instance fields
.field public final h:I


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lonp;

    .line 2
    .line 3
    const-string v1, "DEFAULT"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2, v2}, Lonp;-><init>(Ljava/lang/String;II)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lonp;->a:Lonp;

    .line 10
    .line 11
    const/4 v1, 0x7

    .line 12
    new-array v1, v1, [Lonp;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Lonp;

    .line 17
    .line 18
    const-string v2, "SYSTEM_SETTING"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    const/4 v4, 0x6

    .line 22
    invoke-direct {v0, v2, v3, v4}, Lonp;-><init>(Ljava/lang/String;II)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lonp;->b:Lonp;

    .line 26
    .line 27
    aput-object v0, v1, v3

    .line 28
    .line 29
    new-instance v0, Lonp;

    .line 30
    .line 31
    const-string v2, "PHENOTYPE"

    .line 32
    .line 33
    const/4 v5, 0x2

    .line 34
    invoke-direct {v0, v2, v5, v3}, Lonp;-><init>(Ljava/lang/String;II)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Lonp;->c:Lonp;

    .line 38
    .line 39
    aput-object v0, v1, v5

    .line 40
    .line 41
    new-instance v0, Lonp;

    .line 42
    .line 43
    const-string v2, "MANAGED_CONFIG"

    .line 44
    .line 45
    const/4 v3, 0x3

    .line 46
    invoke-direct {v0, v2, v3, v5}, Lonp;-><init>(Ljava/lang/String;II)V

    .line 47
    .line 48
    .line 49
    sput-object v0, Lonp;->d:Lonp;

    .line 50
    .line 51
    aput-object v0, v1, v3

    .line 52
    .line 53
    new-instance v0, Lonp;

    .line 54
    .line 55
    const-string v2, "OEM"

    .line 56
    .line 57
    const/4 v5, 0x4

    .line 58
    invoke-direct {v0, v2, v5, v3}, Lonp;-><init>(Ljava/lang/String;II)V

    .line 59
    .line 60
    .line 61
    sput-object v0, Lonp;->e:Lonp;

    .line 62
    .line 63
    aput-object v0, v1, v5

    .line 64
    .line 65
    new-instance v0, Lonp;

    .line 66
    .line 67
    const-string v2, "OVERRIDE"

    .line 68
    .line 69
    const/4 v3, 0x5

    .line 70
    invoke-direct {v0, v2, v3, v5}, Lonp;-><init>(Ljava/lang/String;II)V

    .line 71
    .line 72
    .line 73
    sput-object v0, Lonp;->f:Lonp;

    .line 74
    .line 75
    aput-object v0, v1, v3

    .line 76
    .line 77
    new-instance v0, Lonp;

    .line 78
    .line 79
    const-string v2, "HERMETRIC_OVERRIDE"

    .line 80
    .line 81
    invoke-direct {v0, v2, v4, v3}, Lonp;-><init>(Ljava/lang/String;II)V

    .line 82
    .line 83
    .line 84
    sput-object v0, Lonp;->g:Lonp;

    .line 85
    .line 86
    aput-object v0, v1, v4

    .line 87
    .line 88
    sput-object v1, Lonp;->i:[Lonp;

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
    iput p3, p0, Lonp;->h:I

    .line 5
    .line 6
    return-void
.end method

.method public static b(I)Lonp;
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
    sget-object p0, Lonp;->b:Lonp;

    .line 7
    .line 8
    goto :goto_0

    .line 9
    :pswitch_1
    sget-object p0, Lonp;->g:Lonp;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :pswitch_2
    sget-object p0, Lonp;->f:Lonp;

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :pswitch_3
    sget-object p0, Lonp;->e:Lonp;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :pswitch_4
    sget-object p0, Lonp;->d:Lonp;

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :pswitch_5
    sget-object p0, Lonp;->c:Lonp;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :pswitch_6
    sget-object p0, Lonp;->a:Lonp;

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

.method public static values()[Lonp;
    .locals 1

    .line 1
    sget-object v0, Lonp;->i:[Lonp;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lonp;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lonp;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Lonp;->h:I

    .line 2
    .line 3
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget p0, p0, Lonp;->h:I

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
