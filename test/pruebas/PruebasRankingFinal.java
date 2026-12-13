package pruebas;

import java.util.Random;

import deportes.ConteoDeporte;
import deportes.Deporte;
import deportes.Estudiante;
import deportes.SistemaDeportesFinal;
import estructuras.DLL;

// Pruebas del ranking de deportes (RF7, árbol AVL), de los deportes más pedidos (montículo) y del listado
// por ID (heapsort) en el sistema final. Uso: java -cp out pruebas.PruebasRankingFinal
public class PruebasRankingFinal {

    private static int pasaron = 0;
    private static int total = 0;

    public static void main(String[] args) {
        System.out.println("== Ranking, deportes más pedidos y listado por ID ==");
        rankingOrdenado();
        rankingSeActualiza();
        masPedidos();
        listadoPorId();

        System.out.println();
        System.out.println(pasaron + " de " + total + " pruebas pasaron");
        if (pasaron != total) {
            System.exit(1);
        }
    }

    static SistemaDeportesFinal ejemplo() {
        SistemaDeportesFinal s = new SistemaDeportesFinal();
        s.registrarEstudiante(1, "Ana Torres", new String[] {"Fútbol", "Tenis"}, new String[] {"Natación"});
        s.registrarEstudiante(2, "Luis Peña", new String[] {"Fútbol", "Rugby"}, new String[] {"Natación"});
        s.registrarEstudiante(3, "Marta Díaz", new String[] {"Fútbol", "Ajedrez"}, new String[] {"Rugby"});
        s.registrarEstudiante(4, "Carlos Rojas", new String[] {"Ajedrez"}, new String[] {"Natación", "Tenis"});
        return s;
    }

    static String nombres(DLL<Deporte> deportes) {
        StringBuilder texto = new StringBuilder();
        for (Deporte d : deportes) {
            texto.append(texto.length() == 0 ? "" : ", ").append(d.getNombreCurso());
        }
        return texto.toString();
    }

    static void rankingOrdenado() {
        SistemaDeportesFinal s = ejemplo();
        // Fútbol 3; Ajedrez 2; Rugby y Tenis 1 (empate: alfabético); Natación 0 (solo interés)
        verificar("de más a menos practicantes y empates en orden alfabético",
                nombres(s.deportesPorPracticantes()).equals("Fútbol, Ajedrez, Rugby, Tenis, Natación"));
        boolean noCrece = true;
        int anterior = Integer.MAX_VALUE;
        for (Deporte d : s.deportesPorPracticantes()) {
            noCrece &= d.getCantidadPracticantes() <= anterior;
            anterior = d.getCantidadPracticantes();
        }
        verificar("las cantidades nunca suben a lo largo del ranking", noCrece);
    }

    static void rankingSeActualiza() {
        SistemaDeportesFinal s = ejemplo();
        s.registrarEstudiante(5, "Sofía Gómez", new String[] {"Natación", "Tenis"}, new String[0]);
        verificar("al registrar, Tenis sube a 2 y Natación entra con 1",
                nombres(s.deportesPorPracticantes()).equals("Fútbol, Ajedrez, Tenis, Natación, Rugby"));
        s.eliminarEstudiante(1);
        s.eliminarEstudiante(2);
        verificar("al eliminar, Fútbol baja a 1 y Rugby a 0",
                nombres(s.deportesPorPracticantes()).equals("Ajedrez, Fútbol, Natación, Tenis, Rugby"));
        verificar("el AVL del ranking sigue balanceado (altura ≤ 1,44 log₂(d + 2))",
                s.alturaRanking() <= 1.44 * Math.log(s.cantidadDeportes() + 2) / Math.log(2));
    }

    static void masPedidos() {
        SistemaDeportesFinal s = ejemplo();
        // demanda: Natación 3, Rugby 1, Tenis 1, Fútbol 0, Ajedrez 0
        DLL<ConteoDeporte> dos = s.deportesMasPedidos(2);
        verificar("los dos más pedidos son Natación (3) y Rugby (1); el empate se decide por nombre",
                dos.toString().equals("[Natación (3), Rugby (1)]"));
        verificar("pedir más de los que hay devuelve todos", s.deportesMasPedidos(50).size() == s.cantidadDeportes());
        verificar("pedir 0 no devuelve nada", s.deportesMasPedidos(0).isEmpty());
        s.eliminarEstudiante(4);
        verificar("al eliminar a Carlos, Natación baja a 2 y Tenis a 0",
                s.deportesMasPedidos(1).toString().equals("[Natación (2)]")
                        && s.demandaDe(buscarDeporte(s, "Tenis")) == 0);
    }

    static Deporte buscarDeporte(SistemaDeportesFinal s, String nombre) {
        for (Deporte d : s.deportesPorPracticantes()) {
            if (d.getNombreCurso().equals(nombre)) {
                return d;
            }
        }
        return null;
    }

    static void listadoPorId() {
        SistemaDeportesFinal s = new SistemaDeportesFinal();
        Random azar = new Random(2026);
        int n = 2000;
        int[] ids = new int[n];
        for (int i = 0; i < n; i++) {
            ids[i] = i * 3 + 7;
        }
        for (int i = n - 1; i > 0; i--) {
            int j = azar.nextInt(i + 1);
            int t = ids[i];
            ids[i] = ids[j];
            ids[j] = t;
        }
        for (int id : ids) {
            s.registrarEstudiante(id, "Estudiante " + id, new String[] {"Deporte " + (id % 7)}, new String[0]);
        }
        DLL<Estudiante> lista = s.estudiantesPorId();
        boolean creciente = true;
        int anterior = Integer.MIN_VALUE;
        for (Estudiante e : lista) {
            creciente &= e.getId() > anterior;
            anterior = e.getId();
        }
        verificar("2000 estudiantes registrados en desorden salen ordenados por ID (heapsort)",
                creciente && lista.size() == n);
        verificar("el listado no saca a nadie de la tabla hash", s.cantidadEstudiantes() == n
                && s.buscarEstudiante(ids[0]) != null);
    }

    static void verificar(String descripcion, boolean ok) {
        total++;
        if (ok) {
            pasaron++;
        }
        System.out.println((ok ? "PASÓ  " : "FALLÓ ") + descripcion);
    }
}