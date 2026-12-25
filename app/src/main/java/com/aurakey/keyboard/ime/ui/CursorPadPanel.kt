package com.aurakey.keyboard.ime.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aurakey.keyboard.ui.theme.KeyboardThemePalette

enum class CursorAction {
    LEFT, RIGHT, UP, DOWN, HOME, END, SELECT_ALL, COPY, CUT, PASTE, BACKSPACE
}

@Composable
fun CursorPadPanel(
    palette: KeyboardThemePalette,
    heightDp: Int,
    onAction: (CursorAction) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp.dp)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Text Editing & Cursor Control",
                color = palette.keyText,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "ABC",
                color = palette.keyText,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.specialKeyBackground)
                    .clickable { onClose() }
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1.3f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PadButton("⇤ Start", palette, Modifier.weight(1f)) { onAction(CursorAction.HOME) }
                    PadButton("↑", palette, Modifier.weight(1f), isAccent = true) { onAction(CursorAction.UP) }
                    PadButton("End ⇥", palette, Modifier.weight(1f)) { onAction(CursorAction.END) }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PadButton("←", palette, Modifier.weight(1f), isAccent = true) { onAction(CursorAction.LEFT) }
                    PadButton("↓", palette, Modifier.weight(1f), isAccent = true) { onAction(CursorAction.DOWN) }
                    PadButton("→", palette, Modifier.weight(1f), isAccent = true) { onAction(CursorAction.RIGHT) }
                }
            }

            Column(
                modifier = Modifier
                    .weight(0.9f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PadButton("Select All", palette, Modifier.weight(1f)) { onAction(CursorAction.SELECT_ALL) }
                    PadButton("Copy", palette, Modifier.weight(1f)) { onAction(CursorAction.COPY) }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PadButton("Cut", palette, Modifier.weight(1f)) { onAction(CursorAction.CUT) }
                    PadButton("Paste", palette, Modifier.weight(1f)) { onAction(CursorAction.PASTE) }
                }
            }
        }
    }
}

@Composable
private fun PadButton(
    label: String,
    palette: KeyboardThemePalette,
    modifier: Modifier = Modifier,
    isAccent: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isAccent) palette.accentSoft else palette.keyBackground)
            .border(
                width = 0.8.dp,
                color = if (isAccent) palette.accent else palette.keyBorder,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isAccent) palette.accent else palette.keyText,
            fontSize = if (label.length == 1) 18.sp else 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
