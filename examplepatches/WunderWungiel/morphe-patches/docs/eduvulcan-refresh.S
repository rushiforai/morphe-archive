// eduVULCAN 1037, compressed pointers. x15 is Dart SP, x22 null, x27 the object
// pool, x28 the heap base. true is x22+0x20 and false x22+0x30.
//
// Allocation may move every object. Padding has no stack maps of its own, so
// each allocator is tail-called with a return address inside the original
// function. That call site's map decides which frame slots the collector
// updates: keep live objects only in those, and never leave a stale object in
// one. Unmapped slots may hold raw numbers. Incoming arguments, at positive
// offsets from x29, are always tracked.

.macro returnTo target
    adrp x30, \target
    add x30, x30, :lo12:\target
.endm
.macro load to, from, field // read a compressed reference into register number to
    ldur w\to, [\from, #\field]
    add x\to, x\to, x28, lsl #32
.endm
.macro integer to, from // register numbers; unbox a Smi, or the int at 7 of an object
    sbfx x\to, x\from, #1, #31
    tbz w\from, #0, .Lsmi\@
    add x\from, x\from, x28, lsl #32
    ldur x\to, [x\from, #7]
.Lsmi\@:
.endm
.macro pool to, page, offset
    add \to, x27, #\page, lsl #12
    ldr \to, [\to, #\offset]
.endm
.macro classId to, object
    ldur \to, [\object, #-1]
    ubfx \to, \to, #12, #20
.endm
.macro isContext object, scratch
    classId \scratch, \object
    cmp \scratch, #30
.endm
.macro slot to, offset
.if \offset < 0
    sub \to, x29, #-(\offset)
.else
    add \to, x29, #\offset
.endif
.endm

// Cubit class ids relative to TimetableCubit. Cubits end at 4559.
.equ timetable, 0
.equ announcements, 6
.equ plan, 8
.equ notes, 12
.equ homework, 20
.equ gradesSummary, 22
.equ gradesPartial, 23
.equ gradesList, 24
.equ gradesDiagnostic, 26
.equ exams, 29
.equ attendanceYear, 60
.equ attendanceWeek, 61
.equ attendanceMonth, 64
.equ cubitEnd, 74
.macro cubitId object
    classId x17, \object
    mov w12, #4486
    sub w17, w17, w12
.endm

// Caller PCs are compared before any suspension. No other caller, even one
// passing force=true, may enter the two-await path.
.macro checkCaller pc
    ldr x9, [x29, #8]
    adrp x10, \pc
    add x10, x10, :lo12:\pc
    cmp x9, x10
.endm
.macro selectedAccount // w11
    ldr x11, [x26, #0x78]
    ldr x11, [x11, #0x2a80]
    ldur w11, [x11, #0xb]
.endm
// A cubit's stream controller is late, nullable and has a closed bit.
.macro checkOpen cubit, closed
    ldur w11, [\cubit, #0xf]
    ldr x12, [x26, #0x90]
    cmp w11, w12
    b.eq \closed
    cmp w11, w22
    b.eq \closed
    add x11, x11, x28, lsl #32
    ldur w12, [x11, #0x13]
    tbnz w12, #2, \closed
.endm

.macro alwaysScrollable widget, field
    add x9, x27, #0x39000
    ldr w9, [x9, #0x158]
    stur w9, [\widget, #\field]
.endm

// Only initialize fresh objects. Never use a widget or builder closure as scratch.
.macro initIndicator // x0 = indicator, x1 = child, x3 = callback
    stur w1, [x0, #0xb]
    add x17, x27, #0x13000
    ldr d0, [x17, #0x7d8]
    stur d0, [x0, #0xf]
    stur xzr, [x0, #0x17]
    stur w3, [x0, #0x1f]
    pool x1, 0x3f, 0x718
    stur w1, [x0, #0x2f]
    fmov d0, #2.5
    stur d0, [x0, #0x3b]
    add x1, x27, #0x44000
    ldr x2, [x1, #0xf60]
    stur w2, [x0, #0x47]
    fmov d0, #2.0
    stur d0, [x0, #0x4b]
    ldr x2, [x1, #0xf68]
    stur w2, [x0, #0x43]
.endm

.macro initPlainScroll // x0 = SingleChildScrollView, x3 = child
    ldr x1, [x27, #0x57e8]
    stur w1, [x0, #0xb]
    add x1, x22, #0x30
    stur w1, [x0, #0xf]
    pool x1, 0x39, 0x158
    stur w1, [x0, #0x1f]
    stur w3, [x0, #0x23]
    ldr x1, [x27, #0x6238]
    stur w1, [x0, #0x27]
    pool x1, 0x15, 0xba8
    stur w1, [x0, #0x2b]
    pool x1, 0x37, 0x148
    stur w1, [x0, #0x2f]
.endm

// Building an indicator
//
// wrapper runs one allocation per entry. Its stage slot advances before each
// one, and the hook at the borrowed return address comes back here through the
// same step. Stages are Smis, so a heap pointer in the slot means that the
// original code, not the wrapper, made the call.
//
// x10 = stage slot, x11 = child slot, x12 = slot with the pull target, then the
// callback, x13 = cubit type argument, x16 = where to go with the indicator in
// x0 and in the child slot, x30 = mapped return address.
.equ scrollStage, 2     // put the child in a scroll view first
.equ plainStage, 4
.equ wrapStage, 6
.equ contextStage, 8
.equ closureStage, 10
.equ indicatorStage, 12
.equ wrappedStage, 14
.equ rootStage, 16      // tabs only

.section .payload,"ax"
.global wrapper
wrapper:
    ldr x9, [x10]
    add x17, x9, #2
    str x17, [x10]
    cmp x9, #plainStage
    b.hi 2f
    b.eq 1f
    b newScroll
1:  ldr x3, [x11]
    initPlainScroll
    str x0, [x11]
    mov x9, #contextStage
    str x9, [x10]
    b newPullContext
2:  cmp x9, #contextStage
    b.hi 3f
    b.lo newPullContext
    ldr x14, [x12]
    stur w13, [x0, #0xf]
    stur w14, [x0, #0x13]
    mov x3, x0
    pool x1, 0x44, 0xf58
    mov x2, #64
    b newClosure
3:  cmp x9, #closureStage
    b.ne 4f
    str x0, [x12]
    b newIndicator
4:  ldr x1, [x11]
    ldr x3, [x12]
    initIndicator
    str x0, [x11]
    br x16
newPullContext:
    mov x1, #2
    b newContext

// Allocations that follow the indicator, with the same return address.
screenNext:
    b allocScreen
scaffoldNext:
    b allocScaffold
expandedNext:
    pool x1, 0x37, 0x4d0
    b allocExpanded

plainScrollReturn:
    initPlainScroll
finishReturn:
    mov x15, x29
    ldp x29, x30, [x15], #0x10
    ret

.macro begin stage, first
    mov x9, #\first
    stur x9, [x29, #\stage]
.endm
.macro step return, stage, child, callback, page, offset, next
    slot x10, \stage
    slot x11, \child
    slot x12, \callback
    pool x13, \page, \offset
    adr x16, \next
    returnTo \return
    b wrapper
.endm

// Messages. The map at messagesReturn tracks -8 and -0x18. -0x10 holds the
// unboxed count throughout.
.section .empty,"ax"
    b messagesEmpty
.section .fallback,"ax"
    b messagesFallback
.section .allocation,"ax"
    b messagesBuilder
messagesList:
    bl newList
messagesReturn:
    b messagesStep
.section .populated,"ax"
    b messagesPopulated

.section .payload,"ax"
messagesBuilder:
    stur x0, [x29, #-0x18]
    stur x22, [x29, #-0x28]
    b messagesList
messagesFallback:
    ldr x0, [x27, #0x5e30]
messagesEmpty:
    mov x9, #scrollStage
    b messagesWrap
messagesPopulated:
    ldur x0, [x29, #-0x20]
    alwaysScrollable x0, 0x1b
    mov x9, #wrapStage
messagesWrap:
    stur x9, [x29, #-0x28]
    stur x0, [x29, #-8]
    ldur x9, [x29, #0x18]
    stur x9, [x29, #-0x18]
messagesStep:
    ldur x9, [x29, #-0x28]
    tbz w9, #0, 1f
    stur x0, [x29, #-0x20]
    b constructList
1:  step messagesReturn, -0x28, -8, -0x18, 0x3e, 0x248, messagesWrapped
messagesWrapped:
    stur x0, [x29, #-0x20]
    pool x1, 0x37, 0x4d0
    b expandList

// Attendance week, portrait: vacation, loaded and loading bodies. The closure
// at \capture leads to the BuildContext and is dead afterwards.
.macro weekPortrait name, root, capture
.section .\name,"ax"
    b \name\()Wrap
    bl allocScaffold
\name\()Return:
    b \name\()Step
.section .payload,"ax"
\name\()Wrap:
    stur w2, [x1, #0x2f]
    alwaysScrollable x1, 0x1f
    captured \capture
    begin -0x28, wrapStage
\name\()Step:
    ldur x9, [x29, #-0x28]
    cmp x9, #wrappedStage
    b.ne 1f
    ldur x1, [x29, #\root]
    b \name\()Body
1:  step \name\()Return, -0x28, \root, \capture, 0x40, 0x820, scaffoldNext
.endm
.macro captured argument
    ldur x9, [x29, #\argument]
    load 9, x9, 0x1f
    load 9, x9, 0xf
    stur x9, [x29, #\argument]
.endm
weekPortrait week1, -0x10, 0x48
weekPortrait week2, -8, 0x40
weekPortrait week3, -8, 0x10

// The same bodies in landscape, where the closure leads to the cubit. -0x10
// still holds the list data when the original call returns.
.macro weekLandscape name, capture
.section .\name\()Ret,"ax"
\name\()Return:
    b \name\()Step
.section .\name\()Wrap,"ax"
    b \name\()Wrap
.section .payload,"ax"
\name\()Wrap:
    stur x0, [x29, #-8]
    captured \capture
    begin -0x10, wrapStage
\name\()Step:
    ldur x9, [x29, #-0x10]
    tbz w9, #0, 1f
    ldur x1, [x29, #-8]
    b \name\()Continue
1:  step \name\()Return, -0x10, -8, \capture, 0x40, 0x820, finishReturn
.endm
weekLandscape weekLs1, 0x48
weekLandscape weekLs2, 0x40
weekLandscape weekLs3, 0x10

// Attendance month and year. BlocBuilder's arguments are the closure (stage),
// BuildContext (target) and state (child).
.macro builder name, page, offset, displaced, first=wrapStage
.section .\name\()Ret,"ax"
\name\()Return:
    b \name\()Step
.section .\name\()Wrap,"ax"
    b \name\()Wrap
.section .payload,"ax"
\name\()Wrap:
.ifc \displaced,axis
    alwaysScrollable x0, 0x1f
.endif
    stur x0, [x29, #0x10]
    begin 0x20, \first
\name\()Step:
    ldur x9, [x29, #0x20]
    tbz w9, #0, 1f
.ifc \displaced,move
    mov x1, x0
.endif
.ifc \displaced,axis
    ldr x1, [x27, #0x57e8]
.endif
.ifc \displaced,load
    ldur x1, [x29, #-8]
.endif
    b \name\()Continue
1:  step \name\()Return, 0x20, 0x10, 0x18, \page, \offset, finishReturn
.endm
builder monthE, 0x5c, 0xcb8, move, scrollStage
builder monthP, 0x5c, 0xcb8, load
builder yearPortOuter, 0x40, 0x830, load
builder yearLsE, 0x40, 0x830, move
builder yearLsM, 0x40, 0x830, axis

.section .yearPortPopPhysics,"ax"
    b yearList
.section .monthListPhysics,"ax"
    b monthList
.section .payload,"ax"
yearList:
    ldur x0, [x29, #-8]
    alwaysScrollable x0, 0x1b
    b yearPortPopContinue
monthList:
    ldur x0, [x29, #-0x10]
    alwaysScrollable x0, 0x1b
    b monthListContinue

// Year portrait's short branch only needs a scroll view: the outer builder
// already carries the indicator. -0x10 is a heap pointer on the first return.
.section .yearPortERet,"ax"
paddingReturn:
    b paddingStep
.section .yearPortEWrap,"ax"
    b wrapPadding
.section .payload,"ax"
paddingStep:
    ldur x9, [x29, #-0x10]
    tbz w9, #0, 1f
    mov x1, x0
    b yearPortEContinue
1:  ldur x3, [x29, #-8]
    b plainScrollReturn
wrapPadding:
    stur x0, [x29, #-8]
    begin -0x10, plainStage
    returnTo paddingReturn
    b newScroll

// School announcements: build the indicator before Screen. The map tracks only
// -8 (cubit, callback, then indicator) and -0x10 (title). The child is a pool
// constant, which never moves.
.section .schoolAlloc,"ax"
    b schoolWrap
.section .schoolRet,"ax"
schoolReturn:
    b schoolStep
.section .schoolChild,"ax"
    b schoolChild
.section .payload,"ax"
schoolWrap:
    pool x9, 0x3d, 0xac8
    stur x9, [x29, #-0x20]
    begin -0x18, wrapStage
schoolStep:
    ldur x9, [x29, #-0x18]
    cmp x9, #wrappedStage
    b.ne 1f
    stur x0, [x29, #-0x18]
    b screenContinue
1:  step schoolReturn, -0x18, -0x20, -8, 0x3d, 0xad8, schoolWrapped
schoolWrapped:
    stur x0, [x29, #-8]
    b allocScreen
// Pass the indicator and put the cubit back at -8.
schoolChild:
    ldur x2, [x29, #-8]
    load 9, x2, 0x1f
    load 9, x9, 0x1f
    load 9, x9, 0x13
    stur x9, [x29, #-8]
    b screenName

// Grades and Notes tabs: wrap every widget in the finished TabBarView's list.
// A root Context, kept in the one slot that both maps track, holds what the
// original code still needs:
//   0xf the widget that the hook interrupted, 0x13 the children list,
//   0x17 the pull target, 0x1b the root slot's own content.
// Sections whose names start with .note need @progbits to be linked as code.
.section .gradesTabsRet,"ax"
gradesTabsReturn:
    b gradesTabsStep
.section .notesTabsRet,"ax",@progbits
notesTabsReturn:
    b notesTabsStep
.section .payload,"ax"
gradesTabsStep:
    returnTo gradesTabsReturn
    ldur x14, [x29, #-8]    // TabBarView, until the root replaces it
    sub x5, x29, #8
    sub x6, x29, #0x10
    adr x7, gradesTabsDone
    ldr x9, [x6]
    pool x13, 0x3b, 0xbe8   // partial, summary, diagnostic
    cbz x9, tabsStep
    pool x13, 0x3b, 0xbf8
    cmp x9, #2
    b.eq tabsStep
    pool x13, 0x3e, 0x488
    b tabsStep
gradesTabsDone:
    mov x2, x0
    b gradesTabsContinue
notesTabsStep:
    returnTo notesTabsReturn
    sub x5, x29, #0x10
    sub x6, x29, #8
    adr x7, notesTabsDone
    pool x13, 0x40, 0xd18
    ldur x9, [x29, #0x20]
    cmp x9, #rootStage
    b.ne tabsStep
    ldr x14, [x5]           // Column
    load 14, x14, 0xb      // its children
    load 14, x14, 0xf      // their data
    load 14, x14, 0x13     // Expanded
    load 14, x14, 0xb      // TabBarView
    b tabsStep
notesTabsDone:
    mov x1, #2
    b notesTabsContinue

// x5 = root slot, x6 = index slot (a Smi), x7 = continuation, x14 = TabBarView
// when the root Context arrives.
tabsStep:
    slot x10, 0x20
    slot x11, 0x10
    slot x12, 0x18
    adr x16, tabWrapped
    ldr x9, [x10]
    tbnz w9, #0, tabsStart
    cmp x9, #wrappedStage
    b.eq tabsNext           // back from the write barrier
    b.hi tabsRoot
    b wrapper
tabsStart:
    str x0, [x11]
    mov x9, #rootStage
    str x9, [x10]
    mov x1, #4
    b newContext
tabsRoot:
    ldr w9, [x11]
    stur w9, [x0, #0xf]
    ldur w9, [x14, #0xf]
    stur w9, [x0, #0x13]
    ldr w9, [x12]
    stur w9, [x0, #0x17]
    ldr w9, [x5]
    stur w9, [x0, #0x1b]
    str x0, [x5]
    str xzr, [x6]
tabsNext:
    ldr x9, [x5]
    load 1, x9, 0x13
    ldur w2, [x1, #0xb]     // length
    ldr x3, [x6]
    cmp w3, w2
    b.ge 1f
    load 1, x1, 0xf
    add x1, x1, x3, lsl #1  // Smi index to a compressed element
    load 1, x1, 0xf
    str x1, [x11]
    load 1, x9, 0x17
    str x1, [x12]
    mov x9, #wrapStage
    str x9, [x10]
    b wrapper
1:  load 0, x9, 0xf
    load 1, x9, 0x1b
    str x1, [x5]
    br x7
tabWrapped:
    ldr x9, [x5]
    load 1, x9, 0x13
    load 1, x1, 0xf
    ldr x3, [x6]
    add x2, x1, x3, lsl #1
    stur w0, [x2, #0xf]
    add x3, x3, #2
    str x3, [x6]
    ldurb w16, [x1, #-1]
    ldurb w17, [x0, #-1]
    and x16, x17, x16, lsr #2
    tst x16, x28, lsr #32
    b.eq tabsNext
    b arrayWriteBarrier     // resumes at wrappedStage

// GradesListScreen: wrap its ListView body before Screen.
.section .gradesListCall,"ax"
    b gradesListWrap
.section .gradesListRet,"ax"
gradesListReturn:
    b gradesListStep
.section .payload,"ax"
gradesListWrap:
    begin 0x20, wrapStage
gradesListStep:
    ldur x9, [x29, #0x20]
    cmp x9, #wrappedStage
    b.ne 1f
    stur x0, [x29, #-0x18]
    b gradesListContinue
1:  step gradesListReturn, 0x20, -0x10, 0x18, 0x3c, 0x1e0, screenNext

// Notes tab content: the empty branch gets a scroll view, the populated list
// always-scrollable physics. The unboxed item count at -0x18 is never -1.
.section .notesTabEmpty,"ax",@progbits
    b notesTabEmpty
.section .notesTabRet,"ax",@progbits
notesTabReturn:
    b notesTabStep
.section .payload,"ax"
notesTabEmpty:
    stur x1, [x29, #-8]
    begin -0x18, -1
    returnTo notesTabReturn
    b newScroll
notesTabStep:
    ldur x9, [x29, #-0x18]
    ldur x3, [x29, #-8]
    cmn x9, #1
    b.eq plainScrollReturn
    alwaysScrollable x3, 0x1b
    mov x0, x3
    b finishReturn

.section .diagnosticPhysics,"ax"
    b diagnosticPhysics
.section .payload,"ax"
diagnosticPhysics:
    alwaysScrollable x2, 0x1f
    add x1, x27, #0x37000
    b diagnosticPhysicsContinue

// Homework portrait: both branches end up as an Expanded around the indicator.
.section .hwPortEmpty,"ax"
    b hwPortEmpty
.section .hwPortPop,"ax"
    b hwPortPopulated
.section .hwPortRet,"ax"
hwPortReturn:
    b hwPortStep
.section .payload,"ax"
hwPortEmpty:
    stur x1, [x29, #-8]
    begin 0x20, scrollStage
    b hwPortStep
hwPortPopulated:
    ldur x0, [x29, #-8]
    alwaysScrollable x0, 0x1b
    begin 0x20, wrapStage
hwPortStep:
    ldur x9, [x29, #0x20]
    cmp x9, #wrappedStage
    b.ne 1f
    mov x1, #1
    b hwPortContinue
1:  step hwPortReturn, 0x20, -8, 0x18, 0x3e, 0x400, expandedNext

// Homework and Exams screens: wrap the body before Screen. By then the frame
// no longer tracks the cubit or BuildContext, but a callback deep inside the
// body still captures it.
.macro agendaCapture body // x9 = Context of UniversalAgenda's first callback
    ldur x9, [x29, #\body]
    load 9, x9, 0x57        // slivers
    load 9, x9, 0xf
    load 9, x9, 0x13        // AutoSliverSafeArea
    load 9, x9, 0xb         // UniversalAgenda
    load 9, x9, 0x17
    load 9, x9, 0x1f
.endm

.section .hwLandEntry,"ax"
    b hwLandWrap
.section .hwLandRet,"ax"
hwLandReturn:
    b hwLandStep
.section .exPortEntry,"ax"
    b exPortWrap
.section .exPortRet,"ax"
exPortReturn:
    b exPortStep
.section .exLandEntry,"ax"
    b exLandWrap
.section .exLandRet,"ax"
exLandReturn:
    b exLandStep
.section .payload,"ax"
hwLandWrap:
    agendaCapture -0x10     // the callback is a method of the cubit
    stur x9, [x29, #-8]
    begin -0x18, wrapStage
hwLandStep:
    ldur x9, [x29, #-0x18]
    tbnz w9, #0, 2f
    cmp x9, #wrappedStage
    b.ne 1f
    b hwLandContinue
1:  step hwLandReturn, -0x18, -0x10, -8, 0x3e, 0x400, screenNext
2:  add x1, x27, #0x3d000
    b hwLandNormal

exPortWrap:
    ldur x9, [x29, #-8]
    mov x0, x9
    load 9, x9, 0x23        // Column
    load 9, x9, 0xb         // children
    load 9, x9, 0xf
    load 9, x9, 0xf         // WeekSwitcherPro
    load 9, x9, 0xb         // options
    load 9, x9, 0xb         // a callback
    load 9, x9, 0x1f
    load 9, x9, 0x13        // cubit
    stur x9, [x29, #-0x18]
    stp x22, x22, [x29, #-0x30] // dead, but tracked
    alwaysScrollable x0, 0x1f
    begin -0x10, wrapStage
exPortStep:
    ldur x9, [x29, #-0x10]
    tbnz w9, #0, 2f
    cmp x9, #wrappedStage
    b.ne 1f
    b exPortContinue
1:  step exPortReturn, -0x10, -8, -0x18, 0x3e, 0x6d0, screenNext
2:  mov x3, x9
    b exPortNormal

exLandWrap:
    agendaCapture -0x10
    load 9, x9, 0x13        // BuildContext
    stur x9, [x29, #-0x18]
    ldur x0, [x29, #-0x10]
    stur x0, [x29, #-8]
    begin -0x20, wrapStage
exLandStep:
    ldur x9, [x29, #-0x20]
    tbnz w9, #0, 2f
    cmp x9, #wrappedStage
    b.ne 1f
    ldur x1, [x29, #-8]
    stur x1, [x29, #-0x10]
    b exLandContinue
1:  step exLandReturn, -0x20, -8, -0x18, 0x3e, 0x6d0, screenNext
2:  mov x2, #4
    b exLandNormal

// Calendar. Its screen, not its week grid, carries the indicator: the grid
// opens mid-day, so a pull on it would only start at midnight. The week
// switcher gets its own scroll view and the indicator wraps the screen's
// Column. The grid is nested in a horizontal pager, so its scrolls arrive with
// depth 1 and the indicator ignores them.
.section .switcherCall,"ax"
    b switcherWrap
.section .switcherRet,"ax"
switcherReturn:
    b switcherStep
.section .columnAlloc,"ax"
columnReturn:
    b columnStep
.section .screenReturn,"ax"
    b screenWrap
.section .payload,"ax"
switcherWrap:
    returnTo switcherReturn
    b newScroll
switcherStep:
    classId x10, x0
    mov w9, #8393           // SingleChildScrollView
    cmp w10, w9
    b.ne 1f
    ldur x3, [x29, #-8]
    initPlainScroll
    stur x0, [x29, #-8]
    returnTo switcherReturn
    b allocHolidayLine
1:  mov x1, x0
    b holidayContinue

columnStep:
    classId x10, x0
    cmp x10, #91            // _List
    b.ne screenStep
    mov x2, x0
    b columnContinue
// No slot still holds the build Context: -0x28 is reused for the
// GestureDetector. Its drag callback captured the same Context.
// columnReturn's map tracks -8 to -0x20. The last two are dead here.
screenWrap:
    stur x0, [x29, #-8]
    load 9, x0, 0xb         // children
    load 9, x9, 0xf
    load 9, x9, 0x1b        // Flexible, the last child
    load 9, x9, 0xb         // GestureDetector
    load 9, x9, 0xbb        // onHorizontalDragEnd
    load 9, x9, 0x1f        // its Context
    load 9, x9, 0x13        // BuildContext
    stur x9, [x29, #-0x10]
    stp x22, x22, [x29, #-0x20]
    begin -0x30, wrapStage
screenStep:
    step columnReturn, -0x30, -8, -0x10, 0x3d, 0x320, finishReturn

// Lesson plan, portrait. BlocBuilder's arguments again hold stage, target and
// child. The map also tracks -8 and -0x10, which are dead by then.
.macro planList name
.section .\name\()Vacation,"ax"
    b \name\()Empty
.section .\name\()None,"ax"
    b \name\()Empty
.section .\name\()Ret,"ax"
\name\()Return:
    b \name\()Step
.section .\name\()Pop,"ax"
    b \name\()Populated
.section .payload,"ax"
\name\()Step:
    ldur x9, [x29, #0x20]
    tbz w9, #0, 2f
    mov x1, x0
    b \name\()Continue
\name\()Empty:
    mov x9, #scrollStage
    b 1f
\name\()Populated:
    ldur x0, [x29, #-8]
    alwaysScrollable x0, 0x1b
    mov x9, #wrapStage
1:  str x9, [x29, #0x20]
    str x0, [x29, #0x10]
    stp x22, x22, [x29, #-0x10]
2:  step \name\()Return, 0x20, 0x10, 0x18, 0x3d, 0xef8, finishReturn
.endm
planList planLessons
planList planChanges

// Lesson plan, landscape: wrap the CustomScrollView before Screen. Only -8 and
// -0x18 (title) are tracked, so the title waits in the view's restorationId,
// which the app leaves null. The State registered the tab controller's first
// listener, and that is the only way from the body to a BuildContext.
.section .planLandCall,"ax"
    b planLandWrap
.section .planLandRet,"ax"
planLandReturn:
    b planLandStep
.section .payload,"ax"
planLandWrap:
    ldur x0, [x29, #-8]
    ldur x9, [x29, #-0x18]
    stur w9, [x0, #0x4b]
    load 9, x0, 0x57        // slivers
    load 9, x9, 0xf
    load 9, x9, 0xf         // SliverStickyHeader
    load 9, x9, 0xb         // Column
    load 9, x9, 0xb         // children
    load 9, x9, 0xf
    load 9, x9, 0xf         // Container
    load 9, x9, 0xb         // TabBar
    load 9, x9, 0xf         // TabController
    load 9, x9, 0xf         // its listeners
    load 9, x9, 0xf         // _handleTabSelection
    load 9, x9, 0x1f        // State
    load 9, x9, 0xf         // BuildContext
    stur x9, [x29, #-0x18]
    begin -0x10, wrapStage
planLandStep:
    ldur x9, [x29, #-0x10]
    cmp x9, #wrappedStage
    b.ne 1f
    stur x0, [x29, #-0x10]
    ldur x9, [x29, #-8]
    load 9, x9, 0xb
    load 10, x9, 0x4b
    stur x10, [x29, #-0x18]
    stur w22, [x9, #0x4b]
    b planLandContinue
1:  step planLandReturn, -0x10, -8, -0x18, 0x3d, 0xef8, screenNext

// Pulling
//
// Our callbacks reuse Timeline's onRefresh closure. Its Context holds a widget
// at 0xf, ours the cubit's type argument, with the pull target at 0x13: a
// BuildContext or already the cubit. Everything up to the account sync runs
// through the call at invoke, whose map tracks -0x10 and the argument at SP.
//
// Except for Messages, -0x10 then holds a snapshot of the pull:
//   0xf cubit, 0x13 pull target, 0x17 selected account,
//   0x1b GradesCubit or TimetableConfigCubit, 0x1f phase of the range sync.
.equ queryPhase, 2
.equ awaitQueryPhase, 4
.equ syncPhase, 6
.equ awaitSyncPhase, 8
.equ reloadPhase, 10
.section .callback,"ax"
    b callback
.section .invoke,"ax"
invoke:
    bl dispatchCallback
invoked:
    b afterCallback

.section .payload,"ax"
.macro isPull // x9 = closure Context, x10 = its first variable
    load 10, x9, 0xf
    classId x12, x10
    cmp x12, #48            // TypeArguments
.endm
callback:
    ldur x9, [x29, #-0x10]
    isPull
    b.eq 1f
    ldr x0, [x26, #0x78]
    b timeline
1:  pool x11, 0x3e, 0x248
    cmp w10, w11
    b.eq lookup             // Messages
    mov x1, #5
    str x22, [x15]          // tracked, also when nothing was looked up
    mov x4, x22
    b invoke
lookup: // x9 = Context with a BuildContext at 0x13, x11 = type argument
    load 1, x9, 0x13
    stp x1, x11, [x15]
    ldr x4, [x27, #0x1f8]
    b invoke

// The argument descriptor tells the calls apart.
dispatchCallback:
    pool x9, 0x14, 0x4d8
    cmp x4, x9
    b.ne 1f
    b throttle
1:  ldr x9, [x27, #0x1f8]
    cmp x4, x9
    b.ne 2f
    b readCubit
2:  cmp x4, x22
    b.ne 3f
    b newContext
3:  ldr x9, [x27, #0x348]
    cmp x4, x9
    b.ne 4f
    b reload
4:  b schoolForceRefresh

// Stores into a young snapshot need no write barrier. Bit 3 of an address marks
// new space. Drop the pull if collections during a lookup promoted the snapshot.
afterCallback:
    mov x1, x0
    ldur x9, [x29, #-0x10]
    cmp w9, w22
    b.eq awaitResult
    isPull
    b.eq pulled
    cmp w10, w22
    b.eq gotCubit
    cubitId x10
    cmp w17, #cubitEnd
    b.lo gotSecond
awaitResult:
    b awaitCallback
dropPull:
    mov x0, x22
    mov x1, x0
    b awaitCallback

pulled:
    pool x11, 0x3e, 0x248
    cmp w10, w11
    b.eq reloadMessages
    mov x11, x10
    load 1, x9, 0x13
    stur w1, [x0, #0x13]
    stur x0, [x29, #-0x10]
    mov x9, x0
    cubitId x1
    cmp w17, #cubitEnd
    b.hs lookup
gotCubit:
    tbz w9, #3, dropPull
    stur w1, [x9, #0xf]
    cubitId x1
    pool x11, 0x3d, 0x2e0   // TimetableConfigCubit
    cbz w17, lookup
    pool x11, 0x3b, 0xbd8   // GradesCubit
    cmp w17, #gradesSummary
    b.eq lookup
    cmp w17, #gradesPartial
    b.eq lookup
    cmp w17, #gradesDiagnostic
    b.eq lookup
    b syncAccount
gotSecond:
    tbz w9, #3, dropPull
    stur w1, [x9, #0x1b]
syncAccount: // forceRefresh with a snapshot for its receiver
    selectedAccount
    stur w11, [x9, #0x17]
    stur x22, [x29, #-0x10]
    mov x1, x9
    mov x4, x9
    b invoke
reloadMessages:
    stur x22, [x29, #-0x10]
    str x22, [x15]
    ldr x4, [x27, #0x348]
    b invoke

// Reuse forceRefresh's two real awaits and its single-domain options. Its
// receiver at -0x10 stays a cubit when stock code opens announcements.
.section .domain,"ax"
    b domainReceiver
.section .accountReload,"ax"
resumed:
    b validatePull
callReload:
    bl dispatchReload
reloaded:
.section .payload,"ax"
domainReceiver:
    ldur x1, [x29, #-0x10]
    isContext x1, x10
    b.ne 1f
    load 1, x1, 0xf
1:  b domainContinue

// The first await may outlive the screen or account. Reloads read the state's
// current date themselves. A Grades tab changes its period only after loading,
// so reloading before it agrees with GradesCubit would bring back the old one.
validatePull: // x0 = result of the previous phase
    ldur x1, [x29, #-0x10]
    isContext x1, x10
    b.ne callStock
    mov x9, x1
    load 1, x9, 0xf
    selectedAccount
    ldur w12, [x9, #0x17]
    cmp w11, w12
    b.ne stale
    checkOpen x1, stale
    cubitId x1
    mov x13, #0x13          // where each Grades state keeps its period
    cmp w17, #gradesSummary
    b.eq 1f
    mov x13, #0x1f
    cmp w17, #gradesPartial
    b.eq 1f
    mov x13, #0x17
    cmp w17, #gradesDiagnostic
    b.ne rangeSync
1:  load 10, x9, 0x1b       // GradesCubit
    checkOpen x10, stale
    load 10, x10, 0x13
    ldur w11, [x10, #7]
    cmp w11, w22
    b.eq stale
    add x11, x11, x28, lsl #32
    ldur x11, [x11, #7]     // selected period id
    load 10, x1, 0x13
    ldr w12, [x10, x13]
    cmp w12, w22
    b.eq stale
    integer 10, 12          // a boxed id, or the id of a period
    cmp x10, x11
    b.ne stale

// The account sync fetches only three weeks of timetables and attendance and
// the current semester, and the reloads merely queue a sync. So a pull first
// awaits a blocking sync of the visible range. Each phase returns to the first
// await's resume point, where the map keeps the snapshot at -0x10, and is
// validated again. x1 = cubit, x9 = snapshot, x11 = period id, w17 = class.
rangeSync:
    ldur w12, [x9, #0x1f]
    cmp w12, w22
    b.eq startRange
    cmp w12, #reloadPhase
    b.eq callStock
    add w10, w12, #2
    stur w10, [x9, #0x1f]
    cmp w12, #queryPhase
    b.eq queryRange
    returnTo resumed
    mov x1, x0
    cmp w12, #syncPhase
    b.ne 1f
    ldr x4, [x27, #0x348]   // no optional arguments; the options hook adds force
    b blocking
1:  b await
startRange:
    cmp w17, #plan
    b.eq startPlan
    movz x10, #0x21d0, lsl #16 // homework, summary, partial, list, exams, week
    movk x10, #0x2000, lsl #48
    lsr x10, x10, x17
    tbz w10, #0, callStock
    ldur w11, [x1, #0x2b]   // late component
    ldr x12, [x26, #0x90]
    cmp w11, w12
    b.eq callStock
    mov w11, #queryPhase
    stur w11, [x9, #0x1f]
    returnTo resumed
    b domain
startPlan:
    mov w11, #awaitSyncPhase
    stur w11, [x9, #0x1f]
    load 2, x1, 0x13
    load 2, x2, 7           // selected date
    mov x3, x2
    returnTo resumed
    b refresh
queryRange: // x0 = domain. The same queries as in the reloads
    mov x2, x0
    load 4, x1, 0x13
    returnTo resumed
    cmp w17, #gradesList
    b.eq 2f
    mov x3, x11
    cmp w17, #gradesSummary
    b.eq 3f
    cmp w17, #gradesPartial
    b.eq 4f
    classId x10, x4
    cmp x10, #722           // still loading, no date
    b.eq callStock
    load 3, x4, 7           // selected date
    add x4, x22, #0x20      // setRead: true, like the reload
    str x4, [x15]
    pool x4, 0x1a, 0x618
    load 1, x1, 0x2b
    cmp w17, #homework
    b.eq 5f
    cmp w17, #exams
    b.eq 6f
    b queryAttendances
2:  ldur w10, [x4, #0x17]   // subject
    cmp w10, w22
    b.eq callStock
    ldur w12, [x4, #0x1b]   // period
    cmp w12, w22
    b.eq callStock
    integer 3, 10
    integer 5, 12
    load 1, x1, 0x2b
    b queryGradesBySubject
3:  load 1, x1, 0x2b
    b queryGradesSummary
4:  load 1, x1, 0x2b
    b queryGrades
5:  b queryHomework
6:  b queryExams
callStock:
    b callReload
stale:
    b accountDone

.macro reloadWith id, target
    cmp w17, #\id
    b.ne 1f
    b \target
1:
.endm
dispatchReload:
    cubitId x1
    ldr x4, [x27, #0x348]   // no optional arguments
    reloadWith attendanceYear, yearOnRefresh
    reloadWith attendanceWeek, weekOnRefresh
    reloadWith attendanceMonth, monthReload
    reloadWith gradesPartial, getData
    reloadWith gradesSummary, getSummaryGrades
    reloadWith gradesDiagnostic, getDiagnosticGrades
    reloadWith gradesList, getGradesList
    reloadWith notes, getNotes
    reloadWith homework, getWeekHomework
    cbz w17, calendarReload
    cmp w17, #exams
    b.eq examsReload
    cmp w17, #plan
    b.eq planReload
    b announcementsReload
examsReload:
    load 2, x1, 0x13
    load 2, x2, 7           // selected date
    b getWeekExams
calendarReload:
    ldur x9, [x29, #-0x10]
    load 2, x9, 0x1b
    load 2, x2, 0x13        // its state, which holds only the config
    load 2, x2, 7
    b warmup
planReload: // only the visible tab, as switching tabs reloads the other one
    load 2, x1, 0x13
    ldur x11, [x2, #0xb]    // selected tab
    load 2, x2, 7           // selected date
    cbz x11, 1f
    b getSubstitutions
1:  b getLessonPlan

// The second await of a pull needs the reload's Future. Stock event handlers
// still return null, and Week keeps synchronize: false.
.section .weekreturn,"ax"
    b reloadReturn
.section .yearnodomain,"ax"
    b.ne yearNoDomainEpilogue
.section .yearreturn,"ax"
    b reloadReturn
.section .payload,"ax"
reloadReturn:
    checkCaller reloaded
    csel x0, x0, x22, eq
    b finishReturn

// RefreshIndicator receives Future<void?>. Handle errors outside the worker
// too (including provider lookup), before normal whenComplete. At b3fdc0 only
// -8 is untracked. The caller no longer needs its State there. Keep the
// completion context at -0x10 and the tagged argument at SP.
.section .completion,"ax"
    b classify
callRefresh:
    blr x2
    b returned
.section .payload,"ax"
classify:
    ldur x2, [x0, #7]
    stur xzr, [x29, #-8]
    pool x9, 0x44, 0xf58
    ldur w10, [x0, #0x1b]
    cmp w10, w9
    b.ne 1f
    load 9, x0, 0x1f
    isPull
    b.ne 1f
    begin -8, 1
1:  b callRefresh
returned:
    ldur x9, [x29, #-8]
    cbz x9, continueCompletion
    stur xzr, [x29, #-8]
    mov x1, x0
    adr x2, attachHandler
    b callRefresh
attachHandler:
    pool x2, 0x21, 0xd98    // FutureExtensions._ignore(Object?, [Object?])
    ldr x4, [x27, #0x208]
    b catchError
continueCompletion:
    ldur x3, [x29, #-0x10]
    b complete

// Messages reload. Phases at -0x10 on the pull's path: true while the dataset
// is awaited, false while its worker is.
.section .reload,"ax"
    b startReload
.section .limit,"ax"
    b limit
.section .resume,"ax"
    b resume
.section .sync,"ax"
    bl dispatchSync
synced:
    b afterSync
.section .options,"ax"
    b options
.section .rows,"ax"
    b rows

.section .payload,"ax"
startReload:
    checkCaller invoked
    b.eq manual
    ldur x4, [x29, #-0x18]
    b normalReload
manual:
    stur x5, [x29, #-0x68]
    ldur w9, [x1, #0x13]
    add x9, x9, x28, lsl #32
    stur x9, [x29, #-0x20]
    add x9, x22, #0x20
    stur x9, [x29, #-0x10]
    b loadedCount

.macro checkPhase value
    ldur x9, [x29, #-0x10]
    add x10, x22, #\value
    cmp w9, w10
.endm

limit:
    checkPhase 0x20
    b.eq 1f
    ldur x0, [x29, #-0x18]
    b normalLimit
1:  stur x5, [x29, #-0x50]
    b offsetZero

// A nullable integer is an ordinary reload. True awaits the dataset,
// false awaits the worker. Do not lose the dataset in the second await.
resume:
    checkPhase 0x20
    b.eq validate
    add x10, x22, #0x30
    cmp w9, w10
    b.eq validate
dataset:
    mov x1, x0
    b saveDataset

dispatchSync:
    checkPhase 0x20
    b.eq 1f
    b enqueue
1:  b blocking
afterSync:
    checkPhase 0x20
    b.eq 1f
    ldur x2, [x29, #-0x58]
    b normalOffset
1:  add x9, x22, #0x30
    stur x9, [x29, #-0x10]
    mov x1, x0
    b awaitAgain

options:
    checkCaller synced
    b.eq 1f
    checkCaller resumed
    b.ne 2f
1:  add x9, x22, #0x20
    stur w9, [x5, #0x17]
2:  b withOptions

rows:
    checkPhase 0x30
    b.ne publish
    mov x9, x22
// x9 = true for dataset, false for worker, null for rows. Reload all
// references from mapped slots after each await, including the cubit.
validate:
    cmp w0, w22
    b.eq abandon
    ldur x10, [x29, #-0x28]
    ldur w11, [x10, #0x13]
    ldur x12, [x29, #-0x20]
    cmp w11, w12
    b.ne abandon
    checkOpen x10, abandon
    add x10, x22, #0x20
    cmp w9, w10
    b.eq dataset
    cmp w9, w22
    b.eq accepted
    b readRows
abandon:
    b finish
accepted:
    stur x22, [x29, #-0x10]
    stur x22, [x29, #-0x20]
publish:
    mov x3, x0
    b copyState

// Calendar reloads through warmup, which now waits for a blocking sync of the
// visible span. _refresh returns that sync's Future to its marked caller.
.section .warmupSpan,"ax"
    bl warmupEntry
.section .warmupGot,"ax"
warmupGot:
    b warmupPhase
.section .warmupDone,"ax"
warmupAwaited:
    b warmupResumed
.section .refreshContext,"ax"
    bl refreshMark
.section .refreshOptions,"ax"
    b refreshBlockingOptions
.section .refreshSync,"ax"
    bl refreshDispatchSync
.section .refreshDone,"ax"
    b refreshResult

.section .payload,"ax"
// warmup computed cubit, start and end. Only a pull, returning to reloaded,
// keeps them in a Context at -0x10, the one slot mapped across its await.
warmupEntry:
    checkCaller reloaded
    b.eq 1f
    b warmupSpan
1:  sub x15, x15, #24
    stp x1, x2, [x15]
    str x3, [x15, #16]
    mov x1, #3
    b newContext
warmupPhase:
    isContext x0, x10
    b.eq 1f
    mov x1, x0
    b warmupStore
1:  ldp x1, x2, [x15]
    ldr x3, [x15, #16]
    add x15, x15, #24
    stur w1, [x0, #0xf]
    stur w2, [x0, #0x13]
    stur w3, [x0, #0x17]
    stur x0, [x29, #-0x10]
    returnTo warmupAwaited
    b refresh
// x0 is the sync Future from _refresh, then null once it has completed.
// warmupSpan then continues on the stock path, which overwrites -0x10.
warmupResumed:
    ldur x9, [x29, #-0x10]
    isContext x9, x10
    b.eq 1f
    mov x0, x22
    b warmupReturn
1:  cmp x0, x22
    b.eq 2f
    b warmupAwait
2:  ldur w1, [x9, #0xf]
    add x1, x1, x28, lsl #32
    load 2, x9, 0x13
    load 3, x9, 0x17
    returnTo warmupGot
    b warmupSpan

// A fourth, unused context slot marks _refresh called by the pull.
refreshMark:
    checkCaller warmupAwaited
    b.eq 1f
    checkCaller resumed
    b.ne 2f
1:  mov x1, #4
2:  b newContext
// Build forced options without callbacks, as they reload only on events.
refreshBlockingOptions:
    ldur x3, [x29, #-0x28]
    ldur w9, [x3, #7]
    cmp w9, #4
    b.eq 1f
    b refreshOptionsContinue
1:  stur x0, [x29, #-0x18]
    add x16, x22, #0x20
    str x16, [x15]
    mov x1, x0
    pool x4, 0x3d, 0xaf0
    returnTo refreshOptionsBuilt
    b newOptions
// Only the marked options are forced. Data.synchronize queues and returns
// null; synchronizeBlocking returns a Future that completes with the sync.
refreshDispatchSync:
    ldr x16, [x15]
    ldur w9, [x16, #0x17]
    add x10, x22, #0x20
    cmp w9, w10
    b.ne 1f
    b blocking
1:  b enqueue
refreshResult:
    cmp x0, x22
    b.ne 1f
    b refreshReturnNull
1:  b returnAsync
