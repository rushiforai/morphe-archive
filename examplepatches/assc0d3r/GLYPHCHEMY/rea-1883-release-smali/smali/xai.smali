.class public Lxai;
.super Lwzu;
.source "PG"

# interfaces
.implements Lxdk;


# static fields
.field private static final serialVersionUID:J


# instance fields
.field private transient a:Lxai;

.field private final transient emptySet:Lxaf;


# direct methods
.method public constructor <init>(Lwze;ILjava/util/Comparator;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Lwzu;-><init>(Lwze;I)V

    .line 2
    .line 3
    .line 4
    if-nez p3, :cond_0

    .line 5
    .line 6
    sget-object p1, Lxej;->a:Lxej;

    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    invoke-static {p3}, Lxaq;->F(Ljava/util/Comparator;)Lxek;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    :goto_0
    iput-object p1, p0, Lxai;->emptySet:Lxaf;

    .line 14
    .line 15
    return-void
.end method

.method private readObject(Ljava/io/ObjectInputStream;)V
    .locals 11

    .line 1
    invoke-virtual {p1}, Ljava/io/ObjectInputStream;->defaultReadObject()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1}, Ljava/io/ObjectInputStream;->readObject()Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Ljava/util/Comparator;

    .line 9
    .line 10
    invoke-virtual {p1}, Ljava/io/ObjectInputStream;->readInt()I

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-ltz v1, :cond_5

    .line 15
    .line 16
    new-instance v2, Lwza;

    .line 17
    .line 18
    const/4 v3, 0x4

    .line 19
    invoke-direct {v2, v3}, Lwza;-><init>(I)V

    .line 20
    .line 21
    .line 22
    const/4 v3, 0x0

    .line 23
    move v4, v3

    .line 24
    move v5, v4

    .line 25
    :goto_0
    if-ge v4, v1, :cond_4

    .line 26
    .line 27
    invoke-virtual {p1}, Ljava/io/ObjectInputStream;->readObject()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v6

    .line 31
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v6

    .line 35
    invoke-virtual {p1}, Ljava/io/ObjectInputStream;->readInt()I

    .line 36
    .line 37
    .line 38
    move-result v7

    .line 39
    if-lez v7, :cond_3

    .line 40
    .line 41
    if-nez v0, :cond_0

    .line 42
    .line 43
    new-instance v8, Lxad;

    .line 44
    .line 45
    invoke-direct {v8}, Lxad;-><init>()V

    .line 46
    .line 47
    .line 48
    goto :goto_1

    .line 49
    :cond_0
    new-instance v8, Lxao;

    .line 50
    .line 51
    invoke-direct {v8, v0}, Lxao;-><init>(Ljava/util/Comparator;)V

    .line 52
    .line 53
    .line 54
    :goto_1
    move v9, v3

    .line 55
    :goto_2
    if-ge v9, v7, :cond_1

    .line 56
    .line 57
    invoke-virtual {p1}, Ljava/io/ObjectInputStream;->readObject()Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v10

    .line 61
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object v10

    .line 65
    invoke-virtual {v8, v10}, Lxad;->h(Ljava/lang/Object;)V

    .line 66
    .line 67
    .line 68
    add-int/lit8 v9, v9, 0x1

    .line 69
    .line 70
    goto :goto_2

    .line 71
    :cond_1
    invoke-virtual {v8}, Lxad;->g()Lxaf;

    .line 72
    .line 73
    .line 74
    move-result-object v8

    .line 75
    invoke-virtual {v8}, Lxaf;->size()I

    .line 76
    .line 77
    .line 78
    move-result v9

    .line 79
    if-ne v9, v7, :cond_2

    .line 80
    .line 81
    invoke-virtual {v2, v6, v8}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 82
    .line 83
    .line 84
    add-int/2addr v5, v7

    .line 85
    add-int/lit8 v4, v4, 0x1

    .line 86
    .line 87
    goto :goto_0

    .line 88
    :cond_2
    new-instance p0, Ljava/io/InvalidObjectException;

    .line 89
    .line 90
    invoke-static {v6}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object p1

    .line 94
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 95
    .line 96
    .line 97
    move-result-object p1

    .line 98
    const-string v0, "Duplicate key-value pairs exist for key "

    .line 99
    .line 100
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    invoke-direct {p0, p1}, Ljava/io/InvalidObjectException;-><init>(Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    throw p0

    .line 108
    :cond_3
    new-instance p0, Ljava/io/InvalidObjectException;

    .line 109
    .line 110
    const-string p1, "Invalid value count "

    .line 111
    .line 112
    invoke-static {v7, p1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 113
    .line 114
    .line 115
    move-result-object p1

    .line 116
    invoke-direct {p0, p1}, Ljava/io/InvalidObjectException;-><init>(Ljava/lang/String;)V

    .line 117
    .line 118
    .line 119
    throw p0

    .line 120
    :cond_4
    const/4 p1, 0x1

    .line 121
    :try_start_0
    invoke-virtual {v2, p1}, Lwza;->f(Z)Lwze;

    .line 122
    .line 123
    .line 124
    move-result-object p1
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 125
    new-instance v1, Lxai;

    .line 126
    .line 127
    invoke-direct {v1, p1, v5, v0}, Lxai;-><init>(Lwze;ILjava/util/Comparator;)V

    .line 128
    .line 129
    .line 130
    iput-object v1, p0, Lxai;->a:Lxai;

    .line 131
    .line 132
    return-void

    .line 133
    :catch_0
    move-exception p0

    .line 134
    new-instance p1, Ljava/io/InvalidObjectException;

    .line 135
    .line 136
    invoke-virtual {p0}, Ljava/lang/IllegalArgumentException;->getMessage()Ljava/lang/String;

    .line 137
    .line 138
    .line 139
    move-result-object v0

    .line 140
    invoke-direct {p1, v0}, Ljava/io/InvalidObjectException;-><init>(Ljava/lang/String;)V

    .line 141
    .line 142
    .line 143
    invoke-virtual {p1, p0}, Ljava/io/InvalidObjectException;->initCause(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 144
    .line 145
    .line 146
    move-result-object p0

    .line 147
    check-cast p0, Ljava/io/InvalidObjectException;

    .line 148
    .line 149
    throw p0

    .line 150
    :cond_5
    new-instance p0, Ljava/io/InvalidObjectException;

    .line 151
    .line 152
    const-string p1, "Invalid key count "

    .line 153
    .line 154
    invoke-static {v1, p1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 155
    .line 156
    .line 157
    move-result-object p1

    .line 158
    invoke-direct {p0, p1}, Ljava/io/InvalidObjectException;-><init>(Ljava/lang/String;)V

    .line 159
    .line 160
    .line 161
    throw p0
.end method

.method private readResolve()Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lxai;->a:Lxai;

    .line 2
    .line 3
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method private writeObject(Ljava/io/ObjectOutputStream;)V
    .locals 2

    .line 1
    invoke-virtual {p1}, Ljava/io/ObjectOutputStream;->defaultWriteObject()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lxai;->emptySet:Lxaf;

    .line 5
    .line 6
    instance-of v1, v0, Lxaq;

    .line 7
    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    check-cast v0, Lxaq;

    .line 11
    .line 12
    iget-object v0, v0, Lxaq;->a:Ljava/util/Comparator;

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 v0, 0x0

    .line 16
    :goto_0
    invoke-virtual {p1, v0}, Ljava/io/ObjectOutputStream;->writeObject(Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    invoke-static {p0, p1}, Lswq;->i(Lxdk;Ljava/io/ObjectOutputStream;)V

    .line 20
    .line 21
    .line 22
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;)Lwyn;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final bridge synthetic b(Ljava/lang/Object;)Ljava/util/Collection;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final c(Ljava/lang/Object;)Lxaf;
    .locals 1

    .line 1
    iget-object v0, p0, Lxai;->map:Lwze;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    check-cast p1, Lxaf;

    .line 8
    .line 9
    iget-object p0, p0, Lxai;->emptySet:Lxaf;

    .line 10
    .line 11
    invoke-static {p1, p0}, Lwcs;->bJ(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Lxaf;

    .line 16
    .line 17
    return-object p0
.end method

.method public final synthetic f()Ljava/util/Collection;
    .locals 1

    .line 1
    new-instance v0, Lxah;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Lxah;-><init>(Lxai;)V

    .line 4
    .line 5
    .line 6
    return-object v0
.end method

.method public final synthetic k()Lwyn;
    .locals 1

    .line 1
    new-instance v0, Lxah;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Lxah;-><init>(Lxai;)V

    .line 4
    .line 5
    .line 6
    return-object v0
.end method
