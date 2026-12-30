# RataGym

Registrá tus series, controlá el descanso y compará tus marcas por ejercicio. RataGym funciona sin conexión y guarda el historial en tu teléfono.

**[Descargar RataGym 0.3.0 para Android](https://github.com/leitolml1/RataGym_App/raw/refs/heads/main/RataGym.apk)** · [Guía de instalación](docs/INSTALACION.md) · [Compilar desde el código](docs/COMPILAR.md)

Android 9 o posterior · ARM64 · APK de prueba firmada · 42,5 MiB

<p align="center">
  <img src="docs/img/inicio.png" alt="Inicio con el calendario y las rutinas de RataGym" width="285">
  &nbsp;
  <img src="docs/img/progreso.png" alt="Progreso del press de banca con la carga relativa y el historial de series" width="285">
</p>

Las capturas muestran datos de ejemplo del emulador. La pantalla de inicio corresponde a la versión 0.2 y la de progreso a la 0.3.

## Tu primer entrenamiento

Si querés probar la app ahora, tocá **Empuje → Empezar entrenamiento**. También hay rutinas de tirón y piernas que podés editar. Para armar la tuya, buscá entre 549 ejercicios en español por nombre, músculo o equipo. Hay 514 animaciones WebP de un modelo 3D. Tocá la animación para pausarla o reanudarla.

1. En **Entrenar → Nueva**, escribí el nombre y añadí los ejercicios en orden. Tocá los valores de cada ejercicio para configurar series, repeticiones y descanso. Usá 0 min y 0 s para desactivarlo.
2. Guardá la rutina y tocala para empezar. Ingresá los kilos y las repeticiones reales antes de registrar cada serie. Usá 0 kg para ejercicios sin carga externa. El peso se registra tal como lo escribís, sin multiplicarlo por dos aunque uses dos mancuernas.
3. El descanso se calcula con la hora de finalización. Podés saltarlo y seguir con el siguiente ejercicio. El aviso de fin aparece dentro de la app. Al salir se conserva el entrenamiento en curso.
4. Tocá **Finalizar → Guardar**. En **Progreso** elegí un ejercicio. El récord es la carga máxima de una serie. El gráfico muestra los máximos de hasta ocho sesiones recientes y debajo se conserva el historial completo. El volumen es la suma de los kilos por las repeticiones de cada serie.

Los registros son locales y se pierden si se borran los datos o se desinstala la app. No se incluyen sesiones simuladas.

## Perfil y correcciones en la versión 0.3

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
