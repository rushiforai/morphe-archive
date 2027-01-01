# Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
# Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
# Links dkaraush/tinyasr (Apache-2.0 License) statically for isolated :offline_voice on-device ASR.

cmake_minimum_required(VERSION 3.22)
project(tinyasr_jni LANGUAGES C CXX)

set(TINYASR_SRC_DIR "" CACHE PATH "Path to verified dkaraush/tinyasr source root")
set(TINYASR_LIB_PATH "" CACHE PATH "Path to compiled libtinyasr.a for arm64-v8a")

if(NOT TINYASR_SRC_DIR OR NOT EXISTS "${TINYASR_SRC_DIR}/include/tinyasr.h")
    message(FATAL_ERROR "TINYASR_SRC_DIR must point to tinyasr source root containing include/tinyasr.h")
endif()
if(NOT TINYASR_LIB_PATH OR NOT EXISTS "${TINYASR_LIB_PATH}")
    message(FATAL_ERROR "TINYASR_LIB_PATH must point to compiled libtinyasr.a")
endif()

add_library(tinyasr_static STATIC IMPORTED GLOBAL)
set_target_properties(tinyasr_static PROPERTIES IMPORTED_LOCATION "${TINYASR_LIB_PATH}")

add_library(tinyasr_jni SHARED
    ${CMAKE_CURRENT_LIST_DIR}/tinyasr_jni.cpp
)

set_target_properties(tinyasr_jni PROPERTIES
    CXX_STANDARD 17
    CXX_STANDARD_REQUIRED ON
    CXX_VISIBILITY_PRESET hidden
    VISIBILITY_INLINES_HIDDEN ON
    POSITION_INDEPENDENT_CODE ON
)

target_include_directories(tinyasr_jni PRIVATE
    ${TINYASR_SRC_DIR}/include
)

target_compile_options(tinyasr_jni PRIVATE
    -O2
    -Wall
    -Wextra
    -Werror
    -Wno-unused-parameter
    -ffunction-sections
    -fdata-sections
    -fexceptions
)

target_link_libraries(tinyasr_jni PRIVATE
    tinyasr_static
    log
    m
    dl
    c
)

target_link_options(tinyasr_jni PRIVATE
    -Wl,--gc-sections
    -Wl,--exclude-libs,ALL
    -Wl,-z,max-page-size=16384
    -Wl,-soname,libtinyasr_jni.so
    # Rust std's optional prctl() calls resolve to the ENOSYS stub in tinyasr_jni.cpp.
    -Wl,--wrap=prctl
)

set(_tinyasr_nm "${CMAKE_NM}")
if(NOT _tinyasr_nm)
    find_program(_tinyasr_nm NAMES llvm-nm nm REQUIRED)
endif()

add_custom_command(TARGET tinyasr_jni POST_BUILD VERBATIM
    COMMAND ${CMAKE_COMMAND} -DNM=${_tinyasr_nm} -DLIB=$<TARGET_FILE:tinyasr_jni> -P ${CMAKE_CURRENT_LIST_DIR}/check-imports.cmake)
