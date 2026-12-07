# Modelo de clases

Diagrama de las clases del paquete `deportes` y de las estructuras que usa cada una. GitHub lo dibuja a partir del bloque `mermaid`.

```mermaid
classDiagram
    direction LR

    class Sistema {
        <<interface>>
        registrarEstudiante(id, nombre, practica, intereses)
        buscarEstudiante(id)
        eliminarEstudiante(id)
        comunidades()
        mismaComunidad(idA, idB)
        buscarConexion(id)
        deportesPorPracticantes()
        estudiantesPorId()
    }
    class SistemaDeportesFinal {
        TablaHash estudiantes
        TablaHash deportes
        Grafo grafo
        ConjuntosDisjuntos grupos
        ArbolAVL ranking
        deportesMasPedidos(k)
    }
    class SistemaDeportes {
        ArbolAVL estudiantes
        ArbolAVL deportes
        ArbolAVL ranking
    }
    class Estudiante {
        int id
        String nombre
        DLL practica
        DLL intereses
        Queue solicitudesPendientes
    }
    class Deporte {
        int id
        String nombreCurso
        int cuposMaximos
        DLL listaInscritos
        Queue colaSolicitudes
        Queue colaEsperaInscripcion
        getCuposDisponibles()
    }
    class Recreativo {
        double porcentajeAsistenciaMinima
        boolean permiteCancelacionVoluntaria
    }
    class CursoIntersemestral {
        int periodo
        int duracionSemanas
    }
    class DeporteRepresentativo {
        String requisitosNivel
        boolean estadoConvocatoria
        Estudiante capitanPrincipal
        DLL titulares
    }
    class Comunidad {
        int id
        ArbolAVL estudiantes
    }
    class Solicitud {
        Estudiante estudiante
        Deporte deporte
        String descripcion
    }
    class ClaveRanking {
        int cantidad
        String nombreNormalizado
    }

    Sistema <|.. SistemaDeportesFinal
    Sistema <|.. SistemaDeportes
    Deporte <|-- Recreativo
    Deporte <|-- CursoIntersemestral
    Deporte <|-- DeporteRepresentativo
    SistemaDeportesFinal "1" o-- "*" Estudiante
    SistemaDeportesFinal "1" o-- "*" Deporte
    SistemaDeportesFinal ..> Comunidad : crea
    SistemaDeportesFinal ..> ClaveRanking : ordena el ranking
    Estudiante "*" -- "*" Deporte : practica
    Estudiante "*" ..> "*" Deporte : le interesa
    Comunidad "1" o-- "*" Estudiante
    Solicitud --> Estudiante
    Solicitud --> Deporte
```

## Cómo se relacionan

- **Estudiante y Deporte.** La relación "practica" va en las dos direcciones: el estudiante guarda en su lista `practica` el deporte junto con el nodo que ocupa en la lista de inscritos del deporte, y el deporte guarda al estudiante en `listaInscritos`. Por eso eliminar a un estudiante de un deporte cuesta O(1). Los deportes de interés solo los guarda el estudiante.
- **Tipos de deporte.** `Recreativo`, `CursoIntersemestral` y `DeporteRepresentativo` heredan de `Deporte` y agregan los datos propios de cada tipo. Los deportes que llegan desde el registro se crean como recreativos y sin límite de cupos, porque el registro no trae tipo, horario ni entrenador.
- **Comunidad.** Es el resultado de RF4: un ID y un árbol AVL con sus miembros ordenados por ID. La crean los sistemas cada vez que se piden las comunidades.
- **Solicitud.** Une a un estudiante con un deporte y una descripción; las colas de solicitudes del estudiante y del deporte atienden en orden de llegada.
- **Las dos versiones del sistema** implementan la interfaz `Sistema`, así que la interfaz gráfica, las pruebas y el analizador pueden usar cualquiera de las dos.
