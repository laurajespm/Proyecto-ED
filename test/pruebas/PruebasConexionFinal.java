package pruebas;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import deportes.Comunidad;
import deportes.Deporte;
import deportes.Estudiante;
import deportes.SistemaDeportesFinal;
import estructuras.DLL;

// Pruebas de las conexiones (RF5 y RF6) y de las comunidades (RF4) del sistema final con los 16 estudiantes de
// datos/estudiantes.txt, incluido lo que pasa al eliminar al estudiante que hace de puente y al volver a unir
// los grupos. Se corre desde la carpeta del proyecto: java -cp out pruebas.PruebasConexionFinal
public class PruebasConexionFinal {

    private static int pasaron = 0;
    private static int total = 0;

    public static void main(String[] args) throws IOException {
        System.out.println("== Conexiones y comunidades en SistemaDeportesFinal ==");
        SistemaDeportesFinal s = cargar("datos/estudiantes.txt");
        conexiones(s);
        eliminarElPuente(s);
        volverAUnir(s);
        interesQueNadiePractica();

        System.out.println();
        System.out.println(pasaron + " de " + total + " pruebas pasaron");
        if (pasaron != total) {
            System.exit(1);
        }
    }

    // lee el archivo de ejemplo con el mismo formato que la interfaz: id;nombre;practica;intereses
    static SistemaDeportesFinal cargar(String ruta) throws IOException {
        SistemaDeportesFinal s = new SistemaDeportesFinal();
        try (BufferedReader lector = new BufferedReader(new FileReader(ruta, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                if (linea.isBlank() || linea.startsWith("#")) {
                    continue;
                }
                String[] p = linea.split(";", -1);
                s.registrarEstudiante(Integer.parseInt(p[0]), p[1], p[2].split(","), p[3].split(","));
            }
        }
        return s;
    }

    static String nombres(DLL<Estudiante> camino) {
        StringBuilder texto = new StringBuilder();
        for (Estudiante e : camino) {
            texto.append(texto.length() == 0 ? "" : ", ").append(e.getNombre());
        }
        return texto.toString();
    }

    static String tamanos(DLL<Comunidad> comunidades) {
        StringBuilder texto = new StringBuilder();
        for (Comunidad c : comunidades) {
            texto.append(texto.length() == 0 ? "" : " ").append(c.getEstudiantes().size());
        }
        return texto.toString();
    }

    // cada pareja seguida del camino tiene que compartir al menos un deporte
    static boolean caminoValido(DLL<Estudiante> camino) {
        Estudiante anterior = null;
        for (Estudiante e : camino) {
            if (anterior != null && !compartenDeporte(anterior, e)) {
                return false;
            }
            anterior = e;
        }
        return true;
    }

    static boolean compartenDeporte(Estudiante a, Estudiante b) {
        for (Estudiante.Practica pa : a.getPractica()) {
            for (Estudiante.Practica pb : b.getPractica()) {
                if (pa.getDeporte() == pb.getDeporte()) {
                    return true;
                }
            }
        }
        return false;
    }

    static void conexiones(SistemaDeportesFinal s) {
        verificar("los 16 estudiantes forman tres comunidades, de 8, 3 y 3", tamanos(s.comunidades()).equals("8 3 3"));
        DLL<Estudiante> ana = s.buscarConexion(1001);
        verificar("Ana llega a Marta a través de Luis", nombres(ana).equals("Ana Torres, Luis Peña, Marta Díaz"));
        Deporte interes = s.deporteDeInteresDe(1001, ana.topBack());
        verificar("el deporte de interés que practica Marta es Natación",
                interes != null && interes.getNombreCurso().equals("Natación"));
        verificar("cada pareja del camino de Ana comparte un deporte", caminoValido(ana));
        DLL<Estudiante> daniel = s.buscarConexion(1012);
        verificar("Daniel tiene conexión directa con Laura Ortiz (ajedrez)",
                nombres(daniel).equals("Daniel Suárez, Laura Ortiz"));
        DLL<Estudiante> andres = s.buscarConexion(1006);
        verificar("Andrés llega a quien juega fútbol con 3 intermediarios", andres.size() == 5 && caminoValido(andres));
        verificar("Carlos no tiene conexión: nadie de su comunidad practica taekwondo", s.buscarConexion(1004).isEmpty());
        verificar("Felipe no practica nada, así que no está conectado con nadie", s.buscarConexion(1016).isEmpty());
        verificar("Ana y Natalia están en la misma comunidad; Ana y Julián no",
                s.mismaComunidad(1001, 1015) && !s.mismaComunidad(1001, 1008));
        verificar("consultar la misma comunidad con un ID que no existe da error", lanza(() -> s.mismaComunidad(1001, 9999)));
    }

    static void eliminarElPuente(SistemaDeportesFinal s) {
        s.eliminarEstudiante(1002);
        verificar("sin Luis, Ana pierde la conexión con la natación", s.buscarConexion(1001).isEmpty());
        verificar("sin Luis, Ana y Marta quedan en comunidades distintas", !s.mismaComunidad(1001, 1003));
        verificar("la comunidad grande se parte: ahora hay cuatro, de 2, 5, 3 y 3",
                tamanos(s.comunidades()).equals("2 5 3 3"));
        s.eliminarEstudiante(1007);
        verificar("al eliminar también a Valentina, Ana queda sin comunidad", tamanos(s.comunidades()).equals("5 3 3"));
    }

    static void volverAUnir(SistemaDeportesFinal s) {
        s.registrarEstudiante(3000, "Nuevo Puente", new String[] {"fútbol", "rugby"}, new String[0]);
        verificar("alguien que juega fútbol y rugby vuelve a unir a Ana con Marta", s.mismaComunidad(1001, 1003));
        verificar("y Ana recupera la conexión, ahora a través de él",
                nombres(s.buscarConexion(1001)).equals("Ana Torres, Nuevo Puente, Marta Díaz"));
        verificar("vuelven a ser tres comunidades, la primera de 7", tamanos(s.comunidades()).equals("7 3 3"));
    }

    static void interesQueNadiePractica() {
        SistemaDeportesFinal s = new SistemaDeportesFinal();
        s.registrarEstudiante(1, "Ana Torres", new String[] {"Fútbol"}, new String[] {"Esgrima"});
        s.registrarEstudiante(2, "Luis Peña", new String[] {"Fútbol"}, new String[] {"Esgrima"});
        verificar("si nadie practica el deporte de interés, no hay conexión", s.buscarConexion(1).isEmpty());
        s.registrarEstudiante(3, "Marta Díaz", new String[] {"Esgrima"}, new String[0]);
        verificar("Marta practica esgrima pero no comparte deportes con ellos: sigue sin conexión",
                s.buscarConexion(1).isEmpty());
        s.registrarEstudiante(4, "Carlos Rojas", new String[] {"Fútbol", "Esgrima"}, new String[0]);
        verificar("Carlos practica los dos: Ana tiene conexión directa con él",
                nombres(s.buscarConexion(1)).equals("Ana Torres, Carlos Rojas"));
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
