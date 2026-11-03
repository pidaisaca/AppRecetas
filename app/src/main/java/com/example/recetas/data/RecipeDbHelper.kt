package com.example.recetas.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class RecipeDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "recetas.db"
        const val DATABASE_VERSION = 1

        // Tabla Roles
        const val TABLE_ROLES = "Roles"
        const val COLUMN_ROLE_ID = "id"
        const val COLUMN_ROLE_NAME = "nombre"

        // Tabla Usuarios
        const val TABLE_USUARIOS = "Usuarios"
        const val COLUMN_USER_ID = "id"
        const val COLUMN_USER_NAME = "nombre"
        const val COLUMN_USER_EMAIL = "email"
        const val COLUMN_USER_PASSWORD = "password"
        const val COLUMN_USER_ROLE_ID = "rol_id"
        const val COLUMN_USER_LOGIN_ATTEMPTS = "login_attemps"
        const val COLUMN_USER_UNBLOCK_TIME = "unblock_time"

        // Tabla Ingredientes
        const val TABLE_INGREDIENTES = "Ingredientes"
        const val COLUMN_ING_ID = "id"
        const val COLUMN_ING_NOMBRE = "nombre"
        const val COLUMN_ING_IMG = "img"

        // Tabla Recetas
        const val TABLE_RECETAS = "Recetas"
        const val COLUMN_REC_ID = "id"
        const val COLUMN_REC_NOMBRE = "nombre"
        const val COLUMN_REC_TIEMPO = "tiempo"
        const val COLUMN_REC_DIFICULTAD = "dificultad"
        const val COLUMN_REC_IMG = "imagen_url"
        const val COLUMN_REC_VIDEO = "video_url"
        const val COLUMN_REC_ES_INVITADO = "es_para_invitado"
        const val COLUMN_REC_CREADOR_ID = "id_usuario_creador"

        // Tabla PasosReceta
        const val TABLE_PASOS = "PasosReceta"
        const val COLUMN_PASO_ID = "id"
        const val COLUMN_PASO_RECETA_ID = "id_receta"
        const val COLUMN_PASO_NUMERO = "numero_paso"
        const val COLUMN_PASO_NOMBRE = "nombre"
        const val COLUMN_PASO_DESCRIPCION = "descripcion"
        const val COLUMN_PASO_GIF = "gif_url"

        // Tabla CategoriaReceta
        const val TABLE_CATEGORIAS = "CategoriaReceta"
        const val COLUMN_CAT_ID = "id"
        const val COLUMN_CAT_NOMBRE = "nombre"

        // Tabla LogsUsuario
        const val TABLE_LOGS = "LogsUsuario"
        const val COLUMN_LOG_ID = "id"
        const val COLUMN_LOG_USER_ID = "id_user"
        const val COLUMN_LOG_LOGIN_TIME = "login_time"
        const val COLUMN_LOG_LOGOUT_TIME = "logout_time"

        // Tabla ListaCompra
        const val TABLE_LISTA_COMPRA = "ListaCompra"
        const val COLUMN_LC_ID = "id"
        const val COLUMN_LC_USER_ID = "id_user"
        const val COLUMN_LC_PRECIO_TOTAL = "precio_total"

        // Tabla FavoritosUsuarioReceta
        const val TABLE_FAVORITOS = "FavoritosUsuarioReceta"
        const val COLUMN_FAV_ID = "id"
        const val COLUMN_FAV_USER_ID = "id_user"
        const val COLUMN_FAV_RECETA_ID = "id_receta"
        const val COLUMN_FAV_FECHA = "fecha_guardado"

        // Tablas Pivote
        const val TABLE_PIVOT_LISTA_ING = "ListaCompraIngredientes"
        const val TABLE_PIVOT_CAT_RECETA = "CategoriaRecetaReceta"
        const val TABLE_PIVOT_RECETA_ING = "RecetaIngredientes"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createRoles = """
            CREATE TABLE $TABLE_ROLES (
                $COLUMN_ROLE_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_ROLE_NAME TEXT NOT NULL
            );
        """.trimIndent()

        val createUsuarios = """
            CREATE TABLE $TABLE_USUARIOS (
                $COLUMN_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_USER_NAME TEXT NOT NULL,
                $COLUMN_USER_EMAIL TEXT UNIQUE NOT NULL,
                $COLUMN_USER_PASSWORD TEXT NOT NULL,
                $COLUMN_USER_ROLE_ID INTEGER NOT NULL,
                $COLUMN_USER_LOGIN_ATTEMPTS INTEGER DEFAULT 0,
                $COLUMN_USER_UNBLOCK_TIME INTEGER DEFAULT 0,
                FOREIGN KEY($COLUMN_USER_ROLE_ID) REFERENCES $TABLE_ROLES($COLUMN_ROLE_ID)
            );
        """.trimIndent()

        val createIngredientes = """
            CREATE TABLE $TABLE_INGREDIENTES (
                $COLUMN_ING_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_ING_NOMBRE TEXT NOT NULL,
                $COLUMN_ING_IMG TEXT
            );
        """.trimIndent()

        val createRecetas = """
            CREATE TABLE $TABLE_RECETAS (
                $COLUMN_REC_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_REC_NOMBRE TEXT NOT NULL,
                $COLUMN_REC_TIEMPO INTEGER NOT NULL,
                $COLUMN_REC_DIFICULTAD TEXT NOT NULL,
                $COLUMN_REC_IMG TEXT,
                $COLUMN_REC_VIDEO TEXT,
                $COLUMN_REC_ES_INVITADO INTEGER DEFAULT 1,
                $COLUMN_REC_CREADOR_ID INTEGER,
                FOREIGN KEY($COLUMN_REC_CREADOR_ID) REFERENCES $TABLE_USUARIOS($COLUMN_USER_ID)
            );
        """.trimIndent()

        val createPasos = """
            CREATE TABLE $TABLE_PASOS (
                $COLUMN_PASO_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_PASO_RECETA_ID INTEGER NOT NULL,
                $COLUMN_PASO_NUMERO INTEGER NOT NULL,
                $COLUMN_PASO_NOMBRE TEXT NOT NULL,
                $COLUMN_PASO_DESCRIPCION TEXT NOT NULL,
                $COLUMN_PASO_GIF TEXT,
                FOREIGN KEY($COLUMN_PASO_RECETA_ID) REFERENCES $TABLE_RECETAS($COLUMN_REC_ID) ON DELETE CASCADE
            );
        """.trimIndent()

        val createCategorias = """
            CREATE TABLE $TABLE_CATEGORIAS (
                $COLUMN_CAT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_CAT_NOMBRE TEXT NOT NULL
            );
        """.trimIndent()

        val createLogs = """
            CREATE TABLE $TABLE_LOGS (
                $COLUMN_LOG_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_LOG_USER_ID INTEGER NOT NULL,
                $COLUMN_LOG_LOGIN_TIME INTEGER NOT NULL,
                $COLUMN_LOG_LOGOUT_TIME INTEGER,
                FOREIGN KEY($COLUMN_LOG_USER_ID) REFERENCES $TABLE_USUARIOS($COLUMN_USER_ID)
            );
        """.trimIndent()

        val createListaCompra = """
            CREATE TABLE $TABLE_LISTA_COMPRA (
                $COLUMN_LC_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_LC_USER_ID INTEGER NOT NULL,
                $COLUMN_LC_PRECIO_TOTAL REAL DEFAULT 0.0,
                FOREIGN KEY($COLUMN_LC_USER_ID) REFERENCES $TABLE_USUARIOS($COLUMN_USER_ID)
            );
        """.trimIndent()

        val createFavoritos = """
            CREATE TABLE $TABLE_FAVORITOS (
                $COLUMN_FAV_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_FAV_USER_ID INTEGER NOT NULL,
                $COLUMN_FAV_RECETA_ID INTEGER NOT NULL,
                $COLUMN_FAV_FECHA INTEGER NOT NULL,
                FOREIGN KEY($COLUMN_FAV_USER_ID) REFERENCES $TABLE_USUARIOS($COLUMN_USER_ID),
                FOREIGN KEY($COLUMN_FAV_RECETA_ID) REFERENCES $TABLE_RECETAS($COLUMN_REC_ID)
            );
        """.trimIndent()

        val createPivotListaIng = """
            CREATE TABLE $TABLE_PIVOT_LISTA_ING (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                id_lista INTEGER NOT NULL,
                id_ingrediente INTEGER NOT NULL,
                cantidad REAL NOT NULL,
                precio_x_unidad REAL DEFAULT 0.0,
                FOREIGN KEY(id_lista) REFERENCES $TABLE_LISTA_COMPRA($COLUMN_LC_ID),
                FOREIGN KEY(id_ingrediente) REFERENCES $TABLE_INGREDIENTES($COLUMN_ING_ID)
            );
        """.trimIndent()

        val createPivotCatReceta = """
            CREATE TABLE $TABLE_PIVOT_CAT_RECETA (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                id_categoria INTEGER NOT NULL,
                id_receta INTEGER NOT NULL,
                FOREIGN KEY(id_categoria) REFERENCES $TABLE_CATEGORIAS($COLUMN_CAT_ID),
                FOREIGN KEY(id_receta) REFERENCES $TABLE_RECETAS($COLUMN_REC_ID)
            );
        """.trimIndent()

        val createPivotRecetaIng = """
            CREATE TABLE $TABLE_PIVOT_RECETA_ING (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                id_receta INTEGER NOT NULL,
                id_ingrediente INTEGER NOT NULL,
                cantidad TEXT NOT NULL,
                FOREIGN KEY(id_receta) REFERENCES $TABLE_RECETAS($COLUMN_REC_ID),
                FOREIGN KEY(id_ingrediente) REFERENCES $TABLE_INGREDIENTES($COLUMN_ING_ID)
            );
        """.trimIndent()

        db.execSQL(createRoles)
        db.execSQL(createUsuarios)
        db.execSQL(createIngredientes)
        db.execSQL(createRecetas)
        db.execSQL(createPasos)
        db.execSQL(createCategorias)
        db.execSQL(createLogs)
        db.execSQL(createListaCompra)
        db.execSQL(createFavoritos)
        db.execSQL(createPivotListaIng)
        db.execSQL(createPivotCatReceta)
        db.execSQL(createPivotRecetaIng)

        seedDatabase(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PIVOT_RECETA_ING")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PIVOT_CAT_RECETA")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PIVOT_LISTA_ING")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FAVORITOS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_LISTA_COMPRA")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_LOGS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CATEGORIAS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PASOS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_RECETAS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_INGREDIENTES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USUARIOS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ROLES")
        onCreate(db)
    }

    private fun seedDatabase(db: SQLiteDatabase) {
        // Roles
        db.execSQL("INSERT INTO $TABLE_ROLES ($COLUMN_ROLE_NAME) VALUES ('admin');")
        db.execSQL("INSERT INTO $TABLE_ROLES ($COLUMN_ROLE_NAME) VALUES ('usuario_normal');")
        db.execSQL("INSERT INTO $TABLE_ROLES ($COLUMN_ROLE_NAME) VALUES ('usuario_premium');")

        // Usuarios
        db.execSQL("INSERT INTO $TABLE_USUARIOS ($COLUMN_USER_NAME, $COLUMN_USER_EMAIL, $COLUMN_USER_PASSWORD, $COLUMN_USER_ROLE_ID) VALUES ('Admin App', 'admin@recetas.com', '1234', 1);")
        db.execSQL("INSERT INTO $TABLE_USUARIOS ($COLUMN_USER_NAME, $COLUMN_USER_EMAIL, $COLUMN_USER_PASSWORD, $COLUMN_USER_ROLE_ID) VALUES ('Juan Normal', 'juan@recetas.com', '1234', 2);")
        db.execSQL("INSERT INTO $TABLE_USUARIOS ($COLUMN_USER_NAME, $COLUMN_USER_EMAIL, $COLUMN_USER_PASSWORD, $COLUMN_USER_ROLE_ID) VALUES ('María Premium', 'maria@recetas.com', '1234', 3);")

        // Categorías
        db.execSQL("INSERT INTO $TABLE_CATEGORIAS ($COLUMN_CAT_NOMBRE) VALUES ('Española');")
        db.execSQL("INSERT INTO $TABLE_CATEGORIAS ($COLUMN_CAT_NOMBRE) VALUES ('Italiana');")
        db.execSQL("INSERT INTO $TABLE_CATEGORIAS ($COLUMN_CAT_NOMBRE) VALUES ('Postres');")
        db.execSQL("INSERT INTO $TABLE_CATEGORIAS ($COLUMN_CAT_NOMBRE) VALUES ('Saludable');")

        // Ingredientes
        db.execSQL("INSERT INTO $TABLE_INGREDIENTES ($COLUMN_ING_NOMBRE) VALUES ('Patatas');")
        db.execSQL("INSERT INTO $TABLE_INGREDIENTES ($COLUMN_ING_NOMBRE) VALUES ('Huevos');")
        db.execSQL("INSERT INTO $TABLE_INGREDIENTES ($COLUMN_ING_NOMBRE) VALUES ('Cebolla');")
        db.execSQL("INSERT INTO $TABLE_INGREDIENTES ($COLUMN_ING_NOMBRE) VALUES ('Pasta Spaghetti');")
        db.execSQL("INSERT INTO $TABLE_INGREDIENTES ($COLUMN_ING_NOMBRE) VALUES ('Queso Parmesano');")
        db.execSQL("INSERT INTO $TABLE_INGREDIENTES ($COLUMN_ING_NOMBRE) VALUES ('Queso Crema');")

        // Recetas
        // Receta 1: Tortilla de Patatas (Gratuita / Invitado)
        db.execSQL("""
            INSERT INTO $TABLE_RECETAS ($COLUMN_REC_NOMBRE, $COLUMN_REC_TIEMPO, $COLUMN_REC_DIFICULTAD, $COLUMN_REC_ES_INVITADO) 
            VALUES ('Tortilla de Patatas Tradicional', 30, 'Facil', 1);
        """.trimIndent())

        // Receta 2: Pasta Carbonara (Gratuita / Invitado)
        db.execSQL("""
            INSERT INTO $TABLE_RECETAS ($COLUMN_REC_NOMBRE, $COLUMN_REC_TIEMPO, $COLUMN_REC_DIFICULTAD, $COLUMN_REC_ES_INVITADO) 
            VALUES ('Spaghetti Carbonara Italiana', 20, 'Media', 1);
        """.trimIndent())

        // Receta 3: Tarta de Queso Gourmet (Exclusiva / Bloqueada)
        db.execSQL("""
            INSERT INTO $TABLE_RECETAS ($COLUMN_REC_NOMBRE, $COLUMN_REC_TIEMPO, $COLUMN_REC_DIFICULTAD, $COLUMN_REC_ES_INVITADO) 
            VALUES ('Tarta de Queso La Viña', 45, 'Media', 0);
        """.trimIndent())

        // CategoriaRecetaReceta
        db.execSQL("INSERT INTO $TABLE_PIVOT_CAT_RECETA (id_categoria, id_receta) VALUES (1, 1);") // Tortilla -> Española
        db.execSQL("INSERT INTO $TABLE_PIVOT_CAT_RECETA (id_categoria, id_receta) VALUES (2, 2);") // Spaghetti -> Italiana
        db.execSQL("INSERT INTO $TABLE_PIVOT_CAT_RECETA (id_categoria, id_receta) VALUES (3, 3);") // Tarta -> Postres

        // Pasos para la Tortilla
        db.execSQL("""
            INSERT INTO $TABLE_PASOS ($COLUMN_PASO_RECETA_ID, $COLUMN_PASO_NUMERO, $COLUMN_PASO_NOMBRE, $COLUMN_PASO_DESCRIPCION) 
            VALUES (1, 1, 'Pelar y cortar', 'Pelar las patatas y picar la cebolla en láminas finas.');
        """.trimIndent())
        db.execSQL("""
            INSERT INTO $TABLE_PASOS ($COLUMN_PASO_RECETA_ID, $COLUMN_PASO_NUMERO, $COLUMN_PASO_NOMBRE, $COLUMN_PASO_DESCRIPCION) 
            VALUES (1, 2, 'Freír', 'Freír a fuego lento las patatas con la cebolla hasta que estén blandas.');
        """.trimIndent())
        db.execSQL("""
            INSERT INTO $TABLE_PASOS ($COLUMN_PASO_RECETA_ID, $COLUMN_PASO_NUMERO, $COLUMN_PASO_NOMBRE, $COLUMN_PASO_DESCRIPCION) 
            VALUES (1, 3, 'Mezclar y cuajar', 'Batir los huevos, mezclar con las patatas y cuajar en la sartén por ambos lados.');
        """.trimIndent())

        // RecetaIngredientes para la Tortilla
        db.execSQL("INSERT INTO $TABLE_PIVOT_RECETA_ING (id_receta, id_ingrediente, cantidad) VALUES (1, 1, '1 kg');")
        db.execSQL("INSERT INTO $TABLE_PIVOT_RECETA_ING (id_receta, id_ingrediente, cantidad) VALUES (1, 2, '6 unidades');")
        db.execSQL("INSERT INTO $TABLE_PIVOT_RECETA_ING (id_receta, id_ingrediente, cantidad) VALUES (1, 3, '1 grande');")
    }
}
