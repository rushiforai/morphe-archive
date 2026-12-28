// Multiplies the damage dealt to the opponent and the healing of the player in duels. Preprocessed for each architecture.
// Placed inside btGeneric6DofConstraint::setAxis, which nothing refers to.
// damage: max(damage * multiplier, min(damage, -health)), at least the original, otherwise at most the health left.
// healing: min(healing * multiplier, max(healing, maximum - health)), at least the original, otherwise up to the maximum.
// The last four bytes are the multiplier chosen in Morphe, as a float.
    .globl hit, heal, tick
#ifdef __aarch64__
// CombatEncounterProgress::chooseCombatAbility helper, when the player acts on the opponent.
// s0 damage (negative), s2 zero, x4 opponent's health.
hit:
    fcsel s0, s2, s0, gt            // original instruction
    ldr s1, [x4]
damage:                             // s0 damage, s1 health
    ldr s2, multiplier
    fmul s2, s0, s2
    fneg s3, s1
    fminnm s3, s0, s3
    fmaxnm s0, s2, s3
    ret
// The same helper, when the player acts on themself. s0 healing, x4 player's health, x20 + 0x28 the fight.
// x8 is where the game stores the attribute bonus next, from s1.
heal:
    fcsel s0, s2, s0, mi            // original instruction
    stp x29, x30, [sp, #-48]!
    stp x8, x9, [sp, #16]
    str s1, [sp, #32]
    ldr s1, [x4]
    ldr x0, [x20, #0x28]
    bl healing
    ldr s1, [sp, #32]
    ldp x8, x9, [sp, #16]
    ldp x29, x30, [sp], #48
    ret
healing:                            // s0 healing, s1 health, x0 the fight
    stp x29, x30, [sp, #-32]!
    stp s0, s1, [sp, #16]
    bl getPlayerMaxHealth
    ldp s2, s1, [sp, #16]
    fsub s0, s0, s1
    fmaxnm s0, s0, s2
    ldr s3, multiplier
    fmul s2, s2, s3
    fminnm s0, s0, s2
    ldp x29, x30, [sp], #32
    ret
// CombatEncounterProgress::procStatusEffects helper. s0 effect, s1 health, x20 where that health is, x23 the fight; x8 is in use.
// The amount is left in a free stack slot for the turn's record, which the screen shows.
tick:
    stp x29, x30, [sp, #-48]!
    stp x8, x9, [sp, #16]
    str s1, [sp, #32]
    add x9, x23, #0x15c             // the opponent's health
    cmp x20, x9
    b.eq 1f
    fcmp s0, #0.0
    b.le 2f
    mov x0, x23
    bl healing
    b 2f
1:  fcmp s0, #0.0
    b.pl 2f
    bl damage
2:  ldr s1, [sp, #32]
    ldp x8, x9, [sp, #16]
    ldp x29, x30, [sp], #48
    str s0, [sp]
    fadd s0, s0, s1                 // original instruction
    ret
#else
hit:
    movss %xmm2, 0x10(%rax)         // original instruction
    minss %xmm1, %xmm0
    movss (%r8), %xmm2
damage:                             // xmm0 damage, xmm2 health
    xorps %xmm3, %xmm3
    subss %xmm2, %xmm3
    minss %xmm0, %xmm3
    mulss multiplier(%rip), %xmm0
    maxss %xmm3, %xmm0
    ret
heal:
    movss %xmm2, 0x10(%rax)         // original instruction
    maxss %xmm1, %xmm0
    movss (%r8), %xmm2
    mov 0x28(%rbx), %rdi
    sub $8, %rsp
    call healing
    add $8, %rsp
    xorps %xmm1, %xmm1
    ret
healing:                            // xmm0 healing, xmm2 health, rdi the fight
    sub $24, %rsp
    movss %xmm0, 8(%rsp)
    movss %xmm2, 12(%rsp)
    call getPlayerMaxHealth
    subss 12(%rsp), %xmm0
    movss 8(%rsp), %xmm1
    maxss %xmm1, %xmm0
    mulss multiplier(%rip), %xmm1
    minss %xmm1, %xmm0
    add $24, %rsp
    ret
tick:
    push %rdi
    push %rsi
    sub $8, %rsp
    movss (%r14), %xmm2
    xorps %xmm1, %xmm1
    lea 0x15c(%rdi), %rax
    cmp %rax, %r14
    je 1f
    ucomiss %xmm1, %xmm0
    jbe 2f
    call healing
    jmp 2f
1:  ucomiss %xmm0, %xmm1
    jbe 2f
    call damage
2:  add $8, %rsp
    pop %rsi
    pop %rdi
    movss %xmm0, -0x40(%rbp)
    addss (%r14), %xmm0             // original instruction
    ret
#endif
    .balign 4
multiplier: .float 10
