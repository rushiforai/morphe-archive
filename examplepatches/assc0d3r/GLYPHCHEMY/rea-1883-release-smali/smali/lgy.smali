.class public final Llgy;
.super Llog;
.source "PG"


# static fields
.field public static final CREATOR:Landroid/os/Parcelable$Creator;

.field private static final o:[Ljava/lang/String;


# instance fields
.field public final a:Llhp;

.field public final b:[B

.field public final c:[I

.field public final d:[Ljava/lang/String;

.field public final e:[I

.field public final f:[[B

.field public final g:[Lmel;

.field public final h:Z

.field public final i:I

.field public final j:Llhj;

.field public k:Llhe;

.field public final l:[B

.field public final m:Ljava/lang/Long;

.field public final n:I

.field private final p:[Ljava/lang/String;

.field private final q:Labpv;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lley;

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    invoke-direct {v0, v1}, Lley;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Llgy;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    new-array v0, v0, [Ljava/lang/String;

    .line 11
    .line 12
    sput-object v0, Llgy;->o:[Ljava/lang/String;

    .line 13
    .line 14
    return-void
.end method

.method public constructor <init>(Llhp;Labpv;[B[I[Ljava/lang/String;[I[Lmel;[Ljava/lang/String;ILjava/lang/Long;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Llog;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Llgy;->a:Llhp;

    .line 5
    .line 6
    iput-object p2, p0, Llgy;->q:Labpv;

    .line 7
    .line 8
    iput-object p3, p0, Llgy;->b:[B

    .line 9
    .line 10
    iput-object p4, p0, Llgy;->c:[I

    .line 11
    .line 12
    iput-object p5, p0, Llgy;->d:[Ljava/lang/String;

    .line 13
    .line 14
    iput-object p6, p0, Llgy;->e:[I

    .line 15
    .line 16
    const/4 p1, 0x0

    .line 17
    iput-object p1, p0, Llgy;->f:[[B

    .line 18
    .line 19
    iput-object p7, p0, Llgy;->g:[Lmel;

    .line 20
    .line 21
    const/4 p2, 0x1

    .line 22
    iput-boolean p2, p0, Llgy;->h:Z

    .line 23
    .line 24
    iput-object p8, p0, Llgy;->p:[Ljava/lang/String;

    .line 25
    .line 26
    iput p9, p0, Llgy;->i:I

    .line 27
    .line 28
    iput p9, p0, Llgy;->n:I

    .line 29
    .line 30
    iput-object p1, p0, Llgy;->j:Llhj;

    .line 31
    .line 32
    iput-object p1, p0, Llgy;->k:Llhe;

    .line 33
    .line 34
    iput-object p1, p0, Llgy;->l:[B

    .line 35
    .line 36
    iput-object p1, p0, Llgy;->m:Ljava/lang/Long;

    .line 37
    .line 38
    return-void
.end method

.method public constructor <init>(Llhp;[B[I[Ljava/lang/String;[I[[BZ[Lmel;[Ljava/lang/String;ILlhj;Llhe;[BLjava/lang/Long;)V
    .locals 0

    .line 39
    invoke-direct {p0}, Llog;-><init>()V

    iput-object p1, p0, Llgy;->a:Llhp;

    iput-object p2, p0, Llgy;->b:[B

    iput-object p3, p0, Llgy;->c:[I

    iput-object p4, p0, Llgy;->d:[Ljava/lang/String;

    iput-object p5, p0, Llgy;->e:[I

    iput-object p6, p0, Llgy;->f:[[B

    iput-boolean p7, p0, Llgy;->h:Z

    iput-object p8, p0, Llgy;->g:[Lmel;

    iput-object p9, p0, Llgy;->p:[Ljava/lang/String;

    iput p10, p0, Llgy;->i:I

    const/4 p1, 0x0

    iput p1, p0, Llgy;->n:I

    const/4 p1, 0x0

    iput-object p1, p0, Llgy;->q:Labpv;

    iput-object p11, p0, Llgy;->j:Llhj;

    iput-object p12, p0, Llgy;->k:Llhe;

    iput-object p13, p0, Llgy;->l:[B

    iput-object p14, p0, Llgy;->m:Ljava/lang/Long;

    return-void
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Llgy;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Llgy;

    .line 10
    .line 11
    iget-object v1, p0, Llgy;->a:Llhp;

    .line 12
    .line 13
    iget-object v3, p1, Llgy;->a:Llhp;

    .line 14
    .line 15
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    iget-object v1, p0, Llgy;->b:[B

    .line 22
    .line 23
    iget-object v3, p1, Llgy;->b:[B

    .line 24
    .line 25
    invoke-static {v1, v3}, Ljava/util/Arrays;->equals([B[B)Z

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    if-eqz v1, :cond_0

    .line 30
    .line 31
    iget-object v1, p0, Llgy;->c:[I

    .line 32
    .line 33
    iget-object v3, p1, Llgy;->c:[I

    .line 34
    .line 35
    invoke-static {v1, v3}, Ljava/util/Arrays;->equals([I[I)Z

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    if-eqz v1, :cond_0

    .line 40
    .line 41
    iget-object v1, p0, Llgy;->d:[Ljava/lang/String;

    .line 42
    .line 43
    iget-object v3, p1, Llgy;->d:[Ljava/lang/String;

    .line 44
    .line 45
    invoke-static {v1, v3}, Ljava/util/Arrays;->equals([Ljava/lang/Object;[Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    if-eqz v1, :cond_0

    .line 50
    .line 51
    iget-object v1, p0, Llgy;->q:Labpv;

    .line 52
    .line 53
    iget-object v3, p1, Llgy;->q:Labpv;

    .line 54
    .line 55
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 56
    .line 57
    .line 58
    move-result v1

    .line 59
    if-eqz v1, :cond_0

    .line 60
    .line 61
    iget-object v1, p0, Llgy;->e:[I

    .line 62
    .line 63
    iget-object v3, p1, Llgy;->e:[I

    .line 64
    .line 65
    invoke-static {v1, v3}, Ljava/util/Arrays;->equals([I[I)Z

    .line 66
    .line 67
    .line 68
    move-result v1

    .line 69
    if-eqz v1, :cond_0

    .line 70
    .line 71
    iget-object v1, p0, Llgy;->f:[[B

    .line 72
    .line 73
    iget-object v3, p1, Llgy;->f:[[B

    .line 74
    .line 75
    invoke-static {v1, v3}, Ljava/util/Arrays;->deepEquals([Ljava/lang/Object;[Ljava/lang/Object;)Z

    .line 76
    .line 77
    .line 78
    move-result v1

    .line 79
    if-eqz v1, :cond_0

    .line 80
    .line 81
    iget-object v1, p0, Llgy;->g:[Lmel;

    .line 82
    .line 83
    iget-object v3, p1, Llgy;->g:[Lmel;

    .line 84
    .line 85
    invoke-static {v1, v3}, Ljava/util/Arrays;->equals([Ljava/lang/Object;[Ljava/lang/Object;)Z

    .line 86
    .line 87
    .line 88
    move-result v1

    .line 89
    if-eqz v1, :cond_0

    .line 90
    .line 91
    iget-object v1, p0, Llgy;->p:[Ljava/lang/String;

    .line 92
    .line 93
    iget-object v3, p1, Llgy;->p:[Ljava/lang/String;

    .line 94
    .line 95
    invoke-static {v1, v3}, Ljava/util/Arrays;->equals([Ljava/lang/Object;[Ljava/lang/Object;)Z

    .line 96
    .line 97
    .line 98
    move-result v1

    .line 99
    if-eqz v1, :cond_0

    .line 100
    .line 101
    iget-boolean v1, p0, Llgy;->h:Z

    .line 102
    .line 103
    iget-boolean v3, p1, Llgy;->h:Z

    .line 104
    .line 105
    if-ne v1, v3, :cond_0

    .line 106
    .line 107
    iget v1, p0, Llgy;->i:I

    .line 108
    .line 109
    iget v3, p1, Llgy;->i:I

    .line 110
    .line 111
    if-ne v1, v3, :cond_0

    .line 112
    .line 113
    iget v1, p0, Llgy;->n:I

    .line 114
    .line 115
    iget v3, p1, Llgy;->n:I

    .line 116
    .line 117
    if-ne v1, v3, :cond_0

    .line 118
    .line 119
    iget-object v1, p0, Llgy;->j:Llhj;

    .line 120
    .line 121
    iget-object v3, p1, Llgy;->j:Llhj;

    .line 122
    .line 123
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 124
    .line 125
    .line 126
    move-result v1

    .line 127
    if-eqz v1, :cond_0

    .line 128
    .line 129
    iget-object v1, p0, Llgy;->k:Llhe;

    .line 130
    .line 131
    iget-object v3, p1, Llgy;->k:Llhe;

    .line 132
    .line 133
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 134
    .line 135
    .line 136
    move-result v1

    .line 137
    if-eqz v1, :cond_0

    .line 138
    .line 139
    iget-object v1, p0, Llgy;->l:[B

    .line 140
    .line 141
    iget-object v3, p1, Llgy;->l:[B

    .line 142
    .line 143
    invoke-static {v1, v3}, Ljava/util/Arrays;->equals([B[B)Z

    .line 144
    .line 145
    .line 146
    move-result v1

    .line 147
    if-eqz v1, :cond_0

    .line 148
    .line 149
    iget-object p0, p0, Llgy;->m:Ljava/lang/Long;

    .line 150
    .line 151
    iget-object p1, p1, Llgy;->m:Ljava/lang/Long;

    .line 152
    .line 153
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 154
    .line 155
    .line 156
    move-result p0

    .line 157
    if-nez p0, :cond_1

    .line 158
    .line 159
    :cond_0
    move v0, v2

    .line 160
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 7

    .line 1
    iget-object v0, p0, Llgy;->a:Llhp;

    .line 2
    .line 3
    iget-object v1, p0, Llgy;->b:[B

    .line 4
    .line 5
    invoke-static {v1}, Ljava/util/Arrays;->hashCode([B)I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    const/16 v2, 0x10

    .line 14
    .line 15
    new-array v2, v2, [Ljava/lang/Object;

    .line 16
    .line 17
    const/4 v3, 0x1

    .line 18
    aput-object v1, v2, v3

    .line 19
    .line 20
    iget-object v1, p0, Llgy;->c:[I

    .line 21
    .line 22
    invoke-static {v1}, Ljava/util/Arrays;->hashCode([I)I

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    const/4 v3, 0x2

    .line 31
    aput-object v1, v2, v3

    .line 32
    .line 33
    iget-object v1, p0, Llgy;->d:[Ljava/lang/String;

    .line 34
    .line 35
    invoke-static {v1}, Ljava/util/Arrays;->hashCode([Ljava/lang/Object;)I

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    const/4 v3, 0x3

    .line 44
    aput-object v1, v2, v3

    .line 45
    .line 46
    iget-object v1, p0, Llgy;->q:Labpv;

    .line 47
    .line 48
    iget-object v3, p0, Llgy;->e:[I

    .line 49
    .line 50
    invoke-static {v3}, Ljava/util/Arrays;->hashCode([I)I

    .line 51
    .line 52
    .line 53
    move-result v3

    .line 54
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 55
    .line 56
    .line 57
    move-result-object v3

    .line 58
    const/4 v4, 0x5

    .line 59
    aput-object v3, v2, v4

    .line 60
    .line 61
    iget-object v3, p0, Llgy;->f:[[B

    .line 62
    .line 63
    invoke-static {v3}, Ljava/util/Arrays;->deepHashCode([Ljava/lang/Object;)I

    .line 64
    .line 65
    .line 66
    move-result v3

    .line 67
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 68
    .line 69
    .line 70
    move-result-object v3

    .line 71
    const/4 v4, 0x6

    .line 72
    aput-object v3, v2, v4

    .line 73
    .line 74
    iget-object v3, p0, Llgy;->g:[Lmel;

    .line 75
    .line 76
    invoke-static {v3}, Ljava/util/Arrays;->hashCode([Ljava/lang/Object;)I

    .line 77
    .line 78
    .line 79
    move-result v3

    .line 80
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 81
    .line 82
    .line 83
    move-result-object v3

    .line 84
    const/4 v4, 0x7

    .line 85
    aput-object v3, v2, v4

    .line 86
    .line 87
    iget-boolean v3, p0, Llgy;->h:Z

    .line 88
    .line 89
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 90
    .line 91
    .line 92
    move-result-object v3

    .line 93
    const/16 v4, 0x8

    .line 94
    .line 95
    aput-object v3, v2, v4

    .line 96
    .line 97
    iget-object v3, p0, Llgy;->p:[Ljava/lang/String;

    .line 98
    .line 99
    invoke-static {v3}, Ljava/util/Arrays;->hashCode([Ljava/lang/Object;)I

    .line 100
    .line 101
    .line 102
    move-result v3

    .line 103
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 104
    .line 105
    .line 106
    move-result-object v3

    .line 107
    const/16 v4, 0x9

    .line 108
    .line 109
    aput-object v3, v2, v4

    .line 110
    .line 111
    iget v3, p0, Llgy;->i:I

    .line 112
    .line 113
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 114
    .line 115
    .line 116
    move-result-object v3

    .line 117
    const/16 v4, 0xa

    .line 118
    .line 119
    aput-object v3, v2, v4

    .line 120
    .line 121
    iget v3, p0, Llgy;->n:I

    .line 122
    .line 123
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 124
    .line 125
    .line 126
    move-result-object v3

    .line 127
    const/16 v4, 0xb

    .line 128
    .line 129
    aput-object v3, v2, v4

    .line 130
    .line 131
    iget-object v3, p0, Llgy;->j:Llhj;

    .line 132
    .line 133
    iget-object v4, p0, Llgy;->k:Llhe;

    .line 134
    .line 135
    iget-object v5, p0, Llgy;->l:[B

    .line 136
    .line 137
    invoke-static {v5}, Ljava/util/Arrays;->hashCode([B)I

    .line 138
    .line 139
    .line 140
    move-result v5

    .line 141
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 142
    .line 143
    .line 144
    move-result-object v5

    .line 145
    const/16 v6, 0xe

    .line 146
    .line 147
    aput-object v5, v2, v6

    .line 148
    .line 149
    iget-object p0, p0, Llgy;->m:Ljava/lang/Long;

    .line 150
    .line 151
    const/4 v5, 0x0

    .line 152
    aput-object v0, v2, v5

    .line 153
    .line 154
    const/4 v0, 0x4

    .line 155
    aput-object v1, v2, v0

    .line 156
    .line 157
    const/16 v0, 0xc

    .line 158
    .line 159
    aput-object v3, v2, v0

    .line 160
    .line 161
    const/16 v0, 0xd

    .line 162
    .line 163
    aput-object v4, v2, v0

    .line 164
    .line 165
    const/16 v0, 0xf

    .line 166
    .line 167
    aput-object p0, v2, v0

    .line 168
    .line 169
    invoke-static {v2}, Lj$/util/Objects;->hash([Ljava/lang/Object;)I

    .line 170
    .line 171
    .line 172
    move-result p0

    .line 173
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 4

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "LogEventParcelable["

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Llgy;->a:Llhp;

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    const-string v1, ", LogEventBytes: "

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 16
    .line 17
    .line 18
    new-instance v1, Ljava/lang/String;

    .line 19
    .line 20
    iget-object v2, p0, Llgy;->b:[B

    .line 21
    .line 22
    sget-object v3, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 23
    .line 24
    invoke-direct {v1, v2, v3}, Ljava/lang/String;-><init>([BLjava/nio/charset/Charset;)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 28
    .line 29
    .line 30
    const-string v1, ", TestCodes: "

    .line 31
    .line 32
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 33
    .line 34
    .line 35
    iget-object v1, p0, Llgy;->c:[I

    .line 36
    .line 37
    invoke-static {v1}, Ljava/util/Arrays;->toString([I)Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 42
    .line 43
    .line 44
    const-string v1, ", MendelPackages: "

    .line 45
    .line 46
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 47
    .line 48
    .line 49
    iget-object v1, p0, Llgy;->d:[Ljava/lang/String;

    .line 50
    .line 51
    invoke-static {v1}, Ljava/util/Arrays;->toString([Ljava/lang/Object;)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 56
    .line 57
    .line 58
    const-string v1, ", LogEvent: "

    .line 59
    .line 60
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 61
    .line 62
    .line 63
    iget-object v1, p0, Llgy;->q:Labpv;

    .line 64
    .line 65
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    const-string v1, ", , ExperimentIDs: "

    .line 69
    .line 70
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 71
    .line 72
    .line 73
    iget-object v1, p0, Llgy;->e:[I

    .line 74
    .line 75
    invoke-static {v1}, Ljava/util/Arrays;->toString([I)Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    move-result-object v1

    .line 79
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 80
    .line 81
    .line 82
    const-string v1, ", ExperimentTokens: "

    .line 83
    .line 84
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 85
    .line 86
    .line 87
    iget-object v1, p0, Llgy;->f:[[B

    .line 88
    .line 89
    invoke-static {v1}, Ljava/util/Arrays;->deepToString([Ljava/lang/Object;)Ljava/lang/String;

    .line 90
    .line 91
    .line 92
    move-result-object v1

    .line 93
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 94
    .line 95
    .line 96
    const-string v1, ", ExperimentTokensParcelables: "

    .line 97
    .line 98
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 99
    .line 100
    .line 101
    iget-object v1, p0, Llgy;->g:[Lmel;

    .line 102
    .line 103
    invoke-static {v1}, Ljava/util/Arrays;->toString([Ljava/lang/Object;)Ljava/lang/String;

    .line 104
    .line 105
    .line 106
    move-result-object v1

    .line 107
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 108
    .line 109
    .line 110
    const-string v1, ", MendelPackagesToFilter: "

    .line 111
    .line 112
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 113
    .line 114
    .line 115
    iget-object v1, p0, Llgy;->p:[Ljava/lang/String;

    .line 116
    .line 117
    invoke-static {v1}, Ljava/util/Arrays;->toString([Ljava/lang/Object;)Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object v1

    .line 121
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 122
    .line 123
    .line 124
    const-string v1, "AddPhenotypeExperimentTokens: "

    .line 125
    .line 126
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 127
    .line 128
    .line 129
    iget-boolean v1, p0, Llgy;->h:Z

    .line 130
    .line 131
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 132
    .line 133
    .line 134
    const-string v1, ", EventCode: "

    .line 135
    .line 136
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 137
    .line 138
    .line 139
    iget v1, p0, Llgy;->i:I

    .line 140
    .line 141
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 142
    .line 143
    .line 144
    const-string v1, ", UnserializedEventCode: "

    .line 145
    .line 146
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 147
    .line 148
    .line 149
    iget v1, p0, Llgy;->n:I

    .line 150
    .line 151
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 152
    .line 153
    .line 154
    const-string v1, ", "

    .line 155
    .line 156
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 157
    .line 158
    .line 159
    iget-object v2, p0, Llgy;->j:Llhj;

    .line 160
    .line 161
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 162
    .line 163
    .line 164
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 165
    .line 166
    .line 167
    iget-object v2, p0, Llgy;->k:Llhe;

    .line 168
    .line 169
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 170
    .line 171
    .line 172
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 173
    .line 174
    .line 175
    iget-object v2, p0, Llgy;->l:[B

    .line 176
    .line 177
    invoke-static {v2}, Ljava/util/Arrays;->toString([B)Ljava/lang/String;

    .line 178
    .line 179
    .line 180
    move-result-object v2

    .line 181
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 182
    .line 183
    .line 184
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 185
    .line 186
    .line 187
    iget-object p0, p0, Llgy;->m:Ljava/lang/Long;

    .line 188
    .line 189
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 190
    .line 191
    .line 192
    const/16 p0, 0x5d

    .line 193
    .line 194
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 195
    .line 196
    .line 197
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    return-object p0
.end method

.method public final writeToParcel(Landroid/os/Parcel;I)V
    .locals 3

    .line 1
    iget-object v0, p0, Llgy;->a:Llhp;

    .line 2
    .line 3
    const/16 v1, 0x4f45

    .line 4
    .line 5
    invoke-static {p1, v1}, Llqe;->n(Landroid/os/Parcel;I)I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const/4 v2, 0x2

    .line 10
    invoke-static {p1, v2, v0, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Llgy;->b:[B

    .line 14
    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    const/4 v2, 0x3

    .line 18
    invoke-static {p1, v2}, Llqe;->n(Landroid/os/Parcel;I)I

    .line 19
    .line 20
    .line 21
    move-result v2

    .line 22
    invoke-virtual {p1, v0}, Landroid/os/Parcel;->writeByteArray([B)V

    .line 23
    .line 24
    .line 25
    invoke-static {p1, v2}, Llqe;->o(Landroid/os/Parcel;I)V

    .line 26
    .line 27
    .line 28
    :cond_0
    iget-object v0, p0, Llgy;->c:[I

    .line 29
    .line 30
    if-eqz v0, :cond_1

    .line 31
    .line 32
    const/4 v2, 0x4

    .line 33
    invoke-static {p1, v2}, Llqe;->n(Landroid/os/Parcel;I)I

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    invoke-virtual {p1, v0}, Landroid/os/Parcel;->writeIntArray([I)V

    .line 38
    .line 39
    .line 40
    invoke-static {p1, v2}, Llqe;->o(Landroid/os/Parcel;I)V

    .line 41
    .line 42
    .line 43
    :cond_1
    iget-object v0, p0, Llgy;->d:[Ljava/lang/String;

    .line 44
    .line 45
    if-eqz v0, :cond_2

    .line 46
    .line 47
    const/4 v2, 0x5

    .line 48
    invoke-static {p1, v2}, Llqe;->n(Landroid/os/Parcel;I)I

    .line 49
    .line 50
    .line 51
    move-result v2

    .line 52
    invoke-virtual {p1, v0}, Landroid/os/Parcel;->writeStringArray([Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    invoke-static {p1, v2}, Llqe;->o(Landroid/os/Parcel;I)V

    .line 56
    .line 57
    .line 58
    :cond_2
    iget-object v0, p0, Llgy;->e:[I

    .line 59
    .line 60
    if-eqz v0, :cond_3

    .line 61
    .line 62
    const/4 v2, 0x6

    .line 63
    invoke-static {p1, v2}, Llqe;->n(Landroid/os/Parcel;I)I

    .line 64
    .line 65
    .line 66
    move-result v2

    .line 67
    invoke-virtual {p1, v0}, Landroid/os/Parcel;->writeIntArray([I)V

    .line 68
    .line 69
    .line 70
    invoke-static {p1, v2}, Llqe;->o(Landroid/os/Parcel;I)V

    .line 71
    .line 72
    .line 73
    :cond_3
    const/4 v0, 0x7

    .line 74
    iget-object v2, p0, Llgy;->f:[[B

    .line 75
    .line 76
    invoke-static {p1, v0, v2}, Llqe;->y(Landroid/os/Parcel;I[[B)V

    .line 77
    .line 78
    .line 79
    iget-boolean v0, p0, Llgy;->h:Z

    .line 80
    .line 81
    const v2, 0x40008

    .line 82
    .line 83
    .line 84
    invoke-virtual {p1, v2}, Landroid/os/Parcel;->writeInt(I)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {p1, v0}, Landroid/os/Parcel;->writeInt(I)V

    .line 88
    .line 89
    .line 90
    const/16 v0, 0x9

    .line 91
    .line 92
    iget-object v2, p0, Llgy;->g:[Lmel;

    .line 93
    .line 94
    invoke-static {p1, v0, v2, p2}, Llqe;->J(Landroid/os/Parcel;I[Landroid/os/Parcelable;I)V

    .line 95
    .line 96
    .line 97
    iget-object v0, p0, Llgy;->p:[Ljava/lang/String;

    .line 98
    .line 99
    if-nez v0, :cond_4

    .line 100
    .line 101
    sget-object v0, Llgy;->o:[Ljava/lang/String;

    .line 102
    .line 103
    :cond_4
    const/16 v2, 0xc

    .line 104
    .line 105
    invoke-static {p1, v2}, Llqe;->n(Landroid/os/Parcel;I)I

    .line 106
    .line 107
    .line 108
    move-result v2

    .line 109
    invoke-virtual {p1, v0}, Landroid/os/Parcel;->writeStringArray([Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    invoke-static {p1, v2}, Llqe;->o(Landroid/os/Parcel;I)V

    .line 113
    .line 114
    .line 115
    iget v0, p0, Llgy;->i:I

    .line 116
    .line 117
    const v2, 0x4000d

    .line 118
    .line 119
    .line 120
    invoke-virtual {p1, v2}, Landroid/os/Parcel;->writeInt(I)V

    .line 121
    .line 122
    .line 123
    invoke-virtual {p1, v0}, Landroid/os/Parcel;->writeInt(I)V

    .line 124
    .line 125
    .line 126
    const/16 v0, 0xe

    .line 127
    .line 128
    iget-object v2, p0, Llgy;->j:Llhj;

    .line 129
    .line 130
    invoke-static {p1, v0, v2, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 131
    .line 132
    .line 133
    const/16 v0, 0xf

    .line 134
    .line 135
    iget-object v2, p0, Llgy;->k:Llhe;

    .line 136
    .line 137
    invoke-static {p1, v0, v2, p2}, Llqe;->F(Landroid/os/Parcel;ILandroid/os/Parcelable;I)V

    .line 138
    .line 139
    .line 140
    iget-object p2, p0, Llgy;->l:[B

    .line 141
    .line 142
    if-eqz p2, :cond_5

    .line 143
    .line 144
    const/16 v0, 0x10

    .line 145
    .line 146
    invoke-static {p1, v0}, Llqe;->n(Landroid/os/Parcel;I)I

    .line 147
    .line 148
    .line 149
    move-result v0

    .line 150
    invoke-virtual {p1, p2}, Landroid/os/Parcel;->writeByteArray([B)V

    .line 151
    .line 152
    .line 153
    invoke-static {p1, v0}, Llqe;->o(Landroid/os/Parcel;I)V

    .line 154
    .line 155
    .line 156
    :cond_5
    const/16 p2, 0x11

    .line 157
    .line 158
    iget-object p0, p0, Llgy;->m:Ljava/lang/Long;

    .line 159
    .line 160
    invoke-static {p1, p2, p0}, Llqe;->E(Landroid/os/Parcel;ILjava/lang/Long;)V

    .line 161
    .line 162
    .line 163
    invoke-static {p1, v1}, Llqe;->o(Landroid/os/Parcel;I)V

    .line 164
    .line 165
    .line 166
    return-void
.end method
