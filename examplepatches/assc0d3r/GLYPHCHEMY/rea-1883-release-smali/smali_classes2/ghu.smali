.class public final synthetic Lghu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loyt;


# instance fields
.field public final synthetic a:Lghv;

.field public final synthetic b:Lnrb;


# direct methods
.method public synthetic constructor <init>(Lghv;Lnrb;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lghu;->a:Lghv;

    .line 5
    .line 6
    iput-object p2, p0, Lghu;->b:Lnrb;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(I)V
    .locals 1

    .line 1
    iget-object p1, p0, Lghu;->a:Lghv;

    .line 2
    .line 3
    iget-object v0, p1, Lghv;->l:Lnrb;

    .line 4
    .line 5
    iget-object p0, p0, Lghu;->b:Lnrb;

    .line 6
    .line 7
    if-ne v0, p0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lnrb;->b()V

    .line 10
    .line 11
    .line 12
    const/4 p0, 0x0

    .line 13
    iput-object p0, p1, Lghv;->l:Lnrb;

    .line 14
    .line 15
    :cond_0
    return-void
.end method
