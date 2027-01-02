package com.focuslearn.app.domain.model

data class GkChapter(
    val id: String,
    val subject: String,
    val lectureNumber: Int,
    val title: String,
    val titleHi: String,
    val subtitle: String,
    val mindMapRoot: List<MindMapBranch>,
    val cramCards: List<CramFact>,
    val mcqs: List<GkMcq>
)

data class MindMapBranch(
    val id: String,
    val title: String,
    val titleHi: String,
    val badge: String,
    val colorKey: String,
    val nodes: List<MindMapItem>
)

data class MindMapItem(
    val label: String,
    val detail: String,
    val detailHi: String,
    val highlight: String = "",
    val subItems: List<String> = emptyList()
)

data class CramFact(
    val id: String,
    val topic: String,
    val prompt: String,
    val answer: String,
    val answerHi: String,
    val trick: String = ""
)

data class GkMcq(
    val id: Int,
    val topic: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)
