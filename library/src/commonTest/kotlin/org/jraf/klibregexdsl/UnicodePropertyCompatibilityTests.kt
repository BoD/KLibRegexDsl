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

class UnicodePropertyCompatibilityTests {
  @Test
  fun `Unicode general categories are supported by every target`() {
    listOf(
      UnicodePropertyCase(UnicodeLetter, "é", "1"),
      UnicodePropertyCase(UnicodeUppercaseLetter, "É", "é"),
      UnicodePropertyCase(UnicodeLowercaseLetter, "é", "É"),
      UnicodePropertyCase(UnicodeDecimalDigit, "١", "A"),
      UnicodePropertyCase(UnicodeNumber, "Ⅷ", "A"),
      UnicodePropertyCase(UnicodePunctuation, "!", "A"),
      UnicodePropertyCase(UnicodeSymbol, "€", "A"),
      UnicodePropertyCase(UnicodeSeparator, "\u00A0", "A"),
      UnicodePropertyCase(UnicodeCurrencySymbol, "€", "A"),
    ).forEach { testCase ->
      val regex = testCase.characterClass.toRegex()
      assertTrue(regex.matches(testCase.match), "Expected ${testCase.characterClass} to match ${testCase.match}")
      assertFalse(regex.matches(testCase.doesNotMatch), "Expected ${testCase.characterClass} not to match ${testCase.doesNotMatch}")
    }
  }

  private data class UnicodePropertyCase(
    val characterClass: CharacterClass,
    val match: String,
    val doesNotMatch: String,
  )
}
