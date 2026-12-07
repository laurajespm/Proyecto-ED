# Manual de la interfaz gráfica: Deportes UNAL

Este manual explica la aplicación de escritorio pestaña por pestaña. Los ejemplos usan los 16 estudiantes de `datos/estudiantes.txt`. El menú de consola tiene su propio manual en [manual_de_uso.md](manual_de_uso.md).

## Abrir la aplicación

Desde la carpeta del proyecto:

```bash
javac -encoding UTF-8 -d out $(find src test -name "*.java")
java -cp out app.Aplicacion
```

La ventana se abre con los datos de ejemplo ya cargados. También se le puede pasar otro archivo: `java -cp out app.Aplicacion datos/otro.txt`. Solo hace falta el JDK (Java 17 o superior); la interfaz está hecha con Swing, que viene incluido.

## La parte de arriba

- **Totales:** estudiantes, deportes, comunidades y relaciones (aristas del grafo) que hay en ese momento.
- **Datos de ejemplo:** vuelve a cargar los 16 estudiantes de `datos/estudiantes.txt`.
- **Cargar archivo…:** abre un archivo de texto con una línea por estudiante (`id;nombre;deportes que practica;deportes que le interesan`). Las líneas con error no detienen la carga: la barra de abajo dice cuántas se ignoraron y en qué línea está cada error.
- **Generar datos al azar…:** pide la cantidad de estudiantes (hasta 200 000), de deportes y una semilla. Con la misma semilla siempre salen los mismos estudiantes. Mientras genera, la ventana sigue respondiendo.
- **Empezar de cero:** deja el sistema vacío.
- **Barra de abajo:** después de cada operación muestra el resultado y cuánto tardó.

## Estudiantes (RF1, RF2 y RF3)

- **Registrar:** ID, nombre, deportes que practica y deportes que le interesan, separados por coma. "Fútbol" y "futbol" son el mismo deporte. Si el ID ya existe, aparece un aviso y no se registra a nadie.
- **Consultar o eliminar por ID:** escribir el ID y presionar Consultar muestra la ficha del estudiante: sus deportes, su comunidad y a quién puede acudir. Eliminar pide confirmación.
- **Tabla:** todos los estudiantes ordenados por ID. Al hacer clic en una fila se ve su ficha.

## Comunidades (RF4)

![Pestaña de comunidades](capturas/comunidades.png)

- A la izquierda, la lista de comunidades con su tamaño. Abajo dice cuántos estudiantes no comparten deportes con nadie.
- Al elegir una comunidad se dibuja su grafo: los deportes en naranja, los estudiantes en azul y una línea por cada deporte que practica cada uno. Con comunidades grandes se dibujan los 48 estudiantes de menor ID.
- **¿Están en la misma comunidad?:** con dos ID responde sí o no al instante, porque lo resuelven los conjuntos disjuntos sin recorrer el grafo. Con los datos de ejemplo, 1001 y 1006 están en la misma comunidad; 1001 y 1008 no.

## Conexiones (RF5 y RF6)

![Pestaña de conexiones](capturas/conexiones.png)

Se escribe el ID de un estudiante y se presiona Buscar conexión:

| ID | Qué muestra |
|---|---|
| 1001 | Ana Torres llega a Marta Díaz, que practica natación, con un intermediario: Luis Peña |
| 1012 | Conexión directa: Daniel Suárez con Laura Ortiz, que practica ajedrez |
| 1004 | No existe conexión: nadie de la comunidad de Carlos Rojas practica taekwondo |

El dibujo muestra el camino: el estudiante de origen, los intermediarios, el contacto y, sobre cada línea, el deporte que comparte esa pareja. Si hay varios caminos, se muestra el de menos intermediarios.

## Deportes (RF7)

- **Ranking:** los deportes de más a menos practicantes; los empates van en orden alfabético. La columna Interesados dice cuántos estudiantes tienen ese deporte como interés.
- Al elegir un deporte, abajo aparece quién lo practica.
- **Más pedidos:** los deportes que más estudiantes quieren aprender. El número se cambia con las flechas.

## Estructuras

Cuatro pestañas internas que muestran las estructuras con los datos cargados:

![Montículo de demanda](capturas/estructuras-monticulo.png)

- **Árbol AVL del ranking:** cada nodo es un deporte con su cantidad de practicantes y su altura. Leído de izquierda a derecha es el ranking.
- **Tabla hash de estudiantes:** factor de carga, cuántas cubetas tienen 0, 1, 2… estudiantes y un mapa de las primeras cubetas.
- **Montículo de demanda:** el montículo como árbol y como el arreglo que lo guarda.
- **Grafo y conjuntos disjuntos:** vértices, aristas, conjuntos y comunidades, con las comunidades más grandes.

## Rendimiento

El botón **Medir con los datos cargados** copia los estudiantes a la versión de la Entrega 2 y mide cada operación en las dos versiones. La tabla muestra el tiempo promedio de cada una y cuántas veces es más rápida una que otra, y la gráfica las compara en escala logarítmica. Con más estudiantes la diferencia se nota más: conviene generar al menos 20 000 antes de medir. Los datos quedan igual que antes de medir.
