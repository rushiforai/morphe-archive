.class public final Lhfr;
.super Lipv;
.source "PG"

# interfaces
.implements Lhfy;


# static fields
.field private static final c:Lxhg;


# instance fields
.field public a:Z

.field public b:Lacjv;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/ManualWritingToolsDetector"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhfr;->c:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lipv;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lhfr;->a:Z

    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final c(Lipu;Lipu;)V
    .locals 4

    .line 1
    iget-boolean v0, p0, Lhfr;->a:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lhfr;->b:Lacjv;

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    iget-boolean v0, p2, Lipu;->k:Z

    .line 10
    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    iget-object v0, p2, Lipu;->l:Lovu;

    .line 14
    .line 15
    if-eqz v0, :cond_1

    .line 16
    .line 17
    iget-object p2, p2, Lipu;->c:Lipt;

    .line 18
    .line 19
    sget-object v1, Lipt;->e:Lipt;

    .line 20
    .line 21
    if-ne p2, v1, :cond_1

    .line 22
    .line 23
    iget-boolean v1, p1, Lipu;->k:Z

    .line 24
    .line 25
    if-eqz v1, :cond_0

    .line 26
    .line 27
    iget-object v1, p1, Lipu;->l:Lovu;

    .line 28
    .line 29
    if-ne v0, v1, :cond_0

    .line 30
    .line 31
    iget-object p1, p1, Lipu;->c:Lipt;

    .line 32
    .line 33
    if-eq p2, p1, :cond_1

    .line 34
    .line 35
    :cond_0
    sget-object p1, Lhfr;->c:Lxhg;

    .line 36
    .line 37
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    check-cast p1, Lxhd;

    .line 42
    .line 43
    const/16 p2, 0x46

    .line 44
    .line 45
    const-string v1, "ManualWritingToolsDetector.java"

    .line 46
    .line 47
    const-string v2, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/ManualWritingToolsDetector"

    .line 48
    .line 49
    const-string v3, "onGenAiStateChanged"

    .line 50
    .line 51
    invoke-interface {p1, v2, v3, p2, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    check-cast p1, Lxhd;

    .line 56
    .line 57
    const-string p2, "Manual selection of draft is detected in Writing Tools: %s"

    .line 58
    .line 59
    invoke-interface {p1, p2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    sget-object p1, Lovu;->e:Lovu;

    .line 63
    .line 64
    if-eq v0, p1, :cond_1

    .line 65
    .line 66
    invoke-virtual {v0}, Lovu;->ordinal()I

    .line 67
    .line 68
    .line 69
    move-result p1

    .line 70
    packed-switch p1, :pswitch_data_0

    .line 71
    .line 72
    .line 73
    new-instance p0, Ljava/lang/RuntimeException;

    .line 74
    .line 75
    const/4 p1, 0x0

    .line 76
    invoke-direct {p0, p1, p1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 77
    .line 78
    .line 79
    throw p0

    .line 80
    :pswitch_0
    sget-object p1, Lhgc;->n:Lhgc;

    .line 81
    .line 82
    goto :goto_0

    .line 83
    :pswitch_1
    sget-object p1, Lhgc;->m:Lhgc;

    .line 84
    .line 85
    goto :goto_0

    .line 86
    :pswitch_2
    sget-object p1, Lhgc;->l:Lhgc;

    .line 87
    .line 88
    goto :goto_0

    .line 89
    :pswitch_3
    sget-object p1, Lhgc;->k:Lhgc;

    .line 90
    .line 91
    goto :goto_0

    .line 92
    :pswitch_4
    sget-object p1, Lhgc;->j:Lhgc;

    .line 93
    .line 94
    goto :goto_0

    .line 95
    :pswitch_5
    sget-object p1, Lhgc;->i:Lhgc;

    .line 96
    .line 97
    goto :goto_0

    .line 98
    :pswitch_6
    sget-object p1, Lhgc;->h:Lhgc;

    .line 99
    .line 100
    goto :goto_0

    .line 101
    :pswitch_7
    sget-object p1, Lhgc;->a:Lhgc;

    .line 102
    .line 103
    :goto_0
    sget-object p2, Lhgc;->a:Lhgc;

    .line 104
    .line 105
    if-eq p1, p2, :cond_1

    .line 106
    .line 107
    iget-object p0, p0, Lhfr;->b:Lacjv;

    .line 108
    .line 109
    if-eqz p0, :cond_1

    .line 110
    .line 111
    const/4 p2, 0x4

    .line 112
    invoke-virtual {p0, p1, p2}, Lacjv;->al(Lhgc;I)V

    .line 113
    .line 114
    .line 115
    :cond_1
    return-void

    .line 116
    nop

    .line 117
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_7
        :pswitch_7
        :pswitch_7
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
        :pswitch_7
        :pswitch_7
    .end packed-switch
.end method
