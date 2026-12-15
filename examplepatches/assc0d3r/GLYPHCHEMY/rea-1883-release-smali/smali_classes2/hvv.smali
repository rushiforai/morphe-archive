.class public final synthetic Lhvv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/CharSequence;ILcom/google/android/libraries/inputmethod/widgets/text/SnippetTextView;I)V
    .locals 0

    .line 16
    iput p4, p0, Lhvv;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lhvv;->c:Ljava/lang/Object;

    iput p2, p0, Lhvv;->a:I

    iput-object p3, p0, Lhvv;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Lacxw;II)V
    .locals 0

    .line 15
    iput p4, p0, Lhvv;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lhvv;->b:Ljava/lang/Object;

    iput-object p2, p0, Lhvv;->c:Ljava/lang/Object;

    iput p3, p0, Lhvv;->a:I

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    iput p3, p0, Lhvv;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string p3, "UPDATE workspec SET next_schedule_time_override=9223372036854775807 WHERE (id=? AND next_schedule_time_override_generation=?)"

    .line 7
    .line 8
    iput-object p3, p0, Lhvv;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p1, p0, Lhvv;->c:Ljava/lang/Object;

    .line 11
    .line 12
    iput p2, p0, Lhvv;->a:I

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 5

    .line 1
    iget v0, p0, Lhvv;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const-string v2, "holder"

    .line 5
    .line 6
    if-eqz v0, :cond_5

    .line 7
    .line 8
    const/4 v3, 0x2

    .line 9
    const/4 v4, 0x1

    .line 10
    if-eq v0, v4, :cond_3

    .line 11
    .line 12
    if-eq v0, v3, :cond_1

    .line 13
    .line 14
    const/4 v1, 0x3

    .line 15
    if-eq v0, v1, :cond_0

    .line 16
    .line 17
    check-cast p1, Ljava/lang/Integer;

    .line 18
    .line 19
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 20
    .line 21
    .line 22
    move-result p1

    .line 23
    iget-object v0, p0, Lhvv;->b:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast v0, Lcom/google/android/libraries/inputmethod/widgets/text/SnippetTextView;

    .line 26
    .line 27
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/text/SnippetTextView;->getPaint()Landroid/text/TextPaint;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    iget v1, p0, Lhvv;->a:I

    .line 32
    .line 33
    iget-object p0, p0, Lhvv;->c:Ljava/lang/Object;

    .line 34
    .line 35
    invoke-static {p0, p1, v1, v0}, Landroid/text/Layout;->getDesiredWidth(Ljava/lang/CharSequence;IILandroid/text/TextPaint;)F

    .line 36
    .line 37
    .line 38
    move-result p0

    .line 39
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    return-object p0

    .line 44
    :cond_0
    check-cast p1, Ljava/lang/Integer;

    .line 45
    .line 46
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 47
    .line 48
    .line 49
    move-result p1

    .line 50
    iget-object v0, p0, Lhvv;->b:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast v0, Lcom/google/android/libraries/inputmethod/widgets/text/SnippetTextView;

    .line 53
    .line 54
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/text/SnippetTextView;->getPaint()Landroid/text/TextPaint;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    iget v1, p0, Lhvv;->a:I

    .line 59
    .line 60
    iget-object p0, p0, Lhvv;->c:Ljava/lang/Object;

    .line 61
    .line 62
    invoke-static {p0, v1, p1, v0}, Landroid/text/Layout;->getDesiredWidth(Ljava/lang/CharSequence;IILandroid/text/TextPaint;)F

    .line 63
    .line 64
    .line 65
    move-result p0

    .line 66
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    goto :goto_0

    .line 71
    :cond_1
    check-cast p1, Ltqv;

    .line 72
    .line 73
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    iget-object v0, p0, Lhvv;->b:Ljava/lang/Object;

    .line 77
    .line 78
    check-cast v0, Lrnr;

    .line 79
    .line 80
    iget-object v2, v0, Lrnr;->d:Ltqv;

    .line 81
    .line 82
    if-eqz v2, :cond_2

    .line 83
    .line 84
    invoke-virtual {v2, v1}, Ltqv;->e(Lacxh;)V

    .line 85
    .line 86
    .line 87
    :cond_2
    iget v1, p0, Lhvv;->a:I

    .line 88
    .line 89
    iget-object p0, p0, Lhvv;->c:Ljava/lang/Object;

    .line 90
    .line 91
    iput-object p1, v0, Lrnr;->d:Ltqv;

    .line 92
    .line 93
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    invoke-interface {p0, p1, v0}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    sget-object p0, Lactx;->a:Lactx;

    .line 101
    .line 102
    goto :goto_0

    .line 103
    :cond_3
    check-cast p1, Lclq;

    .line 104
    .line 105
    iget v0, p0, Lhvv;->a:I

    .line 106
    .line 107
    iget-object v1, p0, Lhvv;->c:Ljava/lang/Object;

    .line 108
    .line 109
    if-nez p1, :cond_4

    .line 110
    .line 111
    const-string v2, "_connection"

    .line 112
    .line 113
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 114
    .line 115
    .line 116
    :cond_4
    iget-object p0, p0, Lhvv;->b:Ljava/lang/Object;

    .line 117
    .line 118
    check-cast p0, Ljava/lang/String;

    .line 119
    .line 120
    invoke-virtual {p1, p0}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    :try_start_0
    check-cast v1, Ljava/lang/String;

    .line 125
    .line 126
    invoke-interface {p0, v4, v1}, Lckx;->j(ILjava/lang/String;)V

    .line 127
    .line 128
    .line 129
    int-to-long v0, v0

    .line 130
    invoke-interface {p0, v3, v0, v1}, Lckx;->h(IJ)V

    .line 131
    .line 132
    .line 133
    invoke-interface {p0}, Lckx;->m()Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 134
    .line 135
    .line 136
    invoke-interface {p0}, Lckx;->close()V

    .line 137
    .line 138
    .line 139
    sget-object p0, Lactx;->a:Lactx;

    .line 140
    .line 141
    goto :goto_0

    .line 142
    :catchall_0
    move-exception p1

    .line 143
    invoke-interface {p0}, Lckx;->close()V

    .line 144
    .line 145
    .line 146
    throw p1

    .line 147
    :cond_5
    check-cast p1, Ltqv;

    .line 148
    .line 149
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 150
    .line 151
    .line 152
    iget-object v0, p0, Lhvv;->b:Ljava/lang/Object;

    .line 153
    .line 154
    check-cast v0, Lhvx;

    .line 155
    .line 156
    iget-object v2, v0, Lhvx;->d:Ltqv;

    .line 157
    .line 158
    if-eqz v2, :cond_6

    .line 159
    .line 160
    invoke-virtual {v2, v1}, Ltqv;->e(Lacxh;)V

    .line 161
    .line 162
    .line 163
    :cond_6
    iget v1, p0, Lhvv;->a:I

    .line 164
    .line 165
    iget-object p0, p0, Lhvv;->c:Ljava/lang/Object;

    .line 166
    .line 167
    iput-object p1, v0, Lhvx;->d:Ltqv;

    .line 168
    .line 169
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 170
    .line 171
    .line 172
    move-result-object v0

    .line 173
    invoke-interface {p0, p1, v0}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 174
    .line 175
    .line 176
    sget-object p0, Lactx;->a:Lactx;

    .line 177
    .line 178
    :goto_0
    return-object p0
.end method
