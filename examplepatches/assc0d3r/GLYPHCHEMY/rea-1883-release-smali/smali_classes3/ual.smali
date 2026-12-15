.class public final synthetic Lual;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field public final synthetic a:Ltxq;

.field public final synthetic b:Ltxn;

.field public final synthetic c:Ltya;

.field public final synthetic d:J

.field public final synthetic e:Lubv;


# direct methods
.method public synthetic constructor <init>(Lubv;Ltxq;Ltxn;Ltya;J)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lual;->e:Lubv;

    .line 5
    .line 6
    iput-object p2, p0, Lual;->a:Ltxq;

    .line 7
    .line 8
    iput-object p3, p0, Lual;->b:Ltxn;

    .line 9
    .line 10
    iput-object p4, p0, Lual;->c:Ltya;

    .line 11
    .line 12
    iput-wide p5, p0, Lual;->d:J

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 6

    .line 1
    check-cast p1, Ljava/lang/Boolean;

    .line 2
    .line 3
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 4
    .line 5
    .line 6
    move-result p1

    .line 7
    if-nez p1, :cond_0

    .line 8
    .line 9
    iget-wide v4, p0, Lual;->d:J

    .line 10
    .line 11
    iget-object v3, p0, Lual;->c:Ltya;

    .line 12
    .line 13
    iget-object v2, p0, Lual;->b:Ltxn;

    .line 14
    .line 15
    iget-object v1, p0, Lual;->a:Ltxq;

    .line 16
    .line 17
    iget-object v0, p0, Lual;->e:Lubv;

    .line 18
    .line 19
    invoke-virtual/range {v0 .. v5}, Lubv;->A(Ltxq;Ltxn;Ltya;J)Lycb;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    sget-object p0, Lybx;->a:Lycb;

    .line 25
    .line 26
    :goto_0
    return-object p0
.end method
