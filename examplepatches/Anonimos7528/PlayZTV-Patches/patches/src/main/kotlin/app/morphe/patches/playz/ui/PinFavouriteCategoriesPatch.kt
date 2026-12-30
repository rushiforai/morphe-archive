package app.morphe.patches.playz.ui

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch

private val playzTvCompatibility = Compatibility(
    name = "PlayZ TV",
    packageName = "com.playz.tv",
    targets = listOf(AppTarget(version = "2.6")),
)

/**
 * Pin favourite categories to the top.
 *
 * Objetivo: las categorías marcadas como favorita aparecen al principio de la lista.
 * Orden: [favoritas en orden original] + [no favoritas en orden original].
 *
 * Datos confirmados del APK descomplilado (~/work/playz/playz-decompiled/smali/):
 *
 *   smali/oc/g.smali  →  Loc/g -> g(Ljava/util/List;)V
 *   El adaptador recibe la lista, la copia a ArrayList, guarda en this.g y llama d().
 *   Este es el punto de ordenación.
 *
 *   smali/yc/c.smali  →  Lyc/c (modelo de categoría)
 *   Campos: a=String (texto visible/nombre), b=String, c=String, d=String, e=String,
 *            k=Int (posición original)
 *
 *   smali/bd/b.smali  →  Lbd/b -> a(Object)Object con index=3 lee
 *   "SELECT * FROM fav_data WHERE id = 1 LIMIT 1" y retorna Lbd/a
 *   La columna categories se lee en v11 y se asigna a Lbd/a.d
 *
 *   smali/bd/a.smali  →  Lbd/a (fila de fav_data)
 *   Campos: a:I (id), b:String (events), c:String (eventCats), d:String (categories),
 *            e:String (sports), f:String (highlights)
 *
 *   smali/bb/o.smali  →  Línea 892: Lyc/c->a se pasa a Lbd/c con índice 3
 *   (UPDATE fav_data SET categories = ? WHERE id = 1)
 *   Esto confirma que Lyc/c->a es el identificador guardado en categories.
 *
 * Estrategia del parche:
 *   Interceptamos Loc/g -> g(List) y, antes de guardar la lista en this.g,
 *   llamamos a CategoryFavouriteSorter.sort(context, list) que:
 *     1. Lee fav_data vía reflexión (bd/b index 3)
 *     2. Obtiene Lbd/a.d (string de categories)
 *     3. Construye un Set de nombres favoritos parseando el string
 *     4. Separa la lista en favoritos y no favoritos usando Lyc/c.a
 *     5. Retorna favoritos + no favoritos (orden relativo preservado)
 *
 * Dato exacto usado para comparar: Lyc/c->a (campo 'a' de Lyc/c, String)
 * se compara contra los nombres contenidos en fav_data.categories (Lbd/a.d).
 *
 * default = false: no se activa a menos que el usuario lo elija.
 */
@Suppress("unused")
val pinFavouriteCategoriesPatch = patch(
    name = "Pin favourite categories to the top",
    description = "Favourite categories appear first while preserving the original order within each group.",
    default = false,
) {
    compatibleWith(playzTvCompatibility)

    execute {
        val adapterListFingerprint = Fingerprint(
            definingClass = "Loc/g;",
            name = "g",
            returnType = "V",
            parameters = listOf("Ljava/util/List;"),
        )

        val method = adapterListFingerprint.method
        val instructions = method.implementation?.instructions ?: return@execute

        // Buscar la instrucción iput-object que guarda la lista en Loc/g->g
        // y insertar el código de ordenación justo antes.
        var insertIdx = -1
        for (i in instructions.indices) {
            val text = instructions[i].toString()
            if (text.contains("iput-object") && text.contains("Loc/g;->g:Ljava/util/ArrayList;")) {
                insertIdx = i
                break
            }
        }

        if (insertIdx >= 0) {
            method.addInstructions(
                insertIdx,
                """
                    iget-object v0, p0, Loc/g;->d:Lcom/playz/tv/app/ProApplication;
                    invoke-static {v0, p1}, Lapp/morphe/patches/playz/ui/CategoryFavouriteSorter;->sort(Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;
                    move-result-object v0
                    check-cast v0, Ljava/util/ArrayList;
                """.trimIndent(),
            )
        }
    }
}

/**
 * Clase helper que ordena las categorías para que las favoritas aparezcan primero.
 * Usa reflexión para acceder a las clases ofuscadas de PlayZ TV.
 */
@Suppress("unused")
object CategoryFavouriteSorter {

    @JvmStatic
    fun sort(context: Any?, list: java.util.List<*>): java.util.List<Any> {
        if (list.isEmpty()) return list.toMutableList() as java.util.List<Any>

        val favouriteNames: java.util.HashSet<String> = java.util.HashSet()

        // Leer favoritos desde fav_data vía bd/b (index 3 = SELECT * FROM fav_data WHERE id = 1 LIMIT 1)
        try {
            val bdBClass: Class<*> = Class.forName("bd.b")
            val constructor = bdBClass.getDeclaredConstructor(Int::class.java)
            constructor.isAccessible = true
            val bdBInstance = constructor.newInstance(3) // index 3 = lee fav_data.categories

            val methodA: java.lang.reflect.Method = bdBClass.getDeclaredMethod("a", java.lang.Object::class.java)
            methodA.isAccessible = true

            val result: Any? = methodA.invoke(bdBInstance, context)

            // El resultado es un objeto Lbd/a (no un ArrayList)
            // Lbd/a.d contiene el string de categories
            if (result != null) {
                val resultClass: Class<*> = result.javaClass
                val fieldD: java.lang.reflect.Field = resultClass.getDeclaredField("d")
                fieldD.isAccessible = true
                val categoriesStr: Any? = fieldD.get(result)

                if (categoriesStr is String && categoriesStr.isNotEmpty()) {
                    // Parsear el string de categories para extraer los nombres favoritos
                    // Formato: cadena de nombres (puede ser uno solo o separados por comas)
                    val names = categoriesStr.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    favouriteNames.addAll(names)
                }
            }
        } catch (e: Exception) {
            // Si falla la lectura de la DB, retornar lista sin cambios
            return list.toMutableList() as java.util.List<Any>
        }

        if (favouriteNames.isEmpty()) return list.toMutableList() as java.util.List<Any>

        // Separar en favoritos y no favoritos, preservando orden relativo
        val favourites: java.util.List<Any> = java.util.ArrayList<Any>() as java.util.List<Any>
        val nonFavourites: java.util.List<Any> = java.util.ArrayList<Any>() as java.util.List<Any>

        try {
            val lycCClass: Class<*> = Class.forName("yc.c")
            val fieldA: java.lang.reflect.Field = lycCClass.getDeclaredField("a")
            fieldA.isAccessible = true

            for (item in list) {
                try {
                    val name: Any? = fieldA.get(item)
                    if (name is String && favouriteNames.contains(name)) {
                        favourites.add(item)
                    } else {
                        nonFavourites.add(item)
                    }
                } catch (e: Exception) {
                    nonFavourites.add(item)
                }
            }
        } catch (e: Exception) {
            // Si no se puede leer Lyc/c.a, retornar lista original
            return list.toMutableList() as java.util.List<Any>
        }

        favourites.addAll(nonFavourites)
        return favourites
    }
}
