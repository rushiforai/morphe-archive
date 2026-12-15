.class public final synthetic Lpal;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lpaq;

.field public final synthetic b:I

.field public final synthetic c:I

.field public final synthetic d:Ljava/lang/CharSequence;

.field public final synthetic e:Z

.field public final synthetic f:Z


# direct methods
.method public synthetic constructor <init>(Lpaq;IILjava/lang/CharSequence;ZZ)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpal;->a:Lpaq;

    .line 5
    .line 6
    iput p2, p0, Lpal;->b:I

    .line 7
    .line 8
    iput p3, p0, Lpal;->c:I

    .line 9
    .line 10
    iput-object p4, p0, Lpal;->d:Ljava/lang/CharSequence;

    .line 11
    .line 12
    iput-boolean p5, p0, Lpal;->e:Z

    .line 13
    .line 14
    iput-boolean p6, p0, Lpal;->f:Z

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 6

    .line 1
    iget-object v0, p0, Lpal;->a:Lpaq;

    .line 2
    .line 3
    iget-object v0, v0, Lpaq;->a:Lpac;

    .line 4
    .line 5
    iget v1, p0, Lpal;->b:I

    .line 6
    .line 7
    iget v2, p0, Lpal;->c:I

    .line 8
    .line 9
    iget-object v3, p0, Lpal;->d:Ljava/lang/CharSequence;

    .line 10
    .line 11
    iget-boolean v4, p0, Lpal;->e:Z

    .line 12
    .line 13
    iget-boolean v5, p0, Lpal;->f:Z

    .line 14
    .line 15
    invoke-interface/range {v0 .. v5}, Lpac;->r(IILjava/lang/CharSequence;ZZ)V

    .line 16
    .line 17
    .line 18
    return-void
.end method
