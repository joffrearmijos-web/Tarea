import java.util.*;

/** ArrayList ya funciona. Implementen las cinco operaciones para las otras tres estructuras elegidas. */
public final class Operaciones {
    private Operaciones() {}
    private static UnsupportedOperationException pendiente(Estado e,String metodo) {
        return new UnsupportedOperationException("TODO: "+metodo+" para "+e.tipo);
    }
    // Arraylist
    public static Persona buscarPersona(Estado e,String id) {
        if(e.tipo==Estado.Tipo.ArrayList) {
            for(Persona p:e.personas.lista)if(p.id.equals(id))return p;
            return null;
        }
        //**** INICIO: HashSet - buscarPersona ****//
        if(e.tipo==Estado.Tipo.HashSet) {
            // Recorremos el conjunto para devolver la Persona almacenada con todos sus datos;
            // contains solo indica si existe un elemento equivalente.
            for(Persona p:e.personas.conjunto)if(p.id.equals(id))return p;
            return null;
        }
        //**** FIN: HashSet - buscarPersona ****//
        
        // TODO: resolver con la estructura activa elegida. Devolver null si no existe.
        //buscarPersona

		if(e.tipo == Estado.Tipo.LinkedList) {
			for(Persona p : e.personas.lista) {
				if(p.id.equals(id)) return p;
			}
			return null;
		}
        
        
        if(e.tipo==Estado.Tipo.HashMap) {
            // HashMap usa el id_persona como clave, por lo que la búsqueda es directa.
            if(id==null)return null;
            return e.personas.mapa.get(id);
        }
        // TODO: resolver con las demás estructuras activas elegidas.
        throw pendiente(e,"buscarPersona");
    }
    public static boolean corregirPais(Estado e,String idPersona,String codigoPais) {
        if(e.tipo==Estado.Tipo.ArrayList) {
            boolean existePais=false;
            for(Pais p:e.paises.lista)if(p.id.equals(codigoPais)){existePais=true;break;}
            if(!existePais)return false;
            for(int i=0;i<e.personas.lista.size();i++) {
                Persona p=e.personas.lista.get(i);
                if(p.id.equals(idPersona)) {
                    if(p.codigoPais.equals(codigoPais))return false;
                    e.personas.lista.set(i,new Persona(p.id,p.nombre,codigoPais));return true;
                }
            }
            return false;
        }
        //**** INICIO: HashSet - corregirPais ****//
        if(e.tipo==Estado.Tipo.HashSet) {
            boolean existePais=false;
            for(Pais p:e.paises.conjunto)if(p.id.equals(codigoPais)){existePais=true;break;}
            if(!existePais)return false;
            Persona persona=buscarPersona(e,idPersona);
            if(persona==null || persona.codigoPais.equals(codigoPais))return false;
            // La identidad depende del ID: hay que retirar la versión anterior antes de agregar la nueva.
            e.personas.conjunto.remove(persona);
            e.personas.conjunto.add(new Persona(persona.id,persona.nombre,codigoPais));
            return true;
        }
        //**** FIN: HashSet - corregirPais ****//
        
        if(e.tipo==Estado.Tipo.HashMap) {
            // En HashMap no se crea una persona si los parámetros no permiten el cambio.
            if(idPersona==null || codigoPais==null)return false;

            // Primero se verifica que el país solicitado exista.
            if(!e.paises.mapa.containsKey(codigoPais))return false;

            // Luego se obtiene la persona por su id; null indica que no existe.
            Persona persona=e.personas.mapa.get(idPersona);
            if(persona==null)return false;

            // Se rechaza el cambio si la persona ya pertenece a ese país.
            if(persona.codigoPais.equals(codigoPais))return false;

            // Se conserva el id y el nombre, cambiando solo el código de país.
            Persona actualizada=new Persona(persona.id,persona.nombre,codigoPais);
            e.personas.mapa.put(actualizada.id,actualizada);
            return true;
        }
        // TODO: validar país/persona y reemplazar la persona manteniendo su identidad.
        //corregirPais

		if(e.tipo == Estado.Tipo.LinkedList) {
		// decisión 1: ¿el país existe?
		boolean existePais = false;
		for(Pais p : e.paises.lista) {
			if(p.id.equals(codigoPais)) { existePais = true; break; }
		}
		if(!existePais) return false;

		// decisiones 2 y 3
		ListIterator<Persona> it = e.personas.lista.listIterator();
		while(it.hasNext()) {
			Persona p = it.next();
			if(p.id.equals( idPersona )) {
				if(p.codigoPais.equals( codigoPais )) return false;
				it.set(new Persona(p.id, p.nombre, codigoPais ));
				return true;
				}
			}
			return false;
		}
        
        
        throw pendiente(e,"corregirPais");
    }
    public static boolean registrarInscripcion(Estado e,String codigo,String idPersona,String actividad) {
        if(e.tipo==Estado.Tipo.ArrayList) {
            if(codigo==null || codigo.trim().isEmpty() || !Datos.ACTIVIDADES.contains(actividad))return false;
            if(buscarPersona(e,idPersona)==null)return false;
            for(Inscripcion i:e.inscripciones.lista)
                if(i.id.equals(codigo) || (i.idPersona.equals(idPersona) && i.actividad.equals(actividad)))return false;
            e.inscripciones.lista.add(new Inscripcion(codigo,idPersona,actividad));return true;
        }
        //**** INICIO: HashSet - registrarInscripcion ****//
        if(e.tipo==Estado.Tipo.HashSet) {
            if(codigo==null || codigo.trim().isEmpty() || !Datos.ACTIVIDADES.contains(actividad))return false;
            if(buscarPersona(e,idPersona)==null)return false;
            for(Inscripcion i:e.inscripciones.conjunto)
                if(i.id.equals(codigo) || (i.idPersona.equals(idPersona) && i.actividad.equals(actividad)))return false;
            return e.inscripciones.conjunto.add(new Inscripcion(codigo,idPersona,actividad));
        }
        //**** FIN: HashSet - registrarInscripcion ****//
        
        if(e.tipo==Estado.Tipo.HashMap) {
            // El código debe existir y no puede contener solo espacios.
            if(codigo==null || codigo.trim().isEmpty())return false;

            // La actividad debe pertenecer exactamente a las permitidas por Datos.
            if(!Datos.ACTIVIDADES.contains(actividad))return false;

            // La persona debe existir; no se crean personas nuevas al registrar.
            if(idPersona==null || !e.personas.mapa.containsKey(idPersona))return false;

            // El código de inscripción no puede repetirse en el mapa.
            if(e.inscripciones.mapa.containsKey(codigo))return false;

            // Tampoco se permite la misma persona con la misma actividad dos veces.
            for(Inscripcion inscripcion:e.inscripciones.mapa.values()) {
                if(inscripcion.idPersona.equals(idPersona) && inscripcion.actividad.equals(actividad))
                    return false;
            }

            // Solo se agrega la inscripción nueva, conservando países y personas.
            e.inscripciones.mapa.put(codigo,new Inscripcion(codigo,idPersona,actividad));
            return true;
        }
        // TODO: validar persona, código único, actividad válida y combinación persona/actividad única.
        // Agregar solo la inscripción: no duplicar Persona ni Pais.
        //registrarInscripcion

		if(e.tipo == Estado.Tipo.LinkedList) {
			if(codigo == null || codigo.trim().isEmpty() || !Datos.ACTIVIDADES.contains(actividad)) return false;
			if(buscarPersona(e, idPersona) == null) return false;
			for(Inscripcion i : e.inscripciones.lista) {
				if(i.id.equals(codigo) || (i.idPersona.equals(idPersona) && i.actividad.equals(actividad))) return false;
			}
			e.inscripciones.lista.add(new Inscripcion(codigo, idPersona, actividad));
			return true;
		}
        
        
        throw pendiente(e,"registrarInscripcion");
    }
    public static boolean cancelarInscripcion(Estado e,String codigo) {
        if(e.tipo==Estado.Tipo.ArrayList) {
            Iterator<Inscripcion> it=e.inscripciones.lista.iterator();
            while(it.hasNext())if(it.next().id.equals(codigo)){it.remove();return true;}
            return false;
        }
        //**** INICIO: HashSet - cancelarInscripcion ****//
        if(e.tipo==Estado.Tipo.HashSet) {
            Iterator<Inscripcion> it=e.inscripciones.conjunto.iterator();
            while(it.hasNext())if(it.next().id.equals(codigo)){it.remove();return true;}
            return false;
        }
        //**** FIN: HashSet - cancelarInscripcion ****//
        
        if(e.tipo==Estado.Tipo.HashMap) {
            // remove devuelve el elemento eliminado o null si el código no existe.
            if(codigo==null)return false;
            return e.inscripciones.mapa.remove(codigo)!=null;
        }
        // TODO: eliminar solo la inscripción. Conservar persona y país, aun sin otras inscripciones.
        //cancelarInscripcion

		if(e.tipo == Estado.Tipo.LinkedList) {
			Iterator<Inscripcion> it = e.inscripciones.lista.iterator();
			while(it.hasNext()) {
				Inscripcion i = it.next();
				if(i.id.equals( codigo )) {
					it.remove();
					return true;
				}
			}
			return false;
		}
        
        
        throw pendiente(e,"cancelarInscripcion");
    }
    public static Map<String,Integer> contarPersonasPorPais(Estado e) {
        if(e.tipo==Estado.Tipo.ArrayList) {
            Map<String,Integer> resultado=new TreeMap<>();
            for(Pais pais:e.paises.lista)resultado.put(pais.id,0);
            for(Persona persona:e.personas.lista)
                resultado.put(persona.codigoPais,resultado.get(persona.codigoPais)+1);
            return resultado;
        }
        //**** INICIO: HashSet - contarPersonasPorPais ****//
        if(e.tipo==Estado.Tipo.HashSet) {
            Map<String,Integer> resultado=new TreeMap<>();
            for(Pais pais:e.paises.conjunto)resultado.put(pais.id,0);
            for(Persona persona:e.personas.conjunto)
                resultado.put(persona.codigoPais,resultado.get(persona.codigoPais)+1);
            return resultado;
        }
        //**** FIN: HashSet - contarPersonasPorPais ****//
        
        if(e.tipo==Estado.Tipo.HashMap) {
            // Se crea un mapa auxiliar de salida; las tres colecciones de Estado no cambian.
            Map<String,Integer> resultado=new TreeMap<>();

            // Primero se incluyen los 12 países, incluso con cero personas.
            for(Pais pais:e.paises.mapa.values())resultado.put(pais.id,0);

            // Después se cuenta cada persona una sola vez según su país actual.
            for(Persona persona:e.personas.mapa.values()) {
                if(resultado.containsKey(persona.codigoPais))
                    resultado.put(persona.codigoPais,resultado.get(persona.codigoPais)+1);
            }
            return resultado;
        }
        // TODO: contar PERSONAS únicas por país; incluir quienes no tengan inscripción.
        // El mapa devuelto es un resultado auxiliar, no reemplaza las colecciones activas.
        //contarPersonasPorPais	

		if(e.tipo == Estado.Tipo.LinkedList) {
			Map<String,Integer> resultado = new TreeMap<>();
			for(Pais pais : e.paises.lista) resultado.put(pais.id,0);
			for(Persona persona:e.personas.lista)
			resultado.put(persona.codigoPais, resultado.get(persona.codigoPais)+1);
			return resultado;
		}
        
        
        throw pendiente(e,"contarPersonasPorPais");
    }
}
