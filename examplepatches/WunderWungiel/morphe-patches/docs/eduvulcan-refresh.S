// eduVULCAN 1037, compressed pointers. Only use mapped return PCs.
// x15 is Dart SP. Tail calls from padding use the original call site's LR.
.macro returnTo target
    adrp x30, \target
    add x30, x30, :lo12:\target
.endm

// Only initialize fresh objects. Never use a widget or builder closure as scratch.
.macro initIndicator
    stur w1, [x0, #0xb]
    add x17, x27, #0x13000
    ldr d0, [x17, #0x7d8]
    stur d0, [x0, #0xf]
    stur xzr, [x0, #0x17]
    stur w3, [x0, #0x1f]
    add x1, x27, #0x3f000
    ldr x1, [x1, #0x718]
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

.macro initPlainScroll
    ldr x1, [x27, #0x57e8]
    stur w1, [x0, #0xb]
    add x1, x22, #0x30
    stur w1, [x0, #0xf]
    add x1, x27, #0x39000
    ldr x1, [x1, #0x158]
    stur w1, [x0, #0x1f]
    stur w3, [x0, #0x23]
    ldr x1, [x27, #0x6238]
    stur w1, [x0, #0x27]
    add x1, x27, #0x15000
    ldr x1, [x1, #0xba8]
    stur w1, [x0, #0x2b]
    add x1, x27, #0x37000
    ldr x1, [x1, #0x148]
    stur w1, [x0, #0x2f]
.endm

.section .empty,"ax"
    b wrapEmpty
.section .fallback,"ax"
    b loadFallback
.section .allocation,"ax"
    b saveBuilder
.global allocate
allocate:
    bl dispatch
    b allocated
.section .populated,"ax"
    b wrapList
.section .week1,"ax"
    b week1Entry
week1Scaffold:
    bl scaffoldStub
week1Return:
    b week1Dispatch
.section .week2,"ax"
    b week2Entry
week2Scaffold:
    bl scaffoldStub
week2Return:
    b week2Dispatch
.section .week3,"ax"
    b week3Entry
week3Scaffold:
    bl scaffoldStub
week3Return:
    b week3Dispatch
.section .weekreturn,"ax"
    b reloadReturn
.section .yearnodomain,"ax"
    b.ne yearNoDomainEpilogue
.section .yearreturn,"ax"
    b reloadReturn
.section .domain,"ax"
    b domainReceiver
.section .accountReload,"ax"
    b validatePull
callReload:
    bl dispatchReload
reloaded:

.section .payload,"ax"
// The allocator return PC e41c1c maps -8 and -0x18. Keep the controller
// and builder there for ListView. -0x10 holds the unboxed count throughout.
saveBuilder:
    stur x0, [x29, #-0x18]
    mov x9, #0
    b stage
loadFallback:
    ldr x0, [x27, #0x5e30]
wrapEmpty:
    mov x9, #1
    b saveChild
wrapList:
    ldur x0, [x29, #-0x20]
    add x1, x27, #0x39000
    ldr x1, [x1, #0x158]
    stur w1, [x0, #0x1b]
wrapScrollable:
    mov x9, #2
saveChild:
    stur x0, [x29, #-8]
    stur x22, [x29, #-0x18]
stage:
    stur x9, [x29, #-0x28]
    b allocate

dispatch:
    ldur x9, [x29, #-0x28]
    cbnz x9, 1f
    b newList
1:  cmp x9, #1
    b.ne 2f
    b newScroll
2:  cmp x9, #2
    b.ne 3f
    mov x1, #2
    b newContext
3:  cmp x9, #3
    b.ne 4f
    add x1, x27, #0x44000
    ldr x1, [x1, #0xf58]
    mov x2, #64
    ldur x3, [x29, #-0x18]
    b newClosure
4:  b newIndicator

allocated:
    ldur x9, [x29, #-0x28]
    cbnz x9, 1f
    stur x0, [x29, #-0x20]
    b constructList
1:  cmp x9, #1
    b.eq initScroll
    cmp x9, #2
    b.eq initContext
    cmp x9, #3
    b.eq saveClosure

    ldur x1, [x29, #-8]
    ldur x3, [x29, #-0x18]
    initIndicator
    stur x0, [x29, #-0x20]
    add x1, x27, #0x37000
    ldr x1, [x1, #0x4d0]
    b expand

initScroll:
    ldur x3, [x29, #-8]
    initPlainScroll
    b wrapScrollable

initContext:
    add x1, x22, #0x20
    stur w1, [x0, #0xf]
    ldr x1, [x29, #0x18]
    stur w1, [x0, #0x13]
    mov x9, #3
    b retain
saveClosure:
    mov x9, #4
retain:
    stur x0, [x29, #-0x18]
    b stage

.section .callback,"ax"
    b callback
.section .invoke,"ax"
invoke:
    bl dispatchCallback
invoked:
    b afterCallback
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
// Timeline stores a widget in field_f. Only our closures have these markers.
// Week portrait and Messages carry a BuildContext, landscape Week and
// announcements carry a cubit. Month and Year use their provider type for lookup.
.macro marker page, off, target
    add x11, x27, #\page, lsl #12
    ldr x11, [x11, #\off]
    cmp w10, w11
    b.eq \target
.endm
.macro schoolMarkers direct, lookup
    marker 0x3d, 0xad8, \direct
    marker 0x40, 0x820, \direct
    marker 0x5c, 0xcb8, \lookup
    marker 0x40, 0x830, \lookup
.endm

callback:
    ldur x9, [x29, #-0x10]
    ldur w10, [x9, #0xf]
    add x11, x22, #0x20
    cmp w10, w11
    b.eq lookupMessages
    add x11, x22, #0x30
    cmp w10, w11
    b.eq lookupWeek
    schoolMarkers directPull, lookup
    ldr x0, [x26, #0x78]
    b timeline
lookupMessages:
    add x11, x27, #0x3e000
    ldr x11, [x11, #0x248]
    b lookup
lookupWeek:
    add x11, x27, #0x40000
    ldr x11, [x11, #0x820]
lookup:
    ldur w1, [x9, #0x13]
    add x1, x1, x28, lsl #32
    stp x1, x11, [x15]
    ldr x4, [x27, #0x1f8]
    b invoke

dispatchCallback:
    add x9, x27, #0x14000
    ldr x9, [x9, #0x4d8]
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

// Context class id from AllocateContextStub. The only other non-null value
// we keep in this mapped slot is a cubit while allocating a pull snapshot.
.macro isContext reg
    ldur x10, [\reg, #-1]
    ubfx x10, x10, #12, #20
    cmp x10, #30
.endm

afterCallback:
    mov x1, x0
    ldur x9, [x29, #-0x10]
    cmp w9, w22
    b.eq awaitResult
    isContext x9
    b.ne snapshot
    ldur w10, [x9, #0xf]
    add x11, x22, #0x20
    cmp w10, w11
    b.eq messagesReturn
    add x11, x22, #0x30
    cmp w10, w11
    b.eq beginPull
    schoolMarkers beginPull, beginPull
awaitResult:
    b awaitCallback
messagesReturn:
    stur x22, [x29, #-0x10]
    str x22, [x15]
    ldr x4, [x27, #0x348]
    b invoke

directPull:
    ldur w1, [x9, #0x13]
    add x1, x1, x28, lsl #32
beginPull:
    str x22, [x15] // Tagged outgoing slot at e464d4, also on direct calls.
    stur x1, [x29, #-0x10]
    mov x1, #3
    mov x4, x22
    b invoke

.macro selectedAccount
    ldr x11, [x26, #0x78]
    ldr x11, [x11, #0x2a80]
    ldur w11, [x11, #0xb]
.endm

// Reuse forceRefresh's two real awaits and its single-domain options.
// The original receiver stays unchanged on stock announcement opens.
snapshot:
    stur w9, [x0, #0xf]
    ldur w11, [x9, #0x13]
    stur w11, [x0, #0x13]
    selectedAccount
    stur w11, [x0, #0x17]
    stur x22, [x29, #-0x10]
    mov x4, x0
    b invoke

domainReceiver:
    ldur x1, [x29, #-0x10]
    isContext x1
    b.ne 1f
    ldur w1, [x1, #0xf]
    add x1, x1, x28, lsl #32
1:  b domainContinue

validatePull:
    ldur x1, [x29, #-0x10]
    isContext x1
    b.ne callStock
    mov x9, x1
    ldur w1, [x9, #0xf]
    add x1, x1, x28, lsl #32
    selectedAccount
    ldur w12, [x9, #0x17]
    cmp w11, w12
    b.ne stale
    ldur w11, [x1, #0x13]
    ldur w12, [x9, #0x13]
    cmp w11, w12
    b.ne stale
    ldur w11, [x1, #0xf]
    ldr x12, [x26, #0x90]
    cmp w11, w12
    b.eq stale
    cmp w11, w22
    b.eq stale
    add x11, x11, x28, lsl #32
    ldur w12, [x11, #0x13]
    tbnz w12, #2, stale
callStock:
    b callReload
stale:
    b accountDone

dispatchReload:
    ldur x9, [x1, #-1]
    ubfx x9, x9, #12, #20
    mov x10, #4546
    sub x9, x9, x10
    cbnz x9, 1f
    b yearOnRefresh
1:  cmp x9, #1
    b.ne 2f
    b weekOnRefresh
2:  cmp x9, #4
    b.ne 3f
    b monthReload
3:  b announcementsReload

// Caller PCs are compared before any suspension. No other caller, even
// one passing force=true, may enter the two-await path.
.macro checkCaller pc
    ldr x9, [x29, #8]
    adrp x10, \pc
    add x10, x10, :lo12:\pc
    cmp x9, x10
.endm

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
    b.ne 1f
    add x9, x22, #0x20
    stur w9, [x5, #0x17]
1:  b withOptions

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
    ldur w11, [x10, #0xf]
    ldr x12, [x26, #0x90]
    cmp w11, w12
    b.eq abandon
    cmp w11, w22
    b.eq abandon
    add x11, x11, x28, lsl #32
    ldur w12, [x11, #0x13]
    tbnz w12, #2, abandon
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

// RefreshIndicator receives Future<void?>. Handle errors outside the
// worker too (including provider lookup), before normal whenComplete.
// At b3fdc0 only -8 is untracked. The caller no longer needs its State
// there. Keep the completion context at -0x10 and tagged argument at SP.
.section .completion,"ax"
    b classify
callRefresh:
    blr x2
    b returned
.section .payload,"ax"
classify:
    ldur x2, [x0, #7]
    stur xzr, [x29, #-8]
    add x9, x27, #0x44000
    ldr x9, [x9, #0xf58]
    ldur w10, [x0, #0x1b]
    cmp w10, w9
    b.ne 1f
    ldur w9, [x0, #0x1f]
    add x9, x9, x28, lsl #32
    ldur w10, [x9, #0xf]
    add x9, x22, #0x20
    cmp w10, w9
    b.eq 2f
    add x9, x22, #0x30
    cmp w10, w9
    b.eq 2f
    schoolMarkers 2f, 2f
    b 1f
2:  mov x9, #1
    stur x9, [x29, #-8]
1:  b callRefresh
returned:
    ldur x9, [x29, #-8]
    cbz x9, continueCompletion
    stur xzr, [x29, #-8]
    mov x1, x0
    adr x2, attachHandler
    b callRefresh
attachHandler:
    add x2, x27, #0x21000
    ldr x2, [x2, #0xd98] // FutureExtensions._ignore(Object?, [Object?])
    ldr x4, [x27, #0x208]
    b catchError
continueCompletion:
    ldur x3, [x29, #-0x10]
    b complete

// Only the second await in the manual path needs the reload Future.
// Stock event handlers still return null and Week retains synchronize:false.
reloadReturn:
    checkCaller reloaded
    csel x0, x0, x22, eq
finishReturn:
    mov x15, x29
    ldp x29, x30, [x15], #0x10
    ret

// Allocate in dependency order. A caller's consumed tagged arguments root
// the child and closure where no local spill slot is available. Recompute
// slot addresses on every return. All stages in tagged slots are Smis.
.equ plainScroll, 2
.equ contextStage, 4
.equ closureStage, 6
.equ indicatorStage, 8
.equ scaffoldStage, 10

makeContext:
    mov x9, #contextStage
    str x9, [x10]
    mov x1, #2
    b newContext

// x10 stage slot, x11 child slot, x12 callback slot, x13 marker,
// x14 captured target, x16 nonzero for the portrait Scaffold continuation.
wrapper:
    ldr x9, [x10]
    cmp x9, #plainScroll
    b.ne 1f
    ldr x3, [x11]
    initPlainScroll
    str x0, [x11]
    b makeContext
1:  cmp x9, #contextStage
    b.ne 2f
    stur w13, [x0, #0xf]
    stur w14, [x0, #0x13]
    mov x9, #closureStage
    str x9, [x10]
    b makeClosure
2:  cmp x9, #closureStage
    b.ne 3f
    str x0, [x12]
    mov x9, #indicatorStage
    str x9, [x10]
    b newIndicator
3:  ldr x1, [x11]
    ldr x3, [x12]
    initIndicator
    cbz x16, finishReturn
    str x0, [x11]
    mov x9, #scaffoldStage
    str x9, [x10]
    b scaffoldStub

makeClosure:
    mov x3, x0
    add x1, x27, #0x44000
    ldr x1, [x1, #0xf58]
    mov x2, #64
    b newClosure

.macro physics child, field
    add x9, x27, #0x39000
    ldr w9, [x9, #0x158]
    stur w9, [\child, #\field]
.endm

// Week builders capture either a BuildContext (portrait) or a cubit
// (landscape). The original closure argument is dead after context capture.
.macro week name, root, capture, portrait
.if \portrait
\name\()Entry:
    stur w2, [x1, #0x2f]
    physics x1, 0x1f
    sub x10, x29, #0x28
    returnTo \name\()Return
    b makeContext
\name\()Dispatch:
    sub x10, x29, #0x28
    ldr x9, [x10]
    cmp x9, #scaffoldStage
    b.ne 1f
    ldur x1, [x29, #-\root]
    b \name\()Body
1:  add x13, x22, #0x30
    mov x16, #1
.else
.section .\name\()Alloc,"ax"
    b \name\()AllocEntry
.section .\name\()Ret,"ax"
\name\()Return:
    b \name\()Dispatch
.section .\name\()Wrap,"ax"
    b \name\()WrapEntry
.section .payload,"ax"
\name\()AllocEntry:
    stur xzr, [x29, #-0x10]
    returnTo \name\()Return
    b allocCustomScroll
\name\()WrapEntry:
    stur x0, [x29, #-\root]
    sub x10, x29, #0x10
    returnTo \name\()Return
    b makeContext
\name\()Dispatch:
    sub x10, x29, #0x10
    ldr x9, [x10]
    cbnz x9, 1f
    ldur x1, [x29, #-8]
    b \name\()Continue
1:  add x13, x27, #0x40000
    ldr x13, [x13, #0x820]
    mov x16, #0
.endif
    sub x11, x29, #\root
    add x12, x29, #\capture
    cmp x9, #contextStage
    b.ne 2f
    ldr x14, [x12]
    ldur w14, [x14, #0x1f]
    add x14, x14, x28, lsl #32
    ldur w14, [x14, #0xf]
2:  returnTo \name\()Return
    b wrapper
.endm

week week1, 0x10, 0x48, 1
week week2, 8, 0x40, 1
week week3, 8, 0x10, 1
week weekLs1, 8, 0x48, 0
week weekLs2, 8, 0x40, 0
week weekLs3, 8, 0x10, 0

// BlocBuilder arguments are closure, BuildContext, state. The original
// return sees a heap closure. Subsequent returns see a tagged stage.
.macro builder name, page, off, displaced, plain=0
.section .\name\()Ret,"ax"
\name\()Return:
    b \name\()Dispatch
.section .\name\()Wrap,"ax"
    b \name\()WrapEntry
.section .payload,"ax"
\name\()Dispatch:
    add x10, x29, #0x20
    ldr x9, [x10]
    tbz x9, #0, 1f
.ifc \displaced,move
    mov x1, x0
.else
.ifc \displaced,axis
    ldr x1, [x27, #0x57e8]
.else
    ldur x1, [x29, #-8]
.endif
.endif
    b \name\()Continue
1:  add x11, x29, #0x10
    add x12, x29, #0x18
    add x13, x27, #\page, lsl #12
    ldr x13, [x13, #\off]
    ldr x14, [x12]
    mov x16, #0
    returnTo \name\()Return
    b wrapper
\name\()WrapEntry:
.ifc \displaced,axis
    physics x0, 0x1f
.endif
    str x0, [x29, #0x10]
    add x10, x29, #0x20
    returnTo \name\()Return
.if \plain
    mov x9, #plainScroll
    str x9, [x10]
    b newScroll
.else
    b makeContext
.endif
.endm

builder monthE, 0x5c, 0xcb8, move, 1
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
    physics x0, 0x1b
    b yearPortPopContinue
monthList:
    ldur x0, [x29, #-0x10]
    physics x0, 0x1b
    b monthListContinue

// Year portrait has an outer indicator even for the short Padding branch.
.section .yearPortEAlloc,"ax"
    b yearEmpty
.section .yearPortERet,"ax"
paddingReturn:
    b paddingDispatch
.section .yearPortEWrap,"ax"
    b wrapPadding
.section .payload,"ax"
yearEmpty:
    stur xzr, [x29, #-0x10]
    returnTo paddingReturn
    b allocPadding
paddingDispatch:
    ldur x9, [x29, #-0x10]
    cbnz x9, 1f
    mov x1, x0
    b yearPortEContinue
1:  ldur x3, [x29, #-8]
    initPlainScroll
    b finishReturn
wrapPadding:
    stur x0, [x29, #-8]
    mov x9, #plainScroll
    stur x9, [x29, #-0x10]
    returnTo paddingReturn
    b newScroll

// Construct the indicator before Screen. At c37c28 only -8 (cubit,
// then closure, then indicator) and -0x10 (title) are tracked.
.section .schoolAlloc,"ax"
    b schoolStart
.section .schoolRet,"ax"
screenReturn:
    b schoolDispatch
.section .schoolChild,"ax"
    b schoolChild
.section .payload,"ax"
schoolStart:
    mov x9, #contextStage
    stur x9, [x29, #-0x18]
    mov x1, #2
    returnTo screenReturn
    b newContext
schoolDispatch:
    returnTo screenReturn
    ldur x9, [x29, #-0x18]
    cmp x9, #contextStage
    b.ne 1f
    add x1, x27, #0x3d000
    ldr x1, [x1, #0xad8]
    stur w1, [x0, #0xf]
    ldur x1, [x29, #-8]
    stur w1, [x0, #0x13]
    mov x9, #closureStage
    stur x9, [x29, #-0x18]
    b makeClosure
1:  cmp x9, #closureStage
    b.ne 2f
    stur x0, [x29, #-8]
    mov x9, #indicatorStage
    stur x9, [x29, #-0x18]
    b newIndicator
2:  cmp x9, #indicatorStage
    b.ne 3f
    add x1, x27, #0x3d000
    ldr x1, [x1, #0xac8]
    ldur x3, [x29, #-8]
    initIndicator
    stur x0, [x29, #-8]
    stur xzr, [x29, #-0x18]
    b allocScreen
3:  stur x0, [x29, #-0x18]
    b screenContinue
schoolChild:
    ldur x2, [x29, #-8]
    ldur w9, [x2, #0x1f]
    add x9, x9, x28, lsl #32
    ldur w9, [x9, #0x1f]
    add x9, x9, x28, lsl #32
    ldur w9, [x9, #0x13]
    add x9, x9, x28, lsl #32
    stur x9, [x29, #-8]
    b screenName
