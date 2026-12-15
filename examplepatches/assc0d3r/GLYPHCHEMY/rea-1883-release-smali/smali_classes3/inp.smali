.class public final synthetic Linp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lioe;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Liny;


# direct methods
.method public synthetic constructor <init>(Liny;I)V
    .locals 0

    .line 1
    iput p2, p0, Linp;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Linp;->a:Liny;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Laaxb;)V
    .locals 4

    .line 1
    iget v0, p0, Linp;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Linp;->a:Liny;

    .line 4
    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    iget-object v0, p0, Liny;->h:Lioe;

    .line 8
    .line 9
    invoke-interface {v0, p1}, Lioe;->a(Laaxb;)V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Liny;->g:Liom;

    .line 13
    .line 14
    iget-boolean p0, p0, Liom;->d:Z

    .line 15
    .line 16
    if-eqz p0, :cond_2

    .line 17
    .line 18
    sget-object p0, Lndf;->av:Lomh;

    .line 19
    .line 20
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    check-cast p0, Ljava/lang/Boolean;

    .line 25
    .line 26
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    if-eqz p0, :cond_2

    .line 31
    .line 32
    sget-object p0, Labmk;->o:Laegx;

    .line 33
    .line 34
    invoke-virtual {p1, p0}, Laaxb;->f(Laegx;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    check-cast v0, Labmk;

    .line 39
    .line 40
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 45
    .line 46
    check-cast v1, Labmk;

    .line 47
    .line 48
    iget-object v1, v1, Labmk;->n:Labmf;

    .line 49
    .line 50
    if-nez v1, :cond_0

    .line 51
    .line 52
    sget-object v1, Labmf;->a:Labmf;

    .line 53
    .line 54
    :cond_0
    invoke-virtual {v1}, Laaxe;->q()Laawz;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    invoke-virtual {v1}, Laawz;->O()V

    .line 59
    .line 60
    .line 61
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 62
    .line 63
    check-cast v2, Labmf;

    .line 64
    .line 65
    iget v3, v2, Labmf;->b:I

    .line 66
    .line 67
    or-int/lit8 v3, v3, 0x8

    .line 68
    .line 69
    iput v3, v2, Labmf;->b:I

    .line 70
    .line 71
    const/4 v3, 0x1

    .line 72
    iput-boolean v3, v2, Labmf;->d:Z

    .line 73
    .line 74
    invoke-virtual {v0}, Laawz;->O()V

    .line 75
    .line 76
    .line 77
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 78
    .line 79
    check-cast v2, Labmk;

    .line 80
    .line 81
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 82
    .line 83
    .line 84
    move-result-object v1

    .line 85
    check-cast v1, Labmf;

    .line 86
    .line 87
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    iput-object v1, v2, Labmk;->n:Labmf;

    .line 91
    .line 92
    iget v1, v2, Labmk;->d:I

    .line 93
    .line 94
    const/high16 v3, 0x100000

    .line 95
    .line 96
    or-int/2addr v1, v3

    .line 97
    iput v1, v2, Labmk;->d:I

    .line 98
    .line 99
    invoke-virtual {v0}, Laawz;->O()V

    .line 100
    .line 101
    .line 102
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 103
    .line 104
    check-cast v1, Labmk;

    .line 105
    .line 106
    iget v2, v1, Labmk;->b:I

    .line 107
    .line 108
    const v3, -0x400001

    .line 109
    .line 110
    .line 111
    and-int/2addr v2, v3

    .line 112
    iput v2, v1, Labmk;->b:I

    .line 113
    .line 114
    sget-object v2, Labmk;->a:Labmk;

    .line 115
    .line 116
    iget-object v2, v2, Labmk;->i:Ljava/lang/String;

    .line 117
    .line 118
    iput-object v2, v1, Labmk;->i:Ljava/lang/String;

    .line 119
    .line 120
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    check-cast v0, Labmk;

    .line 125
    .line 126
    invoke-virtual {p1, p0, v0}, Laaxb;->h(Laegx;Ljava/lang/Object;)V

    .line 127
    .line 128
    .line 129
    goto :goto_0

    .line 130
    :cond_1
    iget-object p0, p0, Liny;->h:Lioe;

    .line 131
    .line 132
    invoke-interface {p0, p1}, Lioe;->a(Laaxb;)V

    .line 133
    .line 134
    .line 135
    sget-object p0, Labjt;->f:Laegx;

    .line 136
    .line 137
    invoke-virtual {p1, p0}, Laaxb;->g(Laegx;)Z

    .line 138
    .line 139
    .line 140
    move-result v0

    .line 141
    if-eqz v0, :cond_2

    .line 142
    .line 143
    invoke-virtual {p1, p0}, Laaxb;->f(Laegx;)Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object v0

    .line 147
    check-cast v0, Labjt;

    .line 148
    .line 149
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 150
    .line 151
    .line 152
    move-result-object v0

    .line 153
    invoke-virtual {v0}, Laawz;->O()V

    .line 154
    .line 155
    .line 156
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 157
    .line 158
    check-cast v1, Labjt;

    .line 159
    .line 160
    sget-object v2, Laayr;->a:Laayr;

    .line 161
    .line 162
    iput-object v2, v1, Labjt;->d:Laaxu;

    .line 163
    .line 164
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 165
    .line 166
    .line 167
    move-result-object v0

    .line 168
    check-cast v0, Labjt;

    .line 169
    .line 170
    invoke-virtual {p1, p0, v0}, Laaxb;->h(Laegx;Ljava/lang/Object;)V

    .line 171
    .line 172
    .line 173
    :cond_2
    :goto_0
    return-void
.end method
