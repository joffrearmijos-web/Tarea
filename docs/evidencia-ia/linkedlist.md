# Registro de uso de inteligencia artificial

Joffre Armijos

Proyecto de Estructura de Datos: Gestión de un congreso y comparación de colecciones · Integrante: Joffre Francisco Armijos Narváez · Estructura asignada: LinkedList · Herramientas: Claude (Anthropic) y ayuda predictiva de Visual Studio Code · Noviembre de 2026

## 1. Declaración de uso

Sí utilicé herramientas de apoyo: Claude (inteligencia artificial conversacional) y la ayuda predictiva de Visual Studio Code. Usé Claude como tutor paso a paso para entender el enunciado y aprender a escribir mis cinco métodos de LinkedList. Pedí explícitamente que me guiara en lugar de darme el código hecho. En los métodos escribí yo la primera versión, la IA señaló errores y yo corregí. En buscarPersona, corregirPais, registrarInscripcion, cancelarInscripcion, y contarPersonasPorPais.

### Ayuda predictiva del editor (Visual Studio Code)

Mientras escribía los métodos en Visual Studio Code, usé la ayuda predictiva del editor, que sugiere código en el momento de escribirlo. La usé para completar nombres de clases, métodos y variables al teclear los bloques de LinkedList.

- Herramienta: Visual Studio Code, ayuda predictiva del editor. Se uso extensión de IA como GitHub Copilot.

- Dónde se usó: mientras se escribía el código de los métodos buscarPersona, corregirPais, registrarInscripcion, cancelarInscripcion, y contarPersonasPorPais.

- Qué aportó: sugerencias de nombres y sintaxis, y la detección de errores de escritura mientras escribía. La lógica de cada método (el orden de las validaciones y el uso de iteradores) la trabajé con Claude, como se detalla en la sección 3.

- Verificación: usé la ayuda predictiva para verificar el código, sobre todo errores de escritura (nombres de clases, métodos y variables). 

## 2. Resumen por producto

| Producto | Archivo y método | Primera versión | Aporte de la IA | Versión final |
| --- | --- | --- | --- | --- |
| Buscar | Operaciones.java, buscarPersona (LinkedList) | Mía, con errores (Tio, minúsculas, sintaxis del if) | Señaló errores, explicó .equals y el caso null | Mi versión corregida |
| Contar | Operaciones.java, contarPersonasPorPais (LinkedList) | Mía | Detectó Map<String.Integer> (debía llevar coma) | Mi versión corregida |
| Registrar inscripción | Operaciones.java, registrarInscripcion (LinkedList) | Plantilla de la IA; completé parte de los huecos (id.persona) y la IA corrigió | Explicó con ejemplo de filas y entregó el bloque para completar | Bloque de la IA, revisado por mí |
| Cancelar inscripción | Operaciones.java, cancelarInscripcion (LinkedList) | Plantilla de la IA; mi versión tenía errores (iterador, LinkedListe, it.remove mal ubicado) | Explicó con ejemplo de filas y entregó el bloque para completar | Bloque de la IA, revisado por mí |
| Corregir país | Operaciones.java, corregirPais (LinkedList) | Plantilla de la IA; mis huecos tenían errores (id, new Pais) | Explicó con ejemplo de filas y entregó el bloque para completar | Bloque de la IA, revisado por mí |

## 3. Registro detallado de las intervenciones

### 3.1 Comprensión del enunciado

- Producto y herramienta: explicación del proyecto (no modifica archivos). Claude.

- Prompt completo: «necesito guía paso a paso para que pueda entender y resolver la tarea».

- Datos proporcionados: PDF Planteamiento_proyecto_Congreso_Estructuras.pdf (y una segunda copia idéntica en la revisión final), Operaciones.java y Estado.java.

- Respuesta recibida: resumen de datos, métodos, escenarios, medición y entregables, y un plan de pasos. Incorporé el plan de trabajo; descarté sugerencias de estructuras porque la asignación a LinkedList la definió el equipo.

- Verificación: contraste del resumen con el PDF.

### 3.2 buscarPersona (LinkedList)

- Prompt completo: «me ha tocado trabajar con linkedlist me ayudas a ir paso a paso». Seguimiento: «explicación teorica y desarrollo modo plantilla, adjunto de nuevo con las correcciones:».

- Mis versiones sucesivas:

```java
if(e.tipo == Estado.Tio.linkedList) {
    for(persona p : e.personas.lista) {
        if(persona p: id.equals(p.id)) return p;
    }
    return null
}
```

```java
if(e.tipo == Estado.Tipo.LinkedList) {
    for(Persona p : e.personas.lista) {
        if(p.id.equals(id)) return p;
    }
    return null;
}
```

- Respuesta recibida: tabla de errores (nombres de tipo, mayúsculas, sintaxis del for y del if, ; faltante) y explicación de por qué p.id.equals(id) evita una excepción con null. Incorporé la corrección. Mi respuesta a la pregunta «por qué recorrer desde el inicio» fue «tiene la misma estructura de la ArrayList»; la IA aclaró la diferencia entre nodos encadenados y arreglo.

Verificación: trazado manual con los cuatro pasos del escenario 1 (P00001, P06000, P99999, null).

### 3.3 contarPersonasPorPais (LinkedList)

- Prompt completo: respuestas a las preguntas de la IA: «el valor seria null» y «porque tiene la misma estructura de la ArrayList y se comporta de la misma manera.», con mi código:

```java
if(e.tipo == Estado.Tipo.LinkedList) {
    Map<String.Integer> resultado = new TreeMap<>();
    for(Pais pais : e.paises.lista) resultado.put(pais.id,0);
    for(Persona persona:e.personas.lista)
    resultado.put(persona.codigoPais, resultado.get(persona.codigoPais)+1);
    return resultado;
}
```

- Respuesta recibida: la lógica era correcta; el único error era el punto en Map<String.Integer>. Explicó por qué el primer for pone los países en 0 (evitar null + 1). Incorporé la corrección.

- Verificación: razonamiento contra el resultado esperado (500 por país).

### 3.4 registrarInscripcion (LinkedList)

- Prompts completos: «[...] ilustrar mejor»; mi respuesta parcial: «“la persona de esta fila es la misma”: i.idPersona.equals( id.persona )» y «“la actividad de esta fila es la misma”: i.actividad.equals( id.actividad)»; luego «me puedes mostar una breve explicación». Mi explicación del paso 3 del escenario: «ha fallado en if(buscarPersona(e,idPersona)==null) return false; porque la persona ya esta registrada en ese taller,curso o evento respectivo» (la IA aclaró que lo rechaza el for). Sobre el paso 5 respondí «es lo mismo que el anterior» (la IA aclaró que lo rechaza la validación de actividad).

- Respuesta recibida: explicación con un ejemplo de filas, correcciones de cada error y el bloque para completar. Incorporé el bloque completo de la IA, que revisé con los cinco pasos del escenario 3.

- Verificación: trazado manual de los cinco pasos; falta la ejecución.

### 3.5 cancelarInscripcion (LinkedList)

- Prompts completos: mi versión 1:

```java
if(e.tipo == Estado.Tipo.LinkedList) {
    Iterator<Inscripcion> it = e.inscripciones.lista.iterador();
    while(it.LinkedListe()) {
        Inscripcion i = it.next();
        if(i.id.equals( it.remove )) {
            it.hasNext();
            return true;
        }
    }
    return false;
}
```

Mi versión 2 corrigió los métodos del iterador pero dejó iterador() y equals( id ). Respuesta al paso 4 del escenario 4: «devuelve false porque ya se elimino y no vuelve a aparecer en la siguiente busqueda» (correcta).

- Respuesta recibida: tabla de errores (iterator(), hasNext(), codigo, it.remove()), explicación de hasNext, next y remove, y el bloque corregido. Incorporé el bloque de la IA.

- Verificación: trazado manual de los cuatro pasos del escenario 4; falta la ejecución.

### 3.6 corregirPais (LinkedList)

- Prompts completos: «Con los 4 pasos del escenario 2, responde con tus palabras... [...] me puedes dar los detalles y las tablas»; después, mi código con los huecos para completar:

```java
if(p.id.equals( id )) {
    if(p.codigoPais.equals( codigoPais )) return false;
    it.set(new Persona(p.id, p.nombre, new Pais ));
    return true;
}
```

- Respuesta recibida: tabla de las tres decisiones, tabla de los cuatro pasos, explicación de existePais, de ListIterator y set, y por qué get(i) es costoso en LinkedList. Corrigió id por idPersona y new Pais por codigoPais. Incorporé el bloque corregido.

- Verificación: trazado manual de los cuatro pasos del escenario 2; falta la ejecución.
