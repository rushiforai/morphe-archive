.class public final synthetic Ltfr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ltac;


# instance fields
.field public final synthetic a:Ltfx;


# direct methods
.method public synthetic constructor <init>(Ltfx;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltfr;->a:Ltfx;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lwyx;)V
    .locals 2

    .line 1
    new-instance v0, Ltft;

    .line 2
    .line 3
    iget-object p0, p0, Ltfr;->a:Ltfx;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-direct {v0, p0, p1, v1}, Ltft;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 7
    .line 8
    .line 9
    const-string p1, "Handle KeyboardUiSuggestions updated"

    .line 10
    .line 11
    invoke-virtual {p0, p1, v0}, Ltfx;->a(Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method
