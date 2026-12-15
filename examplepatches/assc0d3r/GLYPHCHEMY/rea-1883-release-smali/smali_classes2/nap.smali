.class public final synthetic Lnap;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbvw;


# instance fields
.field public final synthetic a:Lnas;

.field public final synthetic b:I

.field public final synthetic c:Ljava/lang/Runnable;


# direct methods
.method public synthetic constructor <init>(Lnas;ILjava/lang/Runnable;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnap;->a:Lnas;

    .line 5
    .line 6
    iput p2, p0, Lnap;->b:I

    .line 7
    .line 8
    iput-object p3, p0, Lnap;->c:Ljava/lang/Runnable;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Lbvz;ZFF)V
    .locals 0

    .line 1
    iget-object p1, p0, Lnap;->a:Lnas;

    .line 2
    .line 3
    iget p2, p0, Lnap;->b:I

    .line 4
    .line 5
    invoke-virtual {p1, p2}, Lnas;->d(I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lnap;->c:Ljava/lang/Runnable;

    .line 9
    .line 10
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 11
    .line 12
    .line 13
    return-void
.end method
