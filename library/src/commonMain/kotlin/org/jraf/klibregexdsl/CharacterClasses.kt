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


// region Character classes

private val NEED_ESCAPE_CHARACTERS = setOf('-', ']', '\\')

private val Char.escapeIfNeeded: String
  get() = if (this in NEED_ESCAPE_CHARACTERS) "\\$this" else this.toString()

abstract class CharacterClass : RegexNode() {
  abstract fun rangeString(): String
  override fun toString() = "[${rangeString()}]"
}

class SimpleCharacterClass(private vararg val allowedCharacters: Char) : CharacterClass() {
  override fun rangeString() =
    allowedCharacters.joinToString(separator = "") { it.escapeIfNeeded }
}

fun characterClass(vararg allowedCharacters: Char): CharacterClass = SimpleCharacterClass(*allowedCharacters)


class NegationCharacterClass(private val characterClass: CharacterClass) : CharacterClass() {
  override fun rangeString() = characterClass.rangeString()
  override fun toString() = "[^${rangeString()}]"
}

fun negation(characterClass: CharacterClass): CharacterClass = NegationCharacterClass(characterClass)


class RangeCharacterClass(private val range: CharRange) : CharacterClass() {
  override fun rangeString() = "${range.first}-${range.last}"
}

fun characterClass(range: CharRange): CharacterClass = RangeCharacterClass(range)


class UnionCharacterClass(private vararg val characterClasses: CharacterClass) : CharacterClass() {
  override fun rangeString() = characterClasses.joinToString(separator = "") { it.rangeString() }
}

fun union(vararg characterClasses: CharacterClass): CharacterClass = UnionCharacterClass(*characterClasses)


// endregion


// region Portable ASCII character classes

/** Any character except a line terminator. */
val AnyCharacter: CharacterClass = hardCodedCharacterClass(".")

/** One ASCII decimal digit. */
val Digit: CharacterClass = hardCodedCharacterClass("\\d")

/** Any character except an ASCII decimal digit. */
val NonDigit: CharacterClass = hardCodedCharacterClass("\\D")

/** One ASCII word character: a letter, decimal digit, or underscore. */
val WordCharacter: CharacterClass = hardCodedCharacterClass("\\w")

/** Any character except an ASCII word character. */
val NonWordCharacter: CharacterClass = hardCodedCharacterClass("\\W")

/**
 * One whitespace character according to the platform's regular-expression engine.
 *
 * On the JVM this is `[ \t\n\u000B\f\r]`; on JavaScript it is ECMAScript whitespace, which
 * also includes several Unicode space characters. Use [PortableWhitespaceCharacter] when the
 * matched set must be identical on both platforms.
 */
val WhitespaceCharacter: CharacterClass = hardCodedCharacterClass("\\s")

/** The complement of [WhitespaceCharacter], using the platform's native semantics. */
val NonWhitespaceCharacter: CharacterClass = hardCodedCharacterClass("\\S")

/**
 * Whitespace with identical semantics between platforms.
 *
 * This explicitly matches ECMAScript whitespace: tab through carriage return, space, no-break
 * space, Ogham space mark, U+2000 through U+200A, line and paragraph separators, narrow
 * no-break space, medium mathematical space, ideographic space, and byte-order mark.
 */
val PortableWhitespaceCharacter: CharacterClass = hardCodedCharacterClass(
  "[\\u0009-\\u000D\\u0020\\u00A0\\u1680\\u2000-\\u200A\\u2028\\u2029\\u202F\\u205F\\u3000\\uFEFF]",
)

/** One ASCII decimal digit: `0` through `9`. */
val AsciiDigit: CharacterClass = characterClass('0'..'9')

/** One ASCII lowercase letter: `a` through `z`. */
val AsciiLowercaseLetter: CharacterClass = characterClass('a'..'z')

/** One ASCII uppercase letter: `A` through `Z`. */
val AsciiUppercaseLetter: CharacterClass = characterClass('A'..'Z')

/** One ASCII letter. */
val AsciiLetter: CharacterClass = union(AsciiLowercaseLetter, AsciiUppercaseLetter)

/** One ASCII letter or decimal digit. */
val AsciiAlphanumeric: CharacterClass = union(AsciiLetter, AsciiDigit)

/** One ASCII hexadecimal digit. */
val AsciiHexadecimalDigit: CharacterClass = union(
  AsciiDigit,
  characterClass('a'..'f'),
  characterClass('A'..'F'),
)

/** One ASCII word character: a letter, decimal digit, or underscore. */
val AsciiWordCharacter: CharacterClass = union(AsciiAlphanumeric, characterClass('_'))

// endregion


// region Portable Unicode general categories

/** One Unicode letter. */
val UnicodeLetter: CharacterClass = hardCodedCharacterClass("\\p{L}")

/** One Unicode uppercase letter. */
val UnicodeUppercaseLetter: CharacterClass = hardCodedCharacterClass("\\p{Lu}")

/** One Unicode lowercase letter. */
val UnicodeLowercaseLetter: CharacterClass = hardCodedCharacterClass("\\p{Ll}")

/** One Unicode decimal digit. */
val UnicodeDecimalDigit: CharacterClass = hardCodedCharacterClass("\\p{Nd}")

/** One Unicode number. */
val UnicodeNumber: CharacterClass = hardCodedCharacterClass("\\p{N}")

/** One Unicode punctuation character. */
val UnicodePunctuation: CharacterClass = hardCodedCharacterClass("\\p{P}")

/** One Unicode symbol. */
val UnicodeSymbol: CharacterClass = hardCodedCharacterClass("\\p{S}")

/** One Unicode separator. */
val UnicodeSeparator: CharacterClass = hardCodedCharacterClass("\\p{Z}")

/** One Unicode currency symbol. */
val UnicodeCurrencySymbol: CharacterClass = hardCodedCharacterClass("\\p{Sc}")

// endregion


internal fun hardCodedCharacterClass(hardcoded: String): CharacterClass = object : CharacterClass() {
  override fun rangeString() = hardcoded
  override fun toString() = hardcoded
}
