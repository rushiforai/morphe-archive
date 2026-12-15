.class public final synthetic Lnuf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field public final synthetic a:Lnul;

.field public final synthetic b:I

.field public final synthetic c:Lwrk;

.field public final synthetic d:Lxaf;

.field public final synthetic e:Lxaf;

.field public final synthetic f:Lxaf;

.field public final synthetic g:Lwrk;


# direct methods
.method public synthetic constructor <init>(Lnul;ILwrk;Lxaf;Lxaf;Lxaf;Lwrk;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnuf;->a:Lnul;

    .line 5
    .line 6
    iput p2, p0, Lnuf;->b:I

    .line 7
    .line 8
    iput-object p3, p0, Lnuf;->c:Lwrk;

    .line 9
    .line 10
    iput-object p4, p0, Lnuf;->d:Lxaf;

    .line 11
    .line 12
    iput-object p5, p0, Lnuf;->e:Lxaf;

    .line 13
    .line 14
    iput-object p6, p0, Lnuf;->f:Lxaf;

    .line 15
    .line 16
    iput-object p7, p0, Lnuf;->g:Lwrk;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 9

    .line 1
    check-cast p1, Lwrk;

    .line 2
    .line 3
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    sget-object p0, Lnul;->a:Lxhg;

    .line 10
    .line 11
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Lxhd;

    .line 16
    .line 17
    const/16 p1, 0x1ca

    .line 18
    .line 19
    const-string v0, "EmojiKitchenDataMddDownloader.java"

    .line 20
    .line 21
    const-string v1, "com/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDataMddDownloader"

    .line 22
    .line 23
    const-string v2, "initDataInternal"

    .line 24
    .line 25
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lxhd;

    .line 30
    .line 31
    const-string p1, "No ek database available."

    .line 32
    .line 33
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    iget-object v0, p0, Lnuf;->g:Lwrk;

    .line 40
    .line 41
    iget-object v7, p0, Lnuf;->f:Lxaf;

    .line 42
    .line 43
    iget-object v6, p0, Lnuf;->e:Lxaf;

    .line 44
    .line 45
    iget-object v5, p0, Lnuf;->d:Lxaf;

    .line 46
    .line 47
    iget-object v1, p0, Lnuf;->c:Lwrk;

    .line 48
    .line 49
    iget v2, p0, Lnuf;->b:I

    .line 50
    .line 51
    iget-object p0, p0, Lnuf;->a:Lnul;

    .line 52
    .line 53
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    move-object v3, p1

    .line 58
    check-cast v3, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;

    .line 59
    .line 60
    invoke-virtual {v1}, Lwrk;->b()Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    new-instance v1, Lnue;

    .line 69
    .line 70
    move-object v8, v0

    .line 71
    check-cast v8, Lntk;

    .line 72
    .line 73
    move-object v4, p1

    .line 74
    check-cast v4, Lwze;

    .line 75
    .line 76
    invoke-direct/range {v1 .. v8}, Lnue;-><init>(ILcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;Lwze;Lxaf;Lxaf;Lxaf;Lntk;)V

    .line 77
    .line 78
    .line 79
    iget-object p0, p0, Lnul;->m:Lnun;

    .line 80
    .line 81
    invoke-virtual {p0, v1}, Lnun;->d(Lnue;)V

    .line 82
    .line 83
    .line 84
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 85
    .line 86
    :goto_0
    return-object p0
.end method
