package com.upcpocket.app.core

import com.upcpocket.app.mcp.ReadOnlyTool
import com.upcpocket.app.mcp.ToolAccess
import com.upcpocket.app.mcp.ToolDefinition
import com.upcpocket.app.mcp.ToolError
import com.upcpocket.app.mcp.ToolNetworkScope
import com.upcpocket.app.mcp.ToolResult
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** No local equivalent of the private grades.read adapter. Do not resolve accounts or start a sync. */
internal object GradesAssistantPlaceholder : ReadOnlyTool {
    override val definition = ToolDefinition(
        "grades.read",
        buildJsonObject {
            put("type", "object")
            put("properties", buildJsonObject {})
            put("additionalProperties", false)
        },
        ToolAccess.PUBLIC, ToolNetworkScope.OFFLINE_LOCAL, 1000,
    )

    override suspend fun execute(arguments: JsonObject): ToolResult<JsonObject> =
        ToolResult.Unavailable(ToolError.ACCESS_DENIED)
}
