.class public final synthetic Luai;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:I

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lizz;Ljava/lang/String;III)V
    .locals 0

    .line 1
    iput p5, p0, Luai;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Luai;->d:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Luai;->c:Ljava/lang/Object;

    .line 9
    .line 10
    iput p3, p0, Luai;->a:I

    .line 11
    .line 12
    iput p4, p0, Luai;->b:I

    .line 13
    .line 14
    return-void
.end method

.method public synthetic constructor <init>(Lubv;Ltxq;III)V
    .locals 0

    .line 15
    iput p5, p0, Luai;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Luai;->c:Ljava/lang/Object;

    iput-object p2, p0, Luai;->d:Ljava/lang/Object;

    iput p3, p0, Luai;->a:I

    iput p4, p0, Luai;->b:I

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 7

    .line 1
    iget v0, p0, Luai;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Lizz;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const/16 v5, 0xa4

    .line 12
    .line 13
    const-string v6, "ContextualContentSuggestionFetcher.java"

    .line 14
    .line 15
    const-string v2, "Failed to search emoji kitchen images from search engine."

    .line 16
    .line 17
    const-string v3, "com/google/android/apps/inputmethod/libs/search/contentsuggestion/ContextualContentSuggestionFetcher"

    .line 18
    .line 19
    const-string v4, "fetchResultsFromEmojiKitchenSearchEngine"

    .line 20
    .line 21
    move-object v1, p1

    .line 22
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 23
    .line 24
    .line 25
    iget p1, p0, Luai;->b:I

    .line 26
    .line 27
    iget v0, p0, Luai;->a:I

    .line 28
    .line 29
    iget-object v1, p0, Luai;->c:Ljava/lang/Object;

    .line 30
    .line 31
    iget-object p0, p0, Luai;->d:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast p0, Lizz;

    .line 34
    .line 35
    check-cast v1, Ljava/lang/String;

    .line 36
    .line 37
    invoke-virtual {p0, v1, v0, p1}, Lizz;->b(Ljava/lang/String;II)Lorm;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    goto :goto_0

    .line 42
    :cond_0
    move-object v1, p1

    .line 43
    move-object p1, v1

    .line 44
    check-cast p1, Ljava/lang/Boolean;

    .line 45
    .line 46
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 47
    .line 48
    .line 49
    move-result p1

    .line 50
    iget-object v0, p0, Luai;->d:Ljava/lang/Object;

    .line 51
    .line 52
    if-nez p1, :cond_1

    .line 53
    .line 54
    check-cast v0, Ltxq;

    .line 55
    .line 56
    iget-object p0, v0, Ltxq;->d:Ljava/lang/String;

    .line 57
    .line 58
    const-string p1, "%s: Subscribing to file failed for group: %s"

    .line 59
    .line 60
    const-string v0, "FileGroupManager"

    .line 61
    .line 62
    invoke-static {p1, v0, p0}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 66
    .line 67
    new-instance p1, Lybx;

    .line 68
    .line 69
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    move-object p0, p1

    .line 73
    goto :goto_0

    .line 74
    :cond_1
    iget p1, p0, Luai;->b:I

    .line 75
    .line 76
    iget v1, p0, Luai;->a:I

    .line 77
    .line 78
    iget-object p0, p0, Luai;->c:Ljava/lang/Object;

    .line 79
    .line 80
    check-cast p0, Lubv;

    .line 81
    .line 82
    check-cast v0, Ltxq;

    .line 83
    .line 84
    add-int/lit8 v1, v1, 0x1

    .line 85
    .line 86
    invoke-virtual {p0, v0, v1, p1}, Lubv;->x(Ltxq;II)Lycb;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    :goto_0
    return-object p0
.end method
