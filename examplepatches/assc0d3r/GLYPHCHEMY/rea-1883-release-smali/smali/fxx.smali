.class public final Lfxx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Luhx;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Lwyx;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/crank/modelmanager/CrankSlicingStrategy"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfxx;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lwyx;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfxx;->b:Lwyx;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final synthetic a()V
    .locals 0

    .line 1
    return-void
.end method

.method public final b(Luhz;Lukc;Lucn;)Luhw;
    .locals 9

    .line 1
    new-instance p2, Ljava/util/HashSet;

    .line 2
    .line 3
    invoke-direct {p2}, Ljava/util/HashSet;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lfxx;->b:Lwyx;

    .line 7
    .line 8
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 9
    .line 10
    .line 11
    move-result p3

    .line 12
    const/4 v0, 0x0

    .line 13
    move v1, v0

    .line 14
    :goto_0
    if-ge v1, p3, :cond_3

    .line 15
    .line 16
    invoke-interface {p0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    check-cast v2, Ljava/util/Locale;

    .line 21
    .line 22
    invoke-virtual {p1}, Luhz;->i()Ljava/util/Collection;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    check-cast v3, Lwyx;

    .line 27
    .line 28
    invoke-virtual {v3, v0}, Lwyx;->E(I)Lxfp;

    .line 29
    .line 30
    .line 31
    move-result-object v3

    .line 32
    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 33
    .line 34
    .line 35
    move-result v4

    .line 36
    add-int/lit8 v5, v1, 0x1

    .line 37
    .line 38
    if-eqz v4, :cond_2

    .line 39
    .line 40
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v4

    .line 44
    check-cast v4, Lulo;

    .line 45
    .line 46
    invoke-virtual {v4}, Lulo;->n()Lukc;

    .line 47
    .line 48
    .line 49
    move-result-object v5

    .line 50
    const-string v6, "locale"

    .line 51
    .line 52
    const-string v7, ""

    .line 53
    .line 54
    invoke-virtual {v5, v6, v7}, Lukc;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object v5

    .line 58
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 59
    .line 60
    .line 61
    move-result v6

    .line 62
    if-eqz v6, :cond_0

    .line 63
    .line 64
    sget-object v4, Lfxx;->a:Lxhg;

    .line 65
    .line 66
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 67
    .line 68
    .line 69
    move-result-object v4

    .line 70
    check-cast v4, Lxhd;

    .line 71
    .line 72
    const/16 v5, 0x31

    .line 73
    .line 74
    const-string v6, "CrankSlicingStrategy.java"

    .line 75
    .line 76
    const-string v7, "com/google/android/apps/inputmethod/libs/crank/modelmanager/CrankSlicingStrategy"

    .line 77
    .line 78
    const-string v8, "getSlices"

    .line 79
    .line 80
    invoke-interface {v4, v7, v8, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 81
    .line 82
    .line 83
    move-result-object v4

    .line 84
    check-cast v4, Lxhd;

    .line 85
    .line 86
    const-string v5, "getSlices() : Could not get packLocaleStr from manifest"

    .line 87
    .line 88
    invoke-interface {v4, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    goto :goto_2

    .line 92
    :cond_0
    invoke-static {v5}, Lskz;->c(Ljava/lang/String;)Ljava/util/Locale;

    .line 93
    .line 94
    .line 95
    move-result-object v5

    .line 96
    invoke-static {v5, v2}, Lskz;->d(Ljava/util/Locale;Ljava/util/Locale;)Z

    .line 97
    .line 98
    .line 99
    move-result v5

    .line 100
    if-eqz v5, :cond_1

    .line 101
    .line 102
    invoke-static {}, Luls;->g()Lulr;

    .line 103
    .line 104
    .line 105
    move-result-object v5

    .line 106
    invoke-virtual {v5, v4}, Lulr;->f(Lulo;)V

    .line 107
    .line 108
    .line 109
    invoke-virtual {v5}, Lulr;->a()Luls;

    .line 110
    .line 111
    .line 112
    move-result-object v4

    .line 113
    invoke-interface {p2, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 114
    .line 115
    .line 116
    :cond_1
    :goto_2
    goto :goto_1

    .line 117
    :cond_2
    move v1, v5

    .line 118
    goto :goto_0

    .line 119
    :cond_3
    sget-object p0, Luhw;->d:Luhw;

    .line 120
    .line 121
    new-instance p0, Luhv;

    .line 122
    .line 123
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 124
    .line 125
    .line 126
    const/4 p1, 0x1

    .line 127
    invoke-virtual {p0, p1}, Luhv;->e(Z)V

    .line 128
    .line 129
    .line 130
    invoke-virtual {p0, p2}, Luhv;->d(Ljava/util/Collection;)V

    .line 131
    .line 132
    .line 133
    invoke-virtual {p0}, Luhv;->a()Luhw;

    .line 134
    .line 135
    .line 136
    move-result-object p0

    .line 137
    return-object p0
.end method
