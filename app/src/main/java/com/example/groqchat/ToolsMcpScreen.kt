package com.example.groqchat

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * Dedicated Tools & MCP Connectors hub matching the Stitch tools_mcp_connectors design.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsMcpScreen(
    vm: ChatViewModel,
    onClose: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val s = vm.settings
    var mcpEdit by remember { mutableStateOf<McpEdit?>(null) }
    var toolEdit by remember { mutableStateOf<ToolEdit?>(null) }

    val connectedMcp = vm.mcpServers.count { it.usable }
    val activeCustomTools = vm.customTools.count { it.enabled }
    val schemaCount = vm.functionToolNames.size + connectedMcp

    Scaffold(
        containerColor = cs.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = cs.background),
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                title = {
                    Column {
                        LpuEyebrow("EXTENSIONS")
                        Text("Tools & MCP", style = MaterialTheme.typography.titleLarge)
                    }
                },
                actions = {
                    LpuPillButton(
                        text = "Add",
                        icon = Icons.Default.Add,
                        modifier = Modifier.padding(end = 12.dp),
                        onClick = { toolEdit = ToolEdit(-1, CustomTool(name = "", description = "")) },
                    )
                },
            )
        },
        bottomBar = {
            Surface(color = cs.surfaceContainerLow) {
                Column {
                    LpuDivider()
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "$schemaCount tools in schema",
                            style = LpuTextStyles.monoSm,
                            color = cs.onSurfaceVariant,
                        )
                        LpuOutlinedPillButton(
                            text = "Add MCP",
                            icon = Icons.Default.Hub,
                            onClick = { mcpEdit = McpEdit(-1, McpServer(label = ""), connector = false) },
                        )
                    }
                }
            }
        },
    ) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Global tool behavior controls
            LpuCard(modifier = Modifier.fillMaxWidth()) {
                LpuEyebrow("EXECUTION POLICY")
                Spacer(Modifier.height(8.dp))
                SwitchRow(
                    title = "Enable function tools",
                    desc = "Expose device, web, and custom tools to the active model.",
                    checked = s.tools,
                ) { vm.update(s.copy(tools = it)) }
                LpuDivider(Modifier.padding(vertical = 6.dp))
                SwitchRow(
                    title = "Client web tools",
                    desc = "Allow built-in web_search and fetch_url execution.",
                    checked = s.clientWebTools,
                ) { vm.update(s.copy(clientWebTools = it)) }
                LpuDivider(Modifier.padding(vertical = 6.dp))
                SwitchRow(
                    title = "Server web & code tools",
                    desc = "Enable Groq browser search and code execution on supported models.",
                    checked = s.browserSearch || s.codeExecution,
                ) { on -> vm.update(s.copy(browserSearch = on, codeExecution = on)) }
                LpuDivider(Modifier.padding(vertical = 6.dp))
                SwitchRow(
                    title = "Allow sensitive device tools",
                    desc = "Always confirm before sensitive device actions or external writes.",
                    checked = s.sensitiveTools,
                ) { vm.update(s.copy(sensitiveTools = it)) }
                Spacer(Modifier.height(10.dp))
                LpuEyebrow("TOOL CALLING MODE")
                Spacer(Modifier.height(6.dp))
                LpuSegmentedBar(
                    options = listOf("auto" to "Auto", "required" to "Required", "none" to "Off"),
                    selected = s.toolMode.takeIf { it in setOf("auto", "required", "none") } ?: "auto",
                    onSelect = { vm.update(s.copy(toolMode = it)) },
                )
            }

            // Remote MCP Servers
            LpuSectionHeader(
                eyebrow = "REMOTE MCP SERVERS",
                trailing = { LpuStatusPill(text = "$connectedMcp connected", active = connectedMcp > 0) },
            )

            if (vm.mcpServers.isEmpty()) {
                LpuCard(modifier = Modifier.fillMaxWidth(), containerColor = cs.surfaceContainerLow) {
                    Text(
                        "No remote MCP servers configured yet. Add an HTTPS MCP endpoint or Groq connector.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                }
            } else {
                vm.mcpServers.forEachIndexed { idx, srv ->
                    LpuCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        srv.label.ifBlank { "Unnamed MCP" },
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    LpuBadge(
                                        text = if (srv.isConnector) "CONNECTOR" else "HTTPS",
                                        accent = srv.usable,
                                    )
                                }
                                Text(
                                    srv.url.ifBlank { srv.connector },
                                    style = LpuTextStyles.telemetry,
                                    color = cs.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Switch(
                                checked = srv.enabled,
                                onCheckedChange = { vm.updateMcp(idx, srv.copy(enabled = it)) },
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                buildString {
                                    if (srv.approval) append("Approval required") else append("Auto-approve")
                                    if (srv.token.isNotBlank()) append(" · Auth token set")
                                },
                                style = LpuTextStyles.telemetry,
                                color = cs.onSurfaceVariant,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(
                                    onClick = { mcpEdit = McpEdit(idx, srv, connector = srv.isConnector) },
                                    modifier = Modifier.size(34.dp),
                                ) {
                                    Icon(Icons.Default.Edit, "Edit MCP", Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { vm.removeMcp(idx) },
                                    modifier = Modifier.size(34.dp),
                                ) {
                                    Icon(Icons.Default.Delete, "Delete MCP", Modifier.size(18.dp), tint = cs.error)
                                }
                            }
                        }
                    }
                }
            }

            // Custom Function Tools
            LpuSectionHeader(
                eyebrow = "CUSTOM FUNCTION TOOLS",
                trailing = { LpuBadge(text = "$activeCustomTools ACTIVE", accent = activeCustomTools > 0) },
            )

            if (vm.customTools.isEmpty()) {
                LpuCard(modifier = Modifier.fillMaxWidth(), containerColor = cs.surfaceContainerLow) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Default.Extension, null, tint = cs.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        Text(
                            "No custom function tools yet. Tap Add to create a webhook, static, or ask-me tool.",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                        )
                    }
                }
            } else {
                vm.customTools.forEachIndexed { idx, t ->
                    LpuCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        t.name,
                                        style = LpuTextStyles.monoSm,
                                        color = cs.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    LpuBadge(text = t.kind.uppercase(), accent = t.enabled)
                                }
                                if (t.description.isNotBlank()) {
                                    Text(
                                        t.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Switch(
                                checked = t.enabled,
                                onCheckedChange = { vm.updateTool(idx, t.copy(enabled = it)) },
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = { toolEdit = ToolEdit(idx, t) },
                                modifier = Modifier.size(34.dp),
                            ) {
                                Icon(Icons.Default.Edit, "Edit tool", Modifier.size(18.dp))
                            }
                            IconButton(
                                onClick = { vm.removeTool(idx) },
                                modifier = Modifier.size(34.dp),
                            ) {
                                Icon(Icons.Default.Delete, "Delete tool", Modifier.size(18.dp), tint = cs.error)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    mcpEdit?.let { ed ->
        McpDialog(
            edit = ed,
            onDismiss = { mcpEdit = null },
            onSave = { srv ->
                if (ed.index < 0) vm.addMcp(srv) else vm.updateMcp(ed.index, srv)
                mcpEdit = null
            },
        )
    }

    toolEdit?.let { ed ->
        val taken = vm.customTools.mapIndexedNotNull { i, t -> if (i == ed.index) null else t.name }
        ToolDialog(
            edit = ed,
            taken = taken,
            onDismiss = { toolEdit = null },
            onSave = { t ->
                if (ed.index < 0) vm.addTool(t) else vm.updateTool(ed.index, t)
                toolEdit = null
            },
        )
    }
}
