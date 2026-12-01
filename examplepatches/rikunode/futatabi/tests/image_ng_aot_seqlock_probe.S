.text
.global wrapper
// Test-only wrapper. THUMB variant only (actual img catalog gate). The decision table has a sequence,
// count and 2048 fixed 24-byte rows. Test counters are after the table.
// probe clobbers x0-x13 only; no GC calls or heap mutation.
wrapper:
 tbnz x0,#4,done
 adrp x17,table
 add x17,x17,:lo12:table
 add x16,x17,#0xc,lsl #12
 add x16,x16,#8
visit:
 ldaxr w9,[x16]
 add w9,w9,#1
 stlxr w10,w9,[x16]
 cbnz w10,visit
 ldar w14,[x17]
 cbz w14,visible
 tbnz w14,#0,visible
 ldr w2,[x17,#4]
 add x1,x17,#8
 ldr x0,[x29,#0x10]
 mov w3,#1
 mov w4,#1
 bl probe
 cbnz w0,visible
 dmb ishld
 ldar w9,[x17]
 cmp w9,w14
 b.ne visible
 add x16,x17,#0xc,lsl #12
 add x16,x16,#12
match:
 ldaxr w9,[x16]
 add w9,w9,#1
 stlxr w10,w9,[x16]
 cbnz w10,match
 add x0,x22,#0x30
 b done
visible:
 add x0,x22,#0x20
done:
 mov x15,x29
 b continuation
