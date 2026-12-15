.class final Lnlg;
.super Lphm;
.source "PG"


# instance fields
.field final synthetic a:Lnli;


# direct methods
.method public constructor <init>(Lnli;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnlg;->a:Lnli;

    .line 5
    .line 6
    invoke-direct {p0}, Lphm;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Lwyx;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lnlg;->a:Lnli;

    .line 2
    .line 3
    iput-object p1, p0, Lnli;->g:Lwyx;

    .line 4
    .line 5
    invoke-virtual {p0}, Lnli;->i()V

    .line 6
    .line 7
    .line 8
    return-void
.end method
