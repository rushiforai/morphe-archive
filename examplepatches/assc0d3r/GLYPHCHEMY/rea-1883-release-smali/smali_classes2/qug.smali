.class public final Lqug;
.super Ljx;
.source "PG"


# static fields
.field private static final f:Lxhg;


# instance fields
.field public a:Lqtr;

.field public d:Lqtl;

.field public final e:Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/personaldictionary/PersonalDictionaryWordsAdapter"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lqug;->f:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lqtr;Lqtl;Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljx;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqug;->a:Lqtr;

    .line 5
    .line 6
    iput-object p2, p0, Lqug;->d:Lqtl;

    .line 7
    .line 8
    iput-object p3, p0, Lqug;->e:Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final bridge synthetic d(Landroid/view/ViewGroup;I)Lku;
    .locals 1

    .line 1
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const p2, 0x7f0e0606

    .line 10
    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    invoke-virtual {p0, p2, p1, v0}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    new-instance p1, Lquf;

    .line 18
    .line 19
    invoke-direct {p1, p0}, Lquf;-><init>(Landroid/view/View;)V

    .line 20
    .line 21
    .line 22
    return-object p1
.end method

.method public final gJ()I
    .locals 1

    .line 1
    invoke-virtual {p0}, Lqug;->z()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0}, Lqug;->y()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    add-int/2addr v0, p0

    .line 10
    return v0
.end method

.method public final bridge synthetic p(Lku;I)V
    .locals 7

    .line 1
    check-cast p1, Lquf;

    .line 2
    .line 3
    iget-object v0, p0, Lqug;->a:Lqtr;

    .line 4
    .line 5
    invoke-virtual {v0}, Lqtr;->getCount()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const-string v1, "Failed to load database entry."

    .line 10
    .line 11
    const-string v2, "onBindViewHolder"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/personaldictionary/PersonalDictionaryWordsAdapter"

    .line 14
    .line 15
    const-string v4, "PersonalDictionaryWordsAdapter.java"

    .line 16
    .line 17
    if-ge p2, v0, :cond_1

    .line 18
    .line 19
    iget-object v0, p0, Lqug;->a:Lqtr;

    .line 20
    .line 21
    invoke-virtual {v0, p2}, Lqtr;->moveToPosition(I)Z

    .line 22
    .line 23
    .line 24
    move-result p2

    .line 25
    if-eqz p2, :cond_0

    .line 26
    .line 27
    iget-object p2, p0, Lqug;->a:Lqtr;

    .line 28
    .line 29
    invoke-virtual {p2}, Lqtk;->b()Lqtn;

    .line 30
    .line 31
    .line 32
    move-result-object p2

    .line 33
    goto :goto_0

    .line 34
    :cond_0
    sget-object p2, Lqug;->f:Lxhg;

    .line 35
    .line 36
    sget-object v0, Lood;->a:Lood;

    .line 37
    .line 38
    invoke-virtual {p2, v0}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 39
    .line 40
    .line 41
    move-result-object p2

    .line 42
    const/16 v0, 0x42

    .line 43
    .line 44
    invoke-interface {p2, v3, v2, v0, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 45
    .line 46
    .line 47
    move-result-object p2

    .line 48
    check-cast p2, Lxhd;

    .line 49
    .line 50
    invoke-interface {p2, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    new-instance v0, Lqtn;

    .line 54
    .line 55
    sget-object v5, Lskw;->d:Lskw;

    .line 56
    .line 57
    const-string v6, ""

    .line 58
    .line 59
    const-wide/16 v1, -0x1

    .line 60
    .line 61
    const-string v3, ""

    .line 62
    .line 63
    const-string v4, ""

    .line 64
    .line 65
    invoke-direct/range {v0 .. v6}, Lqtn;-><init>(JLjava/lang/String;Ljava/lang/String;Lskw;Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    move-object p2, v0

    .line 69
    :goto_0
    iget-object v0, p2, Lqtn;->b:Ljava/lang/String;

    .line 70
    .line 71
    invoke-virtual {p1, v0}, Lquf;->H(Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    iget-object v0, p2, Lqtn;->c:Ljava/lang/String;

    .line 75
    .line 76
    invoke-virtual {p1, v0}, Lquf;->G(Ljava/lang/String;)V

    .line 77
    .line 78
    .line 79
    iget-object v0, p2, Lqtn;->e:Ljava/lang/String;

    .line 80
    .line 81
    invoke-virtual {p1, v0}, Lquf;->F(Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    iget-object p1, p1, Lquf;->a:Landroid/view/View;

    .line 85
    .line 86
    new-instance v0, Looy;

    .line 87
    .line 88
    const/4 v1, 0x5

    .line 89
    invoke-direct {v0, p0, p2, v1}, Looy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 90
    .line 91
    .line 92
    invoke-virtual {p1, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 93
    .line 94
    .line 95
    goto :goto_2

    .line 96
    :cond_1
    iget-object v0, p0, Lqug;->d:Lqtl;

    .line 97
    .line 98
    if-eqz v0, :cond_2

    .line 99
    .line 100
    iget-object v5, p0, Lqug;->a:Lqtr;

    .line 101
    .line 102
    invoke-virtual {v5}, Lqtr;->getCount()I

    .line 103
    .line 104
    .line 105
    move-result v5

    .line 106
    sub-int/2addr p2, v5

    .line 107
    invoke-virtual {v0, p2}, Lqtl;->moveToPosition(I)Z

    .line 108
    .line 109
    .line 110
    move-result p2

    .line 111
    if-eqz p2, :cond_2

    .line 112
    .line 113
    iget-object p2, p0, Lqug;->d:Lqtl;

    .line 114
    .line 115
    invoke-virtual {p2}, Lqtk;->b()Lqtn;

    .line 116
    .line 117
    .line 118
    move-result-object p2

    .line 119
    goto :goto_1

    .line 120
    :cond_2
    sget-object p2, Lqug;->f:Lxhg;

    .line 121
    .line 122
    sget-object v0, Lood;->a:Lood;

    .line 123
    .line 124
    invoke-virtual {p2, v0}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 125
    .line 126
    .line 127
    move-result-object p2

    .line 128
    const/16 v0, 0x4f

    .line 129
    .line 130
    invoke-interface {p2, v3, v2, v0, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 131
    .line 132
    .line 133
    move-result-object p2

    .line 134
    check-cast p2, Lxhd;

    .line 135
    .line 136
    invoke-interface {p2, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 137
    .line 138
    .line 139
    new-instance v0, Lqtn;

    .line 140
    .line 141
    sget-object v5, Lskw;->d:Lskw;

    .line 142
    .line 143
    const-string v6, ""

    .line 144
    .line 145
    const-wide/16 v1, -0x1

    .line 146
    .line 147
    const-string v3, ""

    .line 148
    .line 149
    const-string v4, ""

    .line 150
    .line 151
    invoke-direct/range {v0 .. v6}, Lqtn;-><init>(JLjava/lang/String;Ljava/lang/String;Lskw;Ljava/lang/String;)V

    .line 152
    .line 153
    .line 154
    move-object p2, v0

    .line 155
    :goto_1
    iget-object v0, p2, Lqtn;->b:Ljava/lang/String;

    .line 156
    .line 157
    invoke-virtual {p1, v0}, Lquf;->H(Ljava/lang/String;)V

    .line 158
    .line 159
    .line 160
    iget-object v0, p2, Lqtn;->c:Ljava/lang/String;

    .line 161
    .line 162
    invoke-virtual {p1, v0}, Lquf;->G(Ljava/lang/String;)V

    .line 163
    .line 164
    .line 165
    iget-object v0, p2, Lqtn;->e:Ljava/lang/String;

    .line 166
    .line 167
    invoke-virtual {p1, v0}, Lquf;->F(Ljava/lang/String;)V

    .line 168
    .line 169
    .line 170
    iget-object p1, p1, Lquf;->a:Landroid/view/View;

    .line 171
    .line 172
    new-instance v0, Looy;

    .line 173
    .line 174
    const/4 v1, 0x6

    .line 175
    invoke-direct {v0, p0, p2, v1}, Looy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 176
    .line 177
    .line 178
    invoke-virtual {p1, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 179
    .line 180
    .line 181
    :goto_2
    return-void
.end method

.method public final y()I
    .locals 0

    .line 1
    iget-object p0, p0, Lqug;->d:Lqtl;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    invoke-virtual {p0}, Lqtl;->getCount()I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    :goto_0
    return p0
.end method

.method public final z()I
    .locals 0

    .line 1
    iget-object p0, p0, Lqug;->a:Lqtr;

    .line 2
    .line 3
    invoke-virtual {p0}, Lqtr;->getCount()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method
