.class public final synthetic Lqxl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/Comparator;


# instance fields
.field public final synthetic a:Lqxo;

.field public final synthetic b:Ljava/util/Map;


# direct methods
.method public synthetic constructor <init>(Lqxo;Ljava/util/Map;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqxl;->a:Lqxo;

    .line 5
    .line 6
    iput-object p2, p0, Lqxl;->b:Ljava/util/Map;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final compare(Ljava/lang/Object;Ljava/lang/Object;)I
    .locals 10

    .line 1
    iget-object v0, p0, Lqxl;->a:Lqxo;

    .line 2
    .line 3
    check-cast p1, Landroid/view/View;

    .line 4
    .line 5
    check-cast p2, Landroid/view/View;

    .line 6
    .line 7
    iget-object p0, p0, Lqxl;->b:Ljava/util/Map;

    .line 8
    .line 9
    invoke-virtual {v0, p1, p0}, Lqxo;->Z(Landroid/view/View;Ljava/util/Map;)[J

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-virtual {v0, p2, p0}, Lqxo;->Z(Landroid/view/View;Ljava/util/Map;)[J

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    array-length v2, v1

    .line 18
    array-length v3, p0

    .line 19
    invoke-static {v2, v3}, Ljava/lang/Math;->min(II)I

    .line 20
    .line 21
    .line 22
    move-result v4

    .line 23
    const/4 v5, 0x0

    .line 24
    :goto_0
    if-ge v5, v4, :cond_0

    .line 25
    .line 26
    aget-wide v6, v1, v5

    .line 27
    .line 28
    aget-wide v8, p0, v5

    .line 29
    .line 30
    invoke-static {v6, v7, v8, v9}, Ljava/lang/Long;->compare(JJ)I

    .line 31
    .line 32
    .line 33
    move-result v6

    .line 34
    if-nez v6, :cond_1

    .line 35
    .line 36
    add-int/lit8 v5, v5, 0x1

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    invoke-static {v2, v3}, Ljava/lang/Integer;->compare(II)I

    .line 40
    .line 41
    .line 42
    move-result v6

    .line 43
    if-nez v6, :cond_1

    .line 44
    .line 45
    iget-object p0, v0, Lqxo;->g:Lqxn;

    .line 46
    .line 47
    invoke-virtual {p0, p1}, Lqxn;->indexOfChild(Landroid/view/View;)I

    .line 48
    .line 49
    .line 50
    move-result p1

    .line 51
    invoke-virtual {p0, p2}, Lqxn;->indexOfChild(Landroid/view/View;)I

    .line 52
    .line 53
    .line 54
    move-result p0

    .line 55
    invoke-static {p1, p0}, Ljava/lang/Integer;->compare(II)I

    .line 56
    .line 57
    .line 58
    move-result v6

    .line 59
    :cond_1
    return v6
.end method
