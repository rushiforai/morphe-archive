.class final Lvci;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lvcj;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lvci;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final synthetic a(Laayh;)Ljava/lang/String;
    .locals 1

    .line 1
    iget p0, p0, Lvci;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_0

    .line 7
    .line 8
    check-cast p1, Laaxb;

    .line 9
    .line 10
    iget-object p0, p1, Laaxb;->b:Laaxe;

    .line 11
    .line 12
    check-cast p0, Ladqa;

    .line 13
    .line 14
    iget-object p0, p0, Ladqa;->c:Ljava/lang/String;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    check-cast p1, Laawz;

    .line 18
    .line 19
    iget-object p0, p1, Laawz;->b:Laaxe;

    .line 20
    .line 21
    check-cast p0, Ladrf;

    .line 22
    .line 23
    iget-object p0, p0, Ladrf;->e:Ljava/lang/String;

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_1
    check-cast p1, Laawz;

    .line 27
    .line 28
    iget-object p0, p1, Laawz;->b:Laaxe;

    .line 29
    .line 30
    check-cast p0, Ladpc;

    .line 31
    .line 32
    iget-object p0, p0, Ladpc;->f:Ljava/lang/String;

    .line 33
    .line 34
    :goto_0
    return-object p0
.end method

.method public final synthetic b(Laayh;)Ljava/lang/String;
    .locals 1

    .line 1
    iget p0, p0, Lvci;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_0

    .line 7
    .line 8
    check-cast p1, Laaxb;

    .line 9
    .line 10
    iget-object p0, p1, Laaxb;->b:Laaxe;

    .line 11
    .line 12
    check-cast p0, Ladqa;

    .line 13
    .line 14
    iget-object p0, p0, Ladqa;->e:Ljava/lang/String;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    check-cast p1, Laawz;

    .line 18
    .line 19
    iget-object p0, p1, Laawz;->b:Laaxe;

    .line 20
    .line 21
    check-cast p0, Ladrf;

    .line 22
    .line 23
    iget-object p0, p0, Ladrf;->d:Ljava/lang/String;

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_1
    check-cast p1, Laawz;

    .line 27
    .line 28
    iget-object p0, p1, Laawz;->b:Laaxe;

    .line 29
    .line 30
    check-cast p0, Ladpc;

    .line 31
    .line 32
    iget-object p0, p0, Ladpc;->e:Ljava/lang/String;

    .line 33
    .line 34
    :goto_0
    return-object p0
.end method

.method public final synthetic c(Laayh;Ljava/lang/Long;)V
    .locals 3

    .line 1
    iget p0, p0, Lvci;->$cid:I

    .line 2
    .line 3
    const-wide/16 v0, 0x0

    .line 4
    .line 5
    if-eqz p0, :cond_3

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    if-eq p0, v2, :cond_1

    .line 9
    .line 10
    check-cast p1, Laaxb;

    .line 11
    .line 12
    if-nez p2, :cond_0

    .line 13
    .line 14
    invoke-virtual {p1}, Laawz;->O()V

    .line 15
    .line 16
    .line 17
    iget-object p0, p1, Laaxb;->b:Laaxe;

    .line 18
    .line 19
    check-cast p0, Ladqa;

    .line 20
    .line 21
    sget-object p1, Ladqa;->a:Ladqa;

    .line 22
    .line 23
    iget p1, p0, Ladqa;->b:I

    .line 24
    .line 25
    and-int/lit8 p1, p1, -0x3

    .line 26
    .line 27
    iput p1, p0, Ladqa;->b:I

    .line 28
    .line 29
    iput-wide v0, p0, Ladqa;->d:J

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    invoke-virtual {p2}, Ljava/lang/Long;->longValue()J

    .line 33
    .line 34
    .line 35
    move-result-wide v0

    .line 36
    invoke-virtual {p1}, Laawz;->O()V

    .line 37
    .line 38
    .line 39
    iget-object p0, p1, Laaxb;->b:Laaxe;

    .line 40
    .line 41
    check-cast p0, Ladqa;

    .line 42
    .line 43
    sget-object p1, Ladqa;->a:Ladqa;

    .line 44
    .line 45
    iget p1, p0, Ladqa;->b:I

    .line 46
    .line 47
    or-int/lit8 p1, p1, 0x2

    .line 48
    .line 49
    iput p1, p0, Ladqa;->b:I

    .line 50
    .line 51
    iput-wide v0, p0, Ladqa;->d:J

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_1
    if-eqz p2, :cond_2

    .line 55
    .line 56
    invoke-virtual {p2}, Ljava/lang/Long;->longValue()J

    .line 57
    .line 58
    .line 59
    move-result-wide v0

    .line 60
    check-cast p1, Laawz;

    .line 61
    .line 62
    invoke-virtual {p1}, Laawz;->O()V

    .line 63
    .line 64
    .line 65
    iget-object p0, p1, Laawz;->b:Laaxe;

    .line 66
    .line 67
    check-cast p0, Ladrf;

    .line 68
    .line 69
    sget-object p1, Ladrf;->a:Ladrf;

    .line 70
    .line 71
    iget p1, p0, Ladrf;->b:I

    .line 72
    .line 73
    or-int/2addr p1, v2

    .line 74
    iput p1, p0, Ladrf;->b:I

    .line 75
    .line 76
    iput-wide v0, p0, Ladrf;->c:J

    .line 77
    .line 78
    goto :goto_0

    .line 79
    :cond_2
    check-cast p1, Laawz;

    .line 80
    .line 81
    invoke-virtual {p1}, Laawz;->O()V

    .line 82
    .line 83
    .line 84
    iget-object p0, p1, Laawz;->b:Laaxe;

    .line 85
    .line 86
    check-cast p0, Ladrf;

    .line 87
    .line 88
    sget-object p1, Ladrf;->a:Ladrf;

    .line 89
    .line 90
    iget p1, p0, Ladrf;->b:I

    .line 91
    .line 92
    and-int/lit8 p1, p1, -0x2

    .line 93
    .line 94
    iput p1, p0, Ladrf;->b:I

    .line 95
    .line 96
    iput-wide v0, p0, Ladrf;->c:J

    .line 97
    .line 98
    goto :goto_0

    .line 99
    :cond_3
    if-eqz p2, :cond_4

    .line 100
    .line 101
    invoke-virtual {p2}, Ljava/lang/Long;->longValue()J

    .line 102
    .line 103
    .line 104
    move-result-wide v0

    .line 105
    check-cast p1, Laawz;

    .line 106
    .line 107
    invoke-virtual {p1}, Laawz;->O()V

    .line 108
    .line 109
    .line 110
    iget-object p0, p1, Laawz;->b:Laaxe;

    .line 111
    .line 112
    check-cast p0, Ladpc;

    .line 113
    .line 114
    sget-object p1, Ladpc;->a:Ladpc;

    .line 115
    .line 116
    iget p1, p0, Ladpc;->b:I

    .line 117
    .line 118
    or-int/lit8 p1, p1, 0x2

    .line 119
    .line 120
    iput p1, p0, Ladpc;->b:I

    .line 121
    .line 122
    iput-wide v0, p0, Ladpc;->d:J

    .line 123
    .line 124
    goto :goto_0

    .line 125
    :cond_4
    check-cast p1, Laawz;

    .line 126
    .line 127
    invoke-virtual {p1}, Laawz;->O()V

    .line 128
    .line 129
    .line 130
    iget-object p0, p1, Laawz;->b:Laaxe;

    .line 131
    .line 132
    check-cast p0, Ladpc;

    .line 133
    .line 134
    sget-object p1, Ladpc;->a:Ladpc;

    .line 135
    .line 136
    iget p1, p0, Ladpc;->b:I

    .line 137
    .line 138
    and-int/lit8 p1, p1, -0x3

    .line 139
    .line 140
    iput p1, p0, Ladpc;->b:I

    .line 141
    .line 142
    iput-wide v0, p0, Ladpc;->d:J

    .line 143
    .line 144
    :goto_0
    return-void
.end method

.method public final synthetic d(Laayh;)V
    .locals 1

    .line 1
    iget p0, p0, Lvci;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_0

    .line 7
    .line 8
    check-cast p1, Laaxb;

    .line 9
    .line 10
    invoke-virtual {p1}, Laawz;->O()V

    .line 11
    .line 12
    .line 13
    iget-object p0, p1, Laaxb;->b:Laaxe;

    .line 14
    .line 15
    check-cast p0, Ladqa;

    .line 16
    .line 17
    sget-object p1, Ladqa;->a:Ladqa;

    .line 18
    .line 19
    iget p1, p0, Ladqa;->b:I

    .line 20
    .line 21
    and-int/lit8 p1, p1, -0x5

    .line 22
    .line 23
    iput p1, p0, Ladqa;->b:I

    .line 24
    .line 25
    sget-object p1, Ladqa;->a:Ladqa;

    .line 26
    .line 27
    iget-object p1, p1, Ladqa;->e:Ljava/lang/String;

    .line 28
    .line 29
    iput-object p1, p0, Ladqa;->e:Ljava/lang/String;

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    check-cast p1, Laawz;

    .line 33
    .line 34
    invoke-virtual {p1}, Laawz;->O()V

    .line 35
    .line 36
    .line 37
    iget-object p0, p1, Laawz;->b:Laaxe;

    .line 38
    .line 39
    check-cast p0, Ladrf;

    .line 40
    .line 41
    sget-object p1, Ladrf;->a:Ladrf;

    .line 42
    .line 43
    iget p1, p0, Ladrf;->b:I

    .line 44
    .line 45
    and-int/lit8 p1, p1, -0x3

    .line 46
    .line 47
    iput p1, p0, Ladrf;->b:I

    .line 48
    .line 49
    sget-object p1, Ladrf;->a:Ladrf;

    .line 50
    .line 51
    iget-object p1, p1, Ladrf;->d:Ljava/lang/String;

    .line 52
    .line 53
    iput-object p1, p0, Ladrf;->d:Ljava/lang/String;

    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_1
    check-cast p1, Laawz;

    .line 57
    .line 58
    invoke-virtual {p1}, Laawz;->O()V

    .line 59
    .line 60
    .line 61
    iget-object p0, p1, Laawz;->b:Laaxe;

    .line 62
    .line 63
    check-cast p0, Ladpc;

    .line 64
    .line 65
    sget-object p1, Ladpc;->a:Ladpc;

    .line 66
    .line 67
    iget p1, p0, Ladpc;->b:I

    .line 68
    .line 69
    and-int/lit8 p1, p1, -0x5

    .line 70
    .line 71
    iput p1, p0, Ladpc;->b:I

    .line 72
    .line 73
    sget-object p1, Ladpc;->a:Ladpc;

    .line 74
    .line 75
    iget-object p1, p1, Ladpc;->e:Ljava/lang/String;

    .line 76
    .line 77
    iput-object p1, p0, Ladpc;->e:Ljava/lang/String;

    .line 78
    .line 79
    :goto_0
    return-void
.end method
