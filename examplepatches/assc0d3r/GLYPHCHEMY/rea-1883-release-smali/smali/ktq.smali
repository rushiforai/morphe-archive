.class public Lktq;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static volatile k:Lsmo;

.field public static volatile l:Lsmo;

.field public static volatile m:Lsmo;


# direct methods
.method private constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public constructor <init>([C)V
    .locals 0

    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static a(Lsei;I)Ljava/lang/Integer;
    .locals 3

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lsei;->e:Ljava/util/Set;

    .line 7
    .line 8
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-eqz v1, :cond_1

    .line 17
    .line 18
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    move-object v2, v1

    .line 23
    check-cast v2, Ljava/lang/Number;

    .line 24
    .line 25
    invoke-virtual {v2}, Ljava/lang/Number;->intValue()I

    .line 26
    .line 27
    .line 28
    move-result v2

    .line 29
    if-gt v2, p1, :cond_0

    .line 30
    .line 31
    invoke-interface {v0, v1}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    :cond_0
    goto :goto_0

    .line 35
    :cond_1
    invoke-static {v0}, Lzws;->aJ(Ljava/lang/Iterable;)Ljava/lang/Comparable;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    check-cast p0, Ljava/lang/Integer;

    .line 40
    .line 41
    return-object p0
.end method

.method public static synthetic d(I)Ljava/lang/String;
    .locals 0

    .line 1
    packed-switch p0, :pswitch_data_0

    .line 2
    .line 3
    .line 4
    :pswitch_0
    const-string p0, "null"

    .line 5
    .line 6
    goto :goto_0

    .line 7
    :pswitch_1
    const-string p0, "SMART_EDIT_OPEN_LEARNING_CENTER"

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :pswitch_2
    const-string p0, "WRITING_TOOLS_STYLE_REPHRASE"

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :pswitch_3
    const-string p0, "WRITING_TOOLS_USE_THIS"

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :pswitch_4
    const-string p0, "SMART_EDIT_APPLY"

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :pswitch_5
    const-string p0, "PROOFREAD_MORE_RESULTS"

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :pswitch_6
    const-string p0, "GENERATE"

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :pswitch_7
    const-string p0, "EDIT"

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :pswitch_8
    const-string p0, "PROOFREAD"

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :pswitch_9
    const-string p0, "READ_BACK"

    .line 32
    .line 33
    goto :goto_0

    .line 34
    :pswitch_a
    const-string p0, "DELETE_LAST_WORD_OR_PUNCTUATION"

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :pswitch_b
    const-string p0, "UNDO"

    .line 38
    .line 39
    goto :goto_0

    .line 40
    :pswitch_c
    const-string p0, "DELETE_SELECTION"

    .line 41
    .line 42
    goto :goto_0

    .line 43
    :pswitch_d
    const-string p0, "DELETE_ALL"

    .line 44
    .line 45
    goto :goto_0

    .line 46
    :pswitch_e
    const-string p0, "DELETE_LAST_WORD"

    .line 47
    .line 48
    goto :goto_0

    .line 49
    :pswitch_f
    const-string p0, "DELETE_LAST_SENTENCE"

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :pswitch_10
    const-string p0, "DELETE_CURRENT_ORATION"

    .line 53
    .line 54
    goto :goto_0

    .line 55
    :pswitch_11
    const-string p0, "SEND"

    .line 56
    .line 57
    goto :goto_0

    .line 58
    :pswitch_12
    const-string p0, "SEARCH"

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :pswitch_13
    const-string p0, "PREVIOUS"

    .line 62
    .line 63
    goto :goto_0

    .line 64
    :pswitch_14
    const-string p0, "NEXT"

    .line 65
    .line 66
    goto :goto_0

    .line 67
    :pswitch_15
    const-string p0, "GO"

    .line 68
    .line 69
    goto :goto_0

    .line 70
    :pswitch_16
    const-string p0, "DONE"

    .line 71
    .line 72
    goto :goto_0

    .line 73
    :pswitch_17
    const-string p0, "UNKNOWN"

    .line 74
    .line 75
    goto :goto_0

    .line 76
    :pswitch_18
    const-string p0, "UNRECOGNIZED"

    .line 77
    .line 78
    :goto_0
    return-object p0

    .line 79
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_18
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_0
        :pswitch_0
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
    .end packed-switch
.end method

.method public static e(I)I
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-ne p0, v0, :cond_0

    .line 3
    .line 4
    invoke-static {}, Laaxv;->b()I

    .line 5
    .line 6
    .line 7
    move-result p0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    add-int/lit8 p0, p0, -0x2

    .line 10
    .line 11
    :goto_0
    return p0
.end method

.method public static f(I)I
    .locals 1

    .line 1
    const/16 v0, 0xd

    .line 2
    .line 3
    if-lt p0, v0, :cond_0

    .line 4
    .line 5
    const/16 v0, 0x18

    .line 6
    .line 7
    if-le p0, v0, :cond_1

    .line 8
    .line 9
    :cond_0
    if-ltz p0, :cond_2

    .line 10
    .line 11
    const/16 v0, 0xa

    .line 12
    .line 13
    if-gt p0, v0, :cond_2

    .line 14
    .line 15
    :cond_1
    add-int/lit8 p0, p0, 0x2

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_2
    const/4 p0, 0x0

    .line 19
    :goto_0
    return p0
.end method

.method public static g(I)I
    .locals 1

    .line 1
    if-ltz p0, :cond_0

    .line 2
    .line 3
    const/4 v0, 0x3

    .line 4
    if-gt p0, v0, :cond_0

    .line 5
    .line 6
    add-int/lit8 p0, p0, 0x2

    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method

.method public static synthetic h(Laawz;)Llhc;
    .locals 1

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "builder"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    new-instance v0, Llhc;

    .line 9
    .line 10
    invoke-direct {v0, p0}, Llhc;-><init>(Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    return-object v0
.end method

.method public static synthetic i(Laawz;)Llhc;
    .locals 1

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "builder"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    new-instance v0, Llhc;

    .line 9
    .line 10
    invoke-direct {v0, p0}, Llhc;-><init>(Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    return-object v0
.end method


# virtual methods
.method public b(Landroid/content/Context;Landroid/os/Looper;Llmn;Ljava/lang/Object;Lljn;Lljo;)Llje;
    .locals 0
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation

    .line 1
    invoke-virtual/range {p0 .. p6}, Lktq;->c(Landroid/content/Context;Landroid/os/Looper;Llmn;Ljava/lang/Object;Llkr;Llls;)Llje;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public c(Landroid/content/Context;Landroid/os/Looper;Llmn;Ljava/lang/Object;Llkr;Llls;)Llje;
    .locals 0

    .line 1
    new-instance p0, Ljava/lang/UnsupportedOperationException;

    .line 2
    .line 3
    const-string p1, "buildClient must be implemented"

    .line 4
    .line 5
    invoke-direct {p0, p1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    throw p0
.end method
