.class final Lruv;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Lrri;

.field private final c:Ljava/lang/String;

.field private final d:I

.field private final e:I

.field private final f:Landroid/graphics/Shader$TileMode;

.field private final g:I

.field private final h:F

.field private final i:I

.field private final j:I

.field private final k:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/theme/inflater/property/ScaleBitmapDrawableCreator"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lruv;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method private constructor <init>(Lrri;Ljava/lang/String;IILandroid/graphics/Shader$TileMode;IFIIZ)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput p6, p0, Lruv;->g:I

    iput p7, p0, Lruv;->h:F

    const/4 p6, 0x0

    const-string p7, "<init>"

    const-string v0, "com/google/android/libraries/inputmethod/theme/inflater/property/ScaleBitmapDrawableCreator"

    const-string v1, "ScaleBitmapDrawableCreator.java"

    if-gez p8, :cond_0

    sget-object v2, Lruv;->a:Lxhg;

    invoke-virtual {v2}, Lxgw;->c()Lxhu;

    move-result-object v2

    check-cast v2, Lxhd;

    const/16 v3, 0x61

    invoke-interface {v2, v0, p7, v3, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v2

    check-cast v2, Lxhd;

    const-string v3, "width should be >= 0, but is: %d"

    invoke-interface {v2, v3, p8}, Lxhd;->u(Ljava/lang/String;I)V

    move p8, p6

    :cond_0
    if-gez p9, :cond_1

    sget-object v2, Lruv;->a:Lxhg;

    invoke-virtual {v2}, Lxgw;->c()Lxhu;

    move-result-object v2

    .line 2
    check-cast v2, Lxhd;

    const/16 v3, 0x65

    invoke-interface {v2, v0, p7, v3, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object p7

    check-cast p7, Lxhd;

    const-string v0, "height should be >= 0, but is: %d"

    invoke-interface {p7, v0, p9}, Lxhd;->u(Ljava/lang/String;I)V

    move p9, p6

    :cond_1
    iput-object p1, p0, Lruv;->b:Lrri;

    iput-object p2, p0, Lruv;->c:Ljava/lang/String;

    iput p3, p0, Lruv;->d:I

    iput p4, p0, Lruv;->e:I

    iput-object p5, p0, Lruv;->f:Landroid/graphics/Shader$TileMode;

    iput p8, p0, Lruv;->i:I

    iput p9, p0, Lruv;->j:I

    iput-boolean p10, p0, Lruv;->k:Z

    return-void
.end method

.method static b(Landroid/content/res/Resources;Lrri;Lrws;Lrws;Lrws;Lrws;Lrws;Lrws;Lrws;Lrws;Landroid/util/SparseArray;)Lruv;
    .locals 19

    move-object/from16 v0, p2

    move-object/from16 v1, p10

    .line 1
    invoke-static {v1, v0}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    move-result-object v2

    const/4 v3, 0x0

    if-eqz v2, :cond_12

    iget-object v4, v2, Lrwr;->f:Ljava/lang/String;

    .line 2
    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z

    move-result v4

    if-nez v4, :cond_12

    move-object/from16 v4, p3

    .line 3
    invoke-static {v1, v4}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    move-result-object v4

    const/16 v5, 0x7c

    const/4 v6, 0x1

    const/4 v7, 0x0

    if-eqz v4, :cond_0

    .line 4
    sget-object v8, Lrvl;->a:Lomh;

    iget-object v8, v4, Lrwr;->f:Ljava/lang/String;

    .line 5
    invoke-virtual {v8}, Ljava/lang/String;->isEmpty()Z

    move-result v8

    if-eqz v8, :cond_1

    :cond_0
    move-object/from16 v4, p4

    move v11, v7

    goto/16 :goto_3

    .line 6
    :cond_1
    invoke-static {v5}, Lwsg;->b(C)Lwsg;

    move-result-object v8

    iget-object v4, v4, Lrwr;->f:Ljava/lang/String;

    invoke-virtual {v8, v4}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    move-result-object v4

    .line 7
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v4

    move v8, v7

    :goto_0
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    move-result v9

    if-eqz v9, :cond_3

    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Ljava/lang/String;

    sget-object v10, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 8
    invoke-virtual {v9, v10}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    move-result-object v10

    invoke-virtual {v10}, Ljava/lang/String;->hashCode()I

    move-result v11

    sparse-switch v11, :sswitch_data_0

    goto :goto_1

    .line 9
    :sswitch_0
    const-string v11, "right"

    .line 10
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v10

    if-eqz v10, :cond_2

    or-int/lit8 v8, v8, 0x5

    goto :goto_2

    :sswitch_1
    const-string v11, "left"

    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v10

    if-eqz v10, :cond_2

    or-int/lit8 v8, v8, 0x3

    goto :goto_2

    :sswitch_2
    const-string v11, "top"

    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v10

    if-eqz v10, :cond_2

    or-int/lit8 v8, v8, 0x30

    goto :goto_2

    :sswitch_3
    const-string v11, "center_vertical"

    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v10

    if-eqz v10, :cond_2

    or-int/lit8 v8, v8, 0x10

    goto :goto_2

    :sswitch_4
    const-string v11, "bottom"

    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v10

    if-eqz v10, :cond_2

    or-int/lit8 v8, v8, 0x50

    goto :goto_2

    :cond_2
    :goto_1
    new-array v10, v6, [Ljava/lang/Object;

    aput-object v9, v10, v7

    const-string v9, "Unknown word %s in gravity string_value."

    .line 11
    invoke-static {v9, v10}, Lrvl;->l(Ljava/lang/String;[Ljava/lang/Object;)V

    :goto_2
    goto :goto_0

    :cond_3
    move-object/from16 v4, p4

    move v11, v8

    .line 12
    :goto_3
    invoke-static {v1, v4}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    move-result-object v4

    const-string v8, "PropertyUtil.java"

    const-string v9, "com/google/android/libraries/inputmethod/theme/inflater/property/PropertyUtil"

    if-eqz v4, :cond_4

    .line 13
    iget-object v10, v4, Lrwr;->f:Ljava/lang/String;

    .line 14
    invoke-virtual {v10}, Ljava/lang/String;->isEmpty()Z

    move-result v10

    if-eqz v10, :cond_5

    :cond_4
    move-object/from16 v4, p5

    move v12, v7

    goto :goto_6

    .line 15
    :cond_5
    invoke-static {v5}, Lwsg;->b(C)Lwsg;

    move-result-object v5

    iget-object v4, v4, Lrwr;->f:Ljava/lang/String;

    invoke-virtual {v5, v4}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    move-result-object v4

    .line 16
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v4

    move v5, v7

    :goto_4
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    move-result v10

    if-eqz v10, :cond_8

    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Ljava/lang/String;

    sget-object v12, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 17
    invoke-virtual {v10, v12}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    move-result-object v12

    invoke-virtual {v12}, Ljava/lang/String;->hashCode()I

    move-result v13

    const v14, -0x6155d94e

    if-eq v13, v14, :cond_6

    const v14, -0x1ccf93a0

    if-ne v13, v14, :cond_7

    .line 18
    const-string v13, "fill_horizontal"

    .line 19
    invoke-virtual {v12, v13}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v12

    if-eqz v12, :cond_7

    or-int/lit8 v5, v5, 0x1

    goto :goto_5

    :cond_6
    const-string v13, "fill_vertical"

    invoke-virtual {v12, v13}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v12

    if-eqz v12, :cond_7

    or-int/lit8 v5, v5, 0x2

    goto :goto_5

    :cond_7
    sget-object v12, Lrun;->a:Lxhg;

    invoke-virtual {v12}, Lxgw;->d()Lxhu;

    move-result-object v12

    .line 20
    check-cast v12, Lxhd;

    const-string v13, "getScaleMode"

    const/16 v14, 0x91

    invoke-interface {v12, v9, v13, v14, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v12

    check-cast v12, Lxhd;

    const-string v13, "Unknown word %s in scale mode string_value."

    invoke-interface {v12, v13, v10}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    :goto_5
    goto :goto_4

    :cond_8
    move-object/from16 v4, p5

    move v12, v5

    .line 21
    :goto_6
    invoke-static {v1, v4}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    move-result-object v4

    const-string v5, "none"

    if-eqz v4, :cond_a

    .line 22
    sget-object v10, Lrvl;->a:Lomh;

    iget-object v4, v4, Lrwr;->f:Ljava/lang/String;

    .line 23
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v10

    if-nez v10, :cond_a

    sget-object v10, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 24
    invoke-virtual {v4, v10}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    move-result-object v10

    invoke-virtual {v10}, Ljava/lang/String;->hashCode()I

    move-result v13

    sparse-switch v13, :sswitch_data_1

    goto :goto_7

    .line 25
    :sswitch_5
    const-string v13, "clamp"

    .line 26
    invoke-virtual {v10, v13}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v10

    if-eqz v10, :cond_9

    .line 27
    sget-object v3, Landroid/graphics/Shader$TileMode;->CLAMP:Landroid/graphics/Shader$TileMode;

    goto :goto_8

    .line 28
    :sswitch_6
    invoke-virtual {v10, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v10

    if-eqz v10, :cond_9

    goto :goto_8

    :sswitch_7
    const-string v13, "repeat"

    invoke-virtual {v10, v13}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v10

    if-eqz v10, :cond_9

    .line 29
    sget-object v3, Landroid/graphics/Shader$TileMode;->REPEAT:Landroid/graphics/Shader$TileMode;

    goto :goto_8

    .line 30
    :sswitch_8
    const-string v13, "mirror"

    invoke-virtual {v10, v13}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v10

    if-eqz v10, :cond_9

    .line 31
    sget-object v3, Landroid/graphics/Shader$TileMode;->MIRROR:Landroid/graphics/Shader$TileMode;

    goto :goto_8

    .line 32
    :cond_9
    :goto_7
    new-array v10, v6, [Ljava/lang/Object;

    aput-object v4, v10, v7

    const-string v4, "Unknown value as tile mode: <%s>"

    .line 33
    invoke-static {v4, v10}, Lrvl;->l(Ljava/lang/String;[Ljava/lang/Object;)V

    :cond_a
    :goto_8
    move-object v13, v3

    move-object/from16 v3, p6

    .line 34
    invoke-static {v1, v3}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    move-result-object v3

    if-eqz v3, :cond_d

    .line 35
    iget-object v3, v3, Lrwr;->f:Ljava/lang/String;

    .line 36
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v4

    if-nez v4, :cond_d

    sget-object v4, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 37
    invoke-virtual {v3, v4}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v4}, Ljava/lang/String;->hashCode()I

    move-result v10

    const v14, -0x41ecca5b

    if-eq v10, v14, :cond_b

    const v14, 0x33af38

    if-ne v10, v14, :cond_c

    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v4

    if-eqz v4, :cond_c

    goto :goto_9

    :cond_b
    const-string v5, "outside"

    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v4

    if-eqz v4, :cond_c

    move-object/from16 v3, p7

    move v14, v6

    goto :goto_a

    :cond_c
    sget-object v4, Lrun;->a:Lxhg;

    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    move-result-object v4

    .line 38
    check-cast v4, Lxhd;

    const-string v5, "getBlurMode"

    const/16 v10, 0xa1

    invoke-interface {v4, v9, v5, v10, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    move-result-object v4

    check-cast v4, Lxhd;

    const-string v5, "Unknown blur mode: <%s>"

    invoke-interface {v4, v5, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    :cond_d
    :goto_9
    move-object/from16 v3, p7

    move v14, v7

    .line 39
    :goto_a
    invoke-static {v1, v3}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    move-result-object v3

    if-nez v3, :cond_e

    const/4 v3, 0x0

    goto :goto_b

    .line 40
    :cond_e
    iget-wide v3, v3, Lrwr;->j:D

    double-to-float v3, v3

    :goto_b
    move v15, v3

    .line 41
    invoke-virtual/range {p0 .. p0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v3

    iget v3, v3, Landroid/util/DisplayMetrics;->density:F

    float-to-double v3, v3

    move-object/from16 v5, p8

    .line 42
    invoke-static {v1, v5}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    move-result-object v5

    if-nez v5, :cond_f

    move/from16 v16, v7

    goto :goto_c

    .line 43
    :cond_f
    iget-wide v8, v5, Lrwr;->j:D

    mul-double/2addr v8, v3

    .line 44
    invoke-static {v8, v9}, Ljava/lang/Math;->round(D)J

    move-result-wide v8

    long-to-int v5, v8

    move/from16 v16, v5

    :goto_c
    move-object/from16 v5, p9

    .line 45
    invoke-static {v1, v5}, Lrun;->c(Landroid/util/SparseArray;Lrws;)Lrwr;

    move-result-object v1

    if-nez v1, :cond_10

    move/from16 v17, v7

    goto :goto_d

    .line 46
    :cond_10
    iget-wide v8, v1, Lrwr;->j:D

    mul-double/2addr v8, v3

    .line 47
    invoke-static {v8, v9}, Ljava/lang/Math;->round(D)J

    move-result-wide v3

    long-to-int v1, v3

    move/from16 v17, v1

    .line 48
    :goto_d
    new-instance v8, Lruv;

    iget-object v10, v2, Lrwr;->f:Ljava/lang/String;

    sget-object v1, Lrws;->R:Lrws;

    if-ne v0, v1, :cond_11

    move/from16 v18, v6

    goto :goto_e

    :cond_11
    move/from16 v18, v7

    :goto_e
    move-object/from16 v9, p1

    .line 49
    invoke-direct/range {v8 .. v18}, Lruv;-><init>(Lrri;Ljava/lang/String;IILandroid/graphics/Shader$TileMode;IFIIZ)V

    move-object v3, v8

    :cond_12
    return-object v3

    nop

    :sswitch_data_0
    .sparse-switch
        -0x527265d5 -> :sswitch_4
        -0x14c923e0 -> :sswitch_3
        0x1c155 -> :sswitch_2
        0x32a007 -> :sswitch_1
        0x677c21c -> :sswitch_0
    .end sparse-switch

    :sswitch_data_1
    .sparse-switch
        -0x40029441 -> :sswitch_8
        -0x37b3d265 -> :sswitch_7
        0x33af38 -> :sswitch_6
        0x5a5a8bb -> :sswitch_5
    .end sparse-switch
.end method


# virtual methods
.method final a(Landroid/content/Context;)Landroid/graphics/drawable/Drawable;
    .locals 11

    .line 1
    const/4 v1, 0x0

    .line 2
    :try_start_0
    const-string v0, "ScaleBitmapDrawableCreator.java"

    .line 3
    .line 4
    iget-boolean v2, p0, Lruv;->k:Z

    .line 5
    .line 6
    iget-object v3, p0, Lruv;->b:Lrri;

    .line 7
    .line 8
    if-eqz v2, :cond_0

    .line 9
    .line 10
    iget-object v2, p0, Lruv;->c:Ljava/lang/String;

    .line 11
    .line 12
    iget v4, p0, Lruv;->i:I

    .line 13
    .line 14
    iget v5, p0, Lruv;->j:I

    .line 15
    .line 16
    sget-object v6, Lrvc;->c:Llut;

    .line 17
    .line 18
    invoke-static {v3, v2, v4, v5, v6}, Lrvc;->d(Lrri;Ljava/lang/String;IILlut;)Landroid/graphics/Bitmap;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    iget-object v2, p0, Lruv;->c:Ljava/lang/String;

    .line 24
    .line 25
    iget v4, p0, Lruv;->i:I

    .line 26
    .line 27
    iget v5, p0, Lruv;->j:I

    .line 28
    .line 29
    sget-object v6, Lrvc;->b:Llut;

    .line 30
    .line 31
    invoke-static {v3, v2, v4, v5, v6}, Lrvc;->d(Lrri;Ljava/lang/String;IILlut;)Landroid/graphics/Bitmap;

    .line 32
    .line 33
    .line 34
    move-result-object v2
    :try_end_0
    .catch Ljava/lang/OutOfMemoryError; {:try_start_0 .. :try_end_0} :catch_0

    .line 35
    :goto_0
    move-object v3, v2

    .line 36
    const-string v2, "createInternal"

    .line 37
    .line 38
    const-string v4, "com/google/android/libraries/inputmethod/theme/inflater/property/ScaleBitmapDrawableCreator"

    .line 39
    .line 40
    if-nez v3, :cond_1

    .line 41
    .line 42
    :try_start_1
    sget-object p1, Lruv;->a:Lxhg;

    .line 43
    .line 44
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    check-cast p1, Lxhd;

    .line 49
    .line 50
    const/16 v3, 0xaf

    .line 51
    .line 52
    invoke-interface {p1, v4, v2, v3, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    check-cast p1, Lxhd;

    .line 57
    .line 58
    const-string v0, "Illegal background image property: no image for %s"

    .line 59
    .line 60
    iget-object p0, p0, Lruv;->c:Ljava/lang/String;

    .line 61
    .line 62
    invoke-interface {p1, v0, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    goto/16 :goto_2

    .line 66
    .line 67
    :cond_1
    invoke-virtual {v3}, Landroid/graphics/Bitmap;->getWidth()I

    .line 68
    .line 69
    .line 70
    move-result v5

    .line 71
    if-lez v5, :cond_5

    .line 72
    .line 73
    invoke-virtual {v3}, Landroid/graphics/Bitmap;->getHeight()I

    .line 74
    .line 75
    .line 76
    move-result v5

    .line 77
    if-lez v5, :cond_5

    .line 78
    .line 79
    iget v4, p0, Lruv;->d:I

    .line 80
    .line 81
    iget v5, p0, Lruv;->e:I

    .line 82
    .line 83
    iget-object v6, p0, Lruv;->f:Landroid/graphics/Shader$TileMode;

    .line 84
    .line 85
    iget v0, p0, Lruv;->g:I

    .line 86
    .line 87
    iget v8, p0, Lruv;->h:F

    .line 88
    .line 89
    iget v9, p0, Lruv;->i:I

    .line 90
    .line 91
    iget v10, p0, Lruv;->j:I

    .line 92
    .line 93
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 94
    .line 95
    .line 96
    move-result-object v2

    .line 97
    const/4 p0, 0x0

    .line 98
    cmpg-float p0, v8, p0

    .line 99
    .line 100
    if-lez p0, :cond_4

    .line 101
    .line 102
    invoke-static {v8}, Ljava/lang/Float;->isNaN(F)Z

    .line 103
    .line 104
    .line 105
    move-result p0

    .line 106
    if-nez p0, :cond_4

    .line 107
    .line 108
    if-eqz v6, :cond_3

    .line 109
    .line 110
    const/4 p0, 0x1

    .line 111
    if-ne v0, p0, :cond_3

    .line 112
    .line 113
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 114
    .line 115
    .line 116
    move-result-object p0

    .line 117
    if-nez p0, :cond_2

    .line 118
    .line 119
    move-object v7, p1

    .line 120
    goto :goto_1

    .line 121
    :cond_2
    move-object v7, p0

    .line 122
    :goto_1
    invoke-static/range {v2 .. v10}, Lruu;->c(Landroid/content/res/Resources;Landroid/graphics/Bitmap;IILandroid/graphics/Shader$TileMode;Landroid/content/Context;FII)Lruu;

    .line 123
    .line 124
    .line 125
    move-result-object p0

    .line 126
    goto :goto_3

    .line 127
    :cond_3
    const/4 v7, 0x0

    .line 128
    const/4 v8, 0x0

    .line 129
    invoke-static/range {v2 .. v10}, Lruu;->c(Landroid/content/res/Resources;Landroid/graphics/Bitmap;IILandroid/graphics/Shader$TileMode;Landroid/content/Context;FII)Lruu;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    goto :goto_3

    .line 134
    :cond_4
    const/4 v7, 0x0

    .line 135
    const/4 v8, 0x0

    .line 136
    invoke-static/range {v2 .. v10}, Lruu;->c(Landroid/content/res/Resources;Landroid/graphics/Bitmap;IILandroid/graphics/Shader$TileMode;Landroid/content/Context;FII)Lruu;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    goto :goto_3

    .line 141
    :cond_5
    sget-object p1, Lruv;->a:Lxhg;

    .line 142
    .line 143
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 144
    .line 145
    .line 146
    move-result-object p1

    .line 147
    check-cast p1, Lxhd;

    .line 148
    .line 149
    const/16 v5, 0xb3

    .line 150
    .line 151
    invoke-interface {p1, v4, v2, v5, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 152
    .line 153
    .line 154
    move-result-object p1

    .line 155
    check-cast p1, Lxhd;

    .line 156
    .line 157
    const-string v0, "Invalid bitmap size. imageRef:%s, width:%d, height:%d"

    .line 158
    .line 159
    iget-object p0, p0, Lruv;->c:Ljava/lang/String;

    .line 160
    .line 161
    invoke-virtual {v3}, Landroid/graphics/Bitmap;->getWidth()I

    .line 162
    .line 163
    .line 164
    move-result v2

    .line 165
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 166
    .line 167
    .line 168
    move-result-object v2

    .line 169
    invoke-virtual {v3}, Landroid/graphics/Bitmap;->getHeight()I

    .line 170
    .line 171
    .line 172
    move-result v3

    .line 173
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 174
    .line 175
    .line 176
    move-result-object v3

    .line 177
    invoke-interface {p1, v0, p0, v2, v3}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
    :try_end_1
    .catch Ljava/lang/OutOfMemoryError; {:try_start_1 .. :try_end_1} :catch_0

    .line 178
    .line 179
    .line 180
    :goto_2
    move-object p0, v1

    .line 181
    :goto_3
    if-eqz p0, :cond_6

    .line 182
    .line 183
    move-object v1, p0

    .line 184
    goto :goto_4

    .line 185
    :catch_0
    move-exception v0

    .line 186
    move-object p0, v0

    .line 187
    move-object v8, p0

    .line 188
    sget-object p0, Lruv;->a:Lxhg;

    .line 189
    .line 190
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 191
    .line 192
    .line 193
    move-result-object v2

    .line 194
    const/16 v6, 0xa3

    .line 195
    .line 196
    const-string v7, "ScaleBitmapDrawableCreator.java"

    .line 197
    .line 198
    const-string v3, "OOM while getting background image"

    .line 199
    .line 200
    const-string v4, "com/google/android/libraries/inputmethod/theme/inflater/property/ScaleBitmapDrawableCreator"

    .line 201
    .line 202
    const-string v5, "create"

    .line 203
    .line 204
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 205
    .line 206
    .line 207
    :cond_6
    :goto_4
    return-object v1
.end method
