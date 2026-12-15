.class final Lwar;
.super Lcpd;
.source "PG"


# instance fields
.field final synthetic b:Lwat;


# direct methods
.method public constructor <init>(Lwat;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lwar;->b:Lwat;

    .line 5
    .line 6
    invoke-direct {p0}, Lcpd;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final b(Landroid/graphics/drawable/Drawable;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lwar;->b:Lwat;

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    invoke-virtual {p0, p1}, Lwat;->setIndeterminate(Z)V

    .line 5
    .line 6
    .line 7
    iget p1, p0, Lwat;->b:I

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Lwat;->h(I)V

    .line 10
    .line 11
    .line 12
    return-void
.end method
