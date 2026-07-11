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
