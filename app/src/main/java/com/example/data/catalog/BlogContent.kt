package com.example.data.catalog

import androidx.annotation.DrawableRes
import com.example.R

data class BlogDishFeature(
    val id: String,
    val number: Int,
    val name: String,
    val nickname: String,
    val summary: String,
    val howItIsServed: String,
    val region: String,
    val recommendedRestaurantId: String,
    val recommendedRestaurantName: String,
    @DrawableRes val imageRes: Int,
)

object BlogContent {
    const val BLOG_URL = "https://recorridoculinariomx.wordpress.com/"
    const val FEATURE_TITLE = "¡5 comidas raras de México!"
    const val FEATURE_SUBTITLE =
        "Inspirado en el blog Recorrido Culinario Mx: platillos que sorprenden al visitante extranjero, pero son auténticos tesoros en la mesa mexicana."

    val fiveDishes: List<BlogDishFeature> = listOf(
        BlogDishFeature(
            id = "chapulines",
            number = 1,
            name = "Chapulines",
            nickname = "Crujientes y cítricos",
            summary = "Considerados un manjar especialmente en el centro y sur de México. Aportan proteína ancestral y un toque ácido y picante inconfundible.",
            howItIsServed = "Al comal, en botana con tostaditas y guacamole, sazonados con limón y chile, o fritos al mojo de ajo.",
            region = "Oaxaca y centro de México",
            recommendedRestaurantId = "mercado-color-y-humo",
            recommendedRestaurantName = "Pasillo del Humo",
            imageRes = R.drawable.img_cuisine_mexicana_1797637851798,
        ),
        BlogDishFeature(
            id = "gusanos-maguey",
            number = 2,
            name = "Gusanos de maguey (Chinicuiles)",
            nickname = "Blanco y rojo",
            summary = "Auténticas celebridades de la cocina mexicana que nacen en las pencas y raíces del maguey. Su sabor ahumado y concentrado conquista paladares aventureros.",
            howItIsServed = "Fritos o asados en tacos con salsa recién hecha, en sal de gusano o como clásico acompañante del mezcal.",
            region = "Hidalgo, Tlaxcala y Oaxaca",
            recommendedRestaurantId = "rincon-prehispanico",
            recommendedRestaurantName = "Rincón Prehispánico",
            imageRes = R.drawable.img_cuisine_brasa_1797637850997,
        ),
        BlogDishFeature(
            id = "quesadillas-sesos",
            number = 3,
            name = "Quesadillas de sesos",
            nickname = "Las clásicas «sesadillas»",
            summary = "Un antojito muy valorado en mercados y puestos tradicionales de México por su relleno suave y aromático que contrasta con la masa recién hecha.",
            howItIsServed = "Blanditas o bien doradas al comal, preparadas con epazote y acompañadas de salsa de chile guajillo.",
            region = "Ciudad de México y zona centro",
            recommendedRestaurantId = "rincon-prehispanico",
            recommendedRestaurantName = "Rincón Prehispánico",
            imageRes = R.drawable.img_cuisine_mexicana_1797637851798,
        ),
        BlogDishFeature(
            id = "pozole",
            number = 4,
            name = "Pozole",
            nickname = "Verde, rojo, blanco o pintadito",
            summary = "Platillo emblemático de origen prehispánico a base de maíz cacahuazintle. Hoy es el corazón de las celebraciones mexicanas y el remedio tradicional para la resaca.",
            howItIsServed = "Bien caliente con lechuga, rábanos, cebolla picada, orégano, limón, tostadas y crema.",
            region = "Guerrero, Jalisco y todo México",
            recommendedRestaurantId = "pozoleria-de-la-abuela",
            recommendedRestaurantName = "Pozolería del Maíz Real",
            imageRes = R.drawable.img_cuisine_brasa_1797637850997,
        ),
        BlogDishFeature(
            id = "tacos-de-ojo",
            number = 5,
            name = "Tacos de ojo",
            nickname = "Tradición de taquería de cabeza",
            summary = "Uno de los mayores retos para el visitante primerizo y un favorito fiel de las taquerías nocturnas y mercados populares mexicanos.",
            howItIsServed = "En tortilla doble recién pasada por vapor, con cebolla, cilantro, gotas de limón y salsa verde o roja bien picosa.",
            region = "Taquerías tradicionales de México",
            recommendedRestaurantId = "taqueria-cabeza-de-oro",
            recommendedRestaurantName = "Taquería El Vapor de San Juan",
            imageRes = R.drawable.img_cuisine_mexicana_1797637851798,
        ),
    )
}
