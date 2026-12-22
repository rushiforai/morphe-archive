# Stands in for the Prefab package a React Native app's build gives its Nitro modules: the Nitro
# Modules headers, laid out as <NitroModules/...>, and libNitroModules.so to link against. The app
# carries the real library, so this one is built from the same version's sources only for the
# linker and never packed.
if(TARGET react-native-nitro-modules::NitroModules)
  return()
endif()

if(NOT EXISTS "${NITRO_MODULES_DIR}/cpp")
  message(FATAL_ERROR "No Nitro Modules sources in ${NITRO_MODULES_DIR}; run npm ci in the extension's nitro directory")
endif()

file(GLOB_RECURSE nitro_sources "${NITRO_MODULES_DIR}/cpp/*.cpp" "${NITRO_MODULES_DIR}/android/src/main/cpp/*.cpp")
file(GLOB_RECURSE nitro_headers "${NITRO_MODULES_DIR}/cpp/*.hpp" "${NITRO_MODULES_DIR}/android/src/main/cpp/*.hpp")
set(nitro_include "${CMAKE_BINARY_DIR}/nitro-modules")
file(COPY ${nitro_headers} DESTINATION "${nitro_include}/NitroModules")

add_library(NitroModules SHARED ${nitro_sources})
# Nitro's sources include its headers by name from their own directories; a module includes the copies.
set(nitro_directories "")
foreach(header ${nitro_headers})
  get_filename_component(directory "${header}" DIRECTORY)
  list(APPEND nitro_directories "${directory}")
endforeach()
list(REMOVE_DUPLICATES nitro_directories)
target_include_directories(NitroModules SYSTEM INTERFACE "${nitro_include}" PRIVATE ${nitro_directories})
target_compile_options(NitroModules PRIVATE -fexceptions -frtti -w)
# The app's library is a release build, and Nitro's classes differ in a debug one.
target_compile_definitions(NitroModules PUBLIC NDEBUG)
target_link_libraries(NitroModules PRIVATE log android fbjni::fbjni ReactAndroid::jsi ReactAndroid::reactnative)
add_library(react-native-nitro-modules::NitroModules ALIAS NitroModules)
