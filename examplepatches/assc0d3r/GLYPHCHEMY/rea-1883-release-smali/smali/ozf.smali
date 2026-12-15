.class public final Lozf;
.super Ldtk;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Lxaf;

.field public static final c:Lxaf;

.field public static final d:Lxaf;

.field public static final e:Lxaf;


# instance fields
.field public final A:I

.field public final B:F

.field public final C:F

.field public final D:F

.field private final E:Landroid/net/Uri;

.field public final f:I

.field public final g:I

.field public final h:Ljava/lang/String;

.field public final i:Landroid/net/Uri;

.field public final j:Landroid/net/Uri;

.field public final k:Landroid/net/Uri;

.field public final l:Ljava/lang/String;

.field public final m:Ljava/lang/String;

.field public final n:Ljava/lang/String;

.field public final o:Ljava/lang/String;

.field public final p:Ljava/lang/String;

.field public final q:Lxri;

.field public final r:Lqnz;

.field public final s:I

.field public final t:Ljava/lang/Object;

.field public final u:Lwze;

.field public final v:Lwze;

.field public final w:Z

.field public final x:Lwyx;

.field public final y:I

.field public final z:I


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/image/Image"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lozf;->a:Lxhg;

    .line 8
    .line 9
    sget-object v0, Laauz;->a:Lwrg;

    .line 10
    .line 11
    const-string v0, ""

    .line 12
    .line 13
    const-string v1, "gif"

    .line 14
    .line 15
    const-string v2, "tenor_gif"

    .line 16
    .line 17
    const-string v3, "sticker"

    .line 18
    .line 19
    const-string v4, "curated_gif"

    .line 20
    .line 21
    invoke-static {v0, v1, v2, v3, v4}, Lxaf;->t(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    sput-object v0, Lozf;->b:Lxaf;

    .line 26
    .line 27
    invoke-static {v1, v2, v4}, Lxaf;->r(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    sput-object v0, Lozf;->c:Lxaf;

    .line 32
    .line 33
    new-instance v0, Lxev;

    .line 34
    .line 35
    invoke-direct {v0, v3}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    sput-object v0, Lozf;->d:Lxaf;

    .line 39
    .line 40
    const-string v0, "content"

    .line 41
    .line 42
    const-string v1, "file"

    .line 43
    .line 44
    const-string v2, "android.resource"

    .line 45
    .line 46
    invoke-static {v2, v0, v1}, Lxaf;->r(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    sput-object v0, Lozf;->e:Lxaf;

    .line 51
    .line 52
    return-void
.end method

.method public constructor <init>(IILjava/lang/String;Landroid/net/Uri;Landroid/net/Uri;Landroid/net/Uri;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lxri;Lqnz;ILjava/lang/Object;Lwze;Lwze;ZLwyx;IIIFFF)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ldtk;-><init>()V

    iput p1, p0, Lozf;->f:I

    iput p2, p0, Lozf;->g:I

    iput-object p3, p0, Lozf;->h:Ljava/lang/String;

    iput-object p4, p0, Lozf;->i:Landroid/net/Uri;

    iput-object p5, p0, Lozf;->j:Landroid/net/Uri;

    iput-object p6, p0, Lozf;->k:Landroid/net/Uri;

    iput-object p7, p0, Lozf;->l:Ljava/lang/String;

    iput-object p8, p0, Lozf;->m:Ljava/lang/String;

    iput-object p9, p0, Lozf;->n:Ljava/lang/String;

    const/4 p1, 0x0

    iput-object p1, p0, Lozf;->E:Landroid/net/Uri;

    iput-object p10, p0, Lozf;->o:Ljava/lang/String;

    iput-object p11, p0, Lozf;->p:Ljava/lang/String;

    iput-object p12, p0, Lozf;->q:Lxri;

    iput-object p13, p0, Lozf;->r:Lqnz;

    iput p14, p0, Lozf;->s:I

    iput-object p15, p0, Lozf;->t:Ljava/lang/Object;

    move-object/from16 p1, p16

    iput-object p1, p0, Lozf;->u:Lwze;

    move-object/from16 p1, p17

    iput-object p1, p0, Lozf;->v:Lwze;

    move/from16 p1, p18

    iput-boolean p1, p0, Lozf;->w:Z

    move-object/from16 p1, p19

    iput-object p1, p0, Lozf;->x:Lwyx;

    move/from16 p1, p20

    iput p1, p0, Lozf;->y:I

    move/from16 p1, p21

    iput p1, p0, Lozf;->z:I

    move/from16 p1, p22

    iput p1, p0, Lozf;->A:I

    move/from16 p1, p23

    iput p1, p0, Lozf;->B:F

    move/from16 p1, p24

    iput p1, p0, Lozf;->C:F

    move/from16 p1, p25

    iput p1, p0, Lozf;->D:F

    return-void
.end method

.method public static a()Loze;
    .locals 4

    .line 1
    new-instance v0, Loze;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string v1, ""

    .line 7
    .line 8
    invoke-virtual {v0, v1}, Loze;->k(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    invoke-virtual {v0, v2}, Loze;->v(I)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {v0, v2}, Loze;->j(I)V

    .line 16
    .line 17
    .line 18
    sget-object v3, Lqnz;->a:Lqnz;

    .line 19
    .line 20
    iput-object v3, v0, Loze;->f:Lqnz;

    .line 21
    .line 22
    invoke-virtual {v0, v1}, Loze;->s(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    sget-object v3, Lxri;->a:Lxri;

    .line 26
    .line 27
    invoke-virtual {v0, v3}, Loze;->g(Lxri;)V

    .line 28
    .line 29
    .line 30
    sget-object v3, Lxei;->b:Lwze;

    .line 31
    .line 32
    invoke-virtual {v0, v3}, Loze;->r(Lwze;)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v0, v2}, Loze;->f(I)V

    .line 36
    .line 37
    .line 38
    sget-object v3, Lxed;->a:Lwyx;

    .line 39
    .line 40
    invoke-virtual {v0, v3}, Loze;->t(Lwyx;)V

    .line 41
    .line 42
    .line 43
    iput-object v1, v0, Loze;->b:Ljava/lang/String;

    .line 44
    .line 45
    invoke-virtual {v0, v2}, Loze;->h(I)V

    .line 46
    .line 47
    .line 48
    invoke-virtual {v0, v2}, Loze;->e(I)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v0, v2}, Loze;->p(I)V

    .line 52
    .line 53
    .line 54
    const/4 v1, 0x0

    .line 55
    invoke-virtual {v0, v1}, Loze;->u(F)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {v0, v1}, Loze;->m(F)V

    .line 59
    .line 60
    .line 61
    invoke-virtual {v0, v1}, Loze;->q(F)V

    .line 62
    .line 63
    .line 64
    return-object v0
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lozf;->s(Ljava/lang/Object;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final hashCode()I
    .locals 3

    .line 1
    iget-boolean v0, p0, Lozf;->w:Z

    .line 2
    .line 3
    iget v1, p0, Lozf;->B:F

    .line 4
    .line 5
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const/4 v2, 0x1

    .line 10
    if-eq v2, v0, :cond_0

    .line 11
    .line 12
    const/16 v0, 0x4d5

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/16 v0, 0x4cf

    .line 16
    .line 17
    :goto_0
    mul-int/lit8 v0, v0, 0x1f

    .line 18
    .line 19
    iget v2, p0, Lozf;->f:I

    .line 20
    .line 21
    add-int/2addr v0, v2

    .line 22
    mul-int/lit8 v0, v0, 0x1f

    .line 23
    .line 24
    iget v2, p0, Lozf;->g:I

    .line 25
    .line 26
    add-int/2addr v0, v2

    .line 27
    mul-int/lit8 v0, v0, 0x1f

    .line 28
    .line 29
    iget v2, p0, Lozf;->s:I

    .line 30
    .line 31
    add-int/2addr v0, v2

    .line 32
    mul-int/lit8 v0, v0, 0x1f

    .line 33
    .line 34
    iget v2, p0, Lozf;->y:I

    .line 35
    .line 36
    add-int/2addr v0, v2

    .line 37
    mul-int/lit8 v0, v0, 0x1f

    .line 38
    .line 39
    iget v2, p0, Lozf;->z:I

    .line 40
    .line 41
    add-int/2addr v0, v2

    .line 42
    mul-int/lit8 v0, v0, 0x1f

    .line 43
    .line 44
    iget v2, p0, Lozf;->A:I

    .line 45
    .line 46
    add-int/2addr v0, v2

    .line 47
    mul-int/lit8 v0, v0, 0x1f

    .line 48
    .line 49
    add-int/2addr v0, v1

    .line 50
    iget v1, p0, Lozf;->C:F

    .line 51
    .line 52
    mul-int/lit8 v0, v0, 0x1f

    .line 53
    .line 54
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 55
    .line 56
    .line 57
    move-result v1

    .line 58
    add-int/2addr v0, v1

    .line 59
    iget v1, p0, Lozf;->D:F

    .line 60
    .line 61
    mul-int/lit8 v0, v0, 0x1f

    .line 62
    .line 63
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 64
    .line 65
    .line 66
    move-result v1

    .line 67
    add-int/2addr v0, v1

    .line 68
    iget-object v1, p0, Lozf;->h:Ljava/lang/String;

    .line 69
    .line 70
    mul-int/lit8 v0, v0, 0x1f

    .line 71
    .line 72
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 73
    .line 74
    .line 75
    move-result v1

    .line 76
    add-int/2addr v0, v1

    .line 77
    iget-object v1, p0, Lozf;->i:Landroid/net/Uri;

    .line 78
    .line 79
    mul-int/lit8 v0, v0, 0x1f

    .line 80
    .line 81
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 82
    .line 83
    .line 84
    move-result v1

    .line 85
    add-int/2addr v0, v1

    .line 86
    iget-object v1, p0, Lozf;->j:Landroid/net/Uri;

    .line 87
    .line 88
    mul-int/lit8 v0, v0, 0x1f

    .line 89
    .line 90
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 91
    .line 92
    .line 93
    move-result v1

    .line 94
    add-int/2addr v0, v1

    .line 95
    iget-object v1, p0, Lozf;->k:Landroid/net/Uri;

    .line 96
    .line 97
    mul-int/lit8 v0, v0, 0x1f

    .line 98
    .line 99
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 100
    .line 101
    .line 102
    move-result v1

    .line 103
    add-int/2addr v0, v1

    .line 104
    iget-object v1, p0, Lozf;->l:Ljava/lang/String;

    .line 105
    .line 106
    mul-int/lit8 v0, v0, 0x1f

    .line 107
    .line 108
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 109
    .line 110
    .line 111
    move-result v1

    .line 112
    add-int/2addr v0, v1

    .line 113
    iget-object v1, p0, Lozf;->m:Ljava/lang/String;

    .line 114
    .line 115
    mul-int/lit8 v0, v0, 0x1f

    .line 116
    .line 117
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 118
    .line 119
    .line 120
    move-result v1

    .line 121
    add-int/2addr v0, v1

    .line 122
    iget-object v1, p0, Lozf;->n:Ljava/lang/String;

    .line 123
    .line 124
    mul-int/lit8 v0, v0, 0x1f

    .line 125
    .line 126
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 127
    .line 128
    .line 129
    move-result v1

    .line 130
    add-int/2addr v0, v1

    .line 131
    mul-int/lit8 v0, v0, 0x1f

    .line 132
    .line 133
    const/4 v1, 0x0

    .line 134
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 135
    .line 136
    .line 137
    move-result v1

    .line 138
    add-int/2addr v0, v1

    .line 139
    iget-object v1, p0, Lozf;->o:Ljava/lang/String;

    .line 140
    .line 141
    mul-int/lit8 v0, v0, 0x1f

    .line 142
    .line 143
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 144
    .line 145
    .line 146
    move-result v1

    .line 147
    add-int/2addr v0, v1

    .line 148
    iget-object v1, p0, Lozf;->p:Ljava/lang/String;

    .line 149
    .line 150
    mul-int/lit8 v0, v0, 0x1f

    .line 151
    .line 152
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 153
    .line 154
    .line 155
    move-result v1

    .line 156
    add-int/2addr v0, v1

    .line 157
    iget-object v1, p0, Lozf;->q:Lxri;

    .line 158
    .line 159
    mul-int/lit8 v0, v0, 0x1f

    .line 160
    .line 161
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 162
    .line 163
    .line 164
    move-result v1

    .line 165
    add-int/2addr v0, v1

    .line 166
    iget-object v1, p0, Lozf;->r:Lqnz;

    .line 167
    .line 168
    mul-int/lit8 v0, v0, 0x1f

    .line 169
    .line 170
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 171
    .line 172
    .line 173
    move-result v1

    .line 174
    add-int/2addr v0, v1

    .line 175
    iget-object v1, p0, Lozf;->t:Ljava/lang/Object;

    .line 176
    .line 177
    mul-int/lit8 v0, v0, 0x1f

    .line 178
    .line 179
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 180
    .line 181
    .line 182
    move-result v1

    .line 183
    add-int/2addr v0, v1

    .line 184
    iget-object v1, p0, Lozf;->u:Lwze;

    .line 185
    .line 186
    mul-int/lit8 v0, v0, 0x1f

    .line 187
    .line 188
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 189
    .line 190
    .line 191
    move-result v1

    .line 192
    add-int/2addr v0, v1

    .line 193
    iget-object v1, p0, Lozf;->v:Lwze;

    .line 194
    .line 195
    mul-int/lit8 v0, v0, 0x1f

    .line 196
    .line 197
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 198
    .line 199
    .line 200
    move-result v1

    .line 201
    add-int/2addr v0, v1

    .line 202
    iget-object p0, p0, Lozf;->x:Lwyx;

    .line 203
    .line 204
    mul-int/lit8 v0, v0, 0x1f

    .line 205
    .line 206
    invoke-static {p0}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 207
    .line 208
    .line 209
    move-result p0

    .line 210
    add-int/2addr v0, p0

    .line 211
    return v0
.end method

.method public final r()Ljava/io/File;
    .locals 1

    .line 1
    iget-object p0, p0, Lozf;->u:Lwze;

    .line 2
    .line 3
    invoke-virtual {p0}, Lwze;->d()Lwyn;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lwyx;

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    invoke-virtual {p0, v0}, Lwyx;->E(I)Lxfp;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    const/4 v0, 0x0

    .line 15
    invoke-static {p0, v0}, Lwcs;->al(Ljava/util/Iterator;Ljava/lang/Object;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    check-cast p0, Ljava/io/File;

    .line 20
    .line 21
    return-object p0
.end method

.method public final synthetic s(Ljava/lang/Object;)Z
    .locals 2

    .line 1
    instance-of v0, p1, Lozf;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Lozf;

    .line 6
    .line 7
    iget-boolean v0, p0, Lozf;->w:Z

    .line 8
    .line 9
    iget-boolean v1, p1, Lozf;->w:Z

    .line 10
    .line 11
    if-ne v0, v1, :cond_0

    .line 12
    .line 13
    iget v0, p0, Lozf;->f:I

    .line 14
    .line 15
    iget v1, p1, Lozf;->f:I

    .line 16
    .line 17
    if-ne v0, v1, :cond_0

    .line 18
    .line 19
    iget v0, p0, Lozf;->g:I

    .line 20
    .line 21
    iget v1, p1, Lozf;->g:I

    .line 22
    .line 23
    if-ne v0, v1, :cond_0

    .line 24
    .line 25
    iget v0, p0, Lozf;->s:I

    .line 26
    .line 27
    iget v1, p1, Lozf;->s:I

    .line 28
    .line 29
    if-ne v0, v1, :cond_0

    .line 30
    .line 31
    iget v0, p0, Lozf;->y:I

    .line 32
    .line 33
    iget v1, p1, Lozf;->y:I

    .line 34
    .line 35
    if-ne v0, v1, :cond_0

    .line 36
    .line 37
    iget v0, p0, Lozf;->z:I

    .line 38
    .line 39
    iget v1, p1, Lozf;->z:I

    .line 40
    .line 41
    if-ne v0, v1, :cond_0

    .line 42
    .line 43
    iget v0, p0, Lozf;->A:I

    .line 44
    .line 45
    iget v1, p1, Lozf;->A:I

    .line 46
    .line 47
    if-ne v0, v1, :cond_0

    .line 48
    .line 49
    iget v0, p0, Lozf;->B:F

    .line 50
    .line 51
    iget v1, p1, Lozf;->B:F

    .line 52
    .line 53
    invoke-static {v0, v1}, Ljava/lang/Float;->compare(FF)I

    .line 54
    .line 55
    .line 56
    move-result v0

    .line 57
    if-nez v0, :cond_0

    .line 58
    .line 59
    iget v0, p0, Lozf;->C:F

    .line 60
    .line 61
    iget v1, p1, Lozf;->C:F

    .line 62
    .line 63
    invoke-static {v0, v1}, Ljava/lang/Float;->compare(FF)I

    .line 64
    .line 65
    .line 66
    move-result v0

    .line 67
    if-nez v0, :cond_0

    .line 68
    .line 69
    iget v0, p0, Lozf;->D:F

    .line 70
    .line 71
    iget v1, p1, Lozf;->D:F

    .line 72
    .line 73
    invoke-static {v0, v1}, Ljava/lang/Float;->compare(FF)I

    .line 74
    .line 75
    .line 76
    move-result v0

    .line 77
    if-nez v0, :cond_0

    .line 78
    .line 79
    iget-object v0, p0, Lozf;->h:Ljava/lang/String;

    .line 80
    .line 81
    iget-object v1, p1, Lozf;->h:Ljava/lang/String;

    .line 82
    .line 83
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 84
    .line 85
    .line 86
    move-result v0

    .line 87
    if-eqz v0, :cond_0

    .line 88
    .line 89
    iget-object v0, p0, Lozf;->i:Landroid/net/Uri;

    .line 90
    .line 91
    iget-object v1, p1, Lozf;->i:Landroid/net/Uri;

    .line 92
    .line 93
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 94
    .line 95
    .line 96
    move-result v0

    .line 97
    if-eqz v0, :cond_0

    .line 98
    .line 99
    iget-object v0, p0, Lozf;->j:Landroid/net/Uri;

    .line 100
    .line 101
    iget-object v1, p1, Lozf;->j:Landroid/net/Uri;

    .line 102
    .line 103
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 104
    .line 105
    .line 106
    move-result v0

    .line 107
    if-eqz v0, :cond_0

    .line 108
    .line 109
    iget-object v0, p0, Lozf;->k:Landroid/net/Uri;

    .line 110
    .line 111
    iget-object v1, p1, Lozf;->k:Landroid/net/Uri;

    .line 112
    .line 113
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 114
    .line 115
    .line 116
    move-result v0

    .line 117
    if-eqz v0, :cond_0

    .line 118
    .line 119
    iget-object v0, p0, Lozf;->l:Ljava/lang/String;

    .line 120
    .line 121
    iget-object v1, p1, Lozf;->l:Ljava/lang/String;

    .line 122
    .line 123
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 124
    .line 125
    .line 126
    move-result v0

    .line 127
    if-eqz v0, :cond_0

    .line 128
    .line 129
    iget-object v0, p0, Lozf;->m:Ljava/lang/String;

    .line 130
    .line 131
    iget-object v1, p1, Lozf;->m:Ljava/lang/String;

    .line 132
    .line 133
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 134
    .line 135
    .line 136
    move-result v0

    .line 137
    if-eqz v0, :cond_0

    .line 138
    .line 139
    iget-object v0, p0, Lozf;->n:Ljava/lang/String;

    .line 140
    .line 141
    iget-object v1, p1, Lozf;->n:Ljava/lang/String;

    .line 142
    .line 143
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 144
    .line 145
    .line 146
    move-result v0

    .line 147
    if-eqz v0, :cond_0

    .line 148
    .line 149
    iget-object v0, p1, Lozf;->E:Landroid/net/Uri;

    .line 150
    .line 151
    const/4 v0, 0x0

    .line 152
    invoke-static {v0, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 153
    .line 154
    .line 155
    move-result v0

    .line 156
    if-eqz v0, :cond_0

    .line 157
    .line 158
    iget-object v0, p0, Lozf;->o:Ljava/lang/String;

    .line 159
    .line 160
    iget-object v1, p1, Lozf;->o:Ljava/lang/String;

    .line 161
    .line 162
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 163
    .line 164
    .line 165
    move-result v0

    .line 166
    if-eqz v0, :cond_0

    .line 167
    .line 168
    iget-object v0, p0, Lozf;->p:Ljava/lang/String;

    .line 169
    .line 170
    iget-object v1, p1, Lozf;->p:Ljava/lang/String;

    .line 171
    .line 172
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 173
    .line 174
    .line 175
    move-result v0

    .line 176
    if-eqz v0, :cond_0

    .line 177
    .line 178
    iget-object v0, p0, Lozf;->q:Lxri;

    .line 179
    .line 180
    iget-object v1, p1, Lozf;->q:Lxri;

    .line 181
    .line 182
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 183
    .line 184
    .line 185
    move-result v0

    .line 186
    if-eqz v0, :cond_0

    .line 187
    .line 188
    iget-object v0, p0, Lozf;->r:Lqnz;

    .line 189
    .line 190
    iget-object v1, p1, Lozf;->r:Lqnz;

    .line 191
    .line 192
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 193
    .line 194
    .line 195
    move-result v0

    .line 196
    if-eqz v0, :cond_0

    .line 197
    .line 198
    iget-object v0, p0, Lozf;->t:Ljava/lang/Object;

    .line 199
    .line 200
    iget-object v1, p1, Lozf;->t:Ljava/lang/Object;

    .line 201
    .line 202
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 203
    .line 204
    .line 205
    move-result v0

    .line 206
    if-eqz v0, :cond_0

    .line 207
    .line 208
    iget-object v0, p0, Lozf;->u:Lwze;

    .line 209
    .line 210
    iget-object v1, p1, Lozf;->u:Lwze;

    .line 211
    .line 212
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 213
    .line 214
    .line 215
    move-result v0

    .line 216
    if-eqz v0, :cond_0

    .line 217
    .line 218
    iget-object v0, p0, Lozf;->v:Lwze;

    .line 219
    .line 220
    iget-object v1, p1, Lozf;->v:Lwze;

    .line 221
    .line 222
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 223
    .line 224
    .line 225
    move-result v0

    .line 226
    if-eqz v0, :cond_0

    .line 227
    .line 228
    iget-object p0, p0, Lozf;->x:Lwyx;

    .line 229
    .line 230
    iget-object p1, p1, Lozf;->x:Lwyx;

    .line 231
    .line 232
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 233
    .line 234
    .line 235
    move-result p0

    .line 236
    if-eqz p0, :cond_0

    .line 237
    .line 238
    const/4 p0, 0x1

    .line 239
    goto :goto_0

    .line 240
    :cond_0
    const/4 p0, 0x0

    .line 241
    :goto_0
    return p0
.end method

.method public final t()Z
    .locals 1

    .line 1
    sget-object v0, Lozf;->d:Lxaf;

    .line 2
    .line 3
    iget-object p0, p0, Lozf;->p:Ljava/lang/String;

    .line 4
    .line 5
    invoke-virtual {v0, p0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lozf;->f:I

    .line 4
    .line 5
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    const/16 v2, 0x1a

    .line 10
    .line 11
    new-array v2, v2, [Ljava/lang/Object;

    .line 12
    .line 13
    const/4 v3, 0x0

    .line 14
    aput-object v1, v2, v3

    .line 15
    .line 16
    iget v1, v0, Lozf;->g:I

    .line 17
    .line 18
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    const/4 v4, 0x1

    .line 23
    aput-object v1, v2, v4

    .line 24
    .line 25
    iget-object v1, v0, Lozf;->h:Ljava/lang/String;

    .line 26
    .line 27
    iget-object v4, v0, Lozf;->i:Landroid/net/Uri;

    .line 28
    .line 29
    iget-object v5, v0, Lozf;->j:Landroid/net/Uri;

    .line 30
    .line 31
    iget-object v6, v0, Lozf;->k:Landroid/net/Uri;

    .line 32
    .line 33
    iget-object v7, v0, Lozf;->l:Ljava/lang/String;

    .line 34
    .line 35
    iget-object v8, v0, Lozf;->m:Ljava/lang/String;

    .line 36
    .line 37
    iget-object v9, v0, Lozf;->n:Ljava/lang/String;

    .line 38
    .line 39
    iget-object v10, v0, Lozf;->o:Ljava/lang/String;

    .line 40
    .line 41
    iget-object v11, v0, Lozf;->p:Ljava/lang/String;

    .line 42
    .line 43
    iget-object v12, v0, Lozf;->q:Lxri;

    .line 44
    .line 45
    iget-object v13, v0, Lozf;->r:Lqnz;

    .line 46
    .line 47
    iget v14, v0, Lozf;->s:I

    .line 48
    .line 49
    invoke-static {v14}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 50
    .line 51
    .line 52
    move-result-object v14

    .line 53
    const/16 v15, 0xe

    .line 54
    .line 55
    aput-object v14, v2, v15

    .line 56
    .line 57
    iget-object v14, v0, Lozf;->t:Ljava/lang/Object;

    .line 58
    .line 59
    iget-object v15, v0, Lozf;->u:Lwze;

    .line 60
    .line 61
    iget-object v3, v0, Lozf;->v:Lwze;

    .line 62
    .line 63
    move-object/from16 v16, v1

    .line 64
    .line 65
    iget-boolean v1, v0, Lozf;->w:Z

    .line 66
    .line 67
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 68
    .line 69
    .line 70
    move-result-object v1

    .line 71
    const/16 v17, 0x12

    .line 72
    .line 73
    aput-object v1, v2, v17

    .line 74
    .line 75
    iget-object v1, v0, Lozf;->x:Lwyx;

    .line 76
    .line 77
    move-object/from16 v17, v1

    .line 78
    .line 79
    iget v1, v0, Lozf;->y:I

    .line 80
    .line 81
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 82
    .line 83
    .line 84
    move-result-object v1

    .line 85
    const/16 v18, 0x14

    .line 86
    .line 87
    aput-object v1, v2, v18

    .line 88
    .line 89
    iget v1, v0, Lozf;->z:I

    .line 90
    .line 91
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 92
    .line 93
    .line 94
    move-result-object v1

    .line 95
    const/16 v18, 0x15

    .line 96
    .line 97
    aput-object v1, v2, v18

    .line 98
    .line 99
    iget v1, v0, Lozf;->A:I

    .line 100
    .line 101
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 102
    .line 103
    .line 104
    move-result-object v1

    .line 105
    const/16 v18, 0x16

    .line 106
    .line 107
    aput-object v1, v2, v18

    .line 108
    .line 109
    iget v1, v0, Lozf;->B:F

    .line 110
    .line 111
    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 112
    .line 113
    .line 114
    move-result-object v1

    .line 115
    const/16 v18, 0x17

    .line 116
    .line 117
    aput-object v1, v2, v18

    .line 118
    .line 119
    iget v1, v0, Lozf;->C:F

    .line 120
    .line 121
    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 122
    .line 123
    .line 124
    move-result-object v1

    .line 125
    const/16 v18, 0x18

    .line 126
    .line 127
    aput-object v1, v2, v18

    .line 128
    .line 129
    iget v0, v0, Lozf;->D:F

    .line 130
    .line 131
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 132
    .line 133
    .line 134
    move-result-object v0

    .line 135
    const/4 v1, 0x2

    .line 136
    aput-object v16, v2, v1

    .line 137
    .line 138
    const/4 v1, 0x3

    .line 139
    aput-object v4, v2, v1

    .line 140
    .line 141
    const/4 v1, 0x4

    .line 142
    aput-object v5, v2, v1

    .line 143
    .line 144
    const/4 v1, 0x5

    .line 145
    aput-object v6, v2, v1

    .line 146
    .line 147
    const/4 v1, 0x6

    .line 148
    aput-object v7, v2, v1

    .line 149
    .line 150
    const/4 v1, 0x7

    .line 151
    aput-object v8, v2, v1

    .line 152
    .line 153
    const/16 v1, 0x8

    .line 154
    .line 155
    aput-object v9, v2, v1

    .line 156
    .line 157
    const/4 v1, 0x0

    .line 158
    const/16 v4, 0x9

    .line 159
    .line 160
    aput-object v1, v2, v4

    .line 161
    .line 162
    const/16 v1, 0xa

    .line 163
    .line 164
    aput-object v10, v2, v1

    .line 165
    .line 166
    const/16 v1, 0xb

    .line 167
    .line 168
    aput-object v11, v2, v1

    .line 169
    .line 170
    const/16 v1, 0xc

    .line 171
    .line 172
    aput-object v12, v2, v1

    .line 173
    .line 174
    const/16 v1, 0xd

    .line 175
    .line 176
    aput-object v13, v2, v1

    .line 177
    .line 178
    const/16 v1, 0xf

    .line 179
    .line 180
    aput-object v14, v2, v1

    .line 181
    .line 182
    const/16 v1, 0x10

    .line 183
    .line 184
    aput-object v15, v2, v1

    .line 185
    .line 186
    const/16 v1, 0x11

    .line 187
    .line 188
    aput-object v3, v2, v1

    .line 189
    .line 190
    const/16 v1, 0x13

    .line 191
    .line 192
    aput-object v17, v2, v1

    .line 193
    .line 194
    const/16 v1, 0x19

    .line 195
    .line 196
    aput-object v0, v2, v1

    .line 197
    .line 198
    const-string v0, "width;height;id;thumbnailUri;imageUri;loggableImageUri;token;referralUrl;referralHost;proxyUri;contentDescription;tag;contentType;networkRequestFeature;backgroundColor;glideModel;localFiles;shareableUris;onlyRetrieveFromCache;tagsFromServer;emotionCount;animalCount;objectCount;visualAppeal;inappropriateScore;popularity"

    .line 199
    .line 200
    const-string v1, ";"

    .line 201
    .line 202
    invoke-virtual {v0, v1}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 203
    .line 204
    .line 205
    move-result-object v0

    .line 206
    new-instance v1, Ljava/lang/StringBuilder;

    .line 207
    .line 208
    const-string v3, "ozf["

    .line 209
    .line 210
    invoke-direct {v1, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 211
    .line 212
    .line 213
    const/4 v3, 0x0

    .line 214
    :goto_0
    array-length v4, v0

    .line 215
    if-ge v3, v4, :cond_1

    .line 216
    .line 217
    aget-object v5, v0, v3

    .line 218
    .line 219
    invoke-virtual {v1, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 220
    .line 221
    .line 222
    const/16 v5, 0x3d

    .line 223
    .line 224
    invoke-virtual {v1, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 225
    .line 226
    .line 227
    aget-object v5, v2, v3

    .line 228
    .line 229
    invoke-virtual {v1, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 230
    .line 231
    .line 232
    add-int/lit8 v4, v4, -0x1

    .line 233
    .line 234
    if-eq v3, v4, :cond_0

    .line 235
    .line 236
    const-string v4, ", "

    .line 237
    .line 238
    invoke-virtual {v1, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 239
    .line 240
    .line 241
    :cond_0
    add-int/lit8 v3, v3, 0x1

    .line 242
    .line 243
    goto :goto_0

    .line 244
    :cond_1
    const/16 v0, 0x5d

    .line 245
    .line 246
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 247
    .line 248
    .line 249
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 250
    .line 251
    .line 252
    move-result-object v0

    .line 253
    return-object v0
.end method
