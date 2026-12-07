package com.example.quickbillmate.ui.changelog

/** 单个版本的升级说明条目：important 为重要功能/修复，others 为一般优化。 */
data class VersionChange(
    val versionCode: Int,
    val versionName: String,
    val title: String,
    val important: List<String> = emptyList(),
    val others: List<String> = emptyList(),
)

/**
 * 应用内升级说明注册表：每个发布版本维护一条，随 APK 分发，不联网。
 */
object VersionChangelog {

    /** 全部已发布版本说明，按 versionCode 降序维护。 */
    val entries: List<VersionChange> = listOf(
        VersionChange(
            versionCode = 9,
            versionName = "1.2.4",
            title = "v1.2.4 主要更新",
            important = listOf(
                "优化：商品数量支持输入一位小数（如 1.5、-1.5），适配散装/按重量或长度开单与退货场景",
            ),
            others = listOf(
                "优化：单据图片、详情页与报表统一按整数省略 .0、小数保留一位展示，加减步进按钮保持 ±1 且避免小数误差",
            ),
        ),
        VersionChange(
            versionCode = 8,
            versionName = "1.2.3",
            title = "v1.2.3 主要更新",
            important = listOf(
                "新增：单据图片里的退货商品单独分区——表尾一行「退货」标题把退货和正常销售分开，退货行整行红字",
                "优化：单据图片的「应退金额」用红字显示，数值与中文大写都按应退金额给出",
            ),
            others = listOf(
                "优化：预置单位的「代」改为「袋」；以前自建的「袋」并入内置单位，下拉不再重复",
                "优化：商品库与历史单据里的单位「代」自动订正为「袋」",
            ),
        ),
        VersionChange(
            versionCode = 7,
            versionName = "1.2.2",
            title = "v1.2.2 主要更新",
            important = listOf(
                "新增：单据商品行可排序——长按排序图标开始拖拽（卡片会高亮并震动），或点序号直接改顺序",
                "新增：商品数量支持负数（如 -2），用于开退货单；金额与应收自动按负数计算",
            ),
            others = listOf(
                "优化：数量直接输入“-”或连续点减号跨过 0 即可开退货单，输入框不再放“±”按钮",
                "优化：退货单显示“应退金额”，数值按绝对值给出、中文大写也不再写“负”（“应退”已表达负号）",
                "优化：退货单的金额与“应退金额”用醒目颜色显示",
                "优化：删除商品行增加二次确认，避免误触",
            ),
        ),
        VersionChange(
            versionCode = 6,
            versionName = "1.2.1",
            title = "v1.2.1 主要更新",
            important = listOf(
                "优化：复制单据/商品/客户改为进入新建界面并预填内容，修改后再保存",
                "新增：新建单据的单据日期支持一键设为今天",
            ),
        ),
        VersionChange(
            versionCode = 5,
            versionName = "1.2.0",
            title = "v1.2.0 主要更新",
            important = listOf(
                "新增：首页数据报表——按时间、客户、商品统计单据与金额",
                "新增：设置页数据导入导出——单据、商品、客户、默认信息可备份与迁移",
                "新增：广告文案支持多行输入与长文本粘贴，可实时预览单据页脚效果",
                "新增：首次安装引导页，引导填写默认信息",
                "新增：升级更新说明——升级后弹窗展示新功能，设置-关于可回看历史版本",
                "修复：软键盘弹出时弹窗不再被顶出屏幕，底部输入更顺手",
            ),
            others = listOf(
                "优化：预置单位弹窗支持即时保存，删除需二次确认",
                "优化：引导页按钮层级调整，突出主操作入口",
            ),
        ),
    )

    /**
     * 需要展示的条目：versionCode 落在 `(lastSeen, current]` 区间内，最新在前。
     */
    fun entriesFor(
        lastSeen: Int,
        current: Int,
        all: List<VersionChange> = entries,
    ): List<VersionChange> =
        all.filter { it.versionCode in (lastSeen + 1)..current }
            .sortedByDescending { it.versionCode }

    /**
     * 最终展示分段：优先注册表条目；区间内无条目但确实升级过时，给出通用说明兜底。
     */
    fun sectionsFor(
        lastSeen: Int,
        current: Int,
        currentVersionName: String,
        all: List<VersionChange> = entries,
    ): List<VersionChange> {
        val matched = entriesFor(lastSeen, current, all)
        if (matched.isNotEmpty()) return matched
        return if (lastSeen < current && current > 0) {
            listOf(
                VersionChange(
                    versionCode = current,
                    versionName = currentVersionName,
                    title = "已更新至 v${currentVersionName.ifBlank { "新版本" }}",
                )
            )
        } else {
            emptyList()
        }
    }
}
