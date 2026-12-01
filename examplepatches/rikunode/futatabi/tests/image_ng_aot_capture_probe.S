.text
.global thumb_capture, cat_capture, menu_capture
// No Dart calls, heap writes or native allocations. The displaced instructions
// and live widget register are restored before returning to the stock code.
// UI isolate writes only board ordinal, variant and numeric image identity.
thumb_capture:
 mov x17,x0
 mov w14,#1
 b image_capture
.org 0x20
cat_capture:
 mov x17,x0
 mov w14,#0
 b image_capture
.org 0x40
menu_capture:
 adrp x16,events
 add x16,x16,:lo12:events
 add x16,x16,#8
 stlr wzr,[x16]
 ldur x0,[x29,#-8]
 tbz x0,#0,menu_done
 ldur w5,[x0,#-1]
 ubfx w5,w5,#12,#20
 cmp w5,#3834
 b.ne menu_done
 ldur w0,[x0,#0xb]
 tbz w0,#0,menu_done
 add x0,x0,x28,lsl #32
 mov w14,#2
 bl record
menu_done:
 mov x1,#4
 b menu_cont
.org 0x90
image_capture:
 tbz x0,#0,image_done
 ldur w5,[x0,#-1]
 ubfx w5,w5,#12,#20
 cmp w5,#3835
 b.ne image_done
 ldur w0,[x0,#0xb]
 tbz w0,#0,image_done
 add x0,x0,x28,lsl #32
 bl record
image_done:
 mov x0,x17
 ldur w1,[x0,#0xb]
 cbz w14,cat_cont_jump
 b thumb_cont
cat_cont_jump:
 b cat_cont
.org 0x100
record:
 tbz x0,#0,done
 ldur w5,[x0,#-1]
 ubfx w5,w5,#12,#20
 cmp w5,#1168
 b.ne done
 ldur w5,[x0,#0xb]
 tbz w5,#0,done
 add x5,x5,x28,lsl #32
 ldur w6,[x5,#-1]
 ubfx w6,w6,#12,#20
 cmp w6,#1205
 b.ne done
 ldur w5,[x5,#0xb]
 tbz w5,#0,done
 add x5,x5,x28,lsl #32
 ldur w6,[x5,#-1]
 ubfx w6,w6,#12,#20
 sub w6,w6,#94
 cmp w6,#1
 b.hi done
 ldur w7,[x5,#7]
 tbnz w7,#0,done
 lsr w7,w7,#1
 add x5,x5,#15
 adr x8,bases
base_next:
 ldrb w9,[x8],#1
 cbz w9,done
 ldrb w10,[x8],#1
 cmp w7,w9
 b.ne base_skip
 mov w11,#0
base_cmp:
 ldrb w12,[x8,w11,uxtw]
 cbnz w6,base_wide
 ldrb w13,[x5,w11,uxtw]
 b base_char
base_wide:
 ldrh w13,[x5,w11,uxtw #1]
base_char:
 cmp w12,w13
 b.ne base_skip
 add w11,w11,#1
 cmp w11,w9
 b.lo base_cmp
 b base_found
base_skip:
 add x8,x8,x9
 b base_next
base_found:
 ldur w5,[x0,#0x1b]
 tbz w5,#0,done
 add x5,x5,x28,lsl #32
 ldur w6,[x5,#-1]
 ubfx w6,w6,#12,#20
 sub w6,w6,#94
 cmp w6,#1
 b.hi done
 ldur w7,[x5,#7]
 tbnz w7,#0,done
 lsr w7,w7,#1
 cmp w7,#10
 b.lo done
 cmp w7,#20
 b.hi done
 add x5,x5,#15
 mov w11,#0
validate_digit:
 cbnz w6,digit_wide
 ldrb w13,[x5,w11,uxtw]
 b digit_check
digit_wide:
 ldrh w13,[x5,w11,uxtw #1]
digit_check:
 sub w13,w13,#48
 cmp w13,#9
 b.hi done
 add w11,w11,#1
 cmp w11,w7
 b.lo validate_digit
 // Event records are 28 bytes: seqlock (4) and key row (24).
 // One global sequence orders image observations and the menu event.
 adrp x16,events
 add x16,x16,:lo12:events
next_seq:
 ldaxr w11,[x16]
 mov w9,#0x7ffffffe
 cmp w11,w9
 b.hs clear_exclusive
 add w11,w11,#1
 stlxr w9,w11,[x16]
 cbnz w9,next_seq
 cmp w14,#2
 b.eq menu_slot
 and w9,w11,#511
 mov w12,#28
 madd x8,x9,x12,x16
 add x8,x8,#0x60
 b write_slot
menu_slot:
 add x8,x16,#8
write_slot:
 lsl w11,w11,#1
 orr w9,w11,#1
 stlr w9,[x8]
 dmb ish
 strb w10,[x8,#4]
 strb w14,[x8,#5]
 strb w7,[x8,#6]
 add x12,x8,#7
 mov w9,#0
copy_digit:
 cbnz w6,copy_wide
 ldrb w13,[x5,w9,uxtw]
 b copy_char
copy_wide:
 ldrh w13,[x5,w9,uxtw #1]
copy_char:
 strb w13,[x12,w9,uxtw]
 add w9,w9,#1
 cmp w9,w7
 b.lo copy_digit
 stlr w11,[x8]
 b done
clear_exclusive:
 clrex
done:
 ret
bases:
 .byte 24,1
 .ascii "https://img.2chan.net/b/"
 .byte 23,1
 .ascii "http://img.2chan.net/b/"
 .byte 24,2
 .ascii "https://may.2chan.net/b/"
 .byte 23,2
 .ascii "http://may.2chan.net/b/"
 .byte 26,3
 .ascii "https://jun.2chan.net/jun/"
 .byte 25,3
 .ascii "http://jun.2chan.net/jun/"
 .byte 30,4
 .ascii "http://127.0.0.1:18765/aimoge/"
 .byte 32,5
 .ascii "http://127.0.0.1:18765/animanch/"
 .byte 30,6
 .ascii "http://127.0.0.1:18765/mebuki/"
 .byte 0
