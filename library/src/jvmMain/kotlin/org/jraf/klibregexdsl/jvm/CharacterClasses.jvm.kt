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

package org.jraf.klibregexdsl.jvm

import org.jraf.klibregexdsl.CharacterClass
import org.jraf.klibregexdsl.hardCodedCharacterClass

val HorizontalWhitespaceCharacter: CharacterClass = hardCodedCharacterClass("\\h")
val NonHorizontalWhitespaceCharacter: CharacterClass = hardCodedCharacterClass("\\H")
val VerticalWhitespaceCharacter: CharacterClass = hardCodedCharacterClass("\\v")
val NonVerticalWhitespaceCharacter: CharacterClass = hardCodedCharacterClass("\\V")

val LowerCaseAlphabeticCharacter: CharacterClass = hardCodedCharacterClass("\\p{Lower}")
val UpperCaseAlphabeticCharacter: CharacterClass = hardCodedCharacterClass("\\p{Upper}")
val AllAscii: CharacterClass = hardCodedCharacterClass("\\p{ASCII}")
val AsciiAlphabeticCharacter: CharacterClass = hardCodedCharacterClass("\\p{Alpha}")
val DecimalDigit: CharacterClass = hardCodedCharacterClass("\\p{Digit}")
val AlphanumericCharacter: CharacterClass = hardCodedCharacterClass("\\p{Alnum}")
val Punctuation: CharacterClass = hardCodedCharacterClass("\\p{Punct}")
val VisibleCharacter: CharacterClass = hardCodedCharacterClass("\\p{Graph}")
val PrintableCharacter: CharacterClass = hardCodedCharacterClass("\\p{Print}")
val SpaceOrTab: CharacterClass = hardCodedCharacterClass("\\p{Blank}")
val ControlCharacter: CharacterClass = hardCodedCharacterClass("\\p{Cntrl}")
val HexadecimalDigit: CharacterClass = hardCodedCharacterClass("\\p{XDigit}")

val JavaLowerCase: CharacterClass = hardCodedCharacterClass("\\p{javaLowerCase}")
val JavaUpperCase: CharacterClass = hardCodedCharacterClass("\\p{javaUpperCase}")
val JavaWhitespace: CharacterClass = hardCodedCharacterClass("\\p{javaWhitespace}")
val JavaMirrored: CharacterClass = hardCodedCharacterClass("\\p{javaMirrored}")

val LatinScriptCharacter: CharacterClass = hardCodedCharacterClass("\\p{IsLatin}")
val CharacterInTheGreekBlock: CharacterClass = hardCodedCharacterClass("\\p{InGreek}")
val UppercaseLetter: CharacterClass = hardCodedCharacterClass("\\p{Lu}")
val UnicodeAlphabeticCharacter: CharacterClass = hardCodedCharacterClass("\\p{IsAlphabetic}")
val CurrencySymbol: CharacterClass = hardCodedCharacterClass("\\p{Sc}")
val AnyCharacterExceptOneInTheGreekBlock: CharacterClass = hardCodedCharacterClass("\\P{InGreek}")
val AnyLetterExceptAnUppercaseLetter: CharacterClass = hardCodedCharacterClass("[\\p{L}&&[^\\p{Lu}]]")
val LineBreak: CharacterClass = hardCodedCharacterClass("\\R")

fun intersection(vararg characterClasses: CharacterClass): CharacterClass =
  hardCodedCharacterClass("[${characterClasses.joinToString(separator = "&&")}]")
