package com.mrcheeku.passgen.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionComparisonTest {
    @Test
    fun detectsPatchUpdate() {
        assertTrue(isVersionLower("1.0.2", "1.0.3"))
    }

    @Test
    fun treatsEqualVersionsAsNotOlder() {
        assertFalse(isVersionLower("1.0.3", "1.0.3"))
    }

    @Test
    fun comparesEachNumericSegment() {
        assertTrue(isVersionLower("1.0.9", "1.1.0"))
        assertFalse(isVersionLower("1.2.0", "1.1.9"))
    }

    @Test
    fun acceptsOptionalVersionPrefix() {
        assertTrue(isVersionLower("v1.0.2", "v1.0.3"))
    }

    @Test
    fun treatsMissingTrailingSegmentsAsZero() {
        assertFalse(isVersionLower("1.0", "1.0.0"))
    }
}
