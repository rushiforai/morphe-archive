.class public final synthetic Laasq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field public final synthetic a:Laasx;

.field public final synthetic b:Livv;


# direct methods
.method public synthetic constructor <init>(Laasx;Livv;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Laasq;->a:Laasx;

    .line 5
    .line 6
    iput-object p2, p0, Laasq;->b:Livv;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 2

    .line 1
    check-cast p1, Lepi;

    .line 2
    .line 3
    new-instance v0, Laasr;

    .line 4
    .line 5
    iget-object v1, p0, Laasq;->a:Laasx;

    .line 6
    .line 7
    iget-object p0, p0, Laasq;->b:Livv;

    .line 8
    .line 9
    invoke-direct {v0, v1, p0}, Laasr;-><init>(Laasx;Livv;)V

    .line 10
    .line 11
    .line 12
    iget-object p0, v1, Laasx;->b:Lepa;

    .line 13
    .line 14
    invoke-interface {p0, p1, v0}, Lepa;->e(Lepi;Lepj;)Lycb;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0
.end method
