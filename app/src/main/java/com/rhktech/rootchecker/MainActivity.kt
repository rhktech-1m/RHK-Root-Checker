package com.rhktech.rootchecker

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DarkPalette = darkColorScheme(
    primary = Color(0xFF10B981),       // Neon Emerald
    secondary = Color(0xFF38BDF8),     // Cyber Blue
    background = Color(0xFF0B1120),    // Deep Slate
    surface = Color(0xFF111827),       // Card Slate
    surfaceVariant = Color(0xFF1F2937),
    onPrimary = Color.Black,
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF1F5F9),
    error = Color(0xFFEF4444)
)

private val LightPalette = lightColorScheme(
    primary = Color(0xFF059669),       // Clean Emerald
    secondary = Color(0xFF0284C7),     // Crisp Sky Blue
    background = Color(0xFFF4F7FA),    // Soft Ice Gray
    surface = Color.White,
    surfaceVariant = Color(0xFFE2E8F0),
    onPrimary = Color.White,
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A),
    error = Color(0xFFDC2626)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var isDarkMode by remember { mutableStateOf(true) }
            MaterialTheme(colorScheme = if (isDarkMode) DarkPalette else LightPalette) {
                RhkRootCheckerApp(
                    isDarkMode = isDarkMode,
                    onToggleTheme = { isDarkMode = !isDarkMode }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RhkRootCheckerApp(isDarkMode: Boolean, onToggleTheme: () -> Unit) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("VERIFY ROOT", "BUSYBOX", "MORE TOOLS")

    var rootReport by remember { mutableStateOf<RootReport?>(null) }
    var busyBoxReport by remember { mutableStateOf<BusyBoxReport?>(null) }
    var toolsReport by remember { mutableStateOf<ToolsReport?>(null) }

    val youtubeUrl = "https://www.youtube.com/@rhk_tech"

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                MaterialTheme.colorScheme.primary,
                                                MaterialTheme.colorScheme.secondary
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "R",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    "RHK Tech",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                )
                                Text(
                                    "Root Checker Pro",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(youtubeUrl))
                            context.startActivity(intent)
                        }) {
                            Icon(
                                Icons.Rounded.PlayCircle,
                                contentDescription = "RHK Tech YouTube",
                                tint = Color(0xFFFF0000)
                            )
                        }
                        IconButton(onClick = onToggleTheme) {
                            Icon(
                                if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "Switch Theme"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )

                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = {
                                Text(
                                    title,
                                    fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.sp
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (selectedTab) {
                0 -> VerifyRootTab(
                    report = rootReport,
                    onVerify = { rootReport = RootUtils.checkRoot(context) },
                    youtubeUrl = youtubeUrl
                )
                1 -> BusyBoxTab(
                    report = busyBoxReport,
                    onVerify = { busyBoxReport = RootUtils.checkBusyBox() }
                )
                2 -> MoreToolsTab(
                    report = toolsReport,
                    onRefresh = { toolsReport = RootUtils.checkTools() },
                    youtubeUrl = youtubeUrl
                )
            }
        }
    }
}

@Composable
fun VerifyRootTab(report: RootReport?, onVerify: () -> Unit, youtubeUrl: String) {
    val context = LocalContext.current
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ElevatedCard(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val statusColor = when {
                        report == null -> MaterialTheme.colorScheme.secondary
                        report.isRooted -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.error
                    }

                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(statusColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                report == null -> Icons.Rounded.Security
                                report.isRooted -> Icons.Rounded.VerifiedUser
                                else -> Icons.Rounded.GppBad
                            },
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = when {
                            report == null -> "Ready to Verify Root"
                            report.isRooted -> "Root Access Detected!"
                            else -> "Sorry! Device is Not Rooted"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = statusColor
                    )

                    if (report != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "${report.deviceModel} • ${report.androidVersion}",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = onVerify,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("VERIFY ROOT", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (report != null) {
            item {
                InfoSectionCard(
                    title = "Superuser Application Status",
                    content = if (report.suAppsFound.isEmpty())
                        "No known root manager app (Magisk / KernelSU / SuperSU) found."
                    else
                        report.suAppsFound.joinToString("\n") { "• $it" }
                )
            }

            item {
                InfoSectionCard(
                    title = "User Account Status (id)",
                    content = report.rootUserStatus,
                    isMono = true
                )
            }

            item {
                Text(
                    "System Binary Locations",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(report.suChecks) { check ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (check.exists) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (check.exists) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                            contentDescription = null,
                            tint = if (check.exists) MaterialTheme.colorScheme.primary else Color.Gray,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(check.path, fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text(check.detail, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                        }
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(youtubeUrl))
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(0xFFFF0000))
                Spacer(Modifier.width(6.dp))
                Text("Subscribe to RHK Tech on YouTube")
            }
        }
    }
}

@Composable
fun BusyBoxTab(report: BusyBoxReport?, onVerify: () -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ElevatedCard(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Rounded.Build,
                        contentDescription = null,
                        tint = if (report?.isInstalled == true) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = when {
                            report == null -> "Check BusyBox Installation"
                            report.isInstalled -> "BusyBox is Installed!"
                            else -> "BusyBox Not Found"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onVerify,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("VERIFY BUSYBOX", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (report != null) {
            item { InfoSectionCard("BusyBox Location", report.location, isMono = true) }
            item { InfoSectionCard("BusyBox Version", report.version, isMono = true) }
            item { InfoSectionCard("System Environment PATH", report.systemPath, isMono = true) }
        }
    }
}

@Composable
fun MoreToolsTab(report: ToolsReport?, onRefresh: () -> Unit, youtubeUrl: String) {
    val context = LocalContext.current
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(
                onClick = onRefresh,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("RUN SYSTEM DIAGNOSTICS", fontWeight = FontWeight.Bold)
            }
        }

        AnimatedVisibility(visible = report != null) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                report?.let {
                    InfoSectionCard("SELinux Status", it.selinuxStatus, isMono = true)
                    InfoSectionCard("ADB Shell User Status", it.adbStatus)
                    InfoSectionCard("Build Tags", it.buildTags, isMono = true)
                    InfoSectionCard("System Environment PATH", it.systemPath, isMono = true)
                }
            }
        }

        item {
            InfoSectionCard(
                title = "About RHK Tech Root Checker",
                content = "Premium dual-theme Root Checker built for RHK Tech.\nChannel: youtube.com/@rhk_tech"
            )
        }

        item {
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(youtubeUrl))
                    context.startActivity(intent)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF0000)),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text("Visit RHK Tech YouTube", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun InfoSectionCard(title: String, content: String, isMono: Boolean = false) {
    ElevatedCard(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(6.dp))
            Text(
                content,
                fontSize = 12.sp,
                fontFamily = if (isMono) FontFamily.Monospace else FontFamily.Default
            )
        }
    }
}