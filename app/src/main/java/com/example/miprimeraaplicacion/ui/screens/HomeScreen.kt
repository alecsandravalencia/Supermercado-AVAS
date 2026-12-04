package com.example.miprimeraaplicacion.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.miprimeraaplicacion.data.local.CategoryEntity
import com.example.miprimeraaplicacion.data.local.CouponEntity
import com.example.miprimeraaplicacion.model.ProductItem
import com.example.miprimeraaplicacion.ui.components.WeatherCard
import com.example.miprimeraaplicacion.viewmodel.WeatherUiState
import com.example.miprimeraaplicacion.ui.components.CategoryBadge
import com.example.miprimeraaplicacion.ui.components.ProductCard
import com.example.miprimeraaplicacion.util.DOMICILIO_GRATIS_DESDE
import com.example.miprimeraaplicacion.util.formatPrice
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import com.example.miprimeraaplicacion.ui.components.BudgetBar

@Composable
fun HomeScreen(
    userName: String,
    weatherState: WeatherUiState,
    onRetryWeather: () -> Unit,
    budget: Int?,
    cartTotal: Int,
    onSetBudget: (Int?) -> Unit,
    products: List<ProductItem>,
    categories: List<CategoryEntity>,
    coupons: List<CouponEntity>,
    searchQuery: String,
    selectedCategoryId: Int?,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (Int?) -> Unit,
    onIncrease: (Int) -> Unit,
    onDecrease: (Int) -> Unit,
    onToggleFavorite: (Int) -> Unit
) {
    val activeCoupon = coupons.firstOrNull { it.isActive }

    // ---------- BÚSQUEDA POR VOZ ----------
    // Abre el reconocimiento de voz de Android; el texto dicho se escribe en el buscador.
    val context = LocalContext.current

    val voiceLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()

            if (!spoken.isNullOrBlank()) {
                onSearchChange(spoken.trim().trimEnd('.'))
            }
        }
    }

    fun startVoiceSearch() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-CO")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "¿Qué producto buscas?")
        }

        try {
            voiceLauncher.launch(intent)
        } catch (e: ActivityNotFoundException) {
            // El dispositivo no tiene servicio de reconocimiento de voz
            Toast.makeText(
                context,
                "Este dispositivo no tiene búsqueda por voz disponible",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {

        BudgetBar(
            budget = budget,
            spent = cartTotal,
            onSetBudget = onSetBudget
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            item {
                Column {
                    Text(
                        text = "¡Hola, ${userName.substringBefore(" ")}! 👋🏼",
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Text(
                        text = "¿Qué deseas comprar?",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    label = { Text("Buscar productos") },
                    leadingIcon = { Text("🔍") },
                    trailingIcon = {
                        Text(
                            text = "🎤",
                            fontSize = 22.sp,
                            modifier = Modifier
                                .clickable { startVoiceSearch() }
                                .padding(8.dp)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🚚", fontSize = 32.sp)

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "Domicilio gratis",
                                style = MaterialTheme.typography.titleMedium
                            )

                            val couponText = if (activeCoupon != null) {
                                " Usa el cupón ${activeCoupon.code} y ahorra ${activeCoupon.discountPercent}%"
                            } else {
                                ""
                            }

                            Text(
                                text = "En compras desde ${formatPrice(DOMICILIO_GRATIS_DESDE)}.$couponText",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            item {
                WeatherCard(
                    state = weatherState,
                    onRetry = onRetryWeather
                )
            }

            item {
                Text(
                    text = "Categorías",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories, key = { it.id }) { category ->
                        CategoryBadge(
                            category = category,
                            selected = selectedCategoryId == category.id,
                            onClick = {
                                onCategorySelect(
                                    if (selectedCategoryId == category.id) null else category.id
                                )
                            }
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Productos",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = "Ver todos →",
                        color = MaterialTheme.colorScheme.secondary,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.clickable { onCategorySelect(null) }
                    )
                }
            }

            if (products.isEmpty()) {
                item {
                    Text(
                        text = "No se encontraron productos",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                items(products, key = { it.product.id }) { item ->
                    ProductCard(
                        item = item,
                        onToggleFavorite = { onToggleFavorite(item.product.id) },
                        onIncrease = { onIncrease(item.product.id) },
                        onDecrease = { onDecrease(item.product.id) }
                    )
                }
            }
        }
    }
}
