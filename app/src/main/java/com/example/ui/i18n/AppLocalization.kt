package com.example.ui.i18n

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import androidx.annotation.StringRes
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.CuisineCategory
import com.example.data.model.CulinaryZone
import com.example.data.model.DiningOccasion
import com.example.data.model.PriceTier
import com.example.data.model.SortOption
import java.util.Locale

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ES }

/**
 * Wraps the base Activity context so `getResources()` resolves strings in the
 * selected [language] while `startActivity` and system services continue to
 * delegate to the underlying Activity.
 */
fun createLocalizedContext(base: Context, language: AppLanguage): Pair<Context, Configuration> {
    val locale = Locale.forLanguageTag(language.code)
    val config = Configuration(base.resources.configuration).apply {
        setLocale(locale)
    }
    val localizedResources: Resources = base.createConfigurationContext(config).resources
    val wrapper = object : ContextWrapper(base) {
        override fun getResources(): Resources = localizedResources
    }
    return wrapper to config
}

@get:StringRes
val CuisineCategory.labelRes: Int
    get() = when (this) {
        CuisineCategory.ALTA_COCINA -> R.string.cat_alta_cocina
        CuisineCategory.ANTOJITOS -> R.string.cat_antojitos
        CuisineCategory.MERCADOS -> R.string.cat_mercados
        CuisineCategory.EXOTICA -> R.string.cat_exotica
        CuisineCategory.MARISCOS -> R.string.cat_mariscos
        CuisineCategory.FUSION -> R.string.cat_fusion
        CuisineCategory.CAFE_PAN -> R.string.cat_cafe_pan
    }

@get:StringRes
val DiningOccasion.labelRes: Int
    get() = when (this) {
        DiningOccasion.ANTOJO -> R.string.occ_antojo
        DiningOccasion.CITA -> R.string.occ_cita
        DiningOccasion.AMIGOS -> R.string.occ_amigos
        DiningOccasion.MERCADO -> R.string.occ_mercado
        DiningOccasion.EXOTICO -> R.string.occ_exotico
        DiningOccasion.SOBREMESA -> R.string.occ_sobremesa
    }

@get:StringRes
val CulinaryZone.labelRes: Int
    get() = when (this) {
        CulinaryZone.ZONA_ROMANTICA -> R.string.zone_zona_romantica
        CulinaryZone.CENTRO_MALECON -> R.string.zone_centro_malecon
        CulinaryZone.VERSALLES -> R.string.zone_versalles
        CulinaryZone.ZONA_HOTELERA -> R.string.zone_zona_hotelera
        CulinaryZone.MARINA_VALLARTA -> R.string.zone_marina_vallarta
        CulinaryZone.EL_PITILLAL -> R.string.zone_el_pitillal
        CulinaryZone.COSTA_SUR -> R.string.zone_costa_sur
    }

@get:StringRes
val CulinaryZone.cityRes: Int
    get() = when (this) {
        CulinaryZone.COSTA_SUR -> R.string.city_south_pv
        else -> R.string.city_pv
    }

@get:StringRes
val PriceTier.shortLabelRes: Int
    get() = when (this) {
        PriceTier.ECONOMICO -> R.string.price_eco_short
        PriceTier.MODERADO -> R.string.price_mod_short
        PriceTier.ESPECIAL -> R.string.price_esp_short
    }

@get:StringRes
val PriceTier.labelRes: Int
    get() = when (this) {
        PriceTier.ECONOMICO -> R.string.price_eco_label
        PriceTier.MODERADO -> R.string.price_mod_label
        PriceTier.ESPECIAL -> R.string.price_esp_label
    }

@get:StringRes
val SortOption.labelRes: Int
    get() = when (this) {
        SortOption.RECOMMENDED -> R.string.sort_recommended
        SortOption.RATING -> R.string.sort_rating
        SortOption.DISTANCE -> R.string.sort_distance
        SortOption.PRICE -> R.string.sort_price
    }
