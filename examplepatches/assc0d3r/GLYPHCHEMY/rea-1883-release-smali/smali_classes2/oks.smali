.class public final Loks;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lokt;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Loks;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Landroid/inputmethodservice/InputMethodService;)Landroid/view/View;
    .locals 2

    .line 1
    iget p0, p0, Loks;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const/4 v1, 0x1

    .line 5
    if-eqz p0, :cond_1

    .line 6
    .line 7
    invoke-virtual {p1}, Landroid/inputmethodservice/InputMethodService;->getLayoutInflater()Landroid/view/LayoutInflater;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-static {p1}, Lpjh;->y(Landroid/content/Context;)Landroid/content/Context;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    invoke-virtual {p0, p1}, Landroid/view/LayoutInflater;->cloneInContext(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    sget-object p1, Loku;->b:Lomh;

    .line 20
    .line 21
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    check-cast p1, Ljava/lang/Boolean;

    .line 26
    .line 27
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    if-eq v1, p1, :cond_0

    .line 32
    .line 33
    const p1, 0x7f0e0092

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    const p1, 0x7f0e0093

    .line 38
    .line 39
    .line 40
    :goto_0
    invoke-virtual {p0, p1, v0}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    goto :goto_2

    .line 45
    :cond_1
    invoke-virtual {p1}, Landroid/inputmethodservice/InputMethodService;->getLayoutInflater()Landroid/view/LayoutInflater;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    invoke-static {p1}, Lpjh;->y(Landroid/content/Context;)Landroid/content/Context;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    invoke-virtual {p0, p1}, Landroid/view/LayoutInflater;->cloneInContext(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    sget-object p1, Loku;->b:Lomh;

    .line 58
    .line 59
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object p1

    .line 63
    check-cast p1, Ljava/lang/Boolean;

    .line 64
    .line 65
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 66
    .line 67
    .line 68
    move-result p1

    .line 69
    if-eq v1, p1, :cond_2

    .line 70
    .line 71
    const p1, 0x7f0e00b4

    .line 72
    .line 73
    .line 74
    goto :goto_1

    .line 75
    :cond_2
    const p1, 0x7f0e00b5

    .line 76
    .line 77
    .line 78
    :goto_1
    invoke-virtual {p0, p1, v0}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    :goto_2
    return-object p0
.end method

.method public final b(Landroid/view/View;Landroid/inputmethodservice/InputMethodService;Landroid/view/inputmethod/EditorInfo;)V
    .locals 5

    .line 1
    iget p0, p0, Loks;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const/high16 v1, 0x20000000

    .line 5
    .line 6
    const/16 v2, 0x8

    .line 7
    .line 8
    const/4 v3, 0x1

    .line 9
    const/4 v4, 0x0

    .line 10
    if-eqz p0, :cond_4

    .line 11
    .line 12
    instance-of p0, p1, Lcom/google/android/libraries/inputmethod/extracttextview/ExtractTextLayout;

    .line 13
    .line 14
    if-eqz p0, :cond_9

    .line 15
    .line 16
    check-cast p1, Lcom/google/android/libraries/inputmethod/extracttextview/ExtractTextLayout;

    .line 17
    .line 18
    invoke-virtual {p2}, Landroid/inputmethodservice/InputMethodService;->isExtractViewShown()Z

    .line 19
    .line 20
    .line 21
    move-result p0

    .line 22
    if-eqz p0, :cond_9

    .line 23
    .line 24
    iget-object p0, p1, Lcom/google/android/libraries/inputmethod/extracttextview/ExtractTextLayout;->b:Landroid/view/View;

    .line 25
    .line 26
    if-eqz p0, :cond_9

    .line 27
    .line 28
    iget-object p0, p3, Landroid/view/inputmethod/EditorInfo;->actionLabel:Ljava/lang/CharSequence;

    .line 29
    .line 30
    if-nez p0, :cond_1

    .line 31
    .line 32
    iget p0, p3, Landroid/view/inputmethod/EditorInfo;->imeOptions:I

    .line 33
    .line 34
    and-int/lit16 p0, p0, 0xff

    .line 35
    .line 36
    if-eq p0, v3, :cond_0

    .line 37
    .line 38
    iget p0, p3, Landroid/view/inputmethod/EditorInfo;->imeOptions:I

    .line 39
    .line 40
    and-int/2addr p0, v1

    .line 41
    if-nez p0, :cond_0

    .line 42
    .line 43
    iget p0, p3, Landroid/view/inputmethod/EditorInfo;->inputType:I

    .line 44
    .line 45
    if-nez p0, :cond_1

    .line 46
    .line 47
    :cond_0
    iget-object p0, p1, Lcom/google/android/libraries/inputmethod/extracttextview/ExtractTextLayout;->b:Landroid/view/View;

    .line 48
    .line 49
    invoke-virtual {p0, v2}, Landroid/view/View;->setVisibility(I)V

    .line 50
    .line 51
    .line 52
    iget-object p0, p1, Lcom/google/android/libraries/inputmethod/extracttextview/ExtractTextLayout;->a:Landroid/widget/Button;

    .line 53
    .line 54
    if-eqz p0, :cond_9

    .line 55
    .line 56
    invoke-virtual {p0, v0}, Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 57
    .line 58
    .line 59
    return-void

    .line 60
    :cond_1
    iget-object p0, p1, Lcom/google/android/libraries/inputmethod/extracttextview/ExtractTextLayout;->b:Landroid/view/View;

    .line 61
    .line 62
    invoke-virtual {p0, v4}, Landroid/view/View;->setVisibility(I)V

    .line 63
    .line 64
    .line 65
    iget-object p0, p1, Lcom/google/android/libraries/inputmethod/extracttextview/ExtractTextLayout;->a:Landroid/widget/Button;

    .line 66
    .line 67
    if-eqz p0, :cond_9

    .line 68
    .line 69
    iget-object p0, p3, Landroid/view/inputmethod/EditorInfo;->actionLabel:Ljava/lang/CharSequence;

    .line 70
    .line 71
    if-eqz p0, :cond_2

    .line 72
    .line 73
    iget-object p0, p1, Lcom/google/android/libraries/inputmethod/extracttextview/ExtractTextLayout;->a:Landroid/widget/Button;

    .line 74
    .line 75
    iget-object p3, p3, Landroid/view/inputmethod/EditorInfo;->actionLabel:Ljava/lang/CharSequence;

    .line 76
    .line 77
    invoke-virtual {p0, p3}, Landroid/widget/Button;->setText(Ljava/lang/CharSequence;)V

    .line 78
    .line 79
    .line 80
    goto :goto_0

    .line 81
    :cond_2
    iget-object p0, p1, Lcom/google/android/libraries/inputmethod/extracttextview/ExtractTextLayout;->a:Landroid/widget/Button;

    .line 82
    .line 83
    iget p3, p3, Landroid/view/inputmethod/EditorInfo;->imeOptions:I

    .line 84
    .line 85
    invoke-virtual {p2, p3}, Landroid/inputmethodservice/InputMethodService;->getTextForImeAction(I)Ljava/lang/CharSequence;

    .line 86
    .line 87
    .line 88
    move-result-object p3

    .line 89
    invoke-virtual {p0, p3}, Landroid/widget/Button;->setText(Ljava/lang/CharSequence;)V

    .line 90
    .line 91
    .line 92
    :goto_0
    iget-object p0, p1, Lcom/google/android/libraries/inputmethod/extracttextview/ExtractTextLayout;->a:Landroid/widget/Button;

    .line 93
    .line 94
    iget-object p3, p1, Lcom/google/android/libraries/inputmethod/extracttextview/ExtractTextLayout;->c:Landroid/view/View$OnClickListener;

    .line 95
    .line 96
    if-nez p3, :cond_3

    .line 97
    .line 98
    new-instance p3, Lokr;

    .line 99
    .line 100
    invoke-direct {p3, p2, v4}, Lokr;-><init>(Ljava/lang/Object;I)V

    .line 101
    .line 102
    .line 103
    iput-object p3, p1, Lcom/google/android/libraries/inputmethod/extracttextview/ExtractTextLayout;->c:Landroid/view/View$OnClickListener;

    .line 104
    .line 105
    :cond_3
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/extracttextview/ExtractTextLayout;->c:Landroid/view/View$OnClickListener;

    .line 106
    .line 107
    invoke-virtual {p0, p1}, Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 108
    .line 109
    .line 110
    goto :goto_2

    .line 111
    :cond_4
    instance-of p0, p1, Lcom/google/android/libraries/inputmethod/extracttextview/EmojiExtractTextLayout;

    .line 112
    .line 113
    if-eqz p0, :cond_9

    .line 114
    .line 115
    check-cast p1, Lcom/google/android/libraries/inputmethod/extracttextview/EmojiExtractTextLayout;

    .line 116
    .line 117
    invoke-virtual {p2}, Landroid/inputmethodservice/InputMethodService;->isExtractViewShown()Z

    .line 118
    .line 119
    .line 120
    move-result p0

    .line 121
    if-eqz p0, :cond_9

    .line 122
    .line 123
    iget-object p0, p1, Lcom/google/android/libraries/inputmethod/extracttextview/EmojiExtractTextLayout;->b:Landroid/view/ViewGroup;

    .line 124
    .line 125
    if-eqz p0, :cond_9

    .line 126
    .line 127
    iget-object p0, p3, Landroid/view/inputmethod/EditorInfo;->actionLabel:Ljava/lang/CharSequence;

    .line 128
    .line 129
    if-nez p0, :cond_6

    .line 130
    .line 131
    iget p0, p3, Landroid/view/inputmethod/EditorInfo;->imeOptions:I

    .line 132
    .line 133
    and-int/lit16 p0, p0, 0xff

    .line 134
    .line 135
    if-eq p0, v3, :cond_5

    .line 136
    .line 137
    iget p0, p3, Landroid/view/inputmethod/EditorInfo;->imeOptions:I

    .line 138
    .line 139
    and-int/2addr p0, v1

    .line 140
    if-nez p0, :cond_5

    .line 141
    .line 142
    iget p0, p3, Landroid/view/inputmethod/EditorInfo;->inputType:I

    .line 143
    .line 144
    if-nez p0, :cond_6

    .line 145
    .line 146
    :cond_5
    iget-object p0, p1, Lcom/google/android/libraries/inputmethod/extracttextview/EmojiExtractTextLayout;->b:Landroid/view/ViewGroup;

    .line 147
    .line 148
    invoke-virtual {p0, v2}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 149
    .line 150
    .line 151
    iget-object p0, p1, Lcom/google/android/libraries/inputmethod/extracttextview/EmojiExtractTextLayout;->a:Landroid/widget/Button;

    .line 152
    .line 153
    if-eqz p0, :cond_9

    .line 154
    .line 155
    invoke-virtual {p0, v0}, Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 156
    .line 157
    .line 158
    goto :goto_2

    .line 159
    :cond_6
    iget-object p0, p1, Lcom/google/android/libraries/inputmethod/extracttextview/EmojiExtractTextLayout;->b:Landroid/view/ViewGroup;

    .line 160
    .line 161
    invoke-virtual {p0, v4}, Landroid/view/ViewGroup;->setVisibility(I)V

    .line 162
    .line 163
    .line 164
    iget-object p0, p1, Lcom/google/android/libraries/inputmethod/extracttextview/EmojiExtractTextLayout;->a:Landroid/widget/Button;

    .line 165
    .line 166
    if-eqz p0, :cond_9

    .line 167
    .line 168
    iget-object p0, p3, Landroid/view/inputmethod/EditorInfo;->actionLabel:Ljava/lang/CharSequence;

    .line 169
    .line 170
    if-eqz p0, :cond_7

    .line 171
    .line 172
    iget-object p0, p1, Lcom/google/android/libraries/inputmethod/extracttextview/EmojiExtractTextLayout;->a:Landroid/widget/Button;

    .line 173
    .line 174
    iget-object p3, p3, Landroid/view/inputmethod/EditorInfo;->actionLabel:Ljava/lang/CharSequence;

    .line 175
    .line 176
    invoke-virtual {p0, p3}, Landroid/widget/Button;->setText(Ljava/lang/CharSequence;)V

    .line 177
    .line 178
    .line 179
    goto :goto_1

    .line 180
    :cond_7
    iget-object p0, p1, Lcom/google/android/libraries/inputmethod/extracttextview/EmojiExtractTextLayout;->a:Landroid/widget/Button;

    .line 181
    .line 182
    iget p3, p3, Landroid/view/inputmethod/EditorInfo;->imeOptions:I

    .line 183
    .line 184
    invoke-virtual {p2, p3}, Landroid/inputmethodservice/InputMethodService;->getTextForImeAction(I)Ljava/lang/CharSequence;

    .line 185
    .line 186
    .line 187
    move-result-object p3

    .line 188
    invoke-virtual {p0, p3}, Landroid/widget/Button;->setText(Ljava/lang/CharSequence;)V

    .line 189
    .line 190
    .line 191
    :goto_1
    iget-object p0, p1, Lcom/google/android/libraries/inputmethod/extracttextview/EmojiExtractTextLayout;->a:Landroid/widget/Button;

    .line 192
    .line 193
    iget-object p3, p1, Lcom/google/android/libraries/inputmethod/extracttextview/EmojiExtractTextLayout;->c:Landroid/view/View$OnClickListener;

    .line 194
    .line 195
    if-nez p3, :cond_8

    .line 196
    .line 197
    new-instance p3, Lokr;

    .line 198
    .line 199
    invoke-direct {p3, p2, v3}, Lokr;-><init>(Ljava/lang/Object;I)V

    .line 200
    .line 201
    .line 202
    iput-object p3, p1, Lcom/google/android/libraries/inputmethod/extracttextview/EmojiExtractTextLayout;->c:Landroid/view/View$OnClickListener;

    .line 203
    .line 204
    :cond_8
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/extracttextview/EmojiExtractTextLayout;->c:Landroid/view/View$OnClickListener;

    .line 205
    .line 206
    invoke-virtual {p0, p1}, Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 207
    .line 208
    .line 209
    :cond_9
    :goto_2
    return-void
.end method
