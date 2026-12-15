.class public final enum Lqgl;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lqif;


# static fields
.field public static final enum a:Lqgl;

.field public static final enum b:Lqgl;

.field public static final enum c:Lqgl;

.field public static final enum d:Lqgl;

.field public static final enum e:Lqgl;

.field public static final enum f:Lqgl;

.field public static final enum g:Lqgl;

.field public static final enum h:Lqgl;

.field public static final enum i:Lqgl;

.field private static final synthetic j:[Lqgl;


# instance fields
.field private final k:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lqgl;

    .line 2
    .line 3
    const-string v1, "LOAD_KEYBOARD_DEF_FROM_XML"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "LoadKeyboardDef.Xml-time"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Lqgl;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lqgl;->a:Lqgl;

    .line 12
    .line 13
    const/16 v1, 0x9

    .line 14
    .line 15
    new-array v1, v1, [Lqgl;

    .line 16
    .line 17
    aput-object v0, v1, v2

    .line 18
    .line 19
    new-instance v0, Lqgl;

    .line 20
    .line 21
    const-string v2, "LOAD_KEYBOARD_DEF_FROM_CACHE"

    .line 22
    .line 23
    const/4 v3, 0x1

    .line 24
    const-string v4, "LoadKeyboardDef.CacheAll-time"

    .line 25
    .line 26
    invoke-direct {v0, v2, v3, v4}, Lqgl;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 27
    .line 28
    .line 29
    sput-object v0, Lqgl;->b:Lqgl;

    .line 30
    .line 31
    aput-object v0, v1, v3

    .line 32
    .line 33
    new-instance v0, Lqgl;

    .line 34
    .line 35
    const-string v2, "LOAD_KEYBOARD_DEF_FROM_CACHE_ALIAS"

    .line 36
    .line 37
    const/4 v3, 0x2

    .line 38
    const-string v4, "LoadKeyboardDef.Alias-time"

    .line 39
    .line 40
    invoke-direct {v0, v2, v3, v4}, Lqgl;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 41
    .line 42
    .line 43
    sput-object v0, Lqgl;->c:Lqgl;

    .line 44
    .line 45
    aput-object v0, v1, v3

    .line 46
    .line 47
    new-instance v0, Lqgl;

    .line 48
    .line 49
    const-string v2, "REQUEST_KEYBOARD_DEF"

    .line 50
    .line 51
    const/4 v3, 0x3

    .line 52
    const-string v4, "LoadKeyboardDef.All-time"

    .line 53
    .line 54
    invoke-direct {v0, v2, v3, v4}, Lqgl;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 55
    .line 56
    .line 57
    sput-object v0, Lqgl;->d:Lqgl;

    .line 58
    .line 59
    aput-object v0, v1, v3

    .line 60
    .line 61
    new-instance v0, Lqgl;

    .line 62
    .line 63
    const-string v2, "LOAD_KEYBOARD_DEF_FROM_CACHE_FILE"

    .line 64
    .line 65
    const/4 v3, 0x4

    .line 66
    const-string v4, "LoadKeyboardDef.CacheFile-time"

    .line 67
    .line 68
    invoke-direct {v0, v2, v3, v4}, Lqgl;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 69
    .line 70
    .line 71
    sput-object v0, Lqgl;->e:Lqgl;

    .line 72
    .line 73
    aput-object v0, v1, v3

    .line 74
    .line 75
    new-instance v0, Lqgl;

    .line 76
    .line 77
    const-string v2, "LOAD_IME_DEF_FROM_XML"

    .line 78
    .line 79
    const/4 v3, 0x5

    .line 80
    const-string v4, "LoadImeDef.Xml-time"

    .line 81
    .line 82
    invoke-direct {v0, v2, v3, v4}, Lqgl;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 83
    .line 84
    .line 85
    sput-object v0, Lqgl;->f:Lqgl;

    .line 86
    .line 87
    aput-object v0, v1, v3

    .line 88
    .line 89
    new-instance v0, Lqgl;

    .line 90
    .line 91
    const-string v2, "LOAD_IME_DEF_ANY"

    .line 92
    .line 93
    const/4 v3, 0x6

    .line 94
    const-string v4, "LoadImeDef.All-time"

    .line 95
    .line 96
    invoke-direct {v0, v2, v3, v4}, Lqgl;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 97
    .line 98
    .line 99
    sput-object v0, Lqgl;->g:Lqgl;

    .line 100
    .line 101
    aput-object v0, v1, v3

    .line 102
    .line 103
    new-instance v0, Lqgl;

    .line 104
    .line 105
    const-string v2, "LOAD_ADDITIONAL_IME_DEF_FROM_XML"

    .line 106
    .line 107
    const/4 v3, 0x7

    .line 108
    const-string v5, "LoadAdditionalImeDef.Xml-time"

    .line 109
    .line 110
    invoke-direct {v0, v2, v3, v5}, Lqgl;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 111
    .line 112
    .line 113
    sput-object v0, Lqgl;->h:Lqgl;

    .line 114
    .line 115
    aput-object v0, v1, v3

    .line 116
    .line 117
    new-instance v0, Lqgl;

    .line 118
    .line 119
    const-string v2, "LOAD_ADDITIONAL_IME_DEF_ANY"

    .line 120
    .line 121
    const/16 v3, 0x8

    .line 122
    .line 123
    invoke-direct {v0, v2, v3, v4}, Lqgl;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 124
    .line 125
    .line 126
    sput-object v0, Lqgl;->i:Lqgl;

    .line 127
    .line 128
    aput-object v0, v1, v3

    .line 129
    .line 130
    sput-object v1, Lqgl;->j:[Lqgl;

    .line 131
    .line 132
    invoke-static {v1}, Lzws;->z([Ljava/lang/Enum;)Lacwt;

    .line 133
    .line 134
    .line 135
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lqgl;->k:Ljava/lang/String;

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lqgl;
    .locals 1

    .line 1
    sget-object v0, Lqgl;->j:[Lqgl;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lqgl;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final synthetic a()I
    .locals 0

    .line 1
    const/4 p0, -0x1

    .line 2
    return p0
.end method

.method public final b()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lqgl;->k:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic c()I
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
