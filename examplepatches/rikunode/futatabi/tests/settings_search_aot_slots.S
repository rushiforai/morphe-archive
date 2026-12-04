.global search_slots
search_slots:
 // r2 = GrowableList; leaf preserves original BL return address.
 ldur w17,[x2,#0xb]
 cmp w17,#46
 b.eq 1f
 cmp w17,#54
 b.ne done
1:
 ldur w16,[x2,#0xf]
 add x16,x16,x28,lsl #32
 ldur w25,[x16,#0xb]
 add w17,w17,#4
 cmp w25,w17
 b.lo done
 sub w17,w17,#6
 lsl w17,w17,#1
 add x16,x16,#0xf
2:
 ldr w25,[x16,x17]
 add x17,x17,#8
 str w25,[x16,x17]
 subs x17,x17,#12
 b.ge 2b
 add x25,x27,#0x29,lsl #12
 ldr x25,[x25,#0x898]
 str w25,[x16]
 str w25,[x16,#4]
 ldur w17,[x2,#0xb]
 add w17,w17,#4
 stur w17,[x2,#0xb]
done:
 b list_ctor
