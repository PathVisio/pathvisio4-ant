/*******************************************************************************
 * PathVisio, a tool for data visualization and analysis using biological pathways
 * Copyright 2006-2022 BiGCaT Bioinformatics, WikiPathways
 * 
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License.  You may obtain a copy
 * of the License at
 * 
 *   http://www.apache.org/licenses/LICENSE-2.0
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.  See the
 * License for the specific language governing permissions and limitations under
 * the License.
 ******************************************************************************/
package org.pathvisio.core.util;

import java.io.File;
import java.text.DecimalFormat;

/**
 * Utility class for checking available disk space.
 */
public class DiskSpaceValidator {

    private static final long SAFETY_BUFFER_BYTES = 10 * 1024 * 1024; // 10 MB

    /**
     * Checks if there is enough space on the disk partition containing the
     * specified path.
     * 
     * @param path              The file or directory path to check space for
     * @param requiredSizeBytes The estimated size required for the operation
     * @return true if there is enough space, false if there is insufficient space
     *         or if space cannot be determined for large files (>50 MB)
     */
    public static boolean hasEnoughSpace(File path, long requiredSizeBytes) {
        if (path == null) {
            return false;
        }

        long usableSpace = getUsableSpace(path);

        // If we couldn't determine space, a warning is printed and we proceed anyway
        if (usableSpace == -1) {
            // Can't verify, warn user
            System.err.println("Warning: Could not determine available disk space for " + path);
            // For now, let's be conservative and say we DON'T have space
            // unless the file is tiny
            if (requiredSizeBytes > 50 * 1024 * 1024) { // > 50 MB
                return false; // too risky, block it
            }
            return true; // small file, probably fine
        }
        long totalNeeded = requiredSizeBytes + SAFETY_BUFFER_BYTES;
        if (usableSpace < totalNeeded) {
            // Not enough space
            return false;
        }
        // We have enough space
        return true;

    }

    /**
     * Gets the usable space on the partition containing the given path.
     * Walks up the directory tree if the path itself doesn't exist.
     * 
     * @param path The path to check
     * @return The usable space in bytes, or -1 if it cannot be determined
     */
    public static long getUsableSpace(File path) {
        if (path == null) {
            return -1;
        }

        File current = path;

        // If path is a string representation that hasn't been created yet,
        // we might need to find the nearest existing parent
        while (current != null && !current.exists()) {
            current = current.getParentFile();
        }

        if (current == null) {
            // Try to fallback to user home or roots if provided path was totally invalid
            // relative path
            // But for now, returning -1 is safer as per spec "fail-safe"
            return -1;
        }

        try {
            // getUsableSpace() returns 0 if the abstract path name does not name a
            // partition.
            // But we've walked up to an existing file/dir, so it should work.
            return current.getUsableSpace();
        } catch (SecurityException e) {
            return -1;
        }
    }

    /**
     * Returns a human readable string describing the available and total space.
     * 
     * @param path The path to check
     * @return A formatted string, e.g. "Available: 50 MB / Total: 500 GB"
     */
    public static String getReadableSpaceInfo(File path) {
        long available = getUsableSpace(path);

        if (available == -1) {
            return "Available space: Unknown";
        }

        return "Available: " + formatSize(available);
    }

    private static String formatSize(long size) {
        if (size <= 0)
            return "0 B";
        final String[] units = new String[] { "B", "KB", "MB", "GB", "TB" };
        int digitGroups = (int) (Math.log10(size) / Math.log10(1024));
        return new DecimalFormat("#,##0.#").format(size / Math.pow(1024, digitGroups)) + " " + units[digitGroups];
    }
}
