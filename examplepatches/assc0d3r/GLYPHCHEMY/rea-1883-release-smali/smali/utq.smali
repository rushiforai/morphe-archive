.class public final Lutq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lutp;


# instance fields
.field final a:Lactd;

.field final b:Lactd;

.field final c:Lactd;


# direct methods
.method public constructor <init>(Lactd;Lactd;Lactd;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lutq;->a:Lactd;

    .line 5
    .line 6
    iput-object p2, p0, Lutq;->b:Lactd;

    .line 7
    .line 8
    iput-object p3, p0, Lutq;->c:Lactd;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Lutd;Laawz;)V
    .locals 7

    .line 1
    iget-object p1, p1, Lutd;->e:Laaxu;

    .line 2
    .line 3
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_5

    .line 12
    .line 13
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Lusz;

    .line 18
    .line 19
    iget v1, v0, Lusz;->b:I

    .line 20
    .line 21
    const/4 v2, 0x4

    .line 22
    if-ne v1, v2, :cond_4

    .line 23
    .line 24
    iget-object v0, v0, Lusz;->c:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast v0, Lutc;

    .line 27
    .line 28
    sget-object v1, Ladrk;->a:Ladrk;

    .line 29
    .line 30
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 31
    .line 32
    .line 33
    move-result-object v1

    .line 34
    iget-object v3, p0, Lutq;->a:Lactd;

    .line 35
    .line 36
    iget-object v4, v0, Lutc;->c:Ljava/lang/String;

    .line 37
    .line 38
    check-cast v3, Luwm;

    .line 39
    .line 40
    invoke-virtual {v3}, Luwm;->a()Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v3

    .line 44
    invoke-virtual {v4, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 45
    .line 46
    .line 47
    move-result v3

    .line 48
    const/4 v4, 0x1

    .line 49
    if-nez v3, :cond_0

    .line 50
    .line 51
    iget-object v3, v0, Lutc;->c:Ljava/lang/String;

    .line 52
    .line 53
    invoke-virtual {v1}, Laawz;->O()V

    .line 54
    .line 55
    .line 56
    iget-object v5, v1, Laawz;->b:Laaxe;

    .line 57
    .line 58
    check-cast v5, Ladrk;

    .line 59
    .line 60
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    iget v6, v5, Ladrk;->b:I

    .line 64
    .line 65
    or-int/2addr v6, v4

    .line 66
    iput v6, v5, Ladrk;->b:I

    .line 67
    .line 68
    iput-object v3, v5, Ladrk;->c:Ljava/lang/String;

    .line 69
    .line 70
    move v3, v4

    .line 71
    goto :goto_1

    .line 72
    :cond_0
    const/4 v3, 0x0

    .line 73
    :goto_1
    iget v5, v0, Lutc;->d:I

    .line 74
    .line 75
    iget-object v6, p0, Lutq;->b:Lactd;

    .line 76
    .line 77
    check-cast v6, Luwl;

    .line 78
    .line 79
    invoke-virtual {v6}, Luwl;->a()Ljava/lang/Integer;

    .line 80
    .line 81
    .line 82
    move-result-object v6

    .line 83
    invoke-virtual {v6}, Ljava/lang/Integer;->intValue()I

    .line 84
    .line 85
    .line 86
    move-result v6

    .line 87
    if-eq v5, v6, :cond_1

    .line 88
    .line 89
    iget v3, v0, Lutc;->d:I

    .line 90
    .line 91
    invoke-virtual {v1}, Laawz;->O()V

    .line 92
    .line 93
    .line 94
    iget-object v5, v1, Laawz;->b:Laaxe;

    .line 95
    .line 96
    check-cast v5, Ladrk;

    .line 97
    .line 98
    iget v6, v5, Ladrk;->b:I

    .line 99
    .line 100
    or-int/lit8 v6, v6, 0x2

    .line 101
    .line 102
    iput v6, v5, Ladrk;->b:I

    .line 103
    .line 104
    iput v3, v5, Ladrk;->d:I

    .line 105
    .line 106
    move v3, v4

    .line 107
    :cond_1
    iget v5, v0, Lutc;->e:I

    .line 108
    .line 109
    iget-object v6, p0, Lutq;->c:Lactd;

    .line 110
    .line 111
    invoke-interface {v6}, Lactd;->get()Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    move-result-object v6

    .line 115
    check-cast v6, Ljava/lang/Integer;

    .line 116
    .line 117
    invoke-virtual {v6}, Ljava/lang/Integer;->intValue()I

    .line 118
    .line 119
    .line 120
    move-result v6

    .line 121
    if-eq v5, v6, :cond_2

    .line 122
    .line 123
    iget v3, v0, Lutc;->e:I

    .line 124
    .line 125
    invoke-virtual {v1}, Laawz;->O()V

    .line 126
    .line 127
    .line 128
    iget-object v5, v1, Laawz;->b:Laaxe;

    .line 129
    .line 130
    check-cast v5, Ladrk;

    .line 131
    .line 132
    iget v6, v5, Ladrk;->b:I

    .line 133
    .line 134
    or-int/2addr v6, v2

    .line 135
    iput v6, v5, Ladrk;->b:I

    .line 136
    .line 137
    iput v3, v5, Ladrk;->e:I

    .line 138
    .line 139
    goto :goto_2

    .line 140
    :cond_2
    move v4, v3

    .line 141
    :goto_2
    iget v2, v0, Lutc;->f:I

    .line 142
    .line 143
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 144
    .line 145
    if-eq v2, v3, :cond_3

    .line 146
    .line 147
    iget v0, v0, Lutc;->f:I

    .line 148
    .line 149
    invoke-virtual {v1}, Laawz;->O()V

    .line 150
    .line 151
    .line 152
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 153
    .line 154
    check-cast v2, Ladrk;

    .line 155
    .line 156
    iget v3, v2, Ladrk;->b:I

    .line 157
    .line 158
    or-int/lit8 v3, v3, 0x8

    .line 159
    .line 160
    iput v3, v2, Ladrk;->b:I

    .line 161
    .line 162
    iput v0, v2, Ladrk;->f:I

    .line 163
    .line 164
    goto :goto_3

    .line 165
    :cond_3
    if-eqz v4, :cond_4

    .line 166
    .line 167
    :goto_3
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 168
    .line 169
    .line 170
    move-result-object v0

    .line 171
    check-cast v0, Ladrk;

    .line 172
    .line 173
    invoke-virtual {p2}, Laawz;->O()V

    .line 174
    .line 175
    .line 176
    iget-object v1, p2, Laawz;->b:Laaxe;

    .line 177
    .line 178
    check-cast v1, Ladoz;

    .line 179
    .line 180
    sget-object v2, Ladoz;->a:Ladoz;

    .line 181
    .line 182
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 183
    .line 184
    .line 185
    iput-object v0, v1, Ladoz;->o:Ladrk;

    .line 186
    .line 187
    iget v0, v1, Ladoz;->b:I

    .line 188
    .line 189
    or-int/lit16 v0, v0, 0x1000

    .line 190
    .line 191
    iput v0, v1, Ladoz;->b:I

    .line 192
    .line 193
    :cond_4
    goto/16 :goto_0

    .line 194
    .line 195
    :cond_5
    return-void
.end method

.method public final b()Lycb;
    .locals 2

    .line 1
    new-instance v0, Lutn;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    invoke-direct {v0, p0, v1}, Lutn;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method
