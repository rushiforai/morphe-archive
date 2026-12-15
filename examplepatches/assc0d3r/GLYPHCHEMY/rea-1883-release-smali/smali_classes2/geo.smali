.class public final Lgeo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Luhx;


# static fields
.field private static final a:Lxin;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "SuperDelight"

    .line 2
    .line 3
    invoke-static {v0}, Lxin;->i(Ljava/lang/String;)Lxin;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgeo;->a:Lxin;

    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final synthetic a()V
    .locals 0

    .line 1
    return-void
.end method

.method public final b(Luhz;Lukc;Lucn;)Luhw;
    .locals 11

    .line 1
    sget-object p0, Lgej;->a:Lwze;

    .line 2
    .line 3
    const-string p0, "enabledLocales"

    .line 4
    .line 5
    invoke-virtual {p2, p0}, Lukc;->c(Ljava/lang/String;)Ljava/util/List;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-static {}, Luhw;->e()Luhv;

    .line 10
    .line 11
    .line 12
    move-result-object p2

    .line 13
    sget-object p3, Lgeo;->a:Lxin;

    .line 14
    .line 15
    invoke-virtual {p3}, Lxgw;->b()Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lxij;

    .line 20
    .line 21
    const/16 v1, 0x24

    .line 22
    .line 23
    const-string v2, "com/google/android/apps/inputmethod/libs/delight5/superpacks/SuperDelightAppSpecificSlicingStrategy"

    .line 24
    .line 25
    const-string v3, "getSlices"

    .line 26
    .line 27
    const-string v4, "SuperDelightAppSpecificSlicingStrategy.java"

    .line 28
    .line 29
    invoke-interface {v0, v2, v3, v1, v4}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    check-cast v0, Lxij;

    .line 34
    .line 35
    const-string v1, "OverridesSlicing#getSlices() : Locale = %s"

    .line 36
    .line 37
    invoke-interface {v0, v1, p0}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    if-eqz p0, :cond_4

    .line 41
    .line 42
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    if-nez v0, :cond_4

    .line 47
    .line 48
    new-instance v0, Ljava/util/HashSet;

    .line 49
    .line 50
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 51
    .line 52
    .line 53
    sget-object v1, Lgea;->a:Lgea;

    .line 54
    .line 55
    const/4 v5, 0x0

    .line 56
    const/4 v6, 0x1

    .line 57
    if-nez v1, :cond_0

    .line 58
    .line 59
    move v1, v5

    .line 60
    goto :goto_0

    .line 61
    :cond_0
    move v1, v6

    .line 62
    :goto_0
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 67
    .line 68
    .line 69
    move-result v7

    .line 70
    if-eqz v7, :cond_3

    .line 71
    .line 72
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object v7

    .line 76
    check-cast v7, Ljava/util/Locale;

    .line 77
    .line 78
    invoke-virtual {p1}, Luhz;->i()Ljava/util/Collection;

    .line 79
    .line 80
    .line 81
    move-result-object v8

    .line 82
    check-cast v8, Lwyx;

    .line 83
    .line 84
    invoke-virtual {v8, v5}, Lwyx;->E(I)Lxfp;

    .line 85
    .line 86
    .line 87
    move-result-object v8

    .line 88
    :goto_2
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 89
    .line 90
    .line 91
    move-result v9

    .line 92
    if-eqz v9, :cond_2

    .line 93
    .line 94
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object v9

    .line 98
    check-cast v9, Lulo;

    .line 99
    .line 100
    invoke-static {v9}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 101
    .line 102
    .line 103
    move-result-object v9

    .line 104
    invoke-static {v7, v9, v1}, Lgej;->b(Ljava/util/Locale;Ljava/util/Collection;Z)Lulo;

    .line 105
    .line 106
    .line 107
    move-result-object v9

    .line 108
    if-eqz v9, :cond_1

    .line 109
    .line 110
    invoke-virtual {v9}, Lulo;->i()Ljava/lang/String;

    .line 111
    .line 112
    .line 113
    move-result-object v10

    .line 114
    invoke-interface {v0, v10}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 115
    .line 116
    .line 117
    move-result v10

    .line 118
    if-eqz v10, :cond_1

    .line 119
    .line 120
    invoke-static {v9}, Luls;->h(Lulo;)Luls;

    .line 121
    .line 122
    .line 123
    move-result-object v9

    .line 124
    invoke-virtual {p2, v9}, Luhv;->c(Luls;)V

    .line 125
    .line 126
    .line 127
    :cond_1
    goto :goto_2

    .line 128
    :cond_2
    goto :goto_1

    .line 129
    :cond_3
    invoke-virtual {p2, v6}, Luhv;->e(Z)V

    .line 130
    .line 131
    .line 132
    invoke-virtual {p2}, Luhv;->a()Luhw;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    invoke-virtual {p3}, Lxgw;->b()Lxhu;

    .line 137
    .line 138
    .line 139
    move-result-object p1

    .line 140
    check-cast p1, Lxij;

    .line 141
    .line 142
    const/16 p2, 0x46

    .line 143
    .line 144
    invoke-interface {p1, v2, v3, p2, v4}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 145
    .line 146
    .line 147
    move-result-object p1

    .line 148
    check-cast p1, Lxij;

    .line 149
    .line 150
    const-string p2, "OverridesSlicing#getSlices(): result %s"

    .line 151
    .line 152
    invoke-interface {p1, p2, p0}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 153
    .line 154
    .line 155
    goto :goto_3

    .line 156
    :cond_4
    invoke-virtual {p2}, Luhv;->a()Luhw;

    .line 157
    .line 158
    .line 159
    move-result-object p0

    .line 160
    :goto_3
    return-object p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "SuperDelightOverridesSlicingStrategy"

    .line 2
    .line 3
    return-object p0
.end method
