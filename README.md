# 🛒 Supermercado AVAS
 
Aplicación móvil para Android desarrollada con **Kotlin** y **Jetpack Compose** como proyecto de la asignatura Desarrollo de Aplicaciones Moviles.
 
## 📌 Descripción del negocio
 
**Supermercado AVAS** es un supermercado que ofrece productos de consumo diario: lácteos, frutas, granos, bebidas, panadería y productos de despensa. Su identidad visual se basa en el **verde** y el **naranja** (ofertas y acciones importantes), con tarjetas redondeadas, fotos de productos y un banner de domicilio gratis.
 
## 🎯 Objetivo de la aplicación
 
Permitir que el cliente pueda buscar productos, guardar sus favoritos y armar su pedido, viendo en todo momento cuánto va a pagar, incluyendo el costo del domicilio y los descuentos por cupón. Además, el negocio puede administrar su catálogo y sus cupones, y consultar el historial de pedidos.
 
## 📸 Capturas de pantalla
 
| Inicio | Favoritos | Carrito |
|:---:|:---:|:---:|
| ![Inicio](Inicio.jpeg) | ![Favoritos](Favoritos.jpeg) | ![Carrito](Carrito.jpeg) |
 
| Pedidos | Gestión |
|:---:|:---:|
|![Pedidos](Pedidos.jpeg) | ![Gestion](Gestion.jpeg) |
 
## 🏗️ Arquitectura y estructura del proyecto
```
com.example.miprimeraaplicacion
├── data
│   ├── local          Entidades, DAOs y SupermercadoDatabase (Room)
│   ├── remote         Retrofit: MockAPI (productos) y Open-Meteo (clima)
│   └── repository     Supermercado / RemoteProduct / User / Weather
├── model              ProductItem, RemoteProduct, WeatherInfo
├── sensors            ShakeDetector (acelerómetro)
├── camera             ProductCameraPanel (CameraX)
├── viewmodel          Supermercado / Session / RemoteProduct / Weather (StateFlow) y sus Factory
├── ui
│   ├── components     Componentes reutilizables (tarjetas, selector de cantidad...)
│   └── screens        Pantallas Compose
├── util               Constantes, totales, ApiConfig, Roles, errores y fotos
└── MainActivity.kt    Configuración de Room/Retrofit, sesión y navegación (NavHost)
```
 
**Flujo de datos:** Pantalla (Compose) → ViewModel → Repository → DAO → Room (local) o Retrofit (APIs). La base de datos expone los datos con Flow, el ViewModel los convierte en StateFlow y las pantallas se actualizan solas al recolectarlos con collectAsStateWithLifecycle.
 
## 🗄️ Base de datos Room
Base de datos `supermercado_v2.db` (versión 2) con 8 entidades relacionadas:
 
| Entidad | Descripción | Relación |
|---|---|---|
| `CategoryEntity` | Categorías de productos (nombre y emoji) | 1 categoría → N productos |
| `ProductEntity` | Productos con precio, oferta, emoji y foto (`photoPath`) | `categoryId` → `CategoryEntity` (`@ForeignKey`) |
| `CouponEntity` | Cupones de descuento (código, porcentaje, activo) | Independiente |
| `UserEntity` | Usuarios de prueba (nombre y correo) | 1 usuario → N favoritos, carrito y pedidos |
| `FavoriteEntity` | Favoritos de cada usuario | Clave compuesta `userId + productId` |
| `CartItemEntity` | Carrito de cada usuario (cantidad por producto) | Clave compuesta `userId + productId` |
| `OrderEntity` | Pedidos de cada usuario (fecha, subtotal, descuento, domicilio, total) | `userId` → `UserEntity`; 1 pedido → N ítems |
| `OrderItemEntity` | Productos comprados en cada pedido | `orderId` → `OrderEntity` (`@ForeignKey`) |
 
## 📱 Navegación
Primero aparece el **inicio de sesión**. Con sesión iniciada, Navigation Compose (NavController + NavHost) ofrece una barra inferior y pantallas de formulario:
 
1. Inicio
2. Favoritos
3. Carrito
4. Pedidos
5. Gestión (pestañas Productos, En línea ☁️ y Cupones) — **solo administradora**
6. Formulario de producto (registrar/editar, con cámara)
7. Formulario de producto en línea (crear/editar en MockAPI)
## ⚙️ Funcionalidades
 
### 1️⃣ Trabajada en clase: búsqueda, filtrado y cantidades
 
- **Buscador** de productos por nombre: la lista se actualiza al instante.
- **Agregar al carrito** y ajustar cantidades con los botones `-` y `+`.
- El contador del carrito (barra superior e inferior) se actualiza automáticamente.
- Como extra, las **categorías** son seleccionables para filtrar los productos; al tocarlas de nuevo se vuelve a ver todo.
### 2️⃣ Nueva: Favoritos ❤️
 
- Cada producto tiene un corazón que se marca y desmarca.
- La pantalla **Favoritos** muestra solo los productos marcados, y el ícono de la barra inferior muestra una insignia con la cantidad.
- Ambas pantallas comparten el mismo estado, por lo que siempre están sincronizadas.
### 3️⃣ Nueva: Total con cupón y domicilio 🏷️🚚
 
- Cálculo automático de subtotal, descuento y total del pedido.
- Cupón `AVAS10`: aplica un 10 % de descuento. Si el código no es válido, se muestra un error.
- Domicilio: cuesta $5.000, pero es gratis desde $50.000; la app indica cuánto falta para lograrlo.
- Al presionar Finalizar compra aparece un mensaje con el valor pagado y el carrito queda vacío.
## ⚙️ Funcionalidades nuevas, segundo corte
### 1️⃣ Registro de productos (formulario)
**Ruta:** Gestión → Productos → ➕ Registrar producto. Completa el nombre, el precio y elige una categoría; opcionalmente escribe un emoji propio y marca si está en oferta. El formulario valida que el nombre no esté vacío, que el precio sea mayor a 0 y que se elija una categoría.
**Comprobar:** vuelve a Inicio, el producto aparece en el catálogo.
 
### 2️⃣ Consulta de productos y categorías almacenados
**Ruta:** Inicio y Gestión → Productos. Los productos y categorías se leen desde Room y se muestran con su precio, categoría, calificación y etiqueta de oferta.
 
### 3️⃣ Edición de productos
**Ruta:** Gestión → Productos → ✏️ Editar en un producto. Cambia el precio (o cualquier otro dato) y guarda.
**Comprobar:** el nuevo precio se ve en Inicio y en el carrito.
 
### 4️⃣ Eliminación de productos
**Ruta:** Gestión → Productos → 🗑️ Eliminar → confirmar en el diálogo.
**Comprobar:** el producto desaparece de Inicio, Favoritos y Carrito.
 
### 5️⃣ Cupones administrables desde la base de datos
**Ruta:** Gestión → Cupones. Crea un cupón (por ejemplo VERANO15 con 15 %), actívalo o desactívalo con el interruptor, o elimínalo. No permite códigos repetidos ni porcentajes fuera de 1–100.
**Comprobar:** en Carrito escribe el código y pulsa Aplicar: se aplica el descuento. Un cupón inactivo o inexistente muestra «Cupón no válido».
 
### 6️⃣ Historial de pedidos y estadísticas
**Ruta**: Carrito → Finalizar compra → pestaña Pedidos. Cada compra queda registrada con fecha, productos, cupón usado y total. En la parte superior se muestran estadísticas: pedidos realizados, total gastado, promedio por pedido y pedido más grande.
 
### 7️⃣ Favoritos y carrito persistentes
**Ruta:** Inicio → toca el ❤️ y 🛒 Agregar en varios productos.
**Comprobar la persistencia:** cierra la aplicación por completo, ábrela de nuevo y verifica que los favoritos y el carrito se conservan.
 
## ⚙️ Funcionalidades nuevas, tercer corte (proyecto final)
 
### 👤 Inicio de sesión y multiusuario
Al abrir la app aparece el login con **usuarios de prueba** (guardados en Room, funcionan sin internet):
 
| Usuario | Correo |
|---|---|
| Alecsandra Valencia | alecsandra@avas.com |
| Carlos Gómez | carlos@avas.com |
| María Rodríguez | maria@avas.com |
 
**Roles:** Alecsandra es **administradora** y es la única que ve la pestaña **⚙️ Gestión** (catálogo local, catálogo en línea, cupones y fotos). Carlos y María son **clientes**: compran, usan favoritos y ven sus pedidos.
 
**Datos que dependen del usuario activo:** favoritos, carrito y pedidos (tablas `favorites`, `cart_items` y `orders` con `userId`). Al tocar **Salir** e iniciar con otro usuario no se ve nada del anterior. El nombre del usuario activo aparece en la barra superior.
 
### ☁️ API propia (MockAPI) — CRUD remoto
**Ruta (administradora):** Gestión → pestaña **En línea ☁️**. Recurso `products` con Retrofit + Repository + ViewModel:
GET (lista y 🔄), POST (➕ Nuevo), PUT (✏️ Editar), DELETE (🗑️ con confirmación). También se puede **⬇️ Importar** un producto (o todos) al catálogo local de Room.
Maneja carga, lista vacía, error de red con **Reintentar** y evita envíos duplicados (`isSaving`).
 
### 🌦️ Segunda API (Open-Meteo, clima)
**Dónde:** tarjeta en Inicio y en Carrito. Consulta el clima de Pereira (GET, sin llave) para avisar al cliente si **el domicilio podría demorar por lluvia**. Estados: cargando, datos, sin datos y error con reintento.
 
### 📳 Sensor: acelerómetro
**Ruta:** Carrito (con productos). **Agita el teléfono** → aparece «¿Vaciar carrito?» con confirmación. Comprueba que el sensor exista (si no, avisa y queda el botón), registra el listener solo con la pantalla visible (ON_START/ON_STOP) y lo libera al salir.
 
### 📸 Cámara y fotografía recuperable
**Ruta (administradora):** Gestión → Productos → Registrar/Editar → **📷 Tomar foto** (CameraX). La foto se guarda en el almacenamiento de la app y su ruta en Room (`photoPath`); se ve en Inicio, Favoritos, Carrito y Gestión, incluso después de reiniciar.
 
### 🎤 Búsqueda por voz
**Ruta:** Inicio → botón 🎤 dentro del buscador. Abre el reconocimiento de voz de Android, el texto dicho se escribe en el buscador y los productos se filtran al instante. Si el dispositivo no tiene el servicio de voz, muestra un aviso en vez de fallar. Normalmente requiere internet.
 
### 💰 Presupuesto inteligente
**Ruta:** Inicio (barra fija superior) y Carrito. El usuario fija cuánto quiere gastar; la app muestra lo **gastado** (total del carrito con descuento y domicilio), lo que **le queda** y una barra de progreso. Si se pasa, muestra «Te pasaste por…» en rojo. La barra de Inicio queda fija mientras se desplaza el catálogo; al tocarla se puede cambiar o quitar el presupuesto, no se guarda al cerrar la app.
 
## ▶️ Instrucciones para ejecutar el proyecto
 
**Requisitos:** Android Studio (versión reciente), internet para sincronizar Gradle y un emulador o dispositivo Android (con cámara para probar las fotos).
 
1. Clona el repositorio:
```bash
   git clone https://github.com/alecsandravalencia/Supermercado-AVAS.git
```
2. Abre la carpeta del proyecto con **Android Studio**.
3. Espera a que **Gradle** sincronice las dependencias.
4. Selecciona un emulador o conecta un dispositivo con la depuración USB activada.
5. Presiona **Run ▶** para compilar e instalar la app.
## 📦 APK
El archivo .apk instalable se encuentra en:
```
https://github.com/alecsandravalencia/Supermercado-AVAS/releases/tag/V3.0
```
 
## 👤 Autora
 
**Alecsandra Valencia** — Asignatura Desarrollo de Aplicaciones Móviles
 
