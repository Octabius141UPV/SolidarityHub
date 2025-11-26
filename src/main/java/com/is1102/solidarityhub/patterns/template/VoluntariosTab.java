package com.is1102.solidarityhub.patterns.template;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.charts.Chart;
import com.vaadin.flow.component.dashboard.DashboardWidget;

import java.util.List;

public class VoluntariosTab extends DashboardTabTemplate {

    private DashboardWidget habilidades, voluntarios, disponibilidad;

    @Override
    public String getNombreVentana() {
        return "Voluntarios";
    }

    @Override
    public void configurarWidgets() {
        habilidades = crearWidget("Habilidades", 2, 2);
        voluntarios = crearWidget("Cantidad", 1, 2);
        disponibilidad = crearWidget("Disponibilidad", 3, 2);
    }

    @Override
    public List<Runnable> getTareasCargaWidgets(UI ui) {
        return List.of(
                () -> {
                    Chart chart = dashboardView.graficoHabilidades();
                    ui.access(() -> habilidades.setContent(chart));
                },
                () -> {
                    Chart chart = dashboardView.graficoVoluntarios();
                    ui.access(() -> voluntarios.setContent(chart));
                },
                () -> {
                    Chart chart = dashboardView.graficoDisponibilidades();
                    ui.access(() -> disponibilidad.setContent(chart));
                }
        );
    }
}
