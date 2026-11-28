package id.quranova.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import id.quranova.app.ui.theme.Q

data class NavItem(val key: String, val label: String, val icon: ImageVector)

/** A pointed mihrab arch, drawn for QURANOVA. Not a letter in a box. */
@Composable
fun QMark(size: Int = 20, tint: androidx.compose.ui.graphics.Color = Q.ink) {
    Canvas(Modifier.size(size.dp)) {
        val w = this.size.width
        val h = this.size.height
        val sw = h * 0.085f
        val path = Path().apply {
            moveTo(w * 0.18f, h * 0.96f)
            lineTo(w * 0.18f, h * 0.46f)
            cubicTo(w * 0.18f, h * 0.16f, w * 0.34f, h * 0.03f, w * 0.5f, h * 0.03f)
            cubicTo(w * 0.66f, h * 0.03f, w * 0.82f, h * 0.16f, w * 0.82f, h * 0.46f)
            lineTo(w * 0.82f, h * 0.96f)
        }
        drawPath(path, color = tint, style = Stroke(width = sw, cap = StrokeCap.Round))
        drawLine(
            color = tint,
            start = androidx.compose.ui.geometry.Offset(w * 0.06f, h * 0.96f),
            end = androidx.compose.ui.geometry.Offset(w * 0.94f, h * 0.96f),
            strokeWidth = sw,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun QTopBar(
    subtitle: String,
    onMenu: () -> Unit,
    onSubtitleClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        QMark(20)
        Spacer(Modifier.width(10.dp))
        Column(
            Modifier
                .weight(1f)
                .then(if (onSubtitleClick != null) Modifier.clickable { onSubtitleClick() } else Modifier),
        ) {
            Text("QURANOVA", fontSize = 13.sp, lineHeight = 16.sp, color = Q.text)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(subtitle, fontSize = 11.sp, lineHeight = 14.sp, color = Q.muted, maxLines = 1)
                if (onSubtitleClick != null) {
                    Spacer(Modifier.width(4.dp))
                    Text("▾", fontSize = 11.sp, lineHeight = 14.sp, color = Q.ink)
                }
            }
        }
        IconButton(onClick = onMenu, modifier = Modifier.size(44.dp)) {
            Icon(Icons.Outlined.Menu, contentDescription = "Buka menu", tint = Q.ink, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun QBottomBar(items: List<NavItem>, selectedKey: String, onSelect: (NavItem) -> Unit) {
    Column(Modifier.fillMaxWidth().background(Q.surface)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Q.rule))
        Row(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().height(58.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { item ->
                val selected = item.key == selectedKey
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clickable { onSelect(item) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .background(if (selected) Q.raised else Q.surface, RoundedCornerShape(6.dp))
                            .padding(horizontal = 12.dp, vertical = 3.dp),
                    ) {
                        Icon(
                            item.icon,
                            contentDescription = null,
                            tint = if (selected) Q.ink else Q.muted,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        item.label,
                        fontSize = 11.sp,
                        color = if (selected) Q.ink else Q.muted,
                    )
                }
            }
        }
    }
}

@Composable
fun QMenuSheet(
    visible: Boolean,
    onClose: () -> Unit,
    userName: String,
    userMeta: String,
    contextLine: String,
    navItems: List<NavItem>,
    selectedKey: String,
    onSelect: (NavItem) -> Unit,
    roles: List<String>,
    currentRole: String,
    onRoleSelected: (String) -> Unit,
    onSignOut: () -> Unit,
    extraTitle: String = "Akses cepat",
    extraItems: List<NavItem> = emptyList(),
    onExtraSelect: (NavItem) -> Unit = {},
    footerAction: Pair<String, () -> Unit>? = null,
) {
    if (!visible) return
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Surface(Modifier.fillMaxSize(), color = Q.ground) {
            Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Row(Modifier.fillMaxWidth().height(52.dp), verticalAlignment = Alignment.CenterVertically) {
                    QMark(20)
                    Spacer(Modifier.width(10.dp))
                    Text("QURANOVA", fontSize = 20.sp, color = Q.text, modifier = Modifier.weight(1f))
                    IconButton(onClick = onClose, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Outlined.Close, contentDescription = "Tutup menu", tint = Q.ink, modifier = Modifier.size(20.dp))
                    }
                }
                Text(
                    contextLine,
                    fontSize = 13.sp,
                    color = Q.muted,
                    modifier = Modifier.padding(bottom = 16.dp),
                )
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(Q.surface, RoundedCornerShape(8.dp))
                        .padding(14.dp),
                ) {
                    Text(userName, fontSize = 16.sp, color = Q.text)
                    Spacer(Modifier.height(2.dp))
                    Text(userMeta, fontSize = 12.sp, color = Q.muted)
                }
                Spacer(Modifier.height(20.dp))
                navItems.forEach { item ->
                    MenuRow(
                        label = item.label,
                        selected = item.key == selectedKey,
                        icon = item.icon,
                        onClick = { onSelect(item); onClose() },
                    )
                }
                if (extraItems.isNotEmpty()) {
                    Spacer(Modifier.height(20.dp))
                    Text(extraTitle, fontSize = 12.sp, color = Q.muted, modifier = Modifier.padding(bottom = 6.dp))
                    extraItems.forEach { item ->
                        MenuRow(
                            label = item.label,
                            selected = false,
                            icon = item.icon,
                            onClick = { onExtraSelect(item); onClose() },
                        )
                    }
                }
                if (footerAction != null) {
                    Spacer(Modifier.height(20.dp))
                    MenuRow(
                        label = footerAction.first,
                        selected = false,
                        icon = null,
                        onClick = { onClose(); footerAction.second() },
                    )
                }
                Spacer(Modifier.height(24.dp))
                Text("Peran demo", fontSize = 12.sp, color = Q.muted, modifier = Modifier.padding(bottom = 6.dp))
                roles.forEach { role ->
                    MenuRow(
                        label = role,
                        selected = role == currentRole,
                        icon = null,
                        onClick = { onRoleSelected(role); onClose() },
                    )
                }
                Spacer(Modifier.height(24.dp))
                Text(
                    "Keluar",
                    fontSize = 14.sp,
                    color = Q.negative,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clickable { onSignOut() }
                        .padding(vertical = 12.dp),
                )
                Spacer(Modifier.height(12.dp))
                Text("Prototipe UI · data contoh", fontSize = 12.sp, color = Q.faint)
            }
        }
    }
}

@Composable
private fun MenuRow(label: String, selected: Boolean, icon: ImageVector?, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(if (selected) Q.raised else Q.ground, RoundedCornerShape(6.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = if (selected) Q.ink else Q.muted, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(12.dp))
        }
        Text(
            label,
            fontSize = 15.sp,
            color = if (selected) Q.ink else Q.muted,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Icon(Icons.Outlined.Check, contentDescription = null, tint = Q.ink, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
fun PageHead(title: String, subline: String? = null) {
    Column(Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 4.dp)) {
        Text(title, fontSize = 22.sp, lineHeight = 28.sp, color = Q.text)
        if (subline != null) {
            Spacer(Modifier.height(4.dp))
            Text(subline, fontSize = 13.sp, lineHeight = 18.sp, color = Q.muted)
        }
    }
}

@Composable
fun SectionHead(title: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, fontSize = 16.sp, lineHeight = 22.sp, color = Q.text, modifier = Modifier.weight(1f))
        if (action != null && onAction != null) {
            Text(action, fontSize = 13.sp, color = Q.ink, modifier = Modifier.clickable { onAction() })
        }
    }
}

@Composable
fun DividerLine() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(Q.rule))
}
