package pruebas;

import java.util.Random;

import estructuras.ArbolAVL;

// Pruebas del recorrido que usa la interfaz para dibujar el árbol AVL (recorrerParaDibujar): las posiciones
// inorden van en orden de clave, cada arista une a un padre con un hijo un nivel más abajo y las alturas
// cumplen la regla del AVL. Uso: java -cp out pruebas.PruebasDibujoAVL
public class PruebasDibujoAVL {

    private static int pasaron = 0;
    private static int total = 0;

    public static void main(String[] args) {
        System.out.println("== Recorrido del AVL para dibujarlo ==");
        arbolVacio();
        claves(new int[] {50, 30, 70, 20, 40, 60, 80}, "árbol de 7 claves");
        enOrden(1023);
        alAzar(3000);

        System.out.println();
        System.out.println(pasaron + " de " + total + " pruebas pasaron");
        if (pasaron != total) {
            System.exit(1);
        }
    }

    // lo que entrega el recorrido, guardado por posición inorden
    static class Forma implements ArbolAVL.VisitaDibujo<Integer> {
        final int[] clave;
        final int[] altura;
        final int[] nivel;
        final boolean[] visto;
        int nodos;
        int aristas;
        boolean aristasBien = true;

        Forma(int n) {
            clave = new int[n];
            altura = new int[n];
            nivel = new int[n];
            visto = new boolean[n];
        }

        @Override
        public void nodo(Integer k, int h, int niv, int orden) {
            clave[orden] = k;
            altura[orden] = h;
            nivel[orden] = niv;
            visto[orden] = true;
            nodos++;
        }

        @Override
        public void arista(int padre, int hijo) {
            aristas++;
            // el recorrido es postorden: cuando llega la arista, los dos extremos ya se visitaron
            aristasBien &= visto[padre] && visto[hijo] && nivel[hijo] == nivel[padre] + 1
                    && altura[hijo] < altura[padre];
        }
    }

    static void arbolVacio() {
        Forma f = new Forma(0);
        new ArbolAVL<Integer, Integer>().recorrerParaDibujar(f);
        verificar("un árbol vacío no entrega nodos ni aristas", f.nodos == 0 && f.aristas == 0);
    }

    static Forma recorrer(int[] claves) {
        ArbolAVL<Integer, Integer> arbol = new ArbolAVL<>();
        for (int k : claves) {
            arbol.insertar(k, k);
        }
        Forma f = new Forma(claves.length);
        arbol.recorrerParaDibujar(f);
        return f;
    }

    static void claves(int[] claves, String nombre) {
        Forma f = recorrer(claves);
        boolean raizUnica = true;
        int raices = 0;
        for (int i = 0; i < f.nodos; i++) {
            if (f.nivel[i] == 0) {
                raices++;
                raizUnica &= f.clave[i] == 50;
            }
        }
        verificar(nombre + ": una sola raíz en el nivel 0, la clave 50", raices == 1 && raizUnica);
        verificar(nombre + ": la raíz tiene altura 3 y las hojas altura 1",
                f.altura[3] == 3 && f.altura[0] == 1 && f.altura[6] == 1);
        revisar(f, nombre);
    }

    static void enOrden(int n) {
        int[] claves = new int[n];
        for (int i = 0; i < n; i++) {
            claves[i] = i;
        }
        Forma f = recorrer(claves);
        int nivelMaximo = 0;
        for (int i = 0; i < n; i++) {
            nivelMaximo = Math.max(nivelMaximo, f.nivel[i]);
        }
        verificar(n + " claves insertadas en orden quedan en 10 niveles (0 a 9), el mínimo posible",
                nivelMaximo == 9);
        revisar(f, n + " claves en orden");
    }

    static void alAzar(int n) {
        Random azar = new Random(2026);
        int[] claves = new int[n];
        for (int i = 0; i < n; i++) {
            claves[i] = i * 5;
        }
        for (int i = n - 1; i > 0; i--) {
            int j = azar.nextInt(i + 1);
            int t = claves[i];
            claves[i] = claves[j];
            claves[j] = t;
        }
        revisar(recorrer(claves), n + " claves al azar");
    }

    // las comprobaciones que valen para cualquier árbol
    static void revisar(Forma f, String nombre) {
        int n = f.clave.length;
        boolean ordenado = true;
        for (int i = 1; i < n; i++) {
            ordenado &= f.clave[i - 1] < f.clave[i];
        }
        verificar(nombre + ": la posición inorden sigue el orden de las claves", ordenado && f.nodos == n);
        verificar(nombre + ": hay n − 1 aristas y cada una baja un nivel", f.aristas == n - 1 && f.aristasBien);
        boolean balanceado = true;
        int alturaRaiz = 0;
        for (int i = 0; i < n; i++) {
            if (f.nivel[i] == 0) {
                alturaRaiz = f.altura[i];
            }
        }
        balanceado &= alturaRaiz <= 1.44 * Math.log(n + 2) / Math.log(2);
        verificar(nombre + ": la altura de la raíz respeta la cota del AVL, 1,44 log₂(n + 2)", balanceado);
    }

    static void verificar(String descripcion, boolean ok) {
        total++;
        if (ok) {
            pasaron++;
        }
        System.out.println((ok ? "PASÓ  " : "FALLÓ ") + descripcion);
    }
}