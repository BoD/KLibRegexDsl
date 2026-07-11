/*
 * This source is part of the
 *      _____  ___   ____
 *  __ / / _ \/ _ | / __/___  _______ _
 * / // / , _/ __ |/ _/_/ _ \/ __/ _ `/
 * \___/_/|_/_/ |_/_/ (_)___/_/  \_, /
 *                              /___/
 * repository.
 *
 * Copyright (C) 2026-present Benoit 'BoD' Lubek (BoD@JRAF.org)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.jraf.klibregexdsl

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PortableRegexContractTests {
  @Test
  fun `literal characters compile and match`() {
    val literals = listOf(
      "plain text",
      "\\",
      ".",
      "[",
      "]",
      "{",
      "}",
      "(",
      ")",
      "<",
      ">",
      "*",
      "+",
      "-",
      "=",
      "!",
      "?",
      "^",
      "$",
      "|",
    )

    literals.forEach { literal ->
      val regex = Characters(literal).toRegex()
      assertTrue(regex.matches(literal), "Expected literal $literal to match itself")
      assertFalse(regex.matches("x$literal"), "Expected literal $literal not to match a different string")
    }
  }

  @Test
  fun `operators compile and match`() {
    assertMatches(Sequence(Characters("a"), Characters("bc")), "abc")
    assertDoesNotMatch(Sequence(Characters("a"), Characters("bc")), "ab")

    val either = Either(Characters("cat"), Characters("dog"))
    assertMatches(either, "cat", "dog")
    assertDoesNotMatch(either, "cow")

    assertMatches(Group(Either(Characters("a"), Characters("b"))), "a", "b")
    assertMatches(NonCapturingGroup(Characters("ab")), "ab")
    assertMatches(NamedGroup(Characters("ab"), "word"), "ab")
  }

  @Test
  fun `back references compile and match`() {
    val indexed = Sequence(Group(Characters("a")), IndexedBackReference(1))
    assertMatches(indexed, "aa")
    assertDoesNotMatch(indexed, "ab")

    val named = Sequence(NamedGroup(Characters("a"), "letter"), NamedBackReference("letter"))
    assertMatches(named, "aa")
    assertDoesNotMatch(named, "ab")
  }

  @Test
  fun `character class operations compile and match`() {
    assertMatches(characterClass('a', 'b', 'c'), "a", "b", "c")
    assertDoesNotMatch(characterClass('a', 'b', 'c'), "d")

    assertMatches(characterClass('a'..'z'), "a", "m", "z")
    assertDoesNotMatch(characterClass('a'..'z'), "A")

    assertMatches(negation(characterClass('a'..'z')), "A", "1")
    assertDoesNotMatch(negation(characterClass('a'..'z')), "a")

    assertMatches(union(characterClass('a'..'c'), characterClass('x'..'z')), "a", "y")
    assertDoesNotMatch(union(characterClass('a'..'c'), characterClass('x'..'z')), "m")
  }

  @Test
  fun `common shorthand classes compile and match`() {
    assertMatches(AnyCharacter, "a")
    assertDoesNotMatch(AnyCharacter, "\n", "\r", "\u0085", "\u2028", "\u2029")

    assertMatches(Digit, "0", "9")
    assertDoesNotMatch(Digit, "a")
    assertMatches(NonDigit, "a")
    assertDoesNotMatch(NonDigit, "0")

    assertMatches(WordCharacter, "a", "0", "_")
    assertDoesNotMatch(WordCharacter, "-")
    assertMatches(NonWordCharacter, "-")
    assertDoesNotMatch(NonWordCharacter, "_")

    assertMatches(WhitespaceCharacter, " ", "\t", "\n")
    assertDoesNotMatch(WhitespaceCharacter, "a")
    assertMatches(NonWhitespaceCharacter, "a")
    assertDoesNotMatch(NonWhitespaceCharacter, " ")

    assertMatches(AsciiDigit, "0", "9")
    assertMatches(AsciiLetter, "a", "Z")
    assertMatches(AsciiAlphanumeric, "a", "Z", "0")
    assertMatches(AsciiHexadecimalDigit, "0", "a", "F")
    assertMatches(AsciiWordCharacter, "a", "Z", "0", "_")
    assertDoesNotMatch(AsciiWordCharacter, "-")
  }

  @Test
  fun `greedy and reluctant quantifiers compile and match`() {
    val a = Characters("a")

    assertMatches(a.onceOrNotAtAll(), "", "a")
    assertDoesNotMatch(a.onceOrNotAtAll(), "aa")
    assertMatches(a.zeroOrMoreTimes(), "", "a", "aa")
    assertMatches(a.oneOrMoreTimes(), "a", "aa")
    assertDoesNotMatch(a.oneOrMoreTimes(), "")
    assertMatches(a.repeatedExactly(2), "aa")
    assertDoesNotMatch(a.repeatedExactly(2), "a")
    assertMatches(a.repeatedAtLeast(2), "aa", "aaa")
    assertMatches(a.repeated(2..3), "aa", "aaa")
    assertDoesNotMatch(a.repeated(2..3), "a", "aaaa")

    assertMatches(
      Sequence(a.oneOrMoreTimes(type = QuantifierType.RELUCTANT), Characters("b")),
      "ab",
      "aab",
    )
    assertMatches(
      Sequence(a.repeated(2..3, type = QuantifierType.RELUCTANT), Characters("b")),
      "aab",
      "aaab",
    )
  }

  @Test
  fun `portable boundary matchers compile and match`() {
    val entireInput = Sequence(BeginningOfLine, Characters("a"), EndOfLine)
    assertMatches(entireInput, "a")
    assertDoesNotMatch(entireInput, "aa")

    val word = Sequence(WordBoundary, Characters("cat"), WordBoundary)
    assertMatches(word, "cat")
    assertDoesNotMatch(word, "cats")

    val nonAsciiLetter = Sequence(WordBoundary, Characters("é"), WordBoundary)
    assertDoesNotMatch(nonAsciiLetter, "é")

    assertMatches(Sequence(Characters("a"), NonWordBoundary, Characters("b")), "ab")
  }

  private fun assertMatches(node: RegexNode, vararg inputs: String) {
    val regex = node.toRegex()
    inputs.forEach { input -> assertTrue(regex.matches(input), "Expected ${node} to match $input") }
  }

  private fun assertDoesNotMatch(node: RegexNode, vararg inputs: String) {
    val regex = node.toRegex()
    inputs.forEach { input -> assertFalse(regex.matches(input), "Expected ${node} not to match $input") }
  }
}
