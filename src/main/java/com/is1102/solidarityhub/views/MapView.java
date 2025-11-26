package com.is1102.solidarityhub.views;

import com.is1102.solidarityhub.layerbackend.backend.BackendObject;
import com.is1102.solidarityhub.layerbackend.backend.BackendService;
import com.is1102.solidarityhub.layerbackend.dtos.*;
import com.is1102.solidarityhub.layerbackend.models.*;
import com.is1102.solidarityhub.patterns.adapter.MapaAdaptador;
import com.is1102.solidarityhub.patterns.factory.ObjetoAfectadoFactory;
import com.is1102.solidarityhub.patterns.factory.ObjetoNecesidadFactory;
import com.is1102.solidarityhub.patterns.factory.ObjetoPuntoReunionFactory;
import com.is1102.solidarityhub.patterns.factory.ObjetoTareaFactory;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.map.configuration.layer.TileLayer;
import com.vaadin.flow.component.map.configuration.source.XYZSource;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.component.checkbox.CheckboxGroup;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.splitlayout.SplitLayoutVariant;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import com.vaadin.flow.theme.lumo.LumoUtility;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.http.HttpStatus;

@PageTitle("Mapa")
@Route(value="mapa",layout=MainLayout.class)
public class MapView extends VerticalLayout {

    private List<ObjetoAfectado> arrAfectados = new ArrayList<>();
    private List<ObjetoNecesidad> arrNecesidades = new ArrayList<>();
    private List<ObjetoTarea> arrTareas = new ArrayList<>();
    private List<ObjetoPuntoReunion> arrPuntosReunion = new ArrayList<>();
    Grid<ObjetoMapa> listaDatos;
    Grid<ObjetoPuntoReunion> gridPunto;
    private MapaAdaptador map;
    private TileLayer capaPrecipitaciones;

    private final TaskExecutor taskExecutor;

    //private Crud<ObjetoPuntoReunion> crud;

    public MapView(@Qualifier("taskExecutorSalsisa") TaskExecutor taskExecutor) {
        this.taskExecutor = taskExecutor;
        setSizeFull();
        setPadding(false);
        initMapView();

    }

    private void initMapView() {

        TabSheet tabsheet = new TabSheet();
        tabsheet.setSizeFull();
        tabsheet.add("Mapa localizaciones", ventanaMapa());
        tabsheet.add("Puntos de reunión", ventanaPuntosReunion());
        add(tabsheet);

    }

    private SplitLayout ventanaMapa(){

        VerticalLayout columnaMapa = generarColumnaMapa();

        CheckboxGroup<String> selCapasMapa = generarSelectorCapasMapa();
        columnaMapa.add(selCapasMapa);

        String aux = selCapasMapa.getHeight(); //cambiar

        map = new MapaAdaptador("openstreetmap");
        map.mostrarMapa(columnaMapa);

        generarCapaPrecipitaciones();

        VerticalLayout columnaLista = generarColumnaLista();

        HorizontalLayout filaFiltros = generarFilaFiltros();
        filaFiltros.setHeight(aux); //cambiar

        MultiSelectComboBox<String> filtroTareas = generarFiltroTareas();
        filtroTareas.setHeight(aux); //cambiar

        Select filtroUbicaciones = generarFiltroUbicaciones(filtroTareas);
        filtroUbicaciones.setHeight(aux); //cambiar

        filaFiltros.add(filtroUbicaciones);
        filaFiltros.add(filtroTareas);
        columnaLista.add(filaFiltros);

        generarGridListaDatos();
        columnaLista.add(listaDatos);

        addAttachListener(attachEvent -> {
            UI ui = attachEvent.getUI();
            taskExecutor.execute(() -> {
                cargarAfectados();
                ui.access(() -> {
                    Notification notification = Notification.show("Datos cargados correctamente");
                    notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                    notification.setPosition(Notification.Position.BOTTOM_END);
                    notification.setDuration(2000);
                    filtroUbicaciones.setEnabled(true);
                    filtroUbicaciones.setValue("Afectados");
                    listaDatos.setEmptyStateText("No hay marcadores");
                });
            });
            taskExecutor.execute(this::cargarNecesidades);
            taskExecutor.execute(this::cargarTareas);
        });

        columnaMapa.addClassNames(LumoUtility.Margin.Right.SMALL);
        columnaLista.addClassNames(LumoUtility.Margin.Left.SMALL);

        columnaMapa.setMinWidth("45%");
        columnaLista.setMinWidth("25%");

        SplitLayout splitMapGrid = new SplitLayout(columnaMapa,columnaLista);
        splitMapGrid.setSizeFull();
        splitMapGrid.addThemeVariants(SplitLayoutVariant.LUMO_SMALL);

        return splitMapGrid;
    }

    private SplitLayout ventanaPuntosReunion(){
        AtomicReference<Notification> notification = new AtomicReference<>();
        AtomicReference<Double> latitud = new AtomicReference<>();
        AtomicReference<Double> longitud = new AtomicReference<>();
        AtomicReference<Boolean> botonActivado = new AtomicReference<>(false);
        VerticalLayout columnaMapa = generarColumnaMapa();
        MapaAdaptador mapa2 = new MapaAdaptador("openstreetmap");
        mapa2.mostrarMapa(columnaMapa);
        mapa2.getMapa().addClickEventListener(event -> {
            if(botonActivado.get()){
                notification.get().setDuration(1);
                latitud.set(Math.floor(event.getCoordinate().getY() * 10000) / 10000);
                longitud.set(Math.floor(event.getCoordinate().getX() * 10000) / 10000);
                botonActivado.set(false);

                Dialog dialog = new Dialog();
                dialog.setWidth("40%");
                dialog.setHeaderTitle("Nuevo punto de reunión");

                TextField nombre = new TextField("Nombre");
                nombre.setWidth("100%");
                TextArea descripcion = new TextArea("Descripción");
                descripcion.setWidth("100%");
                TextField coordenadas = new TextField("Coordenadas");
                coordenadas.setWidth("100%");
                coordenadas.setValue(latitud.get() + ", " + longitud.get());
                coordenadas.setEnabled(false);

                VerticalLayout dialogLayout = new VerticalLayout(nombre, descripcion,coordenadas);
                dialog.add(dialogLayout);

                Button saveButton = new Button("Guardar", e ->
                {
                    LocalizacionDTO localizacionDTO = new LocalizacionDTO(null,latitud.get(), longitud.get(),null,null);
                    BackendObject<LocalizacionDTO> resLoc = BackendService.postToBackend(BackendService.BACKEND + "/api/localizaciones", localizacionDTO, LocalizacionDTO.class);
                    if(resLoc.getStatusCode() == HttpStatus.OK){
                        PuntoMapaDTO puntoMapaDTO = new PuntoMapaDTO(resLoc.getData().getIdLocalizacion(),nombre.getValue(),descripcion.getValue());
                        BackendObject<PuntoMapaDTO> res = BackendService.postToBackend(BackendService.BACKEND + "/api/puntoMapa/crearPuntoMapa", puntoMapaDTO, PuntoMapaDTO.class);
                        if (res.getStatusCode() == HttpStatus.OK){
                            Notification noti = Notification.show("Punto de reunión creado correctamente");
                            noti.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                            noti.setPosition(Notification.Position.BOTTOM_END);
                            noti.setDuration(2000);
                            arrPuntosReunion.add(new ObjetoPuntoReunion(res.getData()));
                            gridPunto.setItems(arrPuntosReunion);
                            mapa2.limpiarMarcadores();
                            for (ObjetoPuntoReunion objeto : arrPuntosReunion) {
                                objeto.crearMarcador(mapa2);
                            }
                        }
                    }
                    dialog.close();

                });
                saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
                Button cancelButton = new Button("Cancelar", e -> {
                    dialog.close();
                });
                dialog.getFooter().add(cancelButton);
                dialog.getFooter().add(saveButton);

                dialog.open();
            }
        });

        VerticalLayout columnaGrid = new VerticalLayout();
        columnaGrid.setSizeFull();
        columnaGrid.setPadding(false);

        gridPunto = new Grid(ObjetoPuntoReunion.class,false);

        gridPunto.addColumn(objetoPuntoReunion -> objetoPuntoReunion.getDto().getNombre()).setHeader("Nombre").setWidth("30%");
        gridPunto.addColumn(objetoPuntoReunion -> objetoPuntoReunion.getDto().getDescripcion()).setHeader("Descripción").setWidth("50%");
        //gridPunto.addColumn(ObjetoMapa::getTextoGrid).setHeader("").setWidth("50%");
        gridPunto.addSelectionListener(event -> {
            if (event.getFirstSelectedItem().isPresent()) {
                ObjetoPuntoReunion objeto = event.getFirstSelectedItem().get();
                mapa2.centrarMapa(objeto.getMarcador().getCoordinates(), 15);
            }
        });
        gridPunto.addItemDoubleClickListener(event -> {
            ObjetoPuntoReunion puntoObjeto = event.getItem();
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
            coordenadas.setValue(puntoObjeto.getLatitud()+ ", " + puntoObjeto.getLongitud());
            coordenadas.setEnabled(false);
            VerticalLayout dialogLayout = new VerticalLayout(nombre, descripcion,coordenadas);
            dialog.add(dialogLayout);
            Button closeButton = new Button("Cerrar", e -> {
                dialog.close();
            });
            closeButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            dialog.getFooter().add(closeButton);

            dialog.open();
        });
        listaDatos.setEmptyStateText("Cargando datos...");

        gridPunto.setSizeFull();

        Button boton = new Button("Añadir punto de reunión");
        boton.addClassNames(LumoUtility.Margin.SMALL);
        boton.getStyle().set("border", "2px solid hsl(1, 49%, 48%)");
        boton.addClickListener(event ->{
            notification.set(Notification.show("Haz clic en el mapa para añadir un nuevo punto de reunión"));
            notification.get().addThemeVariants(NotificationVariant.LUMO_WARNING);
            notification.get().setPosition(Notification.Position.TOP_END);
            notification.get().setDuration(0);
            botonActivado.set(true);
        });

        columnaGrid.add(gridPunto);
        columnaGrid.add(boton);

        columnaMapa.addClassNames(LumoUtility.Margin.Right.SMALL);
        columnaGrid.addClassNames(LumoUtility.Margin.Left.SMALL);
        columnaMapa.setWidth("50%");
        columnaGrid.setWidth("50%");
        columnaMapa.setMinWidth("30%");
        columnaGrid.setMinWidth("30%");

        SplitLayout splitPuntosReunion = new SplitLayout(columnaMapa,columnaGrid);
        splitPuntosReunion.setSizeFull();
        splitPuntosReunion.addThemeVariants(SplitLayoutVariant.LUMO_SMALL);

        addAttachListener(attachEvent -> {
            UI ui = attachEvent.getUI();
            taskExecutor.execute(() -> {
                cargarPuntosReunion();
                ui.access(() -> {
                    gridPunto.setItems(arrPuntosReunion);
                    for (ObjetoPuntoReunion objeto : arrPuntosReunion) {
                        objeto.crearMarcador(mapa2);
                    }
                });
            });
        });

        return splitPuntosReunion;
    }

    private void cargarPuntosReunion(){
        ObjetoPuntoReunionFactory puntoFactory = new ObjetoPuntoReunionFactory();
        ObjetoPuntoReunion objetoLista = puntoFactory.crearObjeto();

        for(PuntoMapaDTO punto : objetoLista.obtenerPuntosReunion()){
            if(punto.getIdLocalizacion()!=null){
                ObjetoPuntoReunion objetoPunto = puntoFactory.crearObjeto(punto);
                if(objetoPunto.getLatitud()!=null) arrPuntosReunion.add(objetoPunto);

            }
        }
    }

    private void cargarTareas(){
        ObjetoTareaFactory tareaFactory = new ObjetoTareaFactory();
        ObjetoTarea objetoLista = tareaFactory.crearObjeto();

        for(TareaDTO tarea : objetoLista.obtenerTareas()){
            if(tarea.getIdLocalizacion()!=null){

                ObjetoTarea objetoTarea = tareaFactory.crearObjeto(tarea);
                if(objetoTarea.getLatitud()!=null) arrTareas.add(objetoTarea);

            }
        }
    }

    private void cargarAfectados(){
        ObjetoAfectadoFactory afectadoFactory = new ObjetoAfectadoFactory();
        ObjetoAfectado objetoLista = afectadoFactory.crearObjeto();
        for(AfectadoDTO afectado : objetoLista.obtenerAfectados()){
            if(afectado.getLocalizacion()!=null){
                ObjetoAfectado objetoAfectado = afectadoFactory.crearObjeto(afectado);
                if(objetoAfectado.getLatitud()!=null) arrAfectados.add(objetoAfectado);

            }
        }
    }

    private void cargarNecesidades(){
        ObjetoNecesidadFactory necesidadFactory = new ObjetoNecesidadFactory();
        ObjetoNecesidad objetoLista = necesidadFactory.crearObjeto();

        for(NecesidadDTO necesidad : objetoLista.obtenerNecesidades()){
            if(necesidad.getIdLocalizacion()!=null){

                ObjetoNecesidad objetoNecesidad = necesidadFactory.crearObjeto(necesidad);
                if(objetoNecesidad.getLatitud()!=null) arrNecesidades.add(objetoNecesidad);

            }
        }
    }

    private VerticalLayout generarColumnaMapa(){
        VerticalLayout columnaMapa = new VerticalLayout();
        columnaMapa.setWidth("60%");
        columnaMapa.setHeight("100%");
        columnaMapa.setPadding(false);
        columnaMapa.setSpacing(false);
        return columnaMapa;
    }

    private CheckboxGroup<String> generarSelectorCapasMapa(){
        CheckboxGroup<String> selector = new CheckboxGroup<>();
        selector.setLabel("Capas del mapa");
        selector.setItems("Precipitaciones","Tráfico","Zonas afectadas");
        selector.getStyle().set("padding-top", "0px");
        //selector.setEnabled(true);
        selector.setItemEnabledProvider(item-> "Precipitaciones".equals(item));
        selector.addSelectionListener(event -> {
            capaPrecipitaciones.setVisible(event.getValue().contains("Precipitaciones"));
        });
        return selector;
    }

    private VerticalLayout generarColumnaLista(){
        VerticalLayout columnaLista = new VerticalLayout();
        columnaLista.setWidth("40%");
        columnaLista.setHeight("100%");
        columnaLista.setPadding(false);
        columnaLista.setSpacing("1%");
        return columnaLista;
    }

    private HorizontalLayout generarFilaFiltros() {
        HorizontalLayout filaFiltros = new HorizontalLayout();
        filaFiltros.setWidth("100%");
        filaFiltros.setHeight("50px");
        filaFiltros.setSpacing("2%");
        filaFiltros.getStyle().set("padding-top", "0px");
        return filaFiltros;
    }

    private Select generarFiltroUbicaciones(MultiSelectComboBox<String> filtroTareas){
        Select filtroUbicaciones = new Select();
        filtroUbicaciones.setWidth("100%");
        filtroUbicaciones.setLabel("Filtrar marcadores");
        filtroUbicaciones.getStyle().set("padding-top", "0px");
        //filtroUbicaciones.setHeight(checkboxGroup.getHeight());
        filtroUbicaciones.setItems(List.of("Todos","Afectados", "Necesidades", "Tareas"));
        filtroUbicaciones.setEnabled(false);

        filtroUbicaciones.addValueChangeListener(event -> {
            String valor = (String) event.getValue();
            map.limpiarMarcadores();
            filtroTareas.setVisible(false);
            filtroUbicaciones.setWidth("100%");
            if (valor.equals("Todos")) {
                List<ObjetoMapa> todos = new ArrayList<>();
                todos.addAll(arrAfectados);
                todos.addAll(arrNecesidades);
                todos.addAll(arrTareas);
                listaDatos.setItems(todos);

                for (ObjetoMapa objeto : todos) {
                    objeto.crearMarcador(map);
                }

            } else if (valor.equals("Afectados") && !arrAfectados.isEmpty()) {
                listaDatos.setItems(new ArrayList<>(arrAfectados));
                for (ObjetoMapa objeto : arrAfectados) {
                    objeto.crearMarcador(map);
                }
            } else if (valor.equals("Necesidades") && !arrNecesidades.isEmpty()) {
                listaDatos.setItems(new ArrayList<>(arrNecesidades));
                for (ObjetoMapa objeto : arrNecesidades) {
                    objeto.crearMarcador(map);
                }
            } else if (valor.equals("Tareas") && !arrTareas.isEmpty()) {
                filtroTareas.setVisible(true);
                filtroUbicaciones.setWidth("50%");
                filtroTareas.setWidth("50%");
                listaDatos.setItems(new ArrayList<>(arrTareas));
                for (ObjetoMapa objeto : arrTareas) {
                    objeto.crearMarcador(map);
                }
            }
        });

        return filtroUbicaciones;
    }

    private MultiSelectComboBox<String> generarFiltroTareas(){
        MultiSelectComboBox<String> filtro = new MultiSelectComboBox<>("Filtrar Tareas");
        filtro.setVisible(false);
        filtro.getStyle().set("padding-top", "0px");
        filtro.setWidth("50%");
        //filtro.setHeight(checkboxGroup.getHeight());
        //FILTRO ZONA, ESTADO, TIPO
        filtro.setItems("Turno: Mañana", "Turno: Tarde", "Estado: Pendiente", "Estado: Asignada", "Estado: En proceso", "Estado: Finalizada");
        filtro.setAllowCustomValue(false);

        filtro.addValueChangeListener(event -> {
            Set<String> valor = event.getValue();
            map.limpiarMarcadores();
            if(!valor.isEmpty()) {
                List<ObjetoTarea> aux = new ArrayList<>();
                for (ObjetoTarea objeto : arrTareas) {
                    TareaDTO tareaDTO = objeto.getDto();
                    if ((valor.contains("Turno: Mañana") && tareaDTO.getTurnoManana())
                            || (valor.contains("Turno: Tarde") && tareaDTO.getTurnoTarde())
                            || (valor.contains("Estado: Pendiente") && (tareaDTO.getEstado().equals(Estado.PENDIENTE)))
                            || (valor.contains("Estado: Asignada") && (tareaDTO.getEstado().equals(Estado.ASIGNADA)))
                            || (valor.contains("Estado: En proceso") && (tareaDTO.getEstado().equals(Estado.ENPROCESO)))
                            || (valor.contains("Estado: Finalizada") && (tareaDTO.getEstado().equals(Estado.TERMINADA)))
                    ) {
                        aux.add(objeto);
                        objeto.crearMarcador(map);
                    }
                }
                listaDatos.setItems(new ArrayList<>(aux));
            } else{
                for (ObjetoTarea objeto : arrTareas) {
                    objeto.crearMarcador(map);
                }
                listaDatos.setItems(new ArrayList<>(arrTareas));
            }
        });

        return filtro;
    }

    private void generarGridListaDatos(){
        listaDatos = new Grid(ObjetoMapa.class,false);
        listaDatos.addColumn(ObjetoMapa::getTipoGrid).setHeader("Tipo").setWidth("30%");
        listaDatos.addColumn(ObjetoMapa::getTextoGrid).setHeader("Nombre").setWidth("100%");
        listaDatos.addSelectionListener(event -> {
            if (event.getFirstSelectedItem().isPresent()) {
                ObjetoMapa objeto = event.getFirstSelectedItem().get();
                map.centrarMapa(objeto.getMarcador().getCoordinates(), 15);

            }
        });
        listaDatos.setEmptyStateText("Cargando datos...");
    }

    public void generarCapaPrecipitaciones(){

        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(System.currentTimeMillis());
        calendar.add(Calendar.MINUTE, -15);
        int minute = calendar.get(Calendar.MINUTE);
        int roundedMinute = (minute / 10) * 10;
        calendar.set(Calendar.MINUTE, roundedMinute);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        long timestampInSeconds = calendar.getTimeInMillis() / 1000;

        XYZSource.Options sourceOptions = new XYZSource.Options();
        sourceOptions.setUrl("https://tilecache.rainviewer.com/v2/radar/"+timestampInSeconds+"/256/{z}/{x}/{y}/2/1_1.png");
        sourceOptions.setAttributionsCollapsible(false);
        XYZSource source = new XYZSource(sourceOptions);
        TileLayer layer = new TileLayer();
        layer.setSource(source);
        layer.setVisible(false);

        capaPrecipitaciones = layer;
        map.anyadirCapa(layer);
    }
}