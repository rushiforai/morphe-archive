.class public Lcom/caverock/androidsvg/SVGImageView;
.super Landroid/widget/ImageView;
.source "PG"


# instance fields
.field protected a:F

.field protected b:Lfuc;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 0

    .line 9
    invoke-direct {p0, p1}, Landroid/widget/ImageView;-><init>(Landroid/content/Context;)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, p1, p2, v0}, Landroid/widget/ImageView;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    .line 3
    .line 4
    .line 5
    invoke-virtual {p0, p2, v0}, Lcom/caverock/androidsvg/SVGImageView;->a(Landroid/util/AttributeSet;I)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V
    .locals 0

    .line 10
    invoke-direct {p0, p1, p2, p3}, Landroid/widget/ImageView;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    .line 11
    invoke-virtual {p0, p2, p3}, Lcom/caverock/androidsvg/SVGImageView;->a(Landroid/util/AttributeSet;I)V

    return-void
.end method


# virtual methods
.method protected final a(Landroid/util/AttributeSet;I)V
    .locals 5

    .line 1
    invoke-virtual {p0}, Lcom/caverock/androidsvg/SVGImageView;->isInEditMode()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_5

    .line 6
    .line 7
    invoke-virtual {p0}, Lcom/caverock/androidsvg/SVGImageView;->getContext()Landroid/content/Context;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {v0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sget-object v1, Leic;->a:[I

    .line 16
    .line 17
    const/4 v2, 0x0

    .line 18
    invoke-virtual {v0, p1, v1, p2, v2}, Landroid/content/res/Resources$Theme;->obtainStyledAttributes(Landroid/util/AttributeSet;[III)Landroid/content/res/TypedArray;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    const/4 p2, 0x2

    .line 23
    const/4 v0, -0x1

    .line 24
    :try_start_0
    invoke-virtual {p1, p2, v0}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 25
    .line 26
    .line 27
    move-result p2

    .line 28
    const/4 v1, 0x4

    .line 29
    invoke-virtual {p1, v1, v0}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    if-ne p2, v0, :cond_0

    .line 34
    .line 35
    if-eq v1, v0, :cond_2

    .line 36
    .line 37
    move p2, v0

    .line 38
    :cond_0
    new-instance v3, Lfuc;

    .line 39
    .line 40
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 41
    .line 42
    .line 43
    iput-object v3, p0, Lcom/caverock/androidsvg/SVGImageView;->b:Lfuc;

    .line 44
    .line 45
    if-eq p2, v0, :cond_1

    .line 46
    .line 47
    invoke-virtual {p0}, Lcom/caverock/androidsvg/SVGImageView;->getContext()Landroid/content/Context;

    .line 48
    .line 49
    .line 50
    move-result-object v4

    .line 51
    invoke-virtual {v4, p2}, Landroid/content/Context;->getColor(I)I

    .line 52
    .line 53
    .line 54
    move-result p2

    .line 55
    new-instance v4, Leig;

    .line 56
    .line 57
    invoke-direct {v4, p2}, Leig;-><init>(I)V

    .line 58
    .line 59
    .line 60
    iput-object v4, v3, Lfuc;->a:Ljava/lang/Object;

    .line 61
    .line 62
    :cond_1
    if-eq v1, v0, :cond_2

    .line 63
    .line 64
    iget-object p2, p0, Lcom/caverock/androidsvg/SVGImageView;->b:Lfuc;

    .line 65
    .line 66
    invoke-virtual {p0}, Lcom/caverock/androidsvg/SVGImageView;->getContext()Landroid/content/Context;

    .line 67
    .line 68
    .line 69
    move-result-object v3

    .line 70
    invoke-virtual {v3, v1}, Landroid/content/Context;->getColor(I)I

    .line 71
    .line 72
    .line 73
    move-result v1

    .line 74
    new-instance v3, Leig;

    .line 75
    .line 76
    invoke-direct {v3, v1}, Leig;-><init>(I)V

    .line 77
    .line 78
    .line 79
    iput-object v3, p2, Lfuc;->b:Ljava/lang/Object;

    .line 80
    .line 81
    :cond_2
    const/4 p2, 0x3

    .line 82
    const/high16 v1, -0x40800000    # -1.0f

    .line 83
    .line 84
    invoke-virtual {p1, p2, v1}, Landroid/content/res/TypedArray;->getFloat(IF)F

    .line 85
    .line 86
    .line 87
    move-result p2

    .line 88
    iput p2, p0, Lcom/caverock/androidsvg/SVGImageView;->a:F

    .line 89
    .line 90
    const/4 p2, 0x1

    .line 91
    invoke-virtual {p1, p2, v0}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 92
    .line 93
    .line 94
    move-result v1

    .line 95
    if-eq v1, v0, :cond_3

    .line 96
    .line 97
    new-instance v0, Leku;

    .line 98
    .line 99
    invoke-direct {v0, p0}, Leku;-><init>(Lcom/caverock/androidsvg/SVGImageView;)V

    .line 100
    .line 101
    .line 102
    iget-object v3, p0, Lcom/caverock/androidsvg/SVGImageView;->b:Lfuc;

    .line 103
    .line 104
    iput-object v3, v0, Leks;->b:Lfuc;

    .line 105
    .line 106
    iget p0, p0, Lcom/caverock/androidsvg/SVGImageView;->a:F

    .line 107
    .line 108
    iput p0, v0, Leks;->a:F

    .line 109
    .line 110
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    new-array p2, p2, [Ljava/lang/Integer;

    .line 115
    .line 116
    aput-object p0, p2, v2

    .line 117
    .line 118
    invoke-virtual {v0, p2}, Leku;->execute([Ljava/lang/Object;)Landroid/os/AsyncTask;

    .line 119
    .line 120
    .line 121
    goto :goto_0

    .line 122
    :cond_3
    invoke-virtual {p1, p2}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 123
    .line 124
    .line 125
    move-result-object v0

    .line 126
    if-eqz v0, :cond_4

    .line 127
    .line 128
    invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 129
    .line 130
    .line 131
    move-result-object v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 132
    :try_start_1
    invoke-virtual {p0}, Lcom/caverock/androidsvg/SVGImageView;->getContext()Landroid/content/Context;

    .line 133
    .line 134
    .line 135
    move-result-object v3

    .line 136
    invoke-virtual {v3}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 137
    .line 138
    .line 139
    move-result-object v3

    .line 140
    invoke-virtual {v3, v1}, Landroid/content/ContentResolver;->openInputStream(Landroid/net/Uri;)Ljava/io/InputStream;

    .line 141
    .line 142
    .line 143
    move-result-object v0
    :try_end_1
    .catch Ljava/io/FileNotFoundException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 144
    :try_start_2
    new-instance v1, Lekv;

    .line 145
    .line 146
    invoke-direct {v1, p0}, Lekv;-><init>(Lcom/caverock/androidsvg/SVGImageView;)V

    .line 147
    .line 148
    .line 149
    iget-object v3, p0, Lcom/caverock/androidsvg/SVGImageView;->b:Lfuc;

    .line 150
    .line 151
    iput-object v3, v1, Leks;->b:Lfuc;

    .line 152
    .line 153
    iget p0, p0, Lcom/caverock/androidsvg/SVGImageView;->a:F

    .line 154
    .line 155
    iput p0, v1, Leks;->a:F

    .line 156
    .line 157
    new-array p0, p2, [Ljava/io/InputStream;

    .line 158
    .line 159
    aput-object v0, p0, v2

    .line 160
    .line 161
    invoke-virtual {v1, p0}, Lekv;->execute([Ljava/lang/Object;)Landroid/os/AsyncTask;

    .line 162
    .line 163
    .line 164
    goto :goto_0

    .line 165
    :catch_0
    new-instance p2, Lekt;

    .line 166
    .line 167
    invoke-direct {p2, p0}, Lekt;-><init>(Lcom/caverock/androidsvg/SVGImageView;)V

    .line 168
    .line 169
    .line 170
    iget-object v1, p0, Lcom/caverock/androidsvg/SVGImageView;->b:Lfuc;

    .line 171
    .line 172
    iput-object v1, p2, Leks;->b:Lfuc;

    .line 173
    .line 174
    iget p0, p0, Lcom/caverock/androidsvg/SVGImageView;->a:F

    .line 175
    .line 176
    iput p0, p2, Leks;->a:F

    .line 177
    .line 178
    filled-new-array {v0}, [Ljava/lang/String;

    .line 179
    .line 180
    .line 181
    move-result-object p0

    .line 182
    invoke-virtual {p2, p0}, Lekt;->execute([Ljava/lang/Object;)Landroid/os/AsyncTask;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 183
    .line 184
    .line 185
    :cond_4
    :goto_0
    invoke-virtual {p1}, Landroid/content/res/TypedArray;->recycle()V

    .line 186
    .line 187
    .line 188
    :cond_5
    return-void

    .line 189
    :catchall_0
    move-exception p0

    .line 190
    invoke-virtual {p1}, Landroid/content/res/TypedArray;->recycle()V

    .line 191
    .line 192
    .line 193
    throw p0
.end method
