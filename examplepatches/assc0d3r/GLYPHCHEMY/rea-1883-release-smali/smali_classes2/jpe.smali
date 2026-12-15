.class public final Ljpe;
.super Ljc;
.source "PG"


# instance fields
.field final synthetic d:Lreh;


# direct methods
.method public constructor <init>(Lcom/google/android/apps/inputmethod/libs/search/richsymbol/AccessorySymbolKeyboard;Lreh;)V
    .locals 0

    .line 1
    iput-object p2, p0, Ljpe;->d:Lreh;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljc;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final b(I)I
    .locals 0

    .line 1
    iget-object p0, p0, Ljpe;->d:Lreh;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lreh;->y(I)I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method
