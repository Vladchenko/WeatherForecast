package io.github.vladchenko.weatherforecast.core.data.mapper

import io.github.vladchenko.weatherforecast.core.domain.model.MarkdownSegment
import io.github.vladchenko.weatherforecast.core.domain.model.MarkdownSegment.TableAlignment
import javax.inject.Singleton

/**
 * Parses raw markdown text into a list of [MarkdownSegment].
 * Stateless utility class, provided as a singleton via Hilt.
 *
 * @see io.github.vladchenko.weatherforecast.core.ui.utils.MarkdownInlineParser
 */
@Singleton
class MarkdownParser {

    /**
     * Parses a markdown string into structured [MarkdownSegment] list.
     */
    fun parse(markdown: String): List<MarkdownSegment> {
        if (markdown.isBlank()) return emptyList()

        // Remove BOM if present
        val cleanMarkdown = if (markdown.startsWith("\uFEFF")) markdown.substring(1) else markdown

        val segments = mutableListOf<MarkdownSegment>()
        val lines = cleanMarkdown.lines()

        var i = 0
        while (i < lines.size) {
            val line = lines[i].trim()

            when {
                // Code block (```...)
                line.startsWith("```") -> {
                    val codeContent = mutableListOf<String>()
                    i++
                    while (i < lines.size && !lines[i].trim().startsWith("```")) {
                        codeContent.add(lines[i])
                        i++
                    }
                    if (i < lines.size) i++ // skip closing ```
                    segments.add(MarkdownSegment.CodeBlock(codeContent.joinToString("\n")))
                }

                // Heading
                line.startsWith("#") -> {
                    val level = line.takeWhile { it == '#' }.length
                    val content = line.substring(level).trim()
                    segments.add(MarkdownSegment.Heading(level, content))
                    i++
                }

                // Unordered list
                line.startsWith("- ") || line.startsWith("* ") -> {
                    val items = mutableListOf<String>()
                    while (i < lines.size && (lines[i].trim().startsWith("- ") || lines[i].trim().startsWith("* "))) {
                        val itemText = lines[i].trim().substring(2).trim()
                        items.add(itemText)
                        i++
                    }
                    segments.add(MarkdownSegment.UnorderedList(items))
                    continue
                }

                // Ordered list
                line.matches(Regex("^\\d+\\..*")) -> {
                    val items = mutableListOf<String>()
                    while (i < lines.size && lines[i].trim().matches(Regex("^\\d+\\..*"))) {
                        val itemContent = lines[i].trim().substringAfter('.', "").trim()
                        items.add(itemContent)
                        i++
                    }
                    segments.add(MarkdownSegment.OrderedList(items))
                    continue
                }

                // Empty line
                line.isEmpty() -> {
                    i++
                    continue
                }

                // Horizontal rule / separator line (---, ***, ___)
                line.matches(Regex("^[-*_]{3,}$")) -> {
                    i++
                    continue
                }

                // Horizontal rule / separator line (---, ***, ___)
                line.matches(Regex("^[-*_]{3,}$")) -> {
                    i++
                    continue
                }

                // Table (pipe-separated with separator row)
                line.startsWith("|") && line.endsWith("|") -> {
                    val headerCells = parseTableRow(line)
                    i++
                    // Check if next line is a separator row
                    if (i < lines.size && isSeparatorRow(lines[i].trim())) {
                        val alignments = parseSeparatorRow(lines[i].trim(), headerCells.size)
                        i++
                        val tableRows = mutableListOf<List<String>>()
                        // Collect consecutive table rows
                        while (i < lines.size && lines[i].trim().startsWith("|") && lines[i].trim().endsWith("|")) {
                            tableRows.add(parseTableRow(lines[i].trim()))
                            i++
                        }
                        segments.add(MarkdownSegment.Table(headerCells, tableRows, alignments))
                        continue
                    } else {
                        // Not a table, treat as paragraph
                        val paragraphLines = mutableListOf(line)
                        while (i + 1 < lines.size && lines[i + 1].trim().isNotEmpty() &&
                            !lines[i + 1].trim().startsWith("#") &&
                            !lines[i + 1].trim().startsWith("- ") &&
                            !lines[i + 1].trim().startsWith("* ") &&
                            !lines[i + 1].trim().matches(Regex("^\\d+\\..*"))) {
                            i++
                            paragraphLines.add(lines[i].trim())
                        }
                        segments.add(MarkdownSegment.Paragraph(paragraphLines.joinToString(" ")))
                    }
                }

                // Paragraph (collect consecutive non-empty lines)
                else -> {
                    val paragraphLines = mutableListOf(line)
                    while (i + 1 < lines.size && lines[i + 1].trim().isNotEmpty() &&
                        !lines[i + 1].trim().startsWith("#") &&
                        !lines[i + 1].trim().startsWith("- ") &&
                        !lines[i + 1].trim().startsWith("* ") &&
                        !lines[i + 1].trim().matches(Regex("^\\d+\\..*"))) {
                        i++
                        paragraphLines.add(lines[i].trim())
                    }
                    segments.add(MarkdownSegment.Paragraph(paragraphLines.joinToString(" ")))
                }
            }

            i++
        }

        return segments
    }

    /**
     * Parses a pipe-separated table row into a list of cell strings.
     */
    private fun parseTableRow(row: String): List<String> {
        // Remove leading and trailing pipes
        val content = row.removePrefix("|").removeSuffix("|")
        return content.split("|").map { it.trim() }
    }

    /**
     * Checks if a row is a markdown table separator (e.g., |---|---|---|).
     */
    private fun isSeparatorRow(line: String): Boolean {
        if (!line.startsWith("|") || !line.endsWith("|")) return false
        val content = line.removePrefix("|").removeSuffix("|")
        val cells = content.split("|")
        if (cells.isEmpty()) return false
        return cells.all { cell ->
            cell.trim().matches(Regex("^[-:]+$"))
        }
    }

    /**
     * Parses a separator row to determine column alignments.
     */
    private fun parseSeparatorRow(line: String, expectedColumns: Int): List<TableAlignment> {
        val content = line.removePrefix("|").removeSuffix("|")
        val cells = content.split("|")
        return cells.map { cell ->
            val trimmed = cell.trim()
            when {
                trimmed.startsWith(":") && trimmed.endsWith(":") -> TableAlignment.Center
                trimmed.endsWith(":") -> TableAlignment.Right
                else -> TableAlignment.Left
            }
        }.takeIf { it.size >= expectedColumns } ?: List(expectedColumns) { TableAlignment.Left }
    }
}
