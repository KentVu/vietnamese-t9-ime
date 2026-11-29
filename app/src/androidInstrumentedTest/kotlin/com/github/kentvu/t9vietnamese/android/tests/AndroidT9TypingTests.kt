package com.github.kentvu.t9vietnamese.android.tests

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertAll
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.filterToOne
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasTextExactly
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.onAllNodes
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNode
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.waitUntil
import androidx.compose.ui.test.waitUntilAtLeastOneExists
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.github.kentvu.t9vietnamese.android.MainActivity
import com.github.kentvu.t9vietnamese.android.tests.TestHelpers.unlockScreen
import com.github.kentvu.t9vietnamese.model.KeyPads
import com.github.kentvu.t9vietnamese.ui.ImeServiceUI
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import kotlin.text.Regex

@OptIn(ExperimentalTestApi::class)
class AndroidT9TypingTests {
  @get:Rule
  val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Before
  fun unlockScreen() {
    composeTestRule.activity.unlockScreen()
  }

  @Test
  fun whenDawgNotGeneratedThenEnableKeypad() {
    val key = KeyPads.VN.key1
    val matcher = hasText(key.action.displaySymbol) and hasText(key.subChars.orEmpty())

    composeTestRule.onNode(matcher).also {
      composeTestRule.waitUntil("Wait for keypad initialization", 30_000) {
        composeTestRule.onAllNodes(matcher and isEnabled()).fetchSemanticsNodes().isNotEmpty()
      }
    }.assertHasClickAction().assertIsEnabled()
  }

  @Test
  fun type24236_candidatesNotEmpty() {
    type("24236")

    val candidate = hasTextExactly("chào")
    composeTestRule.waitUntilAtLeastOneExists(candidate)
    composeTestRule.onNodeWithContentDescription(ImeServiceUI.Semantic.candidates)
      .onChildren()
      .filterToOne(candidate)
      .assertExists()
  }

  @Test
  fun type2_candidatesContainsSingleLetterOnly() {
    type("2")

    composeTestRule.onNodeWithContentDescription(ImeServiceUI.Semantic.candidates)
      .onChildren()
      .assertAll(SemanticsMatcher("${SemanticsProperties.Text.name} has length 1") { node ->
        node.config[SemanticsProperties.Text].any { it.length == 1 }
      })
  }

  private fun type(sequence: String) {
    sequence.forEach { character ->
      val key = KeyPads.VN.findKey(character)
      composeTestRule.onNode(
        hasText(key.action.displaySymbol) and hasText(key.subChars.orEmpty())
      ).performClick()
    }
  }
}
