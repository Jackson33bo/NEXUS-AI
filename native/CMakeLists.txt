# native/CMakeLists.txt
# Build de llama.cpp para integración en CI (se ejecuta dentro de GitHub Actions)

cmake_minimum_required(VERSION 3.18.1)
project(llama_standalone)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# llama.cpp se descarta del repositorio; se clona en el workflow de GitHub Actions
set(LLAMA_SRC "${CMAKE_CURRENT_SOURCE_DIR}/llama.cpp" CACHE PATH "Fuentes de llama.cpp")

if(EXISTS "${LLAMA_SRC}/llama.h")
    add_library(llama STATIC
        ${LLAMA_SRC}/llama.cpp
        ${LLAMA_SRC}/common/sampling.cpp
    )
    target_include_directories(llama PUBLIC ${LLAMA_SRC} ${LLAMA_SRC}/common)
    target_compile_options(llama PRIVATE -O2 -DLLAMA_NO_ACCELERATE)
else()
    message(FATAL_ERROR "llama.cpp no encontrado en ${LLAMA_SRC}. Ejecuta el workflow de GitHub Actions para descargarlo.")
endif()
