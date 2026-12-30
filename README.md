# RataGym

Registrá tus series, controlá el descanso y compará tus marcas por ejercicio. RataGym funciona sin conexión y guarda el historial en tu teléfono.

**[Descargar RataGym 0.6.0 para Android](RataGym.apk)** · [Guía de instalación](docs/INSTALACION.md) · [Compilar desde el código](docs/COMPILAR.md)

Android 9 o posterior · ARM64 · APK de prueba firmada · 42,5 MiB

<p align="center">
  <img src="docs/img/inicio.png" alt="Inicio con el calendario y las rutinas de RataGym" width="285">
  &nbsp;
  <img src="docs/img/progreso.png" alt="Progreso del press de banca con la carga relativa y el historial de series" width="285">
</p>

Las capturas muestran datos de ejemplo del emulador. La pantalla de inicio corresponde a la versión 0.2 y la de progreso a la 0.3.

## Mis rutinas

En **Entrenar**, tocá **＋ Crear rutina** debajo de **Mis rutinas**. Podés guardar varias sin reemplazar las anteriores. Para armar la del miércoles directamente, tocá la **X** del calendario. Si ya hay una asignada, elegí **Crear otra rutina**.

Marcá uno o varios días para repetir la rutina cada semana. Sin días marcados, quedará disponible sin día fijo. Podés cambiar los días desde el lápiz del detalle. Para reutilizar ejercicios y objetivos, tocá **Duplicar rutina**, elegí un nombre y los días de la copia, y guardala. La original se mantiene intacta.

<p align="center">
  <img src="docs/img/crear.png" alt="Crear rutina con una rutina ya guardada" width="265">
  &nbsp;
  <img src="docs/img/miercoles.png" alt="Rutina del miércoles con dos ejercicios" width="265">
</p>

En el editor, tocá **Añadir ejercicios**. Tocá una fila o mantenela presionada para marcarla. Volvé a tocarla para quitarla de la selección. Podés buscar, cambiar de zona y abrir la técnica con el ícono de información sin perder lo marcado. El botón inferior indica cuántos ejercicios vas a añadir. Confirmá una sola vez y ajustá los objetivos de cada ejercicio desde el editor. Al terminar, tocá **Guardar rutina**.

El detalle muestra las zonas musculares y las series totales por zona. Cada ejercicio aparece una vez, bajo la primera zona indicada por el catálogo. Los números conservan la posición en la que vas a entrenar, incluso si alternás zonas.

<p align="center">
  <img src="docs/img/rutina.png" alt="Rutina de empuje separada en pecho, hombros y brazos" width="265">
  &nbsp;
  <img src="docs/img/seleccion.png" alt="Selector con tres ejercicios marcados entre distintos filtros" width="265">
</p>

## Registrar el peso y el cardio

**Fuerza.** En una sesión, debajo de **Peso levantado (kg)**, tocá **+2,5**, **+5** o **+10** para sumar kilos. Los tres botones de abajo restan las mismas cantidades. Desde cero, dos toques en +10 y uno en +2,5 dejan 22,5 kg. También podés escribir el valor. Revisá las repeticiones y tocá **Registrar serie** para guardar el peso y comenzar el descanso. Para corregir una serie usá el lápiz, incluso desde el historial.

En el editor de rutinas podés elegir un **Peso inicial** por ejercicio. Dejalo vacío para recuperar el último peso registrado. La próxima serie parte del peso de la anterior.

**Cardio.** En **Añadir ejercicios → Cardio**, elegí bicicleta estática, cinta de correr o escalera eléctrica. Cada máquina tiene un objetivo editable de 10 minutos por defecto. Durante la sesión, ajustá los minutos realizados con los botones de 1 y 5 minutos o escribilos. Tocá **Registrar minutos**. Si repetís la misma máquina, indicá el total de la sesión y tocá **Actualizar minutos**. El nuevo total reemplaza al anterior. En **Progreso** podés ver y corregir los minutos por máquina. El tiempo de sesión mide el tiempo transcurrido en la app desde que empezaste el entrenamiento.

<p align="center">
  <img src="docs/img/peso.png" alt="Press de banca con los seis botones para ajustar el peso y el botón Registrar serie" width="265">
  &nbsp;
  <img src="docs/img/cardio.png" alt="Registro de minutos en bicicleta estática" width="265">
</p>

## Tu primer entrenamiento

Si querés probar la app ahora, tocá **Empuje → Empezar entrenamiento**. También hay rutinas de tirón y piernas que podés editar. Para armar la tuya, buscá entre 550 ejercicios en español por nombre, músculo o equipo. Hay 514 animaciones WebP de un modelo 3D. La escalera eléctrica usa un ícono propio. Tocá la animación para pausarla o reanudarla.

1. En **Entrenar → Crear rutina**, escribí el nombre y añadí los ejercicios en orden. Tocá los valores de cada ejercicio para configurar series, repeticiones y descanso. Usá 0 min y 0 s para desactivarlo.
2. Guardá la rutina y tocala para empezar. Ingresá los kilos y las repeticiones reales antes de registrar cada serie. Usá 0 kg para ejercicios sin carga externa. El peso se registra tal como lo escribís, sin multiplicarlo por dos aunque uses dos mancuernas.
3. El descanso se calcula con la hora de finalización. Podés saltarlo y seguir con el siguiente ejercicio. El aviso de fin aparece dentro de la app. Al salir se conserva el entrenamiento en curso.
4. Tocá **Finalizar → Guardar**. En **Progreso** elegí un ejercicio. El récord es la carga máxima de una serie. El gráfico muestra los máximos de hasta ocho sesiones recientes y debajo se conserva el historial completo. El volumen es la suma de los kilos por las repeticiones de cada serie.

Los registros son locales y se pierden si se borran los datos o se desinstala la app. No se incluyen sesiones simuladas.

## Perfil y correcciones

- En **Progreso → Mi perfil**, podés guardar tu peso, altura y contextura. Cada entrenamiento nuevo conserva el peso corporal al comienzo. La carga relativa es el peso máximo externo de ese ejercicio dividido por el peso corporal de ese día. Si falta alguno, se omite. La altura y la contextura son datos descriptivos.
- En una sesión activa o en **Progreso → Historial**, tocá el lápiz al lado de cualquier serie para corregir kilos, repeticiones y descanso programado. El volumen y las estadísticas se recalculan. Las series de versiones anteriores muestran el descanso como desconocido hasta que lo completes.
- Durante la cuenta regresiva, **−15 s** o **+15 s** modifican solo el descanso de la serie actual. Se conserva el tiempo ya transcurrido. Para cambiar las próximas series de ese ejercicio usá el lápiz junto a los objetivos. Para cambiar la rutina guardada, editala desde **Mis rutinas**. El descanso guardado es el programado, no una medición de la pausa real.
- Para comparar las dos últimas sesiones de un ejercicio, se usa el mayor número de repeticiones compartido y se compara el mejor peso a esas repeticiones. También se usa el mayor peso compartido y se compara el máximo de repeticiones a ese peso. Si no hay coincidencias, se indica. El volumen puede variar si cambia la cantidad de series.

## Código y recursos

- [Motor en Blood](main.blood) con la lógica de series, descansos, volumen y pruebas.
- [Puente JNI](android/engine.c) e [interfaz Android en Java](android/java/com/ratagym/app) con almacenamiento local y gráficos de progreso.
- [Scripts de compilación y pruebas](scripts). La guía explica cómo recuperar el catálogo y crear una APK desde una copia nueva del repositorio.
- El código del host Vulkan de Blood se conserva como referencia en `android/host`, `android/java/org` y los encabezados originales. La app actual usa controles nativos de Android.

## Créditos

El [catálogo open-exercises-3d 1.2.0](https://github.com/yupipi93/open-exercises-3d/tree/1.2.0) incluye contenido de wger, Everkinetic, exercises-dataset y gym-week. El modelo procede de Z-Anatomy, de Gauthier Kervyn, y BodyParts3D, © The Database Center for Life Science. RataGym selecciona las fichas en español, reorganiza sus campos y empaqueta imágenes y animaciones para usarlas sin conexión.

La colección se distribuye bajo [CC BY-SA 4.0](https://github.com/yupipi93/open-exercises-3d/blob/1.2.0/LICENSE). Algunos textos mantienen otras licencias. Consultá las [fuentes y condiciones por contenido](https://github.com/yupipi93/open-exercises-3d/blob/1.2.0/SOURCES.md) o el botón de información de la app. Algunas traducciones son automáticas.

Los componentes de [Blood](https://github.com/anomalyco/blood) conservan su [licencia MIT](docs/licenses/LICENSE) y los [avisos de terceros](docs/licenses/Blood-THIRD-PARTY-NOTICES.md).
