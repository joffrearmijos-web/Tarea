# Instrucciones del agente

## Alcance del proyecto

Este proyecto es una aplicación Java/Swing de escritorio para comparar operaciones sobre
cinco estructuras de datos. El ejercicio ya incluye una implementación base con
`ArrayList`; los agentes deben completar las alternativas seleccionadas sin cambiar los
escenarios, firmas, datos o validadores proporcionados.

- Lea [README.md](../README.md) antes de modificar el código.
- Mantenga Java 11 como nivel mínimo de compilación (`javac --release 11`).
- No dependa de Maven/Gradle ni agregue paquetes externos.
- Los archivos fuente principales están en `src/`.
- `datos/congreso_datos.csv` es la fuente común y debe conservarse como recurso del JAR.

## Arquitectura y responsabilidades

- `Modelo.java`: entidades inmutables `Pais`, `Persona` e `Inscripcion`.
  Sus identidades son `codigo_pais`, `id_persona` y `codigo_inscripcion`.
- `Datos.java`: carga y deduplica el CSV. Valida exactamente 7500 filas, 12 países,
  6000 personas y 6900 inscripciones.
- `Estado.java`: mantiene tres colecciones del mismo tipo y sus instancias.
  No recree las colecciones dentro de una operación.
- `Operaciones.java`: contiene las cinco operaciones que deben implementarse.
- `Mediciones.java`: mide con `System.nanoTime()` y registra el primer tiempo por
  estructura y método.
- `Flujo.java`: define el orden fijo y los validadores de los cinco escenarios.
  No cambie estos escenarios para aprobar una implementación incorrecta.
- `App.java`: interfaz Swing, selección de estructuras y presentación de resultados.

## TODO principales

1. Complete `Operaciones.buscarPersona`.
2. Complete `Operaciones.corregirPais`.
3. Complete `Operaciones.registrarInscripcion`.
4. Complete `Operaciones.cancelarInscripcion`.
5. Complete `Operaciones.contarPersonasPorPais`.
6. Complete la medición real en `Mediciones.medir`.
7. Complete el registro estático en `Mediciones.registrar`.

Mantenga las firmas públicas existentes y use los campos de `Estado.Almacen` que
corresponden al tipo activo:

- `ArrayList`/`LinkedList`: `.lista`
- `HashSet`/`TreeSet`: `.conjunto`
- `HashMap`/`TreeMap`: `.mapa`
- `.valores()` puede usarse para recorrer la colección activa.

No convierta permanentemente una lista o conjunto a un mapa dentro de las operaciones.
No sustituya las colecciones por instancias nuevas. Las colecciones auxiliares pueden
usarse fuera de las mediciones, pero el mapa devuelto por el conteo no reemplaza las
tres colecciones persistentes del estado.

## Reglas de identidad y mutabilidad

- `Persona`, `Pais` e `Inscripcion` son inmutables.
- Para cambiar el país de una persona, cree una nueva `Persona` conservando ID y nombre,
  y reemplace la anterior en la colección activa.
- En `HashSet`/`TreeSet`, retire la entidad anterior antes de agregar la versión
  actualizada. Si solo cambia el valor del campo distinto del ID, recuerde que el
  conjunto usa `equals`, `hashCode` y `compareTo` basados en el código de identidad.
- Los mapas usan el ID/código como clave: país por `codigo_pais`, persona por
  `id_persona` e inscripción por `codigo_inscripcion`.
- No cree personas ni países al registrar una inscripción.
- No elimine la persona ni el país al cancelar una inscripción.
- Una persona sin inscripción debe conservarse.
- Una persona con varias inscripciones se cuenta una sola vez por país.

## Contrato de las operaciones

- `buscarPersona`: devuelva `null` si el ID es `null` o inexistente.
- `corregirPais`: solo cambie a otro país existente. Rechace persona inexistente,
  país inexistente y cambio al país actual.
- `registrarInscripcion`: requiera código no vacío y único, persona existente y una
  actividad de `Datos.ACTIVIDADES`. También rechace una combinación persona/actividad
  repetida, aunque el código sea distinto.
- `cancelarInscripcion`: elimine únicamente la inscripción cuyo código coincida.
- `contarPersonasPorPais`: incluya los 12 países y todas las personas, incluso las que
  no tengan inscripción.

No agregue mensajes, ventanas ni impresión dentro de las operaciones. Propague
excepciones reales; no transforme errores en mediciones válidas.

## Mediciones

En `Mediciones.medir`:

- Tome el inicio con `System.nanoTime()`.
- Ejecute el trabajo exactamente una vez.
- Tome el fin después de ejecutar el trabajo.
- Devuelva el resultado y `fin - inicio` en nanosegundos.
- No vuelva a ejecutar el trabajo para obtener o comparar el resultado.

En `Mediciones.registrar`:

- Rechace nanosegundos negativos.
- Guarde únicamente el primer tiempo de un método para una estructura.
- No reemplace ni sume mediciones existentes.
- No modifique registros de otros métodos ni estructuras.
- Use exclusivamente `Mediciones.TIEMPOS`.

La carga, copia de respaldo, preparación de expectativas y validaciones están fuera
del intervalo medido. Las búsquedas auxiliares y la creación del resultado solicitado sí
pertenecen al intervalo.

## Flujo obligatorio

Cada estructura debe comenzar con el CSV original y recorrer en orden:

1. Buscar persona.
2. Corregir país.
3. Registrar inscripción.
4. Cancelar inscripción.
5. Contar personas por país.

Los cambios se conservan entre pasos dentro de una estructura. No recargue el CSV entre
pasos. No modifique `Flujo.java`, `Datos.java` ni los valores esperados para corregir una
implementación fallida.

Si una operación falla o devuelve un resultado incorrecto, `Flujo.probar` restaura la
foto previa y los tiempos anteriores. Revise el TODO o la implementación relevante,
vuelva a compilar y reinicie una serie limpia.

## Compilación y validación

Desde la raíz del repositorio:

```bash
bash ejecutar.sh --verificar-base
bash compilar.sh
bash ejecutar.sh
```

En Windows use `ejecutar.bat` y `compilar.bat`. JDK 11 o superior y `java`, `javac` y
`jar` deben estar disponibles en `PATH`.

Comprobación mínima obligatoria después de cambios:

1. Ejecute `bash ejecutar.sh --verificar-base`.
2. Confirme que ArrayList conserva 12 países, 6000 personas y 6900 inscripciones.
3. Confirme que los cinco escenarios de ArrayList pasan.
4. Recompile para reconstruir `dist/BaseColecciones.jar`.

Al implementar alternativas, valide en la aplicación el flujo completo y el orden 1 a 5.
Repita un botón completado y cambie de estructura: el estado y el primer tiempo deben
conservarse. El JAR exportado debe provenir de los fuentes actuales.

## Estilo y cambios

- Mantenga el estilo Java existente: clases `final`, campos `public final`/inmutables
  y colecciones declaradas con tipos explícitos.
- Haga cambios quirúrgicos. No arregle problemas ajenos ni reformatee archivos completos.
- No modifique constantes, escenarios, firmas o validadores salvo solicitud explícita.
- Agregue o ajuste pruebas solo si existe una infraestructura de pruebas en el repositorio;
  actualmente el validador principal es `Flujo.probar` y el modo `--verificar-base`.
