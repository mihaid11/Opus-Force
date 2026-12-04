package com.example.opusforcefrontend.ui.tasks

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.opusforcefrontend.data.api.ChainLink

@Composable
fun ChainView(links: List<ChainLink>) {
    if (links.isEmpty()) {
        Text("Task-ul nu a fost delegat inca")
        return
    }
    val root = links.minBy { it.depth }
    val children = links.groupBy { it.from_id }

    Column {
        ChainNode(root.from_id, root.from_email, 0, children)
    }
}

@Composable
private fun ChainNode(userId: Long, email: String, depth: Int, children: Map<Long, List<ChainLink>>) {
    Row(
        modifier = Modifier.padding(start = (depth * 24).dp, top = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (depth > 0) Text("└→ ", color = MaterialTheme.colorScheme.outline)
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (depth == 0) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.secondaryContainer
        ) {
            Text(email, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
        }
        Text(
            if (depth == 0) "  creator" else "  nivel $depth",
            style = MaterialTheme.typography.labelSmall
        )
    }
    children[userId]?.forEach { link ->
        ChainNode(link.to_id, link.to_email, depth + 1, children)
    }
}
