cmake_minimum_required(VERSION 3.22)
project(bcphoenix C)

set(CMAKE_C_STANDARD 11)
set(CMAKE_C_STANDARD_REQUIRED ON)
set(CMAKE_C_EXTENSIONS OFF)

option(BUILD_HOST_TESTS "Build Linux host-side smoke tests" OFF)

include(FetchContent)
FetchContent_Declare(
    quickjs
    GIT_REPOSITORY https://github.com/quickjs-ng/quickjs.git
    GIT_TAG        v0.9.0
    GIT_SHALLOW    TRUE
)
set(QJS_BUILD_EXAMPLES OFF CACHE BOOL "" FORCE)
set(QJS_BUILD_CLI      OFF CACHE BOOL "" FORCE)
set(QJS_ENABLE_INSTALL OFF CACHE BOOL "" FORCE)
set(BUILD_SHARED_LIBS  OFF CACHE BOOL "" FORCE)
FetchContent_MakeAvailable(quickjs)
if(TARGET qjs AND CMAKE_C_COMPILER_ID STREQUAL "GNU")
    target_compile_options(qjs PRIVATE -Wno-error=discarded-qualifiers)
endif()

if(ANDROID)
    add_library(bcphoenix SHARED
        src/loader.c
        src/qjs_host.c
    )
    target_include_directories(bcphoenix PRIVATE src)
    target_compile_options(bcphoenix PRIVATE -O2 -Wall -Wextra -fvisibility=hidden -D_GNU_SOURCE)
    # Android 15-17 16 KB page alignment across all 4 ABIs (arm64-v8a, armeabi-v7a, x86_64, x86)
    target_link_options(bcphoenix PRIVATE "-Wl,-z,max-page-size=16384")
    target_link_libraries(bcphoenix PRIVATE qjs log m dl)
endif()

if(BUILD_HOST_TESTS)
    enable_testing()
    add_executable(bc_phoenix_tests
        src/qjs_host.c
        tests/host_smoke.c
    )
    target_include_directories(bc_phoenix_tests PRIVATE src)
    target_compile_options(bc_phoenix_tests PRIVATE -O2 -Wall -Wextra -D_GNU_SOURCE -DBC_PHOENIX_HOST_TEST=1)
    target_link_libraries(bc_phoenix_tests PRIVATE qjs m dl pthread)
    add_test(NAME bc_phoenix_smoke COMMAND bc_phoenix_tests)
endif()
