.class public final Lqgx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqeo;
.implements Ltuw;


# static fields
.field public static final e:Lqev;


# instance fields
.field public a:I

.field public final b:Ljava/util/List;

.field public c:Landroid/util/SparseArray;

.field public d:Landroid/util/SparseArray;

.field private final f:Lqgs;

.field private g:Lqej;

.field private h:Lqgw;

.field private i:Lwsg;

.field private j:Lqhd;

.field private k:F

.field private l:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lqev;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Lqev;-><init>([B)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lqgx;->e:Lqev;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lqgs;

    .line 5
    .line 6
    invoke-direct {v0}, Lqgs;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lqgx;->f:Lqgs;

    .line 10
    .line 11
    new-instance v0, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lqgx;->b:Ljava/util/List;

    .line 17
    .line 18
    const/high16 v0, 0x3f800000    # 1.0f

    .line 19
    .line 20
    iput v0, p0, Lqgx;->k:F

    .line 21
    .line 22
    return-void
.end method

.method public static final e(Lqgw;Landroid/content/Context;Lqgx;Ltux;Ljava/lang/String;Ljava/lang/String;)V
    .locals 3

    .line 1
    const-string v0, "param"

    .line 2
    .line 3
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    const-string v0, "item"

    .line 7
    .line 8
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lqgw;->d:Lwsg;

    .line 12
    .line 13
    invoke-virtual {p0, p1, p4, p5, v0}, Lqdy;->e(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Lwsg;)V

    .line 14
    .line 15
    .line 16
    iget-object v0, p0, Lqgw;->c:Ljava/util/ArrayList;

    .line 17
    .line 18
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    if-eqz v1, :cond_0

    .line 27
    .line 28
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    check-cast v1, Lqeb;

    .line 33
    .line 34
    iget-object v2, p0, Lqgw;->d:Lwsg;

    .line 35
    .line 36
    invoke-virtual {v1, p1, p4, p5, v2}, Lqdy;->e(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Lwsg;)V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_0
    invoke-virtual {p0}, Lqgw;->f()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    iget-object p1, p2, Lqgx;->b:Ljava/util/List;

    .line 45
    .line 46
    invoke-interface {p1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_0 .. :try_end_0} :catch_0

    .line 47
    .line 48
    .line 49
    return-void

    .line 50
    :catch_0
    move-exception p0

    .line 51
    invoke-virtual {p0}, Lorg/xmlpull/v1/XmlPullParserException;->getMessage()Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    invoke-virtual {p3, p0}, Ltux;->e(Ljava/lang/String;)Lorg/xmlpull/v1/XmlPullParserException;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    throw p0
.end method

.method private final i(Landroid/util/AttributeSet;)F
    .locals 4

    .line 1
    iget v0, p0, Lqgx;->k:F

    .line 2
    .line 3
    const/high16 v1, -0x40800000    # -1.0f

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "span"

    .line 7
    .line 8
    invoke-interface {p1, v2, v3, v1}, Landroid/util/AttributeSet;->getAttributeFloatValue(Ljava/lang/String;Ljava/lang/String;F)F

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    const/4 v1, 0x0

    .line 13
    cmpl-float v1, p1, v1

    .line 14
    .line 15
    if-gtz v1, :cond_0

    .line 16
    .line 17
    move p1, v0

    .line 18
    :cond_0
    iput p1, p0, Lqgx;->k:F

    .line 19
    .line 20
    return v0
.end method

.method private final j(Landroid/util/AttributeSet;)Lqgw;
    .locals 5

    .line 1
    iget-object v0, p0, Lqgx;->h:Lqgw;

    .line 2
    .line 3
    invoke-virtual {p0}, Lqgx;->b()Landroid/util/SparseArray;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    const/4 v2, 0x0

    .line 8
    const/4 v3, 0x0

    .line 9
    const-string v4, "template_id"

    .line 10
    .line 11
    invoke-interface {p1, v2, v4, v3}, Landroid/util/AttributeSet;->getAttributeResourceValue(Ljava/lang/String;Ljava/lang/String;I)I

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    invoke-virtual {v1, p1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    check-cast p1, Lqgw;

    .line 20
    .line 21
    if-nez p1, :cond_0

    .line 22
    .line 23
    move-object p1, v0

    .line 24
    :cond_0
    iput-object p1, p0, Lqgx;->h:Lqgw;

    .line 25
    .line 26
    return-object v0
.end method

.method private final k(Landroid/util/AttributeSet;)Lwsg;
    .locals 3

    .line 1
    iget-object v0, p0, Lqgx;->i:Lwsg;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const-string v2, "splitter"

    .line 5
    .line 6
    invoke-interface {p1, v1, v2}, Landroid/util/AttributeSet;->getAttributeValue(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    if-nez v2, :cond_1

    .line 15
    .line 16
    if-nez p1, :cond_0

    .line 17
    .line 18
    invoke-static {}, Lacyo;->g()V

    .line 19
    .line 20
    .line 21
    :cond_0
    invoke-static {p1}, Lwsg;->d(Ljava/lang/String;)Lwsg;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    invoke-virtual {p1}, Lwsg;->h()Lwsg;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    :cond_1
    if-nez v1, :cond_2

    .line 30
    .line 31
    move-object v1, v0

    .line 32
    :cond_2
    iput-object v1, p0, Lqgx;->i:Lwsg;

    .line 33
    .line 34
    return-object v0
.end method

.method private final l(Ltux;)V
    .locals 9

    .line 1
    invoke-virtual {p1}, Ltux;->a()Landroid/util/AttributeSet;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Landroid/util/AttributeSet;->getIdAttributeResourceValue(I)I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    new-instance v2, Lqgw;

    .line 11
    .line 12
    invoke-direct {v2}, Lqgw;-><init>()V

    .line 13
    .line 14
    .line 15
    iget-object v3, p0, Lqgx;->g:Lqej;

    .line 16
    .line 17
    invoke-virtual {v2, v3}, Lqgw;->g(Lqej;)V

    .line 18
    .line 19
    .line 20
    iget-object v3, p0, Lqgx;->i:Lwsg;

    .line 21
    .line 22
    iput-object v3, v2, Lqgw;->d:Lwsg;

    .line 23
    .line 24
    invoke-virtual {p1}, Ltux;->d()Ljava/util/ArrayDeque;

    .line 25
    .line 26
    .line 27
    move-result-object v3

    .line 28
    invoke-virtual {v3}, Ljava/util/ArrayDeque;->peek()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v3

    .line 32
    check-cast v3, Ljava/lang/Integer;

    .line 33
    .line 34
    if-eqz v3, :cond_0

    .line 35
    .line 36
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 37
    .line 38
    .line 39
    move-result v3

    .line 40
    goto :goto_0

    .line 41
    :cond_0
    move v3, v1

    .line 42
    :goto_0
    iput v3, v2, Lqgw;->e:I

    .line 43
    .line 44
    invoke-virtual {p1}, Ltux;->g()V

    .line 45
    .line 46
    .line 47
    iget-object v3, p1, Ltux;->a:Ltvd;

    .line 48
    .line 49
    invoke-virtual {v3}, Ltvd;->getLineNumber()I

    .line 50
    .line 51
    .line 52
    move-result v3

    .line 53
    iput v3, v2, Lqgw;->f:I

    .line 54
    .line 55
    invoke-virtual {v2, p1}, Lqgw;->h(Ltux;)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {p1, v2}, Ltux;->h(Ltuw;)V

    .line 59
    .line 60
    .line 61
    const/4 v3, 0x0

    .line 62
    iput-object v3, v2, Lqgw;->d:Lwsg;

    .line 63
    .line 64
    invoke-virtual {p0}, Lqgx;->b()Landroid/util/SparseArray;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    invoke-virtual {v3, v0}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v4

    .line 72
    check-cast v4, Lqgw;

    .line 73
    .line 74
    if-eqz v4, :cond_2

    .line 75
    .line 76
    if-eq v4, v2, :cond_3

    .line 77
    .line 78
    iget v5, v2, Lqgw;->e:I

    .line 79
    .line 80
    if-eqz v5, :cond_1

    .line 81
    .line 82
    iget v6, v4, Lqgw;->e:I

    .line 83
    .line 84
    if-ne v6, v5, :cond_1

    .line 85
    .line 86
    iget v4, v4, Lqgw;->f:I

    .line 87
    .line 88
    iget v5, v2, Lqgw;->f:I

    .line 89
    .line 90
    if-eq v4, v5, :cond_3

    .line 91
    .line 92
    :cond_1
    const/4 v4, 0x1

    .line 93
    :try_start_0
    iget-object p1, p1, Ltux;->b:Landroid/content/Context;

    .line 94
    .line 95
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    invoke-virtual {p1, v0}, Landroid/content/res/Resources;->getResourceEntryName(I)Ljava/lang/String;

    .line 100
    .line 101
    .line 102
    move-result-object p1
    :try_end_0
    .catch Landroid/content/res/Resources$NotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 103
    goto :goto_1

    .line 104
    :catch_0
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 105
    .line 106
    .line 107
    move-result-object p1

    .line 108
    new-array v5, v4, [Ljava/lang/Object;

    .line 109
    .line 110
    aput-object p1, v5, v1

    .line 111
    .line 112
    invoke-static {v5, v4}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object p1

    .line 116
    const-string v1, "0x%x"

    .line 117
    .line 118
    invoke-static {v1, p1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 119
    .line 120
    .line 121
    move-result-object p1

    .line 122
    const-string v1, "format(...)"

    .line 123
    .line 124
    invoke-static {p1, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 125
    .line 126
    .line 127
    :goto_1
    sget-object v1, Lqgy;->a:Lxhg;

    .line 128
    .line 129
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 130
    .line 131
    .line 132
    move-result-object v1

    .line 133
    const/16 v5, 0x134

    .line 134
    .line 135
    const-string v6, "SoftKeysDef.kt"

    .line 136
    .line 137
    const-string v7, "com/google/android/libraries/inputmethod/metadata/SoftKeysDef$Builder"

    .line 138
    .line 139
    const-string v8, "handleSoftKeyTemplateNode"

    .line 140
    .line 141
    invoke-interface {v1, v7, v8, v5, v6}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 142
    .line 143
    .line 144
    move-result-object v1

    .line 145
    check-cast v1, Lxhd;

    .line 146
    .line 147
    const-string v5, "Duplicated softkey template ID detected: %s (0x%x). Overriding templates is deprecated and unsupported in Kotlin DSL."

    .line 148
    .line 149
    invoke-interface {v1, v5, p1, v0}, Lxhd;->G(Ljava/lang/String;Ljava/lang/Object;I)V

    .line 150
    .line 151
    .line 152
    iget p1, p0, Lqgx;->l:I

    .line 153
    .line 154
    add-int/2addr p1, v4

    .line 155
    iput p1, p0, Lqgx;->l:I

    .line 156
    .line 157
    :cond_2
    invoke-virtual {v3, v0, v2}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 158
    .line 159
    .line 160
    :cond_3
    return-void
.end method


# virtual methods
.method public final a(Ltux;)V
    .locals 12

    .line 1
    invoke-virtual {p1}, Ltux;->c()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_17

    .line 7
    .line 8
    invoke-virtual {v0}, Ljava/lang/String;->hashCode()I

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    const/4 v3, 0x1

    .line 13
    const/4 v4, 0x0

    .line 14
    sparse-switch v2, :sswitch_data_0

    .line 15
    .line 16
    .line 17
    goto/16 :goto_7

    .line 18
    .line 19
    :sswitch_0
    const-string v2, "softkey_template"

    .line 20
    .line 21
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    if-eqz v2, :cond_16

    .line 26
    .line 27
    invoke-direct {p0, p1}, Lqgx;->l(Ltux;)V

    .line 28
    .line 29
    .line 30
    return-void

    .line 31
    :sswitch_1
    const-string v2, "unicode_range"

    .line 32
    .line 33
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    if-eqz v2, :cond_16

    .line 38
    .line 39
    invoke-virtual {p1}, Ltux;->a()Landroid/util/AttributeSet;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    const-string v2, "getAttributeSet(...)"

    .line 44
    .line 45
    invoke-static {v0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    invoke-direct {p0, v0}, Lqgx;->j(Landroid/util/AttributeSet;)Lqgw;

    .line 49
    .line 50
    .line 51
    move-result-object v2

    .line 52
    invoke-direct {p0, v0}, Lqgx;->k(Landroid/util/AttributeSet;)Lwsg;

    .line 53
    .line 54
    .line 55
    move-result-object v5

    .line 56
    invoke-direct {p0, v0}, Lqgx;->i(Landroid/util/AttributeSet;)F

    .line 57
    .line 58
    .line 59
    move-result v6

    .line 60
    sget-object v7, Lqhd;->a:Lwsg;

    .line 61
    .line 62
    iget-object v7, p0, Lqgx;->i:Lwsg;

    .line 63
    .line 64
    if-nez v0, :cond_0

    .line 65
    .line 66
    const-string v8, "attrs"

    .line 67
    .line 68
    invoke-static {v8}, Lacyo;->i(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    :cond_0
    const-string v8, "from"

    .line 72
    .line 73
    invoke-interface {v0, v4, v8}, Landroid/util/AttributeSet;->getAttributeValue(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object v8

    .line 77
    invoke-static {v8}, Lslx;->h(Ljava/lang/String;)I

    .line 78
    .line 79
    .line 80
    move-result v8

    .line 81
    if-lez v8, :cond_1

    .line 82
    .line 83
    const-string v9, "to"

    .line 84
    .line 85
    invoke-interface {v0, v4, v9}, Landroid/util/AttributeSet;->getAttributeValue(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object v9

    .line 89
    invoke-static {v9}, Lslx;->h(Ljava/lang/String;)I

    .line 90
    .line 91
    .line 92
    move-result v9

    .line 93
    if-lez v9, :cond_1

    .line 94
    .line 95
    const-string v10, "param"

    .line 96
    .line 97
    invoke-interface {v0, v4, v10}, Landroid/util/AttributeSet;->getAttributeValue(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 98
    .line 99
    .line 100
    move-result-object v10

    .line 101
    invoke-static {v10}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 102
    .line 103
    .line 104
    move-result v11

    .line 105
    if-eqz v11, :cond_2

    .line 106
    .line 107
    :cond_1
    move-object v3, v4

    .line 108
    goto/16 :goto_2

    .line 109
    .line 110
    :cond_2
    const-string v11, "skip"

    .line 111
    .line 112
    invoke-interface {v0, v4, v11}, Landroid/util/AttributeSet;->getAttributeValue(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 113
    .line 114
    .line 115
    move-result-object v0

    .line 116
    if-nez v7, :cond_3

    .line 117
    .line 118
    sget-object v7, Lqhd;->a:Lwsg;

    .line 119
    .line 120
    :cond_3
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 121
    .line 122
    .line 123
    move-result v11

    .line 124
    if-eqz v11, :cond_4

    .line 125
    .line 126
    sget-object v0, Lnih;->b:[I

    .line 127
    .line 128
    goto :goto_1

    .line 129
    :cond_4
    if-nez v7, :cond_6

    .line 130
    .line 131
    invoke-static {v0}, Lslx;->h(Ljava/lang/String;)I

    .line 132
    .line 133
    .line 134
    move-result v0

    .line 135
    if-lez v0, :cond_5

    .line 136
    .line 137
    new-array v3, v3, [I

    .line 138
    .line 139
    aput v0, v3, v1

    .line 140
    .line 141
    move-object v0, v3

    .line 142
    goto :goto_1

    .line 143
    :cond_5
    sget-object v0, Lnih;->b:[I

    .line 144
    .line 145
    goto :goto_1

    .line 146
    :cond_6
    new-instance v3, Ljava/util/ArrayList;

    .line 147
    .line 148
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 149
    .line 150
    .line 151
    invoke-virtual {v7, v0}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 152
    .line 153
    .line 154
    move-result-object v0

    .line 155
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 156
    .line 157
    .line 158
    move-result-object v0

    .line 159
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 160
    .line 161
    .line 162
    move-result v7

    .line 163
    if-eqz v7, :cond_8

    .line 164
    .line 165
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 166
    .line 167
    .line 168
    move-result-object v7

    .line 169
    check-cast v7, Ljava/lang/String;

    .line 170
    .line 171
    invoke-static {v7}, Lslx;->h(Ljava/lang/String;)I

    .line 172
    .line 173
    .line 174
    move-result v7

    .line 175
    if-lez v7, :cond_7

    .line 176
    .line 177
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 178
    .line 179
    .line 180
    move-result-object v7

    .line 181
    invoke-virtual {v3, v7}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 182
    .line 183
    .line 184
    :cond_7
    goto :goto_0

    .line 185
    :cond_8
    invoke-virtual {v3}, Ljava/util/ArrayList;->isEmpty()Z

    .line 186
    .line 187
    .line 188
    move-result v0

    .line 189
    if-eqz v0, :cond_9

    .line 190
    .line 191
    sget-object v0, Lnih;->b:[I

    .line 192
    .line 193
    goto :goto_1

    .line 194
    :cond_9
    invoke-static {v3}, Lxku;->aH(Ljava/util/Collection;)[I

    .line 195
    .line 196
    .line 197
    move-result-object v0

    .line 198
    :goto_1
    const-string v3, "splitToCodePointArray(...)"

    .line 199
    .line 200
    invoke-static {v0, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 201
    .line 202
    .line 203
    invoke-static {v0}, Ljava/util/Arrays;->sort([I)V

    .line 204
    .line 205
    .line 206
    new-instance v3, Lqhd;

    .line 207
    .line 208
    if-nez v10, :cond_a

    .line 209
    .line 210
    invoke-static {}, Lacyo;->g()V

    .line 211
    .line 212
    .line 213
    :cond_a
    invoke-direct {v3, v8, v9, v0, v10}, Lqhd;-><init>(II[ILjava/lang/String;)V

    .line 214
    .line 215
    .line 216
    :goto_2
    iput-object v3, p0, Lqgx;->j:Lqhd;

    .line 217
    .line 218
    if-eqz v3, :cond_b

    .line 219
    .line 220
    invoke-virtual {p1, p0}, Ltux;->h(Ltuw;)V

    .line 221
    .line 222
    .line 223
    iput-object v2, p0, Lqgx;->h:Lqgw;

    .line 224
    .line 225
    iput-object v5, p0, Lqgx;->i:Lwsg;

    .line 226
    .line 227
    iput v6, p0, Lqgx;->k:F

    .line 228
    .line 229
    iput-object v4, p0, Lqgx;->j:Lqhd;

    .line 230
    .line 231
    return-void

    .line 232
    :cond_b
    new-array p0, v1, [Ljava/lang/Object;

    .line 233
    .line 234
    const-string v0, "Invalid Unicode Range node"

    .line 235
    .line 236
    invoke-virtual {p1, v0, p0}, Ltux;->f(Ljava/lang/String;[Ljava/lang/Object;)Lorg/xmlpull/v1/XmlPullParserException;

    .line 237
    .line 238
    .line 239
    move-result-object p0

    .line 240
    throw p0

    .line 241
    :sswitch_2
    const-string v2, "softkey_list"

    .line 242
    .line 243
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 244
    .line 245
    .line 246
    move-result v2

    .line 247
    if-eqz v2, :cond_16

    .line 248
    .line 249
    invoke-virtual {p1}, Ltux;->a()Landroid/util/AttributeSet;

    .line 250
    .line 251
    .line 252
    move-result-object v0

    .line 253
    const-string v1, "getAttributeSet(...)"

    .line 254
    .line 255
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 256
    .line 257
    .line 258
    invoke-direct {p0, v0}, Lqgx;->j(Landroid/util/AttributeSet;)Lqgw;

    .line 259
    .line 260
    .line 261
    move-result-object v1

    .line 262
    invoke-direct {p0, v0}, Lqgx;->k(Landroid/util/AttributeSet;)Lwsg;

    .line 263
    .line 264
    .line 265
    move-result-object v2

    .line 266
    invoke-direct {p0, v0}, Lqgx;->i(Landroid/util/AttributeSet;)F

    .line 267
    .line 268
    .line 269
    move-result v0

    .line 270
    invoke-virtual {p1, p0}, Ltux;->h(Ltuw;)V

    .line 271
    .line 272
    .line 273
    iput-object v1, p0, Lqgx;->h:Lqgw;

    .line 274
    .line 275
    iput-object v2, p0, Lqgx;->i:Lwsg;

    .line 276
    .line 277
    iput v0, p0, Lqgx;->k:F

    .line 278
    .line 279
    return-void

    .line 280
    :sswitch_3
    const-string v2, "softkey"

    .line 281
    .line 282
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 283
    .line 284
    .line 285
    move-result v2

    .line 286
    if-eqz v2, :cond_16

    .line 287
    .line 288
    invoke-virtual {p1}, Ltux;->a()Landroid/util/AttributeSet;

    .line 289
    .line 290
    .line 291
    move-result-object v0

    .line 292
    const-string v2, "template_id"

    .line 293
    .line 294
    invoke-interface {v0, v4, v2, v1}, Landroid/util/AttributeSet;->getAttributeResourceValue(Ljava/lang/String;Ljava/lang/String;I)I

    .line 295
    .line 296
    .line 297
    move-result v0

    .line 298
    if-nez v0, :cond_d

    .line 299
    .line 300
    iget-object v0, p0, Lqgx;->h:Lqgw;

    .line 301
    .line 302
    if-nez v0, :cond_c

    .line 303
    .line 304
    iget-object v0, p0, Lqgx;->f:Lqgs;

    .line 305
    .line 306
    :cond_c
    move-object v2, v0

    .line 307
    goto :goto_3

    .line 308
    :cond_d
    invoke-virtual {p0}, Lqgx;->b()Landroid/util/SparseArray;

    .line 309
    .line 310
    .line 311
    move-result-object v2

    .line 312
    invoke-virtual {v2, v0}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 313
    .line 314
    .line 315
    move-result-object v2

    .line 316
    check-cast v2, Lqgw;

    .line 317
    .line 318
    if-eqz v2, :cond_15

    .line 319
    .line 320
    :goto_3
    iget-object v0, p0, Lqgx;->j:Lqhd;

    .line 321
    .line 322
    if-nez v0, :cond_f

    .line 323
    .line 324
    monitor-enter v2

    .line 325
    :try_start_0
    invoke-interface {v2}, Lqgt;->u()V

    .line 326
    .line 327
    .line 328
    iget v0, p0, Lqgx;->k:F

    .line 329
    .line 330
    invoke-interface {v2, v0}, Lqgt;->A(F)V

    .line 331
    .line 332
    .line 333
    iget-object v0, p0, Lqgx;->i:Lwsg;

    .line 334
    .line 335
    invoke-interface {v2, v0}, Lqgt;->w(Lwsg;)V

    .line 336
    .line 337
    .line 338
    invoke-interface {v2, p1}, Lqgt;->t(Ltux;)V

    .line 339
    .line 340
    .line 341
    invoke-interface {v2}, Lqeo;->d()Ljava/lang/Object;

    .line 342
    .line 343
    .line 344
    move-result-object p1

    .line 345
    move-object v0, p1

    .line 346
    check-cast v0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 347
    .line 348
    iget v0, v0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->d:I

    .line 349
    .line 350
    if-eqz v0, :cond_e

    .line 351
    .line 352
    invoke-virtual {p0}, Lqgx;->c()Landroid/util/SparseArray;

    .line 353
    .line 354
    .line 355
    move-result-object v1

    .line 356
    invoke-virtual {v1, v0, p1}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 357
    .line 358
    .line 359
    :cond_e
    iget-object p0, p0, Lqgx;->b:Ljava/util/List;

    .line 360
    .line 361
    invoke-interface {p0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 362
    .line 363
    .line 364
    monitor-exit v2

    .line 365
    goto :goto_6

    .line 366
    :catchall_0
    move-exception v0

    .line 367
    move-object p0, v0

    .line 368
    monitor-exit v2

    .line 369
    throw p0

    .line 370
    :cond_f
    instance-of v0, v2, Lqgw;

    .line 371
    .line 372
    if-eqz v0, :cond_14

    .line 373
    .line 374
    move-object v4, v2

    .line 375
    check-cast v4, Lqgw;

    .line 376
    .line 377
    iget-object v5, p1, Ltux;->b:Landroid/content/Context;

    .line 378
    .line 379
    monitor-enter v4

    .line 380
    :try_start_1
    invoke-virtual {v4}, Lqgw;->j()V

    .line 381
    .line 382
    .line 383
    iget v0, p0, Lqgx;->k:F

    .line 384
    .line 385
    invoke-virtual {v4, v0}, Lqgw;->k(F)V

    .line 386
    .line 387
    .line 388
    iget-object v0, p0, Lqgx;->i:Lwsg;

    .line 389
    .line 390
    iput-object v0, v4, Lqgw;->d:Lwsg;

    .line 391
    .line 392
    invoke-virtual {v4, p1}, Lqgw;->i(Ltux;)V

    .line 393
    .line 394
    .line 395
    iget-object v0, p0, Lqgx;->j:Lqhd;

    .line 396
    .line 397
    if-eqz v0, :cond_13

    .line 398
    .line 399
    iget v2, v0, Lqhd;->b:I

    .line 400
    .line 401
    iget v6, v0, Lqhd;->c:I

    .line 402
    .line 403
    if-le v2, v6, :cond_10

    .line 404
    .line 405
    const/4 v3, -0x1

    .line 406
    :cond_10
    add-int v10, v6, v3

    .line 407
    .line 408
    :goto_4
    if-eq v2, v10, :cond_12

    .line 409
    .line 410
    iget-object v6, v0, Lqhd;->d:[I

    .line 411
    .line 412
    if-eqz v6, :cond_11

    .line 413
    .line 414
    invoke-static {v6, v2}, Ljava/util/Arrays;->binarySearch([II)I

    .line 415
    .line 416
    .line 417
    move-result v6

    .line 418
    if-ltz v6, :cond_11

    .line 419
    .line 420
    add-int/2addr v2, v3

    .line 421
    move-object v6, p0

    .line 422
    move-object v7, p1

    .line 423
    goto :goto_5

    .line 424
    :cond_11
    iget-object v8, v0, Lqhd;->e:Ljava/lang/String;

    .line 425
    .line 426
    iget-object v6, v0, Lqhd;->f:[C

    .line 427
    .line 428
    invoke-static {v2, v6, v1}, Ljava/lang/Character;->toChars(I[CI)I

    .line 429
    .line 430
    .line 431
    move-result v7

    .line 432
    new-instance v9, Ljava/lang/String;

    .line 433
    .line 434
    invoke-direct {v9, v6, v1, v7}, Ljava/lang/String;-><init>([CII)V

    .line 435
    .line 436
    .line 437
    move-object v6, p0

    .line 438
    move-object v7, p1

    .line 439
    invoke-static/range {v4 .. v9}, Lqgx;->e(Lqgw;Landroid/content/Context;Lqgx;Ltux;Ljava/lang/String;Ljava/lang/String;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 440
    .line 441
    .line 442
    add-int/2addr v2, v3

    .line 443
    :goto_5
    move-object p0, v6

    .line 444
    move-object p1, v7

    .line 445
    goto :goto_4

    .line 446
    :cond_12
    monitor-exit v4

    .line 447
    :goto_6
    return-void

    .line 448
    :cond_13
    :try_start_2
    const-string p0, "unicodeRangeLooper is null"

    .line 449
    .line 450
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 451
    .line 452
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 453
    .line 454
    .line 455
    throw p1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 456
    :catchall_1
    move-exception v0

    .line 457
    move-object p0, v0

    .line 458
    monitor-exit v4

    .line 459
    throw p0

    .line 460
    :cond_14
    move-object v7, p1

    .line 461
    new-array p0, v1, [Ljava/lang/Object;

    .line 462
    .line 463
    const-string p1, "<unicode_range> requires a SoftKey template"

    .line 464
    .line 465
    invoke-virtual {v7, p1, p0}, Ltux;->f(Ljava/lang/String;[Ljava/lang/Object;)Lorg/xmlpull/v1/XmlPullParserException;

    .line 466
    .line 467
    .line 468
    move-result-object p0

    .line 469
    throw p0

    .line 470
    :cond_15
    move-object v7, p1

    .line 471
    const-string p0, "Undefined SoftKey template: "

    .line 472
    .line 473
    invoke-static {v0, p0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 474
    .line 475
    .line 476
    move-result-object p0

    .line 477
    new-array p1, v1, [Ljava/lang/Object;

    .line 478
    .line 479
    invoke-virtual {v7, p0, p1}, Ltux;->f(Ljava/lang/String;[Ljava/lang/Object;)Lorg/xmlpull/v1/XmlPullParserException;

    .line 480
    .line 481
    .line 482
    move-result-object p0

    .line 483
    throw p0

    .line 484
    :cond_16
    :goto_7
    move-object v7, p1

    .line 485
    const-string p0, "Unexpected xml node:"

    .line 486
    .line 487
    invoke-virtual {p0, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 488
    .line 489
    .line 490
    move-result-object p0

    .line 491
    new-array p1, v1, [Ljava/lang/Object;

    .line 492
    .line 493
    invoke-virtual {v7, p0, p1}, Ltux;->f(Ljava/lang/String;[Ljava/lang/Object;)Lorg/xmlpull/v1/XmlPullParserException;

    .line 494
    .line 495
    .line 496
    move-result-object p0

    .line 497
    throw p0

    .line 498
    :cond_17
    move-object v7, p1

    .line 499
    new-array p0, v1, [Ljava/lang/Object;

    .line 500
    .line 501
    const-string p1, "Unexpected null tagName"

    .line 502
    .line 503
    invoke-virtual {v7, p1, p0}, Ltux;->f(Ljava/lang/String;[Ljava/lang/Object;)Lorg/xmlpull/v1/XmlPullParserException;

    .line 504
    .line 505
    .line 506
    move-result-object p0

    .line 507
    throw p0

    .line 508
    nop

    .line 509
    :sswitch_data_0
    .sparse-switch
        -0x7955be0b -> :sswitch_3
        -0x59e8e758 -> :sswitch_2
        0x3f72bd5b -> :sswitch_1
        0x7f381f84 -> :sswitch_0
    .end sparse-switch
.end method

.method public final b()Landroid/util/SparseArray;
    .locals 2

    .line 1
    iget-object v0, p0, Lqgx;->d:Landroid/util/SparseArray;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Landroid/util/SparseArray;

    .line 6
    .line 7
    const/4 v1, 0x2

    .line 8
    invoke-direct {v0, v1}, Landroid/util/SparseArray;-><init>(I)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Lqgx;->d:Landroid/util/SparseArray;

    .line 12
    .line 13
    :cond_0
    return-object v0
.end method

.method public final c()Landroid/util/SparseArray;
    .locals 1

    .line 1
    iget-object v0, p0, Lqgx;->c:Landroid/util/SparseArray;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Landroid/util/SparseArray;

    .line 6
    .line 7
    invoke-direct {v0}, Landroid/util/SparseArray;-><init>()V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lqgx;->c:Landroid/util/SparseArray;

    .line 11
    .line 12
    :cond_0
    return-object v0
.end method

.method public final synthetic d()Ljava/lang/Object;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final f(Lqej;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lqgx;->g:Lqej;

    .line 2
    .line 3
    iget-object p0, p0, Lqgx;->f:Lqgs;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lqgs;->f(Lqej;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final g(Ltux;)V
    .locals 13

    .line 1
    invoke-virtual {p1}, Ltux;->a()Landroid/util/AttributeSet;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "getAttributeSet(...)"

    .line 6
    .line 7
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-interface {v0, v1}, Landroid/util/AttributeSet;->getIdAttributeResourceValue(I)I

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    iput v2, p0, Lqgx;->a:I

    .line 16
    .line 17
    const/4 v2, 0x0

    .line 18
    const-string v3, "href"

    .line 19
    .line 20
    invoke-interface {v0, v2, v3, v1}, Landroid/util/AttributeSet;->getAttributeResourceValue(Ljava/lang/String;Ljava/lang/String;I)I

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-eqz v0, :cond_4

    .line 25
    .line 26
    iget-object v2, p1, Ltux;->b:Landroid/content/Context;

    .line 27
    .line 28
    iget-object v3, p1, Ltux;->d:Lysr;

    .line 29
    .line 30
    iget-object v4, p1, Ltux;->c:Ljava/util/Map;

    .line 31
    .line 32
    iget-object v5, p0, Lqgx;->g:Lqej;

    .line 33
    .line 34
    new-instance v6, Lqgx;

    .line 35
    .line 36
    invoke-direct {v6}, Lqgx;-><init>()V

    .line 37
    .line 38
    .line 39
    invoke-virtual {v6, v5}, Lqgx;->f(Lqej;)V

    .line 40
    .line 41
    .line 42
    new-instance v5, Lqeq;

    .line 43
    .line 44
    const/4 v7, 0x3

    .line 45
    invoke-direct {v5, v6, v7}, Lqeq;-><init>(Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    invoke-static {v2, v0, v4}, Ltux;->b(Landroid/content/Context;ILjava/util/Map;)Ltux;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    :try_start_0
    iput-object v3, v0, Ltux;->d:Lysr;

    .line 53
    .line 54
    invoke-virtual {v0, v5}, Ltux;->h(Ltuw;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 55
    .line 56
    .line 57
    invoke-virtual {v0}, Ltux;->close()V

    .line 58
    .line 59
    .line 60
    new-instance v0, Lqgy;

    .line 61
    .line 62
    invoke-direct {v0, v6}, Lqgy;-><init>(Lqgx;)V

    .line 63
    .line 64
    .line 65
    iget-object v2, v0, Lqgy;->c:Landroid/util/SparseArray;

    .line 66
    .line 67
    invoke-virtual {p0}, Lqgx;->c()Landroid/util/SparseArray;

    .line 68
    .line 69
    .line 70
    move-result-object v3

    .line 71
    invoke-static {v3, v2}, Lpjh;->aX(Landroid/util/SparseArray;Landroid/util/SparseArray;)V

    .line 72
    .line 73
    .line 74
    iget-object v2, v0, Lqgy;->d:[Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 75
    .line 76
    if-nez v2, :cond_0

    .line 77
    .line 78
    const-string v3, "allSoftKeyDefs"

    .line 79
    .line 80
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    :cond_0
    iget-object v3, p0, Lqgx;->b:Ljava/util/List;

    .line 84
    .line 85
    array-length v4, v2

    .line 86
    invoke-static {v2, v4}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object v2

    .line 90
    invoke-static {v2}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 91
    .line 92
    .line 93
    move-result-object v2

    .line 94
    invoke-interface {v3, v2}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 95
    .line 96
    .line 97
    iget-object v0, v0, Lqgy;->e:Landroid/util/SparseArray;

    .line 98
    .line 99
    if-eqz v0, :cond_3

    .line 100
    .line 101
    invoke-virtual {p0}, Lqgx;->b()Landroid/util/SparseArray;

    .line 102
    .line 103
    .line 104
    move-result-object v2

    .line 105
    invoke-virtual {v0}, Landroid/util/SparseArray;->size()I

    .line 106
    .line 107
    .line 108
    move-result v3

    .line 109
    move v4, v1

    .line 110
    :goto_0
    if-ge v4, v3, :cond_3

    .line 111
    .line 112
    invoke-virtual {v0, v4}, Landroid/util/SparseArray;->keyAt(I)I

    .line 113
    .line 114
    .line 115
    move-result v5

    .line 116
    invoke-virtual {v0, v4}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    move-result-object v6

    .line 120
    check-cast v6, Lqgw;

    .line 121
    .line 122
    iget-object v7, p0, Lqgx;->g:Lqej;

    .line 123
    .line 124
    invoke-virtual {v6, v7}, Lqgw;->g(Lqej;)V

    .line 125
    .line 126
    .line 127
    invoke-virtual {v2, v5}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object v7

    .line 131
    check-cast v7, Lqgw;

    .line 132
    .line 133
    if-eqz v7, :cond_2

    .line 134
    .line 135
    if-eq v7, v6, :cond_2

    .line 136
    .line 137
    iget v8, v6, Lqgw;->e:I

    .line 138
    .line 139
    if-eqz v8, :cond_1

    .line 140
    .line 141
    iget v9, v7, Lqgw;->e:I

    .line 142
    .line 143
    if-ne v9, v8, :cond_1

    .line 144
    .line 145
    iget v7, v7, Lqgw;->f:I

    .line 146
    .line 147
    iget v6, v6, Lqgw;->f:I

    .line 148
    .line 149
    if-eq v7, v6, :cond_2

    .line 150
    .line 151
    :cond_1
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 152
    .line 153
    .line 154
    move-result-object v6

    .line 155
    const/4 v7, 0x1

    .line 156
    new-array v8, v7, [Ljava/lang/Object;

    .line 157
    .line 158
    aput-object v6, v8, v1

    .line 159
    .line 160
    invoke-static {v8, v7}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 161
    .line 162
    .line 163
    move-result-object v6

    .line 164
    const-string v8, "Duplicated softkey template ID detected in addSoftKeyDefTemplateBuilders: 0x%x. Overriding templates is deprecated and unsupported in Kotlin DSL."

    .line 165
    .line 166
    invoke-static {v8, v6}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 167
    .line 168
    .line 169
    move-result-object v6

    .line 170
    const-string v9, "format(...)"

    .line 171
    .line 172
    invoke-static {v6, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 173
    .line 174
    .line 175
    sget-object v6, Lqgy;->a:Lxhg;

    .line 176
    .line 177
    invoke-virtual {v6}, Lxgw;->c()Lxhu;

    .line 178
    .line 179
    .line 180
    move-result-object v6

    .line 181
    const/16 v9, 0x180

    .line 182
    .line 183
    const-string v10, "SoftKeysDef.kt"

    .line 184
    .line 185
    const-string v11, "com/google/android/libraries/inputmethod/metadata/SoftKeysDef$Builder"

    .line 186
    .line 187
    const-string v12, "addSoftKeyDefTemplateBuilders"

    .line 188
    .line 189
    invoke-interface {v6, v11, v12, v9, v10}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 190
    .line 191
    .line 192
    move-result-object v6

    .line 193
    check-cast v6, Lxhd;

    .line 194
    .line 195
    invoke-interface {v6, v8, v5}, Lxhd;->u(Ljava/lang/String;I)V

    .line 196
    .line 197
    .line 198
    iget v5, p0, Lqgx;->l:I

    .line 199
    .line 200
    add-int/2addr v5, v7

    .line 201
    iput v5, p0, Lqgx;->l:I

    .line 202
    .line 203
    :cond_2
    add-int/lit8 v4, v4, 0x1

    .line 204
    .line 205
    goto :goto_0

    .line 206
    :cond_3
    invoke-virtual {p0}, Lqgx;->b()Landroid/util/SparseArray;

    .line 207
    .line 208
    .line 209
    move-result-object v1

    .line 210
    invoke-static {v1, v0}, Lpjh;->aX(Landroid/util/SparseArray;Landroid/util/SparseArray;)V

    .line 211
    .line 212
    .line 213
    goto :goto_2

    .line 214
    :catchall_0
    move-exception p0

    .line 215
    :try_start_1
    invoke-virtual {v0}, Ltux;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 216
    .line 217
    .line 218
    goto :goto_1

    .line 219
    :catchall_1
    move-exception p1

    .line 220
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 221
    .line 222
    .line 223
    :goto_1
    throw p0

    .line 224
    :cond_4
    :goto_2
    invoke-virtual {p1, p0}, Ltux;->h(Ltuw;)V

    .line 225
    .line 226
    .line 227
    return-void
.end method

.method public final h()V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    iput v0, p0, Lqgx;->a:I

    .line 3
    .line 4
    iget-object v1, p0, Lqgx;->b:Ljava/util/List;

    .line 5
    .line 6
    invoke-interface {v1}, Ljava/util/List;->clear()V

    .line 7
    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    iput-object v1, p0, Lqgx;->c:Landroid/util/SparseArray;

    .line 11
    .line 12
    iput-object v1, p0, Lqgx;->d:Landroid/util/SparseArray;

    .line 13
    .line 14
    iput v0, p0, Lqgx;->l:I

    .line 15
    .line 16
    return-void
.end method

.method public final bridge synthetic t(Ltux;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method
