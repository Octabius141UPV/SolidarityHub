package com.is1102.solidarityhub.patterns.template;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.charts.Chart;
import com.vaadin.flow.component.dashboard.DashboardWidget;

import java.util.List;

public class AfectadosTab extends DashboardTabTemplate {

    private DashboardWidget afectados, necesidades, necesidadesPrioritarias;

    @Override
    public String getNombreVentana() {
        return "Afectados";
    }

    @Override
    public void configurarWidgets() {
        afectados = crearWidget("Cantidad", 1, 2);
        necesidadesPrioritarias = crearWidget("Necesidades prioritarias", 2, 3);
        necesidades = crearWidget("Necesidades", 1, 1);
    }

    @Override
    public List<Runnable> getTareasCargaWidgets(UI ui) {
        return List.of(
                () -> {
                    Chart chart = dashboardView.graficoAfectados();
                    ui.access(() -> afectados.setContent(chart));
                },
                () -> {
                    Chart chart = dashboardView.graficoNecesidades();
                    ui.access(() -> necesidadesPrioritarias.setContent(chart));
                },
                () -> {
                    Component conteo = dashboardView.conteoNecesidades();
                    ui.access(() -> necesidades.setContent(conteo));
                }
        );
    }
}
