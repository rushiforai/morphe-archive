.class public final Lacqm;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lacqm;

.field private static final f:[Lacqk;


# instance fields
.field final b:Z

.field public final c:[Ljava/lang/String;

.field public final d:[Ljava/lang/String;

.field public final e:Z


# direct methods
.method static constructor <clinit>()V
    .locals 8

    .line 1
    const/16 v0, 0x10

    .line 2
    .line 3
    new-array v0, v0, [Lacqk;

    .line 4
    .line 5
    sget-object v1, Lacqk;->aW:Lacqk;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    aput-object v1, v0, v2

    .line 9
    .line 10
    sget-object v1, Lacqk;->aX:Lacqk;

    .line 11
    .line 12
    const/4 v3, 0x1

    .line 13
    aput-object v1, v0, v3

    .line 14
    .line 15
    sget-object v1, Lacqk;->aY:Lacqk;

    .line 16
    .line 17
    const/4 v4, 0x2

    .line 18
    aput-object v1, v0, v4

    .line 19
    .line 20
    sget-object v1, Lacqk;->aK:Lacqk;

    .line 21
    .line 22
    const/4 v5, 0x3

    .line 23
    aput-object v1, v0, v5

    .line 24
    .line 25
    sget-object v1, Lacqk;->aO:Lacqk;

    .line 26
    .line 27
    const/4 v6, 0x4

    .line 28
    aput-object v1, v0, v6

    .line 29
    .line 30
    const/4 v1, 0x5

    .line 31
    sget-object v7, Lacqk;->aL:Lacqk;

    .line 32
    .line 33
    aput-object v7, v0, v1

    .line 34
    .line 35
    const/4 v1, 0x6

    .line 36
    sget-object v7, Lacqk;->aP:Lacqk;

    .line 37
    .line 38
    aput-object v7, v0, v1

    .line 39
    .line 40
    const/4 v1, 0x7

    .line 41
    sget-object v7, Lacqk;->aT:Lacqk;

    .line 42
    .line 43
    aput-object v7, v0, v1

    .line 44
    .line 45
    const/16 v1, 0x8

    .line 46
    .line 47
    sget-object v7, Lacqk;->aS:Lacqk;

    .line 48
    .line 49
    aput-object v7, v0, v1

    .line 50
    .line 51
    const/16 v1, 0x9

    .line 52
    .line 53
    sget-object v7, Lacqk;->av:Lacqk;

    .line 54
    .line 55
    aput-object v7, v0, v1

    .line 56
    .line 57
    const/16 v1, 0xa

    .line 58
    .line 59
    sget-object v7, Lacqk;->aw:Lacqk;

    .line 60
    .line 61
    aput-object v7, v0, v1

    .line 62
    .line 63
    const/16 v1, 0xb

    .line 64
    .line 65
    sget-object v7, Lacqk;->U:Lacqk;

    .line 66
    .line 67
    aput-object v7, v0, v1

    .line 68
    .line 69
    const/16 v1, 0xc

    .line 70
    .line 71
    sget-object v7, Lacqk;->V:Lacqk;

    .line 72
    .line 73
    aput-object v7, v0, v1

    .line 74
    .line 75
    const/16 v1, 0xd

    .line 76
    .line 77
    sget-object v7, Lacqk;->D:Lacqk;

    .line 78
    .line 79
    aput-object v7, v0, v1

    .line 80
    .line 81
    const/16 v1, 0xe

    .line 82
    .line 83
    sget-object v7, Lacqk;->H:Lacqk;

    .line 84
    .line 85
    aput-object v7, v0, v1

    .line 86
    .line 87
    const/16 v1, 0xf

    .line 88
    .line 89
    sget-object v7, Lacqk;->h:Lacqk;

    .line 90
    .line 91
    aput-object v7, v0, v1

    .line 92
    .line 93
    sput-object v0, Lacqm;->f:[Lacqk;

    .line 94
    .line 95
    new-instance v1, Lacql;

    .line 96
    .line 97
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 98
    .line 99
    .line 100
    invoke-virtual {v1, v0}, Lacql;->a([Lacqk;)V

    .line 101
    .line 102
    .line 103
    new-array v0, v4, [Lacqv;

    .line 104
    .line 105
    sget-object v7, Lacqv;->a:Lacqv;

    .line 106
    .line 107
    aput-object v7, v0, v2

    .line 108
    .line 109
    sget-object v7, Lacqv;->b:Lacqv;

    .line 110
    .line 111
    aput-object v7, v0, v3

    .line 112
    .line 113
    invoke-virtual {v1, v0}, Lacql;->c([Lacqv;)V

    .line 114
    .line 115
    .line 116
    invoke-virtual {v1}, Lacql;->b()V

    .line 117
    .line 118
    .line 119
    new-instance v0, Lacqm;

    .line 120
    .line 121
    invoke-direct {v0, v1}, Lacqm;-><init>(Lacql;)V

    .line 122
    .line 123
    .line 124
    sput-object v0, Lacqm;->a:Lacqm;

    .line 125
    .line 126
    new-instance v1, Lacql;

    .line 127
    .line 128
    invoke-direct {v1, v0}, Lacql;-><init>(Lacqm;)V

    .line 129
    .line 130
    .line 131
    new-array v0, v6, [Lacqv;

    .line 132
    .line 133
    sget-object v6, Lacqv;->a:Lacqv;

    .line 134
    .line 135
    aput-object v6, v0, v2

    .line 136
    .line 137
    sget-object v2, Lacqv;->b:Lacqv;

    .line 138
    .line 139
    aput-object v2, v0, v3

    .line 140
    .line 141
    sget-object v2, Lacqv;->c:Lacqv;

    .line 142
    .line 143
    aput-object v2, v0, v4

    .line 144
    .line 145
    sget-object v2, Lacqv;->d:Lacqv;

    .line 146
    .line 147
    aput-object v2, v0, v5

    .line 148
    .line 149
    invoke-virtual {v1, v0}, Lacql;->c([Lacqv;)V

    .line 150
    .line 151
    .line 152
    invoke-virtual {v1}, Lacql;->b()V

    .line 153
    .line 154
    .line 155
    return-void
.end method

.method public constructor <init>(Lacql;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput-boolean v0, p0, Lacqm;->b:Z

    .line 6
    .line 7
    iget-object v0, p1, Lacql;->a:[Ljava/lang/String;

    .line 8
    .line 9
    iput-object v0, p0, Lacqm;->c:[Ljava/lang/String;

    .line 10
    .line 11
    iget-object v0, p1, Lacql;->b:[Ljava/lang/String;

    .line 12
    .line 13
    iput-object v0, p0, Lacqm;->d:[Ljava/lang/String;

    .line 14
    .line 15
    iget-boolean p1, p1, Lacql;->c:Z

    .line 16
    .line 17
    iput-boolean p1, p0, Lacqm;->e:Z

    .line 18
    .line 19
    return-void
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    instance-of v0, p1, Lacqm;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    const/4 v0, 0x1

    .line 7
    if-eq p1, p0, :cond_0

    .line 8
    .line 9
    check-cast p1, Lacqm;

    .line 10
    .line 11
    iget-boolean v2, p1, Lacqm;->b:Z

    .line 12
    .line 13
    iget-object v2, p0, Lacqm;->c:[Ljava/lang/String;

    .line 14
    .line 15
    iget-object v3, p1, Lacqm;->c:[Ljava/lang/String;

    .line 16
    .line 17
    invoke-static {v2, v3}, Ljava/util/Arrays;->equals([Ljava/lang/Object;[Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    if-eqz v2, :cond_1

    .line 22
    .line 23
    iget-object v2, p0, Lacqm;->d:[Ljava/lang/String;

    .line 24
    .line 25
    iget-object v3, p1, Lacqm;->d:[Ljava/lang/String;

    .line 26
    .line 27
    invoke-static {v2, v3}, Ljava/util/Arrays;->equals([Ljava/lang/Object;[Ljava/lang/Object;)Z

    .line 28
    .line 29
    .line 30
    move-result v2

    .line 31
    if-eqz v2, :cond_1

    .line 32
    .line 33
    iget-boolean p0, p0, Lacqm;->e:Z

    .line 34
    .line 35
    iget-boolean p1, p1, Lacqm;->e:Z

    .line 36
    .line 37
    if-ne p0, p1, :cond_1

    .line 38
    .line 39
    :cond_0
    move v1, v0

    .line 40
    :cond_1
    return v1
.end method

.method public final hashCode()I
    .locals 2

    .line 1
    iget-object v0, p0, Lacqm;->c:[Ljava/lang/String;

    .line 2
    .line 3
    invoke-static {v0}, Ljava/util/Arrays;->hashCode([Ljava/lang/Object;)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    add-int/lit16 v0, v0, 0x20f

    .line 8
    .line 9
    iget-object v1, p0, Lacqm;->d:[Ljava/lang/String;

    .line 10
    .line 11
    mul-int/lit8 v0, v0, 0x1f

    .line 12
    .line 13
    invoke-static {v1}, Ljava/util/Arrays;->hashCode([Ljava/lang/Object;)I

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    add-int/2addr v0, v1

    .line 18
    iget-boolean p0, p0, Lacqm;->e:Z

    .line 19
    .line 20
    mul-int/lit8 v0, v0, 0x1f

    .line 21
    .line 22
    xor-int/lit8 p0, p0, 0x1

    .line 23
    .line 24
    add-int/2addr v0, p0

    .line 25
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 8

    .line 1
    iget-object v0, p0, Lacqm;->c:[Ljava/lang/String;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    goto :goto_2

    .line 8
    :cond_0
    array-length v2, v0

    .line 9
    new-array v3, v2, [Lacqk;

    .line 10
    .line 11
    move v4, v1

    .line 12
    :goto_0
    if-ge v4, v2, :cond_2

    .line 13
    .line 14
    aget-object v5, v0, v4

    .line 15
    .line 16
    sget-object v6, Lacqk;->a:Lacqk;

    .line 17
    .line 18
    const-string v6, "SSL_"

    .line 19
    .line 20
    invoke-virtual {v5, v6}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 21
    .line 22
    .line 23
    move-result v6

    .line 24
    if-eqz v6, :cond_1

    .line 25
    .line 26
    const/4 v6, 0x4

    .line 27
    invoke-virtual {v5, v6}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object v5

    .line 31
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v5

    .line 35
    const-string v6, "TLS_"

    .line 36
    .line 37
    invoke-virtual {v6, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v5

    .line 41
    invoke-static {v5}, Lacqk;->a(Ljava/lang/String;)Lacqk;

    .line 42
    .line 43
    .line 44
    move-result-object v5

    .line 45
    goto :goto_1

    .line 46
    :cond_1
    invoke-static {v5}, Lacqk;->a(Ljava/lang/String;)Lacqk;

    .line 47
    .line 48
    .line 49
    move-result-object v5

    .line 50
    :goto_1
    aput-object v5, v3, v4

    .line 51
    .line 52
    add-int/lit8 v4, v4, 0x1

    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_2
    invoke-static {v3}, Lacqw;->a([Ljava/lang/Object;)Ljava/util/List;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    :goto_2
    if-nez v0, :cond_3

    .line 60
    .line 61
    const-string v0, "[use default]"

    .line 62
    .line 63
    goto :goto_3

    .line 64
    :cond_3
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    :goto_3
    iget-object v2, p0, Lacqm;->d:[Ljava/lang/String;

    .line 69
    .line 70
    array-length v3, v2

    .line 71
    new-array v4, v3, [Lacqv;

    .line 72
    .line 73
    :goto_4
    if-ge v1, v3, :cond_9

    .line 74
    .line 75
    aget-object v5, v2, v1

    .line 76
    .line 77
    const-string v6, "TLSv1.3"

    .line 78
    .line 79
    invoke-virtual {v6, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 80
    .line 81
    .line 82
    move-result v6

    .line 83
    sget-object v7, Lacqv;->a:Lacqv;

    .line 84
    .line 85
    if-eqz v6, :cond_4

    .line 86
    .line 87
    sget-object v5, Lacqv;->a:Lacqv;

    .line 88
    .line 89
    goto :goto_5

    .line 90
    :cond_4
    const-string v6, "TLSv1.2"

    .line 91
    .line 92
    invoke-virtual {v6, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 93
    .line 94
    .line 95
    move-result v6

    .line 96
    if-eqz v6, :cond_5

    .line 97
    .line 98
    sget-object v5, Lacqv;->b:Lacqv;

    .line 99
    .line 100
    goto :goto_5

    .line 101
    :cond_5
    const-string v6, "TLSv1.1"

    .line 102
    .line 103
    invoke-virtual {v6, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 104
    .line 105
    .line 106
    move-result v6

    .line 107
    if-eqz v6, :cond_6

    .line 108
    .line 109
    sget-object v5, Lacqv;->c:Lacqv;

    .line 110
    .line 111
    goto :goto_5

    .line 112
    :cond_6
    const-string v6, "TLSv1"

    .line 113
    .line 114
    invoke-virtual {v6, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 115
    .line 116
    .line 117
    move-result v6

    .line 118
    if-eqz v6, :cond_7

    .line 119
    .line 120
    sget-object v5, Lacqv;->d:Lacqv;

    .line 121
    .line 122
    goto :goto_5

    .line 123
    :cond_7
    const-string v6, "SSLv3"

    .line 124
    .line 125
    invoke-virtual {v6, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 126
    .line 127
    .line 128
    move-result v6

    .line 129
    if-eqz v6, :cond_8

    .line 130
    .line 131
    sget-object v5, Lacqv;->e:Lacqv;

    .line 132
    .line 133
    :goto_5
    aput-object v5, v4, v1

    .line 134
    .line 135
    add-int/lit8 v1, v1, 0x1

    .line 136
    .line 137
    goto :goto_4

    .line 138
    :cond_8
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 139
    .line 140
    .line 141
    move-result-object p0

    .line 142
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 143
    .line 144
    const-string v1, "Unexpected TLS version: "

    .line 145
    .line 146
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 147
    .line 148
    .line 149
    move-result-object p0

    .line 150
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 151
    .line 152
    .line 153
    throw v0

    .line 154
    :cond_9
    invoke-static {v4}, Lacqw;->a([Ljava/lang/Object;)Ljava/util/List;

    .line 155
    .line 156
    .line 157
    move-result-object v1

    .line 158
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 159
    .line 160
    .line 161
    move-result-object v1

    .line 162
    iget-boolean p0, p0, Lacqm;->e:Z

    .line 163
    .line 164
    new-instance v2, Ljava/lang/StringBuilder;

    .line 165
    .line 166
    const-string v3, "ConnectionSpec(cipherSuites="

    .line 167
    .line 168
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 169
    .line 170
    .line 171
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 172
    .line 173
    .line 174
    const-string v0, ", tlsVersions="

    .line 175
    .line 176
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 177
    .line 178
    .line 179
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 180
    .line 181
    .line 182
    const-string v0, ", supportsTlsExtensions="

    .line 183
    .line 184
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 185
    .line 186
    .line 187
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 188
    .line 189
    .line 190
    const/16 p0, 0x29

    .line 191
    .line 192
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 193
    .line 194
    .line 195
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 196
    .line 197
    .line 198
    move-result-object p0

    .line 199
    return-object p0
.end method
