.class public final Lrte;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrtc;


# instance fields
.field private final synthetic $cid:I

.field private final a:Ljava/lang/Object;

.field private final b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Landroid/content/Context;Ljava/lang/String;I)V
    .locals 0

    .line 1
    iput p3, p0, Lrte;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lrte;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lrte;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Lrxb;Lrtc;I)V
    .locals 0

    .line 11
    iput p3, p0, Lrte;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lrte;->b:Ljava/lang/Object;

    iput-object p2, p0, Lrte;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Lrwu;Ljava/util/Set;)Lrwu;
    .locals 1

    .line 1
    iget v0, p0, Lrte;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lrte;->b:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-interface {p2, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    iget-object p0, p0, Lrte;->a:Ljava/lang/Object;

    .line 14
    .line 15
    invoke-interface {p0, p1, p2}, Lrtc;->a(Lrwu;Ljava/util/Set;)Lrwu;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    iget-object p2, p0, Lrte;->a:Ljava/lang/Object;

    .line 25
    .line 26
    iget-object p0, p0, Lrte;->b:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast p0, Ljava/lang/String;

    .line 29
    .line 30
    check-cast p2, Landroid/content/Context;

    .line 31
    .line 32
    invoke-static {p2, p1, p0}, Lrvl;->n(Landroid/content/Context;Laawz;Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    move-object p1, p0

    .line 40
    check-cast p1, Lrwu;

    .line 41
    .line 42
    :cond_1
    :goto_0
    return-object p1
.end method
