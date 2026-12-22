package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.AcTarget
import com.example.domain.LengthUnit
import com.example.domain.ResistorMode
import com.example.domain.ThreePhaseConnection
import com.example.domain.WireMaterial
import com.example.ui.ZalUiState
import com.example.ui.ZalViewModel
import com.example.ui.components.ResistorDiagram
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ZalTheme

@Composable
fun AcPowerInputPanel(
    state: ZalUiState,
    viewModel: ZalViewModel,
    isThreePhase: Boolean,
) {
    val zalColors = ZalTheme.colors
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, zalColors.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (isThreePhase) "3-Phase AC Configuration" else "1-Phase AC Configuration",
                style = MaterialTheme.typography.titleMedium,
            )

            // Target chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AcTarget.entries.forEach { target ->
                    FilterChip(
                        selected = state.acTarget == target,
                        onClick = { viewModel.selectAcTarget(target) },
                        label = {
                            Text(
                                "${target.symbol} • ${target.label}",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                        modifier = Modifier.testTag("ac_target_${target.name.lowercase()}"),
                    )
                }
            }

            if (isThreePhase) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ThreePhaseConnection.entries.forEach { conn ->
                        FilterChip(
                            selected = state.acThreePhaseConnection == conn,
                            onClick = { viewModel.selectThreePhaseConnection(conn) },
                            label = { Text(conn.label, maxLines = 1) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            val needVoltage = state.acTarget != AcTarget.VOLTAGE
            val needCurrent = state.acTarget != AcTarget.CURRENT
            val needPower = state.acTarget in listOf(AcTarget.CURRENT, AcTarget.VOLTAGE, AcTarget.POWER_FACTOR)
            val needPf = state.acTarget != AcTarget.POWER_FACTOR

            if (needVoltage) {
                SimpleNumericField(
                    label = if (isThreePhase) "Line Voltage (V)" else "Supply Voltage (V)",
                    value = state.acVoltage,
                    onValueChange = { viewModel.updateAcVoltage(it) },
                    unit = "V",
                    accentColor = zalColors.voltage,
                    testTag = "ac_voltage_input",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (needCurrent) {
                SimpleNumericField(
                    label = "Current (I)",
                    value = state.acCurrent,
                    onValueChange = { viewModel.updateAcCurrent(it) },
                    unit = "A",
                    accentColor = zalColors.current,
                    testTag = "ac_current_input",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (needPower) {
                SimpleNumericField(
                    label = "Real Power (P)",
                    value = state.acPowerWatts,
                    onValueChange = { viewModel.updateAcPower(it) },
                    unit = "W",
                    accentColor = zalColors.power,
                    testTag = "ac_power_input",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (needPf) {
                SimpleNumericField(
                    label = "Power Factor (cos φ, 0.01 – 1.0)",
                    value = state.acPowerFactor,
                    onValueChange = { viewModel.updateAcPowerFactor(it) },
                    unit = "PF",
                    accentColor = zalColors.resistance,
                    testTag = "ac_pf_input",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
fun EnergyInputPanel(
    state: ZalUiState,
    viewModel: ZalViewModel,
) {
    val zalColors = ZalTheme.colors
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, zalColors.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Appliance Load & Cost", style = MaterialTheme.typography.titleMedium)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !state.energyIsKilowatts,
                    onClick = { viewModel.setEnergyUnitKw(false) },
                    label = { Text("Watts (W)") },
                    modifier = Modifier.weight(1f),
                )
                FilterChip(
                    selected = state.energyIsKilowatts,
                    onClick = { viewModel.setEnergyUnitKw(true) },
                    label = { Text("Kilowatts (kW)") },
                    modifier = Modifier.weight(1f),
                )
            }

            SimpleNumericField(
                label = "Appliance Power",
                value = state.energyPower,
                onValueChange = { viewModel.updateEnergyPower(it) },
                unit = if (state.energyIsKilowatts) "kW" else "W",
                accentColor = zalColors.power,
                testTag = "energy_power_input",
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SimpleNumericField(
                    label = "Hours / Day",
                    value = state.energyHoursPerDay,
                    onValueChange = { viewModel.updateEnergyHours(it) },
                    unit = "h",
                    accentColor = zalColors.voltage,
                    testTag = "energy_hours_input",
                    modifier = Modifier.weight(1f),
                )
                SimpleNumericField(
                    label = "Days",
                    value = state.energyDays,
                    onValueChange = { viewModel.updateEnergyDays(it) },
                    unit = "d",
                    accentColor = zalColors.current,
                    testTag = "energy_days_input",
                    modifier = Modifier.weight(1f),
                )
            }

            SimpleNumericField(
                label = "Electricity Rate (per kWh / unit)",
                value = state.energyRate,
                onValueChange = { viewModel.updateEnergyRate(it) },
                unit = "/kWh",
                accentColor = zalColors.resistance,
                testTag = "energy_rate_input",
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun VoltageDropInputPanel(
    state: ZalUiState,
    viewModel: ZalViewModel,
) {
    val zalColors = ZalTheme.colors
    val wirePresets = listOf("1.5", "2.5", "4", "6", "10", "16", "25")
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, zalColors.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Conductor & Run Details", style = MaterialTheme.typography.titleMedium)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !state.dropThreePhase,
                    onClick = { viewModel.setDropThreePhase(false) },
                    label = { Text("1-Phase") },
                    modifier = Modifier.weight(1f),
                )
                FilterChip(
                    selected = state.dropThreePhase,
                    onClick = { viewModel.setDropThreePhase(true) },
                    label = { Text("3-Phase") },
                    modifier = Modifier.weight(1f),
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WireMaterial.entries.forEach { mat ->
                    FilterChip(
                        selected = state.dropMaterial == mat,
                        onClick = { viewModel.setDropMaterial(mat) },
                        label = { Text(mat.label, maxLines = 1) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SimpleNumericField(
                    label = "One-Way Length",
                    value = state.dropLength,
                    onValueChange = { viewModel.updateDropLength(it) },
                    unit = state.dropLengthUnit.label,
                    accentColor = zalColors.voltage,
                    testTag = "drop_length_input",
                    modifier = Modifier.weight(1f),
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 6.dp),
                ) {
                    LengthUnit.entries.forEach { u ->
                        FilterChip(
                            selected = state.dropLengthUnit == u,
                            onClick = { viewModel.setDropLengthUnit(u) },
                            label = { Text(u.label) },
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SimpleNumericField(
                    label = "Supply Voltage",
                    value = state.dropVoltage,
                    onValueChange = { viewModel.updateDropVoltage(it) },
                    unit = "V",
                    accentColor = zalColors.voltage,
                    testTag = "drop_voltage_input",
                    modifier = Modifier.weight(1f),
                )
                SimpleNumericField(
                    label = "Load Current",
                    value = state.dropCurrent,
                    onValueChange = { viewModel.updateDropCurrent(it) },
                    unit = "A",
                    accentColor = zalColors.current,
                    testTag = "drop_current_input",
                    modifier = Modifier.weight(1f),
                )
            }

            SimpleNumericField(
                label = "Wire Cross-Section (mm²)",
                value = state.dropWireSizeMm2,
                onValueChange = { viewModel.updateDropWireSize(it) },
                unit = "mm²",
                accentColor = zalColors.resistance,
                testTag = "drop_wire_input",
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                wirePresets.forEach { size ->
                    FilterChip(
                        selected = state.dropWireSizeMm2 == size,
                        onClick = { viewModel.updateDropWireSize(size) },
                        label = {
                            Text(
                                "${size}mm²",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            )
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun ResistorsInputPanel(
    state: ZalUiState,
    viewModel: ZalViewModel,
) {
    val zalColors = ZalTheme.colors
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, zalColors.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ResistorMode.entries.forEach { mode ->
                    FilterChip(
                        selected = state.resistorMode == mode,
                        onClick = { viewModel.setResistorMode(mode) },
                        label = { Text(mode.label) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("resistor_mode_${mode.name.lowercase()}"),
                    )
                }
            }

            ResistorDiagram(
                mode = state.resistorMode,
                count = state.resistorValues.size,
            )

            state.resistorValues.forEachIndexed { index, value ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SimpleNumericField(
                        label = "R${index + 1}",
                        value = value,
                        onValueChange = { viewModel.updateResistorValue(index, it) },
                        unit = "Ω",
                        accentColor = zalColors.resistance,
                        testTag = "resistor_input_$index",
                        modifier = Modifier.weight(1f),
                    )
                    if (state.resistorValues.size > 1) {
                        IconButton(
                            onClick = { viewModel.removeResistor(index) },
                            modifier = Modifier.testTag("remove_resistor_$index"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.RemoveCircleOutline,
                                contentDescription = "Remove resistor R${index + 1}",
                                tint = zalColors.danger,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }

            if (state.resistorValues.size < 8) {
                OutlinedButton(
                    onClick = { viewModel.addResistor() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_resistor_button"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Resistor")
                }
            }
        }
    }
}
