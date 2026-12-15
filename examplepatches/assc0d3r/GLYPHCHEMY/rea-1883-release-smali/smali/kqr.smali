.class final Lkqr;
.super Lqco;
.source "PG"


# instance fields
.field final synthetic a:Lkqt;


# direct methods
.method public constructor <init>(Lkqt;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkqr;->a:Lkqt;

    .line 5
    .line 6
    invoke-direct {p0}, Lqco;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Lkqr;->a:Lkqt;

    .line 2
    .line 3
    iget-boolean p1, p0, Lkqt;->e:Z

    .line 4
    .line 5
    if-nez p1, :cond_0

    .line 6
    .line 7
    const/4 p1, 0x0

    .line 8
    iput-object p1, p0, Lkqt;->g:Lkth;

    .line 9
    .line 10
    iput-object p1, p0, Lkqt;->h:Lktt;

    .line 11
    .line 12
    iput-object p1, p0, Lkqt;->i:[B

    .line 13
    .line 14
    iput-object p1, p0, Lkqt;->j:[B

    .line 15
    .line 16
    :cond_0
    return-void
.end method
