.class final Lpza;
.super Lpju;
.source "PG"


# instance fields
.field final synthetic a:Lpzc;


# direct methods
.method public constructor <init>(Lpzc;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpza;->a:Lpzc;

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
    invoke-virtual {p0}, Lpju;->h()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lpza;->a:Lpzc;

    .line 5
    .line 6
    invoke-virtual {p0}, Lpzc;->getApplicationContext()Landroid/content/Context;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-static {p0}, Lpzc;->w(Landroid/content/Context;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method
