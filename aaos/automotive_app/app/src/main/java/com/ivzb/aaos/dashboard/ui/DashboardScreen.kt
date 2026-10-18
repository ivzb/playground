package com.ivzb.aaos.dashboard.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.ivzb.aaos.dashboard.data.binder.BinderConnectionState
import com.ivzb.aaos.dashboard.data.contacts.Contact
import com.ivzb.aaos.dashboard.data.seat.Seat
import com.ivzb.aaos.dashboard.data.seat.SeatHeatLevel
import com.ivzb.aaos.dashboard.data.vehicle.VehicleConnection
import com.ivzb.aaos.dashboard.ui.theme.DashboardTheme
import com.ivzb.aaos.dashboard.data.drivemode.DriveMode
import com.ivzb.aaos.dashboard.ui.theme.GearTextStyle
import com.ivzb.aaos.dashboard.ui.theme.LocalDriveModePalette
import com.ivzb.aaos.dashboard.ui.theme.SeatTemperatureTextStyle
import com.ivzb.aaos.dashboard.ui.theme.SpeedTextStyle

private val PaneShape = RoundedCornerShape(32.dp)
private val TouchTarget = 76.dp

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onEmergencyPing: () -> Unit,
    onSeatTapped: (Seat) -> Unit,
    onAmbientColorSelected: (Color) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxSize()
            .background(LocalDriveModePalette.current.backgroundBrush)
            .padding(32.dp),
        horizontalArrangement = Arrangement.spacedBy(32.dp),
    ) {
        InstrumentClusterPane(
            speedKmh = uiState.speedKmh,
            gearLabel = uiState.gearLabel,
            connection = uiState.vehicleConnection,
            modifier = Modifier
                .weight(0.9f)
                .fillMaxHeight(),
        )
        Column(
            modifier = Modifier
                .weight(1.1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(32.dp),
        ) {
            PowerStatusWidget(mode = uiState.powerMode)
            SeatClimatePane(
                state = uiState.seatClimate,
                onTap = onSeatTapped,
                modifier = Modifier.fillMaxWidth(),
            )
            AmbientColorPickerWidget(
                selectedColor = uiState.ambientLight.selectedColor,
                connection = uiState.ambientLight.connection,
                onColorSelected = onAmbientColorSelected,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(32.dp),
        ) {
            ContactsPane(
                state = uiState.contacts,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )
            TelematicsPane(
                state = uiState.telematics,
                onEmergencyPing = onEmergencyPing,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun InstrumentClusterPane(
    speedKmh: Int,
    gearLabel: String,
    connection: VehicleConnection,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier, shape = PaneShape, color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            VehicleConnectionLabel(connection)
            SpeedReadout(speedKmh)
            GearIndicator(gearLabel)
        }
    }
}

@Composable
private fun VehicleConnectionLabel(connection: VehicleConnection) {
    val (text, color) = when (connection) {
        VehicleConnection.CONNECTED -> "Vehicle bus online" to MaterialTheme.colorScheme.primary
        VehicleConnection.CONNECTING -> "Connecting to Car service..." to MaterialTheme.colorScheme.onSurfaceVariant
        VehicleConnection.DISCONNECTED -> "Car service restarting..." to MaterialTheme.colorScheme.error
        VehicleConnection.UNAVAILABLE -> "Vehicle properties unavailable" to MaterialTheme.colorScheme.error
        VehicleConnection.PERMISSION_DENIED -> "Speed permission required" to MaterialTheme.colorScheme.error
        VehicleConnection.SUSPENDED -> "Telemetry suspended (Garage Mode)" to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Text(text = text, style = MaterialTheme.typography.bodyMedium, color = color, maxLines = 1)
}

@Composable
private fun SpeedReadout(speedKmh: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = speedKmh.toString(),
            style = SpeedTextStyle,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
        Text(
            text = "km/h",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun GearIndicator(gearLabel: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = gearLabel, style = GearTextStyle, color = MaterialTheme.colorScheme.primary, maxLines = 1)
        Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
            PRND.forEach { position ->
                Text(
                    text = position,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.alpha(if (position == gearLabel) 1f else 0.3f),
                )
            }
        }
    }
}

private val PRND = listOf("P", "R", "N", "D")

private val HeatColor = Color(0xFFFF7043)

@Composable
private fun SeatClimatePane(
    state: SeatClimateUiState,
    onTap: (Seat) -> Unit,
    modifier: Modifier = Modifier,
) {
    val controlsEnabled = state.connection == BinderConnectionState.CONNECTED
    Surface(modifier = modifier, shape = PaneShape, color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Heated seats", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                ConnectionBadge(state.connection)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                state.seats.forEach { seat ->
                    key(seat.seat) {
                        SeatHeaterTile(
                            state = seat,
                            enabled = controlsEnabled,
                            onTap = onTap,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SeatHeaterTile(
    state: SeatUiState,
    enabled: Boolean,
    onTap: (Seat) -> Unit,
    modifier: Modifier = Modifier,
) {
    val heating = state.level != SeatHeatLevel.OFF
    val background = when (state.level) {
        SeatHeatLevel.OFF -> MaterialTheme.colorScheme.surfaceVariant
        SeatHeatLevel.LOW -> HeatColor.copy(alpha = 0.18f)
        SeatHeatLevel.HIGH -> HeatColor.copy(alpha = 0.36f)
    }
    Column(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.38f)
            .clip(RoundedCornerShape(24.dp))
            .background(background)
            .clickable(enabled = enabled, role = Role.Button, onClickLabel = "Change heat level") { onTap(state.seat) }
            .semantics(mergeDescendants = true) {
                contentDescription = "${state.seat.label} seat heating ${state.level.label}"
            }
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = state.seat.label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Box(Modifier.height(48.dp), contentAlignment = Alignment.CenterEnd) {
                val temperature = state.temperatureCelsius
                if (heating && temperature != null) {
                    Text(text = "$temperature°C", style = SeatTemperatureTextStyle, color = HeatColor, maxLines = 1)
                } else if (heating) {
                    Text(
                        text = "Warming up...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(SeatHeatLevel.HIGH.ordinal) { bar ->
                Box(
                    Modifier
                        .size(width = 28.dp, height = 10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(
                            if (bar < state.level.ordinal) HeatColor
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                        ),
                )
            }
            Spacer(Modifier.width(6.dp))
            Text(
                text = state.level.label,
                style = MaterialTheme.typography.bodyMedium,
                color = if (heating) HeatColor else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

private val Seat.label: String
    get() = when (this) {
        Seat.DRIVER -> "Driver"
        Seat.FRONT_PASSENGER -> "Passenger"
    }

private val SeatHeatLevel.label: String
    get() = when (this) {
        SeatHeatLevel.OFF -> "Off"
        SeatHeatLevel.LOW -> "Low"
        SeatHeatLevel.HIGH -> "High"
    }

@Composable
private fun ContactsPane(state: ContactsUiState, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = PaneShape, color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
        ) {
            Text(text = "Phone contacts", style = MaterialTheme.typography.titleLarge)
            SyncStatusLine(state)
            when {
                state.permissionDenied -> PaneMessage("Contacts permission required")
                state.contacts.isEmpty() && !state.isSyncing -> PaneMessage(state.error ?: "No contacts synced from phone")
                else -> ContactList(state.contacts)
            }
        }
    }
}

@Composable
private fun SyncStatusLine(state: ContactsUiState) {
    val text = when {
        state.isSyncing -> "Syncing... loaded ${state.syncedCount} contacts"
        state.error != null -> state.error
        state.hiddenWhileDriving > 0 -> "Showing ${state.contacts.size} of ${state.syncedCount} · full list when parked"
        state.syncedCount > 0 -> "${state.syncedCount} contacts"
        else -> ""
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (state.isSyncing) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ContactList(contacts: List<Contact>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(items = contacts, key = { it.id }) { contact ->
            ContactRow(contact)
        }
    }
}

@Composable
private fun ContactRow(contact: Contact) {
    val initials = remember(contact.displayName) { initialsOf(contact.displayName) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = TouchTarget)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = initials, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onPrimary)
        }
        Spacer(Modifier.width(20.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = contact.displayName,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (contact.hasPhoneNumber) {
                Text(
                    text = "Mobile",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun initialsOf(name: String): String =
    name.split(' ').filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }.ifEmpty { "?" }

@Composable
private fun PaneMessage(text: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun TelematicsPane(
    state: TelematicsUiState,
    onEmergencyPing: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier, shape = PaneShape, color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "OEM telematics", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                ConnectionBadge(state.connection)
            }
            Text(
                text = state.latestDiagnostic ?: "Awaiting diagnostics...",
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(136.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(12.dp),
            )
            Button(
                onClick = onEmergencyPing,
                enabled = state.connection == BinderConnectionState.CONNECTED && state.ping != PingStatus.Sending,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(TouchTarget),
            ) {
                Text(
                    text = when (state.ping) {
                        PingStatus.Idle -> "Emergency ping"
                        PingStatus.Sending -> "Sending..."
                        PingStatus.Delivered -> "Ping delivered"
                        is PingStatus.Failed -> "Ping failed — retry"
                    },
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
internal fun ConnectionBadge(connection: BinderConnectionState) {
    val color = when (connection) {
        BinderConnectionState.CONNECTED -> MaterialTheme.colorScheme.tertiary
        BinderConnectionState.CONNECTING, BinderConnectionState.RECONNECTING -> Color(0xFFFFC107)
        BinderConnectionState.DISCONNECTED, BinderConnectionState.UNAVAILABLE -> MaterialTheme.colorScheme.error
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = connection.name.lowercase().replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private class DriveModePreviewProvider : PreviewParameterProvider<DriveMode> {
    override val values = DriveMode.entries.asSequence()
}

@Preview(widthDp = 1408, heightDp = 792)
@Composable
private fun DashboardScreenPreview(@PreviewParameter(DriveModePreviewProvider::class) driveMode: DriveMode) {
    DashboardTheme(driveMode = driveMode) {
        DashboardScreen(
            uiState = DashboardUiState(
                speedKmh = 87,
                gearLabel = "D",
                vehicleConnection = VehicleConnection.CONNECTED,
                contacts = ContactsUiState(
                    isSyncing = true,
                    syncedCount = 450,
                    contacts = List(8) { Contact(it.toLong(), "k$it", "Contact Number $it", it % 2 == 0) },
                ),
                telematics = TelematicsUiState(
                    connection = BinderConnectionState.CONNECTED,
                    latestDiagnostic = "{\n  \"dtc\": \"P0301\",\n  \"severity\": \"warn\"\n}",
                ),
                seatClimate = SeatClimateUiState(
                    connection = BinderConnectionState.CONNECTED,
                    seats = listOf(
                        SeatUiState(Seat.DRIVER, level = SeatHeatLevel.HIGH, temperatureCelsius = 34),
                        SeatUiState(Seat.FRONT_PASSENGER),
                    ),
                ),
                ambientLight = AmbientLightUiState(
                    selectedColor = AmbientPreset.MAGENTA.color,
                    connection = BinderConnectionState.CONNECTED,
                ),
            ),
            onEmergencyPing = {},
            onSeatTapped = {},
            onAmbientColorSelected = {},
        )
    }
}
