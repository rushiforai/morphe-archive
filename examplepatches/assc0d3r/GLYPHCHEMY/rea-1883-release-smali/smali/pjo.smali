.class final Lpjo;
.super Lpju;
.source "PG"


# instance fields
.field final synthetic a:Lpjq;


# direct methods
.method public constructor <init>(Lpjq;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpjo;->a:Lpjq;

    .line 5
    .line 6
    invoke-direct {p0}, Lpju;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final c(Lpjg;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpjo;->a:Lpjq;

    .line 2
    .line 3
    iput-object p1, p0, Lpjq;->b:Lpjg;

    .line 4
    .line 5
    return-void
.end method

.method public final d()V
    .locals 1

    .line 1
    iget-object p0, p0, Lpjo;->a:Lpjq;

    .line 2
    .line 3
    sget-object v0, Lpjq;->a:Lpjp;

    .line 4
    .line 5
    iput-object v0, p0, Lpjq;->b:Lpjg;

    .line 6
    .line 7
    return-void
.end method
