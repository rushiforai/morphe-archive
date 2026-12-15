.class public Lptv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpst;
.implements Lokk;
.implements Lomj;
.implements Lobz;
.implements Lnzh;


# static fields
.field public static final a:Lxhg;


# instance fields
.field private final A:Lwsj;

.field private final B:Lptj;

.field private final C:Lrfe;

.field private final D:Ltsg;

.field private final E:Loao;

.field private F:Ltsc;

.field private G:Z

.field private H:Z

.field private I:Z

.field private J:Z

.field private K:I

.field private L:Landroid/graphics/Rect;

.field private M:Ljava/lang/Runnable;

.field private N:Z

.field private final O:Lqzl;

.field private final P:Lqpd;

.field private final Q:Lmtp;

.field private final R:Lmtr;

.field private final S:Lojx;

.field private final T:Lpvx;

.field private final U:Landroid/view/accessibility/AccessibilityManager$TouchExplorationStateChangeListener;

.field private V:Lpmq;

.field public final c:Landroid/content/Context;

.field public d:Lpss;

.field public final e:Lpty;

.field public f:Lpsr;

.field public g:Z

.field public h:Landroid/view/inputmethod/EditorInfo;

.field public i:Loam;

.field public j:Z

.field public k:Z

.field public l:Lxaf;

.field public m:Lpjl;

.field public final n:Lprd;

.field public final o:Landroid/graphics/Rect;

.field public p:I

.field public q:Z

.field public r:Z

.field s:Lqge;

.field public final t:Lojl;

.field public final u:Lqhw;

.field public v:Loki;

.field private final w:Lqzm;

.field private final x:Lptz;

.field private final y:Lazo;

.field private final z:Lpso;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/keyboardmode/KeyboardModeManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lptv;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Lpso;Lwsj;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lazo;

    .line 5
    .line 6
    invoke-direct {v0}, Lazo;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lptv;->y:Lazo;

    .line 10
    .line 11
    sget-object v0, Lpvn;->k:Lomh;

    .line 12
    .line 13
    sget-object v1, Lrfk;->a:Lrfk;

    .line 14
    .line 15
    new-instance v2, Lrfe;

    .line 16
    .line 17
    new-instance v3, Lwrt;

    .line 18
    .line 19
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 20
    .line 21
    .line 22
    invoke-direct {v3, v0}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    const/4 v0, 0x2

    .line 26
    invoke-direct {v2, v3, v1, v0}, Lrfh;-><init>(Lwrk;Lrfk;I)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v2}, Lrfh;->j()V

    .line 30
    .line 31
    .line 32
    iput-object v2, p0, Lptv;->C:Lrfe;

    .line 33
    .line 34
    const/4 v1, 0x0

    .line 35
    iput-boolean v1, p0, Lptv;->j:Z

    .line 36
    .line 37
    sget-object v2, Lxej;->a:Lxej;

    .line 38
    .line 39
    iput-object v2, p0, Lptv;->l:Lxaf;

    .line 40
    .line 41
    const/4 v2, 0x1

    .line 42
    iput-boolean v2, p0, Lptv;->G:Z

    .line 43
    .line 44
    iput-boolean v2, p0, Lptv;->H:Z

    .line 45
    .line 46
    iput-boolean v1, p0, Lptv;->I:Z

    .line 47
    .line 48
    iput-boolean v1, p0, Lptv;->J:Z

    .line 49
    .line 50
    new-instance v2, Landroid/graphics/Rect;

    .line 51
    .line 52
    invoke-direct {v2}, Landroid/graphics/Rect;-><init>()V

    .line 53
    .line 54
    .line 55
    iput-object v2, p0, Lptv;->o:Landroid/graphics/Rect;

    .line 56
    .line 57
    const/4 v2, 0x0

    .line 58
    iput-object v2, p0, Lptv;->s:Lqge;

    .line 59
    .line 60
    new-instance v2, Lifz;

    .line 61
    .line 62
    const/4 v3, 0x4

    .line 63
    invoke-direct {v2, p0, v3}, Lifz;-><init>(Ljava/lang/Object;I)V

    .line 64
    .line 65
    .line 66
    iput-object v2, p0, Lptv;->t:Lojl;

    .line 67
    .line 68
    new-instance v2, Lfhm;

    .line 69
    .line 70
    const/16 v3, 0xd

    .line 71
    .line 72
    invoke-direct {v2, p0, v3}, Lfhm;-><init>(Ljava/lang/Object;I)V

    .line 73
    .line 74
    .line 75
    iput-object v2, p0, Lptv;->O:Lqzl;

    .line 76
    .line 77
    new-instance v2, Lptp;

    .line 78
    .line 79
    invoke-direct {v2, p0}, Lptp;-><init>(Lptv;)V

    .line 80
    .line 81
    .line 82
    iput-object v2, p0, Lptv;->Q:Lmtp;

    .line 83
    .line 84
    new-instance v2, Lmtr;

    .line 85
    .line 86
    invoke-direct {v2, p0, v1}, Lmtr;-><init>(Lptv;I)V

    .line 87
    .line 88
    .line 89
    iput-object v2, p0, Lptv;->R:Lmtr;

    .line 90
    .line 91
    new-instance v2, Lptq;

    .line 92
    .line 93
    invoke-direct {v2, p0}, Lptq;-><init>(Lptv;)V

    .line 94
    .line 95
    .line 96
    iput-object v2, p0, Lptv;->S:Lojx;

    .line 97
    .line 98
    new-instance v2, Lptr;

    .line 99
    .line 100
    invoke-direct {v2, p0}, Lptr;-><init>(Lptv;)V

    .line 101
    .line 102
    .line 103
    iput-object v2, p0, Lptv;->T:Lpvx;

    .line 104
    .line 105
    new-instance v2, Lptn;

    .line 106
    .line 107
    invoke-direct {v2, p0, v1}, Lptn;-><init>(Ljava/lang/Object;I)V

    .line 108
    .line 109
    .line 110
    iput-object v2, p0, Lptv;->U:Landroid/view/accessibility/AccessibilityManager$TouchExplorationStateChangeListener;

    .line 111
    .line 112
    iput-object p1, p0, Lptv;->c:Landroid/content/Context;

    .line 113
    .line 114
    iput-object p2, p0, Lptv;->u:Lqhw;

    .line 115
    .line 116
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 117
    .line 118
    .line 119
    move-result-object v2

    .line 120
    iput-object v2, p0, Lptv;->w:Lqzm;

    .line 121
    .line 122
    new-instance v3, Lptz;

    .line 123
    .line 124
    invoke-direct {v3, p1, p2}, Lptz;-><init>(Landroid/content/Context;Lqhw;)V

    .line 125
    .line 126
    .line 127
    iput-object v3, p0, Lptv;->x:Lptz;

    .line 128
    .line 129
    invoke-static {}, Loap;->a()Loam;

    .line 130
    .line 131
    .line 132
    move-result-object p2

    .line 133
    iput-object p2, p0, Lptv;->i:Loam;

    .line 134
    .line 135
    new-instance p2, Lprd;

    .line 136
    .line 137
    invoke-direct {p2, v2}, Lprd;-><init>(Lqzm;)V

    .line 138
    .line 139
    .line 140
    iput-object p2, p0, Lptv;->n:Lprd;

    .line 141
    .line 142
    invoke-static {}, Lriw;->f()Z

    .line 143
    .line 144
    .line 145
    move-result p2

    .line 146
    iput-boolean p2, p0, Lptv;->q:Z

    .line 147
    .line 148
    invoke-virtual {p0}, Lptv;->ae()V

    .line 149
    .line 150
    .line 151
    iput-object p3, p0, Lptv;->z:Lpso;

    .line 152
    .line 153
    iput-object p4, p0, Lptv;->A:Lwsj;

    .line 154
    .line 155
    new-instance p2, Lptj;

    .line 156
    .line 157
    invoke-direct {p2, p1, p0}, Lptj;-><init>(Landroid/content/Context;Lptv;)V

    .line 158
    .line 159
    .line 160
    iput-object p2, p0, Lptv;->B:Lptj;

    .line 161
    .line 162
    new-instance p1, Lpty;

    .line 163
    .line 164
    invoke-direct {p1, p0}, Lpty;-><init>(Lptv;)V

    .line 165
    .line 166
    .line 167
    iput-object p1, p0, Lptv;->e:Lpty;

    .line 168
    .line 169
    new-instance p1, Lpjz;

    .line 170
    .line 171
    invoke-direct {p1, p0, v0}, Lpjz;-><init>(Ljava/lang/Object;I)V

    .line 172
    .line 173
    .line 174
    sget-object p2, Lobl;->a:Lqpc;

    .line 175
    .line 176
    new-instance p2, Lobi;

    .line 177
    .line 178
    invoke-direct {p2, p1}, Lobi;-><init>(Ljava/util/function/Consumer;)V

    .line 179
    .line 180
    .line 181
    new-instance p3, Lobj;

    .line 182
    .line 183
    invoke-direct {p3, p1}, Lobj;-><init>(Ljava/util/function/Consumer;)V

    .line 184
    .line 185
    .line 186
    sget-object p1, Lobl;->a:Lqpc;

    .line 187
    .line 188
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 189
    .line 190
    .line 191
    move-result-object p1

    .line 192
    sget-object p4, Lqpg;->a:Ljava/util/Map;

    .line 193
    .line 194
    new-instance p4, Lqpf;

    .line 195
    .line 196
    invoke-direct {p4, v1, p2, p3, p1}, Lqpf;-><init>(ZLjava/lang/Runnable;Ljava/lang/Runnable;Ljava/lang/Class;)V

    .line 197
    .line 198
    .line 199
    iput-object p4, p0, Lptv;->P:Lqpd;

    .line 200
    .line 201
    new-instance p1, Lpts;

    .line 202
    .line 203
    invoke-direct {p1, p0}, Lpts;-><init>(Lptv;)V

    .line 204
    .line 205
    .line 206
    iput-object p1, p0, Lptv;->D:Ltsg;

    .line 207
    .line 208
    new-instance p1, Lptt;

    .line 209
    .line 210
    invoke-direct {p1, p0}, Lptt;-><init>(Lptv;)V

    .line 211
    .line 212
    .line 213
    iput-object p1, p0, Lptv;->E:Loao;

    .line 214
    .line 215
    return-void
.end method

.method static L(Landroid/content/Context;Loam;)Lpvm;
    .locals 2

    .line 1
    invoke-static {p1}, Lpvq;->b(Loam;)I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    if-nez p1, :cond_0

    .line 6
    .line 7
    sget-object p0, Lpvm;->a:Lpvm;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    const-string v1, ""

    .line 15
    .line 16
    invoke-virtual {v0, p1, v1}, Lcgm;->o(ILjava/lang/String;)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    invoke-static {p0, p1}, Lpvr;->l(Landroid/content/Context;Ljava/lang/String;)Lpvm;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    :goto_0
    return-object p0
.end method

.method private final am(I)I
    .locals 5

    .line 1
    const-string v0, "isKeyboardModeSupported"

    .line 2
    .line 3
    const-string v1, "com/google/android/libraries/inputmethod/keyboardmode/KeyboardModeManager"

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const-string v3, "KeyboardModeManager.java"

    .line 7
    .line 8
    if-eqz p1, :cond_5

    .line 9
    .line 10
    if-eq p1, v2, :cond_4

    .line 11
    .line 12
    const/4 v4, 0x2

    .line 13
    if-eq p1, v4, :cond_3

    .line 14
    .line 15
    const/4 v4, 0x3

    .line 16
    if-eq p1, v4, :cond_2

    .line 17
    .line 18
    const/4 v4, 0x4

    .line 19
    if-eq p1, v4, :cond_1

    .line 20
    .line 21
    const/4 v4, 0x5

    .line 22
    if-eq p1, v4, :cond_0

    .line 23
    .line 24
    sget-object p0, Lptv;->a:Lxhg;

    .line 25
    .line 26
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    check-cast p0, Lxhd;

    .line 31
    .line 32
    const/16 v4, 0x57b

    .line 33
    .line 34
    invoke-interface {p0, v1, v0, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    check-cast p0, Lxhd;

    .line 39
    .line 40
    const-string v0, "Invalid mode: %s"

    .line 41
    .line 42
    invoke-interface {p0, v0, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 43
    .line 44
    .line 45
    goto :goto_1

    .line 46
    :cond_0
    iget-object p0, p0, Lptv;->m:Lpjl;

    .line 47
    .line 48
    if-nez p0, :cond_7

    .line 49
    .line 50
    const/4 p0, 0x0

    .line 51
    goto :goto_0

    .line 52
    :cond_1
    invoke-direct {p0}, Lptv;->ax()Z

    .line 53
    .line 54
    .line 55
    move-result p0

    .line 56
    goto :goto_0

    .line 57
    :cond_2
    invoke-direct {p0}, Lptv;->au()Z

    .line 58
    .line 59
    .line 60
    move-result p0

    .line 61
    goto :goto_0

    .line 62
    :cond_3
    invoke-direct {p0}, Lptv;->av()Z

    .line 63
    .line 64
    .line 65
    move-result p0

    .line 66
    goto :goto_0

    .line 67
    :cond_4
    move p0, v2

    .line 68
    :goto_0
    if-eqz p0, :cond_6

    .line 69
    .line 70
    goto :goto_2

    .line 71
    :cond_5
    sget-object p0, Lptv;->a:Lxhg;

    .line 72
    .line 73
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    check-cast p0, Lxhd;

    .line 78
    .line 79
    const/16 p1, 0x577

    .line 80
    .line 81
    invoke-interface {p0, v1, v0, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    check-cast p0, Lxhd;

    .line 86
    .line 87
    const-string p1, "Unknown keyboard mode"

    .line 88
    .line 89
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    :cond_6
    :goto_1
    move p1, v2

    .line 93
    :cond_7
    :goto_2
    return p1
.end method

.method private final an()I
    .locals 0

    .line 1
    iget-object p0, p0, Lptv;->x:Lptz;

    .line 2
    .line 3
    invoke-virtual {p0}, Lptz;->b()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method private final ao()I
    .locals 0

    .line 1
    iget-object p0, p0, Lptv;->x:Lptz;

    .line 2
    .line 3
    invoke-virtual {p0}, Lptz;->c()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method private final ap()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lptv;->r:Z

    .line 3
    .line 4
    sget-object v1, Lpvn;->d:Lomh;

    .line 5
    .line 6
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    check-cast v1, Ljava/lang/Boolean;

    .line 11
    .line 12
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    iget-object v1, p0, Lptv;->z:Lpso;

    .line 19
    .line 20
    invoke-interface {v1}, Lpso;->c()Z

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    if-eqz v1, :cond_0

    .line 25
    .line 26
    iget-object p0, p0, Lptv;->w:Lqzm;

    .line 27
    .line 28
    const v1, 0x7f140981

    .line 29
    .line 30
    .line 31
    invoke-virtual {p0, v1, v0}, Lcgm;->q(IZ)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    sget-object v1, Lpvn;->e:Lomh;

    .line 36
    .line 37
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    check-cast v1, Ljava/lang/Boolean;

    .line 42
    .line 43
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 44
    .line 45
    .line 46
    move-result v1

    .line 47
    if-eqz v1, :cond_1

    .line 48
    .line 49
    invoke-direct {p0}, Lptv;->at()Z

    .line 50
    .line 51
    .line 52
    move-result v1

    .line 53
    if-eqz v1, :cond_1

    .line 54
    .line 55
    iget-object p0, p0, Lptv;->w:Lqzm;

    .line 56
    .line 57
    const v1, 0x7f140983

    .line 58
    .line 59
    .line 60
    invoke-virtual {p0, v1, v0}, Lcgm;->q(IZ)V

    .line 61
    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_1
    iget-object v1, p0, Lptv;->C:Lrfe;

    .line 65
    .line 66
    iget-object v2, p0, Lptv;->h:Landroid/view/inputmethod/EditorInfo;

    .line 67
    .line 68
    invoke-static {v1, v2}, Lodi;->y(Lrfe;Landroid/view/inputmethod/EditorInfo;)Z

    .line 69
    .line 70
    .line 71
    move-result v1

    .line 72
    if-eqz v1, :cond_2

    .line 73
    .line 74
    sget-object v1, Lpvn;->c:Lomh;

    .line 75
    .line 76
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v1

    .line 80
    check-cast v1, Ljava/lang/Boolean;

    .line 81
    .line 82
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 83
    .line 84
    .line 85
    move-result v1

    .line 86
    if-eqz v1, :cond_2

    .line 87
    .line 88
    invoke-static {}, Lriw;->f()Z

    .line 89
    .line 90
    .line 91
    move-result v1

    .line 92
    if-eqz v1, :cond_2

    .line 93
    .line 94
    iget-object p0, p0, Lptv;->w:Lqzm;

    .line 95
    .line 96
    const v1, 0x7f140982

    .line 97
    .line 98
    .line 99
    invoke-virtual {p0, v1, v0}, Lcgm;->q(IZ)V

    .line 100
    .line 101
    .line 102
    :cond_2
    :goto_0
    return-void
.end method

.method private final aq(Landroid/graphics/Rect;)V
    .locals 9

    .line 1
    sget-object v0, Lptv;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lxhd;

    .line 8
    .line 9
    const/16 v2, 0x225

    .line 10
    .line 11
    const-string v3, "com/google/android/libraries/inputmethod/keyboardmode/KeyboardModeManager"

    .line 12
    .line 13
    const-string v4, "pinToTabletopMode"

    .line 14
    .line 15
    const-string v5, "KeyboardModeManager.java"

    .line 16
    .line 17
    invoke-interface {v1, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lxhd;

    .line 22
    .line 23
    const-string v2, "Pin %s to hinge: %s"

    .line 24
    .line 25
    iget-object v6, p0, Lptv;->f:Lpsr;

    .line 26
    .line 27
    invoke-interface {v1, v2, v6, p1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    iget-object v1, p0, Lptv;->L:Landroid/graphics/Rect;

    .line 31
    .line 32
    const/4 v2, 0x0

    .line 33
    const/4 v6, 0x1

    .line 34
    if-eqz v1, :cond_0

    .line 35
    .line 36
    iget-object v1, p0, Lptv;->f:Lpsr;

    .line 37
    .line 38
    instance-of v1, v1, Lpsw;

    .line 39
    .line 40
    if-eqz v1, :cond_0

    .line 41
    .line 42
    move v1, v6

    .line 43
    goto :goto_0

    .line 44
    :cond_0
    move v1, v2

    .line 45
    :goto_0
    iput-object p1, p0, Lptv;->L:Landroid/graphics/Rect;

    .line 46
    .line 47
    if-eqz v1, :cond_1

    .line 48
    .line 49
    invoke-virtual {p0}, Lptv;->ac()V

    .line 50
    .line 51
    .line 52
    invoke-virtual {p0}, Lptv;->Z()V

    .line 53
    .line 54
    .line 55
    goto :goto_3

    .line 56
    :cond_1
    const-wide/16 v7, 0x2

    .line 57
    .line 58
    const p1, 0x7f1410fb

    .line 59
    .line 60
    .line 61
    :try_start_0
    invoke-virtual {p0, v7, v8, v6}, Lptv;->O(JZ)V

    .line 62
    .line 63
    .line 64
    iget-object v1, p0, Lptv;->f:Lpsr;

    .line 65
    .line 66
    if-eqz v1, :cond_4

    .line 67
    .line 68
    instance-of v1, v1, Lpsw;

    .line 69
    .line 70
    if-nez v1, :cond_4

    .line 71
    .line 72
    iget-object v1, p0, Lptv;->x:Lptz;

    .line 73
    .line 74
    invoke-virtual {v1}, Lptz;->b()I

    .line 75
    .line 76
    .line 77
    move-result v1

    .line 78
    if-eq v1, v6, :cond_3

    .line 79
    .line 80
    const/4 v7, 0x4

    .line 81
    if-ne v1, v7, :cond_2

    .line 82
    .line 83
    move v1, v7

    .line 84
    goto :goto_1

    .line 85
    :cond_2
    move v1, v6

    .line 86
    :cond_3
    :goto_1
    invoke-direct {p0, v1}, Lptv;->am(I)I

    .line 87
    .line 88
    .line 89
    move-result v1

    .line 90
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 91
    .line 92
    .line 93
    move-result-object v0

    .line 94
    check-cast v0, Lxhd;

    .line 95
    .line 96
    const/16 v7, 0x233

    .line 97
    .line 98
    invoke-interface {v0, v3, v4, v7, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    check-cast v0, Lxhd;

    .line 103
    .line 104
    const-string v3, "Switch keyboard mode from %s to %s for pining to tabletop mode"

    .line 105
    .line 106
    invoke-virtual {p0}, Lptv;->H()I

    .line 107
    .line 108
    .line 109
    move-result v4

    .line 110
    invoke-interface {v0, v3, v4, v1}, Lxhd;->z(Ljava/lang/String;II)V

    .line 111
    .line 112
    .line 113
    invoke-virtual {p0, v1, v2, v2}, Lptv;->ai(IZZ)Z

    .line 114
    .line 115
    .line 116
    goto :goto_2

    .line 117
    :cond_4
    invoke-virtual {p0}, Lptv;->ac()V

    .line 118
    .line 119
    .line 120
    invoke-virtual {p0}, Lptv;->Z()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 121
    .line 122
    .line 123
    :goto_2
    iget-object v0, p0, Lptv;->d:Lpss;

    .line 124
    .line 125
    invoke-interface {v0, v6}, Lpss;->ao(Z)V

    .line 126
    .line 127
    .line 128
    sget-boolean v0, Lmqs;->a:Z

    .line 129
    .line 130
    if-nez v0, :cond_5

    .line 131
    .line 132
    invoke-virtual {p0}, Lptv;->J()Lmrd;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    invoke-interface {p0, p1}, Lmrd;->a(I)Lycb;

    .line 137
    .line 138
    .line 139
    :cond_5
    :goto_3
    return-void

    .line 140
    :catchall_0
    move-exception v0

    .line 141
    iget-object v1, p0, Lptv;->d:Lpss;

    .line 142
    .line 143
    invoke-interface {v1, v6}, Lpss;->ao(Z)V

    .line 144
    .line 145
    .line 146
    sget-boolean v1, Lmqs;->a:Z

    .line 147
    .line 148
    if-nez v1, :cond_6

    .line 149
    .line 150
    invoke-virtual {p0}, Lptv;->J()Lmrd;

    .line 151
    .line 152
    .line 153
    move-result-object p0

    .line 154
    invoke-interface {p0, p1}, Lmrd;->a(I)Lycb;

    .line 155
    .line 156
    .line 157
    :cond_6
    throw v0
.end method

.method private final ar(II)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lptv;->g:Z

    .line 3
    .line 4
    iget-object v0, p0, Lptv;->f:Lpsr;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-interface {v0}, Lpsr;->iz()V

    .line 9
    .line 10
    .line 11
    :cond_0
    iget-object p0, p0, Lptv;->x:Lptz;

    .line 12
    .line 13
    iget v0, p0, Lptz;->i:I

    .line 14
    .line 15
    if-nez v0, :cond_1

    .line 16
    .line 17
    invoke-static {p2, p1}, Lpvp;->c(II)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_1
    iget v0, p0, Lptz;->j:I

    .line 22
    .line 23
    if-nez v0, :cond_2

    .line 24
    .line 25
    iput p1, p0, Lptz;->j:I

    .line 26
    .line 27
    :cond_2
    iput p2, p0, Lptz;->k:I

    .line 28
    .line 29
    const/4 p1, 0x0

    .line 30
    iput-boolean p1, p0, Lptz;->l:Z

    .line 31
    .line 32
    :goto_0
    return-void
.end method

.method private final as(Z)Z
    .locals 5

    .line 1
    invoke-direct {p0}, Lptv;->an()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-static {}, Loap;->a()Loam;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-static {v1}, Lpvr;->n(Loam;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    iget-object v2, p0, Lptv;->c:Landroid/content/Context;

    .line 14
    .line 15
    invoke-static {v2, v1}, Lpvr;->b(Landroid/content/Context;Ljava/lang/String;)I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    invoke-direct {p0, v1}, Lptv;->am(I)I

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    const/4 v2, 0x3

    .line 24
    const/4 v3, 0x1

    .line 25
    const/4 v4, 0x2

    .line 26
    if-eq v1, v4, :cond_0

    .line 27
    .line 28
    if-ne v1, v2, :cond_1

    .line 29
    .line 30
    :cond_0
    move v1, v3

    .line 31
    :cond_1
    if-eq v0, v4, :cond_2

    .line 32
    .line 33
    if-eq v0, v2, :cond_2

    .line 34
    .line 35
    const/4 v2, 0x4

    .line 36
    if-ne v0, v2, :cond_3

    .line 37
    .line 38
    invoke-direct {p0}, Lptv;->ax()Z

    .line 39
    .line 40
    .line 41
    move-result v2

    .line 42
    if-nez v2, :cond_3

    .line 43
    .line 44
    :cond_2
    move v0, v1

    .line 45
    :cond_3
    const/4 v1, 0x0

    .line 46
    invoke-virtual {p0, v0, p1, v1}, Lptv;->ai(IZZ)Z

    .line 47
    .line 48
    .line 49
    move-result p0

    .line 50
    return p0
.end method

.method private final at()Z
    .locals 11

    .line 1
    iget-object p0, p0, Lptv;->A:Lwsj;

    .line 2
    .line 3
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lpve;

    .line 8
    .line 9
    if-eqz p0, :cond_5

    .line 10
    .line 11
    sget-object v0, Landroid/os/Build;->MANUFACTURER:Ljava/lang/String;

    .line 12
    .line 13
    const-string v1, "oppo"

    .line 14
    .line 15
    invoke-static {v0, v1}, Lwcs;->B(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    const/4 v1, 0x0

    .line 20
    const-string v2, "com/google/android/libraries/inputmethod/keyboardmode/WindowManagerServiceWrapper"

    .line 21
    .line 22
    if-eqz v0, :cond_2

    .line 23
    .line 24
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 25
    .line 26
    const/16 v3, 0x1d

    .line 27
    .line 28
    if-le v0, v3, :cond_2

    .line 29
    .line 30
    iget-object v0, p0, Lpve;->d:Ljava/lang/reflect/Method;

    .line 31
    .line 32
    const-string v3, "isInSplitScreenMode"

    .line 33
    .line 34
    const-string v9, "WindowManagerServiceWrapper.java"

    .line 35
    .line 36
    if-nez v0, :cond_0

    .line 37
    .line 38
    sget-object p0, Lpve;->a:Lxhg;

    .line 39
    .line 40
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    check-cast p0, Lxhd;

    .line 45
    .line 46
    const/16 v0, 0x60

    .line 47
    .line 48
    invoke-interface {p0, v2, v3, v0, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    check-cast p0, Lxhd;

    .line 53
    .line 54
    const-string v0, "isInSplitScreenMode is not defined."

    .line 55
    .line 56
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    goto/16 :goto_3

    .line 60
    .line 61
    :cond_0
    :try_start_0
    iget-object p0, p0, Lpve;->b:Ljava/lang/Object;

    .line 62
    .line 63
    invoke-virtual {v0, p0, v1}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/IllegalAccessException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_0 .. :try_end_0} :catch_0

    .line 67
    instance-of v0, p0, Ljava/lang/Boolean;

    .line 68
    .line 69
    if-eqz v0, :cond_1

    .line 70
    .line 71
    check-cast p0, Ljava/lang/Boolean;

    .line 72
    .line 73
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 74
    .line 75
    .line 76
    move-result p0

    .line 77
    if-eqz p0, :cond_5

    .line 78
    .line 79
    goto :goto_1

    .line 80
    :cond_1
    sget-object p0, Lpve;->a:Lxhg;

    .line 81
    .line 82
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    check-cast p0, Lxhd;

    .line 87
    .line 88
    const/16 v0, 0x6d

    .line 89
    .line 90
    invoke-interface {p0, v2, v3, v0, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 91
    .line 92
    .line 93
    move-result-object p0

    .line 94
    check-cast p0, Lxhd;

    .line 95
    .line 96
    const-string v0, "isInSplitScreenMode() did not return boolean"

    .line 97
    .line 98
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 99
    .line 100
    .line 101
    goto/16 :goto_3

    .line 102
    .line 103
    :catch_0
    move-exception v0

    .line 104
    goto :goto_0

    .line 105
    :catch_1
    move-exception v0

    .line 106
    :goto_0
    move-object p0, v0

    .line 107
    move-object v10, p0

    .line 108
    sget-object p0, Lpve;->a:Lxhg;

    .line 109
    .line 110
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 111
    .line 112
    .line 113
    move-result-object v4

    .line 114
    const-string v7, "isInSplitScreenMode"

    .line 115
    .line 116
    const/16 v8, 0x67

    .line 117
    .line 118
    const-string v5, "Error while calling isInSplitScreenMode()"

    .line 119
    .line 120
    const-string v6, "com/google/android/libraries/inputmethod/keyboardmode/WindowManagerServiceWrapper"

    .line 121
    .line 122
    invoke-static/range {v4 .. v10}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 123
    .line 124
    .line 125
    goto :goto_3

    .line 126
    :cond_2
    iget-object v0, p0, Lpve;->c:Ljava/lang/reflect/Method;

    .line 127
    .line 128
    const-string v3, "getDockedStackSide"

    .line 129
    .line 130
    const-string v9, "WindowManagerServiceWrapper.java"

    .line 131
    .line 132
    if-nez v0, :cond_3

    .line 133
    .line 134
    sget-object p0, Lpve;->a:Lxhg;

    .line 135
    .line 136
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    check-cast p0, Lxhd;

    .line 141
    .line 142
    const/16 v0, 0x76

    .line 143
    .line 144
    invoke-interface {p0, v2, v3, v0, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    check-cast p0, Lxhd;

    .line 149
    .line 150
    const-string v0, "getDockedStackSide is not defined."

    .line 151
    .line 152
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 153
    .line 154
    .line 155
    goto :goto_3

    .line 156
    :cond_3
    :try_start_1
    iget-object p0, p0, Lpve;->b:Ljava/lang/Object;

    .line 157
    .line 158
    invoke-virtual {v0, p0, v1}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 159
    .line 160
    .line 161
    move-result-object p0
    :try_end_1
    .catch Ljava/lang/IllegalAccessException; {:try_start_1 .. :try_end_1} :catch_3
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_1 .. :try_end_1} :catch_2

    .line 162
    instance-of v0, p0, Ljava/lang/Integer;

    .line 163
    .line 164
    if-eqz v0, :cond_4

    .line 165
    .line 166
    check-cast p0, Ljava/lang/Integer;

    .line 167
    .line 168
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 169
    .line 170
    .line 171
    move-result p0

    .line 172
    const/4 v0, -0x1

    .line 173
    if-eq p0, v0, :cond_5

    .line 174
    .line 175
    :goto_1
    const/4 p0, 0x1

    .line 176
    goto :goto_4

    .line 177
    :cond_4
    sget-object p0, Lpve;->a:Lxhg;

    .line 178
    .line 179
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 180
    .line 181
    .line 182
    move-result-object p0

    .line 183
    check-cast p0, Lxhd;

    .line 184
    .line 185
    const/16 v0, 0x83

    .line 186
    .line 187
    invoke-interface {p0, v2, v3, v0, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 188
    .line 189
    .line 190
    move-result-object p0

    .line 191
    check-cast p0, Lxhd;

    .line 192
    .line 193
    const-string v0, "getDockedStackSide() did not return int"

    .line 194
    .line 195
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 196
    .line 197
    .line 198
    goto :goto_3

    .line 199
    :catch_2
    move-exception v0

    .line 200
    goto :goto_2

    .line 201
    :catch_3
    move-exception v0

    .line 202
    :goto_2
    move-object p0, v0

    .line 203
    move-object v10, p0

    .line 204
    sget-object p0, Lpve;->a:Lxhg;

    .line 205
    .line 206
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 207
    .line 208
    .line 209
    move-result-object v4

    .line 210
    const-string v7, "getDockedStackSide"

    .line 211
    .line 212
    const/16 v8, 0x7d

    .line 213
    .line 214
    const-string v5, "Error while calling getDockedStackSide()"

    .line 215
    .line 216
    const-string v6, "com/google/android/libraries/inputmethod/keyboardmode/WindowManagerServiceWrapper"

    .line 217
    .line 218
    invoke-static/range {v4 .. v10}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 219
    .line 220
    .line 221
    :cond_5
    :goto_3
    const/4 p0, 0x0

    .line 222
    :goto_4
    return p0
.end method

.method private final au()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lptv;->L:Landroid/graphics/Rect;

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

.method private final av()Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Lptv;->G:Z

    .line 2
    .line 3
    invoke-direct {p0, v0}, Lptv;->aw(Z)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method private final aw(Z)Z
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object p1, p0, Lptv;->y:Lazo;

    .line 4
    .line 5
    const/4 v0, 0x2

    .line 6
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    invoke-virtual {p1, v0}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    if-eqz p1, :cond_0

    .line 15
    .line 16
    invoke-virtual {p0}, Lptv;->I()Landroid/content/Context;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    invoke-static {p1}, Lpvr;->v(Landroid/content/Context;)Z

    .line 21
    .line 22
    .line 23
    move-result p1

    .line 24
    if-eqz p1, :cond_0

    .line 25
    .line 26
    iget-object p1, p0, Lptv;->c:Landroid/content/Context;

    .line 27
    .line 28
    iget-object p0, p0, Lptv;->w:Lqzm;

    .line 29
    .line 30
    invoke-static {p1, p0}, Lptm;->d(Landroid/content/Context;Lqzm;)Z

    .line 31
    .line 32
    .line 33
    move-result p0

    .line 34
    if-nez p0, :cond_0

    .line 35
    .line 36
    const/4 p0, 0x1

    .line 37
    goto :goto_0

    .line 38
    :cond_0
    const/4 p0, 0x0

    .line 39
    :goto_0
    return p0
.end method

.method private final ax()Z
    .locals 3

    .line 1
    iget-boolean v0, p0, Lptv;->H:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {}, Lpvr;->w()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Lptv;->y:Lazo;

    .line 12
    .line 13
    const/4 v1, 0x4

    .line 14
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    invoke-virtual {v0, v1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    if-eqz v0, :cond_0

    .line 23
    .line 24
    invoke-virtual {p0}, Lptv;->I()Landroid/content/Context;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    iget-object v1, p0, Lptv;->o:Landroid/graphics/Rect;

    .line 29
    .line 30
    invoke-virtual {v1}, Landroid/graphics/Rect;->width()I

    .line 31
    .line 32
    .line 33
    move-result v1

    .line 34
    iget-boolean v2, p0, Lptv;->q:Z

    .line 35
    .line 36
    invoke-static {v0, v1, v2}, Lpvr;->q(Landroid/content/Context;IZ)Z

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    if-eqz v0, :cond_0

    .line 41
    .line 42
    iget-object v0, p0, Lptv;->c:Landroid/content/Context;

    .line 43
    .line 44
    iget-object p0, p0, Lptv;->w:Lqzm;

    .line 45
    .line 46
    invoke-static {v0, p0}, Lptm;->d(Landroid/content/Context;Lqzm;)Z

    .line 47
    .line 48
    .line 49
    move-result p0

    .line 50
    if-nez p0, :cond_0

    .line 51
    .line 52
    const/4 p0, 0x1

    .line 53
    goto :goto_0

    .line 54
    :cond_0
    const/4 p0, 0x0

    .line 55
    :goto_0
    return p0
.end method

.method private final ay()Loki;
    .locals 0

    .line 1
    iget-object p0, p0, Lptv;->v:Loki;

    .line 2
    .line 3
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Loki;

    .line 8
    .line 9
    return-object p0
.end method


# virtual methods
.method public final A(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Lptv;->f:Lpsr;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0, p1}, Lpsr;->iF(I)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final B(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Lptv;->f:Lpsr;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0, p1}, Lpsr;->iG(I)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final C(Lpvj;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lptv;->f:Lpsr;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0, p1}, Lpsr;->iH(Lpvj;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final D(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lptv;->f:Lpsr;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0, p1}, Lpsr;->iI(Z)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final E()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lptv;->f:Lpsr;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Lpsr;->iJ()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method public final F(Lpss;Lpho;Lpmq;Z)V
    .locals 6

    .line 1
    iput-object p1, p0, Lptv;->d:Lpss;

    .line 2
    .line 3
    iget-object v0, p0, Lptv;->E:Loao;

    .line 4
    .line 5
    sget-object v1, Lyav;->a:Lyav;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Loao;->d(Ljava/util/concurrent/Executor;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0}, Lptv;->ab()V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lptv;->Q:Lmtp;

    .line 14
    .line 15
    sget-object v2, Lnqi;->b:Lnqi;

    .line 16
    .line 17
    invoke-virtual {v0, v2}, Lmtp;->e(Ljava/util/concurrent/Executor;)V

    .line 18
    .line 19
    .line 20
    iput-object p3, p0, Lptv;->V:Lpmq;

    .line 21
    .line 22
    iget-object p3, p0, Lptv;->x:Lptz;

    .line 23
    .line 24
    iget v0, p3, Lptz;->i:I

    .line 25
    .line 26
    if-nez v0, :cond_0

    .line 27
    .line 28
    const/4 v0, 0x0

    .line 29
    iput v0, p3, Lptz;->j:I

    .line 30
    .line 31
    iput v0, p3, Lptz;->k:I

    .line 32
    .line 33
    iput-boolean v0, p3, Lptz;->l:Z

    .line 34
    .line 35
    :cond_0
    const/4 v3, 0x1

    .line 36
    add-int/2addr v0, v3

    .line 37
    iput v0, p3, Lptz;->i:I

    .line 38
    .line 39
    iput-object p1, p3, Lptz;->b:Lpss;

    .line 40
    .line 41
    iget-object p1, p0, Lptv;->c:Landroid/content/Context;

    .line 42
    .line 43
    iget-object v0, p0, Lptv;->y:Lazo;

    .line 44
    .line 45
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 46
    .line 47
    .line 48
    move-result-object v3

    .line 49
    invoke-virtual {v0, v3}, Lbar;->containsKey(Ljava/lang/Object;)Z

    .line 50
    .line 51
    .line 52
    move-result v4

    .line 53
    if-nez v4, :cond_1

    .line 54
    .line 55
    new-instance v4, Lpuj;

    .line 56
    .line 57
    iget-object v5, p0, Lptv;->i:Loam;

    .line 58
    .line 59
    invoke-direct {v4, p1, p0, v5}, Lpux;-><init>(Landroid/content/Context;Lptv;Loam;)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {v0, v3, v4}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    :cond_1
    const/4 v3, 0x2

    .line 66
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 67
    .line 68
    .line 69
    move-result-object v3

    .line 70
    invoke-virtual {v0, v3}, Lbar;->containsKey(Ljava/lang/Object;)Z

    .line 71
    .line 72
    .line 73
    move-result v4

    .line 74
    if-nez v4, :cond_2

    .line 75
    .line 76
    new-instance v4, Lpun;

    .line 77
    .line 78
    iget-object v5, p0, Lptv;->i:Loam;

    .line 79
    .line 80
    invoke-direct {v4, p1, p0, v5}, Lpun;-><init>(Landroid/content/Context;Lptv;Loam;)V

    .line 81
    .line 82
    .line 83
    invoke-virtual {v0, v3, v4}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    :cond_2
    const/4 v3, 0x3

    .line 87
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 88
    .line 89
    .line 90
    move-result-object v3

    .line 91
    invoke-virtual {v0, v3}, Lbar;->containsKey(Ljava/lang/Object;)Z

    .line 92
    .line 93
    .line 94
    move-result v4

    .line 95
    if-nez v4, :cond_3

    .line 96
    .line 97
    new-instance v4, Lpsd;

    .line 98
    .line 99
    iget-object v5, p0, Lptv;->i:Loam;

    .line 100
    .line 101
    invoke-direct {v4, p1, p0, v5}, Lpsd;-><init>(Landroid/content/Context;Lptv;Loam;)V

    .line 102
    .line 103
    .line 104
    invoke-virtual {v0, v3, v4}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    :cond_3
    const/4 v3, 0x4

    .line 108
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 109
    .line 110
    .line 111
    move-result-object v3

    .line 112
    invoke-virtual {v0, v3}, Lbar;->containsKey(Ljava/lang/Object;)Z

    .line 113
    .line 114
    .line 115
    move-result v4

    .line 116
    if-nez v4, :cond_4

    .line 117
    .line 118
    new-instance v4, Lpvc;

    .line 119
    .line 120
    iget-object v5, p0, Lptv;->i:Loam;

    .line 121
    .line 122
    invoke-direct {v4, p1, p0, v5}, Lpux;-><init>(Landroid/content/Context;Lptv;Loam;)V

    .line 123
    .line 124
    .line 125
    invoke-virtual {v0, v3, v4}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 126
    .line 127
    .line 128
    :cond_4
    const/4 v3, 0x5

    .line 129
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 130
    .line 131
    .line 132
    move-result-object v3

    .line 133
    invoke-virtual {v0, v3}, Lbar;->containsKey(Ljava/lang/Object;)Z

    .line 134
    .line 135
    .line 136
    move-result v4

    .line 137
    if-nez v4, :cond_5

    .line 138
    .line 139
    new-instance v4, Lpsj;

    .line 140
    .line 141
    iget-object v5, p0, Lptv;->i:Loam;

    .line 142
    .line 143
    invoke-direct {v4, p1, p0, v5}, Lpsj;-><init>(Landroid/content/Context;Lptv;Loam;)V

    .line 144
    .line 145
    .line 146
    invoke-virtual {v0, v3, v4}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 147
    .line 148
    .line 149
    :cond_5
    invoke-direct {p0}, Lptv;->ay()Loki;

    .line 150
    .line 151
    .line 152
    move-result-object p1

    .line 153
    invoke-virtual {p1}, Loki;->A()Lpvz;

    .line 154
    .line 155
    .line 156
    move-result-object p1

    .line 157
    iget-object v0, p0, Lptv;->T:Lpvx;

    .line 158
    .line 159
    invoke-interface {p1, v0}, Lpvz;->l(Lpvx;)V

    .line 160
    .line 161
    .line 162
    invoke-virtual {p0}, Lptv;->R()V

    .line 163
    .line 164
    .line 165
    invoke-virtual {p0, p4}, Lptv;->w(Z)V

    .line 166
    .line 167
    .line 168
    if-eqz p2, :cond_6

    .line 169
    .line 170
    invoke-virtual {p0, p2}, Lptv;->z(Lpho;)V

    .line 171
    .line 172
    .line 173
    :cond_6
    iget-object p1, p0, Lptv;->M:Ljava/lang/Runnable;

    .line 174
    .line 175
    if-eqz p1, :cond_7

    .line 176
    .line 177
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 178
    .line 179
    .line 180
    const/4 p1, 0x0

    .line 181
    iput-object p1, p0, Lptv;->M:Ljava/lang/Runnable;

    .line 182
    .line 183
    :cond_7
    iget p1, p3, Lptz;->i:I

    .line 184
    .line 185
    add-int/lit8 p1, p1, -0x1

    .line 186
    .line 187
    iput p1, p3, Lptz;->i:I

    .line 188
    .line 189
    if-nez p1, :cond_9

    .line 190
    .line 191
    iget p1, p3, Lptz;->k:I

    .line 192
    .line 193
    iget p2, p3, Lptz;->j:I

    .line 194
    .line 195
    if-ne p1, p2, :cond_8

    .line 196
    .line 197
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 198
    .line 199
    .line 200
    move-result-object p1

    .line 201
    const-class p2, Lpvp;

    .line 202
    .line 203
    invoke-virtual {p1, p2}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 204
    .line 205
    .line 206
    move-result-object p1

    .line 207
    if-nez p1, :cond_9

    .line 208
    .line 209
    :cond_8
    iget p1, p3, Lptz;->k:I

    .line 210
    .line 211
    iget p2, p3, Lptz;->j:I

    .line 212
    .line 213
    invoke-static {p1, p2}, Lpvp;->c(II)V

    .line 214
    .line 215
    .line 216
    iget-boolean p1, p3, Lptz;->l:Z

    .line 217
    .line 218
    if-eqz p1, :cond_9

    .line 219
    .line 220
    iget p1, p3, Lptz;->k:I

    .line 221
    .line 222
    iget p2, p3, Lptz;->j:I

    .line 223
    .line 224
    invoke-static {p1, p2}, Lpvp;->d(II)V

    .line 225
    .line 226
    .line 227
    :cond_9
    invoke-virtual {p0}, Lptv;->J()Lmrd;

    .line 228
    .line 229
    .line 230
    move-result-object p1

    .line 231
    iget-object p2, p0, Lptv;->U:Landroid/view/accessibility/AccessibilityManager$TouchExplorationStateChangeListener;

    .line 232
    .line 233
    invoke-interface {p1, p2}, Lmrd;->o(Landroid/view/accessibility/AccessibilityManager$TouchExplorationStateChangeListener;)V

    .line 234
    .line 235
    .line 236
    iget-object p1, p0, Lptv;->D:Ltsg;

    .line 237
    .line 238
    invoke-virtual {p1, v1}, Ltsg;->e(Ljava/util/concurrent/Executor;)V

    .line 239
    .line 240
    .line 241
    iget-object p1, p0, Lptv;->P:Lqpd;

    .line 242
    .line 243
    if-eqz p1, :cond_a

    .line 244
    .line 245
    invoke-virtual {p1, v2}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 246
    .line 247
    .line 248
    :cond_a
    iget-object p1, p0, Lptv;->R:Lmtr;

    .line 249
    .line 250
    const-class p2, Lmts;

    .line 251
    .line 252
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 253
    .line 254
    .line 255
    move-result-object p3

    .line 256
    invoke-virtual {p3, p1, p2, v1}, Lqpm;->e(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)V

    .line 257
    .line 258
    .line 259
    iget-object p1, p0, Lptv;->S:Lojx;

    .line 260
    .line 261
    invoke-virtual {p1, v1}, Lojx;->d(Ljava/util/concurrent/Executor;)V

    .line 262
    .line 263
    .line 264
    iget-object p1, p0, Lptv;->w:Lqzm;

    .line 265
    .line 266
    iget-object p0, p0, Lptv;->O:Lqzl;

    .line 267
    .line 268
    const p2, 0x7f140989

    .line 269
    .line 270
    .line 271
    const p3, 0x7f140a9e

    .line 272
    .line 273
    .line 274
    const p4, 0x7f140a3d

    .line 275
    .line 276
    .line 277
    filled-new-array {p4, p2, p3}, [I

    .line 278
    .line 279
    .line 280
    move-result-object p2

    .line 281
    invoke-virtual {p1, p0, p2}, Lqzm;->ab(Lqzl;[I)V

    .line 282
    .line 283
    .line 284
    return-void
.end method

.method public final G(Lpmq;)V
    .locals 1

    .line 1
    iput-object p1, p0, Lptv;->V:Lpmq;

    .line 2
    .line 3
    iget-object v0, p0, Lptv;->f:Lpsr;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-boolean p0, p0, Lptv;->g:Z

    .line 8
    .line 9
    if-nez p0, :cond_0

    .line 10
    .line 11
    invoke-interface {v0, p1}, Lpsr;->iV(Lpmq;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final H()I
    .locals 0

    .line 1
    iget-object p0, p0, Lptv;->x:Lptz;

    .line 2
    .line 3
    invoke-virtual {p0}, Lptz;->a()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final I()Landroid/content/Context;
    .locals 0

    .line 1
    invoke-direct {p0}, Lptv;->ay()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Loki;->j()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final J()Lmrd;
    .locals 0

    .line 1
    invoke-direct {p0}, Lptv;->ay()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Loki;->dB()Lmrd;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final K()Lpnt;
    .locals 0

    .line 1
    iget-object p0, p0, Lptv;->d:Lpss;

    .line 2
    .line 3
    invoke-interface {p0}, Lpss;->dI()Lpnt;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final M()Lpvm;
    .locals 3

    .line 1
    iget-object v0, p0, Lptv;->i:Loam;

    .line 2
    .line 3
    invoke-static {v0}, Lpvq;->e(Loam;)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, -0x1

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    iget-object v2, p0, Lptv;->w:Lqzm;

    .line 11
    .line 12
    invoke-virtual {v2, v0, v1}, Lcgm;->l(II)I

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    :cond_0
    sget-object v0, Lpvm;->a:Lpvm;

    .line 17
    .line 18
    if-lez v1, :cond_1

    .line 19
    .line 20
    iget-object v0, p0, Lptv;->c:Landroid/content/Context;

    .line 21
    .line 22
    invoke-static {v1}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    invoke-static {v0, v1}, Lpvr;->l(Landroid/content/Context;Ljava/lang/String;)Lpvm;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    :cond_1
    invoke-static {v0}, Lpjh;->s(Lpvm;)Z

    .line 31
    .line 32
    .line 33
    move-result v1

    .line 34
    if-nez v1, :cond_2

    .line 35
    .line 36
    iget-object v0, p0, Lptv;->c:Landroid/content/Context;

    .line 37
    .line 38
    iget-object p0, p0, Lptv;->i:Loam;

    .line 39
    .line 40
    invoke-static {v0, p0}, Lpvr;->k(Landroid/content/Context;Loam;)Lpvm;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    invoke-static {v0}, Lpjh;->s(Lpvm;)Z

    .line 45
    .line 46
    .line 47
    move-result p0

    .line 48
    if-nez p0, :cond_2

    .line 49
    .line 50
    sget-object v0, Lpvm;->c:Lpvm;

    .line 51
    .line 52
    :cond_2
    return-object v0
.end method

.method public final N()Lqxf;
    .locals 0

    .line 1
    invoke-direct {p0}, Lptv;->ay()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Loki;->E()Lqxf;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final O(JZ)V
    .locals 3

    .line 1
    iget-object p0, p0, Lptv;->x:Lptz;

    .line 2
    .line 3
    iget-wide v0, p0, Lptz;->d:J

    .line 4
    .line 5
    iput-wide v0, p0, Lptz;->g:J

    .line 6
    .line 7
    if-eqz p3, :cond_0

    .line 8
    .line 9
    or-long/2addr p1, v0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    not-long p1, p1

    .line 12
    and-long/2addr p1, v0

    .line 13
    :goto_0
    iput-wide p1, p0, Lptz;->d:J

    .line 14
    .line 15
    cmp-long p1, v0, p1

    .line 16
    .line 17
    if-eqz p1, :cond_1

    .line 18
    .line 19
    iget-object p1, p0, Lptz;->h:Lqhw;

    .line 20
    .line 21
    sget-object p2, Lptw;->b:Lptw;

    .line 22
    .line 23
    iget p3, p0, Lptz;->c:I

    .line 24
    .line 25
    invoke-static {p3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 26
    .line 27
    .line 28
    move-result-object p3

    .line 29
    const/4 v0, 0x2

    .line 30
    new-array v0, v0, [Ljava/lang/Object;

    .line 31
    .line 32
    const/4 v1, 0x0

    .line 33
    aput-object p3, v0, v1

    .line 34
    .line 35
    iget-wide v1, p0, Lptz;->d:J

    .line 36
    .line 37
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    const/4 p3, 0x1

    .line 42
    aput-object p0, v0, p3

    .line 43
    .line 44
    invoke-interface {p1, p2, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    :cond_1
    return-void
.end method

.method public final P(Lojj;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lptv;->ay()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final Q()V
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lptv;->m:Lpjl;

    .line 3
    .line 4
    invoke-virtual {p0}, Lptv;->H()I

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    const/4 v1, 0x2

    .line 9
    const/4 v2, 0x0

    .line 10
    const/4 v3, 0x1

    .line 11
    const/4 v4, 0x3

    .line 12
    if-ne v0, v4, :cond_6

    .line 13
    .line 14
    invoke-direct {p0}, Lptv;->an()I

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-ne v0, v1, :cond_2

    .line 19
    .line 20
    invoke-direct {p0}, Lptv;->av()Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-eqz v0, :cond_0

    .line 25
    .line 26
    invoke-virtual {p0}, Lptv;->M()Lpvm;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    invoke-virtual {p0, v0}, Lptv;->V(Lpvm;)V

    .line 31
    .line 32
    .line 33
    :cond_0
    invoke-direct {p0}, Lptv;->av()Z

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    if-eq v3, v0, :cond_1

    .line 38
    .line 39
    move v1, v3

    .line 40
    :cond_1
    invoke-virtual {p0, v1, v3, v2}, Lptv;->ai(IZZ)Z

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_2
    const/4 v1, 0x4

    .line 45
    if-ne v0, v1, :cond_4

    .line 46
    .line 47
    invoke-direct {p0}, Lptv;->ax()Z

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    if-eq v3, v0, :cond_3

    .line 52
    .line 53
    move v1, v3

    .line 54
    :cond_3
    invoke-virtual {p0, v1, v3, v2}, Lptv;->ai(IZZ)Z

    .line 55
    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_4
    if-ne v0, v4, :cond_5

    .line 59
    .line 60
    move v0, v3

    .line 61
    :cond_5
    invoke-virtual {p0, v0, v3, v2}, Lptv;->ai(IZZ)Z

    .line 62
    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_6
    invoke-virtual {p0}, Lptv;->H()I

    .line 66
    .line 67
    .line 68
    move-result v0

    .line 69
    if-ne v0, v1, :cond_7

    .line 70
    .line 71
    invoke-direct {p0, v3}, Lptv;->as(Z)Z

    .line 72
    .line 73
    .line 74
    goto :goto_0

    .line 75
    :cond_7
    invoke-virtual {p0, v3, v3, v2}, Lptv;->ai(IZZ)Z

    .line 76
    .line 77
    .line 78
    :goto_0
    return-void
.end method

.method final R()V
    .locals 11

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lptv;->g:Z

    .line 3
    .line 4
    iput-boolean v0, p0, Lptv;->N:Z

    .line 5
    .line 6
    invoke-virtual {p0}, Lptv;->af()Z

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    iput-boolean v1, p0, Lptv;->r:Z

    .line 11
    .line 12
    iget-boolean v2, p0, Lptv;->j:Z

    .line 13
    .line 14
    iget-object v3, p0, Lptv;->i:Loam;

    .line 15
    .line 16
    iget-object v4, p0, Lptv;->x:Lptz;

    .line 17
    .line 18
    invoke-virtual {v4}, Lptz;->c()I

    .line 19
    .line 20
    .line 21
    move-result v5

    .line 22
    iput v5, v4, Lptz;->c:I

    .line 23
    .line 24
    invoke-static {v2, v3}, Lpvq;->d(ZLoam;)I

    .line 25
    .line 26
    .line 27
    move-result v2

    .line 28
    iget-object v3, p0, Lptv;->w:Lqzm;

    .line 29
    .line 30
    const/4 v5, 0x1

    .line 31
    invoke-virtual {v3, v2, v5}, Lcgm;->l(II)I

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    iput v2, v4, Lptz;->e:I

    .line 36
    .line 37
    const/4 v2, 0x3

    .line 38
    if-eq v5, v1, :cond_0

    .line 39
    .line 40
    move v1, v0

    .line 41
    goto :goto_0

    .line 42
    :cond_0
    move v1, v2

    .line 43
    :goto_0
    iput v1, v4, Lptz;->f:I

    .line 44
    .line 45
    iget-object v1, v4, Lptz;->b:Lpss;

    .line 46
    .line 47
    if-eqz v1, :cond_1

    .line 48
    .line 49
    invoke-virtual {v4}, Lptz;->a()I

    .line 50
    .line 51
    .line 52
    move-result v3

    .line 53
    invoke-interface {v1, v3}, Lpss;->C(I)V

    .line 54
    .line 55
    .line 56
    :cond_1
    invoke-virtual {v4}, Lptz;->a()I

    .line 57
    .line 58
    .line 59
    iget v1, v4, Lptz;->e:I

    .line 60
    .line 61
    iget-object v1, v4, Lptz;->h:Lqhw;

    .line 62
    .line 63
    sget-object v3, Lptw;->b:Lptw;

    .line 64
    .line 65
    invoke-virtual {v4}, Lptz;->a()I

    .line 66
    .line 67
    .line 68
    move-result v6

    .line 69
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 70
    .line 71
    .line 72
    move-result-object v6

    .line 73
    const/4 v7, 0x2

    .line 74
    new-array v8, v7, [Ljava/lang/Object;

    .line 75
    .line 76
    aput-object v6, v8, v0

    .line 77
    .line 78
    iget-wide v9, v4, Lptz;->d:J

    .line 79
    .line 80
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 81
    .line 82
    .line 83
    move-result-object v4

    .line 84
    aput-object v4, v8, v5

    .line 85
    .line 86
    invoke-interface {v1, v3, v8}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 87
    .line 88
    .line 89
    invoke-virtual {p0}, Lptv;->al()Z

    .line 90
    .line 91
    .line 92
    move-result v1

    .line 93
    if-nez v1, :cond_2

    .line 94
    .line 95
    invoke-direct {p0}, Lptv;->an()I

    .line 96
    .line 97
    .line 98
    move-result v1

    .line 99
    invoke-virtual {p0}, Lptv;->H()I

    .line 100
    .line 101
    .line 102
    move-result v3

    .line 103
    invoke-direct {p0, v1, v3}, Lptv;->ar(II)V

    .line 104
    .line 105
    .line 106
    :cond_2
    new-array v1, v2, [Lomh;

    .line 107
    .line 108
    sget-object v2, Lpvn;->e:Lomh;

    .line 109
    .line 110
    aput-object v2, v1, v0

    .line 111
    .line 112
    sget-object v0, Lpvn;->d:Lomh;

    .line 113
    .line 114
    aput-object v0, v1, v5

    .line 115
    .line 116
    sget-object v0, Lpvn;->c:Lomh;

    .line 117
    .line 118
    aput-object v0, v1, v7

    .line 119
    .line 120
    sget-object v0, Lomk;->a:Lomh;

    .line 121
    .line 122
    sget-object v0, Lomq;->a:Lomq;

    .line 123
    .line 124
    invoke-virtual {v0, p0, v1}, Lomq;->o(Lomj;[Lomh;)V

    .line 125
    .line 126
    .line 127
    invoke-virtual {p0}, Lptv;->Z()V

    .line 128
    .line 129
    .line 130
    iget-object v0, p0, Lptv;->n:Lprd;

    .line 131
    .line 132
    invoke-direct {p0}, Lptv;->ay()Loki;

    .line 133
    .line 134
    .line 135
    move-result-object v1

    .line 136
    invoke-virtual {v1}, Loki;->E()Lqxf;

    .line 137
    .line 138
    .line 139
    move-result-object v1

    .line 140
    iput-object v1, v0, Lprd;->g:Lqxf;

    .line 141
    .line 142
    iget-object v0, p0, Lptv;->e:Lpty;

    .line 143
    .line 144
    invoke-direct {p0}, Lptv;->ay()Loki;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    invoke-virtual {p0}, Loki;->E()Lqxf;

    .line 149
    .line 150
    .line 151
    move-result-object p0

    .line 152
    iput-object p0, v0, Lpty;->a:Lqxf;

    .line 153
    .line 154
    return-void
.end method

.method public final S()V
    .locals 2

    .line 1
    iget-object v0, p0, Lptv;->i:Loam;

    .line 2
    .line 3
    sget-object v1, Loam;->i:Loam;

    .line 4
    .line 5
    if-eq v0, v1, :cond_1

    .line 6
    .line 7
    iget-object v0, p0, Lptv;->f:Lpsr;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-interface {v0}, Lpsr;->r()V

    .line 12
    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    iput-object v0, p0, Lptv;->f:Lpsr;

    .line 16
    .line 17
    :cond_0
    invoke-virtual {p0}, Lptv;->H()I

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    invoke-virtual {p0}, Lptv;->R()V

    .line 22
    .line 23
    .line 24
    invoke-virtual {p0}, Lptv;->H()I

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    if-ne v0, v1, :cond_1

    .line 29
    .line 30
    iget-object p0, p0, Lptv;->f:Lpsr;

    .line 31
    .line 32
    if-eqz p0, :cond_1

    .line 33
    .line 34
    invoke-interface {p0}, Lpsr;->y()V

    .line 35
    .line 36
    .line 37
    :cond_1
    return-void
.end method

.method public final T(Lwyx;)V
    .locals 7

    .line 1
    invoke-virtual {p0}, Lptv;->K()Lpnt;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz p1, :cond_2

    .line 7
    .line 8
    invoke-virtual {p1}, Lwyx;->size()I

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    const/4 v3, 0x1

    .line 13
    if-ne v2, v3, :cond_2

    .line 14
    .line 15
    const/4 v2, 0x0

    .line 16
    invoke-virtual {p1, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    check-cast p1, Lcts;

    .line 21
    .line 22
    invoke-virtual {p1}, Lcts;->b()Lctp;

    .line 23
    .line 24
    .line 25
    iget-object v4, p1, Lcts;->a:Lctq;

    .line 26
    .line 27
    invoke-virtual {p1}, Lcts;->a()Landroid/graphics/Rect;

    .line 28
    .line 29
    .line 30
    sget-object v5, Lctq;->b:Lctq;

    .line 31
    .line 32
    if-ne v4, v5, :cond_2

    .line 33
    .line 34
    invoke-virtual {p1}, Lcts;->a()Landroid/graphics/Rect;

    .line 35
    .line 36
    .line 37
    move-result-object v4

    .line 38
    invoke-virtual {p1}, Lcts;->b()Lctp;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    sget-object v5, Lctp;->b:Lctp;

    .line 43
    .line 44
    if-ne p1, v5, :cond_2

    .line 45
    .line 46
    iget p1, v4, Landroid/graphics/Rect;->bottom:I

    .line 47
    .line 48
    invoke-static {}, Ltsh;->x()Ltsh;

    .line 49
    .line 50
    .line 51
    move-result-object v5

    .line 52
    iget-object v5, v5, Ltsh;->c:Landroid/graphics/Rect;

    .line 53
    .line 54
    iget v5, v5, Landroid/graphics/Rect;->bottom:I

    .line 55
    .line 56
    sub-int/2addr p1, v5

    .line 57
    const/4 v5, 0x2

    .line 58
    new-array v5, v5, [Lqgi;

    .line 59
    .line 60
    sget-object v6, Lqgi;->b:Lqgi;

    .line 61
    .line 62
    aput-object v6, v5, v2

    .line 63
    .line 64
    sget-object v6, Lqgi;->a:Lqgi;

    .line 65
    .line 66
    aput-object v6, v5, v3

    .line 67
    .line 68
    invoke-static {v5}, Lwyx;->p([Ljava/lang/Object;)Lwyx;

    .line 69
    .line 70
    .line 71
    move-result-object v6

    .line 72
    invoke-interface {v0, v6, v3}, Lpnt;->e(Ljava/lang/Iterable;Z)I

    .line 73
    .line 74
    .line 75
    move-result v3

    .line 76
    if-gtz v3, :cond_0

    .line 77
    .line 78
    invoke-interface {v0, v5, v2}, Lpnt;->f([Lqgi;Z)I

    .line 79
    .line 80
    .line 81
    move-result v3

    .line 82
    :cond_0
    int-to-float p1, p1

    .line 83
    const v0, 0x3f666666    # 0.9f

    .line 84
    .line 85
    .line 86
    mul-float/2addr p1, v0

    .line 87
    int-to-float v0, v3

    .line 88
    div-float/2addr p1, v0

    .line 89
    const/high16 v0, 0x3f400000    # 0.75f

    .line 90
    .line 91
    cmpg-float v2, p1, v0

    .line 92
    .line 93
    if-gez v2, :cond_1

    .line 94
    .line 95
    sget-object v2, Lpvd;->a:Lxhg;

    .line 96
    .line 97
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 98
    .line 99
    .line 100
    move-result-object v2

    .line 101
    check-cast v2, Lxhd;

    .line 102
    .line 103
    const/16 v3, 0x30

    .line 104
    .line 105
    const-string v4, "TabletopModeUtils.java"

    .line 106
    .line 107
    const-string v5, "com/google/android/libraries/inputmethod/keyboardmode/TabletopModeUtils"

    .line 108
    .line 109
    const-string v6, "isTabletopModeSupported"

    .line 110
    .line 111
    invoke-interface {v2, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 112
    .line 113
    .line 114
    move-result-object v2

    .line 115
    check-cast v2, Lxhd;

    .line 116
    .line 117
    const-string v3, "Skip tabletop mode as keyboard does not support resizing to %s (min: %s)"

    .line 118
    .line 119
    invoke-interface {v2, v3, p1, v0}, Lxhd;->x(Ljava/lang/String;FF)V

    .line 120
    .line 121
    .line 122
    goto :goto_0

    .line 123
    :cond_1
    move-object v1, v4

    .line 124
    :cond_2
    :goto_0
    if-eqz v1, :cond_3

    .line 125
    .line 126
    invoke-direct {p0, v1}, Lptv;->aq(Landroid/graphics/Rect;)V

    .line 127
    .line 128
    .line 129
    goto :goto_1

    .line 130
    :cond_3
    invoke-virtual {p0}, Lptv;->Y()V

    .line 131
    .line 132
    .line 133
    :goto_1
    return-void
.end method

.method public final U()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lptv;->ay()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Loki;->X()V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final V(Lpvm;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lptv;->i:Loam;

    .line 2
    .line 3
    invoke-static {v0}, Lpvq;->b(Loam;)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object v1, p0, Lptv;->w:Lqzm;

    .line 10
    .line 11
    iget-object v2, p0, Lptv;->c:Landroid/content/Context;

    .line 12
    .line 13
    invoke-static {v2, p1}, Lpvr;->o(Landroid/content/Context;Lpvm;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    invoke-virtual {v1, v0, v2}, Lcgm;->t(ILjava/lang/String;)V

    .line 18
    .line 19
    .line 20
    :cond_0
    iget-object v0, p0, Lptv;->i:Loam;

    .line 21
    .line 22
    invoke-static {v0}, Lpvq;->e(Loam;)I

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    invoke-static {p1}, Lpjh;->s(Lpvm;)Z

    .line 27
    .line 28
    .line 29
    move-result v1

    .line 30
    if-eqz v1, :cond_1

    .line 31
    .line 32
    if-eqz v0, :cond_1

    .line 33
    .line 34
    iget-object v1, p0, Lptv;->w:Lqzm;

    .line 35
    .line 36
    iget-object v2, p0, Lptv;->c:Landroid/content/Context;

    .line 37
    .line 38
    invoke-static {v2, p1}, Lpvr;->o(Landroid/content/Context;Lpvm;)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    invoke-static {p1}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 43
    .line 44
    .line 45
    move-result p1

    .line 46
    invoke-virtual {v1, v0, p1}, Lcgm;->r(II)V

    .line 47
    .line 48
    .line 49
    :cond_1
    invoke-virtual {p0}, Lptv;->Z()V

    .line 50
    .line 51
    .line 52
    return-void
.end method

.method public final W(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lptv;->v:Loki;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Loki;->af(Z)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final X()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lptv;->m:Lpjl;

    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    const/4 v1, 0x0

    .line 6
    const/4 v2, 0x4

    .line 7
    invoke-virtual {p0, v2, v0, v1}, Lptv;->ai(IZZ)Z

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final Y()V
    .locals 8

    .line 1
    iget-object v0, p0, Lptv;->L:Landroid/graphics/Rect;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    sget-object v0, Lptv;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    check-cast v1, Lxhd;

    .line 12
    .line 13
    const/16 v2, 0x247

    .line 14
    .line 15
    const-string v3, "com/google/android/libraries/inputmethod/keyboardmode/KeyboardModeManager"

    .line 16
    .line 17
    const-string v4, "unpinFromTabletopMode"

    .line 18
    .line 19
    const-string v5, "KeyboardModeManager.java"

    .line 20
    .line 21
    invoke-interface {v1, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    check-cast v1, Lxhd;

    .line 26
    .line 27
    iget-object v2, p0, Lptv;->f:Lpsr;

    .line 28
    .line 29
    const-string v6, "Unpin %s from hinge"

    .line 30
    .line 31
    invoke-interface {v1, v6, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    const/4 v1, 0x0

    .line 35
    iput-object v1, p0, Lptv;->L:Landroid/graphics/Rect;

    .line 36
    .line 37
    const-wide/16 v1, 0x2

    .line 38
    .line 39
    const/4 v6, 0x0

    .line 40
    invoke-virtual {p0, v1, v2, v6}, Lptv;->O(JZ)V

    .line 41
    .line 42
    .line 43
    iget-object v1, p0, Lptv;->f:Lpsr;

    .line 44
    .line 45
    if-eqz v1, :cond_0

    .line 46
    .line 47
    instance-of v1, v1, Lpsw;

    .line 48
    .line 49
    if-nez v1, :cond_0

    .line 50
    .line 51
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    check-cast p0, Lxhd;

    .line 56
    .line 57
    const/16 v0, 0x24d

    .line 58
    .line 59
    invoke-interface {p0, v3, v4, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    check-cast p0, Lxhd;

    .line 64
    .line 65
    const-string v0, "Current keyboard mode does not support tabletop mode"

    .line 66
    .line 67
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    goto :goto_1

    .line 71
    :cond_0
    invoke-virtual {p0}, Lptv;->ac()V

    .line 72
    .line 73
    .line 74
    invoke-direct {p0}, Lptv;->ao()I

    .line 75
    .line 76
    .line 77
    move-result v1

    .line 78
    invoke-direct {p0, v1}, Lptv;->am(I)I

    .line 79
    .line 80
    .line 81
    move-result v1

    .line 82
    invoke-virtual {p0}, Lptv;->H()I

    .line 83
    .line 84
    .line 85
    move-result v2

    .line 86
    if-eq v1, v2, :cond_1

    .line 87
    .line 88
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    check-cast v0, Lxhd;

    .line 93
    .line 94
    const/16 v7, 0x254

    .line 95
    .line 96
    invoke-interface {v0, v3, v4, v7, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    check-cast v0, Lxhd;

    .line 101
    .line 102
    const-string v3, "Restore keyboard mode from %s to %s for unpinning from tabletop mode"

    .line 103
    .line 104
    invoke-interface {v0, v3, v2, v1}, Lxhd;->z(Ljava/lang/String;II)V

    .line 105
    .line 106
    .line 107
    invoke-virtual {p0, v1, v6, v6}, Lptv;->ai(IZZ)Z

    .line 108
    .line 109
    .line 110
    goto :goto_0

    .line 111
    :cond_1
    invoke-virtual {p0}, Lptv;->Z()V

    .line 112
    .line 113
    .line 114
    :goto_0
    iget-object v0, p0, Lptv;->d:Lpss;

    .line 115
    .line 116
    invoke-interface {v0, v6}, Lpss;->ao(Z)V

    .line 117
    .line 118
    .line 119
    sget-boolean v0, Lmqs;->a:Z

    .line 120
    .line 121
    if-nez v0, :cond_2

    .line 122
    .line 123
    invoke-virtual {p0}, Lptv;->J()Lmrd;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    const v0, 0x7f140390

    .line 128
    .line 129
    .line 130
    invoke-interface {p0, v0}, Lmrd;->a(I)Lycb;

    .line 131
    .line 132
    .line 133
    :cond_2
    :goto_1
    return-void
.end method

.method public final Z()V
    .locals 13

    .line 1
    invoke-virtual {p0}, Lptv;->H()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    const-class v2, Lmtq;

    .line 10
    .line 11
    invoke-virtual {v1, v2}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    check-cast v1, Lmtq;

    .line 16
    .line 17
    const/4 v3, 0x0

    .line 18
    if-nez v1, :cond_0

    .line 19
    .line 20
    move-object v1, v3

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    invoke-virtual {v1}, Lmtq;->c()Lmsa;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    :goto_0
    const/4 v4, 0x1

    .line 27
    const/4 v5, 0x0

    .line 28
    if-eqz v1, :cond_1

    .line 29
    .line 30
    move v1, v4

    .line 31
    goto :goto_1

    .line 32
    :cond_1
    move v1, v5

    .line 33
    :goto_1
    iget-object v6, p0, Lptv;->c:Landroid/content/Context;

    .line 34
    .line 35
    iget-object v7, p0, Lptv;->B:Lptj;

    .line 36
    .line 37
    invoke-static {v6}, Lpvr;->t(Landroid/content/Context;)Z

    .line 38
    .line 39
    .line 40
    move-result v8

    .line 41
    invoke-static {v6}, Lpvr;->s(Landroid/content/Context;)Z

    .line 42
    .line 43
    .line 44
    move-result v9

    .line 45
    invoke-direct {p0}, Lptv;->av()Z

    .line 46
    .line 47
    .line 48
    move-result v10

    .line 49
    if-eqz v10, :cond_2

    .line 50
    .line 51
    if-nez v1, :cond_2

    .line 52
    .line 53
    if-nez v8, :cond_2

    .line 54
    .line 55
    move v10, v4

    .line 56
    goto :goto_2

    .line 57
    :cond_2
    move v10, v5

    .line 58
    :goto_2
    iget-object v11, p0, Lptv;->i:Loam;

    .line 59
    .line 60
    invoke-static {v6, v11}, Lptv;->L(Landroid/content/Context;Loam;)Lpvm;

    .line 61
    .line 62
    .line 63
    move-result-object v11

    .line 64
    invoke-virtual {p0}, Lptv;->M()Lpvm;

    .line 65
    .line 66
    .line 67
    move-result-object v12

    .line 68
    iput-object v12, v7, Lptj;->f:Lpvm;

    .line 69
    .line 70
    invoke-static {v11}, Lpjh;->s(Lpvm;)Z

    .line 71
    .line 72
    .line 73
    move-result v11

    .line 74
    invoke-static {v10, v9, v11}, Lptj;->b(ZZZ)I

    .line 75
    .line 76
    .line 77
    move-result v10

    .line 78
    iput v10, v7, Lptj;->h:I

    .line 79
    .line 80
    invoke-virtual {v7, v12}, Lptj;->a(Lpvm;)V

    .line 81
    .line 82
    .line 83
    invoke-direct {p0}, Lptv;->au()Z

    .line 84
    .line 85
    .line 86
    move-result v10

    .line 87
    const/4 v11, 0x3

    .line 88
    if-eqz v10, :cond_3

    .line 89
    .line 90
    if-nez v1, :cond_3

    .line 91
    .line 92
    if-nez v8, :cond_3

    .line 93
    .line 94
    iget-object v1, p0, Lptv;->y:Lazo;

    .line 95
    .line 96
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 97
    .line 98
    .line 99
    move-result-object v8

    .line 100
    invoke-virtual {v1, v8}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v1

    .line 104
    if-eqz v1, :cond_3

    .line 105
    .line 106
    move v1, v4

    .line 107
    goto :goto_3

    .line 108
    :cond_3
    move v1, v5

    .line 109
    :goto_3
    if-ne v0, v11, :cond_4

    .line 110
    .line 111
    move v0, v4

    .line 112
    goto :goto_4

    .line 113
    :cond_4
    move v0, v5

    .line 114
    :goto_4
    invoke-static {v1, v9, v0}, Lptj;->b(ZZZ)I

    .line 115
    .line 116
    .line 117
    move-result v0

    .line 118
    iput v0, v7, Lptj;->g:I

    .line 119
    .line 120
    iget-object v1, v7, Lptj;->a:Lmvh;

    .line 121
    .line 122
    invoke-virtual {v7, v1, v0}, Lptj;->c(Lmvh;I)V

    .line 123
    .line 124
    .line 125
    invoke-virtual {v6}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 126
    .line 127
    .line 128
    move-result-object v0

    .line 129
    const-string v1, "android.hardware.type.automotive"

    .line 130
    .line 131
    invoke-virtual {v0, v1}, Landroid/content/pm/PackageManager;->hasSystemFeature(Ljava/lang/String;)Z

    .line 132
    .line 133
    .line 134
    move-result v0

    .line 135
    iget-object v1, p0, Lptv;->f:Lpsr;

    .line 136
    .line 137
    if-eqz v1, :cond_6

    .line 138
    .line 139
    invoke-direct {p0}, Lptv;->au()Z

    .line 140
    .line 141
    .line 142
    move-result v1

    .line 143
    if-eqz v1, :cond_6

    .line 144
    .line 145
    invoke-virtual {p0}, Lptv;->J()Lmrd;

    .line 146
    .line 147
    .line 148
    move-result-object v1

    .line 149
    invoke-interface {v1}, Lmrd;->v()Z

    .line 150
    .line 151
    .line 152
    move-result v1

    .line 153
    if-nez v1, :cond_6

    .line 154
    .line 155
    if-nez v0, :cond_6

    .line 156
    .line 157
    iget-boolean v0, p0, Lptv;->k:Z

    .line 158
    .line 159
    if-nez v0, :cond_6

    .line 160
    .line 161
    invoke-virtual {p0}, Lptv;->ag()Z

    .line 162
    .line 163
    .line 164
    move-result v0

    .line 165
    if-nez v0, :cond_6

    .line 166
    .line 167
    invoke-static {v6}, Lpvr;->t(Landroid/content/Context;)Z

    .line 168
    .line 169
    .line 170
    move-result v0

    .line 171
    if-nez v0, :cond_6

    .line 172
    .line 173
    sget-object v0, Lpvn;->o:Lomh;

    .line 174
    .line 175
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 176
    .line 177
    .line 178
    move-result-object v0

    .line 179
    check-cast v0, Ljava/lang/Boolean;

    .line 180
    .line 181
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 182
    .line 183
    .line 184
    move-result v0

    .line 185
    if-eqz v0, :cond_5

    .line 186
    .line 187
    invoke-virtual {p0}, Lptv;->H()I

    .line 188
    .line 189
    .line 190
    move-result v0

    .line 191
    if-eq v0, v11, :cond_6

    .line 192
    .line 193
    :cond_5
    move v0, v4

    .line 194
    goto :goto_5

    .line 195
    :cond_6
    move v0, v5

    .line 196
    :goto_5
    invoke-static {v0, v9, v5}, Lptj;->b(ZZZ)I

    .line 197
    .line 198
    .line 199
    move-result v0

    .line 200
    iput v0, v7, Lptj;->i:I

    .line 201
    .line 202
    iget-object v1, v7, Lptj;->b:Lmvh;

    .line 203
    .line 204
    invoke-virtual {v7, v1, v0}, Lptj;->c(Lmvh;I)V

    .line 205
    .line 206
    .line 207
    iget-boolean v0, p0, Lptv;->H:Z

    .line 208
    .line 209
    if-eqz v0, :cond_9

    .line 210
    .line 211
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 212
    .line 213
    .line 214
    move-result-object v0

    .line 215
    invoke-virtual {v0, v2}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 216
    .line 217
    .line 218
    move-result-object v0

    .line 219
    check-cast v0, Lmtq;

    .line 220
    .line 221
    if-nez v0, :cond_7

    .line 222
    .line 223
    move-object v0, v3

    .line 224
    goto :goto_6

    .line 225
    :cond_7
    invoke-virtual {v0}, Lmtq;->c()Lmsa;

    .line 226
    .line 227
    .line 228
    move-result-object v0

    .line 229
    :goto_6
    if-nez v0, :cond_9

    .line 230
    .line 231
    invoke-static {v6}, Lpvr;->t(Landroid/content/Context;)Z

    .line 232
    .line 233
    .line 234
    move-result v0

    .line 235
    if-nez v0, :cond_9

    .line 236
    .line 237
    invoke-static {}, Lpvr;->w()Z

    .line 238
    .line 239
    .line 240
    move-result v0

    .line 241
    if-eqz v0, :cond_9

    .line 242
    .line 243
    invoke-virtual {p0}, Lptv;->I()Landroid/content/Context;

    .line 244
    .line 245
    .line 246
    move-result-object v0

    .line 247
    iget-object v1, p0, Lptv;->w:Lqzm;

    .line 248
    .line 249
    invoke-static {v0, v1}, Lptm;->d(Landroid/content/Context;Lqzm;)Z

    .line 250
    .line 251
    .line 252
    move-result v0

    .line 253
    if-nez v0, :cond_9

    .line 254
    .line 255
    invoke-virtual {p0}, Lptv;->I()Landroid/content/Context;

    .line 256
    .line 257
    .line 258
    move-result-object v0

    .line 259
    iget-object v1, p0, Lptv;->o:Landroid/graphics/Rect;

    .line 260
    .line 261
    invoke-virtual {v1}, Landroid/graphics/Rect;->width()I

    .line 262
    .line 263
    .line 264
    move-result v1

    .line 265
    iget-boolean v8, p0, Lptv;->q:Z

    .line 266
    .line 267
    invoke-static {v0, v1, v8}, Lpvr;->q(Landroid/content/Context;IZ)Z

    .line 268
    .line 269
    .line 270
    move-result v0

    .line 271
    if-nez v0, :cond_8

    .line 272
    .line 273
    invoke-virtual {p0}, Lptv;->I()Landroid/content/Context;

    .line 274
    .line 275
    .line 276
    move-result-object v0

    .line 277
    iget v1, p0, Lptv;->K:I

    .line 278
    .line 279
    iget-boolean v8, p0, Lptv;->q:Z

    .line 280
    .line 281
    xor-int/2addr v8, v4

    .line 282
    invoke-static {v0, v1, v8}, Lpvr;->q(Landroid/content/Context;IZ)Z

    .line 283
    .line 284
    .line 285
    move-result v0

    .line 286
    if-eqz v0, :cond_9

    .line 287
    .line 288
    :cond_8
    move v0, v4

    .line 289
    goto :goto_7

    .line 290
    :cond_9
    move v0, v5

    .line 291
    :goto_7
    invoke-direct {p0}, Lptv;->ax()Z

    .line 292
    .line 293
    .line 294
    move-result v1

    .line 295
    if-eqz v1, :cond_b

    .line 296
    .line 297
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 298
    .line 299
    .line 300
    move-result-object v1

    .line 301
    invoke-virtual {v1, v2}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 302
    .line 303
    .line 304
    move-result-object v1

    .line 305
    check-cast v1, Lmtq;

    .line 306
    .line 307
    if-eqz v1, :cond_a

    .line 308
    .line 309
    invoke-virtual {v1}, Lmtq;->c()Lmsa;

    .line 310
    .line 311
    .line 312
    move-result-object v3

    .line 313
    :cond_a
    if-nez v3, :cond_b

    .line 314
    .line 315
    invoke-static {v6}, Lpvr;->t(Landroid/content/Context;)Z

    .line 316
    .line 317
    .line 318
    move-result v1

    .line 319
    if-nez v1, :cond_b

    .line 320
    .line 321
    move v1, v4

    .line 322
    goto :goto_8

    .line 323
    :cond_b
    move v1, v5

    .line 324
    :goto_8
    invoke-static {v6}, Lpvr;->s(Landroid/content/Context;)Z

    .line 325
    .line 326
    .line 327
    move-result v2

    .line 328
    invoke-virtual {p0}, Lptv;->H()I

    .line 329
    .line 330
    .line 331
    move-result p0

    .line 332
    const/4 v3, 0x4

    .line 333
    if-eq p0, v3, :cond_c

    .line 334
    .line 335
    move v4, v5

    .line 336
    :cond_c
    if-nez v0, :cond_d

    .line 337
    .line 338
    const/4 p0, 0x5

    .line 339
    iput p0, v7, Lptj;->j:I

    .line 340
    .line 341
    goto :goto_9

    .line 342
    :cond_d
    invoke-static {v1, v2, v4}, Lptj;->b(ZZZ)I

    .line 343
    .line 344
    .line 345
    move-result p0

    .line 346
    iput p0, v7, Lptj;->j:I

    .line 347
    .line 348
    :goto_9
    iget-object v0, v7, Lptj;->c:Lmvh;

    .line 349
    .line 350
    invoke-virtual {v7, v0, p0}, Lptj;->c(Lmvh;I)V

    .line 351
    .line 352
    .line 353
    return-void
.end method

.method public final aa()V
    .locals 3

    .line 1
    iget-object v0, p0, Lptv;->f:Lpsr;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-boolean v1, p0, Lptv;->k:Z

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0}, Lptv;->ag()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-nez v1, :cond_0

    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    :cond_0
    invoke-interface {v0, v2}, Lpsr;->ac(Z)Z

    .line 18
    .line 19
    .line 20
    :cond_1
    invoke-virtual {p0}, Lptv;->Z()V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method final ab()V
    .locals 3

    .line 1
    iget-boolean v0, p0, Lptv;->I:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_2

    .line 5
    .line 6
    iget-boolean v0, p0, Lptv;->J:Z

    .line 7
    .line 8
    if-nez v0, :cond_2

    .line 9
    .line 10
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    const-class v2, Lmtq;

    .line 15
    .line 16
    invoke-virtual {v0, v2}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    check-cast v0, Lmtq;

    .line 21
    .line 22
    if-nez v0, :cond_0

    .line 23
    .line 24
    move-object v0, v1

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    invoke-virtual {v0}, Lmtq;->c()Lmsa;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    :goto_0
    if-nez v0, :cond_2

    .line 31
    .line 32
    iget-object v0, p0, Lptv;->F:Ltsc;

    .line 33
    .line 34
    if-nez v0, :cond_1

    .line 35
    .line 36
    new-instance v0, Lptu;

    .line 37
    .line 38
    invoke-direct {v0, p0}, Lptu;-><init>(Lptv;)V

    .line 39
    .line 40
    .line 41
    iput-object v0, p0, Lptv;->F:Ltsc;

    .line 42
    .line 43
    const-class p0, Ltsd;

    .line 44
    .line 45
    sget-object v1, Lyav;->a:Lyav;

    .line 46
    .line 47
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 48
    .line 49
    .line 50
    move-result-object v2

    .line 51
    invoke-virtual {v2, v0, p0, v1}, Lqpm;->e(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)V

    .line 52
    .line 53
    .line 54
    goto :goto_1

    .line 55
    :cond_1
    sget-object v0, Lnqi;->b:Lnqi;

    .line 56
    .line 57
    new-instance v1, Lptg;

    .line 58
    .line 59
    const/16 v2, 0x8

    .line 60
    .line 61
    invoke-direct {v1, p0, v2}, Lptg;-><init>(Ljava/lang/Object;I)V

    .line 62
    .line 63
    .line 64
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 65
    .line 66
    .line 67
    goto :goto_1

    .line 68
    :cond_2
    iget-object v0, p0, Lptv;->F:Ltsc;

    .line 69
    .line 70
    if-eqz v0, :cond_3

    .line 71
    .line 72
    invoke-virtual {p0}, Lptv;->Y()V

    .line 73
    .line 74
    .line 75
    iget-object v0, p0, Lptv;->F:Ltsc;

    .line 76
    .line 77
    invoke-virtual {v0}, Ltsc;->e()V

    .line 78
    .line 79
    .line 80
    iput-object v1, p0, Lptv;->F:Ltsc;

    .line 81
    .line 82
    :cond_3
    :goto_1
    return-void
.end method

.method public final ac()V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lptv;->g:Z

    .line 2
    .line 3
    if-nez v0, :cond_2

    .line 4
    .line 5
    iget-object v0, p0, Lptv;->f:Lpsr;

    .line 6
    .line 7
    instance-of v1, v0, Lpsw;

    .line 8
    .line 9
    if-eqz v1, :cond_1

    .line 10
    .line 11
    check-cast v0, Lpsw;

    .line 12
    .line 13
    iget-object v1, p0, Lptv;->L:Landroid/graphics/Rect;

    .line 14
    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    iget p0, p0, Lptv;->p:I

    .line 18
    .line 19
    invoke-interface {v0, v1, p0}, Lpsw;->iN(Landroid/graphics/Rect;I)V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    invoke-interface {v0}, Lpsw;->iE()V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_1
    iget-object v1, p0, Lptv;->L:Landroid/graphics/Rect;

    .line 28
    .line 29
    if-eqz v1, :cond_2

    .line 30
    .line 31
    if-eqz v0, :cond_2

    .line 32
    .line 33
    invoke-direct {p0, v1}, Lptv;->aq(Landroid/graphics/Rect;)V

    .line 34
    .line 35
    .line 36
    :cond_2
    :goto_0
    return-void
.end method

.method public final ad()V
    .locals 1

    .line 1
    iget-object v0, p0, Lptv;->f:Lpsr;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lptv;->d:Lpss;

    .line 6
    .line 7
    invoke-interface {v0}, Lpsr;->af()Lpmq;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-interface {p0, v0}, Lpss;->O(Lpmq;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final ae()V
    .locals 2

    .line 1
    iget-object v0, p0, Lptv;->o:Landroid/graphics/Rect;

    .line 2
    .line 3
    invoke-static {v0}, Ltsh;->z(Landroid/graphics/Rect;)V

    .line 4
    .line 5
    .line 6
    new-instance v0, Landroid/graphics/Rect;

    .line 7
    .line 8
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 9
    .line 10
    .line 11
    invoke-static {}, Ltsh;->x()Ltsh;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    iget-object v1, v1, Ltsh;->b:Landroid/graphics/Rect;

    .line 16
    .line 17
    invoke-virtual {v0, v1}, Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V

    .line 18
    .line 19
    .line 20
    iget v0, v0, Landroid/graphics/Rect;->bottom:I

    .line 21
    .line 22
    iput v0, p0, Lptv;->K:I

    .line 23
    .line 24
    invoke-static {}, Ltsh;->a()I

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    iput v0, p0, Lptv;->p:I

    .line 29
    .line 30
    return-void
.end method

.method public final af()Z
    .locals 3

    .line 1
    sget-object v0, Loaq;->a:Lomh;

    .line 2
    .line 3
    invoke-static {}, Loap;->a()Loam;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sget-object v1, Loaq;->h:Lxaf;

    .line 8
    .line 9
    invoke-virtual {v1, v0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const/4 v1, 0x0

    .line 14
    if-nez v0, :cond_3

    .line 15
    .line 16
    iget-boolean v0, p0, Lptv;->j:Z

    .line 17
    .line 18
    if-nez v0, :cond_3

    .line 19
    .line 20
    sget-object v0, Lpvn;->d:Lomh;

    .line 21
    .line 22
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast v0, Ljava/lang/Boolean;

    .line 27
    .line 28
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    if-eqz v0, :cond_0

    .line 33
    .line 34
    iget-object v0, p0, Lptv;->z:Lpso;

    .line 35
    .line 36
    invoke-interface {v0}, Lpso;->c()Z

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    if-eqz v0, :cond_0

    .line 41
    .line 42
    iget-object p0, p0, Lptv;->w:Lqzm;

    .line 43
    .line 44
    const v0, 0x7f140981

    .line 45
    .line 46
    .line 47
    invoke-virtual {p0, v0, v1}, Lcgm;->x(IZ)Z

    .line 48
    .line 49
    .line 50
    move-result v1

    .line 51
    goto :goto_0

    .line 52
    :cond_0
    sget-object v0, Lpvn;->e:Lomh;

    .line 53
    .line 54
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    check-cast v0, Ljava/lang/Boolean;

    .line 59
    .line 60
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 61
    .line 62
    .line 63
    move-result v0

    .line 64
    if-eqz v0, :cond_1

    .line 65
    .line 66
    invoke-direct {p0}, Lptv;->at()Z

    .line 67
    .line 68
    .line 69
    move-result v0

    .line 70
    if-eqz v0, :cond_1

    .line 71
    .line 72
    iget-object p0, p0, Lptv;->w:Lqzm;

    .line 73
    .line 74
    const v0, 0x7f140983

    .line 75
    .line 76
    .line 77
    invoke-virtual {p0, v0, v1}, Lcgm;->x(IZ)Z

    .line 78
    .line 79
    .line 80
    move-result v1

    .line 81
    goto :goto_0

    .line 82
    :cond_1
    iget-object v0, p0, Lptv;->C:Lrfe;

    .line 83
    .line 84
    iget-object v2, p0, Lptv;->h:Landroid/view/inputmethod/EditorInfo;

    .line 85
    .line 86
    invoke-static {v0, v2}, Lodi;->y(Lrfe;Landroid/view/inputmethod/EditorInfo;)Z

    .line 87
    .line 88
    .line 89
    move-result v0

    .line 90
    if-nez v0, :cond_2

    .line 91
    .line 92
    iget-object v0, p0, Lptv;->h:Landroid/view/inputmethod/EditorInfo;

    .line 93
    .line 94
    if-nez v0, :cond_3

    .line 95
    .line 96
    :cond_2
    sget-object v0, Lpvn;->c:Lomh;

    .line 97
    .line 98
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    check-cast v0, Ljava/lang/Boolean;

    .line 103
    .line 104
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 105
    .line 106
    .line 107
    move-result v0

    .line 108
    if-eqz v0, :cond_3

    .line 109
    .line 110
    invoke-static {}, Lriw;->f()Z

    .line 111
    .line 112
    .line 113
    move-result v0

    .line 114
    if-eqz v0, :cond_3

    .line 115
    .line 116
    iget-object p0, p0, Lptv;->w:Lqzm;

    .line 117
    .line 118
    const v0, 0x7f140982

    .line 119
    .line 120
    .line 121
    invoke-virtual {p0, v0, v1}, Lcgm;->x(IZ)Z

    .line 122
    .line 123
    .line 124
    move-result v1

    .line 125
    :cond_3
    :goto_0
    return v1
.end method

.method public final ag()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lptv;->l:Lxaf;

    .line 2
    .line 3
    invoke-virtual {p0}, Lptv;->H()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-virtual {v0, p0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    return p0
.end method

.method final ah()Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Lptv;->H()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/4 v0, 0x3

    .line 6
    if-ne p0, v0, :cond_0

    .line 7
    .line 8
    const/4 p0, 0x1

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return p0
.end method

.method public final ai(IZZ)Z
    .locals 11

    .line 1
    sget-object v0, Lptv;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lxhd;

    .line 8
    .line 9
    const/16 v2, 0x494

    .line 10
    .line 11
    const-string v3, "com/google/android/libraries/inputmethod/keyboardmode/KeyboardModeManager"

    .line 12
    .line 13
    const-string v4, "setKeyboardMode"

    .line 14
    .line 15
    const-string v5, "KeyboardModeManager.java"

    .line 16
    .line 17
    invoke-interface {v1, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lxhd;

    .line 22
    .line 23
    const-string v2, "setKeyboardMode() newKeyboardMode=%s, updatePreferences=%s"

    .line 24
    .line 25
    invoke-interface {v1, v2, p1, p2}, Lxhd;->C(Ljava/lang/String;IZ)V

    .line 26
    .line 27
    .line 28
    iget-object v1, p0, Lptv;->x:Lptz;

    .line 29
    .line 30
    invoke-virtual {p0}, Lptv;->H()I

    .line 31
    .line 32
    .line 33
    move-result v2

    .line 34
    invoke-virtual {v1}, Lptz;->a()I

    .line 35
    .line 36
    .line 37
    move-result v6

    .line 38
    const/4 v7, 0x0

    .line 39
    if-eqz p3, :cond_0

    .line 40
    .line 41
    iput p1, v1, Lptz;->f:I

    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_0
    iput v7, v1, Lptz;->f:I

    .line 45
    .line 46
    iget p3, v1, Lptz;->c:I

    .line 47
    .line 48
    if-eq p3, p1, :cond_1

    .line 49
    .line 50
    iput p3, v1, Lptz;->e:I

    .line 51
    .line 52
    :cond_1
    iput p1, v1, Lptz;->c:I

    .line 53
    .line 54
    :goto_0
    invoke-virtual {v1}, Lptz;->a()I

    .line 55
    .line 56
    .line 57
    move-result p3

    .line 58
    if-eq p3, v6, :cond_6

    .line 59
    .line 60
    sget-object p3, Lptz;->a:Lxhg;

    .line 61
    .line 62
    invoke-virtual {p3}, Lxgw;->b()Lxhu;

    .line 63
    .line 64
    .line 65
    move-result-object p3

    .line 66
    check-cast p3, Lxhd;

    .line 67
    .line 68
    const/16 v6, 0x53

    .line 69
    .line 70
    const-string v8, "KeyboardModeSwitcher.java"

    .line 71
    .line 72
    const-string v9, "com/google/android/libraries/inputmethod/keyboardmode/KeyboardModeSwitcher"

    .line 73
    .line 74
    const-string v10, "setCurrentKeyboardMode"

    .line 75
    .line 76
    invoke-interface {p3, v9, v10, v6, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 77
    .line 78
    .line 79
    move-result-object p3

    .line 80
    check-cast p3, Lxhd;

    .line 81
    .line 82
    iget v6, v1, Lptz;->f:I

    .line 83
    .line 84
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 85
    .line 86
    .line 87
    move-result-object v6

    .line 88
    iget v8, v1, Lptz;->c:I

    .line 89
    .line 90
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 91
    .line 92
    .line 93
    move-result-object v8

    .line 94
    iget v9, v1, Lptz;->e:I

    .line 95
    .line 96
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 97
    .line 98
    .line 99
    move-result-object v9

    .line 100
    const-string v10, "Keyboard mode set: temporaryKeyboardMode=%s, currentKeyboardMode=%s, previousKeyboardMode=%s"

    .line 101
    .line 102
    invoke-interface {p3, v10, v6, v8, v9}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 103
    .line 104
    .line 105
    iget-object p3, v1, Lptz;->b:Lpss;

    .line 106
    .line 107
    if-eqz p3, :cond_2

    .line 108
    .line 109
    invoke-interface {p3, p1}, Lpss;->C(I)V

    .line 110
    .line 111
    .line 112
    :cond_2
    iget-object p3, v1, Lptz;->h:Lqhw;

    .line 113
    .line 114
    sget-object v6, Lptw;->b:Lptw;

    .line 115
    .line 116
    invoke-virtual {v1}, Lptz;->a()I

    .line 117
    .line 118
    .line 119
    move-result v8

    .line 120
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 121
    .line 122
    .line 123
    move-result-object v8

    .line 124
    const/4 v9, 0x2

    .line 125
    new-array v10, v9, [Ljava/lang/Object;

    .line 126
    .line 127
    aput-object v8, v10, v7

    .line 128
    .line 129
    iget-wide v7, v1, Lptz;->d:J

    .line 130
    .line 131
    invoke-static {v7, v8}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 132
    .line 133
    .line 134
    move-result-object v1

    .line 135
    const/4 v7, 0x1

    .line 136
    aput-object v1, v10, v7

    .line 137
    .line 138
    invoke-interface {p3, v6, v10}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 139
    .line 140
    .line 141
    invoke-virtual {p0}, Lptv;->H()I

    .line 142
    .line 143
    .line 144
    move-result p3

    .line 145
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    check-cast v0, Lxhd;

    .line 150
    .line 151
    const/16 v1, 0x4a2

    .line 152
    .line 153
    invoke-interface {v0, v3, v4, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 154
    .line 155
    .line 156
    move-result-object v0

    .line 157
    check-cast v0, Lxhd;

    .line 158
    .line 159
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 160
    .line 161
    .line 162
    move-result-object v1

    .line 163
    invoke-static {p3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 164
    .line 165
    .line 166
    move-result-object v3

    .line 167
    invoke-static {p2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 168
    .line 169
    .line 170
    move-result-object v4

    .line 171
    const-string v5, "Switch from %d to %d keyboard mode, updatePreferences=%s"

    .line 172
    .line 173
    invoke-interface {v0, v5, v1, v3, v4}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 174
    .line 175
    .line 176
    if-eqz p2, :cond_5

    .line 177
    .line 178
    iget-object p2, p0, Lptv;->w:Lqzm;

    .line 179
    .line 180
    iget-object v0, p0, Lptv;->i:Loam;

    .line 181
    .line 182
    invoke-static {v0}, Lpvq;->a(Loam;)I

    .line 183
    .line 184
    .line 185
    move-result v0

    .line 186
    invoke-virtual {p2, v0, p3}, Lcgm;->r(II)V

    .line 187
    .line 188
    .line 189
    iget-boolean v0, p0, Lptv;->j:Z

    .line 190
    .line 191
    iget-object v1, p0, Lptv;->i:Loam;

    .line 192
    .line 193
    invoke-static {v0, v1}, Lpvq;->d(ZLoam;)I

    .line 194
    .line 195
    .line 196
    move-result v0

    .line 197
    invoke-virtual {p2, v0, v2}, Lcgm;->r(II)V

    .line 198
    .line 199
    .line 200
    if-eq p3, v9, :cond_3

    .line 201
    .line 202
    sget-object p2, Lpvm;->a:Lpvm;

    .line 203
    .line 204
    invoke-virtual {p0, p2}, Lptv;->V(Lpvm;)V

    .line 205
    .line 206
    .line 207
    :cond_3
    const/4 p2, 0x3

    .line 208
    if-ne v2, p2, :cond_5

    .line 209
    .line 210
    if-eq p1, p2, :cond_4

    .line 211
    .line 212
    iget-boolean p1, p0, Lptv;->r:Z

    .line 213
    .line 214
    if-eqz p1, :cond_4

    .line 215
    .line 216
    invoke-direct {p0}, Lptv;->ap()V

    .line 217
    .line 218
    .line 219
    :cond_4
    move v2, p2

    .line 220
    :cond_5
    invoke-direct {p0, v2, p3}, Lptv;->ar(II)V

    .line 221
    .line 222
    .line 223
    goto :goto_1

    .line 224
    :cond_6
    invoke-virtual {p0, p1}, Lptv;->ak(I)Z

    .line 225
    .line 226
    .line 227
    move-result p1

    .line 228
    if-eqz p1, :cond_7

    .line 229
    .line 230
    iget-object p1, p0, Lptv;->f:Lpsr;

    .line 231
    .line 232
    if-eqz p1, :cond_7

    .line 233
    .line 234
    invoke-virtual {p0}, Lptv;->I()Landroid/content/Context;

    .line 235
    .line 236
    .line 237
    move-result-object p2

    .line 238
    iget-object p0, p0, Lptv;->m:Lpjl;

    .line 239
    .line 240
    invoke-interface {p1, p2, p0}, Lpsr;->setKeyboardCustomization(Landroid/content/Context;Lpjl;)V

    .line 241
    .line 242
    .line 243
    :cond_7
    :goto_1
    return v7
.end method

.method public final aj(Lpvm;)Z
    .locals 4

    .line 1
    invoke-virtual {p0, p1}, Lptv;->V(Lpvm;)V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lptv;->y:Lazo;

    .line 5
    .line 6
    const/4 v1, 0x2

    .line 7
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    invoke-virtual {v0, v2}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lpsr;

    .line 16
    .line 17
    const/4 v2, 0x0

    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    const/4 v0, 0x0

    .line 21
    iput-object v0, p0, Lptv;->m:Lpjl;

    .line 22
    .line 23
    invoke-static {p1}, Lpjh;->s(Lpvm;)Z

    .line 24
    .line 25
    .line 26
    move-result p1

    .line 27
    invoke-direct {p0}, Lptv;->av()Z

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v0, :cond_0

    .line 33
    .line 34
    if-eqz p1, :cond_0

    .line 35
    .line 36
    invoke-virtual {p0, v1, v3, v2}, Lptv;->ai(IZZ)Z

    .line 37
    .line 38
    .line 39
    move-result v2

    .line 40
    goto :goto_0

    .line 41
    :cond_0
    invoke-virtual {p0}, Lptv;->H()I

    .line 42
    .line 43
    .line 44
    move-result p1

    .line 45
    if-ne p1, v1, :cond_1

    .line 46
    .line 47
    invoke-virtual {p0, v3, v3, v2}, Lptv;->ai(IZZ)Z

    .line 48
    .line 49
    .line 50
    move-result v2

    .line 51
    :cond_1
    :goto_0
    return v2
.end method

.method public final ak(I)Z
    .locals 2

    .line 1
    const/4 v0, 0x5

    .line 2
    const/4 v1, 0x1

    .line 3
    if-eq p1, v0, :cond_1

    .line 4
    .line 5
    iget-object p0, p0, Lptv;->m:Lpjl;

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    check-cast p0, Lmrj;

    .line 10
    .line 11
    iget-boolean p0, p0, Lmrj;->a:Z

    .line 12
    .line 13
    if-eqz p0, :cond_1

    .line 14
    .line 15
    :cond_0
    const/4 v1, 0x0

    .line 16
    :cond_1
    return v1
.end method

.method public final al()Z
    .locals 8

    .line 1
    iget-object v0, p0, Lptv;->m:Lpjl;

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    const/4 v2, 0x1

    .line 5
    const/4 v3, 0x0

    .line 6
    if-eqz v0, :cond_1

    .line 7
    .line 8
    iget-object v4, p0, Lptv;->L:Landroid/graphics/Rect;

    .line 9
    .line 10
    if-nez v4, :cond_2

    .line 11
    .line 12
    check-cast v0, Lmrj;

    .line 13
    .line 14
    iget-boolean v0, v0, Lmrj;->a:Z

    .line 15
    .line 16
    if-ne v2, v0, :cond_0

    .line 17
    .line 18
    const/4 v1, 0x5

    .line 19
    :cond_0
    invoke-virtual {p0, v1, v3, v2}, Lptv;->ai(IZZ)Z

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    return v2

    .line 24
    :cond_1
    iget-object v0, p0, Lptv;->x:Lptz;

    .line 25
    .line 26
    invoke-virtual {v0}, Lptz;->d()Z

    .line 27
    .line 28
    .line 29
    move-result v4

    .line 30
    if-eqz v4, :cond_2

    .line 31
    .line 32
    iget-boolean v4, p0, Lptv;->r:Z

    .line 33
    .line 34
    if-nez v4, :cond_2

    .line 35
    .line 36
    iget v0, v0, Lptz;->c:I

    .line 37
    .line 38
    invoke-direct {p0, v0}, Lptv;->am(I)I

    .line 39
    .line 40
    .line 41
    move-result v0

    .line 42
    invoke-virtual {p0, v0, v3, v3}, Lptv;->ai(IZZ)Z

    .line 43
    .line 44
    .line 45
    move-result v2

    .line 46
    return v2

    .line 47
    :cond_2
    iget-boolean v0, p0, Lptv;->g:Z

    .line 48
    .line 49
    if-nez v0, :cond_c

    .line 50
    .line 51
    iget-object v0, p0, Lptv;->y:Lazo;

    .line 52
    .line 53
    const/4 v4, 0x2

    .line 54
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 55
    .line 56
    .line 57
    move-result-object v5

    .line 58
    invoke-virtual {v0, v5}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    check-cast v0, Lpsr;

    .line 63
    .line 64
    if-eqz v0, :cond_6

    .line 65
    .line 66
    invoke-virtual {p0}, Lptv;->H()I

    .line 67
    .line 68
    .line 69
    move-result v5

    .line 70
    iget-object v6, p0, Lptv;->c:Landroid/content/Context;

    .line 71
    .line 72
    iget-object v7, p0, Lptv;->i:Loam;

    .line 73
    .line 74
    invoke-static {v6, v7}, Lptv;->L(Landroid/content/Context;Loam;)Lpvm;

    .line 75
    .line 76
    .line 77
    move-result-object v6

    .line 78
    if-ne v5, v4, :cond_5

    .line 79
    .line 80
    invoke-direct {p0}, Lptv;->av()Z

    .line 81
    .line 82
    .line 83
    move-result v4

    .line 84
    if-nez v4, :cond_3

    .line 85
    .line 86
    invoke-direct {p0, v3}, Lptv;->as(Z)Z

    .line 87
    .line 88
    .line 89
    move-result v0

    .line 90
    goto :goto_1

    .line 91
    :cond_3
    invoke-static {v6}, Lpjh;->s(Lpvm;)Z

    .line 92
    .line 93
    .line 94
    move-result v4

    .line 95
    if-nez v4, :cond_4

    .line 96
    .line 97
    invoke-direct {p0, v2}, Lptv;->as(Z)Z

    .line 98
    .line 99
    .line 100
    move-result v0

    .line 101
    goto :goto_1

    .line 102
    :cond_4
    invoke-interface {v0, v6}, Lpsr;->iD(Lpvm;)V

    .line 103
    .line 104
    .line 105
    invoke-virtual {p0, v6}, Lptv;->V(Lpvm;)V

    .line 106
    .line 107
    .line 108
    goto :goto_0

    .line 109
    :cond_5
    invoke-static {v6}, Lpjh;->s(Lpvm;)Z

    .line 110
    .line 111
    .line 112
    move-result v0

    .line 113
    if-eqz v0, :cond_6

    .line 114
    .line 115
    invoke-direct {p0}, Lptv;->av()Z

    .line 116
    .line 117
    .line 118
    move-result v0

    .line 119
    if-eqz v0, :cond_6

    .line 120
    .line 121
    invoke-virtual {p0, v6}, Lptv;->aj(Lpvm;)Z

    .line 122
    .line 123
    .line 124
    move-result v0

    .line 125
    goto :goto_1

    .line 126
    :cond_6
    :goto_0
    move v0, v3

    .line 127
    :goto_1
    invoke-virtual {p0}, Lptv;->af()Z

    .line 128
    .line 129
    .line 130
    move-result v4

    .line 131
    if-eqz v4, :cond_7

    .line 132
    .line 133
    iget-boolean v4, p0, Lptv;->r:Z

    .line 134
    .line 135
    if-eqz v4, :cond_7

    .line 136
    .line 137
    invoke-virtual {p0}, Lptv;->ah()Z

    .line 138
    .line 139
    .line 140
    move-result v4

    .line 141
    if-nez v4, :cond_b

    .line 142
    .line 143
    :cond_7
    invoke-virtual {p0}, Lptv;->af()Z

    .line 144
    .line 145
    .line 146
    move-result v4

    .line 147
    if-eqz v4, :cond_8

    .line 148
    .line 149
    invoke-virtual {p0}, Lptv;->H()I

    .line 150
    .line 151
    .line 152
    move-result v4

    .line 153
    if-eq v4, v1, :cond_8

    .line 154
    .line 155
    iget-object v4, p0, Lptv;->L:Landroid/graphics/Rect;

    .line 156
    .line 157
    if-nez v4, :cond_8

    .line 158
    .line 159
    iput-boolean v2, p0, Lptv;->r:Z

    .line 160
    .line 161
    invoke-virtual {p0, v1, v3, v2}, Lptv;->ai(IZZ)Z

    .line 162
    .line 163
    .line 164
    move-result v2

    .line 165
    goto :goto_2

    .line 166
    :cond_8
    iget-boolean v1, p0, Lptv;->r:Z

    .line 167
    .line 168
    if-eqz v1, :cond_9

    .line 169
    .line 170
    invoke-virtual {p0}, Lptv;->af()Z

    .line 171
    .line 172
    .line 173
    move-result v1

    .line 174
    if-nez v1, :cond_9

    .line 175
    .line 176
    invoke-virtual {p0}, Lptv;->ah()Z

    .line 177
    .line 178
    .line 179
    move-result v1

    .line 180
    if-eqz v1, :cond_9

    .line 181
    .line 182
    invoke-direct {p0}, Lptv;->ap()V

    .line 183
    .line 184
    .line 185
    invoke-direct {p0}, Lptv;->an()I

    .line 186
    .line 187
    .line 188
    move-result v0

    .line 189
    invoke-direct {p0, v0}, Lptv;->am(I)I

    .line 190
    .line 191
    .line 192
    move-result v0

    .line 193
    invoke-virtual {p0, v0, v3, v3}, Lptv;->ai(IZZ)Z

    .line 194
    .line 195
    .line 196
    move-result v2

    .line 197
    goto :goto_2

    .line 198
    :cond_9
    invoke-direct {p0}, Lptv;->ax()Z

    .line 199
    .line 200
    .line 201
    move-result v1

    .line 202
    const/4 v4, 0x4

    .line 203
    if-eqz v1, :cond_a

    .line 204
    .line 205
    invoke-direct {p0}, Lptv;->ao()I

    .line 206
    .line 207
    .line 208
    move-result v1

    .line 209
    if-ne v1, v4, :cond_b

    .line 210
    .line 211
    invoke-virtual {p0, v4, v3, v3}, Lptv;->ai(IZZ)Z

    .line 212
    .line 213
    .line 214
    move-result p0

    .line 215
    if-nez p0, :cond_e

    .line 216
    .line 217
    if-eqz v0, :cond_d

    .line 218
    .line 219
    goto :goto_2

    .line 220
    :cond_a
    invoke-virtual {p0}, Lptv;->H()I

    .line 221
    .line 222
    .line 223
    move-result v1

    .line 224
    if-ne v1, v4, :cond_b

    .line 225
    .line 226
    invoke-virtual {p0, v2, v3, v3}, Lptv;->ai(IZZ)Z

    .line 227
    .line 228
    .line 229
    move-result v2

    .line 230
    goto :goto_2

    .line 231
    :cond_b
    move v2, v0

    .line 232
    goto :goto_2

    .line 233
    :cond_c
    iput-boolean v2, p0, Lptv;->N:Z

    .line 234
    .line 235
    :cond_d
    move v2, v3

    .line 236
    :cond_e
    :goto_2
    return v2
.end method

.method public final b(Lnzf;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lptv;->v:Loki;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Loki;->b(Lnzf;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final synthetic c(Lnzf;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final d(Lnzf;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lptv;->v:Loki;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Loki;->d(Lnzf;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public dump(Landroid/util/Printer;Z)V
    .locals 7

    .line 1
    iget-object v0, p0, Lptv;->L:Landroid/graphics/Rect;

    .line 2
    .line 3
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const-string v1, "pinnedToHinge="

    .line 12
    .line 13
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0}, Lptv;->ag()Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    new-instance v1, Ljava/lang/StringBuilder;

    .line 25
    .line 26
    const-string v2, "currentExtensionDisableResizing="

    .line 27
    .line 28
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 32
    .line 33
    .line 34
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    iget-boolean v0, p0, Lptv;->k:Z

    .line 42
    .line 43
    new-instance v1, Ljava/lang/StringBuilder;

    .line 44
    .line 45
    const-string v2, "currentKeyboardDisableResizing="

    .line 46
    .line 47
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 51
    .line 52
    .line 53
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    iget-object v0, p0, Lptv;->m:Lpjl;

    .line 61
    .line 62
    if-eqz v0, :cond_0

    .line 63
    .line 64
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    invoke-virtual {v0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    goto :goto_0

    .line 73
    :cond_0
    const/4 v0, 0x0

    .line 74
    :goto_0
    const-string v1, "accessoryKeyboardCustomization="

    .line 75
    .line 76
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 85
    .line 86
    .line 87
    iget-object v0, p0, Lptv;->f:Lpsr;

    .line 88
    .line 89
    const-string v1, "null"

    .line 90
    .line 91
    if-eqz v0, :cond_1

    .line 92
    .line 93
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    invoke-virtual {v0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    goto :goto_1

    .line 102
    :cond_1
    move-object v0, v1

    .line 103
    :goto_1
    const-string v2, "currentKeyboardModeController="

    .line 104
    .line 105
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 106
    .line 107
    .line 108
    move-result-object v0

    .line 109
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object v0

    .line 113
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 114
    .line 115
    .line 116
    iget-object v0, p0, Lptv;->y:Lazo;

    .line 117
    .line 118
    invoke-virtual {v0}, Lazo;->keySet()Ljava/util/Set;

    .line 119
    .line 120
    .line 121
    move-result-object v2

    .line 122
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 123
    .line 124
    .line 125
    move-result-object v2

    .line 126
    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 127
    .line 128
    .line 129
    move-result v3

    .line 130
    if-eqz v3, :cond_4

    .line 131
    .line 132
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object v3

    .line 136
    check-cast v3, Ljava/lang/Integer;

    .line 137
    .line 138
    const-string v4, "keyboardMode = "

    .line 139
    .line 140
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 141
    .line 142
    .line 143
    move-result-object v5

    .line 144
    invoke-virtual {v4, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 145
    .line 146
    .line 147
    move-result-object v4

    .line 148
    invoke-interface {p1, v4}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 149
    .line 150
    .line 151
    invoke-virtual {p0}, Lptv;->H()I

    .line 152
    .line 153
    .line 154
    move-result v4

    .line 155
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 156
    .line 157
    .line 158
    move-result-object v4

    .line 159
    invoke-virtual {v3, v4}, Ljava/lang/Integer;->equals(Ljava/lang/Object;)Z

    .line 160
    .line 161
    .line 162
    move-result v4

    .line 163
    if-eqz v4, :cond_2

    .line 164
    .line 165
    const-string v4, "Active controller:"

    .line 166
    .line 167
    invoke-interface {p1, v4}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 168
    .line 169
    .line 170
    :cond_2
    invoke-virtual {v0, v3}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 171
    .line 172
    .line 173
    move-result-object v3

    .line 174
    check-cast v3, Lpsr;

    .line 175
    .line 176
    if-eqz v3, :cond_3

    .line 177
    .line 178
    invoke-interface {v3, p1, p2}, Lpsr;->dump(Landroid/util/Printer;Z)V

    .line 179
    .line 180
    .line 181
    goto :goto_3

    .line 182
    :cond_3
    invoke-interface {p1, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 183
    .line 184
    .line 185
    :goto_3
    goto :goto_2

    .line 186
    :cond_4
    iget-object v0, p0, Lptv;->x:Lptz;

    .line 187
    .line 188
    invoke-virtual {v0, p1, p2}, Lptz;->dump(Landroid/util/Printer;Z)V

    .line 189
    .line 190
    .line 191
    invoke-virtual {p0}, Lptv;->I()Landroid/content/Context;

    .line 192
    .line 193
    .line 194
    move-result-object p0

    .line 195
    sget-object p2, Lpnw;->a:Lxhg;

    .line 196
    .line 197
    const-string p2, "KeyboardPaddings: (system paddings)"

    .line 198
    .line 199
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 200
    .line 201
    .line 202
    :try_start_0
    invoke-static {p0}, Lpnw;->d(Landroid/content/Context;)I

    .line 203
    .line 204
    .line 205
    move-result p2

    .line 206
    new-instance v0, Ljava/lang/StringBuilder;

    .line 207
    .line 208
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 209
    .line 210
    .line 211
    const-string v1, "  left="

    .line 212
    .line 213
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 214
    .line 215
    .line 216
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 217
    .line 218
    .line 219
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 220
    .line 221
    .line 222
    move-result-object p2

    .line 223
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 224
    .line 225
    .line 226
    invoke-static {p0}, Lpnw;->f(Landroid/content/Context;)I

    .line 227
    .line 228
    .line 229
    move-result p2

    .line 230
    new-instance v0, Ljava/lang/StringBuilder;

    .line 231
    .line 232
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 233
    .line 234
    .line 235
    const-string v1, "  right="

    .line 236
    .line 237
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 238
    .line 239
    .line 240
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 241
    .line 242
    .line 243
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 244
    .line 245
    .line 246
    move-result-object p2

    .line 247
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 248
    .line 249
    .line 250
    invoke-static {p0}, Lpnw;->m(Landroid/content/Context;)I

    .line 251
    .line 252
    .line 253
    move-result p2

    .line 254
    new-instance v0, Ljava/lang/StringBuilder;

    .line 255
    .line 256
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 257
    .line 258
    .line 259
    const-string v1, "  bottom="

    .line 260
    .line 261
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 262
    .line 263
    .line 264
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 265
    .line 266
    .line 267
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 268
    .line 269
    .line 270
    move-result-object p2

    .line 271
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 272
    .line 273
    .line 274
    invoke-static {}, Lpnw;->i()Lomh;

    .line 275
    .line 276
    .line 277
    move-result-object p2

    .line 278
    const/4 v0, 0x0

    .line 279
    invoke-static {p2, p0, v0}, Lpnw;->b(Lomh;Landroid/content/Context;I)I

    .line 280
    .line 281
    .line 282
    move-result p2

    .line 283
    new-instance v1, Ljava/lang/StringBuilder;

    .line 284
    .line 285
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 286
    .line 287
    .line 288
    const-string v2, "  leftConfig="

    .line 289
    .line 290
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 291
    .line 292
    .line 293
    invoke-virtual {v1, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 294
    .line 295
    .line 296
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 297
    .line 298
    .line 299
    move-result-object p2

    .line 300
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 301
    .line 302
    .line 303
    invoke-static {}, Lpnw;->j()Lomh;

    .line 304
    .line 305
    .line 306
    move-result-object p2

    .line 307
    invoke-static {p2, p0, v0}, Lpnw;->b(Lomh;Landroid/content/Context;I)I

    .line 308
    .line 309
    .line 310
    move-result p2

    .line 311
    new-instance v0, Ljava/lang/StringBuilder;

    .line 312
    .line 313
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 314
    .line 315
    .line 316
    const-string v1, "  rightConfig="

    .line 317
    .line 318
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 319
    .line 320
    .line 321
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 322
    .line 323
    .line 324
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 325
    .line 326
    .line 327
    move-result-object p2

    .line 328
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 329
    .line 330
    .line 331
    invoke-static {}, Lpnw;->h()Lomh;

    .line 332
    .line 333
    .line 334
    move-result-object p2

    .line 335
    const/4 v0, -0x1

    .line 336
    invoke-static {p2, p0, v0}, Lpnw;->b(Lomh;Landroid/content/Context;I)I

    .line 337
    .line 338
    .line 339
    move-result p2

    .line 340
    new-instance v0, Ljava/lang/StringBuilder;

    .line 341
    .line 342
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 343
    .line 344
    .line 345
    const-string v1, "  bottomConfig="

    .line 346
    .line 347
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 348
    .line 349
    .line 350
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 351
    .line 352
    .line 353
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 354
    .line 355
    .line 356
    move-result-object p2

    .line 357
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 358
    .line 359
    .line 360
    invoke-static {p0}, Lpnw;->c(Landroid/content/Context;)I

    .line 361
    .line 362
    .line 363
    move-result p2

    .line 364
    new-instance v0, Ljava/lang/StringBuilder;

    .line 365
    .line 366
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 367
    .line 368
    .line 369
    const-string v1, "  leftCutout="

    .line 370
    .line 371
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 372
    .line 373
    .line 374
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 375
    .line 376
    .line 377
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 378
    .line 379
    .line 380
    move-result-object p2

    .line 381
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 382
    .line 383
    .line 384
    invoke-static {p0}, Lpnw;->e(Landroid/content/Context;)I

    .line 385
    .line 386
    .line 387
    move-result p2

    .line 388
    new-instance v0, Ljava/lang/StringBuilder;

    .line 389
    .line 390
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 391
    .line 392
    .line 393
    const-string v1, "  rightCutout="

    .line 394
    .line 395
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 396
    .line 397
    .line 398
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 399
    .line 400
    .line 401
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 402
    .line 403
    .line 404
    move-result-object p2

    .line 405
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 406
    .line 407
    .line 408
    invoke-static {p0}, Lpnw;->a(Landroid/content/Context;)I

    .line 409
    .line 410
    .line 411
    move-result p2

    .line 412
    new-instance v0, Ljava/lang/StringBuilder;

    .line 413
    .line 414
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 415
    .line 416
    .line 417
    const-string v1, "  bottomCutout="

    .line 418
    .line 419
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 420
    .line 421
    .line 422
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 423
    .line 424
    .line 425
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 426
    .line 427
    .line 428
    move-result-object p2

    .line 429
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 430
    .line 431
    .line 432
    invoke-static {}, Lpnw;->k()Z

    .line 433
    .line 434
    .line 435
    move-result p2

    .line 436
    new-instance v0, Ljava/lang/StringBuilder;

    .line 437
    .line 438
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 439
    .line 440
    .line 441
    const-string v1, "  shouldApplyCutoutPadding="

    .line 442
    .line 443
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 444
    .line 445
    .line 446
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 447
    .line 448
    .line 449
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 450
    .line 451
    .line 452
    move-result-object p2

    .line 453
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 454
    .line 455
    .line 456
    invoke-static {p0}, Lpnw;->l(Landroid/content/Context;)Z

    .line 457
    .line 458
    .line 459
    move-result p2

    .line 460
    new-instance v0, Ljava/lang/StringBuilder;

    .line 461
    .line 462
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 463
    .line 464
    .line 465
    const-string v1, "  shouldUseSymmetricCutoutPadding="

    .line 466
    .line 467
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 468
    .line 469
    .line 470
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 471
    .line 472
    .line 473
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 474
    .line 475
    .line 476
    move-result-object p2

    .line 477
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 478
    .line 479
    .line 480
    sget p2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 481
    .line 482
    const/16 v0, 0x1d

    .line 483
    .line 484
    if-lt p2, v0, :cond_5

    .line 485
    .line 486
    invoke-static {p0}, Lpnw;->g(Landroid/content/Context;)Landroid/view/DisplayCutout;

    .line 487
    .line 488
    .line 489
    move-result-object p0

    .line 490
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 491
    .line 492
    .line 493
    move-result-object p0

    .line 494
    new-instance p2, Ljava/lang/StringBuilder;

    .line 495
    .line 496
    invoke-direct {p2}, Ljava/lang/StringBuilder;-><init>()V

    .line 497
    .line 498
    .line 499
    const-string v0, "  displayCutout="

    .line 500
    .line 501
    invoke-virtual {p2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 502
    .line 503
    .line 504
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 505
    .line 506
    .line 507
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 508
    .line 509
    .line 510
    move-result-object p0

    .line 511
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 512
    .line 513
    .line 514
    goto :goto_4

    .line 515
    :catch_0
    move-exception v0

    .line 516
    move-object p0, v0

    .line 517
    move-object v6, p0

    .line 518
    invoke-virtual {v6}, Ljava/lang/RuntimeException;->getMessage()Ljava/lang/String;

    .line 519
    .line 520
    .line 521
    move-result-object p0

    .line 522
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 523
    .line 524
    .line 525
    move-result-object p0

    .line 526
    const-string p2, "  Failed to dump: "

    .line 527
    .line 528
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 529
    .line 530
    .line 531
    move-result-object p0

    .line 532
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 533
    .line 534
    .line 535
    sget-object p0, Lpnw;->a:Lxhg;

    .line 536
    .line 537
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 538
    .line 539
    .line 540
    move-result-object v0

    .line 541
    const/16 v4, 0x144

    .line 542
    .line 543
    const-string v5, "KeyboardPaddings.java"

    .line 544
    .line 545
    const-string v1, "Failed to dump KeyboardPaddings"

    .line 546
    .line 547
    const-string v2, "com/google/android/libraries/inputmethod/keyboard/KeyboardPaddings"

    .line 548
    .line 549
    const-string v3, "dump"

    .line 550
    .line 551
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 552
    .line 553
    .line 554
    :cond_5
    :goto_4
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 555
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final e()I
    .locals 5

    .line 1
    invoke-virtual {p0}, Lptv;->I()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iget-object v1, p0, Lptv;->o:Landroid/graphics/Rect;

    .line 10
    .line 11
    invoke-virtual {v1}, Landroid/graphics/Rect;->width()I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    invoke-virtual {p0}, Lptv;->H()I

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    const/4 v3, 0x5

    .line 20
    if-eq v2, v3, :cond_1

    .line 21
    .line 22
    iget-object v3, p0, Lptv;->c:Landroid/content/Context;

    .line 23
    .line 24
    iget-object p0, p0, Lptv;->i:Loam;

    .line 25
    .line 26
    invoke-static {}, Lriw;->f()Z

    .line 27
    .line 28
    .line 29
    move-result v4

    .line 30
    invoke-static {v3, v0, v2, p0, v4}, Lptm;->a(Landroid/content/Context;Lqzm;ILoam;Z)Lpvh;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    const/4 v0, 0x4

    .line 35
    if-ne v2, v0, :cond_0

    .line 36
    .line 37
    iget v0, p0, Lpvh;->b:I

    .line 38
    .line 39
    and-int/lit8 v0, v0, 0x20

    .line 40
    .line 41
    if-eqz v0, :cond_1

    .line 42
    .line 43
    int-to-float v0, v1

    .line 44
    iget p0, p0, Lpvh;->h:F

    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_0
    if-eq v2, v0, :cond_1

    .line 48
    .line 49
    iget v0, p0, Lpvh;->b:I

    .line 50
    .line 51
    and-int/lit8 v0, v0, 0x1

    .line 52
    .line 53
    if-eqz v0, :cond_1

    .line 54
    .line 55
    int-to-float v0, v1

    .line 56
    iget p0, p0, Lpvh;->c:F

    .line 57
    .line 58
    :goto_0
    mul-float/2addr p0, v0

    .line 59
    float-to-int p0, p0

    .line 60
    goto :goto_1

    .line 61
    :cond_1
    const/4 p0, -0x1

    .line 62
    :goto_1
    return p0
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 0

    .line 1
    new-instance p1, Lpto;

    .line 2
    .line 3
    const/4 p4, 0x0

    .line 4
    invoke-direct {p1, p0, p3, p2, p4}, Lpto;-><init>(Lptv;ZLandroid/view/inputmethod/EditorInfo;I)V

    .line 5
    .line 6
    .line 7
    iget-object p2, p0, Lptv;->d:Lpss;

    .line 8
    .line 9
    if-nez p2, :cond_0

    .line 10
    .line 11
    iput-object p1, p0, Lptv;->M:Ljava/lang/Runnable;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 15
    .line 16
    .line 17
    :goto_0
    const/4 p0, 0x1

    .line 18
    return p0
.end method

.method public final gI(Ljava/util/Set;)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lptv;->af()Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    iget-boolean v0, p0, Lptv;->r:Z

    .line 6
    .line 7
    if-eq p1, v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lptv;->al()Z

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final synthetic ga()V
    .locals 0

    .line 1
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 0

    .line 1
    const-string p1, "KeyboardModeManager.onCreate"

    .line 2
    .line 3
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p1, "Must be created on UI thread"

    .line 7
    .line 8
    :try_start_0
    invoke-static {p1}, Lpjh;->aC(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sget-object p1, Lobw;->b:Lobw;

    .line 12
    .line 13
    invoke-virtual {p1, p0}, Lobw;->a(Lobz;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 14
    .line 15
    .line 16
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 17
    .line 18
    .line 19
    return-void

    .line 20
    :catchall_0
    move-exception p0

    .line 21
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 22
    .line 23
    .line 24
    throw p0
.end method

.method public final gc()V
    .locals 6

    .line 1
    const-string v0, "KeyboardModeManager.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "Must be created on UI thread"

    .line 7
    .line 8
    :try_start_0
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput-object v0, p0, Lptv;->V:Lpmq;

    .line 13
    .line 14
    invoke-virtual {p0}, Lptv;->J()Lmrd;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    iget-object v2, p0, Lptv;->U:Landroid/view/accessibility/AccessibilityManager$TouchExplorationStateChangeListener;

    .line 19
    .line 20
    invoke-interface {v1, v2}, Lmrd;->q(Landroid/view/accessibility/AccessibilityManager$TouchExplorationStateChangeListener;)V

    .line 21
    .line 22
    .line 23
    iget-object v1, p0, Lptv;->v:Loki;

    .line 24
    .line 25
    if-eqz v1, :cond_0

    .line 26
    .line 27
    iget-object v2, p0, Lptv;->t:Lojl;

    .line 28
    .line 29
    invoke-virtual {v1, v2}, Loki;->ak(Lojl;)V

    .line 30
    .line 31
    .line 32
    iget-object v1, p0, Lptv;->v:Loki;

    .line 33
    .line 34
    invoke-virtual {v1}, Loki;->A()Lpvz;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    iget-object v2, p0, Lptv;->T:Lpvx;

    .line 39
    .line 40
    invoke-interface {v1, v2}, Lpvz;->q(Lpvx;)V

    .line 41
    .line 42
    .line 43
    :cond_0
    iget-object v1, p0, Lptv;->w:Lqzm;

    .line 44
    .line 45
    iget-object v2, p0, Lptv;->O:Lqzl;

    .line 46
    .line 47
    const v3, 0x7f140989

    .line 48
    .line 49
    .line 50
    const v4, 0x7f140a9e

    .line 51
    .line 52
    .line 53
    const v5, 0x7f140a3d

    .line 54
    .line 55
    .line 56
    filled-new-array {v5, v3, v4}, [I

    .line 57
    .line 58
    .line 59
    move-result-object v3

    .line 60
    invoke-virtual {v1, v2, v3}, Lqzm;->aj(Lqzl;[I)V

    .line 61
    .line 62
    .line 63
    iget-object v1, p0, Lptv;->S:Lojx;

    .line 64
    .line 65
    invoke-virtual {v1}, Lojx;->e()V

    .line 66
    .line 67
    .line 68
    invoke-static {p0}, Lomk;->l(Lomj;)V

    .line 69
    .line 70
    .line 71
    iget-object v1, p0, Lptv;->P:Lqpd;

    .line 72
    .line 73
    if-eqz v1, :cond_1

    .line 74
    .line 75
    invoke-virtual {v1}, Lqpd;->g()V

    .line 76
    .line 77
    .line 78
    :cond_1
    iget-object v1, p0, Lptv;->D:Ltsg;

    .line 79
    .line 80
    invoke-virtual {v1}, Ltsg;->f()V

    .line 81
    .line 82
    .line 83
    iget-object v1, p0, Lptv;->E:Loao;

    .line 84
    .line 85
    invoke-virtual {v1}, Loao;->f()V

    .line 86
    .line 87
    .line 88
    iget-object v1, p0, Lptv;->y:Lazo;

    .line 89
    .line 90
    invoke-virtual {v1}, Lazo;->values()Ljava/util/Collection;

    .line 91
    .line 92
    .line 93
    move-result-object v1

    .line 94
    invoke-interface {v1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 95
    .line 96
    .line 97
    move-result-object v1

    .line 98
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 99
    .line 100
    .line 101
    move-result v2

    .line 102
    if-eqz v2, :cond_2

    .line 103
    .line 104
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object v2

    .line 108
    check-cast v2, Lpsr;

    .line 109
    .line 110
    invoke-interface {v2}, Lpsr;->u()V

    .line 111
    .line 112
    .line 113
    goto :goto_0

    .line 114
    :cond_2
    iget-object v1, p0, Lptv;->z:Lpso;

    .line 115
    .line 116
    invoke-interface {v1}, Lpso;->b()V

    .line 117
    .line 118
    .line 119
    iget-object v1, p0, Lptv;->B:Lptj;

    .line 120
    .line 121
    iget-object v1, v1, Lptj;->d:Lqpd;

    .line 122
    .line 123
    invoke-virtual {v1}, Lqpd;->g()V

    .line 124
    .line 125
    .line 126
    sget-object v1, Lrgs;->b:Lrgs;

    .line 127
    .line 128
    const v2, 0x7f1404cf

    .line 129
    .line 130
    .line 131
    invoke-static {v2, v1}, Lrgx;->c(ILrgs;)V

    .line 132
    .line 133
    .line 134
    const v2, 0x7f1404ce

    .line 135
    .line 136
    .line 137
    invoke-static {v2, v1}, Lrgx;->c(ILrgs;)V

    .line 138
    .line 139
    .line 140
    iget-object v1, p0, Lptv;->F:Ltsc;

    .line 141
    .line 142
    if-eqz v1, :cond_3

    .line 143
    .line 144
    invoke-virtual {v1}, Ltsc;->e()V

    .line 145
    .line 146
    .line 147
    iput-object v0, p0, Lptv;->F:Ltsc;

    .line 148
    .line 149
    :cond_3
    const-string v0, "KeyboardModeNotification.clear->NotificationCenter.clearNotification"

    .line 150
    .line 151
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 152
    .line 153
    .line 154
    move-result-object v1

    .line 155
    const-class v2, Lpvp;

    .line 156
    .line 157
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 158
    .line 159
    .line 160
    :try_start_1
    invoke-virtual {v1, v2}, Lqpm;->h(Ljava/lang/Class;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 161
    .line 162
    .line 163
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 164
    .line 165
    .line 166
    iget-object v0, p0, Lptv;->Q:Lmtp;

    .line 167
    .line 168
    invoke-virtual {v0}, Lmtp;->g()V

    .line 169
    .line 170
    .line 171
    iget-object v0, p0, Lptv;->R:Lmtr;

    .line 172
    .line 173
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 174
    .line 175
    .line 176
    move-result-object v1

    .line 177
    const-class v2, Lmts;

    .line 178
    .line 179
    invoke-virtual {v1, v0, v2}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 180
    .line 181
    .line 182
    invoke-static {}, Lpvt;->a()V

    .line 183
    .line 184
    .line 185
    sget-object v0, Lobw;->b:Lobw;

    .line 186
    .line 187
    invoke-virtual {v0, p0}, Lobw;->c(Lobz;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 188
    .line 189
    .line 190
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 191
    .line 192
    .line 193
    return-void

    .line 194
    :catchall_0
    move-exception p0

    .line 195
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 196
    .line 197
    .line 198
    throw p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 199
    :catchall_1
    move-exception p0

    .line 200
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 201
    .line 202
    .line 203
    throw p0
.end method

.method public final gd(JJ)V
    .locals 0

    .line 1
    iget-object p0, p0, Lptv;->y:Lazo;

    .line 2
    .line 3
    invoke-virtual {p0}, Lazo;->entrySet()Ljava/util/Set;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    if-eqz p1, :cond_0

    .line 16
    .line 17
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    check-cast p1, Ljava/util/Map$Entry;

    .line 22
    .line 23
    invoke-interface {p1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    check-cast p1, Lpsr;

    .line 28
    .line 29
    invoke-interface {p1, p3, p4}, Lpsr;->ah(J)V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    return-void
.end method

.method public final synthetic ge()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final gk(Lpho;Landroid/view/inputmethod/EditorInfo;)J
    .locals 0

    .line 1
    const/4 p2, 0x0

    .line 2
    if-eqz p1, :cond_0

    .line 3
    .line 4
    invoke-interface {p1}, Lpho;->A()Z

    .line 5
    .line 6
    .line 7
    move-result p1

    .line 8
    if-eqz p1, :cond_0

    .line 9
    .line 10
    const/4 p2, 0x1

    .line 11
    :cond_0
    invoke-direct {p0, p2}, Lptv;->aw(Z)Z

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    if-eqz p1, :cond_2

    .line 16
    .line 17
    invoke-virtual {p0}, Lptv;->H()I

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    const/4 p2, 0x2

    .line 22
    if-eq p1, p2, :cond_2

    .line 23
    .line 24
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    const-class p2, Lmtq;

    .line 29
    .line 30
    invoke-virtual {p1, p2}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    check-cast p1, Lmtq;

    .line 35
    .line 36
    if-nez p1, :cond_1

    .line 37
    .line 38
    const/4 p1, 0x0

    .line 39
    goto :goto_0

    .line 40
    :cond_1
    invoke-virtual {p1}, Lmtq;->c()Lmsa;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    :goto_0
    if-nez p1, :cond_2

    .line 45
    .line 46
    iget-object p0, p0, Lptv;->c:Landroid/content/Context;

    .line 47
    .line 48
    invoke-static {p0}, Lpvr;->r(Landroid/content/Context;)Z

    .line 49
    .line 50
    .line 51
    move-result p0

    .line 52
    if-nez p0, :cond_2

    .line 53
    .line 54
    const-wide p0, 0x800000000L

    .line 55
    .line 56
    .line 57
    .line 58
    .line 59
    goto :goto_1

    .line 60
    :cond_2
    const-wide/16 p0, 0x0

    .line 61
    .line 62
    :goto_1
    return-wide p0
.end method

.method public final synthetic gy(Lqge;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic hD(Lpho;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final hE()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final synthetic hF()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final hG(Loki;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lptv;->v:Loki;

    .line 2
    .line 3
    return-void
.end method

.method public final synthetic hH()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic hn(Lnzf;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final hp()V
    .locals 3

    .line 1
    iget-object v0, p0, Lptv;->M:Ljava/lang/Runnable;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iput-object v1, p0, Lptv;->M:Ljava/lang/Runnable;

    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object v0, p0, Lptv;->v:Loki;

    .line 10
    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    iget-object v2, p0, Lptv;->t:Lojl;

    .line 14
    .line 15
    invoke-virtual {v0, v2}, Loki;->ak(Lojl;)V

    .line 16
    .line 17
    .line 18
    :cond_1
    iget-object v0, p0, Lptv;->f:Lpsr;

    .line 19
    .line 20
    if-eqz v0, :cond_2

    .line 21
    .line 22
    invoke-interface {v0}, Lpsr;->Q()V

    .line 23
    .line 24
    .line 25
    :cond_2
    iput-object v1, p0, Lptv;->h:Landroid/view/inputmethod/EditorInfo;

    .line 26
    .line 27
    :goto_0
    return-void
.end method

.method public final k(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 0

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lptv;->h:Landroid/view/inputmethod/EditorInfo;

    .line 4
    .line 5
    :cond_0
    return-void
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final t()Lpvf;
    .locals 0

    .line 1
    iget-object p0, p0, Lptv;->m:Lpjl;

    .line 2
    .line 3
    invoke-static {p0}, Lpjh;->a(Lpjl;)Lpvf;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final u()V
    .locals 14

    .line 1
    iget-boolean v0, p0, Lptv;->g:Z

    .line 2
    .line 3
    if-eqz v0, :cond_b

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    iput-boolean v0, p0, Lptv;->g:Z

    .line 7
    .line 8
    iget-boolean v1, p0, Lptv;->N:Z

    .line 9
    .line 10
    const/4 v2, 0x2

    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0}, Lptv;->H()I

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-ne v1, v2, :cond_1

    .line 18
    .line 19
    iget-object v1, p0, Lptv;->c:Landroid/content/Context;

    .line 20
    .line 21
    iget-object v3, p0, Lptv;->i:Loam;

    .line 22
    .line 23
    invoke-static {v1, v3}, Lptv;->L(Landroid/content/Context;Loam;)Lpvm;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    invoke-static {v1}, Lpjh;->s(Lpvm;)Z

    .line 28
    .line 29
    .line 30
    move-result v1

    .line 31
    if-nez v1, :cond_1

    .line 32
    .line 33
    :cond_0
    iput-boolean v0, p0, Lptv;->N:Z

    .line 34
    .line 35
    invoke-virtual {p0}, Lptv;->al()Z

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    if-nez v1, :cond_b

    .line 40
    .line 41
    :cond_1
    invoke-virtual {p0}, Lptv;->H()I

    .line 42
    .line 43
    .line 44
    move-result v1

    .line 45
    iget-object v3, p0, Lptv;->y:Lazo;

    .line 46
    .line 47
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 48
    .line 49
    .line 50
    move-result-object v4

    .line 51
    invoke-virtual {v3, v4}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v4

    .line 55
    check-cast v4, Lpsr;

    .line 56
    .line 57
    const/4 v5, 0x1

    .line 58
    if-nez v4, :cond_2

    .line 59
    .line 60
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 61
    .line 62
    .line 63
    move-result-object v4

    .line 64
    invoke-virtual {v3, v4}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    move-object v4, v3

    .line 69
    check-cast v4, Lpsr;

    .line 70
    .line 71
    sget-object v3, Lptv;->a:Lxhg;

    .line 72
    .line 73
    sget-object v6, Lood;->a:Lood;

    .line 74
    .line 75
    invoke-virtual {v3, v6}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 76
    .line 77
    .line 78
    move-result-object v3

    .line 79
    const/16 v6, 0x2c1

    .line 80
    .line 81
    const-string v7, "KeyboardModeManager.java"

    .line 82
    .line 83
    const-string v8, "com/google/android/libraries/inputmethod/keyboardmode/KeyboardModeManager"

    .line 84
    .line 85
    const-string v9, "switchToKeyboardModeController"

    .line 86
    .line 87
    invoke-interface {v3, v8, v9, v6, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 88
    .line 89
    .line 90
    move-result-object v3

    .line 91
    check-cast v3, Lxhd;

    .line 92
    .line 93
    const-string v6, "Invalid keyboard mode: %s"

    .line 94
    .line 95
    invoke-interface {v3, v6, v1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 96
    .line 97
    .line 98
    :cond_2
    iget-object v3, p0, Lptv;->f:Lpsr;

    .line 99
    .line 100
    if-eq v3, v4, :cond_3

    .line 101
    .line 102
    if-eqz v3, :cond_3

    .line 103
    .line 104
    invoke-interface {v3}, Lpsr;->r()V

    .line 105
    .line 106
    .line 107
    :cond_3
    iget-object v3, p0, Lptv;->f:Lpsr;

    .line 108
    .line 109
    if-eq v3, v4, :cond_8

    .line 110
    .line 111
    if-ne v1, v2, :cond_4

    .line 112
    .line 113
    iget-object v2, p0, Lptv;->c:Landroid/content/Context;

    .line 114
    .line 115
    iget-object v3, p0, Lptv;->i:Loam;

    .line 116
    .line 117
    invoke-static {v2, v3}, Lptv;->L(Landroid/content/Context;Loam;)Lpvm;

    .line 118
    .line 119
    .line 120
    move-result-object v2

    .line 121
    goto :goto_0

    .line 122
    :cond_4
    invoke-virtual {p0, v1}, Lptv;->ak(I)Z

    .line 123
    .line 124
    .line 125
    move-result v2

    .line 126
    if-eqz v2, :cond_5

    .line 127
    .line 128
    iget-object v2, p0, Lptv;->m:Lpjl;

    .line 129
    .line 130
    goto :goto_0

    .line 131
    :cond_5
    const/4 v2, 0x0

    .line 132
    :goto_0
    move-object v11, v2

    .line 133
    new-instance v6, Lpsq;

    .line 134
    .line 135
    iget-boolean v2, p0, Lptv;->k:Z

    .line 136
    .line 137
    if-nez v2, :cond_6

    .line 138
    .line 139
    iget-object v2, p0, Lptv;->l:Lxaf;

    .line 140
    .line 141
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 142
    .line 143
    .line 144
    move-result-object v1

    .line 145
    invoke-virtual {v2, v1}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 146
    .line 147
    .line 148
    move-result v1

    .line 149
    if-nez v1, :cond_6

    .line 150
    .line 151
    move v7, v0

    .line 152
    goto :goto_1

    .line 153
    :cond_6
    move v7, v5

    .line 154
    :goto_1
    iget-object v8, p0, Lptv;->o:Landroid/graphics/Rect;

    .line 155
    .line 156
    iget v9, p0, Lptv;->p:I

    .line 157
    .line 158
    iget-object v10, p0, Lptv;->i:Loam;

    .line 159
    .line 160
    iget-object v12, p0, Lptv;->V:Lpmq;

    .line 161
    .line 162
    iget-object v0, p0, Lptv;->s:Lqge;

    .line 163
    .line 164
    if-nez v0, :cond_7

    .line 165
    .line 166
    sget-object v0, Lqge;->b:Lqge;

    .line 167
    .line 168
    :cond_7
    move-object v13, v0

    .line 169
    invoke-direct/range {v6 .. v13}, Lpsq;-><init>(ZLandroid/graphics/Rect;ILoam;Ljava/lang/Object;Lpmq;Lqge;)V

    .line 170
    .line 171
    .line 172
    invoke-interface {v4, v6}, Lpsr;->activate(Lpsq;)V

    .line 173
    .line 174
    .line 175
    iput-object v4, p0, Lptv;->f:Lpsr;

    .line 176
    .line 177
    :cond_8
    invoke-virtual {p0}, Lptv;->ac()V

    .line 178
    .line 179
    .line 180
    invoke-virtual {p0}, Lptv;->Z()V

    .line 181
    .line 182
    .line 183
    iget-object v0, p0, Lptv;->x:Lptz;

    .line 184
    .line 185
    invoke-virtual {p0}, Lptv;->H()I

    .line 186
    .line 187
    .line 188
    move-result v1

    .line 189
    invoke-direct {p0}, Lptv;->an()I

    .line 190
    .line 191
    .line 192
    move-result p0

    .line 193
    iget v2, v0, Lptz;->i:I

    .line 194
    .line 195
    if-nez v2, :cond_9

    .line 196
    .line 197
    invoke-static {v1, p0}, Lpvp;->d(II)V

    .line 198
    .line 199
    .line 200
    goto :goto_2

    .line 201
    :cond_9
    iget v2, v0, Lptz;->j:I

    .line 202
    .line 203
    if-nez v2, :cond_a

    .line 204
    .line 205
    iput p0, v0, Lptz;->j:I

    .line 206
    .line 207
    :cond_a
    iput v1, v0, Lptz;->k:I

    .line 208
    .line 209
    iput-boolean v5, v0, Lptz;->l:Z

    .line 210
    .line 211
    :cond_b
    :goto_2
    return-void
.end method

.method public final v()V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lptv;->g:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lptv;->y:Lazo;

    .line 6
    .line 7
    invoke-virtual {p0}, Lptv;->H()I

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-virtual {v0, v1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lpsr;

    .line 20
    .line 21
    if-eqz v0, :cond_0

    .line 22
    .line 23
    iget-object p0, p0, Lptv;->d:Lpss;

    .line 24
    .line 25
    invoke-interface {v0}, Lpsr;->af()Lpmq;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    invoke-interface {p0, v0}, Lpss;->O(Lpmq;)V

    .line 30
    .line 31
    .line 32
    :cond_0
    return-void
.end method

.method public final w(Z)V
    .locals 1

    .line 1
    iget-object p0, p0, Lptv;->y:Lazo;

    .line 2
    .line 3
    invoke-virtual {p0}, Lazo;->entrySet()Ljava/util/Set;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Ljava/util/Map$Entry;

    .line 22
    .line 23
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lpsr;

    .line 28
    .line 29
    invoke-interface {v0, p1}, Lpsr;->W(Z)V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    return-void
.end method

.method public final x()V
    .locals 1

    .line 1
    iget-object v0, p0, Lptv;->f:Lpsr;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-boolean p0, p0, Lptv;->g:Z

    .line 6
    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    invoke-interface {v0}, Lpsr;->T()V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final y()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lptv;->ac()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lptv;->f:Lpsr;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iget-boolean p0, p0, Lptv;->g:Z

    .line 9
    .line 10
    if-nez p0, :cond_0

    .line 11
    .line 12
    invoke-interface {v0}, Lpsr;->U()V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method public final z(Lpho;)V
    .locals 6

    .line 1
    iget-object v0, p0, Lptv;->f:Lpsr;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    iget-boolean v1, p0, Lptv;->g:Z

    .line 8
    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    invoke-interface {v0}, Lpsr;->S()V

    .line 12
    .line 13
    .line 14
    :cond_0
    iget-boolean v0, p0, Lptv;->I:Z

    .line 15
    .line 16
    const/4 v1, 0x1

    .line 17
    const/4 v2, 0x0

    .line 18
    if-eqz p1, :cond_1

    .line 19
    .line 20
    invoke-interface {p1}, Lpho;->q()Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    const-string v4, "handwriting"

    .line 25
    .line 26
    invoke-static {v3, v4}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 27
    .line 28
    .line 29
    move-result v3

    .line 30
    if-eqz v3, :cond_1

    .line 31
    .line 32
    move v3, v1

    .line 33
    goto :goto_0

    .line 34
    :cond_1
    move v3, v2

    .line 35
    :goto_0
    if-eq v0, v3, :cond_2

    .line 36
    .line 37
    move v0, v1

    .line 38
    goto :goto_1

    .line 39
    :cond_2
    move v0, v2

    .line 40
    :goto_1
    iget-boolean v3, p0, Lptv;->I:Z

    .line 41
    .line 42
    xor-int/2addr v3, v0

    .line 43
    iput-boolean v3, p0, Lptv;->I:Z

    .line 44
    .line 45
    iget-boolean v3, p0, Lptv;->J:Z

    .line 46
    .line 47
    if-eqz p1, :cond_3

    .line 48
    .line 49
    invoke-interface {p1}, Lpho;->i()Lskw;

    .line 50
    .line 51
    .line 52
    move-result-object v4

    .line 53
    iget-object v4, v4, Lskw;->g:Ljava/lang/String;

    .line 54
    .line 55
    const-string v5, "ja"

    .line 56
    .line 57
    invoke-static {v4, v5}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 58
    .line 59
    .line 60
    move-result v4

    .line 61
    if-eqz v4, :cond_3

    .line 62
    .line 63
    move v4, v1

    .line 64
    goto :goto_2

    .line 65
    :cond_3
    move v4, v2

    .line 66
    :goto_2
    if-eq v3, v4, :cond_4

    .line 67
    .line 68
    move v3, v1

    .line 69
    goto :goto_3

    .line 70
    :cond_4
    move v3, v2

    .line 71
    :goto_3
    iget-boolean v4, p0, Lptv;->J:Z

    .line 72
    .line 73
    xor-int/2addr v4, v3

    .line 74
    iput-boolean v4, p0, Lptv;->J:Z

    .line 75
    .line 76
    iget-boolean v4, p0, Lptv;->G:Z

    .line 77
    .line 78
    if-eqz p1, :cond_5

    .line 79
    .line 80
    invoke-interface {p1}, Lpho;->A()Z

    .line 81
    .line 82
    .line 83
    move-result v5

    .line 84
    if-eqz v5, :cond_5

    .line 85
    .line 86
    move v5, v1

    .line 87
    goto :goto_4

    .line 88
    :cond_5
    move v5, v2

    .line 89
    :goto_4
    if-eq v4, v5, :cond_6

    .line 90
    .line 91
    move v4, v1

    .line 92
    goto :goto_5

    .line 93
    :cond_6
    move v4, v2

    .line 94
    :goto_5
    iget-boolean v5, p0, Lptv;->G:Z

    .line 95
    .line 96
    xor-int/2addr v5, v4

    .line 97
    iput-boolean v5, p0, Lptv;->G:Z

    .line 98
    .line 99
    iget-boolean v5, p0, Lptv;->H:Z

    .line 100
    .line 101
    if-eqz p1, :cond_7

    .line 102
    .line 103
    invoke-interface {p1}, Lpho;->C()Z

    .line 104
    .line 105
    .line 106
    move-result p1

    .line 107
    if-eqz p1, :cond_7

    .line 108
    .line 109
    move p1, v1

    .line 110
    goto :goto_6

    .line 111
    :cond_7
    move p1, v2

    .line 112
    :goto_6
    if-ne v5, p1, :cond_8

    .line 113
    .line 114
    move v1, v2

    .line 115
    :cond_8
    iget-boolean p1, p0, Lptv;->H:Z

    .line 116
    .line 117
    xor-int/2addr p1, v1

    .line 118
    iput-boolean p1, p0, Lptv;->H:Z

    .line 119
    .line 120
    if-nez v4, :cond_9

    .line 121
    .line 122
    if-eqz v1, :cond_a

    .line 123
    .line 124
    :cond_9
    invoke-virtual {p0}, Lptv;->al()Z

    .line 125
    .line 126
    .line 127
    :cond_a
    if-nez v0, :cond_b

    .line 128
    .line 129
    if-eqz v3, :cond_c

    .line 130
    .line 131
    :cond_b
    invoke-virtual {p0}, Lptv;->ab()V

    .line 132
    .line 133
    .line 134
    :cond_c
    invoke-virtual {p0}, Lptv;->Z()V

    .line 135
    .line 136
    .line 137
    return-void
.end method
