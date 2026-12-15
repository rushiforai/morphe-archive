.class public final synthetic Lwml;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;II)V
    .locals 0

    .line 1
    iput p3, p0, Lwml;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lwml;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput p2, p0, Lwml;->a:I

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 1

    .line 1
    iget v0, p0, Lwml;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Lfza;

    .line 6
    .line 7
    iget v0, p0, Lwml;->a:I

    .line 8
    .line 9
    iget-object p0, p0, Lwml;->b:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Ljava/lang/String;

    .line 12
    .line 13
    invoke-interface {p1, p0, v0}, Lfza;->h(Ljava/lang/String;I)Lycb;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    check-cast p1, Ljava/lang/Throwable;

    .line 19
    .line 20
    iget p1, p0, Lwml;->a:I

    .line 21
    .line 22
    iget-object p0, p0, Lwml;->b:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast p0, Lwmp;

    .line 25
    .line 26
    invoke-virtual {p0, p1}, Lwmp;->b(I)Lycb;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    :goto_0
    return-object p0
.end method
