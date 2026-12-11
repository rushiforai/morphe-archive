cmake_minimum_required(VERSION 3.18)
project(gboardpatches_zenz LANGUAGES C CXX)

# Builds libgboardpatches_zenz.so: this repository's JNI bridge and zenz scorer, linked statically
# against llama.cpp (MIT). LLAMA_CPP_DIR points at a checkout made by tools/zenz-native/build.sh.

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_EXTENSIONS OFF)
set(CMAKE_POSITION_INDEPENDENT_CODE ON)

if(NOT LLAMA_CPP_DIR)
    message(FATAL_ERROR "Set LLAMA_CPP_DIR to a llama.cpp checkout")
endif()

set(BUILD_SHARED_LIBS OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_COMMON OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_TESTS OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_TOOLS OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_EXAMPLES OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_SERVER OFF CACHE BOOL "" FORCE)
set(LLAMA_CURL OFF CACHE BOOL "" FORCE)
set(GGML_OPENMP OFF CACHE BOOL "" FORCE)
set(GGML_NATIVE OFF CACHE BOOL "" FORCE)
add_subdirectory(${LLAMA_CPP_DIR} llama.cpp EXCLUDE_FROM_ALL)

add_library(gboardpatches_zenz SHARED
    zenz_core.cpp
    gboard_zenz_jni.cpp
)
target_link_libraries(gboardpatches_zenz PRIVATE llama)
if(NOT ANDROID)
    find_package(JNI REQUIRED)
    target_include_directories(gboardpatches_zenz PRIVATE ${JNI_INCLUDE_DIRS})
endif()
target_compile_options(gboardpatches_zenz PRIVATE
    -O3
    -fvisibility=hidden
    -ffile-prefix-map=${CMAKE_CURRENT_SOURCE_DIR}=.
    -ffile-prefix-map=${LLAMA_CPP_DIR}=llama.cpp
)
target_link_options(gboardpatches_zenz PRIVATE -Wl,--build-id=sha1 -Wl,--gc-sections)
if(ANDROID)
    target_link_libraries(gboardpatches_zenz PRIVATE log)
endif()

# Host-only regression test of the scorer (tools/zenz-native/host-test.sh).
option(ZENZ_BUILD_TESTS "Build the zenz regression test executable" OFF)
if(ZENZ_BUILD_TESTS AND NOT ANDROID)
    add_executable(zenz_regression_test zenz_core.cpp test/zenz_regression_test.cpp)
    target_include_directories(zenz_regression_test PRIVATE ${CMAKE_CURRENT_SOURCE_DIR})
    target_link_libraries(zenz_regression_test PRIVATE llama)
    add_executable(zenz_eval zenz_core.cpp test/zenz_eval.cpp)
    target_include_directories(zenz_eval PRIVATE ${CMAKE_CURRENT_SOURCE_DIR})
    target_link_libraries(zenz_eval PRIVATE llama)
endif()
