.class public final Lpil;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Z

.field final synthetic b:Ljava/lang/Object;

.field final synthetic c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lffr;Landroid/view/inputmethod/EditorInfo;ZI)V
    .locals 0

    .line 1
    iput p4, p0, Lpil;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lpil;->b:Ljava/lang/Object;

    .line 4
    .line 5
    iput-boolean p3, p0, Lpil;->a:Z

    .line 6
    .line 7
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lpil;->c:Ljava/lang/Object;

    .line 11
    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public constructor <init>(Lpiq;Lpio;ZI)V
    .locals 0

    .line 16
    iput p4, p0, Lpil;->$cid:I

    iput-object p2, p0, Lpil;->b:Ljava/lang/Object;

    iput-boolean p3, p0, Lpil;->a:Z

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lpil;->c:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 9

    .line 1
    iget v0, p0, Lpil;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    sget-object v0, Lffr;->a:Lxhg;

    .line 7
    .line 8
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 9
    .line 10
    .line 11
    move-result-object v2

    .line 12
    const/16 v6, 0x289

    .line 13
    .line 14
    const-string v7, "SignboardExtension.java"

    .line 15
    .line 16
    const-string v3, "Failed to check if feature is installed"

    .line 17
    .line 18
    const-string v4, "com/google/android/apps/inputmethod/latin/signboard/SignboardExtension$5"

    .line 19
    .line 20
    const-string v5, "onFailure"

    .line 21
    .line 22
    move-object v8, p1

    .line 23
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 24
    .line 25
    .line 26
    iget-object p1, p0, Lpil;->c:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast p1, Lffr;

    .line 29
    .line 30
    iput-object v1, p1, Lffr;->F:Lycb;

    .line 31
    .line 32
    iget-boolean v0, p0, Lpil;->a:Z

    .line 33
    .line 34
    iget-object p0, p0, Lpil;->b:Ljava/lang/Object;

    .line 35
    .line 36
    check-cast p0, Landroid/view/inputmethod/EditorInfo;

    .line 37
    .line 38
    invoke-virtual {p1, p0, v0}, Lffr;->y(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    move-object v8, p1

    .line 43
    iget-object p1, p0, Lpil;->c:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast p1, Lpiq;

    .line 46
    .line 47
    iget-object v0, p1, Lpiq;->m:Lqzm;

    .line 48
    .line 49
    iget-object p0, p0, Lpil;->b:Ljava/lang/Object;

    .line 50
    .line 51
    move-object v2, p0

    .line 52
    check-cast v2, Lpio;

    .line 53
    .line 54
    invoke-virtual {v2, v0}, Lpio;->a(Lqzm;)V

    .line 55
    .line 56
    .line 57
    iget-object v0, p1, Lpiq;->D:Lpio;

    .line 58
    .line 59
    if-ne v0, p0, :cond_1

    .line 60
    .line 61
    iput-object v1, p1, Lpiq;->D:Lpio;

    .line 62
    .line 63
    :cond_1
    sget-object p0, Lpiq;->a:Lxhg;

    .line 64
    .line 65
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 66
    .line 67
    .line 68
    move-result-object v2

    .line 69
    const/16 v6, 0xec8

    .line 70
    .line 71
    const-string v7, "InputMethodEntryManager.java"

    .line 72
    .line 73
    const-string v3, "Failed to reload entry settings after restore"

    .line 74
    .line 75
    const-string v4, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager$7"

    .line 76
    .line 77
    const-string v5, "onFailure"

    .line 78
    .line 79
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 80
    .line 81
    .line 82
    :goto_0
    return-void
.end method

.method public final synthetic b(Ljava/lang/Object;)V
    .locals 7

    .line 1
    iget v0, p0, Lpil;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Ljava/lang/Void;

    .line 7
    .line 8
    iget-object p1, p0, Lpil;->c:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast p1, Lffr;

    .line 11
    .line 12
    iput-object v1, p1, Lffr;->F:Lycb;

    .line 13
    .line 14
    iget-boolean v0, p0, Lpil;->a:Z

    .line 15
    .line 16
    iget-object p0, p0, Lpil;->b:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast p0, Landroid/view/inputmethod/EditorInfo;

    .line 19
    .line 20
    invoke-virtual {p1, p0, v0}, Lffr;->y(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 21
    .line 22
    .line 23
    goto :goto_1

    .line 24
    :cond_0
    iget-object v0, p0, Lpil;->c:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast v0, Lpiq;

    .line 27
    .line 28
    iget-object v2, v0, Lpiq;->m:Lqzm;

    .line 29
    .line 30
    iget-object v3, p0, Lpil;->b:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast p1, Lwyx;

    .line 33
    .line 34
    move-object v4, v3

    .line 35
    check-cast v4, Lpio;

    .line 36
    .line 37
    iget-boolean v5, v4, Lpio;->d:Z

    .line 38
    .line 39
    invoke-virtual {v4, v2}, Lpio;->a(Lqzm;)V

    .line 40
    .line 41
    .line 42
    iget-object v2, v0, Lpiq;->D:Lpio;

    .line 43
    .line 44
    if-ne v2, v3, :cond_5

    .line 45
    .line 46
    iput-object v1, v0, Lpiq;->D:Lpio;

    .line 47
    .line 48
    iget-boolean p0, p0, Lpil;->a:Z

    .line 49
    .line 50
    if-eqz p0, :cond_1

    .line 51
    .line 52
    invoke-static {p1}, Lpiq;->J(Lwyx;)Lwyx;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    :cond_1
    if-eqz v5, :cond_2

    .line 57
    .line 58
    sget-object p0, Lpiq;->a:Lxhg;

    .line 59
    .line 60
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    check-cast p0, Lxhd;

    .line 65
    .line 66
    const/16 v2, 0xeb7

    .line 67
    .line 68
    const-string v3, "InputMethodEntryManager.java"

    .line 69
    .line 70
    const-string v4, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager$7"

    .line 71
    .line 72
    const-string v6, "onSuccess"

    .line 73
    .line 74
    invoke-interface {p0, v4, v6, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    check-cast p0, Lxhd;

    .line 79
    .line 80
    const-string v2, "Don\'t persist the enabled entries and current entry to the data store when entry setting is changed during loading task running"

    .line 81
    .line 82
    invoke-interface {p0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    :cond_2
    xor-int/lit8 v5, v5, 0x1

    .line 86
    .line 87
    invoke-virtual {v0, p1, v5}, Lpiq;->R(Lwyx;Z)V

    .line 88
    .line 89
    .line 90
    iget-object p0, v0, Lpiq;->n:Lpid;

    .line 91
    .line 92
    invoke-virtual {p0}, Lpid;->a()Lpix;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    if-eqz p0, :cond_3

    .line 97
    .line 98
    iget-object v2, p0, Lpix;->a:Lskw;

    .line 99
    .line 100
    iget-object p0, p0, Lpix;->b:Ljava/lang/String;

    .line 101
    .line 102
    invoke-static {p1, v2, p0}, Lpiq;->C(Ljava/util/Collection;Lskw;Ljava/lang/String;)Lpho;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    goto :goto_0

    .line 107
    :cond_3
    move-object p0, v1

    .line 108
    :goto_0
    if-nez p0, :cond_4

    .line 109
    .line 110
    const/4 p0, 0x0

    .line 111
    invoke-virtual {p1, p0}, Lwyx;->get(I)Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    check-cast p0, Lpho;

    .line 116
    .line 117
    :cond_4
    sget-object p1, Lpib;->a:Lpib;

    .line 118
    .line 119
    invoke-virtual {v0, p0, p1, v1, v5}, Lpiq;->Q(Lpho;Lpib;Ljava/lang/Runnable;Z)V

    .line 120
    .line 121
    .line 122
    invoke-virtual {v0}, Lpiq;->ah()V

    .line 123
    .line 124
    .line 125
    :cond_5
    :goto_1
    return-void
.end method
