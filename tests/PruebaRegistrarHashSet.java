import java.util.Arrays;
import java.util.List;

//**** INICIO: HashSet - registrarInscripcion ****//
public class PruebaRegistrarHashSet {
    public static void main(String[] args) throws Exception {
        Datos datos=new Datos();
        Estado estado=new Estado(Estado.Tipo.HashSet,datos);
        Flujo.probar(estado,datos,Flujo.Metodo.BUSCAR);
        Flujo.Resultado correccion=Flujo.probar(estado,datos,Flujo.Metodo.CORREGIR);
        Persona persona=Operaciones.buscarPersona(estado,"P00002");
        Persona otra=Operaciones.buscarPersona(estado,"P00003");
        boolean conservaInscripcion=estado.inscripciones.conjunto.stream()
            .anyMatch(i->i.id.equals("I00002-1") && i.idPersona.equals("P00002"));
        if(!"CRI".equals(persona.codigoPais) || !"COL".equals(otra.codigoPais) ||
           !conservaInscripcion || estado.paises.conjunto.size()!=12 ||
           estado.personas.conjunto.size()!=6000 || estado.inscripciones.conjunto.size()!=6900)
            throw new AssertionError("Estado incorrecto después de corregirPais");
        System.out.println("buscarPersona: escenario e integridad OK");
        System.out.println("corregirPais: "+correccion.salida+"; P00002=CRI; P00003=COL; I00002-1=P00002");
        System.out.println("Totales tras corregirPais: 12 países, 6000 personas, 6900 inscripciones");
        if(args.length>0 && args[0].equals("corregir"))return;

        Flujo.Resultado registro=Flujo.probar(estado,datos,Flujo.Metodo.REGISTRAR);
        List<Boolean> esperado=Arrays.asList(true,false,false,false,false);
        if(!esperado.equals(registro.salida) || estado.inscripciones.conjunto.size()!=6901)
            throw new AssertionError("Resultado o total de registrarInscripcion incorrecto");
        if(Operaciones.registrarInscripcion(estado,null,"P06000","Conferencias") ||
           Operaciones.registrarInscripcion(estado,"   ","P06000","Conferencias") ||
           Operaciones.registrarInscripcion(estado,"I06000-N4","P06000",null))
            throw new AssertionError("Se aceptó una entrada inválida");
        new Flujo.Plan(datos,Flujo.Metodo.REGISTRAR).validar(estado,registro.salida);
        System.out.println("registrarInscripcion: "+registro.salida);
        System.out.println("Códigos nulo y vacío, y actividad nula: rechazados");
        System.out.println("Totales finales: 12 países, 6000 personas, 6901 inscripciones");
        System.out.println("Validadores de Flujo: OK");

        //**** INICIO: HashSet - cancelarInscripcion ****//
        Flujo.Resultado cancelacion=Flujo.probar(estado,datos,Flujo.Metodo.CANCELAR);
        if(!Arrays.asList(true,true,false,false).equals(cancelacion.salida))
            throw new AssertionError("Resultado de cancelarInscripcion incorrecto");
        if(estado.inscripciones.conjunto.stream().anyMatch(i->i.id.equals("I00002-1") || i.id.equals("I00001-1")) ||
           estado.inscripciones.conjunto.stream().noneMatch(i->i.id.equals("I00001-2") && i.idPersona.equals("P00001")) ||
           estado.inscripciones.conjunto.stream().noneMatch(i->i.id.equals("I06000-N1") && i.idPersona.equals("P06000")) ||
           !"CRI".equals(Operaciones.buscarPersona(estado,"P00002").codigoPais) ||
           estado.paises.conjunto.size()!=12 || estado.personas.conjunto.size()!=6000 ||
           estado.inscripciones.conjunto.size()!=6899)
            throw new AssertionError("Estado incorrecto después de cancelarInscripcion");
        if(Operaciones.cancelarInscripcion(estado,null))
            throw new AssertionError("Se canceló una inscripción con código nulo");
        new Flujo.Plan(datos,Flujo.Metodo.CANCELAR).validar(estado,cancelacion.salida);
        System.out.println("cancelarInscripcion: "+cancelacion.salida+"; código null: false");
        System.out.println("I00002-1 e I00001-1 eliminadas; P00002=CRI; I00001-2 e I06000-N1 conservadas");
        System.out.println("Totales finales: 12 países, 6000 personas, 6899 inscripciones");
        System.out.println("Validador de Flujo tras cancelación: OK");
        //**** FIN: HashSet - cancelarInscripcion ****//

        //**** INICIO: HashSet - contarPersonasPorPais ****//
        Flujo.Resultado conteo=Flujo.probar(estado,datos,Flujo.Metodo.CONTAR);
        java.util.Map<?,?> resultado=(java.util.Map<?,?>)conteo.salida;
        if(resultado.size()!=12 || resultado.values().stream().anyMatch(n->!Integer.valueOf(500).equals(n)) ||
           estado.inscripciones.conjunto.size()!=6899)
            throw new AssertionError("Conteo final incorrecto");
        Estado conPaisVacio=new Estado(Estado.Tipo.HashSet,datos);
        conPaisVacio.paises.conjunto.add(new Pais("ZZZ","País sin personas"));
        java.util.Map<String,Integer> conteoPaisVacio=Operaciones.contarPersonasPorPais(conPaisVacio);
        if(conteoPaisVacio.size()!=13 || !Integer.valueOf(0).equals(conteoPaisVacio.get("ZZZ")) ||
           conteoPaisVacio.values().stream().mapToInt(Integer::intValue).sum()!=6000)
            throw new AssertionError("No se incluyó el país sin personas");
        System.out.println("contarPersonasPorPais: "+resultado);
        System.out.println("País sin personas ZZZ: "+conteoPaisVacio.get("ZZZ")+"; total de personas: 6000");
        System.out.println("Inscripciones finales: "+estado.inscripciones.conjunto.size());
        System.out.println("Validador de Flujo tras conteo: OK");
        //**** FIN: HashSet - contarPersonasPorPais ****//
    }
}
//**** FIN: HashSet - registrarInscripcion ****//
