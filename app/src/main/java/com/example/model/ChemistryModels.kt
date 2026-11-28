package com.example.model

enum class QuizDifficulty(val labelVi: String, val shortLabel: String, val xpPerCorrect: Int) {
  EASY("Dễ (Nhận biết)", "Dễ", 10),
  MEDIUM("Trung bình (Thông hiểu)", "Trung bình", 20),
  HARD("Khó (Vận dụng cao)", "Khó", 35),
}

enum class ElementCategory(val labelVi: String) {
  ALKALI_METAL("Kim loại kiềm"),
  ALKALINE_EARTH("Kim loại kiềm thổ"),
  TRANSITION_METAL("Kim loại chuyển tiếp"),
  POST_TRANSITION("Kim loại sau chuyển tiếp"),
  METALLOID("Á kim"),
  NONMETAL("Phi kim"),
  HALOGEN("Halogen"),
  NOBLE_GAS("Khí hiếm"),
  LANTHANIDE("Lanthanide"),
  ACTINIDE("Actinide"),
}

data class PeriodicElement(
  val atomicNumber: Int,
  val symbol: String,
  val nameVi: String,
  val nameIupac: String,
  val atomicMass: String,
  val period: Int,
  val group: Int,
  val gridRow: Int,
  val gridCol: Int,
  val category: ElementCategory,
  val electronegativity: String,
  val electronConfig: String,
  val oxidationStates: String,
  val stateAtRoomTemp: String,
  val summaryVi: String,
)

data class TheorySection(
  val title: String,
  val points: List<String>,
  val keyFormula: String? = null,
)

data class ChemEquation(
  val id: String,
  val equation: String,
  val conditions: String,
  val reactionType: String,
  val observation: String,
  val explanation: String,
)

data class SolutionStep(
  val stepNumber: Int,
  val title: String,
  val detail: String,
  val mathOrEquation: String? = null,
)

data class ChemExercise(
  val id: String,
  val title: String,
  val difficulty: QuizDifficulty,
  val problemStatement: String,
  val methodHint: String,
  val steps: List<SolutionStep>,
  val finalAnswer: String,
)

data class ChemTopic(
  val id: String,
  val chapterNumber: Int,
  val title: String,
  val subtitle: String,
  val accentColorHex: Long,
  val keyTakeaways: List<String>,
  val theorySections: List<TheorySection>,
  val equations: List<ChemEquation>,
  val exercises: List<ChemExercise>,
)

data class QuizQuestion(
  val id: String,
  val topicId: String,
  val difficulty: QuizDifficulty,
  val question: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanationSteps: List<String>,
)
