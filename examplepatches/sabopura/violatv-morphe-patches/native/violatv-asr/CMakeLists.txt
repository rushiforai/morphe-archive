cmake_minimum_required(VERSION 3.22.1)
project(violatv_asr LANGUAGES C CXX)

set(CMAKE_C_STANDARD 11)
set(CMAKE_C_STANDARD_REQUIRED ON)
set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_EXTENSIONS OFF)
set(CMAKE_C_VISIBILITY_PRESET hidden)
set(CMAKE_CXX_VISIBILITY_PRESET hidden)
set(CMAKE_VISIBILITY_INLINES_HIDDEN ON)

if(NOT TRANSCRIBE_DIR AND DEFINED ENV{TRANSCRIBE_DIR})
    set(TRANSCRIBE_DIR "$ENV{TRANSCRIBE_DIR}")
endif()
if(NOT TRANSCRIBE_DIR)
    message(FATAL_ERROR "TRANSCRIBE_DIR must point to a transcribe.cpp checkout (pass -DTRANSCRIBE_DIR=... or set TRANSCRIBE_DIR)")
endif()
file(TO_CMAKE_PATH "${TRANSCRIBE_DIR}" TRANSCRIBE_DIR)
if(NOT EXISTS "${TRANSCRIBE_DIR}/include/transcribe.h")
    message(FATAL_ERROR "transcribe.h not found under TRANSCRIBE_DIR=${TRANSCRIBE_DIR}")
endif()

get_filename_component(_TRANSCRIBE_PARENT "${TRANSCRIBE_DIR}" DIRECTORY)
get_filename_component(_TRANSCRIBE_ROOT "${_TRANSCRIBE_PARENT}" DIRECTORY)
get_filename_component(_REPO_ROOT "${CMAKE_CURRENT_SOURCE_DIR}/../.." ABSOLUTE)
file(TO_CMAKE_PATH "${CMAKE_CURRENT_SOURCE_DIR}" _SRC_DIR)
file(TO_CMAKE_PATH "${_REPO_ROOT}" _REPO_DIR)
file(TO_CMAKE_PATH "${CMAKE_BINARY_DIR}" _BIN_DIR)

set(_PREFIX_MAPS
    "-ffile-prefix-map=${TRANSCRIBE_DIR}=/src/transcribe.cpp"
    "-ffile-prefix-map=${_TRANSCRIBE_PARENT}=/src/third_party"
    "-ffile-prefix-map=${_TRANSCRIBE_ROOT}=/src"
    "-ffile-prefix-map=${_SRC_DIR}=/src/violatv-asr"
    "-ffile-prefix-map=${_REPO_DIR}=/src/violatv"
    "-ffile-prefix-map=${_BIN_DIR}=/build"
)
if(CMAKE_ANDROID_NDK)
    file(TO_CMAKE_PATH "${CMAKE_ANDROID_NDK}" _NDK_DIR)
    list(APPEND _PREFIX_MAPS "-ffile-prefix-map=${_NDK_DIR}=/ndk")
endif()
string(JOIN " " _PREFIX_MAP_STR ${_PREFIX_MAPS})

# Apply size optimization, dead-code section splitting, and host-path scrubbing before add_subdirectory
# so transcribe.cpp and vendored ggml inherit them too.
set(_SIZE_FLAGS "-Oz -ffunction-sections -fdata-sections ${_PREFIX_MAP_STR}")
set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} ${_SIZE_FLAGS}")
set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} ${_SIZE_FLAGS}")
foreach(_CFG RELEASE RELWITHDEBINFO MINSIZEREL)
    if(DEFINED CMAKE_C_FLAGS_${_CFG})
        string(REGEX REPLACE "-O[0-3s]" "-Oz" CMAKE_C_FLAGS_${_CFG} "${CMAKE_C_FLAGS_${_CFG}}")
    endif()
    if(DEFINED CMAKE_CXX_FLAGS_${_CFG})
        string(REGEX REPLACE "-O[0-3s]" "-Oz" CMAKE_CXX_FLAGS_${_CFG} "${CMAKE_CXX_FLAGS_${_CFG}}")
    endif()
endforeach()
add_compile_options(-Oz -ffunction-sections -fdata-sections ${_PREFIX_MAPS})

set(TRANSCRIBE_BUILD_TESTS OFF CACHE BOOL "" FORCE)
set(TRANSCRIBE_BUILD_EXAMPLES OFF CACHE BOOL "" FORCE)
set(TRANSCRIBE_BUILD_TOOLS OFF CACHE BOOL "" FORCE)
set(TRANSCRIBE_BUILD_SHARED OFF CACHE BOOL "" FORCE)
set(TRANSCRIBE_USE_OPENMP OFF CACHE BOOL "" FORCE)
set(TRANSCRIBE_USE_SYSTEM_BLAS OFF CACHE BOOL "" FORCE)
set(TRANSCRIBE_INSTALL OFF CACHE BOOL "" FORCE)
set(TRANSCRIBE_ENABLE_VALIDATION_HOOKS OFF CACHE BOOL "" FORCE)
set(TRANSCRIBE_METAL OFF CACHE BOOL "" FORCE)
set(TRANSCRIBE_VULKAN OFF CACHE BOOL "" FORCE)
set(TRANSCRIBE_CUDA OFF CACHE BOOL "" FORCE)
set(TRANSCRIBE_HIP OFF CACHE BOOL "" FORCE)
set(GGML_NATIVE OFF CACHE BOOL "" FORCE)
set(GGML_OPENMP OFF CACHE BOOL "" FORCE)
set(TRANSCRIBE_X86_CONSERVATIVE ON CACHE BOOL "" FORCE)

add_subdirectory("${TRANSCRIBE_DIR}" transcribe_build EXCLUDE_FROM_ALL)
target_include_directories(transcribe PUBLIC "${TRANSCRIBE_DIR}/include")

add_library(violatv_asr SHARED violatv_asr_jni.cpp)
target_include_directories(violatv_asr PRIVATE "${TRANSCRIBE_DIR}/include")
target_link_libraries(violatv_asr PRIVATE transcribe log)
set_target_properties(violatv_asr PROPERTIES
    LINK_DEPENDS "${_SRC_DIR}/violatv_asr.lds"
)
target_link_options(violatv_asr PRIVATE
    -Wl,-z,max-page-size=16384
    -Wl,--gc-sections
    -Wl,--exclude-libs,ALL
    "-Wl,--version-script=${_SRC_DIR}/violatv_asr.lds"
    -Wl,-s
)
