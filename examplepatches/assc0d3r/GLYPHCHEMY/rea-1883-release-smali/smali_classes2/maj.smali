.class public final synthetic Lmaj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmav;


# instance fields
.field public final synthetic a:Lmaw;

.field public final synthetic b:Ljava/lang/String;


# direct methods
.method public synthetic constructor <init>(Lmaw;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmaj;->a:Lmaw;

    .line 5
    .line 6
    iput-object p2, p0, Lmaj;->b:Ljava/lang/String;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lufn;)Lwrl;
    .locals 4

    .line 1
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lhdr;

    .line 6
    .line 7
    iget-object v2, p0, Lmaj;->b:Ljava/lang/String;

    .line 8
    .line 9
    const/16 v3, 0xc

    .line 10
    .line 11
    invoke-direct {v1, v2, v3}, Lhdr;-><init>(Ljava/lang/Object;I)V

    .line 12
    .line 13
    .line 14
    invoke-static {v0, v1}, Lmaw;->p(Laawz;Lwrm;)Lufm;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    if-nez v1, :cond_0

    .line 19
    .line 20
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 21
    .line 22
    new-instance v0, Lwrl;

    .line 23
    .line 24
    invoke-direct {v0, p1, p0}, Lwrl;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    goto :goto_2

    .line 28
    :cond_0
    iget-object p0, p0, Lmaj;->a:Lmaw;

    .line 29
    .line 30
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    check-cast p1, Lufn;

    .line 35
    .line 36
    iget-object v0, p0, Lmaw;->f:Lmax;

    .line 37
    .line 38
    invoke-virtual {v0, v1}, Lmax;->b(Lufm;)V

    .line 39
    .line 40
    .line 41
    iget v0, v1, Lufm;->c:I

    .line 42
    .line 43
    const/16 v2, 0xd

    .line 44
    .line 45
    if-ne v0, v2, :cond_2

    .line 46
    .line 47
    if-ne v0, v2, :cond_1

    .line 48
    .line 49
    iget-object v0, v1, Lufm;->d:Ljava/lang/Object;

    .line 50
    .line 51
    check-cast v0, Lufi;

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_1
    sget-object v0, Lufi;->a:Lufi;

    .line 55
    .line 56
    :goto_0
    invoke-virtual {p0, v0}, Lmaw;->k(Lufi;)Z

    .line 57
    .line 58
    .line 59
    move-result p0

    .line 60
    goto :goto_1

    .line 61
    :cond_2
    const/4 p0, 0x1

    .line 62
    :goto_1
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    new-instance v0, Lwrl;

    .line 67
    .line 68
    invoke-direct {v0, p1, p0}, Lwrl;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 69
    .line 70
    .line 71
    :goto_2
    return-object v0
.end method
