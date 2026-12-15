.class final Lfjl;
.super Lmtp;
.source "PG"


# instance fields
.field final synthetic a:Lfjm;


# direct methods
.method public constructor <init>(Lfjm;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfjl;->a:Lfjm;

    .line 5
    .line 6
    invoke-direct {p0}, Lmtp;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Lmsa;Lmsa;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lfjl;->a:Lfjm;

    .line 2
    .line 3
    invoke-static {p2}, Lmtq;->z(Lmsa;)Z

    .line 4
    .line 5
    .line 6
    move-result p1

    .line 7
    invoke-virtual {p0, p1}, Lfjm;->d(Z)V

    .line 8
    .line 9
    .line 10
    return-void
.end method
