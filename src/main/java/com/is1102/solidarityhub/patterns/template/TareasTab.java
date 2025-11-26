package com.is1102.solidarityhub.patterns.template;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.charts.Chart;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dashboard.DashboardWidget;

import java.util.List;


public class TareasTab extends DashboardTabTemplate{

    private DashboardWidget estadoTareas, turnoTareas, conteoTareas;
    private ComboBox<String> filtro;

    @Override
    public String getNombreVentana() {
        return "Tareas";
    }

    @Override
    public void configurarWidgets() {
        filtro = dashboardView.filtrarLocalizacion();

        estadoTareas = crearWidget("Estados", 2, 3);
        turnoTareas = crearWidget("Turnos", 1, 2);
        conteoTareas = crearWidget("Totales", 1, 1);

        estadoTareas.setHeaderContent(filtro);

        filtro.addCustomValueSetListener(e -> {
            filtro.setInvalid(true);
            filtro.setErrorMessage("No se encontraron resultados");
        });

        filtro.addValueChangeListener(e -> {
            String localizacion = e.getValue();
            estadoTareas.setContent(textoEspera());

            UI ui = UI.getCurrent();
            taskExecutor.execute(() -> {
                Chart nuevo = dashboardView.graficoEstadoTareas(localizacion == null ? "" : localizacion);
                ui.access(() -> estadoTareas.setContent(nuevo));
            });
        });
    }

    @Override
    public List<Runnable> getTareasCargaWidgets(UI ui) {
        return List.of(
                () -> {
                    Chart chart = dashboardView.graficoEstadoTareas("");
                    ui.access(() -> estadoTareas.setContent(chart));
                },
                () -> {
                    Chart chart = dashboardView.graficoTurnoTareas();
                    ui.access(() -> turnoTareas.setContent(chart));
                },
                () -> {
                    Component conteo = dashboardView.conteoTareas();
                    ui.access(() -> conteoTareas.setContent(conteo));
                }
        );
    }
}
