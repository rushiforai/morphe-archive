cmake_minimum_required(VERSION 3.18)
project(huluhook LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# Prebuilt ShadowHook (bytedance/android-inline-hook, from its Maven AAR).
add_library(shadowhook SHARED IMPORTED)
set_target_properties(shadowhook PROPERTIES
    IMPORTED_LOCATION ${CMAKE_CURRENT_SOURCE_DIR}/vendor/shadowhook/lib/${ANDROID_ABI}/libshadowhook.so)

include_directories(
    ${CMAKE_CURRENT_SOURCE_DIR}
    ${CMAKE_CURRENT_SOURCE_DIR}/vendor/shadowhook/include
    ${CMAKE_CURRENT_SOURCE_DIR}/vendor/tinyxml2)

add_library(huluhook SHARED
    hooks.cpp
    hulu_inplace.cpp
    hulu_mpd_filter.cpp
    vendor/tinyxml2/tinyxml2.cpp)

# -Oz: the transform + tinyxml2 are the only weight; keep the .so small.
target_compile_options(huluhook PRIVATE -Oz -fvisibility=hidden -Wall)

target_link_libraries(huluhook shadowhook log)

# Separate, smaller library for the opt-in analytics/tracking blocker (hooks
# curl_easy_setopt only; no manifest parsing).
add_library(hulutrack SHARED hooks_track.cpp)
target_compile_options(hulutrack PRIVATE -Oz -fvisibility=hidden -Wall)
target_link_libraries(hulutrack shadowhook log)
