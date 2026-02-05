package org.pathvisio.core.util;

import java.io.File;
import junit.framework.TestCase;

/**
 * Tests for DiskSpaceValidator.
 */
public class DiskSpaceValidatorTest extends TestCase {

    public void testGetUsableSpace() {
        // Test with valid existing path (current directory)
        File currentDir = new File(".");
        long space = DiskSpaceValidator.getUsableSpace(currentDir);
        assertTrue("Space should be positive for current directory", space > 0);

        // Test with null
        assertEquals("Space should be -1 for null path", -1, DiskSpaceValidator.getUsableSpace(null));
    }

    public void testHasEnoughSpace() {
        File currentDir = new File(".");

        // Ask for a small amount (1 byte)
        assertTrue("Should have space for 1 byte", DiskSpaceValidator.hasEnoughSpace(currentDir, 1));

        // Ask for an impossibly large amount
        assertFalse("Should not have space for max long bytes",
                DiskSpaceValidator.hasEnoughSpace(currentDir, Long.MAX_VALUE - (1024 * 1024 * 200))); // Subtract buffer
                                                                                                      // to avoid
                                                                                                      // overflow issues
                                                                                                      // if logic
                                                                                                      // changes
    }

    public void testNonExistentPath() {
        // Test with a path that definitely doesn't exist, but whose parent does
        File cur = new File(".");
        File nonExistent = new File(cur, "this_file_does_not_exist_" + System.currentTimeMillis());

        long space = DiskSpaceValidator.getUsableSpace(nonExistent);
        assertTrue("Should be able to find space for non-existent file by checking parent", space > 0);
    }

    public void testReadableSpaceInfo() {
        File currentDir = new File(".");
        String info = DiskSpaceValidator.getReadableSpaceInfo(currentDir);
        assertNotNull(info);
        assertTrue("Info string should contain 'Available'", info.contains("Available"));
    }

    public void testLargeFileWhenSpaceUnknown() {
        // This tests the conservative approach for large files when space can't be
        // determined
        // Hard to test -1 scenario directly without mocking
        // but we can at least document the expected behavior

        // Test that small files (under 50 MB) would pass
        File currentDir = new File(".");
        assertTrue("Small files should be allowed",
                DiskSpaceValidator.hasEnoughSpace(currentDir, 10 * 1024 * 1024)); // 10 MB
    }

    public void testHasEnoughSpaceWithNull() {
        assertFalse("Should return false for null path",
                DiskSpaceValidator.hasEnoughSpace(null, 1000));
    }

    public void testSafetyMargin() {
        File currentDir = new File(".");
        long available = DiskSpaceValidator.getUsableSpace(currentDir);

        // Request available space minus 5 MB
        // Validator adds 10 MB safety margin, so total needed = available - 5 MB + 10
        // MB = available + 5 MB
        // This exceeds available space, so should fail

        if (available > 20 * 1024 * 1024) { // Only test if we have enough space to work with
            long requestSize = available - (5 * 1024 * 1024); // Request (available - 5 MB)

            // After adding 10 MB safety margin, this becomes (available + 5 MB), which
            // should fail
            assertFalse("Should account for safety margin",
                    DiskSpaceValidator.hasEnoughSpace(currentDir, requestSize));
        }
    }
}
