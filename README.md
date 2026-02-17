# KanvaTask

Aplicacion de escritorio para gestion de tareas con tablero Kanban, donde cada tarjeta es una **nota visual** que combina texto y dibujo a mano alzada en la misma superficie.

![Kotlin](https://img.shields.io/badge/Kotlin-2.3.0-7F52FF?logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/Compose_Multiplatform-1.10.0-4285F4?logo=jetpackcompose&logoColor=white)
![Platform](https://img.shields.io/badge/Platform-Desktop_(JVM)-orange)

## Que es KanvaTask?

KanvaTask no es una lista de tareas mas. Es un **espacio de trabajo visual** donde cada tarea tiene su propia nota tipo post-it con:

- **Texto libre** para escribir notas, ideas o descripciones
- **Canvas de dibujo** para trazos a mano alzada directamente sobre el texto
- **Subtareas** con checkboxes para desglosar el trabajo

Texto y dibujo conviven en la misma superficie — podes alternar entre modo escribir y modo dibujar con un solo click.
<img width="1654" height="1073" alt="Captura de pantalla 2026-02-17 164016" src="https://github.com/user-attachments/assets/487f547f-4db5-444c-ba1d-09071d13bf67" />

## Caracteristicas

- **Tablero Kanban** con 3 columnas: Pendiente, En Proceso, Finalizada
- **Notas visuales** — cada tarea es un post-it con texto + dibujo superpuesto
- **Toggle Escribir/Dibujar** — alterna entre tipear texto y trazar con el mouse
- **5 colores de trazo** y 3 grosores para el canvas
- **Borrador por trazo** y limpieza total del canvas
- **Subtareas** con checkboxes, agregar y eliminar
- **Miniatura en las tarjetas** — cada card del tablero muestra un preview de la nota con texto y dibujos
- **Persistencia local** — los datos se guardan en JSON y sobreviven al reinicio de la app
- **Tema oscuro** con paleta coherente

## Arquitectura

El proyecto sigue **Clean Architecture + MVVM**:

```
composeApp/src/jvmMain/kotlin/com/kanvatask/app/
├── domain/          → Modelos puros, interfaces, casos de uso
│   ├── model/       → Task, Subtask, DrawStroke, DrawPoint, TaskStatus
│   ├── repository/  → TaskRepository (interfaz)
│   └── usecase/     → GetTasks, CreateTask, UpdateTask, DeleteTask
├── data/            → Implementacion de persistencia
│   ├── dto/         → DTOs serializables (kotlinx.serialization)
│   ├── mapper/      → Domain <-> DTO
│   ├── local/       → LocalTaskDataSource (JSON + file system)
│   └── repository/  → TaskRepositoryImpl
├── di/              → Inyeccion de dependencias manual
└── presentation/    → UI con Compose
    ├── state/       → UI state models (BoardUiState, TaskUi, etc.)
    ├── viewmodel/   → BoardViewModel
    └── ui/
        ├── theme/   → Colores, tipografia, tema Material 3
        ├── board/   → BoardScreen, KanbanColumn, TaskCard, CreateTaskDialog
        └── detail/  → TaskDetailPanel, DrawingCanvas, CanvasToolbar, SubtaskList
```

**Reglas de capas:**
- Los Composables no contienen logica de negocio
- El ViewModel expone `StateFlow<UiState>` y nunca importa la capa data directamente
- Los modelos de dominio son Kotlin puro sin dependencias de plataforma
- Cada UseCase tiene una unica responsabilidad

## Stack tecnologico

| Componente | Tecnologia |
|---|---|
| Lenguaje | Kotlin 2.3.0 |
| UI | Compose Multiplatform 1.10.0 (Desktop) |
| Diseño | Material 3 |
| Serializacion | kotlinx.serialization 1.8.1 |
| Arquitectura | MVVM + Clean Architecture |
| Canvas | Compose Canvas API + pointerInput |
| Persistencia | JSON local (un archivo por tarea) |

## Requisitos

- JDK 17 o superior
- Gradle 8.x (incluido via wrapper)

## Como ejecutar

```bash
# Clonar el repositorio
git clone https://github.com/ADRIELCELSOROSALES/KanvaTask.git
cd KanvaTask

# Ejecutar la aplicacion
./gradlew run
```

La ventana de KanvaTask se abrira directamente en tu escritorio. No necesitas emulador — es una aplicacion nativa de escritorio.

## Almacenamiento

Los datos se guardan en `~/.kanvatask/tasks/` como archivos JSON individuales por tarea. Incluyen titulo, texto, subtareas y todos los trazos de dibujo serializados.

## MVP — Alcance actual

| Funcionalidad | Estado |
|---|---|
| Crear tarea | Done |
| Eliminar tarea | Done |
| Mover entre columnas | Done |
| Detalle con nota sticky | Done |
| Texto editable | Done |
| Dibujo sobre texto | Done |
| Borrador / limpiar canvas | Done |
| Subtareas con checkboxes | Done |
| Persistencia local JSON | Done |
| Preview miniatura en cards | Done |

## Licencia

Este proyecto es de codigo abierto. Libre para uso personal y educativo.
