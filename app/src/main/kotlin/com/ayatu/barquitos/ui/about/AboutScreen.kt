package com.ayatu.barquitos.ui.about

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ayatu.barquitos.BuildConfig
import com.ayatu.barquitos.R
import com.ayatu.barquitos.log.BarquitosLogger
import com.ayatu.barquitos.ui.common.BarquitosScreen
import com.ayatu.barquitos.ui.common.ContadorDeToques
import com.ayatu.barquitos.ui.common.TOQUES_PARA_ABRIR
import com.ayatu.barquitos.ui.common.nombreDeMovil

/**
 * El enlace de pago de Stripe que Javier ya usa para el café en Rutas AyaTu y Sudoku AyaTu. Es una
 * propina voluntaria: no desbloquea nada ni está atada a ninguna función de la app.
 */
private const val DONATION_URL = "https://buy.stripe.com/fZu3cvemddIJ6jN9Yl3cc00"

/**
 * «Ayuda y Versión», la última entrada del puerto: el manual, las novedades, la versión, el móvil
 * en el que va la app, qué Android lleva y el café para el desarrollador. Es la misma pantalla que
 * en las demás apps de AyaTu. Los datos del móvil están aquí porque son lo primero que hace falta
 * cuando algo falla y hay que preguntar en qué aparato.
 *
 * El **registro de eventos** y el **historial técnico** no se enseñan: son para el desarrollador y
 * se abren tocando **[TOQUES_PARA_ABRIR] veces seguidas** el texto de la versión (menos de 2 s
 * entre toques), igual que las opciones de desarrollador de Android. Desde el tercer toque se avisa
 * de cuántos faltan. Es **el mismo gesto en todas las apps** (regla de Javier, 01-12-2026) y
 * sustituye al toque con tres dedos y al mantener pulsada la versión: un toque normal funciona
 * igual con el dedo y con el ratón, así que ya no hace falta un gesto aparte para el modo
 * escritorio. No se explica en el manual ni en las novedades.
 */
@Composable
fun AboutScreen(
    onBack: () -> Unit,
    onManual: () -> Unit,
    onNews: () -> Unit,
    onLog: () -> Unit,
    onHistorial: () -> Unit,
) {
    val context = LocalContext.current
    val toques = remember { ContadorDeToques() }
    // El aviso anterior se cancela antes de sacar el siguiente: si no, los «Faltan N toques» se
    // encolan y siguen apareciendo cuando ya se ha abierto la ventana.
    var aviso by remember { mutableStateOf<Toast?>(null) }
    var registroEHistorial by remember { mutableStateOf(false) }

    if (registroEHistorial) {
        AlertDialog(
            onDismissRequest = { registroEHistorial = false },
            title = { Text(stringResource(R.string.about_dev_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DocCard(
                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                        title = stringResource(R.string.about_dev_log),
                        subtitle = stringResource(R.string.about_dev_log_desc),
                    ) {
                        registroEHistorial = false
                        onLog()
                    }
                    DocCard(
                        icon = Icons.Default.History,
                        title = stringResource(R.string.about_dev_history),
                        subtitle = stringResource(R.string.about_dev_history_desc),
                    ) {
                        registroEHistorial = false
                        onHistorial()
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { registroEHistorial = false }) {
                    Text(stringResource(R.string.common_close))
                }
            },
        )
    }

    BarquitosScreen(title = stringResource(R.string.about_title), onBack = onBack) { modifier ->
        Column(
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                stringResource(R.string.app_tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            DocCard(
                icon = Icons.AutoMirrored.Filled.MenuBook,
                title = stringResource(R.string.docs_manual),
                onClick = onManual,
            )
            DocCard(
                icon = Icons.Default.NewReleases,
                title = stringResource(R.string.docs_news),
                onClick = onNews,
            )

            Spacer(Modifier.height(4.dp))

            InfoRow(
                stringResource(R.string.about_version),
                "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                // Sin ningún efecto visual al tocar: es un acceso escondido, no un botón.
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {
                    val faltan = toques.toca(System.currentTimeMillis())
                    aviso?.cancel()
                    aviso = when {
                        faltan == 0 -> {
                            BarquitosLogger.get(context).logInfo(
                                "Registro e historial abiertos ($TOQUES_PARA_ABRIR toques en la versión)",
                            )
                            registroEHistorial = true
                            null
                        }
                        faltan > 0 -> Toast.makeText(
                            context,
                            if (faltan == 1) context.getString(R.string.about_taps_one)
                            else context.getString(R.string.about_taps_left, faltan),
                            Toast.LENGTH_SHORT,
                        ).also { it.show() }
                        else -> null
                    }
                },
            )
            InfoRow(stringResource(R.string.about_device), nombreDeMovil())
            InfoRow(
                stringResource(R.string.about_android),
                "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            )

            Spacer(Modifier.height(4.dp))

            CoffeeCard {
                // Si el móvil no tuviera navegador, no se puede abrir: no es motivo para reventar.
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(DONATION_URL)))
                }.onFailure { if (it !is ActivityNotFoundException) throw it }
            }

            Text(
                stringResource(R.string.about_no_ads),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            )
        }
    }
}

/** Un acceso a un documento: el icono, el nombre y, si hace falta, una línea de qué es. */
@Composable
private fun DocCard(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                if (subtitle != null) {
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** Una línea de «etiqueta … valor», con el valor pegado a la derecha. */
@Composable
private fun InfoRow(label: String, value: String, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

/**
 * La invitación al café, con la taza centrada encima del texto.
 *
 * Lleva **los colores de la pantalla que la contiene** (Javier, 27-11-2026), para que quede
 * homogénea y no parezca un anuncio pegado encima: el fondo es el de la pantalla (transparente, que
 * se vea el mar), el borde es fino y del color de los separadores, el texto va en el gris del resto
 * de las líneas y el acento se queda **solo en el título**. Antes era una tarjeta `surfaceVariant`
 * con el borde en el color de acento y resaltaba más que cualquier otra cosa de «Acerca de».
 */
@Composable
private fun CoffeeCard(onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        // Sin elevación: una tarjeta transparente con sombra debajo se ve rara.
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("☕", fontSize = 40.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.about_coffee_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )
            Text(
                stringResource(R.string.about_coffee_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
