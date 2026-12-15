.class public final enum Lkyl;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Laaxi;


# static fields
.field public static final enum a:Lkyl;

.field public static final enum b:Lkyl;

.field public static final enum c:Lkyl;

.field public static final enum d:Lkyl;

.field public static final enum e:Lkyl;

.field public static final enum f:Lkyl;

.field public static final enum g:Lkyl;

.field public static final enum h:Lkyl;

.field public static final enum i:Lkyl;

.field public static final enum j:Lkyl;

.field public static final enum k:Lkyl;

.field public static final enum l:Lkyl;

.field private static final synthetic m:[Lkyl;


# instance fields
.field private final n:I


# direct methods
.method static constructor <clinit>()V
    .locals 7

    .line 1
    new-instance v0, Lkyl;

    .line 2
    .line 3
    const-string v1, "UNKNOWN_UI_EVENT"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2, v2}, Lkyl;-><init>(Ljava/lang/String;II)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lkyl;->a:Lkyl;

    .line 10
    .line 11
    const/16 v1, 0xc

    .line 12
    .line 13
    new-array v3, v1, [Lkyl;

    .line 14
    .line 15
    aput-object v0, v3, v2

    .line 16
    .line 17
    new-instance v0, Lkyl;

    .line 18
    .line 19
    const-string v2, "REGULAR_DICTATION_MIC_TAPPED"

    .line 20
    .line 21
    const/4 v4, 0x1

    .line 22
    const/16 v5, 0xa

    .line 23
    .line 24
    invoke-direct {v0, v2, v4, v5}, Lkyl;-><init>(Ljava/lang/String;II)V

    .line 25
    .line 26
    .line 27
    sput-object v0, Lkyl;->b:Lkyl;

    .line 28
    .line 29
    aput-object v0, v3, v4

    .line 30
    .line 31
    new-instance v0, Lkyl;

    .line 32
    .line 33
    const/16 v2, 0xe

    .line 34
    .line 35
    const-string v4, "LANGUAGE_SWITCH_GLOBE_KEY_PRESSED"

    .line 36
    .line 37
    const/4 v6, 0x2

    .line 38
    invoke-direct {v0, v4, v6, v2}, Lkyl;-><init>(Ljava/lang/String;II)V

    .line 39
    .line 40
    .line 41
    sput-object v0, Lkyl;->c:Lkyl;

    .line 42
    .line 43
    aput-object v0, v3, v6

    .line 44
    .line 45
    new-instance v0, Lkyl;

    .line 46
    .line 47
    const/16 v2, 0xf

    .line 48
    .line 49
    const-string v4, "LANGUAGE_SWITCH_LANGUAGE_PICKER_ITEM_SELECTED"

    .line 50
    .line 51
    const/4 v6, 0x3

    .line 52
    invoke-direct {v0, v4, v6, v2}, Lkyl;-><init>(Ljava/lang/String;II)V

    .line 53
    .line 54
    .line 55
    sput-object v0, Lkyl;->d:Lkyl;

    .line 56
    .line 57
    aput-object v0, v3, v6

    .line 58
    .line 59
    new-instance v0, Lkyl;

    .line 60
    .line 61
    const-string v2, "PUNCTUATION_CORRECTION_CHIP_DISPLAYED_CAPITALIZED"

    .line 62
    .line 63
    const/4 v4, 0x4

    .line 64
    const/4 v6, 0x5

    .line 65
    invoke-direct {v0, v2, v4, v6}, Lkyl;-><init>(Ljava/lang/String;II)V

    .line 66
    .line 67
    .line 68
    sput-object v0, Lkyl;->e:Lkyl;

    .line 69
    .line 70
    aput-object v0, v3, v4

    .line 71
    .line 72
    new-instance v0, Lkyl;

    .line 73
    .line 74
    const-string v2, "PUNCTUATION_CORRECTION_CHIP_DISPLAYED_LOWERCASE"

    .line 75
    .line 76
    const/4 v4, 0x6

    .line 77
    invoke-direct {v0, v2, v6, v4}, Lkyl;-><init>(Ljava/lang/String;II)V

    .line 78
    .line 79
    .line 80
    sput-object v0, Lkyl;->f:Lkyl;

    .line 81
    .line 82
    aput-object v0, v3, v6

    .line 83
    .line 84
    new-instance v0, Lkyl;

    .line 85
    .line 86
    const-string v2, "PUNCTUATION_CORRECTION_CHIP_TAPPED"

    .line 87
    .line 88
    const/4 v6, 0x7

    .line 89
    invoke-direct {v0, v2, v4, v6}, Lkyl;-><init>(Ljava/lang/String;II)V

    .line 90
    .line 91
    .line 92
    sput-object v0, Lkyl;->g:Lkyl;

    .line 93
    .line 94
    aput-object v0, v3, v4

    .line 95
    .line 96
    new-instance v0, Lkyl;

    .line 97
    .line 98
    const-string v2, "PUNCTUATION_CORRECTION_CHIP_REPLACED_BY_OTHER_SUGGESTIONS"

    .line 99
    .line 100
    const/16 v4, 0x8

    .line 101
    .line 102
    invoke-direct {v0, v2, v6, v4}, Lkyl;-><init>(Ljava/lang/String;II)V

    .line 103
    .line 104
    .line 105
    sput-object v0, Lkyl;->h:Lkyl;

    .line 106
    .line 107
    aput-object v0, v3, v6

    .line 108
    .line 109
    new-instance v0, Lkyl;

    .line 110
    .line 111
    const-string v2, "LANGUAGE_PICKER_SHOWN_MIC_LONG_PRESSED"

    .line 112
    .line 113
    const/16 v6, 0xb

    .line 114
    .line 115
    invoke-direct {v0, v2, v4, v6}, Lkyl;-><init>(Ljava/lang/String;II)V

    .line 116
    .line 117
    .line 118
    sput-object v0, Lkyl;->i:Lkyl;

    .line 119
    .line 120
    aput-object v0, v3, v4

    .line 121
    .line 122
    new-instance v0, Lkyl;

    .line 123
    .line 124
    const-string v2, "LANGUAGE_PICKER_SHOWN_GLOBE_KEY_LONG_PRESSED"

    .line 125
    .line 126
    const/16 v4, 0x9

    .line 127
    .line 128
    invoke-direct {v0, v2, v4, v1}, Lkyl;-><init>(Ljava/lang/String;II)V

    .line 129
    .line 130
    .line 131
    sput-object v0, Lkyl;->j:Lkyl;

    .line 132
    .line 133
    aput-object v0, v3, v4

    .line 134
    .line 135
    new-instance v0, Lkyl;

    .line 136
    .line 137
    const-string v1, "LANGUAGE_PICKER_SHOWN_SPACE_BAR_LONG_PRESSED"

    .line 138
    .line 139
    const/16 v2, 0xd

    .line 140
    .line 141
    invoke-direct {v0, v1, v5, v2}, Lkyl;-><init>(Ljava/lang/String;II)V

    .line 142
    .line 143
    .line 144
    sput-object v0, Lkyl;->k:Lkyl;

    .line 145
    .line 146
    aput-object v0, v3, v5

    .line 147
    .line 148
    new-instance v0, Lkyl;

    .line 149
    .line 150
    const-string v1, "UNRECOGNIZED"

    .line 151
    .line 152
    const/4 v2, -0x1

    .line 153
    invoke-direct {v0, v1, v6, v2}, Lkyl;-><init>(Ljava/lang/String;II)V

    .line 154
    .line 155
    .line 156
    sput-object v0, Lkyl;->l:Lkyl;

    .line 157
    .line 158
    aput-object v0, v3, v6

    .line 159
    .line 160
    sput-object v3, Lkyl;->m:[Lkyl;

    .line 161
    .line 162
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lkyl;->n:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lkyl;
    .locals 1

    .line 1
    sget-object v0, Lkyl;->m:[Lkyl;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lkyl;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lkyl;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 1

    .line 1
    sget-object v0, Lkyl;->l:Lkyl;

    .line 2
    .line 3
    if-ne p0, v0, :cond_0

    .line 4
    .line 5
    invoke-static {}, Laaxv;->b()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget p0, p0, Lkyl;->n:I

    .line 11
    .line 12
    :goto_0
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget p0, p0, Lkyl;->n:I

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
