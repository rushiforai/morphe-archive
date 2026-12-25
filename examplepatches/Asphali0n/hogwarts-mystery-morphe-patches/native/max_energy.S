// Replaces the start of Bpc::EnergyPool::calculateNewMax, the only routine that computes the maximum.
// Stores the chosen maximum in the same checked form as the game: value, value ^ key, key (random, never zero).
// The last four bytes are the maximum. The patch overwrites them with the number chosen in Morphe.
#ifdef __aarch64__
        stp x19, x30, [sp, #-16]!
        mov x19, x0
        bl arc4random
        mov w9, w0
        add x9, x9, #1
        ldr w8, MAXIMUM
        eor x10, x9, x8
        stp x8, x10, [x19, #0x40]
        str x9, [x19, #0x50]
        ldp x19, x30, [sp], #16
        ret
#else
        pushq %rbx
        movq %rdi, %rbx
        call arc4random
        movl %eax, %eax
        incq %rax
        movl MAXIMUM(%rip), %ecx
        movq %rax, 0x50(%rbx)
        xorq %rcx, %rax
        movq %rcx, 0x40(%rbx)
        movq %rax, 0x48(%rbx)
        popq %rbx
        ret
        .balign 4, 0xcc
#endif
MAXIMUM: .long 0x55aa55aa
