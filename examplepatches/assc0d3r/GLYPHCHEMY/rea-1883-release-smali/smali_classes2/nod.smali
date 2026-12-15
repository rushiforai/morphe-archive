.class public final Lnod;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final s:Lj$/time/Duration;


# instance fields
.field public final a:Ljava/lang/String;

.field public final b:Z

.field public final c:I

.field public final d:Landroid/view/View;

.field public final e:I

.field public final f:I

.field public final g:Z

.field public final h:Ljava/lang/Runnable;

.field public final i:I

.field public final j:Z

.field public final k:Ljava/lang/Runnable;

.field public final l:Lj$/time/Duration;

.field public final m:Lj$/time/Duration;

.field public final n:Ljava/lang/Runnable;

.field public final o:Ljava/lang/Runnable;

.field public final p:Z

.field public final q:I

.field public final r:Lnoc;

.field private final t:I


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    sget-object v0, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 2
    .line 3
    sput-object v0, Lnod;->s:Lj$/time/Duration;

    .line 4
    .line 5
    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 2
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>(Ljava/lang/String;ZILandroid/view/View;IIIZLjava/lang/Runnable;IZLjava/lang/Runnable;Lj$/time/Duration;Lj$/time/Duration;Ljava/lang/Runnable;Ljava/lang/Runnable;ZILnoc;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnod;->a:Ljava/lang/String;

    iput-boolean p2, p0, Lnod;->b:Z

    iput p3, p0, Lnod;->c:I

    iput-object p4, p0, Lnod;->d:Landroid/view/View;

    iput p5, p0, Lnod;->e:I

    iput p6, p0, Lnod;->t:I

    iput p7, p0, Lnod;->f:I

    iput-boolean p8, p0, Lnod;->g:Z

    iput-object p9, p0, Lnod;->h:Ljava/lang/Runnable;

    iput p10, p0, Lnod;->i:I

    iput-boolean p11, p0, Lnod;->j:Z

    iput-object p12, p0, Lnod;->k:Ljava/lang/Runnable;

    iput-object p13, p0, Lnod;->l:Lj$/time/Duration;

    iput-object p14, p0, Lnod;->m:Lj$/time/Duration;

    iput-object p15, p0, Lnod;->n:Ljava/lang/Runnable;

    move-object/from16 p1, p16

    iput-object p1, p0, Lnod;->o:Ljava/lang/Runnable;

    move/from16 p1, p17

    iput-boolean p1, p0, Lnod;->p:Z

    move/from16 p1, p18

    iput p1, p0, Lnod;->q:I

    move-object/from16 p1, p19

    iput-object p1, p0, Lnod;->r:Lnoc;

    return-void
.end method

.method public static a()Lnob;
    .locals 3

    .line 1
    new-instance v0, Lnob;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string v1, ""

    .line 7
    .line 8
    iput-object v1, v0, Lnob;->a:Ljava/lang/String;

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-virtual {v0, v1}, Lnob;->f(Z)V

    .line 12
    .line 13
    .line 14
    const v2, 0x7f0e0837

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0, v2}, Lnob;->m(I)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v0, v1}, Lnob;->k(I)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0, v1}, Lnob;->l(I)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {v0, v1}, Lnob;->i(I)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v0, v1}, Lnob;->j(Z)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {v0, v1}, Lnob;->g(I)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v0, v1}, Lnob;->h(Z)V

    .line 36
    .line 37
    .line 38
    sget-object v2, Lnod;->s:Lj$/time/Duration;

    .line 39
    .line 40
    invoke-virtual {v0, v2}, Lnob;->d(Lj$/time/Duration;)V

    .line 41
    .line 42
    .line 43
    sget-object v2, Lnoc;->b:Lnoc;

    .line 44
    .line 45
    iput-object v2, v0, Lnob;->g:Lnoc;

    .line 46
    .line 47
    iget-short v2, v0, Lnob;->h:S

    .line 48
    .line 49
    or-int/lit16 v2, v2, 0x100

    .line 50
    .line 51
    int-to-short v2, v2

    .line 52
    iput-short v2, v0, Lnob;->h:S

    .line 53
    .line 54
    invoke-virtual {v0, v1}, Lnob;->c(Z)V

    .line 55
    .line 56
    .line 57
    const/4 v2, 0x0

    .line 58
    iput-object v2, v0, Lnob;->d:Lj$/time/Duration;

    .line 59
    .line 60
    invoke-virtual {v0, v1}, Lnob;->e(I)V

    .line 61
    .line 62
    .line 63
    return-object v0
.end method


# virtual methods
.method public final b(Landroid/content/Context;)Ljava/lang/CharSequence;
    .locals 0

    .line 1
    iget p0, p0, Lnod;->t:I

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p1, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-static {p0}, Landroid/text/Html;->fromHtml(Ljava/lang/String;)Landroid/text/Spanned;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const-string p0, ""

    .line 15
    .line 16
    :goto_0
    return-object p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, p0, :cond_6

    .line 3
    .line 4
    instance-of v1, p1, Lnod;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_5

    .line 8
    .line 9
    check-cast p1, Lnod;

    .line 10
    .line 11
    iget-object v1, p0, Lnod;->a:Ljava/lang/String;

    .line 12
    .line 13
    iget-object v3, p1, Lnod;->a:Ljava/lang/String;

    .line 14
    .line 15
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_5

    .line 20
    .line 21
    iget-boolean v1, p0, Lnod;->b:Z

    .line 22
    .line 23
    iget-boolean v3, p1, Lnod;->b:Z

    .line 24
    .line 25
    if-ne v1, v3, :cond_5

    .line 26
    .line 27
    iget v1, p0, Lnod;->c:I

    .line 28
    .line 29
    iget v3, p1, Lnod;->c:I

    .line 30
    .line 31
    if-ne v1, v3, :cond_5

    .line 32
    .line 33
    iget-object v1, p0, Lnod;->d:Landroid/view/View;

    .line 34
    .line 35
    iget-object v3, p1, Lnod;->d:Landroid/view/View;

    .line 36
    .line 37
    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 38
    .line 39
    .line 40
    move-result v1

    .line 41
    if-eqz v1, :cond_5

    .line 42
    .line 43
    iget v1, p0, Lnod;->e:I

    .line 44
    .line 45
    iget v3, p1, Lnod;->e:I

    .line 46
    .line 47
    if-ne v1, v3, :cond_5

    .line 48
    .line 49
    iget v1, p0, Lnod;->t:I

    .line 50
    .line 51
    iget v3, p1, Lnod;->t:I

    .line 52
    .line 53
    if-ne v1, v3, :cond_5

    .line 54
    .line 55
    iget v1, p0, Lnod;->f:I

    .line 56
    .line 57
    iget v3, p1, Lnod;->f:I

    .line 58
    .line 59
    if-ne v1, v3, :cond_5

    .line 60
    .line 61
    iget-boolean v1, p0, Lnod;->g:Z

    .line 62
    .line 63
    iget-boolean v3, p1, Lnod;->g:Z

    .line 64
    .line 65
    if-ne v1, v3, :cond_5

    .line 66
    .line 67
    iget-object v1, p0, Lnod;->h:Ljava/lang/Runnable;

    .line 68
    .line 69
    if-nez v1, :cond_0

    .line 70
    .line 71
    iget-object v1, p1, Lnod;->h:Ljava/lang/Runnable;

    .line 72
    .line 73
    if-nez v1, :cond_5

    .line 74
    .line 75
    goto :goto_0

    .line 76
    :cond_0
    iget-object v3, p1, Lnod;->h:Ljava/lang/Runnable;

    .line 77
    .line 78
    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 79
    .line 80
    .line 81
    move-result v1

    .line 82
    if-eqz v1, :cond_5

    .line 83
    .line 84
    :goto_0
    iget v1, p0, Lnod;->i:I

    .line 85
    .line 86
    iget v3, p1, Lnod;->i:I

    .line 87
    .line 88
    if-ne v1, v3, :cond_5

    .line 89
    .line 90
    iget-boolean v1, p0, Lnod;->j:Z

    .line 91
    .line 92
    iget-boolean v3, p1, Lnod;->j:Z

    .line 93
    .line 94
    if-ne v1, v3, :cond_5

    .line 95
    .line 96
    iget-object v1, p0, Lnod;->k:Ljava/lang/Runnable;

    .line 97
    .line 98
    if-nez v1, :cond_1

    .line 99
    .line 100
    iget-object v1, p1, Lnod;->k:Ljava/lang/Runnable;

    .line 101
    .line 102
    if-nez v1, :cond_5

    .line 103
    .line 104
    goto :goto_1

    .line 105
    :cond_1
    iget-object v3, p1, Lnod;->k:Ljava/lang/Runnable;

    .line 106
    .line 107
    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 108
    .line 109
    .line 110
    move-result v1

    .line 111
    if-eqz v1, :cond_5

    .line 112
    .line 113
    :goto_1
    iget-object v1, p0, Lnod;->l:Lj$/time/Duration;

    .line 114
    .line 115
    iget-object v3, p1, Lnod;->l:Lj$/time/Duration;

    .line 116
    .line 117
    invoke-virtual {v1, v3}, Lj$/time/Duration;->equals(Ljava/lang/Object;)Z

    .line 118
    .line 119
    .line 120
    move-result v1

    .line 121
    if-eqz v1, :cond_5

    .line 122
    .line 123
    iget-object v1, p0, Lnod;->m:Lj$/time/Duration;

    .line 124
    .line 125
    if-nez v1, :cond_2

    .line 126
    .line 127
    iget-object v1, p1, Lnod;->m:Lj$/time/Duration;

    .line 128
    .line 129
    if-nez v1, :cond_5

    .line 130
    .line 131
    goto :goto_2

    .line 132
    :cond_2
    iget-object v3, p1, Lnod;->m:Lj$/time/Duration;

    .line 133
    .line 134
    invoke-virtual {v1, v3}, Lj$/time/Duration;->equals(Ljava/lang/Object;)Z

    .line 135
    .line 136
    .line 137
    move-result v1

    .line 138
    if-eqz v1, :cond_5

    .line 139
    .line 140
    :goto_2
    iget-object v1, p0, Lnod;->n:Ljava/lang/Runnable;

    .line 141
    .line 142
    if-nez v1, :cond_3

    .line 143
    .line 144
    iget-object v1, p1, Lnod;->n:Ljava/lang/Runnable;

    .line 145
    .line 146
    if-nez v1, :cond_5

    .line 147
    .line 148
    goto :goto_3

    .line 149
    :cond_3
    iget-object v3, p1, Lnod;->n:Ljava/lang/Runnable;

    .line 150
    .line 151
    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 152
    .line 153
    .line 154
    move-result v1

    .line 155
    if-eqz v1, :cond_5

    .line 156
    .line 157
    :goto_3
    iget-object v1, p0, Lnod;->o:Ljava/lang/Runnable;

    .line 158
    .line 159
    if-nez v1, :cond_4

    .line 160
    .line 161
    iget-object v1, p1, Lnod;->o:Ljava/lang/Runnable;

    .line 162
    .line 163
    if-nez v1, :cond_5

    .line 164
    .line 165
    goto :goto_4

    .line 166
    :cond_4
    iget-object v3, p1, Lnod;->o:Ljava/lang/Runnable;

    .line 167
    .line 168
    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 169
    .line 170
    .line 171
    move-result v1

    .line 172
    if-eqz v1, :cond_5

    .line 173
    .line 174
    :goto_4
    iget-boolean v1, p0, Lnod;->p:Z

    .line 175
    .line 176
    iget-boolean v3, p1, Lnod;->p:Z

    .line 177
    .line 178
    if-ne v1, v3, :cond_5

    .line 179
    .line 180
    iget v1, p0, Lnod;->q:I

    .line 181
    .line 182
    iget v3, p1, Lnod;->q:I

    .line 183
    .line 184
    if-ne v1, v3, :cond_5

    .line 185
    .line 186
    iget-object p0, p0, Lnod;->r:Lnoc;

    .line 187
    .line 188
    iget-object p1, p1, Lnod;->r:Lnoc;

    .line 189
    .line 190
    invoke-virtual {p0, p1}, Lnoc;->equals(Ljava/lang/Object;)Z

    .line 191
    .line 192
    .line 193
    move-result p0

    .line 194
    if-nez p0, :cond_6

    .line 195
    .line 196
    :cond_5
    move v0, v2

    .line 197
    :cond_6
    return v0
.end method

.method public final hashCode()I
    .locals 9

    .line 1
    iget-object v0, p0, Lnod;->a:Ljava/lang/String;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/String;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const v1, 0xf4243

    .line 8
    .line 9
    .line 10
    xor-int/2addr v0, v1

    .line 11
    iget-boolean v2, p0, Lnod;->b:Z

    .line 12
    .line 13
    const/16 v3, 0x4cf

    .line 14
    .line 15
    const/16 v4, 0x4d5

    .line 16
    .line 17
    const/4 v5, 0x1

    .line 18
    if-eq v5, v2, :cond_0

    .line 19
    .line 20
    move v2, v4

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    move v2, v3

    .line 23
    :goto_0
    mul-int/2addr v0, v1

    .line 24
    xor-int/2addr v0, v2

    .line 25
    mul-int/2addr v0, v1

    .line 26
    iget v2, p0, Lnod;->c:I

    .line 27
    .line 28
    xor-int/2addr v0, v2

    .line 29
    mul-int/2addr v0, v1

    .line 30
    iget-object v2, p0, Lnod;->d:Landroid/view/View;

    .line 31
    .line 32
    invoke-virtual {v2}, Ljava/lang/Object;->hashCode()I

    .line 33
    .line 34
    .line 35
    move-result v2

    .line 36
    xor-int/2addr v0, v2

    .line 37
    iget-object v2, p0, Lnod;->h:Ljava/lang/Runnable;

    .line 38
    .line 39
    const/4 v6, 0x0

    .line 40
    if-nez v2, :cond_1

    .line 41
    .line 42
    move v2, v6

    .line 43
    goto :goto_1

    .line 44
    :cond_1
    invoke-virtual {v2}, Ljava/lang/Object;->hashCode()I

    .line 45
    .line 46
    .line 47
    move-result v2

    .line 48
    :goto_1
    iget v7, p0, Lnod;->e:I

    .line 49
    .line 50
    mul-int/2addr v0, v1

    .line 51
    iget v8, p0, Lnod;->t:I

    .line 52
    .line 53
    xor-int/2addr v0, v7

    .line 54
    mul-int/2addr v0, v1

    .line 55
    iget v7, p0, Lnod;->f:I

    .line 56
    .line 57
    xor-int/2addr v0, v8

    .line 58
    mul-int/2addr v0, v1

    .line 59
    iget-boolean v8, p0, Lnod;->g:Z

    .line 60
    .line 61
    if-eq v5, v8, :cond_2

    .line 62
    .line 63
    move v8, v4

    .line 64
    goto :goto_2

    .line 65
    :cond_2
    move v8, v3

    .line 66
    :goto_2
    xor-int/2addr v0, v7

    .line 67
    mul-int/2addr v0, v1

    .line 68
    xor-int/2addr v0, v8

    .line 69
    mul-int/2addr v0, v1

    .line 70
    xor-int/2addr v0, v2

    .line 71
    mul-int/2addr v0, v1

    .line 72
    iget v2, p0, Lnod;->i:I

    .line 73
    .line 74
    xor-int/2addr v0, v2

    .line 75
    mul-int/2addr v0, v1

    .line 76
    iget-boolean v2, p0, Lnod;->j:Z

    .line 77
    .line 78
    if-eq v5, v2, :cond_3

    .line 79
    .line 80
    move v2, v4

    .line 81
    goto :goto_3

    .line 82
    :cond_3
    move v2, v3

    .line 83
    :goto_3
    xor-int/2addr v0, v2

    .line 84
    mul-int/2addr v0, v1

    .line 85
    iget-object v2, p0, Lnod;->k:Ljava/lang/Runnable;

    .line 86
    .line 87
    if-nez v2, :cond_4

    .line 88
    .line 89
    move v2, v6

    .line 90
    goto :goto_4

    .line 91
    :cond_4
    invoke-virtual {v2}, Ljava/lang/Object;->hashCode()I

    .line 92
    .line 93
    .line 94
    move-result v2

    .line 95
    :goto_4
    xor-int/2addr v0, v2

    .line 96
    mul-int/2addr v0, v1

    .line 97
    iget-object v2, p0, Lnod;->l:Lj$/time/Duration;

    .line 98
    .line 99
    invoke-virtual {v2}, Lj$/time/Duration;->hashCode()I

    .line 100
    .line 101
    .line 102
    move-result v2

    .line 103
    xor-int/2addr v0, v2

    .line 104
    mul-int/2addr v0, v1

    .line 105
    iget-object v2, p0, Lnod;->m:Lj$/time/Duration;

    .line 106
    .line 107
    if-nez v2, :cond_5

    .line 108
    .line 109
    move v2, v6

    .line 110
    goto :goto_5

    .line 111
    :cond_5
    invoke-virtual {v2}, Lj$/time/Duration;->hashCode()I

    .line 112
    .line 113
    .line 114
    move-result v2

    .line 115
    :goto_5
    xor-int/2addr v0, v2

    .line 116
    mul-int/2addr v0, v1

    .line 117
    iget-object v2, p0, Lnod;->n:Ljava/lang/Runnable;

    .line 118
    .line 119
    if-nez v2, :cond_6

    .line 120
    .line 121
    move v2, v6

    .line 122
    goto :goto_6

    .line 123
    :cond_6
    invoke-virtual {v2}, Ljava/lang/Object;->hashCode()I

    .line 124
    .line 125
    .line 126
    move-result v2

    .line 127
    :goto_6
    xor-int/2addr v0, v2

    .line 128
    mul-int/2addr v0, v1

    .line 129
    iget-object v2, p0, Lnod;->o:Ljava/lang/Runnable;

    .line 130
    .line 131
    if-eqz v2, :cond_7

    .line 132
    .line 133
    invoke-virtual {v2}, Ljava/lang/Object;->hashCode()I

    .line 134
    .line 135
    .line 136
    move-result v6

    .line 137
    :cond_7
    xor-int/2addr v0, v6

    .line 138
    mul-int/2addr v0, v1

    .line 139
    xor-int/2addr v0, v4

    .line 140
    mul-int/2addr v0, v1

    .line 141
    iget-boolean v2, p0, Lnod;->p:Z

    .line 142
    .line 143
    if-eq v5, v2, :cond_8

    .line 144
    .line 145
    move v3, v4

    .line 146
    :cond_8
    xor-int/2addr v0, v3

    .line 147
    mul-int/2addr v0, v1

    .line 148
    iget v2, p0, Lnod;->q:I

    .line 149
    .line 150
    xor-int/2addr v0, v2

    .line 151
    mul-int/2addr v0, v1

    .line 152
    iget-object p0, p0, Lnod;->r:Lnoc;

    .line 153
    .line 154
    invoke-virtual {p0}, Lnoc;->hashCode()I

    .line 155
    .line 156
    .line 157
    move-result p0

    .line 158
    xor-int/2addr v0, p0

    .line 159
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 10

    .line 1
    iget-object v0, p0, Lnod;->r:Lnoc;

    .line 2
    .line 3
    iget-object v1, p0, Lnod;->o:Ljava/lang/Runnable;

    .line 4
    .line 5
    iget-object v2, p0, Lnod;->n:Ljava/lang/Runnable;

    .line 6
    .line 7
    iget-object v3, p0, Lnod;->m:Lj$/time/Duration;

    .line 8
    .line 9
    iget-object v4, p0, Lnod;->l:Lj$/time/Duration;

    .line 10
    .line 11
    iget-object v5, p0, Lnod;->k:Ljava/lang/Runnable;

    .line 12
    .line 13
    iget-object v6, p0, Lnod;->h:Ljava/lang/Runnable;

    .line 14
    .line 15
    iget-object v7, p0, Lnod;->d:Landroid/view/View;

    .line 16
    .line 17
    invoke-static {v7}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v7

    .line 21
    invoke-static {v6}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v6

    .line 25
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v5

    .line 29
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object v4

    .line 33
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v2

    .line 41
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    new-instance v8, Ljava/lang/StringBuilder;

    .line 50
    .line 51
    const-string v9, "WidgetTooltipData{tooltipId="

    .line 52
    .line 53
    invoke-direct {v8, v9}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    iget-object v9, p0, Lnod;->a:Ljava/lang/String;

    .line 57
    .line 58
    invoke-virtual {v8, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 59
    .line 60
    .line 61
    const-string v9, ", isEducationTooltip="

    .line 62
    .line 63
    invoke-virtual {v8, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 64
    .line 65
    .line 66
    iget-boolean v9, p0, Lnod;->b:Z

    .line 67
    .line 68
    invoke-virtual {v8, v9}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 69
    .line 70
    .line 71
    const-string v9, ", tooltipLayout="

    .line 72
    .line 73
    invoke-virtual {v8, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 74
    .line 75
    .line 76
    iget v9, p0, Lnod;->c:I

    .line 77
    .line 78
    invoke-virtual {v8, v9}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 79
    .line 80
    .line 81
    const-string v9, ", anchorView="

    .line 82
    .line 83
    invoke-virtual {v8, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 84
    .line 85
    .line 86
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 87
    .line 88
    .line 89
    const-string v7, ", tooltipIconId="

    .line 90
    .line 91
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 92
    .line 93
    .line 94
    iget v7, p0, Lnod;->e:I

    .line 95
    .line 96
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 97
    .line 98
    .line 99
    const-string v7, ", tooltipLabelId="

    .line 100
    .line 101
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 102
    .line 103
    .line 104
    iget v7, p0, Lnod;->t:I

    .line 105
    .line 106
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 107
    .line 108
    .line 109
    const-string v7, ", positiveButtonLabelId="

    .line 110
    .line 111
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 112
    .line 113
    .line 114
    iget v7, p0, Lnod;->f:I

    .line 115
    .line 116
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 117
    .line 118
    .line 119
    const-string v7, ", positiveButtonLabelMarqueeEllipsize="

    .line 120
    .line 121
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 122
    .line 123
    .line 124
    iget-boolean v7, p0, Lnod;->g:Z

    .line 125
    .line 126
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 127
    .line 128
    .line 129
    const-string v7, ", positiveButtonClickRunnable="

    .line 130
    .line 131
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 132
    .line 133
    .line 134
    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 135
    .line 136
    .line 137
    const-string v6, ", neutralButtonLabelId="

    .line 138
    .line 139
    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 140
    .line 141
    .line 142
    iget v6, p0, Lnod;->i:I

    .line 143
    .line 144
    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 145
    .line 146
    .line 147
    const-string v6, ", neutralButtonLabelMarqueeEllipsize="

    .line 148
    .line 149
    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 150
    .line 151
    .line 152
    iget-boolean v6, p0, Lnod;->j:Z

    .line 153
    .line 154
    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 155
    .line 156
    .line 157
    const-string v6, ", neutralButtonClickRunnable="

    .line 158
    .line 159
    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 160
    .line 161
    .line 162
    invoke-virtual {v8, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 163
    .line 164
    .line 165
    const-string v5, ", displayDuration="

    .line 166
    .line 167
    invoke-virtual {v8, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 168
    .line 169
    .line 170
    invoke-virtual {v8, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 171
    .line 172
    .line 173
    const-string v4, ", displayDelayAfterUserInputOrVoiceDictating="

    .line 174
    .line 175
    invoke-virtual {v8, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 176
    .line 177
    .line 178
    invoke-virtual {v8, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 179
    .line 180
    .line 181
    const-string v3, ", displayRunnable="

    .line 182
    .line 183
    invoke-virtual {v8, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 184
    .line 185
    .line 186
    invoke-virtual {v8, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 187
    .line 188
    .line 189
    const-string v2, ", dismissRunnable="

    .line 190
    .line 191
    invoke-virtual {v8, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 192
    .line 193
    .line 194
    invoke-virtual {v8, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 195
    .line 196
    .line 197
    const-string v1, ", dismissWhenUserInput=false, dismissWhenVoiceDictating="

    .line 198
    .line 199
    invoke-virtual {v8, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 200
    .line 201
    .line 202
    iget-boolean v1, p0, Lnod;->p:Z

    .line 203
    .line 204
    invoke-virtual {v8, v1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 205
    .line 206
    .line 207
    const-string v1, ", initiallyFocusedViewId="

    .line 208
    .line 209
    invoke-virtual {v8, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 210
    .line 211
    .line 212
    iget p0, p0, Lnod;->q:I

    .line 213
    .line 214
    invoke-virtual {v8, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 215
    .line 216
    .line 217
    const-string p0, ", tooltipType="

    .line 218
    .line 219
    invoke-virtual {v8, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 220
    .line 221
    .line 222
    invoke-virtual {v8, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 223
    .line 224
    .line 225
    const/16 p0, 0x7d

    .line 226
    .line 227
    invoke-virtual {v8, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 228
    .line 229
    .line 230
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 231
    .line 232
    .line 233
    move-result-object p0

    .line 234
    return-object p0
.end method
