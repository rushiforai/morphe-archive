.class public final synthetic Lkhf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:F

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;IFI)V
    .locals 0

    .line 1
    iput p5, p0, Lkhf;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkhf;->c:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lkhf;->d:Ljava/lang/Object;

    .line 9
    .line 10
    iput p3, p0, Lkhf;->a:I

    .line 11
    .line 12
    iput p4, p0, Lkhf;->b:F

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 7

    .line 1
    iget v0, p0, Lkhf;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Lfob;

    .line 6
    .line 7
    iget-object p1, p1, Lfob;->a:[F

    .line 8
    .line 9
    iget-object v0, p0, Lkhf;->c:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast v0, Ljev;

    .line 12
    .line 13
    iget-object v1, v0, Ljev;->g:Lqif;

    .line 14
    .line 15
    iget-object v2, v0, Ljev;->c:Lqhw;

    .line 16
    .line 17
    iget v3, p0, Lkhf;->b:F

    .line 18
    .line 19
    iget v4, p0, Lkhf;->a:I

    .line 20
    .line 21
    iget-object p0, p0, Lkhf;->d:Ljava/lang/Object;

    .line 22
    .line 23
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 24
    .line 25
    .line 26
    move-result-object v5

    .line 27
    invoke-interface {v2, v1}, Lqhw;->e(Lqif;)Lqib;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    invoke-interface {p0, p1, v4, v3}, Ljfv;->a([FIF)Lorm;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    new-instance p1, Lfyx;

    .line 36
    .line 37
    const/16 v2, 0x10

    .line 38
    .line 39
    invoke-direct {p1, v2}, Lfyx;-><init>(I)V

    .line 40
    .line 41
    .line 42
    sget-object v2, Lyav;->a:Lyav;

    .line 43
    .line 44
    const-class v3, Ljava/lang/Throwable;

    .line 45
    .line 46
    invoke-virtual {p0, v3, p1, v2}, Lorm;->d(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    new-instance p1, Lfir;

    .line 51
    .line 52
    const/16 v3, 0xc

    .line 53
    .line 54
    invoke-direct {p1, v0, v1, v5, v3}, Lfir;-><init>(Ljev;Lqib;Lj$/time/Instant;I)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {p0, p1, v2}, Lorm;->F(Lybn;Ljava/util/concurrent/Executor;)V

    .line 58
    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_0
    check-cast p1, Lpho;

    .line 62
    .line 63
    if-nez p1, :cond_1

    .line 64
    .line 65
    invoke-static {}, Lxku;->ag()Lycb;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    goto :goto_0

    .line 70
    :cond_1
    iget v3, p0, Lkhf;->b:F

    .line 71
    .line 72
    iget v0, p0, Lkhf;->a:I

    .line 73
    .line 74
    iget-object v1, p0, Lkhf;->d:Ljava/lang/Object;

    .line 75
    .line 76
    iget-object p0, p0, Lkhf;->c:Ljava/lang/Object;

    .line 77
    .line 78
    invoke-interface {p1}, Lpho;->g()Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 79
    .line 80
    .line 81
    move-result-object v6

    .line 82
    check-cast p0, Landroid/content/Context;

    .line 83
    .line 84
    move-object v2, v1

    .line 85
    invoke-static {p0, v6}, Lfhf;->bm(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)I

    .line 86
    .line 87
    .line 88
    move-result v1

    .line 89
    iget-object v4, v6, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 90
    .line 91
    iget v5, v4, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->i:I

    .line 92
    .line 93
    check-cast v2, Lrrp;

    .line 94
    .line 95
    invoke-static {p0, v2, v1, v5}, Lfhf;->bo(Landroid/content/Context;Lrrp;II)Lidi;

    .line 96
    .line 97
    .line 98
    move-result-object v2

    .line 99
    invoke-virtual {v2, v0}, Lidi;->c(I)V

    .line 100
    .line 101
    .line 102
    invoke-virtual {v2}, Lidi;->a()Lrvr;

    .line 103
    .line 104
    .line 105
    move-result-object v2

    .line 106
    invoke-static {p0, v1}, Lpvr;->e(Landroid/content/Context;I)I

    .line 107
    .line 108
    .line 109
    move-result v4

    .line 110
    move-object v0, p0

    .line 111
    invoke-static/range {v0 .. v5}, Lfhf;->bq(Landroid/content/Context;ILrrc;FII)Lieb;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    sget-object v0, Lqge;->b:Lqge;

    .line 116
    .line 117
    invoke-virtual {p0, v6, p1, v0, v1}, Lieb;->b(Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lpho;Lqge;I)Lycb;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    :goto_0
    return-object p0
.end method
