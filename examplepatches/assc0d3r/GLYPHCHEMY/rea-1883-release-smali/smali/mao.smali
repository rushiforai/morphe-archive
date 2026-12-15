.class public final synthetic Lmao;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwrm;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/String;

.field public final synthetic b:Llxp;

.field public final synthetic c:I


# direct methods
.method public synthetic constructor <init>(Ljava/lang/String;Llxp;II)V
    .locals 0

    .line 1
    iput p4, p0, Lmao;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lmao;->a:Ljava/lang/String;

    .line 7
    .line 8
    iput-object p2, p0, Lmao;->b:Llxp;

    .line 9
    .line 10
    iput p3, p0, Lmao;->c:I

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    iget v0, p0, Lmao;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    check-cast p1, Lufm;

    .line 8
    .line 9
    iget-object v0, p1, Lufm;->f:Ljava/lang/String;

    .line 10
    .line 11
    iget-object v3, p0, Lmao;->a:Ljava/lang/String;

    .line 12
    .line 13
    invoke-virtual {v0, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_3

    .line 18
    .line 19
    iget v0, p1, Lufm;->c:I

    .line 20
    .line 21
    const/4 v3, 0x4

    .line 22
    if-ne v0, v3, :cond_0

    .line 23
    .line 24
    iget-object v0, p1, Lufm;->d:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast v0, Lufg;

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    sget-object v0, Lufg;->a:Lufg;

    .line 30
    .line 31
    :goto_0
    iget-object v3, p0, Lmao;->b:Llxp;

    .line 32
    .line 33
    iget-object v0, v0, Lufg;->c:Ljava/lang/String;

    .line 34
    .line 35
    invoke-virtual {v3}, Llxp;->a()Lufg;

    .line 36
    .line 37
    .line 38
    move-result-object v3

    .line 39
    iget-object v3, v3, Lufg;->c:Ljava/lang/String;

    .line 40
    .line 41
    invoke-virtual {v0, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    move-result v0

    .line 45
    if-eqz v0, :cond_3

    .line 46
    .line 47
    iget p0, p0, Lmao;->c:I

    .line 48
    .line 49
    iget p1, p1, Lufm;->g:I

    .line 50
    .line 51
    if-ne p1, p0, :cond_3

    .line 52
    .line 53
    goto :goto_2

    .line 54
    :cond_1
    check-cast p1, Lufm;

    .line 55
    .line 56
    iget-object v0, p1, Lufm;->f:Ljava/lang/String;

    .line 57
    .line 58
    iget-object v3, p0, Lmao;->a:Ljava/lang/String;

    .line 59
    .line 60
    invoke-virtual {v0, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 61
    .line 62
    .line 63
    move-result v0

    .line 64
    if-eqz v0, :cond_3

    .line 65
    .line 66
    iget v0, p1, Lufm;->c:I

    .line 67
    .line 68
    const/16 v3, 0xd

    .line 69
    .line 70
    if-ne v0, v3, :cond_2

    .line 71
    .line 72
    iget-object v0, p1, Lufm;->d:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast v0, Lufi;

    .line 75
    .line 76
    goto :goto_1

    .line 77
    :cond_2
    sget-object v0, Lufi;->a:Lufi;

    .line 78
    .line 79
    :goto_1
    iget-object v3, p0, Lmao;->b:Llxp;

    .line 80
    .line 81
    invoke-virtual {v3}, Llxp;->c()Lufi;

    .line 82
    .line 83
    .line 84
    move-result-object v3

    .line 85
    invoke-virtual {v0, v3}, Laaxe;->equals(Ljava/lang/Object;)Z

    .line 86
    .line 87
    .line 88
    move-result v0

    .line 89
    if-eqz v0, :cond_3

    .line 90
    .line 91
    iget p0, p0, Lmao;->c:I

    .line 92
    .line 93
    iget p1, p1, Lufm;->g:I

    .line 94
    .line 95
    if-eq p1, p0, :cond_4

    .line 96
    .line 97
    :cond_3
    move v1, v2

    .line 98
    :cond_4
    :goto_2
    return v1
.end method
