import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Ejecuta el flujo HashMap y genera un informe visual que no requiere Swing. */
public final class ReporteHashMap {
    private static final class Paso {
        final Flujo.Metodo metodo;
        final long nanosegundos;
        final String detalle;
        final int paises;
        final int personas;
        final int inscripciones;

        Paso(Flujo.Metodo metodo,long nanosegundos,String detalle,Estado estado) {
            this.metodo=metodo;
            this.nanosegundos=nanosegundos;
            this.detalle=detalle;
            paises=estado.paises.valores().size();
            personas=estado.personas.valores().size();
            inscripciones=estado.inscripciones.valores().size();
        }
    }

    private ReporteHashMap() {}

    public static Path generar(Datos datos,Path destino) throws IOException {
        Estado estado=new Estado(Estado.Tipo.HashMap,datos);
        List<Paso> pasos=new ArrayList<>();

        // Se ejecutan los cinco escenarios en el orden fijo que valida Flujo.
        for(Flujo.Metodo metodo:Flujo.Metodo.values()) {
            Flujo.Resultado resultado=Flujo.probar(estado,datos,metodo);
            Long tiempo=Mediciones.TIEMPOS.get(Estado.Tipo.HashMap).get(metodo);
            if(resultado.repetido || tiempo==null)
                throw new IllegalStateException("No se registró correctamente el escenario "+metodo.funcion+".");
            // Cada tarjeta conserva los resultados y cantidades posteriores a ese paso.
            pasos.add(new Paso(metodo,tiempo,detalle(metodo),estado));
        }

        // El HTML se construye después del flujo y se escribe como archivo independiente.
        String html=crearHtml(estado,pasos);
        Path absoluto=destino.toAbsolutePath().normalize();
        Path directorio=absoluto.getParent();
        if(directorio!=null)Files.createDirectories(directorio);
        Files.write(absoluto,html.getBytes(StandardCharsets.UTF_8));
        return absoluto;
    }

    private static String detalle(Flujo.Metodo metodo) {
        switch(metodo) {
            // Paso 1: comprobar búsquedas existentes, inexistentes y con ID nulo.
            case BUSCAR:return "Cuatro búsquedas: P00001 y P06000 existen; P99999 y el ID nulo no.";
            // Paso 2: cambiar un país y rechazar las solicitudes inválidas.
            case CORREGIR:return "P00002 cambia de ECU a CRI; las otras tres solicitudes se rechazan.";
            // Paso 3: aceptar una inscripción y rechazar duplicados y datos inválidos.
            case REGISTRAR:return "Se agrega I06000-N1; los códigos duplicados, actividad repetida y datos inválidos se rechazan.";
            // Paso 4: cancelar solo las inscripciones encontradas, sin borrar personas.
            case CANCELAR:return "Se eliminan I00002-1 e I00001-1; los códigos inexistente y ya cancelado no alteran el estado.";
            // Paso 5: contar personas por país, independientemente de sus inscripciones.
            default:return "Se cuentan personas únicas por país, incluyendo países y personas sin inscripción.";
        }
    }

    private static String crearHtml(Estado estado,List<Paso> pasos) {
        StringBuilder html=new StringBuilder();
        long maximo=1;
        for(Paso paso:pasos)maximo=Math.max(maximo,paso.nanosegundos);

        html.append("<!doctype html><html lang=\"es\"><head><meta charset=\"utf-8\">")
            .append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">")
            .append("<title>Resultados HashMap · Congreso</title><style>")
            .append("body{margin:0;background:#f2f6fb;color:#172b4d;font:16px Arial,sans-serif}")
            .append("header{background:#123b63;color:white;padding:32px max(24px,calc((100% - 1050px)/2))}")
            .append("header h1{margin:0 0 8px;font-size:30px}header p{margin:0;color:#d9e8f5}")
            .append("main{max-width:1050px;margin:26px auto;padding:0 20px}")
            .append(".kpis{display:grid;grid-template-columns:repeat(auto-fit,minmax(170px,1fr));gap:14px}")
            .append(".card,.panel{background:white;border:1px solid #dce5ef;border-radius:12px;padding:18px;box-shadow:0 3px 12px #163a5a0d}")
            .append(".kpi{color:#59718b;font-size:13px;text-transform:uppercase}.value{display:block;font-size:27px;font-weight:bold;margin-top:8px}")
            .append("h2{font-size:21px;margin:28px 0 14px}.steps{display:grid;gap:12px}")
            .append(".step{display:grid;grid-template-columns:1fr auto;gap:10px 24px;align-items:center}")
            .append(".step h3{margin:0 0 7px}.step p{margin:0;color:#53677d;line-height:1.5}")
            .append(".badge{color:#126b4a;background:#e4f6ed;border-radius:20px;padding:7px 10px;font-size:13px;font-weight:bold}")
            .append(".time{text-align:right;font-size:20px;font-weight:bold}.time small{display:block;color:#71839a;font-size:12px;font-weight:normal}")
            .append(".bar{grid-column:1/-1;height:9px;background:#eaf0f6;border-radius:8px;overflow:hidden}")
            .append(".bar span{display:block;height:100%;background:#198b91;border-radius:8px}")
            .append(".table-wrap{overflow-x:auto}table{width:100%;border-collapse:collapse;background:white}")
            .append("th,td{text-align:left;padding:11px 13px;border-bottom:1px solid #e4ebf2}th{background:#edf3f8;color:#405a73}")
            .append("td:last-child,th:last-child{text-align:right}.note{color:#60758c;line-height:1.6}")
            .append("footer{margin:28px 0;color:#72849a;font-size:13px}")
            .append("@media(max-width:600px){header h1{font-size:24px}.step{grid-template-columns:1fr}.time{text-align:left}.bar{grid-column:1}}")
            .append("</style></head><body><header><h1>Resultados de HashMap</h1>")
            .append("<p>Flujo completo del Congreso · cada escenario fue validado por Flujo.probar</p></header><main>")
            .append("<section class=\"kpis\">");
        kpi(html,"Países",estado.paises.valores().size());
        kpi(html,"Personas",estado.personas.valores().size());
        kpi(html,"Inscripciones",estado.inscripciones.valores().size());
        kpi(html,"Escenarios aprobados",pasos.size()+" / 5");
        html.append("</section><h2>Escenarios y mediciones</h2><section class=\"steps\">");

        for(int i=0;i<pasos.size();i++) {
            Paso paso=pasos.get(i);
            int ancho=(int)Math.max(2,Math.round(paso.nanosegundos*100.0/maximo));
            html.append("<article class=\"card step\"><div><h3>").append(i+1).append(". ")
                .append(escapar(paso.metodo.etiqueta)).append("</h3><p>")
                .append(escapar(paso.detalle)).append("</p><p class=\"note\">Estado después: ")
                .append(paso.paises).append(" países · ").append(paso.personas).append(" personas · ")
                .append(paso.inscripciones).append(" inscripciones</p></div><div>")
                .append("<span class=\"badge\">VALIDADO</span><div class=\"time\">")
                .append(formatoMs(paso.nanosegundos)).append(" ms<small>")
                .append(paso.nanosegundos).append(" ns</small></div></div><div class=\"bar\"><span style=\"width:")
                .append(ancho).append("%\"></span></div></article>");
        }

        html.append("</section><h2>Personas por país al finalizar</h2><div class=\"panel table-wrap\">")
            .append("<table><thead><tr><th>Código</th><th>País</th><th>Personas</th></tr></thead><tbody>");
        Map<String,Integer> conteo=Operaciones.contarPersonasPorPais(estado);
        for(Pais pais:datosOrdenados(estado)) {
            html.append("<tr><td>").append(escapar(pais.id)).append("</td><td>")
                .append(escapar(pais.nombre)).append("</td><td>").append(conteo.get(pais.id)).append("</td></tr>");
        }
        html.append("</tbody></table></div><h2>Qué muestran estos resultados</h2>")
            .append("<p class=\"note\">El flujo inicia con el CSV original. Los cambios se conservan entre los pasos. ")
            .append("El conteo se calcula sobre personas, no sobre inscripciones: una persona con varias inscripciones ")
            .append("se cuenta una sola vez. Las barras comparan los tiempos de estos cinco escenarios en esta ejecución; ")
            .append("no implican que HashMap sea siempre más rápido en cualquier carga.</p>")
            .append("<footer>Informe generado desde los datos y validadores del proyecto. Los tiempos dependen de la JVM y del equipo.</footer>")
            .append("</main></body></html>");
        return html.toString();
    }

    private static List<Pais> datosOrdenados(Estado estado) {
        List<Pais> paises=new ArrayList<>(estado.paises.valores());
        paises.sort((a,b)->a.id.compareTo(b.id));
        return paises;
    }

    private static void kpi(StringBuilder html,String etiqueta,Object valor) {
        html.append("<article class=\"card\"><span class=\"kpi\">").append(escapar(etiqueta))
            .append("</span><span class=\"value\">").append(escapar(String.valueOf(valor)))
            .append("</span></article>");
    }

    private static String formatoMs(long nanosegundos) {
        return String.format(Locale.ROOT,"%.6f",nanosegundos/1_000_000.0);
    }

    private static String escapar(String texto) {
        return texto.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
            .replace("\"","&quot;").replace("'","&#39;");
    }
}
