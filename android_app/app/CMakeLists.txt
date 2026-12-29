cmake_minimum_required(VERSION 3.10.2)
project(main C CXX)

set(CMAKE_CXX_STANDARD 17)

# Android JNI bridge for GBA recompiled core + 240x240 view scaling
add_library(main SHARED
    src/native_bridge.cpp
)

find_library(log-lib log)
find_library(gles-lib GLESv2)

target_link_libraries(main
    ${log-lib}
    ${gles-lib}
)
