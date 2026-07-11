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

import org.jraf.klibregexdsl.jvm.AnyLetterExceptAnUppercaseLetter
import org.jraf.klibregexdsl.jvm.BeginningOfInput
import org.jraf.klibregexdsl.jvm.EndOfInput
import org.jraf.klibregexdsl.jvm.EndOfInputButForTheFinalTerminatorIfAny
import org.jraf.klibregexdsl.jvm.EndOfPreviousMatch
import org.jraf.klibregexdsl.jvm.JavaLowerCase
import org.jraf.klibregexdsl.jvm.LatinScriptCharacter
import org.jraf.klibregexdsl.jvm.intersection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class KLibRegexDslJvmTests {
  @Test
  fun Core() {
    val charactersNeedingEscaping = Characters("abc.d")
    assertToString("\\Qabc.d\\E", charactersNeedingEscaping)
  }

  @Test
  fun `JVM character classes`() {
    assertToString("\\p{javaLowerCase}", JavaLowerCase)
    assertToString("\\p{IsLatin}", LatinScriptCharacter)
    assertToString("[\\p{L}&&[^\\p{Lu}]]", AnyLetterExceptAnUppercaseLetter)
    assertToString("[[abc]&&[a-z]]", intersection(characterClass('a', 'b', 'c'), characterClass('a'..'z')))
  }

  @Test
  fun `JVM native whitespace excludes non-breaking space`() {
    assertFalse(WhitespaceCharacter.toRegex().matches("\u00A0"))
  }

  @Test
  fun `JVM-only syntax is rendered correctly`() {
    assertToString("\\A", BeginningOfInput)
    assertToString("\\G", EndOfPreviousMatch)
    assertToString("\\Z", EndOfInputButForTheFinalTerminatorIfAny)
    assertToString("\\z", EndOfInput)

    val simple = characterClass('a', 'b', 'c')
    assertToString("[abc]?+", simple.onceOrNotAtAll(type = QuantifierType.POSSESSIVE))
    assertToString("[abc]*+", simple.zeroOrMoreTimes(type = QuantifierType.POSSESSIVE))
    assertToString("[abc]++", simple.oneOrMoreTimes(type = QuantifierType.POSSESSIVE))
    assertToString("[abc]{5}+", simple.repeatedExactly(5, type = QuantifierType.POSSESSIVE))
    assertToString("[abc]{5,}+", simple.repeatedAtLeast(5, type = QuantifierType.POSSESSIVE))
    assertToString("[abc]{5,12}+", simple.repeated(5..12, type = QuantifierType.POSSESSIVE))
  }

  @Test
  fun `JVM-only anchors and possessive quantifiers compile and match`() {
    listOf(
      BeginningOfInput,
      EndOfPreviousMatch,
      EndOfInputButForTheFinalTerminatorIfAny,
      EndOfInput,
    ).forEach { it.toRegex() }

    val possessive = Sequence(
      Characters("a").zeroOrMoreTimes(type = QuantifierType.POSSESSIVE),
      Characters("a"),
    ).toRegex()
    assertFalse(possessive.matches("aa"))
    assertTrue(Characters("a").oneOrMoreTimes(type = QuantifierType.POSSESSIVE).toRegex().matches("aa"))
  }
}

private fun assertToString(expected: String, obj: Any) = assertEquals(expected = expected, actual = obj.toString())
