.class final Lfcp;
.super Lipn;
.source "PG"


# instance fields
.field final synthetic a:Landroid/content/Context;

.field final synthetic b:Lrfs;


# direct methods
.method public constructor <init>(Lfcq;Landroid/content/Context;Lrfs;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lfcp;->a:Landroid/content/Context;

    .line 2
    .line 3
    iput-object p3, p0, Lfcp;->b:Lrfs;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    invoke-direct {p0}, Lipn;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(Lipm;Lipm;)V
    .locals 0

    .line 1
    iget-object p1, p0, Lfcp;->a:Landroid/content/Context;

    .line 2
    .line 3
    iget-object p0, p0, Lfcp;->b:Lrfs;

    .line 4
    .line 5
    invoke-static {p1, p0}, Lfcq;->d(Landroid/content/Context;Lrfs;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method
