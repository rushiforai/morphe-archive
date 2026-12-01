.text
.global menu_slot, settings_slot
// Reserve two 30dp spacers per native row; preserve stock list order.
menu_slot:
 ldur w16,[x2,#0x23]
 stur w16,[x2,#0x33]
 ldur w16,[x2,#0x1f]
 stur w16,[x2,#0x2f]
 add x16,x27,#0x29,lsl #12
 ldr x16,[x16,#0x898]
 stur w16,[x2,#0x1f]
 stur w16,[x2,#0x23]
 stur w16,[x2,#0x27]
 stur w16,[x2,#0x2b]
 ldr x1,[x27,#0x6480]
 b menu_return
.org 0x320
settings_slot:
 ldur x1,[x29,#-0x40]
 ldur w16,[x1,#0x3b]
 stur w16,[x1,#0x43]
 ldur w16,[x1,#0x37]
 stur w16,[x1,#0x3f]
 ldur w16,[x1,#0x33]
 stur w16,[x1,#0x3b]
 ldur w16,[x1,#0x2f]
 stur w16,[x1,#0x37]
 ldur w16,[x1,#0x2b]
 stur w16,[x1,#0x33]
 ldur w16,[x1,#0x27]
 stur w16,[x1,#0x2f]
 add x16,x27,#0x29,lsl #12
 ldr x16,[x16,#0x898]
 stur w16,[x1,#0x27]
 stur w16,[x1,#0x2b]
 ldr x1,[x27,#0x6480]
 b settings_return
