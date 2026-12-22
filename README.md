# Maggio Kart – Karting Team

App Android (Java y XML) para el equipo de karting **Maggio Kart** (categoría General Livianos, competencia ProKart). Reúne en un solo lugar las métricas, las sensaciones, el setup y las reparaciones del kart de un piloto, con cuentas de usuario y datos guardados en la nube.

**Final de Aplicaciones Móviles** · Escuela Da Vinci · Comisión ACN4AV · Trabajo individual de Micaela Bursese · Profesor: Sergio Medina

## Funcionalidades

- **Login y Registro** con Firebase Authentication (correo y contraseña). Al registrarse se guarda el perfil (nombre, correo y rol: piloto, mecánico o dueño) y se envía un correo de verificación.
- **Principal** con saludo según el usuario, estadísticas del piloto, foto cargada por URL con Glide, barra de progreso de temporada y cierre de sesión.
- **Métricas** con la última sesión guardada: tiempo por vuelta, temperatura del motor y presión de neumáticos, con un gráfico de línea propio dibujado con Canvas.
- **Cargar sesión** para guardar tiempos de vuelta, temperaturas y presiones reales.
- **Experiencia**: bitácora de sensaciones del piloto.
- **Setup del kart** con clima actual por ciudad, traído de internet con Retrofit.
- **Taller**: registro de roturas, reparaciones y cambios de piezas.

## Pantallas y navegación

Login ⇄ Registro → Principal → Métricas (→ Cargar sesión) · Experiencia · Setup del kart · Taller. Cada pantalla vuelve a la anterior con el botón Volver, y "Cerrar sesión" lleva a Login.

El informe con captura y flujo de cada pantalla está en la carpeta [`informe`](informe/informe-final-am-bursese.pdf).

## Tecnologías

- Java, XML, ConstraintLayout, LinearLayout y ScrollView
- Firebase Authentication
- Cloud Firestore
- Retrofit y Gson, con la API gratuita de Open-Meteo (clima y búsqueda de ciudades)
- Glide, para imágenes desde URL
- Vista personalizada `LineChartView` con Canvas
- Colores, strings y dimens centralizados, con tema claro y oscuro

## Datos en Firestore

| Colección | Contenido |
| --- | --- |
| `usuarios` | Perfil de cada cuenta: nombre, correo, rol y fecha de creación |
| `sesiones` | Sesiones de pista: fecha, tipo, tiempos de vuelta, temperaturas y presiones |
| `experiencias` | Bitácora: tipo de sesión, fecha y comentario |
| `setups` | Configuración del kart, clima y estado de la pista |
| `taller` | Roturas, reparaciones y cambios: fecha, tipo, pieza, detalle y costo |

Las reglas de Firestore solo permiten leer y escribir a usuarios con sesión iniciada.

## Cómo ejecutarla

1. Clonar el repositorio y abrirlo con Android Studio.
2. Agregar en la carpeta `app/` el archivo `google-services.json` del proyecto de Firebase `karting-team`.
3. Sincronizar Gradle y ejecutar en un emulador o dispositivo con internet.
4. Crear una cuenta desde la pantalla de Registro.

## Convención de commits

Se usan commits convencionales: `feat:`, `fix:`, `style:`, `docs:` y `chore:`.
