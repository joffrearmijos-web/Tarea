# HashMap en el sistema del Congreso
## Guía paso a paso para diapositivas, video y defensa

**Proyecto:** Congreso: personas, países e inscripciones  
**Curso:** Estructura de Datos · UEES  
**Tema:** implementación, funcionamiento y propósito de `HashMap`

---

## 1. Objetivo de esta guía

Este documento organiza lo implementado para poder explicarlo y defenderlo ante la
clase. Presenta el problema, el diseño, las cinco operaciones, las mediciones, las
pruebas y un guion sugerido. La explicación se limita a lo que hace el código: no
afirma que `HashMap` sea siempre la estructura más rápida ni que todas las alternativas
del proyecto estén terminadas.

### Idea central para la exposición

> Usamos `HashMap` cuando conocemos una clave única y necesitamos localizar o modificar
> rápidamente el registro asociado. En este proyecto las claves son los códigos de
> países, personas e inscripciones. La comparación debe respetar las mismas operaciones,
> los mismos datos y los mismos validadores.

---

## 2. El problema que resuelve el proyecto

El programa modela tres tipos de entidad relacionados:

| Entidad | Identidad | Ejemplo |
|---|---|---|
| País | Código de país | `ECU` |
| Persona | ID de persona | `P00001` |
| Inscripción | Código de inscripción | `I00001-1` |

El CSV común contiene inicialmente 7500 filas. Al eliminar repeticiones por identidad,
la carga debe quedar con 12 países, 6000 personas y 6900 inscripciones. Una persona
puede aparecer en varias filas por tener más de una inscripción; también puede no tener
ninguna. Por ello, contar filas o inscripciones no equivale a contar personas.

El ejercicio compara cinco operaciones: buscar persona, corregir país, registrar
inscripción, cancelar inscripción y contar personas por país. El flujo comparativo
ejecuta esas operaciones en ese orden y conserva los cambios de cada paso.

---

## 3. ¿Qué es HashMap y por qué usarlo aquí?

`HashMap<K,V>` guarda asociaciones entre una **clave** y un **valor**:

```text
clave única  →  objeto asociado
P00001       →  Persona(id=P00001, ...)
```

La tabla hash usa el `hashCode()` de la clave para ubicar una zona interna y `equals()`
para confirmar que la clave coincide. En Java, `get(clave)`, `put(clave, valor)` y
`remove(clave)` suelen tener costo promedio cercano a **O(1)** cuando la distribución
de hashes es adecuada. No es una garantía universal: las colisiones, el tamaño, la JVM
y la carga afectan el rendimiento.

### Los tres mapas persistentes

En `Estado.Almacen`, la selección `HashMap` crea un mapa para cada colección:

```text
e.paises.mapa        : códigoPais       → Pais
e.personas.mapa      : idPersona        → Persona
e.inscripciones.mapa : codigoInscripcion → Inscripcion
```

Las claves son `String` y representan la identidad de cada entidad. El mapa se crea al
construir el estado; las operaciones no sustituyen ese mapa por otro.

### Ventajas y compromisos

**Ventajas**

- Acceso directo cuando se conoce la clave.
- Evita recorrer todos los elementos para búsquedas por ID o código.
- `put` reemplaza el valor asociado a una clave.
- `remove` elimina la inscripción identificada por su código.

**Compromisos**

- No garantiza el orden de los elementos.
- Para encontrar por un dato que no es la clave —por ejemplo, persona más actividad—
  se puede necesitar recorrer los valores.
- Consume memoria para mantener la tabla hash.
- El buen rendimiento depende de claves, `hashCode`, `equals` y del patrón de uso.
- `HashMap` no es sincronizado por sí solo; este programa ejecuta escenarios secuenciales.

---

## 4. Arquitectura del proyecto

| Archivo | Función en la solución |
|---|---|
| `src/Modelo.java` | Define entidades inmutables e identidades. |
| `src/Datos.java` | Lee el CSV, deduplica entidades y verifica cantidades. |
| `src/Estado.java` | Mantiene los mapas y las otras colecciones activas. |
| `src/Operaciones.java` | Implementa las cinco operaciones de `HashMap`. |
| `src/Mediciones.java` | Mide el trabajo y guarda el primer tiempo. |
| `src/Flujo.java` | Ejecuta los escenarios y valida resultados y estado. |
| `src/ReporteHashMap.java` | Corre el flujo y genera un informe HTML visual. |
| `src/App.java` | Inicia Swing o procesa modos de verificación/informe. |
| `README.md` | Documenta compilación y ejecución del informe. |
| `.github/copilot-instructions.md` | Guía de trabajo para futuros agentes en este repositorio. |

`Flujo.java` es el validador provisto: fija entradas, orden y expectativas. No se
cambiaron sus escenarios para conseguir una aprobación artificial.

---

## 5. Implementación paso a paso de las operaciones

### Paso 1: buscar una persona

**Contrato:** dado un ID, devolver el objeto `Persona`; devolver `null` si el ID es
`null` o no está registrado. La operación no modifica las colecciones.

En `HashMap` la clave es el ID, así que se usa `get`:

```java
if (id == null) return null;
return e.personas.mapa.get(id);
```

**Explicación oral:** “No recorremos las 6000 personas. Usamos el ID como clave y
pedimos el valor correspondiente al mapa.”

**Escenario:** `P00001` y `P06000` existen; `P99999` y `null` no producen una persona.

### Paso 2: corregir el país de una persona

**Contrato:** cambiar solo si la persona existe, el país de destino existe y es distinto
del actual.

Orden de validación:

1. Rechazar ID o código de país nulos.
2. Comprobar el país con `e.paises.mapa.containsKey(codigoPais)`.
3. Buscar la persona con `e.personas.mapa.get(idPersona)`.
4. Rechazar si ya pertenece al país solicitado.
5. Crear una nueva `Persona` con el mismo ID y nombre y el nuevo país.
6. Guardarla con la misma clave de identidad.

```java
Persona actualizada =
    new Persona(persona.id, persona.nombre, codigoPais);
e.personas.mapa.put(actualizada.id, actualizada);
```

**¿Por qué crear otro objeto?** `Persona` es inmutable. Se reemplaza el valor bajo la
misma clave, sin cambiar el ID ni crear una segunda identidad.

**Escenario:** `P00002` cambia de `ECU` a `CRI`. La persona y sus inscripciones se
conservan.

### Paso 3: registrar una inscripción

**Contrato:** aceptar solo un código no vacío y único, una persona existente, una
actividad permitida y una combinación persona/actividad que todavía no exista.

Orden de validación:

1. Código no nulo ni vacío.
2. Actividad incluida en `Datos.ACTIVIDADES`.
3. Persona existente en `e.personas.mapa`.
4. Código no ocupado en `e.inscripciones.mapa`.
5. Recorrer inscripciones para rechazar la misma persona con la misma actividad.
6. Crear y agregar solo la inscripción.

```java
e.inscripciones.mapa.put(
    codigo,
    new Inscripcion(codigo, idPersona, actividad)
);
```

La unicidad del código se comprueba directamente por clave. La regla de duplicado
persona/actividad no tiene una clave compuesta en este diseño, por eso revisa los
valores de las inscripciones. **Esa búsqueda hace que el registro completo no sea
O(1)**; su costo está dominado por el recorrido lineal para esa regla.

**Escenario:** se agrega `I06000-N1` para `P06000` y `Taller de Java`. Los otros casos
del escenario prueban código duplicado, actividad repetida, persona inexistente y
actividad no permitida.

### Paso 4: cancelar una inscripción

**Contrato:** eliminar solo la inscripción cuyo código coincide. No eliminar la
persona ni el país.

```java
if (codigo == null) return false;
return e.inscripciones.mapa.remove(codigo) != null;
```

`remove` devuelve el valor eliminado. Si devuelve `null`, no había una inscripción con
ese código.

**Escenario:** se eliminan `I00002-1` e `I00001-1`; una inscripción inexistente y la
cancelación repetida se rechazan. La persona permanece en el sistema.

### Paso 5: contar personas por país

**Contrato:** producir un resultado con los 12 países y contar personas, no
inscripciones.

1. Crear un mapa auxiliar y agregar todos los países con contador cero.
2. Recorrer cada persona una vez.
3. Incrementar el contador de su `codigoPais`.
4. Devolver el mapa de salida sin reemplazar las colecciones del estado.

El código usa `TreeMap` para el resultado, pero los países y las personas fuente siguen
almacenados en los `HashMap` persistentes.

**Escenario final:** cada uno de los 12 países termina con 500 personas; la suma es
6000. Una persona con varias inscripciones se cuenta una sola vez. Las cancelaciones
no eliminan personas.

**Complejidad:** se recorren países y personas una vez; como el mapa de salida es un
`TreeMap`, sus accesos tienen costo O(log C). En conjunto, el conteo es aproximadamente
O(C log C + P log C), donde C es el número de países y P el número de personas.

---

## 6. Identidad, estado y reglas que protegen los datos

- Los modelos `Pais`, `Persona` e `Inscripcion` son inmutables.
- Las claves de los mapas son los códigos de identidad.
- Corregir un país reemplaza el objeto Persona, pero conserva su ID y su nombre.
- Registrar una inscripción no crea persona ni país.
- Cancelar una inscripción no elimina persona ni país.
- Las personas sin inscripción deben permanecer.
- Contar personas se hace recorriendo personas, no filas del CSV ni inscripciones.
- Los mapas activos se mantienen durante toda la secuencia; no se convierten ni se
  reconstruyen dentro de las operaciones.

En el flujo, cada paso se valida. Si ocurre un error o un resultado incorrecto,
`Flujo.probar` restaura la instantánea del estado y los tiempos previos.

---

## 7. Mediciones: qué se mide y qué no

`Mediciones.medir` toma `System.nanoTime()` antes y después del trabajo:

```java
long inicio = System.nanoTime();
Object resultado = trabajo.ejecutar();
long fin = System.nanoTime();
return new Medicion(resultado, fin - inicio);
```

El trabajo se ejecuta **exactamente una vez**. La carga del CSV, las copias de estado y
la validación del resultado se realizan fuera del intervalo. Las búsquedas auxiliares
requeridas por una operación y la creación del resultado solicitado sí están dentro.

`Mediciones.registrar` rechaza tiempos negativos y usa `putIfAbsent` en
`Mediciones.TIEMPOS`. Así se guarda solo el primer tiempo por método y estructura; un
segundo clic no reemplaza ni suma el tiempo.

Los tiempos dependen del equipo, JVM, calentamiento y ejecución. Una medición de cada
método es evidencia de esta corrida, no una prueba estadística de que una estructura
siempre sea más rápida. Para comparar formalmente harían falta ejecuciones repetidas,
calentamiento controlado y análisis estadístico, sin cambiar los escenarios de esta
entrega.

---

## 8. Pruebas y resultados que se pueden defender

### Datos iniciales

- 12 países.
- 6000 personas.
- 6900 inscripciones.

### Cambios del flujo completo

| Paso | Efecto aceptado | Estado de inscripciones |
|---|---|---:|
| Inicio | CSV original | 6900 |
| 1. Buscar | Sin modificaciones | 6900 |
| 2. Corregir | `P00002`: `ECU` → `CRI` | 6900 |
| 3. Registrar | Agrega `I06000-N1` | 6901 |
| 4. Cancelar | Elimina dos inscripciones existentes | 6899 |
| 5. Contar | No modifica las colecciones | 6899 |

El resultado final esperado es 12 países, 6000 personas y 6899 inscripciones. El conteo
final asigna 500 personas a cada país.

### Comandos

Verificar carga y cinco escenarios de ArrayList:

```bash
bash ejecutar.sh --verificar-base
```

Ejecutar el flujo HashMap validado y generar la página visual:

```bash
bash ejecutar.sh --reporte-hashmap
```

El segundo comando compila, ejecuta las cinco operaciones HashMap mediante
`Flujo.probar` y escribe `dist/reporte-hashmap.html`. También se puede compilar con
`bash compilar.sh`; el proyecto mantiene Java 11 y no requiere Maven ni Gradle.

### Cómo mostrar el informe si no hay entorno gráfico

1. Ejecutar `bash ejecutar.sh --reporte-hashmap`.
2. Servir el directorio del informe:
   ```bash
   python3 -m http.server 8000 --directory dist
   ```
3. Abrir el puerto 8000 desde la sección **Ports / Puertos** de VS Code.
4. Navegar a `/reporte-hashmap.html`.
5. Detener el servidor con `Ctrl+C` cuando terminen.

El informe contiene cinco tarjetas de escenario, validación, tiempo en ns/ms, barras,
cantidades posteriores a cada paso y una tabla de 12 países.

---

## 9. Guion recomendado para las diapositivas

### Diapositiva 1 — Portada

**HashMap en el sistema del Congreso**. Agregar curso, integrantes y docente.

### Diapositiva 2 — El problema

Mostrar las entidades y los datos: 12 países, 6000 personas y 6900 inscripciones.
Subrayar que varias filas pueden pertenecer a la misma persona.

### Diapositiva 3 — ¿Qué es HashMap?

Mostrar el esquema `clave → valor` y ejemplos de claves: `ECU`, `P00001`,
`I00001-1`. Explicar `hashCode` y `equals` a nivel conceptual.

### Diapositiva 4 — Diseño del estado

Dibujar los tres mapas persistentes: países, personas e inscripciones. Aclarar que el
resultado auxiliar del conteo no reemplaza esos mapas.

### Diapositiva 5 — Buscar y corregir

Explicar la búsqueda con `get`. Después explicar las validaciones para cambiar país y
la sustitución de la Persona inmutable bajo su misma clave.

### Diapositiva 6 — Registrar y cancelar

Enumerar las validaciones del registro. Contrastar la búsqueda directa por código con
la revisión lineal persona/actividad. Mostrar que cancelar solo retira la inscripción.

### Diapositiva 7 — Contar personas

Explicar inicialización de los 12 contadores y un recorrido por personas. Recalcar:
“Se cuentan personas, no inscripciones”.

### Diapositiva 8 — Medición y validación

Mostrar el intervalo de `nanoTime`, la ejecución única y el guardado del primer tiempo.
Explicar que el validador corre fuera del intervalo medido.

### Diapositiva 9 — Pruebas y resultados

Mostrar el orden de 1 a 5 y la tabla de inscripciones `6900 → 6900 → 6901 → 6899`.
Indicar 6000 personas al final y 500 por país.

### Diapositiva 10 — Propósito, ventajas y límites

Defender búsqueda por clave; reconocer orden no garantizado, memoria y recorrido de
valores para reglas que no son una clave.

### Diapositiva 11 — Demostración

Mostrar `dist/reporte-hashmap.html` en el navegador: escenarios validados, barras y
conteo por país.

### Diapositiva 12 — Conclusión

Resumen: claves de identidad, operaciones correctas, estado conservado, mediciones
reales y conclusiones limitadas a la ejecución realizada.

---

## 10. Guion de video sugerido (4–5 minutos)

### 0:00–0:25 — Introducción

“Vamos a explicar cómo implementamos HashMap en el sistema del Congreso. El programa
maneja países, personas e inscripciones y compara cinco operaciones usando un flujo
fijo.”

### 0:25–1:05 — Propósito de HashMap

“HashMap guarda una asociación clave-valor. Aquí usamos los códigos únicos como claves:
el código de país, el ID de la persona y el código de inscripción. Cuando conocemos la
clave, podemos obtener el registro sin recorrer todos los elementos. El costo suele ser
O(1) promedio, no una garantía para cualquier entrada.”

### 1:05–2:25 — Explicar las operaciones

“Primero buscarPersona consulta el mapa con el ID y devuelve null si no hay resultado.
CorregirPais valida persona y país. Como Persona es inmutable, crea una nueva con el
mismo ID y nombre, y la guarda bajo la misma clave.

RegistrarInscripcion valida el código, la actividad, la existencia de la persona y los
duplicados. La comprobación de código usa la clave del mapa; la combinación persona y
actividad requiere revisar los valores. Cancelar usa remove por código y no elimina a
la persona.

Por último, contarPersonasPorPais inicializa los 12 países y recorre las personas una
vez. Por eso cada persona se cuenta una sola vez, tenga cero o varias inscripciones.”

### 2:25–3:05 — Medición

“El programa toma nanoTime antes del trabajo, ejecuta el escenario una sola vez y toma
nanoTime después. Guarda el primer tiempo por método y estructura; las validaciones
ocurren fuera del intervalo.”

### 3:05–4:00 — Demostración

“Generamos el informe con `bash ejecutar.sh --reporte-hashmap`. El informe muestra los
cinco escenarios validados, los tiempos y el conteo final. El estado pasa de 6900
inscripciones a 6901 al registrar una nueva y termina con 6899 luego de cancelar dos.
Siguen existiendo 6000 personas: cancelar inscripciones no elimina personas.”

### 4:00–4:30 — Cierre

“HashMap es apropiado cuando se consulta por una clave conocida. No conserva orden y
algunas reglas, como buscar una combinación persona-actividad, todavía requieren
recorrer valores. La prueba confirma el comportamiento para estos datos y esta
ejecución; no demuestra que HashMap sea siempre la opción más rápida.”

---

## 11. Preguntas posibles de defensa

### ¿Por qué eligieron HashMap?

Porque las operaciones frecuentes identifican entidades por código único y el mapa
permite acceder directamente al valor asociado a esa clave. Es una elección alineada
con el patrón de acceso de este sistema.

### ¿HashMap siempre es O(1)?

No. `get`, `put` y `remove` tienen costo promedio esperado O(1) con una distribución
adecuada. Colisiones y otros factores pueden afectar el rendimiento. Además, una
operación que necesita examinar valores puede ser O(n).

### ¿Por qué registrar una inscripción no siempre es O(1)?

La unicidad de su código se consulta por clave, pero también se prohíbe repetir una
combinación persona/actividad. Como el mapa no está indexado por esa combinación, la
implementación actual recorre las inscripciones.

### ¿Por qué el conteo usa otro mapa?

El método debe devolver un `Map<String,Integer>` con cantidades. Ese mapa es un
resultado auxiliar; no sustituye los mapas persistentes de países, personas ni
inscripciones. En el código se elige `TreeMap` para la salida.

### ¿Por qué no se modifica directamente el país de Persona?

Los modelos son inmutables. Se crea un objeto nuevo y se reemplaza el valor asociado al
mismo ID. La identidad y las inscripciones permanecen.

### ¿Cancelar inscripción elimina a la persona?

No. La cancelación retira solo la entrada de inscripciones. La persona puede quedar sin
inscripción y sigue formando parte del conteo.

### ¿Qué demuestra el tiempo medido?

La duración del trabajo medido en esa corrida y ese entorno. No es una conclusión
universal ni un estudio estadístico; los tiempos varían según JVM, equipo y ejecución.

### ¿Por qué HashMap no muestra los registros ordenados?

`HashMap` no garantiza orden de iteración. El programa depende de las claves para
localizar objetos, no del orden; la tabla del informe se ordena solo para facilitar su
lectura.

---

## 12. Cierre y resumen para memorizar

1. **Clave:** un código único identifica cada elemento.
2. **Acceso:** `get`, `put` y `remove` trabajan con esa clave.
3. **Reglas:** validar antes de insertar, reemplazar objetos inmutables y conservar
   personas al cancelar inscripciones.
4. **Conteo:** recorrer personas, no inscripciones.
5. **Medición:** cronometrar el trabajo una vez y guardar el primer tiempo.
6. **Defensa:** explicar ventajas y también límites; no afirmar superioridad universal.

**Frase final:** “HashMap sirve en este sistema porque muchas operaciones parten de un
código conocido. Su ventaja es el acceso esperado por clave; sus límites aparecen
cuando necesitamos orden o buscar relaciones que no forman parte de la clave.”
