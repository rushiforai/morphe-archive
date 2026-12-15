.class public final Lbml;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljava/lang/String;

.field public static final b:Ljava/lang/String;

.field static final c:Lbml;

.field static final d:Lbml;

.field static final g:Lmoc;


# instance fields
.field public final e:Z

.field public final f:I

.field public final h:Lmoc;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    sget-object v0, Lbmo;->c:Lmoc;

    .line 2
    .line 3
    sput-object v0, Lbml;->g:Lmoc;

    .line 4
    .line 5
    const-string v1, "\u200e"

    .line 6
    .line 7
    sput-object v1, Lbml;->a:Ljava/lang/String;

    .line 8
    .line 9
    const-string v1, "\u200f"

    .line 10
    .line 11
    sput-object v1, Lbml;->b:Ljava/lang/String;

    .line 12
    .line 13
    new-instance v1, Lbml;

    .line 14
    .line 15
    const/4 v2, 0x0

    .line 16
    invoke-direct {v1, v2, v0}, Lbml;-><init>(ZLmoc;)V

    .line 17
    .line 18
    .line 19
    sput-object v1, Lbml;->c:Lbml;

    .line 20
    .line 21
    new-instance v1, Lbml;

    .line 22
    .line 23
    const/4 v2, 0x1

    .line 24
    invoke-direct {v1, v2, v0}, Lbml;-><init>(ZLmoc;)V

    .line 25
    .line 26
    .line 27
    sput-object v1, Lbml;->d:Lbml;

    .line 28
    .line 29
    return-void
.end method

.method public constructor <init>(ZLmoc;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-boolean p1, p0, Lbml;->e:Z

    .line 5
    .line 6
    const/4 p1, 0x2

    .line 7
    iput p1, p0, Lbml;->f:I

    .line 8
    .line 9
    iput-object p2, p0, Lbml;->h:Lmoc;

    .line 10
    .line 11
    return-void
.end method

.method public static a(Ljava/lang/CharSequence;)I
    .locals 9

    .line 1
    new-instance v0, Lbmk;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Lbmk;-><init>(Ljava/lang/CharSequence;)V

    .line 4
    .line 5
    .line 6
    const/4 p0, 0x0

    .line 7
    iput p0, v0, Lbmk;->c:I

    .line 8
    .line 9
    move v1, p0

    .line 10
    move v2, v1

    .line 11
    move v3, v2

    .line 12
    :goto_0
    iget v4, v0, Lbmk;->c:I

    .line 13
    .line 14
    iget v5, v0, Lbmk;->b:I

    .line 15
    .line 16
    const/4 v6, -0x1

    .line 17
    const/4 v7, 0x1

    .line 18
    if-ge v4, v5, :cond_5

    .line 19
    .line 20
    if-nez v1, :cond_5

    .line 21
    .line 22
    iget-object v5, v0, Lbmk;->a:Ljava/lang/CharSequence;

    .line 23
    .line 24
    invoke-interface {v5, v4}, Ljava/lang/CharSequence;->charAt(I)C

    .line 25
    .line 26
    .line 27
    move-result v4

    .line 28
    iput-char v4, v0, Lbmk;->d:C

    .line 29
    .line 30
    invoke-static {v4}, Ljava/lang/Character;->isHighSurrogate(C)Z

    .line 31
    .line 32
    .line 33
    move-result v4

    .line 34
    iget v8, v0, Lbmk;->c:I

    .line 35
    .line 36
    if-eqz v4, :cond_0

    .line 37
    .line 38
    invoke-static {v5, v8}, Ljava/lang/Character;->codePointAt(Ljava/lang/CharSequence;I)I

    .line 39
    .line 40
    .line 41
    move-result v4

    .line 42
    iget v5, v0, Lbmk;->c:I

    .line 43
    .line 44
    invoke-static {v4}, Ljava/lang/Character;->charCount(I)I

    .line 45
    .line 46
    .line 47
    move-result v8

    .line 48
    add-int/2addr v5, v8

    .line 49
    iput v5, v0, Lbmk;->c:I

    .line 50
    .line 51
    invoke-static {v4}, Ljava/lang/Character;->getDirectionality(I)B

    .line 52
    .line 53
    .line 54
    move-result v4

    .line 55
    goto :goto_1

    .line 56
    :cond_0
    add-int/lit8 v8, v8, 0x1

    .line 57
    .line 58
    iput v8, v0, Lbmk;->c:I

    .line 59
    .line 60
    iget-char v4, v0, Lbmk;->d:C

    .line 61
    .line 62
    invoke-static {v4}, Lbmk;->b(C)B

    .line 63
    .line 64
    .line 65
    move-result v4

    .line 66
    :goto_1
    if-eqz v4, :cond_2

    .line 67
    .line 68
    if-eq v4, v7, :cond_1

    .line 69
    .line 70
    const/4 v5, 0x2

    .line 71
    if-eq v4, v5, :cond_1

    .line 72
    .line 73
    const/16 v5, 0x9

    .line 74
    .line 75
    if-eq v4, v5, :cond_4

    .line 76
    .line 77
    packed-switch v4, :pswitch_data_0

    .line 78
    .line 79
    .line 80
    goto :goto_2

    .line 81
    :pswitch_0
    add-int/lit8 v3, v3, -0x1

    .line 82
    .line 83
    move v2, p0

    .line 84
    goto :goto_3

    .line 85
    :pswitch_1
    add-int/lit8 v3, v3, 0x1

    .line 86
    .line 87
    move v2, v7

    .line 88
    goto :goto_3

    .line 89
    :pswitch_2
    add-int/lit8 v3, v3, 0x1

    .line 90
    .line 91
    move v2, v6

    .line 92
    goto :goto_3

    .line 93
    :cond_1
    if-nez v3, :cond_3

    .line 94
    .line 95
    goto :goto_5

    .line 96
    :cond_2
    if-eqz v3, :cond_6

    .line 97
    .line 98
    :cond_3
    :goto_2
    move v1, v3

    .line 99
    :cond_4
    :goto_3
    goto :goto_0

    .line 100
    :cond_5
    if-eqz v1, :cond_9

    .line 101
    .line 102
    if-nez v2, :cond_8

    .line 103
    .line 104
    :goto_4
    iget v2, v0, Lbmk;->c:I

    .line 105
    .line 106
    if-lez v2, :cond_9

    .line 107
    .line 108
    invoke-virtual {v0}, Lbmk;->a()B

    .line 109
    .line 110
    .line 111
    move-result v2

    .line 112
    packed-switch v2, :pswitch_data_1

    .line 113
    .line 114
    .line 115
    goto :goto_6

    .line 116
    :pswitch_3
    add-int/lit8 v3, v3, 0x1

    .line 117
    .line 118
    goto :goto_6

    .line 119
    :pswitch_4
    if-ne v1, v3, :cond_7

    .line 120
    .line 121
    :goto_5
    move p0, v7

    .line 122
    goto :goto_7

    .line 123
    :pswitch_5
    if-ne v1, v3, :cond_7

    .line 124
    .line 125
    :cond_6
    move p0, v6

    .line 126
    goto :goto_7

    .line 127
    :cond_7
    add-int/lit8 v3, v3, -0x1

    .line 128
    .line 129
    :goto_6
    goto :goto_4

    .line 130
    :cond_8
    move p0, v2

    .line 131
    :cond_9
    :goto_7
    return p0

    .line 132
    nop

    .line 133
    :pswitch_data_0
    .packed-switch 0xe
        :pswitch_2
        :pswitch_2
        :pswitch_1
        :pswitch_1
        :pswitch_0
    .end packed-switch

    .line 134
    .line 135
    .line 136
    .line 137
    .line 138
    .line 139
    .line 140
    .line 141
    .line 142
    .line 143
    .line 144
    .line 145
    .line 146
    .line 147
    :pswitch_data_1
    .packed-switch 0xe
        :pswitch_5
        :pswitch_5
        :pswitch_4
        :pswitch_4
        :pswitch_3
    .end packed-switch
.end method

.method public static b(Ljava/lang/CharSequence;)I
    .locals 7

    .line 1
    new-instance v0, Lbmk;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Lbmk;-><init>(Ljava/lang/CharSequence;)V

    .line 4
    .line 5
    .line 6
    iget p0, v0, Lbmk;->b:I

    .line 7
    .line 8
    iput p0, v0, Lbmk;->c:I

    .line 9
    .line 10
    const/4 p0, 0x0

    .line 11
    move v1, p0

    .line 12
    move v2, v1

    .line 13
    :goto_0
    iget v3, v0, Lbmk;->c:I

    .line 14
    .line 15
    if-lez v3, :cond_7

    .line 16
    .line 17
    invoke-virtual {v0}, Lbmk;->a()B

    .line 18
    .line 19
    .line 20
    move-result v3

    .line 21
    const/4 v4, -0x1

    .line 22
    if-eqz v3, :cond_3

    .line 23
    .line 24
    const/4 v5, 0x1

    .line 25
    if-eq v3, v5, :cond_1

    .line 26
    .line 27
    const/4 v6, 0x2

    .line 28
    if-eq v3, v6, :cond_1

    .line 29
    .line 30
    const/16 v6, 0x9

    .line 31
    .line 32
    if-eq v3, v6, :cond_6

    .line 33
    .line 34
    packed-switch v3, :pswitch_data_0

    .line 35
    .line 36
    .line 37
    if-nez v2, :cond_6

    .line 38
    .line 39
    goto :goto_2

    .line 40
    :pswitch_0
    add-int/lit8 v1, v1, 0x1

    .line 41
    .line 42
    goto :goto_3

    .line 43
    :pswitch_1
    if-ne v2, v1, :cond_0

    .line 44
    .line 45
    goto :goto_1

    .line 46
    :pswitch_2
    if-eq v2, v1, :cond_4

    .line 47
    .line 48
    :cond_0
    add-int/lit8 v1, v1, -0x1

    .line 49
    .line 50
    goto :goto_3

    .line 51
    :cond_1
    if-nez v1, :cond_2

    .line 52
    .line 53
    :goto_1
    move p0, v5

    .line 54
    goto :goto_4

    .line 55
    :cond_2
    if-nez v2, :cond_6

    .line 56
    .line 57
    goto :goto_2

    .line 58
    :cond_3
    if-nez v1, :cond_5

    .line 59
    .line 60
    :cond_4
    move p0, v4

    .line 61
    goto :goto_4

    .line 62
    :cond_5
    if-nez v2, :cond_6

    .line 63
    .line 64
    :goto_2
    move v2, v1

    .line 65
    :cond_6
    :goto_3
    goto :goto_0

    .line 66
    :cond_7
    :goto_4
    return p0

    .line 67
    :pswitch_data_0
    .packed-switch 0xe
        :pswitch_2
        :pswitch_2
        :pswitch_1
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public static c()Lbml;
    .locals 2

    .line 1
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Landroid/text/TextUtils;->getLayoutDirectionFromLocale(Ljava/util/Locale;)I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const/4 v1, 0x1

    .line 10
    if-ne v0, v1, :cond_0

    .line 11
    .line 12
    sget-object v0, Lbml;->d:Lbml;

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    sget-object v0, Lbml;->c:Lbml;

    .line 16
    .line 17
    :goto_0
    return-object v0
.end method


# virtual methods
.method public final d(Ljava/lang/CharSequence;)Z
    .locals 1

    .line 1
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget-object p0, p0, Lbml;->h:Lmoc;

    .line 6
    .line 7
    invoke-virtual {p0, p1, v0}, Lmoc;->a(Ljava/lang/CharSequence;I)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method
