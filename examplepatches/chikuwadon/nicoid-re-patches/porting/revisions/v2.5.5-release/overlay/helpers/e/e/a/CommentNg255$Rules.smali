.class final Le/e/a/CommentNg255$Rules;
.super Ljava/lang/Object;
.source "CommentNg255.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Le/e/a/CommentNg255;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x18
    name = "Rules"
.end annotation


# instance fields
.field all:Z

.field final cmd:Ljava/util/ArrayList;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/ArrayList<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field final id:Ljava/util/ArrayList;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/ArrayList<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field final word:Ljava/util/ArrayList;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/ArrayList<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field


# direct methods
.method constructor <init>(Ljava/lang/String;)V
    .registers 9

    .line 18
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 16
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Le/e/a/CommentNg255$Rules;->cmd:Ljava/util/ArrayList;

    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Le/e/a/CommentNg255$Rules;->word:Ljava/util/ArrayList;

    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Le/e/a/CommentNg255$Rules;->id:Ljava/util/ArrayList;

    .line 19
    invoke-static {p1}, Le/e/a/NgCommentData;->items(Ljava/lang/String;)Lorg/json/JSONArray;

    move-result-object p1

    .line 20
    const/4 v0, 0x0

    const/4 v1, 0x0

    :goto_0
    invoke-virtual {p1}, Lorg/json/JSONArray;->length()I

    move-result v2

    if-lt v1, v2, :cond_0

    .line 30
    return-void

    .line 21
    :cond_0
    invoke-virtual {p1, v1}, Lorg/json/JSONArray;->optJSONObject(I)Lorg/json/JSONObject;

    move-result-object v2

    if-nez v2, :cond_1

    goto :goto_1

    .line 22
    :cond_1
    const-string v3, "source"

    const-string v4, ""

    invoke-virtual {v2, v3, v4}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    const-string v5, "type"

    invoke-virtual {v2, v5, v4}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    .line 23
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    move-result v4

    if-eqz v4, :cond_2

    goto :goto_1

    .line 24
    :cond_2
    new-instance v4, Le/e/a/h0;

    const/4 v5, 0x3

    new-array v5, v5, [Ljava/lang/String;

    aput-object v2, v5, v0

    const/4 v2, 0x1

    aput-object v3, v5, v2

    const-string v3, "0"

    const/4 v6, 0x2

    aput-object v3, v5, v6

    invoke-direct {v4, v5}, Le/e/a/h0;-><init>([Ljava/lang/String;)V

    .line 25
    iget-object v3, v4, Le/e/a/h0;->b:Ljava/lang/String;

    if-eqz v3, :cond_5

    iget-object v3, v4, Le/e/a/h0;->b:Ljava/lang/String;

    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    move-result v3

    if-nez v3, :cond_5

    .line 26
    iget v3, v4, Le/e/a/h0;->a:I

    if-ne v3, v2, :cond_3

    iget-object v2, v4, Le/e/a/h0;->b:Ljava/lang/String;

    invoke-virtual {v2}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    move-result v2

    if-nez v2, :cond_5

    iget-object v2, p0, Le/e/a/CommentNg255$Rules;->cmd:Ljava/util/ArrayList;

    iget-object v3, v4, Le/e/a/h0;->b:Ljava/lang/String;

    invoke-virtual {v2, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    iget-boolean v2, p0, Le/e/a/CommentNg255$Rules;->all:Z

    const-string v3, "all"

    iget-object v4, v4, Le/e/a/h0;->b:Ljava/lang/String;

    invoke-virtual {v3, v4}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    move-result v3

    or-int/2addr v2, v3

    iput-boolean v2, p0, Le/e/a/CommentNg255$Rules;->all:Z

    goto :goto_1

    .line 27
    :cond_3
    iget v2, v4, Le/e/a/h0;->a:I

    if-nez v2, :cond_4

    iget-object v2, p0, Le/e/a/CommentNg255$Rules;->word:Ljava/util/ArrayList;

    iget-object v3, v4, Le/e/a/h0;->b:Ljava/lang/String;

    invoke-virtual {v2, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    goto :goto_1

    .line 28
    :cond_4
    iget v2, v4, Le/e/a/h0;->a:I

    if-ne v2, v6, :cond_5

    iget-object v2, p0, Le/e/a/CommentNg255$Rules;->id:Ljava/util/ArrayList;

    iget-object v3, v4, Le/e/a/h0;->b:Ljava/lang/String;

    invoke-virtual {v2, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 20
    :cond_5
    :goto_1
    add-int/lit8 v1, v1, 0x1

    goto :goto_0
.end method

.method static matches(Ljava/lang/String;Ljava/util/ArrayList;)Z
    .registers 5
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/lang/String;",
            "Ljava/util/ArrayList<",
            "Ljava/lang/String;",
            ">;)Z"
        }
    .end annotation

    .line 32
    const/4 v0, 0x0

    if-nez p0, :cond_0

    return v0

    .line 33
    :cond_0
    const/4 v1, 0x0

    :goto_0
    invoke-virtual {p1}, Ljava/util/ArrayList;->size()I

    move-result v2

    if-lt v1, v2, :cond_1

    .line 34
    return v0

    .line 33
    :cond_1
    invoke-virtual {p1, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/lang/String;

    invoke-virtual {p0, v2}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    move-result v2

    if-ltz v2, :cond_2

    const/4 p0, 0x1

    return p0

    :cond_2
    add-int/lit8 v1, v1, 0x1

    goto :goto_0
.end method


# virtual methods
.method blocked(Le/e/a/q;)Z
    .registers 4

    .line 36
    iget-boolean v0, p0, Le/e/a/CommentNg255$Rules;->all:Z

    if-eqz v0, :cond_0

    iget-boolean v0, p1, Le/e/a/q;->q:Z

    if-eqz v0, :cond_1

    :cond_0
    iget-object v0, p1, Le/e/a/q;->b:Ljava/lang/String;

    iget-object v1, p0, Le/e/a/CommentNg255$Rules;->cmd:Ljava/util/ArrayList;

    invoke-static {v0, v1}, Le/e/a/CommentNg255$Rules;->matches(Ljava/lang/String;Ljava/util/ArrayList;)Z

    move-result v0

    if-nez v0, :cond_1

    iget-object v0, p1, Le/e/a/q;->a:Ljava/lang/String;

    iget-object v1, p0, Le/e/a/CommentNg255$Rules;->word:Ljava/util/ArrayList;

    invoke-static {v0, v1}, Le/e/a/CommentNg255$Rules;->matches(Ljava/lang/String;Ljava/util/ArrayList;)Z

    move-result v0

    if-nez v0, :cond_1

    iget-object p1, p1, Le/e/a/q;->c:Ljava/lang/String;

    iget-object v0, p0, Le/e/a/CommentNg255$Rules;->id:Ljava/util/ArrayList;

    invoke-static {p1, v0}, Le/e/a/CommentNg255$Rules;->matches(Ljava/lang/String;Ljava/util/ArrayList;)Z

    move-result p1

    if-nez p1, :cond_1

    const/4 p1, 0x0

    return p1

    :cond_1
    const/4 p1, 0x1

    return p1
.end method

.method visible(Ljava/util/ArrayList;)Ljava/util/ArrayList;
    .registers 7

    .line 38
    if-eqz p1, :cond_5

    iget-object v0, p0, Le/e/a/CommentNg255$Rules;->cmd:Ljava/util/ArrayList;

    invoke-virtual {v0}, Ljava/util/ArrayList;->isEmpty()Z

    move-result v0

    if-eqz v0, :cond_0

    iget-object v0, p0, Le/e/a/CommentNg255$Rules;->word:Ljava/util/ArrayList;

    invoke-virtual {v0}, Ljava/util/ArrayList;->isEmpty()Z

    move-result v0

    if-eqz v0, :cond_0

    iget-object v0, p0, Le/e/a/CommentNg255$Rules;->id:Ljava/util/ArrayList;

    invoke-virtual {v0}, Ljava/util/ArrayList;->isEmpty()Z

    move-result v0

    if-nez v0, :cond_5

    .line 39
    :cond_0
    nop

    .line 40
    const/4 v0, 0x0

    const/4 v1, 0x0

    const/4 v2, 0x0

    :goto_0
    invoke-virtual {p1}, Ljava/util/ArrayList;->size()I

    move-result v3

    if-lt v2, v3, :cond_2

    .line 46
    if-eqz v1, :cond_1

    move-object p1, v1

    :cond_1
    return-object p1

    .line 41
    :cond_2
    invoke-virtual {p1, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    move-result-object v3

    .line 42
    instance-of v4, v3, Le/e/a/q;

    if-eqz v4, :cond_3

    move-object v4, v3

    check-cast v4, Le/e/a/q;

    invoke-virtual {p0, v4}, Le/e/a/CommentNg255$Rules;->blocked(Le/e/a/q;)Z

    move-result v4

    if-eqz v4, :cond_3

    .line 43
    if-nez v1, :cond_4

    new-instance v1, Ljava/util/ArrayList;

    invoke-virtual {p1}, Ljava/util/ArrayList;->size()I

    move-result v3

    add-int/lit8 v3, v3, -0x1

    invoke-direct {v1, v3}, Ljava/util/ArrayList;-><init>(I)V

    invoke-virtual {p1, v0, v2}, Ljava/util/ArrayList;->subList(II)Ljava/util/List;

    move-result-object v3

    invoke-virtual {v1, v3}, Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z

    .line 44
    goto :goto_1

    :cond_3
    if-eqz v1, :cond_4

    invoke-virtual {v1, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 40
    :cond_4
    :goto_1
    add-int/lit8 v2, v2, 0x1

    goto :goto_0

    .line 38
    :cond_5
    return-object p1
.end method
