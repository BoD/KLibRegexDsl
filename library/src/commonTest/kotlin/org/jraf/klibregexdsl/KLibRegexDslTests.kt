/*
 * This source is part of the
 *      _____  ___   ____
 *  __ / / _ \/ _ | / __/___  _______ _
 * / // / , _/ __ |/ _/_/ _ \/ __/ _ `/
 * \___/_/|_/_/ |_/_/ (_)___/_/  \_, /
 *                              /___/
 * repository.
 *
 * Copyright (C) 2020-present Benoit 'BoD' Lubek (BoD@JRAF.org)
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
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class KLibRegexDslTests {
  @Test
  fun Core() {
    val characters = Characters("abcd")
    assertToString("abcd", characters)

    val charactersNeedingEscaping = Characters("abc.d")
    assertToString("\\Qabc.d\\E", charactersNeedingEscaping)

    val raw = Raw("a|b|(.*)")
    assertToString("a|b|(.*)", raw)
  }

  @Test
  fun Operators() {
    val sequence = Sequence(
      Characters("a"),
      Characters("bc"),
      Characters("d"),
    )
    assertToString("abcd", sequence)

    val either = Either(
      Characters("a"),
      Characters("bc"),
      Characters("d"),
    )
    assertToString("a|bc|d", either)

    val group = Group(Characters("abc"))
    assertToString("(abc)", group)

    val namedGroup = NamedGroup(Characters("abc"), name = "foo")
    assertToString("(?<foo>abc)", namedGroup)

    val nonCapturingGroup = NonCapturingGroup(Characters("abc"))
    assertToString("(?:abc)", nonCapturingGroup)
  }

  @Test
  fun `Back references`() {
    val indexedBackReference = IndexedBackReference(3)
    assertToString("\\3", indexedBackReference)

    val namedBackReference = NamedBackReference("foo")
    assertToString("\\k<foo>", namedBackReference)
  }


  @Test
  fun `Character classes`() {
    val simple = SimpleCharacterClass('a', 'b', 'c')
    assertToString("[abc]", simple)

    val range = RangeCharacterClass('a'..'z')
    assertToString("[a-z]", range)

    val simpleNegation = NegationCharacterClass(simple)
    assertToString("[^abc]", simpleNegation)

    val rangeNegation = NegationCharacterClass(range)
    assertToString("[^a-z]", rangeNegation)

    val union = UnionCharacterClass(simple, range)
    assertToString("[abca-z]", union)

    val intersection = IntersectionCharacterClass(simple, range)
    assertToString("[[abc]&&[a-z]]", intersection)
  }

  @Test
  fun `Predefined character classes`() {
    assertToString(".", AnyCharacter)
    assertToString("\\d", Digit)
    assertToString("\\D", NonDigit)
    assertToString("\\h", HorizontalWhitespaceCharacter)
    assertToString("\\H", NonHorizontalWhitespaceCharacter)
    assertToString("\\s", WhitespaceCharacter)
    assertToString("\\S", NonWhitespaceCharacter)
    assertToString("\\v", VerticalWhitespaceCharacter)
    assertToString("\\V", NonVerticalWhitespaceCharacter)
    assertToString("\\w", WordCharacter)
    assertToString("\\W", NonWordCharacter)
  }

  @Test
  fun `Posix character classes`() {
    assertToString("\\p{Lower}", LowerCaseAlphabeticCharacter)
    assertToString("\\p{Upper}", UpperCaseAlphabeticCharacter)
    assertToString("\\p{ASCII}", AllAscii)
    assertToString("\\p{Alpha}", AsciiAlphabeticCharacter)
    assertToString("\\p{Digit}", DecimalDigit)
    assertToString("\\p{Alnum}", AlphanumericCharacter)
    assertToString("\\p{Punct}", Punctuation)
    assertToString("\\p{Graph}", VisibleCharacter)
    assertToString("\\p{Print}", PrintableCharacter)
    assertToString("\\p{Blank}", SpaceOrTab)
    assertToString("\\p{Cntrl}", ControlCharacter)
    assertToString("\\p{XDigit}", HexadecimalDigit)
  }

  @Test
  fun `Java lang character classes`() {
    assertToString("\\p{javaLowerCase}", JavaLowerCase)
    assertToString("\\p{javaUpperCase}", JavaUpperCase)
    assertToString("\\p{javaWhitespace}", JavaWhitespace)
    assertToString("\\p{javaMirrored}", JavaMirrored)
  }

  @Test
  fun `Classes for Unicode scripts, blocks, categories and binary properties`() {
    assertToString("\\p{IsLatin}", LatinScriptCharacter)
    assertToString("\\p{InGreek}", CharacterInTheGreekBlock)
    assertToString("\\p{Lu}", UppercaseLetter)
    assertToString("\\p{IsAlphabetic}", UnicodeAlphabeticCharacter)
    assertToString("\\p{Sc}", CurrencySymbol)
    assertToString("\\P{InGreek}", AnyCharacterExceptOneInTheGreekBlock)
    assertToString("[\\p{L}&&[^\\p{Lu}]]", AnyLetterExceptAnUppercaseLetter)
    assertToString("\\R", LineBreak)
  }

  @Test
  fun `Boundary matchers`() {
    assertToString("^", BeginningOfLine)
    assertToString("$", EndOfLine)
    assertToString("\\b", WordBoundary)
    assertToString("\\B", NonWordBoundary)
    assertToString("\\A", BeginningOfInput)
    assertToString("\\G", EndOfPreviousMatch)
    assertToString("\\Z", EndOfInputButForTheFinalTerminatorIfAny)
    assertToString("\\z", EndOfInput)
  }

  @Test
  fun `Greedy quantifiers`() {
    val simple = SimpleCharacterClass('a', 'b', 'c')

    val onceOrNotAtAll = Quantifier(simple, from = 0, to = 1)
    val onceOrNotAtAllExpected = "[abc]?"
    assertToString(onceOrNotAtAllExpected, onceOrNotAtAll)
    assertToString(onceOrNotAtAllExpected, simple.onceOrNotAtAll())

    val zeroOrMoreTimes = Quantifier(simple, from = 0, to = null)
    val zeroOrMoreTimesExpected = "[abc]*"
    assertToString(zeroOrMoreTimesExpected, zeroOrMoreTimes)
    assertToString(zeroOrMoreTimesExpected, simple.zeroOrMoreTimes())

    val oneOrMoreTimes = Quantifier(simple, from = 1, to = null)
    val oneOrMoreTimesExpected = "[abc]+"
    assertToString(oneOrMoreTimesExpected, oneOrMoreTimes)
    assertToString(oneOrMoreTimesExpected, simple.oneOrMoreTimes())

    val exactlyNTimes = Quantifier(simple, exactly = 5)
    val exactlyNTimesExpected = "[abc]{5}"
    assertToString(exactlyNTimesExpected, exactlyNTimes)
    assertToString(exactlyNTimesExpected, simple.repeatedExactly(5))

    val atLeastNTimes = Quantifier(simple, from = 5, to = null)
    val atLeastNTimesExpected = "[abc]{5,}"
    assertToString(atLeastNTimesExpected, atLeastNTimes)
    assertToString(atLeastNTimesExpected, simple.repeatedAtLeast(5))

    val atLeastNTimesButNotMoreThanMTimes = Quantifier(simple, from = 5, to = 12)
    val atLeastNTimesButNotMoreThanMTimesExpected = "[abc]{5,12}"
    assertToString(atLeastNTimesButNotMoreThanMTimesExpected, atLeastNTimesButNotMoreThanMTimes)
    assertToString(atLeastNTimesButNotMoreThanMTimesExpected, simple.repeated(5..12))
  }

  @Test
  fun `Reluctant quantifiers`() {
    val simple = SimpleCharacterClass('a', 'b', 'c')

    val onceOrNotAtAll = Quantifier(simple, from = 0, to = 1, type = QuantifierType.RELUCTANT)
    val onceOrNotAtAllExpected = "[abc]??"
    assertToString(onceOrNotAtAllExpected, onceOrNotAtAll)
    assertToString(onceOrNotAtAllExpected, simple.onceOrNotAtAll(type = QuantifierType.RELUCTANT))

    val zeroOrMoreTimes = Quantifier(simple, from = 0, to = null, type = QuantifierType.RELUCTANT)
    val zeroOrMoreTimesExpected = "[abc]*?"
    assertToString(zeroOrMoreTimesExpected, zeroOrMoreTimes)
    assertToString(zeroOrMoreTimesExpected, simple.zeroOrMoreTimes(type = QuantifierType.RELUCTANT))

    val oneOrMoreTimes = Quantifier(simple, from = 1, to = null, type = QuantifierType.RELUCTANT)
    val oneOrMoreTimesExpected = "[abc]+?"
    assertToString(oneOrMoreTimesExpected, oneOrMoreTimes)
    assertToString(oneOrMoreTimesExpected, simple.oneOrMoreTimes(type = QuantifierType.RELUCTANT))

    val exactlyNTimes = Quantifier(simple, exactly = 5, type = QuantifierType.RELUCTANT)
    val exactlyNTimesExpected = "[abc]{5}?"
    assertToString(exactlyNTimesExpected, exactlyNTimes)
    assertToString(exactlyNTimesExpected, simple.repeatedExactly(5, type = QuantifierType.RELUCTANT))

    val atLeastNTimes = Quantifier(simple, from = 5, to = null, type = QuantifierType.RELUCTANT)
    val atLeastNTimesExpected = "[abc]{5,}?"
    assertToString(atLeastNTimesExpected, atLeastNTimes)
    assertToString(atLeastNTimesExpected, simple.repeatedAtLeast(5, type = QuantifierType.RELUCTANT))

    val atLeastNTimesButNotMoreThanMTimes = Quantifier(simple, from = 5, to = 12, type = QuantifierType.RELUCTANT)
    val atLeastNTimesButNotMoreThanMTimesExpected = "[abc]{5,12}?"
    assertToString(atLeastNTimesButNotMoreThanMTimesExpected, atLeastNTimesButNotMoreThanMTimes)
    assertToString(
      atLeastNTimesButNotMoreThanMTimesExpected,
      simple.repeated(5..12, type = QuantifierType.RELUCTANT),
    )
  }

  @Test
  fun `Possessive quantifiers`() {
    val simple = SimpleCharacterClass('a', 'b', 'c')

    val onceOrNotAtAll = Quantifier(simple, from = 0, to = 1, type = QuantifierType.POSSESSIVE)
    val onceOrNotAtAllExpected = "[abc]?+"
    assertToString(onceOrNotAtAllExpected, onceOrNotAtAll)
    assertToString(onceOrNotAtAllExpected, simple.onceOrNotAtAll(type = QuantifierType.POSSESSIVE))

    val zeroOrMoreTimes = Quantifier(simple, from = 0, to = null, type = QuantifierType.POSSESSIVE)
    val zeroOrMoreTimesExpected = "[abc]*+"
    assertToString(zeroOrMoreTimesExpected, zeroOrMoreTimes)
    assertToString(zeroOrMoreTimesExpected, simple.zeroOrMoreTimes(type = QuantifierType.POSSESSIVE))

    val oneOrMoreTimes = Quantifier(simple, from = 1, to = null, type = QuantifierType.POSSESSIVE)
    val oneOrMoreTimesExpected = "[abc]++"
    assertToString(oneOrMoreTimesExpected, oneOrMoreTimes)
    assertToString(oneOrMoreTimesExpected, simple.oneOrMoreTimes(type = QuantifierType.POSSESSIVE))

    val exactlyNTimes = Quantifier(simple, exactly = 5, type = QuantifierType.POSSESSIVE)
    val exactlyNTimesExpected = "[abc]{5}+"
    assertToString(exactlyNTimesExpected, exactlyNTimes)
    assertToString(exactlyNTimesExpected, simple.repeatedExactly(5, type = QuantifierType.POSSESSIVE))

    val atLeastNTimes = Quantifier(simple, from = 5, to = null, type = QuantifierType.POSSESSIVE)
    val atLeastNTimesExpected = "[abc]{5,}+"
    assertToString(atLeastNTimesExpected, atLeastNTimes)
    assertToString(atLeastNTimesExpected, simple.repeatedAtLeast(5, type = QuantifierType.POSSESSIVE))

    val atLeastNTimesButNotMoreThanMTimes = Quantifier(simple, from = 5, to = 12, type = QuantifierType.POSSESSIVE)
    val atLeastNTimesButNotMoreThanMTimesExpected = "[abc]{5,12}+"
    assertToString(atLeastNTimesButNotMoreThanMTimesExpected, atLeastNTimesButNotMoreThanMTimes)
    assertToString(
      atLeastNTimesButNotMoreThanMTimesExpected,
      simple.repeated(5..12, type = QuantifierType.POSSESSIVE),
    )
  }

  @Test
  fun `Email regex`() {
    // Note: this is of course a very naive implementation of an email regex

    val localPart = union(
      characterClass('a'..'z'),
      characterClass('A'..'Z'),
      characterClass('0'..'9'),
      characterClass('.', '+', '-'),
    ).repeated(1..255)

    val at = Characters("@")

    val domain = intersection(
      union(
        AlphanumericCharacter,
        characterClass('.', '-'),
      ),
      negation(characterClass('@')),
    ).oneOrMoreTimes()

    val tld = Group(
      Either(
        Characters(".com"),
        Characters(".net"),
        Characters(".edu"),
        Characters(".org"),
      ),
    )
    val emailRegexNode = Sequence(
      localPart,
      at,
      domain,
      tld,
    )

    assertToString(
      "[a-zA-Z0-9.+\\-]{1,255}@[[\\p{Alnum}.\\-]&&[^@]]+(\\Q.com\\E|\\Q.net\\E|\\Q.edu\\E|\\Q.org\\E)",
      emailRegexNode,
    )

    val emailRegex: Regex = emailRegexNode.toRegex()

    assertTrue(emailRegex.matches("a@a.com"))
    assertTrue(emailRegex.matches("ab@cd.com"))
    assertTrue(emailRegex.matches("te.st-foo+04@cd.com"))
    assertTrue(emailRegex.matches("te.st-foo+04@example.net"))
    assertTrue(emailRegex.matches("te.st-foo+04@testo65.example.net"))
    assertFalse(emailRegex.matches("te.st-foo+04@testo65.ex@mple.net"))
  }


  @Test
  fun `Time regex`() {
    val hours = Group(
      Either(
        Sequence(
          Characters("0").onceOrNotAtAll(),
          characterClass('1'..'9'),
        ),
        Sequence(
          Characters("1"),
          characterClass('0'..'2'),
        ),
      ),
    )
    val separator = Characters(":")
    val minutes = Sequence(
      characterClass('0'..'5'),
      characterClass('0'..'9'),
    )

    val timeRegex = Sequence(
      hours,
      separator,
      minutes,
    )

    assertToString("(0?[1-9]|1[0-2]):[0-5][0-9]", timeRegex)
  }
}

private fun assertToString(expected: String, obj: Any) = assertEquals(expected = expected, actual = obj.toString())
