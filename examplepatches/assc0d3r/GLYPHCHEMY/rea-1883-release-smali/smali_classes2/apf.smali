.class public final synthetic Lapf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loo;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lapf;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lapf;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 7

    .line 1
    iget v0, p0, Lapf;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_2

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_1

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_0

    .line 13
    .line 14
    check-cast p1, Ljava/lang/Void;

    .line 15
    .line 16
    iget-object p0, p0, Lapf;->a:Ljava/lang/Object;

    .line 17
    .line 18
    sget-object p1, Layt;->b:Layt;

    .line 19
    .line 20
    check-cast p0, Layo;

    .line 21
    .line 22
    invoke-virtual {p0, p1}, Layo;->c(Layt;)V

    .line 23
    .line 24
    .line 25
    const/4 p0, 0x0

    .line 26
    goto :goto_1

    .line 27
    :cond_0
    iget-object p0, p0, Lapf;->a:Ljava/lang/Object;

    .line 28
    .line 29
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    goto :goto_1

    .line 34
    :cond_1
    iget-object p0, p0, Lapf;->a:Ljava/lang/Object;

    .line 35
    .line 36
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_1

    .line 41
    :cond_2
    check-cast p1, Landroid/hardware/camera2/CaptureResult;

    .line 42
    .line 43
    iget-object p0, p0, Lapf;->a:Ljava/lang/Object;

    .line 44
    .line 45
    new-instance v0, Landroid/hardware/camera2/DngCreator;

    .line 46
    .line 47
    check-cast p0, Landroid/hardware/camera2/CameraCharacteristics;

    .line 48
    .line 49
    invoke-direct {v0, p0, p1}, Landroid/hardware/camera2/DngCreator;-><init>(Landroid/hardware/camera2/CameraCharacteristics;Landroid/hardware/camera2/CaptureResult;)V

    .line 50
    .line 51
    .line 52
    move-object p0, v0

    .line 53
    goto :goto_1

    .line 54
    :cond_3
    check-cast p1, Lant;

    .line 55
    .line 56
    invoke-interface {p1}, Lant;->d()F

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    iget-object p0, p0, Lapf;->a:Ljava/lang/Object;

    .line 61
    .line 62
    check-cast p0, Landroid/util/Range;

    .line 63
    .line 64
    invoke-virtual {p0}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    check-cast v1, Ljava/lang/Float;

    .line 69
    .line 70
    invoke-virtual {v1}, Ljava/lang/Float;->floatValue()F

    .line 71
    .line 72
    .line 73
    move-result v1

    .line 74
    invoke-virtual {p0}, Landroid/util/Range;->getLower()Ljava/lang/Comparable;

    .line 75
    .line 76
    .line 77
    move-result-object v2

    .line 78
    check-cast v2, Ljava/lang/Float;

    .line 79
    .line 80
    invoke-virtual {v2}, Ljava/lang/Float;->floatValue()F

    .line 81
    .line 82
    .line 83
    move-result v2

    .line 84
    invoke-interface {p1}, Lant;->d()F

    .line 85
    .line 86
    .line 87
    move-result p1

    .line 88
    invoke-virtual {p0}, Landroid/util/Range;->getLower()Ljava/lang/Comparable;

    .line 89
    .line 90
    .line 91
    move-result-object v3

    .line 92
    check-cast v3, Ljava/lang/Float;

    .line 93
    .line 94
    invoke-virtual {v3}, Ljava/lang/Float;->floatValue()F

    .line 95
    .line 96
    .line 97
    move-result v3

    .line 98
    invoke-virtual {p0}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    check-cast p0, Ljava/lang/Float;

    .line 103
    .line 104
    invoke-virtual {p0}, Ljava/lang/Float;->floatValue()F

    .line 105
    .line 106
    .line 107
    move-result p0

    .line 108
    cmpl-float v4, p0, v3

    .line 109
    .line 110
    const/4 v5, 0x0

    .line 111
    if-eqz v4, :cond_5

    .line 112
    .line 113
    cmpl-float v4, p1, p0

    .line 114
    .line 115
    const/high16 v6, 0x3f800000    # 1.0f

    .line 116
    .line 117
    if-nez v4, :cond_4

    .line 118
    .line 119
    move v5, v6

    .line 120
    goto :goto_0

    .line 121
    :cond_4
    cmpl-float v4, p1, v3

    .line 122
    .line 123
    if-eqz v4, :cond_5

    .line 124
    .line 125
    div-float p1, v6, p1

    .line 126
    .line 127
    div-float p0, v6, p0

    .line 128
    .line 129
    div-float/2addr v6, v3

    .line 130
    sub-float/2addr p1, v6

    .line 131
    sub-float/2addr p0, v6

    .line 132
    div-float v5, p1, p0

    .line 133
    .line 134
    :cond_5
    :goto_0
    new-instance p0, Lavk;

    .line 135
    .line 136
    invoke-direct {p0, v0, v1, v2, v5}, Lavk;-><init>(FFFF)V

    .line 137
    .line 138
    .line 139
    :goto_1
    return-object p0
.end method
