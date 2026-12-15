.class public final Lvsq;
.super Landroid/widget/LinearLayout;
.source "PG"


# static fields
.field public static final synthetic b:I

.field private static final c:Lwyx;


# instance fields
.field public a:Lvsp;

.field private d:Labfx;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    const v0, 0x7f080780

    .line 2
    .line 3
    .line 4
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    const v1, 0x7f0803b9

    .line 9
    .line 10
    .line 11
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    const v2, 0x7f080691

    .line 16
    .line 17
    .line 18
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    const v3, 0x7f08071b

    .line 23
    .line 24
    .line 25
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    const v4, 0x7f080781

    .line 30
    .line 31
    .line 32
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 33
    .line 34
    .line 35
    move-result-object v4

    .line 36
    invoke-static {v0, v1, v2, v3, v4}, Lwyx;->u(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    sput-object v0, Lvsq;->c:Lwyx;

    .line 41
    .line 42
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 2

    .line 1
    invoke-direct {p0, p1}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    invoke-virtual {p0, v0}, Lvsq;->setOrientation(I)V

    .line 6
    .line 7
    .line 8
    invoke-static {p1}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    const v1, 0x7f0e07cb

    .line 13
    .line 14
    .line 15
    invoke-virtual {p1, v1, p0, v0}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public static c(Landroid/view/ViewGroup;)V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    :goto_0
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getChildCount()I

    .line 4
    .line 5
    .line 6
    move-result v2

    .line 7
    if-ge v1, v2, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0, v1}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    const/4 v3, 0x0

    .line 14
    invoke-virtual {v2, v3}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {p0, v1}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    invoke-virtual {v2, v0}, Landroid/view/View;->setClickable(Z)V

    .line 22
    .line 23
    .line 24
    add-int/lit8 v1, v1, 0x1

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    return-void
.end method

.method public static d(Landroid/view/ViewGroup;ILandroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;)V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    invoke-virtual {p0}, Landroid/view/ViewGroup;->getChildCount()I

    .line 3
    .line 4
    .line 5
    move-result v1

    .line 6
    if-ge v0, v1, :cond_1

    .line 7
    .line 8
    invoke-virtual {p0, v0}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    const v2, 0x7f0b2952

    .line 13
    .line 14
    .line 15
    invoke-virtual {v1, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    check-cast v1, Landroid/widget/ImageView;

    .line 20
    .line 21
    if-lt v0, p1, :cond_0

    .line 22
    .line 23
    move-object v2, p2

    .line 24
    goto :goto_1

    .line 25
    :cond_0
    move-object v2, p3

    .line 26
    :goto_1
    invoke-virtual {v1, v2}, Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 27
    .line 28
    .line 29
    add-int/lit8 v0, v0, 0x1

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_1
    return-void
.end method

.method public static f(Landroid/view/MotionEvent;Landroid/view/View;)Z
    .locals 3

    .line 1
    invoke-virtual {p0}, Landroid/view/MotionEvent;->getX()F

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    cmpl-float v0, v0, v1

    .line 7
    .line 8
    if-ltz v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0}, Landroid/view/MotionEvent;->getX()F

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    invoke-virtual {p1}, Landroid/view/View;->getWidth()I

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    int-to-float v2, v2

    .line 19
    cmpg-float v0, v0, v2

    .line 20
    .line 21
    if-gez v0, :cond_0

    .line 22
    .line 23
    invoke-virtual {p0}, Landroid/view/MotionEvent;->getY()F

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    cmpl-float v0, v0, v1

    .line 28
    .line 29
    if-ltz v0, :cond_0

    .line 30
    .line 31
    invoke-virtual {p0}, Landroid/view/MotionEvent;->getY()F

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    invoke-virtual {p1}, Landroid/view/View;->getHeight()I

    .line 36
    .line 37
    .line 38
    move-result p1

    .line 39
    int-to-float p1, p1

    .line 40
    cmpg-float p0, p0, p1

    .line 41
    .line 42
    if-gez p0, :cond_0

    .line 43
    .line 44
    const/4 p0, 0x1

    .line 45
    goto :goto_0

    .line 46
    :cond_0
    const/4 p0, 0x0

    .line 47
    :goto_0
    return p0
.end method

.method private final g(II)Landroid/graphics/drawable/Drawable;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lvsq;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0, p1}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    invoke-virtual {p0}, Lvsq;->getContext()Landroid/content/Context;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-static {p1, p0, p2}, Lswj;->p(Landroid/graphics/drawable/Drawable;Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method private static h(Landroid/widget/TextView;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method private final i(Landroid/view/View;III)V
    .locals 9

    .line 1
    invoke-virtual {p0}, Lvsq;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-virtual {v0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/res/Configuration;)Landroid/os/LocaleList;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    const/4 v1, 0x0

    .line 18
    invoke-static {v0, v1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/os/LocaleList;I)Ljava/util/Locale;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-static {v0}, Ljava/text/NumberFormat;->getInstance(Ljava/util/Locale;)Ljava/text/NumberFormat;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    int-to-long v2, p2

    .line 27
    invoke-virtual {v0, v2, v3}, Ljava/text/NumberFormat;->format(J)Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    int-to-long v3, p3

    .line 32
    invoke-virtual {v0, v3, v4}, Ljava/text/NumberFormat;->format(J)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    invoke-virtual {p0}, Lvsq;->getContext()Landroid/content/Context;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    const/4 v4, 0x2

    .line 41
    new-array v5, v4, [Ljava/lang/Object;

    .line 42
    .line 43
    aput-object v2, v5, v1

    .line 44
    .line 45
    const/4 v6, 0x1

    .line 46
    aput-object v0, v5, v6

    .line 47
    .line 48
    const v7, 0x7f1410e0

    .line 49
    .line 50
    .line 51
    invoke-virtual {v3, v7, v5}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object v3

    .line 55
    const/4 v5, 0x4

    .line 56
    if-ne p4, v5, :cond_0

    .line 57
    .line 58
    invoke-virtual {p0}, Lvsq;->getResources()Landroid/content/res/Resources;

    .line 59
    .line 60
    .line 61
    move-result-object p4

    .line 62
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 63
    .line 64
    .line 65
    move-result-object v3

    .line 66
    new-array v7, v4, [Ljava/lang/Object;

    .line 67
    .line 68
    aput-object v3, v7, v1

    .line 69
    .line 70
    invoke-static {p3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 71
    .line 72
    .line 73
    move-result-object v3

    .line 74
    aput-object v3, v7, v6

    .line 75
    .line 76
    const v3, 0x7f12000a

    .line 77
    .line 78
    .line 79
    invoke-virtual {p4, v3, p2, v7}, Landroid/content/res/Resources;->getQuantityString(II[Ljava/lang/Object;)Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    move-result-object v3

    .line 83
    move p4, v5

    .line 84
    :cond_0
    const/16 v7, 0x20

    .line 85
    .line 86
    if-ne p2, v6, :cond_1

    .line 87
    .line 88
    iget-object p3, p0, Lvsq;->d:Labfx;

    .line 89
    .line 90
    iget-object p3, p3, Labfx;->e:Ljava/lang/String;

    .line 91
    .line 92
    new-instance v8, Ljava/lang/StringBuilder;

    .line 93
    .line 94
    invoke-direct {v8}, Ljava/lang/StringBuilder;-><init>()V

    .line 95
    .line 96
    .line 97
    invoke-virtual {v8, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 98
    .line 99
    .line 100
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 101
    .line 102
    .line 103
    invoke-virtual {v8, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 104
    .line 105
    .line 106
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object v3

    .line 110
    goto :goto_0

    .line 111
    :cond_1
    if-ne p2, p3, :cond_2

    .line 112
    .line 113
    iget-object p3, p0, Lvsq;->d:Labfx;

    .line 114
    .line 115
    iget-object p3, p3, Labfx;->f:Ljava/lang/String;

    .line 116
    .line 117
    new-instance v8, Ljava/lang/StringBuilder;

    .line 118
    .line 119
    invoke-direct {v8}, Ljava/lang/StringBuilder;-><init>()V

    .line 120
    .line 121
    .line 122
    invoke-virtual {v8, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 123
    .line 124
    .line 125
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 126
    .line 127
    .line 128
    invoke-virtual {v8, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 129
    .line 130
    .line 131
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 132
    .line 133
    .line 134
    move-result-object v3

    .line 135
    :cond_2
    :goto_0
    const/4 p3, 0x3

    .line 136
    if-ne p4, p3, :cond_8

    .line 137
    .line 138
    invoke-virtual {p0}, Lvsq;->getContext()Landroid/content/Context;

    .line 139
    .line 140
    .line 141
    move-result-object p4

    .line 142
    if-eq p2, v6, :cond_7

    .line 143
    .line 144
    if-eq p2, v4, :cond_6

    .line 145
    .line 146
    if-eq p2, p3, :cond_5

    .line 147
    .line 148
    if-eq p2, v5, :cond_4

    .line 149
    .line 150
    const/4 v3, 0x5

    .line 151
    if-eq p2, v3, :cond_3

    .line 152
    .line 153
    const-string p0, ""

    .line 154
    .line 155
    goto :goto_1

    .line 156
    :cond_3
    invoke-virtual {p0}, Lvsq;->getContext()Landroid/content/Context;

    .line 157
    .line 158
    .line 159
    move-result-object p0

    .line 160
    const p2, 0x7f1410f7

    .line 161
    .line 162
    .line 163
    invoke-virtual {p0, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 164
    .line 165
    .line 166
    move-result-object p0

    .line 167
    goto :goto_1

    .line 168
    :cond_4
    invoke-virtual {p0}, Lvsq;->getContext()Landroid/content/Context;

    .line 169
    .line 170
    .line 171
    move-result-object p0

    .line 172
    const p2, 0x7f1410ee

    .line 173
    .line 174
    .line 175
    invoke-virtual {p0, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 176
    .line 177
    .line 178
    move-result-object p0

    .line 179
    goto :goto_1

    .line 180
    :cond_5
    invoke-virtual {p0}, Lvsq;->getContext()Landroid/content/Context;

    .line 181
    .line 182
    .line 183
    move-result-object p0

    .line 184
    const p2, 0x7f1410de

    .line 185
    .line 186
    .line 187
    invoke-virtual {p0, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 188
    .line 189
    .line 190
    move-result-object p0

    .line 191
    goto :goto_1

    .line 192
    :cond_6
    invoke-virtual {p0}, Lvsq;->getContext()Landroid/content/Context;

    .line 193
    .line 194
    .line 195
    move-result-object p0

    .line 196
    const p2, 0x7f1410ed

    .line 197
    .line 198
    .line 199
    invoke-virtual {p0, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 200
    .line 201
    .line 202
    move-result-object p0

    .line 203
    goto :goto_1

    .line 204
    :cond_7
    invoke-virtual {p0}, Lvsq;->getContext()Landroid/content/Context;

    .line 205
    .line 206
    .line 207
    move-result-object p0

    .line 208
    const p2, 0x7f1410f6

    .line 209
    .line 210
    .line 211
    invoke-virtual {p0, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 212
    .line 213
    .line 214
    move-result-object p0

    .line 215
    :goto_1
    new-array p2, p3, [Ljava/lang/Object;

    .line 216
    .line 217
    aput-object v2, p2, v1

    .line 218
    .line 219
    aput-object v0, p2, v6

    .line 220
    .line 221
    aput-object p0, p2, v4

    .line 222
    .line 223
    const p0, 0x7f1410ec

    .line 224
    .line 225
    .line 226
    invoke-virtual {p4, p0, p2}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 227
    .line 228
    .line 229
    move-result-object v3

    .line 230
    :cond_8
    invoke-virtual {p1, v3}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 231
    .line 232
    .line 233
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 2

    .line 1
    const v0, 0x7f060b7d

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Lvsq;->b(I)I

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    const v1, 0x7f04099e

    .line 9
    .line 10
    .line 11
    invoke-static {p0, v1, v0}, Lvxv;->h(Landroid/view/View;II)I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    return p0
.end method

.method public final b(I)I
    .locals 0

    .line 1
    invoke-virtual {p0}, Lvsq;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0, p1}, Landroid/content/Context;->getColor(I)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final e(Labfx;)V
    .locals 23

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iput-object v1, v0, Lvsq;->d:Labfx;

    .line 6
    .line 7
    iget v2, v1, Labfx;->c:I

    .line 8
    .line 9
    const/4 v3, 0x2

    .line 10
    if-lt v2, v3, :cond_9

    .line 11
    .line 12
    const/4 v3, 0x7

    .line 13
    if-gt v2, v3, :cond_9

    .line 14
    .line 15
    iget v2, v1, Labfx;->b:I

    .line 16
    .line 17
    invoke-static {v2}, La;->aD(I)I

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    const/4 v3, 0x6

    .line 22
    if-eqz v2, :cond_0

    .line 23
    .line 24
    if-eq v2, v3, :cond_1

    .line 25
    .line 26
    :cond_0
    const v2, 0x7f0b2955

    .line 27
    .line 28
    .line 29
    invoke-virtual {v0, v2}, Lvsq;->findViewById(I)Landroid/view/View;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    check-cast v2, Landroid/widget/TextView;

    .line 34
    .line 35
    iget-object v4, v1, Labfx;->e:Ljava/lang/String;

    .line 36
    .line 37
    invoke-static {v2, v4}, Lvsq;->h(Landroid/widget/TextView;Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    const v2, 0x7f0b2951

    .line 41
    .line 42
    .line 43
    invoke-virtual {v0, v2}, Lvsq;->findViewById(I)Landroid/view/View;

    .line 44
    .line 45
    .line 46
    move-result-object v2

    .line 47
    check-cast v2, Landroid/widget/TextView;

    .line 48
    .line 49
    iget-object v4, v1, Labfx;->f:Ljava/lang/String;

    .line 50
    .line 51
    invoke-static {v2, v4}, Lvsq;->h(Landroid/widget/TextView;Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    :cond_1
    iget v1, v1, Labfx;->b:I

    .line 55
    .line 56
    invoke-static {v1}, La;->aD(I)I

    .line 57
    .line 58
    .line 59
    move-result v2

    .line 60
    const v4, 0x7f0b2952

    .line 61
    .line 62
    .line 63
    const v5, 0x7f0b2953

    .line 64
    .line 65
    .line 66
    const v6, 0x7f0e07cd

    .line 67
    .line 68
    .line 69
    const/4 v7, -0x2

    .line 70
    const v8, 0x7f060b8d

    .line 71
    .line 72
    .line 73
    const v9, 0x7f0b2954

    .line 74
    .line 75
    .line 76
    const/4 v10, 0x0

    .line 77
    if-eqz v2, :cond_3

    .line 78
    .line 79
    const/4 v11, 0x3

    .line 80
    if-ne v2, v11, :cond_3

    .line 81
    .line 82
    invoke-virtual {v0, v9}, Lvsq;->findViewById(I)Landroid/view/View;

    .line 83
    .line 84
    .line 85
    move-result-object v1

    .line 86
    check-cast v1, Landroid/view/ViewGroup;

    .line 87
    .line 88
    invoke-virtual {v0}, Lvsq;->getContext()Landroid/content/Context;

    .line 89
    .line 90
    .line 91
    move-result-object v2

    .line 92
    invoke-static {v2}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 93
    .line 94
    .line 95
    move-result-object v2

    .line 96
    sget-object v3, Lvsq;->c:Lwyx;

    .line 97
    .line 98
    move-object v9, v3

    .line 99
    check-cast v9, Lxed;

    .line 100
    .line 101
    iget v9, v9, Lxed;->d:I

    .line 102
    .line 103
    move v12, v10

    .line 104
    :goto_0
    if-ge v12, v9, :cond_8

    .line 105
    .line 106
    invoke-virtual {v2, v6, v1, v10}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 107
    .line 108
    .line 109
    move-result-object v13

    .line 110
    if-nez v12, :cond_2

    .line 111
    .line 112
    new-instance v12, Landroid/widget/LinearLayout$LayoutParams;

    .line 113
    .line 114
    invoke-direct {v12, v7, v7}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    .line 115
    .line 116
    .line 117
    invoke-virtual {v13, v12}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 118
    .line 119
    .line 120
    move v12, v10

    .line 121
    :cond_2
    invoke-virtual {v13, v5}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 122
    .line 123
    .line 124
    move-result-object v14

    .line 125
    check-cast v14, Landroid/widget/FrameLayout;

    .line 126
    .line 127
    const/4 v15, 0x0

    .line 128
    invoke-static {v14, v15}, Lswj;->r(Landroid/view/View;Lwdf;)V

    .line 129
    .line 130
    .line 131
    invoke-virtual {v14, v4}, Landroid/widget/FrameLayout;->findViewById(I)Landroid/view/View;

    .line 132
    .line 133
    .line 134
    move-result-object v15

    .line 135
    check-cast v15, Landroid/widget/ImageView;

    .line 136
    .line 137
    invoke-virtual {v0}, Lvsq;->getContext()Landroid/content/Context;

    .line 138
    .line 139
    .line 140
    move-result-object v4

    .line 141
    invoke-virtual {v3, v12}, Lwyx;->get(I)Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    move-result-object v16

    .line 145
    check-cast v16, Ljava/lang/Integer;

    .line 146
    .line 147
    invoke-virtual/range {v16 .. v16}, Ljava/lang/Integer;->intValue()I

    .line 148
    .line 149
    .line 150
    move-result v5

    .line 151
    invoke-virtual {v4, v5}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 152
    .line 153
    .line 154
    move-result-object v4

    .line 155
    invoke-virtual {v0, v8}, Lvsq;->b(I)I

    .line 156
    .line 157
    .line 158
    move-result v5

    .line 159
    invoke-virtual {v0}, Lvsq;->getContext()Landroid/content/Context;

    .line 160
    .line 161
    .line 162
    move-result-object v6

    .line 163
    invoke-static {v4, v6, v5}, Lswj;->p(Landroid/graphics/drawable/Drawable;Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;

    .line 164
    .line 165
    .line 166
    move-result-object v4

    .line 167
    invoke-virtual {v15, v4}, Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 168
    .line 169
    .line 170
    add-int/lit8 v12, v12, 0x1

    .line 171
    .line 172
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 173
    .line 174
    .line 175
    move-result-object v4

    .line 176
    invoke-virtual {v15, v4}, Landroid/widget/ImageView;->setTag(Ljava/lang/Object;)V

    .line 177
    .line 178
    .line 179
    invoke-direct {v0, v15, v12, v9, v11}, Lvsq;->i(Landroid/view/View;III)V

    .line 180
    .line 181
    .line 182
    new-instance v4, Lvsn;

    .line 183
    .line 184
    invoke-direct {v4, v0, v14, v15, v10}, Lvsn;-><init>(Lvsq;Landroid/widget/FrameLayout;Landroid/widget/ImageView;I)V

    .line 185
    .line 186
    .line 187
    invoke-virtual {v14, v4}, Landroid/widget/FrameLayout;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 188
    .line 189
    .line 190
    new-instance v4, Lgpg;

    .line 191
    .line 192
    const/16 v5, 0xc

    .line 193
    .line 194
    invoke-direct {v4, v0, v1, v12, v5}, Lgpg;-><init>(Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 195
    .line 196
    .line 197
    invoke-virtual {v14, v4}, Landroid/widget/FrameLayout;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 198
    .line 199
    .line 200
    invoke-virtual {v1, v13}, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V

    .line 201
    .line 202
    .line 203
    const v4, 0x7f0b2952

    .line 204
    .line 205
    .line 206
    const v5, 0x7f0b2953

    .line 207
    .line 208
    .line 209
    const v6, 0x7f0e07cd

    .line 210
    .line 211
    .line 212
    goto :goto_0

    .line 213
    :cond_3
    invoke-static {v1}, La;->aD(I)I

    .line 214
    .line 215
    .line 216
    move-result v2

    .line 217
    if-eqz v2, :cond_5

    .line 218
    .line 219
    const/4 v4, 0x5

    .line 220
    if-ne v2, v4, :cond_5

    .line 221
    .line 222
    invoke-virtual {v0, v9}, Lvsq;->findViewById(I)Landroid/view/View;

    .line 223
    .line 224
    .line 225
    move-result-object v1

    .line 226
    check-cast v1, Landroid/view/ViewGroup;

    .line 227
    .line 228
    invoke-virtual {v0}, Lvsq;->getContext()Landroid/content/Context;

    .line 229
    .line 230
    .line 231
    move-result-object v2

    .line 232
    invoke-static {v2}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 233
    .line 234
    .line 235
    move-result-object v2

    .line 236
    iget-object v3, v0, Lvsq;->d:Labfx;

    .line 237
    .line 238
    iget v3, v3, Labfx;->c:I

    .line 239
    .line 240
    move v5, v10

    .line 241
    :goto_1
    if-ge v5, v3, :cond_8

    .line 242
    .line 243
    const v6, 0x7f0e07ce

    .line 244
    .line 245
    .line 246
    invoke-virtual {v2, v6, v1, v10}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 247
    .line 248
    .line 249
    move-result-object v6

    .line 250
    if-nez v5, :cond_4

    .line 251
    .line 252
    new-instance v5, Landroid/widget/LinearLayout$LayoutParams;

    .line 253
    .line 254
    invoke-direct {v5, v7, v7}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    .line 255
    .line 256
    .line 257
    invoke-virtual {v6, v5}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 258
    .line 259
    .line 260
    move v5, v10

    .line 261
    :cond_4
    const v8, 0x7f0b2957

    .line 262
    .line 263
    .line 264
    invoke-virtual {v6, v8}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 265
    .line 266
    .line 267
    move-result-object v8

    .line 268
    check-cast v8, Landroid/widget/FrameLayout;

    .line 269
    .line 270
    invoke-virtual {v0}, Lvsq;->getResources()Landroid/content/res/Resources;

    .line 271
    .line 272
    .line 273
    move-result-object v9

    .line 274
    const v11, 0x7f070968

    .line 275
    .line 276
    .line 277
    invoke-virtual {v9, v11}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 278
    .line 279
    .line 280
    move-result v9

    .line 281
    invoke-virtual {v1, v9, v10, v9, v10}, Landroid/view/ViewGroup;->setPadding(IIII)V

    .line 282
    .line 283
    .line 284
    const v9, 0x7f0b2956

    .line 285
    .line 286
    .line 287
    invoke-virtual {v8, v9}, Landroid/widget/FrameLayout;->findViewById(I)Landroid/view/View;

    .line 288
    .line 289
    .line 290
    move-result-object v9

    .line 291
    check-cast v9, Lcom/google/android/material/card/MaterialCardView;

    .line 292
    .line 293
    invoke-virtual {v0}, Lvsq;->getResources()Landroid/content/res/Resources;

    .line 294
    .line 295
    .line 296
    move-result-object v11

    .line 297
    const v12, 0x7f070969

    .line 298
    .line 299
    .line 300
    invoke-virtual {v11, v12}, Landroid/content/res/Resources;->getDimension(I)F

    .line 301
    .line 302
    .line 303
    move-result v11

    .line 304
    float-to-int v11, v11

    .line 305
    invoke-virtual {v9}, Lcom/google/android/material/card/MaterialCardView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 306
    .line 307
    .line 308
    move-result-object v12

    .line 309
    iput v11, v12, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 310
    .line 311
    iput v11, v12, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 312
    .line 313
    invoke-virtual {v9, v12}, Lcom/google/android/material/card/MaterialCardView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 314
    .line 315
    .line 316
    const v11, 0x7f0b2958

    .line 317
    .line 318
    .line 319
    invoke-virtual {v9, v11}, Lcom/google/android/material/card/MaterialCardView;->findViewById(I)Landroid/view/View;

    .line 320
    .line 321
    .line 322
    move-result-object v11

    .line 323
    check-cast v11, Landroid/widget/TextView;

    .line 324
    .line 325
    add-int/lit8 v5, v5, 0x1

    .line 326
    .line 327
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 328
    .line 329
    .line 330
    move-result-object v12

    .line 331
    invoke-virtual {v11, v12}, Landroid/widget/TextView;->setTag(Ljava/lang/Object;)V

    .line 332
    .line 333
    .line 334
    invoke-static {v5}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 335
    .line 336
    .line 337
    move-result-object v12

    .line 338
    invoke-virtual {v11, v12}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 339
    .line 340
    .line 341
    invoke-direct {v0, v11, v5, v3, v4}, Lvsq;->i(Landroid/view/View;III)V

    .line 342
    .line 343
    .line 344
    new-instance v12, Lvsm;

    .line 345
    .line 346
    invoke-direct {v12, v0, v8, v9, v11}, Lvsm;-><init>(Lvsq;Landroid/widget/FrameLayout;Lcom/google/android/material/card/MaterialCardView;Landroid/widget/TextView;)V

    .line 347
    .line 348
    .line 349
    invoke-virtual {v8, v12}, Landroid/widget/FrameLayout;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 350
    .line 351
    .line 352
    new-instance v9, Lgpg;

    .line 353
    .line 354
    const/16 v11, 0xb

    .line 355
    .line 356
    invoke-direct {v9, v0, v1, v5, v11}, Lgpg;-><init>(Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 357
    .line 358
    .line 359
    invoke-virtual {v8, v9}, Landroid/widget/FrameLayout;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 360
    .line 361
    .line 362
    invoke-virtual {v1, v6}, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V

    .line 363
    .line 364
    .line 365
    goto :goto_1

    .line 366
    :cond_5
    invoke-static {v1}, La;->aD(I)I

    .line 367
    .line 368
    .line 369
    move-result v2

    .line 370
    if-eqz v2, :cond_7

    .line 371
    .line 372
    const/4 v4, 0x4

    .line 373
    if-ne v2, v4, :cond_7

    .line 374
    .line 375
    invoke-virtual {v0}, Lvsq;->a()I

    .line 376
    .line 377
    .line 378
    move-result v1

    .line 379
    const v2, 0x7f080704

    .line 380
    .line 381
    .line 382
    invoke-virtual {v0, v8}, Lvsq;->b(I)I

    .line 383
    .line 384
    .line 385
    move-result v3

    .line 386
    invoke-direct {v0, v2, v3}, Lvsq;->g(II)Landroid/graphics/drawable/Drawable;

    .line 387
    .line 388
    .line 389
    move-result-object v2

    .line 390
    const v3, 0x7f080705

    .line 391
    .line 392
    .line 393
    invoke-direct {v0, v3, v1}, Lvsq;->g(II)Landroid/graphics/drawable/Drawable;

    .line 394
    .line 395
    .line 396
    move-result-object v21

    .line 397
    invoke-virtual {v0, v9}, Lvsq;->findViewById(I)Landroid/view/View;

    .line 398
    .line 399
    .line 400
    move-result-object v1

    .line 401
    check-cast v1, Landroid/view/ViewGroup;

    .line 402
    .line 403
    invoke-virtual {v0}, Lvsq;->getContext()Landroid/content/Context;

    .line 404
    .line 405
    .line 406
    move-result-object v3

    .line 407
    invoke-static {v3}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 408
    .line 409
    .line 410
    move-result-object v3

    .line 411
    iget-object v5, v0, Lvsq;->d:Labfx;

    .line 412
    .line 413
    iget v5, v5, Labfx;->c:I

    .line 414
    .line 415
    move v6, v10

    .line 416
    :goto_2
    if-ge v6, v5, :cond_8

    .line 417
    .line 418
    const v8, 0x7f0e07cd

    .line 419
    .line 420
    .line 421
    invoke-virtual {v3, v8, v1, v10}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 422
    .line 423
    .line 424
    move-result-object v9

    .line 425
    if-nez v6, :cond_6

    .line 426
    .line 427
    new-instance v6, Landroid/widget/LinearLayout$LayoutParams;

    .line 428
    .line 429
    invoke-direct {v6, v7, v7}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    .line 430
    .line 431
    .line 432
    invoke-virtual {v9, v6}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 433
    .line 434
    .line 435
    move v6, v10

    .line 436
    :cond_6
    const v11, 0x7f0b2953

    .line 437
    .line 438
    .line 439
    invoke-virtual {v9, v11}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 440
    .line 441
    .line 442
    move-result-object v12

    .line 443
    check-cast v12, Landroid/widget/FrameLayout;

    .line 444
    .line 445
    invoke-virtual {v0}, Lvsq;->getResources()Landroid/content/res/Resources;

    .line 446
    .line 447
    .line 448
    move-result-object v13

    .line 449
    const v14, 0x7f070967

    .line 450
    .line 451
    .line 452
    invoke-virtual {v13, v14}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 453
    .line 454
    .line 455
    move-result v13

    .line 456
    invoke-virtual {v1, v13, v10, v13, v10}, Landroid/view/ViewGroup;->setPadding(IIII)V

    .line 457
    .line 458
    .line 459
    const v13, 0x7f0b2952

    .line 460
    .line 461
    .line 462
    invoke-virtual {v12, v13}, Landroid/widget/FrameLayout;->findViewById(I)Landroid/view/View;

    .line 463
    .line 464
    .line 465
    move-result-object v14

    .line 466
    check-cast v14, Landroid/widget/ImageView;

    .line 467
    .line 468
    invoke-virtual {v14, v2}, Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 469
    .line 470
    .line 471
    add-int/lit8 v6, v6, 0x1

    .line 472
    .line 473
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 474
    .line 475
    .line 476
    move-result-object v15

    .line 477
    invoke-virtual {v14, v15}, Landroid/widget/ImageView;->setTag(Ljava/lang/Object;)V

    .line 478
    .line 479
    .line 480
    invoke-direct {v0, v14, v6, v5, v4}, Lvsq;->i(Landroid/view/View;III)V

    .line 481
    .line 482
    .line 483
    new-instance v17, Lvso;

    .line 484
    .line 485
    move-object/from16 v19, v1

    .line 486
    .line 487
    move-object/from16 v20, v2

    .line 488
    .line 489
    move/from16 v22, v6

    .line 490
    .line 491
    move-object/from16 v18, v12

    .line 492
    .line 493
    invoke-direct/range {v17 .. v22}, Lvso;-><init>(Landroid/widget/FrameLayout;Landroid/view/ViewGroup;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;I)V

    .line 494
    .line 495
    .line 496
    move-object/from16 v2, v17

    .line 497
    .line 498
    invoke-virtual {v12, v2}, Landroid/widget/FrameLayout;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 499
    .line 500
    .line 501
    new-instance v2, Lgpg;

    .line 502
    .line 503
    const/16 v14, 0xd

    .line 504
    .line 505
    invoke-direct {v2, v0, v1, v6, v14}, Lgpg;-><init>(Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 506
    .line 507
    .line 508
    invoke-virtual {v12, v2}, Landroid/widget/FrameLayout;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 509
    .line 510
    .line 511
    invoke-virtual {v1, v9}, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V

    .line 512
    .line 513
    .line 514
    move-object/from16 v2, v20

    .line 515
    .line 516
    goto :goto_2

    .line 517
    :cond_7
    invoke-static {v1}, La;->aD(I)I

    .line 518
    .line 519
    .line 520
    move-result v1

    .line 521
    if-eqz v1, :cond_8

    .line 522
    .line 523
    if-ne v1, v3, :cond_8

    .line 524
    .line 525
    invoke-virtual {v0, v8}, Lvsq;->b(I)I

    .line 526
    .line 527
    .line 528
    move-result v1

    .line 529
    const v2, 0x7f080708

    .line 530
    .line 531
    .line 532
    invoke-direct {v0, v2, v1}, Lvsq;->g(II)Landroid/graphics/drawable/Drawable;

    .line 533
    .line 534
    .line 535
    move-result-object v2

    .line 536
    const v3, 0x7f080707

    .line 537
    .line 538
    .line 539
    invoke-direct {v0, v3, v1}, Lvsq;->g(II)Landroid/graphics/drawable/Drawable;

    .line 540
    .line 541
    .line 542
    move-result-object v1

    .line 543
    invoke-virtual {v0, v9}, Lvsq;->findViewById(I)Landroid/view/View;

    .line 544
    .line 545
    .line 546
    move-result-object v3

    .line 547
    check-cast v3, Landroid/widget/LinearLayout;

    .line 548
    .line 549
    const/16 v4, 0x11

    .line 550
    .line 551
    invoke-virtual {v3, v4}, Landroid/widget/LinearLayout;->setGravity(I)V

    .line 552
    .line 553
    .line 554
    invoke-virtual {v0}, Lvsq;->getContext()Landroid/content/Context;

    .line 555
    .line 556
    .line 557
    move-result-object v4

    .line 558
    invoke-static {v4}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 559
    .line 560
    .line 561
    move-result-object v4

    .line 562
    const v5, 0x7f0e07cf

    .line 563
    .line 564
    .line 565
    invoke-virtual {v4, v5, v3, v10}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 566
    .line 567
    .line 568
    move-result-object v4

    .line 569
    const v5, 0x7f0b295a

    .line 570
    .line 571
    .line 572
    invoke-virtual {v4, v5}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 573
    .line 574
    .line 575
    move-result-object v5

    .line 576
    check-cast v5, Landroid/widget/ImageView;

    .line 577
    .line 578
    invoke-virtual {v5, v2}, Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 579
    .line 580
    .line 581
    iget-object v2, v0, Lvsq;->d:Labfx;

    .line 582
    .line 583
    iget-object v2, v2, Labfx;->e:Ljava/lang/String;

    .line 584
    .line 585
    invoke-virtual {v5, v2}, Landroid/widget/ImageView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 586
    .line 587
    .line 588
    new-instance v2, Looy;

    .line 589
    .line 590
    const/16 v6, 0x12

    .line 591
    .line 592
    invoke-direct {v2, v0, v3, v6}, Looy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 593
    .line 594
    .line 595
    invoke-virtual {v5, v2}, Landroid/widget/ImageView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 596
    .line 597
    .line 598
    const v2, 0x7f0b2959

    .line 599
    .line 600
    .line 601
    invoke-virtual {v4, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 602
    .line 603
    .line 604
    move-result-object v2

    .line 605
    check-cast v2, Landroid/widget/ImageView;

    .line 606
    .line 607
    invoke-virtual {v2, v1}, Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 608
    .line 609
    .line 610
    iget-object v1, v0, Lvsq;->d:Labfx;

    .line 611
    .line 612
    iget-object v1, v1, Labfx;->f:Ljava/lang/String;

    .line 613
    .line 614
    invoke-virtual {v2, v1}, Landroid/widget/ImageView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 615
    .line 616
    .line 617
    new-instance v1, Looy;

    .line 618
    .line 619
    const/16 v5, 0x13

    .line 620
    .line 621
    invoke-direct {v1, v0, v3, v5}, Looy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 622
    .line 623
    .line 624
    invoke-virtual {v2, v1}, Landroid/widget/ImageView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 625
    .line 626
    .line 627
    invoke-virtual {v3, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 628
    .line 629
    .line 630
    :cond_8
    return-void

    .line 631
    :cond_9
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 632
    .line 633
    const-string v1, "Number of ratings must be between 2 and 7."

    .line 634
    .line 635
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 636
    .line 637
    .line 638
    throw v0
.end method
