.class public final Lqld;
.super Lpvo;
.source "PG"


# instance fields
.field final synthetic a:Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInitListener;


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInitListener;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqld;->a:Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInitListener;

    .line 5
    .line 6
    invoke-direct {p0}, Lpvo;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final b(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Lqld;->a:Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInitListener;

    .line 2
    .line 3
    invoke-static {p0, p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInitListener;->-$$Nest$mupdateIsKeyboardModeReady(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInitListener;I)V

    .line 4
    .line 5
    .line 6
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInitListener;->-$$Nest$fgetisKeyboardModeReady(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInitListener;)Z

    .line 7
    .line 8
    .line 9
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInitListener;->-$$Nest$mmaybeUpdateModuleAvailability(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInitListener;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method
