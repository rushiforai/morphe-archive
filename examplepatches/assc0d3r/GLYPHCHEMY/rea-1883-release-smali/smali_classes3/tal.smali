.class public final synthetic Ltal;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Z

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lhub;ZI)V
    .locals 0

    .line 1
    iput p3, p0, Ltal;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ltal;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-boolean p2, p0, Ltal;->a:Z

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(ZLkxw;I)V
    .locals 0

    .line 11
    iput p3, p0, Ltal;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-boolean p1, p0, Ltal;->a:Z

    iput-object p2, p0, Ltal;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Ltal;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-eqz v1, :cond_3

    .line 7
    .line 8
    move-object/from16 v1, p1

    .line 9
    .line 10
    check-cast v1, Lwjm;

    .line 11
    .line 12
    iget-object v3, v0, Ltal;->b:Ljava/lang/Object;

    .line 13
    .line 14
    sget-object v4, Lwjm;->b:Lwjm;

    .line 15
    .line 16
    if-ne v1, v4, :cond_1

    .line 17
    .line 18
    check-cast v3, Lhub;

    .line 19
    .line 20
    iget-object v1, v3, Lhub;->g:Lwmh;

    .line 21
    .line 22
    if-eqz v1, :cond_2

    .line 23
    .line 24
    iget-boolean v0, v0, Ltal;->a:Z

    .line 25
    .line 26
    if-eqz v0, :cond_0

    .line 27
    .line 28
    sget-object v0, Lwjm;->c:Lwjm;

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    sget-object v0, Lwjm;->d:Lwjm;

    .line 32
    .line 33
    :goto_0
    invoke-virtual {v1, v0, v2}, Lwmh;->h(Lwjm;Z)V

    .line 34
    .line 35
    .line 36
    goto :goto_1

    .line 37
    :cond_1
    sget-object v0, Lwjm;->d:Lwjm;

    .line 38
    .line 39
    if-ne v1, v0, :cond_2

    .line 40
    .line 41
    check-cast v3, Lhub;

    .line 42
    .line 43
    invoke-virtual {v3}, Lhub;->a()V

    .line 44
    .line 45
    .line 46
    :cond_2
    :goto_1
    sget-object v0, Lactx;->a:Lactx;

    .line 47
    .line 48
    goto :goto_3

    .line 49
    :cond_3
    move-object/from16 v3, p1

    .line 50
    .line 51
    check-cast v3, Ltaq;

    .line 52
    .line 53
    const-string v1, "it"

    .line 54
    .line 55
    invoke-static {v3, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    iget-object v1, v3, Ltaq;->d:Ltao;

    .line 59
    .line 60
    const/4 v4, 0x1

    .line 61
    const/4 v5, 0x2

    .line 62
    invoke-static {v1, v4, v2, v5}, Ltao;->a(Ltao;ZZI)Ltao;

    .line 63
    .line 64
    .line 65
    move-result-object v7

    .line 66
    iget-boolean v11, v0, Ltal;->a:Z

    .line 67
    .line 68
    if-eqz v11, :cond_4

    .line 69
    .line 70
    iget-object v0, v0, Ltal;->b:Ljava/lang/Object;

    .line 71
    .line 72
    new-instance v1, Ltan;

    .line 73
    .line 74
    const/4 v2, 0x0

    .line 75
    invoke-direct {v1, v2}, Ltan;-><init>([B)V

    .line 76
    .line 77
    .line 78
    goto :goto_2

    .line 79
    :cond_4
    iget-object v0, v3, Ltaq;->g:Lkxw;

    .line 80
    .line 81
    iget-object v1, v3, Ltaq;->i:Ltan;

    .line 82
    .line 83
    :goto_2
    move-object v12, v1

    .line 84
    move-object v10, v0

    .line 85
    check-cast v10, Lkxw;

    .line 86
    .line 87
    const/16 v17, 0x0

    .line 88
    .line 89
    const/16 v18, 0x3e33

    .line 90
    .line 91
    const/4 v4, 0x0

    .line 92
    const/4 v5, 0x0

    .line 93
    const/4 v6, 0x0

    .line 94
    const/4 v8, 0x0

    .line 95
    const/4 v9, 0x0

    .line 96
    const/4 v13, 0x0

    .line 97
    const/4 v14, 0x0

    .line 98
    const/4 v15, 0x0

    .line 99
    const/16 v16, 0x0

    .line 100
    .line 101
    invoke-static/range {v3 .. v18}, Ltaq;->f(Ltaq;Ltjn;Lycb;ZLtao;Lkyp;ILkxw;ZLtan;Lwyx;ZLkyi;Lj$/util/Optional;ZI)Ltaq;

    .line 102
    .line 103
    .line 104
    move-result-object v0

    .line 105
    :goto_3
    return-object v0
.end method
