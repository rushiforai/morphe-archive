.class public final Lptk;
.super Ldtk;
.source "PG"


# static fields
.field static final a:Landroid/graphics/Rect;


# instance fields
.field public final b:Landroid/graphics/Rect;

.field public final c:I

.field public final d:I

.field public final e:I

.field public final f:I

.field public final g:I

.field public final h:I

.field public final i:F

.field public final j:I

.field public final k:I

.field public final l:I

.field public final m:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Landroid/graphics/Rect;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1, v1, v1, v1}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lptk;->a:Landroid/graphics/Rect;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/graphics/Rect;IIIIIIFIIII)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ldtk;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lptk;->b:Landroid/graphics/Rect;

    .line 5
    .line 6
    iput p2, p0, Lptk;->c:I

    .line 7
    .line 8
    iput p3, p0, Lptk;->d:I

    .line 9
    .line 10
    iput p4, p0, Lptk;->e:I

    .line 11
    .line 12
    iput p5, p0, Lptk;->f:I

    .line 13
    .line 14
    iput p6, p0, Lptk;->g:I

    .line 15
    .line 16
    iput p7, p0, Lptk;->h:I

    .line 17
    .line 18
    iput p8, p0, Lptk;->i:F

    .line 19
    .line 20
    iput p9, p0, Lptk;->j:I

    .line 21
    .line 22
    iput p10, p0, Lptk;->k:I

    .line 23
    .line 24
    iput p11, p0, Lptk;->l:I

    .line 25
    .line 26
    iput p12, p0, Lptk;->m:I

    .line 27
    .line 28
    return-void
.end method

.method public static a()Lpqw;
    .locals 3

    .line 1
    new-instance v0, Lpqw;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-virtual {v0, v1}, Lpqw;->i(I)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {v0, v1}, Lpqw;->d(I)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0, v1}, Lpqw;->j(I)V

    .line 14
    .line 15
    .line 16
    const/high16 v2, 0x3f800000    # 1.0f

    .line 17
    .line 18
    invoke-virtual {v0, v2}, Lpqw;->b(F)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {v0, v1}, Lpqw;->c(I)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {v0, v1}, Lpqw;->f(I)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {v0, v1}, Lpqw;->g(I)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {v0, v1}, Lpqw;->h(I)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {v0, v1}, Lpqw;->k(I)V

    .line 34
    .line 35
    .line 36
    return-object v0
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    instance-of v0, p1, Lptk;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Lptk;

    .line 7
    .line 8
    iget v0, p0, Lptk;->c:I

    .line 9
    .line 10
    iget v2, p1, Lptk;->c:I

    .line 11
    .line 12
    if-ne v0, v2, :cond_0

    .line 13
    .line 14
    iget v0, p0, Lptk;->d:I

    .line 15
    .line 16
    iget v2, p1, Lptk;->d:I

    .line 17
    .line 18
    if-ne v0, v2, :cond_0

    .line 19
    .line 20
    iget v0, p0, Lptk;->e:I

    .line 21
    .line 22
    iget v2, p1, Lptk;->e:I

    .line 23
    .line 24
    if-ne v0, v2, :cond_0

    .line 25
    .line 26
    iget v0, p0, Lptk;->f:I

    .line 27
    .line 28
    iget v2, p1, Lptk;->f:I

    .line 29
    .line 30
    if-ne v0, v2, :cond_0

    .line 31
    .line 32
    iget v0, p0, Lptk;->g:I

    .line 33
    .line 34
    iget v2, p1, Lptk;->g:I

    .line 35
    .line 36
    if-ne v0, v2, :cond_0

    .line 37
    .line 38
    iget v0, p0, Lptk;->h:I

    .line 39
    .line 40
    iget v2, p1, Lptk;->h:I

    .line 41
    .line 42
    if-ne v0, v2, :cond_0

    .line 43
    .line 44
    iget v0, p0, Lptk;->j:I

    .line 45
    .line 46
    iget v2, p1, Lptk;->j:I

    .line 47
    .line 48
    if-ne v0, v2, :cond_0

    .line 49
    .line 50
    iget v0, p0, Lptk;->k:I

    .line 51
    .line 52
    iget v2, p1, Lptk;->k:I

    .line 53
    .line 54
    if-ne v0, v2, :cond_0

    .line 55
    .line 56
    iget v0, p0, Lptk;->l:I

    .line 57
    .line 58
    iget v2, p1, Lptk;->l:I

    .line 59
    .line 60
    if-ne v0, v2, :cond_0

    .line 61
    .line 62
    iget v0, p0, Lptk;->m:I

    .line 63
    .line 64
    iget v2, p1, Lptk;->m:I

    .line 65
    .line 66
    if-ne v0, v2, :cond_0

    .line 67
    .line 68
    iget v0, p0, Lptk;->i:F

    .line 69
    .line 70
    iget v2, p1, Lptk;->i:F

    .line 71
    .line 72
    invoke-static {v0, v2}, Ljava/lang/Float;->compare(FF)I

    .line 73
    .line 74
    .line 75
    move-result v0

    .line 76
    if-nez v0, :cond_0

    .line 77
    .line 78
    iget-object p0, p0, Lptk;->b:Landroid/graphics/Rect;

    .line 79
    .line 80
    iget-object p1, p1, Lptk;->b:Landroid/graphics/Rect;

    .line 81
    .line 82
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 83
    .line 84
    .line 85
    move-result p0

    .line 86
    if-eqz p0, :cond_0

    .line 87
    .line 88
    const/4 v1, 0x1

    .line 89
    :cond_0
    return v1
.end method

.method public final hashCode()I
    .locals 3

    .line 1
    iget v0, p0, Lptk;->c:I

    .line 2
    .line 3
    mul-int/lit8 v0, v0, 0x1f

    .line 4
    .line 5
    iget v1, p0, Lptk;->d:I

    .line 6
    .line 7
    add-int/2addr v0, v1

    .line 8
    mul-int/lit8 v0, v0, 0x1f

    .line 9
    .line 10
    iget v1, p0, Lptk;->e:I

    .line 11
    .line 12
    add-int/2addr v0, v1

    .line 13
    mul-int/lit8 v0, v0, 0x1f

    .line 14
    .line 15
    iget v1, p0, Lptk;->f:I

    .line 16
    .line 17
    add-int/2addr v0, v1

    .line 18
    mul-int/lit8 v0, v0, 0x1f

    .line 19
    .line 20
    iget v1, p0, Lptk;->g:I

    .line 21
    .line 22
    add-int/2addr v0, v1

    .line 23
    mul-int/lit8 v0, v0, 0x1f

    .line 24
    .line 25
    iget v1, p0, Lptk;->h:I

    .line 26
    .line 27
    add-int/2addr v0, v1

    .line 28
    mul-int/lit8 v0, v0, 0x1f

    .line 29
    .line 30
    iget v1, p0, Lptk;->j:I

    .line 31
    .line 32
    add-int/2addr v0, v1

    .line 33
    mul-int/lit8 v0, v0, 0x1f

    .line 34
    .line 35
    iget v1, p0, Lptk;->k:I

    .line 36
    .line 37
    add-int/2addr v0, v1

    .line 38
    mul-int/lit8 v0, v0, 0x1f

    .line 39
    .line 40
    iget v1, p0, Lptk;->l:I

    .line 41
    .line 42
    add-int/2addr v0, v1

    .line 43
    mul-int/lit8 v0, v0, 0x1f

    .line 44
    .line 45
    iget v1, p0, Lptk;->i:F

    .line 46
    .line 47
    iget v2, p0, Lptk;->m:I

    .line 48
    .line 49
    add-int/2addr v0, v2

    .line 50
    mul-int/lit8 v0, v0, 0x1f

    .line 51
    .line 52
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 53
    .line 54
    .line 55
    move-result v1

    .line 56
    add-int/2addr v0, v1

    .line 57
    iget-object p0, p0, Lptk;->b:Landroid/graphics/Rect;

    .line 58
    .line 59
    mul-int/lit8 v0, v0, 0x1f

    .line 60
    .line 61
    invoke-static {p0}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 62
    .line 63
    .line 64
    move-result p0

    .line 65
    add-int/2addr v0, p0

    .line 66
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 5

    .line 1
    iget-object v0, p0, Lptk;->b:Landroid/graphics/Rect;

    .line 2
    .line 3
    iget v1, p0, Lptk;->c:I

    .line 4
    .line 5
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    const/16 v2, 0xc

    .line 10
    .line 11
    new-array v2, v2, [Ljava/lang/Object;

    .line 12
    .line 13
    const/4 v3, 0x1

    .line 14
    aput-object v1, v2, v3

    .line 15
    .line 16
    iget v1, p0, Lptk;->d:I

    .line 17
    .line 18
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    const/4 v3, 0x2

    .line 23
    aput-object v1, v2, v3

    .line 24
    .line 25
    iget v1, p0, Lptk;->e:I

    .line 26
    .line 27
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    const/4 v3, 0x3

    .line 32
    aput-object v1, v2, v3

    .line 33
    .line 34
    iget v1, p0, Lptk;->f:I

    .line 35
    .line 36
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    const/4 v3, 0x4

    .line 41
    aput-object v1, v2, v3

    .line 42
    .line 43
    iget v1, p0, Lptk;->g:I

    .line 44
    .line 45
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    const/4 v3, 0x5

    .line 50
    aput-object v1, v2, v3

    .line 51
    .line 52
    iget v1, p0, Lptk;->h:I

    .line 53
    .line 54
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    const/4 v3, 0x6

    .line 59
    aput-object v1, v2, v3

    .line 60
    .line 61
    iget v1, p0, Lptk;->i:F

    .line 62
    .line 63
    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 64
    .line 65
    .line 66
    move-result-object v1

    .line 67
    const/4 v3, 0x7

    .line 68
    aput-object v1, v2, v3

    .line 69
    .line 70
    iget v1, p0, Lptk;->j:I

    .line 71
    .line 72
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 73
    .line 74
    .line 75
    move-result-object v1

    .line 76
    const/16 v3, 0x8

    .line 77
    .line 78
    aput-object v1, v2, v3

    .line 79
    .line 80
    iget v1, p0, Lptk;->k:I

    .line 81
    .line 82
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 83
    .line 84
    .line 85
    move-result-object v1

    .line 86
    const/16 v3, 0x9

    .line 87
    .line 88
    aput-object v1, v2, v3

    .line 89
    .line 90
    iget v1, p0, Lptk;->l:I

    .line 91
    .line 92
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 93
    .line 94
    .line 95
    move-result-object v1

    .line 96
    const/16 v3, 0xa

    .line 97
    .line 98
    aput-object v1, v2, v3

    .line 99
    .line 100
    iget p0, p0, Lptk;->m:I

    .line 101
    .line 102
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    const/4 v1, 0x0

    .line 107
    aput-object v0, v2, v1

    .line 108
    .line 109
    const/16 v0, 0xb

    .line 110
    .line 111
    aput-object p0, v2, v0

    .line 112
    .line 113
    const-string p0, "windowBounds;keyboardWidthDefault;keyboardMinWidth;keyboardMaxWidth;keyboardLeftDistanceDefault;keyboardRightDistanceDefault;keyboardPaddingBottomDefault;keyboardBodyHolderViewScaleDefault;keyboardInputAreaWidthDefault;keyboardMinInputAreaWidth;keyboardMinLeftDistance;keyboardMinRightDistance"

    .line 114
    .line 115
    const-string v0, ";"

    .line 116
    .line 117
    invoke-virtual {p0, v0}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    new-instance v0, Ljava/lang/StringBuilder;

    .line 122
    .line 123
    const-string v3, "ptk["

    .line 124
    .line 125
    invoke-direct {v0, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    :goto_0
    array-length v3, p0

    .line 129
    if-ge v1, v3, :cond_1

    .line 130
    .line 131
    aget-object v4, p0, v1

    .line 132
    .line 133
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 134
    .line 135
    .line 136
    const/16 v4, 0x3d

    .line 137
    .line 138
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 139
    .line 140
    .line 141
    aget-object v4, v2, v1

    .line 142
    .line 143
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 144
    .line 145
    .line 146
    add-int/lit8 v3, v3, -0x1

    .line 147
    .line 148
    if-eq v1, v3, :cond_0

    .line 149
    .line 150
    const-string v3, ", "

    .line 151
    .line 152
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 153
    .line 154
    .line 155
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 156
    .line 157
    goto :goto_0

    .line 158
    :cond_1
    const/16 p0, 0x5d

    .line 159
    .line 160
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 161
    .line 162
    .line 163
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 164
    .line 165
    .line 166
    move-result-object p0

    .line 167
    return-object p0
.end method
