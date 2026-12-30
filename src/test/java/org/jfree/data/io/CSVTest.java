/* ======================================================
 * JFreeChart : a chart library for the Java(tm) platform
 * ======================================================
 *
 * (C) Copyright 2000-present, by David Gilbert and Contributors.
 *
 * Project Info:  https://www.jfree.org/jfreechart/index.html
 *
 * This library is free software; you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation; either version 2.1 of the License, or
 * (at your option) any later version.
 *
 * This library is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General Public
 * License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with this library; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301,
 * USA.
 *
 * [Oracle and Java are registered trademarks of Oracle and/or its affiliates. 
 * Other names may be trademarks of their respective owners.]
 *
 * ------------
 * CSVTest.java
 * ------------
 * (C) Copyright 2026-present, by David Gilbert and Contributors.
 *
 * Original Author:  Keerthana KT;
 * Contributor(s):   -;
 *
 */

package org.jfree.data.io;

import java.io.IOException;
import java.io.StringReader;

import org.jfree.data.category.CategoryDataset;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the {@link CSV} class.
 */
public class CSVTest {

    private static final double EPSILON = 0.0000000001;

    /**
     * A simple file with no text delimiters.
     */
    @Test
    public void testReadCategoryDataset() throws IOException {
        CategoryDataset dataset = new CSV().readCategoryDataset(
                new StringReader(",Jan,Feb\nR1,1.0,2.0\n"));
        assertEquals(1, dataset.getRowCount());
        assertEquals(2, dataset.getColumnCount());
        assertEquals("R1", dataset.getRowKey(0));
        assertEquals(1.0, dataset.getValue("R1", "Jan").doubleValue(),
                EPSILON);
        assertEquals(2.0, dataset.getValue("R1", "Feb").doubleValue(),
                EPSILON);
    }

    /**
     * A column key that is enclosed in text delimiters and contains the field
     * delimiter is a single field, so the values that follow it on each row
     * must line up with the keys the first line declares.
     */
    @Test
    public void testColumnKeyContainingFieldDelimiter() throws IOException {
        CategoryDataset dataset = new CSV().readCategoryDataset(
                new StringReader(",\"Region, North\",Total\nJan,100.0,200.0\n"));
        assertEquals(2, dataset.getColumnCount());
        assertEquals("Region, North", dataset.getColumnKey(0));
        assertEquals("Total", dataset.getColumnKey(1));
        assertEquals(100.0,
                dataset.getValue("Jan", "Region, North").doubleValue(),
                EPSILON);
        assertEquals(200.0, dataset.getValue("Jan", "Total").doubleValue(),
                EPSILON);
    }

    /**
     * A row key that is enclosed in text delimiters and contains the field
     * delimiter is also a single field.
     */
    @Test
    public void testRowKeyContainingFieldDelimiter() throws IOException {
        CategoryDataset dataset = new CSV().readCategoryDataset(
                new StringReader(",Jan,Feb\n\"Smith, John\",1.0,2.0\n"));
        assertEquals(1, dataset.getRowCount());
        assertEquals("Smith, John", dataset.getRowKey(0));
        assertEquals(1.0,
                dataset.getValue("Smith, John", "Jan").doubleValue(), EPSILON);
        assertEquals(2.0,
                dataset.getValue("Smith, John", "Feb").doubleValue(), EPSILON);
    }

    /**
     * The delimiters are configurable, so the same applies to a reader that
     * was created with a semi-colon and a single quote.
     */
    @Test
    public void testAlternativeDelimiters() throws IOException {
        CategoryDataset dataset = new CSV(';', '\'').readCategoryDataset(
                new StringReader(";'A;B';C\nR1;1.0;2.0\n"));
        assertEquals(2, dataset.getColumnCount());
        assertEquals("A;B", dataset.getColumnKey(0));
        assertEquals("C", dataset.getColumnKey(1));
        assertEquals(2.0, dataset.getValue("R1", "C").doubleValue(), EPSILON);
    }

}
