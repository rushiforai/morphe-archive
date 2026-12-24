# Builds libplatform_util_jni.so (arm64-v8a only). build.sh reproduces the
# shipped binary byte for byte; this CMake build adds the NDK toolchain's default
# flags, so its output is functionally the same but not byte-identical.
#
#   ./fetch-deps.sh
#   cmake -DCMAKE_TOOLCHAIN_FILE=$NDK/build/cmake/android.toolchain.cmake \
#         -DANDROID_ABI=arm64-v8a -DANDROID_PLATFORM=android-21 \
#         -DCMAKE_BUILD_TYPE=Release -B build
#   cmake --build build

cmake_minimum_required(VERSION 3.18)
project(platform_util_jni LANGUAGES CXX)

if(NOT ANDROID_ABI STREQUAL "arm64-v8a")
    message(FATAL_ERROR "And64InlineHook is AArch64 only; got ANDROID_ABI=${ANDROID_ABI}")
endif()

set(A64 ${CMAKE_CURRENT_SOURCE_DIR}/third_party/And64InlineHook)

add_library(platform_util_jni SHARED netflix_hook.cpp ${A64}/And64InlineHook.cpp)
target_include_directories(platform_util_jni PRIVATE ${A64})
target_compile_options(platform_util_jni PRIVATE
    -O2 -fvisibility=hidden -fvisibility-inlines-hidden
    -mbranch-protection=standard -fstack-protector-strong)
target_link_options(platform_util_jni PRIVATE
    -static-libstdc++ -Wl,-z,relro,-z,now -Wl,--as-needed -s
    -Wl,--version-script=${CMAKE_CURRENT_SOURCE_DIR}/export.map)
target_link_libraries(platform_util_jni PRIVATE log)
