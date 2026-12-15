.class public final Lrun;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/theme/inflater/property/PropertyUtil"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lrun;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method static a(Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;
    .locals 3

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    instance-of v0, p0, Lrvi;

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    check-cast p0, Lrvi;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_1
    instance-of v0, p0, Lrtk;

    .line 13
    .line 14
    if-eqz v0, :cond_2

    .line 15
    .line 16
    check-cast p0, Lrtk;

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_2
    instance-of v0, p0, Landroid/graphics/drawable/RippleDrawable;

    .line 20
    .line 21
    if-eqz v0, :cond_3

    .line 22
    .line 23
    check-cast p0, Landroid/graphics/drawable/RippleDrawable;

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_3
    instance-of v0, p0, Landroid/graphics/drawable/DrawableWrapper;

    .line 27
    .line 28
    if-eqz v0, :cond_4

    .line 29
    .line 30
    check-cast p0, Landroid/graphics/drawable/DrawableWrapper;

    .line 31
    .line 32
    invoke-virtual {p0}, Landroid/graphics/drawable/DrawableWrapper;->getDrawable()Landroid/graphics/drawable/Drawable;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    invoke-static {p0}, Lrun;->a(Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :cond_4
    instance-of v0, p0, Landroid/graphics/drawable/LayerDrawable;

    .line 42
    .line 43
    if-eqz v0, :cond_6

    .line 44
    .line 45
    move-object v0, p0

    .line 46
    check-cast v0, Landroid/graphics/drawable/LayerDrawable;

    .line 47
    .line 48
    invoke-virtual {v0}, Landroid/graphics/drawable/LayerDrawable;->getNumberOfLayers()I

    .line 49
    .line 50
    .line 51
    move-result v1

    .line 52
    const/4 v2, 0x1

    .line 53
    if-ne v1, v2, :cond_5

    .line 54
    .line 55
    const/4 p0, 0x0

    .line 56
    invoke-virtual {v0, p0}, Landroid/graphics/drawable/LayerDrawable;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    invoke-static {p0}, Lrun;->a(Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    goto :goto_0

    .line 65
    :cond_5
    const/high16 v1, 0x1020000

    .line 66
    .line 67
    invoke-virtual {v0, v1}, Landroid/graphics/drawable/LayerDrawable;->findDrawableByLayerId(I)Landroid/graphics/drawable/Drawable;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    if-eqz v0, :cond_6

    .line 72
    .line 73
    invoke-static {v0}, Lrun;->a(Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    :cond_6
    :goto_0
    return-object p0
.end method

.method public static b(Lruk;)Lruk;
    .locals 6

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    goto :goto_1

    .line 5
    :cond_0
    invoke-virtual {p0}, Lruk;->d()Lrwr;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    const v1, 0x10100a7

    .line 10
    .line 11
    .line 12
    invoke-virtual {p0, v1}, Lruk;->e(I)Lrwr;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    const v2, 0x1010367

    .line 17
    .line 18
    .line 19
    invoke-virtual {p0, v2}, Lruk;->e(I)Lrwr;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    if-eqz v0, :cond_3

    .line 24
    .line 25
    if-eqz v1, :cond_3

    .line 26
    .line 27
    if-nez v2, :cond_3

    .line 28
    .line 29
    iget v0, v0, Lrwr;->e:I

    .line 30
    .line 31
    iget v1, v1, Lrwr;->e:I

    .line 32
    .line 33
    invoke-static {v0}, Landroid/graphics/Color;->alpha(I)I

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    const v3, 0xffffff

    .line 38
    .line 39
    .line 40
    if-nez v2, :cond_1

    .line 41
    .line 42
    sget v0, Lbky;->a:I

    .line 43
    .line 44
    and-int v0, v1, v3

    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_1
    invoke-static {v1}, Landroid/graphics/Color;->alpha(I)I

    .line 48
    .line 49
    .line 50
    move-result v2

    .line 51
    if-nez v2, :cond_2

    .line 52
    .line 53
    sget v1, Lbky;->a:I

    .line 54
    .line 55
    and-int v1, v0, v3

    .line 56
    .line 57
    :cond_2
    :goto_0
    sget v2, Lbky;->a:I

    .line 58
    .line 59
    const v2, 0x3f2aaaab

    .line 60
    .line 61
    .line 62
    invoke-static {v0, v1, v2}, Lrfl;->R(IIF)I

    .line 63
    .line 64
    .line 65
    move-result v0

    .line 66
    new-instance v1, Lrig;

    .line 67
    .line 68
    sget-object v2, Lrvl;->a:Lomh;

    .line 69
    .line 70
    sget-object v2, Lrwr;->c:Lrwr;

    .line 71
    .line 72
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 73
    .line 74
    .line 75
    move-result-object v2

    .line 76
    invoke-virtual {v2}, Laawz;->O()V

    .line 77
    .line 78
    .line 79
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 80
    .line 81
    check-cast v3, Lrwr;

    .line 82
    .line 83
    iget v4, v3, Lrwr;->d:I

    .line 84
    .line 85
    const/4 v5, 0x1

    .line 86
    or-int/2addr v4, v5

    .line 87
    iput v4, v3, Lrwr;->d:I

    .line 88
    .line 89
    iput v0, v3, Lrwr;->e:I

    .line 90
    .line 91
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    check-cast v0, Lrwr;

    .line 96
    .line 97
    sget-object v2, Lruk;->e:[I

    .line 98
    .line 99
    invoke-direct {v1, v0, v2}, Lrig;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 100
    .line 101
    .line 102
    new-array v0, v5, [Ljava/lang/Object;

    .line 103
    .line 104
    const/4 v2, 0x0

    .line 105
    aput-object v1, v0, v2

    .line 106
    .line 107
    invoke-static {v0, v5}, Lxku;->y([Ljava/lang/Object;I)V

    .line 108
    .line 109
    .line 110
    new-instance v1, Lxed;

    .line 111
    .line 112
    invoke-direct {v1, v0, v5}, Lxed;-><init>([Ljava/lang/Object;I)V

    .line 113
    .line 114
    .line 115
    invoke-static {p0, v1}, Lruk;->b(Lruk;Ljava/util/List;)Lruk;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    :cond_3
    :goto_1
    return-object p0
.end method

.method public static c(Landroid/util/SparseArray;Lrws;)Lrwr;
    .locals 0

    .line 1
    iget p1, p1, Lrws;->aw:I

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lruk;

    .line 8
    .line 9
    if-nez p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    invoke-virtual {p0}, Lruk;->d()Lrwr;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    :goto_0
    return-object p0
.end method

.method public static d(Landroid/util/SparseArray;Lrws;)Z
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lrwr;->f:Ljava/lang/String;

    .line 8
    .line 9
    const-string p1, "none"

    .line 10
    .line 11
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-nez p0, :cond_0

    .line 16
    .line 17
    const/4 p0, 0x1

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x0

    .line 20
    :goto_0
    return p0
.end method
