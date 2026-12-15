.class public final Lohx;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final c:Lxhg;


# instance fields
.field public final a:Landroid/text/TextPaint;

.field public final b:Lwsj;

.field private final d:F

.field private final e:Lwsj;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/emoji/renderer/UnicodeRenderableChecker"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lohx;->c:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/text/TextPaint;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/text/TextPaint;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lohx;->a:Landroid/text/TextPaint;

    .line 10
    .line 11
    const/high16 v1, 0x41200000    # 10.0f

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Landroid/text/TextPaint;->setTextSize(F)V

    .line 14
    .line 15
    .line 16
    const/4 v1, -0x1

    .line 17
    invoke-virtual {v0, v1}, Landroid/text/TextPaint;->setColor(I)V

    .line 18
    .line 19
    .line 20
    sget-object v1, Landroid/graphics/Paint$Align;->CENTER:Landroid/graphics/Paint$Align;

    .line 21
    .line 22
    invoke-virtual {v0, v1}, Landroid/text/TextPaint;->setTextAlign(Landroid/graphics/Paint$Align;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v0}, Landroid/text/TextPaint;->descent()F

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    invoke-virtual {v0}, Landroid/text/TextPaint;->ascent()F

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    add-float/2addr v1, v0

    .line 34
    const/high16 v0, 0x40000000    # 2.0f

    .line 35
    .line 36
    div-float/2addr v1, v0

    .line 37
    const/high16 v0, 0x40a00000    # 5.0f

    .line 38
    .line 39
    sub-float/2addr v0, v1

    .line 40
    iput v0, p0, Lohx;->d:F

    .line 41
    .line 42
    new-instance v0, Lfds;

    .line 43
    .line 44
    const/16 v1, 0xc

    .line 45
    .line 46
    invoke-direct {v0, v1}, Lfds;-><init>(I)V

    .line 47
    .line 48
    .line 49
    invoke-static {v0}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    iput-object v0, p0, Lohx;->b:Lwsj;

    .line 54
    .line 55
    new-instance v0, Lkrq;

    .line 56
    .line 57
    const/4 v1, 0x4

    .line 58
    invoke-direct {v0, p0, v1}, Lkrq;-><init>(Ljava/lang/Object;I)V

    .line 59
    .line 60
    .line 61
    invoke-static {v0}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    iput-object v0, p0, Lohx;->e:Lwsj;

    .line 66
    .line 67
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;)Z
    .locals 3

    .line 1
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lohx;->c:Lxhg;

    .line 8
    .line 9
    sget-object p1, Lood;->a:Lood;

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    const/16 p1, 0x40

    .line 16
    .line 17
    const-string v0, "UnicodeRenderableChecker.java"

    .line 18
    .line 19
    const-string v1, "com/google/android/libraries/inputmethod/emoji/renderer/UnicodeRenderableChecker"

    .line 20
    .line 21
    const-string v2, "hasGlyph"

    .line 22
    .line 23
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lxhd;

    .line 28
    .line 29
    const-string p1, "Empty value"

    .line 30
    .line 31
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    const/4 p0, 0x0

    .line 35
    goto :goto_0

    .line 36
    :cond_0
    iget-object p0, p0, Lohx;->a:Landroid/text/TextPaint;

    .line 37
    .line 38
    invoke-virtual {p0, p1}, Landroid/text/TextPaint;->hasGlyph(Ljava/lang/String;)Z

    .line 39
    .line 40
    .line 41
    move-result p0

    .line 42
    :goto_0
    return p0
.end method

.method public final b(Ljava/lang/String;Lohs;)Z
    .locals 2

    .line 1
    sget-object v0, Lohu;->instance:Lohu;

    .line 2
    .line 3
    invoke-virtual {v0}, Lohu;->i()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Lohx;->a(Ljava/lang/String;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    invoke-virtual {p2}, Lohs;->a()I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    iget-object p2, v0, Lohu;->j:Lohr;

    .line 19
    .line 20
    invoke-interface {p2, p1, p0}, Lohr;->c(Ljava/lang/String;I)Z

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    :goto_0
    return p0
.end method

.method public final c(Ljava/lang/CharSequence;)[I
    .locals 11

    .line 1
    iget-object v0, p0, Lohx;->e:Lwsj;

    .line 2
    .line 3
    const/16 v1, 0x64

    .line 4
    .line 5
    new-array v2, v1, [I

    .line 6
    .line 7
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    check-cast v1, Landroid/graphics/Canvas;

    .line 12
    .line 13
    const/high16 v3, -0x1000000

    .line 14
    .line 15
    invoke-virtual {v1, v3}, Landroid/graphics/Canvas;->drawColor(I)V

    .line 16
    .line 17
    .line 18
    new-instance v5, Landroid/text/TextPaint;

    .line 19
    .line 20
    iget-object v1, p0, Lohx;->a:Landroid/text/TextPaint;

    .line 21
    .line 22
    invoke-direct {v5, v1}, Landroid/text/TextPaint;-><init>(Landroid/graphics/Paint;)V

    .line 23
    .line 24
    .line 25
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    sget-object v3, Lslv;->a:Lxaf;

    .line 30
    .line 31
    if-eqz v1, :cond_0

    .line 32
    .line 33
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 34
    .line 35
    .line 36
    move-result v3

    .line 37
    const/4 v4, 0x2

    .line 38
    if-ne v3, v4, :cond_0

    .line 39
    .line 40
    const/4 v3, 0x0

    .line 41
    invoke-virtual {v1, v3}, Ljava/lang/String;->codePointAt(I)I

    .line 42
    .line 43
    .line 44
    move-result v1

    .line 45
    const v3, 0xfe000

    .line 46
    .line 47
    .line 48
    if-lt v1, v3, :cond_0

    .line 49
    .line 50
    const v3, 0xfeea0

    .line 51
    .line 52
    .line 53
    if-gt v1, v3, :cond_0

    .line 54
    .line 55
    new-instance v3, Landroid/text/StaticLayout;

    .line 56
    .line 57
    sget-object v7, Landroid/text/Layout$Alignment;->ALIGN_NORMAL:Landroid/text/Layout$Alignment;

    .line 58
    .line 59
    const/4 v9, 0x0

    .line 60
    const/4 v10, 0x0

    .line 61
    const/16 v6, 0xa

    .line 62
    .line 63
    const/high16 v8, 0x3f800000    # 1.0f

    .line 64
    .line 65
    move-object v4, p1

    .line 66
    invoke-direct/range {v3 .. v10}, Landroid/text/StaticLayout;-><init>(Ljava/lang/CharSequence;Landroid/text/TextPaint;ILandroid/text/Layout$Alignment;FFZ)V

    .line 67
    .line 68
    .line 69
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object p1

    .line 73
    check-cast p1, Landroid/graphics/Canvas;

    .line 74
    .line 75
    invoke-virtual {v3, p1}, Landroid/text/StaticLayout;->draw(Landroid/graphics/Canvas;)V

    .line 76
    .line 77
    .line 78
    goto :goto_0

    .line 79
    :cond_0
    move-object v4, p1

    .line 80
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    move-object v3, p1

    .line 85
    check-cast v3, Landroid/graphics/Canvas;

    .line 86
    .line 87
    invoke-interface {v4}, Ljava/lang/CharSequence;->length()I

    .line 88
    .line 89
    .line 90
    move-result v6

    .line 91
    const/high16 v7, 0x40a00000    # 5.0f

    .line 92
    .line 93
    iget v8, p0, Lohx;->d:F

    .line 94
    .line 95
    move-object v9, v5

    .line 96
    const/4 v5, 0x0

    .line 97
    invoke-virtual/range {v3 .. v9}, Landroid/graphics/Canvas;->drawText(Ljava/lang/CharSequence;IIFFLandroid/graphics/Paint;)V

    .line 98
    .line 99
    .line 100
    :goto_0
    iget-object p0, p0, Lohx;->b:Lwsj;

    .line 101
    .line 102
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    move-object v1, p0

    .line 107
    check-cast v1, Landroid/graphics/Bitmap;

    .line 108
    .line 109
    const/4 v6, 0x0

    .line 110
    const/16 v4, 0xa

    .line 111
    .line 112
    const/4 v3, 0x0

    .line 113
    const/4 v5, 0x0

    .line 114
    move v7, v4

    .line 115
    move v8, v4

    .line 116
    invoke-virtual/range {v1 .. v8}, Landroid/graphics/Bitmap;->getPixels([IIIIIII)V

    .line 117
    .line 118
    .line 119
    return-object v2
.end method
