.class public final synthetic Lukr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lukv;


# instance fields
.field public final synthetic a:Lukx;


# direct methods
.method public synthetic constructor <init>(Lukx;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lukr;->a:Lukx;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(I)Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lukr;->a:Lukx;

    .line 2
    .line 3
    invoke-virtual {p0}, Lukx;->b()Lwyx;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-virtual {p0, p1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Luku;

    .line 12
    .line 13
    iget-object p0, p0, Luku;->a:Ljava/lang/String;

    .line 14
    .line 15
    return-object p0
.end method
