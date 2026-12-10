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
 */

package org.jfree.chart.swing;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import javax.swing.SwingUtilities;

import org.jfree.chart.ChartRenderingInfo;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.XYPlot;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ChartPanelBufferTest {

    @Test
    public void testPaintWithRotatedNonUniformScale() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            List<AffineTransform> chartTransforms = new ArrayList<>();
            XYPlot<String> plot = new XYPlot<>();
            plot.setBackgroundPaint(Color.RED);
            JFreeChart chart = new JFreeChart(plot) {
                @Override
                public void draw(Graphics2D g2, Rectangle2D chartArea,
                        Point2D anchor, ChartRenderingInfo info) {
                    chartTransforms.add(g2.getTransform());
                    super.draw(g2, chartArea, anchor, info);
                }
            };
            chart.setBackgroundPaint(Color.RED);
            ChartPanel panel = new ChartPanel(chart, 120, 80, 1, 1, 3000, 2000,
                    true, false, false, false, false, false, false);
            panel.setSize(120, 80);

            BufferedImage image = new BufferedImage(120, 360, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = image.createGraphics();
            try {
                g2.setTransform(new AffineTransform(0.0, -3.0, 1.5, 0.0, 0.0, 360.0));
                panel.paint(g2);
            } finally {
                g2.dispose();
            }

            assertEquals(List.of(AffineTransform.getScaleInstance(3.0, 1.5)),
                    chartTransforms);
            assertEquals(Color.RED.getRGB(), image.getRGB(60, 180));
        });
    }
}
