package com.example.data.catalog

import androidx.annotation.DrawableRes
import com.example.R

import com.example.data.model.AppLanguage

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
        "Inspirado en el blog Recorrido Culinario Mx: platillos que sorprenden al visitante extranjero, pero son auténticos tesoros en la mesa mexicana — ahora con paradas recomendadas en Puerto Vallarta, Jal."

    private const val FEATURE_TITLE_EN = "5 Unusual Dishes of Mexico!"
    private const val FEATURE_SUBTITLE_EN =
        "Inspired by the Recorrido Culinario Mx blog: dishes that surprise first-time visitors yet are true treasures of the Mexican table — now with recommended stops in Puerto Vallarta, Jal."

    fun featureTitle(language: AppLanguage): String =
        if (language == AppLanguage.EN) FEATURE_TITLE_EN else FEATURE_TITLE

    fun featureSubtitle(language: AppLanguage): String =
        if (language == AppLanguage.EN) FEATURE_SUBTITLE_EN else FEATURE_SUBTITLE

    fun dishes(language: AppLanguage): List<BlogDishFeature> =
        if (language == AppLanguage.EN) fiveDishesEn else fiveDishes

    val fiveDishes: List<BlogDishFeature> = listOf(
        BlogDishFeature(
            id = "chapulines",
            number = 1,
            name = "Chapulines",
            nickname = "Crujientes y cítricos",
            summary = "Considerados un manjar especialmente en el centro y sur de México. Aportan proteína ancestral y un toque ácido y picante inconfundible.",
            howItIsServed = "Al comal, en botana con tostaditas y guacamole, sazonados con limón y chile, o fritos al mojo de ajo.",
            region = "Oaxaca · Encuéntralos en cocina de autor en PV",
            recommendedRestaurantId = "icu-vallarta",
            recommendedRestaurantName = "Icú (Zona Romántica)",
            imageRes = R.drawable.img_cuisine_mexicana_1797637851798,
        ),
        BlogDishFeature(
            id = "gusanos-maguey",
            number = 2,
            name = "Gusanos de maguey (Chinicuiles)",
            nickname = "Blanco y rojo",
            summary = "Auténticas celebridades de la cocina mexicana que nacen en las pencas y raíces del maguey. Su sabor ahumado y concentrado conquista paladares aventureros.",
            howItIsServed = "Fritos o asados en tacos con salsa recién hecha, en sal de gusano o como clásico acompañante de destilados de agave.",
            region = "Tradición de agave · Ideal con raicilla en PV",
            recommendedRestaurantId = "tintoque-vallarta",
            recommendedRestaurantName = "Tintoque (Zona Romántica)",
            imageRes = R.drawable.img_cuisine_brasa_1797637850997,
        ),
        BlogDishFeature(
            id = "quesadillas-sesos",
            number = 3,
            name = "Quesadillas de sesos",
            nickname = "Las clásicas «sesadillas»",
            summary = "Un antojito muy valorado en mercados y puestos tradicionales de México por su relleno suave y aromático que contrasta con la masa recién hecha.",
            howItIsServed = "Blanditas o bien doradas al comal, preparadas con epazote y acompañadas de salsa de chile guajillo.",
            region = "Antojitos tradicionales · Ruta en Vallarta",
            recommendedRestaurantId = "panchos-takos",
            recommendedRestaurantName = "Pancho's Takos",
            imageRes = R.drawable.img_cuisine_mexicana_1797637851798,
        ),
        BlogDishFeature(
            id = "pozole",
            number = 4,
            name = "Pozole",
            nickname = "Verde, rojo, blanco o pintadito",
            summary = "Platillo emblemático de origen prehispánico a base de maíz cacahuazintle. Hoy es el corazón de las celebraciones mexicanas y el remedio tradicional para la resaca.",
            howItIsServed = "Bien caliente con lechuga, rábanos, cebolla picada, orégano, limón, tostadas y crema.",
            region = "Clásico jalisciense · El Pitillal, PV",
            recommendedRestaurantId = "cenaduria-dona-ines",
            recommendedRestaurantName = "Cenaduría Doña Inés",
            imageRes = R.drawable.img_cuisine_brasa_1797637850997,
        ),
        BlogDishFeature(
            id = "tacos-de-ojo",
            number = 5,
            name = "Tacos de ojo",
            nickname = "Tradición de taquería de cabeza",
            summary = "Uno de los mayores retos para el visitante primerizo y un favorito fiel de las taquerías nocturnas y mercados populares mexicanos.",
            howItIsServed = "En tortilla doble recién pasada por vapor, con cebolla, cilantro, gotas de limón y salsa verde o roja bien picosa.",
            region = "Taquerías nocturnas · Centro de PV",
            recommendedRestaurantId = "pepes-tacos",
            recommendedRestaurantName = "Pepe's Tacos",
            imageRes = R.drawable.img_cuisine_mexicana_1797637851798,
        ),
    )

    private val fiveDishesEn: List<BlogDishFeature> = listOf(
        BlogDishFeature(
            id = "chapulines",
            number = 1,
            name = "Chapulines (Grasshoppers)",
            nickname = "Crunchy & citrusy",
            summary = "Considered a delicacy across central and southern Mexico. They pack ancestral protein with an unmistakable tangy, spicy kick.",
            howItIsServed = "Toasted on a comal, served as a snack with tostadas and guacamole, seasoned with lime and chili, or fried in garlic.",
            region = "Oaxaca · Find them in signature dining in PV",
            recommendedRestaurantId = "icu-vallarta",
            recommendedRestaurantName = "Icú (Zona Romántica)",
            imageRes = R.drawable.img_cuisine_mexicana_1797637851798,
        ),
        BlogDishFeature(
            id = "gusanos-maguey",
            number = 2,
            name = "Maguey Worms (Chinicuiles)",
            nickname = "White & red varieties",
            summary = "True icons of Mexican gastronomy harvested from agave leaves and roots. Their smoky, savory depth wins over adventurous palates.",
            howItIsServed = "Fried or roasted in tacos with fresh salsa, ground into worm salt, or paired with agave spirits.",
            region = "Agave tradition · Best with raicilla in PV",
            recommendedRestaurantId = "tintoque-vallarta",
            recommendedRestaurantName = "Tintoque (Zona Romántica)",
            imageRes = R.drawable.img_cuisine_brasa_1797637850997,
        ),
        BlogDishFeature(
            id = "quesadillas-sesos",
            number = 3,
            name = "Beef Brain Quesadillas",
            nickname = "Classic “sesadillas”",
            summary = "A beloved market snack in Mexico praised for its silky, aromatic filling contrasted with freshly pressed corn masa.",
            howItIsServed = "Soft or crisp on the comal, seasoned with epazote and served with guajillo chili salsa.",
            region = "Traditional antojitos · Route in Vallarta",
            recommendedRestaurantId = "panchos-takos",
            recommendedRestaurantName = "Pancho's Takos",
            imageRes = R.drawable.img_cuisine_mexicana_1797637851798,
        ),
        BlogDishFeature(
            id = "pozole",
            number = 4,
            name = "Pozole",
            nickname = "Green, red, white or speckled",
            summary = "An emblematic pre-Hispanic hominy stew. Today it anchors Mexican celebrations and serves as the classic morning-after comfort dish.",
            howItIsServed = "Piping hot with shredded lettuce, radishes, diced onion, oregano, lime, crisp tostadas, and crema.",
            region = "Jalisco classic · El Pitillal, PV",
            recommendedRestaurantId = "cenaduria-dona-ines",
            recommendedRestaurantName = "Cenaduría Doña Inés",
            imageRes = R.drawable.img_cuisine_brasa_1797637850997,
        ),
        BlogDishFeature(
            id = "tacos-de-ojo",
            number = 5,
            name = "Beef Eye Tacos",
            nickname = "Late-night cabeza taquería staple",
            summary = "One of the boldest challenges for first-time visitors and a loyal favorite at Mexico’s late-night taco stands and street markets.",
            howItIsServed = "On steamed double tortillas with onion, cilantro, fresh lime, and fiery green or red salsa.",
            region = "Late-night taquerías · Downtown PV",
            recommendedRestaurantId = "pepes-tacos",
            recommendedRestaurantName = "Pepe's Tacos",
            imageRes = R.drawable.img_cuisine_mexicana_1797637851798,
        ),
    )
}
