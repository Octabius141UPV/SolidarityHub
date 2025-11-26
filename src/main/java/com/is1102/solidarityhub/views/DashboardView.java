package com.is1102.solidarityhub.views;

import com.is1102.solidarityhub.layerbackend.dtos.*;
import com.is1102.solidarityhub.layerbackend.models.DiaSemana;
import com.is1102.solidarityhub.layerbackend.models.Urgencia;
import com.is1102.solidarityhub.patterns.template.*;
import com.is1102.solidarityhub.service.DashboardService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.charts.Chart;
import com.vaadin.flow.component.charts.model.*;

import java.util.*;
import java.util.List;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.*;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;


@PageTitle("Dashboard")
@Route(value="dashboard",layout=MainLayout.class)
@CssImport(value = "./themes/solidarity/chart-styles.css", themeFor = "vaadin-chart")
public class DashboardView extends VerticalLayout {

    private final TaskExecutor taskExecutor;
    private final DashboardService dashboardService;
    public String ventanaActual = "Afectados";

    public DashboardView(@Qualifier("taskExecutorSalsisa") TaskExecutor taskExecutor, DashboardService dashboardService) {
        this.taskExecutor = taskExecutor;
        this.dashboardService = dashboardService;

        setSizeFull();
        setPadding(false);
        initDashboard();

    }

    public void initDashboard() {

        DrawerToggle toggle = new DrawerToggle();

        H2 viewTitle = new H2("Dashboard");
        viewTitle.getStyle().set("font-size", "var(--lumo-font-size-l)")
                .set("margin", "0");

        TabSheet tabsheet = new TabSheet();
        tabsheet.setSizeFull();
        tabsheet.getStyle().set("overflow", "hidden");

        String[] tabNames = {"Afectados", "Voluntarios", "Tareas", "Recursos"};
        for (String tabName : tabNames) {
            tabsheet.add(tabName, crearTab(tabName));
        }

        HorizontalLayout wrapper = new HorizontalLayout(toggle, viewTitle);
        wrapper.setAlignItems(FlexComponent.Alignment.CENTER);
        wrapper.setSpacing(false);

        VerticalLayout viewHeader = new VerticalLayout(wrapper, tabsheet);
        viewHeader.setSizeFull();
        viewHeader.setPadding(false);
        viewHeader.setSpacing(false);
        viewHeader.setMargin(false);

        add(viewHeader);

        tabsheet.addSelectedChangeListener(event -> {
            ventanaActual = event.getSelectedTab().getLabel();
        });

    }

    private DashboardTabTemplate crearTab (String nombreVentana) {
        DashboardTabTemplate tab = switch (nombreVentana) {
            case "Afectados" -> new AfectadosTab();
            case "Voluntarios" -> new VoluntariosTab();
            case "Tareas" -> new TareasTab();
            case "Recursos" -> new RecursosTab();
            default -> throw new IllegalArgumentException("Nombre de ventana no válido: " + nombreVentana);
        };
        tab.crearVentana(taskExecutor, this);
        return tab;
    }

    public Chart graficoAfectados() {
        Chart chart = new Chart(ChartType.COLUMN);
        chart.addClassName("column-chart");
        Configuration config = chart.getConfiguration();
        config.getChart().setStyledMode(true);

        int afectadosActivos = dashboardService.getAfectadosActivos();
        int afectadosRegistrados = dashboardService.getAfectadosRegistrados();

        ListSeries serieRegistrados = new ListSeries("Registrados", afectadosRegistrados);
        ListSeries serieActivos = new ListSeries("Activos", afectadosActivos);

        config.addSeries(serieRegistrados);
        config.addSeries(serieActivos);

        XAxis x = new XAxis();
        x.setCategories("Afectados");
        x.setCrosshair(new Crosshair());
        config.addxAxis(x);

        YAxis y = new YAxis();
        y.setTitle("Número");
        y.setMin(0);
        config.addyAxis(y);

        Tooltip tooltip = new Tooltip();
        tooltip.setValueSuffix(" personas");
        config.setTooltip(tooltip);

        chart.setSizeFull();
        return chart;
    }

    public Component conteoNecesidades() {
        HorizontalLayout layout = new HorizontalLayout();
        layout.setJustifyContentMode(JustifyContentMode.START);
        layout.setSpacing(false);
        layout.setPadding(false);
        layout.setSizeFull();

        List<NecesidadDTO> necesidades = dashboardService.getNecesidades();

        long totalNecesidades = necesidades.size();
        long necesidadesUrgenciaAlta = necesidades.stream().filter(n -> n.getUrgencia() == Urgencia.ALTA).count();

        Span total = new Span(String.valueOf(totalNecesidades));
        total.getStyle().set("font-size", "50px").set("font-weight", "bold");

        Span etiquetaTotal = new Span("Totales");
        etiquetaTotal.getStyle().set("font-size", "12px").set("color", "#666");

        VerticalLayout totalLayout = new VerticalLayout(total, etiquetaTotal);
        totalLayout.setAlignItems(Alignment.CENTER);
        totalLayout.setSpacing(false);
        totalLayout.setPadding(false);
        totalLayout.setSizeFull();

        Span urgenciaAlta = new Span(String.valueOf(necesidadesUrgenciaAlta));
        urgenciaAlta.getStyle().set("font-size", "50px").set("font-weight", "bold");

        Span etiquetaUrgencia = new Span("Con Urgencia Alta");
        etiquetaUrgencia.getStyle().set("font-size", "12px").set("color", "#666");

        VerticalLayout urgenciaLayout = new VerticalLayout(urgenciaAlta, etiquetaUrgencia);
        urgenciaLayout.setAlignItems(Alignment.CENTER);
        urgenciaLayout.setSpacing(false);
        urgenciaLayout.setPadding(false);
        urgenciaLayout.setSizeFull();

        layout.add(totalLayout, urgenciaLayout);
        return layout;
    }

    public Chart graficoNecesidades() {
        Chart chart = new Chart(ChartType.BAR);
        chart.addClassName("bar-chart");
        Configuration config = chart.getConfiguration();
        config.getChart().setStyledMode(true);

        List<NecesidadDTO> necesidades = dashboardService.getNecesidades();
        List<NecesidadDTO> topNecesidades = necesidades.stream()
                .filter(n -> !n.isArchivada() && n.getUrgencia() != null)
                .sorted(Comparator
                        .comparing((NecesidadDTO n) -> {
                            return switch (n.getUrgencia()) {
                                case ALTA -> 0;
                                case MEDIA -> 1;
                                case BAJA -> 2;
                            };
                        })
                        .thenComparing(NecesidadDTO::getFechaCreacion))
                .limit(20)
                .toList();

        List<String> nombres = topNecesidades.stream().map(NecesidadDTO::getNombre).toList();
        List<Integer> valoresUrgencia = topNecesidades.stream().map(n -> switch (n.getUrgencia()){
            case ALTA -> 3;
            case MEDIA -> 2;
            case BAJA -> 1;
        }).toList();

        config.getxAxis().setCategories(nombres.toArray(new String[0]));

        YAxis y = new YAxis();
        y.setTitle("");
        y.setTickPositions(new Number[]{1,2,3});
        y.setLabels(new Labels(){{
            setFormatter("function() { " +
                "if (this.value === 1) return 'Baja';" +
                "if (this.value === 2) return 'Media';" +
                "if (this.value === 3) return 'Alta';" +
                "return this.value;" +
                "}");
        }});
        config.addyAxis(y);

        ListSeries serie = new ListSeries("Urgencia", valoresUrgencia.toArray(new Integer[0]));
        config.addSeries(serie);

        Tooltip tooltip = new Tooltip();
        tooltip.setFormatter(
                "function () { " +
                        "var urgencia = {1: 'Baja', 2: 'Media', 3: 'Alta'}[this.y];" +
                        "return '<b>' + this.key + '</b><br/>' + 'Urgencia: <b>' + urgencia + '</b>';" +
                        "}"
        );
        config.setTooltip(tooltip);

        chart.setSizeFull();
        return chart;
    }

    public Chart graficoHabilidades() {
        Chart chart = new Chart(ChartType.PIE);
        chart.addClassName("pie-chart");
        Configuration config = chart.getConfiguration();
        config.getChart().setStyledMode(true);

        DataSeries dataseries = new DataSeries();

        List<String> habilidades = dashboardService.getHabilidades();
        for (String habilidad : habilidades) {
            int voluntariosPorHabilidad = dashboardService.getVoluntariosPorHabilidad(habilidad);
            dataseries.add(new DataSeriesItem(habilidad, voluntariosPorHabilidad));
        }

        config.addSeries(dataseries);

        PlotOptionsPie plotOptions = new PlotOptionsPie();
        DataLabels dataLabels = new DataLabels();
        dataLabels.setEnabled(true);
        dataLabels.setFormat("{point.name}: {point.percentage:.1f}%");
        plotOptions.setDataLabels(dataLabels);
        config.setPlotOptions(plotOptions);

        Tooltip tooltip = new Tooltip();
        tooltip.setHeaderFormat("");
        tooltip.setPointFormat("{point.name}: <b>{point.y}</b>");
        config.setTooltip(tooltip);

        chart.setSizeFull();
        return chart;
    }

    public Chart graficoVoluntarios() {
        Chart chart = new Chart(ChartType.COLUMN);
        chart.addClassName("column-chart");
        Configuration config = chart.getConfiguration();
        config.getChart().setStyledMode(true);

        int registrados = dashboardService.getVoluntariosRegistrados();
        int activos = dashboardService.getVoluntariosActivos();

        ListSeries serieRegistrados = new ListSeries("Registrados", registrados);
        ListSeries serieActivos = new ListSeries("Activos", activos);

        config.addSeries(serieRegistrados);
        config.addSeries(serieActivos);

        XAxis x = new XAxis();
        x.setCategories("Voluntarios");
        x.setCrosshair(new Crosshair());
        config.addxAxis(x);

        YAxis y = new YAxis();
        y.setTitle("Número");
        y.setMin(0);
        config.addyAxis(y);

        Tooltip tooltip = new Tooltip();
        tooltip.setValueSuffix(" personas");
        config.setTooltip(tooltip);

        chart.setSizeFull();
        return chart;
    }

    public Chart graficoDisponibilidades(){
        Chart chart = new Chart(ChartType.COLUMN);
        chart.addClassName("column-chart");
        Configuration config = chart.getConfiguration();
        config.getChart().setStyledMode(true);

        List<DisponibilidadDTO> disponibilidades = dashboardService.getDisponibilidades();

        Map<String, Integer> nManana = new HashMap<>();
        Map<String, Integer> nTarde = new HashMap<>();
        for (DiaSemana dia : DiaSemana.values()) {
            nManana.put(dia.name(), 0);
            nTarde.put(dia.name(), 0);
        }

        for (DisponibilidadDTO disponibilidad : disponibilidades) {
            String dia = disponibilidad.getDia().name();
            if(Boolean.TRUE.equals(disponibilidad.getManana())) nManana.merge(dia, 1, Integer::sum);
            if(Boolean.TRUE.equals(disponibilidad.getTarde())) nTarde.merge(dia, 1, Integer::sum);
        }

        XAxis x = new XAxis();
        x.setCategories("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo");
        config.addxAxis(x);

        YAxis y = new YAxis();
        y.setMin(0);
        y.setTitle("Número de voluntarios");
        config.addyAxis(y);

        ListSeries serieManana = new ListSeries("Mañana");
        ListSeries serieTarde = new ListSeries("Tarde");

        for (DiaSemana dia : DiaSemana.values()) {
            serieManana.addData(nManana.get(dia.name()));
            serieTarde.addData(nTarde.get(dia.name()));
        }

        config.addSeries(serieManana);
        config.addSeries(serieTarde);

        Tooltip tooltip = new Tooltip();
        tooltip.setValueSuffix(" voluntarios");
        config.setTooltip(tooltip);

        chart.setSizeFull();
        return chart;
    }

    public Chart graficoEstadoTareas(String filtro) {
        Chart chart = new Chart(ChartType.COLUMN);
        chart.addClassName("column-chart");
        Configuration config = chart.getConfiguration();
        config.getChart().setStyledMode(true);

        List<Integer> tareasPorEstado = dashboardService.getTareasPorEstado(filtro);

        config.getxAxis().setCategories("Pendiente", "Asignada", "En Proceso", "Terminada");

        YAxis y = new YAxis();
        y.setTitle("Número de tareas");
        y.setMin(0);
        config.addyAxis(y);

        ListSeries serie = new ListSeries("Tareas");

        for (int i=0; i < 4; i++) {
            int valor = (i < tareasPorEstado.size()) ? tareasPorEstado.get(i) : 0;
            serie.addData(valor);
        }

        config.addSeries(serie);

        Tooltip tooltip = new Tooltip();
        tooltip.setShared(true);
        tooltip.setValueSuffix(" tareas");
        config.setTooltip(tooltip);

        chart.setSizeFull();
        return chart;
    }

    public ComboBox<String> filtrarLocalizacion(){
        ComboBox<String> filtroLocalizacion = new ComboBox<>("Filtrar por localización");
        filtroLocalizacion.setPlaceholder("Seleccione una localización");

        filtroLocalizacion.setWidth("50%");
        filtroLocalizacion.setClearButtonVisible(true);
        filtroLocalizacion.setEnabled(false);

        UI ui = UI.getCurrent();

        taskExecutor.execute(() -> {
            List<LocalizacionDTO> localizaciones = dashboardService.getLocalizaciones();
            List<String> nombresLocalizaciones = localizaciones.stream().map(LocalizacionDTO::getNombreLocalizacion).filter(Objects::nonNull).distinct().sorted().toList();

            ui.access(() -> {
                filtroLocalizacion.setItems(nombresLocalizaciones);
                filtroLocalizacion.setEnabled(true);
            });
        });

        return filtroLocalizacion;
    }

    public Chart graficoTurnoTareas(){
        Chart chart = new Chart(ChartType.BAR);
        chart.addClassName("bar-chart");
        Configuration config = chart.getConfiguration();
        config.getChart().setStyledMode(true);

        List<TareaDTO> tareas = dashboardService.getTareas();

        int nManana = (int) tareas.stream().filter(t -> Boolean.TRUE.equals(t.getTurnoManana())).count();
        int nTarde = (int) tareas.stream().filter(t -> Boolean.TRUE.equals(t.getTurnoTarde())).count();

        ListSeries serieManana = new ListSeries("Mañana", nManana);
        ListSeries serieTarde = new ListSeries("Tarde", nTarde);

        config.addSeries(serieManana);
        config.addSeries(serieTarde);

        XAxis x = new XAxis();
        x.setCategories("Tareas");
        config.addxAxis(x);

        YAxis y = new YAxis();
        y.setTitle("Número");
        config.addyAxis(y);

        Tooltip tooltip = new Tooltip();
        tooltip.setValueSuffix(" tareas");
        config.setTooltip(tooltip);

        chart.setSizeFull();
        return chart;
    }

    public Component conteoTareas(){
        List<TareaDTO> tareas = dashboardService.getTareas();

        long nTotal = tareas.size();

        Span total = new Span(String.valueOf(nTotal));
        total.getStyle().set("font-size", "40px").set("font-weight", "bold");

        VerticalLayout layout = new VerticalLayout(total);
        layout.setAlignItems(FlexComponent.Alignment.CENTER);
        layout.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        layout.setSpacing(false);
        layout.setPadding(false);
        layout.setSizeFull();

        return layout;
    }

    public Chart graficoRecursos() {
        Chart chart = new Chart(ChartType.PIE);
        chart.addClassName("pie-chart");
        Configuration config = chart.getConfiguration();
        config.getChart().setStyledMode(true);

        DataSeries dataSeries = new DataSeries();

        Map<String, Integer> recursosPorTipo = dashboardService.getRecursosPorTipo();

        if (recursosPorTipo != null) {
            for (Map.Entry<String, Integer> entry : recursosPorTipo.entrySet()) {
                DataSeriesItem item = new DataSeriesItem(entry.getKey(), entry.getValue());
                dataSeries.add(item);
            }
        }

        config.addSeries(dataSeries);

        PlotOptionsPie plotOptions = new PlotOptionsPie();
        DataLabels dataLabels = new DataLabels();
        dataLabels.setEnabled(true);
        dataLabels.setFormat("{point.name}: {point.percentage:.1f}%");
        plotOptions.setDataLabels(dataLabels);
        chart.getConfiguration().setPlotOptions(plotOptions);

        Tooltip tooltip = new Tooltip();
        tooltip.setHeaderFormat("");
        tooltip.setPointFormat("{point.name}: <b>{point.y}</b>");
        chart.getConfiguration().setTooltip(tooltip);

        chart.setSizeFull();
        return chart;
    }



}