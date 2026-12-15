.class public final Lj$/time/format/j;
.super Ljava/lang/Object;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Lj$/time/format/e;


# static fields
.field public static final d:[Ljava/lang/String;

.field public static final e:Lj$/time/format/j;

.field public static final f:Lj$/time/format/j;


# instance fields
.field public final a:Ljava/lang/String;

.field public final b:I

.field public final c:I


# direct methods
.method static constructor <clinit>()V
    .locals 23

    .line 1
    const-string v21, "+Hmmss"

    .line 2
    .line 3
    const-string v22, "+H:mm:ss"

    .line 4
    .line 5
    const-string v1, "+HH"

    .line 6
    .line 7
    const-string v2, "+HHmm"

    .line 8
    .line 9
    const-string v3, "+HH:mm"

    .line 10
    .line 11
    const-string v4, "+HHMM"

    .line 12
    .line 13
    const-string v5, "+HH:MM"

    .line 14
    .line 15
    const-string v6, "+HHMMss"

    .line 16
    .line 17
    const-string v7, "+HH:MM:ss"

    .line 18
    .line 19
    const-string v8, "+HHMMSS"

    .line 20
    .line 21
    const-string v9, "+HH:MM:SS"

    .line 22
    .line 23
    const-string v10, "+HHmmss"

    .line 24
    .line 25
    const-string v11, "+HH:mm:ss"

    .line 26
    .line 27
    const-string v12, "+H"

    .line 28
    .line 29
    const-string v13, "+Hmm"

    .line 30
    .line 31
    const-string v14, "+H:mm"

    .line 32
    .line 33
    const-string v15, "+HMM"

    .line 34
    .line 35
    const-string v16, "+H:MM"

    .line 36
    .line 37
    const-string v17, "+HMMss"

    .line 38
    .line 39
    const-string v18, "+H:MM:ss"

    .line 40
    .line 41
    const-string v19, "+HMMSS"

    .line 42
    .line 43
    const-string v20, "+H:MM:SS"

    .line 44
    .line 45
    filled-new-array/range {v1 .. v22}, [Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    sput-object v0, Lj$/time/format/j;->d:[Ljava/lang/String;

    .line 50
    .line 51
    new-instance v0, Lj$/time/format/j;

    .line 52
    .line 53
    const-string v1, "Z"

    .line 54
    .line 55
    const-string v2, "+HH:MM:ss"

    .line 56
    .line 57
    invoke-direct {v0, v2, v1}, Lj$/time/format/j;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    sput-object v0, Lj$/time/format/j;->e:Lj$/time/format/j;

    .line 61
    .line 62
    new-instance v0, Lj$/time/format/j;

    .line 63
    .line 64
    const-string v1, "0"

    .line 65
    .line 66
    invoke-direct {v0, v2, v1}, Lj$/time/format/j;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    sput-object v0, Lj$/time/format/j;->f:Lj$/time/format/j;

    .line 70
    .line 71
    return-void
.end method

.method public constructor <init>(Ljava/lang/String;Ljava/lang/String;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const-string v0, "pattern"

    .line 5
    .line 6
    invoke-static {p1, v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    const-string v0, "noOffsetText"

    .line 10
    .line 11
    invoke-static {p2, v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    :goto_0
    const/16 v1, 0x16

    .line 16
    .line 17
    if-ge v0, v1, :cond_1

    .line 18
    .line 19
    sget-object v1, Lj$/time/format/j;->d:[Ljava/lang/String;

    .line 20
    .line 21
    aget-object v1, v1, v0

    .line 22
    .line 23
    invoke-virtual {v1, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    if-eqz v1, :cond_0

    .line 28
    .line 29
    iput v0, p0, Lj$/time/format/j;->b:I

    .line 30
    .line 31
    rem-int/lit8 v0, v0, 0xb

    .line 32
    .line 33
    iput v0, p0, Lj$/time/format/j;->c:I

    .line 34
    .line 35
    iput-object p2, p0, Lj$/time/format/j;->a:Ljava/lang/String;

    .line 36
    .line 37
    return-void

    .line 38
    :cond_0
    add-int/lit8 v0, v0, 0x1

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 42
    .line 43
    new-instance p2, Ljava/lang/StringBuilder;

    .line 44
    .line 45
    const-string v0, "Invalid zone offset pattern: "

    .line 46
    .line 47
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 51
    .line 52
    .line 53
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    throw p0
.end method

.method public static a(ZILjava/lang/StringBuilder;)V
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    const-string p0, ":"

    .line 4
    .line 5
    goto :goto_0

    .line 6
    :cond_0
    const-string p0, ""

    .line 7
    .line 8
    :goto_0
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 9
    .line 10
    .line 11
    div-int/lit8 p0, p1, 0xa

    .line 12
    .line 13
    add-int/lit8 p0, p0, 0x30

    .line 14
    .line 15
    int-to-char p0, p0

    .line 16
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 17
    .line 18
    .line 19
    rem-int/lit8 p1, p1, 0xa

    .line 20
    .line 21
    add-int/lit8 p1, p1, 0x30

    .line 22
    .line 23
    int-to-char p0, p1

    .line 24
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 25
    .line 26
    .line 27
    return-void
.end method

.method public static b(Ljava/lang/CharSequence;ZI[I)Z
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    aget v1, p3, v0

    .line 3
    .line 4
    const/4 v2, 0x1

    .line 5
    if-ltz v1, :cond_1

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    if-eq p2, v2, :cond_0

    .line 10
    .line 11
    add-int/lit8 p1, v1, 0x1

    .line 12
    .line 13
    invoke-interface {p0}, Ljava/lang/CharSequence;->length()I

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    if-gt p1, v3, :cond_2

    .line 18
    .line 19
    invoke-interface {p0, v1}, Ljava/lang/CharSequence;->charAt(I)C

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    const/16 v3, 0x3a

    .line 24
    .line 25
    if-ne v1, v3, :cond_2

    .line 26
    .line 27
    move v1, p1

    .line 28
    :cond_0
    add-int/lit8 p1, v1, 0x2

    .line 29
    .line 30
    invoke-interface {p0}, Ljava/lang/CharSequence;->length()I

    .line 31
    .line 32
    .line 33
    move-result v3

    .line 34
    if-gt p1, v3, :cond_2

    .line 35
    .line 36
    add-int/lit8 v3, v1, 0x1

    .line 37
    .line 38
    invoke-interface {p0, v1}, Ljava/lang/CharSequence;->charAt(I)C

    .line 39
    .line 40
    .line 41
    move-result v1

    .line 42
    invoke-interface {p0, v3}, Ljava/lang/CharSequence;->charAt(I)C

    .line 43
    .line 44
    .line 45
    move-result p0

    .line 46
    const/16 v3, 0x30

    .line 47
    .line 48
    if-lt v1, v3, :cond_2

    .line 49
    .line 50
    const/16 v4, 0x39

    .line 51
    .line 52
    if-gt v1, v4, :cond_2

    .line 53
    .line 54
    if-lt p0, v3, :cond_2

    .line 55
    .line 56
    if-gt p0, v4, :cond_2

    .line 57
    .line 58
    sub-int/2addr v1, v3

    .line 59
    mul-int/lit8 v1, v1, 0xa

    .line 60
    .line 61
    sub-int/2addr p0, v3

    .line 62
    add-int/2addr p0, v1

    .line 63
    if-ltz p0, :cond_2

    .line 64
    .line 65
    const/16 v1, 0x3b

    .line 66
    .line 67
    if-gt p0, v1, :cond_2

    .line 68
    .line 69
    aput p0, p3, p2

    .line 70
    .line 71
    aput p1, p3, v0

    .line 72
    .line 73
    :cond_1
    move v0, v2

    .line 74
    :cond_2
    return v0
.end method

.method public static c(Ljava/lang/CharSequence;Z[I)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eqz p1, :cond_0

    .line 3
    .line 4
    const/4 p1, 0x0

    .line 5
    invoke-static {p0, p1, v0, p2}, Lj$/time/format/j;->b(Ljava/lang/CharSequence;ZI[I)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-nez p0, :cond_1

    .line 10
    .line 11
    aget p0, p2, p1

    .line 12
    .line 13
    not-int p0, p0

    .line 14
    aput p0, p2, p1

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p1, 0x2

    .line 18
    invoke-static {p0, v0, p1, p2}, Lj$/time/format/j;->e(Ljava/lang/CharSequence;II[I)V

    .line 19
    .line 20
    .line 21
    :cond_1
    :goto_0
    return-void
.end method

.method public static d(Ljava/lang/CharSequence;ZZ[I)V
    .locals 1

    .line 1
    const/4 v0, 0x2

    .line 2
    invoke-static {p0, p1, v0, p3}, Lj$/time/format/j;->b(Ljava/lang/CharSequence;ZI[I)Z

    .line 3
    .line 4
    .line 5
    move-result p0

    .line 6
    if-nez p0, :cond_0

    .line 7
    .line 8
    if-eqz p2, :cond_0

    .line 9
    .line 10
    const/4 p0, 0x0

    .line 11
    aget p1, p3, p0

    .line 12
    .line 13
    not-int p1, p1

    .line 14
    aput p1, p3, p0

    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public static e(Ljava/lang/CharSequence;II[I)V
    .locals 9

    const/4 v0, 0x0

    .line 1
    aget v1, p3, v0

    .line 2
    new-array v2, p2, [C

    move v3, v0

    move v4, v3

    :goto_0
    const/16 v5, 0x30

    if-ge v3, p2, :cond_0

    add-int/lit8 v6, v1, 0x1

    .line 3
    invoke-interface {p0}, Ljava/lang/CharSequence;->length()I

    move-result v7

    if-gt v6, v7, :cond_0

    .line 4
    invoke-interface {p0, v1}, Ljava/lang/CharSequence;->charAt(I)C

    move-result v7

    if-lt v7, v5, :cond_0

    const/16 v8, 0x39

    if-gt v7, v8, :cond_0

    .line 5
    aput-char v7, v2, v3

    add-int/lit8 v4, v4, 0x1

    add-int/lit8 v3, v3, 0x1

    move v1, v6

    goto :goto_0

    :cond_0
    if-ge v4, p1, :cond_1

    .line 6
    aget p0, p3, v0

    not-int p0, p0

    aput p0, p3, v0

    return-void

    :cond_1
    const/4 p0, 0x4

    const/4 p1, 0x3

    const/4 p2, 0x2

    const/4 v3, 0x1

    packed-switch v4, :pswitch_data_0

    goto/16 :goto_1

    .line 7
    :pswitch_0
    aget-char v4, v2, v0

    sub-int/2addr v4, v5

    mul-int/lit8 v4, v4, 0xa

    aget-char v6, v2, v3

    sub-int/2addr v6, v5

    add-int/2addr v6, v4

    aput v6, p3, v3

    .line 8
    aget-char v3, v2, p2

    sub-int/2addr v3, v5

    mul-int/lit8 v3, v3, 0xa

    aget-char v4, v2, p1

    sub-int/2addr v4, v5

    add-int/2addr v4, v3

    aput v4, p3, p2

    .line 9
    aget-char p0, v2, p0

    sub-int/2addr p0, v5

    mul-int/lit8 p0, p0, 0xa

    const/4 p2, 0x5

    aget-char p2, v2, p2

    sub-int/2addr p2, v5

    add-int/2addr p2, p0

    aput p2, p3, p1

    goto :goto_1

    .line 10
    :pswitch_1
    aget-char v4, v2, v0

    sub-int/2addr v4, v5

    aput v4, p3, v3

    .line 11
    aget-char v3, v2, v3

    sub-int/2addr v3, v5

    mul-int/lit8 v3, v3, 0xa

    aget-char v4, v2, p2

    sub-int/2addr v4, v5

    add-int/2addr v4, v3

    aput v4, p3, p2

    .line 12
    aget-char p2, v2, p1

    sub-int/2addr p2, v5

    mul-int/lit8 p2, p2, 0xa

    aget-char p0, v2, p0

    sub-int/2addr p0, v5

    add-int/2addr p0, p2

    aput p0, p3, p1

    goto :goto_1

    .line 13
    :pswitch_2
    aget-char p0, v2, v0

    sub-int/2addr p0, v5

    mul-int/lit8 p0, p0, 0xa

    aget-char v4, v2, v3

    sub-int/2addr v4, v5

    add-int/2addr v4, p0

    aput v4, p3, v3

    .line 14
    aget-char p0, v2, p2

    sub-int/2addr p0, v5

    mul-int/lit8 p0, p0, 0xa

    aget-char p1, v2, p1

    sub-int/2addr p1, v5

    add-int/2addr p1, p0

    aput p1, p3, p2

    goto :goto_1

    .line 15
    :pswitch_3
    aget-char p0, v2, v0

    sub-int/2addr p0, v5

    aput p0, p3, v3

    .line 16
    aget-char p0, v2, v3

    sub-int/2addr p0, v5

    mul-int/lit8 p0, p0, 0xa

    aget-char p1, v2, p2

    sub-int/2addr p1, v5

    add-int/2addr p1, p0

    aput p1, p3, p2

    goto :goto_1

    .line 17
    :pswitch_4
    aget-char p0, v2, v0

    sub-int/2addr p0, v5

    mul-int/lit8 p0, p0, 0xa

    aget-char p1, v2, v3

    sub-int/2addr p1, v5

    add-int/2addr p1, p0

    aput p1, p3, v3

    goto :goto_1

    .line 18
    :pswitch_5
    aget-char p0, v2, v0

    sub-int/2addr p0, v5

    aput p0, p3, v3

    .line 19
    :goto_1
    aput v1, p3, v0

    return-void

    nop

    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method


# virtual methods
.method public final h(Lj$/time/format/x;Ljava/lang/StringBuilder;)Z
    .locals 8

    .line 1
    sget-object v0, Lj$/time/temporal/a;->OFFSET_SECONDS:Lj$/time/temporal/a;

    .line 2
    .line 3
    invoke-virtual {p1, v0}, Lj$/time/format/x;->a(Lj$/time/temporal/m;)Ljava/lang/Long;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    const/4 v0, 0x0

    .line 8
    if-eqz p1, :cond_c

    .line 9
    .line 10
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 11
    .line 12
    .line 13
    move-result-wide v1

    .line 14
    invoke-static {v1, v2}, Lj$/com/android/tools/r8/c;->B(J)I

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    const/4 v1, 0x1

    .line 19
    iget-object v2, p0, Lj$/time/format/j;->a:Ljava/lang/String;

    .line 20
    .line 21
    if-nez p1, :cond_0

    .line 22
    .line 23
    invoke-virtual {p2, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 24
    .line 25
    .line 26
    goto/16 :goto_3

    .line 27
    .line 28
    :cond_0
    div-int/lit16 v3, p1, 0xe10

    .line 29
    .line 30
    rem-int/lit8 v3, v3, 0x64

    .line 31
    .line 32
    invoke-static {v3}, Ljava/lang/Math;->abs(I)I

    .line 33
    .line 34
    .line 35
    move-result v3

    .line 36
    div-int/lit8 v4, p1, 0x3c

    .line 37
    .line 38
    rem-int/lit8 v4, v4, 0x3c

    .line 39
    .line 40
    invoke-static {v4}, Ljava/lang/Math;->abs(I)I

    .line 41
    .line 42
    .line 43
    move-result v4

    .line 44
    rem-int/lit8 v5, p1, 0x3c

    .line 45
    .line 46
    invoke-static {v5}, Ljava/lang/Math;->abs(I)I

    .line 47
    .line 48
    .line 49
    move-result v5

    .line 50
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->length()I

    .line 51
    .line 52
    .line 53
    move-result v6

    .line 54
    if-gez p1, :cond_1

    .line 55
    .line 56
    const-string p1, "-"

    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_1
    const-string p1, "+"

    .line 60
    .line 61
    :goto_0
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 62
    .line 63
    .line 64
    iget p1, p0, Lj$/time/format/j;->b:I

    .line 65
    .line 66
    const/16 v7, 0xb

    .line 67
    .line 68
    if-lt p1, v7, :cond_2

    .line 69
    .line 70
    const/16 p1, 0xa

    .line 71
    .line 72
    if-lt v3, p1, :cond_3

    .line 73
    .line 74
    :cond_2
    invoke-static {v0, v3, p2}, Lj$/time/format/j;->a(ZILjava/lang/StringBuilder;)V

    .line 75
    .line 76
    .line 77
    goto :goto_1

    .line 78
    :cond_3
    add-int/lit8 p1, v3, 0x30

    .line 79
    .line 80
    int-to-char p1, p1

    .line 81
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 82
    .line 83
    .line 84
    :goto_1
    const/4 p1, 0x3

    .line 85
    const/16 v7, 0x8

    .line 86
    .line 87
    iget p0, p0, Lj$/time/format/j;->c:I

    .line 88
    .line 89
    if-lt p0, p1, :cond_4

    .line 90
    .line 91
    if-le p0, v7, :cond_6

    .line 92
    .line 93
    :cond_4
    const/16 p1, 0x9

    .line 94
    .line 95
    if-lt p0, p1, :cond_5

    .line 96
    .line 97
    if-gtz v5, :cond_6

    .line 98
    .line 99
    :cond_5
    if-lt p0, v1, :cond_a

    .line 100
    .line 101
    if-lez v4, :cond_a

    .line 102
    .line 103
    :cond_6
    if-lez p0, :cond_7

    .line 104
    .line 105
    rem-int/lit8 p1, p0, 0x2

    .line 106
    .line 107
    if-nez p1, :cond_7

    .line 108
    .line 109
    move p1, v1

    .line 110
    goto :goto_2

    .line 111
    :cond_7
    move p1, v0

    .line 112
    :goto_2
    invoke-static {p1, v4, p2}, Lj$/time/format/j;->a(ZILjava/lang/StringBuilder;)V

    .line 113
    .line 114
    .line 115
    add-int/2addr v3, v4

    .line 116
    const/4 p1, 0x7

    .line 117
    if-eq p0, p1, :cond_8

    .line 118
    .line 119
    if-eq p0, v7, :cond_8

    .line 120
    .line 121
    const/4 p1, 0x5

    .line 122
    if-lt p0, p1, :cond_a

    .line 123
    .line 124
    if-lez v5, :cond_a

    .line 125
    .line 126
    :cond_8
    if-lez p0, :cond_9

    .line 127
    .line 128
    rem-int/lit8 p0, p0, 0x2

    .line 129
    .line 130
    if-nez p0, :cond_9

    .line 131
    .line 132
    move v0, v1

    .line 133
    :cond_9
    invoke-static {v0, v5, p2}, Lj$/time/format/j;->a(ZILjava/lang/StringBuilder;)V

    .line 134
    .line 135
    .line 136
    add-int/2addr v3, v5

    .line 137
    :cond_a
    if-nez v3, :cond_b

    .line 138
    .line 139
    invoke-virtual {p2, v6}, Ljava/lang/StringBuilder;->setLength(I)V

    .line 140
    .line 141
    .line 142
    invoke-virtual {p2, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 143
    .line 144
    .line 145
    :cond_b
    :goto_3
    move v0, v1

    .line 146
    :cond_c
    return v0
.end method

.method public final i(Lj$/time/format/v;Ljava/lang/CharSequence;I)I
    .locals 14

    .line 1
    move/from16 v4, p3

    .line 2
    .line 3
    invoke-interface/range {p2 .. p2}, Ljava/lang/CharSequence;->length()I

    .line 4
    .line 5
    .line 6
    move-result v6

    .line 7
    iget-object v3, p0, Lj$/time/format/j;->a:Ljava/lang/String;

    .line 8
    .line 9
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    .line 10
    .line 11
    .line 12
    move-result v5

    .line 13
    if-nez v5, :cond_1

    .line 14
    .line 15
    if-ne v4, v6, :cond_0

    .line 16
    .line 17
    sget-object v1, Lj$/time/temporal/a;->OFFSET_SECONDS:Lj$/time/temporal/a;

    .line 18
    .line 19
    const-wide/16 v2, 0x0

    .line 20
    .line 21
    move/from16 v5, p3

    .line 22
    .line 23
    move-object v0, p1

    .line 24
    invoke-virtual/range {v0 .. v5}, Lj$/time/format/v;->f(Lj$/time/temporal/m;JII)I

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    return p0

    .line 29
    :cond_0
    move-object/from16 v1, p2

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_1
    if-eq v4, v6, :cond_11

    .line 33
    .line 34
    const/4 v4, 0x0

    .line 35
    move-object v0, p1

    .line 36
    move-object/from16 v1, p2

    .line 37
    .line 38
    move/from16 v2, p3

    .line 39
    .line 40
    invoke-virtual/range {v0 .. v5}, Lj$/time/format/v;->g(Ljava/lang/CharSequence;ILjava/lang/CharSequence;II)Z

    .line 41
    .line 42
    .line 43
    move-result v3

    .line 44
    if-eqz v3, :cond_2

    .line 45
    .line 46
    sget-object v1, Lj$/time/temporal/a;->OFFSET_SECONDS:Lj$/time/temporal/a;

    .line 47
    .line 48
    const-wide/16 v2, 0x0

    .line 49
    .line 50
    add-int v5, p3, v5

    .line 51
    .line 52
    move-object v0, p1

    .line 53
    move/from16 v4, p3

    .line 54
    .line 55
    invoke-virtual/range {v0 .. v5}, Lj$/time/format/v;->f(Lj$/time/temporal/m;JII)I

    .line 56
    .line 57
    .line 58
    move-result p0

    .line 59
    return p0

    .line 60
    :cond_2
    :goto_0
    invoke-interface/range {p2 .. p3}, Ljava/lang/CharSequence;->charAt(I)C

    .line 61
    .line 62
    .line 63
    move-result v0

    .line 64
    const/16 v2, 0x2b

    .line 65
    .line 66
    const/16 v3, 0x2d

    .line 67
    .line 68
    if-eq v0, v2, :cond_3

    .line 69
    .line 70
    if-eq v0, v3, :cond_3

    .line 71
    .line 72
    move p0, v5

    .line 73
    goto/16 :goto_7

    .line 74
    .line 75
    :cond_3
    const/4 v2, 0x1

    .line 76
    if-ne v0, v3, :cond_4

    .line 77
    .line 78
    const/4 v0, -0x1

    .line 79
    goto :goto_1

    .line 80
    :cond_4
    move v0, v2

    .line 81
    :goto_1
    const/4 v3, 0x2

    .line 82
    const/4 v4, 0x0

    .line 83
    iget v7, p0, Lj$/time/format/j;->c:I

    .line 84
    .line 85
    if-lez v7, :cond_5

    .line 86
    .line 87
    rem-int/2addr v7, v3

    .line 88
    if-nez v7, :cond_5

    .line 89
    .line 90
    move v7, v2

    .line 91
    goto :goto_2

    .line 92
    :cond_5
    move v7, v4

    .line 93
    :goto_2
    const/16 v8, 0xb

    .line 94
    .line 95
    iget p0, p0, Lj$/time/format/j;->b:I

    .line 96
    .line 97
    if-ge p0, v8, :cond_6

    .line 98
    .line 99
    move v9, v2

    .line 100
    goto :goto_3

    .line 101
    :cond_6
    move v9, v4

    .line 102
    :goto_3
    const/4 v10, 0x4

    .line 103
    new-array v11, v10, [I

    .line 104
    .line 105
    add-int/lit8 v12, p3, 0x1

    .line 106
    .line 107
    aput v12, v11, v4

    .line 108
    .line 109
    iget-boolean v13, p1, Lj$/time/format/v;->c:Z

    .line 110
    .line 111
    if-nez v13, :cond_c

    .line 112
    .line 113
    const/16 v13, 0x3a

    .line 114
    .line 115
    if-eqz v9, :cond_9

    .line 116
    .line 117
    if-nez v7, :cond_8

    .line 118
    .line 119
    if-nez p0, :cond_7

    .line 120
    .line 121
    add-int/lit8 p0, p3, 0x3

    .line 122
    .line 123
    if-le v6, p0, :cond_7

    .line 124
    .line 125
    invoke-interface {v1, p0}, Ljava/lang/CharSequence;->charAt(I)C

    .line 126
    .line 127
    .line 128
    move-result p0

    .line 129
    if-eq p0, v13, :cond_8

    .line 130
    .line 131
    :cond_7
    const/16 p0, 0x9

    .line 132
    .line 133
    goto :goto_5

    .line 134
    :cond_8
    const/16 p0, 0xa

    .line 135
    .line 136
    goto :goto_4

    .line 137
    :cond_9
    if-nez v7, :cond_b

    .line 138
    .line 139
    if-ne p0, v8, :cond_a

    .line 140
    .line 141
    add-int/lit8 p0, p3, 0x3

    .line 142
    .line 143
    if-le v6, p0, :cond_a

    .line 144
    .line 145
    add-int/lit8 v6, p3, 0x2

    .line 146
    .line 147
    invoke-interface {v1, v6}, Ljava/lang/CharSequence;->charAt(I)C

    .line 148
    .line 149
    .line 150
    move-result v6

    .line 151
    if-eq v6, v13, :cond_b

    .line 152
    .line 153
    invoke-interface {v1, p0}, Ljava/lang/CharSequence;->charAt(I)C

    .line 154
    .line 155
    .line 156
    move-result p0

    .line 157
    if-eq p0, v13, :cond_b

    .line 158
    .line 159
    :cond_a
    const/16 p0, 0x14

    .line 160
    .line 161
    goto :goto_5

    .line 162
    :cond_b
    const/16 p0, 0x15

    .line 163
    .line 164
    :goto_4
    move v7, v2

    .line 165
    :cond_c
    :goto_5
    const/4 v6, 0x6

    .line 166
    const/4 v8, 0x3

    .line 167
    packed-switch p0, :pswitch_data_0

    .line 168
    .line 169
    .line 170
    goto :goto_6

    .line 171
    :pswitch_0
    invoke-static {v1, v2, v6, v11}, Lj$/time/format/j;->e(Ljava/lang/CharSequence;II[I)V

    .line 172
    .line 173
    .line 174
    goto :goto_6

    .line 175
    :pswitch_1
    const/4 p0, 0x5

    .line 176
    invoke-static {v1, p0, v6, v11}, Lj$/time/format/j;->e(Ljava/lang/CharSequence;II[I)V

    .line 177
    .line 178
    .line 179
    goto :goto_6

    .line 180
    :pswitch_2
    invoke-static {v1, v8, v6, v11}, Lj$/time/format/j;->e(Ljava/lang/CharSequence;II[I)V

    .line 181
    .line 182
    .line 183
    goto :goto_6

    .line 184
    :pswitch_3
    invoke-static {v1, v8, v10, v11}, Lj$/time/format/j;->e(Ljava/lang/CharSequence;II[I)V

    .line 185
    .line 186
    .line 187
    goto :goto_6

    .line 188
    :pswitch_4
    invoke-static {v1, v2, v10, v11}, Lj$/time/format/j;->e(Ljava/lang/CharSequence;II[I)V

    .line 189
    .line 190
    .line 191
    goto :goto_6

    .line 192
    :pswitch_5
    invoke-static {v1, v9, v11}, Lj$/time/format/j;->c(Ljava/lang/CharSequence;Z[I)V

    .line 193
    .line 194
    .line 195
    invoke-static {v1, v7, v3, v11}, Lj$/time/format/j;->b(Ljava/lang/CharSequence;ZI[I)Z

    .line 196
    .line 197
    .line 198
    move-result p0

    .line 199
    if-eqz p0, :cond_d

    .line 200
    .line 201
    invoke-static {v1, v7, v8, v11}, Lj$/time/format/j;->b(Ljava/lang/CharSequence;ZI[I)Z

    .line 202
    .line 203
    .line 204
    goto :goto_6

    .line 205
    :pswitch_6
    invoke-static {v1, v9, v11}, Lj$/time/format/j;->c(Ljava/lang/CharSequence;Z[I)V

    .line 206
    .line 207
    .line 208
    invoke-static {v1, v7, v2, v11}, Lj$/time/format/j;->d(Ljava/lang/CharSequence;ZZ[I)V

    .line 209
    .line 210
    .line 211
    invoke-static {v1, v7, v8, v11}, Lj$/time/format/j;->b(Ljava/lang/CharSequence;ZI[I)Z

    .line 212
    .line 213
    .line 214
    move-result p0

    .line 215
    if-nez p0, :cond_d

    .line 216
    .line 217
    aget p0, v11, v4

    .line 218
    .line 219
    not-int p0, p0

    .line 220
    aput p0, v11, v4

    .line 221
    .line 222
    goto :goto_6

    .line 223
    :pswitch_7
    invoke-static {v1, v9, v11}, Lj$/time/format/j;->c(Ljava/lang/CharSequence;Z[I)V

    .line 224
    .line 225
    .line 226
    invoke-static {v1, v7, v2, v11}, Lj$/time/format/j;->d(Ljava/lang/CharSequence;ZZ[I)V

    .line 227
    .line 228
    .line 229
    invoke-static {v1, v7, v8, v11}, Lj$/time/format/j;->b(Ljava/lang/CharSequence;ZI[I)Z

    .line 230
    .line 231
    .line 232
    goto :goto_6

    .line 233
    :pswitch_8
    invoke-static {v1, v9, v11}, Lj$/time/format/j;->c(Ljava/lang/CharSequence;Z[I)V

    .line 234
    .line 235
    .line 236
    invoke-static {v1, v7, v2, v11}, Lj$/time/format/j;->d(Ljava/lang/CharSequence;ZZ[I)V

    .line 237
    .line 238
    .line 239
    goto :goto_6

    .line 240
    :pswitch_9
    invoke-static {v1, v9, v11}, Lj$/time/format/j;->c(Ljava/lang/CharSequence;Z[I)V

    .line 241
    .line 242
    .line 243
    invoke-static {v1, v7, v4, v11}, Lj$/time/format/j;->d(Ljava/lang/CharSequence;ZZ[I)V

    .line 244
    .line 245
    .line 246
    goto :goto_6

    .line 247
    :pswitch_a
    invoke-static {v1, v9, v11}, Lj$/time/format/j;->c(Ljava/lang/CharSequence;Z[I)V

    .line 248
    .line 249
    .line 250
    :cond_d
    :goto_6
    move p0, v5

    .line 251
    aget v5, v11, v4

    .line 252
    .line 253
    if-lez v5, :cond_f

    .line 254
    .line 255
    aget p0, v11, v2

    .line 256
    .line 257
    const/16 v1, 0x17

    .line 258
    .line 259
    if-gt p0, v1, :cond_e

    .line 260
    .line 261
    aget v1, v11, v3

    .line 262
    .line 263
    const/16 v2, 0x3b

    .line 264
    .line 265
    if-gt v1, v2, :cond_e

    .line 266
    .line 267
    aget v3, v11, v8

    .line 268
    .line 269
    if-gt v3, v2, :cond_e

    .line 270
    .line 271
    int-to-long v6, v0

    .line 272
    int-to-long v8, p0

    .line 273
    const-wide/16 v10, 0xe10

    .line 274
    .line 275
    mul-long/2addr v8, v10

    .line 276
    int-to-long v0, v1

    .line 277
    const-wide/16 v10, 0x3c

    .line 278
    .line 279
    mul-long/2addr v0, v10

    .line 280
    add-long/2addr v0, v8

    .line 281
    int-to-long v2, v3

    .line 282
    add-long/2addr v0, v2

    .line 283
    mul-long v2, v0, v6

    .line 284
    .line 285
    sget-object v1, Lj$/time/temporal/a;->OFFSET_SECONDS:Lj$/time/temporal/a;

    .line 286
    .line 287
    move-object v0, p1

    .line 288
    move/from16 v4, p3

    .line 289
    .line 290
    invoke-virtual/range {v0 .. v5}, Lj$/time/format/v;->f(Lj$/time/temporal/m;JII)I

    .line 291
    .line 292
    .line 293
    move-result p0

    .line 294
    goto :goto_8

    .line 295
    :cond_e
    const-string p0, "Value out of range: Hour[0-23], Minute[0-59], Second[0-59]"

    .line 296
    .line 297
    invoke-static {p0}, Lj$/time/f;->h(Ljava/lang/String;)V

    .line 298
    .line 299
    .line 300
    move p0, v4

    .line 301
    goto :goto_8

    .line 302
    :cond_f
    :goto_7
    if-nez p0, :cond_10

    .line 303
    .line 304
    sget-object v1, Lj$/time/temporal/a;->OFFSET_SECONDS:Lj$/time/temporal/a;

    .line 305
    .line 306
    const-wide/16 v2, 0x0

    .line 307
    .line 308
    move/from16 v5, p3

    .line 309
    .line 310
    move-object v0, p1

    .line 311
    move/from16 v4, p3

    .line 312
    .line 313
    invoke-virtual/range {v0 .. v5}, Lj$/time/format/v;->f(Lj$/time/temporal/m;JII)I

    .line 314
    .line 315
    .line 316
    move-result p0

    .line 317
    goto :goto_8

    .line 318
    :cond_10
    move/from16 v4, p3

    .line 319
    .line 320
    :cond_11
    not-int p0, v4

    .line 321
    :goto_8
    return p0

    .line 322
    nop

    .line 323
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_a
        :pswitch_9
        :pswitch_9
        :pswitch_8
        :pswitch_8
        :pswitch_7
        :pswitch_7
        :pswitch_6
        :pswitch_6
        :pswitch_5
        :pswitch_5
        :pswitch_a
        :pswitch_4
        :pswitch_9
        :pswitch_3
        :pswitch_8
        :pswitch_2
        :pswitch_7
        :pswitch_1
        :pswitch_6
        :pswitch_0
        :pswitch_5
    .end packed-switch
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    const-string v0, "\'"

    .line 2
    .line 3
    const-string v1, "\'\'"

    .line 4
    .line 5
    iget-object v2, p0, Lj$/time/format/j;->a:Ljava/lang/String;

    .line 6
    .line 7
    invoke-virtual {v2, v0, v1}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    sget-object v1, Lj$/time/format/j;->d:[Ljava/lang/String;

    .line 12
    .line 13
    iget p0, p0, Lj$/time/format/j;->b:I

    .line 14
    .line 15
    aget-object p0, v1, p0

    .line 16
    .line 17
    new-instance v1, Ljava/lang/StringBuilder;

    .line 18
    .line 19
    const-string v2, "Offset("

    .line 20
    .line 21
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 25
    .line 26
    .line 27
    const-string p0, ",\'"

    .line 28
    .line 29
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 30
    .line 31
    .line 32
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 33
    .line 34
    .line 35
    const-string p0, "\')"

    .line 36
    .line 37
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 38
    .line 39
    .line 40
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    return-object p0
.end method
