.class public final synthetic Llrl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Llrb;


# instance fields
.field public final synthetic a:Llrm;

.field public final synthetic b:Ljava/util/Map;


# direct methods
.method public synthetic constructor <init>(Llrm;Ljava/util/Map;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Llrl;->a:Llrm;

    .line 5
    .line 6
    iput-object p2, p0, Llrl;->b:Ljava/util/Map;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Llna;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget-object v0, p0, Llrl;->a:Llrm;

    .line 2
    .line 3
    iget-object p0, p0, Llrl;->b:Ljava/util/Map;

    .line 4
    .line 5
    invoke-virtual {v0, p1, p0}, Llrm;->b(Llna;Ljava/util/Map;)Lkpp;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method
