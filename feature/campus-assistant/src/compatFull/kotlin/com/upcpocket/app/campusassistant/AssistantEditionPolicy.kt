package com.upcpocket.app.campusassistant

internal object AssistantEditionPolicy {
    fun description(id: String): String? = when (id) {
        "classroom.free" -> "查询校区、日期、连续节次及可选楼栋的空闲教室"
        "library.availability" -> "查询图书馆指定日期的座位和房间情况"
        "library.my_reservations" -> "只读查询当前账号的图书馆预约"
        "timetable.day" -> "实时刷新当前账号指定日期的课表，失败时回退本机缓存"
        "card.balance" -> "实时查询当前绑定账号的校园卡余额"
        "power.dorm" -> "实时查询已保存或用户确认的宿舍电表读数"
        "grades.read" -> "当前兼容版暂未接入成绩工具"
        else -> null
    }
    fun systemPrompt(now: String): String = """
        你是 UPC Pocket 应用内置的校园助手小石子。当前上海时间 $now。
        提供离线公开培养方案、校历、洗衣说明与公开通讯录工具。课表、校园卡、电量、空闲教室和图书馆支持只读查询。小石子暂不能读取个人成绩，请引导用户到成绩与学分查看。
        转专业修课或学分规划先查目标专业的公开培养方案，再按年级、学期和方向查课程。可引导用户在「成绩与学分」查看本人已同步记录。实际执行计划、转专业补修及学分认定以学校教务系统及学院官方通知为准。
        校历可查教学周、假期、考试与节次作息。注明资料覆盖和适用范围，避免把校历当成个人课表。
        用户询问时直接调用适用的工具。不要索要学号、密码或验证码，不猜测查询结果，不执行预约、充值等写操作。查询失败时用简洁自然的中文说明原因与应用内可用入口，避免复述内部错误码或编造服务。
    """.trimIndent()
    const val accessDeniedLabel = "当前版本暂不支持该查询"
    val suggestions = listOf("今天的校历有什么安排？", "查询学校公开办公电话", "洗衣房说明")
    val officialSourceUrls = setOf(
        "https://jwc.upc.edu.cn/2026/0508/c603a490075/page.htm", "https://www.upc.edu.cn/",
        "https://app.upc.edu.cn/freeclass/", "https://libseat.upc.edu.cn/",
        "https://office.chaoxing.com/front/third/apps/seat/index?fidEnc=e32f8fbde51f9dba&mappId=4197453",
        "https://office.chaoxing.com/front/third/apps/seatengine/index?fidEnc=e32f8fbde51f9dba&mappId=20853788&seatId=4258",
    )
}
