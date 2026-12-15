.class public Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;
.super Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;
.source "PG"


# static fields
.field private static final gg:Lxhg;


# instance fields
.field public E:J

.field public F:Z

.field public G:Landroid/view/inputmethod/EditorInfo;

.field protected H:Ljava/lang/Object;

.field protected I:Lppr;

.field private final b:Ljava/util/EnumMap;

.field private final c:Ljava/util/EnumSet;

.field private d:J

.field private e:I

.field private final f:Lpot;

.field private final g:Lpot;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/keyboard/impl/Keyboard"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->gg:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;)V
    .locals 0

    .line 1
    invoke-direct/range {p0 .. p5}, Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;-><init>(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;)V

    .line 2
    .line 3
    .line 4
    new-instance p2, Ljava/util/EnumMap;

    .line 5
    .line 6
    const-class p4, Lqgi;

    .line 7
    .line 8
    invoke-direct {p2, p4}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 9
    .line 10
    .line 11
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->b:Ljava/util/EnumMap;

    .line 12
    .line 13
    invoke-static {p4}, Ljava/util/EnumSet;->noneOf(Ljava/lang/Class;)Ljava/util/EnumSet;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->c:Ljava/util/EnumSet;

    .line 18
    .line 19
    new-instance p2, Lpos;

    .line 20
    .line 21
    invoke-direct {p2, p0}, Lpos;-><init>(Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;)V

    .line 22
    .line 23
    .line 24
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->f:Lpot;

    .line 25
    .line 26
    new-instance p2, Lppg;

    .line 27
    .line 28
    const/4 p4, 0x1

    .line 29
    invoke-direct {p2, p0, p4}, Lppg;-><init>(Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;I)V

    .line 30
    .line 31
    .line 32
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->g:Lpot;

    .line 33
    .line 34
    const-wide/16 p4, 0x0

    .line 35
    .line 36
    iput-wide p4, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->E:J

    .line 37
    .line 38
    iput-wide p4, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->d:J

    .line 39
    .line 40
    iget-object p2, p3, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->l:Lqfq;

    .line 41
    .line 42
    sget-object p4, Lqfq;->a:Lqfq;

    .line 43
    .line 44
    if-eq p2, p4, :cond_0

    .line 45
    .line 46
    iget-object p2, p3, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->m:Lqge;

    .line 47
    .line 48
    invoke-static {p1, p2}, Lppr;->a(Landroid/content/Context;Lqge;)Lppr;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->I:Lppr;

    .line 53
    .line 54
    :cond_0
    return-void
.end method

.method private final G(Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;Lpot;)Lpou;
    .locals 7

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->A:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 4
    .line 5
    if-eqz v3, :cond_0

    .line 6
    .line 7
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->y:Landroid/content/Context;

    .line 8
    .line 9
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->z:Lpnq;

    .line 10
    .line 11
    new-instance v6, Lpou;

    .line 12
    .line 13
    new-instance v0, Lppe;

    .line 14
    .line 15
    move-object v5, p0

    .line 16
    move-object v4, p1

    .line 17
    invoke-direct/range {v0 .. v5}, Lppe;-><init>(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;Lpnp;)V

    .line 18
    .line 19
    .line 20
    invoke-direct {v6, p2, v4, v0}, Lpou;-><init>(Lpot;Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;Lppe;)V

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    const/4 v6, 0x0

    .line 25
    :goto_0
    return-object v6
.end method

.method private static gC(I)J
    .locals 2

    .line 1
    packed-switch p0, :pswitch_data_0

    .line 2
    .line 3
    .line 4
    sget-wide v0, Lqgd;->k:J

    .line 5
    .line 6
    goto :goto_0

    .line 7
    :pswitch_0
    sget-wide v0, Lqgd;->q:J

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :pswitch_1
    sget-wide v0, Lqgd;->p:J

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :pswitch_2
    sget-wide v0, Lqgd;->o:J

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :pswitch_3
    sget-wide v0, Lqgd;->n:J

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :pswitch_4
    sget-wide v0, Lqgd;->m:J

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :pswitch_5
    sget-wide v0, Lqgd;->l:J

    .line 23
    .line 24
    :goto_0
    return-wide v0

    .line 25
    :pswitch_data_0
    .packed-switch 0x2
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method


# virtual methods
.method protected C()J
    .locals 7

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;->z:Lpnq;

    .line 2
    .line 3
    iget-wide v1, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;->C:J

    .line 4
    .line 5
    const-wide/16 v3, 0x0

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-interface {v0}, Lpnq;->i()J

    .line 10
    .line 11
    .line 12
    move-result-wide v5

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    move-wide v5, v3

    .line 15
    :goto_0
    or-long/2addr v1, v5

    .line 16
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;->A:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 17
    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    iget-wide v3, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->g:J

    .line 21
    .line 22
    :cond_1
    or-long/2addr v1, v3

    .line 23
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->G:Landroid/view/inputmethod/EditorInfo;

    .line 24
    .line 25
    if-eqz v0, :cond_c

    .line 26
    .line 27
    invoke-static {v0}, Lodi;->C(Landroid/view/inputmethod/EditorInfo;)Z

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    const/16 v3, 0x20

    .line 32
    .line 33
    const/16 v4, 0x10

    .line 34
    .line 35
    if-eqz v0, :cond_5

    .line 36
    .line 37
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->G:Landroid/view/inputmethod/EditorInfo;

    .line 38
    .line 39
    if-eqz v0, :cond_5

    .line 40
    .line 41
    iget v0, v0, Landroid/view/inputmethod/EditorInfo;->inputType:I

    .line 42
    .line 43
    and-int/lit16 v0, v0, 0xff0

    .line 44
    .line 45
    if-eq v0, v4, :cond_4

    .line 46
    .line 47
    if-eq v0, v3, :cond_3

    .line 48
    .line 49
    const/16 v5, 0x40

    .line 50
    .line 51
    if-eq v0, v5, :cond_2

    .line 52
    .line 53
    const/16 v5, 0xd0

    .line 54
    .line 55
    if-eq v0, v5, :cond_3

    .line 56
    .line 57
    goto :goto_2

    .line 58
    :cond_2
    sget-wide v5, Lqgd;->j:J

    .line 59
    .line 60
    goto :goto_1

    .line 61
    :cond_3
    sget-wide v5, Lqgd;->g:J

    .line 62
    .line 63
    goto :goto_1

    .line 64
    :cond_4
    sget-wide v5, Lqgd;->f:J

    .line 65
    .line 66
    :goto_1
    or-long/2addr v1, v5

    .line 67
    :cond_5
    :goto_2
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->G:Landroid/view/inputmethod/EditorInfo;

    .line 68
    .line 69
    invoke-static {v0}, Lodi;->J(Landroid/view/inputmethod/EditorInfo;)Z

    .line 70
    .line 71
    .line 72
    move-result v0

    .line 73
    if-eqz v0, :cond_6

    .line 74
    .line 75
    const-wide/32 v5, 0x8000

    .line 76
    .line 77
    .line 78
    or-long/2addr v1, v5

    .line 79
    :cond_6
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->G:Landroid/view/inputmethod/EditorInfo;

    .line 80
    .line 81
    invoke-static {v0}, Lodi;->D(Landroid/view/inputmethod/EditorInfo;)Z

    .line 82
    .line 83
    .line 84
    move-result v0

    .line 85
    if-eqz v0, :cond_8

    .line 86
    .line 87
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->G:Landroid/view/inputmethod/EditorInfo;

    .line 88
    .line 89
    if-eqz v0, :cond_8

    .line 90
    .line 91
    iget v0, v0, Landroid/view/inputmethod/EditorInfo;->inputType:I

    .line 92
    .line 93
    and-int/lit16 v0, v0, 0xff0

    .line 94
    .line 95
    if-eq v0, v4, :cond_7

    .line 96
    .line 97
    if-ne v0, v3, :cond_8

    .line 98
    .line 99
    sget-wide v3, Lqgd;->i:J

    .line 100
    .line 101
    goto :goto_3

    .line 102
    :cond_7
    sget-wide v3, Lqgd;->h:J

    .line 103
    .line 104
    :goto_3
    or-long/2addr v1, v3

    .line 105
    :cond_8
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->y:Landroid/content/Context;

    .line 106
    .line 107
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->G:Landroid/view/inputmethod/EditorInfo;

    .line 108
    .line 109
    invoke-static {v0, v3}, Lodi;->u(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 110
    .line 111
    .line 112
    move-result v0

    .line 113
    if-eqz v0, :cond_9

    .line 114
    .line 115
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->G:Landroid/view/inputmethod/EditorInfo;

    .line 116
    .line 117
    invoke-static {v0}, Lodi;->a(Landroid/view/inputmethod/EditorInfo;)I

    .line 118
    .line 119
    .line 120
    move-result v0

    .line 121
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->gC(I)J

    .line 122
    .line 123
    .line 124
    move-result-wide v3

    .line 125
    goto :goto_4

    .line 126
    :cond_9
    sget-wide v3, Lqgd;->k:J

    .line 127
    .line 128
    or-long/2addr v1, v3

    .line 129
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->G:Landroid/view/inputmethod/EditorInfo;

    .line 130
    .line 131
    invoke-static {v0}, Lodi;->a(Landroid/view/inputmethod/EditorInfo;)I

    .line 132
    .line 133
    .line 134
    move-result v0

    .line 135
    const/4 v3, 0x4

    .line 136
    if-ne v0, v3, :cond_a

    .line 137
    .line 138
    const-wide v3, 0x80000000000L

    .line 139
    .line 140
    .line 141
    .line 142
    .line 143
    :goto_4
    or-long/2addr v1, v3

    .line 144
    :cond_a
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->G:Landroid/view/inputmethod/EditorInfo;

    .line 145
    .line 146
    if-eqz v0, :cond_b

    .line 147
    .line 148
    iget v0, v0, Landroid/view/inputmethod/EditorInfo;->imeOptions:I

    .line 149
    .line 150
    const/high16 v3, 0x4000000

    .line 151
    .line 152
    and-int/2addr v0, v3

    .line 153
    if-eqz v0, :cond_b

    .line 154
    .line 155
    const-wide/32 v3, 0x10000

    .line 156
    .line 157
    .line 158
    or-long/2addr v1, v3

    .line 159
    :cond_b
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->G:Landroid/view/inputmethod/EditorInfo;

    .line 160
    .line 161
    if-eqz p0, :cond_c

    .line 162
    .line 163
    iget p0, p0, Landroid/view/inputmethod/EditorInfo;->imeOptions:I

    .line 164
    .line 165
    const/high16 v0, 0x8000000

    .line 166
    .line 167
    and-int/2addr p0, v0

    .line 168
    if-eqz p0, :cond_c

    .line 169
    .line 170
    const-wide/32 v3, 0x20000

    .line 171
    .line 172
    .line 173
    or-long/2addr v1, v3

    .line 174
    :cond_c
    return-wide v1
.end method

.method public final ac(I)V
    .locals 6

    .line 1
    invoke-static {p1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->gC(I)J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    iget-wide v2, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->E:J

    .line 6
    .line 7
    sget-wide v4, Lqgd;->r:J

    .line 8
    .line 9
    not-long v4, v4

    .line 10
    and-long/2addr v2, v4

    .line 11
    or-long/2addr v2, v0

    .line 12
    invoke-virtual {p0, v2, v3}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->aj(J)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final ag(Lqgi;Z)Lpou;
    .locals 6

    .line 1
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->A:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 2
    .line 3
    if-eqz v2, :cond_0

    .line 4
    .line 5
    if-eqz p2, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->c:Ljava/util/EnumSet;

    .line 8
    .line 9
    invoke-virtual {v0, p1}, Ljava/util/EnumSet;->add(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->ew(Lqgi;)I

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    invoke-virtual {v2, p1, v0}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->a(Lqgi;I)Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->f:Lpot;

    .line 24
    .line 25
    invoke-direct {p0, v0, v1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->G(Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;Lpot;)Lpou;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    if-eqz v0, :cond_0

    .line 30
    .line 31
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->b:Ljava/util/EnumMap;

    .line 32
    .line 33
    invoke-virtual {v1, p1, v0}, Ljava/util/EnumMap;->put(Ljava/lang/Enum;Ljava/lang/Object;)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    iget-wide v3, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->E:J

    .line 37
    .line 38
    invoke-virtual {v0, v3, v4}, Lpou;->i(J)V

    .line 39
    .line 40
    .line 41
    :cond_0
    iget-object v4, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->b:Ljava/util/EnumMap;

    .line 42
    .line 43
    invoke-virtual {v4, p1}, Ljava/util/EnumMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    check-cast v0, Lpou;

    .line 48
    .line 49
    if-nez v0, :cond_1

    .line 50
    .line 51
    if-eqz p2, :cond_1

    .line 52
    .line 53
    sget-object p2, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->gg:Lxhg;

    .line 54
    .line 55
    invoke-virtual {p2}, Lxgw;->d()Lxhu;

    .line 56
    .line 57
    .line 58
    move-result-object p2

    .line 59
    check-cast p2, Lxhd;

    .line 60
    .line 61
    const/16 v0, 0x257

    .line 62
    .line 63
    const-string v1, "Keyboard.java"

    .line 64
    .line 65
    const-string v3, "com/google/android/libraries/inputmethod/keyboard/impl/Keyboard"

    .line 66
    .line 67
    const-string v5, "getKeyboardViewHelper"

    .line 68
    .line 69
    invoke-interface {p2, v3, v5, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 70
    .line 71
    .line 72
    move-result-object p2

    .line 73
    move-object v0, p2

    .line 74
    check-cast v0, Lxhd;

    .line 75
    .line 76
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->y:Landroid/content/Context;

    .line 77
    .line 78
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    invoke-virtual {p0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 83
    .line 84
    .line 85
    move-result-object v5

    .line 86
    const-string v1, "null helper is returned: keyboardDef=%s, type=%s, helpersCreated=%s, context.getResources().getConfiguration(): %s"

    .line 87
    .line 88
    move-object v3, p1

    .line 89
    invoke-interface/range {v0 .. v5}, Lxhd;->P(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 90
    .line 91
    .line 92
    const/4 v0, 0x0

    .line 93
    :cond_1
    return-object v0
.end method

.method protected final ah()Ljava/lang/String;
    .locals 1

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->z:Lpnq;

    .line 2
    .line 3
    invoke-interface {p0}, Lpnq;->y()Lpho;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    invoke-interface {p0, v0}, Lpho;->n(I)Ljava/lang/CharSequence;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    invoke-interface {p0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x0

    .line 20
    :goto_0
    return-object p0
.end method

.method public final ai(Lqgi;I)V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, p1, v0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->ag(Lqgi;Z)Lpou;

    .line 3
    .line 4
    .line 5
    move-result-object v0

    .line 6
    if-eqz v0, :cond_1

    .line 7
    .line 8
    invoke-virtual {v0}, Lpou;->a()I

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    if-eq v1, p2, :cond_6

    .line 13
    .line 14
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->F:Z

    .line 15
    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    invoke-virtual {v0}, Lpou;->e()V

    .line 19
    .line 20
    .line 21
    :cond_0
    invoke-virtual {v0}, Lpou;->close()V

    .line 22
    .line 23
    .line 24
    :cond_1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->A:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 25
    .line 26
    if-eqz v0, :cond_2

    .line 27
    .line 28
    invoke-virtual {v0, p1, p2}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->a(Lqgi;I)Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 29
    .line 30
    .line 31
    move-result-object p2

    .line 32
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->f:Lpot;

    .line 33
    .line 34
    invoke-direct {p0, p2, v0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->G(Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;Lpot;)Lpou;

    .line 35
    .line 36
    .line 37
    move-result-object p2

    .line 38
    goto :goto_0

    .line 39
    :cond_2
    const/4 p2, 0x0

    .line 40
    :goto_0
    if-eqz p2, :cond_3

    .line 41
    .line 42
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->b:Ljava/util/EnumMap;

    .line 43
    .line 44
    invoke-virtual {v0, p1, p2}, Ljava/util/EnumMap;->put(Ljava/lang/Enum;Ljava/lang/Object;)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    :cond_3
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->c:Ljava/util/EnumSet;

    .line 48
    .line 49
    invoke-virtual {v0, p1}, Ljava/util/EnumSet;->add(Ljava/lang/Object;)Z

    .line 50
    .line 51
    .line 52
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->F:Z

    .line 53
    .line 54
    if-eqz v0, :cond_5

    .line 55
    .line 56
    if-eqz p2, :cond_4

    .line 57
    .line 58
    invoke-virtual {p2}, Lpou;->d()V

    .line 59
    .line 60
    .line 61
    :cond_4
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->z:Lpnq;

    .line 62
    .line 63
    invoke-interface {v0, p1}, Lpnq;->U(Lqgi;)V

    .line 64
    .line 65
    .line 66
    :cond_5
    if-eqz p2, :cond_6

    .line 67
    .line 68
    iget-wide p0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->E:J

    .line 69
    .line 70
    invoke-virtual {p2, p0, p1}, Lpou;->i(J)V

    .line 71
    .line 72
    .line 73
    :cond_6
    return-void
.end method

.method protected final aj(J)V
    .locals 3

    .line 1
    const-string v0, "Keyboard.setStates"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-wide v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->E:J

    .line 7
    .line 8
    cmp-long v0, v0, p1

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iput-wide p1, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->E:J

    .line 13
    .line 14
    :cond_0
    iget p1, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->e:I

    .line 15
    .line 16
    if-nez p1, :cond_2

    .line 17
    .line 18
    const-string p1, "Keyboard.updateKeyboardViewStates"

    .line 19
    .line 20
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 21
    .line 22
    .line 23
    :try_start_1
    iget-boolean p1, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->F:Z

    .line 24
    .line 25
    if-eqz p1, :cond_1

    .line 26
    .line 27
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->b:Ljava/util/EnumMap;

    .line 28
    .line 29
    invoke-virtual {p1}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    invoke-interface {p1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 38
    .line 39
    .line 40
    move-result p2

    .line 41
    if-eqz p2, :cond_1

    .line 42
    .line 43
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object p2

    .line 47
    check-cast p2, Lpou;

    .line 48
    .line 49
    iget-wide v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->E:J

    .line 50
    .line 51
    invoke-virtual {p2, v0, v1}, Lpou;->i(J)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_1
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 56
    .line 57
    .line 58
    iget-wide p1, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->d:J

    .line 59
    .line 60
    iget-wide v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->E:J

    .line 61
    .line 62
    cmp-long v2, p1, v0

    .line 63
    .line 64
    if-eqz v2, :cond_2

    .line 65
    .line 66
    iput-wide v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->d:J

    .line 67
    .line 68
    iget-boolean v2, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->F:Z

    .line 69
    .line 70
    if-eqz v2, :cond_2

    .line 71
    .line 72
    invoke-virtual {p0, p1, p2, v0, v1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eH(JJ)V

    .line 73
    .line 74
    .line 75
    goto :goto_1

    .line 76
    :catchall_0
    move-exception p0

    .line 77
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 78
    .line 79
    .line 80
    throw p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 81
    :cond_2
    :goto_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 82
    .line 83
    .line 84
    return-void

    .line 85
    :catchall_1
    move-exception p0

    .line 86
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 87
    .line 88
    .line 89
    throw p0
.end method

.method public final ak(JJ)V
    .locals 2

    .line 1
    sget-wide v0, Lqgd;->s:J

    .line 2
    .line 3
    not-long v0, v0

    .line 4
    and-long/2addr p1, v0

    .line 5
    or-long/2addr p1, p3

    .line 6
    invoke-virtual {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->aj(J)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method protected final al()Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;->eN()Lmrd;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-interface {v0}, Lmrd;->t()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;->D:Z

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;->eN()Lmrd;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-interface {p0}, Lmrd;->u()Z

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    if-nez p0, :cond_0

    .line 24
    .line 25
    const/4 p0, 0x1

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    const/4 p0, 0x0

    .line 28
    :goto_0
    return p0
.end method

.method public e(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Object;)V
    .locals 7

    .line 1
    const-string v0, "Keyboard.onActivate"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x1

    .line 7
    :try_start_0
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->F:Z

    .line 8
    .line 9
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->G:Landroid/view/inputmethod/EditorInfo;

    .line 10
    .line 11
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->H:Ljava/lang/Object;

    .line 12
    .line 13
    const-string p1, "Keyboard.mergeInitialAndPersistentState"

    .line 14
    .line 15
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 16
    .line 17
    .line 18
    :try_start_1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->C()J

    .line 19
    .line 20
    .line 21
    move-result-wide p1

    .line 22
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->A:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 23
    .line 24
    if-eqz v0, :cond_0

    .line 25
    .line 26
    iget-wide v1, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->i:J

    .line 27
    .line 28
    const-wide/16 v3, 0x0

    .line 29
    .line 30
    cmp-long v3, v1, v3

    .line 31
    .line 32
    if-eqz v3, :cond_0

    .line 33
    .line 34
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->j:Ljava/lang/String;

    .line 35
    .line 36
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 37
    .line 38
    .line 39
    move-result v3

    .line 40
    if-nez v3, :cond_0

    .line 41
    .line 42
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->x:Lqzm;

    .line 43
    .line 44
    invoke-virtual {v3, v0}, Lqzm;->al(Ljava/lang/String;)Z

    .line 45
    .line 46
    .line 47
    move-result v4

    .line 48
    if-eqz v4, :cond_0

    .line 49
    .line 50
    const-string v4, ""

    .line 51
    .line 52
    invoke-virtual {v3, v0, v4}, Lcgm;->d(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    sget-object v3, Lqgd;->a:Lxhg;

    .line 57
    .line 58
    invoke-static {v0}, Lqev;->C(Ljava/lang/String;)J

    .line 59
    .line 60
    .line 61
    move-result-wide v3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 62
    and-long/2addr v3, v1

    .line 63
    not-long v0, v1

    .line 64
    and-long/2addr v0, p1

    .line 65
    or-long p1, v3, v0

    .line 66
    .line 67
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 68
    .line 69
    .line 70
    goto :goto_0

    .line 71
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 72
    .line 73
    .line 74
    :goto_0
    iget-wide v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->E:J

    .line 75
    .line 76
    or-long/2addr p1, v0

    .line 77
    invoke-virtual {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->aj(J)V

    .line 78
    .line 79
    .line 80
    invoke-static {}, Lqgi;->values()[Lqgi;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    array-length p2, p1

    .line 85
    const/4 v0, 0x0

    .line 86
    move v1, v0

    .line 87
    :goto_1
    if-ge v1, p2, :cond_1

    .line 88
    .line 89
    aget-object v2, p1, v1

    .line 90
    .line 91
    invoke-virtual {p0, v2}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->gm(Lqgi;)V

    .line 92
    .line 93
    .line 94
    add-int/lit8 v1, v1, 0x1

    .line 95
    .line 96
    goto :goto_1

    .line 97
    :cond_1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->al()Z

    .line 98
    .line 99
    .line 100
    move-result p1

    .line 101
    if-eqz p1, :cond_2

    .line 102
    .line 103
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;->eN()Lmrd;

    .line 104
    .line 105
    .line 106
    move-result-object p1

    .line 107
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->y()Ljava/lang/String;

    .line 108
    .line 109
    .line 110
    move-result-object p2

    .line 111
    invoke-interface {p1, p2}, Lmrd;->d(Ljava/lang/CharSequence;)V

    .line 112
    .line 113
    .line 114
    :cond_2
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->b:Ljava/util/EnumMap;

    .line 115
    .line 116
    invoke-virtual {p1}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 117
    .line 118
    .line 119
    move-result-object p2

    .line 120
    invoke-interface {p2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 121
    .line 122
    .line 123
    move-result-object p2

    .line 124
    :goto_2
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 125
    .line 126
    .line 127
    move-result v1

    .line 128
    if-eqz v1, :cond_7

    .line 129
    .line 130
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object v1

    .line 134
    check-cast v1, Lpou;

    .line 135
    .line 136
    iget-object v1, v1, Lpou;->d:Lppe;

    .line 137
    .line 138
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->G:Landroid/view/inputmethod/EditorInfo;

    .line 139
    .line 140
    iget-object v3, v1, Lppe;->f:Landroid/view/inputmethod/EditorInfo;

    .line 141
    .line 142
    if-eqz v3, :cond_3

    .line 143
    .line 144
    invoke-virtual {v3, v2}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 145
    .line 146
    .line 147
    move-result v3

    .line 148
    if-nez v3, :cond_6

    .line 149
    .line 150
    :cond_3
    iget-object v3, v1, Lppe;->g:[Lqmk;

    .line 151
    .line 152
    array-length v4, v3

    .line 153
    move v5, v0

    .line 154
    :goto_3
    if-ge v5, v4, :cond_5

    .line 155
    .line 156
    aget-object v6, v3, v5

    .line 157
    .line 158
    if-eqz v6, :cond_4

    .line 159
    .line 160
    invoke-interface {v6, v2}, Lqmk;->gE(Landroid/view/inputmethod/EditorInfo;)V

    .line 161
    .line 162
    .line 163
    :cond_4
    add-int/lit8 v5, v5, 0x1

    .line 164
    .line 165
    goto :goto_3

    .line 166
    :cond_5
    iput-object v2, v1, Lppe;->f:Landroid/view/inputmethod/EditorInfo;

    .line 167
    .line 168
    :cond_6
    goto :goto_2

    .line 169
    :cond_7
    invoke-virtual {p1}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 170
    .line 171
    .line 172
    move-result-object p1

    .line 173
    invoke-interface {p1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 174
    .line 175
    .line 176
    move-result-object p1

    .line 177
    :goto_4
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 178
    .line 179
    .line 180
    move-result p2

    .line 181
    if-eqz p2, :cond_8

    .line 182
    .line 183
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 184
    .line 185
    .line 186
    move-result-object p2

    .line 187
    check-cast p2, Lpou;

    .line 188
    .line 189
    invoke-virtual {p2}, Lpou;->d()V

    .line 190
    .line 191
    .line 192
    goto :goto_4

    .line 193
    :cond_8
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eC()Ljava/lang/String;

    .line 194
    .line 195
    .line 196
    move-result-object p1

    .line 197
    if-eqz p1, :cond_9

    .line 198
    .line 199
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->z:Lpnq;

    .line 200
    .line 201
    invoke-interface {p1}, Lpnq;->ay()Z

    .line 202
    .line 203
    .line 204
    move-result p2

    .line 205
    if-eqz p2, :cond_9

    .line 206
    .line 207
    new-instance p2, Lpvj;

    .line 208
    .line 209
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eC()Ljava/lang/String;

    .line 210
    .line 211
    .line 212
    move-result-object v0

    .line 213
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->ez()Lwze;

    .line 214
    .line 215
    .line 216
    move-result-object v1

    .line 217
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->gn()Z

    .line 218
    .line 219
    .line 220
    move-result p0

    .line 221
    invoke-direct {p2, v0, v1, p0}, Lpvj;-><init>(Ljava/lang/String;Lwze;Z)V

    .line 222
    .line 223
    .line 224
    invoke-interface {p1, p2}, Lpnq;->ao(Lpvj;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 225
    .line 226
    .line 227
    :cond_9
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 228
    .line 229
    .line 230
    return-void

    .line 231
    :catchall_0
    move-exception p0

    .line 232
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 233
    .line 234
    .line 235
    throw p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 236
    :catchall_1
    move-exception p0

    .line 237
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 238
    .line 239
    .line 240
    throw p0
.end method

.method public eA()Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->H:Ljava/lang/Object;

    .line 2
    .line 3
    return-object p0
.end method

.method public eB()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eY()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public eC()Ljava/lang/String;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final eD()V
    .locals 1

    .line 1
    iget v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->e:I

    .line 2
    .line 3
    add-int/lit8 v0, v0, 0x1

    .line 4
    .line 5
    iput v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->e:I

    .line 6
    .line 7
    return-void
.end method

.method public final eE(JZ)V
    .locals 2

    .line 1
    iget-wide v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->E:J

    .line 2
    .line 3
    if-eqz p3, :cond_0

    .line 4
    .line 5
    or-long/2addr v0, p1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    not-long p1, p1

    .line 8
    and-long/2addr v0, p1

    .line 9
    :goto_0
    invoke-virtual {p0, v0, v1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->aj(J)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final eF(Lqgi;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, p1, v0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->ag(Lqgi;Z)Lpou;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    if-eqz p0, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0}, Lpou;->j()V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final eG()V
    .locals 2

    .line 1
    iget v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->e:I

    .line 2
    .line 3
    if-lez v0, :cond_0

    .line 4
    .line 5
    add-int/lit8 v0, v0, -0x1

    .line 6
    .line 7
    iput v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->e:I

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    iget-wide v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->E:J

    .line 12
    .line 13
    invoke-virtual {p0, v0, v1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->aj(J)V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method protected eH(JJ)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->z:Lpnq;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0, p1, p2, p3, p4}, Lpnq;->T(JJ)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public eI(ILcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->F:Z

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/16 p0, 0x14

    .line 6
    .line 7
    if-eq p1, p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method public final eJ()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->F:Z

    .line 2
    .line 3
    return p0
.end method

.method public final eK(J)Z
    .locals 4

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eV()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    not-long v0, v0

    .line 6
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->A:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 7
    .line 8
    iget-wide v2, v2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->r:J

    .line 9
    .line 10
    not-long v2, v2

    .line 11
    and-long/2addr p1, v0

    .line 12
    and-long/2addr p1, v2

    .line 13
    const-wide/16 v0, 0x0

    .line 14
    .line 15
    cmp-long v0, p1, v0

    .line 16
    .line 17
    const/4 v1, 0x1

    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->b:Ljava/util/EnumMap;

    .line 21
    .line 22
    invoke-virtual {p0}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    if-eqz v0, :cond_0

    .line 35
    .line 36
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    check-cast v0, Lpou;

    .line 41
    .line 42
    iget-wide v2, v0, Lpou;->c:J

    .line 43
    .line 44
    and-long/2addr v2, p1

    .line 45
    cmp-long v0, v2, p1

    .line 46
    .line 47
    if-eqz v0, :cond_1

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    const/4 v1, 0x0

    .line 51
    :cond_1
    return v1
.end method

.method public eL(Lojj;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public eM()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method protected eV()J
    .locals 2

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    return-wide v0
.end method

.method public eW(Lqgi;)Landroid/view/View;
    .locals 2

    .line 1
    const-string v0, "Keyboard.getActiveKeyboardView"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x1

    .line 7
    :try_start_0
    invoke-virtual {p0, p1, v0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->ag(Lqgi;Z)Lpou;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->z:Lpnq;

    .line 14
    .line 15
    iget-object v1, v0, Lpou;->a:Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 16
    .line 17
    iget-boolean v1, v1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->c:Z

    .line 18
    .line 19
    invoke-interface {p0, p1, v1}, Lpnq;->m(Lqgi;Z)Landroid/view/ViewGroup;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-virtual {v0, p0}, Lpou;->c(Landroid/view/ViewGroup;)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 24
    .line 25
    .line 26
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    const/4 p0, 0x0

    .line 29
    :goto_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 30
    .line 31
    .line 32
    return-object p0

    .line 33
    :catchall_0
    move-exception p0

    .line 34
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 35
    .line 36
    .line 37
    throw p0
.end method

.method public eX()Lqhw;
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->z:Lpnq;

    .line 2
    .line 3
    invoke-interface {p0}, Lpnq;->D()Lqhw;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method protected eY()Ljava/lang/String;
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->w:Lqge;

    .line 2
    .line 3
    sget-object v1, Lqge;->b:Lqge;

    .line 4
    .line 5
    if-ne v0, v1, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->B:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 8
    .line 9
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->y:Landroid/content/Context;

    .line 10
    .line 11
    invoke-virtual {v0, p0}, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->a(Landroid/content/Context;)Ljava/lang/CharSequence;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    if-eqz p0, :cond_4

    .line 16
    .line 17
    invoke-interface {p0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    sget-object v1, Lqge;->c:Lqge;

    .line 23
    .line 24
    if-ne v0, v1, :cond_1

    .line 25
    .line 26
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->y:Landroid/content/Context;

    .line 27
    .line 28
    const v0, 0x7f1402a5

    .line 29
    .line 30
    .line 31
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :cond_1
    sget-object v1, Lqge;->d:Lqge;

    .line 37
    .line 38
    if-ne v0, v1, :cond_2

    .line 39
    .line 40
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->y:Landroid/content/Context;

    .line 41
    .line 42
    const v0, 0x7f1410ff

    .line 43
    .line 44
    .line 45
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    goto :goto_0

    .line 50
    :cond_2
    sget-object v1, Lqge;->e:Lqge;

    .line 51
    .line 52
    if-ne v0, v1, :cond_3

    .line 53
    .line 54
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->y:Landroid/content/Context;

    .line 55
    .line 56
    const v0, 0x7f140d60

    .line 57
    .line 58
    .line 59
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    goto :goto_0

    .line 64
    :cond_3
    sget-object v1, Lqge;->f:Lqge;

    .line 65
    .line 66
    if-ne v0, v1, :cond_4

    .line 67
    .line 68
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->y:Landroid/content/Context;

    .line 69
    .line 70
    const v0, 0x7f14033e

    .line 71
    .line 72
    .line 73
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    goto :goto_0

    .line 78
    :cond_4
    const/4 p0, 0x0

    .line 79
    :goto_0
    return-object p0
.end method

.method protected eZ(Lqgi;)Z
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-virtual {p0, p1, v0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->ag(Lqgi;Z)Lpou;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    if-eqz p0, :cond_0

    .line 7
    .line 8
    iget-object p0, p0, Lpou;->a:Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 9
    .line 10
    iget-boolean p0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->e:Z

    .line 11
    .line 12
    if-nez p0, :cond_1

    .line 13
    .line 14
    :cond_0
    const/4 v0, 0x0

    .line 15
    :cond_1
    return v0
.end method

.method protected ew(Lqgi;)I
    .locals 0

    .line 1
    const p0, 0x7f0b021e

    .line 2
    .line 3
    .line 4
    return p0
.end method

.method public final ex()J
    .locals 2

    .line 1
    iget-wide v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->E:J

    .line 2
    .line 3
    return-wide v0
.end method

.method public final ey(Lqgi;)Landroid/view/View;
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-virtual {p0, p1, v0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->ag(Lqgi;Z)Lpou;

    .line 3
    .line 4
    .line 5
    move-result-object v0

    .line 6
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->A:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 7
    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    invoke-virtual {v0}, Lpou;->a()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    const v2, 0x7f0b021e

    .line 17
    .line 18
    .line 19
    if-eq v0, v2, :cond_0

    .line 20
    .line 21
    invoke-virtual {v1, p1, v2}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->a(Lqgi;I)Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->g:Lpot;

    .line 26
    .line 27
    invoke-direct {p0, v0, v1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->G(Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;Lpot;)Lpou;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    if-eqz v0, :cond_0

    .line 32
    .line 33
    iget-wide v1, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->E:J

    .line 34
    .line 35
    invoke-virtual {v0, v1, v2}, Lpou;->i(J)V

    .line 36
    .line 37
    .line 38
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->z:Lpnq;

    .line 39
    .line 40
    iget-object v1, v0, Lpou;->a:Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 41
    .line 42
    iget-boolean v1, v1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->c:Z

    .line 43
    .line 44
    invoke-interface {p0, p1, v1}, Lpnq;->m(Lqgi;Z)Landroid/view/ViewGroup;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    invoke-virtual {v0, p0}, Lpou;->c(Landroid/view/ViewGroup;)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    invoke-virtual {v0}, Lpou;->close()V

    .line 53
    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_0
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eW(Lqgi;)Landroid/view/View;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    :goto_0
    return-object p0
.end method

.method public ez()Lwze;
    .locals 0

    .line 1
    sget-object p0, Lxei;->b:Lwze;

    .line 2
    .line 3
    return-object p0
.end method

.method public f()V
    .locals 9

    .line 1
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->F:Z

    .line 2
    .line 3
    if-eqz v0, :cond_5

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->F:Z

    .line 7
    .line 8
    iput v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->e:I

    .line 9
    .line 10
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->A:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 11
    .line 12
    const-wide/16 v1, 0x0

    .line 13
    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    iget-wide v3, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->i:J

    .line 17
    .line 18
    cmp-long v5, v3, v1

    .line 19
    .line 20
    if-eqz v5, :cond_1

    .line 21
    .line 22
    iget-object v5, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->j:Ljava/lang/String;

    .line 23
    .line 24
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 25
    .line 26
    .line 27
    move-result v6

    .line 28
    if-eqz v6, :cond_0

    .line 29
    .line 30
    sget-object v3, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->gg:Lxhg;

    .line 31
    .line 32
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    check-cast v3, Lxhd;

    .line 37
    .line 38
    const/16 v4, 0x2c7

    .line 39
    .line 40
    const-string v5, "Keyboard.java"

    .line 41
    .line 42
    const-string v6, "com/google/android/libraries/inputmethod/keyboard/impl/Keyboard"

    .line 43
    .line 44
    const-string v7, "savePersistentStates"

    .line 45
    .line 46
    invoke-interface {v3, v6, v7, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 47
    .line 48
    .line 49
    move-result-object v3

    .line 50
    check-cast v3, Lxhd;

    .line 51
    .line 52
    iget-object v4, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->d:Ljava/util/List;

    .line 53
    .line 54
    const-string v5, "PersistentStatesPrefKey is not specified for keyboard: %s"

    .line 55
    .line 56
    invoke-interface {v3, v5, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_0
    iget-object v6, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->x:Lqzm;

    .line 61
    .line 62
    iget-wide v7, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->E:J

    .line 63
    .line 64
    and-long/2addr v3, v7

    .line 65
    sget-object v7, Lqgd;->a:Lxhg;

    .line 66
    .line 67
    const/4 v7, 0x0

    .line 68
    invoke-static {v3, v4, v7}, Lqev;->D(JLjava/lang/String;)Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object v3

    .line 72
    invoke-virtual {v6, v5, v3}, Lcgm;->i(Ljava/lang/String;Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    :cond_1
    :goto_0
    if-eqz v0, :cond_2

    .line 76
    .line 77
    iget-wide v3, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->E:J

    .line 78
    .line 79
    iget-wide v5, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->k:J

    .line 80
    .line 81
    and-long/2addr v3, v5

    .line 82
    invoke-virtual {p0, v3, v4}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->aj(J)V

    .line 83
    .line 84
    .line 85
    :cond_2
    iput-wide v1, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->d:J

    .line 86
    .line 87
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->b:Ljava/util/EnumMap;

    .line 88
    .line 89
    invoke-virtual {v0}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 98
    .line 99
    .line 100
    move-result v1

    .line 101
    if-eqz v1, :cond_3

    .line 102
    .line 103
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    move-result-object v1

    .line 107
    check-cast v1, Lpou;

    .line 108
    .line 109
    invoke-virtual {v1}, Lpou;->e()V

    .line 110
    .line 111
    .line 112
    goto :goto_1

    .line 113
    :cond_3
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->I:Lppr;

    .line 114
    .line 115
    if-eqz v0, :cond_4

    .line 116
    .line 117
    invoke-virtual {v0}, Lppr;->d()V

    .line 118
    .line 119
    .line 120
    :cond_4
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->al()Z

    .line 121
    .line 122
    .line 123
    move-result v0

    .line 124
    if-eqz v0, :cond_5

    .line 125
    .line 126
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;->eN()Lmrd;

    .line 127
    .line 128
    .line 129
    move-result-object v0

    .line 130
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->x()Ljava/lang/String;

    .line 131
    .line 132
    .line 133
    move-result-object p0

    .line 134
    invoke-interface {v0, p0}, Lmrd;->i(Ljava/lang/CharSequence;)V

    .line 135
    .line 136
    .line 137
    :cond_5
    return-void
.end method

.method public fb(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)V
    .locals 0

    .line 1
    return-void
.end method

.method public fc(Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final gl()I
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->z:Lpnq;

    .line 2
    .line 3
    invoke-interface {p0}, Lpnq;->h()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final gm(Lqgi;)V
    .locals 1

    .line 1
    const-string v0, "Keyboard.maybeShowKeyboardView"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->F:Z

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->z:Lpnq;

    .line 11
    .line 12
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->q(Lqgi;)Z

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    invoke-interface {v0, p1, p0}, Lpnq;->ah(Lqgi;Z)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 17
    .line 18
    .line 19
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 20
    .line 21
    .line 22
    return-void

    .line 23
    :catchall_0
    move-exception p0

    .line 24
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 25
    .line 26
    .line 27
    throw p0
.end method

.method public gn()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public m(Lojj;)Z
    .locals 12

    .line 1
    iget-object v0, p1, Lojj;->a:Lqdz;

    .line 2
    .line 3
    sget-object v1, Lqdz;->i:Lqdz;

    .line 4
    .line 5
    if-ne v0, v1, :cond_0

    .line 6
    .line 7
    invoke-super {p0, p1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;->m(Lojj;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0

    .line 12
    :cond_0
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    const-string v1, "consumeEvent"

    .line 17
    .line 18
    const-string v2, "com/google/android/libraries/inputmethod/keyboard/impl/Keyboard"

    .line 19
    .line 20
    const/4 v3, 0x0

    .line 21
    const-string v4, "Keyboard.java"

    .line 22
    .line 23
    if-nez v0, :cond_1

    .line 24
    .line 25
    sget-object p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->gg:Lxhg;

    .line 26
    .line 27
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    check-cast p0, Lxhd;

    .line 32
    .line 33
    const/16 p1, 0x1f3

    .line 34
    .line 35
    invoke-interface {p0, v2, v1, p1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    check-cast p0, Lxhd;

    .line 40
    .line 41
    const-string p1, "Skip consuming an event because of null keyData"

    .line 42
    .line 43
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    goto/16 :goto_8

    .line 47
    .line 48
    :cond_1
    iget-wide v5, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->E:J

    .line 49
    .line 50
    iget v7, v0, Lqey;->c:I

    .line 51
    .line 52
    const/16 v8, -0x275b

    .line 53
    .line 54
    const/4 v9, 0x1

    .line 55
    if-eq v7, v8, :cond_8

    .line 56
    .line 57
    const/16 v1, -0x272a

    .line 58
    .line 59
    if-eq v7, v1, :cond_6

    .line 60
    .line 61
    const/16 v1, -0x2729

    .line 62
    .line 63
    if-eq v7, v1, :cond_4

    .line 64
    .line 65
    const/16 v1, -0x271f

    .line 66
    .line 67
    if-eq v7, v1, :cond_3

    .line 68
    .line 69
    const/16 v1, -0x271e

    .line 70
    .line 71
    if-eq v7, v1, :cond_2

    .line 72
    .line 73
    move v1, v3

    .line 74
    goto/16 :goto_6

    .line 75
    .line 76
    :cond_2
    const-wide/16 v1, 0x80

    .line 77
    .line 78
    goto :goto_0

    .line 79
    :cond_3
    const-wide/16 v1, -0x81

    .line 80
    .line 81
    goto :goto_2

    .line 82
    :cond_4
    iget-object v1, v0, Lqey;->e:Ljava/lang/Object;

    .line 83
    .line 84
    instance-of v2, v1, Ljava/lang/String;

    .line 85
    .line 86
    if-eqz v2, :cond_5

    .line 87
    .line 88
    check-cast v1, Ljava/lang/String;

    .line 89
    .line 90
    sget-object v2, Lqgd;->a:Lxhg;

    .line 91
    .line 92
    invoke-static {v1}, Lqev;->C(Ljava/lang/String;)J

    .line 93
    .line 94
    .line 95
    move-result-wide v1

    .line 96
    goto :goto_0

    .line 97
    :cond_5
    instance-of v2, v1, Ljava/lang/Long;

    .line 98
    .line 99
    if-eqz v2, :cond_c

    .line 100
    .line 101
    check-cast v1, Ljava/lang/Long;

    .line 102
    .line 103
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 104
    .line 105
    .line 106
    move-result-wide v1

    .line 107
    :goto_0
    or-long/2addr v5, v1

    .line 108
    goto/16 :goto_5

    .line 109
    .line 110
    :cond_6
    iget-object v1, v0, Lqey;->e:Ljava/lang/Object;

    .line 111
    .line 112
    instance-of v2, v1, Ljava/lang/String;

    .line 113
    .line 114
    if-eqz v2, :cond_7

    .line 115
    .line 116
    check-cast v1, Ljava/lang/String;

    .line 117
    .line 118
    sget-object v2, Lqgd;->a:Lxhg;

    .line 119
    .line 120
    invoke-static {v1}, Lqev;->C(Ljava/lang/String;)J

    .line 121
    .line 122
    .line 123
    move-result-wide v1

    .line 124
    goto :goto_1

    .line 125
    :cond_7
    instance-of v2, v1, Ljava/lang/Long;

    .line 126
    .line 127
    if-eqz v2, :cond_c

    .line 128
    .line 129
    check-cast v1, Ljava/lang/Long;

    .line 130
    .line 131
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 132
    .line 133
    .line 134
    move-result-wide v1

    .line 135
    :goto_1
    not-long v1, v1

    .line 136
    :goto_2
    and-long/2addr v5, v1

    .line 137
    goto :goto_5

    .line 138
    :cond_8
    iget-object v8, v0, Lqey;->e:Ljava/lang/Object;

    .line 139
    .line 140
    instance-of v10, v8, Ljava/lang/String;

    .line 141
    .line 142
    const-string v11, ""

    .line 143
    .line 144
    if-eqz v10, :cond_9

    .line 145
    .line 146
    check-cast v8, Ljava/lang/String;

    .line 147
    .line 148
    goto :goto_3

    .line 149
    :cond_9
    instance-of v10, v8, Ljava/lang/Integer;

    .line 150
    .line 151
    if-eqz v10, :cond_a

    .line 152
    .line 153
    check-cast v8, Ljava/lang/Integer;

    .line 154
    .line 155
    iget-object v10, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->y:Landroid/content/Context;

    .line 156
    .line 157
    invoke-virtual {v8}, Ljava/lang/Integer;->intValue()I

    .line 158
    .line 159
    .line 160
    move-result v8

    .line 161
    invoke-virtual {v10, v8}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 162
    .line 163
    .line 164
    move-result-object v8

    .line 165
    goto :goto_3

    .line 166
    :cond_a
    move-object v8, v11

    .line 167
    :goto_3
    invoke-static {v8}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 168
    .line 169
    .line 170
    move-result v10

    .line 171
    if-eqz v10, :cond_b

    .line 172
    .line 173
    sget-object v8, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->gg:Lxhg;

    .line 174
    .line 175
    sget-object v10, Lood;->a:Lood;

    .line 176
    .line 177
    invoke-virtual {v8, v10}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 178
    .line 179
    .line 180
    move-result-object v8

    .line 181
    const/16 v10, 0x218

    .line 182
    .line 183
    invoke-interface {v8, v2, v1, v10, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 184
    .line 185
    .line 186
    move-result-object v1

    .line 187
    check-cast v1, Lxhd;

    .line 188
    .line 189
    const-string v2, "toastMessage should NOT be empty."

    .line 190
    .line 191
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 192
    .line 193
    .line 194
    goto :goto_4

    .line 195
    :cond_b
    move-object v11, v8

    .line 196
    :goto_4
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->y:Landroid/content/Context;

    .line 197
    .line 198
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 199
    .line 200
    .line 201
    move-result-object v2

    .line 202
    invoke-virtual {v2}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 203
    .line 204
    .line 205
    move-result-object v2

    .line 206
    invoke-static {v2}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/res/Configuration;)Landroid/os/LocaleList;

    .line 207
    .line 208
    .line 209
    move-result-object v2

    .line 210
    invoke-static {v2, v3}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/os/LocaleList;I)Ljava/util/Locale;

    .line 211
    .line 212
    .line 213
    move-result-object v2

    .line 214
    invoke-static {v2, v11}, Lslt;->d(Ljava/util/Locale;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 215
    .line 216
    .line 217
    move-result-object v2

    .line 218
    invoke-static {v1, v3, v2, v9}, Lnrp;->ak(Landroid/content/Context;ILjava/lang/CharSequence;Z)V

    .line 219
    .line 220
    .line 221
    :cond_c
    :goto_5
    move v1, v9

    .line 222
    :goto_6
    invoke-virtual {p0, v5, v6}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->aj(J)V

    .line 223
    .line 224
    .line 225
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->I:Lppr;

    .line 226
    .line 227
    if-eqz v2, :cond_e

    .line 228
    .line 229
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->z:Lpnq;

    .line 230
    .line 231
    invoke-interface {v2}, Lpnq;->ap()Z

    .line 232
    .line 233
    .line 234
    move-result v2

    .line 235
    if-nez v2, :cond_e

    .line 236
    .line 237
    const/16 v2, -0x272b

    .line 238
    .line 239
    if-ne v7, v2, :cond_e

    .line 240
    .line 241
    iget-object v2, v0, Lqey;->e:Ljava/lang/Object;

    .line 242
    .line 243
    instance-of v2, v2, Ljava/lang/String;

    .line 244
    .line 245
    if-eqz v2, :cond_f

    .line 246
    .line 247
    iget-object v4, p1, Lojj;->c:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 248
    .line 249
    if-eqz v4, :cond_f

    .line 250
    .line 251
    iget-object v4, v4, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->f:Lwyx;

    .line 252
    .line 253
    if-eqz v4, :cond_f

    .line 254
    .line 255
    iget-object v5, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->A:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 256
    .line 257
    if-eqz v5, :cond_f

    .line 258
    .line 259
    iget-object v6, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->I:Lppr;

    .line 260
    .line 261
    iget-object v5, v5, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->l:Lqfq;

    .line 262
    .line 263
    sget-object v7, Lqfq;->a:Lqfq;

    .line 264
    .line 265
    if-eq v5, v7, :cond_f

    .line 266
    .line 267
    if-eqz v2, :cond_f

    .line 268
    .line 269
    sget-object v2, Lrjb;->b:Lqpc;

    .line 270
    .line 271
    invoke-static {v2}, Lqpg;->f(Lqpc;)Z

    .line 272
    .line 273
    .line 274
    move-result v2

    .line 275
    if-nez v2, :cond_f

    .line 276
    .line 277
    new-instance v2, Lppq;

    .line 278
    .line 279
    invoke-direct {v2, v5, v0, v4}, Lppq;-><init>(Lqfq;Lqey;Ljava/util/List;)V

    .line 280
    .line 281
    .line 282
    invoke-virtual {v2}, Lppq;->a()Ljava/lang/String;

    .line 283
    .line 284
    .line 285
    move-result-object v0

    .line 286
    if-eqz v0, :cond_d

    .line 287
    .line 288
    iget-object v4, v6, Lppr;->c:Landroid/util/LruCache;

    .line 289
    .line 290
    invoke-virtual {v4, v0, v2}, Landroid/util/LruCache;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 291
    .line 292
    .line 293
    :cond_d
    iput-boolean v9, v6, Lppr;->d:Z

    .line 294
    .line 295
    invoke-virtual {v6}, Lppr;->e()V

    .line 296
    .line 297
    .line 298
    goto :goto_7

    .line 299
    :cond_e
    const/16 v2, -0x2739

    .line 300
    .line 301
    if-ne v7, v2, :cond_f

    .line 302
    .line 303
    iget-wide v4, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->E:J

    .line 304
    .line 305
    iget-object v0, v0, Lqey;->e:Ljava/lang/Object;

    .line 306
    .line 307
    check-cast v0, Ljava/lang/String;

    .line 308
    .line 309
    sget-object v2, Lqgd;->a:Lxhg;

    .line 310
    .line 311
    invoke-static {v0}, Lqev;->C(Ljava/lang/String;)J

    .line 312
    .line 313
    .line 314
    move-result-wide v6

    .line 315
    invoke-virtual {p0, v4, v5, v6, v7}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->ak(JJ)V

    .line 316
    .line 317
    .line 318
    :cond_f
    :goto_7
    if-nez v1, :cond_10

    .line 319
    .line 320
    invoke-super {p0, p1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;->m(Lojj;)Z

    .line 321
    .line 322
    .line 323
    move-result p0

    .line 324
    if-nez p0, :cond_10

    .line 325
    .line 326
    :goto_8
    move p0, v3

    .line 327
    goto :goto_9

    .line 328
    :cond_10
    move p0, v9

    .line 329
    :goto_9
    return p0
.end method

.method public onClosing()V
    .locals 3

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->b:Ljava/util/EnumMap;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-interface {v1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    if-eqz v2, :cond_0

    .line 16
    .line 17
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    check-cast v2, Lpou;

    .line 22
    .line 23
    invoke-virtual {v2}, Lpou;->close()V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    invoke-virtual {v0}, Ljava/util/EnumMap;->clear()V

    .line 28
    .line 29
    .line 30
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->c:Ljava/util/EnumSet;

    .line 31
    .line 32
    invoke-virtual {v0}, Ljava/util/EnumSet;->clear()V

    .line 33
    .line 34
    .line 35
    const/4 v0, 0x0

    .line 36
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->F:Z

    .line 37
    .line 38
    const/4 v0, 0x0

    .line 39
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->G:Landroid/view/inputmethod/EditorInfo;

    .line 40
    .line 41
    return-void
.end method

.method public q(Lqgi;)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eZ(Lqgi;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public t(Lqgi;I)V
    .locals 0

    .line 1
    return-void
.end method

.method public u(Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method protected x()Ljava/lang/String;
    .locals 3

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eY()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->y:Landroid/content/Context;

    .line 12
    .line 13
    const/4 v1, 0x1

    .line 14
    new-array v1, v1, [Ljava/lang/Object;

    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    aput-object v0, v1, v2

    .line 18
    .line 19
    const v0, 0x7f1405a8

    .line 20
    .line 21
    .line 22
    invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    const-string p0, ""

    .line 28
    .line 29
    :goto_0
    return-object p0
.end method

.method protected y()Ljava/lang/String;
    .locals 3

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eY()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->y:Landroid/content/Context;

    .line 12
    .line 13
    const/4 v1, 0x1

    .line 14
    new-array v1, v1, [Ljava/lang/Object;

    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    aput-object v0, v1, v2

    .line 18
    .line 19
    const v0, 0x7f140d0c

    .line 20
    .line 21
    .line 22
    invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    const-string p0, ""

    .line 28
    .line 29
    :goto_0
    return-object p0
.end method
