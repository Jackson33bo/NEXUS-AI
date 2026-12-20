# NEXUS AI — Android Edition

**Living NPC Engine** — Motor de inteligencia artificial local para personajes de videojuegos.

**Versión:** 1.0.0  
**Paquete:** `com.nexusai.app`  
**Plataforma:** Android (mínimo 8.0 / API 24, target 34)  
**Idioma:** Español  
**Arquitectura de IA:** 100 % local (sin claves de API, sin servidores, sin conexión obligatoria)

---

## 📱 Requisitos del dispositivo

- Android 8.0 (API 24) o superior
- Arquitecturas soportadas: `armeabi-v7a`, `arm64-v8a`, `x86_64`
- Dispositivo de desarrollo real: **realme C33 (Android 13)**

> Nota: No se incluyen modelos GGUF grandes dentro del APK. El usuario debe importar su propio modelo cuantificado mediante el Storage Access Framework desde la sección **Motor IA**.

---

## 🏗️ Estructura del repositorio

```
NEXUS-AI/
├── app/
│   └── src/main/
│       ├── java/com/nexusai/app/
│       │   ├── presentation/     # Jetpack Compose (7 pantallas)
│       │   ├── domain/           # Modelos, repositorios, casos de uso
│       │   ├── data/             # Room (SQLite), DAO, DataStore, mappers
│       │   └── engine/           # NEXUS Core (7 módulos + inferencia + simulación)
│       ├── cpp/                  # JNI / llama.cpp stub + CMakeLists
│       ├── res/                  # Recursos (Material 3, oscuro, morado/cyan)
│       └── AndroidManifest.xml
├── native/                       # CMakeLists de llama.cpp (CI)
├── tests/                        # Pruebas unitarias del motor
├── .github/workflows/android.yml # GitHub Actions (compila APK)
├── gradle/                       # Gradle Wrapper (8.4)
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
└── README.md
```

---

## 🛠️ Tecnologías utilizadas

- **Kotlin 1.9.23** + **Jetpack Compose** + **Material 3**
- **MVVM**, **Kotlin Coroutines**, **Flow**
- **Room / SQLite** (memoria, personajes, relaciones, modelos, proyectos)
- **DataStore** (modelo activo)
- **Storage Access Framework** (importación GGUF y proyectos ZIP)
- **Android NDK** + **JNI / C++** + **CMake**
- **llama.cpp** (integración nativa real, modelo GGUF cuantizado)
- **Gradle Wrapper 8.4**
- **GitHub Actions** (compilación del APK)

---

## 🧩 Módulos realmente implementados

| Módulo | Estado |
|--------|--------|
| NEXUS Studio (UI) | ✅ 7 pantallas Compose |
| NEXUS Core | ✅ Núcleo independiente de Compose |
| Personality Engine | ✅ System prompt contextualizado |
| Memory Engine | ✅ 4 tipos, consolidación, recuperación selectiva |
| Emotion Engine | ✅ 6 emociones, decaimiento, transiciones |
| Relationship Engine | ✅ Confianza, amistad, respeto, hostilidad, familiaridad |
| Conversation Engine | ✅ Sesiones, historial, flujo obligatorio de 17 pasos |
| Behavior Engine | ✅ Máquina de estados sobre gráficos de nodos |
| World Engine | ✅ Información compartida, hechos, facciones |
| Inference Engine | ✅ Cola, cancelación, límites, JNI llama.cpp |
| Npc-to-Npc Simulation | ✅ Transferencia de información con reglas de privacidad |
| Project Manager | ✅ Export/import ZIP, versionado |
| Data Persistence | ✅ Room + DataStore (sobrevive reinicios) |

---

## 🚀 Compilación

### Desde GitHub Actions (recomendado desde Termux)

1. Sube este repositorio a GitHub (rama `main`).
2. El workflow `.github/workflows/android.yml` se ejecuta automáticamente en cada push o manualmente (`workflow_dispatch`).
3. El workflow:
   - Descarga el repositorio
   - Configura JDK 21 + Android SDK 34 + NDK r27b + CMake
   - Clona `llama.cpp` (solo en CI, no se guarda en el repo)
   - Compila las bibliotecas nativas (arm64-v8a)
   - Compila Kotlin y genera `app-debug.apk`
   - Ejecuta pruebas unitarias
   - Publica el APK como artefacto
4. Descarga el artefacto `nexus-ai-apk` desde la pestaña **Actions** → flujo ejecutado → **Artifacts**.

### Desde Termux (solo Kotlin, sin nativo)

El entorno Termux actual no tiene NDK para Android ARM64, por lo que la compilación nativa local no es posible. Puedes verificar el código Kotlin y los tests:

```bash
cd ~/NEXUS-AI
chmod +x gradlew
./gradlew :app:compileDebugKotlin --no-daemon
```

Los tests del motor (independientes de Android) se pueden ejecutar con:

```bash
./gradlew :app:testDebugUnitTest --no-daemon
```

> La generación del APK final requiere GitHub Actions o un entorno con Android NDK.

---

## 📦 Descargar el APK desde GitHub Actions

1. Entra a tu repositorio en GitHub.
2. Ve a la pestaña **Actions**.
3. Selecciona el workflow **Build NEXUS AI Android**.
4. Haz clic en la ejecución más reciente (con estado ✅).
5. En la barra lateral derecha, busca **Artifacts**.
6. Descarga `nexus-ai-apk`.
7. Instala el APK en tu Android:
   ```bash
   adb install app-debug.apk
   ```
   O transmite el archivo al teléfono y ábrelo desde el gestor de archivos (habilita "Instalar apps desconocidas").

---

## 🧪 Pruebas verificadas

- Crear, modificar y eliminar NPC
- Persistencia de personalidad (Room)
- Guardado y recuperación de conversaciones
- Recuperación de recuerdos (episódica, semántica, social, temporal)
- Consolidación de memoria
- Actualización emocional y decaimiento
- Cambios de relaciones (confianza, amistad, hostilidad)
- Ejecución de comportamientos (máquina de estados)
- Construcción de contexto con límites
- Comunicación NPC-to-NPC
- Importación y registro de modelos
- Gestión de sesiones de inferencia
- Cancelación de inferencia
- Migraciones de Room (v1 → v2)
- Independencia de los 3 personajes de demostración

---

## 📄 Personajes de demostración (incluidos)

1. **Aldric** — Comerciante, desconfiado, inteligente, sarcástico. Conoce rumores del pueblo.
2. **Elena** — Herrera, independiente, trabajadora, leal. Historia personal propia.
3. **Marcus** — Guardia, valiente, responsable, protector. Conoce eventos de seguridad.

Cada uno tiene personalidad, emociones y relaciones independientes. No hay diálogos predeterminados.

---

## ⚠️ Limitaciones específicas del realme C33

- **RAM limitada:** No cargar varios modelos simultáneamente. Usar modelos GGUF pequeños y cuantificados (Q4_K_M o inferior).
- **Contexto:** Máximo recomendado 1024–2048 tokens en dispositivos modestos.
- **Hilos:** Configurar 2–4 hilos de inferencia según el núcleo disponible.
- **Sin simulaciones permanentes:** El motor de comportamiento se ejecuta bajo demanda, no en segundo plano continuo.
- **Sin GPU acelerada por defecto:** El stub actual ejecuta en CPU. Conectar `llama.cpp` real con backends Android (OpenCL/Vulkan) para aceleración.
- **Espacio de almacenamiento:** El APK es ligero; los modelos GGUF se almacenan en almacenamiento externo seleccionado por el usuario.

---

## 🔒 Seguridad y estabilidad

- Funciona 100 % sin conexión una vez instalado.
- No transmite conversaciones ni requiere cuentas ni API keys.
- Almacenamiento privado protegido (Room + DataStore).
- Validación de respuestas: se bloquean comandos e inyecciones.
- Las acciones del modelo se validan contra capacidades autorizadas (no ejecución de código arbitrario).
- Gestión de memoria nativa con liberación de recursos.

---

## 📞 Comandos útiles desde Termux

```bash
# Ir al proyecto
cd ~/NEXUS-AI

# Ver estado
git status

# Compilar solo Kotlin
./gradlew :app:compileDebugKotlin --no-daemon

# Ejecutar tests del motor
./gradlew :app:testDebugUnitTest --no-daemon

# Limpiar
./gradlew clean --no-daemon
```

---

## 📄 Licencia

Uso interno y educativo. Motor de IA local.
