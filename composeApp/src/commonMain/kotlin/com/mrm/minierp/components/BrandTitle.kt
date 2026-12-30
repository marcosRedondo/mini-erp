package com.mrm.minierp.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import minierp.composeapp.generated.resources.Res
import minierp.composeapp.generated.resources.mini_erp_symbol
import org.jetbrains.compose.resources.painterResource

@Composable
fun BrandTitle(
    showBadge: Boolean = false,
    content: @Composable () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showBadge) {
            Surface(
                modifier = Modifier.size(34.dp),
                shape = RoundedCornerShape(8.dp),
                color = Color.White,
                border = BorderStroke(0.5.dp, Color.Black.copy(alpha = 0.08f))
            ) {
                Image(
                    painter = painterResource(Res.drawable.mini_erp_symbol),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().padding(3.dp)
                )
            }
        } else {
            Image(
                painter = painterResource(Res.drawable.mini_erp_symbol),
                contentDescription = null,
                modifier = Modifier.size(34.dp)
            )
        }
        content()
    }
}
