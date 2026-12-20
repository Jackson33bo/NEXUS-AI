cmake_minimum_required(VERSION 3.18.1)

project("nexus_llama")

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# Ruta a llama.cpp (se provee en native/llama.cpp en CI, o se descarga)
set(LLAMA_DIR "${CMAKE_CURRENT_SOURCE_DIR}/../../../native/llama.cpp" CACHE PATH "Directorio de llama.cpp")

# Archivos fuente JNI
set(JNI_SRCS
    nexus_llama.cpp
)

# Intentar incluir llama.cpp si existe
if(EXISTS "${LLAMA_DIR}/llama.h")
    message(STATUS "llama.cpp encontrado en ${LLAMA_DIR}")
    include_directories(${LLAMA_DIR} ${LLAMA_DIR}/common)
    set(LIBSRCS
        ${LLAMA_DIR}/llama.cpp
        ${LLAMA_DIR}/common/sampling.cpp
    )
else()
    message(WARNING "llama.cpp NO encontrado en ${LLAMA_DIR}. Se compilará versión stub.")
endif()

add_library(nexus_llama SHARED ${JNI_SRCS} ${LIBSRCS})

target_include_directories(nexus_llama PRIVATE ${CMAKE_CURRENT_SOURCE_DIR})

# Enlace con libs de Android
target_link_libraries(nexus_llama android log)

# Flags de optimización para dispositivos modestos
target_compile_options(nexus_llama PRIVATE -O2 -Wall -Wextra -DLLAMA_NO_ACCELERATE)

set_target_properties(nexus_llama PROPERTIES
    LIBRARY_OUTPUT_DIRECTORY ${CMAKE_CURRENT_SOURCE_DIR}/../../jniLibs/${ANDROID_ABI}
)
