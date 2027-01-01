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

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.PathIterator;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;

import org.jfree.chart.TestUtils;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.data.xy.DefaultXYDataset;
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
        // Equal range values must not produce a zero interpolation interval.
        BufferedImage image = new BufferedImage(100, 100,
                BufferedImage.TYPE_INT_RGB);
        PathIterator path = drawHorizontal(image, new double[][] {
                {0, 1, 2}, {1, 1, 3}}).seriesPath.getPathIterator(null);
        double[] point = new double[2];
        // The three knots and the midpoint of each spline segment.
        double[] expectedX = {25, 20.3125, 25, 45.3125, 75};
        for (int i = 0; i < expectedX.length; i++) {
            assertFalse(path.isDone());
            path.currentSegment(point);
            assertEquals(100 - 25 * i, point[1], 0.001);
            assertEquals(expectedX[i], point[0], 0.001);
            path.next();
        }
        assertTrue(path.isDone());
    }

    @Test
    public void testHorizontalTwoPointFillClosesAtRangeBaseline() {
        BufferedImage image = new BufferedImage(100, 100,
                BufferedImage.TYPE_INT_RGB);
        drawHorizontal(image, new double[][] {{0, 2}, {3, 3}});
        assertEquals(Color.RED.getRGB(), image.getRGB(20, 50));
        assertEquals(Color.BLACK.getRGB(), image.getRGB(90, 50));
    }

    private XYSplineRenderer.XYSplineState drawHorizontal(BufferedImage image,
            double[][] values) {
        DefaultXYDataset<String> data = new DefaultXYDataset<>();
        data.addSeries("S", values);
        NumberAxis domain = new NumberAxis();
        domain.setRange(0, 2);
        NumberAxis range = new NumberAxis();
        range.setRange(0, 4);
        XYSplineRenderer renderer = new XYSplineRenderer(2,
                XYSplineRenderer.FillType.TO_ZERO);
        renderer.setSeriesFillPaint(0, Color.RED);
        XYPlot<String> plot = new XYPlot<>(data, domain, range, renderer);
        plot.setOrientation(PlotOrientation.HORIZONTAL);
        Graphics2D g2 = image.createGraphics();
        try {
            Rectangle2D area = new Rectangle2D.Double(0, 0, 100, 100);
            XYSplineRenderer.XYSplineState state = (XYSplineRenderer.XYSplineState)
                    renderer.initialise(g2, area, plot, data, null);
            for (int i = 0; i < data.getItemCount(0); i++) {
                renderer.drawPrimaryLineAsPath(state, g2, plot, data, 0, 0, i,
                        domain, range, area);
            }
            return state;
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
