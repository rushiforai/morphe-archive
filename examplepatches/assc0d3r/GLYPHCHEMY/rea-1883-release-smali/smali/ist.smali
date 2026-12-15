.class public final synthetic List;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lisu;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Enum;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Enum;I)V
    .locals 0

    .line 1
    iput p2, p0, List;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, List;->a:Ljava/lang/Enum;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Litb;)V
    .locals 3

    .line 1
    iget v0, p0, List;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Lisv;->a:Lxhg;

    .line 6
    .line 7
    invoke-static {}, Lkii;->i()Laawz;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {v0}, Laawz;->O()V

    .line 12
    .line 13
    .line 14
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 15
    .line 16
    check-cast v1, Lkyo;

    .line 17
    .line 18
    sget-object v2, Lkyo;->a:Lkyo;

    .line 19
    .line 20
    iget-object p0, p0, List;->a:Ljava/lang/Enum;

    .line 21
    .line 22
    check-cast p0, Lkyl;

    .line 23
    .line 24
    invoke-virtual {p0}, Lkyl;->a()I

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    iput-object p0, v1, Lkyo;->d:Ljava/lang/Object;

    .line 33
    .line 34
    const/16 p0, 0x9

    .line 35
    .line 36
    iput p0, v1, Lkyo;->c:I

    .line 37
    .line 38
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    check-cast p0, Lkyo;

    .line 43
    .line 44
    invoke-virtual {p1, p0}, Litb;->e(Lkyo;)V

    .line 45
    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_0
    sget-object v0, Lisv;->a:Lxhg;

    .line 49
    .line 50
    invoke-static {}, Lkii;->i()Laawz;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    invoke-virtual {v0}, Laawz;->O()V

    .line 55
    .line 56
    .line 57
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 58
    .line 59
    check-cast v1, Lkyo;

    .line 60
    .line 61
    sget-object v2, Lkyo;->a:Lkyo;

    .line 62
    .line 63
    iget-object p0, p0, List;->a:Ljava/lang/Enum;

    .line 64
    .line 65
    check-cast p0, Lkyk;

    .line 66
    .line 67
    invoke-virtual {p0}, Lkyk;->a()I

    .line 68
    .line 69
    .line 70
    move-result p0

    .line 71
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    iput-object p0, v1, Lkyo;->d:Ljava/lang/Object;

    .line 76
    .line 77
    const/4 p0, 0x2

    .line 78
    iput p0, v1, Lkyo;->c:I

    .line 79
    .line 80
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    check-cast p0, Lkyo;

    .line 85
    .line 86
    invoke-virtual {p1, p0}, Litb;->e(Lkyo;)V

    .line 87
    .line 88
    .line 89
    :goto_0
    return-void
.end method
