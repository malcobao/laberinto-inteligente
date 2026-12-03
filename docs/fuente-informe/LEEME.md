# Fuente del informe

`docs/informe.pdf` se genera a partir de los archivos de esta carpeta.

| Archivo | Qué es |
|---|---|
| `informe.html` | Texto, tablas y estilos del informe (A4, encabezados y números de página). Las imágenes se toman de `../capturas/` y `../diagramas/`. |
| `ejemplo-7x7.svg` | Figura 10: orden de visita y camino de DFS y BFS en el laberinto de ejemplo de las pruebas. |
| `indice.js` | Lee las páginas de cada sección en el PDF y escribe esos números en el índice del HTML. |
| `generar-pdf.ps1` | Imprime el HTML con Microsoft Edge, actualiza el índice y deja el resultado en `docs/informe.pdf`. |

## Cómo cambiar algo del informe

1. Edita `informe.html` con VS Code. Por ejemplo, la fecha de la portada está en la tabla `datos`, y la universidad en `<p class="universidad">`.
2. Para revisarlo, abre el archivo en el navegador. Con `Ctrl` + `P` ves la vista previa de impresión.
3. Desde la carpeta del proyecto, genera el PDF:

   ```powershell
   powershell -ExecutionPolicy Bypass -File docs\fuente-informe\generar-pdf.ps1
   ```

**Requisitos:** Windows con Microsoft Edge y Node.js (para el índice).
