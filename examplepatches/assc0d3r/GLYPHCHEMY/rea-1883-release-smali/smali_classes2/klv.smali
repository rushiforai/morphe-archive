.class public final synthetic Lklv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lkkp;


# instance fields
.field public final synthetic a:Lkmb;

.field public final synthetic b:J

.field public final synthetic c:Ljava/lang/String;

.field public final synthetic d:Ljava/lang/String;


# direct methods
.method public synthetic constructor <init>(Lkmb;JLjava/lang/String;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lklv;->a:Lkmb;

    .line 5
    .line 6
    iput-wide p2, p0, Lklv;->b:J

    .line 7
    .line 8
    iput-object p4, p0, Lklv;->c:Ljava/lang/String;

    .line 9
    .line 10
    iput-object p5, p0, Lklv;->d:Ljava/lang/String;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a(Lacnx;)V
    .locals 9

    .line 1
    iget v0, p1, Lacnx;->b:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    if-ne v0, v1, :cond_0

    .line 5
    .line 6
    sget-object p0, Lkmb;->l:Lxhg;

    .line 7
    .line 8
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Lxhd;

    .line 13
    .line 14
    const/16 p1, 0x3c8

    .line 15
    .line 16
    const-string v0, "TranslateUiExtension.java"

    .line 17
    .line 18
    const-string v1, "com/google/android/apps/inputmethod/libs/translate/TranslateUiExtension"

    .line 19
    .line 20
    const-string v2, "translateAsync"

    .line 21
    .line 22
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Lxhd;

    .line 27
    .line 28
    const-string p1, "Bad translate request."

    .line 29
    .line 30
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    return-void

    .line 34
    :cond_0
    iget-object v1, p0, Lklv;->a:Lkmb;

    .line 35
    .line 36
    iget-object v2, v1, Lkmb;->v:Lklb;

    .line 37
    .line 38
    const/4 v3, 0x0

    .line 39
    if-eqz v2, :cond_2

    .line 40
    .line 41
    const/4 v4, 0x1

    .line 42
    if-ne v0, v4, :cond_1

    .line 43
    .line 44
    move v4, v3

    .line 45
    :cond_1
    invoke-virtual {v2, v4}, Lklb;->e(Z)V

    .line 46
    .line 47
    .line 48
    :cond_2
    iget-wide v4, p0, Lklv;->b:J

    .line 49
    .line 50
    iget-object v0, v1, Lkmb;->B:Luyw;

    .line 51
    .line 52
    iget-wide v6, v0, Luyw;->a:J

    .line 53
    .line 54
    cmp-long v2, v6, v4

    .line 55
    .line 56
    if-gtz v2, :cond_7

    .line 57
    .line 58
    iget-object v2, p0, Lklv;->c:Ljava/lang/String;

    .line 59
    .line 60
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 61
    .line 62
    .line 63
    move-result v6

    .line 64
    if-nez v6, :cond_7

    .line 65
    .line 66
    iget-wide v6, v0, Luyw;->a:J

    .line 67
    .line 68
    cmp-long v6, v6, v4

    .line 69
    .line 70
    if-gez v6, :cond_3

    .line 71
    .line 72
    iput-wide v4, v0, Luyw;->a:J

    .line 73
    .line 74
    :cond_3
    iget-object v0, p1, Lacnx;->c:Ljava/lang/Object;

    .line 75
    .line 76
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 77
    .line 78
    .line 79
    move-result v0

    .line 80
    if-eqz v0, :cond_4

    .line 81
    .line 82
    iput-object v2, v1, Lkmb;->s:Ljava/lang/CharSequence;

    .line 83
    .line 84
    goto :goto_1

    .line 85
    :cond_4
    iget-object p0, p0, Lklv;->d:Ljava/lang/String;

    .line 86
    .line 87
    invoke-virtual {v2, p0}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    .line 88
    .line 89
    .line 90
    move-result v0

    .line 91
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 92
    .line 93
    .line 94
    move-result p0

    .line 95
    add-int/2addr p0, v0

    .line 96
    new-instance v4, Landroid/text/SpannableStringBuilder;

    .line 97
    .line 98
    invoke-direct {v4}, Landroid/text/SpannableStringBuilder;-><init>()V

    .line 99
    .line 100
    .line 101
    const-string v5, ""

    .line 102
    .line 103
    if-lez v0, :cond_5

    .line 104
    .line 105
    invoke-virtual {v2, v3, v0}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 106
    .line 107
    .line 108
    move-result-object v0

    .line 109
    goto :goto_0

    .line 110
    :cond_5
    move-object v0, v5

    .line 111
    :goto_0
    invoke-virtual {v4, v0}, Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 112
    .line 113
    .line 114
    iget-object v0, p1, Lacnx;->c:Ljava/lang/Object;

    .line 115
    .line 116
    new-instance v6, Landroid/text/style/LocaleSpan;

    .line 117
    .line 118
    new-instance v7, Ljava/util/Locale;

    .line 119
    .line 120
    iget-object v8, v1, Lkmb;->q:Lklq;

    .line 121
    .line 122
    iget-object v8, v8, Lklq;->c:Lklp;

    .line 123
    .line 124
    iget-object v8, v8, Lkln;->d:Ljava/lang/String;

    .line 125
    .line 126
    invoke-direct {v7, v8}, Ljava/util/Locale;-><init>(Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    invoke-direct {v6, v7}, Landroid/text/style/LocaleSpan;-><init>(Ljava/util/Locale;)V

    .line 130
    .line 131
    .line 132
    invoke-static {v0}, Landroid/text/SpannableString;->valueOf(Ljava/lang/CharSequence;)Landroid/text/SpannableString;

    .line 133
    .line 134
    .line 135
    move-result-object v0

    .line 136
    invoke-virtual {v0}, Landroid/text/SpannableString;->length()I

    .line 137
    .line 138
    .line 139
    move-result v7

    .line 140
    const/16 v8, 0x11

    .line 141
    .line 142
    invoke-virtual {v0, v6, v3, v7, v8}, Landroid/text/SpannableString;->setSpan(Ljava/lang/Object;III)V

    .line 143
    .line 144
    .line 145
    new-instance v6, Landroid/text/SpannableString;

    .line 146
    .line 147
    invoke-direct {v6, v0}, Landroid/text/SpannableString;-><init>(Ljava/lang/CharSequence;)V

    .line 148
    .line 149
    .line 150
    invoke-virtual {v4, v6}, Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 151
    .line 152
    .line 153
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 154
    .line 155
    .line 156
    move-result v0

    .line 157
    if-ge p0, v0, :cond_6

    .line 158
    .line 159
    invoke-virtual {v2, p0}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 160
    .line 161
    .line 162
    move-result-object v5

    .line 163
    :cond_6
    invoke-virtual {v4, v5}, Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 164
    .line 165
    .line 166
    sget-object p0, Lkmb;->m:Landroid/text/style/UnderlineSpan;

    .line 167
    .line 168
    invoke-virtual {v4}, Landroid/text/SpannableStringBuilder;->length()I

    .line 169
    .line 170
    .line 171
    move-result v0

    .line 172
    const/16 v2, 0x111

    .line 173
    .line 174
    invoke-virtual {v4, p0, v3, v0, v2}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 175
    .line 176
    .line 177
    new-instance p0, Landroid/text/SpannableString;

    .line 178
    .line 179
    invoke-direct {p0, v4}, Landroid/text/SpannableString;-><init>(Ljava/lang/CharSequence;)V

    .line 180
    .line 181
    .line 182
    iput-object p0, v1, Lkmb;->s:Ljava/lang/CharSequence;

    .line 183
    .line 184
    :goto_1
    iget-object p0, v1, Lkmb;->s:Ljava/lang/CharSequence;

    .line 185
    .line 186
    invoke-virtual {v1, p0}, Lkmb;->al(Ljava/lang/CharSequence;)V

    .line 187
    .line 188
    .line 189
    iget-object p0, p1, Lacnx;->a:Ljava/lang/Object;

    .line 190
    .line 191
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 192
    .line 193
    .line 194
    move-result p1

    .line 195
    if-nez p1, :cond_7

    .line 196
    .line 197
    invoke-interface {p0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    check-cast p0, Ljava/lang/String;

    .line 202
    .line 203
    invoke-virtual {v1, p0}, Lkmb;->aj(Ljava/lang/String;)V

    .line 204
    .line 205
    .line 206
    :cond_7
    return-void
.end method
