.class public abstract Lqdm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqdn;


# instance fields
.field protected a:Ljava/lang/Object;

.field public b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/lang/Object;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqdm;->a:Ljava/lang/Object;

    .line 5
    .line 6
    iput-object p1, p0, Lqdm;->b:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method protected abstract a(Landroid/content/Context;Ljava/lang/String;Lwsg;)Ljava/lang/Object;
.end method

.method public b(Landroid/content/Context;Landroid/util/AttributeSet;ILjava/lang/String;Lwsg;)V
    .locals 1

    .line 1
    const-string v0, "attrs"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    if-nez p4, :cond_0

    .line 7
    .line 8
    invoke-interface {p2, p3}, Landroid/util/AttributeSet;->getAttributeValue(I)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object p4

    .line 12
    :cond_0
    invoke-static {p4}, Lacyo;->c(Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0, p1, p4, p5}, Lqdm;->c(Landroid/content/Context;Ljava/lang/String;Lwsg;)V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public final c(Landroid/content/Context;Ljava/lang/String;Lwsg;)V
    .locals 1

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string v0, "attrValue"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-virtual {p0, p1, p2, p3}, Lqdm;->a(Landroid/content/Context;Ljava/lang/String;Lwsg;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    if-nez p1, :cond_1

    .line 13
    .line 14
    iget-object p1, p0, Lqdm;->b:Ljava/lang/Object;

    .line 15
    .line 16
    :cond_1
    iput-object p1, p0, Lqdm;->a:Ljava/lang/Object;

    .line 17
    .line 18
    return-void
.end method

.method public final d()V
    .locals 1

    .line 1
    iget-object v0, p0, Lqdm;->b:Ljava/lang/Object;

    .line 2
    .line 3
    iput-object v0, p0, Lqdm;->a:Ljava/lang/Object;

    .line 4
    .line 5
    return-void
.end method

.method public final e(Landroid/content/Context;Ljava/lang/String;Lwsg;)V
    .locals 1

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string v0, "defValue"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-virtual {p0, p1, p2, p3}, Lqdm;->a(Landroid/content/Context;Ljava/lang/String;Lwsg;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    if-eqz p1, :cond_1

    .line 13
    .line 14
    iput-object p1, p0, Lqdm;->b:Ljava/lang/Object;

    .line 15
    .line 16
    :cond_1
    return-void
.end method
