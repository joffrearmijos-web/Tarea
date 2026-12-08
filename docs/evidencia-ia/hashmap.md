# Registro de uso de IA: HashMap y materiales de explicación

Oscar Bernal

## Identificación

- **Fecha del registro:** 2026-12-07.
- **Herramienta:** asistente de IA integrado en VS Code (Copilot SDK).
- **Rama observada al realizar el trabajo de HashMap:** `feat/hashmap`.
- **Frente:** implementación de HashMap, informe visual sin entorno gráfico y material
  didáctico para presentación, video y defensa.
- **Commit verificado de implementación:** `6d248a80b92230ee1aebce47a962cc0b9496b862`
  (`feat: completar HashMap y generar informe HTML`, 2026-12-02). Se verificó con
  `git show --stat`; incluye las operaciones, mediciones, informe HTML, README y guía
  PDF/Markdown. Esta evidencia se registra en un commit separado.

## Instrucciones del proyecto que guiaron el trabajo

Se le proporcionó al asistente [README.md](../README.md), las fuentes Java y una
instrucción de proyecto en español. También se creó
[copilot-instructions.md](../../.github/copilot-instructions.md) a solicitud del usuario.
Las condiciones relevantes fueron:

> Lea README.md antes de modificar el código. Mantenga Java 11 como nivel mínimo de
> compilación (`javac --release 11`). No dependa de Maven/Gradle ni agregue paquetes
> externos.

> No cambie escenarios, firmas, datos o validadores. Las claves de HashMap/TreeMap son
> el código del país, ID de persona y código de inscripción. No sustituya las
> colecciones persistentes dentro de una operación.

> Persona, Pais e Inscripcion son inmutables. Al corregir un país, cree una Persona
> nueva con el mismo ID y nombre. Registrar una inscripción no debe crear personas o
> países; cancelar no elimina persona ni país; contar personas no debe depender del
> número de inscripciones.

> Mediciones: use `System.nanoTime()`, ejecute el trabajo exactamente una vez, rechace
> tiempos negativos y guarde solo el primer tiempo por método y estructura.

> Flujo obligatorio: Buscar persona, Corregir país, Registrar inscripción, Cancelar
> inscripción y Contar personas por país, en ese orden y sin recargar el CSV.

> Haga cambios quirúrgicos, mantenga Java 11 y agregue comentarios en español en los
> bloques implementados.

El README establece los datos iniciales (7500 filas CSV, 12 países, 6000 personas y
6900 inscripciones), las cinco operaciones, los valores esperados y los comandos de
compilación/verificación. La documentación externa indicada en el primer prompt fue
`https://aka.ms/vscode-ghcp-custom-instructions`; el acceso fue rechazado por el
entorno, por lo que la guía del repositorio se elaboró con el README y las instrucciones
proporcionadas localmente, sin afirmar que se hubiera consultado esa página.

## Prompts e intervenciones

Los textos bajo **Prompt completo** reproducen los mensajes del usuario tal como se
recibieron, incluidos errores tipográficos. Se omiten únicamente los metadatos de
interfaz como fecha y nombre de archivo adjunto cuando no eran parte del texto del
prompt.

### 1. Instrucciones de agente para el repositorio

**Prompt completo:**

> Analyze this codebase and create agent instructions for it. Follow the attached documentation.

**Adjunto/referencia:** `https://aka.ms/vscode-ghcp-custom-instructions`.

**Seguimiento del usuario:**

> leer las instrucciones de readme.md y entender el proyecto a realizar.

**Datos y archivos utilizados:** `README.md` (297 líneas en ese momento), inventario
del repositorio y fuentes Java inspeccionadas: `Modelo.java`, `Datos.java`, `Estado.java`,
`Operaciones.java`, `Mediciones.java`, `Flujo.java` y `App.java`.

**Respuesta recibida y resultado:** se revisó el README y se creó
[`../../.github/copilot-instructions.md`](../../.github/copilot-instructions.md) con
arquitectura, invariantes, contratos de operaciones, mediciones, flujo y validación.
El fetch de la documentación adjunta fue rechazado por el entorno; no se usó como
fuente de contenido.

**Verificación:** se ejecutó `bash ejecutar.sh --verificar-base`. La salida confirmó
las cantidades iniciales para las estructuras y los cinco escenarios de ArrayList.
El comando recompiló el JAR; el artefacto reconstruido se revirtió entonces para no
incluirlo como cambio de esa tarea.

### 2. Implementación de HashMap y comentarios

**Prompt completo:**

> ejecutar las instrucciones del agente y escribir código en los archivos dentro de src o los necesarios para que funcione el método de hashmap, e ir aplicando comentarios en cada paso.

**Instrucciones adicionales del usuario:**

> no te olvides de poner los comentarios en cada paso en español.

**Archivos afectados:** `src/Operaciones.java`, `src/Mediciones.java` y
`src/App.java`.

**Respuesta recibida y resultado incorporado:**

- `buscarPersona`: consulta por ID con `HashMap.get` y retorna `null` ante ID nulo o
  inexistente.
- `corregirPais`: valida país y persona, rechaza el país actual, crea una Persona
  inmutable con el mismo ID/nombre y reemplaza el valor del mapa.
- `registrarInscripcion`: valida código, actividad, persona, código repetido y
  combinación persona/actividad; solo inserta la inscripción.
- `cancelarInscripcion`: elimina solo la entrada de inscripción por código.
- `contarPersonasPorPais`: prepara un mapa auxiliar con países y cuenta una vez por
  persona.
- `Mediciones.medir`: mide con `System.nanoTime()` y ejecuta el trabajo una vez.
- `Mediciones.registrar`: rechaza tiempos negativos y guarda el primer valor con
  `putIfAbsent`.
- `App --verificar-base`: se ajustó para exigir cinco tiempos reales de ArrayList.

Se incorporaron comentarios en español explicando las validaciones y cada etapa
significativa. No se modificaron los escenarios ni `Flujo.java`.

**Datos de validación:** se usó el CSV proporcionado, con 12 países, 6000 personas y
6900 inscripciones iniciales.

**Comandos/casos y resultados:**

1. `bash ejecutar.sh --verificar-base`: compilación correcta; 12 países, 6000 personas
   y 6900 inscripciones disponibles; cinco escenarios de ArrayList aprobados y cinco
   tiempos reales presentes.
2. Se ejecutó un arnés Java temporal sobre `Estado.Tipo.HashMap` llamando
   `Flujo.probar` para los cinco métodos en orden. Resultado observado:
   `HashMap: cinco escenarios validados; 12 países, 6000 personas y 6899 inscripciones.`
   y `HashMap: cinco mediciones reales registradas una sola vez.`
3. El arnés temporal se borró. El JAR fue compilado desde las fuentes actuales.

### 3. Informe visual para un equipo sin entorno gráfico

**Prompt completo:**

> al ejecutar bash ejecutar.sh me dice: el jar se generó correctamente pero no se pudo abrir la interfaz porque no tiene entorno gráfico. Entonces crear un entorno gráfico del resultado de hashmap

**Archivos incorporados/modificados:** `src/ReporteHashMap.java`, `src/App.java`,
`README.md`, `dist/reporte-hashmap.html` y `dist/BaseColecciones.jar`.

**Respuesta recibida y resultado incorporado:** se añadió el modo
`--reporte-hashmap`. El modo corre los cinco escenarios de HashMap con el validador
`Flujo.probar`, genera un informe HTML independiente de Swing y muestra escenarios,
tiempos, barras visuales y conteos de entidades. Se documentó la forma de generarlo y
abrirlo en el README.

**Comando y verificación:**

```text
bash ejecutar.sh --reporte-hashmap
Flujo HashMap validado. Informe HTML generado: .../dist/reporte-hashmap.html
```

Un analizador HTML confirmó cinco tarjetas `VALIDADO`, los cinco escenarios y una tabla
con 12 países. El informe observado tenía 5893 bytes. Una primera comprobación del
analizador buscó los títulos sin el número de paso y falló por esa diferencia de
formato; se corrigió la comprobación para buscar, por ejemplo, `1. Buscar persona`,
tras lo cual pasó. No fue un fallo del informe.

Después se volvió a ejecutar `bash ejecutar.sh --verificar-base`; la verificación de
ArrayList y la compilación volvieron a pasar.

### 4. Comentarios de implementación en español

**Prompt completo:**

> no te olvides de poner los comentarios en cada paso en español.

**Archivos revisados/modificados:** `src/ReporteHashMap.java` y `src/App.java`.

**Respuesta y resultado:** se añadieron comentarios en español para la captura del
estado de cada paso del informe, la escritura del HTML, la intención de los cinco
escenarios y el modo sin Swing. Los comentarios en las cinco operaciones y mediciones
ya estaban en español.

### 5. Explicación para diapositivas y video

**Prompt completo:**

> como puedo explicar todo lo que hiciste, ya que tengo que hacer diapositivas y un video explicativo sobre hashmap.

**Respuesta recibida:** se entregó una propuesta de estructura de diapositivas con
objetivo, arquitectura, funcionamiento de HashMap, explicación de los cinco métodos,
mediciones, pruebas, ventajas y límites. También se propuso un guion breve para video
y respuestas a preguntas de defensa. Se incorporó y amplió en la guía editable
[`../guia_hashmap_presentacion.md`](../guia_hashmap_presentacion.md).

**Seguimiento del usuario:**

> como puedo probar o ejecutar todo lo realizado o construido?

**Respuesta recibida:** se explicaron `bash ejecutar.sh --verificar-base` y
`bash ejecutar.sh`, y el flujo de interfaz 1–5. Tras descubrir que el equipo no tenía
servidor gráfico, se dirigió al modo de reporte HTML.

### 6. Solicitud del documento PDF

**Prompt completo:**

> genera un documento pdf de todo lo realizado paso a paso para de este contenido generar las diaposisitivas y el video explicando paso a paso lo realizado, y como funciona y defender el propósito de hashmap.

**Respuesta recibida y artefactos incorporados:**

- [`../guia_hashmap_presentacion.md`](../guia_hashmap_presentacion.md): fuente editable
  extensa con conceptos, pasos, resultados, guion y preguntas/respuestas.
- [`../Guia_HashMap_Presentacion_y_Defensa.pdf`](../Guia_HashMap_Presentacion_y_Defensa.pdf):
  PDF de 11 páginas derivado de la fuente Markdown.

El PDF se generó con ReportLab y tipografía DejaVu Sans, compatible con caracteres
españoles. `reportlab` y `pypdf` se instalaron en el entorno de usuario para producir y
validar el documento; no se añadieron dependencias Java, Maven/Gradle ni paquetes a
manifiestos del proyecto.

**Verificación del PDF:** `pypdf` abrió el archivo; se comprobaron 11 páginas y 18 360
caracteres extraídos, incluyendo portada, secciones paso a paso, guion de video,
preguntas de defensa y datos como `I06000-N1` y `6899`.

**Incidencias transparentadas:** no se encontraron inicialmente `reportlab` ni
`pypdf`; se instalaron para la generación/lectura. El primer intento apuntó a una
variante de fuente oblicua no instalada y falló; se cambió a las fuentes DejaVu Sans
disponibles y la generación pasó. `pdfinfo`/`pdftotext` tampoco estaban instalados; la
validación se hizo finalmente con `pypdf`.

### 7. Solicitudes de visualización/descarga del PDF

**Prompts completos:**

> como ver o descargar el archivo pdf generado?

> no se muestra el contenido del archivo pdf, seguro debe faltar un instalador o libreria.

> Error loading webview provided by 'vscode.pdf-preview': Error: Could not register service worker: SecurityError: ServiceWorkerContainer.register: Script URL is not allowed by policy..

**Respuesta recibida:** se indicó que el PDF se había generado y que el error provenía
de `vscode.pdf-preview`, no de una dependencia Java ni del contenido del documento.
Se sugirió descargarlo y abrirlo en un visor externo, y se mantuvo el Markdown como
alternativa legible. No se alteró el PDF a causa del error de webview.

### 8. Solicitud de este registro

**Prompt completo:**

> genera el reporte de uso de IA incluye los pronts e instrucciones de los resultados que hicimos. referirse a esta instrucción: "Registro de IA Documentación de las intervenciones realizadas o declaración expresa de que no
> utilizaron IA. Trazabilidad de la IA Prompts completos, datos, respuestas y verificación, o declaración de no uso."

**Resultado:** este archivo registra el uso de IA, los prompts del usuario, las
instrucciones locales relevantes, entradas consultadas, respuestas/resultados
incorporados, verificaciones y limitaciones. La solicitud confirma uso de IA; por tanto,
no corresponde declarar “no se utilizó IA”.

## Archivos y resultados relacionados

- [README del proyecto](../README.md)
- [Instrucciones de agente](../../.github/copilot-instructions.md)
- [Operaciones Java](../../src/Operaciones.java)
- [Mediciones Java](../../src/Mediciones.java)
- [Modo Swing/CLI](../../src/App.java)
- [Generador HTML de HashMap](../../src/ReporteHashMap.java)
- [Informe visual generado](../../dist/reporte-hashmap.html)
- [Guía fuente para presentación y video](../guia_hashmap_presentacion.md)
- [Guía PDF](../Guia_HashMap_Presentacion_y_Defensa.pdf)

## Resumen de verificaciones y pendientes

### Verificado durante el trabajo

- Compilación con el script del proyecto, que usa `javac --release 11`.
- Verificación base: carga inicial correcta y cinco escenarios de ArrayList aprobados.
- Flujo HashMap de cinco pasos: resultados correctos, 12 países, 6000 personas,
  6899 inscripciones al final y cinco mediciones.
- HTML generado y contenido estructural comprobado.
- PDF de 11 páginas abierto con lector programático y contenido extraíble.

### No realizado / límites

- No se comprobó la vista previa de PDF dentro de `vscode.pdf-preview`; el entorno
  reportó un bloqueo de Service Worker. Esto es un problema del webview, no una
  prueba de corrupción del PDF.
- No se realizó una demostración Swing en pantalla porque el entorno carecía de GUI.
- No se hizo comparación estadística entre estructuras; los tiempos documentados
  pertenecen a ejecuciones puntuales.
- El commit de implementación `6d248a80b92230ee1aebce47a962cc0b9496b862` se verificó
  con Git. El commit de este registro se indicará al usuario cuando se cree.
- El archivo HTML refleja los tiempos de la corrida que lo generó; al regenerarlo,
  esos valores pueden cambiar.
