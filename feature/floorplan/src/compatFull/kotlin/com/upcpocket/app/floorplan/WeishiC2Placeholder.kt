package com.upcpocket.app.floorplan

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.upcpocket.app.ui.components.CampusAlertDialog
import com.upcpocket.app.ui.components.CampusFilterChip
import com.upcpocket.app.ui.components.CampusTextButton

/**
 * 上游 C2 矢量图未公开。取得可用图纸并支持描边图层后再接入目录与搜索。
 * 不向 FloorPlanCatalog 注册虚构楼层，也不改变目前选中的卓越楼图面。
 */
@Composable
internal fun WeishiC2Placeholder() {
    var showNotice by rememberSaveable { mutableStateOf(false) }
    CampusFilterChip(
        selected = false,
        onClick = { showNotice = true },
        label = { Text("惟实楼 C2") },
    )
    if (showNotice) {
        CampusAlertDialog(
            onDismissRequest = { showNotice = false },
            title = { Text("惟实楼 C2 暂不可用") },
            text = { Text("兼容版暂未收录惟实楼的楼层图，无法查找这里的房号。卓越楼 A、B 栋仍可正常查看。") },
            confirmButton = { CampusTextButton(onClick = { showNotice = false }) { Text("知道了") } },
        )
    }
}
