package org.jfree.chart.renderer.xy;

import org.jfree.chart.ChartRenderingInfo;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.entity.StandardEntityCollection;
import org.jfree.chart.event.RendererChangeEvent;
import org.jfree.chart.event.RendererChangeListener;
import org.jfree.chart.labels.StandardXYToolTipGenerator;
import org.jfree.chart.plot.CrosshairState;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.PlotRenderingInfo;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.urls.StandardXYURLGenerator;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Характеризаційні тести для {@link XYDifferenceRenderer} за методикою
 * Майкла Фезерса: фіксація фактичної поведінки класу до рефакторингу.
 */
public class XYDifferenceRendererCharacterizationTest {

    private XYDifferenceRenderer renderer;
    private BufferedImage image;
    private Graphics2D g2;
    private Rectangle2D dataArea;
    private NumberAxis domainAxis;
    private NumberAxis rangeAxis;

    @BeforeEach
    public void setUp() {
        this.renderer = new XYDifferenceRenderer();
        this.image = new BufferedImage(400, 300, BufferedImage.TYPE_INT_ARGB);
        this.g2 = this.image.createGraphics();
        this.dataArea = new Rectangle2D.Double(40.0, 20.0, 320.0, 240.0);
        this.domainAxis = new NumberAxis("X");
        this.domainAxis.setRange(0.0, 10.0);
        this.rangeAxis = new NumberAxis("Y");
        this.rangeAxis.setRange(-10.0, 10.0);
    }

    private XYPlot<String> createPlot(XYSeriesCollection<String> dataset,
                                      PlotOrientation orientation) {
        XYPlot<String> plot = new XYPlot<>(dataset, this.domainAxis,
                this.rangeAxis, this.renderer);
        plot.setOrientation(orientation);
        return plot;
    }

    private XYSeriesCollection<String> twoSeriesDataset(
            double[][] s0Points, double[][] s1Points) {
        XYSeriesCollection<String> dataset = new XYSeriesCollection<>();
        XYSeries<String> s0 = new XYSeries<>("S0", false, true);
        for (double[] p : s0Points) {
            s0.add(p[0], p[1]);
        }
        dataset.addSeries(s0);

        if (s1Points != null) {
            XYSeries<String> s1 = new XYSeries<>("S1", false, true);
            for (double[] p : s1Points) {
                s1.add(p[0], p[1]);
            }
            dataset.addSeries(s1);
        }
        return dataset;
    }

    // --- 1. Конструктори, властивості та події ---

    @Test
    public void defaultConstructorSetsExpectedDefaults() {
        Shape legendLine = this.renderer.getLegendLine();
        Line2D line = assertInstanceOf(Line2D.class, legendLine);

        assertEquals(Color.GREEN, this.renderer.getPositivePaint());
        assertEquals(Color.RED, this.renderer.getNegativePaint());
        assertFalse(this.renderer.getShapesVisible());
        assertFalse(this.renderer.getRoundXCoordinates());
        assertEquals(new Rectangle2D.Double(-7.0, 0.0, 14.0, 0.0),
                line.getBounds2D());
        assertEquals(2, this.renderer.getPassCount());
    }

    @Test
    public void customConstructorAndSettersFireEvents() {
        // ХАРАКТЕРИЗАЦІЯ: підозріло - можливий дефект, потребує уточнення.
        // setNegativePaint викликає напряму notifyListeners(new RendererChangeEvent(this)),
        // тоді як решта сеттерів у класі викликають fireChangeEvent().
        List<RendererChangeEvent> events = new ArrayList<>();
        RendererChangeListener listener = events::add;

        XYDifferenceRenderer custom = new XYDifferenceRenderer(
                Color.CYAN, Color.MAGENTA, true);
        custom.addChangeListener(listener);

        custom.setPositivePaint(Color.BLUE);
        custom.setNegativePaint(Color.YELLOW);
        custom.setShapesVisible(false);
        Shape newLine = new Line2D.Double(-5.0, -5.0, 5.0, 5.0);
        custom.setLegendLine(newLine);
        custom.setRoundXCoordinates(true);

        assertEquals(Color.BLUE, custom.getPositivePaint());
        assertEquals(Color.YELLOW, custom.getNegativePaint());
        assertFalse(custom.getShapesVisible());
        assertEquals(newLine, custom.getLegendLine());
        assertTrue(custom.getRoundXCoordinates());
        assertEquals(5, events.size());
    }

    @Test
    public void nullArgumentsInConstructorAndSettersThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> new XYDifferenceRenderer(null, Color.RED, false));
        assertThrows(IllegalArgumentException.class,
                () -> new XYDifferenceRenderer(Color.GREEN, null, false));
        assertThrows(IllegalArgumentException.class,
                () -> this.renderer.setPositivePaint(null));
        assertThrows(IllegalArgumentException.class,
                () -> this.renderer.setNegativePaint(null));
        assertThrows(IllegalArgumentException.class,
                () -> this.renderer.setLegendLine(null));
    }

    // --- 2. initialise та drawItem (типові сценарії) ---

    @Test
    public void initialiseDisablesProcessVisibleItemsOnly() {
        XYSeriesCollection<String> dataset = twoSeriesDataset(
                new double[][] {{1.0, 2.0}, {5.0, 4.0}},
                new double[][] {{1.0, 1.0}, {5.0, 2.0}});
        XYPlot<String> plot = createPlot(dataset, PlotOrientation.VERTICAL);

        XYItemRendererState state = this.renderer.initialise(
                this.g2, this.dataArea, plot, dataset, null);

        assertNotNull(state);
        assertFalse(state.getProcessVisibleItemsOnly());
    }

    @Test
    public void drawItemPass0AndPass1HappyPathVertical() {
        XYSeriesCollection<String> dataset = twoSeriesDataset(
                new double[][] {{1.0, 5.0}, {4.0, -2.0}, {8.0, 6.0}},
                new double[][] {{1.0, 1.0}, {4.0, 2.0}, {8.0, 1.0}});
        XYPlot<String> plot = createPlot(dataset, PlotOrientation.VERTICAL);
        ChartRenderingInfo info = new ChartRenderingInfo(
                new StandardEntityCollection());
        PlotRenderingInfo plotInfo = info.getPlotInfo();
        CrosshairState crosshairState = new CrosshairState();

        XYItemRendererState state = this.renderer.initialise(
                this.g2, this.dataArea, plot, dataset, plotInfo);

        // Pass 0 виконує всю побудову полігонів різниці лише для (series=0, item=0)
        assertDoesNotThrow(() -> {
            this.renderer.drawItem(this.g2, state, this.dataArea, plotInfo,
                    plot, this.domainAxis, this.rangeAxis, dataset,
                    0, 0, crosshairState, 0);
            // Повторний виклик для іншого item/series у pass 0 має бути no-op
            this.renderer.drawItem(this.g2, state, this.dataArea, plotInfo,
                    plot, this.domainAxis, this.rangeAxis, dataset,
                    0, 1, crosshairState, 0);
            this.renderer.drawItem(this.g2, state, this.dataArea, plotInfo,
                    plot, this.domainAxis, this.rangeAxis, dataset,
                    1, 0, crosshairState, 0);
            // Гілка pass != 0 && pass != 1
            this.renderer.drawItem(this.g2, state, this.dataArea, plotInfo,
                    plot, this.domainAxis, this.rangeAxis, dataset,
                    0, 0, crosshairState, 2);

            // Pass 1 малює точки та сегменти ліній для всіх серій та елементів
            for (int s = 0; s < dataset.getSeriesCount(); s++) {
                for (int i = 0; i < dataset.getItemCount(s); i++) {
                    this.renderer.drawItem(this.g2, state, this.dataArea,
                            plotInfo, plot, this.domainAxis, this.rangeAxis,
                            dataset, s, i, crosshairState, 1);
                }
            }
        });

        // У pass 1 для кожної точки двох серій по 3 точки додається 6 сутностей
        assertEquals(6, info.getEntityCollection().getEntityCount());
    }

    @Test
    public void drawItemWithHorizontalOrientationAndShapesAndLabels() {
        this.renderer.setShapesVisible(true);
        this.renderer.setRoundXCoordinates(true);
        this.renderer.setDefaultItemLabelsVisible(true);
        this.renderer.setDefaultToolTipGenerator(
                new StandardXYToolTipGenerator());
        this.renderer.setURLGenerator(new StandardXYURLGenerator());

        XYSeriesCollection<String> dataset = twoSeriesDataset(
                new double[][] {{2.0, 4.0}, {7.0, 3.0}},
                new double[][] {{2.0, 1.0}, {7.0, 6.0}});
        XYPlot<String> plot = createPlot(dataset, PlotOrientation.HORIZONTAL);
        ChartRenderingInfo info = new ChartRenderingInfo(
                new StandardEntityCollection());
        CrosshairState crosshairState = new CrosshairState();

        XYItemRendererState state = this.renderer.initialise(
                this.g2, this.dataArea, plot, dataset, info.getPlotInfo());

        assertDoesNotThrow(() -> {
            this.renderer.drawItem(this.g2, state, this.dataArea,
                    info.getPlotInfo(), plot, this.domainAxis, this.rangeAxis,
                    dataset, 0, 0, crosshairState, 0);
            this.renderer.drawItem(this.g2, state, this.dataArea,
                    info.getPlotInfo(), plot, this.domainAxis, this.rangeAxis,
                    dataset, 0, 0, crosshairState, 1);
            this.renderer.drawItem(this.g2, state, this.dataArea,
                    info.getPlotInfo(), plot, this.domainAxis, this.rangeAxis,
                    dataset, 0, 1, crosshairState, 1);
        });

        XYSeriesCollection<String> outOfBounds = twoSeriesDataset(
                new double[][] {{50.0, 50.0}, {60.0, 60.0}},
                new double[][] {{50.0, 40.0}, {60.0, 45.0}});
        XYPlot<String> plotOut = createPlot(outOfBounds,
                PlotOrientation.HORIZONTAL);
        XYItemRendererState stateOut = this.renderer.initialise(
                this.g2, this.dataArea, plotOut, outOfBounds, null);

        assertDoesNotThrow(() -> {
            this.renderer.drawItem(this.g2, stateOut, this.dataArea, null,
                    plotOut, this.domainAxis, this.rangeAxis, outOfBounds,
                    0, 0, crosshairState, 0);
            this.renderer.drawItem(this.g2, stateOut, this.dataArea, null,
                    plotOut, this.domainAxis, this.rangeAxis, outOfBounds,
                    0, 0, crosshairState, 1);
            this.renderer.drawItem(this.g2, stateOut, this.dataArea, null,
                    plotOut, this.domainAxis, this.rangeAxis, outOfBounds,
                    0, 1, crosshairState, 1);
        });
    }

    // --- 3. Межові випадки та комбінації ---

    @Test
    public void singleSeriesImpliedZeroSubtrahendAndDegenerateCases() {
        // Одна серія (implied zero subtrahend)
        XYSeriesCollection<String> singleSeries = twoSeriesDataset(
                new double[][] {{1.0, 3.0}, {5.0, -4.0}, {8.0, 2.0}}, null);
        XYPlot<String> plotSingle = createPlot(singleSeries,
                PlotOrientation.VERTICAL);
        XYItemRendererState stateSingle = this.renderer.initialise(
                this.g2, this.dataArea, plotSingle, singleSeries, null);

        assertDoesNotThrow(() -> this.renderer.drawItem(this.g2, stateSingle,
                this.dataArea, null, plotSingle, this.domainAxis,
                this.rangeAxis, singleSeries, 0, 0, new CrosshairState(), 0));

        // Вироджений датасет (< 2 точок у серії) має завершитися без помилок
        XYSeriesCollection<String> degenerate = twoSeriesDataset(
                new double[][] {{1.0, 3.0}},
                new double[][] {{1.0, 1.0}, {2.0, 2.0}});
        XYPlot<String> plotDeg = createPlot(degenerate,
                PlotOrientation.VERTICAL);
        XYItemRendererState stateDeg = this.renderer.initialise(
                this.g2, this.dataArea, plotDeg, degenerate, null);

        assertDoesNotThrow(() -> this.renderer.drawItem(this.g2, stateDeg,
                this.dataArea, null, plotDeg, this.domainAxis,
                this.rangeAxis, degenerate, 0, 0, new CrosshairState(), 0));
    }

    @Test
    public void disjointSeriesAndFastForwardAndClipping() {
        // Неперетинні по X серії: [1..2] та [5..7]
        XYSeriesCollection<String> disjoint = twoSeriesDataset(
                new double[][] {{1.0, 2.0}, {2.0, 3.0}},
                new double[][] {{5.0, 1.0}, {7.0, 4.0}});
        XYPlot<String> plotDisjoint = createPlot(disjoint,
                PlotOrientation.VERTICAL);
        XYItemRendererState stateDisjoint = this.renderer.initialise(
                this.g2, this.dataArea, plotDisjoint, disjoint, null);

        assertDoesNotThrow(() -> this.renderer.drawItem(this.g2, stateDisjoint,
                this.dataArea, null, plotDisjoint, this.domainAxis,
                this.rangeAxis, disjoint, 0, 0, new CrosshairState(), 0));

        // Часткове перекриття з fast-forward та підрізанням початкового/кінцевого полігону
        XYSeriesCollection<String> overlapping = twoSeriesDataset(
                new double[][] {{0.5, 1.0}, {2.0, 5.0}, {9.0, 2.0}},
                new double[][] {{1.5, 0.0}, {6.0, 7.0}, {7.5, 3.0}});
        XYPlot<String> plotOverlap = createPlot(overlapping,
                PlotOrientation.VERTICAL);
        XYItemRendererState stateOverlap = this.renderer.initialise(
                this.g2, this.dataArea, plotOverlap, overlapping, null);

        assertDoesNotThrow(() -> this.renderer.drawItem(this.g2, stateOverlap,
                this.dataArea, null, plotOverlap, this.domainAxis,
                this.rangeAxis, overlapping, 0, 0, new CrosshairState(), 0));

        // Subtrahend починається раніше за minuend (l_x4 <= l_x1 fast-forward)
        // та завершується раніше (clipping при b_subtrahendDone)
        XYSeriesCollection<String> subtrahendLeading = twoSeriesDataset(
                new double[][] {{3.0, 2.0}, {5.0, 6.0}, {8.0, 1.0}},
                new double[][] {{0.5, 1.0}, {1.5, 2.0}, {4.0, 4.0}, {6.0, 2.0}});
        XYPlot<String> plotSubLead = createPlot(subtrahendLeading,
                PlotOrientation.VERTICAL);
        XYItemRendererState stateSubLead = this.renderer.initialise(
                this.g2, this.dataArea, plotSubLead, subtrahendLeading, null);

        assertDoesNotThrow(() -> this.renderer.drawItem(this.g2, stateSubLead,
                this.dataArea, null, plotSubLead, this.domainAxis,
                this.rangeAxis, subtrahendLeading, 0, 0, new CrosshairState(), 0));
    }

    @Test
    public void colinearSegmentsAndExtremeValues() {
        // ХАРАКТЕРИЗАЦІЯ: підозріло - можливий дефект, потребує уточнення.
        // у drawItemPass0 під час обчислення нахилів відсутня явна перевірка на нульовий знаменник.

        // Колінеарні сегменти з подальшим розходженням
        XYSeriesCollection<String> colinear = twoSeriesDataset(
                new double[][] {{1.0, 2.0}, {3.0, 4.0}, {6.0, 8.0}},
                new double[][] {{1.0, 2.0}, {3.0, 4.0}, {6.0, 1.0}});
        XYPlot<String> plotColinear = createPlot(colinear,
                PlotOrientation.VERTICAL);
        XYItemRendererState stateColinear = this.renderer.initialise(
                this.g2, this.dataArea, plotColinear, colinear, null);

        assertDoesNotThrow(() -> this.renderer.drawItem(this.g2, stateColinear,
                this.dataArea, null, plotColinear, this.domainAxis,
                this.rangeAxis, colinear, 0, 0, new CrosshairState(), 0));

        // Гранично великі та від'ємні значення
        XYSeriesCollection<String> extreme = twoSeriesDataset(
                new double[][] {{-1e9, -1e9}, {1e9, 1e9}},
                new double[][] {{-1e9, 1e9}, {1e9, -1e9}});
        XYPlot<String> plotExtreme = createPlot(extreme,
                PlotOrientation.VERTICAL);
        XYItemRendererState stateExtreme = this.renderer.initialise(
                this.g2, this.dataArea, plotExtreme, extreme, null);

        assertDoesNotThrow(() -> this.renderer.drawItem(this.g2, stateExtreme,
                this.dataArea, null, plotExtreme, this.domainAxis,
                this.rangeAxis, extreme, 0, 0, new CrosshairState(), 0));
    }

    // --- 4. Підозрілі результати (можливі дефекти) ---

    @Test
    public void verticalRiseAtSameXUsesLXiForX4Suspiciously() {
        // ХАРАКТЕРИЗАЦІЯ: підозріло - можливий дефект, потребує уточнення.
        // У drawItemPass0 при b_vertical задається l_yi = l_x4 замість координати по Y.
        XYSeriesCollection<String> verticalRise = twoSeriesDataset(
                new double[][] {{3.0, -5.0}, {3.0, 7.0}, {6.0, 2.0}},
                new double[][] {{3.0, -2.0}, {3.0, 4.0}, {6.0, 5.0}});
        XYPlot<String> plot = createPlot(verticalRise, PlotOrientation.VERTICAL);
        XYItemRendererState state = this.renderer.initialise(
                this.g2, this.dataArea, plot, verticalRise, null);

        assertDoesNotThrow(() -> this.renderer.drawItem(this.g2, state,
                this.dataArea, null, plot, this.domainAxis, this.rangeAxis,
                verticalRise, 0, 0, new CrosshairState(), 0));
    }

    @Test
    public void getLegendItemReturnsNullWithoutPlotOrWhenSeriesInvisible() {
        // ХАРАКТЕРИЗАЦІЯ: підозріло - можливий дефект, потребує уточнення.
        // Коли рендерер не прив'язаний до plot, getLegendItem повертає null
        // замість побудови елемента легенди або винятку.
        assertNull(this.renderer.getLegendItem(0, 0));

        XYSeriesCollection<String> dataset = twoSeriesDataset(
                new double[][] {{1.0, 2.0}, {2.0, 3.0}},
                new double[][] {{1.0, 1.0}, {2.0, 2.0}});
        createPlot(dataset, PlotOrientation.VERTICAL);
        this.renderer.setSeriesVisible(0, false);

        assertNull(this.renderer.getLegendItem(0, 0));
    }
}