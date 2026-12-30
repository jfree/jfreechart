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
 * -------------------------
 * XYSplineRendererTest.java
 * -------------------------
 * (C) Copyright 2007-present, by David Gilbert and Contributors.
 *
 * Original Author:  David Gilbert;
 * Contributor(s):   -;
 *
 */

package org.jfree.chart.renderer.xy;

import java.awt.Graphics2D;
import java.awt.geom.PathIterator;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;

import org.jfree.chart.TestUtils;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import org.jfree.chart.util.GradientPaintTransformType;
import org.jfree.chart.util.StandardGradientPaintTransformer;
import org.jfree.chart.internal.CloneUtils;
import org.jfree.chart.api.PublicCloneable;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the {@link XYSplineRenderer} class.
 */
public class XYSplineRendererTest {

    @Test
    public void testHorizontalSplineWithRepeatedRangeValues() {
        XYSeries series = new XYSeries("S");
        series.add(0, 1);
        series.add(1, 1);
        series.add(2, 2);
        XYSeriesCollection data = new XYSeriesCollection(series);
        NumberAxis domain = new NumberAxis();
        NumberAxis range = new NumberAxis();
        domain.setRange(0, 2);
        range.setRange(0, 2);
        XYSplineRenderer renderer = new XYSplineRenderer(2);
        XYPlot plot = new XYPlot(data, domain, range, renderer);
        plot.setOrientation(PlotOrientation.HORIZONTAL);
        Rectangle2D area = new Rectangle2D.Double(0, 0, 100, 100);
        Graphics2D g2 = new BufferedImage(100, 100,
                BufferedImage.TYPE_INT_ARGB).createGraphics();
        try {
            XYSplineRenderer.XYSplineState state = (XYSplineRenderer.XYSplineState)
                    renderer.initialise(g2, area, plot, data, null);
            for (int i = 0; i < series.getItemCount(); i++) {
                renderer.drawPrimaryLineAsPath(state, g2, plot, data, 0,
                        0, i, domain, range, area);
            }
            PathIterator path = state.seriesPath.getPathIterator(null);
            double[] point = new double[2];
            // Two segments per interval, including the flat first pair.
            for (int i = 0; i <= 4; i++) {
                assertFalse(path.isDone());
                path.currentSegment(point);
                assertEquals(100 - 25 * i, point[1], 0.001);
                assertTrue(Double.isFinite(point[0]));
                if (i % 2 == 0) {
                    assertEquals(i == 4 ? 100 : 50, point[0], 0.001);
                }
                path.next();
            }
            assertTrue(path.isDone());
        } finally {
            g2.dispose();
        }
    }

    /**
     * Test that the equals() method distinguishes all fields.
     */
    @Test
    public void testEquals() {
        XYSplineRenderer r1 = new XYSplineRenderer();
        XYSplineRenderer r2 = new XYSplineRenderer();
        assertEquals(r1, r2);
        assertEquals(r2, r1);

        r1.setPrecision(9);
        assertNotEquals(r1, r2);
        r2.setPrecision(9);
        assertEquals(r1, r2);
        
        r1.setFillType(XYSplineRenderer.FillType.TO_ZERO);
        assertNotEquals(r1, r2);
        r2.setFillType(XYSplineRenderer.FillType.TO_ZERO);
        assertEquals(r1, r2);
        
        r1.setGradientPaintTransformer(null);
        assertNotEquals(r1, r2);
        r2.setGradientPaintTransformer(null);
        assertEquals(r1, r2);
        
        r1.setGradientPaintTransformer(new StandardGradientPaintTransformer(
                GradientPaintTransformType.HORIZONTAL));
        assertNotEquals(r1, r2);
        r2.setGradientPaintTransformer(new StandardGradientPaintTransformer(
                GradientPaintTransformType.HORIZONTAL));
        assertEquals(r1, r2);
    }

    /**
     * Two objects that are equal are required to return the same hashCode.
     */
    @Test
    public void testHashcode() {
        XYSplineRenderer r1 = new XYSplineRenderer();
        XYSplineRenderer r2 = new XYSplineRenderer();
        assertEquals(r1, r2);
        int h1 = r1.hashCode();
        int h2 = r2.hashCode();
        assertEquals(h1, h2);
    }

    /**
     * Confirm that cloning works.
     */
    @Test
    public void testCloning() throws CloneNotSupportedException {
        Rectangle2D legendShape = new Rectangle2D.Double(1.0, 2.0, 3.0, 4.0);
        XYSplineRenderer r1 = new XYSplineRenderer();
        r1.setLegendLine(legendShape);
        XYSplineRenderer r2 = CloneUtils.clone(r1);
        assertNotSame(r1, r2);
        assertSame(r1.getClass(), r2.getClass());
        assertEquals(r1, r2);
    }

    /**
     * Verify that this class implements {@link PublicCloneable}.
     */
    @Test
    public void testPublicCloneable() {
        XYSplineRenderer r1 = new XYSplineRenderer();
        assertTrue(r1 instanceof PublicCloneable);
    }

    /**
     * Serialize an instance, restore it, and check for equality.
     */
    @Test
    public void testSerialization() {
        XYSplineRenderer r1 = new XYSplineRenderer();
        XYSplineRenderer r2 = TestUtils.serialised(r1);
        assertEquals(r1, r2);
    }

}
