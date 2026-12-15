.class public final Lbkw;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljava/util/WeakHashMap;

.field public static final b:Ljava/lang/Object;

.field private static final c:Ljava/lang/ThreadLocal;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/ThreadLocal;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/ThreadLocal;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lbkw;->c:Ljava/lang/ThreadLocal;

    .line 7
    .line 8
    new-instance v0, Ljava/util/WeakHashMap;

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-direct {v0, v1}, Ljava/util/WeakHashMap;-><init>(I)V

    .line 12
    .line 13
    .line 14
    sput-object v0, Lbkw;->a:Ljava/util/WeakHashMap;

    .line 15
    .line 16
    new-instance v0, Ljava/lang/Object;

    .line 17
    .line 18
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 19
    .line 20
    .line 21
    sput-object v0, Lbkw;->b:Ljava/lang/Object;

    .line 22
    .line 23
    return-void
.end method

.method public static a()Landroid/util/TypedValue;
    .locals 2

    .line 1
    sget-object v0, Lbkw;->c:Ljava/lang/ThreadLocal;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Landroid/util/TypedValue;

    .line 8
    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    new-instance v1, Landroid/util/TypedValue;

    .line 12
    .line 13
    invoke-direct {v1}, Landroid/util/TypedValue;-><init>()V

    .line 14
    .line 15
    .line 16
    invoke-virtual {v0, v1}, Ljava/lang/ThreadLocal;->set(Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-object v1
.end method

.method public static b(Landroid/content/Context;ILandroid/util/TypedValue;ILbku;ZZ)Landroid/graphics/Typeface;
    .locals 8

    .line 1
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 2
    .line 3
    .line 4
    move-result-object v1

    .line 5
    const/4 v0, 0x1

    .line 6
    invoke-virtual {v1, p1, p2, v0}, Landroid/content/res/Resources;->getValue(ILandroid/util/TypedValue;Z)V

    .line 7
    .line 8
    .line 9
    move-object v0, p0

    .line 10
    move v3, p1

    .line 11
    move-object v2, p2

    .line 12
    move v4, p3

    .line 13
    move-object v5, p4

    .line 14
    move v6, p5

    .line 15
    move v7, p6

    .line 16
    invoke-static/range {v0 .. v7}, Lbkw;->c(Landroid/content/Context;Landroid/content/res/Resources;Landroid/util/TypedValue;IILbku;ZZ)Landroid/graphics/Typeface;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    if-nez p0, :cond_0

    .line 21
    .line 22
    if-nez v5, :cond_0

    .line 23
    .line 24
    if-nez v7, :cond_0

    .line 25
    .line 26
    new-instance p0, Landroid/content/res/Resources$NotFoundException;

    .line 27
    .line 28
    new-instance p1, Ljava/lang/StringBuilder;

    .line 29
    .line 30
    const-string p2, "Font resource ID #0x"

    .line 31
    .line 32
    invoke-direct {p1, p2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    invoke-static {v3}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object p2

    .line 39
    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 40
    .line 41
    .line 42
    const-string p2, " could not be retrieved."

    .line 43
    .line 44
    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 45
    .line 46
    .line 47
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    invoke-direct {p0, p1}, Landroid/content/res/Resources$NotFoundException;-><init>(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    throw p0

    .line 55
    :cond_0
    return-object p0
.end method

.method private static c(Landroid/content/Context;Landroid/content/res/Resources;Landroid/util/TypedValue;IILbku;ZZ)Landroid/graphics/Typeface;
    .locals 33

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    move-object/from16 v2, p2

    move/from16 v3, p3

    move/from16 v5, p4

    move-object/from16 v6, p5

    .line 1
    const-string v4, "font-family"

    const-string v7, "ResourcesCompat"

    iget-object v8, v2, Landroid/util/TypedValue;->string:Ljava/lang/CharSequence;

    if-eqz v8, :cond_38

    .line 2
    iget-object v8, v2, Landroid/util/TypedValue;->string:Ljava/lang/CharSequence;

    invoke-interface {v8}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    move-result-object v8

    const-string v9, "res/"

    .line 3
    invoke-virtual {v8, v9}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v9

    const/4 v10, -0x3

    const/4 v11, 0x0

    if-nez v9, :cond_0

    if-eqz v6, :cond_37

    .line 4
    invoke-virtual {v6, v10}, Lbku;->c(I)V

    return-object v11

    .line 5
    :cond_0
    iget v9, v2, Landroid/util/TypedValue;->assetCookie:I

    sget-object v12, Lblc;->b:Lbaj;

    .line 6
    invoke-static {v1, v3, v8, v9, v5}, Lblc;->d(Landroid/content/res/Resources;ILjava/lang/String;II)Ljava/lang/String;

    move-result-object v9

    invoke-virtual {v12, v9}, Lbaj;->b(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Landroid/graphics/Typeface;

    if-eqz v9, :cond_2

    if-eqz v6, :cond_1

    .line 7
    invoke-virtual {v6, v9}, Lbku;->d(Landroid/graphics/Typeface;)V

    :cond_1
    move-object v11, v9

    return-object v11

    :cond_2
    if-nez p7, :cond_37

    .line 8
    :try_start_0
    invoke-virtual {v8}, Ljava/lang/String;->toLowerCase()Ljava/lang/String;

    move-result-object v9

    const-string v12, ".xml"

    invoke-virtual {v9, v12}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    move-result v9
    :try_end_0
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_0 .. :try_end_0} :catch_d
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_c

    if-eqz v9, :cond_33

    .line 9
    :try_start_1
    invoke-virtual {v1, v3}, Landroid/content/res/Resources;->getXml(I)Landroid/content/res/XmlResourceParser;

    move-result-object v9

    .line 10
    :goto_0
    invoke-interface {v9}, Lorg/xmlpull/v1/XmlPullParser;->next()I

    move-result v12
    :try_end_1
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_1 .. :try_end_1} :catch_7
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_6

    const/4 v13, 0x2

    const/4 v14, 0x1

    if-eq v12, v13, :cond_4

    if-eq v12, v14, :cond_3

    goto :goto_0

    .line 11
    :cond_3
    :try_start_2
    new-instance v0, Lorg/xmlpull/v1/XmlPullParserException;

    const-string v1, "No start tag found"

    invoke-direct {v0, v1}, Lorg/xmlpull/v1/XmlPullParserException;-><init>(Ljava/lang/String;)V

    throw v0
    :try_end_2
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_2 .. :try_end_2} :catch_d
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_c

    .line 12
    :cond_4
    :try_start_3
    invoke-interface {v9, v13, v11, v4}, Lorg/xmlpull/v1/XmlPullParser;->require(ILjava/lang/String;Ljava/lang/String;)V

    .line 13
    invoke-interface {v9}, Lorg/xmlpull/v1/XmlPullParser;->getName()Ljava/lang/String;

    move-result-object v12

    .line 14
    invoke-virtual {v12, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v4
    :try_end_3
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_3 .. :try_end_3} :catch_7
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_6

    const/4 v12, 0x0

    if-eqz v4, :cond_18

    .line 15
    :try_start_4
    invoke-static {v9}, Landroid/util/Xml;->asAttributeSet(Lorg/xmlpull/v1/XmlPullParser;)Landroid/util/AttributeSet;

    move-result-object v4

    .line 16
    sget-object v15, Lbjq;->b:[I

    invoke-virtual {v1, v4, v15}, Landroid/content/res/Resources;->obtainAttributes(Landroid/util/AttributeSet;[I)Landroid/content/res/TypedArray;

    move-result-object v4

    .line 17
    invoke-virtual {v4, v12}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    move-result-object v16

    const/4 v15, 0x5

    .line 18
    invoke-virtual {v4, v15}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    move-result-object v17

    const/4 v10, 0x6

    .line 19
    invoke-virtual {v4, v10}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    move-result-object v23

    .line 20
    invoke-virtual {v4, v13}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    move-result-object v24

    .line 21
    invoke-virtual {v4, v14, v12}, Landroid/content/res/TypedArray;->getResourceId(II)I

    move-result v11

    const/4 v15, 0x7

    .line 22
    invoke-virtual {v4, v15, v12}, Landroid/content/res/TypedArray;->getResourceId(II)I

    move-result v10

    const/4 v12, 0x3

    .line 23
    invoke-virtual {v4, v12, v14}, Landroid/content/res/TypedArray;->getInteger(II)I

    move-result v13

    const/16 v15, 0x1f4

    const/4 v14, 0x4

    .line 24
    invoke-virtual {v4, v14, v15}, Landroid/content/res/TypedArray;->getInteger(II)I

    move-result v15

    const/16 v14, 0x8

    .line 25
    invoke-virtual {v4, v14}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    move-result-object v12

    .line 26
    invoke-virtual {v4}, Landroid/content/res/TypedArray;->recycle()V

    if-eqz v16, :cond_d

    if-eqz v17, :cond_d

    .line 27
    invoke-static {v1, v11}, Lbou;->x(Landroid/content/res/Resources;I)Ljava/util/List;

    move-result-object v19

    .line 28
    invoke-static {v1, v10}, Lbou;->x(Landroid/content/res/Resources;I)Ljava/util/List;

    move-result-object v20

    new-instance v4, Ljava/util/ArrayList;

    .line 29
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 30
    :goto_1
    invoke-interface {v9}, Lorg/xmlpull/v1/XmlPullParser;->next()I

    move-result v10

    const/4 v11, 0x3

    if-eq v10, v11, :cond_9

    .line 31
    invoke-interface {v9}, Lorg/xmlpull/v1/XmlPullParser;->getEventType()I

    move-result v10

    const/4 v11, 0x2

    if-ne v10, v11, :cond_8

    .line 32
    invoke-interface {v9}, Lorg/xmlpull/v1/XmlPullParser;->getName()Ljava/lang/String;

    move-result-object v10

    const-string v11, "fallback"

    .line 33
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v10

    if-eqz v10, :cond_7

    .line 34
    invoke-static {v9}, Landroid/util/Xml;->asAttributeSet(Lorg/xmlpull/v1/XmlPullParser;)Landroid/util/AttributeSet;

    move-result-object v10

    sget-object v11, Lbjq;->d:[I

    .line 35
    invoke-virtual {v1, v10, v11}, Landroid/content/res/Resources;->obtainAttributes(Landroid/util/AttributeSet;[I)Landroid/content/res/TypedArray;

    move-result-object v10
    :try_end_4
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_4 .. :try_end_4} :catch_3
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_2

    const/4 v11, 0x0

    .line 36
    :try_start_5
    invoke-virtual {v10, v11}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    move-result-object v18

    const/4 v11, 0x1

    .line 37
    invoke-virtual {v10, v11}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    move-result-object v21

    const/4 v11, 0x2

    .line 38
    invoke-virtual {v10, v11}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    move-result-object v22

    if-eqz v18, :cond_6

    .line 39
    :goto_2
    invoke-interface {v9}, Lorg/xmlpull/v1/XmlPullParser;->next()I

    move-result v11

    const/4 v14, 0x3

    if-eq v11, v14, :cond_5

    .line 40
    invoke-static {v9}, Lbou;->y(Lorg/xmlpull/v1/XmlPullParser;)V

    goto :goto_2

    :cond_5
    move v11, v15

    new-instance v15, Lbma;

    .line 41
    invoke-direct/range {v15 .. v22}, Lbma;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;Ljava/util/List;Ljava/lang/String;Ljava/lang/String;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 42
    :try_start_6
    invoke-virtual {v10}, Landroid/content/res/TypedArray;->recycle()V

    .line 43
    invoke-interface {v4, v15}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_6
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_6 .. :try_end_6} :catch_3
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_2

    goto :goto_3

    .line 44
    :cond_6
    :try_start_7
    new-instance v0, Lorg/xmlpull/v1/XmlPullParserException;

    const-string v1, "query attribute must be set in fallback element"

    invoke-direct {v0, v1}, Lorg/xmlpull/v1/XmlPullParserException;-><init>(Ljava/lang/String;)V

    throw v0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_0

    :catchall_0
    move-exception v0

    .line 45
    :try_start_8
    invoke-virtual {v10}, Landroid/content/res/TypedArray;->recycle()V

    .line 46
    throw v0

    :cond_7
    move v11, v15

    .line 47
    invoke-static {v9}, Lbou;->y(Lorg/xmlpull/v1/XmlPullParser;)V

    goto :goto_3

    :cond_8
    move v11, v15

    :goto_3
    move v15, v11

    goto :goto_1

    :cond_9
    move v11, v15

    .line 48
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    move-result v9

    if-nez v9, :cond_a

    new-instance v9, Lbkr;

    invoke-direct {v9, v4, v13, v11, v12}, Lbkr;-><init>(Ljava/util/List;IILjava/lang/String;)V

    goto/16 :goto_c

    :cond_a
    if-eqz v23, :cond_c

    .line 49
    new-instance v15, Lbma;

    const/16 v21, 0x0

    const/16 v22, 0x0

    move-object/from16 v18, v23

    .line 50
    invoke-direct/range {v15 .. v22}, Lbma;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;Ljava/util/List;Ljava/lang/String;Ljava/lang/String;)V

    invoke-interface {v4, v15}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    if-eqz v24, :cond_b

    new-instance v15, Lbma;

    const/16 v21, 0x0

    const/16 v22, 0x0

    move-object/from16 v18, v24

    .line 51
    invoke-direct/range {v15 .. v22}, Lbma;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;Ljava/util/List;Ljava/lang/String;Ljava/lang/String;)V

    invoke-interface {v4, v15}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :cond_b
    new-instance v9, Lbkr;

    invoke-direct {v9, v4, v13, v11, v12}, Lbkr;-><init>(Ljava/util/List;IILjava/lang/String;)V

    goto/16 :goto_c

    .line 52
    :cond_c
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v1, "The provider font XML requires query attribute or fallback children."

    .line 53
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 54
    :cond_d
    new-instance v4, Ljava/util/ArrayList;

    .line 55
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 56
    :goto_4
    invoke-interface {v9}, Lorg/xmlpull/v1/XmlPullParser;->next()I

    move-result v10

    const/4 v11, 0x3

    if-eq v10, v11, :cond_17

    .line 57
    invoke-interface {v9}, Lorg/xmlpull/v1/XmlPullParser;->getEventType()I

    move-result v10

    const/4 v11, 0x2

    if-ne v10, v11, :cond_16

    .line 58
    invoke-interface {v9}, Lorg/xmlpull/v1/XmlPullParser;->getName()Ljava/lang/String;

    move-result-object v10

    const-string v11, "font"

    .line 59
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v10

    if-eqz v10, :cond_15

    .line 60
    invoke-static {v9}, Landroid/util/Xml;->asAttributeSet(Lorg/xmlpull/v1/XmlPullParser;)Landroid/util/AttributeSet;

    move-result-object v10

    sget-object v11, Lbjq;->c:[I

    .line 61
    invoke-virtual {v1, v10, v11}, Landroid/content/res/Resources;->obtainAttributes(Landroid/util/AttributeSet;[I)Landroid/content/res/TypedArray;

    move-result-object v10

    .line 62
    invoke-virtual {v10, v14}, Landroid/content/res/TypedArray;->hasValue(I)Z

    move-result v11

    const/4 v12, 0x1

    if-eq v12, v11, :cond_e

    move v11, v12

    goto :goto_5

    :cond_e
    move v11, v14

    :goto_5
    const/16 v13, 0x190

    .line 63
    invoke-virtual {v10, v11, v13}, Landroid/content/res/TypedArray;->getInt(II)I

    move-result v28

    const/4 v11, 0x6

    .line 64
    invoke-virtual {v10, v11}, Landroid/content/res/TypedArray;->hasValue(I)Z

    move-result v13

    if-eq v12, v13, :cond_f

    const/4 v13, 0x2

    goto :goto_6

    :cond_f
    move v13, v11

    :goto_6
    const/4 v15, 0x0

    .line 65
    invoke-virtual {v10, v13, v15}, Landroid/content/res/TypedArray;->getInt(II)I

    move-result v13

    if-ne v13, v12, :cond_10

    move/from16 v29, v12

    goto :goto_7

    :cond_10
    const/16 v29, 0x0

    :goto_7
    const/16 v13, 0x9

    .line 66
    invoke-virtual {v10, v13}, Landroid/content/res/TypedArray;->hasValue(I)Z

    move-result v15

    if-eq v12, v15, :cond_11

    const/4 v13, 0x3

    :cond_11
    const/4 v15, 0x7

    .line 67
    invoke-virtual {v10, v15}, Landroid/content/res/TypedArray;->hasValue(I)Z

    move-result v11

    if-eq v12, v11, :cond_12

    const/4 v11, 0x4

    goto :goto_8

    :cond_12
    move v11, v15

    .line 68
    :goto_8
    invoke-virtual {v10, v11}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    move-result-object v30

    const/4 v11, 0x0

    .line 69
    invoke-virtual {v10, v13, v11}, Landroid/content/res/TypedArray;->getInt(II)I

    move-result v31

    const/4 v13, 0x5

    .line 70
    invoke-virtual {v10, v13}, Landroid/content/res/TypedArray;->hasValue(I)Z

    move-result v14

    if-eq v12, v14, :cond_13

    move v12, v11

    goto :goto_9

    :cond_13
    move v12, v13

    .line 71
    :goto_9
    invoke-virtual {v10, v12, v11}, Landroid/content/res/TypedArray;->getResourceId(II)I

    move-result v32

    .line 72
    invoke-virtual {v10, v12}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    move-result-object v27

    .line 73
    invoke-virtual {v10}, Landroid/content/res/TypedArray;->recycle()V

    .line 74
    :goto_a
    invoke-interface {v9}, Lorg/xmlpull/v1/XmlPullParser;->next()I

    move-result v10

    const/4 v11, 0x3

    if-eq v10, v11, :cond_14

    .line 75
    invoke-static {v9}, Lbou;->y(Lorg/xmlpull/v1/XmlPullParser;)V

    goto :goto_a

    :cond_14
    new-instance v26, Lbkq;

    invoke-direct/range {v26 .. v32}, Lbkq;-><init>(Ljava/lang/String;IZLjava/lang/String;II)V

    move-object/from16 v10, v26

    .line 76
    invoke-interface {v4, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_b

    .line 77
    :cond_15
    invoke-static {v9}, Lbou;->y(Lorg/xmlpull/v1/XmlPullParser;)V

    :cond_16
    :goto_b
    const/16 v14, 0x8

    goto/16 :goto_4

    .line 78
    :cond_17
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    move-result v9

    if-nez v9, :cond_19

    new-instance v9, Lcdy;

    const/4 v11, 0x0

    new-array v10, v11, [Lbkq;

    .line 79
    invoke-interface {v4, v10}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    move-result-object v4

    check-cast v4, [Lbkq;

    const/4 v10, 0x0

    invoke-direct {v9, v4, v10}, Lcdy;-><init>(Ljava/lang/Object;[B)V
    :try_end_8
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_8 .. :try_end_8} :catch_3
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_2

    goto :goto_c

    .line 80
    :cond_18
    :try_start_9
    invoke-static {v9}, Lbou;->y(Lorg/xmlpull/v1/XmlPullParser;)V
    :try_end_9
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_9 .. :try_end_9} :catch_5
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_4

    :cond_19
    const/4 v9, 0x0

    :goto_c
    if-nez v9, :cond_1b

    .line 81
    :try_start_a
    const-string v0, "Failed to find font-family tag"

    .line 82
    invoke-static {v7, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    if-eqz v6, :cond_1a

    const/4 v1, -0x3

    .line 83
    invoke-virtual {v6, v1}, Lbku;->c(I)V
    :try_end_a
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_a .. :try_end_a} :catch_3
    .catch Ljava/io/IOException; {:try_start_a .. :try_end_a} :catch_2

    :cond_1a
    const/4 v11, 0x0

    return-object v11

    .line 84
    :cond_1b
    :try_start_b
    iget v2, v2, Landroid/util/TypedValue;->assetCookie:I

    instance-of v4, v9, Lbkr;

    if-eqz v4, :cond_2f

    .line 85
    check-cast v9, Lbkr;

    iget-object v4, v9, Lbkr;->d:Ljava/lang/String;

    .line 86
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v10
    :try_end_b
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_b .. :try_end_b} :catch_5
    .catch Ljava/io/IOException; {:try_start_b .. :try_end_b} :catch_4

    const/4 v11, -0x1

    if-nez v10, :cond_1c

    .line 87
    :try_start_c
    invoke-static {v4}, Lblc;->b(Ljava/lang/String;)Landroid/graphics/Typeface;

    move-result-object v4
    :try_end_c
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_c .. :try_end_c} :catch_3
    .catch Ljava/io/IOException; {:try_start_c .. :try_end_c} :catch_2

    if-nez v4, :cond_25

    :cond_1c
    :try_start_d
    iget-object v4, v9, Lbkr;->a:Ljava/util/List;

    .line 88
    invoke-interface {v4}, Ljava/util/List;->size()I

    move-result v10
    :try_end_d
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_d .. :try_end_d} :catch_5
    .catch Ljava/io/IOException; {:try_start_d .. :try_end_d} :catch_4

    const/4 v12, 0x1

    if-ne v10, v12, :cond_1d

    const/4 v15, 0x0

    .line 89
    :try_start_e
    invoke-interface {v4, v15}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Lbma;

    iget-object v4, v4, Lbma;->g:Ljava/lang/String;

    invoke-static {v4}, Lblc;->b(Ljava/lang/String;)Landroid/graphics/Typeface;

    move-result-object v4
    :try_end_e
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_e .. :try_end_e} :catch_3
    .catch Ljava/io/IOException; {:try_start_e .. :try_end_e} :catch_2

    goto/16 :goto_13

    .line 90
    :cond_1d
    :try_start_f
    sget v10, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v12, 0x1f

    if-lt v10, v12, :cond_21

    const/4 v10, 0x0

    .line 91
    :goto_d
    invoke-interface {v4}, Ljava/util/List;->size()I

    move-result v12
    :try_end_f
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_f .. :try_end_f} :catch_5
    .catch Ljava/io/IOException; {:try_start_f .. :try_end_f} :catch_4

    if-ge v10, v12, :cond_1e

    .line 92
    :try_start_10
    invoke-interface {v4, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v12

    check-cast v12, Lbma;

    iget-object v12, v12, Lbma;->g:Ljava/lang/String;

    invoke-static {v12}, Lblc;->b(Ljava/lang/String;)Landroid/graphics/Typeface;

    move-result-object v12
    :try_end_10
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_10 .. :try_end_10} :catch_3
    .catch Ljava/io/IOException; {:try_start_10 .. :try_end_10} :catch_2

    if-eqz v12, :cond_21

    add-int/lit8 v10, v10, 0x1

    goto :goto_d

    :cond_1e
    const/4 v10, 0x0

    const/4 v12, 0x0

    .line 93
    :goto_e
    :try_start_11
    invoke-interface {v4}, Ljava/util/List;->size()I

    move-result v13
    :try_end_11
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_11 .. :try_end_11} :catch_5
    .catch Ljava/io/IOException; {:try_start_11 .. :try_end_11} :catch_4

    if-ge v12, v13, :cond_24

    .line 94
    :try_start_12
    invoke-interface {v4, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v13

    check-cast v13, Lbma;

    .line 95
    invoke-interface {v4}, Ljava/util/List;->size()I

    move-result v14

    add-int/2addr v14, v11

    if-ne v12, v14, :cond_1f

    iget-object v14, v13, Lbma;->h:Ljava/lang/String;

    invoke-static {v14}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v14

    if-eqz v14, :cond_1f

    iget-object v4, v13, Lbma;->g:Ljava/lang/String;

    .line 96
    invoke-static {v10, v4}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Typeface$CustomFallbackBuilder;Ljava/lang/String;)Landroid/graphics/Typeface$CustomFallbackBuilder;

    goto :goto_12

    .line 97
    :cond_1f
    iget-object v14, v13, Lbma;->g:Ljava/lang/String;

    .line 98
    invoke-static {v14}, Lblc;->b(Ljava/lang/String;)Landroid/graphics/Typeface;

    move-result-object v15

    invoke-static {v15}, Lblc;->c(Landroid/graphics/Typeface;)Landroid/graphics/fonts/Font;

    move-result-object v15
    :try_end_12
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_12 .. :try_end_12} :catch_3
    .catch Ljava/io/IOException; {:try_start_12 .. :try_end_12} :catch_2

    const-string v11, "TypefaceCompat"

    if-nez v15, :cond_20

    :try_start_13
    new-instance v4, Ljava/lang/StringBuilder;

    .line 99
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    const-string v10, "Unable identify the primary font for "

    invoke-virtual {v4, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v10, ". Falling back to provider font."

    invoke-virtual {v4, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    invoke-static {v11, v4}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    goto :goto_f

    :cond_20
    iget-object v13, v13, Lbma;->h:Ljava/lang/String;

    .line 100
    invoke-static {v13}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v14
    :try_end_13
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_13 .. :try_end_13} :catch_3
    .catch Ljava/io/IOException; {:try_start_13 .. :try_end_13} :catch_2

    if-nez v14, :cond_22

    .line 101
    :try_start_14
    new-instance v14, Landroid/graphics/fonts/FontFamily$Builder;

    move-object/from16 v16, v4

    new-instance v4, Landroid/graphics/fonts/Font$Builder;

    invoke-direct {v4, v15}, Landroid/graphics/fonts/Font$Builder;-><init>(Landroid/graphics/fonts/Font;)V

    .line 102
    invoke-static {v4, v13}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/fonts/Font$Builder;Ljava/lang/String;)Landroid/graphics/fonts/Font$Builder;

    move-result-object v4

    .line 103
    invoke-static {v4}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/fonts/Font$Builder;)Landroid/graphics/fonts/Font;

    move-result-object v4

    invoke-direct {v14, v4}, Landroid/graphics/fonts/FontFamily$Builder;-><init>(Landroid/graphics/fonts/Font;)V

    invoke-static {v14}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/fonts/FontFamily$Builder;)Landroid/graphics/fonts/FontFamily;

    move-result-object v4
    :try_end_14
    .catch Ljava/io/IOException; {:try_start_14 .. :try_end_14} :catch_0
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_14 .. :try_end_14} :catch_3

    goto :goto_10

    .line 104
    :catch_0
    :try_start_15
    const-string v4, "Failed to clone Font instance. Fall back to provider font."

    .line 105
    invoke-static {v11, v4}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    :cond_21
    :goto_f
    const/4 v4, 0x0

    goto :goto_13

    :cond_22
    move-object/from16 v16, v4

    .line 106
    new-instance v4, Landroid/graphics/fonts/FontFamily$Builder;

    invoke-direct {v4, v15}, Landroid/graphics/fonts/FontFamily$Builder;-><init>(Landroid/graphics/fonts/Font;)V

    invoke-static {v4}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/fonts/FontFamily$Builder;)Landroid/graphics/fonts/FontFamily;

    move-result-object v4

    :goto_10
    if-nez v10, :cond_23

    .line 107
    new-instance v10, Landroid/graphics/Typeface$CustomFallbackBuilder;

    invoke-direct {v10, v4}, Landroid/graphics/Typeface$CustomFallbackBuilder;-><init>(Landroid/graphics/fonts/FontFamily;)V

    goto :goto_11

    .line 108
    :cond_23
    invoke-static {v10, v4}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Typeface$CustomFallbackBuilder;Landroid/graphics/fonts/FontFamily;)Landroid/graphics/Typeface$CustomFallbackBuilder;
    :try_end_15
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_15 .. :try_end_15} :catch_3
    .catch Ljava/io/IOException; {:try_start_15 .. :try_end_15} :catch_2

    :goto_11
    add-int/lit8 v12, v12, 0x1

    move-object/from16 v4, v16

    const/4 v11, -0x1

    goto/16 :goto_e

    .line 109
    :cond_24
    :goto_12
    :try_start_16
    invoke-static {v10}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Typeface$CustomFallbackBuilder;)Landroid/graphics/Typeface;

    move-result-object v4
    :try_end_16
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_16 .. :try_end_16} :catch_5
    .catch Ljava/io/IOException; {:try_start_16 .. :try_end_16} :catch_4

    :cond_25
    :goto_13
    if-eqz v4, :cond_27

    if-eqz v6, :cond_26

    .line 110
    :try_start_17
    invoke-virtual {v6, v4}, Lbku;->d(Landroid/graphics/Typeface;)V

    :cond_26
    sget-object v0, Lblc;->b:Lbaj;

    .line 111
    invoke-static {v1, v3, v8, v2, v5}, Lblc;->d(Landroid/content/res/Resources;ILjava/lang/String;II)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1, v4}, Lbaj;->c(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    goto/16 :goto_19

    :cond_27
    if-eqz p6, :cond_28

    iget v4, v9, Lbkr;->c:I

    if-nez v4, :cond_29

    goto :goto_14

    :cond_28
    if-nez v6, :cond_29

    :goto_14
    const/4 v4, 0x1

    goto :goto_15

    :cond_29
    const/4 v4, 0x0

    :goto_15
    if-eqz p6, :cond_2a

    iget v10, v9, Lbkr;->b:I
    :try_end_17
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_17 .. :try_end_17} :catch_3
    .catch Ljava/io/IOException; {:try_start_17 .. :try_end_17} :catch_2

    goto :goto_16

    :cond_2a
    const/4 v10, -0x1

    :goto_16
    :try_start_18
    new-instance v11, Landroid/os/Handler;

    .line 112
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v12

    invoke-direct {v11, v12}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    new-instance v12, Lblb;

    invoke-direct {v12, v6}, Lblb;-><init>(Lbku;)V

    iget-object v9, v9, Lbkr;->a:Ljava/util/List;

    new-instance v13, Lbxi;

    new-instance v14, Lblp;

    const/4 v15, 0x2

    invoke-direct {v14, v11, v15}, Lblp;-><init>(Ljava/lang/Object;I)V

    invoke-direct {v13, v12, v14}, Lbxi;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V
    :try_end_18
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_18 .. :try_end_18} :catch_5
    .catch Ljava/io/IOException; {:try_start_18 .. :try_end_18} :catch_4

    if-eqz v4, :cond_2e

    .line 113
    :try_start_19
    invoke-interface {v9}, Ljava/util/List;->size()I

    move-result v4

    const/4 v12, 0x1

    if-gt v4, v12, :cond_2d

    const/4 v11, 0x0

    .line 114
    invoke-interface {v9, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Lbma;

    sget-object v9, Lbme;->a:Lbaj;

    new-array v9, v12, [Ljava/lang/Object;

    aput-object v4, v9, v11

    .line 115
    invoke-static {v9}, Lrfl;->aa([Ljava/lang/Object;)Ljava/util/List;

    move-result-object v9

    .line 116
    invoke-static {v9, v5}, Lbme;->a(Ljava/util/List;I)Ljava/lang/String;

    move-result-object v9

    sget-object v11, Lbme;->a:Lbaj;

    .line 117
    invoke-virtual {v11, v9}, Lbaj;->b(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Landroid/graphics/Typeface;

    if-eqz v11, :cond_2b

    new-instance v0, Laekn;

    invoke-direct {v0, v11}, Laekn;-><init>(Landroid/graphics/Typeface;)V

    .line 118
    invoke-virtual {v13, v0}, Lbxi;->i(Laekn;)V

    move-object v0, v11

    goto :goto_17

    :cond_2b
    const/4 v11, -0x1

    if-eq v10, v11, :cond_2c

    .line 119
    new-instance v11, Lbmb;

    invoke-direct {v11, v9, v0, v4, v5}, Lbmb;-><init>(Ljava/lang/String;Landroid/content/Context;Lbma;I)V
    :try_end_19
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_19 .. :try_end_19} :catch_3
    .catch Ljava/io/IOException; {:try_start_19 .. :try_end_19} :catch_2

    :try_start_1a
    sget-object v0, Lbme;->b:Ljava/util/concurrent/ExecutorService;

    .line 120
    invoke-static {v0, v11, v10}, Lbon;->p(Ljava/util/concurrent/ExecutorService;Ljava/util/concurrent/Callable;I)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Laekn;

    .line 121
    invoke-virtual {v13, v0}, Lbxi;->i(Laekn;)V

    .line 122
    iget-object v0, v0, Laekn;->b:Ljava/lang/Object;
    :try_end_1a
    .catch Ljava/lang/InterruptedException; {:try_start_1a .. :try_end_1a} :catch_1
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_1a .. :try_end_1a} :catch_3
    .catch Ljava/io/IOException; {:try_start_1a .. :try_end_1a} :catch_2

    goto :goto_17

    .line 123
    :catch_1
    :try_start_1b
    new-instance v0, Laekn;

    const/4 v4, -0x3

    const/4 v10, 0x0

    invoke-direct {v0, v4, v10, v10}, Laekn;-><init>(I[B[B)V

    .line 124
    invoke-virtual {v13, v0}, Lbxi;->i(Laekn;)V

    const/4 v0, 0x0

    goto :goto_17

    :cond_2c
    const/4 v12, 0x1

    .line 125
    new-array v10, v12, [Ljava/lang/Object;

    const/16 v25, 0x0

    aput-object v4, v10, v25

    .line 126
    invoke-static {v10}, Lrfl;->aa([Ljava/lang/Object;)Ljava/util/List;

    move-result-object v4

    .line 127
    invoke-static {v9, v0, v4, v5}, Lbme;->c(Ljava/lang/String;Landroid/content/Context;Ljava/util/List;I)Laekn;

    move-result-object v0

    .line 128
    invoke-virtual {v13, v0}, Lbxi;->i(Laekn;)V

    iget-object v10, v0, Laekn;->b:Ljava/lang/Object;

    move-object v0, v10

    :goto_17
    const/4 v10, 0x0

    goto :goto_18

    .line 129
    :cond_2d
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v1, "Fallbacks with blocking fetches are not supported for performance reasons"

    .line 130
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0
    :try_end_1b
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_1b .. :try_end_1b} :catch_3
    .catch Ljava/io/IOException; {:try_start_1b .. :try_end_1b} :catch_2

    :catch_2
    move-exception v0

    move-object v3, v8

    const/4 v10, 0x0

    goto/16 :goto_1d

    :catch_3
    move-exception v0

    move-object v3, v8

    const/4 v10, 0x0

    goto/16 :goto_1e

    :cond_2e
    const/4 v10, 0x0

    .line 131
    :try_start_1c
    invoke-static {v0, v9, v5, v10, v13}, Lbme;->b(Landroid/content/Context;Ljava/util/List;ILjava/util/concurrent/Executor;Lbxi;)Landroid/graphics/Typeface;

    move-result-object v0

    goto :goto_18

    :cond_2f
    const/4 v10, 0x0

    .line 132
    sget-object v4, Lblc;->a:Lblk;

    .line 133
    check-cast v9, Lcdy;

    invoke-virtual {v4, v0, v9, v1, v5}, Lblk;->b(Landroid/content/Context;Lcdy;Landroid/content/res/Resources;I)Landroid/graphics/Typeface;

    move-result-object v0

    if-eqz v6, :cond_31

    if-eqz v0, :cond_30

    .line 134
    invoke-virtual {v6, v0}, Lbku;->d(Landroid/graphics/Typeface;)V

    goto :goto_18

    :cond_30
    const/4 v4, -0x3

    .line 135
    invoke-virtual {v6, v4}, Lbku;->c(I)V

    :cond_31
    :goto_18
    move-object v4, v0

    if-eqz v4, :cond_32

    .line 136
    sget-object v0, Lblc;->b:Lbaj;

    .line 137
    invoke-static {v1, v3, v8, v2, v5}, Lblc;->d(Landroid/content/res/Resources;ILjava/lang/String;II)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1, v4}, Lbaj;->c(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_1c
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_1c .. :try_end_1c} :catch_b
    .catch Ljava/io/IOException; {:try_start_1c .. :try_end_1c} :catch_a

    .line 138
    :cond_32
    :goto_19
    move-object v11, v4

    check-cast v11, Landroid/graphics/Typeface;

    goto :goto_20

    :catch_4
    move-exception v0

    const/4 v10, 0x0

    goto :goto_1b

    :catch_5
    move-exception v0

    const/4 v10, 0x0

    goto :goto_1c

    :catch_6
    move-exception v0

    move-object v10, v11

    goto :goto_1b

    :catch_7
    move-exception v0

    move-object v10, v11

    goto :goto_1c

    :cond_33
    move-object v10, v11

    .line 139
    :try_start_1d
    iget v4, v2, Landroid/util/TypedValue;->assetCookie:I
    :try_end_1d
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_1d .. :try_end_1d} :catch_b
    .catch Ljava/io/IOException; {:try_start_1d .. :try_end_1d} :catch_a

    move v2, v3

    move-object v3, v8

    :try_start_1e
    invoke-static/range {v0 .. v5}, Lblc;->a(Landroid/content/Context;Landroid/content/res/Resources;ILjava/lang/String;II)Landroid/graphics/Typeface;

    move-result-object v0

    if-eqz v6, :cond_35

    if-eqz v0, :cond_34

    .line 140
    invoke-virtual {v6, v0}, Lbku;->d(Landroid/graphics/Typeface;)V

    goto :goto_1a

    :cond_34
    const/4 v4, -0x3

    .line 141
    invoke-virtual {v6, v4}, Lbku;->c(I)V
    :try_end_1e
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_1e .. :try_end_1e} :catch_9
    .catch Ljava/io/IOException; {:try_start_1e .. :try_end_1e} :catch_8

    :cond_35
    :goto_1a
    move-object v11, v0

    goto :goto_20

    :catch_8
    move-exception v0

    goto :goto_1d

    :catch_9
    move-exception v0

    goto :goto_1e

    :catch_a
    move-exception v0

    :goto_1b
    move-object v3, v8

    goto :goto_1d

    :catch_b
    move-exception v0

    :goto_1c
    move-object v3, v8

    goto :goto_1e

    :catch_c
    move-exception v0

    move-object v3, v8

    move-object v10, v11

    .line 142
    :goto_1d
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v1

    const-string v2, "Failed to read xml resource "

    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    .line 143
    invoke-static {v7, v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    goto :goto_1f

    :catch_d
    move-exception v0

    move-object v3, v8

    move-object v10, v11

    .line 144
    :goto_1e
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v1

    const-string v2, "Failed to parse xml resource "

    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    .line 145
    invoke-static {v7, v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    :goto_1f
    if-eqz v6, :cond_36

    const/4 v4, -0x3

    .line 146
    invoke-virtual {v6, v4}, Lbku;->c(I)V

    :cond_36
    move-object v11, v10

    :cond_37
    :goto_20
    return-object v11

    .line 147
    :cond_38
    new-instance v0, Landroid/content/res/Resources$NotFoundException;

    new-instance v4, Ljava/lang/StringBuilder;

    const-string v5, "Resource \""

    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, v3}, Landroid/content/res/Resources;->getResourceName(I)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v1, "\" ("

    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 148
    invoke-static {v3}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v1, ") is not a Font: "

    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-direct {v0, v1}, Landroid/content/res/Resources$NotFoundException;-><init>(Ljava/lang/String;)V

    throw v0
.end method
