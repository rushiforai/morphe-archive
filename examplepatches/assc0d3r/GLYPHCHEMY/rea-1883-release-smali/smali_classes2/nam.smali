.class public final synthetic Lnam;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbvw;


# instance fields
.field public final synthetic a:Lnao;

.field public final synthetic b:I


# direct methods
.method public synthetic constructor <init>(Lnao;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnam;->a:Lnao;

    .line 5
    .line 6
    iput p2, p0, Lnam;->b:I

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lbvz;ZFF)V
    .locals 0

    .line 1
    iget-object p1, p0, Lnam;->a:Lnao;

    .line 2
    .line 3
    const/4 p2, 0x0

    .line 4
    iput-object p2, p1, Lnao;->h:Lbwe;

    .line 5
    .line 6
    iget p0, p0, Lnam;->b:I

    .line 7
    .line 8
    invoke-virtual {p1, p0}, Lnao;->f(I)V

    .line 9
    .line 10
    .line 11
    return-void
.end method
