package com.upcpocket.app.core

import com.upcpocket.app.mcp.ToolAccess
import com.upcpocket.app.mcp.ToolError
import com.upcpocket.app.mcp.ToolNetworkScope
import com.upcpocket.app.mcp.ToolResult
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Test

class GradesAssistantPlaceholderTest {
    @Test fun refusesEvenWithArgumentsWithoutRequiringAccountOrNetwork() = runBlocking {
        val tool = GradesAssistantPlaceholder
        assertEquals("grades.read", tool.definition.id)
        assertEquals(ToolAccess.PUBLIC, tool.definition.access)
        assertEquals(ToolNetworkScope.OFFLINE_LOCAL, tool.definition.networkScope)
        val denied = ToolResult.Unavailable(ToolError.ACCESS_DENIED)
        assertEquals(denied, tool.execute(buildJsonObject {}))
        assertEquals(denied, tool.execute(buildJsonObject { put("semester", "3") }))
    }
}
