package com.is1102.solidarityhub.views;

import com.is1102.solidarityhub.layerbackend.backend.BackendService;
import com.is1102.solidarityhub.layerbackend.dtos.AfectadoDTO;
import com.is1102.solidarityhub.layerbackend.dtos.LocalizacionDTO;
import com.is1102.solidarityhub.layerbackend.models.ObjetoAfectado;
import com.is1102.solidarityhub.layerbackend.models.ObjetoMapa;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.component.splitlayout.SplitLayoutVariant;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.task.TaskExecutor;
import software.xdev.vaadin.maps.leaflet.MapContainer;
import software.xdev.vaadin.maps.leaflet.basictypes.LLatLng;
import software.xdev.vaadin.maps.leaflet.layer.raster.LTileLayer;
import software.xdev.vaadin.maps.leaflet.layer.ui.LMarker;
import software.xdev.vaadin.maps.leaflet.map.LMap;
import software.xdev.vaadin.maps.leaflet.map.LMapOptions;
import software.xdev.vaadin.maps.leaflet.map.LMapZoomPanOptions;
import software.xdev.vaadin.maps.leaflet.registry.LDefaultComponentManagementRegistry;

import java.util.ArrayList;
import java.util.List;

@PageTitle("Mapa")
@Route(value="mapa2",layout=MainLayout.class)
public class MapView2 extends VerticalLayout {

    private final TaskExecutor taskExecutor;
    private LMap map;
    private LDefaultComponentManagementRegistry reg;
    Grid<ObjetoMapa> gridLocalizaciones;
    List<LocalizacionDTO> localizaciones;
    List<ObjetoMapa> objetosAfectado;

    public MapView2(@Qualifier("taskExecutorSalsisa") TaskExecutor taskExecutor){
        this.taskExecutor = taskExecutor;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        initMapView();
    }

    private void initMapView() {

        reg = new LDefaultComponentManagementRegistry(this);
        objetosAfectado = new ArrayList<>();

        anadirTituloView();

        TabSheet tabsheet = new TabSheet();
        tabsheet.setSizeFull();
        tabsheet.add("Mapa localizaciones", ventanaMapa());
        tabsheet.add("Puntos de reunión", ventanaPuntosReunion());
        add(tabsheet);

    }

    private void anadirTituloView(){
        DrawerToggle toggle = new DrawerToggle();

        H2 viewTitle = new H2("Mapa");
        viewTitle.getStyle().set("font-size", "var(--lumo-font-size-l)").set("margin", "0");

        HorizontalLayout wrapper = new HorizontalLayout(toggle, viewTitle);
        wrapper.setAlignItems(FlexComponent.Alignment.CENTER);
        wrapper.setSpacing(false);
        wrapper.setPadding(false);
        wrapper.setMargin(false);

        add(wrapper);
    }

    private SplitLayout ventanaMapa(){

        addAttachListener(attachEvent -> {
            UI ui = attachEvent.getUI();
            taskExecutor.execute(() -> {
                localizaciones = BackendService.getFromBackend(BackendService.BACKEND + "/api/localizaciones", new ParameterizedTypeReference<List<LocalizacionDTO>>() {}).getData();
                ui.access(() -> {
                    cargarAfectados();
                    Notification notification = Notification.show("Datos cargados correctamente");
                    notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                    notification.setPosition(Notification.Position.BOTTOM_END);
                    notification.setDuration(2000);
                    gridLocalizaciones.setEmptyStateText("No hay marcadores");
                });
            });
            //taskExecutor.execute(this::cargarNecesidades);
            //taskExecutor.execute(this::cargarTareas);
        });

        SplitLayout splitMapGrid = new SplitLayout(columnaMapa(),columnaGridMapa());
        splitMapGrid.setSizeFull();
        splitMapGrid.addThemeVariants(SplitLayoutVariant.LUMO_SMALL);

        splitMapGrid.addSplitterDragendListener(event -> {
            if (map != null) {
                map.invalidateSize(false);
            }
        });

        return splitMapGrid;
    }

    private void cargarAfectados(){
        List<AfectadoDTO> afectados = new ObjetoAfectado().obtenerAfectados();
        for (AfectadoDTO afectado : afectados) {
            for(LocalizacionDTO loc : localizaciones){
                if(loc.getIdLocalizacion().equals(afectado.getLocalizacion())){
                    ObjetoAfectado objeto = new ObjetoAfectado(afectado,loc.getLatitud(),loc.getLongitud());
                    objeto.setTextoGrid(afectado.getNombre()+" "+afectado.getApellidos());
                    objetosAfectado.add(objeto);
                    new LMarker(reg, new LLatLng(reg, loc.getLatitud(), loc.getLongitud()))
                            .bindPopup("Afectado\n" + afectado.getNombre() + " " + afectado.getApellidos())
                            .addTo(map);
                    gridLocalizaciones.getListDataView().refreshAll();
                    break;
                }
            }
        }
    }

    private VerticalLayout columnaMapa(){
        VerticalLayout columnaMapa = new VerticalLayout();
        columnaMapa.setSizeFull();
        columnaMapa.setPadding(false);
        columnaMapa.setSpacing(false);


        final MapContainer mapContainer = new MapContainer(reg);
        mapContainer.setSizeFull();
        this.add(mapContainer);

        map = mapContainer.getlMap();

        map.addLayer(createOpenStreetMapLayerWithSubdomains());

        map.setView(new LLatLng(reg, 49.6751, 12.1607), 17);

        columnaMapa.add(mapContainer);
        return columnaMapa;

    }

    private VerticalLayout columnaGridMapa(){
        VerticalLayout columnaGridMapa = new VerticalLayout();
        columnaGridMapa.setSizeFull();
        columnaGridMapa.setPadding(false);
        columnaGridMapa.setSpacing(false);

        generarGridLocalizaciones();
        columnaGridMapa.add(gridLocalizaciones);

        return columnaGridMapa;
    }

    private LTileLayer createOpenStreetMapLayerWithSubdomains() {
        return new LTileLayer(
                reg,
                "https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png",
                19,
                ""
        );
    }


    private SplitLayout ventanaPuntosReunion(){

        SplitLayout splitPuntosReunion = new SplitLayout();
        splitPuntosReunion.setSizeFull();
        splitPuntosReunion.addThemeVariants(SplitLayoutVariant.LUMO_SMALL);

        return splitPuntosReunion;
    }

    private void generarGridLocalizaciones(){
        gridLocalizaciones = new Grid<>(ObjetoMapa.class,false);
        gridLocalizaciones.addColumn(ObjetoMapa::getTipoGrid).setHeader("Tipo").setWidth("30%");
        gridLocalizaciones.addColumn(ObjetoMapa::getTextoGrid).setHeader("Nombre").setWidth("100%");
        gridLocalizaciones.addSelectionListener(event -> {
            if (event.getFirstSelectedItem().isPresent()) {
                ObjetoMapa objeto = event.getFirstSelectedItem().get();
                LMapZoomPanOptions zoomPanOptions = new LMapZoomPanOptions();
                zoomPanOptions.withAnimate(true);
                zoomPanOptions.setDuration(2);
                map.setView(new LLatLng(reg, objeto.getLatitud(), objeto.getLongitud()), 20, zoomPanOptions);

            }
        });
        gridLocalizaciones.setEmptyStateText("Cargando datos...");
        gridLocalizaciones.setItems(objetosAfectado);
    }

}
