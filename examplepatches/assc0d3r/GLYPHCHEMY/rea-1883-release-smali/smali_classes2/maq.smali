.class public final synthetic Lmaq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwrm;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lmaq;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lmaq;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lmaq;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Z
    .locals 5

    .line 1
    iget v0, p0, Lmaq;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    const/16 v3, 0xd

    .line 6
    .line 7
    if-eqz v0, :cond_4

    .line 8
    .line 9
    if-eq v0, v2, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Lmaq;->a:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast v0, Loes;

    .line 14
    .line 15
    iget-object v0, v0, Loes;->b:Loee;

    .line 16
    .line 17
    check-cast p1, Ljava/lang/String;

    .line 18
    .line 19
    invoke-virtual {v0, p1}, Loee;->h(Ljava/lang/String;)Lwyx;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    iget-object p0, p0, Lmaq;->b:Ljava/lang/Object;

    .line 24
    .line 25
    invoke-virtual {p1, p0}, Lwyx;->contains(Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    goto :goto_6

    .line 30
    :cond_0
    check-cast p1, Lufm;

    .line 31
    .line 32
    iget v0, p1, Lufm;->c:I

    .line 33
    .line 34
    if-ne v0, v3, :cond_1

    .line 35
    .line 36
    iget-object v0, p1, Lufm;->d:Ljava/lang/Object;

    .line 37
    .line 38
    check-cast v0, Lufi;

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_1
    sget-object v0, Lufi;->a:Lufi;

    .line 42
    .line 43
    :goto_0
    iget-object v4, p0, Lmaq;->a:Ljava/lang/Object;

    .line 44
    .line 45
    iget-object v0, v0, Lufi;->c:Ljava/lang/String;

    .line 46
    .line 47
    invoke-virtual {v0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    if-eqz v0, :cond_7

    .line 52
    .line 53
    iget v0, p1, Lufm;->c:I

    .line 54
    .line 55
    if-ne v0, v3, :cond_2

    .line 56
    .line 57
    iget-object v0, p1, Lufm;->d:Ljava/lang/Object;

    .line 58
    .line 59
    check-cast v0, Lufi;

    .line 60
    .line 61
    goto :goto_1

    .line 62
    :cond_2
    sget-object v0, Lufi;->a:Lufi;

    .line 63
    .line 64
    :goto_1
    iget-object v0, v0, Lufi;->h:Laaxu;

    .line 65
    .line 66
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 67
    .line 68
    .line 69
    move-result v0

    .line 70
    if-nez v0, :cond_7

    .line 71
    .line 72
    iget v0, p1, Lufm;->c:I

    .line 73
    .line 74
    if-ne v0, v3, :cond_3

    .line 75
    .line 76
    iget-object p1, p1, Lufm;->d:Ljava/lang/Object;

    .line 77
    .line 78
    check-cast p1, Lufi;

    .line 79
    .line 80
    goto :goto_2

    .line 81
    :cond_3
    sget-object p1, Lufi;->a:Lufi;

    .line 82
    .line 83
    :goto_2
    iget-object p0, p0, Lmaq;->b:Ljava/lang/Object;

    .line 84
    .line 85
    iget-object p1, p1, Lufi;->h:Laaxu;

    .line 86
    .line 87
    invoke-interface {p1, p0}, Ljava/util/List;->equals(Ljava/lang/Object;)Z

    .line 88
    .line 89
    .line 90
    move-result p0

    .line 91
    if-eqz p0, :cond_7

    .line 92
    .line 93
    goto :goto_5

    .line 94
    :cond_4
    check-cast p1, Lufm;

    .line 95
    .line 96
    iget v0, p1, Lufm;->c:I

    .line 97
    .line 98
    if-ne v0, v3, :cond_5

    .line 99
    .line 100
    iget-object v0, p1, Lufm;->d:Ljava/lang/Object;

    .line 101
    .line 102
    check-cast v0, Lufi;

    .line 103
    .line 104
    goto :goto_3

    .line 105
    :cond_5
    sget-object v0, Lufi;->a:Lufi;

    .line 106
    .line 107
    :goto_3
    iget-object v4, p0, Lmaq;->a:Ljava/lang/Object;

    .line 108
    .line 109
    iget-object v0, v0, Lufi;->c:Ljava/lang/String;

    .line 110
    .line 111
    invoke-virtual {v0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 112
    .line 113
    .line 114
    move-result v0

    .line 115
    if-eqz v0, :cond_7

    .line 116
    .line 117
    iget v0, p1, Lufm;->c:I

    .line 118
    .line 119
    if-ne v0, v3, :cond_6

    .line 120
    .line 121
    iget-object p1, p1, Lufm;->d:Ljava/lang/Object;

    .line 122
    .line 123
    check-cast p1, Lufi;

    .line 124
    .line 125
    goto :goto_4

    .line 126
    :cond_6
    sget-object p1, Lufi;->a:Lufi;

    .line 127
    .line 128
    :goto_4
    iget-object p0, p0, Lmaq;->b:Ljava/lang/Object;

    .line 129
    .line 130
    iget-object p1, p1, Lufi;->g:Ljava/lang/String;

    .line 131
    .line 132
    invoke-virtual {p1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 133
    .line 134
    .line 135
    move-result p0

    .line 136
    if-eqz p0, :cond_7

    .line 137
    .line 138
    :goto_5
    move v1, v2

    .line 139
    :cond_7
    :goto_6
    return v1
.end method
