.class public final Labsf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labqy;


# static fields
.field public static final a:Labsf;

.field private static final b:Labqz;

.field private static final c:Labqz;

.field private static final d:Labqz;

.field private static final e:Labqz;

.field private static final f:Labqz;

.field private static final g:Labqz;

.field private static final h:Labqz;

.field private static final i:Labqz;

.field private static final j:Labqz;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Labsf;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Labsf;->a:Labsf;

    .line 7
    .line 8
    new-instance v0, Labru;

    .line 9
    .line 10
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    sput-object v0, Labsf;->b:Labqz;

    .line 14
    .line 15
    new-instance v0, Labrv;

    .line 16
    .line 17
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 18
    .line 19
    .line 20
    sput-object v0, Labsf;->c:Labqz;

    .line 21
    .line 22
    new-instance v0, Labrw;

    .line 23
    .line 24
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 25
    .line 26
    .line 27
    sput-object v0, Labsf;->d:Labqz;

    .line 28
    .line 29
    new-instance v0, Labrx;

    .line 30
    .line 31
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 32
    .line 33
    .line 34
    sput-object v0, Labsf;->e:Labqz;

    .line 35
    .line 36
    new-instance v0, Labrz;

    .line 37
    .line 38
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 39
    .line 40
    .line 41
    sput-object v0, Labsf;->f:Labqz;

    .line 42
    .line 43
    new-instance v0, Labsa;

    .line 44
    .line 45
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 46
    .line 47
    .line 48
    sput-object v0, Labsf;->g:Labqz;

    .line 49
    .line 50
    new-instance v0, Labsb;

    .line 51
    .line 52
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 53
    .line 54
    .line 55
    sput-object v0, Labsf;->h:Labqz;

    .line 56
    .line 57
    new-instance v0, Labsd;

    .line 58
    .line 59
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 60
    .line 61
    .line 62
    sput-object v0, Labsf;->i:Labqz;

    .line 63
    .line 64
    new-instance v0, Labse;

    .line 65
    .line 66
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 67
    .line 68
    .line 69
    sput-object v0, Labsf;->j:Labqz;

    .line 70
    .line 71
    return-void
.end method

.method public static final b(Labre;Ljava/lang/String;II)I
    .locals 3

    .line 1
    invoke-virtual {p0}, Labre;->b()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-gt p2, v0, :cond_0

    .line 6
    .line 7
    if-gt v0, p3, :cond_0

    .line 8
    .line 9
    return v0

    .line 10
    :cond_0
    new-instance p2, Labrb;

    .line 11
    .line 12
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 13
    .line 14
    .line 15
    move-result-object p3

    .line 16
    const/4 v0, 0x3

    .line 17
    new-array v1, v0, [Ljava/lang/Object;

    .line 18
    .line 19
    const/4 v2, 0x1

    .line 20
    aput-object p3, v1, v2

    .line 21
    .line 22
    invoke-virtual {p0}, Labre;->d()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    const/4 p3, 0x0

    .line 27
    aput-object p1, v1, p3

    .line 28
    .line 29
    const/4 p1, 0x2

    .line 30
    aput-object p0, v1, p1

    .line 31
    .line 32
    invoke-static {v1, v0}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    const-string p1, "Expected %s but was %s at path %s"

    .line 37
    .line 38
    invoke-static {p1, p0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    const-string p1, "format(...)"

    .line 43
    .line 44
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    invoke-direct {p2, p0}, Labrb;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    throw p2
.end method


# virtual methods
.method public final a(Ljava/lang/reflect/Type;Ljava/util/Set;Labrt;)Labqz;
    .locals 0

    .line 1
    const-string p0, "type"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p0, "annotations"

    .line 7
    .line 8
    invoke-static {p2, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-interface {p2}, Ljava/util/Collection;->isEmpty()Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-eqz p0, :cond_13

    .line 16
    .line 17
    sget-object p0, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 18
    .line 19
    if-ne p1, p0, :cond_0

    .line 20
    .line 21
    sget-object p0, Labsf;->b:Labqz;

    .line 22
    .line 23
    return-object p0

    .line 24
    :cond_0
    sget-object p0, Ljava/lang/Byte;->TYPE:Ljava/lang/Class;

    .line 25
    .line 26
    if-ne p1, p0, :cond_1

    .line 27
    .line 28
    sget-object p0, Labsf;->c:Labqz;

    .line 29
    .line 30
    return-object p0

    .line 31
    :cond_1
    sget-object p0, Ljava/lang/Character;->TYPE:Ljava/lang/Class;

    .line 32
    .line 33
    if-ne p1, p0, :cond_2

    .line 34
    .line 35
    sget-object p0, Labsf;->d:Labqz;

    .line 36
    .line 37
    return-object p0

    .line 38
    :cond_2
    sget-object p0, Ljava/lang/Double;->TYPE:Ljava/lang/Class;

    .line 39
    .line 40
    if-ne p1, p0, :cond_3

    .line 41
    .line 42
    sget-object p0, Labsf;->e:Labqz;

    .line 43
    .line 44
    return-object p0

    .line 45
    :cond_3
    sget-object p0, Ljava/lang/Float;->TYPE:Ljava/lang/Class;

    .line 46
    .line 47
    if-ne p1, p0, :cond_4

    .line 48
    .line 49
    sget-object p0, Labsf;->f:Labqz;

    .line 50
    .line 51
    return-object p0

    .line 52
    :cond_4
    sget-object p0, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 53
    .line 54
    if-ne p1, p0, :cond_5

    .line 55
    .line 56
    sget-object p0, Labsf;->g:Labqz;

    .line 57
    .line 58
    return-object p0

    .line 59
    :cond_5
    sget-object p0, Ljava/lang/Long;->TYPE:Ljava/lang/Class;

    .line 60
    .line 61
    if-ne p1, p0, :cond_6

    .line 62
    .line 63
    sget-object p0, Labsf;->h:Labqz;

    .line 64
    .line 65
    goto :goto_1

    .line 66
    :cond_6
    sget-object p0, Ljava/lang/Short;->TYPE:Ljava/lang/Class;

    .line 67
    .line 68
    if-ne p1, p0, :cond_7

    .line 69
    .line 70
    sget-object p0, Labsf;->i:Labqz;

    .line 71
    .line 72
    goto :goto_1

    .line 73
    :cond_7
    const-class p0, Ljava/lang/Boolean;

    .line 74
    .line 75
    if-ne p1, p0, :cond_8

    .line 76
    .line 77
    sget-object p0, Labsf;->b:Labqz;

    .line 78
    .line 79
    goto :goto_0

    .line 80
    :cond_8
    const-class p0, Ljava/lang/Byte;

    .line 81
    .line 82
    if-ne p1, p0, :cond_9

    .line 83
    .line 84
    sget-object p0, Labsf;->c:Labqz;

    .line 85
    .line 86
    goto :goto_0

    .line 87
    :cond_9
    const-class p0, Ljava/lang/Character;

    .line 88
    .line 89
    if-ne p1, p0, :cond_a

    .line 90
    .line 91
    sget-object p0, Labsf;->d:Labqz;

    .line 92
    .line 93
    goto :goto_0

    .line 94
    :cond_a
    const-class p0, Ljava/lang/Double;

    .line 95
    .line 96
    if-ne p1, p0, :cond_b

    .line 97
    .line 98
    sget-object p0, Labsf;->e:Labqz;

    .line 99
    .line 100
    goto :goto_0

    .line 101
    :cond_b
    const-class p0, Ljava/lang/Float;

    .line 102
    .line 103
    if-ne p1, p0, :cond_c

    .line 104
    .line 105
    sget-object p0, Labsf;->f:Labqz;

    .line 106
    .line 107
    goto :goto_0

    .line 108
    :cond_c
    const-class p0, Ljava/lang/Integer;

    .line 109
    .line 110
    if-ne p1, p0, :cond_d

    .line 111
    .line 112
    sget-object p0, Labsf;->g:Labqz;

    .line 113
    .line 114
    goto :goto_0

    .line 115
    :cond_d
    const-class p0, Ljava/lang/Long;

    .line 116
    .line 117
    if-ne p1, p0, :cond_e

    .line 118
    .line 119
    sget-object p0, Labsf;->h:Labqz;

    .line 120
    .line 121
    goto :goto_0

    .line 122
    :cond_e
    const-class p0, Ljava/lang/Short;

    .line 123
    .line 124
    if-ne p1, p0, :cond_f

    .line 125
    .line 126
    sget-object p0, Labsf;->i:Labqz;

    .line 127
    .line 128
    goto :goto_0

    .line 129
    :cond_f
    const-class p0, Ljava/lang/String;

    .line 130
    .line 131
    if-ne p1, p0, :cond_10

    .line 132
    .line 133
    sget-object p0, Labsf;->j:Labqz;

    .line 134
    .line 135
    :goto_0
    invoke-virtual {p0}, Labqz;->d()Labqz;

    .line 136
    .line 137
    .line 138
    move-result-object p0

    .line 139
    goto :goto_1

    .line 140
    :cond_10
    const-class p0, Ljava/lang/Object;

    .line 141
    .line 142
    if-ne p1, p0, :cond_11

    .line 143
    .line 144
    new-instance p0, Labsc;

    .line 145
    .line 146
    invoke-direct {p0, p3}, Labsc;-><init>(Labrt;)V

    .line 147
    .line 148
    .line 149
    invoke-virtual {p0}, Labqz;->d()Labqz;

    .line 150
    .line 151
    .line 152
    move-result-object p0

    .line 153
    goto :goto_1

    .line 154
    :cond_11
    invoke-static {p1}, Laajx;->a(Ljava/lang/reflect/Type;)Ljava/lang/Class;

    .line 155
    .line 156
    .line 157
    move-result-object p0

    .line 158
    invoke-static {p3, p1, p0}, Labsj;->a(Labrt;Ljava/lang/reflect/Type;Ljava/lang/Class;)Labqz;

    .line 159
    .line 160
    .line 161
    move-result-object p1

    .line 162
    if-eqz p1, :cond_12

    .line 163
    .line 164
    move-object p0, p1

    .line 165
    goto :goto_1

    .line 166
    :cond_12
    invoke-virtual {p0}, Ljava/lang/Class;->isEnum()Z

    .line 167
    .line 168
    .line 169
    move-result p1

    .line 170
    if-eqz p1, :cond_13

    .line 171
    .line 172
    new-instance p1, Labry;

    .line 173
    .line 174
    const-string p2, "null cannot be cast to non-null type java.lang.Class<out kotlin.Enum<*>>"

    .line 175
    .line 176
    invoke-static {p0, p2}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 177
    .line 178
    .line 179
    invoke-direct {p1, p0}, Labry;-><init>(Ljava/lang/Class;)V

    .line 180
    .line 181
    .line 182
    invoke-virtual {p1}, Labqz;->d()Labqz;

    .line 183
    .line 184
    .line 185
    move-result-object p0

    .line 186
    goto :goto_1

    .line 187
    :cond_13
    const/4 p0, 0x0

    .line 188
    :goto_1
    return-object p0
.end method
