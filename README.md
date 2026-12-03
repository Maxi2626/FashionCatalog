# FashionCatalog

Aplicación Android de catálogo de ropa, desarrollada como proyecto académico para la materia **Programación 3**.

La app consume la API pública DummyJSON, guarda los productos en una base de datos local con Room y sigue mostrando el catálogo cuando el dispositivo no tiene conexión.

## Funcionalidades

**Pantalla de catálogo**

- Lista de prendas con imagen, nombre, marca, categoría y precio. La marca se muestra solo cuando la API la informa; si no, aparece "Sin marca".
- Barra de búsqueda por nombre.
- Filtro por categoría (mens-shirts, mens-shoes, womens-dresses y tops).
- La búsqueda y el filtro de categoría se pueden combinar.
- Indicador de carga, manejo de errores y mensaje cuando no hay productos.
- Botón Reintentar cuando falla la conexión y no hay productos guardados.

**Pantalla de detalle**

- Imagen, nombre, marca (o "Sin marca" si la API no la informa), precio y categoría.
- Descripción completa.
- Talles disponibles.

**Funcionamiento sin conexión**

- Room es la fuente principal de lectura: la pantalla siempre muestra lo que hay guardado en la base.
- Si la API no responde, los productos ya guardados se mantienen y siguen disponibles.

La app no incluye carrito de compras, pagos ni registro de usuarios: es un catálogo, no una tienda virtual.

## Tecnologías

| Tecnología | Uso |
|---|---|
| Kotlin | Lenguaje de la aplicación |
| XML y Fragments | Interfaz de usuario (sin Jetpack Compose) |
| RecyclerView | Lista de productos |
| Retrofit y Gson | Consumo de la API REST y conversión de JSON a objetos |
| Room y KSP | Base de datos local |
| Coroutines, Flow y StateFlow | Operaciones asíncronas y observación de datos |
| ViewModel | Estado de la interfaz |
| Coil | Carga de imágenes |

No se usa Hilt ni otra herramienta de inyección de dependencias, y la navegación entre pantallas se hace con `FragmentManager`.

## Arquitectura

El proyecto está organizado por capas. La pantalla solo se comunica con el ViewModel, el ViewModel con el Repository, y el Repository es el único que conoce la API y la base de datos.

```
API (DummyJSON)
     |  Retrofit + Gson
     v
ProductDto --> ProductRepository --> ProductEntity --> Room
                      ^                                  |
                      |                  Flow (avisa los cambios)
                      |                                  v
ViewModel (StateFlow) <-- Product <-- ProductRepository <-
     |
     v
Fragment --> ProductAdapter --> RecyclerView
```

### Estructura de paquetes

```
com.example.fashioncatalog
├── data
│   ├── api          ProductApi, RetrofitClient
│   ├── dto          ProductDto, ProductsResponse
│   ├── database     AppDatabase, ProductDao, ProductEntity
│   └── repository   ProductRepository
├── model            Product
├── ui
│   ├── catalog      CatalogFragment, CatalogViewModel
│   ├── detail       DetailFragment, DetailViewModel
│   └── adapter      ProductAdapter
├── utils            Constantes
└── MainActivity
```

### Estados de la pantalla del catálogo

El `CatalogViewModel` expone un `StateFlow` con uno de estos cuatro estados:

| Estado | Cuándo ocurre |
|---|---|
| `Cargando` | No hay productos guardados y se está consultando la API |
| `Exito` | Hay productos en Room, o la lista llegó vacía |
| `SinConexion` | Falló la red y no hay productos guardados |
| `Error` | Falló otra cosa y no hay productos guardados |

Si Room ya tiene productos, un fallo de conexión no cambia el estado a error: se siguen mostrando los productos guardados.

## API utilizada

Los productos se obtienen de [DummyJSON](https://dummyjson.com/docs/products), con el endpoint:

```
https://dummyjson.com/products/category/{categoria}
```

Se descargan las categorías `mens-shirts`, `mens-shoes`, `womens-dresses` y `tops`, que dan un total de 20 productos.

**Aclaraciones**

- DummyJSON es una API de prueba: sus productos y precios son ficticios.
- No todos los productos traen marca (por ejemplo, algunos vestidos y tops no la informan). En ese caso el campo es nulo en la API y la app muestra "Sin marca".
- La API no incluye talles. Los asigna el `ProductRepository` según la categoría (función `tallesParaCategoria`), y son datos locales de ejemplo.

## Requisitos para ejecutar el proyecto

- Android Studio (desarrollado con Quail 1 | 2026.1.1).
- JDK incluido con Android Studio.
- Dispositivo o emulador con Android 7.0 (API 24) o superior.
- Conexión a internet en la primera ejecución, para descargar los productos.

Versiones principales: Android Gradle Plugin 9.2.1, Gradle 9.4.1, `compileSdk` 37, `targetSdk` 36, `minSdk` 24, Room 2.8.4, KSP 2.3.14, Retrofit 3.0.0, Coil 2.7.0, Coroutines 1.10.2, Lifecycle 2.11.0 y Fragment 1.9.1.

## Cómo ejecutarlo

1. Clonar el repositorio:

   ```
   git clone https://github.com/Maxi2626/FashionCatalog.git
   ```

2. Abrir la carpeta del proyecto con Android Studio y esperar a que Gradle termine de sincronizar.
3. Si Android Studio lo solicita, instalar el SDK de Android 37 desde **Tools > SDK Manager**.
4. Elegir un emulador o conectar un dispositivo y presionar **Run**.

## Cómo probar el funcionamiento sin conexión

1. Ejecutar la app con internet para que se guarden los productos.
2. Activar el modo avión y cerrar la app por completo.
3. Volver a abrirla: el catálogo, la búsqueda, los filtros y el detalle siguen funcionando con los datos guardados.

Las imágenes sin conexión solo se muestran si Coil las tenía guardadas en su caché de una carga anterior.

## Pruebas realizadas

- Consumo de la API y conversión de JSON a objetos.
- Inserción y consulta de productos en Room.
- Catálogo disponible sin conexión después de haber descargado los productos.
- Estado sin conexión y sin datos, con botón Reintentar.
- Búsqueda, filtro por categoría y combinación de ambos.
- Mensaje cuando la búsqueda no tiene resultados.
- Navegación entre catálogo y detalle, con los filtros conservados al volver.
- Rotación de pantalla en el catálogo y en el detalle.

## Materia

Programación 3.
