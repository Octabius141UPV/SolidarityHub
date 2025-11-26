package com.is1102.solidarityhub.views;


import com.is1102.solidarityhub.layerbackend.backend.BackendObject;
import com.is1102.solidarityhub.layerbackend.backend.BackendService;
import com.is1102.solidarityhub.layerbackend.dtos.*;
import com.is1102.solidarityhub.layerbackend.models.ObjetoMapa;
import com.is1102.solidarityhub.layerbackend.models.ObjetoPuntoReunion;
import com.is1102.solidarityhub.layerbackend.models.ObjetoRuta;
import com.is1102.solidarityhub.patterns.factory.ObjetoRutaFactory;
import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.ClientCallable;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.charts.model.Label;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.ItemDoubleClickEvent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.task.TaskExecutor;
import org.springframework.http.HttpStatusCode;
import software.xdev.vaadin.maps.leaflet.MapContainer;
import software.xdev.vaadin.maps.leaflet.basictypes.LIcon;
import software.xdev.vaadin.maps.leaflet.basictypes.LIconOptions;
import software.xdev.vaadin.maps.leaflet.basictypes.LLatLng;
import software.xdev.vaadin.maps.leaflet.basictypes.LPoint;
import software.xdev.vaadin.maps.leaflet.layer.LLayerGroup;
import software.xdev.vaadin.maps.leaflet.layer.other.LGeoJSONLayer;
import software.xdev.vaadin.maps.leaflet.layer.raster.LTileLayer;
import software.xdev.vaadin.maps.leaflet.layer.raster.LTileLayerWMS;
import software.xdev.vaadin.maps.leaflet.layer.ui.LMarker;
import software.xdev.vaadin.maps.leaflet.map.LMap;
import software.xdev.vaadin.maps.leaflet.registry.LDefaultComponentManagementRegistry;

import java.util.ArrayList;
import java.util.List;

@PageTitle("Rutas")
@Route(value="rutas",layout=MainLayout.class)
public class RouteView extends HorizontalLayout {
    private final Dotenv dotenv = Dotenv.load();

    private LMap mapa;
    private LDefaultComponentManagementRegistry reg;
    private LLayerGroup markersLayer;
    private List<List<Double>> coordsRutasInicio;
    private List<List<Double>> coordsRutasFinal;

    private List<ObjetoPuntoReunion> puntosMapa;
    private List<ObjetoRuta> puntosRuta;
    private Grid<ObjetoPuntoReunion> gridPunto;
    private Grid<ObjetoRuta> gridRutas;
    private TextArea coordenadasInicio, coordenadasFinal;
    private VerticalLayout verticalLayout;
    private Button guardarRuta, eliminarCoords;
    private HorizontalLayout layoutBotonesRuta;
    private MapContainer mapContainer;

    private ObjetoRutaFactory objetoRutaFactory;
    private final TaskExecutor taskExecutor;

    public RouteView(@Qualifier("taskExecutorSalsisa") TaskExecutor taskExecutor) {
        this.taskExecutor = taskExecutor;
        objetoRutaFactory = new ObjetoRutaFactory();
        initComponents();
    }

    private void initComponents() {
        this.setId("rutas");
        puntosMapa = new ArrayList<>();
        coordsRutasFinal = new ArrayList<>();
        puntosRuta = new ArrayList<>();
        coordsRutasInicio = new ArrayList<>();

        reg = new LDefaultComponentManagementRegistry(this);
        inicializarMapa();
        verticalLayout = new VerticalLayout();
        verticalLayout.setMaxWidth("30%");
        inicializarTextosCoordenadas();
        inicializarGridRutas();
        this.add(verticalLayout);

        addAttachListener(attachEvent -> { //todo esto se ejecuta al cargar la vista
            UI ui = attachEvent.getUI();
            taskExecutor.execute(() -> {
                ui.access(() -> { //ui.access necesario para modificar el UI desde otro hilo
                    inicializarGridPunto();
                });
            });
        });
    }

    private List<NecesidadDTO> cargarListaNecesidades() {
        BackendObject<List<NecesidadDTO>> listaNecesidades = BackendService.getFromBackend(BackendService.BACKEND + "/api/necesidades", new ParameterizedTypeReference<List<NecesidadDTO>>() {
        });
        return listaNecesidades.getData();
    }

    private List<LocalizacionDTO> extraerLocalizacionesDeNecesidades(List<NecesidadDTO> necesidades) {
        List<LocalizacionDTO> localizaciones = new ArrayList<>();
        for (NecesidadDTO n : necesidades) {
            BackendObject<LocalizacionDTO> locNecesidad = BackendService.getFromBackend(BackendService.BACKEND + "/api/localizaciones/" + n.getIdLocalizacion(), new ParameterizedTypeReference<LocalizacionDTO>() {
            });
            localizaciones.add(locNecesidad.getData());
        }
        return localizaciones;
    }

    private void deleteRutaFromBackend(RutaDTO ruta) {
        BackendService.deleteFromBackend("http://localhost:8081/api/rutas/delete/" + ruta.getIdRuta());
    }

    private BackendObject<String> getRutaFromLocalizacionesDirectons(List<LocalizacionDTO> localizaciones) {
        CoordinatesDTO coord = new CoordinatesDTO();
        List<List<Double>> coordinates = new ArrayList<>();
        for (LocalizacionDTO l : localizaciones) {
            List<Double> coords = new ArrayList<>();
            coords.add(0, l.getLongitud());
            coords.add(1, l.getLatitud());
            coordinates.add(coords);
        }
        coord.setCoordinates(coordinates);
        coord.setContinue_straight(false);
        BackendObject<String> rutaString = BackendService.postDirectionsOpenRouteService("https://api.openrouteservice.org/v2/directions/driving-car/geojson?api_key=" + dotenv.get("OPEN_ROUTE_SERVICE_KEY"), coord, String.class);
        return rutaString;
    }

    private BackendObject<List<RutaDTO>> getAllRutasFromBackend() {
        BackendObject<List<RutaDTO>> respuestaRutas = BackendService.getFromBackend(BackendService.BACKEND + "/api/rutas/all", new ParameterizedTypeReference<List<RutaDTO>>() {
        });
        return respuestaRutas;
    }

    private BackendObject<RutaDTO> postRutaToBackend(RutaDTO rutaPost) {
        BackendObject<RutaDTO> respuesta = BackendService.postToBackend(BackendService.BACKEND + "/api/rutas/saveRuta", rutaPost, RutaDTO.class);
        return respuesta;
    }

    private BackendObject<String> getRutaEntreDosPuntos(LocalizacionDTO inicio, LocalizacionDTO fin) {
        String start = inicio.getLongitud() + "," + inicio.getLatitud();
        String end = fin.getLongitud() + "," + fin.getLatitud();
        BackendObject<String> rutaString = BackendService.getFromOpenRouteService("https://api.openrouteservice.org/v2/directions/driving-car?api_key=" + dotenv.get("OPEN_ROUTE_SERVICE_KEY") + "&start=" + start + "&end=" + end, String.class);
        return rutaString;
    }

    private BackendObject<List<PuntoMapaDTO>> getPuntosMapaFromBackend() {
        return BackendService.getFromBackend(BackendService.BACKEND + "/api/puntoMapa/all", new ParameterizedTypeReference<List<PuntoMapaDTO>>() {
        });
    }

    private void inicializarMapa() {
        mapContainer = new MapContainer(reg);
        this.add(mapContainer);
        this.setSizeFull();
        mapa = mapContainer.getlMap();
        LLatLng centerMap = new LLatLng(this.reg, 39.47469569934802, -0.37549771640620155);
        mapa.setView(centerMap, 13);
        mapContainer.setMaxWidth("60%");
        markersLayer = new LLayerGroup(this.reg);
        mapa.addLayer(markersLayer);

        final LTileLayer tlOSMHOT = new LTileLayer(
                this.reg,
                "https://{s}.tile.openstreetmap.fr/hot/{z}/{x}/{y}.png'",
                19,
                "&copy; <a href=\"https://www.openstreetmap.org/copyright\">OpenStreetMap</a> contributors, Tiles style by"
                        + " <a href=\"https://www.hotosm.org/\" target=\"_blank\">Humanitarian OpenStreetMap Team</a> hosted "
                        + "by <a href=\"https://openstreetmap.fr/\" target=\"_blank\">OpenStreetMap France</a>"
        );
        final LTileLayer tlTopo = new LTileLayer(
                this.reg,
                "https://{s}.tile.opentopomap.org/{z}/{x}/{y}.png",
                16,
                "Map data: &copy; <a href=\"https://www.openstreetmap.org/copyright\">OpenStreetMap</a> contributors, <a "
                        + "href=\"https://viewfinderpanoramas.org\">SRTM</a> | Map style: &copy; <a href=\"https://opentopomap"
                        + ".org\">OpenTopoMap</a> (<a href=\"https://creativecommons.org/licenses/by-sa/3.0/\">CC-BY-SA</a>"
        );
        final LTileLayerWMS tlWMS = new LTileLayerWMS(
                this.reg,
                "https://ows.mundialis.de/services/service?",
                "TOPO-WMS,OSM-Overlay-WMS",
                11,
                "&copy; <a href=\"https://www.openstreetmap.org/copyright\">OpenStreetMap</a> contributors, "
                        + "<a href=\"https://www.terrestris.de/en/demos/\">Terrestris/Mundialis</a>"
        );
        final LTileLayer tlOSM = LTileLayer.createDefaultForOpenStreetMapTileServer(this.reg);
        mapa.addLayer(tlOSM);
        mapa.on("click", "e => {document.getElementById('rutas').$server.rellenarCoords(e.latlng.lat,e.latlng.lng)}");

    }

    private void inicializarGridRutas() {
        gridRutas = new Grid(ObjetoRuta.class, false);
        gridRutas.addColumn(objetoRuta -> objetoRuta.getRuta().getIdRuta()).setHeader("Id").setWidth("10%");
        gridRutas.addColumn(objetoRuta -> objetoRuta.getRuta().getName()).setHeader("Nombre").setWidth("30%");
        gridRutas.addColumn(objetoRuta -> objetoRuta.getRuta().getInicioX()).setHeader("Inicio X").setWidth("25%");
        gridRutas.addColumn(objetoRuta -> objetoRuta.getRuta().getInicioY()).setHeader("Inicio Y").setWidth("25%");
        gridRutas.setSizeFull();
        gridRutas.addItemClickListener(objetoRuta -> {
            ObjetoRuta aEliminar = objetoRuta.getItem();
            Dialog dialogoEliminar = new Dialog("Eliminar Ruta");
            dialogoEliminar.setWidth("40%");
            Button btnEliminar = new Button("Eliminar");
            Button btnCancelar = new Button("Cancelar");
            Text txtRuta = new Text("Va a eliminar la ruta: " + aEliminar.getRuta().getName() +" quiere proceder?");
            HorizontalLayout buttonsLayout = new HorizontalLayout(btnEliminar, btnCancelar);
            VerticalLayout dialogLayout = new VerticalLayout(txtRuta);
            dialogoEliminar.add(dialogLayout);
            dialogoEliminar.getFooter().add(buttonsLayout);
            btnCancelar.addClickListener(e -> {
                dialogoEliminar.close();
            });
            btnEliminar.addClickListener(e -> {

                aEliminar.eliminarDelMapa(this.mapa);
                deleteRutaFromBackend(aEliminar.getRuta());
                gridRutas.getListDataView().removeItem(aEliminar);
                dialogoEliminar.close();
            });
            dialogoEliminar.open();
        });
        BackendObject<List<RutaDTO>> rutasCreadas = getAllRutasFromBackend();

        for (RutaDTO rutaDTO : rutasCreadas.getData()) {
            ObjetoRuta rutaObjeto = objetoRutaFactory.crearObjeto(rutaDTO);
            LGeoJSONLayer rutaLayer = rutaObjeto.createGeoLayer(this.reg,this.mapa);
            rutaLayer.addTo(mapa);
            puntosRuta.add(rutaObjeto);
        }
        gridRutas.setItems(puntosRuta);
        verticalLayout.add(gridRutas);
    }

    private BackendObject<RutaDTO> getRutaById(RutaDTO ruta) {
        return BackendService.getFromBackend(BackendService.BACKEND+"/api/rutas/"+ruta.getIdRuta(), RutaDTO.class);
    }

    private void inicializarGridPunto() {
        List<PuntoMapaDTO> puntosMapaAux = getPuntosMapaFromBackend().getData();
        for (PuntoMapaDTO pm : puntosMapaAux) {
            ObjetoPuntoReunion puntoObjeto = new ObjetoPuntoReunion(pm);
            LMarker markerPuntoReunion = new LMarker(this.reg, new LLatLng(this.reg, puntoObjeto.getLatitud(), puntoObjeto.getLongitud()));
            markerPuntoReunion.bindPopup(puntoObjeto.getTextoGrid() + " " + puntoObjeto.getLatitud() + "," + puntoObjeto.getLongitud());
            LIconOptions opcionesMarker = new LIconOptions();
            opcionesMarker.setIconUrl("https://cdn-icons-png.flaticon.com/512/252/252025.png");
            opcionesMarker.setIconSize(new LPoint(this.reg, 40, 40));
            markerPuntoReunion.setIcon(new LIcon(this.reg, opcionesMarker));
            markerPuntoReunion.on("click", "e => {document.getElementById('rutas').$server.rellenarCoords(e.latlng.lat,e.latlng.lng)}");
            puntosMapa.add(puntoObjeto);
            boolean existe = existeMarcador(puntoObjeto);
            if(!existe) {
                markersLayer.addLayer(markerPuntoReunion);
            }

        }

    }

    private void cargarRutas() {
        BackendObject<List<RutaDTO>> rutasCreadas = getAllRutasFromBackend();
        for (RutaDTO rdto : rutasCreadas.getData()) {
            ObjetoRuta objR = objetoRutaFactory.crearObjeto(rdto);
            LGeoJSONLayer geoLayer = objR.createGeoLayer(this.reg,this.mapa);
            geoLayer.bindPopup(objR.getRuta().getName());

            List<Double> coordsIAux = new ArrayList<>();
            coordsIAux.add(0, objR.getRuta().getInicioX());
            coordsIAux.add(1, objR.getRuta().getInicioY());
            coordsRutasInicio.add(coordsIAux);

            List<Double> coordsFAux = new ArrayList<>();
            coordsFAux.add(0, objR.getRuta().getFinalX());
            coordsFAux.add(1, objR.getRuta().getFinalY());
            coordsRutasFinal.add(coordsFAux);
        }
    }

    private void gridPuntoDobleClickListener(ItemDoubleClickEvent<ObjetoPuntoReunion> e) {
        ObjetoPuntoReunion puntoObjeto = e.getItem();
        Dialog dialog = new Dialog();
        dialog.setWidth("40%");
        dialog.setHeaderTitle("Punto de reunión");
        TextField nombre = new TextField("Nombre");
        nombre.setWidth("100%");
        nombre.setEnabled(false);
        nombre.setValue(puntoObjeto.getDto().getNombre());
        TextArea descripcion = new TextArea("Descripción");
        descripcion.setWidth("100%");
        descripcion.setEnabled(false);
        descripcion.setValue(puntoObjeto.getDto().getDescripcion());
        TextField coordenadas = new TextField("Coordenadas");
        coordenadas.setWidth("100%");
        coordenadas.setValue(puntoObjeto.getLatitud() + ", " + puntoObjeto.getLongitud());
        coordenadas.setEnabled(false);
        VerticalLayout dialogLayout = new VerticalLayout(nombre, descripcion, coordenadas);
        dialog.add(dialogLayout);
        Button closeButton = new Button("Cerrar", event -> {
            dialog.close();
        });
        closeButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        dialog.getFooter().add(closeButton);
        dialog.open();
        if (coordenadasInicio.isEmpty()) {
            coordenadasInicio.setValue(puntoObjeto.getLongitud() + "," + puntoObjeto.getLatitud());
        } else {
            coordenadasFinal.setValue(puntoObjeto.getLongitud() + "," + puntoObjeto.getLatitud());
        }
    }

    private void inicializarTextosCoordenadas() {
        guardarRuta = new Button("Guardar ruta");
        coordenadasInicio = new TextArea("Coordenadas iniciales");
        coordenadasFinal = new TextArea("Coordenadas finales");
        guardarRuta.addClickListener(this::guardarRuta);
        guardarRuta.setWidth("50%");
        eliminarCoords = new Button("Vaciar campos");
        eliminarCoords.setWidth("50%");
        eliminarCoords.addClickListener(buttonClickEvent -> {
            coordenadasInicio.clear();
            coordenadasFinal.clear();
        });
        layoutBotonesRuta = new HorizontalLayout(guardarRuta, eliminarCoords);
        verticalLayout.add(coordenadasInicio, coordenadasFinal, layoutBotonesRuta);
    }

    private void guardarRuta(ClickEvent<Button> event) {
        String sInicioX = coordenadasInicio.getValue().substring(0, coordenadasInicio.getValue().indexOf(","));
        Double inicioX = Double.parseDouble(sInicioX);

        String sInicioY = coordenadasInicio.getValue().substring(coordenadasInicio.getValue().indexOf(",") + 1);
        Double inicioY = Double.parseDouble(sInicioY);

        String sFinalX = coordenadasFinal.getValue().substring(0, coordenadasFinal.getValue().indexOf(","));
        Double finalX = Double.parseDouble(sFinalX);

        String sFinalY = coordenadasFinal.getValue().substring(coordenadasFinal.getValue().indexOf(",") + 1);
        Double finalY = Double.parseDouble(sFinalY);

        if (!coordenadasInicio.isEmpty() && !coordenadasFinal.isEmpty()) {
            Dialog dialog = new Dialog();
            dialog.setWidth("40%");
            dialog.setHeaderTitle("Guardar ruta");

            TextField nombre = new TextField("Nombre");
            nombre.setWidth("100%");
            TextField coordenadas = new TextField("Coordenadas");
            coordenadas.setEnabled(false);
            coordenadas.setValue("Inicio: " + coordenadasInicio.getValue() + ", Final: " + coordenadasFinal.getValue());
            coordenadas.setWidth("100%");

            VerticalLayout dialogLayout = new VerticalLayout(nombre, coordenadas);
            dialog.add(dialogLayout);

            Button saveButton = new Button("Guardar", e ->
            {
                if (!nombre.isEmpty()) {
                    BackendObject<String> rutaOpenRouteService2 = getRutaEntreDosPuntos(new LocalizacionDTO(1000L, inicioX, inicioY, "ini", null), new LocalizacionDTO(1002L, finalX, finalY, "fin", null));
                    ObjetoRuta ruta = objetoRutaFactory.crearObjeto(rutaOpenRouteService2.getData(), nombre.getValue(), inicioX, inicioY, finalX, finalY);
                    BackendObject<RutaDTO> rutaBack = postRutaToBackend(ruta.getRuta());
                    ObjetoRuta objBack = objetoRutaFactory.crearObjeto(rutaBack.getData());
                    LGeoJSONLayer layer = objBack.createGeoLayer(this.reg,this.mapa);
                    gridRutas.getListDataView().addItem(objBack);
                    coordenadasInicio.clear();
                    coordenadasFinal.clear();
                    dialog.close();
                }
            });
            saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            Button cancelButton = new Button("Cancelar", e -> {
                dialog.close();
            });
            dialog.getFooter().add(cancelButton);
            dialog.getFooter().add(saveButton);
            dialog.open();
        }

    }

    @ClientCallable
    public void rellenarCoords(double lat, double lng) {
        if (coordenadasInicio.getValue().isEmpty() || coordenadasInicio.getValue() == null) {
            coordenadasInicio.setValue(lat + "," + lng);
        } else {
            coordenadasFinal.setValue(lat + "," + lng);
        }
    }

    private boolean existeMarcador(ObjetoMapa puntoObjeto) {
        for(List<Double> coordsI : coordsRutasInicio) {
            if(coordsI.get(0) == puntoObjeto.getLatitud() && coordsI.get(1) == puntoObjeto.getLongitud()) {
                return true;
            }
        }
        for(List<Double> coordsF : coordsRutasFinal) {
            if(coordsF.get(0) == puntoObjeto.getLatitud() && coordsF.get(1) == puntoObjeto.getLongitud()) {
                return true;
            }
        }
        return false;
    }
}
