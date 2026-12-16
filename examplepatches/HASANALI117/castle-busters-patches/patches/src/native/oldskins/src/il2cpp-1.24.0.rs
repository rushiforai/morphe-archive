// Castle Busters 1.24.0, lib/arm64-v8a/libil2cpp.so: where the hooks go and what they call.
// Addresses are virtual addresses in the library. Field offsets are from the game's metadata.
// build.rs and main.rs both include this file; GAME_VERSION picks it.

/// The hooks' segment, above every other segment of the library.
pub const BLOB_BASE: u64 = 0x0B77_4000;

/// UnitVisual methods to hook: name, entry address and the instruction there, which the patch checks.
pub const HOOKS: &[(&str, u64, u32)] = &[
    ("Init", 0x052D_9708, 0xA9BF_4FFE),
    ("SetState", 0x052D_9D54, 0x3944_8408),
    ("TriggerState", 0x052D_9DAC, 0x3944_8408),
    ("OnSelect", 0x052D_9DD0, 0xA9BE_57FE),
    ("OnShoot", 0x052D_9EC4, 0xA9BE_57FE),
    ("StartCheer", 0x052D_9F24, 0xA9BE_57FE),
    ("StartMVPCheer", 0x052D_9F90, 0x17FF_FFE5), // b StartCheer
    ("StartTraining", 0x052D_9F94, 0xF81D_0FFE),
    ("StopTraining", 0x052D_A1A8, 0xF81D_0FFE),
    ("StartIdle", 0x052D_A264, 0xA9BE_57FE),
    ("StartInAirAnimation", 0x052D_A2DC, 0x5280_0021),
    ("DisableVisual", 0x052D_A2E4, 0xD65F_03C0),
    ("OnAbilityTrigger", 0x052D_A2E8, 0xD102_43FF),
    ("GetExplosionParts", 0x052D_AC88, 0xAA1F_03E0),
    ("TryPlayDeath", 0x052D_AC90, 0xA9BE_57FE),
    ("ShowAiming", 0x052D_B184, 0xF940_3400),
    ("ShowAimingFromDirection", 0x052D_B1A0, 0xF940_3400),
    ("StopAiming", 0x052D_B1B8, 0xF940_3400),
    ("SetAlternativeModel", 0x052D_B1D0, 0xA9BB_6FFE),
];

/// Functions the hooks call.
pub const FUNCTIONS: &[(&str, u64)] = &[
    ("il2cpp_domain_get", 0x04AC_8CD0),
    ("il2cpp_domain_assembly_open", 0x04AC_8CD4),
    ("il2cpp_assembly_get_image", 0x04AC_87D4),
    ("il2cpp_class_from_name", 0x04AC_880C),
    ("il2cpp_class_get_type", 0x04AC_88B4),
    ("il2cpp_type_get_object", 0x04AC_9180),
    ("il2cpp_runtime_class_init", 0x04AC_90F8),
    ("il2cpp_string_new", 0x04AC_9110),
    ("Component_get_transform", 0x09E2_63A4),
    ("Component_get_gameObject", 0x09E2_6474),
    ("Component_GetComponentInChildren", 0x09E2_67A4), // (Type, bool includeInactive)
    ("GameObject_GetComponentsInternal", 0x09E2_9840),
    ("GameObject_SetActive", 0x09E2_AF18),
    ("Behaviour_set_enabled", 0x09E2_5B98),
    ("Transform_get_parent", 0x09E3_BFB0),
    ("Transform_Find", 0x09E3_FEE4),
    ("Animator_SetInteger", 0x09D8_C900), // (int id, int value)
    ("Animator_SetTrigger", 0x09D8_CB34), // (int id)
    ("Random_Range", 0x09E1_FA30),        // (int, int)
    ("UnitArmIK_EnableIK", 0x0507_4D38),
    ("UnitArmIK_DisableIK", 0x0507_4E84),
    ("Rope_StartAnimation", 0x0507_2BC8), // (float startOffset)
    ("Rope_StopAnimation", 0x0507_2CDC),
    ("Angler_ShowAiming", 0x0500_A6EC),
    ("Angler_ShowAimingFromDirection", 0x0500_AFD0),
    ("Angler_RelaxToIdle", 0x0500_B08C),
    ("Projectile_AimCancelOnReturn", 0x04F5_ECF0), // static bool get_AimCancelOnReturnEnabled
    ("Swapper_SetAlternative", 0x052D_5548),
];

/// UnityEngine.Object.m_CachedPtr: 0 once destroyed.
pub const OBJECT_CACHED_PTR: usize = 0x10;
pub const ARRAY_LENGTH: usize = 0x18;
pub const ARRAY_DATA: usize = 0x20;
pub const UV_ALTERNATE_MODELS: usize = 0x78;
pub const UV_ANIMATOR: usize = 0xC8;
pub const UV_MODEL_INDEX: usize = 0x130;
/// Padding between UnitVisual._isVanished (0x121) and _normalMat (0x128): no field uses it.
pub const UV_KIND: usize = 0x122;
pub const UV_ANIMATION_STARTED: usize = 0x123;
pub const ANGLER_STOP_ANGLING: usize = 0x54;
pub const ANGLER_GUN_HOLDER: usize = 0x58;
pub const ROPE_DEBUG_START_OFFSET: usize = 0xB0;
