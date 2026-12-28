package com.metrolist.desktop.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.desktop_donation_qris
import com.metrolist.shared.generated.resources.masgel_donation_heading
import com.metrolist.shared.generated.resources.masgel_donation_qris
import com.metrolist.shared.generated.resources.masgel_donation_scan
import com.metrolist.shared.generated.resources.masgel_donation_voluntary
import com.metrolist.shared.generated.resources.masgel_donation_done
import com.metrolist.shared.generated.resources.masgel_donation_thanks
import com.metrolist.shared.generated.resources.masgel_donation_thanks_message
import com.metrolist.shared.generated.resources.masgel_donation_reminder_later
import com.metrolist.shared.generated.resources.close
import com.metrolist.shared.ui.components.AlertDialog
import com.metrolist.shared.ui.components.PopupVisibility
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

internal object MasGelDonationState {
    var visible by mutableStateOf(true)
        private set
    var thanked by mutableStateOf(false)
        private set

    fun open() { thanked = false; visible = true }
    fun thanks() { thanked = true }
    fun dismiss() { visible = false; thanked = false }
}

@Composable
fun MasGelDonationPrompt() {
    PopupVisibility(visible = MasGelDonationState.visible) {
        AlertDialog(
            onDismissRequest = MasGelDonationState::dismiss,
            title = {
                Text(stringResource(if (MasGelDonationState.thanked) Res.string.masgel_donation_thanks else Res.string.masgel_donation_heading))
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (MasGelDonationState.thanked) {
                        Text(stringResource(Res.string.masgel_donation_thanks_message))
                    } else {
                        Image(
                            painter = painterResource(Res.drawable.desktop_donation_qris),
                            contentDescription = stringResource(Res.string.masgel_donation_qris),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp)
                                .background(Color.White, RoundedCornerShape(16.dp)).padding(8.dp),
                        )
                        Text(stringResource(Res.string.masgel_donation_scan), style = MaterialTheme.typography.bodyMedium)
                        Text(stringResource(Res.string.masgel_donation_voluntary), style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (MasGelDonationState.thanked) MasGelDonationState.dismiss() else MasGelDonationState.thanks()
                }) {
                    Text(stringResource(if (MasGelDonationState.thanked) Res.string.close else Res.string.masgel_donation_done))
                }
            },
            dismissButton = {
                if (!MasGelDonationState.thanked) {
                    TextButton(onClick = MasGelDonationState::dismiss) {
                        Text(stringResource(Res.string.masgel_donation_reminder_later))
                    }
                }
            },
        )
    }
}
