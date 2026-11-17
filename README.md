# Parcial 2 - Aplicación Móvil Karting Team (Maggio Kart)

## Datos de la Entrega
- Materia: Aplicaciones Móviles
- Institución: Escuela Da Vinci
- Alumna: Micaela Bursese
- Comisión: ACN4AV
- Proyecto: Karting Team App - Equipo Maggio Kart

## Descripción del Proyecto
Aplicación Android para equipos de karting. Reúne en un solo lugar las métricas de la última sesión, las sensaciones del piloto y la configuración (setup) del kart en cada tanda, para poder revisarlas y compararlas después.

La app está pensada a partir de un equipo real (Maggio Kart, categoría General Livianos, competencia ProKart) y usa sus valores de referencia: tope de temperatura del motor de 50 °C (ideal 48-49 °C) y presión ideal de 950 gr por neumático.

## Mockup y Prototipo
![Mockup de la Aplicación](Mockup/mockupact.png)

## Capturas de la App
| Principal | Métricas (Vueltas) | Métricas (Motor y gomas) |
| --- | --- | --- |
| ![Principal](capturas/principal.png) | ![Vueltas](capturas/metricas_vueltas.png) | ![Motor y gomas](capturas/metricas_motor.png) |

| Experiencia | Setup del kart | Firestore |
| --- | --- | --- |
| ![Experiencia](capturas/experiencia.png) | ![Setup](capturas/setup.png) | ![Firestore](capturas/firestore.png) |

## Arquitectura y Tecnologías Utilizadas
- Lenguaje: Java
- Vistas y Diseño (UI):
  - `ConstraintLayout` para estructuras de pantalla adaptables.
  - `ScrollView` para soporte en diferentes tamaños de pantalla.
  - `LinearLayout`, `FrameLayout` y tarjetas con fondos propios (`bg_card`, `bg_button_red`, `bg_pill_button`).
  - Vistas generadas dinámicamente desde código Java.
  - Vista personalizada `LineChartView`, que dibuja un gráfico de línea con `Canvas`.
  - Tipografía Barlow desde `res/font`.
- Librerías:
  - **Glide**: carga de la foto del piloto desde una URL.
  - **Firebase Cloud Firestore**: guardado y lectura de los setups en la nube.
- Estructura de Actividades:
  - `MainActivity`: pantalla principal con el piloto, estadísticas, progreso de temporada y menú de navegación.
  - `MetricasActivity`: métricas de la última sesión en dos pestañas (Vueltas y Motor y gomas).
  - `ExperienciaActivity`: bitácora de sensaciones con fecha, tipo de sesión y comentario.
  - `SetupActivity`: formulario del setup del kart, con guardado en Firestore.
  - `LineChartView`: vista personalizada del gráfico.

## Funcionalidades Destacadas
- Navegación entre pantallas con `Intent`, y envío de datos con `putExtra` (la principal le pasa el nombre del piloto a Setup).
- **Glide:** la foto del piloto se descarga por URL, con imagen local de respaldo si falla la conexión.
- **Barra de progreso de temporada** creada por código (4 de 6 carreras).
- **Métricas:** tiempos por vuelta, temperatura del motor (40-49 °C) y presión de los cuatro neumáticos. Cada neumático se marca en azul si está a ±10 gr de los 950 gr ideales y en naranja si se aleja.
- **Experiencia:** `DatePickerDialog`, `RadioGroup` y tarjetas dinámicas con cada nota publicada.
- **Setup del kart:** setup usado (1 a 4), corona, presiones en frío y caliente, neumáticos, altura de eje, tensores y notas. Valida que corona y neumáticos estén completos.
- **Firestore:** cada setup se guarda en la colección `setups` y se vuelve a cargar al abrir la pantalla, así se conserva al cerrar la app.
- Validación de campos y control de errores con mensajes `Toast`.
- Colores, textos y medidas centralizados en `colors.xml`, `strings.xml` y `dimens.xml`.

## Novedades respecto del Parcial 1
- Pantalla nueva: **Setup del kart**.
- Rediseño completo de las cuatro pantallas con la estética de la versión web (fondo oscuro, Barlow Condensed itálica, tarjetas con borde fino, acento naranja).
- Gráfico de línea propio dibujado con `Canvas`.
- Datos de temperatura y presión ajustados a los valores reales del equipo.
- Carga de imágenes con Glide.
- Persistencia de setups con Firestore.

## Cómo ejecutar el proyecto
1. Abrir el proyecto en Android Studio y esperar el *Sync* de Gradle.
2. El archivo `app/google-services.json` ya está incluido y conecta la app con el proyecto de Firebase `karting-team`.
3. Ejecutar en un emulador o dispositivo con conexión a internet (necesaria para Glide y Firestore).

## Próximos pasos
- Guardar también la bitácora de Experiencia en Firestore.
- Comparar carreras lado a lado (hasta tres).
- Roles y login con Firebase Auth: piloto, mecánico, encargado de métricas y dueño, con permisos distintos.
- Cerrar las reglas de Firestore, que hoy están en modo de prueba, para que cada usuario acceda solo a sus datos.
