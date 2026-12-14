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
 * ------------------------------------------------
 * DynamicDriveToolTipTagFragmentGeneratorTest.java
 * ------------------------------------------------
 * (C) Copyright 2009-present, by David Gilbert and Contributors.
 *
 * Original Author:  David Gilbert;
 * Contributor(s):   -;
 *
 * Changes
 * -------
 * 25-Mar-2009 : Version 1 (DG);
 *
 */

package org.jfree.chart.imagemap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link DynamicDriveToolTipTagFragmentGenerator} class.
 */
public class DynamicDriveToolTipTagFragmentGeneratorTest {

    /**
     * Some checks for the generateURLFragment() method.
     */
    @Test
    public void testGenerateURLFragment() {
        DynamicDriveToolTipTagFragmentGenerator g
                = new DynamicDriveToolTipTagFragmentGenerator();
        assertEquals(" onMouseOver=\"return stm(['','abc'],Style[1]);\""
                + " onMouseOut=\"return htm();\"",
                g.generateToolTipFragment("abc"));
        assertEquals(" onMouseOver=\"return stm(['',"
                + "'It&#092;&#39;s &#092;&quot;A&#092;&quot;, 100.0'],"
                + "Style[1]);\" onMouseOut=\"return htm();\"",
                g.generateToolTipFragment("It\'s \"A\", 100.0"));
    }

    /**
     * A character reference in the tooltip text must not survive into the
     * attribute value, otherwise the HTML parser decodes it back into the
     * apostrophe that closes the JavaScript string literal.  The title is
     * written to the same attribute, so it is escaped the same way.
     */
    @Test
    public void testGenerateToolTipFragmentEscapesCharacterReferences() {
        DynamicDriveToolTipTagFragmentGenerator g
                = new DynamicDriveToolTipTagFragmentGenerator();
        assertEquals(" onMouseOver=\"return stm(['',"
                + "'a&amp;#39;);alert(1);//'],Style[1]);\""
                + " onMouseOut=\"return htm();\"",
                g.generateToolTipFragment("a&#39;);alert(1);//"));
        g = new DynamicDriveToolTipTagFragmentGenerator("A\"B", 2);
        assertEquals(" onMouseOver=\"return stm(['A&#092;&quot;B','x'],"
                + "Style[2]);\" onMouseOut=\"return htm();\"",
                g.generateToolTipFragment("x"));
    }

}
