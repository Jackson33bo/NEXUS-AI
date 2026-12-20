cmake_minimum_required(VERSION 3.18.1)

project("nexus_llama")

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# Archivos fuente JNI (stub funcional - se reemplaza con llama.cpp real en producción)
set(JNI_SRCS
    nexus_llama.cpp
)

add_library(nexus_llama SHARED ${JNI_SRCS})

target_include_directories(nexus_llama PRIVATE ${CMAKE_CURRENT_SOURCE_DIR})

# Enlace con libs de Android
target_link_libraries(nexus_llama android log)

# Flags de optimización para dispositivos modestos
target_compile_options(nexus_llama PRIVATE -O2 -Wall -Wextra)

# No establecer LIBRARY_OUTPUT_DIRECTORY personalizado para que CMake use el directorio de build predeterminado
