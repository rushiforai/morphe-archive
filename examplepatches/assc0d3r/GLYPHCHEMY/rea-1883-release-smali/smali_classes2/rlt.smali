.class final Lrlt;
.super Lphe;
.source "PG"


# instance fields
.field final synthetic a:Lrlv;

.field private b:Lpix;


# direct methods
.method public constructor <init>(Lrlv;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lrlt;->a:Lrlv;

    .line 5
    .line 6
    invoke-direct {p0}, Lphe;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final e(Lpho;Lpib;)V
    .locals 7

    .line 1
    sget-object v0, Lrlv;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lxhd;

    .line 8
    .line 9
    const/16 v2, 0xc8

    .line 10
    .line 11
    const-string v3, "com/google/android/libraries/inputmethod/subtypes/SystemSubtypesReportModule$2"

    .line 12
    .line 13
    const-string v4, "onCurrentInputMethodEntryChanged"

    .line 14
    .line 15
    const-string v5, "SystemSubtypesReportModule.java"

    .line 16
    .line 17
    invoke-interface {v1, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lxhd;

    .line 22
    .line 23
    if-nez p1, :cond_0

    .line 24
    .line 25
    const-string v2, "null"

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    invoke-interface {p1}, Lpho;->i()Lskw;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    :goto_0
    const-string v6, "entry: %s, source: %s"

    .line 33
    .line 34
    invoke-interface {v1, v6, v2, p2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    if-nez p1, :cond_1

    .line 38
    .line 39
    const/4 v1, 0x0

    .line 40
    goto :goto_1

    .line 41
    :cond_1
    invoke-static {p1}, Lpix;->a(Lpho;)Lpix;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    :goto_1
    if-eqz p1, :cond_3

    .line 46
    .line 47
    sget-object v2, Lpib;->b:Lpib;

    .line 48
    .line 49
    if-ne p2, v2, :cond_2

    .line 50
    .line 51
    invoke-static {}, Lpmj;->g()Z

    .line 52
    .line 53
    .line 54
    move-result p2

    .line 55
    if-eqz p2, :cond_3

    .line 56
    .line 57
    invoke-static {}, Lpmj;->c()Landroid/view/inputmethod/EditorInfo;

    .line 58
    .line 59
    .line 60
    move-result-object p2

    .line 61
    invoke-static {p2}, Lodi;->C(Landroid/view/inputmethod/EditorInfo;)Z

    .line 62
    .line 63
    .line 64
    move-result p2

    .line 65
    if-nez p2, :cond_3

    .line 66
    .line 67
    invoke-interface {p1}, Lpho;->a()Landroid/content/Context;

    .line 68
    .line 69
    .line 70
    move-result-object p2

    .line 71
    const/4 v0, 0x3

    .line 72
    invoke-interface {p1, v0}, Lpho;->n(I)Ljava/lang/CharSequence;

    .line 73
    .line 74
    .line 75
    move-result-object p1

    .line 76
    const/4 v0, 0x0

    .line 77
    invoke-static {p2, v0, p1, v0}, Lnrp;->ak(Landroid/content/Context;ILjava/lang/CharSequence;Z)V

    .line 78
    .line 79
    .line 80
    goto :goto_2

    .line 81
    :cond_2
    iget-object p2, p0, Lrlt;->b:Lpix;

    .line 82
    .line 83
    invoke-static {v1, p2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 84
    .line 85
    .line 86
    move-result p2

    .line 87
    if-nez p2, :cond_3

    .line 88
    .line 89
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 90
    .line 91
    .line 92
    move-result-object p2

    .line 93
    check-cast p2, Lxhd;

    .line 94
    .line 95
    const/16 v0, 0xd6

    .line 96
    .line 97
    invoke-interface {p2, v3, v4, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 98
    .line 99
    .line 100
    move-result-object p2

    .line 101
    check-cast p2, Lxhd;

    .line 102
    .line 103
    invoke-interface {p1}, Lpho;->i()Lskw;

    .line 104
    .line 105
    .line 106
    move-result-object v0

    .line 107
    const-string v2, "switchSubtype(%s)"

    .line 108
    .line 109
    invoke-interface {p2, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 110
    .line 111
    .line 112
    iget-object p2, p0, Lrlt;->a:Lrlv;

    .line 113
    .line 114
    invoke-virtual {p2, p1}, Lrlv;->d(Lpho;)V

    .line 115
    .line 116
    .line 117
    :cond_3
    :goto_2
    iput-object v1, p0, Lrlt;->b:Lpix;

    .line 118
    .line 119
    return-void
.end method
