package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Restaurant
import kotlin.math.abs

/**
 * Deterministic visual treatment derived per restaurant ID so every restaurant
 * card and detail hero presents a distinct focal framing, photographic lighting
 * mood, and house-specialty accent—even among places sharing the same category.
 */
data class RestaurantVisualTreatment(
    val zoom: Float,
    val panFractionX: Float,
    val panFractionY: Float,
    val mirrorHorizontal: Boolean,
    val colorMatrix: ColorMatrix,
    val accentTint: Color,
    val tintFromTopStart: Boolean,
    val monogram: String,
)

private val VallartaMoodAccents = listOf(
    Color(0xFFD94A27), // Terracotta Vallarta
    Color(0xFF0E7C86), // Turquesa Banderas
    Color(0xFFC2185B), // Bugambilia
    Color(0xFF2E7D32), // Agave & Sierra
    Color(0xFFE08E00), // Atardecer Dorado
    Color(0xFF6D4C41), // Café & Cacao
    Color(0xFF1565C0), // Azul Pacífico
    Color(0xFF8E24AA), // Noche Romántica
    Color(0xFFBF360C), // Brasa Viva
    Color(0xFF00695C), // Caleta Sur
)

private fun fnv1a64(input: String): Long {
    var hash = -0x340d631b7bdddcdbL
    for (ch in input) {
        hash = hash xor ch.code.toLong()
        hash *= 0x100000001b3L
    }
    return hash
}

private fun extractMonogram(name: String): String {
    val words = name
        .replace("[^\\p{L}\\p{N}\\s]".toRegex(), " ")
        .trim()
        .split("\\s+".toRegex())
        .filter { it.isNotEmpty() }
    return when {
        words.isEmpty() -> "RC"
        words.size == 1 -> words[0].take(2).uppercase()
        else -> "${words[0].first()}${words[1].first()}".uppercase()
    }
}

fun rememberVisualTreatmentFor(restaurant: Restaurant): RestaurantVisualTreatment {
    val h1 = fnv1a64(restaurant.id)
    val h2 = fnv1a64("${restaurant.id}:${restaurant.name}")

    val bucketA = (abs(h1) % 97L).toInt()
    val bucketB = (abs(h1 shr 13) % 89L).toInt()
    val bucketC = (abs(h2) % 83L).toInt()
    val bucketD = (abs(h2 shr 17) % 79L).toInt()

    // Guaranteed >= 1.18f zoom so pan offsets never expose blank canvas edges.
    val zoom = 1.18f + (bucketA % 17) * 0.018f // 1.18f .. 1.468f
    val panX = ((bucketB % 19) - 9) / 10f      // -0.9f .. +0.9f
    val panY = ((bucketC % 17) - 8) / 9.5f     // -0.84f .. +0.84f

    // Do not mirror img_food_mariscos because it contains a bottle label in the top-right.
    val allowMirror = restaurant.imageRes != R.drawable.img_food_mariscos
    val mirrorHorizontal = allowMirror && ((bucketD % 2) == 1)

    // Subtle photographic warmth/saturation variation per venue.
    val saturation = 0.94f + (bucketC % 9) * 0.028f // 0.94 .. 1.164
    val warmth = ((bucketB % 7) - 3) * 0.025f       // -0.075 .. +0.075
    val brightness = ((bucketA % 9) - 4) * 2.2f     // -8.8 .. +8.8

    val satMatrix = ColorMatrix().apply { setToSaturation(saturation) }
    val warmMatrix = ColorMatrix(
        floatArrayOf(
            1f + warmth, 0f, 0f, 0f, brightness,
            0f, 1f, 0f, 0f, brightness,
            0f, 0f, 1f - warmth, 0f, brightness,
            0f, 0f, 0f, 1f, 0f,
        ),
    )
    satMatrix.timesAssign(warmMatrix)

    val accentTint = VallartaMoodAccents[bucketD % VallartaMoodAccents.size]
    val tintFromTopStart = ((bucketA + bucketC) % 2) == 0

    return RestaurantVisualTreatment(
        zoom = zoom,
        panFractionX = panX,
        panFractionY = panY,
        mirrorHorizontal = mirrorHorizontal,
        colorMatrix = satMatrix,
        accentTint = accentTint,
        tintFromTopStart = tintFromTopStart,
        monogram = extractMonogram(restaurant.name),
    )
}

@Composable
fun RestaurantPhotoBanner(
    restaurant: Restaurant,
    modifier: Modifier = Modifier,
) {
    val treatment = remember(restaurant.id, restaurant.imageRes) {
        rememberVisualTreatmentFor(restaurant)
    }

    Box(modifier = modifier.clipToBounds()) {
        Image(
            painter = painterResource(id = restaurant.imageRes),
            contentDescription = restaurant.name,
            contentScale = ContentScale.Crop,
            colorFilter = ColorFilter.colorMatrix(treatment.colorMatrix),
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val maxPanX = (treatment.zoom - 1f) * size.width * 0.45f
                    val maxPanY = (treatment.zoom - 1f) * size.height * 0.45f
                    scaleX = if (treatment.mirrorHorizontal) -treatment.zoom else treatment.zoom
                    scaleY = treatment.zoom
                    translationX = treatment.panFractionX * maxPanX
                    translationY = treatment.panFractionY * maxPanY
                },
        )

        // Subtle directional mood wash so neighboring venues look visually distinct.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (treatment.tintFromTopStart) {
                        Brush.linearGradient(
                            0.0f to treatment.accentTint.copy(alpha = 0.22f),
                            0.55f to Color.Transparent,
                            1.0f to Color.Black.copy(alpha = 0.14f),
                        )
                    } else {
                        Brush.linearGradient(
                            0.0f to Color.Black.copy(alpha = 0.12f),
                            0.45f to Color.Transparent,
                            1.0f to treatment.accentTint.copy(alpha = 0.24f),
                        )
                    },
                ),
        )
    }
}

@Composable
fun RestaurantSignaturePill(
    restaurant: Restaurant,
    modifier: Modifier = Modifier,
) {
    val dishName = restaurant.signatureDishes.firstOrNull()?.name ?: return
    val treatment = remember(restaurant.id) { rememberVisualTreatmentFor(restaurant) }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50.dp),
        color = Color.Black.copy(alpha = 0.68f),
    ) {
        Row(
            modifier = Modifier.padding(start = 5.dp, end = 9.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .background(treatment.accentTint, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestaurantMenu,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(11.dp),
                )
            }
            Text(
                text = dishName,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
