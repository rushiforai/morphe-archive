cmake_minimum_required(VERSION 3.18)
project(gboardpatches_sumire_glide LANGUAGES CXX)

# Builds libgboardpatches_sumire_glide.so from the vendored sumire-glide runtime
# (third_party/sumire-glide, Apache-2.0) and this repository's own JNI bridge.

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_EXTENSIONS OFF)

set(SUMIRE_ROOT ${CMAKE_CURRENT_SOURCE_DIR}/../../../../third_party/sumire-glide/cpp_runtime)

add_library(gboardpatches_sumire_glide SHARED
    ${SUMIRE_ROOT}/src/features.cpp
    ${SUMIRE_ROOT}/src/sgm_tcn.cpp
    ${SUMIRE_ROOT}/src/slm_decoder.cpp
    ${SUMIRE_ROOT}/src/english_decoder.cpp
    gboard_sumire_jni.cpp
)
target_include_directories(gboardpatches_sumire_glide PRIVATE ${SUMIRE_ROOT}/include)
target_compile_options(gboardpatches_sumire_glide PRIVATE
    -O3
    -fno-fast-math
    -fvisibility=hidden
    -ffile-prefix-map=${CMAKE_CURRENT_SOURCE_DIR}=.
    -ffile-prefix-map=${SUMIRE_ROOT}=sumire
)
target_link_options(gboardpatches_sumire_glide PRIVATE -Wl,--build-id=sha1 -Wl,--gc-sections)
if(ANDROID)
    target_link_libraries(gboardpatches_sumire_glide PRIVATE log)
endif()
