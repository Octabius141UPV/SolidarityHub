package com.is1102.solidarityhub.patterns.template;

import com.is1102.solidarityhub.views.DashboardView;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.dashboard.Dashboard;
import com.vaadin.flow.component.dashboard.DashboardWidget;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import org.springframework.core.task.TaskExecutor;
import org.vaadin.addons.componentfactory.spinner.Spinner;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public abstract class DashboardTabTemplate extends VerticalLayout {

    protected TaskExecutor taskExecutor;
    protected DashboardView dashboardView;
    protected Dashboard dashboard;

    public static final String MIN_COLUMN_WIDTH = "200px";
    public static final String MIN_ROW_HEIGHT = "110px";
    public static final int MAX_COLUMN_COUNT = 3;

    public void crearVentana(TaskExecutor taskExecutor, DashboardView dashboardView) {
        this.taskExecutor = taskExecutor;
        this.dashboardView = dashboardView;

        setSizeFull();
        setPadding(false);

        crearDashboard();
        configurarWidgets();
        cargarDatosAsync();
    }

    protected void crearDashboard() {
        dashboard = new Dashboard();
        dashboard.setSizeFull();
        configurarDashboard(dashboard);
        add(dashboard);
    }

    protected void configurarDashboard(Dashboard dashboard) {
        dashboard.setMinimumColumnWidth(MIN_COLUMN_WIDTH);
        dashboard.setMinimumRowHeight(MIN_ROW_HEIGHT);
        dashboard.setMaximumColumnCount(MAX_COLUMN_COUNT);
    }

    protected void cargarDatosAsync(){
            UI ui = UI.getCurrent();
            List<Runnable> tareas = getTareasCargaWidgets(ui);
            AtomicInteger contador = new AtomicInteger(0);

            for (Runnable tarea : tareas){
                taskExecutor.execute(() -> {
                    try {
                        tarea.run();
                        ui.access(() -> {
                            if (contador.incrementAndGet() == tareas.size() && getNombreVentana().equals(dashboardView.ventanaActual)) {
                                notificacionCargaCompleta();
                            }
                        });
                    } catch (Exception e) {
                        if(getNombreVentana().equals(dashboardView.ventanaActual)) {
                            ui.access(this::notificacionCargaFallida);
                        }
                    }
                });
            }
    }

    protected Component textoEspera() {
        HorizontalLayout layout = new HorizontalLayout();
        layout.setJustifyContentMode(JustifyContentMode.CENTER);
        layout.setAlignItems(FlexComponent.Alignment.CENTER);
        layout.setMargin(false);
        layout.setSpacing(true);
        layout.setPadding(false);
        layout.setSizeFull();

        Span cargando = new Span("Cargando datos...");
        cargando.getStyle().set("font-size", "18px");

        Spinner spinner = new Spinner();
        spinner.setSize("20px");
        spinner.setLoading(true);

        layout.add(cargando, spinner);

        return layout;
    }

    protected DashboardWidget crearWidget(String titulo, int colspan, int rowspan){
        DashboardWidget w = new DashboardWidget(titulo);
        w.setContent(textoEspera());
        w.setColspan(colspan);
        w.setRowspan(rowspan);
        dashboard.add(w);
        return w;
    }

    protected void notificacionCargaCompleta() {
        Notification.show("Datos cargados correctamente", 3000, Notification.Position.BOTTOM_END).addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    protected void notificacionCargaFallida() {
        Notification.show("Error al cargar datos", 3000, Notification.Position.BOTTOM_END).addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    public abstract void configurarWidgets();

    public abstract List<Runnable> getTareasCargaWidgets(UI ui);

    public abstract String getNombreVentana();

}
