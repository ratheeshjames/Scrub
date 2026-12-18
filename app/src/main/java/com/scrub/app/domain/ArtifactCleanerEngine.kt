package com.scrub.app.domain

import androidx.annotation.StringRes
import com.example.R
import com.scrub.app.ui.components.CustomScrubRule
import com.scrub.app.ui.screens.ArtifactType

enum class RuleGroupId(
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    val category: ArtifactType
) {
    GroundingCitations(
        titleRes = R.string.rule_group_citations_title,
        descriptionRes = R.string.rule_group_citations_desc,
        category = ArtifactType.Citation
    ),
    HtmlSpanArtifacts(
        titleRes = R.string.rule_group_html_title,
        descriptionRes = R.string.rule_group_html_desc,
        category = ArtifactType.Html
    ),
    DebugToolLeaks(
        titleRes = R.string.rule_group_debug_title,
        descriptionRes = R.string.rule_group_debug_desc,
        category = ArtifactType.Json
    ),
    MarkdownGlitches(
        titleRes = R.string.rule_group_markdown_title,
        descriptionRes = R.string.rule_group_markdown_desc,
        category = ArtifactType.Markdown
    )
}

data class RuleGroup(
    val id: RuleGroupId,
    val isEnabled: Boolean = true
)

data class CleanResult(
    val originalText: String,
    val cleanedText: String,
    val removedCount: Int,
    val breakdownByCategory: Map<ArtifactType, Int>
) {
    val primaryArtifact: ArtifactType
        get() = breakdownByCategory
            .maxByOrNull { it.value }
            ?.takeIf { it.value > 0 }
            ?.key
            ?: ArtifactType.Markdown
}

class ArtifactCleanerEngine {

    fun clean(
        input: String,
        enabledGroups: Set<RuleGroupId> = RuleGroupId.entries.toSet(),
        customRules: List<CustomScrubRule> = emptyList()
    ): CleanResult {
        var working = input
        val breakdown = linkedMapOf(
            ArtifactType.Citation to 0,
            ArtifactType.Html to 0,
            ArtifactType.Json to 0,
            ArtifactType.Markdown to 0
        )

        fun applyPattern(regex: Regex, category: ArtifactType, replacement: String = "") {
            val count = regex.findAll(working).count()
            if (count > 0) {
                breakdown[category] = (breakdown[category] ?: 0) + count
                working = regex.replace(working, replacement)
            }
        }

        if (RuleGroupId.DebugToolLeaks in enabledGroups) {
            // Fenced or standalone JSON query/debug/trace payloads
            applyPattern(
                Regex(
                    """```json\s*\{\s*"(?:queries|debug|trace|metadata|citations)"[\s\S]*?\}\s*```""",
                    RegexOption.IGNORE_CASE
                ),
                ArtifactType.Json
            )
            applyPattern(
                Regex(
                    """\{\s*"(?:queries|debug|trace|metadata|citations)"\s*:\s*(?:\[[\s\S]*?\]|\{[\s\S]*?\}|"[^"]*"|\d+|true|false|null)[\s\S]*?\}""",
                    RegexOption.IGNORE_CASE
                ),
                ArtifactType.Json
            )
            // Internal monologue lines starting with "Wait, let me double-check"
            applyPattern(
                Regex("""(?im)^[ \t]*Wait,\s*let me double-check[^\n]*(?:\n|$)"""),
                ArtifactType.Json
            )
        }

        if (RuleGroupId.GroundingCitations in enabledGroups) {
            // [cite_start], [cite_end], inline numeric citations [1], [2][3], [1, 2], and bracketed sources
            applyPattern(
                Regex("""\[(?:cite_start|cite_end|citation:\d+|\d+(?:\s*,\s*\d+)*)]|【[^】]*】""", RegexOption.IGNORE_CASE),
                ArtifactType.Citation
            )
            // source_id and chunk_index key/value snippets
            applyPattern(
                Regex(
                    """(?:,?\s*"?(?:source_id|chunk_index)"?\s*[:=]\s*(?:"[^"]*"|\d+))""",
                    RegexOption.IGNORE_CASE
                ),
                ArtifactType.Citation
            )
        }

        if (RuleGroupId.HtmlSpanArtifacts in enabledGroups) {
            // Non-breaking space entities
            applyPattern(Regex("""&nbsp;""", RegexOption.IGNORE_CASE), ArtifactType.Html, " ")
            // Standard inline HTML spans and breaks
            applyPattern(
                Regex("""</?(?:span|div|p|br|font|sup|sub|mark|em|strong|b|i|a)\b[^>]*/?>""", RegexOption.IGNORE_CASE),
                ArtifactType.Html
            )
            // Unclosed or paired XML/UI tags such as <thought>, <tool_call>, <FollowUp>, <Image ...>
            applyPattern(
                Regex("""</?(?:thought|tool_call|tool_response|FollowUp|Image|Artifact|Citation|Search)\b[^>]*/?>""", RegexOption.IGNORE_CASE),
                ArtifactType.Html
            )
        }

        // Apply user-defined custom literal or regex rules
        customRules.forEach { rule ->
            val regex = if (rule.isRegex) {
                runCatching { Regex(rule.pattern) }.getOrNull()
            } else {
                Regex(Regex.escape(rule.pattern))
            }
            if (regex != null) {
                applyPattern(regex, rule.category)
            }
        }

        if (RuleGroupId.MarkdownGlitches in enabledGroups) {
            // Broken standalone Markdown tokens left behind after stripping tags
            val danglingMdRegex = Regex("""(?<=^|\s)(?:\*{1,3}|_{1,3}|#{1,6})(?=\s|$)|```[a-zA-Z]*""")
            val danglingHits = danglingMdRegex.findAll(working).count()
            if (danglingHits > 0) {
                breakdown[ArtifactType.Markdown] = (breakdown[ArtifactType.Markdown] ?: 0) + danglingHits
                working = danglingMdRegex.replace(working, "")
            }

            // Trailing spaces before line breaks
            val trailingSpaceRegex = Regex("""(?m)[ \t]+$""")
            val trailingHits = trailingSpaceRegex.findAll(working).count()
            if (trailingHits > 0) {
                breakdown[ArtifactType.Markdown] = (breakdown[ArtifactType.Markdown] ?: 0) + trailingHits
                working = trailingSpaceRegex.replace(working, "")
            }

            // Triple+ blank lines collapsed to double newline
            val blankLinesRegex = Regex("""\n{3,}""")
            val blankLineHits = blankLinesRegex.findAll(working).count()
            if (blankLineHits > 0) {
                breakdown[ArtifactType.Markdown] = (breakdown[ArtifactType.Markdown] ?: 0) + blankLineHits
                working = blankLinesRegex.replace(working, "\n\n")
            }

            // Broken spacing before punctuation (e.g., "word , next" or "end .")
            val punctuationSpaceRegex = Regex("""[ \t]+([.,;:!?])""")
            val punctuationHits = punctuationSpaceRegex.findAll(working).count()
            if (punctuationHits > 0) {
                breakdown[ArtifactType.Markdown] = (breakdown[ArtifactType.Markdown] ?: 0) + punctuationHits
                working = punctuationSpaceRegex.replace(working, "$1")
            }

            // Collapse horizontal multi-spaces left after inline tag removal
            val multiSpaceRegex = Regex("""[ \t]{2,}""")
            val multiSpaceHits = multiSpaceRegex.findAll(working).count()
            if (multiSpaceHits > 0) {
                breakdown[ArtifactType.Markdown] = (breakdown[ArtifactType.Markdown] ?: 0) + multiSpaceHits
                working = multiSpaceRegex.replace(working, " ")
            }
        } else {
            working = working
                .replace(Regex("""[ \t]{2,}"""), " ")
                .replace(Regex("""\n{3,}"""), "\n\n")
        }

        val cleaned = working.trim()
        val filteredBreakdown = breakdown.filterValues { it > 0 }
        val totalRemoved = filteredBreakdown.values.sum()

        return CleanResult(
            originalText = input,
            cleanedText = cleaned.ifEmpty { input.trim() },
            removedCount = totalRemoved,
            breakdownByCategory = filteredBreakdown
        )
    }

    companion object {
        fun defaultRuleGroups(): List<RuleGroup> = RuleGroupId.entries.map { id ->
            RuleGroup(id = id, isEnabled = true)
        }
    }
}
