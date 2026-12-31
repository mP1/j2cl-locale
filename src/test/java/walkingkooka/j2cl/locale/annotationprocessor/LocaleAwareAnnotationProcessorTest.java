/*
 * Copyright 2019 Miroslav Pokorny (github.com/mP1)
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
 *
 */

package walkingkooka.j2cl.locale.annotationprocessor;

import org.junit.jupiter.api.Test;
import walkingkooka.collect.map.Maps;
import walkingkooka.collect.set.Sets;
import walkingkooka.reflect.ClassAttributes;
import walkingkooka.reflect.ClassName;
import walkingkooka.reflect.ClassTesting;
import walkingkooka.reflect.JavaVisibility;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.reflect.ThrowableTesting;
import walkingkooka.text.CharSequences;
import walkingkooka.text.LineEnding;
import walkingkooka.text.printer.TreePrintableTesting;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public final class LocaleAwareAnnotationProcessorTest implements PublicClassTesting<LocaleAwareAnnotationProcessor>,
    ThrowableTesting,
    TreePrintableTesting {

    @Test
    public void testAbstractClass() {
        this.checkEquals(
            true,
            ClassAttributes.ABSTRACT.is(LocaleAwareAnnotationProcessor.class)
        );
    }

    @Test
    public void testProtectedDefaultConstructorPresent() throws Exception {
        this.checkEquals(
            JavaVisibility.PROTECTED,
            JavaVisibility.of(LocaleAwareAnnotationProcessor.class.getDeclaredConstructor())
        );
    }

    // verifyRequiredOptions............................................................................................

    @Test
    public void testVerifyRequiredOptions() {
        this.getMessageAndCheck(
            assertThrows(
                IllegalArgumentException.class,
                () -> LocaleAwareAnnotationProcessor.verifyRequiredOptions(
                    Maps.of(
                        "a1", "value1",
                        "b2", "value2",
                        "empty3", ""
                    ),
                    Sets.of(
                        "a1",
                        "b2",
                        "empty3",
                        "missing4"
                    )
                )
            ),
            "Missing annotation processor options: \"empty3\", \"missing4\""
        );
    }

    // replaceTimestamp.................................................................................................

    @Test
    public void testReplaceTimestampWithoutPlaceholder() {
        this.checkEquals(
            "unchanged",
            LocaleAwareAnnotationProcessor.replaceTimestamp(
                "unchanged",
                Maps.of("walkingkooka.j2cl.locale.Timestamp", "invalid"),
                name -> "invalid"
            )
        );
    }

    @Test
    public void testReplaceTimestampOptionOverridesSourceDateEpoch() {
        this.checkEquals(
            "date=\"2019-10-15T20:17:52.379Z\"",
            LocaleAwareAnnotationProcessor.replaceTimestamp(
                "date=$TIMESTAMP",
                Maps.of("walkingkooka.j2cl.locale.Timestamp", "2019-10-15T20:17:52.379Z"),
                name -> "invalid"
            )
        );
    }

    @Test
    public void testReplaceTimestampSourceDateEpoch() {
        this.checkEquals(
            "\"2024-01-01T00:00:00Z\"",
            LocaleAwareAnnotationProcessor.replaceTimestamp(
                "$TIMESTAMP",
                Maps.empty(),
                Maps.of("SOURCE_DATE_EPOCH", "1704067200")::get
            )
        );
    }

    @Test
    public void testReplaceTimestampCurrentTimeRepeated() {
        final String result = LocaleAwareAnnotationProcessor.replaceTimestamp(
            "$TIMESTAMP,$TIMESTAMP",
            Maps.empty(),
            name -> null
        );
        final Instant timestamp = Instant.parse(result.substring(1, result.indexOf('"', 1)));
        this.checkEquals(
            "\"" + timestamp + "\",\"" + timestamp + "\"",
            result
        );
    }

    @Test
    public void testReplaceTimestampInvalidOptionFails() {
        this.getMessageAndCheck(
            assertThrows(
                IllegalArgumentException.class,
                () -> LocaleAwareAnnotationProcessor.replaceTimestamp(
                    "$TIMESTAMP",
                    Maps.of("walkingkooka.j2cl.locale.Timestamp", "invalid"),
                    name -> "0"
                )
            ),
            "Invalid walkingkooka.j2cl.locale.Timestamp, expected an ISO-8601 instant"
        );
    }

    @Test
    public void testReplaceTimestampInvalidSourceDateEpochFails() {
        this.getMessageAndCheck(
            assertThrows(
                IllegalArgumentException.class,
                () -> LocaleAwareAnnotationProcessor.replaceTimestamp(
                    "$TIMESTAMP",
                    Maps.empty(),
                    name -> "invalid"
                )
            ),
            "Invalid SOURCE_DATE_EPOCH, expected seconds since the Unix epoch"
        );
    }

    // generatedClassName...............................................................................................

    @Test
    public void testGeneratedClassName() {
        this.checkEquals(
            ClassName.with("walkingkooka.j2cl.locale.generated.TestLocaleAware"),
            new TestLocaleAwareAnnotationProcessor().generatedClassName()
        );
    }

    // reportLoggingAnnotationProcessorArgumentFail.....................................................................

    @Test
    public void testReportLoggingAnnotationProcessorArgumentFailMissingAnnotationProcessor() {
        this.reportAndFail(
            "ABC",
            null,
            "ABC \"walkingkooka.j2cl.locale.Logging\", expected one of NONE, SLASH_SLASH_COMMENTS, TXT_FILE (https://github.com/mP1/j2cl-locale#logging-javac-annotation-processor-argument)"
        );
    }

    @Test
    public void testReportLoggingAnnotationProcessorArgumentFail() {
        this.reportAndFail(
            "ABC",
            "XYZ",
            "ABC \"walkingkooka.j2cl.locale.Logging\"=\"XYZ\", expected one of NONE, SLASH_SLASH_COMMENTS, TXT_FILE (https://github.com/mP1/j2cl-locale#logging-javac-annotation-processor-argument)"
        );
    }

    private void reportAndFail(final String message,
                               final String logging,
                               final String expected) {
        this.getMessageAndCheck(
            assertThrows(
                IllegalStateException.class,
                () -> LocaleAwareAnnotationProcessor.reportLoggingAnnotationProcessorArgumentFail(message, logging)
            ),
            expected
        );
    }

    // stringDeclaration................................................................................................

    @Test
    public void testStringDeclarationShort() {
        this.stringDeclarationAndCheck(
            "",
            1,
            CharSequences.quoteAndEscape("").toString()
        );
    }

    @Test
    public void testStringDeclarationShort2() {
        this.stringDeclarationAndCheck(
            "a",
            2,
            CharSequences.quoteAndEscape("a").toString()
        );
    }

    @Test
    public void testStringDeclarationSplit() {
        this.stringDeclarationAndCheck(
            "abcdefghijklmnopq",
            13,
            "new java.lang.StringBuilder()\n" +
                ".append(\"abcdefghijkl\")\n" +
                ".append(\"mnopq\")\n" +
                ".toString()"
        );
    }

    @Test
    public void testStringDeclarationSplitBackslash() {
        this.stringDeclarationAndCheck(
            "abcdefghijk\\lmnopq",
            13,
            "new java.lang.StringBuilder()\n" +
                ".append(\"abcdefghijk\\\")\n" +
                ".append(\"\\lmnopq\")\n" +
                ".toString()"
        );
    }

    @Test
    public void testStringDeclarationSplitBackslash2() {
        this.stringDeclarationAndCheck(
            "abcdefghij\\klmnopq",
            13,
            "new java.lang.StringBuilder()\n" +
                ".append(\"abcdefghij\\\\\")\n" +
                ".append(\"klmnopq\")\n" +
                ".toString()"
        );
    }

    @Test
    public void testStringDeclarationSplitBackslash3() {
        this.stringDeclarationAndCheck(
            "a\\bcdefghijklmnopq",
            13,
            "new java.lang.StringBuilder()\n" +
                ".append(\"a\\\\bcdefghij\")\n" +
                ".append(\"klmnopq\")\n" +
                ".toString()"
        );
    }

    @Test
    public void testStringDeclarationSplitBackslash4() {
        this.stringDeclarationAndCheck(
            "abcdefghijklmnopq\\",
            13,
            "new java.lang.StringBuilder()\n" +
                ".append(\"abcdefghijkl\")\n" +
                ".append(\"mnopq\\\\\")\n" +
                ".toString()"
        );
    }

    @Test
    public void testStringDeclarationSplitBackslashDifferentLineEnding() {
        this.stringDeclarationAndCheck(
            "abcdefghijklmnopq\\",
            13,
            DIFFERENT_LINE_ENDING,
            "new java.lang.StringBuilder()\r\n" +
                ".append(\"abcdefghijkl\")\r\n" +
                ".append(\"mnopq\\\\\")\r\n" +
                ".toString()"
        );
    }

    private void stringDeclarationAndCheck(final String text,
                                           final int max,
                                           final String expected) {
        this.stringDeclarationAndCheck(
            text,
            max,
            LINE_ENDING,
            expected
        );
    }
    private void stringDeclarationAndCheck(final String text,
                                           final int max,
                                           final LineEnding lineEnding,
                                           final String expected) {
        final String string = LocaleAwareAnnotationProcessor.stringDeclaration(
            text,
            max,
            lineEnding
        ).toString();

        this.checkEquals(
            expected,
            string,
            () -> CharSequences.quoteAndEscape(text) + " max=" + max
        );
    }

    // Class............................................................................................................

    @Override
    public Class<LocaleAwareAnnotationProcessor> type() {
        return LocaleAwareAnnotationProcessor.class;
    }
}
