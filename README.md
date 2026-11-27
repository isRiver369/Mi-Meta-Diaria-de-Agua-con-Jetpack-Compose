# Mi-Meta-Diaria-de-Agua-con-Jetpack-Compose

**Nombre completo:** Israel Vicente Rivera Mosquera
**Fecha:** 27/11/2026

## Preguntas

**1. ¿Dónde se guarda físicamente el archivo de SharedPreferences y qué formato tiene?**
En el almacenamiento interno privado de la app: `/data/data/<package>/shared_prefs/agua.xml`. Es un archivo en formato XML con pares clave-valor.

**2. ¿Qué diferencia hay entre `apply()` y `commit()`? ¿Cuál usaste y por qué?**
`commit()` escribe en disco de forma síncrona (bloquea el hilo) y devuelve un `Boolean` indicando si tuvo éxito. `apply()` actualiza primero la memoria y escribe en disco de forma asíncrona, sin bloquear y sin devolver resultado. Usé `apply()` porque guardo en cada cambio y no quiero bloquear la interfaz; no necesito saber el resultado de la escritura.

**3. ¿Qué pasa con los datos al desinstalar la app? ¿Y al limpiar el almacenamiento desde Ajustes?**
Al desinstalar la app, se elimina su carpeta de datos, así que el archivo de SharedPreferences se borra por completo. Al limpiar el almacenamiento (borrar datos) desde Ajustes del teléfono, también se borra el archivo `agua.xml`, pero la app sigue instalada y vuelve a iniciar como la primera vez (pidiendo la configuración).
