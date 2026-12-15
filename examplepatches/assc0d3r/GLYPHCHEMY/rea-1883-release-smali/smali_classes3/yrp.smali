.class public final synthetic Lyrp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyuk;


# instance fields
.field public final synthetic a:Lyrs;

.field public final synthetic b:Lyrl;


# direct methods
.method public synthetic constructor <init>(Lyrs;Lyrl;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lyrp;->a:Lyrs;

    .line 5
    .line 6
    iput-object p2, p0, Lyrp;->b:Lyrl;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 2

    .line 1
    new-instance v0, Lysh;

    .line 2
    .line 3
    iget-object v1, p0, Lyrp;->b:Lyrl;

    .line 4
    .line 5
    iget-object p0, p0, Lyrp;->a:Lyrs;

    .line 6
    .line 7
    invoke-direct {v0, v1, p0}, Lysh;-><init>(Lyrl;Lyrm;)V

    .line 8
    .line 9
    .line 10
    iget-object p0, v1, Lyrl;->c:Lyrn;

    .line 11
    .line 12
    invoke-interface {p0, v0}, Lyrn;->a(Lyrm;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method
