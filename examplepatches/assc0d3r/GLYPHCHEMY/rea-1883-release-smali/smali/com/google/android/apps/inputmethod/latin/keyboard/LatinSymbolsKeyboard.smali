.class public final Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;
.super Lcom/google/android/libraries/inputmethod/keyboard/impl/SymbolsKeyboard;
.source "PG"

# interfaces
.implements Lpnj;
.implements Loiw;
.implements Lpni;


# static fields
.field public static final a:Lxhg;

.field private static final d:[Ljava/lang/String;


# instance fields
.field b:Lcom/google/android/libraries/inputmethod/emoji/widget/FixedSizeEmojiListHolder;

.field public c:Loiv;

.field private final e:Lgsq;

.field private final f:Leza;

.field private g:Lohs;

.field private h:Z

.field private final i:Lpnk;

.field private j:Z


# direct methods
.method static constructor <clinit>()V
    .locals 7

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->a:Lxhg;

    .line 8
    .line 9
    const-string v5, "\ud83d\ude20"

    .line 10
    .line 11
    const-string v6, "\ud83d\ude1d"

    .line 12
    .line 13
    const-string v0, "\ud83d\ude03"

    .line 14
    .line 15
    const-string v1, "\ud83d\ude02"

    .line 16
    .line 17
    const-string v2, "\ud83d\ude09"

    .line 18
    .line 19
    const-string v3, "\ud83d\ude1e"

    .line 20
    .line 21
    const-string v4, "\ud83d\ude2d"

    .line 22
    .line 23
    filled-new-array/range {v0 .. v6}, [Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sput-object v0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->d:[Ljava/lang/String;

    .line 28
    .line 29
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;)V
    .locals 7

    .line 1
    invoke-direct/range {p0 .. p5}, Lcom/google/android/libraries/inputmethod/keyboard/impl/SymbolsKeyboard;-><init>(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;)V

    .line 2
    .line 3
    .line 4
    sget-object p5, Lohs;->a:Lohs;

    .line 5
    .line 6
    iput-object p5, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->g:Lohs;

    .line 7
    .line 8
    invoke-static {p1}, Lgta;->a(Landroid/content/Context;)Lgta;

    .line 9
    .line 10
    .line 11
    move-result-object p5

    .line 12
    iget-object p5, p5, Lgta;->e:Lgsq;

    .line 13
    .line 14
    iput-object p5, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->e:Lgsq;

    .line 15
    .line 16
    new-instance v0, Leza;

    .line 17
    .line 18
    iget-object v4, p4, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->f:Lskw;

    .line 19
    .line 20
    iget-object p5, p4, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->q:Lqel;

    .line 21
    .line 22
    const v1, 0x7f0b0305

    .line 23
    .line 24
    .line 25
    const/4 v2, 0x0

    .line 26
    invoke-virtual {p5, v1, v2}, Lqel;->c(ILjava/lang/String;)Ljava/lang/CharSequence;

    .line 27
    .line 28
    .line 29
    move-result-object v5

    .line 30
    iget-object p5, p4, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->q:Lqel;

    .line 31
    .line 32
    const v1, 0x7f0b030b

    .line 33
    .line 34
    .line 35
    const/4 v2, 0x1

    .line 36
    invoke-virtual {p5, v1, v2}, Lqel;->d(IZ)Z

    .line 37
    .line 38
    .line 39
    move-result v6

    .line 40
    move-object v1, p1

    .line 41
    move-object v3, p2

    .line 42
    move-object v2, p4

    .line 43
    invoke-direct/range {v0 .. v6}, Leza;-><init>(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lpnq;Lskw;Ljava/lang/CharSequence;Z)V

    .line 44
    .line 45
    .line 46
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->f:Leza;

    .line 47
    .line 48
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 49
    .line 50
    .line 51
    move-result-object p2

    .line 52
    new-instance p4, Leyj;

    .line 53
    .line 54
    invoke-virtual {p2}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    const/4 p2, 0x0

    .line 58
    invoke-direct {p4, p0, p1, p3, p2}, Leyj;-><init>(Lpnj;Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Z)V

    .line 59
    .line 60
    .line 61
    iput-object p4, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->i:Lpnk;

    .line 62
    .line 63
    return-void
.end method


# virtual methods
.method public final A()V
    .locals 5

    .line 1
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->eO()Lpvz;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lqge;->d:Lqge;

    .line 6
    .line 7
    sget-object v2, Lqgi;->a:Lqgi;

    .line 8
    .line 9
    new-instance v3, Lezo;

    .line 10
    .line 11
    invoke-direct {v3, p0, v0}, Lezo;-><init>(Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;Lpvz;)V

    .line 12
    .line 13
    .line 14
    const v4, 0x7f0b14d2

    .line 15
    .line 16
    .line 17
    invoke-interface {v0, v1, v2, v4, v3}, Lpvz;->o(Lqge;Lqgi;ILpvv;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->B(Lpvz;)V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public final B(Lpvz;)V
    .locals 7

    .line 1
    sget-object v1, Lqgi;->a:Lqgi;

    .line 2
    .line 3
    sget-object v4, Lpvy;->a:Lpvy;

    .line 4
    .line 5
    const/4 v5, 0x1

    .line 6
    const/4 v6, 0x0

    .line 7
    const v2, 0x7f0b14d2

    .line 8
    .line 9
    .line 10
    const/4 v3, 0x0

    .line 11
    move-object v0, p1

    .line 12
    invoke-interface/range {v0 .. v6}, Lpvz;->p(Lqgi;IZLpvy;ZZ)Z

    .line 13
    .line 14
    .line 15
    move-result p1

    .line 16
    iput-boolean p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->h:Z

    .line 17
    .line 18
    return-void
.end method

.method public final synthetic b()Lqec;
    .locals 0

    .line 1
    sget-object p0, Lqec;->b:Lqec;

    .line 2
    .line 3
    return-object p0
.end method

.method public final c(Ljava/util/List;Lozm;Z)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->z()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->i:Lpnk;

    .line 8
    .line 9
    invoke-interface {p0, p1, p2, p3}, Lpnk;->b(Ljava/util/List;Lozm;Z)V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final e(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Object;)V
    .locals 9

    .line 1
    invoke-super {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/keyboard/impl/SymbolsKeyboard;->e(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    sget-object p1, Lqgi;->b:Lqgi;

    .line 5
    .line 6
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eW(Lqgi;)Landroid/view/View;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    iget-object p2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->f:Leza;

    .line 11
    .line 12
    invoke-virtual {p2, p1}, Leza;->b(Landroid/view/View;)V

    .line 13
    .line 14
    .line 15
    sget-object p1, Lohu;->instance:Lohu;

    .line 16
    .line 17
    iget-object p1, p1, Lohu;->i:Lohs;

    .line 18
    .line 19
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->g:Lohs;

    .line 20
    .line 21
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->b:Lcom/google/android/libraries/inputmethod/emoji/widget/FixedSizeEmojiListHolder;

    .line 22
    .line 23
    if-eqz p1, :cond_3

    .line 24
    .line 25
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->z()Z

    .line 26
    .line 27
    .line 28
    move-result p1

    .line 29
    if-eqz p1, :cond_2

    .line 30
    .line 31
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->b:Lcom/google/android/libraries/inputmethod/emoji/widget/FixedSizeEmojiListHolder;

    .line 32
    .line 33
    iget p2, p1, Lcom/google/android/libraries/inputmethod/emoji/widget/FixedSizeEmojiListHolder;->a:I

    .line 34
    .line 35
    invoke-virtual {p1, p2}, Lcom/google/android/libraries/inputmethod/emoji/widget/FixedSizeEmojiListHolder;->i(I)V

    .line 36
    .line 37
    .line 38
    new-instance p1, Lhaf;

    .line 39
    .line 40
    new-instance p2, Landroid/view/ContextThemeWrapper;

    .line 41
    .line 42
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->b:Lcom/google/android/libraries/inputmethod/emoji/widget/FixedSizeEmojiListHolder;

    .line 43
    .line 44
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/emoji/widget/FixedSizeEmojiListHolder;->getContext()Landroid/content/Context;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    const v1, 0x7f1507d4

    .line 49
    .line 50
    .line 51
    invoke-direct {p2, v0, v1}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    .line 52
    .line 53
    .line 54
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->z:Lpnq;

    .line 55
    .line 56
    invoke-direct {p1, p2, v0}, Lhaf;-><init>(Landroid/content/Context;Lpnq;)V

    .line 57
    .line 58
    .line 59
    new-instance v8, Loix;

    .line 60
    .line 61
    invoke-direct {v8, p1}, Loix;-><init>(Logv;)V

    .line 62
    .line 63
    .line 64
    new-instance v0, Loiv;

    .line 65
    .line 66
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->b:Lcom/google/android/libraries/inputmethod/emoji/widget/FixedSizeEmojiListHolder;

    .line 67
    .line 68
    const/4 p1, 0x0

    .line 69
    if-eqz v1, :cond_1

    .line 70
    .line 71
    invoke-virtual {v1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 72
    .line 73
    .line 74
    move-result-object p2

    .line 75
    :goto_0
    if-eqz p2, :cond_1

    .line 76
    .line 77
    instance-of v2, p2, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 78
    .line 79
    if-eqz v2, :cond_0

    .line 80
    .line 81
    move-object p1, p2

    .line 82
    check-cast p1, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 83
    .line 84
    goto :goto_1

    .line 85
    :cond_0
    invoke-interface {p2}, Landroid/view/ViewParent;->getParent()Landroid/view/ViewParent;

    .line 86
    .line 87
    .line 88
    move-result-object p2

    .line 89
    goto :goto_0

    .line 90
    :cond_1
    :goto_1
    move-object v2, p1

    .line 91
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->y:Landroid/content/Context;

    .line 92
    .line 93
    invoke-static {p1}, Loet;->b(Landroid/content/Context;)Ljava/util/function/Supplier;

    .line 94
    .line 95
    .line 96
    move-result-object v5

    .line 97
    const/4 v6, 0x1

    .line 98
    const/4 v7, 0x1

    .line 99
    const v4, 0x7f1507d4

    .line 100
    .line 101
    .line 102
    move-object v3, p0

    .line 103
    invoke-direct/range {v0 .. v8}, Loiv;-><init>(Loiz;Landroid/view/View;Loiw;ILjava/util/function/Supplier;ZZLoix;)V

    .line 104
    .line 105
    .line 106
    iput-object v0, v3, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->c:Loiv;

    .line 107
    .line 108
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 109
    .line 110
    .line 111
    move-result-object p0

    .line 112
    const p2, 0x7f070162

    .line 113
    .line 114
    .line 115
    invoke-virtual {p0, p2}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 116
    .line 117
    .line 118
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 119
    .line 120
    .line 121
    move-result-object p0

    .line 122
    const p1, 0x7f070161

    .line 123
    .line 124
    .line 125
    invoke-virtual {p0, p1}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 126
    .line 127
    .line 128
    iget-object p0, v3, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->b:Lcom/google/android/libraries/inputmethod/emoji/widget/FixedSizeEmojiListHolder;

    .line 129
    .line 130
    if-eqz p0, :cond_3

    .line 131
    .line 132
    iget-object p1, v3, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->e:Lgsq;

    .line 133
    .line 134
    iget p0, p0, Lcom/google/android/libraries/inputmethod/emoji/widget/FixedSizeEmojiListHolder;->b:I

    .line 135
    .line 136
    const-wide/16 v0, 0x1e

    .line 137
    .line 138
    invoke-virtual {p1, v0, v1}, Lgsq;->b(J)Lorm;

    .line 139
    .line 140
    .line 141
    move-result-object p1

    .line 142
    new-instance p2, Lorv;

    .line 143
    .line 144
    invoke-direct {p2}, Lorv;-><init>()V

    .line 145
    .line 146
    .line 147
    new-instance v0, Lezn;

    .line 148
    .line 149
    const/4 v1, 0x1

    .line 150
    invoke-direct {v0, v3, p0, v1}, Lezn;-><init>(Ljava/lang/Object;II)V

    .line 151
    .line 152
    .line 153
    invoke-virtual {p2, v0}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 154
    .line 155
    .line 156
    new-instance v0, Lezn;

    .line 157
    .line 158
    const/4 v1, 0x0

    .line 159
    invoke-direct {v0, v3, p0, v1}, Lezn;-><init>(Ljava/lang/Object;II)V

    .line 160
    .line 161
    .line 162
    invoke-virtual {p2, v0}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 163
    .line 164
    .line 165
    sget-object p0, Lnqi;->b:Lnqi;

    .line 166
    .line 167
    iput-object p0, p2, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 168
    .line 169
    invoke-virtual {p2}, Lorv;->a()Lorh;

    .line 170
    .line 171
    .line 172
    move-result-object p0

    .line 173
    invoke-virtual {p1, p0}, Lorm;->E(Lorh;)V

    .line 174
    .line 175
    .line 176
    goto :goto_2

    .line 177
    :cond_2
    move-object v3, p0

    .line 178
    iget-object p0, v3, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->i:Lpnk;

    .line 179
    .line 180
    invoke-interface {p0}, Lpnk;->q()V

    .line 181
    .line 182
    .line 183
    :cond_3
    :goto_2
    return-void
.end method

.method protected final eI(ILcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->F:Z

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final eO()Lpvz;
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->z:Lpnq;

    .line 2
    .line 3
    invoke-interface {p0}, Lpnq;->A()Lpvz;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final f()V
    .locals 6

    .line 1
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->z()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->i:Lpnk;

    .line 8
    .line 9
    invoke-interface {v0}, Lpnk;->eP()V

    .line 10
    .line 11
    .line 12
    :cond_0
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->c:Loiv;

    .line 13
    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    invoke-virtual {v0}, Loiv;->close()V

    .line 17
    .line 18
    .line 19
    const/4 v0, 0x0

    .line 20
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->c:Loiv;

    .line 21
    .line 22
    :cond_1
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->eO()Lpvz;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    sget-object v1, Lqge;->d:Lqge;

    .line 27
    .line 28
    move-object v2, v1

    .line 29
    sget-object v1, Lqgi;->a:Lqgi;

    .line 30
    .line 31
    const v3, 0x7f0b14d2

    .line 32
    .line 33
    .line 34
    invoke-interface {v0, v2, v1, v3}, Lpvz;->j(Lqge;Lqgi;I)V

    .line 35
    .line 36
    .line 37
    iget-boolean v2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->h:Z

    .line 38
    .line 39
    if-eqz v2, :cond_2

    .line 40
    .line 41
    const/4 v4, 0x1

    .line 42
    const/4 v5, 0x0

    .line 43
    const v2, 0x7f0b14d2

    .line 44
    .line 45
    .line 46
    const/4 v3, 0x0

    .line 47
    invoke-interface/range {v0 .. v5}, Lpvz;->g(Lqgi;IZZZ)Z

    .line 48
    .line 49
    .line 50
    :cond_2
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->f:Leza;

    .line 51
    .line 52
    invoke-virtual {v0}, Leza;->c()V

    .line 53
    .line 54
    .line 55
    const/4 v0, 0x0

    .line 56
    iput-boolean v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->j:Z

    .line 57
    .line 58
    invoke-super {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/SymbolsKeyboard;->f()V

    .line 59
    .line 60
    .line 61
    return-void
.end method

.method public final fa(Lojj;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->z:Lpnq;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lpnq;->O(Lojj;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method protected final fb(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)V
    .locals 2

    .line 1
    invoke-super {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/keyboard/impl/SymbolsKeyboard;->fb(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)V

    .line 2
    .line 3
    .line 4
    iget-object v0, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->b:Lqgi;

    .line 5
    .line 6
    sget-object v1, Lqgi;->a:Lqgi;

    .line 7
    .line 8
    if-ne v0, v1, :cond_0

    .line 9
    .line 10
    invoke-static {}, Lskh;->a()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    const v0, 0x7f0b14d2

    .line 17
    .line 18
    .line 19
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    check-cast v0, Lcom/google/android/libraries/inputmethod/emoji/widget/FixedSizeEmojiListHolder;

    .line 24
    .line 25
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->b:Lcom/google/android/libraries/inputmethod/emoji/widget/FixedSizeEmojiListHolder;

    .line 26
    .line 27
    :cond_0
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->i:Lpnk;

    .line 28
    .line 29
    invoke-interface {p0, p1, p2}, Lpnk;->fb(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)V

    .line 30
    .line 31
    .line 32
    return-void
.end method

.method protected final fc(Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->c:Loiv;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0}, Loiv;->close()V

    .line 7
    .line 8
    .line 9
    iput-object v1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->c:Loiv;

    .line 10
    .line 11
    :cond_0
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->b:Lqgi;

    .line 12
    .line 13
    sget-object v2, Lqgi;->a:Lqgi;

    .line 14
    .line 15
    if-ne v0, v2, :cond_1

    .line 16
    .line 17
    iput-object v1, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->b:Lcom/google/android/libraries/inputmethod/emoji/widget/FixedSizeEmojiListHolder;

    .line 18
    .line 19
    :cond_1
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->i:Lpnk;

    .line 20
    .line 21
    invoke-interface {p0, p1}, Lpnk;->fc(Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public final i(IZ)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->z:Lpnq;

    .line 2
    .line 3
    const/4 p2, 0x0

    .line 4
    invoke-interface {p0, p1, p2}, Lpnq;->ab(IZ)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final j(Lozm;Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->z:Lpnq;

    .line 2
    .line 3
    invoke-interface {p0, p1, p2}, Lpnq;->ad(Lozm;Z)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic k(Ljava/util/List;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final l(Z)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->z()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->i:Lpnk;

    .line 8
    .line 9
    invoke-interface {p0, p1}, Lpnk;->a(Z)I

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 5

    .line 1
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_2

    .line 7
    .line 8
    iget v2, v0, Lqey;->c:I

    .line 9
    .line 10
    const/16 v3, -0x278f

    .line 11
    .line 12
    const/4 v4, 0x1

    .line 13
    if-ne v2, v3, :cond_0

    .line 14
    .line 15
    iget-object v0, v0, Lqey;->e:Ljava/lang/Object;

    .line 16
    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    instance-of v2, v0, Lqgi;

    .line 20
    .line 21
    if-eqz v2, :cond_0

    .line 22
    .line 23
    sget-object v2, Lqgi;->a:Lqgi;

    .line 24
    .line 25
    invoke-virtual {v0, v2}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-eqz v0, :cond_0

    .line 30
    .line 31
    iput-boolean v4, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->j:Z

    .line 32
    .line 33
    invoke-virtual {p0, v2}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->gm(Lqgi;)V

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    invoke-super {p0, p1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/SymbolsKeyboard;->m(Lojj;)Z

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    if-nez v0, :cond_1

    .line 42
    .line 43
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->i:Lpnk;

    .line 44
    .line 45
    invoke-interface {v0, p1}, Lpnk;->j(Lojj;)Z

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    if-nez v0, :cond_1

    .line 50
    .line 51
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->f:Leza;

    .line 52
    .line 53
    invoke-virtual {p0, p1}, Leza;->m(Lojj;)Z

    .line 54
    .line 55
    .line 56
    move-result p0

    .line 57
    if-eqz p0, :cond_2

    .line 58
    .line 59
    :cond_1
    :goto_0
    move v1, v4

    .line 60
    :cond_2
    return v1
.end method

.method public final synthetic o(Lozm;Z)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic p()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final q(Lqgi;)Z
    .locals 3

    .line 1
    sget-object v0, Lqgi;->a:Lqgi;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-ne p1, v0, :cond_0

    .line 5
    .line 6
    iget-boolean v2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->j:Z

    .line 7
    .line 8
    if-nez v2, :cond_2

    .line 9
    .line 10
    :cond_0
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eZ(Lqgi;)Z

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    if-nez v2, :cond_1

    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    goto :goto_0

    .line 18
    :cond_1
    if-ne p1, v0, :cond_2

    .line 19
    .line 20
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->z:Lpnq;

    .line 21
    .line 22
    sget-object v0, Lqge;->b:Lqge;

    .line 23
    .line 24
    invoke-interface {p0, v0, p1}, Lpnq;->ax(Lqge;Lqgi;)Z

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    :cond_2
    :goto_0
    return v1
.end method

.method public final s(Lwyx;I)Lwyx;
    .locals 6

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0, p2}, Ljava/util/ArrayList;-><init>(I)V

    .line 4
    .line 5
    .line 6
    invoke-static {p2}, Lxku;->o(I)Ljava/util/HashSet;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    const/4 v2, 0x0

    .line 11
    move v3, v2

    .line 12
    :goto_0
    invoke-virtual {p1}, Lwyx;->size()I

    .line 13
    .line 14
    .line 15
    move-result v4

    .line 16
    if-ge v3, v4, :cond_1

    .line 17
    .line 18
    invoke-interface {v1}, Ljava/util/Set;->size()I

    .line 19
    .line 20
    .line 21
    move-result v4

    .line 22
    if-ge v4, p2, :cond_1

    .line 23
    .line 24
    invoke-virtual {p1, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v4

    .line 28
    check-cast v4, Ljava/lang/String;

    .line 29
    .line 30
    if-eqz v4, :cond_0

    .line 31
    .line 32
    invoke-static {}, Loia;->a()Loia;

    .line 33
    .line 34
    .line 35
    iget-object v5, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->g:Lohs;

    .line 36
    .line 37
    invoke-static {v4, v5}, Loia;->d(Ljava/lang/String;Lohs;)Z

    .line 38
    .line 39
    .line 40
    move-result v5

    .line 41
    if-eqz v5, :cond_0

    .line 42
    .line 43
    invoke-interface {v1, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 44
    .line 45
    .line 46
    move-result v5

    .line 47
    if-eqz v5, :cond_0

    .line 48
    .line 49
    invoke-interface {v0, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 50
    .line 51
    .line 52
    :cond_0
    add-int/lit8 v3, v3, 0x1

    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_1
    :goto_1
    sget-object p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->d:[Ljava/lang/String;

    .line 56
    .line 57
    array-length p1, p0

    .line 58
    const/4 p1, 0x7

    .line 59
    if-ge v2, p1, :cond_3

    .line 60
    .line 61
    invoke-interface {v1}, Ljava/util/Set;->size()I

    .line 62
    .line 63
    .line 64
    move-result p1

    .line 65
    if-ge p1, p2, :cond_3

    .line 66
    .line 67
    aget-object p0, p0, v2

    .line 68
    .line 69
    invoke-interface {v1, p0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 70
    .line 71
    .line 72
    move-result p1

    .line 73
    if-eqz p1, :cond_2

    .line 74
    .line 75
    invoke-interface {v0, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 76
    .line 77
    .line 78
    :cond_2
    add-int/lit8 v2, v2, 0x1

    .line 79
    .line 80
    goto :goto_1

    .line 81
    :cond_3
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    return-object p0
.end method

.method public final v(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->c:Loiv;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Loiv;->c()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final w(Loip;)V
    .locals 9

    .line 1
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->z:Lpnq;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p1, Loip;->b:Ljava/lang/String;

    .line 6
    .line 7
    new-instance v2, Lqey;

    .line 8
    .line 9
    sget-object v3, Lqex;->c:Lqex;

    .line 10
    .line 11
    const v4, 0x7fffffff

    .line 12
    .line 13
    .line 14
    const/16 v5, -0x272b

    .line 15
    .line 16
    invoke-direct {v2, v5, v3, v1, v4}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 17
    .line 18
    .line 19
    invoke-static {v2}, Lojj;->d(Lqey;)Lojj;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    invoke-interface {v0, v2}, Lpnq;->O(Lojj;)V

    .line 24
    .line 25
    .line 26
    invoke-interface {v0}, Lpnq;->D()Lqhw;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    sget-object v2, Lojn;->a:Lojn;

    .line 31
    .line 32
    sget-object v3, Lxqp;->a:Lxqp;

    .line 33
    .line 34
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 35
    .line 36
    .line 37
    move-result-object v3

    .line 38
    invoke-virtual {v3}, Laawz;->O()V

    .line 39
    .line 40
    .line 41
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 42
    .line 43
    check-cast v4, Lxqp;

    .line 44
    .line 45
    const/4 v5, 0x7

    .line 46
    iput v5, v4, Lxqp;->c:I

    .line 47
    .line 48
    iget v5, v4, Lxqp;->b:I

    .line 49
    .line 50
    const/4 v6, 0x1

    .line 51
    or-int/2addr v5, v6

    .line 52
    iput v5, v4, Lxqp;->b:I

    .line 53
    .line 54
    sget-object v4, Lxqo;->m:Lxqo;

    .line 55
    .line 56
    invoke-virtual {v3}, Laawz;->O()V

    .line 57
    .line 58
    .line 59
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 60
    .line 61
    check-cast v5, Lxqp;

    .line 62
    .line 63
    iget v4, v4, Lxqo;->w:I

    .line 64
    .line 65
    iput v4, v5, Lxqp;->d:I

    .line 66
    .line 67
    iget v4, v5, Lxqp;->b:I

    .line 68
    .line 69
    const/4 v7, 0x2

    .line 70
    or-int/2addr v4, v7

    .line 71
    iput v4, v5, Lxqp;->b:I

    .line 72
    .line 73
    sget-object v4, Lxui;->a:Lxui;

    .line 74
    .line 75
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 76
    .line 77
    .line 78
    move-result-object v4

    .line 79
    invoke-virtual {v4}, Laawz;->O()V

    .line 80
    .line 81
    .line 82
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 83
    .line 84
    check-cast v5, Lxui;

    .line 85
    .line 86
    iput v6, v5, Lxui;->c:I

    .line 87
    .line 88
    iget v8, v5, Lxui;->b:I

    .line 89
    .line 90
    or-int/2addr v8, v6

    .line 91
    iput v8, v5, Lxui;->b:I

    .line 92
    .line 93
    iget-boolean p1, p1, Loip;->g:Z

    .line 94
    .line 95
    invoke-virtual {v4}, Laawz;->O()V

    .line 96
    .line 97
    .line 98
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 99
    .line 100
    check-cast v5, Lxui;

    .line 101
    .line 102
    iget v8, v5, Lxui;->b:I

    .line 103
    .line 104
    or-int/lit8 v8, v8, 0x4

    .line 105
    .line 106
    iput v8, v5, Lxui;->b:I

    .line 107
    .line 108
    iput-boolean p1, v5, Lxui;->e:Z

    .line 109
    .line 110
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 111
    .line 112
    .line 113
    move-result-object p1

    .line 114
    check-cast p1, Lxui;

    .line 115
    .line 116
    invoke-virtual {v3}, Laawz;->O()V

    .line 117
    .line 118
    .line 119
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 120
    .line 121
    check-cast v4, Lxqp;

    .line 122
    .line 123
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    iput-object p1, v4, Lxqp;->m:Lxui;

    .line 127
    .line 128
    iget p1, v4, Lxqp;->b:I

    .line 129
    .line 130
    or-int/lit16 p1, p1, 0x800

    .line 131
    .line 132
    iput p1, v4, Lxqp;->b:I

    .line 133
    .line 134
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 135
    .line 136
    .line 137
    move-result-object p1

    .line 138
    new-array v3, v7, [Ljava/lang/Object;

    .line 139
    .line 140
    const/4 v4, 0x0

    .line 141
    aput-object v1, v3, v4

    .line 142
    .line 143
    aput-object p1, v3, v6

    .line 144
    .line 145
    invoke-interface {v0, v2, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 146
    .line 147
    .line 148
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->e:Lgsq;

    .line 149
    .line 150
    invoke-virtual {p0, v1}, Lgsq;->d(Ljava/lang/String;)V

    .line 151
    .line 152
    .line 153
    :cond_0
    return-void
.end method

.method protected final z()Z
    .locals 6

    .line 1
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->b:Lcom/google/android/libraries/inputmethod/emoji/widget/FixedSizeEmojiListHolder;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-wide v2, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->E:J

    .line 7
    .line 8
    const-wide v4, 0x200000000L

    .line 9
    .line 10
    .line 11
    .line 12
    .line 13
    and-long/2addr v2, v4

    .line 14
    cmp-long v0, v2, v4

    .line 15
    .line 16
    if-nez v0, :cond_0

    .line 17
    .line 18
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->x:Lqzm;

    .line 19
    .line 20
    const v0, 0x7f140a86

    .line 21
    .line 22
    .line 23
    invoke-virtual {p0, v0, v1}, Lcgm;->x(IZ)Z

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    if-eqz p0, :cond_0

    .line 28
    .line 29
    const/4 v1, 0x1

    .line 30
    :cond_0
    return v1
.end method
