//! What Castle Busters 1.16.2 did for units with the old rig (LegacyUnitVisual and
//! UnitAnimationManager), redone for those units in the game's current UnitVisual. The scripts the
//! old rig still needs (UnitAngler, UnitArmIK, LineRendererJumpRopeAnimator, LegacySpriteSwapper)
//! are still in the game and come with the rig; the two that drove them are gone.
//!
//! This code runs inside the game's methods and has no unwind tables: a managed exception thrown
//! through it would end the process. So every Unity object is checked for life before it is used,
//! as the game's own code does. Nothing here may panic either: the panic handler calls a function
//! that does not exist, so code that could panic does not link.

#![no_std]
#![no_main]
// The hooks keep the game's method names, and everything here works on the game's raw objects.
#![allow(non_snake_case, unsafe_op_in_unsafe_fn)]

use core::ffi::c_char;
use core::ptr::null_mut;

/// The game version's addresses and field offsets, picked by GAME_VERSION.
#[allow(dead_code)]
mod game {
    include!(concat!("il2cpp-", env!("GAME_VERSION"), ".rs"));
}
use game::*;

/// A managed object, or any other pointer the game hands out.
type Obj = *mut u8;

/// Managed methods take their MethodInfo last. These ignore it.
const NO_METHOD: Obj = null_mut();

#[repr(C)]
#[derive(Clone, Copy)]
struct Vector2 {
    x: f32,
    y: f32,
}

unsafe extern "C" {
    fn il2cpp_domain_get() -> Obj;
    fn il2cpp_domain_assembly_open(domain: Obj, name: *const c_char) -> Obj;
    fn il2cpp_assembly_get_image(assembly: Obj) -> Obj;
    fn il2cpp_class_from_name(image: Obj, namespace: *const c_char, name: *const c_char) -> Obj;
    fn il2cpp_class_get_type(class: Obj) -> Obj;
    fn il2cpp_type_get_object(ty: Obj) -> Obj;
    fn il2cpp_runtime_class_init(class: Obj);
    fn il2cpp_string_new(s: *const c_char) -> Obj;

    fn Component_get_transform(this: Obj, mi: Obj) -> Obj;
    fn Component_get_gameObject(this: Obj, mi: Obj) -> Obj;
    fn Component_GetComponentInChildren(this: Obj, ty: Obj, include_inactive: bool, mi: Obj) -> Obj;
    fn GameObject_GetComponentsInternal(
        this: Obj, ty: Obj, use_search_type_as_array_return_type: bool, recursive: bool,
        include_inactive: bool, reverse: bool, result_list: Obj, mi: Obj,
    ) -> Obj;
    fn GameObject_SetActive(this: Obj, value: bool, mi: Obj);
    fn Behaviour_set_enabled(this: Obj, value: bool, mi: Obj);
    fn Transform_get_parent(this: Obj, mi: Obj) -> Obj;
    fn Transform_Find(this: Obj, name: Obj, mi: Obj) -> Obj;
    fn Animator_SetInteger(this: Obj, id: i32, value: i32, mi: Obj);
    fn Animator_SetTrigger(this: Obj, id: i32, mi: Obj);
    fn Random_Range(min_inclusive: i32, max_exclusive: i32, mi: Obj) -> i32;
    fn UnitArmIK_EnableIK(this: Obj, instant: bool, mi: Obj);
    fn UnitArmIK_DisableIK(this: Obj, mi: Obj);
    fn Rope_StartAnimation(this: Obj, start_offset: f32, mi: Obj);
    fn Rope_StopAnimation(this: Obj, mi: Obj);
    fn Angler_ShowAiming(this: Obj, side: i32, is_valid_aim_range: bool, degree: f32, mi: Obj);
    fn Angler_ShowAimingFromDirection(this: Obj, side: i32, firing_dir: Vector2, mi: Obj);
    fn Angler_RelaxToIdle(this: Obj, mi: Obj);
    fn Projectile_AimCancelOnReturn(mi: Obj) -> bool;
    fn Swapper_SetAlternative(this: Obj, active: bool, mi: Obj);

    // The game's own UnitVisual methods, past their hook (see the stubs below).
    fn orig_Init(visual: Obj, agent: Obj, mi: Obj);
    fn orig_StartTraining(visual: Obj, mi: Obj);
    fn orig_StopTraining(visual: Obj, mi: Obj);
    fn orig_StartIdle(visual: Obj, mi: Obj);
    fn orig_StartInAirAnimation(visual: Obj, mi: Obj);
}

// Entry stubs. Each hooked UnitVisual method starts with a branch to its stub. The stub keeps the
// argument registers, asks is_legacy() whether the unit wears a 1.16.2 rig, and continues either in
// legacy_<method> or in the game's own method (build.rs writes how, and the table the patch reads).
// Units with the current design run the game's code unchanged.
core::arch::global_asm!(
    r"
.macro stub name
    .p2align 2
hook_\name:
    stp x29, x30, [sp, #-0xa0]!
    mov x29, sp
    stp x0, x1, [sp, #0x10]
    stp x2, x3, [sp, #0x20]
    stp x4, x5, [sp, #0x30]
    stp x6, x7, [sp, #0x40]
    stp d0, d1, [sp, #0x50]
    stp d2, d3, [sp, #0x60]
    stp d4, d5, [sp, #0x70]
    stp d6, d7, [sp, #0x80]
    str x8, [sp, #0x90]
    bl is_legacy
    mov w9, w0
    ldp x0, x1, [sp, #0x10]
    ldp x2, x3, [sp, #0x20]
    ldp x4, x5, [sp, #0x30]
    ldp x6, x7, [sp, #0x40]
    ldp d0, d1, [sp, #0x50]
    ldp d2, d3, [sp, #0x60]
    ldp d4, d5, [sp, #0x70]
    ldp d6, d7, [sp, #0x80]
    ldr x8, [sp, #0x90]
    ldp x29, x30, [sp], #0xa0
    cbnz w9, legacy_\name
    .global orig_\name
orig_\name:
.endm
",
    include_str!(concat!(env!("OUT_DIR"), "/hooks.s")),
);

#[panic_handler]
fn panic(_: &core::panic::PanicInfo) -> ! {
    unsafe extern "C" {
        fn hooks_must_not_panic() -> !;
    }
    unsafe { hooks_must_not_panic() }
}

/// UnitVisual's kind byte: which code the unit takes, decided once.
const CURRENT_DESIGN: u8 = 1;
const OLD_DESIGN: u8 = 2;

/// States of the 1.16.2 animator controller (UnitAnimationManager), as StateIndex.
const STATE_IDLE: i32 = 20;
const STATE_TRAINING: i32 = 10;
const STATE_IN_AIR: i32 = 11;
const STATE_MVP_CHEER: i32 = 50;
/// The cheers are states 0 to 3.
const CHEERS: i32 = 4;

/// The 1.16.2 controller's parameters, as Animator.StringToHash (CRC-32) of their names.
const STATE_INDEX: i32 = 0xC729_B208_u32 as i32; // "StateIndex"
const CHANGE_STATE: i32 = 0xDA3C_4B88_u32 as i32; // "ChangeState"
const ON_SELECT: i32 = 0xB38A_76C5_u32 as i32; // "OnSelect"
const SHOOT: i32 = 0xB185_D3BA_u32 as i32; // "Shoot"

/// The cannon, which training puts away: every 1.16.2 rig has it at this path under the gun holder.
const CANNON: &core::ffi::CStr = c"WreckingBaller Gun Variant (1)/Cannon";

unsafe fn field<T: Copy>(object: Obj, offset: usize) -> T {
    object.add(offset).cast::<T>().read()
}

unsafe fn set_field<T>(object: Obj, offset: usize, value: T) {
    object.add(offset).cast::<T>().write(value)
}

/// A pointer the game returned, if it returned one.
fn some(pointer: Obj) -> Option<Obj> {
    (!pointer.is_null()).then_some(pointer)
}

/// A Unity object that still exists: a destroyed one keeps its managed object, without a native one.
unsafe fn alive(object: Obj) -> Option<Obj> {
    (!object.is_null() && field::<usize>(object, OBJECT_CACHED_PTR) != 0).then_some(object)
}

#[derive(Clone, Copy)]
enum Class {
    Angler,
    ArmIk,
    JumpRope,
    SpriteSwapper,
    ProjectileController,
    SpriteRenderer,
}

/// Looked up on each use: the code has nowhere to keep it, and these calls are cheap. Always
/// inlined, so each use names its class directly and no table of names (absolute pointers) is made.
#[inline(always)]
unsafe fn class(class: Class) -> Option<Obj> {
    let game = c"CastleClashers.Game";
    let (assembly, namespace, name) = match class {
        Class::Angler => (game, c"", c"UnitAngler"),
        Class::ArmIk => (game, c"", c"UnitArmIK"),
        Class::JumpRope => (game, c"", c"LineRendererJumpRopeAnimator"),
        Class::SpriteSwapper => (game, c"CastleClashers.Core", c"LegacySpriteSwapper"),
        Class::ProjectileController => (game, c"", c"ProjectileController"),
        Class::SpriteRenderer => (c"UnityEngine.CoreModule", c"UnityEngine", c"SpriteRenderer"),
    };
    let assembly = some(il2cpp_domain_assembly_open(il2cpp_domain_get(), assembly.as_ptr()))?;
    some(il2cpp_class_from_name(il2cpp_assembly_get_image(assembly), namespace.as_ptr(), name.as_ptr()))
}

#[inline(always)]
unsafe fn type_of(of: Class) -> Option<Obj> {
    some(il2cpp_type_get_object(il2cpp_class_get_type(class(of)?)))
}

/// The unit's one component of a kind, switched off or not.
#[inline(always)]
unsafe fn find(visual: Obj, of: Class) -> Option<Obj> {
    let ty = type_of(of)?;
    alive(Component_GetComponentInChildren(alive(visual)?, ty, true, NO_METHOD))
}

/// Whether the unit wears a 1.16.2 rig: only those have a UnitAngler. Asked once per unit.
#[unsafe(no_mangle)]
unsafe extern "C" fn is_legacy(visual: Obj) -> bool {
    if visual.is_null() {
        return false;
    }
    if field::<u8>(visual, UV_KIND) == 0 {
        let kind = if find(visual, Class::Angler).is_some() { OLD_DESIGN } else { CURRENT_DESIGN };
        set_field(visual, UV_KIND, kind);
    }
    field::<u8>(visual, UV_KIND) == OLD_DESIGN
}

unsafe fn animator(visual: Obj) -> Option<Obj> {
    alive(field(visual, UV_ANIMATOR))
}

unsafe fn set_active(component: Obj, active: bool) {
    if let Some(object) = alive(Component_get_gameObject(component, NO_METHOD)) {
        GameObject_SetActive(object, active, NO_METHOD);
    }
}

/// UnitAnimationManager: the 1.16.2 controller picks its state from StateIndex on ChangeState.
unsafe fn change_state(visual: Obj, state: i32) {
    if let Some(animator) = animator(visual) {
        Animator_SetInteger(animator, STATE_INDEX, state, NO_METHOD);
        Animator_SetTrigger(animator, CHANGE_STATE, NO_METHOD);
    }
}

unsafe fn enable_ik(visual: Obj, instant: bool) {
    if let Some(ik) = find(visual, Class::ArmIk) {
        UnitArmIK_EnableIK(ik, instant, NO_METHOD);
    }
}

unsafe fn disable_ik(visual: Obj) {
    if let Some(ik) = find(visual, Class::ArmIk) {
        UnitArmIK_DisableIK(ik, NO_METHOD);
    }
}

unsafe fn idle(visual: Obj) {
    change_state(visual, STATE_IDLE);
    enable_ik(visual, false);
}

unsafe fn set_cannon_active(visual: Obj, active: bool) -> Option<()> {
    let holder = alive(field(find(visual, Class::Angler)?, ANGLER_GUN_HOLDER))?;
    let cannon = alive(Transform_Find(holder, il2cpp_string_new(CANNON.as_ptr()), NO_METHOD))?;
    set_active(cannon, active);
    Some(())
}

#[unsafe(no_mangle)]
unsafe extern "C" fn legacy_Init(visual: Obj, agent: Obj, mi: Obj) {
    orig_Init(visual, agent, mi);
    if field::<u8>(visual, UV_ANIMATION_STARTED) != 0 {
        return;
    }
    set_field(visual, UV_ANIMATION_STARTED, 1u8);
    idle(visual);
    enable_ik(visual, true);
}

/// The game's parameters mean nothing to the 1.16.2 controller.
#[unsafe(no_mangle)]
extern "C" fn legacy_SetState() {}

#[unsafe(no_mangle)]
extern "C" fn legacy_TriggerState() {}

#[unsafe(no_mangle)]
unsafe extern "C" fn legacy_OnSelect(visual: Obj, _instant_weapon: bool, _: Obj) {
    if let Some(animator) = animator(visual) {
        Animator_SetTrigger(animator, ON_SELECT, NO_METHOD);
    }
}

#[unsafe(no_mangle)]
unsafe extern "C" fn legacy_OnShoot(visual: Obj, _: Obj) {
    if let Some(animator) = animator(visual) {
        Animator_SetTrigger(animator, SHOOT, NO_METHOD);
    }
}

#[unsafe(no_mangle)]
unsafe extern "C" fn legacy_StartCheer(visual: Obj, _: Obj) {
    disable_ik(visual);
    let cheer = Random_Range(0, CHEERS, NO_METHOD);
    change_state(visual, cheer);
    // As in 1.16.2, cheer 1 plays without arm IK.
    if cheer != 1 {
        enable_ik(visual, false);
    }
}

#[unsafe(no_mangle)]
unsafe extern "C" fn legacy_StartMVPCheer(visual: Obj, _: Obj) {
    disable_ik(visual);
    change_state(visual, STATE_MVP_CHEER);
}

/// The game's own part does the camera and the sweat.
#[unsafe(no_mangle)]
unsafe extern "C" fn legacy_StartTraining(visual: Obj, mi: Obj) {
    orig_StartTraining(visual, mi);
    change_state(visual, STATE_TRAINING);
    if let Some(rope) = find(visual, Class::JumpRope) {
        set_active(rope, true);
        Rope_StartAnimation(rope, field(rope, ROPE_DEBUG_START_OFFSET), NO_METHOD);
    }
    set_cannon_active(visual, false);
    disable_ik(visual);
}

/// The game's own part does the camera and the sweat, and goes idle.
#[unsafe(no_mangle)]
unsafe extern "C" fn legacy_StopTraining(visual: Obj, mi: Obj) {
    orig_StopTraining(visual, mi);
    if let Some(rope) = find(visual, Class::JumpRope) {
        set_active(rope, false);
        Rope_StopAnimation(rope, NO_METHOD);
    }
    set_cannon_active(visual, true);
}

#[unsafe(no_mangle)]
unsafe extern "C" fn legacy_StartIdle(visual: Obj, mi: Obj) {
    orig_StartIdle(visual, mi);
    idle(visual);
}

#[unsafe(no_mangle)]
unsafe extern "C" fn legacy_StartInAirAnimation(visual: Obj, mi: Obj) {
    orig_StartInAirAnimation(visual, mi);
    change_state(visual, STATE_IN_AIR);
    enable_ik(visual, false);
}

#[unsafe(no_mangle)]
unsafe extern "C" fn legacy_DisableVisual(visual: Obj, _: Obj) {
    if let Some(animator) = animator(visual) {
        Behaviour_set_enabled(animator, false, NO_METHOD);
    }
    disable_ik(visual);
}

/// 1.16.2 showed nothing on the unit for abilities.
#[unsafe(no_mangle)]
extern "C" fn legacy_OnAbilityTrigger() {}

/// The rig's sprites, which fly apart when the unit dies. The rig's root holds the Animator's object.
#[unsafe(no_mangle)]
unsafe extern "C" fn legacy_GetExplosionParts(visual: Obj, _: Obj) -> Obj {
    explosion_parts(visual).unwrap_or(null_mut())
}

unsafe fn explosion_parts(visual: Obj) -> Option<Obj> {
    let hips = alive(Component_get_transform(animator(visual)?, NO_METHOD))?;
    let root = alive(Transform_get_parent(hips, NO_METHOD))?;
    let object = alive(Component_get_gameObject(root, NO_METHOD))?;
    let ty = type_of(Class::SpriteRenderer)?;
    Some(GameObject_GetComponentsInternal(object, ty, true, true, false, false, null_mut(), NO_METHOD))
}

/// No death animation: the unit explodes (GetExplosionParts).
#[unsafe(no_mangle)]
extern "C" fn legacy_TryPlayDeath() -> bool {
    false
}

#[unsafe(no_mangle)]
unsafe extern "C" fn legacy_ShowAiming(visual: Obj, side: i32, is_valid_aim_range: bool, degree: f32, _: Obj) {
    if let Some(angler) = find(visual, Class::Angler) {
        Angler_ShowAiming(angler, side, is_valid_aim_range, degree, NO_METHOD);
    }
}

#[unsafe(no_mangle)]
unsafe extern "C" fn legacy_ShowAimingFromDirection(visual: Obj, side: i32, firing_dir: Vector2, _: Obj) {
    if let Some(angler) = find(visual, Class::Angler) {
        Angler_ShowAimingFromDirection(angler, side, firing_dir, NO_METHOD);
    }
}

#[unsafe(no_mangle)]
unsafe extern "C" fn legacy_StopAiming(visual: Obj, _: Obj) {
    let Some(angler) = find(visual, Class::Angler) else { return };
    let projectile_controller = class(Class::ProjectileController);
    if let Some(class) = projectile_controller {
        il2cpp_runtime_class_init(class);
    }
    if projectile_controller.is_some() && Projectile_AimCancelOnReturn(NO_METHOD) {
        Angler_RelaxToIdle(angler, NO_METHOD);
    } else {
        set_field(angler, ANGLER_STOP_ANGLING, true);
    }
}

/// Wolfie's other form: 1.16.2 swapped sprites instead of models. ModelIndex as the game sets it.
#[unsafe(no_mangle)]
unsafe extern "C" fn legacy_SetAlternativeModel(visual: Obj, index: i32, _: Obj) {
    let models: Obj = field(visual, UV_ALTERNATE_MODELS);
    let count = if models.is_null() { 0 } else { field::<i64>(models, ARRAY_LENGTH) };
    let alternative = index >= 1 && i64::from(index) <= count;
    set_field(visual, UV_MODEL_INDEX, if alternative { index } else { 0 });

    let Some(swappers) = sprite_swappers(visual) else { return };
    for i in 0..field::<i64>(swappers, ARRAY_LENGTH) {
        if let Some(swapper) = alive(field(swappers, ARRAY_DATA + 8 * i as usize)) {
            Swapper_SetAlternative(swapper, alternative, NO_METHOD);
        }
    }
}

/// The swappers of the unit's parts that are switched on.
unsafe fn sprite_swappers(visual: Obj) -> Option<Obj> {
    let ty = type_of(Class::SpriteSwapper)?;
    let object = alive(Component_get_gameObject(alive(visual)?, NO_METHOD))?;
    some(GameObject_GetComponentsInternal(object, ty, true, true, false, false, null_mut(), NO_METHOD))
}
