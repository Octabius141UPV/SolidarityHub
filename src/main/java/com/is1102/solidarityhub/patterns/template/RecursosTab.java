package com.is1102.solidarityhub.patterns.template;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.charts.Chart;
import com.vaadin.flow.component.dashboard.DashboardWidget;

import java.util.List;

public class RecursosTab extends DashboardTabTemplate{
    private DashboardWidget recursos;

    @Override
    public String getNombreVentana() {
        return "Recursos";
    }

    @Override
    public void configurarWidgets() {
        recursos = crearWidget("Tipos", 3, 1);
    }

    @Override
    public List<Runnable> getTareasCargaWidgets(UI ui) {
        return List.of(
                () -> {
                    Chart chart = dashboardView.graficoRecursos();
                    ui.access(() -> recursos.setContent(chart));
                }
        );
    }
}
