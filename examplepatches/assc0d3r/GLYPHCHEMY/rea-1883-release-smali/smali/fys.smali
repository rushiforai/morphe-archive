.class public final Lfys;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Luhx;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Ljava/util/Locale;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/LocaleSlicingStrategy"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfys;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Ljava/util/Locale;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfys;->b:Ljava/util/Locale;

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
    .locals 6

    .line 1
    sget-object p2, Luhw;->d:Luhw;

    .line 2
    .line 3
    new-instance p2, Luhv;

    .line 4
    .line 5
    invoke-direct {p2}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    const/4 p3, 0x1

    .line 9
    invoke-virtual {p2, p3}, Luhv;->e(Z)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p1}, Luhz;->i()Ljava/util/Collection;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    check-cast p1, Lwyx;

    .line 17
    .line 18
    const/4 p3, 0x0

    .line 19
    invoke-virtual {p1, p3}, Lwyx;->E(I)Lxfp;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 24
    .line 25
    .line 26
    move-result p3

    .line 27
    if-eqz p3, :cond_2

    .line 28
    .line 29
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p3

    .line 33
    check-cast p3, Lulo;

    .line 34
    .line 35
    invoke-virtual {p3}, Lulo;->n()Lukc;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    const-string v1, "locale"

    .line 40
    .line 41
    const-string v2, ""

    .line 42
    .line 43
    invoke-virtual {v0, v1, v2}, Lukc;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 48
    .line 49
    .line 50
    move-result v1

    .line 51
    const-string v2, "getSlices"

    .line 52
    .line 53
    const-string v3, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/LocaleSlicingStrategy"

    .line 54
    .line 55
    const-string v4, "LocaleSlicingStrategy.java"

    .line 56
    .line 57
    if-eqz v1, :cond_0

    .line 58
    .line 59
    sget-object p3, Lfys;->a:Lxhg;

    .line 60
    .line 61
    invoke-virtual {p3}, Lxgw;->d()Lxhu;

    .line 62
    .line 63
    .line 64
    move-result-object p3

    .line 65
    check-cast p3, Lxhd;

    .line 66
    .line 67
    const/16 v0, 0x2e

    .line 68
    .line 69
    invoke-interface {p3, v3, v2, v0, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 70
    .line 71
    .line 72
    move-result-object p3

    .line 73
    check-cast p3, Lxhd;

    .line 74
    .line 75
    const-string v0, "getSlices() : Could not get packLocaleStr from manifest"

    .line 76
    .line 77
    invoke-interface {p3, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    goto :goto_1

    .line 81
    :cond_0
    invoke-static {v0}, Lskz;->c(Ljava/lang/String;)Ljava/util/Locale;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    iget-object v1, p0, Lfys;->b:Ljava/util/Locale;

    .line 86
    .line 87
    invoke-static {v0, v1}, Lskz;->d(Ljava/util/Locale;Ljava/util/Locale;)Z

    .line 88
    .line 89
    .line 90
    move-result v1

    .line 91
    if-eqz v1, :cond_1

    .line 92
    .line 93
    sget-object v1, Lfys;->a:Lxhg;

    .line 94
    .line 95
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 96
    .line 97
    .line 98
    move-result-object v1

    .line 99
    check-cast v1, Lxhd;

    .line 100
    .line 101
    const/16 v5, 0x36

    .line 102
    .line 103
    invoke-interface {v1, v3, v2, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 104
    .line 105
    .line 106
    move-result-object v1

    .line 107
    check-cast v1, Lxhd;

    .line 108
    .line 109
    const-string v2, "Found queries pack for locale: %s"

    .line 110
    .line 111
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 112
    .line 113
    .line 114
    invoke-static {}, Luls;->g()Lulr;

    .line 115
    .line 116
    .line 117
    move-result-object v0

    .line 118
    invoke-virtual {v0, p3}, Lulr;->f(Lulo;)V

    .line 119
    .line 120
    .line 121
    invoke-virtual {v0}, Lulr;->a()Luls;

    .line 122
    .line 123
    .line 124
    move-result-object p3

    .line 125
    invoke-virtual {p2, p3}, Luhv;->c(Luls;)V

    .line 126
    .line 127
    .line 128
    :cond_1
    :goto_1
    goto :goto_0

    .line 129
    :cond_2
    invoke-virtual {p2}, Luhv;->a()Luhw;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    return-object p0
.end method
