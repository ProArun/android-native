cmake_minimum_required(VERSION 3.22.1)

add_library(
        native-lib
        SHARED
        libnative-lib.cpp
)

target_link_libraries(
        native-lib
        android
        log
        m
        z
        dl
        EGL
        GLESv2
)

#add_executable(
#        native-lib
#        libnative-lib.cpp
#        utils.cpp
#)