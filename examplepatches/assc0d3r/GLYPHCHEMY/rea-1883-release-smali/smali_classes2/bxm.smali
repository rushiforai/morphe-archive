.class public final Lbxm;
.super Landroid/text/style/ReplacementSpan;
.source "PG"


# instance fields
.field public final a:Lbxw;

.field public b:S

.field private final c:Landroid/graphics/Paint$FontMetricsInt;

.field private d:F

.field private e:Landroid/text/TextPaint;


# direct methods
.method public constructor <init>(Lbxw;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Landroid/text/style/ReplacementSpan;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/graphics/Paint$FontMetricsInt;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/graphics/Paint$FontMetricsInt;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lbxm;->c:Landroid/graphics/Paint$FontMetricsInt;

    .line 10
    .line 11
    const/4 v0, -0x1

    .line 12
    iput-short v0, p0, Lbxm;->b:S

    .line 13
    .line 14
    const/high16 v0, 0x3f800000    # 1.0f

    .line 15
    .line 16
    iput v0, p0, Lbxm;->d:F

    .line 17
    .line 18
    const-string v0, "rasterizer cannot be null"

    .line 19
    .line 20
    invoke-static {p1, v0}, Lbou;->n(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    iput-object p1, p0, Lbxm;->a:Lbxw;

    .line 24
    .line 25
    return-void
.end method


# virtual methods
.method public final draw(Landroid/graphics/Canvas;Ljava/lang/CharSequence;IIFIIILandroid/graphics/Paint;)V
    .locals 4

    .line 1
    instance-of v0, p2, Landroid/text/Spanned;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    if-eqz v0, :cond_4

    .line 6
    .line 7
    check-cast p2, Landroid/text/Spanned;

    .line 8
    .line 9
    const-class v0, Landroid/text/style/CharacterStyle;

    .line 10
    .line 11
    invoke-interface {p2, p3, p4, v0}, Landroid/text/Spanned;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p2

    .line 15
    check-cast p2, [Landroid/text/style/CharacterStyle;

    .line 16
    .line 17
    array-length p3, p2

    .line 18
    if-eqz p3, :cond_3

    .line 19
    .line 20
    const/4 p4, 0x0

    .line 21
    if-ne p3, v2, :cond_0

    .line 22
    .line 23
    aget-object v0, p2, p4

    .line 24
    .line 25
    if-eq v0, p0, :cond_3

    .line 26
    .line 27
    :cond_0
    iget-object v0, p0, Lbxm;->e:Landroid/text/TextPaint;

    .line 28
    .line 29
    if-nez v0, :cond_1

    .line 30
    .line 31
    new-instance v0, Landroid/text/TextPaint;

    .line 32
    .line 33
    invoke-direct {v0}, Landroid/text/TextPaint;-><init>()V

    .line 34
    .line 35
    .line 36
    iput-object v0, p0, Lbxm;->e:Landroid/text/TextPaint;

    .line 37
    .line 38
    :cond_1
    move-object v1, v0

    .line 39
    invoke-virtual {v1, p9}, Landroid/text/TextPaint;->set(Landroid/graphics/Paint;)V

    .line 40
    .line 41
    .line 42
    :goto_0
    if-ge p4, p3, :cond_5

    .line 43
    .line 44
    aget-object v0, p2, p4

    .line 45
    .line 46
    instance-of v3, v0, Landroid/text/style/MetricAffectingSpan;

    .line 47
    .line 48
    if-nez v3, :cond_2

    .line 49
    .line 50
    invoke-virtual {v0, v1}, Landroid/text/style/CharacterStyle;->updateDrawState(Landroid/text/TextPaint;)V

    .line 51
    .line 52
    .line 53
    :cond_2
    add-int/lit8 p4, p4, 0x1

    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_3
    instance-of p2, p9, Landroid/text/TextPaint;

    .line 57
    .line 58
    if-eqz p2, :cond_5

    .line 59
    .line 60
    move-object v1, p9

    .line 61
    check-cast v1, Landroid/text/TextPaint;

    .line 62
    .line 63
    goto :goto_1

    .line 64
    :cond_4
    instance-of p2, p9, Landroid/text/TextPaint;

    .line 65
    .line 66
    if-eqz p2, :cond_5

    .line 67
    .line 68
    move-object v1, p9

    .line 69
    check-cast v1, Landroid/text/TextPaint;

    .line 70
    .line 71
    :cond_5
    :goto_1
    if-eqz v1, :cond_6

    .line 72
    .line 73
    iget p2, v1, Landroid/text/TextPaint;->bgColor:I

    .line 74
    .line 75
    if-eqz p2, :cond_6

    .line 76
    .line 77
    iget-short p2, p0, Lbxm;->b:S

    .line 78
    .line 79
    int-to-float p2, p2

    .line 80
    add-float p4, p5, p2

    .line 81
    .line 82
    int-to-float p3, p6

    .line 83
    int-to-float p2, p8

    .line 84
    invoke-virtual {v1}, Landroid/text/TextPaint;->getColor()I

    .line 85
    .line 86
    .line 87
    move-result p8

    .line 88
    invoke-virtual {v1}, Landroid/text/TextPaint;->getStyle()Landroid/graphics/Paint$Style;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    iget p6, v1, Landroid/text/TextPaint;->bgColor:I

    .line 93
    .line 94
    invoke-virtual {v1, p6}, Landroid/text/TextPaint;->setColor(I)V

    .line 95
    .line 96
    .line 97
    sget-object p6, Landroid/graphics/Paint$Style;->FILL:Landroid/graphics/Paint$Style;

    .line 98
    .line 99
    invoke-virtual {v1, p6}, Landroid/text/TextPaint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 100
    .line 101
    .line 102
    move p6, p5

    .line 103
    move p5, p2

    .line 104
    move p2, p6

    .line 105
    move-object p6, v1

    .line 106
    invoke-virtual/range {p1 .. p6}, Landroid/graphics/Canvas;->drawRect(FFFFLandroid/graphics/Paint;)V

    .line 107
    .line 108
    .line 109
    invoke-virtual {p6, v0}, Landroid/text/TextPaint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 110
    .line 111
    .line 112
    invoke-virtual {p6, p8}, Landroid/text/TextPaint;->setColor(I)V

    .line 113
    .line 114
    .line 115
    goto :goto_2

    .line 116
    :cond_6
    move p2, p5

    .line 117
    move-object p6, v1

    .line 118
    :goto_2
    invoke-static {}, Lbxj;->b()Lbxj;

    .line 119
    .line 120
    .line 121
    iget-object p0, p0, Lbxm;->a:Lbxw;

    .line 122
    .line 123
    int-to-float p5, p7

    .line 124
    if-nez p6, :cond_7

    .line 125
    .line 126
    move-object p6, p9

    .line 127
    :cond_7
    iget-object p3, p0, Lbxw;->b:Lbxt;

    .line 128
    .line 129
    iget-object p4, p3, Lbxt;->b:Landroid/graphics/Typeface;

    .line 130
    .line 131
    invoke-virtual {p6}, Landroid/graphics/Paint;->getTypeface()Landroid/graphics/Typeface;

    .line 132
    .line 133
    .line 134
    move-result-object p7

    .line 135
    invoke-virtual {p6, p4}, Landroid/graphics/Paint;->setTypeface(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;

    .line 136
    .line 137
    .line 138
    iget p0, p0, Lbxw;->a:I

    .line 139
    .line 140
    shl-int/2addr p0, v2

    .line 141
    iget-object p3, p3, Lbxt;->a:[C

    .line 142
    .line 143
    move p4, p2

    .line 144
    move p2, p0

    .line 145
    move-object p0, p1

    .line 146
    move-object p1, p3

    .line 147
    const/4 p3, 0x2

    .line 148
    invoke-virtual/range {p0 .. p6}, Landroid/graphics/Canvas;->drawText([CIIFFLandroid/graphics/Paint;)V

    .line 149
    .line 150
    .line 151
    invoke-virtual {p6, p7}, Landroid/graphics/Paint;->setTypeface(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;

    .line 152
    .line 153
    .line 154
    return-void
.end method

.method public final getSize(Landroid/graphics/Paint;Ljava/lang/CharSequence;IILandroid/graphics/Paint$FontMetricsInt;)I
    .locals 0

    .line 1
    iget-object p2, p0, Lbxm;->c:Landroid/graphics/Paint$FontMetricsInt;

    .line 2
    .line 3
    invoke-virtual {p1, p2}, Landroid/graphics/Paint;->getFontMetricsInt(Landroid/graphics/Paint$FontMetricsInt;)I

    .line 4
    .line 5
    .line 6
    iget p1, p2, Landroid/graphics/Paint$FontMetricsInt;->descent:I

    .line 7
    .line 8
    iget p3, p2, Landroid/graphics/Paint$FontMetricsInt;->ascent:I

    .line 9
    .line 10
    sub-int/2addr p1, p3

    .line 11
    invoke-static {p1}, Ljava/lang/Math;->abs(I)I

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    int-to-float p1, p1

    .line 16
    iget-object p3, p0, Lbxm;->a:Lbxw;

    .line 17
    .line 18
    invoke-virtual {p3}, Lbxw;->d()I

    .line 19
    .line 20
    .line 21
    move-result p4

    .line 22
    int-to-float p4, p4

    .line 23
    div-float/2addr p1, p4

    .line 24
    iput p1, p0, Lbxm;->d:F

    .line 25
    .line 26
    invoke-virtual {p3}, Lbxw;->d()I

    .line 27
    .line 28
    .line 29
    invoke-virtual {p3}, Lbxw;->g()Labqk;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    const/16 p3, 0xc

    .line 34
    .line 35
    invoke-virtual {p1, p3}, Labqk;->d(I)I

    .line 36
    .line 37
    .line 38
    move-result p3

    .line 39
    if-eqz p3, :cond_0

    .line 40
    .line 41
    iget-object p4, p1, Labqk;->b:Ljava/lang/Object;

    .line 42
    .line 43
    iget p1, p1, Labqk;->a:I

    .line 44
    .line 45
    add-int/2addr p3, p1

    .line 46
    check-cast p4, Ljava/nio/ByteBuffer;

    .line 47
    .line 48
    invoke-virtual {p4, p3}, Ljava/nio/ByteBuffer;->getShort(I)S

    .line 49
    .line 50
    .line 51
    move-result p1

    .line 52
    goto :goto_0

    .line 53
    :cond_0
    const/4 p1, 0x0

    .line 54
    :goto_0
    iget p3, p0, Lbxm;->d:F

    .line 55
    .line 56
    int-to-float p1, p1

    .line 57
    mul-float/2addr p1, p3

    .line 58
    float-to-int p1, p1

    .line 59
    int-to-short p1, p1

    .line 60
    iput-short p1, p0, Lbxm;->b:S

    .line 61
    .line 62
    if-eqz p5, :cond_1

    .line 63
    .line 64
    iget p1, p2, Landroid/graphics/Paint$FontMetricsInt;->ascent:I

    .line 65
    .line 66
    iput p1, p5, Landroid/graphics/Paint$FontMetricsInt;->ascent:I

    .line 67
    .line 68
    iget p1, p2, Landroid/graphics/Paint$FontMetricsInt;->descent:I

    .line 69
    .line 70
    iput p1, p5, Landroid/graphics/Paint$FontMetricsInt;->descent:I

    .line 71
    .line 72
    iget p1, p2, Landroid/graphics/Paint$FontMetricsInt;->top:I

    .line 73
    .line 74
    iput p1, p5, Landroid/graphics/Paint$FontMetricsInt;->top:I

    .line 75
    .line 76
    iget p1, p2, Landroid/graphics/Paint$FontMetricsInt;->bottom:I

    .line 77
    .line 78
    iput p1, p5, Landroid/graphics/Paint$FontMetricsInt;->bottom:I

    .line 79
    .line 80
    :cond_1
    iget-short p0, p0, Lbxm;->b:S

    .line 81
    .line 82
    return p0
.end method
