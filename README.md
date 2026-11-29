# Lab08 · Gestor de tareas con Room, MVVM y UDF

## Ejercicio 1: Rediseño Estilo Google Tasks y Funcionalidades Adicionales

Se ha rediseñado la vista principal inspirada en la interfaz de **Google Tasks**:
- **Diseño estilo Google Tasks:** Encabezado con icono representativo, selector de filtros mediante chips ("Todas", "Pendientes", "Completadas"), casillas de verificación circulares, texto tachado para tareas completadas, sección desplegable para tareas completadas y un Botón de Acción Flotante (FAB).
- **Característica 1 - Editar tareas:** Permite modificar el nombre o descripción de cualquier tarea existente mediante un diálogo emergente interactivo que actualiza el registro correspondiente en la base de datos Room.
- **Característica 2 - Eliminar tareas (individual):** Permite eliminar tareas de manera individual haciendo clic en el icono de papelera de cada elemento con un diálogo de confirmación.

## Arquitectura

**Modelo.** La entidad `Task`, el DAO y la base de datos Room guardan las tareas en `task_db`.

**ViewModel.** `TaskViewModel` recibe eventos de la pantalla, llama al DAO y expone un `StateFlow<TaskUiState>`.

**Vista.** Jetpack Compose observa el estado teniendo en cuenta el ciclo de vida. Cuando el usuario escribe, agrega, marca o borra una tarea, la vista envía un evento al ViewModel. Room emite la lista actualizada y la vista la vuelve a mostrar. Este recorrido implementa el flujo de datos unidireccional (UDF).

## Investigación sobre las entidades de Room

| Tipo Kotlin | Almacenamiento habitual en SQLite |
| --- | --- |
| `Int`, `Long` | `INTEGER` |
| `Boolean` | `INTEGER`, con 0 y 1 para falso y verdadero |
| `Float`, `Double` | `REAL` |
| `String` | `TEXT` |
| `ByteArray` | `BLOB` |
| Un tipo nullable como `String?` | Admite `NULL` además del tipo de la columna |

`@Entity(tableName = ...)` define el nombre de la tabla. `@PrimaryKey(autoGenerate = true)` permite asignar un identificador automático. Para una clave compuesta se usa `primaryKeys` en `@Entity`. `@ColumnInfo` cambia el nombre de una columna o configura su valor predeterminado en SQL. Un `Index` ayuda a buscar y ordenar por columnas. Con `unique = true` también impide duplicados en las columnas indexadas. `ForeignKey` permite referenciar una fila de otra tabla y `@Ignore` excluye propiedades del almacenamiento.

Para tipos complejos se puede usar un conversor. Por ejemplo, un `@TypeConverter` puede convertir `Date` a `Long` al guardar y reconstruir la fecha al consultar. En Lab08 bastan un entero, un texto y un booleano.

Fuentes: [Entidades de Room](https://developer.android.com/training/data-storage/room/defining-data) · [Conversores](https://developer.android.com/training/data-storage/room/referencing-data) · [Tipos de SQLite](https://www.sqlite.org/datatype3.html)

## ¿Por qué usamos suspend?

Una función `suspend` puede pausar su corrutina y devolver el control mientras espera un resultado. Room ejecuta de manera asíncrona las operaciones puntuales suspendibles del DAO, como insertar, actualizar o eliminar. En el ViewModel se llaman con `viewModelScope.launch` para que la interfaz siga respondiendo.

La consulta observable de este proyecto devuelve `Flow<List<Task>>`. Se declara sin `suspend` porque devuelve un flujo que Room ejecuta al recolectarlo y actualiza cuando cambia la tabla.

Fuente: [Consultas asíncronas en Room](https://developer.android.com/training/data-storage/room/async-queries)

## Ejemplo de DAO de un proyecto real

En **Now in Android**, `NewsResourceDao` trabaja con los recursos de noticias de la base local. Su documentación describe cómo el repositorio sincroniza los resultados de la red con Room mediante inserciones, actualizaciones y eliminaciones. La consulta `getNewsResources` devuelve un `Flow`; cuando la base cambia, los resultados nuevos llegan al repositorio. Ese patrón permite que la pantalla observe datos locales mientras la sincronización se realiza por separado. En Lab08 se aplica la misma idea a la lista de tareas.

Fuentes: [Archivo NewsResourceDao.kt](https://github.com/android/nowinandroid/blob/main/core/database/src/main/kotlin/com/google/samples/apps/nowinandroid/core/database/dao/NewsResourceDao.kt) · [Arquitectura de Now in Android](https://github.com/android/nowinandroid/blob/main/docs/ArchitectureLearningJourney.md)

## ¿Qué cambiaría con LiveData?

Podríamos exponer un `LiveData<TaskUiState>` desde el ViewModel y usar `observeAsState()` en Compose, con la dependencia `androidx.compose.runtime:runtime-livedata`. LiveData entrega actualizaciones a observadores activos del ciclo de vida. En Lab08 usamos `StateFlow` con `collectAsStateWithLifecycle()` para respetar el ciclo de vida y combinar el flujo de Room con el estado del formulario mediante `combine`.

Ejemplo alternativo para el ViewModel, convirtiendo el flujo existente con la extensión `asLiveData` de Lifecycle:

```kotlin
val uiStateLiveData = uiState.asLiveData()
```

Y en Compose, con la extensión `observeAsState`:

```kotlin
val state by viewModel.uiStateLiveData.observeAsState(TaskUiState())
```

Fuente: [Descripción general de LiveData](https://developer.android.com/topic/libraries/architecture/livedata?hl=es-419)

## Demostración para el informe

1. En Android Studio, abre la carpeta que contiene `settings.gradle.kts`, sincroniza y ejecuta `app` en el Pixel 10.
2. Agrega dos tareas y pulsa **Pendiente** en una. Captura ambas tareas con sus estados distintos.
3. Cierra y vuelve a abrir la app. Comprueba que se conservan las tareas y sus estados.
4. En **View → Tool Windows → App Inspection → Database Inspector**, selecciona `com.example.lab08` y abre `task_db → tasks`. Captura las filas con `id`, `description` e `is_completed`.
5. Pulsa **Eliminar todas las tareas**, confirma y captura la lista vacía.

Room usa la versión 2.8.5 para evitar el problema de metadatos de Kotlin 2.2 del laboratorio anterior. Lifecycle tiene su propia versión. El código conserva Kapt mediante el plugin compatible con AGP 9.
