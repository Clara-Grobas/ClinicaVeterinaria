# Pruebas de funcionamiento del menú

## Pruebas realizadas

| Opción | Prueba | Resultado |
|---|---|---|
| Arranque | Inicialización con datos de ejemplo | Correcto |
| 1 | Listado de veterinarios | Correcto |
| 2 | Listado de mascotas | Correcto |
| 3 | Alta de una mascota | Correcto |
| 4 | Consulta de agenda y tiempo libre | Correcto |
| 5 | Programación de una consulta | Correcto |
| 6 | Cancelación de una cita | Correcto |
| 7 | Atención de una cita, notas e importe | Correcto |
| 8 | Marcar una cita como no presentada | Correcto |
| 9 | Búsqueda del primer hueco disponible | Correcto |
| 10 | Consulta del historial clínico | Correcto |
| 11 | Generación del informe de actividad | Correcto |
| 0 | Guardado y salida del programa | Correcto |
| Arranque | Recuperación de los datos guardados | Correcto |

## Gestión de errores

Se han comprobado entradas incorrectas, fechas y horas no válidas, duraciones negativas, mascotas y veterinarios inexistentes, citas solapadas e intentos de atender citas antes de su comienzo.

El programa muestra los mensajes de error correspondientes y permite continuar utilizando el menú.

## Pruebas de atención y ausencia

Se utilizaron dos citas temporales con fechas anteriores para comprobar las opciones 7 y 8. Se verificaron los resultados ATENDIDA y NO_PRESENTADO, el importe de 35 euros y la conservación de las notas en el historial.

Tras finalizar las pruebas, se eliminó el código temporal y se recuperaron los datos originales.

## Limitaciones

No se ha simulado un fallo de escritura durante el guardado.

## Conclusión

Las doce opciones del menú han superado las pruebas funcionales realizadas.