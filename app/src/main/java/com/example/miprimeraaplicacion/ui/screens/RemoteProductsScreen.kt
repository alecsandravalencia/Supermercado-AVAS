package com.example.miprimeraaplicacion.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.miprimeraaplicacion.model.RemoteProduct
import com.example.miprimeraaplicacion.util.formatPrice


@Composable
fun RemoteProductsScreen(
    products: List<RemoteProduct>,
    isLoading: Boolean,
    isSaving: Boolean,
    errorMessage: String?,
    onLoad: () -> Unit,
    onNewProduct: () -> Unit,
    onEditProduct: (RemoteProduct) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onImportProduct: (RemoteProduct) -> Unit,
    onImportAll: () -> Unit
) {
    LaunchedEffect(Unit) {
        onLoad()
    }

    var productToDelete by rememberSaveable { mutableStateOf<String?>(null) }

    val deleting = products.firstOrNull { it.id == productToDelete }

    if (deleting != null) {
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            title = { Text("Eliminar del servidor") },
            text = {
                Text(
                    "¿Seguro que quieres eliminar \"${deleting.name}\" del catálogo en línea? " +
                            "Esta acción no se puede deshacer."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteProduct(deleting.id)
                        productToDelete = null
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { productToDelete = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Catálogo en línea ☁️",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "Productos guardados en el servidor (MockAPI). " +
                            "Puedes importarlos a tu catálogo local.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onNewProduct,
                    enabled = !isLoading && !isSaving,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("➕ Nuevo")
                }

                OutlinedButton(
                    onClick = onLoad,
                    enabled = !isLoading && !isSaving
                ) {
                    Text("🔄")
                }

                OutlinedButton(
                    onClick = onImportAll,
                    enabled = !isLoading && !isSaving && products.isNotEmpty()
                ) {
                    Text("⬇️ Importar todos")
                }
            }
        }

        if (isLoading) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator()

                    Text("Consultando el servidor...")
                }
            }
        } else {

            if (isSaving) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.padding(4.dp))

                        Text("Guardando en el servidor...")
                    }
                }
            }

            if (errorMessage != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "⚠️ $errorMessage",
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Button(
                                onClick = onLoad,
                                enabled = !isSaving
                            ) {
                                Text("Reintentar")
                            }
                        }
                    }
                }
            }

            if (products.isEmpty() && errorMessage == null) {
                item {
                    Text(
                        text = "No hay productos en el servidor todavía. " +
                                "Toca ➕ Nuevo para crear el primero.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            items(products, key = { it.id }) { product ->
                RemoteProductCard(
                    product = product,
                    enabled = !isSaving,
                    onEdit = { onEditProduct(product) },
                    onDelete = { productToDelete = product.id },
                    onImport = { onImportProduct(product) }
                )
            }
        }
    }
}

@Composable
private fun RemoteProductCard(
    product: RemoteProduct,
    enabled: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onImport: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "${product.emoji ?: "☁️"} ${product.name}",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = product.category + if (product.onSale) " · OFERTA" else "",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = formatPrice(product.price),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onEdit, enabled = enabled) {
                    Text("✏️")
                }

                OutlinedButton(onClick = onDelete, enabled = enabled) {
                    Text("🗑️")
                }

                Button(onClick = onImport, enabled = enabled) {
                    Text("⬇️ Importar")
                }
            }
        }
    }
}
