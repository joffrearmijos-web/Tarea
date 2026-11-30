# Evidencia de uso de IA para HashSet

**Proyecto** Gestión de un congreso y comparación de colecciones  
**Rama** `feat/hashset`  
**Periodo documentado** 25 de noviembre de 2026, hora de Ecuador  
**Herramientas** ChatGPT para preparar las instrucciones y agente de programación en GitHub Codespaces para implementar y verificar.

Los bloques de prompt reproducen las instrucciones redactadas en ChatGPT para pegar en Codespaces. Las capturas muestran las respuestas visibles del agente, pero no contienen el historial completo de prompts enviados. Los resultados se atribuyen al agente y hace falta recuperar de su sesión los comandos y salidas completos para verificar cada prueba de forma independiente.

**Insumos** [Enunciado de la tarea](https://chatgpt.com/library?file_id=libfile_20575a63e5a88191b32fe6eef27949b6&account_id=personal), repositorio `estructuras_datos_mini_proyecto`, `Operaciones.java`, `Estado.java`, modelo `Persona` y escenarios del CSV original.

## 1. Implementar buscarPersona

### Prompt preparado

~~~text
Me toca implementar la alternativa HashSet del proyecto Java de gestión de un congreso. Mi compañero implementa HashMap. Vamos paso a paso. En esta primera tarea, implementa únicamente buscarPersona para HashSet.

1. Revisa el estado de Git. Si el árbol está limpio y estoy en main actualizado, crea y usa la rama feat/hashset. Si ya estoy en feat/hashset, continúa allí. Si hay cambios pendientes o estoy en otra rama, indícame qué encontraste antes de cambiar de rama.
2. Lee Operaciones.java, Estado.java y el archivo donde se declara Persona. Usa la implementación de ArrayList como referencia para el comportamiento.
3. Completa solo el caso HashSet de buscarPersona en Operaciones.java. Usa el conjunto existente de personas. Devuelve el objeto Persona completo cuyo ID coincide, o null si el ID es null o no existe. La búsqueda no debe modificar las colecciones ni crear un mapa auxiliar.
4. Conserva las firmas y el comportamiento de las demás estructuras. Deja HashMap, Mediciones.java y los otros cuatro métodos para tareas posteriores.
5. Compila el proyecto con todos sus fuentes. Si puedes ejecutar las pruebas en el entorno, comprueba P00001 (ECU), P06000 (PAN, sin inscripción inicial), P99999 (null) y null (null, sin excepción). Distingue lo que compilaste de lo que pudiste probar.
6. Muéstrame el diff y explícame cómo encuentra y devuelve la persona, qué complejidad tiene la búsqueda y cómo verificaste el resultado. Déjame el cambio local para revisarlo, sin commit ni push.
~~~

### Respuesta y verificación

El agente informó que continuó en `feat/hashset` con el árbol inicialmente limpio. Agregó cuatro líneas en `Operaciones.java` para recorrer el conjunto y devolver la instancia cuyo ID coincide. Describió una búsqueda de **O(n)** en el peor caso y señaló que no modifica las colecciones.

El agente reportó que compiló todos los fuentes con `javac --release 11` y probó los cuatro casos solicitados, la integridad de las colecciones y el comportamiento de ArrayList. La captura no muestra el comando completo, las salidas individuales ni el código completo del diff. Informó que en ese momento el cambio seguía local, sin commit ni push. [Captura de la respuesta](https://chatgpt.com/library?file_id=libfile_8f85559d113c81918df0125d1bd305b3&account_id=personal)

## 2. Comentar y delimitar el código, y hacer un commit por tarea

### Primer seguimiento preparado

~~~text
Continúa en feat/hashset con el cambio local de buscarPersona.

Agrega un comentario breve en español junto a la implementación de HashSet. Explica por qué recorremos el conjunto: necesitamos devolver la Persona almacenada con todos sus datos, mientras que contains solo indica si existe un elemento equivalente.

Revisa el diff, vuelve a compilar con javac --release 11 y verifica los cuatro casos del enunciado: P00001, P06000, P99999 y null. Luego haz un commit local que incluya únicamente los cambios de esta tarea, con este mensaje:

feat(hashset): implementar buscarPersona

Para las siguientes tareas, sigue la misma regla: un commit por método terminado y verificado, con el nombre del método en el mensaje. Agrega comentarios breves en español donde ayuden a entender una decisión del código.

Muéstrame el hash del commit y el resultado de las pruebas. Por ahora, no hagas push ni avances a corregirPais.
~~~

### Seguimiento para precisar el formato

~~~~text
En la rama feat/hashset, agrega estos marcadores alrededor del bloque de HashSet dentro del método buscarPersona de Operaciones.java:

```java
//**** INICIO: buscarPersona con HashSet ****//
// Aquí queda la implementación existente de HashSet.
//**** FIN: buscarPersona con HashSet ****//
```

Coloca los marcadores justo antes y después del bloque `if` de HashSet. El comentario de ejemplo representa el código que ya existe. Conserva la lógica y la indentación, y deja intactos los bloques de ArrayList y HashMap.

Si buscarPersona sigue sin commit, incluye los marcadores en:
feat(hashset): implementar buscarPersona

Si ya hiciste ese commit, crea uno local solo para los marcadores:
docs(hashset): delimitar bloque de buscarPersona

Para los siguientes métodos, usa los mismos marcadores con el nombre del método correspondiente y haz un commit por cada tarea completada y verificada. Muéstrame el diff y el hash del commit. Por ahora, no hagas push.
~~~~

### Seguimiento que amplió el alcance a todos los métodos y bloques nuevos

~~~text
Continúa en feat/hashset. Delimita todos los bloques de código que agreguemos para HashSet en este proyecto, tanto los que ya existen como los que agreguemos después. Usa este formato:

//**** INICIO: HashSet - buscarPersona ****//
// Aquí va el bloque de código.
//**** FIN: HashSet - buscarPersona ****//

Sustituye buscarPersona por el nombre de la tarea correspondiente. Aplica el mismo formato a corregirPais, registrarInscripcion, cancelarInscripcion y contarPersonasPorPais, y a cualquier método auxiliar o bloque adicional que agregues para HashSet. Si un método contiene varias estructuras, rodea únicamente el bloque de HashSet. Si agregas un método auxiliar completo, rodea el método completo.

Haz un commit local por cada tarea completada y verificada, con su nombre en el mensaje. Por ejemplo:
feat(hashset): implementar corregirPais

Incluye los marcadores en el mismo commit de la tarea. Si el código ya está en un commit anterior, agrega los marcadores en un commit aparte. Mantén los cambios en feat/hashset y muéstrame el hash de cada commit. Por ahora, no hagas push.
~~~

### Respuesta y verificación

En la captura, el agente reportó que añadió dos líneas de marcadores alrededor de `buscarPersona` en `Operaciones.java` y que la compilación pasó. Reportó el commit local `1ff075c0bc8b95f136fa5c698aea33a23c87e14e` y que en ese momento no hizo push. La captura no muestra el hash del commit de implementación ni la salida de una nueva ejecución de las pruebas funcionales. El agente indicó que no pudo guardar la regla para sesiones futuras. La regla se redactó después en `AGENTS.md` para que el equipo pueda incorporar el mismo archivo en sus ramas. [Captura de los marcadores y el commit](https://chatgpt.com/library?file_id=libfile_4fe3394e48f08191b46597847c4c36a1&account_id=personal)

## 3. Implementar corregirPais

### Prompt preparado

~~~text
Continúa en feat/hashset. Implementa únicamente corregirPais para HashSet en Operaciones.java. Usa ArrayList como referencia y conserva las firmas y los validadores existentes.

Devuelve true solo cuando la persona existe, el país de destino existe y es distinto del actual. Como Persona es inmutable y su identidad depende del ID, valida primero, retira la persona anterior del HashSet y agrega la nueva con el mismo ID y nombre. Conserva las inscripciones vinculadas a ese ID.

Delimita todo bloque de código que agregues para esta tarea, incluidos los auxiliares si hacen falta, con este formato:

//**** INICIO: HashSet - corregirPais ****//
//**** FIN: HashSet - corregirPais ****//

Compila todos los fuentes con javac --release 11. Prueba estos casos en orden:
1. P00002 a CRI devuelve true.
2. P99999 a ECU devuelve false.
3. P00003 a ZZZ devuelve false y P00003 conserva COL.
4. P00002 a CRI otra vez devuelve false.

Verifica que buscarPersona devuelve P00002 con país CRI, que I00002-1 sigue vinculada a la misma persona y que los totales siguen en 12 países, 6000 personas y 6900 inscripciones.

Si las pruebas pasan, haz un commit local solo para esta tarea:
feat(hashset): implementar corregirPais

Muéstrame el hash, el diff y el resultado de las pruebas. Por ahora, no hagas push.
~~~

### Estado de la evidencia

La conversación disponible confirma que se redactó el prompt. Queda por recuperar la respuesta del agente, el diff, el estado de Git y las salidas de compilación o pruebas si se ejecutaron.

## Datos por recuperar en Codespaces

- Los prompts realmente enviados y sus seguimientos, cotejados con los borradores de este archivo.
- Las respuestas completas y salidas que respalden cada caso de `buscarPersona` y `corregirPais`.
- Los commits de implementación y el diff correspondiente, verificados con Git.
- Las entradas de `registrarInscripcion`, `cancelarInscripcion` y `contarPersonasPorPais` conforme se avance.
