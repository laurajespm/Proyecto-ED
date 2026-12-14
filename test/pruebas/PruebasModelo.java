package pruebas;

import deportes.Comunidad;
import deportes.CursoIntersemestral;
import deportes.Deporte;
import deportes.DeporteRepresentativo;
import deportes.Estudiante;
import deportes.Recreativo;
import deportes.Solicitud;
import estructuras.DLL;

// Pruebas del modelo de clases: Estudiante, los tres tipos de Deporte, Solicitud y Comunidad.
// Uso: java -cp out pruebas.PruebasModelo
public class PruebasModelo {

    private static int pasaron = 0;
    private static int total = 0;

    public static void main(String[] args) {
        System.out.println("== Modelo de clases ==");
        estudiante();
        tiposDeDeporte();
        cupos();
        solicitud();
        comunidad();

        System.out.println();
        System.out.println(pasaron + " de " + total + " pruebas pasaron");
        if (pasaron != total) {
            System.exit(1);
        }
    }

    static Estudiante estudiante(int id, String nombre) {
        return new Estudiante(nombre, id, 20, 3001234, nombre.toLowerCase().replace(' ', '.') + "@unal.edu.co",
                "Ingeniería", "Ingeniería de Sistemas");
    }

    static void estudiante() {
        Estudiante ana = estudiante(1001, "  Ana Torres ");
        verificar("el nombre se guarda sin espacios de más", ana.getNombre().equals("Ana Torres"));
        verificar("guarda los datos de contacto y la carrera", ana.getEdad() == 20
                && ana.getFacultad().equals("Ingeniería") && ana.getCarrera().equals("Ingeniería de Sistemas"));
        verificar("empieza sin deportes, sin intereses y sin solicitudes", ana.getPractica().isEmpty()
                && ana.getIntereses().isEmpty() && ana.getSolicitudesPendientes().isEmpty());
        verificar("dos estudiantes con el mismo ID son iguales y tienen el mismo hashCode",
                ana.equals(estudiante(1001, "Otra Persona")) && ana.hashCode() == estudiante(1001, "X").hashCode());
        verificar("con ID distinto no son iguales", !ana.equals(estudiante(1002, "Ana Torres")));
        verificar("un nombre vacío lanza excepción", lanza(() -> estudiante(1003, "   ")));
        verificar("toString muestra nombre e ID", ana.toString().equals("Ana Torres (ID 1001)"));
    }

    static void tiposDeDeporte() {
        Recreativo yoga = new Recreativo(1, "Yoga", "Lunes 7:00", 25, "Paula", 0.8, true);
        CursoIntersemestral natacion = new CursoIntersemestral(2, "Natación", "Junio", 30, "", "Carlos", 2026, 6);
        Estudiante capitana = estudiante(1005, "Sofía Gómez");
        DeporteRepresentativo futbol = new DeporteRepresentativo(3, "Fútbol", "Martes", 22, "", "Andrés",
                "Nivel avanzado", true, capitana, null);
        verificar("cada tipo guarda su nombre de tipo", yoga.getTipoCurso().equals("Recreativo")
                && natacion.getTipoCurso().equals("Intersemestral") && futbol.getTipoCurso().equals("Representativo"));
        verificar("el recreativo guarda la asistencia mínima y si permite cancelar",
                yoga.getPorcentajeAsistenciaMinima() == 0.8 && yoga.permiteCancelacionVoluntaria());
        verificar("el intersemestral guarda el periodo y la duración", natacion.getPeriodo() == 2026
                && natacion.getDuracion() == 6);
        verificar("el representativo guarda requisitos, convocatoria y capitana",
                futbol.getRequisitosNivel().equals("Nivel avanzado") && futbol.isConvocatoriaAbierta()
                        && futbol.getCapitanPrincipal() == capitana);
        futbol.setEstadoConvocatoria(false);
        verificar("la convocatoria se puede cerrar", !futbol.isConvocatoriaAbierta());
        verificar("sin lista de titulares, empieza con una vacía", futbol.getTitulares() != null
                && futbol.getTitulares().isEmpty());
        futbol.getTitulares().pushBack(capitana);
        verificar("los titulares se agregan a su lista", futbol.getTitulares().size() == 1);
    }

    static void cupos() {
        Deporte ajedrez = new Recreativo(4, "Ajedrez", "Viernes", 2, "Laura", 0.5, false);
        verificar("sin inscritos, los cupos disponibles son los máximos", ajedrez.getCuposDisponibles() == 2
                && ajedrez.getCantidadPracticantes() == 0);
        DLL<Estudiante> inscritos = ajedrez.getListaInscritos();
        inscritos.pushBack(estudiante(1, "Ana Torres"));
        inscritos.pushBack(estudiante(2, "Luis Peña"));
        verificar("con 2 inscritos y 2 cupos no queda ninguno", ajedrez.getCuposDisponibles() == 0
                && ajedrez.getCantidadPracticantes() == 2);
        inscritos.pushBack(estudiante(3, "Marta Díaz"));
        verificar("los cupos disponibles nunca son negativos", ajedrez.getCuposDisponibles() == 0);
        ajedrez.getColaEsperaInscripcion().enqueue(estudiante(4, "Carlos Rojas"));
        verificar("quien no alcanza cupo espera en la cola en orden de llegada",
                ajedrez.getColaEsperaInscripcion().dequeue().getId() == 4);
    }

    static void solicitud() {
        Estudiante ana = estudiante(1001, "Ana Torres");
        Deporte natacion = new Recreativo(5, "Natación", "Sábado", 20, "Marta", 0.7, true);
        Solicitud s = new Solicitud(ana, natacion, "Quiere aprender a nadar");
        verificar("la solicitud une a un estudiante con un deporte", s.getEstudiante() == ana
                && s.getDeporte() == natacion);
        s.setDescripcion("Nivel principiante");
        verificar("la descripción se puede cambiar", s.getDescripcion().equals("Nivel principiante"));
        ana.getSolicitudesPendientes().enqueue(natacion);
        natacion.getColaSolicitudes().enqueue(ana);
        verificar("el estudiante y el deporte guardan la solicitud en sus colas",
                ana.getSolicitudesPendientes().size() == 1 && natacion.getColaSolicitudes().size() == 1);
    }

    static void comunidad() {
        Comunidad c = new Comunidad(7);
        int[] ids = {1008, 1003, 1015, 1001, 1010};
        for (int id : ids) {
            c.getEstudiantes().insertar(id, estudiante(id, "Estudiante " + id));
        }
        StringBuilder orden = new StringBuilder();
        for (Estudiante e : c.getEstudiantes().valoresEnOrden()) {
            orden.append(e.getId()).append(' ');
        }
        verificar("la comunidad guarda su ID", c.getId() == 7);
        verificar("los miembros salen ordenados por ID, porque se guardan en un AVL",
                orden.toString().equals("1001 1003 1008 1010 1015 "));
        verificar("se puede buscar a un miembro por ID", c.getEstudiantes().buscar(1015) != null
                && c.getEstudiantes().buscar(1002) == null);
    }

    static boolean lanza(Runnable accion) {
        try {
            accion.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    static void verificar(String descripcion, boolean ok) {
        total++;
        if (ok) {
            pasaron++;
        }
        System.out.println((ok ? "PASÓ  " : "FALLÓ ") + descripcion);
    }
}
