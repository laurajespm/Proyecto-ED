# Complejidad de cada operación

Resumen del costo de las operaciones de cada estructura y de cada requisito, para tenerlo a mano en la sustentación. Notación: *n* estudiantes (o elementos de la estructura), *d* deportes, *m* parejas (estudiante, deporte que practica), *p* e *i* los deportes que practica y que le interesan a un estudiante, *k* los deportes más pedidos que se piden y α(n) la inversa de la función de Ackermann, que es menor que 5 para cualquier n práctico.

## Estructuras

| Estructura | Operación | Costo | Por qué |
|---|---|---|---|
| `ArbolAVL` | buscar, insertar, eliminar | O(log n) | la altura nunca pasa de 1,44 log₂(n + 2) gracias a las rotaciones |
| | valores en orden | O(n) | recorrido inorden |
| | recorrer para dibujar | O(n) | un recorrido que entrega nivel y posición inorden de cada nodo |
| `TablaHash` | buscar, insertar, eliminar | O(1) en promedio | la carga se mantiene por debajo de 0,75 duplicando el arreglo; las cubetas tienen una o dos entradas |
| | duplicar el arreglo | O(n) | ocurre pocas veces, así que insertar es O(1) amortizado |
| `Grafo` | agregar vértice o arista | O(1) amortizado | listas de adyacencia y arreglos que crecen al doble |
| | eliminar un vértice | O(grado) | cada arista guarda el nodo de su gemela y se borra sin buscarla |
| | camino más corto | O(V + E) | recorrido por anchura; se detiene en el primer vértice que cumple la condición |
| `ConjuntosDisjuntos` | unir, buscar | O(α(n)) amortizado | unión por rango y compresión de caminos |
| `Monticulo` | construir con n elementos | O(n) | se baja cada padre desde la mitad del arreglo |
| | insertar, extraer el máximo | O(log n) | sube o baja por una rama del árbol |
| | ver el máximo | O(1) | está en la posición 0 |
| `DLL` | insertar al inicio o al final | O(1) | referencias a cabeza y cola |
| | borrar con el nodo | O(1) | enlaces al anterior y al siguiente |
| | buscar un valor | O(n) | recorre la lista |
| `Queue` | encolar, desencolar | O(1) amortizado | arreglo circular que se duplica al llenarse |

## Requisitos en la versión final (`SistemaDeportesFinal`)

| Requisito | Costo | Estructuras |
|---|---|---|
| RF1 registrar | O(p log d) en promedio | tabla hash, grafo, conjuntos disjuntos, lista de practicantes y AVL del ranking |
| RF2 consultar por ID | O(1) en promedio | tabla hash |
| RF3 eliminar | O(p log d + i) en promedio | tabla hash, listas, grafo y AVL del ranking; los conjuntos se marcan para reconstruirse |
| RF4 comunidades | O(n log n + m) | conjuntos disjuntos y un AVL por comunidad |
| ¿misma comunidad? | O(α(n)) | conjuntos disjuntos |
| RF5 conexión que existe | O(i + n + m) en el peor caso | conjuntos disjuntos y recorrido por anchura en el grafo |
| RF6 conexión que no existe | O(i α(n)) | conjuntos disjuntos, sin recorrer el grafo |
| RF7 ranking | O(d) | AVL del ranking |
| deportes más pedidos | O(d + k log d) | montículo |
| listar por ID | O(n log n) | montículo (heapsort), porque la tabla hash no guarda orden |

Después de eliminar estudiantes, la primera consulta que usa los conjuntos disjuntos los reconstruye desde el grafo en O((n + m) α(n)); las siguientes vuelven a costar O(α(n)).

## Lo mismo en la Entrega 2 (`SistemaDeportes`)

| Requisito | Costo | Estructuras |
|---|---|---|
| RF1 registrar | O(log n + (p + i) log d) | AVL de estudiantes, AVL de deportes, listas y AVL del ranking |
| RF2 consultar por ID | O(log n) | AVL de estudiantes |
| RF3 eliminar | O(log n + p log d) | AVL de estudiantes, listas y AVL del ranking |
| RF4 comunidades | O(n log n + m) | recorrido por anchura con la cola y un AVL por comunidad |
| ¿misma comunidad? | O(n + m) | recorrido por anchura |
| RF5 y RF6 conexión | O(i + n + m) | recorrido por anchura; cuando no existe hay que revisar toda la comunidad |
| RF7 ranking | O(d) | AVL del ranking |
| listar por ID | O(n) | recorrido inorden del AVL de estudiantes |

Las mediciones que confirman estos costos están en `resultados/tiempos_final.csv` y sus gráficas.