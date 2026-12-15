.class public final Lgmk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Luhx;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Landroid/content/Context;

.field private final c:Lfyq;

.field private final d:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/data/emoji/search/EmojiSlicingStrategy"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgmk;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;ZLfyq;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgmk;->b:Landroid/content/Context;

    .line 5
    .line 6
    iput-boolean p2, p0, Lgmk;->d:Z

    .line 7
    .line 8
    iput-object p3, p0, Lgmk;->c:Lfyq;

    .line 9
    .line 10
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
    sget-object p3, Luhw;->d:Luhw;

    .line 2
    .line 3
    new-instance p3, Luhv;

    .line 4
    .line 5
    invoke-direct {p3}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x1

    .line 9
    invoke-virtual {p3, v0}, Luhv;->e(Z)V

    .line 10
    .line 11
    .line 12
    const-string v1, "enabled_locales"

    .line 13
    .line 14
    invoke-virtual {p2, v1}, Lukc;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object p2

    .line 18
    instance-of v1, p2, [Ljava/util/Locale;

    .line 19
    .line 20
    if-eqz v1, :cond_0

    .line 21
    .line 22
    check-cast p2, [Ljava/util/Locale;

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    const/4 p2, 0x0

    .line 26
    :goto_0
    const-string v1, "EmojiSlicingStrategy.java"

    .line 27
    .line 28
    const-string v2, "com/google/android/apps/inputmethod/libs/expression/data/emoji/search/EmojiSlicingStrategy"

    .line 29
    .line 30
    if-eqz p2, :cond_5

    .line 31
    .line 32
    array-length v3, p2

    .line 33
    if-eqz v3, :cond_5

    .line 34
    .line 35
    invoke-virtual {p1}, Luhz;->i()Ljava/util/Collection;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    new-instance v4, Ljava/util/LinkedHashSet;

    .line 40
    .line 41
    invoke-direct {v4}, Ljava/util/LinkedHashSet;-><init>()V

    .line 42
    .line 43
    .line 44
    iget-boolean v5, p0, Lgmk;->d:Z

    .line 45
    .line 46
    const/4 v6, 0x0

    .line 47
    if-eqz v5, :cond_1

    .line 48
    .line 49
    iget-object v5, p0, Lgmk;->c:Lfyq;

    .line 50
    .line 51
    invoke-interface {v5}, Lfyq;->a()Z

    .line 52
    .line 53
    .line 54
    move-result v5

    .line 55
    if-nez v5, :cond_2

    .line 56
    .line 57
    :cond_1
    move v0, v6

    .line 58
    :cond_2
    move v5, v6

    .line 59
    :goto_1
    if-ge v6, v3, :cond_4

    .line 60
    .line 61
    aget-object v7, p2, v6

    .line 62
    .line 63
    iget-object v8, p0, Lgmk;->b:Landroid/content/Context;

    .line 64
    .line 65
    invoke-static {v8, v7, p1}, Lhbo;->a(Landroid/content/Context;Ljava/util/Locale;Ljava/util/Collection;)Lulo;

    .line 66
    .line 67
    .line 68
    move-result-object v7

    .line 69
    if-eqz v7, :cond_3

    .line 70
    .line 71
    invoke-interface {v4, v7}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 72
    .line 73
    .line 74
    move-result v8

    .line 75
    if-eqz v8, :cond_3

    .line 76
    .line 77
    invoke-static {}, Luls;->g()Lulr;

    .line 78
    .line 79
    .line 80
    move-result-object v8

    .line 81
    invoke-virtual {v8, v7}, Lulr;->f(Lulo;)V

    .line 82
    .line 83
    .line 84
    invoke-virtual {v8, v0}, Lulr;->g(I)V

    .line 85
    .line 86
    .line 87
    const/4 v7, 0x2

    .line 88
    invoke-virtual {v8, v7}, Lulr;->d(I)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {v8}, Lulr;->a()Luls;

    .line 92
    .line 93
    .line 94
    move-result-object v7

    .line 95
    invoke-virtual {p3, v7}, Luhv;->c(Luls;)V

    .line 96
    .line 97
    .line 98
    add-int/lit8 v5, v5, 0x1

    .line 99
    .line 100
    :cond_3
    add-int/lit8 v6, v6, 0x1

    .line 101
    .line 102
    goto :goto_1

    .line 103
    :cond_4
    sget-object p0, Lgmk;->a:Lxhg;

    .line 104
    .line 105
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    check-cast p0, Lxhd;

    .line 110
    .line 111
    const-string p1, "matchEnabledLocalesWithPackLocales"

    .line 112
    .line 113
    const/16 p2, 0x81

    .line 114
    .line 115
    invoke-interface {p0, v2, p1, p2, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    check-cast p0, Lxhd;

    .line 120
    .line 121
    const-string p1, "matchEnabledLocalesWithPackLocales() : User enabled %d locales; returning %d slices"

    .line 122
    .line 123
    invoke-interface {p0, p1, v3, v5}, Lxhd;->z(Ljava/lang/String;II)V

    .line 124
    .line 125
    .line 126
    invoke-virtual {p3}, Luhv;->a()Luhw;

    .line 127
    .line 128
    .line 129
    move-result-object p0

    .line 130
    goto :goto_2

    .line 131
    :cond_5
    sget-object p0, Lgmk;->a:Lxhg;

    .line 132
    .line 133
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 134
    .line 135
    .line 136
    move-result-object p0

    .line 137
    check-cast p0, Lxhd;

    .line 138
    .line 139
    const-string p1, "getSlices"

    .line 140
    .line 141
    const/16 p2, 0x58

    .line 142
    .line 143
    invoke-interface {p0, v2, p1, p2, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 144
    .line 145
    .line 146
    move-result-object p0

    .line 147
    check-cast p0, Lxhd;

    .line 148
    .line 149
    const-string p1, "getSlices() : Received null or empty userEnabledLocales."

    .line 150
    .line 151
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 152
    .line 153
    .line 154
    invoke-virtual {p3}, Luhv;->a()Luhw;

    .line 155
    .line 156
    .line 157
    move-result-object p0

    .line 158
    :goto_2
    return-object p0
.end method
