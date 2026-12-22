# libpalace.so: CrackBridge, the Nitro module behind palace.native (palace.cpp, HybridCrackBridge.cpp),
# with the interface Nitrogen writes from nitro/src/CrackBridge.nitro.ts. It links against the React
# Native and Nitro Modules libraries the app already carries and packs none of them. The react-android
# and fbjni packages describe React Native's as Prefab modules; cmake/ stands in for Nitro's.
cmake_minimum_required(VERSION 3.22.1)
project(palace CXX)

find_program(CCACHE ccache)
if(CCACHE)
  set(CMAKE_CXX_COMPILER_LAUNCHER ${CCACHE})
endif()

set(CMAKE_CXX_STANDARD 20)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

find_package(ReactAndroid REQUIRED CONFIG)
find_package(fbjni REQUIRED CONFIG)
set(react-native-nitro-modules_DIR "${CMAKE_SOURCE_DIR}/cmake")

add_library(palace SHARED palace.cpp HybridCrackBridge.cpp)
target_include_directories(palace PRIVATE ${CMAKE_SOURCE_DIR})

# Adds the generated sources, the flags React Native builds folly with, so folly::dynamic is laid
# out as in the app's libraries, and the libraries to link against.
include(${CMAKE_SOURCE_DIR}/../nitrogen/generated/android/palace+autolinking.cmake)

target_compile_options(palace PRIVATE -fexceptions -frtti -Wall -Wextra -Werror)
target_compile_definitions(palace PRIVATE PALACE_REACT_NATIVE_VERSION="${PALACE_REACT_NATIVE_VERSION}")
target_link_libraries(palace log)
# Android 15 devices with 16 KB pages load only libraries aligned for them.
target_link_options(palace PRIVATE -Wl,-z,max-page-size=16384)
