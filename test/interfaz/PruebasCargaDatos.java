package interfaz;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

import deportes.SistemaDeportesFinal;

// Pruebas de las dos formas de llenar el sistema desde la interfaz gráfica: leer un archivo de texto y generar
// estudiantes al azar. Está en el paquete interfaz porque CargaDatos solo es visible ahí.
// Se corre desde la carpeta del proyecto: java -cp out interfaz.PruebasCargaDatos
public class PruebasCargaDatos {

    private static int pasaron = 0;
    private static int total = 0;

    public static void main(String[] args) throws IOException {
        System.out.println("== Carga de datos de la interfaz ==");
        archivoDeEjemplo();
        archivoConErrores();
        archivoQueNoExiste();
        datosAlAzar();

        System.out.println();
        System.out.println(pasaron + " de " + total + " pruebas pasaron");
        if (pasaron != total) {
            System.exit(1);
        }
    }

    static void archivoDeEjemplo() throws IOException {
        SistemaDeportesFinal s = new SistemaDeportesFinal();
        String resumen = CargaDatos.cargarArchivo(s, "datos/estudiantes.txt");
        verificar("el archivo de ejemplo carga 16 estudiantes sin errores",
                resumen.equals("16 estudiantes cargados") && s.cantidadEstudiantes() == 16);
        verificar("Felipe, sin deportes que practica, también se carga", s.buscarEstudiante(1016) != null
                && s.buscarEstudiante(1016).getPractica().isEmpty());
    }

    static void archivoConErrores() throws IOException {
        File archivo = File.createTempFile("estudiantes", ".txt");
        archivo.deleteOnExit();
        try (PrintWriter salida = new PrintWriter(new FileWriter(archivo, StandardCharsets.UTF_8))) {
            salida.println("﻿# primera línea con marca de orden de bytes, como la guarda el Bloc de notas");
            salida.println("1;Ana Torres;Fútbol;Natación");
            salida.println("");
            salida.println("abc;Sin ID numérico;Rugby;");
            salida.println("2;Solo tres campos;Rugby");
            salida.println("1;ID repetido;Rugby;");
            salida.println("3;Marta Díaz;Rugby,Natación;");
        }
        SistemaDeportesFinal s = new SistemaDeportesFinal();
        String resumen = CargaDatos.cargarArchivo(s, archivo.getPath());
        verificar("se cargan las 2 líneas buenas y se ignoran las 3 con error", s.cantidadEstudiantes() == 2
                && resumen.startsWith("2 estudiantes cargados, 3 líneas ignoradas"));
        verificar("el resumen dice en qué línea está cada error", resumen.contains("línea 4")
                && resumen.contains("línea 5") && resumen.contains("línea 6"));
        verificar("el estudiante del ID repetido no reemplaza al primero",
                s.buscarEstudiante(1).getNombre().equals("Ana Torres"));
    }

    static void archivoQueNoExiste() {
        boolean lanzo;
        try {
            CargaDatos.cargarArchivo(new SistemaDeportesFinal(), "datos/no-existe.txt");
            lanzo = false;
        } catch (IOException e) {
            lanzo = true;
        }
        verificar("un archivo que no existe lanza IOException para que la interfaz muestre el error", lanzo);
    }

    static void datosAlAzar() {
        SistemaDeportesFinal a = new SistemaDeportesFinal();
        SistemaDeportesFinal b = new SistemaDeportesFinal();
        CargaDatos.generar(a, 500, 20, 7);
        CargaDatos.generar(b, 500, 20, 7);
        verificar("se generan 500 estudiantes con a lo sumo 20 deportes",
                a.cantidadEstudiantes() == 500 && a.cantidadDeportes() <= 20);
        boolean iguales = true;
        for (int id = 1; id <= 500; id++) {
            iguales &= a.buscarEstudiante(id) != null && b.buscarEstudiante(id) != null
                    && a.buscarEstudiante(id).getNombre().equals(b.buscarEstudiante(id).getNombre())
                    && a.buscarEstudiante(id).getPractica().size() == b.buscarEstudiante(id).getPractica().size();
        }
        verificar("con la misma semilla salen los mismos estudiantes", iguales);
    }

    static void verificar(String descripcion, boolean ok) {
        total++;
        if (ok) {
            pasaron++;
        }
        System.out.println((ok ? "PASÓ  " : "FALLÓ ") + descripcion);
    }
}
