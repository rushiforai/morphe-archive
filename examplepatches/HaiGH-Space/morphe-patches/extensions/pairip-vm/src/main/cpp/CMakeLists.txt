# SPDX-FileCopyrightText: 2026 MadKarma <me@madkarma.top>
# SPDX-License-Identifier: AGPL-3.0-or-later

cmake_minimum_required(VERSION 3.22)

project(IdentityCrisis C CXX ASM)

if (NOT ANDROID_ABI STREQUAL "arm64-v8a" AND NOT ANDROID_ABI STREQUAL "armeabi-v7a")
    message(FATAL_ERROR "IdentityCrisis supports only armeabi-v7a and arm64-v8a")
endif ()

# Export only the JNI entry points. Setting the presets keeps the NDK's default compiler flags.
set(CMAKE_C_VISIBILITY_PRESET hidden)
set(CMAKE_CXX_VISIBILITY_PRESET hidden)
set(CMAKE_VISIBILITY_INLINES_HIDDEN ON)

# Vendored bytehook 1.0.10 without its Java glue. Linking it statically keeps it separate
# from any bytehook copy the host app ships.
file(GLOB BYTEHOOK_SOURCES bytehook/*.c)
add_library(bytehook STATIC ${BYTEHOOK_SOURCES})
target_compile_features(bytehook PRIVATE c_std_17)
target_compile_options(bytehook PRIVATE -Oz -ffunction-sections -fdata-sections)
# Both libraries own bytesig, whose initializer rejects a second registration. Keep their
# signal state separate when ByteHook and ShadowHook are linked into the same shared library.
target_compile_definitions(bytehook PRIVATE
        bytesig_init=identity_crisis_bytehook_bytesig_init
        bytesig_protect=identity_crisis_bytehook_bytesig_protect
        bytesig_unprotect=identity_crisis_bytehook_bytesig_unprotect)
# As system headers, bytehook's macros keep their warnings out of this library's diagnostics.
target_include_directories(bytehook SYSTEM PUBLIC
        bytehook
        bytehook/include
        bytehook/third_party/bsd
        bytehook/third_party/lss)
target_include_directories(bytehook PRIVATE ${CMAKE_CURRENT_SOURCE_DIR})

# Shared by the library and the standalone device tests.
set(NATIVE_HOOK_SOURCES
        hooks/libc_inline_hooks.cpp
        hooks/native_file_io.cpp
        hooks/native_syscall_io.cpp
        hooks/native_file_metadata.cpp
        hooks/native_memory_hooks.cpp
        hooks/native_stdio.cpp
        hooks/native_libc_forwarders.cpp
        hooks/native_branch.cpp)

set(LIBRARY_VIEW_SOURCES
        view/library_view.cpp
        view/library_modules.cpp
        view/process_status.cpp
        view/process_snapshot.cpp
        view/snapshot_channel.cpp)

set(RAW_REDIRECT_SOURCES
        redirect/raw_redirect.cpp
        redirect/raw_redirect_identity.cpp
        redirect/raw_redirect_dispatch.cpp
        redirect/seccomp_filter.cpp
        redirect/raw_redirect_paths.cpp
        redirect/raw_redirect_metadata.cpp
        redirect/raw_redirect_content.cpp
        redirect/raw_redirect_open.cpp
        redirect/raw_redirect_signal.cpp
        redirect/raw_redirect_diagnostics.cpp
        redirect/raw_redirect_events.cpp
        redirect/raw_redirect_syscalls.cpp)

add_library(IdentityCrisis SHARED
        code_memory.cpp
        creator_view.cpp
        exec_propagation.cpp
        import_file_hooks.cpp
        import_file_identity.cpp
        import_file_metadata.cpp
        raw_descriptor_hooks.cpp
        framework_methods.cpp
        jni.cpp
        library_file_redirect.cpp
        preload.cpp
        program_abi.cpp
        ${LIBRARY_VIEW_SOURCES}
        ${NATIVE_HOOK_SOURCES}
        ${RAW_REDIRECT_SOURCES}
        raw_syscall.S)

target_include_directories(IdentityCrisis PRIVATE ${CMAKE_CURRENT_SOURCE_DIR})
target_compile_features(IdentityCrisis PRIVATE cxx_std_23)
# Nothing may unwind through hooked libc calls or across JNI, and nothing needs type information.
target_compile_options(IdentityCrisis PRIVATE -Wall -Wextra -Werror -fno-exceptions -fno-rtti)

# Keep the static bytehook and libc++ symbols private so they never interpose on the host's copies,
# and drop the debug info the static libc++ archive carries.
target_link_options(IdentityCrisis PRIVATE
        -Wl,--exclude-libs,ALL
        -Wl,--gc-sections
        -Wl,--strip-debug)

target_link_libraries(IdentityCrisis PRIVATE bytehook log dl)

# Keep ShadowHook private, including its linker-calibration ELF, in the one shipped library.
include(ShadowHook.cmake)
target_include_directories(IdentityCrisis SYSTEM PRIVATE shadowhook/include)
target_link_libraries(IdentityCrisis PRIVATE shadowhook)

# The patch module bundles the prebuilt libraries from its resources, one directory per ABI.
install(TARGETS IdentityCrisis LIBRARY DESTINATION ${ANDROID_ABI})

option(IDENTITY_CRISIS_BUILD_TESTS "Build standalone native file-redirection tests" OFF)
if (IDENTITY_CRISIS_BUILD_TESTS)
    add_executable(identity_crisis_file_tests
            tests/files/file_redirect.cpp
            tests/files/file_platform.cpp
            tests/files/file_fixture.cpp
            tests/files/file_scenarios.cpp
            tests/files/file_metadata.cpp
            tests/files/file_contents.cpp
            ${RAW_REDIRECT_SOURCES}
            raw_syscall.S)
    target_include_directories(identity_crisis_file_tests PRIVATE ${CMAKE_CURRENT_SOURCE_DIR})
    target_compile_features(identity_crisis_file_tests PRIVATE cxx_std_23)
    target_compile_options(identity_crisis_file_tests PRIVATE -Wall -Wextra -Werror -fno-exceptions -fno-rtti)
    # Static bionic tests run directly on the matching Linux/Android CPU, without an emulator.
    target_link_options(identity_crisis_file_tests PRIVATE -static -Wl,--wrap=dl_iterate_phdr)
    target_link_libraries(identity_crisis_file_tests PRIVATE dl)

    add_library(identity_crisis_view_probe SHARED tests/library_probe.cpp)
    target_link_libraries(identity_crisis_view_probe PRIVATE dl)
    add_executable(identity_crisis_view_tests tests/library_view.cpp ${LIBRARY_VIEW_SOURCES} raw_syscall.S)
    target_include_directories(identity_crisis_view_tests PRIVATE . shadowhook/include)
    target_compile_features(identity_crisis_view_tests PRIVATE cxx_std_23)
    target_compile_options(identity_crisis_view_tests PRIVATE -Wall -Wextra -Werror -fno-exceptions -fno-rtti)
    target_link_options(identity_crisis_view_tests PRIVATE "LINKER:-rpath,$ORIGIN")
    target_link_libraries(identity_crisis_view_tests PRIVATE identity_crisis_view_probe shadowhook log dl)

    # App code calls libc through these probes, so the import hooks replace their imports. The
    # second copy is named like Android's resource loader, which keeps the installed file.
    add_library(identity_crisis_import_probe SHARED tests/imports/import_probe.cpp)
    target_compile_definitions(identity_crisis_import_probe PRIVATE IDENTITY_CRISIS_PROBE_PREFIX=app_)
    add_library(identity_crisis_resource_probe SHARED tests/imports/import_probe.cpp)
    target_compile_definitions(identity_crisis_resource_probe PRIVATE IDENTITY_CRISIS_PROBE_PREFIX=resource_)
    set_target_properties(identity_crisis_resource_probe PROPERTIES OUTPUT_NAME androidfw)
    add_executable(identity_crisis_import_tests
            tests/imports/import_hooks.cpp
            import_file_hooks.cpp
            import_file_identity.cpp
            import_file_metadata.cpp
            exec_propagation.cpp
            program_abi.cpp
            code_memory.cpp
            raw_syscall.S)
    target_include_directories(identity_crisis_import_tests PRIVATE ${CMAKE_CURRENT_SOURCE_DIR})
    target_compile_features(identity_crisis_import_tests PRIVATE cxx_std_23)
    target_compile_options(identity_crisis_import_tests PRIVATE -Wall -Wextra -Werror -fno-exceptions -fno-rtti)
    target_link_options(identity_crisis_import_tests PRIVATE "LINKER:-rpath,$ORIGIN")
    target_link_libraries(identity_crisis_import_tests PRIVATE
            identity_crisis_import_probe identity_crisis_resource_probe bytehook log dl)

    add_library(identity_crisis_unpacked_probe SHARED
            tests/unpacked_probe.cpp tests/unpacked_bridge.S raw_syscall.S)
    target_compile_features(identity_crisis_unpacked_probe PRIVATE cxx_std_23)
    target_link_options(identity_crisis_unpacked_probe PRIVATE -static-libstdc++)
    add_executable(identity_crisis_unpacked_tests
            tests/unpacked_redirect.cpp
            library_file_redirect.cpp
            ${NATIVE_HOOK_SOURCES}
            ${LIBRARY_VIEW_SOURCES}
            ${RAW_REDIRECT_SOURCES}
            raw_syscall.S)
    target_include_directories(identity_crisis_unpacked_tests PRIVATE ${CMAKE_CURRENT_SOURCE_DIR})
    target_include_directories(identity_crisis_unpacked_tests SYSTEM PRIVATE shadowhook/include)
    target_compile_features(identity_crisis_unpacked_tests PRIVATE cxx_std_23)
    target_compile_options(identity_crisis_unpacked_tests PRIVATE
            -Wall -Wextra -Werror -fno-exceptions -fno-rtti)
    target_link_options(identity_crisis_unpacked_tests PRIVATE "LINKER:-rpath,$ORIGIN")
    target_link_libraries(identity_crisis_unpacked_tests PRIVATE shadowhook log dl)

    # The presets configure the tests so IDEs index them, and only this target builds them.
    set(TEST_TARGETS
            identity_crisis_file_tests
            identity_crisis_view_probe identity_crisis_view_tests
            identity_crisis_import_probe identity_crisis_resource_probe identity_crisis_import_tests
            identity_crisis_unpacked_probe identity_crisis_unpacked_tests)
    set_target_properties(${TEST_TARGETS} PROPERTIES EXCLUDE_FROM_ALL ON)
    add_custom_target(identity_crisis_tests DEPENDS ${TEST_TARGETS})
endif ()
