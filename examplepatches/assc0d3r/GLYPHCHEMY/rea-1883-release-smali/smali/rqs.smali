.class public final Lrqs;
.super Laegz;
.source "PG"


# static fields
.field public static final a:Lomh;

.field private static final b:Ljava/util/regex/Pattern;


# instance fields
.field private final c:Z


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "[^\\p{L}\\p{M}*]|[\\p{L}\\p{M}*]+"

    .line 2
    .line 3
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lrqs;->b:Ljava/util/regex/Pattern;

    .line 8
    .line 9
    const-string v0, "text_differ_use_break_iterator"

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Lrqs;->a:Lomh;

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>(Z)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, v0, v0}, Laegz;-><init>([B[B)V

    .line 3
    .line 4
    .line 5
    iput-boolean p1, p0, Lrqs;->c:Z

    .line 6
    .line 7
    return-void
.end method

.method private static E(Ljava/lang/String;Lskw;Z)Lrqr;
    .locals 0

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    new-instance p2, Lrqo;

    .line 4
    .line 5
    invoke-direct {p2, p0, p1}, Lrqo;-><init>(Ljava/lang/String;Lskw;)V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    new-instance p2, Lrqq;

    .line 10
    .line 11
    sget-object p1, Lrqs;->b:Ljava/util/regex/Pattern;

    .line 12
    .line 13
    invoke-direct {p2, p1, p0}, Lrqq;-><init>(Ljava/util/regex/Pattern;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    :goto_0
    return-object p2
.end method

.method private static F(Lrqr;Ljava/util/List;Ljava/util/Map;I)Ljava/lang/String;
    .locals 5

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    move v2, v1

    .line 8
    :goto_0
    invoke-interface {p0}, Lrqr;->c()Z

    .line 9
    .line 10
    .line 11
    move-result v3

    .line 12
    if-eqz v3, :cond_2

    .line 13
    .line 14
    if-nez v2, :cond_2

    .line 15
    .line 16
    invoke-interface {p0}, Lrqr;->a()Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    invoke-interface {p2, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    check-cast v3, Ljava/lang/Integer;

    .line 25
    .line 26
    if-nez v3, :cond_1

    .line 27
    .line 28
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 29
    .line 30
    .line 31
    move-result v3

    .line 32
    if-ne v3, p3, :cond_0

    .line 33
    .line 34
    invoke-interface {p0}, Lrqr;->b()Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object v2

    .line 38
    const/4 v3, 0x1

    .line 39
    goto :goto_1

    .line 40
    :cond_0
    move v3, v1

    .line 41
    :goto_1
    invoke-interface {p1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 45
    .line 46
    .line 47
    move-result v4

    .line 48
    add-int/lit8 v4, v4, -0x1

    .line 49
    .line 50
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 51
    .line 52
    .line 53
    move-result-object v4

    .line 54
    invoke-interface {p2, v2, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 58
    .line 59
    .line 60
    move-result v2

    .line 61
    add-int/lit8 v2, v2, -0x1

    .line 62
    .line 63
    int-to-char v2, v2

    .line 64
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 65
    .line 66
    .line 67
    move v2, v3

    .line 68
    goto :goto_2

    .line 69
    :cond_1
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 70
    .line 71
    .line 72
    move-result v2

    .line 73
    int-to-char v2, v2

    .line 74
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 75
    .line 76
    .line 77
    move v2, v1

    .line 78
    :goto_2
    goto :goto_0

    .line 79
    :cond_2
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    return-object p0
.end method

.method static a(Ladro;)Lrqn;
    .locals 2

    .line 1
    invoke-static {}, Lrqn;->a()Lwcx;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, p0, Ladro;->a:Ljava/lang/String;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Lwcx;->g(Ljava/lang/CharSequence;)V

    .line 8
    .line 9
    .line 10
    iget p0, p0, Ladro;->b:I

    .line 11
    .line 12
    add-int/lit8 p0, p0, -0x1

    .line 13
    .line 14
    if-eqz p0, :cond_1

    .line 15
    .line 16
    const/4 v1, 0x2

    .line 17
    if-eq p0, v1, :cond_0

    .line 18
    .line 19
    sget-object p0, Lrqm;->b:Lrqm;

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    sget-object p0, Lrqm;->c:Lrqm;

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_1
    sget-object p0, Lrqm;->a:Lrqm;

    .line 26
    .line 27
    :goto_0
    iput-object p0, v0, Lwcx;->a:Ljava/lang/Object;

    .line 28
    .line 29
    invoke-virtual {v0}, Lwcx;->f()Lrqn;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    return-object p0
.end method


# virtual methods
.method public final b(Ljava/lang/String;Ljava/lang/String;Lskw;)Lwyx;
    .locals 6

    .line 1
    iget-boolean v0, p0, Lrqs;->c:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lrqs;->a:Lomh;

    .line 8
    .line 9
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Ljava/lang/Boolean;

    .line 14
    .line 15
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-nez v0, :cond_0

    .line 20
    .line 21
    move v2, v1

    .line 22
    :cond_0
    new-instance v0, Ljava/util/ArrayList;

    .line 23
    .line 24
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 25
    .line 26
    .line 27
    new-instance v3, Ljava/util/HashMap;

    .line 28
    .line 29
    invoke-direct {v3}, Ljava/util/HashMap;-><init>()V

    .line 30
    .line 31
    .line 32
    invoke-static {p1, p3, v2}, Lrqs;->E(Ljava/lang/String;Lskw;Z)Lrqr;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    const v4, 0x9c40

    .line 37
    .line 38
    .line 39
    invoke-static {p1, v0, v3, v4}, Lrqs;->F(Lrqr;Ljava/util/List;Ljava/util/Map;I)Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    invoke-static {p2, p3, v2}, Lrqs;->E(Ljava/lang/String;Lskw;Z)Lrqr;

    .line 44
    .line 45
    .line 46
    move-result-object p2

    .line 47
    const p3, 0xffff

    .line 48
    .line 49
    .line 50
    invoke-static {p2, v0, v3, p3}, Lrqs;->F(Lrqr;Ljava/util/List;Ljava/util/Map;I)Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object p2

    .line 54
    new-instance p3, Lrqp;

    .line 55
    .line 56
    invoke-direct {p3, p1, p2, v0}, Lrqp;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V

    .line 57
    .line 58
    .line 59
    iget-object p1, p3, Lrqp;->a:Ljava/lang/String;

    .line 60
    .line 61
    iget-object p2, p3, Lrqp;->b:Ljava/lang/String;

    .line 62
    .line 63
    iget-object p3, p3, Lrqp;->c:Ljava/util/List;

    .line 64
    .line 65
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 66
    .line 67
    .line 68
    move-result-wide v2

    .line 69
    const-wide/16 v4, 0x3e8

    .line 70
    .line 71
    add-long/2addr v2, v4

    .line 72
    invoke-super {p0, p1, p2, v2, v3}, Laegz;->w(Ljava/lang/String;Ljava/lang/String;J)Ljava/util/LinkedList;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 77
    .line 78
    .line 79
    move-result-object p1

    .line 80
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 81
    .line 82
    .line 83
    move-result p2

    .line 84
    if-eqz p2, :cond_2

    .line 85
    .line 86
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object p2

    .line 90
    check-cast p2, Ladro;

    .line 91
    .line 92
    new-instance v0, Ljava/lang/StringBuilder;

    .line 93
    .line 94
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 95
    .line 96
    .line 97
    move v2, v1

    .line 98
    :goto_1
    iget-object v3, p2, Ladro;->a:Ljava/lang/String;

    .line 99
    .line 100
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    .line 101
    .line 102
    .line 103
    move-result v3

    .line 104
    if-ge v2, v3, :cond_1

    .line 105
    .line 106
    iget-object v3, p2, Ladro;->a:Ljava/lang/String;

    .line 107
    .line 108
    invoke-virtual {v3, v2}, Ljava/lang/String;->charAt(I)C

    .line 109
    .line 110
    .line 111
    move-result v3

    .line 112
    invoke-interface {p3, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object v3

    .line 116
    check-cast v3, Ljava/lang/String;

    .line 117
    .line 118
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 119
    .line 120
    .line 121
    add-int/lit8 v2, v2, 0x1

    .line 122
    .line 123
    goto :goto_1

    .line 124
    :cond_1
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    iput-object v0, p2, Ladro;->a:Ljava/lang/String;

    .line 129
    .line 130
    goto :goto_0

    .line 131
    :cond_2
    new-instance p1, Lwys;

    .line 132
    .line 133
    const/4 p2, 0x4

    .line 134
    invoke-direct {p1, p2}, Lwym;-><init>(I)V

    .line 135
    .line 136
    .line 137
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 138
    .line 139
    .line 140
    move-result-object p0

    .line 141
    :goto_2
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 142
    .line 143
    .line 144
    move-result p2

    .line 145
    if-eqz p2, :cond_4

    .line 146
    .line 147
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 148
    .line 149
    .line 150
    move-result-object p2

    .line 151
    check-cast p2, Ladro;

    .line 152
    .line 153
    invoke-static {p2}, Lrqs;->a(Ladro;)Lrqn;

    .line 154
    .line 155
    .line 156
    move-result-object p3

    .line 157
    iget-object p3, p3, Lrqn;->b:Ljava/lang/CharSequence;

    .line 158
    .line 159
    invoke-static {p3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 160
    .line 161
    .line 162
    move-result p3

    .line 163
    if-nez p3, :cond_3

    .line 164
    .line 165
    invoke-static {p2}, Lrqs;->a(Ladro;)Lrqn;

    .line 166
    .line 167
    .line 168
    move-result-object p2

    .line 169
    invoke-virtual {p1, p2}, Lwys;->h(Ljava/lang/Object;)V

    .line 170
    .line 171
    .line 172
    :cond_3
    goto :goto_2

    .line 173
    :cond_4
    invoke-virtual {p1}, Lwys;->g()Lwyx;

    .line 174
    .line 175
    .line 176
    move-result-object p0

    .line 177
    return-object p0
.end method
