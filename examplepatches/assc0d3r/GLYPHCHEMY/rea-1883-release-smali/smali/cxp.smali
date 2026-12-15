.class public final synthetic Lcxp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lclc;


# instance fields
.field public final synthetic a:Landroid/content/Context;


# direct methods
.method public synthetic constructor <init>(Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lcxp;->a:Landroid/content/Context;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lqkp;)Lcld;
    .locals 1

    .line 1
    iget-object p0, p0, Lcxp;->a:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {p0}, Lcii;->C(Landroid/content/Context;)Lclb;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    iget-object v0, p1, Lqkp;->a:Ljava/lang/String;

    .line 8
    .line 9
    iput-object v0, p0, Lclb;->a:Ljava/lang/String;

    .line 10
    .line 11
    iget-object p1, p1, Lqkp;->e:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p1, Lcla;

    .line 14
    .line 15
    iput-object p1, p0, Lclb;->b:Lcla;

    .line 16
    .line 17
    const/4 p1, 0x1

    .line 18
    iput-boolean p1, p0, Lclb;->c:Z

    .line 19
    .line 20
    iput-boolean p1, p0, Lclb;->d:Z

    .line 21
    .line 22
    new-instance p1, Lcln;

    .line 23
    .line 24
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 25
    .line 26
    .line 27
    invoke-virtual {p0}, Lclb;->a()Lqkp;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-virtual {p1, p0}, Lcln;->a(Lqkp;)Lcld;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    return-object p0
.end method
