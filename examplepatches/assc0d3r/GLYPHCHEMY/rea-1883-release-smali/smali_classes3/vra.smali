.class public final Lvra;
.super Landroid/os/CountDownTimer;
.source "PG"


# instance fields
.field final synthetic a:Label;

.field final synthetic b:Lvrb;


# direct methods
.method public constructor <init>(Lvrb;JLabel;)V
    .locals 2

    .line 1
    iput-object p4, p0, Lvra;->a:Label;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lvra;->b:Lvrb;

    .line 7
    .line 8
    const-wide/16 v0, 0x64

    .line 9
    .line 10
    invoke-direct {p0, p2, p3, v0, v1}, Landroid/os/CountDownTimer;-><init>(JJ)V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final onFinish()V
    .locals 2

    .line 1
    iget-object v0, p0, Lvra;->b:Lvrb;

    .line 2
    .line 3
    iget-object v1, v0, Lvrb;->e:Lyld;

    .line 4
    .line 5
    iget-object p0, p0, Lvra;->a:Label;

    .line 6
    .line 7
    invoke-virtual {v0, p0}, Lvrb;->b(Label;)Lvqv;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-virtual {v1, p0}, Lyld;->c(Lvqv;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final onTick(J)V
    .locals 0

    .line 1
    return-void
.end method
