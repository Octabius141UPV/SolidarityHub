package com.is1102.solidarityhub.views;
import com.vaadin.flow.component.ClientCallable;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import elemental.json.JsonObject;
import elemental.json.JsonValue;
import software.xdev.vaadin.maps.leaflet.MapContainer;
import software.xdev.vaadin.maps.leaflet.basictypes.LIcon;
import software.xdev.vaadin.maps.leaflet.basictypes.LIconOptions;
import software.xdev.vaadin.maps.leaflet.basictypes.LLatLng;
import software.xdev.vaadin.maps.leaflet.basictypes.LPoint;
import software.xdev.vaadin.maps.leaflet.controls.LControlLayers;
import software.xdev.vaadin.maps.leaflet.layer.LLayerGroup;
import software.xdev.vaadin.maps.leaflet.layer.raster.LTileLayer;
import software.xdev.vaadin.maps.leaflet.layer.ui.LMarker;
import software.xdev.vaadin.maps.leaflet.layer.ui.LMarkerOptions;
import software.xdev.vaadin.maps.leaflet.map.LMap;
import software.xdev.vaadin.maps.leaflet.registry.LComponentManagementRegistry;
import software.xdev.vaadin.maps.leaflet.registry.LDefaultComponentManagementRegistry;

@Route("test")
public class TestView extends VerticalLayout {
    final LComponentManagementRegistry reg = new LDefaultComponentManagementRegistry(this);
    public TestView() {
        setSizeFull();
        setId("test");
        // Crear el registro necesario

        // Crear y añadir el MapContainer
        final MapContainer mapContainer = new MapContainer(reg);
        mapContainer.setSizeFull();
        this.add(mapContainer);

        final LMap map = mapContainer.getlMap();

        LTileLayer openStreetMapLayer = LTileLayer.createDefaultForOpenStreetMapTileServer(reg);
        map.addLayer(createOpenStreetMapLayerWithSubdomains());

        // Establecer la vista inicial del mapa
        map.setView(new LLatLng(reg, 49.6751, 12.1607), 17);

        // Crear un marcador
        new LMarker(reg, new LLatLng(reg, 49.6756, 12.1610))
                .bindPopup("XDEV Software")
                .addTo(map);

        LMarkerOptions markerOptions = new LMarkerOptions();
        LIconOptions iconoOpciones = new LIconOptions();
        iconoOpciones.setIconUrl("/images/marcador-rojo.png");
        iconoOpciones.withIconSize(new LPoint(this.reg, 50, 52)); // Tamaño original
        iconoOpciones.withIconAnchor(new LPoint(this.reg, 25, 48));

        /*map.addZoomEndListener(event -> {
            int zoom = map.getZoomLevel(); // Obtener el nivel de zoom actual
            int newWidth = 100 + zoom * 10; // Ajustar el ancho (puedes personalizar la fórmula)
            int newHeight = 104 + zoom * 10; // Ajustar la altura (puedes personalizar la fórmula)

            // Actualizar el tamaño del ícono
            iconoOpciones.withIconSize(new LPoint(this.reg, newWidth, newHeight));
            marker.setIcon(iconoOpciones);
        });*/

        LIcon icono = new LIcon(reg, iconoOpciones);
        markerOptions.setIcon(icono);
        LMarker aux = new LMarker(reg,new LLatLng(reg,49.6756, 12.1610),markerOptions).addTo(map);

        // Crear el control de capas
        LControlLayers layerControl = new LControlLayers(reg);

        // Añadir capas base al control
        layerControl.addBaseLayer(openStreetMapLayer, "OpenStreetMap");

        // Añadir capas superpuestas al control
        layerControl.addOverlay(crearCapa("clouds_new"), "Nubes");
        layerControl.addOverlay(crearCapa("temp_new"), "Temperatura");
        layerControl.addOverlay(crearCapa("precipitation_new"), "Precipitación actual");
        layerControl.addOverlay(crearCapa("precipitation_cls"), "Precipitación acumulada");
        layerControl.addOverlay(crearCapa("rain"), "Lluvia actual");
        layerControl.addOverlay(crearCapa("rain_cls"), "Lluvia acumulada");
        layerControl.addOverlay(crearCapa("snow"), "Nieve actual");
        layerControl.addOverlay(crearCapa("wind"), "Viento");
        layerControl.addOverlay(crearCapa("pressure"), "Presión");
        layerControl.addOverlay(crearCapa("pressure_cntr"), "Presión Isobaras");
        layerControl.addOverlay(crearCapaSafecast(), "Radiación Safecast");
        layerControl.addOverlay(createRailWayLayer(), "Vías de tren");

        // Añadir el control al mapa
        map.addControl(layerControl);

        //mapContainer.getElement().executeJs(
        //        "this._lMapInstance = $0._lMap;", mapContainer.getElement()
        //);

        mapContainer.getElement().executeJs(
                "setTimeout(() => {" +
                        "   const lMapInstance = $0._lMap;" +
                        "   if (lMapInstance) {" +
                        "       fetch('https://raw.githubusercontent.com/mutsuyuki/Leaflet.SmoothWheelZoom/refs/heads/master/SmoothWheelZoom.js')" +
                        "           .then(response => response.text())" +
                        "           .then(scriptText => {" +
                        "               const script = document.createElement('script');" +
                        "               script.type = 'text/javascript';" +
                        "               script.text = scriptText;" +
                        "               document.head.appendChild(script);" +
                        "               lMapInstance.smoothWheelZoom = true;" +
                        "               lMapInstance.smoothWheelZoomOptions = { speed: 200, smoothness: 10 };" +
                        "               console.log('SmoothWheelZoom habilitado correctamente');" +
                        "           })" +
                        "           .catch(error => console.error('Error al cargar SmoothWheelZoom.js:', error));" +
                        "   } else {" +
                        "       console.error('No se encontró la instancia del mapa de Leaflet');" +
                        "   }" +
                        "}, 5000);", mapContainer.getElement()
        );

    }

    private LTileLayer crearCapa(String path){
        return new LTileLayer(
                reg,
                "https://tile.openweathermap.org/map/"+path+"/{z}/{x}/{y}.png?appid=bd5e378503939ddaee76f12ad7a97608",
                19,
                ""
        );
    }

    private LTileLayer crearCapaSafecast(){
        return new LTileLayer(
                reg,
                "https://s3.amazonaws.com/te512.safecast.org/{z}/{x}/{y}.png",
                19,
                ""
        );
    }

    private LTileLayer createGoogleMapsSatelliteLayer(){
        return new LTileLayer(
                reg,
                "http://mt0.google.com/vt/lyrs=s&x={x}&y={y}&z={z}",
                19,
                ""
        );
    }

    private LTileLayer createRailWayLayer(){
        return new LTileLayer(
                reg,
                "https://c.tiles.openrailwaymap.org/standard/{z}/{x}/{y}.png",
                19,
                ""
        );
    }

    @ClientCallable
    public void mapClicked(final JsonValue input)
    {
        if(!(input instanceof final JsonObject obj))
        {
            return;
        }

        print();
        //System.out.println("Map clicked - lat: " + obj.getNumber("lat") + ", lng: " + obj.getNumber("lng"));
        //LOG.info("Map clicked - lat: {}, lng: {}", obj.getNumber("lat"), obj.getNumber("lng"));
    }

    private void print(){
        System.out.println("Hola");
    }

    private LTileLayer createOpenStreetMapLayerWithSubdomains() {
        return new LTileLayer(
                reg,
                "https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png",
                19,
                ""
        );
    }
}