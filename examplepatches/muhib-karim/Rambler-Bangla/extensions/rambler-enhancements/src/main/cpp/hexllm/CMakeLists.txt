# Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
# Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
# Links ggml-org/llama.cpp (MIT License) statically for isolated :offline_voice on-device Bangla LLM inference.

cmake_minimum_required(VERSION 3.22)
project(hexllm LANGUAGES C CXX)

set(LLAMA_SRC_DIR "" CACHE PATH "Path to unpacked llama.cpp source tree (b13510)")

set(BUILD_SHARED_LIBS OFF CACHE BOOL "Link llama.cpp and ggml statically into libhexllm.so" FORCE)
set(LLAMA_BUILD_COMMON OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_TESTS OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_EXAMPLES OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_SERVER OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_TOOLS OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_APP OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_UI OFF CACHE BOOL "" FORCE)
set(LLAMA_OPENSSL OFF CACHE BOOL "" FORCE)
set(LLAMA_SUBPROCESS OFF CACHE BOOL "" FORCE)
set(LLAMA_CONNECT OFF CACHE BOOL "" FORCE)
set(LLAMA_ALL_WARNINGS OFF CACHE BOOL "" FORCE)
set(GGML_NATIVE OFF CACHE BOOL "" FORCE)
set(GGML_OPENMP OFF CACHE BOOL "" FORCE)
set(GGML_LLAMAFILE OFF CACHE BOOL "" FORCE)
set(GGML_BACKEND_DL OFF CACHE BOOL "" FORCE)
set(GGML_ALL_WARNINGS OFF CACHE BOOL "" FORCE)
set(GGML_CPU_ARM_ARCH armv8-a CACHE STRING "" FORCE)
set(CMAKE_POSITION_INDEPENDENT_CODE ON)

# Export only JNIEXPORT entry points; drop ggml dynamic backend loader and backtrace fork/exec paths via --wrap + --gc-sections.
set(CMAKE_C_VISIBILITY_PRESET hidden)
set(CMAKE_CXX_VISIBILITY_PRESET hidden)
set(CMAKE_VISIBILITY_INLINES_HIDDEN ON)
add_compile_options(-fvisibility=hidden -ffunction-sections -fdata-sections -O3)

if(LLAMA_SRC_DIR)
    if(NOT EXISTS "${LLAMA_SRC_DIR}/CMakeLists.txt")
        message(FATAL_ERROR "LLAMA_SRC_DIR does not contain CMakeLists.txt: ${LLAMA_SRC_DIR}")
    endif()
    add_subdirectory("${LLAMA_SRC_DIR}" "${CMAKE_CURRENT_BINARY_DIR}/llama_cpp_build" EXCLUDE_FROM_ALL)
else()
    include(FetchContent)
    FetchContent_Declare(llama_cpp
        URL https://codeload.github.com/ggml-org/llama.cpp/tar.gz/refs/tags/b13510
        URL_HASH SHA256=b15da7edc3c1ba00174ff7907936e26ce7e40f2f0f5cace2fd39ee721e825f1d
        TLS_VERIFY ON)
    FetchContent_MakeAvailable(llama_cpp)
endif()

add_library(hexllm SHARED hexllm.cpp)
target_compile_features(hexllm PRIVATE cxx_std_17)
target_link_libraries(hexllm PRIVATE llama android log)
target_link_options(hexllm PRIVATE
    -Wl,--gc-sections
    -Wl,--exclude-libs,ALL
    -Wl,-z,max-page-size=16384
    -Wl,--wrap=ggml_print_backtrace
    -Wl,--wrap=ggml_backend_load_all
    -Wl,--wrap=ggml_backend_load_all_from_path
    -Wl,--wrap=ggml_backend_load)

set(_hexllm_nm "${CMAKE_NM}")
if(NOT _hexllm_nm)
    find_program(_hexllm_nm NAMES llvm-nm nm REQUIRED)
endif()

add_custom_command(TARGET hexllm POST_BUILD VERBATIM
    COMMAND ${CMAKE_COMMAND} -DNM=${_hexllm_nm} -DLIB=$<TARGET_FILE:hexllm> -P ${CMAKE_CURRENT_LIST_DIR}/check-imports.cmake)
