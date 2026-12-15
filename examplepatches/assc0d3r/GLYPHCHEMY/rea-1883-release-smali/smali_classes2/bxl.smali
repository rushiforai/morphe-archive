.class public final Lbxl;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lbxt;

.field private b:Lbxh;


# direct methods
.method public constructor <init>(Lbxt;Lbxh;Ljava/util/Set;)V
    .locals 9

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lbxl;->a:Lbxt;

    .line 5
    .line 6
    iput-object p2, p0, Lbxl;->b:Lbxh;

    .line 7
    .line 8
    invoke-interface {p3}, Ljava/util/Set;->isEmpty()Z

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    if-nez p1, :cond_0

    .line 13
    .line 14
    invoke-interface {p3}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 19
    .line 20
    .line 21
    move-result p2

    .line 22
    if-eqz p2, :cond_0

    .line 23
    .line 24
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p2

    .line 28
    check-cast p2, [I

    .line 29
    .line 30
    new-instance v1, Ljava/lang/String;

    .line 31
    .line 32
    const/4 p3, 0x0

    .line 33
    array-length v0, p2

    .line 34
    invoke-direct {v1, p2, p3, v0}, Ljava/lang/String;-><init>([III)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 38
    .line 39
    .line 40
    move-result v3

    .line 41
    const/4 v6, 0x2

    .line 42
    const/4 v8, 0x0

    .line 43
    const/4 v2, 0x0

    .line 44
    const/4 v4, 0x1

    .line 45
    const/4 v5, 0x1

    .line 46
    move-object v7, v1

    .line 47
    move-object v0, p0

    .line 48
    invoke-virtual/range {v0 .. v8}, Lbxl;->c(Ljava/lang/CharSequence;IIIZILjava/lang/String;Lbxy;)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_0
    return-void
.end method

.method public static a(Landroid/text/Editable;Landroid/view/KeyEvent;Z)Z
    .locals 6

    .line 1
    invoke-virtual {p1}, Landroid/view/KeyEvent;->getMetaState()I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    invoke-static {p1}, Landroid/view/KeyEvent;->metaStateHasNoModifiers(I)Z

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    const/4 v0, 0x0

    .line 10
    if-eqz p1, :cond_3

    .line 11
    .line 12
    invoke-static {p0}, Landroid/text/Selection;->getSelectionStart(Ljava/lang/CharSequence;)I

    .line 13
    .line 14
    .line 15
    move-result p1

    .line 16
    invoke-static {p0}, Landroid/text/Selection;->getSelectionEnd(Ljava/lang/CharSequence;)I

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    invoke-static {p1, v1}, Lbxl;->e(II)Z

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    if-nez v2, :cond_3

    .line 25
    .line 26
    const-class v2, Lbxm;

    .line 27
    .line 28
    invoke-interface {p0, p1, v1, v2}, Landroid/text/Editable;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    check-cast v1, [Lbxm;

    .line 33
    .line 34
    if-eqz v1, :cond_3

    .line 35
    .line 36
    array-length v2, v1

    .line 37
    if-lez v2, :cond_3

    .line 38
    .line 39
    move v3, v0

    .line 40
    :goto_0
    if-ge v3, v2, :cond_3

    .line 41
    .line 42
    aget-object v4, v1, v3

    .line 43
    .line 44
    invoke-interface {p0, v4}, Landroid/text/Editable;->getSpanStart(Ljava/lang/Object;)I

    .line 45
    .line 46
    .line 47
    move-result v5

    .line 48
    invoke-interface {p0, v4}, Landroid/text/Editable;->getSpanEnd(Ljava/lang/Object;)I

    .line 49
    .line 50
    .line 51
    move-result v4

    .line 52
    if-eqz p2, :cond_0

    .line 53
    .line 54
    if-eq v5, p1, :cond_2

    .line 55
    .line 56
    goto :goto_1

    .line 57
    :cond_0
    if-eq v4, p1, :cond_2

    .line 58
    .line 59
    :goto_1
    if-le p1, v5, :cond_1

    .line 60
    .line 61
    if-lt p1, v4, :cond_2

    .line 62
    .line 63
    :cond_1
    add-int/lit8 v3, v3, 0x1

    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_2
    invoke-interface {p0, v5, v4}, Landroid/text/Editable;->delete(II)Landroid/text/Editable;

    .line 67
    .line 68
    .line 69
    const/4 v0, 0x1

    .line 70
    :cond_3
    return v0
.end method

.method public static b(Landroid/view/inputmethod/InputConnection;Landroid/text/Editable;IIZ)Z
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_2

    .line 3
    .line 4
    if-ltz p2, :cond_2

    .line 5
    .line 6
    if-ltz p3, :cond_2

    .line 7
    .line 8
    invoke-static {p1}, Landroid/text/Selection;->getSelectionStart(Ljava/lang/CharSequence;)I

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    invoke-static {p1}, Landroid/text/Selection;->getSelectionEnd(Ljava/lang/CharSequence;)I

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    invoke-static {v1, v2}, Lbxl;->e(II)Z

    .line 17
    .line 18
    .line 19
    move-result v3

    .line 20
    if-nez v3, :cond_2

    .line 21
    .line 22
    if-eqz p4, :cond_0

    .line 23
    .line 24
    invoke-static {p2, v0}, Ljava/lang/Math;->max(II)I

    .line 25
    .line 26
    .line 27
    move-result p2

    .line 28
    invoke-static {p1, v1, p2}, Lrfl;->Y(Ljava/lang/CharSequence;II)I

    .line 29
    .line 30
    .line 31
    move-result p2

    .line 32
    invoke-static {p3, v0}, Ljava/lang/Math;->max(II)I

    .line 33
    .line 34
    .line 35
    move-result p3

    .line 36
    invoke-static {p1, v2, p3}, Lrfl;->Z(Ljava/lang/CharSequence;II)I

    .line 37
    .line 38
    .line 39
    move-result p3

    .line 40
    const/4 p4, -0x1

    .line 41
    if-eq p2, p4, :cond_2

    .line 42
    .line 43
    if-eq p3, p4, :cond_2

    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_0
    sub-int/2addr v1, p2

    .line 47
    invoke-static {v1, v0}, Ljava/lang/Math;->max(II)I

    .line 48
    .line 49
    .line 50
    move-result p2

    .line 51
    add-int/2addr v2, p3

    .line 52
    invoke-interface {p1}, Landroid/text/Editable;->length()I

    .line 53
    .line 54
    .line 55
    move-result p3

    .line 56
    invoke-static {v2, p3}, Ljava/lang/Math;->min(II)I

    .line 57
    .line 58
    .line 59
    move-result p3

    .line 60
    :goto_0
    const-class p4, Lbxm;

    .line 61
    .line 62
    invoke-interface {p1, p2, p3, p4}, Landroid/text/Editable;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object p4

    .line 66
    check-cast p4, [Lbxm;

    .line 67
    .line 68
    if-eqz p4, :cond_2

    .line 69
    .line 70
    array-length v1, p4

    .line 71
    if-lez v1, :cond_2

    .line 72
    .line 73
    move v2, v0

    .line 74
    :goto_1
    if-ge v2, v1, :cond_1

    .line 75
    .line 76
    aget-object v3, p4, v2

    .line 77
    .line 78
    invoke-interface {p1, v3}, Landroid/text/Editable;->getSpanStart(Ljava/lang/Object;)I

    .line 79
    .line 80
    .line 81
    move-result v4

    .line 82
    invoke-interface {p1, v3}, Landroid/text/Editable;->getSpanEnd(Ljava/lang/Object;)I

    .line 83
    .line 84
    .line 85
    move-result v3

    .line 86
    invoke-static {v4, p2}, Ljava/lang/Math;->min(II)I

    .line 87
    .line 88
    .line 89
    move-result p2

    .line 90
    invoke-static {v3, p3}, Ljava/lang/Math;->max(II)I

    .line 91
    .line 92
    .line 93
    move-result p3

    .line 94
    add-int/lit8 v2, v2, 0x1

    .line 95
    .line 96
    goto :goto_1

    .line 97
    :cond_1
    invoke-static {p2, v0}, Ljava/lang/Math;->max(II)I

    .line 98
    .line 99
    .line 100
    move-result p2

    .line 101
    invoke-interface {p1}, Landroid/text/Editable;->length()I

    .line 102
    .line 103
    .line 104
    move-result p4

    .line 105
    invoke-static {p3, p4}, Ljava/lang/Math;->min(II)I

    .line 106
    .line 107
    .line 108
    move-result p3

    .line 109
    invoke-interface {p0}, Landroid/view/inputmethod/InputConnection;->beginBatchEdit()Z

    .line 110
    .line 111
    .line 112
    invoke-interface {p1, p2, p3}, Landroid/text/Editable;->delete(II)Landroid/text/Editable;

    .line 113
    .line 114
    .line 115
    invoke-interface {p0}, Landroid/view/inputmethod/InputConnection;->endBatchEdit()Z

    .line 116
    .line 117
    .line 118
    const/4 v0, 0x1

    .line 119
    :cond_2
    return v0
.end method

.method private final d(Ljava/lang/CharSequence;IILbxw;)Z
    .locals 6

    .line 1
    invoke-virtual {p4}, Lbxw;->c()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    const/4 v2, 0x2

    .line 7
    const/4 v3, 0x1

    .line 8
    if-nez v0, :cond_4

    .line 9
    .line 10
    iget-object p0, p0, Lbxl;->b:Lbxh;

    .line 11
    .line 12
    invoke-virtual {p4}, Lbxw;->g()Labqk;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    const/16 v4, 0x8

    .line 17
    .line 18
    invoke-virtual {v0, v4}, Labqk;->d(I)I

    .line 19
    .line 20
    .line 21
    move-result v4

    .line 22
    if-eqz v4, :cond_0

    .line 23
    .line 24
    iget-object v5, v0, Labqk;->b:Ljava/lang/Object;

    .line 25
    .line 26
    iget v0, v0, Labqk;->a:I

    .line 27
    .line 28
    add-int/2addr v4, v0

    .line 29
    check-cast v5, Ljava/nio/ByteBuffer;

    .line 30
    .line 31
    invoke-virtual {v5, v4}, Ljava/nio/ByteBuffer;->getShort(I)S

    .line 32
    .line 33
    .line 34
    :cond_0
    sget-object v0, Lbxe;->a:Ljava/lang/ThreadLocal;

    .line 35
    .line 36
    invoke-virtual {v0}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v4

    .line 40
    if-nez v4, :cond_1

    .line 41
    .line 42
    new-instance v4, Ljava/lang/StringBuilder;

    .line 43
    .line 44
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    .line 45
    .line 46
    .line 47
    invoke-virtual {v0, v4}, Ljava/lang/ThreadLocal;->set(Ljava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    :cond_1
    invoke-virtual {v0}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    check-cast v0, Ljava/lang/StringBuilder;

    .line 55
    .line 56
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->setLength(I)V

    .line 57
    .line 58
    .line 59
    :goto_0
    if-ge p2, p3, :cond_2

    .line 60
    .line 61
    invoke-interface {p1, p2}, Ljava/lang/CharSequence;->charAt(I)C

    .line 62
    .line 63
    .line 64
    move-result v4

    .line 65
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    add-int/lit8 p2, p2, 0x1

    .line 69
    .line 70
    goto :goto_0

    .line 71
    :cond_2
    check-cast p0, Lbxe;

    .line 72
    .line 73
    iget-object p0, p0, Lbxe;->b:Landroid/text/TextPaint;

    .line 74
    .line 75
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    move-result-object p1

    .line 79
    invoke-virtual {p0, p1}, Landroid/graphics/Paint;->hasGlyph(Ljava/lang/String;)Z

    .line 80
    .line 81
    .line 82
    move-result p0

    .line 83
    iget p1, p4, Lbxw;->c:I

    .line 84
    .line 85
    and-int/lit8 p1, p1, 0x4

    .line 86
    .line 87
    if-eqz p0, :cond_3

    .line 88
    .line 89
    or-int/2addr p1, v2

    .line 90
    goto :goto_1

    .line 91
    :cond_3
    or-int/2addr p1, v3

    .line 92
    :goto_1
    iput p1, p4, Lbxw;->c:I

    .line 93
    .line 94
    :cond_4
    invoke-virtual {p4}, Lbxw;->c()I

    .line 95
    .line 96
    .line 97
    move-result p0

    .line 98
    if-ne p0, v2, :cond_5

    .line 99
    .line 100
    move v1, v3

    .line 101
    :cond_5
    return v1
.end method

.method private static e(II)Z
    .locals 1

    .line 1
    const/4 v0, -0x1

    .line 2
    if-eq p0, v0, :cond_0

    .line 3
    .line 4
    if-eq p1, v0, :cond_0

    .line 5
    .line 6
    if-ne p0, p1, :cond_0

    .line 7
    .line 8
    const/4 p0, 0x0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x1

    .line 11
    :goto_0
    return p0
.end method

.method private static f(Lbxy;Ljava/lang/CharSequence;IILbxw;)Lbxy;
    .locals 1

    .line 1
    iget v0, p4, Lbxw;->c:I

    .line 2
    .line 3
    and-int/lit8 v0, v0, 0x4

    .line 4
    .line 5
    if-gtz v0, :cond_2

    .line 6
    .line 7
    if-nez p0, :cond_1

    .line 8
    .line 9
    new-instance p0, Lbxy;

    .line 10
    .line 11
    instance-of v0, p1, Landroid/text/Spannable;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    check-cast p1, Landroid/text/Spannable;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    new-instance v0, Landroid/text/SpannableString;

    .line 19
    .line 20
    invoke-direct {v0, p1}, Landroid/text/SpannableString;-><init>(Ljava/lang/CharSequence;)V

    .line 21
    .line 22
    .line 23
    move-object p1, v0

    .line 24
    :goto_0
    invoke-direct {p0, p1}, Lbxy;-><init>(Landroid/text/Spannable;)V

    .line 25
    .line 26
    .line 27
    :cond_1
    new-instance p1, Lbxm;

    .line 28
    .line 29
    invoke-direct {p1, p4}, Lbxm;-><init>(Lbxw;)V

    .line 30
    .line 31
    .line 32
    const/16 p4, 0x21

    .line 33
    .line 34
    invoke-virtual {p0, p1, p2, p3, p4}, Lbxy;->setSpan(Ljava/lang/Object;III)V

    .line 35
    .line 36
    .line 37
    :cond_2
    return-object p0
.end method


# virtual methods
.method public final c(Ljava/lang/CharSequence;IIIZILjava/lang/String;Lbxy;)Ljava/lang/Object;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move/from16 v2, p3

    .line 6
    .line 7
    move/from16 v3, p4

    .line 8
    .line 9
    move/from16 v4, p6

    .line 10
    .line 11
    move-object/from16 v5, p7

    .line 12
    .line 13
    move/from16 v7, p2

    .line 14
    .line 15
    if-ge v7, v2, :cond_0

    .line 16
    .line 17
    invoke-static/range {p1 .. p2}, Ljava/lang/Character;->codePointAt(Ljava/lang/CharSequence;I)I

    .line 18
    .line 19
    .line 20
    move-result v8

    .line 21
    invoke-static {v8}, Ljava/lang/Character;->charCount(I)I

    .line 22
    .line 23
    .line 24
    move-result v9

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    const/4 v8, 0x0

    .line 27
    const/4 v9, 0x0

    .line 28
    :goto_0
    const/4 v11, 0x1

    .line 29
    move v12, v8

    .line 30
    move v13, v9

    .line 31
    move v14, v13

    .line 32
    move/from16 v16, v11

    .line 33
    .line 34
    const/4 v6, 0x0

    .line 35
    const/4 v15, 0x0

    .line 36
    move-object/from16 v9, p8

    .line 37
    .line 38
    move v8, v7

    .line 39
    :goto_1
    if-ge v7, v2, :cond_11

    .line 40
    .line 41
    if-ge v15, v3, :cond_11

    .line 42
    .line 43
    if-eqz v16, :cond_11

    .line 44
    .line 45
    if-eqz v6, :cond_1

    .line 46
    .line 47
    iget v10, v6, Lbxk;->a:I

    .line 48
    .line 49
    if-ne v10, v11, :cond_6

    .line 50
    .line 51
    :cond_1
    invoke-static {v12}, Lbxt;->d(I)Z

    .line 52
    .line 53
    .line 54
    move-result v8

    .line 55
    if-nez v8, :cond_5

    .line 56
    .line 57
    add-int/2addr v7, v13

    .line 58
    :goto_2
    if-ge v7, v2, :cond_5

    .line 59
    .line 60
    invoke-interface {v1, v7}, Ljava/lang/CharSequence;->charAt(I)C

    .line 61
    .line 62
    .line 63
    move-result v8

    .line 64
    const v10, 0xd800

    .line 65
    .line 66
    .line 67
    if-ge v8, v10, :cond_3

    .line 68
    .line 69
    invoke-static {v8}, Lbxt;->d(I)Z

    .line 70
    .line 71
    .line 72
    move-result v10

    .line 73
    if-nez v10, :cond_2

    .line 74
    .line 75
    add-int/lit8 v7, v7, 0x1

    .line 76
    .line 77
    goto :goto_3

    .line 78
    :cond_2
    move v12, v8

    .line 79
    move v13, v11

    .line 80
    goto :goto_4

    .line 81
    :cond_3
    invoke-static {v1, v7}, Ljava/lang/Character;->codePointAt(Ljava/lang/CharSequence;I)I

    .line 82
    .line 83
    .line 84
    move-result v8

    .line 85
    invoke-static {v8}, Lbxt;->d(I)Z

    .line 86
    .line 87
    .line 88
    move-result v10

    .line 89
    if-nez v10, :cond_4

    .line 90
    .line 91
    invoke-static {v8}, Ljava/lang/Character;->charCount(I)I

    .line 92
    .line 93
    .line 94
    move-result v8

    .line 95
    add-int/2addr v7, v8

    .line 96
    :goto_3
    goto :goto_2

    .line 97
    :cond_4
    invoke-static {v8}, Ljava/lang/Character;->charCount(I)I

    .line 98
    .line 99
    .line 100
    move-result v10

    .line 101
    move v12, v8

    .line 102
    move v13, v10

    .line 103
    :cond_5
    :goto_4
    move v8, v7

    .line 104
    if-ge v7, v2, :cond_11

    .line 105
    .line 106
    move v14, v13

    .line 107
    :cond_6
    if-nez v6, :cond_7

    .line 108
    .line 109
    iget-object v6, v0, Lbxl;->a:Lbxt;

    .line 110
    .line 111
    new-instance v10, Lbxk;

    .line 112
    .line 113
    invoke-direct {v10, v6}, Lbxk;-><init>(Lbxt;)V

    .line 114
    .line 115
    .line 116
    move-object v6, v10

    .line 117
    :cond_7
    invoke-virtual {v6, v12}, Lbxk;->a(I)I

    .line 118
    .line 119
    .line 120
    move-result v10

    .line 121
    if-eq v10, v11, :cond_e

    .line 122
    .line 123
    const/4 v11, 0x2

    .line 124
    if-eq v10, v11, :cond_d

    .line 125
    .line 126
    if-nez p5, :cond_8

    .line 127
    .line 128
    iget-object v10, v6, Lbxk;->c:Lbxw;

    .line 129
    .line 130
    invoke-direct {v0, v1, v8, v7, v10}, Lbxl;->d(Ljava/lang/CharSequence;IILbxw;)Z

    .line 131
    .line 132
    .line 133
    move-result v10

    .line 134
    if-nez v10, :cond_c

    .line 135
    .line 136
    :cond_8
    const/4 v10, 0x1

    .line 137
    if-ne v4, v10, :cond_9

    .line 138
    .line 139
    if-gtz v8, :cond_a

    .line 140
    .line 141
    if-gtz v7, :cond_13

    .line 142
    .line 143
    goto :goto_5

    .line 144
    :cond_9
    const/4 v11, 0x2

    .line 145
    if-ne v4, v11, :cond_b

    .line 146
    .line 147
    invoke-interface {v1, v8, v7}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 148
    .line 149
    .line 150
    move-result-object v10

    .line 151
    invoke-static {v10, v5}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 152
    .line 153
    .line 154
    move-result v10

    .line 155
    if-eqz v10, :cond_c

    .line 156
    .line 157
    iget-object v10, v6, Lbxk;->c:Lbxw;

    .line 158
    .line 159
    invoke-virtual {v10}, Lbxw;->f()V

    .line 160
    .line 161
    .line 162
    :cond_a
    const/16 v16, 0x0

    .line 163
    .line 164
    goto :goto_6

    .line 165
    :cond_b
    iget-object v10, v6, Lbxk;->c:Lbxw;

    .line 166
    .line 167
    invoke-static {v9, v1, v8, v7, v10}, Lbxl;->f(Lbxy;Ljava/lang/CharSequence;IILbxw;)Lbxy;

    .line 168
    .line 169
    .line 170
    move-result-object v9

    .line 171
    add-int/lit8 v15, v15, 0x1

    .line 172
    .line 173
    :cond_c
    :goto_5
    move v8, v7

    .line 174
    move v13, v14

    .line 175
    goto :goto_6

    .line 176
    :cond_d
    add-int/2addr v7, v14

    .line 177
    if-ge v7, v2, :cond_10

    .line 178
    .line 179
    invoke-static {v1, v7}, Ljava/lang/Character;->codePointAt(Ljava/lang/CharSequence;I)I

    .line 180
    .line 181
    .line 182
    move-result v10

    .line 183
    invoke-static {v10}, Ljava/lang/Character;->charCount(I)I

    .line 184
    .line 185
    .line 186
    move-result v11

    .line 187
    move v12, v10

    .line 188
    move v14, v11

    .line 189
    goto :goto_6

    .line 190
    :cond_e
    add-int/2addr v8, v13

    .line 191
    if-ge v8, v2, :cond_f

    .line 192
    .line 193
    invoke-static {v1, v8}, Ljava/lang/Character;->codePointAt(Ljava/lang/CharSequence;I)I

    .line 194
    .line 195
    .line 196
    move-result v7

    .line 197
    invoke-static {v7}, Ljava/lang/Character;->charCount(I)I

    .line 198
    .line 199
    .line 200
    move-result v10

    .line 201
    move v12, v7

    .line 202
    move v7, v8

    .line 203
    move v13, v10

    .line 204
    move v14, v13

    .line 205
    goto :goto_6

    .line 206
    :cond_f
    move v7, v8

    .line 207
    :cond_10
    :goto_6
    const/4 v11, 0x1

    .line 208
    goto/16 :goto_1

    .line 209
    .line 210
    :cond_11
    if-eqz v6, :cond_17

    .line 211
    .line 212
    invoke-virtual {v6}, Lbxk;->d()Z

    .line 213
    .line 214
    .line 215
    move-result v2

    .line 216
    if-eqz v2, :cond_17

    .line 217
    .line 218
    if-ge v15, v3, :cond_17

    .line 219
    .line 220
    if-eqz v16, :cond_17

    .line 221
    .line 222
    if-nez p5, :cond_12

    .line 223
    .line 224
    invoke-virtual {v6}, Lbxk;->b()Lbxw;

    .line 225
    .line 226
    .line 227
    move-result-object v2

    .line 228
    invoke-direct {v0, v1, v8, v7, v2}, Lbxl;->d(Ljava/lang/CharSequence;IILbxw;)Z

    .line 229
    .line 230
    .line 231
    move-result v0

    .line 232
    if-nez v0, :cond_17

    .line 233
    .line 234
    :cond_12
    const/4 v10, 0x1

    .line 235
    if-ne v4, v10, :cond_15

    .line 236
    .line 237
    if-gtz v8, :cond_14

    .line 238
    .line 239
    if-lez v7, :cond_14

    .line 240
    .line 241
    :cond_13
    new-instance v10, Lbos;

    .line 242
    .line 243
    invoke-direct {v10}, Ljava/lang/Object;-><init>()V

    .line 244
    .line 245
    .line 246
    goto :goto_9

    .line 247
    :cond_14
    const/4 v10, 0x1

    .line 248
    const/4 v11, 0x1

    .line 249
    goto :goto_8

    .line 250
    :cond_15
    const/4 v11, 0x2

    .line 251
    if-ne v4, v11, :cond_16

    .line 252
    .line 253
    invoke-interface {v1, v8, v7}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 254
    .line 255
    .line 256
    move-result-object v0

    .line 257
    invoke-static {v0, v5}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 258
    .line 259
    .line 260
    move-result v0

    .line 261
    if-eqz v0, :cond_18

    .line 262
    .line 263
    invoke-virtual {v6}, Lbxk;->b()Lbxw;

    .line 264
    .line 265
    .line 266
    move-result-object v0

    .line 267
    invoke-virtual {v0}, Lbxw;->f()V

    .line 268
    .line 269
    .line 270
    goto :goto_7

    .line 271
    :cond_16
    invoke-virtual {v6}, Lbxk;->b()Lbxw;

    .line 272
    .line 273
    .line 274
    move-result-object v0

    .line 275
    invoke-static {v9, v1, v8, v7, v0}, Lbxl;->f(Lbxy;Ljava/lang/CharSequence;IILbxw;)Lbxy;

    .line 276
    .line 277
    .line 278
    move-result-object v9

    .line 279
    :cond_17
    move v11, v4

    .line 280
    :cond_18
    :goto_7
    const/4 v10, 0x1

    .line 281
    :goto_8
    if-ne v11, v10, :cond_19

    .line 282
    .line 283
    const/4 v10, 0x0

    .line 284
    goto :goto_9

    .line 285
    :cond_19
    move-object v10, v9

    .line 286
    :goto_9
    return-object v10
.end method
