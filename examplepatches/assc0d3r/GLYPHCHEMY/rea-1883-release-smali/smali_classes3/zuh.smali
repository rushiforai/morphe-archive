.class final synthetic Lzuh;
.super Lacyr;
.source "PG"


# direct methods
.method public constructor <init>(Ljava/lang/Object;)V
    .locals 6

    .line 1
    const-class v2, Lzui;

    .line 2
    .line 3
    const-string v4, "getUnaryOperatorExpression()Lcom/google/intelligence/trieste/query/parser/Parser;"

    .line 4
    .line 5
    const/4 v5, 0x0

    .line 6
    const-string v3, "unaryOperatorExpression"

    .line 7
    .line 8
    move-object v0, p0

    .line 9
    move-object v1, p1

    .line 10
    invoke-direct/range {v0 .. v5}, Lacyr;-><init>(Ljava/lang/Object;Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;I)V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final b()Ljava/lang/Object;
    .locals 1

    .line 1
    iget-object p0, p0, Lzuh;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lzui;

    .line 4
    .line 5
    sget-object v0, Lzui;->a:Lzui;

    .line 6
    .line 7
    invoke-virtual {p0}, Lzui;->l()Lzsh;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method
