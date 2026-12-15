.class public final enum Lpee;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lqic;


# static fields
.field public static final enum a:Lpee;

.field public static final enum b:Lpee;

.field public static final enum c:Lpee;

.field public static final enum d:Lpee;

.field public static final enum e:Lpee;

.field public static final enum f:Lpee;

.field public static final enum g:Lpee;

.field public static final enum h:Lpee;

.field public static final enum i:Lpee;

.field public static final enum j:Lpee;

.field public static final enum k:Lpee;

.field public static final enum l:Lpee;

.field private static final synthetic m:[Lpee;


# instance fields
.field private final n:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lpee;

    .line 2
    .line 3
    const-string v1, "IME_ACTIVATED"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2}, Lpee;-><init>(Ljava/lang/String;I)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lpee;->a:Lpee;

    .line 10
    .line 11
    const/16 v1, 0xc

    .line 12
    .line 13
    new-array v1, v1, [Lpee;

    .line 14
    .line 15
    aput-object v0, v1, v2

    .line 16
    .line 17
    new-instance v0, Lpee;

    .line 18
    .line 19
    const-string v2, "IME_COMPOSING_ABORTED"

    .line 20
    .line 21
    const/4 v3, 0x1

    .line 22
    invoke-direct {v0, v2, v3}, Lpee;-><init>(Ljava/lang/String;I)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lpee;->b:Lpee;

    .line 26
    .line 27
    aput-object v0, v1, v3

    .line 28
    .line 29
    new-instance v0, Lpee;

    .line 30
    .line 31
    const-string v2, "IME_COMPOSING_CLEARED"

    .line 32
    .line 33
    const/4 v3, 0x2

    .line 34
    invoke-direct {v0, v2, v3}, Lpee;-><init>(Ljava/lang/String;I)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Lpee;->c:Lpee;

    .line 38
    .line 39
    aput-object v0, v1, v3

    .line 40
    .line 41
    new-instance v0, Lpee;

    .line 42
    .line 43
    const-string v2, "IME_SELECTION_CHANGED"

    .line 44
    .line 45
    const/4 v3, 0x3

    .line 46
    invoke-direct {v0, v2, v3}, Lpee;-><init>(Ljava/lang/String;I)V

    .line 47
    .line 48
    .line 49
    sput-object v0, Lpee;->d:Lpee;

    .line 50
    .line 51
    aput-object v0, v1, v3

    .line 52
    .line 53
    new-instance v0, Lpee;

    .line 54
    .line 55
    const-string v2, "IME_TEXT_CANDIDATE_SELECTED"

    .line 56
    .line 57
    const/4 v3, 0x4

    .line 58
    invoke-direct {v0, v2, v3}, Lpee;-><init>(Ljava/lang/String;I)V

    .line 59
    .line 60
    .line 61
    sput-object v0, Lpee;->e:Lpee;

    .line 62
    .line 63
    aput-object v0, v1, v3

    .line 64
    .line 65
    new-instance v0, Lpee;

    .line 66
    .line 67
    const-string v2, "IME_TEXT_COMMITTED"

    .line 68
    .line 69
    const/4 v3, 0x5

    .line 70
    invoke-direct {v0, v2, v3}, Lpee;-><init>(Ljava/lang/String;I)V

    .line 71
    .line 72
    .line 73
    sput-object v0, Lpee;->f:Lpee;

    .line 74
    .line 75
    aput-object v0, v1, v3

    .line 76
    .line 77
    new-instance v0, Lpee;

    .line 78
    .line 79
    const-string v2, "IME_TEXT_REPLACED"

    .line 80
    .line 81
    const/4 v3, 0x6

    .line 82
    invoke-direct {v0, v2, v3}, Lpee;-><init>(Ljava/lang/String;I)V

    .line 83
    .line 84
    .line 85
    sput-object v0, Lpee;->g:Lpee;

    .line 86
    .line 87
    aput-object v0, v1, v3

    .line 88
    .line 89
    new-instance v0, Lpee;

    .line 90
    .line 91
    const-string v2, "KEYBOARD_ACTIVATED"

    .line 92
    .line 93
    const/4 v3, 0x7

    .line 94
    invoke-direct {v0, v2, v3}, Lpee;-><init>(Ljava/lang/String;I)V

    .line 95
    .line 96
    .line 97
    sput-object v0, Lpee;->h:Lpee;

    .line 98
    .line 99
    aput-object v0, v1, v3

    .line 100
    .line 101
    new-instance v0, Lpee;

    .line 102
    .line 103
    const-string v2, "READING_TEXT_CANDIDATES_SET"

    .line 104
    .line 105
    const/16 v3, 0x8

    .line 106
    .line 107
    invoke-direct {v0, v2, v3}, Lpee;-><init>(Ljava/lang/String;I)V

    .line 108
    .line 109
    .line 110
    sput-object v0, Lpee;->i:Lpee;

    .line 111
    .line 112
    aput-object v0, v1, v3

    .line 113
    .line 114
    new-instance v0, Lpee;

    .line 115
    .line 116
    const-string v2, "TEXT_CANDIDATES_APPENDED"

    .line 117
    .line 118
    const/16 v3, 0x9

    .line 119
    .line 120
    invoke-direct {v0, v2, v3}, Lpee;-><init>(Ljava/lang/String;I)V

    .line 121
    .line 122
    .line 123
    sput-object v0, Lpee;->j:Lpee;

    .line 124
    .line 125
    aput-object v0, v1, v3

    .line 126
    .line 127
    new-instance v0, Lpee;

    .line 128
    .line 129
    const-string v2, "TEXT_CANDIDATES_UPDATED"

    .line 130
    .line 131
    const/16 v3, 0xa

    .line 132
    .line 133
    invoke-direct {v0, v2, v3}, Lpee;-><init>(Ljava/lang/String;I)V

    .line 134
    .line 135
    .line 136
    sput-object v0, Lpee;->k:Lpee;

    .line 137
    .line 138
    aput-object v0, v1, v3

    .line 139
    .line 140
    new-instance v0, Lpee;

    .line 141
    .line 142
    const-string v2, "IME_SUGGESTION_SHOWN"

    .line 143
    .line 144
    const/16 v3, 0xb

    .line 145
    .line 146
    invoke-direct {v0, v2, v3}, Lpee;-><init>(Ljava/lang/String;I)V

    .line 147
    .line 148
    .line 149
    sput-object v0, Lpee;->l:Lpee;

    .line 150
    .line 151
    aput-object v0, v1, v3

    .line 152
    .line 153
    sput-object v1, Lpee;->m:[Lpee;

    .line 154
    .line 155
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;I)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    const-string p1, ""

    .line 5
    .line 6
    iput-object p1, p0, Lpee;->n:Ljava/lang/String;

    .line 7
    .line 8
    return-void
.end method

.method public static values()[Lpee;
    .locals 1

    .line 1
    sget-object v0, Lpee;->m:[Lpee;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lpee;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lpee;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final synthetic a()I
    .locals 0

    .line 1
    const/16 p0, 0x3e8

    .line 2
    .line 3
    return p0
.end method

.method public final b()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lpee;->n:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic c()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
