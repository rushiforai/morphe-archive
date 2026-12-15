.class public final Lrru;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final d:Lwsg;

.field private static final e:Lwsg;

.field private static final f:Lj$/util/concurrent/ConcurrentHashMap;


# instance fields
.field public final a:Lwyx;

.field public final b:[I

.field public final c:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const/16 v0, 0x2e

    .line 2
    .line 3
    invoke-static {v0}, Lwsg;->b(C)Lwsg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lrru;->d:Lwsg;

    .line 8
    .line 9
    const/16 v0, 0x3a

    .line 10
    .line 11
    invoke-static {v0}, Lwsg;->b(C)Lwsg;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lrru;->e:Lwsg;

    .line 16
    .line 17
    new-instance v0, Lj$/util/concurrent/ConcurrentHashMap;

    .line 18
    .line 19
    const/16 v1, 0x400

    .line 20
    .line 21
    invoke-direct {v0, v1}, Lj$/util/concurrent/ConcurrentHashMap;-><init>(I)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lrru;->f:Lj$/util/concurrent/ConcurrentHashMap;

    .line 25
    .line 26
    return-void
.end method

.method public constructor <init>(Lwyx;[I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lrru;->a:Lwyx;

    .line 5
    .line 6
    iput-object p2, p0, Lrru;->b:[I

    .line 7
    .line 8
    invoke-virtual {p1}, Lwyx;->size()I

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    array-length p2, p2

    .line 13
    add-int/2addr p1, p2

    .line 14
    iput p1, p0, Lrru;->c:I

    .line 15
    .line 16
    return-void
.end method

.method static a(Ljava/lang/String;)Lrru;
    .locals 10

    .line 1
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-nez v0, :cond_7

    .line 7
    .line 8
    sget-object v0, Lrru;->f:Lj$/util/concurrent/ConcurrentHashMap;

    .line 9
    .line 10
    invoke-virtual {v0, p0}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    check-cast v2, Lrru;

    .line 15
    .line 16
    if-nez v2, :cond_6

    .line 17
    .line 18
    const/16 v2, 0x3a

    .line 19
    .line 20
    invoke-virtual {p0, v2}, Ljava/lang/String;->indexOf(I)I

    .line 21
    .line 22
    .line 23
    move-result v3

    .line 24
    const/4 v4, 0x0

    .line 25
    const/4 v5, -0x1

    .line 26
    if-ne v3, v5, :cond_0

    .line 27
    .line 28
    move-object v6, p0

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    invoke-virtual {p0, v4, v3}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v6

    .line 34
    :goto_0
    const-string v7, "."

    .line 35
    .line 36
    invoke-virtual {v6, v7}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 37
    .line 38
    .line 39
    move-result v7

    .line 40
    const-string v8, "Invalid class selector: %s"

    .line 41
    .line 42
    const/4 v9, 0x1

    .line 43
    if-nez v7, :cond_1

    .line 44
    .line 45
    new-array v2, v9, [Ljava/lang/Object;

    .line 46
    .line 47
    aput-object p0, v2, v4

    .line 48
    .line 49
    invoke-static {v8, v2}, Lrvl;->l(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    goto/16 :goto_3

    .line 53
    .line 54
    :cond_1
    const/16 v7, 0x2e

    .line 55
    .line 56
    invoke-virtual {v6, v7, v9}, Ljava/lang/String;->indexOf(II)I

    .line 57
    .line 58
    .line 59
    move-result v7

    .line 60
    if-ne v7, v5, :cond_2

    .line 61
    .line 62
    invoke-virtual {v6, v9}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object v6

    .line 66
    new-array v7, v9, [Ljava/lang/Object;

    .line 67
    .line 68
    aput-object v6, v7, v4

    .line 69
    .line 70
    invoke-static {v7, v9}, Lxku;->y([Ljava/lang/Object;I)V

    .line 71
    .line 72
    .line 73
    new-instance v6, Lxed;

    .line 74
    .line 75
    invoke-direct {v6, v7, v9}, Lxed;-><init>([Ljava/lang/Object;I)V

    .line 76
    .line 77
    .line 78
    goto :goto_1

    .line 79
    :cond_2
    sget-object v7, Lrru;->d:Lwsg;

    .line 80
    .line 81
    invoke-virtual {v6, v9}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 82
    .line 83
    .line 84
    move-result-object v6

    .line 85
    invoke-virtual {v7, v6}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 86
    .line 87
    .line 88
    move-result-object v6

    .line 89
    invoke-static {v6}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 90
    .line 91
    .line 92
    move-result-object v6

    .line 93
    :goto_1
    const-string v7, ""

    .line 94
    .line 95
    invoke-virtual {v6, v7}, Lwyx;->contains(Ljava/lang/Object;)Z

    .line 96
    .line 97
    .line 98
    move-result v7

    .line 99
    if-eqz v7, :cond_3

    .line 100
    .line 101
    new-array v2, v9, [Ljava/lang/Object;

    .line 102
    .line 103
    aput-object p0, v2, v4

    .line 104
    .line 105
    invoke-static {v8, v2}, Lrvl;->l(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 106
    .line 107
    .line 108
    goto :goto_3

    .line 109
    :cond_3
    if-ne v3, v5, :cond_4

    .line 110
    .line 111
    sget-object v1, Lnih;->b:[I

    .line 112
    .line 113
    goto :goto_2

    .line 114
    :cond_4
    add-int/2addr v3, v9

    .line 115
    invoke-virtual {p0, v2, v3}, Ljava/lang/String;->indexOf(II)I

    .line 116
    .line 117
    .line 118
    move-result v1

    .line 119
    if-ne v1, v5, :cond_5

    .line 120
    .line 121
    invoke-virtual {p0, v3}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 122
    .line 123
    .line 124
    move-result-object v1

    .line 125
    invoke-static {v1}, Lrru;->d(Ljava/lang/String;)[I

    .line 126
    .line 127
    .line 128
    move-result-object v1

    .line 129
    goto :goto_2

    .line 130
    :cond_5
    sget-object v1, Lrru;->e:Lwsg;

    .line 131
    .line 132
    invoke-virtual {p0, v3}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 133
    .line 134
    .line 135
    move-result-object v2

    .line 136
    invoke-virtual {v1, v2}, Lwsg;->i(Ljava/lang/CharSequence;)Lj$/util/stream/Stream;

    .line 137
    .line 138
    .line 139
    move-result-object v1

    .line 140
    new-instance v2, Lovl;

    .line 141
    .line 142
    const/16 v3, 0x13

    .line 143
    .line 144
    invoke-direct {v2, v3}, Lovl;-><init>(I)V

    .line 145
    .line 146
    .line 147
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 148
    .line 149
    .line 150
    move-result-object v1

    .line 151
    new-instance v2, Lovl;

    .line 152
    .line 153
    const/16 v3, 0x14

    .line 154
    .line 155
    invoke-direct {v2, v3}, Lovl;-><init>(I)V

    .line 156
    .line 157
    .line 158
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->flatMapToInt(Ljava/util/function/Function;)Lj$/util/stream/IntStream;

    .line 159
    .line 160
    .line 161
    move-result-object v1

    .line 162
    invoke-interface {v1}, Lj$/util/stream/IntStream;->toArray()[I

    .line 163
    .line 164
    .line 165
    move-result-object v1

    .line 166
    :goto_2
    new-instance v2, Lrru;

    .line 167
    .line 168
    invoke-direct {v2, v6, v1}, Lrru;-><init>(Lwyx;[I)V

    .line 169
    .line 170
    .line 171
    move-object v1, v2

    .line 172
    :goto_3
    if-eqz v1, :cond_7

    .line 173
    .line 174
    invoke-virtual {v0, p0, v1}, Lj$/util/concurrent/ConcurrentHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 175
    .line 176
    .line 177
    goto :goto_4

    .line 178
    :cond_6
    move-object v1, v2

    .line 179
    :cond_7
    :goto_4
    return-object v1
.end method

.method public static d(Ljava/lang/String;)[I
    .locals 2

    .line 1
    invoke-virtual {p0}, Ljava/lang/String;->hashCode()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    sparse-switch v0, :sswitch_data_0

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :sswitch_0
    const-string v0, "selected"

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    sget-object p0, Lruk;->b:[I

    .line 18
    .line 19
    return-object p0

    .line 20
    :sswitch_1
    const-string v0, "hovered"

    .line 21
    .line 22
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-eqz v0, :cond_0

    .line 27
    .line 28
    sget-object p0, Lruk;->e:[I

    .line 29
    .line 30
    return-object p0

    .line 31
    :sswitch_2
    const-string v0, "activated"

    .line 32
    .line 33
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    if-eqz v0, :cond_0

    .line 38
    .line 39
    sget-object p0, Lruk;->c:[I

    .line 40
    .line 41
    return-object p0

    .line 42
    :sswitch_3
    const-string v0, "pressed"

    .line 43
    .line 44
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 45
    .line 46
    .line 47
    move-result v0

    .line 48
    if-eqz v0, :cond_0

    .line 49
    .line 50
    sget-object p0, Lruk;->a:[I

    .line 51
    .line 52
    return-object p0

    .line 53
    :sswitch_4
    const-string v0, "enabled"

    .line 54
    .line 55
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 56
    .line 57
    .line 58
    move-result v0

    .line 59
    if-eqz v0, :cond_0

    .line 60
    .line 61
    sget-object p0, Lruk;->d:[I

    .line 62
    .line 63
    return-object p0

    .line 64
    :cond_0
    :goto_0
    const/4 v0, 0x1

    .line 65
    new-array v0, v0, [Ljava/lang/Object;

    .line 66
    .line 67
    const/4 v1, 0x0

    .line 68
    aput-object p0, v0, v1

    .line 69
    .line 70
    const-string p0, "Invalid state selector: %s"

    .line 71
    .line 72
    invoke-static {p0, v0}, Lrvl;->l(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    sget-object p0, Lnih;->b:[I

    .line 76
    .line 77
    return-object p0

    .line 78
    nop

    .line 79
    :sswitch_data_0
    .sparse-switch
        -0x5ff074bf -> :sswitch_4
        -0x12f853de -> :sswitch_3
        0xc2ec9d1 -> :sswitch_2
        0x41a076db -> :sswitch_1
        0x4705f29b -> :sswitch_0
    .end sparse-switch
.end method


# virtual methods
.method public final b()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lrru;->a:Lwyx;

    .line 2
    .line 3
    invoke-static {p0}, Lwcs;->az(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/lang/String;

    .line 8
    .line 9
    return-object p0
.end method

.method final c(Ljava/util/Set;)Z
    .locals 2

    .line 1
    iget-object p0, p0, Lrru;->a:Lwyx;

    .line 2
    .line 3
    invoke-virtual {p0}, Lwyx;->size()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    add-int/lit8 v0, v0, -0x1

    .line 8
    .line 9
    :goto_0
    if-ltz v0, :cond_1

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Lwyx;->get(I)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-interface {p1, v1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-nez v1, :cond_0

    .line 20
    .line 21
    const/4 p0, 0x0

    .line 22
    goto :goto_1

    .line 23
    :cond_0
    add-int/lit8 v0, v0, -0x1

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_1
    const/4 p0, 0x1

    .line 27
    :goto_1
    return p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Lrru;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Lrru;

    .line 10
    .line 11
    iget v1, p0, Lrru;->c:I

    .line 12
    .line 13
    iget v3, p1, Lrru;->c:I

    .line 14
    .line 15
    if-ne v1, v3, :cond_0

    .line 16
    .line 17
    iget-object v1, p0, Lrru;->a:Lwyx;

    .line 18
    .line 19
    iget-object v3, p1, Lrru;->a:Lwyx;

    .line 20
    .line 21
    invoke-static {v1, v3}, Lwcs;->ae(Ljava/util/List;Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-eqz v1, :cond_0

    .line 26
    .line 27
    iget-object p0, p0, Lrru;->b:[I

    .line 28
    .line 29
    iget-object p1, p1, Lrru;->b:[I

    .line 30
    .line 31
    invoke-static {p0, p1}, Ljava/util/Arrays;->equals([I[I)Z

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    if-nez p0, :cond_1

    .line 36
    .line 37
    :cond_0
    move v0, v2

    .line 38
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 3

    .line 1
    iget-object v0, p0, Lrru;->a:Lwyx;

    .line 2
    .line 3
    iget-object p0, p0, Lrru;->b:[I

    .line 4
    .line 5
    invoke-static {p0}, Ljava/util/Arrays;->hashCode([I)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    const/4 v1, 0x2

    .line 14
    new-array v1, v1, [Ljava/lang/Object;

    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    aput-object v0, v1, v2

    .line 18
    .line 19
    const/4 v0, 0x1

    .line 20
    aput-object p0, v1, v0

    .line 21
    .line 22
    invoke-static {v1}, Lj$/util/Objects;->hash([Ljava/lang/Object;)I

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    return p0
.end method
