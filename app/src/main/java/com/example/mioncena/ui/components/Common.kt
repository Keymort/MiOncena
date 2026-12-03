package com.example.mioncena.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.mioncena.data.Line
import com.example.mioncena.data.Player
import com.example.mioncena.data.PlayerPosition
import com.example.mioncena.data.positionEnum
import com.example.mioncena.ui.theme.ColorDefensa
import com.example.mioncena.ui.theme.ColorDelantero
import com.example.mioncena.ui.theme.ColorMedio
import com.example.mioncena.ui.theme.ColorPortero
import com.example.mioncena.ui.theme.CespedOscuro
import com.example.mioncena.ui.theme.Dorado
import com.example.mioncena.ui.theme.TarjetaAmarilla
import com.example.mioncena.ui.theme.TarjetaRoja
import java.io.File

fun lineColor(line: Line): Color = when (line) {
    Line.PORTERO -> ColorPortero
    Line.DEFENSA -> ColorDefensa
    Line.MEDIO -> ColorMedio
    Line.DELANTERO -> ColorDelantero
}

fun roleColor(role: String): Color = lineColor(PlayerPosition.fromShort(role).line)

/** Barra superior verde oscuro, estilo marcador de estadio. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FutTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {}
) {
    TopAppBar(
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                }
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = CespedOscuro,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White,
            actionIconContentColor = Dorado
        )
    )
}

/** Foto circular del jugador; si no tiene foto muestra su número sobre el color de su línea. */
@Composable
fun PlayerAvatar(
    player: Player?,
    size: Dp,
    modifier: Modifier = Modifier,
    fallbackText: String? = null,
    fallbackColor: Color? = null,
    showNumberBadge: Boolean = true
) {
    val color = fallbackColor ?: player?.let { lineColor(it.positionEnum.line) } ?: Color.Gray
    Box(modifier.size(size)) {
        Box(
            Modifier
                .matchParentSize()
                .clip(CircleShape)
                .background(color)
                .border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            val path = player?.photoPath
            if (path != null) {
                AsyncImage(
                    model = File(path),
                    contentDescription = player?.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .clip(CircleShape)
                )
            } else {
                Text(
                    text = player?.number?.toString() ?: fallbackText ?: "?",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = (size.value * 0.38f).sp,
                    maxLines = 1
                )
            }
        }
        if (player != null && player.photoPath != null && showNumberBadge) {
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 2.dp, y = 2.dp)
                    .size(size * 0.42f)
                    .clip(CircleShape)
                    .background(Dorado)
                    .border(1.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    player.number.toString(),
                    color = Color.Black,
                    fontWeight = FontWeight.Black,
                    fontSize = (size.value * 0.2f).sp,
                    maxLines = 1
                )
            }
        }
    }
}

/** Ficha que se coloca sobre la cancha: foto/número y nombre debajo. */
@Composable
fun PlayerToken(
    player: Player?,
    role: String,
    size: Dp,
    modifier: Modifier = Modifier,
    showName: Boolean = true,
    highlighted: Boolean = false
) {
    Column(
        modifier = modifier.width(size * 2f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .border(3.dp, if (highlighted) Dorado else Color.Transparent, CircleShape)
                .padding(2.dp)
        ) {
            PlayerAvatar(
                player = player,
                size = size,
                fallbackText = role,
                fallbackColor = if (player == null) roleColor(role).copy(alpha = 0.55f) else null
            )
        }
        if (showName) {
            Text(
                text = player?.let { shortName(it.name) } ?: role,
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            )
        }
    }
}

/** "Juan Carlos Pérez" -> "J. Pérez" para que quepa en la cancha. */
fun shortName(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return when {
        parts.isEmpty() -> ""
        parts.size == 1 -> parts[0]
        else -> "${parts.first().first()}. ${parts.last()}"
    }
}

/** Mini tarjeta amarilla/roja. */
@Composable
fun CardIcon(red: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier
            .width(11.dp)
            .height(15.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(if (red) TarjetaRoja else TarjetaAmarilla)
    )
}

/** Campo de selección tipo "dropdown" (evita APIs experimentales). */
@Composable
fun <T> SelectField(
    label: String,
    selected: T?,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    emptyText: String = "Seleccionar"
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedTextField(
            value = selected?.let(optionLabel) ?: emptyText,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = null) },
            modifier = Modifier.fillMaxWidth()
        )
        // Capa transparente para abrir el menú al tocar el campo
        Box(
            Modifier
                .matchParentSize()
                .padding(top = 8.dp)
                .clickable { expanded = true }
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

/** Encabezado de sección dentro de un formulario. */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, trailing: @Composable () -> Unit = {}) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(top = 18.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .width(4.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Dorado)
            )
            Spacer(Modifier.width(8.dp))
            Text(text, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        }
        trailing()
    }
}

/** Píldora pequeña de texto (p. ej. la posición del jugador). */
@Composable
fun Pill(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = Color.White,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}
